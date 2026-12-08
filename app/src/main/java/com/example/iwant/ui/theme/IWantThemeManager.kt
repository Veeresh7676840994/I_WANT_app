package com.example.iwant.ui.theme

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class IWantThemeMode(val storageKey: String, val label: String) {
    BLACK("black", "Black"),
    WHITE("white", "White"),
}

data class IWantPalette(
    val isDark: Boolean,
    val gold: Color,
    val background: Color,
    val surface: Color,
    val elevatedSurface: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val accentGreen: Color,
    val accentBlue: Color,
    val borderColor: Color,
)

val BlackGoldPalette = IWantPalette(
    isDark = true,
    gold = Color(0xFFD4AF37),
    background = Color(0xFF0D0D0D),
    surface = Color(0xFF171717),
    elevatedSurface = Color(0xFF1F1F1F),
    primaryText = Color.White,
    secondaryText = Color(0xFFBDBDBD),
    accentGreen = Color(0xFF66BB6A),
    accentBlue = Color(0xFF90CAF9),
    borderColor = Color(0xFFD4AF37).copy(alpha = 0.4f),
)

val WhiteGoldPalette = IWantPalette(
    isDark = false,
    gold = Color(0xFFB5891B), // Richer gold for high contrast on white
    background = Color(0xFFF7F7F5),
    surface = Color.White,
    elevatedSurface = Color(0xFFF0EFEA),
    primaryText = Color(0xFF141414),
    secondaryText = Color(0xFF525252),
    accentGreen = Color(0xFF2E7D32),
    accentBlue = Color(0xFF1565C0),
    borderColor = Color(0xFFB5891B).copy(alpha = 0.45f),
)

val LocalIWantPalette = staticCompositionLocalOf { BlackGoldPalette }

object IWantThemeStore {
    private const val PREFS_NAME = "iwant_ui_theme_prefs"
    private const val KEY_THEME_MODE = "theme_mode"

    fun loadThemeMode(context: Context): IWantThemeMode {
        val saved = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_THEME_MODE, IWantThemeMode.BLACK.storageKey)
        return if (saved == IWantThemeMode.WHITE.storageKey) {
            IWantThemeMode.WHITE
        } else {
            IWantThemeMode.BLACK
        }
    }

    fun saveThemeMode(context: Context, mode: IWantThemeMode) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME_MODE, mode.storageKey)
            .apply()
    }
}

@Composable
fun IWantAppTheme(
    themeMode: IWantThemeMode,
    content: @Composable () -> Unit,
) {
    val palette = if (themeMode == IWantThemeMode.WHITE) WhiteGoldPalette else BlackGoldPalette
    val materialScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.gold,
            background = palette.background,
            surface = palette.surface,
            onPrimary = Color.Black,
            onBackground = palette.primaryText,
            onSurface = palette.primaryText,
        )
    } else {
        lightColorScheme(
            primary = palette.gold,
            background = palette.background,
            surface = palette.surface,
            onPrimary = Color.White,
            onBackground = palette.primaryText,
            onSurface = palette.primaryText,
        )
    }

    CompositionLocalProvider(LocalIWantPalette provides palette) {
        MaterialTheme(
            colorScheme = materialScheme,
            content = content,
        )
    }
}

@Composable
fun ThemeModeSelectorCard(
    currentMode: IWantThemeMode,
    onModeChange: (IWantThemeMode) -> Unit,
) {
    val palette = LocalIWantPalette.current
    val context = LocalContext.current

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.borderColor),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "App Theme",
                    color = palette.gold,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Switch between Black & Gold or White & Gold",
                    color = palette.secondaryText,
                    style = MaterialTheme.typography.labelSmall,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IWantThemeMode.entries.forEach { mode ->
                    val selected = currentMode == mode
                    FilterChip(
                        selected = selected,
                        onClick = {
                            IWantThemeStore.saveThemeMode(context, mode)
                            onModeChange(mode)
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (mode == IWantThemeMode.BLACK) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                            )
                        },
                        label = {
                            Text(
                                text = mode.label,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                style = MaterialTheme.typography.labelSmall,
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
}
