/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.core.util

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object AppLanguage {
    const val SYSTEM = "system"
    const val SOURCE_TAG = "id"

    val availableTags: List<String> = listOf(
        SOURCE_TAG,
        "en-US",
        "ja-JP",
        "ko-KR",
        "zh-CN",
        "zh-TW",
        "ar-SA",
        "de-DE",
        "fil-PH",
        "ms-MY",
        "ru-RU",
        "th-TH",
        "tr-TR",
    )

    fun normalizeTag(raw: String?): String {
        val lower = raw?.trim()?.lowercase()
        if (lower.isNullOrEmpty() || lower == SYSTEM) return SYSTEM
        val mapped = when (lower) {
            "in", "ind", "id-id" -> SOURCE_TAG
            "jp", "ja", "ja-jp" -> "ja-JP"
            "en", "en-us", "en-gb" -> "en-US"
            "ko", "ko-kr" -> "ko-KR"
            "zh", "zh-cn", "zh-hans" -> "zh-CN"
            "zh-tw", "zh-hant" -> "zh-TW"
            "ar", "ar-sa" -> "ar-SA"
            "de", "de-de" -> "de-DE"
            "fil", "fil-ph", "tl" -> "fil-PH"
            "ms", "ms-my" -> "ms-MY"
            "ru", "ru-ru" -> "ru-RU"
            "th", "th-th" -> "th-TH"
            "tr", "tr-tr" -> "tr-TR"
            else -> lower
        }
        availableTags.firstOrNull { it.equals(mapped, ignoreCase = true) }?.let { return it }
        val language = mapped.substringBefore('-')
        return availableTags.firstOrNull { it.substringBefore('-').equals(language, ignoreCase = true) }
            ?: SYSTEM
    }

    private const val PREFS_NAME = "language_prefs"
    private const val KEY_TAG = "app_language"
    private val _tag = MutableStateFlow(SYSTEM)
    val tag: StateFlow<String> = _tag

    @Volatile
    private var prefs: android.content.SharedPreferences? = null

    @Volatile
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val stored = normalizeTag(prefs?.getString(KEY_TAG, SYSTEM))
        val fromSystem = perAppLanguageTag(context)
        val tag = normalizeTag(fromSystem ?: stored)
        _tag.value = tag
        if (fromSystem != null && stored != tag) {
            prefs?.edit()?.putString(KEY_TAG, tag)?.apply()
        }
        applyLocale(tag)
    }

    fun ensureInit(context: Context) {
        if (prefs == null) init(context)
    }

    fun select(tag: String) {
        val normalized = normalizeTag(tag)
        prefs?.edit()?.putString(KEY_TAG, normalized)?.apply()
        applyLocale(normalized)
        if (normalized != _tag.value) {
            _tag.value = normalized
            appContext?.let { context ->
                runCatching {
                    net.aokaze.osulink.data.local.WidgetDataStore.updateAllWidgets(context)
                }
            }
        }
    }

    private fun applyLocale(tag: String) {
        val context = appContext ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val manager = context.getSystemService(LocaleManager::class.java)
            manager?.applicationLocales = if (tag == SYSTEM) {
                LocaleList.getEmptyLocaleList()
            } else {
                LocaleList.forLanguageTags(tag)
            }
        }
        val locale = if (tag == SYSTEM) {
            firstLocale(context.resources.configuration.locales)
        } else {
            Locale.forLanguageTag(tag)
        }
        if (locale != null) Locale.setDefault(locale)
    }

    private fun perAppLanguageTag(context: Context): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
        val locales = context.getSystemService(LocaleManager::class.java)?.applicationLocales
        return firstLocale(locales)?.toLanguageTag()
    }

    private fun firstLocale(locales: LocaleList?): Locale? {
        if (locales == null || locales.isEmpty) return null
        return locales[0]
    }
}

fun Context.forLanguage(tag: String): Context {
    val effectiveTag = AppLanguage.normalizeTag(tag)
    if (effectiveTag == AppLanguage.SYSTEM) return this
    val locale = Locale.forLanguageTag(effectiveTag)
    val configuration = Configuration(resources.configuration)
    configuration.setLocale(locale)
    configuration.setLocales(LocaleList(locale))
    return createConfigurationContext(configuration)
}

fun Context.forCurrentLanguage(): Context {
    AppLanguage.ensureInit(this)
    return forLanguage(AppLanguage.tag.value)
}

fun systemLocaleTag(context: Context): String? {
    val locale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val manager = context.getSystemService(LocaleManager::class.java)
        val locales = manager?.applicationLocales
        if (locales != null && !locales.isEmpty) {
            locales[0]
        } else {
            val systemLocales = context.resources.configuration.locales
            if (systemLocales.isEmpty) null else systemLocales[0]
        }
    } else {
        val systemLocales = context.resources.configuration.locales
        if (systemLocales.isEmpty) null else systemLocales[0]
    } ?: return null

    val exact = AppLanguage.availableTags.firstOrNull {
        it.equals(locale.toLanguageTag(), ignoreCase = true)
    }
    if (exact != null) return exact
    return AppLanguage.availableTags.firstOrNull {
        it.substringBefore('-').equals(locale.language, ignoreCase = true)
    }
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
