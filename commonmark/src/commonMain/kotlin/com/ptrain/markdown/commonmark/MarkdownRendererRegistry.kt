package com.ptrain.markdown.commonmark

class MarkdownRendererRegistry private constructor(
    private val blockRenderers: List<MarkdownAstBlockRenderer>,
    private val customBlockRenderers: Map<String, MarkdownCustomBlockRenderer>,
    private val viewProxyResolver: MarkdownViewProxyResolver?,
) {
    internal fun blockRenderers(): List<MarkdownAstBlockRenderer> = blockRenderers
    internal fun customBlockRenderer(name: String): MarkdownCustomBlockRenderer? = customBlockRenderers[name]
    internal fun viewProxyResolver(): MarkdownViewProxyResolver? = viewProxyResolver

    class Builder {
        private val blockRenderers = mutableListOf<MarkdownAstBlockRenderer>()
        private val customBlockRenderers = mutableMapOf<String, MarkdownCustomBlockRenderer>()
        private var viewProxyResolver: MarkdownViewProxyResolver? = null

        fun block(renderer: MarkdownAstBlockRenderer): Builder = apply {
            blockRenderers += renderer
        }

        fun customBlock(name: String, renderer: MarkdownCustomBlockRenderer): Builder = apply {
            require(name.matches(Regex("[A-Za-z][A-Za-z0-9_-]*"))) { "Invalid custom block name: $name" }
            customBlockRenderers[name] = renderer
        }

        fun viewProxy(resolver: MarkdownViewProxyResolver): Builder = apply {
            viewProxyResolver = resolver
        }

        fun build(): MarkdownRendererRegistry {
            return MarkdownRendererRegistry(
                blockRenderers = blockRenderers.toList(),
                customBlockRenderers = customBlockRenderers.toMap(),
                viewProxyResolver = viewProxyResolver,
            )
        }
    }

    companion object {
        val Empty: MarkdownRendererRegistry = Builder().build()
    }
}

fun markdownRenderers(configure: MarkdownRendererRegistry.Builder.() -> Unit): MarkdownRendererRegistry {
    return MarkdownRendererRegistry.Builder()
        .apply(configure)
        .build()
}
