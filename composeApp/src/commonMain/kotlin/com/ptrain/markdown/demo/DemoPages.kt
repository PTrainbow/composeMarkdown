package com.ptrain.markdown.demo

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ptrain.markdown.commonmark.BlockQuoteStyle
import com.ptrain.markdown.commonmark.BulletStyle
import com.ptrain.markdown.commonmark.CodeStyle
import com.ptrain.markdown.commonmark.HorizonRuleStyle
import com.ptrain.markdown.commonmark.ImageStyle
import com.ptrain.markdown.commonmark.LinkStyle
import com.ptrain.markdown.commonmark.MarkdownStyles
import com.ptrain.markdown.commonmark.OrderStyle
import com.ptrain.markdown.commonmark.ParagraphStyle
import com.ptrain.markdown.commonmark.Shape
import com.ptrain.markdown.commonmark.ShapeType
import com.ptrain.markdown.commonmark.TableCellStyle
import com.ptrain.markdown.commonmark.TableStyle
import com.ptrain.markdown.commonmark.TitleStyle
import com.ptrain.markdown.commonmark.UnderlineStyle

internal data class DemoPage(
    val title: String,
    val description: String,
    val markdown: String,
    val styles: MarkdownStyles = MarkdownStyles(),
    val styleNotes: List<String> = emptyList(),
    val styleEditor: DemoStyleEditor = DemoStyleEditor.None,
    val showPlaybackControls: Boolean = false,
)

internal enum class DemoStyleEditor {
    None,
    Paragraph,
    Headings,
    HorizontalRule,
    Inline,
    Images,
    Tables,
    Lists,
    BlockQuote,
    CodeBlock,
}

private val sampleStyles = MarkdownStyles(
    paragraph = ParagraphStyle(
        fontSize = 15.sp,
        fontColor = Color(0xFF333333),
        lineHeight = 24.sp,
        paragraphSpacing = 10.dp,
    ),
    link = LinkStyle(
        fontColor = Color(0xFF146B65),
        underline = false,
    ),
    code = CodeStyle(
        inlineBackgroundRadius = 6.dp,
        codeBackgroundRadius = 12.dp,
    ),
    image = ImageStyle(
        cornerRadius = 10.dp,
        borderWidth = 1.dp,
        borderColor = Color(0xFFE0E0E0),
        longImageHeight = 180.dp,
    ),
    underline = UnderlineStyle(
        color = Color(0x661677FF),
        height = 5.dp,
    ),
)

internal val demoPages = listOf(
    DemoPage(
        title = "Markdown Sample",
        description = "完整样例，验证直接渲染、动画渲染、append 渲染和自定义节点混排。",
        markdown = sampleMarkdown,
        styles = sampleStyles,
        styleNotes = listOf(
            "使用接近默认的 MarkdownStyles，覆盖多 block 混排。",
            "包含 table、image、blockquote、list、code 和 custom view。",
        ),
        showPlaybackControls = true,
    ),
    DemoPage(
        title = "Paragraph",
        description = "验证段落字号、颜色、行高和段落间距。",
        markdown = """
            Paragraph one uses a visibly customized color, line height, and spacing.

            Paragraph two should not stick to the previous paragraph.

            Paragraph three verifies the same paragraph style after multiple blocks.
        """.trimIndent(),
        styles = sampleStyles.copy(
            paragraph = sampleStyles.paragraph.copy(
                fontSize = 18.sp,
                fontColor = Color(0xFF263238),
                lineHeight = 30.sp,
                paragraphSpacing = 18.dp,
            ),
        ),
        styleNotes = listOf(
            "paragraph.fontSize = 18.sp",
            "paragraph.fontColor = #263238",
            "paragraph.lineHeight = 30.sp",
            "paragraph.paragraphSpacing = 18.dp",
        ),
        styleEditor = DemoStyleEditor.Paragraph,
    ),
    DemoPage(
        title = "Headings",
        description = "验证 H1-H6 的 titleStyles、字号缩放、颜色和 spacing。",
        markdown = """
            # Heading level 1
            Paragraph below H1.

            ## Heading level 2
            Paragraph below H2.

            ### Heading level 3
            #### Heading level 4
            ##### Heading level 5
            ###### Heading level 6
        """.trimIndent(),
        styles = sampleStyles.copy(
            titleStyles = listOf(
                TitleStyle(fontSize = 30.sp, fontColor = Color(0xFF0B57D0), paragraphSpacing = 18.dp),
                TitleStyle(fontSize = 25.sp, fontColor = Color(0xFF146B65), paragraphSpacing = 16.dp),
                TitleStyle(fontSize = 22.sp, fontColor = Color(0xFF8E24AA), paragraphSpacing = 14.dp),
                TitleStyle(fontSize = 19.sp, fontColor = Color(0xFF5D4037), paragraphSpacing = 12.dp),
                TitleStyle(fontSize = 17.sp, fontColor = Color(0xFF455A64), paragraphSpacing = 10.dp),
                TitleStyle(fontSize = 15.sp, fontColor = Color(0xFF616161), paragraphSpacing = 8.dp),
            ),
        ),
        styleNotes = listOf(
            "titleStyles[0..5].fontSize 分别配置。",
            "titleStyles[0..5].fontColor 分别配置。",
            "titleStyles[*].paragraphSpacing 用于验证标题后间距。",
        ),
        styleEditor = DemoStyleEditor.Headings,
    ),
    DemoPage(
        title = "Horizontal Rule",
        description = "验证分割线高度、颜色、前后 spacing。",
        markdown = """
            Text before the horizontal rule.

            ---

            Text after the horizontal rule.
        """.trimIndent(),
        styles = sampleStyles.copy(
            horizonRule = HorizonRuleStyle(
                height = 3.dp,
                color = Color(0xFFB24E35),
                paragraphSpacing = 20.dp,
                paragraphSpacingBefore = 12.dp,
            ),
        ),
        styleNotes = listOf(
            "horizonRule.height = 3.dp",
            "horizonRule.color = #B24E35",
            "horizonRule.paragraphSpacingBefore/paragraphSpacing 验证前后空隙。",
        ),
        styleEditor = DemoStyleEditor.HorizontalRule,
    ),
    DemoPage(
        title = "Inline Text",
        description = "验证 bold、italic、strike、link、inline code 和 inline image。",
        markdown = """
            Inline styles: **bold**, *italic*, ***bold italic***, ~~strike~~, `inline code`, [styled link](https://www.example.com), and inline image ![doc](https://img.icons8.com/fluency/18/document.png).

            `inline code radius and padding` should have a rounded background.
        """.trimIndent(),
        styles = sampleStyles.copy(
            link = LinkStyle(
                fontColor = Color(0xFF0B57D0),
                underline = true,
                bold = true,
            ),
            code = sampleStyles.code.copy(
                inlineFontColor = Color(0xFF8E24AA),
                inlineBackgroundColor = Color(0xFFE8DEF8),
                inlineBackgroundRadius = 8.dp,
                inlinePaddingHorizontal = 6.dp,
                inlinePaddingVertical = 2.dp,
            ),
        ),
        styleNotes = listOf(
            "link.fontColor/underline/bold 验证链接样式。",
            "code.inlineBackgroundRadius = 8.dp 验证 inline code 圆角。",
            "inline image 走 image.inlineImageKey 相关路径。",
        ),
        styleEditor = DemoStyleEditor.Inline,
    ),
    DemoPage(
        title = "Images",
        description = "验证 block image 的圆角、边框、背景、等比缩放。",
        markdown = """
            ![wide image](https://gw.alipayobjects.com/zos/bmw-prod/4c49eb9a-88c1-4bd2-afa3-d3054331e983/kvgaht9k_w849_h375.png)

            ![second image](https://gw.alipayobjects.com/zos/bmw-prod/79ea98f0-303b-4816-ba27-5638a04ca353/kvgahl7g_w849_h375.png)
        """.trimIndent(),
        styles = sampleStyles.copy(
            image = ImageStyle(
                cornerRadius = 18.dp,
                borderWidth = 2.dp,
                borderColor = Color(0xFF146B65),
                backgroundColor = Color(0xFFE9EEEC),
                placeholderColor = Color(0xFFF5F6F8),
                longImageHeight = 170.dp,
            ),
        ),
        styleNotes = listOf(
            "image.cornerRadius = 18.dp",
            "image.borderWidth = 2.dp / borderColor = #146B65",
            "image.longImageHeight = 170.dp",
        ),
        styleEditor = DemoStyleEditor.Images,
    ),
    DemoPage(
        title = "Tables",
        description = "验证 table header/body、边框、圆角、cell inline code、cell image 和 custom view。",
        markdown = """
            | Header A | Header B | Header C |
            |---|---|---|
            | normal cell | `inline code` | **bold** |
            | inline image ![doc](https://img.icons8.com/fluency/18/document.png) | <custom-button action="table">Table Button</custom-button> | long content long content long content |
            | block image | ![table image](https://gw.alipayobjects.com/zos/bmw-prod/4c49eb9a-88c1-4bd2-afa3-d3054331e983/kvgaht9k_w849_h375.png) | end |
        """.trimIndent(),
        styles = sampleStyles.copy(
            table = TableStyle(
                header = TableCellStyle(
                    backgroundColor = Color(0xFFE0F2F1),
                    fontSize = 14.sp,
                    fontColor = Color(0xFF004D40),
                ),
                body = TableCellStyle(
                    backgroundColor = Color.White,
                    fontSize = 13.sp,
                    fontColor = Color(0xFF263238),
                ),
                borderColor = Color(0xFF146B65),
                borderWidth = 1.dp,
                tableBlockRadius = 10.dp,
                cellTopBottomPadding = 10.dp,
                cellLeftRightPadding = 12.dp,
                minRowHeight = 44.dp,
            ),
            image = sampleStyles.image.copy(
                cornerRadius = 12.dp,
                borderWidth = 1.dp,
                borderColor = Color(0xFFB24E35),
                longImageHeight = 120.dp,
            ),
        ),
        styleNotes = listOf(
            "table.header/body 分别配置背景色、字号、文字颜色。",
            "table.borderColor/borderWidth/tableBlockRadius 验证表格线和外层圆角。",
            "cell 内 image 复用 ImageBlock 的 image style。",
        ),
        styleEditor = DemoStyleEditor.Tables,
    ),
    DemoPage(
        title = "Lists",
        description = "验证无序列表、有序列表、任务列表、嵌套表格和嵌套 custom view。",
        markdown = """
            - level 0 item one
            - level 0 item two
                - level 1 item with `inline code`
                - nested table:

                    | Nested A | Nested B |
                    |---|---|
                    | cell | <custom-button action="nested">Nested Button</custom-button> |

            - [ ] task unchecked
            - [x] task checked

            1. ordered one
            2. ordered two
        """.trimIndent(),
        styles = sampleStyles.copy(
            baseBullet = BulletStyle(
                shape = Shape(type = ShapeType.Circle, size = 7.dp, color = Color(0xFFB24E35)),
                leadingSpacing = 12.dp,
                itemSpacing = 8.dp,
            ),
            baseOrder = OrderStyle(
                fontColor = Color(0xFF0B57D0),
                leadingSpacing = 12.dp,
                bold = true,
                itemSpacing = 8.dp,
            ),
        ),
        styleNotes = listOf(
            "baseBullet.shape.color/size 验证 bullet 标记。",
            "baseOrder.fontColor 验证 ordered marker。",
            "baseBullet/baseOrder.itemSpacing 验证 list item 间距。",
        ),
        styleEditor = DemoStyleEditor.Lists,
    ),
    DemoPage(
        title = "Block Quote",
        description = "验证引用背景、竖线宽度、颜色、圆角、嵌套引用和内部 inline code。",
        markdown = """
            > Quote level one with **bold** and `inline code`.
            >
            > > Quote level two with nested content.
            >
            > Back to quote level one.
        """.trimIndent(),
        styles = sampleStyles.copy(
            blockQuote = BlockQuoteStyle(
                lineWidth = 6.dp,
                lineColor = Color(0xFFB24E35),
                lineCornerRadius = 3.dp,
                lineMargin = 16.dp,
                bottomMargin = 10.dp,
                fontSize = 16.sp,
                fontColor = Color(0xFF455A64),
                backgroundColor = Color(0xFFFFF3E0),
            ),
        ),
        styleNotes = listOf(
            "blockQuote.lineWidth/lineColor 验证引用竖线。",
            "blockQuote.backgroundColor 验证引用背景。",
            "blockQuote.lineMargin/bottomMargin 验证内部对齐和底部间距。",
        ),
        styleEditor = DemoStyleEditor.BlockQuote,
    ),
    DemoPage(
        title = "Code Block",
        description = "验证代码块标题栏、边框、背景、圆角和多语言高亮。",
        markdown = """
            ```kotlin
            data class User(val name: String)

            fun hello(user: User) {
                println("Hello, ${'$'}{user.name}")
            }
            ```

            ```python
            def hello(name):
                print(f"Hello, {name}")
            ```
        """.trimIndent(),
        styles = sampleStyles.copy(
            code = CodeStyle(
                codeFontColor = Color(0xFF263238),
                codeFontSize = 14.sp,
                codeBackgroundColor = Color(0xFFF7F9FB),
                codeBackgroundRadius = 14.dp,
                titleFontColor = Color(0xFF004D40),
                titleBackgroundColor = Color(0xFFE0F2F1),
                borderColor = Color(0xFF80CBC4),
                borderWidth = 1.dp,
                showTitle = true,
                syntaxKeywordColor = Color(0xFF0B57D0),
                syntaxStringColor = Color(0xFF188038),
                syntaxCommentColor = Color(0xFF8A8A8A),
                syntaxFunctionColor = Color(0xFF8E24AA),
            ),
        ),
        styleNotes = listOf(
            "code.codeBackgroundRadius/borderWidth 验证代码块外观。",
            "code.showTitle/titleBackgroundColor 验证标题栏。",
            "syntax*Color 验证 commonMain 高亮颜色。",
        ),
        styleEditor = DemoStyleEditor.CodeBlock,
    ),
    DemoPage(
        title = "Custom View",
        description = "验证顶层 custom-card/custom-button 注册和点击回调。",
        markdown = """
            <custom-card title="Demo Custom Card">
            I am a custom view. Tap this card to test custom click callback.
            </custom-card>

            <custom-button action="demo">Custom Button</custom-button>
        """.trimIndent(),
        styles = sampleStyles,
        styleNotes = listOf(
            "custom-card/custom-button 在 composeApp 注册。",
            "渲染链路由 commonmark registry hook AST block。",
            "点击事件写入系统 log。",
        ),
    ),
)
