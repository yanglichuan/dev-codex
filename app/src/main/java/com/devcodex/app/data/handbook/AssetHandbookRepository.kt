package com.devcodex.app.data.handbook

import android.content.Context
import android.util.Log
import com.devcodex.app.core.common.DispatcherProvider
import com.devcodex.app.domain.model.HandbookSearchHit
import com.devcodex.app.domain.model.LabCatalog
import com.devcodex.app.domain.model.LanguageManual
import com.devcodex.app.domain.model.QuizQuestion
import com.devcodex.app.domain.model.RosettaCatalog
import com.devcodex.app.domain.repository.HandbookRepository
import java.io.IOException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private const val LOG_TAG = "AssetHandbookRepo"
private const val PATH_LANGUAGES = "handbook/languages.json"
private const val PATH_ROSETTA = "handbook/rosetta.json"
private const val PATH_QUIZZES = "handbook/quizzes.json"
private const val PATH_LAB_PRESETS = "handbook/lab_presets.json"

/**
 * Abstraction for reading bundled text assets to keep repository logic JVM-testable.
 */
fun interface AssetTextReader {
    /** Reads UTF-8 text from [assetPath]. */
    fun readUtf8(assetPath: String): String
}

/**
 * Android [Context.getAssets]-backed [AssetTextReader].
 */
class AndroidAssetTextReader(private val context: Context) : AssetTextReader {
    override fun readUtf8(assetPath: String): String {
        return context.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use { reader ->
            reader.readText()
        }
    }
}

/**
 * JSON-asset-backed [HandbookRepository] with thread-safe in-memory caching.
 */
class AssetHandbookRepository(
    private val assetReader: AssetTextReader,
    private val dispatchers: DispatcherProvider,
    private val json: Json = Json { ignoreUnknownKeys = true }
) : HandbookRepository {

    private val cacheMutex = Mutex()
    private var cachedManuals: List<LanguageManual>? = null
    private var cachedRosetta: RosettaCatalog? = null
    private var cachedQuizzes: List<QuizQuestion>? = null
    private var cachedLabCatalog: LabCatalog? = null

    override suspend fun getManuals(): List<LanguageManual> {
        cachedManuals?.let { return it }
        return cacheMutex.withLock {
            cachedManuals?.let { return@withLock it }
            val parsed = decodeAsset<List<LanguageManual>>(PATH_LANGUAGES)
            cachedManuals = parsed
            parsed
        }
    }

    override suspend fun getManualById(languageId: String): LanguageManual? {
        return getManuals().firstOrNull { manual -> manual.id == languageId }
    }

    override suspend fun getRosettaCatalog(): RosettaCatalog {
        cachedRosetta?.let { return it }
        return cacheMutex.withLock {
            cachedRosetta?.let { return@withLock it }
            val parsed = decodeAsset<RosettaCatalog>(PATH_ROSETTA)
            cachedRosetta = parsed
            parsed
        }
    }

    override suspend fun getQuizQuestions(): List<QuizQuestion> {
        cachedQuizzes?.let { return it }
        return cacheMutex.withLock {
            cachedQuizzes?.let { return@withLock it }
            val parsed = decodeAsset<List<QuizQuestion>>(PATH_QUIZZES)
            cachedQuizzes = parsed
            parsed
        }
    }

    override suspend fun getLabCatalog(): LabCatalog {
        cachedLabCatalog?.let { return it }
        return cacheMutex.withLock {
            cachedLabCatalog?.let { return@withLock it }
            val parsed = decodeAsset<LabCatalog>(PATH_LAB_PRESETS)
            cachedLabCatalog = parsed
            parsed
        }
    }

    override suspend fun searchTopics(query: String): List<HandbookSearchHit> {
        val normalized = query.trim().lowercase()
        if (normalized.isEmpty()) return emptyList()
        val manuals = getManuals()
        return manuals.flatMap { manual ->
            manual.topics
                .filter { topic ->
                    manual.name.lowercase().contains(normalized) ||
                        manual.shortBadge.lowercase().contains(normalized) ||
                        topic.title.lowercase().contains(normalized) ||
                        topic.summary.lowercase().contains(normalized) ||
                        topic.category.lowercase().contains(normalized) ||
                        topic.code.lowercase().contains(normalized)
                }
                .map { topic -> HandbookSearchHit(manual = manual, topic = topic) }
        }
    }

    private suspend inline fun <reified T> decodeAsset(assetPath: String): T {
        return withContext(dispatchers.io) {
            try {
                val rawJson = assetReader.readUtf8(assetPath)
                json.decodeFromString<T>(rawJson)
            } catch (exception: IOException) {
                Log.e(LOG_TAG, "Failed reading handbook asset: $assetPath", exception)
                throw exception
            } catch (exception: SerializationException) {
                Log.e(LOG_TAG, "Malformed JSON in handbook asset: $assetPath", exception)
                throw exception
            }
        }
    }
}
