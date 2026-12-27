package com.mission2027.app.core.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MissionColors = darkColorScheme(
    primary = Color(0xFF37D69A),
    onPrimary = Color(0xFF062117),
    secondaryContainer = Color(0xFF123D32),
    background = Color(0xFF090D18),
    onBackground = Color(0xFFF3F6FC),
    surface = Color(0xFF090D18),
    onSurface = Color(0xFFF3F6FC),
    surfaceContainer = Color(0xFF111827),
    surfaceContainerHighest = Color(0xFF151F30),
    onSurfaceVariant = Color(0xFF8FA0B8),
    outline = Color(0xFF253247),
    error = Color(0xFFF07878),
)

@Composable
fun MissionTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = MissionColors, content = content)
}
