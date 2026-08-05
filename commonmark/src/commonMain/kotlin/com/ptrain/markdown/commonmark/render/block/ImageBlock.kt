package com.ptrain.markdown.commonmark.render.block

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil3.compose.rememberAsyncImagePainter
import com.ptrain.markdown.commonmark.MarkdownEventKeys
import com.ptrain.markdown.commonmark.MarkdownImageProxyContext
import com.ptrain.markdown.commonmark.MarkdownProxyRenderScope
import com.ptrain.markdown.commonmark.MarkdownProxyResult
import com.ptrain.markdown.commonmark.markdownExposureTarget
import com.ptrain.markdown.commonmark.raw
import com.ptrain.markdown.commonmark.render.MarkdownBlockScope
import com.ptrain.markdown.commonmark.render.model.imageFromAst

@Composable
internal fun ImageBlock(
    scope: MarkdownBlockScope,
    modifier: Modifier = Modifier,
    contentScale: ContentScale? = null,
    proxyScope: MarkdownProxyRenderScope = MarkdownProxyRenderScope.MarkdownBlock,
) {
    val source = scope.context.source
    val node = scope.node
    val styles = scope.context.styles
    val image = imageFromAst(source, node)
    if (image == null) {
        Text(node.raw(source))
        return
    }
    when (val proxy = scope.context.renderers.viewProxyResolver()?.proxyBlockImage(
        MarkdownImageProxyContext(image, proxyScope, scope.segmentIndex),
    )) {
        MarkdownProxyResult.Skip -> return
        is MarkdownProxyResult.Replace -> {
            proxy.content()
            return
        }
        MarkdownProxyResult.Original, null -> Unit
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterStart,
    ) {
        val painter = rememberAsyncImagePainter(image.destination)
        val intrinsic = painter.intrinsicSize
        val hasSpecifiedSize = intrinsic != Size.Unspecified
        val intrinsicWidth = if (hasSpecifiedSize) intrinsic.width else 0f
        val intrinsicHeight = if (hasSpecifiedSize) intrinsic.height else 0f
        val hasIntrinsicSize = hasSpecifiedSize && intrinsicWidth.isFinite() && intrinsicHeight.isFinite() &&
            intrinsicWidth > 0f && intrinsicHeight > 0f
        val ratio = if (hasIntrinsicSize) intrinsicWidth / intrinsicHeight else DefaultBlockImageRatio
        val isLongImage = hasIntrinsicSize && intrinsicHeight > intrinsicWidth && styles.image.longImageHeight.value > 0f
        var imageHeight = if (isLongImage) styles.image.longImageHeight else maxWidth / ratio
        var imageWidth = if (isLongImage) imageHeight * ratio else maxWidth
        if (imageWidth > maxWidth) {
            val scale = maxWidth / imageWidth
            imageWidth = maxWidth
            imageHeight *= scale
        }
        val radius = minOf(styles.image.cornerRadius, imageWidth / 2, imageHeight / 2)
        val shape = RoundedCornerShape(radius)
        Surface(
            modifier = Modifier
                .width(imageWidth)
                .height(imageHeight)
                .markdownExposureTarget(
                    key = "image:${scope.segmentIndex}:${image.destination}",
                    type = MarkdownEventKeys.SourceImage,
                    data = mapOf("url" to image.destination, "description" to image.description),
                )
                .clickable { scope.context.eventCallback.onImageClicked(image.destination, image.description) },
            shape = shape,
            color = styles.image.placeholderColor,
            border = styles.image.borderWidth
                .takeIf { it.value > 0f && styles.image.borderColor.alpha > 0f }
                ?.let { BorderStroke(it, styles.image.borderColor) },
        ) {
            Image(
                painter = painter,
                contentDescription = image.description,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape),
                // The target box already preserves the source ratio. Failure scale belongs only
                // to the failure drawable and must never affect successfully loaded content.
                contentScale = contentScale ?: ContentScale.FillBounds,
            )
        }
    }
}

private const val DefaultBlockImageRatio = 638f / 360f
