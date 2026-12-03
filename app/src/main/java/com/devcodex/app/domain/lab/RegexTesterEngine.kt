package com.devcodex.app.domain.lab

import java.util.regex.PatternSyntaxException

/**
 * Single regex match slice including captured group values.
 */
data class RegexMatchSpan(
    val start: Int,
    val end: Int,
    val fullMatch: String,
    val groups: List<String>
)

/**
 * Safe evaluation output returned by [RegexTesterEngine.evaluate].
 */
data class RegexEvaluationResult(
    val isValid: Boolean,
    val matches: List<RegexMatchSpan> = emptyList(),
    val errorMessage: String? = null
)

/**
 * Pure regular expression tester protecting the UI against malformed pattern syntax.
 */
object RegexTesterEngine {

    private const val MAX_REPORTED_MATCHES = 64

    /**
     * Evaluates [pattern] against [sampleText] with optional regex flags.
     */
    fun evaluate(
        pattern: String,
        sampleText: String,
        isCaseInsensitive: Boolean = false,
        isMultiline: Boolean = false
    ): RegexEvaluationResult {
        if (pattern.isEmpty()) {
            return RegexEvaluationResult(isValid = true, matches = emptyList())
        }
        val options = buildSet {
            if (isCaseInsensitive) add(RegexOption.IGNORE_CASE)
            if (isMultiline) add(RegexOption.MULTILINE)
        }
        return try {
            val compiled = Regex(pattern, options)
            val found = compiled.findAll(sampleText)
                .filter { result -> result.value.isNotEmpty() }
                .take(MAX_REPORTED_MATCHES)
                .map { result ->
                    RegexMatchSpan(
                        start = result.range.first,
                        end = result.range.last + 1,
                        fullMatch = result.value,
                        groups = result.groupValues.drop(1)
                    )
                }
                .toList()
            RegexEvaluationResult(isValid = true, matches = found)
        } catch (exception: PatternSyntaxException) {
            RegexEvaluationResult(
                isValid = false,
                errorMessage = exception.description ?: "正则表达式语法错误"
            )
        }
    }
}
