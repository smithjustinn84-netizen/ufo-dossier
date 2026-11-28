package com.ufo.dossier.domain.engine

import com.ufo.dossier.domain.model.CaseRank
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.DeductionPanelSpec
import com.ufo.dossier.domain.model.PanelFeedbackStatus

/**
 * Pure deterministic v4.0 Freeze-Frame & Fill-in-the-Blank Deduction Reducer.
 *
 * Implements the Golden Idol detective loop:
 * 1. Inspect Freeze-Frame tableaux (speech bubbles, pockets, notes, and integrated Lab scans)
 * 2. Extract highlighted names, verbs, and forensic terms into a categorized Word Bank
 * 3. Place words (tap or drag-and-drop) into Redacted Identity, Forensic, and Event Summary panels
 * 4. Submit panels for "Two or Fewer" feedback (Solved / Close <=2 / Incorrect 3+)
 */
class CaseReducer {

    fun reduce(scenario: CaseScenario, current: CaseState, event: CaseEvent): ReductionResult {
        if (current.caseClosed && event !is CaseEvent.SceneSelected && event !is CaseEvent.HotspotInspected) {
            return noop(current, "Case dossier is already declassified.")
        }
        return when (event) {
            is CaseEvent.SceneSelected -> reduceSceneSelected(scenario, current, event)
            is CaseEvent.HotspotInspected -> reduceHotspotInspected(scenario, current, event)
            is CaseEvent.HotspotScanCompleted -> reduceHotspotScanCompleted(scenario, current, event)
            is CaseEvent.WordsExtracted -> reduceWordsExtracted(scenario, current, event)
            is CaseEvent.BlankWordAssigned -> reduceBlankWordAssigned(scenario, current, event)
            is CaseEvent.PanelSubmitted -> reducePanelSubmitted(scenario, current, event)
        }
    }

    private fun reduceSceneSelected(
        scenario: CaseScenario,
        current: CaseState,
        event: CaseEvent.SceneSelected,
    ): ReductionResult {
        val scene = scenario.sceneById(event.sceneId)
            ?: return noop(current, "Unknown scene ${event.sceneId}.")
        if (current.activeSceneId == scene.id) {
            return ReductionResult(
                newState = current,
                logSummary = "",
                actionId = "scene_noop",
                recordInLog = false,
                stateMutated = false,
            )
        }
        val next = current.copy(
            activeSceneId = scene.id,
            lastDispatchNote = "SCENE // ${scene.title.uppercase()}: ${scene.subtitle}",
        )
        return ReductionResult(
            newState = next,
            logSummary = "Moved to ${scene.title}",
            actionId = "scene:${scene.id}",
            recordInLog = false,
        )
    }

    private fun reduceHotspotInspected(
        scenario: CaseScenario,
        current: CaseState,
        event: CaseEvent.HotspotInspected,
    ): ReductionResult {
        val (scene, hotspot) = scenario.hotspotById(event.hotspotId)
            ?: return noop(current, "Unknown hotspot ${event.hotspotId}.")

        val alreadyInspected = hotspot.id in current.inspectedHotspotIds
        val nextInspected = current.inspectedHotspotIds + hotspot.id
        val note = when {
            hotspot.requiresScan && hotspot.id !in current.scannedHotspotIds ->
                "INSPECTING [${hotspot.label}]: Run ${hotspot.benchPuzzle!!.type.toolName} to uncover forensic findings."

            else ->
                "INSPECTING [${hotspot.label}]: Tap highlighted terms below to collect them into your Word Bank."
        }
        val next = current.copy(
            // Browsing a declassified case is free: only open investigations spend turns.
            turnNumber = if (alreadyInspected || current.caseClosed) current.turnNumber else current.turnNumber + 1,
            activeSceneId = scene.id,
            inspectedHotspotIds = nextInspected,
            lastDispatchNote = note,
        )
        return ReductionResult(
            newState = next,
            logSummary = "Inspected ${hotspot.label} (${scene.shortTabLabel})",
            actionId = "inspect:${hotspot.id}",
            recordInLog = !alreadyInspected,
        )
    }

    private fun reduceHotspotScanCompleted(
        scenario: CaseScenario,
        current: CaseState,
        event: CaseEvent.HotspotScanCompleted,
    ): ReductionResult {
        val (_, hotspot) = scenario.hotspotById(event.hotspotId)
            ?: return noop(current, "Unknown forensic hotspot ${event.hotspotId}.")
        if (!hotspot.requiresScan) {
            return noop(current, "'${hotspot.label}' does not require a forensic scan.")
        }
        if (hotspot.id in current.scannedHotspotIds) {
            return noop(current, "'${hotspot.label}' has already been scanned.")
        }

        val toolName = hotspot.benchPuzzle!!.type.shortLabel
        val next = current.copy(
            turnNumber = current.turnNumber + 1,
            inspectedHotspotIds = current.inspectedHotspotIds + hotspot.id,
            scannedHotspotIds = current.scannedHotspotIds + hotspot.id,
            lastDispatchNote =
                "SCAN COMPLETE [${hotspot.label}]: Forensic findings unlocked — tap glowing words to add to your " +
                    "Word Bank!",
        )
        return ReductionResult(
            newState = next,
            logSummary = "Scanned ${hotspot.label} via $toolName",
            actionId = "scan:${hotspot.id}",
        )
    }

    private fun reduceWordsExtracted(
        scenario: CaseScenario,
        current: CaseState,
        event: CaseEvent.WordsExtracted,
    ): ReductionResult {
        val (_, hotspot) = scenario.hotspotById(event.hotspotId)
            ?: return noop(current, "Unknown hotspot ${event.hotspotId}.")
        if (!hotspot.isWordsUnlocked(current)) {
            return noop(current, "Complete the forensic scan on '${hotspot.label}' before extracting words.")
        }

        val allowed = hotspot.extractableWordIds.toSet()
        val newlyAdded = event.wordIds
            .distinct()
            .filter { it in allowed && it !in current.collectedWordIds }
        if (newlyAdded.isEmpty()) {
            return ReductionResult(
                newState = current,
                logSummary = "",
                actionId = "extract_noop",
                recordInLog = false,
                stateMutated = false,
            )
        }

        val labels = newlyAdded.mapNotNull { scenario.wordById(it)?.text }
        val updatedPool = current.collectedWordIds + newlyAdded
        val next = current.copy(
            turnNumber = current.turnNumber + 1,
            inspectedHotspotIds = current.inspectedHotspotIds + hotspot.id,
            collectedWordIds = updatedPool,
            lastDispatchNote = "WORD BANK +${newlyAdded.size}: Collected ${labels.joinToString(
                ", ",
            )} (${updatedPool.size}/${scenario.totalExtractableWords}).",
        )
        return ReductionResult(
            newState = next,
            logSummary = "Extracted ${labels.joinToString(", ")} from ${hotspot.label}",
            actionId = "extract:${hotspot.id}",
        )
    }

    private fun reduceBlankWordAssigned(
        scenario: CaseScenario,
        current: CaseState,
        event: CaseEvent.BlankWordAssigned,
    ): ReductionResult {
        val panel = scenario.panelById(event.panelId)
            ?: return noop(current, "Unknown panel ${event.panelId}.")
        if (current.isPanelSolved(panel.id)) {
            return noop(current, "'${panel.title}' is already declassified and locked.")
        }
        val slotExists = panel.blanks.any { it.id == event.slotId }
        if (!slotExists) {
            return noop(current, "Unknown blank ${event.slotId}.")
        }
        if (current.isSlotLocked(event.slotId)) {
            return noop(current, "That blank is confirmed and locked.")
        }
        if (event.wordId != null && event.wordId !in current.collectedWordIds) {
            return noop(current, "Collect that word from a scene clue before placing it.")
        }

        val existing = current.placedWords[event.slotId]
        if (existing == event.wordId) {
            return ReductionResult(
                newState = current,
                logSummary = "",
                actionId = "place_noop",
                recordInLog = false,
                stateMutated = false,
            )
        }

        val updatedPlaced = if (event.wordId == null) {
            current.placedWords - event.slotId
        } else {
            current.placedWords + (event.slotId to event.wordId)
        }

        // Editing a blank clears stale Close/Wrong banner until player verifies again
        val updatedFeedback = current.panelFeedback - panel.id
        val wordLabel = event.wordId?.let { scenario.wordById(it)?.text }
        val note = if (wordLabel != null) {
            "PLACED [$wordLabel] into ${panel.title}."
        } else {
            "Cleared blank in ${panel.title}."
        }

        val next = current.copy(
            placedWords = updatedPlaced,
            panelFeedback = updatedFeedback,
            lastDispatchNote = note,
        )
        return ReductionResult(
            newState = next,
            logSummary = note,
            actionId = "place:${panel.id}:${event.slotId}",
            recordInLog = false,
        )
    }

    private fun reducePanelSubmitted(
        scenario: CaseScenario,
        current: CaseState,
        event: CaseEvent.PanelSubmitted,
    ): ReductionResult {
        val panel = scenario.panelById(event.panelId)
            ?: return noop(current, "Unknown panel ${event.panelId}.")
        if (current.isPanelSolved(panel.id)) {
            return noop(current, "'${panel.title}' is already declassified.")
        }
        if (!scenario.isPanelFilled(panel, current)) {
            return noop(current, "Fill every blank in '${panel.title}' before verifying.")
        }

        // Every verification counts as a turn and a submission, whatever the outcome.
        val submitted = current.copy(
            turnNumber = current.turnNumber + 1,
            totalSubmissions = current.totalSubmissions + 1,
        )
        val mistakes = scenario.countPanelMistakes(panel, current)
        if (mistakes == 0) return panelSolved(scenario, submitted, panel)

        val lock = partialLock(scenario, submitted, panel)
        val confirmedNote = lock.confirmedNote
        val confirmedLog = if (lock.newlyConfirmed > 0) " +${lock.newlyConfirmed} confirmed" else ""
        val locked = submitted.copy(lockedSlotIds = lock.lockedSlotIds)
        return if (mistakes <= 2) {
            ReductionResult(
                newState = locked.copy(
                    panelFeedback = locked.panelFeedback + (panel.id to PanelFeedbackStatus.CLOSE_TWO_OR_FEWER),
                    lastDispatchNote = confirmedNote ?: (
                        "CLOSE [${panel.title}]: 2 or fewer mistakes! Double-check your scene clues — no blank is " +
                            "pinpointed."
                    ),
                ),
                logSummary = "Verified ${panel.title}: CLOSE (2 or fewer mistakes)$confirmedLog",
                actionId = "panel_close:${panel.id}",
            )
        } else {
            ReductionResult(
                newState = locked.copy(
                    panelFeedback = locked.panelFeedback + (panel.id to PanelFeedbackStatus.WRONG_THREE_PLUS),
                    lastDispatchNote = confirmedNote ?: (
                        "REJECTED [${panel.title}]: 3 or more mistakes. Re-examine witness quotes and forensic scans."
                    ),
                ),
                logSummary = "Verified ${panel.title}: REJECTED (3+ mistakes)$confirmedLog",
                actionId = "panel_wrong:${panel.id}",
            )
        }
    }

    private class PartialLock(val lockedSlotIds: Set<String>, val newlyConfirmed: Int, val confirmedNote: String?)

    /**
     * Obra Dinn-style confirmation: once at least [MIN_GROUPS_TO_LOCK] groups (identity cards or prose
     * lines) of an unsolved panel are entirely right, those groups lock. Requiring several at once keeps
     * a single line from being brute-forced on its own.
     */
    private fun partialLock(scenario: CaseScenario, state: CaseState, panel: DeductionPanelSpec): PartialLock {
        val correct = scenario.correctGroups(panel, state)
        if (correct.size < MIN_GROUPS_TO_LOCK) return PartialLock(state.lockedSlotIds, 0, null)
        val newlyConfirmed = correct.count { group -> !group.all(state::isSlotLocked) }
        if (newlyConfirmed == 0) return PartialLock(state.lockedSlotIds, 0, null)
        val unit = if (panel.identityCards.isNotEmpty()) "CARD" else "LINE"
        val plural = if (newlyConfirmed == 1) unit else "${unit}S"
        val remaining = scenario.slotGroups(panel).size - correct.size
        return PartialLock(
            lockedSlotIds = state.lockedSlotIds + correct.flatten(),
            newlyConfirmed = newlyConfirmed,
            confirmedNote = "CONFIRMED ✓ [${panel.title}]: $newlyConfirmed $plural locked in — " +
                "$remaining still hold a mistake.",
        )
    }

    /** [submitted] already carries the incremented turn and submission counters. */
    private fun panelSolved(scenario: CaseScenario, submitted: CaseState, panel: DeductionPanelSpec): ReductionResult {
        val solvedState = submitted.copy(
            solvedPanelIds = submitted.solvedPanelIds + panel.id,
            panelFeedback = submitted.panelFeedback + (panel.id to PanelFeedbackStatus.SOLVED),
        )
        val solvedCount = solvedState.solvedPanelIds.size
        if (solvedCount < scenario.panels.size) {
            return ReductionResult(
                newState = solvedState.copy(
                    lastDispatchNote = "DECLASSIFIED ✓ [${panel.title}]: ${panel.solvedSummary}",
                ),
                logSummary = "Declassified ${panel.title} ($solvedCount/${scenario.panels.size})",
                actionId = "panel_solved:${panel.id}",
            )
        }

        val rank = rankForSubmissions(solvedState.totalSubmissions)
        return ReductionResult(
            newState = solvedState.copy(
                caseClosed = true,
                finalRank = rank,
                finalScore = solvedCount,
                verdictSummary = verdictSummary(scenario, rank, solvedState.totalSubmissions),
                lastDispatchNote = "CASE DECLASSIFIED — ${rank.grade}-RANK // ${rank.codeName}!",
            ),
            logSummary = "Declassified ${panel.title} -> CASE CLOSED (${rank.grade}-RANK)",
            actionId = "panel_solved_case_closed:${panel.id}",
        )
    }

    private companion object {
        const val MIN_GROUPS_TO_LOCK = 2
    }

    private fun rankForSubmissions(submissions: Int): CaseRank = when {
        submissions <= 4 -> CaseRank.S
        submissions <= 7 -> CaseRank.A
        else -> CaseRank.B
    }

    private fun verdictSummary(scenario: CaseScenario, rank: CaseRank, submissions: Int): String = buildString {
        appendLine("${rank.grade}-RANK // ${rank.codeName}")
        appendLine(
            "ALL ${scenario.panels.size}/${scenario.panels.size} PANELS DECLASSIFIED IN $submissions VERIFICATIONS",
        )
        scenario.panels.forEach { p ->
            appendLine("• ${p.title}: ${p.solvedSummary}")
        }
    }.trimEnd()

    private fun noop(state: CaseState, message: String): ReductionResult = ReductionResult(
        newState = state.copy(lastDispatchNote = message),
        logSummary = message,
        actionId = "noop",
        recordInLog = false,
        stateMutated = false,
    )
}
