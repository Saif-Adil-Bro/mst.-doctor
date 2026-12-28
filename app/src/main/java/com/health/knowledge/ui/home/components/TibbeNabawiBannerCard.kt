package com.health.knowledge.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.health.knowledge.habit.HabitScheduleCalculator
import com.health.knowledge.ui.theme.appBorder
import com.health.knowledge.ui.theme.AppText
import com.health.knowledge.ui.theme.Spacing
import com.health.knowledge.ui.theme.CompactCardShape
import com.health.knowledge.ui.theme.CardShape
import com.health.knowledge.ui.theme.PillShape
import com.health.knowledge.ui.theme.solidOverSurface

/**
 * Tibbe Nabawi Horizontal Promotional Banner Card
 * Displays dynamic actual count badge, botanical icon, and subtitle.
 */
@Composable
fun TibbeNabawiBannerCard(
    count: Int,
    onOpenTibbeNabawi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val emeraldPrimary = MaterialTheme.colorScheme.primary
    val cardBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f).solidOverSurface()
    val borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)

    Card(
        onClick = onOpenTibbeNabawi,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = appBorder(borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                // Botanical Leaf Box
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CompactCardShape,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(style = AppText.headlineLarge, text = "🌿")
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        Text(
                            style = AppText.titleMediumBold,
                            text = "তিব্বে নববী",
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (count > 0) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                shape = PillShape
                            ) {
                                Text(
                                    style = AppText.labelSmallBold,
                                    text = "${HabitScheduleCalculator.toBengaliDigits(count.toString())}টি",
                                    color = emeraldPrimary,
                                    modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Text(
                        style = AppText.labelSmall,
                        text = "হাদীস ও সুন্নাহভিত্তিক স্বাস্থ্য, ভেষজ ও রোগের চিকিৎসা",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Right Arrow Indicator
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = emeraldPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
