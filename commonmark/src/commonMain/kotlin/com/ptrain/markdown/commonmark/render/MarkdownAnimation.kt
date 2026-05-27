package com.ptrain.markdown.commonmark.render

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.ptrain.markdown.commonmark.isStructuralMarkdownToken
import org.intellij.markdown.ast.ASTNode

fun interface MarkdownBlockAnimationPolicy {
    fun supports(node: ASTNode): Boolean
}

object MarkdownBlockAnimationPolicies {
    val Always: MarkdownBlockAnimationPolicy = MarkdownBlockAnimationPolicy { true }
}

data class MarkdownAnimationSpec(
    val durationMillis: Int = 260,
    val blockPolicy: MarkdownBlockAnimationPolicy = MarkdownBlockAnimationPolicies.Always,
)

internal data class MarkdownAnimationEntry(
    val key: String,
    val node: ASTNode,
    val topLevelBlockIndex: Int,
)

internal data class MarkdownAnimationRuntime(
    val keys: List<String>,
    val visibleCount: Int,
    val animatingIndex: Int,
) {
    private val indexByKey = keys.withIndex().associate { it.value to it.index }

    fun indexOf(key: String): Int? = indexByKey[key]
    fun shouldRender(key: String): Boolean = indexByKey[key]?.let { it < visibleCount } ?: true
    fun isAnimating(key: String): Boolean = indexByKey[key] == animatingIndex
}

internal fun markdownAnimationEntries(
    nodes: List<ASTNode>,
): List<MarkdownAnimationEntry> {
    val blockPlans = markdownBlockPlans(nodes.filterNot { it.isStructuralMarkdownToken() })
    return blockPlans.mapIndexed { index, block ->
        MarkdownAnimationEntry(
            key = markdownAnimationKey(index, block),
            node = block.node,
            topLevelBlockIndex = index,
        )
    }
}

internal fun markdownAnimationKey(index: Int, block: MarkdownBlockPlan): String {
    return "$index:${block.key}"
}

internal fun animationStartIndexForBlock(
    entries: List<MarkdownAnimationEntry>,
    nodes: List<ASTNode>,
    blockIndex: Int,
): Int {
    if (blockIndex <= 0) return 0
    val blockPlans = markdownBlockPlans(nodes.filterNot { it.isStructuralMarkdownToken() })
    if (blockIndex >= blockPlans.size) return entries.size
    return entries.indexOfFirst { it.topLevelBlockIndex >= blockIndex }
        .takeIf { it >= 0 }
        ?: entries.size
}

@Composable
internal fun MarkdownAnimatedBlock(
    animationKey: String,
    modifier: Modifier = Modifier,
    animationSpec: MarkdownAnimationSpec,
    onComplete: () -> Unit,
    content: @Composable () -> Unit,
) {
    val alpha = remember(animationKey) { Animatable(0f) }
    val latestOnComplete = rememberUpdatedState(onComplete)

    LaunchedEffect(animationKey, animationSpec.durationMillis) {
        alpha.snapTo(0f)
        alpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(animationSpec.durationMillis),
        )
        latestOnComplete.value()
    }

    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha.value
        },
    ) {
        content()
    }
}
