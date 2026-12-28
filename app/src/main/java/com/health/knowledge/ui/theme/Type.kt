package com.health.knowledge.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.health.knowledge.R

/**
 * Authentic SolaimanLipi Unicode font family for Bengali typography.
 * Applied universally as the default font across the entire application.
 */
val SolaimanLipi = FontFamily(
    Font(R.font.solaiman_lipi, FontWeight.Normal),
    Font(R.font.solaiman_lipi, FontWeight.Medium),
    Font(R.font.solaiman_lipi, FontWeight.SemiBold),
    Font(R.font.solaiman_lipi, FontWeight.Bold)
)

/**
 * Offline-bundled Amiri Naskh font family for Arabic script (Quranic verses, Hadith, Duas, Tibbe Nabawi names).
 * Applied strictly to Arabic script blocks and runs; Bengali typography remains on SolaimanLipi.
 */
val AmiriFontFamily = FontFamily(
    Font(R.font.amiri, FontWeight.Normal),
    Font(R.font.amiri, FontWeight.Medium),
    Font(R.font.amiri_bold, FontWeight.SemiBold),
    Font(R.font.amiri_bold, FontWeight.Bold)
)

val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = SolaimanLipi,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 43.sp,
        letterSpacing = 0.sp
    ),
    displayMedium = TextStyle(
        fontFamily = SolaimanLipi,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 38.sp,
        letterSpacing = 0.sp
    ),
    displaySmall = TextStyle(
        fontFamily = SolaimanLipi,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = SolaimanLipi,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = SolaimanLipi,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 27.sp,
        letterSpacing = 0.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = SolaimanLipi,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp
    ),
    titleLarge = TextStyle(
        fontFamily = SolaimanLipi,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = SolaimanLipi,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),
    titleSmall = TextStyle(
        fontFamily = SolaimanLipi,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = SolaimanLipi,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.2.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = SolaimanLipi,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.2.sp
    ),
    bodySmall = TextStyle(
        fontFamily = SolaimanLipi,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.15.sp
    ),
    labelLarge = TextStyle(
        fontFamily = SolaimanLipi,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = SolaimanLipi,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.15.sp
    ),
    labelSmall = TextStyle(
        fontFamily = SolaimanLipi,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.15.sp
    )
)

/**
 * Named text styles derived only from AppTypography.
 * Screens use these instead of ad-hoc fontSize / FontWeight values.
 */
object AppText {
    val labelSmall = AppTypography.labelSmall
    val labelSmallSemi = AppTypography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
    val labelSmallBold = AppTypography.labelSmall.copy(fontWeight = FontWeight.Bold)
    val bodySmall = AppTypography.bodySmall
    val bodySmallSemi = AppTypography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
    val bodySmallBold = AppTypography.bodySmall.copy(fontWeight = FontWeight.Bold)
    val labelLarge = AppTypography.labelLarge
    val labelMedium = AppTypography.labelMedium
    val labelMediumBold = AppTypography.labelMedium.copy(fontWeight = FontWeight.Bold)
    val bodyMedium = AppTypography.bodyMedium
    val bodyMediumSemi = AppTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
    val bodyMediumBold = AppTypography.bodyMedium.copy(fontWeight = FontWeight.Bold)
    val titleSmall = AppTypography.titleSmall
    val titleSmallBold = AppTypography.titleSmall.copy(fontWeight = FontWeight.Bold)
    val bodyLarge = AppTypography.bodyLarge
    val bodyLargeBold = AppTypography.bodyLarge.copy(fontWeight = FontWeight.Bold)
    val titleMedium = AppTypography.titleMedium
    val titleMediumBold = AppTypography.titleMedium.copy(fontWeight = FontWeight.Bold)
    val titleLarge = AppTypography.titleLarge
    val titleLargeSemi = AppTypography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
    val headlineMedium = AppTypography.headlineMedium
    val headlineMediumBold = AppTypography.headlineMedium.copy(fontWeight = FontWeight.Bold)
    val headlineLarge = AppTypography.headlineLarge
    val displaySmall = AppTypography.displaySmall
    val displayMedium = AppTypography.displayMedium
    val displayLarge = AppTypography.displayLarge
    val emojiLarge = AppTypography.displayLarge.copy(fontSize = 44.sp, lineHeight = 48.sp)
    val arabicLarge = AppTypography.headlineLarge.copy(
        fontFamily = AmiriFontFamily,
        lineHeight = 38.sp
    )
}
