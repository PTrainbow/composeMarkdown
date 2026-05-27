package com.ptrain.markdown.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ptrain.markdown.commonmark.MarkdownAstBlockContext
import com.ptrain.markdown.commonmark.MarkdownAstBlockRenderer

internal object CustomCardAstRenderer : MarkdownAstBlockRenderer {
    @Composable
    override fun render(context: MarkdownAstBlockContext): Boolean {
        val raw = context.raw.trim()
        if (!raw.startsWith("<custom-card")) {
            return false
        }
        val title = raw.extractAttribute("title").ifEmpty { "Custom View" }
        val body = raw
            .substringAfter(">", missingDelimiterValue = "")
            .substringBeforeLast("</", missingDelimiterValue = "")
            .trim()
            .ifEmpty { "I am a custom view." }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { context.notifyCustomViewClicked("custom-card", mapOf("title" to title), body) },
            color = Color(0xFFF6FBF8),
            shape = RoundedCornerShape(8.dp),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "CUSTOM",
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = context.styles.paragraph.fontColor,
                )
            }
        }
        return true
    }
}

internal object CustomButtonAstRenderer : MarkdownAstBlockRenderer {
    @Composable
    override fun render(context: MarkdownAstBlockContext): Boolean {
        val raw = context.raw.trim()
        if (!raw.startsWith("<custom-button")) {
            return false
        }
        val label = raw
            .substringAfter(">", missingDelimiterValue = "")
            .substringBeforeLast("</", missingDelimiterValue = "")
            .trim()
            .ifEmpty { "Open" }
        OutlinedButton(onClick = { context.notifyCustomViewClicked("custom-button", emptyMap(), label) }) {
            Text(label)
        }
        return true
    }
}

private fun String.extractAttribute(name: String): String {
    val marker = "$name=\""
    return substringAfter(marker, missingDelimiterValue = "")
        .substringBefore("\"", missingDelimiterValue = "")
        .trim()
}
