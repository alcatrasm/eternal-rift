package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

private val EternalRiftColorScheme = darkColorScheme(
    primary = RiftGold,
    onPrimary = RiftVoidBg,
    primaryContainer = RiftPanelElevated,
    onPrimaryContainer = RiftGold,
    secondary = RiftEssence,
    onSecondary = RiftTextPrimary,
    secondaryContainer = RiftEssenceDim,
    onSecondaryContainer = RiftTextPrimary,
    tertiary = AstralCyan,
    onTertiary = RiftVoidBg,
    tertiaryContainer = AstralCyanDim,
    onTertiaryContainer = RiftTextPrimary,
    background = RiftVoidBg,
    onBackground = RiftTextPrimary,
    surface = RiftSecondaryBg,
    onSurface = RiftTextPrimary,
    surfaceVariant = RiftPanel,
    onSurfaceVariant = RiftTextSecondary,
    outline = RiftBorder,
    error = RiftWarning,
    onError = RiftVoidBg
)

private val HighContrastColorScheme = darkColorScheme(
    primary = HighContrastGold,
    onPrimary = HighContrastBg,
    primaryContainer = HighContrastSurface,
    onPrimaryContainer = HighContrastGold,
    secondary = RiftEssence,
    onSecondary = HighContrastBorder,
    secondaryContainer = RiftEssenceDim,
    onSecondaryContainer = HighContrastBorder,
    tertiary = HighContrastCyan,
    onTertiary = HighContrastBg,
    background = HighContrastBg,
    onBackground = HighContrastBorder,
    surface = HighContrastSurface,
    onSurface = HighContrastBorder,
    surfaceVariant = HighContrastSurface,
    onSurfaceVariant = HighContrastBorder,
    outline = HighContrastBorder,
    error = RiftWarning,
    onError = HighContrastBg
)

val EternalRiftShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

data class AccessibilityThemeConfig(
    val highContrast: Boolean = false,
    val reducedMotion: Boolean = false,
    val colorblindIndicators: Boolean = false
)

val LocalAccessibilityConfig = staticCompositionLocalOf { AccessibilityThemeConfig() }

@Composable
fun EternalRiftTheme(
    highContrast: Boolean = false,
    reducedMotion: Boolean = false,
    colorblindIndicators: Boolean = false,
    content: @Composable () -> Unit
) {
    val scheme = if (highContrast) HighContrastColorScheme else EternalRiftColorScheme
    CompositionLocalProvider(
        LocalAccessibilityConfig provides AccessibilityThemeConfig(
            highContrast = highContrast,
            reducedMotion = reducedMotion,
            colorblindIndicators = colorblindIndicators
        )
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = EternalRiftTypography,
            shapes = EternalRiftShapes,
            content = content
        )
    }
}
