package com.ptrain.markdown.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
internal fun MarkdownInputPanel(
    title: String,
    markdown: String,
    onMarkdownChange: (String) -> Unit,
    onDirectRender: () -> Unit,
    onAnimatedRender: () -> Unit,
    onAppend: () -> Unit,
    showPlaybackControls: Boolean,
    modifier: Modifier = Modifier,
) {
    val textScrollState = rememberScrollState()
    androidx.compose.foundation.layout.Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "KMP",
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp))
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp, max = 96.dp),
        ) {
            OutlinedTextField(
                value = markdown,
                onValueChange = onMarkdownChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(textScrollState),
                label = { Text("Markdown") },
                textStyle = MaterialTheme.typography.bodyMedium,
                minLines = 2,
                maxLines = 3,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(onClick = onDirectRender) {
                Text("直接渲染")
            }
            if (showPlaybackControls) {
                OutlinedButton(onClick = onAnimatedRender) {
                    Text("动画渲染")
                }
                OutlinedButton(onClick = onAppend) {
                    Text("Append")
                }
            }
        }
    }
}
