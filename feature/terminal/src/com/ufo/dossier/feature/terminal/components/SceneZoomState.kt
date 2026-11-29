package com.ufo.dossier.feature.terminal.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.geometry.Offset
import com.ufo.dossier.domain.model.SceneHotspotSpec
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/** Where the loupe frames the stage: zoom, and pan as a fraction of the viewport size. */
@Immutable
internal data class StageFraming(val scale: Float, val offsetXFrac: Float, val offsetYFrac: Float) {
    companion object {
        val FullScene = StageFraming(1f, 0f, 0f)

        /**
         * The loupe framing for [hotspot]: its own zoom (1.6x to 3x), centred between the pin and
         * its lettered words, and never panned past the image edge. [FullScene] without a loupe.
         */
        fun loupe(hotspot: SceneHotspotSpec?, isLoupeZoomed: Boolean): StageFraming {
            if (hotspot == null || !isLoupeZoomed) return FullScene
            val scale = hotspot.zoomScale.coerceIn(MIN_LOUPE_SCALE, MAX_SCALE)
            val focusX = if (hotspot.wordMarks.isEmpty()) {
                hotspot.xFraction
            } else {
                (hotspot.xFraction + hotspot.wordMarks.map { it.x + it.width / 2f }.average().toFloat()) / 2f
            }
            val focusY = if (hotspot.wordMarks.isEmpty()) {
                hotspot.yFraction
            } else {
                (hotspot.yFraction + hotspot.wordMarks.map { it.y + it.height / 2f }.average().toFloat()) / 2f
            }
            val maxOffset = (scale - 1f) / 2f
            return StageFraming(
                scale = scale,
                offsetXFrac = ((0.5f - focusX) * scale).coerceIn(-maxOffset, maxOffset),
                offsetYFrac = ((0.5f - focusY) * scale).coerceIn(-maxOffset, maxOffset),
            )
        }
    }
}

/**
 * Zoom and pan of the freeze-frame stage. Two sources drive it: the loupe, which springs to a
 * [StageFraming] for the selected clue, and a free pinch/pan ("manual zoom"), which takes over until
 * reset. Translations are pixels from centre, always clamped so the image covers the viewport.
 */
@Stable
internal class SceneZoomState {
    var isLoupeZoomed: Boolean by mutableStateOf(false)
        private set

    var isManualZoomActive: Boolean by mutableStateOf(false)
        private set

    private var manualScale by mutableFloatStateOf(1f)
    private var manualOffsetXFrac by mutableFloatStateOf(0f)
    private var manualOffsetYFrac by mutableFloatStateOf(0f)
    private val scaleAnim = Animatable(1f)
    private val offsetXAnim = Animatable(0f)
    private val offsetYAnim = Animatable(0f)

    /** The zoom on screen right now (read it in draw/layout, not composition, while it animates). */
    val scale: Float get() = if (isManualZoomActive) manualScale else scaleAnim.value

    val isZoomed: Boolean get() = scale > MIN_ZOOMED_SCALE

    fun translationX(widthPx: Float): Float {
        val maxTx = widthPx * (scale - 1f) / 2f
        val raw = (if (isManualZoomActive) manualOffsetXFrac else offsetXAnim.value) * widthPx
        return raw.coerceIn(-maxTx, maxTx)
    }

    fun translationY(heightPx: Float): Float {
        val maxTy = heightPx * (scale - 1f) / 2f
        val raw = (if (isManualZoomActive) manualOffsetYFrac else offsetYAnim.value) * heightPx
        return raw.coerceIn(-maxTy, maxTy)
    }

    fun transform(widthPx: Float, heightPx: Float, imageAspect: Float): ViewportTransform = ViewportTransform(
        viewportWidth = widthPx,
        viewportHeight = heightPx,
        imageAspect = imageAspect,
        scale = scale,
        translationX = translationX(widthPx),
        translationY = translationY(heightPx),
    )

    /** One pinch/pan step. Pinching back to full size leaves both manual zoom and the loupe. */
    fun applyGesture(zoomChange: Float, pan: Offset, centroid: Offset, widthPx: Float, heightPx: Float) {
        val next = zoomAboutCentroid(
            scale = scale,
            translation = Offset(translationX(widthPx), translationY(heightPx)),
            zoomChange = zoomChange,
            pan = pan,
            centroid = centroid,
            widthPx = widthPx,
            heightPx = heightPx,
        )
        if (next.scale <= MIN_ZOOMED_SCALE) {
            resetZoom()
        } else {
            manualScale = next.scale
            manualOffsetXFrac = if (widthPx > 0f) next.translation.x / widthPx else 0f
            manualOffsetYFrac = if (heightPx > 0f) next.translation.y / heightPx else 0f
            isManualZoomActive = true
        }
    }

    /** The "1x" button: back to the full scene, loupe off. */
    fun resetZoom() {
        manualScale = 1f
        manualOffsetXFrac = 0f
        manualOffsetYFrac = 0f
        isManualZoomActive = false
        isLoupeZoomed = false
    }

    fun toggleLoupe() {
        isManualZoomActive = false
        isLoupeZoomed = !isLoupeZoomed
    }

    /** Hand the stage back to the loupe framing, e.g. when another clue is picked from the rail. */
    fun releaseManualZoom() {
        isManualZoomActive = false
    }

    /**
     * A clean tap landed on clue [hitId]. Tapping the selected clue opens the loupe on it; any other
     * clue should become the selection, so this returns true for the caller to select it.
     */
    fun onClueTapped(hitId: String, selectedId: String?): Boolean {
        if (hitId == selectedId && !isLoupeZoomed) {
            isManualZoomActive = false
            isLoupeZoomed = true
            return false
        }
        if (isLoupeZoomed) isManualZoomActive = false
        return true
    }

    /**
     * Drives the animated framing: follows the pinch 1:1 while manual zoom is on, otherwise springs
     * to [target]. Relaunch it whenever [isManualZoomActive] or [target] changes.
     */
    suspend fun follow(target: StageFraming) = coroutineScope {
        if (isManualZoomActive) {
            snapshotFlow { Triple(manualScale, manualOffsetXFrac, manualOffsetYFrac) }
                .collect { (s, ox, oy) ->
                    scaleAnim.snapTo(s)
                    offsetXAnim.snapTo(ox)
                    offsetYAnim.snapTo(oy)
                }
        } else {
            val spec = spring<Float>(stiffness = Spring.StiffnessMediumLow)
            launch { scaleAnim.animateTo(target.scale, spec) }
            launch { offsetXAnim.animateTo(target.offsetXFrac, spec) }
            launch { offsetYAnim.animateTo(target.offsetYFrac, spec) }
        }
    }
}

internal data class StageZoom(val scale: Float, val translation: Offset)

/**
 * Zooms by [zoomChange] about [centroid] (stage pixels) and pans by [pan], keeping the image point
 * under the centroid fixed. Scale stays in 1x..3x and the translation keeps the image covering the
 * viewport.
 */
internal fun zoomAboutCentroid(
    scale: Float,
    translation: Offset,
    zoomChange: Float,
    pan: Offset,
    centroid: Offset,
    widthPx: Float,
    heightPx: Float,
): StageZoom {
    val newScale = (scale * zoomChange).coerceIn(1f, MAX_SCALE)
    val ratio = if (scale > 0f) newScale / scale else 1f
    val fromCenter = Offset(centroid.x - widthPx / 2f, centroid.y - heightPx / 2f)
    val rawTx = translation.x * ratio + fromCenter.x * (1f - ratio) + pan.x
    val rawTy = translation.y * ratio + fromCenter.y * (1f - ratio) + pan.y
    val maxTx = widthPx * (newScale - 1f) / 2f
    val maxTy = heightPx * (newScale - 1f) / 2f
    return StageZoom(newScale, Offset(rawTx.coerceIn(-maxTx, maxTx), rawTy.coerceIn(-maxTy, maxTy)))
}

/** Below this the stage counts as unzoomed: a one-finger drag is a tap candidate, not a pan. */
internal const val MIN_ZOOMED_SCALE = 1.005f
private const val MIN_LOUPE_SCALE = 1.6f
private const val MAX_SCALE = 3f
