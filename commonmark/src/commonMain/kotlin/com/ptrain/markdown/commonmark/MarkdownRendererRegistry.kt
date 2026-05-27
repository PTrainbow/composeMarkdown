package com.ptrain.markdown.commonmark

class MarkdownRendererRegistry private constructor(
    private val blockRenderers: List<MarkdownAstBlockRenderer>,
) {
    internal fun blockRenderers(): List<MarkdownAstBlockRenderer> = blockRenderers

    class Builder {
        private val blockRenderers = mutableListOf<MarkdownAstBlockRenderer>()

        fun block(renderer: MarkdownAstBlockRenderer): Builder = apply {
            blockRenderers += renderer
        }

        fun build(): MarkdownRendererRegistry {
            return MarkdownRendererRegistry(blockRenderers.toList())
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
