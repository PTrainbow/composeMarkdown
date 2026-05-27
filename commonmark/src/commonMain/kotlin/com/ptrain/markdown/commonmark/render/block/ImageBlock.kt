package com.ptrain.markdown.commonmark.render.block

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil3.compose.rememberAsyncImagePainter
import com.ptrain.markdown.commonmark.FailureImageScaleType
import com.ptrain.markdown.commonmark.MarkdownEventKeys
import com.ptrain.markdown.commonmark.markdownExposureTarget
import com.ptrain.markdown.commonmark.raw
import com.ptrain.markdown.commonmark.render.MarkdownBlockScope
import com.ptrain.markdown.commonmark.render.model.imageFromAst

@Composable
internal fun ImageBlock(
    scope: MarkdownBlockScope,
    modifier: Modifier = Modifier,
    contentScale: ContentScale? = null,
    widthToHeightRatio: Float? = null,
) {
    val source = scope.context.source
    val node = scope.node
    val styles = scope.context.styles
    val image = imageFromAst(source, node)
    if (image == null) {
        Text(node.raw(source))
        return
    }

    val containerModifier = widthToHeightRatio
        ?.takeIf { it > 0f }
        ?.let { modifier.aspectRatio(it) }
        ?: modifier
            .fillMaxWidth()
            .height(styles.image.longImageHeight)

    BoxWithConstraints(modifier = containerModifier) {
        val imageWidth = maxWidth
        val imageHeight = maxHeight
        val radius = minOf(styles.image.cornerRadius, imageWidth / 2, imageHeight / 2)
        val shape = RoundedCornerShape(radius)
        Box(modifier = Modifier.fillMaxSize()) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .markdownExposureTarget(
                        key = "image:${scope.segmentIndex}:${image.destination}",
                        type = MarkdownEventKeys.SourceImage,
                        data = mapOf("url" to image.destination, "description" to image.description),
                    )
                    .clickable { scope.context.eventCallback.onImageClicked(image.destination, image.description) },
                shape = shape,
                color = styles.image.backgroundColor,
                border = styles.image.borderWidth
                    .takeIf { it.value > 0f && styles.image.borderColor.alpha > 0f }
                    ?.let { BorderStroke(it, styles.image.borderColor) },
            ) {
                Image(
                    painter = rememberAsyncImagePainter(image.destination),
                    contentDescription = image.description,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape),
                    contentScale = contentScale ?: styles.image.failureImageScaleType.toContentScale(),
                )
            }
        }
    }
}

private fun FailureImageScaleType.toContentScale(): ContentScale {
    return when (this) {
        FailureImageScaleType.CenterCrop -> ContentScale.Crop
        FailureImageScaleType.Center -> ContentScale.None
        FailureImageScaleType.CenterInside -> ContentScale.Fit
    }
}
