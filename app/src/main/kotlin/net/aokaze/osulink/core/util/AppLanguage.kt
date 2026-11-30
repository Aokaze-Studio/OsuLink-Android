/*
 * MIT License
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.core.util

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Resources
import android.os.Build
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object AppLanguage {
    const val SYSTEM = "system"
    const val SOURCE_TAG = "id"
    private val FALLBACK_TAGS = listOf(SOURCE_TAG, "en-US", "ja")

    @Volatile
    private var available: List<String> = FALLBACK_TAGS
    val availableTags: List<String> get() = available
    fun normalizeTag(raw: String?): String {
        val lower = raw?.trim()?.lowercase()
        if (lower.isNullOrEmpty() || lower == SYSTEM) return SYSTEM
        val mapped = when (lower) {
            "in", "ind", "id-id" -> SOURCE_TAG
            "jp", "ja-jp" -> "ja"
            "en", "en-us", "en-gb" -> "en-US"
            else -> lower
        }
        available.firstOrNull { it.equals(mapped, ignoreCase = true) }?.let { return it }
        val lang = mapped.substringBefore('-')
        return available.firstOrNull { it.substringBefore('-').equals(lang, ignoreCase = true) }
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
        available = readAvailableTags(context.applicationContext)
        val raw = prefs?.getString(KEY_TAG, SYSTEM)
        _tag.value = normalizeTag(raw)
    }
    fun ensureInit(context: Context) {
        if (prefs == null) init(context)
    }

    private fun readAvailableTags(context: Context): List<String> {
        val fromIndex = runCatching {
            context.assets.open("locale/index.txt").bufferedReader().use { reader ->
                reader.readLines().map { it.trim() }.filter { it.isNotEmpty() }
            }
        }.getOrNull()
        if (fromIndex.isNullOrEmpty()) return FALLBACK_TAGS
        return fromIndex.distinct()
    }

    fun select(tag: String) {
        val normalized = normalizeTag(tag)
        prefs?.edit()?.putString(KEY_TAG, normalized)?.apply()
        if (normalized != _tag.value) {
            _tag.value = normalized
            appContext?.let { ctx ->
                runCatching {
                    net.aokaze.osulink.data.local.WidgetDataStore.updateAllWidgets(ctx)
                }
            }
        }
    }
}

fun Context.forLanguage(tag: String): Context {
    val effectiveTag = if (tag == AppLanguage.SYSTEM) systemLocaleTag(this) ?: AppLanguage.SYSTEM else tag
    if (effectiveTag == AppLanguage.SYSTEM) return this
    val base = applicationContext
    return object : ContextWrapper(this) {
        private val localized = AppStrings.getResources(base, effectiveTag)
        override fun getResources(): Resources = localized
    }
}

fun Context.forCurrentLanguage(): Context {
    val base = this
    return object : ContextWrapper(base) {
        private val localized by lazy { AppStrings.dynamicResources(base) }
        override fun getResources(): Resources = localized
    }
}

internal object AppStrings {

    private val tables = ConcurrentHashMap<String, Map<String, String>>()
    private val resources = ConcurrentHashMap<String, Resources>()

    fun getResources(context: Context, tag: String): Resources =
        resources.getOrPut(tag) {
            val base = context.resources
            val table = tables.getOrPut(tag) { parse(context, tag) }
            object : Resources(base.assets, base.displayMetrics, base.configuration) {
                override fun getString(id: Int): String {
                    val template = table[getResourceEntryName(id)]
                    return template ?: base.getString(id)
                }

                override fun getString(id: Int, vararg formatArgs: Any): String {
                    val template = table[getResourceEntryName(id)]
                    return if (template != null) {
                        if (formatArgs.isEmpty()) template
                        else String.format(Locale.getDefault(), template, *formatArgs)
                    } else {
                        base.getString(id, *formatArgs)
                    }
                }

                override fun getText(id: Int): CharSequence {
                    val template = table[getResourceEntryName(id)]
                    return template ?: base.getText(id)
                }
            }
        }

    fun dynamicResources(context: Context): Resources {
        val fallback = context.resources
        return object : Resources(fallback.assets, fallback.displayMetrics, fallback.configuration) {
            override fun getString(id: Int): String {
                val template = lookup(id)
                return template ?: fallback.getString(id)
            }

            override fun getString(id: Int, vararg formatArgs: Any): String {
                val template = lookup(id)
                return if (template != null) {
                    if (formatArgs.isEmpty()) template
                    else String.format(Locale.getDefault(), template, *formatArgs)
                } else {
                    fallback.getString(id, *formatArgs)
                }
            }

            override fun getText(id: Int): CharSequence {
                val template = lookup(id)
                return template ?: fallback.getText(id)
            }

            private fun lookup(id: Int): String? {
                val tag = AppLanguage.tag.value
                val effectiveTag = if (tag == AppLanguage.SYSTEM) systemLocaleTag(context) ?: AppLanguage.SYSTEM else tag
                if (effectiveTag == AppLanguage.SYSTEM) return null
                val name = runCatching { getResourceEntryName(id) }.getOrNull()
                    ?: return null
                val table = tables.getOrPut(effectiveTag) { parse(context, effectiveTag) }
                return table[name]
            }
        }
    }

    private fun parse(context: Context, tag: String): Map<String, String> {
        val result = HashMap<String, String>()
        runCatching {
            val text = context.assets.open("locale/$tag.xml").bufferedReader()
                .use { it.readText() }
            val pattern = Regex("<string\\s+name=\"([^\"]+)\">(.*?)</string>", RegexOption.DOT_MATCHES_ALL)
            for (m in pattern.findAll(text)) {
                result[m.groupValues[1]] = unescape(m.groupValues[2])
            }
        }
        return result
    }

    private fun unescape(raw: String): String {
        var s = raw
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")

        s = s.replace("\\\\", "\u0000")
        s = s.replace("\\n", "\n")
        s = s.replace("\\t", "\t")
        s = s.replace("\\'", "'")
        s = s.replace("\\\"", "\"")
        return s.replace("\u0000", "\\")
    }
}

fun systemLocaleTag(context: Context): String? {
    val locale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val lm = context.getSystemService(LocaleManager::class.java)
        val locales = lm?.applicationLocales
        if (locales != null && !locales.isEmpty) {
            locales[0]
        } else {
            context.resources.configuration.locales[0]
        }
    } else {
        context.resources.configuration.locales[0]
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
