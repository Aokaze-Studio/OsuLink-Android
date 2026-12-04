/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components.preview

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.aokaze.osulink.ui.components.HeaderDivider
import net.aokaze.osulink.ui.components.SectionFlag

@Composable
fun PreviewSectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    SectionFlag(
        text = text,
        modifier = modifier.padding(horizontal = 16.dp, vertical = 10.dp),
    )
}

@Composable
fun PreviewSectionDivider(modifier: Modifier = Modifier) {
    HeaderDivider(modifier)
}
