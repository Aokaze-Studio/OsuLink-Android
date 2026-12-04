/* GNU Affero General Public License v3.0 — Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio */

package net.aokaze.osulink.data.local

import android.content.Context
import android.util.Log
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

object BookmarkStore {
    private const val FILE_NAME = "bookmarks.json"
    private const val TAG = "BookmarkStore"

    data class Bookmark(
        val beatmapsetId: Int,
        val title: String,
        val artist: String,
        val creator: String,
        val coverUrl: String,
        val modeCounts: Map<String, Int> = emptyMap(),
        val savedAt: Long = System.currentTimeMillis(),
    )

    private val _bookmarks = MutableStateFlow<List<Bookmark>>(emptyList())
    val bookmarks: StateFlow<List<Bookmark>> = _bookmarks.asStateFlow()
    private var file: File? = null

    fun init(context: Context) {
        file = File(context.filesDir, FILE_NAME)
        load()
    }

    fun isBookmarked(beatmapsetId: Int): Boolean =
        _bookmarks.value.any { it.beatmapsetId == beatmapsetId }

    suspend fun toggle(
        beatmapsetId: Int,
        title: String,
        artist: String,
        creator: String,
        coverUrl: String,
        modeCounts: Map<String, Int> = emptyMap(),
    ): Boolean {
        return withContext(Dispatchers.IO) {
            val current = _bookmarks.value.toMutableList()
            val existing = current.indexOfFirst { it.beatmapsetId == beatmapsetId }
            if (existing >= 0) {
                current.removeAt(existing)
                _bookmarks.update { current }
                save(current)
                false
            } else {
                current.add(
                    0,
                    Bookmark(
                        beatmapsetId = beatmapsetId,
                        title = title,
                        artist = artist,
                        creator = creator,
                        coverUrl = coverUrl,
                        modeCounts = modeCounts,
                    ),
                )
                _bookmarks.update { current }
                save(current)
                true
            }
        }
    }

    suspend fun remove(beatmapsetId: Int) {
        withContext(Dispatchers.IO) {
            val current = _bookmarks.value.toMutableList()
            current.removeAll { it.beatmapsetId == beatmapsetId }
            _bookmarks.update { current }
            save(current)
        }
    }

    private fun load() {
        try {
            val f = file ?: return
            if (!f.exists()) {
                _bookmarks.value = emptyList()
                return
            }
            val text = f.readText()
            if (text.isBlank()) {
                _bookmarks.value = emptyList()
                return
            }
            val arr = JSONArray(text)
            val list = mutableListOf<Bookmark>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    Bookmark(
                        beatmapsetId = obj.getInt("id"),
                        title = obj.optString("title", ""),
                        artist = obj.optString("artist", ""),
                        creator = obj.optString("creator", ""),
                        coverUrl = obj.optString("cover", ""),
                        modeCounts = obj.optJSONObject("modes")?.let { modes ->
                            val counts = mutableMapOf<String, Int>()
                            val keys = modes.keys()
                            while (keys.hasNext()) {
                                val key = keys.next()
                                counts[key] = modes.optInt(key)
                            }
                            counts
                        } ?: emptyMap(),
                        savedAt = obj.optLong("savedAt", 0L),
                    ),
                )
            }
            _bookmarks.value = list
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load bookmarks", e)
            _bookmarks.value = emptyList()
        }
    }

    private fun save(list: List<Bookmark>) {
        try {
            val arr = JSONArray()
            for (b in list) {
                arr.put(
                    JSONObject().apply {
                        put("id", b.beatmapsetId)
                        put("title", b.title)
                        put("artist", b.artist)
                        put("creator", b.creator)
                        put("cover", b.coverUrl)
                        if (b.modeCounts.isNotEmpty()) {
                            put(
                                "modes",
                                JSONObject().apply {
                                    b.modeCounts.forEach { (mode, count) -> put(mode, count) }
                                },
                            )
                        }
                        put("savedAt", b.savedAt)
                    },
                )
            }
            file?.writeText(arr.toString(2))
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save bookmarks", e)
        }
    }
}
