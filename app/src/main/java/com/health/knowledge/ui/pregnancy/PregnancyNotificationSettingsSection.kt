package com.health.knowledge.ui.pregnancy

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.health.knowledge.habit.HabitScheduleCalculator
import com.health.knowledge.pregnancy.PregnancyNotificationLogic
import com.health.knowledge.ui.theme.AppText
import com.health.knowledge.ui.theme.CardShape
import com.health.knowledge.ui.theme.ControlShape
import com.health.knowledge.ui.theme.Spacing
import com.health.knowledge.ui.theme.appBorder
import com.health.knowledge.ui.theme.appColors
import com.health.knowledge.ui.theme.solidOverSurface
import com.health.knowledge.util.HealthNotificationHelper

data class PregnancyNotificationSettings(
    val dailyTipEnabled: Boolean = true,
    val dailyTipHour: Int = PregnancyNotificationLogic.DEFAULT_DAILY_TIP_HOUR,
    val dailyTipMinute: Int = PregnancyNotificationLogic.DEFAULT_DAILY_TIP_MINUTE,
    val dailyTipTtsEnabled: Boolean = true,
    val weekEnabled: Boolean = true,
    val weekHour: Int = PregnancyNotificationLogic.DEFAULT_WEEK_HOUR,
    val weekMinute: Int = PregnancyNotificationLogic.DEFAULT_WEEK_MINUTE,
    val medicineEmotionalEnabled: Boolean = true
)

/**
 * Pregnancy notification settings: toggles and time pickers for the daily স্মরণিকা tip,
 * the new-week growth news and the emotional medicine reminder style.
 * When notification permission is off, a clear notice with a button to system settings is shown.
 */
@Composable
fun PregnancyNotificationSettingsSection(
    settings: PregnancyNotificationSettings,
    onToggleDailyTip: (Boolean) -> Unit,
    onToggleDailyTipTts: (Boolean) -> Unit,
    onToggleWeek: (Boolean) -> Unit,
    onToggleMedicineEmotional: (Boolean) -> Unit,
    onChangeDailyTipTime: () -> Unit,
    onChangeWeekTime: () -> Unit
) {
    val context = LocalContext.current
    val permissionGranted = HealthNotificationHelper.hasNotificationPermission(context)
    val dailyTipTimeBn = HabitScheduleCalculator.formatHourMinuteBengali(
        settings.dailyTipHour,
        settings.dailyTipMinute
    )
    val weekTimeBn = HabitScheduleCalculator.formatHourMinuteBengali(
        settings.weekHour,
        settings.weekMinute
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pregnancy_notification_settings"),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f).solidOverSurface()
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.32f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Text(
                text = "💌 মায়ের জন্য মিষ্টি রিমাইন্ডার",
                style = AppText.titleMediumBold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "কোন খবর কখন পেতে চাও, নিজের মতো ঠিক করে নাও।",
                style = AppText.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!permissionGranted) {
                Surface(
                    color = MaterialTheme.appColors.warningContainer,
                    shape = ControlShape,
                    border = appBorder(MaterialTheme.appColors.onWarningContainer.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("preg_notif_perm_warning")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.md),
                        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        Text(
                            text = "নোটিফিকেশন পারমিশন বন্ধ আছে",
                            style = AppText.bodySmallBold,
                            color = MaterialTheme.appColors.onWarningContainer
                        )
                        Text(
                            text = "পারমিশন চালু না থাকলে রিমাইন্ডার এসে পৌঁছাবে না। সিস্টেম সেটিংস থেকে পারমিশন চালু করুন।",
                            style = AppText.labelSmall,
                            color = MaterialTheme.appColors.onWarningContainer
                        )
                        OutlinedButton(
                            onClick = { openSystemNotificationSettings(context) },
                            shape = ControlShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("preg_notif_perm_open_settings")
                        ) {
                            Text(
                                text = "নোটিফিকেশন সেটিংস খুলুন",
                                style = AppText.bodySmallBold
                            )
                        }
                    }
                }
            }

            NotificationSettingToggleRow(
                title = "প্রতিদিনের স্মরণিকা টিপস",
                subtitle = "প্রতিদিন একটি করে মায়ের মনে ছোঁয়া লাগা পরামর্শ, নিজের সপ্তাহ অনুযায়ী",
                checked = settings.dailyTipEnabled,
                tag = "preg_notif_daily_tip_switch",
                onToggle = onToggleDailyTip
            )
            NotificationTimeButton(
                label = "সময়: $dailyTipTimeBn",
                tag = "preg_notif_daily_tip_time",
                enabled = settings.dailyTipEnabled,
                onClick = onChangeDailyTipTime
            )

            NotificationSettingToggleRow(
                title = "প্রতিদিনের বার্তায় ভয়েস (TTS)",
                subtitle = "বন্ধ করলে বার্তা আসবে, কিন্তু এই পথে কোনো ভয়েস বলবে না।",
                checked = settings.dailyTipTtsEnabled,
                tag = "preg_notif_daily_tip_tts_switch",
                onToggle = onToggleDailyTipTts
            )

            NotificationSettingToggleRow(
                title = "নতুন সপ্তাহের খবর",
                subtitle = "সপ্তাহ বদলালে শিশুর ফলের মতো আকার আর মাপের খবর একবার",
                checked = settings.weekEnabled,
                tag = "preg_notif_week_switch",
                onToggle = onToggleWeek
            )
            NotificationTimeButton(
                label = "সময়: $weekTimeBn",
                tag = "preg_notif_week_time",
                enabled = settings.weekEnabled,
                onClick = onChangeWeekTime
            )

            NotificationSettingToggleRow(
                title = "ওষুধ রিমাইন্ডার মায়ের মতো",
                subtitle = "বন্ধ করলে আগের সাধারণ লেখায় ফিরে যাবে। কোনো ডোজের পরামর্শ নয়, শুধু মনে করানো।",
                checked = settings.medicineEmotionalEnabled,
                tag = "preg_notif_med_style_switch",
                onToggle = onToggleMedicineEmotional
            )
        }
    }
}

@Composable
private fun NotificationSettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag(tag)
            .clickable { onToggle(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = AppText.bodySmallBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = AppText.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onToggle
        )
    }
}

@Composable
private fun NotificationTimeButton(
    label: String,
    tag: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = ControlShape,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag(tag)
    ) {
        Text(
            text = "$label • পরিবর্তন",
            style = AppText.bodySmallBold
        )
    }
}

private fun openSystemNotificationSettings(context: Context) {
    val primary = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
    } else {
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}")
        )
    }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(primary) }.onFailure {
        runCatching {
            context.startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:${context.packageName}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}
