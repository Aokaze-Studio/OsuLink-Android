/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.cardgen

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.aokaze.osulink.OsuLinkApp
import net.aokaze.osulink.R
import net.aokaze.osulink.core.util.forCurrentLanguage
import net.aokaze.osulink.data.model.UserDto
import net.aokaze.osulink.data.skills.SkillsFetcher
import net.aokaze.osulink.widget.SignatureDataMapper
import net.aokaze.osulink.widget.SignatureRenderer
import net.aokaze.osulink.widget.WidgetMode
import net.aokaze.osulink.widget.WidgetSupport

const val TEMPLATE_STATS = "stats"
const val TEMPLATE_SKILLS = "skills"
const val TEMPLATE_MINI = "mini"

data class CardGenUiState(
    val mode: String = "std",
    val template: String = TEMPLATE_STATS,
    val bitmap: Bitmap? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)

class CardGenViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as OsuLinkApp).container
    private val repository = container.contentRepository
    private val appContext = getApplication<Application>()

    private val _state = MutableStateFlow(CardGenUiState())
    val state: StateFlow<CardGenUiState> = _state.asStateFlow()

    private var userId: Int = -1
    private var baseUser: UserDto? = null
    private var cover: Bitmap? = null
    private var avatar: Bitmap? = null
    private var skills: SignatureRenderer.SkillsData? = null
    private var renderJob: Job? = null

    fun init(userId: Int, user: UserDto) {
        if (this.userId == userId && baseUser != null) return
        this.userId = userId
        baseUser = user
        cover = null
        avatar = null
        skills = null
        refresh()
    }

    fun setMode(mode: String) {
        if (mode == _state.value.mode) return
        _state.value = _state.value.copy(mode = mode, error = null)
        refresh()
    }

    fun setTemplate(template: String) {
        if (template == _state.value.template) return
        _state.value = _state.value.copy(template = template, error = null)
        refresh()
    }

    private fun refresh() {
        val user = baseUser ?: return
        val mode = _state.value.mode
        val template = _state.value.template
        renderJob?.cancel()
        renderJob = viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {

                var targetUser = user
                if (mode != "std") {
                    val modeStats = runCatching {
                        repository.getUserByMode(user.id, WidgetMode.apiMode(mode)).statistics
                    }.getOrNull()

                    if (modeStats != null) targetUser = user.copy(statistics = modeStats)
                }

                ensureImages(user)

                val skillsData = if (template == TEMPLATE_SKILLS) {
                    skills ?: SkillsFetcher.fetch(user.username.orEmpty()).also { skills = it }
                } else null

                val data = SignatureDataMapper.buildData(targetUser, mode, template, skillsData)
                    .copy(cover = cover, avatar = avatar)
                val bitmap = withContext(Dispatchers.Default) {
                    if (template == TEMPLATE_MINI) {
                        SignatureRenderer.renderMini(appContext, data)
                    } else {
                        SignatureRenderer.render(appContext, data)
                    }
                }
                _state.value = _state.value.copy(bitmap = bitmap, isLoading = false, error = null)
            } catch (e: Throwable) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: appContext.forCurrentLanguage().getString(R.string.error_generic),
                )
            }
        }
    }

    private suspend fun ensureImages(user: UserDto) {
        if (cover != null && avatar != null) return
        withContext(Dispatchers.IO) {
            if (cover == null) {
                cover = user.coverUrl?.let { WidgetSupport.loadScaled(it, 1100, 480) }
            }
            if (avatar == null) {
                avatar = user.avatarUrl?.let { WidgetSupport.loadScaled(it, 180, 180) }
            }
        }
    }

    suspend fun prepareShare(): Uri? {
        val bmp = _state.value.bitmap ?: return null
        val user = baseUser ?: return null
        val name = buildString {
            append("osulink_")
            append((user.username ?: "user").replace(Regex("[^A-Za-z0-9_-]"), "_"))
            append("_").append(_state.value.mode)
            append("_").append(_state.value.template)
        }
        return withContext(Dispatchers.IO) {
            CardShare.save(appContext, bmp, "$name.png")
        }
    }
}
