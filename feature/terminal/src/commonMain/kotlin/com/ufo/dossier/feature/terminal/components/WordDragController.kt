package com.ufo.dossier.feature.terminal.components

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.ufo.dossier.domain.model.WordTokenSpec

/**
 * Long-press drag of a word chip onto a dossier blank. Everything is in root (window) coordinates:
 * blanks register their bounds, the dossier registers its visible viewport, and the finger is
 * tracked from the chip's own origin. Only blanks inside the viewport can take a drop.
 */
@Stable
internal class WordDragController {
    var draggedWord: WordTokenSpec? by mutableStateOf(null)
        private set

    var fingerRoot: Offset by mutableStateOf(Offset.Zero)
        private set

    var hoveredSlotId: String? by mutableStateOf(null)
        private set

    private val slotBounds = mutableMapOf<String, Rect>()
    private var viewport: Rect = Rect.Zero

    /** Where the drag ghost's container sits in the root, so the ghost can follow the finger. */
    var overlayOrigin: Offset = Offset.Zero

    fun registerSlot(slotId: String, boundsInRoot: Rect) {
        slotBounds[slotId] = boundsInRoot
    }

    fun registerViewport(boundsInRoot: Rect) {
        viewport = boundsInRoot
    }

    fun slotAt(point: Offset): String? = if (!viewport.contains(point)) {
        null
    } else {
        slotBounds.entries.firstOrNull { (_, rect) -> rect.inflate(DROP_SLOP_PX).contains(point) }?.key
    }

    fun start(word: WordTokenSpec, pointRoot: Offset) {
        draggedWord = word
        fingerRoot = pointRoot
        hoveredSlotId = slotAt(pointRoot)
    }

    fun moveBy(delta: Offset) {
        fingerRoot += delta
        hoveredSlotId = slotAt(fingerRoot)
    }

    /** Ends the drag and returns the blank it was dropped on, if any. */
    fun end(): String? {
        val drop = hoveredSlotId.takeIf { draggedWord != null }
        cancel()
        return drop
    }

    fun cancel() {
        draggedWord = null
        hoveredSlotId = null
    }

    private companion object {
        const val DROP_SLOP_PX = 18f
    }
}
