package com.space.fandroid.data.seed

import android.content.Context
import com.space.fandroid.data.db.ArticleEntity
import com.space.fandroid.data.db.CategoryEntity
import com.space.fandroid.data.db.RoadmapItemEntity
import com.space.fandroid.data.db.RoadmapSectionEntity
import com.space.fandroid.data.db.SubjectEntity
import com.space.fandroid.data.db.TocHeading
import com.space.fandroid.data.db.VnoiDatabase
import com.space.fandroid.data.preferences.ReaderPreferencesRepository
import com.space.fandroid.data.remote.RemoteContentManager
import com.space.fandroid.data.remote.RemoteContentState
import com.space.fandroid.data.text.VietnameseNormalizer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import java.io.BufferedInputStream
import java.io.FileNotFoundException
import java.io.InputStream
import java.util.zip.GZIPInputStream

sealed interface SeedState {
    data object Loading : SeedState

    /** First-run download of the remote content pack (GitHub Release). */
    data class Downloading(
        val bytesDownloaded: Long = 0L,
        val totalBytes: Long = -1L,
        val phase: String = "Đang tải gói nội dung...",
    ) : SeedState {
        val progress: Float?
            get() = if (totalBytes > 0) {
                (bytesDownloaded.toFloat() / totalBytes).coerceIn(0f, 1f)
            } else {
                null
            }
    }

    data object Ready : SeedState
    data class Error(val message: String) : SeedState
}

class WikiSeedImporter(
    private val context: Context,
    private val database: VnoiDatabase,
    private val preferences: ReaderPreferencesRepository,
    private val json: Json = Json { ignoreUnknownKeys = true },
    private val remoteContentManager: RemoteContentManager? = null,
) {
    private val _seedState = MutableStateFlow<SeedState>(SeedState.Loading)
    val seedState: StateFlow<SeedState> = _seedState.asStateFlow()

    private val seedMutex = Mutex()
    private val backgroundScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var updateCheckLaunched = false

    @OptIn(ExperimentalSerializationApi::class)
    suspend fun ensureSeeded() {
        seedMutex.withLock {
            val articleDao = database.articleDao()
            if (_seedState.value is SeedState.Ready &&
                preferences.getSeededVersion() > 0 &&
                articleDao.getArticleCount() > 0 &&
                articleDao.getSubjectCount() > 0 &&
                hasLocalContent()
            ) {
                launchBackgroundUpdateCheck()
                return
            }

            _seedState.value = SeedState.Loading
            try {
                // First run (or missing pack): fetch content before seeding.
                // Already-working offline installs never reach the network here.
                val mirrorJob = mirrorRemoteProgress()
                try {
                    val remoteState = remoteContentManager?.ensureContent()
                    if (remoteState is RemoteContentState.Error) {
                        _seedState.value = SeedState.Error(remoteState.message)
                        return
                    }
                } finally {
                    mirrorJob?.cancel()
                }

                withContext(Dispatchers.IO) {
                    val payload = openSeedStream().use { rawStream ->
                        val buffered = BufferedInputStream(rawStream)
                        buffered.mark(2)
                        val b0 = buffered.read()
                        val b1 = buffered.read()
                        buffered.reset()
                        val isGzip = (b0 == 0x1F && b1 == 0x8B)
                        if (isGzip) {
                            GZIPInputStream(buffered).use { gzipStream ->
                                json.decodeFromStream<WikiSeedPayload>(gzipStream)
                            }
                        } else {
                            json.decodeFromStream<WikiSeedPayload>(buffered)
                        }
                    }

                    val currentVersion = preferences.getSeededVersion()
                    val existingCount = articleDao.getArticleCount()
                    val existingSubjects = articleDao.getSubjectCount()
                    if (currentVersion < payload.seedVersion || existingCount == 0 || existingSubjects == 0) {
                        val subjects = if (payload.subjects.isNotEmpty()) {
                            payload.subjects.map { subject ->
                                SubjectEntity(
                                    id = subject.id,
                                    name = subject.name,
                                    subtitle = subject.subtitle,
                                    iconKey = subject.iconKey,
                                    accentColorHex = subject.accentColorHex,
                                    sortOrder = subject.sortOrder,
                                    isAvailable = subject.isAvailable,
                                )
                            }
                        } else {
                            listOf(
                                SubjectEntity(
                                    id = "dsa",
                                    name = "Thuật toán (DSA)",
                                    subtitle = "Kho bài viết giải thuật & CTDL",
                                    iconKey = "code",
                                    accentColorHex = "#0F766E",
                                    sortOrder = 1,
                                    isAvailable = true,
                                ),
                            )
                        }

                        val categories = payload.categories.map { category ->
                            CategoryEntity(
                                id = category.id,
                                subjectId = category.subjectId.ifBlank { "dsa" },
                                name = category.name,
                                groupName = category.groupName,
                                sortOrder = category.sortOrder,
                                iconKey = category.iconKey,
                            )
                        }

                        val articles = payload.articles.map { article ->
                            val titleNormalized = article.titleNormalized.ifBlank {
                                VietnameseNormalizer.normalize(article.title)
                            }
                            val plainTextNormalized = article.plainTextNormalized.ifBlank {
                                VietnameseNormalizer.normalize("${article.title} ${article.summary}")
                            }
                            val tocJson = json.encodeToString(
                                article.toc.map { TocHeading(id = it.id, text = it.text, level = it.level) },
                            )
                            val htmlAssetPath = article.htmlAssetPath.ifBlank {
                                "wiki/articles/${article.slug}.html"
                            }
                            ArticleEntity(
                                slug = article.slug,
                                subjectId = article.subjectId.ifBlank { "dsa" },
                                title = article.title,
                                titleNormalized = titleNormalized,
                                summary = article.summary,
                                categoryId = article.categoryId,
                                level = article.level,
                                era = article.era,
                                mathematician = article.mathematician,
                                difficulty = article.difficulty,
                                readingMinutes = article.readingMinutes.coerceAtLeast(1),
                                tags = article.tags.joinToString(separator = ", "),
                                tocJson = tocJson,
                                plainTextNormalized = plainTextNormalized,
                                htmlAssetPath = htmlAssetPath,
                                sortOrder = article.sortOrder,
                            )
                        }

                        val validSlugs = articles.asSequence().map { it.slug }.toHashSet()

                        val roadmapSections = payload.roadmapSections.mapIndexed { index, section ->
                            RoadmapSectionEntity(
                                id = section.id,
                                subjectId = section.subjectId.ifBlank { "dsa" },
                                title = section.title,
                                subtitle = section.subtitle,
                                sortOrder = if (section.sortOrder != 0) section.sortOrder else index,
                            )
                        }

                        val roadmapItems = payload.roadmapSections.flatMap { section ->
                            section.articleSlugs
                                .distinct()
                                .filter { it in validSlugs }
                                .mapIndexed { index, slug ->
                                    RoadmapItemEntity(
                                        sectionId = section.id,
                                        articleSlug = slug,
                                        sortOrder = index,
                                    )
                                }
                        }

                        articleDao.replaceSeedContent(
                            subjects = subjects,
                            categories = categories,
                            articles = articles,
                            roadmapSections = roadmapSections,
                            roadmapItems = roadmapItems,
                        )
                        preferences.setSeededVersion(payload.seedVersion)
                    }
                }
                _seedState.value = SeedState.Ready
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _seedState.value = SeedState.Error(
                    e.message ?: "Failed to initialize offline study database.",
                )
            }
        }
    }

    /**
     * Downloaded pack (`filesDir/wiki/`) first, bundled assets as legacy
     * fallback for builds that still ship the seed in the APK.
     */
    private fun openSeedStream(): InputStream {
        remoteContentManager?.downloadedSeedFile()?.let { file ->
            return file.inputStream()
        }
        return try {
            context.assets.open(SEED_ASSET_PATH)
        } catch (_: FileNotFoundException) {
            context.assets.open(FALLBACK_SEED_ASSET_PATH)
        }
    }

    private fun hasLocalContent(): Boolean {
        if (remoteContentManager?.hasDownloadedContent() == true) return true
        return try {
            context.assets.open(SEED_ASSET_PATH).close()
            true
        } catch (_: Exception) {
            try {
                context.assets.open(FALLBACK_SEED_ASSET_PATH).close()
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    private fun mirrorRemoteProgress(): Job? {
        val manager = remoteContentManager ?: return null
        return backgroundScope.launch {
            manager.state.collect { remote ->
                when (remote) {
                    is RemoteContentState.Downloading -> {
                        _seedState.value = SeedState.Downloading(
                            bytesDownloaded = remote.bytesDownloaded,
                            totalBytes = remote.totalBytes,
                            phase = "Đang tải gói nội dung lần đầu từ GitHub...",
                        )
                    }
                    RemoteContentState.Verifying -> {
                        _seedState.value = SeedState.Downloading(phase = "Đang kiểm tra toàn vẹn gói nội dung...")
                    }
                    RemoteContentState.Extracting -> {
                        _seedState.value = SeedState.Downloading(phase = "Đang giải nén nội dung...")
                    }
                    else -> Unit
                }
            }
        }
    }

    /**
     * Once per process, after the UI is ready: download a newer pack if one
     * was published. The extracted files are swapped in place; Room metadata
     * is refreshed on the next cold start (higher seedVersion re-imports).
     * Failures are silent — a working offline install is never disturbed.
     */
    private fun launchBackgroundUpdateCheck() {
        if (updateCheckLaunched) return
        updateCheckLaunched = true
        val manager = remoteContentManager ?: return
        backgroundScope.launch {
            runCatching { manager.checkForUpdate() }
        }
    }

    companion object {
        const val SEED_ASSET_PATH = "wiki/wiki_seed.json.gz"
        const val FALLBACK_SEED_ASSET_PATH = "wiki/wiki_seed.json"
    }
}
