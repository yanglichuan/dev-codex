package com.devcodex.app.ui.screens.vault

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcodex.app.domain.model.CustomSnippet
import com.devcodex.app.domain.model.HandbookSearchHit
import com.devcodex.app.domain.model.LanguageManual
import com.devcodex.app.domain.model.UserProgress
import com.devcodex.app.domain.repository.HandbookRepository
import com.devcodex.app.domain.repository.UserProgressRepository
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException

private const val LOG_TAG = "VaultViewModel"
private const val SUBSCRIPTION_TIMEOUT_MS = 5_000L

/**
 * Coordinates developer mastery analytics, saved handbook bookmarks, and personal code snippets.
 */
class VaultViewModel(
    private val handbookRepository: HandbookRepository,
    private val userProgressRepository: UserProgressRepository
) : ViewModel() {

    private val manualsState = MutableStateFlow<List<LanguageManual>>(emptyList())
    private val activeTabState = MutableStateFlow(VaultTab.BOOKMARKS)
    private val isEditorOpenState = MutableStateFlow(false)
    private val statusState = MutableStateFlow<Pair<Boolean, String?>>(true to null)

    val uiState: StateFlow<VaultUiState> = combine(
        manualsState,
        activeTabState,
        isEditorOpenState,
        userProgressRepository.progressFlow,
        statusState
    ) { manuals, activeTab, isEditorOpen, progress, status ->
        buildVaultState(manuals, activeTab, isEditorOpen, progress, status.first, status.second)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(SUBSCRIPTION_TIMEOUT_MS),
        initialValue = VaultUiState()
    )

    init {
        loadManuals()
    }

    /** Retries loading handbook manuals for bookmark resolution. */
    fun onRetryLoad() {
        loadManuals()
    }

    /** Switches between Bookmarks and Personal Snippets sub-tabs. */
    fun onSelectTab(tab: VaultTab) {
        activeTabState.value = tab
    }

    /** Opens or closes the new custom snippet creation dialog. */
    fun onSetEditorOpen(isOpen: Boolean) {
        isEditorOpenState.value = isOpen
    }

    /** Removes a bookmark by [topicId]. */
    fun onRemoveBookmark(topicId: String) {
        viewModelScope.launch {
            try {
                userProgressRepository.toggleBookmark(topicId)
            } catch (exception: IOException) {
                Log.e(LOG_TAG, "Failed removing bookmark $topicId", exception)
            }
        }
    }

    /** Saves a new custom snippet into the user's Vault. */
    fun onSaveSnippet(title: String, languageId: String, code: String, note: String) {
        val trimmedTitle = title.trim()
        val trimmedCode = code.trim()
        if (trimmedTitle.isEmpty() || trimmedCode.isEmpty()) return
        val snippet = CustomSnippet(
            id = UUID.randomUUID().toString(),
            title = trimmedTitle,
            languageId = languageId,
            code = trimmedCode,
            note = note.trim(),
            updatedAtEpochMs = System.currentTimeMillis()
        )
        viewModelScope.launch {
            try {
                userProgressRepository.upsertSnippet(snippet)
                isEditorOpenState.value = false
            } catch (exception: IOException) {
                Log.e(LOG_TAG, "Failed saving custom snippet", exception)
            }
        }
    }

    /** Deletes a personal snippet identified by [snippetId]. */
    fun onDeleteSnippet(snippetId: String) {
        viewModelScope.launch {
            try {
                userProgressRepository.deleteSnippet(snippetId)
            } catch (exception: IOException) {
                Log.e(LOG_TAG, "Failed deleting snippet $snippetId", exception)
            }
        }
    }

    private fun loadManuals() {
        viewModelScope.launch {
            statusState.value = true to null
            try {
                manualsState.value = handbookRepository.getManuals()
                statusState.value = false to null
            } catch (exception: IOException) {
                Log.e(LOG_TAG, "Failed loading manuals for Vault", exception)
                statusState.value = false to "仓库资源读取失败"
            } catch (exception: SerializationException) {
                Log.e(LOG_TAG, "Malformed manuals JSON for Vault", exception)
                statusState.value = false to "仓库数据解析异常"
            }
        }
    }

    private fun buildVaultState(
        manuals: List<LanguageManual>,
        activeTab: VaultTab,
        isEditorOpen: Boolean,
        progress: UserProgress,
        isLoading: Boolean,
        errorMessage: String?
    ): VaultUiState {
        val bookmarked = manuals.flatMap { manual ->
            manual.topics
                .filter { it.id in progress.bookmarkedTopicIds }
                .map { topic -> HandbookSearchHit(manual = manual, topic = topic) }
        }
        val stats = manuals.map { manual ->
            LanguageMasteryStat(
                manual = manual,
                masteredCount = manual.topics.count { it.id in progress.masteredTopicIds },
                totalCount = manual.topics.size
            )
        }.sortedByDescending { stat -> stat.masteredCount }

        return VaultUiState(
            isLoading = isLoading,
            errorMessage = errorMessage,
            activeTab = activeTab,
            progress = progress,
            bookmarkedHits = bookmarked,
            languageStats = stats,
            totalTopicCount = manuals.sumOf { it.topics.size },
            isEditorOpen = isEditorOpen
        )
    }
}
