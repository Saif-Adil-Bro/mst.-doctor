package com.health.knowledge.habit

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.health.knowledge.MainActivity
import com.health.knowledge.data.local.dao.HabitDao
import com.health.knowledge.data.local.entity.HabitEntity
import com.health.knowledge.data.local.entity.HabitExecutionLogEntity
import com.health.knowledge.pregnancy.PregnancyNotificationLogic
import com.health.knowledge.util.HealthNotificationHelper
import com.health.knowledge.util.UserPreferencesManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.abs

/**
 * Event-Driven BroadcastReceiver & Notification Subsystem for Smart Habit & Routine Engine.
 *
 * Notification Channels:
 * - `health_urgent`: Priority High/Max, bypassed DND if permitted, full-screen intent capability for critical medications.
 * - `health_routine`: Priority Default/High, audible sound/TTS for water & meal alerts.
 *
 * Interactive Notification Actions:
 * - `ACTION_MEAL_DONE`: Triggered from notification bar without opening app UI. Schedules dynamic T_post.
 * - `ACTION_SNOOZE`: Adds 10 minutes to current notification and reschedules alarm.
 * - `ACTION_DISMISS`: Closes notification and marks status as DISMISSED.
 */
@AndroidEntryPoint
class HabitAlarmReceiver : BroadcastReceiver() {

    @Inject
    lateinit var habitDao: HabitDao

    @Inject
    lateinit var habitScheduler: HabitScheduler

    @Inject
    lateinit var audioManager: HabitAudioManager

    @Inject
    lateinit var prefsManager: UserPreferencesManager

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        // Stop audio immediately on the broadcast thread for every user action
        if (action == ACTION_MEAL_DONE ||
            action == ACTION_SNOOZE ||
            action == ACTION_DISMISS ||
            action == ACTION_PHASE_DONE ||
            action == ACTION_NOTIFICATION_DISMISSED ||
            action == ACTION_MED_NOT_TAKEN
        ) {
            audioManager.stopAllAlertAudio()
        }
        val pendingResult = goAsync()

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                when (action) {
                    ACTION_HABIT_ALARM -> handleHabitAlarmTrigger(context, intent)
                    ACTION_MEAL_DONE -> handleMealDoneAction(context, intent)
                    ACTION_SNOOZE -> handleSnoozeAction(context, intent)
                    ACTION_DISMISS -> handleDismissAction(context, intent)
                    ACTION_PHASE_DONE -> handlePhaseDoneAction(context, intent)
                    ACTION_NOTIFICATION_DISMISSED -> handleNotificationDismissedAction()
                    ACTION_MED_NOT_TAKEN -> handleMedicationNotTakenAction(context, intent)

                    Intent.ACTION_BOOT_COMPLETED,
                    Intent.ACTION_MY_PACKAGE_REPLACED,
                    Intent.ACTION_TIME_CHANGED,
                    Intent.ACTION_TIMEZONE_CHANGED,
                    "android.intent.action.QUICKBOOT_POWERON" -> {
                        habitScheduler.rescheduleAllActiveHabits()
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun handleHabitAlarmTrigger(context: Context, intent: Intent) {
        val habitId = intent.getStringExtra(EXTRA_HABIT_ID) ?: return
        val phase = intent.getStringExtra(EXTRA_PHASE) ?: return
        val logId = intent.getStringExtra(EXTRA_LOG_ID)
        val scheduledTime = intent.getLongExtra(EXTRA_SCHEDULED_TIME, System.currentTimeMillis())

        val habit = habitDao.getHabitById(habitId) ?: return
        if (habit.isActive == 0) return

        val now = System.currentTimeMillis()

        // Silent finalize check after the gentle medicine follow-up: log missed if still unconfirmed.
        if (phase == HabitScheduleCalculator.PHASE_MED_FOLLOWUP_FINALIZE) {
            handleMedicationFollowUpFinalize(habit.id, now)
            return
        }

        // Sleep Window DND Protection check
        val sleepDndEnabled = prefsManager.habitSleepDndEnabled.value
        val inSleepWindow = HabitScheduleCalculator.isInsideSleepWindow(
            triggerTimeMillis = now,
            sleepStartHour = prefsManager.habitSleepStartHour.value,
            sleepStartMinute = prefsManager.habitSleepStartMinute.value,
            sleepEndHour = prefsManager.habitSleepEndHour.value,
            sleepEndMinute = prefsManager.habitSleepEndMinute.value
        )

        if (sleepDndEnabled && inSleepWindow && phase == HabitScheduleCalculator.PHASE_POST_EVENT) {
            // Cancel/suppress post-event trigger inside sleep window
            if (!logId.isNullOrBlank()) {
                habitDao.updateLogStatus(logId, HabitScheduleCalculator.STATUS_DISMISSED, now)
            }
            return
        }

        val config = habitDao.getConfigForHabitPhase(habitId, phase)
        val defaultMessage = defaultPhaseMessage(habit, phase)
        val plainMessageText = config?.messageTemplate?.takeIf { it.isNotBlank() } ?: defaultMessage
        val plainSpokenText = config?.ttsText?.takeIf { it.isNotBlank() } ?: plainMessageText
        val emotionalMedicine = PregnancyNotificationLogic.shouldUseEmotionalMedicineStyle(
            habitId = habit.id,
            category = habit.category,
            phase = phase,
            emotionalEnabled = prefsManager.pregnancyMedicineEmotionalEnabled.value
        )
        val emotionalText = if (emotionalMedicine) {
            PregnancyNotificationLogic.emotionalMedicineText(
                habitTitle = habit.title,
                habitId = habit.id,
                phase = phase,
                femaleProfile = prefsManager.pregnancyGender.value == UserPreferencesManager.GENDER_FEMALE
            )
        } else {
            null
        }
        val messageText = emotionalText?.bodyBn ?: plainMessageText
        // TTS uses the same emotional wording when the medicine emotional style is on.
        val spokenText = emotionalText?.spokenText ?: plainSpokenText
        val audioMode = config?.audioMode ?: HabitScheduleCalculator.AUDIO_TTS_VOICE
        val presetKey = config?.presetSoundKey ?: defaultPresetSound(habit.category, phase)

        // Check Overlapping Triggers (within <= 2 minutes of last fired habit alarm)
        val isOverlapping = HabitScheduleCalculator.areTriggersOverlapping(lastFiredAlarmMillis, now)
        lastFiredAlarmMillis = now
        activeGroupedAlertsCount = if (isOverlapping) activeGroupedAlertsCount + 1 else 1

        // Display notification with interactive actions
        showHabitNotification(
            context = context,
            habit = habit,
            phase = phase,
            logId = logId ?: "log_${phase.lowercase()}_${habit.id}",
            messageText = messageText,
            isOverlappingGroup = isOverlapping,
            silenceAudioForSleepWindow = sleepDndEnabled && inSleepWindow,
            titleOverride = emotionalText?.titleBn,
            emotionalMedicineActions = emotionalMedicine,
            isMedicationFollowUp = phase == HabitScheduleCalculator.PHASE_MED_FOLLOWUP
        )

        // Play TTS / Audio unless silenced by Sleep Window DND or overlapping audio collision
        if (!(sleepDndEnabled && inSleepWindow) && !isOverlapping) {
            audioManager.playReminderAlert(
                audioMode = audioMode,
                presetSoundKey = presetKey,
                spokenText = spokenText
            )
        }

        // If this was a POST_EVENT, mark the pending log as COMPLETED once delivered
        if (phase == HabitScheduleCalculator.PHASE_POST_EVENT && !logId.isNullOrBlank()) {
            habitDao.updateLogStatus(logId, HabitScheduleCalculator.STATUS_COMPLETED, now)
        }

        // Reschedule recurring daily alarms for PRE_EVENT or EXACT_EVENT
        when (phase) {
            HabitScheduleCalculator.PHASE_PRE_EVENT -> habitScheduler.schedulePreEvent(habit)
            HabitScheduleCalculator.PHASE_EXACT_EVENT -> habitScheduler.scheduleAnchorEvent(habit)
            HabitScheduleCalculator.PHASE_MED_FOLLOWUP -> {
                // This gentle follow-up is the last reminder for the dose. If the mother still
                // does not confirm, the silent finalize check logs the dose as missed and stops.
                habitDao.deletePendingLogsForPhase(habit.id, HabitScheduleCalculator.PHASE_MED_FOLLOWUP_FINALIZE)
                val finalizeLogId = "log_med_finalize_${habit.id}"
                val finalizeAt = now + PregnancyNotificationLogic.FOLLOW_UP_FINALIZE_GRACE_MINS * 60_000L
                habitDao.upsertExecutionLog(
                    HabitExecutionLogEntity(
                        id = finalizeLogId,
                        habitId = habit.id,
                        phase = HabitScheduleCalculator.PHASE_MED_FOLLOWUP_FINALIZE,
                        scheduledTime = finalizeAt,
                        executedTime = null,
                        status = HabitScheduleCalculator.STATUS_PENDING
                    )
                )
                habitScheduler.scheduleMedicationFollowUpFinalizeAlarm(habit.id, finalizeLogId, finalizeAt)
            }
            else -> {
                // Dynamic POST_EVENT is one-shot per meal completion
            }
        }
    }

    /**
     * ACTION_MEAL_DONE:
     * Triggered from notification bar without opening app UI.
     * Passes habit_id and timestamp T_done, marks EXACT_EVENT completed, and schedules dynamic T_post.
     */
    private suspend fun handleMealDoneAction(context: Context, intent: Intent) {
        audioManager.stopAllAlertAudio()
        val habitId = intent.getStringExtra(EXTRA_HABIT_ID) ?: return
        val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)
        val now = System.currentTimeMillis()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (notifId != -1) {
            manager.cancel(notifId)
        }

        val habit = habitDao.getHabitById(habitId) ?: return
        val postTriggerMillis = habitScheduler.scheduleDynamicPostEvent(habitId, completedTimestamp = now)
        val emotionalMedicine = PregnancyNotificationLogic.shouldUseEmotionalMedicineStyle(
            habitId = habitId,
            category = habit.category,
            phase = HabitScheduleCalculator.PHASE_EXACT_EVENT,
            emotionalEnabled = prefsManager.pregnancyMedicineEmotionalEnabled.value
        )
        if (emotionalMedicine) {
            // "✅ খেয়েছি" confirms the dose: cancel the follow-up and the generic post reminder.
            habitScheduler.cancelMedicationFollowUp(habitId, cancelPostEvent = true)
        }

        // Show subtle confirmation notification if post-reminder was scheduled
        if (emotionalMedicine && HealthNotificationHelper.hasNotificationPermission(context)) {
            ensureHabitChannels(context)
            val warmConfirm = NotificationCompat.Builder(context, CHANNEL_HEALTH_ROUTINE)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("✅ খুব ভালো করেছ, মা!")
                .setContentText("${habit.title} সম্পন্ন হয়েছে। নিজের যত্ন নেওয়ার জন্য নিজেকেই ধন্যবাদ দাও।")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setAutoCancel(true)
                .setTimeoutAfter(12_000L)
                .build()
            manager.notify(notificationIdFor(habitId, "CONFIRM_DONE"), warmConfirm)
        } else if (postTriggerMillis != null && HealthNotificationHelper.hasNotificationPermission(context)) {
            ensureHabitChannels(context)
            val formattedPostTime = HabitScheduleCalculator.formatMillisToBengaliTime(postTriggerMillis)
            val confirmNotif = NotificationCompat.Builder(context, CHANNEL_HEALTH_ROUTINE)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("✅ ${habit.title} সম্পন্ন!")
                .setContentText("পরবর্তী রিমাইন্ডার (${habit.postOffsetMins} মি. পর) সেট হয়েছে: $formattedPostTime")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setAutoCancel(true)
                .setTimeoutAfter(12_000L)
                .build()
            manager.notify(notificationIdFor(habitId, "CONFIRM_POST"), confirmNotif)
        }
    }

    /**
     * ACTION_SNOOZE:
     * Adds 10 minutes to current notification and reschedules alarm.
     */
    private suspend fun handleSnoozeAction(context: Context, intent: Intent) {
        audioManager.stopAllAlertAudio()
        val habitId = intent.getStringExtra(EXTRA_HABIT_ID) ?: return
        val phase = intent.getStringExtra(EXTRA_PHASE) ?: HabitScheduleCalculator.PHASE_EXACT_EVENT
        val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (notifId != -1) {
            manager.cancel(notifId)
        }

        val snoozeMins = intent.getIntExtra(EXTRA_SNOOZE_MINS, 10).coerceAtLeast(1)
        habitScheduler.scheduleSnooze(habitId = habitId, phase = phase, snoozeMins = snoozeMins)
    }

    /**
     * ACTION_MED_NOT_TAKEN ("❌ খাইনি"):
     * Stops audio, closes the notification, then either schedules ONE gentle follow-up after
     * 30 minutes (main dose) or logs the dose as missed and stops nagging (follow-up).
     * Inside the sleep-DND window the follow-up is suppressed and the dose is logged missed.
     */
    private suspend fun handleMedicationNotTakenAction(context: Context, intent: Intent) {
        audioManager.stopAllAlertAudio()
        val habitId = intent.getStringExtra(EXTRA_HABIT_ID) ?: return
        val phase = intent.getStringExtra(EXTRA_PHASE) ?: HabitScheduleCalculator.PHASE_EXACT_EVENT
        val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)
        val now = System.currentTimeMillis()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (notifId != -1) {
            manager.cancel(notifId)
        }
        if (habitDao.getHabitById(habitId) == null) return

        when (PregnancyNotificationLogic.notTakenStep(phase)) {
            PregnancyNotificationLogic.NotTakenStep.SCHEDULE_FOLLOW_UP -> {
                val followUpAt = PregnancyNotificationLogic.computeFollowUpTriggerMillis(
                    nowMillis = now,
                    sleepDndEnabled = prefsManager.habitSleepDndEnabled.value,
                    sleepStartHour = prefsManager.habitSleepStartHour.value,
                    sleepStartMinute = prefsManager.habitSleepStartMinute.value,
                    sleepEndHour = prefsManager.habitSleepEndHour.value,
                    sleepEndMinute = prefsManager.habitSleepEndMinute.value
                )
                habitScheduler.cancelMedicationFollowUp(habitId)
                if (followUpAt == null) {
                    recordMissedDoseLog(habitId, now)
                } else {
                    val followUpLogId = "log_med_followup_${habitId}"
                    habitDao.upsertExecutionLog(
                        HabitExecutionLogEntity(
                            id = followUpLogId,
                            habitId = habitId,
                            phase = HabitScheduleCalculator.PHASE_MED_FOLLOWUP,
                            scheduledTime = followUpAt,
                            executedTime = null,
                            status = HabitScheduleCalculator.STATUS_PENDING
                        )
                    )
                    habitScheduler.scheduleMedicationFollowUpAlarm(habitId, followUpLogId, followUpAt)
                }
            }
            PregnancyNotificationLogic.NotTakenStep.LOG_MISSED -> {
                recordMissedDoseLog(habitId, now)
                habitScheduler.cancelMedicationFollowUp(habitId)
            }
        }
    }

    private suspend fun handleMedicationFollowUpFinalize(habitId: String, now: Long) {
        val stillPending = habitDao.getPendingLogsForPhase(
            habitId,
            HabitScheduleCalculator.PHASE_MED_FOLLOWUP
        ).isNotEmpty()
        if (stillPending) {
            recordMissedDoseLog(habitId, now)
            habitDao.deletePendingLogsForPhase(habitId, HabitScheduleCalculator.PHASE_MED_FOLLOWUP)
        }
        habitDao.deletePendingLogsForPhase(habitId, HabitScheduleCalculator.PHASE_MED_FOLLOWUP_FINALIZE)
    }

    private suspend fun recordMissedDoseLog(habitId: String, now: Long) {
        habitDao.upsertExecutionLog(
            HabitExecutionLogEntity(
                id = "log_missed_${habitId}_${now / 60_000L}",
                habitId = habitId,
                phase = HabitScheduleCalculator.PHASE_EXACT_EVENT,
                scheduledTime = now,
                executedTime = now,
                status = HabitScheduleCalculator.STATUS_MISSED
            )
        )
    }

    /**
     * ACTION_DISMISS:
     * Closes notification and marks status as DISMISSED.
     */
    private suspend fun handleDismissAction(context: Context, intent: Intent) {
        audioManager.stopAllAlertAudio()
        val habitId = intent.getStringExtra(EXTRA_HABIT_ID) ?: return
        val phase = intent.getStringExtra(EXTRA_PHASE) ?: HabitScheduleCalculator.PHASE_EXACT_EVENT
        val logId = intent.getStringExtra(EXTRA_LOG_ID)
        val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)
        val now = System.currentTimeMillis()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (notifId != -1) {
            manager.cancel(notifId)
        }

        if (!logId.isNullOrBlank()) {
            habitDao.updateLogStatus(logId, HabitScheduleCalculator.STATUS_DISMISSED, now)
        } else {
            habitDao.upsertExecutionLog(
                HabitExecutionLogEntity(
                    id = "log_dismiss_${habitId}_${phase}_${now / 60_000L}",
                    habitId = habitId,
                    phase = phase,
                    scheduledTime = now,
                    executedTime = now,
                    status = HabitScheduleCalculator.STATUS_DISMISSED
                )
            )
        }
    }

    /**
     * ACTION_PHASE_DONE:
     * Marks PRE_EVENT or POST_EVENT as COMPLETED from notification bar.
     */
    private suspend fun handlePhaseDoneAction(context: Context, intent: Intent) {
        audioManager.stopAllAlertAudio()
        val habitId = intent.getStringExtra(EXTRA_HABIT_ID) ?: return
        val phase = intent.getStringExtra(EXTRA_PHASE) ?: HabitScheduleCalculator.PHASE_PRE_EVENT
        val logId = intent.getStringExtra(EXTRA_LOG_ID)
        val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)
        val now = System.currentTimeMillis()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (notifId != -1) {
            manager.cancel(notifId)
        }

        if (!logId.isNullOrBlank()) {
            habitDao.updateLogStatus(logId, HabitScheduleCalculator.STATUS_COMPLETED, now)
        } else {
            habitDao.upsertExecutionLog(
                HabitExecutionLogEntity(
                    id = "log_done_${habitId}_${phase}_${now / 60_000L}",
                    habitId = habitId,
                    phase = phase,
                    scheduledTime = now,
                    executedTime = now,
                    status = HabitScheduleCalculator.STATUS_COMPLETED
                )
            )
        }

        if (phase == HabitScheduleCalculator.PHASE_MED_FOLLOWUP) {
            // "✅ খেয়েছি" on the gentle follow-up: cancel the finalize check and record the dose as taken.
            habitScheduler.cancelMedicationFollowUp(habitId, cancelPostEvent = true)
            habitDao.upsertExecutionLog(
                HabitExecutionLogEntity(
                    id = "log_done_med_${habitId}_${now / 60_000L}",
                    habitId = habitId,
                    phase = HabitScheduleCalculator.PHASE_EXACT_EVENT,
                    scheduledTime = now,
                    executedTime = now,
                    status = HabitScheduleCalculator.STATUS_COMPLETED
                )
            )
        }
    }

    /**
     * Triggered when the user swipes a habit notification away.
     * Stops any playing alert audio immediately.
     */
    private fun handleNotificationDismissedAction() {
        audioManager.stopAllAlertAudio()
    }

    companion object {
        const val ACTION_HABIT_ALARM = "com.health.knowledge.ACTION_HABIT_ALARM"
        const val ACTION_MEAL_DONE = "com.health.knowledge.ACTION_MEAL_DONE"
        const val ACTION_SNOOZE = "com.health.knowledge.ACTION_SNOOZE"
        const val ACTION_DISMISS = "com.health.knowledge.ACTION_DISMISS"
        const val ACTION_PHASE_DONE = "com.health.knowledge.ACTION_PHASE_DONE"
        const val ACTION_NOTIFICATION_DISMISSED = "com.health.knowledge.ACTION_HABIT_NOTIFICATION_DISMISSED"
        const val ACTION_MED_NOT_TAKEN = "com.health.knowledge.ACTION_MED_NOT_TAKEN"

        const val EXTRA_HABIT_ID = "extra_habit_id"
        const val EXTRA_PHASE = "extra_phase"
        const val EXTRA_LOG_ID = "extra_log_id"
        const val EXTRA_IS_FALLBACK_POST = "extra_is_fallback_post"
        const val EXTRA_SCHEDULED_TIME = "extra_scheduled_time"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
        const val EXTRA_SNOOZE_MINS = "extra_snooze_mins"

        const val CHANNEL_HEALTH_URGENT = "health_urgent"
        const val CHANNEL_HEALTH_ROUTINE = "health_routine"
        const val GROUP_KEY_HABIT_ALERTS = "com.health.knowledge.GROUP_HABIT_ALERTS"
        private const val SUMMARY_NOTIFICATION_ID = 49000

        @Volatile
        private var lastFiredAlarmMillis: Long = 0L

        @Volatile
        private var activeGroupedAlertsCount: Int = 0

        fun ensureHabitChannels(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

                val urgentChannel = NotificationChannel(
                    CHANNEL_HEALTH_URGENT,
                    "জরুরি ওষুধ অ্যালার্ম",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "ওষুধ ও প্রধান স্বাস্থ্য অ্যালার্ম"
                    enableVibration(true)
                    setBypassDnd(true)
                }
                manager.createNotificationChannel(urgentChannel)

                val routineChannel = NotificationChannel(
                    CHANNEL_HEALTH_ROUTINE,
                    "খাবার ও পানি অ্যালার্ম",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "খাবার ও পানি পানের নিয়মিত অ্যালার্ম"
                    enableVibration(true)
                }
                manager.createNotificationChannel(routineChannel)
            }
        }

        fun showHabitNotification(
            context: Context,
            habit: HabitEntity,
            phase: String,
            logId: String,
            messageText: String,
            isOverlappingGroup: Boolean = false,
            silenceAudioForSleepWindow: Boolean = false,
            titleOverride: String? = null,
            emotionalMedicineActions: Boolean = false,
            isMedicationFollowUp: Boolean = false
        ) {
            if (!HealthNotificationHelper.hasNotificationPermission(context)) return
            ensureHabitChannels(context)

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val notifId = notificationIdFor(habit.id, phase)
            val isUrgent = habit.category == HabitScheduleCalculator.CATEGORY_MEDICATION ||
                phase == HabitScheduleCalculator.PHASE_EXACT_EVENT
            val channelId = if (isUrgent) CHANNEL_HEALTH_URGENT else CHANNEL_HEALTH_ROUTINE

            val phaseBadge = when (phase) {
                HabitScheduleCalculator.PHASE_PRE_EVENT -> "${HabitScheduleCalculator.toBengaliDigits(habit.preOffsetMins.toString())}মি আগে"
                HabitScheduleCalculator.PHASE_EXACT_EVENT -> HabitScheduleCalculator.format24hToBengali(habit.anchorTime)
                HabitScheduleCalculator.PHASE_POST_EVENT -> "${HabitScheduleCalculator.toBengaliDigits(habit.postOffsetMins.toString())}মি পরে"
                HabitScheduleCalculator.PHASE_MED_FOLLOWUP -> "মনে করিয়ে দেওয়া"
                else -> "অ্যালার্ম"
            }

            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("open_habit_module", true)
            }
            val contentPendingIntent = PendingIntent.getActivity(
                context,
                notifId,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Action 1: Mark Done
            val doneIntent = Intent(context, HabitAlarmReceiver::class.java).apply {
                action = if (phase == HabitScheduleCalculator.PHASE_EXACT_EVENT) ACTION_MEAL_DONE else ACTION_PHASE_DONE
                putExtra(EXTRA_HABIT_ID, habit.id)
                putExtra(EXTRA_PHASE, phase)
                putExtra(EXTRA_LOG_ID, logId)
                putExtra(EXTRA_NOTIFICATION_ID, notifId)
            }
            val donePendingIntent = PendingIntent.getBroadcast(
                context,
                notifId + 1,
                doneIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Action 2: Snooze (10m plain, 15m for the emotional medicine reminder)
            val snoozeIntent = Intent(context, HabitAlarmReceiver::class.java).apply {
                action = ACTION_SNOOZE
                putExtra(EXTRA_HABIT_ID, habit.id)
                putExtra(EXTRA_PHASE, phase)
                putExtra(EXTRA_LOG_ID, logId)
                putExtra(EXTRA_NOTIFICATION_ID, notifId)
                putExtra(
                    EXTRA_SNOOZE_MINS,
                    if (emotionalMedicineActions) PregnancyNotificationLogic.MED_SNOOZE_MINS else 10
                )
            }
            val snoozePendingIntent = PendingIntent.getBroadcast(
                context,
                notifId + 2,
                snoozeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Action 3: Dismiss
            val dismissIntent = Intent(context, HabitAlarmReceiver::class.java).apply {
                action = ACTION_DISMISS
                putExtra(EXTRA_HABIT_ID, habit.id)
                putExtra(EXTRA_PHASE, phase)
                putExtra(EXTRA_LOG_ID, logId)
                putExtra(EXTRA_NOTIFICATION_ID, notifId)
            }
            val dismissPendingIntent = PendingIntent.getBroadcast(
                context,
                notifId + 3,
                dismissIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Swipe-away stops any playing alert audio
            val deleteIntent = Intent(context, HabitAlarmReceiver::class.java).apply {
                action = ACTION_NOTIFICATION_DISMISSED
                putExtra(EXTRA_NOTIFICATION_ID, notifId)
            }
            val deletePendingIntent = PendingIntent.getBroadcast(
                context,
                notifId + 4,
                deleteIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(titleOverride ?: "${habit.title} • $phaseBadge")
                .setContentText(messageText)
                .setStyle(NotificationCompat.BigTextStyle().bigText(messageText))
                .setPriority(if (isUrgent) NotificationCompat.PRIORITY_MAX else NotificationCompat.PRIORITY_HIGH)
                .setCategory(if (isUrgent) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_REMINDER)
                .setContentIntent(contentPendingIntent)
                .setDeleteIntent(deletePendingIntent)
                .setAutoCancel(true)
                .setGroup(GROUP_KEY_HABIT_ALERTS)

            if (emotionalMedicineActions) {
                // "❌ খাইনি" stops audio, schedules ONE gentle follow-up after 30 minutes,
                // or logs the dose as missed when tapped on the follow-up.
                val notTakenIntent = Intent(context, HabitAlarmReceiver::class.java).apply {
                    action = ACTION_MED_NOT_TAKEN
                    putExtra(EXTRA_HABIT_ID, habit.id)
                    putExtra(EXTRA_PHASE, phase)
                    putExtra(EXTRA_LOG_ID, logId)
                    putExtra(EXTRA_NOTIFICATION_ID, notifId)
                }
                val notTakenPendingIntent = PendingIntent.getBroadcast(
                    context,
                    notifId + 5,
                    notTakenIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder
                    .addAction(android.R.drawable.checkbox_on_background, "✅ খেয়েছি", donePendingIntent)
                    .addAction(android.R.drawable.ic_menu_close_clear_cancel, "❌ খাইনি", notTakenPendingIntent)
                    .addAction(android.R.drawable.ic_popup_reminder, "⏰ পরে খাবো", snoozePendingIntent)
            } else {
                builder
                    .addAction(android.R.drawable.checkbox_on_background, "সম্পন্ন", donePendingIntent)
                    .addAction(android.R.drawable.ic_popup_reminder, "স্নুজ", snoozePendingIntent)
                    .addAction(android.R.drawable.ic_menu_close_clear_cancel, "বন্ধ", dismissPendingIntent)
            }

            if (silenceAudioForSleepWindow) {
                builder.setSilent(true)
            }
            if (isUrgent && !isMedicationFollowUp) {
                builder.setFullScreenIntent(contentPendingIntent, true)
            }

            manager.notify(notifId, builder.build())

            // Overlapping Triggers (< 2 mins): post a single group summary notification
            if (isOverlappingGroup) {
                val summaryNotif = NotificationCompat.Builder(context, channelId)
                    .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                    .setContentTitle("🌿 স্বাস্থ্য জ্ঞান • একত্রে একাধিক রুটিন অ্যালার্ট")
                    .setContentText("আপনার $activeGroupedAlertsCount টি স্বাস্থ্য ও পানি পানের রিমাইন্ডার সক্রিয় হয়েছে")
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setGroup(GROUP_KEY_HABIT_ALERTS)
                    .setGroupSummary(true)
                    .setAutoCancel(true)
                    .build()
                manager.notify(SUMMARY_NOTIFICATION_ID, summaryNotif)
            }
        }

        fun notificationIdFor(habitId: String, phase: String): Int {
            return 40000 + (abs("${habitId}_$phase".hashCode()) % 8000) * 4
        }

        fun defaultPhaseMessage(habit: HabitEntity, phase: String): String {
            return when (phase) {
                HabitScheduleCalculator.PHASE_PRE_EVENT ->
                    "${habit.title}-এর ${habit.preOffsetMins} মিনিট বাকি। এখন ১ গ্লাস পানি পান বা প্রস্তুতি সম্পন্ন করুন।"
                HabitScheduleCalculator.PHASE_EXACT_EVENT ->
                    "${habit.title}-এর নির্ধারিত সময় হয়েছে। শেষ করে 'সম্পন্ন করেছি' বাটনে ট্যাপ করুন।"
                HabitScheduleCalculator.PHASE_POST_EVENT ->
                    "${habit.title} শেষ করার ${habit.postOffsetMins} মিনিট পূর্ণ হয়েছে। এখন পরবর্তী পানি বা ভেষজ গ্রহণ করুন।"
                else -> habit.title
            }
        }

        fun defaultPresetSound(category: String, phase: String): String {
            return when {
                category == HabitScheduleCalculator.CATEGORY_MEDICATION -> HabitAudioManager.SOUND_MEDICATION_CHIME
                phase == HabitScheduleCalculator.PHASE_PRE_EVENT || phase == HabitScheduleCalculator.PHASE_POST_EVENT ->
                    HabitAudioManager.SOUND_WATER_DROP
                else -> HabitAudioManager.SOUND_SOFT_BELL
            }
        }
    }
}
