package com.health.knowledge.ui.pregnancy

import android.app.DatePickerDialog
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.health.knowledge.domain.model.Article
import com.health.knowledge.habit.HabitDateAndReportEngine
import com.health.knowledge.habit.HabitScheduleCalculator
import com.health.knowledge.pregnancy.IslamicPregnancyAmal
import com.health.knowledge.pregnancy.MaleHealthTip
import com.health.knowledge.pregnancy.PregnancyChecklistItem
import com.health.knowledge.pregnancy.PregnancyPlannerEngine
import com.health.knowledge.pregnancy.PregnancyQuote
import com.health.knowledge.pregnancy.PregnancyReminderPreset
import com.health.knowledge.ui.home.ArticleCard
import com.health.knowledge.ui.theme.appBorder
import com.health.knowledge.ui.theme.solidOverSurface
import com.health.knowledge.util.UserPreferencesManager
import java.util.Calendar
import com.health.knowledge.ui.theme.AppText
import com.health.knowledge.ui.theme.Spacing
import com.health.knowledge.ui.theme.ButtonShape
import com.health.knowledge.ui.theme.CardShape
import com.health.knowledge.ui.theme.CompactCardShape
import com.health.knowledge.ui.theme.ControlShape
import com.health.knowledge.ui.theme.appColors
import com.health.knowledge.ui.theme.PillShape

/**
 * Step-by-Step Profile Setup / Onboarding Wizard for "প্রেগন্যান্সি — আগে ও পরে".
 * Guides users sequentially:
 * - Step 1: Gender (Male -> direct entry to Male Dashboard; Female -> advances to Step 2)
 * - Step 2: Stage (Planning vs Pregnant)
 * - Step 3: Dates, cycle length, and symptoms report
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CycleDaysSelector(
    selectedCycleDays: Int,
    onCycleDaysChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val presetDays = listOf(26, 27, 28, 29, 30)
    val isCustom = selectedCycleDays !in presetDays
    val isAbnormal = selectedCycleDays < 21 || selectedCycleDays > 35

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = CompactCardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f).solidOverSurface()
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = appBorder(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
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
                Text(
                    text = "মাসিক চক্রের গড় দিন:",
                    style = AppText.bodySmallSemi,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    shape = ControlShape
                ) {
                    Text(
                        text = "${HabitScheduleCalculator.toBengaliDigits(selectedCycleDays.toString())} দিন",
                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                        style = AppText.bodySmallBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Presets row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                presetDays.forEach { days ->
                    val isChosen = selectedCycleDays == days
                    FilterChip(
                        selected = isChosen,
                        onClick = { onCycleDaysChanged(days) },
                        label = {
                            Text(
                                style = if (isChosen) AppText.bodySmallBold else AppText.labelMedium,
                                text = "${HabitScheduleCalculator.toBengaliDigits(days.toString())} দিন"
                            )
                        }
                    )
                }

                FilterChip(
                    selected = isCustom,
                    onClick = { /* Keep current custom selection */ },
                    label = {
                        Text(
                            style = if (isCustom) AppText.bodySmallBold else AppText.labelMedium,
                            text = if (isCustom) "✏️ কাস্টম (${HabitScheduleCalculator.toBengaliDigits(selectedCycleDays.toString())})" else "✏️ কাস্টম দিন"
                        )
                    }
                )
            }

            // Custom Stepper (- and +)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Spacing.xs),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedIconButton(
                    onClick = {
                        if (selectedCycleDays > 18) onCycleDaysChanged(selectedCycleDays - 1)
                    },
                    enabled = selectedCycleDays > 18,
                    modifier = Modifier.size(36.dp),
                    shape = CircleShape
                ) {
                    Icon(
                        Icons.Default.Remove,
                        contentDescription = "১ দিন কমান",
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = "${HabitScheduleCalculator.toBengaliDigits(selectedCycleDays.toString())} দিন",
                    modifier = Modifier.padding(horizontal = Spacing.lg),
                    style = AppText.titleMediumBold,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedIconButton(
                    onClick = {
                        if (selectedCycleDays < 60) onCycleDaysChanged(selectedCycleDays + 1)
                    },
                    enabled = selectedCycleDays < 60,
                    modifier = Modifier.size(36.dp),
                    shape = CircleShape
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "১ দিন বাড়ান",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (isAbnormal) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                    shape = ControlShape,
                    border = appBorder(MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        Text("⚠️", style = AppText.bodyMedium)
                        Text(
                            text = "আপনার মাসিক চক্রটি স্বাভাবিক গড় (২১–৩৫ দিন) থেকে কিছুটা ভিন্ন। অনিয়মিত চক্রের ক্ষেত্রে প্রাকৃতিক সুষম খাবার, মেথি/কালোজিরা ও পর্যাপ্ত বিশ্রামের দিকে নজর দিন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PregnancyNoProfileState(
    onCreateProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(horizontal = Spacing.lg)
            .testTag("pregnancy_no_profile_state"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = CardShape,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f).solidOverSurface()
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.38f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    shape = CircleShape,
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("🤰", style = AppText.displayMedium)
                    }
                }
                Text(
                    text = "এখনো কোনো প্রোফাইল তৈরি হয়নি",
                    style = AppText.titleMediumBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "গর্ভাবস্থার সপ্তাহ, শিশুর বৃদ্ধি, আসন্ন তারিখ ও আজকের করণীয় ব্যক্তিগতভাবে দেখতে প্রথমে আপনার প্রোফাইল তৈরি করুন। তারিখ আপনি নিজেই বাছাই করবেন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(Spacing.xs))
                Button(
                    onClick = onCreateProfile,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("create_pregnancy_profile_button"),
                    shape = CompactCardShape
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(Spacing.sm))
                    Text(
                        text = "প্রোফাইল তৈরি করুন",
                        style = AppText.bodyMediumBold
                    )
                }
            }
        }
    }
}

@Composable
fun PregnancyMedicalDisclaimerFooter(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("pregnancy_medical_disclaimer_card"),
        shape = CompactCardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f).solidOverSurface()
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = appBorder(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Text("⚖️", style = AppText.headlineMedium)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                Text(
                    text = "চিকিৎসা সংক্রান্ত দায়মুক্তি (Medical Disclaimer)",
                    style = AppText.bodySmallBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "বিশেষ দ্রষ্টব্য: এই অ্যাপের সকল তথ্য শুধুমাত্র প্রাকৃতিক জীবনযাপন ও স্বাস্থ্য সচেতনতার উদ্দেশ্যে প্রদান করা হয়েছে। মা ও শিশুর যেকোনো শারীরিক জটিলতায় অবশ্যই বিশেষজ্ঞ চিকিৎসকের পরামর্শ নিন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Step-by-Step Profile Setup / Onboarding Wizard for "প্রেগন্যান্সি — আগে ও পরে".
 * Guides users sequentially:
 * - Step 1: Gender (Male -> direct entry to Male Dashboard; Female -> advances to Step 2)
 * - Step 2: Stage (Planning vs Pregnant vs Postpartum)
 * - Step 3: Dates, cycle length, and symptoms report
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PregnancyProfileOnboardingView(
    currentStep: Int = 1,
    onStepChange: (Int) -> Unit = {},
    initialGender: String,
    initialStageMode: String,
    initialStartMillis: Long,
    initialPeriodEndMillis: Long = 0L,
    initialCycleDays: Int,
    initialSymptoms: Set<String>,
    initialDeliveryMillis: Long = 0L,
    initialDeliveryType: String = UserPreferencesManager.DELIVERY_TYPE_NORMAL,
    initialBabyGender: String = UserPreferencesManager.BABY_GENDER_UNSPECIFIED,
    onCompleteSetup: (
        gender: String,
        stageMode: String,
        startMillis: Long,
        cycleDays: Int,
        symptoms: Set<String>,
        periodEndMillis: Long,
        deliveryMillis: Long,
        deliveryType: String,
        babyGender: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var selectedGender by remember(initialGender) { mutableStateOf(initialGender) }
    var selectedStage by remember(initialStageMode) { mutableStateOf(initialStageMode) }
    var pickedStartMillis by remember(initialStartMillis) { mutableLongStateOf(initialStartMillis) }
    var pickedEndMillis by remember(initialPeriodEndMillis) { mutableLongStateOf(initialPeriodEndMillis) }
    var selectedCycleDays by remember(initialCycleDays) { mutableIntStateOf(initialCycleDays) }
    var selectedSymptoms by remember(initialSymptoms) { mutableStateOf(initialSymptoms) }
    var pickedDeliveryMillis by remember(initialDeliveryMillis) {
        mutableLongStateOf(if (initialDeliveryMillis > 0L) initialDeliveryMillis else 0L)
    }
    var selectedDeliveryType by remember(initialDeliveryType) { mutableStateOf(initialDeliveryType) }
    var selectedBabyGender by remember(initialBabyGender) { mutableStateOf(initialBabyGender) }

    val isMale = selectedGender == UserPreferencesManager.GENDER_MALE
    val progress = if (isMale) 1f else (currentStep.toFloat() / 3f)
    val todayStartMillis = remember {
        HabitDateAndReportEngine.startOfDayMillis(System.currentTimeMillis())
    }

    // No default dates: first-time profile creation starts empty and the user must pick dates.
    val startDateError: String? = when {
        pickedStartMillis <= 0L -> null
        pickedStartMillis > todayStartMillis -> "ভবিষ্যতের তারিখ বাছাই করা যাবে না। আজ বা আগের তারিখ বাছাই করুন।"
        else -> null
    }
    val endDateError: String? = when {
        pickedEndMillis <= 0L -> null
        pickedStartMillis <= 0L -> "আগে মাসিক শুরুর তারিখ বাছাই করুন।"
        pickedEndMillis < pickedStartMillis -> "মাসিক শেষের তারিখ শুরুর তারিখের আগে হতে পারে না।"
        pickedEndMillis > todayStartMillis -> "ভবিষ্যতের তারিখ বাছাই করা যাবে না।"
        else -> null
    }
    val deliveryDateError: String? = when {
        pickedDeliveryMillis <= 0L -> null
        pickedDeliveryMillis > todayStartMillis -> "সন্তানের জন্মের তারিখ ভবিষ্যতে হতে পারে না। আজ বা আগের তারিখ বাছাই করুন।"
        else -> null
    }
    val requiredDateMissing = when {
        isMale -> false
        selectedStage == UserPreferencesManager.STAGE_POSTPARTUM -> pickedDeliveryMillis <= 0L
        else -> pickedStartMillis <= 0L
    }
    val dateValidationError: String? = when {
        !isMale && selectedStage != UserPreferencesManager.STAGE_POSTPARTUM && startDateError != null -> startDateError
        !isMale && selectedStage == UserPreferencesManager.STAGE_PRE_CONCEPTION && endDateError != null -> endDateError
        !isMale && selectedStage == UserPreferencesManager.STAGE_POSTPARTUM && deliveryDateError != null -> deliveryDateError
        else -> null
    }
    val canSaveProfile = !requiredDateMissing && dateValidationError == null
    val startPickedForPreview = pickedStartMillis > 0L && startDateError == null
    val deliveryPickedForPreview = pickedDeliveryMillis > 0L && deliveryDateError == null

    val liveTimeline = remember(pickedStartMillis, selectedCycleDays) {
        PregnancyPlannerEngine.calculateTimelineStatus(
            startMillis = pickedStartMillis,
            cycleDays = selectedCycleDays
        )
    }
    val liveFertile = remember(pickedStartMillis, pickedEndMillis, selectedCycleDays) {
        PregnancyPlannerEngine.calculateFertileWindow(
            lastPeriodStartMillis = pickedStartMillis,
            lastPeriodEndMillis = pickedEndMillis,
            cycleDays = selectedCycleDays
        )
    }
    val liveBabyAge = remember(pickedDeliveryMillis, selectedDeliveryType, selectedBabyGender) {
        PregnancyPlannerEngine.calculateBabyAge(
            deliveryMillis = pickedDeliveryMillis,
            deliveryType = selectedDeliveryType,
            babyGender = selectedBabyGender
        )
    }

    fun openStartDatePicker() {
        val cal = Calendar.getInstance().apply {
            if (pickedStartMillis > 0L) timeInMillis = pickedStartMillis
        }
        val dialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                pickedStartMillis = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        dialog.datePicker.maxDate = System.currentTimeMillis()
        dialog.show()
    }

    fun openEndDatePicker() {
        val baseTime = when {
            pickedEndMillis > 0L -> pickedEndMillis
            pickedStartMillis > 0L -> pickedStartMillis
            else -> System.currentTimeMillis()
        }
        val cal = Calendar.getInstance().apply { timeInMillis = baseTime }
        val dialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                pickedEndMillis = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        dialog.datePicker.maxDate = System.currentTimeMillis()
        dialog.show()
    }

    fun openDeliveryDatePicker() {
        val cal = Calendar.getInstance().apply {
            if (pickedDeliveryMillis > 0L) timeInMillis = pickedDeliveryMillis
        }
        val dialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                pickedDeliveryMillis = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        dialog.datePicker.maxDate = System.currentTimeMillis()
        dialog.show()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        // Step Indicator & Progress Header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pregnancy_onboarding_progress_card"),
            shape = CardShape,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f).solidOverSurface()
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.38f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.lg, vertical = Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            isMale -> "ধাপ ১ / ১ • আপনার পরিচয়"
                            currentStep == 1 -> "ধাপ ১ / ৩ • আপনার পরিচয়"
                            currentStep == 2 -> "ধাপ ২ / ৩ • বর্তমান অবস্থা"
                            else -> "ধাপ ৩ / ৩ • তারিখ ও বিবরণ"
                        },
                        style = AppText.bodyMediumBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        shape = ControlShape
                    ) {
                        Text(
                            text = if (isMale) "১০০%" else "${(progress * 100).toInt()}% সম্পন্ন",
                            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                            style = AppText.labelSmallBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                    drawStopIndicator = {}
                )
            }
        }

        // Animated Step Content
        AnimatedContent(
            targetState = if (isMale) 1 else currentStep,
            transitionSpec = {
                if (targetState > initialState) {
                    (slideInHorizontally { width -> width / 2 } + fadeIn()).togetherWith(
                        slideOutHorizontally { width -> -width / 2 } + fadeOut()
                    )
                } else {
                    (slideInHorizontally { width -> -width / 2 } + fadeIn()).togetherWith(
                        slideOutHorizontally { width -> width / 2 } + fadeOut()
                    )
                }
            },
            label = "OnboardingStepContent"
        ) { step ->
            when (step) {
                1 -> {
                    // STEP 1: Gender Selection
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            Text(
                                text = "আপনার জেন্ডার নির্বাচন করুন",
                                style = AppText.titleMediumBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "আপনার পরিচয় অনুযায়ী সঠিক হেলথ গাইড ও টিপস সাজানো হবে।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                        ) {
                            OnboardingChoiceCard(
                                emoji = "👩",
                                titleBn = "নারী",
                                subtitleBn = "প্ল্যানিং, গর্ভাবস্থা ও নবজাতক",
                                isSelected = selectedGender == UserPreferencesManager.GENDER_FEMALE,
                                onClick = {
                                    selectedGender = UserPreferencesManager.GENDER_FEMALE
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("select_gender_female")
                            )

                            OnboardingChoiceCard(
                                emoji = "👨",
                                titleBn = "পুরুষ",
                                subtitleBn = "ফার্টিলিটি ট্রিকস ও বাবার দায়িত্ব",
                                isSelected = selectedGender == UserPreferencesManager.GENDER_MALE,
                                onClick = {
                                    selectedGender = UserPreferencesManager.GENDER_MALE
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("select_gender_male")
                            )
                        }

                        // Male Features Preview Card
                        AnimatedVisibility(
                            visible = selectedGender == UserPreferencesManager.GENDER_MALE,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = CardShape,
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f).solidOverSurface()
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(Spacing.lg),
                                    verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                                ) {
                                    Text(
                                        text = "👨 পুরুষদের ড্যাশবোর্ডে যা যা থাকছে:",
                                        style = AppText.bodyMediumBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "• টেস্টোস্টেরন ও ফার্টিলিটি বৃদ্ধির ৭টি কার্যকরী ট্রিকস\n• সুন্নাহ সুপারফুড তালিকা (কালোজিরা-মধু, ডুমুর ও জয়তুন)\n• প্রসব-পূর্ব ও প্রসব-পরবর্তী স্ত্রীর যত্ন ও বাবার দায়িত্ব\n• নেক সন্তান লাভের কুরআনি দোয়া ও সময়োপযোগী আমল",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // STEP 2: Female Stage Selection (3 Stages: Planning, Pregnant, Postpartum)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(Spacing.md)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            Text(
                                text = "আপনার বর্তমান অবস্থা কোনটি?",
                                style = AppText.titleMediumBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "আপনার মাতৃত্বের বর্তমান পর্যায় নির্বাচন করুন যাতে নির্দিষ্ট ট্র্যাকার ও গাইড সক্রিয় হয়।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(Spacing.md)
                        ) {
                            OnboardingStageOptionCard(
                                emoji = "🌱",
                                titleBn = "প্ল্যান করছি (Pre-conception)",
                                subtitleBn = "সন্তান নেওয়ার পূর্বপ্রস্তুতি, মাসিক ট্র্যাকিং ও ওভুলেশন উর্বর দিন",
                                isSelected = selectedStage == UserPreferencesManager.STAGE_PRE_CONCEPTION,
                                onClick = {
                                    selectedStage = UserPreferencesManager.STAGE_PRE_CONCEPTION
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("select_stage_planning")
                            )

                            OnboardingStageOptionCard(
                                emoji = "🤰",
                                titleBn = "গর্ভবতী (Pregnancy)",
                                subtitleBn = "মাসিক বন্ধ হয়েছে • সাপ্তাহিক বৃদ্ধি, ট্রাইমেস্টার ও সম্ভাব্য প্রসব তারিখ (EDD)",
                                isSelected = selectedStage == UserPreferencesManager.STAGE_POST_CONCEPTION,
                                onClick = {
                                    selectedStage = UserPreferencesManager.STAGE_POST_CONCEPTION
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("select_stage_pregnant")
                            )

                            OnboardingStageOptionCard(
                                emoji = "🤱",
                                titleBn = "মা ও নবজাতক (Postpartum & Baby Care)",
                                subtitleBn = "বাচ্চা ডেলিভারি হয়েছে • নবজাতকের বয়স, যত্ন ও মায়ের প্রসব-পরবর্তী সুস্থতা",
                                isSelected = selectedStage == UserPreferencesManager.STAGE_POSTPARTUM,
                                onClick = {
                                    selectedStage = UserPreferencesManager.STAGE_POSTPARTUM
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("select_stage_postpartum")
                            )
                        }
                    }
                }

                else -> {
                    // STEP 3: Dates, Menstrual Cycle & Symptoms
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            Text(
                                text = when (selectedStage) {
                                    UserPreferencesManager.STAGE_POSTPARTUM -> "সন্তান জন্মের তারিখ ও স্বাস্থ্য তথ্য"
                                    UserPreferencesManager.STAGE_POST_CONCEPTION -> "কবে মাসিক বন্ধ হয়েছে ও লক্ষণ রিপোর্ট"
                                    else -> "মাসিক শুরু-শেষের তারিখ ও লক্ষণ"
                                },
                                style = AppText.titleMediumBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "সঠিক দিন গণনা ও তাৎক্ষণিক ঘরোয়া পরামর্শ পেতে তথ্যগুলো দিন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        when (selectedStage) {
                            UserPreferencesManager.STAGE_POSTPARTUM -> {
                                // ── POSTPARTUM (মা ও নবজাতক) INPUTS ──
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = CardShape,
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f).solidOverSurface()
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                    border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.38f))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(Spacing.lg),
                                        verticalArrangement = Arrangement.spacedBy(Spacing.md)
                                    ) {
                                        // Delivery Date Picker
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "সন্তান জন্মের তারিখ (ডেলিভারি ডেট)",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Spacer(Modifier.height(2.dp))
                                                Text(
                                                    text = if (pickedDeliveryMillis > 0L) {
                                                        HabitDateAndReportEngine.formatFullDateBn(pickedDeliveryMillis)
                                                    } else {
                                                        "তারিখ বাছাই করুন"
                                                    },
                                                    style = if (pickedDeliveryMillis > 0L) AppText.bodyMediumBold else AppText.bodyMedium,
                                                    color = if (pickedDeliveryMillis > 0L) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            FilledTonalButton(
                                                onClick = ::openDeliveryDatePicker,
                                                shape = ControlShape,
                                                contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.xs)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CalendarMonth,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = if (pickedDeliveryMillis > 0L) "পরিবর্তন" else "তারিখ বাছাই করুন",
                                                    style = AppText.bodySmallBold
                                                )
                                            }
                                        }

                                        if (deliveryDateError != null) {
                                            Text(
                                                text = "⚠️ $deliveryDateError",
                                                style = AppText.labelSmall,
                                                color = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.testTag("onboarding_delivery_date_error")
                                            )
                                        }

                                        // Delivery Type Selection
                                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                            Text(
                                                text = "প্রসবের ধরন:",
                                                style = AppText.bodySmallSemi,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                            ) {
                                                FilterChip(
                                                    selected = selectedDeliveryType == UserPreferencesManager.DELIVERY_TYPE_NORMAL,
                                                    onClick = { selectedDeliveryType = UserPreferencesManager.DELIVERY_TYPE_NORMAL },
                                                    label = { Text("স্বাভাবিক প্রসব (Normal)", style = AppText.bodySmall) }
                                                )
                                                FilterChip(
                                                    selected = selectedDeliveryType == UserPreferencesManager.DELIVERY_TYPE_C_SECTION,
                                                    onClick = { selectedDeliveryType = UserPreferencesManager.DELIVERY_TYPE_C_SECTION },
                                                    label = { Text("সিজারিয়ান (C-Section)", style = AppText.bodySmall) }
                                                )
                                            }
                                        }

                                        // Baby Gender Selection
                                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                            Text(
                                                text = "সন্তানের পরিচয়:",
                                                style = AppText.bodySmallSemi,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                            ) {
                                                FilterChip(
                                                    selected = selectedBabyGender == UserPreferencesManager.BABY_GENDER_BOY,
                                                    onClick = { selectedBabyGender = UserPreferencesManager.BABY_GENDER_BOY },
                                                    label = { Text("ছেলে 👦", style = AppText.bodySmall) }
                                                )
                                                FilterChip(
                                                    selected = selectedBabyGender == UserPreferencesManager.BABY_GENDER_GIRL,
                                                    onClick = { selectedBabyGender = UserPreferencesManager.BABY_GENDER_GIRL },
                                                    label = { Text("মেয়ে 👧", style = AppText.bodySmall) }
                                                )
                                                FilterChip(
                                                    selected = selectedBabyGender == UserPreferencesManager.BABY_GENDER_UNSPECIFIED,
                                                    onClick = { selectedBabyGender = UserPreferencesManager.BABY_GENDER_UNSPECIFIED },
                                                    label = { Text("নির্দিষ্ট নয়", style = AppText.bodySmall) }
                                                )
                                            }
                                        }

                                        // Live Baby Age Preview (only after a real date is picked)
                                        Surface(
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                            shape = ButtonShape,
                                            border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            if (deliveryPickedForPreview) {
                                                Column(
                                                    modifier = Modifier.padding(Spacing.md),
                                                    verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                                                ) {
                                                    Text(
                                                        text = "👶 বাবুর বয়স: ${liveBabyAge.ageDisplayBn}",
                                                        style = AppText.bodyMediumBold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    Text(
                                                        text = "🌟 ${liveBabyAge.milestoneTitleBn}",
                                                        style = AppText.bodySmallSemi,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = liveBabyAge.milestoneDetailBn,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                }
                                            } else {
                                                Text(
                                                    text = "তারিখ বাছাই করলে হিসাব দেখাবে",
                                                    style = AppText.bodySmallSemi,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(Spacing.md)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            UserPreferencesManager.STAGE_POST_CONCEPTION -> {
                                // ── PREGNANT INPUTS (মাসিক বন্ধ) ──
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = CardShape,
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f).solidOverSurface()
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                    border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.38f))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(Spacing.lg),
                                        verticalArrangement = Arrangement.spacedBy(Spacing.md)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "শেষ মাসিকের প্রথম দিন (মাসিক বন্ধ / LMP)",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Spacer(Modifier.height(2.dp))
                                                Text(
                                                    text = if (pickedStartMillis > 0L) {
                                                        HabitDateAndReportEngine.formatFullDateBn(pickedStartMillis)
                                                    } else {
                                                        "তারিখ বাছাই করুন"
                                                    },
                                                    style = if (pickedStartMillis > 0L) AppText.bodyMediumBold else AppText.bodyMedium,
                                                    color = if (pickedStartMillis > 0L) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            FilledTonalButton(
                                                onClick = ::openStartDatePicker,
                                                shape = ControlShape,
                                                contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.xs)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CalendarMonth,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = if (pickedStartMillis > 0L) "পরিবর্তন" else "তারিখ বাছাই করুন",
                                                    style = AppText.bodySmallBold
                                                )
                                            }
                                        }

                                        if (startDateError != null) {
                                            Text(
                                                text = "⚠️ $startDateError",
                                                style = AppText.labelSmall,
                                                color = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.testTag("onboarding_start_date_error")
                                            )
                                        }

                                        // Instant Live Calculation Preview (only after a real date is picked)
                                        Surface(
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                            shape = ButtonShape,
                                            border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            if (startPickedForPreview) {
                                                Column(
                                                    modifier = Modifier.padding(Spacing.md),
                                                    verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                                                ) {
                                                    Text(
                                                        text = "✨ আজ ${HabitScheduleCalculator.toBengaliDigits(liveTimeline.elapsedDays.toString())} দিন হলো (${HabitScheduleCalculator.toBengaliDigits(liveTimeline.currentWeek.toString())} সপ্তাহ • ${liveTimeline.trimesterLabelBn})",
                                                        style = AppText.bodyMediumBold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    Text(
                                                        text = "🎯 সম্ভাব্য ডেলিভারি (EDD): ${liveTimeline.eddDateFormattedBn}",
                                                        style = AppText.bodySmallSemi,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            } else {
                                                Text(
                                                    text = "তারিখ বাছাই করলে হিসাব দেখাবে",
                                                    style = AppText.bodySmallSemi,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(Spacing.md)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            else -> {
                                // ── PRE-CONCEPTION INPUTS (প্ল্যানিং ও মাসিক ট্র্যাকিং) ──
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = CardShape,
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f).solidOverSurface()
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                    border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.38f))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(Spacing.lg),
                                        verticalArrangement = Arrangement.spacedBy(Spacing.md)
                                    ) {
                                        // Start Date
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "মাসিক শুরুর তারিখ (Start Date)",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Spacer(Modifier.height(2.dp))
                                                Text(
                                                    text = if (pickedStartMillis > 0L) {
                                                        HabitDateAndReportEngine.formatFullDateBn(pickedStartMillis)
                                                    } else {
                                                        "তারিখ বাছাই করুন"
                                                    },
                                                    style = if (pickedStartMillis > 0L) AppText.bodyMediumBold else AppText.bodyMedium,
                                                    color = if (pickedStartMillis > 0L) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            FilledTonalButton(
                                                onClick = ::openStartDatePicker,
                                                shape = ControlShape,
                                                contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.xs)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CalendarMonth,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = if (pickedStartMillis > 0L) "পরিবর্তন" else "তারিখ বাছাই করুন",
                                                    style = AppText.bodySmallBold
                                                )
                                            }
                                        }

                                        if (startDateError != null) {
                                            Text(
                                                text = "⚠️ $startDateError",
                                                style = AppText.labelSmall,
                                                color = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.testTag("onboarding_start_date_error")
                                            )
                                        }

                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                        // End Date
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "মাসিক শেষ হওয়ার তারিখ (End Date - ঐচ্ছিক)",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Spacer(Modifier.height(2.dp))
                                                Text(
                                                    text = if (pickedEndMillis > 0L) {
                                                        HabitDateAndReportEngine.formatFullDateBn(pickedEndMillis)
                                                    } else {
                                                        "তারিখ বাছাই করুন (ঐচ্ছিক)"
                                                    },
                                                    style = if (pickedEndMillis > 0L) AppText.bodyMediumBold else AppText.bodyMedium,
                                                    color = if (pickedEndMillis > 0L) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            FilledTonalButton(
                                                onClick = ::openEndDatePicker,
                                                shape = ControlShape,
                                                contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.xs)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CalendarMonth,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    style = AppText.bodySmallBold,
                                                    text = if (pickedEndMillis > 0L) "পরিবর্তন" else "তারিখ বাছাই করুন"
                                                )
                                            }
                                        }

                                        if (endDateError != null) {
                                            Text(
                                                text = "⚠️ $endDateError",
                                                style = AppText.labelSmall,
                                                color = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.testTag("onboarding_end_date_error")
                                            )
                                        }

                                        // Period Duration and Flow Notice
                                        if (startPickedForPreview && endDateError == null && liveFertile.periodDurationDays > 0) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                                                shape = ControlShape,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = Spacing.md, vertical = Spacing.xs),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "🩸 মাসিকের স্থায়িত্বকাল:",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "${HabitScheduleCalculator.toBengaliDigits(liveFertile.periodDurationDays.toString())} দিন",
                                                        style = AppText.bodyMediumBold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                        }

                                        if (startPickedForPreview && endDateError == null && !liveFertile.periodDurationNoticeBn.isNullOrEmpty()) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f),
                                                shape = ControlShape,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = liveFertile.periodDurationNoticeBn ?: "",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                    modifier = Modifier.padding(Spacing.md),
                                                )
                                            }
                                        }

                                        // Instant Live Calculation Preview (only after a real date is picked)
                                        Surface(
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                            shape = ButtonShape,
                                            border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            if (startPickedForPreview && endDateError == null) {
                                                Column(
                                                    modifier = Modifier.padding(Spacing.md),
                                                    verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                                                ) {
                                                    Text(
                                                        text = "🌸 সম্ভাব্য উর্বর সময়: ${liveFertile.fertileStartFormattedBn} – ${liveFertile.fertileEndFormattedBn}",
                                                        style = AppText.bodyMediumBold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    Text(
                                                        text = "সম্ভাব্য ওভুলেশন দিন: ${liveFertile.ovulationDateFormattedBn}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "পরবর্তী মাসিকের সম্ভাব্য তারিখ: ${liveFertile.nextPeriodFormattedBn}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            } else {
                                                Text(
                                                    text = "তারিখ বাছাই করলে হিসাব দেখাবে",
                                                    style = AppText.bodySmallSemi,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(Spacing.md)
                                                )
                                            }
                                        }
                                    }
                                }

                                // Cycle Days Selector
                                CycleDaysSelector(
                                    selectedCycleDays = selectedCycleDays,
                                    onCycleDaysChanged = { selectedCycleDays = it }
                                )
                            }
                        }

                        // Symptom Selector Chips (Exclusive 'normal' vs other symptoms)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = CompactCardShape,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f).solidOverSurface()
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            border = appBorder(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(Spacing.md),
                                verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                            ) {
                                Text(
                                    text = "বর্তমান শারীরিক লক্ষণ (প্রযোজ্যগুলো নির্বাচন করুন):",
                                    style = AppText.bodySmallSemi,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                                    verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                                ) {
                                    PregnancyPlannerEngine.symptomOptions.forEach { sym ->
                                        val selected = sym.id in selectedSymptoms
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                val next = selectedSymptoms.toMutableSet()
                                                if (sym.id == "normal") {
                                                    next.clear()
                                                    next.add("normal")
                                                } else {
                                                    next.remove("normal")
                                                    if (sym.id in next) next.remove(sym.id) else next.add(sym.id)
                                                    if (next.isEmpty()) next.add("normal")
                                                }
                                                selectedSymptoms = next
                                            },
                                            label = {
                                                Text(
                                                    style = if (selected) AppText.bodySmallBold else AppText.labelMedium,
                                                    text = "${sym.emoji} ${sym.labelBn}"
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Medical Compliance Disclaimer Footer
        PregnancyMedicalDisclaimerFooter()

        // Short hint explaining why the Next/Save button is disabled
        if (!isMale && currentStep == 3 && !canSaveProfile) {
            Text(
                text = dateValidationError ?: "সংরক্ষণ করতে আগে প্রয়োজনীয় তারিখ বাছাই করুন।",
                style = AppText.bodySmallSemi,
                color = if (dateValidationError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("onboarding_date_hint")
            )
        }

        // Navigation Buttons Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isMale && currentStep > 1) {
                OutlinedButton(
                    onClick = { onStepChange(currentStep - 1) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("onboarding_prev_button"),
                    shape = CompactCardShape
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "পূর্ববর্তী",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        style = AppText.bodyMediumBold,
                        text = "পূর্ববর্তী"
                    )
                }
            }

            Button(
                onClick = {
                    if (isMale) {
                        onCompleteSetup(
                            selectedGender,
                            selectedStage,
                            pickedStartMillis,
                            selectedCycleDays,
                            selectedSymptoms,
                            pickedEndMillis,
                            pickedDeliveryMillis,
                            selectedDeliveryType,
                            selectedBabyGender
                        )
                    } else {
                        if (currentStep < 3) {
                            onStepChange(currentStep + 1)
                        } else if (canSaveProfile) {
                            onCompleteSetup(
                                selectedGender,
                                selectedStage,
                                pickedStartMillis,
                                selectedCycleDays,
                                selectedSymptoms,
                                pickedEndMillis,
                                pickedDeliveryMillis,
                                selectedDeliveryType,
                                selectedBabyGender
                            )
                        }
                    }
                },
                enabled = if (!isMale && currentStep == 3) canSaveProfile else true,
                modifier = Modifier
                    .weight(if (!isMale && currentStep > 1) 1.5f else 1f)
                    .height(50.dp)
                    .testTag(
                        if (isMale) "onboarding_start_male_button"
                        else if (currentStep < 3) "onboarding_next_step_button"
                        else "complete_pregnancy_onboarding_button"
                    ),
                shape = CompactCardShape
            ) {
                val buttonText = when {
                    isMale -> "শুরু করুন 🚀"
                    currentStep < 3 -> "পরবর্তী ধাপ ➔"
                    else -> "প্রোফাইল সম্পন্ন করুন ✨"
                }
                Text(
                    style = AppText.bodyMediumBold,
                    text = buttonText
                )
            }
        }
    }
}

@Composable
private fun OnboardingStageOptionCard(
    emoji: String,
    titleBn: String,
    subtitleBn: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isSelected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.16f).solidOverSurface()
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.24f).solidOverSurface()
    }
    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    }

    Card(
        modifier = modifier.clickable { onClick() },
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = appBorder(borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Surface(
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                shape = CircleShape,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(emoji, style = AppText.headlineLarge)
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                Text(
                    text = titleBn,
                    style = AppText.titleMediumBold,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitleBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            RadioButton(
                selected = isSelected,
                onClick = null
            )
        }
    }
}

@Composable
private fun OnboardingChoiceCard(
    emoji: String,
    titleBn: String,
    subtitleBn: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isSelected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.16f).solidOverSurface()
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.24f).solidOverSurface()
    }
    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    }

    Card(
        modifier = modifier.clickable { onClick() },
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = appBorder(borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            Surface(
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                shape = CircleShape,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(emoji, style = AppText.headlineLarge)
                }
            }
            Text(
                text = titleBn,
                style = AppText.titleMediumBold,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitleBn,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * ── DEDICATED MALE HEALTH & FATHERHOOD COMPANION DASHBOARD ──
 * Shown when the user selects Gender = "MALE" (👨 পুরুষ).
 */
@Composable
fun MaleHealthAndFatherhoodDashboard(
    quote: PregnancyQuote,
    completedChecks: Set<String>,
    activeHabitIds: Set<String>,
    allHabits: List<com.health.knowledge.data.local.entity.HabitEntity> = emptyList(),
    pregnancyPosts: List<Article> = emptyList(),
    isAdminMode: Boolean = false,
    selectedMaleTab: Int = 0,
    onSelectMaleTab: (Int) -> Unit = {},
    onNextQuote: () -> Unit,
    isSpeaking: Boolean = false,
    onSpeakText: (String) -> Unit,
    onToggleCheck: (String) -> Unit,
    onToggleReminderPreset: (PregnancyReminderPreset) -> Unit,
    onEditReminderTime: ((PregnancyReminderPreset, String) -> Unit)? = null,
    onEditProfile: () -> Unit,
    onArticleClick: (Int) -> Unit = {},
    onBookmarkToggle: (Int, Boolean) -> Unit = { _, _ -> },
    onReactionClick: (Article) -> Unit = {},
    onVerifyClick: (Article) -> Unit = {},
    onPinToggle: (Article) -> Unit = {},
    onDeleteClick: (Article) -> Unit = {},
    onOpenAdminPostDialog: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // selectedMaleTab is hoisted to the parent; onSelectMaleTab handles changes

    val fatherDuties = PregnancyPlannerEngine.fatherhoodChecklist
    val doneDutyCount = fatherDuties.count { it.id in completedChecks }

    val tricksList = remember {
        PregnancyPlannerEngine.maleHealthTipsCatalog.filter { it.category == "TRICKS" }
    }
    val sunnahFoodsList = remember {
        PregnancyPlannerEngine.maleHealthTipsCatalog.filter { it.category == "SUNNAH_FOOD" }
    }
    val fatherGuideList = remember {
        PregnancyPlannerEngine.maleHealthTipsCatalog.filter { it.category == "FATHER_GUIDE" }
    }
    val fatherDuas = remember {
        PregnancyPlannerEngine.islamicAmalsAndDuas.filter {
            it.stageTag == "PRE" || it.stageTag == "TRIMESTER_2"
        }
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = Spacing.huge, top = Spacing.lg, start = Spacing.lg, end = Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        // 1. Male Hero Banner Card
        item(key = "male_hero_banner") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("male_health_hero_card"),
                shape = CardShape,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.36f).solidOverSurface()
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.42f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                shape = CompactCardShape,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("👨", style = AppText.displaySmall)
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "পুরুষ স্বাস্থ্য ও পিতৃত্ব গাইড",
                                    style = AppText.bodyMediumBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "ফার্টিলিটি ট্রিকস, সুন্নাহ খাবার ও হবু বাবার করণীয়",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            shape = PillShape,
                            modifier = Modifier.clickable { onEditProfile() }
                        ) {
                            Text(
                                style = AppText.labelSmallBold,
                                text = "প্রোফাইল",
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs)
                            )
                        }
                    }

                    // Fatherhood Checklist Progress Strip
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = ButtonShape,
                        border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🌟 আজকের পিতৃত্ব প্রস্তুতি ও অভ্যাস",
                                style = AppText.bodySmallSemi,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${HabitScheduleCalculator.toBengaliDigits(doneDutyCount.toString())}/${HabitScheduleCalculator.toBengaliDigits(fatherDuties.size.toString())} সম্পন্ন",
                                style = AppText.bodySmallBold,
                                color = MaterialTheme.appColors.success
                            )
                        }
                    }
                }
            }
        }

        // 2. Quote Card
        item(key = "male_quote_card") {
            PregnancyQuoteCard(
                quote = quote,
                isSpeaking = isSpeaking,
                onNextQuote = onNextQuote,
                onSpeakQuote = { onSpeakText(quote.quoteBn) }
            )
        }

        // 3. 5 Sub-Tabs: ⚡ ট্রিকস | 🍯 পুষ্টি | 🤝 দায়িত্ব | 🤲 দোয়া | 📝 পোস্ট
        item(key = "male_sub_tabs") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                listOf(
                    0 to "⚡ ট্রিকস",
                    1 to "🍯 পুষ্টি",
                    2 to "🤝 দায়িত্ব",
                    3 to "🤲 দোয়া",
                    4 to "📝 পোস্ট (${HabitScheduleCalculator.toBengaliDigits(pregnancyPosts.size.toString())})"
                ).forEach { (idx, label) ->
                    FilterChip(
                        selected = selectedMaleTab == idx,
                        onClick = { onSelectMaleTab(idx) },
                        label = {
                            Text(
                                style = if (selectedMaleTab == idx) AppText.bodySmallBold else AppText.labelMedium,
                                text = label
                            )
                        },
                        modifier = Modifier.testTag("male_subtab_$idx")
                    )
                }
            }
        }

        when (selectedMaleTab) {
            0 -> {
                items(tricksList, key = { it.id }) { tip ->
                    MaleHealthTipCard(
                        tip = tip,
                        onSpeakClick = { onSpeakText("${tip.titleBn}। ${tip.detailBn} ${tip.tipHighlightBn}") }
                    )
                }
            }

            1 -> {
                items(sunnahFoodsList, key = { it.id }) { tip ->
                    MaleHealthTipCard(
                        tip = tip,
                        onSpeakClick = { onSpeakText("${tip.titleBn}। ${tip.detailBn} ${tip.tipHighlightBn}") }
                    )
                }
            }

            2 -> {
                item(key = "father_checklist_title") {
                    Text(
                        text = "✅ হবু বাবার দৈনিক করণীয় চেকলিস্ট",
                        style = AppText.bodyMediumBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                items(fatherDuties, key = { it.id }) { item ->
                    PregnancyChecklistRowCard(
                        item = item,
                        isChecked = item.id in completedChecks,
                        isDontItem = false,
                        onToggle = { onToggleCheck(item.id) }
                    )
                }

                item(key = "father_guide_title") {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "🤝 স্ত্রীর যত্নে স্বামীর বিশেষ গাইড",
                        style = AppText.bodyMediumBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                items(fatherGuideList, key = { it.id }) { tip ->
                    MaleHealthTipCard(
                        tip = tip,
                        onSpeakClick = { onSpeakText("${tip.titleBn}। ${tip.detailBn}") }
                    )
                }
            }

            3 -> {
                items(fatherDuas, key = { it.id }) { amal ->
                    IslamicPregnancyAmalCard(
                        amal = amal,
                        onSpeakClick = {
                            onSpeakText("${amal.titleBn}। উচ্চারণ: ${amal.pronunciationBn}। অর্থ: ${amal.meaningBn}")
                        }
                    )
                }

                item(key = "male_reminders_header") {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "🔔 দোয়া ও পুষ্টি রিমাইন্ডার",
                        style = AppText.bodyMediumBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                val maleReminders = PregnancyPlannerEngine.reminderPresets.filter {
                    it.id == "preg_milk_dates" || it.id == "preg_dua_tilawat"
                }
                items(maleReminders, key = { "male_rem_${it.id}" }) { preset ->
                    val habit = allHabits.firstOrNull { it.id == preset.id }
                    val currentTime = habit?.anchorTime ?: preset.anchorTime
                    PregnancyReminderPresetCard(
                        preset = preset,
                        isActive = preset.id in activeHabitIds,
                        currentTime = currentTime,
                        onToggle = { onToggleReminderPreset(preset) },
                        onEditTime = { onEditReminderTime?.invoke(preset, currentTime) }
                    )
                }
            }

            4 -> {
                item(key = "male_posts_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "📝 প্রেগন্যান্সি ও পিতৃত্ব পোস্ট (Firestore)",
                                style = AppText.bodyMediumBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "অ্যাডমিন কর্তৃক প্রকাশিত যাচাইকৃত স্বাস্থ্যতথ্য ও পরামর্শ",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isAdminMode) {
                            FilledTonalButton(
                                onClick = onOpenAdminPostDialog,
                                shape = ControlShape,
                                contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.xs)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("পোস্ট করুন", style = AppText.bodySmallBold)
                            }
                        }
                    }
                }

                if (pregnancyPosts.isEmpty()) {
                    item(key = "male_posts_empty") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = CompactCardShape,
                            border = appBorder(MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Text(
                                text = "এখনো কোনো প্রেগন্যান্সি পোস্ট যুক্ত করা হয়নি।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(Spacing.xl)
                            )
                        }
                    }
                } else {
                    items(pregnancyPosts, key = { "male_preg_post_${it.id}" }) { article ->
                        Box(modifier = Modifier.offset(x = 0.dp)) {
                            ArticleCard(
                                article = article,
                                isAdminMode = isAdminMode,
                                onClick = { onArticleClick(article.id) },
                                onBookmarkToggle = { onBookmarkToggle(article.id, article.isBookmarked) },
                                onReactionClick = { onReactionClick(article) },
                                onVerifyClick = { onVerifyClick(article) },
                                onPinToggle = { onPinToggle(article) },
                                onDeleteClick = { onDeleteClick(article) }
                            )
                        }
                    }
                }
            }
        }

        item(key = "male_medical_disclaimer") {
            PregnancyMedicalDisclaimerFooter()
        }
    }
}

@Composable
fun MaleHealthTipCard(
    tip: MaleHealthTip,
    onSpeakClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.26f).solidOverSurface()
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.38f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        shape = ButtonShape,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(tip.emoji, style = AppText.headlineMedium)
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            shape = PillShape
                        ) {
                            Text(
                                style = AppText.labelSmallBold,
                                text = tip.badgeBn,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = tip.titleBn,
                            style = AppText.bodyMediumBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Pure Icon Button for Voice
                FilledTonalIconButton(
                    onClick = onSpeakClick,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Default.VolumeUp,
                        contentDescription = "শুনুন",
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            Text(
                text = tip.detailBn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                shape = ControlShape,
                border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "💡 ${tip.tipHighlightBn}",
                    style = AppText.labelSmallSemi,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(Spacing.md)
                )
            }
        }
    }
}
