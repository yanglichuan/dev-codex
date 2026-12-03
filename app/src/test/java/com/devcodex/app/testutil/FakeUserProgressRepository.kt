package com.devcodex.app.testutil

import com.devcodex.app.domain.model.CustomSnippet
import com.devcodex.app.domain.model.UserProgress
import com.devcodex.app.domain.repository.UserProgressRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * In-memory [UserProgressRepository] test double with configurable write-failure simulation.
 */
class FakeUserProgressRepository(
    initial: UserProgress = UserProgress()
) : UserProgressRepository {

    private val backingFlow = MutableStateFlow(initial)
    var shouldThrowOnWrite: Boolean = false

    override val progressFlow: Flow<UserProgress> = backingFlow

    override suspend fun toggleMastered(topicId: String, xpReward: Int) {
        if (shouldThrowOnWrite) throw IOException("Simulated write error")
        backingFlow.update { current ->
            val wasMastered = topicId in current.masteredTopicIds
            current.copy(
                masteredTopicIds = if (wasMastered) current.masteredTopicIds - topicId else current.masteredTopicIds + topicId,
                totalXp = if (wasMastered) (current.totalXp - xpReward).coerceAtLeast(0) else current.totalXp + xpReward
            )
        }
    }

    override suspend fun toggleBookmark(topicId: String) {
        if (shouldThrowOnWrite) throw IOException("Simulated write error")
        backingFlow.update { current ->
            val next = if (topicId in current.bookmarkedTopicIds) {
                current.bookmarkedTopicIds - topicId
            } else {
                current.bookmarkedTopicIds + topicId
            }
            current.copy(bookmarkedTopicIds = next)
        }
    }

    override suspend fun recordQuizCompletion(earnedXp: Int, streak: Int) {
        if (shouldThrowOnWrite) throw IOException("Simulated write error")
        backingFlow.update { current ->
            current.copy(
                totalXp = current.totalXp + earnedXp.coerceAtLeast(0),
                quizzesCompleted = current.quizzesCompleted + 1,
                bestQuizStreak = maxOf(current.bestQuizStreak, streak)
            )
        }
    }

    override suspend fun upsertSnippet(snippet: CustomSnippet) {
        if (shouldThrowOnWrite) throw IOException("Simulated write error")
        backingFlow.update { current ->
            val remaining = current.customSnippets.filterNot { it.id == snippet.id }
            current.copy(customSnippets = listOf(snippet) + remaining)
        }
    }

    override suspend fun deleteSnippet(snippetId: String) {
        if (shouldThrowOnWrite) throw IOException("Simulated write error")
        backingFlow.update { current ->
            current.copy(customSnippets = current.customSnippets.filterNot { it.id == snippetId })
        }
    }

    override suspend fun resetProgress() {
        if (shouldThrowOnWrite) throw IOException("Simulated write error")
        backingFlow.value = UserProgress()
    }
}
