package com.health.knowledge.ui.tibbenabawi

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.stickyHeader
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.health.knowledge.data.local.entity.TibbeNabawiEntity
import com.health.knowledge.data.local.entity.TibbeQuote
import com.health.knowledge.data.local.entity.formatPageRangeBn
import com.health.knowledge.data.local.entity.parsedQuotes
import com.health.knowledge.ui.components.AppTopBar
import com.health.knowledge.ui.components.AppTopBarStyle
import com.health.knowledge.ui.components.ErrorState
import com.health.knowledge.ui.theme.SolaimanLipi
import com.health.knowledge.ui.theme.appBorder
import com.health.knowledge.ui.theme.solidOverSurface
import com.health.knowledge.util.ArabicStandaloneBlock
import com.health.knowledge.util.SmartMultilingualBody
import com.health.knowledge.ui.theme.AppText
import com.health.knowledge.ui.theme.Spacing
import com.health.knowledge.ui.theme.BadgeShape
import com.health.knowledge.ui.theme.ButtonShape
import com.health.knowledge.ui.theme.CardShape
import com.health.knowledge.ui.theme.CompactCardShape
import com.health.knowledge.ui.theme.ControlShape
import com.health.knowledge.ui.detail.FontSizeControlBar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun TibbeNabawiDetailScreen(
    postId: Int,
    onBack: () -> Unit,
    onRelatedPostClick: (Int) -> Unit = {},
    viewModel: TibbeNabawiDetailViewModel = hiltViewModel()
) {
    val post by viewModel.post.collectAsState()
    val notFound by viewModel.notFound.collectAsState()
    val relatedPosts by viewModel.relatedPosts.collectAsState()
    val fontSizeSp by viewModel.fontSizeSp.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val emeraldPrimary = MaterialTheme.colorScheme.primary

    fun buildShareText(item: TibbeNabawiEntity): String {
        val sb = StringBuilder()
        sb.append("🌿 ${item.title}\n")
        if (!item.arabicName.isNullOrBlank()) {
            sb.append("📌 আরবি নাম: ${item.arabicName}\n")
        }
        if (item.foodName.isNotBlank()) {
            sb.append("🌱 উপাদান: ${item.foodName}\n")
        }
        if (!item.nature.isNullOrBlank()) {
            sb.append("🌡️ প্রকৃতি/মেজাজ: ${item.nature}\n")
        }
        if (!item.taste.isNullOrBlank()) {
            sb.append("👅 স্বাদ: ${item.taste}\n")
        }
        if (item.diseases.isNotBlank()) {
            sb.append("🩺 রোগসমূহ: ${item.diseases}\n")
        }
        val quotesList = item.parsedQuotes()
        if (quotesList.isNotEmpty()) {
            quotesList.forEach { q ->
                sb.append("\n📜 ${q.type.ifBlank { "হাদিস" }}:\n")
                if (q.arabic.isNotBlank()) sb.append("${q.arabic}\n")
                if (q.translation.isNotBlank()) sb.append("অনুবাদ: ${q.translation}\n")
                if (q.reference.isNotBlank()) sb.append("সূত্র: ${q.reference}\n")
            }
        }
        sb.append("\n📖 বিবরণ ও হাদিস:\n${item.details}\n")
        if (!item.usageInstructions.isNullOrBlank()) {
            sb.append("\n🧪 সেবন ও ব্যবহারবিধি:\n${item.usageInstructions}\n")
        }
        sb.append("\n📚 সূত্র: আত-তিব্বুন নববী (ইবনুল কাইয়্যিম রহিমাহুল্লাহ)")
        if (item.sourcePages.isNotBlank()) {
            sb.append(" • পৃষ্ঠা: ${formatPageRangeBn(item.sourcePages)}")
        }
        return sb.toString()
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "তিব্বে নববী পথ্য",
                onBack = onBack,
                style = AppTopBarStyle.Surface,
                actions = {
                    post?.let { item ->
                        // Bookmark
                        IconButton(onClick = { viewModel.toggleBookmark() }) {
                            Icon(
                                imageVector = if (item.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "বুকমার্ক",
                                tint = if (item.isBookmarked) emeraldPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Copy
                        IconButton(onClick = {
                            val text = buildShareText(item)
                            clipboardManager.setText(AnnotatedString(text))
                            Toast.makeText(context, "অনুলিপি কপি করা হয়েছে!", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "কপি")
                        }

                        // Share
                        IconButton(onClick = {
                            val text = buildShareText(item)
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, text)
                                putExtra(Intent.EXTRA_SUBJECT, item.title)
                            }
                            context.startActivity(Intent.createChooser(intent, "শেয়ার করুন"))
                        }) {
                            Icon(Icons.Default.Share, contentDescription = "শেয়ার")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        CompositionLocalProvider(
            LocalTextStyle provides MaterialTheme.typography.bodyLarge.copy(
                fontFamily = SolaimanLipi,
                lineHeight = TextUnit.Unspecified
            )
        ) {
            val currentPost = post

        if (currentPost == null) {
            if (notFound) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(Spacing.xxl),
                    contentAlignment = Alignment.Center
                ) {
                    ErrorState(
                        title = "পথ্যটি পাওয়া যায়নি",
                        message = "এই পথ্যটি মুছে ফেলা হয়েছে বা আর পাওয়া যাচ্ছে না।",
                        onRetry = onBack,
                        retryLabel = "ফিরে যান"
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
        } else {
            val diseasesList = remember(currentPost.id, currentPost.diseases) {
                currentPost.diseases.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg)
            ) {
                // ── Reader font-size and theme controls (sticky while scrolling)
                stickyHeader(key = "reader_controls") {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs)) {
                            FontSizeControlBar(
                                fontSizeSp = fontSizeSp,
                                themeMode = themeMode,
                                onDecrease = viewModel::decreaseFontSize,
                                onIncrease = viewModel::increaseFontSize,
                                onReset = viewModel::resetFontSize,
                                onSelectTheme = viewModel::setThemeMode
                            )
                        }
                    }
                }

                // ── 1. Hero Header Card ──────────────────────────────
                item(key = "hero_header", contentType = "hero_header") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = emeraldPrimary.copy(alpha = 0.08f).solidOverSurface()
                    ),
                    border = appBorder()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.xl),
                        verticalArrangement = Arrangement.spacedBy(Spacing.md)
                    ) {
                        // Category & Page Tag
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = emeraldPrimary,
                                shape = ControlShape
                            ) {
                                Text(
                                    style = AppText.bodySmallBold,
                                    text = currentPost.category,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                                )
                            }

                            if (currentPost.sourcePages.isNotBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = ControlShape,
                                    border = appBorder()
                                ) {
                                    Text(
                                        style = AppText.labelSmall,
                                        text = "📖 পৃষ্ঠা: ${formatPageRangeBn(currentPost.sourcePages)}",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                                    )
                                }
                            }
                        }

                        // Title
                        Text(
                            style = AppText.titleLarge,
                            text = currentPost.title,
                            fontFamily = SolaimanLipi,
                            fontSize = (fontSizeSp + 4f).sp,
                            lineHeight = ((fontSizeSp + 4f) * 1.35f).sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // Arabic Name Hero Banner - Standalone Component with Middle-Center Alignment & RTL
                        if (!currentPost.arabicName.isNullOrBlank()) {
                            ArabicStandaloneBlock(
                                arabicText = currentPost.arabicName,
                                fontSize = AppText.headlineLarge.fontSize,
                                textColor = emeraldPrimary,
                                backgroundColor = MaterialTheme.colorScheme.surface
                            )
                        }
                    }
                }
                }

                // ── 2. Quick Specs Properties (Food, Nature, Taste) ─────
                item(key = "quick_specs", contentType = "quick_specs") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = appBorder()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(Spacing.md)
                    ) {
                        Text(
                            style = AppText.bodyMediumBold,
                            text = "🌱 মূল উপাদান ও চারিত্রিক বৈশিষ্ট্য",
                            color = emeraldPrimary
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                            ) {
                                Text(
                                    style = AppText.labelSmall,
                                    text = "উপাদান / খাদ্য",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    style = AppText.bodySmallSemi,
                                    text = currentPost.foodName.ifBlank { "সাধারণ" }
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                            ) {
                                Text(
                                    style = AppText.labelSmall,
                                    text = "প্রকৃতি / মেজাজ",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    style = AppText.bodySmallSemi,
                                    text = currentPost.nature ?: "উল্লেখ নেই"
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                            ) {
                                Text(
                                    style = AppText.labelSmall,
                                    text = "স্বাদ",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    style = AppText.bodySmallSemi,
                                    text = currentPost.taste ?: "উল্লেখ নেই"
                                )
                            }
                        }

                        // Target Diseases Flow Chips
                        if (diseasesList.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                style = AppText.labelMedium,
                                text = "যেসব রোগের নিরাময়ে কার্যকর:",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                                verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                            ) {
                                diseasesList.forEach { trimmed ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                        shape = ControlShape
                                    ) {
                                        Text(
                                            style = AppText.labelMedium,
                                            text = "• $trimmed",
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                }

                // ── 3. Hadith & Detailed Explanation ─────────────────
                if (currentPost.details.isNotBlank()) {
                item(key = "hadith_details", contentType = "hadith_details") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = appBorder()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(Spacing.md)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = emeraldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                style = AppText.bodyMediumBold,
                                text = "হাদিস ও প্রামাণ্য বিবরণ",
                                color = emeraldPrimary
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        SelectionContainer {
                            SmartMultilingualBody(
                                content = currentPost.details,
                                fontSizeSp = fontSizeSp,
                                textColor = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                }
                }

                // ── 4. Usage Instructions Box ────────────────────────
                if (!currentPost.usageInstructions.isNullOrBlank()) {
                    item(key = "usage_instructions", contentType = "usage_instructions") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = CardShape,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f).solidOverSurface()
                        ),
                        border = appBorder()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Spacing.lg),
                            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    style = AppText.bodyMediumBold,
                                    text = "🧪 সেবন ও ব্যবহারবিধি",
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                            SelectionContainer {
                                SmartMultilingualBody(
                                    content = currentPost.usageInstructions,
                                    fontSizeSp = fontSizeSp,
                                    textColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                    }
                }

                // ── 5. Book Reference Footer ─────────────────────────
                item(key = "book_reference", contentType = "book_reference") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = ButtonShape,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = appBorder()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.md),
                        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        Text(
                            style = AppText.labelSmallBold,
                            text = "📚 রেফারেন্স তথ্যসূত্র:",
                            color = emeraldPrimary
                        )
                        Text(
                            style = AppText.bodySmall,
                            text = "গ্রন্থ: আত-তিব্বুন নববী (إكرام الطب النبوي) — ইমাম ইবনুল কাইয়্যিম আল-জাওযিয়্যাহ (রহিমাহুল্লাহ)",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (currentPost.sourcePages.isNotBlank()) {
                            Text(
                                style = AppText.bodySmallSemi,
                                text = "মূল কিতাবের পৃষ্ঠা: ${formatPageRangeBn(currentPost.sourcePages)}",
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                }

                // ── 6. Related Posts in Same Category ────────────────
                if (relatedPosts.isNotEmpty()) {
                    item(key = "related_posts", contentType = "related_posts") {
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        Text(
                            style = AppText.bodyMediumBold,
                            text = "এই ক্যাটাগরির আরও পথ্য ও চিকিৎসা",
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                            contentPadding = PaddingValues(vertical = Spacing.xs)
                        ) {
                            items(relatedPosts, key = { it.id }) { item ->
                                Card(
                                    onClick = { onRelatedPostClick(item.id) },
                                    modifier = Modifier
                                        .width(220.dp)
                                        .defaultMinSize(minHeight = 82.dp),
                                    shape = CompactCardShape,
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ),
                                    border = appBorder()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(Spacing.md),
                                        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                                    ) {
                                        Text(
                                            style = AppText.bodySmallBold,
                                            text = item.title,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (item.foodName.isNotBlank()) {
                                            Text(
                                                style = AppText.labelSmall,
                                                text = "🌿 ${item.foodName}",
                                                color = emeraldPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
        }
    }
}

@Composable
fun TibbeQuoteCard(
    quote: TibbeQuote,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    val cardBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f).solidOverSurface()
    val borderCol = accent.copy(alpha = 0.3f)
    val arabicTextColor = accent
    val translationLabelColor = accent
    val translationTextColor = MaterialTheme.colorScheme.onSurface
    val badgeBg = MaterialTheme.colorScheme.primaryContainer
    val badgeTextColor = MaterialTheme.colorScheme.onPrimaryContainer
    val refBadgeBg = MaterialTheme.colorScheme.surfaceVariant
    val refTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    val dividerColor = MaterialTheme.colorScheme.outlineVariant

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CompactCardShape,
        color = cardBg,
        border = appBorder(borderCol),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg)
        ) {
            // Header: Type badge and Reference badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = BadgeShape,
                    color = badgeBg
                ) {
                    Text(
                        text = "📜 ${quote.type.ifBlank { "হাদিস" }}",
                        style = AppText.labelMediumBold.copy(color = badgeTextColor),
                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                    )
                }

                if (quote.reference.isNotBlank()) {
                    Surface(
                        shape = BadgeShape,
                        color = refBadgeBg
                    ) {
                        Text(
                            text = "📖 ${quote.reference}",
                            style = AppText.labelSmall.copy(color = refTextColor),
                            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                        )
                    }
                }
            }

            // Arabic Matn (Middle-centered, RTL, Serif font, bold, emerald)
            if (quote.arabic.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = quote.arabic,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        style = AppText.arabicLarge.copy(
                            color = arabicTextColor,
                            textDirection = TextDirection.Rtl
                        )
                    )
                }
            }

            // Bengali Translation (Left-to-right, SolaimanLipi font)
            if (quote.translation.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(
                    color = dividerColor,
                    thickness = 0.8.dp,
                    modifier = Modifier.padding(vertical = Spacing.xs)
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "অনুবাদ: ",
                            style = AppText.bodyMediumBold.copy(
                                color = translationLabelColor
                            )
                        )
                        Text(
                            text = quote.translation,
                            style = AppText.bodyMedium.copy(
                                color = translationTextColor
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
