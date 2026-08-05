package com.ptrain.markdown.commonmark

import androidx.compose.runtime.Composable

class MarkdownCustomBlockContext internal constructor(
    val name: String,
    val attributes: Map<String, String>,
    val content: String,
    val raw: String,
    val styles: MarkdownStyles,
    val segmentIndex: Int,
    private val events: MarkdownEventCallback,
    private val renderContent: @Composable () -> Unit,
) {
    /** Render the custom block body as Markdown with the current styles and registry. */
    @Composable
    fun Content() = renderContent()

    fun notifyClicked() {
        events.onCustomViewClicked(segmentIndex, name, attributes, content)
    }
}

fun interface MarkdownCustomBlockRenderer {
    @Composable
    fun render(context: MarkdownCustomBlockContext)
}
