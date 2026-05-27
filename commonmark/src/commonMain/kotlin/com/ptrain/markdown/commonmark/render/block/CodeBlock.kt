package com.ptrain.markdown.commonmark.render.block

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ptrain.markdown.commonmark.raw
import com.ptrain.markdown.commonmark.render.MarkdownBlockScope
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode

@Composable
internal fun CodeBlock(scope: MarkdownBlockScope) {
    val source = scope.context.source
    val node = scope.node
    val styles = scope.context.styles
    val language = node.children.firstOrNull { it.type == MarkdownTokenTypes.FENCE_LANG }?.raw(source)?.trim()
    val code = codeText(source, node)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(styles.code.codeBackgroundColor, RoundedCornerShape(styles.code.codeBackgroundRadius))
            .then(if (styles.code.drawBorder) Modifier.border(styles.code.borderWidth, styles.code.borderColor, RoundedCornerShape(styles.code.codeBackgroundRadius)) else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!language.isNullOrEmpty() && styles.code.showTitle) {
            Text(
                text = language.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = styles.code.titleFontSize),
                color = styles.code.titleFontColor,
            )
        }
        Text(
            text = CodeSyntaxHighlighter.highlight(code.trimEnd(), language, styles),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = styles.code.codeTypeface,
                fontSize = styles.code.codeFontSize,
            ),
            color = styles.code.codeFontColor,
        )
    }
}

private fun codeText(source: String, node: ASTNode): String {
    if (node.children.any { it.type == MarkdownTokenTypes.CODE_FENCE_START }) {
        val contentStart = node.children
            .firstOrNull { it.type == MarkdownTokenTypes.CODE_FENCE_CONTENT || it.type == MarkdownTokenTypes.CODE_LINE }
            ?.startOffset ?: return ""
        val contentEnd = node.children
            .lastOrNull { it.type == MarkdownTokenTypes.CODE_FENCE_CONTENT || it.type == MarkdownTokenTypes.CODE_LINE }
            ?.endOffset ?: contentStart
        return source.substring(contentStart, contentEnd).trimEnd('\n', '\r')
    }
    val tokenText = node.children
        .filter { it.type == MarkdownTokenTypes.CODE_FENCE_CONTENT || it.type == MarkdownTokenTypes.CODE_LINE }
        .joinToString("") { it.raw(source) }
    return tokenText.ifEmpty { node.raw(source) }.trim('\n')
}
