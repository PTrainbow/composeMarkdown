package com.ptrain.markdown.commonmark

import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.flavours.MarkdownFlavourDescriptor
import org.intellij.markdown.flavours.gfm.GFMFlavourDescriptor
import org.intellij.markdown.parser.MarkdownParser

data class CommonMarkDocument(
    val source: String,
    val root: ASTNode,
)

class CommonMarkParser(
    flavourDescriptor: MarkdownFlavourDescriptor = GFMFlavourDescriptor(),
) {
    private val parser = MarkdownParser(flavourDescriptor)

    fun parse(markdown: String): CommonMarkDocument {
        val parsedRoot = parser.buildMarkdownTreeFromString(markdown)
        val customBlocks = MarkdownCustomBlockParser.parse(markdown)
        if (customBlocks.isEmpty()) {
            return CommonMarkDocument(markdown, parsedRoot)
        }
        val children = buildList {
            var cursor = 0
            customBlocks.forEach { block ->
                if (cursor < block.startOffset) {
                    addAll(parseFragment(markdown, cursor, block.startOffset))
                }
                add(block)
                cursor = block.endOffset
            }
            if (cursor < markdown.length) {
                addAll(parseFragment(markdown, cursor, markdown.length))
            }
        }
        val root = object : ASTNode {
            override val type = parsedRoot.type
            override val startOffset = parsedRoot.startOffset
            override val endOffset = parsedRoot.endOffset
            override val parent: ASTNode? = parsedRoot.parent
            override val children: List<ASTNode> = children
        }
        return CommonMarkDocument(markdown, root)
    }

    private fun parseFragment(source: String, startOffset: Int, endOffset: Int): List<ASTNode> {
        return parser
            .buildMarkdownTreeFromString(source.substring(startOffset, endOffset), startOffset)
            .children
    }
}
