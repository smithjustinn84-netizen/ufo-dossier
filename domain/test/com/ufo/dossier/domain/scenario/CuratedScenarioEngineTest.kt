package com.ufo.dossier.domain.scenario

import com.ufo.dossier.domain.engine.CaseEvent
import com.ufo.dossier.domain.engine.CaseReducer
import com.ufo.dossier.domain.model.CaseRank
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.HotspotKind
import com.ufo.dossier.domain.model.MiniPuzzleType
import com.ufo.dossier.domain.model.PanelFeedbackStatus
import com.ufo.dossier.domain.model.PanelSegment
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CuratedScenarioEngineTest {

    private val catalog = CuratedScenarioCatalog()
    private val reducer = CaseReducer()

    @Test
    fun allScenariosHaveConsistentHotspotsWordPoolsPanelsAndSpoilerFreeText() {
        val scenarios = catalog.all
        assertEquals(5, scenarios.size)
        assertEquals(scenarios.size, scenarios.map { it.id }.toSet().size)

        scenarios.forEach { scenario ->
            assertEquals(3, scenario.scenes.size, "Expected 3 freeze-frame scenes in ${scenario.id}")
            assertEquals(3, scenario.panels.size, "Expected 3 deduction panels in ${scenario.id}")

            val wordIds = scenario.wordPool.map { it.id }.toSet()
            assertEquals(scenario.wordPool.size, wordIds.size, "Duplicate word IDs in ${scenario.id}")

            val extractableAcrossScenes = mutableSetOf<String>()
            scenario.scenes.forEach { scene ->
                assertTrue(scene.hotspots.isNotEmpty(), "Empty scene ${scene.id}")
                scene.hotspots.forEach { hs ->
                    assertTrue(hs.xFraction in 0.05f..0.95f, "xFraction out of bounds on ${hs.id}")
                    assertTrue(hs.yFraction in 0.05f..0.95f, "yFraction out of bounds on ${hs.id}")
                    assertFalse('#' in hs.summaryText, "Hashtag leaked in ${hs.id}")
                    hs.scannedText?.let { assertFalse('#' in it, "Hashtag leaked in scannedText of ${hs.id}") }
                    hs.extractableWordIds.forEach { wId ->
                        assertTrue(wId in wordIds, "Hotspot ${hs.id} extracts unknown word $wId")
                        extractableAcrossScenes += wId
                    }
                    hs.wordMarks.forEach { mark ->
                        assertTrue(
                            mark.wordId in hs.extractableWordIds,
                            "Mark ${mark.wordId} is not a word of ${hs.id}",
                        )
                        assertTrue(
                            mark.x >= 0f && mark.x + mark.width <= 1f,
                            "Mark ${mark.wordId} leaves the image horizontally",
                        )
                        assertTrue(
                            mark.y >= 0f && mark.y + mark.height <= 1f,
                            "Mark ${mark.wordId} leaves the image vertically",
                        )
                    }
                    assertTrue(hs.outlines.isNotEmpty(), "Hotspot ${hs.id} has no shaped clue outlines")
                    hs.outlines.forEachIndexed { outlineIdx, outline ->
                        val minPts = if (outline.closed) 3 else 2
                        assertTrue(
                            outline.points.size >= minPts,
                            "Outline $outlineIdx on ${hs.id} has too few points (${outline.points.size})",
                        )
                        outline.points.forEach { pt ->
                            assertTrue(pt.x in 0f..1f, "Outline $outlineIdx x=${pt.x} out of bounds on ${hs.id}")
                            assertTrue(pt.y in 0f..1f, "Outline $outlineIdx y=${pt.y} out of bounds on ${hs.id}")
                        }
                    }
                    hs.benchPuzzle?.let { puzzle ->
                        if (puzzle.type == MiniPuzzleType.CIPHER_TUMBLER) {
                            val wheel = (puzzle.rotorCharset.uppercase() + puzzle.cipherCode.uppercase()).toSet()
                            assertTrue(wheel.size <= 7, "Cipher wheel too big (${wheel.size}) on ${hs.id}")
                        }
                    }
                }
            }

            // Every word in the pool must be collectable from at least one hotspot
            val unreachableWords = wordIds - extractableAcrossScenes
            assertTrue(unreachableWords.isEmpty(), "Unreachable words in ${scenario.id}: $unreachableWords")

            // Every panel blank must match segments and point to valid word IDs
            scenario.panels.forEach { panel ->
                val declaredBlanks = panel.blanks.map { it.id }.toSet()
                assertEquals(panel.blanks.size, declaredBlanks.size, "Duplicate blank IDs in ${panel.id}")
                panel.blanks.forEach { blank ->
                    assertTrue(blank.expectedWordIds.isNotEmpty(), "Blank ${blank.id} has no expected word")
                    assertTrue(blank.expectedWordIds.all { it in wordIds }, "Blank ${blank.id} references unknown word")
                }

                val referencedBlanks = (
                    panel.identityCards.flatMap { it.segments } +
                        panel.proseLines.flatten()
                ).filterIsInstance<PanelSegment.Blank>().map { it.slotId }.toSet()
                assertEquals(declaredBlanks, referencedBlanks, "Segment/blank mismatch in ${panel.id}")
            }
        }
    }

    @Test
    fun arroyoFreezeFrameExtractsVisualCluesDirectlyFromSceneImage() {
        val scenario = catalog.byId(CaseIds.HANGAR_18)
        val arroyo = scenario.sceneById("scene_h18_arroyo")!!
        assertEquals("scene_arroyo_freeze_frame", arroyo.sceneAssetKey)

        val visualHotspots = arroyo.hotspots.filter { it.kind == HotspotKind.VISUAL }
        assertEquals(2, visualHotspots.size)
        val craftSpot = arroyo.hotspots.first { it.id == "hs_h18_craft_visual" }
        assertEquals(listOf("w_h18_oblate_craft"), craftSpot.extractableWordIds)

        var state = scenario.initialState()
        state = reducer.reduce(scenario, state, CaseEvent.HotspotInspected(craftSpot.id)).newState
        state = reducer.reduce(
            scenario,
            state,
            CaseEvent.WordsExtracted(craftSpot.id, craftSpot.extractableWordIds),
        ).newState
        assertTrue("w_h18_oblate_craft" in state.collectedWordIds)
        assertTrue(scenario.isHotspotComplete(craftSpot, state))
    }

    @Test
    fun twoOrFewerFeedbackDistinguishesWrongCloseAndSolvedDeterministically() {
        val scenario = catalog.byId(CaseIds.HANGAR_18)
        var state = collectAllWordsInScenario(scenario)
        val identities = scenario.panelById("panel_h18_identities")!!

        // Fill all 6 blanks with the wrong word (6 mistakes >= 3 -> WRONG_THREE_PLUS)
        val wrongWord = "w_h18_weather_balloon"
        identities.blanks.forEach { blank ->
            state = reducer.reduce(
                scenario,
                state,
                CaseEvent.BlankWordAssigned(identities.id, blank.id, wrongWord),
            ).newState
        }
        val wrongSubmit = reducer.reduce(scenario, state, CaseEvent.PanelSubmitted(identities.id))
        state = wrongSubmit.newState
        assertEquals(PanelFeedbackStatus.WRONG_THREE_PLUS, state.feedbackFor(identities.id))
        assertFalse(state.isPanelSolved(identities.id))

        // Fix 4 of 6 blanks (leaving exactly 2 mistakes -> CLOSE_TWO_OR_FEWER!)
        identities.blanks.take(4).forEach { blank ->
            state = reducer.reduce(
                scenario,
                state,
                CaseEvent.BlankWordAssigned(identities.id, blank.id, blank.expectedWordIds.first()),
            ).newState
        }
        // Editing resets previous banner back to UNCHECKED until verified again
        assertEquals(PanelFeedbackStatus.UNCHECKED, state.feedbackFor(identities.id))

        val closeSubmit = reducer.reduce(scenario, state, CaseEvent.PanelSubmitted(identities.id))
        state = closeSubmit.newState
        assertEquals(PanelFeedbackStatus.CLOSE_TWO_OR_FEWER, state.feedbackFor(identities.id))
        assertFalse(state.isPanelSolved(identities.id))

        // Fix remaining 2 blanks (0 mistakes -> SOLVED!)
        identities.blanks.drop(4).forEach { blank ->
            state = reducer.reduce(
                scenario,
                state,
                CaseEvent.BlankWordAssigned(identities.id, blank.id, blank.expectedWordIds.first()),
            ).newState
        }
        val solvedSubmit = reducer.reduce(scenario, state, CaseEvent.PanelSubmitted(identities.id))
        state = solvedSubmit.newState
        assertEquals(PanelFeedbackStatus.SOLVED, state.feedbackFor(identities.id))
        assertTrue(state.isPanelSolved(identities.id))
    }

    @Test
    fun forensicHotspotsRequireScanBeforeWordExtraction() {
        val scenario = catalog.byId(CaseIds.HANGAR_18)
        var state = scenario.initialState()
        val floppyHotspot = scenario.hotspotById("hs_h18_floppy_scan")!!.second

        // Attempting to extract words before scanning must be rejected
        val blocked = reducer.reduce(
            scenario,
            state,
            CaseEvent.WordsExtracted(floppyHotspot.id, floppyHotspot.extractableWordIds),
        )
        assertFalse(blocked.stateMutated)
        assertTrue(blocked.newState.collectedWordIds.isEmpty())

        // Completing Lab scan unlocks words
        state = reducer.reduce(scenario, state, CaseEvent.HotspotScanCompleted(floppyHotspot.id)).newState
        assertTrue(floppyHotspot.id in state.scannedHotspotIds)

        state = reducer.reduce(
            scenario,
            state,
            CaseEvent.WordsExtracted(floppyHotspot.id, floppyHotspot.extractableWordIds),
        ).newState
        assertTrue("w_h18_project_aquarius" in state.collectedWordIds)
    }

    @Test
    fun allCuratedScenariosReachSRankWhenSolvedCleanly() {
        catalog.all.forEach { scenario ->
            var state = collectAllWordsInScenario(scenario)
            assertEquals(scenario.totalExtractableWords, state.collectedWordIds.size)

            scenario.panels.forEach { panel ->
                panel.blanks.forEach { blank ->
                    state = reducer.reduce(
                        scenario,
                        state,
                        CaseEvent.BlankWordAssigned(panel.id, blank.id, blank.expectedWordIds.first()),
                    ).newState
                }
                state = reducer.reduce(scenario, state, CaseEvent.PanelSubmitted(panel.id)).newState
                assertTrue(state.isPanelSolved(panel.id), "Expected ${panel.id} solved in ${scenario.id}")
            }

            assertTrue(state.caseClosed, "Expected ${scenario.id} closed after all 3 panels solved")
            assertEquals(CaseRank.S, state.finalRank, "Expected S-Rank for clean 3-submission solve of ${scenario.id}")
            assertEquals(3, state.finalScore)
            assertEquals(3, state.totalSubmissions)
        }
    }

    @Test
    fun pointPleasantCryptidScenarioHasDistinctSceneAssetsAndScanGating() {
        val scenario = catalog.byId(CaseIds.POINT_PLEASANT)
        assertEquals("67-PP4", scenario.caseCode)
        assertEquals("scene_point_pleasant_cover", scenario.initialSceneAssetKey)
        assertEquals(
            listOf("scene_pp_tnt_freeze", "scene_pp_bridge_freeze", "scene_pp_newsroom_freeze"),
            scenario.scenes.map { it.sceneAssetKey },
        )
        assertTrue(
            scenario.allHotspots.flatMap { it.wordMarks }.size >= 8,
            "Expected diegetic SceneWordMarks across Point Pleasant freeze-frame scenes",
        )

        var state = scenario.initialState()
        val scalesSpot = scenario.hotspotById("hs_pp_scales_scan")!!.second
        val blocked = reducer.reduce(
            scenario,
            state,
            CaseEvent.WordsExtracted(scalesSpot.id, scalesSpot.extractableWordIds),
        )
        assertFalse(blocked.stateMutated)

        state = reducer.reduce(scenario, state, CaseEvent.HotspotScanCompleted(scalesSpot.id)).newState
        state = reducer.reduce(
            scenario,
            state,
            CaseEvent.WordsExtracted(scalesSpot.id, scalesSpot.extractableWordIds),
        ).newState
        assertTrue("w_pp_phosphor_scales" in state.collectedWordIds)
        assertTrue("w_pp_barred_owl" in state.collectedWordIds)
    }

    @Test
    fun nimitzStrikeGroupScenarioGatesCarrierTelemetryScansAndIncludesRealElements() {
        val scenario = catalog.byId(CaseIds.NIMITZ_STRIKE_GROUP)
        assertEquals("04-CSG11", scenario.caseCode)

        val wordTexts = scenario.wordPool.map { it.text }.toSet()
        assertTrue("40-FT TIC TAC" in wordTexts)
        assertTrue("GIMBAL ROTATION" in wordTexts)
        assertTrue("GO FAST TRACK" in wordTexts)
        assertTrue("USS NIMITZ" in wordTexts)
        assertTrue("AATIP VAULT" in wordTexts)

        var state = scenario.initialState()
        val gimbalSpot = scenario.hotspotById("hs_nm_atflir_scan")!!.second
        val blocked = reducer.reduce(
            scenario,
            state,
            CaseEvent.WordsExtracted(gimbalSpot.id, gimbalSpot.extractableWordIds),
        )
        assertFalse(blocked.stateMutated)

        state = reducer.reduce(scenario, state, CaseEvent.HotspotScanCompleted(gimbalSpot.id)).newState
        state = reducer.reduce(
            scenario,
            state,
            CaseEvent.WordsExtracted(gimbalSpot.id, gimbalSpot.extractableWordIds),
        ).newState
        assertTrue("w_nm_gimbal_rotation" in state.collectedWordIds)
    }

    @Test
    fun everyCategoryOffersAtLeastTwoDecoysBeyondItsAnswers() {
        val shortfalls = catalog.all.flatMap { scenario ->
            val extractable = scenario.allHotspots.flatMap { it.extractableWordIds }.toSet()
            val blanks = scenario.panels.flatMap { it.blanks }
            blanks.mapNotNull { it.hintCategory }.toSet().mapNotNull { category ->
                val answers = blanks.filter { it.hintCategory == category }.flatMap { it.expectedWordIds }.toSet()
                val offered = scenario.wordPool.count { it.category == category && it.id in extractable }
                "${scenario.id} ${category.shortTag}: $offered words for ${answers.size} answers"
                    .takeIf { offered < answers.size + 2 }
            }
        }
        assertTrue(shortfalls.isEmpty(), "Categories need at least 2 decoys:\n${shortfalls.joinToString("\n")}")
    }

    @Test
    fun everyExtractableWordCanBeTappedInClueTextOrScene() {
        catalog.all.forEach { scenario ->
            scenario.allHotspots.forEach { hs ->
                val text = listOfNotNull(hs.summaryText, hs.scannedText).joinToString(" ").uppercase()
                val marked = hs.wordMarks.map { it.wordId }.toSet()
                hs.extractableWordIds.forEach { wId ->
                    val word = scenario.wordById(wId)!!.text.uppercase()
                    assertTrue(
                        word in text || wId in marked,
                        "${hs.id}: '$word' appears neither in its clue text nor as a scene mark",
                    )
                }
            }
        }
    }

    private fun collectAllWordsInScenario(scenario: CaseScenario): CaseState {
        var state = scenario.initialState()
        scenario.scenes.forEach { scene ->
            state = reducer.reduce(scenario, state, CaseEvent.SceneSelected(scene.id)).newState
            scene.hotspots.forEach { hs ->
                state = reducer.reduce(scenario, state, CaseEvent.HotspotInspected(hs.id)).newState
                if (hs.requiresScan) {
                    state = reducer.reduce(scenario, state, CaseEvent.HotspotScanCompleted(hs.id)).newState
                }
                if (hs.extractableWordIds.isNotEmpty()) {
                    state = reducer.reduce(
                        scenario,
                        state,
                        CaseEvent.WordsExtracted(hs.id, hs.extractableWordIds),
                    ).newState
                }
            }
        }
        return state
    }
}
