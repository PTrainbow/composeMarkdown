package com.ptrain.markdown.commonmark.render

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ptrain.markdown.commonmark.CommonMarkParser
import com.ptrain.markdown.commonmark.MarkdownAstBlockContext
import com.ptrain.markdown.commonmark.MarkdownAstBlockRenderer
import com.ptrain.markdown.commonmark.MarkdownEventCallback
import com.ptrain.markdown.commonmark.MarkdownCustomBlockContext
import com.ptrain.markdown.commonmark.MarkdownCustomBlockNode
import com.ptrain.markdown.commonmark.MarkdownRendererRegistry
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
    val renderers: MarkdownRendererRegistry,
    val eventCallback: MarkdownEventCallback,
) {
    fun withSource(source: String): MarkdownRenderContext = copy(source = source)
}

internal data class MarkdownAnimationController(
    val runtime: MarkdownAnimationRuntime,
    val spec: MarkdownAnimationSpec,
    val onBlockComplete: (String) -> Unit,
    val durations: Map<String, Int>,
)

internal data class MarkdownBlockScope(
    val context: MarkdownRenderContext,
    val node: ASTNode,
    val segmentIndex: Int,
    val quoteDepth: Int,
    val listDepth: Int,
)

@Composable
internal fun MarkdownDocumentRenderer(
    nodes: List<ASTNode>,
    modifier: Modifier = Modifier,
    context: MarkdownRenderContext,
    quoteDepth: Int,
    listDepth: Int = 0,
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
                listDepth = listDepth,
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
    listDepth: Int,
    spacingMode: MarkdownSpacingMode,
    animationController: MarkdownAnimationController?,
) {
    val animationKey = markdownAnimationKey(index, block)
    val animationRuntime = animationController?.runtime
    if (animationRuntime != null && !animationRuntime.shouldRender(animationKey)) {
        return
    }

    val spacingBefore = if (spacingMode == MarkdownSpacingMode.TrimOuter && index == 0) {
        0.dp
    } else {
        MarkdownSpacing.before(block.node, context.styles, spacingMode)
    }
    if (spacingBefore.value > 0f) {
        Spacer(Modifier.height(spacingBefore))
    }

    val node = block.node
    val blockContent: @Composable () -> Unit = {
        MarkdownBlock(
            scope = MarkdownBlockScope(
                context = context,
                node = node,
                segmentIndex = index,
                quoteDepth = quoteDepth,
                listDepth = listDepth,
            ),
        )
    }
    if (animationRuntime == null) {
        blockContent()
    } else if (animationRuntime.isAnimating(animationKey)) {
        MarkdownAnimatedBlock(
            animationKey = animationKey,
            animationSpec = animationController.spec,
            durationMillis = animationController.durations[animationKey] ?: animationController.spec.durationMillis,
            typewriterEnabled = block.type == MarkdownBlockPlanType.Text ||
                block.type == MarkdownBlockPlanType.List ||
                block.type == MarkdownBlockPlanType.BlockQuote,
            onComplete = { animationController.onBlockComplete(animationKey) },
            content = blockContent,
        )
    } else {
        blockContent()
    }
    val spacing = if (spacingMode == MarkdownSpacingMode.TrimOuter && index == blockPlans.lastIndex) {
        0.dp
    } else {
        MarkdownSpacing.after(node, context.styles, spacingMode)
    }
    if (spacing.value > 0f) {
        Spacer(Modifier.height(spacing))
    }
}

@Composable
private fun MarkdownBlock(scope: MarkdownBlockScope) {
    val context = scope.context
    val node = scope.node
    if (node is MarkdownCustomBlockNode) {
        MarkdownCustomBlock(scope, node)
        return
    }
    val customContext = MarkdownAstBlockContext(
        source = context.source,
        node = node,
        styles = context.styles,
        parser = context.parser,
        events = context.eventCallback,
        segmentIndex = scope.segmentIndex,
    )
    if (context.renderers.blockRenderers().any { it.render(customContext) }) return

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

@Composable
private fun MarkdownCustomBlock(scope: MarkdownBlockScope, node: MarkdownCustomBlockNode) {
    val context = scope.context
    val body = node.content(context.source)
    val renderer = context.renderers.customBlockRenderer(node.name)
    val renderBody: @Composable () -> Unit = {
        val document = context.parser.parse(body)
        MarkdownDocumentRenderer(
            nodes = document.root.children,
            context = context.withSource(body),
            quoteDepth = scope.quoteDepth,
            listDepth = scope.listDepth,
            spacingMode = MarkdownSpacingMode.TrimOuter,
        )
    }
    if (renderer == null) {
        renderBody()
        return
    }
    renderer.render(
        MarkdownCustomBlockContext(
            name = node.name,
            attributes = node.attributes,
            content = body,
            raw = context.source.substring(node.startOffset, node.endOffset),
            styles = context.styles,
            segmentIndex = scope.segmentIndex,
            events = context.eventCallback,
            renderContent = renderBody,
        ),
    )
}
