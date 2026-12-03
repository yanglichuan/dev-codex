package com.devcodex.app.ui.screens.arena

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Flip
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.devcodex.app.domain.model.QuizQuestion
import com.devcodex.app.ui.components.AccentTagPill
import com.devcodex.app.ui.components.AppEmptyState
import com.devcodex.app.ui.components.AppErrorState
import com.devcodex.app.ui.components.AppLoadingState
import com.devcodex.app.ui.components.AppSectionCard
import com.devcodex.app.ui.components.SyntaxCodeBlock
import com.devcodex.app.ui.theme.LocalAppColors

private val TRACK_OPTIONS = listOf(
    "ALL" to "全栈综合",
    "SYS" to "Rust/Go/C++/Java",
    "WEB" to "Kotlin/TS/JS/Swift",
    "OPS" to "Python/SQL/Git/算法"
)

/**
 * Gamified Coding Arena hosting interactive multiple-choice challenges and 3D flip flashcards.
 */
@Composable
fun ArenaScreen(
    viewModel: ArenaViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalAppColors.current

    when {
        uiState.isLoading -> AppLoadingState(message = "正在抽取编码挑战题...", modifier = modifier)
        uiState.errorMessage != null -> AppErrorState(
            message = uiState.errorMessage.orEmpty(),
            retryLabel = "重新加载",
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
            item { ArenaHeader(uiState = uiState, onSelectMode = viewModel::onSelectMode) }
            item { TrackFilterRow(selectedTrack = uiState.selectedTrack, onSelectTrack = viewModel::onSelectTrack) }
            item {
                if (uiState.activeQuestions.isEmpty()) {
                    Box(modifier = Modifier.height(240.dp)) {
                        AppEmptyState(title = "当前赛道暂无题目", subtitle = "请切换到其他赛道试试")
                    }
                } else if (uiState.mode == ArenaMode.QUIZ) {
                    QuizBody(uiState = uiState, viewModel = viewModel)
                } else {
                    FlashcardBody(uiState = uiState, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun ArenaHeader(
    uiState: ArenaUiState,
    onSelectMode: (ArenaMode) -> Unit
) {
    val colors = LocalAppColors.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Coding Arena 编程闯关",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.inkPrimary
                )
                Text(
                    text = "${uiState.currentRank.title} · 历史最高连击 ${uiState.progress.bestQuizStreak}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary
                )
            }
            AccentTagPill(text = "${uiState.progress.totalXp} XP", accentColor = colors.warning)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ArenaMode.entries.forEach { mode ->
                val selected = mode == uiState.mode
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelectMode(mode) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) colors.accentSoft else colors.cardSurface,
                    border = BorderStroke(1.dp, if (selected) colors.accent else colors.cardBorder)
                ) {
                    Text(
                        text = mode.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (selected) colors.accent else colors.inkSecondary,
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackFilterRow(
    selectedTrack: String,
    onSelectTrack: (String) -> Unit
) {
    val colors = LocalAppColors.current
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(TRACK_OPTIONS) { (id, label) ->
            FilterChip(
                selected = id == selectedTrack,
                onClick = { onSelectTrack(id) },
                label = { Text(label, style = MaterialTheme.typography.labelMedium) },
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
private fun QuizBody(
    uiState: ArenaUiState,
    viewModel: ArenaViewModel
) {
    if (uiState.isRoundFinished) {
        RoundSummaryCard(uiState = uiState, onRestart = viewModel::onRestartRound)
        return
    }
    val question = uiState.currentQuestion ?: return
    val colors = LocalAppColors.current
    val haptics = LocalHapticFeedback.current
    val progressRatio = (uiState.currentIndex + 1).toFloat() / uiState.activeQuestions.size.toFloat()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "第 ${uiState.currentIndex + 1} / ${uiState.activeQuestions.size} 题",
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkSecondary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (uiState.currentStreak > 0) {
                    AccentTagPill("连击 x${uiState.currentStreak}", colors.warning)
                }
                AccentTagPill("+${uiState.sessionEarnedXp} XP", colors.success)
            }
        }
        LinearProgressIndicator(
            progress = { progressRatio },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = colors.accent,
            trackColor = colors.elevatedSurface
        )

        QuestionPromptCard(question = question)

        question.options.forEachIndexed { idx, optionText ->
            QuizOptionRow(
                optionText = optionText,
                optionIndex = idx,
                selectedIndex = uiState.selectedOptionIndex,
                correctIndex = question.correctIndex,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.onSelectOption(idx)
                }
            )
        }

        if (uiState.selectedOptionIndex != null) {
            ExplanationCard(
                isCorrect = uiState.selectedOptionIndex == question.correctIndex,
                explanation = question.explanation,
                isLastQuestion = uiState.currentIndex == uiState.activeQuestions.lastIndex,
                onNextClick = viewModel::onNextQuestion
            )
        }
    }
}

@Composable
private fun QuestionPromptCard(question: QuizQuestion) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AccentTagPill(question.languageLabel, colors.accent)
            AccentTagPill(question.difficulty, colors.violetAccent)
            AccentTagPill("+${question.xpReward} XP", colors.warning)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = question.prompt,
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary
        )
        if (!question.codeSnippet.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            SyntaxCodeBlock(
                code = question.codeSnippet,
                languageId = question.languageId,
                languageLabel = question.languageLabel,
                showLineNumbers = false
            )
        }
    }
}

@Composable
private fun QuizOptionRow(
    optionText: String,
    optionIndex: Int,
    selectedIndex: Int?,
    correctIndex: Int,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    val isRevealed = selectedIndex != null
    val isSelected = selectedIndex == optionIndex
    val isCorrectOption = optionIndex == correctIndex

    val borderColor = when {
        !isRevealed -> colors.cardBorder
        isCorrectOption -> colors.success
        isSelected -> colors.danger
        else -> colors.cardBorder
    }
    val containerColor = when {
        !isRevealed -> colors.cardSurface
        isCorrectOption -> colors.success.copy(alpha = 0.14f)
        isSelected -> colors.danger.copy(alpha = 0.14f)
        else -> colors.cardSurface
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isRevealed, onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AccentTagPill(
                text = ('A' + optionIndex).toString(),
                accentColor = if (isRevealed && isCorrectOption) colors.success else colors.accent
            )
            Text(
                text = optionText,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkPrimary,
                modifier = Modifier.weight(1f)
            )
            if (isRevealed && isCorrectOption) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = colors.success, modifier = Modifier.size(18.dp))
            } else if (isRevealed && isSelected) {
                Icon(Icons.Outlined.Close, contentDescription = null, tint = colors.danger, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun ExplanationCard(
    isCorrect: Boolean,
    explanation: String,
    isLastQuestion: Boolean,
    onNextClick: () -> Unit
) {
    val colors = LocalAppColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.elevatedSurface,
        border = BorderStroke(1.dp, if (isCorrect) colors.success else colors.warning)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isCorrect) "回答精准！解析：" else "再仔细看看解析：",
                style = MaterialTheme.typography.titleMedium,
                color = if (isCorrect) colors.success else colors.warning
            )
            Text(
                text = explanation,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkPrimary
            )
            Button(
                onClick = onNextClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = if (isLastQuestion) "查看本轮战绩" else "下一题")
            }
        }
    }
}

@Composable
private fun RoundSummaryCard(
    uiState: ArenaUiState,
    onRestart: () -> Unit
) {
    val colors = LocalAppColors.current
    val total = uiState.activeQuestions.size.coerceAtLeast(1)
    val accuracy = (uiState.correctCount * 100) / total

    AppSectionCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.EmojiEvents,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = colors.warning
            )
            Text(
                text = "本轮挑战完成！",
                style = MaterialTheme.typography.titleLarge,
                color = colors.inkPrimary
            )
            Text(
                text = "答对 ${uiState.correctCount}/$total 题 · 正确率 $accuracy%",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.accent
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AccentTagPill("获得 +${uiState.sessionEarnedXp} XP", colors.success)
                AccentTagPill("最高连击 ${uiState.roundBestStreak}", colors.warning)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onRestart,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(" 再来一轮挑战")
            }
        }
    }
}

@Composable
private fun FlashcardBody(
    uiState: ArenaUiState,
    viewModel: ArenaViewModel
) {
    val question = uiState.currentQuestion ?: return
    val colors = LocalAppColors.current
    val rotation by animateFloatAsState(
        targetValue = if (uiState.isFlashcardFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 360),
        label = "flashcard_flip"
    )
    val isBackVisible = rotation > 90f

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "闪卡 ${uiState.currentIndex + 1} / ${uiState.activeQuestions.size}",
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkSecondary
            )
            AccentTagPill("点击卡片翻转", colors.accent)
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 12f * density
                }
                .clickable(onClick = viewModel::onFlipFlashcard),
            shape = RoundedCornerShape(20.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, if (isBackVisible) colors.success else colors.accent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
                    .graphicsLayer {
                        if (isBackVisible) rotationY = 180f
                    }
            ) {
                if (!isBackVisible) {
                    FlashcardFront(question = question)
                } else {
                    FlashcardBack(question = question)
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { viewModel.onStepFlashcard(-1) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("上一张")
            }
            Button(
                onClick = viewModel::onFlipFlashcard,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.violetAccent)
            ) {
                Icon(Icons.Outlined.Flip, contentDescription = null, modifier = Modifier.size(16.dp))
                Text(" 翻转")
            }
            OutlinedButton(
                onClick = { viewModel.onStepFlashcard(1) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("下一张")
            }
        }
    }
}

@Composable
private fun FlashcardFront(question: QuizQuestion) {
    val colors = LocalAppColors.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AccentTagPill(question.languageLabel, colors.accent)
            AccentTagPill("思考题面", colors.warning)
        }
        Text(
            text = question.prompt,
            style = MaterialTheme.typography.titleLarge,
            color = colors.inkPrimary
        )
        if (!question.codeSnippet.isNullOrBlank()) {
            SyntaxCodeBlock(
                code = question.codeSnippet,
                languageId = question.languageId,
                languageLabel = question.languageLabel,
                showLineNumbers = false
            )
        }
    }
}

@Composable
private fun FlashcardBack(question: QuizQuestion) {
    val colors = LocalAppColors.current
    val answer = question.options.getOrElse(question.correctIndex) { "" }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AccentTagPill("核心答案与解析", colors.success)
        Text(
            text = answer,
            style = MaterialTheme.typography.titleLarge,
            color = colors.success,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = question.explanation,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.inkPrimary
        )
    }
}
