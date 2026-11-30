package com.real1editor.enough.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Base = Typography()

/** Merge into any style when the value is a timer, budget, or count. */
val TabularNumberStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontFeatureSettings = "tnum",
)

val EnoughTypography = Typography(
    displayLarge = Base.displayLarge.copy(
        fontSize = 40.sp,
        lineHeight = 44.sp,
        fontWeight = FontWeight.W700,
        letterSpacing = (-1.4).sp,
    ),
    displayMedium = Base.displayMedium.copy(
        fontSize = 34.sp,
        lineHeight = 38.sp,
        fontWeight = FontWeight.W700,
        letterSpacing = (-1.2).sp,
    ),
    headlineLarge = Base.headlineLarge.copy(
        fontSize = 28.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.W700,
        letterSpacing = (-0.8).sp,
    ),
    headlineMedium = Base.headlineMedium.copy(
        fontSize = 24.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.W700,
        letterSpacing = (-0.6).sp,
    ),
    titleLarge = Base.titleLarge.copy(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.W700,
        letterSpacing = (-0.3).sp,
    ),
    titleMedium = Base.titleMedium.copy(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.W600,
    ),
    bodyLarge = Base.bodyLarge.copy(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.W400,
    ),
    bodyMedium = Base.bodyMedium.copy(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.W400,
    ),
    bodySmall = Base.bodySmall.copy(
        fontSize = 12.sp,
        lineHeight = 17.sp,
        fontWeight = FontWeight.W400,
    ),
    labelLarge = Base.labelLarge.copy(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.W700,
    ),
    labelMedium = Base.labelMedium.copy(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.W600,
    ),
    labelSmall = Base.labelSmall.copy(
        fontSize = 11.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.W600,
    ),
)
