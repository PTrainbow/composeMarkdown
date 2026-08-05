package com.ptrain.markdown.commonmark.render.block

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ptrain.markdown.commonmark.MarkdownStyles
import com.ptrain.markdown.commonmark.ShapeType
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
    val depth = scope.listDepth
    val items = scope.node.children.filter { it.type == MarkdownElementTypes.LIST_ITEM }
    val markerNumbers = items.mapIndexed { index, item ->
        item.children
            .firstOrNull { it.type == org.intellij.markdown.MarkdownTokenTypes.LIST_NUMBER }
            ?.raw(context.source)
            ?.takeWhile { it.isDigit() }
            ?.toIntOrNull()
            ?: (index + 1)
    }
    val markerSlotWidth = if (ordered) {
        val digitCount = markerNumbers.maxOrNull()?.toString()?.length ?: 1
        val fontSize = styles.orderStyle(depth + 1).fontSize ?: styles.paragraph.fontSize
        maxOf(16.dp, (fontSize.value * (digitCount + 1) * 0.65f).dp)
    } else {
        maxOf(16.dp, styles.bulletStyle(depth + 1).shape.size)
    }
    val itemSpacing = if (ordered) {
        styles.orderStyle(depth + 1).itemSpacingAtLevel(depth)
    } else {
        styles.bulletStyle(depth + 1).itemSpacingAtLevel(depth)
    } ?: styles.paragraph.paragraphSpacing
    androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(itemSpacing)) {
        items.forEachIndexed { index, item ->
            val itemContent = item.semanticChildren()
            val checkbox = item.children.firstOrNull { it.type == GFMTokenTypes.CHECK_BOX }?.raw(context.source)
            ListItemRow(
                context = context,
                itemContent = itemContent,
                checkbox = checkbox,
                styles = styles,
                ordered = ordered,
                itemIndex = index,
                listDepth = depth,
                markerNumber = markerNumbers[index],
                markerSlotWidth = markerSlotWidth,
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
    listDepth: Int,
    markerNumber: Int?,
    markerSlotWidth: androidx.compose.ui.unit.Dp,
) {
    val orderStyle = styles.orderStyle(listDepth + 1)
    val bulletStyle = styles.bulletStyle(listDepth + 1)
    val leading = if (ordered) orderStyle.leadingAtLevel(listDepth) else bulletStyle.leadingAtLevel(listDepth)
    val markerSpacing = if (ordered) {
        orderStyle.leadingSpacingAtLevel(listDepth)
    } else {
        bulletStyle.leadingSpacingAtLevel(listDepth)
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = leading),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(markerSpacing),
    ) {
        if (ordered && checkbox == null) {
            Text(
                text = "${markerNumber ?: (itemIndex + 1)}.",
                modifier = Modifier
                    .width(markerSlotWidth)
                    .alignBy(FirstBaseline),
                color = markerColor(styles, ordered, listDepth),
                fontSize = orderStyle.fontSize ?: styles.paragraph.fontSize,
                lineHeight = styles.paragraph.lineHeight,
                fontWeight = if (orderStyle.bold) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.End,
            )
        } else {
            Box(
                modifier = Modifier
                    .width(markerSlotWidth)
                    .height(styles.paragraph.lineHeight.value.dp)
                    .alignBy(FirstBaseline),
                contentAlignment = Alignment.CenterEnd,
            ) {
                // Propagate the same first baseline as paragraph text; the marker is drawn at
                // the visual center of that line box, matching CTMarkdown's baseline formula.
                Text(
                    text = "\u00A0",
                    color = Color.Transparent,
                    fontSize = styles.paragraph.fontSize,
                    lineHeight = styles.paragraph.lineHeight,
                )
                if (checkbox != null) {
                    TaskMarker(
                        checked = checkbox.contains("x", ignoreCase = true),
                        color = markerColor(styles, ordered, listDepth),
                    )
                } else {
                    BulletMarker(bulletStyle)
                }
            }
        }
        MarkdownDocumentRenderer(
            nodes = itemContent,
            modifier = Modifier
                .weight(1f)
                .alignBy(FirstBaseline),
            context = context,
            quoteDepth = 0,
            listDepth = listDepth + 1,
            spacingMode = MarkdownSpacingMode.TrimOuter,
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

@Composable
private fun BulletMarker(style: com.ptrain.markdown.commonmark.BulletStyle, modifier: Modifier = Modifier) {
    val shape = style.shape
    when (shape.type) {
        ShapeType.Icon -> Text(shape.icon ?: "•", color = shape.color.takeOrElse { Color.Black })
        else -> Canvas(modifier.size(shape.size)) {
            val color = shape.color.takeOrElse { Color.Black }
            when (shape.type) {
                ShapeType.Circle -> drawCircle(color)
                ShapeType.Ring -> drawCircle(color, style = androidx.compose.ui.graphics.drawscope.Stroke(shape.lineWidth.toPx()))
                ShapeType.Rect, ShapeType.RectOutline -> drawRoundRect(
                    color = color,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(shape.radius.toPx()),
                    style = if (shape.type == ShapeType.RectOutline) {
                        androidx.compose.ui.graphics.drawscope.Stroke(shape.lineWidth.toPx())
                    } else {
                        androidx.compose.ui.graphics.drawscope.Fill
                    },
                )
                ShapeType.Icon -> Unit
            }
        }
    }
}

private fun markerColor(styles: MarkdownStyles, ordered: Boolean, level: Int = 0): Color {
    if (ordered) {
        return styles.orderStyle(level + 1).fontColor.takeOrElse { styles.link.fontColor }
    }
    return styles.bulletStyle(level + 1).shape.color.takeOrElse { styles.link.fontColor }
}
