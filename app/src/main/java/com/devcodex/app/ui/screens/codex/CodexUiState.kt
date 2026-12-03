package com.devcodex.app.ui.screens.codex

import com.devcodex.app.domain.model.DeveloperRank
import com.devcodex.app.domain.model.HandbookGroup
import com.devcodex.app.domain.model.HandbookSearchHit
import com.devcodex.app.domain.model.LanguageManual
import com.devcodex.app.domain.model.UserProgress

/**
 * Immutable UI state rendered by [CodexScreen].
 */
data class CodexUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val allManuals: List<LanguageManual> = emptyList(),
    val filteredManuals: List<LanguageManual> = emptyList(),
    val selectedGroup: HandbookGroup? = null,
    val searchQuery: String = "",
    val searchHits: List<HandbookSearchHit> = emptyList(),
    val spotlightHit: HandbookSearchHit? = null,
    val progress: UserProgress = UserProgress(),
    val totalTopicsCount: Int = 0
) {
    val currentRank: DeveloperRank get() = DeveloperRank.fromXp(progress.totalXp)
    val rankProgress: Float get() = DeveloperRank.progressToNext(progress.totalXp)
    val nextRankXp: Int? get() = DeveloperRank.nextThreshold(progress.totalXp)
    val isSearching: Boolean get() = searchQuery.isNotBlank()
}
