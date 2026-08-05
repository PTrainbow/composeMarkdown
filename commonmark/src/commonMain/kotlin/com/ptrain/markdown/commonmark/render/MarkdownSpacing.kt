package com.ptrain.markdown.commonmark.render

import androidx.compose.ui.unit.dp
import com.ptrain.markdown.commonmark.MarkdownStyles
import com.ptrain.markdown.commonmark.MarkdownCustomElementType
import com.ptrain.markdown.commonmark.blockImageParagraphOrNull
import com.ptrain.markdown.commonmark.headingLevel
import com.ptrain.markdown.commonmark.isHeading
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.flavours.gfm.GFMElementTypes

internal enum class MarkdownSpacingMode {
    Normal,
    TrimOuter,
}

internal object MarkdownSpacing {
    fun before(block: ASTNode, styles: MarkdownStyles, mode: MarkdownSpacingMode) = when {
        block.blockImageParagraphOrNull() != null || block.type == MarkdownElementTypes.IMAGE -> styles.image.paragraphSpacingBefore
        block.isHeading() -> styles.titleStyle(block.headingLevel()).paragraphSpacingBefore
        block.type == MarkdownElementTypes.PARAGRAPH -> styles.paragraph.paragraphSpacingBefore
        block.type == MarkdownElementTypes.UNORDERED_LIST -> styles.baseBullet.paragraphSpacingBefore
        block.type == MarkdownElementTypes.ORDERED_LIST -> styles.baseOrder.paragraphSpacingBefore
        block.type == MarkdownElementTypes.BLOCK_QUOTE -> styles.blockQuote.paragraphSpacingBefore
        block.type == MarkdownElementTypes.CODE_FENCE || block.type == MarkdownElementTypes.CODE_BLOCK -> styles.code.paragraphSpacingBefore
        block.type == GFMElementTypes.TABLE -> styles.table.paragraphSpacingBefore
        block.type == MarkdownTokenTypes.HORIZONTAL_RULE -> styles.horizonRule.paragraphSpacingBefore
        block.type == MarkdownCustomElementType -> styles.customBlockSpacing.before
        else -> styles.paragraph.paragraphSpacingBefore
    }

    fun after(block: ASTNode, styles: MarkdownStyles, mode: MarkdownSpacingMode) = when {
        block.blockImageParagraphOrNull() != null || block.type == MarkdownElementTypes.IMAGE -> styles.image.paragraphSpacing
        block.isHeading() -> styles.titleStyle(block.headingLevel()).paragraphSpacing
        block.type == MarkdownElementTypes.PARAGRAPH -> styles.paragraph.paragraphSpacing
        block.type == MarkdownElementTypes.UNORDERED_LIST -> styles.baseBullet.paragraphSpacing
        block.type == MarkdownElementTypes.ORDERED_LIST -> styles.baseOrder.paragraphSpacing
        block.type == MarkdownElementTypes.BLOCK_QUOTE -> styles.blockQuote.paragraphSpacing ?: styles.blockQuote.bottomMargin
        block.type == MarkdownElementTypes.CODE_FENCE || block.type == MarkdownElementTypes.CODE_BLOCK -> styles.code.paragraphSpacing ?: styles.code.blockLeading
        block.type == GFMElementTypes.TABLE -> styles.table.paragraphSpacing
        block.type == MarkdownTokenTypes.HORIZONTAL_RULE -> styles.horizonRule.paragraphSpacing
        block.type == MarkdownCustomElementType -> styles.customBlockSpacing.after
        else -> styles.paragraph.paragraphSpacing
    }
}
