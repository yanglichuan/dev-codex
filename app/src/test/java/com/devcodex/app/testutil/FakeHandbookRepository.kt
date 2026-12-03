package com.devcodex.app.testutil

import com.devcodex.app.domain.model.HandbookGroup
import com.devcodex.app.domain.model.HandbookSearchHit
import com.devcodex.app.domain.model.HandbookTopic
import com.devcodex.app.domain.model.LabCatalog
import com.devcodex.app.domain.model.LanguageManual
import com.devcodex.app.domain.model.QuizQuestion
import com.devcodex.app.domain.model.RosettaCatalog
import com.devcodex.app.domain.repository.HandbookRepository
import java.io.IOException

/**
 * In-memory [HandbookRepository] test double with configurable failure injection.
 */
class FakeHandbookRepository(
    private val manuals: List<LanguageManual> = defaultManuals(),
    private val quizzes: List<QuizQuestion> = defaultQuizzes(),
    private val rosetta: RosettaCatalog = RosettaCatalog(),
    private val labCatalog: LabCatalog = LabCatalog()
) : HandbookRepository {

    var shouldThrowOnRead: Boolean = false

    override suspend fun getManuals(): List<LanguageManual> {
        if (shouldThrowOnRead) throw IOException("Simulated asset read error")
        return manuals
    }

    override suspend fun getManualById(languageId: String): LanguageManual? {
        if (shouldThrowOnRead) throw IOException("Simulated asset read error")
        return manuals.firstOrNull { it.id == languageId }
    }

    override suspend fun getRosettaCatalog(): RosettaCatalog {
        if (shouldThrowOnRead) throw IOException("Simulated asset read error")
        return rosetta
    }

    override suspend fun getQuizQuestions(): List<QuizQuestion> {
        if (shouldThrowOnRead) throw IOException("Simulated asset read error")
        return quizzes
    }

    override suspend fun getLabCatalog(): LabCatalog {
        if (shouldThrowOnRead) throw IOException("Simulated asset read error")
        return labCatalog
    }

    override suspend fun searchTopics(query: String): List<HandbookSearchHit> {
        val normalized = query.trim().lowercase()
        if (normalized.isEmpty()) return emptyList()
        return getManuals().flatMap { manual ->
            manual.topics
                .filter { it.title.lowercase().contains(normalized) || manual.name.lowercase().contains(normalized) }
                .map { HandbookSearchHit(manual, it) }
        }
    }

    companion object {
        fun defaultManuals(): List<LanguageManual> = listOf(
            LanguageManual(
                id = "kotlin",
                name = "Kotlin",
                shortBadge = "KT",
                accentColorHex = "#8B5CF6",
                group = HandbookGroup.MOBILE_FRONTEND,
                tagline = "Modern JVM & Android",
                paradigm = "Multi-paradigm",
                typingDiscipline = "Static",
                releaseYear = 2011,
                creator = "JetBrains",
                useCases = listOf("Android"),
                topics = listOf(
                    HandbookTopic(
                        id = "kt_coroutines",
                        title = "Coroutines",
                        category = "并发异步",
                        difficulty = "Core",
                        summary = "Structured concurrency",
                        code = "suspend fun demo() = coroutineScope { }",
                        proTip = "Avoid GlobalScope",
                        versionTag = "2.0"
                    )
                )
            ),
            LanguageManual(
                id = "rust",
                name = "Rust",
                shortBadge = "RS",
                accentColorHex = "#F97316",
                group = HandbookGroup.SYSTEMS_BACKEND,
                tagline = "Memory-safe systems",
                paradigm = "Systems",
                typingDiscipline = "Static",
                releaseYear = 2015,
                creator = "Rust",
                useCases = listOf("Systems"),
                topics = listOf(
                    HandbookTopic(
                        id = "rs_ownership",
                        title = "Ownership",
                        category = "类型内存",
                        difficulty = "Core",
                        summary = "Borrow checker",
                        code = "let x = String::new();",
                        proTip = "Prefer borrowing",
                        versionTag = "2021"
                    )
                )
            )
        )

        fun defaultQuizzes(): List<QuizQuestion> = listOf(
            QuizQuestion(
                id = "q1",
                languageId = "kotlin",
                languageLabel = "Kotlin",
                difficulty = "Core",
                prompt = "What keyword defines immutable local variable?",
                codeSnippet = "val x = 1",
                options = listOf("val", "var", "const", "let"),
                correctIndex = 0,
                explanation = "val declares read-only reference",
                xpReward = 30
            ),
            QuizQuestion(
                id = "q2",
                languageId = "rust",
                languageLabel = "Rust",
                difficulty = "Core",
                prompt = "Default bindings in Rust are?",
                codeSnippet = null,
                options = listOf("Mutable", "Immutable", "Global", "Atomic"),
                correctIndex = 1,
                explanation = "Bindings are immutable unless marked mut",
                xpReward = 40
            )
        )
    }
}
