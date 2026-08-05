package com.ptrain.markdown.commonmark.render

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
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
    val mode: MarkdownAnimationMode = MarkdownAnimationMode.BlockFade,
    val intervalMillis: Int = 25,
    val chunkSize: Int = 1,
)

enum class MarkdownAnimationMode {
    BlockFade,
    Typewriter,
}

internal val LocalMarkdownTypewriterProgress = staticCompositionLocalOf<Float?> { null }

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

internal fun markdownAnimationDurations(
    entries: List<MarkdownAnimationEntry>,
    spec: MarkdownAnimationSpec,
): Map<String, Int> {
    if (spec.mode == MarkdownAnimationMode.BlockFade) {
        return entries.associate { it.key to spec.durationMillis.coerceAtLeast(0) }
    }
    val interval = spec.intervalMillis.coerceAtLeast(1).toLong()
    val chunk = spec.chunkSize.coerceAtLeast(1).toLong()
    val natural = entries.map { entry ->
        val count = (entry.node.endOffset - entry.node.startOffset).coerceAtLeast(1).toLong()
        (count * interval + chunk - 1L) / chunk
    }
    val total = natural.sum()
    val budget = spec.durationMillis.coerceAtLeast(0).toLong()
    val scale = if (total > budget && total > 0L) budget.toDouble() / total else 1.0
    return entries.mapIndexed { index, entry ->
        entry.key to (natural[index] * scale).toInt().coerceAtLeast(1)
    }.toMap()
}

@Composable
internal fun MarkdownAnimatedBlock(
    animationKey: String,
    modifier: Modifier = Modifier,
    animationSpec: MarkdownAnimationSpec,
    durationMillis: Int = animationSpec.durationMillis,
    typewriterEnabled: Boolean = false,
    onComplete: () -> Unit,
    content: @Composable () -> Unit,
) {
    val alpha = remember(animationKey) { Animatable(0f) }
    val latestOnComplete = rememberUpdatedState(onComplete)

    LaunchedEffect(animationKey, durationMillis, animationSpec.mode) {
        alpha.snapTo(0f)
        alpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis.coerceAtLeast(0)),
        )
        latestOnComplete.value()
    }

    if (animationSpec.mode == MarkdownAnimationMode.Typewriter && typewriterEnabled) {
        CompositionLocalProvider(LocalMarkdownTypewriterProgress provides alpha.value) {
            Box(modifier = modifier) { content() }
        }
    } else {
        Box(
            modifier = modifier.graphicsLayer {
                this.alpha = alpha.value
            },
        ) {
            content()
        }
    }
}
