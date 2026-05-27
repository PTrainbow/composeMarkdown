package com.ptrain.markdown.commonmark.render.block

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import com.ptrain.markdown.commonmark.MarkdownStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import com.ptrain.markdown.commonmark.CodeSyntaxToken
import com.ptrain.markdown.commonmark.CodeSyntaxTokenType
import com.ptrain.markdown.commonmark.CodeSyntaxTokenizer

internal object CodeSyntaxHighlighter {
    fun highlight(code: String, language: String?, styles: MarkdownStyles): AnnotatedString
    {
        if (code.isEmpty()) return AnnotatedString("")
        val tokens = CodeSyntaxTokenizer.tokenize(code, language)
        return buildAnnotatedString {
            tokens.forEach { token ->
                val style = token.style(styles)
                if (style == null) {
                    append(token.text)
                } else {
                    withStyle(style) {
                        append(token.text)
                    }
                }
            }
        }
    }
}

private fun CodeSyntaxToken.style(styles: MarkdownStyles): SpanStyle? {
    return when (type) {
        CodeSyntaxTokenType.Keyword -> SpanStyle(color = styles.code.syntaxKeywordColor, fontWeight = FontWeight.SemiBold)
        CodeSyntaxTokenType.String -> SpanStyle(color = styles.code.syntaxStringColor)
        CodeSyntaxTokenType.Number -> SpanStyle(color = styles.code.syntaxNumberColor)
        CodeSyntaxTokenType.Comment -> SpanStyle(color = styles.code.syntaxCommentColor, fontStyle = FontStyle.Italic)
        CodeSyntaxTokenType.Function -> SpanStyle(color = styles.code.syntaxFunctionColor)
        CodeSyntaxTokenType.Punctuation -> SpanStyle(color = styles.code.syntaxPunctuationColor)
        CodeSyntaxTokenType.Plain -> null
    }
}
