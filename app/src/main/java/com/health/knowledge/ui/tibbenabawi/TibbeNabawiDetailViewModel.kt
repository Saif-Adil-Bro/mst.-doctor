package com.health.knowledge.ui.tibbenabawi

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.health.knowledge.data.local.entity.TibbeNabawiEntity
import com.health.knowledge.data.repository.TibbeNabawiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TibbeNabawiDetailViewModel @Inject constructor(
    private val repository: TibbeNabawiRepository,
    private val prefsManager: com.health.knowledge.util.UserPreferencesManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val postId: Int = savedStateHandle.get<Int>("id") ?: 1

    val post: StateFlow<TibbeNabawiEntity?> = repository.getById(postId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _relatedPosts = MutableStateFlow<List<TibbeNabawiEntity>>(emptyList())
    val relatedPosts: StateFlow<List<TibbeNabawiEntity>> = _relatedPosts.asStateFlow()

    val fontSizeSp: StateFlow<Float> = prefsManager.fontSizeSp
    val themeMode: StateFlow<String> = prefsManager.themeMode

    private val _notFound = MutableStateFlow(false)
    val notFound: StateFlow<Boolean> = _notFound.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getById(postId).collect { current ->
                _notFound.value = current == null
                if (current != null) {
                    repository.getByCategory(current.category).collect { categoryPosts ->
                        _relatedPosts.value = categoryPosts
                            .filter { it.id != current.id }
                            .take(5)
                    }
                }
            }
        }
    }

    fun increaseFontSize() = prefsManager.increaseFontSize()

    fun decreaseFontSize() = prefsManager.decreaseFontSize()

    fun resetFontSize() = prefsManager.resetFontSize()

    fun setThemeMode(mode: String) = prefsManager.setThemeMode(mode)

    fun toggleBookmark() {
        val current = post.value ?: return
        viewModelScope.launch {
            repository.toggleBookmark(current.id, current.isBookmarked)
        }
    }
}
