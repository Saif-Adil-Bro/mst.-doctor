package com.health.knowledge.ui.home.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.health.knowledge.ui.theme.AppMotion
import com.health.knowledge.ui.theme.appBorder
import com.health.knowledge.ui.theme.AppText
import com.health.knowledge.ui.theme.Spacing
import com.health.knowledge.ui.theme.CardShape
import com.health.knowledge.ui.theme.PillShape

/**
 * Modern Bottom Navigation Bar with 3 destinations:
 * 1. 🏠 হোম
 * 2. 🌿 ভেষজ ও সার্চ
 * 3. 🔖 পোস্ট ও নোট
 *
 * Implements smooth active pill indicator, responsive touch targets,
 * and safe-area padding for Android navigation bar.
 */
@Composable
fun ModernHomeBottomNavigation(
    activeTab: String,
    onTabSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val emeraldPrimary = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant
    val activePillColor = MaterialTheme.colorScheme.primaryContainer

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .defaultMinSize(minHeight = 64.dp)
                .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Tab 1: হোম
            BottomNavItem(
                label = "হোম",
                activeIcon = Icons.Filled.Home,
                inactiveIcon = Icons.Outlined.Home,
                isSelected = activeTab == "home",
                onClick = { onTabSelected("home") },
                activeColor = emeraldPrimary,
                inactiveColor = inactiveColor,
                pillColor = activePillColor,
                modifier = Modifier.weight(1f)
            )

            // Tab 2: ভেষজ ও সার্চ
            BottomNavItem(
                label = "ভেষজ ও সার্চ",
                activeIcon = Icons.Filled.Eco,
                inactiveIcon = Icons.Outlined.Eco,
                isSelected = activeTab == "search",
                onClick = { onTabSelected("search") },
                activeColor = emeraldPrimary,
                inactiveColor = inactiveColor,
                pillColor = activePillColor,
                modifier = Modifier.weight(1f)
            )

            // Tab 3: পোস্ট ও নোট (সেভ ও নোট)
            BottomNavItem(
                label = "পোস্ট ও নোট",
                activeIcon = Icons.Filled.Bookmark,
                inactiveIcon = Icons.Outlined.BookmarkBorder,
                isSelected = activeTab == "bookmarks",
                onClick = { onTabSelected("bookmarks") },
                activeColor = emeraldPrimary,
                inactiveColor = inactiveColor,
                pillColor = activePillColor,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    activeIcon: ImageVector,
    inactiveIcon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    activeColor: Color,
    inactiveColor: Color,
    pillColor: Color,
    modifier: Modifier = Modifier
) {
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) activeColor else inactiveColor,
        animationSpec = AppMotion.fastTween(),
        label = "bottom_nav_icon_color"
    )
    val animatedPillColor by animateColorAsState(
        targetValue = if (isSelected) pillColor else Color.Transparent,
        animationSpec = AppMotion.fastTween(),
        label = "bottom_nav_pill_color"
    )

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 56.dp)
            .clip(CardShape)
            .semantics {
                role = Role.Tab
                selected = isSelected
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Active Pill Indicator behind Icon
            Box(
                modifier = Modifier
                    .clip(PillShape)
                    .background(animatedPillColor)
                    .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isSelected) activeIcon else inactiveIcon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.height(2.dp))

            Text(
                style = if (isSelected) AppText.labelSmallBold else AppText.labelSmall,
                text = label,
                color = iconColor,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
