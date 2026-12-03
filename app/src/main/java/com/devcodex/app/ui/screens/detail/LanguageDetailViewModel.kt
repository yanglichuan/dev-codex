package com.devcodex.app.ui.screens.detail

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcodex.app.domain.model.LanguageManual
import com.devcodex.app.domain.model.UserProgress
import com.devcodex.app.domain.repository.HandbookRepository
import com.devcodex.app.domain.repository.UserProgressRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException

private const val LOG_TAG = "LanguageDetailVM"
private const val SUBSCRIPTION_TIMEOUT_MS = 5_000L

/**
 * Coordinates single-language manual loading, category filtering, bookmarking, and mastery tracking.
 */
class LanguageDetailViewModel(
    private val languageId: String,
    private val initialTopicId: String?,
    private val handbookRepository: HandbookRepository,
    private val userProgressRepository: UserProgressRepository
) : ViewModel() {

    private val manualState = MutableStateFlow<LanguageManual?>(null)
    private val selectedCategoryState = MutableStateFlow<String?>(null)
    private val statusState = MutableStateFlow<Pair<Boolean, String?>>(true to null)

    val uiState: StateFlow<LanguageDetailUiState> = combine(
        manualState,
        selectedCategoryState,
        userProgressRepository.progressFlow,
        statusState
    ) { manual, category, progress, status ->
        val categories = manual?.topics?.map { it.category }?.distinct().orEmpty()
        val topics = if (category == null) {
            manual?.topics.orEmpty()
        } else {
            manual?.topics?.filter { it.category == category }.orEmpty()
        }
        LanguageDetailUiState(
            isLoading = status.first,
            errorMessage = status.second,
            manual = manual,
            selectedCategory = category,
            visibleTopics = topics,
            availableCategories = categories,
            highlightedTopicId = initialTopicId,
            progress = progress
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(SUBSCRIPTION_TIMEOUT_MS),
        initialValue = LanguageDetailUiState()
    )

    init {
        loadManual()
    }

    /** Retries loading the requested language manual. */
    fun onRetryLoad() {
        loadManual()
    }

    /** Filters visible topics by [category], or displays all when null. */
    fun onCategorySelected(category: String?) {
        selectedCategoryState.value = category
    }

    /** Toggles bookmark state for [topicId]. */
    fun onToggleBookmark(topicId: String) {
        viewModelScope.launch {
            try {
                userProgressRepository.toggleBookmark(topicId)
            } catch (exception: IOException) {
                Log.e(LOG_TAG, "Unable to toggle bookmark for $topicId", exception)
            }
        }
    }

    /** Toggles mastered state and updates XP for [topicId]. */
    fun onToggleMastered(topicId: String) {
        viewModelScope.launch {
            try {
                userProgressRepository.toggleMastered(topicId)
            } catch (exception: IOException) {
                Log.e(LOG_TAG, "Unable to toggle mastery for $topicId", exception)
            }
        }
    }

    private fun loadManual() {
        viewModelScope.launch {
            statusState.value = true to null
            try {
                val loaded = handbookRepository.getManualById(languageId)
                manualState.value = loaded
                statusState.value = false to if (loaded == null) "未找到语言手册：$languageId" else null
            } catch (exception: IOException) {
                Log.e(LOG_TAG, "Failed reading manual $languageId", exception)
                statusState.value = false to "读取手册失败，请重试"
            } catch (exception: SerializationException) {
                Log.e(LOG_TAG, "Failed parsing manual $languageId", exception)
                statusState.value = false to "手册内容解析异常"
            }
        }
    }
}
