package com.health.knowledge.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Spacing scale (dp). Use these instead of ad-hoc padding and gap values. */
object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp
    val huge = 48.dp

    val screen = 16.dp
    val cardCompact = 12.dp
    val card = 16.dp
    val sectionGapCompact = 12.dp
    val sectionGap = 16.dp
}

/** Corner radius scale (dp). */
object Radius {
    val badge = 6.dp
    val control = 10.dp
    val button = 12.dp
    val compactCard = 14.dp
    val card = 18.dp
    val dialog = 24.dp
    val pillPercent = 50
}

/** Reusable shape instances built from the radius scale. */
val BadgeShape = RoundedCornerShape(Radius.badge)
val ControlShape = RoundedCornerShape(Radius.control)
val ButtonShape = RoundedCornerShape(Radius.button)
val CompactCardShape = RoundedCornerShape(Radius.compactCard)
val CardShape = RoundedCornerShape(Radius.card)
val DialogShape = RoundedCornerShape(Radius.dialog)
val PillShape = RoundedCornerShape(percent = Radius.pillPercent)

/** Single border token: 1dp outlineVariant at 55% opacity. */
val AppBorderWidth = 1.dp
const val AppBorderAlpha = 0.55f

@Composable
fun appBorder(
    color: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = AppBorderAlpha),
    width: androidx.compose.ui.unit.Dp = AppBorderWidth
): BorderStroke = remember(color, width) { BorderStroke(width, color) }

@Composable
fun badgeShape() = RoundedCornerShape(Radius.badge)

@Composable
fun controlShape() = RoundedCornerShape(Radius.control)

@Composable
fun buttonShape() = RoundedCornerShape(Radius.button)

@Composable
fun compactCardShape() = RoundedCornerShape(Radius.compactCard)

@Composable
fun cardShape() = RoundedCornerShape(Radius.card)

@Composable
fun dialogShape() = RoundedCornerShape(Radius.dialog)

@Composable
fun pillShape() = RoundedCornerShape(percent = Radius.pillPercent)
