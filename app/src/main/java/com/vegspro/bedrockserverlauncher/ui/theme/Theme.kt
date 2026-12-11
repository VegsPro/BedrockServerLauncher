package com.vegspro.bedrockserverlauncher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = McGreen,
    onPrimary = Color.Black,
    primaryContainer = McGreenDark,
    onPrimaryContainer = McGreenLight,
    secondary = McAccent,
    onSecondary = Color.Black,
    background = McBg,
    onBackground = McOnBg,
    surface = McSurface,
    onSurface = McOnBg,
    surfaceVariant = McSurfaceVariant,
    onSurfaceVariant = McGreenLight,
    error = McError,
    onError = Color.White
)

@Composable
fun BedrockServerLauncherTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
