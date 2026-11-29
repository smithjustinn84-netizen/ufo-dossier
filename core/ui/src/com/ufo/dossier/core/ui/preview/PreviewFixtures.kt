package com.ufo.dossier.core.ui.preview

import com.ufo.dossier.domain.engine.CaseEvent
import com.ufo.dossier.domain.engine.CaseReducer
import com.ufo.dossier.domain.model.BlankSlotSpec
import com.ufo.dossier.domain.model.CaseRank
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.DeductionPanelSpec
import com.ufo.dossier.domain.model.MiniPuzzleType
import com.ufo.dossier.domain.model.PanelFeedbackStatus
import com.ufo.dossier.domain.model.SceneHotspotSpec
import com.ufo.dossier.domain.model.TurnLogEntry
import com.ufo.dossier.domain.scenario.CuratedScenarioCatalog

/**
 * Deterministic game states for `@Preview` functions, built from the real curated scenarios so
 * every preview shows a state the game can actually reach (the word bank only holds words from
 * clues that were inspected, solved panels hold their expected words, and so on).
 *
 * Use these instead of hand-rolled `CaseState.copy(...)` calls. Each builder takes a scenario,
 * defaulting to the first case (Hangar 18), so the same stage can be previewed for any case.
 */
object PreviewFixtures {
    val catalog: CuratedScenarioCatalog = CuratedScenarioCatalog()
    private val reducer = CaseReducer()

    val hangar18: CaseScenario get() = catalog.all[0]
    val rendlesham: CaseScenario get() = catalog.all[1]
    val highPlains: CaseScenario get() = catalog.all[2]
    val pointPleasant: CaseScenario get() = catalog.all[3]
    val nimitz: CaseScenario get() = catalog.all[4]

    /** A case as it is first opened, intro already read. */
    fun fresh(scenario: CaseScenario = hangar18): CaseState = scenario.initialState().copy(introAcknowledged = true)

    /**
     * Part-way through EXPLORE: the first [inspectedCount] clues are examined and their words
     * collected; clues that need a lab scan are scanned only if [scanLocked] is false.
     */
    fun midInvestigation(
        scenario: CaseScenario = hangar18,
        inspectedCount: Int = scenario.allHotspots.size / 2,
        scanLocked: Boolean = true,
    ): CaseState {
        val inspected = scenario.allHotspots.take(inspectedCount)
        val scanned = if (scanLocked) emptyList() else inspected.filter { it.requiresScan }
        val unlocked = inspected.filter { !it.requiresScan || it in scanned }
        return fresh(scenario).copy(
            turnNumber = inspectedCount,
            inspectedHotspotIds = inspected.map { it.id }.toSet(),
            scannedHotspotIds = scanned.map { it.id }.toSet(),
            collectedWordIds = unlocked.flatMap { it.extractableWordIds }.distinct(),
        )
    }

    /**
     * The first clue matching [predicate], with EXPLORE advanced just far enough that it is inspected
     * (see [midInvestigation] for [scanLocked]) and its scene on screen. Pass the hotspot's id as the
     * selection to preview its inspection card.
     */
    fun inspectedHotspot(
        scenario: CaseScenario = hangar18,
        scanLocked: Boolean = true,
        predicate: (SceneHotspotSpec) -> Boolean = { true },
    ): Pair<SceneHotspotSpec, CaseState> {
        val index = scenario.allHotspots.indexOfFirst(predicate)
        require(index >= 0) { "No hotspot in ${scenario.id} matches the predicate" }
        val hotspot = scenario.allHotspots[index]
        val scene = scenario.scenes.first { hotspot in it.hotspots }
        return hotspot to midInvestigation(scenario, inspectedCount = index + 1, scanLocked = scanLocked)
            .copy(activeSceneId = scene.id)
    }

    /** Every clue examined, every scan run, every word collected: ready for DEDUCE. */
    fun readyToDeduce(scenario: CaseScenario = hangar18): CaseState = fresh(scenario).copy(
        turnNumber = scenario.allHotspots.size,
        inspectedHotspotIds = scenario.allHotspots.map { it.id }.toSet(),
        scannedHotspotIds = scenario.allHotspots.filter { it.requiresScan }.map { it.id }.toSet(),
        collectedWordIds = scenario.allHotspots.flatMap { it.extractableWordIds }.distinct(),
    )

    /**
     * DEDUCE with the first panel filled in and checked. [mistakes] blanks, taken from the start of
     * the panel, hold a wrong word: 0 solves the panel, 1–2 gives "close" feedback, 3 or more gives
     * "wrong" feedback. The check runs through [CaseReducer], so any cards it confirms are locked.
     */
    fun firstPanelChecked(scenario: CaseScenario = hangar18, mistakes: Int = 0): CaseState =
        panelChecked(scenario, scenario.panels.first(), placementsFor = { panel, base ->
            placements(panel, base, mistakes)
        })

    /**
     * DEDUCE with the first prose panel that has 3 or more lines (the forensic log) checked with
     * only its last line wrong: the reducer confirms and locks the other lines.
     */
    fun panelPartlyConfirmed(scenario: CaseScenario = hangar18): CaseState {
        val panel = scenario.panels.first { it.proseLines.size >= 3 }
        return panelChecked(scenario, panel, placementsFor = { p, base ->
            val lastLine = scenario.slotGroups(p).last().toSet()
            val correct = p.blanks.associate { it.id to it.expectedWordIds.first() }
            correct + p.blanks.filter { it.id in lastLine }.associate { blank -> blank.id to decoyFor(p, blank, base) }
        })
    }

    private fun panelChecked(
        scenario: CaseScenario,
        panel: DeductionPanelSpec,
        placementsFor: (DeductionPanelSpec, CaseState) -> Map<String, String>,
    ): CaseState {
        val base = readyToDeduce(scenario)
        val filled = base.copy(placedWords = placementsFor(panel, base))
        return reducer.reduce(scenario, filled, CaseEvent.PanelSubmitted(panel.id)).newState
    }

    /** DEDUCE with the first panel part-filled (half its blanks hold their expected word), not yet checked. */
    fun firstPanelPartFilled(scenario: CaseScenario = hangar18): CaseState {
        val base = readyToDeduce(scenario)
        val panel = scenario.panels.first()
        val half = panel.blanks.take((panel.blanks.size / 2).coerceAtLeast(1))
        return base.copy(placedWords = half.associate { it.id to it.expectedWordIds.first() })
    }

    /** Every panel solved and the case declassified with [rank]. */
    fun closed(scenario: CaseScenario = hangar18, rank: CaseRank = CaseRank.S): CaseState {
        val base = readyToDeduce(scenario)
        val submissions = when (rank) {
            CaseRank.S -> scenario.panels.size
            CaseRank.A -> 6
            CaseRank.B -> 9
        }
        return base.copy(
            placedWords = scenario.panels.flatMap { panel ->
                panel.blanks.map { it.id to it.expectedWordIds.first() }
            }.toMap(),
            panelFeedback = scenario.panels.associate { it.id to PanelFeedbackStatus.SOLVED },
            solvedPanelIds = scenario.panels.map { it.id }.toSet(),
            totalSubmissions = submissions,
            caseClosed = true,
            finalRank = rank,
            finalScore = scenario.panels.size,
            // Same text CaseReducer writes when the last panel is solved.
            verdictSummary = buildString {
                appendLine("${rank.grade}-RANK // ${rank.codeName}")
                appendLine(
                    "ALL ${scenario.panels.size}/${scenario.panels.size} PANELS DECLASSIFIED IN $submissions VERIFICATIONS",
                )
                scenario.panels.forEach { appendLine("• ${it.title}: ${it.solvedSummary}") }
            }.trimEnd(),
            lastDispatchNote = "CASE DECLASSIFIED — ${rank.grade}-RANK // ${rank.codeName}!",
        )
    }

    /** One case of each archive status: in progress, declassified, new. */
    fun mixedArchive(): Map<String, CaseState> = mapOf(
        hangar18.id to midInvestigation(hangar18),
        rendlesham.id to closed(rendlesham, CaseRank.A),
    )

    /** The first hotspot in the catalog whose lab bench runs [type]. */
    fun hotspotWithPuzzle(type: MiniPuzzleType): SceneHotspotSpec = catalog.all.asSequence()
        .flatMap { it.allHotspots }
        .first { it.benchPuzzle?.type == type }

    /** A short investigation timeline for the notes sheet. */
    fun turnLogs(scenario: CaseScenario = hangar18, count: Int = 4): List<TurnLogEntry> =
        scenario.allHotspots.take(count).mapIndexed { index, hotspot ->
            TurnLogEntry(
                id = index.toLong() + 1,
                caseId = scenario.id,
                turnNumber = index + 1,
                actionId = "inspect_${hotspot.id}",
                summary = "Examined ${hotspot.label}",
                timestampMillis = PREVIEW_EPOCH_MILLIS + index * 60_000L,
            )
        }

    private fun placements(panel: DeductionPanelSpec, state: CaseState, mistakes: Int): Map<String, String> {
        val correct = panel.blanks.associate { it.id to it.expectedWordIds.first() }
        if (mistakes == 0) return correct
        val wrongTargets = panel.blanks.take(mistakes.coerceAtMost(panel.blanks.size))
        return correct + wrongTargets.associate { blank -> blank.id to decoyFor(panel, blank, state) }
    }

    /** A collected word of [blank]'s category that answers nothing in [panel]: what a player would misplace. */
    private fun decoyFor(panel: DeductionPanelSpec, blank: BlankSlotSpec, state: CaseState): String {
        val answers = panel.blanks.flatMap { it.expectedWordIds }.toSet()
        val sameCategory = state.collectedWordIds.filter { wordId ->
            catalog.all.firstNotNullOfOrNull { it.wordById(wordId) }?.category == blank.hintCategory
        }
        return sameCategory.firstOrNull { it !in answers }
            ?: sameCategory.firstOrNull { it !in blank.expectedWordIds }
            ?: state.collectedWordIds.first { it !in blank.expectedWordIds }
    }

    // 1994-07-04 12:00 UTC: fixed so previews never depend on the clock.
    private const val PREVIEW_EPOCH_MILLIS = 773_323_200_000L
}
