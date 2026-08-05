package com.ptrain.markdown.demo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ptrain.markdown.commonmark.MarkdownRendererRegistry
import com.ptrain.markdown.commonmark.MarkdownStyles
import com.ptrain.markdown.commonmark.markdownRenderers
import com.ptrain.markdown.commonmark.render.MarkdownRenderMode

@Composable
fun MarkdownDemoApp() {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DemoDarkColors else DemoColors) {
        var selectedPageIndex by rememberSaveable { mutableStateOf(-1) }
        var markdown by rememberSaveable { mutableStateOf(demoPages.first().markdown) }
        var previewMarkdown by rememberSaveable { mutableStateOf("") }
        var editableStyles by remember { mutableStateOf(demoPages.first().styles) }
        var renderedStyles by remember { mutableStateOf(demoPages.first().styles) }
        var renderMode by rememberSaveable { mutableStateOf(MarkdownRenderMode.Direct) }
        var autoFollowPreview by rememberSaveable { mutableStateOf(true) }
        val renderers = remember {
            markdownRenderers {
                customBlock("tips", TipsBlockRenderer)
                customBlock("button", DemoButtonBlockRenderer)
                viewProxy(DemoViewProxyResolver)
            }
        }
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            if (selectedPageIndex < 0) {
                DemoHomePage(
                    pages = demoPages,
                    onPageSelected = { index ->
                        selectedPageIndex = index
                        markdown = demoPages[index].markdown
                        previewMarkdown = ""
                        editableStyles = demoPages[index].styles
                        renderedStyles = demoPages[index].styles
                        renderMode = MarkdownRenderMode.Direct
                        autoFollowPreview = true
                    },
                )
            } else {
                val page = demoPages[selectedPageIndex]
                DemoRenderPage(
                    page = page,
                    markdown = markdown,
                    previewMarkdown = previewMarkdown,
                    editableStyles = editableStyles,
                    renderedStyles = renderedStyles,
                    renderMode = renderMode,
                    renderers = renderers,
                    autoFollowPreview = autoFollowPreview,
                    onBack = {
                        selectedPageIndex = -1
                        previewMarkdown = ""
                    },
                    onStylesChange = { editableStyles = it },
                    onRefreshStyles = { renderedStyles = editableStyles },
                    onMarkdownChange = { markdown = it },
                    onDirectRender = {
                        autoFollowPreview = true
                        renderMode = MarkdownRenderMode.Direct
                        renderedStyles = editableStyles
                        previewMarkdown = markdown
                    },
                    onAnimatedRender = {
                        autoFollowPreview = true
                        renderMode = MarkdownRenderMode.Animated
                        renderedStyles = editableStyles
                        previewMarkdown = ""
                        previewMarkdown = markdown
                    },
                    onAppend = {
                        autoFollowPreview = true
                        renderMode = MarkdownRenderMode.AppendPrinting
                        renderedStyles = editableStyles
                        previewMarkdown += markdown
                    },
                    onAutoFollowChange = { autoFollowPreview = it },
                )
            }
        }
    }
}

@Composable
private fun DemoHomePage(
    pages: List<DemoPage>,
    onPageSelected: (Int) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Text(
            text = "Compose Markdown Style Demo",
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = "基础 Sample + CTMarkdown 对齐的组件样例",
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
        LazyColumn {
            itemsIndexed(pages) { index, page ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clickable { onPageSelected(index) },
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(text = page.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = page.description,
                            modifier = Modifier.padding(top = 4.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DemoRenderPage(
    page: DemoPage,
    markdown: String,
    previewMarkdown: String,
    editableStyles: MarkdownStyles,
    renderedStyles: MarkdownStyles,
    renderMode: MarkdownRenderMode,
    renderers: MarkdownRendererRegistry,
    autoFollowPreview: Boolean,
    onBack: () -> Unit,
    onStylesChange: (MarkdownStyles) -> Unit,
    onRefreshStyles: () -> Unit,
    onMarkdownChange: (String) -> Unit,
    onDirectRender: () -> Unit,
    onAnimatedRender: () -> Unit,
    onAppend: () -> Unit,
    onAutoFollowChange: (Boolean) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        OutlinedButton(onClick = onBack, modifier = Modifier.padding(bottom = 10.dp)) {
            Text("返回组件列表")
        }
        MarkdownInputPanel(
            title = page.title,
            markdown = markdown,
            onMarkdownChange = onMarkdownChange,
            onDirectRender = onDirectRender,
            onAnimatedRender = onAnimatedRender,
            onAppend = onAppend,
            showPlaybackControls = page.showPlaybackControls,
            modifier = Modifier.padding(bottom = 10.dp),
        )
        MarkdownStyleEditorPanel(
            editor = page.styleEditor,
            notes = page.styleNotes,
            styles = editableStyles,
            onStylesChange = onStylesChange,
            onRefreshStyles = onRefreshStyles,
            modifier = Modifier.padding(bottom = 10.dp),
        )
        MarkdownPreviewPanel(
            markdown = previewMarkdown,
            styles = renderedStyles,
            renderMode = renderMode,
            renderers = renderers,
            autoFollow = autoFollowPreview,
            onAutoFollowChange = onAutoFollowChange,
            modifier = Modifier.weight(1f),
        )
    }
}
