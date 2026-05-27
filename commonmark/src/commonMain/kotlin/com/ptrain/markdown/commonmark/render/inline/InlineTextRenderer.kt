package com.ptrain.markdown.commonmark.render.inline

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import coil3.compose.rememberAsyncImagePainter
import com.ptrain.markdown.commonmark.CodeInlineSegment
import com.ptrain.markdown.commonmark.ImageInlineSegment
import com.ptrain.markdown.commonmark.InlineSegment
import com.ptrain.markdown.commonmark.LinkInlineSegment
import com.ptrain.markdown.commonmark.MarkdownEventCallback
import com.ptrain.markdown.commonmark.MarkdownEventKeys
import com.ptrain.markdown.commonmark.MarkdownStyles
import com.ptrain.markdown.commonmark.StyledTextInlineSegment
import com.ptrain.markdown.commonmark.TextInlineSegment
import com.ptrain.markdown.commonmark.descendants
import com.ptrain.markdown.commonmark.markdownExposureTarget
import com.ptrain.markdown.commonmark.raw
import com.ptrain.markdown.commonmark.render.model.imageFromAst
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.flavours.gfm.GFMElementTypes

@Composable
internal fun inlineText(source: String, node: ASTNode, styles: MarkdownStyles): AnnotatedString {
    return remember(source, node, styles) {
        buildAnnotatedString {
            appendInlineNode(source, node, styles)
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
internal fun InlineContent(source: String, node: ASTNode, styles: MarkdownStyles) {
    InlineContent(
        source = source,
        node = node,
        styles = styles,
        events = MarkdownEventCallback.Empty,
        segmentIndex = -1,
        textFontSize = styles.paragraph.fontSize,
        textLineHeight = styles.paragraph.lineHeight,
        textColor = styles.paragraph.fontColor,
    )
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
internal fun InlineContent(
    source: String,
    node: ASTNode,
    styles: MarkdownStyles,
    events: MarkdownEventCallback,
    segmentIndex: Int,
) {
    InlineContent(
        source = source,
        node = node,
        styles = styles,
        events = events,
        segmentIndex = segmentIndex,
        textFontSize = styles.paragraph.fontSize,
        textLineHeight = styles.paragraph.lineHeight,
        textColor = styles.paragraph.fontColor,
    )
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
internal fun InlineContent(
    source: String,
    node: ASTNode,
    styles: MarkdownStyles,
    events: MarkdownEventCallback,
    segmentIndex: Int,
    textFontSize: TextUnit,
    textLineHeight: TextUnit,
    textColor: androidx.compose.ui.graphics.Color,
) {
    val segments = remember(source, node, styles) { inlineSegments(source, node, styles) }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(styles.code.inlinePaddingHorizontal)) {
        segments.forEach { segment ->
            when (segment) {
                is TextInlineSegment -> Text(
                    text = segment.text,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = textFontSize,
                        lineHeight = textLineHeight,
                    ),
                    color = textColor,
                )
                is StyledTextInlineSegment -> Text(
                    text = segment.text,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = textFontSize,
                        lineHeight = textLineHeight,
                    ),
                    color = textColor,
                )
                is LinkInlineSegment -> {
                    val exposureKey = "link:$segmentIndex:${segment.destination}:${segment.literal}"
                    val exposureData = mapOf(
                        "url" to segment.destination,
                        "content" to segment.literal,
                        "source" to MarkdownEventKeys.SourceLink,
                    )
                    Text(
                        text = segment.text,
                        modifier = Modifier
                            .markdownExposureTarget(
                                key = exposureKey,
                                type = MarkdownEventKeys.SourceLink,
                                data = exposureData,
                            )
                            .clickable {
                                events.onLinkClicked(
                                    mapOf(
                                        MarkdownEventKeys.ParamLink to segment.destination,
                                        MarkdownEventKeys.ParamSource to MarkdownEventKeys.SourceLink,
                                    ),
                                )
                            },
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = textFontSize,
                            lineHeight = textLineHeight,
                        ),
                        color = textColor,
                    )
                }
                is CodeInlineSegment -> Text(
                    text = segment.text,
                    modifier = Modifier
                        .background(styles.code.inlineBackgroundColor, RoundedCornerShape(styles.code.inlineBackgroundRadius))
                        .padding(horizontal = styles.code.inlinePaddingHorizontal, vertical = styles.code.inlinePaddingVertical),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = styles.code.inlineFontSize,
                    ),
                    color = styles.code.inlineFontColor,
                )
                is ImageInlineSegment -> InlineImage(segment, styles, events, segmentIndex)
            }
        }
    }
}

@Composable
private fun InlineImage(
    segment: ImageInlineSegment,
    styles: MarkdownStyles,
    events: MarkdownEventCallback,
    segmentIndex: Int,
) {
    val imageSize = styles.paragraph.lineHeight.value.takeIf { it > 0f }?.dp ?: 24.dp
    Image(
        painter = rememberAsyncImagePainter(segment.image.destination),
        contentDescription = segment.image.description,
        modifier = Modifier
            .size(imageSize)
            .markdownExposureTarget(
                key = "image:$segmentIndex:${segment.image.destination}",
                type = MarkdownEventKeys.SourceImage,
                data = mapOf("url" to segment.image.destination, "description" to segment.image.description),
            )
            .clickable { events.onImageClicked(segment.image.destination, segment.image.description) },
        contentScale = ContentScale.Fit,
    )
}

private fun inlineSegments(source: String, node: ASTNode, styles: MarkdownStyles): List<InlineSegment> {
    val segments = mutableListOf<InlineSegment>()
    collectInlineSegments(source, node, styles, segments)
    return mergeTextSegments(segments)
}

private fun collectInlineSegments(
    source: String,
    node: ASTNode,
    styles: MarkdownStyles,
    out: MutableList<InlineSegment>,
) {
    when (node.type) {
        MarkdownElementTypes.CODE_SPAN -> out += CodeInlineSegment(node.raw(source).trim('`'))
        MarkdownElementTypes.IMAGE -> imageFromAst(source, node)?.let { out += ImageInlineSegment(it) }
        MarkdownElementTypes.INLINE_LINK,
        MarkdownElementTypes.AUTOLINK,
        -> out += LinkInlineSegment(
            text = buildAnnotatedString {
                appendInlineNode(source, node, styles)
            },
            destination = linkDestination(source, node),
            literal = inlineTextPlain(source, node),
        )
        MarkdownElementTypes.STRONG,
        MarkdownElementTypes.EMPH,
        GFMElementTypes.STRIKETHROUGH,
        -> out += StyledTextInlineSegment(
            buildAnnotatedString {
                appendInlineNode(source, node, styles)
            },
        )
        MarkdownTokenTypes.TEXT,
        MarkdownTokenTypes.ATX_CONTENT,
        MarkdownTokenTypes.SETEXT_CONTENT,
        -> out += TextInlineSegment(node.raw(source))
        MarkdownTokenTypes.EOL -> out += TextInlineSegment(" ")
        else -> node.children.forEach { collectInlineSegments(source, it, styles, out) }
    }
}

private fun linkDestination(source: String, node: ASTNode): String {
    if (node.type == MarkdownElementTypes.AUTOLINK) {
        return node.raw(source).trim('<', '>')
    }
    return node.descendants()
        .firstOrNull { it.type == MarkdownElementTypes.LINK_DESTINATION }
        ?.raw(source)
        ?.trim()
        ?.trim('<', '>', '(', ')')
        .orEmpty()
}

private fun mergeTextSegments(segments: List<InlineSegment>): List<InlineSegment> {
    val out = mutableListOf<InlineSegment>()
    for (segment in segments) {
        val last = out.lastOrNull()
        if (segment is TextInlineSegment && last is TextInlineSegment) {
            out[out.lastIndex] = TextInlineSegment(last.text + segment.text)
        } else {
            out += segment
        }
    }
    return out
}

internal fun inlineTextPlain(source: String, node: ASTNode): String {
    if (node.children.isEmpty()) {
        return when (node.type) {
            MarkdownTokenTypes.TEXT,
            MarkdownTokenTypes.ATX_CONTENT,
            MarkdownTokenTypes.SETEXT_CONTENT,
            -> node.raw(source)
            else -> ""
        }
    }
    return node.children.joinToString("") { inlineTextPlain(source, it) }
}

private fun AnnotatedString.Builder.appendInlineNode(
    source: String,
    node: ASTNode,
    styles: MarkdownStyles,
) {
    when (node.type) {
        MarkdownTokenTypes.TEXT,
        MarkdownTokenTypes.ATX_CONTENT,
        MarkdownTokenTypes.SETEXT_CONTENT,
        -> append(node.raw(source))
        MarkdownTokenTypes.EOL -> append(' ')
        MarkdownTokenTypes.HARD_LINE_BREAK -> append('\n')
        MarkdownElementTypes.CODE_SPAN -> appendCodeSpan(source, node, styles)
        MarkdownElementTypes.STRONG -> withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
            appendChildren(source, node, styles)
        }
        MarkdownElementTypes.EMPH -> withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
            appendChildren(source, node, styles)
        }
        GFMElementTypes.STRIKETHROUGH -> withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
            appendChildren(source, node, styles)
        }
        MarkdownElementTypes.INLINE_LINK,
        MarkdownElementTypes.AUTOLINK,
        -> appendLink(source, node, styles)
        MarkdownElementTypes.IMAGE -> {
            val image = imageFromAst(source, node)
            append(image?.description?.takeIf { it.isNotBlank() } ?: "\uFFFC")
        }
        else -> appendChildren(source, node, styles)
    }
}

private fun AnnotatedString.Builder.appendCodeSpan(source: String, node: ASTNode, styles: MarkdownStyles) {
    withStyle(
        SpanStyle(
            fontFamily = FontFamily.Monospace,
            fontSize = styles.code.inlineFontSize,
            background = styles.code.inlineBackgroundColor,
            color = styles.code.inlineFontColor,
        ),
    ) {
        append(node.raw(source).trim('`'))
    }
}

private fun AnnotatedString.Builder.appendLink(source: String, node: ASTNode, styles: MarkdownStyles) {
    withStyle(
        SpanStyle(
            color = styles.link.fontColor,
            textDecoration = if (styles.link.underline) TextDecoration.Underline else TextDecoration.None,
            fontWeight = if (styles.link.bold) FontWeight.Bold else null,
        ),
    ) {
        val textNode = node.children.firstOrNull { it.type == MarkdownElementTypes.LINK_TEXT }
        if (textNode != null) {
            appendChildren(source, textNode, styles)
        } else {
            append(node.raw(source).trim('<', '>'))
        }
    }
}

private fun AnnotatedString.Builder.appendChildren(source: String, node: ASTNode, styles: MarkdownStyles) {
    node.children.forEach { appendInlineNode(source, it, styles) }
}
