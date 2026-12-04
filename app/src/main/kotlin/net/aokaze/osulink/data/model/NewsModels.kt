/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.data.model

import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NewsListingDto(
    @SerialName("news_posts") val newsPosts: List<NewsPostDto> = emptyList(),
)

@Serializable
data class NewsPostDto(
    val id: Int = 0,
    val author: String? = null,
    @SerialName("first_image") val firstImage: String? = null,
    @SerialName("published_at") val publishedAt: String? = null,
    val slug: String = "",
    val title: String = "",
    val preview: String? = null,
) {
    val coverUrl: String?
        get() = firstImage?.trim()?.takeIf { it.isNotEmpty() }?.let { image ->
            when {
                image.startsWith("//") -> "https:$image"
                image.startsWith("http://") || image.startsWith("https://") -> image
                else -> "https://$image"
            }
        }

    val formattedDate: String?
        get() = publishedAt?.let { raw ->
            runCatching {
                OffsetDateTime.parse(raw).format(
                    DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault()),
                )
            }.getOrElse { raw.take(10) }
        }

    val isEvent: Boolean
        get() {
            val normalized = title.lowercase(Locale.ROOT)
            return EVENT_KEYWORDS.any { normalized.contains(it) }
        }

    private companion object {
        val EVENT_KEYWORDS = listOf(
            "world cup",
            "tournament",
            "contest",
            "competition",
            "championship",
            "meetup",
            "fan art",
            "owc",
            "twc",
            "cwc",
        )
    }
}
