package com.ufo.dossier.feature.terminal.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import kotlin.math.abs

/**
 * Freeze-frame stage gestures: two-finger pinch/pan anywhere, one-finger pan once zoomed, and a
 * clean single tap (no slop, no second finger, not taken by a child such as a word mark), which is
 * reported to [onTap] in stage pixels.
 *
 * The gesture loop lives as long as its keys, so [onTap] must read the latest state itself
 * (e.g. through `rememberUpdatedState`).
 */
internal fun Modifier.sceneStageGestures(
    zoom: SceneZoomState,
    widthPx: Float,
    heightPx: Float,
    onTap: (position: Offset) -> Unit,
): Modifier = pointerInput(zoom, widthPx, heightPx) {
    awaitEachGesture {
        val firstDown = awaitFirstDown(requireUnconsumed = false)
        val gesture = StageGesture(firstDown.id, firstDown.position, viewConfiguration.touchSlop)
        if (firstDown.isConsumed) gesture.childConsumed = true
        do {
            val event = awaitPointerEvent()
            val pressedCount = gesture.observe(event)
            if (!gesture.childConsumed && (pressedCount > 1 || zoom.isZoomed)) {
                gesture.transform(event, zoom, widthPx, heightPx)
            }
        } while (event.changes.any { it.pressed })
        if (gesture.isCleanTap) onTap(gesture.lastPosition)
    }
}

/** Bookkeeping for one pointer gesture on the stage, from first down to last up. */
private class StageGesture(
    private val firstId: PointerId,
    private val downPosition: Offset,
    private val touchSlop: Float,
) {
    var childConsumed = false
    var lastPosition = downPosition
        private set
    private var pastTouchSlop = false
    private var hadMultiTouch = false
    private var zoomAccum = 1f
    private var panAccum = Offset.Zero

    val isCleanTap: Boolean get() = !childConsumed && !hadMultiTouch && !pastTouchSlop

    /** Records consumption, finger count and the first finger's travel; returns fingers down. */
    fun observe(event: PointerEvent): Int {
        if (event.changes.any { it.isConsumed }) childConsumed = true
        val pressedCount = event.changes.count { it.pressed }
        if (pressedCount > 1) hadMultiTouch = true
        event.changes.firstOrNull { it.id == firstId }?.let { tracked ->
            lastPosition = tracked.position
            if ((lastPosition - downPosition).getDistance() > touchSlop) pastTouchSlop = true
        }
        return pressedCount
    }

    /** Applies the event's pinch/pan to [zoom] once the gesture has moved past touch slop. */
    fun transform(event: PointerEvent, zoom: SceneZoomState, widthPx: Float, heightPx: Float) {
        val zoomChange = event.calculateZoom()
        val panChange = event.calculatePan()
        if (!pastTouchSlop) {
            zoomAccum *= zoomChange
            panAccum += panChange
            val zoomMotion = abs(1f - zoomAccum) * event.calculateCentroidSize(useCurrent = false)
            if (zoomMotion > touchSlop || panAccum.getDistance() > touchSlop) pastTouchSlop = true
        }
        if (!pastTouchSlop || (zoomChange == 1f && panChange == Offset.Zero)) return
        val centroid = event.calculateCentroid(useCurrent = false)
        if (centroid != Offset.Unspecified) zoom.applyGesture(zoomChange, panChange, centroid, widthPx, heightPx)
        event.changes.forEach { change -> if (change.positionChanged()) change.consume() }
    }
}
