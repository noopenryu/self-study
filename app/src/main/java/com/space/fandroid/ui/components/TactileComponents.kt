package com.space.fandroid.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.Pentagon
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.space.fandroid.data.db.ArticleSummaryWithProgress
import com.space.fandroid.data.db.ReadingStatus
import kotlin.math.roundToInt

/**
 * Tactile press feedback that reacts immediately on [PressInteraction.Press] (0.97f, 100ms ease-out)
 * and reads scale strictly in the Draw phase via [graphicsLayer] to avoid recomposition during taps.
 */
@Composable
fun Modifier.tactilePress(
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
): Modifier {
    val activeSource = interactionSource ?: remember { MutableInteractionSource() }
    val isPressed by activeSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
        label = "tactilePressScale",
    )

    val pointerModifier = if (interactionSource == null && enabled) {
        Modifier.pointerInput(activeSource, enabled) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val press = PressInteraction.Press(down.position)
                activeSource.tryEmit(press)
                val up = waitForUpOrCancellation()
                if (up != null) {
                    activeSource.tryEmit(PressInteraction.Release(press))
                } else {
                    activeSource.tryEmit(PressInteraction.Cancel(press))
                }
            }
        }
    } else {
        Modifier
    }

    return this
        .then(pointerModifier)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
}

fun educationLevelLabel(level: String): String = when (level.lowercase()) {
    "thcs" -> "THCS"
    "thpt" -> "THPT"
    "university" -> "Đại học"
    "dinh" -> "Nhà Đinh"
    "tien-le" -> "Tiền Lê"
    "ly" -> "Nhà Lý"
    "tran" -> "Nhà Trần"
    "ho-minh" -> "Hồ và thời Minh thuộc"
    "le-so" -> "Lam Sơn và Lê sơ"
    "mac-trinh-nguyen" -> "Mạc, Trịnh–Nguyễn"
    "tay-son" -> "Tây Sơn"
    "nguyen" -> "Nhà Nguyễn"
    "qing-khai-quoc" -> "Thanh • Khai quốc"
    "qing-thinh-the" -> "Khang – Ung – Càn"
    "qing-the-che" -> "Thể chế Thanh"
    "qing-khung-hoang" -> "Thanh • Khủng hoảng"
    "qing-tu-cuong" -> "Tự Cường & Duy Tân"
    "qing-sup-do" -> "Thanh mạt & Tân Hợi"
    else -> ""
}

@Composable
fun EducationLevelBadge(
    level: String,
    modifier: Modifier = Modifier,
) {
    val label = educationLevelLabel(level)
    if (label.isEmpty()) return

    val (containerColor, contentColor) = when (level.lowercase()) {
        "thcs", "tien-le", "qing-tu-cuong", "qing-sup-do" ->
            MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        "thpt", "ly", "qing-thinh-the", "qing-the-che" ->
            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        "tran", "qing-khung-hoang" ->
            MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = containerColor,
        contentColor = contentColor,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

fun difficultyLabel(difficulty: Int): String = when {
    difficulty <= 1 -> "Cơ bản"
    difficulty == 2 -> "Trung bình"
    else -> "Nâng cao"
}

@Composable
fun DifficultyBadge(
    difficulty: Int,
    modifier: Modifier = Modifier,
) {
    val stars = when {
        difficulty <= 1 -> "⭐"
        difficulty == 2 -> "⭐⭐"
        else -> "⭐⭐⭐"
    }
    val label = difficultyLabel(difficulty)
    val containerColor = when {
        difficulty <= 1 -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
        difficulty == 2 -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
        else -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
    }
    val contentColor = when {
        difficulty <= 1 -> MaterialTheme.colorScheme.onSecondaryContainer
        difficulty == 2 -> MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.onErrorContainer
    }

    Surface(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = label
        },
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
        contentColor = contentColor,
    ) {
        Text(
            text = stars,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

@Composable
fun ReadingStatusChip(
    status: ReadingStatus,
    modifier: Modifier = Modifier,
) {
    val (label, containerColor, contentColor) = when (status) {
        ReadingStatus.UNREAD -> Triple(
            "Chưa học",
            MaterialTheme.colorScheme.surfaceContainerHigh,
            MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ReadingStatus.READING -> Triple(
            "Đang học",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
        )
        ReadingStatus.MASTERED -> Triple(
            "Đã nắm vững",
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
        contentColor = contentColor,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
fun ArticleListCard(
    article: ArticleSummaryWithProgress,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val haptic = LocalHapticFeedback.current
    val showReadingBar = article.status == ReadingStatus.READING && article.scrollProgress > 0.02f
    val isMastered = article.status == ReadingStatus.MASTERED

    ElevatedCard(
        onClick = onClick,
        modifier = modifier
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
                .padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (article.level.isNotBlank()) {
                            EducationLevelBadge(level = article.level)
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ) {
                            Text(
                                text = article.categoryName,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                        DifficultyBadge(difficulty = article.difficulty)
                        if (isMastered) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Đã nắm vững",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = article.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    val historicalMeta = listOf(article.era, article.mathematician)
                        .filter { it.isNotBlank() }
                        .joinToString(" • ")
                    if (historicalMeta.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = historicalMeta,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    if (article.summary.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = article.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleBookmark()
                    },
                ) {
                    Icon(
                        imageVector = if (article.isBookmarked) {
                            Icons.Rounded.Bookmark
                        } else {
                            Icons.Outlined.BookmarkBorder
                        },
                        contentDescription = if (article.isBookmarked) {
                            "Bỏ đánh dấu"
                        } else {
                            "Đánh dấu bài viết"
                        },
                        tint = if (article.isBookmarked) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "${article.readingMinutes} phút",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (showReadingBar) {
                    val percent = (article.scrollProgress * 100f).roundToInt().coerceIn(1, 100)
                    Text(
                        text = "Đang học • $percent%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                    )
                } else if (article.status != ReadingStatus.UNREAD) {
                    ReadingStatusChip(status = article.status)
                }
            }

            if (showReadingBar) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { article.scrollProgress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp)
                        .height(4.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    strokeCap = StrokeCap.Round,
                )
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                contentColor = MaterialTheme.colorScheme.primary,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(14.dp)
                        .size(28.dp),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (!actionLabel.isNullOrBlank() && onAction != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onAction) {
                    Text(text = actionLabel)
                }
            }
        }
    }
}

fun topicIconForKey(iconKey: String): ImageVector = when (iconKey) {
    "school" -> Icons.Outlined.School
    "account_balance" -> Icons.Outlined.AccountBalance
    "shield" -> Icons.Outlined.Shield
    "build" -> Icons.Outlined.Build
    "account_tree" -> Icons.Outlined.AccountTree
    "storage" -> Icons.Outlined.Storage
    "grid_view" -> Icons.Outlined.GridView
    "grid_on" -> Icons.Outlined.GridOn
    "text_fields" -> Icons.Outlined.TextFields
    "dynamic_feed" -> Icons.Outlined.DynamicFeed
    "hub" -> Icons.Outlined.Hub
    "park" -> Icons.Outlined.Park
    "bolt" -> Icons.Outlined.Bolt
    "calculate" -> Icons.Outlined.Calculate
    "casino" -> Icons.Outlined.Casino
    "pentagon" -> Icons.Outlined.Pentagon
    "functions" -> Icons.Outlined.Functions
    "show_chart" -> Icons.AutoMirrored.Outlined.ShowChart
    "waves" -> Icons.Outlined.Waves
    "code" -> Icons.Outlined.Code
    "history_edu" -> Icons.Outlined.HistoryEdu
    "auto_stories" -> Icons.Outlined.AutoStories
    "computer" -> Icons.Outlined.Computer
    "terminal" -> Icons.Outlined.Terminal
    "translate" -> Icons.Outlined.Translate
    "newspaper" -> Icons.Outlined.Newspaper
    "sports_esports" -> Icons.Outlined.SportsEsports
    "speed" -> Icons.Outlined.Speed
    "menu_book" -> Icons.AutoMirrored.Outlined.MenuBook
    "emoji_events" -> Icons.Outlined.EmojiEvents
    "record_voice_over" -> Icons.Outlined.RecordVoiceOver
    "mic" -> Icons.Outlined.Mic
    "folder" -> Icons.Outlined.Folder
    else -> Icons.Outlined.Category
}
