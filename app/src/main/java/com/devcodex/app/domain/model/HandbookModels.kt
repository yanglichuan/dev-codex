package com.devcodex.app.domain.model

import kotlinx.serialization.Serializable

/**
 * Top-level classification groups for programming language manuals and engineering guides.
 */
@Serializable
enum class HandbookGroup(val label: String) {
    SYSTEMS_BACKEND("系统与后端"),
    MOBILE_FRONTEND("移动与前端"),
    SCRIPT_DATA("脚本与数据"),
    ENGINEERING_ALGO("工程与算法")
}

/**
 * Single focused topic entry inside a [LanguageManual].
 */
@Serializable
data class HandbookTopic(
    val id: String,
    val title: String,
    val category: String,
    val difficulty: String,
    val summary: String,
    val code: String,
    val proTip: String,
    val versionTag: String
)

/**
 * Complete programming language or engineering tool reference module.
 */
@Serializable
data class LanguageManual(
    val id: String,
    val name: String,
    val shortBadge: String,
    val accentColorHex: String,
    val group: HandbookGroup,
    val tagline: String,
    val paradigm: String,
    val typingDiscipline: String,
    val releaseYear: Int,
    val creator: String,
    val useCases: List<String>,
    val topics: List<HandbookTopic>
)

/**
 * Language identifier and label used in the Rosetta Stone side-by-side comparator.
 */
@Serializable
data class RosettaLanguage(
    val id: String,
    val label: String
)

/**
 * Cross-language comparison item mapping one programming concept to idiomatic snippets.
 */
@Serializable
data class RosettaConcept(
    val id: String,
    val title: String,
    val description: String,
    val snippets: Map<String, String>
)

/**
 * Full Rosetta Stone comparison catalog loaded from bundled assets.
 */
@Serializable
data class RosettaCatalog(
    val languages: List<RosettaLanguage> = emptyList(),
    val concepts: List<RosettaConcept> = emptyList()
)

/**
 * Multiple-choice coding quiz question with optional highlighted code snippet.
 */
@Serializable
data class QuizQuestion(
    val id: String,
    val languageId: String,
    val languageLabel: String,
    val difficulty: String,
    val prompt: String,
    val codeSnippet: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val xpReward: Int
)

/**
 * Predefined regular expression example for the interactive Regex Lab.
 */
@Serializable
data class RegexPreset(
    val id: String,
    val name: String,
    val pattern: String,
    val sampleText: String,
    val description: String
)

/**
 * Time and space complexity reference row for a classic data structure or algorithm.
 */
@Serializable
data class ComplexityEntry(
    val name: String,
    val access: String,
    val search: String,
    val insert: String,
    val space: String,
    val note: String
)

/**
 * HTTP status code reference entry with semantic meaning and debugging advice.
 */
@Serializable
data class HttpStatusEntry(
    val code: Int,
    val title: String,
    val category: String,
    val meaning: String,
    val fixTip: String
)

/**
 * Bundled presets and lookup tables powering the interactive Dev Lab screen.
 */
@Serializable
data class LabCatalog(
    val regexPresets: List<RegexPreset> = emptyList(),
    val complexityEntries: List<ComplexityEntry> = emptyList(),
    val httpStatusCodes: List<HttpStatusEntry> = emptyList()
)

/**
 * Matched topic hit returned by global handbook search.
 */
data class HandbookSearchHit(
    val manual: LanguageManual,
    val topic: HandbookTopic
)

/**
 * Parses a `#RRGGBB` or `#AARRGGBB` hex string into a 32-bit ARGB color value safely.
 */
fun parseColorHex(hexString: String, fallbackArgb: Long = 0xFF38BDF8L): Long {
    val sanitized = hexString.trim().removePrefix("#")
    val parsed = sanitized.toLongOrNull(radix = 16) ?: return fallbackArgb
    return when (sanitized.length) {
        6 -> 0xFF000000L or parsed
        8 -> parsed
        else -> fallbackArgb
    }
}
