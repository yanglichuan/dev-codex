package com.devcodex.app.domain.syntax

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SyntaxTokenizerTest {

    @Test
    fun `empty input yields empty token list`() {
        assertTrue(SyntaxTokenizer.tokenize("", "kotlin").isEmpty())
    }

    @Test
    fun `tokenizes keywords types strings numbers annotations and comments`() {
        val code = """
            @JvmInline
            fun calc(count: Int): String {
                // demo comment
                val text = "ok \"yes\""
                return 0xFF
            }
        """.trimIndent()

        val tokens = SyntaxTokenizer.tokenize(code, "kotlin")

        assertTrue(tokens.any { it.text == "@JvmInline" && it.type == SyntaxTokenType.ANNOTATION })
        assertTrue(tokens.any { it.text == "fun" && it.type == SyntaxTokenType.KEYWORD })
        assertTrue(tokens.any { it.text == "Int" && it.type == SyntaxTokenType.TYPE })
        assertTrue(tokens.any { it.text == "// demo comment" && it.type == SyntaxTokenType.COMMENT })
        assertTrue(tokens.any { it.text == "\"ok \\\"yes\\\"\"" && it.type == SyntaxTokenType.STRING })
        assertTrue(tokens.any { it.text == "0xFF" && it.type == SyntaxTokenType.NUMBER })
        assertEquals(code, tokens.joinToString(separator = "") { it.text })
    }

    @Test
    fun `recognizes python hash comments and sql dash comments`() {
        val pyTokens = SyntaxTokenizer.tokenize("# py note\nreturn 1", "python")
        val sqlTokens = SyntaxTokenizer.tokenize("-- sql note\nSELECT 1", "sql")

        assertTrue(pyTokens.any { it.text == "# py note" && it.type == SyntaxTokenType.COMMENT })
        assertTrue(sqlTokens.any { it.text == "-- sql note" && it.type == SyntaxTokenType.COMMENT })
        assertTrue(sqlTokens.any { it.text == "SELECT" && it.type == SyntaxTokenType.KEYWORD })
    }
}
