package com.space.fandroid.ui.reader

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.TextFormat
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.space.fandroid.data.preferences.ReaderTheme
import com.space.fandroid.data.repository.WikiRepository
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class ReaderSheetType {
    TOC,
    NOTES,
    APPEARANCE,
}

private data class LightboxImageState(
    val assetUrl: String,
    val altText: String,
)

@Composable
fun ArticleReaderScreen(
    slug: String,
    initialAnchor: String? = null,
    repository: WikiRepository,
    onNavigateBack: () -> Unit,
    onOpenArticle: (slug: String, anchor: String?) -> Unit,
) {
    val viewModel: ArticleReaderViewModel = viewModel(
        key = "reader:$slug",
        factory = ArticleReaderViewModel.factory(
            slug = slug,
            initialAnchor = initialAnchor,
            repository = repository,
        ),
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activeHeadingId by viewModel.activeHeadingId.collectAsStateWithLifecycle()
    val chromeVisible by viewModel.chromeVisible.collectAsStateWithLifecycle()
    val scrollProgress by viewModel.scrollProgress.collectAsStateWithLifecycle()
    val noteDraft by viewModel.noteDraft.collectAsStateWithLifecycle()
    val noteSavingState by viewModel.noteSavingState.collectAsStateWithLifecycle()

    val isSystemDark = isSystemInDarkTheme()
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val webViewController = rememberWebViewReaderController()

    var activeSheet by remember { mutableStateOf<ReaderSheetType?>(null) }
    var lightboxImage by remember { mutableStateOf<LightboxImageState?>(null) }

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        viewModel.flushPendingChanges()
    }

    BackHandler {
        when {
            lightboxImage != null -> lightboxImage = null
            activeSheet != null -> activeSheet = null
            else -> onNavigateBack()
        }
    }

    val statusBarTopDp = WindowInsets.statusBars.asPaddingValues()
        .calculateTopPadding().value.roundToInt()
    val navBarBottomDp = WindowInsets.navigationBars.asPaddingValues()
        .calculateBottomPadding().value.roundToInt()
    val layoutDirection = LocalLayoutDirection.current
    val safeDrawingPadding = WindowInsets.safeDrawing.asPaddingValues()
    val safeLeftDp = safeDrawingPadding.calculateLeftPadding(layoutDirection).value.roundToInt()
    val safeRightDp = safeDrawingPadding.calculateRightPadding(layoutDirection).value.roundToInt()

    val cssTopPaddingDp = statusBarTopDp + 58
    val cssBottomPaddingDp = navBarBottomDp + 72

    val readerSurfaceColors = remember(uiState.readerSettings.theme, isSystemDark) {
        readerChromeColors(uiState.readerSettings.theme, isSystemDark)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(readerSurfaceColors.background),
    ) {
        val article = uiState.article
        when {
            uiState.isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                )
            }

            article == null -> {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Không tìm thấy bài viết",
                        style = MaterialTheme.typography.titleMedium,
                        color = readerSurfaceColors.onSurface,
                    )
                    Text(
                        text = slug,
                        style = MaterialTheme.typography.bodySmall,
                        color = readerSurfaceColors.onSurfaceMuted,
                    )
                    FilledTonalButton(onClick = onNavigateBack) {
                        Text("Quay lại")
                    }
                }
            }

            else -> {
                OfflineWikiWebView(
                    slug = slug,
                    htmlAssetPath = article.htmlAssetPath,
                    readerSettings = uiState.readerSettings,
                    isSystemDark = isSystemDark,
                    topPaddingDp = cssTopPaddingDp,
                    bottomPaddingDp = cssBottomPaddingDp,
                    leftPaddingDp = safeLeftDp,
                    rightPaddingDp = safeRightDp,
                    controller = webViewController,
                    resolveInitialRestore = { viewModel.consumeInitialRestoreTarget(uiState) },
                    onScrollProgress = viewModel::onScrollReported,
                    onActiveHeading = viewModel::onActiveHeadingChanged,
                    onOpenImage = { assetUrl, alt ->
                        lightboxImage = LightboxImageState(assetUrl = assetUrl, altText = alt)
                    },
                    onContentTap = viewModel::toggleChrome,
                    onCodeCopied = {
                        coroutineScope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar("Đã sao chép mã nguồn")
                        }
                    },
                    onOpenInternalArticle = onOpenArticle,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        // Crisp 2dp edge-to-edge reading progress indicator below status bar
        LinearProgressIndicator(
            progress = { scrollProgress.coerceIn(0f, 1f) },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .height(2.dp),
            trackColor = readerSurfaceColors.onSurface.copy(alpha = 0.08f),
        )

        // Top Reader Bar
        AnimatedVisibility(
            visible = chromeVisible,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Surface(
                color = readerSurfaceColors.chromeSurface.copy(alpha = 0.94f),
                contentColor = readerSurfaceColors.onSurface,
                tonalElevation = 2.dp,
                shadowElevation = 2.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Quay lại",
                        )
                    }

                    Text(
                        text = article?.title ?: "",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp),
                    )

                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.toggleBookmark()
                        },
                        enabled = article != null,
                    ) {
                        Icon(
                            imageVector = if (uiState.isBookmarked) {
                                Icons.Rounded.Bookmark
                            } else {
                                Icons.Rounded.BookmarkBorder
                            },
                            contentDescription = if (uiState.isBookmarked) {
                                "Bỏ đánh dấu"
                            } else {
                                "Đánh dấu bài viết"
                            },
                            tint = if (uiState.isBookmarked) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                readerSurfaceColors.onSurface
                            },
                        )
                    }

                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.toggleMastered()
                        },
                        enabled = article != null,
                    ) {
                        Icon(
                            imageVector = if (uiState.isMastered) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Outlined.CheckCircle
                            },
                            contentDescription = if (uiState.isMastered) {
                                "Đã hoàn thành"
                            } else {
                                "Đánh dấu đã hiểu"
                            },
                            tint = if (uiState.isMastered) {
                                Color(0xFF16A34A)
                            } else {
                                readerSurfaceColors.onSurface
                            },
                        )
                    }
                }
            }
        }

        // Floating Bottom Action Pill
        AnimatedVisibility(
            visible = chromeVisible && article != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .padding(bottom = 14.dp, start = 16.dp, end = 16.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = readerSurfaceColors.chromeSurface.copy(alpha = 0.96f),
                contentColor = readerSurfaceColors.onSurface,
                tonalElevation = 4.dp,
                shadowElevation = 6.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BottomPillAction(
                        icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
                        label = "Mục lục",
                        showBadge = false,
                        onClick = { activeSheet = ReaderSheetType.TOC },
                    )
                    BottomPillAction(
                        icon = Icons.Rounded.EditNote,
                        label = "Ghi chú",
                        showBadge = uiState.hasNote || noteDraft.isNotBlank(),
                        onClick = { activeSheet = ReaderSheetType.NOTES },
                    )
                    BottomPillAction(
                        icon = Icons.Rounded.TextFormat,
                        label = "Giao diện",
                        showBadge = false,
                        onClick = { activeSheet = ReaderSheetType.APPEARANCE },
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (chromeVisible) 80.dp else 16.dp),
        )
    }

    when (activeSheet) {
        ReaderSheetType.TOC -> {
            TocBottomSheet(
                headings = uiState.tocHeadings,
                activeHeadingId = activeHeadingId,
                onSelectHeading = { headingId ->
                    viewModel.onActiveHeadingChanged(headingId)
                    webViewController.scrollToHeading(headingId)
                },
                onDismiss = { activeSheet = null },
            )
        }

        ReaderSheetType.NOTES -> {
            NotesBottomSheet(
                noteDraft = noteDraft,
                savingState = noteSavingState,
                onNoteDraftChange = viewModel::updateNoteDraft,
                onClearNote = viewModel::clearNote,
                onDismiss = { activeSheet = null },
            )
        }

        ReaderSheetType.APPEARANCE -> {
            AppearanceBottomSheet(
                settings = uiState.readerSettings,
                onThemeSelected = viewModel::updateTheme,
                onFontSizeChange = viewModel::updateFontSize,
                onFontFamilySelected = viewModel::updateFontFamily,
                onLineHeightChange = viewModel::updateLineHeight,
                onDismiss = { activeSheet = null },
            )
        }

        null -> Unit
    }

    lightboxImage?.let { image ->
        ZoomableImageLightbox(
            assetUrl = image.assetUrl,
            altText = image.altText,
            onDismiss = { lightboxImage = null },
        )
    }
}

@Composable
private fun BottomPillAction(
    icon: ImageVector,
    label: String,
    showBadge: Boolean,
    onClick: () -> Unit,
) {
    TextButton(onClick = onClick) {
        Box {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            if (showBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                )
            }
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
        )
    }
}

private data class ReaderChromeColors(
    val background: Color,
    val chromeSurface: Color,
    val onSurface: Color,
    val onSurfaceMuted: Color,
)

private fun readerChromeColors(theme: ReaderTheme, isSystemDark: Boolean): ReaderChromeColors {
    return when (resolveReaderThemeName(theme, isSystemDark)) {
        "sepia" -> ReaderChromeColors(
            background = Color(0xFFF4ECD8),
            chromeSurface = Color(0xFFECE2CA),
            onSurface = Color(0xFF3B2E1E),
            onSurfaceMuted = Color(0xFF6E5C44),
        )
        "dark" -> ReaderChromeColors(
            background = Color(0xFF11161F),
            chromeSurface = Color(0xFF18202C),
            onSurface = Color(0xFFE6EDF3),
            onSurfaceMuted = Color(0xFF98A6B8),
        )
        "amoled" -> ReaderChromeColors(
            background = Color(0xFF000000),
            chromeSurface = Color(0xFF0B0D11),
            onSurface = Color(0xFFEDEDF0),
            onSurfaceMuted = Color(0xFF949CA8),
        )
        else -> ReaderChromeColors(
            background = Color(0xFFFFFFFF),
            chromeSurface = Color(0xFFF6F8FA),
            onSurface = Color(0xFF1A202C),
            onSurfaceMuted = Color(0xFF5A6577),
        )
    }
}
