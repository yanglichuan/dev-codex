package com.devcodex.app.ui.screens.vault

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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BookmarkRemove
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.devcodex.app.domain.model.CustomSnippet
import com.devcodex.app.domain.model.HandbookSearchHit
import com.devcodex.app.domain.model.parseColorHex
import com.devcodex.app.ui.components.AccentTagPill
import com.devcodex.app.ui.components.AppEmptyState
import com.devcodex.app.ui.components.AppErrorState
import com.devcodex.app.ui.components.AppLoadingState
import com.devcodex.app.ui.components.AppSectionCard
import com.devcodex.app.ui.components.LanguageBadge
import com.devcodex.app.ui.components.SyntaxCodeBlock
import com.devcodex.app.ui.theme.LocalAppColors

private val SNIPPET_LANGUAGES = listOf("kotlin", "python", "rust", "go", "typescript", "sql", "bash")

/**
 * Personal Knowledge Vault showing developer mastery analytics, bookmarked handbook topics,
 * custom reusable code snippets, and a shortcut to application settings.
 */
@Composable
fun VaultScreen(
    viewModel: VaultViewModel,
    onOpenLanguageTopic: (String, String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalAppColors.current

    if (uiState.isEditorOpen) {
        NewSnippetDialog(
            onDismiss = { viewModel.onSetEditorOpen(false) },
            onSave = viewModel::onSaveSnippet
        )
    }

    when {
        uiState.isLoading -> AppLoadingState(message = "加载个人知识库...", modifier = modifier)
        uiState.errorMessage != null -> AppErrorState(
            message = uiState.errorMessage.orEmpty(),
            retryLabel = "重试",
            onRetryClick = viewModel::onRetryLoad,
            modifier = modifier
        )
        else -> LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(colors.canvasBackground)
                .statusBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { VaultTopHeader(onOpenSettings = onOpenSettings) }
            item { MasteryProfileCard(uiState = uiState) }
            item {
                VaultTabRow(
                    activeTab = uiState.activeTab,
                    bookmarkCount = uiState.bookmarkedHits.size,
                    snippetCount = uiState.customSnippets.size,
                    onSelectTab = viewModel::onSelectTab,
                    onAddSnippetClick = { viewModel.onSetEditorOpen(true) }
                )
            }
            if (uiState.activeTab == VaultTab.BOOKMARKS) {
                if (uiState.bookmarkedHits.isEmpty()) {
                    item {
                        Box(modifier = Modifier.height(220.dp)) {
                            AppEmptyState(
                                title = "暂无收藏专题",
                                subtitle = "在语言手册卡片右上角点击书签即可收藏到此处"
                            )
                        }
                    }
                } else {
                    items(uiState.bookmarkedHits, key = { it.topic.id }) { hit ->
                        BookmarkedTopicCard(
                            hit = hit,
                            onOpen = { onOpenLanguageTopic(hit.manual.id, hit.topic.id) },
                            onRemove = { viewModel.onRemoveBookmark(hit.topic.id) }
                        )
                    }
                }
            } else {
                if (uiState.customSnippets.isEmpty()) {
                    item {
                        Box(modifier = Modifier.height(220.dp)) {
                            AppEmptyState(
                                title = "代码片段库空空如也",
                                subtitle = "点击右上角『新建片段』保存你的高频代码模板",
                                actionLabel = "新建代码片段",
                                onActionClick = { viewModel.onSetEditorOpen(true) }
                            )
                        }
                    }
                } else {
                    items(uiState.customSnippets, key = { it.id }) { snippet ->
                        CustomSnippetCard(
                            snippet = snippet,
                            onDelete = { viewModel.onDeleteSnippet(snippet.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultTopHeader(onOpenSettings: () -> Unit) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Dev Vault 仓库",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.inkPrimary
            )
            Text(
                text = "成长档案 · 专题收藏 · 个人代码片段",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSecondary
            )
        }
        Surface(
            onClick = onOpenSettings,
            shape = RoundedCornerShape(12.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.cardBorder)
        ) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = "应用设置",
                tint = colors.accent,
                modifier = Modifier.padding(10.dp)
            )
        }
    }
}

@Composable
private fun MasteryProfileCard(uiState: VaultUiState) {
    val colors = LocalAppColors.current
    val topStats = uiState.languageStats.take(5)

    AppSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                AccentTagPill(
                    text = "${uiState.currentRank.badge} · ${uiState.currentRank.title}",
                    accentColor = colors.violetAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "累计 ${uiState.progress.totalXp} XP · 已完成 ${uiState.progress.quizzesCompleted} 轮测验",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkPrimary
                )
            }
            AccentTagPill(
                text = "${uiState.progress.masteredTopicIds.size}/${uiState.totalTopicCount} 掌握",
                accentColor = colors.success
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        topStats.forEach { stat ->
            val accent = Color(parseColorHex(stat.manual.accentColorHex))
            val ratio = stat.masteredCount.toFloat() / stat.totalCount.coerceAtLeast(1).toFloat()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stat.manual.shortBadge,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    modifier = Modifier.size(width = 34.dp, height = 16.dp)
                )
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = accent,
                    trackColor = colors.elevatedSurface
                )
                Text(
                    text = "${stat.masteredCount}/${stat.totalCount}",
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkMuted
                )
            }
        }
    }
}

@Composable
private fun VaultTabRow(
    activeTab: VaultTab,
    bookmarkCount: Int,
    snippetCount: Int,
    onSelectTab: (VaultTab) -> Unit,
    onAddSnippetClick: () -> Unit
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChip(
            selected = activeTab == VaultTab.BOOKMARKS,
            onClick = { onSelectTab(VaultTab.BOOKMARKS) },
            label = { Text("${VaultTab.BOOKMARKS.title} ($bookmarkCount)") }
        )
        FilterChip(
            selected = activeTab == VaultTab.SNIPPETS,
            onClick = { onSelectTab(VaultTab.SNIPPETS) },
            label = { Text("${VaultTab.SNIPPETS.title} ($snippetCount)") }
        )
        Spacer(modifier = Modifier.weight(1f))
        if (activeTab == VaultTab.SNIPPETS) {
            Button(
                onClick = onAddSnippetClick,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Text(" 新建", style = MaterialTheme.typography.labelMedium, color = colors.canvasBackground)
            }
        }
    }
}

@Composable
private fun BookmarkedTopicCard(
    hit: HandbookSearchHit,
    onOpen: () -> Unit,
    onRemove: () -> Unit
) {
    val colors = LocalAppColors.current
    val accent = Color(parseColorHex(hit.manual.accentColorHex))

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(16.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.cardBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LanguageBadge(shortBadge = hit.manual.shortBadge, accentColor = accent, size = 38.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "${hit.manual.name} · ${hit.topic.category}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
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
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Outlined.BookmarkRemove,
                    contentDescription = "取消收藏",
                    tint = colors.inkMuted
                )
            }
        }
    }
}

@Composable
private fun CustomSnippetCard(
    snippet: CustomSnippet,
    onDelete: () -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = snippet.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.inkPrimary
                )
                if (snippet.note.isNotBlank()) {
                    Text(
                        text = snippet.note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "删除片段",
                    tint = colors.danger
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        SyntaxCodeBlock(
            code = snippet.code,
            languageId = snippet.languageId,
            languageLabel = snippet.languageId.uppercase()
        )
    }
}

@Composable
private fun NewSnippetDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, languageId: String, code: String, note: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedLang by remember { mutableStateOf("kotlin") }
    var code by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("新建个人代码片段") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("标题（如：OkHttp 超时配置）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SNIPPET_LANGUAGES) { lang ->
                        FilterChip(
                            selected = selectedLang == lang,
                            onClick = { selectedLang = lang },
                            label = { Text(lang.uppercase(), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("代码内容") },
                    minLines = 3,
                    maxLines = 6,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("备注（可选）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, selectedLang, code, note) },
                enabled = title.isNotBlank() && code.isNotBlank()
            ) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
