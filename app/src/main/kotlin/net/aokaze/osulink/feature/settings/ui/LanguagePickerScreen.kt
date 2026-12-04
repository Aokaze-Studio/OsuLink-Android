/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import net.aokaze.osulink.R
import net.aokaze.osulink.core.theme.osuPink
import net.aokaze.osulink.core.util.AppLanguage
import net.aokaze.osulink.ui.components.HeaderDivider
import net.aokaze.osulink.ui.components.ScreenTitle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagePickerScreen(
    onBack: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current

    val selectedTag by AppLanguage.tag.collectAsState()

    data class LangOption(val tag: String, val displayName: String, val nativeName: String)

    val systemLabel = stringResource(R.string.settings_language_system)
    val languages = buildList {
        add(LangOption(AppLanguage.SYSTEM, systemLabel, ""))
        AppLanguage.availableTags.forEach { tag ->
            val locale = Locale.forLanguageTag(tag)
            val native = locale.getDisplayName(locale)
                .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
            add(LangOption(tag, native, ""))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background),
    ) {
        TopAppBar(
            title = {
                ScreenTitle(
                    iconRes = R.drawable.ic_osu_help,
                    title = stringResource(R.string.settings_language),
                    textColor = colorScheme.onBackground,
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.beatmap_back),
                        tint = colorScheme.onBackground,
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = colorScheme.surface,
            ),
        )
        HeaderDivider()

        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {

            Text(
                stringResource(R.string.settings_language_restart),
                fontSize = 12.sp,
                color = colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 16.dp),
            )

            languages.forEach { lang ->
                val isSelected = selectedTag == lang.tag
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) colorScheme.primaryContainer.copy(alpha = 0.3f)
                            else colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                        .clickable {
                            if (lang.tag != selectedTag) {

                                AppLanguage.select(lang.tag)
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            lang.displayName,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.onSurface,
                        )
                        if (lang.nativeName.isNotEmpty() && lang.nativeName != lang.displayName) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                lang.nativeName,
                                fontSize = 12.sp,
                                color = colorScheme.onSurface.copy(alpha = 0.6f),
                            )
                        }
                    }
                    if (isSelected) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = null,
                            tint = osuPink(context),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
