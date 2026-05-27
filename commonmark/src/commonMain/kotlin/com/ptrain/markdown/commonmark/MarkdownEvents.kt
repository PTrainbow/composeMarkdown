package com.ptrain.markdown.commonmark

interface MarkdownEventCallback {
    fun onLinkClicked(params: Map<String, Any?>): Boolean = false

    fun onImageClicked(url: String, description: String) {}

    fun onCustomViewClicked(
        segmentIndex: Int,
        tag: String,
        attributes: Map<String, String>,
        content: String,
    ) {}

    fun onFootnoteClicked(index: String) {}

    fun exposureSpmBehavior(models: List<MarkdownEventModel>) {}

    object Empty : MarkdownEventCallback
}

data class MarkdownEventModel(
    val key: String,
    val type: String,
    val visible: Boolean,
    val visiblePercent: Int,
    val threshold: Float,
    val sessionId: String,
    val data: Map<String, Any?>,
)

object MarkdownEventKeys {
    const val ParamLink = "link"
    const val ParamSource = "source"
    const val SourceLink = "link"
    const val SourceImage = "image"
    const val SourceCustomView = "customview"
}
