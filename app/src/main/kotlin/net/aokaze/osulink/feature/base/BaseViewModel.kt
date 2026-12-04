/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.base

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import net.aokaze.osulink.data.remote.classifyError

open class BaseViewModel(application: Application) : AndroidViewModel(application) {
    protected fun classify(e: Throwable): String =
        classifyError(getApplication(), e).message
}
