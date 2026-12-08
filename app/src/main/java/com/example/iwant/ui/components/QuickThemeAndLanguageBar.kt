package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.IWantThemeMode
import com.example.iwant.ui.theme.IWantThemeStore
import com.example.iwant.ui.theme.LocalIWantPalette

enum class IWantAppLanguage(val code: String, val displayLabel: String) {
    ENGLISH("en", "EN"),
    KANNADA("kn", "ಕನ್ನಡ"),
}

@Composable
fun QuickThemeAndLanguageBar(
    themeMode: IWantThemeMode,
    onThemeModeChange: (IWantThemeMode) -> Unit,
    language: IWantAppLanguage,
    onLanguageChange: (IWantAppLanguage) -> Unit,
) {
    val palette = LocalIWantPalette.current
    val context = LocalContext.current

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.borderColor),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = if (themeMode == IWantThemeMode.BLACK) {
                        Icons.Rounded.DarkMode
                    } else {
                        Icons.Rounded.LightMode
                    },
                    contentDescription = null,
                    tint = palette.gold,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = if (language == IWantAppLanguage.KANNADA) "ಥೀಮ್" else "Theme",
                    color = palette.primaryText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IWantThemeMode.entries.forEach { mode ->
                    val selected = themeMode == mode
                    FilterChip(
                        selected = selected,
                        onClick = {
                            IWantThemeStore.saveThemeMode(context, mode)
                            onThemeModeChange(mode)
                        },
                        label = {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.gold,
                            selectedLabelColor = if (palette.isDark) Color.Black else Color.White,
                            labelColor = palette.primaryText,
                        ),
                    )
                }

                FilterChip(
                    selected = language == IWantAppLanguage.KANNADA,
                    onClick = {
                        val nextLang = if (language == IWantAppLanguage.ENGLISH) {
                            IWantAppLanguage.KANNADA
                        } else {
                            IWantAppLanguage.ENGLISH
                        }
                        onLanguageChange(nextLang)
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                        )
                    },
                    label = {
                        Text(
                            text = language.displayLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.gold,
                        selectedLabelColor = if (palette.isDark) Color.Black else Color.White,
                        selectedLeadingIconColor = if (palette.isDark) Color.Black else Color.White,
                        labelColor = palette.primaryText,
                    ),
                )
            }
        }
    }
}
