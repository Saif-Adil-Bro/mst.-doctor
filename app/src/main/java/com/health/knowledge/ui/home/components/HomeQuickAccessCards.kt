package com.health.knowledge.ui.home.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AlarmOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.health.knowledge.habit.HabitScheduleCalculator
import com.health.knowledge.ui.theme.appBorder
import com.health.knowledge.ui.theme.AppText
import com.health.knowledge.ui.theme.Spacing
import com.health.knowledge.ui.theme.CardShape
import com.health.knowledge.ui.theme.appColors
import com.health.knowledge.ui.theme.solidOverSurface

/**
 * Two-column responsive quick access cards:
 * Card 1: হাদীস প্ল্যানার (with next alarm time and quick navigation)
 * Card 2: প্রেগন্যান্সি (আগে ও পরে, with mother-baby silhouette watermark)
 */
@Composable
fun HomeQuickAccessCards(
    activeHabitCount: Int,
    nextPostCountdownText: String?,
    onOpenHabitPlanner: () -> Unit,
    onOpenPregnancyPlanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        // Left Card: হ্যাবিট প্ল্যানার
        Card(
            onClick = onOpenHabitPlanner,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .heightIn(min = 98.dp),
            shape = CardShape,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f).solidOverSurface()
            ),
            border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Row: Clock icon + Forward Arrow button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AlarmOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape,
                        modifier = Modifier.size(22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(Spacing.sm))

                // Title and Subtitle grouped closely together without gap
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Text(
                        style = AppText.bodySmallBold,
                        text = "হ্যাবিট প্ল্যানার",
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    val rawAlarmSubtitle = when {
                        !nextPostCountdownText.isNullOrBlank() -> nextPostCountdownText
                        else -> "সকাল ০৮:০০"
                    }
                    val alarmSubtitle = rawAlarmSubtitle.removePrefix("পরের অ্যালার্ম: ")

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(10.dp)
                        )
                        Text(
                            style = AppText.labelSmallSemi,
                            text = alarmSubtitle,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                }
            }
        }

        // Right Card: প্রেগন্যান্সি
        Card(
            onClick = onOpenPregnancyPlanner,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .heightIn(min = 98.dp),
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.appColors.warningContainer),
            border = appBorder(MaterialTheme.appColors.warning.copy(alpha = 0.35f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Mother-Child silhouette watermark in bottom right
                MotherChildWatermark(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(width = 38.dp, height = 38.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top Row: Pregnancy icon + Forward Arrow button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            shape = CircleShape,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🤰", style = AppText.bodyMedium)
                            }
                        }

                        Surface(
                            color = MaterialTheme.appColors.warningContainer,
                            shape = CircleShape,
                            modifier = Modifier.size(22.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.appColors.warning,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(Spacing.sm))

                    // Title and Subtitle grouped closely together without gap
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        Text(
                            style = AppText.bodySmallBold,
                            text = "প্রেগন্যান্সি",
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            style = AppText.labelSmall,
                            text = "আগে ও পরে",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * Draws a soft silhouette watermark of mother and baby in the bottom right corner.
 */
@Composable
private fun MotherChildWatermark(modifier: Modifier = Modifier) {
    val warning = MaterialTheme.appColors.warning
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Mother head
        drawCircle(
            color = warning.copy(alpha = 0.12f),
            radius = w * 0.18f,
            center = androidx.compose.ui.geometry.Offset(w * 0.75f, h * 0.35f)
        )

        // Mother body profile arc
        val motherBody = Path().apply {
            moveTo(w * 0.60f, h)
            cubicTo(
                w * 0.55f, h * 0.70f,
                w * 0.65f, h * 0.50f,
                w * 0.75f, h * 0.50f
            )
            cubicTo(
                w * 0.90f, h * 0.50f,
                w * 0.98f, h * 0.75f,
                w, h
            )
            close()
        }
        drawPath(motherBody, color = warning.copy(alpha = 0.10f))

        // Baby head
        drawCircle(
            color = warning.copy(alpha = 0.12f),
            radius = w * 0.11f,
            center = androidx.compose.ui.geometry.Offset(w * 0.45f, h * 0.62f)
        )
    }
}
