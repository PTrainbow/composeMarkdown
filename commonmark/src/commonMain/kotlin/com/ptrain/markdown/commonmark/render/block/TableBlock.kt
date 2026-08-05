package com.ptrain.markdown.commonmark.render.block

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import com.ptrain.markdown.commonmark.MarkdownAstBlockContext
import com.ptrain.markdown.commonmark.render.MarkdownBlockScope
import com.ptrain.markdown.commonmark.render.MarkdownRenderContext
import com.ptrain.markdown.commonmark.MarkdownStyles
import com.ptrain.markdown.commonmark.blockImageParagraphOrNull
import com.ptrain.markdown.commonmark.hasInlineComposeContent
import com.ptrain.markdown.commonmark.render.inline.InlineContent
import com.ptrain.markdown.commonmark.render.inline.inlineText
import com.ptrain.markdown.commonmark.render.model.tableFromAst
import com.ptrain.markdown.commonmark.semanticChildren
import com.ptrain.markdown.commonmark.MarkdownProxyRenderScope
import org.intellij.markdown.MarkdownElementTypes

@Composable
internal fun TableBlock(scope: MarkdownBlockScope) {
    val context = scope.context
    val source = context.source
    val styles = context.styles
    val node = scope.node
    val table = remember(source, node) { tableFromAst(source, node) }
    if (table.rows.isEmpty()) return
    val shape = RoundedCornerShape(styles.table.tableBlockRadius)
    androidx.compose.foundation.layout.Column(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .clip(shape)
            .border(styles.table.borderWidth, styles.table.borderColor, shape),
    ) {
        table.rows.forEachIndexed { rowIndex, row ->
            TableRowLayout(
                columnCount = table.columnCount,
                columnWidth = styles.table.stretchColumnWidth,
                minRowHeight = styles.table.minRowHeight,
                maxRowHeight = styles.table.maxRowHeight,
                drawBottomBorder = styles.table.drawBorder && rowIndex < table.rows.lastIndex,
                styles = styles,
            ) {
                repeat(table.columnCount) { columnIndex ->
                    val cell = row.cells.getOrNull(columnIndex).orEmpty()
                    TableCell(
                        cell = cell,
                        header = rowIndex == 0,
                        styles = styles,
                        context = context,
                        segmentIndex = scope.segmentIndex,
                    )
                }
            }
        }
    }
}

@Composable
private fun TableRowLayout(
    columnCount: Int,
    columnWidth: Dp,
    minRowHeight: Dp,
    maxRowHeight: Dp,
    drawBottomBorder: Boolean,
    styles: MarkdownStyles,
    content: @Composable () -> Unit,
) {
    SubcomposeLayout(
        modifier = Modifier.drawWithContent {
            drawContent()
            if (!styles.table.drawBorder) return@drawWithContent
            val borderWidth = styles.table.borderWidth.toPx()
            val cellWidth = columnWidth.toPx()
            for (index in 1 until columnCount) {
                val x = cellWidth * index
                drawLine(
                    color = styles.table.borderColor,
                    start = androidx.compose.ui.geometry.Offset(x, 0f),
                    end = androidx.compose.ui.geometry.Offset(x, size.height),
                    strokeWidth = borderWidth,
                )
            }
            if (drawBottomBorder) {
                drawLine(
                    color = styles.table.borderColor,
                    start = androidx.compose.ui.geometry.Offset(0f, size.height),
                    end = androidx.compose.ui.geometry.Offset(size.width, size.height),
                    strokeWidth = borderWidth,
                )
            }
        },
    ) { constraints ->
        val columnWidthPx = columnWidth.roundToPx()
        val looseCellConstraints = Constraints(
            minWidth = columnWidthPx,
            maxWidth = columnWidthPx,
            minHeight = 0,
            maxHeight = constraints.maxHeight,
        )
        val firstPass = subcompose("measure", content).map { it.measure(looseCellConstraints) }
        val measuredMaxHeight = firstPass.maxOfOrNull { it.height } ?: 0
        val minHeightPx = minRowHeight.takeIf { it.value > 0f }?.roundToPx() ?: 0
        val maxHeightPx = maxRowHeight.takeIf { it.value > 0f }?.roundToPx() ?: Constraints.Infinity
        val rowHeight = measuredMaxHeight
            .coerceAtLeast(minHeightPx)
            .coerceAtMost(maxHeightPx)
        val fixedCellConstraints = Constraints(
            minWidth = columnWidthPx,
            maxWidth = columnWidthPx,
            minHeight = rowHeight,
            maxHeight = rowHeight,
        )
        val placeables = subcompose("layout", content).map { it.measure(fixedCellConstraints) }
        val width = columnWidthPx * columnCount
        layout(width, rowHeight) {
            placeables.forEachIndexed { index, placeable ->
                placeable.placeRelative(x = index * columnWidthPx, y = 0)
            }
        }
    }
}

@Composable
private fun TableCell(
    cell: String,
    header: Boolean,
    styles: MarkdownStyles,
    context: MarkdownRenderContext,
    segmentIndex: Int,
) {
    val cellStyle = if (header) styles.table.header else styles.table.body
    Box(
        modifier = Modifier
            .width(styles.table.stretchColumnWidth)
            .fillMaxHeight()
            .background(cellStyle.backgroundColor)
            .padding(horizontal = styles.table.cellLeftRightPadding, vertical = styles.table.cellTopBottomPadding),
        contentAlignment = Alignment.CenterStart,
    ) {
        val parser = context.parser
        val cellDocument = remember(cell, parser) { parser.parse(cell) }
        val cellContext = context.withSource(cell)
        val rootContext = MarkdownAstBlockContext(cell, cellDocument.root, styles, parser, context.eventCallback, segmentIndex)
        val customRendered = context.renderers.blockRenderers().any { it.render(rootContext) } ||
            cellDocument.root.semanticChildren().any { child ->
                val childContext = MarkdownAstBlockContext(cell, child, styles, parser, context.eventCallback, segmentIndex)
                context.renderers.blockRenderers().any { it.render(childContext) }
            }
        if (!customRendered) {
            val blockImageParagraph = cellDocument.root.blockImageParagraphOrNull()
            if (blockImageParagraph != null) {
                val imageWidth = styles.table.stretchColumnWidth - styles.table.cellLeftRightPadding * 2
                blockImageParagraph.children
                    .filter { it.type == MarkdownElementTypes.IMAGE }
                    .forEach {
                        ImageBlock(
                            scope = MarkdownBlockScope(
                                context = cellContext,
                                node = it,
                                segmentIndex = segmentIndex,
                                quoteDepth = 0,
                                listDepth = 0,
                            ),
                            modifier = Modifier.width(imageWidth),
                            proxyScope = MarkdownProxyRenderScope.TableCell,
                        )
                    }
            } else if (cellDocument.root.hasInlineComposeContent()) {
                InlineContent(
                    source = cell,
                    node = cellDocument.root,
                    styles = styles,
                    events = context.eventCallback,
                    segmentIndex = segmentIndex,
                    textFontSize = cellStyle.fontSize,
                    textLineHeight = cellStyle.fontSize * 1.45f,
                    textColor = cellStyle.fontColor,
                    viewProxyResolver = context.renderers.viewProxyResolver(),
                    proxyScope = MarkdownProxyRenderScope.TableCell,
                )
            } else {
                Text(
                    text = inlineText(source = cell, node = cellDocument.root, styles = styles),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = cellStyle.fontSize),
                    fontWeight = if (header) FontWeight.SemiBold else FontWeight.Normal,
                    color = cellStyle.fontColor,
                )
            }
        }
    }
}
