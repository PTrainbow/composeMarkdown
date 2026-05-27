package com.ptrain.markdown.commonmark

import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CommonMarkParserTest {
    @Test
    fun delegatesDocumentParsingToCommonMarkAst() {
        val document = CommonMarkParser().parse(
            """
            # Welcome

            This is **shared** Markdown.

            - Android
            - iOS
            """.trimIndent(),
        )

        assertTrue(document.root.children.isNotEmpty())
        assertTrue(document.root.children.any { it.type.toString().contains("ATX") })
        assertTrue(document.root.children.any { it.type.toString().contains("UNORDERED_LIST") })
    }

    @Test
    fun parsesHorizontalRuleAndImageAstNodes() {
        val document = CommonMarkParser().parse(
            """
            ---

            ![图片描述](https://commonmark.org/help/images/favicon.png)
            """.trimIndent(),
        )

        val horizontalRule = document.root.children.firstOrNull {
            it.type == MarkdownTokenTypes.HORIZONTAL_RULE
        }
        val paragraph = document.root.children.firstOrNull {
            it.type == MarkdownElementTypes.PARAGRAPH
        }

        assertEquals("---", horizontalRule?.let { document.source.substring(it.startOffset, it.endOffset) })
        assertTrue(paragraph?.children?.any { it.type == MarkdownElementTypes.IMAGE } == true)
    }

}
