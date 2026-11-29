package com.space.fandroid.ui.screens.saved

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.space.fandroid.data.db.StudyNoteWithArticle
import com.space.fandroid.ui.components.ArticleListCard
import com.space.fandroid.ui.components.EmptyStateCard
import com.space.fandroid.ui.components.tactilePress
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedScreen(
    viewModel: SavedViewModel,
    bottomPadding: PaddingValues,
    onOpenArticle: (slug: String, anchor: String?) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val dateFormatter = remember {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("vi-VN"))
    }
    val tabs = remember { SavedTab.entries }
    val progressFilters = remember { ProgressFilter.entries }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
        ),
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = "Đã lưu",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
                    ),
                )
                Surface(
                    color = MaterialTheme.colorScheme.background,
                ) {
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                    ) {
                        tabs.forEachIndexed { index, tab ->
                            SegmentedButton(
                                selected = uiState.selectedTab == tab,
                                onClick = { viewModel.selectTab(tab) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = tabs.size,
                                ),
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                            )
                        }
                    }
                }
            }
        },
    ) { screenPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = screenPadding.calculateTopPadding() + 8.dp,
                end = 16.dp,
                bottom = bottomPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            when (uiState.selectedTab) {
                SavedTab.BOOKMARKS -> {
                    if (uiState.bookmarks.isEmpty()) {
                        item(key = "bookmarks_empty", contentType = "empty_state") {
                            EmptyStateCard(
                                icon = Icons.Outlined.BookmarkBorder,
                                title = "Chưa có bài viết đánh dấu",
                                subtitle = "Nhấn biểu tượng đánh dấu trên bất kỳ bài viết nào để xem lại nhanh tại đây.",
                            )
                        }
                    } else {
                        items(
                            items = uiState.bookmarks,
                            key = { "bm_${it.slug}" },
                            contentType = { "bookmark_card" },
                        ) { article ->
                            ArticleListCard(
                                article = article,
                                onClick = { onOpenArticle(article.slug, null) },
                                onToggleBookmark = { viewModel.toggleBookmark(article.slug) },
                            )
                        }
                    }
                }

                SavedTab.PROGRESS -> {
                    item(key = "progress_filters", contentType = "filter_row") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            progressFilters.forEach { filter ->
                                val count = when (filter) {
                                    ProgressFilter.ALL -> uiState.readingArticles.size + uiState.masteredArticles.size
                                    ProgressFilter.READING -> uiState.readingArticles.size
                                    ProgressFilter.MASTERED -> uiState.masteredArticles.size
                                }
                                FilterChip(
                                    selected = uiState.progressFilter == filter,
                                    onClick = { viewModel.selectProgressFilter(filter) },
                                    label = { Text("${filter.label} ($count)") },
                                )
                            }
                        }
                    }

                    val showReading = uiState.progressFilter != ProgressFilter.MASTERED &&
                        uiState.readingArticles.isNotEmpty()
                    val showMastered = uiState.progressFilter != ProgressFilter.READING &&
                        uiState.masteredArticles.isNotEmpty()

                    if (!showReading && !showMastered) {
                        item(key = "progress_empty", contentType = "empty_state") {
                            EmptyStateCard(
                                icon = Icons.Outlined.AutoStories,
                                title = "Chưa có tiến độ học tập",
                                subtitle = "Mở một bài viết bất kỳ để bắt đầu học và đánh dấu hoàn thành khi đã nắm vững.",
                            )
                        }
                    } else {
                        if (showReading) {
                            item(key = "reading_header", contentType = "section_header") {
                                Text(
                                    text = "Đang học (${uiState.readingArticles.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                            items(
                                items = uiState.readingArticles,
                                key = { "reading_${it.slug}" },
                                contentType = { "progress_card" },
                            ) { article ->
                                ArticleListCard(
                                    article = article,
                                    onClick = { onOpenArticle(article.slug, null) },
                                    onToggleBookmark = { viewModel.toggleBookmark(article.slug) },
                                )
                            }
                        }

                        if (showMastered) {
                            item(key = "mastered_header", contentType = "section_header") {
                                Text(
                                    text = "Đã nắm vững (${uiState.masteredArticles.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(top = 6.dp),
                                )
                            }
                            items(
                                items = uiState.masteredArticles,
                                key = { "mastered_${it.slug}" },
                                contentType = { "progress_card" },
                            ) { article ->
                                ArticleListCard(
                                    article = article,
                                    onClick = { onOpenArticle(article.slug, null) },
                                    onToggleBookmark = { viewModel.toggleBookmark(article.slug) },
                                )
                            }
                        }
                    }
                }

                SavedTab.NOTES -> {
                    if (uiState.notes.isEmpty()) {
                        item(key = "notes_empty", contentType = "empty_state") {
                            EmptyStateCard(
                                icon = Icons.Outlined.EditNote,
                                title = "Chưa có ghi chú nào",
                                subtitle = "Bạn có thể ghi chú công thức, nhận xét hoặc bẫy thường gặp ngay trong màn hình đọc bài.",
                            )
                        }
                    } else {
                        items(
                            items = uiState.notes,
                            key = { "note_${it.articleSlug}" },
                            contentType = { "note_card" },
                        ) { note ->
                            val formattedDate = remember(note.updatedAt, dateFormatter) {
                                dateFormatter.format(Date(note.updatedAt))
                            }
                            StudyNoteCard(
                                note = note,
                                formattedDate = formattedDate,
                                onClick = { onOpenArticle(note.articleSlug, null) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyNoteCard(
    note: StudyNoteWithArticle,
    formattedDate: String,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }

    ElevatedCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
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
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (note.categoryName.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ) {
                        Text(
                            text = note.categoryName,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = note.articleTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = note.content.trim(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
