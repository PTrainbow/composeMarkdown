package com.ptrain.markdown.commonmark.render.block

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.ptrain.markdown.commonmark.blockImageParagraphOrNull
import com.ptrain.markdown.commonmark.hasInlineComposeContent
import com.ptrain.markdown.commonmark.render.MarkdownBlockScope
import com.ptrain.markdown.commonmark.render.inline.InlineContent
import com.ptrain.markdown.commonmark.render.inline.inlineText
import org.intellij.markdown.MarkdownElementTypes

@Composable
internal fun ParagraphBlock(scope: MarkdownBlockScope) {
    val source = scope.context.source
    val node = scope.node
    val styles = scope.context.styles
    val events = scope.context.eventCallback
    val blockImageParagraph = node.blockImageParagraphOrNull()
    if (blockImageParagraph != null) {
        blockImageParagraph.children
            .filter { it.type == MarkdownElementTypes.IMAGE }
            .forEach { ImageBlock(scope.copy(node = it)) }
        return
    }

    if (node.hasInlineComposeContent()) {
        InlineContent(
            source,
            node,
            styles,
            events,
            scope.segmentIndex,
            scope.context.renderers.viewProxyResolver(),
        )
    } else {
        Text(
            text = inlineText(source, node, styles),
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = styles.paragraph.fontSize,
                lineHeight = styles.paragraph.lineHeight,
            ),
            color = styles.paragraph.fontColor,
        )
    }
}
