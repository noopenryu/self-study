package com.space.fandroid.data.repository

import com.space.fandroid.data.db.ArticleDao
import com.space.fandroid.data.db.ArticleEntity
import com.space.fandroid.data.db.ArticleSummaryWithProgress
import com.space.fandroid.data.db.CategoryWithStats
import com.space.fandroid.data.db.LatestReadArticle
import com.space.fandroid.data.db.OverallStudyStats
import com.space.fandroid.data.db.ReadingStatus
import com.space.fandroid.data.db.RoadmapItemWithProgress
import com.space.fandroid.data.db.RoadmapSectionEntity
import com.space.fandroid.data.db.StudyDao
import com.space.fandroid.data.db.StudyNoteEntity
import com.space.fandroid.data.db.StudyNoteWithArticle
import com.space.fandroid.data.db.SubjectWithStats
import com.space.fandroid.data.db.UserProgressEntity
import com.space.fandroid.data.preferences.ReaderFontFamily
import com.space.fandroid.data.preferences.ReaderPreferencesRepository
import com.space.fandroid.data.preferences.ReaderSettings
import com.space.fandroid.data.preferences.ReaderTheme
import com.space.fandroid.data.seed.SeedState
import com.space.fandroid.data.seed.WikiSeedImporter
import com.space.fandroid.data.text.VietnameseNormalizer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf

interface WikiRepository {
    val seedState: StateFlow<SeedState>
    val readerSettings: Flow<ReaderSettings>
    val recentSearches: Flow<List<String>>
    val selectedSubjectId: Flow<String>
    val dismissedLatestReadAt: Flow<Long>

    suspend fun ensureSeeded()
    suspend fun selectSubject(subjectId: String)

    fun observeSubjectsWithStats(): Flow<List<SubjectWithStats>>
    fun observeCategoriesWithStats(): Flow<List<CategoryWithStats>>
    fun observeCategoriesBySubject(subjectId: String): Flow<List<CategoryWithStats>>
    fun observeArticlesByCategory(categoryId: String): Flow<List<ArticleSummaryWithProgress>>
    fun observeArticleBySlug(slug: String): Flow<ArticleEntity?>
    fun observeContinueReading(limit: Int = 6): Flow<List<ArticleSummaryWithProgress>>
    fun observeContinueReadingBySubject(subjectId: String, limit: Int = 6): Flow<List<ArticleSummaryWithProgress>>
    fun observeLatestReadArticle(): Flow<LatestReadArticle?>
    suspend fun dismissLatestRead(lastOpenedAt: Long)
    fun observeRoadmapSections(): Flow<List<RoadmapSectionEntity>>
    fun observeRoadmapSectionsBySubject(subjectId: String): Flow<List<RoadmapSectionEntity>>
    fun observeRoadmapItems(): Flow<List<RoadmapItemWithProgress>>
    fun observeRoadmapItemsBySubject(subjectId: String): Flow<List<RoadmapItemWithProgress>>
    fun search(rawQuery: String): Flow<List<ArticleSummaryWithProgress>>

    fun observeProgress(slug: String): Flow<UserProgressEntity?>
    fun observeBookmarkedArticles(): Flow<List<ArticleSummaryWithProgress>>
    fun observeArticlesByStatus(status: ReadingStatus): Flow<List<ArticleSummaryWithProgress>>
    fun observeOverallStats(): Flow<OverallStudyStats>
    fun observeOverallStatsBySubject(subjectId: String): Flow<OverallStudyStats>

    fun observeNote(slug: String): Flow<StudyNoteEntity?>
    fun observeAllNotesWithArticles(): Flow<List<StudyNoteWithArticle>>

    suspend fun markOpened(slug: String)
    suspend fun updateScrollProgress(
        slug: String,
        scrollProgress: Float,
        lastHeadingId: String? = null,
    )
    suspend fun toggleMastered(slug: String)
    suspend fun setStatus(slug: String, status: ReadingStatus)
    suspend fun toggleBookmark(slug: String)
    suspend fun saveNote(slug: String, content: String)
    suspend fun deleteNote(slug: String)

    suspend fun addRecentSearch(query: String)
    suspend fun removeRecentSearch(query: String)
    suspend fun clearRecentSearches()

    suspend fun updateReaderTheme(theme: ReaderTheme)
    suspend fun updateFontSizeSp(fontSizeSp: Int)
    suspend fun updateFontFamily(fontFamily: ReaderFontFamily)
    suspend fun updateLineHeightScale(scale: Float)
    suspend fun updateUseDynamicColor(enabled: Boolean)
    suspend fun updateReaderSettings(transform: (ReaderSettings) -> ReaderSettings)
}

class OfflineWikiRepository(
    private val articleDao: ArticleDao,
    private val studyDao: StudyDao,
    private val preferences: ReaderPreferencesRepository,
    private val seedImporter: WikiSeedImporter,
) : WikiRepository {

    override val seedState: StateFlow<SeedState> = seedImporter.seedState
    override val readerSettings: Flow<ReaderSettings> = preferences.settingsFlow
    override val recentSearches: Flow<List<String>> = preferences.recentSearchesFlow
    override val selectedSubjectId: Flow<String> = preferences.selectedSubjectIdFlow
    override val dismissedLatestReadAt: Flow<Long> = preferences.dismissedLatestReadAtFlow

    override suspend fun ensureSeeded() {
        seedImporter.ensureSeeded()
    }

    override suspend fun selectSubject(subjectId: String) {
        preferences.updateSelectedSubjectId(subjectId)
    }

    override fun observeSubjectsWithStats(): Flow<List<SubjectWithStats>> =
        articleDao.observeSubjectsWithStats()

    override fun observeCategoriesWithStats(): Flow<List<CategoryWithStats>> =
        articleDao.observeCategoriesWithStats()

    override fun observeCategoriesBySubject(subjectId: String): Flow<List<CategoryWithStats>> =
        articleDao.observeCategoriesBySubject(subjectId)

    override fun observeArticlesByCategory(categoryId: String): Flow<List<ArticleSummaryWithProgress>> =
        articleDao.observeArticlesByCategory(categoryId)

    override fun observeArticleBySlug(slug: String): Flow<ArticleEntity?> =
        articleDao.observeArticleBySlug(slug)

    override fun observeContinueReading(limit: Int): Flow<List<ArticleSummaryWithProgress>> =
        articleDao.observeContinueReading(limit)

    override fun observeContinueReadingBySubject(
        subjectId: String,
        limit: Int,
    ): Flow<List<ArticleSummaryWithProgress>> =
        articleDao.observeContinueReadingBySubject(subjectId, limit)

    override fun observeLatestReadArticle(): Flow<LatestReadArticle?> =
        articleDao.observeLatestReadArticle()

    override suspend fun dismissLatestRead(lastOpenedAt: Long) {
        preferences.updateDismissedLatestReadAt(lastOpenedAt)
    }

    override fun observeRoadmapSections(): Flow<List<RoadmapSectionEntity>> =
        articleDao.observeRoadmapSections()

    override fun observeRoadmapSectionsBySubject(subjectId: String): Flow<List<RoadmapSectionEntity>> =
        articleDao.observeRoadmapSectionsBySubject(subjectId)

    override fun observeRoadmapItems(): Flow<List<RoadmapItemWithProgress>> =
        articleDao.observeRoadmapItems()

    override fun observeRoadmapItemsBySubject(subjectId: String): Flow<List<RoadmapItemWithProgress>> =
        articleDao.observeRoadmapItemsBySubject(subjectId)

    override fun search(rawQuery: String): Flow<List<ArticleSummaryWithProgress>> {
        val ftsQuery = VietnameseNormalizer.toFtsQuery(rawQuery) ?: return flowOf(emptyList())
        return articleDao.searchArticles(ftsQuery)
    }

    override fun observeProgress(slug: String): Flow<UserProgressEntity?> =
        studyDao.observeProgress(slug)

    override fun observeBookmarkedArticles(): Flow<List<ArticleSummaryWithProgress>> =
        studyDao.observeBookmarkedArticles()

    override fun observeArticlesByStatus(status: ReadingStatus): Flow<List<ArticleSummaryWithProgress>> =
        studyDao.observeArticlesByStatus(status)

    override fun observeOverallStats(): Flow<OverallStudyStats> =
        studyDao.observeOverallStats()

    override fun observeOverallStatsBySubject(subjectId: String): Flow<OverallStudyStats> =
        studyDao.observeOverallStatsBySubject(subjectId)

    override fun observeNote(slug: String): Flow<StudyNoteEntity?> =
        studyDao.observeNote(slug)

    override fun observeAllNotesWithArticles(): Flow<List<StudyNoteWithArticle>> =
        studyDao.observeAllNotesWithArticles()

    override suspend fun markOpened(slug: String) {
        val now = System.currentTimeMillis()
        val existing = studyDao.getProgressOnce(slug)
        val updated = if (existing == null) {
            UserProgressEntity(
                articleSlug = slug,
                status = ReadingStatus.READING,
                lastOpenedAt = now,
            )
        } else {
            existing.copy(
                status = if (existing.status == ReadingStatus.UNREAD) {
                    ReadingStatus.READING
                } else {
                    existing.status
                },
                lastOpenedAt = now,
            )
        }
        studyDao.upsertProgress(updated)
        preferences.clearDismissedLatestReadAt()
    }

    override suspend fun updateScrollProgress(
        slug: String,
        scrollProgress: Float,
        lastHeadingId: String?,
    ) {
        val now = System.currentTimeMillis()
        val clamped = scrollProgress.coerceIn(0f, 1f)
        val existing = studyDao.getProgressOnce(slug) ?: UserProgressEntity(articleSlug = slug)
        studyDao.upsertProgress(
            existing.copy(
                status = if (existing.status == ReadingStatus.UNREAD) {
                    ReadingStatus.READING
                } else {
                    existing.status
                },
                scrollProgress = clamped,
                lastHeadingId = lastHeadingId ?: existing.lastHeadingId,
                lastOpenedAt = now,
            ),
        )
    }

    override suspend fun toggleMastered(slug: String) {
        val existing = studyDao.getProgressOnce(slug) ?: UserProgressEntity(articleSlug = slug)
        val now = System.currentTimeMillis()
        val updated = if (existing.status == ReadingStatus.MASTERED) {
            existing.copy(
                status = ReadingStatus.READING,
                masteredAt = null,
                lastOpenedAt = if (existing.lastOpenedAt == 0L) now else existing.lastOpenedAt,
            )
        } else {
            existing.copy(
                status = ReadingStatus.MASTERED,
                masteredAt = now,
                lastOpenedAt = if (existing.lastOpenedAt == 0L) now else existing.lastOpenedAt,
            )
        }
        studyDao.upsertProgress(updated)
    }

    override suspend fun setStatus(slug: String, status: ReadingStatus) {
        val existing = studyDao.getProgressOnce(slug) ?: UserProgressEntity(articleSlug = slug)
        val now = System.currentTimeMillis()
        studyDao.upsertProgress(
            existing.copy(
                status = status,
                masteredAt = if (status == ReadingStatus.MASTERED) {
                    existing.masteredAt ?: now
                } else {
                    null
                },
                lastOpenedAt = if (status != ReadingStatus.UNREAD && existing.lastOpenedAt == 0L) {
                    now
                } else {
                    existing.lastOpenedAt
                },
            ),
        )
    }

    override suspend fun toggleBookmark(slug: String) {
        val existing = studyDao.getProgressOnce(slug) ?: UserProgressEntity(articleSlug = slug)
        studyDao.upsertProgress(
            existing.copy(isBookmarked = !existing.isBookmarked),
        )
    }

    override suspend fun saveNote(slug: String, content: String) {
        if (content.isBlank()) {
            studyDao.deleteNote(slug)
        } else {
            studyDao.upsertNote(
                StudyNoteEntity(
                    articleSlug = slug,
                    content = content,
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    override suspend fun deleteNote(slug: String) {
        studyDao.deleteNote(slug)
    }

    override suspend fun addRecentSearch(query: String) {
        preferences.addRecentSearch(query)
    }

    override suspend fun removeRecentSearch(query: String) {
        preferences.removeRecentSearch(query)
    }

    override suspend fun clearRecentSearches() {
        preferences.clearRecentSearches()
    }

    override suspend fun updateReaderTheme(theme: ReaderTheme) {
        preferences.updateTheme(theme)
    }

    override suspend fun updateFontSizeSp(fontSizeSp: Int) {
        preferences.updateFontSizeSp(fontSizeSp)
    }

    override suspend fun updateFontFamily(fontFamily: ReaderFontFamily) {
        preferences.updateFontFamily(fontFamily)
    }

    override suspend fun updateLineHeightScale(scale: Float) {
        preferences.updateLineHeightScale(scale)
    }

    override suspend fun updateUseDynamicColor(enabled: Boolean) {
        preferences.updateUseDynamicColor(enabled)
    }

    override suspend fun updateReaderSettings(transform: (ReaderSettings) -> ReaderSettings) {
        preferences.updateSettings(transform)
    }
}
