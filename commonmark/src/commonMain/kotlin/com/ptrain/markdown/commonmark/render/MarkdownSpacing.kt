package com.ptrain.markdown.commonmark.render

import androidx.compose.ui.unit.dp
import com.ptrain.markdown.commonmark.MarkdownStyles
import com.ptrain.markdown.commonmark.headingLevel
import com.ptrain.markdown.commonmark.isHeading
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.flavours.gfm.GFMElementTypes

internal enum class MarkdownSpacingMode {
    Normal,
    Compact,
}

internal object MarkdownSpacing {
    fun after(current: ASTNode, next: ASTNode?, styles: MarkdownStyles, mode: MarkdownSpacingMode) = when {
        next == null -> 0.dp
        mode == MarkdownSpacingMode.Compact && current.type == MarkdownElementTypes.PARAGRAPH -> 0.dp
        mode == MarkdownSpacingMode.Compact && next.type == MarkdownElementTypes.PARAGRAPH -> 0.dp
        current.isHeading() -> styles.titleStyle(current.headingLevel()).paragraphSpacing
        next.isHeading() -> styles.titleStyle(next.headingLevel()).paragraphSpacingBefore
        current.type == MarkdownElementTypes.PARAGRAPH -> styles.paragraph.paragraphSpacing
        current.type == MarkdownElementTypes.UNORDERED_LIST -> styles.baseBullet.itemSpacing ?: styles.paragraph.paragraphSpacing
        current.type == MarkdownElementTypes.ORDERED_LIST -> styles.baseOrder.itemSpacing ?: styles.paragraph.paragraphSpacing
        current.type == MarkdownElementTypes.BLOCK_QUOTE -> styles.blockQuote.bottomMargin
        current.type == MarkdownElementTypes.CODE_FENCE || current.type == MarkdownElementTypes.CODE_BLOCK -> styles.code.blockLeading
        current.type == GFMElementTypes.TABLE -> styles.paragraph.paragraphSpacing
        current.type == MarkdownTokenTypes.HORIZONTAL_RULE -> styles.horizonRule.paragraphSpacing
        else -> styles.paragraph.paragraphSpacing
    }
}
