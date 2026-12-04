/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.data.remote

import android.content.Context
import java.io.IOException
import java.io.InterruptedIOException
import java.net.SocketTimeoutException
import net.aokaze.osulink.R
import net.aokaze.osulink.core.config.Env
import net.aokaze.osulink.core.util.forCurrentLanguage
import retrofit2.HttpException

enum class AppErrorKind {
    WORKER,
    OSU_SERVER,
    NETWORK,
    UNKNOWN,
}

class AppException(
    val kind: AppErrorKind,
    override val message: String,
    override val cause: Throwable? = null,
) : Exception(message, cause)

private fun isWorkerRequest(e: HttpException): Boolean =
    e.response()?.raw()?.request?.url?.host?.let { host ->
        Env.WORKER_API_BASE_URL.contains(host)
    } ?: false

fun classifyError(context: Context, error: Throwable): AppException {
    if (error is AppException) return error
    val localized = context.forCurrentLanguage()

    if (error is HttpException) {

        if (error.code() == 429) {
            return AppException(
                AppErrorKind.OSU_SERVER,
                localized.getString(R.string.error_osu_rate_limit),
                error,
            )
        }

        if (isWorkerRequest(error)) {
            return AppException(
                AppErrorKind.WORKER,
                localized.getString(R.string.error_worker),
                error,
            )
        }

        return AppException(
            AppErrorKind.OSU_SERVER,
            localized.getString(R.string.error_osu_server),
            error,
        )
    }

    if (error is SocketTimeoutException || error is InterruptedIOException) {
        return AppException(
            AppErrorKind.NETWORK,
            localized.getString(R.string.error_request_timeout),
            error,
        )
    }

    if (error is IOException) {
        return AppException(
            AppErrorKind.NETWORK,
            localized.getString(R.string.error_no_internet),
            error,
        )
    }

    if (error is IllegalArgumentException || error is IllegalStateException) {
        return AppException(
            AppErrorKind.UNKNOWN,
            localized.getString(R.string.error_app),
            error,
        )
    }

    return AppException(
        AppErrorKind.UNKNOWN,
        localized.getString(R.string.error_generic),
        error,
    )
}
