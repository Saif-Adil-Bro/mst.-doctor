package com.health.knowledge.sync

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.health.knowledge.pregnancy.PregnancyNotificationLogic
import com.health.knowledge.util.UserPreferencesManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Exact-alarm scheduler for the pregnancy daily স্মরণিকা tip and weekly growth news.
 * Uses the same AlarmManager pattern as the existing daily tip receiver, and respects
 * the sleep-DND window by delaying the trigger to the end of the sleep window.
 */
@Singleton
class PregnancyNotificationScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val prefsManager: UserPreferencesManager
) {

    fun scheduleAll() {
        scheduleDailyTip()
        scheduleWeekCheck()
    }

    fun scheduleDailyTip() {
        if (!prefsManager.pregnancyDailyTipEnabled.value) {
            cancelAlarm(PregnancyNotificationReceiver.ACTION_PREG_DAILY_TIP, REQ_DAILY_TIP)
            return
        }
        val now = System.currentTimeMillis()
        val triggerAt = PregnancyNotificationLogic.nextDailyTriggerMillis(
            nowMillis = now,
            targetHour = prefsManager.pregnancyDailyTipHour.value,
            targetMinute = prefsManager.pregnancyDailyTipMinute.value,
            dndEnabled = prefsManager.habitSleepDndEnabled.value,
            sleepStartHour = prefsManager.habitSleepStartHour.value,
            sleepStartMinute = prefsManager.habitSleepStartMinute.value,
            sleepEndHour = prefsManager.habitSleepEndHour.value,
            sleepEndMinute = prefsManager.habitSleepEndMinute.value
        )
        setAlarm(PregnancyNotificationReceiver.ACTION_PREG_DAILY_TIP, REQ_DAILY_TIP, triggerAt)
    }

    fun scheduleWeekCheck() {
        if (!prefsManager.pregnancyWeekNotificationEnabled.value) {
            cancelAlarm(PregnancyNotificationReceiver.ACTION_PREG_WEEK_CHECK, REQ_WEEK_CHECK)
            return
        }
        val now = System.currentTimeMillis()
        val triggerAt = PregnancyNotificationLogic.nextDailyTriggerMillis(
            nowMillis = now,
            targetHour = prefsManager.pregnancyWeekNotificationHour.value,
            targetMinute = prefsManager.pregnancyWeekNotificationMinute.value,
            dndEnabled = prefsManager.habitSleepDndEnabled.value,
            sleepStartHour = prefsManager.habitSleepStartHour.value,
            sleepStartMinute = prefsManager.habitSleepStartMinute.value,
            sleepEndHour = prefsManager.habitSleepEndHour.value,
            sleepEndMinute = prefsManager.habitSleepEndMinute.value
        )
        setAlarm(PregnancyNotificationReceiver.ACTION_PREG_WEEK_CHECK, REQ_WEEK_CHECK, triggerAt)
    }

    private fun setAlarm(action: String, requestCode: Int, triggerAtMillis: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildPendingIntent(action, requestCode) ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } catch (_: Exception) {
            // Ignore if restricted by OS
        }
    }

    private fun cancelAlarm(action: String, requestCode: Int) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val pendingIntent = buildPendingIntent(action, requestCode, noCreate = true)
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        } catch (_: Exception) {
            // Ignore cancellation errors
        }
    }

    private fun buildPendingIntent(action: String, requestCode: Int, noCreate: Boolean = false): PendingIntent? {
        val intent = Intent(context, PregnancyNotificationReceiver::class.java).apply {
            this.action = action
        }
        val flags = if (noCreate) {
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        }
        return PendingIntent.getBroadcast(context, requestCode, intent, flags)
    }

    companion object {
        private const val REQ_DAILY_TIP = 10091
        private const val REQ_WEEK_CHECK = 10092
    }
}
