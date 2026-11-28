package com.ufo.dossier.feature.terminal.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.ufo.dossier.domain.model.DeductionPanelSpec

/** Writes one blank of the active panel: a word id, or null to clear it. */
internal typealias AssignBlank = (slotId: String, wordId: String?) -> Unit

/**
 * The DEDUCE cursor for one panel: which blank the next tapped or dropped word goes into, and the
 * placements from just before the last CLEAR (so UNDO can bring them back).
 *
 * Every action takes the panel's current placements and an [AssignBlank] sink, rather than
 * capturing them, so a gesture that outlives recompositions can never act on an old frame's state.
 * `locked` holds blanks a partial lock confirmed: they are never written, cleared or selected.
 */
@Stable
internal class DeductionSlotCursor(initialSlotId: String?) {
    var selectedSlotId: String? by mutableStateOf(initialSlotId)
        private set

    var clearedSnapshot: Map<String, String>? by mutableStateOf(null)
        private set

    /** Places [wordId] in [slotId]; placing a word moves the cursor to the next empty blank. */
    fun assign(
        panel: DeductionPanelSpec,
        placed: Map<String, String>,
        slotId: String,
        wordId: String?,
        sink: AssignBlank,
        locked: Set<String> = emptySet(),
    ) {
        if (slotId in locked) return
        clearedSnapshot = null
        sink(slotId, wordId)
        if (wordId != null) {
            panel.blanks.firstOrNull { it.id != slotId && placed[it.id] == null }?.let { selectedSlotId = it.id }
        }
    }

    /** Places [wordId] in the cursor blank (or the first blank when there is no cursor yet). */
    fun assignAtCursor(
        panel: DeductionPanelSpec,
        placed: Map<String, String>,
        wordId: String,
        sink: AssignBlank,
        locked: Set<String> = emptySet(),
    ): Boolean {
        val target = selectedSlotId?.takeIf { it !in locked } ?: firstOpenSlot(panel, placed, locked) ?: return false
        assign(panel, placed, target, wordId, sink, locked)
        return true
    }

    /** First tap on a blank puts the cursor there; a second tap on a filled cursor blank clears it. */
    fun clickSlot(placed: Map<String, String>, slotId: String, sink: AssignBlank, locked: Set<String> = emptySet()) {
        if (slotId in locked) return
        if (selectedSlotId == slotId && placed[slotId] != null) {
            clearedSnapshot = null
            sink(slotId, null)
        } else {
            selectedSlotId = slotId
        }
    }

    /** Empties every filled, unconfirmed blank of [panel], remembering them for [undo]. */
    fun clear(
        panel: DeductionPanelSpec,
        placed: Map<String, String>,
        sink: AssignBlank,
        locked: Set<String> = emptySet(),
    ) {
        val filled = filledSlots(panel, placed, locked)
        clearedSnapshot = filled
        filled.keys.forEach { sink(it, null) }
        selectedSlotId = firstOpenSlot(panel, placed - filled.keys, locked)
    }

    /** Puts back what the last [clear] removed and moves the cursor to the first blank still empty. */
    fun undo(panel: DeductionPanelSpec, placed: Map<String, String>, sink: AssignBlank) {
        val snapshot = clearedSnapshot ?: return
        clearedSnapshot = null
        snapshot.forEach { (slotId, wordId) -> sink(slotId, wordId) }
        selectedSlotId = panel.blanks.firstOrNull { it.id !in snapshot && placed[it.id] == null }?.id
            ?: panel.blanks.firstOrNull()?.id
    }

    /** A submit makes the pre-CLEAR snapshot meaningless. */
    fun onSubmitted() {
        clearedSnapshot = null
    }

    /** Re-selecting the panel's tab sends the cursor back to its first empty blank. */
    fun reset(panel: DeductionPanelSpec, placed: Map<String, String>, locked: Set<String> = emptySet()) {
        selectedSlotId = firstOpenSlot(panel, placed, locked)
    }

    companion object {
        fun firstOpenSlot(
            panel: DeductionPanelSpec,
            placed: Map<String, String>,
            locked: Set<String> = emptySet(),
        ): String? {
            val editable = panel.blanks.filter { it.id !in locked }
            return editable.firstOrNull { placed[it.id] == null }?.id ?: editable.firstOrNull()?.id
        }

        fun filledSlots(
            panel: DeductionPanelSpec,
            placed: Map<String, String>,
            locked: Set<String> = emptySet(),
        ): Map<String, String> = panel.blanks
            .filter { it.id !in locked }
            .mapNotNull { blank -> placed[blank.id]?.let { blank.id to it } }
            .toMap()

        /** Keeps the cursor across rotation and resizes; the UNDO snapshot is deliberately not kept. */
        val Saver: Saver<DeductionSlotCursor, String> = Saver(
            save = { it.selectedSlotId },
            restore = { DeductionSlotCursor(it) },
        )
    }
}

/** One cursor per panel, starting on its first empty blank. */
@Composable
internal fun rememberDeductionSlotCursor(
    panel: DeductionPanelSpec,
    placed: Map<String, String>,
    locked: Set<String> = emptySet(),
): DeductionSlotCursor = rememberSaveable(panel.id, saver = DeductionSlotCursor.Saver) {
    DeductionSlotCursor(DeductionSlotCursor.firstOpenSlot(panel, placed, locked))
}
