package com.health.knowledge.ui.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.health.knowledge.ui.theme.appBorder
import com.health.knowledge.ui.theme.AppText
import com.health.knowledge.ui.theme.Spacing
import com.health.knowledge.ui.theme.PillShape

/**
 * Section Heading + Modern Sort Chips (✨ নতুন, 🔥 জনপ্রিয়, 🏆 পুরাতন)
 */
@Composable
fun HealthArticlesSectionHeader(
    title: String,
    currentSort: String,
    onSortChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val emeraldPrimary = MaterialTheme.colorScheme.primary

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Section Title with weight to prevent pushing chips off screen on 360dp devices
        Text(
            text = title,
            style = AppText.bodyMediumBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f, fill = false)
                .padding(end = Spacing.sm)
        )

        // Filter / Sort Chips
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val sortOptions = listOf(
                Triple("newest", "✨", "নতুন"),
                Triple("popular", "🔥", "জনপ্রিয়"),
                Triple("oldest", "🏆", "পুরাতন")
            )

            for ((key, emoji, label) in sortOptions) {
                val isSelected = currentSort == key

                Surface(
                    onClick = { onSortChange(key) },
                    shape = PillShape,
                    color = if (isSelected) emeraldPrimary else MaterialTheme.colorScheme.surface,
                    border = if (isSelected) null else appBorder(MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        Text(style = AppText.labelSmall, text = emoji)
                        Text(
                            style = if (isSelected) AppText.labelSmallBold else AppText.labelSmall,
                            text = label,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
