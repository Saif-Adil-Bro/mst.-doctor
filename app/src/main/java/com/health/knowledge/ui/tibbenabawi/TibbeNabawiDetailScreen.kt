package com.health.knowledge.ui.tibbenabawi

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.health.knowledge.ui.theme.SolaimanLipi
import com.health.knowledge.ui.theme.onePxBorder
import com.health.knowledge.ui.theme.solidOverSurface
import com.health.knowledge.util.ArabicStandaloneBlock
import com.health.knowledge.util.SmartMultilingualBody

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val emeraldPrimary = Color(0xFF1B6B46)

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
            TopAppBar(
                title = {
                    Text(
                        text = "তিব্বে নববী পথ্য",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "পিছনে যান")
                    }
                },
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
            val currentPost = post

        if (currentPost == null) {
            if (notFound) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("📄", fontSize = 44.sp)
                        Text(
                            text = "পথ্যটি পাওয়া যায়নি",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "এই পথ্যটি মুছে ফেলা হয়েছে বা আর পাওয়া যাচ্ছে না।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = onBack) {
                            Text("ফিরে যান")
                        }
                    }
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
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // ── 1. Hero Header Card ──────────────────────────────
                item(key = "hero_header", contentType = "hero_header") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = emeraldPrimary.copy(alpha = 0.08f).solidOverSurface()
                    ),
                    border = onePxBorder()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Category & Page Tag
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = emeraldPrimary,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = currentPost.category,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            if (currentPost.sourcePages.isNotBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(8.dp),
                                    border = onePxBorder()
                                ) {
                                    Text(
                                        text = "📖 পৃষ্ঠা: ${formatPageRangeBn(currentPost.sourcePages)}",
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        // Title
                        Text(
                            text = currentPost.title,
                            fontFamily = SolaimanLipi,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 26.sp
                        )

                        // Arabic Name Hero Banner - Standalone Component with Middle-Center Alignment & RTL
                        if (!currentPost.arabicName.isNullOrBlank()) {
                            ArabicStandaloneBlock(
                                arabicText = currentPost.arabicName,
                                fontSize = 22.sp,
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
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = onePxBorder()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "🌱 মূল উপাদান ও চারিত্রিক বৈশিষ্ট্য",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = emeraldPrimary
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "উপাদান / খাদ্য",
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = currentPost.foodName.ifBlank { "সাধারণ" },
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "প্রকৃতি / মেজাজ",
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = currentPost.nature ?: "উল্লেখ নেই",
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "স্বাদ",
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = currentPost.taste ?: "উল্লেখ নেই",
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        // Target Diseases Flow Chips
                        if (diseasesList.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "যেসব রোগের নিরাময়ে কার্যকর:",
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                diseasesList.forEach { trimmed ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "• $trimmed",
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                }

                // ── 3. Hadith & Detailed Explanation ─────────────────
                item(key = "hadith_details", contentType = "hadith_details") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = onePxBorder()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                text = "হাদিস ও প্রামাণ্য বিবরণ",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = emeraldPrimary
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        SelectionContainer {
                            SmartMultilingualBody(
                                content = currentPost.details,
                                fontSizeSp = 15f,
                                textColor = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                }

                // ── 4. Usage Instructions Box ────────────────────────
                if (!currentPost.usageInstructions.isNullOrBlank()) {
                    item(key = "usage_instructions", contentType = "usage_instructions") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f).solidOverSurface()
                        ),
                        border = onePxBorder()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "🧪 সেবন ও ব্যবহারবিধি",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                            SelectionContainer {
                                SmartMultilingualBody(
                                    content = currentPost.usageInstructions,
                                    fontSizeSp = 14f,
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
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = onePxBorder()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "📚 রেফারেন্স তথ্যসূত্র:",
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = emeraldPrimary
                        )
                        Text(
                            text = "গ্রন্থ: আত-তিব্বুন নববী (إكرام الطب النبوي) — ইমাম ইবনুল কাইয়্যিম আল-জাওযিয়্যাহ (রহিমাহুল্লাহ)",
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (currentPost.sourcePages.isNotBlank()) {
                            Text(
                                text = "মূল কিতাবের পৃষ্ঠা: ${formatPageRangeBn(currentPost.sourcePages)}",
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                }

                // ── 6. Related Posts in Same Category ────────────────
                if (relatedPosts.isNotEmpty()) {
                    item(key = "related_posts", contentType = "related_posts") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "এই ক্যাটাগরির আরও পথ্য ও চিকিৎসা",
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(relatedPosts, key = { it.id }) { item ->
                                Card(
                                    onClick = { onRelatedPostClick(item.id) },
                                    modifier = Modifier
                                        .width(220.dp)
                                        .defaultMinSize(minHeight = 82.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ),
                                    border = onePxBorder()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = item.title,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (item.foodName.isNotBlank()) {
                                            Text(
                                                text = "🌿 ${item.foodName}",
                                                fontSize = 11.sp,
                                                lineHeight = 15.sp,
                                                color = emeraldPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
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
        shape = RoundedCornerShape(14.dp),
        color = cardBg,
        border = BorderStroke(1.dp, borderCol),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header: Type badge and Reference badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeBg
                ) {
                    Text(
                        text = "📜 ${quote.type.ifBlank { "হাদিস" }}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = SolaimanLipi,
                            fontWeight = FontWeight.Bold,
                            color = badgeTextColor
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                if (quote.reference.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = refBadgeBg
                    ) {
                        Text(
                            text = "📖 ${quote.reference}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = SolaimanLipi,
                                fontWeight = FontWeight.Medium,
                                color = refTextColor
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
                        style = TextStyle(
                            fontFamily = FontFamily.Serif,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = arabicTextColor,
                            lineHeight = 36.sp,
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
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "অনুবাদ: ",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = SolaimanLipi,
                                fontWeight = FontWeight.Bold,
                                color = translationLabelColor,
                                fontSize = 14.5.sp
                            )
                        )
                        Text(
                            text = quote.translation,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = SolaimanLipi,
                                fontWeight = FontWeight.Normal,
                                color = translationTextColor,
                                fontSize = 14.5.sp,
                                lineHeight = 22.sp
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
