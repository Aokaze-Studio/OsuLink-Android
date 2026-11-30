/*
 * MIT License
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.widget

import net.aokaze.osulink.widget.WidgetStrings

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import net.aokaze.osulink.R
import net.aokaze.osulink.data.local.WidgetDataStore

class PpWidgetProvider : SignatureWidgetProvider() {

    override val layoutId = R.layout.pp_widget_layout
    override val imageViewId = R.id.pp_signature_image
    override val clickRootId = R.id.pp_widget_root
    override val loadingViewId = R.id.pp_loading
    override val requestCode = 0
    override val placeholderW = SignatureRenderer.MINI_OUT_W
    override val placeholderH = SignatureRenderer.MINI_OUT_H
    override val placeholderTextSize = 34f
    override val coverTargetW = SignatureRenderer.MINI_OUT_W
    override val coverTargetH = SignatureRenderer.MINI_OUT_H
    override val avatarTarget = (90 * SignatureRenderer.SCALE).toInt()

    override fun cacheKey(prefs: SharedPreferences): String =
        signatureCacheKey(prefs, "signature_pp", "mini")

    override fun buildData(context: Context, prefs: SharedPreferences, username: String): SignatureRenderer.Data {
        val zero = WidgetStrings.get(context, R.string.widget_zero)
        val na = WidgetStrings.get(context, R.string.widget_rank_na)
        return SignatureRenderer.Data(
            username = username,
            playmode = prefs.getString(WidgetDataStore.KEY_WIDGET_MODE, null)
                ?.takeIf { it in WidgetMode.ALL }
                ?: "std",
            countryCode = prefs.getString(WidgetDataStore.KEY_COUNTRY_CODE, null).orEmpty(),
            countryName = "",
            level = prefs.getInt(WidgetDataStore.KEY_LEVEL, 0),
            levelProgressPercent = 0,
            pp = prefs.getString(WidgetDataStore.KEY_PP, null) ?: zero,
            medals = "",
            playtime = "",
            globalRank = prefs.getString(WidgetDataStore.KEY_GLOBAL_RANK, null)?.takeIf { it.isNotBlank() } ?: na,
            countryRank = prefs.getString(WidgetDataStore.KEY_COUNTRY_RANK, null)?.takeIf { it.isNotBlank() } ?: na,
            rankedScore = "",
            playCount = prefs.getString(WidgetDataStore.KEY_PLAY_COUNT, null) ?: zero,
            totalScore = "",
            totalHits = "",
            replays = "",
            acc = prefs.getString(WidgetDataStore.KEY_ACCURACY, null) ?: zero,
            maxCombo = "",
            bp = "",
            firstPlace = "",
            gradeSsh = 0,
            gradeSs = 0,
            gradeSh = 0,
            gradeS = 0,
            gradeA = 0,
            profileColour = prefs.getString(WidgetDataStore.KEY_PROFILE_COLOUR, null),
            layout = "mini",
        )
    }

    override fun render(context: Context, data: SignatureRenderer.Data): Bitmap =
        SignatureRenderer.renderMini(context, data)
}
