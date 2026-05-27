package com.ptrain.markdown.commonmark.render.block

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ptrain.markdown.commonmark.MarkdownStyles
import com.ptrain.markdown.commonmark.raw
import com.ptrain.markdown.commonmark.render.MarkdownDocumentRenderer
import com.ptrain.markdown.commonmark.render.MarkdownBlockScope
import com.ptrain.markdown.commonmark.render.MarkdownRenderContext
import com.ptrain.markdown.commonmark.render.MarkdownSpacingMode
import com.ptrain.markdown.commonmark.semanticChildren
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.flavours.gfm.GFMTokenTypes

@Composable
internal fun ListBlock(
    scope: MarkdownBlockScope,
    ordered: Boolean,
) {
    val context = scope.context
    val styles = context.styles
    androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(listItemSpacing(styles, ordered))) {
        scope.node.children.filter { it.type == MarkdownElementTypes.LIST_ITEM }.forEachIndexed { index, item ->
            val itemContent = item.semanticChildren()
            val checkbox = item.children.firstOrNull { it.type == GFMTokenTypes.CHECK_BOX }?.raw(context.source)
            ListItemRow(
                context = context,
                itemContent = itemContent,
                checkbox = checkbox,
                styles = styles,
                ordered = ordered,
                itemIndex = index,
            )
        }
    }
}

@Composable
private fun ListItemRow(
    context: MarkdownRenderContext,
    itemContent: List<ASTNode>,
    checkbox: String?,
    styles: MarkdownStyles,
    ordered: Boolean,
    itemIndex: Int,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(listMarkerSpacing(styles, ordered)),
    ) {
        if (checkbox != null) {
            TaskMarker(
                checked = checkbox.contains("x", ignoreCase = true),
                color = markerColor(styles, ordered),
                modifier = Modifier.padding(top = 4.dp),
            )
        } else {
            Text(
                text = if (ordered) "${itemIndex + 1}." else "\u2022",
                color = markerColor(styles, ordered),
                fontWeight = if (ordered && styles.baseOrder.bold) FontWeight.Bold else FontWeight.SemiBold,
                modifier = Modifier.padding(top = 1.dp),
            )
        }
        MarkdownDocumentRenderer(
            nodes = itemContent,
            modifier = Modifier.weight(1f),
            context = context,
            quoteDepth = 0,
            spacingMode = MarkdownSpacingMode.Compact,
        )
    }
}

@Composable
private fun TaskMarker(checked: Boolean, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(16.dp)
            .border(width = 1.dp, color = color),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Canvas(Modifier.size(10.dp)) {
                val stroke = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                drawLine(
                    color = color,
                    start = androidx.compose.ui.geometry.Offset(size.width * 0.1f, size.height * 0.55f),
                    end = androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height * 0.85f),
                    strokeWidth = stroke.width,
                )
                drawLine(
                    color = color,
                    start = androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height * 0.85f),
                    end = androidx.compose.ui.geometry.Offset(size.width * 0.92f, size.height * 0.15f),
                    strokeWidth = stroke.width,
                )
            }
        }
    }
}

private fun listItemSpacing(styles: MarkdownStyles, ordered: Boolean) =
    if (ordered) styles.baseOrder.itemSpacing ?: 0.dp else styles.baseBullet.itemSpacing ?: 0.dp

private fun listMarkerSpacing(styles: MarkdownStyles, ordered: Boolean) =
    if (ordered) styles.baseOrder.leadingSpacing else styles.baseBullet.leadingSpacing

private fun markerColor(styles: MarkdownStyles, ordered: Boolean): Color {
    if (ordered) {
        return styles.baseOrder.fontColor.takeOrElse { styles.link.fontColor }
    }
    return styles.baseBullet.shape.color.takeOrElse { styles.link.fontColor }
}
