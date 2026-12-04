/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.widget

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeUnit.MINUTES
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.aokaze.osulink.OsuLinkApp
import net.aokaze.osulink.data.local.WidgetDataStore

class WidgetRefreshWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {

        if (inputData.getBoolean(KEY_CLEAR_LOADING, false)) {
            WidgetLoadingState.set(applicationContext, false)
            WidgetDataStore.updateAllWidgets(applicationContext)
            return Result.success()
        }

        val app = applicationContext as OsuLinkApp
        val container = app.container

        if (container.tokenStore.accessToken == null) {
            WidgetLoadingState.set(applicationContext, false)
            WidgetDataStore.updateAllWidgets(applicationContext)
            return Result.success()
        }

        val attempt = withContext(Dispatchers.IO) {
            runCatching {

                val user = container.authRepository.getCurrentUser()
                WidgetDataStore.updateWithUser(applicationContext, user)

                val recent = container.contentRepository.getLatestPassedScore(user.id)
                if (recent != null) {

                    WidgetDataStore.updateWithRecentPlay(applicationContext, recent)
                    RecentPlayStateStore.set(applicationContext, RecentPlayStateStore.DATA)
                } else {

                    RecentPlayStateStore.set(applicationContext, RecentPlayStateStore.EMPTY)
                }
            }
        }

        WidgetLoadingState.set(applicationContext, false)
        WidgetDataStore.updateAllWidgets(applicationContext)

        return attempt.fold(
            onSuccess = { Result.success() },
            onFailure = { Result.retry() },
        )
    }

    companion object {

        private const val REFRESH_HOURS = 6L

        private const val UNIQUE_NAME = "widget-auto-refresh"

        private const val KEY_CLEAR_LOADING = "clear_loading"

        private const val LOADING_RESET_UNIQUE_NAME = "widget-loading-reset"

        fun scheduleLoadingReset(context: Context) {
            val request = OneTimeWorkRequestBuilder<WidgetRefreshWorker>()
                .setInputData(
                    androidx.work.workDataOf(KEY_CLEAR_LOADING to true),
                )
                .setInitialDelay(2, MINUTES)
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                LOADING_RESET_UNIQUE_NAME,
                ExistingWorkPolicy.REPLACE,
                request,
            )
        }

        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = PeriodicWorkRequestBuilder<WidgetRefreshWorker>(
                REFRESH_HOURS,
                TimeUnit.HOURS,
            )
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, MINUTES)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }

        fun runOnceNow(context: Context) {
            val request = OneTimeWorkRequestBuilder<WidgetRefreshWorker>()
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build(),
                )
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, MINUTES)
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                BOOT_UNIQUE_NAME,
                ExistingWorkPolicy.REPLACE,
                request,
            )
        }

        private const val BOOT_UNIQUE_NAME = "widget-boot-refresh"
    }
}
