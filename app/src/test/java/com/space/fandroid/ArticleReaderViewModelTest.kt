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
import com.space.fandroid.data.db.TocHeading
import com.space.fandroid.data.db.UserProgressEntity
import com.space.fandroid.data.preferences.ReaderFontFamily
import com.space.fandroid.data.preferences.ReaderSettings
import com.space.fandroid.data.preferences.ReaderTheme
import com.space.fandroid.data.repository.WikiRepository
import com.space.fandroid.data.seed.SeedState
import com.space.fandroid.ui.reader.ArticleReaderViewModel
import com.space.fandroid.ui.reader.InitialRestoreTarget
import com.space.fandroid.ui.reader.NoteSaveState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = StandardTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ArticleReaderViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun init_callsMarkOpened_parsesToc_andResolvesInitialRestoreTarget() = runTest {
        val repo = FakeWikiRepository(
            initialArticle = sampleArticle(
                slug = "algo/dp/knapsack",
                tocJson = """[{"id":"gioi-thieu","text":"Giới thiệu","level":1},{"id":"cai-dat","text":"Cài đặt","level":2}]""",
            ),
            initialProgress = UserProgressEntity(
                articleSlug = "algo/dp/knapsack",
                status = ReadingStatus.READING,
                scrollProgress = 0.45f,
            ),
        )

        val vmWithAnchor = ArticleReaderViewModel(
            slug = "algo/dp/knapsack",
            initialAnchor = "cai-dat",
            repository = repo,
        )
        val collectJob = backgroundScope.launch { vmWithAnchor.uiState.collect {} }
        runCurrent()

        assertEquals(listOf("algo/dp/knapsack"), repo.markOpenedCalls)
        assertEquals(
            listOf(
                TocHeading(id = "gioi-thieu", text = "Giới thiệu", level = 1),
                TocHeading(id = "cai-dat", text = "Cài đặt", level = 2),
            ),
            vmWithAnchor.uiState.value.tocHeadings,
        )
        assertEquals(
            InitialRestoreTarget.Heading("cai-dat"),
            vmWithAnchor.consumeInitialRestoreTarget(vmWithAnchor.uiState.value),
        )
        // Second consumption is a no-op
        assertEquals(
            InitialRestoreTarget.None,
            vmWithAnchor.consumeInitialRestoreTarget(vmWithAnchor.uiState.value),
        )
        collectJob.cancel()

        val vmSavedRatio = ArticleReaderViewModel(
            slug = "algo/dp/knapsack",
            initialAnchor = null,
            repository = repo,
        )
        val ratioCollectJob = backgroundScope.launch { vmSavedRatio.uiState.collect {} }
        runCurrent()
        assertEquals(
            InitialRestoreTarget.Ratio(0.45f),
            vmSavedRatio.consumeInitialRestoreTarget(vmSavedRatio.uiState.value),
        )
        ratioCollectJob.cancel()
    }

    @Test
    fun toggleBookmark_and_toggleMastered_updateProgress() = runTest {
        val repo = FakeWikiRepository(initialArticle = sampleArticle("algo/graph/bfs"))
        val vm = ArticleReaderViewModel("algo/graph/bfs", null, repo)
        val collectJob = backgroundScope.launch { vm.uiState.collect {} }
        runCurrent()

        assertFalse(vm.uiState.value.isBookmarked)
        assertFalse(vm.uiState.value.isMastered)

        vm.toggleBookmark()
        runCurrent()
        assertTrue(vm.uiState.value.isBookmarked)

        vm.toggleMastered()
        runCurrent()
        assertTrue(vm.uiState.value.isMastered)

        vm.toggleMastered()
        runCurrent()
        assertFalse(vm.uiState.value.isMastered)

        collectJob.cancel()
    }

    @Test
    fun updateNoteDraft_debounces400ms_andClearNoteDeletes() = runTest {
        val repo = FakeWikiRepository(initialArticle = sampleArticle("algo/dp/lis"))
        val vm = ArticleReaderViewModel("algo/dp/lis", null, repo)
        val collectJob = backgroundScope.launch { vm.uiState.collect {} }
        runCurrent()

        vm.updateNoteDraft("O(n^2)")
        advanceTimeBy(200)
        vm.updateNoteDraft("O(n log n)")
        runCurrent()

        assertEquals("O(n log n)", vm.noteDraft.value)
        assertEquals(NoteSaveState.Saving, vm.noteSavingState.value)
        assertTrue(repo.savedNotes.isEmpty())

        advanceTimeBy(400)
        runCurrent()

        assertEquals(listOf("algo/dp/lis" to "O(n log n)"), repo.savedNotes)
        assertEquals(NoteSaveState.Saved, vm.noteSavingState.value)
        assertTrue(vm.uiState.value.hasNote)

        vm.clearNote()
        runCurrent()
        assertEquals("", vm.noteDraft.value)
        assertEquals(listOf("algo/dp/lis"), repo.deletedNotes)
        assertEquals(NoteSaveState.Idle, vm.noteSavingState.value)
        assertFalse(vm.uiState.value.hasNote)

        collectJob.cancel()
    }

    @Test
    fun onScrollReported_debouncesPersistence_andTogglesChrome() = runTest {
        val repo = FakeWikiRepository(initialArticle = sampleArticle("algo/string/kmp"))
        val vm = ArticleReaderViewModel("algo/string/kmp", null, repo)
        val collectJob = backgroundScope.launch { vm.uiState.collect {} }
        runCurrent()

        vm.onActiveHeadingChanged("thuat-toan")
        vm.onScrollReported(ratio = 0.25f, scrollingDown = true)
        assertFalse(vm.chromeVisible.value)
        assertEquals(0.25f, vm.scrollProgress.value, 0.0001f)

        advanceTimeBy(300)
        vm.onScrollReported(ratio = 0.60f, scrollingDown = false)
        assertTrue(vm.chromeVisible.value)
        assertTrue(repo.scrollUpdates.isEmpty())

        advanceTimeBy(600)
        runCurrent()
        assertEquals(1, repo.scrollUpdates.size)
        assertEquals(0.60f, repo.scrollUpdates.first().second, 0.0001f)
        assertEquals("thuat-toan", repo.scrollUpdates.first().third)

        collectJob.cancel()
    }

    @Test
    fun preferenceUpdates_persistThroughRepository() = runTest {
        val repo = FakeWikiRepository(initialArticle = sampleArticle("algo/math/sieve"))
        val vm = ArticleReaderViewModel("algo/math/sieve", null, repo)
        val collectJob = backgroundScope.launch { vm.uiState.collect {} }
        runCurrent()

        vm.updateTheme(ReaderTheme.AMOLED)
        vm.updateFontSize(20)
        vm.updateFontFamily(ReaderFontFamily.SERIF)
        vm.updateLineHeight(1.8f)
        runCurrent()

        val settings = vm.uiState.value.readerSettings
        assertEquals(ReaderTheme.AMOLED, settings.theme)
        assertEquals(20, settings.fontSizeSp)
        assertEquals(ReaderFontFamily.SERIF, settings.fontFamily)
        assertEquals(1.8f, settings.lineHeightScale, 0.001f)

        collectJob.cancel()
    }

    @Test
    fun flushPendingChanges_persistsDebouncedScrollAndNoteImmediately() = runTest {
        val repo = FakeWikiRepository(initialArticle = sampleArticle("algo/graph/dijkstra"))
        val vm = ArticleReaderViewModel("algo/graph/dijkstra", null, repo)
        val collectJob = backgroundScope.launch { vm.uiState.collect {} }
        runCurrent()

        vm.onActiveHeadingChanged("cai-dat")
        vm.onScrollReported(ratio = 0.72f, scrollingDown = true)
        vm.updateNoteDraft("Priority queue O(E log V)")
        runCurrent()

        // Debounce has not elapsed yet
        assertTrue(repo.scrollUpdates.isEmpty())
        assertTrue(repo.savedNotes.isEmpty())

        // Simulate ON_STOP flush
        vm.flushPendingChanges()
        runCurrent()

        assertEquals(1, repo.scrollUpdates.size)
        assertEquals(0.72f, repo.scrollUpdates.first().second, 0.0001f)
        assertEquals("cai-dat", repo.scrollUpdates.first().third)
        assertEquals(listOf("algo/graph/dijkstra" to "Priority queue O(E log V)"), repo.savedNotes)
        assertEquals(NoteSaveState.Saved, vm.noteSavingState.value)

        // Advancing past debounce timers must not double-write
        advanceTimeBy(1_000)
        runCurrent()
        assertEquals(1, repo.scrollUpdates.size)
        assertEquals(1, repo.savedNotes.size)

        collectJob.cancel()
    }

    private fun sampleArticle(
        slug: String,
        tocJson: String = "[]",
    ) = ArticleEntity(
        rowId = 1,
        slug = slug,
        title = "Sample Article",
        titleNormalized = "sample article",
        summary = "Summary",
        categoryId = "algo",
        difficulty = 2,
        readingMinutes = 8,
        tags = "dp, algo",
        tocJson = tocJson,
        plainTextNormalized = "sample article",
        htmlAssetPath = "wiki/articles/$slug.html",
        sortOrder = 1,
    )

    private class FakeWikiRepository(
        initialArticle: ArticleEntity?,
        initialProgress: UserProgressEntity? = null,
        initialNote: StudyNoteEntity? = null,
    ) : WikiRepository {
        private val articleFlow = MutableStateFlow(initialArticle)
        private val progressFlow = MutableStateFlow(initialProgress)
        private val noteFlow = MutableStateFlow(initialNote)
        private val settingsFlow = MutableStateFlow(ReaderSettings())

        val markOpenedCalls = mutableListOf<String>()
        val scrollUpdates = mutableListOf<Triple<String, Float, String?>>()
        val savedNotes = mutableListOf<Pair<String, String>>()
        val deletedNotes = mutableListOf<String>()

        override val seedState: StateFlow<SeedState> = MutableStateFlow(SeedState.Ready)
        override val readerSettings: Flow<ReaderSettings> = settingsFlow
        override val recentSearches: Flow<List<String>> = flowOf(emptyList())
        override val selectedSubjectId: Flow<String> = flowOf("math")
        override val dismissedLatestReadAt: Flow<Long> = flowOf(0L)

        override suspend fun ensureSeeded() = Unit
        override suspend fun selectSubject(subjectId: String) = Unit
        override fun observeSubjectsWithStats(): Flow<List<SubjectWithStats>> = emptyFlow()
        override fun observeCategoriesWithStats(): Flow<List<CategoryWithStats>> = emptyFlow()
        override fun observeCategoriesBySubject(subjectId: String): Flow<List<CategoryWithStats>> = emptyFlow()
        override fun observeArticlesByCategory(categoryId: String): Flow<List<ArticleSummaryWithProgress>> = emptyFlow()
        override fun observeArticleBySlug(slug: String): Flow<ArticleEntity?> =
            articleFlow.map { if (it?.slug == slug) it else null }

        override fun observeContinueReading(limit: Int): Flow<List<ArticleSummaryWithProgress>> = emptyFlow()
        override fun observeContinueReadingBySubject(subjectId: String, limit: Int): Flow<List<ArticleSummaryWithProgress>> = emptyFlow()
        override fun observeLatestReadArticle(): Flow<LatestReadArticle?> = emptyFlow()
        override suspend fun dismissLatestRead(lastOpenedAt: Long) = Unit
        override fun observeRoadmapSections(): Flow<List<RoadmapSectionEntity>> = emptyFlow()
        override fun observeRoadmapSectionsBySubject(subjectId: String): Flow<List<RoadmapSectionEntity>> = emptyFlow()
        override fun observeRoadmapItems(): Flow<List<RoadmapItemWithProgress>> = emptyFlow()
        override fun observeRoadmapItemsBySubject(subjectId: String): Flow<List<RoadmapItemWithProgress>> = emptyFlow()
        override fun search(rawQuery: String): Flow<List<ArticleSummaryWithProgress>> = emptyFlow()
        override fun observeProgress(slug: String): Flow<UserProgressEntity?> = progressFlow
        override fun observeBookmarkedArticles(): Flow<List<ArticleSummaryWithProgress>> = emptyFlow()
        override fun observeArticlesByStatus(status: ReadingStatus): Flow<List<ArticleSummaryWithProgress>> = emptyFlow()
        override fun observeOverallStats(): Flow<OverallStudyStats> = emptyFlow()
        override fun observeOverallStatsBySubject(subjectId: String): Flow<OverallStudyStats> = emptyFlow()
        override fun observeNote(slug: String): Flow<StudyNoteEntity?> = noteFlow
        override fun observeAllNotesWithArticles(): Flow<List<StudyNoteWithArticle>> = emptyFlow()

        override suspend fun markOpened(slug: String) {
            markOpenedCalls += slug
            val current = progressFlow.value
            progressFlow.value = current?.copy(
                status = if (current.status == ReadingStatus.UNREAD) ReadingStatus.READING else current.status,
                lastOpenedAt = 1_000L,
            ) ?: UserProgressEntity(
                articleSlug = slug,
                status = ReadingStatus.READING,
                lastOpenedAt = 1_000L,
            )
        }

        override suspend fun updateScrollProgress(
            slug: String,
            scrollProgress: Float,
            lastHeadingId: String?,
        ) {
            scrollUpdates += Triple(slug, scrollProgress, lastHeadingId)
            val current = progressFlow.value ?: UserProgressEntity(articleSlug = slug)
            progressFlow.value = current.copy(
                scrollProgress = scrollProgress.coerceIn(0f, 1f),
                lastHeadingId = lastHeadingId ?: current.lastHeadingId,
            )
        }

        override suspend fun toggleMastered(slug: String) {
            val current = progressFlow.value ?: UserProgressEntity(articleSlug = slug)
            val nextStatus = if (current.status == ReadingStatus.MASTERED) {
                ReadingStatus.READING
            } else {
                ReadingStatus.MASTERED
            }
            progressFlow.value = current.copy(status = nextStatus)
        }

        override suspend fun setStatus(slug: String, status: ReadingStatus) {
            val current = progressFlow.value ?: UserProgressEntity(articleSlug = slug)
            progressFlow.value = current.copy(status = status)
        }

        override suspend fun toggleBookmark(slug: String) {
            val current = progressFlow.value ?: UserProgressEntity(articleSlug = slug)
            progressFlow.value = current.copy(isBookmarked = !current.isBookmarked)
        }

        override suspend fun saveNote(slug: String, content: String) {
            savedNotes += slug to content
            noteFlow.value = if (content.isBlank()) {
                null
            } else {
                StudyNoteEntity(articleSlug = slug, content = content, updatedAt = 2_000L)
            }
        }

        override suspend fun deleteNote(slug: String) {
            deletedNotes += slug
            noteFlow.value = null
        }

        override suspend fun addRecentSearch(query: String) = Unit
        override suspend fun removeRecentSearch(query: String) = Unit
        override suspend fun clearRecentSearches() = Unit

        override suspend fun updateReaderTheme(theme: ReaderTheme) {
            settingsFlow.value = settingsFlow.value.copy(theme = theme)
        }

        override suspend fun updateFontSizeSp(fontSizeSp: Int) {
            settingsFlow.value = settingsFlow.value.copy(fontSizeSp = fontSizeSp)
        }

        override suspend fun updateFontFamily(fontFamily: ReaderFontFamily) {
            settingsFlow.value = settingsFlow.value.copy(fontFamily = fontFamily)
        }

        override suspend fun updateLineHeightScale(scale: Float) {
            settingsFlow.value = settingsFlow.value.copy(lineHeightScale = scale)
        }

        override suspend fun updateUseDynamicColor(enabled: Boolean) {
            settingsFlow.value = settingsFlow.value.copy(useDynamicColor = enabled)
        }

        override suspend fun updateReaderSettings(transform: (ReaderSettings) -> ReaderSettings) {
            settingsFlow.value = transform(settingsFlow.value)
        }
    }
}
