package com.space.fandroid.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.readerDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "reader_preferences",
)

enum class ReaderTheme {
    SYSTEM,
    LIGHT,
    SEPIA,
    DARK,
    AMOLED,
}

enum class ReaderFontFamily {
    SANS,
    SERIF,
}

data class ReaderSettings(
    val theme: ReaderTheme = ReaderTheme.SYSTEM,
    val fontSizeSp: Int = 16,
    val fontFamily: ReaderFontFamily = ReaderFontFamily.SANS,
    val lineHeightScale: Float = 1.6f,
    val useDynamicColor: Boolean = true,
)

class ReaderPreferencesRepository(
    private val context: Context,
    private val json: Json = Json { ignoreUnknownKeys = true },
) {
    private object Keys {
        val THEME = stringPreferencesKey("reader_theme")
        val FONT_SIZE_SP = intPreferencesKey("reader_font_size_sp")
        val FONT_FAMILY = stringPreferencesKey("reader_font_family")
        val LINE_HEIGHT_SCALE = floatPreferencesKey("reader_line_height_scale")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val RECENT_SEARCHES = stringPreferencesKey("recent_searches_json")
        val SEEDED_VERSION = intPreferencesKey("seeded_version")
        val REMOTE_CONTENT_VERSION = intPreferencesKey("remote_content_version")
        val SELECTED_SUBJECT_ID = stringPreferencesKey("selected_subject_id")
        val DISMISSED_LATEST_READ_AT = longPreferencesKey("dismissed_latest_read_at")
    }

    val settingsFlow: Flow<ReaderSettings> = context.readerDataStore.data.map { prefs ->
        prefs.toReaderSettings()
    }

    val recentSearchesFlow: Flow<List<String>> = context.readerDataStore.data.map { prefs ->
        decodeRecentSearches(prefs[Keys.RECENT_SEARCHES])
    }

    val seededVersionFlow: Flow<Int> = context.readerDataStore.data.map { prefs ->
        prefs[Keys.SEEDED_VERSION] ?: 0
    }

    val selectedSubjectIdFlow: Flow<String> = context.readerDataStore.data.map { prefs ->
        prefs[Keys.SELECTED_SUBJECT_ID]?.takeIf { it.isNotBlank() } ?: DEFAULT_SUBJECT_ID
    }

    val dismissedLatestReadAtFlow: Flow<Long> = context.readerDataStore.data.map { prefs ->
        prefs[Keys.DISMISSED_LATEST_READ_AT] ?: 0L
    }

    suspend fun updateSelectedSubjectId(subjectId: String) {
        val normalized = subjectId.trim().ifBlank { DEFAULT_SUBJECT_ID }
        context.readerDataStore.edit { prefs ->
            prefs[Keys.SELECTED_SUBJECT_ID] = normalized
        }
    }

    suspend fun updateDismissedLatestReadAt(timestamp: Long) {
        context.readerDataStore.edit { prefs ->
            prefs[Keys.DISMISSED_LATEST_READ_AT] = timestamp.coerceAtLeast(0L)
        }
    }

    suspend fun clearDismissedLatestReadAt() {
        context.readerDataStore.edit { prefs ->
            prefs.remove(Keys.DISMISSED_LATEST_READ_AT)
        }
    }

    suspend fun getSeededVersion(): Int {
        return context.readerDataStore.data.first()[Keys.SEEDED_VERSION] ?: 0
    }

    suspend fun setSeededVersion(version: Int) {
        context.readerDataStore.edit { prefs ->
            prefs[Keys.SEEDED_VERSION] = version
        }
    }

    suspend fun getRemoteContentVersion(): Int {
        return context.readerDataStore.data.first()[Keys.REMOTE_CONTENT_VERSION] ?: 0
    }

    suspend fun setRemoteContentVersion(version: Int) {
        context.readerDataStore.edit { prefs ->
            prefs[Keys.REMOTE_CONTENT_VERSION] = version
        }
    }

    suspend fun updateTheme(theme: ReaderTheme) {
        context.readerDataStore.edit { prefs ->
            prefs[Keys.THEME] = theme.name
        }
    }

    suspend fun updateFontSizeSp(fontSizeSp: Int) {
        context.readerDataStore.edit { prefs ->
            prefs[Keys.FONT_SIZE_SP] = fontSizeSp.coerceIn(12, 26)
        }
    }

    suspend fun updateFontFamily(fontFamily: ReaderFontFamily) {
        context.readerDataStore.edit { prefs ->
            prefs[Keys.FONT_FAMILY] = fontFamily.name
        }
    }

    suspend fun updateLineHeightScale(scale: Float) {
        context.readerDataStore.edit { prefs ->
            prefs[Keys.LINE_HEIGHT_SCALE] = scale.coerceIn(1.2f, 2.2f)
        }
    }

    suspend fun updateUseDynamicColor(enabled: Boolean) {
        context.readerDataStore.edit { prefs ->
            prefs[Keys.USE_DYNAMIC_COLOR] = enabled
        }
    }

    suspend fun updateSettings(transform: (ReaderSettings) -> ReaderSettings) {
        context.readerDataStore.edit { prefs ->
            val updated = transform(prefs.toReaderSettings())
            prefs[Keys.THEME] = updated.theme.name
            prefs[Keys.FONT_SIZE_SP] = updated.fontSizeSp.coerceIn(12, 26)
            prefs[Keys.FONT_FAMILY] = updated.fontFamily.name
            prefs[Keys.LINE_HEIGHT_SCALE] = updated.lineHeightScale.coerceIn(1.2f, 2.2f)
            prefs[Keys.USE_DYNAMIC_COLOR] = updated.useDynamicColor
        }
    }

    suspend fun addRecentSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        context.readerDataStore.edit { prefs ->
            val current = decodeRecentSearches(prefs[Keys.RECENT_SEARCHES])
            val updated = (listOf(trimmed) + current.filterNot { it.equals(trimmed, ignoreCase = true) })
                .take(MAX_RECENT_SEARCHES)
            prefs[Keys.RECENT_SEARCHES] = json.encodeToString(updated)
        }
    }

    suspend fun removeRecentSearch(query: String) {
        context.readerDataStore.edit { prefs ->
            val current = decodeRecentSearches(prefs[Keys.RECENT_SEARCHES])
            val updated = current.filterNot { it == query }
            prefs[Keys.RECENT_SEARCHES] = json.encodeToString(updated)
        }
    }

    suspend fun clearRecentSearches() {
        context.readerDataStore.edit { prefs ->
            prefs.remove(Keys.RECENT_SEARCHES)
        }
    }

    private fun Preferences.toReaderSettings(): ReaderSettings {
        val theme = this[Keys.THEME]
            ?.let { raw -> runCatching { ReaderTheme.valueOf(raw) }.getOrNull() }
            ?: ReaderTheme.SYSTEM
        val fontFamily = this[Keys.FONT_FAMILY]
            ?.let { raw -> runCatching { ReaderFontFamily.valueOf(raw) }.getOrNull() }
            ?: ReaderFontFamily.SANS
        return ReaderSettings(
            theme = theme,
            fontSizeSp = (this[Keys.FONT_SIZE_SP] ?: 16).coerceIn(12, 26),
            fontFamily = fontFamily,
            lineHeightScale = (this[Keys.LINE_HEIGHT_SCALE] ?: 1.6f).coerceIn(1.2f, 2.2f),
            useDynamicColor = this[Keys.USE_DYNAMIC_COLOR] ?: true,
        )
    }

    private fun decodeRecentSearches(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching { json.decodeFromString<List<String>>(raw) }
            .getOrDefault(emptyList())
    }

    companion object {
        private const val MAX_RECENT_SEARCHES = 12
        const val DEFAULT_SUBJECT_ID = "math"
    }
}
