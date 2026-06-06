package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.graphics.Color

private val TerminalDarkColorScheme = darkColorScheme(
    primary = Color(0xFF00FF66),
    secondary = Color(0xFF00FF66),
    tertiary = Color(0xFF88FFB2),
    background = Color(0xFF000000),
    surface = Color(0xFF0B0B0B),
    onPrimary = Color(0xFF000000),
    onSecondary = Color(0xFF000000),
    onTertiary = Color(0xFF000000),
    onBackground = Color(0xFF00FF66),
    onSurface = Color(0xFF00FF66)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF00562D),
    secondary = Color(0xFF00562D),
    background = Color(0xFFF7FFF9),
    surface = Color(0xFFEFFFF3),
    onPrimary = Color.White,
    onBackground = Color(0xFF001F0D),
    onSurface = Color(0xFF001F0D)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force Dark mode for terminal aesthetic
    dynamicColor: Boolean = false, // Disable dynamic colors to keep green monochrome intact
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) TerminalDarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
