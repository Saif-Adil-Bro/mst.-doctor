package com.health.knowledge.ui.habit

import android.app.TimePickerDialog
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.health.knowledge.data.local.entity.HabitEntity
import com.health.knowledge.data.local.entity.ReminderConfigEntity
import com.health.knowledge.habit.HabitAudioManager
import com.health.knowledge.habit.HabitScheduleCalculator
import com.health.knowledge.habit.WaterIntakeCalculator
import com.health.knowledge.ui.components.SecondaryButton
import com.health.knowledge.ui.components.WaterIntakeCalculatorDialog
import com.health.knowledge.ui.theme.appBorder
import com.health.knowledge.ui.theme.appColors
import com.health.knowledge.ui.theme.solidOverSurface
import java.util.Calendar
import kotlin.math.max
import com.health.knowledge.ui.theme.AppText
import com.health.knowledge.ui.theme.Spacing
import com.health.knowledge.ui.theme.ButtonShape
import com.health.knowledge.ui.theme.CardShape
import com.health.knowledge.ui.theme.CompactCardShape
import com.health.knowledge.ui.theme.ControlShape
import com.health.knowledge.ui.theme.DialogShape
import com.health.knowledge.ui.theme.AppMotion

val habitCategoryOptions = listOf(
    HabitScheduleCalculator.CATEGORY_MEAL_LINKED to "🍽️ খাবার",
    HabitScheduleCalculator.CATEGORY_MEDICATION to "💊 ওষুধ",
    HabitScheduleCalculator.CATEGORY_HYDRATION to "💧 পানি",
    HabitScheduleCalculator.CATEGORY_CUSTOM to "⏰ অন্যান্য"
)

val bengaliWeekDays = listOf(
    1 to "সোম",
    2 to "মঙ্গল",
    3 to "বুধ",
    4 to "বৃহঃ",
    5 to "শুক্র",
    6 to "শনি",
    7 to "রবি"
)

private data class QuickHabitTemplate(
    val label: String,
    val title: String,
    val category: String,
    val anchorTime: String,
    val preOffset: Int,
    val postOffset: Int,
    val soundKey: String
)

private val quickHabitTemplates = listOf(
    QuickHabitTemplate(
        label = "🍽️ দুপুরের খাবার",
        title = "দুপুরের খাবার",
        category = HabitScheduleCalculator.CATEGORY_MEAL_LINKED,
        anchorTime = "14:00",
        preOffset = 30,
        postOffset = 45,
        soundKey = HabitAudioManager.SOUND_WATER_DROP
    ),
    QuickHabitTemplate(
        label = "🌙 রাতের খাবার",
        title = "রাতের খাবার",
        category = HabitScheduleCalculator.CATEGORY_MEAL_LINKED,
        anchorTime = "20:30",
        preOffset = 30,
        postOffset = 45,
        soundKey = HabitAudioManager.SOUND_WATER_DROP
    ),
    QuickHabitTemplate(
        label = "💊 সকালের ওষুধ",
        title = "সকালের ওষুধ",
        category = HabitScheduleCalculator.CATEGORY_MEDICATION,
        anchorTime = "07:30",
        preOffset = 20,
        postOffset = 30,
        soundKey = HabitAudioManager.SOUND_MEDICATION_CHIME
    ),
    QuickHabitTemplate(
        label = "💧 বিকালের পানি",
        title = "বিকালের পানি",
        category = HabitScheduleCalculator.CATEGORY_HYDRATION,
        anchorTime = "17:00",
        preOffset = 15,
        postOffset = 30,
        soundKey = HabitAudioManager.SOUND_SOFT_BELL
    )
)

/**
 * 2-Column Side-by-Side Quick Menu Row placed directly below the Hero / Daily Tip section on HomeScreen:
 * - Left Card: হ্যাবিট প্ল্যানার
 * - Right Card: প্রেগন্যান্সি — আগে ও পরে
 * Uses pure icon buttons on the right (no text next to common arrow icons).
 */
@Composable
fun HomeHabitQuickMenuCard(
    activeHabitCount: Int,
    nextPostCountdownText: String?,
    onOpenHabitModule: () -> Unit,
    onOpenPregnancyModule: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val cardBg = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.36f).solidOverSurface()
    val borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        // Left Column Card: হ্যাবিট প্ল্যানার
        Card(
            modifier = Modifier
                .weight(1f)
                .testTag("habit_reminder_menu_card")
                .clip(CardShape)
                .clickable { onOpenHabitModule() },
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = cardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = appBorder(borderColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = ButtonShape,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AlarmOn,
                                contentDescription = "হ্যাবিট প্ল্যানার",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Pure Icon Button without text
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        shape = CircleShape,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "খুলুন",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Text(
                        text = "হ্যাবিট প্ল্যানার",
                        style = AppText.bodyMediumBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (!nextPostCountdownText.isNullOrBlank()) {
                            "⏱️ $nextPostCountdownText"
                        } else {
                            "${HabitScheduleCalculator.toBengaliDigits(activeHabitCount.toString())}টি চালু রুটিন"
                        },
                        style = AppText.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Right Column Card: প্রেগন্যান্সি — আগে ও পরে
        Card(
            modifier = Modifier
                .weight(1f)
                .testTag("pregnancy_planner_menu_card")
                .clip(CardShape)
                .clickable { onOpenPregnancyModule() },
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = cardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = appBorder(borderColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = ButtonShape,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("🤰", style = AppText.titleLarge)
                        }
                    }

                    // Pure Icon Button without text
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        shape = CircleShape,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "খুলুন",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Text(
                        text = "প্রেগন্যান্সি",
                        style = AppText.bodyMediumBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "আগে ও পরে",
                        style = AppText.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Clean Night-Time Quiet Hours & Bangla Voice / Sound Studio Tab Content.
 */
@Composable
fun SleepWindowAndAudioTabContent(
    sleepDndEnabled: Boolean,
    sleepStartHour: Int,
    sleepStartMinute: Int,
    sleepEndHour: Int,
    sleepEndMinute: Int,
    onToggleSleepDnd: (Boolean) -> Unit,
    onUpdateSleepWindow: (Int, Int, Int, Int) -> Unit,
    onPreviewAlert: (String, String, String) -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        // 1. Night Quiet Hours Card (No technical "DND" or "Sleep Window" terms)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = CardShape,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.30f).solidOverSurface()
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(Spacing.lg)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            shape = ButtonShape,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🌙", style = AppText.headlineMedium)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "রাতের নীরব সময়",
                                style = AppText.titleMediumBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (sleepDndEnabled) "ঘুমের সময় অ্যালার্ম নীরব থাকবে" else "নীরব মোড বন্ধ আছে",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (sleepDndEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = sleepDndEnabled,
                        onCheckedChange = onToggleSleepDnd,
                        modifier = Modifier.testTag("sleep_dnd_switch")
                    )
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = ButtonShape,
                        border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(ButtonShape)
                            .clickable {
                                TimePickerDialog(
                                    context,
                                    { _, h, m ->
                                        onUpdateSleepWindow(h, m, sleepEndHour, sleepEndMinute)
                                    },
                                    sleepStartHour,
                                    sleepStartMinute,
                                    false
                                ).show()
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(Spacing.md),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "🛌 শুরু",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = HabitScheduleCalculator.formatHourMinuteBengali(sleepStartHour, sleepStartMinute),
                                style = AppText.bodyMediumBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = ButtonShape,
                        border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(ButtonShape)
                            .clickable {
                                TimePickerDialog(
                                    context,
                                    { _, h, m ->
                                        onUpdateSleepWindow(sleepStartHour, sleepStartMinute, h, m)
                                    },
                                    sleepEndHour,
                                    sleepEndMinute,
                                    false
                                ).show()
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(Spacing.md),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "☀️ শেষ",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = HabitScheduleCalculator.formatHourMinuteBengali(sleepEndHour, sleepEndMinute),
                                style = AppText.bodyMediumBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // 2. Bangla Voice & Sound Studio Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = CardShape,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.30f).solidOverSurface()
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier.padding(Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            shape = ButtonShape,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🗣️", style = AppText.headlineMedium)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "বাংলা ভয়েস ও টিউন",
                                style = AppText.titleMediumBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "ট্যাপ করে ভয়েস ও টিউন শুনুন",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Pure Icon Button for Voice Test
                    FilledIconButton(
                        onClick = {
                            onPreviewAlert(
                                HabitScheduleCalculator.AUDIO_TTS_VOICE,
                                HabitAudioManager.SOUND_WATER_DROP,
                                "দুপুরের খাবারের ত্রিশ মিনিট বাকি। এখন এক গ্লাস পানি পান করুন।"
                            )
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Default.VolumeUp,
                            contentDescription = "বাংলা ভয়েস শুনুন",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    SoundStudioPreviewTile(
                        emoji = "💧",
                        title = "পানির শব্দ",
                        onClick = {
                            onPreviewAlert(
                                HabitScheduleCalculator.AUDIO_PRESET_TONE,
                                HabitAudioManager.SOUND_WATER_DROP,
                                ""
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SoundStudioPreviewTile(
                        emoji = "🔔",
                        title = "মৃদু ঘণ্টা",
                        onClick = {
                            onPreviewAlert(
                                HabitScheduleCalculator.AUDIO_PRESET_TONE,
                                HabitAudioManager.SOUND_SOFT_BELL,
                                ""
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SoundStudioPreviewTile(
                        emoji = "💊",
                        title = "ওষুধ টিউন",
                        onClick = {
                            onPreviewAlert(
                                HabitScheduleCalculator.AUDIO_PRESET_TONE,
                                HabitAudioManager.SOUND_MEDICATION_CHIME,
                                ""
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SoundStudioPreviewTile(
    emoji: String,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = ButtonShape,
        border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = modifier
            .clip(ButtonShape)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(vertical = Spacing.md, horizontal = Spacing.xs),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, style = AppText.headlineMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                text = title,
                style = AppText.bodySmallBold,
                maxLines = 2,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * 3-Step Guided Wizard Dialog with a Live Preview Card and crisp 1-2 word Bengali labels.
 * Common icons (Close, Back, Next, Volume) use pure IconButtons without duplicate text.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitEditorDialog(
    initialHabit: HabitEntity?,
    initialConfigs: List<ReminderConfigEntity>,
    onDismiss: () -> Unit,
    onPreviewAlert: (String, String, String) -> Unit,
    onSave: (
        existingId: String?,
        title: String,
        category: String,
        anchorTime: String,
        hasPre: Boolean,
        preOffset: Int,
        hasPost: Boolean,
        postOffset: Int,
        repeatDays: Set<Int>,
        audioMode: String,
        presetSoundKey: String,
        preMsg: String,
        exactMsg: String,
        postMsg: String
    ) -> Unit
) {
    val context = LocalContext.current
    var currentStep by remember { mutableIntStateOf(1) }

    var title by remember { mutableStateOf(initialHabit?.title ?: "দুপুরের খাবার") }
    var category by remember { mutableStateOf(initialHabit?.category ?: HabitScheduleCalculator.CATEGORY_MEAL_LINKED) }
    var anchorTime by remember { mutableStateOf(initialHabit?.anchorTime ?: "14:00") }
    var hasPre by remember { mutableStateOf((initialHabit?.hasPreReminder ?: 1) == 1) }
    var preOffset by remember { mutableIntStateOf(initialHabit?.preOffsetMins ?: 30) }
    var hasPost by remember { mutableStateOf((initialHabit?.hasPostReminder ?: 1) == 1) }
    var postOffset by remember { mutableIntStateOf(initialHabit?.postOffsetMins ?: 45) }
    var repeatDays by remember {
        mutableStateOf(
            HabitScheduleCalculator.parseRepeatDays(initialHabit?.repeatDays ?: "[1,2,3,4,5,6,7]")
        )
    }

    val exactCfg = initialConfigs.firstOrNull { it.phase == HabitScheduleCalculator.PHASE_EXACT_EVENT }
    val preCfg = initialConfigs.firstOrNull { it.phase == HabitScheduleCalculator.PHASE_PRE_EVENT }
    val postCfg = initialConfigs.firstOrNull { it.phase == HabitScheduleCalculator.PHASE_POST_EVENT }

    var audioMode by remember {
        mutableStateOf(exactCfg?.audioMode ?: HabitScheduleCalculator.AUDIO_TTS_VOICE)
    }
    var presetSoundKey by remember {
        mutableStateOf(exactCfg?.presetSoundKey ?: HabitAudioManager.SOUND_WATER_DROP)
    }
    var preMsg by remember { mutableStateOf(preCfg?.messageTemplate ?: "") }
    var exactMsg by remember { mutableStateOf(exactCfg?.messageTemplate ?: "") }
    var postMsg by remember { mutableStateOf(postCfg?.messageTemplate ?: "") }
    var showCustomMessages by remember {
        mutableStateOf(preMsg.isNotBlank() || exactMsg.isNotBlank() || postMsg.isNotBlank())
    }
    var showWaterCalculator by remember { mutableStateOf(false) }
    var waterTargetResult by remember { mutableStateOf<WaterIntakeCalculator.Result?>(null) }

    val (anchorH, anchorM) = HabitScheduleCalculator.parseAnchorTime(anchorTime)
    val anchorCal = remember(anchorH, anchorM) {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, anchorH)
            set(Calendar.MINUTE, anchorM)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
    val preCalculatedMillis = HabitScheduleCalculator.calculatePreEventTriggerMillis(anchorCal.timeInMillis, preOffset)
    val preTimeFormatted = HabitScheduleCalculator.formatMillisToBengaliTime(preCalculatedMillis)
    val anchorTimeFormatted = HabitScheduleCalculator.formatHourMinuteBengali(anchorH, anchorM)
    val postSampleMillis = HabitScheduleCalculator.calculateDynamicPostEventTriggerMillis(anchorCal.timeInMillis, postOffset)
    val postSampleFormatted = HabitScheduleCalculator.formatMillisToBengaliTime(postSampleMillis)

    if (showWaterCalculator) {
        WaterIntakeCalculatorDialog(
            onDismiss = { showWaterCalculator = false },
            onConfirm = { result ->
                waterTargetResult = result
                showWaterCalculator = false
            }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md, vertical = Spacing.md),
            shape = DialogShape,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialHabit == null) "নতুন রুটিন" else "রুটিন সম্পাদনা",
                        style = AppText.titleMediumBold
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "বন্ধ")
                    }
                }

                // ── LIVE TIMELINE PREVIEW CARD (3 Equal Columns, Zero Overlap) ──
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.34f).solidOverSurface(),
                    shape = CompactCardShape,
                    border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(Spacing.md),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = title.ifBlank { "স্বাস্থ্য রুটিন" },
                                style = AppText.bodyMediumBold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${HabitScheduleCalculator.toBengaliDigits(repeatDays.size.toString())} দিন",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LivePreviewStepPill(
                                label = if (hasPre) "${HabitScheduleCalculator.toBengaliDigits(preOffset.toString())}মি আগে" else "আগে",
                                value = if (hasPre) preTimeFormatted else "বন্ধ",
                                active = hasPre,
                                modifier = Modifier.weight(1f)
                            )
                            LivePreviewStepPill(
                                label = "মূল সময়",
                                value = anchorTimeFormatted,
                                active = true,
                                isHighlight = true,
                                modifier = Modifier.weight(1f)
                            )
                            LivePreviewStepPill(
                                label = if (hasPost) "${HabitScheduleCalculator.toBengaliDigits(postOffset.toString())}মি পরে" else "পরে",
                                value = if (hasPost) postSampleFormatted else "বন্ধ",
                                active = hasPost,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // ── 3-STEP INDICATOR PILLS ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    WizardStepTabChip(
                        stepNum = "১",
                        label = "সময়",
                        selected = currentStep == 1,
                        onClick = { currentStep = 1 },
                        modifier = Modifier.weight(1f)
                    )
                    WizardStepTabChip(
                        stepNum = "২",
                        label = "টাইমার",
                        selected = currentStep == 2,
                        onClick = { currentStep = 2 },
                        modifier = Modifier.weight(1f)
                    )
                    WizardStepTabChip(
                        stepNum = "৩",
                        label = "সাউন্ড",
                        selected = currentStep == 3,
                        onClick = { currentStep = 3 },
                        modifier = Modifier.weight(1f)
                    )
                }

                // ── STEP CONTENT ──
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        fadeIn(AppMotion.fastTween()) togetherWith fadeOut(AppMotion.fastTween())
                    },
                    label = "wizard_step_content"
                ) { step ->
                    when (step) {
                        1 -> {
                            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                                if (initialHabit == null) {
                                    Text(
                                        text = "প্রিসেট:",
                                        style = AppText.bodySmallBold
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                    ) {
                                        quickHabitTemplates.forEach { tpl ->
                                            AssistChip(
                                                onClick = {
                                                    title = tpl.title
                                                    category = tpl.category
                                                    anchorTime = tpl.anchorTime
                                                    preOffset = tpl.preOffset
                                                    postOffset = tpl.postOffset
                                                    presetSoundKey = tpl.soundKey
                                                },
                                                label = { Text(tpl.label, style = AppText.bodySmall) }
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = title,
                                    onValueChange = { title = it },
                                    label = { Text("নাম") },
                                    placeholder = { Text("যেমন: দুপুরের খাবার") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("habit_title_input")
                                )

                                Text(
                                    text = "ধরন:",
                                    style = AppText.bodySmallBold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                ) {
                                    habitCategoryOptions.forEach { (catKey, catLabel) ->
                                        val isSelected = category == catKey
                                        Surface(
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.30f)
                                            },
                                            shape = ControlShape,
                                            border = appBorder(
                                                if (isSelected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(ControlShape)
                                                .clickable {
                                                    category = catKey
                                                    if (catKey == HabitScheduleCalculator.CATEGORY_MEDICATION) {
                                                        presetSoundKey = HabitAudioManager.SOUND_MEDICATION_CHIME
                                                    }
                                                }
                                        ) {
                                            Text(
                                                style = AppText.bodySmallBold,
                                                text = catLabel,
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(vertical = Spacing.md, horizontal = Spacing.xs)
                                            )
                                        }
                                    }
                                }

                                // Hydration target calculator guidance (HabitEntity has no numeric target field)
                                if (category == HabitScheduleCalculator.CATEGORY_HYDRATION) {
                                    SecondaryButton(
                                        onClick = { showWaterCalculator = true },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("ওজন অনুযায়ী হিসাব করুন")
                                    }

                                    waterTargetResult?.let { result ->
                                        val isHigh = result.exceedsWarningThreshold
                                        Surface(
                                            color = if (isHigh) {
                                                MaterialTheme.appColors.warningContainer
                                            } else {
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.10f).solidOverSurface()
                                            },
                                            shape = CompactCardShape,
                                            border = appBorder(
                                                if (isHigh) MaterialTheme.appColors.warning
                                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(Spacing.md),
                                                verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                                            ) {
                                                Text(
                                                    text = "দৈনিক পানির লক্ষ্য (পথনির্দেশ)",
                                                    style = AppText.labelMediumBold,
                                                    color = if (isHigh) {
                                                        MaterialTheme.appColors.onWarningContainer
                                                    } else {
                                                        MaterialTheme.colorScheme.primary
                                                    }
                                                )
                                                Text(
                                                    text = WaterIntakeCalculator.targetSummaryBn(result),
                                                    style = AppText.bodyMediumBold,
                                                    color = if (isHigh) {
                                                        MaterialTheme.appColors.onWarningContainer
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurface
                                                    }
                                                )
                                                Text(
                                                    text = "এটি শুধু পথনির্দেশ হিসেবে দেখানো হচ্ছে।",
                                                    style = AppText.labelSmall,
                                                    color = if (isHigh) {
                                                        MaterialTheme.appColors.onWarningContainer
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    }
                                                )
                                                if (isHigh) {
                                                    Text(
                                                        text = WaterIntakeCalculator.HIGH_WARNING_BN,
                                                        style = AppText.bodySmall,
                                                        color = MaterialTheme.appColors.onWarningContainer
                                                    )
                                                }
                                                Text(
                                                    text = WaterIntakeCalculator.FOOD_AND_KIDNEY_NOTE_BN,
                                                    style = AppText.bodySmall,
                                                    color = if (isHigh) {
                                                        MaterialTheme.appColors.onWarningContainer
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                // Clean Anchor Time Picker Card (No T_anchor or 14:00 jargon)
                                Surface(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                                    shape = CompactCardShape,
                                    border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(CompactCardShape)
                                        .clickable {
                                            TimePickerDialog(
                                                context,
                                                { _, h, m ->
                                                    anchorTime = "%02d:%02d".format(h, m)
                                                },
                                                anchorH,
                                                anchorM,
                                                false
                                            ).show()
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = Spacing.lg, vertical = Spacing.md),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "মূল সময়",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = anchorTimeFormatted,
                                                style = AppText.titleMediumBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        FilledTonalButton(
                                            onClick = {
                                                TimePickerDialog(
                                                    context,
                                                    { _, h, m ->
                                                        anchorTime = "%02d:%02d".format(h, m)
                                                    },
                                                    anchorH,
                                                    anchorM,
                                                    false
                                                ).show()
                                            },
                                            shape = ControlShape
                                        ) {
                                            Text("বদলান", style = AppText.titleLarge)
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                                // Pre-Event Offset Card
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f),
                                    shape = CompactCardShape,
                                    border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(Spacing.md)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "আগের অ্যালার্ম",
                                                    style = AppText.bodyMediumBold
                                                )
                                                Text(
                                                    text = if (hasPre) "$preTimeFormatted (${HabitScheduleCalculator.toBengaliDigits(preOffset.toString())}মি আগে)" else "বন্ধ",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            Switch(checked = hasPre, onCheckedChange = { hasPre = it })
                                        }
                                        if (hasPre) {
                                            Spacer(Modifier.height(8.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                                            ) {
                                                listOf(15, 20, 30, 45, 60).forEach { mins ->
                                                    val selected = preOffset == mins
                                                    Surface(
                                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                                        shape = ControlShape,
                                                        border = appBorder(
                                                            if (selected) MaterialTheme.colorScheme.primary
                                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                        ),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(ControlShape)
                                                            .clickable { preOffset = mins }
                                                    ) {
                                                        Text(
                                                            style = AppText.bodySmallBold,
                                                            text = "${HabitScheduleCalculator.toBengaliDigits(mins.toString())}মি",
                                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                            textAlign = TextAlign.Center,
                                                            modifier = Modifier.padding(vertical = Spacing.sm)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Post-Event Offset Card
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f),
                                    shape = CompactCardShape,
                                    border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(Spacing.md)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "পরের অ্যালার্ম",
                                                    style = AppText.bodyMediumBold
                                                )
                                                Text(
                                                    text = if (hasPost) "সম্পন্নের ${HabitScheduleCalculator.toBengaliDigits(postOffset.toString())}মি পরে" else "বন্ধ",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            Switch(checked = hasPost, onCheckedChange = { hasPost = it })
                                        }
                                        if (hasPost) {
                                            Spacer(Modifier.height(8.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                                            ) {
                                                listOf(15, 30, 45, 60, 90).forEach { mins ->
                                                    val selected = postOffset == mins
                                                    Surface(
                                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                                        shape = ControlShape,
                                                        border = appBorder(
                                                            if (selected) MaterialTheme.colorScheme.primary
                                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                        ),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(ControlShape)
                                                            .clickable { postOffset = mins }
                                                    ) {
                                                        Text(
                                                            style = AppText.bodySmallBold,
                                                            text = "${HabitScheduleCalculator.toBengaliDigits(mins.toString())}মি",
                                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                            textAlign = TextAlign.Center,
                                                            modifier = Modifier.padding(vertical = Spacing.sm)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // 7-Day Selector
                                Text(
                                    text = "দিন:",
                                    style = AppText.bodySmallBold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                                ) {
                                    bengaliWeekDays.forEach { (dayNum, dayLabel) ->
                                        val isSelected = dayNum in repeatDays
                                        Surface(
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                            shape = ControlShape,
                                            border = appBorder(
                                                if (isSelected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(ControlShape)
                                                .clickable {
                                                    val next = repeatDays.toMutableSet()
                                                    if (isSelected && next.size > 1) {
                                                        next.remove(dayNum)
                                                    } else {
                                                        next.add(dayNum)
                                                    }
                                                    repeatDays = next
                                                }
                                        ) {
                                            Text(
                                                text = dayLabel,
                                                style = AppText.labelSmallBold,
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = Spacing.md)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                                Text(
                                    text = "ধরন:",
                                    style = AppText.bodySmallBold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                ) {
                                    listOf(
                                        HabitScheduleCalculator.AUDIO_TTS_VOICE to "🗣️ বাংলা ভয়েস",
                                        HabitScheduleCalculator.AUDIO_PRESET_TONE to "🔔 টিউন",
                                        HabitScheduleCalculator.AUDIO_SYSTEM_DEFAULT to "📱 ডিফল্ট"
                                    ).forEach { (modeKey, modeLabel) ->
                                        val selected = audioMode == modeKey
                                        Surface(
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.30f),
                                            shape = ControlShape,
                                            border = appBorder(
                                                if (selected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(ControlShape)
                                                .clickable { audioMode = modeKey }
                                        ) {
                                            Text(
                                                style = AppText.bodySmallBold,
                                                text = modeLabel,
                                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(vertical = Spacing.md, horizontal = Spacing.xs)
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "সাউন্ড:",
                                        style = AppText.bodySmallBold
                                    )
                                    // Pure Icon Button for audio test
                                    FilledTonalIconButton(
                                        onClick = {
                                            val sample = exactMsg.ifBlank {
                                                "${title.ifBlank { "স্বাস্থ্য রুটিন" }} এর সময় হয়েছে।"
                                            }
                                            onPreviewAlert(audioMode, presetSoundKey, sample)
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.VolumeUp,
                                            contentDescription = "শুনুন",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                ) {
                                    listOf(
                                        HabitAudioManager.SOUND_WATER_DROP to "💧 পানির শব্দ",
                                        HabitAudioManager.SOUND_SOFT_BELL to "🔔 মৃদু ঘণ্টা",
                                        HabitAudioManager.SOUND_MEDICATION_CHIME to "💊 ওষুধ টিউন"
                                    ).forEach { (soundKey, soundLabel) ->
                                        val selected = presetSoundKey == soundKey
                                        Surface(
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.30f),
                                            shape = ControlShape,
                                            border = appBorder(
                                                if (selected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(ControlShape)
                                                .clickable { presetSoundKey = soundKey }
                                        ) {
                                            Text(
                                                style = AppText.bodySmallBold,
                                                text = soundLabel,
                                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(vertical = Spacing.md, horizontal = Spacing.xs)
                                            )
                                        }
                                    }
                                }

                                // Collapsible optional custom Bangla messages
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f),
                                    shape = ButtonShape,
                                    border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(Spacing.md)) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { showCustomMessages = !showCustomMessages },
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "কাস্টম মেসেজ (ঐচ্ছিক)",
                                                style = AppText.bodySmallBold
                                            )
                                            Icon(
                                                imageVector = if (showCustomMessages) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                contentDescription = null
                                            )
                                        }
                                        AnimatedVisibility(
                                            visible = showCustomMessages,
                                            enter = expandVertically() + fadeIn(),
                                            exit = shrinkVertically() + fadeOut()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(top = Spacing.sm),
                                                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                                            ) {
                                                OutlinedTextField(
                                                    value = preMsg,
                                                    onValueChange = { preMsg = it },
                                                    label = { Text("আগের মেসেজ") },
                                                    maxLines = 2,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                OutlinedTextField(
                                                    value = exactMsg,
                                                    onValueChange = { exactMsg = it },
                                                    label = { Text("মূল সময়ের মেসেজ") },
                                                    maxLines = 2,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                OutlinedTextField(
                                                    value = postMsg,
                                                    onValueChange = { postMsg = it },
                                                    label = { Text("পরের মেসেজ") },
                                                    maxLines = 2,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ── BOTTOM WIZARD NAVIGATION BAR (Pure Icon for Back, Clean 1-2 Word Button for Next/Save) ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStep > 1) {
                        OutlinedIconButton(
                            onClick = { currentStep -= 1 },
                            shape = ButtonShape,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "পেছনে"
                            )
                        }
                    } else {
                        TextButton(onClick = onDismiss) {
                            Text("বাতিল")
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (currentStep < 3) {
                            if (initialHabit != null) {
                                OutlinedButton(
                                    onClick = {
                                        onSave(
                                            initialHabit.id,
                                            title,
                                            category,
                                            anchorTime,
                                            hasPre,
                                            max(5, preOffset),
                                            hasPost,
                                            max(5, postOffset),
                                            repeatDays,
                                            audioMode,
                                            presetSoundKey,
                                            preMsg,
                                            exactMsg,
                                            postMsg
                                        )
                                    },
                                    shape = ButtonShape
                                ) {
                                    Text("সেভ")
                                }
                            }

                            FilledIconButton(
                                onClick = { currentStep += 1 },
                                shape = ButtonShape,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "পরবর্তী"
                                )
                            }
                        } else {
                            Button(
                                onClick = {
                                    onSave(
                                        initialHabit?.id,
                                        title,
                                        category,
                                        anchorTime,
                                        hasPre,
                                        max(5, preOffset),
                                        hasPost,
                                        max(5, postOffset),
                                        repeatDays,
                                        audioMode,
                                        presetSoundKey,
                                        preMsg,
                                        exactMsg,
                                        postMsg
                                    )
                                },
                                shape = ButtonShape,
                                modifier = Modifier.testTag("save_habit_button")
                            ) {
                                Text("সেভ করুন", style = AppText.titleLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LivePreviewStepPill(
    label: String,
    value: String,
    active: Boolean,
    isHighlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        color = when {
            !active -> MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
            isHighlight -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
            else -> MaterialTheme.colorScheme.surface
        },
        shape = ControlShape,
        border = appBorder(
            if (isHighlight) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing.xs, vertical = Spacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                style = AppText.labelSmallBold,
                text = label,
                color = if (isHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                style = AppText.labelSmallBold,
                text = value,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WizardStepTabChip(
    stepNum: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    }
    val fg = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = bg,
        shape = ControlShape,
        border = appBorder(
            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        ),
        modifier = modifier
            .clip(ControlShape)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                style = AppText.bodySmallBold,
                text = "$stepNum. $label",
                color = fg,
                maxLines = 2
            )
        }
    }
}
