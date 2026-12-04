/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.widget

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

    override fun buildData(context: Context, prefs: SharedPreferences, username: String): SignatureRenderer.Data =
        SignatureDataMapper.ppData(context, prefs, username)

    override fun render(context: Context, data: SignatureRenderer.Data): Bitmap =
        SignatureRenderer.renderMini(context, data)
}
