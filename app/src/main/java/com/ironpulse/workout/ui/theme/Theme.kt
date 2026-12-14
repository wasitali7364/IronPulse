package com.ironpulse.workout.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object IronColors {
    val Obsidian = Color(0xFF0D0F12)
    val Graphite = Color(0xFF171A21)
    val SlateSurface = Color(0xFF1E222B)
    val Hairline = Color(0xFF2A303C)
    val VoltLime = Color(0xFFC8FF00)
    val VoltMuted = Color(0xFF283308)
    val CrispWhite = Color(0xFFF5F7FA)
    val SteelGray = Color(0xFF9AA3B2)
    val CoralAlert = Color(0xFFFF6B4A)
    val CoralMuted = Color(0xFF331B16)
    val Emerald = Color(0xFF34D399)
}

private val IronDarkScheme = darkColorScheme(
    primary = IronColors.VoltLime,
    onPrimary = IronColors.Obsidian,
    primaryContainer = IronColors.VoltMuted,
    onPrimaryContainer = IronColors.VoltLime,
    secondary = IronColors.SteelGray,
    onSecondary = IronColors.Obsidian,
    background = IronColors.Obsidian,
    onBackground = IronColors.CrispWhite,
    surface = IronColors.Graphite,
    onSurface = IronColors.CrispWhite,
    surfaceVariant = IronColors.SlateSurface,
    onSurfaceVariant = IronColors.SteelGray,
    outline = IronColors.Hairline,
    error = IronColors.CoralAlert
)

private val IronTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 28.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.5).sp,
        color = IronColors.CrispWhite
    ),
    headlineMedium = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp,
        color = IronColors.CrispWhite
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = IronColors.CrispWhite
    ),
    titleMedium = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        color = IronColors.CrispWhite
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = IronColors.CrispWhite
    ),
    bodyMedium = TextStyle(
        fontSize = 13.5.sp,
        lineHeight = 20.sp,
        color = IronColors.SteelGray
    ),
    labelLarge = TextStyle(
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.6.sp
    )
)

@Composable
fun IronPulseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = IronDarkScheme,
        typography = IronTypography,
        content = content
    )
}
