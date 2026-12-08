package com.example.iwant.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Gold,
    onPrimary = Black,
    secondary = White,
    onSecondary = Black,
    background = Black,
    onBackground = White,
    surface = DarkGrey,
    onSurface = White,
)

private val LightColorScheme = lightColorScheme(
    primary = Gold,
    onPrimary = Black,
    secondary = Black,
    onSecondary = White,
    background = LightGrey,
    onBackground = Black,
    surface = White,
    onSurface = Black,
)

@Composable
fun IWANTTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
