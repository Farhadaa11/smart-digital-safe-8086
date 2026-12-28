package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val LabDarkColorScheme = darkColorScheme(
    primary = CyanAccent,
    onPrimary = OnCyan,
    primaryContainer = CyanContainer,
    onPrimaryContainer = CyanAccent,
    secondary = AmberAccent,
    onSecondary = OnAmber,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = AmberAccent,
    tertiary = SafeGreen,
    onTertiary = OnCyan,
    tertiaryContainer = SafeGreenContainer,
    onTertiaryContainer = SafeGreen,
    error = AlertRed,
    onError = TextPrimary,
    errorContainer = AlertRedContainer,
    onErrorContainer = AlertRed,
    background = LabBgDeep,
    onBackground = TextPrimary,
    surface = LabSurface,
    onSurface = TextPrimary,
    surfaceVariant = LabSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = LabBgDeep,
    surfaceContainerLow = LabSurface,
    surfaceContainer = LabSurfaceVariant,
    surfaceContainerHigh = LabSurfaceHigh,
    surfaceContainerHighest = LabOutline,
    outline = LabOutline,
    outlineVariant = LabOutlineSubtle
)

val LabShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SmartSafeTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = LabDarkColorScheme,
            typography = AppTypography,
            shapes = LabShapes,
            content = content
        )
    }
}
