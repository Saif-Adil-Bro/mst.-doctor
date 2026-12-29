package com.health.knowledge.ui.pregnancy

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.health.knowledge.pregnancy.SmoronikaCatalog
import com.health.knowledge.pregnancy.SmoronikaItem
import com.health.knowledge.ui.components.EmptyState
import com.health.knowledge.ui.components.SecondaryButton
import com.health.knowledge.ui.theme.AppText
import com.health.knowledge.ui.theme.CardShape
import com.health.knowledge.ui.theme.ControlShape
import com.health.knowledge.ui.theme.PillShape
import com.health.knowledge.ui.theme.Spacing
import com.health.knowledge.ui.theme.appBorder
import com.health.knowledge.ui.theme.solidOverSurface

/**
 * স্মরণিকা page: warm, mother-addressed remembrance tips with search, category chips,
 * "এই সপ্তাহের জন্য" highlighting, inline accordion details and paginated "আরও দেখুন".
 * The expanded item id is hoisted so the screen back handler collapses an open item first.
 */
@Composable
fun PregnancySmoronikaPage(
    currentWeek: Int?,
    expandedItemId: String?,
    onToggleItem: (String?) -> Unit,
    onBack: () -> Unit,
    showHeader: Boolean = true
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(SmoronikaCatalog.CATEGORY_ALL) }
    var visibleCount by rememberSaveable { mutableIntStateOf(SmoronikaCatalog.PAGE_SIZE) }

    LaunchedEffect(searchQuery, selectedCategory) {
        visibleCount = SmoronikaCatalog.PAGE_SIZE
    }

    val orderedItems = remember(searchQuery, selectedCategory, currentWeek) {
        val filtered = SmoronikaCatalog.items.filter { item ->
            (selectedCategory == SmoronikaCatalog.CATEGORY_ALL || item.categoryBn == selectedCategory) &&
                SmoronikaCatalog.matchesQuery(item, searchQuery)
        }
        SmoronikaCatalog.orderedForWeek(filtered, currentWeek)
    }
    val visibleItems = orderedItems.take(visibleCount)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("smoronika_page"),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        if (showHeader) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("smoronika_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "ড্যাশবোর্ডে ফিরে যান"
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "💌 স্মরণিকা",
                        style = AppText.titleMediumBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "মায়ের মনে ছোঁয়া লাগা ছোট্ট পরামর্শ",
                        style = AppText.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("smoronika_search_field"),
            singleLine = true,
            shape = ControlShape,
            placeholder = {
                Text(
                    text = "শিরোনাম বা লেখা খুঁজুন",
                    style = AppText.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon = if (searchQuery.isNotEmpty()) {
                {
                    IconButton(
                        onClick = { searchQuery = "" },
                        modifier = Modifier.testTag("smoronika_search_clear")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "খোঁজা মুছুন"
                        )
                    }
                }
            } else {
                null
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            val chipCategories = listOf(SmoronikaCatalog.CATEGORY_ALL) + SmoronikaCatalog.categories
            chipCategories.forEachIndexed { index, category ->
                val selected = selectedCategory == category
                FilterChip(
                    selected = selected,
                    onClick = { selectedCategory = category },
                    label = {
                        Text(
                            text = category,
                            style = if (selected) AppText.bodySmallBold else AppText.labelMedium
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("smoronika_category_$index")
                )
            }
        }

        Text(
            text = "মোট ${bnCount(orderedItems.size)} টি স্মরণিকা",
            style = AppText.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (orderedItems.isEmpty()) {
            val hasFilter = searchQuery.isNotBlank() || selectedCategory != SmoronikaCatalog.CATEGORY_ALL
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("smoronika_empty_state")
            ) {
                EmptyState(
                    emoji = "💌",
                    title = "কোনো স্মরণিকা মেলেনি",
                    message = "এই খোঁজে কোনো স্মরণিকা মেলেনি। অন্য শব্দে খুঁজে দেখুন বা ফিল্টার বদলান।",
                    action = if (hasFilter) {
                        {
                            SecondaryButton(
                                onClick = {
                                    searchQuery = ""
                                    selectedCategory = SmoronikaCatalog.CATEGORY_ALL
                                }
                            ) {
                                Text("ফিল্টার রিসেট")
                            }
                        }
                    } else {
                        null
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            visibleItems.forEach { item ->
                val isCurrentWeek = SmoronikaCatalog.isRelevantToWeek(item, currentWeek)
                val expanded = expandedItemId == item.id
                SmoronikaItemCard(
                    item = item,
                    isCurrentWeek = isCurrentWeek,
                    expanded = expanded,
                    onToggle = { onToggleItem(if (expanded) null else item.id) }
                )
            }

            if (visibleCount < orderedItems.size) {
                OutlinedButton(
                    onClick = { visibleCount += SmoronikaCatalog.PAGE_SIZE },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("smoronika_show_more"),
                    shape = ControlShape
                ) {
                    Text(
                        text = "আরও দেখুন",
                        style = AppText.bodySmallBold
                    )
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f).solidOverSurface(),
            shape = CardShape,
            border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("smoronika_disclaimer")
        ) {
            Text(
                text = SmoronikaCatalog.DISCLAIMER_BN,
                style = AppText.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(Spacing.md)
            )
        }
        Spacer(Modifier.heightIn(min = Spacing.xs))
    }
}

private fun bnCount(value: Int): String {
    return com.health.knowledge.habit.HabitScheduleCalculator.toBengaliDigits(value.toString())
}

@Composable
private fun SmoronikaItemCard(
    item: SmoronikaItem,
    isCurrentWeek: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("smoronika_item_${item.id}")
            .clip(CardShape)
            .clickable { onToggle() },
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentWeek) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f).solidOverSurface()
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f).solidOverSurface()
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = if (isCurrentWeek) {
            appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
        } else {
            appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f).solidOverSurface(),
                    shape = CircleShape,
                    border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = item.emoji,
                            style = AppText.headlineMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    if (isCurrentWeek) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f).solidOverSurface(),
                            shape = PillShape
                        ) {
                            Text(
                                text = "এই সপ্তাহের জন্য",
                                style = AppText.labelSmallBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                            )
                        }
                    }
                    Text(
                        text = item.titleBn,
                        style = AppText.titleSmallBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${item.categoryBn} • ${SmoronikaCatalog.weekRangeLabelBn(item)}",
                        style = AppText.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "গুটিয়ে নিন" else "বিস্তারিত দেখুন",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            if (expanded) {
                Text(
                    text = item.bodyBn,
                    style = AppText.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
