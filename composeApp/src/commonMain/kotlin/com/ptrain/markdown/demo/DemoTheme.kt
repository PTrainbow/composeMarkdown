package com.ptrain.markdown.demo

import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

internal val DemoColors = lightColorScheme(
    primary = Color(0xFF146B65),
    onPrimary = Color.White,
    secondary = Color(0xFFB24E35),
    background = Color(0xFFFAFAF8),
    surface = Color.White,
    surfaceVariant = Color(0xFFE9EEEC),
    outline = Color(0xFF9BA7A3),
)

internal val DemoDarkColors = darkColorScheme(
    primary = Color(0xFF66C2B8),
    onPrimary = Color(0xFF003733),
    secondary = Color(0xFFFFB59E),
    background = Color(0xFF17171C),
    surface = Color(0xFF1E1E24),
    surfaceVariant = Color(0xFF2D2D36),
    outline = Color(0xFF8D9199),
)
