package com.space.fandroid.data.remote

import android.content.Context
import com.space.fandroid.data.preferences.ReaderPreferencesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.ZipInputStream

/**
 * Downloads the content pack from its GitHub Release, verifies size+sha256,
 * extracts it to `filesDir/wiki/`, and only then records the version as
 * installed. A failed/interrupted download never clobbers a working pack:
 * extraction happens in a staging dir that is swapped in on success.
 */
class RemoteContentManager(
    private val context: Context,
    private val preferences: ReaderPreferencesRepository,
    private val json: Json = Json { ignoreUnknownKeys = true },
    private val manifestUrl: String = RemoteContentConfig.manifestUrl,
) {
    private val _state = MutableStateFlow<RemoteContentState>(RemoteContentState.Unknown)
    val state: StateFlow<RemoteContentState> = _state.asStateFlow()

    private val mutex = Mutex()

    /** Extracted content root (`filesDir/wiki/`), or null before first download. */
    val contentDir: File get() = File(context.filesDir, RemoteContentConfig.CONTENT_DIR_NAME)

    fun downloadedSeedFile(): File? =
        contentDir.resolve(RemoteContentConfig.SEED_FILE_NAME).takeIf { it.isFile }

    fun hasDownloadedContent(): Boolean = downloadedSeedFile() != null

    /**
     * Ensures a usable pack is on disk. Fast path (pack already installed,
     * no network) keeps cold start offline; [checkForUpdate] refreshes in
     * the background after the UI is up.
     */
    suspend fun ensureContent(): RemoteContentState = mutex.withLock {
        val installedVersion = preferences.getRemoteContentVersion()
        if (installedVersion > 0 && hasDownloadedContent()) {
            val ready = RemoteContentState.Ready(installedVersion)
            _state.value = ready
            return@withLock ready
        }
        // Legacy installs may still carry the pack in assets (pre-migration
        // builds). They are usable; treat the bundled seedVersion as local.
        if (installedVersion <= 0 && bundledSeedVersion() != null) {
            val ready = RemoteContentState.Ready(installedVersion)
            _state.value = ready
            return@withLock ready
        }
        downloadLatest()
    }

    /** Fetches the manifest; downloads only when a newer pack is published. */
    suspend fun checkForUpdate(): Boolean = mutex.withLock {
        try {
            val manifest = fetchManifest()
            val installedVersion = preferences.getRemoteContentVersion()
            if (!RemoteContentDecision.needsDownload(installedVersion, hasDownloadedContent(), manifest)) {
                if (hasDownloadedContent()) {
                    _state.value = RemoteContentState.Ready(installedVersion)
                }
                return@withLock false
            }
            downloadLatest(manifest)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Background refresh must never break a working install.
            if (hasDownloadedContent()) {
                _state.value = RemoteContentState.Ready(preferences.getRemoteContentVersion())
            } else {
                _state.value = RemoteContentState.Error(userMessage(e))
            }
            false
        }
    }

    private suspend fun downloadLatest(prefetched: ContentManifest? = null): RemoteContentState {
        val manifest = prefetched ?: fetchManifest()
        if (!manifest.isValid) {
            val error = RemoteContentState.Error("Manifest nội dung không hợp lệ (content-manifest.json).")
            _state.value = error
            return error
        }
        val installedVersion = preferences.getRemoteContentVersion()
        if (hasDownloadedContent() && manifest.contentVersion <= installedVersion) {
            val ready = RemoteContentState.Ready(installedVersion)
            _state.value = ready
            return ready
        }

        val workDir = File(context.filesDir, "content-download").apply { mkdirs() }
        val zipFile = File(workDir, manifest.zipFileName)
        try {
            _state.value = RemoteContentState.Downloading(
                bytesDownloaded = 0,
                totalBytes = manifest.zipSizeBytes,
                contentVersion = manifest.contentVersion,
            )
            downloadToFile(manifest.zipUrl, zipFile) { downloaded ->
                _state.value = RemoteContentState.Downloading(
                    bytesDownloaded = downloaded,
                    totalBytes = manifest.zipSizeBytes,
                    contentVersion = manifest.contentVersion,
                )
            }

            _state.value = RemoteContentState.Verifying
            val actualSha = withContext(Dispatchers.IO) { ContentHashing.sha256Hex(zipFile) }
            if (!actualSha.equals(manifest.zipSha256, ignoreCase = true)) {
                zipFile.delete()
                val error = RemoteContentState.Error(
                    "File nội dung tải về không khớp checksum (sha256). Vui lòng thử lại.",
                )
                _state.value = error
                return error
            }

            _state.value = RemoteContentState.Extracting
            withContext(Dispatchers.IO) { extractPack(zipFile, workDir) }
            zipFile.delete()

            preferences.setRemoteContentVersion(manifest.contentVersion)
            val ready = RemoteContentState.Ready(manifest.contentVersion)
            _state.value = ready
            return ready
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            zipFile.delete()
            val error = RemoteContentState.Error(userMessage(e))
            _state.value = error
            return error
        }
    }

    private suspend fun fetchManifest(): ContentManifest = withContext(Dispatchers.IO) {
        val connection = (URL(manifestUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
            instanceFollowRedirects = true
        }
        try {
            val code = connection.responseCode
            check(code in 200..299) { "Không tải được manifest (HTTP $code)." }
            val body = connection.inputStream.use { it.readBytes() }
            json.decodeFromString<ContentManifest>(String(body, Charsets.UTF_8))
        } finally {
            connection.disconnect()
        }
    }

    private suspend fun downloadToFile(
        url: String,
        dest: File,
        onProgress: (Long) -> Unit,
    ) = withContext(Dispatchers.IO) {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            requestMethod = "GET"
            instanceFollowRedirects = true
        }
        try {
            val code = connection.responseCode
            check(code in 200..299) { "Không tải được gói nội dung (HTTP $code)." }
            dest.parentFile?.mkdirs()
            var downloaded = 0L
            connection.inputStream.use { input ->
                FileOutputStream(dest).use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        onProgress(downloaded)
                    }
                }
            }
        } finally {
            connection.disconnect()
        }
    }

    /** Zip-slip-safe extraction into a staging dir, swapped into place atomically-ish. */
    private fun extractPack(zipFile: File, workDir: File) {
        val staging = File(workDir, "staging-${System.currentTimeMillis()}")
        staging.mkdirs()
        try {
            ZipInputStream(zipFile.inputStream().buffered()).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    val target = resolveZipEntryTarget(staging, entry.name)
                        ?: throw SecurityException("Entry không an toàn trong gói nội dung: ${entry.name}")
                    if (entry.isDirectory) {
                        target.mkdirs()
                    } else {
                        target.parentFile?.mkdirs()
                        target.outputStream().use { out -> zip.copyTo(out) }
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }
            val stagedWiki = File(staging, RemoteContentConfig.CONTENT_DIR_NAME)
            check(stagedWiki.resolve(RemoteContentConfig.SEED_FILE_NAME).isFile) {
                "Gói nội dung thiếu ${RemoteContentConfig.SEED_FILE_NAME}."
            }
            val destination = contentDir
            if (destination.exists()) destination.deleteRecursively()
            destination.parentFile?.mkdirs()
            if (!stagedWiki.renameTo(destination)) {
                stagedWiki.copyRecursively(destination, overwrite = true)
            }
        } finally {
            staging.deleteRecursively()
        }
    }

    private fun bundledSeedVersion(): Int? = try {
        context.assets.open("wiki/wiki_seed.json.gz").use { true }
        // Presence only: the importer reads/parses the bundled seed itself.
        1
    } catch (_: Exception) {
        null
    }

    private fun userMessage(e: Exception): String =
        if (hasDownloadedContent()) {
            "Không cập nhật được nội dung mới. Đang dùng bản offline hiện có."
        } else {
            "Cần kết nối mạng để tải gói nội dung lần đầu " +
                "(~${DEFAULT_PACK_MB} MB từ GitHub). " +
                "Kiểm tra mạng rồi thử lại. (${e.message ?: e.javaClass.simpleName})"
        }

    companion object {
        private const val CONNECT_TIMEOUT_MS = 15_000
        private const val READ_TIMEOUT_MS = 60_000
        private const val DEFAULT_PACK_MB = 77
    }
}
