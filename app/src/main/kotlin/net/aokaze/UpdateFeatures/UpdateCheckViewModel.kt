/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.UpdateFeatures

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UpdateCheckViewModel(application: Application) : AndroidViewModel(application) {

    private val _updateInfo = MutableStateFlow<UpdateInfo?>(null)
    val updateInfo: StateFlow<UpdateInfo?> = _updateInfo.asStateFlow()

    init {

        _updateInfo.value = UpdateChecker.loadCachedInfo(getApplication())
    }

    fun checkForUpdate() {
        viewModelScope.launch {
            val result = UpdateChecker.check(getApplication())
            if (result != null) _updateInfo.value = result
        }
    }

    fun dismiss() {
        _updateInfo.value = null
    }

    fun openUpdatePage() {
        val url = _updateInfo.value?.downloadUrl ?: UpdateEnv.storePageUrl
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { getApplication<Application>().startActivity(intent) }
        _updateInfo.value = null
    }
}
