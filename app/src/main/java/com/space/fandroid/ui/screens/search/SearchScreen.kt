package com.space.fandroid.ui.screens.search

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.space.fandroid.ui.components.ArticleListCard
import com.space.fandroid.ui.components.EmptyStateCard

private val STARTER_TOPICS = listOf(
    "Đạo hàm",
    "Chuỗi Taylor",
    "Nhà Đinh",
    "Lý Thường Kiệt",
    "Trần Hưng Đạo",
    "Khang Hy",
    "Càn Long",
    "Chiến tranh Nha phiến",
    "Cách mạng Tân Hợi",
    "Fourier",
    "Segment Tree",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    bottomPadding: PaddingValues,
    onOpenArticle: (slug: String, anchor: String?) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    val subjectOptions = remember {
        listOf(
            "" to "Tất cả môn",
            "math" to "Toán học",
            "history" to "Lịch sử",
            "dsa" to "Thuật toán",
        )
    }

    val difficultyOptions = remember {
        listOf(
            0 to "Tất cả",
            1 to "⭐ Cơ bản",
            2 to "⭐⭐ Trung bình",
            3 to "⭐⭐⭐ Nâng cao",
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
        ),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 1.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(
                                WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
                            ),
                        )
                        .padding(top = 10.dp, bottom = 8.dp),
                ) {
                    OutlinedTextField(
                        value = uiState.query,
                        onValueChange = viewModel::onQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        placeholder = {
                            Text(
                                text = "Tìm định lý, triều đại, nhân vật, thuật toán...",
                                fontSize = 16.sp,
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                            )
                        },
                        trailingIcon = {
                            if (uiState.query.isNotEmpty()) {
                                IconButton(onClick = viewModel::clearQuery) {
                                    Icon(
                                        imageVector = Icons.Rounded.Clear,
                                        contentDescription = "Xóa từ khóa",
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                viewModel.submitSearch()
                                focusManager.clearFocus()
                            },
                        ),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        subjectOptions.forEach { (subjectId, label) ->
                            FilterChip(
                                selected = uiState.selectedSubjectId == subjectId,
                                onClick = { viewModel.selectSubject(subjectId) },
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
                        difficultyOptions.forEach { (level, label) ->
                            FilterChip(
                                selected = uiState.selectedDifficulty == level,
                                onClick = { viewModel.selectDifficulty(level) },
                                label = { Text(label) },
                            )
                        }
                    }

                    if (uiState.isSearching) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .height(2.dp),
                        )
                    }
                }
            }
        },
    ) { screenPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(bottomPadding)
                .imePadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = screenPadding.calculateTopPadding() + 8.dp,
                end = 16.dp,
                bottom = bottomPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (uiState.query.isBlank()) {
                if (uiState.recentSearches.isNotEmpty()) {
                    item(key = "recent_header", contentType = "section_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Tìm kiếm gần đây",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            TextButton(onClick = viewModel::clearRecentSearches) {
                                Text("Xóa lịch sử")
                            }
                        }
                    }

                    item(key = "recent_chips", contentType = "chip_group") {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            uiState.recentSearches.forEach { term ->
                                InputChip(
                                    selected = false,
                                    onClick = { viewModel.selectSuggestion(term) },
                                    label = { Text(term) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.History,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                    trailingIcon = {
                                        IconButton(
                                            onClick = { viewModel.removeRecentSearch(term) },
                                            modifier = Modifier.size(18.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Clear,
                                                contentDescription = "Xóa $term",
                                                modifier = Modifier.size(14.dp),
                                            )
                                        }
                                    },
                                )
                            }
                        }
                    }
                }

                item(key = "starter_header", contentType = "section_header") {
                    Text(
                        text = "Chủ đề gợi ý",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }

                item(key = "starter_chips", contentType = "chip_group") {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        STARTER_TOPICS.forEach { topic ->
                            AssistChip(
                                onClick = { viewModel.selectSuggestion(topic) },
                                label = { Text(topic) },
                            )
                        }
                    }
                }
            } else if (!uiState.isSearching && uiState.results.isEmpty()) {
                item(key = "search_empty", contentType = "empty_state") {
                    EmptyStateCard(
                        icon = Icons.Outlined.SearchOff,
                        title = "Không tìm thấy kết quả",
                        subtitle = "Thử tìm với từ khóa không dấu, tên nhà toán học, định lý hoặc đặt lại bộ lọc.",
                        actionLabel = if (uiState.selectedDifficulty != 0 || uiState.selectedSubjectId.isNotEmpty()) {
                            "Đặt lại bộ lọc"
                        } else {
                            null
                        },
                        onAction = if (uiState.selectedDifficulty != 0 || uiState.selectedSubjectId.isNotEmpty()) {
                            {
                                viewModel.selectSubject("")
                                viewModel.selectDifficulty(0)
                            }
                        } else {
                            null
                        },
                    )
                }
            } else {
                item(key = "results_count", contentType = "section_header") {
                    Text(
                        text = "${uiState.results.size} kết quả",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                items(
                    items = uiState.results,
                    key = { it.slug },
                    contentType = { "search_result" },
                ) { article ->
                    ArticleListCard(
                        article = article,
                        onClick = {
                            viewModel.onResultClicked()
                            onOpenArticle(article.slug, null)
                        },
                        onToggleBookmark = { viewModel.toggleBookmark(article.slug) },
                    )
                }
            }
        }
    }
}
