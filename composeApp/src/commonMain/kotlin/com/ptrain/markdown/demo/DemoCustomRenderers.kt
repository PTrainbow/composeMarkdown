package com.ptrain.markdown.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ptrain.markdown.commonmark.MarkdownCustomBlockContext
import com.ptrain.markdown.commonmark.MarkdownCustomBlockRenderer
import com.ptrain.markdown.commonmark.MarkdownImageProxyContext
import com.ptrain.markdown.commonmark.MarkdownLinkProxyContext
import com.ptrain.markdown.commonmark.MarkdownProxyResult
import com.ptrain.markdown.commonmark.MarkdownViewProxyResolver

internal object TipsBlockRenderer : MarkdownCustomBlockRenderer {
    @Composable
    override fun render(context: MarkdownCustomBlockContext) {
        val title = context.attributes["title"] ?: "Tips"
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { context.notifyClicked() },
            color = Color(0xFFEAF7F2),
            shape = RoundedCornerShape(10.dp),
        ) {
            Row(Modifier.padding(14.dp)) {
                Text("TIP", color = Color(0xFF087F5B), fontWeight = FontWeight.Bold)
                Column(Modifier.padding(start = 12.dp)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    context.Content()
                }
            }
        }
    }
}

internal object DemoButtonBlockRenderer : MarkdownCustomBlockRenderer {
    @Composable
    override fun render(context: MarkdownCustomBlockContext) {
        Surface(
            modifier = Modifier.clickable { context.notifyClicked() },
            color = Color(0xFF3264FF),
            shape = RoundedCornerShape(8.dp),
        ) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Text(
                    text = context.attributes["label"] ?: "Custom button",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                )
                context.attributes["action"]?.let {
                    Text(text = "action=$it", color = Color(0xFFDCE6FF), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

internal object DemoViewProxyResolver : MarkdownViewProxyResolver {
    @Composable
    override fun proxyInlineImage(context: MarkdownImageProxyContext): MarkdownProxyResult {
        if (!context.image.destination.startsWith("badge://") &&
            !context.image.destination.startsWith("vp://inline/")
        ) return MarkdownProxyResult.Original
        return MarkdownProxyResult.Replace {
            Text(
                text = context.image.description.ifBlank { "NEW" },
                modifier = Modifier
                    .background(Color(0xFFFFE8CC), RoundedCornerShape(4.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp),
                color = Color(0xFFD9480F),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
            )
        }
    }

    @Composable
    override fun proxyInlineLink(context: MarkdownLinkProxyContext): MarkdownProxyResult {
        if (!context.destination.startsWith("action://") &&
            !context.destination.startsWith("vp://link/")
        ) return MarkdownProxyResult.Original
        return MarkdownProxyResult.Replace {
            Text(
                text = context.description.ifBlank { "LINK" },
                modifier = Modifier
                    .background(Color(0xFFE6F4F1), RoundedCornerShape(4.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp),
                color = Color(0xFF087F5B),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }

    @Composable
    override fun proxyBlockImage(context: MarkdownImageProxyContext): MarkdownProxyResult {
        if (context.image.destination.startsWith("badge://")) {
            return MarkdownProxyResult.Replace {
                ProxyBadge(context.image.description.ifBlank { "BADGE" })
            }
        }
        if (!context.image.destination.startsWith("proxy://") &&
            !context.image.destination.startsWith("vp://block/")
        ) return MarkdownProxyResult.Original
        return MarkdownProxyResult.Replace {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFF3F0FF),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(
                    text = "Block image proxied as Compose UI: ${context.image.description}",
                    modifier = Modifier.padding(16.dp),
                    color = Color(0xFF5F3DC4),
                )
            }
        }
    }
}

@Composable
private fun ProxyBadge(label: String) {
    Text(
        text = label,
        modifier = Modifier
            .background(Color(0xFFFFE8CC), RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 1.dp),
        color = Color(0xFFD9480F),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
    )
}
