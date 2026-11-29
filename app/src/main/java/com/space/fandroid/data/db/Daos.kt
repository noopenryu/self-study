package com.space.fandroid.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {
    @Query(
        """
        SELECT
            s.id,
            s.name,
            s.subtitle,
            s.icon_key,
            s.accent_color_hex,
            s.sort_order,
            s.is_available,
            COUNT(a.rowid) AS article_count,
            COALESCE(SUM(CASE WHEN up.status = 'MASTERED' THEN 1 ELSE 0 END), 0) AS mastered_count,
            COALESCE(SUM(CASE WHEN up.status = 'READING' THEN 1 ELSE 0 END), 0) AS reading_count
        FROM subjects s
        LEFT JOIN articles a ON a.subject_id = s.id
        LEFT JOIN user_progress up ON up.article_slug = a.slug
        GROUP BY s.id
        ORDER BY s.sort_order ASC, s.name ASC
        """,
    )
    fun observeSubjectsWithStats(): Flow<List<SubjectWithStats>>

    @Query(
        """
        SELECT
            c.id,
            c.subject_id,
            c.name,
            c.group_name,
            c.sort_order,
            c.icon_key,
            COUNT(a.rowid) AS article_count,
            COALESCE(SUM(CASE WHEN up.status = 'MASTERED' THEN 1 ELSE 0 END), 0) AS mastered_count,
            COALESCE(SUM(CASE WHEN up.status = 'READING' THEN 1 ELSE 0 END), 0) AS reading_count
        FROM categories c
        LEFT JOIN articles a ON a.category_id = c.id
        LEFT JOIN user_progress up ON up.article_slug = a.slug
        GROUP BY c.id
        ORDER BY c.sort_order ASC, c.name ASC
        """,
    )
    fun observeCategoriesWithStats(): Flow<List<CategoryWithStats>>

    @Query(
        """
        SELECT
            c.id,
            c.subject_id,
            c.name,
            c.group_name,
            c.sort_order,
            c.icon_key,
            COUNT(a.rowid) AS article_count,
            COALESCE(SUM(CASE WHEN up.status = 'MASTERED' THEN 1 ELSE 0 END), 0) AS mastered_count,
            COALESCE(SUM(CASE WHEN up.status = 'READING' THEN 1 ELSE 0 END), 0) AS reading_count
        FROM categories c
        LEFT JOIN articles a ON a.category_id = c.id
        LEFT JOIN user_progress up ON up.article_slug = a.slug
        WHERE c.subject_id = :subjectId
        GROUP BY c.id
        ORDER BY c.sort_order ASC, c.name ASC
        """,
    )
    fun observeCategoriesBySubject(subjectId: String): Flow<List<CategoryWithStats>>

    @Query(
        """
        SELECT
            a.slug,
            a.subject_id,
            a.title,
            a.summary,
            a.category_id,
            COALESCE(c.name, a.category_id) AS category_name,
            a.level,
            a.era,
            a.mathematician,
            a.difficulty,
            a.reading_minutes,
            a.tags,
            a.sort_order,
            COALESCE(up.status, 'UNREAD') AS status,
            COALESCE(up.is_bookmarked, 0) AS is_bookmarked,
            COALESCE(up.scroll_progress, 0.0) AS scroll_progress,
            COALESCE(up.last_opened_at, 0) AS last_opened_at
        FROM articles a
        LEFT JOIN categories c ON c.id = a.category_id
        LEFT JOIN user_progress up ON up.article_slug = a.slug
        WHERE a.category_id = :categoryId
        ORDER BY a.sort_order ASC, a.title ASC
        """,
    )
    fun observeArticlesByCategory(categoryId: String): Flow<List<ArticleSummaryWithProgress>>

    @Query("SELECT * FROM articles WHERE slug = :slug LIMIT 1")
    fun observeArticleBySlug(slug: String): Flow<ArticleEntity?>

    @Query(
        """
        SELECT
            a.slug,
            a.subject_id,
            a.title,
            a.summary,
            a.category_id,
            COALESCE(c.name, a.category_id) AS category_name,
            a.level,
            a.era,
            a.mathematician,
            a.difficulty,
            a.reading_minutes,
            a.tags,
            a.sort_order,
            COALESCE(up.status, 'UNREAD') AS status,
            COALESCE(up.is_bookmarked, 0) AS is_bookmarked,
            COALESCE(up.scroll_progress, 0.0) AS scroll_progress,
            COALESCE(up.last_opened_at, 0) AS last_opened_at
        FROM articles a
        JOIN articles_fts ON a.rowid = articles_fts.rowid
        LEFT JOIN categories c ON c.id = a.category_id
        LEFT JOIN user_progress up ON up.article_slug = a.slug
        WHERE articles_fts MATCH :ftsQuery
        ORDER BY
            CASE
                WHEN a.title_normalized LIKE REPLACE(:ftsQuery, '*', '') || '%' THEN 0
                WHEN a.title_normalized LIKE '%' || REPLACE(SUBSTR(:ftsQuery, 1, INSTR(:ftsQuery || ' ', ' ') - 1), '*', '') || '%' THEN 1
                ELSE 2
            END ASC,
            CASE
                WHEN a.subject_id = 'math' THEN 0
                WHEN a.subject_id = 'history' THEN 1
                ELSE 2
            END ASC,
            a.sort_order ASC,
            a.title ASC
        LIMIT 80
        """,
    )
    fun searchArticles(ftsQuery: String): Flow<List<ArticleSummaryWithProgress>>

    @Query(
        """
        SELECT
            a.slug,
            a.subject_id,
            a.title,
            a.summary,
            a.category_id,
            COALESCE(c.name, a.category_id) AS category_name,
            a.level,
            a.era,
            a.mathematician,
            a.difficulty,
            a.reading_minutes,
            a.tags,
            a.sort_order,
            up.status AS status,
            up.is_bookmarked AS is_bookmarked,
            up.scroll_progress AS scroll_progress,
            up.last_opened_at AS last_opened_at
        FROM user_progress up
        JOIN articles a ON a.slug = up.article_slug
        LEFT JOIN categories c ON c.id = a.category_id
        WHERE up.last_opened_at > 0
        ORDER BY up.last_opened_at DESC
        LIMIT :limit
        """,
    )
    fun observeContinueReading(limit: Int = 6): Flow<List<ArticleSummaryWithProgress>>

    @Query(
        """
        SELECT
            a.slug,
            a.subject_id,
            a.title,
            a.summary,
            a.category_id,
            COALESCE(c.name, a.category_id) AS category_name,
            a.level,
            a.era,
            a.mathematician,
            a.difficulty,
            a.reading_minutes,
            a.tags,
            a.sort_order,
            up.status AS status,
            up.is_bookmarked AS is_bookmarked,
            up.scroll_progress AS scroll_progress,
            up.last_opened_at AS last_opened_at
        FROM user_progress up
        JOIN articles a ON a.slug = up.article_slug
        LEFT JOIN categories c ON c.id = a.category_id
        WHERE up.last_opened_at > 0 AND a.subject_id = :subjectId
        ORDER BY up.last_opened_at DESC
        LIMIT :limit
        """,
    )
    fun observeContinueReadingBySubject(
        subjectId: String,
        limit: Int = 6,
    ): Flow<List<ArticleSummaryWithProgress>>

    @Query(
        """
        SELECT
            a.slug,
            a.subject_id,
            COALESCE(s.name, a.subject_id) AS subject_name,
            COALESCE(s.accent_color_hex, '#2B59C3') AS subject_accent_color_hex,
            COALESCE(s.icon_key, 'auto_stories') AS subject_icon_key,
            a.title,
            COALESCE(c.name, a.category_id) AS category_name,
            a.reading_minutes,
            up.status AS status,
            up.scroll_progress AS scroll_progress,
            up.last_heading_id AS last_heading_id,
            up.last_opened_at AS last_opened_at
        FROM user_progress up
        JOIN articles a ON a.slug = up.article_slug
        LEFT JOIN subjects s ON s.id = a.subject_id
        LEFT JOIN categories c ON c.id = a.category_id
        WHERE up.last_opened_at > 0
        ORDER BY up.last_opened_at DESC
        LIMIT 1
        """,
    )
    fun observeLatestReadArticle(): Flow<LatestReadArticle?>

    @Query("SELECT * FROM roadmap_sections ORDER BY sort_order ASC")
    fun observeRoadmapSections(): Flow<List<RoadmapSectionEntity>>

    @Query("SELECT * FROM roadmap_sections WHERE subject_id = :subjectId ORDER BY sort_order ASC")
    fun observeRoadmapSectionsBySubject(subjectId: String): Flow<List<RoadmapSectionEntity>>

    @Query(
        """
        SELECT
            ri.section_id,
            ri.article_slug,
            a.subject_id,
            ri.sort_order,
            a.title,
            a.summary,
            a.category_id,
            a.level,
            a.era,
            a.mathematician,
            a.difficulty,
            a.reading_minutes,
            COALESCE(up.status, 'UNREAD') AS status,
            COALESCE(up.is_bookmarked, 0) AS is_bookmarked,
            COALESCE(up.scroll_progress, 0.0) AS scroll_progress
        FROM roadmap_items ri
        JOIN articles a ON a.slug = ri.article_slug
        LEFT JOIN user_progress up ON up.article_slug = ri.article_slug
        ORDER BY ri.sort_order ASC, a.title ASC
        """,
    )
    fun observeRoadmapItems(): Flow<List<RoadmapItemWithProgress>>

    @Query(
        """
        SELECT
            ri.section_id,
            ri.article_slug,
            a.subject_id,
            ri.sort_order,
            a.title,
            a.summary,
            a.category_id,
            a.level,
            a.era,
            a.mathematician,
            a.difficulty,
            a.reading_minutes,
            COALESCE(up.status, 'UNREAD') AS status,
            COALESCE(up.is_bookmarked, 0) AS is_bookmarked,
            COALESCE(up.scroll_progress, 0.0) AS scroll_progress
        FROM roadmap_items ri
        JOIN roadmap_sections rs ON rs.id = ri.section_id
        JOIN articles a ON a.slug = ri.article_slug
        LEFT JOIN user_progress up ON up.article_slug = ri.article_slug
        WHERE rs.subject_id = :subjectId
        ORDER BY ri.sort_order ASC, a.title ASC
        """,
    )
    fun observeRoadmapItemsBySubject(subjectId: String): Flow<List<RoadmapItemWithProgress>>

    @Query("SELECT COUNT(*) FROM articles")
    suspend fun getArticleCount(): Int

    @Query("SELECT COUNT(*) FROM subjects")
    suspend fun getSubjectCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjects(subjects: List<SubjectEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticles(articles: List<ArticleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoadmapSections(sections: List<RoadmapSectionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoadmapItems(items: List<RoadmapItemEntity>)

    @Query("DELETE FROM roadmap_items")
    suspend fun clearRoadmapItems()

    @Query("DELETE FROM roadmap_sections")
    suspend fun clearRoadmapSections()

    @Query("DELETE FROM articles")
    suspend fun clearArticles()

    @Query("DELETE FROM categories")
    suspend fun clearCategories()

    @Query("DELETE FROM subjects")
    suspend fun clearSubjects()

    @Transaction
    suspend fun replaceSeedContent(
        subjects: List<SubjectEntity>,
        categories: List<CategoryEntity>,
        articles: List<ArticleEntity>,
        roadmapSections: List<RoadmapSectionEntity>,
        roadmapItems: List<RoadmapItemEntity>,
    ) {
        clearRoadmapItems()
        clearRoadmapSections()
        clearArticles()
        clearCategories()
        clearSubjects()
        insertSubjects(subjects)
        insertCategories(categories)
        insertArticles(articles)
        insertRoadmapSections(roadmapSections)
        insertRoadmapItems(roadmapItems)
    }
}

@Dao
interface StudyDao {
    @Query("SELECT * FROM user_progress WHERE article_slug = :slug LIMIT 1")
    fun observeProgress(slug: String): Flow<UserProgressEntity?>

    @Query("SELECT * FROM user_progress WHERE article_slug = :slug LIMIT 1")
    suspend fun getProgressOnce(slug: String): UserProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: UserProgressEntity)

    @Query(
        """
        SELECT
            a.slug,
            a.subject_id,
            a.title,
            a.summary,
            a.category_id,
            COALESCE(c.name, a.category_id) AS category_name,
            a.level,
            a.era,
            a.mathematician,
            a.difficulty,
            a.reading_minutes,
            a.tags,
            a.sort_order,
            up.status AS status,
            up.is_bookmarked AS is_bookmarked,
            up.scroll_progress AS scroll_progress,
            up.last_opened_at AS last_opened_at
        FROM user_progress up
        JOIN articles a ON a.slug = up.article_slug
        LEFT JOIN categories c ON c.id = a.category_id
        WHERE up.is_bookmarked = 1
        ORDER BY up.last_opened_at DESC, a.title ASC
        """,
    )
    fun observeBookmarkedArticles(): Flow<List<ArticleSummaryWithProgress>>

    @Query(
        """
        SELECT
            a.slug,
            a.subject_id,
            a.title,
            a.summary,
            a.category_id,
            COALESCE(c.name, a.category_id) AS category_name,
            a.level,
            a.era,
            a.mathematician,
            a.difficulty,
            a.reading_minutes,
            a.tags,
            a.sort_order,
            up.status AS status,
            up.is_bookmarked AS is_bookmarked,
            up.scroll_progress AS scroll_progress,
            up.last_opened_at AS last_opened_at
        FROM user_progress up
        JOIN articles a ON a.slug = up.article_slug
        LEFT JOIN categories c ON c.id = a.category_id
        WHERE up.status = :status
        ORDER BY COALESCE(up.mastered_at, up.last_opened_at) DESC, a.title ASC
        """,
    )
    fun observeArticlesByStatus(status: ReadingStatus): Flow<List<ArticleSummaryWithProgress>>

    @Query(
        """
        SELECT
            (SELECT COUNT(*) FROM articles) AS total_articles,
            (SELECT COUNT(*) FROM user_progress WHERE status = 'MASTERED') AS mastered_count,
            (SELECT COUNT(*) FROM user_progress WHERE status = 'READING') AS reading_count,
            (SELECT COUNT(*) FROM user_progress WHERE is_bookmarked = 1) AS bookmarked_count,
            (SELECT COUNT(*) FROM study_notes WHERE TRIM(content) != '') AS notes_count
        """,
    )
    fun observeOverallStats(): Flow<OverallStudyStats>

    @Query(
        """
        SELECT
            (SELECT COUNT(*) FROM articles WHERE subject_id = :subjectId) AS total_articles,
            (SELECT COUNT(*) FROM user_progress up JOIN articles a ON a.slug = up.article_slug WHERE up.status = 'MASTERED' AND a.subject_id = :subjectId) AS mastered_count,
            (SELECT COUNT(*) FROM user_progress up JOIN articles a ON a.slug = up.article_slug WHERE up.status = 'READING' AND a.subject_id = :subjectId) AS reading_count,
            (SELECT COUNT(*) FROM user_progress up JOIN articles a ON a.slug = up.article_slug WHERE up.is_bookmarked = 1 AND a.subject_id = :subjectId) AS bookmarked_count,
            (SELECT COUNT(*) FROM study_notes sn JOIN articles a ON a.slug = sn.article_slug WHERE TRIM(sn.content) != '' AND a.subject_id = :subjectId) AS notes_count
        """,
    )
    fun observeOverallStatsBySubject(subjectId: String): Flow<OverallStudyStats>

    @Query("SELECT * FROM study_notes WHERE article_slug = :slug LIMIT 1")
    fun observeNote(slug: String): Flow<StudyNoteEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: StudyNoteEntity)

    @Query("DELETE FROM study_notes WHERE article_slug = :slug")
    suspend fun deleteNote(slug: String)

    @Query(
        """
        SELECT
            sn.article_slug,
            sn.content,
            sn.updated_at,
            COALESCE(a.title, sn.article_slug) AS article_title,
            COALESCE(c.name, a.category_id, '') AS category_name
        FROM study_notes sn
        LEFT JOIN articles a ON a.slug = sn.article_slug
        LEFT JOIN categories c ON c.id = a.category_id
        WHERE TRIM(sn.content) != ''
        ORDER BY sn.updated_at DESC
        """,
    )
    fun observeAllNotesWithArticles(): Flow<List<StudyNoteWithArticle>>
}
