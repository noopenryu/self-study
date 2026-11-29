package com.space.fandroid.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface AppRoute : NavKey

sealed interface TopLevelTab : AppRoute {
    val label: String
    val selectedIcon: ImageVector
    val unselectedIcon: ImageVector
}

@Serializable
data object LearnRoute : TopLevelTab {
    override val label: String get() = "Học tập"
    override val selectedIcon: ImageVector get() = Icons.Rounded.School
    override val unselectedIcon: ImageVector get() = Icons.Outlined.School
}

@Serializable
data object TopicsRoute : TopLevelTab {
    override val label: String get() = "Chủ đề"
    override val selectedIcon: ImageVector get() = Icons.Rounded.Category
    override val unselectedIcon: ImageVector get() = Icons.Outlined.Category
}

@Serializable
data object SearchRoute : TopLevelTab {
    override val label: String get() = "Tìm kiếm"
    override val selectedIcon: ImageVector get() = Icons.Rounded.Search
    override val unselectedIcon: ImageVector get() = Icons.Outlined.Search
}

@Serializable
data object SavedRoute : TopLevelTab {
    override val label: String get() = "Đã lưu"
    override val selectedIcon: ImageVector get() = Icons.Rounded.Bookmark
    override val unselectedIcon: ImageVector get() = Icons.Outlined.BookmarkBorder
}

@Serializable
data class TopicDetailRoute(
    val categoryId: String,
    val categoryName: String,
) : AppRoute

@Serializable
data class ArticleReaderRoute(
    val slug: String,
    val initialAnchor: String? = null,
) : AppRoute

val TOP_LEVEL_TABS: List<TopLevelTab> = listOf(
    LearnRoute,
    TopicsRoute,
    SearchRoute,
    SavedRoute,
)
