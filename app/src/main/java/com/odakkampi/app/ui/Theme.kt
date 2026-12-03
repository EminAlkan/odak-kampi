package com.odakkampi.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Indigo = Color(0xFF4F46E5)
val Amber = Color(0xFFF59E0B)
val Leaf = Color(0xFF16A34A)
val Withered = Color(0xFFA16207)

private val Light = lightColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E0FF),
    onPrimaryContainer = Color(0xFF1B1A6E),
    secondary = Amber,
    onSecondary = Color(0xFF1B1A2E),
    secondaryContainer = Color(0xFFFFF1D6),
    onSecondaryContainer = Color(0xFF7A4A00),
    background = Color(0xFFF6F5FB),
    onBackground = Color(0xFF1B1A2E),
    surface = Color(0xFFF6F5FB),
    onSurface = Color(0xFF1B1A2E),
    surfaceContainer = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceVariant = Color(0xFFE6E5F2),
    onSurfaceVariant = Color(0xFF5B5A70),
    outline = Color(0xFFB9B7CC),
    outlineVariant = Color(0xFFE6E5F2)
)

private val Dark = darkColorScheme(
    primary = Color(0xFFA5A8FF),
    onPrimary = Color(0xFF1B1A6E),
    primaryContainer = Color(0xFF2F2C7A),
    onPrimaryContainer = Color(0xFFE0E0FF),
    secondary = Color(0xFFFBBF24),
    onSecondary = Color(0xFF1B1A2E),
    secondaryContainer = Color(0xFF4A3300),
    onSecondaryContainer = Color(0xFFFFE2A8),
    background = Color(0xFF121220),
    onBackground = Color(0xFFE6E5F2),
    surface = Color(0xFF121220),
    onSurface = Color(0xFFE6E5F2),
    surfaceContainer = Color(0xFF1E1E32),
    surfaceContainerLow = Color(0xFF1E1E32),
    surfaceContainerHigh = Color(0xFF26263C),
    surfaceVariant = Color(0xFF2A2A40),
    onSurfaceVariant = Color(0xFFB9B7CC),
    outline = Color(0xFF5B5A70),
    outlineVariant = Color(0xFF2A2A40)
)

@Composable
fun OdakTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) Dark else Light,
        content = content
    )
}
