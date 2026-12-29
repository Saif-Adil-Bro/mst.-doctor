package com.health.knowledge.ui.pregnancy

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.health.knowledge.habit.HabitScheduleCalculator
import com.health.knowledge.pregnancy.BabySizeCatalog
import com.health.knowledge.pregnancy.PregnancyWeeklyDetailsCatalog
import com.health.knowledge.ui.theme.AppMotion
import com.health.knowledge.ui.theme.AppText
import com.health.knowledge.ui.theme.BadgeShape
import com.health.knowledge.ui.theme.CardShape
import com.health.knowledge.ui.theme.CompactCardShape
import com.health.knowledge.ui.theme.PillShape
import com.health.knowledge.ui.theme.Spacing
import com.health.knowledge.ui.theme.appBorder
import com.health.knowledge.ui.theme.appColors
import com.health.knowledge.ui.theme.solidOverSurface

/**
 * Detailed weekly pregnancy changes screen opened when the user taps either the
 * fruit photo or baby illustration on the dashboard hero section.
 *
 * TTS rules:
 * - Speaker button reads the complete page aloud in Bengali.
 * - Any other user interaction (tap anywhere outside the speaker button, scroll touch,
 *   week change, back navigation, or app pause/dispose) stops playback immediately.
 */
@Composable
fun PregnancyWeeklyDetailsPage(
    week: Int,
    onSelectWeek: (Int) -> Unit,
    isSpeaking: Boolean,
    onSpeakText: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayWeek = week.coerceIn(BabySizeCatalog.MIN_WEEK, BabySizeCatalog.MAX_WEEK)
    val details = remember(displayWeek) { PregnancyWeeklyDetailsCatalog.forWeek(displayWeek) }
    val babySize = remember(displayWeek) { BabySizeCatalog.forWeek(displayWeek) }
    val fullNarration = remember(displayWeek) { PregnancyWeeklyDetailsCatalog.buildFullNarrationBn(displayWeek) }
    val fetusDrawable = remember(displayWeek) { BabySizeMediaCatalog.fetusDrawableForWeek(displayWeek) }
    val fruitDrawable = remember(displayWeek) { BabySizeMediaCatalog.fruitDrawableForWeek(displayWeek) }
    val weekBn = remember(displayWeek) { HabitScheduleCalculator.toBengaliDigits(displayWeek.toString()) }
    val lengthBn = remember(babySize.lengthCm) { BabySizeCatalog.formatLengthBn(babySize.lengthCm) }
    val weightBn = remember(babySize.weightGrams) { BabySizeCatalog.formatWeightBn(babySize.weightGrams) }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var pageRootCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var speakerBoundsInRoot by remember { mutableStateOf<Rect?>(null) }

    val scrollState = rememberScrollState()

    // Stop TTS immediately when user begins scrolling
    LaunchedEffect(scrollState.isScrollInProgress, isSpeaking) {
        if (scrollState.isScrollInProgress && isSpeaking) {
            onStopSpeaking()
        }
    }

    // Stop TTS whenever user switches week while speaking
    LaunchedEffect(displayWeek) {
        if (isSpeaking) {
            onStopSpeaking()
        }
    }

    // Stop TTS when navigating away or disposing this page
    DisposableEffect(Unit) {
        onDispose {
            onStopSpeaking()
        }
    }

    // Stop TTS immediately when the app pauses or goes to background
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                onStopSpeaking()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("pregnancy_weekly_details_page")
            .onGloballyPositioned { pageRootCoords = it }
            .pointerInput(isSpeaking) {
                if (!isSpeaking) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(pass = PointerEventPass.Initial, requireUnconsumed = false)
                    val rootPos = pageRootCoords?.localToRoot(down.position)
                    val tappedSpeaker = rootPos != null && speakerBoundsInRoot?.contains(rootPos) == true
                    if (!tappedSpeaker) {
                        onStopSpeaking()
                    }
                }
            }
    ) {
        // 1. Dedicated Compact Single-Line Page Header: Back + Title ("এই সপ্তাহে মা ও শিশুর পরিবর্তনসমূহ") + Speaker (TTS) button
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
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .padding(horizontal = Spacing.xs, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                IconButton(
                    onClick = {
                        onStopSpeaking()
                        onBack()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("weekly_details_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "ড্যাশবোর্ডে ফিরে যান",
                        tint = MaterialTheme.appColors.onBrand
                    )
                }

                Text(
                    text = PregnancyWeeklyDetailsCatalog.PAGE_TITLE_BN,
                    style = AppText.titleMediumBold,
                    color = MaterialTheme.appColors.onBrand,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = {
                        if (isSpeaking) {
                            onStopSpeaking()
                        } else {
                            onSpeakText(fullNarration)
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .onGloballyPositioned { speakerBoundsInRoot = it.boundsInRoot() }
                        .testTag("weekly_details_tts_button")
                ) {
                    Surface(
                        color = if (isSpeaking) {
                            MaterialTheme.appColors.warningContainer
                        } else {
                            MaterialTheme.appColors.onBrand.copy(alpha = 0.20f)
                        },
                        shape = CircleShape,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                contentDescription = if (isSpeaking) "পড়া বন্ধ করুন" else "পুরো পেজ শুনুন",
                                tint = if (isSpeaking) {
                                    MaterialTheme.appColors.onWarningContainer
                                } else {
                                    MaterialTheme.appColors.onBrand
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Scrollable weekly details body
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = Spacing.lg, vertical = Spacing.md)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
        // 2. Large Baby Image Showcase with Week Stepper & Fruit Reference Badge
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.28f).solidOverSurface(),
            shape = CardShape,
            border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("weekly_details_hero_visual")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                // Week switcher row (48dp touch targets)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = {
                            onStopSpeaking()
                            onSelectWeek(displayWeek - 1)
                        },
                        enabled = displayWeek > BabySizeCatalog.MIN_WEEK,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("weekly_details_prev_week")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "আগের সপ্তাহ",
                            tint = if (displayWeek > BabySizeCatalog.MIN_WEEK) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            }
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = PillShape
                    ) {
                        Text(
                            text = "সপ্তাহ $weekBn • ${BabySizeMediaCatalog.stageCaptionBn(displayWeek)}",
                            style = AppText.labelSmallBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs)
                        )
                    }

                    IconButton(
                        onClick = {
                            onStopSpeaking()
                            onSelectWeek(displayWeek + 1)
                        },
                        enabled = displayWeek < BabySizeCatalog.MAX_WEEK,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("weekly_details_next_week")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "পরের সপ্তাহ",
                            tint = if (displayWeek < BabySizeCatalog.MAX_WEEK) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            }
                        )
                    }
                }

                // Large baby illustration with overlapping circular fruit reference badge
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(184.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = CircleShape,
                        border = appBorder(MaterialTheme.appColors.brandGold.copy(alpha = 0.72f), width = 2.dp),
                        modifier = Modifier.size(172.dp)
                    ) {
                        Crossfade(
                            targetState = fetusDrawable,
                            animationSpec = AppMotion.mediumTween(),
                            label = "weekly_details_baby_image"
                        ) { resId ->
                            SubcomposeAsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(resId)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "সপ্তাহ $weekBn-এর গর্ভের শিশুর সম্ভাব্য চিত্র",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                                loading = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ChildCare,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                            modifier = Modifier.size(48.dp)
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
                                            imageVector = Icons.Default.ChildCare,
                                            contentDescription = "গর্ভের শিশুর চিত্র",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(48.dp)
                                        )
                                    }
                                }
                            )
                        }
                    }

                    // Companion fruit photo badge
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = CircleShape,
                        border = appBorder(MaterialTheme.colorScheme.primary, width = 2.dp),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(58.dp)
                    ) {
                        SubcomposeAsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(fruitDrawable)
                                .crossfade(true)
                                .build(),
                            contentDescription = "${babySize.nameBn}-এর ছবি",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            error = {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Eco,
                                        contentDescription = babySize.nameBn,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        )
                    }
                }

                Text(
                    text = "শিশু এখন একটি ${babySize.nameBn}-এর সমান",
                    style = AppText.titleMediumBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                // 3. Metrics Strip: Week / Size Comparison / Length / Weight
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = CompactCardShape,
                    border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weekly_details_metrics_strip")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max)
                            .padding(vertical = Spacing.sm, horizontal = Spacing.xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MetricStripCell(
                            label = "সপ্তাহ",
                            value = weekBn,
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(vertical = Spacing.xs),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        )
                        MetricStripCell(
                            label = "তুলনা",
                            value = babySize.nameBn,
                            modifier = Modifier.weight(1.25f)
                        )
                        VerticalDivider(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(vertical = Spacing.xs),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        )
                        MetricStripCell(
                            label = "দৈর্ঘ্য",
                            value = lengthBn,
                            modifier = Modifier.weight(1.1f)
                        )
                        VerticalDivider(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(vertical = Spacing.xs),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        )
                        MetricStripCell(
                            label = "ওজন",
                            value = weightBn,
                            modifier = Modifier.weight(1.1f)
                        )
                    }
                }
            }
        }

        // 4. Four Structured Bullet Section Cards
        WeeklyDetailBulletCard(
            emoji = "👶",
            title = "শিশুর পরিবর্তন",
            bullets = details.babyChangesBn,
            testTagName = "weekly_section_baby_changes"
        )

        WeeklyDetailBulletCard(
            emoji = "🤰",
            title = "মায়ের পরিবর্তন",
            bullets = details.motherChangesBn,
            testTagName = "weekly_section_mother_changes"
        )

        WeeklyDetailBulletCard(
            emoji = "🩺",
            title = "সাধারণ লক্ষণ",
            bullets = details.commonSymptomsBn,
            testTagName = "weekly_section_common_symptoms"
        )

        WeeklyDetailBulletCard(
            emoji = "🌿",
            title = "নির্দেশনা",
            bullets = details.guidanceBn,
            testTagName = "weekly_section_guidance"
        )

        // 5. Warning Signs Card with Clear Doctor Consultation Advice
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("weekly_section_warning_signs"),
            shape = CardShape,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.appColors.dangerContainer
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = appBorder(MaterialTheme.appColors.danger.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.appColors.onDangerContainer,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "সতর্কতা লক্ষণ ও চিকিৎসকের পরামর্শ",
                        style = AppText.titleMediumBold,
                        color = MaterialTheme.appColors.onDangerContainer
                    )
                }
                Text(
                    text = "নিচের যেকোনো লক্ষণ দেখা দিলে দেরি না করে দ্রুত নিবন্ধিত স্ত্রীরোগ বিশেষজ্ঞ চিকিৎসক বা নিকটস্থ হাসপাতালে যোগাযোগ করুন:",
                    style = AppText.bodySmallSemi,
                    color = MaterialTheme.appColors.onDangerContainer
                )
                details.warningSignsBn.forEach { warning ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "•",
                            style = AppText.bodyMediumBold,
                            color = MaterialTheme.appColors.onDangerContainer
                        )
                        Text(
                            text = warning,
                            style = AppText.bodyMedium,
                            color = MaterialTheme.appColors.onDangerContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 6. Medical Disclaimer
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f).solidOverSurface(),
            shape = CompactCardShape,
            border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("weekly_details_medical_disclaimer")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.md),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(18.dp)
                        .padding(top = 2.dp)
                )
                Text(
                    text = PregnancyWeeklyDetailsCatalog.MEDICAL_DISCLAIMER_BN,
                    style = AppText.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(Spacing.lg))
        }
    }
}

@Composable
private fun MetricStripCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(horizontal = Spacing.xs)
            .semantics(mergeDescendants = true) {
                contentDescription = "$label: $value"
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = AppText.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Text(
            text = value,
            style = AppText.bodySmallBold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun WeeklyDetailBulletCard(
    emoji: String,
    title: String,
    bullets: List<String>,
    testTagName: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTagName),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f).solidOverSurface()
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f).solidOverSurface(),
                    shape = BadgeShape,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = emoji, style = AppText.bodyMedium)
                    }
                }
                Text(
                    text = title,
                    style = AppText.titleMediumBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            bullets.forEach { bullet ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "•",
                        style = AppText.bodyMediumBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = bullet,
                        style = AppText.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
