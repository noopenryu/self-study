package com.space.fandroid.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.space.fandroid.data.seed.SeedState
import com.space.fandroid.di.AppContainer
import com.space.fandroid.ui.components.EmptyStateCard
import com.space.fandroid.ui.navigation.AppRoute
import com.space.fandroid.ui.navigation.ArticleReaderRoute
import com.space.fandroid.ui.navigation.LearnRoute
import com.space.fandroid.ui.navigation.SavedRoute
import com.space.fandroid.ui.navigation.SearchRoute
import com.space.fandroid.ui.navigation.TOP_LEVEL_TABS
import com.space.fandroid.ui.navigation.TopLevelBackStack
import com.space.fandroid.ui.navigation.TopLevelTab
import com.space.fandroid.ui.navigation.TopicDetailRoute
import com.space.fandroid.ui.navigation.TopicsRoute
import com.space.fandroid.ui.reader.ArticleReaderScreen
import com.space.fandroid.ui.screens.learn.LearnScreen
import com.space.fandroid.ui.screens.learn.LearnViewModel
import com.space.fandroid.ui.screens.saved.SavedScreen
import com.space.fandroid.ui.screens.saved.SavedViewModel
import com.space.fandroid.ui.screens.search.SearchScreen
import com.space.fandroid.ui.screens.search.SearchViewModel
import com.space.fandroid.ui.screens.topics.TopicDetailScreen
import com.space.fandroid.ui.screens.topics.TopicDetailViewModel
import com.space.fandroid.ui.screens.topics.TopicsScreen
import com.space.fandroid.ui.screens.topics.TopicsViewModel
import kotlinx.coroutines.launch

@Composable
fun VnoiApp(
    container: AppContainer,
) {
    val repository = container.wikiRepository
    val seedState by repository.seedState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    LaunchedEffect(repository) {
        repository.ensureSeeded()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        when (val state = seedState) {
            is SeedState.Loading -> {
                SeedLoadingScreen()
            }

            is SeedState.Downloading -> {
                ContentDownloadingScreen(state = state)
            }

            is SeedState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyStateCard(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Không thể khởi tạo dữ liệu offline",
                        subtitle = state.message,
                        actionLabel = "Thử lại",
                        onAction = {
                            scope.launch {
                                repository.ensureSeeded()
                            }
                        },
                    )
                }
            }

            is SeedState.Ready -> {
                VnoiNavigationShell(container = container)
            }
        }
    }
}

@Composable
private fun ContentDownloadingScreen(state: SeedState.Downloading) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.primary,
        ) {
            Icon(
                imageVector = Icons.Rounded.School,
                contentDescription = null,
                modifier = Modifier
                    .padding(20.dp)
                    .size(44.dp),
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Self-Study",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = state.phase,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Nội dung học tập được tải một lần từ GitHub rồi dùng offline. " +
                "Ứng dụng chỉ chứa giao diện người đọc nên rất nhẹ.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(24.dp))
        val progress = state.progress
        if (progress != null) {
            androidx.compose.material3.LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${(progress * 100).toInt()}% · " +
                    "${state.bytesDownloaded / (1024 * 1024)} / " +
                    "${state.totalBytes / (1024 * 1024)} MB",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            CircularProgressIndicator()
        }
    }
}

@Composable
private fun SeedLoadingScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.primary,
        ) {
            Icon(
                imageVector = Icons.Rounded.School,
                contentDescription = null,
                modifier = Modifier
                    .padding(20.dp)
                    .size(44.dp),
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Self-Study",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Đang chuẩn bị kho kiến thức tự học offline...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(24.dp))
        CircularProgressIndicator()
    }
}

@Composable
private fun VnoiNavigationShell(
    container: AppContainer,
) {
    val repository = container.wikiRepository
    val topLevelBackStack = remember { TopLevelBackStack<AppRoute>(LearnRoute) }
    val showBottomBar = topLevelBackStack.currentRoute is TopLevelTab

    val openArticle: (String, String?) -> Unit = remember(topLevelBackStack) {
        { slug, anchor ->
            topLevelBackStack.add(ArticleReaderRoute(slug = slug, initialAnchor = anchor))
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    TOP_LEVEL_TABS.forEach { tab ->
                        val isSelected = topLevelBackStack.topLevelKey == tab
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { topLevelBackStack.addTopLevel(tab) },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label,
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    maxLines = 1,
                                )
                            },
                        )
                    }
                }
            }
        },
    ) { bottomPadding ->
        NavDisplay(
            backStack = topLevelBackStack.backStack,
            onBack = { topLevelBackStack.removeLast() },
            modifier = Modifier.fillMaxSize(),
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                entry<LearnRoute> {
                    val vm: LearnViewModel = viewModel(
                        factory = LearnViewModel.Factory(repository),
                    )
                    LearnScreen(
                        viewModel = vm,
                        bottomPadding = bottomPadding,
                        onOpenArticle = openArticle,
                    )
                }

                entry<TopicsRoute> {
                    val vm: TopicsViewModel = viewModel(
                        factory = TopicsViewModel.Factory(repository),
                    )
                    TopicsScreen(
                        viewModel = vm,
                        bottomPadding = bottomPadding,
                        onOpenTopic = { categoryId, categoryName ->
                            topLevelBackStack.add(
                                TopicDetailRoute(
                                    categoryId = categoryId,
                                    categoryName = categoryName,
                                ),
                            )
                        },
                    )
                }

                entry<SearchRoute> {
                    val vm: SearchViewModel = viewModel(
                        factory = SearchViewModel.Factory(repository),
                    )
                    SearchScreen(
                        viewModel = vm,
                        bottomPadding = bottomPadding,
                        onOpenArticle = openArticle,
                    )
                }

                entry<SavedRoute> {
                    val vm: SavedViewModel = viewModel(
                        factory = SavedViewModel.Factory(repository),
                    )
                    SavedScreen(
                        viewModel = vm,
                        bottomPadding = bottomPadding,
                        onOpenArticle = openArticle,
                    )
                }

                entry<TopicDetailRoute> { route ->
                    val vm: TopicDetailViewModel = viewModel(
                        key = "topic_${route.categoryId}",
                        factory = TopicDetailViewModel.Factory(
                            categoryId = route.categoryId,
                            repository = repository,
                        ),
                    )
                    TopicDetailScreen(
                        categoryName = route.categoryName,
                        viewModel = vm,
                        onNavigateBack = { topLevelBackStack.removeLast() },
                        onOpenArticle = openArticle,
                    )
                }

                entry<ArticleReaderRoute> { route ->
                    ArticleReaderScreen(
                        slug = route.slug,
                        initialAnchor = route.initialAnchor,
                        repository = repository,
                        onNavigateBack = { topLevelBackStack.removeLast() },
                        onOpenArticle = openArticle,
                    )
                }
            },
        )
    }
}
