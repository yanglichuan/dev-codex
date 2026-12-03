package com.devcodex.app.data.preferences

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.devcodex.app.domain.model.CustomSnippet
import com.devcodex.app.domain.model.UserProgress
import com.devcodex.app.domain.repository.UserProgressRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val PROGRESS_STORE_NAME = "devcodex_user_progress"
private const val LOG_TAG = "UserProgressRepo"

private val Context.userProgressStore: DataStore<Preferences> by preferencesDataStore(
    name = PROGRESS_STORE_NAME
)

/**
 * Jetpack DataStore implementation of [UserProgressRepository] storing progress as serialized JSON.
 */
class DataStoreUserProgressRepository(
    private val context: Context,
    private val json: Json = Json { ignoreUnknownKeys = true }
) : UserProgressRepository {

    override val progressFlow: Flow<UserProgress> = context.userProgressStore.data
        .catch { exception ->
            if (exception is IOException) {
                Log.w(LOG_TAG, "Failed reading user progress; using defaults.", exception)
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { stored ->
            decodeProgress(stored[KEY_PROGRESS_JSON])
        }

    override suspend fun toggleMastered(topicId: String, xpReward: Int) {
        mutateProgress { current ->
            val wasMastered = topicId in current.masteredTopicIds
            val updatedIds = if (wasMastered) {
                current.masteredTopicIds - topicId
            } else {
                current.masteredTopicIds + topicId
            }
            val updatedXp = if (wasMastered) {
                (current.totalXp - xpReward).coerceAtLeast(0)
            } else {
                current.totalXp + xpReward
            }
            current.copy(masteredTopicIds = updatedIds, totalXp = updatedXp)
        }
    }

    override suspend fun toggleBookmark(topicId: String) {
        mutateProgress { current ->
            val updatedBookmarks = if (topicId in current.bookmarkedTopicIds) {
                current.bookmarkedTopicIds - topicId
            } else {
                current.bookmarkedTopicIds + topicId
            }
            current.copy(bookmarkedTopicIds = updatedBookmarks)
        }
    }

    override suspend fun recordQuizCompletion(earnedXp: Int, streak: Int) {
        mutateProgress { current ->
            current.copy(
                totalXp = current.totalXp + earnedXp.coerceAtLeast(0),
                quizzesCompleted = current.quizzesCompleted + 1,
                bestQuizStreak = maxOf(current.bestQuizStreak, streak)
            )
        }
    }

    override suspend fun upsertSnippet(snippet: CustomSnippet) {
        mutateProgress { current ->
            val remaining = current.customSnippets.filterNot { it.id == snippet.id }
            current.copy(customSnippets = listOf(snippet) + remaining)
        }
    }

    override suspend fun deleteSnippet(snippetId: String) {
        mutateProgress { current ->
            current.copy(
                customSnippets = current.customSnippets.filterNot { it.id == snippetId }
            )
        }
    }

    override suspend fun resetProgress() {
        mutateProgress { UserProgress() }
    }

    private suspend fun mutateProgress(transform: (UserProgress) -> UserProgress) {
        try {
            context.userProgressStore.edit { preferences ->
                val current = decodeProgress(preferences[KEY_PROGRESS_JSON])
                val next = transform(current)
                preferences[KEY_PROGRESS_JSON] = json.encodeToString(next)
            }
        } catch (exception: IOException) {
            Log.e(LOG_TAG, "Failed persisting user progress", exception)
            throw exception
        }
    }

    private fun decodeProgress(rawJson: String?): UserProgress {
        if (rawJson.isNullOrBlank()) return UserProgress()
        return try {
            json.decodeFromString<UserProgress>(rawJson)
        } catch (exception: SerializationException) {
            Log.e(LOG_TAG, "Corrupted user progress JSON; resetting view to defaults", exception)
            UserProgress()
        }
    }

    private companion object {
        val KEY_PROGRESS_JSON = stringPreferencesKey("user_progress_json")
    }
}
