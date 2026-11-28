package com.ufo.dossier.domain.model

import kotlinx.serialization.Serializable

/**
 * Tactile Compose Canvas forensic tool integrated directly into Freeze-Frame scene hotspots.
 */
@Serializable
enum class MiniPuzzleType(val toolName: String, val shortLabel: String, val instruction: String) {
    OSCILLOSCOPE(
        toolName = "HARMONIC OSCILLOSCOPE",
        shortLabel = "OSCILLOSCOPE",
        instruction =
            "Match Frequency, Gain, and Harmonic Phase against signal drift, then hold lock until the capacitor " +
                "charges.",
    ),
    UV_SCANNER(
        toolName = "MULTI-BAND UV ASSAY",
        shortLabel = "UV ASSAY",
        instruction =
            "Switch UV wavelengths, center the reticle on high-SNR isotope signatures, and capture them while " +
                "avoiding contaminant decoys.",
    ),
    CIPHER_TUMBLER(
        toolName = "CRYPTO ROTOR LOCK",
        shortLabel = "CIPHER LOCK",
        instruction =
            "Use the intel constraints and Exact/Shift audit feedback to deduce the 4-rotor clearance key before " +
                "lockout.",
    ),
    FRAME_SCRUBBER(
        toolName = "OPTICAL GATE SCRUBBER",
        shortLabel = "OPTICAL GATE",
        instruction =
            "Isolate the true subject frame from phantom peaks, balance Focus and Contrast, and hold sharp optical " +
                "lock.",
    ),
    SPECTROMETER(
        toolName = "ISOTOPE MASS SPECTROMETER",
        shortLabel = "SPECTROMETER",
        instruction =
            "Balance the 5 coupled emitter coils so every spectral channel locks onto its amber calibration gate.",
    ),
    RADAR_TRIANGULATOR(
        toolName = "PPI RADAR TRIANGULATOR",
        shortLabel = "RADAR SCOPE",
        instruction =
            "Compare station range telemetry against fading sweep blips and converge all 3 bearing rays onto the " +
                "anomalous target.",
    ),
    SIGNAL_PATCHBAY(
        toolName = "CRYPTO SIGNAL PATCHBAY",
        shortLabel = "PATCHBAY",
        instruction =
            "Rotate conduits to route both Amber and Teal buses through every relay checkpoint without crossing " +
                "channels off a bridge.",
    ),
}

/**
 * Single fluorescing marker (or false-positive contaminant decoy) inside a [MiniPuzzleType.UV_SCANNER] specimen.
 */
data class UvMarkerSpec(
    val x: Float,
    val y: Float,
    val bandIndex: Int = 0,
    val isDecoy: Boolean = false,
    val label: String = "",
)

/**
 * Coupled 5-channel Mass Spectrometer calibration matrix.
 * Each coil entry in [coilEffects] maps 1-to-1 to the channel delta applied per step of that coil.
 */
data class SpectrometerSpec(
    val channelLabels: List<String>,
    val targetLevels: List<Int>,
    val coilEffects: List<List<Int>>,
    val solutionCoils: List<Int>,
    val maxCoilStep: Int = 3,
    val coilLabels: List<String> = listOf("A", "B", "C", "D", "E"),
)

/**
 * Ground radar receiver positioned around the circular PPI scope (normalized `[0, 1]` coordinates).
 */
data class RadarStationSpec(val label: String, val x: Float, val y: Float)

/**
 * Radar echo on the PPI scope; only blips with [isTarget] matching the active [stage] represent the UAP.
 */
data class RadarBlipSpec(
    val x: Float,
    val y: Float,
    val isTarget: Boolean = false,
    val stage: Int = 0,
    val label: String = "",
)

/**
 * Multi-station PPI Radar Triangulation puzzle configuration.
 */
data class RadarTriangulationSpec(
    val stations: List<RadarStationSpec>,
    val blips: List<RadarBlipSpec>,
    val stages: Int = 1,
    val bearingToleranceDeg: Float = 8.5f,
    val sweepPeriodSec: Float = 4.2f,
)

/**
 * Conduit tile topology inside a [MiniPuzzleType.SIGNAL_PATCHBAY] circuit board.
 */
enum class PatchTileKind {
    EMPTY,
    STRAIGHT,
    ELBOW,
    TEE,
    BRIDGE,
    JAMMED,
}

/**
 * External input or output bus port on the perimeter of a [SignalPatchbaySpec] grid.
 * [side]: 0 = Top, 1 = Right, 2 = Bottom, 3 = Left.
 * [channel]: 0 = Amber bus, 1 = Teal bus.
 */
data class PatchPortSpec(val row: Int, val col: Int, val side: Int, val channel: Int)

/**
 * One cell inside the [SignalPatchbaySpec] grid (row-major order).
 */
data class PatchCellSpec(
    val kind: PatchTileKind,
    val initialRotation: Int = 0,
    val solvedRotation: Int = 0,
    val locked: Boolean = false,
    val isCheckpoint: Boolean = false,
)

/**
 * Dual-channel PCB conduit routing puzzle configuration.
 */
data class SignalPatchbaySpec(
    val rows: Int,
    val cols: Int,
    val cells: List<PatchCellSpec>,
    val inputs: List<PatchPortSpec>,
    val outputs: List<PatchPortSpec>,
)

/**
 * Calibration parameters attached to forensic [SceneHotspotSpec] exhibits.
 */
data class BenchPuzzleSpec(
    val type: MiniPuzzleType,
    val difficulty: Int = 1, // 1 = Standard, 2 = Classified (Hard)
    val targetPrimary: Float = 0.65f,
    val targetSecondary: Float = 0.45f,
    val targetTertiary: Float = 0.50f,
    val harmonicOrder: Int = 2,
    val driftRate: Float = 0.0f,
    val lockHoldSeconds: Float = 1.6f,
    val cipherCode: String = "47A9",
    val cipherClue: String = "MATCH HEADER OFFSET",
    val rotorCharset: String = "0479AB",
    val maxAttempts: Int = 6,
    val targetFrame: Int = 7,
    val totalFrames: Int = 24,
    val phantomFrames: List<Int> = emptyList(),
    val hotspots: List<Pair<Float, Float>> = listOf(0.28f to 0.34f, 0.72f to 0.42f, 0.50f to 0.74f),
    val uvBands: List<String> = listOf("254nm", "365nm"),
    val uvMarkers: List<UvMarkerSpec> = emptyList(),
    val spectrometer: SpectrometerSpec? = null,
    val radar: RadarTriangulationSpec? = null,
    val patchbay: SignalPatchbaySpec? = null,
)

@Serializable
enum class WordCategory(val label: String, val shortTag: String) {
    PERSON("WHO", "WHO"),
    ACTION("ACTION", "ACT"),
    DETAIL("CLUE / DATA", "DATA"),
}

/**
 * An extractable name, verb, or forensic term collected from Freeze-Frame clues into the Word Bank.
 */
data class WordTokenSpec(val id: String, val text: String, val category: WordCategory)

@Serializable
enum class HotspotKind(val badge: String, val shortCode: String) {
    SPEECH("SPEECH BUBBLE", "TALK"),
    POCKET("POCKET / GEAR", "ITEM"),
    NOTE("DOCUMENT / NOTE", "NOTE"),
    FORENSIC("FORENSIC SCAN", "SCAN"),
    VISUAL("VISUAL CLUE", "LOOK"),
}

/**
 * A word that is physically lettered in the scene art (a name tape, a tail number, a chalk
 * board). Tapping its box in the loupe-zoomed tableau collects the word straight from the picture.
 * Top-left corner and size, as fractions of the full 16:9 scene image.
 */
data class SceneWordMark(val wordId: String, val x: Float, val y: Float, val width: Float, val height: Float)

/**
 * Normalized point in full scene-image coordinates (`0f..1f` left-to-right, top-to-bottom).
 */
data class NormalizedPoint(val x: Float, val y: Float)

/**
 * Hand-traced silhouette contour hugging a physical clue object in a Freeze-Frame illustration.
 * When [smooth] is true, vertices are interpolated with a smooth closed/open quadratic spline
 * (ideal for organic shapes like saucers, craters, orbs, and people); when false, crisp polygonal
 * segments are used (ideal for boards, memos, monitors, and briefcases).
 */
data class ClueOutline(val points: List<NormalizedPoint>, val closed: Boolean = true, val smooth: Boolean = true) {
    companion object {
        fun smooth(vararg xy: Float, closed: Boolean = true): ClueOutline =
            ClueOutline(points = pairs(xy), closed = closed, smooth = true)

        fun sharp(vararg xy: Float, closed: Boolean = true): ClueOutline =
            ClueOutline(points = pairs(xy), closed = closed, smooth = false)

        private fun pairs(xy: FloatArray): List<NormalizedPoint> {
            require(xy.size % 2 == 0) { "ClueOutline coordinates must be x/y pairs" }
            return List(xy.size / 2) { i -> NormalizedPoint(xy[i * 2], xy[i * 2 + 1]) }
        }
    }
}

/**
 * Interactive clue placed over a static Freeze-Frame [SceneTableauSpec].
 * Outlines hug the drawn clue subject directly; inspecting reads notes/pockets/speech bubbles/visual
 * scene details; forensic hotspots optionally unlock hidden text & words via a snappy Lab scan.
 */
data class SceneHotspotSpec(
    val id: String,
    val label: String,
    val kind: HotspotKind,
    val xFraction: Float,
    val yFraction: Float,
    val zoomScale: Float = 2.2f,
    val outlines: List<ClueOutline> = emptyList(),
    val portraitAssetKey: String? = null,
    val artifactAssetKey: String? = null,
    val speakerName: String? = null,
    val speakerRole: String? = null,
    val summaryText: String,
    val scannedText: String? = null,
    val benchPuzzle: BenchPuzzleSpec? = null,
    val extractableWordIds: List<String> = emptyList(),
    val wordMarks: List<SceneWordMark> = emptyList(),
) {
    val requiresScan: Boolean get() = benchPuzzle != null

    fun isWordsUnlocked(state: CaseState): Boolean = !requiresScan || id in state.scannedHotspotIds

    fun activeClueText(state: CaseState): String =
        if (requiresScan && id in state.scannedHotspotIds && !scannedText.isNullOrBlank()) {
            scannedText
        } else {
            summaryText
        }
}

/**
 * Static Freeze-Frame event tableau holding interactive hotspots over a full-bleed scene image.
 */
data class SceneTableauSpec(
    val id: String,
    val title: String,
    val shortTabLabel: String,
    val subtitle: String,
    val sceneAssetKey: String,
    val hotspots: List<SceneHotspotSpec>,
)

@Serializable
enum class DeductionPanelKind(val tabLabel: String) {
    IDENTITIES("IDENTITIES"),
    FORENSICS("FORENSIC LOG"),
    SUMMARY("INCIDENT"),
}

/**
 * A single fill-in-the-blank slot inside a [DeductionPanelSpec].
 */
data class BlankSlotSpec(val id: String, val expectedWordIds: Set<String>, val hintCategory: WordCategory? = null)

/**
 * Composable prose/identity layout unit mixing literal text and fillable blanks.
 */
sealed interface PanelSegment {
    data class Text(val value: String) : PanelSegment
    data class Blank(val slotId: String) : PanelSegment
}

/**
 * Portrait-backed identity deduction card inside an [DeductionPanelKind.IDENTITIES] panel.
 */
data class IdentityCardSpec(
    val id: String,
    val portraitAssetKey: String,
    val caption: String,
    val segments: List<PanelSegment>,
)

/**
 * One verifiable Fill-in-the-Blank deduction panel evaluated with "Two or Fewer" feedback.
 */
data class DeductionPanelSpec(
    val id: String,
    val kind: DeductionPanelKind,
    val title: String,
    val subtitle: String,
    val blanks: List<BlankSlotSpec>,
    val identityCards: List<IdentityCardSpec> = emptyList(),
    val proseLines: List<List<PanelSegment>> = emptyList(),
    val solvedSummary: String,
)

/**
 * Classic "Two or Fewer" verification feedback for a deduction panel:
 * - [SOLVED]: 0 mistakes -> locks panel as declassified.
 * - [CLOSE_TWO_OR_FEWER]: 1 or 2 mistakes -> warns player they are close without naming which blanks.
 * - [WRONG_THREE_PLUS]: 3+ mistakes -> rejected.
 */
@Serializable
enum class PanelFeedbackStatus {
    UNCHECKED,
    WRONG_THREE_PLUS,
    CLOSE_TWO_OR_FEWER,
    SOLVED,
}

/**
 * Clean final Case Rating based on total submissions across all 3 panels (zero game-over lockouts).
 */
@Serializable
enum class CaseRank(val grade: String, val codeName: String, val numericScore: Int) {
    S("S", "MASTER INVESTIGATOR", 4),
    A("A", "SENIOR ANALYST", 3),
    B("B", "FIELD AGENT", 2),
}
