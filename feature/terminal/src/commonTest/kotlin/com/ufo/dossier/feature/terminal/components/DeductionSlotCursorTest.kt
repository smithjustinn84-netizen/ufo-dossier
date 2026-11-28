package com.ufo.dossier.feature.terminal.components

import com.ufo.dossier.core.ui.preview.PreviewFixtures
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DeductionSlotCursorTest {
    private val panel = PreviewFixtures.hangar18.panels.first()
    private val b = panel.blanks.map { it.id }

    /** The cursor's sink applied to a local copy of the placements, as the reducer would. */
    private class Board {
        val placed = mutableMapOf<String, String>()
        val sink: AssignBlank = { slot, word -> if (word == null) placed.remove(slot) else placed[slot] = word }
    }

    @Test
    fun startsOnTheFirstEmptyBlank() {
        assertEquals(b[0], DeductionSlotCursor.firstOpenSlot(panel, emptyMap()))
        assertEquals(b[1], DeductionSlotCursor.firstOpenSlot(panel, mapOf(b[0] to "w")))
        val full = panel.blanks.associate { it.id to "w" }
        assertEquals(b[0], DeductionSlotCursor.firstOpenSlot(panel, full), "a full panel falls back to the first blank")
    }

    @Test
    fun placingAdvancesToTheNextEmptyBlankUsingTheGivenPlacements() {
        val board = Board()
        val cursor = DeductionSlotCursor(b[0])
        board.placed[b[1]] = "already"

        cursor.assign(panel, board.placed.toMap(), b[0], "w0", board.sink)

        assertEquals("w0", board.placed[b[0]])
        assertEquals(b[2], cursor.selectedSlotId, "skips the blank that is already filled")
    }

    @Test
    fun clearingABlankDoesNotMoveTheCursor() {
        val board = Board()
        val cursor = DeductionSlotCursor(b[0])
        board.placed[b[0]] = "w0"

        cursor.assign(panel, board.placed.toMap(), b[0], null, board.sink)

        assertNull(board.placed[b[0]])
        assertEquals(b[0], cursor.selectedSlotId)
    }

    @Test
    fun assignAtCursorFallsBackToTheFirstBlank() {
        val board = Board()
        val cursor = DeductionSlotCursor(null)

        assertTrue(cursor.assignAtCursor(panel, board.placed.toMap(), "w", board.sink))

        assertEquals("w", board.placed[b[0]])
        assertEquals(b[1], cursor.selectedSlotId)
    }

    @Test
    fun firstTapSelectsAndSecondTapOnAFilledBlankClearsIt() {
        val board = Board()
        val cursor = DeductionSlotCursor(b[1])
        board.placed[b[0]] = "w0"

        cursor.clickSlot(board.placed.toMap(), b[0], board.sink)
        assertEquals(b[0], cursor.selectedSlotId)
        assertEquals("w0", board.placed[b[0]])

        cursor.clickSlot(board.placed.toMap(), b[0], board.sink)
        assertNull(board.placed[b[0]])
        assertEquals(b[0], cursor.selectedSlotId)
    }

    @Test
    fun secondTapOnAnEmptyBlankJustKeepsTheCursor() {
        val board = Board()
        val cursor = DeductionSlotCursor(b[0])

        cursor.clickSlot(board.placed.toMap(), b[0], board.sink)

        assertTrue(board.placed.isEmpty())
        assertEquals(b[0], cursor.selectedSlotId)
    }

    @Test
    fun clearThenUndoRoundTrips() {
        val board = Board()
        val cursor = DeductionSlotCursor(b[0])
        board.placed[b[0]] = "w0"
        board.placed[b[1]] = "w1"
        board.placed["other-panel-slot"] = "kept"

        cursor.clear(panel, board.placed.toMap(), board.sink)
        assertEquals(mapOf("other-panel-slot" to "kept"), board.placed, "only this panel's blanks are cleared")
        assertEquals(mapOf(b[0] to "w0", b[1] to "w1"), cursor.clearedSnapshot)
        assertEquals(b[0], cursor.selectedSlotId)

        cursor.undo(panel, board.placed.toMap(), board.sink)
        assertEquals("w0", board.placed[b[0]])
        assertEquals("w1", board.placed[b[1]])
        assertNull(cursor.clearedSnapshot)
        assertEquals(b[2], cursor.selectedSlotId)
    }

    @Test
    fun placingOrSubmittingDropsTheUndoSnapshot() {
        val board = Board()
        val cursor = DeductionSlotCursor(b[0])
        board.placed[b[0]] = "w0"
        cursor.clear(panel, board.placed.toMap(), board.sink)

        cursor.assign(panel, board.placed.toMap(), b[0], "w1", board.sink)
        assertNull(cursor.clearedSnapshot)

        cursor.clear(panel, board.placed.toMap(), board.sink)
        cursor.onSubmitted()
        assertNull(cursor.clearedSnapshot)
        cursor.undo(panel, board.placed.toMap(), board.sink)
        assertTrue(board.placed.isEmpty(), "undo with no snapshot does nothing")
    }

    @Test
    fun resetReturnsToTheFirstGap() {
        val cursor = DeductionSlotCursor(b[2])
        cursor.reset(panel, mapOf(b[0] to "w0"))
        assertEquals(b[1], cursor.selectedSlotId)
    }

    // ---- Confirmed (partially locked) blanks ----

    @Test
    fun lockedBlanksAreNeverWrittenClearedOrSelected() {
        val board = Board()
        board.placed[b[0]] = "right0"
        board.placed[b[1]] = "right1"
        val locked = setOf(b[0], b[1])
        val cursor = DeductionSlotCursor(b[2])

        cursor.assign(panel, board.placed.toMap(), b[0], "other", board.sink, locked)
        assertEquals("right0", board.placed[b[0]], "a drop on a confirmed blank is ignored")

        cursor.clickSlot(board.placed.toMap(), b[1], board.sink, locked)
        assertEquals(b[2], cursor.selectedSlotId, "a confirmed blank cannot take the cursor")

        board.placed[b[2]] = "guess"
        cursor.clear(panel, board.placed.toMap(), board.sink, locked)
        assertEquals(mapOf(b[0] to "right0", b[1] to "right1"), board.placed.toMap(), "CLEAR keeps confirmed blanks")
        assertEquals(mapOf(b[2] to "guess"), cursor.clearedSnapshot)
        assertEquals(b[2], cursor.selectedSlotId)
    }

    @Test
    fun aCursorLeftOnALockedBlankPlacesIntoTheFirstOpenOneInstead() {
        val board = Board()
        board.placed[b[0]] = "right0"
        board.placed[b[1]] = "right1"
        val locked = setOf(b[0], b[1])
        val cursor = DeductionSlotCursor(b[0])

        assertTrue(cursor.assignAtCursor(panel, board.placed.toMap(), "w", board.sink, locked))
        assertEquals("right0", board.placed[b[0]])
        assertEquals("w", board.placed[b[2]])
        assertEquals(b[3], cursor.selectedSlotId)

        val full = panel.blanks.associate { it.id to "w" }
        assertEquals(b[2], DeductionSlotCursor.firstOpenSlot(panel, full, locked), "full panel falls back past locks")
    }
}
