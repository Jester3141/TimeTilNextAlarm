package com.Jester3141.timetilnextalarm

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF0A5A85),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCBE6F7),
    onPrimaryContainer = Color(0xFF001E2F),
    secondaryContainer = Color(0xFFD5E4EE),
    onSecondaryContainer = Color(0xFF0E1D26),
    background = Color(0xFFF6FAFD),
    onBackground = Color(0xFF181C1F),
    surface = Color(0xFFF6FAFD),
    onSurface = Color(0xFF181C1F),
    surfaceVariant = Color(0xFFDDE3EA),
    onSurfaceVariant = Color(0xFF41484D),
    surfaceContainerHigh = Color(0xFFE8EDF1),
    surfaceContainerHighest = Color(0xFFE2E8EC),
    outline = Color(0xFF71787E),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8CCEF7),
    onPrimary = Color(0xFF00344F),
    primaryContainer = Color(0xFF004B70),
    onPrimaryContainer = Color(0xFFCBE6F7),
    secondaryContainer = Color(0xFF374955),
    onSecondaryContainer = Color(0xFFD3E5F3),
    background = Color(0xFF101417),
    onBackground = Color(0xFFDFE3E7),
    surface = Color(0xFF101417),
    onSurface = Color(0xFFDFE3E7),
    surfaceVariant = Color(0xFF41484D),
    onSurfaceVariant = Color(0xFFC1C7CE),
    surfaceContainerHigh = Color(0xFF1F2529),
    surfaceContainerHighest = Color(0xFF262C31),
    outline = Color(0xFF8B9198),
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}
