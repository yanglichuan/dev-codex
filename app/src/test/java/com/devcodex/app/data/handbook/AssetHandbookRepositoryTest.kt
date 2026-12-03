package com.devcodex.app.data.handbook

import com.devcodex.app.core.common.DispatcherProvider
import com.devcodex.app.domain.lab.RegexTesterEngine
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AssetHandbookRepositoryTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val dispatchers = object : DispatcherProvider {
        override val main: CoroutineDispatcher = testDispatcher
        override val io: CoroutineDispatcher = testDispatcher
        override val default: CoroutineDispatcher = testDispatcher
    }

    private fun resolveAssetsRoot(): File {
        val direct = File("app/src/main/assets")
        if (direct.isDirectory) return direct
        val moduleRel = File("src/main/assets")
        if (moduleRel.isDirectory) return moduleRel
        error("Unable to locate app/src/main/assets directory from ${File(".").absolutePath}")
    }

    @Test
    fun `bundled json assets parse completely and pass integrity invariants`() = runTest {
        val assetsRoot = resolveAssetsRoot()
        val repository = AssetHandbookRepository(
            assetReader = AssetTextReader { path -> File(assetsRoot, path).readText(Charsets.UTF_8) },
            dispatchers = dispatchers
        )

        val manuals = repository.getManuals()
        assertEquals(18, manuals.size)
        val topicIds = manuals.flatMap { it.topics }.map { it.id }
        assertEquals(topicIds.distinct().size, topicIds.size)
        assertTrue(manuals.all { it.topics.isNotEmpty() })

        val rosetta = repository.getRosettaCatalog()
        assertEquals(10, rosetta.languages.size)
        assertTrue(rosetta.concepts.all { concept ->
            rosetta.languages.all { lang -> !concept.snippets[lang.id].isNullOrBlank() }
        })

        val quizzes = repository.getQuizQuestions()
        assertEquals(20, quizzes.size)
        assertTrue(quizzes.all { it.correctIndex in it.options.indices && it.xpReward > 0 })

        val labCatalog = repository.getLabCatalog()
        assertTrue(labCatalog.regexPresets.isNotEmpty())
        assertTrue(labCatalog.regexPresets.all { preset ->
            val res = RegexTesterEngine.evaluate(preset.pattern, preset.sampleText)
            res.isValid && res.matches.isNotEmpty()
        })

        val hits = repository.searchTopics("Coroutines")
        assertTrue(hits.any { it.manual.id == "kotlin" })
    }

    @Test(expected = SerializationException::class)
    fun `malformed json propagates SerializationException`() = runTest {
        val repository = AssetHandbookRepository(
            assetReader = AssetTextReader { "{ invalid json" },
            dispatchers = dispatchers
        )
        repository.getManuals()
    }

    @Test(expected = IOException::class)
    fun `missing asset propagates IOException`() = runTest {
        val repository = AssetHandbookRepository(
            assetReader = AssetTextReader { throw IOException("missing file") },
            dispatchers = dispatchers
        )
        repository.getManuals()
    }
}
