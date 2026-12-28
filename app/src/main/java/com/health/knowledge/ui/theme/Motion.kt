package com.health.knowledge.ui.theme

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/**
 * Shared motion tokens for subtle, consistent transitions across the app.
 * Infinite transitions are strictly reserved for loading / shimmer states.
 */
object AppMotion {
    const val FAST_MS: Int = 160
    const val MEDIUM_MS: Int = 240
    const val STANDARD_MS: Int = 300
    const val EMPHASIZED_MS: Int = 380
    const val LOADING_PULSE_MS: Int = 900
    const val SHIMMER_MS: Int = 1100

    val StandardEasing: Easing = FastOutSlowInEasing
    val ShimmerEasing: Easing = LinearEasing

    fun <T> fastTween(easing: Easing = StandardEasing): TweenSpec<T> =
        tween(durationMillis = FAST_MS, easing = easing)

    fun <T> mediumTween(easing: Easing = StandardEasing): TweenSpec<T> =
        tween(durationMillis = MEDIUM_MS, easing = easing)

    fun <T> standardTween(easing: Easing = StandardEasing): TweenSpec<T> =
        tween(durationMillis = STANDARD_MS, easing = easing)

    fun <T> emphasizedTween(easing: Easing = StandardEasing): TweenSpec<T> =
        tween(durationMillis = EMPHASIZED_MS, easing = easing)

    fun <T> gentleSpring(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow
    )
}
