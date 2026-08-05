package com.ptrain.markdown.commonmark.render.block

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.ptrain.markdown.commonmark.render.MarkdownBlockScope
import com.ptrain.markdown.commonmark.render.MarkdownDocumentRenderer
import com.ptrain.markdown.commonmark.render.MarkdownSpacingMode
import com.ptrain.markdown.commonmark.semanticChildren

@Composable
internal fun BlockQuoteBlock(scope: MarkdownBlockScope) {
    val styles = scope.context.styles
    val lineWidth = styles.blockQuote.lineWidth + scope.quoteDepth.dp
    Layout(
        modifier = Modifier
            .fillMaxWidth()
            .background(styles.blockQuote.backgroundColor, RoundedCornerShape(4.dp))
            .padding(start = styles.blockQuote.leftMargin, top = 12.dp, end = 12.dp, bottom = 12.dp),
        content = {
            Box(
                modifier = Modifier.background(
                    styles.blockQuote.lineColor,
                    RoundedCornerShape(styles.blockQuote.lineCornerRadius),
                ),
            )
            MarkdownDocumentRenderer(
                nodes = scope.node.semanticChildren(),
                context = scope.context,
                quoteDepth = scope.quoteDepth + 1,
                listDepth = scope.listDepth,
                spacingMode = MarkdownSpacingMode.TrimOuter,
            )
        },
    ) { measurables, constraints ->
        val lineWidthPx = lineWidth.roundToPx()
        val gapPx = styles.blockQuote.lineMargin.roundToPx()
        val contentWidth = if (constraints.maxWidth == Constraints.Infinity) {
            Constraints.Infinity
        } else {
            (constraints.maxWidth - lineWidthPx - gapPx).coerceAtLeast(0)
        }
        val contentConstraints = Constraints(
            minWidth = if (contentWidth == Constraints.Infinity) 0 else contentWidth,
            maxWidth = contentWidth,
            minHeight = 0,
            maxHeight = constraints.maxHeight,
        )
        val contentPlaceable = measurables[1].measure(contentConstraints)
        val linePlaceable = measurables[0].measure(
            Constraints(
                minWidth = lineWidthPx,
                maxWidth = lineWidthPx,
                minHeight = contentPlaceable.height,
                maxHeight = contentPlaceable.height,
            ),
        )
        val measuredWidth = if (constraints.maxWidth == Constraints.Infinity) {
            lineWidthPx + gapPx + contentPlaceable.width
        } else {
            constraints.maxWidth
        }
        layout(measuredWidth, contentPlaceable.height) {
            linePlaceable.placeRelative(0, 0)
            contentPlaceable.placeRelative(lineWidthPx + gapPx, 0)
        }
    }
}
