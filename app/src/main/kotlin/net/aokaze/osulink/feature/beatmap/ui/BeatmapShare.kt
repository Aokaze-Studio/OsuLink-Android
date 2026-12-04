/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.beatmap.ui

import android.content.Context
import android.content.Intent
import net.aokaze.osulink.R
import net.aokaze.osulink.core.links.Links
import net.aokaze.osulink.core.util.buildShareText
import net.aokaze.osulink.data.model.BeatmapsetDto

internal fun shareBeatmap(context: Context, bms: BeatmapsetDto) {
    val url = Links.beatmapsetPage(bms.id)
    val title = listOfNotNull(bms.artist, bms.title).joinToString(" - ")
    val creatorUrl = (bms.creatorId ?: bms.userId)?.let(Links::userPage)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(
            Intent.EXTRA_TEXT,
            buildShareText(
                name = title,
                url = url,
                owner = bms.creator,
                ownerUrl = creatorUrl,
            ),
        )
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, context.getString(R.string.beatmap_share)))
    }
}
