package com.space.fandroid.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SubjectEntity::class,
        CategoryEntity::class,
        ArticleEntity::class,
        ArticleFtsEntity::class,
        RoadmapSectionEntity::class,
        RoadmapItemEntity::class,
        UserProgressEntity::class,
        StudyNoteEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class VnoiDatabase : RoomDatabase() {
    abstract fun articleDao(): ArticleDao
    abstract fun studyDao(): StudyDao

    companion object {
        private const val DATABASE_NAME = "vnoi_study.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `subjects` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `subtitle` TEXT NOT NULL,
                        `icon_key` TEXT NOT NULL,
                        `accent_color_hex` TEXT NOT NULL,
                        `sort_order` INTEGER NOT NULL,
                        `is_available` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent(),
                )

                db.execSQL("ALTER TABLE `categories` ADD COLUMN `subject_id` TEXT NOT NULL DEFAULT 'dsa'")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_categories_subject_id` ON `categories` (`subject_id`)")

                db.execSQL("ALTER TABLE `articles` ADD COLUMN `subject_id` TEXT NOT NULL DEFAULT 'dsa'")
                db.execSQL("ALTER TABLE `articles` ADD COLUMN `level` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `articles` ADD COLUMN `era` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `articles` ADD COLUMN `mathematician` TEXT NOT NULL DEFAULT ''")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_articles_subject_id` ON `articles` (`subject_id`)")

                db.execSQL("ALTER TABLE `roadmap_sections` ADD COLUMN `subject_id` TEXT NOT NULL DEFAULT 'dsa'")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_roadmap_sections_subject_id` ON `roadmap_sections` (`subject_id`)")
            }
        }

        @Volatile
        private var instance: VnoiDatabase? = null

        fun getInstance(context: Context): VnoiDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    VnoiDatabase::class.java,
                    DATABASE_NAME,
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
