package com.devcodex.app.ui.screens.lab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devcodex.app.domain.lab.AlgorithmStep
import com.devcodex.app.domain.lab.AlgorithmType
import com.devcodex.app.ui.components.AccentTagPill
import com.devcodex.app.ui.components.AppSectionCard
import com.devcodex.app.ui.theme.LocalAppColors

/**
 * Interactive step-by-step algorithm bar visualizer with synced pseudocode highlighter.
 */
@Composable
fun AlgoVisualizerPanel(
    uiState: LabUiState,
    onSelectAlgorithm: (AlgorithmType) -> Unit,
    onTogglePlay: () -> Unit,
    onStepBackward: () -> Unit,
    onStepForward: () -> Unit,
    onShuffleArray: () -> Unit,
    onCycleSpeed: () -> Unit
) {
    val colors = LocalAppColors.current
    val step = uiState.currentAlgoStep

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AlgorithmTypeSelector(
            selected = uiState.algorithmType,
            onSelect = onSelectAlgorithm
        )
        AppSectionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = uiState.algorithmType.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.inkPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AccentTagPill(uiState.algorithmType.timeComplexity, colors.accent)
                    AccentTagPill("空间 ${uiState.algorithmType.spaceComplexity}", colors.violetAccent)
                }
            }
            if (uiState.algorithmType == AlgorithmType.BINARY_SEARCH) {
                Text(
                    text = "搜索目标 target = ${uiState.searchTarget}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.warning,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (step != null) {
                AlgorithmBarsCanvas(step = step)
                Spacer(modifier = Modifier.height(8.dp))
                AlgoLegendAndMetrics(
                    step = step,
                    stepIndex = uiState.algoStepIndex,
                    totalSteps = uiState.algoSteps.size
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            AlgoControlBar(
                isPlaying = uiState.isAlgoPlaying,
                speedLabel = uiState.playbackSpeed.label,
                onTogglePlay = onTogglePlay,
                onStepBackward = onStepBackward,
                onStepForward = onStepForward,
                onShuffle = onShuffleArray,
                onCycleSpeed = onCycleSpeed
            )
        }
        PseudocodeHighlightCard(
            lines = uiState.algorithmType.pseudocode,
            activeLine = step?.pseudocodeLine ?: 0,
            statusText = step?.statusText.orEmpty()
        )
    }
}

@Composable
private fun AlgorithmTypeSelector(
    selected: AlgorithmType,
    onSelect: (AlgorithmType) -> Unit
) {
    val colors = LocalAppColors.current
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(AlgorithmType.entries) { algo ->
            FilterChip(
                selected = algo == selected,
                onClick = { onSelect(algo) },
                label = { Text(algo.displayName, style = MaterialTheme.typography.labelMedium) },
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

@Composable
private fun AlgorithmBarsCanvas(step: AlgorithmStep) {
    val colors = LocalAppColors.current
    val maxValue = (step.values.maxOrNull() ?: 100).coerceAtLeast(1)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.codeBackground)
                .padding(horizontal = 10.dp, vertical = 12.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val count = step.values.size.coerceAtLeast(1)
                val gapPx = 6.dp.toPx()
                val totalGap = gapPx * (count - 1)
                val barWidth = ((size.width - totalGap) / count).coerceAtLeast(4f)
                step.values.forEachIndexed { index, value ->
                    val ratio = value.toFloat() / maxValue.toFloat()
                    val barHeight = (size.height * ratio).coerceAtLeast(10f)
                    val left = index * (barWidth + gapPx)
                    val top = size.height - barHeight
                    val barColor = resolveBarColor(index, step, colors)
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
            step.values.forEach { value ->
                Text(
                    text = value.toString(),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary
                )
            }
        }
    }
}

private fun resolveBarColor(
    index: Int,
    step: AlgorithmStep,
    colors: com.devcodex.app.ui.theme.AppColors
): Color = when {
    step.foundIndex == index -> colors.success
    step.pivotIndex == index -> colors.danger
    index in step.sortedIndices -> colors.success
    index in step.activeIndices -> colors.warning
    else -> colors.accent
}

@Composable
private fun AlgoLegendAndMetrics(
    step: AlgorithmStep,
    stepIndex: Int,
    totalSteps: Int
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LegendDot("比较/区间", colors.warning)
            LegendDot("基准/Mid", colors.danger)
            LegendDot("已就绪", colors.success)
        }
        Text(
            text = "Step ${stepIndex + 1}/$totalSteps · 比${step.comparisons} 换${step.swaps}",
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.labelSmall,
            color = colors.inkSecondary
        )
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = LocalAppColors.current.inkMuted
        )
    }
}

@Composable
private fun AlgoControlBar(
    isPlaying: Boolean,
    speedLabel: String,
    onTogglePlay: () -> Unit,
    onStepBackward: () -> Unit,
    onStepForward: () -> Unit,
    onShuffle: () -> Unit,
    onCycleSpeed: () -> Unit
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilledTonalIconButton(onClick = onStepBackward) {
            Icon(Icons.Outlined.SkipPrevious, contentDescription = "上一步")
        }
        Button(
            onClick = onTogglePlay,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isPlaying) colors.warning else colors.accent,
                contentColor = colors.canvasBackground
            )
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = if (isPlaying) " 暂停" else " 演示",
                maxLines = 1,
                style = MaterialTheme.typography.labelMedium
            )
        }
        FilledTonalIconButton(onClick = onStepForward) {
            Icon(Icons.Outlined.SkipNext, contentDescription = "下一步")
        }
        FilledTonalIconButton(onClick = onShuffle) {
            Icon(Icons.Outlined.Shuffle, contentDescription = "随机新数组")
        }
        Surface(
            onClick = onCycleSpeed,
            shape = RoundedCornerShape(10.dp),
            color = colors.elevatedSurface,
            border = BorderStroke(1.dp, colors.cardBorder)
        ) {
            Text(
                text = speedLabel,
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.labelMedium,
                color = colors.accent,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun PseudocodeHighlightCard(
    lines: List<String>,
    activeLine: Int,
    statusText: String
) {
    val colors = LocalAppColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.codeBackground,
        border = BorderStroke(1.dp, colors.codeBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelMedium,
                color = colors.success,
                fontWeight = FontWeight.SemiBold
            )
            lines.forEachIndexed { index, codeLine ->
                val isCurrent = index == activeLine
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isCurrent) colors.accent.copy(alpha = 0.18f) else Color.Transparent)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isCurrent) "▶ " else "  ",
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.accent
                    )
                    Text(
                        text = codeLine,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isCurrent) Color.White else colors.inkSecondary
                    )
                }
            }
        }
    }
}
