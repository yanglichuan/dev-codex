package com.devcodex.app.domain.repository

import com.devcodex.app.domain.model.HandbookSearchHit
import com.devcodex.app.domain.model.LabCatalog
import com.devcodex.app.domain.model.LanguageManual
import com.devcodex.app.domain.model.QuizQuestion
import com.devcodex.app.domain.model.RosettaCatalog

/**
 * Read-only catalog contract exposing bundled programming manuals, Rosetta Stone diffs,
 * coding quizzes, and interactive Dev Lab presets.
 */
interface HandbookRepository {
    /** Returns all programming language and engineering manuals. */
    suspend fun getManuals(): List<LanguageManual>

    /** Returns a single [LanguageManual] matching [languageId], or null if missing. */
    suspend fun getManualById(languageId: String): LanguageManual?

    /** Returns the Rosetta Stone cross-language syntax comparison catalog. */
    suspend fun getRosettaCatalog(): RosettaCatalog

    /** Returns all interactive coding quiz questions. */
    suspend fun getQuizQuestions(): List<QuizQuestion>

    /** Returns regex presets, Big-O table, and HTTP status references for the Dev Lab. */
    suspend fun getLabCatalog(): LabCatalog

    /** Searches manuals and topics matching [query] across names, titles, summaries, and code. */
    suspend fun searchTopics(query: String): List<HandbookSearchHit>
}
