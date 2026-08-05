package com.ptrain.markdown.commonmark

import androidx.compose.runtime.Composable
import com.ptrain.markdown.commonmark.render.model.MarkdownImage

enum class MarkdownProxyRenderScope {
    MarkdownBlock,
    TableCell,
    Inline,
}

data class MarkdownImageProxyContext(
    val image: MarkdownImage,
    val scope: MarkdownProxyRenderScope,
    val blockIndex: Int = -1,
)

data class MarkdownLinkProxyContext(
    val destination: String,
    val description: String,
    val title: String = "",
)

sealed interface MarkdownProxyResult {
    data object Original : MarkdownProxyResult
    data object Skip : MarkdownProxyResult
    class Replace(
        val compactInline: Boolean = true,
        val content: @Composable () -> Unit,
    ) : MarkdownProxyResult
}

/** Compose/KMP counterpart of CTMarkdown's ViewProxyResolver. */
interface MarkdownViewProxyResolver {
    @Composable
    fun proxyBlockImage(context: MarkdownImageProxyContext): MarkdownProxyResult = MarkdownProxyResult.Original

    @Composable
    fun proxyInlineImage(context: MarkdownImageProxyContext): MarkdownProxyResult = MarkdownProxyResult.Original

    @Composable
    fun proxyInlineLink(context: MarkdownLinkProxyContext): MarkdownProxyResult = MarkdownProxyResult.Original
}
