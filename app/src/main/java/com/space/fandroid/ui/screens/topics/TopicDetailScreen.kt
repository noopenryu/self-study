package com.space.fandroid.ui.screens.topics

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.FilterAltOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.space.fandroid.data.db.ReadingStatus
import com.space.fandroid.ui.components.ArticleListCard
import com.space.fandroid.ui.components.EmptyStateCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicDetailScreen(
    categoryName: String,
    viewModel: TopicDetailViewModel,
    onNavigateBack: () -> Unit,
    onOpenArticle: (slug: String, anchor: String?) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val difficultyOptions = remember {
        listOf(
            0 to "Tất cả",
            1 to "⭐ Cơ bản",
            2 to "⭐⭐ Trung bình",
            3 to "⭐⭐⭐ Nâng cao",
        )
    }

    val statusOptions = remember {
        listOf(
            null to "Tất cả",
            ReadingStatus.UNREAD to "Chưa học",
            ReadingStatus.READING to "Đang học",
            ReadingStatus.MASTERED to "Đã nắm vững",
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = categoryName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${uiState.articles.size} / ${uiState.totalArticles} bài viết",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Quay lại",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
        ) {
            Surface(
                color = MaterialTheme.colorScheme.background,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        difficultyOptions.forEach { (level, label) ->
                            FilterChip(
                                selected = uiState.selectedDifficulty == level,
                                onClick = { viewModel.selectDifficulty(level) },
                                label = { Text(label) },
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        statusOptions.forEach { (status, label) ->
                            FilterChip(
                                selected = uiState.selectedStatus == status,
                                onClick = { viewModel.selectStatus(status) },
                                label = { Text(label) },
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = 6.dp,
                    end = 16.dp,
                    bottom = innerPadding.calculateBottomPadding() + 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (uiState.articles.isEmpty()) {
                    item(key = "topic_detail_empty", contentType = "empty_state") {
                        EmptyStateCard(
                            icon = Icons.Outlined.FilterAltOff,
                            title = "Không có bài viết phù hợp",
                            subtitle = "Thử thay đổi bộ lọc độ khó hoặc trạng thái học tập.",
                            actionLabel = "Xóa bộ lọc",
                            onAction = viewModel::clearFilters,
                        )
                    }
                } else {
                    items(
                        items = uiState.articles,
                        key = { it.slug },
                        contentType = { "article_card" },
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
    }
}
