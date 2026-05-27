package com.ptrain.markdown.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.ptrain.markdown.commonmark.MarkdownRendererRegistry
import com.ptrain.markdown.commonmark.MarkdownStyles
import com.ptrain.markdown.commonmark.MarkdownText
import com.ptrain.markdown.commonmark.markdownExposureViewport
import com.ptrain.markdown.commonmark.render.MarkdownRenderMode
import com.ptrain.markdown.commonmark.rememberMarkdownExposureViewportState

@Composable
internal fun MarkdownPreviewPanel(
    markdown: String,
    styles: MarkdownStyles,
    renderMode: MarkdownRenderMode,
    renderers: MarkdownRendererRegistry,
    autoFollow: Boolean,
    onAutoFollowChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewScrollState = rememberScrollState()
    val exposureViewportState = rememberMarkdownExposureViewportState()

    Column(modifier = modifier) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
        ) {
            Text(
                text = "Preview",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
        if (markdown.isNotBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .markdownExposureViewport(exposureViewportState),
            ) {
                MarkdownText(
                    markdown = markdown,
                    styles = styles,
                    renderers = renderers,
                    renderMode = renderMode,
                    eventCallback = DemoEventCallback,
                    exposureViewportState = exposureViewportState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(previewScrollState),
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        }
    }

    LaunchedEffect(previewScrollState, autoFollow, markdown) {
        if (!autoFollow) {
            return@LaunchedEffect
        }
        snapshotFlow { previewScrollState.maxValue to markdown.length }
            .collect { (maxValue, _) ->
                previewScrollState.scrollTo(maxValue)
            }
    }
    LaunchedEffect(previewScrollState, exposureViewportState) {
        snapshotFlow { previewScrollState.value }
            .collect {
                exposureViewportState.requestEvaluate()
            }
    }
    LaunchedEffect(previewScrollState) {
        snapshotFlow { previewScrollState.isScrollInProgress to previewScrollState.isScrolledToBottom() }
            .collect { (isScrollInProgress, isAtBottom) ->
                if (isScrollInProgress && !isAtBottom) {
                    onAutoFollowChange(false)
                }
                if (isAtBottom) {
                    onAutoFollowChange(true)
                }
            }
    }
}

private fun androidx.compose.foundation.ScrollState.isScrolledToBottom(): Boolean =
    value >= maxValue
