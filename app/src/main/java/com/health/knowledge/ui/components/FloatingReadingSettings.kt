package com.health.knowledge.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.health.knowledge.ui.theme.AppMotion
import com.health.knowledge.ui.theme.AppText
import com.health.knowledge.ui.theme.CardShape
import com.health.knowledge.ui.theme.PillShape
import com.health.knowledge.ui.theme.Spacing
import com.health.knowledge.ui.theme.appBorder
import com.health.knowledge.ui.theme.appColors
import com.health.knowledge.ui.theme.solidOverSurface
import com.health.knowledge.util.UserPreferencesManager

/**
 * Compact floating reading-settings trigger anchored at the edge of reading screens
 * (Article Detail and Tibbe Nabawi Detail). Tapping the floating button expands a
 * horizontal side-opening panel with font-size (A- / percentage / Reset / A+) and
 * reading-theme (Light / Sepia / Dark / Auto) controls. Tapping the button again,
 * tapping outside on the scrim, or pressing system Back collapses the panel.
 */
@Composable
fun FloatingReadingSettingsOverlay(
    fontSizeSp: Float,
    themeMode: String = UserPreferencesManager.THEME_SYSTEM,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onReset: () -> Unit,
    onSelectTheme: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val percent = ((fontSizeSp / UserPreferencesManager.DEFAULT_FONT_SIZE) * 100).toInt()
    val canDecrease = fontSizeSp > UserPreferencesManager.MIN_FONT_SIZE
    val canIncrease = fontSizeSp < UserPreferencesManager.MAX_FONT_SIZE
    val isModifiedSize = fontSizeSp != UserPreferencesManager.DEFAULT_FONT_SIZE

    BackHandler(enabled = expanded) {
        expanded = false
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Dismiss scrim when expanded (outside tap closes panel cleanly)
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(animationSpec = AppMotion.fastTween()),
            exit = fadeOut(animationSpec = AppMotion.fastTween()),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.22f))
                    .testTag("floating_reading_settings_scrim")
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClickLabel = "রিডিং সেটিংস বন্ধ করুন"
                    ) {
                        expanded = false
                    }
            )
        }

        // Side-expanding controls + floating trigger anchored at BottomEnd
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(horizontal = Spacing.lg, vertical = Spacing.lg),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            AnimatedVisibility(
                visible = expanded,
                enter = expandHorizontally(
                    animationSpec = AppMotion.mediumTween(),
                    expandFrom = Alignment.End
                ) + fadeIn(
                    animationSpec = AppMotion.fastTween()
                ) + scaleIn(
                    initialScale = 0.94f,
                    transformOrigin = TransformOrigin(1f, 1f),
                    animationSpec = AppMotion.mediumTween()
                ),
                exit = shrinkHorizontally(
                    animationSpec = AppMotion.fastTween(),
                    shrinkTowards = Alignment.End
                ) + fadeOut(
                    animationSpec = AppMotion.fastTween()
                ) + scaleOut(
                    targetScale = 0.94f,
                    transformOrigin = TransformOrigin(1f, 1f),
                    animationSpec = AppMotion.fastTween()
                ),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Surface(
                    shape = CardShape,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 6.dp,
                    tonalElevation = 2.dp,
                    border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .widthIn(max = 320.dp)
                        .testTag("floating_reading_settings_panel")
                        // Consume clicks inside the panel so they don't fall through to the dismiss scrim
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        // ── Row 1: Font size label, percentage, A- / Reset / A+ ──
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(end = Spacing.xs)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FormatSize,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "$percent%",
                                    style = AppText.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            FilledTonalIconButton(
                                onClick = onDecrease,
                                enabled = canDecrease,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("reading_font_decrease")
                                    .semantics {
                                        contentDescription = "লেখার আকার ছোট করুন"
                                    }
                            ) {
                                Text("A-", style = AppText.bodySmallBold)
                            }

                            if (isModifiedSize) {
                                TextButton(
                                    onClick = onReset,
                                    contentPadding = PaddingValues(horizontal = Spacing.sm, vertical = Spacing.xs),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("reading_font_reset")
                                        .semantics {
                                            contentDescription = "লেখার আকার রিসেট করুন"
                                        }
                                ) {
                                    Text("রিসেট", style = AppText.bodySmallBold)
                                }
                            }

                            FilledTonalIconButton(
                                onClick = onIncrease,
                                enabled = canIncrease,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("reading_font_increase")
                                    .semantics {
                                        contentDescription = "লেখার আকার বড় করুন"
                                    }
                            ) {
                                Text("A+", style = AppText.bodyMediumBold)
                            }
                        }

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        )

                        // ── Row 2: Reading Theme Chips (Light / Sepia / Dark / Auto) ──
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val themeChips = listOf(
                                Triple(UserPreferencesManager.THEME_LIGHT, "☀️ লাইট", "reading_theme_light"),
                                Triple(UserPreferencesManager.THEME_SEPIA, "📜 সেপিয়া", "reading_theme_sepia"),
                                Triple(UserPreferencesManager.THEME_DARK, "🌙 ডার্ক", "reading_theme_dark"),
                                Triple(UserPreferencesManager.THEME_SYSTEM, "অটো", "reading_theme_system")
                            )
                            themeChips.forEach { (mode, label, tag) ->
                                val isSelected = themeMode == mode
                                Surface(
                                    onClick = { onSelectTheme(mode) },
                                    shape = PillShape,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                            .copy(alpha = 0.55f)
                                            .solidOverSurface()
                                    },
                                    border = if (isSelected) null else appBorder(),
                                    modifier = Modifier
                                        .testTag(tag)
                                        .semantics {
                                            this.selected = isSelected
                                            this.role = Role.RadioButton
                                            contentDescription = "রিডিং থিম: $label"
                                        }
                                ) {
                                    Text(
                                        text = label,
                                        style = if (isSelected) AppText.labelSmallBold else AppText.labelSmall,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        modifier = Modifier.padding(
                                            horizontal = Spacing.md,
                                            vertical = Spacing.sm
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── Compact Floating Trigger Button (52dp circular touch target >= 48dp) ──
            val triggerBg by animateColorAsState(
                targetValue = if (expanded) {
                    MaterialTheme.colorScheme.surfaceVariant.solidOverSurface()
                } else {
                    MaterialTheme.appColors.brandDeep
                },
                animationSpec = AppMotion.fastTween(),
                label = "reading_fab_bg"
            )
            val triggerFg by animateColorAsState(
                targetValue = if (expanded) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.appColors.onBrand
                },
                animationSpec = AppMotion.fastTween(),
                label = "reading_fab_fg"
            )

            Surface(
                onClick = { expanded = !expanded },
                shape = CircleShape,
                color = triggerBg,
                contentColor = triggerFg,
                shadowElevation = 6.dp,
                border = appBorder(
                    if (expanded) {
                        MaterialTheme.colorScheme.outlineVariant
                    } else {
                        MaterialTheme.appColors.brandGold.copy(alpha = 0.5f)
                    }
                ),
                modifier = Modifier
                    .size(52.dp)
                    .testTag("floating_reading_settings_button")
                    .semantics {
                        contentDescription = if (expanded) {
                            "রিডিং সেটিংস বন্ধ করুন"
                        } else {
                            "রিডিং সেটিংস খুলুন, লেখার আকার $percent%"
                        }
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AnimatedContent(
                        targetState = expanded,
                        transitionSpec = {
                            fadeIn(AppMotion.fastTween()) togetherWith fadeOut(AppMotion.fastTween())
                        },
                        label = "reading_fab_icon"
                    ) { isOpen ->
                        Icon(
                            imageVector = if (isOpen) Icons.Default.Close else Icons.Default.FormatSize,
                            contentDescription = null,
                            tint = triggerFg,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}
