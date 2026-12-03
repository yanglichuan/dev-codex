package com.devcodex.app.ui.screens.vault

import com.devcodex.app.domain.model.CustomSnippet
import com.devcodex.app.domain.model.DeveloperRank
import com.devcodex.app.domain.model.HandbookSearchHit
import com.devcodex.app.domain.model.LanguageManual
import com.devcodex.app.domain.model.UserProgress

/**
 * Sub-tabs displayed inside [VaultScreen].
 */
enum class VaultTab(val title: String) {
    BOOKMARKS("收藏专题"),
    SNIPPETS("代码片段库")
}

/**
 * Per-language mastery progress summary shown in the Vault mastery chart.
 */
data class LanguageMasteryStat(
    val manual: LanguageManual,
    val masteredCount: Int,
    val totalCount: Int
)

/**
 * Immutable UI state rendered by [VaultScreen].
 */
data class VaultUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val activeTab: VaultTab = VaultTab.BOOKMARKS,
    val progress: UserProgress = UserProgress(),
    val bookmarkedHits: List<HandbookSearchHit> = emptyList(),
    val languageStats: List<LanguageMasteryStat> = emptyList(),
    val totalTopicCount: Int = 0,
    val isEditorOpen: Boolean = false
) {
    val currentRank: DeveloperRank get() = DeveloperRank.fromXp(progress.totalXp)
    val customSnippets: List<CustomSnippet> get() = progress.customSnippets
}
