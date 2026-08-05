package com.ptrain.markdown.commonmark

import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertIs
import com.ptrain.markdown.commonmark.render.MarkdownAnimationMode
import com.ptrain.markdown.commonmark.render.MarkdownAnimationSpec
import com.ptrain.markdown.commonmark.render.markdownAnimationDurations
import com.ptrain.markdown.commonmark.render.markdownAnimationEntries
import com.ptrain.markdown.commonmark.render.MarkdownSpacing
import com.ptrain.markdown.commonmark.render.MarkdownSpacingMode
import androidx.compose.ui.unit.dp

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

    @Test
    fun parsesColonFenceAsStructuredCustomBlock() {
        val document = CommonMarkParser().parse(
            """
            Before

            :::tips title="Read this" collapsible
            Body with **Markdown**.
            :::

            After
            """.trimIndent(),
        )

        val custom = assertIs<MarkdownCustomBlockNode>(
            document.root.children.first { it.type == MarkdownCustomElementType },
        )
        assertEquals("tips", custom.name)
        assertEquals(mapOf("title" to "Read this", "collapsible" to "true"), custom.attributes)
        assertEquals("Body with **Markdown**.\n", custom.content(document.source))
        assertTrue(document.root.children.first().startOffset < custom.startOffset)
        assertTrue(document.root.children.last().startOffset > custom.startOffset)
    }

    @Test
    fun leavesUnclosedColonFenceAsCommonMarkText() {
        val document = CommonMarkParser().parse(":::tips\nStill typing")

        assertTrue(document.root.children.none { it.type == MarkdownCustomElementType })
        assertTrue(document.root.children.any { it.type == MarkdownElementTypes.PARAGRAPH })
    }

    @Test
    fun preservesAdjacentMarkdownAroundCustomBlock() {
        val document = CommonMarkParser().parse("Before\n:::tips\nBody\n:::\nAfter")

        assertEquals(3, document.root.children.filterNot { it.isStructuralMarkdownToken() }.size)
        assertEquals("Before", document.root.children.first().raw(document.source).trim())
        assertEquals("After", document.root.children.last().raw(document.source))
    }

    @Test
    fun typewriterDurationsShareOneBatchBudget() {
        val document = CommonMarkParser().parse("First paragraph\n\nSecond paragraph with more characters")
        val entries = markdownAnimationEntries(document.root.children)
        val durations = markdownAnimationDurations(
            entries,
            MarkdownAnimationSpec(
                mode = MarkdownAnimationMode.Typewriter,
                durationMillis = 100,
                intervalMillis = 25,
                chunkSize = 1,
            ),
        )

        assertEquals(entries.size, durations.size)
        assertTrue(durations.values.sum() <= 100)
        assertTrue(durations.values.all { it > 0 })
    }

    @Test
    fun eachBlockOwnsItsBeforeAndAfterSpacing() {
        val document = CommonMarkParser().parse("# Heading\n\nParagraph")
        val blocks = document.root.children.filterNot { it.isStructuralMarkdownToken() }
        val styles = MarkdownStyles(
            paragraph = ParagraphStyle(paragraphSpacingBefore = 3.dp, paragraphSpacing = 5.dp),
            titleStyles = listOf(TitleStyle(paragraphSpacingBefore = 7.dp, paragraphSpacing = 11.dp)),
        )

        assertEquals(7.dp, MarkdownSpacing.before(blocks[0], styles, MarkdownSpacingMode.Normal))
        assertEquals(11.dp, MarkdownSpacing.after(blocks[0], styles, MarkdownSpacingMode.Normal))
        assertEquals(3.dp, MarkdownSpacing.before(blocks[1], styles, MarkdownSpacingMode.Normal))
        assertEquals(5.dp, MarkdownSpacing.after(blocks[1], styles, MarkdownSpacingMode.Normal))
    }

    @Test
    fun listLevelValuesReuseTheLastConfiguredValue() {
        val style = BulletStyle(
            leadings = listOf(2.dp, 8.dp),
            leadingSpacings = listOf(4.dp, 6.dp),
            itemSpacings = listOf(10.dp, 3.dp),
        )

        assertEquals(8.dp, style.leadingAtLevel(5))
        assertEquals(6.dp, style.leadingSpacingAtLevel(5))
        assertEquals(3.dp, style.itemSpacingAtLevel(5))
    }

}
