package com.real1editor.enough.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

object EnoughShapes {
    val Card = RoundedCornerShape(20.dp)
    val Button = RoundedCornerShape(16.dp)
    val Pill = RoundedCornerShape(50)
}

private val EnoughMaterialShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = EnoughShapes.Button,
    large = EnoughShapes.Card,
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun EnoughTheme(content: @Composable () -> Unit) {
    val colorScheme = darkColorScheme(
        primary = Accent,
        onPrimary = OnBackground,
        primaryContainer = AccentSoft,
        onPrimaryContainer = OnBackground,
        secondary = Emerald,
        onSecondary = Background,
        secondaryContainer = EmeraldSoft,
        onSecondaryContainer = OnBackground,
        tertiary = Amber,
        onTertiary = Background,
        tertiaryContainer = AmberSoft,
        onTertiaryContainer = OnBackground,
        background = Background,
        onBackground = OnBackground,
        surface = Surface,
        onSurface = OnBackground,
        surfaceVariant = SurfaceElevated,
        onSurfaceVariant = Muted,
        error = Coral,
        onError = OnBackground,
        errorContainer = CoralSoft,
        onErrorContainer = OnBackground,
        outline = Border,
        outlineVariant = Border,
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = EnoughTypography,
        shapes = EnoughMaterialShapes,
        content = content,
    )
}
