package com.ptrain.markdown.commonmark

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class MarkdownStyles(
    val paragraph: ParagraphStyle = ParagraphStyle(),
    val horizonRule: HorizonRuleStyle = HorizonRuleStyle(),
    val link: LinkStyle = LinkStyle(),
    val table: TableStyle = TableStyle(),
    val titleStyles: List<TitleStyle> = listOf(
        TitleStyle(fontScale = 1.3f),
        TitleStyle(fontScale = 1.2f),
        TitleStyle(fontScale = 1.1f),
        TitleStyle(),
        TitleStyle(),
        TitleStyle(),
    ),
    val orderStyles: Map<Int, OrderStyle> = emptyMap(),
    val baseOrder: OrderStyle = OrderStyle(),
    val bulletStyles: Map<Int, BulletStyle> = emptyMap(),
    val baseBullet: BulletStyle = BulletStyle(),
    val footnote: FootnoteStyle = FootnoteStyle(),
    val blockQuote: BlockQuoteStyle = BlockQuoteStyle(),
    val code: CodeStyle = CodeStyle(),
    val underline: UnderlineStyle = UnderlineStyle(),
    val image: ImageStyle = ImageStyle(),
    val regexText: RegexTextStyle = RegexTextStyle(),
    val customBlockSpacing: BlockSpacing = BlockSpacing(),
) {
    fun titleStyle(level: Int): TitleStyle = titleStyles.getOrNull(level - 1) ?: TitleStyle()
    fun orderStyle(level: Int): OrderStyle = orderStyles[level] ?: baseOrder
    fun bulletStyle(level: Int): BulletStyle = bulletStyles[level] ?: baseBullet
}

data class BlockSpacing(
    val before: Dp = 0.dp,
    val after: Dp = 10.dp,
)

data class ParagraphStyle(
    val fontSize: TextUnit = 15.sp,
    val fontColor: Color = Color(0xFF333333),
    val lineHeight: TextUnit = 24.sp,
    val paragraphSpacing: Dp = 10.dp,
    val paragraphSpacingBefore: Dp = 0.dp,
    val selectionHighlightColor: Color = Color(0x663264FF),
    val pressedHighlightColor: Color = Color.Transparent,
    val selectionHandleColor: Color = Color(0xFF3264FF),
    val magnifierStyle: MagnifierStyle = MagnifierStyle(),
    val menuStyle: MenuStyle = MenuStyle(),
)

data class TitleStyle(
    val icon: String? = null,
    val fontScale: Float = 1f,
    val fontSize: TextUnit? = null,
    val fontColor: Color? = null,
    val paragraphSpacing: Dp = 10.dp,
    val paragraphSpacingBefore: Dp = 4.dp,
    val fontFamily: FontFamily? = null,
    val bold: Boolean = true,
)

data class HorizonRuleStyle(
    val height: Dp = 0.5.dp,
    val color: Color = Color(0xFFE2E5F3),
    val paragraphSpacing: Dp = 16.dp,
    val paragraphSpacingBefore: Dp = 6.dp,
)

data class LinkStyle(
    val fontColor: Color = Color(0xFF146B65),
    val space: Dp = 0.dp,
    val icon: String? = null,
    val underline: Boolean = false,
    val bold: Boolean = false,
    val underlineStyle: UnderlineStyle? = null,
)

data class TableStyle(
    val title: TableCellStyle = TableCellStyle(
        backgroundColor = Color(0xFFEDEFF3),
        fontSize = 15.sp,
        fontColor = Color(0xFF999999),
    ),
    val header: TableCellStyle = TableCellStyle(
        backgroundColor = Color(0xFFF6F7F9),
        fontSize = 13.sp,
        fontColor = Color(0xFF333333),
    ),
    val body: TableCellStyle = TableCellStyle(
        backgroundColor = Color.White,
        fontSize = 13.sp,
        fontColor = Color(0xFF333333),
    ),
    val cellTopBottomPadding: Dp = 6.dp,
    val cellLeftRightPadding: Dp = 12.dp,
    val columnDefaultMaxWidth: Dp = 300.dp,
    val columnFirstMaxWidth: Dp? = null,
    val drawBorder: Boolean = true,
    val borderColor: Color = Color(0xFFDEDEDE),
    val borderWidth: Dp = 0.5.dp,
    val tableBlockRadius: Dp = 12.dp,
    val showScrollbar: Boolean = false,
    val scrollbarColor: Color? = null,
    val minRowHeight: Dp = 0.dp,
    val maxRowHeight: Dp = 0.dp,
    val minColumnWidth: Dp = 0.dp,
    val maxColumnWidth: Dp = 300.dp,
    val stretchColumnWidth: Dp = 180.dp,
    val titleBackgroundRadius: Dp = 12.dp,
    val titleBarHeight: Dp = 40.dp,
    val showTitle: Boolean = false,
    val stickyHeader: Boolean = false,
    val stickyHeaderBackgroundColor: Color = Color.Transparent,
    val paragraphSpacing: Dp = 10.dp,
    val paragraphSpacingBefore: Dp = 0.dp,
)

data class TableCellStyle(
    val backgroundColor: Color,
    val fontSize: TextUnit,
    val fontColor: Color,
)

data class OrderStyle(
    val fontColor: Color = Color.Unspecified,
    val fontSize: TextUnit? = null,
    val shape: Shape? = null,
    val leading: Dp = 1.dp,
    val leadingSpacing: Dp = 5.dp,
    val bold: Boolean = true,
    val itemSpacing: Dp? = null,
    val leadings: List<Dp> = emptyList(),
    val leadingSpacings: List<Dp> = emptyList(),
    val itemSpacings: List<Dp> = emptyList(),
    val paragraphSpacing: Dp = 10.dp,
    val paragraphSpacingBefore: Dp = 0.dp,
) {
    fun leadingAtLevel(level: Int): Dp = leadings.atLevel(level) ?: leading
    fun leadingSpacingAtLevel(level: Int): Dp = leadingSpacings.atLevel(level) ?: leadingSpacing
    fun itemSpacingAtLevel(level: Int): Dp? = itemSpacings.atLevel(level) ?: itemSpacing
}

data class BulletStyle(
    val shape: Shape = Shape(
        type = ShapeType.Circle,
        size = 5.dp,
        color = Color(0xFF333333),
    ),
    val leadingSpacing: Dp = 8.dp,
    val leading: Dp = 1.dp,
    val itemSpacing: Dp? = null,
    val leadings: List<Dp> = emptyList(),
    val leadingSpacings: List<Dp> = emptyList(),
    val itemSpacings: List<Dp> = emptyList(),
    val paragraphSpacing: Dp = 10.dp,
    val paragraphSpacingBefore: Dp = 0.dp,
) {
    fun leadingAtLevel(level: Int): Dp = leadings.atLevel(level) ?: leading
    fun leadingSpacingAtLevel(level: Int): Dp = leadingSpacings.atLevel(level) ?: leadingSpacing
    fun itemSpacingAtLevel(level: Int): Dp? = itemSpacings.atLevel(level) ?: itemSpacing
}

data class Shape(
    val type: ShapeType = ShapeType.Circle,
    val size: Dp = 15.dp,
    val color: Color = Color.Unspecified,
    val icon: String? = null,
    val radius: Dp = 0.dp,
    val lineWidth: Dp = 1.dp,
)

enum class ShapeType {
    Circle,
    Rect,
    Icon,
    Ring,
    RectOutline,
}

data class FootnoteStyle(
    val fontColor: Color = Color(0xFF999999),
    val backgroundColor: Color = Color(0xFFEDEFF3),
    val bold: Boolean = true,
    val size: TextUnit = 16.sp,
    val fontSize: TextUnit = 10.sp,
)

data class BlockQuoteStyle(
    val lineWidth: Dp = 4.dp,
    val lineColor: Color = Color(0xFFD8DEDB),
    val lineCornerRadius: Dp = 2.dp,
    val lineMargin: Dp = 20.dp,
    val bottomMargin: Dp = 8.dp,
    val leftMargin: Dp = 0.dp,
    val fontSize: TextUnit? = null,
    val fontColor: Color = Color(0xFF666666),
    val backgroundColor: Color = Color(0xFFF1F5F3),
    val paragraphSpacingBefore: Dp = 0.dp,
    val paragraphSpacing: Dp? = null,
)

data class CodeStyle(
    val inlineFontColor: Color = Color(0xFF333333),
    val inlineFontSize: TextUnit = 15.sp,
    val inlineBackgroundColor: Color = Color(0x1E1F3B63),
    val inlineBackgroundRadius: Dp = 4.dp,
    val inlinePaddingVertical: Dp = 1.5.dp,
    val inlinePaddingHorizontal: Dp = 4.dp,
    val codeFontColor: Color = Color(0xFF333333),
    val codeFontSize: TextUnit = 13.sp,
    val codeBackgroundColor: Color = Color.White,
    val codeBackgroundRadius: Dp = 12.dp,
    val titleFontColor: Color = Color(0xFF999999),
    val titleBackgroundColor: Color = Color(0xFFEDEFF3),
    val titleFontSize: TextUnit = 13.sp,
    val borderColor: Color = Color(0xFFDEDEDE),
    val borderWidth: Dp = 0.5.dp,
    val lightIcon: Boolean = true,
    val drawBorder: Boolean = true,
    val codeTypeface: FontFamily = FontFamily.Monospace,
    val blockLeading: Dp = 8.dp,
    val showTitle: Boolean = true,
    val paragraphSpacingBefore: Dp = 0.dp,
    val paragraphSpacing: Dp? = null,
    val syntaxKeywordColor: Color = Color(0xFF0B57D0),
    val syntaxStringColor: Color = Color(0xFF188038),
    val syntaxNumberColor: Color = Color(0xFFB26A00),
    val syntaxCommentColor: Color = Color(0xFF8A8A8A),
    val syntaxFunctionColor: Color = Color(0xFF7B1FA2),
    val syntaxPunctuationColor: Color = Color(0xFF5F6368),
)

data class UnderlineStyle(
    val height: Dp = 6.dp,
    val color: Color = Color(0x7A1677FF),
    val offset: Dp = 0.dp,
)

data class ImageStyle(
    val cornerRadius: Dp = 8.dp,
    val borderWidth: Dp = 0.dp,
    val borderColor: Color = Color.Transparent,
    val backgroundColor: Color = Color.Transparent,
    val placeholderColor: Color = Color(0xFFF5F6F8),
    val longImageHeight: Dp = 200.dp,
    val failureImage: String? = null,
    val failureImageScaleType: FailureImageScaleType = FailureImageScaleType.CenterCrop,
    val inlineImageKey: String = "inlineImage",
    val paragraphSpacing: Dp = 10.dp,
    val paragraphSpacingBefore: Dp = 0.dp,
)

private fun List<Dp>.atLevel(level: Int): Dp? {
    if (isEmpty()) return null
    return get(level.coerceIn(0, lastIndex))
}

enum class FailureImageScaleType {
    CenterCrop,
    Center,
    CenterInside,
}

data class RegexTextStyle(
    val ruleGroups: List<RegexRuleGroup> = emptyList(),
    val ignoredSpanClasses: List<String> = emptyList(),
    val ignoredCustomTags: List<String> = emptyList(),
    val ignoreInLink: Boolean = true,
    val ignoreInImage: Boolean = true,
)

data class RegexRuleGroup(
    val id: String = "",
    val patterns: List<String> = emptyList(),
    val color: Color = Color.Unspecified,
    val clickable: Boolean = false,
    val underline: Boolean = false,
    val underlineStyle: UnderlineStyle? = null,
    val tagData: Map<String, String> = emptyMap(),
)

data class MagnifierStyle(
    val borderColor: Color = Color(0xFF3264FF),
    val borderWidth: Dp = 1.dp,
    val cornerRadius: Dp = 8.dp,
)

data class MenuStyle(
    val backgroundColor: Color = Color.White,
    val textColor: Color = Color(0xFF333333),
    val cornerRadius: Dp = 8.dp,
)

/** CTMarkdown-compatible default palette without any platform resource dependency. */
fun defaultMarkdownStyles(isDarkMode: Boolean = false): MarkdownStyles {
    if (!isDarkMode) return MarkdownStyles()
    val paragraph = Color(0xFFE0E0E0)
    val secondary = Color(0xFFB0B0B0)
    return MarkdownStyles(
        paragraph = ParagraphStyle(
            fontColor = paragraph,
            selectionHighlightColor = Color(0x665BA3F5),
            selectionHandleColor = Color(0xFF5BA3F5),
            menuStyle = MenuStyle(backgroundColor = Color(0xFF2D2D36), textColor = paragraph),
        ),
        horizonRule = HorizonRuleStyle(color = Color(0xFF3D3D4A)),
        link = LinkStyle(fontColor = Color(0xFF5BA3F5)),
        table = TableStyle(
            title = TableCellStyle(Color(0xFF2D2D36), 15.sp, secondary),
            header = TableCellStyle(Color(0xFF252530), 13.sp, secondary),
            body = TableCellStyle(Color(0xFF1E1E24), 13.sp, paragraph),
            borderColor = Color(0xFF4D4D5C),
        ),
        titleStyles = MarkdownStyles().titleStyles.map { it.copy(fontColor = paragraph) },
        baseOrder = OrderStyle(fontColor = Color(0xFFB0B8C8)),
        baseBullet = BulletStyle(shape = Shape(size = 5.dp, color = Color(0xFFB0B8C8))),
        footnote = FootnoteStyle(
            fontColor = secondary,
            backgroundColor = Color(0x1E3D5A8C),
        ),
        blockQuote = BlockQuoteStyle(
            lineColor = Color(0xFF4D4D5C),
            fontColor = secondary,
            backgroundColor = Color(0xFF252530),
        ),
        code = CodeStyle(
            inlineFontColor = Color(0xFF6BB3FF),
            inlineBackgroundColor = Color(0x2E2D3A5C),
            codeFontColor = paragraph,
            codeBackgroundColor = Color(0xFF252530),
            titleFontColor = secondary,
            titleBackgroundColor = Color(0xFF2D2D36),
            borderColor = Color(0xFF4D4D5C),
            syntaxKeywordColor = Color(0xFF82AAFF),
            syntaxStringColor = Color(0xFFC3E88D),
            syntaxNumberColor = Color(0xFFF78C6C),
            syntaxCommentColor = Color(0xFF7F848E),
            syntaxFunctionColor = Color(0xFFC792EA),
            syntaxPunctuationColor = Color(0xFFB0B0B0),
        ),
        underline = UnderlineStyle(color = Color(0x7A5BA3F5)),
        image = ImageStyle(
            placeholderColor = Color(0xFF3A3A44),
            backgroundColor = Color(0xFF252530),
        ),
    )
}
