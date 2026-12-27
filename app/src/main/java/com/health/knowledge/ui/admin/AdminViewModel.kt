package com.health.knowledge.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.health.knowledge.data.repository.ArticleRepository
import com.health.knowledge.domain.model.Article
import com.health.knowledge.domain.model.toDomain
import com.health.knowledge.security.AdminPasswordChangeOutcome
import com.health.knowledge.util.UserPreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val message: String? = null,
    val error: String? = null
)

data class AdminAnalyticsState(
    val totalActivePosts: Int = 0,
    val totalReactions: Int = 0,
    val totalVerifications: Int = 0,
    val pinnedCount: Int = 0,
    val cloudSyncedCount: Int = 0,
    val draftCount: Int = 0,
    val pendingReviewCount: Int = 0,
    val bookmarkedCount: Int = 0,
    val categoryDistribution: List<Pair<String, Int>> = emptyList(),
    val topReactedPosts: List<Article> = emptyList()
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class AdminViewModel @Inject constructor(
    private val repository: ArticleRepository,
    private val prefsManager: UserPreferencesManager
) : ViewModel() {

    val isAdminMode: StateFlow<Boolean> = prefsManager.isAdminMode

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    private val _newRecoveryCode = MutableStateFlow<String?>(null)
    val newRecoveryCode: StateFlow<String?> = _newRecoveryCode.asStateFlow()

    private val _manageQuery = MutableStateFlow("")
    val manageQuery: StateFlow<String> = _manageQuery.asStateFlow()

    // Filter: "all" | "pending" | "pinned" | "firebase" | "drafts"
    private val _manageFilter = MutableStateFlow("all")
    val manageFilter: StateFlow<String> = _manageFilter.asStateFlow()

    val managedArticles: StateFlow<List<Article>> = combine(
        _manageQuery.debounce(200),
        _manageFilter
    ) { query, filter ->
        Pair(query, filter)
    }.flatMapLatest { (query, _) ->
        repository.searchArticlesAdmin(query)
    }.combine(_manageFilter) { entities, filter ->
        val domainList = entities.map { it.toDomain() }
        when (filter) {
            "pending" -> domainList.filter { !it.isReviewed && !it.isDraft }
            "pinned" -> domainList.filter { it.isPinned && !it.isDraft }
            "firebase" -> domainList.filter { it.syncedFromFirebase && !it.isDraft }
            "drafts" -> domainList.filter { it.isDraft }
            else -> domainList
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val analyticsState: StateFlow<AdminAnalyticsState> = repository.searchArticlesAdmin("")
        .map { entities ->
            val all = entities.map { it.toDomain() }
            val active = all.filter { !it.isDraft && it.isReviewed }
            val drafts = all.filter { it.isDraft }
            val pending = all.filter { !it.isReviewed && !it.isDraft }

            val catCounts = mutableMapOf<String, Int>()
            for (art in active) {
                for (cat in art.categories) {
                    val clean = cat.trim()
                    if (clean.isNotBlank()) {
                        catCounts[clean] = (catCounts[clean] ?: 0) + 1
                    }
                }
            }

            AdminAnalyticsState(
                totalActivePosts = active.size,
                totalReactions = active.sumOf { it.reactions },
                totalVerifications = active.sumOf { it.verifiedCount },
                pinnedCount = active.count { it.isPinned },
                cloudSyncedCount = active.count { it.syncedFromFirebase },
                draftCount = drafts.size,
                pendingReviewCount = pending.size,
                bookmarkedCount = active.count { it.isBookmarked },
                categoryDistribution = catCounts.entries
                    .map { it.key to it.value }
                    .sortedByDescending { it.second },
                topReactedPosts = active.sortedByDescending { it.reactions }.take(8)
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminAnalyticsState())

    fun onManageQueryChange(query: String) {
        _manageQuery.value = query
    }

    fun onManageFilterChange(filter: String) {
        _manageFilter.value = filter
    }

    fun submitArticle(
        title: String,
        content: String,
        medicines: String,
        selectedCategories: List<String>,
        photoUrl: String,
        isPinned: Boolean,
        source: String = ""
    ) {
        if (_uiState.value.isLoading) return
        if (title.isBlank() || content.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "শিরোনাম এবং বিষয়বস্তু পূরণ করুন")
            return
        }

        viewModelScope.launch {
            _uiState.value = AdminUiState(isLoading = true)
            try {
                val result = repository.addArticleToFirebase(
                    title = title.trim(),
                    content = content.trim(),
                    medicines = medicines.trim(),
                    categories = selectedCategories.joinToString(","),
                    photoUrl = photoUrl.trim(),
                    date = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault())
                        .format(java.util.Date()),
                    isPinned = isPinned,
                    source = source.trim()
                )
                _uiState.value = if (result.isSuccess) {
                    AdminUiState(isSuccess = true, message = "✅ সফলভাবে পোস্ট যোগ ও গ্লোবাল সিঙ্ক হয়েছে!")
                } else {
                    AdminUiState(error = "আপলোড ব্যর্থ হয়েছে।")
                }
            } catch (e: Exception) {
                _uiState.value = AdminUiState(error = "আপলোড ব্যর্থ হয়েছে।")
            }
        }
    }

    fun saveAsDraft(
        title: String,
        content: String,
        medicines: String,
        selectedCategories: List<String>,
        photoUrl: String,
        isPinned: Boolean,
        source: String = ""
    ) {
        if (_uiState.value.isLoading) return
        if (title.isBlank() || content.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "ড্রাফট সেভ করতে অন্তত শিরোনাম এবং বিষয়বস্তু লিখুন")
            return
        }

        viewModelScope.launch {
            _uiState.value = AdminUiState(isLoading = true)
            try {
                val savedId = repository.saveDraftArticle(
                    title = title.trim(),
                    content = content.trim(),
                    medicines = medicines.trim(),
                    categories = selectedCategories.joinToString(","),
                    photoUrl = photoUrl.trim(),
                    date = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault())
                        .format(java.util.Date()),
                    isPinned = isPinned,
                    source = source.trim()
                )
                _uiState.value = if (savedId > 0L) {
                    AdminUiState(isSuccess = true, message = "📝 পোস্টটি ড্রাফট হিসেবে সেভ করা হয়েছে!")
                } else {
                    AdminUiState(error = "ড্রাফট সেভ করা যায়নি। আবার চেষ্টা করুন।")
                }
            } catch (e: Exception) {
                _uiState.value = AdminUiState(error = "ড্রাফট সেভ করা যায়নি। আবার চেষ্টা করুন।")
            }
        }
    }

    fun approveArticle(article: Article) {
        viewModelScope.launch {
            _uiState.value = AdminUiState(isLoading = true)
            try {
                val res = repository.approveArticle(article)
                _uiState.value = if (res.isSuccess) {
                    AdminUiState(isSuccess = true, message = "✅ পোস্টটি অনুমোদিত ও পাবলিক করা হয়েছে! নোটিফিকেশন পাঠানো হয়েছে।")
                } else {
                    AdminUiState(error = "পোস্ট অনুমোদন ব্যর্থ হয়েছে")
                }
            } catch (e: Exception) {
                _uiState.value = AdminUiState(error = "পোস্ট অনুমোদন ব্যর্থ হয়েছে")
            }
        }
    }

    fun publishDraft(article: Article) {
        viewModelScope.launch {
            _uiState.value = AdminUiState(isLoading = true)
            try {
                val res = repository.publishDraftArticle(article)
                _uiState.value = if (res.isSuccess) {
                    AdminUiState(isSuccess = true, message = "🚀 ড্রাফট পোস্ট সফলভাবে পাবলিশ হয়েছে!")
                } else {
                    AdminUiState(error = "ড্রাফট পাবলিশ ব্যর্থ হয়েছে")
                }
            } catch (e: Exception) {
                _uiState.value = AdminUiState(error = "ড্রাফট পাবলিশ ব্যর্থ হয়েছে")
            }
        }
    }

    fun togglePin(article: Article) {
        viewModelScope.launch {
            try {
                val expectedPinned = !article.isPinned
                repository.togglePinArticle(article)
                val updated = repository.getById(article.id)
                if (updated != null && updated.isPinned == expectedPinned) {
                    val msg = if (expectedPinned) "📌 পোস্ট পিন করা হয়েছে" else "পিন সরানো হয়েছে"
                    _uiState.value = AdminUiState(isSuccess = true, message = msg)
                } else {
                    _uiState.value = AdminUiState(error = "পিন পরিবর্তন ব্যর্থ হয়েছে")
                }
            } catch (e: Exception) {
                _uiState.value = AdminUiState(error = "পিন পরিবর্তন ব্যর্থ হয়েছে")
            }
        }
    }

    fun updateArticle(
        article: Article,
        title: String,
        content: String,
        medicines: String,
        categories: String,
        photoUrl: String,
        source: String = ""
    ) {
        if (title.isBlank() || content.isBlank()) {
            _uiState.value = AdminUiState(error = "শিরোনাম এবং বিষয়বস্তু খালি রাখা যাবে না")
            return
        }
        viewModelScope.launch {
            _uiState.value = AdminUiState(isLoading = true)
            try {
                repository.updateArticleGlobally(
                    article = article,
                    title = title.trim(),
                    content = content.trim(),
                    medicines = medicines.trim(),
                    categories = categories.trim(),
                    photoUrl = photoUrl.trim(),
                    isReviewed = true,
                    source = source.trim()
                )
                val updated = repository.getById(article.id)
                if (updated != null && updated.title == title.trim() && updated.content == content.trim()) {
                    _uiState.value = AdminUiState(isSuccess = true, message = "✅ পোস্ট আপডেট ও রিভিউ সম্পন্ন হয়েছে!")
                } else {
                    _uiState.value = AdminUiState(error = "পোস্ট আপডেট ব্যর্থ হয়েছে")
                }
            } catch (e: Exception) {
                _uiState.value = AdminUiState(error = "পোস্ট আপডেট ব্যর্থ হয়েছে")
            }
        }
    }

    fun deleteArticle(article: Article) {
        viewModelScope.launch {
            try {
                repository.deleteArticleGlobally(article)
                val updated = repository.getById(article.id)
                if (updated == null || updated.isDeleted) {
                    _uiState.value = AdminUiState(isSuccess = true, message = "🗑️ পোস্ট ডিলিট করা হয়েছে!")
                } else {
                    _uiState.value = AdminUiState(error = "পোস্ট ডিলিট ব্যর্থ হয়েছে")
                }
            } catch (e: Exception) {
                _uiState.value = AdminUiState(error = "পোস্ট ডিলিট ব্যর্থ হয়েছে")
            }
        }
    }

    fun exportFullBackup(onReady: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val json = repository.exportBackupJson(includeAllArticles = true)
                onReady(json)
            } catch (e: Exception) {
                _uiState.value = AdminUiState(error = "ব্যাকআপ এক্সপোর্ট ব্যর্থ হয়েছে")
            }
        }
    }

    fun importFullBackup(jsonString: String) {
        viewModelScope.launch {
            val result = repository.importBackupJson(jsonString)
            result.onSuccess { count ->
                _uiState.value = AdminUiState(isSuccess = true, message = "✅ $count টি পোস্ট/বুকমার্ক সফলভাবে রিস্টোর হয়েছে!")
            }.onFailure {
                _uiState.value = AdminUiState(error = "❌ ব্যাকআপ ফাইল সঠিক নয়")
            }
        }
    }

    fun changePasswordGlobal(newPassword: String, newRecoveryCode: String = "") {
        viewModelScope.launch {
            _uiState.value = AdminUiState(isLoading = true)
            when (val res = repository.changeAdminPasswordGlobal(newPassword, newRecoveryCode)) {
                is AdminPasswordChangeOutcome.Success -> {
                    _newRecoveryCode.value = res.newRecoveryCode
                    _uiState.value = AdminUiState(
                        isSuccess = true,
                        message = if (res.newRecoveryCode != null) {
                            "🔐 পাসওয়ার্ড আপডেট হয়েছে! পুরনো পাসওয়ার্ড অকার্যকর। নতুন রিকভারি কোড একবার দেখানো হচ্ছে।"
                        } else {
                            "🔐 পাসওয়ার্ড আপডেট হয়েছে! পুরনো পাসওয়ার্ড এখন অকার্যকর।"
                        }
                    )
                }
                is AdminPasswordChangeOutcome.Failure -> {
                    _uiState.value = AdminUiState(error = res.message)
                }
            }
        }
    }

    fun dismissNewRecoveryCodeDialog() {
        _newRecoveryCode.value = null
    }

    fun lockAdminMode() {
        prefsManager.lockAdminMode()
    }

    fun clearState() {
        _uiState.value = AdminUiState()
    }
}
