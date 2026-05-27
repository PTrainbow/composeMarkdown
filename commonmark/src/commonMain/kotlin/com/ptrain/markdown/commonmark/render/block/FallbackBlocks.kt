package com.ptrain.markdown.commonmark.render.block

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.ptrain.markdown.commonmark.raw
import com.ptrain.markdown.commonmark.render.MarkdownBlockScope
import com.ptrain.markdown.commonmark.render.inline.inlineText

@Composable
internal fun TextFallbackBlock(scope: MarkdownBlockScope) {
    val source = scope.context.source
    val node = scope.node
    val styles = scope.context.styles
    val raw = node.raw(source)
    if (raw.isNotBlank()) {
        Text(inlineText(source, node, styles), color = styles.paragraph.fontColor)
    }
}

@Composable
internal fun HtmlFallbackBlock(scope: MarkdownBlockScope) {
    val source = scope.context.source
    val node = scope.node
    val styles = scope.context.styles
    Text(node.raw(source).trim(), color = styles.paragraph.fontColor, style = MaterialTheme.typography.bodyMedium)
}
