package com.devcodex.app.ui.screens.codex

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.devcodex.app.domain.model.HandbookGroup
import com.devcodex.app.domain.model.HandbookSearchHit
import com.devcodex.app.domain.model.LanguageManual
import com.devcodex.app.domain.model.parseColorHex
import com.devcodex.app.ui.components.AccentTagPill
import com.devcodex.app.ui.components.AppEmptyState
import com.devcodex.app.ui.components.AppErrorState
import com.devcodex.app.ui.components.AppLoadingState
import com.devcodex.app.ui.components.LanguageBadge
import com.devcodex.app.ui.theme.LocalAppColors

/**
 * Multi-language programming handbook home screen featuring developer rank banner,
 * fuzzy search, curated daily idiom spotlight, and a 2-column Bento manual grid.
 */
@Composable
fun CodexScreen(
    viewModel: CodexViewModel,
    onOpenLanguage: (String, String?) -> Unit,
    onOpenRosettaLab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when {
        uiState.isLoading -> AppLoadingState(message = "正在装载 18 门编程语言手册...", modifier = modifier)
        uiState.errorMessage != null -> AppErrorState(
            message = uiState.errorMessage.orEmpty(),
            retryLabel = "重新加载",
            onRetryClick = viewModel::onRetryLoad,
            modifier = modifier
        )
        else -> CodexContent(
            uiState = uiState,
            onSearchQueryChanged = viewModel::onSearchQueryChanged,
            onGroupSelected = viewModel::onGroupSelected,
            onCycleSpotlight = viewModel::onCycleSpotlight,
            onOpenLanguage = onOpenLanguage,
            onOpenRosettaLab = onOpenRosettaLab,
            modifier = modifier
        )
    }
}

@Composable
private fun CodexContent(
    uiState: CodexUiState,
    onSearchQueryChanged: (String) -> Unit,
    onGroupSelected: (HandbookGroup?) -> Unit,
    onCycleSpotlight: () -> Unit,
    onOpenLanguage: (String, String?) -> Unit,
    onOpenRosettaLab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val pairedManuals = uiState.filteredManuals.chunked(2)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvasBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            CodexHeroBanner(
                uiState = uiState,
                onOpenRosettaLab = onOpenRosettaLab
            )
        }
        item {
            CodexSearchField(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChanged
            )
        }
        if (uiState.isSearching) {
            if (uiState.searchHits.isEmpty()) {
                item {
                    Box(modifier = Modifier.height(260.dp)) {
                        AppEmptyState(
                            title = "未找到匹配条目",
                            subtitle = "试试搜索 Kotlin、Rust、async、索引或 Docker"
                        )
                    }
                }
            } else {
                items(uiState.searchHits, key = { it.topic.id }) { hit ->
                    SearchHitCard(
                        hit = hit,
                        onClick = { onOpenLanguage(hit.manual.id, hit.topic.id) }
                    )
                }
            }
        } else {
            uiState.spotlightHit?.let { spotlight ->
                item {
                    DailySpotlightCard(
                        hit = spotlight,
                        onCycleClick = onCycleSpotlight,
                        onOpenTopic = { onOpenLanguage(spotlight.manual.id, spotlight.topic.id) }
                    )
                }
            }
            item {
                GroupFilterRow(
                    selectedGroup = uiState.selectedGroup,
                    onGroupSelected = onGroupSelected
                )
            }
            items(pairedManuals) { pair ->
                ManualPairRow(
                    pair = pair,
                    masteredTopicIds = uiState.progress.masteredTopicIds,
                    onOpenLanguage = { manual -> onOpenLanguage(manual.id, null) }
                )
            }
        }
    }
}

@Composable
private fun CodexHeroBanner(
    uiState: CodexUiState,
    onOpenRosettaLab: () -> Unit
) {
    val colors = LocalAppColors.current
    val nextXpLabel = uiState.nextRankXp?.let { "/ $it XP" } ?: "MAX"
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            colors.accent.copy(alpha = 0.14f),
                            colors.violetAccent.copy(alpha = 0.10f),
                            Color.Transparent
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "<DevCodex />",
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "${uiState.allManuals.size} 门语言与工程手册 · ${uiState.totalTopicsCount} 个精选专题",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary
                    )
                }
                Surface(
                    onClick = onOpenRosettaLab,
                    shape = RoundedCornerShape(10.dp),
                    color = colors.accentSoft,
                    border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.CompareArrows,
                            contentDescription = "多语对比",
                            modifier = Modifier.size(16.dp),
                            tint = colors.accent
                        )
                        Text(
                            text = "多语对比",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.accent
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AccentTagPill(
                    text = "${uiState.currentRank.badge} · ${uiState.currentRank.title}",
                    accentColor = colors.violetAccent
                )
                Text(
                    text = "${uiState.progress.totalXp} $nextXpLabel · 已掌握 ${uiState.progress.masteredTopicIds.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkSecondary
                )
            }
            LinearProgressIndicator(
                progress = { uiState.rankProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = colors.accent,
                trackColor = colors.elevatedSurface
            )
        }
    }
}

@Composable
private fun CodexSearchField(
    query: String,
    onQueryChange: (String) -> Unit
) {
    val colors = LocalAppColors.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        placeholder = {
            Text(
                text = "搜索语言、语法、协程、SQL、Git...",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkMuted
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = colors.accent
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "清除搜索",
                        tint = colors.inkMuted
                    )
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colors.cardSurface,
            unfocusedContainerColor = colors.cardSurface,
            focusedBorderColor = colors.accent,
            unfocusedBorderColor = colors.cardBorder,
            focusedTextColor = colors.inkPrimary,
            unfocusedTextColor = colors.inkPrimary
        )
    )
}

@Composable
private fun DailySpotlightCard(
    hit: HandbookSearchHit,
    onCycleClick: () -> Unit,
    onOpenTopic: () -> Unit
) {
    val colors = LocalAppColors.current
    val manualAccent = Color(parseColorHex(hit.manual.accentColorHex))

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenTopic),
        shape = RoundedCornerShape(16.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, manualAccent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LanguageBadge(shortBadge = hit.manual.shortBadge, accentColor = manualAccent)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = colors.warning
                    )
                    Text(
                        text = "今日编码秘籍 · ${hit.manual.name}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.warning
                    )
                }
                Text(
                    text = hit.topic.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = hit.topic.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onCycleClick) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = "换一条秘籍",
                    tint = colors.inkSecondary
                )
            }
        }
    }
}

@Composable
private fun GroupFilterRow(
    selectedGroup: HandbookGroup?,
    onGroupSelected: (HandbookGroup?) -> Unit
) {
    val colors = LocalAppColors.current
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            GroupChip(
                label = "全部手册",
                isSelected = selectedGroup == null,
                onClick = { onGroupSelected(null) }
            )
        }
        items(HandbookGroup.entries) { group ->
            GroupChip(
                label = group.label,
                isSelected = selectedGroup == group,
                onClick = { onGroupSelected(group) }
            )
        }
    }
}

@Composable
private fun GroupChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { Text(text = label, style = MaterialTheme.typography.labelMedium) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = colors.accentSoft,
            selectedLabelColor = colors.accent,
            containerColor = colors.cardSurface,
            labelColor = colors.inkSecondary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = isSelected,
            borderColor = colors.cardBorder,
            selectedBorderColor = colors.accent
        )
    )
}

@Composable
private fun ManualPairRow(
    pair: List<LanguageManual>,
    masteredTopicIds: Set<String>,
    onOpenLanguage: (LanguageManual) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        pair.forEach { manual ->
            ManualGridCard(
                manual = manual,
                masteredTopicIds = masteredTopicIds,
                onClick = { onOpenLanguage(manual) },
                modifier = Modifier.weight(1f)
            )
        }
        if (pair.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun ManualGridCard(
    manual: LanguageManual,
    masteredTopicIds: Set<String>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val accent = Color(parseColorHex(manual.accentColorHex))
    val masteredCount = manual.topics.count { it.id in masteredTopicIds }
    val totalCount = manual.topics.size.coerceAtLeast(1)
    val masteryRatio = masteredCount.toFloat() / totalCount.toFloat()

    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LanguageBadge(shortBadge = manual.shortBadge, accentColor = accent, size = 38.dp)
                AccentTagPill(text = "${manual.topics.size} 篇", accentColor = accent)
            }
            Text(
                text = manual.name,
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = manual.tagline,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            LinearProgressIndicator(
                progress = { masteryRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = accent,
                trackColor = colors.elevatedSurface
            )
            Text(
                text = "掌握 $masteredCount/${manual.topics.size}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkMuted
            )
        }
    }
}

@Composable
private fun SearchHitCard(
    hit: HandbookSearchHit,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    val accent = Color(parseColorHex(hit.manual.accentColorHex))
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.cardBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LanguageBadge(shortBadge = hit.manual.shortBadge, accentColor = accent, size = 38.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = hit.manual.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.SemiBold
                    )
                    AccentTagPill(text = hit.topic.category, accentColor = colors.inkSecondary)
                }
                Text(
                    text = hit.topic.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.inkPrimary
                )
                Text(
                    text = hit.topic.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
