package com.ptrain.markdown.commonmark

import org.intellij.markdown.IElementType
import org.intellij.markdown.ast.ASTNode

/** A fenced, non-HTML extension block such as `:::tips ... :::`. */
class MarkdownCustomBlockNode internal constructor(
    val name: String,
    val attributes: Map<String, String>,
    val contentStartOffset: Int,
    val contentEndOffset: Int,
    override val startOffset: Int,
    override val endOffset: Int,
) : ASTNode {
    override val type: IElementType = MarkdownCustomElementType
    override val parent: ASTNode? = null
    override val children: List<ASTNode> = emptyList()

    fun content(source: String): String = source.substring(contentStartOffset, contentEndOffset)
}

object MarkdownCustomElementType : IElementType("CUSTOM_BLOCK")

internal object MarkdownCustomBlockParser {
    private val opener = Regex("^( {0,3}):::([A-Za-z][A-Za-z0-9_-]*)(?:[ \\t]+(.*?))?[ \\t]*$")
    private val closer = Regex("^ {0,3}:::[ \\t]*$")
    private val attribute = Regex("([A-Za-z_][A-Za-z0-9_.-]*)(?:=([^\\s\"]+|\"[^\"]*\"|'[^']*'))?")

    fun parse(source: String): List<MarkdownCustomBlockNode> {
        val lines = sourceLines(source)
        val result = mutableListOf<MarkdownCustomBlockNode>()
        var index = 0
        while (index < lines.size) {
            val opening = opener.matchEntire(lines[index].text)
            if (opening == null) {
                index++
                continue
            }
            var depth = 1
            var closingIndex = index + 1
            while (closingIndex < lines.size) {
                val text = lines[closingIndex].text
                if (closer.matches(text)) {
                    depth--
                    if (depth == 0) break
                } else if (opener.matches(text)) {
                    depth++
                }
                closingIndex++
            }
            if (closingIndex >= lines.size) {
                index++
                continue
            }

            val openingLine = lines[index]
            val closingLine = lines[closingIndex]
            result += MarkdownCustomBlockNode(
                name = opening.groupValues[2],
                attributes = parseAttributes(opening.groupValues.getOrElse(3) { "" }),
                contentStartOffset = openingLine.endWithNewline,
                contentEndOffset = closingLine.start,
                startOffset = openingLine.start,
                endOffset = closingLine.endWithNewline,
            )
            index = closingIndex + 1
        }
        return result
    }

    private fun parseAttributes(raw: String): Map<String, String> = buildMap {
        attribute.findAll(raw).forEach { match ->
            val key = match.groupValues[1]
            val rawValue = match.groupValues.getOrElse(2) { "" }
            put(key, rawValue.trim('"', '\'').ifEmpty { "true" })
        }
    }

    private data class SourceLine(
        val text: String,
        val start: Int,
        val endWithNewline: Int,
    )

    private fun sourceLines(source: String): List<SourceLine> {
        if (source.isEmpty()) return emptyList()
        val lines = mutableListOf<SourceLine>()
        var start = 0
        while (start < source.length) {
            val newline = source.indexOf('\n', start)
            val end = if (newline >= 0) newline else source.length
            val textEnd = if (end > start && source[end - 1] == '\r') end - 1 else end
            lines += SourceLine(source.substring(start, textEnd), start, if (newline >= 0) newline + 1 else end)
            start = if (newline >= 0) newline + 1 else source.length
        }
        return lines
    }
}
