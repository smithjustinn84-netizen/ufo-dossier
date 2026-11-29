package com.ufo.dossier.domain.engine

import com.ufo.dossier.domain.model.CaseRank
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.DeductionPanelSpec
import com.ufo.dossier.domain.model.PanelFeedbackStatus
import com.ufo.dossier.domain.scenario.CaseIds
import com.ufo.dossier.domain.scenario.CuratedScenarioCatalog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Edge-case and guard-rail coverage for [CaseReducer]. The happy path (clean S-rank solve,
 * Wrong/Close/Solved feedback, scan gating) lives in CuratedScenarioEngineTest.
 */
class CaseReducerTest {

    private val reducer = CaseReducer()
    private val scenario = CuratedScenarioCatalog().byId(CaseIds.HANGAR_18)
    private val fresh = scenario.initialState()

    private fun reduce(state: CaseState, event: CaseEvent) = reducer.reduce(scenario, state, event)

    // ---- Unknown ids are rejected without mutating progress ----

    @Test
    fun unknownIdsAreNoopsThatOnlyUpdateTheDispatchNote() {
        val events = listOf(
            CaseEvent.SceneSelected("scene_missing"),
            CaseEvent.HotspotInspected("hs_missing"),
            CaseEvent.HotspotScanCompleted("hs_missing"),
            CaseEvent.WordsExtracted("hs_missing", listOf("w_any")),
            CaseEvent.BlankWordAssigned("panel_missing", "slot", null),
            CaseEvent.PanelSubmitted("panel_missing"),
        )
        events.forEach { event ->
            val result = reduce(fresh, event)
            assertFalse(result.stateMutated, "$event should not mutate state")
            assertFalse(result.recordInLog, "$event should not be logged")
            assertEquals("noop", result.actionId)
            assertEquals(fresh.copy(lastDispatchNote = result.newState.lastDispatchNote), result.newState)
            assertTrue(result.newState.lastDispatchNote.isNotBlank())
        }
    }

    // ---- Scenes ----

    @Test
    fun selectingTheActiveSceneIsASilentNoop() {
        val result = reduce(fresh, CaseEvent.SceneSelected(fresh.activeSceneId))
        assertEquals("scene_noop", result.actionId)
        assertFalse(result.stateMutated)
        assertEquals(fresh, result.newState)
    }

    @Test
    fun selectingAnotherSceneMovesWithoutSpendingATurn() {
        val result = reduce(fresh, CaseEvent.SceneSelected("scene_h18_tarmac"))
        assertEquals("scene_h18_tarmac", result.newState.activeSceneId)
        assertEquals(fresh.turnNumber, result.newState.turnNumber)
        assertFalse(result.recordInLog)
        assertTrue(result.stateMutated)
    }

    // ---- Hotspot inspection ----

    @Test
    fun inspectingIsCountedOnceAndJumpsToTheHotspotsScene() {
        val first = reduce(fresh, CaseEvent.HotspotInspected("hs_h18_vance_speech"))
        assertEquals(1, first.newState.turnNumber)
        assertEquals("scene_h18_tarmac", first.newState.activeSceneId)
        assertTrue(first.recordInLog)

        val again = reduce(first.newState, CaseEvent.HotspotInspected("hs_h18_vance_speech"))
        assertEquals(1, again.newState.turnNumber, "Re-inspection must not spend a turn")
        assertFalse(again.recordInLog, "Re-inspection must not be logged twice")
    }

    @Test
    fun inspectingAScanHotspotPromptsForTheLabTool() {
        val result = reduce(fresh, CaseEvent.HotspotInspected("hs_h18_floppy_scan"))
        assertTrue(result.newState.lastDispatchNote.contains("Run "), result.newState.lastDispatchNote)
    }

    // ---- Scans ----

    @Test
    fun scanningAHotspotWithoutABenchPuzzleIsRejected() {
        val result = reduce(fresh, CaseEvent.HotspotScanCompleted("hs_h18_vance_speech"))
        assertFalse(result.stateMutated)
        assertTrue(result.newState.scannedHotspotIds.isEmpty())
    }

    @Test
    fun scanningTwiceIsRejectedTheSecondTime() {
        val once = reduce(fresh, CaseEvent.HotspotScanCompleted("hs_h18_floppy_scan")).newState
        assertEquals(1, once.turnNumber)
        assertTrue("hs_h18_floppy_scan" in once.inspectedHotspotIds, "Scanning implies inspection")

        val twice = reduce(once, CaseEvent.HotspotScanCompleted("hs_h18_floppy_scan"))
        assertFalse(twice.stateMutated)
        assertEquals(1, twice.newState.turnNumber)
    }

    // ---- Word extraction ----

    @Test
    fun extractionKeepsOnlyAllowedUncollectedWordsInOrderWithoutDuplicates() {
        val vance = scenario.hotspotById("hs_h18_vance_speech")!!.second
        val foreignWord = scenario.hotspotById("hs_h18_gray_note")!!.second.extractableWordIds.first()
        val (w1, w2) = vance.extractableWordIds

        val result = reduce(
            fresh,
            CaseEvent.WordsExtracted(vance.id, listOf(w1, foreignWord, w1, "w_bogus", w2)),
        )
        assertEquals(listOf(w1, w2), result.newState.collectedWordIds)
        assertEquals(1, result.newState.turnNumber)
        assertTrue(vance.id in result.newState.inspectedHotspotIds)

        val repeat = reduce(result.newState, CaseEvent.WordsExtracted(vance.id, listOf(w2, w1)))
        assertEquals("extract_noop", repeat.actionId)
        assertFalse(repeat.stateMutated)
        assertEquals(result.newState, repeat.newState)
    }

    // ---- Placing words ----

    @Test
    fun placingAWordThatWasNotCollectedIsRejected() {
        val panel = scenario.panels.first()
        val blank = panel.blanks.first()
        val result = reduce(fresh, CaseEvent.BlankWordAssigned(panel.id, blank.id, blank.expectedWordIds.first()))
        assertFalse(result.stateMutated)
        assertTrue(result.newState.placedWords.isEmpty())
    }

    @Test
    fun placingIntoAnUnknownSlotIsRejected() {
        val state = collectEverything()
        val panel = scenario.panels.first()
        val result = reduce(
            state,
            CaseEvent.BlankWordAssigned(panel.id, "slot_missing", state.collectedWordIds.first()),
        )
        assertFalse(result.stateMutated)
    }

    @Test
    fun placingTheSameWordTwiceIsANoopAndClearingRemovesIt() {
        var state = collectEverything()
        val panel = scenario.panels.first()
        val blank = panel.blanks.first()
        val word = blank.expectedWordIds.first()

        state = reduce(state, CaseEvent.BlankWordAssigned(panel.id, blank.id, word)).newState
        assertEquals(word, state.placedWords[blank.id])

        val same = reduce(state, CaseEvent.BlankWordAssigned(panel.id, blank.id, word))
        assertEquals("place_noop", same.actionId)
        assertFalse(same.stateMutated)

        val cleared = reduce(state, CaseEvent.BlankWordAssigned(panel.id, blank.id, null))
        assertTrue(cleared.stateMutated)
        assertFalse(blank.id in cleared.newState.placedWords)
        assertFalse(cleared.recordInLog, "Placement edits are not turn-log entries")
        assertEquals(state.turnNumber, cleared.newState.turnNumber, "Placement edits do not spend turns")
    }

    @Test
    fun solvedPanelsAreLockedAgainstEditsAndResubmission() {
        var state = collectEverything()
        val panel = scenario.panels.first()
        state = fillCorrectly(state, panel)
        state = reduce(state, CaseEvent.PanelSubmitted(panel.id)).newState
        assertTrue(state.isPanelSolved(panel.id))

        val blank = panel.blanks.first()
        val edit = reduce(state, CaseEvent.BlankWordAssigned(panel.id, blank.id, null))
        assertFalse(edit.stateMutated)
        assertEquals(state.placedWords, edit.newState.placedWords)

        val resubmit = reduce(state, CaseEvent.PanelSubmitted(panel.id))
        assertFalse(resubmit.stateMutated)
        assertEquals(state.totalSubmissions, resubmit.newState.totalSubmissions)
    }

    // ---- Submitting ----

    @Test
    fun submittingAPartiallyFilledPanelDoesNotCountAsAVerification() {
        var state = collectEverything()
        val panel = scenario.panels.first()
        val blank = panel.blanks.first()
        state = reduce(state, CaseEvent.BlankWordAssigned(panel.id, blank.id, blank.expectedWordIds.first())).newState

        val result = reduce(state, CaseEvent.PanelSubmitted(panel.id))
        assertFalse(result.stateMutated)
        assertEquals(0, result.newState.totalSubmissions)
        assertEquals(PanelFeedbackStatus.UNCHECKED, result.newState.feedbackFor(panel.id))
    }

    // ---- Partial locks: two or more fully correct groups confirm together ----

    @Test
    fun twoCorrectProseLinesLockWhileTheWrongLineStaysEditable() {
        val panel = scenario.panels.first { it.proseLines.size >= 3 }
        val groups = scenario.slotGroups(panel)
        var state = collectEverything()
        state = fillWithWrongSlots(state, panel, wrongSlots = groups.last())

        val result = reduce(state, CaseEvent.PanelSubmitted(panel.id))
        val locked = result.newState
        assertEquals(groups.dropLast(1).flatten().toSet(), locked.lockedSlotIds)
        assertFalse(locked.isPanelSolved(panel.id))
        assertTrue(locked.lastDispatchNote.startsWith("CONFIRMED ✓"), locked.lastDispatchNote)
        assertTrue("+2 confirmed" in result.logSummary, result.logSummary)

        val lockedSlot = groups.first().first()
        val edit = reduce(locked, CaseEvent.BlankWordAssigned(panel.id, lockedSlot, null))
        assertFalse(edit.stateMutated, "Confirmed blanks cannot be cleared")
        assertEquals(locked.placedWords[lockedSlot], edit.newState.placedWords[lockedSlot])

        val openSlot = groups.last().first()
        val fix = reduce(locked, CaseEvent.BlankWordAssigned(panel.id, openSlot, null))
        assertTrue(fix.stateMutated, "Unconfirmed blanks stay editable")
    }

    @Test
    fun aSingleCorrectGroupIsNotConfirmed() {
        val panel = scenario.panels.first { it.identityCards.size >= 3 }
        val groups = scenario.slotGroups(panel)
        var state = collectEverything()
        state = fillWithWrongSlots(state, panel, wrongSlots = groups.drop(1).map { it.first() })

        val result = reduce(state, CaseEvent.PanelSubmitted(panel.id))
        assertTrue(result.newState.lockedSlotIds.isEmpty())
        assertEquals(PanelFeedbackStatus.CLOSE_TWO_OR_FEWER, result.newState.feedbackFor(panel.id))
        assertFalse(result.newState.lastDispatchNote.startsWith("CONFIRMED"))
    }

    @Test
    fun alreadyLockedGroupsAreNotAnnouncedAgainAndTheCaseStillRanks() {
        val panel = scenario.panels.first { it.proseLines.size >= 3 }
        val groups = scenario.slotGroups(panel)
        var state = collectEverything()
        state = fillWithWrongSlots(state, panel, wrongSlots = groups.last())
        state = reduce(state, CaseEvent.PanelSubmitted(panel.id)).newState

        val again = reduce(state, CaseEvent.PanelSubmitted(panel.id)).newState
        assertFalse(again.lastDispatchNote.startsWith("CONFIRMED"), "Nothing new was confirmed")
        assertEquals(state.lockedSlotIds, again.lockedSlotIds)

        val fixed = groups.last().fold(again) { acc, slotId ->
            val blank = panel.blanks.first { it.id == slotId }
            reduce(acc, CaseEvent.BlankWordAssigned(panel.id, slotId, blank.expectedWordIds.first())).newState
        }
        val solved = reduce(fixed, CaseEvent.PanelSubmitted(panel.id)).newState
        assertTrue(solved.isPanelSolved(panel.id))
        assertEquals(3, solved.totalSubmissions)
    }

    // ---- Rank thresholds: S <= 4 verifications, A <= 7, B otherwise ----

    @Test
    fun rankBoundariesFollowTotalVerifications() {
        mapOf(3 to CaseRank.S, 4 to CaseRank.S, 5 to CaseRank.A, 7 to CaseRank.A, 8 to CaseRank.B, 12 to CaseRank.B)
            .forEach { (submissions, expectedRank) ->
                val closed = solveWithSubmissions(submissions)
                assertTrue(closed.caseClosed)
                assertEquals(submissions, closed.totalSubmissions)
                assertEquals(expectedRank, closed.finalRank, "$submissions verifications")
                assertEquals(scenario.panels.size, closed.finalScore)
                val firstLine = closed.verdictSummary!!.lineSequence().first()
                assertEquals("${expectedRank.grade}-RANK // ${expectedRank.codeName}", firstLine)
            }
    }

    @Test
    fun caseIsNotClosedUntilEveryPanelIsSolved() {
        var state = collectEverything()
        scenario.panels.dropLast(1).forEach { panel ->
            state = reduce(fillCorrectly(state, panel), CaseEvent.PanelSubmitted(panel.id)).newState
        }
        assertFalse(state.caseClosed)
        assertNull(state.finalRank)
        assertNull(state.verdictSummary)
    }

    // ---- Closed-case guard ----

    @Test
    fun closedCaseOnlyAcceptsSceneNavigationAndInspection() {
        val closed = solveWithSubmissions(3)

        val blocked = listOf(
            CaseEvent.HotspotScanCompleted("hs_h18_floppy_scan"),
            CaseEvent.WordsExtracted("hs_h18_vance_speech", listOf("w_any")),
            CaseEvent.BlankWordAssigned(scenario.panels.first().id, scenario.panels.first().blanks.first().id, null),
            CaseEvent.PanelSubmitted(scenario.panels.first().id),
        )
        blocked.forEach { event ->
            val result = reduce(closed, event)
            assertFalse(result.stateMutated, "$event must be blocked on a closed case")
            assertEquals(closed.copy(lastDispatchNote = result.newState.lastDispatchNote), result.newState)
        }

        val otherScene = scenario.scenes.first { it.id != closed.activeSceneId }
        val moved = reduce(closed, CaseEvent.SceneSelected(otherScene.id))
        assertTrue(moved.stateMutated)
        assertEquals(otherScene.id, moved.newState.activeSceneId)
        assertTrue(moved.newState.caseClosed)
    }

    /** Browsing a declassified case, even clues never opened before, must not spend turns. */
    @Test
    fun inspectingANewHotspotOnAClosedCaseDoesNotAdvanceTheTurn() {
        // Close the case without ever inspecting hs_h18_convoy_visual (it has no words).
        var state = scenario.initialState()
        scenario.allHotspots.filter { it.extractableWordIds.isNotEmpty() }.forEach { hs ->
            if (hs.requiresScan) state = reduce(state, CaseEvent.HotspotScanCompleted(hs.id)).newState
            state = reduce(state, CaseEvent.WordsExtracted(hs.id, hs.extractableWordIds)).newState
        }
        scenario.panels.forEach { panel ->
            state = reduce(fillCorrectly(state, panel), CaseEvent.PanelSubmitted(panel.id)).newState
        }
        assertTrue(state.caseClosed)
        assertFalse("hs_h18_convoy_visual" in state.inspectedHotspotIds)

        val result = reduce(state, CaseEvent.HotspotInspected("hs_h18_convoy_visual"))
        assertEquals(state.turnNumber, result.newState.turnNumber)
        assertTrue(result.newState.caseClosed)
        assertTrue("hs_h18_convoy_visual" in result.newState.inspectedHotspotIds, "Still marked as read")
    }

    // ---- Helpers ----

    private fun collectEverything(): CaseState {
        var state = fresh
        scenario.allHotspots.forEach { hs ->
            state = reduce(state, CaseEvent.HotspotInspected(hs.id)).newState
            if (hs.requiresScan) state = reduce(state, CaseEvent.HotspotScanCompleted(hs.id)).newState
            if (hs.extractableWordIds.isNotEmpty()) {
                state = reduce(state, CaseEvent.WordsExtracted(hs.id, hs.extractableWordIds)).newState
            }
        }
        check(state.collectedWordIds.size == scenario.totalExtractableWords)
        return state
    }

    private fun fillCorrectly(start: CaseState, panel: DeductionPanelSpec): CaseState =
        panel.blanks.fold(start) { state, blank ->
            reduce(state, CaseEvent.BlankWordAssigned(panel.id, blank.id, blank.expectedWordIds.first())).newState
        }

    /** Fills [panel] correctly, then puts a wrong word of the right category into each of [wrongSlots]. */
    private fun fillWithWrongSlots(start: CaseState, panel: DeductionPanelSpec, wrongSlots: List<String>): CaseState =
        wrongSlots.fold(fillCorrectly(start, panel)) { state, slotId ->
            val blank = panel.blanks.first { it.id == slotId }
            val wrong = state.collectedWordIds.first { wordId ->
                wordId !in blank.expectedWordIds && scenario.wordById(wordId)?.category == blank.hintCategory
            }
            reduce(state, CaseEvent.BlankWordAssigned(panel.id, slotId, wrong)).newState
        }

    /** Solves the case so the final verification count equals [total] (minimum = panel count). */
    private fun solveWithSubmissions(total: Int): CaseState {
        val panels = scenario.panels
        require(total >= panels.size)
        var state = collectEverything()
        panels.dropLast(1).forEach { panel ->
            state = reduce(fillCorrectly(state, panel), CaseEvent.PanelSubmitted(panel.id)).newState
        }
        val last = panels.last()
        val firstBlank = last.blanks.first()
        val wrongWord = state.collectedWordIds.first { it !in firstBlank.expectedWordIds }

        state = fillCorrectly(state, last)
        state = reduce(state, CaseEvent.BlankWordAssigned(last.id, firstBlank.id, wrongWord)).newState
        repeat(total - panels.size) {
            state = reduce(state, CaseEvent.PanelSubmitted(last.id)).newState
            assertEquals(PanelFeedbackStatus.CLOSE_TWO_OR_FEWER, state.feedbackFor(last.id))
        }
        state = reduce(
            state,
            CaseEvent.BlankWordAssigned(last.id, firstBlank.id, firstBlank.expectedWordIds.first()),
        ).newState
        return reduce(state, CaseEvent.PanelSubmitted(last.id)).newState
    }
}
