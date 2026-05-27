package com.ptrain.markdown.demo

import com.ptrain.markdown.commonmark.MarkdownEventCallback
import com.ptrain.markdown.commonmark.MarkdownEventModel

internal object DemoEventCallback : MarkdownEventCallback {
    override fun onLinkClicked(params: Map<String, Any?>): Boolean {
        DemoLogger.log("click link $params")
        return false
    }

    override fun onImageClicked(url: String, description: String) {
        DemoLogger.log("click image url=$url description=$description")
    }

    override fun onCustomViewClicked(
        segmentIndex: Int,
        tag: String,
        attributes: Map<String, String>,
        content: String,
    ) {
        DemoLogger.log("click custom segment=$segmentIndex tag=$tag attrs=$attributes content=$content")
    }

    override fun exposureSpmBehavior(models: List<MarkdownEventModel>) {
        models.forEach {
            DemoLogger.log("exposure key=${it.key} type=${it.type} visible=${it.visible} percent=${it.visiblePercent} data=${it.data}")
        }
    }
}
