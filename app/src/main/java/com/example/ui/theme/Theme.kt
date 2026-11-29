package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Force-applied Psychological Color Palette across every screen in EduAI Class 10:
 * - Screen Background: Deep Navy Blue (#0F172A)
 * - Cards / Surfaces: Dark Slate (#1E293B) with Off-White (#F8FAFC) text
 * - Study / Chat Actions (Primary): Royal Blue (#3B82F6)
 * - Quizzes / Routine (Secondary): Warm Amber (#F59E0B)
 * - Map Pointing / Progress Bars (Tertiary): Emerald Green (#10B981)
 * - Brahmastra VVI Tags / Alerts (Error): Coral Red (#EF4444)
 */
private val EduAiPsychologicalColorScheme = darkColorScheme(
    primary = RoyalBlueStudy,
    onPrimary = OffWhiteText,
    primaryContainer = RoyalBlueContainer,
    onPrimaryContainer = OnRoyalBlueContainer,
    secondary = WarmAmberQuiz,
    onSecondary = DeepNavyBackground,
    secondaryContainer = WarmAmberContainer,
    onSecondaryContainer = OnWarmAmberContainer,
    tertiary = EmeraldGreenProgress,
    onTertiary = DeepNavyBackground,
    tertiaryContainer = EmeraldGreenContainer,
    onTertiaryContainer = OnEmeraldGreenContainer,
    error = CoralRedVvi,
    onError = OffWhiteText,
    errorContainer = CoralRedContainer,
    onErrorContainer = OnCoralRedContainer,
    background = DeepNavyBackground,
    onBackground = OffWhiteText,
    surface = DarkSlateCard,
    onSurface = OffWhiteText,
    surfaceVariant = DarkSlateElevated,
    onSurfaceVariant = MutedSlateText,
    surfaceTint = RoyalBlueStudy,
    surfaceContainerLowest = DeepNavyBackground,
    surfaceContainerLow = DarkSlateContainerLow,
    surfaceContainer = DarkSlateCard,
    surfaceContainerHigh = DarkSlateElevated,
    surfaceContainerHighest = DarkSlateBorder,
    outline = DarkSlateOutline,
    outlineVariant = DarkSlateBorder,
    inverseSurface = OffWhiteText,
    inverseOnSurface = DeepNavyBackground,
    inversePrimary = Color(0xFF1D4ED8),
    scrim = Color(0xCC020617)
)

val EduAiShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EduAiTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    // Force-apply the Psychological Color Palette across every screen regardless of system theme
    MaterialTheme(
        colorScheme = EduAiPsychologicalColorScheme,
        typography = EduAiTypography,
        shapes = EduAiShapes,
        content = content
    )
}
