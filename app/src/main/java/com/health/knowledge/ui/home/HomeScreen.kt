package com.health.knowledge.ui.home

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.health.knowledge.domain.model.Article
import com.health.knowledge.ui.detail.VerificationConsentDialog
import com.health.knowledge.ui.habit.HomeHabitQuickMenuCard
import com.health.knowledge.ui.home.components.*
import com.health.knowledge.habit.HabitDateAndReportEngine
import com.health.knowledge.habit.HabitScheduleCalculator
import com.health.knowledge.ui.components.AppTopBar
import com.health.knowledge.ui.components.AppTopBarStyle
import com.health.knowledge.ui.theme.appBorder
import com.health.knowledge.ui.theme.solidOverSurface
import com.health.knowledge.security.AdminLoginOutcome
import com.health.knowledge.security.AdminPasswordPolicy
import com.health.knowledge.security.AdminResetOutcome
import com.health.knowledge.security.AdminSetupOutcome
import com.health.knowledge.util.HealthNotificationHelper
import com.health.knowledge.util.UserPreferencesManager
import com.health.knowledge.ui.theme.AppText
import com.health.knowledge.ui.theme.Spacing
import com.health.knowledge.ui.theme.BadgeShape
import com.health.knowledge.ui.theme.ButtonShape
import com.health.knowledge.ui.theme.CardShape
import com.health.knowledge.ui.theme.ControlShape
import com.health.knowledge.ui.theme.DialogShape
import com.health.knowledge.ui.theme.PillShape
import com.health.knowledge.ui.theme.appColors
import com.health.knowledge.ui.components.AppDialog
import com.health.knowledge.ui.components.WaterIntakeCalculatorDialog
import com.health.knowledge.ui.components.EmptyState
import com.health.knowledge.ui.components.PrimaryButton
import com.health.knowledge.ui.components.SecondaryButton
import com.health.knowledge.ui.components.StatusBadge
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

val categories = listOf(
    "চোখ" to "👁️",
    "পেট_হজম" to "🫃",
    "ঘুম" to "😴",
    "হরমোন" to "💊",
    "কিডনি" to "🫘",
    "রক্ত_হৃদয়" to "❤️",
    "মাথা_ব্রেন" to "🧠",
    "ত্বক_চর্ম" to "✨",
    "পানি" to "💧",
    "শ্বাস_ফুসফুস" to "🫁",
    "নারী_স্বাস্থ্য" to "🌸",
    "আয়ুর্বেদ" to "🌿"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    onArticleClick: (Int) -> Unit,
    onAdminClick: () -> Unit,
    onHabitReminderClick: () -> Unit = {},
    onPregnancyPlannerClick: () -> Unit = {},
    onTibbeNabawiClick: (String) -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val articles by viewModel.articles.collectAsState()
    val displayedArticles by viewModel.displayedArticles.collectAsState()
    val hasMoreArticles by viewModel.hasMoreArticles.collectAsState()
    val isInitialLoading by viewModel.isInitialLoading.collectAsState()

    val bookmarked by viewModel.bookmarkedArticles.collectAsState()
    val readingHistory by viewModel.readingHistoryArticles.collectAsState()
    val notedArticles by viewModel.notedArticles.collectAsState()
    val activeTab by viewModel.activeTab.collectAsState()
    val savedSubTab by viewModel.savedSubTab.collectAsState()
    val totalCount by viewModel.totalCount.collectAsState()
    val isAdminMode by viewModel.isAdminMode.collectAsState()

    val sortOrder by viewModel.sortOrder.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val dailyReminderEnabled by viewModel.dailyReminderEnabled.collectAsState()
    val dailyReminderHour by viewModel.dailyReminderHour.collectAsState()
    val dailyReminderMinute by viewModel.dailyReminderMinute.collectAsState()
    val dailyTipArticle by viewModel.dailyTipArticle.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val activeHabitCount by viewModel.activeHabitCount.collectAsState()
    val nextPostCountdownText by viewModel.nextPostCountdownText.collectAsState()

    val myArticles by viewModel.myArticles.collectAsState()
    val myPendingCount by viewModel.myPendingCount.collectAsState()
    val myApprovedCount by viewModel.myApprovedCount.collectAsState()
    val myTotalReactions by viewModel.myTotalReactions.collectAsState()

    val herbalIndex by viewModel.herbalIndex.collectAsState()
    val herbSearchQuery by viewModel.herbSearchQuery.collectAsState()
    val selectedHerb by viewModel.selectedHerb.collectAsState()
    val selectedMultiCategories by viewModel.selectedMultiCategories.collectAsState()
    val advancedFilteredArticles by viewModel.advancedFilteredArticles.collectAsState()
    val tibbeCount by viewModel.tibbeCount.collectAsState()
    val tibbeSearchResults by viewModel.tibbeSearchResults.collectAsState()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    var isOnline by remember { mutableStateOf(isNetworkAvailable(connectivityManager)) }
    DisposableEffect(connectivityManager) {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: android.net.Network) {
                isOnline = true
            }
            override fun onLost(network: android.net.Network) {
                isOnline = isNetworkAvailable(connectivityManager)
            }
        }
        connectivityManager.registerDefaultNetworkCallback(callback)
        onDispose { connectivityManager.unregisterNetworkCallback(callback) }
    }
    val syncPrefs = remember { context.getSharedPreferences("sync_prefs", Context.MODE_PRIVATE) }
    var lastSyncMillis by remember { mutableLongStateOf(syncPrefs.getLong("last_sync_timestamp", 0L)) }
    LaunchedEffect(Unit) {
        while (true) {
            lastSyncMillis = syncPrefs.getLong("last_sync_timestamp", 0L)
            delay(30000L)
        }
    }
    val herbalListState = rememberLazyListState()
    var showUserPostDialog by remember { mutableStateOf(false) }
    var showWaterCalculator by remember { mutableStateOf(false) }
    var articleToVerify by remember { mutableStateOf<Article?>(null) }

    // Automatically request POST_NOTIFICATIONS on Android 13+ if reminder is enabled and not yet granted
    val initialNotifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setDailyReminderEnabled(context, true)
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            dailyReminderEnabled &&
            !HealthNotificationHelper.hasNotificationPermission(context)
        ) {
            initialNotifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Hoisted LazyListStates preserved across DetailScreen / AdminScreen navigation
    val homeListState = rememberSaveable(saver = LazyListState.Saver) {
        LazyListState(
            firstVisibleItemIndex = viewModel.savedScrollIndex,
            firstVisibleItemScrollOffset = viewModel.savedScrollOffset
        )
    }
    val bookmarkListState = rememberSaveable(saver = LazyListState.Saver) {
        LazyListState(
            firstVisibleItemIndex = viewModel.savedBookmarkScrollIndex,
            firstVisibleItemScrollOffset = viewModel.savedBookmarkScrollOffset
        )
    }

    // Persist scroll offset to ViewModel when scrolling settles to avoid 120Hz main-thread thrashing
    LaunchedEffect(homeListState) {
        snapshotFlow { homeListState.isScrollInProgress }
            .collect { inProgress ->
                if (!inProgress) {
                    viewModel.saveHomeScrollPosition(
                        homeListState.firstVisibleItemIndex,
                        homeListState.firstVisibleItemScrollOffset
                    )
                }
            }
    }

    // Instant progressive load when nearing the end of displayed list (debounced with distinctUntilChanged)
    LaunchedEffect(homeListState, displayedArticles.size) {
        snapshotFlow {
            val lastVisible = homeListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total = homeListState.layoutInfo.totalItemsCount
            total > 0 && lastVisible >= total - 6
        }.distinctUntilChanged()
        .collect { shouldLoadMore ->
            if (shouldLoadMore) {
                viewModel.loadMoreArticles()
            }
        }
    }

    LaunchedEffect(bookmarkListState) {
        snapshotFlow { bookmarkListState.isScrollInProgress }
            .collect { inProgress ->
                if (!inProgress) {
                    viewModel.saveBookmarkScrollPosition(
                        bookmarkListState.firstVisibleItemIndex,
                        bookmarkListState.firstVisibleItemScrollOffset
                    )
                }
            }
    }

    // 5-click detector on Header Title for Hidden Admin Mode
    var tapCount by remember { mutableIntStateOf(0) }
    var lastTapTime by remember { mutableLongStateOf(0L) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showAppExitDialog by remember { mutableStateOf(false) }
    var articleToDelete by remember { mutableStateOf<Article?>(null) }

    BackHandler {
        when {
            activeTab != "home" -> viewModel.onTabSelected("home")
            searchQuery.isNotBlank() || selectedCategory != null -> viewModel.clearSearch()
            else -> showAppExitDialog = true
        }
    }

    if (showAppExitDialog) {
        AppDialog(
            onDismissRequest = { showAppExitDialog = false },
            title = "অ্যাপটি বন্ধ করবেন?",
            icon = {
                Icon(
                    imageVector = Icons.Default.ExitToApp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            confirmButton = {
                PrimaryButton(
                    onClick = {
                        showAppExitDialog = false
                        viewModel.lockAdmin()
                        (context as? Activity)?.finish()
                    }
                ) {
                    Text("হ্যাঁ, বন্ধ করুন")
                }
            },
            dismissButton = {
                SecondaryButton(onClick = { showAppExitDialog = false }) {
                    Text("না")
                }
            }
        ) {
            Text("আপনি কি নিশ্চিতভাবে অ্যাপটি ক্লোজ করে বের হতে চান?")
        }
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

    if (showPasswordDialog) {
        AdminPasswordDialog(
            setupRequired = viewModel.isAdminSetupRequired(),
            onDismiss = { showPasswordDialog = false },
            onUnlocked = {
                showPasswordDialog = false
                Toast.makeText(context, "🔓 অ্যাডমিন মোড আনলক হয়েছে!", Toast.LENGTH_SHORT).show()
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

    if (showThemeDialog) {
        ThemeAndReminderDialog(
            currentThemeMode = themeMode,
            reminderEnabled = dailyReminderEnabled,
            reminderHour = dailyReminderHour,
            reminderMinute = dailyReminderMinute,
            formattedReminderTime = viewModel.getFormattedReminderTime(),
            onSelectTheme = { viewModel.setThemeMode(it) },
            onToggleReminder = { enabled -> viewModel.setDailyReminderEnabled(context, enabled) },
            onTimeSelected = { hour, minute -> viewModel.setDailyReminderTime(context, hour, minute) },
            onSendTestNotification = {
                viewModel.sendTestDailyTipNotification(context) { sent ->
                    if (sent) {
                        Toast.makeText(context, "🔔 টেস্ট নোটিফিকেশন পাঠানো হয়েছে!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(
                            context,
                            "⚠️ নোটিফিকেশন পেতে ফোনের সেটিংস থেকে Notification পারমিশন Allow করুন",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            },
            onDismiss = { showThemeDialog = false }
        )
    }

    articleToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { articleToDelete = null },
            title = { Text("পোস্ট ডিলিট নিশ্চিত করুন") },
            text = { Text("আপনি কি নিশ্চিত যে \"${target.title.take(50)}...\" পোস্টটি গ্লোবালি ডিলিট করতে চান?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteArticle(target)
                        articleToDelete = null
                        Toast.makeText(context, "পোস্টটি গ্লোবালি ডিলিট করা হয়েছে", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("ডিলিট করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { articleToDelete = null }) {
                    Text("বাতিল")
                }
            }
        )
    }

    if (showUserPostDialog) {
        UserSubmitPostDialog(
            onDismiss = { showUserPostDialog = false },
            onSubmit = { title, content, meds, cats, photoUrl, source ->
                viewModel.submitUserPost(title, content, meds, cats, photoUrl, source) { _, msg ->
                    showUserPostDialog = false
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }
            }
        )
    }

    if (showWaterCalculator) {
        WaterIntakeCalculatorDialog(
            onDismiss = { showWaterCalculator = false }
        )
    }

    Scaffold(
        topBar = {
            if (activeTab != "bookmarks") {
                val isSearchTab = activeTab == "search"
                HomePremiumHeader(
                    totalCount = totalCount,
                    searchQuery = if (isSearchTab) herbSearchQuery else searchQuery,
                    searchPlaceholder = if (isSearchTab) "ভেষজ উপাদান বা রোগ খুঁজুন (যেমন: মধু, আদা)..." else "রোগ, উপাদান বা বিষয় লিখুন...",
                    onSearchQueryChange = { q ->
                        if (isSearchTab) {
                            viewModel.onHerbSearchQueryChange(q)
                        } else {
                            viewModel.onSearchQueryChange(q)
                        }
                    },
                    onClearSearch = {
                        if (isSearchTab) {
                            viewModel.onHerbSearchQueryChange("")
                        } else {
                            viewModel.clearSearch()
                        }
                    },
                    onFilterClick = {
                        if (isSearchTab) {
                            scope.launch { herbalListState.animateScrollToItem(0) }
                        } else {
                            viewModel.onTabSelected("search")
                        }
                    },
                    onNotificationClick = { showThemeDialog = true },
                    isAdminMode = isAdminMode,
                    onAdminManageClick = onAdminClick,
                    onAdminLockClick = {
                        viewModel.lockAdmin()
                        Toast.makeText(context, "🔒 অ্যাডমিন মোড বন্ধ করা হয়েছে", Toast.LENGTH_SHORT).show()
                    },
                    onTitleMultiTap = {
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
                    },
                    showSearchBar = (activeTab == "home" || activeTab == "search")
                )
            } else {
                AppTopBar(
                    title = "সেভ ও নোট",
                    style = AppTopBarStyle.Surface,
                    actions = {
                        IconButton(onClick = { showThemeDialog = true }) {
                            Icon(
                                Icons.Default.NotificationsNone,
                                contentDescription = "রিমাইন্ডার ও সেটিংস",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            if (activeTab == "home") {
                ExtendedFloatingActionButton(
                    onClick = { showUserPostDialog = true },
                    icon = {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "পোস্ট করুন",
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    text = {
                        Text(
                            style = AppText.bodyMediumBold,
                            text = "পোস্ট করুন"
                        )
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = CardShape,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
                )
            }
        },
        bottomBar = {
            ModernHomeBottomNavigation(
                activeTab = activeTab,
                onTabSelected = viewModel::onTabSelected
            )
        }
    ) { paddingValues ->
        Crossfade(targetState = activeTab, label = "home_tab_crossfade") { tab ->
            when (tab) {
                "search" -> {
                    HerbalIndexTabContent(
                        herbalIndex = herbalIndex,
                        herbSearchQuery = herbSearchQuery,
                        selectedHerb = selectedHerb,
                        selectedMultiCategories = selectedMultiCategories,
                        filteredArticles = advancedFilteredArticles,
                        isAdminMode = isAdminMode,
                        onHerbQueryChange = viewModel::onHerbSearchQueryChange,
                        onSelectHerb = viewModel::onSelectHerb,
                        onToggleMultiCategory = viewModel::onToggleMultiCategory,
                        onClearFilters = viewModel::clearAdvancedFilters,
                        listState = herbalListState,
                        onArticleClick = onArticleClick,
                        onBookmarkToggle = { id, state -> viewModel.toggleBookmark(id, state) },
                        onReactionClick = { viewModel.toggleReaction(it) },
                        onVerifyClick = { articleToVerify = it },
                        onPinToggle = { viewModel.togglePin(it) },
                        onDeleteClick = { articleToDelete = it },
                        modifier = Modifier.padding(paddingValues)
                    )
                }
                "bookmarks" -> {
                    SavedAndHistoryTabContent(
                        savedSubTab = savedSubTab,
                        bookmarkedArticles = bookmarked,
                        historyArticles = readingHistory,
                        notedArticles = notedArticles,
                        myArticles = myArticles,
                        myPendingCount = myPendingCount,
                        myApprovedCount = myApprovedCount,
                        myTotalReactions = myTotalReactions,
                        listState = bookmarkListState,
                        isAdminMode = isAdminMode,
                        onSubTabChange = viewModel::onSavedSubTabChange,
                        onArticleClick = onArticleClick,
                        onBookmarkToggle = { id, state -> viewModel.toggleBookmark(id, state) },
                        onReactionClick = { viewModel.toggleReaction(it) },
                        onVerifyClick = { articleToVerify = it },
                        onPinToggle = { viewModel.togglePin(it) },
                        onDeleteClick = { articleToDelete = it },
                        onClearHistory = {
                            viewModel.clearReadingHistory()
                            Toast.makeText(context, "🕒 পঠিত হিস্ট্রি মুছে ফেলা হয়েছে", Toast.LENGTH_SHORT).show()
                        },
                        onExportBackup = viewModel::exportUserBackup,
                        onImportBackup = viewModel::importUserBackup,
                        modifier = Modifier.padding(paddingValues)
                    )
                }
                else -> {
                    if (isInitialLoading && searchQuery.isBlank() && selectedCategory == null) {
                        InitialDatabaseLoadingView(modifier = Modifier.padding(paddingValues))
                    } else {
                        PullToRefreshBox(
                            isRefreshing = isRefreshing,
                            onRefresh = {
                                viewModel.refreshFromCloud { newAdded, success ->
                                    val msg = when {
                                        !success -> "⚠️ ক্লাউড সিঙ্ক ব্যর্থ হয়েছে। আগের অফলাইন ডেটা দেখানো হচ্ছে।"
                                        newAdded > 0 -> "☁️ $newAdded টি নতুন পোস্ট ক্লাউড থেকে যুক্ত হয়েছে!"
                                        else -> "✅ সব তথ্য, ভেরিফিকেশন ও রিঅ্যাকশন আপ-টু-ডেট আছে"
                                    }
                                    Toast.makeText(
                                        context,
                                        msg,
                                        if (success) Toast.LENGTH_SHORT else Toast.LENGTH_LONG
                                    ).show()
                                }
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(paddingValues)
                        ) {
                            LazyColumn(
                                state = homeListState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = Spacing.huge)
                            ) {
                                if (!isOnline) {
                                    item(key = "offline_sync_status") {
                                        Surface(
                                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.75f),
                                            shape = PillShape,
                                            border = appBorder(MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = Spacing.lg, vertical = Spacing.xs)
                                        ) {
                                            Text(
                                                text = if (lastSyncMillis > 0L) {
                                                    "অফলাইন — শেষ সিঙ্ক: ${HabitDateAndReportEngine.formatShortDateBn(lastSyncMillis)} • ${HabitScheduleCalculator.formatMillisToBengaliTime(lastSyncMillis)}"
                                                } else {
                                                    "অফলাইন — এখনো কোনো সিঙ্ক হয়নি"
                                                },
                                                style = AppText.labelSmallBold,
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs)
                                            )
                                        }
                                    }
                                }
                                if (searchQuery.isBlank() && selectedCategory == null) {
                                    dailyTipArticle?.let { tip ->
                                        item(key = "daily_tip_card", contentType = "daily_tip") {
                                            PremiumDailyTipCard(
                                                article = tip,
                                                reminderEnabled = dailyReminderEnabled,
                                                reminderTimeText = viewModel.getFormattedReminderTime(),
                                                onReadClick = { onArticleClick(tip.id) },
                                                onNextTipClick = viewModel::nextDailyTip,
                                                onToggleReminder = { showThemeDialog = true }
                                            )
                                        }
                                    }

                                    item(key = "quick_access_cards", contentType = "quick_access") {
                                        HomeQuickAccessCards(
                                            activeHabitCount = activeHabitCount,
                                            nextPostCountdownText = nextPostCountdownText,
                                            onOpenHabitPlanner = onHabitReminderClick,
                                            onOpenPregnancyPlanner = onPregnancyPlannerClick
                                        )
                                    }

                                    item(key = "tibbe_nabawi_banner", contentType = "tibbe_banner") {
                                        TibbeNabawiBannerCard(
                                            count = tibbeCount,
                                            onOpenTibbeNabawi = { onTibbeNabawiClick("") }
                                        )
                                    }

                                    item(key = "water_calculator_card", contentType = "water_calculator") {
                                        WaterIntakeCalculatorCard(
                                            onClick = { showWaterCalculator = true }
                                        )
                                    }
                                }

                                if (searchQuery.isBlank()) {
                                    // Category chips for selective filtering
                                    item(key = "category_chips", contentType = "header_chips") {
                                        CategoryChips(
                                            categories = categories,
                                            selectedCategory = selectedCategory,
                                            onCategorySelected = viewModel::onCategorySelected
                                        )
                                    }
                                }

                                if (myPendingCount > 0 && searchQuery.isBlank() && selectedCategory == null) {
                                    item(key = "my_pending_posts_banner") {
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f).solidOverSurface(),
                                            shape = CardShape,
                                            border = appBorder(MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = Spacing.lg, vertical = Spacing.xs)
                                                .clickable {
                                                    viewModel.onTabSelected("bookmarks")
                                                    viewModel.onSavedSubTabChange("my_posts")
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.md),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                 ) {
                                                    Text("⏳", style = AppText.titleLarge)
                                                    Spacer(Modifier.width(8.dp))
                                                    Column {
                                                        Text(
                                                            "আপনার $myPendingCount টি পোস্ট পেন্ডিং রয়েছে",
                                                            style = AppText.bodySmallBold,
                                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                                        )
                                                        Text(
                                                            "স্ট্যাটাস ও অ্যানালিটিক্স দেখতে ট্যাপ করুন",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                                        )
                                                    }
                                                }
                                                Text("→", style = AppText.titleMediumBold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                            }
                                        }
                                    }
                                }
                                if (searchQuery.isNotBlank()) {
                                    if (tibbeSearchResults.isNotEmpty()) {
                                        item(key = "tibbe_section_header") {
                                            Text(
                                                text = "তিব্বে নববী (${HabitScheduleCalculator.toBengaliDigits(tibbeSearchResults.size.toString())})",
                                                style = AppText.bodyMediumBold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.xs)
                                            )
                                        }
                                        items(
                                            items = tibbeSearchResults,
                                            key = { "tibbe_${it.id}" },
                                            contentType = { "article_card" }
                                        ) { article ->
                                            ArticleCard(
                                                article = article,
                                                isAdminMode = isAdminMode,
                                                onClick = { onArticleClick(article.id) },
                                                onBookmarkToggle = { viewModel.toggleBookmark(article.id, article.isBookmarked) },
                                                onReactionClick = { viewModel.toggleReaction(article) },
                                                onVerifyClick = { articleToVerify = article },
                                                onPinToggle = { viewModel.togglePin(article) },
                                                onDeleteClick = { articleToDelete = article }
                                            )
                                        }
                                    }
                                    if (articles.isNotEmpty()) {
                                        item(key = "general_section_header") {
                                            Text(
                                                text = "সাধারণ পোস্ট (${HabitScheduleCalculator.toBengaliDigits(articles.size.toString())})",
                                                style = AppText.bodyMediumBold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.xs)
                                            )
                                        }
                                        items(
                                            items = displayedArticles,
                                            key = { it.id },
                                            contentType = { "article_card" }
                                        ) { article ->
                                            ArticleCard(
                                                article = article,
                                                isAdminMode = isAdminMode,
                                                onClick = { onArticleClick(article.id) },
                                                onBookmarkToggle = { viewModel.toggleBookmark(article.id, article.isBookmarked) },
                                                onReactionClick = { viewModel.toggleReaction(article) },
                                                onVerifyClick = { articleToVerify = article },
                                                onPinToggle = { viewModel.togglePin(article) },
                                                onDeleteClick = { articleToDelete = article }
                                            )
                                        }
                                        if (hasMoreArticles) {
                                            item(key = "loading_more_posts") {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = Spacing.md),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.Center,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        CircularProgressIndicator(
                                                            modifier = Modifier.size(18.dp),
                                                            strokeWidth = 2.dp,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                        Spacer(Modifier.width(Spacing.sm))
                                                        Text(
                                                            text = "পরবর্তী পোস্টগুলো লোড হচ্ছে...",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    if (tibbeSearchResults.isEmpty() && articles.isEmpty()) {
                                        item(key = "empty_state") {
                                            EmptyState(
                                                emoji = "🔍",
                                                title = "\"$searchQuery\" এর জন্য কোনো ফলাফল পাওয়া যায়নি",
                                                message = "অন্য শব্দ, বিভাগ বা ফিল্টার বেছে দেখুন",
                                                modifier = Modifier.fillMaxWidth(),
                                                action = {
                                                    PrimaryButton(onClick = viewModel::clearSearch) {
                                                        Text("ফিল্টার মুছুন")
                                                    }
                                                }
                                            )
                                        }
                                    }
                                } else {
                                    item(key = "results_header", contentType = "header_text") {
                                        val countText = if (articles.isNotEmpty()) "${articles.size}টি" else "${totalCount}টি"
                                        val headerText = when {
                                            selectedCategory != null -> "\"${selectedCategory!!.replace("_", " ")}\": $countText"
                                            else -> "সকল স্বাস্থ্যতথ্য ($countText)"
                                        }
                                        HealthArticlesSectionHeader(
                                            title = headerText,
                                            currentSort = sortOrder,
                                            onSortChange = viewModel::onSortOrderChange
                                        )
                                    }
                                    if (articles.isEmpty()) {
                                        item(key = "empty_state") {
                                            val emptyTitle = when {
                                                selectedCategory != null -> "\"${selectedCategory!!.replace("_", " ")}\" বিভাগে কোনো ফলাফল পাওয়া যায়নি"
                                                else -> "কোনো স্বাস্থ্যতথ্য পাওয়া যায়নি"
                                            }
                                            EmptyState(
                                                emoji = "🔍",
                                                title = emptyTitle,
                                                message = "অন্য শব্দ, বিভাগ বা ফিল্টার বেছে দেখুন",
                                                modifier = Modifier.fillMaxWidth(),
                                                action = if (selectedCategory != null) {
                                                    {
                                                        PrimaryButton(onClick = viewModel::clearSearch) {
                                                            Text("ফিল্টার মুছুন")
                                                        }
                                                    }
                                                } else null
                                            )
                                        }
                                    } else {
                                        items(
                                            items = displayedArticles,
                                            key = { it.id },
                                            contentType = { "article_card" }
                                        ) { article ->
                                            ArticleCard(
                                                article = article,
                                                isAdminMode = isAdminMode,
                                                onClick = { onArticleClick(article.id) },
                                                onBookmarkToggle = { viewModel.toggleBookmark(article.id, article.isBookmarked) },
                                                onReactionClick = { viewModel.toggleReaction(article) },
                                                onVerifyClick = { articleToVerify = article },
                                                onPinToggle = { viewModel.togglePin(article) },
                                                onDeleteClick = { articleToDelete = article }
                                            )
                                        }
                                        if (hasMoreArticles) {
                                            item(key = "loading_more_posts") {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = Spacing.md),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.Center,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        CircularProgressIndicator(
                                                            modifier = Modifier.size(18.dp),
                                                            strokeWidth = 2.dp,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                        Spacer(Modifier.width(Spacing.sm))
                                                        Text(
                                                            text = "পরবর্তী পোস্টগুলো লোড হচ্ছে...",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private enum class AdminAuthDialogMode {
    LOGIN, RESET, FIRST_RUN_SETUP, FORCED_CHANGE, SHOW_RECOVERY
}

@Composable
fun AdminPasswordDialog(
    setupRequired: Boolean,
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit,
    onVerifyAsync: (String, (AdminLoginOutcome) -> Unit) -> Unit,
    onCompleteSetupAsync: (String, Boolean, (AdminSetupOutcome) -> Unit) -> Unit,
    onResetPasswordAsync: (String, String, (AdminResetOutcome) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var mode by remember {
        mutableStateOf(if (setupRequired) AdminAuthDialogMode.FIRST_RUN_SETUP else AdminAuthDialogMode.LOGIN)
    }
    var password by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var recoveryCode by remember { mutableStateOf("") }
    var generatedRecoveryCode by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    fun lockMessage(remainingMillis: Long): String {
        val totalSeconds = ((remainingMillis + 999L) / 1000L).coerceAtLeast(1L)
        val minutes = totalSeconds / 60L
        val seconds = totalSeconds % 60L
        return if (minutes > 0L) {
            "অনেকবার ভুল চেষ্টা হয়েছে। ${minutes} মিনিট ${seconds} সেকেন্ড পরে আবার চেষ্টা করুন।"
        } else {
            "অনেকবার ভুল চেষ্টা হয়েছে। ${seconds} সেকেন্ড পরে আবার চেষ্টা করুন।"
        }
    }

    fun resetFields() {
        password = ""
        newPassword = ""
        confirmPassword = ""
        recoveryCode = ""
        isError = false
        errorMessage = ""
    }

    fun submitSetup() {
        val pwd = newPassword
        when {
            !AdminPasswordPolicy.isStrongPassword(pwd) -> {
                isError = true
                errorMessage = "❌ পাসওয়ার্ড কমপক্ষে ১০ অক্ষরের হতে হবে এবং এতে বড় ও ছোট হাতের ইংরেজি অক্ষর ও একটি সংখ্যা থাকতে হবে।"
            }
            pwd != confirmPassword -> {
                isError = true
                errorMessage = "❌ দুটি পাসওয়ার্ড মিলছে না।"
            }
            else -> {
                isLoading = true
                val forced = mode == AdminAuthDialogMode.FORCED_CHANGE
                onCompleteSetupAsync(pwd, forced) { outcome ->
                    isLoading = false
                    when (outcome) {
                        is AdminSetupOutcome.Success -> {
                            generatedRecoveryCode = outcome.recoveryCode
                            resetFields()
                            mode = AdminAuthDialogMode.SHOW_RECOVERY
                        }
                        is AdminSetupOutcome.Failure -> {
                            isError = true
                            errorMessage = if (outcome.lockRemainingMillis > 0L) {
                                "❌ ${lockMessage(outcome.lockRemainingMillis)}"
                            } else {
                                "❌ ${outcome.message}"
                            }
                        }
                    }
                }
            }
        }
    }

    fun submitReset() {
        val pwd = newPassword
        when {
            recoveryCode.isBlank() -> {
                isError = true
                errorMessage = "❌ রিকভারি কোড দিন।"
            }
            !AdminPasswordPolicy.isStrongPassword(pwd) -> {
                isError = true
                errorMessage = "❌ পাসওয়ার্ড কমপক্ষে ১০ অক্ষরের হতে হবে এবং এতে বড় ও ছোট হাতের ইংরেজি অক্ষর ও একটি সংখ্যা থাকতে হবে।"
            }
            pwd != confirmPassword -> {
                isError = true
                errorMessage = "❌ দুটি পাসওয়ার্ড মিলছে না।"
            }
            else -> {
                isLoading = true
                onResetPasswordAsync(recoveryCode, pwd) { outcome ->
                    isLoading = false
                    when (outcome) {
                        is AdminResetOutcome.Success -> {
                            generatedRecoveryCode = outcome.newRecoveryCode
                            resetFields()
                            mode = AdminAuthDialogMode.SHOW_RECOVERY
                        }
                        is AdminResetOutcome.Failure -> {
                            isError = true
                            errorMessage = if (outcome.lockRemainingMillis > 0L) {
                                "❌ ${lockMessage(outcome.lockRemainingMillis)}"
                            } else {
                                "❌ ${outcome.message}"
                            }
                        }
                    }
                }
            }
        }
    }

    val title = when (mode) {
        AdminAuthDialogMode.LOGIN -> "🔐 অ্যাডমিন মোড আনলক"
        AdminAuthDialogMode.RESET -> "🔄 পাসওয়ার্ড রিসেট"
        AdminAuthDialogMode.FIRST_RUN_SETUP -> "🛡️ প্রথমবার অ্যাডমিন পাসওয়ার্ড সেট করুন"
        AdminAuthDialogMode.FORCED_CHANGE -> "🛡️ পুরনো পাসওয়ার্ড বদলান"
        AdminAuthDialogMode.SHOW_RECOVERY -> "🔑 নতুন রিকভারি কোড"
    }

    AlertDialog(
        onDismissRequest = {
            if (!isLoading && mode != AdminAuthDialogMode.SHOW_RECOVERY) onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg),
        icon = {
            Icon(
                when (mode) {
                    AdminAuthDialogMode.RESET -> Icons.Default.LockReset
                    AdminAuthDialogMode.SHOW_RECOVERY -> Icons.Default.Key
                    AdminAuthDialogMode.FIRST_RUN_SETUP, AdminAuthDialogMode.FORCED_CHANGE -> Icons.Default.Security
                    else -> Icons.Default.AdminPanelSettings
                },
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(title, style = AppText.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                when (mode) {
                    AdminAuthDialogMode.LOGIN -> {
                        Text(
                            "অ্যাডমিন প্যানেল চালু করতে পাসওয়ার্ড দিন:",
                            style = MaterialTheme.typography.bodySmall
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                isError = false
                            },
                            label = { Text("অ্যাডমিন পাসওয়ার্ড") },
                            singleLine = true,
                            isError = isError,
                            enabled = !isLoading,
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (showPassword) "পাসওয়ার্ড লুকান" else "পাসওয়ার্ড দেখান"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (isError) {
                            Text(
                                errorMessage,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        TextButton(
                            onClick = {
                                resetFields()
                                mode = AdminAuthDialogMode.RESET
                            },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                "পাসওয়ার্ড ভুলে গেছেন? রিসেট করুন →",
                                style = AppText.bodySmallSemi,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    AdminAuthDialogMode.FIRST_RUN_SETUP, AdminAuthDialogMode.FORCED_CHANGE -> {
                        Text(
                            if (mode == AdminAuthDialogMode.FORCED_CHANGE) {
                                "পুরনো পাসওয়ার্ড শনাক্ত হয়েছে। অ্যাডমিন প্যানেল ব্যবহার করতে এখনই একটি নতুন শক্তিশালী পাসওয়ার্ড সেট করুন।"
                            } else {
                                "এই ডিভাইসে প্রথমবার অ্যাডমিন প্যানেল চালু করা হচ্ছে। ব্যবহার শুরু করতে একটি শক্তিশালী অ্যাডমিন পাসওয়ার্ড তৈরি করুন।"
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = ControlShape
                        ) {
                            Text(
                                text = "পাসওয়ার্ড কমপক্ষে ১০ অক্ষরের হতে হবে। এতে বড় হাতের ও ছোট হাতের ইংরেজি অক্ষর এবং একটি সংখ্যা থাকতে হবে। সেটআপ শেষে একটি রিকভারি কোড শুধু একবার দেখানো হবে।",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(Spacing.md)
                            )
                        }
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = {
                                newPassword = it
                                isError = false
                            },
                            label = { Text("নতুন শক্তিশালী পাসওয়ার্ড *") },
                            singleLine = true,
                            isError = isError,
                            enabled = !isLoading,
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (showPassword) "পাসওয়ার্ড লুকান" else "পাসওয়ার্ড দেখান"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                isError = false
                            },
                            label = { Text("পাসওয়ার্ড আবার লিখুন *") },
                            singleLine = true,
                            isError = isError,
                            enabled = !isLoading,
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (isError) {
                            Text(
                                errorMessage,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    AdminAuthDialogMode.RESET -> {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = ControlShape
                        ) {
                            Text(
                                text = "রিকভারি কোড দিয়ে পাসওয়ার্ড রিসেট করলে পুরনো রিকভারি কোড সঙ্গে সঙ্গে অকার্যকর হবে এবং নতুন একটি রিকভারি কোড শুধু একবার দেখানো হবে।",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(Spacing.md)
                            )
                        }
                        OutlinedTextField(
                            value = recoveryCode,
                            onValueChange = {
                                recoveryCode = it
                                isError = false
                            },
                            label = { Text("রিকভারি কোড *") },
                            placeholder = { Text("আপনার রিকভারি কোড লিখুন") },
                            singleLine = true,
                            isError = isError,
                            enabled = !isLoading,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = {
                                newPassword = it
                                isError = false
                            },
                            label = { Text("নতুন শক্তিশালী পাসওয়ার্ড *") },
                            singleLine = true,
                            isError = isError,
                            enabled = !isLoading,
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (showPassword) "পাসওয়ার্ড লুকান" else "পাসওয়ার্ড দেখান"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                isError = false
                            },
                            label = { Text("নতুন পাসওয়ার্ড আবার লিখুন *") },
                            singleLine = true,
                            isError = isError,
                            enabled = !isLoading,
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (isError) {
                            Text(
                                errorMessage,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        TextButton(
                            onClick = {
                                resetFields()
                                mode = AdminAuthDialogMode.LOGIN
                            },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("← লগইন পেজে ফিরে যান", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    AdminAuthDialogMode.SHOW_RECOVERY -> {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = ControlShape
                        ) {
                            Text(
                                text = "এই রিকভারি কোডটি শুধু এই একবারই দেখানো হবে। এখনই নিরাপদ স্থানে লিখে রাখুন। এটি হারালে আর দেখা যাবে না।",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(Spacing.md)
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = ControlShape,
                            border = appBorder(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(Spacing.lg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = generatedRecoveryCode,
                                    style = AppText.titleLarge
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                clipboard?.setPrimaryClip(
                                    ClipData.newPlainText("admin_recovery_code", generatedRecoveryCode)
                                )
                                Toast.makeText(context, "রিকভারি কোড কপি হয়েছে", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.ContentCopy, null)
                            Spacer(Modifier.width(6.dp))
                            Text("রিকভারি কোড কপি করুন")
                        }
                        Text(
                            "পুরনো পাসওয়ার্ড ও পুরনো রিকভারি কোড এখন থেকে অকার্যকর।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isLoading,
                onClick = {
                    when (mode) {
                        AdminAuthDialogMode.LOGIN -> {
                            if (password.isBlank()) {
                                isError = true
                                errorMessage = "❌ পাসওয়ার্ড দিন।"
                            } else {
                                isLoading = true
                                isError = false
                                onVerifyAsync(password) { outcome ->
                                    isLoading = false
                                    when (outcome) {
                                        AdminLoginOutcome.Unlocked -> onUnlocked()
                                        AdminLoginOutcome.PasswordChangeRequired -> {
                                            resetFields()
                                            mode = AdminAuthDialogMode.FORCED_CHANGE
                                        }
                                        AdminLoginOutcome.SetupRequired -> {
                                            resetFields()
                                            mode = AdminAuthDialogMode.FIRST_RUN_SETUP
                                        }
                                        is AdminLoginOutcome.Failed -> {
                                            isError = true
                                            errorMessage = if (outcome.lockRemainingMillis > 0L) {
                                                "❌ ${lockMessage(outcome.lockRemainingMillis)}"
                                            } else {
                                                "❌ ভুল পাসওয়ার্ড! আবার চেষ্টা করুন।"
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        AdminAuthDialogMode.FIRST_RUN_SETUP,
                        AdminAuthDialogMode.FORCED_CHANGE -> submitSetup()
                        AdminAuthDialogMode.RESET -> submitReset()
                        AdminAuthDialogMode.SHOW_RECOVERY -> onUnlocked()
                    }
                }
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    when (mode) {
                        AdminAuthDialogMode.LOGIN -> "আনলক করুন"
                        AdminAuthDialogMode.RESET -> "রিসেট ও আনলক"
                        AdminAuthDialogMode.FIRST_RUN_SETUP,
                        AdminAuthDialogMode.FORCED_CHANGE -> "পাসওয়ার্ড সেট করুন"
                        AdminAuthDialogMode.SHOW_RECOVERY -> "সংরক্ষণ করেছি"
                    }
                )
            }
        },
        dismissButton = {
            if (mode != AdminAuthDialogMode.SHOW_RECOVERY) {
                TextButton(onClick = onDismiss, enabled = !isLoading) {
                    Text("বাতিল")
                }
            }
        }
    )
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = { Text("রোগ, উপাদান বা বিষয় লিখুন...") },
        leadingIcon = { Icon(Icons.Default.Search, null, tint = MaterialTheme.colorScheme.primary) },
        trailingIcon = {
            if (query.isNotBlank()) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Default.Clear, null)
                }
            }
        },
        singleLine = true,
        shape = DialogShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.onPrimary,
            unfocusedContainerColor = MaterialTheme.colorScheme.onPrimary,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent
        )
    )
}

@Composable
fun CategoryChips(
    categories: List<Pair<String, String>>,
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = Spacing.lg, vertical = Spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        item {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onCategorySelected(null) },
                label = { Text("সব") },
                leadingIcon = { Text("🌿") },
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selectedCategory == null,
                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                    borderWidth = com.health.knowledge.ui.theme.AppBorderWidth,
                    selectedBorderWidth = com.health.knowledge.ui.theme.AppBorderWidth
                )
            )
        }
        items(categories, key = { it.first }) { (category, emoji) ->
            val isSelected = selectedCategory == category
            FilterChip(
                selected = isSelected,
                onClick = { onCategorySelected(if (isSelected) null else category) },
                label = { Text(category.replace("_", " ")) },
                leadingIcon = { Text(emoji) },
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                    borderWidth = com.health.knowledge.ui.theme.AppBorderWidth,
                    selectedBorderWidth = com.health.knowledge.ui.theme.AppBorderWidth
                )
            )
        }
    }
}

@Composable
fun ArticleCard(
    article: Article,
    isAdminMode: Boolean,
    onClick: () -> Unit,
    onBookmarkToggle: () -> Unit,
    onReactionClick: () -> Unit,
    onVerifyClick: () -> Unit = {},
    onPinToggle: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val context = LocalContext.current
    val hasCdnImage = remember(article.photoPath) {
        article.photoPath.startsWith("http://") || article.photoPath.startsWith("https://")
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg, vertical = Spacing.xs)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = appBorder(
            when {
                article.isPinned -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                article.isMine && !article.isReviewed -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        ),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = when {
                article.isMine && !article.isReviewed -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f).solidOverSurface()
                article.isPinned -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f).solidOverSurface()
                else -> MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.md)) {
            // Cover Photo / Thumbnail from CDN URL (stable height & constrained decode size to prevent scroll jank)
            if (hasCdnImage) {
                AsyncImage(
                    model = remember(article.photoPath) {
                        ImageRequest.Builder(context)
                            .data(article.photoPath)
                            .size(640, 360)
                            .crossfade(false)
                            .build()
                    },
                    contentDescription = article.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(ButtonShape)
                )
                Spacer(Modifier.height(8.dp))
            }

            val hasBadges = article.isMine || article.isPinned || article.syncedFromFirebase || article.userNote.isNotBlank() || isAdminMode

            if (hasBadges) {
                // Header row: Pinned / New / Note badges + Bookmark / Admin actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (article.isMine) {
                            if (!article.isReviewed && !article.isDraft) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondary,
                                    shape = BadgeShape
                                ) {
                                    Text(
                                        "⏳ আপনার পোস্ট • পেন্ডিং",
                                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                                        style = AppText.labelSmallBold,
                                        color = MaterialTheme.colorScheme.onSecondary
                                    )
                                }
                            } else if (article.isReviewed) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = BadgeShape
                                ) {
                                    Text(
                                        "✅ আপনার পোস্ট",
                                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                                        style = AppText.labelSmallBold,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                        if (article.isPinned) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = BadgeShape
                            ) {
                                Text(
                                    "📌 পিন করা",
                                    modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                                    style = AppText.labelSmallSemi,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                        if (article.syncedFromFirebase) {
                            StatusBadge(
                                text = "নতুন",
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            )
                        }
                        if (article.userNote.isNotBlank()) {
                            StatusBadge(
                                text = "📓 নোট",
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isAdminMode) {
                            IconButton(
                                onClick = onPinToggle,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.Default.PushPin,
                                    contentDescription = "পিন করুন",
                                    tint = if (article.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = onDeleteClick,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    contentDescription = "ডিলিট করুন",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onBookmarkToggle,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                if (article.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "বুকমার্ক",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(5.dp))

                // Title with comfortable typography & reading line-height
                Text(
                    style = AppText.titleMediumBold,
                    text = article.title,
                    fontFamily = com.health.knowledge.ui.theme.SolaimanLipi,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                // When no badges, title and bookmark are placed inline at the top with zero excess gap
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        style = AppText.titleMediumBold,
                        text = article.title,
                        fontFamily = com.health.knowledge.ui.theme.SolaimanLipi,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onBookmarkToggle,
                        modifier = Modifier
                            .size(26.dp)
                            .padding(start = Spacing.xs)
                    ) {
                        Icon(
                            if (article.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "বুকমার্ক",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Content preview with generous readability line-height
            Text(
                style = AppText.bodyMedium,
                text = article.content,
                fontFamily = com.health.knowledge.ui.theme.SolaimanLipi,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            if (article.source.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = ControlShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    Text(
                        text = "📚 সূত্র: ${article.source}",
                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                        style = AppText.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Horizontally scrollable single-line tag row for categories/diseases and herbal/medicines
            val distinctCategories = remember(article.categories) { article.categories.distinct() }
            val distinctMedicines = remember(article.medicines) { article.medicines.distinct() }
            if (distinctCategories.isNotEmpty() || distinctMedicines.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    distinctCategories.forEach { cat ->
                        TagChip(
                            text = cat.replace("_", " "),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        )
                    }
                    distinctMedicines.forEach { med ->
                        TagChip(
                            text = "💊 $med",
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            // Footer: Date + Global Verification ("পরীক্ষিত" Popup Trigger) + Interactive Per-IP Reaction Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📅 ${article.date}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Global Verification Button ("পরীক্ষিত" — opens attestation popup)
                    Surface(
                        shape = CardShape,
                        color = if (article.isVerified)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = appBorder(
                            if (article.isVerified) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .clip(CardShape)
                            .clickable(onClick = onVerifyClick)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                style = AppText.bodySmall,
                                text = if (article.isVerified) "✅" else "☑️"
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (article.verifiedCount > 0) "পরীক্ষিত (${article.verifiedCount})" else "পরীক্ষিত",
                                style = if (article.isVerified) AppText.labelSmallBold else AppText.labelSmall,
                                color = if (article.isVerified) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Reaction Button
                    Surface(
                        shape = CardShape,
                        color = if (article.isReacted)
                            MaterialTheme.appColors.dangerContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = appBorder(
                            if (article.isReacted) MaterialTheme.appColors.danger.copy(alpha = 0.35f)
                            else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .clip(CardShape)
                            .clickable(onClick = onReactionClick)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                style = AppText.bodySmall,
                                text = if (article.isReacted) "❤️" else "🤍"
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = article.reactions.toString(),
                                style = if (article.isReacted) AppText.bodySmallBold else AppText.bodySmall,
                                color = if (article.isReacted) MaterialTheme.appColors.danger else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TagChip(text: String, color: Color) {
    Surface(
        color = color,
        shape = ControlShape,
        border = appBorder()
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
            style = MaterialTheme.typography.labelSmall,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ArticleList(
    articles: List<Article>,
    listState: LazyListState,
    isAdminMode: Boolean,
    onArticleClick: (Int) -> Unit,
    onBookmarkToggle: (Int, Boolean) -> Unit,
    onReactionClick: (Article) -> Unit,
    onVerifyClick: (Article) -> Unit = {},
    onPinToggle: (Article) -> Unit,
    onDeleteClick: (Article) -> Unit,
    emptyMessage: String,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = Spacing.lg)
    ) {
        if (articles.isEmpty()) {
            item(key = "empty_bookmarks") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Spacing.huge),
                    contentAlignment = Alignment.Center
                ) {
                    Text(emptyMessage, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            items(
                items = articles,
                key = { it.id },
                contentType = { "article_card" }
            ) { article ->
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

@Composable
fun InitialDatabaseLoadingView(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            modifier = Modifier.padding(Spacing.xxxl)
        ) {
            Surface(
                modifier = Modifier
                    .size(96.dp)
                    .graphicsLayer(scaleX = scale, scaleY = scale, alpha = alpha),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("🌿", style = AppText.emojiLarge)
                }
            }

            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 3.dp,
                modifier = Modifier.size(38.dp)
            )

            Text(
                text = "স্বাস্থ্য জ্ঞান প্রস্তুত হচ্ছে...",
                style = AppText.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "প্রথমবার অ্যাপ চালু করায় তথ্যগুলো অফলাইনে সাজানো হচ্ছে। অনুগ্রহ করে কয়েক সেকেন্ড অপেক্ষা করুন...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UserSubmitPostDialog(
    onDismiss: () -> Unit,
    onSubmit: (title: String, content: String, medicines: String, categories: List<String>, photoUrl: String, source: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var medicines by remember { mutableStateOf("") }
    var source by remember { mutableStateOf("") }
    var photoUrl by remember { mutableStateOf("") }
    var selectedCats by remember { mutableStateOf(setOf<String>()) }
    var isSubmitting by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = DialogShape,
            border = appBorder(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md)
                .fillMaxHeight(0.92f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Spacing.xl)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("✍️", style = AppText.headlineLarge)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "নতুন স্বাস্থ্যতথ্য পোস্ট করুন",
                            style = AppText.titleMediumBold
                        )
                    }
                    IconButton(onClick = onDismiss, enabled = !isSubmitting) {
                        Icon(Icons.Default.Close, null)
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    shape = ControlShape,
                    border = appBorder(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = Spacing.sm)
                ) {
                    Text(
                        text = "ℹ️ আপনার পোস্টটি পর্যালোচনার জন্য জমা হবে। অ্যাডমিন অনুমোদন (Approve) করার পর এটি সবার কাছে প্রকাশিত হবে।",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(Spacing.md)
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    item {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("শিরোনাম *") },
                            placeholder = { Text("যেমন: গ্যাস্ট্রিক দূর করার সহজ ঘরোয়া উপায়") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = ButtonShape,
                            singleLine = true
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = content,
                            onValueChange = { content = it },
                            label = { Text("বিস্তারিত বিবরণ ও সমাধান *") },
                            placeholder = { Text("কীভাবে ব্যবহার করবেন, নিয়মাবলি ইত্যাদি বিস্তারিত লিখুন...") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = ButtonShape,
                            minLines = 4,
                            maxLines = 8
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = medicines,
                            onValueChange = { medicines = it },
                            label = { Text("ভেষজ বা উপাদান (ঐচ্ছিক)") },
                            placeholder = { Text("কমা দিয়ে লিখুন, যেমন: মধু, আদা, লেবু") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = ButtonShape,
                            singleLine = true
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = source,
                            onValueChange = { source = it },
                            label = { Text("📚 তথ্যসূত্র / সোর্স (ঐচ্ছিক)") },
                            placeholder = { Text("যেমন: আয়ুর্বেদ শাস্ত্র / ডা. পরামর্শ / নিজস্ব অভিজ্ঞতা") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = ButtonShape,
                            singleLine = true
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = photoUrl,
                            onValueChange = { photoUrl = it },
                            label = { Text("কভার ফটো CDN লিংক (ঐচ্ছিক)") },
                            placeholder = { Text("https://example.com/image.jpg") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = ButtonShape,
                            singleLine = true
                        )
                    }

                    item {
                        Text(
                            "ক্যাটাগরি নির্বাচন করুন:",
                            style = AppText.bodySmallSemi
                        )
                        Spacer(Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                        ) {
                            categories.forEach { (cat, emoji) ->
                                val selected = selectedCats.contains(cat)
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        selectedCats = if (selected) selectedCats - cat else selectedCats + cat
                                    },
                                    label = { Text("$emoji ${cat.replace("_", " ")}") },
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                                        borderWidth = com.health.knowledge.ui.theme.AppBorderWidth,
                                        selectedBorderWidth = com.health.knowledge.ui.theme.AppBorderWidth
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Button(
                    onClick = {
                        isSubmitting = true
                        onSubmit(title, content, medicines, selectedCats.toList(), photoUrl, source)
                    },
                    enabled = title.isNotBlank() && content.isNotBlank() && !isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                    shape = ButtonShape
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("জমা হচ্ছে...")
                    } else {
                        Icon(Icons.Default.Send, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("পোস্ট জমা দিন (Submit)")
                    }
                }
            }
        }
    }
}

@Composable
fun HomeTibbeNabawiBanner(
    onOpenTibbeNabawi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val emeraldPrimary = MaterialTheme.colorScheme.primary
    val cardBg = emeraldPrimary.copy(alpha = 0.08f).solidOverSurface()
    val borderColor = emeraldPrimary.copy(alpha = 0.35f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg, vertical = Spacing.xs)
            .clickable { onOpenTibbeNabawi() },
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = appBorder(borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Surface(
                    color = emeraldPrimary.copy(alpha = 0.15f),
                    shape = ButtonShape,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(style = AppText.headlineLarge, text = "🌿")
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Text(
                        style = AppText.bodyMediumBold,
                        text = "তিব্বে নববী",
                        fontFamily = com.health.knowledge.ui.theme.SolaimanLipi,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        style = AppText.bodySmall,
                        text = "হাদিস ও সুন্নাহভিত্তিক স্বাস্থ্য, ভেষজ ও রোগের চিকিৎসা",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                color = emeraldPrimary.copy(alpha = 0.12f),
                shape = CircleShape,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        style = AppText.titleMediumBold,
                        text = "→",
                        color = emeraldPrimary
                    )
                }
            }
        }
    }
}


private fun isNetworkAvailable(connectivityManager: ConnectivityManager): Boolean {
    val network = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}
