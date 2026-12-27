package com.health.knowledge

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.health.knowledge.habit.HabitAlarmReceiver
import com.health.knowledge.habit.HabitAudioManager
import com.health.knowledge.sync.DailyTipNotificationWorker
import com.health.knowledge.sync.PregnancyNotificationScheduler
import com.health.knowledge.sync.SyncWorker
import com.health.knowledge.ui.admin.AdminScreen
import com.health.knowledge.ui.detail.DetailScreen
import com.health.knowledge.ui.habit.HabitReminderScreen
import com.health.knowledge.ui.home.HomeScreen
import com.health.knowledge.ui.pregnancy.PregnancyPlannerScreen
import com.health.knowledge.ui.tibbenabawi.TibbeNabawiDetailScreen
import com.health.knowledge.ui.tibbenabawi.TibbeNabawiScreen
import com.health.knowledge.ui.theme.HealthKnowledgeTheme
import com.health.knowledge.util.HealthNotificationHelper
import com.health.knowledge.util.UserPreferencesManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import android.net.Uri

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var prefsManager: UserPreferencesManager

    @Inject
    lateinit var habitAudioManager: HabitAudioManager

    @Inject
    lateinit var pregnancyNotificationScheduler: PregnancyNotificationScheduler

    private val targetArticleIdState = mutableStateOf<Int?>(null)
    private val targetTibbeIdState = mutableStateOf<Int?>(null)
    private val openHabitModuleState = mutableStateOf(false)
    private val openPregnancyDashboardState = mutableStateOf(false)
    private val openSmoronikaItemIdState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Notification Channels and Subscribe to "all_users" push topic
        HealthNotificationHelper.createChannels(this)
        HabitAlarmReceiver.ensureHabitChannels(this)
        HealthNotificationHelper.subscribeToAllUsersTopic()

        // Schedule background sync every 6 hours (only when internet available)
        SyncWorker.schedule(this)
        // Incremental check for new posts on fresh launch (throttled to avoid redundant work on config changes/reopens)
        if (savedInstanceState == null) {
            val syncPrefs = getSharedPreferences("sync_prefs", MODE_PRIVATE)
            val lastSync = syncPrefs.getLong("last_sync_timestamp", 0L)
            val fifteenMinutesMs = 15 * 60 * 1000L
            if (lastSync == 0L || System.currentTimeMillis() - lastSync >= fifteenMinutesMs) {
                SyncWorker.syncNow(this)
            }
        }
        // Schedule daily health tip reminder if enabled (default 8:00 AM or user-customized)
        DailyTipNotificationWorker.scheduleOrCancel(
            context = this,
            enabled = prefsManager.dailyReminderEnabled.value,
            targetHour = prefsManager.dailyReminderHour.value,
            targetMinute = prefsManager.dailyReminderMinute.value
        )
        // Schedule pregnancy emotional notifications (daily স্মরণিকা tip + new-week news)
        pregnancyNotificationScheduler.scheduleAll()

        val initialId = intent?.getIntExtra("open_article_id", -1) ?: -1
        val initialTibbeId = intent?.getIntExtra("open_tibbe_id", -1) ?: -1
        if (initialTibbeId > 0) {
            targetTibbeIdState.value = initialTibbeId
        } else if (initialId < -1) {
            targetTibbeIdState.value = -initialId
        } else if (initialId > 0) {
            targetArticleIdState.value = initialId
        }
        if (intent?.getBooleanExtra("open_habit_module", false) == true) {
            // Tapping a habit notification opens the app: stop alert audio immediately
            habitAudioManager.stopAllAlertAudio()
            openHabitModuleState.value = true
        }
        val initialSmoronikaItemId = intent?.getStringExtra(
            com.health.knowledge.util.PregnancyNotificationHelper.EXTRA_OPEN_SMORONIKA_ITEM_ID
        )
        if (!initialSmoronikaItemId.isNullOrBlank()) {
            // Tapping the daily স্মরণিকা tip opens that item; any alert audio stops immediately.
            habitAudioManager.stopAllAlertAudio()
            openSmoronikaItemIdState.value = initialSmoronikaItemId
        }
        if (intent?.getBooleanExtra(
                com.health.knowledge.util.PregnancyNotificationHelper.EXTRA_OPEN_PREGNANCY_DASHBOARD,
                false
            ) == true
        ) {
            habitAudioManager.stopAllAlertAudio()
            openPregnancyDashboardState.value = true
        }

        setContent {
            val themeMode by prefsManager.themeMode.collectAsState()

            HealthKnowledgeTheme(themeMode = themeMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()
                    val targetId by targetArticleIdState
                    val targetTibbeId by targetTibbeIdState
                    val openHabitModule by openHabitModuleState
                    val openPregnancyDashboard by openPregnancyDashboardState
                    val openSmoronikaItemId by openSmoronikaItemIdState

                    LaunchedEffect(targetId) {
                        targetId?.let { id ->
                            if (id > 0) {
                                navController.navigate("detail/$id")
                                targetArticleIdState.value = null
                            }
                        }
                    }

                    LaunchedEffect(targetTibbeId) {
                        targetTibbeId?.let { id ->
                            if (id > 0) {
                                navController.navigate("tibbe_nabawi_detail/$id")
                                targetTibbeIdState.value = null
                            }
                        }
                    }

                    LaunchedEffect(openHabitModule) {
                        if (openHabitModule) {
                            navController.navigate("habit_reminder")
                            openHabitModuleState.value = false
                        }
                    }

                    LaunchedEffect(openPregnancyDashboard) {
                        if (openPregnancyDashboard) {
                            navController.navigate("pregnancy_planner")
                            openPregnancyDashboardState.value = false
                        }
                    }

                    LaunchedEffect(openSmoronikaItemId) {
                        if (!openSmoronikaItemId.isNullOrBlank()) {
                            navController.navigate("pregnancy_planner")
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        enterTransition = {
                            slideInHorizontally(
                                initialOffsetX = { fullWidth -> fullWidth },
                                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
                            ) + fadeIn(animationSpec = tween(durationMillis = 280))
                        },
                        exitTransition = {
                            slideOutHorizontally(
                                targetOffsetX = { fullWidth -> -fullWidth / 4 },
                                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
                            ) + fadeOut(animationSpec = tween(durationMillis = 220))
                        },
                        popEnterTransition = {
                            slideInHorizontally(
                                initialOffsetX = { fullWidth -> -fullWidth / 4 },
                                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
                            ) + fadeIn(animationSpec = tween(durationMillis = 280))
                        },
                        popExitTransition = {
                            slideOutHorizontally(
                                targetOffsetX = { fullWidth -> fullWidth },
                                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
                            ) + fadeOut(animationSpec = tween(durationMillis = 260))
                        }
                    ) {
                        composable("home") {
                            HomeScreen(
                                onArticleClick = { id ->
                                    if (id < 0) {
                                        navController.navigate("tibbe_nabawi_detail/${-id}")
                                    } else {
                                        navController.navigate("detail/$id")
                                    }
                                },
                                onAdminClick = {
                                    navController.navigate("admin")
                                },
                                onHabitReminderClick = {
                                    navController.navigate("habit_reminder")
                                },
                                onPregnancyPlannerClick = {
                                    navController.navigate("pregnancy_planner")
                                },
                                onTibbeNabawiClick = { query ->
                                    if (query.isBlank()) {
                                        navController.navigate("tibbe_nabawi")
                                    } else {
                                        navController.navigate("tibbe_nabawi?query=${Uri.encode(query)}")
                                    }
                                }
                            )
                        }

                        composable(
                            route = "tibbe_nabawi?query={query}",
                            arguments = listOf(navArgument("query") {
                                type = NavType.StringType
                                defaultValue = ""
                            })
                        ) { backStackEntry ->
                            val initialQuery = backStackEntry.arguments?.getString("query").orEmpty()
                            TibbeNabawiScreen(
                                onBack = { navController.popBackStack() },
                                onPostClick = { id ->
                                    navController.navigate("tibbe_nabawi_detail/$id")
                                },
                                initialQuery = initialQuery
                            )
                        }

                        composable(
                            route = "tibbe_nabawi_detail/{id}",
                            arguments = listOf(navArgument("id") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getInt("id") ?: 1
                            TibbeNabawiDetailScreen(
                                postId = id,
                                onBack = { navController.popBackStack() },
                                onRelatedPostClick = { relatedId ->
                                    navController.navigate("tibbe_nabawi_detail/$relatedId")
                                }
                            )
                        }

                        composable("habit_reminder") {
                            HabitReminderScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("pregnancy_planner") {
                            PregnancyPlannerScreen(
                                onBack = { navController.popBackStack() },
                                onOpenHabitPlanner = {
                                    navController.navigate("habit_reminder")
                                },
                                onArticleClick = { id ->
                                    navController.navigate("detail/$id")
                                },
                                onAdminClick = {
                                    navController.navigate("admin")
                                },
                                initialSmoronikaItemId = openSmoronikaItemId,
                                onInitialSmoronikaConsumed = { openSmoronikaItemIdState.value = null }
                            )
                        }

                        composable(
                            route = "detail/{articleId}",
                            arguments = listOf(navArgument("articleId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val articleId = backStackEntry.arguments?.getInt("articleId") ?: return@composable
                            DetailScreen(
                                articleId = articleId,
                                onBack = { navController.popBackStack() },
                                onRelatedArticleClick = { relatedId ->
                                    navController.navigate("detail/$relatedId")
                                }
                            )
                        }

                        composable("admin") {
                            AdminScreen(onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val id = intent.getIntExtra("open_article_id", -1)
        val tibbeId = intent.getIntExtra("open_tibbe_id", -1)
        if (tibbeId > 0) {
            targetTibbeIdState.value = tibbeId
        } else if (id < -1) {
            targetTibbeIdState.value = -id
        } else if (id > 0) {
            targetArticleIdState.value = id
        }
        if (intent.getBooleanExtra("open_habit_module", false)) {
            habitAudioManager.stopAllAlertAudio()
            openHabitModuleState.value = true
        }
        val smoronikaItemId = intent.getStringExtra(
            com.health.knowledge.util.PregnancyNotificationHelper.EXTRA_OPEN_SMORONIKA_ITEM_ID
        )
        if (!smoronikaItemId.isNullOrBlank()) {
            habitAudioManager.stopAllAlertAudio()
            openSmoronikaItemIdState.value = smoronikaItemId
        }
        if (intent.getBooleanExtra(
                com.health.knowledge.util.PregnancyNotificationHelper.EXTRA_OPEN_PREGNANCY_DASHBOARD,
                false
            )
        ) {
            habitAudioManager.stopAllAlertAudio()
            openPregnancyDashboardState.value = true
        }
    }

    override fun onDestroy() {
        if (isFinishing) {
            prefsManager.lockAdminMode()
        }
        super.onDestroy()
    }
}
