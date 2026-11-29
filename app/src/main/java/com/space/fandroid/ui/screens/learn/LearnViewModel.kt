package com.space.fandroid.ui.screens.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.space.fandroid.data.db.ArticleSummaryWithProgress
import com.space.fandroid.data.db.LatestReadArticle
import com.space.fandroid.data.db.OverallStudyStats
import com.space.fandroid.data.db.ReadingStatus
import com.space.fandroid.data.db.RoadmapItemWithProgress
import com.space.fandroid.data.db.RoadmapSectionEntity
import com.space.fandroid.data.db.SubjectWithStats
import com.space.fandroid.data.preferences.ReaderPreferencesRepository
import com.space.fandroid.data.preferences.ReaderSettings
import com.space.fandroid.data.preferences.ReaderTheme
import com.space.fandroid.data.repository.WikiRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RoadmapSectionUi(
    val section: RoadmapSectionEntity,
    val items: List<RoadmapItemWithProgress>,
    val doneCount: Int,
    val totalCount: Int,
)

data class LearnUiState(
    val isLoaded: Boolean = false,
    val selectedSubjectId: String = ReaderPreferencesRepository.DEFAULT_SUBJECT_ID,
    val subjects: List<SubjectWithStats> = emptyList(),
    val selectedMathLevel: String = "",
    val selectedHistoryRegion: String = "",
    val selectedHistoryLevel: String = "",
    val stats: OverallStudyStats = OverallStudyStats(0, 0, 0, 0, 0),
    val latestReadArticle: LatestReadArticle? = null,
    val continueReading: List<ArticleSummaryWithProgress> = emptyList(),
    val roadmapSections: List<RoadmapSectionUi> = emptyList(),
    val expandedSectionIds: Set<String> = emptySet(),
    val readerSettings: ReaderSettings = ReaderSettings(),
) {
    val activeSubject: SubjectWithStats?
        get() = subjects.firstOrNull { it.id == selectedSubjectId }
            ?: subjects.firstOrNull { it.isAvailable }
}

@OptIn(ExperimentalCoroutinesApi::class)
class LearnViewModel(
    private val repository: WikiRepository,
) : ViewModel() {

    private val expandedSectionIds = MutableStateFlow<Set<String>?>(null)
    private val selectedMathLevel = MutableStateFlow("")
    private val selectedHistoryRegion = MutableStateFlow("")
    private val selectedHistoryLevel = MutableStateFlow("")

    private val latestReadFlow = combine(
        repository.observeLatestReadArticle(),
        repository.dismissedLatestReadAt,
    ) { latest, dismissedAt ->
        if (latest != null && latest.lastOpenedAt > dismissedAt) latest else null
    }

    private val headerDataFlow = combine(
        repository.observeSubjectsWithStats(),
        latestReadFlow,
    ) { subjects, latestRead ->
        subjects to latestRead
    }

    private val subjectDataFlow = repository.selectedSubjectId.flatMapLatest { subjectId ->
        combine(
            repository.observeOverallStatsBySubject(subjectId),
            repository.observeContinueReadingBySubject(subjectId, limit = 6),
            repository.observeRoadmapSectionsBySubject(subjectId),
            repository.observeRoadmapItemsBySubject(subjectId),
        ) { stats, continueReading, sections, items ->
            SubjectDataBundle(
                subjectId = subjectId,
                stats = stats,
                continueReading = continueReading,
                sections = sections,
                items = items,
            )
        }
    }

    private val levelFiltersFlow = combine(
        selectedMathLevel,
        selectedHistoryRegion,
        selectedHistoryLevel,
    ) { mathLevel, historyRegion, historyLevel ->
        LevelFilterState(
            mathLevel = mathLevel,
            historyRegion = historyRegion,
            historyLevel = historyLevel,
        )
    }

    val uiState: StateFlow<LearnUiState> = combine(
        headerDataFlow,
        subjectDataFlow,
        levelFiltersFlow,
        repository.readerSettings,
        expandedSectionIds,
    ) { (subjects, latestRead), subjectData, filters, settings, expanded ->
        val filteredContinueReading = if (latestRead != null) {
            subjectData.continueReading.filterNot { it.slug == latestRead.slug }
        } else {
            subjectData.continueReading
        }
        val activeMathLevel = if (subjectData.subjectId == "math") filters.mathLevel else ""
        val activeHistoryRegion = if (subjectData.subjectId == "history") filters.historyRegion else ""
        val activeHistoryLevel = if (subjectData.subjectId == "history") filters.historyLevel else ""
        val activeLevelFilter = when (subjectData.subjectId) {
            "math" -> activeMathLevel
            "history" -> activeHistoryLevel
            else -> ""
        }
        val regionFilteredItems = when {
            subjectData.subjectId != "history" || activeHistoryRegion.isBlank() -> subjectData.items
            activeHistoryRegion == "vietnam" ->
                subjectData.items.filter { it.articleSlug.startsWith("history/vietnam/") }
            activeHistoryRegion == "china" ->
                subjectData.items.filter { it.articleSlug.startsWith("history/china/") }
            else -> subjectData.items
        }
        val filteredItems = if (activeLevelFilter.isBlank()) {
            regionFilteredItems
        } else {
            regionFilteredItems.filter { it.level.equals(activeLevelFilter, ignoreCase = true) }
        }
        val itemsBySection = filteredItems.groupBy { it.sectionId }
        val hasActiveFilter = activeHistoryRegion.isNotBlank() || activeLevelFilter.isNotBlank()

        val groupedSections = subjectData.sections
            .map { section ->
                val sectionItems = itemsBySection[section.id].orEmpty()
                val doneCount = sectionItems.count { it.status == ReadingStatus.MASTERED }
                RoadmapSectionUi(
                    section = section,
                    items = sectionItems,
                    doneCount = doneCount,
                    totalCount = sectionItems.size,
                )
            }
            .filter { !hasActiveFilter || it.items.isNotEmpty() }

        val effectiveExpanded = expanded ?: run {
            val autoIds = if (
                (subjectData.subjectId == "math" || subjectData.subjectId == "history") &&
                activeLevelFilter.isNotBlank()
            ) {
                groupedSections.map { it.section.id }.toSet()
            } else {
                val firstIncomplete = groupedSections
                    .firstOrNull { it.doneCount < it.totalCount }
                    ?.section?.id
                    ?: groupedSections.firstOrNull()?.section?.id
                setOfNotNull(firstIncomplete)
            }
            if (autoIds.isNotEmpty()) {
                expandedSectionIds.value = autoIds
            }
            autoIds
        }

        LearnUiState(
            isLoaded = true,
            selectedSubjectId = subjectData.subjectId,
            subjects = subjects,
            selectedMathLevel = activeMathLevel,
            selectedHistoryRegion = activeHistoryRegion,
            selectedHistoryLevel = activeHistoryLevel,
            stats = subjectData.stats,
            latestReadArticle = latestRead,
            continueReading = filteredContinueReading,
            roadmapSections = groupedSections,
            expandedSectionIds = effectiveExpanded,
            readerSettings = settings,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LearnUiState(),
    )

    fun selectSubject(subjectId: String) {
        if (subjectId == uiState.value.selectedSubjectId) return
        expandedSectionIds.value = null
        viewModelScope.launch {
            repository.selectSubject(subjectId)
        }
    }

    fun selectMathLevel(level: String) {
        selectedMathLevel.value = level
        expandedSectionIds.value = null
    }

    fun selectHistoryRegion(region: String) {
        if (selectedHistoryRegion.value == region) return
        selectedHistoryRegion.value = region
        selectedHistoryLevel.value = ""
        expandedSectionIds.value = null
    }

    fun selectHistoryLevel(level: String) {
        selectedHistoryLevel.value = level
        expandedSectionIds.value = null
    }

    fun toggleSection(sectionId: String) {
        expandedSectionIds.update { current ->
            val set = current ?: emptySet()
            if (sectionId in set) set - sectionId else set + sectionId
        }
    }

    fun toggleBookmark(slug: String) {
        viewModelScope.launch {
            repository.toggleBookmark(slug)
        }
    }

    fun dismissLatestRead() {
        val latest = uiState.value.latestReadArticle ?: return
        viewModelScope.launch {
            repository.dismissLatestRead(latest.lastOpenedAt)
        }
    }

    fun updateTheme(theme: ReaderTheme) {
        viewModelScope.launch {
            repository.updateReaderTheme(theme)
        }
    }

    fun updateUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateUseDynamicColor(enabled)
        }
    }

    private data class LevelFilterState(
        val mathLevel: String,
        val historyRegion: String,
        val historyLevel: String,
    )

    private data class SubjectDataBundle(
        val subjectId: String,
        val stats: OverallStudyStats,
        val continueReading: List<ArticleSummaryWithProgress>,
        val sections: List<RoadmapSectionEntity>,
        val items: List<RoadmapItemWithProgress>,
    )

    class Factory(
        private val repository: WikiRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LearnViewModel(repository) as T
        }
    }
}
