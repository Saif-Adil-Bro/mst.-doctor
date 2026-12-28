package com.health.knowledge.ui.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.health.knowledge.R
import com.health.knowledge.domain.model.Article
import com.health.knowledge.ui.theme.appBorder
import com.health.knowledge.ui.theme.AppText
import com.health.knowledge.ui.theme.Spacing
import com.health.knowledge.ui.theme.CardShape
import com.health.knowledge.ui.theme.CompactCardShape
import com.health.knowledge.ui.theme.ControlShape
import com.health.knowledge.ui.theme.PillShape
import com.health.knowledge.ui.theme.Radius
import com.health.knowledge.ui.theme.solidOverSurface

/**
 * Featured Daily Health / Tibbe Nabawi Tip Card
 * Designed with a premium light mint/cream container, balanced text and image layout,
 * time and category badges, and dynamic CTA button.
 */
@Composable
fun PremiumDailyTipCard(
    article: Article,
    reminderEnabled: Boolean,
    reminderTimeText: String,
    onReadClick: () -> Unit,
    onNextTipClick: () -> Unit,
    onToggleReminder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isTibbe = article.id < 0 || article.categories.contains("তিব্বে নববী")
    val badgeTitle = if (isTibbe) "🌿 আজকের তিব্বে নববী টিপস" else "💡 আজকের স্বাস্থ্য টিপস"
    val formattedTime = if (reminderTimeText.isNotBlank()) {
        reminderTimeText
    } else {
        "সকাল ০৮:০০ (AM)"
    }

    // Extract ingredient or medicine name
    val ingredientText = when {
        article.medicines.isNotEmpty() -> article.medicines.first()
        article.categories.isNotEmpty() -> article.categories.first().replace("_", " ")
        else -> "প্রাকৃতিক ভেষজ"
    }

    val ctaText = if (article.medicines.isNotEmpty()) {
        "🌿 ${article.medicines.take(2).joinToString(", ")} →"
    } else {
        "বিস্তারিত পড়ুন →"
    }

    val cardBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f).solidOverSurface()
    val borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)

    Card(
        onClick = onReadClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = appBorder(borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md)
        ) {
            // Badges Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Badge: তিব্বে নববী টিপস
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = PillShape
                ) {
                    Text(
                        style = AppText.labelSmallBold,
                        text = badgeTitle,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                    )
                }

                // Right Badge: সময় (e.g. সকাল ০৮:০০ (AM)) — M3 Surface(onClick) preserves 48dp touch target
                Surface(
                    onClick = onToggleReminder,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = PillShape
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        Icon(
                            imageVector = if (reminderEnabled) Icons.Default.NotificationsActive else Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            style = AppText.labelSmallBold,
                            text = formattedTime,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Content + Image Split Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Column: Headline & Herb + CTA Row
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    // Headline
                    Text(
                        style = AppText.bodyMediumBold,
                        text = article.title,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Compact Herb Tag + CTA in one row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            style = AppText.labelSmallSemi,
                            text = "🌱 $ingredientText",
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f, fill = false)
                        )

                        Spacer(Modifier.width(6.dp))

                        Surface(
                            onClick = onReadClick,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = ControlShape,
                            border = appBorder(MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Text(
                                style = AppText.labelSmallBold,
                                text = "বিস্তারিত →",
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                            )
                        }
                    }
                }

                // Right: Botanical / Herb Product Image (Compact 68dp)
                Box(
                    modifier = Modifier
                        .size(width = 68.dp, height = 68.dp)
                        .clip(CompactCardShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(appBorder(MaterialTheme.colorScheme.outlineVariant), CompactCardShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (article.photoPath.isNotBlank()) {
                        AsyncImage(
                            model = article.photoPath,
                            contentDescription = article.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.tip_kohl_surma),
                            contentDescription = "ভেষজ পথ্য",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    // Refresh Button in bottom corner: 48dp touch area with compact corner visual & white icon on dark scrim
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(48.dp)
                            .clickable(onClick = onNextTipClick),
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(topStart = Radius.control))
                                .background(Color.Black.copy(alpha = 0.62f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "পরবর্তী টিপস",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
