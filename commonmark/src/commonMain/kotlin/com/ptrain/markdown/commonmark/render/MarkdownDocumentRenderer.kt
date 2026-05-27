package com.ptrain.markdown.commonmark.render

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ptrain.markdown.commonmark.CommonMarkParser
import com.ptrain.markdown.commonmark.MarkdownAstBlockContext
import com.ptrain.markdown.commonmark.MarkdownAstBlockRenderer
import com.ptrain.markdown.commonmark.MarkdownEventCallback
import com.ptrain.markdown.commonmark.MarkdownStyles
import com.ptrain.markdown.commonmark.isStructuralMarkdownToken
import com.ptrain.markdown.commonmark.render.block.BlockQuoteBlock
import com.ptrain.markdown.commonmark.render.block.CodeBlock
import com.ptrain.markdown.commonmark.render.block.HeadingBlock
import com.ptrain.markdown.commonmark.render.block.HorizontalRuleBlock
import com.ptrain.markdown.commonmark.render.block.HtmlFallbackBlock
import com.ptrain.markdown.commonmark.render.block.ImageBlock
import com.ptrain.markdown.commonmark.render.block.ListBlock
import com.ptrain.markdown.commonmark.render.block.ParagraphBlock
import com.ptrain.markdown.commonmark.render.block.TableBlock
import com.ptrain.markdown.commonmark.render.block.TextFallbackBlock
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.flavours.gfm.GFMElementTypes

internal data class MarkdownRenderContext(
    val source: String,
    val styles: MarkdownStyles,
    val parser: CommonMarkParser,
    val astBlockRenderers: List<MarkdownAstBlockRenderer>,
    val eventCallback: MarkdownEventCallback,
) {
    fun withSource(source: String): MarkdownRenderContext = copy(source = source)
}

internal data class MarkdownAnimationController(
    val runtime: MarkdownAnimationRuntime,
    val spec: MarkdownAnimationSpec,
    val onBlockComplete: (String) -> Unit,
)

internal data class MarkdownBlockScope(
    val context: MarkdownRenderContext,
    val node: ASTNode,
    val segmentIndex: Int,
    val quoteDepth: Int,
)

@Composable
internal fun MarkdownDocumentRenderer(
    nodes: List<ASTNode>,
    modifier: Modifier = Modifier,
    context: MarkdownRenderContext,
    quoteDepth: Int,
    spacingMode: MarkdownSpacingMode = MarkdownSpacingMode.Normal,
    animationController: MarkdownAnimationController? = null,
) {
    val semanticNodes = nodes.filterNot { it.isStructuralMarkdownToken() }
    val blockPlans = markdownBlockPlans(semanticNodes)
    Column(modifier = modifier) {
        blockPlans.forEachIndexed { index, block ->
            MarkdownPlannedBlock(
                blockPlans = blockPlans,
                block = block,
                index = index,
                context = context,
                quoteDepth = quoteDepth,
                spacingMode = spacingMode,
                animationController = animationController,
            )
        }
    }
}

@Composable
private fun MarkdownPlannedBlock(
    blockPlans: List<MarkdownBlockPlan>,
    block: MarkdownBlockPlan,
    index: Int,
    context: MarkdownRenderContext,
    quoteDepth: Int,
    spacingMode: MarkdownSpacingMode,
    animationController: MarkdownAnimationController?,
) {
    val animationKey = markdownAnimationKey(index, block)
    val animationRuntime = animationController?.runtime
    if (animationRuntime != null && !animationRuntime.shouldRender(animationKey)) {
        return
    }

    val node = block.node
    val blockContent: @Composable () -> Unit = {
        MarkdownBlock(
            scope = MarkdownBlockScope(
                context = context,
                node = node,
                segmentIndex = index,
                quoteDepth = quoteDepth,
            ),
        )
    }
    if (animationRuntime == null) {
        blockContent()
    } else if (animationRuntime.isAnimating(animationKey)) {
        MarkdownAnimatedBlock(
            animationKey = animationKey,
            animationSpec = animationController.spec,
            onComplete = { animationController.onBlockComplete(animationKey) },
            content = blockContent,
        )
    } else {
        blockContent()
    }
    val spacing = MarkdownSpacing.after(node, blockPlans.getOrNull(index + 1)?.node, context.styles, spacingMode)
    if (spacing.value > 0f) {
        Spacer(Modifier.height(spacing))
    }
}

@Composable
private fun MarkdownBlock(scope: MarkdownBlockScope) {
    val context = scope.context
    val node = scope.node
    val customContext = MarkdownAstBlockContext(
        source = context.source,
        node = node,
        styles = context.styles,
        parser = context.parser,
        events = context.eventCallback,
        segmentIndex = scope.segmentIndex,
    )
    if (context.astBlockRenderers.any { it.render(customContext) }) return

    when (node.type) {
        MarkdownElementTypes.ATX_1,
        MarkdownElementTypes.ATX_2,
        MarkdownElementTypes.ATX_3,
        MarkdownElementTypes.ATX_4,
        MarkdownElementTypes.ATX_5,
        MarkdownElementTypes.ATX_6,
        MarkdownElementTypes.SETEXT_1,
        MarkdownElementTypes.SETEXT_2,
        -> HeadingBlock(scope)
        MarkdownElementTypes.PARAGRAPH -> ParagraphBlock(scope)
        MarkdownElementTypes.UNORDERED_LIST -> ListBlock(
            scope = scope,
            ordered = false,
        )
        MarkdownElementTypes.ORDERED_LIST -> ListBlock(
            scope = scope,
            ordered = true,
        )
        MarkdownElementTypes.BLOCK_QUOTE -> BlockQuoteBlock(scope)
        MarkdownElementTypes.CODE_FENCE,
        MarkdownElementTypes.CODE_BLOCK,
        -> CodeBlock(scope)
        MarkdownElementTypes.IMAGE -> ImageBlock(scope)
        GFMElementTypes.TABLE -> TableBlock(scope)
        MarkdownElementTypes.HTML_BLOCK -> HtmlFallbackBlock(scope)
        MarkdownTokenTypes.HORIZONTAL_RULE -> HorizontalRuleBlock(context.styles)
        else -> TextFallbackBlock(scope)
    }
}
