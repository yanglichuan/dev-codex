package com.devcodex.app.ui.screens.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.devcodex.app.domain.model.HandbookTopic
import com.devcodex.app.domain.model.LanguageManual
import com.devcodex.app.domain.model.parseColorHex
import com.devcodex.app.ui.components.AccentTagPill
import com.devcodex.app.ui.components.AppErrorState
import com.devcodex.app.ui.components.AppLoadingState
import com.devcodex.app.ui.components.LanguageBadge
import com.devcodex.app.ui.components.ProTipCallout
import com.devcodex.app.ui.components.SyntaxCodeBlock
import com.devcodex.app.ui.theme.LocalAppColors

/**
 * Detailed programming language reference screen showing metadata, category tabs,
 * syntax-highlighted examples, pro tips, and mastery/bookmark actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageDetailScreen(
    viewModel: LanguageDetailViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalAppColors.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.canvasBackground,
        topBar = {
            TopAppBar(
                title = { Text(text = uiState.manual?.name ?: "语言手册") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.canvasBackground,
                    titleContentColor = colors.inkPrimary
                )
            )
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> AppLoadingState(
                message = "加载专题内容...",
                modifier = Modifier.padding(innerPadding)
            )
            uiState.errorMessage != null || uiState.manual == null -> AppErrorState(
                message = uiState.errorMessage ?: "无法打开该手册",
                retryLabel = "重试",
                onRetryClick = viewModel::onRetryLoad,
                modifier = Modifier.padding(innerPadding)
            )
            else -> DetailBody(
                uiState = uiState,
                manual = uiState.manual!!,
                onCategorySelected = viewModel::onCategorySelected,
                onToggleBookmark = viewModel::onToggleBookmark,
                onToggleMastered = viewModel::onToggleMastered,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun DetailBody(
    uiState: LanguageDetailUiState,
    manual: LanguageManual,
    onCategorySelected: (String?) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleMastered: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val accent = Color(parseColorHex(manual.accentColorHex))

    LaunchedEffect(uiState.highlightedTopicId, uiState.visibleTopics) {
        val targetId = uiState.highlightedTopicId ?: return@LaunchedEffect
        val topicIndex = uiState.visibleTopics.indexOfFirst { it.id == targetId }
        if (topicIndex >= 0) {
            listState.animateScrollToItem(topicIndex + 2)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ManualOverviewBanner(
                manual = manual,
                accent = accent,
                masteredCount = uiState.masteredCount
            )
        }
        item {
            CategoryFilterStrip(
                categories = uiState.availableCategories,
                selectedCategory = uiState.selectedCategory,
                accent = accent,
                onCategorySelected = onCategorySelected
            )
        }
        items(uiState.visibleTopics, key = { it.id }) { topic ->
            TopicDetailCard(
                topic = topic,
                languageId = manual.id,
                languageName = manual.name,
                accent = accent,
                isBookmarked = topic.id in uiState.progress.bookmarkedTopicIds,
                isMastered = topic.id in uiState.progress.masteredTopicIds,
                isHighlighted = topic.id == uiState.highlightedTopicId,
                onToggleBookmark = { onToggleBookmark(topic.id) },
                onToggleMastered = { onToggleMastered(topic.id) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ManualOverviewBanner(
    manual: LanguageManual,
    accent: Color,
    masteredCount: Int
) {
    val colors = LocalAppColors.current
    val ratio = masteredCount.toFloat() / manual.topics.size.coerceAtLeast(1).toFloat()

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.14f), Color.Transparent)))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LanguageBadge(shortBadge = manual.shortBadge, accentColor = accent, size = 48.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${manual.name} · ${manual.releaseYear}",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "${manual.paradigm} · ${manual.typingDiscipline}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.inkSecondary
                    )
                }
            }
            Text(
                text = manual.tagline,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkPrimary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                manual.useCases.forEach { useCase ->
                    AccentTagPill(text = useCase, accentColor = accent)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "专题掌握进度：$masteredCount / ${manual.topics.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary
                )
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = accent,
                    trackColor = colors.elevatedSurface
                )
            }
        }
    }
}

@Composable
private fun CategoryFilterStrip(
    categories: List<String>,
    selectedCategory: String?,
    accent: Color,
    onCategorySelected: (String?) -> Unit
) {
    val colors = LocalAppColors.current
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onCategorySelected(null) },
                label = { Text("全部") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accent.copy(alpha = 0.18f),
                    selectedLabelColor = accent
                )
            )
        }
        items(categories) { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = { onCategorySelected(category) },
                label = { Text(category) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accent.copy(alpha = 0.18f),
                    selectedLabelColor = accent,
                    labelColor = colors.inkSecondary
                )
            )
        }
    }
}

@Composable
private fun TopicDetailCard(
    topic: HandbookTopic,
    languageId: String,
    languageName: String,
    accent: Color,
    isBookmarked: Boolean,
    isMastered: Boolean,
    isHighlighted: Boolean,
    onToggleBookmark: () -> Unit,
    onToggleMastered: () -> Unit
) {
    val colors = LocalAppColors.current
    val haptics = LocalHapticFeedback.current
    val borderColor = if (isHighlighted) colors.warning else colors.cardBorder

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.cardSurface,
        border = BorderStroke(if (isHighlighted) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AccentTagPill(text = topic.category, accentColor = accent)
                        AccentTagPill(text = topic.versionTag, accentColor = colors.inkSecondary)
                        AccentTagPill(text = topic.difficulty, accentColor = colors.violetAccent)
                    }
                    Text(
                        text = topic.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.inkPrimary
                    )
                }
                IconButton(onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleBookmark()
                }) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "收藏专题",
                        tint = if (isBookmarked) colors.warning else colors.inkMuted
                    )
                }
            }
            Text(
                text = topic.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSecondary
            )
            SyntaxCodeBlock(
                code = topic.code,
                languageId = languageId,
                languageLabel = languageName,
                accentColor = accent
            )
            ProTipCallout(tipText = topic.proTip)
            FilledTonalButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggleMastered()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (isMastered) colors.success.copy(alpha = 0.16f) else colors.elevatedSurface,
                    contentColor = if (isMastered) colors.success else colors.inkPrimary
                )
            ) {
                Icon(
                    imageVector = if (isMastered) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isMastered) " 已掌握 · 点击可取消" else " 标记已掌握 (+25 XP)",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}
