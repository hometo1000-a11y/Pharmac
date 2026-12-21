package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PremiumLightColorScheme = lightColorScheme(
    primary = CoralPrimary,
    onPrimary = SurfaceWhite,
    primaryContainer = CoralSoft,
    onPrimaryContainer = CoralDark,
    secondary = EmeraldSavings,
    onSecondary = SurfaceWhite,
    secondaryContainer = EmeraldSoft,
    onSecondaryContainer = EmeraldSavings,
    tertiary = PurpleAccent,
    onTertiary = SurfaceWhite,
    tertiaryContainer = PurpleSoft,
    onTertiaryContainer = RoyalPurple,
    background = BackgroundWarm,
    onBackground = DeepNavy,
    surface = SurfaceWhite,
    onSurface = DeepNavy,
    surfaceVariant = SurfaceTint,
    onSurfaceVariant = NavyMuted,
    outline = OutlineLight,
    outlineVariant = OutlineLight,
)

private val PremiumAdminDarkScheme = darkColorScheme(
    primary = CoralBright,
    onPrimary = SurfaceWhite,
    primaryContainer = CoralDark,
    onPrimaryContainer = CoralSoft,
    secondary = EmeraldBright,
    onSecondary = AdminBg,
    secondaryContainer = AdminCard,
    onSecondaryContainer = EmeraldBright,
    tertiary = AdminCyan,
    onTertiary = AdminBg,
    tertiaryContainer = AdminCard,
    onTertiaryContainer = AdminCyan,
    background = AdminBg,
    onBackground = AdminTextPrimary,
    surface = AdminSurface,
    onSurface = AdminTextPrimary,
    surfaceVariant = AdminCard,
    onSurfaceVariant = AdminTextSecondary,
    outline = AdminBorder,
    outlineVariant = AdminBorder,
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PremiumRxTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) PremiumAdminDarkScheme else PremiumLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
