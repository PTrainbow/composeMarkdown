package com.ptrain.markdown.commonmark.render.model

import com.ptrain.markdown.commonmark.descendants
import com.ptrain.markdown.commonmark.raw
import com.ptrain.markdown.commonmark.render.inline.inlineTextPlain
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.ast.ASTNode

data class MarkdownImage(
    val description: String,
    val destination: String,
    val title: String = "",
)

internal fun imageFromAst(source: String, node: ASTNode): MarkdownImage? {
    if (node.type != MarkdownElementTypes.IMAGE) return null
    val destination = node.descendants()
        .firstOrNull { it.type == MarkdownElementTypes.LINK_DESTINATION }
        ?.raw(source)
        ?.trim()
        ?.trim('<', '>', '(', ')')
        .orEmpty()
    if (destination.isEmpty()) return null
    val description = node.descendants()
        .firstOrNull { it.type == MarkdownElementTypes.LINK_TEXT }
        ?.let { inlineTextPlain(source, it) }
        .orEmpty()
    val title = node.descendants()
        .firstOrNull { it.type == MarkdownElementTypes.LINK_TITLE }
        ?.raw(source)
        ?.trim()
        ?.trim('"', '\'', '(', ')')
        .orEmpty()
    return MarkdownImage(description, destination, title)
}
