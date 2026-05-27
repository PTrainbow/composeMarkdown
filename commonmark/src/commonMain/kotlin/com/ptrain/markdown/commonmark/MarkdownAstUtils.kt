package com.ptrain.markdown.commonmark

import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.flavours.gfm.GFMTokenTypes

internal fun ASTNode.raw(source: String): String = source.substring(startOffset, endOffset)

internal fun ASTNode.isHeading(): Boolean = type == MarkdownElementTypes.ATX_1 ||
    type == MarkdownElementTypes.ATX_2 ||
    type == MarkdownElementTypes.ATX_3 ||
    type == MarkdownElementTypes.ATX_4 ||
    type == MarkdownElementTypes.ATX_5 ||
    type == MarkdownElementTypes.ATX_6 ||
    type == MarkdownElementTypes.SETEXT_1 ||
    type == MarkdownElementTypes.SETEXT_2

internal fun ASTNode.headingLevel(): Int = when (type) {
    MarkdownElementTypes.ATX_1, MarkdownElementTypes.SETEXT_1 -> 1
    MarkdownElementTypes.ATX_2, MarkdownElementTypes.SETEXT_2 -> 2
    MarkdownElementTypes.ATX_3 -> 3
    MarkdownElementTypes.ATX_4 -> 4
    MarkdownElementTypes.ATX_5 -> 5
    else -> 6
}

internal fun ASTNode.hasOnlyBlockImages(): Boolean {
    if (type != MarkdownElementTypes.PARAGRAPH) return false
    val meaningful = children.filterNot { it.isStructuralMarkdownToken() }
    return meaningful.isNotEmpty() && meaningful.all { it.type == MarkdownElementTypes.IMAGE }
}

internal fun ASTNode.blockImageParagraphOrNull(): ASTNode? {
    if (hasOnlyBlockImages()) return this
    val meaningful = semanticChildren()
    if (meaningful.size != 1) return null
    return meaningful.first().takeIf { it.hasOnlyBlockImages() }
}

internal fun ASTNode.hasInlineComposeContent(): Boolean {
    return descendants().any {
        it.type == MarkdownElementTypes.CODE_SPAN ||
            it.type == MarkdownElementTypes.IMAGE ||
            it.type == MarkdownElementTypes.INLINE_LINK ||
            it.type == MarkdownElementTypes.AUTOLINK
    }
}

internal fun ASTNode.descendants(): Sequence<ASTNode> = sequence {
    for (child in children) {
        yield(child)
        yieldAll(child.descendants())
    }
}

internal fun ASTNode.semanticChildren(): List<ASTNode> {
    return children.filterNot { it.isStructuralMarkdownToken() }
}

internal fun ASTNode.isStructuralMarkdownToken(): Boolean {
    return type == MarkdownTokenTypes.EOL ||
        type == MarkdownTokenTypes.WHITE_SPACE ||
        type == MarkdownTokenTypes.BLOCK_QUOTE ||
        type == MarkdownTokenTypes.LIST_BULLET ||
        type == MarkdownTokenTypes.LIST_NUMBER ||
        type == GFMTokenTypes.CHECK_BOX
}
