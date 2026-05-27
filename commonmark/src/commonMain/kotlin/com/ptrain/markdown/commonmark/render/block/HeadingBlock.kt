package com.ptrain.markdown.commonmark.render.block

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import com.ptrain.markdown.commonmark.headingLevel
import com.ptrain.markdown.commonmark.render.MarkdownBlockScope
import com.ptrain.markdown.commonmark.render.inline.inlineText
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.MarkdownTokenTypes

@Composable
internal fun HeadingBlock(scope: MarkdownBlockScope) {
    val source = scope.context.source
    val node = scope.node
    val styles = scope.context.styles
    val level = node.headingLevel()
    val titleStyle = styles.titleStyle(level)
    val baseStyle = when (level) {
        1 -> MaterialTheme.typography.headlineMedium
        2 -> MaterialTheme.typography.titleLarge
        3 -> MaterialTheme.typography.titleMedium
        else -> MaterialTheme.typography.titleSmall
    }
    Text(
        text = inlineText(source, node.headingContentNode(), styles).trimHeadingStart(),
        style = baseStyle.copy(
            fontSize = titleStyle.fontSize ?: baseStyle.fontSize * titleStyle.fontScale,
            fontFamily = titleStyle.fontFamily,
        ),
        fontWeight = if (titleStyle.bold) FontWeight.SemiBold else FontWeight.Normal,
        color = titleStyle.fontColor ?: styles.paragraph.fontColor,
    )
}

private fun androidx.compose.ui.text.AnnotatedString.trimHeadingStart(): androidx.compose.ui.text.AnnotatedString {
    val trimStart = text.indexOfFirst { !it.isWhitespace() }
    return if (trimStart <= 0) this else subSequence(trimStart, length)
}

private fun ASTNode.headingContentNode(): ASTNode {
    return children.firstOrNull {
        it.type == MarkdownTokenTypes.ATX_CONTENT || it.type == MarkdownTokenTypes.SETEXT_CONTENT
    } ?: this
}
