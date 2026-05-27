# Compose Markdown KMP

A Kotlin Multiplatform Markdown renderer built with Compose Multiplatform.

The rendering path is intentionally direct:

```text
Markdown text -> JetBrains Markdown parser / AST -> Compose UI
```

The project contains:

- `commonmark`: reusable Compose Markdown renderer.
- `composeApp`: shared demo UI for Android and iOS.
- `androidApp`: Android launcher.
- `iosApp`: iOS host app.

## Screenshots

| Android | iOS |
| --- | --- |
| <img src="doc/image/compose-markdown-android.png" width="260" alt="Compose Markdown Android screenshot" /> | <img src="doc/image/compose-markdown-ios.png" width="260" alt="Compose Markdown iOS screenshot" /> |

## Versions

- Kotlin: `2.0.21`
- Compose Multiplatform: `1.7.1`
- Android Gradle Plugin: `8.9.1`
- JetBrains Markdown parser: `0.7.3`
- minSdk: `24`
- Java toolchain: `11`

## Run Android

From the project root:

```bash
./gradlew :androidApp:assembleDebug
```

Install to a connected Android device or emulator:

```bash
./gradlew :androidApp:installDebug
```

## Run iOS

Open the iOS project in Xcode:

```text
iosApp/iosApp.xcodeproj
```

The iOS host app embeds the Compose framework from `composeApp` and presents `MainViewController()`.

To build the simulator framework from Gradle:

```bash
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64
```

If you build from command line with `xcodebuild`, choose a simulator that exists on your machine:

```bash
xcrun simctl list devices available
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=<simulator-name>' build
```

## Basic Usage

Use `MarkdownText` from `commonmark`:

```kotlin
import com.ptrain.markdown.commonmark.MarkdownText

MarkdownText(
    markdown = """
        # Hello

        This is **bold** text with [a link](https://example.com).
    """.trimIndent(),
)
```

Common parameters:

```kotlin
MarkdownText(
    markdown = markdown,
    modifier = modifier,
    styles = MarkdownStyles(),
    renderers = MarkdownRendererRegistry.Empty,
    renderMode = MarkdownRenderMode.Direct,
    eventCallback = MarkdownEventCallback.Empty,
)
```

## Rendering Modes

`MarkdownText` supports three render modes:

| Mode | Behavior |
| --- | --- |
| `MarkdownRenderMode.Direct` | Render all parsed blocks immediately. |
| `MarkdownRenderMode.Animated` | Reveal top-level blocks with block animation. |
| `MarkdownRenderMode.AppendPrinting` | For append-style updates; unchanged earlier blocks stay visible and newly appended blocks animate. |

Example:

```kotlin
import com.ptrain.markdown.commonmark.render.MarkdownAnimationSpec
import com.ptrain.markdown.commonmark.render.MarkdownRenderMode

MarkdownText(
    markdown = markdown,
    renderMode = MarkdownRenderMode.AppendPrinting,
    animationSpec = MarkdownAnimationSpec(durationMillis = 260),
)
```

Animation is block-level. Nested list items, blockquote children, tables, and custom-rendered blocks are treated as part of their top-level block.

## Styling

Styles are plain immutable data classes:

```kotlin
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ptrain.markdown.commonmark.MarkdownStyles
import com.ptrain.markdown.commonmark.ParagraphStyle
import com.ptrain.markdown.commonmark.TableStyle

val styles = MarkdownStyles(
    paragraph = ParagraphStyle(
        fontSize = 15.sp,
        lineHeight = 24.sp,
        fontColor = Color(0xFF333333),
    ),
    table = TableStyle(
        tableBlockRadius = 8.dp,
        drawBorder = true,
    ),
)

MarkdownText(
    markdown = markdown,
    styles = styles,
)
```

## Events

Pass a `MarkdownEventCallback` to handle links, images, custom-rendered blocks, and exposure events:

```kotlin
import com.ptrain.markdown.commonmark.MarkdownEventCallback
import com.ptrain.markdown.commonmark.MarkdownEventModel

val callback = object : MarkdownEventCallback {
    override fun onLinkClicked(params: Map<String, Any?>): Boolean {
        val link = params["link"] as? String
        return false
    }

    override fun onImageClicked(url: String, description: String) {
    }

    override fun onCustomViewClicked(
        segmentIndex: Int,
        tag: String,
        attributes: Map<String, String>,
        content: String,
    ) {
    }

    override fun exposureSpmBehavior(models: List<MarkdownEventModel>) {
    }
}

MarkdownText(
    markdown = markdown,
    eventCallback = callback,
)
```

## Exposure

Exposure can track rendered links and images. By default, `MarkdownText` creates its own viewport from its modifier. If the scroll container is outside `MarkdownText`, provide a shared viewport state and trigger evaluation from the scroll state:

```kotlin
val exposureViewportState = rememberMarkdownExposureViewportState()
val scrollState = rememberScrollState()

LaunchedEffect(scrollState, exposureViewportState) {
    snapshotFlow { scrollState.value }
        .collect { exposureViewportState.requestEvaluate() }
}

Box(
    Modifier.markdownExposureViewport(exposureViewportState),
) {
    MarkdownText(
        markdown = markdown,
        modifier = Modifier.verticalScroll(scrollState),
        exposureViewportState = exposureViewportState,
        exposureConfig = MarkdownExposureConfig(
            threshold = 0.5f,
            minEvaluateIntervalMs = 250L,
        ),
        eventCallback = callback,
    )
}
```

Exposure events are emitted only when visibility state or integer visible percent changes.

## Custom Block Rendering

The current extension point is `MarkdownAstBlockRenderer`. It is an AST block renderer, not a full custom tag registry.

That means:

- Register block renderers with `markdownRenderers { block(...) }`.
- Each renderer receives `MarkdownAstBlockContext`.
- The renderer decides whether it can handle the current AST block.
- Return `true` only after rendering Compose UI for that block.
- Return `false` to let the default Markdown renderer handle the block.
- Attribute parsing is not provided as a framework-level API today; if you match raw HTML-like blocks, parse only the small shape you own.

Example:

```kotlin
val renderers = remember {
    markdownRenderers {
        block(CustomCardRenderer)
    }
}

MarkdownText(
    markdown = markdown,
    renderers = renderers,
    eventCallback = callback,
)
```

```kotlin
private object CustomCardRenderer : MarkdownAstBlockRenderer {
    @Composable
    override fun render(context: MarkdownAstBlockContext): Boolean {
        val raw = context.raw.trim()
        if (!raw.startsWith("<custom-card")) {
            return false
        }

        val title = raw
            .substringAfter("title=\"", missingDelimiterValue = "")
            .substringBefore("\"", missingDelimiterValue = "")
            .ifEmpty { "Custom Card" }

        val content = raw
            .substringAfter(">", missingDelimiterValue = "")
            .substringBeforeLast("</", missingDelimiterValue = "")
            .trim()

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    context.notifyCustomViewClicked(
                        tag = "custom-card",
                        attributes = mapOf("title" to title),
                        content = content,
                    )
                },
        ) {
            Column(Modifier.padding(12.dp)) {
                Text(title)
                Text(content)
            }
        }
        return true
    }
}
```

This API is useful for controlled block-level replacements in the demo or product code. If the project needs a stricter custom tag system later, it should be designed as a separate parser/renderer contract instead of hidden inside README examples.

## Supported Syntax

- Paragraphs and headings
- Emphasis and strong emphasis
- Links
- Inline and block images
- Inline code and fenced code blocks
- Blockquotes
- Ordered and unordered lists
- Horizontal rules
- Tables
- Basic HTML/raw blocks through default fallback or custom block renderers

## Syntax Highlighting

Code block highlighting runs in `commonMain`, so Android and iOS share the same tokenizer and style mapping. It covers common keywords, strings, numbers, comments, function names, and punctuation for languages such as Kotlin, Java, JavaScript, TypeScript, Python, Swift, SQL, JSON, and Bash.

## Notes

- This project is standalone and does not depend on the legacy Android View/Span rendering stack.
- Do not commit local machine paths, simulator IDs, IDE metadata, or generated build output.
