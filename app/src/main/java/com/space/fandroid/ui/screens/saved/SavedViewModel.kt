package com.space.fandroid.ui.screens.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.space.fandroid.data.db.ArticleSummaryWithProgress
import com.space.fandroid.data.db.ReadingStatus
import com.space.fandroid.data.db.StudyNoteWithArticle
import com.space.fandroid.data.repository.WikiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SavedTab(val label: String) {
    BOOKMARKS("Đánh dấu"),
    PROGRESS("Tiến độ"),
    NOTES("Ghi chú"),
}

enum class ProgressFilter(val label: String) {
    ALL("Tất cả"),
    READING("Đang học"),
    MASTERED("Đã nắm vững"),
}

data class SavedUiState(
    val selectedTab: SavedTab = SavedTab.BOOKMARKS,
    val progressFilter: ProgressFilter = ProgressFilter.ALL,
    val bookmarks: List<ArticleSummaryWithProgress> = emptyList(),
    val readingArticles: List<ArticleSummaryWithProgress> = emptyList(),
    val masteredArticles: List<ArticleSummaryWithProgress> = emptyList(),
    val notes: List<StudyNoteWithArticle> = emptyList(),
)

class SavedViewModel(
    private val repository: WikiRepository,
) : ViewModel() {

    private val selectedTab = MutableStateFlow(SavedTab.BOOKMARKS)
    private val progressFilter = MutableStateFlow(ProgressFilter.ALL)

    private val dataFlow = combine(
        repository.observeBookmarkedArticles(),
        repository.observeArticlesByStatus(ReadingStatus.READING),
        repository.observeArticlesByStatus(ReadingStatus.MASTERED),
        repository.observeAllNotesWithArticles(),
    ) { bookmarks, reading, mastered, notes ->
        SavedDataBundle(bookmarks, reading, mastered, notes)
    }

    val uiState: StateFlow<SavedUiState> = combine(
        selectedTab,
        progressFilter,
        dataFlow,
    ) { tab, filter, data ->
        SavedUiState(
            selectedTab = tab,
            progressFilter = filter,
            bookmarks = data.bookmarks,
            readingArticles = data.reading,
            masteredArticles = data.mastered,
            notes = data.notes,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SavedUiState(),
    )

    fun selectTab(tab: SavedTab) {
        selectedTab.value = tab
    }

    fun selectProgressFilter(filter: ProgressFilter) {
        progressFilter.value = filter
    }

    fun toggleBookmark(slug: String) {
        viewModelScope.launch {
            repository.toggleBookmark(slug)
        }
    }

    private data class SavedDataBundle(
        val bookmarks: List<ArticleSummaryWithProgress>,
        val reading: List<ArticleSummaryWithProgress>,
        val mastered: List<ArticleSummaryWithProgress>,
        val notes: List<StudyNoteWithArticle>,
    )

    class Factory(
        private val repository: WikiRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SavedViewModel(repository) as T
        }
    }
}
