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

class ProfileLargeWidgetProvider : SignatureWidgetProvider() {

    override val layoutId = R.layout.profile_large_widget_layout
    override val imageViewId = R.id.large_signature_image
    override val clickRootId = R.id.profile_large_widget_root
    override val loadingViewId = R.id.large_loading
    override val requestCode = 2
    override val placeholderRes = R.drawable.widget_placeholder_profile_large

    override val placeholderW = SignatureRenderer.OUT_W
    override val placeholderH = SignatureRenderer.OUT_H
    override val placeholderTextSize = 48f

    override val coverTargetW = SignatureRenderer.OUT_W
    override val coverTargetH = (120 * SignatureRenderer.SCALE).toInt()
    override val avatarTarget = (85 * SignatureRenderer.SCALE).toInt()

    override fun cacheKey(prefs: SharedPreferences): String {
        val layout = prefs.getString(WidgetDataStore.KEY_WIDGET_LAYOUT, null)
            ?.takeIf { it == "stats" || it == "skills" }
            ?: "stats"
        return signatureCacheKey(prefs, "signature_large", layout)
    }

    override fun buildData(context: Context, prefs: SharedPreferences, username: String): SignatureRenderer.Data =
        SignatureDataMapper.largeData(context, prefs, username)

    override fun render(context: Context, data: SignatureRenderer.Data): Bitmap =
        SignatureRenderer.render(context, data)
}
