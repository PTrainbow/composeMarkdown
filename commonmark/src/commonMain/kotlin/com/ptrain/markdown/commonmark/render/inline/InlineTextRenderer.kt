package com.ptrain.markdown.commonmark.render.inline

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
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
import com.ptrain.markdown.commonmark.MarkdownImageProxyContext
import com.ptrain.markdown.commonmark.MarkdownLinkProxyContext
import com.ptrain.markdown.commonmark.MarkdownProxyRenderScope
import com.ptrain.markdown.commonmark.MarkdownProxyResult
import com.ptrain.markdown.commonmark.MarkdownViewProxyResolver
import com.ptrain.markdown.commonmark.RegexRuleGroup
import com.ptrain.markdown.commonmark.StyledTextInlineSegment
import com.ptrain.markdown.commonmark.TextInlineSegment
import com.ptrain.markdown.commonmark.descendants
import com.ptrain.markdown.commonmark.markdownExposureTarget
import com.ptrain.markdown.commonmark.raw
import com.ptrain.markdown.commonmark.render.model.imageFromAst
import com.ptrain.markdown.commonmark.render.LocalMarkdownTypewriterProgress
import kotlin.math.roundToInt
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.flavours.gfm.GFMElementTypes

@Composable
internal fun inlineText(source: String, node: ASTNode, styles: MarkdownStyles): AnnotatedString {
    val fullText = remember(source, node, styles) {
        buildAnnotatedString {
            appendInlineNode(source, node, styles)
        }
    }
    val progress = LocalMarkdownTypewriterProgress.current ?: return fullText
    return fullText.subSequence(0, (fullText.length * progress).roundToInt().coerceIn(0, fullText.length))
}

@Composable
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
        viewProxyResolver = null,
    )
}

@Composable
internal fun InlineContent(
    source: String,
    node: ASTNode,
    styles: MarkdownStyles,
    events: MarkdownEventCallback,
    segmentIndex: Int,
    viewProxyResolver: MarkdownViewProxyResolver? = null,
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
        viewProxyResolver = viewProxyResolver,
    )
}

@Composable
internal fun InlineContent(
    source: String,
    node: ASTNode,
    styles: MarkdownStyles,
    events: MarkdownEventCallback,
    segmentIndex: Int,
    textFontSize: TextUnit,
    textLineHeight: TextUnit,
    textColor: androidx.compose.ui.graphics.Color,
    viewProxyResolver: MarkdownViewProxyResolver? = null,
    proxyScope: MarkdownProxyRenderScope = MarkdownProxyRenderScope.Inline,
) {
    val segments = remember(source, node, styles) { inlineSegments(source, node, styles) }
    val typewriterProgress = LocalMarkdownTypewriterProgress.current
    BaselineFlowRow(
        modifier = Modifier.drawWithContent {
            val progress = typewriterProgress ?: 1f
            clipRect(right = size.width * progress) { this@drawWithContent.drawContent() }
        },
    ) {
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
                    when (val proxy = viewProxyResolver?.proxyInlineLink(
                        MarkdownLinkProxyContext(segment.destination, segment.literal),
                    )) {
                        MarkdownProxyResult.Skip -> return@forEach
                        is MarkdownProxyResult.Replace -> {
                            CompactInlineProxy(proxy, textLineHeight)
                            return@forEach
                        }
                        MarkdownProxyResult.Original, null -> Unit
                    }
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
                is ImageInlineSegment -> {
                    when (val proxy = viewProxyResolver?.proxyInlineImage(
                        MarkdownImageProxyContext(segment.image, proxyScope, segmentIndex),
                    )) {
                        MarkdownProxyResult.Skip -> Unit
                        is MarkdownProxyResult.Replace -> CompactInlineProxy(proxy, textLineHeight)
                        MarkdownProxyResult.Original, null -> InlineImage(
                            segment = segment,
                            events = events,
                            segmentIndex = segmentIndex,
                            textFontSize = textFontSize,
                        )
                    }
                }
            }
        }
    }
}

/** A compact flow layout whose children share the first text baseline on each visual row. */
@Composable
private fun BaselineFlowRow(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(modifier = modifier, content = content) { measurables, constraints ->
        val childConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val placeables = measurables.map { it.measure(childConstraints) }
        val maxWidth = constraints.maxWidth
        val rows = mutableListOf<MutableList<Int>>()
        var currentRow = mutableListOf<Int>()
        var currentWidth = 0
        placeables.forEachIndexed { index, placeable ->
            val wraps = currentRow.isNotEmpty() && maxWidth != Int.MAX_VALUE && currentWidth + placeable.width > maxWidth
            if (wraps) {
                rows += currentRow
                currentRow = mutableListOf()
                currentWidth = 0
            }
            currentRow += index
            currentWidth += placeable.width
        }
        if (currentRow.isNotEmpty()) rows += currentRow

        data class RowMetrics(val baseline: Int, val height: Int, val width: Int)
        val metrics = rows.map { row ->
            val baseline = row.maxOfOrNull { index ->
                placeables[index][FirstBaseline].takeUnless { it == AlignmentLine.Unspecified }
                    ?: placeables[index].height / 2
            } ?: 0
            val belowBaseline = row.maxOfOrNull { index ->
                val childBaseline = placeables[index][FirstBaseline].takeUnless { it == AlignmentLine.Unspecified }
                    ?: placeables[index].height / 2
                placeables[index].height - childBaseline
            } ?: 0
            RowMetrics(
                baseline = baseline,
                height = baseline + belowBaseline,
                width = row.sumOf { placeables[it].width },
            )
        }
        val layoutWidth = (metrics.maxOfOrNull { it.width } ?: 0)
            .coerceIn(constraints.minWidth, constraints.maxWidth)
        val layoutHeight = metrics.sumOf { it.height }
            .coerceIn(constraints.minHeight, constraints.maxHeight)
        val alignmentLines: Map<AlignmentLine, Int> = metrics.firstOrNull()
            ?.let { mapOf<AlignmentLine, Int>(FirstBaseline to it.baseline) }
            .orEmpty()
        layout(
            width = layoutWidth,
            height = layoutHeight,
            alignmentLines = alignmentLines,
        ) {
            var y = 0
            rows.forEachIndexed { rowIndex, row ->
                var x = 0
                val rowMetrics = metrics[rowIndex]
                row.forEach { index ->
                    val placeable = placeables[index]
                    val childBaseline = placeable[FirstBaseline].takeUnless { it == AlignmentLine.Unspecified }
                        ?: placeable.height / 2
                    placeable.placeRelative(x, y + rowMetrics.baseline - childBaseline)
                    x += placeable.width
                }
                y += rowMetrics.height
            }
        }
    }
}

@Composable
private fun CompactInlineProxy(proxy: MarkdownProxyResult.Replace, lineHeight: TextUnit) {
    if (!proxy.compactInline) {
        proxy.content()
        return
    }
    Box(
        modifier = Modifier.height(lineHeight.value.dp),
        contentAlignment = Alignment.Center,
    ) {
        proxy.content()
    }
}

@Composable
private fun InlineImage(
    segment: ImageInlineSegment,
    events: MarkdownEventCallback,
    segmentIndex: Int,
    textFontSize: TextUnit,
) {
    val painter = rememberAsyncImagePainter(segment.image.destination)
    val intrinsic = painter.intrinsicSize
    val hasSpecifiedSize = intrinsic != Size.Unspecified
    val intrinsicWidth = if (hasSpecifiedSize) intrinsic.width else 0f
    val intrinsicHeight = if (hasSpecifiedSize) intrinsic.height else 0f
    val ratio = if (
        hasSpecifiedSize && intrinsicWidth.isFinite() && intrinsicHeight.isFinite() &&
        intrinsicWidth > 0f && intrinsicHeight > 0f
    ) {
        intrinsicWidth / intrinsicHeight
    } else {
        1f
    }
    BaselineInlineImage(
        painter = painter,
        ratio = ratio,
        fontSize = textFontSize,
        contentDescription = segment.image.description,
        modifier = Modifier
            .markdownExposureTarget(
                key = "image:$segmentIndex:${segment.image.destination}",
                type = MarkdownEventKeys.SourceImage,
                data = mapOf("url" to segment.image.destination, "description" to segment.image.description),
            )
            .clickable { events.onImageClicked(segment.image.destination, segment.image.description) },
    )
}

@Composable
private fun BaselineInlineImage(
    painter: androidx.compose.ui.graphics.painter.Painter,
    ratio: Float,
    fontSize: TextUnit,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val inlineKey = "markdown-inline-image"
    val inlineText = remember {
        buildAnnotatedString {
            appendInlineContent(inlineKey, "\uFFFC")
        }
    }
    val safeRatio = ratio
        .takeIf { it.isFinite() && it > 0f }
        ?.coerceAtMost(MaxInlineImageRatio)
        ?: 1f
    val inlineContent = mapOf(
        inlineKey to InlineTextContent(
            placeholder = Placeholder(
                width = safeRatio.em,
                height = 1.em,
                placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter,
            ),
        ) {
            Image(
                painter = painter,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
            )
        },
    )
    BasicText(
        text = inlineText,
        modifier = modifier,
        style = TextStyle(fontSize = fontSize),
        inlineContent = inlineContent,
    )
}

private const val MaxInlineImageRatio = 8f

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
            literal = linkTextPlain(source, node),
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
        -> {
            val raw = node.raw(source)
            val annotated = regexAnnotatedText(raw, styles)
            out += if (annotated.spanStyles.isEmpty()) TextInlineSegment(raw) else StyledTextInlineSegment(annotated)
        }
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

private fun linkTextPlain(source: String, node: ASTNode): String {
    if (node.type == MarkdownElementTypes.AUTOLINK) return node.raw(source).trim('<', '>')
    return node.descendants()
        .firstOrNull { it.type == MarkdownElementTypes.LINK_TEXT }
        ?.let { inlineTextPlain(source, it) }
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
        -> append(regexAnnotatedText(node.raw(source), styles))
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

private data class RegexStyleMatch(
    val start: Int,
    val endExclusive: Int,
    val rule: RegexRuleGroup,
)

/** Applies CTMarkdown-style regex colors/underlines to ordinary text spans. */
private fun regexAnnotatedText(text: String, styles: MarkdownStyles): AnnotatedString {
    if (text.isEmpty() || styles.regexText.ruleGroups.isEmpty()) return AnnotatedString(text)
    val matches = buildList {
        styles.regexText.ruleGroups.forEach { rule ->
            rule.patterns.forEach { pattern ->
                runCatching { Regex(pattern) }.getOrNull()?.findAll(text)?.forEach { match ->
                    add(RegexStyleMatch(match.range.first, match.range.last + 1, rule))
                }
            }
        }
    }.sortedWith(compareBy<RegexStyleMatch> { it.start }.thenByDescending { it.endExclusive - it.start })
    if (matches.isEmpty()) return AnnotatedString(text)

    return buildAnnotatedString {
        var cursor = 0
        matches.forEach { match ->
            if (match.start < cursor) return@forEach
            append(text.substring(cursor, match.start))
            withStyle(
                SpanStyle(
                    color = match.rule.color,
                    textDecoration = if (match.rule.underline) TextDecoration.Underline else TextDecoration.None,
                ),
            ) {
                append(text.substring(match.start, match.endExclusive))
            }
            cursor = match.endExclusive
        }
        append(text.substring(cursor))
    }
}
