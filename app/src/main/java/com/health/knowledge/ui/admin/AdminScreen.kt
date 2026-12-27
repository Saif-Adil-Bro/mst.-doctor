package com.health.knowledge.ui.admin

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.health.knowledge.domain.model.Article
import com.health.knowledge.security.AdminPasswordPolicy
import com.health.knowledge.ui.components.AppTopBar
import com.health.knowledge.ui.components.AppTopBarStyle
import com.health.knowledge.ui.home.categories
import com.health.knowledge.ui.theme.appBorder
import com.health.knowledge.ui.theme.solidOverSurface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.health.knowledge.ui.theme.AppText
import com.health.knowledge.ui.theme.Spacing
import com.health.knowledge.ui.theme.BadgeShape
import com.health.knowledge.ui.theme.ButtonShape
import com.health.knowledge.ui.theme.CardShape
import com.health.knowledge.ui.theme.CompactCardShape
import com.health.knowledge.ui.theme.ControlShape
import com.health.knowledge.ui.theme.appColors
import com.health.knowledge.ui.components.EmptyState
import com.health.knowledge.ui.components.PrimaryButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    onBack: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel()
) {
    val isAdminMode by viewModel.isAdminMode.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val managedArticles by viewModel.managedArticles.collectAsState()
    val manageQuery by viewModel.manageQuery.collectAsState()
    val manageFilter by viewModel.manageFilter.collectAsState()
    val analytics by viewModel.analyticsState.collectAsState()
    val newRecoveryCode by viewModel.newRecoveryCode.collectAsState()

    LaunchedEffect(isAdminMode) {
        if (!isAdminMode) {
            onBack()
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showHeaderMenu by remember { mutableStateOf(false) }
    var editingArticle by remember { mutableStateOf<Article?>(null) }
    var deletingArticle by remember { mutableStateOf<Article?>(null) }

    LaunchedEffect(uiState.isSuccess, uiState.error) {
        if (uiState.isSuccess || uiState.error != null) {
            kotlinx.coroutines.delay(2500)
            viewModel.clearState()
        }
    }

    // Edit / Review Dialog (includes Cover Photo CDN URL & Source)
    editingArticle?.let { article ->
        EditArticleDialog(
            article = article,
            onDismiss = { editingArticle = null },
            onSave = { newTitle, newContent, newMeds, newCats, newPhotoUrl, newSource ->
                viewModel.updateArticle(article, newTitle, newContent, newMeds, newCats, newPhotoUrl, newSource)
                editingArticle = null
            }
        )
    }

    // Global Delete Confirmation Dialog
    deletingArticle?.let { article ->
        AlertDialog(
            onDismissRequest = { deletingArticle = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg),
            title = { Text("ডিলিট নিশ্চিত করুন") },
            text = { Text("আপনি কি নিশ্চিত যে \"${article.title.take(60)}...\" পোস্টটি ডিলিট করতে চান?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteArticle(article)
                        deletingArticle = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("হ্যাঁ, ডিলিট করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingArticle = null }) {
                    Text("বাতিল")
                }
            }
        )
    }

    newRecoveryCode?.let { code ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissNewRecoveryCodeDialog() },
            icon = { Icon(Icons.Default.Key, null) },
            title = { Text("🔑 নতুন রিকভারি কোড") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Text(
                        "এই রিকভারি কোডটি শুধু এই একবারই দেখানো হবে। এখনই নিরাপদ স্থানে লিখে রাখুন। পুরনো রিকভারি কোড এখন অকার্যকর।",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = ControlShape,
                        border = appBorder(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = code,
                            style = AppText.titleLarge,
                            modifier = Modifier.padding(Spacing.lg)
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.dismissNewRecoveryCodeDialog() }) {
                    Text("সংরক্ষণ করেছি")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            Column {
                AppTopBar(
                    title = "🛠️ অ্যাডমিন কন্ট্রোল প্যানেল",
                    onBack = onBack,
                    style = AppTopBarStyle.Primary,
                    actions = {
                        Box {
                            IconButton(onClick = { showHeaderMenu = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "আরও অপশন")
                            }
                            DropdownMenu(
                                expanded = showHeaderMenu,
                                onDismissRequest = { showHeaderMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("🔑 সেটিংস ও ব্যাকআপ", style = AppText.bodyMedium) },
                                    leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) },
                                    onClick = {
                                        showHeaderMenu = false
                                        selectedTab = 3
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("🔒 অ্যাডমিন মোড লক করুন", style = AppText.bodyMedium) },
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                    onClick = {
                                        showHeaderMenu = false
                                        viewModel.lockAdminMode()
                                        onBack()
                                    }
                                )
                            }
                        }
                    }
                )

                ScrollableTabRow(
                    selectedTabIndex = selectedTab.coerceIn(0, 2),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    edgePadding = 8.dp
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("➕ নতুন পোস্ট") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("📋 ম্যানেজ (${managedArticles.size})") }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("📊 অ্যানালিটিক্স") }
                    )
                }

                if (selectedTab == 3) {
                    Surface(color = MaterialTheme.colorScheme.primary) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🔑 সেটিংস ও ব্যাকআপ",
                                style = AppText.bodySmallBold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            TextButton(onClick = { selectedTab = 0 }) {
                                Text(
                                    text = "পোস্টে ফিরুন",
                                    style = AppText.labelSmallBold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            // Status Banner
            uiState.message?.let { msg ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.lg, vertical = Spacing.sm),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Text(
                        style = AppText.titleLarge,
                        text = msg,
                        modifier = Modifier.padding(Spacing.md),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            uiState.error?.let { err ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.lg, vertical = Spacing.sm),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Text(
                        style = AppText.titleLarge,
                        text = err,
                        modifier = Modifier.padding(Spacing.md),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            when (selectedTab) {
                0 -> AddPostTab(
                    isLoading = uiState.isLoading,
                    isSuccess = uiState.isSuccess,
                    onSubmit = { title, content, meds, cats, photoUrl, isPinned, source ->
                        viewModel.submitArticle(title, content, meds, cats, photoUrl, isPinned, source)
                    },
                    onSaveDraft = { title, content, meds, cats, photoUrl, isPinned, source ->
                        viewModel.saveAsDraft(title, content, meds, cats, photoUrl, isPinned, source)
                    }
                )
                1 -> ManagePostsTab(
                    articles = managedArticles,
                    searchQuery = manageQuery,
                    selectedFilter = manageFilter,
                    draftCount = analytics.draftCount,
                    pendingCount = analytics.pendingReviewCount,
                    onQueryChange = viewModel::onManageQueryChange,
                    onFilterChange = viewModel::onManageFilterChange,
                    onPinToggle = viewModel::togglePin,
                    onPublishDraft = viewModel::publishDraft,
                    onApproveClick = viewModel::approveArticle,
                    onEditClick = { editingArticle = it },
                    onDeleteClick = { deletingArticle = it }
                )
                2 -> AdminAnalyticsTab(analytics = analytics)
                3 -> AdminSettingsTab(
                    isLoading = uiState.isLoading,
                    onChangePasswordGlobal = { newPass, newRec ->
                        viewModel.changePasswordGlobal(newPass, newRec)
                    },
                    onExportBackup = viewModel::exportFullBackup,
                    onImportBackup = viewModel::importFullBackup,
                    onLockAdmin = {
                        viewModel.lockAdminMode()
                        onBack()
                    }
                )
            }
        }
    }
}

@Composable
private fun AddPostTab(
    isLoading: Boolean,
    isSuccess: Boolean,
    onSubmit: (String, String, String, List<String>, String, Boolean, String) -> Unit,
    onSaveDraft: (String, String, String, List<String>, String, Boolean, String) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var medicines by remember { mutableStateOf("") }
    var source by remember { mutableStateOf("") }
    var photoUrl by remember { mutableStateOf("") }
    var selectedCategories by remember { mutableStateOf(setOf<String>()) }
    var isPinned by remember { mutableStateOf(false) }

    LaunchedEffect(isSuccess) {
        if (isSuccess) {
            title = ""
            content = ""
            medicines = ""
            source = ""
            photoUrl = ""
            selectedCategories = emptySet()
            isPinned = false
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("শিরোনাম *") },
                placeholder = { Text("যেমন: চোখে ব্যথার সমাধান") },
                modifier = Modifier.fillMaxWidth(),
                shape = ButtonShape
            )
        }

        item {
            OutlinedTextField(
                value = photoUrl,
                onValueChange = { photoUrl = it },
                label = { Text("🖼️ কভার ফটো / থাম্বনেইল CDN লিংক (ঐচ্ছিক)") },
                placeholder = { Text("https://example.com/image.jpg") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Image, null) },
                trailingIcon = {
                    if (photoUrl.isNotBlank()) {
                        IconButton(onClick = { photoUrl = "" }) {
                            Icon(Icons.Default.Clear, null)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = ButtonShape
            )
        }

        if (photoUrl.startsWith("http://") || photoUrl.startsWith("https://")) {
            item {
                Card(
                    shape = ButtonShape,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(photoUrl.trim())
                            .crossfade(true)
                            .build(),
                        contentDescription = "কভার প্রিভিউ",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight()
                            .heightIn(max = 200.dp)
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("বিস্তারিত বিষয়বস্তু *") },
                placeholder = { Text("সমস্যা ও সমাধান বিস্তারিত লিখুন...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                shape = ButtonShape
            )
        }

        item {
            OutlinedTextField(
                value = medicines,
                onValueChange = { medicines = it },
                label = { Text("ভেষজ/উপাদান (কমা দিয়ে আলাদা করুন)") },
                placeholder = { Text("যেমন: হলুদ,আদা,মধু") },
                modifier = Modifier.fillMaxWidth(),
                shape = ButtonShape
            )
        }

        item {
            OutlinedTextField(
                value = source,
                onValueChange = { source = it },
                label = { Text("📚 তথ্যসূত্র / সোর্স (ঐচ্ছিক)") },
                placeholder = { Text("যেমন: আয়ুর্বেদ শাস্ত্র / ডা. পরামর্শ / রিসার্চ জার্নাল") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.MenuBook, null) },
                modifier = Modifier.fillMaxWidth(),
                shape = ButtonShape
            )
        }

        item {
            Card(
                shape = ButtonShape,
                border = appBorder(),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f).solidOverSurface())
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.lg, vertical = Spacing.md),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("📌 হোমপেজে পিন করে রাখুন", style = AppText.titleLarge)
                        Text("পিন করলে সবার উপরে দেখাবে", style = MaterialTheme.typography.labelSmall)
                    }
                    Switch(checked = isPinned, onCheckedChange = { isPinned = it })
                }
            }
        }

        item {
            Text("বিভাগ নির্বাচন করুন:", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            val adminCategories = remember {
                categories + listOf(
                    "প্রেগন্যান্সি" to "🤰",
                    "প্রেগন্যান্সি_পূর্ব" to "🌱",
                    "প্রেগন্যান্সি_গর্ভকালীন" to "👶",
                    "প্রেগন্যান্সি_পুরুষ" to "👨"
                )
            }
            val chunkedCategories = adminCategories.chunked(2)
            chunkedCategories.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    row.forEach { (category, emoji) ->
                        FilterChip(
                            selected = selectedCategories.contains(category),
                            onClick = {
                                selectedCategories = if (selectedCategories.contains(category)) {
                                    selectedCategories - category
                                } else {
                                    selectedCategories + category
                                }
                            },
                            label = { Text("$emoji ${category.replace("_", " ")}") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                OutlinedButton(
                    onClick = {
                        onSaveDraft(title, content, medicines, selectedCategories.toList(), photoUrl, isPinned, source)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    enabled = !isLoading,
                    shape = ButtonShape
                ) {
                    Icon(Icons.Default.EditNote, null)
                    Spacer(Modifier.width(6.dp))
                    Text("ড্রাফট সেভ", style = AppText.titleLarge)
                }

                Button(
                    onClick = {
                        onSubmit(title, content, medicines, selectedCategories.toList(), photoUrl, isPinned, source)
                    },
                    modifier = Modifier
                        .weight(1.3f)
                        .height(54.dp),
                    enabled = !isLoading,
                    shape = ButtonShape
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.Default.CloudUpload, null)
                        Spacer(Modifier.width(8.dp))
                        Text("প্রকাশ করুন", style = AppText.titleLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun ManagePostsTab(
    articles: List<Article>,
    searchQuery: String,
    selectedFilter: String,
    draftCount: Int,
    pendingCount: Int,
    onQueryChange: (String) -> Unit,
    onFilterChange: (String) -> Unit,
    onPinToggle: (Article) -> Unit,
    onPublishDraft: (Article) -> Unit,
    onApproveClick: (Article) -> Unit,
    onEditClick: (Article) -> Unit,
    onDeleteClick: (Article) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onQueryChange,
            placeholder = { Text("ম্যানেজ করার জন্য পোস্ট খুঁজুন...") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Clear, null)
                    }
                }
            },
            singleLine = true,
            shape = ButtonShape,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg, vertical = Spacing.sm)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = Spacing.lg),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            item {
                FilterChip(
                    selected = selectedFilter == "all",
                    onClick = { onFilterChange("all") },
                    label = { Text("সব পোস্ট") }
                )
            }
            item {
                FilterChip(
                    selected = selectedFilter == "pending",
                    onClick = { onFilterChange("pending") },
                    label = { Text("⏳ পেন্ডিং রিভিউ ($pendingCount)") }
                )
            }
            item {
                FilterChip(
                    selected = selectedFilter == "pinned",
                    onClick = { onFilterChange("pinned") },
                    label = { Text("📌 পিন করা") }
                )
            }
            item {
                FilterChip(
                    selected = selectedFilter == "firebase",
                    onClick = { onFilterChange("firebase") },
                    label = { Text("☁️ ক্লাউড পোস্ট") }
                )
            }
            item {
                FilterChip(
                    selected = selectedFilter == "drafts",
                    onClick = { onFilterChange("drafts") },
                    label = { Text("📝 ড্রাফটস ($draftCount)") }
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            if (articles.isEmpty()) {
                item(key = "manage_empty_state") {
                    EmptyState(
                        emoji = "📋",
                        title = if (searchQuery.isNotBlank() || selectedFilter != "all") {
                            "এই ফিল্টারে কোনো পোস্ট পাওয়া যায়নি"
                        } else {
                            "এখনো কোনো পোস্ট নেই"
                        },
                        message = if (searchQuery.isNotBlank() || selectedFilter != "all") {
                            "অন্য শব্দ বা ফিল্টার বেছে দেখুন"
                        } else {
                            "নতুন পোস্ট যোগ করলে এখানে ম্যানেজ করা যাবে"
                        },
                        modifier = Modifier.fillMaxWidth(),
                        action = if (searchQuery.isNotBlank() || selectedFilter != "all") {
                            {
                                PrimaryButton(
                                    onClick = {
                                        onQueryChange("")
                                        onFilterChange("all")
                                    }
                                ) {
                                    Text("ফিল্টার রিসেট করুন")
                                }
                            }
                        } else null
                    )
                }
            } else {
            items(articles, key = { it.id }) { article ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CompactCardShape,
                    border = appBorder(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (article.isDraft)
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f).solidOverSurface()
                        else if (!article.isReviewed)
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f).solidOverSurface()
                        else
                            MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(Spacing.lg)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                if (!article.isReviewed && !article.isDraft) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondary,
                                        shape = BadgeShape
                                    ) {
                                        Text(
                                            "⏳ পেন্ডিং রিভিউ",
                                            modifier = Modifier.padding(horizontal = Spacing.xs, vertical = Spacing.xs),
                                            style = AppText.labelSmallBold,
                                            color = MaterialTheme.colorScheme.onSecondary
                                        )
                                    }
                                }
                                if (article.isDraft) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondary,
                                        shape = BadgeShape
                                    ) {
                                        Text(
                                            "📝 ড্রাফট",
                                            modifier = Modifier.padding(horizontal = Spacing.xs, vertical = Spacing.xs),
                                            style = AppText.labelSmallBold,
                                            color = MaterialTheme.colorScheme.onSecondary
                                        )
                                    }
                                }
                                if (article.isPinned) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = BadgeShape
                                    ) {
                                        Text(
                                            "📌 পিন করা",
                                            modifier = Modifier.padding(horizontal = Spacing.xs, vertical = Spacing.xs),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                                Text(
                                    "📅 ${article.date} • ❤️ ${article.reactions} • ✅ ${article.verifiedCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = article.title,
                            style = AppText.bodyMediumBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = article.content,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (article.source.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "📚 সূত্র: ${article.source}",
                                style = AppText.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        // Action Buttons: Approve / Publish Draft / Pin, Review/Edit, Global Delete
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            if (!article.isReviewed && !article.isDraft) {
                                Button(
                                    onClick = { onApproveClick(article) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.appColors.success),
                                    modifier = Modifier.weight(1.2f),
                                    contentPadding = PaddingValues(horizontal = Spacing.sm, vertical = Spacing.xs)
                                ) {
                                    Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("অনুমোদন", style = MaterialTheme.typography.labelMedium)
                                }
                            } else if (article.isDraft) {
                                Button(
                                    onClick = { onPublishDraft(article) },
                                    modifier = Modifier.weight(1.1f),
                                    contentPadding = PaddingValues(horizontal = Spacing.sm, vertical = Spacing.xs)
                                ) {
                                    Icon(Icons.Default.RocketLaunch, null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("পাবলিশ", style = MaterialTheme.typography.labelMedium)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { onPinToggle(article) },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = Spacing.sm, vertical = Spacing.xs)
                                ) {
                                    Icon(Icons.Default.PushPin, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (article.isPinned) "আনপিন" else "পিন", style = MaterialTheme.typography.labelMedium)
                                }
                            }

                            OutlinedButton(
                                onClick = { onEditClick(article) },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = Spacing.sm, vertical = Spacing.xs)
                            ) {
                                Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("এডিট/রিভিউ", style = MaterialTheme.typography.labelMedium)
                            }

                            Button(
                                onClick = { onDeleteClick(article) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = Spacing.sm, vertical = Spacing.xs)
                            ) {
                                Icon(Icons.Default.Delete, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("ডিলিট", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun AdminAnalyticsTab(analytics: AdminAnalyticsState) {
    val hasAnyData = analytics.totalActivePosts > 0 || analytics.draftCount > 0 || analytics.pendingReviewCount > 0
    if (!hasAnyData) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(Spacing.lg),
            contentAlignment = Alignment.Center
        ) {
            EmptyState(
                emoji = "📊",
                title = "এখনো কোনো অ্যানালিটিক্স ডেটা নেই",
                message = "পোস্ট যোগ, পাবলিশ বা অনুমোদন করলে পরিসংখ্যান এখানে দেখা যাবে।"
            )
        }
        return
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        // 1. Summary Metric Grid
        item {
            Text("📊 সার্বিক পরিসংখ্যান", style = AppText.titleMediumBold)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                MetricStatCard(
                    title = "সক্রিয় পোস্ট",
                    value = "${analytics.totalActivePosts}",
                    icon = "📚",
                    modifier = Modifier.weight(1f)
                )
                MetricStatCard(
                    title = "মোট রিঅ্যাকশন",
                    value = "${analytics.totalReactions}",
                    icon = "❤️",
                    modifier = Modifier.weight(1f)
                )
                MetricStatCard(
                    title = "পরীক্ষিত ভেরিফাই",
                    value = "${analytics.totalVerifications}",
                    icon = "✅",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                MetricStatCard(
                    title = "পেন্ডিং রিভিউ",
                    value = "${analytics.pendingReviewCount}",
                    icon = "⏳",
                    modifier = Modifier.weight(1f)
                )
                MetricStatCard(
                    title = "ড্রাফট পোস্ট",
                    value = "${analytics.draftCount}",
                    icon = "📝",
                    modifier = Modifier.weight(1f)
                )
                MetricStatCard(
                    title = "পিন করা",
                    value = "${analytics.pinnedCount}",
                    icon = "📌",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 2. Category Distribution Bars
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = CardShape,
                border = appBorder(),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(Spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    Text(
                        "🏷️ বিভাগ অনুযায়ী পোস্টের বণ্টন",
                        style = AppText.titleMediumBold
                    )
                    if (analytics.categoryDistribution.isEmpty()) {
                        EmptyState(
                            emoji = "🏷️",
                            title = "কোনো বিভাগের ডেটা নেই",
                            message = "পোস্টে বিভাগ যোগ করলে এখানে বণ্টন দেখা যাবে।",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    val maxCatCount = (analytics.categoryDistribution.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                    analytics.categoryDistribution.forEach { (cat, count) ->
                        val fraction = (count.toFloat() / maxCatCount.toFloat()).coerceIn(0.05f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = cat.replace("_", " "),
                                    style = AppText.labelMedium
                                )
                                Text(
                                    text = "$count টি পোস্ট",
                                    style = AppText.labelSmallBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { fraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(BadgeShape),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 3. Top Reacted Posts Leaderboard
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = CardShape,
                border = appBorder(),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(Spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    Text(
                        "🔥 সর্বোচ্চ রিঅ্যাকশন পাওয়া পোস্টসমূহ",
                        style = AppText.titleMediumBold
                    )
                    if (analytics.topReactedPosts.isEmpty()) {
                        EmptyState(
                            emoji = "📊",
                            title = "এখনো কোনো পোস্টের রিঅ্যাকশন নেই",
                            message = "পোস্টে রিঅ্যাকশন এলে এখানে তালিকা দেখা যাবে।",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    analytics.topReactedPosts.forEachIndexed { index, art ->
                        Surface(
                            shape = ControlShape,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(Spacing.md),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "#${index + 1}  ${art.title}",
                                    style = AppText.bodySmallSemi,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "❤️ ${art.reactions} • ✅ ${art.verifiedCount}",
                                    style = AppText.bodySmallBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricStatCard(
    title: String,
    value: String,
    icon: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = CompactCardShape,
        border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f).solidOverSurface()
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, style = AppText.headlineMedium)
            Spacer(Modifier.height(4.dp))
            Text(value, style = AppText.titleLarge)
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun EditArticleDialog(
    article: Article,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf(article.title) }
    var content by remember { mutableStateOf(article.content) }
    var medicines by remember { mutableStateOf(article.medicines.joinToString(",")) }
    var cats by remember { mutableStateOf(article.categories.joinToString(",")) }
    var source by remember { mutableStateOf(article.source) }
    var photoUrl by remember {
        mutableStateOf(if (article.photoPath.startsWith("http")) article.photoPath else "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg),
        title = { Text("✏️ পোস্ট রিভিউ ও এডিট") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("শিরোনাম") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = photoUrl,
                    onValueChange = { photoUrl = it },
                    label = { Text("🖼️ কভার ফটো CDN লিংক (https://...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("বিস্তারিত") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                )
                OutlinedTextField(
                    value = medicines,
                    onValueChange = { medicines = it },
                    label = { Text("ভেষজ/উপাদান (কমা দিয়ে)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = source,
                    onValueChange = { source = it },
                    label = { Text("📚 তথ্যসূত্র / সোর্স (ঐচ্ছিক)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = cats,
                    onValueChange = { cats = it },
                    label = { Text("বিভাগ (কমা দিয়ে)") },
                    modifier = Modifier.fillMaxWidth()
                )

                val availableCats = remember {
                    categories.map { it.first } + listOf(
                        "প্রেগন্যান্সি",
                        "প্রেগন্যান্সি_পূর্ব",
                        "প্রেগন্যান্সি_গর্ভকালীন",
                        "প্রেগন্যান্সি_পুরুষ"
                    )
                }
                val selectedCatSet = cats.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()

                Text("দ্রুত বিভাগ যোগ/বাদ দিন:", style = MaterialTheme.typography.labelSmall)
                val chunkedChips = remember(availableCats) { availableCats.chunked(3) }
                chunkedChips.forEach { rowCats ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        rowCats.forEach { cat ->
                            val isSelected = selectedCatSet.contains(cat)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    val updated = if (isSelected) {
                                        selectedCatSet - cat
                                    } else {
                                        selectedCatSet + cat
                                    }
                                    cats = updated.joinToString(",")
                                },
                                label = { Text(cat.replace("_", " "), style = AppText.labelSmall) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(title, content, medicines, cats, photoUrl, source) }) {
                Text("সেভ ও আপডেট করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}

@Composable
private fun AdminSettingsTab(
    isLoading: Boolean,
    onChangePasswordGlobal: (String, String) -> Unit,
    onExportBackup: ((String) -> Unit) -> Unit,
    onImportBackup: (String) -> Unit,
    onLockAdmin: () -> Unit
) {
    val context = LocalContext.current
    var newPassword by remember { mutableStateOf("") }
    var newRecoveryCode by remember { mutableStateOf("") }
    var pendingExportJson by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val json = pendingExportJson
        if (uri != null && json != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(json) }
                Toast.makeText(context, "✅ সম্পূর্ণ ডাটাবেস ব্যাকআপ সেভ হয়েছে!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "❌ ফাইল সেভ করতে সমস্যা হয়েছে", Toast.LENGTH_SHORT).show()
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
                onImportBackup(json)
            } catch (e: Exception) {
                Toast.makeText(context, "❌ ফাইল পড়তে সমস্যা হয়েছে", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        // 1. Full Database Backup & Restore Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = CompactCardShape,
            border = appBorder(),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Text(
                    "💾 সম্পূর্ণ ডাটাবেস ব্যাকআপ ও এক্সপোর্ট",
                    style = AppText.titleMediumBold
                )
                Text(
                    "সব পোস্ট, বুকমার্ক, নোট এবং কাস্টম ডাটা JSON ফাইল হিসেবে ফোনে ব্যাকআপ রাখুন অথবা রিস্টোর করুন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    Button(
                        onClick = {
                            onExportBackup { json ->
                                pendingExportJson = json
                                val dateStr = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
                                exportLauncher.launch("health_knowledge_full_backup_$dateStr.json")
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.UploadFile, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("এক্সপোর্ট (JSON)")
                    }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "text/*")) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Download, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("ইমপোর্ট (JSON)")
                    }
                }
            }
        }

        // 2. Encrypted & Firestore-Synced Admin Password & Recovery Code Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = CompactCardShape,
            border = appBorder(),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Text(
                    "🔐 এনক্রিপ্টেড পাসওয়ার্ড ও রিকভারি সিস্টেম (Firestore Sync)",
                    style = AppText.titleMediumBold
                )
                Text(
                    "• পাসওয়ার্ড ও রিকভারি কোড PBKDF2 সল্টেড হ্যাশ হিসেবে সুরক্ষিত থাকে এবং Firestore (`appConfig/adminAuth`)-এ সিঙ্ক হয়।\n" +
                    "• পাসওয়ার্ড কমপক্ষে ১০ অক্ষরের হতে হবে। এতে বড় ও ছোট হাতের ইংরেজি অক্ষর এবং একটি সংখ্যা থাকতে হবে।\n" +
                    "• পাসওয়ার্ড বা রিকভারি কোড বদলালে পুরনোটি সঙ্গে সঙ্গে অকার্যকর হয়ে যাবে।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("নতুন অ্যাডমিন পাসওয়ার্ড (কমপক্ষে ১০ অক্ষর) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newRecoveryCode,
                    onValueChange = { newRecoveryCode = it },
                    label = { Text("নতুন মাস্টার রিকভারি কোড (ঐচ্ছিক, কমপক্ষে ৮ অক্ষর)") },
                    placeholder = { Text("খালি রাখলে আগের রিকভারি কোড বহাল থাকবে") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    enabled = AdminPasswordPolicy.isStrongPassword(newPassword) && !isLoading,
                    onClick = {
                        onChangePasswordGlobal(newPassword, newRecoveryCode)
                        newPassword = ""
                        newRecoveryCode = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CloudSync, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("এনক্রিপ্ট ও Firestore-এ আপডেট করুন")
                }
            }
        }

        OutlinedButton(
            onClick = onLockAdmin,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Default.Lock, null)
            Spacer(Modifier.width(8.dp))
            Text("অ্যাডমিন মোড লক করে বের হন")
        }
    }
}
