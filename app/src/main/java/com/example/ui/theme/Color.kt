package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// =========================================================================
// Psychological Color Palette (Force-Applied Across Every Screen)
// =========================================================================
val DeepNavyBackground = Color(0xFF0F172A)      // Every screen background
val DarkSlateCard = Color(0xFF1E293B)           // Cards & elevated panels
val DarkSlateElevated = Color(0xFF273449)       // Secondary surfaces / chips
val DarkSlateContainerLow = Color(0xFF162032)   // Subtle recessed strips
val DarkSlateBorder = Color(0xFF334155)         // Crisp card borders
val DarkSlateOutline = Color(0xFF475569)        // Input & divider outlines

val OffWhiteText = Color(0xFFF8FAFC)            // Primary text on dark navy/slate
val MutedSlateText = Color(0xFFCBD5E1)          // High-contrast secondary text

val RoyalBlueStudy = Color(0xFF3B82F6)          // Study / Chat buttons
val RoyalBlueContainer = Color(0xFF1E3A5F)
val OnRoyalBlueContainer = Color(0xFFEFF6FF)

val WarmAmberQuiz = Color(0xFFF59E0B)           // Quizzes / Routine / Streaks
val WarmAmberContainer = Color(0xFF452C07)
val OnWarmAmberContainer = Color(0xFFFEF3C7)

val CoralRedVvi = Color(0xFFEF4444)             // Brahmastra / VVI Sure-Shot tags
val CoralRedContainer = Color(0xFF451A1A)
val OnCoralRedContainer = Color(0xFFFEE2E2)

val EmeraldGreenProgress = Color(0xFF10B981)    // Map Pointing / Progress bars
val EmeraldGreenContainer = Color(0xFF0D3B2E)
val OnEmeraldGreenContainer = Color(0xFFD1FAE5)

// =========================================================================
// Harmonized Shared Semantic Aliases (Preserves Compatibility Across All UI)
// =========================================================================
val AcademicIndigo = RoyalBlueStudy
val AcademicIndigoLight = Color(0xFF60A5FA)
val AcademicIndigoContainer = RoyalBlueContainer
val OnAcademicIndigoContainer = OnRoyalBlueContainer

val TerracottaAccent = WarmAmberQuiz
val TerracottaContainer = WarmAmberContainer
val OnTerracottaContainer = OnWarmAmberContainer

val SageOffline = EmeraldGreenProgress
val SageOfflineContainer = EmeraldGreenContainer
val OnSageOfflineContainer = OnEmeraldGreenContainer

val OnlineCobalt = RoyalBlueStudy
val OnlineCobaltContainer = RoyalBlueContainer
val OnOnlineCobaltContainer = OnRoyalBlueContainer

val WarmIvoryBackground = DeepNavyBackground
val WarmParchmentSurface = DarkSlateCard
val WarmSurfaceVariant = DarkSlateElevated
val WarmOutline = DarkSlateOutline
val SlateInk = OffWhiteText
val MutedInk = MutedSlateText

val MidnightBackground = DeepNavyBackground
val MidnightSurface = DarkSlateCard
val MidnightSurfaceVariant = DarkSlateElevated
val MidnightOutline = DarkSlateOutline
val IndigoSoftLight = Color(0xFF60A5FA)
val TerracottaSoftLight = WarmAmberQuiz
val SageSoftLight = EmeraldGreenProgress
val IvoryText = OffWhiteText
val MutedIvoryText = MutedSlateText

// =========================================================================
// 7 WBBSE Subject Accent Colors (High-Contrast on Dark Slate #1E293B)
// =========================================================================
val SubjectBengaliColor = CoralRedVvi           // Coral Red (#EF4444)
val SubjectEnglishColor = RoyalBlueStudy        // Royal Blue (#3B82F6)
val SubjectMathColor = Color(0xFF60A5FA)        // Bright Academic Royal Blue
val SubjectPhysicalSciColor = Color(0xFF38BDF8) // Laboratory Sky-Cyan
val SubjectLifeSciColor = EmeraldGreenProgress  // Emerald Green (#10B981)
val SubjectHistoryColor = WarmAmberQuiz         // Warm Amber (#F59E0B)
val SubjectGeographyColor = Color(0xFF34D399)   // Cartographic Emerald
