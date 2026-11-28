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
import com.ufo.dossier.domain.model.SpectrometerSpec
import com.ufo.dossier.domain.model.UvMarkerSpec
import com.ufo.dossier.domain.model.WordCategory
import com.ufo.dossier.domain.model.WordTokenSpec
import com.ufo.dossier.domain.scenario.CaseIds

/**
 * CASE 01: INCIDENT 1994 — HANGAR 18 (LINCOLN COUNTY, NEVADA)
 * Freeze-Frame Exploration + Word Bank Extraction + Redacted Fill-in-the-Blank Deduction.
 */
internal fun hangar18Scenario(): CaseScenario {
    // Word IDs — PEOPLE
    val wVance = "w_h18_vance"
    val wMorales = "w_h18_morales"
    val wRostova = "w_h18_rostova"
    val wGray = "w_h18_gray"
    val wHollis = "w_h18_hollis" // Decoy: ordered the wipe, never touched the reel
    val wPruitt = "w_h18_pruitt" // Decoy: reached the ring after Morales

    // Word IDs — ACTIONS
    val wSmuggled = "w_h18_smuggled"
    val wSurveyed = "w_h18_surveyed"
    val wFabricated = "w_h18_fabricated"
    val wEvacuated = "w_h18_evacuated"
    val wSealed = "w_h18_sealed"
    val wErased = "w_h18_erased" // Decoy: what happened to the primary tape

    // Word IDs — DATA & CLUES (including plausible red herrings!)
    val w0211 = "w_h18_0211z"
    val w0315 = "w_h18_0315z"
    val wDrop14 = "w_h18_1_4s"
    val wOblate = "w_h18_oblate_craft"
    val wMicrowave = "w_h18_microwave_pulse"
    val wJetFuel = "w_h18_jet_fuel" // Red herring
    val wWaveguide = "w_h18_waveguide"
    val wAurora = "w_h18_aurora_drone" // Red herring / cover story
    val wBalloon = "w_h18_weather_balloon" // Red herring
    val wAquarius = "w_h18_project_aquarius"
    val wJanet = "w_h18_janet_614"

    return CaseScenario(
        id = CaseIds.HANGAR_18,
        caseCode = "94-H18",
        title = "Incident 1994: Hangar 18",
        subtitle = "Groom Lake Perimeter // Mach-29 Vertical Drop",
        dateLabel = "1994-07-19",
        locationSummary = "SECTOR 4 • NEVADA TEST RANGE",
        briefingSummary = "At 02:11Z something dropped out of the Nevada sky beside Hangar 18, and by dawn the site was sealed. Explore three freeze-frame scenes, scan forensic exhibits, extract key words into your bank, and declassify the three redacted panels.",
        initialSceneAssetKey = "scene_desert_hangar",
        initialDispatchNote = "EXPLORE MODE: Tap any outlined clue on the scene to read speech bubbles, check pockets, or run forensic scans.",
        introduction = listOf(
            "19 JULY 1994 — 02:11 ZULU. NORAD tracking logged an object falling straight down over the Nevada Test Range. No re-entry burn. No sonic boom.",
            "By sunrise Sector 4 was sealed. Patrol cars were turned back on Highway 375, the Hangar 18 duty roster had been wiped, and the official word was a training accident.",
            "Three frames survived the purge. Study them closely, Investigator. Someone in them is lying.",
        ),
        scenes = listOf(
            SceneTableauSpec(
                id = "scene_h18_arroyo",
                title = "Arroyo Seco Crash Ring",
                shortTabLabel = "ARROYO",
                subtitle = "02:11Z freeze-frame — inspect the hovering craft, patrol cruiser, vitrified crater, and approaching convoy.",
                sceneAssetKey = "scene_arroyo_freeze_frame",
                hotspots = listOf(
                    SceneHotspotSpec(
                        id = "hs_h18_craft_visual",
                        label = "HOVERING CRAFT",
                        kind = HotspotKind.VISUAL,
                        xFraction = 0.36f,
                        yFraction = 0.16f,
                        zoomScale = 2.4f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.365f, 0.064f,
                                0.418f, 0.088f,
                                0.503f, 0.145f,
                                0.445f, 0.186f,
                                0.410f, 0.207f,
                                0.365f, 0.214f,
                                0.318f, 0.207f,
                                0.282f, 0.186f,
                                0.228f, 0.146f,
                                0.312f, 0.088f,
                            ),
                        ),
                        summaryText = "Visual inspection above the canyon mesa: a smooth, featureless OBLATE CRAFT hovering dead-silent with a pale underbelly corona — zero wings, propellers, or jet contrails.",
                        extractableWordIds = listOf(wOblate),
                    ),
                    SceneHotspotSpec(
                        id = "hs_h18_morales_speech",
                        label = "SHERIFF'S RADIO",
                        kind = HotspotKind.SPEECH,
                        xFraction = 0.21f,
                        yFraction = 0.46f,
                        zoomScale = 2.1f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.175f, 0.238f,
                                0.242f, 0.276f,
                                0.224f, 0.395f,
                                0.275f, 0.438f,
                                0.315f, 0.568f,
                                0.418f, 0.655f,
                                0.414f, 0.698f,
                                0.295f, 0.630f,
                                0.290f, 0.740f,
                                0.305f, 0.992f,
                                0.158f, 0.992f,
                                0.142f, 0.740f,
                                0.125f, 0.635f,
                                0.130f, 0.478f,
                                0.170f, 0.418f,
                                0.128f, 0.365f,
                                0.155f, 0.262f,
                            ),
                        ),
                        portraitAssetKey = "portrait_sheriff",
                        speakerName = "Sheriff Walt Morales",
                        speakerRole = "LINCOLN COUNTY PATROL",
                        summaryText = "\"Dispatch, this is SHERIFF MORALES. At 02:11Z my cruiser headlights and radio died flat. I SURVEYED the scorched sand ring by flashlight alone. DEPUTY PRUITT only rolled up after those unmarked trucks crested the ridge.\"",
                        extractableWordIds = listOf(wMorales, w0211, wSurveyed, wPruitt),
                    ),
                    SceneHotspotSpec(
                        id = "hs_h18_soil_scan",
                        label = "VITRIFIED RING",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.68f,
                        yFraction = 0.78f,
                        zoomScale = 2.2f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.500f, 0.775f,
                                0.555f, 0.710f,
                                0.650f, 0.688f,
                                0.765f, 0.692f,
                                0.865f, 0.725f,
                                0.908f, 0.780f,
                                0.860f, 0.835f,
                                0.755f, 0.868f,
                                0.630f, 0.860f,
                                0.535f, 0.825f,
                            ),
                            ClueOutline.smooth(
                                0.660f, 0.865f,
                                0.662f, 0.810f,
                                0.685f, 0.795f,
                                0.702f, 0.825f,
                                0.688f, 0.880f,
                                0.678f, 0.920f,
                                0.642f, 0.938f,
                                0.618f, 0.925f,
                                0.630f, 0.880f,
                            ),
                        ),
                        artifactAssetKey = "artifact_burn_ring_soil",
                        summaryText = "Glassy crust fused across a 14-meter desert depression — notice the open brass compass deflected on the rim and zero jet-fuel scorch. Run the Multi-Band UV Assay to isolate genuine vitrified isotopes from desert mineral decoys.",
                        scannedText = "UV ASSAY COMPLETE: Sand flash-fused at 2,400°C by a coherent MICROWAVE PULSE. Zero JP-7 JET FUEL traces found — ruling out any conventional jet exhaust.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.UV_SCANNER,
                            difficulty = 1,
                            uvBands = listOf("254nm", "365nm"),
                            uvMarkers = listOf(
                                UvMarkerSpec(0.26f, 0.64f, bandIndex = 0, isDecoy = false, label = "SILICA MELT"),
                                UvMarkerSpec(0.74f, 0.30f, bandIndex = 0, isDecoy = false, label = "RF VITRITE"),
                                UvMarkerSpec(0.48f, 0.48f, bandIndex = 0, isDecoy = true, label = "QUARTZ GLINT"),
                                UvMarkerSpec(0.58f, 0.72f, bandIndex = 1, isDecoy = false, label = "MICROWAVE RING"),
                                UvMarkerSpec(0.30f, 0.32f, bandIndex = 1, isDecoy = true, label = "DESERT ALKALI"),
                            ),
                        ),
                        extractableWordIds = listOf(wMicrowave, wJetFuel),
                    ),
                    SceneHotspotSpec(
                        id = "hs_h18_convoy_visual",
                        label = "HWY 375 CONVOY",
                        kind = HotspotKind.VISUAL,
                        xFraction = 0.86f,
                        yFraction = 0.47f,
                        zoomScale = 2.6f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.816f, 0.395f,
                                0.885f, 0.392f,
                                0.905f, 0.435f,
                                0.922f, 0.472f,
                                0.916f, 0.510f,
                                0.866f, 0.520f,
                                0.820f, 0.490f,
                                0.815f, 0.435f,
                            ),
                            ClueOutline.sharp(
                                0.710f, 0.394f,
                                0.755f, 0.392f,
                                0.768f, 0.432f,
                                0.766f, 0.464f,
                                0.735f, 0.472f,
                                0.712f, 0.456f,
                            ),
                            ClueOutline.sharp(
                                0.928f,
                                0.488f,
                                0.958f,
                                0.490f,
                                0.955f,
                                0.545f,
                                0.926f,
                                0.542f,
                            ),
                        ),
                        summaryText = "Visual inspection on the canyon ridge: two unmarked military trucks rolling past the HWY 375 road marker with bright floodlights — federal containment arrived minutes after the drop to seal the road.",
                        extractableWordIds = emptyList(),
                    ),
                ),
            ),
            SceneTableauSpec(
                id = "scene_h18_tarmac",
                title = "Sector 4 — Hangar 18 Tarmac",
                shortTabLabel = "HANGAR 18",
                subtitle = "03:15Z freeze-frame — inspect the officer's flight bag, the blast-door track, and the departure board.",
                // Staged tableau: every hotspot's subject is drawn in the art. Pin positions and
                // word marks are measured off the 1376x768 image and must be re-measured if the
                // art is replaced.
                sceneAssetKey = "scene_h18_tarmac_freeze",
                hotspots = listOf(
                    SceneHotspotSpec(
                        id = "hs_h18_vance_speech",
                        label = "RADAR OFFICER",
                        kind = HotspotKind.SPEECH,
                        xFraction = 0.16f,
                        yFraction = 0.36f,
                        zoomScale = 1.65f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.165f, 0.228f,
                                0.192f, 0.292f,
                                0.188f, 0.365f,
                                0.240f, 0.388f,
                                0.292f, 0.495f,
                                0.318f, 0.640f,
                                0.282f, 0.650f,
                                0.254f, 0.530f,
                                0.252f, 0.695f,
                                0.242f, 0.870f,
                                0.278f, 0.958f,
                                0.174f, 0.958f,
                                0.170f, 0.750f,
                                0.156f, 0.620f,
                                0.095f, 0.660f,
                                0.072f, 0.722f,
                                0.068f, 0.655f,
                                0.088f, 0.545f,
                                0.108f, 0.422f,
                                0.140f, 0.365f,
                                0.116f, 0.295f,
                            ),
                        ),
                        // His name is stencilled on the flight bag.
                        wordMarks = listOf(
                            SceneWordMark(wVance, x = 0.312f, y = 0.762f, width = 0.055f, height = 0.080f),
                        ),
                        portraitAssetKey = "portrait_radar_operator",
                        speakerName = "Capt. Marcus Vance",
                        speakerRole = "NORAD TRACKING DESK",
                        summaryText = "\"Keep your voice down—I'm CAPT. VANCE. MAJ. HOLLIS ERASED the primary radar tape at 02:15Z, but I SMUGGLED the backup 9-track reel out in my flight bag before security locked the tower.\"",
                        extractableWordIds = listOf(wVance, wSmuggled, wHollis, wErased),
                    ),
                    SceneHotspotSpec(
                        id = "hs_h18_radar_scan",
                        label = "9-TRACK REEL",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.33f,
                        yFraction = 0.68f,
                        zoomScale = 2.6f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.292f, 0.658f,
                                0.326f, 0.664f,
                                0.342f, 0.688f,
                                0.384f, 0.730f,
                                0.370f, 0.766f,
                                0.378f, 0.828f,
                                0.320f, 0.916f,
                                0.268f, 0.905f,
                                0.260f, 0.822f,
                                0.252f, 0.760f,
                                0.264f, 0.708f,
                            ),
                        ),
                        artifactAssetKey = "artifact_radar_tape",
                        summaryText = "Vance's smuggled NORAD tracking tape. Triangulate the 3 desert radar stations on the PPI Radar Scope to lock the anomalous drop vector.",
                        scannedText = "TELEMETRY LOCKED: At 02:11Z target plunged from 62,000 ft to 400 ft in 1.4 SECONDS (Mach 29) with zero sonic boom.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.RADAR_TRIANGULATOR,
                            difficulty = 1,
                            lockHoldSeconds = 1.4f,
                            radar = RadarTriangulationSpec(
                                stations = listOf(
                                    RadarStationSpec("NELLIS", 0.16f, 0.24f),
                                    RadarStationSpec("GROOM", 0.85f, 0.26f),
                                    RadarStationSpec("TONOPAH", 0.48f, 0.88f),
                                ),
                                blips = listOf(
                                    RadarBlipSpec(0.64f, 0.42f, isTarget = true, stage = 0, label = "MACH-29"),
                                    RadarBlipSpec(0.32f, 0.48f, isTarget = false, stage = -1, label = "CIV-AIR"),
                                    RadarBlipSpec(0.54f, 0.69f, isTarget = false, stage = -1, label = "CHAFF"),
                                ),
                                stages = 1,
                                bearingToleranceDeg = 8.5f,
                                sweepPeriodSec = 4.4f,
                            ),
                        ),
                        extractableWordIds = listOf(wDrop14),
                    ),
                    SceneHotspotSpec(
                        id = "hs_h18_shard_scan",
                        label = "BLAST DOOR DEBRIS",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.58f,
                        yFraction = 0.68f,
                        zoomScale = 2.8f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.562f, 0.785f,
                                0.578f, 0.742f,
                                0.610f, 0.705f,
                                0.594f, 0.772f,
                                0.575f, 0.790f,
                            ),
                        ),
                        artifactAssetKey = "artifact_metamaterial_shard",
                        summaryText = "Metallic sliver wedged beside the blast-door track. Balance the 5 coupled coils on the Isotope Mass Spectrometer.",
                        scannedText = "SPECTROMETRY COMPLETE: 26-layer BI/MG WAVEGUIDE engineered with non-terrestrial Mg-26 isotope ratios.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.SPECTROMETER,
                            difficulty = 1,
                            spectrometer = SpectrometerSpec(
                                channelLabels = listOf("Mg-24", "Mg-25", "Mg-26", "Bi-209", "Te-128"),
                                targetLevels = listOf(3, 3, 5, 5, 3),
                                coilEffects = listOf(
                                    listOf(1, 1, 0, 0, 0),
                                    listOf(0, 1, 1, 0, 0),
                                    listOf(0, 0, 1, 1, 0),
                                    listOf(0, 0, 0, 1, 1),
                                    listOf(1, 0, 1, 0, 1),
                                ),
                                solutionCoils = listOf(2, 1, 3, 2, 1),
                                maxCoilStep = 3,
                            ),
                        ),
                        extractableWordIds = listOf(wWaveguide),
                    ),
                    SceneHotspotSpec(
                        id = "hs_h18_departure_board",
                        label = "DEPARTURE BOARD",
                        kind = HotspotKind.VISUAL,
                        xFraction = 0.73f,
                        yFraction = 0.44f,
                        zoomScale = 2.5f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.682f,
                                0.460f,
                                0.784f,
                                0.452f,
                                0.784f,
                                0.538f,
                                0.682f,
                                0.544f,
                            ),
                        ),
                        // Flight and departure time are chalked in plain sight above the guard shack.
                        wordMarks = listOf(
                            SceneWordMark(wJanet, x = 0.692f, y = 0.464f, width = 0.080f, height = 0.030f),
                            SceneWordMark(w0315, x = 0.723f, y = 0.502f, width = 0.053f, height = 0.030f),
                        ),
                        summaryText = "Chalk departure board bolted above the tarmac guard shack: unscheduled transport JANET 614 cleared for takeoff at 03:15Z — one hour after the Arroyo drop.",
                        extractableWordIds = listOf(wJanet, w0315),
                    ),
                    SceneHotspotSpec(
                        id = "hs_h18_manifest_scan",
                        label = "CARGO RAMP",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.86f,
                        yFraction = 0.67f,
                        zoomScale = 2.4f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.678f,
                                0.612f,
                                0.700f,
                                0.625f,
                                0.690f,
                                0.676f,
                                0.669f,
                                0.662f,
                            ),
                            ClueOutline.smooth(
                                0.812f, 0.740f,
                                0.812f, 0.675f,
                                0.840f, 0.662f,
                                0.872f, 0.665f,
                                0.905f, 0.688f,
                                0.910f, 0.728f,
                                0.858f, 0.744f,
                            ),
                        ),
                        artifactAssetKey = "artifact_flight_manifest",
                        summaryText = "Scrambled cargo manifest relay clipped to the guard shack while ground crew hoist a frosted cylinder up jet 614's ramp. Route both buses on the Crypto Signal Patchbay.",
                        scannedText = "MANIFEST RELAY DECODED: Unscheduled transport JANET 614 scrambled at 03:15Z and EVACUATED supercooled hull cryostats — proving a reactive cover-up one hour after the drop.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.SIGNAL_PATCHBAY,
                            difficulty = 1,
                            patchbay = SignalPatchbaySpec(
                                rows = 4,
                                cols = 4,
                                cells = listOf(
                                    // Row 0: AMBER enters (0,0)W -> (0,1)S; TEAL exits (0,3)E
                                    PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 1, solvedRotation = 0),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 0, solvedRotation = 2),
                                    PatchCellSpec(PatchTileKind.JAMMED, locked = true),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 3, solvedRotation = 1),
                                    // Row 1: TEAL enters (1,0) from S -> E into BRIDGE(1,1) -> CP(1,2) -> (1,3)N
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 3, solvedRotation = 1),
                                    PatchCellSpec(PatchTileKind.BRIDGE, locked = true),
                                    PatchCellSpec(
                                        PatchTileKind.STRAIGHT,
                                        initialRotation = 1,
                                        solvedRotation = 0,
                                        isCheckpoint = true,
                                    ),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 1, solvedRotation = 3),
                                    // Row 2: TEAL rises (2,0)N-S; AMBER drops (2,1)N-S; decoy (2,2); JAMMED(2,3)
                                    PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 0, solvedRotation = 1),
                                    PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 0, solvedRotation = 1),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 1, solvedRotation = 2),
                                    PatchCellSpec(PatchTileKind.JAMMED, locked = true),
                                    // Row 3: TEAL enters (3,0)W -> N; AMBER turns (3,1)N->E -> CP(3,2) -> OUT(3,3)E
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 1, solvedRotation = 3),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 2, solvedRotation = 0),
                                    PatchCellSpec(
                                        PatchTileKind.STRAIGHT,
                                        initialRotation = 1,
                                        solvedRotation = 0,
                                        isCheckpoint = true,
                                    ),
                                    PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 1, solvedRotation = 0),
                                ),
                                inputs = listOf(
                                    PatchPortSpec(row = 0, col = 0, side = 3, channel = 0),
                                    PatchPortSpec(row = 3, col = 0, side = 3, channel = 1),
                                ),
                                outputs = listOf(
                                    PatchPortSpec(row = 3, col = 3, side = 1, channel = 0),
                                    PatchPortSpec(row = 0, col = 3, side = 1, channel = 1),
                                ),
                            ),
                        ),
                        extractableWordIds = listOf(wEvacuated),
                    ),
                ),
            ),
            SceneTableauSpec(
                id = "scene_h18_bunker",
                title = "Sub-Level 3 Command Bunker",
                shortTabLabel = "SUB-LEVEL 3",
                subtitle = "Underground vault beneath Hangar 18 during the pre-dawn shred order.",
                sceneAssetKey = "scene_h18_bunker_freeze",
                hotspots = listOf(
                    SceneHotspotSpec(
                        id = "hs_h18_rostova_speech",
                        label = "DIRECTOR ROSTOVA",
                        kind = HotspotKind.SPEECH,
                        xFraction = 0.22f,
                        yFraction = 0.42f,
                        zoomScale = 2.1f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.215f, 0.275f,
                                0.256f, 0.305f,
                                0.262f, 0.405f,
                                0.312f, 0.458f,
                                0.348f, 0.598f,
                                0.345f, 0.678f,
                                0.295f, 0.715f,
                                0.250f, 0.735f,
                                0.236f, 0.685f,
                                0.220f, 0.685f,
                                0.146f, 0.685f,
                                0.158f, 0.590f,
                                0.180f, 0.465f,
                                0.186f, 0.400f,
                                0.176f, 0.325f,
                            ),
                        ),
                        wordMarks = listOf(
                            SceneWordMark(wRostova, x = 0.264f, y = 0.562f, width = 0.038f, height = 0.052f),
                        ),
                        portraitAssetKey = "portrait_project_director",
                        speakerName = "Dr. Elena Rostova",
                        speakerRole = "HANGAR 18 PROGRAM DIRECTOR",
                        summaryText = "\"I am DR. ROSTOVA. Vance panicked over a scheduled Mach-6 AURORA DRONE test—and if county deputies saw lights, tell the press it was a WEATHER BALLOON.\"",
                        extractableWordIds = listOf(wRostova, wAurora, wBalloon),
                    ),
                    SceneHotspotSpec(
                        id = "hs_h18_burnbag_pocket",
                        label = "SHREDDER MEMO",
                        kind = HotspotKind.POCKET,
                        xFraction = 0.44f,
                        yFraction = 0.68f,
                        zoomScale = 2.4f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.365f, 0.752f,
                                0.450f, 0.695f,
                                0.484f, 0.724f,
                                0.546f, 0.735f,
                                0.530f, 0.822f,
                                0.466f, 0.806f,
                                0.432f, 0.832f,
                            ),
                        ),
                        wordMarks = listOf(
                            SceneWordMark(wFabricated, x = 0.376f, y = 0.700f, width = 0.088f, height = 0.068f),
                        ),
                        artifactAssetKey = "artifact_redacted_memo",
                        summaryText = "Half-shredded memo splayed beside Rostova's cross-cut shredder: \"Urgent — FABRICATED Aurora press sheet ready. Transfer non-ballistic hull before 04:00Z.\"",
                        extractableWordIds = listOf(wFabricated),
                    ),
                    SceneHotspotSpec(
                        id = "hs_h18_floppy_scan",
                        label = "VAULT FLOPPY DRIVE",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.65f,
                        yFraction = 0.55f,
                        zoomScale = 2.2f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.580f, 0.476f,
                                0.718f, 0.472f,
                                0.734f, 0.502f,
                                0.734f, 0.676f,
                                0.758f, 0.708f,
                                0.758f, 0.782f,
                                0.714f, 0.790f,
                                0.716f, 0.812f,
                                0.654f, 0.818f,
                                0.635f, 0.798f,
                                0.602f, 0.806f,
                                0.556f, 0.734f,
                                0.556f, 0.672f,
                                0.578f, 0.668f,
                                0.558f, 0.520f,
                            ),
                        ),
                        artifactAssetKey = "artifact_encrypted_floppy",
                        summaryText = "Encrypted 3.5\" cipher diskette inside the Sub-Level 3 terminal. Deduce the 4-rotor clearance key on the Crypto Rotor Lock before security trips.",
                        scannedText = "CIPHER CRACKED: Custody key table confirms PROJECT AQUARIUS holds exclusive reverse-engineering jurisdiction over the Sector 4 hull.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.CIPHER_TUMBLER,
                            difficulty = 1,
                            cipherCode = "9S41",
                            cipherClue = "ALL 4 UNIQUE · LETTER IN SLOT 2 · 3 DIGITS SUM TO 14",
                            rotorCharset = "01479S",
                            maxAttempts = 6,
                        ),
                        extractableWordIds = listOf(wAquarius),
                    ),
                    SceneHotspotSpec(
                        id = "hs_h18_gray_note",
                        label = "LOCKDOWN ORDER",
                        kind = HotspotKind.NOTE,
                        xFraction = 0.89f,
                        yFraction = 0.48f,
                        zoomScale = 2.4f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.864f,
                                0.400f,
                                0.940f,
                                0.382f,
                                0.938f,
                                0.596f,
                                0.864f,
                                0.585f,
                            ),
                        ),
                        wordMarks = listOf(
                            SceneWordMark(wSealed, x = 0.867f, y = 0.435f, width = 0.070f, height = 0.100f),
                            SceneWordMark(wGray, x = 0.893f, y = 0.558f, width = 0.035f, height = 0.025f),
                        ),
                        portraitAssetKey = "portrait_man_in_black",
                        speakerName = "Special Liaison 'Mr. Gray'",
                        speakerRole = "OVERSIGHT SANITIZATION UNIT",
                        summaryText = "Signed gate order pinned to the blast door: \"By authority of MR. GRAY, perimeter roads are SEALED effective 04:00Z pending hull evacuation.\"",
                        extractableWordIds = listOf(wGray, wSealed),
                    ),
                ),
            ),
        ),
        wordPool = listOf(
            WordTokenSpec(wVance, "CAPT. VANCE", WordCategory.PERSON),
            WordTokenSpec(wMorales, "SHERIFF MORALES", WordCategory.PERSON),
            WordTokenSpec(wRostova, "DR. ROSTOVA", WordCategory.PERSON),
            WordTokenSpec(wGray, "MR. GRAY", WordCategory.PERSON),
            WordTokenSpec(wHollis, "MAJ. HOLLIS", WordCategory.PERSON),
            WordTokenSpec(wPruitt, "DEPUTY PRUITT", WordCategory.PERSON),
            WordTokenSpec(wSmuggled, "SMUGGLED", WordCategory.ACTION),
            WordTokenSpec(wSurveyed, "SURVEYED", WordCategory.ACTION),
            WordTokenSpec(wFabricated, "FABRICATED", WordCategory.ACTION),
            WordTokenSpec(wEvacuated, "EVACUATED", WordCategory.ACTION),
            WordTokenSpec(wSealed, "SEALED", WordCategory.ACTION),
            WordTokenSpec(wErased, "ERASED", WordCategory.ACTION),
            WordTokenSpec(w0211, "02:11Z", WordCategory.DETAIL),
            WordTokenSpec(w0315, "03:15Z", WordCategory.DETAIL),
            WordTokenSpec(wDrop14, "1.4 SECONDS", WordCategory.DETAIL),
            WordTokenSpec(wOblate, "OBLATE CRAFT", WordCategory.DETAIL),
            WordTokenSpec(wMicrowave, "MICROWAVE PULSE", WordCategory.DETAIL),
            WordTokenSpec(wJetFuel, "JP-7 JET FUEL", WordCategory.DETAIL),
            WordTokenSpec(wWaveguide, "BI/MG WAVEGUIDE", WordCategory.DETAIL),
            WordTokenSpec(wAurora, "AURORA DRONE", WordCategory.DETAIL),
            WordTokenSpec(wBalloon, "WEATHER BALLOON", WordCategory.DETAIL),
            WordTokenSpec(wAquarius, "PROJECT AQUARIUS", WordCategory.DETAIL),
            WordTokenSpec(wJanet, "JANET 614", WordCategory.DETAIL),
        ),
        panels = listOf(
            DeductionPanelSpec(
                id = "panel_h18_identities",
                kind = DeductionPanelKind.IDENTITIES,
                title = "PERSONNEL & ACTIONS",
                subtitle = "Identify each witness and what they actually did on the night of July 19, 1994.",
                blanks = listOf(
                    BlankSlotSpec("h18_id_1_who", setOf(wVance), WordCategory.PERSON),
                    BlankSlotSpec("h18_id_1_act", setOf(wSmuggled), WordCategory.ACTION),
                    BlankSlotSpec("h18_id_2_who", setOf(wMorales), WordCategory.PERSON),
                    BlankSlotSpec("h18_id_2_act", setOf(wSurveyed), WordCategory.ACTION),
                    BlankSlotSpec("h18_id_3_who", setOf(wRostova), WordCategory.PERSON),
                    BlankSlotSpec("h18_id_3_act", setOf(wFabricated), WordCategory.ACTION),
                ),
                identityCards = listOf(
                    IdentityCardSpec(
                        id = "card_vance",
                        portraitAssetKey = "portrait_radar_operator",
                        caption = "NORAD RADAR DESK",
                        segments = listOf(
                            PanelSegment.Blank("h18_id_1_who"),
                            PanelSegment.Text("secretly"),
                            PanelSegment.Blank("h18_id_1_act"),
                            PanelSegment.Text("the 9-track tracking reel before the tower wipe."),
                        ),
                    ),
                    IdentityCardSpec(
                        id = "card_morales",
                        portraitAssetKey = "portrait_sheriff",
                        caption = "LINCOLN COUNTY PATROL",
                        segments = listOf(
                            PanelSegment.Blank("h18_id_2_who"),
                            PanelSegment.Text("first"),
                            PanelSegment.Blank("h18_id_2_act"),
                            PanelSegment.Text("the vitrified sand ring at Arroyo Seco."),
                        ),
                    ),
                    IdentityCardSpec(
                        id = "card_rostova",
                        portraitAssetKey = "portrait_project_director",
                        caption = "SUB-LEVEL 3 DIRECTOR",
                        segments = listOf(
                            PanelSegment.Blank("h18_id_3_who"),
                            PanelSegment.Text("deliberately"),
                            PanelSegment.Blank("h18_id_3_act"),
                            PanelSegment.Text("the Mach-6 test-flight cover story."),
                        ),
                    ),
                ),
                solvedSummary = "Capt. Vance smuggled the radar reel, Sheriff Morales surveyed the landing ring, and Dr. Rostova fabricated the Aurora cover.",
            ),
            DeductionPanelSpec(
                id = "panel_h18_forensics",
                kind = DeductionPanelKind.FORENSICS,
                title = "FORENSIC TELEMETRY LOG",
                subtitle = "Reconstruct the verified physical and radar readings (ignore cover-story decoys).",
                blanks = listOf(
                    BlankSlotSpec("h18_for_craft", setOf(wOblate), WordCategory.DETAIL),
                    BlankSlotSpec("h18_for_drop", setOf(wDrop14), WordCategory.DETAIL),
                    BlankSlotSpec("h18_for_soil", setOf(wMicrowave), WordCategory.DETAIL),
                    BlankSlotSpec("h18_for_hull", setOf(wWaveguide), WordCategory.DETAIL),
                    BlankSlotSpec("h18_for_prog", setOf(wAquarius), WordCategory.DETAIL),
                ),
                proseLines = listOf(
                    listOf(
                        PanelSegment.Text("OBJECT TYPE:"),
                        PanelSegment.Blank("h18_for_craft"),
                        PanelSegment.Text("descending 62,000 ft in"),
                        PanelSegment.Blank("h18_for_drop"),
                        PanelSegment.Text("."),
                    ),
                    listOf(
                        PanelSegment.Text("GROUND TRACE: Sand vitrified via"),
                        PanelSegment.Blank("h18_for_soil"),
                        PanelSegment.Text("with zero hydrocarbon residue."),
                    ),
                    listOf(
                        PanelSegment.Text("HULL SAMPLE: 26-layer"),
                        PanelSegment.Blank("h18_for_hull"),
                        PanelSegment.Text("claimed by"),
                        PanelSegment.Blank("h18_for_prog"),
                        PanelSegment.Text("."),
                    ),
                ),
                solvedSummary = "Verified Mach-29 oblate craft, 1.4s drop, microwave-vitrified silica, Bi/Mg waveguide shard, and Project Aquarius custody.",
            ),
            DeductionPanelSpec(
                id = "panel_h18_summary",
                kind = DeductionPanelKind.SUMMARY,
                title = "DECLASSIFIED INCIDENT REPORT",
                subtitle = "Complete the final chronological reconstruction to close Case 94-H18.",
                blanks = listOf(
                    BlankSlotSpec("h18_sum_time1", setOf(w0211), WordCategory.DETAIL),
                    BlankSlotSpec("h18_sum_cover", setOf(wAurora), WordCategory.DETAIL),
                    BlankSlotSpec("h18_sum_time2", setOf(w0315), WordCategory.DETAIL),
                    BlankSlotSpec("h18_sum_flight", setOf(wJanet), WordCategory.DETAIL),
                    BlankSlotSpec("h18_sum_evac", setOf(wEvacuated), WordCategory.ACTION),
                    BlankSlotSpec("h18_sum_gray", setOf(wGray), WordCategory.PERSON),
                ),
                proseLines = listOf(
                    listOf(
                        PanelSegment.Text("At"),
                        PanelSegment.Blank("h18_sum_time1"),
                        PanelSegment.Text("an anomalous craft dropped over Sector 4, which leadership blamed on an"),
                        PanelSegment.Blank("h18_sum_cover"),
                        PanelSegment.Text("."),
                    ),
                    listOf(
                        PanelSegment.Text("One hour later at"),
                        PanelSegment.Blank("h18_sum_time2"),
                        PanelSegment.Text(", unscheduled flight"),
                        PanelSegment.Blank("h18_sum_flight"),
                        PanelSegment.Text("quietly"),
                        PanelSegment.Blank("h18_sum_evac"),
                        PanelSegment.Text("the hull cryostats while"),
                        PanelSegment.Blank("h18_sum_gray"),
                        PanelSegment.Text("locked down Highway 375."),
                    ),
                ),
                solvedSummary = "02:11Z breach masked as an Aurora Drone; 03:15Z JANET 614 evacuated hull cryostats under Mr. Gray's perimeter seal.",
            ),
        ),
    )
}
