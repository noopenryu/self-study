package com.space.fandroid.ui.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.space.fandroid.data.db.ArticleEntity
import com.space.fandroid.data.db.ReadingStatus
import com.space.fandroid.data.db.TocHeading
import com.space.fandroid.data.preferences.ReaderFontFamily
import com.space.fandroid.data.preferences.ReaderSettings
import com.space.fandroid.data.preferences.ReaderTheme
import com.space.fandroid.data.repository.WikiRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

enum class NoteSaveState {
    Idle,
    Saving,
    Saved,
}

sealed interface InitialRestoreTarget {
    data object None : InitialRestoreTarget
    data class Heading(val headingId: String) : InitialRestoreTarget
    data class Ratio(val ratio: Float) : InitialRestoreTarget
}

data class ArticleReaderUiState(
    val isLoading: Boolean = true,
    val article: ArticleEntity? = null,
    val tocHeadings: List<TocHeading> = emptyList(),
    val isBookmarked: Boolean = false,
    val isMastered: Boolean = false,
    val savedScrollProgress: Float = 0f,
    val savedHeadingId: String? = null,
    val isProgressLoaded: Boolean = false,
    val hasNote: Boolean = false,
    val readerSettings: ReaderSettings = ReaderSettings(),
)

private sealed interface LoadMarker<out T> {
    data object Loading : LoadMarker<Nothing>
    data class Loaded<T>(val value: T) : LoadMarker<T>
}

class ArticleReaderViewModel(
    private val slug: String,
    private val initialAnchor: String?,
    private val repository: WikiRepository,
) : ViewModel() {

    private val json = Json { ignoreUnknownKeys = true }

    private val _activeHeadingId = MutableStateFlow<String?>(null)
    val activeHeadingId: StateFlow<String?> = _activeHeadingId.asStateFlow()

    private val _chromeVisible = MutableStateFlow(true)
    val chromeVisible: StateFlow<Boolean> = _chromeVisible.asStateFlow()

    private val _scrollProgress = MutableStateFlow(0f)
    val scrollProgress: StateFlow<Float> = _scrollProgress.asStateFlow()

    private val _noteDraft = MutableStateFlow("")
    val noteDraft: StateFlow<String> = _noteDraft.asStateFlow()

    private val _noteSavingState = MutableStateFlow(NoteSaveState.Idle)
    val noteSavingState: StateFlow<NoteSaveState> = _noteSavingState.asStateFlow()

    private var cachedTocSource: String? = null
    private var cachedTocHeadings: List<TocHeading> = emptyList()

    private var hasReceivedUserScroll = false
    private var hasEditedNote = false
    private var lastLoadedNoteContent: String? = null
    private var initialRestoreConsumed = false

    private var scrollPersistJob: Job? = null
    private var pendingScrollRatio: Float? = null
    private var pendingScrollHeadingId: String? = null

    private var noteSaveJob: Job? = null
    private var pendingNoteToFlush: String? = null

    val uiState: StateFlow<ArticleReaderUiState> = combine(
        repository.observeArticleBySlug(slug)
            .map<ArticleEntity?, LoadMarker<ArticleEntity?>> { LoadMarker.Loaded(it) },
        repository.observeProgress(slug)
            .map<com.space.fandroid.data.db.UserProgressEntity?, LoadMarker<com.space.fandroid.data.db.UserProgressEntity?>> {
                LoadMarker.Loaded(it)
            },
        repository.observeNote(slug),
        repository.readerSettings,
    ) { articleMarker, progressMarker, note, settings ->
        val article = (articleMarker as? LoadMarker.Loaded)?.value
        val progress = (progressMarker as? LoadMarker.Loaded)?.value
        val isLoading = articleMarker is LoadMarker.Loading

        val tocHeadings = if (article == null) {
            emptyList()
        } else {
            parseTocCached(article.tocJson)
        }

        if (!hasReceivedUserScroll && progress != null) {
            _scrollProgress.value = progress.scrollProgress.coerceIn(0f, 1f)
            if (_activeHeadingId.value == null && !progress.lastHeadingId.isNullOrBlank()) {
                _activeHeadingId.value = progress.lastHeadingId
            }
        }

        ArticleReaderUiState(
            isLoading = isLoading,
            article = article,
            tocHeadings = tocHeadings,
            isBookmarked = progress?.isBookmarked == true,
            isMastered = progress?.status == ReadingStatus.MASTERED,
            savedScrollProgress = progress?.scrollProgress ?: 0f,
            savedHeadingId = progress?.lastHeadingId,
            isProgressLoaded = progressMarker is LoadMarker.Loaded,
            hasNote = !note?.content.isNullOrBlank(),
            readerSettings = settings,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ArticleReaderUiState(),
    )

    init {
        viewModelScope.launch {
            repository.markOpened(slug)
        }
        viewModelScope.launch {
            repository.observeNote(slug).collect { note ->
                val incoming = note?.content.orEmpty()
                if (!hasEditedNote) {
                    _noteDraft.value = incoming
                    lastLoadedNoteContent = incoming
                    if (incoming.isNotBlank() && _noteSavingState.value == NoteSaveState.Idle) {
                        _noteSavingState.value = NoteSaveState.Saved
                    }
                }
            }
        }
    }

    fun consumeInitialRestoreTarget(state: ArticleReaderUiState): InitialRestoreTarget {
        if (initialRestoreConsumed) return InitialRestoreTarget.None
        if (state.article == null) return InitialRestoreTarget.None
        initialRestoreConsumed = true

        val anchor = initialAnchor?.trim()?.takeIf { it.isNotEmpty() }
        if (anchor != null) {
            return InitialRestoreTarget.Heading(anchor)
        }
        if (state.savedScrollProgress > INITIAL_RESTORE_RATIO_THRESHOLD) {
            return InitialRestoreTarget.Ratio(state.savedScrollProgress.coerceIn(0f, 1f))
        }
        return InitialRestoreTarget.None
    }

    fun toggleBookmark() {
        viewModelScope.launch {
            repository.toggleBookmark(slug)
        }
    }

    fun toggleMastered() {
        viewModelScope.launch {
            repository.toggleMastered(slug)
        }
    }

    fun onScrollReported(ratio: Float, scrollingDown: Boolean) {
        val clamped = ratio.coerceIn(0f, 1f)
        hasReceivedUserScroll = true
        _scrollProgress.value = clamped

        if (clamped <= 0.01f) {
            _chromeVisible.value = true
        } else if (scrollingDown) {
            _chromeVisible.value = false
        } else {
            _chromeVisible.value = true
        }

        pendingScrollRatio = clamped
        pendingScrollHeadingId = _activeHeadingId.value

        scrollPersistJob?.cancel()
        scrollPersistJob = viewModelScope.launch {
            delay(SCROLL_PERSIST_DEBOUNCE_MS)
            val ratioToSave = pendingScrollRatio ?: return@launch
            val headingToSave = pendingScrollHeadingId
            pendingScrollRatio = null
            repository.updateScrollProgress(
                slug = slug,
                scrollProgress = ratioToSave,
                lastHeadingId = headingToSave,
            )
        }
    }

    fun onActiveHeadingChanged(id: String) {
        val normalized = id.trim().takeIf { it.isNotEmpty() }
        _activeHeadingId.value = normalized
        if (pendingScrollRatio != null) {
            pendingScrollHeadingId = normalized
        }
    }

    fun toggleChrome() {
        _chromeVisible.value = !_chromeVisible.value
    }

    fun showChrome() {
        _chromeVisible.value = true
    }

    fun updateNoteDraft(text: String) {
        hasEditedNote = true
        _noteDraft.value = text
        _noteSavingState.value = NoteSaveState.Saving
        pendingNoteToFlush = text

        noteSaveJob?.cancel()
        noteSaveJob = viewModelScope.launch {
            delay(NOTE_AUTOSAVE_DEBOUNCE_MS)
            val contentToSave = pendingNoteToFlush ?: text
            pendingNoteToFlush = null
            repository.saveNote(slug, contentToSave)
            lastLoadedNoteContent = contentToSave
            _noteSavingState.value = if (contentToSave.isBlank()) {
                NoteSaveState.Idle
            } else {
                NoteSaveState.Saved
            }
        }
    }

    fun clearNote() {
        hasEditedNote = true
        noteSaveJob?.cancel()
        pendingNoteToFlush = null
        _noteDraft.value = ""
        _noteSavingState.value = NoteSaveState.Saving
        viewModelScope.launch {
            repository.deleteNote(slug)
            lastLoadedNoteContent = ""
            _noteSavingState.value = NoteSaveState.Idle
        }
    }

    fun updateTheme(theme: ReaderTheme) {
        viewModelScope.launch {
            repository.updateReaderTheme(theme)
        }
    }

    fun updateFontSize(fontSizeSp: Int) {
        viewModelScope.launch {
            repository.updateFontSizeSp(fontSizeSp)
        }
    }

    fun updateFontFamily(fontFamily: ReaderFontFamily) {
        viewModelScope.launch {
            repository.updateFontFamily(fontFamily)
        }
    }

    fun updateLineHeight(scale: Float) {
        viewModelScope.launch {
            repository.updateLineHeightScale(scale)
        }
    }

    fun flushPendingChanges() {
        scrollPersistJob?.cancel()
        scrollPersistJob = null
        noteSaveJob?.cancel()
        noteSaveJob = null

        val ratioToFlush = pendingScrollRatio
        val headingToFlush = pendingScrollHeadingId ?: _activeHeadingId.value
        val noteToFlush = pendingNoteToFlush
        pendingScrollRatio = null
        pendingScrollHeadingId = null
        pendingNoteToFlush = null

        if (ratioToFlush == null && noteToFlush == null) return

        viewModelScope.launch {
            withContext(NonCancellable) {
                if (ratioToFlush != null) {
                    runCatching {
                        repository.updateScrollProgress(
                            slug = slug,
                            scrollProgress = ratioToFlush,
                            lastHeadingId = headingToFlush,
                        )
                    }
                }
                if (noteToFlush != null) {
                    runCatching {
                        repository.saveNote(slug, noteToFlush)
                        lastLoadedNoteContent = noteToFlush
                        _noteSavingState.value = if (noteToFlush.isBlank()) {
                            NoteSaveState.Idle
                        } else {
                            NoteSaveState.Saved
                        }
                    }
                }
            }
        }
    }

    override fun onCleared() {
        val ratioToFlush = pendingScrollRatio
        val headingToFlush = pendingScrollHeadingId ?: _activeHeadingId.value
        val noteToFlush = pendingNoteToFlush
        pendingScrollRatio = null
        pendingNoteToFlush = null

        if (ratioToFlush != null || noteToFlush != null) {
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                if (ratioToFlush != null) {
                    runCatching {
                        repository.updateScrollProgress(
                            slug = slug,
                            scrollProgress = ratioToFlush,
                            lastHeadingId = headingToFlush,
                        )
                    }
                }
                if (noteToFlush != null) {
                    runCatching {
                        repository.saveNote(slug, noteToFlush)
                    }
                }
            }
        }
        super.onCleared()
    }

    private fun parseTocCached(rawJson: String): List<TocHeading> {
        if (rawJson == cachedTocSource) {
            return cachedTocHeadings
        }
        val parsed = if (rawJson.isBlank()) {
            emptyList()
        } else {
            runCatching { json.decodeFromString<List<TocHeading>>(rawJson) }
                .getOrDefault(emptyList())
        }
        cachedTocSource = rawJson
        cachedTocHeadings = parsed
        return parsed
    }

    companion object {
        private const val SCROLL_PERSIST_DEBOUNCE_MS = 600L
        private const val NOTE_AUTOSAVE_DEBOUNCE_MS = 400L
        private const val INITIAL_RESTORE_RATIO_THRESHOLD = 0.02f

        fun factory(
            slug: String,
            initialAnchor: String?,
            repository: WikiRepository,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ArticleReaderViewModel(
                    slug = slug,
                    initialAnchor = initialAnchor,
                    repository = repository,
                )
            }
        }
    }
}
