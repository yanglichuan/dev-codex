package com.devcodex.app.ui.screens.codex

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcodex.app.domain.model.HandbookGroup
import com.devcodex.app.domain.model.HandbookSearchHit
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

private const val LOG_TAG = "CodexViewModel"
private const val SUBSCRIPTION_TIMEOUT_MS = 5_000L

/**
 * Drives the multi-language Codex handbook directory, instant fuzzy search, and daily spotlight.
 */
class CodexViewModel(
    private val handbookRepository: HandbookRepository,
    userProgressRepository: UserProgressRepository
) : ViewModel() {

    private val manualsState = MutableStateFlow<List<LanguageManual>>(emptyList())
    private val selectedGroupState = MutableStateFlow<HandbookGroup?>(null)
    private val searchQueryState = MutableStateFlow("")
    private val spotlightIndexState = MutableStateFlow(0)
    private val loadState = MutableStateFlow<Pair<Boolean, String?>>(true to null)

    val uiState: StateFlow<CodexUiState> = combine(
        manualsState,
        selectedGroupState,
        searchQueryState,
        spotlightIndexState,
        userProgressRepository.progressFlow,
        loadState
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val manuals = values[0] as List<LanguageManual>
        val selectedGroup = values[1] as HandbookGroup?
        val query = values[2] as String
        val spotlightIndex = values[3] as Int
        val progress = values[4] as UserProgress
        @Suppress("UNCHECKED_CAST")
        val status = values[5] as Pair<Boolean, String?>

        buildUiState(manuals, selectedGroup, query, spotlightIndex, progress, status.first, status.second)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(SUBSCRIPTION_TIMEOUT_MS),
        initialValue = CodexUiState()
    )

    init {
        loadCatalog()
    }

    /** Retries loading bundled handbook assets after a transient failure. */
    fun onRetryLoad() {
        loadCatalog()
    }

    /** Filters visible language cards by [group], or shows all when null. */
    fun onGroupSelected(group: HandbookGroup?) {
        selectedGroupState.value = group
    }

    /** Updates the live search query string across all manuals and topics. */
    fun onSearchQueryChanged(query: String) {
        searchQueryState.value = query
    }

    /** Advances to the next curated programming idiom in the daily spotlight card. */
    fun onCycleSpotlight() {
        spotlightIndexState.value += 1
    }

    private fun loadCatalog() {
        viewModelScope.launch {
            loadState.value = true to null
            try {
                val manuals = handbookRepository.getManuals()
                manualsState.value = manuals
                loadState.value = false to null
            } catch (exception: IOException) {
                Log.e(LOG_TAG, "Failed reading handbook catalog", exception)
                loadState.value = false to "手册资源读取失败，请重试"
            } catch (exception: SerializationException) {
                Log.e(LOG_TAG, "Failed parsing handbook catalog", exception)
                loadState.value = false to "手册数据格式异常"
            }
        }
    }

    private fun buildUiState(
        manuals: List<LanguageManual>,
        selectedGroup: HandbookGroup?,
        query: String,
        spotlightIndex: Int,
        progress: UserProgress,
        isLoading: Boolean,
        errorMessage: String?
    ): CodexUiState {
        val filtered = if (selectedGroup == null) {
            manuals
        } else {
            manuals.filter { it.group == selectedGroup }
        }
        val allHits = manuals.flatMap { manual ->
            manual.topics.map { topic -> HandbookSearchHit(manual = manual, topic = topic) }
        }
        val spotlight = if (allHits.isNotEmpty()) {
            allHits[spotlightIndex.mod(allHits.size)]
        } else {
            null
        }
        val searchHits = computeSearchHits(allHits, query)
        return CodexUiState(
            isLoading = isLoading,
            errorMessage = errorMessage,
            allManuals = manuals,
            filteredManuals = filtered,
            selectedGroup = selectedGroup,
            searchQuery = query,
            searchHits = searchHits,
            spotlightHit = spotlight,
            progress = progress,
            totalTopicsCount = allHits.size
        )
    }

    private fun computeSearchHits(
        allHits: List<HandbookSearchHit>,
        query: String
    ): List<HandbookSearchHit> {
        val normalized = query.trim().lowercase()
        if (normalized.isEmpty()) return emptyList()
        return allHits.filter { hit ->
            hit.manual.name.lowercase().contains(normalized) ||
                hit.manual.shortBadge.lowercase().contains(normalized) ||
                hit.topic.title.lowercase().contains(normalized) ||
                hit.topic.summary.lowercase().contains(normalized) ||
                hit.topic.category.lowercase().contains(normalized) ||
                hit.topic.code.lowercase().contains(normalized)
        }
    }
}
