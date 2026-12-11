package com.space.fandroid

import com.space.fandroid.data.remote.ContentHashing
import com.space.fandroid.data.remote.ContentManifest
import com.space.fandroid.data.remote.RemoteContentDecision
import com.space.fandroid.data.remote.resolveZipEntryTarget
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class RemoteContentTest {
    private val json = Json { ignoreUnknownKeys = true }

    private fun manifest(version: Int = 7) = ContentManifest(
        contentVersion = version,
        seedVersion = version,
        zipFileName = "self-study-content-v$version.zip",
        zipUrl = "https://github.com/noopenryu/self-study/releases/download/content-v$version/self-study-content-v$version.zip",
        zipSha256 = "a".repeat(64),
        zipSizeBytes = 80_689_461L,
        fileCount = 974,
    )

    @Test
    fun manifestParsesPublishedShape() {
        val parsed = json.decodeFromString<ContentManifest>(
            """{"contentVersion":7,"seedVersion":7,"zipFileName":"self-study-content-v7.zip",""" +
                """"zipUrl":"https://github.com/noopenryu/self-study/releases/download/content-v7/self-study-content-v7.zip",""" +
                """"zipSha256":"12e4b487fa672e2dc451ae6d484c4e32b6811e47e3d7e105456dd615c9551256",""" +
                """"zipSizeBytes":80689461,"fileCount":974,"builtAt":"2026-12-11T08:32:41.484Z"}""",
        )
        assertEquals(7, parsed.contentVersion)
        assertEquals(7, parsed.seedVersion)
        assertEquals(80689461L, parsed.zipSizeBytes)
        assertTrue(parsed.isValid)
    }

    @Test
    fun invalidManifestRejected() {
        assertFalse(manifest().copy(zipSha256 = "short").isValid)
        assertFalse(manifest().copy(zipUrl = "http://insecure/x.zip").isValid)
        assertFalse(manifest().copy(contentVersion = 0).isValid)
    }

    @Test
    fun needsDownloadOnFreshInstallAndOnNewerVersionOnly() {
        assertTrue(RemoteContentDecision.needsDownload(0, installedFilesPresent = false, manifest()))
        assertTrue(RemoteContentDecision.needsDownload(7, installedFilesPresent = false, manifest()))
        assertTrue(RemoteContentDecision.needsDownload(7, installedFilesPresent = true, manifest(version = 8)))
        assertFalse(RemoteContentDecision.needsDownload(7, installedFilesPresent = true, manifest()))
        assertFalse(RemoteContentDecision.needsDownload(8, installedFilesPresent = true, manifest()))
        assertFalse(
            RemoteContentDecision.needsDownload(
                0,
                installedFilesPresent = false,
                manifest().copy(zipSha256 = "bad"),
            ),
        )
    }

    @Test
    fun sha256KnownVector() {
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            ContentHashing.sha256Hex("abc".toByteArray()),
        )
    }

    @Test
    fun zipSlipEntriesRejected() {
        val base = Files.createTempDirectory("zip-test").toFile()
        try {
            assertNotNull(resolveZipEntryTarget(base, "wiki/articles/x.html"))
            assertNotNull(resolveZipEntryTarget(base, "wiki/media/a/b.png"))
            assertNull(resolveZipEntryTarget(base, "../evil.txt"))
            assertNull(resolveZipEntryTarget(base, "wiki/../../evil.txt"))
            assertNull(resolveZipEntryTarget(base, "/abs/path.txt"))
            assertNull(resolveZipEntryTarget(base, "wiki\\..\\..\\evil.txt"))
            assertNull(resolveZipEntryTarget(base, ""))
            val target = resolveZipEntryTarget(base, "wiki/articles/x.html")!!
            assertTrue(target.canonicalPath.startsWith(base.canonicalPath + File.separator))
        } finally {
            base.deleteRecursively()
        }
    }
}
