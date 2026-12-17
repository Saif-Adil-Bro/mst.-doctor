package com.health.knowledge.ui.home

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import com.health.knowledge.ui.theme.onePxBorder
import com.health.knowledge.ui.theme.solidOverSurface
import com.health.knowledge.security.AdminLoginOutcome
import com.health.knowledge.security.AdminPasswordPolicy
import com.health.knowledge.security.AdminResetOutcome
import com.health.knowledge.security.AdminSetupOutcome
import com.health.knowledge.util.HealthNotificationHelper
import com.health.knowledge.util.UserPreferencesManager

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
    onTibbeNabawiClick: () -> Unit = {},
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

    val context = LocalContext.current
    var showUserPostDialog by remember { mutableStateOf(false) }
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
        AlertDialog(
            onDismissRequest = { showAppExitDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.ExitToApp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = "অ্যাপটি বন্ধ করবেন?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("আপনি কি নিশ্চিতভাবে অ্যাপটি ক্লোজ করে বের হতে চান?")
            },
            confirmButton = {
                Button(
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
                TextButton(onClick = { showAppExitDialog = false }) {
                    Text("না")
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
                            viewModel.clearAdvancedFilters()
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
                TopAppBar(
                    title = {
                        Text(
                            text = "সেভ ও নোট",
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    actions = {
                        IconButton(onClick = { showThemeDialog = true }) {
                            Icon(
                                Icons.Default.NotificationsNone,
                                contentDescription = "রিমাইন্ডার ও সেটিংস",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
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
                            text = "পোস্ট করুন",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    },
                    containerColor = Color(0xFF006B3C),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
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
                                contentPadding = PaddingValues(bottom = 88.dp)
                            ) {
                                if (searchQuery.isBlank()) {
                                    if (selectedCategory == null) {
                                        // 1. Featured Daily Tip Card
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

                                        // 2. Quick Access Cards (Two-column grid: হাদীস প্ল্যানার & প্রেগন্যান্সি)
                                        item(key = "quick_access_cards", contentType = "quick_access") {
                                            HomeQuickAccessCards(
                                                activeHabitCount = activeHabitCount,
                                                nextPostCountdownText = nextPostCountdownText,
                                                onOpenHabitPlanner = onHabitReminderClick,
                                                onOpenPregnancyPlanner = onPregnancyPlannerClick
                                            )
                                        }

                                        // 3. Tibbe Nabawi Banner Card
                                        item(key = "tibbe_nabawi_banner", contentType = "tibbe_banner") {
                                            TibbeNabawiBannerCard(
                                                count = tibbeCount,
                                                onOpenTibbeNabawi = onTibbeNabawiClick
                                            )
                                        }
                                    }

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
                                            shape = RoundedCornerShape(16.dp),
                                            border = onePxBorder(MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                                .clickable {
                                                    viewModel.onTabSelected("bookmarks")
                                                    viewModel.onSavedSubTabChange("my_posts")
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                 ) {
                                                    Text("⏳", fontSize = 18.sp)
                                                    Spacer(Modifier.width(8.dp))
                                                    Column {
                                                        Text(
                                                            "আপনার $myPendingCount টি পোস্ট পেন্ডিং রয়েছে",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                                        )
                                                        Text(
                                                            "স্ট্যাটাস ও অ্যানালিটিক্স দেখতে ট্যাপ করুন",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                                        )
                                                    }
                                                }
                                                Text("→", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                            }
                                        }
                                    }
                                }

                                // 4. Results header + Sort chips (✨ নতুন / 🔥 জনপ্রিয় / 🏆 পুরাতন)
                                item(key = "results_header", contentType = "header_text") {
                                    val countText = if (articles.isNotEmpty()) "${articles.size}টি" else "${totalCount}টি"
                                    val headerText = when {
                                        selectedCategory != null -> "\"${selectedCategory!!.replace("_", " ")}\": $countText"
                                        searchQuery.isNotBlank() -> "\"$searchQuery\": $countText"
                                        else -> "সকল স্বাস্থ্যতথ্য ($countText)"
                                    }
                                    HealthArticlesSectionHeader(
                                        title = headerText,
                                        currentSort = sortOrder,
                                        onSortChange = viewModel::onSortOrderChange
                                    )
                                }

                                if (searchQuery.isNotBlank()) {
                                    item(key = "search_tibbe_nabawi_suggestion") {
                                        Surface(
                                            color = Color(0xFF1B6B46).copy(alpha = 0.08f),
                                            shape = RoundedCornerShape(12.dp),
                                            border = onePxBorder(Color(0xFF1B6B46).copy(alpha = 0.35f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                                .clickable { onTibbeNabawiClick() }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text("🌿", fontSize = 18.sp)
                                                    Spacer(Modifier.width(8.dp))
                                                    Column {
                                                        Text(
                                                            text = "তিব্বে নববীতে \"$searchQuery\" এর ফলাফল দেখুন",
                                                            fontSize = 13.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF1B6B46)
                                                        )
                                                        Text(
                                                            text = "হাদিস ও সুন্নাহভিত্তিক নির্ভরযোগ্য পথ্য কালেকশন",
                                                            fontSize = 11.sp,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                                Text("→", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B6B46))
                                            }
                                        }
                                    }
                                }

                                if (articles.isEmpty() && searchQuery.isNotBlank()) {
                                    item(key = "empty_state") {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(48.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("🔍", fontSize = 48.sp)
                                                Spacer(Modifier.height(8.dp))
                                                Text(
                                                    "\"$searchQuery\" এর জন্য কোনো ফলাফল পাওয়া যায়নি",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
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
                                                    .padding(vertical = 12.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(18.dp),
                                                        strokeWidth = 2.dp,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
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
            .padding(horizontal = 14.dp),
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
            Text(title, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                        contentDescription = null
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
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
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
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "পাসওয়ার্ড কমপক্ষে ১০ অক্ষরের হতে হবে। এতে বড় হাতের ও ছোট হাতের ইংরেজি অক্ষর এবং একটি সংখ্যা থাকতে হবে। সেটআপ শেষে একটি রিকভারি কোড শুধু একবার দেখানো হবে।",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(10.dp)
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
                                        contentDescription = null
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
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "রিকভারি কোড দিয়ে পাসওয়ার্ড রিসেট করলে পুরনো রিকভারি কোড সঙ্গে সঙ্গে অকার্যকর হবে এবং নতুন একটি রিকভারি কোড শুধু একবার দেখানো হবে।",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(10.dp)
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
                                        contentDescription = null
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
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "এই রিকভারি কোডটি শুধু এই একবারই দেখানো হবে। এখনই নিরাপদ স্থানে লিখে রাখুন। এটি হারালে আর দেখা যাবে না।",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            border = onePxBorder(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = generatedRecoveryCode,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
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
                        color = Color.White,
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
        shape = RoundedCornerShape(28.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedTextColor = Color(0xFF1A1A1A),
            unfocusedTextColor = Color(0xFF1A1A1A),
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
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                    borderWidth = com.health.knowledge.ui.theme.onePxDp(),
                    selectedBorderWidth = com.health.knowledge.ui.theme.onePxDp()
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
                    borderWidth = com.health.knowledge.ui.theme.onePxDp(),
                    selectedBorderWidth = com.health.knowledge.ui.theme.onePxDp()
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
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = onePxBorder(
            when {
                article.isPinned -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                article.isMine && !article.isReviewed -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                article.isMine && !article.isReviewed -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f).solidOverSurface()
                article.isPinned -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f).solidOverSurface()
                else -> MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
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
                        .clip(RoundedCornerShape(12.dp))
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
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (article.isMine) {
                            if (!article.isReviewed && !article.isDraft) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondary,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        "⏳ আপনার পোস্ট • পেন্ডিং",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else if (article.isReviewed) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        "✅ আপনার পোস্ট",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        if (article.isPinned) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    "📌 পিন করা",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        if (article.syncedFromFirebase) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondary,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    "নতুন",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondary
                                )
                            }
                        }
                        if (article.userNote.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    "📓 নোট",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isAdminMode) {
                            IconButton(
                                onClick = onPinToggle,
                                modifier = Modifier.size(28.dp)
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
                                modifier = Modifier.size(28.dp)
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
                            modifier = Modifier.size(28.dp)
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
                    text = article.title,
                    fontFamily = com.health.knowledge.ui.theme.SolaimanLipi,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 25.sp,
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
                        text = article.title,
                        fontFamily = com.health.knowledge.ui.theme.SolaimanLipi,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 25.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onBookmarkToggle,
                        modifier = Modifier
                            .size(26.dp)
                            .padding(start = 4.dp)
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
                text = article.content,
                fontFamily = com.health.knowledge.ui.theme.SolaimanLipi,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            if (article.source.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    border = onePxBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    Text(
                        text = "📚 সূত্র: ${article.source}",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Global Verification Button ("পরীক্ষিত" — opens attestation popup)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (article.isVerified)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = onePxBorder(
                            if (article.isVerified) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onVerifyClick)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (article.isVerified) "✅" else "☑️",
                                fontSize = 12.sp
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (article.verifiedCount > 0) "পরীক্ষিত (${article.verifiedCount})" else "পরীক্ষিত",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (article.isVerified) FontWeight.Bold else FontWeight.Medium,
                                color = if (article.isVerified) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Reaction Button
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (article.isReacted)
                            Color(0xFFFFEBEE)
                        else
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = onePxBorder(
                            if (article.isReacted) Color(0xFFD32F2F).copy(alpha = 0.35f)
                            else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onReactionClick)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (article.isReacted) "❤️" else "🤍",
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = article.reactions.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (article.isReacted) FontWeight.Bold else FontWeight.Normal,
                                color = if (article.isReacted) Color(0xFFD32F2F) else MaterialTheme.colorScheme.onSurfaceVariant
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
        shape = RoundedCornerShape(10.dp),
        border = onePxBorder()
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            softWrap = false,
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
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        if (articles.isEmpty()) {
            item(key = "empty_bookmarks") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(48.dp),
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Surface(
                modifier = Modifier
                    .size(96.dp)
                    .graphicsLayer(scaleX = scale, scaleY = scale, alpha = alpha),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("🌿", fontSize = 44.sp)
                }
            }

            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 3.dp,
                modifier = Modifier.size(38.dp)
            )

            Text(
                text = "স্বাস্থ্য জ্ঞান প্রস্তুত হচ্ছে...",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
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
            shape = RoundedCornerShape(20.dp),
            border = onePxBorder(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .fillMaxHeight(0.92f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("✍️", fontSize = 22.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "নতুন স্বাস্থ্যতথ্য পোস্ট করুন",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss, enabled = !isSubmitting) {
                        Icon(Icons.Default.Close, null)
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp),
                    border = onePxBorder(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        text = "ℹ️ আপনার পোস্টটি পর্যালোচনার জন্য জমা হবে। অ্যাডমিন অনুমোদন (Approve) করার পর এটি সবার কাছে প্রকাশিত হবে।",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("শিরোনাম *") },
                            placeholder = { Text("যেমন: গ্যাস্ট্রিক দূর করার সহজ ঘরোয়া উপায়") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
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
                            shape = RoundedCornerShape(12.dp),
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
                            shape = RoundedCornerShape(12.dp),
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
                            shape = RoundedCornerShape(12.dp),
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
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                    }

                    item {
                        Text(
                            "ক্যাটাগরি নির্বাচন করুন:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                                        borderWidth = com.health.knowledge.ui.theme.onePxDp(),
                                        selectedBorderWidth = com.health.knowledge.ui.theme.onePxDp()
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
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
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
    val emeraldPrimary = Color(0xFF1B6B46)
    val cardBg = emeraldPrimary.copy(alpha = 0.08f).solidOverSurface()
    val borderColor = emeraldPrimary.copy(alpha = 0.35f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onOpenTibbeNabawi() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = onePxBorder(borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = emeraldPrimary.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = "🌿", fontSize = 22.sp)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "তিব্বে নববী",
                        fontFamily = com.health.knowledge.ui.theme.SolaimanLipi,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "হাদিস ও সুন্নাহভিত্তিক স্বাস্থ্য, ভেষজ ও রোগের চিকিৎসা",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
                        text = "→",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = emeraldPrimary
                    )
                }
            }
        }
    }
}
