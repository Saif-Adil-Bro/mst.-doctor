package com.health.knowledge.ui.home

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.health.knowledge.domain.model.Article
import com.health.knowledge.ui.theme.appBorder
import com.health.knowledge.ui.theme.solidOverSurface
import com.health.knowledge.util.HealthNotificationHelper
import com.health.knowledge.util.UserPreferencesManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.health.knowledge.ui.theme.AppMotion
import com.health.knowledge.ui.theme.AppText
import com.health.knowledge.ui.theme.Spacing
import com.health.knowledge.ui.theme.ButtonShape
import com.health.knowledge.ui.theme.CardShape
import com.health.knowledge.ui.theme.CompactCardShape
import com.health.knowledge.ui.theme.ControlShape
import com.health.knowledge.ui.theme.DialogShape
import com.health.knowledge.ui.theme.PillShape
import com.health.knowledge.ui.theme.appColors
import com.health.knowledge.ui.components.MetricTile
import com.health.knowledge.ui.theme.Radius
import androidx.compose.foundation.lazy.rememberLazyListState
import com.health.knowledge.ui.components.AppDialog
import com.health.knowledge.ui.components.EmptyState
import com.health.knowledge.ui.components.PrimaryButton
import com.health.knowledge.ui.components.SecondaryButton
import com.health.knowledge.ui.components.DestructiveButton

@Composable
fun DailyHealthTipCard(
    article: Article,
    reminderEnabled: Boolean,
    reminderTimeText: String = "",
    onReadClick: () -> Unit,
    onNextTipClick: () -> Unit,
    onToggleReminder: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg, vertical = Spacing.sm)
            .clickable(onClick = onReadClick),
        shape = CardShape,
        border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f).solidOverSurface()
        )
    ) {
        Column(modifier = Modifier.padding(Spacing.lg)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isTibbe = article.id < 0 || article.categories.contains("তিব্বে নববী")
                val badgeColor = if (isTibbe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary
                val badgeText = if (isTibbe) "🌿 আজকের তিব্বে নববী টিপস" else "💡 আজকের স্বাস্থ্য টিপস"

                Surface(
                    color = badgeColor,
                    shape = PillShape
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            badgeText,
                            style = AppText.bodySmallBold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (reminderEnabled && reminderTimeText.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            shape = ButtonShape,
                            modifier = Modifier
                                .clip(ButtonShape)
                                .clickable(onClick = onToggleReminder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.NotificationsActive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    style = AppText.labelSmallBold,
                                    text = reminderTimeText,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(Modifier.width(4.dp))
                    }

                    IconButton(
                        onClick = onToggleReminder,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            if (reminderEnabled) Icons.Filled.NotificationsActive else Icons.Outlined.NotificationsOff,
                            contentDescription = "রিমাইন্ডার",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onNextTipClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "পরবর্তী টিপস",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = article.title,
                style = AppText.titleMediumBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = article.content,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (article.medicines.isNotEmpty()) {
                    Text(
                        text = "🌿 ${article.medicines.take(3).joinToString(", ")}",
                        style = AppText.labelSmallSemi,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = "বিস্তারিত পড়ুন →",
                    style = AppText.bodySmallBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun SortAndResultsHeader(
    headerText: String,
    sortOrder: String,
    onSortChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg, vertical = Spacing.xs)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = headerText,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                SortChipItem(
                    label = "✨ নতুন",
                    selected = sortOrder == UserPreferencesManager.SORT_NEWEST,
                    onClick = { onSortChange(UserPreferencesManager.SORT_NEWEST) }
                )
                SortChipItem(
                    label = "🔥 জনপ্রিয়",
                    selected = sortOrder == UserPreferencesManager.SORT_POPULAR,
                    onClick = { onSortChange(UserPreferencesManager.SORT_POPULAR) }
                )
                SortChipItem(
                    label = "📜 পুরাতন",
                    selected = sortOrder == UserPreferencesManager.SORT_OLDEST,
                    onClick = { onSortChange(UserPreferencesManager.SORT_OLDEST) }
                )
            }
        }
    }
}

@Composable
private fun SortChipItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = CompactCardShape,
        border = if (selected) null else appBorder(MaterialTheme.colorScheme.outlineVariant),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .clip(CompactCardShape)
            .clickable(onClick = onClick)
    ) {
        Text(
            style = if (selected) AppText.labelSmallBold else AppText.labelSmall,
            text = label,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
        )
    }
}

@Composable
fun ThemeAndReminderDialog(
    currentThemeMode: String,
    reminderEnabled: Boolean,
    reminderHour: Int = 8,
    reminderMinute: Int = 0,
    formattedReminderTime: String = "সকাল ০৮:০০ (AM)",
    onSelectTheme: (String) -> Unit,
    onToggleReminder: (Boolean) -> Unit,
    onTimeSelected: (hour: Int, minute: Int) -> Unit = { _, _ -> },
    onSendTestNotification: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var pendingTestAfterPermission by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            onToggleReminder(true)
            if (pendingTestAfterPermission) {
                pendingTestAfterPermission = false
                onSendTestNotification()
            } else {
                Toast.makeText(context, "🔔 দৈনিক স্বাস্থ্য টিপস রিমাইন্ডার চালু হয়েছে!", Toast.LENGTH_SHORT).show()
            }
        } else {
            pendingTestAfterPermission = false
            Toast.makeText(
                context,
                "⚠️ নোটিফিকেশন পেতে ফোনের সেটিংস থেকে Notification পারমিশন Allow করুন",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.md),
        shape = DialogShape,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        icon = { Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("🎨 রিডিং থিম ও রিমাইন্ডার", style = AppText.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Text("আপনার চোখের আরামের জন্য পছন্দের রিডিং মোড বেছে নিন:", style = MaterialTheme.typography.bodySmall)

                val themes = listOf(
                    Triple(UserPreferencesManager.THEME_LIGHT, "☀️ লাইট মোড (Pure Light)", "দিনের বেলা পড়ার জন্য পরিষ্কার সাদা-সবুজ থিম"),
                    Triple(UserPreferencesManager.THEME_SEPIA, "📜 সেপিয়া রিডিং মোড (Eye Care)", "দীর্ঘক্ষণ পড়ার জন্য চোখের আরামদায়ক ওয়ার্ম পেপার থিম"),
                    Triple(UserPreferencesManager.THEME_DARK, "🌙 ডার্ক মোড (Night Dark)", "রাতের বেলা কম আলোতে পড়ার জন্য ডার্ক থিম"),
                    Triple(UserPreferencesManager.THEME_SYSTEM, "📱 সিস্টেম ডিফল্ট", "ফোনের সেটিংস অনুযায়ী স্বয়ংক্রিয় পরিবর্তন")
                )

                themes.forEach { (mode, title, subtitle) ->
                    val isSelected = currentThemeMode == mode
                    Surface(
                        shape = ButtonShape,
                        color = if (isSelected)
                            MaterialTheme.colorScheme.primaryContainer.solidOverSurface()
                        else
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f).solidOverSurface(),
                        border = appBorder(
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(ButtonShape)
                            .clickable { onSelectTheme(mode) }
                    ) {
                        Row(
                            modifier = Modifier.padding(Spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = AppText.titleSmall)
                                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            RadioButton(selected = isSelected, onClick = null)
                        }
                    }
                }

                HorizontalDivider(thickness = com.health.knowledge.ui.theme.AppBorderWidth)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("🔔 দৈনিক স্বাস্থ্য টিপস রিমাইন্ডার", style = AppText.titleSmall)
                        Text("প্রতিদিনের কাস্টমাইজড টাইমে পুশ নোটিফিকেশন পান", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = { wantEnable ->
                            if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !HealthNotificationHelper.hasNotificationPermission(context)) {
                                pendingTestAfterPermission = false
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onToggleReminder(wantEnable)
                            }
                        }
                    )
                }

                // Customized Notification Time Selector
                if (reminderEnabled) {
                    Surface(
                        shape = ButtonShape,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f).solidOverSurface(),
                        border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(ButtonShape)
                            .clickable {
                                android.app.TimePickerDialog(
                                    context,
                                    { _, selectedHour, selectedMinute ->
                                        onTimeSelected(selectedHour, selectedMinute)
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !HealthNotificationHelper.hasNotificationPermission(context)) {
                                            pendingTestAfterPermission = false
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "🔔 রিমাইন্ডারের সময় সেট করা হয়েছে!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    reminderHour,
                                    reminderMinute,
                                    false
                                ).show()
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        "নোটিফিকেশনের সময়",
                                        style = AppText.titleSmall
                                    )
                                    Text(
                                        "ডিফল্ট: সকাল ০৮:০০ টা (ট্যাপ করে পরিবর্তন করুন)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = ControlShape
                            ) {
                                Text(
                                    text = formattedReminderTime,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    style = AppText.bodySmallBold,
                                    modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs)
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !HealthNotificationHelper.hasNotificationPermission(context)) {
                                pendingTestAfterPermission = true
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onSendTestNotification()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = ControlShape,
                        border = appBorder(),
                        contentPadding = PaddingValues(vertical = Spacing.sm)
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("টেস্ট নোটিফিকেশন দেখুন", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("সম্পন্ন")
            }
        }
    )
}

@Composable
fun HerbalIndexTabContent(
    herbalIndex: List<HerbalIngredientStat>,
    herbSearchQuery: String,
    selectedHerb: String?,
    selectedMultiCategories: Set<String>,
    filteredArticles: List<Article>,
    isAdminMode: Boolean,
    onHerbQueryChange: (String) -> Unit,
    onSelectHerb: (String?) -> Unit,
    onToggleMultiCategory: (String) -> Unit,
    onClearFilters: () -> Unit,
    onArticleClick: (Int) -> Unit,
    onBookmarkToggle: (Int, Boolean) -> Unit,
    onReactionClick: (Article) -> Unit,
    onVerifyClick: (Article) -> Unit = {},
    onPinToggle: (Article) -> Unit,
    onDeleteClick: (Article) -> Unit,
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    var showAllHerbs by remember { mutableStateOf(false) }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = Spacing.xl)
    ) {
        // 1. Herbal & Multi-Filter Header Card
        item(key = "herbal_header") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.lg, vertical = Spacing.md),
                shape = CardShape,
                border = appBorder(),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f).solidOverSurface()
                )
            ) {
                Column(modifier = Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "🌿 ভেষজ ও উপাদান ইনডেক্স (${herbalIndex.size}টি)",
                                style = AppText.titleMediumBold
                            )
                            Text(
                                "ভেষজ উপাদান বা একাধিক বিভাগ একসাথে ফিল্টার করুন",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (selectedHerb != null || selectedMultiCategories.isNotEmpty() || herbSearchQuery.isNotBlank()) {
                            TextButton(onClick = onClearFilters) {
                                Icon(Icons.Default.FilterAltOff, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("রিসেট", style = AppText.bodySmall)
                            }
                        }
                    }

                    // Multi-select category chips
                    Text("বিভাগ ফিল্টার (একাধিক নির্বাচন করা যাবে):", style = AppText.bodySmallSemi)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        items(categories) { (cat, emoji) ->
                            val isSelected = selectedMultiCategories.contains(cat)
                            FilterChip(
                                selected = isSelected,
                                onClick = { onToggleMultiCategory(cat) },
                                label = { Text(cat.replace("_", " ")) },
                                leadingIcon = { Text(emoji) }
                            )
                        }
                    }

                    // Herbal ingredients cloud
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "জনপ্রিয় ভেষজ উপাদানসমূহ:",
                            style = AppText.bodySmallSemi
                        )
                        if (herbalIndex.size > 12) {
                            TextButton(onClick = { showAllHerbs = !showAllHerbs }) {
                                Text(if (showAllHerbs) "সংক্ষিপ্ত করুন ▲" else "সব দেখুন (${herbalIndex.size}) ▼", style = AppText.bodySmall)
                            }
                        }
                    }

                    val displayedHerbs = if (showAllHerbs) herbalIndex.take(60) else herbalIndex.take(12)
                    val chunkedHerbs = displayedHerbs.chunked(3)
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        chunkedHerbs.forEach { rowHerbs ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                            ) {
                                rowHerbs.forEach { stat ->
                                    val selected = selectedHerb == stat.name
                                    Surface(
                                        shape = ButtonShape,
                                        border = if (selected) null else appBorder(MaterialTheme.colorScheme.outlineVariant),
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(ButtonShape)
                                            .clickable { onSelectHerb(stat.name) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.sm),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "🌿 ${stat.name}",
                                                style = if (selected) AppText.labelSmallBold else AppText.labelSmall,
                                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                style = AppText.labelSmallBold,
                                                text = "${stat.count}",
                                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                                repeat(3 - rowHerbs.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Filtered results count
        item(key = "herbal_results_header") {
            val activeFilters = buildList {
                selectedHerb?.let { add("🌿 $it") }
                if (selectedMultiCategories.isNotEmpty()) {
                    add(selectedMultiCategories.joinToString(", ") { it.replace("_", " ") })
                }
            }.joinToString(" + ")

            Text(
                text = if (activeFilters.isNotEmpty()) {
                    "$activeFilters বিষয়ক সমাধান (${filteredArticles.size}টি)"
                } else {
                    "সকল ভেষজ স্বাস্থ্যতথ্য (${filteredArticles.size}টি)"
                },
                style = AppText.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.xs)
            )
        }

        // 3. Matching articles or empty state
        if (filteredArticles.isEmpty()) {
            item(key = "herbal_empty_state") {
                val hasActiveFilter = selectedHerb != null || selectedMultiCategories.isNotEmpty() || herbSearchQuery.isNotBlank()
                EmptyState(
                    emoji = "🌿",
                    title = if (hasActiveFilter) "এই ফিল্টারে কোনো ভেষজ স্বাস্থ্যতথ্য পাওয়া যায়নি" else "এখনো কোনো ভেষজ স্বাস্থ্যতথ্য নেই",
                    message = if (hasActiveFilter) "অন্য ভেষজ, বিভাগ বা শব্দ বেছে দেখুন" else "নতুন স্বাস্থ্যতথ্য যোগ হলে এখানে দেখা যাবে",
                    modifier = Modifier.fillMaxWidth(),
                    action = if (hasActiveFilter) {
                        {
                            PrimaryButton(onClick = onClearFilters) {
                                Text("ফিল্টার রিসেট করুন")
                            }
                        }
                    } else null
                )
            }
        } else {
            items(
                items = filteredArticles,
                key = { "herb_art_${it.id}" }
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
fun SavedAndHistoryTabContent(
    savedSubTab: String,
    bookmarkedArticles: List<Article>,
    historyArticles: List<Article>,
    notedArticles: List<Article>,
    myArticles: List<Article> = emptyList(),
    myPendingCount: Int = 0,
    myApprovedCount: Int = 0,
    myTotalReactions: Int = 0,
    listState: LazyListState,
    isAdminMode: Boolean,
    onSubTabChange: (String) -> Unit,
    onArticleClick: (Int) -> Unit,
    onBookmarkToggle: (Int, Boolean) -> Unit,
    onReactionClick: (Article) -> Unit,
    onVerifyClick: (Article) -> Unit = {},
    onPinToggle: (Article) -> Unit,
    onDeleteClick: (Article) -> Unit,
    onClearHistory: () -> Unit,
    onExportBackup: ((String) -> Unit) -> Unit,
    onImportBackup: (String, (Result<Int>) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var pendingExportJson by remember { mutableStateOf<String?>(null) }
    var showClearHistoryConfirm by remember { mutableStateOf(false) }
    var pendingRestoreJson by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val json = pendingExportJson
        if (uri != null && json != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(json) }
                Toast.makeText(context, "✅ ব্যাকআপ ফাইল সফলভাবে সেভ হয়েছে!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "❌ ব্যাকআপ সেভ করতে সমস্যা হয়েছে", Toast.LENGTH_SHORT).show()
            }
        }
        pendingExportJson = null
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                if (json.isNotBlank()) {
                    pendingRestoreJson = json
                } else {
                    Toast.makeText(context, "❌ ফাইলটি খালি বা পড়া যায়নি", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "❌ ফাইল পড়তে সমস্যা হয়েছে", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Sub-tabs + Backup/Restore Action Row
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg, vertical = Spacing.sm),
            shape = CardShape,
            border = appBorder(),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f).solidOverSurface()
            )
        ) {
            Column(modifier = Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    item {
                        FilterChip(
                            selected = savedSubTab == "bookmarks",
                            onClick = { onSubTabChange("bookmarks") },
                            label = { Text("🔖 সেভ (${bookmarkedArticles.size})", style = AppText.bodySmall) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = savedSubTab == "my_posts",
                            onClick = { onSubTabChange("my_posts") },
                            label = { Text("✍️ আমার পোস্ট (${myArticles.size})", style = AppText.bodySmall) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = savedSubTab == "history",
                            onClick = { onSubTabChange("history") },
                            label = { Text("🕒 হিস্ট্রি (${historyArticles.size})", style = AppText.bodySmall) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = savedSubTab == "notes",
                            onClick = { onSubTabChange("notes") },
                            label = { Text("📓 নোটস (${notedArticles.size})", style = AppText.bodySmall) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        OutlinedButton(
                            onClick = {
                                onExportBackup { json ->
                                    pendingExportJson = json
                                    val dateStr = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
                                    exportLauncher.launch("health_knowledge_backup_$dateStr.json")
                                }
                            },
                            contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.xs),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.UploadFile, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("ব্যাকআপ এক্সপোর্ট", style = AppText.labelSmall)
                        }

                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "text/*")) },
                            contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.xs),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Download, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("রিস্টোর", style = AppText.labelSmall)
                        }
                    }

                    if (savedSubTab == "history" && historyArticles.isNotEmpty()) {
                        TextButton(
                            onClick = { showClearHistoryConfirm = true },
                            contentPadding = PaddingValues(horizontal = Spacing.sm, vertical = Spacing.xs)
                        ) {
                            Icon(Icons.Default.DeleteSweep, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("মুছুন", style = AppText.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        Crossfade(
            targetState = savedSubTab,
            animationSpec = AppMotion.mediumTween(),
            label = "saved_subtab_crossfade",
            modifier = Modifier.fillMaxSize()
        ) { activeSubTab ->
            val activeList = when (activeSubTab) {
                "history" -> historyArticles
                "notes" -> notedArticles
                "my_posts" -> myArticles
                else -> bookmarkedArticles
            }

            val emptyMessage = when (activeSubTab) {
                "history" -> "এখনো কোনো আর্টিকেল পড়া হয়নি"
                "notes" -> "কোনো আর্টিকেলে এখনো ব্যক্তিগত নোট যোগ করা হয়নি"
                "my_posts" -> "এই ডিভাইস থেকে এখনও কোনো পোস্ট যোগ করা হয়নি। হোম পেজের '+ পোস্ট করুন' বাটন থেকে পোস্ট করতে পারবেন!"
                else -> "কোনো সেভ করা আর্টিকেল নেই"
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = Spacing.lg)
            ) {
                // Analytics Dashboard for My Posts
                if (activeSubTab == "my_posts" && myArticles.isNotEmpty()) {
                    item(key = "my_post_analytics_dashboard") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
                            shape = CardShape,
                            border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f).solidOverSurface()
                            )
                        ) {
                            Column(modifier = Modifier.padding(Spacing.lg)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                                ) {
                                    Text("📊", style = AppText.bodyLarge)
                                    Text(
                                        "আপনার পোস্টের লাইভ অ্যানালিটিক্স",
                                        style = AppText.bodyMediumBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                ) {
                                    MyMetricBox(
                                        title = "মোট পোস্ট",
                                        value = "${myArticles.size}",
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    MyMetricBox(
                                        title = "⏳ পেন্ডিং",
                                        value = "$myPendingCount",
                                        color = MaterialTheme.appColors.warning,
                                        modifier = Modifier.weight(1f)
                                    )
                                    MyMetricBox(
                                        title = "✅ অনুমোদিত",
                                        value = "$myApprovedCount",
                                        color = MaterialTheme.appColors.success,
                                        modifier = Modifier.weight(1f)
                                    )
                                    MyMetricBox(
                                        title = "❤️ রিয়্যাকশন",
                                        value = "$myTotalReactions",
                                        color = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                if (activeList.isEmpty()) {
                    item(key = "empty_saved_subtab") {
                        val (emptyEmoji, emptyTitle) = when (activeSubTab) {
                            "history" -> "🕒" to "পঠিত হিস্ট্রি খালি"
                            "notes" -> "📓" to "কোনো নোট সংরক্ষিত নেই"
                            "my_posts" -> "✍️" to "এখনো কোনো পোস্ট নেই"
                            else -> "🔖" to "কোনো বুকমার্ক নেই"
                        }
                        EmptyState(
                            emoji = emptyEmoji,
                            title = emptyTitle,
                            message = emptyMessage,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    items(
                        items = activeList,
                        key = { "${activeSubTab}_${it.id}" }
                    ) { article ->
                        Column(modifier = Modifier.animateItem()) {
                            if (activeSubTab == "notes" && article.userNote.isNotBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(topStart = Radius.button, topEnd = Radius.button),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = Spacing.xxl)
                                ) {
                                    Text(
                                        text = "📓 আপনার নোট: ${article.userNote}",
                                        style = AppText.labelMedium,
                                        modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs)
                                    )
                                }
                            }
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
    }

    if (showClearHistoryConfirm) {
        AppDialog(
            onDismissRequest = { showClearHistoryConfirm = false },
            title = "পঠিত হিস্ট্রি মুছবেন?",
            icon = {
                Icon(
                    Icons.Default.DeleteSweep,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            confirmButton = {
                DestructiveButton(
                    onClick = {
                        showClearHistoryConfirm = false
                        onClearHistory()
                    }
                ) {
                    Text("মুছে ফেলুন")
                }
            },
            dismissButton = {
                SecondaryButton(onClick = { showClearHistoryConfirm = false }) {
                    Text("বাতিল")
                }
            }
        ) {
            Text("আপনার সব পঠিত আর্টিকেলের হিস্ট্রি মুছে যাবে। এই কাজটি ফিরিয়ে আনা যাবে না।")
        }
    }

    pendingRestoreJson?.let { json ->
        AppDialog(
            onDismissRequest = { pendingRestoreJson = null },
            title = "ব্যাকআপ রিস্টোর করবেন?",
            icon = {
                Icon(
                    Icons.Default.Download,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            confirmButton = {
                PrimaryButton(
                    onClick = {
                        pendingRestoreJson = null
                        onImportBackup(json) { result ->
                            result.onSuccess { count ->
                                Toast.makeText(context, "✅ $count টি বুকমার্ক/নোট সফলভাবে রিস্টোর হয়েছে!", Toast.LENGTH_LONG).show()
                            }.onFailure {
                                Toast.makeText(context, "❌ সঠিক ব্যাকআপ JSON ফাইল নির্বাচন করুন", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                ) {
                    Text("রিস্টোর করুন")
                }
            },
            dismissButton = {
                SecondaryButton(onClick = { pendingRestoreJson = null }) {
                    Text("বাতিল")
                }
            }
        ) {
            Text("এই ব্যাকআপ ফাইল থেকে আপনার সেভ করা বুকমার্ক ও নোট রিস্টোর হবে।")
        }
    }
}

@Composable
private fun MyMetricBox(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    MetricTile(
        value = value,
        label = title,
        accent = color,
        containerColor = color.copy(alpha = 0.14f).solidOverSurface(),
        modifier = modifier
    )
}
