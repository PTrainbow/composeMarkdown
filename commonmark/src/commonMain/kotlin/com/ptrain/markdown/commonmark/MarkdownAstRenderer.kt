package com.ptrain.markdown.commonmark

import androidx.compose.runtime.Composable
import com.ptrain.markdown.commonmark.CommonMarkParser
import org.intellij.markdown.ast.ASTNode

data class MarkdownAstBlockContext(
    val source: String,
    val node: ASTNode,
    val styles: MarkdownStyles,
    val parser: CommonMarkParser,
    val events: MarkdownEventCallback = MarkdownEventCallback.Empty,
    val segmentIndex: Int = -1,
) {
    val raw: String = source.substring(node.startOffset, node.endOffset)

    fun notifyCustomViewClicked(tag: String, attributes: Map<String, String>, content: String) {
        events.onCustomViewClicked(segmentIndex, tag, attributes, content)
    }
}

fun interface MarkdownAstBlockRenderer {
    @Composable
    fun render(context: MarkdownAstBlockContext): Boolean
}
