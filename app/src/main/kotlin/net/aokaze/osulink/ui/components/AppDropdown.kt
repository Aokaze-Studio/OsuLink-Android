/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.colorResource
import net.aokaze.osulink.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDropdown(
    value: String,
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,

    textColor: Color? = null,
    leadingIcon: @Composable (optionValue: String, isSelected: Boolean) -> Unit = { _, isSelected ->
        if (isSelected) {
            Icon(
                Icons.Rounded.Check,
                contentDescription = null,
                tint = colorResource(R.color.osu_pink),
            )
        }
    },
) {
    val focusManager = LocalFocusManager.current
    val pink = colorResource(R.color.osu_pink)
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { open ->
            expanded = open
            if (!open) focusManager.clearFocus()
        },
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge,
            trailingIcon = {
                if (textColor != null) {
                    CompositionLocalProvider(LocalContentColor provides textColor) {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                    }
                } else {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                }
            },
            colors = if (textColor != null) {
                ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                    focusedTextColor = textColor,
                    unfocusedTextColor = textColor,
                    focusedBorderColor = pink,
                    unfocusedBorderColor = textColor.copy(alpha = 0.4f),
                    focusedLabelColor = pink,
                    unfocusedLabelColor = textColor,
                    cursorColor = pink,
                )
            } else {
                OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = pink,
                    focusedLabelColor = pink,
                    cursorColor = pink,
                )
            },
            modifier = modifier
                .menuAnchor()
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
                focusManager.clearFocus()
            },
        ) {
            options.forEach { (label, optionValue) ->
                DropdownMenuItem(
                    text = { Text(label) },
                    leadingIcon = { leadingIcon(optionValue, optionValue == selected) },
                    onClick = {
                        if (optionValue != selected) onSelect(optionValue)
                        expanded = false
                        focusManager.clearFocus()
                    },
                )
            }
        }
    }
}
