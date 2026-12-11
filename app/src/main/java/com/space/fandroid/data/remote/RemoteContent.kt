package com.space.fandroid.data.remote

import com.space.fandroid.BuildConfig
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.io.File
import java.security.MessageDigest

/**
 * Content pack hosted as a GitHub Release asset (see
 * tools/wiki-builder/publish-content.mjs). The manifest is always fetched
 * from the latest `content-v<N>` release; the zip URL inside it is pinned,
 * sized, and sha256-verified before extraction.
 */
object RemoteContentConfig {
    val manifestUrl: String = BuildConfig.CONTENT_MANIFEST_URL
        .ifBlank { DEFAULT_MANIFEST_URL }

    const val DEFAULT_MANIFEST_URL =
        "https://github.com/noopenryu/self-study/releases/latest/download/content-manifest.json"

    /** Directory (under filesDir) holding the extracted `wiki/` tree. */
    const val CONTENT_DIR_NAME = "wiki"

    /** Seed file, relative to CONTENT_DIR_NAME, that proves a pack is usable. */
    const val SEED_FILE_NAME = "wiki_seed.json.gz"
}

@Serializable
data class ContentManifest(
    val contentVersion: Int,
    val seedVersion: Int = contentVersion,
    val zipFileName: String,
    val zipUrl: String,
    val zipSha256: String,
    val zipSizeBytes: Long,
    val fileCount: Int = 0,
    @SerialName("builtAt") val builtAt: String = "",
) {
    val isValid: Boolean
        get() = contentVersion > 0 &&
            zipUrl.startsWith("https://") &&
            zipSha256.length == 64 &&
            zipSizeBytes > 0
}

/** Pure update decision, unit-testable without Android. */
object RemoteContentDecision {
    fun needsDownload(
        installedVersion: Int,
        installedFilesPresent: Boolean,
        manifest: ContentManifest,
    ): Boolean {
        if (!manifest.isValid) return false
        if (!installedFilesPresent) return true
        return manifest.contentVersion > installedVersion
    }
}

object ContentHashing {
    fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    fun sha256Hex(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}

/**
 * Resolves a zip entry to a target under [baseDir], or null when the entry
 * would escape it (zip-slip) — e.g. `../evil`, absolute paths, backslashes.
 */
fun resolveZipEntryTarget(baseDir: File, entryName: String): File? {
    if (entryName.isBlank()) return null
    val normalized = entryName.replace('\\', '/')
    if (normalized.startsWith("/") || normalized.contains("://")) return null
    val parts = normalized.split('/').filter { it.isNotEmpty() && it != "." }
    if (parts.isEmpty() || parts.any { it == ".." }) return null
    val base = baseDir.canonicalFile
    val target = File(base, parts.joinToString("/")).canonicalFile
    val basePath = base.path + File.separator
    return if (target.path == base.path || target.path.startsWith(basePath)) target else null
}

sealed interface RemoteContentState {
    data object Unknown : RemoteContentState

    data class Downloading(
        val bytesDownloaded: Long = 0L,
        val totalBytes: Long = -1L,
        val contentVersion: Int = 0,
    ) : RemoteContentState {
        val progress: Float?
            get() = if (totalBytes > 0) (bytesDownloaded.toFloat() / totalBytes).coerceIn(0f, 1f) else null
    }

    data object Verifying : RemoteContentState
    data object Extracting : RemoteContentState
    data class Ready(val version: Int) : RemoteContentState
    data class Error(val message: String) : RemoteContentState
}
