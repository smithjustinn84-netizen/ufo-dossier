package com.ufo.dossier.domain.scenario.cases

import com.ufo.dossier.domain.model.BenchPuzzleSpec
import com.ufo.dossier.domain.model.BlankSlotSpec
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.ClueOutline
import com.ufo.dossier.domain.model.DeductionPanelKind
import com.ufo.dossier.domain.model.DeductionPanelSpec
import com.ufo.dossier.domain.model.HotspotKind
import com.ufo.dossier.domain.model.IdentityCardSpec
import com.ufo.dossier.domain.model.MiniPuzzleType
import com.ufo.dossier.domain.model.PanelSegment
import com.ufo.dossier.domain.model.PatchCellSpec
import com.ufo.dossier.domain.model.PatchPortSpec
import com.ufo.dossier.domain.model.PatchTileKind
import com.ufo.dossier.domain.model.RadarBlipSpec
import com.ufo.dossier.domain.model.RadarStationSpec
import com.ufo.dossier.domain.model.RadarTriangulationSpec
import com.ufo.dossier.domain.model.SceneHotspotSpec
import com.ufo.dossier.domain.model.SceneTableauSpec
import com.ufo.dossier.domain.model.SceneWordMark
import com.ufo.dossier.domain.model.SignalPatchbaySpec
import com.ufo.dossier.domain.model.WordCategory
import com.ufo.dossier.domain.model.WordTokenSpec
import com.ufo.dossier.domain.scenario.CaseIds

/**
 * CASE 02: INCIDENT 1980 — RENDLESHAM CORRIDOR (SUFFOLK, UNITED KINGDOM)
 * Freeze-Frame Exploration + Word Bank Extraction + Redacted Fill-in-the-Blank Deduction.
 */
internal fun rendleshamCorridorScenario(): CaseScenario {
    val wHale = "w_rc_hale"
    val wAshford = "w_rc_ashford"
    val wMercer = "w_rc_mercer"
    val wBryce = "w_rc_bryce" // Decoy: wingman who broke off the intercept
    val wHarte = "w_rc_harte" // Decoy: dismissed the spike, never measured it

    val wIntercepted = "w_rc_intercepted"
    val wImpounded = "w_rc_impounded"
    val wMeasured = "w_rc_measured"
    val wBlamed = "w_rc_blamed"
    val wAborted = "w_rc_aborted" // Decoy
    val wDismissed = "w_rc_dismissed" // Decoy

    val w0118 = "w_rc_0118z"
    val w0300 = "w_rc_0300z" // Decoy: Whitehall's cover-story timestamp
    val wDelta = "w_rc_obsidian_delta"
    val wRad10x = "w_rc_10x_radiation"
    val wTurn1800 = "w_rc_1800_knots"
    val wLighthouse = "w_rc_lighthouse" // Cover story / red herring
    val wSoviet = "w_rc_soviet_payload" // Red herring
    val wBlackVault = "w_rc_nato_black_vault"
    val wNuclear = "w_rc_nuclear_bunkers"
    val wUkusa = "w_rc_ukusa_cable"

    return CaseScenario(
        id = CaseIds.RENDLESHAM_CORRIDOR,
        caseCode = "80-RC2",
        title = "Incident 1980: Rendlesham Corridor",
        subtitle = "RAF Woodbridge East Gate // Forest Landing",
        dateLabel = "1980-12-27",
        locationSummary = "EAST GATE • SUFFOLK PINE CORRIDOR",
        briefingSummary = "In December 1980 an unidentified delta descended silently into Rendlesham Forest beside NATO nuclear storage bunkers, triggering an immediate US-UK blackout. Inspect all three freeze-frame scenes, verify the sensor records, and declassify the Suffolk dossier.",
        initialSceneAssetKey = "scene_forest_clearing",
        initialDispatchNote = "EXPLORE MODE: Inspect the forest clearing, East Gate checkpoint, and Bentwaters bunker to collect clues into your Word Bank.",
        introduction = listOf(
            "27 DECEMBER 1980 — SUFFOLK, ENGLAND. Shortly after midnight, the East Gate patrol at RAF Woodbridge reported lights dropping into the pines of Rendlesham Forest.",
            "The forest sits a short walk from NATO weapons storage. Within hours London and Washington agreed that nothing had happened, and patrol notebooks began to disappear.",
            "Three frames escaped the blackout: the clearing, the checkpoint and the bunker below. Find out what two governments agreed to forget.",
        ),
        scenes = listOf(
            SceneTableauSpec(
                id = "scene_rc_forest",
                title = "RAF Woodbridge — Forest Clearing",
                shortTabLabel = "FOREST",
                subtitle = "Frozen pine clearing with three glowing ground impressions.",
                sceneAssetKey = "scene_rc_forest_freeze",
                hotspots = listOf(
                    SceneHotspotSpec(
                        id = "hs_rc_hale_speech",
                        label = "RAF INTERCEPTOR",
                        kind = HotspotKind.SPEECH,
                        xFraction = 0.28f,
                        yFraction = 0.44f,
                        zoomScale = 2.0f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.275f, 0.205f,
                                0.318f, 0.232f,
                                0.330f, 0.340f,
                                0.326f, 0.452f,
                                0.365f, 0.508f,
                                0.422f, 0.558f,
                                0.465f, 0.680f,
                                0.486f, 0.840f,
                                0.465f, 0.905f,
                                0.105f, 0.905f,
                                0.100f, 0.805f,
                                0.125f, 0.695f,
                                0.165f, 0.562f,
                                0.230f, 0.505f,
                                0.246f, 0.435f,
                                0.226f, 0.365f,
                                0.222f, 0.268f,
                            ),
                        ),
                        wordMarks = listOf(
                            SceneWordMark(wHale, x = 0.308f, y = 0.625f, width = 0.065f, height = 0.052f),
                            SceneWordMark(w0118, x = 0.200f, y = 0.672f, width = 0.048f, height = 0.040f),
                        ),
                        portraitAssetKey = "portrait_fighter_pilot",
                        speakerName = "Wing Cmdr. Alistair Hale",
                        speakerRole = "SQUADRON 56 • RAF LIGHTNING",
                        summaryText = "\"I'm CMDR. HALE. At 01:18Z I INTERCEPTED a silent bogey diving over the pine canopy. My wingman FLT. LT. BRYCE ABORTED his run over the coast, so mine was the only gun-camera that snapped a clean frame.\"",
                        extractableWordIds = listOf(wHale, w0118, wIntercepted, wBryce, wAborted),
                    ),
                    SceneHotspotSpec(
                        id = "hs_rc_guncam_scan",
                        label = "16MM FILM CANISTER",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.54f,
                        yFraction = 0.28f,
                        zoomScale = 2.2f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.540f, 0.184f,
                                0.692f, 0.318f,
                                0.592f, 0.334f,
                                0.542f, 0.342f,
                                0.495f, 0.334f,
                                0.394f, 0.320f,
                            ),
                        ),
                        artifactAssetKey = "artifact_gun_camera_still",
                        summaryText = "Squadron 56 cockpit 16mm gun-camera strip. Isolate the true silhouette past decoy ghost peaks on the Optical Gate Scrubber.",
                        scannedText = "OPTICAL LOCK: Frame 14 isolates a solid 9-meter OBSIDIAN DELTA hovering between the trees with zero exhaust plume.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.FRAME_SCRUBBER,
                            difficulty = 1,
                            targetFrame = 14,
                            totalFrames = 24,
                            phantomFrames = listOf(6, 20),
                            targetSecondary = 0.58f,
                            targetTertiary = 0.66f,
                            driftRate = 0.0f,
                            lockHoldSeconds = 1.4f,
                        ),
                        extractableWordIds = listOf(wDelta),
                    ),
                    SceneHotspotSpec(
                        id = "hs_rc_geiger_scan",
                        label = "TRIPOD IMPRESSIONS",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.74f,
                        yFraction = 0.58f,
                        zoomScale = 2.2f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.514f, 0.618f,
                                0.604f, 0.616f,
                                0.586f, 0.648f,
                                0.552f, 0.664f,
                                0.530f, 0.645f,
                            ),
                            ClueOutline.smooth(
                                0.508f,
                                0.720f,
                                0.626f,
                                0.664f,
                                0.644f,
                                0.758f,
                                0.580f,
                                0.754f,
                            ),
                            ClueOutline.smooth(
                                0.638f, 0.642f,
                                0.720f, 0.632f,
                                0.774f, 0.644f,
                                0.724f, 0.698f,
                                0.682f, 0.684f,
                            ),
                            ClueOutline.sharp(
                                0.724f,
                                0.468f,
                                0.774f,
                                0.478f,
                                0.766f,
                                0.555f,
                                0.716f,
                                0.542f,
                            ),
                            ClueOutline.sharp(
                                0.806f, 0.532f,
                                0.858f, 0.534f,
                                0.868f, 0.584f,
                                0.868f, 0.770f,
                                0.790f, 0.758f,
                                0.790f, 0.576f,
                            ),
                        ),
                        wordMarks = listOf(
                            SceneWordMark(wRad10x, x = 0.716f, y = 0.470f, width = 0.056f, height = 0.082f),
                        ),
                        artifactAssetKey = "artifact_geiger_spike",
                        summaryText = "Three equilateral 7-inch depressions in the frozen needles. Stabilize all 3 harmonic axes of the Geiger pulse on the Oscilloscope.",
                        scannedText = "DOSIMETER LOCKED: Sharp beta/gamma spike registering 10X RADIATION inside the tripod landing marks.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.OSCILLOSCOPE,
                            difficulty = 1,
                            targetPrimary = 0.62f,
                            targetSecondary = 0.72f,
                            targetTertiary = 0.36f,
                            harmonicOrder = 2,
                            driftRate = 0.014f,
                            lockHoldSeconds = 1.6f,
                        ),
                        extractableWordIds = listOf(wRad10x),
                    ),
                ),
            ),
            SceneTableauSpec(
                id = "scene_rc_east_gate",
                title = "East Gate — Whitehall Checkpoint",
                shortTabLabel = "EAST GATE",
                subtitle = "MI6 Special Desk officers vetting patrol notebooks under the Official Secrets Act.",
                sceneAssetKey = "scene_rc_east_gate_freeze",
                hotspots = listOf(
                    SceneHotspotSpec(
                        id = "hs_rc_ashford_speech",
                        label = "MI6 LIAISON",
                        kind = HotspotKind.SPEECH,
                        xFraction = 0.24f,
                        yFraction = 0.44f,
                        zoomScale = 2.0f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.228f, 0.155f,
                                0.272f, 0.195f,
                                0.275f, 0.305f,
                                0.258f, 0.382f,
                                0.296f, 0.435f,
                                0.306f, 0.535f,
                                0.316f, 0.510f,
                                0.412f, 0.562f,
                                0.386f, 0.692f,
                                0.342f, 0.808f,
                                0.302f, 0.795f,
                                0.312f, 0.945f,
                                0.132f, 0.945f,
                                0.148f, 0.765f,
                                0.105f, 0.700f,
                                0.118f, 0.525f,
                                0.145f, 0.418f,
                                0.188f, 0.365f,
                                0.174f, 0.258f,
                            ),
                        ),
                        wordMarks = listOf(
                            SceneWordMark(wAshford, x = 0.214f, y = 0.568f, width = 0.046f, height = 0.056f),
                            SceneWordMark(wLighthouse, x = 0.304f, y = 0.525f, width = 0.088f, height = 0.105f),
                        ),
                        portraitAssetKey = "portrait_mi6_liaison",
                        speakerName = "Claire Ashford",
                        speakerRole = "MI6 • WHITEHALL SPECIAL DESK",
                        summaryText = "\"CLAIRE ASHFORD, Whitehall Special Desk. I've already BLAMED the patrol sightings on the ORFORD LIGHTHOUSE—and if radar saw anything, log it as a stray SOVIET PAYLOAD re-entering at 03:00Z.\"",
                        extractableWordIds = listOf(wAshford, wBlamed, wLighthouse, wSoviet, w0300),
                    ),
                    SceneHotspotSpec(
                        id = "hs_rc_cable_pocket",
                        label = "ASHFORD'S BRIEFCASE",
                        kind = HotspotKind.POCKET,
                        xFraction = 0.54f,
                        yFraction = 0.66f,
                        zoomScale = 2.4f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.494f, 0.580f,
                                0.632f, 0.602f,
                                0.608f, 0.768f,
                                0.608f, 0.828f,
                                0.552f, 0.866f,
                                0.428f, 0.822f,
                                0.428f, 0.775f,
                                0.470f, 0.755f,
                            ),
                        ),
                        wordMarks = listOf(
                            SceneWordMark(wUkusa, x = 0.502f, y = 0.640f, width = 0.088f, height = 0.050f),
                            SceneWordMark(wImpounded, x = 0.486f, y = 0.692f, width = 0.098f, height = 0.084f),
                        ),
                        artifactAssetKey = "artifact_redacted_memo",
                        summaryText = "Stamped eyes-only UKUSA CABLE tucked inside Ashford's dispatch case: \"All patrol radiation tapes IMPOUNDED immediately under Official Secrets Act.\"",
                        extractableWordIds = listOf(wUkusa, wImpounded),
                    ),
                    SceneHotspotSpec(
                        id = "hs_rc_radar_scan",
                        label = "RAF WATTON REEL",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.81f,
                        yFraction = 0.54f,
                        zoomScale = 2.2f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.752f,
                                0.408f,
                                0.876f,
                                0.410f,
                                0.878f,
                                0.698f,
                                0.752f,
                                0.698f,
                            ),
                        ),
                        artifactAssetKey = "artifact_radar_tape",
                        summaryText = "Coastal defense radar tape pulled from the mobile van at East Gate. Track both stages of the 90-degree maneuver on the PPI Radar Triangulator.",
                        scannedText = "COASTAL RADAR CONFIRMED: Hard metallic target executed a 90-degree turn at 1,800 KNOTS directly over Woodbridge — impossible for any stationary lighthouse.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.RADAR_TRIANGULATOR,
                            difficulty = 2,
                            lockHoldSeconds = 1.4f,
                            radar = RadarTriangulationSpec(
                                stations = listOf(
                                    RadarStationSpec("WATTON", 0.14f, 0.28f),
                                    RadarStationSpec("ORFORD", 0.86f, 0.24f),
                                    RadarStationSpec("BAWDSEY", 0.50f, 0.89f),
                                ),
                                blips = listOf(
                                    RadarBlipSpec(0.36f, 0.38f, isTarget = true, stage = 0, label = "ENTRY"),
                                    RadarBlipSpec(0.68f, 0.62f, isTarget = true, stage = 1, label = "90-DEG EGRESS"),
                                    RadarBlipSpec(0.66f, 0.34f, isTarget = false, stage = -1, label = "RAF-PATROL"),
                                    RadarBlipSpec(0.34f, 0.68f, isTarget = false, stage = -1, label = "TRAWLER"),
                                    RadarBlipSpec(0.52f, 0.24f, isTarget = false, stage = -1, label = "SEA-CLUTTER"),
                                ),
                                stages = 2,
                                bearingToleranceDeg = 7.0f,
                                sweepPeriodSec = 3.6f,
                            ),
                        ),
                        extractableWordIds = listOf(wTurn1800),
                    ),
                ),
            ),
            SceneTableauSpec(
                id = "scene_rc_bunker",
                title = "Bentwaters Nuclear Radar Bunker",
                shortTabLabel = "BUNKER",
                subtitle = "Sub-surface NATO command tunnel beside tactical weapons storage.",
                sceneAssetKey = "scene_rc_bunker_freeze",
                hotspots = listOf(
                    SceneHotspotSpec(
                        id = "hs_rc_mercer_speech",
                        label = "WHISTLEBLOWER",
                        kind = HotspotKind.SPEECH,
                        xFraction = 0.30f,
                        yFraction = 0.46f,
                        zoomScale = 1.9f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.312f, 0.200f,
                                0.368f, 0.238f,
                                0.376f, 0.358f,
                                0.360f, 0.465f,
                                0.408f, 0.542f,
                                0.432f, 0.668f,
                                0.456f, 0.808f,
                                0.426f, 0.905f,
                                0.378f, 0.945f,
                                0.130f, 0.945f,
                                0.102f, 0.820f,
                                0.126f, 0.650f,
                                0.172f, 0.510f,
                                0.242f, 0.455f,
                                0.264f, 0.388f,
                                0.258f, 0.270f,
                            ),
                            ClueOutline.sharp(
                                0.056f,
                                0.224f,
                                0.206f,
                                0.312f,
                                0.206f,
                                0.506f,
                                0.056f,
                                0.500f,
                            ),
                        ),
                        wordMarks = listOf(
                            SceneWordMark(wMercer, x = 0.212f, y = 0.618f, width = 0.074f, height = 0.044f),
                            SceneWordMark(wNuclear, x = 0.075f, y = 0.295f, width = 0.122f, height = 0.175f),
                        ),
                        portraitAssetKey = "portrait_whistleblower",
                        speakerName = "Tech Sgt. Owen Mercer",
                        speakerRole = "USAF SECURITY POLICE",
                        summaryText = "\"I'm SGT. MERCER. After the beam swept across the NUCLEAR BUNKERS, I walked into the clearing and MEASURED the radiation spike myself. LT. COL. HARTE DISMISSED my readings as background before MI6 took our notebooks.\"",
                        extractableWordIds = listOf(wMercer, wNuclear, wMeasured, wHarte, wDismissed),
                    ),
                    SceneHotspotSpec(
                        id = "hs_rc_telex_scan",
                        label = "NATO TELEX DISK",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.74f,
                        yFraction = 0.56f,
                        zoomScale = 2.2f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.666f, 0.396f,
                                0.836f, 0.396f,
                                0.844f, 0.435f,
                                0.844f, 0.678f,
                                0.850f, 0.705f,
                                0.850f, 0.788f,
                                0.878f, 0.858f,
                                0.875f, 0.882f,
                                0.706f, 0.880f,
                                0.682f, 0.804f,
                                0.628f, 0.742f,
                                0.628f, 0.660f,
                                0.644f, 0.655f,
                                0.630f, 0.438f,
                            ),
                            ClueOutline.smooth(
                                0.865f, 0.780f,
                                0.895f, 0.750f,
                                0.948f, 0.755f,
                                0.960f, 0.805f,
                                0.922f, 0.860f,
                                0.902f, 0.945f,
                                0.872f, 0.945f,
                                0.895f, 0.855f,
                                0.868f, 0.818f,
                            ),
                        ),
                        artifactAssetKey = "artifact_encrypted_floppy",
                        summaryText = "Encrypted communications disk inside the Bentwaters telex terminal. Route both NATO crypto buses across the 5x5 Signal Patchbay without shorting.",
                        scannedText = "TELEX KEY CRACKED: Directive routes all Woodbridge radiation and radar files to the NATO BLACK-VAULT cell.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.SIGNAL_PATCHBAY,
                            difficulty = 2,
                            patchbay = SignalPatchbaySpec(
                                rows = 5,
                                cols = 5,
                                cells = listOf(
                                    // Row 0: A(0,0)W-E -> A(0,1)S-W; JAMMED(0,2); decoy(0,3); A(0,4)E-S -> OUT A
                                    PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 1, solvedRotation = 0),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 0, solvedRotation = 2),
                                    PatchCellSpec(PatchTileKind.JAMMED, locked = true),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 1, solvedRotation = 0),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 3, solvedRotation = 1),
                                    // Row 1: T(1,0)E-S -> BRIDGE(1,1) -> T(1,2)W-E[CP] -> T(1,3)S-W; A(1,4)N-S
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 3, solvedRotation = 1),
                                    PatchCellSpec(PatchTileKind.BRIDGE, locked = true),
                                    PatchCellSpec(
                                        PatchTileKind.STRAIGHT,
                                        initialRotation = 1,
                                        solvedRotation = 0,
                                        isCheckpoint = true,
                                    ),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 0, solvedRotation = 2),
                                    PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 0, solvedRotation = 1),
                                    // Row 2: T(2,0)N-S; A(2,1)N-S; JAMMED(2,2); T(2,3)N-S[CP]; A(2,4)N-S
                                    PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 0, solvedRotation = 1),
                                    PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 0, solvedRotation = 1),
                                    PatchCellSpec(PatchTileKind.JAMMED, locked = true),
                                    PatchCellSpec(
                                        PatchTileKind.STRAIGHT,
                                        initialRotation = 0,
                                        solvedRotation = 1,
                                        isCheckpoint = true,
                                    ),
                                    PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 0, solvedRotation = 1),
                                    // Row 3: T(3,0)N-S; A(3,1)N-E -> A(3,2)W-E[CP] -> BRIDGE(3,3) -> A(3,4)W-N
                                    PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 0, solvedRotation = 1),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 2, solvedRotation = 0),
                                    PatchCellSpec(
                                        PatchTileKind.STRAIGHT,
                                        initialRotation = 1,
                                        solvedRotation = 0,
                                        isCheckpoint = true,
                                    ),
                                    PatchCellSpec(PatchTileKind.BRIDGE, locked = true),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 1, solvedRotation = 3),
                                    // Row 4: T(4,0)W-N; decoy(4,1); decoy(4,2); T(4,3)N-E -> T(4,4)W-E -> OUT T
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 1, solvedRotation = 3),
                                    PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 0, solvedRotation = 1),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 2, solvedRotation = 0),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 2, solvedRotation = 0),
                                    PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 1, solvedRotation = 0),
                                ),
                                inputs = listOf(
                                    PatchPortSpec(row = 0, col = 0, side = 3, channel = 0),
                                    PatchPortSpec(row = 4, col = 0, side = 3, channel = 1),
                                ),
                                outputs = listOf(
                                    PatchPortSpec(row = 0, col = 4, side = 1, channel = 0),
                                    PatchPortSpec(row = 4, col = 4, side = 1, channel = 1),
                                ),
                            ),
                        ),
                        extractableWordIds = listOf(wBlackVault),
                    ),
                ),
            ),
        ),
        wordPool = listOf(
            WordTokenSpec(wHale, "CMDR. HALE", WordCategory.PERSON),
            WordTokenSpec(wAshford, "CLAIRE ASHFORD", WordCategory.PERSON),
            WordTokenSpec(wMercer, "SGT. MERCER", WordCategory.PERSON),
            WordTokenSpec(wBryce, "FLT. LT. BRYCE", WordCategory.PERSON),
            WordTokenSpec(wHarte, "LT. COL. HARTE", WordCategory.PERSON),
            WordTokenSpec(wIntercepted, "INTERCEPTED", WordCategory.ACTION),
            WordTokenSpec(wImpounded, "IMPOUNDED", WordCategory.ACTION),
            WordTokenSpec(wMeasured, "MEASURED", WordCategory.ACTION),
            WordTokenSpec(wBlamed, "BLAMED", WordCategory.ACTION),
            WordTokenSpec(wAborted, "ABORTED", WordCategory.ACTION),
            WordTokenSpec(wDismissed, "DISMISSED", WordCategory.ACTION),
            WordTokenSpec(w0118, "01:18Z", WordCategory.DETAIL),
            WordTokenSpec(w0300, "03:00Z", WordCategory.DETAIL),
            WordTokenSpec(wDelta, "OBSIDIAN DELTA", WordCategory.DETAIL),
            WordTokenSpec(wRad10x, "10X RADIATION", WordCategory.DETAIL),
            WordTokenSpec(wTurn1800, "1,800 KNOTS", WordCategory.DETAIL),
            WordTokenSpec(wLighthouse, "ORFORD LIGHTHOUSE", WordCategory.DETAIL),
            WordTokenSpec(wSoviet, "SOVIET PAYLOAD", WordCategory.DETAIL),
            WordTokenSpec(wBlackVault, "NATO BLACK-VAULT", WordCategory.DETAIL),
            WordTokenSpec(wNuclear, "NUCLEAR BUNKERS", WordCategory.DETAIL),
            WordTokenSpec(wUkusa, "UKUSA CABLE", WordCategory.DETAIL),
        ),
        panels = listOf(
            DeductionPanelSpec(
                id = "panel_rc_identities",
                kind = DeductionPanelKind.IDENTITIES,
                title = "WITNESSES & ROLES",
                subtitle = "Match each Suffolk witness portrait to their true actions on Dec 27, 1980.",
                blanks = listOf(
                    BlankSlotSpec("rc_id_1_who", setOf(wHale), WordCategory.PERSON),
                    BlankSlotSpec("rc_id_1_act", setOf(wIntercepted), WordCategory.ACTION),
                    BlankSlotSpec("rc_id_2_who", setOf(wMercer), WordCategory.PERSON),
                    BlankSlotSpec("rc_id_2_act", setOf(wMeasured), WordCategory.ACTION),
                    BlankSlotSpec("rc_id_3_who", setOf(wAshford), WordCategory.PERSON),
                    BlankSlotSpec("rc_id_3_act", setOf(wImpounded), WordCategory.ACTION),
                ),
                identityCards = listOf(
                    IdentityCardSpec(
                        id = "card_hale",
                        portraitAssetKey = "portrait_fighter_pilot",
                        caption = "RAF SQUADRON 56",
                        segments = listOf(
                            PanelSegment.Blank("rc_id_1_who"),
                            PanelSegment.Blank("rc_id_1_act"),
                            PanelSegment.Text("the silent bogey diving over the forest canopy."),
                        ),
                    ),
                    IdentityCardSpec(
                        id = "card_mercer",
                        portraitAssetKey = "portrait_whistleblower",
                        caption = "USAF SECURITY POLICE",
                        segments = listOf(
                            PanelSegment.Blank("rc_id_2_who"),
                            PanelSegment.Blank("rc_id_2_act"),
                            PanelSegment.Text("the radiation spike inside the three tripod prints."),
                        ),
                    ),
                    IdentityCardSpec(
                        id = "card_ashford",
                        portraitAssetKey = "portrait_mi6_liaison",
                        caption = "WHITEHALL SPECIAL DESK",
                        segments = listOf(
                            PanelSegment.Blank("rc_id_3_who"),
                            PanelSegment.Blank("rc_id_3_act"),
                            PanelSegment.Text("all base radiation logs under the Official Secrets Act."),
                        ),
                    ),
                ),
                solvedSummary = "Cmdr. Hale intercepted the bogey, Sgt. Mercer measured the ground radiation, and Claire Ashford impounded the tapes.",
            ),
            DeductionPanelSpec(
                id = "panel_rc_forensics",
                kind = DeductionPanelKind.FORENSICS,
                title = "SENSOR & RADIATION LOG",
                subtitle = "Document the verified optical, radar, and dosimeter measurements.",
                blanks = listOf(
                    BlankSlotSpec("rc_for_craft", setOf(wDelta), WordCategory.DETAIL),
                    BlankSlotSpec("rc_for_speed", setOf(wTurn1800), WordCategory.DETAIL),
                    BlankSlotSpec("rc_for_rad", setOf(wRad10x), WordCategory.DETAIL),
                    BlankSlotSpec("rc_for_target", setOf(wNuclear), WordCategory.DETAIL),
                ),
                proseLines = listOf(
                    listOf(
                        PanelSegment.Text("OPTICAL SILHOUETTE: 9-meter"),
                        PanelSegment.Blank("rc_for_craft"),
                        PanelSegment.Text("tracked making a 90° turn at"),
                        PanelSegment.Blank("rc_for_speed"),
                        PanelSegment.Text("."),
                    ),
                    listOf(
                        PanelSegment.Text("GROUND ASSAY: Tripod impressions registered"),
                        PanelSegment.Blank("rc_for_rad"),
                        PanelSegment.Text("directly adjacent to the"),
                        PanelSegment.Blank("rc_for_target"),
                        PanelSegment.Text("."),
                    ),
                ),
                solvedSummary = "Verified 9-meter obsidian delta, 1,800-knot right-angle turn, and 10x radiation beside NATO nuclear bunkers.",
            ),
            DeductionPanelSpec(
                id = "panel_rc_summary",
                kind = DeductionPanelKind.SUMMARY,
                title = "DECLASSIFIED SUFFOLK REPORT",
                subtitle = "Complete the final East Gate incident and cover-up summary.",
                blanks = listOf(
                    BlankSlotSpec("rc_sum_time", setOf(w0118), WordCategory.DETAIL),
                    BlankSlotSpec("rc_sum_blame", setOf(wBlamed), WordCategory.ACTION),
                    BlankSlotSpec("rc_sum_cover", setOf(wLighthouse), WordCategory.DETAIL),
                    BlankSlotSpec("rc_sum_doc", setOf(wUkusa), WordCategory.DETAIL),
                    BlankSlotSpec("rc_sum_cell", setOf(wBlackVault), WordCategory.DETAIL),
                ),
                proseLines = listOf(
                    listOf(
                        PanelSegment.Text("Following the"),
                        PanelSegment.Blank("rc_sum_time"),
                        PanelSegment.Text("forest descent, Whitehall"),
                        PanelSegment.Blank("rc_sum_blame"),
                        PanelSegment.Text("patrol reports on the"),
                        PanelSegment.Blank("rc_sum_cover"),
                        PanelSegment.Text("."),
                    ),
                    listOf(
                        PanelSegment.Text("Meanwhile, an eyes-only"),
                        PanelSegment.Blank("rc_sum_doc"),
                        PanelSegment.Text("transferred every sensor tape to the"),
                        PanelSegment.Blank("rc_sum_cell"),
                        PanelSegment.Text("."),
                    ),
                ),
                solvedSummary = "01:18Z landing covered up as the Orford Lighthouse while a UKUSA cable routed all tapes to NATO Black-Vault.",
            ),
        ),
    )
}
