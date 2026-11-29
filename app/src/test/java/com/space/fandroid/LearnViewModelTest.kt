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
import com.space.fandroid.ui.screens.learn.LearnViewModel
import com.space.fandroid.ui.screens.learn.formatRelativeLastRead
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LearnViewModelTest {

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
    fun defaultSubjectIsMath_andFiltersByEducationLevel() = runTest(testDispatcher) {
        val repo = FakeMultiSubjectRepository()
        val viewModel = LearnViewModel(repo)
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        assertEquals("math", viewModel.uiState.value.selectedSubjectId)
        assertEquals(2, viewModel.uiState.value.roadmapSections.size)
        assertEquals(15, viewModel.uiState.value.stats.totalArticles)

        viewModel.selectMathLevel("thcs")
        advanceUntilIdle()
        assertEquals("thcs", viewModel.uiState.value.selectedMathLevel)
        assertEquals(1, viewModel.uiState.value.roadmapSections.size)
        assertEquals("math-stage-thcs", viewModel.uiState.value.roadmapSections.first().section.id)

        viewModel.selectMathLevel("university")
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.roadmapSections.size)
        assertEquals("math-stage-university", viewModel.uiState.value.roadmapSections.first().section.id)

        collector.cancel()
    }

    @Test
    fun selectSubject_switchesToDsaAndResetsMathFilter() = runTest(testDispatcher) {
        val repo = FakeMultiSubjectRepository()
        val viewModel = LearnViewModel(repo)
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        viewModel.selectSubject("dsa")
        advanceUntilIdle()

        assertEquals("dsa", viewModel.uiState.value.selectedSubjectId)
        assertEquals("", viewModel.uiState.value.selectedMathLevel)
        assertEquals(1, viewModel.uiState.value.roadmapSections.size)
        assertEquals("dsa-stage-1", viewModel.uiState.value.roadmapSections.first().section.id)
        assertEquals(200, viewModel.uiState.value.stats.totalArticles)

        collector.cancel()
    }

    @Test
    fun selectHistorySubject_filtersByDynastyLevel() = runTest(testDispatcher) {
        val repo = FakeMultiSubjectRepository()
        val viewModel = LearnViewModel(repo)
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        viewModel.selectSubject("history")
        advanceUntilIdle()

        assertEquals("history", viewModel.uiState.value.selectedSubjectId)
        assertEquals("", viewModel.uiState.value.selectedMathLevel)
        assertEquals("", viewModel.uiState.value.selectedHistoryRegion)
        assertEquals("", viewModel.uiState.value.selectedHistoryLevel)
        assertEquals(5, viewModel.uiState.value.roadmapSections.size)
        assertEquals(8, viewModel.uiState.value.stats.totalArticles)

        viewModel.selectHistoryLevel("dinh")
        advanceUntilIdle()
        assertEquals("dinh", viewModel.uiState.value.selectedHistoryLevel)
        assertEquals(1, viewModel.uiState.value.roadmapSections.size)
        assertEquals("history-stage-dinh", viewModel.uiState.value.roadmapSections.first().section.id)

        viewModel.selectHistoryLevel("ly")
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.roadmapSections.size)
        assertEquals("history-stage-ly", viewModel.uiState.value.roadmapSections.first().section.id)

        viewModel.selectHistoryLevel("tran")
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.roadmapSections.size)
        assertEquals("history-stage-tran", viewModel.uiState.value.roadmapSections.first().section.id)

        collector.cancel()
    }

    @Test
    fun selectHistoryRegion_filtersVietnamAndQingAndResetsEraFilter() = runTest(testDispatcher) {
        val repo = FakeMultiSubjectRepository()
        val viewModel = LearnViewModel(repo)
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        viewModel.selectSubject("history")
        advanceUntilIdle()

        viewModel.selectHistoryRegion("china")
        advanceUntilIdle()
        assertEquals("china", viewModel.uiState.value.selectedHistoryRegion)
        assertEquals("", viewModel.uiState.value.selectedHistoryLevel)
        assertEquals(
            listOf("history-stage-qing-rise", "history-stage-qing-high"),
            viewModel.uiState.value.roadmapSections.map { it.section.id },
        )

        viewModel.selectHistoryLevel("qing-thinh-the")
        advanceUntilIdle()
        assertEquals(
            listOf("history-stage-qing-high"),
            viewModel.uiState.value.roadmapSections.map { it.section.id },
        )

        viewModel.selectHistoryRegion("vietnam")
        advanceUntilIdle()
        assertEquals("vietnam", viewModel.uiState.value.selectedHistoryRegion)
        assertEquals("", viewModel.uiState.value.selectedHistoryLevel)
        assertEquals(
            listOf("history-stage-dinh", "history-stage-ly", "history-stage-tran"),
            viewModel.uiState.value.roadmapSections.map { it.section.id },
        )

        collector.cancel()
    }

    @Test
    fun latestReadArticle_showsCrossSubjectRegardlessOfSelectedSubject() = runTest(testDispatcher) {
        val repo = FakeMultiSubjectRepository()
        val dsaLatest = sampleLatestRead(
            slug = "algo/basic/binary-search",
            subjectId = "dsa",
            subjectName = "Thuật toán (DSA)",
            lastOpenedAt = 1_000L,
        )
        repo.setLatestRead(dsaLatest)

        val viewModel = LearnViewModel(repo)
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        assertEquals("math", viewModel.uiState.value.selectedSubjectId)
        assertEquals(dsaLatest, viewModel.uiState.value.latestReadArticle)

        collector.cancel()
    }

    @Test
    fun latestReadArticle_showsEvenWhenMastered() = runTest(testDispatcher) {
        val repo = FakeMultiSubjectRepository()
        val masteredLatest = sampleLatestRead(
            slug = "math/thcs/pythagorean-theorem",
            subjectId = "math",
            subjectName = "Toán học",
            status = ReadingStatus.MASTERED,
            scrollProgress = 1f,
            lastOpenedAt = 2_000L,
        )
        repo.setLatestRead(masteredLatest)

        val viewModel = LearnViewModel(repo)
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        assertEquals(masteredLatest, viewModel.uiState.value.latestReadArticle)

        collector.cancel()
    }

    @Test
    fun dismissLatestRead_hidesCardUntilNewArticleOpened() = runTest(testDispatcher) {
        val repo = FakeMultiSubjectRepository()
        val firstLatest = sampleLatestRead(
            slug = "math/thcs/pythagorean-theorem",
            subjectId = "math",
            subjectName = "Toán học",
            lastOpenedAt = 2_000L,
        )
        repo.setLatestRead(firstLatest)

        val viewModel = LearnViewModel(repo)
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()
        assertEquals(firstLatest, viewModel.uiState.value.latestReadArticle)

        viewModel.dismissLatestRead()
        advanceUntilIdle()
        assertNull(viewModel.uiState.value.latestReadArticle)

        val reopened = firstLatest.copy(lastOpenedAt = 3_000L)
        repo.setLatestRead(reopened)
        repo.markOpened(reopened.slug)
        advanceUntilIdle()
        assertEquals(reopened, viewModel.uiState.value.latestReadArticle)

        collector.cancel()
    }

    @Test
    fun latestReadArticle_deduplicatedFromSubjectContinueReading() = runTest(testDispatcher) {
        val repo = FakeMultiSubjectRepository()
        val firstSummary = sampleSummary(slug = "math/thcs/pythagorean-theorem", lastOpenedAt = 5_000L)
        val secondSummary = sampleSummary(slug = "math/university/fourier-analysis", lastOpenedAt = 4_000L)
        repo.setContinueReading("math", listOf(firstSummary, secondSummary))
        repo.setLatestRead(
            sampleLatestRead(
                slug = firstSummary.slug,
                subjectId = "math",
                subjectName = "Toán học",
                lastOpenedAt = 5_000L,
            ),
        )

        val viewModel = LearnViewModel(repo)
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        assertEquals(listOf(secondSummary), viewModel.uiState.value.continueReading)

        viewModel.dismissLatestRead()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.latestReadArticle)
        assertEquals(listOf(firstSummary, secondSummary), viewModel.uiState.value.continueReading)

        collector.cancel()
    }

    @Test
    fun formatRelativeLastRead_formatsThresholdsCorrectly() {
        val now = 1_700_000_000_000L
        assertEquals("Vừa xong", formatRelativeLastRead(now - 30_000L, now))
        assertEquals("Vừa xong", formatRelativeLastRead(now + 5_000L, now))
        assertEquals("15 phút trước", formatRelativeLastRead(now - 15 * 60_000L, now))
        assertEquals("3 giờ trước", formatRelativeLastRead(now - 3 * 3_600_000L, now))
        assertEquals("Hôm qua", formatRelativeLastRead(now - 30 * 3_600_000L, now))
        assertEquals("4 ngày trước", formatRelativeLastRead(now - 4 * 86_400_000L, now))
        val eightDaysAgo = now - 8 * 86_400_000L
        val expectedDate = java.text.SimpleDateFormat(
            "dd/MM/yyyy",
            java.util.Locale.forLanguageTag("vi-VN"),
        ).format(java.util.Date(eightDaysAgo))
        assertEquals(expectedDate, formatRelativeLastRead(eightDaysAgo, now))
    }

    private fun sampleLatestRead(
        slug: String,
        subjectId: String,
        subjectName: String,
        status: ReadingStatus = ReadingStatus.READING,
        scrollProgress: Float = 0.45f,
        lastOpenedAt: Long,
    ) = LatestReadArticle(
        slug = slug,
        subjectId = subjectId,
        subjectName = subjectName,
        subjectAccentColorHex = "#2B59C3",
        subjectIconKey = "functions",
        title = "Sample Title $slug",
        categoryName = "Sample Category",
        readingMinutes = 10,
        status = status,
        scrollProgress = scrollProgress,
        lastHeadingId = null,
        lastOpenedAt = lastOpenedAt,
    )

    private fun sampleSummary(
        slug: String,
        lastOpenedAt: Long,
    ) = ArticleSummaryWithProgress(
        slug = slug,
        subjectId = "math",
        title = "Title $slug",
        summary = "",
        categoryId = "math-cat",
        categoryName = "Toán học",
        difficulty = 1,
        readingMinutes = 8,
        tags = "",
        sortOrder = 1,
        status = ReadingStatus.READING,
        isBookmarked = false,
        scrollProgress = 0.5f,
        lastOpenedAt = lastOpenedAt,
    )

    private class FakeMultiSubjectRepository : WikiRepository {
        private val _selectedSubjectId = MutableStateFlow("math")
        private val _dismissedLatestReadAt = MutableStateFlow(0L)
        private val _latestReadArticle = MutableStateFlow<LatestReadArticle?>(null)
        private val _continueReadingBySubject = MutableStateFlow<Map<String, List<ArticleSummaryWithProgress>>>(emptyMap())

        override val selectedSubjectId: Flow<String> = _selectedSubjectId.asStateFlow()
        override val dismissedLatestReadAt: Flow<Long> = _dismissedLatestReadAt.asStateFlow()
        override val seedState: StateFlow<SeedState> = MutableStateFlow(SeedState.Ready)
        override val readerSettings: Flow<ReaderSettings> = MutableStateFlow(ReaderSettings())
        override val recentSearches: Flow<List<String>> = flowOf(emptyList())

        fun setLatestRead(article: LatestReadArticle?) {
            _latestReadArticle.value = article
        }

        fun setContinueReading(subjectId: String, articles: List<ArticleSummaryWithProgress>) {
            _continueReadingBySubject.value = _continueReadingBySubject.value + (subjectId to articles)
        }

        private val subjects = listOf(
            SubjectWithStats("math", "Toán học", "THCS đến Đại học", "functions", "#2B59C3", 1, true, 15, 1, 2),
            SubjectWithStats("dsa", "Thuật toán (DSA)", "VNOI Wiki", "code", "#0F766E", 2, true, 200, 10, 5),
            SubjectWithStats("history", "Lịch sử", "Nhà Đinh đến Nhà Trần", "history_edu", "#B45309", 3, true, 8, 0, 0),
        )

        private val sections = listOf(
            RoadmapSectionEntity("math-stage-thcs", "math", "Chặng 1: THCS", "", 1),
            RoadmapSectionEntity("math-stage-university", "math", "Chặng 3: Đại học", "", 3),
            RoadmapSectionEntity("dsa-stage-1", "dsa", "Thuật toán cơ bản", "", 1),
            RoadmapSectionEntity("history-stage-dinh", "history", "Chặng 1: Nhà Đinh", "", 1),
            RoadmapSectionEntity("history-stage-ly", "history", "Chặng 3: Nhà Lý", "", 3),
            RoadmapSectionEntity("history-stage-tran", "history", "Chặng 4: Nhà Trần", "", 4),
            RoadmapSectionEntity("history-stage-qing-rise", "history", "Chặng 12: Trỗi dậy & Thành lập Nhà Thanh", "", 12),
            RoadmapSectionEntity("history-stage-qing-high", "history", "Chặng 13: Khang – Ung – Càn Thịnh thế", "", 13),
        )

        private val items = listOf(
            RoadmapItemWithProgress(
                sectionId = "math-stage-thcs",
                articleSlug = "math/thcs/pythagorean-theorem",
                subjectId = "math",
                sortOrder = 1,
                title = "Định lý Pythagoras",
                summary = "",
                categoryId = "math-thcs-geometry",
                level = "thcs",
                era = "~500 TCN",
                mathematician = "Pythagoras",
                difficulty = 1,
                readingMinutes = 7,
                status = ReadingStatus.UNREAD,
                isBookmarked = false,
                scrollProgress = 0f,
            ),
            RoadmapItemWithProgress(
                sectionId = "math-stage-university",
                articleSlug = "math/university/fourier-analysis",
                subjectId = "math",
                sortOrder = 1,
                title = "Chuỗi & Biến đổi Fourier",
                summary = "",
                categoryId = "math-uni-analysis-discrete",
                level = "university",
                era = "1807",
                mathematician = "Joseph Fourier",
                difficulty = 3,
                readingMinutes = 10,
                status = ReadingStatus.READING,
                isBookmarked = false,
                scrollProgress = 0.3f,
            ),
            RoadmapItemWithProgress(
                sectionId = "dsa-stage-1",
                articleSlug = "algo/basic/binary-search",
                subjectId = "dsa",
                sortOrder = 1,
                title = "Tìm kiếm nhị phân",
                summary = "",
                categoryId = "dsa-basic",
                difficulty = 1,
                readingMinutes = 8,
                status = ReadingStatus.MASTERED,
                isBookmarked = false,
                scrollProgress = 1f,
            ),
            RoadmapItemWithProgress(
                sectionId = "history-stage-dinh",
                articleSlug = "history/vietnam/nha-dinh-dai-co-viet",
                subjectId = "history",
                sortOrder = 1,
                title = "Nhà Đinh & Đại Cồ Việt",
                summary = "",
                categoryId = "history-vn-dinh",
                level = "dinh",
                era = "968 – 980",
                mathematician = "Đinh Tiên Hoàng",
                difficulty = 1,
                readingMinutes = 8,
                status = ReadingStatus.UNREAD,
                isBookmarked = false,
                scrollProgress = 0f,
            ),
            RoadmapItemWithProgress(
                sectionId = "history-stage-ly",
                articleSlug = "history/vietnam/nha-ly-doi-do-thang-long",
                subjectId = "history",
                sortOrder = 1,
                title = "Nhà Lý & Chiếu dời đô Thăng Long",
                summary = "",
                categoryId = "history-vn-ly",
                level = "ly",
                era = "1009 – 1054",
                mathematician = "Lý Thái Tổ",
                difficulty = 1,
                readingMinutes = 9,
                status = ReadingStatus.UNREAD,
                isBookmarked = false,
                scrollProgress = 0f,
            ),
            RoadmapItemWithProgress(
                sectionId = "history-stage-tran",
                articleSlug = "history/vietnam/ba-lan-khang-chien-chong-mong-nguyen",
                subjectId = "history",
                sortOrder = 2,
                title = "Ba lần kháng chiến chống Mông – Nguyên",
                summary = "",
                categoryId = "history-vn-tran",
                level = "tran",
                era = "1258 – 1288",
                mathematician = "Trần Hưng Đạo",
                difficulty = 2,
                readingMinutes = 12,
                status = ReadingStatus.UNREAD,
                isBookmarked = false,
                scrollProgress = 0f,
            ),
            RoadmapItemWithProgress(
                sectionId = "history-stage-qing-rise",
                articleSlug = "history/china/no-nhi-cap-xich-va-hau-kim",
                subjectId = "history",
                sortOrder = 1,
                title = "Nỗ Nhĩ Cáp Xích và sự trỗi dậy của Hậu Kim",
                summary = "",
                categoryId = "history-cn-qing-rise",
                level = "qing-khai-quoc",
                era = "1616 – 1626",
                mathematician = "Nỗ Nhĩ Cáp Xích",
                difficulty = 1,
                readingMinutes = 6,
                status = ReadingStatus.UNREAD,
                isBookmarked = false,
                scrollProgress = 0f,
            ),
            RoadmapItemWithProgress(
                sectionId = "history-stage-qing-high",
                articleSlug = "history/china/khang-hy-tru-ngao-bai-va-cam-quyen",
                subjectId = "history",
                sortOrder = 1,
                title = "Hoàng đế Khang Hy: Từ cậu bé 8 tuổi đến cuộc trừ Ngao Bái",
                summary = "",
                categoryId = "history-cn-qing-high",
                level = "qing-thinh-the",
                era = "1661 – 1669",
                mathematician = "Khang Hy",
                difficulty = 1,
                readingMinutes = 6,
                status = ReadingStatus.UNREAD,
                isBookmarked = false,
                scrollProgress = 0f,
            ),
        )

        override suspend fun ensureSeeded() = Unit
        override suspend fun selectSubject(subjectId: String) {
            _selectedSubjectId.value = subjectId
        }

        override fun observeSubjectsWithStats(): Flow<List<SubjectWithStats>> = flowOf(subjects)
        override fun observeCategoriesWithStats(): Flow<List<CategoryWithStats>> = flowOf(emptyList())
        override fun observeCategoriesBySubject(subjectId: String): Flow<List<CategoryWithStats>> = flowOf(emptyList())
        override fun observeArticlesByCategory(categoryId: String): Flow<List<ArticleSummaryWithProgress>> = flowOf(emptyList())
        override fun observeArticleBySlug(slug: String): Flow<ArticleEntity?> = flowOf(null)
        override fun observeContinueReading(limit: Int): Flow<List<ArticleSummaryWithProgress>> = flowOf(emptyList())
        override fun observeContinueReadingBySubject(subjectId: String, limit: Int): Flow<List<ArticleSummaryWithProgress>> =
            _continueReadingBySubject.map { it[subjectId].orEmpty().take(limit) }

        override fun observeLatestReadArticle(): Flow<LatestReadArticle?> = _latestReadArticle.asStateFlow()
        override suspend fun dismissLatestRead(lastOpenedAt: Long) {
            _dismissedLatestReadAt.value = lastOpenedAt
        }
        override fun observeRoadmapSections(): Flow<List<RoadmapSectionEntity>> = flowOf(sections)
        override fun observeRoadmapSectionsBySubject(subjectId: String): Flow<List<RoadmapSectionEntity>> =
            flowOf(sections.filter { it.subjectId == subjectId })

        override fun observeRoadmapItems(): Flow<List<RoadmapItemWithProgress>> = flowOf(items)
        override fun observeRoadmapItemsBySubject(subjectId: String): Flow<List<RoadmapItemWithProgress>> =
            flowOf(items.filter { it.subjectId == subjectId })

        override fun search(rawQuery: String): Flow<List<ArticleSummaryWithProgress>> = flowOf(emptyList())
        override fun observeProgress(slug: String): Flow<UserProgressEntity?> = flowOf(null)
        override fun observeBookmarkedArticles(): Flow<List<ArticleSummaryWithProgress>> = flowOf(emptyList())
        override fun observeArticlesByStatus(status: ReadingStatus): Flow<List<ArticleSummaryWithProgress>> = flowOf(emptyList())
        override fun observeOverallStats(): Flow<OverallStudyStats> = flowOf(OverallStudyStats(215, 11, 7, 0, 0))
        override fun observeOverallStatsBySubject(subjectId: String): Flow<OverallStudyStats> =
            _selectedSubjectId.map {
                when (subjectId) {
                    "math" -> OverallStudyStats(15, 1, 2, 0, 0)
                    "history" -> OverallStudyStats(8, 0, 0, 0, 0)
                    else -> OverallStudyStats(200, 10, 5, 0, 0)
                }
            }

        override fun observeNote(slug: String): Flow<StudyNoteEntity?> = flowOf(null)
        override fun observeAllNotesWithArticles(): Flow<List<StudyNoteWithArticle>> = flowOf(emptyList())
        override suspend fun markOpened(slug: String) {
            _dismissedLatestReadAt.value = 0L
        }
        override suspend fun updateScrollProgress(slug: String, scrollProgress: Float, lastHeadingId: String?) = Unit
        override suspend fun toggleMastered(slug: String) = Unit
        override suspend fun setStatus(slug: String, status: ReadingStatus) = Unit
        override suspend fun toggleBookmark(slug: String) = Unit
        override suspend fun saveNote(slug: String, content: String) = Unit
        override suspend fun deleteNote(slug: String) = Unit
        override suspend fun addRecentSearch(query: String) = Unit
        override suspend fun removeRecentSearch(query: String) = Unit
        override suspend fun clearRecentSearches() = Unit
        override suspend fun updateReaderTheme(theme: ReaderTheme) = Unit
        override suspend fun updateFontSizeSp(fontSizeSp: Int) = Unit
        override suspend fun updateFontFamily(fontFamily: ReaderFontFamily) = Unit
        override suspend fun updateLineHeightScale(scale: Float) = Unit
        override suspend fun updateUseDynamicColor(enabled: Boolean) = Unit
        override suspend fun updateReaderSettings(transform: (ReaderSettings) -> ReaderSettings) = Unit
    }
}
