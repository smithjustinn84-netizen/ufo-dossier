package com.ufo.dossier.domain.puzzle

import com.ufo.dossier.domain.model.MiniPuzzleType
import com.ufo.dossier.domain.model.PatchCellSpec
import com.ufo.dossier.domain.model.PatchPortSpec
import com.ufo.dossier.domain.model.PatchTileKind
import com.ufo.dossier.domain.model.SignalPatchbaySpec
import com.ufo.dossier.domain.scenario.CuratedScenarioCatalog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LabPuzzleLogicTest {

    private val catalog = CuratedScenarioCatalog()

    @Test
    fun allSevenInstrumentsAppearAtLeastTwiceAcrossAnthologyWithZeroDuplicatesPerCase() {
        val typeCounts = mutableMapOf<MiniPuzzleType, Int>()

        catalog.all.forEach { scenario ->
            val puzzlesInCase = scenario.allHotspots.mapNotNull { it.benchPuzzle }
            val uniqueTypes = puzzlesInCase.map { it.type }.toSet()
            assertEquals(
                puzzlesInCase.size,
                uniqueTypes.size,
                "Duplicate mini-game instrument found in ${scenario.id}: ${puzzlesInCase.map { it.type }}",
            )
            puzzlesInCase.forEach { puzzle ->
                typeCounts[puzzle.type] = (typeCounts[puzzle.type] ?: 0) + 1
            }
        }

        MiniPuzzleType.entries.forEach { type ->
            val count = typeCounts[type] ?: 0
            assertTrue(
                count >= 2,
                "Expected instrument $type to appear at least twice across the anthology (got $count)",
            )
        }
    }

    @Test
    fun allSpectrometerPuzzlesHaveExactUniqueSolutions() {
        val spectrometers = catalog.all
            .flatMap { it.allHotspots }
            .filter { it.benchPuzzle?.type == MiniPuzzleType.SPECTROMETER }

        assertEquals(2, spectrometers.size)

        spectrometers.forEach { hs ->
            val spec = assertNotNull(hs.benchPuzzle?.spectrometer, "Missing SpectrometerSpec on ${hs.id}")

            // Starts unsolved at zero
            val initialEval = LabPuzzleLogic.evaluateSpectrometer(List(spec.coilEffects.size) { 0 }, spec)
            assertFalse(initialEval.isSolved, "Spectrometer ${hs.id} should not start solved")

            // Declared solution solves cleanly
            val solvedEval = LabPuzzleLogic.evaluateSpectrometer(spec.solutionCoils, spec)
            assertTrue(solvedEval.isSolved, "Declared solution failed on ${hs.id}: deltas=${solvedEval.channelDeltas}")

            // Brute-force verify uniqueness over entire discrete coil space
            var solutionCount = 0
            val max = spec.maxCoilStep
            val coils = IntArray(spec.coilEffects.size)
            fun search(idx: Int) {
                if (idx == coils.size) {
                    if (LabPuzzleLogic.evaluateSpectrometer(coils.toList(), spec).isSolved) {
                        solutionCount++
                    }
                    return
                }
                for (step in 0..max) {
                    coils[idx] = step
                    search(idx + 1)
                }
            }
            search(0)
            assertEquals(1, solutionCount, "Expected unique spectrometer solution on ${hs.id}, found $solutionCount")
        }
    }

    @Test
    fun allSignalPatchbayPuzzlesStartUnsolvedAndSolveCleanlyWithoutShorts() {
        val patchbays = catalog.all
            .flatMap { it.allHotspots }
            .filter { it.benchPuzzle?.type == MiniPuzzleType.SIGNAL_PATCHBAY }

        assertEquals(2, patchbays.size)

        patchbays.forEach { hs ->
            val spec = assertNotNull(hs.benchPuzzle?.patchbay, "Missing SignalPatchbaySpec on ${hs.id}")
            assertEquals(spec.rows * spec.cols, spec.cells.size, "Grid cell count mismatch on ${hs.id}")

            val initialEval = LabPuzzleLogic.evaluateSignalPatchbay(spec.cells.map { it.initialRotation }, spec)
            assertFalse(initialEval.isSolved, "Patchbay ${hs.id} should not start solved")

            val solvedEval = LabPuzzleLogic.evaluateSignalPatchbay(spec.cells.map { it.solvedRotation }, spec)
            assertTrue(
                solvedEval.shortCircuitCells.isEmpty(),
                "Solved patchbay ${hs.id} has short circuits: ${solvedEval.shortCircuitCells}",
            )
            assertEquals(
                solvedEval.totalCheckpoints,
                solvedEval.energizedCheckpoints.size,
                "Missed checkpoints on ${hs.id}",
            )
            assertEquals(spec.outputs.size, solvedEval.satisfiedOutputs.size, "Unsatisfied outputs on ${hs.id}")
            assertTrue(solvedEval.isSolved, "Solved patchbay ${hs.id} failed evaluation")
        }
    }

    @Test
    fun patchbayDetectsBusShortOnNonBridgeCollisionAndIsolatesOnBridge() {
        // 1x2 board where Amber enters (0,0)W and Teal enters (0,1)E into straight tiles -> BUS SHORT!
        val shortBoard = SignalPatchbaySpec(
            rows = 1,
            cols = 2,
            cells = listOf(
                PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 0, solvedRotation = 0),
                PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 0, solvedRotation = 0),
            ),
            inputs = listOf(
                PatchPortSpec(0, 0, side = 3, channel = 0),
                PatchPortSpec(0, 1, side = 1, channel = 1),
            ),
            outputs = emptyList(),
        )
        val shortEval = LabPuzzleLogic.evaluateSignalPatchbay(listOf(0, 0), shortBoard)
        assertEquals(setOf(0, 1), shortEval.shortCircuitCells)
        assertFalse(shortEval.isSolved)

        // Single BRIDGE cell with Amber entering N(0) and Teal entering W(3) -> NO SHORT!
        val bridgeBoard = SignalPatchbaySpec(
            rows = 1,
            cols = 1,
            cells = listOf(PatchCellSpec(PatchTileKind.BRIDGE, locked = true)),
            inputs = listOf(
                PatchPortSpec(0, 0, side = 0, channel = 0),
                PatchPortSpec(0, 0, side = 3, channel = 1),
            ),
            outputs = listOf(
                PatchPortSpec(0, 0, side = 2, channel = 0),
                PatchPortSpec(0, 0, side = 1, channel = 1),
            ),
        )
        val bridgeEval = LabPuzzleLogic.evaluateSignalPatchbay(listOf(0), bridgeBoard)
        assertTrue(bridgeEval.shortCircuitCells.isEmpty())
        assertTrue(bridgeEval.isSolved)
    }

    @Test
    fun allRadarTriangulatorPuzzlesLockTrueTargetsAndFlagDecoys() {
        val radars = catalog.all
            .flatMap { it.allHotspots }
            .filter { it.benchPuzzle?.type == MiniPuzzleType.RADAR_TRIANGULATOR }

        assertEquals(3, radars.size)

        radars.forEach { hs ->
            val spec = assertNotNull(hs.benchPuzzle?.radar, "Missing RadarTriangulationSpec on ${hs.id}")
            assertEquals(3, spec.stations.size, "Expected 3 radar stations on ${hs.id}")

            for (stage in 0 until spec.stages) {
                val target = assertNotNull(
                    spec.blips.firstOrNull { it.isTarget && it.stage == stage },
                    "Missing target blip for stage $stage on ${hs.id}",
                )
                val exactBearings = spec.stations.map { st ->
                    LabPuzzleLogic.bearingDegrees(st.x, st.y, target.x, target.y)
                }
                val lockEval = LabPuzzleLogic.evaluateRadarTriangulation(exactBearings, spec, stage)
                assertTrue(lockEval.isTargetLocked, "Expected target lock on ${hs.id} stage $stage")
                assertNull(lockEval.falseLockDecoyLabel)

                // Pointing all 3 stations at the first decoy must NOT unlock and must flag decoy
                val decoy = assertNotNull(spec.blips.firstOrNull { !it.isTarget }, "Expected decoy blip on ${hs.id}")
                val decoyBearings = spec.stations.map { st ->
                    LabPuzzleLogic.bearingDegrees(st.x, st.y, decoy.x, decoy.y)
                }
                val decoyEval = LabPuzzleLogic.evaluateRadarTriangulation(decoyBearings, spec, stage)
                assertFalse(decoyEval.isTargetLocked, "Decoy must not unlock ${hs.id}")
                assertEquals(decoy.label, decoyEval.falseLockDecoyLabel)
            }
        }
    }

    @Test
    fun cipherMastermindHandlesExactShiftedAndDuplicateGlyphsCorrectly() {
        val exact = LabPuzzleLogic.evaluateCipherAttempt("9S41", "9S41")
        assertTrue(exact.isSolved)
        assertEquals(4, exact.exactMatches)
        assertEquals(0, exact.shiftedMatches)

        val allShifted = LabPuzzleLogic.evaluateCipherAttempt("14S9", "9S41")
        assertFalse(allShifted.isSolved)
        assertEquals(0, allShifted.exactMatches)
        assertEquals(4, allShifted.shiftedMatches)

        val dupes = LabPuzzleLogic.evaluateCipherAttempt("1112", "1222")
        assertFalse(dupes.isSolved)
        assertEquals(2, dupes.exactMatches) // pos 0 ('1') and pos 3 ('2')
        assertEquals(0, dupes.shiftedMatches) // remaining guess has '1','1' vs target '2','2'
    }

    @Test
    fun frameScrubberPhantomPeaksNeverUnlockWhileTrueTargetLocks() {
        val scrubbers = catalog.all
            .flatMap { it.allHotspots }
            .filter { it.benchPuzzle?.type == MiniPuzzleType.FRAME_SCRUBBER }

        assertEquals(3, scrubbers.size)

        scrubbers.forEach { hs ->
            val p = assertNotNull(hs.benchPuzzle)
            assertTrue(p.phantomFrames.isNotEmpty(), "Expected phantom frames on ${hs.id}")

            // True target locks
            val trueEval = LabPuzzleLogic.evaluateFrameScrubber(
                frame = p.targetFrame,
                focus = p.targetTertiary,
                contrast = p.targetSecondary,
                targetFrame = p.targetFrame,
                targetFocus = p.targetTertiary,
                targetContrast = p.targetSecondary,
                phantomFrames = p.phantomFrames,
                difficulty = p.difficulty,
            )
            assertTrue(trueEval.isLocked, "Expected optical lock on ${hs.id}")
            assertTrue(trueEval.clarity >= 0.95f)

            // Every phantom frame stays unlocked even at optimal phantom settings
            p.phantomFrames.forEachIndexed { idx, pFrame ->
                val pFocus = (1f - p.targetTertiary + idx * 0.14f).coerceIn(0.18f, 0.85f)
                val pContrast = (1f - p.targetSecondary + 0.10f).coerceIn(0.20f, 0.85f)
                val pEval = LabPuzzleLogic.evaluateFrameScrubber(
                    frame = pFrame,
                    focus = pFocus,
                    contrast = pContrast,
                    targetFrame = p.targetFrame,
                    targetFocus = p.targetTertiary,
                    targetContrast = p.targetSecondary,
                    phantomFrames = p.phantomFrames,
                    difficulty = p.difficulty,
                )
                assertFalse(pEval.isLocked, "Phantom frame $pFrame must not unlock ${hs.id}")
                assertTrue(pEval.isOnPhantomPeak, "Phantom frame $pFrame should register ghost peak on ${hs.id}")
            }
        }
    }

    @Test
    fun uvScannerDistinguishesWavelengthBandsAndRejectsDecoySnr() {
        val uvScans = catalog.all
            .flatMap { it.allHotspots }
            .filter { it.benchPuzzle?.type == MiniPuzzleType.UV_SCANNER }

        assertEquals(3, uvScans.size)

        uvScans.forEach { hs ->
            val p = assertNotNull(hs.benchPuzzle)
            assertTrue(p.uvBands.size >= 2)
            val genuine = p.uvMarkers.filter { !it.isDecoy }
            val decoys = p.uvMarkers.filter { it.isDecoy }
            assertTrue(genuine.size >= 3, "Expected >=3 genuine UV markers on ${hs.id}")
            assertTrue(decoys.size >= 2, "Expected >=2 decoy UV markers on ${hs.id}")

            val firstGenuine = genuine.first()
            // Right band -> high SNR & capturable non-decoy
            val hit = LabPuzzleLogic.evaluateUvScan(
                lensX = firstGenuine.x,
                lensY = firstGenuine.y,
                activeBand = firstGenuine.bandIndex,
                markers = p.uvMarkers,
                capturedIndices = emptySet(),
                difficulty = p.difficulty,
            )
            assertNotNull(hit.capturableMarkerIndex)
            assertFalse(hit.isCapturableDecoy)
            assertTrue(hit.snrPercent >= 85, "Expected high SNR on genuine marker, got ${hit.snrPercent}")

            // Wrong band -> not capturable
            val wrongBand = (firstGenuine.bandIndex + 1) % p.uvBands.size
            val miss = LabPuzzleLogic.evaluateUvScan(
                lensX = firstGenuine.x,
                lensY = firstGenuine.y,
                activeBand = wrongBand,
                markers = p.uvMarkers,
                capturedIndices = emptySet(),
                difficulty = p.difficulty,
            )
            assertNull(miss.capturableMarkerIndex)

            // Decoy -> low SNR & flagged as decoy
            val firstDecoy = decoys.first()
            val decoyEval = LabPuzzleLogic.evaluateUvScan(
                lensX = firstDecoy.x,
                lensY = firstDecoy.y,
                activeBand = firstDecoy.bandIndex,
                markers = p.uvMarkers,
                capturedIndices = emptySet(),
                difficulty = p.difficulty,
            )
            assertNotNull(decoyEval.capturableMarkerIndex)
            assertTrue(decoyEval.isCapturableDecoy)
            assertTrue(decoyEval.snrPercent <= 50, "Expected low decoy SNR, got ${decoyEval.snrPercent}")
        }
    }

    @Test
    fun oscilloscopeTier2RequiresTighterToleranceAcrossAllThreeAxes() {
        // Offset of 0.05 on freq locks Tier 1 (tol 0.055) but fails Tier 2 (tol 0.042)
        val tier1 = LabPuzzleLogic.evaluateOscilloscope(
            freq = 0.65f,
            gain = 0.50f,
            phase = 0.40f,
            targetFreq = 0.60f,
            targetGain = 0.50f,
            targetPhase = 0.40f,
            difficulty = 1,
        )
        val tier2 = LabPuzzleLogic.evaluateOscilloscope(
            freq = 0.65f,
            gain = 0.50f,
            phase = 0.40f,
            targetFreq = 0.60f,
            targetGain = 0.50f,
            targetPhase = 0.40f,
            difficulty = 2,
        )
        assertTrue(tier1.allLocked)
        assertFalse(tier2.allLocked)
        assertFalse(tier2.freqLocked)
    }
}
