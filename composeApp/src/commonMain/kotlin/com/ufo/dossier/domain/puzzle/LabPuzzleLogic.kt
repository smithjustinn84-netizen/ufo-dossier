package com.ufo.dossier.domain.puzzle

import com.ufo.dossier.domain.model.PatchPortSpec
import com.ufo.dossier.domain.model.PatchTileKind
import com.ufo.dossier.domain.model.RadarBlipSpec
import com.ufo.dossier.domain.model.RadarStationSpec
import com.ufo.dossier.domain.model.RadarTriangulationSpec
import com.ufo.dossier.domain.model.SignalPatchbaySpec
import com.ufo.dossier.domain.model.SpectrometerSpec
import com.ufo.dossier.domain.model.UvMarkerSpec
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

data class OscilloscopeEvaluation(
    val freqLocked: Boolean,
    val gainLocked: Boolean,
    val phaseLocked: Boolean,
    val lockScore: Float,
) {
    val allLocked: Boolean get() = freqLocked && gainLocked && phaseLocked
}

data class UvScanEvaluation(
    val capturableMarkerIndex: Int?,
    val isCapturableDecoy: Boolean,
    val snrPercent: Int,
    val nearestGenuineProximity: Float,
    val visibilityRadius: Float,
    val captureRadius: Float,
)

data class CipherAttemptResult(
    val guess: String,
    val exactMatches: Int,
    val shiftedMatches: Int,
    val isSolved: Boolean,
)

data class FrameScrubberEvaluation(val clarity: Float, val isOnPhantomPeak: Boolean, val isLocked: Boolean)

data class SpectrometerEvaluation(
    val channelLevels: List<Int>,
    val channelDeltas: List<Int>,
    val totalResidualError: Int,
    val isSolved: Boolean,
)

data class RadarTriangulationEvaluation(
    val stationErrorsDeg: List<Float>,
    val stationLocked: List<Boolean>,
    val targetRangesKm: List<Int>,
    val convergenceScore: Float,
    val isTargetLocked: Boolean,
    val falseLockDecoyLabel: String?,
)

data class PatchbayEvaluation(
    val amberSidesByCell: Map<Int, Set<Int>>,
    val tealSidesByCell: Map<Int, Set<Int>>,
    val shortCircuitCells: Set<Int>,
    val energizedCheckpoints: Set<Int>,
    val totalCheckpoints: Int,
    val satisfiedOutputs: Set<Int>,
    val isSolved: Boolean,
)

/**
 * Pure deterministic puzzle math and validation logic for all 7 Lab Bench forensic instruments.
 */
object LabPuzzleLogic {

    // -------------------------------------------------------------------------
    // 1. HARMONIC OSCILLOSCOPE
    // -------------------------------------------------------------------------

    fun evaluateOscilloscope(
        freq: Float,
        gain: Float,
        phase: Float,
        targetFreq: Float,
        targetGain: Float,
        targetPhase: Float,
        difficulty: Int = 1,
    ): OscilloscopeEvaluation {
        val freqTol = if (difficulty >= 2) 0.042f else 0.055f
        val gainTol = if (difficulty >= 2) 0.048f else 0.060f
        val phaseTol = if (difficulty >= 2) 0.055f else 0.070f

        val freqErr = abs(freq - targetFreq)
        val gainErr = abs(gain - targetGain)
        val phaseErr = abs(phase - targetPhase)

        val weightedErr = (freqErr / 0.35f) * 0.40f +
            (gainErr / 0.35f) * 0.30f +
            (phaseErr / 0.35f) * 0.30f
        val score = (1f - weightedErr).coerceIn(0f, 1f)

        return OscilloscopeEvaluation(
            freqLocked = freqErr <= freqTol,
            gainLocked = gainErr <= gainTol,
            phaseLocked = phaseErr <= phaseTol,
            lockScore = score,
        )
    }

    /**
     * Evaluates a 2-component harmonic waveform at normalized x position `t in [0, 1]`.
     */
    fun sampleHarmonicWave(
        t: Float,
        freq: Float,
        gain: Float,
        phase: Float,
        harmonicOrder: Int,
        animPhase: Float,
    ): Float {
        val primaryCycles = 2.0 + freq * 5.5
        val primaryAmp = 0.22 + gain * 0.48
        val secondaryAmp = primaryAmp * 0.38
        val phaseRad = phase * 2.0 * PI
        val baseAngle = t * primaryCycles * 2.0 * PI + animPhase
        val primary = sin(baseAngle) * primaryAmp
        val overtone = sin(baseAngle * harmonicOrder.coerceIn(2, 3) + phaseRad) * secondaryAmp
        return (primary + overtone).toFloat()
    }

    // -------------------------------------------------------------------------
    // 2. MULTI-BAND UV / ISOTOPE SCANNER
    // -------------------------------------------------------------------------

    fun evaluateUvScan(
        lensX: Float,
        lensY: Float,
        activeBand: Int,
        markers: List<UvMarkerSpec>,
        capturedIndices: Set<Int>,
        difficulty: Int = 1,
    ): UvScanEvaluation {
        val captureRadius = if (difficulty >= 2) 0.075f else 0.092f
        val visibilityRadius = if (difficulty >= 2) 0.20f else 0.24f

        var bestCapturableIdx: Int? = null
        var bestCapturableDist = Float.MAX_VALUE
        var nearestGenuineDist = Float.MAX_VALUE
        var bestSnr = 12

        markers.forEachIndexed { idx, marker ->
            if (idx in capturedIndices) return@forEachIndexed
            if (marker.bandIndex != activeBand) return@forEachIndexed

            val dist = hypot((lensX - marker.x).toDouble(), (lensY - marker.y).toDouble()).toFloat()
            if (!marker.isDecoy && dist < nearestGenuineDist) {
                nearestGenuineDist = dist
            }
            if (dist <= visibilityRadius) {
                bestSnr = maxOf(bestSnr, markerSnr(marker.isDecoy, dist, visibilityRadius))
            }
            if (dist <= captureRadius && dist < bestCapturableDist) {
                bestCapturableDist = dist
                bestCapturableIdx = idx
            }
        }

        val nearestProximity = if (nearestGenuineDist < visibilityRadius) {
            ((visibilityRadius - nearestGenuineDist) / visibilityRadius).coerceIn(0f, 1f)
        } else {
            0f
        }

        return UvScanEvaluation(
            capturableMarkerIndex = bestCapturableIdx,
            isCapturableDecoy = bestCapturableIdx?.let { markers[it].isDecoy } ?: false,
            snrPercent = bestSnr.coerceIn(10, 99),
            nearestGenuineProximity = nearestProximity,
            visibilityRadius = visibilityRadius,
            captureRadius = captureRadius,
        )
    }

    /** Signal-to-noise for a marker inside the visibility radius: closer reads higher. */
    private fun markerSnr(isDecoy: Boolean, dist: Float, visibilityRadius: Float): Int {
        val closeness = ((visibilityRadius - dist) / visibilityRadius).coerceIn(0f, 1f)
        return if (isDecoy) {
            (18 + closeness * 26f).roundToInt() // Decoys cap below ~44% SNR
        } else {
            (46 + closeness * 52f).roundToInt() // Genuine isotopes climb up to 98% SNR
        }
    }

    // -------------------------------------------------------------------------
    // 3. CRYPTO ROTOR LOCK (MASTERMIND DEDUCTION)
    // -------------------------------------------------------------------------

    fun evaluateCipherAttempt(guess: String, target: String): CipherAttemptResult {
        val g = guess.uppercase()
        val t = target.uppercase()
        val len = min(g.length, t.length)
        var exact = 0
        val unmatchedGuess = mutableMapOf<Char, Int>()
        val unmatchedTarget = mutableMapOf<Char, Int>()

        for (i in 0 until len) {
            if (g[i] == t[i]) {
                exact++
            } else {
                unmatchedGuess[g[i]] = (unmatchedGuess[g[i]] ?: 0) + 1
                unmatchedTarget[t[i]] = (unmatchedTarget[t[i]] ?: 0) + 1
            }
        }

        var shifted = 0
        for ((ch, countInGuess) in unmatchedGuess) {
            val countInTarget = unmatchedTarget[ch] ?: 0
            shifted += min(countInGuess, countInTarget)
        }

        return CipherAttemptResult(
            guess = g,
            exactMatches = exact,
            shiftedMatches = shifted,
            isSolved = g == t && t.isNotEmpty(),
        )
    }

    // -------------------------------------------------------------------------
    // 4. OPTICAL GATE / FRAME SCRUBBER
    // -------------------------------------------------------------------------

    fun evaluateFrameScrubber(
        frame: Int,
        focus: Float,
        contrast: Float,
        targetFrame: Int,
        targetFocus: Float,
        targetContrast: Float,
        phantomFrames: List<Int>,
        difficulty: Int = 1,
    ): FrameScrubberEvaluation {
        val focusTol = if (difficulty >= 2) 0.052f else 0.068f
        val contrastTol = if (difficulty >= 2) 0.068f else 0.088f

        val frameDist = abs(frame - targetFrame)
        val focusDist = abs(focus - targetFocus)
        val contrastDist = abs(contrast - targetContrast)

        // True frame sharpness curve
        val trueClarity = (1f - (frameDist / 6f).coerceAtMost(1f) * 0.56f - focusDist * 0.65f - contrastDist * 0.55f)
            .coerceIn(0.12f, 1f)

        // Phantom decoy frames create realistic local maxima up to ~0.81 clarity (never locking)
        var bestPhantomClarity = 0f
        phantomFrames.forEachIndexed { idx, pFrame ->
            val pDist = abs(frame - pFrame)
            if (pDist <= 2) {
                val pFocusTarget = (1f - targetFocus + idx * 0.14f).coerceIn(0.18f, 0.85f)
                val pContrastTarget = (1f - targetContrast + 0.10f).coerceIn(0.20f, 0.85f)
                val pClarity = (
                    0.81f - (pDist / 3f) * 0.34f - abs(
                        focus - pFocusTarget,
                    ) * 0.55f - abs(contrast - pContrastTarget) * 0.45f
                )
                    .coerceIn(0f, 0.81f)
                if (pClarity > bestPhantomClarity) {
                    bestPhantomClarity = pClarity
                }
            }
        }

        val isLocked = frameDist == 0 && focusDist <= focusTol && contrastDist <= contrastTol
        val clarity = if (isLocked) {
            maxOf(trueClarity, 0.96f)
        } else {
            maxOf(trueClarity, bestPhantomClarity).coerceAtMost(0.91f)
        }

        return FrameScrubberEvaluation(
            clarity = clarity,
            isOnPhantomPeak = !isLocked && bestPhantomClarity > trueClarity && bestPhantomClarity >= 0.66f,
            isLocked = isLocked,
        )
    }

    // -------------------------------------------------------------------------
    // 5. COUPLED ISOTOPE MASS SPECTROMETER
    // -------------------------------------------------------------------------

    fun evaluateSpectrometer(coilSteps: List<Int>, spec: SpectrometerSpec): SpectrometerEvaluation {
        val channelCount = spec.targetLevels.size
        val rawLevels = IntArray(channelCount)

        spec.coilEffects.forEachIndexed { coilIdx, effects ->
            val step = coilSteps.getOrElse(coilIdx) { 0 }.coerceIn(0, spec.maxCoilStep)
            effects.forEachIndexed { chIdx, weight ->
                if (chIdx < channelCount) {
                    rawLevels[chIdx] += step * weight
                }
            }
        }

        val clamped = rawLevels.map { it.coerceIn(0, 9) }
        val deltas = clamped.mapIndexed { idx, value -> value - spec.targetLevels[idx] }
        val totalError = deltas.sumOf { abs(it) }

        return SpectrometerEvaluation(
            channelLevels = clamped,
            channelDeltas = deltas,
            totalResidualError = totalError,
            isSolved = totalError == 0 && channelCount > 0,
        )
    }

    // -------------------------------------------------------------------------
    // 6. MULTI-STATION PPI RADAR TRIANGULATOR
    // -------------------------------------------------------------------------

    /**
     * Compass bearing in degrees `[0, 360)` where `0° = North (-Y)` and `90° = East (+X)`.
     */
    fun bearingDegrees(fromX: Float, fromY: Float, toX: Float, toY: Float): Float {
        val dx = (toX - fromX).toDouble()
        val dy = (toY - fromY).toDouble()
        val rad = atan2(dx, -dy)
        val deg = (rad * 180.0 / PI).toFloat()
        return ((deg % 360f) + 360f) % 360f
    }

    fun angularDiffDegrees(a: Float, b: Float): Float {
        val diff = abs(((a - b) % 360f + 540f) % 360f - 180f)
        return diff
    }

    fun stationRangeKm(station: RadarStationSpec, blip: RadarBlipSpec): Int =
        (hypot((blip.x - station.x).toDouble(), (blip.y - station.y).toDouble()) * 120.0).roundToInt()

    fun evaluateRadarTriangulation(
        bearingsDeg: List<Float>,
        spec: RadarTriangulationSpec,
        activeStage: Int,
    ): RadarTriangulationEvaluation {
        val target = spec.blips.firstOrNull { it.isTarget && it.stage == activeStage }
            ?: spec.blips.firstOrNull { it.isTarget }
            ?: RadarBlipSpec(0.5f, 0.5f, isTarget = true, stage = activeStage)

        val errors = spec.stations.mapIndexed { idx, st ->
            val expected = bearingDegrees(st.x, st.y, target.x, target.y)
            val current = bearingsDeg.getOrElse(idx) { 0f }
            angularDiffDegrees(current, expected)
        }
        val lockedFlags = errors.map { it <= spec.bearingToleranceDeg }
        val ranges = spec.stations.map { st -> stationRangeKm(st, target) }

        val avgErr = if (errors.isEmpty()) 180f else errors.average().toFloat()
        val convergenceScore = (1f - (avgErr / 45f)).coerceIn(0f, 1f)
        val isTargetLocked = lockedFlags.isNotEmpty() && lockedFlags.all { it }

        // Detect if player accidentally converged all 3 rays onto a decoy blip
        val falseDecoy = if (!isTargetLocked) {
            spec.blips
                .filter { !it.isTarget && (it.stage == activeStage || it.stage < 0) }
                .firstOrNull { decoy ->
                    spec.stations.indices.all { idx ->
                        val st = spec.stations[idx]
                        val decoyBearing = bearingDegrees(st.x, st.y, decoy.x, decoy.y)
                        angularDiffDegrees(
                            bearingsDeg.getOrElse(idx) { 0f },
                            decoyBearing,
                        ) <= spec.bearingToleranceDeg + 2f
                    }
                }
                ?.label
        } else {
            null
        }

        return RadarTriangulationEvaluation(
            stationErrorsDeg = errors,
            stationLocked = lockedFlags,
            targetRangesKm = ranges,
            convergenceScore = convergenceScore,
            isTargetLocked = isTargetLocked,
            falseLockDecoyLabel = falseDecoy,
        )
    }

    // -------------------------------------------------------------------------
    // 7. CRYPTO SIGNAL PATCHBAY (DUAL-CHANNEL CIRCUIT ROUTING)
    // -------------------------------------------------------------------------

    /**
     * Returns which sides (`0=N, 1=E, 2=S, 3=W`) of a tile conduct when signal enters via [entrySide].
     * Bridges keep N-S (`{0, 2}`) and E-W (`{1, 3}`) electrically isolated!
     */
    fun tileConnectedSides(kind: PatchTileKind, rotation: Int, entrySide: Int): Set<Int> {
        val rot = ((rotation % 4) + 4) % 4
        return when (kind) {
            PatchTileKind.EMPTY, PatchTileKind.JAMMED -> emptySet()

            PatchTileKind.BRIDGE -> when (entrySide) {
                0, 2 -> setOf(0, 2)
                1, 3 -> setOf(1, 3)
                else -> emptySet()
            }

            PatchTileKind.STRAIGHT,
            PatchTileKind.ELBOW,
            PatchTileKind.TEE,
            -> {
                val base = when (kind) {
                    PatchTileKind.STRAIGHT -> setOf(1, 3)
                    PatchTileKind.ELBOW -> setOf(0, 1)
                    PatchTileKind.TEE -> setOf(3, 0, 1)
                }
                val rotated = base.map { (it + rot) % 4 }.toSet()
                if (entrySide in rotated) rotated else emptySet()
            }
        }
    }

    /**
     * Returns the full static openings of a tile for rendering (`N=0, E=1, S=2, W=3`).
     */
    fun tileRenderSides(kind: PatchTileKind, rotation: Int): Set<Int> {
        val rot = ((rotation % 4) + 4) % 4
        val base = when (kind) {
            PatchTileKind.EMPTY, PatchTileKind.JAMMED -> emptySet()
            PatchTileKind.STRAIGHT -> setOf(1, 3)
            PatchTileKind.ELBOW -> setOf(0, 1)
            PatchTileKind.TEE -> setOf(3, 0, 1)
            PatchTileKind.BRIDGE -> setOf(0, 1, 2, 3)
        }
        return if (kind == PatchTileKind.BRIDGE) base else base.map { (it + rot) % 4 }.toSet()
    }

    fun evaluateSignalPatchbay(rotations: List<Int>, spec: SignalPatchbaySpec): PatchbayEvaluation {
        val cols = spec.cols

        fun cellIndex(r: Int, c: Int): Int = r * cols + c

        val amber = traceChannel(spec, rotations, channel = 0)
        val teal = traceChannel(spec, rotations, channel = 1)
        val amberSides = amber.sidesByCell
        val tealSides = teal.sidesByCell

        val shortCircuits = amber.tracks.intersect(teal.tracks).map { it.first }.toSet()

        val checkpointIndices = spec.cells.withIndex()
            .filter { it.value.isCheckpoint }
            .map { it.index }
            .toSet()

        val energizedCheckpoints = checkpointIndices.filter { idx ->
            idx !in shortCircuits && (idx in amberSides || idx in tealSides)
        }.toSet()

        val satisfiedOutputs = spec.outputs.withIndex()
            .filter { (_, port: PatchPortSpec) ->
                val idx = cellIndex(port.row, port.col)
                if (idx in shortCircuits) return@filter false
                val map = if (port.channel == 0) amberSides else tealSides
                port.side in (map[idx] ?: emptySet())
            }
            .map { it.index }
            .toSet()

        val solved = shortCircuits.isEmpty() &&
            energizedCheckpoints.size == checkpointIndices.size &&
            satisfiedOutputs.size == spec.outputs.size &&
            spec.outputs.isNotEmpty()

        return PatchbayEvaluation(
            amberSidesByCell = amberSides,
            tealSidesByCell = tealSides,
            shortCircuitCells = shortCircuits,
            energizedCheckpoints = energizedCheckpoints,
            totalCheckpoints = checkpointIndices.size,
            satisfiedOutputs = satisfiedOutputs,
            isSolved = solved,
        )
    }

    /** Row/column step for leaving a tile through side `0=N, 1=E, 2=S, 3=W`. */
    private val SideSteps = listOf(-1 to 0, 0 to 1, 1 to 0, 0 to -1)

    /** A bridge carries two isolated tracks (N-S = 0, E-W = 1); every other tile has one. */
    private fun trackGroupFor(kind: PatchTileKind, side: Int): Int =
        if (kind == PatchTileKind.BRIDGE && (side == 1 || side == 3)) 1 else 0

    private class ChannelTrace(
        val sidesByCell: Map<Int, Set<Int>>,
        /** (cellIndex, trackGroup) pairs the channel flowed through. */
        val tracks: Set<Pair<Int, Int>>,
    )

    /** Breadth-first flood of one channel from its inputs through the rotated tiles. */
    private fun traceChannel(spec: SignalPatchbaySpec, rotations: List<Int>, channel: Int): ChannelTrace {
        val sidesByCell = mutableMapOf<Int, MutableSet<Int>>()
        val visitedTracks = mutableSetOf<Pair<Int, Int>>()
        val queue = ArrayDeque<Triple<Int, Int, Int>>() // (row, col, entrySide)
        spec.inputs.filter { it.channel == channel }.forEach { queue.add(Triple(it.row, it.col, it.side)) }

        while (queue.isNotEmpty()) {
            val (r, c, entrySide) = queue.removeFirst()
            val idx = r * spec.cols + c
            val cell = spec.cells.getOrNull(idx)?.takeIf { r in 0 until spec.rows && c in 0 until spec.cols }
            val connected = cell?.let {
                tileConnectedSides(it.kind, rotations.getOrElse(idx) { _ -> it.initialRotation }, entrySide)
            }.orEmpty()
            if (cell != null && connected.isNotEmpty() && visitedTracks.add(
                    idx to trackGroupFor(cell.kind, entrySide),
                )
            ) {
                sidesByCell.getOrPut(idx) { mutableSetOf() }.addAll(connected)
                connected.filter { it != entrySide }.forEach { exitSide ->
                    val (dr, dc) = SideSteps[exitSide]
                    queue.add(Triple(r + dr, c + dc, (exitSide + 2) % 4))
                }
            }
        }
        return ChannelTrace(sidesByCell, visitedTracks)
    }
}
