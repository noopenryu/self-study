package com.space.fandroid.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.space.fandroid.data.db.ArticleSummaryWithProgress
import com.space.fandroid.data.repository.WikiRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val selectedSubjectId: String = "",
    val selectedDifficulty: Int = 0,
    val results: List<ArticleSummaryWithProgress> = emptyList(),
    val recentSearches: List<String> = emptyList(),
    val isSearching: Boolean = false,
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val repository: WikiRepository,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _selectedSubjectId = MutableStateFlow("")
    private val _selectedDifficulty = MutableStateFlow(0)

    private val debouncedSearchFlow = _query
        .map { it.trim() }
        .debounce(120)
        .distinctUntilChanged()
        .flatMapLatest { trimmed ->
            if (trimmed.isEmpty()) {
                flowOf("" to emptyList())
            } else {
                repository.search(trimmed).map { list -> trimmed to list }
            }
        }
        .onStart { emit("" to emptyList()) }

    val uiState: StateFlow<SearchUiState> = combine(
        _query,
        _selectedSubjectId,
        _selectedDifficulty,
        debouncedSearchFlow,
        repository.recentSearches,
    ) { rawQuery, subjectId, difficulty, (completedQuery, rawResults), recents ->
        val trimmedQuery = rawQuery.trim()
        val effectiveResults = if (trimmedQuery.isEmpty()) {
            emptyList()
        } else {
            rawResults.filter { article ->
                val matchesSubject = subjectId.isBlank() || article.subjectId == subjectId
                val matchesDifficulty = difficulty == 0 || article.difficulty == difficulty
                matchesSubject && matchesDifficulty
            }
        }
        SearchUiState(
            query = rawQuery,
            selectedSubjectId = subjectId,
            selectedDifficulty = difficulty,
            results = effectiveResults,
            recentSearches = recents,
            isSearching = trimmedQuery.isNotEmpty() && trimmedQuery != completedQuery,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState(),
    )

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun clearQuery() {
        _query.value = ""
    }

    fun selectSubject(subjectId: String) {
        _selectedSubjectId.value = subjectId
    }

    fun selectDifficulty(difficulty: Int) {
        _selectedDifficulty.value = difficulty
    }

    fun submitSearch() {
        val trimmed = _query.value.trim()
        if (trimmed.isNotEmpty()) {
            viewModelScope.launch {
                repository.addRecentSearch(trimmed)
            }
        }
    }

    fun onResultClicked() {
        submitSearch()
    }

    fun selectSuggestion(suggestion: String) {
        _query.value = suggestion
        viewModelScope.launch {
            repository.addRecentSearch(suggestion)
        }
    }

    fun removeRecentSearch(query: String) {
        viewModelScope.launch {
            repository.removeRecentSearch(query)
        }
    }

    fun clearRecentSearches() {
        viewModelScope.launch {
            repository.clearRecentSearches()
        }
    }

    fun toggleBookmark(slug: String) {
        viewModelScope.launch {
            repository.toggleBookmark(slug)
        }
    }

    class Factory(
        private val repository: WikiRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SearchViewModel(repository) as T
        }
    }
}
