package com.devcodex.app.domain.repository

import com.devcodex.app.domain.model.CustomSnippet
import com.devcodex.app.domain.model.UserProgress
import kotlinx.coroutines.flow.Flow

/**
 * Persistence contract for mastered topics, bookmarks, XP progression, and custom snippets.
 */
interface UserProgressRepository {
    val progressFlow: Flow<UserProgress>

    /** Toggles mastery state for [topicId] and adjusts XP when newly mastered. */
    suspend fun toggleMastered(topicId: String, xpReward: Int = DEFAULT_TOPIC_XP)

    /** Toggles bookmark status for [topicId]. */
    suspend fun toggleBookmark(topicId: String)

    /** Records completion of a quiz session and updates best combo streak. */
    suspend fun recordQuizCompletion(earnedXp: Int, streak: Int)

    /** Creates or updates a [CustomSnippet] in the personal snippet vault. */
    suspend fun upsertSnippet(snippet: CustomSnippet)

    /** Deletes a personal snippet identified by [snippetId]. */
    suspend fun deleteSnippet(snippetId: String)

    /** Clears all mastered topics, bookmarks, XP stats, and custom snippets. */
    suspend fun resetProgress()

    companion object {
        const val DEFAULT_TOPIC_XP = 25
    }
}
