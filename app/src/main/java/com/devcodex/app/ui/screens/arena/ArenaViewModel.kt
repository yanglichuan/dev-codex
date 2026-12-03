package com.devcodex.app.ui.screens.arena

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcodex.app.domain.model.QuizQuestion
import com.devcodex.app.domain.model.UserProgress
import com.devcodex.app.domain.repository.HandbookRepository
import com.devcodex.app.domain.repository.UserProgressRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException

private const val LOG_TAG = "ArenaViewModel"
private const val SUBSCRIPTION_TIMEOUT_MS = 5_000L
private const val QUIZ_ROUND_LIMIT = 8

/**
 * Coordinates gamified coding quizzes, combo streaks, XP rewards, and 3D flip flashcards.
 */
class ArenaViewModel(
    private val handbookRepository: HandbookRepository,
    private val userProgressRepository: UserProgressRepository
) : ViewModel() {

    private var allQuestions: List<QuizQuestion> = emptyList()
    private val sessionState = MutableStateFlow(ArenaUiState())

    val uiState: StateFlow<ArenaUiState> = combine(
        sessionState,
        userProgressRepository.progressFlow
    ) { session, progress ->
        session.copy(progress = progress)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(SUBSCRIPTION_TIMEOUT_MS),
        initialValue = ArenaUiState()
    )

    init {
        loadQuestions()
    }

    /** Retries loading bundled quiz questions. */
    fun onRetryLoad() {
        loadQuestions()
    }

    /** Switches between Quiz Challenge and Flashcard Drill modes. */
    fun onSelectMode(mode: ArenaMode) {
        sessionState.update { it.copy(mode = mode, isFlashcardFlipped = false) }
    }

    /** Filters quiz and flashcard deck by language [trackId] (`ALL` for mixed round). */
    fun onSelectTrack(trackId: String) {
        startNewRound(trackId = trackId, shuffle = true)
    }

    /** Records user's multiple-choice answer and updates combo streak / XP counters. */
    fun onSelectOption(optionIndex: Int) {
        val current = sessionState.value
        if (current.selectedOptionIndex != null || current.isRoundFinished) return
        val question = current.currentQuestion ?: return
        val isCorrect = optionIndex == question.correctIndex
        val nextStreak = if (isCorrect) current.currentStreak + 1 else 0
        val nextBestStreak = maxOf(current.roundBestStreak, nextStreak)
        val bonus = if (isCorrect) question.xpReward + (nextStreak - 1) * 5 else 0

        sessionState.update {
            it.copy(
                selectedOptionIndex = optionIndex,
                correctCount = it.correctCount + if (isCorrect) 1 else 0,
                currentStreak = nextStreak,
                roundBestStreak = nextBestStreak,
                sessionEarnedXp = it.sessionEarnedXp + bonus
            )
        }
    }

    /** Advances to the next quiz question or completes the round and persists XP. */
    fun onNextQuestion() {
        val current = sessionState.value
        val nextIndex = current.currentIndex + 1
        if (nextIndex >= current.activeQuestions.size) {
            finishRound(current.sessionEarnedXp, current.roundBestStreak)
        } else {
            sessionState.update {
                it.copy(
                    currentIndex = nextIndex,
                    selectedOptionIndex = null,
                    isFlashcardFlipped = false
                )
            }
        }
    }

    /** Restarts a fresh shuffled round in the active track. */
    fun onRestartRound() {
        startNewRound(trackId = sessionState.value.selectedTrack, shuffle = true)
    }

    /** Flips the active flashcard between question front and explanation back. */
    fun onFlipFlashcard() {
        sessionState.update { it.copy(isFlashcardFlipped = !it.isFlashcardFlipped) }
    }

    /** Steps forward or backward in Flashcard mode. */
    fun onStepFlashcard(delta: Int) {
        sessionState.update { current ->
            if (current.activeQuestions.isEmpty()) return@update current
            val nextIndex = (current.currentIndex + delta).mod(current.activeQuestions.size)
            current.copy(currentIndex = nextIndex, isFlashcardFlipped = false)
        }
    }

    private fun loadQuestions() {
        viewModelScope.launch {
            sessionState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                allQuestions = handbookRepository.getQuizQuestions()
                startNewRound(trackId = "ALL", shuffle = false)
            } catch (exception: IOException) {
                Log.e(LOG_TAG, "Failed reading quiz questions", exception)
                sessionState.update { it.copy(isLoading = false, errorMessage = "题库读取失败，请重试") }
            } catch (exception: SerializationException) {
                Log.e(LOG_TAG, "Failed parsing quiz questions", exception)
                sessionState.update { it.copy(isLoading = false, errorMessage = "题库格式异常") }
            }
        }
    }

    private fun startNewRound(trackId: String, shuffle: Boolean) {
        val pool = when (trackId) {
            "ALL" -> allQuestions
            "SYS" -> allQuestions.filter { it.languageId in setOf("rust", "go", "cpp", "java") }
            "WEB" -> allQuestions.filter { it.languageId in setOf("kotlin", "typescript", "javascript", "swift") }
            "OPS" -> allQuestions.filter { it.languageId in setOf("python", "sql", "bash", "git", "algorithms") }
            else -> allQuestions.filter { it.languageId == trackId }
        }
        val ordered = if (shuffle) pool.shuffled() else pool
        val roundQuestions = ordered.take(QUIZ_ROUND_LIMIT)
        sessionState.update { current ->
            current.copy(
                isLoading = false,
                errorMessage = null,
                selectedTrack = trackId,
                activeQuestions = roundQuestions,
                currentIndex = 0,
                selectedOptionIndex = null,
                correctCount = 0,
                currentStreak = 0,
                roundBestStreak = 0,
                sessionEarnedXp = 0,
                isRoundFinished = false,
                isFlashcardFlipped = false
            )
        }
    }

    private fun finishRound(earnedXp: Int, roundBestStreak: Int) {
        sessionState.update { it.copy(isRoundFinished = true) }
        viewModelScope.launch {
            try {
                userProgressRepository.recordQuizCompletion(earnedXp, roundBestStreak)
            } catch (exception: IOException) {
                Log.e(LOG_TAG, "Unable to persist quiz completion XP", exception)
            }
        }
    }
}
