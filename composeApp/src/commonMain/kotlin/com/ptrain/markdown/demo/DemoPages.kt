package com.ptrain.markdown.demo

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ptrain.markdown.commonmark.BulletStyle
import com.ptrain.markdown.commonmark.FailureImageScaleType
import com.ptrain.markdown.commonmark.HorizonRuleStyle
import com.ptrain.markdown.commonmark.ImageStyle
import com.ptrain.markdown.commonmark.LinkStyle
import com.ptrain.markdown.commonmark.MagnifierStyle
import com.ptrain.markdown.commonmark.MarkdownStyles
import com.ptrain.markdown.commonmark.OrderStyle
import com.ptrain.markdown.commonmark.ParagraphStyle
import com.ptrain.markdown.commonmark.RegexRuleGroup
import com.ptrain.markdown.commonmark.RegexTextStyle
import com.ptrain.markdown.commonmark.Shape
import com.ptrain.markdown.commonmark.ShapeType
import com.ptrain.markdown.commonmark.TableCellStyle
import com.ptrain.markdown.commonmark.TableStyle
import com.ptrain.markdown.commonmark.TitleStyle
import com.ptrain.markdown.commonmark.UnderlineStyle
import com.ptrain.markdown.commonmark.defaultMarkdownStyles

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

private val ctBaseStyles = MarkdownStyles()

internal val demoPages = listOf(
    DemoPage(
        title = "Markdown Sample",
        description = "最基础的完整 Markdown 样例，覆盖标题、正文、inline、列表、引用、图片、表格、代码和自定义 block。",
        markdown = sampleMarkdown,
        styles = ctBaseStyles,
        styleNotes = listOf("基础能力总览", "支持直接展示、从头动画和 append printing"),
        showPlaybackControls = true,
    ),
    DemoPage(
        title = "TitleStyle (标题样式)",
        description = "控制 Markdown 标题（h1-h6）的字体比例、颜色、间距等视觉表现。",
        markdown = "# 主标题 H1\n## 二级标题 H2\n### 三级标题 H3\n#### 四级标题 H4",
        styles = ctBaseStyles.copy(
            titleStyles = listOf(
                TitleStyle(fontScale = 1.55f),
                TitleStyle(fontScale = 1.35f),
                TitleStyle(fontScale = 1.20f),
                TitleStyle(), TitleStyle(), TitleStyle(),
            ),
        ),
        styleNotes = listOf("h1_scale = 1.55", "h2_scale = 1.35", "h3_scale = 1.20"),
        styleEditor = DemoStyleEditor.Headings,
    ),
    DemoPage(
        title = "ParagraphStyle (段落样式)",
        description = "控制正文段落的字号、颜色、行高、段间距和反馈色；同时验证段内 inline image 的 compact 策略。",
        markdown = """
            # Paragraph Color Head
            这是第一段正文，用来观察字号、行高和段间距。

            段内图片：文字前 ![doc-icon](https://img.icons8.com/fluency/18/document.png) 文字后。

            这是第二段正文，点击或长按可以观察段落反馈。
        """.trimIndent(),
        styles = ctBaseStyles.copy(
            paragraph = ParagraphStyle(
                fontSize = 16.sp,
                lineHeight = 30.sp,
                paragraphSpacing = 18.dp,
                fontColor = Color(0xFF1F2937),
                pressedHighlightColor = Color(0x143264FF),
                selectionHighlightColor = Color(0x663264FF),
                selectionHandleColor = Color(0xFF3264FF),
                magnifierStyle = MagnifierStyle(borderColor = Color(0xFF3264FF), borderWidth = 4.dp),
            ),
        ),
        styleNotes = listOf("font_size = 16sp", "line_height = 30sp", "paragraph_spacing = 18dp"),
        styleEditor = DemoStyleEditor.Paragraph,
    ),
    DemoPage(
        title = "TableStyle (表格样式)",
        description = "与 CTMarkdown 相同的列宽、字面 \\n、对齐、富文本和 cell 内代理组件用例。",
        markdown = """
            # Table Font Color Head
            ## Width Rule 1: Natural Width Stretches With Cap
            短内容表格会把低于 `stretchColumnWidth` 的列补到 `150dp`，不会强制铺满整行；剩余空间保留在右侧。

            | A |
            | :--- |
            | 60 |
            | short |

            ## Table 5: `\n` Is Literal In Cell
            表格内不做任何换行转义；cell 里写 `\n` 就是字面两个字符：反斜杠 + 字母 n。

            | case | value |
            | :--- | :--- |
            | literal slash-n | before\nafter |
            | normal text | hello world |

            ## Table 8: Custom Content In Cell
            Compose 版不使用 HTML；cell 内的自定义 inline 内容由 ViewProxy 替换。

            | case | cell |
            | :--- | :--- |
            | 按钮 | [打开详情](action://detail) |

            ## Table 6: Alignment Demo
            | 左对齐1 | 居中1 | 右对齐1 | 左对齐2 | 居中2 | 右对齐2 |
            | :--- | :---: | ---: | :--- | :---: | ---: |
            | Shanghai | Center Text | 12345 | Alpha | Mid-A | 98765 |
            | Beijing | 中间内容 | 678sssssss90 | Beta | Mid-B | 543ssssss21 |

            ## Table 7: Rich Content Demo
            | 类型 | 富文本 | 链接 | 图片 |
            | :--- | :--- | :--- | :---: |
            | 强调 | **Bold** + *Italic* + ~~Del~~ + regexh1 test | [官网](https://www.example.com) | ![inlineImage](https://picsum.photos/20/20) |
            | 混排 | `code` + **strong** | [文档](https://developer.android.com) | ![pic](https://picsum.photos/120/80) |
        """.trimIndent(),
        styles = ctBaseStyles.copy(
            table = TableStyle(
                header = TableCellStyle(Color(0xFFE8F3FF), 13.sp, Color(0xFF0F172A)),
                body = TableCellStyle(Color.White, 13.sp, Color(0xFF1E293B)),
                borderColor = Color(0xFF93C5FD),
                borderWidth = 1.dp,
                minColumnWidth = 96.dp,
                stretchColumnWidth = 150.dp,
                cellLeftRightPadding = 12.dp,
                cellTopBottomPadding = 6.dp,
                showScrollbar = true,
                scrollbarColor = Color(0xFF3B82F6),
                showTitle = false,
                stickyHeader = true,
            ),
        ),
        styleNotes = listOf("minColumnWidth = 96dp", "stretchColumnWidth = 150dp", "cell padding = 12dp × 6dp"),
        styleEditor = DemoStyleEditor.Tables,
    ),
    DemoPage(
        title = "LinkStyle (链接样式)",
        description = "控制链接文本颜色、是否下划线、是否加粗和文本间距。",
        markdown = "# Link Font Color Head\n查看 [官网首页](https://www.example.com) 获取更多信息。",
        styles = ctBaseStyles.copy(
            link = LinkStyle(fontColor = Color(0xFF0EA5E9), underline = true, bold = true, space = 6.dp),
        ),
        styleNotes = listOf("color = #0EA5E9", "underline = true", "bold = true", "space = 6dp"),
        styleEditor = DemoStyleEditor.Inline,
    ),
    DemoPage(
        title = "ListStyle (列表样式)",
        description = "与 CTMarkdown 相同的三级有序/无序嵌套，以及表格、图片和自定义 block 富内容。",
        markdown = """
            # 列表样式验证

            ## 有序列表（三级嵌套）

            不同文本文本文本文本文本文本文本文本文本文本

            1. 一级：需求评审
               1. 二级：产品需求文档
                  1. 三级：普通文本段落
                  2. 三级：含表格

                     | 模块 | 负责人 | 状态 |
                     | :--- | :--- | :--- |
                     | 登录 | Alice | 完成 |
                     | 支付 | Bob | 进行中 |

                  3. 三级：含图片

                     ![架构图](https://picsum.photos/200/120)

                  4. 三级：含自定义 Block（见本页下方等价 :::button）
               2. 二级：技术方案
            2. 一级：开发实现
            3. 一级：测试验证

            :::button label="提交按钮" action="submit"
            :::

            ## 无序列表（三级嵌套）

            - 一级事项 A
              - 二级事项 A.1
                - 三级：普通文本
                - 三级：含表格

                  | 指标 | 值 |
                  | :--- | :--- |
                  | QPS | 1200 |
                  | P99 | 45ms |

                - 三级：含图片

                  ![示意图](https://picsum.photos/180/100)

                - 三级：含自定义 Block（见本页下方等价 :::button）
              - 二级事项 A.2
            - 一级事项 B
            - 一级事项 C

            :::button label="查看详情" action="detail"
            :::
        """.trimIndent(),
        styles = ctBaseStyles.copy(
            baseOrder = OrderStyle(
                fontColor = Color(0xFF7C3AED), fontSize = 15.sp, leading = 16.dp,
                leadingSpacing = 10.dp, bold = true,
            ),
            baseBullet = BulletStyle(
                leading = 10.dp, leadingSpacing = 10.dp,
                shape = Shape(type = ShapeType.Ring, size = 7.dp, lineWidth = 1.dp, color = Color(0xFFF97316)),
            ),
        ),
        styleNotes = listOf("order marker = #7C3AED / 15sp", "bullet = orange 7dp ring", "marker 与首行基线对齐"),
        styleEditor = DemoStyleEditor.Lists,
    ),
    DemoPage(
        title = "BlockQuoteStyle (引用样式)",
        description = "验证引用块嵌套以及引用内的富内容（列表、表格、图片、自定义 block）。",
        markdown = """
            # 引用样式验证

            ## 单层引用

            > 这是一段普通引用文本。

            ## 嵌套引用

            > 外层引用
            >
            > > 二级嵌套引用
            > >
            > > > 三级嵌套引用：最深层文本

            ## 引用内含列表

            > 引用段落
            >
            > 1. 有序项一
            > 2. 有序项二
            >
            > - 无序项 A
            > - 无序项 B

            ## 引用内含表格

            > 下面是引用中的表格：
            >
            > | 城市 | 温度 |
            > | :--- | :--- |
            > | 上海 | 28°C |
            > | 北京 | 32°C |

            ## 引用内含图片

            > ![引用内图片](https://picsum.photos/200/100)

            ## 引用内含自定义 Block

            :::button label="引用内按钮" action="quote-action"
            :::
        """.trimIndent(),
        styles = ctBaseStyles,
        styleNotes = listOf("CTMarkdown 此页使用默认 BlockQuoteStyle，重点验证嵌套结构。"),
        styleEditor = DemoStyleEditor.BlockQuote,
    ),
    DemoPage(
        title = "HorizonRuleStyle (分割线样式)",
        description = "控制分割线粗细、颜色和分割线前后段落间距。",
        markdown = "# Horizon Rule Color Head\n分割线上文\n\n---\n\n分割线下文",
        styles = ctBaseStyles.copy(
            horizonRule = HorizonRuleStyle(
                height = 2.dp, color = Color(0xFFFB7185), paragraphSpacing = 14.dp, paragraphSpacingBefore = 10.dp,
            ),
        ),
        styleNotes = listOf("height = 2dp", "color = #FB7185", "spacingBefore = 10dp / spacingAfter = 14dp"),
        styleEditor = DemoStyleEditor.HorizontalRule,
    ),
    DemoPage(
        title = "ImageStyle (图片样式)",
        description = "与 CTMarkdown 相同的普通图、宽图、长图、inline 图和表格图片组合。",
        markdown = """
            # Image Color Head
            ### Block 图（普通/宽图/长图）
            ![普通图](https://picsum.photos/220/160)

            ![宽图](https://picsum.photos/420/120)

            ![长图](https://picsum.photos/120/420)

            ### Inline 图
            这是一段带 inline 图的文本 ![inlineImage](https://picsum.photos/20/20) 文本继续。

            ### 表格中 inline 图 + 宽图/长图
            | case | preview | note |
            | --- | --- | --- |
            | inline 图 | 文本前 ![inlineImage](https://picsum.photos/20/20) 文本后 | inline in cell |
            | 宽图 | ![TableWide](https://picsum.photos/320/90) | wide in cell |
            | 长图 | ![TableLong](https://picsum.photos/90/320) | long in cell |
        """.trimIndent(),
        styles = ctBaseStyles.copy(
            image = ImageStyle(
                cornerRadius = 12.dp, borderWidth = 2.dp, borderColor = Color(0xFF0EA5E9),
                placeholderColor = Color(0xFFE0F2FE), backgroundColor = Color.White,
                longImageHeight = 220.dp, failureImageScaleType = FailureImageScaleType.Center,
            ),
        ),
        styleNotes = listOf("corner = 12dp", "border = 2dp #0EA5E9", "longImageHeight = 220dp"),
        styleEditor = DemoStyleEditor.Images,
    ),
    DemoPage(
        title = "ViewProxy (渲染代理)",
        description = "验证普通位置、子节点位置和表格内部的 block image、inline image、inline link 替换。",
        markdown = """
            # ViewProxy 验证

            ## 1. 普通位置替换 inline/block

            普通段落 inline image：前 ![vp-inline](vp://inline/normal-image) 后；inline link：前 [](vp://link/normal-empty-link) 后；带文本 link：[should be replaced](vp://link/normal-text-link)。

            ![vp-block](vp://block/normal-card "normal block")

            ## 2. 子节点位置替换 inline/block

            - 列表项 inline image：![inlineImage](vp://inline/list-image)，inline link：[](vp://link/list-link)
            - 列表项 block image：

              ![vp-block](vp://block/list-card "list block")

            > 引用 inline image：![inlineImage](vp://inline/quote-image)，inline link：[](vp://link/quote-link)
            >
            > ![vp-block](vp://block/quote-card "quote block")

            ## 3. 表格内部内容替换 inline/block

            | case | inline content | block-like content |
            | --- | --- | --- |
            | image | before ![vp-inline](vp://inline/table-image) after | ![vp-block](vp://block/table-image-card) |
            | link | before [](vp://link/table-empty-link) after | [text link](vp://link/table-text-link) |
        """.trimIndent(),
        styles = ctBaseStyles.copy(
            table = ctBaseStyles.table.copy(
                minColumnWidth = 120.dp, cellLeftRightPadding = 12.dp, cellTopBottomPadding = 10.dp, showTitle = true,
            ),
        ),
        styleNotes = listOf("vp://block -> Compose block", "vp://inline -> Compose inline", "vp://link -> Compose inline"),
    ),
    DemoPage(
        title = "RegexTextStyle (正则匹配样式)",
        description = "通过正则规则对命中文本增加颜色、下划线、点击行为与业务标记。",
        markdown = "# Regex Color Head\n今日推荐：SKU-12345，状态 HOT。\n普通文本不会被正则样式影响。",
        styles = ctBaseStyles.copy(
            regexText = RegexTextStyle(
                ruleGroups = listOf(
                    RegexRuleGroup(
                        id = "rule1", patterns = listOf("SKU-\\d+"), color = Color(0xFFDC2626), clickable = true,
                        underline = true, underlineStyle = UnderlineStyle(3.dp, Color(0xFFDC2626), 4.dp),
                    ),
                    RegexRuleGroup(
                        id = "rule2", patterns = listOf("HOT"), color = Color(0xFFD97706),
                        underline = true, underlineStyle = UnderlineStyle(3.dp, Color(0xFFD97706), 4.dp),
                    ),
                ),
            ),
        ),
        styleNotes = listOf("SKU-\\d+ = #DC2626", "HOT = #D97706", "两组规则都带 underline"),
    ),
    DemoPage(
        title = "CustomBlock (:::button)",
        description = "CTMarkdown CustomView 页的非 HTML 等价实现：结构化属性、block 内容和多级列表前后续渲染。",
        markdown = """
            # CustomBlock 验证

            ## 多级列表中的 Block CustomBlock（两个按钮位于不同层级语义）

            1. 一级列表：提交操作
               1. 二级列表：取消操作
            2. 一级列表：普通文本收尾，确认列表后续内容正常渲染。

            :::button label="level 1 block button" id="btn_list_level_1" action="submit" style="primary"
            :::

            :::button label="level 2 block button" id="btn_list_level_2" action="cancel" style="secondary" data-track="home.cancel"
            :::

            Inline 自定义内容不再借助 HTML；inline 替换统一使用 ViewProxy，block 扩展统一使用 `:::` fence。
        """.trimIndent(),
        styles = ctBaseStyles,
        styleNotes = listOf("不解析 HTML", ":::button attributes 结构化透传", "block spacing 由 customBlockSpacing 管理"),
    ),
    DemoPage(
        title = "Dark Default Styles",
        description = "Compose 扩展：验证 CTMarkdown defaultStyles 对应的暗色 palette。",
        markdown = sampleMarkdown,
        styles = defaultMarkdownStyles(isDarkMode = true),
    ),
    DemoPage(
        title = "Refresh Styles",
        description = "Compose 扩展：更新 styles 即刷新当前 blocks，不重新解析，也不重置动画会话。",
        markdown = "# Live style refresh\n\n先渲染，再修改字号、行高、颜色或间距并点击 **Refresh Styles（不重播）**。",
        styles = ctBaseStyles,
        styleEditor = DemoStyleEditor.Paragraph,
        showPlaybackControls = true,
    ),
    DemoPage(
        title = "Animation / Append",
        description = "Compose 扩展：同一 start 入口通过 renderMode 区分直接展示、从头动画和 append printing。",
        markdown = sampleMarkdown,
        styles = ctBaseStyles,
        showPlaybackControls = true,
    ),
)
