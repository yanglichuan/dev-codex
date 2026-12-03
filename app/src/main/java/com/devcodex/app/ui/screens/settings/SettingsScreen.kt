package com.devcodex.app.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.devcodex.app.BuildConfig
import com.devcodex.app.domain.model.CodeFontScale
import com.devcodex.app.domain.model.ThemeMode
import com.devcodex.app.ui.components.AppSectionCard
import com.devcodex.app.ui.components.SyntaxCodeBlock
import com.devcodex.app.ui.theme.LocalAppColors

/**
 * Application settings screen for theme mode, code font scale, haptics, and progress reset.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalAppColors.current
    var isResetConfirmVisible by remember { mutableStateOf(false) }

    if (isResetConfirmVisible) {
        AlertDialog(
            onDismissRequest = { isResetConfirmVisible = false },
            title = { Text("确认重置全部进度？") },
            text = { Text("此操作将清空已掌握专题、XP 等级、收藏与个人代码片段，且不可恢复。") },
            confirmButton = {
                TextButton(onClick = {
                    isResetConfirmVisible = false
                    viewModel.onResetProgress()
                }) {
                    Text("确认重置", color = colors.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { isResetConfirmVisible = false }) {
                    Text("取消")
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.canvasBackground,
        topBar = {
            TopAppBar(
                title = { Text(text = "偏好设置") },
                navigationIcon = {
                    if (onNavigateBack != null) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "返回")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.canvasBackground,
                    titleContentColor = colors.inkPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            uiState.errorMessage?.let { msg ->
                BannerMessageCard(message = msg, isError = true, onDismiss = viewModel::onDismissError)
            }
            uiState.statusMessage?.let { msg ->
                BannerMessageCard(message = msg, isError = false, onDismiss = viewModel::onDismissStatus)
            }
            ThemeSelectionCard(
                selectedMode = uiState.themeMode,
                onThemeModeSelected = viewModel::onThemeModeSelected
            )
            CodeFontCard(
                selectedScale = uiState.codeFontScale,
                onScaleSelected = viewModel::onCodeFontScaleSelected
            )
            InteractionSettingsCard(
                isHapticsEnabled = uiState.isHapticsEnabled,
                onHapticsToggled = viewModel::onHapticsToggled
            )
            ResetAndAboutCard(onRequestReset = { isResetConfirmVisible = true })
        }
    }
}

@Composable
private fun BannerMessageCard(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isError) colors.danger else colors.success,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onDismiss) { Text("关闭") }
        }
    }
}

@Composable
private fun ThemeSelectionCard(
    selectedMode: ThemeMode,
    onThemeModeSelected: (ThemeMode) -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Text("外观主题", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
        Spacer(modifier = Modifier.height(6.dp))
        ThemeMode.entries.forEach { mode ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onThemeModeSelected(mode) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = mode == selectedMode, onClick = { onThemeModeSelected(mode) })
                Text(resolveThemeLabel(mode), style = MaterialTheme.typography.bodyLarge, color = colors.inkPrimary)
            }
        }
    }
}

@Composable
private fun CodeFontCard(
    selectedScale: CodeFontScale,
    onScaleSelected: (CodeFontScale) -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Text("代码块字号", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CodeFontScale.entries.forEach { scale ->
                FilterChip(
                    selected = scale == selectedScale,
                    onClick = { onScaleSelected(scale) },
                    label = { Text("${scale.label} (${scale.fontSizeSp}sp)") }
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        SyntaxCodeBlock(
            code = "val dev = DevCodex(languages = 18)\nprintln(\"Ready to ship!\")",
            languageId = "kotlin",
            languageLabel = "预览"
        )
    }
}

@Composable
private fun InteractionSettingsCard(
    isHapticsEnabled: Boolean,
    onHapticsToggled: (Boolean) -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("触感反馈", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                Text("复制代码、答题及标记掌握时提供微震动", style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
            }
            Switch(checked = isHapticsEnabled, onCheckedChange = onHapticsToggled)
        }
    }
}

@Composable
private fun ResetAndAboutCard(onRequestReset: () -> Unit) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Text("DevCodex · 程序员编程手册", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
        Text(
            text = "版本 ${BuildConfig.VERSION_NAME} · 全离线 18 门语言手册与交互实验室",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSecondary,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )
        OutlinedButton(
            onClick = onRequestReset,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.danger)
        ) {
            Text("重置学习进度与个人仓库")
        }
    }
}

private fun resolveThemeLabel(mode: ThemeMode): String = when (mode) {
    ThemeMode.SYSTEM -> "跟随系统"
    ThemeMode.LIGHT -> "浅色模式"
    ThemeMode.DARK -> "深色模式（推荐）"
}
