package com.devcodex.app.domain.syntax

/**
 * Semantic token categories rendered by the syntax highlighter component.
 */
enum class SyntaxTokenType {
    KEYWORD,
    TYPE,
    STRING,
    COMMENT,
    NUMBER,
    ANNOTATION,
    OPERATOR,
    PLAIN
}

/**
 * Single contiguous slice of highlighted source code text.
 */
data class SyntaxToken(
    val text: String,
    val type: SyntaxTokenType
)

/**
 * Lightweight, zero-allocation-friendly syntax tokenizer supporting 18 handbook languages.
 */
object SyntaxTokenizer {

    private val COMMON_KEYWORDS = setOf(
        "fun", "val", "var", "const", "let", "mut", "fn", "pub", "impl", "trait", "struct", "enum",
        "class", "interface", "object", "sealed", "data", "record", "type", "if", "else", "when",
        "switch", "case", "match", "for", "while", "loop", "in", "return", "break", "continue",
        "try", "catch", "finally", "throw", "throws", "async", "await", "suspend", "defer", "go",
        "select", "import", "from", "export", "package", "use", "mod", "def", "lambda", "with",
        "as", "is", "not", "and", "or", "yield", "final", "static", "private", "public", "protected",
        "override", "virtual", "constexpr", "template", "typename", "concept", "requires", "guard",
        "extension", "actor", "SELECT", "FROM", "WHERE", "WITH", "GROUP", "BY", "ORDER", "JOIN",
        "LEFT", "ON", "OVER", "PARTITION", "AS", "AND", "OR", "DESC", "LIMIT", "RUN", "COPY", "ENV",
        "WORKDIR", "ENTRYPOINT", "USER", "set", "trap", "local", "echo", "true", "false", "null",
        "nil", "None", "True", "False", "self", "this", "super", "it", "git", "docker", "awk", "jq"
    )

    private val COMMON_TYPES = setOf(
        "Int", "Long", "Double", "Float", "Boolean", "String", "Unit", "Nothing", "Any", "Flow",
        "StateFlow", "List", "Map", "Set", "Result", "Option", "Vec", "Box", "Future", "Promise",
        "CompletableFuture", "Optional", "Stream", "Span", "ReadOnlySpan", "User", "Error",
        "Context", "Duration", "u8", "u16", "u32", "i32", "usize", "str", "size_t", "uint32_t",
        "int", "bool", "float", "dict", "list", "tuple", "never", "unknown", "void", "auto"
    )

    private val HASH_COMMENT_LANGS = setOf("python", "bash", "docker", "git", "ruby")
    private val SQL_LANGS = setOf("sql")

    /**
     * Splits [code] into ordered [SyntaxToken] segments tailored to [languageId].
     */
    fun tokenize(code: String, languageId: String): List<SyntaxToken> {
        if (code.isEmpty()) return emptyList()
        val tokens = mutableListOf<SyntaxToken>()
        var cursor = 0
        while (cursor < code.length) {
            val token = readNextToken(code, cursor, languageId)
            tokens.add(token)
            cursor += token.text.length
        }
        return tokens
    }

    private fun readNextToken(code: String, start: Int, languageId: String): SyntaxToken {
        val current = code[start]
        return when {
            isLineCommentStart(code, start, languageId) -> readUntilNewline(code, start, SyntaxTokenType.COMMENT)
            code.startsWith("/*", start) -> readBlockComment(code, start)
            current == '"' || current == '\'' || current == '`' -> readQuotedString(code, start, current)
            current == '@' -> readPrefixedWord(code, start, SyntaxTokenType.ANNOTATION)
            current.isDigit() -> readNumber(code, start)
            current.isLetter() || current == '_' -> readIdentifierOrKeyword(code, start)
            current.isWhitespace() -> readWhitespace(code, start)
            current in "+-*/%=<>!&|^~?:." -> SyntaxToken(current.toString(), SyntaxTokenType.OPERATOR)
            else -> SyntaxToken(current.toString(), SyntaxTokenType.PLAIN)
        }
    }

    private fun isLineCommentStart(code: String, start: Int, languageId: String): Boolean {
        val normalized = languageId.lowercase()
        if (code.startsWith("//", start)) return true
        if (normalized in SQL_LANGS && code.startsWith("--", start)) return true
        if (normalized in HASH_COMMENT_LANGS && code[start] == '#') return true
        return false
    }

    private fun readUntilNewline(code: String, start: Int, type: SyntaxTokenType): SyntaxToken {
        val newlineIndex = code.indexOf('\n', start)
        val end = if (newlineIndex == -1) code.length else newlineIndex
        return SyntaxToken(code.substring(start, end), type)
    }

    private fun readBlockComment(code: String, start: Int): SyntaxToken {
        val closeIndex = code.indexOf("*/", start + 2)
        val end = if (closeIndex == -1) code.length else closeIndex + 2
        return SyntaxToken(code.substring(start, end), SyntaxTokenType.COMMENT)
    }

    private fun readQuotedString(code: String, start: Int, quote: Char): SyntaxToken {
        var index = start + 1
        while (index < code.length) {
            val ch = code[index]
            if (ch == '\\') {
                index += 2
                continue
            }
            if (ch == quote) {
                return SyntaxToken(code.substring(start, index + 1), SyntaxTokenType.STRING)
            }
            if (ch == '\n' && quote != '`') break
            index++
        }
        return SyntaxToken(code.substring(start, index.coerceAtMost(code.length)), SyntaxTokenType.STRING)
    }

    private fun readPrefixedWord(code: String, start: Int, type: SyntaxTokenType): SyntaxToken {
        var index = start + 1
        while (index < code.length && (code[index].isLetterOrDigit() || code[index] == '_')) {
            index++
        }
        return SyntaxToken(code.substring(start, index), type)
    }

    private fun readNumber(code: String, start: Int): SyntaxToken {
        var index = start
        while (index < code.length) {
            val ch = code[index]
            val isNumericChar = ch.isDigit() || ch in "xXbBoOabcdefABCDEF_."
            if (!isNumericChar) break
            index++
        }
        return SyntaxToken(code.substring(start, index), SyntaxTokenType.NUMBER)
    }

    private fun readIdentifierOrKeyword(code: String, start: Int): SyntaxToken {
        var index = start
        while (index < code.length && (code[index].isLetterOrDigit() || code[index] == '_')) {
            index++
        }
        val word = code.substring(start, index)
        val type = when {
            word in COMMON_KEYWORDS -> SyntaxTokenType.KEYWORD
            word in COMMON_TYPES -> SyntaxTokenType.TYPE
            word.first().isUpperCase() && word.any { it.isLowerCase() } -> SyntaxTokenType.TYPE
            else -> SyntaxTokenType.PLAIN
        }
        return SyntaxToken(word, type)
    }

    private fun readWhitespace(code: String, start: Int): SyntaxToken {
        var index = start
        while (index < code.length && code[index].isWhitespace()) {
            index++
        }
        return SyntaxToken(code.substring(start, index), SyntaxTokenType.PLAIN)
    }
}
