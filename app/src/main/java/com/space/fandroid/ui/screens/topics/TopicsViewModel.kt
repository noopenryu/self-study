package com.space.fandroid.ui.screens.topics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.space.fandroid.data.db.ArticleSummaryWithProgress
import com.space.fandroid.data.db.CategoryWithStats
import com.space.fandroid.data.db.ReadingStatus
import com.space.fandroid.data.db.SubjectWithStats
import com.space.fandroid.data.preferences.ReaderPreferencesRepository
import com.space.fandroid.data.repository.WikiRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TopicGroupUi(
    val groupName: String,
    val categories: List<CategoryWithStats>,
)

data class TopicsUiState(
    val isLoaded: Boolean = false,
    val selectedSubjectId: String = ReaderPreferencesRepository.DEFAULT_SUBJECT_ID,
    val availableSubjects: List<SubjectWithStats> = emptyList(),
    val groups: List<TopicGroupUi> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class TopicsViewModel(
    private val repository: WikiRepository,
) : ViewModel() {

    private val subjectCategoriesFlow = repository.selectedSubjectId.flatMapLatest { subjectId ->
        repository.observeCategoriesBySubject(subjectId).map { categories ->
            subjectId to categories
        }
    }

    val uiState: StateFlow<TopicsUiState> = combine(
        repository.observeSubjectsWithStats(),
        subjectCategoriesFlow,
    ) { subjects, (subjectId, categories) ->
        val availableSubjects = subjects.filter { it.isAvailable }
        val groups = categories
            .groupBy { it.groupName.ifBlank { "Chủ đề" } }
            .map { (groupName, list) ->
                TopicGroupUi(
                    groupName = groupName,
                    categories = list,
                )
            }
        TopicsUiState(
            isLoaded = true,
            selectedSubjectId = subjectId,
            availableSubjects = availableSubjects,
            groups = groups,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TopicsUiState(),
    )

    fun selectSubject(subjectId: String) {
        viewModelScope.launch {
            repository.selectSubject(subjectId)
        }
    }

    class Factory(
        private val repository: WikiRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TopicsViewModel(repository) as T
        }
    }
}

data class TopicDetailUiState(
    val articles: List<ArticleSummaryWithProgress> = emptyList(),
    val totalArticles: Int = 0,
    val selectedDifficulty: Int = 0,
    val selectedStatus: ReadingStatus? = null,
)

class TopicDetailViewModel(
    categoryId: String,
    private val repository: WikiRepository,
) : ViewModel() {

    private val selectedDifficulty = MutableStateFlow(0)
    private val selectedStatus = MutableStateFlow<ReadingStatus?>(null)

    val uiState: StateFlow<TopicDetailUiState> = combine(
        repository.observeArticlesByCategory(categoryId),
        selectedDifficulty,
        selectedStatus,
    ) { allArticles, difficulty, status ->
        val filtered = allArticles.filter { article ->
            val matchesDifficulty = difficulty == 0 || article.difficulty == difficulty
            val matchesStatus = status == null || article.status == status
            matchesDifficulty && matchesStatus
        }
        TopicDetailUiState(
            articles = filtered,
            totalArticles = allArticles.size,
            selectedDifficulty = difficulty,
            selectedStatus = status,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TopicDetailUiState(),
    )

    fun selectDifficulty(difficulty: Int) {
        selectedDifficulty.value = difficulty
    }

    fun selectStatus(status: ReadingStatus?) {
        selectedStatus.value = status
    }

    fun clearFilters() {
        selectedDifficulty.value = 0
        selectedStatus.value = null
    }

    fun toggleBookmark(slug: String) {
        viewModelScope.launch {
            repository.toggleBookmark(slug)
        }
    }

    class Factory(
        private val categoryId: String,
        private val repository: WikiRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TopicDetailViewModel(categoryId, repository) as T
        }
    }
}
