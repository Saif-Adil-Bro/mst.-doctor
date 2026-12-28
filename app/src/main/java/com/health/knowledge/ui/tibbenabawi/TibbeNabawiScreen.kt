package com.health.knowledge.ui.tibbenabawi

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.health.knowledge.data.local.entity.TibbeNabawiEntity
import com.health.knowledge.ui.components.EmptyState
import com.health.knowledge.ui.components.PrimaryButton
import com.health.knowledge.ui.components.TibbeNabawiListSkeleton
import com.health.knowledge.ui.theme.AmiriFontFamily
import com.health.knowledge.ui.theme.AppMotion
import com.health.knowledge.ui.theme.SolaimanLipi
import com.health.knowledge.ui.theme.appBorder
import com.health.knowledge.ui.theme.AppText
import com.health.knowledge.ui.theme.Spacing
import com.health.knowledge.ui.theme.BadgeShape
import com.health.knowledge.ui.theme.ButtonShape
import com.health.knowledge.ui.theme.CompactCardShape
import com.health.knowledge.ui.theme.ControlShape
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TibbeNabawiScreen(
    onBack: () -> Unit,
    onPostClick: (Int) -> Unit,
    initialQuery: String = "",
    viewModel: TibbeNabawiViewModel = hiltViewModel()
) {
    LaunchedEffect(initialQuery) {
        if (initialQuery.isNotBlank()) {
            viewModel.onSearchQueryChange(initialQuery)
        }
    }
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val onlyBookmarked by viewModel.onlyBookmarked.collectAsState()
    val indexMode by viewModel.indexMode.collectAsState()
    val selectedHerb by viewModel.selectedHerb.collectAsState()
    val selectedDisease by viewModel.selectedDisease.collectAsState()

    val categories by viewModel.categories.collectAsState()
    val herbIndexList by viewModel.herbIndexList.collectAsState()
    val diseaseIndexList by viewModel.diseaseIndexList.collectAsState()
    val posts by viewModel.filteredPosts.collectAsState()
    val totalCount by viewModel.totalCount.collectAsState()
    val bookmarkedCount by viewModel.bookmarkedCount.collectAsState()

    var initialSeedTimedOut by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(1200L)
        initialSeedTimedOut = true
    }
    val hasActiveFilter = searchQuery.isNotBlank() ||
        selectedCategory != "সকল" ||
        selectedHerb != null ||
        selectedDisease != null ||
        onlyBookmarked
    val isInitialLoading = totalCount == 0 && !initialSeedTimedOut && !hasActiveFilter

    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()

    val emeraldPrimary = MaterialTheme.colorScheme.primary

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                style = AppText.titleLarge,
                                text = "তিব্বে নববী"
                            )
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                color = emeraldPrimary.copy(alpha = 0.15f),
                                shape = BadgeShape
                            ) {
                                Text(
                                    style = AppText.labelSmallSemi,
                                    text = "হাদিস ও সুন্নাহ",
                                    color = emeraldPrimary,
                                    modifier = Modifier.padding(horizontal = Spacing.xs, vertical = Spacing.xs)
                                )
                            }
                        }
                        Text(
                            style = AppText.bodySmall,
                            text = "ইবনুল কাইয়্যিম (রহ:) • মোট $totalCount টি পথ্য ও নির্দেশনা",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "পিছনে যান")
                    }
                },
                actions = {
                    FilledTonalIconToggleButton(
                        checked = onlyBookmarked,
                        onCheckedChange = { viewModel.toggleOnlyBookmarked() },
                        colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
                            checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            checkedContentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        if (onlyBookmarked) {
                            Icon(Icons.Filled.Bookmark, contentDescription = "বুকমার্ক সক্রিয়")
                        } else {
                            BadgedBox(
                                badge = {
                                    if (bookmarkedCount > 0) {
                                        Badge { Text(bookmarkedCount.toString()) }
                                    }
                                }
                            ) {
                                Icon(Icons.Outlined.BookmarkBorder, contentDescription = "বুকমার্ক ফিল্টার")
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        CompositionLocalProvider(
            LocalTextStyle provides MaterialTheme.typography.bodyLarge.copy(
                fontFamily = SolaimanLipi,
                lineHeight = TextUnit.Unspecified
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
            // ── Search Bar ───────────────────────────────────────────
            OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
                placeholder = {
                    Text(
                        "রোগ, ভেষজ বা আরবি নাম দিয়ে খুঁজুন...",
                        style = AppText.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "খুঁজুন",
                        tint = emeraldPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    AnimatedVisibility(
                        visible = searchQuery.isNotBlank(),
                        enter = fadeIn(animationSpec = AppMotion.fastTween()),
                        exit = fadeOut(animationSpec = AppMotion.fastTween())
                    ) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "মুছুন", modifier = Modifier.size(18.dp))
                        }
                    }
                },
                singleLine = true,
                shape = ButtonShape,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = emeraldPrimary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            // ── Index Mode Selector (সকল / ভেষজ সূচিপত্র / রোগের সূচিপত্র) ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                // Tab 1: All Posts
                FilterChip(
                    selected = indexMode == TibbeIndexMode.ALL,
                    onClick = { viewModel.setIndexMode(TibbeIndexMode.ALL) },
                    label = { Text("📋 সকল পোস্ট", style = AppText.bodySmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = emeraldPrimary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.weight(1f)
                )

                // Tab 2: Herb Index
                FilterChip(
                    selected = indexMode == TibbeIndexMode.HERBS,
                    onClick = { viewModel.setIndexMode(TibbeIndexMode.HERBS) },
                    label = { Text("🌿 ভেষজ", style = AppText.bodySmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = emeraldPrimary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.weight(0.9f)
                )

                // Tab 3: Disease Index
                FilterChip(
                    selected = indexMode == TibbeIndexMode.DISEASES,
                    onClick = { viewModel.setIndexMode(TibbeIndexMode.DISEASES) },
                    label = { Text("🩺 রোগ সূচি", style = AppText.bodySmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = emeraldPrimary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            // ── Secondary Horizontal Chips based on Selected Mode ────
            AnimatedContent(
                targetState = indexMode,
                transitionSpec = {
                    fadeIn(animationSpec = AppMotion.fastTween()) togetherWith
                        fadeOut(animationSpec = AppMotion.fastTween())
                },
                label = "tibbe_index_mode_chips"
            ) { mode ->
            when (mode) {
                TibbeIndexMode.ALL -> {
                    // Category Filter Row
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = Spacing.lg, vertical = Spacing.xs),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        item(key = "cat_all") {
                            val isSelected = selectedCategory == "সকল"
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.onCategorySelect("সকল") },
                                label = { Text("সকল (${totalCount})", style = AppText.bodySmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = emeraldPrimary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }

                        items(categories, key = { "cat_$it" }) { category ->
                            val isSelected = selectedCategory == category
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.onCategorySelect(category) },
                                label = {
                                    Text(
                                        "${getCategoryIcon(category)} $category",
                                        style = AppText.bodySmall
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = emeraldPrimary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }

                TibbeIndexMode.HERBS -> {
                    // Herb Index Filter Row
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = Spacing.lg, vertical = Spacing.xs),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        items(herbIndexList, key = { "herb_${it.first}" }) { (herb, count) ->
                            val isSelected = selectedHerb == herb
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.selectHerb(herb) },
                                label = {
                                    Text(
                                        style = if (isSelected) AppText.bodySmallBold else AppText.bodySmall,
                                        text = "🌿 $herb ($count)"
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = emeraldPrimary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }

                TibbeIndexMode.DISEASES -> {
                    // Disease Index Filter Row
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = Spacing.lg, vertical = Spacing.xs),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        items(diseaseIndexList, key = { "disease_${it.first}" }) { (disease, count) ->
                            val isSelected = selectedDisease == disease
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.selectDisease(disease) },
                                label = {
                                    Text(
                                        style = if (isSelected) AppText.bodySmallBold else AppText.bodySmall,
                                        text = "🩺 $disease ($count)"
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = emeraldPrimary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }
            }

            // ── Active Filter Bar / Result Counter ───────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        style = AppText.bodySmallBold,
                        text = "${posts.size}টি ফলাফল",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (selectedHerb != null) {
                        Surface(
                            onClick = { viewModel.selectHerb(null) },
                            color = emeraldPrimary.copy(alpha = 0.15f),
                            shape = BadgeShape
                        ) {
                            Text(
                                style = AppText.labelSmallBold,
                                text = "ভেষজ: $selectedHerb ✕",
                                color = emeraldPrimary,
                                modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                            )
                        }
                    }

                    if (selectedDisease != null) {
                        Surface(
                            onClick = { viewModel.selectDisease(null) },
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            shape = BadgeShape
                        ) {
                            Text(
                                style = AppText.labelSmallBold,
                                text = "রোগ: $selectedDisease ✕",
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                            )
                        }
                    }
                }

                if (hasActiveFilter) {
                    TextButton(
                        onClick = { viewModel.clearAllFilters() },
                        contentPadding = PaddingValues(horizontal = Spacing.sm, vertical = Spacing.xs),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(
                            style = AppText.labelSmallSemi,
                            text = "ফিল্টার রিসেট",
                            color = emeraldPrimary
                        )
                    }
                }
            }

            // ── List of Posts (Skeleton during initial seed, Shared EmptyState, Sleek Cards) ──
            if (isInitialLoading) {
                TibbeNabawiListSkeleton(modifier = Modifier.fillMaxSize())
            } else if (posts.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        emoji = "🌿",
                        title = "কোনো ফলাফল পাওয়া যায়নি",
                        message = "অন্য কোনো রোগ, উপাদান বা আরবি নাম দিয়ে চেষ্টা করুন।",
                        action = if (hasActiveFilter) {
                            {
                                PrimaryButton(onClick = { viewModel.clearAllFilters() }) {
                                    Text("ফিল্টার রিসেট")
                                }
                            }
                        } else null
                    )
                }
            } else {
                val isHerbMode = indexMode == TibbeIndexMode.HERBS || selectedHerb != null
                val groupedPosts = remember(posts, isHerbMode, selectedHerb) {
                    if (isHerbMode && selectedHerb == null) {
                        posts.groupBy { extractCanonicalHerb(it) }
                    } else {
                        emptyMap()
                    }
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = Spacing.lg, vertical = Spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    if (isHerbMode && selectedHerb == null) {
                        // Group by canonical herb (e.g. মধু, দুধ, মাংস, খেজুর, etc.)
                        groupedPosts.forEach { (herbGroup, groupPosts) ->
                            item(key = "group_header_$herbGroup") {
                                Surface(
                                    color = emeraldPrimary.copy(alpha = 0.08f),
                                    shape = ControlShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = Spacing.sm, bottom = Spacing.xs)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            style = AppText.bodyMediumBold,
                                            text = "🌿 $herbGroup",
                                            color = emeraldPrimary
                                        )
                                        Text(
                                            style = AppText.labelSmallSemi,
                                            text = "${groupPosts.size}টি নির্দেশনা",
                                            color = emeraldPrimary.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }
                            items(
                                items = groupPosts,
                                key = { it.id },
                                contentType = { "tibbe_compact_card" }
                            ) { post ->
                                TibbeNabawiCompactCard(
                                    post = post,
                                    emeraldPrimary = emeraldPrimary,
                                    displayHerbAsHeading = true,
                                    onClick = { onPostClick(post.id) },
                                    onToggleBookmark = { viewModel.toggleBookmark(post) }
                                )
                            }
                        }
                    } else {
                        if (selectedHerb != null) {
                            item(key = "selected_herb_banner") {
                                Surface(
                                    color = emeraldPrimary.copy(alpha = 0.12f),
                                    shape = ControlShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = Spacing.xs)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                                        ) {
                                            Text("🌿", style = AppText.bodyLarge)
                                            Text(
                                                style = AppText.bodyMediumBold,
                                                text = selectedHerb ?: "",
                                                color = emeraldPrimary
                                            )
                                        }
                                        Text(
                                            style = AppText.labelSmallSemi,
                                            text = "${posts.size}টি হাদিস ও সুন্নাহ নির্দেশনা",
                                            color = emeraldPrimary
                                        )
                                    }
                                }
                            }
                        }

                        items(
                            items = posts,
                            key = { it.id },
                            contentType = { "tibbe_compact_card" }
                        ) { post ->
                            TibbeNabawiCompactCard(
                                post = post,
                                emeraldPrimary = emeraldPrimary,
                                displayHerbAsHeading = isHerbMode,
                                onClick = { onPostClick(post.id) },
                                onToggleBookmark = { viewModel.toggleBookmark(post) }
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

/**
 * Compact, sleek card design (height ~75dp) with leading icon,
 * category/Arabic pill, single-line title, and subtitle metadata.
 */
@Composable
private fun TibbeNabawiCompactCard(
    post: TibbeNabawiEntity,
    emeraldPrimary: Color,
    displayHerbAsHeading: Boolean = false,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val canonicalHerb = remember(post) { extractCanonicalHerb(post) }
    val cardIcon = remember(post.category, canonicalHerb, displayHerbAsHeading) {
        if (displayHerbAsHeading) {
            when (canonicalHerb) {
                "মধু" -> "🍯"
                "দুধ" -> "🥛"
                "মাংস" -> "🥩"
                "খেজুর" -> "🌴"
                "কালোজিরা" -> "🌿"
                "সুরমা (কোহল)" -> "👁️"
                "জলপাই ও তেল" -> "🫒"
                "যব ও বার্লি" -> "🌾"
                "লাউ" -> "🥬"
                "আঙ্গুর ও কিসমিস" -> "🍇"
                "ডালিম" -> "🍎"
                "ডুমুর" -> "🫐"
                "আদা" -> "🫚"
                "মেহেদি" -> "🌿"
                "সোনামুখী" -> "🌱"
                "সিরকা (ভিনেগার)" -> "🍶"
                "মাছ" -> "🐟"
                "ডিম" -> "🥚"
                "লেবু" -> "🍋"
                "শসা" -> "🥒"
                "রসুন" -> "🧄"
                "পেঁয়াজ" -> "🧅"
                "মেথি" -> "🌱"
                "সুগন্ধি ও মিস্ক" -> "🧴"
                else -> getCategoryIcon(post.category)
            }
        } else {
            getCategoryIcon(post.category)
        }
    }
    val diseasesText = remember(post.diseases) {
        if (post.diseases.isBlank()) ""
        else post.diseases.split(",").take(2).joinToString(", ")
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = CompactCardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = appBorder()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            // ── 1. Leading Category/Herb Icon Avatar ──────────────
            Surface(
                modifier = Modifier.size(42.dp),
                shape = ControlShape,
                color = emeraldPrimary.copy(alpha = 0.12f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        style = AppText.headlineMedium,
                        text = cardIcon
                    )
                }
            }

            // ── 2. Middle Content (Pills, Title, Metadata) ────────
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                // Top Tag Line (Herb name or Category + Arabic Name)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    val headingText = if (displayHerbAsHeading) "🌿 $canonicalHerb" else post.category
                    Text(
                        style = AppText.labelSmallBold,
                        text = headingText,
                        fontFamily = SolaimanLipi,
                        color = emeraldPrimary
                    )

                    if (!post.arabicName.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = BadgeShape
                        ) {
                            Text(
                                style = AppText.labelSmallBold.copy(
                                    fontFamily = AmiriFontFamily,
                                    textDirection = TextDirection.Rtl
                                ),
                                text = post.arabicName,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = Spacing.xs, vertical = Spacing.xs)
                            )
                        }
                    }
                }

                // Title (Single line, compact)
                Text(
                    style = AppText.titleSmall,
                    text = post.title,
                    fontFamily = SolaimanLipi,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Subtitle Line: Food / Category & Disease
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val subLabel = if (displayHerbAsHeading) post.category else post.foodName.ifBlank { "পথ্য" }
                    val subPrefix = if (displayHerbAsHeading) "📁" else "🌱"
                    Text(
                        style = AppText.labelSmall,
                        text = "$subPrefix $subLabel",
                        fontFamily = SolaimanLipi,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    if (diseasesText.isNotBlank()) {
                        Text(
                            style = AppText.labelSmall,
                            text = " • 🩺 $diseasesText",
                            fontFamily = SolaimanLipi,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                }
            }

            // ── 3. Trailing Bookmark & Chevron ────────────────────
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (post.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "বুকমার্ক",
                        tint = if (post.isBookmarked) emeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun getCategoryIcon(category: String): String {
    return when {
        category.contains("শাকসবজি") || category.contains("ভেষজ") -> "🌿"
        category.contains("ফলমূল") -> "🍎"
        category.contains("খাদ্য") || category.contains("পানীয়") -> "🍯"
        category.contains("তরল") || category.contains("পথ্য") -> "🥣"
        category.contains("মাংস") || category.contains("প্রাণিজ") -> "🥩"
        category.contains("তেল") || category.contains("সুগন্ধি") -> "🧴"
        category.contains("রোগভিত্তিক") -> "🩺"
        category.contains("চিকিৎসা") -> "🩹"
        category.contains("স্বাস্থ্যবিধি") -> "🏃"
        category.contains("আধ্যাত্মিক") || category.contains("দোয়া") || category.contains("রুকিয়াহ") -> "🤲"
        else -> "📖"
    }
}
