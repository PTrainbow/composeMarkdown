package com.ptrain.markdown.commonmark

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import kotlin.math.roundToInt

data class MarkdownExposureConfig(
    val enabled: Boolean = true,
    val thresholdPercent: Float = 0.5f,
    val minEvaluateIntervalMs: Long = 250L,
)

@Stable
class MarkdownExposureViewportState {
    internal var bounds by mutableStateOf<Rect?>(null)
        private set
    internal var version by mutableIntStateOf(0)
        private set

    fun updateBoundsInWindow(left: Float, top: Float, right: Float, bottom: Float) {
        updateBounds(Rect(left, top, right, bottom))
    }

    fun updateBoundsInWindow(bounds: Rect) {
        updateBounds(bounds)
    }

    fun clearBounds() {
        bounds = null
        version += 1
    }

    fun requestEvaluate() {
        version += 1
    }

    private fun updateBounds(bounds: Rect) {
        this.bounds = bounds
        version += 1
    }
}

@Composable
fun rememberMarkdownExposureViewportState(): MarkdownExposureViewportState =
    remember { MarkdownExposureViewportState() }

fun Modifier.markdownExposureViewport(state: MarkdownExposureViewportState): Modifier {
    return onGloballyPositioned { coordinates ->
        state.updateBoundsInWindow(coordinates.boundsInWindow())
    }
}

internal val LocalMarkdownExposureState = compositionLocalOf<MarkdownExposureState?> { null }

@Composable
internal fun ProvideMarkdownExposure(
    state: MarkdownExposureState,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalMarkdownExposureState provides state, content = content)
}

@Stable
internal class MarkdownExposureState(
    private val eventCallback: MarkdownEventCallback,
    private val viewportState: MarkdownExposureViewportState,
) {
    private val targets = mutableStateMapOf<String, ExposureTarget>()
    private val lastEvents = linkedMapOf<String, MarkdownEventModel>()
    private var sessionOrdinal = 0
    private var sessionId = nextSessionId()
    private var config = MarkdownExposureConfig()
    private var suppressed = false

    var requestVersion by mutableIntStateOf(0)
        private set
    var minEvaluateIntervalMs by mutableStateOf(MarkdownExposureConfig().minEvaluateIntervalMs)
        private set

    fun updateConfig(config: MarkdownExposureConfig) {
        this.config = config.copy(
            thresholdPercent = config.thresholdPercent.coerceIn(0f, 1f),
            minEvaluateIntervalMs = config.minEvaluateIntervalMs.coerceAtLeast(0L),
        )
        minEvaluateIntervalMs = this.config.minEvaluateIntervalMs
        requestEvaluate()
    }

    fun setSuppressed(suppressed: Boolean) {
        if (this.suppressed == suppressed) return
        this.suppressed = suppressed
        if (!suppressed) {
            requestEvaluate()
        }
    }

    fun resetSession() {
        lastEvents.clear()
        sessionId = nextSessionId()
        requestEvaluate()
    }

    fun requestViewportEvaluate() {
        requestEvaluate()
    }

    fun updateTarget(
        key: String,
        type: String,
        data: Map<String, Any?>,
        threshold: Float?,
        coordinates: LayoutCoordinates,
    ) {
        if (key.isBlank() || type.isBlank()) return
        targets[key] = ExposureTarget(
            key = key,
            type = type,
            data = data,
            threshold = threshold?.coerceIn(0f, 1f),
            coordinates = coordinates,
        )
    }

    fun removeTarget(key: String) {
        targets.remove(key)
        requestEvaluate()
    }

    fun evaluate() {
        if (!config.enabled || suppressed) return
        val viewportBounds = viewportState.bounds ?: return
        if (viewportBounds.width <= 0f || viewportBounds.height <= 0f) return

        val events = mutableListOf<MarkdownEventModel>()
        val currentKeys = targets.keys.toSet()
        targets.values.forEach { target ->
            if (!target.coordinates.isAttached) return@forEach
            val targetBounds = target.coordinates.exposureBoundsInWindow()
            val ratio = visibleRatio(targetBounds, viewportBounds)
            val threshold = target.threshold ?: config.thresholdPercent
            val percent = (ratio * 100f).roundToInt().coerceIn(0, 100)
            val event = MarkdownEventModel(
                key = target.key,
                type = target.type,
                visible = ratio > threshold,
                visiblePercent = percent,
                threshold = threshold,
                sessionId = sessionId,
                data = target.data,
            )
            val previous = lastEvents[target.key]
            if (previous == null ||
                previous.visible != event.visible ||
                previous.visiblePercent != event.visiblePercent
            ) {
                events += event
                lastEvents[target.key] = event
            }
        }

        val disappearedKeys = lastEvents.keys.filterNot { it in currentKeys }
        disappearedKeys.forEach { key ->
            val previous = lastEvents.remove(key) ?: return@forEach
            if (previous.visible || previous.visiblePercent > 0) {
                events += previous.copy(visible = false, visiblePercent = 0)
            }
        }

        if (events.isNotEmpty()) {
            eventCallback.exposureSpmBehavior(events)
        }
    }

    private fun requestEvaluate() {
        requestVersion += 1
    }

    private fun nextSessionId(): String {
        sessionOrdinal += 1
        return "compose-markdown-$sessionOrdinal"
    }
}

@Composable
internal fun Modifier.markdownExposureTarget(
    key: String,
    type: String,
    data: Map<String, Any?>,
    threshold: Float? = null,
): Modifier {
    val state = LocalMarkdownExposureState.current ?: return this
    DisposableEffect(state, key) {
        onDispose { state.removeTarget(key) }
    }
    return onGloballyPositioned { coordinates ->
        state.updateTarget(
            key = key,
            type = type,
            data = data,
            threshold = threshold,
            coordinates = coordinates,
        )
    }
}

private data class ExposureTarget(
    val key: String,
    val type: String,
    val data: Map<String, Any?>,
    val threshold: Float?,
    val coordinates: LayoutCoordinates,
)

private fun visibleRatio(source: Rect, viewport: Rect): Float {
    val width = source.width
    val height = source.height
    if (width <= 0f || height <= 0f) return 0f

    val left = maxOf(source.left, viewport.left)
    val top = maxOf(source.top, viewport.top)
    val right = minOf(source.right, viewport.right)
    val bottom = minOf(source.bottom, viewport.bottom)
    val visibleWidth = (right - left).coerceAtLeast(0f)
    val visibleHeight = (bottom - top).coerceAtLeast(0f)
    return ((visibleWidth * visibleHeight) / (width * height)).coerceIn(0f, 1f)
}

private fun LayoutCoordinates.exposureBoundsInWindow(): Rect {
    val topLeft = localToWindow(Offset.Zero)
    return Rect(
        left = topLeft.x,
        top = topLeft.y,
        right = topLeft.x + size.width,
        bottom = topLeft.y + size.height,
    )
}
