package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val IndianCopyColorScheme = lightColorScheme(
    primary = BrandInk,
    onPrimary = CardSurface,
    primaryContainer = SoftInkTint,
    onPrimaryContainer = BrandInk,
    secondary = AccentBudh,
    onSecondary = CardSurface,
    secondaryContainer = SoftBudhTint,
    onSecondaryContainer = AccentBudh,
    tertiary = AccentCta,
    onTertiary = CardSurface,
    tertiaryContainer = SoftCtaTint,
    onTertiaryContainer = AccentCta,
    background = BgPaper,
    onBackground = QuestionInk,
    surface = CardSurface,
    onSurface = QuestionInk,
    surfaceVariant = SoftPaperTint,
    onSurfaceVariant = MutedInk,
    outline = RuleLine,
    outlineVariant = SubtleBorder,
    error = WrongInk,
    onError = CardSurface,
    errorContainer = SoftWrongTint,
    onErrorContainer = WrongInk,
)

val CopyShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun CopyNotesTheme(content: @Composable () -> Unit) {
    // Always calm warm-paper Indian study copy theme (no dark or neon mode per specification)
    MaterialTheme(
        colorScheme = IndianCopyColorScheme,
        typography = CopyTypography,
        shapes = CopyShapes,
        content = content,
    )
}
