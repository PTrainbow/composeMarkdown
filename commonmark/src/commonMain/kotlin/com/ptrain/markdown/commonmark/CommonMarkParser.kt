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

    fun parse(markdown: String): CommonMarkDocument = CommonMarkDocument(
        source = markdown,
        root = parser.buildMarkdownTreeFromString(markdown),
    )
}
