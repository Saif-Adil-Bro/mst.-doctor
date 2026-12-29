package com.health.knowledge.ui.pregnancy

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.health.knowledge.habit.HabitDateAndReportEngine
import com.health.knowledge.habit.HabitScheduleCalculator
import com.health.knowledge.pregnancy.*
import com.health.knowledge.ui.components.EmptyState
import com.health.knowledge.ui.components.PrimaryButton
import com.health.knowledge.ui.components.SecondaryButton
import com.health.knowledge.ui.theme.AppMotion
import com.health.knowledge.ui.theme.AppText
import com.health.knowledge.ui.theme.BadgeShape
import com.health.knowledge.ui.theme.ButtonShape
import com.health.knowledge.ui.theme.CardShape
import com.health.knowledge.ui.theme.CompactCardShape
import com.health.knowledge.ui.theme.ControlShape
import com.health.knowledge.ui.theme.PillShape
import com.health.knowledge.ui.theme.Spacing
import com.health.knowledge.ui.theme.appBorder
import com.health.knowledge.ui.theme.appColors
import com.health.knowledge.ui.theme.solidOverSurface
import kotlinx.coroutines.delay

object PregnancyToolKeys {
    const val SMORONIKA = "smoronika"
    const val WEEKLY_DETAILS = "weekly_details"
    const val NOTES = "notes"
    const val BABY_NAMES = "baby_names"
    const val KICK_COUNTER = "kick_counter"
    const val WEIGHT = "weight"
    const val KEGEL = "kegel"
    const val HOSPITAL_BAG = "hospital_bag"
}

private fun bn(value: Int): String = HabitScheduleCalculator.toBengaliDigits(value.toString())

/**
 * Full-width 100% edge-to-edge Variant A Enhanced Pregnancy Hero Section:
 * - No outer card wrapper, no side margins, no card border (spans full screen width)
 * - Top strip: Trimester badge + clickable EDD pill
 * - Center row: 84dp animated circular progress ring + prominent week/day + month/elapsed + countdown badge
 * - Full-width Baby-Size Visual Comparator: large circular fruit real photo + baby illustration with a clear gap
 *   and swap (⇄) button in the middle, outer week-change arrows (◀ ▶), tap either image for Weekly Details
 * - 37+ full-term prompt + date picker action buttons
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PregnancyHeroSection(
    status: PregnancyTimelineStatus,
    selectedWeek: Int,
    onSelectWeek: (Int) -> Unit,
    onOpenWeeklyDetails: (Int) -> Unit,
    onPickStartDate: () -> Unit,
    onPickEddDate: () -> Unit,
    onConfirmDelivery: (() -> Unit)? = null
) {
    val displayWeek = selectedWeek.coerceIn(BabySizeCatalog.MIN_WEEK, BabySizeCatalog.MAX_WEEK)
    val clampedCurrentWeek = status.currentWeek.coerceIn(BabySizeCatalog.MIN_WEEK, BabySizeCatalog.MAX_WEEK)
    val babySize = remember(displayWeek) { BabySizeCatalog.forWeek(displayWeek) }
    var isVisualSwapped by remember { mutableStateOf(false) }

    val progress40 = remember(status.elapsedDays) {
        (status.elapsedDays / 280f).coerceIn(0f, 1f)
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progress40,
        animationSpec = AppMotion.emphasizedTween(),
        label = "pregnancy_progress_40_weeks"
    )
    val progressPercent = remember(status.elapsedDays) {
        BabySizeCatalog.progressToward40WeeksPercent(status.elapsedDays)
    }
    val monthDayEq = remember(status.elapsedDays) {
        PregnancyDashboardFormat.monthDayEquivalentBn(status.elapsedDays)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.28f).solidOverSurface())
            .testTag("pregnancy_countdown_hero_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Spacing.xs, bottom = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            // 1. Top Strip: Trimester badge + clickable EDD pill in SAME row, EQUAL visual height, middle-aligned text
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.md),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = PillShape,
                    border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .heightIn(min = 34.dp)
                        .testTag("pregnancy_trimester_badge")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = Spacing.md, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = status.trimesterLabelBn,
                            style = AppText.labelSmallBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // 48dp accessible touch target wrapping a 34dp visual pill aligned identically with the Trimester badge
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(PillShape)
                        .clickable(onClick = onPickEddDate)
                        .testTag("pregnancy_edd_headline"),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = PillShape,
                        border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)),
                        modifier = Modifier.heightIn(min = 34.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = "সম্ভাব্য ডেলিভারি তারিখ পরিবর্তন করুন",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "সম্ভাব্য ডেলিভারি: ${status.eddDateFormattedBn}",
                                style = AppText.labelSmallBold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // 2. Main Variant A Progress Row: 84dp circular progress ring + prominent gestational time summary
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.lg),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                PregnancyProgressRing(
                    progress = animatedProgress,
                    percentBn = bn(progressPercent),
                    modifier = Modifier.testTag("pregnancy_progress_ring")
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "${bn(status.currentWeek)} সপ্তাহ ${bn(status.extraDaysInWeek)} দিন",
                        style = AppText.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$monthDayEq • মোট ${bn(status.elapsedDays)} দিন",
                        style = AppText.bodySmallSemi,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        color = if (status.remainingDays > 0) {
                            MaterialTheme.appColors.successContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        shape = BadgeShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                        ) {
                            Icon(
                                imageVector = if (status.remainingDays > 0) Icons.Default.Schedule else Icons.Default.Celebration,
                                contentDescription = null,
                                tint = if (status.remainingDays > 0) {
                                    MaterialTheme.appColors.onSuccessContainer
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (status.remainingDays > 0) {
                                    "বাকি আছে ${bn(status.remainingDays)} দিন"
                                } else {
                                    "পূর্ণ মেয়াদ সম্পন্ন"
                                },
                                style = AppText.labelSmallBold,
                                color = if (status.remainingDays > 0) {
                                    MaterialTheme.appColors.onSuccessContainer
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                }
                            )
                        }
                    }
                }
            }

            // 3. Full-Width Edge-to-Edge Baby-Size Visual Comparator (no card border, no side margin)
            BabySizeVisualComparatorCard(
                displayWeek = displayWeek,
                currentWeek = clampedCurrentWeek,
                babySize = babySize,
                isSwapped = isVisualSwapped,
                onToggleSwap = { isVisualSwapped = !isVisualSwapped },
                onSelectWeek = onSelectWeek,
                onOpenWeeklyDetails = { onOpenWeeklyDetails(displayWeek) }
            )

            // 4. Full-term 37+ week delivery confirmation banner
            if (status.isFullTerm && onConfirmDelivery != null) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = ButtonShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.lg)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                style = AppText.bodySmallBold,
                                text = "🎉 পূর্ণ গর্ভকালীন মেয়াদ (৩৭+ সপ্তাহ)!",
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                style = AppText.labelSmall,
                                text = "বাচ্চা কি পৃথিবীতে এসেছে?",
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Button(
                            onClick = onConfirmDelivery,
                            shape = ControlShape,
                            modifier = Modifier.heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.xs)
                        ) {
                            Text("হ্যাঁ, হয়েছে 👶", style = AppText.labelSmallBold)
                        }
                    }
                }
            }

            // 5. Date update action buttons (never prefill or overwrite user dates automatically)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.lg),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                OutlinedButton(
                    onClick = onPickStartDate,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("pick_conception_date_button"),
                    shape = ControlShape,
                    contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.xs)
                ) {
                    Text(
                        style = AppText.bodySmallBold,
                        text = "মাসিকের তারিখ"
                    )
                }

                Button(
                    onClick = onPickEddDate,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("pick_edd_date_button"),
                    shape = ControlShape,
                    contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.xs)
                ) {
                    Text(
                        style = AppText.bodySmallBold,
                        text = "ডেলিভারি তারিখ"
                    )
                }
            }
        }

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
            thickness = 1.dp
        )
    }
}

@Composable
private fun PregnancyProgressRing(
    progress: Float,
    percentBn: String,
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f).solidOverSurface()
    val progressColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .size(84.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "৪০ সপ্তাহের মধ্যে $percentBn শতাংশ পূর্ণ"
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 7.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = androidx.compose.ui.geometry.Size(
                width = size.width - strokePx,
                height = size.height - strokePx
            )
            val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = (360f * progress).coerceIn(0f, 360f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "$percentBn%",
                style = AppText.titleMediumBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Text(
                text = "৪০ সপ্তাহ",
                style = AppText.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BabySizeVisualComparatorCard(
    displayWeek: Int,
    currentWeek: Int,
    babySize: BabySizeInfo,
    isSwapped: Boolean,
    onToggleSwap: () -> Unit,
    onSelectWeek: (Int) -> Unit,
    onOpenWeeklyDetails: () -> Unit
) {
    val fruitDrawable = remember(displayWeek) { BabySizeMediaCatalog.fruitDrawableForWeek(displayWeek) }
    val fetusDrawable = remember(displayWeek) { BabySizeMediaCatalog.fetusDrawableForWeek(displayWeek) }
    val targetFetusScale = remember(displayWeek) { BabySizeMediaCatalog.fetusScaleForWeek(displayWeek) }
    val animatedFetusScale by animateFloatAsState(
        targetValue = targetFetusScale,
        animationSpec = AppMotion.standardTween(),
        label = "fetus_stage_growth_scale"
    )
    val swapRotation by animateFloatAsState(
        targetValue = if (isSwapped) 180f else 0f,
        animationSpec = AppMotion.mediumTween(),
        label = "swap_arrow_rotation"
    )
    val isBrowsingOtherWeek = displayWeek != currentWeek

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.72f).solidOverSurface())
            .padding(vertical = Spacing.sm)
            .testTag("pregnancy_baby_size_card"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        // Top week indicator + "বর্তমানে ফিরুন" quick reset when browsing another week
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f).solidOverSurface(),
                shape = PillShape
            ) {
                Text(
                    text = if (isBrowsingOtherWeek) {
                        "সপ্তাহ ${bn(displayWeek)} (প্রিভিউ)"
                    } else {
                        "সপ্তাহ ${bn(displayWeek)} • বর্তমান"
                    },
                    style = AppText.labelSmallBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs)
                )
            }

            if (isBrowsingOtherWeek) {
                Spacer(Modifier.width(Spacing.sm))
                Surface(
                    onClick = { onSelectWeek(currentWeek) },
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = PillShape,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("baby_size_reset_current_week")
                ) {
                    Text(
                        text = "বর্তমানে ফিরুন",
                        style = AppText.labelSmallBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                    )
                }
            }
        }

        // Full-width edge-to-edge dual large circular frames with clear center swap (⇄) gap and outer ◀ ▶ arrows
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val outerArrowWidth = 48.dp
            val centerSwapWidth = 48.dp
            val availableForCircles = (maxWidth - (outerArrowWidth * 2) - centerSwapWidth - 16.dp).coerceAtLeast(160.dp)
            val circleSize: Dp = (availableForCircles / 2f).coerceIn(96.dp, 132.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { onSelectWeek(displayWeek - 1) },
                    enabled = displayWeek > BabySizeCatalog.MIN_WEEK,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("baby_size_prev_week")
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "আগের সপ্তাহ",
                        tint = if (displayWeek > BabySizeCatalog.MIN_WEEK) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                        },
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Dual large circular frames with clear, unobstructed swap arrow between them
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.Top
                ) {
                    if (!isSwapped) {
                        CircularBabyComparatorSlot(
                            drawableRes = fruitDrawable,
                            contentDescription = "${babySize.nameBn}-এর ছবি, বিস্তারিত জানতে ট্যাপ করুন",
                            caption = babySize.nameBn,
                            fallbackIcon = Icons.Default.Eco,
                            circleSize = circleSize,
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                            imageScale = 1f,
                            testTagName = "baby_size_fruit_frame",
                            onClick = onOpenWeeklyDetails
                        )
                    } else {
                        CircularBabyComparatorSlot(
                            drawableRes = fetusDrawable,
                            contentDescription = "সপ্তাহ ${bn(displayWeek)}-এর গর্ভের শিশুর সম্ভাব্য চিত্র, বিস্তারিত জানতে ট্যাপ করুন",
                            caption = BabySizeMediaCatalog.stageCaptionBn(displayWeek),
                            fallbackIcon = Icons.Default.ChildCare,
                            circleSize = circleSize,
                            borderColor = MaterialTheme.appColors.brandGold.copy(alpha = 0.72f),
                            imageScale = animatedFetusScale,
                            testTagName = "baby_size_fetus_frame",
                            onClick = onOpenWeeklyDetails
                        )
                    }

                    // Clear gap + swap (⇄) button centered vertically with the two large circles
                    Box(
                        modifier = Modifier
                            .width(48.dp)
                            .height(circleSize),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = onToggleSwap,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("baby_size_swap_button")
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = CircleShape,
                                border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                shadowElevation = 1.dp,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.SwapHoriz,
                                        contentDescription = "ফল ও শিশুর ছবির অবস্থান অদল-বদল করুন",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .graphicsLayer { rotationZ = swapRotation }
                                    )
                                }
                            }
                        }
                    }

                    if (!isSwapped) {
                        CircularBabyComparatorSlot(
                            drawableRes = fetusDrawable,
                            contentDescription = "সপ্তাহ ${bn(displayWeek)}-এর গর্ভের শিশুর সম্ভাব্য চিত্র, বিস্তারিত জানতে ট্যাপ করুন",
                            caption = BabySizeMediaCatalog.stageCaptionBn(displayWeek),
                            fallbackIcon = Icons.Default.ChildCare,
                            circleSize = circleSize,
                            borderColor = MaterialTheme.appColors.brandGold.copy(alpha = 0.72f),
                            imageScale = animatedFetusScale,
                            testTagName = "baby_size_fetus_frame",
                            onClick = onOpenWeeklyDetails
                        )
                    } else {
                        CircularBabyComparatorSlot(
                            drawableRes = fruitDrawable,
                            contentDescription = "${babySize.nameBn}-এর ছবি, বিস্তারিত জানতে ট্যাপ করুন",
                            caption = babySize.nameBn,
                            fallbackIcon = Icons.Default.Eco,
                            circleSize = circleSize,
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                            imageScale = 1f,
                            testTagName = "baby_size_fruit_frame",
                            onClick = onOpenWeeklyDetails
                        )
                    }
                }

                IconButton(
                    onClick = { onSelectWeek(displayWeek + 1) },
                    enabled = displayWeek < BabySizeCatalog.MAX_WEEK,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("baby_size_next_week")
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "পরের সপ্তাহ",
                        tint = if (displayWeek < BabySizeCatalog.MAX_WEEK) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                        },
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // Comparison headline + ideal length & weight pills
        Text(
            text = "শিশু এখন একটি ${babySize.nameBn}-এর সমান",
            style = AppText.titleSmallBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = Spacing.lg)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f).solidOverSurface(),
                shape = BadgeShape
            ) {
                Text(
                    text = "আদর্শ দৈর্ঘ্য: ${BabySizeCatalog.formatLengthBn(babySize.lengthCm)}",
                    style = AppText.labelSmallSemi,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                )
            }
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f).solidOverSurface(),
                shape = BadgeShape
            ) {
                Text(
                    text = "আদর্শ ওজন: ${BabySizeCatalog.formatWeightBn(babySize.weightGrams)}",
                    style = AppText.labelSmallSemi,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                )
            }
        }

        Text(
            text = "বিস্তারিত পরিবর্তন জানতে যেকোনো ছবিতে ট্যাপ করুন",
            style = AppText.labelSmallSemi,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = Spacing.lg)
        )

        Text(
            text = "গড় হিসাব, প্রতিটি শিশু আলাদা হতে পারে",
            style = AppText.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = Spacing.lg)
        )
    }
}

@Composable
private fun CircularBabyComparatorSlot(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    caption: String,
    fallbackIcon: ImageVector,
    circleSize: Dp,
    borderColor: androidx.compose.ui.graphics.Color,
    imageScale: Float,
    testTagName: String,
    onClick: () -> Unit
) {
    val context = LocalContext.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        modifier = Modifier
            .width(circleSize + 4.dp)
            .testTag(testTagName)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f).solidOverSurface(),
            shape = CircleShape,
            border = appBorder(borderColor, width = 2.dp),
            modifier = Modifier
                .size(circleSize)
                .clip(CircleShape)
                .clickable(
                    role = Role.Button,
                    onClickLabel = "সপ্তাহের বিস্তারিত দেখুন",
                    onClick = onClick
                )
        ) {
            Crossfade(
                targetState = drawableRes,
                animationSpec = AppMotion.mediumTween(),
                label = "baby_visual_crossfade_$testTagName"
            ) { resId ->
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(resId)
                        .crossfade(true)
                        .build(),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .graphicsLayer {
                            scaleX = imageScale
                            scaleY = imageScale
                        },
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = fallbackIcon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    },
                    error = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = fallbackIcon,
                                contentDescription = contentDescription,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                )
            }
        }
        Text(
            text = caption,
            style = AppText.labelSmallSemi,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Uniform centered tile card used across Pregnancy Tips & Tools grids.
 * Always pair rows with Modifier.height(IntrinsicSize.Max) so every tile in a row
 * maintains identical height and vertically/horizontally centered content.
 */
@Composable
internal fun DashboardGridTile(
    emoji: String,
    label: String,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxHeight()
            .heightIn(min = 104.dp)
            .testTag(tag)
            .clip(CompactCardShape)
            .clickable(role = Role.Button, onClick = onClick),
        shape = CompactCardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.30f).solidOverSurface()
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f).solidOverSurface(),
                    shape = CircleShape,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = emoji,
                            style = AppText.titleMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Text(
                    text = label,
                    style = AppText.labelSmallSemi,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun PregnancyTipsGridSection(
    onOpenMotherHealth: () -> Unit,
    onOpenMotherRisk: () -> Unit,
    onOpenNormalDelivery: () -> Unit,
    onOpenChecklist: () -> Unit,
    onOpenSmoronika: () -> Unit,
    onOpenDuas: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenNewbornSunnah: () -> Unit,
    onOpenFatherhood: () -> Unit,
    onOpenAllPosts: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pregnancy_tips_grid"),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        Text(
            text = "গর্ভাবস্থার টিপস",
            style = AppText.titleMediumBold,
            color = MaterialTheme.colorScheme.primary
        )

        // Row 1 (always visible)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            DashboardGridTile(
                emoji = "🤰",
                label = "মায়ের স্বাস্থ্য",
                tag = "tip_tile_mother_health",
                modifier = Modifier.weight(1f),
                onClick = onOpenMotherHealth
            )
            DashboardGridTile(
                emoji = "⚠️",
                label = "মায়ের ঝুঁকি",
                tag = "tip_tile_mother_risk",
                modifier = Modifier.weight(1f),
                onClick = onOpenMotherRisk
            )
            DashboardGridTile(
                emoji = "👶",
                label = "স্বাভাবিক প্রসব",
                tag = "tip_tile_normal_delivery",
                modifier = Modifier.weight(1f),
                onClick = onOpenNormalDelivery
            )
        }

        // Row 2 (always visible: direct 1-tap access replacing removed top tab bar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            DashboardGridTile(
                emoji = "✓",
                label = "করণীয়",
                tag = "tip_tile_checklist",
                modifier = Modifier.weight(1f),
                onClick = onOpenChecklist
            )
            DashboardGridTile(
                emoji = "🤲",
                label = "দোয়া ও আমল",
                tag = "tip_tile_duas",
                modifier = Modifier.weight(1f),
                onClick = onOpenDuas
            )
            DashboardGridTile(
                emoji = "🔔",
                label = "চেকআপ ও অ্যালার্ম",
                tag = "tip_tile_reminders",
                modifier = Modifier.weight(1f),
                onClick = onOpenReminders
            )
        }

        // Featured Smoronika banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .testTag("tip_tile_smoronika")
                .clip(CardShape)
                .clickable(role = Role.Button, onClick = onOpenSmoronika),
            shape = CardShape,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f).solidOverSurface()
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.38f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f).solidOverSurface(),
                    shape = CircleShape,
                    border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "💌",
                            style = AppText.headlineMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "স্মরণিকা",
                        style = AppText.titleSmallBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "মায়ের মনে ছোঁয়া লাগা পরামর্শ",
                        style = AppText.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Extra tiles expand ABOVE the More/Less toggle button
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(animationSpec = AppMotion.standardTween()) + fadeIn(animationSpec = AppMotion.mediumTween()),
            exit = shrinkVertically(animationSpec = AppMotion.standardTween()) + fadeOut(animationSpec = AppMotion.fastTween())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                DashboardGridTile(
                    emoji = "🌙",
                    label = "নবজাতক সুন্নাহ",
                    tag = "tip_tile_newborn_sunnah",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenNewbornSunnah
                )
                DashboardGridTile(
                    emoji = "👨",
                    label = "পিতৃত্ব গাইড",
                    tag = "tip_tile_fatherhood",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenFatherhood
                )
                DashboardGridTile(
                    emoji = "📝",
                    label = "সব পোস্ট",
                    tag = "tip_tile_all_posts",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenAllPosts
                )
            }
        }

        // Toggle button ALWAYS remains at the bottom of the section
        OutlinedButton(
            onClick = { expanded = !expanded },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("tips_more_toggle"),
            shape = ControlShape
        ) {
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(Spacing.xs))
            Text(
                text = if (expanded) "কম দেখুন" else "আরও দেখুন",
                style = AppText.bodySmallBold
            )
        }
    }
}

@Composable
fun DailyPregnancyAdviceCard(status: PregnancyTimelineStatus) {
    val advice = remember(status.trimester) {
        DailyAdviceCatalog.forToday(status.trimester)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_pregnancy_advice_card"),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f).solidOverSurface()
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Text(
                text = "🌿 প্রতিদিনের স্বাস্থ্য পরামর্শ",
                style = AppText.titleMediumBold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = advice.textBn,
                style = AppText.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "প্রতিদিন নতুন একটি পরামর্শ",
                style = AppText.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun PregnancyToolsGridSection(
    onOpenTool: (String) -> Unit,
    onOpenDuas: () -> Unit,
    onOpenMedicineReminders: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pregnancy_dashboard_tools_grid"),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        Text(
            text = "গর্ভাবস্থার টুলস",
            style = AppText.titleMediumBold,
            color = MaterialTheme.colorScheme.primary
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            DashboardGridTile(
                emoji = "📝",
                label = "নোট",
                tag = "pregnancy_tool_notes",
                modifier = Modifier.weight(1f),
                onClick = { onOpenTool(PregnancyToolKeys.NOTES) }
            )
            DashboardGridTile(
                emoji = "🏷️",
                label = "শিশুর নাম",
                tag = "pregnancy_tool_baby_names",
                modifier = Modifier.weight(1f),
                onClick = { onOpenTool(PregnancyToolKeys.BABY_NAMES) }
            )
            DashboardGridTile(
                emoji = "👣",
                label = "কিক কাউন্টার",
                tag = "pregnancy_tool_kick_counter",
                modifier = Modifier.weight(1f),
                onClick = { onOpenTool(PregnancyToolKeys.KICK_COUNTER) }
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            DashboardGridTile(
                emoji = "⚖️",
                label = "ওজন",
                tag = "pregnancy_tool_weight",
                modifier = Modifier.weight(1f),
                onClick = { onOpenTool(PregnancyToolKeys.WEIGHT) }
            )
            DashboardGridTile(
                emoji = "🧘",
                label = "কেগেল ব্যায়াম",
                tag = "pregnancy_tool_kegel",
                modifier = Modifier.weight(1f),
                onClick = { onOpenTool(PregnancyToolKeys.KEGEL) }
            )
            DashboardGridTile(
                emoji = "🤲",
                label = "দোয়া",
                tag = "pregnancy_tool_dua",
                modifier = Modifier.weight(1f),
                onClick = onOpenDuas
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            DashboardGridTile(
                emoji = "🎒",
                label = "হাসপাতাল ব্যাগ",
                tag = "pregnancy_tool_hospital_bag",
                modifier = Modifier.weight(1f),
                onClick = { onOpenTool(PregnancyToolKeys.HOSPITAL_BAG) }
            )
            DashboardGridTile(
                emoji = "💊",
                label = "মেডিসিন রিমাইন্ডার",
                tag = "pregnancy_tool_medicine_reminder",
                modifier = Modifier.weight(1f),
                onClick = onOpenMedicineReminders
            )
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
internal fun ToolPageHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .testTag("pregnancy_tool_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "ড্যাশবোর্ডে ফিরে যান"
            )
        }
        Text(
            text = title,
            style = AppText.titleMediumBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ToolInfoCard(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f).solidOverSurface(),
        shape = ControlShape,
        border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            style = AppText.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(Spacing.md)
        )
    }
}

/**
 * Inner tool page opened from the dashboard tools grid.
 * The main screen back handler closes this page before popping tabs.
 */
@Composable
fun PregnancyToolPage(
    toolKey: String,
    onBack: () -> Unit,
    kickSessions: List<KickSession>,
    onSaveKickSession: (kickCount: Int, durationSeconds: Int, startedAtMillis: Long) -> Unit,
    hospitalBagChecked: Set<String>,
    onToggleHospitalBagItem: (String) -> Unit,
    favoriteNameIds: Set<String>,
    onToggleFavoriteName: (String) -> Unit,
    notes: List<PregnancyNote>,
    onAddNote: (String) -> Unit,
    onDeleteNote: (String) -> Unit,
    weightEntries: List<PregnancyWeightEntry>,
    onAddWeight: (Float) -> Unit,
    onDeleteWeight: (String) -> Unit,
    showHeader: Boolean = true
) {
    val title = when (toolKey) {
        PregnancyToolKeys.NOTES -> "📝 নোট"
        PregnancyToolKeys.BABY_NAMES -> "🏷️ শিশুর নাম"
        PregnancyToolKeys.KICK_COUNTER -> "👣 কিক কাউন্টার"
        PregnancyToolKeys.WEIGHT -> "⚖️ ওজন"
        PregnancyToolKeys.KEGEL -> "🧘 কেগেল ব্যায়াম"
        PregnancyToolKeys.HOSPITAL_BAG -> "🎒 হাসপাতাল ব্যাগ"
        else -> "টুলস"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pregnancy_tool_page_$toolKey"),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        if (showHeader) {
            ToolPageHeader(title = title, onBack = onBack)
        }
        when (toolKey) {
            PregnancyToolKeys.KICK_COUNTER -> KickCounterToolContent(
                sessions = kickSessions,
                onSaveSession = onSaveKickSession
            )
            PregnancyToolKeys.HOSPITAL_BAG -> HospitalBagToolContent(
                checkedIds = hospitalBagChecked,
                onToggle = onToggleHospitalBagItem
            )
            PregnancyToolKeys.BABY_NAMES -> BabyNamesToolContent(
                favoriteIds = favoriteNameIds,
                onToggleFavorite = onToggleFavoriteName
            )
            PregnancyToolKeys.KEGEL -> KegelExerciseToolContent()
            PregnancyToolKeys.NOTES -> PregnancyNotesToolContent(
                notes = notes,
                onAddNote = onAddNote,
                onDeleteNote = onDeleteNote
            )
            PregnancyToolKeys.WEIGHT -> PregnancyWeightToolContent(
                entries = weightEntries,
                onAddWeight = onAddWeight,
                onDeleteWeight = onDeleteWeight
            )
        }
    }
}

@Composable
private fun KickCounterToolContent(
    sessions: List<KickSession>,
    onSaveSession: (kickCount: Int, durationSeconds: Int, startedAtMillis: Long) -> Unit
) {
    var isRunning by remember { mutableStateOf(false) }
    var startedAtMillis by remember { mutableLongStateOf(0L) }
    var kickCount by remember { mutableIntStateOf(0) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(isRunning) {
        while (isRunning) {
            nowMillis = System.currentTimeMillis()
            delay(1000)
        }
    }

    val elapsedSeconds = if (isRunning && startedAtMillis > 0L) {
        ((nowMillis - startedAtMillis) / 1000L).toInt().coerceAtLeast(0)
    } else {
        0
    }

    ToolInfoCard(text = "শিশুর নড়াচড়া টের পেলে বড় বোতামে চাপ দিন। সেশনের সময় ও কিক সংখ্যা স্বয়ংক্রিয়ভাবে হিসাব হবে এবং সেশন শেষে সংরক্ষণ করা যাবে।")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f).solidOverSurface()
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.32f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = CompactCardShape,
                    border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(Spacing.md),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("কিক", style = AppText.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = bn(kickCount),
                            style = AppText.headlineMediumBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = CompactCardShape,
                    border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(Spacing.md),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("সময়", style = AppText.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = PregnancyDashboardFormat.timerClockBn(elapsedSeconds),
                            style = AppText.headlineMediumBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (isRunning) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CardShape,
                    border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp)
                        .testTag("kick_tap_area")
                        .clickable { kickCount += 1 }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.lg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("👣", style = AppText.emojiLarge)
                        Text(
                            text = "কিক টের পেলে এখানে চাপুন",
                            style = AppText.titleSmallBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "মোট ${bn(kickCount)} কিক",
                            style = AppText.bodySmallSemi,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    PrimaryButton(
                        onClick = {
                            val finalElapsed = ((System.currentTimeMillis() - startedAtMillis) / 1000L)
                                .toInt()
                                .coerceAtLeast(0)
                            if (kickCount > 0) {
                                onSaveSession(kickCount, finalElapsed, startedAtMillis)
                            }
                            isRunning = false
                            kickCount = 0
                            startedAtMillis = 0L
                        },
                        enabled = kickCount > 0,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kick_save_session_button")
                    ) {
                        Text("সেশন সংরক্ষণ", style = AppText.bodySmallBold)
                    }
                    SecondaryButton(
                        onClick = {
                            isRunning = false
                            kickCount = 0
                            startedAtMillis = 0L
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("বাতিল", style = AppText.bodySmallBold)
                    }
                }
            } else {
                PrimaryButton(
                    onClick = {
                        val start = System.currentTimeMillis()
                        startedAtMillis = start
                        nowMillis = start
                        kickCount = 0
                        isRunning = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kick_start_session_button")
                ) {
                    Text("সেশন শুরু করুন", style = AppText.bodySmallBold)
                }
            }
        }
    }

    Text(
        text = "সংরক্ষিত সেশনসমূহ",
        style = AppText.titleSmallBold,
        color = MaterialTheme.colorScheme.onSurface
    )
    if (sessions.isEmpty()) {
        Text(
            text = "এখনো কোনো কিক সেশন সংরক্ষিত হয়নি।",
            style = AppText.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    } else {
        sessions.take(10).forEach { session ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f).solidOverSurface(),
                shape = CompactCardShape,
                border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "মোট ${bn(session.kickCount)} কিক",
                            style = AppText.bodySmallBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = HabitDateAndReportEngine.formatShortDateBn(session.startedAtMillis),
                            style = AppText.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = PregnancyDashboardFormat.sessionDurationBn(session.durationSeconds),
                        style = AppText.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun HospitalBagToolContent(
    checkedIds: Set<String>,
    onToggle: (String) -> Unit
) {
    val readyCount = HospitalBagCatalog.count { it.id in checkedIds }

    ToolInfoCard(text = "প্রসবের আগেই ব্যাগ গুছিয়ে রাখুন। প্রয়োজন অনুযায়ী নিজের তালিকাও যোগ করে নিতে পারেন।")

    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = CompactCardShape,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "প্রস্তুত: ${bn(readyCount)} / ${bn(HospitalBagCatalog.size)} টি",
            style = AppText.bodyMediumBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm)
        )
    }

    HospitalBagCatalog.groupBy { it.categoryBn }.forEach { (category, items) ->
        Text(
            text = category,
            style = AppText.titleSmallBold,
            color = MaterialTheme.colorScheme.primary
        )
        items.forEach { item ->
            val checked = item.id in checkedIds
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.22f).solidOverSurface(),
                shape = CompactCardShape,
                border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("hospital_bag_${item.id}")
                        .clickable { onToggle(item.id) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = null,
                        modifier = Modifier.padding(start = Spacing.xs)
                    )
                    Text(item.emoji, style = AppText.bodyMedium)
                    Text(
                        text = item.labelBn,
                        style = if (checked) AppText.bodySmallSemi else AppText.bodySmall,
                        color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = Spacing.md)
                    )
                }
            }
        }
    }
}

@Composable
private fun BabyNamesToolContent(
    favoriteIds: Set<String>,
    onToggleFavorite: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("ALL") }

    val filtered = remember(query, filter, favoriteIds) {
        BabyNameCatalog.filter { option ->
            val matchesFilter = when (filter) {
                "BOY" -> option.gender == "BOY"
                "GIRL" -> option.gender == "GIRL"
                "FAV" -> option.id in favoriteIds
                else -> true
            }
            val trimmedQuery = query.trim()
            val matchesQuery = trimmedQuery.isBlank() ||
                option.nameBn.contains(trimmedQuery, ignoreCase = true) ||
                option.meaningBn.contains(trimmedQuery, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    ToolInfoCard(text = "ছেলে ও মেয়ে শিশুর জন্য বাছাই করা নাম ও অর্থ। পছন্দের নামের পাশের হৃদয় চিহ্নে চাপ দিয়ে তালিকায় সংরক্ষণ করুন।")

    OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        label = { Text("নাম বা অর্থ খুঁজুন", style = AppText.bodySmall) },
        singleLine = true,
        shape = ControlShape,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("baby_names_search_field")
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        listOf(
            "ALL" to "সব নাম",
            "BOY" to "ছেলে",
            "GIRL" to "মেয়ে",
            "FAV" to "প্রিয়"
        ).forEach { (key, label) ->
            FilterChip(
                selected = filter == key,
                onClick = { filter = key },
                label = { Text(label, style = AppText.bodySmallSemi) }
            )
        }
    }

    Text(
        text = "মোট ${bn(filtered.size)} টি নাম",
        style = AppText.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    if (filtered.isEmpty()) {
        EmptyState(
            emoji = "👶",
            title = "কোনো নাম পাওয়া যায়নি",
            message = "এই নাম খুঁজে পাওয়া যায়নি।",
            modifier = Modifier.fillMaxWidth()
        )
    } else {
        filtered.forEach { option ->
            val isFavorite = option.id in favoriteIds
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.22f).solidOverSurface(),
                shape = CompactCardShape,
                border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .padding(start = Spacing.md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = Spacing.xs)
                    ) {
                        Text(
                            text = option.nameBn,
                            style = AppText.bodyMediumBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${if (option.gender == "BOY") "ছেলে" else "মেয়ে"} • ${option.meaningBn}",
                            style = AppText.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { onToggleFavorite(option.id) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("baby_name_fav_${option.id}")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (isFavorite) "প্রিয় তালিকা থেকে সরান" else "প্রিয় তালিকায় রাখুন",
                            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KegelExerciseToolContent() {
    val contractSeconds = 5
    val relaxSeconds = 5
    val totalReps = 8

    var isRunning by remember { mutableStateOf(false) }
    var isContracting by remember { mutableStateOf(true) }
    var secondsLeft by remember { mutableIntStateOf(contractSeconds) }
    var completedReps by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        while (isRunning) {
            delay(1000)
            if (secondsLeft > 1) {
                secondsLeft -= 1
            } else if (isContracting) {
                isContracting = false
                secondsLeft = relaxSeconds
            } else {
                val nextReps = completedReps + 1
                completedReps = nextReps
                if (nextReps >= totalReps) {
                    isRunning = false
                    isFinished = true
                    isContracting = true
                    secondsLeft = contractSeconds
                } else {
                    isContracting = true
                    secondsLeft = contractSeconds
                }
            }
        }
    }

    fun resetSession() {
        isRunning = false
        isContracting = true
        secondsLeft = contractSeconds
        completedReps = 0
        isFinished = false
    }

    ToolInfoCard(text = "আরামদায়ক ভঙ্গিতে বসুন বা শুয়ে পড়ুন। পেলভিক ফ্লোরের পেশি ৫ সেকেন্ড চেপে ধরুন, তারপর ৫ সেকেন্ড শিথিল করুন। মোট ৮ বার করুন। ব্যথা বা অস্বস্তি হলে থামুন এবং চিকিৎসকের পরামর্শ নিন।")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f).solidOverSurface()
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.32f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Surface(
                color = if (isContracting) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                shape = PillShape
            ) {
                Text(
                    text = when {
                        isFinished -> "সেশন সম্পন্ন হয়েছে 🎉"
                        isContracting -> "সংকোচন"
                        else -> "শিথিল"
                    },
                    style = AppText.bodySmallBold,
                    color = if (isContracting) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.xs)
                )
            }

            Text(
                text = "${bn(secondsLeft)} সেকেন্ড",
                style = AppText.displaySmall,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "পুনরাবৃত্তি: ${bn(completedReps)} / ${bn(totalReps)}",
                style = AppText.bodySmallSemi,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                PrimaryButton(
                    onClick = {
                        if (!isRunning) {
                            if (isFinished) resetSession()
                            isRunning = true
                        } else {
                            isRunning = false
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kegel_start_pause_button")
                ) {
                    Text(
                        text = when {
                            isRunning -> "বিরতি দিন"
                            isFinished -> "আবার শুরু করুন"
                            else -> "শুরু করুন"
                        },
                        style = AppText.bodySmallBold
                    )
                }
                SecondaryButton(
                    onClick = { resetSession() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("রিসেট", style = AppText.bodySmallBold)
                }
            }
        }
    }
}

@Composable
private fun PregnancyNotesToolContent(
    notes: List<PregnancyNote>,
    onAddNote: (String) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }

    ToolInfoCard(text = "চেকআপের প্রশ্ন, চিকিৎসকের কথা বা নিজের অনুভূতি এখানে লিখে রাখুন। নোটগুলো শুধু এই ফোনেই সংরক্ষিত থাকে।")

    OutlinedTextField(
        value = input,
        onValueChange = { input = it },
        label = { Text("নতুন নোট লিখুন", style = AppText.bodySmall) },
        minLines = 2,
        shape = ControlShape,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pregnancy_note_input")
    )

    PrimaryButton(
        onClick = {
            if (input.isNotBlank()) {
                onAddNote(input)
                input = ""
            }
        },
        enabled = input.isNotBlank(),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pregnancy_note_add_button")
    ) {
        Text("নোট যোগ করুন", style = AppText.bodySmallBold)
    }

    Text(
        text = "আপনার নোটসমূহ (${bn(notes.size)})",
        style = AppText.titleSmallBold,
        color = MaterialTheme.colorScheme.onSurface
    )

    if (notes.isEmpty()) {
        EmptyState(
            emoji = "📝",
            title = "কোনো নোট নেই",
            message = "এখনো কোনো নোট যোগ করা হয়নি।",
            modifier = Modifier.fillMaxWidth()
        )
    } else {
        notes.forEach { note ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.22f).solidOverSurface(),
                shape = CompactCardShape,
                border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = Spacing.md, top = Spacing.sm, bottom = Spacing.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = Spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        Text(
                            text = note.text,
                            style = AppText.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = HabitDateAndReportEngine.formatShortDateBn(note.createdAtMillis),
                            style = AppText.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { onDeleteNote(note.id) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("pregnancy_note_delete_${note.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "নোট মুছুন",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PregnancyWeightToolContent(
    entries: List<PregnancyWeightEntry>,
    onAddWeight: (Float) -> Unit,
    onDeleteWeight: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    ToolInfoCard(text = "প্রতি সপ্তাহে বা চিকিৎসকের নির্দেশ অনুযায়ী নিজের ওজন লিখে রাখুন। একই দিনে নতুন ওজন দিলে পুরনোটি প্রতিস্থাপিত হবে।")

    OutlinedTextField(
        value = input,
        onValueChange = {
            input = it
            errorText = null
        },
        label = { Text("আজকের ওজন (কেজি)", style = AppText.bodySmall) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        isError = errorText != null,
        shape = ControlShape,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pregnancy_weight_input")
    )

    if (errorText != null) {
        Text(
            text = errorText ?: "",
            style = AppText.labelSmall,
            color = MaterialTheme.appColors.danger
        )
    }

    PrimaryButton(
        onClick = {
            val parsed = PregnancyDashboardFormat.parseWeightKg(input)
            if (parsed == null) {
                errorText = "২০ থেকে ২৫০ কেজির মধ্যে সঠিক ওজন লিখুন।"
            } else {
                onAddWeight(parsed)
                input = ""
                errorText = null
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pregnancy_weight_save_button")
    ) {
        Text("ওজন সংরক্ষণ করুন", style = AppText.bodySmallBold)
    }

    if (entries.isNotEmpty()) {
        val latest = entries.first()
        val earliest = entries.last()
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = CompactCardShape,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                Text(
                    text = "সর্বশেষ ওজন",
                    style = AppText.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "${PregnancyDashboardFormat.decimalBn(latest.weightKg.toDouble(), 1)} কেজি",
                    style = AppText.headlineMediumBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = HabitDateAndReportEngine.formatFullDateBn(latest.recordedAtMillis),
                    style = AppText.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                if (entries.size > 1) {
                    val diff = latest.weightKg - earliest.weightKg
                    val diffBn = PregnancyDashboardFormat.decimalBn(kotlin.math.abs(diff).toDouble(), 1)
                    val direction = when {
                        diff > 0.05f -> "শুরুর তুলনায় ${diffBn} কেজি বেশি"
                        diff < -0.05f -> "শুরুর তুলনায় ${diffBn} কেজি কম"
                        else -> "শুরুর ওজনের কাছাকাছি"
                    }
                    Text(
                        text = direction,
                        style = AppText.bodySmallSemi,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }

    Text(
        text = "ওজনের ইতিহাস (${bn(entries.size)})",
        style = AppText.titleSmallBold,
        color = MaterialTheme.colorScheme.onSurface
    )

    if (entries.isEmpty()) {
        EmptyState(
            emoji = "⚖️",
            title = "কোনো ওজন রেকর্ড নেই",
            message = "এখনো কোনো ওজন সংরক্ষিত হয়নি।",
            modifier = Modifier.fillMaxWidth()
        )
    } else {
        entries.take(20).forEach { entry ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.22f).solidOverSurface(),
                shape = CompactCardShape,
                border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .padding(start = Spacing.md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = HabitDateAndReportEngine.formatShortDateBn(entry.recordedAtMillis),
                        style = AppText.bodySmallSemi,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${PregnancyDashboardFormat.decimalBn(entry.weightKg.toDouble(), 1)} কেজি",
                        style = AppText.bodyMediumBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(
                        onClick = { onDeleteWeight(entry.id) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("pregnancy_weight_delete_${entry.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "ওজন মুছুন",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * Right-side modal menu drawer opened from the compact pregnancy dashboard header's ☰ button.
 * Houses Activity Report, Profile Settings, Calendar Date picker (female users), and Admin Add Post.
 */
@Composable
fun PregnancySideMenuDrawer(
    visible: Boolean,
    stageSubtitle: String,
    showCalendarAction: Boolean,
    isAdminMode: Boolean,
    onDismiss: () -> Unit,
    onOpenActivityReport: () -> Unit,
    onOpenProfileSettings: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenAdminAddPost: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = AppMotion.standardTween()),
            exit = fadeOut(animationSpec = AppMotion.standardTween())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .testTag("pregnancy_side_menu_scrim")
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = onDismiss
                    )
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInHorizontally(
                animationSpec = AppMotion.standardTween(),
                initialOffsetX = { it }
            ),
            exit = slideOutHorizontally(
                animationSpec = AppMotion.standardTween(),
                targetOffsetX = { it }
            ),
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                shadowElevation = 8.dp,
                shape = RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp),
                modifier = Modifier
                    .widthIn(min = 264.dp, max = 304.dp)
                    .fillMaxHeight()
                    .testTag("pregnancy_side_menu_drawer")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                ) {
                    // Compact brand drawer header
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.appColors.brandDeep,
                                        MaterialTheme.appColors.brandDarker
                                    )
                                )
                            )
                            .statusBarsPadding()
                            .padding(start = Spacing.lg, end = Spacing.xs, top = Spacing.sm, bottom = Spacing.md)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "মেনু",
                                style = AppText.titleMediumBold,
                                color = MaterialTheme.appColors.onBrand
                            )
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("pregnancy_side_menu_close")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "মেনু বন্ধ করুন",
                                    tint = MaterialTheme.appColors.onBrand
                                )
                            }
                        }
                        Text(
                            text = stageSubtitle,
                            style = AppText.labelSmall,
                            color = MaterialTheme.appColors.onBrand.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.md),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        PregnancySideMenuItem(
                            icon = Icons.Default.Assessment,
                            title = "অ্যাক্টিভিটি রিপোর্ট",
                            subtitle = "চেকলিস্ট, লক্ষণ ও মাসিক রিপোর্ট",
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f).solidOverSurface(),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            iconTint = MaterialTheme.colorScheme.primary,
                            testTagName = "pregnancy_activity_report_button",
                            onClick = onOpenActivityReport
                        )

                        PregnancySideMenuItem(
                            icon = Icons.Default.ManageAccounts,
                            title = "প্রোফাইল সেটিংস",
                            subtitle = "ধাপ, চক্র ও তথ্য পরিবর্তন করুন",
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f).solidOverSurface(),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            iconTint = MaterialTheme.colorScheme.primary,
                            testTagName = "pregnancy_profile_edit_button",
                            onClick = onOpenProfileSettings
                        )

                        if (showCalendarAction) {
                            PregnancySideMenuItem(
                                icon = Icons.Default.CalendarMonth,
                                title = "তারিখ নির্বাচন",
                                subtitle = "শেষ মাসিকের তারিখ আপডেট করুন",
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f).solidOverSurface(),
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                iconTint = MaterialTheme.colorScheme.primary,
                                testTagName = "pregnancy_calendar_button",
                                onClick = onOpenCalendar
                            )
                        }

                        if (isAdminMode) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = Spacing.xs),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            PregnancySideMenuItem(
                                icon = Icons.Default.PostAdd,
                                title = "নতুন পোস্ট (অ্যাডমিন)",
                                subtitle = "প্রেগন্যান্সি বিভাগে পোস্ট যোগ করুন",
                                containerColor = MaterialTheme.appColors.warningContainer,
                                contentColor = MaterialTheme.appColors.onWarningContainer,
                                iconTint = MaterialTheme.appColors.onWarningContainer,
                                testTagName = "pregnancy_admin_add_post_top_button",
                                onClick = onOpenAdminAddPost
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PregnancySideMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    containerColor: Color,
    contentColor: Color,
    iconTint: Color,
    testTagName: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = containerColor,
        shape = CompactCardShape,
        border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag(testTagName)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = AppText.bodyMediumBold,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = AppText.labelSmall,
                    color = contentColor.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
