package com.health.knowledge.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.health.knowledge.MainActivity
import com.health.knowledge.pregnancy.PregnancyNotificationLogic
import com.health.knowledge.pregnancy.SmoronikaItem

/**
 * Notification builders and tap targets for the pregnancy emotional notifications:
 * daily স্মরণিকা tip (tap opens that item) and new-week growth news (tap opens dashboard).
 */
object PregnancyNotificationHelper {

    const val CHANNEL_PREGNANCY_EMOTIONAL = "pregnancy_emotional_channel"
    const val EXTRA_OPEN_SMORONIKA_ITEM_ID = "open_pregnancy_smoronika_item_id"
    const val EXTRA_OPEN_PREGNANCY_DASHBOARD = "open_pregnancy_dashboard"
    const val NOTIFICATION_ID_DAILY_TIP = 10101
    const val NOTIFICATION_ID_WEEK = 10102

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_PREGNANCY_EMOTIONAL,
                "গর্ভাবস্থার মিষ্টি রিমাইন্ডার",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "প্রতিদিনের স্মরণিকা টিপস ও নতুন সপ্তাহের খবর"
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun showDailySmoronikaNotification(context: Context, item: SmoronikaItem): Boolean {
        if (!HealthNotificationHelper.hasNotificationPermission(context)) return false
        ensureChannel(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val shortBody = PregnancyNotificationLogic.shortTipBody(item.bodyBn)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_SMORONIKA_ITEM_ID, item.id)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_DAILY_TIP,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_PREGNANCY_EMOTIONAL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("${item.emoji} ${item.titleBn}")
            .setContentText(shortBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(shortBody))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        manager.notify(NOTIFICATION_ID_DAILY_TIP, notification)
        return true
    }

    fun showWeekNotification(context: Context, week: Int): Boolean {
        if (!HealthNotificationHelper.hasNotificationPermission(context)) return false
        ensureChannel(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val text = PregnancyNotificationLogic.weekNotificationText(week)
        val babySize = com.health.knowledge.pregnancy.BabySizeCatalog.forWeek(
            week.coerceIn(
                com.health.knowledge.pregnancy.SmoronikaCatalog.MIN_WEEK,
                com.health.knowledge.pregnancy.SmoronikaCatalog.MAX_WEEK
            )
        )

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_PREGNANCY_DASHBOARD, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_WEEK,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_PREGNANCY_EMOTIONAL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("${babySize.emoji} ${text.titleBn}")
            .setContentText(text.bodyBn)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text.bodyBn))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        manager.notify(NOTIFICATION_ID_WEEK, notification)
        return true
    }
}
