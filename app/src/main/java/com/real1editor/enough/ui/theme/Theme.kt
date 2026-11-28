package com.real1editor.enough.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

@Composable
fun EnoughTheme(content: @Composable () -> Unit) {
    val colorScheme = darkColorScheme(
        primary = Accent,
        onPrimary = OnBackground,
        primaryContainer = Accent,
        onPrimaryContainer = OnBackground,
        secondary = Muted,
        onSecondary = OnBackground,
        background = Background,
        onBackground = OnBackground,
        surface = Surface,
        onSurface = OnBackground,
        surfaceVariant = Surface,
        onSurfaceVariant = Muted,
        error = Warning,
        onError = OnBackground,
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = EnoughTypography,
        content = content,
    )
}
