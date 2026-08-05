package com.ptrain.markdown.commonmark

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.isSystemInDarkTheme
import com.ptrain.markdown.commonmark.render.MarkdownAnimationSpec
import com.ptrain.markdown.commonmark.render.MarkdownAnimationRuntime
import com.ptrain.markdown.commonmark.render.MarkdownAnimationController
import com.ptrain.markdown.commonmark.render.MarkdownAnimationEntry
import com.ptrain.markdown.commonmark.render.MarkdownDocumentRenderer
import com.ptrain.markdown.commonmark.render.MarkdownBlockPlan
import com.ptrain.markdown.commonmark.render.MarkdownRenderContext
import com.ptrain.markdown.commonmark.render.MarkdownRenderMode
import com.ptrain.markdown.commonmark.render.IncrementalRenderPlanner
import com.ptrain.markdown.commonmark.render.animationStartIndexForBlock
import com.ptrain.markdown.commonmark.render.markdownAnimationEntries
import com.ptrain.markdown.commonmark.render.markdownBlockPlans
import com.ptrain.markdown.commonmark.render.markdownAnimationDurations
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    styles: MarkdownStyles = defaultMarkdownStyles(isSystemInDarkTheme()),
    renderers: MarkdownRendererRegistry = MarkdownRendererRegistry.Empty,
    renderMode: MarkdownRenderMode = MarkdownRenderMode.Direct,
    animationSpec: MarkdownAnimationSpec = MarkdownAnimationSpec(),
    exposureConfig: MarkdownExposureConfig = MarkdownExposureConfig(),
    exposureViewportState: MarkdownExposureViewportState? = null,
    eventCallback: MarkdownEventCallback = MarkdownEventCallback.Empty,
    onBlockRendered: (Int) -> Unit = {},
    onRenderComplete: () -> Unit = {},
    playbackKey: Any? = null,
) {
    MarkdownTextContent(
        markdown = markdown,
        preparedDocument = null,
        modifier = modifier,
        styles = styles,
        renderers = renderers,
        renderMode = renderMode,
        animationSpec = animationSpec,
        exposureConfig = exposureConfig,
        exposureViewportState = exposureViewportState,
        eventCallback = eventCallback,
        onBlockRendered = onBlockRendered,
        onRenderComplete = onRenderComplete,
        playbackKey = playbackKey,
    )
}

/** Render a pre-parsed block snapshot and skip parsing on the UI path. */
@Composable
fun MarkdownBlocks(
    blocks: CommonMarkDocument,
    modifier: Modifier = Modifier,
    styles: MarkdownStyles = defaultMarkdownStyles(isSystemInDarkTheme()),
    renderers: MarkdownRendererRegistry = MarkdownRendererRegistry.Empty,
    renderMode: MarkdownRenderMode = MarkdownRenderMode.Direct,
    animationSpec: MarkdownAnimationSpec = MarkdownAnimationSpec(),
    exposureConfig: MarkdownExposureConfig = MarkdownExposureConfig(),
    exposureViewportState: MarkdownExposureViewportState? = null,
    eventCallback: MarkdownEventCallback = MarkdownEventCallback.Empty,
    onBlockRendered: (Int) -> Unit = {},
    onRenderComplete: () -> Unit = {},
    playbackKey: Any? = null,
) {
    MarkdownTextContent(
        markdown = blocks.source,
        preparedDocument = blocks,
        modifier = modifier,
        styles = styles,
        renderers = renderers,
        renderMode = renderMode,
        animationSpec = animationSpec,
        exposureConfig = exposureConfig,
        exposureViewportState = exposureViewportState,
        eventCallback = eventCallback,
        onBlockRendered = onBlockRendered,
        onRenderComplete = onRenderComplete,
        playbackKey = playbackKey,
    )
}

@Composable
private fun MarkdownTextContent(
    markdown: String,
    preparedDocument: CommonMarkDocument?,
    modifier: Modifier,
    styles: MarkdownStyles,
    renderers: MarkdownRendererRegistry,
    renderMode: MarkdownRenderMode,
    animationSpec: MarkdownAnimationSpec,
    exposureConfig: MarkdownExposureConfig,
    exposureViewportState: MarkdownExposureViewportState?,
    eventCallback: MarkdownEventCallback,
    onBlockRendered: (Int) -> Unit,
    onRenderComplete: () -> Unit,
    playbackKey: Any?,
) {
    val parser = remember { CommonMarkParser() }
    val document = if (preparedDocument != null) {
        preparedDocument
    } else {
        val parsed by produceState(initialValue = parser.parse(""), markdown, parser) {
            value = withContext(Dispatchers.Default) {
                parser.parse(markdown)
            }
        }
        parsed
    }
    val blockPlans = remember(document) { markdownBlockPlans(document.root.children) }
    val animationEntries = remember(document) {
        markdownAnimationEntries(document.root.children)
    }
    val animationKeys = remember(animationEntries) { animationEntries.map { it.key } }
    val animationDurations = remember(animationEntries, animationSpec) {
        markdownAnimationDurations(animationEntries, animationSpec)
    }
    var previousMarkdown by remember(playbackKey) { mutableStateOf<String?>(null) }
    var previousBlockPlans by remember(playbackKey) { mutableStateOf(blockPlans) }
    var revealedAnimationCount by remember(playbackKey) { mutableIntStateOf(if (renderMode == MarkdownRenderMode.Direct) animationKeys.size else 0) }
    var animatingAnimationIndex by remember(playbackKey) { mutableIntStateOf(-1) }
    val internalExposureViewportState = rememberMarkdownExposureViewportState()
    val activeExposureViewportState = exposureViewportState ?: internalExposureViewportState
    val exposureState = remember(eventCallback, activeExposureViewportState) {
        MarkdownExposureState(eventCallback, activeExposureViewportState)
    }

    LaunchedEffect(markdown, renderMode, blockPlans, playbackKey) {
        when (renderMode) {
            MarkdownRenderMode.Direct -> {
                revealedAnimationCount = animationKeys.size
                animatingAnimationIndex = -1
                previousMarkdown = markdown
                previousBlockPlans = blockPlans
                onRenderComplete()
            }
            MarkdownRenderMode.Animated -> {
                revealedAnimationCount = 0
                animatingAnimationIndex = -1
            }
            MarkdownRenderMode.AppendPrinting -> {
                val incrementalPlan = IncrementalRenderPlanner.plan(
                    previousMarkdown = previousMarkdown,
                    markdown = markdown,
                    oldBlocks = previousBlockPlans,
                    newBlocks = blockPlans,
                )
                revealedAnimationCount = animationStartIndexForBlock(
                    entries = animationEntries,
                    nodes = document.root.children,
                    blockIndex = incrementalPlan.playbackStartIndex,
                )
                animatingAnimationIndex = -1
            }
        }
    }

    val visibleBlockPlans = remember(blockPlans, animationEntries, revealedAnimationCount, renderMode) {
        when (renderMode) {
            MarkdownRenderMode.Direct -> blockPlans
            MarkdownRenderMode.Animated,
            MarkdownRenderMode.AppendPrinting,
            -> blockPlans.take(topLevelVisibleBlockCount(blockPlans, animationEntries, revealedAnimationCount))
        }
    }

    LaunchedEffect(exposureState, exposureConfig) {
        exposureState.updateConfig(exposureConfig)
    }

    LaunchedEffect(exposureState, activeExposureViewportState) {
        snapshotFlow { activeExposureViewportState.version }
            .collect {
                exposureState.requestViewportEvaluate()
            }
    }

    LaunchedEffect(exposureState, renderMode, revealedAnimationCount, animatingAnimationIndex, animationKeys.size) {
        val isAnimationRendering = renderMode != MarkdownRenderMode.Direct &&
            (animatingAnimationIndex >= 0 || revealedAnimationCount < animationKeys.size)
        exposureState.setSuppressed(isAnimationRendering)
    }

    LaunchedEffect(exposureState) {
        snapshotFlow { exposureState.requestVersion }
            .collect {
                exposureState.evaluate()
                val interval = exposureState.minEvaluateIntervalMs
                if (interval > 0L) {
                    delay(interval)
                }
            }
    }

    LaunchedEffect(renderMode, blockPlans, animationKeys, revealedAnimationCount, animatingAnimationIndex, animationSpec) {
        if (renderMode == MarkdownRenderMode.Direct || animatingAnimationIndex >= 0) {
            return@LaunchedEffect
        }
        if (revealedAnimationCount >= animationKeys.size) {
            previousMarkdown = markdown
            previousBlockPlans = blockPlans
            onRenderComplete()
            return@LaunchedEffect
        }

        val nextIndex = revealedAnimationCount
        revealedAnimationCount = nextIndex + 1
        val animationEntry = animationEntries.getOrNull(nextIndex)
        animatingAnimationIndex = if (animationEntry != null && animationSpec.blockPolicy.supports(animationEntry.node)) {
            nextIndex
        } else {
            -1
        }
    }

    ProvideMarkdownExposure(exposureState) {
        val renderContext = MarkdownRenderContext(
            source = document.source,
            styles = styles,
            parser = parser,
            renderers = renderers,
            eventCallback = eventCallback,
        )
        MarkdownDocumentRenderer(
            nodes = visibleBlockPlans.map { it.node },
            modifier = if (exposureViewportState == null) {
                modifier.markdownExposureViewport(internalExposureViewportState)
            } else {
                modifier
            },
            context = renderContext,
            quoteDepth = 0,
            animationController = if (renderMode == MarkdownRenderMode.Direct) {
                null
            } else {
                MarkdownAnimationController(
                    runtime = MarkdownAnimationRuntime(
                        keys = animationKeys,
                        visibleCount = revealedAnimationCount,
                        animatingIndex = animatingAnimationIndex,
                    ),
                    spec = animationSpec,
                    durations = animationDurations,
                    onBlockComplete = { completedKey ->
                        val completedIndex = animationKeys.indexOf(completedKey)
                        if (completedIndex == animatingAnimationIndex) {
                            onBlockRendered(completedIndex)
                            animatingAnimationIndex = -1
                        }
                    },
                )
            },
        )
    }
}

private fun topLevelVisibleBlockCount(
    blockPlans: List<MarkdownBlockPlan>,
    animationEntries: List<MarkdownAnimationEntry>,
    revealedAnimationCount: Int,
): Int {
    if (revealedAnimationCount <= 0) return 0
    return animationEntries
        .take(revealedAnimationCount)
        .maxOfOrNull { it.topLevelBlockIndex + 1 }
        ?.coerceAtMost(blockPlans.size)
        ?: 0
}
