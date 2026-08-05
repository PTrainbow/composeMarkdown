package com.ptrain.markdown.commonmark.render

import com.ptrain.markdown.commonmark.isStructuralMarkdownToken
import com.ptrain.markdown.commonmark.blockImageParagraphOrNull
import com.ptrain.markdown.commonmark.MarkdownCustomElementType
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.flavours.gfm.GFMElementTypes

internal data class MarkdownBlockPlan(
    val key: String,
    val node: ASTNode,
    val type: MarkdownBlockPlanType,
)

internal enum class MarkdownBlockPlanType {
    Text,
    CodeBlock,
    ThematicBreak,
    BlockImage,
    List,
    BlockQuote,
    Table,
    CustomView,
    Fallback,
}

internal fun markdownBlockPlans(nodes: List<ASTNode>): List<MarkdownBlockPlan> {
    return nodes
        .filterNot { it.isStructuralMarkdownToken() }
        .map { node ->
            MarkdownBlockPlan(
                key = "${node.type.name}:${node.startOffset}:${node.endOffset}",
                node = node,
                type = node.planType(),
            )
        }
}

internal data class IncrementalRenderPlan(
    val playbackStartIndex: Int,
    val rebindIndex: Int? = null,
    val reset: Boolean = false,
)

internal object IncrementalRenderPlanner {
    fun plan(
        previousMarkdown: String?,
        markdown: String,
        oldBlocks: List<MarkdownBlockPlan>,
        newBlocks: List<MarkdownBlockPlan>,
    ): IncrementalRenderPlan {
        if (previousMarkdown == null || !markdown.startsWith(previousMarkdown) || oldBlocks.isEmpty()) {
            return IncrementalRenderPlan(playbackStartIndex = 0, reset = true)
        }

        val replaceFrom = (oldBlocks.size - 1).coerceAtLeast(0)
        if (newBlocks.size < replaceFrom) {
            return IncrementalRenderPlan(playbackStartIndex = 0, reset = true)
        }

        val canRebindLast = replaceFrom < newBlocks.size && canRebind(oldBlocks[replaceFrom], newBlocks[replaceFrom])
        return if (canRebindLast) {
            IncrementalRenderPlan(
                playbackStartIndex = replaceFrom + 1,
                rebindIndex = replaceFrom,
            )
        } else {
            IncrementalRenderPlan(playbackStartIndex = replaceFrom)
        }
    }

    private fun canRebind(old: MarkdownBlockPlan, new: MarkdownBlockPlan): Boolean {
        if (old.type != new.type) {
            return false
        }
        return when (new.type) {
            MarkdownBlockPlanType.Text,
            MarkdownBlockPlanType.CodeBlock,
            MarkdownBlockPlanType.ThematicBreak,
            MarkdownBlockPlanType.BlockImage,
            MarkdownBlockPlanType.List,
            MarkdownBlockPlanType.BlockQuote,
            -> true
            MarkdownBlockPlanType.Table,
            MarkdownBlockPlanType.CustomView,
            MarkdownBlockPlanType.Fallback,
            -> false
        }
    }
}

enum class MarkdownRenderMode {
    Direct,
    Animated,
    AppendPrinting,
}

private fun ASTNode.planType(): MarkdownBlockPlanType {
    return when (type) {
        MarkdownElementTypes.ATX_1,
        MarkdownElementTypes.ATX_2,
        MarkdownElementTypes.ATX_3,
        MarkdownElementTypes.ATX_4,
        MarkdownElementTypes.ATX_5,
        MarkdownElementTypes.ATX_6,
        MarkdownElementTypes.SETEXT_1,
        MarkdownElementTypes.SETEXT_2,
        MarkdownElementTypes.PARAGRAPH,
        -> if (blockImageParagraphOrNull() != null) MarkdownBlockPlanType.BlockImage else MarkdownBlockPlanType.Text
        MarkdownElementTypes.UNORDERED_LIST,
        MarkdownElementTypes.ORDERED_LIST,
        -> MarkdownBlockPlanType.List
        MarkdownElementTypes.BLOCK_QUOTE -> MarkdownBlockPlanType.BlockQuote
        MarkdownElementTypes.CODE_FENCE,
        MarkdownElementTypes.CODE_BLOCK,
        -> MarkdownBlockPlanType.CodeBlock
        MarkdownElementTypes.IMAGE -> MarkdownBlockPlanType.BlockImage
        GFMElementTypes.TABLE -> MarkdownBlockPlanType.Table
        MarkdownCustomElementType -> MarkdownBlockPlanType.CustomView
        MarkdownElementTypes.HTML_BLOCK -> MarkdownBlockPlanType.CustomView
        org.intellij.markdown.MarkdownTokenTypes.HORIZONTAL_RULE -> MarkdownBlockPlanType.ThematicBreak
        else -> MarkdownBlockPlanType.Fallback
    }
}
