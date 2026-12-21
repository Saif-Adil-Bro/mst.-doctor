package com.health.knowledge.util

import android.content.Context
import android.provider.Settings
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.health.knowledge.habit.HabitDateAndReportEngine
import com.health.knowledge.pregnancy.KickSession
import com.health.knowledge.pregnancy.PeriodCycleEntry
import com.health.knowledge.pregnancy.PregnancyNote
import com.health.knowledge.pregnancy.PregnancyWeightEntry
import com.health.knowledge.security.AdminCredentialManager
import com.health.knowledge.security.AdminCredentialStorage
import com.health.knowledge.security.AdminLoginOutcome
import com.health.knowledge.security.AdminPasswordChangeOutcome
import com.health.knowledge.security.AdminResetOutcome
import com.health.knowledge.security.AdminSetupOutcome
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs = context.getSharedPreferences("health_user_prefs", Context.MODE_PRIVATE)

    // ── FONT SIZE (Post View Page) ───────────────────────────────────────────
    private val _fontSizeSp = MutableStateFlow(prefs.getFloat(KEY_FONT_SIZE, DEFAULT_FONT_SIZE))
    val fontSizeSp: StateFlow<Float> = _fontSizeSp.asStateFlow()

    fun increaseFontSize() {
        val next = (_fontSizeSp.value + 2f).coerceAtMost(MAX_FONT_SIZE)
        saveFontSize(next)
    }

    fun decreaseFontSize() {
        val next = (_fontSizeSp.value - 2f).coerceAtLeast(MIN_FONT_SIZE)
        saveFontSize(next)
    }

    fun resetFontSize() {
        saveFontSize(DEFAULT_FONT_SIZE)
    }

    private fun saveFontSize(size: Float) {
        _fontSizeSp.value = size
        prefs.edit().putFloat(KEY_FONT_SIZE, size).apply()
    }

    // ── READING THEME MODE ("system" | "light" | "sepia" | "dark") ───────────
    private val _themeMode = MutableStateFlow(prefs.getString(KEY_THEME_MODE, THEME_SYSTEM) ?: THEME_SYSTEM)
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    fun setThemeMode(mode: String) {
        _themeMode.value = mode
        prefs.edit().putString(KEY_THEME_MODE, mode).apply()
    }

    fun cycleThemeMode(): String {
        val next = when (_themeMode.value) {
            THEME_SYSTEM -> THEME_LIGHT
            THEME_LIGHT -> THEME_SEPIA
            THEME_SEPIA -> THEME_DARK
            else -> THEME_SYSTEM
        }
        setThemeMode(next)
        return next
    }

    // ── SORT ORDER ("newest" | "popular" | "oldest") — Default: NEWEST FIRST ─
    private val _sortOrder = MutableStateFlow(prefs.getString(KEY_SORT_ORDER, SORT_NEWEST) ?: SORT_NEWEST)
    val sortOrder: StateFlow<String> = _sortOrder.asStateFlow()

    fun setSortOrder(order: String) {
        _sortOrder.value = order
        prefs.edit().putString(KEY_SORT_ORDER, order).apply()
    }

    // ── DAILY HEALTH TIP REMINDER ────────────────────────────────────────────
    private val _dailyReminderEnabled = MutableStateFlow(prefs.getBoolean(KEY_DAILY_REMINDER, true))
    val dailyReminderEnabled: StateFlow<Boolean> = _dailyReminderEnabled.asStateFlow()

    fun setDailyReminderEnabled(enabled: Boolean) {
        _dailyReminderEnabled.value = enabled
        prefs.edit().putBoolean(KEY_DAILY_REMINDER, enabled).apply()
    }

    private val _dailyReminderHour = MutableStateFlow(prefs.getInt(KEY_DAILY_REMINDER_HOUR, DEFAULT_REMINDER_HOUR))
    val dailyReminderHour: StateFlow<Int> = _dailyReminderHour.asStateFlow()

    private val _dailyReminderMinute = MutableStateFlow(prefs.getInt(KEY_DAILY_REMINDER_MINUTE, DEFAULT_REMINDER_MINUTE))
    val dailyReminderMinute: StateFlow<Int> = _dailyReminderMinute.asStateFlow()

    fun setDailyReminderTime(hour: Int, minute: Int) {
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        _dailyReminderHour.value = safeHour
        _dailyReminderMinute.value = safeMinute
        prefs.edit()
            .putInt(KEY_DAILY_REMINDER_HOUR, safeHour)
            .putInt(KEY_DAILY_REMINDER_MINUTE, safeMinute)
            .apply()
    }

    fun getFormattedReminderTime(): String {
        return formatReminderTime(_dailyReminderHour.value, _dailyReminderMinute.value)
    }

    fun formatReminderTime(hour: Int, minute: Int): String {
        val period = when (hour) {
            in 5..11 -> "সকাল"
            in 12..14 -> "দুপুর"
            in 15..17 -> "বিকাল"
            in 18..19 -> "সন্ধ্যা"
            else -> "রাত"
        }
        val h12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        val amPm = if (hour < 12) "AM" else "PM"
        fun toBn(n: Int): String {
            val s = "%02d".format(n)
            return s.map { ch ->
                when (ch) {
                    '0' -> '০'
                    '1' -> '১'
                    '2' -> '২'
                    '3' -> '৩'
                    '4' -> '৪'
                    '5' -> '৫'
                    '6' -> '৬'
                    '7' -> '৭'
                    '8' -> '৮'
                    '9' -> '৯'
                    else -> ch
                }
            }.joinToString("")
        }
        return "$period ${toBn(h12)}:${toBn(minute)} ($amPm)"
    }

    private val _dailyTipOffset = MutableStateFlow(0)
    val dailyTipOffset: StateFlow<Int> = _dailyTipOffset.asStateFlow()

    fun nextDailyTip() {
        _dailyTipOffset.value += 1
    }

    // ── ADMIN AUTHENTICATION (PBKDF2 salted hashes, lockout, forced change) ───
    private val _isAdminMode = MutableStateFlow(prefs.getBoolean(KEY_ADMIN_UNLOCKED, false))
    val isAdminMode: StateFlow<Boolean> = _isAdminMode.asStateFlow()

    private val credentialStorage = object : AdminCredentialStorage {
        override fun getString(key: String): String? = prefs.getString(key, null)
        override fun putString(key: String, value: String) {
            prefs.edit().putString(key, value).apply()
        }
        override fun remove(key: String) {
            prefs.edit().remove(key).apply()
        }
        override fun getInt(key: String, defaultValue: Int): Int = prefs.getInt(key, defaultValue)
        override fun putInt(key: String, value: Int) {
            prefs.edit().putInt(key, value).apply()
        }
        override fun getLong(key: String, defaultValue: Long): Long = prefs.getLong(key, defaultValue)
        override fun putLong(key: String, value: Long) {
            prefs.edit().putLong(key, value).apply()
        }
    }

    private val adminCredentials = AdminCredentialManager(credentialStorage)

    fun isAdminSetupRequired(): Boolean = adminCredentials.isSetupRequired()

    fun requiresAdminPasswordChange(): Boolean = adminCredentials.requiresPasswordChange()

    fun adminLockRemainingMillis(): Long = adminCredentials.lockRemainingMillis()

    fun verifyAdminPassword(inputPassword: String): AdminLoginOutcome =
        adminCredentials.verifyPassword(inputPassword)

    fun completeFirstRunAdminSetup(newPassword: String): AdminSetupOutcome =
        adminCredentials.completeFirstRunSetup(newPassword)

    fun completeForcedAdminPasswordChange(newPassword: String): AdminSetupOutcome =
        adminCredentials.completeForcedPasswordChange(newPassword)

    fun resetAdminPasswordWithRecovery(inputRecoveryCode: String, newPassword: String): AdminResetOutcome =
        adminCredentials.resetPasswordWithRecovery(inputRecoveryCode, newPassword)

    fun changeAdminCredentials(newPassword: String, newRecoveryCode: String = ""): AdminPasswordChangeOutcome =
        adminCredentials.changePassword(newPassword, newRecoveryCode)

    fun adoptRemoteAdminCredentials(remotePasswordHash: String?, remoteRecoveryHash: String?) {
        adminCredentials.adoptRemoteCredentials(remotePasswordHash, remoteRecoveryHash)
    }

    fun getAdminPasswordHashForSync(): String? = adminCredentials.currentPasswordHashForSync()

    fun getAdminRecoveryHashForSync(): String? = adminCredentials.currentRecoveryHashForSync()

    fun unlockAdminSession() {
        _isAdminMode.value = true
        prefs.edit().putBoolean(KEY_ADMIN_UNLOCKED, true).apply()
    }

    fun lockAdminMode() {
        _isAdminMode.value = false
        prefs.edit().putBoolean(KEY_ADMIN_UNLOCKED, false).apply()
    }

    // ── IP / DEVICE REACTION IDENTIFIER ──────────────────────────────────────
    /**
     * Resolves the client's public IP address (cached per network session)
     * and hashes it into a safe Firestore document key so each IP can react/verify once per post.
     * Falls back to unique device ID if offline.
     */
    suspend fun getClientIpHash(): String = withContext(Dispatchers.IO) {
        val cachedIp = prefs.getString(KEY_CACHED_IP, null)
        val lastIpFetch = prefs.getLong(KEY_IP_FETCH_TIME, 0L)
        val now = System.currentTimeMillis()

        if (!cachedIp.isNullOrBlank() && (now - lastIpFetch) < 30 * 60 * 1000L) {
            return@withContext sha256("ip_$cachedIp").take(24)
        }

        val fetchedIp = fetchPublicIp()
        val rawIdentifier = if (!fetchedIp.isNullOrBlank()) {
            prefs.edit()
                .putString(KEY_CACHED_IP, fetchedIp)
                .putLong(KEY_IP_FETCH_TIME, now)
                .apply()
            fetchedIp
        } else {
            cachedIp ?: getFallbackDeviceId()
        }
        sha256("ip_$rawIdentifier").take(24)
    }

    private fun fetchPublicIp(): String? {
        val endpoints = listOf(
            "https://api.ipify.org",
            "https://checkip.amazonaws.com"
        )
        for (endpoint in endpoints) {
            try {
                val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 1500
                    readTimeout = 1500
                    requestMethod = "GET"
                }
                if (conn.responseCode == 200) {
                    val ip = conn.inputStream.bufferedReader().use { it.readText() }.trim()
                    if (ip.isNotBlank() && ip.length <= 45) return ip
                }
            } catch (_: Exception) {
                // Ignore and try fallback
            }
        }
        return null
    }

    fun getDeviceAuthorId(): String {
        return getFallbackDeviceId()
    }

    fun getMySubmittedDocIds(): Set<String> {
        return prefs.getStringSet(KEY_MY_SUBMISSIONS, emptySet()) ?: emptySet()
    }

    fun addMySubmittedDocId(docIdOrKey: String) {
        if (docIdOrKey.isBlank()) return
        val current = getMySubmittedDocIds().toMutableSet()
        current.add(docIdOrKey.trim())
        prefs.edit().putStringSet(KEY_MY_SUBMISSIONS, current).apply()
    }

    fun isMySubmittedPost(postKey: String, firebaseDocId: String): Boolean {
        val mine = getMySubmittedDocIds()
        return (postKey.isNotBlank() && postKey in mine) ||
               (firebaseDocId.isNotBlank() && firebaseDocId in mine)
    }

    private fun getFallbackDeviceId(): String {
        val existing = prefs.getString(KEY_DEVICE_FALLBACK_ID, null)
        if (!existing.isNullOrBlank()) return existing
        val androidId = try {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        } catch (_: Exception) {
            null
        }
        val finalId = if (!androidId.isNullOrBlank()) androidId else UUID.randomUUID().toString()
        prefs.edit().putString(KEY_DEVICE_FALLBACK_ID, finalId).apply()
        return finalId
    }

    // ── SMART HABIT SLEEP WINDOW (DND PROTECTION: Default 23:00 to 06:30) ───
    private val _habitSleepDndEnabled = MutableStateFlow(prefs.getBoolean(KEY_HABIT_SLEEP_DND, true))
    val habitSleepDndEnabled: StateFlow<Boolean> = _habitSleepSleepFlow()
    private fun _habitSleepSleepFlow(): StateFlow<Boolean> = _habitSleepDndEnabled.asStateFlow()

    private val _habitSleepStartHour = MutableStateFlow(prefs.getInt(KEY_HABIT_SLEEP_START_H, 23))
    val habitSleepStartHour: StateFlow<Int> = _habitSleepStartHour.asStateFlow()

    private val _habitSleepStartMinute = MutableStateFlow(prefs.getInt(KEY_HABIT_SLEEP_START_M, 0))
    val habitSleepStartMinute: StateFlow<Int> = _habitSleepStartMinute.asStateFlow()

    private val _habitSleepEndHour = MutableStateFlow(prefs.getInt(KEY_HABIT_SLEEP_END_H, 6))
    val habitSleepEndHour: StateFlow<Int> = _habitSleepEndHour.asStateFlow()

    private val _habitSleepEndMinute = MutableStateFlow(prefs.getInt(KEY_HABIT_SLEEP_END_M, 30))
    val habitSleepEndMinute: StateFlow<Int> = _habitSleepEndMinute.asStateFlow()

    fun setHabitSleepDndEnabled(enabled: Boolean) {
        _habitSleepDndEnabled.value = enabled
        prefs.edit().putBoolean(KEY_HABIT_SLEEP_DND, enabled).apply()
    }

    fun setHabitSleepWindow(startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) {
        val sh = startHour.coerceIn(0, 23)
        val sm = startMinute.coerceIn(0, 59)
        val eh = endHour.coerceIn(0, 23)
        val em = endMinute.coerceIn(0, 59)
        _habitSleepStartHour.value = sh
        _habitSleepStartMinute.value = sm
        _habitSleepEndHour.value = eh
        _habitSleepEndMinute.value = em
        prefs.edit()
            .putInt(KEY_HABIT_SLEEP_START_H, sh)
            .putInt(KEY_HABIT_SLEEP_START_M, sm)
            .putInt(KEY_HABIT_SLEEP_END_H, eh)
            .putInt(KEY_HABIT_SLEEP_END_M, em)
            .apply()
    }

    // ── PREGNANCY EMOTIONAL NOTIFICATIONS ───────────────────────────────────
    private val _pregnancyDailyTipEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_PREG_NOTIF_DAILY_TIP_ENABLED, true)
    )
    val pregnancyDailyTipEnabled: StateFlow<Boolean> = _pregnancyDailyTipEnabled.asStateFlow()

    private val _pregnancyDailyTipTtsEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_PREG_NOTIF_DAILY_TIP_TTS_ENABLED, true)
    )
    val pregnancyDailyTipTtsEnabled: StateFlow<Boolean> = _pregnancyDailyTipTtsEnabled.asStateFlow()

    private val _pregnancyDailyTipHour = MutableStateFlow(
        prefs.getInt(KEY_PREG_NOTIF_DAILY_TIP_HOUR, DEFAULT_PREG_DAILY_TIP_HOUR).coerceIn(0, 23)
    )
    val pregnancyDailyTipHour: StateFlow<Int> = _pregnancyDailyTipHour.asStateFlow()

    private val _pregnancyDailyTipMinute = MutableStateFlow(
        prefs.getInt(KEY_PREG_NOTIF_DAILY_TIP_MINUTE, 0).coerceIn(0, 59)
    )
    val pregnancyDailyTipMinute: StateFlow<Int> = _pregnancyDailyTipMinute.asStateFlow()

    private val _pregnancyWeekNotificationEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_PREG_NOTIF_WEEK_ENABLED, true)
    )
    val pregnancyWeekNotificationEnabled: StateFlow<Boolean> = _pregnancyWeekNotificationEnabled.asStateFlow()

    private val _pregnancyWeekNotificationHour = MutableStateFlow(
        prefs.getInt(KEY_PREG_NOTIF_WEEK_HOUR, DEFAULT_PREG_WEEK_HOUR).coerceIn(0, 23)
    )
    val pregnancyWeekNotificationHour: StateFlow<Int> = _pregnancyWeekNotificationHour.asStateFlow()

    private val _pregnancyWeekNotificationMinute = MutableStateFlow(
        prefs.getInt(KEY_PREG_NOTIF_WEEK_MINUTE, 0).coerceIn(0, 59)
    )
    val pregnancyWeekNotificationMinute: StateFlow<Int> = _pregnancyWeekNotificationMinute.asStateFlow()

    private val _pregnancyMedicineEmotionalEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_PREG_NOTIF_MED_EMOTIONAL_ENABLED, true)
    )
    val pregnancyMedicineEmotionalEnabled: StateFlow<Boolean> = _pregnancyMedicineEmotionalEnabled.asStateFlow()

    private val _pregnancyTipShownIds = MutableStateFlow(
        prefs.getStringSet(KEY_PREG_NOTIF_TIP_SHOWN_IDS, emptySet())?.toSet() ?: emptySet()
    )
    val pregnancyTipShownIds: StateFlow<Set<String>> = _pregnancyTipShownIds.asStateFlow()

    private val _pregnancyLastNotifiedWeek = MutableStateFlow(
        prefs.getInt(KEY_PREG_NOTIF_LAST_WEEK, 0)
    )
    val pregnancyLastNotifiedWeek: StateFlow<Int> = _pregnancyLastNotifiedWeek.asStateFlow()

    fun setPregnancyDailyTipEnabled(enabled: Boolean) {
        _pregnancyDailyTipEnabled.value = enabled
        prefs.edit().putBoolean(KEY_PREG_NOTIF_DAILY_TIP_ENABLED, enabled).apply()
    }

    fun setPregnancyDailyTipTtsEnabled(enabled: Boolean) {
        _pregnancyDailyTipTtsEnabled.value = enabled
        prefs.edit().putBoolean(KEY_PREG_NOTIF_DAILY_TIP_TTS_ENABLED, enabled).apply()
    }

    fun setPregnancyDailyTipTime(hour: Int, minute: Int) {
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        _pregnancyDailyTipHour.value = safeHour
        _pregnancyDailyTipMinute.value = safeMinute
        prefs.edit()
            .putInt(KEY_PREG_NOTIF_DAILY_TIP_HOUR, safeHour)
            .putInt(KEY_PREG_NOTIF_DAILY_TIP_MINUTE, safeMinute)
            .apply()
    }

    fun setPregnancyWeekNotificationEnabled(enabled: Boolean) {
        _pregnancyWeekNotificationEnabled.value = enabled
        prefs.edit().putBoolean(KEY_PREG_NOTIF_WEEK_ENABLED, enabled).apply()
    }

    fun setPregnancyWeekNotificationTime(hour: Int, minute: Int) {
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        _pregnancyWeekNotificationHour.value = safeHour
        _pregnancyWeekNotificationMinute.value = safeMinute
        prefs.edit()
            .putInt(KEY_PREG_NOTIF_WEEK_HOUR, safeHour)
            .putInt(KEY_PREG_NOTIF_WEEK_MINUTE, safeMinute)
            .apply()
    }

    fun setPregnancyMedicineEmotionalEnabled(enabled: Boolean) {
        _pregnancyMedicineEmotionalEnabled.value = enabled
        prefs.edit().putBoolean(KEY_PREG_NOTIF_MED_EMOTIONAL_ENABLED, enabled).apply()
    }

    fun setPregnancyTipShownIds(ids: Set<String>) {
        val safe = ids.toSet()
        _pregnancyTipShownIds.value = safe
        prefs.edit().putStringSet(KEY_PREG_NOTIF_TIP_SHOWN_IDS, safe).apply()
    }

    fun setPregnancyLastNotifiedWeek(week: Int) {
        _pregnancyLastNotifiedWeek.value = week
        prefs.edit().putInt(KEY_PREG_NOTIF_LAST_WEEK, week).apply()
    }

    // ── PREGNANCY PLANNER ("প্রেগন্যান্সি — আগে ও পরে") ──────────────────────
    // No default dates: a new profile starts empty until the user picks dates.

    private val _pregnancyOnboarded = MutableStateFlow(
        prefs.getBoolean(KEY_PREGNANCY_ONBOARDED, false)
    )
    val pregnancyOnboarded: StateFlow<Boolean> = _pregnancyOnboarded.asStateFlow()

    private val _pregnancyGender = MutableStateFlow(
        prefs.getString(KEY_PREGNANCY_GENDER, GENDER_FEMALE) ?: GENDER_FEMALE
    )
    val pregnancyGender: StateFlow<String> = _pregnancyGender.asStateFlow()

    private val _pregnancyStageMode = MutableStateFlow(
        prefs.getString(KEY_PREGNANCY_STAGE_MODE, STAGE_POST_CONCEPTION) ?: STAGE_POST_CONCEPTION
    )
    val pregnancyStageMode: StateFlow<String> = _pregnancyStageMode.asStateFlow()

    private val _pregnancyStartMillis = MutableStateFlow(
        prefs.getLong(KEY_PREGNANCY_START_MILLIS, 0L)
    )
    val pregnancyStartMillis: StateFlow<Long> = _pregnancyStartMillis.asStateFlow()

    private val _pregnancyPeriodEndMillis = MutableStateFlow(
        prefs.getLong(KEY_PREGNANCY_PERIOD_END_MILLIS, 0L)
    )
    val pregnancyPeriodEndMillis: StateFlow<Long> = _pregnancyPeriodEndMillis.asStateFlow()

    private val _pregnancyDeliveryMillis = MutableStateFlow(
        prefs.getLong(KEY_PREGNANCY_DELIVERY_MILLIS, 0L)
    )
    val pregnancyDeliveryMillis: StateFlow<Long> = _pregnancyDeliveryMillis.asStateFlow()

    private val _pregnancyDeliveryType = MutableStateFlow(
        prefs.getString(KEY_PREGNANCY_DELIVERY_TYPE, DELIVERY_TYPE_NORMAL) ?: DELIVERY_TYPE_NORMAL
    )
    val pregnancyDeliveryType: StateFlow<String> = _pregnancyDeliveryType.asStateFlow()

    private val _pregnancyBabyGender = MutableStateFlow(
        prefs.getString(KEY_PREGNANCY_BABY_GENDER, BABY_GENDER_UNSPECIFIED) ?: BABY_GENDER_UNSPECIFIED
    )
    val pregnancyBabyGender: StateFlow<String> = _pregnancyBabyGender.asStateFlow()

    private val _deliverySnoozeUntil = MutableStateFlow(
        prefs.getLong(KEY_PREGNANCY_DELIVERY_SNOOZE, 0L)
    )
    val deliverySnoozeUntil: StateFlow<Long> = _deliverySnoozeUntil.asStateFlow()

    private val _missedPeriodSnoozeUntil = MutableStateFlow(
        prefs.getLong(KEY_PREGNANCY_MISSED_PERIOD_SNOOZE, 0L)
    )
    val missedPeriodSnoozeUntil: StateFlow<Long> = _missedPeriodSnoozeUntil.asStateFlow()

    private val _pregnancyCycleDays = MutableStateFlow(
        prefs.getInt(KEY_PREGNANCY_CYCLE_DAYS, 28).coerceIn(18, 60)
    )
    val pregnancyCycleDays: StateFlow<Int> = _pregnancyCycleDays.asStateFlow()

    private val _pregnancySymptoms = MutableStateFlow<Set<String>>(
        prefs.getStringSet(KEY_PREGNANCY_SYMPTOMS, setOf("normal"))?.toSet()?.let { raw ->
            if ("normal" in raw && raw.size > 1) raw.filter { it != "normal" }.toSet() else raw.ifEmpty { setOf("normal") }
        } ?: setOf("normal")
    )
    val pregnancySymptoms: StateFlow<Set<String>> = _pregnancySymptoms.asStateFlow()

    private val _pregnancyCompletedChecks = MutableStateFlow<Set<String>>(
        prefs.getStringSet(KEY_PREGNANCY_CHECKS, emptySet())?.toSet() ?: emptySet()
    )
    val pregnancyCompletedChecks: StateFlow<Set<String>> = _pregnancyCompletedChecks.asStateFlow()

    private val gson = Gson()
    private val periodHistoryType = object : TypeToken<List<PeriodCycleEntry>>() {}.type

    private val _periodCycleHistory = MutableStateFlow<List<PeriodCycleEntry>>(loadInitialPeriodCycleHistory())
    val periodCycleHistory: StateFlow<List<PeriodCycleEntry>> = _periodCycleHistory.asStateFlow()

    private fun loadInitialPeriodCycleHistory(): List<PeriodCycleEntry> {
        val rawJson = prefs.getString(KEY_PREGNANCY_PERIOD_HISTORY_JSON, null)
        if (!rawJson.isNullOrBlank()) {
            return try {
                val parsed: List<PeriodCycleEntry>? = gson.fromJson(rawJson, periodHistoryType)
                parsed?.filter { it.startMillis > 0L }?.sortedBy { it.startMillis } ?: emptyList()
            } catch (_: Exception) {
                emptyList()
            }
        }
        // Auto-migrate existing single-cycle user data on first load if user is female & pre-conception (or periodEndMillis was saved)
        val onboarded = prefs.getBoolean(KEY_PREGNANCY_ONBOARDED, false)
        val gender = prefs.getString(KEY_PREGNANCY_GENDER, GENDER_FEMALE) ?: GENDER_FEMALE
        val stage = prefs.getString(KEY_PREGNANCY_STAGE_MODE, STAGE_POST_CONCEPTION) ?: STAGE_POST_CONCEPTION
        val existingStart = prefs.getLong(KEY_PREGNANCY_START_MILLIS, 0L)
        val existingEnd = prefs.getLong(KEY_PREGNANCY_PERIOD_END_MILLIS, 0L)
        if (onboarded && gender == GENDER_FEMALE && existingStart > 0L && (stage == STAGE_PRE_CONCEPTION || existingEnd > 0L)) {
            val cleanStart = HabitDateAndReportEngine.startOfDayMillis(existingStart)
            val cleanEnd = if (existingEnd >= cleanStart) HabitDateAndReportEngine.startOfDayMillis(existingEnd) else 0L
            val migrated = listOf(
                PeriodCycleEntry(
                    id = "cycle_$cleanStart",
                    startMillis = cleanStart,
                    endMillis = cleanEnd,
                    flowLevel = "মাঝারি (স্বাভাবিক)",
                    note = "",
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            prefs.edit().putString(KEY_PREGNANCY_PERIOD_HISTORY_JSON, gson.toJson(migrated)).apply()
            return migrated
        }
        return emptyList()
    }

    private fun persistPeriodCycleHistory(list: List<PeriodCycleEntry>, syncLatestPeriodFields: Boolean = true) {
        val sorted = list.filter { it.startMillis > 0L }.sortedBy { it.startMillis }
        _periodCycleHistory.value = sorted
        prefs.edit().putString(KEY_PREGNANCY_PERIOD_HISTORY_JSON, gson.toJson(sorted)).apply()

        if (syncLatestPeriodFields && _pregnancyStageMode.value == STAGE_PRE_CONCEPTION && sorted.isNotEmpty()) {
            val latest = sorted.last()
            _pregnancyStartMillis.value = latest.startMillis
            _pregnancyPeriodEndMillis.value = latest.endMillis
            prefs.edit()
                .putLong(KEY_PREGNANCY_START_MILLIS, latest.startMillis)
                .putLong(KEY_PREGNANCY_PERIOD_END_MILLIS, latest.endMillis)
                .apply()
        }
    }

    fun upsertPeriodCycleEntry(
        startMillis: Long,
        endMillis: Long,
        flowLevel: String = "মাঝারি (স্বাভাবিক)",
        note: String = "",
        entryId: String? = null
    ) {
        val cleanStart = HabitDateAndReportEngine.startOfDayMillis(startMillis)
        val cleanEnd = if (endMillis >= cleanStart) HabitDateAndReportEngine.startOfDayMillis(endMillis) else 0L
        val current = _periodCycleHistory.value.toMutableList()

        val matchIndex = when {
            !entryId.isNullOrBlank() -> current.indexOfFirst { it.id == entryId }
            else -> current.indexOfFirst { HabitDateAndReportEngine.isSameDay(it.startMillis, cleanStart) }
        }

        val resolvedId = if (matchIndex >= 0) current[matchIndex].id else (entryId?.takeIf { it.isNotBlank() } ?: "cycle_${cleanStart}_${UUID.randomUUID().toString().take(6)}")
        val entry = PeriodCycleEntry(
            id = resolvedId,
            startMillis = cleanStart,
            endMillis = cleanEnd,
            flowLevel = flowLevel.ifBlank { "মাঝারি (স্বাভাবিক)" },
            note = note.trim(),
            updatedAtMillis = System.currentTimeMillis()
        )
        if (matchIndex >= 0) {
            current[matchIndex] = entry
        } else {
            current.add(entry)
        }
        persistPeriodCycleHistory(current, syncLatestPeriodFields = true)
    }

    fun deletePeriodCycleEntry(entryId: String) {
        val updated = _periodCycleHistory.value.filterNot { it.id == entryId }
        persistPeriodCycleHistory(updated, syncLatestPeriodFields = true)
    }

    fun setPregnancyOnboarded(onboarded: Boolean) {
        _pregnancyOnboarded.value = onboarded
        prefs.edit().putBoolean(KEY_PREGNANCY_ONBOARDED, onboarded).apply()
    }

    fun setPregnancyGender(gender: String) {
        _pregnancyGender.value = gender
        prefs.edit().putString(KEY_PREGNANCY_GENDER, gender).apply()
    }

    fun setPregnancyStageMode(mode: String) {
        _pregnancyStageMode.value = mode
        prefs.edit().putString(KEY_PREGNANCY_STAGE_MODE, mode).apply()
    }

    fun setPregnancyStartMillis(startMillis: Long) {
        _pregnancyStartMillis.value = startMillis
        prefs.edit().putLong(KEY_PREGNANCY_START_MILLIS, startMillis).apply()
    }

    fun setPregnancyPeriodDates(startMillis: Long, endMillis: Long) {
        _pregnancyStartMillis.value = startMillis
        _pregnancyPeriodEndMillis.value = endMillis
        prefs.edit()
            .putLong(KEY_PREGNANCY_START_MILLIS, startMillis)
            .putLong(KEY_PREGNANCY_PERIOD_END_MILLIS, endMillis)
            .apply()
        if (startMillis > 0L && _pregnancyGender.value == GENDER_FEMALE) {
            upsertPeriodCycleEntry(startMillis = startMillis, endMillis = endMillis)
        }
    }

    fun recordNewPeriodCycle(newStartMillis: Long, newEndMillis: Long) {
        val previousStart = _pregnancyStartMillis.value
        if (previousStart > 0 && newStartMillis > previousStart) {
            val observedCycleDays = ((newStartMillis - previousStart) / 86_400_000L).toInt()
            if (observedCycleDays in 18..60) {
                // Update average cycle length dynamically
                val currentCycle = _pregnancyCycleDays.value
                val blendedCycle = ((currentCycle + observedCycleDays) / 2).coerceIn(18, 60)
                _pregnancyCycleDays.value = blendedCycle
                prefs.edit().putInt(KEY_PREGNANCY_CYCLE_DAYS, blendedCycle).apply()
            }
        }
        setPregnancyPeriodDates(newStartMillis, newEndMillis)
    }

    fun snoozeMissedPeriodPrompt(days: Int = 2) {
        val snoozeUntil = System.currentTimeMillis() + days * 86_400_000L
        _missedPeriodSnoozeUntil.value = snoozeUntil
        prefs.edit().putLong(KEY_PREGNANCY_MISSED_PERIOD_SNOOZE, snoozeUntil).apply()
    }

    fun snoozeDeliveryPrompt(days: Int = 3) {
        val snoozeUntil = System.currentTimeMillis() + days * 86_400_000L
        _deliverySnoozeUntil.value = snoozeUntil
        prefs.edit().putLong(KEY_PREGNANCY_DELIVERY_SNOOZE, snoozeUntil).apply()
    }

    fun transitionToPregnancyMode() {
        _pregnancyStageMode.value = STAGE_POST_CONCEPTION
        prefs.edit().putString(KEY_PREGNANCY_STAGE_MODE, STAGE_POST_CONCEPTION).apply()
    }

    fun transitionToPostpartumMode(
        deliveryMillis: Long,
        deliveryType: String = DELIVERY_TYPE_NORMAL,
        babyGender: String = BABY_GENDER_UNSPECIFIED
    ) {
        _pregnancyStageMode.value = STAGE_POSTPARTUM
        _pregnancyDeliveryMillis.value = deliveryMillis
        _pregnancyDeliveryType.value = deliveryType
        _pregnancyBabyGender.value = babyGender
        prefs.edit()
            .putString(KEY_PREGNANCY_STAGE_MODE, STAGE_POSTPARTUM)
            .putLong(KEY_PREGNANCY_DELIVERY_MILLIS, deliveryMillis)
            .putString(KEY_PREGNANCY_DELIVERY_TYPE, deliveryType)
            .putString(KEY_PREGNANCY_BABY_GENDER, babyGender)
            .apply()
    }

    fun setPregnancyCycleDays(days: Int) {
        val safeDays = days.coerceIn(18, 60)
        _pregnancyCycleDays.value = safeDays
        prefs.edit().putInt(KEY_PREGNANCY_CYCLE_DAYS, safeDays).apply()
    }

    fun togglePregnancySymptom(symptomId: String) {
        val current = _pregnancySymptoms.value.toMutableSet()
        if (symptomId == "normal") {
            current.clear()
            current.add("normal")
        } else {
            current.remove("normal")
            if (symptomId in current) {
                current.remove(symptomId)
            } else {
                current.add(symptomId)
            }
            if (current.isEmpty()) {
                current.add("normal")
            }
        }
        val immutable = current.toSet()
        _pregnancySymptoms.value = immutable
        prefs.edit().putStringSet(KEY_PREGNANCY_SYMPTOMS, immutable).apply()
    }

    fun savePregnancyProfileSetup(
        gender: String,
        stageMode: String,
        startMillis: Long,
        cycleDays: Int,
        symptoms: Set<String>,
        periodEndMillis: Long = 0L,
        deliveryMillis: Long = 0L,
        deliveryType: String = DELIVERY_TYPE_NORMAL,
        babyGender: String = BABY_GENDER_UNSPECIFIED
    ) {
        val safeDays = cycleDays.coerceIn(18, 60)
        val safeSymptoms = when {
            symptoms.isEmpty() -> setOf("normal")
            "normal" in symptoms && symptoms.size > 1 -> symptoms.filter { it != "normal" }.toSet()
            else -> symptoms.toSet()
        }
        _pregnancyGender.value = gender
        _pregnancyStageMode.value = stageMode
        _pregnancyStartMillis.value = startMillis
        _pregnancyPeriodEndMillis.value = periodEndMillis
        _pregnancyDeliveryMillis.value = deliveryMillis
        _pregnancyDeliveryType.value = deliveryType
        _pregnancyBabyGender.value = babyGender
        _pregnancyCycleDays.value = safeDays
        _pregnancySymptoms.value = safeSymptoms
        _pregnancyOnboarded.value = true

        prefs.edit()
            .putString(KEY_PREGNANCY_GENDER, gender)
            .putString(KEY_PREGNANCY_STAGE_MODE, stageMode)
            .putLong(KEY_PREGNANCY_START_MILLIS, startMillis)
            .putLong(KEY_PREGNANCY_PERIOD_END_MILLIS, periodEndMillis)
            .putLong(KEY_PREGNANCY_DELIVERY_MILLIS, deliveryMillis)
            .putString(KEY_PREGNANCY_DELIVERY_TYPE, deliveryType)
            .putString(KEY_PREGNANCY_BABY_GENDER, babyGender)
            .putInt(KEY_PREGNANCY_CYCLE_DAYS, safeDays)
            .putStringSet(KEY_PREGNANCY_SYMPTOMS, safeSymptoms)
            .putBoolean(KEY_PREGNANCY_ONBOARDED, true)
            .apply()

        if (gender == GENDER_FEMALE && startMillis > 0L && (stageMode == STAGE_PRE_CONCEPTION || periodEndMillis > 0L)) {
            upsertPeriodCycleEntry(startMillis = startMillis, endMillis = periodEndMillis)
        }
    }

    fun togglePregnancyCheckItem(itemKey: String) {
        val current = _pregnancyCompletedChecks.value.toMutableSet()
        if (itemKey in current) {
            current.remove(itemKey)
        } else {
            current.add(itemKey)
        }
        val immutable = current.toSet()
        _pregnancyCompletedChecks.value = immutable
        prefs.edit().putStringSet(KEY_PREGNANCY_CHECKS, immutable).apply()
    }

    // ── PREGNANCY DASHBOARD LOCAL TOOLS DATA ────────────────────────────────

    private val kickSessionsListType = object : TypeToken<List<KickSession>>() {}.type
    private val pregnancyNotesListType = object : TypeToken<List<PregnancyNote>>() {}.type
    private val pregnancyWeightsListType = object : TypeToken<List<PregnancyWeightEntry>>() {}.type

    private fun <T> loadJsonList(key: String, type: java.lang.reflect.Type): List<T> {
        val raw = prefs.getString(key, null)
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val parsed: List<T>? = gson.fromJson(raw, type)
            parsed ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private val _pregnancyKickSessions = MutableStateFlow(
        loadJsonList<KickSession>(KEY_PREGNANCY_KICK_SESSIONS_JSON, kickSessionsListType)
    )
    val pregnancyKickSessions: StateFlow<List<KickSession>> = _pregnancyKickSessions.asStateFlow()

    private val _pregnancyHospitalBagChecked = MutableStateFlow(
        prefs.getStringSet(KEY_PREGNANCY_HOSPITAL_BAG, emptySet())?.toSet() ?: emptySet()
    )
    val pregnancyHospitalBagChecked: StateFlow<Set<String>> = _pregnancyHospitalBagChecked.asStateFlow()

    private val _pregnancyFavoriteNames = MutableStateFlow(
        prefs.getStringSet(KEY_PREGNANCY_FAVORITE_NAMES, emptySet())?.toSet() ?: emptySet()
    )
    val pregnancyFavoriteNames: StateFlow<Set<String>> = _pregnancyFavoriteNames.asStateFlow()

    private val _pregnancyNotes = MutableStateFlow(
        loadJsonList<PregnancyNote>(KEY_PREGNANCY_NOTES_JSON, pregnancyNotesListType)
    )
    val pregnancyNotes: StateFlow<List<PregnancyNote>> = _pregnancyNotes.asStateFlow()

    private val _pregnancyWeights = MutableStateFlow(
        loadJsonList<PregnancyWeightEntry>(KEY_PREGNANCY_WEIGHTS_JSON, pregnancyWeightsListType)
    )
    val pregnancyWeights: StateFlow<List<PregnancyWeightEntry>> = _pregnancyWeights.asStateFlow()

    fun addPregnancyKickSession(kickCount: Int, durationSeconds: Int, startedAtMillis: Long) {
        if (kickCount <= 0) return
        val session = KickSession(
            id = "kick_${startedAtMillis}_${UUID.randomUUID().toString().take(6)}",
            startedAtMillis = startedAtMillis,
            durationSeconds = durationSeconds.coerceAtLeast(0),
            kickCount = kickCount
        )
        val updated = (_pregnancyKickSessions.value + session)
            .sortedByDescending { it.startedAtMillis }
            .take(100)
        _pregnancyKickSessions.value = updated
        prefs.edit().putString(KEY_PREGNANCY_KICK_SESSIONS_JSON, gson.toJson(updated)).apply()
    }

    fun togglePregnancyHospitalBagItem(itemId: String) {
        val current = _pregnancyHospitalBagChecked.value.toMutableSet()
        if (!current.remove(itemId)) {
            current.add(itemId)
        }
        val immutable = current.toSet()
        _pregnancyHospitalBagChecked.value = immutable
        prefs.edit().putStringSet(KEY_PREGNANCY_HOSPITAL_BAG, immutable).apply()
    }

    fun togglePregnancyFavoriteName(nameId: String) {
        val current = _pregnancyFavoriteNames.value.toMutableSet()
        if (!current.remove(nameId)) {
            current.add(nameId)
        }
        val immutable = current.toSet()
        _pregnancyFavoriteNames.value = immutable
        prefs.edit().putStringSet(KEY_PREGNANCY_FAVORITE_NAMES, immutable).apply()
    }

    fun addPregnancyNote(text: String) {
        val clean = text.trim()
        if (clean.isBlank()) return
        val now = System.currentTimeMillis()
        val note = PregnancyNote(
            id = "note_${now}_${UUID.randomUUID().toString().take(6)}",
            text = clean.take(600),
            createdAtMillis = now
        )
        val updated = (_pregnancyNotes.value + note)
            .sortedByDescending { it.createdAtMillis }
            .take(200)
        _pregnancyNotes.value = updated
        prefs.edit().putString(KEY_PREGNANCY_NOTES_JSON, gson.toJson(updated)).apply()
    }

    fun deletePregnancyNote(noteId: String) {
        val updated = _pregnancyNotes.value.filterNot { it.id == noteId }
        _pregnancyNotes.value = updated
        prefs.edit().putString(KEY_PREGNANCY_NOTES_JSON, gson.toJson(updated)).apply()
    }

    fun addPregnancyWeight(weightKg: Float, recordedAtMillis: Long = System.currentTimeMillis()) {
        if (weightKg.isNaN() || weightKg.isInfinite() || weightKg < 20f || weightKg > 250f) return
        val cleanTime = HabitDateAndReportEngine.startOfDayMillis(recordedAtMillis).let {
            if (it <= 0L) recordedAtMillis else it
        }
        val entry = PregnancyWeightEntry(
            id = "weight_${cleanTime}_${UUID.randomUUID().toString().take(6)}",
            weightKg = weightKg,
            recordedAtMillis = cleanTime
        )
        val updated = (_pregnancyWeights.value.filterNot {
            HabitDateAndReportEngine.isSameDay(it.recordedAtMillis, cleanTime)
        } + entry)
            .sortedByDescending { it.recordedAtMillis }
            .take(150)
        _pregnancyWeights.value = updated
        prefs.edit().putString(KEY_PREGNANCY_WEIGHTS_JSON, gson.toJson(updated)).apply()
    }

    fun deletePregnancyWeight(entryId: String) {
        val updated = _pregnancyWeights.value.filterNot { it.id == entryId }
        _pregnancyWeights.value = updated
        prefs.edit().putString(KEY_PREGNANCY_WEIGHTS_JSON, gson.toJson(updated)).apply()
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private const val KEY_FONT_SIZE = "article_font_size_sp"
        const val DEFAULT_FONT_SIZE = 16f
        const val MIN_FONT_SIZE = 12f
        const val MAX_FONT_SIZE = 28f

        private const val KEY_THEME_MODE = "reading_theme_mode"
        const val THEME_SYSTEM = "system"
        const val THEME_LIGHT = "light"
        const val THEME_SEPIA = "sepia"
        const val THEME_DARK = "dark"

        private const val KEY_SORT_ORDER = "article_sort_order_v2"
        const val SORT_POPULAR = "popular"
        const val SORT_NEWEST = "newest"
        const val SORT_OLDEST = "oldest"

        private const val KEY_DAILY_REMINDER = "daily_tip_reminder_enabled"
        private const val KEY_DAILY_REMINDER_HOUR = "daily_tip_reminder_hour"
        private const val KEY_DAILY_REMINDER_MINUTE = "daily_tip_reminder_minute"
        const val DEFAULT_REMINDER_HOUR = 8 // Default 8:00 AM (সকাল ৮:০০ টা)
        const val DEFAULT_REMINDER_MINUTE = 0

        private const val KEY_ADMIN_UNLOCKED = "is_admin_unlocked"

        private const val KEY_CACHED_IP = "cached_public_ip"
        private const val KEY_IP_FETCH_TIME = "cached_ip_fetch_time"
        private const val KEY_DEVICE_FALLBACK_ID = "device_fallback_id"
        private const val KEY_MY_SUBMISSIONS = "my_submitted_articles_keys"

        private const val KEY_HABIT_SLEEP_DND = "habit_sleep_dnd_enabled"
        private const val KEY_HABIT_SLEEP_START_H = "habit_sleep_start_hour"
        private const val KEY_HABIT_SLEEP_START_M = "habit_sleep_start_minute"
        private const val KEY_HABIT_SLEEP_END_H = "habit_sleep_end_hour"
        private const val KEY_HABIT_SLEEP_END_M = "habit_sleep_end_minute"

        private const val KEY_PREG_NOTIF_DAILY_TIP_ENABLED = "pregnancy_notif_daily_tip_enabled"
        private const val KEY_PREG_NOTIF_DAILY_TIP_TTS_ENABLED = "pregnancy_notif_daily_tip_tts_enabled"
        private const val KEY_PREG_NOTIF_DAILY_TIP_HOUR = "pregnancy_notif_daily_tip_hour"
        private const val KEY_PREG_NOTIF_DAILY_TIP_MINUTE = "pregnancy_notif_daily_tip_minute"
        private const val KEY_PREG_NOTIF_WEEK_ENABLED = "pregnancy_notif_week_enabled"
        private const val KEY_PREG_NOTIF_WEEK_HOUR = "pregnancy_notif_week_hour"
        private const val KEY_PREG_NOTIF_WEEK_MINUTE = "pregnancy_notif_week_minute"
        private const val KEY_PREG_NOTIF_MED_EMOTIONAL_ENABLED = "pregnancy_notif_med_emotional_enabled"
        private const val KEY_PREG_NOTIF_TIP_SHOWN_IDS = "pregnancy_notif_tip_shown_ids"
        private const val KEY_PREG_NOTIF_LAST_WEEK = "pregnancy_notif_last_week"

        const val DEFAULT_PREG_DAILY_TIP_HOUR = 9
        const val DEFAULT_PREG_WEEK_HOUR = 9

        private const val KEY_PREGNANCY_ONBOARDED = "pregnancy_profile_onboarded_v2"
        private const val KEY_PREGNANCY_GENDER = "pregnancy_user_gender"
        private const val KEY_PREGNANCY_STAGE_MODE = "pregnancy_stage_mode"
        private const val KEY_PREGNANCY_START_MILLIS = "pregnancy_start_millis"
        private const val KEY_PREGNANCY_PERIOD_END_MILLIS = "pregnancy_period_end_millis"
        private const val KEY_PREGNANCY_PERIOD_HISTORY_JSON = "pregnancy_period_cycle_history_json"
        private const val KEY_PREGNANCY_DELIVERY_MILLIS = "pregnancy_delivery_millis"
        private const val KEY_PREGNANCY_DELIVERY_TYPE = "pregnancy_delivery_type"
        private const val KEY_PREGNANCY_BABY_GENDER = "pregnancy_baby_gender"
        private const val KEY_PREGNANCY_DELIVERY_SNOOZE = "pregnancy_delivery_snooze_until"
        private const val KEY_PREGNANCY_MISSED_PERIOD_SNOOZE = "pregnancy_missed_period_snooze_until"
        private const val KEY_PREGNANCY_CYCLE_DAYS = "pregnancy_cycle_days"
        private const val KEY_PREGNANCY_SYMPTOMS = "pregnancy_reported_symptoms"
        private const val KEY_PREGNANCY_CHECKS = "pregnancy_completed_checks"
        private const val KEY_PREGNANCY_KICK_SESSIONS_JSON = "pregnancy_kick_sessions_json"
        private const val KEY_PREGNANCY_HOSPITAL_BAG = "pregnancy_hospital_bag_checked"
        private const val KEY_PREGNANCY_FAVORITE_NAMES = "pregnancy_favorite_baby_names"
        private const val KEY_PREGNANCY_NOTES_JSON = "pregnancy_dashboard_notes_json"
        private const val KEY_PREGNANCY_WEIGHTS_JSON = "pregnancy_dashboard_weights_json"

        const val GENDER_MALE = "MALE"
        const val GENDER_FEMALE = "FEMALE"
        const val STAGE_PRE_CONCEPTION = "PRE"
        const val STAGE_POST_CONCEPTION = "POST"
        const val STAGE_POSTPARTUM = "POSTPARTUM"

        const val DELIVERY_TYPE_NORMAL = "NORMAL"
        const val DELIVERY_TYPE_C_SECTION = "C_SECTION"
        const val BABY_GENDER_BOY = "BOY"
        const val BABY_GENDER_GIRL = "GIRL"
        const val BABY_GENDER_UNSPECIFIED = "UNSPECIFIED"
    }
}
