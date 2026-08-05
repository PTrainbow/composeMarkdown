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
- JetBrains Markdown parser: `0.7.5`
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
import com.ptrain.markdown.commonmark.render.MarkdownAnimationMode
import com.ptrain.markdown.commonmark.render.MarkdownRenderMode

MarkdownText(
    markdown = markdown,
    renderMode = MarkdownRenderMode.AppendPrinting,
    animationSpec = MarkdownAnimationSpec(
        mode = MarkdownAnimationMode.Typewriter,
        durationMillis = 600,
        intervalMillis = 25,
        chunkSize = 1,
    ),
)
```

`BlockFade` fades each block. `Typewriter` uses `intervalMillis/chunkSize` as its natural speed; `durationMillis` is the total batch budget, so a large append batch accelerates every text block by the same ratio instead of building an ever-growing queue. Non-text replacement content keeps block-level behavior.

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

Every block owns its spacing. `paragraphSpacingBefore` and `paragraphSpacing` mean before/after on paragraph, heading, image, table, code, blockquote, list, and horizontal-rule styles; boundaries are the sum of the two neighboring blocks' own values. `customBlockSpacing` covers `:::name` blocks. There is no next-node-type spacing override.

List `leadings`, `leadingSpacings`, and `itemSpacings` configure each nesting level and reuse the last value for deeper levels, matching CTMarkdown. Ordered markers preserve the source start number.

## Light and Dark Defaults

`MarkdownText` follows the system dark mode when `styles` is omitted. To select explicitly:

```kotlin
val light = defaultMarkdownStyles(isDarkMode = false)
val dark = defaultMarkdownStyles(isDarkMode = true)
```

The dark palette covers text, links, list markers, blockquotes, tables, inline/code blocks, rules, image placeholders, underlines, footnotes, selection, and menus.

## Blocks and Style Refresh

Use `CommonMarkParser.parse()` off the UI path and pass its `CommonMarkDocument` directly to `MarkdownBlocks(...)` to skip parsing during rendering.

The same rendering entry covers direct display, playback from the beginning, and incremental snapshots:

```kotlin
MarkdownBlocks(blocks, renderMode = MarkdownRenderMode.Direct)
MarkdownBlocks(blocks, renderMode = MarkdownRenderMode.Animated, playbackKey = messageId)
MarkdownBlocks(nextSnapshot, renderMode = MarkdownRenderMode.AppendPrinting)
```

Use `MarkdownText` for a Markdown string and `MarkdownBlocks` for a pre-parsed `CommonMarkDocument`; both take the same `styles`, `renderMode`, and animation parameters. Change `playbackKey` when a new message/session must replay from the beginning. Updating `styles` recomposes the current blocks in place without resetting the current playback state, which is the Compose equivalent of `refreshStyles()`.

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

Custom blocks use colon fences and do not rely on HTML:

```markdown
:::tips title="Read this" collapsible
The body supports **nested Markdown**.
:::
```

The opening line provides the block name and optional quoted/unquoted attributes. A flag such as `collapsible` has the value `"true"`.

Example:

```kotlin
val renderers = remember {
    markdownRenderers {
        customBlock("tips", TipsRenderer)
    }
}

MarkdownText(
    markdown = markdown,
    renderers = renderers,
    eventCallback = callback,
)
```

```kotlin
private object TipsRenderer : MarkdownCustomBlockRenderer {
    @Composable
    override fun render(context: MarkdownCustomBlockContext) {
        Surface(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text(context.attributes["title"] ?: "Tips")
                context.Content()
            }
        }
    }
}
```

Unknown custom block names degrade gracefully by rendering their body as ordinary Markdown. `MarkdownAstBlockRenderer` remains available for lower-level AST replacements.

## View Proxy

`MarkdownViewProxyResolver` mirrors CTMarkdown's proxy semantics in a Compose-safe form. Block images, inline images, and inline links can return `Original`, `Skip`, or `Replace`:

```kotlin
val renderers = markdownRenderers {
    viewProxy(object : MarkdownViewProxyResolver {
        @Composable
        override fun proxyInlineImage(context: MarkdownImageProxyContext): MarkdownProxyResult {
            if (!context.image.destination.startsWith("badge://")) {
                return MarkdownProxyResult.Original
            }
            return MarkdownProxyResult.Replace {
                Text(context.image.description)
            }
        }
    })
}
```

The replacement is Compose content, so the same resolver works on Android and iOS without Android `View`, `Drawable`, or Span dependencies.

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
- `:::name` custom blocks with attributes and nested Markdown
- Basic HTML/raw blocks through the default fallback (custom extensions should prefer colon blocks)

## Syntax Highlighting

Code block highlighting runs in `commonMain`, so Android and iOS share the same tokenizer and style mapping. It covers common keywords, strings, numbers, comments, function names, and punctuation for languages such as Kotlin, Java, JavaScript, TypeScript, Python, Swift, SQL, JSON, and Bash.

## Notes

- This project is standalone and does not depend on the legacy Android View/Span rendering stack.
- Do not commit local machine paths, simulator IDs, IDE metadata, or generated build output.
