package com.ptrain.markdown.commonmark.render.block

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ptrain.markdown.commonmark.MarkdownStyles

@Composable
internal fun HorizontalRuleBlock(styles: MarkdownStyles) {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = styles.horizonRule.paragraphSpacingBefore),
        thickness = styles.horizonRule.height,
        color = styles.horizonRule.color,
    )
}
