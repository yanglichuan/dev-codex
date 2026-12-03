package com.devcodex.app.ui.screens.arena

import com.devcodex.app.domain.model.DeveloperRank
import com.devcodex.app.domain.model.QuizQuestion
import com.devcodex.app.domain.model.UserProgress

/**
 * Interactive training mode inside [ArenaScreen].
 */
enum class ArenaMode(val title: String) {
    QUIZ("实战测验"),
    FLASHCARD("闪卡速记")
}

/**
 * Immutable UI state rendered by [ArenaScreen].
 */
data class ArenaUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val mode: ArenaMode = ArenaMode.QUIZ,
    val selectedTrack: String = "ALL",
    val activeQuestions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val correctCount: Int = 0,
    val currentStreak: Int = 0,
    val roundBestStreak: Int = 0,
    val sessionEarnedXp: Int = 0,
    val isRoundFinished: Boolean = false,
    val isFlashcardFlipped: Boolean = false,
    val progress: UserProgress = UserProgress()
) {
    val currentQuestion: QuizQuestion?
        get() = activeQuestions.getOrNull(currentIndex)

    val currentRank: DeveloperRank
        get() = DeveloperRank.fromXp(progress.totalXp)
}
