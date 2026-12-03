package com.devcodex.app.ui.screens.detail

import com.devcodex.app.domain.model.HandbookTopic
import com.devcodex.app.domain.model.LanguageManual
import com.devcodex.app.domain.model.UserProgress

/**
 * Immutable UI state rendered by [LanguageDetailScreen].
 */
data class LanguageDetailUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val manual: LanguageManual? = null,
    val selectedCategory: String? = null,
    val visibleTopics: List<HandbookTopic> = emptyList(),
    val availableCategories: List<String> = emptyList(),
    val highlightedTopicId: String? = null,
    val progress: UserProgress = UserProgress()
) {
    val masteredCount: Int
        get() = manual?.topics?.count { it.id in progress.masteredTopicIds } ?: 0
}
