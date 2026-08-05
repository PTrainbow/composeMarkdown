package com.ptrain.markdown.demo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ptrain.markdown.commonmark.CodeStyle
import com.ptrain.markdown.commonmark.ImageStyle
import com.ptrain.markdown.commonmark.MarkdownStyles
import com.ptrain.markdown.commonmark.TableCellStyle
import com.ptrain.markdown.commonmark.TableStyle

@Composable
internal fun MarkdownStyleEditorPanel(
    editor: DemoStyleEditor,
    notes: List<String>,
    styles: MarkdownStyles,
    onStylesChange: (MarkdownStyles) -> Unit,
    onRefreshStyles: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (editor == DemoStyleEditor.None && notes.isEmpty()) {
        return
    }
    var expanded by remember(editor) { mutableStateOf(false) }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "MarkdownStyles",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Text(
                    text = if (expanded) "收起" else "展开",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (expanded) {
                HorizontalDivider(
                    modifier = Modifier.padding(top = 8.dp, bottom = 8.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        notes.forEach { note ->
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (notes.isNotEmpty() && editor != DemoStyleEditor.None) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))
                        }
                        when (editor) {
                            DemoStyleEditor.Paragraph -> ParagraphControls(styles, onStylesChange)
                            DemoStyleEditor.Headings -> HeadingControls(styles, onStylesChange)
                            DemoStyleEditor.HorizontalRule -> HorizontalRuleControls(styles, onStylesChange)
                            DemoStyleEditor.Inline -> InlineControls(styles, onStylesChange)
                            DemoStyleEditor.Images -> ImageControls(styles, onStylesChange)
                            DemoStyleEditor.Tables -> TableControls(styles, onStylesChange)
                            DemoStyleEditor.Lists -> ListControls(styles, onStylesChange)
                            DemoStyleEditor.BlockQuote -> BlockQuoteControls(styles, onStylesChange)
                            DemoStyleEditor.CodeBlock -> CodeBlockControls(styles, onStylesChange)
                            DemoStyleEditor.None -> Unit
                        }
                        if (editor != DemoStyleEditor.None) {
                            OutlinedButton(onClick = onRefreshStyles) {
                                Text("Refresh Styles（不重播）")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ParagraphControls(styles: MarkdownStyles, onStylesChange: (MarkdownStyles) -> Unit) {
    StyleSlider(
        label = "Font size",
        value = styles.paragraph.fontSize.value,
        range = 12f..24f,
        suffix = "sp",
        onValueChange = { onStylesChange(styles.copy(paragraph = styles.paragraph.copy(fontSize = it.sp))) },
    )
    StyleSlider(
        label = "Line height",
        value = styles.paragraph.lineHeight.value,
        range = 18f..36f,
        suffix = "sp",
        onValueChange = { onStylesChange(styles.copy(paragraph = styles.paragraph.copy(lineHeight = it.sp))) },
    )
    StyleSlider(
        label = "Paragraph spacing",
        value = styles.paragraph.paragraphSpacing.value,
        range = 0f..28f,
        suffix = "dp",
        onValueChange = { onStylesChange(styles.copy(paragraph = styles.paragraph.copy(paragraphSpacing = it.dp))) },
    )
    ColorChoice(
        label = "Text color",
        selected = styles.paragraph.fontColor,
        choices = listOf(Color(0xFF333333), Color(0xFF0B57D0), Color(0xFFB24E35)),
        onSelected = { onStylesChange(styles.copy(paragraph = styles.paragraph.copy(fontColor = it))) },
    )
}

@Composable
private fun HeadingControls(styles: MarkdownStyles, onStylesChange: (MarkdownStyles) -> Unit) {
    val h1 = styles.titleStyle(1)
    StyleSlider(
        label = "H1 font size",
        value = h1.fontSize?.value ?: 30f,
        range = 22f..38f,
        suffix = "sp",
        onValueChange = { value ->
            onStylesChange(styles.copy(titleStyles = styles.titleStyles.replaceAt(0, h1.copy(fontSize = value.sp))))
        },
    )
    StyleSlider(
        label = "H1 spacing",
        value = h1.paragraphSpacing.value,
        range = 0f..28f,
        suffix = "dp",
        onValueChange = { value ->
            onStylesChange(styles.copy(titleStyles = styles.titleStyles.replaceAt(0, h1.copy(paragraphSpacing = value.dp))))
        },
    )
    ColorChoice(
        label = "H1 color",
        selected = h1.fontColor ?: styles.paragraph.fontColor,
        choices = listOf(Color(0xFF0B57D0), Color(0xFF146B65), Color(0xFFB24E35)),
        onSelected = { color ->
            onStylesChange(styles.copy(titleStyles = styles.titleStyles.replaceAt(0, h1.copy(fontColor = color))))
        },
    )
}

@Composable
private fun HorizontalRuleControls(styles: MarkdownStyles, onStylesChange: (MarkdownStyles) -> Unit) {
    StyleSlider(
        label = "Rule height",
        value = styles.horizonRule.height.value,
        range = 0.5f..6f,
        suffix = "dp",
        onValueChange = { onStylesChange(styles.copy(horizonRule = styles.horizonRule.copy(height = it.dp))) },
    )
    StyleSlider(
        label = "Rule spacing",
        value = styles.horizonRule.paragraphSpacing.value,
        range = 0f..32f,
        suffix = "dp",
        onValueChange = { onStylesChange(styles.copy(horizonRule = styles.horizonRule.copy(paragraphSpacing = it.dp))) },
    )
    ColorChoice(
        label = "Rule color",
        selected = styles.horizonRule.color,
        choices = listOf(Color(0xFFE2E5F3), Color(0xFF146B65), Color(0xFFB24E35)),
        onSelected = { onStylesChange(styles.copy(horizonRule = styles.horizonRule.copy(color = it))) },
    )
}

@Composable
private fun InlineControls(styles: MarkdownStyles, onStylesChange: (MarkdownStyles) -> Unit) {
    StyleSwitch(
        label = "Link underline",
        checked = styles.link.underline,
        onCheckedChange = { onStylesChange(styles.copy(link = styles.link.copy(underline = it))) },
    )
    StyleSwitch(
        label = "Link bold",
        checked = styles.link.bold,
        onCheckedChange = { onStylesChange(styles.copy(link = styles.link.copy(bold = it))) },
    )
    StyleSlider(
        label = "Inline code radius",
        value = styles.code.inlineBackgroundRadius.value,
        range = 0f..14f,
        suffix = "dp",
        onValueChange = { onStylesChange(styles.copy(code = styles.code.copy(inlineBackgroundRadius = it.dp))) },
    )
    ColorChoice(
        label = "Link color",
        selected = styles.link.fontColor,
        choices = listOf(Color(0xFF0B57D0), Color(0xFF146B65), Color(0xFF8E24AA)),
        onSelected = { onStylesChange(styles.copy(link = styles.link.copy(fontColor = it))) },
    )
}

@Composable
private fun ImageControls(styles: MarkdownStyles, onStylesChange: (MarkdownStyles) -> Unit) {
    StyleSlider(
        label = "Corner radius",
        value = styles.image.cornerRadius.value,
        range = 0f..28f,
        suffix = "dp",
        onValueChange = { onStylesChange(styles.copy(image = styles.image.copy(cornerRadius = it.dp))) },
    )
    StyleSlider(
        label = "Border width",
        value = styles.image.borderWidth.value,
        range = 0f..5f,
        suffix = "dp",
        onValueChange = { onStylesChange(styles.copy(image = styles.image.copy(borderWidth = it.dp))) },
    )
    StyleSlider(
        label = "Image height",
        value = styles.image.longImageHeight.value,
        range = 100f..260f,
        suffix = "dp",
        onValueChange = { onStylesChange(styles.copy(image = styles.image.copy(longImageHeight = it.dp))) },
    )
}

@Composable
private fun TableControls(styles: MarkdownStyles, onStylesChange: (MarkdownStyles) -> Unit) {
    StyleSlider(
        label = "Border width",
        value = styles.table.borderWidth.value,
        range = 0f..4f,
        suffix = "dp",
        onValueChange = { onStylesChange(styles.copy(table = styles.table.copy(borderWidth = it.dp))) },
    )
    StyleSlider(
        label = "Cell padding",
        value = styles.table.cellTopBottomPadding.value,
        range = 2f..20f,
        suffix = "dp",
        onValueChange = {
            onStylesChange(styles.copy(table = styles.table.copy(cellTopBottomPadding = it.dp)))
        },
    )
    StyleSlider(
        label = "Table radius",
        value = styles.table.tableBlockRadius.value,
        range = 0f..22f,
        suffix = "dp",
        onValueChange = { onStylesChange(styles.copy(table = styles.table.copy(tableBlockRadius = it.dp))) },
    )
    ColorChoice(
        label = "Header color",
        selected = styles.table.header.backgroundColor,
        choices = listOf(Color(0xFFE0F2F1), Color(0xFFFFF3E0), Color(0xFFE8DEF8)),
        onSelected = {
            onStylesChange(
                styles.copy(
                    table = styles.table.copy(header = styles.table.header.copy(backgroundColor = it)),
                ),
            )
        },
    )
}

@Composable
private fun ListControls(styles: MarkdownStyles, onStylesChange: (MarkdownStyles) -> Unit) {
    StyleSlider(
        label = "Bullet size",
        value = styles.baseBullet.shape.size.value,
        range = 3f..14f,
        suffix = "dp",
        onValueChange = {
            onStylesChange(styles.copy(baseBullet = styles.baseBullet.copy(shape = styles.baseBullet.shape.copy(size = it.dp))))
        },
    )
    StyleSlider(
        label = "Marker spacing",
        value = styles.baseBullet.leadingSpacing.value,
        range = 2f..24f,
        suffix = "dp",
        onValueChange = { onStylesChange(styles.copy(baseBullet = styles.baseBullet.copy(leadingSpacing = it.dp))) },
    )
    StyleSlider(
        label = "Item spacing",
        value = styles.baseBullet.itemSpacing?.value ?: 0f,
        range = 0f..18f,
        suffix = "dp",
        onValueChange = { onStylesChange(styles.copy(baseBullet = styles.baseBullet.copy(itemSpacing = it.dp))) },
    )
}

@Composable
private fun BlockQuoteControls(styles: MarkdownStyles, onStylesChange: (MarkdownStyles) -> Unit) {
    StyleSlider(
        label = "Line width",
        value = styles.blockQuote.lineWidth.value,
        range = 1f..10f,
        suffix = "dp",
        onValueChange = { onStylesChange(styles.copy(blockQuote = styles.blockQuote.copy(lineWidth = it.dp))) },
    )
    StyleSlider(
        label = "Line margin",
        value = styles.blockQuote.lineMargin.value,
        range = 4f..28f,
        suffix = "dp",
        onValueChange = { onStylesChange(styles.copy(blockQuote = styles.blockQuote.copy(lineMargin = it.dp))) },
    )
    ColorChoice(
        label = "Line color",
        selected = styles.blockQuote.lineColor,
        choices = listOf(Color(0xFFD8DEDB), Color(0xFF146B65), Color(0xFFB24E35)),
        onSelected = { onStylesChange(styles.copy(blockQuote = styles.blockQuote.copy(lineColor = it))) },
    )
}

@Composable
private fun CodeBlockControls(styles: MarkdownStyles, onStylesChange: (MarkdownStyles) -> Unit) {
    StyleSwitch(
        label = "Show title",
        checked = styles.code.showTitle,
        onCheckedChange = { onStylesChange(styles.copy(code = styles.code.copy(showTitle = it))) },
    )
    StyleSlider(
        label = "Code radius",
        value = styles.code.codeBackgroundRadius.value,
        range = 0f..24f,
        suffix = "dp",
        onValueChange = { onStylesChange(styles.copy(code = styles.code.copy(codeBackgroundRadius = it.dp))) },
    )
    StyleSlider(
        label = "Border width",
        value = styles.code.borderWidth.value,
        range = 0f..4f,
        suffix = "dp",
        onValueChange = { onStylesChange(styles.copy(code = styles.code.copy(borderWidth = it.dp))) },
    )
}

@Composable
private fun StyleSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    suffix: String,
    onValueChange: (Float) -> Unit,
) {
    Column {
        Text(
            text = "$label: ${value.formatOneDecimal()}$suffix",
            style = MaterialTheme.typography.bodySmall,
        )
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
        )
    }
}

@Composable
private fun StyleSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodySmall)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ColorChoice(
    label: String,
    selected: Color,
    choices: List<Color>,
    onSelected: (Color) -> Unit,
) {
    Column {
        Text(text = label, style = MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            choices.forEachIndexed { index, color ->
                FilterChip(
                    selected = selected == color,
                    onClick = { onSelected(color) },
                    label = { Text("C${index + 1}") },
                )
            }
        }
    }
}

private fun List<com.ptrain.markdown.commonmark.TitleStyle>.replaceAt(
    index: Int,
    value: com.ptrain.markdown.commonmark.TitleStyle,
): List<com.ptrain.markdown.commonmark.TitleStyle> {
    return mapIndexed { itemIndex, item -> if (itemIndex == index) value else item }
}

private fun Float.formatOneDecimal(): String {
    val rounded = (this * 10).toInt() / 10f
    return if (rounded % 1f == 0f) rounded.toInt().toString() else rounded.toString()
}
