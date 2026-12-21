package com.health.knowledge.sync

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.health.knowledge.habit.HabitScheduleCalculator
import com.health.knowledge.habit.HabitAudioManager
import com.health.knowledge.pregnancy.PregnancyNotificationLogic
import com.health.knowledge.pregnancy.PregnancyPlannerEngine
import com.health.knowledge.util.PregnancyNotificationHelper
import com.health.knowledge.util.UserPreferencesManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Receiver for pregnancy daily স্মরণিকা tips and weekly growth news.
 * Also re-schedules both alarms on boot, app update and time/timezone changes.
 */
@AndroidEntryPoint
class PregnancyNotificationReceiver : BroadcastReceiver() {

    @Inject
    lateinit var prefsManager: UserPreferencesManager

    @Inject
    lateinit var scheduler: PregnancyNotificationScheduler

    @Inject
    lateinit var audioManager: HabitAudioManager

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                when (action) {
                    ACTION_PREG_DAILY_TIP -> handleDailyTip(appContext)
                    ACTION_PREG_WEEK_CHECK -> handleWeekCheck(appContext)
                    Intent.ACTION_BOOT_COMPLETED,
                    Intent.ACTION_MY_PACKAGE_REPLACED,
                    Intent.ACTION_TIME_CHANGED,
                    Intent.ACTION_TIMEZONE_CHANGED,
                    "android.intent.action.QUICKBOOT_POWERON" -> {
                        scheduler.scheduleAll()
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun handleDailyTip(context: Context) {
        val now = System.currentTimeMillis()
        val sleeping = prefsManager.habitSleepDndEnabled.value && HabitScheduleCalculator.isInsideSleepWindow(
            triggerTimeMillis = now,
            sleepStartHour = prefsManager.habitSleepStartHour.value,
            sleepStartMinute = prefsManager.habitSleepStartMinute.value,
            sleepEndHour = prefsManager.habitSleepEndHour.value,
            sleepEndMinute = prefsManager.habitSleepEndMinute.value
        )
        if (prefsManager.pregnancyDailyTipEnabled.value && !sleeping) {
            val currentWeek = currentPregnancyWeek()
            val femaleProfile = prefsManager.pregnancyGender.value == UserPreferencesManager.GENDER_FEMALE
            val pool = PregnancyNotificationLogic.dailyTipPool(currentWeek)
            val selection = PregnancyNotificationLogic.selectNextDailyTip(
                pool = pool,
                shownIds = prefsManager.pregnancyTipShownIds.value
            )
            if (selection != null) {
                prefsManager.setPregnancyTipShownIds(selection.shownIds)
                // The baby-voice "আম্মু" wording is only for a female pregnancy profile.
                // Male or unset profiles get the same message with the mother address removed.
                val displayMessage = if (femaleProfile) {
                    selection.item
                } else {
                    selection.item.copy(
                        titleBn = selection.item.titleBn.removePrefix("আম্মু, ").removePrefix("আম্মু।"),
                        bodyBn = selection.item.bodyBn.replace("আম্মু, ", "")
                    )
                }
                PregnancyNotificationHelper.showDailyBabyVoiceNotification(context, displayMessage)
                // TTS is a separate preference; when OFF the notification still arrives silently.
                if (prefsManager.pregnancyDailyTipTtsEnabled.value) {
                    // TTS, when used, speaks only the title and the first sentence.
                    audioManager.speakWithFallback(
                        PregnancyNotificationLogic.spokenDailyTipText(displayMessage)
                    )
                }
            }
        }
        scheduler.scheduleDailyTip()
    }

    private fun handleWeekCheck(context: Context) {
        if (prefsManager.pregnancyWeekNotificationEnabled.value) {
            val currentWeek = currentPregnancyWeek()
            if (currentWeek != null) {
                val lastNotified = prefsManager.pregnancyLastNotifiedWeek.value
                when (PregnancyNotificationLogic.decideWeekUpdate(lastNotified, currentWeek)) {
                    PregnancyNotificationLogic.WeekUpdate.INITIALIZE,
                    PregnancyNotificationLogic.WeekUpdate.RESET -> {
                        prefsManager.setPregnancyLastNotifiedWeek(currentWeek)
                    }
                    PregnancyNotificationLogic.WeekUpdate.NOTIFY -> {
                        prefsManager.setPregnancyLastNotifiedWeek(currentWeek)
                        PregnancyNotificationHelper.showWeekNotification(context, currentWeek)
                    }
                    PregnancyNotificationLogic.WeekUpdate.NONE -> Unit
                }
            }
        }
        scheduler.scheduleWeekCheck()
    }

    private fun currentPregnancyWeek(): Int? {
        if (!prefsManager.pregnancyOnboarded.value) return null
        if (prefsManager.pregnancyGender.value != UserPreferencesManager.GENDER_FEMALE) return null
        if (prefsManager.pregnancyStageMode.value != UserPreferencesManager.STAGE_POST_CONCEPTION) return null
        val startMillis = prefsManager.pregnancyStartMillis.value
        if (startMillis <= 0L) return null
        return PregnancyPlannerEngine.calculateTimelineStatus(
            startMillis = startMillis,
            cycleDays = prefsManager.pregnancyCycleDays.value
        ).currentWeek
    }

    companion object {
        const val ACTION_PREG_DAILY_TIP = "com.health.knowledge.ACTION_PREG_DAILY_TIP"
        const val ACTION_PREG_WEEK_CHECK = "com.health.knowledge.ACTION_PREG_WEEK_CHECK"
    }
}
