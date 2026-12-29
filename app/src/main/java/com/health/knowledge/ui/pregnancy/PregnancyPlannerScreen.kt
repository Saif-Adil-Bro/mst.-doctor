package com.health.knowledge.ui.pregnancy

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import com.health.knowledge.data.local.entity.HabitEntity
import com.health.knowledge.domain.model.Article
import com.health.knowledge.habit.HabitDateAndReportEngine
import com.health.knowledge.habit.HabitScheduleCalculator
import com.health.knowledge.pregnancy.*
import com.health.knowledge.ui.detail.VerificationConsentDialog
import com.health.knowledge.ui.home.AdminPasswordDialog
import com.health.knowledge.ui.home.ArticleCard
import com.health.knowledge.ui.theme.appBorder
import com.health.knowledge.ui.theme.solidOverSurface
import com.health.knowledge.util.ArabicStandaloneBlock
import com.health.knowledge.util.UserPreferencesManager
import java.util.Calendar
import com.health.knowledge.ui.theme.AppText
import com.health.knowledge.ui.theme.Spacing
import com.health.knowledge.ui.theme.BadgeShape
import com.health.knowledge.ui.theme.ButtonShape
import com.health.knowledge.ui.theme.CardShape
import com.health.knowledge.ui.theme.CompactCardShape
import com.health.knowledge.ui.theme.ControlShape
import com.health.knowledge.ui.theme.PillShape
import com.health.knowledge.ui.theme.appColors
import androidx.compose.foundation.ExperimentalFoundationApi
import com.health.knowledge.ui.components.AppDialog
import com.health.knowledge.ui.components.ArticleCardSkeleton
import com.health.knowledge.ui.components.EmptyState
import com.health.knowledge.ui.components.PrimaryButton
import com.health.knowledge.ui.components.SecondaryButton
import com.health.knowledge.ui.components.DestructiveButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PregnancyPlannerScreen(
    onBack: () -> Unit,
    onOpenHabitPlanner: () -> Unit = {},
    onArticleClick: (Int) -> Unit = {},
    onAdminClick: () -> Unit = {},
    initialSmoronikaItemId: String? = null,
    onInitialSmoronikaConsumed: () -> Unit = {},
    viewModel: PregnancyPlannerViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val isOnboarded by viewModel.isOnboarded.collectAsState()
    val userGender by viewModel.userGender.collectAsState()
    val stageMode by viewModel.stageMode.collectAsState()
    val startMillis by viewModel.pregnancyStartMillis.collectAsState()
    val periodEndMillis by viewModel.periodEndMillis.collectAsState()
    val periodCycleHistory by viewModel.periodCycleHistory.collectAsState()
    val selectedHaizYear by viewModel.selectedHaizYear.collectAsState()
    val selectedHaizMonth by viewModel.selectedHaizMonth.collectAsState()
    val cycleDays by viewModel.cycleDays.collectAsState()
    val selectedSymptoms by viewModel.selectedSymptoms.collectAsState()
    val deliveryMillis by viewModel.deliveryMillis.collectAsState()
    val deliveryType by viewModel.deliveryType.collectAsState()
    val babyGender by viewModel.babyGender.collectAsState()
    val deliverySnoozeUntil by viewModel.deliverySnoozeUntil.collectAsState()
    val missedPeriodSnoozeUntil by viewModel.missedPeriodSnoozeUntil.collectAsState()
    val completedChecks by viewModel.completedChecks.collectAsState()
    val kickSessions by viewModel.pregnancyKickSessions.collectAsState()
    val hospitalBagChecked by viewModel.pregnancyHospitalBagChecked.collectAsState()
    val favoriteNameIds by viewModel.pregnancyFavoriteNames.collectAsState()
    val pregnancyNotes by viewModel.pregnancyNotes.collectAsState()
    val weightEntries by viewModel.pregnancyWeights.collectAsState()
    val allHabits by viewModel.allHabits.collectAsState()
    val quoteIndex by viewModel.quoteIndex.collectAsState()
    val isAdminMode by viewModel.isAdminMode.collectAsState()
    val pregnancyArticles by viewModel.pregnancyArticles.collectAsState()
    val isRefreshingPosts by viewModel.isRefreshingPosts.collectAsState()
    val isSpeaking by viewModel.isSpeaking.collectAsState()
    val speakingText by viewModel.speakingText.collectAsState()
    val isEditingSettings by viewModel.isEditingSettings.collectAsState()
    val dailyTipEnabled by viewModel.pregnancyDailyTipEnabled.collectAsState()
    val dailyTipTtsEnabled by viewModel.pregnancyDailyTipTtsEnabled.collectAsState()
    val dailyTipHour by viewModel.pregnancyDailyTipHour.collectAsState()
    val dailyTipMinute by viewModel.pregnancyDailyTipMinute.collectAsState()
    val weekNotificationEnabled by viewModel.pregnancyWeekNotificationEnabled.collectAsState()
    val weekNotificationHour by viewModel.pregnancyWeekNotificationHour.collectAsState()
    val weekNotificationMinute by viewModel.pregnancyWeekNotificationMinute.collectAsState()
    val medicineEmotionalEnabled by viewModel.pregnancyMedicineEmotionalEnabled.collectAsState()

    var onboardingStep by remember { mutableIntStateOf(1) }
    var showCreateProfileForm by remember { mutableStateOf(false) }
    var postSubTab by remember { mutableIntStateOf(0) } // 0=বৃদ্ধি, 1=করণীয়, 2=দোয়া, 3=অ্যালার্ম, 4=পোস্ট
    var postpartumTab by remember { mutableIntStateOf(0) }
    var maleTab by remember { mutableIntStateOf(0) }
    var activePregnancyTool by remember { mutableStateOf<String?>(null) }
    var expandedSmoronikaId by remember { mutableStateOf<String?>(null) }

    val postBackStack = remember { mutableStateListOf<Int>() }
    val postpartumBackStack = remember { mutableStateListOf<Int>() }
    val maleBackStack = remember { mutableStateListOf<Int>() }

    // Notification tap opens the স্মরণিকা page at the chosen item when the profile is ready.
    LaunchedEffect(initialSmoronikaItemId, isOnboarded, stageMode, userGender) {
        val targetId = initialSmoronikaItemId
        if (!targetId.isNullOrBlank()) {
            if (isOnboarded &&
                stageMode == UserPreferencesManager.STAGE_POST_CONCEPTION &&
                userGender == UserPreferencesManager.GENDER_FEMALE
            ) {
                postSubTab = 0
                activePregnancyTool = PregnancyToolKeys.SMORONIKA
                expandedSmoronikaId = targetId
            }
            onInitialSmoronikaConsumed()
        }
    }

    fun navigatePostSubTab(new: Int) {
        if (new == postSubTab) return
        postBackStack.clear()
        postSubTab = new
    }
    fun navigatePostpartumTab(new: Int) {
        if (new == postpartumTab) return
        if (postpartumBackStack.isEmpty() || postpartumBackStack.last() != postpartumTab) {
            if (postpartumBackStack.size < 50) postpartumBackStack.add(postpartumTab)
        }
        postpartumTab = new
    }
    fun navigateMaleTab(new: Int) {
        if (new == maleTab) return
        if (maleBackStack.isEmpty() || maleBackStack.last() != maleTab) {
            if (maleBackStack.size < 50) maleBackStack.add(maleTab)
        }
        maleTab = new
    }
    var showActivityReportDialog by remember { mutableStateOf(false) }
    var showHaizReportDialog by remember { mutableStateOf(false) }


    fun openPregnancyNotificationTimePicker(currentHour: Int, currentMinute: Int, onPicked: (Int, Int) -> Unit) {
        android.app.TimePickerDialog(
            context,
            { _, selH, selM -> onPicked(selH, selM) },
            currentHour,
            currentMinute,
            false
        ).show()
    }

    fun openReminderTimePicker(preset: PregnancyReminderPreset, currentAnchorTime: String) {
        val (curH, curM) = HabitScheduleCalculator.parseAnchorTime(currentAnchorTime)
        android.app.TimePickerDialog(
            context,
            { _, selH, selM ->
                val formatted = String.format(java.util.Locale.US, "%02d:%02d", selH, selM)
                viewModel.updateReminderCustomTime(preset, formatted) {
                    val formattedBn = HabitScheduleCalculator.formatHourMinuteBengali(selH, selM)
                    Toast.makeText(context, "✅ সময় নির্ধারিত হয়েছে: $formattedBn", Toast.LENGTH_SHORT).show()
                }
            },
            curH,
            curM,
            false
        ).show()
    }

    // 5-click detector on Header Title for Hidden Admin Unlock (same as Mother Component)
    var tapCount by remember { mutableIntStateOf(0) }
    var lastTapTime by remember { mutableLongStateOf(0L) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showAdminAddPostDialog by remember { mutableStateOf(false) }
    var showPeriodUpdateDialog by remember { mutableStateOf(false) }
    var showDeliveryDialog by remember { mutableStateOf(false) }
    var showMissedPeriodDialog by remember { mutableStateOf(false) }
    var articleToVerify by remember { mutableStateOf<Article?>(null) }
    var articleToDelete by remember { mutableStateOf<Article?>(null) }
    var showSideMenu by remember { mutableStateOf(false) }

    val handlePregnancyBack: () -> Unit = {
        if (isSpeaking) viewModel.stopSpeaking()
        when {
            // 0. Side menu drawer closes first
            showSideMenu -> showSideMenu = false
            // 1. Dialogs: close topmost open dialog first
            showHaizReportDialog -> showHaizReportDialog = false
            showActivityReportDialog -> showActivityReportDialog = false
            showPeriodUpdateDialog -> showPeriodUpdateDialog = false
            showDeliveryDialog -> showDeliveryDialog = false
            showMissedPeriodDialog -> {
                viewModel.snoozeMissedPeriodPrompt(days = 2)
                showMissedPeriodDialog = false
            }
            showPasswordDialog -> showPasswordDialog = false
            showAdminAddPostDialog -> showAdminAddPostDialog = false
            articleToVerify != null -> articleToVerify = null
            articleToDelete != null -> articleToDelete = null
            // 2. Settings editing
            isEditingSettings -> viewModel.cancelEditingSettings()
            // 3. Onboarding
            !isOnboarded && showCreateProfileForm && userGender != UserPreferencesManager.GENDER_MALE && onboardingStep > 1 -> onboardingStep -= 1
            !isOnboarded && showCreateProfileForm -> showCreateProfileForm = false
            // 4. Dashboard tool inner page closes before sub-tab stack pops.
            // For স্মরণিকা, an open item collapses first, then the list closes.
            stageMode == UserPreferencesManager.STAGE_POST_CONCEPTION && postSubTab == 0 &&
                activePregnancyTool == PregnancyToolKeys.SMORONIKA && expandedSmoronikaId != null -> expandedSmoronikaId = null
            stageMode == UserPreferencesManager.STAGE_POST_CONCEPTION && postSubTab == 0 && activePregnancyTool != null -> {
                activePregnancyTool = null
                expandedSmoronikaId = null
            }
            // 5. Inner back stacks by current context
            userGender == UserPreferencesManager.GENDER_MALE -> {
                if (maleBackStack.isNotEmpty()) {
                    maleTab = maleBackStack.removeAt(maleBackStack.lastIndex)
                } else if (maleTab != 0) {
                    maleTab = 0
                } else {
                    onBack()
                }
            }
            stageMode == UserPreferencesManager.STAGE_POSTPARTUM -> {
                if (postpartumBackStack.isNotEmpty()) {
                    postpartumTab = postpartumBackStack.removeAt(postpartumBackStack.lastIndex)
                } else if (postpartumTab != 0) {
                    postpartumTab = 0
                } else {
                    onBack()
                }
            }
            stageMode == UserPreferencesManager.STAGE_POST_CONCEPTION -> {
                if (postSubTab != 0) {
                    postBackStack.clear()
                    postSubTab = 0
                } else {
                    onBack()
                }
            }
            else -> onBack()
        }
    }
    BackHandler {
        handlePregnancyBack()
    }


    val timelineStatus = remember(startMillis, cycleDays) {
        PregnancyPlannerEngine.calculateTimelineStatus(
            startMillis = startMillis,
            cycleDays = cycleDays
        )
    }

    val fertileStatus = remember(startMillis, periodEndMillis, cycleDays) {
        PregnancyPlannerEngine.calculateFertileWindow(
            lastPeriodStartMillis = startMillis,
            lastPeriodEndMillis = periodEndMillis,
            cycleDays = cycleDays
        )
    }

    val babyAgeStatus = remember(deliveryMillis, deliveryType, babyGender) {
        PregnancyPlannerEngine.calculateBabyAge(
            deliveryMillis = deliveryMillis,
            deliveryType = deliveryType,
            babyGender = babyGender
        )
    }

    LaunchedEffect(fertileStatus.isNextPeriodDueOrMissed, missedPeriodSnoozeUntil, isOnboarded, stageMode) {
        if (isOnboarded && stageMode == UserPreferencesManager.STAGE_PRE_CONCEPTION &&
            fertileStatus.isNextPeriodDueOrMissed && System.currentTimeMillis() >= missedPeriodSnoozeUntil
        ) {
            showMissedPeriodDialog = true
        }
    }

    LaunchedEffect(timelineStatus.isFullTerm, deliverySnoozeUntil, isOnboarded, stageMode) {
        if (isOnboarded && stageMode == UserPreferencesManager.STAGE_POST_CONCEPTION &&
            timelineStatus.isFullTerm && System.currentTimeMillis() >= deliverySnoozeUntil
        ) {
            showDeliveryDialog = true
        }
    }

    var selectedWeekForGrowth by remember(timelineStatus.currentWeek) {
        mutableIntStateOf(timelineStatus.currentWeek)
    }

    val quotes = PregnancyPlannerEngine.emotionalAndMotivationalQuotes
    val currentQuote = quotes.getOrElse(quoteIndex % quotes.size.coerceAtLeast(1)) {
        quotes.first()
    }

    val activeHabitIds: Set<String> = remember(allHabits) {
        allHabits.filter { it.isActive == 1 }.map { it.id }.toSet()
    }

    if (showPasswordDialog) {
        AdminPasswordDialog(
            setupRequired = viewModel.isAdminSetupRequired(),
            onDismiss = { showPasswordDialog = false },
            onUnlocked = {
                showPasswordDialog = false
                Toast.makeText(
                    context,
                    "🔓 অ্যাডমিন মোড আনলক হয়েছে! এখন প্রেগন্যান্সি মডিউলে পোস্ট করতে পারবেন।",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onVerifyAsync = { password, onResult ->
                viewModel.verifyAdminGlobal(password, onResult)
            },
            onCompleteSetupAsync = { newPassword, forcedChange, onResult ->
                viewModel.completeAdminSetupGlobal(newPassword, forcedChange, onResult)
            },
            onResetPasswordAsync = { recoveryCode, newPassword, onResult ->
                viewModel.resetAdminPasswordGlobal(recoveryCode, newPassword, onResult)
            }
        )
    }

    if (showAdminAddPostDialog && isAdminMode) {
        PregnancyAdminPostDialog(
            defaultStageTag = when {
                userGender == UserPreferencesManager.GENDER_MALE -> PregnancyPlannerViewModel.CAT_MALE_FATHERHOOD
                stageMode == UserPreferencesManager.STAGE_PRE_CONCEPTION -> PregnancyPlannerViewModel.CAT_PRE_CONCEPTION
                else -> PregnancyPlannerViewModel.CAT_POST_CONCEPTION
            },
            onDismiss = { showAdminAddPostDialog = false },
            onSubmit = { title, content, meds, stageTag, photoUrl, source, isPinned ->
                viewModel.submitAdminPregnancyPost(
                    title = title,
                    content = content,
                    medicines = meds,
                    stageTag = stageTag,
                    photoUrl = photoUrl,
                    source = source,
                    isPinned = isPinned
                ) { ok, msg ->
                    if (ok) {
                        showAdminAddPostDialog = false
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }
            }
        )
    }

    articleToVerify?.let { target ->
        VerificationConsentDialog(
            article = target,
            onDismiss = { articleToVerify = null },
            onSubmit = { name, contact, comment ->
                viewModel.submitVerification(target, name, contact, comment) {
                    articleToVerify = null
                    Toast.makeText(
                        context,
                        "✅ আপনার সত্যায়ন ও ভেরিফিকেশন সফলভাবে প্রকাশিত হয়েছে!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onRemoveVerification = if (target.isVerified) {
                {
                    viewModel.removeVerification(target) {
                        articleToVerify = null
                        Toast.makeText(context, "ভেরিফিকেশন তুলে নেওয়া হয়েছে", Toast.LENGTH_SHORT).show()
                    }
                }
            } else null
        )
    }

    articleToDelete?.let { target ->
        AppDialog(
            onDismissRequest = { articleToDelete = null },
            title = "পোস্ট ডিলিট নিশ্চিত করুন",
            icon = {
                Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            },
            confirmButton = {
                DestructiveButton(
                    onClick = {
                        viewModel.deleteArticle(target)
                        articleToDelete = null
                        Toast.makeText(context, "পোস্টটি গ্লোবালি ডিলিট করা হয়েছে", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("ডিলিট করুন")
                }
            },
            dismissButton = {
                SecondaryButton(onClick = { articleToDelete = null }) {
                    Text("বাতিল")
                }
            }
        ) {
            Text("আপনি কি নিশ্চিত যে \"${target.title.take(50)}...\" পোস্টটি গ্লোবালি ডিলিট করতে চান?")
        }
    }

    fun openStartDatePicker() {
        val cal = Calendar.getInstance().apply { timeInMillis = timelineStatus.startMillis }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val picked = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                viewModel.updateStartDateMillis(picked)
                Toast.makeText(context, "✅ তারিখ আপডেট হয়েছে", Toast.LENGTH_SHORT).show()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    fun openEddDatePicker() {
        val cal = Calendar.getInstance().apply { timeInMillis = timelineStatus.eddMillis }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val pickedEdd = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                viewModel.updateFromExpectedDeliveryDateMillis(pickedEdd)
                Toast.makeText(context, "✅ সম্ভাব্য ডেলিভারি তারিখ আপডেট হয়েছে", Toast.LENGTH_SHORT).show()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    fun openDeliveryDatePicker() {
        val cal = Calendar.getInstance().apply {
            if (deliveryMillis > 0L) timeInMillis = deliveryMillis
        }
        val dialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val picked = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                viewModel.confirmDelivery(picked, deliveryType, babyGender)
                Toast.makeText(context, "✅ সন্তান জন্মের তারিখ আপডেট হয়েছে", Toast.LENGTH_SHORT).show()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        dialog.datePicker.maxDate = System.currentTimeMillis()
        dialog.show()
    }

    if (showPeriodUpdateDialog) {
        PeriodStartEndUpdateDialog(
            initialStartMillis = startMillis,
            initialEndMillis = periodEndMillis,
            onDismiss = { showPeriodUpdateDialog = false },
            onSave = { sMillis, eMillis ->
                viewModel.recordNewPeriodCycle(sMillis, eMillis)
                showPeriodUpdateDialog = false
                Toast.makeText(context, "✅ মাসিকের তথ্য সংরক্ষিত হয়েছে", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showDeliveryDialog) {
        DeliveryConfirmationDialog(
            initialDeliveryMillis = deliveryMillis,
            initialDeliveryType = deliveryType,
            initialBabyGender = babyGender,
            onDismiss = { showDeliveryDialog = false },
            onConfirm = { dMillis, dType, bGender ->
                viewModel.confirmDelivery(dMillis, dType, bGender)
                showDeliveryDialog = false
                Toast.makeText(context, "👶 মা ও নবজাতক ড্যাশবোর্ড সক্রিয় হয়েছে!", Toast.LENGTH_SHORT).show()
            },
            onSnooze = {
                viewModel.snoozeDeliveryPrompt(days = 2)
                showDeliveryDialog = false
            }
        )
    }

    if (showMissedPeriodDialog) {
        AppDialog(
            onDismissRequest = {
                viewModel.snoozeMissedPeriodPrompt(days = 2)
                showMissedPeriodDialog = false
            },
            title = "🩸 সম্ভাব্য মাসিকের সময় অতিক্রম",
            confirmButton = {
                PrimaryButton(
                    onClick = {
                        showMissedPeriodDialog = false
                        viewModel.confirmConception()
                        Toast.makeText(context, "🤰 আলহামদুলিল্লাহ! গর্ভকালীন মোডে স্বাগত।", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("আলহামদুলিল্লাহ, কনসিভ করেছি 🤰")
                }
            },
            dismissButton = {
                SecondaryButton(
                    onClick = {
                        showMissedPeriodDialog = false
                        showPeriodUpdateDialog = true
                    }
                ) {
                    Text("নতুন মাসিক শুরু হয়েছে 🩸")
                }
            }
        ) {
            Text("আপনার মাসিকের সম্ভাব্য সময় চলে এসেছে। আপনার কি নতুন মাসিক শুরু হয়েছে, নাকি আপনি কনসিভ করেছেন?")
        }
    }

    if (showActivityReportDialog) {
        val stageLabel = when {
            userGender == UserPreferencesManager.GENDER_MALE -> "পুরুষ স্বাস্থ্য ও হবু বাবা"
            stageMode == UserPreferencesManager.STAGE_POSTPARTUM -> "মা ও নবজাতকের যত্ন"
            stageMode == UserPreferencesManager.STAGE_PRE_CONCEPTION -> "গর্ভধারণের পূর্ব প্রস্তুতি"
            else -> "গর্ভকালীন সপ্তাহ: ${HabitScheduleCalculator.toBengaliDigits(timelineStatus.currentWeek.toString())}"
        }
        ActivityReportDialog(
            completedChecksCount = completedChecks.size,
            activeHabitsCount = activeHabitIds.size,
            symptomsCount = selectedSymptoms.size,
            stageLabel = stageLabel,
            isFemaleUser = userGender == UserPreferencesManager.GENDER_FEMALE,
            onOpenHaizReport = {
                showActivityReportDialog = false
                showHaizReportDialog = true
            },
            onDismiss = { showActivityReportDialog = false }
        )
    }

    if (showHaizReportDialog && userGender == UserPreferencesManager.GENDER_FEMALE) {
        HaizMonthlyReportDialog(
            selectedYear = selectedHaizYear,
            selectedMonthZeroBased = selectedHaizMonth,
            averageCycleDays = cycleDays,
            periodHistory = periodCycleHistory,
            onSelectMonth = viewModel::selectHaizReportMonth,
            onStepYear = viewModel::stepHaizReportYear,
            onSaveEntry = viewModel::savePeriodCycleForReport,
            onDeleteEntry = viewModel::deletePeriodCycle,
            onDismiss = { showHaizReportDialog = false }
        )
    }

    val isPostConceptionMode = isOnboarded && !isEditingSettings &&
        userGender != UserPreferencesManager.GENDER_MALE &&
        stageMode == UserPreferencesManager.STAGE_POST_CONCEPTION
    val isInWeeklyDetails = isPostConceptionMode && postSubTab == 0 &&
        activePregnancyTool == PregnancyToolKeys.WEEKLY_DETAILS
    val activeSubPageTitle: String? = if (isPostConceptionMode) {
        when {
            postSubTab == 0 && activePregnancyTool == PregnancyToolKeys.SMORONIKA -> "স্মরণিকা"
            postSubTab == 0 && activePregnancyTool == PregnancyToolKeys.NOTES -> "নোট"
            postSubTab == 0 && activePregnancyTool == PregnancyToolKeys.BABY_NAMES -> "শিশুর নাম"
            postSubTab == 0 && activePregnancyTool == PregnancyToolKeys.KICK_COUNTER -> "কিক কাউন্টার"
            postSubTab == 0 && activePregnancyTool == PregnancyToolKeys.WEIGHT -> "ওজন"
            postSubTab == 0 && activePregnancyTool == PregnancyToolKeys.KEGEL -> "কেগেল ব্যায়াম"
            postSubTab == 0 && activePregnancyTool == PregnancyToolKeys.HOSPITAL_BAG -> "হাসপাতাল ব্যাগ"
            postSubTab == 1 -> "করণীয় ও বর্জনীয়"
            postSubTab == 2 -> "দোয়া ও আমল"
            postSubTab == 3 -> "চেকআপ ও অ্যালার্ম"
            postSubTab == 4 -> "গর্ভকালীন পোস্টসমূহ"
            else -> null
        }
    } else null

    val dashboardTitle = when {
        isEditingSettings -> "প্রোফাইল সেটিংস"
        !isOnboarded -> "প্রোফাইল সেটআপ"
        userGender == UserPreferencesManager.GENDER_MALE -> "পিতৃত্ব ও স্বাস্থ্য গাইড"
        stageMode == UserPreferencesManager.STAGE_PRE_CONCEPTION -> "সন্তান নেওয়ার পরিকল্পনা"
        stageMode == UserPreferencesManager.STAGE_POSTPARTUM -> "মা ও নবজাতকের যত্ন"
        else -> "প্রেগন্যান্সি — আগে ও পরে"
    }

    val drawerStageSubtitle = when {
        userGender == UserPreferencesManager.GENDER_MALE -> "পুরুষ স্বাস্থ্য ও পিতৃত্ব গাইড"
        stageMode == UserPreferencesManager.STAGE_PRE_CONCEPTION -> "সন্তান নেওয়ার পরিকল্পনা"
        stageMode == UserPreferencesManager.STAGE_POSTPARTUM -> "মা ও নবজাতকের যত্ন"
        else -> "গর্ভকালীন ড্যাশবোর্ড"
    }

    Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
        topBar = {
            when {
                // Weekly Details Page renders its own pinned compact header with Speaker TTS toggle
                isInWeeklyDetails -> Unit

                // Each sub-page / tool page gets its own dedicated compact single-line header
                activeSubPageTitle != null -> {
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
                                onClick = { handlePregnancyBack() },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("pregnancy_subpage_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "ড্যাশবোর্ডে ফিরে যান",
                                    tint = MaterialTheme.appColors.onBrand
                                )
                            }
                            Text(
                                text = activeSubPageTitle,
                                style = AppText.titleMediumBold,
                                color = MaterialTheme.appColors.onBrand,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = Spacing.md)
                                    .testTag("pregnancy_subpage_title")
                            )
                        }
                    }
                }

                // Compact single-line Pregnancy Dashboard header: Back + small title (5-tap Admin trigger) + Menu (☰)
                else -> {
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
                                onClick = { handlePregnancyBack() },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("pregnancy_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "ফিরে যান",
                                    tint = MaterialTheme.appColors.onBrand
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("pregnancy_header_title")
                                    .clickable(
                                        indication = null,
                                        interactionSource = remember { MutableInteractionSource() }
                                    ) {
                                        val now = System.currentTimeMillis()
                                        if (now - lastTapTime > 2500L) {
                                            tapCount = 1
                                        } else {
                                            tapCount++
                                        }
                                        lastTapTime = now
                                        if (tapCount >= 5) {
                                            tapCount = 0
                                            if (!isAdminMode) {
                                                showPasswordDialog = true
                                            } else {
                                                onAdminClick()
                                            }
                                        }
                                    }
                            ) {
                                Text(
                                    style = AppText.titleMediumBold,
                                    text = dashboardTitle,
                                    color = MaterialTheme.appColors.onBrand,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (isAdminMode) {
                                    Surface(
                                        color = MaterialTheme.appColors.warningContainer,
                                        shape = BadgeShape
                                    ) {
                                        Text(
                                            style = AppText.labelSmallBold,
                                            text = "অ্যাডমিন",
                                            color = MaterialTheme.appColors.onWarningContainer,
                                            modifier = Modifier.padding(horizontal = Spacing.xs, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            if (isOnboarded && !isEditingSettings) {
                                IconButton(
                                    onClick = {
                                        if (isSpeaking) viewModel.stopSpeaking()
                                        showSideMenu = true
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("pregnancy_menu_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Menu,
                                        contentDescription = "মেনু খুলুন",
                                        tint = MaterialTheme.appColors.onBrand,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            // Strictly Admin-Only FAB to publish pregnancy posts to Firestore
            if (isOnboarded && isAdminMode && !isEditingSettings && !isInWeeklyDetails) {
                ExtendedFloatingActionButton(
                    onClick = {
                        if (isSpeaking) viewModel.stopSpeaking()
                        showAdminAddPostDialog = true
                    },
                    icon = { Icon(Icons.Default.CloudUpload, contentDescription = null) },
                    text = { Text("নতুন পোস্ট (অ্যাডমিন)", style = AppText.titleLarge) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("pregnancy_admin_fab")
                )
            }
        }
    ) { paddingValues ->
        when {
            !isOnboarded && !isEditingSettings && !showCreateProfileForm -> {
                PregnancyNoProfileState(
                    onCreateProfile = {
                        onboardingStep = 1
                        showCreateProfileForm = true
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }

            !isOnboarded || isEditingSettings -> {
                PregnancyProfileOnboardingView(
                    currentStep = onboardingStep,
                    onStepChange = { onboardingStep = it },
                    initialGender = userGender,
                    initialStageMode = stageMode,
                    initialStartMillis = startMillis,
                    initialPeriodEndMillis = periodEndMillis,
                    initialCycleDays = cycleDays,
                    initialSymptoms = selectedSymptoms,
                    initialDeliveryMillis = deliveryMillis,
                    initialDeliveryType = deliveryType,
                    initialBabyGender = babyGender,
                    onCompleteSetup = { gender, stage, lmpMillis, cycle, symptoms, pEndMillis, dMillis, dType, bGender ->
                        viewModel.completeOnboarding(
                            gender = gender,
                            stageMode = stage,
                            startMillis = lmpMillis,
                            cycleDays = cycle,
                            symptoms = symptoms,
                            periodEndMillis = pEndMillis,
                            deliveryMillis = dMillis,
                            deliveryType = dType,
                            babyGender = bGender
                        )
                        viewModel.finishEditingSettings()
                        onboardingStep = 1
                        showCreateProfileForm = false
                        Toast.makeText(context, "✅ আপনার প্রোফাইল প্রস্তুত হয়েছে!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.padding(paddingValues)
                )
            }

            userGender == UserPreferencesManager.GENDER_MALE -> {
                MaleHealthAndFatherhoodDashboard(
                    quote = currentQuote,
                    completedChecks = completedChecks,
                    activeHabitIds = activeHabitIds,
                    allHabits = allHabits,
                    pregnancyPosts = pregnancyArticles,
                    isAdminMode = isAdminMode,
                    onNextQuote = viewModel::nextQuote,
                    isSpeaking = isSpeaking,
                    onSpeakText = viewModel::speakBengaliPrompt,
                    onToggleCheck = viewModel::toggleCheckItem,
                    onToggleReminderPreset = { preset ->
                        viewModel.togglePregnancyReminderPreset(preset) { isNowActive ->
                            val msg = if (isNowActive) "✅ অ্যালার্ম চালু হয়েছে!" else "🔕 অ্যালার্ম বন্ধ করা হয়েছে"
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onEditReminderTime = ::openReminderTimePicker,
                    onEditProfile = viewModel::startEditingSettings,
                    onArticleClick = onArticleClick,
                    onBookmarkToggle = viewModel::toggleBookmark,
                    onReactionClick = viewModel::reactToArticle,
                    onVerifyClick = { articleToVerify = it },
                    onPinToggle = viewModel::togglePinArticle,
                    onDeleteClick = { articleToDelete = it },
                    onOpenAdminPostDialog = { showAdminAddPostDialog = true },
                    selectedMaleTab = maleTab,
                    onSelectMaleTab = { navigateMaleTab(it) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }

            stageMode == UserPreferencesManager.STAGE_POSTPARTUM -> {
                PostpartumBabyCareStageContent(
                    babyAgeStatus = babyAgeStatus,
                    selectedSymptoms = selectedSymptoms,
                    quote = currentQuote,
                    completedChecks = completedChecks,
                    activeHabitIds = activeHabitIds,
                    pregnancyPosts = pregnancyArticles,
                    isAdminMode = isAdminMode,
                    isRefreshingPosts = isRefreshingPosts,
                    onEditDeliveryDate = { showDeliveryDialog = true },
                    onToggleSymptom = viewModel::toggleSymptom,
                    onNextQuote = viewModel::nextQuote,
                    isSpeaking = isSpeaking,
                    onSpeakText = viewModel::speakBengaliPrompt,
                    onToggleCheck = viewModel::toggleCheckItem,
                    onToggleReminderPreset = { preset ->
                        viewModel.togglePregnancyReminderPreset(preset) { isNowActive ->
                            val msg = if (isNowActive) "✅ অ্যালার্ম চালু হয়েছে!" else "🔕 অ্যালার্ম বন্ধ করা হয়েছে"
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onReturnToPregnancy = {
                        viewModel.setStageMode(UserPreferencesManager.STAGE_POST_CONCEPTION)
                    },
                    onRefreshPosts = viewModel::syncPregnancyPostsFromFirestore,
                    onArticleClick = onArticleClick,
                    onBookmarkToggle = viewModel::toggleBookmark,
                    onReactionClick = viewModel::reactToArticle,
                    onVerifyClick = { articleToVerify = it },
                    onPinToggle = viewModel::togglePinArticle,
                    onDeleteClick = { articleToDelete = it },
                    onOpenAdminPostDialog = { showAdminAddPostDialog = true },
                    postpartumSubTab = postpartumTab,
                    onSelectPostpartumSubTab = { navigatePostpartumTab(it) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }

            stageMode == UserPreferencesManager.STAGE_PRE_CONCEPTION -> {
                PreConceptionStageContent(
                    fertileStatus = fertileStatus,
                    selectedCycleDays = cycleDays,
                    onCycleDaysChanged = viewModel::updateCycleDays,
                    selectedSymptoms = selectedSymptoms,
                    quote = currentQuote,
                    completedChecks = completedChecks,
                    activeHabitIds = activeHabitIds,
                    allHabits = allHabits,
                    pregnancyPosts = pregnancyArticles,
                    isAdminMode = isAdminMode,
                    isRefreshingPosts = isRefreshingPosts,
                    onOpenPeriodUpdateDialog = { showPeriodUpdateDialog = true },
                    onOpenHaizReport = { showHaizReportDialog = true },
                    onToggleSymptom = viewModel::toggleSymptom,
                    onNextQuote = viewModel::nextQuote,
                    isSpeaking = isSpeaking,
                    onSpeakText = viewModel::speakBengaliPrompt,
                    onToggleCheck = viewModel::toggleCheckItem,
                    onToggleReminderPreset = { preset ->
                        viewModel.togglePregnancyReminderPreset(preset) { isNowActive ->
                            val msg = if (isNowActive) "✅ অ্যালার্ম চালু হয়েছে!" else "🔕 অ্যালার্ম বন্ধ করা হয়েছে"
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onEditReminderTime = ::openReminderTimePicker,
                    onSwitchToPostConception = viewModel::confirmConception,
                    onRefreshPosts = viewModel::syncPregnancyPostsFromFirestore,
                    onArticleClick = onArticleClick,
                    onBookmarkToggle = viewModel::toggleBookmark,
                    onReactionClick = viewModel::reactToArticle,
                    onVerifyClick = { articleToVerify = it },
                    onPinToggle = viewModel::togglePinArticle,
                    onDeleteClick = { articleToDelete = it },
                    onOpenAdminPostDialog = { showAdminAddPostDialog = true },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }

            isInWeeklyDetails -> {
                PregnancyWeeklyDetailsPage(
                    week = selectedWeekForGrowth,
                    onSelectWeek = { selectedWeekForGrowth = it.coerceIn(1, 40) },
                    isSpeaking = isSpeaking,
                    onSpeakText = viewModel::speakBengaliPrompt,
                    onStopSpeaking = viewModel::stopSpeaking,
                    onBack = {
                        viewModel.stopSpeaking()
                        activePregnancyTool = null
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            else -> {
                PostConceptionStageContent(
                    timelineStatus = timelineStatus,
                    selectedSymptoms = selectedSymptoms,
                    selectedWeek = selectedWeekForGrowth,
                    onSelectWeek = { selectedWeekForGrowth = it.coerceIn(1, 40) },
                    postSubTab = postSubTab,
                    onSelectSubTab = {
                        activePregnancyTool = null
                        expandedSmoronikaId = null
                        navigatePostSubTab(it)
                    },
                    quote = currentQuote,
                    completedChecks = completedChecks,
                    activeHabitIds = activeHabitIds,
                    allHabits = allHabits,
                    pregnancyPosts = pregnancyArticles,
                    isAdminMode = isAdminMode,
                    isRefreshingPosts = isRefreshingPosts,
                    onPickStartDate = ::openStartDatePicker,
                    onPickEddDate = ::openEddDatePicker,
                    onConfirmDeliveryClick = { showDeliveryDialog = true },
                    onToggleSymptom = viewModel::toggleSymptom,
                    onNextQuote = viewModel::nextQuote,
                    isSpeaking = isSpeaking,
                    onSpeakText = viewModel::speakBengaliPrompt,
                    onStopSpeaking = viewModel::stopSpeaking,
                    onToggleCheck = viewModel::toggleCheckItem,
                    onToggleReminderPreset = { preset ->
                        viewModel.togglePregnancyReminderPreset(preset) { isNowActive ->
                            val msg = if (isNowActive) "✅ অ্যালার্ম চালু হয়েছে!" else "🔕 অ্যালার্ম বন্ধ করা হয়েছে"
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onEditReminderTime = ::openReminderTimePicker,
                    onOpenHabitPlanner = onOpenHabitPlanner,
                    onRefreshPosts = viewModel::syncPregnancyPostsFromFirestore,
                    onArticleClick = onArticleClick,
                    onBookmarkToggle = viewModel::toggleBookmark,
                    onReactionClick = viewModel::reactToArticle,
                    onVerifyClick = { articleToVerify = it },
                    onPinToggle = viewModel::togglePinArticle,
                    onDeleteClick = { articleToDelete = it },
                    onOpenAdminPostDialog = { showAdminAddPostDialog = true },
                    activeTool = activePregnancyTool,
                    onOpenTool = {
                        activePregnancyTool = it
                        expandedSmoronikaId = null
                    },
                    smoronikaExpandedId = expandedSmoronikaId,
                    onToggleSmoronikaItem = { expandedSmoronikaId = it },
                    currentWeekForSmoronika = if (startMillis > 0L) timelineStatus.currentWeek else null,
                    notificationSettings = PregnancyNotificationSettings(
                        dailyTipEnabled = dailyTipEnabled,
                        dailyTipTtsEnabled = dailyTipTtsEnabled,
                        dailyTipHour = dailyTipHour,
                        dailyTipMinute = dailyTipMinute,
                        weekEnabled = weekNotificationEnabled,
                        weekHour = weekNotificationHour,
                        weekMinute = weekNotificationMinute,
                        medicineEmotionalEnabled = medicineEmotionalEnabled
                    ),
                    onToggleDailyTipNotification = viewModel::setPregnancyDailyTipEnabled,
                    onToggleDailyTipTts = viewModel::setPregnancyDailyTipTtsEnabled,
                    onToggleWeekNotification = viewModel::setPregnancyWeekNotificationEnabled,
                    onToggleMedicineEmotional = viewModel::setPregnancyMedicineEmotionalEnabled,
                    onChangeDailyTipTime = {
                        openPregnancyNotificationTimePicker(dailyTipHour, dailyTipMinute) { h, m ->
                            viewModel.setPregnancyDailyTipTime(h, m)
                        }
                    },
                    onChangeWeekTime = {
                        openPregnancyNotificationTimePicker(weekNotificationHour, weekNotificationMinute) { h, m ->
                            viewModel.setPregnancyWeekNotificationTime(h, m)
                        }
                    },
                    kickSessions = kickSessions,
                    onSaveKickSession = viewModel::saveKickSession,
                    hospitalBagChecked = hospitalBagChecked,
                    onToggleHospitalBagItem = viewModel::toggleHospitalBagItem,
                    favoriteNameIds = favoriteNameIds,
                    onToggleFavoriteName = viewModel::toggleFavoriteBabyName,
                    pregnancyNotes = pregnancyNotes,
                    onAddPregnancyNote = viewModel::addPregnancyNote,
                    onDeletePregnancyNote = viewModel::deletePregnancyNote,
                    weightEntries = weightEntries,
                    onAddWeightEntry = { kg -> viewModel.addPregnancyWeight(kg) },
                    onDeleteWeightEntry = viewModel::deletePregnancyWeight,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }
        }
    }

    PregnancySideMenuDrawer(
        visible = showSideMenu && isOnboarded && !isEditingSettings,
        stageSubtitle = drawerStageSubtitle,
        showCalendarAction = userGender == UserPreferencesManager.GENDER_FEMALE,
        isAdminMode = isAdminMode,
        onDismiss = { showSideMenu = false },
        onOpenActivityReport = {
            showSideMenu = false
            if (isSpeaking) viewModel.stopSpeaking()
            showActivityReportDialog = true
        },
        onOpenProfileSettings = {
            showSideMenu = false
            if (isSpeaking) viewModel.stopSpeaking()
            viewModel.startEditingSettings()
        },
        onOpenCalendar = {
            showSideMenu = false
            if (isSpeaking) viewModel.stopSpeaking()
            openStartDatePicker()
        },
        onOpenAdminAddPost = {
            showSideMenu = false
            if (isSpeaking) viewModel.stopSpeaking()
            showAdminAddPostDialog = true
        }
    )
    }
}

/**
 * ── FEMALE MODE 1: সন্তান নেওয়ার আগে করণীয়, উর্বর সময় (Fertile Window), লক্ষণ, দোয়া ও ফায়ারস্টোর পোস্ট ──
 */
@Composable
private fun PreConceptionStageContent(
    fertileStatus: FertileWindowStatus,
    selectedCycleDays: Int,
    onCycleDaysChanged: (Int) -> Unit,
    selectedSymptoms: Set<String>,
    quote: PregnancyQuote,
    completedChecks: Set<String>,
    activeHabitIds: Set<String>,
    allHabits: List<HabitEntity> = emptyList(),
    pregnancyPosts: List<Article>,
    isAdminMode: Boolean,
    isRefreshingPosts: Boolean,
    onOpenPeriodUpdateDialog: () -> Unit,
    onOpenHaizReport: () -> Unit,
    onToggleSymptom: (String) -> Unit,
    onNextQuote: () -> Unit,
    isSpeaking: Boolean = false,
    onSpeakText: (String) -> Unit,
    onToggleCheck: (String) -> Unit,
    onToggleReminderPreset: (PregnancyReminderPreset) -> Unit,
    onEditReminderTime: ((PregnancyReminderPreset, String) -> Unit)? = null,
    onSwitchToPostConception: () -> Unit,
    onRefreshPosts: () -> Unit,
    onArticleClick: (Int) -> Unit,
    onBookmarkToggle: (Int, Boolean) -> Unit,
    onReactionClick: (Article) -> Unit,
    onVerifyClick: (Article) -> Unit,
    onPinToggle: (Article) -> Unit,
    onDeleteClick: (Article) -> Unit,
    onOpenAdminPostDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val preChecklist = PregnancyPlannerEngine.preConceptionChecklist
    val preDuas = remember {
        PregnancyPlannerEngine.islamicAmalsAndDuas.filter { it.stageTag == "PRE" }
    }
    val doneCount = preChecklist.count { it.id in completedChecks }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = Spacing.huge, top = Spacing.lg, start = Spacing.lg, end = Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        // 9. Pre-Conception Checklist Header & Items
        item(key = "pre_checklist_header") {
            Text(
                text = "✅ সন্তান নেওয়ার আগে করণীয়",
                style = AppText.bodyMediumBold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        items(preChecklist, key = { it.id }) { item ->
            PregnancyChecklistRowCard(
                item = item,
                isChecked = item.id in completedChecks,
                isDontItem = false,
                onToggle = { onToggleCheck(item.id) }
            )
        }

        // 10. Pre-Conception Islamic Duas
        item(key = "pre_duas_header") {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "🤲 সন্তান লাভের কুরআনি দোয়া ও আমল",
                style = AppText.bodyMediumBold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        items(preDuas, key = { it.id }) { amal ->
            IslamicPregnancyAmalCard(
                amal = amal,
                onSpeakClick = {
                    onSpeakText("${amal.titleBn}। উচ্চারণ: ${amal.pronunciationBn}। অর্থ: ${amal.meaningBn}")
                }
            )
        }

        // 3. Cycle Days Selector (Presets + Stepper 18..60)
        item(key = "pre_cycle_days_selector") {
            CycleDaysSelector(
                selectedCycleDays = selectedCycleDays,
                onCycleDaysChanged = onCycleDaysChanged
            )
        }

        // 5. Symptom Report & Personalized Advice Card
        item(key = "pre_symptom_advice_card") {
            SymptomAdviceSectionCard(
                selectedSymptoms = selectedSymptoms,
                onToggleSymptom = onToggleSymptom,
                onSpeakAdvice = onSpeakText
            )
        }

        // 11. Pre-Conception Reminders
        item(key = "pre_reminders_header") {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "🔔 প্রস্তুতি রিমাইন্ডার",
                style = AppText.bodyMediumBold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        items(PregnancyPlannerEngine.reminderPresets, key = { "pre_rem_${it.id}" }) { preset ->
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

        // 12. Firestore-Synced Pregnancy Posts Section
        item(key = "pre_firestore_posts_header") {
            Spacer(Modifier.height(6.dp))
            PregnancyPostsHeaderBar(
                totalCount = pregnancyPosts.size,
                isAdminMode = isAdminMode,
                isRefreshing = isRefreshingPosts,
                onRefresh = onRefreshPosts,
                onOpenAdminPostDialog = onOpenAdminPostDialog
            )
        }

        if (isRefreshingPosts && pregnancyPosts.isEmpty()) {
            items(2, key = { "pre_post_skeleton_$it" }) {
                ArticleCardSkeleton()
            }
        } else if (pregnancyPosts.isEmpty()) {
            item(key = "pre_posts_empty") {
                EmptyState(
                    emoji = "📝",
                    title = "কোনো পোস্ট নেই",
                    message = "এখনো কোনো প্রেগন্যান্সি পোস্ট যুক্ত করা হয়নি।",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            items(pregnancyPosts, key = { "pre_post_${it.id}" }) { article ->
                Box(modifier = Modifier.animateItem()) {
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

        // 1. Fertile Window & Ovulation Hero Card
        item(key = "pre_fertile_window_hero") {
            FertileWindowHeroCard(
                fertileStatus = fertileStatus,
                doneCount = doneCount,
                totalCount = preChecklist.size,
                onOpenPeriodUpdateDialog = onOpenPeriodUpdateDialog,
                onOpenHaizReport = onOpenHaizReport,
                onSwitchToPostConception = onSwitchToPostConception
            )
        }

        // 2. Missed Period / Due Interactive Card
        if (fertileStatus.isNextPeriodDueOrMissed) {
            item(key = "pre_missed_period_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CompactCardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f).solidOverSurface()
                    ),
                    border = appBorder(MaterialTheme.colorScheme.tertiary)
                ) {
                    Column(
                        modifier = Modifier.padding(Spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        Text(
                            text = "🩸 আপনার মাসিকের সম্ভাব্য সময় চলে এসেছে",
                            style = AppText.bodyMediumBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "আপনার কি নতুন মাসিক শুরু হয়েছে, নাকি আপনি কনসিভ করেছেন?",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            Button(
                                onClick = onSwitchToPostConception,
                                modifier = Modifier.weight(1f),
                                shape = ControlShape
                            ) {
                                Text("কনসিভ করেছি 🤰", style = AppText.labelSmallBold)
                            }
                            OutlinedButton(
                                onClick = onOpenPeriodUpdateDialog,
                                modifier = Modifier.weight(1f),
                                shape = ControlShape
                            ) {
                                Text("নতুন মাসিক 🩸", style = AppText.labelSmallBold)
                            }
                        }
                    }
                }
            }
        }

        // 4. Instant Home Remedies (matching symptoms)
        item(key = "pre_instant_remedies") {
            InstantHomeRemediesCard(
                selectedSymptoms = selectedSymptoms,
                onSpeakRemedy = onSpeakText
            )
        }

        // 6. Husband's Corner (Pre-Conception)
        item(key = "pre_husband_corner") {
            HusbandsCornerCard(
                stageTag = "PRE",
                onSpeakTip = onSpeakText
            )
        }

        // 7. Safety & Caution Warnings (Pre-Conception)
        item(key = "pre_safety_warnings") {
            SafetyAndRedFlagsCard(
                stageTag = "PRE",
                onSpeakWarning = onSpeakText
            )
        }

        // 8. Emotional & Spiritual Quote Card
        item(key = "pre_quote_card") {
            PregnancyQuoteCard(
                quote = quote,
                isSpeaking = isSpeaking,
                onNextQuote = onNextQuote,
                onSpeakQuote = { onSpeakText(quote.quoteBn) }
            )
        }

        // Medical Disclaimer Footer
        item(key = "pre_disclaimer") {
            PregnancyMedicalDisclaimerFooter()
        }
    }
}

@Composable
private fun FertileWindowHeroCard(
    fertileStatus: FertileWindowStatus,
    doneCount: Int,
    totalCount: Int,
    onOpenPeriodUpdateDialog: () -> Unit,
    onOpenHaizReport: () -> Unit,
    onSwitchToPostConception: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fertile_window_hero_card"),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🌸 সন্তান নেওয়ার পরিকল্পনা ও উর্বর সময়",
                        style = AppText.bodyMediumBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = fertileStatus.statusHeadlineBn,
                        style = AppText.bodySmallSemi,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    shape = PillShape,
                    border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "${HabitScheduleCalculator.toBengaliDigits(doneCount.toString())}/${HabitScheduleCalculator.toBengaliDigits(totalCount.toString())} সম্পন্ন",
                        style = AppText.labelSmallBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs)
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = ButtonShape,
                border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    Text(
                        text = "🎯 সম্ভাব্য উর্বর সময়: ${fertileStatus.fertileStartFormattedBn} – ${fertileStatus.fertileEndFormattedBn}",
                        style = AppText.bodyMediumBold,
                        color = MaterialTheme.appColors.success
                    )
                    Text(
                        text = "সম্ভাব্য ওভুলেশন: ${fertileStatus.ovulationDateFormattedBn}",
                        style = AppText.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "পরবর্তী মাসিকের সম্ভাব্য তারিখ: ${fertileStatus.nextPeriodFormattedBn}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "মাসিক শুরু: ${fertileStatus.lastPeriodFormattedBn}" +
                            (if (fertileStatus.lastPeriodEndFormattedBn.isNotEmpty()) " • শেষ: ${fertileStatus.lastPeriodEndFormattedBn} (${HabitScheduleCalculator.toBengaliDigits(fertileStatus.periodDurationDays.toString())} দিন)" else "") +
                            " • চক্র: ${HabitScheduleCalculator.toBengaliDigits(fertileStatus.cycleDays.toString())} দিন (আজ ${HabitScheduleCalculator.toBengaliDigits(fertileStatus.currentCycleDay.toString())}তম দিন)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (!fertileStatus.periodDurationNoticeBn.isNullOrEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f),
                            shape = ControlShape,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = fertileStatus.periodDurationNoticeBn ?: "",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(Spacing.sm),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                OutlinedButton(
                    onClick = onOpenPeriodUpdateDialog,
                    modifier = Modifier.weight(1f),
                    shape = ControlShape,
                    contentPadding = PaddingValues(horizontal = Spacing.sm, vertical = Spacing.sm)
                ) {
                    Text("🩸 মাসিক শুরু/শেষ", style = AppText.bodySmallBold)
                }

                Button(
                    onClick = onSwitchToPostConception,
                    modifier = Modifier.weight(1f),
                    shape = ControlShape,
                    contentPadding = PaddingValues(horizontal = Spacing.sm, vertical = Spacing.sm)
                ) {
                    Text("কনসিভ করেছি 🤰", style = AppText.bodySmallBold)
                }
            }

            FilledTonalButton(
                onClick = onOpenHaizReport,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_haiz_report_button"),
                shape = ControlShape,
                contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm)
            ) {
                Icon(
                    imageVector = Icons.Default.Assessment,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    style = AppText.bodySmallBold,
                    text = "📊 মাস অনুযায়ী হায়েজ / মাসিক রিপোর্ট দেখুন"
                )
            }
        }
    }
}

/**
 * ── FEMALE MODE 2: গর্ভধারণের পরে (সম্ভাব্য ডেলিভারি তারিখ, আজ কত দিন হলো, লক্ষণ পরামর্শ, বৃদ্ধি, করণীয়-বর্জনীয়, দোয়া ও ফায়ারস্টোর পোস্ট) ──
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun PostConceptionStageContent(
    timelineStatus: PregnancyTimelineStatus,
    selectedSymptoms: Set<String>,
    selectedWeek: Int,
    onSelectWeek: (Int) -> Unit,
    postSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    quote: PregnancyQuote,
    completedChecks: Set<String>,
    activeHabitIds: Set<String>,
    allHabits: List<HabitEntity> = emptyList(),
    pregnancyPosts: List<Article>,
    isAdminMode: Boolean,
    isRefreshingPosts: Boolean,
    onPickStartDate: () -> Unit,
    onPickEddDate: () -> Unit,
    onConfirmDeliveryClick: () -> Unit,
    onToggleSymptom: (String) -> Unit,
    onNextQuote: () -> Unit,
    isSpeaking: Boolean = false,
    onSpeakText: (String) -> Unit,
    onStopSpeaking: () -> Unit = {},
    onToggleCheck: (String) -> Unit,
    onToggleReminderPreset: (PregnancyReminderPreset) -> Unit,
    onEditReminderTime: ((PregnancyReminderPreset, String) -> Unit)? = null,
    onOpenHabitPlanner: () -> Unit,
    onRefreshPosts: () -> Unit,
    onArticleClick: (Int) -> Unit,
    onBookmarkToggle: (Int, Boolean) -> Unit,
    onReactionClick: (Article) -> Unit,
    onVerifyClick: (Article) -> Unit,
    onPinToggle: (Article) -> Unit,
    onDeleteClick: (Article) -> Unit,
    onOpenAdminPostDialog: () -> Unit,
    activeTool: String? = null,
    onOpenTool: (String?) -> Unit = {},
    smoronikaExpandedId: String? = null,
    onToggleSmoronikaItem: (String?) -> Unit = {},
    currentWeekForSmoronika: Int? = null,
    notificationSettings: PregnancyNotificationSettings = PregnancyNotificationSettings(),
    onToggleDailyTipNotification: (Boolean) -> Unit = {},
    onToggleDailyTipTts: (Boolean) -> Unit = {},
    onToggleWeekNotification: (Boolean) -> Unit = {},
    onToggleMedicineEmotional: (Boolean) -> Unit = {},
    onChangeDailyTipTime: () -> Unit = {},
    onChangeWeekTime: () -> Unit = {},
    kickSessions: List<KickSession> = emptyList(),
    onSaveKickSession: (Int, Int, Long) -> Unit = { _, _, _ -> },
    hospitalBagChecked: Set<String> = emptySet(),
    onToggleHospitalBagItem: (String) -> Unit = {},
    favoriteNameIds: Set<String> = emptySet(),
    onToggleFavoriteName: (String) -> Unit = {},
    pregnancyNotes: List<PregnancyNote> = emptyList(),
    onAddPregnancyNote: (String) -> Unit = {},
    onDeletePregnancyNote: (String) -> Unit = {},
    weightEntries: List<PregnancyWeightEntry> = emptyList(),
    onAddWeightEntry: (Float) -> Unit = {},
    onDeleteWeightEntry: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var doDontFilter by remember { mutableStateOf("DO") } // "DO", "DONT", "SUNNAH"
    var duaTrimesterFilter by remember { mutableIntStateOf(0) } // 0=সব, 1=১ম, 2=২য়, 3=৩য়
    var postStageFilter by remember { mutableStateOf("ALL") } // "ALL", "PRE", "POST", "MALE"

    val filteredPregnancyPosts = remember(pregnancyPosts, postStageFilter) {
        when (postStageFilter) {
            "PRE" -> pregnancyPosts.filter { it.categories.contains(PregnancyPlannerViewModel.CAT_PRE_CONCEPTION) }
            "POST" -> pregnancyPosts.filter {
                it.categories.contains(PregnancyPlannerViewModel.CAT_POST_CONCEPTION) ||
                    (!it.categories.contains(PregnancyPlannerViewModel.CAT_PRE_CONCEPTION) &&
                        !it.categories.contains(PregnancyPlannerViewModel.CAT_MALE_FATHERHOOD))
            }
            "MALE" -> pregnancyPosts.filter { it.categories.contains(PregnancyPlannerViewModel.CAT_MALE_FATHERHOOD) }
            else -> pregnancyPosts
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(activeTool, postSubTab) {
        if (activeTool != null || postSubTab != 0) {
            listState.scrollToItem(0)
        }
    }
    LaunchedEffect(listState.isScrollInProgress, isSpeaking, activeTool) {
        if (listState.isScrollInProgress && isSpeaking && activeTool == PregnancyToolKeys.WEEKLY_DETAILS) {
            onStopSpeaking()
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(bottom = Spacing.huge),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        when (postSubTab) {
            0 -> {
                if (activeTool != null) {
                    item(key = "active_tool_page") {
                        when (activeTool) {
                            PregnancyToolKeys.WEEKLY_DETAILS -> {
                                PregnancyWeeklyDetailsPage(
                                    week = selectedWeek,
                                    onSelectWeek = onSelectWeek,
                                    isSpeaking = isSpeaking,
                                    onSpeakText = onSpeakText,
                                    onStopSpeaking = onStopSpeaking,
                                    onBack = {
                                        onStopSpeaking()
                                        onOpenTool(null)
                                    }
                                )
                            }
                            PregnancyToolKeys.SMORONIKA -> {
                                Box(
                                    modifier = Modifier.padding(
                                        start = Spacing.lg,
                                        end = Spacing.lg,
                                        top = Spacing.lg
                                    )
                                ) {
                                    PregnancySmoronikaPage(
                                        currentWeek = currentWeekForSmoronika,
                                        expandedItemId = smoronikaExpandedId,
                                        onToggleItem = onToggleSmoronikaItem,
                                        onBack = { onOpenTool(null) },
                                        showHeader = false
                                    )
                                }
                            }
                            else -> {
                                Box(
                                    modifier = Modifier.padding(
                                        start = Spacing.lg,
                                        end = Spacing.lg,
                                        top = Spacing.lg
                                    )
                                ) {
                                    PregnancyToolPage(
                                        toolKey = activeTool,
                                        onBack = { onOpenTool(null) },
                                        kickSessions = kickSessions,
                                        onSaveKickSession = onSaveKickSession,
                                        hospitalBagChecked = hospitalBagChecked,
                                        onToggleHospitalBagItem = onToggleHospitalBagItem,
                                        favoriteNameIds = favoriteNameIds,
                                        onToggleFavoriteName = onToggleFavoriteName,
                                        notes = pregnancyNotes,
                                        onAddNote = onAddPregnancyNote,
                                        onDeleteNote = onDeletePregnancyNote,
                                        weightEntries = weightEntries,
                                        onAddWeight = onAddWeightEntry,
                                        onDeleteWeight = onDeleteWeightEntry,
                                        showHeader = false
                                    )
                                }
                            }
                        }
                    }
                } else {
                // Full-width 100% edge-to-edge Hero & Baby-Size comparator (zero side/top margins, no card border)
                item(key = "post_countdown_hero") {
                    PregnancyHeroSection(
                        status = timelineStatus,
                        selectedWeek = selectedWeek,
                        onSelectWeek = onSelectWeek,
                        onPickStartDate = onPickStartDate,
                        onPickEddDate = onPickEddDate,
                        onConfirmDelivery = onConfirmDeliveryClick,
                        onOpenWeeklyDetails = { week ->
                            onSelectWeek(week)
                            onOpenTool(PregnancyToolKeys.WEEKLY_DETAILS)
                        }
                    )
                }

                item(key = "pregnancy_tips_grid") {
                    Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                        PregnancyTipsGridSection(
                            onOpenMotherHealth = {
                                doDontFilter = "DO"
                                onSelectSubTab(1)
                            },
                            onOpenMotherRisk = {
                                doDontFilter = "DONT"
                                onSelectSubTab(1)
                            },
                            onOpenNormalDelivery = {
                                postStageFilter = "POST"
                                onSelectSubTab(4)
                            },
                            onOpenChecklist = {
                                doDontFilter = "DO"
                                onSelectSubTab(1)
                            },
                            onOpenSmoronika = { onOpenTool(PregnancyToolKeys.SMORONIKA) },
                            onOpenDuas = { onSelectSubTab(2) },
                            onOpenReminders = { onSelectSubTab(3) },
                            onOpenNewbornSunnah = {
                                doDontFilter = "SUNNAH"
                                onSelectSubTab(1)
                            },
                            onOpenFatherhood = {
                                postStageFilter = "MALE"
                                onSelectSubTab(4)
                            },
                            onOpenAllPosts = {
                                postStageFilter = "ALL"
                                onSelectSubTab(4)
                            }
                        )
                    }
                }

                item(key = "daily_pregnancy_advice") {
                    Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                        DailyPregnancyAdviceCard(status = timelineStatus)
                    }
                }

                item(key = "pregnancy_dashboard_tools") {
                    Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                        PregnancyToolsGridSection(
                            onOpenTool = { tool -> onOpenTool(tool) },
                            onOpenDuas = { onSelectSubTab(2) },
                            onOpenMedicineReminders = { onSelectSubTab(3) }
                        )
                    }
                }

                item(key = "today_actions_section") {
                    Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                        TodayActionsSectionCard(
                            status = timelineStatus,
                            completedChecks = completedChecks,
                            onToggleCheck = onToggleCheck
                        )
                    }
                }

                item(key = "growth_section_title") {
                    Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                        PregnancySectionTitle(text = "👶 শিশুর বৃদ্ধি")
                    }
                }
                item(key = "weekly_growth_card") {
                    Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                        WeeklyBabyGrowthSectionCard(
                            currentWeek = timelineStatus.currentWeek,
                            selectedWeek = selectedWeek,
                            onSelectWeek = onSelectWeek,
                            onSpeakGrowth = onSpeakText
                        )
                    }
                }

                item(key = "mother_care_section_title") {
                    Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                        PregnancySectionTitle(text = "🌸 মায়ের যত্ন ও টিপস")
                    }
                }
                item(key = "post_symptom_advice_card") {
                    Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                        SymptomAdviceSectionCard(
                            selectedSymptoms = selectedSymptoms,
                            onToggleSymptom = onToggleSymptom,
                            onSpeakAdvice = onSpeakText
                        )
                    }
                }
                item(key = "post_instant_remedies") {
                    Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                        InstantHomeRemediesCard(
                            selectedSymptoms = selectedSymptoms,
                            onSpeakRemedy = onSpeakText
                        )
                    }
                }
                item(key = "post_quote_card") {
                    Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                        PregnancyQuoteCard(
                            quote = quote,
                            isSpeaking = isSpeaking,
                            onNextQuote = onNextQuote,
                            onSpeakQuote = { onSpeakText(quote.quoteBn) }
                        )
                    }
                }
                item(key = "post_safety_warnings") {
                    Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                        SafetyAndRedFlagsCard(
                            stageTag = "PREGNANT",
                            onSpeakWarning = onSpeakText
                        )
                    }
                }
                item(key = "post_husband_corner") {
                    Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                        HusbandsCornerCard(
                            stageTag = "PREGNANT",
                            onSpeakTip = onSpeakText
                        )
                    }
                }

                item(key = "upcoming_dates_section") {
                    Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                        UpcomingDatesSectionCard(status = timelineStatus)
                    }
                }

                item(key = "tools_section") {
                    Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                        PregnancyToolsSection(
                            onOpenChecklist = { onSelectSubTab(1) },
                            onOpenDuas = { onSelectSubTab(2) },
                            onOpenReminders = { onSelectSubTab(3) },
                            onOpenPosts = { onSelectSubTab(4) },
                            onPickStartDate = onPickStartDate,
                            onPickEddDate = onPickEddDate
                        )
                    }
                }
                }
            }

            1 -> {
                // Full Do's, Don'ts & Newborn Sunnah Checklist (compact header rendered by Scaffold topBar)
                item(key = "do_dont_filter_chips") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = Spacing.lg, end = Spacing.lg, top = Spacing.md)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        listOf(
                            "DO" to "✓ করণীয়",
                            "DONT" to "✕ বর্জনীয়",
                            "SUNNAH" to "👶 নবজাতক সুন্নাহ"
                        ).forEach { (key, label) ->
                            FilterChip(
                                selected = doDontFilter == key,
                                onClick = { doDontFilter = key },
                                label = { Text(label, style = AppText.bodySmallSemi) }
                            )
                        }
                    }
                }

                val listToShow = when (doDontFilter) {
                    "DONT" -> PregnancyPlannerEngine.pregnancyDosAndDonts.filter { it.category == "DONT" }
                    "SUNNAH" -> PregnancyPlannerEngine.newbornSunnahChecklist
                    else -> PregnancyPlannerEngine.pregnancyDosAndDonts.filter { it.category == "DO" }
                }

                items(listToShow, key = { it.id }) { item ->
                    Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                        PregnancyChecklistRowCard(
                            item = item,
                            isChecked = item.id in completedChecks,
                            isDontItem = item.category == "DONT",
                            onToggle = { onToggleCheck(item.id) }
                        )
                    }
                }
            }

            2 -> {
                // Islamic Pregnancy Duas & Surahs by Trimester (compact header rendered by Scaffold topBar)
                item(key = "dua_trimester_filter") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = Spacing.lg, end = Spacing.lg, top = Spacing.md)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        listOf(
                            0 to "সব দোয়া",
                            1 to "১ম ত্রৈমাসিক",
                            2 to "২য় ত্রৈমাসিক",
                            3 to "৩য় ও প্রসব"
                        ).forEach { (idx, label) ->
                            FilterChip(
                                selected = duaTrimesterFilter == idx,
                                onClick = { duaTrimesterFilter = idx },
                                label = { Text(label, style = AppText.bodySmallSemi) }
                            )
                        }
                    }
                }

                val filteredDuas = when (duaTrimesterFilter) {
                    1 -> PregnancyPlannerEngine.islamicAmalsAndDuas.filter {
                        it.stageTag == "TRIMESTER_1" || it.stageTag == "PRE"
                    }
                    2 -> PregnancyPlannerEngine.islamicAmalsAndDuas.filter {
                        it.stageTag == "TRIMESTER_2"
                    }
                    3 -> PregnancyPlannerEngine.islamicAmalsAndDuas.filter {
                        it.stageTag == "TRIMESTER_3" || it.stageTag == "POST_BIRTH"
                    }
                    else -> PregnancyPlannerEngine.islamicAmalsAndDuas
                }

                items(filteredDuas, key = { it.id }) { amal ->
                    Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                        IslamicPregnancyAmalCard(
                            amal = amal,
                            onSpeakClick = {
                                onSpeakText("${amal.titleBn}। উচ্চারণ: ${amal.pronunciationBn}। অর্থ: ${amal.meaningBn}")
                            }
                        )
                    }
                }
            }

            3 -> {
                // Pregnancy Checkup & Medicine Reminders (compact header rendered by Scaffold topBar)
                item(key = "reminders_intro") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = Spacing.lg, end = Spacing.lg, top = Spacing.md),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🔔 গর্ভকালীন অ্যালার্ম ও চেকআপ",
                            style = AppText.bodyMediumBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        TextButton(onClick = onOpenHabitPlanner) {
                            Text("কাস্টম টাইম", style = AppText.bodySmallBold)
                        }
                    }
                }

                item(key = "pregnancy_notification_settings") {
                    Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                        PregnancyNotificationSettingsSection(
                            settings = notificationSettings,
                            onToggleDailyTip = onToggleDailyTipNotification,
                            onToggleDailyTipTts = onToggleDailyTipTts,
                            onToggleWeek = onToggleWeekNotification,
                            onToggleMedicineEmotional = onToggleMedicineEmotional,
                            onChangeDailyTipTime = onChangeDailyTipTime,
                            onChangeWeekTime = onChangeWeekTime
                        )
                    }
                }

                items(PregnancyPlannerEngine.reminderPresets, key = { it.id }) { preset ->
                    val habit = allHabits.firstOrNull { it.id == preset.id }
                    val currentTime = habit?.anchorTime ?: preset.anchorTime
                    Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                        PregnancyReminderPresetCard(
                            preset = preset,
                            isActive = preset.id in activeHabitIds,
                            currentTime = currentTime,
                            onToggle = { onToggleReminderPreset(preset) },
                            onEditTime = { onEditReminderTime?.invoke(preset, currentTime) }
                        )
                    }
                }
            }

            4 -> {
                // Dedicated Firestore Pregnancy Posts Sub-Page (compact header rendered by Scaffold topBar)
                item(key = "posts_tab_header") {
                    Box(modifier = Modifier.padding(start = Spacing.lg, end = Spacing.lg, top = Spacing.md)) {
                        PregnancyPostsHeaderBar(
                            totalCount = filteredPregnancyPosts.size,
                            isAdminMode = isAdminMode,
                            isRefreshing = isRefreshingPosts,
                            onRefresh = onRefreshPosts,
                            onOpenAdminPostDialog = onOpenAdminPostDialog
                        )
                    }
                }

                item(key = "posts_stage_filter_row") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Spacing.lg)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        listOf(
                            "ALL" to "সব পোস্ট",
                            "PRE" to "🌱 সন্তান নেওয়ার আগে",
                            "POST" to "🤰 গর্ভকালীন ও প্রসব",
                            "MALE" to "👨 পিতৃত্ব গাইড"
                        ).forEach { (key, label) ->
                            FilterChip(
                                selected = postStageFilter == key,
                                onClick = { postStageFilter = key },
                                label = { Text(label, style = AppText.bodySmallSemi) }
                            )
                        }
                    }
                }

                if (isRefreshingPosts && filteredPregnancyPosts.isEmpty()) {
                    items(2, key = { "posts_tab_skeleton_$it" }) {
                        Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                            ArticleCardSkeleton()
                        }
                    }
                } else if (filteredPregnancyPosts.isEmpty()) {
                    item(key = "posts_tab_empty") {
                        Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                            EmptyState(
                                emoji = "📝",
                                title = "কোনো পোস্ট নেই",
                                message = "এই বিভাগে এখনো কোনো পোস্ট যুক্ত করা হয়নি।",
                                action = if (isAdminMode) {
                                    {
                                        PrimaryButton(onClick = onOpenAdminPostDialog) {
                                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("প্রথম পোস্ট প্রকাশ করুন")
                                        }
                                    }
                                } else {
                                    null
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                } else {
                    items(filteredPregnancyPosts, key = { "preg_post_${it.id}" }) { article ->
                        Box(
                            modifier = Modifier
                                .animateItem()
                                .padding(horizontal = Spacing.lg)
                        ) {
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

        if (!(postSubTab == 0 && activeTool == PregnancyToolKeys.WEEKLY_DETAILS)) {
            item(key = "post_disclaimer") {
                Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
                    PregnancyMedicalDisclaimerFooter()
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PostpartumBabyCareStageContent(
    babyAgeStatus: BabyAgeStatus,
    selectedSymptoms: Set<String>,
    quote: PregnancyQuote,
    completedChecks: Set<String>,
    activeHabitIds: Set<String>,
    pregnancyPosts: List<Article>,
    isAdminMode: Boolean,
    isRefreshingPosts: Boolean,
    onEditDeliveryDate: () -> Unit,
    onToggleSymptom: (String) -> Unit,
    onNextQuote: () -> Unit,
    isSpeaking: Boolean = false,
    onSpeakText: (String) -> Unit,
    onToggleCheck: (String) -> Unit,
    onToggleReminderPreset: (PregnancyReminderPreset) -> Unit,
    onReturnToPregnancy: () -> Unit,
    onRefreshPosts: () -> Unit,
    onArticleClick: (Int) -> Unit,
    onBookmarkToggle: (Int, Boolean) -> Unit,
    onReactionClick: (Article) -> Unit,
    onVerifyClick: (Article) -> Unit,
    onPinToggle: (Article) -> Unit,
    onDeleteClick: (Article) -> Unit,
        onOpenAdminPostDialog: () -> Unit,
    postpartumSubTab: Int = 0,
    onSelectPostpartumSubTab: (Int) -> Unit = {},
    modifier: Modifier = Modifier

) {
    var babyCareCategoryFilter by remember { mutableStateOf("ALL") }

    val filteredBabyCareItems = remember(babyCareCategoryFilter) {
        if (babyCareCategoryFilter == "ALL") {
            PregnancyPlannerEngine.postpartumBabyCareCatalog
        } else {
            PregnancyPlannerEngine.postpartumBabyCareCatalog.filter { it.category == babyCareCategoryFilter }
        }
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = Spacing.huge, top = Spacing.lg, start = Spacing.lg, end = Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        // 7. Sub-Tabs: 👶 শিশুর যত্ন | 🌸 মায়ের সুস্থতা | 🤝 বাবার ভূমিকা | 🚨 বিপদচিহ্ন | 🤲 সুন্নাহ | 📝 পোস্ট
        stickyHeader(key = "postpartum_sub_tabs") {
            Surface(color = MaterialTheme.colorScheme.background) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Spacing.xs)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                listOf(
                    0 to "👶 শিশুর যত্ন",
                    1 to "🌸 মায়ের সুস্থতা",
                    2 to "🤝 বাবার ভূমিকা",
                    3 to "🚨 বিপদচিহ্ন",
                    4 to "🤲 সুন্নাহ",
                    5 to "📝 পোস্ট (${HabitScheduleCalculator.toBengaliDigits(pregnancyPosts.size.toString())})"
                ).forEach { (idx, label) ->
                    FilterChip(
                        selected = postpartumSubTab == idx,
                        onClick = { onSelectPostpartumSubTab(idx) },
                        label = {
                            Text(
                                style = if (postpartumSubTab == idx) AppText.bodySmallBold else AppText.labelMedium,
                                text = label
                            )
                        }
                    )
                }
            }
            }
        }

        when (postpartumSubTab) {
            0 -> {
                // Newborn Baby Care Guidelines
                item(key = "baby_care_categories") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        listOf(
                            "ALL" to "সব টিপস",
                            "BREASTFEEDING" to "🍼 শালদুধ ও বুকের দুধ",
                            "CORD_CARE" to "🌿 নাভি ও ত্বক",
                            "MASSAGE" to "🧴 তেল মালিশ",
                            "SLEEP_ROUTINE" to "😴 ঘুমের রুটিন",
                            "COLIC_GAS" to "💨 পেট ফাঁপা ও গ্যাস",
                            "BURPING" to "🫧 ঢেকুর তোলানো",
                            "DEVELOPMENT" to "🎯 মাইলফলক"
                        ).forEach { (catKey, catLabel) ->
                            FilterChip(
                                selected = babyCareCategoryFilter == catKey,
                                onClick = { babyCareCategoryFilter = catKey },
                                label = { Text(catLabel, style = AppText.labelSmallSemi) }
                            )
                        }
                    }
                }

                items(filteredBabyCareItems, key = { "baby_care_${it.id}" }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = CompactCardShape,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f).solidOverSurface()
                        ),
                        border = appBorder(MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Spacing.lg),
                            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(item.emoji, style = AppText.headlineMedium)
                                    Text(
                                        text = item.titleBn,
                                        style = AppText.bodyMediumBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = { onSpeakText("${item.titleBn}। ${item.detailBn}। টিপস: ${item.highlightBn}") },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = "শুনুন", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(
                                text = item.detailBn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                                shape = ControlShape
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = Spacing.md, vertical = Spacing.xs),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("💡", style = AppText.bodySmall)
                                    Text(
                                        style = AppText.labelSmall,
                                        text = item.highlightBn,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // Postpartum Mother Care & Galactagogues
                item(key = "mother_care_header") {
                    Text(
                        text = "🌸 প্রসব পরবর্তী মায়ের পুনরুদ্ধার ও দুগ্ধ বৃদ্ধিকারী পথ্য",
                        style = AppText.bodyMediumBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                items(PregnancyPlannerEngine.postpartumMotherCareCatalog, key = { "mother_care_${it.id}" }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = CompactCardShape,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f).solidOverSurface()
                        ),
                        border = appBorder(MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Spacing.lg),
                            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(item.emoji, style = AppText.headlineMedium)
                                    Text(
                                        text = item.titleBn,
                                        style = AppText.bodyMediumBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = { onSpeakText("${item.titleBn}। ${item.detailBn}। নির্দেশিকা: ${item.highlightBn}") },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = "শুনুন", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(
                                text = item.detailBn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                shape = ControlShape
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = Spacing.md, vertical = Spacing.xs),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("🌿", style = AppText.bodySmall)
                                    Text(
                                        style = AppText.labelSmall,
                                        text = item.highlightBn,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                item(key = "postpartum_father_tab") {
                    HusbandsCornerCard(stageTag = "POSTPARTUM", onSpeakTip = onSpeakText)
                }
            }

            3 -> {
                item(key = "postpartum_redflag_tab") {
                    SafetyAndRedFlagsCard(stageTag = "POSTPARTUM", onSpeakWarning = onSpeakText)
                }
            }

            4 -> {
                items(PregnancyPlannerEngine.newbornSunnahChecklist, key = { "sunnah_${it.id}" }) { item ->
                    PregnancyChecklistRowCard(
                        item = item,
                        isChecked = item.id in completedChecks,
                        isDontItem = false,
                        onToggle = { onToggleCheck(item.id) }
                    )
                }
            }

            5 -> {
                item(key = "postpartum_posts_header") {
                    PregnancyPostsHeaderBar(
                        totalCount = pregnancyPosts.size,
                        isAdminMode = isAdminMode,
                        isRefreshing = isRefreshingPosts,
                        onRefresh = onRefreshPosts,
                        onOpenAdminPostDialog = onOpenAdminPostDialog
                    )
                }

                if (isRefreshingPosts && pregnancyPosts.isEmpty()) {
                    items(2, key = { "postpartum_post_skeleton_$it" }) {
                        ArticleCardSkeleton()
                    }
                } else if (pregnancyPosts.isEmpty()) {
                    item(key = "empty_postpartum_posts") {
                        EmptyState(
                            emoji = "📝",
                            title = "কোনো পোস্ট নেই",
                            message = "এই বিভাগে এখনো কোনো পোস্ট যুক্ত করা হয়নি।",
                            action = if (isAdminMode) {
                                {
                                    PrimaryButton(onClick = onOpenAdminPostDialog) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("প্রথম পোস্ট প্রকাশ করুন")
                                    }
                                }
                            } else {
                                null
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    items(pregnancyPosts, key = { "postpartum_post_${it.id}" }) { article ->
                        Box(modifier = Modifier.animateItem()) {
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

        // 5. Physical Symptoms Advice Card
        item(key = "postpartum_symptoms_card") {
            SymptomAdviceSectionCard(
                selectedSymptoms = selectedSymptoms,
                onToggleSymptom = onToggleSymptom,
                onSpeakAdvice = onSpeakText
            )
        }

        // 6. Emotional / Quranic Quote Card
        item(key = "postpartum_quote_card") {
            PregnancyQuoteCard(
                quote = quote,
                isSpeaking = isSpeaking,
                onNextQuote = onNextQuote,
                onSpeakQuote = { onSpeakText(quote.quoteBn) }
            )
        }

        // 1. Postpartum & Baby Age Hero Card
        item(key = "postpartum_hero") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("postpartum_hero_card"),
                shape = CardShape,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.38f).solidOverSurface()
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                    ) {
                        val genderLabelBn = when (babyAgeStatus.babyGender) {
                            UserPreferencesManager.BABY_GENDER_BOY -> "👦 পুত্র সন্তান"
                            UserPreferencesManager.BABY_GENDER_GIRL -> "👧 কন্যা সন্তান"
                            else -> "👶 রাজপুত্র/রাজকন্যা"
                        }
                        val deliveryTypeLabelBn = if (babyAgeStatus.deliveryType == UserPreferencesManager.DELIVERY_TYPE_C_SECTION) {
                            "🩺 সি-সেকশন (অস্ত্রোপচার)"
                        } else {
                            "🌿 স্বাভাবিক প্রসব (নরমাল)"
                        }
                        val genderEmoji = when (babyAgeStatus.babyGender) {
                            UserPreferencesManager.BABY_GENDER_GIRL -> "👧"
                            UserPreferencesManager.BABY_GENDER_BOY -> "👦"
                            else -> "👶"
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    style = AppText.displayMedium,
                                    text = genderEmoji
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                    shape = PillShape
                                ) {
                                    Text(
                                        style = AppText.labelSmallBold,
                                        text = "প্রসব পরবর্তী মোড",
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                                    )
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    shape = PillShape
                                ) {
                                    Text(
                                        style = AppText.labelSmallBold,
                                        text = genderLabelBn,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "বাবুর বয়স: ${babyAgeStatus.ageDisplayBn}",
                                style = AppText.titleMediumBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                style = AppText.labelSmall,
                                text = "প্রসব পদ্ধতি: $deliveryTypeLabelBn",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onEditDeliveryDate,
                            shape = ControlShape,
                            contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.xs)
                        ) {
                            Icon(Icons.Default.EditCalendar, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("প্রসবের তারিখ পরিবর্তন", style = AppText.labelSmallBold)
                        }

                        TextButton(
                            onClick = onReturnToPregnancy,
                            contentPadding = PaddingValues(horizontal = Spacing.sm, vertical = Spacing.xs)
                        ) {
                            Text(
                                style = AppText.labelSmall,
                                text = "গর্ভকালীন মোডে ফিরুন",
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // 2. Instant Home Remedies (matching symptoms)
        item(key = "postpartum_instant_remedies") {
            InstantHomeRemediesCard(
                selectedSymptoms = selectedSymptoms,
                onSpeakRemedy = onSpeakText
            )
        }

        // 3. Husband's Corner (Postpartum Mother & Baby Support)
        item(key = "postpartum_husband_corner") {
            HusbandsCornerCard(
                stageTag = "POSTPARTUM",
                onSpeakTip = onSpeakText
            )
        }

        // 4. Safety & Red-Flag Box
        item(key = "postpartum_safety_warnings") {
            SafetyAndRedFlagsCard(
                stageTag = "POSTPARTUM",
                onSpeakWarning = onSpeakText
            )
        }

        item(key = "postpartum_disclaimer") {
            PregnancyMedicalDisclaimerFooter()
        }
    }
}

@Composable
private fun PeriodStartEndUpdateDialog(
    initialStartMillis: Long,
    initialEndMillis: Long,
    onDismiss: () -> Unit,
    onSave: (Long, Long) -> Unit
) {
    val context = LocalContext.current
    val todayStart = remember { HabitDateAndReportEngine.startOfDayMillis(System.currentTimeMillis()) }
    // No default dates: start empty unless editing an existing saved date.
    var startMillis by remember {
        mutableLongStateOf(if (initialStartMillis > 0L) initialStartMillis else 0L)
    }
    var endMillis by remember {
        mutableLongStateOf(initialEndMillis)
    }

    val startDateError: String? = when {
        startMillis > 0L && startMillis > todayStart -> "ভবিষ্যতের তারিখ বাছাই করা যাবে না। আজ বা আগের তারিখ বাছাই করুন।"
        else -> null
    }
    val endDateError: String? = when {
        endMillis <= 0L -> null
        startMillis <= 0L -> "আগে মাসিক শুরুর তারিখ বাছাই করুন।"
        endMillis < startMillis -> "মাসিক শেষের তারিখ শুরুর তারিখের আগে হতে পারে না।"
        endMillis > todayStart -> "ভবিষ্যতের তারিখ বাছাই করা যাবে না।"
        else -> null
    }
    val canSave = startMillis > 0L && startDateError == null && endDateError == null

    val durationDays = remember(startMillis, endMillis) {
        if (startMillis > 0L && endMillis >= startMillis) {
            ((endMillis - startMillis) / (1000L * 60 * 60 * 24)).toInt() + 1
        } else {
            0
        }
    }

    val openStartDatePicker = {
        val cal = Calendar.getInstance().apply {
            if (startMillis > 0L) timeInMillis = startMillis
        }
        val dialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                startMillis = Calendar.getInstance().apply {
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

    val openEndDatePicker = {
        val cal = Calendar.getInstance().apply {
            when {
                endMillis > 0L -> timeInMillis = endMillis
                startMillis > 0L -> timeInMillis = startMillis
            }
        }
        val dialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                endMillis = Calendar.getInstance().apply {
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

    AppDialog(
        onDismissRequest = onDismiss,
        title = "🩸 নতুন মাসিক শুরু ও শেষ আপডেট",
        icon = { Text("🩸", style = AppText.headlineLarge) },
        confirmButton = {
            PrimaryButton(
                onClick = { if (canSave) onSave(startMillis, endMillis) },
                enabled = canSave
            ) {
                Text("সংরক্ষণ করুন")
            }
        },
        dismissButton = {
            SecondaryButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    ) {
Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Text(
                    text = "মাসিক শুরুর তারিখ এবং শেষ হওয়ার তারিখ নির্বাচন করুন। এতে আপনার পরবর্তী সম্ভাব্য তারিখ ও উর্বর দিন স্বয়ংক্রিয়ভাবে হিসাব হবে।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedCard(
                    onClick = openStartDatePicker,
                    modifier = Modifier.fillMaxWidth(),
                    shape = ButtonShape
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("মাসিক শুরুর তারিখ (LMP)", style = AppText.labelSmallSemi, color = MaterialTheme.colorScheme.primary)
                            Text(
                                style = if (startMillis > 0L) AppText.bodySmallBold else AppText.bodySmall,
                                text = if (startMillis > 0L) HabitDateAndReportEngine.formatFullDateBn(startMillis) else "তারিখ বাছাই করুন",
                                color = if (startMillis > 0L) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }

                if (startDateError != null) {
                    Text(
                        text = "⚠️ $startDateError",
                        style = AppText.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                OutlinedCard(
                    onClick = openEndDatePicker,
                    modifier = Modifier.fillMaxWidth(),
                    shape = ButtonShape
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("মাসিক শেষ হওয়ার তারিখ (ঐচ্ছিক)", style = AppText.labelSmallSemi, color = MaterialTheme.colorScheme.primary)
                            Text(
                                style = if (endMillis > 0L) AppText.bodySmallBold else AppText.bodySmall,
                                text = if (endMillis > 0L) HabitDateAndReportEngine.formatFullDateBn(endMillis) else "তারিখ বাছাই করুন (ঐচ্ছিক)",
                                color = if (endMillis > 0L) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Default.EventAvailable, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }

                if (endDateError != null) {
                    Text(
                        text = "⚠️ $endDateError",
                        style = AppText.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (!canSave) {
                    Text(
                        text = startDateError ?: endDateError ?: "সংরক্ষণ করতে আগে মাসিক শুরুর তারিখ বাছাই করুন।",
                        style = AppText.bodySmallSemi,
                        color = if (startDateError != null || endDateError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (durationDays > 0 && endDateError == null) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = ControlShape
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Spacing.md, vertical = Spacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                        ) {
                            Text("⏱️", style = AppText.bodyMedium)
                            Text(
                                style = AppText.bodySmallBold,
                                text = "স্থায়িত্বকাল: ${HabitScheduleCalculator.toBengaliDigits(durationDays.toString())} দিন",
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (durationDays < 3) {
                        Text(
                            style = AppText.labelSmall,
                            text = "💡 স্থায়িত্বকাল ৩ দিনের কম হলে পর্যাপ্ত পুষ্টিকর খাবার ও বিশ্রাম নিশ্চিত করুন।",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else if (durationDays > 7) {
                        Text(
                            style = AppText.labelSmall,
                            text = "⚠️ স্থায়িত্বকাল ৭ দিনের বেশি হলে রক্তক্ষরণ নিয়ন্ত্রণে চিকিৎসকের পরামর্শ নেওয়া উত্তম।",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
    }
}

@Composable
private fun DeliveryConfirmationDialog(
    initialDeliveryMillis: Long,
    initialDeliveryType: String,
    initialBabyGender: String,
    onDismiss: () -> Unit,
    onConfirm: (Long, String, String) -> Unit,
    onSnooze: () -> Unit
) {
    val context = LocalContext.current
    val todayStart = remember { HabitDateAndReportEngine.startOfDayMillis(System.currentTimeMillis()) }
    // No default dates: delivery date starts empty unless editing an existing saved date.
    var deliveryDateMillis by remember {
        mutableLongStateOf(if (initialDeliveryMillis > 0L) initialDeliveryMillis else 0L)
    }
    val deliveryDateError: String? = when {
        deliveryDateMillis > todayStart -> "জন্মের তারিখ ভবিষ্যতে হতে পারে না। আজ বা আগের তারিখ বাছাই করুন।"
        else -> null
    }
    val canConfirm = deliveryDateMillis > 0L && deliveryDateError == null
    var deliveryType by remember {
        mutableStateOf(if (initialDeliveryType.isNotBlank()) initialDeliveryType else UserPreferencesManager.DELIVERY_TYPE_NORMAL)
    }
    var babyGender by remember {
        mutableStateOf(if (initialBabyGender.isNotBlank()) initialBabyGender else UserPreferencesManager.BABY_GENDER_UNSPECIFIED)
    }

    val openDatePicker = {
        val cal = Calendar.getInstance().apply {
            if (deliveryDateMillis > 0L) timeInMillis = deliveryDateMillis
        }
        val dialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val picked = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                deliveryDateMillis = picked
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        dialog.datePicker.maxDate = System.currentTimeMillis()
        dialog.show()
    }

    AppDialog(
        onDismissRequest = onDismiss,
        title = "👶 মা ও নবজাতক তথ্য হালনাগাদ",
        icon = { Text("👶", style = AppText.headlineLarge) },
        confirmButton = {
            PrimaryButton(
                onClick = { if (canConfirm) onConfirm(deliveryDateMillis, deliveryType, babyGender) },
                enabled = canConfirm
            ) {
                Text("নিশ্চিত করুন 👶")
            }
        },
        dismissButton = {
            SecondaryButton(onClick = onSnooze) {
                Text("এখনও হয়নি (পরে মনে করিয়ে দিন)")
            }
        }
    ) {
Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Text(
                    text = "আলহামদুলিল্লাহ! আপনার বাবু পৃথিবীতে এসেছে? তথ্যগুলো নিশ্চিত করুন:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedCard(
                    onClick = openDatePicker,
                    modifier = Modifier.fillMaxWidth(),
                    shape = ButtonShape
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("বাচ্চা জন্মের তারিখ", style = AppText.labelSmallSemi, color = MaterialTheme.colorScheme.primary)
                            Text(
                                style = if (deliveryDateMillis > 0L) AppText.bodySmallBold else AppText.bodySmall,
                                text = if (deliveryDateMillis > 0L) HabitDateAndReportEngine.formatFullDateBn(deliveryDateMillis) else "তারিখ বাছাই করুন",
                                color = if (deliveryDateMillis > 0L) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }

                if (deliveryDateError != null) {
                    Text(
                        text = "⚠️ $deliveryDateError",
                        style = AppText.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (!canConfirm) {
                    Text(
                        text = deliveryDateError ?: "নিশ্চিত করতে আগে জন্মের তারিখ বাছাই করুন।",
                        style = AppText.bodySmallSemi,
                        color = if (deliveryDateError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }


                Text("প্রসবের ধরন:", style = AppText.bodySmallBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    FilterChip(
                        selected = deliveryType == UserPreferencesManager.DELIVERY_TYPE_NORMAL,
                        onClick = { deliveryType = UserPreferencesManager.DELIVERY_TYPE_NORMAL },
                        label = { Text("🌿 নরমাল প্রসব", style = AppText.labelSmallSemi) }
                    )
                    FilterChip(
                        selected = deliveryType == UserPreferencesManager.DELIVERY_TYPE_C_SECTION,
                        onClick = { deliveryType = UserPreferencesManager.DELIVERY_TYPE_C_SECTION },
                        label = { Text("🩺 সি-সেকশন", style = AppText.labelSmallSemi) }
                    )
                }

                Text("সন্তানের লিঙ্গ:", style = AppText.bodySmallBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    FilterChip(
                        selected = babyGender == UserPreferencesManager.BABY_GENDER_BOY,
                        onClick = { babyGender = UserPreferencesManager.BABY_GENDER_BOY },
                        label = { Text("👦 পুত্র সন্তান", style = AppText.labelSmallSemi) }
                    )
                    FilterChip(
                        selected = babyGender == UserPreferencesManager.BABY_GENDER_GIRL,
                        onClick = { babyGender = UserPreferencesManager.BABY_GENDER_GIRL },
                        label = { Text("👧 কন্যা সন্তান", style = AppText.labelSmallSemi) }
                    )
                    FilterChip(
                        selected = babyGender == UserPreferencesManager.BABY_GENDER_UNSPECIFIED,
                        onClick = { babyGender = UserPreferencesManager.BABY_GENDER_UNSPECIFIED },
                        label = { Text("👶 নির্দিষ্ট নয়", style = AppText.labelSmallSemi) }
                    )
                }
            }
    }
}

@Composable
private fun InstantHomeRemediesCard(
    selectedSymptoms: Set<String>,
    onSpeakRemedy: (String) -> Unit
) {
    val matchingRemedies = remember(selectedSymptoms) {
        if (selectedSymptoms.isEmpty() || selectedSymptoms.contains("স্বাভাবিক")) {
            emptyList()
        } else {
            PregnancyPlannerEngine.instantHomeRemediesCatalog.filter { remedy ->
                remedy.symptomId in selectedSymptoms
            }
        }
    }

    if (matchingRemedies.isEmpty()) return

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f).solidOverSurface()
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Text("🌿", style = AppText.headlineMedium)
                Column {
                    Text(
                        text = "তাৎক্ষণিক ঘরোয়া ও প্রাকৃতিক সমাধান",
                        style = AppText.bodyMediumBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        style = AppText.labelSmall,
                        text = "আপনার নির্বাচিত উপসর্গের জন্য প্রাকৃতিক নিরাময় গাইড",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            matchingRemedies.forEach { remedy ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = ButtonShape,
                    border = appBorder(MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.md),
                        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(remedy.emoji, style = AppText.titleLarge)
                                Text(
                                    text = remedy.titleBn,
                                    style = AppText.bodyMediumBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = { onSpeakRemedy("${remedy.titleBn}। ${remedy.remedyListBn.joinToString("। ")}। সতর্কতা: ${remedy.cautionBn}") },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.Default.VolumeUp,
                                    contentDescription = "শুনুন",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        remedy.remedyListBn.forEach { itemText ->
                            Text(
                                text = "• $itemText",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
                            shape = BadgeShape
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("⚠️", style = AppText.labelSmall)
                                Text(
                                    style = AppText.labelSmall,
                                    text = remedy.cautionBn,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HusbandsCornerCard(
    stageTag: String,
    onSpeakTip: (String) -> Unit
) {
    val tips = remember(stageTag) {
        PregnancyPlannerEngine.stageFatherTipsCatalog.filter { it.stage == stageTag || it.stage == "ALL" }
    }

    if (tips.isEmpty()) return

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.32f).solidOverSurface()
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = appBorder(MaterialTheme.colorScheme.secondary.copy(alpha = 0.38f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Text("🤝", style = AppText.headlineMedium)
                Column {
                    Text(
                        text = "জীবনসঙ্গীর সহযোগিতা (স্বামীর করণীয়)",
                        style = AppText.bodyMediumBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        style = AppText.labelSmall,
                        text = "সহানুভূতিশীল সান্নিধ্য ও প্রত্যক্ষ সহায়তা মা ও অনাগত শিশুর পরম শক্তি",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            tips.forEach { tip ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = ButtonShape,
                    border = appBorder(MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                    ) {
                        Text(tip.emoji, style = AppText.headlineLarge)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tip.titleBn,
                                style = AppText.bodyMediumBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tip.detailBn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (tip.actionBn.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    style = AppText.labelSmallSemi,
                                    text = "👉 ${tip.actionBn}",
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        IconButton(
                            onClick = { onSpeakTip("${tip.titleBn}। ${tip.detailBn}। ${tip.actionBn}") },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                Icons.Default.VolumeUp,
                                contentDescription = "শুনুন",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SafetyAndRedFlagsCard(
    stageTag: String,
    onSpeakWarning: (String) -> Unit
) {
    val warnings = remember(stageTag) {
        PregnancyPlannerEngine.stageSafetyWarningsCatalog.filter { it.stage == stageTag || it.stage == "ALL" }
    }

    if (warnings.isEmpty()) return

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f).solidOverSurface()
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = appBorder(MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Text("🚨", style = AppText.headlineMedium)
                Column {
                    Text(
                        text = "সতর্কতা ও জরুরি বিপদচিহ্ন",
                        style = AppText.bodyMediumBold,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        style = AppText.labelSmall,
                        text = "নিচের লক্ষণগুলো দেখা দিলে অবহেলা না করে দ্রুত চিকিৎসকের পরামর্শ নিন",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            warnings.forEach { item ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = ButtonShape,
                    border = appBorder(MaterialTheme.colorScheme.error.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.md),
                        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(item.emoji, style = AppText.titleLarge)
                                Surface(
                                    color = if (item.isRedFlag) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                                    shape = BadgeShape
                                ) {
                                    Text(
                                        style = AppText.labelSmallBold,
                                        text = if (item.isRedFlag) "জরুরি বিপদচিহ্ন" else "বর্জনীয়",
                                        color = if (item.isRedFlag) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = Spacing.xs, vertical = Spacing.xs)
                                    )
                                }
                                Text(
                                    text = item.titleBn,
                                    style = AppText.bodyMediumBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(
                                onClick = { onSpeakWarning("${item.titleBn}। ${item.detailBn}") },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.Default.VolumeUp,
                                    contentDescription = "শুনুন",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Text(
                            text = item.detailBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun PregnancyPostsHeaderBar(
    totalCount: Int,
    isAdminMode: Boolean,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onOpenAdminPostDialog: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f).solidOverSurface()
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.38f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg, vertical = Spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "📝 মাতৃত্ব ও প্রেগন্যান্সি পোস্ট (${HabitScheduleCalculator.toBengaliDigits(totalCount.toString())}টি)",
                    style = AppText.bodyMediumBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (isAdminMode) {
                        "🔓 অ্যাডমিন মোড চালু • নতুন পোস্ট সরাসরি Firestore-এ যুক্ত করুন"
                    } else {
                        "☁️ Firestore-সিঙ্কড যাচাইকৃত পোস্ট (শুধুমাত্র অ্যাডমিন পোস্ট করতে পারবেন)"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                FilledTonalIconButton(
                    onClick = onRefresh,
                    enabled = !isRefreshing,
                    modifier = Modifier.size(48.dp)
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            Icons.Default.Sync,
                            contentDescription = "Firestore সিঙ্ক",
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                if (isAdminMode) {
                    Button(
                        onClick = onOpenAdminPostDialog,
                        shape = ControlShape,
                        contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.xs)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("পোস্ট", style = AppText.bodySmallBold)
                    }
                }
            }
        }
    }
}

/**
 * Admin-Only Dialog to create & publish a new Pregnancy post directly to Firestore.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PregnancyAdminPostDialog(
    defaultStageTag: String,
    onDismiss: () -> Unit,
    onSubmit: (
        title: String,
        content: String,
        medicines: String,
        stageTag: String,
        photoUrl: String,
        source: String,
        isPinned: Boolean
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var medicines by remember { mutableStateOf("") }
    var source by remember { mutableStateOf("") }
    var photoUrl by remember { mutableStateOf("") }
    var selectedStageTag by remember { mutableStateOf(defaultStageTag) }
    var isPinned by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    val stageOptions = listOf(
        PregnancyPlannerViewModel.CAT_PRE_CONCEPTION to "🌱 সন্তান নেওয়ার আগে",
        PregnancyPlannerViewModel.CAT_POST_CONCEPTION to "🤰 গর্ভকালীন ও প্রসব",
        PregnancyPlannerViewModel.CAT_MALE_FATHERHOOD to "👨 পুরুষ ও পিতৃত্ব গাইড",
        PregnancyPlannerViewModel.CAT_PREGNANCY_ROOT to "🌸 সকল পর্যায়ে"
    )

    AppDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = "🤰 প্রেগন্যান্সি পোস্ট যোগ করুন (অ্যাডমিন)",
        icon = { Text("🤰", style = AppText.headlineLarge) },
        confirmButton = {
            PrimaryButton(
                onClick = {
                    isSubmitting = true
                    onSubmit(title, content, medicines, selectedStageTag, photoUrl, source, isPinned)
                },
                enabled = title.isNotBlank() && content.isNotBlank() && !isSubmitting
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(Spacing.sm))
                    Text("আপলোড হচ্ছে...")
                } else {
                    Icon(Icons.Default.CloudUpload, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(Spacing.sm))
                    Text("প্রকাশ করুন")
                }
            }
        },
        dismissButton = {
            SecondaryButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("বাতিল")
            }
        }
    ) {
        Text(
            "শুধুমাত্র অ্যাডমিন • সরাসরি Firestore-এ পাবলিশ হবে",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {

                        Text(
                            "কোন পর্যায়ের জন্য পোস্টটি প্রযোজ্য?",
                            style = AppText.bodySmallSemi
                        )
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                        ) {
                            stageOptions.forEach { (tag, label) ->
                                FilterChip(
                                    selected = selectedStageTag == tag,
                                    onClick = { selectedStageTag = tag },
                                    label = { Text(label, style = AppText.bodySmall) }
                                )
                            }
                        }


                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("শিরোনাম *") },
                            placeholder = { Text("যেমন: গর্ভকালীন প্রথম ৩ মাসে খাবার ও সতর্কতা") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = ButtonShape,
                            singleLine = true
                        )


                        OutlinedTextField(
                            value = content,
                            onValueChange = { content = it },
                            label = { Text("বিস্তারিত বিবরণ ও পরামর্শ *") },
                            placeholder = { Text("গর্ভবতী মা বা দম্পতির করণীয়, পুষ্টি ও সমাধান বিস্তারিত লিখুন...") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = ButtonShape,
                            minLines = 4,
                            maxLines = 9
                        )


                        OutlinedTextField(
                            value = medicines,
                            onValueChange = { medicines = it },
                            label = { Text("পুষ্টিকর খাবার / ভেষজ উপাদান (ঐচ্ছিক)") },
                            placeholder = { Text("কমা দিয়ে লিখুন, যেমন: খেজুর, দুধ, ডালিম, ফলিক অ্যাসিড") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = ButtonShape,
                            singleLine = true
                        )


                        OutlinedTextField(
                            value = source,
                            onValueChange = { source = it },
                            label = { Text("📚 তথ্যসূত্র / সোর্স (ঐচ্ছিক)") },
                            placeholder = { Text("যেমন: স্ত্রীরোগ বিশেষজ্ঞ / বিশ্ব স্বাস্থ্য সংস্থা / কুরআন-হাদিস") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = ButtonShape,
                            singleLine = true
                        )


                        OutlinedTextField(
                            value = photoUrl,
                            onValueChange = { photoUrl = it },
                            label = { Text("🖼️ কভার ফটো CDN লিংক (ঐচ্ছিক)") },
                            placeholder = { Text("https://example.com/pregnancy-care.jpg") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = ButtonShape,
                            singleLine = true
                        )


                        Card(
                            shape = ButtonShape,
                            border = appBorder(MaterialTheme.colorScheme.outlineVariant),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Spacing.lg, vertical = Spacing.md),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("📌 সবার উপরে পিন করে রাখুন", style = AppText.titleLarge)
                                    Text(
                                        "পিন করলে প্রেগন্যান্সি মডিউলে সবার উপরে দেখাবে",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(checked = isPinned, onCheckedChange = { isPinned = it })
                            }
                        }

        }
    }
}

/**
 * Interactive Symptom Report & Instant Personalized Care Advice Card.
 */
@Composable
private fun SymptomAdviceSectionCard(
    selectedSymptoms: Set<String>,
    onToggleSymptom: (String) -> Unit,
    onSpeakAdvice: (String) -> Unit
) {
    val activeSymptomObjects = remember(selectedSymptoms) {
        val matched = PregnancyPlannerEngine.symptomOptions.filter { it.id in selectedSymptoms }
        matched.ifEmpty { listOf(PregnancyPlannerEngine.symptomOptions.first()) }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("symptom_advice_card"),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.26f).solidOverSurface()
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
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
                Text(
                    text = "🩺 আজ আপনার শারীরিক অনুভূতি কেমন?",
                    style = AppText.bodyMediumBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                val firstAdvice = activeSymptomObjects.first()
                FilledTonalIconButton(
                    onClick = {
                        onSpeakAdvice("${firstAdvice.adviceTitleBn}। ${firstAdvice.adviceDetailBn}")
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Default.VolumeUp,
                        contentDescription = "শুনুন",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                PregnancyPlannerEngine.symptomOptions.forEach { sym ->
                    val isSelected = sym.id in selectedSymptoms
                    FilterChip(
                        selected = isSelected,
                        onClick = { onToggleSymptom(sym.id) },
                        label = {
                            Text(
                                style = if (isSelected) AppText.labelSmallBold else AppText.labelSmall,
                                text = "${sym.emoji} ${sym.labelBn}"
                            )
                        }
                    )
                }
            }

            activeSymptomObjects.forEach { sym ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = ButtonShape,
                    border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(Spacing.md),
                        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        Text(
                            text = "${sym.emoji} ${sym.adviceTitleBn}",
                            style = AppText.bodyMediumBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = sym.adviceDetailBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Hero Card displaying:
 * - Animated Progress Ring (% & week/40)
 * - আজ কত দিন হলো (Elapsed Days & Weeks+Days)
 * - সম্ভাব্য ডেলিভারির তারিখ (EDD) & কত দিন বাকি (Remaining Days)
 * - Buttons to set মাসিকের তারিখ or ডেলিভারি তারিখ
 */
@Composable
private fun PregnancySectionTitle(text: String) {
    Text(
        text = text,
        style = AppText.titleMediumBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = Spacing.xs)
    )
}

@Composable
private fun TodayActionsSectionCard(
    status: PregnancyTimelineStatus,
    completedChecks: Set<String>,
    onToggleCheck: (String) -> Unit
) {
    val actionItems = remember(status.trimester, completedChecks) {
        PregnancyPlannerEngine.pregnancyDosAndDonts
            .filter { it.category == "DO" && (it.trimester == 0 || it.trimester <= status.trimester) }
            .filter { it.id !in completedChecks }
            .take(4)
    }
    val deliveryReminderDue = status.remainingDays in 0..30 && !status.isFullTerm

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("today_actions_card"),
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
                text = "✅ আজকের করণীয়",
                style = AppText.titleMediumBold,
                color = MaterialTheme.colorScheme.primary
            )

            if (actionItems.isEmpty() && !deliveryReminderDue && !status.isFullTerm) {
                Text(
                    text = "আজকের সব করণীয় সম্পন্ন আছে। ✨",
                    style = AppText.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = Spacing.sm)
                )
            } else {
                if (status.isFullTerm) {
                    TodayActionRow(
                        emoji = "🎉",
                        title = "পূর্ণ গর্ভকালীন মেয়াদ (৩৭+ সপ্তাহ) — প্রসবের প্রস্তুতি নিন",
                        subtitle = "বাবু জন্ম নিলে হিরো কার্ড থেকে নিশ্চিত করুন।",
                        onClick = null
                    )
                } else if (deliveryReminderDue) {
                    TodayActionRow(
                        emoji = "🎯",
                        title = "সম্ভাব্য ডেলিভারি: ${status.eddDateFormattedBn}",
                        subtitle = "${HabitScheduleCalculator.toBengaliDigits(status.remainingDays.toString())} দিন বাকি",
                        onClick = null
                    )
                }
                actionItems.forEach { item ->
                    TodayActionRow(
                        emoji = when (item.id) {
                            "do_supplements" -> "💊"
                            "do_hydration" -> "💧"
                            "do_left_side_sleep" -> "😴"
                            "do_quran_adhkar" -> "🤲"
                            "do_protein_dates" -> "🍲"
                            "do_kick_count" -> "👣"
                            else -> "✅"
                        },
                        title = item.titleBn,
                        subtitle = item.subtitleBn,
                        onClick = { onToggleCheck(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TodayActionRow(
    emoji: String,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)?
) {
    val rowModifier = if (onClick != null) {
        Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    } else {
        Modifier.fillMaxWidth()
    }
    Row(
        modifier = rowModifier.heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
            shape = CircleShape,
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(emoji, style = AppText.bodyMedium)
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            Text(
                text = title,
                style = AppText.bodySmallBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = AppText.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (onClick != null) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "সম্পন্ন করুন",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private data class UpcomingDateRow(
    val emoji: String,
    val title: String,
    val dateBn: String,
    val noteBn: String
)

@Composable
private fun UpcomingDatesSectionCard(status: PregnancyTimelineStatus) {
    val upcoming = remember(status.startMillis, status.eddMillis, status.trimester, status.remainingDays) {
        val today = HabitDateAndReportEngine.startOfDayMillis(System.currentTimeMillis())
        val rows = mutableListOf<UpcomingDateRow>()
        rows.add(
            UpcomingDateRow(
                emoji = "🎯",
                title = "সম্ভাব্য ডেলিভারি তারিখ (EDD)",
                dateBn = status.eddDateFormattedBn,
                noteBn = if (status.remainingDays > 0) {
                    "${HabitScheduleCalculator.toBengaliDigits(status.remainingDays.toString())} দিন বাকি"
                } else {
                    "মেয়াদ অতিক্রম করেছে"
                }
            )
        )
        val fullTermDate = HabitDateAndReportEngine.addDays(status.startMillis, 253)
        if (fullTermDate > today) {
            rows.add(
                UpcomingDateRow(
                    emoji = "🗓️",
                    title = "৩৭ সপ্তাহ • পূর্ণ মেয়াদ শুরু",
                    dateBn = HabitDateAndReportEngine.formatFullDateBn(fullTermDate),
                    noteBn = "প্রসবের প্রস্তুতি"
                )
            )
        }
        if (status.trimester < 2) {
            val secondTrimesterDate = HabitDateAndReportEngine.addDays(status.startMillis, 85)
            if (secondTrimesterDate > today) {
                rows.add(
                    UpcomingDateRow(
                        emoji = "🌱",
                        title = "২য় ত্রৈমাসিক শুরু",
                        dateBn = HabitDateAndReportEngine.formatFullDateBn(secondTrimesterDate),
                        noteBn = "১৩তম সপ্তাহ"
                    )
                )
            }
        }
        if (status.trimester < 3) {
            val thirdTrimesterDate = HabitDateAndReportEngine.addDays(status.startMillis, 190)
            if (thirdTrimesterDate > today) {
                rows.add(
                    UpcomingDateRow(
                        emoji = "🤰",
                        title = "৩য় ত্রৈমাসিক শুরু",
                        dateBn = HabitDateAndReportEngine.formatFullDateBn(thirdTrimesterDate),
                        noteBn = "২৮তম সপ্তাহ"
                    )
                )
            }
        }
        rows
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("upcoming_dates_card"),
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
                text = "📅 আসন্ন তারিখসমূহ",
                style = AppText.titleMediumBold,
                color = MaterialTheme.colorScheme.primary
            )
            upcoming.forEachIndexed { index, row ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    Text(row.emoji, style = AppText.bodyMedium)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = row.title,
                            style = AppText.bodySmallBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = row.noteBn,
                            style = AppText.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = row.dateBn,
                        style = AppText.bodySmallSemi,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun PregnancyToolsSection(
    onOpenChecklist: () -> Unit,
    onOpenDuas: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenPosts: () -> Unit,
    onPickStartDate: () -> Unit,
    onPickEddDate: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pregnancy_tools_grid"),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        Text(
            text = "🧰 টুলস",
            style = AppText.titleMediumBold,
            color = MaterialTheme.colorScheme.primary
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            DashboardGridTile("✓", "করণীয়", "tool_checklist", Modifier.weight(1f), onOpenChecklist)
            DashboardGridTile("🤲", "দোয়া", "tool_duas", Modifier.weight(1f), onOpenDuas)
            DashboardGridTile("🔔", "রিমাইন্ডার", "tool_reminders", Modifier.weight(1f), onOpenReminders)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            DashboardGridTile("📝", "পোস্ট", "tool_posts", Modifier.weight(1f), onOpenPosts)
            DashboardGridTile("🩸", "মাসিকের তারিখ", "tool_period_date", Modifier.weight(1f), onPickStartDate)
            DashboardGridTile("🎯", "ডেলিভারি তারিখ", "tool_edd_date", Modifier.weight(1f), onPickEddDate)
        }
    }
}

/**
 * Weekly Baby Growth Card with 1..40 Week Horizontal Selector and Quranic Creation Reflection.
 */
@Composable
private fun WeeklyBabyGrowthSectionCard(
    currentWeek: Int,
    selectedWeek: Int,
    onSelectWeek: (Int) -> Unit,
    onSpeakGrowth: (String) -> Unit
) {
    val growth = remember(selectedWeek) {
        PregnancyPlannerEngine.getGrowthForWeek(selectedWeek)
    }
    val weekListState = rememberLazyListState(
        initialFirstVisibleItemIndex = (selectedWeek - 3).coerceAtLeast(0)
    )

    LaunchedEffect(selectedWeek) {
        weekListState.animateScrollToItem((selectedWeek - 3).coerceAtLeast(0))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weekly_baby_growth_card"),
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
            // Header with 48dp prev/next week buttons and TTS button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onSelectWeek(selectedWeek - 1) },
                    enabled = selectedWeek > 1,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "আগের সপ্তাহ")
                }
                Text(
                    text = "👶 সপ্তাহ ${HabitScheduleCalculator.toBengaliDigits(selectedWeek.toString())}-এ শিশুর বৃদ্ধি",
                    style = AppText.bodyMediumBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { onSelectWeek(selectedWeek + 1) },
                    enabled = selectedWeek < 40,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "পরের সপ্তাহ")
                }
                FilledTonalIconButton(
                    onClick = {
                        onSpeakGrowth("${growth.milestoneTitleBn}। ${growth.developmentDetailBn} ${growth.spiritualReflectionBn}")
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Default.VolumeUp,
                        contentDescription = "শুনুন",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Horizontal Scrollable Week Selector (1..40)
            LazyRow(
                state = weekListState,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                modifier = Modifier.fillMaxWidth()
            ) {
                items((1..40).toList(), key = { it }) { weekNum ->
                    val isSelected = weekNum == selectedWeek
                    val isCurrent = weekNum == currentWeek
                    Surface(
                        color = when {
                            isSelected -> MaterialTheme.colorScheme.primary
                            isCurrent -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            else -> MaterialTheme.colorScheme.surface
                        },
                        shape = ControlShape,
                        border = appBorder(
                            if (isSelected || isCurrent) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.clickable { onSelectWeek(weekNum) }
                    ) {
                        Text(
                            style = AppText.bodySmallBold,
                            text = HabitScheduleCalculator.toBengaliDigits(weekNum.toString()),
                            color = when {
                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                isCurrent -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs)
                        )
                    }
                }
            }

            // Baby Size, Weight & Length Row
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = CompactCardShape,
                border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        shape = CompactCardShape,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(growth.emoji, style = AppText.displayMedium)
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "আকার: ${growth.sizeComparisonBn}",
                            style = AppText.bodyMediumBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = growth.milestoneTitleBn,
                            style = AppText.bodySmallSemi,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "উচ্চতা: ${growth.lengthBn}  •  ওজন: ${growth.weightBn}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = growth.developmentDetailBn,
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
                    text = "✨ ${growth.spiritualReflectionBn}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(Spacing.md)
                )
            }
        }
    }
}

/**
 * Heartwarming Emotional & Spiritual Quote Card with Pure Icon Buttons for Voice & Next.
 */
@Composable
internal fun PregnancyQuoteCard(
    quote: PregnancyQuote,
    isSpeaking: Boolean = false,
    onNextQuote: () -> Unit,
    onSpeakQuote: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pregnancy_quote_card"),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.28f).solidOverSurface()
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    shape = PillShape
                ) {
                    Text(
                        style = AppText.labelSmallBold,
                        text = "💖 ${quote.tagBn}",
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs)
                    )
                }

                // Pure Icon Buttons (Zero text next to common icons)
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    FilledTonalIconButton(
                        onClick = onSpeakQuote,
                        modifier = Modifier.size(48.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = if (isSpeaking) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            contentColor = if (isSpeaking) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                            contentDescription = if (isSpeaking) "পজ / বন্ধ করুন" else "শুনুন",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    FilledTonalIconButton(
                        onClick = onNextQuote,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "পরবর্তী বাণী",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Text(
                text = quote.quoteBn,
                style = AppText.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "— ${quote.sourceBn}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

@Composable
internal fun PregnancyChecklistRowCard(
    item: PregnancyChecklistItem,
    isChecked: Boolean,
    isDontItem: Boolean,
    onToggle: () -> Unit
) {
    val accentColor = when {
        isDontItem -> MaterialTheme.appColors.danger
        isChecked -> MaterialTheme.appColors.success
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CompactCardShape)
            .clickable { onToggle() },
        shape = CompactCardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f).solidOverSurface()
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = appBorder(accentColor.copy(alpha = if (isChecked) 0.55f else 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md, vertical = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Checkbox(
                checked = isChecked,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = accentColor)
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    Surface(
                        color = accentColor.copy(alpha = 0.14f),
                        shape = PillShape
                    ) {
                        Text(
                            style = AppText.labelSmallBold,
                            text = if (isDontItem) "বর্জনীয়" else "করণীয়",
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                        )
                    }
                    Text(
                        text = item.titleBn,
                        style = AppText.bodyMediumBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = item.subtitleBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
internal fun IslamicPregnancyAmalCard(
    amal: IslamicPregnancyAmal,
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
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        shape = PillShape
                    ) {
                        Text(
                            style = AppText.labelSmallBold,
                            text = amal.stageBadgeBn,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = amal.titleBn,
                        style = AppText.bodyMediumBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Pure Icon Button for Voice
                FilledTonalIconButton(
                    onClick = onSpeakClick,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Default.VolumeUp,
                        contentDescription = "শুনুন",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            ArabicStandaloneBlock(
                arabicText = amal.arabicText,
                fontSize = AppText.headlineMedium.fontSize,
                textColor = MaterialTheme.colorScheme.primary,
                backgroundColor = MaterialTheme.colorScheme.surface
            )

            Text(
                text = "উচ্চারণ: ${amal.pronunciationBn}",
                style = AppText.bodySmallSemi,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "অর্থ: ${amal.meaningBn}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = "📖 ${amal.referenceBn} • ${amal.benefitBn}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
fun ActivityReportDialog(
    completedChecksCount: Int,
    activeHabitsCount: Int,
    symptomsCount: Int,
    stageLabel: String,
    isFemaleUser: Boolean = false,
    onOpenHaizReport: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    AppDialog(
        onDismissRequest = onDismiss,
        title = "📊 অ্যাক্টিভিটি হিস্ট্রি ও রিপোর্ট",
        icon = { Text("📊", style = AppText.headlineLarge) },
        confirmButton = {
            SecondaryButton(onClick = onDismiss) {
                Text("ঠিক আছে")
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Text(
                text = "আপনার সকল অ্যাক্টিভিটি, চেকলিস্ট ও রিমাইন্ডার স্বয়ংক্রিয়ভাবে লোকাল মেমোরিতে সংরক্ষিত রয়েছে।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            ActivityStatRow(
                emoji = "✅",
                label = "সম্পন্ন চেকলিস্ট ও আমল",
                value = "${HabitScheduleCalculator.toBengaliDigits(completedChecksCount.toString())}টি"
            )
            ActivityStatRow(
                emoji = "🔔",
                label = "সক্রিয় স্বাস্থ্য অ্যালার্ম",
                value = "${HabitScheduleCalculator.toBengaliDigits(activeHabitsCount.toString())}টি"
            )
            ActivityStatRow(
                emoji = "🩺",
                label = "লগকৃত শারীরিক উপসর্গ",
                value = "${HabitScheduleCalculator.toBengaliDigits(symptomsCount.toString())}টি"
            )
            ActivityStatRow(
                emoji = "📅",
                label = "বর্তমান পর্যায়",
                value = stageLabel
            )

            if (isFemaleUser && onOpenHaizReport != null) {
                PrimaryButton(
                    onClick = onOpenHaizReport,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("activity_dialog_open_haiz_report")
                ) {
                    Text("🩸 মেয়েদের হায়েজ / মাসিক রিপোর্ট (মাস অনুযায়ী)")
                }
            }

            Surface(
                shape = ControlShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "🔒 আপনার সকল স্বাস্থ্য ডাটা এই ডিভাইসেই এনক্রিপ্টেড ও সম্পূর্ণ নিরাপদ থাকে।",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(Spacing.md)
                )
            }
        }
    }
}

@Composable
private fun ActivityStatRow(emoji: String, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            Text(emoji, style = AppText.bodyLarge)
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = value,
            style = AppText.bodyMediumBold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
internal fun PregnancyReminderPresetCard(
    preset: PregnancyReminderPreset,
    isActive: Boolean,
    currentTime: String = preset.anchorTime,
    onToggle: () -> Unit,
    onEditTime: (() -> Unit)? = null
) {
    val (h, m) = HabitScheduleCalculator.parseAnchorTime(currentTime)
    val timeBn = HabitScheduleCalculator.formatHourMinuteBengali(h, m)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() },
        shape = CompactCardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f).solidOverSurface()
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = appBorder(
            if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg, vertical = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    shape = ButtonShape,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(preset.emoji, style = AppText.titleLarge)
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = preset.titleBn,
                        style = AppText.bodyMediumBold
                    )
                    Spacer(Modifier.height(3.dp))
                    Surface(
                        shape = BadgeShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        modifier = Modifier.clickable { onEditTime?.invoke() }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = "সময় পরিবর্তন",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "$timeBn • পরিবর্তন",
                                style = AppText.labelSmallBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Switch(
                checked = isActive,
                onCheckedChange = { onToggle() }
            )
        }
    }
}
