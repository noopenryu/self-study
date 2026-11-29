package com.space.fandroid

import com.space.fandroid.data.db.ArticleEntity
import com.space.fandroid.data.db.ArticleSummaryWithProgress
import com.space.fandroid.data.db.CategoryWithStats
import com.space.fandroid.data.db.LatestReadArticle
import com.space.fandroid.data.db.OverallStudyStats
import com.space.fandroid.data.db.ReadingStatus
import com.space.fandroid.data.db.RoadmapItemWithProgress
import com.space.fandroid.data.db.RoadmapSectionEntity
import com.space.fandroid.data.db.StudyNoteEntity
import com.space.fandroid.data.db.StudyNoteWithArticle
import com.space.fandroid.data.db.SubjectWithStats
import com.space.fandroid.data.db.UserProgressEntity
import com.space.fandroid.data.preferences.ReaderFontFamily
import com.space.fandroid.data.preferences.ReaderSettings
import com.space.fandroid.data.preferences.ReaderTheme
import com.space.fandroid.data.repository.WikiRepository
import com.space.fandroid.data.seed.SeedState
import com.space.fandroid.ui.screens.search.SearchViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun queryDebounce_delaysSearchAndFiltersByQuery() = runTest(testDispatcher) {
        val fakeRepo = FakeWikiRepository(
            articles = listOf(
                sampleArticle("algo/dp/knapsack", "Quy hoạch động cái túi", difficulty = 1),
                sampleArticle("algo/dp/bitmask", "Quy hoạch động trạng thái", difficulty = 3),
                sampleArticle("algo/graph/dijkstra", "Thuật toán Dijkstra", difficulty = 2),
            ),
        )
        val viewModel = SearchViewModel(fakeRepo)
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.onQueryChange("dp")
        // Before 120ms debounce window elapses, search should not have executed yet.
        advanceTimeBy(80)
        assertEquals(0, fakeRepo.searchCallCount)
        assertEquals(emptyList<ArticleSummaryWithProgress>(), viewModel.uiState.value.results)

        // After 120ms debounce window elapses, search executes.
        advanceTimeBy(50)
        advanceUntilIdle()
        assertEquals(1, fakeRepo.searchCallCount)
        assertEquals(2, viewModel.uiState.value.results.size)

        collector.cancel()
    }

    @Test
    fun difficultyFilter_filtersDebouncedResultsWithoutRequerying() = runTest(testDispatcher) {
        val fakeRepo = FakeWikiRepository(
            articles = listOf(
                sampleArticle("algo/dp/intro", "Nhập môn Quy hoạch động", difficulty = 1),
                sampleArticle("algo/dp/tree", "Quy hoạch động trên cây", difficulty = 2),
                sampleArticle("algo/dp/cht", "Kỹ thuật bao lồi DP", difficulty = 3),
            ),
        )
        val viewModel = SearchViewModel(fakeRepo)
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.onQueryChange("dp")
        advanceTimeBy(150)
        advanceUntilIdle()
        assertEquals(3, viewModel.uiState.value.results.size)

        viewModel.selectDifficulty(2)
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.results.size)
        assertEquals("algo/dp/tree", viewModel.uiState.value.results.first().slug)
        assertEquals(1, fakeRepo.searchCallCount)

        viewModel.selectDifficulty(0)
        advanceUntilIdle()
        assertEquals(3, viewModel.uiState.value.results.size)

        collector.cancel()
    }

    @Test
    fun submitAndResultClick_persistRecentSearches() = runTest(testDispatcher) {
        val fakeRepo = FakeWikiRepository(
            articles = listOf(
                sampleArticle("algo/ds/segment-tree", "Cây phân đoạn (Segment Tree)", difficulty = 2),
            ),
        )
        val viewModel = SearchViewModel(fakeRepo)
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.onQueryChange("   ")
        viewModel.submitSearch()
        advanceUntilIdle()
        assertEquals(emptyList<String>(), viewModel.uiState.value.recentSearches)

        viewModel.onQueryChange("Segment Tree")
        viewModel.submitSearch()
        advanceUntilIdle()
        assertEquals(listOf("Segment Tree"), viewModel.uiState.value.recentSearches)

        viewModel.onQueryChange("Dijkstra")
        viewModel.onResultClicked()
        advanceUntilIdle()
        assertEquals(listOf("Dijkstra", "Segment Tree"), viewModel.uiState.value.recentSearches)

        collector.cancel()
    }

    @Test
    fun subjectFilter_filtersResultsBySubject() = runTest(testDispatcher) {
        val fakeRepo = FakeWikiRepository(
            articles = listOf(
                sampleArticle("math/thcs/euclid-and-prime-numbers", "Số nguyên tố Euclid", difficulty = 1, subjectId = "math"),
                sampleArticle("history/vietnam/ly-thuong-kiet-khang-chien-chong-tong-1075-1077", "Lý Thường Kiệt & Sông Như Nguyệt", difficulty = 2, subjectId = "history"),
                sampleArticle("algo/algebra/euclid", "Giải thuật Euclid", difficulty = 1, subjectId = "dsa"),
            ),
        )
        val viewModel = SearchViewModel(fakeRepo)
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.onQueryChange("euclid")
        advanceTimeBy(150)
        advanceUntilIdle()
        assertEquals(2, viewModel.uiState.value.results.size)

        viewModel.selectSubject("math")
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.results.size)
        assertEquals("math", viewModel.uiState.value.results.first().subjectId)

        viewModel.selectSubject("dsa")
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.results.size)
        assertEquals("dsa", viewModel.uiState.value.results.first().subjectId)

        viewModel.onQueryChange("như nguyệt")
        advanceTimeBy(150)
        advanceUntilIdle()
        viewModel.selectSubject("history")
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.results.size)
        assertEquals("history", viewModel.uiState.value.results.first().subjectId)

        collector.cancel()
    }

    private fun sampleArticle(
        slug: String,
        title: String,
        difficulty: Int,
        subjectId: String = "dsa",
    ) = ArticleSummaryWithProgress(
        slug = slug,
        subjectId = subjectId,
        title = title,
        summary = "Tóm tắt $title",
        categoryId = "dp",
        categoryName = "Quy hoạch động",
        difficulty = difficulty,
        readingMinutes = 8,
        tags = slug,
        sortOrder = 0,
        status = ReadingStatus.UNREAD,
        isBookmarked = false,
        scrollProgress = 0f,
        lastOpenedAt = 0L,
    )

    private class FakeWikiRepository(
        private val articles: List<ArticleSummaryWithProgress>,
    ) : WikiRepository {

        var searchCallCount: Int = 0
            private set

        private val _seedState = MutableStateFlow<SeedState>(SeedState.Ready)
        override val seedState: StateFlow<SeedState> = _seedState.asStateFlow()

        private val _readerSettings = MutableStateFlow(ReaderSettings())
        override val readerSettings: Flow<ReaderSettings> = _readerSettings.asStateFlow()

        private val _recentSearches = MutableStateFlow<List<String>>(emptyList())
        override val recentSearches: Flow<List<String>> = _recentSearches.asStateFlow()

        override val selectedSubjectId: Flow<String> = flowOf("math")
        override val dismissedLatestReadAt: Flow<Long> = flowOf(0L)

        override suspend fun ensureSeeded() = Unit
        override suspend fun selectSubject(subjectId: String) = Unit

        override fun observeSubjectsWithStats(): Flow<List<SubjectWithStats>> = flowOf(emptyList())

        override fun observeCategoriesWithStats(): Flow<List<CategoryWithStats>> = flowOf(emptyList())

        override fun observeCategoriesBySubject(subjectId: String): Flow<List<CategoryWithStats>> = flowOf(emptyList())

        override fun observeArticlesByCategory(categoryId: String): Flow<List<ArticleSummaryWithProgress>> =
            flowOf(articles.filter { it.categoryId == categoryId })

        override fun observeArticleBySlug(slug: String): Flow<ArticleEntity?> = flowOf(null)

        override fun observeContinueReading(limit: Int): Flow<List<ArticleSummaryWithProgress>> =
            flowOf(emptyList())

        override fun observeContinueReadingBySubject(subjectId: String, limit: Int): Flow<List<ArticleSummaryWithProgress>> =
            flowOf(emptyList())

        override fun observeLatestReadArticle(): Flow<LatestReadArticle?> = flowOf(null)

        override suspend fun dismissLatestRead(lastOpenedAt: Long) = Unit

        override fun observeRoadmapSections(): Flow<List<RoadmapSectionEntity>> = flowOf(emptyList())

        override fun observeRoadmapSectionsBySubject(subjectId: String): Flow<List<RoadmapSectionEntity>> = flowOf(emptyList())

        override fun observeRoadmapItems(): Flow<List<RoadmapItemWithProgress>> = flowOf(emptyList())

        override fun observeRoadmapItemsBySubject(subjectId: String): Flow<List<RoadmapItemWithProgress>> = flowOf(emptyList())

        override fun search(rawQuery: String): Flow<List<ArticleSummaryWithProgress>> {
            searchCallCount += 1
            val token = rawQuery.trim().lowercase()
            return flowOf(
                articles.filter {
                    it.title.lowercase().contains(token) ||
                        it.slug.lowercase().contains(token) ||
                        it.tags.lowercase().contains(token)
                },
            )
        }

        override fun observeProgress(slug: String): Flow<UserProgressEntity?> = flowOf(null)

        override fun observeBookmarkedArticles(): Flow<List<ArticleSummaryWithProgress>> =
            flowOf(emptyList())

        override fun observeArticlesByStatus(status: ReadingStatus): Flow<List<ArticleSummaryWithProgress>> =
            flowOf(emptyList())

        override fun observeOverallStats(): Flow<OverallStudyStats> =
            flowOf(OverallStudyStats(0, 0, 0, 0, 0))

        override fun observeOverallStatsBySubject(subjectId: String): Flow<OverallStudyStats> =
            flowOf(OverallStudyStats(0, 0, 0, 0, 0))

        override fun observeNote(slug: String): Flow<StudyNoteEntity?> = flowOf(null)

        override fun observeAllNotesWithArticles(): Flow<List<StudyNoteWithArticle>> =
            flowOf(emptyList())

        override suspend fun markOpened(slug: String) = Unit

        override suspend fun updateScrollProgress(
            slug: String,
            scrollProgress: Float,
            lastHeadingId: String?,
        ) = Unit

        override suspend fun toggleMastered(slug: String) = Unit

        override suspend fun setStatus(slug: String, status: ReadingStatus) = Unit

        override suspend fun toggleBookmark(slug: String) = Unit

        override suspend fun saveNote(slug: String, content: String) = Unit

        override suspend fun deleteNote(slug: String) = Unit

        override suspend fun addRecentSearch(query: String) {
            val trimmed = query.trim()
            if (trimmed.isEmpty()) return
            _recentSearches.value = listOf(trimmed) +
                _recentSearches.value.filterNot { it.equals(trimmed, ignoreCase = true) }
        }

        override suspend fun removeRecentSearch(query: String) {
            _recentSearches.value = _recentSearches.value.filterNot { it == query }
        }

        override suspend fun clearRecentSearches() {
            _recentSearches.value = emptyList()
        }

        override suspend fun updateReaderTheme(theme: ReaderTheme) = Unit

        override suspend fun updateFontSizeSp(fontSizeSp: Int) = Unit

        override suspend fun updateFontFamily(fontFamily: ReaderFontFamily) = Unit

        override suspend fun updateLineHeightScale(scale: Float) = Unit

        override suspend fun updateUseDynamicColor(enabled: Boolean) = Unit

        override suspend fun updateReaderSettings(transform: (ReaderSettings) -> ReaderSettings) = Unit
    }
}
