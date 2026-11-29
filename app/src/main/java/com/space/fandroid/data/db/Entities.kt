package com.space.fandroid.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val subtitle: String,
    @ColumnInfo(name = "icon_key")
    val iconKey: String,
    @ColumnInfo(name = "accent_color_hex")
    val accentColorHex: String,
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int,
    @ColumnInfo(name = "is_available")
    val isAvailable: Boolean = true,
)

@Entity(
    tableName = "categories",
    indices = [
        Index(value = ["subject_id"]),
    ],
)
data class CategoryEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "subject_id", defaultValue = "dsa")
    val subjectId: String = "dsa",
    val name: String,
    @ColumnInfo(name = "group_name")
    val groupName: String,
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int,
    @ColumnInfo(name = "icon_key")
    val iconKey: String,
)

@Entity(
    tableName = "articles",
    indices = [
        Index(value = ["slug"], unique = true),
        Index(value = ["category_id"]),
        Index(value = ["subject_id"]),
    ],
)
data class ArticleEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "rowid")
    val rowId: Int = 0,
    val slug: String,
    @ColumnInfo(name = "subject_id", defaultValue = "dsa")
    val subjectId: String = "dsa",
    val title: String,
    @ColumnInfo(name = "title_normalized")
    val titleNormalized: String,
    val summary: String,
    @ColumnInfo(name = "category_id")
    val categoryId: String,
    @ColumnInfo(defaultValue = "")
    val level: String = "",
    @ColumnInfo(defaultValue = "")
    val era: String = "",
    @ColumnInfo(defaultValue = "")
    val mathematician: String = "",
    val difficulty: Int = 1,
    @ColumnInfo(name = "reading_minutes")
    val readingMinutes: Int,
    val tags: String,
    @ColumnInfo(name = "toc_json")
    val tocJson: String,
    @ColumnInfo(name = "plain_text_normalized")
    val plainTextNormalized: String,
    @ColumnInfo(name = "html_asset_path")
    val htmlAssetPath: String,
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int,
)

@Fts4(contentEntity = ArticleEntity::class)
@Entity(tableName = "articles_fts")
data class ArticleFtsEntity(
    val title: String,
    @ColumnInfo(name = "title_normalized")
    val titleNormalized: String,
    val tags: String,
    @ColumnInfo(name = "plain_text_normalized")
    val plainTextNormalized: String,
)

@Entity(
    tableName = "roadmap_sections",
    indices = [
        Index(value = ["subject_id"]),
    ],
)
data class RoadmapSectionEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "subject_id", defaultValue = "dsa")
    val subjectId: String = "dsa",
    val title: String,
    val subtitle: String,
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int,
)

@Entity(
    tableName = "roadmap_items",
    primaryKeys = ["section_id", "article_slug"],
    indices = [Index(value = ["article_slug"])],
)
data class RoadmapItemEntity(
    @ColumnInfo(name = "section_id")
    val sectionId: String,
    @ColumnInfo(name = "article_slug")
    val articleSlug: String,
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int,
)

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey
    @ColumnInfo(name = "article_slug")
    val articleSlug: String,
    val status: ReadingStatus = ReadingStatus.UNREAD,
    @ColumnInfo(name = "is_bookmarked")
    val isBookmarked: Boolean = false,
    @ColumnInfo(name = "scroll_progress")
    val scrollProgress: Float = 0f,
    @ColumnInfo(name = "last_heading_id")
    val lastHeadingId: String? = null,
    @ColumnInfo(name = "last_opened_at")
    val lastOpenedAt: Long = 0L,
    @ColumnInfo(name = "mastered_at")
    val masteredAt: Long? = null,
)

@Entity(tableName = "study_notes")
data class StudyNoteEntity(
    @PrimaryKey
    @ColumnInfo(name = "article_slug")
    val articleSlug: String,
    val content: String,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
)

@Serializable
data class TocHeading(
    val id: String,
    val text: String,
    val level: Int,
)

data class SubjectWithStats(
    val id: String,
    val name: String,
    val subtitle: String,
    @ColumnInfo(name = "icon_key")
    val iconKey: String,
    @ColumnInfo(name = "accent_color_hex")
    val accentColorHex: String,
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int,
    @ColumnInfo(name = "is_available")
    val isAvailable: Boolean,
    @ColumnInfo(name = "article_count")
    val articleCount: Int,
    @ColumnInfo(name = "mastered_count")
    val masteredCount: Int,
    @ColumnInfo(name = "reading_count")
    val readingCount: Int,
)

data class CategoryWithStats(
    val id: String,
    @ColumnInfo(name = "subject_id")
    val subjectId: String = "dsa",
    val name: String,
    @ColumnInfo(name = "group_name")
    val groupName: String,
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int,
    @ColumnInfo(name = "icon_key")
    val iconKey: String,
    @ColumnInfo(name = "article_count")
    val articleCount: Int,
    @ColumnInfo(name = "mastered_count")
    val masteredCount: Int,
    @ColumnInfo(name = "reading_count")
    val readingCount: Int,
)

data class ArticleSummaryWithProgress(
    val slug: String,
    @ColumnInfo(name = "subject_id")
    val subjectId: String = "dsa",
    val title: String,
    val summary: String,
    @ColumnInfo(name = "category_id")
    val categoryId: String,
    @ColumnInfo(name = "category_name")
    val categoryName: String,
    val level: String = "",
    val era: String = "",
    val mathematician: String = "",
    val difficulty: Int,
    @ColumnInfo(name = "reading_minutes")
    val readingMinutes: Int,
    val tags: String,
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int,
    val status: ReadingStatus,
    @ColumnInfo(name = "is_bookmarked")
    val isBookmarked: Boolean,
    @ColumnInfo(name = "scroll_progress")
    val scrollProgress: Float,
    @ColumnInfo(name = "last_opened_at")
    val lastOpenedAt: Long,
)

data class RoadmapItemWithProgress(
    @ColumnInfo(name = "section_id")
    val sectionId: String,
    @ColumnInfo(name = "article_slug")
    val articleSlug: String,
    @ColumnInfo(name = "subject_id")
    val subjectId: String = "dsa",
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int,
    val title: String,
    val summary: String,
    @ColumnInfo(name = "category_id")
    val categoryId: String,
    val level: String = "",
    val era: String = "",
    val mathematician: String = "",
    val difficulty: Int = 1,
    @ColumnInfo(name = "reading_minutes")
    val readingMinutes: Int,
    val status: ReadingStatus,
    @ColumnInfo(name = "is_bookmarked")
    val isBookmarked: Boolean,
    @ColumnInfo(name = "scroll_progress")
    val scrollProgress: Float,
)

data class StudyNoteWithArticle(
    @ColumnInfo(name = "article_slug")
    val articleSlug: String,
    val content: String,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
    @ColumnInfo(name = "article_title")
    val articleTitle: String,
    @ColumnInfo(name = "category_name")
    val categoryName: String,
)

data class OverallStudyStats(
    @ColumnInfo(name = "total_articles")
    val totalArticles: Int,
    @ColumnInfo(name = "mastered_count")
    val masteredCount: Int,
    @ColumnInfo(name = "reading_count")
    val readingCount: Int,
    @ColumnInfo(name = "bookmarked_count")
    val bookmarkedCount: Int,
    @ColumnInfo(name = "notes_count")
    val notesCount: Int,
)

data class LatestReadArticle(
    val slug: String,
    @ColumnInfo(name = "subject_id")
    val subjectId: String,
    @ColumnInfo(name = "subject_name")
    val subjectName: String,
    @ColumnInfo(name = "subject_accent_color_hex")
    val subjectAccentColorHex: String,
    @ColumnInfo(name = "subject_icon_key")
    val subjectIconKey: String,
    val title: String,
    @ColumnInfo(name = "category_name")
    val categoryName: String,
    @ColumnInfo(name = "reading_minutes")
    val readingMinutes: Int,
    val status: ReadingStatus,
    @ColumnInfo(name = "scroll_progress")
    val scrollProgress: Float,
    @ColumnInfo(name = "last_heading_id")
    val lastHeadingId: String?,
    @ColumnInfo(name = "last_opened_at")
    val lastOpenedAt: Long,
)
