package com.ptrain.markdown.commonmark.render.block

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ptrain.markdown.commonmark.render.MarkdownBlockScope
import com.ptrain.markdown.commonmark.render.MarkdownDocumentRenderer
import com.ptrain.markdown.commonmark.render.MarkdownSpacingMode
import com.ptrain.markdown.commonmark.semanticChildren

@Composable
internal fun BlockQuoteBlock(scope: MarkdownBlockScope) {
    val styles = scope.context.styles
    val lineWidth = styles.blockQuote.lineWidth + scope.quoteDepth.dp
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(styles.blockQuote.backgroundColor, RoundedCornerShape(4.dp))
            .padding(start = styles.blockQuote.leftMargin, top = 12.dp, end = 12.dp, bottom = 12.dp)
            .height(IntrinsicSize.Min),
    ) {
        Box(
            modifier = Modifier
                .width(lineWidth)
                .fillMaxHeight()
                .background(styles.blockQuote.lineColor, RoundedCornerShape(styles.blockQuote.lineCornerRadius)),
        )
        androidx.compose.foundation.layout.Spacer(Modifier.width(styles.blockQuote.lineMargin))
        MarkdownDocumentRenderer(
            nodes = scope.node.semanticChildren(),
            modifier = Modifier.weight(1f),
            context = scope.context,
            quoteDepth = scope.quoteDepth + 1,
            spacingMode = MarkdownSpacingMode.Compact,
        )
    }
}
