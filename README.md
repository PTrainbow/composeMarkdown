# Compose Markdown KMP

A deliberately small Kotlin Multiplatform Markdown demo with one rendering path:

```text
Markdown text -> JetBrains Markdown parser/AST -> Compose UI
```

It supports Android and iOS targets. It intentionally does not include
streaming animation, selection, Android `View`/`Span`, or the legacy Markwon
rendering stack.

## Versions

- Kotlin: `2.0.21`
- Compose Multiplatform: `1.7.1`
- Android Gradle Plugin: `8.9.1`

## Open

Open this directory directly in Android Studio:

```text
/Users/ptrainbow/work/compose-markdown-kmp
```

Do not open it through the legacy `CTMarkdown` repo; this project is standalone.

## Run Android

From this directory:

```bash
./gradlew :composeApp:assembleDebug
./gradlew :composeApp:installDebug
```

The launcher activity opens the Markdown demo page directly.

## Run iOS

The iOS host app is in:

```text
iosApp/iosApp.xcodeproj
```

The host app embeds the Compose framework produced by `composeApp` and presents
`MainViewController()`.

Build the simulator framework with:

```bash
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64
```

Or build the iOS app with Xcode:

```bash
xcodebuild -project iosApp/iosApp.xcodeproj \
  -scheme iosApp \
  -destination 'id=42A3490D-15C6-47C3-B75C-2E70E3EEB929' \
  build
```

Use a simulator id that exists on your machine:

```bash
xcrun simctl list devices available
```

## Syntax Highlighting

Code block highlighting is implemented in `commonMain`, so Android and iOS share
the same lightweight tokenizer and style mapping. It covers common keywords,
strings, numbers, comments, function names, and punctuation for languages such
as Kotlin, Java, JavaScript, TypeScript, Python, Swift, SQL, JSON, and Bash.

## Custom Views

Custom rendering is registered through `MarkdownRendererRegistry`:

```kotlin
val renderers = remember {
    markdownRenderers {
        block(CustomCardAstRenderer)
    }
}

MarkdownText(
    markdown = markdown,
    renderers = renderers,
)
```

A block renderer receives the AST node and returns `true` only when it handles
that node:

```kotlin
private object CustomCardAstRenderer : MarkdownAstBlockRenderer {
    @Composable
    override fun render(context: MarkdownAstBlockContext): Boolean {
        val raw = context.raw.trim()
        if (!raw.startsWith("<custom-card")) return false

        Surface {
            Text("I am a custom view.")
        }
        return true
    }
}
```

The renderer is invoked for root blocks and nested block contexts such as table
cells, lists, and blockquotes. Keep detection based on the AST/raw node context;
do not add a separate markdown parser path.

## Notes

- Specs and local AI notes live under `docs/` and are ignored by git.
- Build output, IDE metadata, Kotlin caches, and local machine config are ignored.
