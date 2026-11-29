package com.space.fandroid.ui.screens.learn

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.space.fandroid.data.db.ArticleSummaryWithProgress
import com.space.fandroid.data.db.LatestReadArticle
import com.space.fandroid.data.db.OverallStudyStats
import com.space.fandroid.data.db.ReadingStatus
import com.space.fandroid.data.db.RoadmapItemWithProgress
import com.space.fandroid.data.db.SubjectWithStats
import com.space.fandroid.data.preferences.ReaderSettings
import com.space.fandroid.data.preferences.ReaderTheme
import com.space.fandroid.ui.components.DifficultyBadge
import com.space.fandroid.ui.components.EducationLevelBadge
import com.space.fandroid.ui.components.EmptyStateCard
import com.space.fandroid.ui.components.tactilePress
import com.space.fandroid.ui.components.topicIconForKey
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnScreen(
    viewModel: LearnViewModel,
    bottomPadding: PaddingValues,
    onOpenArticle: (slug: String, anchor: String?) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAppearanceDialog by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val mathLevels = remember {
        listOf(
            "" to "Tất cả cấp học",
            "thcs" to "THCS (6–9)",
            "thpt" to "THPT (10–12)",
            "university" to "Đại học",
        )
    }

    val historyRegions = remember {
        listOf(
            "" to "Tất cả",
            "vietnam" to "Việt Nam",
            "china" to "Nhà Thanh",
        )
    }

    val vietnamHistoryLevels = remember {
        listOf(
            "" to "Tất cả thời kỳ",
            "dinh" to "Nhà Đinh",
            "tien-le" to "Tiền Lê",
            "ly" to "Nhà Lý",
            "tran" to "Nhà Trần",
            "ho-minh" to "Hồ và thời Minh thuộc",
            "le-so" to "Lam Sơn và Lê sơ",
            "mac-trinh-nguyen" to "Mạc, Trịnh–Nguyễn",
            "tay-son" to "Tây Sơn",
            "nguyen" to "Nhà Nguyễn",
        )
    }

    val qingHistoryLevels = remember {
        listOf(
            "" to "Tất cả Nhà Thanh",
            "qing-khai-quoc" to "Khai quốc",
            "qing-thinh-the" to "Khang–Ung–Càn",
            "qing-the-che" to "Thể chế & Văn hóa",
            "qing-khung-hoang" to "Khủng hoảng",
            "qing-tu-cuong" to "Tự Cường & Duy Tân",
            "qing-sup-do" to "Tân chính & Tân Hợi",
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
        ),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = bottomPadding.calculateBottomPadding()),
            )
        },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Self-Study",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        uiState.activeSubject?.let { subject ->
                            Text(
                                text = subject.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showAppearanceDialog = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Palette,
                            contentDescription = "Giao diện ứng dụng",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { screenPadding ->
        if (!uiState.isLoaded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = screenPadding.calculateTopPadding()),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = screenPadding.calculateTopPadding() + 8.dp,
                end = 16.dp,
                bottom = bottomPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            uiState.latestReadArticle?.let { latestRead ->
                item(key = "latest_read_hero", contentType = "latest_read_hero") {
                    LatestReadHeroCard(
                        article = latestRead,
                        onContinue = { onOpenArticle(latestRead.slug, null) },
                        onDismiss = viewModel::dismissLatestRead,
                    )
                }
            }

            if (uiState.subjects.isNotEmpty()) {
                item(key = "subjects_header", contentType = "section_header") {
                    Text(
                        text = "Môn học",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                item(key = "subjects_row", contentType = "subjects_row") {
                    SubjectSwitcherRow(
                        subjects = uiState.subjects,
                        selectedSubjectId = uiState.selectedSubjectId,
                        onSelectSubject = { subject ->
                            if (subject.isAvailable) {
                                viewModel.selectSubject(subject.id)
                            } else {
                                coroutineScope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar(
                                        "Môn ${subject.name} đang được biên soạn và sẽ sớm ra mắt!",
                                    )
                                }
                            }
                        },
                    )
                }
            }

            item(key = "overview_card", contentType = "overview_card") {
                val subjectTitle = uiState.activeSubject?.name ?: "Học tập"
                StudyOverviewCard(
                    subjectName = subjectTitle,
                    stats = uiState.stats,
                )
            }

            if (uiState.continueReading.isNotEmpty()) {
                item(key = "continue_header", contentType = "section_header") {
                    Text(
                        text = if (uiState.latestReadArticle != null) {
                            "Đọc gần đây khác"
                        } else {
                            "Tiếp tục học"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }

                item(key = "continue_row", contentType = "continue_row") {
                    ContinueReadingRow(
                        articles = uiState.continueReading,
                        onOpenArticle = { slug -> onOpenArticle(slug, null) },
                    )
                }
            }

            item(key = "roadmap_header", contentType = "section_header") {
                val (roadmapTitle, roadmapSubtitle) = when (uiState.selectedSubjectId) {
                    "math" -> "Hành trình Toán học" to "Câu chuyện lịch sử & bản chất toán học từ THCS đến Đại học"
                    "history" -> when (uiState.selectedHistoryRegion) {
                        "vietnam" -> "Dòng chảy Lịch sử Việt Nam" to "Từ Nhà Đinh đến Cách mạng tháng Tám và Tuyên ngôn Độc lập (968–1945)"
                        "china" -> "Lịch sử Trung Quốc — Triều Đại Thanh" to "Từ Nỗ Nhĩ Cáp Xích dựng Hậu Kim đến Cách mạng Tân Hợi (1616–1912)"
                        else -> "Dòng chảy Lịch sử" to "Lịch sử Việt Nam (968–1945) & Lịch sử Trung Quốc dưới triều Đại Thanh (1616–1912)"
                    }
                    else -> "Lộ trình DSA" to "Học theo từng chặng từ cơ bản đến nâng cao"
                }
                Column(modifier = Modifier.padding(top = 6.dp)) {
                    Text(
                        text = roadmapTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = roadmapSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (uiState.selectedSubjectId == "math") {
                item(key = "math_level_filters", contentType = "level_filters") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        mathLevels.forEach { (levelCode, label) ->
                            FilterChip(
                                selected = uiState.selectedMathLevel == levelCode,
                                onClick = { viewModel.selectMathLevel(levelCode) },
                                label = { Text(label) },
                            )
                        }
                    }
                }
            } else if (uiState.selectedSubjectId == "history") {
                item(key = "history_region_filters", contentType = "region_filters") {
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        historyRegions.forEachIndexed { index, (regionCode, label) ->
                            SegmentedButton(
                                selected = uiState.selectedHistoryRegion == regionCode,
                                onClick = { viewModel.selectHistoryRegion(regionCode) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = historyRegions.size,
                                ),
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                            )
                        }
                    }
                }

                val activeEraLevels = when (uiState.selectedHistoryRegion) {
                    "vietnam" -> vietnamHistoryLevels
                    "china" -> qingHistoryLevels
                    else -> emptyList()
                }
                if (activeEraLevels.isNotEmpty()) {
                    item(key = "history_level_filters", contentType = "level_filters") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            activeEraLevels.forEach { (levelCode, label) ->
                                FilterChip(
                                    selected = uiState.selectedHistoryLevel == levelCode,
                                    onClick = { viewModel.selectHistoryLevel(levelCode) },
                                    label = { Text(label) },
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.roadmapSections.isEmpty()) {
                item(key = "roadmap_empty", contentType = "empty_state") {
                    EmptyStateCard(
                        icon = Icons.Outlined.AutoStories,
                        title = "Chưa có dữ liệu lộ trình",
                        subtitle = "Bạn có thể khám phá toàn bộ bài viết trong mục Chủ đề hoặc Tìm kiếm.",
                    )
                }
            } else {
                uiState.roadmapSections.forEachIndexed { index, group ->
                    val sectionId = group.section.id
                    val isExpanded = sectionId in uiState.expandedSectionIds

                    item(
                        key = "roadmap_section_$sectionId",
                        contentType = "roadmap_section",
                    ) {
                        RoadmapSectionHeaderCard(
                            stageNumber = index + 1,
                            group = group,
                            isExpanded = isExpanded,
                            onClick = { viewModel.toggleSection(sectionId) },
                        )
                    }

                    if (isExpanded) {
                        itemsIndexed(
                            items = group.items,
                            key = { _, item -> "roadmap_item_${item.sectionId}_${item.articleSlug}" },
                            contentType = { _, _ -> "roadmap_item" },
                        ) { itemIndex, item ->
                            RoadmapLessonRow(
                                orderNumber = itemIndex + 1,
                                item = item,
                                onClick = { onOpenArticle(item.articleSlug, null) },
                            )
                        }
                    }
                }
            }
        }
        }
    }

    if (showAppearanceDialog) {
        ThemeAppearanceDialog(
            settings = uiState.readerSettings,
            onSelectTheme = viewModel::updateTheme,
            onToggleDynamicColor = viewModel::updateUseDynamicColor,
            onDismiss = { showAppearanceDialog = false },
        )
    }
}

@Composable
private fun LatestReadHeroCard(
    article: LatestReadArticle,
    onContinue: () -> Unit,
    onDismiss: () -> Unit,
) {
    val cardInteractionSource = remember { MutableInteractionSource() }
    val buttonInteractionSource = remember { MutableInteractionSource() }
    val dismissInteractionSource = remember { MutableInteractionSource() }
    val haptics = LocalHapticFeedback.current

    val accentColor = remember(article.subjectAccentColorHex) {
        runCatching { Color(android.graphics.Color.parseColor(article.subjectAccentColorHex)) }
            .getOrElse { Color(0xFF2B59C3) }
    }
    val progress = article.scrollProgress.coerceIn(0f, 1f)
    val isMastered = article.status == ReadingStatus.MASTERED
    val relativeTime = remember(article.lastOpenedAt) {
        formatRelativeLastRead(article.lastOpenedAt)
    }

    val statusSummary = when {
        isMastered -> "Đã nắm vững • $relativeTime"
        progress > 0.02f -> {
            val percent = (progress * 100f).roundToInt().coerceIn(1, 100)
            val remainingMin = ((1f - progress) * article.readingMinutes)
                .roundToInt()
                .coerceAtLeast(1)
            "Đã đọc $percent% • Còn ~$remainingMin phút • $relativeTime"
        }
        else -> "Mới mở • ${article.readingMinutes} phút đọc • $relativeTime"
    }

    val indicatorProgress = when {
        isMastered -> 1f
        progress > 0.02f -> progress
        else -> 0.04f
    }

    val shape = RoundedCornerShape(20.dp)

    ElevatedCard(
        onClick = onContinue,
        modifier = Modifier
            .fillMaxWidth()
            .tactilePress(interactionSource = cardInteractionSource)
            .border(
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
                shape = shape,
            ),
        interactionSource = cardInteractionSource,
        shape = shape,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 10.dp, end = 6.dp, bottom = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = accentColor.copy(alpha = 0.14f),
                        contentColor = accentColor,
                    ) {
                        Icon(
                            imageVector = topicIconForKey(article.subjectIconKey),
                            contentDescription = null,
                            modifier = Modifier
                                .padding(6.dp)
                                .size(16.dp),
                        )
                    }

                    Text(
                        text = "Đọc gần nhất",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        softWrap = false,
                    )

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = accentColor.copy(alpha = 0.12f),
                        contentColor = accentColor,
                    ) {
                        Text(
                            text = article.subjectName,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }

                    if (article.categoryName.isNotBlank()) {
                        Surface(
                            modifier = Modifier.weight(1f, fill = false),
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ) {
                            Text(
                                text = article.categoryName,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDismiss()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .tactilePress(interactionSource = dismissInteractionSource),
                    interactionSource = dismissInteractionSource,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Ẩn mục đọc gần nhất",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 10.dp),
            ) {
                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (isMastered) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(15.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    Text(
                        text = statusSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isMastered) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { indicatorProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = if (isMastered) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    strokeCap = StrokeCap.Round,
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    FilledTonalButton(
                        onClick = onContinue,
                        modifier = Modifier.tactilePress(interactionSource = buttonInteractionSource),
                        interactionSource = buttonInteractionSource,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = if (isMastered) "Đọc lại" else "Đọc tiếp",
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

internal fun formatRelativeLastRead(
    lastOpenedAtMillis: Long,
    nowMillis: Long = System.currentTimeMillis(),
): String {
    val diff = nowMillis - lastOpenedAtMillis
    return when {
        diff <= 0L || diff < 60_000L -> "Vừa xong"
        diff < 3_600_000L -> "${diff / 60_000L} phút trước"
        diff < 86_400_000L -> "${diff / 3_600_000L} giờ trước"
        diff < 172_800_000L -> "Hôm qua"
        diff < 604_800_000L -> "${diff / 86_400_000L} ngày trước"
        else -> SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("vi-VN"))
            .format(Date(lastOpenedAtMillis))
    }
}

@Composable
private fun SubjectSwitcherRow(
    subjects: List<SubjectWithStats>,
    selectedSubjectId: String,
    onSelectSubject: (SubjectWithStats) -> Unit,
) {
    val rowState = rememberLazyListState()
    val snapFlingBehavior = rememberSnapFlingBehavior(lazyListState = rowState)

    LazyRow(
        state = rowState,
        flingBehavior = snapFlingBehavior,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        items(
            items = subjects,
            key = { it.id },
            contentType = { "subject_card" },
        ) { subject ->
            val isSelected = subject.id == selectedSubjectId
            SubjectCard(
                subject = subject,
                isSelected = isSelected,
                onClick = { onSelectSubject(subject) },
            )
        }
    }
}

@Composable
private fun SubjectCard(
    subject: SubjectWithStats,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val accentColor = remember(subject.accentColorHex) {
        runCatching { Color(android.graphics.Color.parseColor(subject.accentColorHex)) }
            .getOrElse { Color(0xFF2B59C3) }
    }

    OutlinedCard(
        onClick = onClick,
        modifier = Modifier
            .width(236.dp)
            .tactilePress(interactionSource = interactionSource),
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
            } else if (!subject.isAvailable) {
                MaterialTheme.colorScheme.surfaceContainerLow
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accentColor.copy(alpha = if (subject.isAvailable) 0.14f else 0.08f),
                    contentColor = if (subject.isAvailable) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                ) {
                    Icon(
                        imageVector = topicIconForKey(subject.iconKey),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp),
                    )
                }

                if (!subject.isAvailable) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    ) {
                        Text(
                            text = "Sắp ra mắt",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                } else {
                    Text(
                        text = "${subject.masteredCount}/${subject.articleCount} bài",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = subject.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (subject.isAvailable) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = subject.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun StudyOverviewCard(
    subjectName: String,
    stats: OverallStudyStats,
) {
    val total = stats.totalArticles.coerceAtLeast(1)
    val masteryRatio = (stats.masteredCount.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    val masteryPercent = (masteryRatio * 100f).roundToInt()

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(72.dp),
                ) {
                    CircularProgressIndicator(
                        progress = { masteryRatio },
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.secondary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        strokeWidth = 7.dp,
                        strokeCap = StrokeCap.Round,
                    )
                    Text(
                        text = "$masteryPercent%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tổng quan $subjectName",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${stats.masteredCount} / ${stats.totalArticles} bài đã nắm vững",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { masteryRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = MaterialTheme.colorScheme.secondary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        strokeCap = StrokeCap.Round,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OverviewStatPill(
                    icon = Icons.Outlined.AutoStories,
                    value = stats.readingCount,
                    label = "Đang học",
                    modifier = Modifier.weight(1f),
                )
                OverviewStatPill(
                    icon = Icons.Outlined.BookmarkBorder,
                    value = stats.bookmarkedCount,
                    label = "Đánh dấu",
                    modifier = Modifier.weight(1f),
                )
                OverviewStatPill(
                    icon = Icons.Outlined.EditNote,
                    value = stats.notesCount,
                    label = "Ghi chú",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun OverviewStatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: Int,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ContinueReadingRow(
    articles: List<ArticleSummaryWithProgress>,
    onOpenArticle: (String) -> Unit,
) {
    val rowState = rememberLazyListState()
    val snapFlingBehavior = rememberSnapFlingBehavior(lazyListState = rowState)

    LazyRow(
        state = rowState,
        flingBehavior = snapFlingBehavior,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        items(
            items = articles,
            key = { it.slug },
            contentType = { "continue_card" },
        ) { article ->
            ContinueReadingCard(
                article = article,
                onClick = { onOpenArticle(article.slug) },
            )
        }
    }
}

@Composable
private fun ContinueReadingCard(
    article: ArticleSummaryWithProgress,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val progress = article.scrollProgress.coerceIn(0f, 1f)
    val percent = (progress * 100f).roundToInt()

    ElevatedCard(
        onClick = onClick,
        modifier = Modifier
            .width(248.dp)
            .tactilePress(interactionSource = interactionSource),
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ) {
                    Text(
                        text = article.categoryName,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
                Text(
                    text = if (progress > 0.02f) "$percent%" else "Mới mở",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = article.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { if (progress > 0.02f) progress else 0.05f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                strokeCap = StrokeCap.Round,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = "${article.readingMinutes} phút đọc",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun RoadmapSectionHeaderCard(
    stageNumber: Int,
    group: RoadmapSectionUi,
    isExpanded: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val progress = if (group.totalCount > 0) {
        group.doneCount.toFloat() / group.totalCount.toFloat()
    } else {
        0f
    }
    val isCompleted = group.totalCount > 0 && group.doneCount >= group.totalCount

    OutlinedCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .tactilePress(interactionSource = interactionSource),
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isExpanded) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (isExpanded) {
                MaterialTheme.colorScheme.surfaceContainerLow
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isCompleted) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    contentColor = if (isCompleted) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    },
                    modifier = Modifier.size(34.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = stageNumber.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = group.section.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (group.section.subtitle.isNotBlank()) {
                        Text(
                            text = group.section.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isCompleted) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                ) {
                    Text(
                        text = "${group.doneCount}/${group.totalCount}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isCompleted) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Thu gọn" else "Mở rộng",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = if (isCompleted) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.primary
                },
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                strokeCap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun RoadmapLessonRow(
    orderNumber: Int,
    item: RoadmapItemWithProgress,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val (statusIcon, statusTint, statusDesc) = when (item.status) {
        ReadingStatus.MASTERED -> Triple(
            Icons.Rounded.CheckCircle,
            MaterialTheme.colorScheme.secondary,
            "Đã nắm vững",
        )
        ReadingStatus.READING -> Triple(
            Icons.Rounded.PlayCircleOutline,
            MaterialTheme.colorScheme.primary,
            "Đang học",
        )
        ReadingStatus.UNREAD -> Triple(
            Icons.Outlined.RadioButtonUnchecked,
            MaterialTheme.colorScheme.outline,
            "Chưa học",
        )
    }

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp)
            .tactilePress(interactionSource = interactionSource),
        interactionSource = interactionSource,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = statusIcon,
                contentDescription = statusDesc,
                tint = statusTint,
                modifier = Modifier.size(22.dp),
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$orderNumber. ${item.title}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val historicalMeta = listOf(item.era, item.mathematician)
                    .filter { it.isNotBlank() }
                    .joinToString(" • ")
                if (historicalMeta.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = historicalMeta,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (item.level.isNotBlank()) {
                        EducationLevelBadge(level = item.level)
                    }
                    DifficultyBadge(difficulty = item.difficulty)
                    Text(
                        text = "${item.readingMinutes} phút",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (item.status == ReadingStatus.READING && item.scrollProgress > 0.02f) {
                        val percent = (item.scrollProgress * 100f).roundToInt()
                        Text(
                            text = "• $percent%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeAppearanceDialog(
    settings: ReaderSettings,
    onSelectTheme: (ReaderTheme) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val themeOptions = remember {
        listOf(
            ReaderTheme.SYSTEM to "Theo hệ thống",
            ReaderTheme.LIGHT to "Sáng (Ban ngày)",
            ReaderTheme.SEPIA to "Giấy ngà (Sepia)",
            ReaderTheme.DARK to "Tối (Graphite)",
            ReaderTheme.AMOLED to "Đen thuần (AMOLED)",
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Giao diện học tập",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                themeOptions.forEach { (theme, label) ->
                    val selected = settings.theme == theme
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = selected,
                                onClick = { onSelectTheme(theme) },
                                role = Role.RadioButton,
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = selected,
                            onClick = null,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Màu động Material You",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = "Áp dụng cho Sáng / Tối / Hệ thống",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = settings.useDynamicColor,
                            onCheckedChange = onToggleDynamicColor,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng")
            }
        },
    )
}
