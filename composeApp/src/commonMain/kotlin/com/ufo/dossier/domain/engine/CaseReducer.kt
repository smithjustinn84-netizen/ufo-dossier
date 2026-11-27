package com.ufo.dossier.domain.engine

import com.ufo.dossier.domain.model.CaseRank
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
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

    fun reduce(
        scenario: CaseScenario,
        current: CaseState,
        event: CaseEvent,
    ): ReductionResult {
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
            lastDispatchNote = "SCAN COMPLETE [${hotspot.label}]: Forensic findings unlocked — tap glowing words to add to your Word Bank!",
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
            lastDispatchNote = "WORD BANK +${newlyAdded.size}: Collected ${labels.joinToString(", ")} (${updatedPool.size}/${scenario.totalExtractableWords}).",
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

        val mistakes = scenario.countPanelMistakes(panel, current)
        val nextSubmissions = current.totalSubmissions + 1
        val nextTurn = current.turnNumber + 1

        return when {
            mistakes == 0 -> {
                val nextSolved = current.solvedPanelIds + panel.id
                val allSolved = nextSolved.size >= scenario.panels.size
                val updatedFeedback = current.panelFeedback + (panel.id to PanelFeedbackStatus.SOLVED)

                if (allSolved) {
                    val rank = when {
                        nextSubmissions <= 4 -> CaseRank.S
                        nextSubmissions <= 7 -> CaseRank.A
                        else -> CaseRank.B
                    }
                    val verdict = buildString {
                        appendLine("${rank.grade}-RANK // ${rank.codeName}")
                        appendLine("ALL ${scenario.panels.size}/${scenario.panels.size} PANELS DECLASSIFIED IN $nextSubmissions VERIFICATIONS")
                        scenario.panels.forEach { p ->
                            appendLine("• ${p.title}: ${p.solvedSummary}")
                        }
                    }.trimEnd()

                    val closed = current.copy(
                        turnNumber = nextTurn,
                        totalSubmissions = nextSubmissions,
                        solvedPanelIds = nextSolved,
                        panelFeedback = updatedFeedback,
                        caseClosed = true,
                        finalRank = rank,
                        finalScore = nextSolved.size,
                        verdictSummary = verdict,
                        lastDispatchNote = "CASE DECLASSIFIED — ${rank.grade}-RANK // ${rank.codeName}!",
                    )
                    ReductionResult(
                        newState = closed,
                        logSummary = "Declassified ${panel.title} -> CASE CLOSED (${rank.grade}-RANK)",
                        actionId = "panel_solved_case_closed:${panel.id}",
                    )
                } else {
                    val solved = current.copy(
                        turnNumber = nextTurn,
                        totalSubmissions = nextSubmissions,
                        solvedPanelIds = nextSolved,
                        panelFeedback = updatedFeedback,
                        lastDispatchNote = "DECLASSIFIED ✓ [${panel.title}]: ${panel.solvedSummary}",
                    )
                    ReductionResult(
                        newState = solved,
                        logSummary = "Declassified ${panel.title} (${nextSolved.size}/${scenario.panels.size})",
                        actionId = "panel_solved:${panel.id}",
                    )
                }
            }

            mistakes <= 2 -> {
                val close = current.copy(
                    turnNumber = nextTurn,
                    totalSubmissions = nextSubmissions,
                    panelFeedback = current.panelFeedback + (panel.id to PanelFeedbackStatus.CLOSE_TWO_OR_FEWER),
                    lastDispatchNote = "CLOSE [${panel.title}]: 2 or fewer mistakes! Double-check your scene clues — no blank is pinpointed.",
                )
                ReductionResult(
                    newState = close,
                    logSummary = "Verified ${panel.title}: CLOSE (2 or fewer mistakes)",
                    actionId = "panel_close:${panel.id}",
                )
            }

            else -> {
                val wrong = current.copy(
                    turnNumber = nextTurn,
                    totalSubmissions = nextSubmissions,
                    panelFeedback = current.panelFeedback + (panel.id to PanelFeedbackStatus.WRONG_THREE_PLUS),
                    lastDispatchNote = "REJECTED [${panel.title}]: 3 or more mistakes. Re-examine witness quotes and forensic scans.",
                )
                ReductionResult(
                    newState = wrong,
                    logSummary = "Verified ${panel.title}: REJECTED (3+ mistakes)",
                    actionId = "panel_wrong:${panel.id}",
                )
            }
        }
    }

    private fun noop(state: CaseState, message: String): ReductionResult =
        ReductionResult(
            newState = state.copy(lastDispatchNote = message),
            logSummary = message,
            actionId = "noop",
            recordInLog = false,
            stateMutated = false,
        )
}
