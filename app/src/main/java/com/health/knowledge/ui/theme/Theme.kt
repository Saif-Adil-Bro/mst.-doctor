package com.health.knowledge.ui.theme

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.core.view.WindowCompat
import com.health.knowledge.util.UserPreferencesManager

// Deep Emerald Islamic-natural healthcare palette
val HealthGreen = Color(0xFF006B3C)
val HealthGreenLight = Color(0xFF2E8B57)
val HealthGreenBright = Color(0xFF81C784)
val HealthGreenDark = Color(0xFF004D2C)
val HealthGreenContainer = Color(0xFFE0F2E9)
val HealthGreenOnContainer = Color(0xFF00381E)

val HealthAmber = Color(0xFFD4AF37)
val HealthAmberLight = Color(0xFFFFD54F)
val HealthAmberContainer = Color(0xFFFFF8E1)

val SurfaceLight = Color(0xFFFFFFFF)
val BackgroundLight = Color(0xFFF7FAF7)
val SurfaceDark = Color(0xFF121212)

// Soft Sepia reading palette (warm parchment)
val SepiaPrimary = Color(0xFF4A6B3B)
val SepiaPrimaryContainer = Color(0xFFDCE6C8)
val SepiaOnPrimaryContainer = Color(0xFF1E3314)
val SepiaSecondary = Color(0xFF9E5A1A)
val SepiaSecondaryContainer = Color(0xFFF3DEC3)
val SepiaBackground = Color(0xFFF5ECD9)
val SepiaSurface = Color(0xFFFAF3E3)
val SepiaSurfaceVariant = Color(0xFFEAE0C8)
val SepiaOnSurface = Color(0xFF2E241D)
val SepiaOnSurfaceVariant = Color(0xFF5C4B3E)

private val LightColorScheme = lightColorScheme(
    primary = HealthGreen,
    onPrimary = Color.White,
    primaryContainer = HealthGreenContainer,
    onPrimaryContainer = HealthGreenOnContainer,
    inversePrimary = Color(0xFF7FD8A6),
    secondary = HealthAmber,
    onSecondary = Color(0xFF1F1A00),
    secondaryContainer = HealthAmberContainer,
    onSecondaryContainer = Color(0xFF4A3500),
    tertiary = Color(0xFF6F5B1E),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF3E5B8),
    onTertiaryContainer = Color(0xFF2A2000),
    background = BackgroundLight,
    onBackground = Color(0xFF1A1A1A),
    surface = SurfaceLight,
    onSurface = Color(0xFF1A1A1A),
    surfaceVariant = Color(0xFFEBF3EC),
    onSurfaceVariant = Color(0xFF425244),
    surfaceTint = HealthGreen,
    inverseSurface = Color(0xFF1E2D1F),
    inverseOnSurface = Color(0xFFE8F5E9),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    outline = Color(0xFFB4C6B6),
    outlineVariant = Color(0xFFD8E4D9),
    scrim = Color.Black,
    surfaceBright = Color(0xFFFBFDFB),
    surfaceDim = Color(0xFFEDF2ED),
    surfaceContainer = Color(0xFFF1F6F1),
    surfaceContainerHigh = Color(0xFFEBF1EC),
    surfaceContainerHighest = Color(0xFFE5ECE6),
    surfaceContainerLow = Color(0xFFF6FAF6),
    surfaceContainerLowest = Color.White
)

private val SepiaColorScheme = lightColorScheme(
    primary = SepiaPrimary,
    onPrimary = Color.White,
    primaryContainer = SepiaPrimaryContainer,
    onPrimaryContainer = SepiaOnPrimaryContainer,
    inversePrimary = Color(0xFFB8D69E),
    secondary = SepiaSecondary,
    onSecondary = Color.White,
    secondaryContainer = SepiaSecondaryContainer,
    onSecondaryContainer = Color(0xFF3A2208),
    tertiary = Color(0xFF7A4E12),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF0DCB8),
    onTertiaryContainer = Color(0xFF2E1F0A),
    background = SepiaBackground,
    onBackground = SepiaOnSurface,
    surface = SepiaSurface,
    onSurface = SepiaOnSurface,
    surfaceVariant = SepiaSurfaceVariant,
    onSurfaceVariant = SepiaOnSurfaceVariant,
    surfaceTint = SepiaPrimary,
    inverseSurface = Color(0xFF33291F),
    inverseOnSurface = Color(0xFFFAF3E3),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF7DAD4),
    onErrorContainer = Color(0xFF410E0B),
    outline = Color(0xFFB8A890),
    outlineVariant = Color(0xFFD8CBB5),
    scrim = Color.Black,
    surfaceBright = Color(0xFFFDF8EC),
    surfaceDim = Color(0xFFEFE5D1),
    surfaceContainer = Color(0xFFF7EEDC),
    surfaceContainerHigh = Color(0xFFF2E8D5),
    surfaceContainerHighest = Color(0xFFECE2CE),
    surfaceContainerLow = Color(0xFFFBF4E5),
    surfaceContainerLowest = Color(0xFFFFFBF2)
)

private val DarkColorScheme = darkColorScheme(
    primary = HealthGreenBright,
    onPrimary = Color(0xFF003909),
    primaryContainer = HealthGreenDark,
    onPrimaryContainer = HealthGreenContainer,
    inversePrimary = HealthGreen,
    secondary = HealthAmberLight,
    onSecondary = Color(0xFF1F1A00),
    secondaryContainer = Color(0xFF4A3A00),
    onSecondaryContainer = Color(0xFFFFE8A3),
    tertiary = Color(0xFFE3C56A),
    onTertiary = Color(0xFF2B2200),
    tertiaryContainer = Color(0xFF574614),
    onTertiaryContainer = Color(0xFFF8E6A8),
    background = SurfaceDark,
    onBackground = Color(0xFFE8F5E9),
    surface = SurfaceDark,
    onSurface = Color(0xFFE8F5E9),
    surfaceVariant = Color(0xFF1E2D1F),
    onSurfaceVariant = Color(0xFFB6C9B7),
    surfaceTint = HealthGreenBright,
    inverseSurface = Color(0xFFE8F5E9),
    inverseOnSurface = Color(0xFF1A1A1A),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    outline = Color(0xFF3E5240),
    outlineVariant = Color(0xFF2B3B2D),
    scrim = Color.Black,
    surfaceBright = Color(0xFF242A24),
    surfaceDim = SurfaceDark,
    surfaceContainer = Color(0xFF191F19),
    surfaceContainerHigh = Color(0xFF222A22),
    surfaceContainerHighest = Color(0xFF2B342B),
    surfaceContainerLow = Color(0xFF161B16),
    surfaceContainerLowest = Color(0xFF0D0F0D)
)

/**
 * Returns an exact 1px Dp value for crisp, lightweight 1px borders across all screen densities.
 */
@Composable
fun onePxDp(): Dp = with(LocalDensity.current) { 1f.toDp() }

/**
 * Standard 1px subtle border for cards and surfaces.
 */
@Composable
fun onePxBorder(color: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)): BorderStroke {
    val dp = onePxDp()
    return remember(dp, color) { BorderStroke(width = dp, color = color) }
}

/**
 * Blends a translucent color onto the current theme surface so that Card containerColors
 * remain 100% opaque (eliminating hardware shadow inner-frame artifacts on Android).
 */
@Composable
fun Color.solidOverSurface(): Color = this.compositeOver(MaterialTheme.colorScheme.surface)

@Composable
fun HealthKnowledgeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeMode: String = UserPreferencesManager.THEME_SYSTEM,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        UserPreferencesManager.THEME_SEPIA -> SepiaColorScheme
        UserPreferencesManager.THEME_DARK -> DarkColorScheme
        UserPreferencesManager.THEME_LIGHT -> LightColorScheme
        else -> if (darkTheme) DarkColorScheme else LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val statusBarColor = colorScheme.primary
            val navBarColor = colorScheme.surface
            window.statusBarColor = statusBarColor.toArgb()
            window.navigationBarColor = navBarColor.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            // Dark icons on light bar, light icons on dark bar (threshold ~0.179 for best contrast).
            controller.isAppearanceLightStatusBars = statusBarColor.luminance() > 0.179f
            controller.isAppearanceLightNavigationBars = navBarColor.luminance() > 0.179f
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalTextStyle provides androidx.compose.material3.LocalTextStyle.current.copy(
                fontFamily = SolaimanLipi,
                lineHeight = TextUnit.Unspecified
            )
        ) {
            content()
        }
    }
}
