package com.ptrain.markdown.commonmark

data class CodeSyntaxToken(
    val type: CodeSyntaxTokenType,
    val text: String,
)

enum class CodeSyntaxTokenType {
    Plain,
    Keyword,
    String,
    Number,
    Comment,
    Function,
    Punctuation,
}

object CodeSyntaxTokenizer {
    fun tokenize(code: String, language: String?): List<CodeSyntaxToken> {
        if (code.isEmpty()) return emptyList()
        val normalizedLanguage = language.normalizedLanguage()
        val keywords = keywordsFor(normalizedLanguage)
        val tokens = mutableListOf<CodeSyntaxToken>()
        var index = 0
        while (index < code.length) {
            val token = code.nextToken(index, keywords)
            tokens += CodeSyntaxToken(token.type, token.text)
            index = token.end
        }
        return tokens
    }
}

private data class InternalCodeToken(
    val type: CodeSyntaxTokenType,
    val text: String,
    val end: Int,
)

private fun String.nextToken(start: Int, keywords: Set<String>): InternalCodeToken {
    val first = this[start]
    if (first == '/' && getOrNull(start + 1) == '/') {
        val end = indexOf('\n', start).takeIf { it >= 0 } ?: length
        return InternalCodeToken(CodeSyntaxTokenType.Comment, substring(start, end), end)
    }
    if (first == '#') {
        val end = indexOf('\n', start).takeIf { it >= 0 } ?: length
        return InternalCodeToken(CodeSyntaxTokenType.Comment, substring(start, end), end)
    }
    if (first == '/' && getOrNull(start + 1) == '*') {
        val end = (indexOf("*/", start + 2).takeIf { it >= 0 } ?: (length - 2)) + 2
        return InternalCodeToken(CodeSyntaxTokenType.Comment, substring(start, end), end)
    }
    if (first == '"' || first == '\'' || first == '`') {
        val end = quotedTokenEnd(start, first)
        return InternalCodeToken(CodeSyntaxTokenType.String, substring(start, end), end)
    }
    if (first.isDigit()) {
        val end = scanWhile(start) { it.isLetterOrDigit() || it == '.' || it == '_' || it == 'x' || it == 'X' }
        return InternalCodeToken(CodeSyntaxTokenType.Number, substring(start, end), end)
    }
    if (first.isIdentifierStart()) {
        val end = scanWhile(start) { it.isIdentifierPart() }
        val word = substring(start, end)
        val normalizedWord = word.lowercase()
        val next = nextNonWhitespace(end)
        return when {
            normalizedWord in keywords -> InternalCodeToken(CodeSyntaxTokenType.Keyword, word, end)
            next == '(' -> InternalCodeToken(CodeSyntaxTokenType.Function, word, end)
            else -> InternalCodeToken(CodeSyntaxTokenType.Plain, word, end)
        }
    }
    if (first in punctuationChars) {
        return InternalCodeToken(CodeSyntaxTokenType.Punctuation, first.toString(), start + 1)
    }
    return InternalCodeToken(CodeSyntaxTokenType.Plain, first.toString(), start + 1)
}

private fun String.quotedTokenEnd(start: Int, quote: Char): Int {
    var index = start + 1
    var escaped = false
    while (index < length) {
        val current = this[index]
        if (escaped) {
            escaped = false
        } else if (current == '\\') {
            escaped = true
        } else if (current == quote) {
            return index + 1
        }
        index += 1
    }
    return length
}

private fun String.scanWhile(start: Int, predicate: (Char) -> Boolean): Int {
    var index = start
    while (index < length && predicate(this[index])) {
        index += 1
    }
    return index
}

private fun String.nextNonWhitespace(start: Int): Char? {
    var index = start
    while (index < length && this[index].isWhitespace()) {
        index += 1
    }
    return getOrNull(index)
}

private fun Char.isIdentifierStart(): Boolean = isLetter() || this == '_' || this == '$'

private fun Char.isIdentifierPart(): Boolean = isLetterOrDigit() || this == '_' || this == '$'

private fun String?.normalizedLanguage(): String? {
    val name = this?.lowercase()?.substringBefore(' ')?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return when (name) {
        "kt" -> "kotlin"
        "js" -> "javascript"
        "ts" -> "typescript"
        "py" -> "python"
        "objc", "objective-c" -> "objectivec"
        "sh", "shell" -> "bash"
        else -> name
    }
}

private fun keywordsFor(language: String?): Set<String> {
    return when (language) {
        "kotlin" -> kotlinKeywords
        "java" -> javaKeywords
        "javascript", "typescript" -> javascriptKeywords
        "python" -> pythonKeywords
        "swift" -> swiftKeywords
        "sql" -> sqlKeywords
        "json" -> jsonKeywords
        "bash" -> bashKeywords
        else -> commonKeywords
    }
}

private val punctuationChars = "{}[]();,.+-*/%=!<>:&|?".toSet()
private val commonBooleansAndNulls = setOf("true", "false", "null", "nil", "none", "undefined")
private val commonKeywords = commonBooleansAndNulls + setOf(
    "class", "interface", "enum", "fun", "func", "function", "def", "return", "if", "else", "for", "while",
    "do", "when", "switch", "case", "break", "continue", "try", "catch", "finally", "throw", "throws",
    "import", "package", "from", "as", "in", "is", "new", "this", "super", "public", "private", "protected",
    "internal", "static", "final", "open", "override", "var", "val", "let", "const", "void",
)
private val kotlinKeywords = commonKeywords + setOf("object", "data", "sealed", "suspend", "inline", "reified", "by", "where", "typealias")
private val javaKeywords = commonKeywords + setOf("abstract", "implements", "extends", "synchronized", "volatile", "transient", "native", "record")
private val javascriptKeywords = commonKeywords + setOf("await", "async", "yield", "typeof", "instanceof", "export", "default")
private val pythonKeywords = commonKeywords + setOf("elif", "lambda", "with", "yield", "async", "await", "pass", "global", "nonlocal")
private val swiftKeywords = commonKeywords + setOf("struct", "protocol", "extension", "guard", "defer", "associatedtype")
private val sqlKeywords = setOf("select", "from", "where", "join", "left", "right", "inner", "outer", "group", "order", "by", "insert", "update", "delete", "create", "table", "and", "or", "not", "null", "as", "on", "limit")
private val jsonKeywords = setOf("true", "false", "null")
private val bashKeywords = setOf("if", "then", "else", "elif", "fi", "for", "while", "do", "done", "case", "esac", "function", "in", "echo", "export", "local")
