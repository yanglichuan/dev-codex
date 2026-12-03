package com.devcodex.app.ui.screens.lab

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.devcodex.app.ui.components.AppErrorState
import com.devcodex.app.ui.components.AppLoadingState
import com.devcodex.app.ui.theme.LocalAppColors

/**
 * Interactive Developer Lab aggregating Algorithm Animator, Rosetta Comparator,
 * Regex Playground, Bitwise/Chmod/Big-O Explorer, and HTTP/Complexity Lookup.
 */
@Composable
fun LabScreen(
    viewModel: LabViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalAppColors.current

    when {
        uiState.isLoading -> AppLoadingState(message = "初始化交互实验室...", modifier = modifier)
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
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Dev Lab 交互实验室",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "算法步进动画 · 多语对比 · 正则高亮 · 位运算与 Big-O 曲线",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary
                    )
                }
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LabTool.entries) { tool ->
                        FilterChip(
                            selected = tool == uiState.activeTool,
                            onClick = { viewModel.onSelectTool(tool) },
                            label = { Text(tool.title, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.accentSoft,
                                selectedLabelColor = colors.accent,
                                containerColor = colors.cardSurface,
                                labelColor = colors.inkSecondary
                            )
                        )
                    }
                }
            }
            item {
                ActiveToolBody(uiState = uiState, viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun ActiveToolBody(
    uiState: LabUiState,
    viewModel: LabViewModel
) {
    when (uiState.activeTool) {
        LabTool.ALGO_VIZ -> AlgoVisualizerPanel(
            uiState = uiState,
            onSelectAlgorithm = viewModel::onSelectAlgorithm,
            onTogglePlay = viewModel::onTogglePlay,
            onStepBackward = viewModel::onStepBackward,
            onStepForward = viewModel::onStepForward,
            onShuffleArray = viewModel::onShuffleArray,
            onCycleSpeed = viewModel::onCycleSpeed
        )
        LabTool.ROSETTA -> RosettaComparePanel(
            uiState = uiState,
            onSelectLanguages = viewModel::onSelectRosettaLanguages,
            onSelectConcept = viewModel::onSelectRosettaConcept
        )
        LabTool.REGEX -> RegexPlaygroundPanel(
            uiState = uiState,
            onPatternChanged = viewModel::onRegexPatternChanged,
            onSampleChanged = viewModel::onRegexSampleChanged,
            onToggleFlags = viewModel::onToggleRegexFlags,
            onApplyPreset = viewModel::onApplyRegexPreset
        )
        LabTool.BITS_BIG_O -> BitsAndComplexityPanel(
            uiState = uiState,
            onToggleBit = viewModel::onToggleBit,
            onDecimalInputChanged = viewModel::onDecimalInputChanged,
            onBitwiseOperandChanged = viewModel::onBitwiseOperandChanged,
            onApplyOperator = viewModel::onApplyBitwiseOperator,
            onToggleChmodBit = viewModel::onToggleChmodBit,
            onComplexityNChanged = viewModel::onComplexityNChanged
        )
        LabTool.HTTP_REF -> HttpAndComplexityRefPanel(
            uiState = uiState,
            onCategorySelected = viewModel::onHttpCategorySelected
        )
    }
}
