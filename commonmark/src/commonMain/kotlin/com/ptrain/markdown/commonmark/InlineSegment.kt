package com.ptrain.markdown.commonmark

import androidx.compose.ui.text.AnnotatedString
import com.ptrain.markdown.commonmark.render.model.MarkdownImage

sealed interface InlineSegment

data class TextInlineSegment(val text: String) : InlineSegment

data class StyledTextInlineSegment(val text: AnnotatedString) : InlineSegment

data class LinkInlineSegment(
    val text: AnnotatedString,
    val destination: String,
    val literal: String,
) : InlineSegment

data class CodeInlineSegment(val text: String) : InlineSegment

data class ImageInlineSegment(val image: MarkdownImage) : InlineSegment
