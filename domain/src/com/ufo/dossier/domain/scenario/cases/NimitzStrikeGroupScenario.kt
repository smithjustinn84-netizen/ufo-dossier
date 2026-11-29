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
import com.ufo.dossier.domain.model.SignalPatchbaySpec
import com.ufo.dossier.domain.model.SpectrometerSpec
import com.ufo.dossier.domain.model.WordCategory
import com.ufo.dossier.domain.model.WordTokenSpec
import com.ufo.dossier.domain.scenario.CaseIds

/**
 * CASE 05: INCIDENT 2004 — NIMITZ STRIKE GROUP (SOCAL OPAREA / USS NIMITZ CVN-68)
 * Naval Carrier UAP Investigation: Tic Tac Intercept + Aegis SPY-1 Tracks + Gimbal & Go Fast ATFLIR.
 */
internal fun nimitzStrikeGroupScenario(): CaseScenario {
    // Word IDs — PEOPLE
    val wCallahan = "w_nm_callahan"
    val wDelgado = "w_nm_delgado"
    val wSloane = "w_nm_sloane"
    val wDietrich = "w_nm_dietrich" // Wingman decoy
    val wBoyd = "w_nm_capt_boyd" // Cruiser CO decoy

    // Word IDs — ACTIONS
    val wEngaged = "w_nm_engaged"
    val wVectored = "w_nm_vectored"
    val wWiped = "w_nm_wiped"
    val wJammed = "w_nm_jammed"
    val wDismissed = "w_nm_dismissed"
    val wMirrored = "w_nm_mirrored" // Decoy action
    val wRebooted = "w_nm_rebooted" // Decoy action

    // Word IDs — DATA & CLUES (including plausible cover-story red herrings)
    val w1420 = "w_nm_1420z"
    val wUssNimitz = "w_nm_uss_nimitz"
    val wTicTac = "w_nm_40ft_tic_tac"
    val wCapPoint = "w_nm_cap_point"
    val w80kDrop = "w_nm_80000_ft_drop"
    val wGimbal = "w_nm_gimbal_rotation"
    val wGoFast = "w_nm_go_fast_track"
    val wTargetDrone = "w_nm_target_drone" // Red herring
    val wParallaxGlare = "w_nm_parallax_glare" // Official cover story
    val wWeatherBalloon = "w_nm_weather_balloon" // Red herring
    val wSpy1Bricks = "w_nm_spy1_bricks"
    val wAatip = "w_nm_aatip_vault"

    return CaseScenario(
        id = CaseIds.NIMITZ_STRIKE_GROUP,
        caseCode = "04-CSG11",
        title = "Incident 2004: Nimitz Strike Group",
        subtitle = "USS Nimitz CVN-68 // Tic Tac, Gimbal & Go Fast",
        dateLabel = "2004-11-14",
        locationSummary = "SOCAL OPAREA • USS NIMITZ CVN-68",
        briefingSummary = "For two weeks the Aegis cruiser USS Princeton tracked wingless contacts plunging from 80,000 feet off the California coast before VFA-41 fighters intercepted a 40-foot white capsule over churning whitewater. Inspect the carrier flight deck, Aegis CIC, and intelligence ready room to recover the ATFLIR and SPY-1 evidence.",
        initialSceneAssetKey = "scene_nimitz_cover",
        initialDispatchNote = "EXPLORE MODE: Inspect the USS Nimitz flight deck, USS Princeton Aegis CIC, and intel ready room to separate sensor-glare excuses from naval telemetry.",
        introduction = listOf(
            "14 NOVEMBER 2004 — SOCAL OPAREA, OFF CATALINA ISLAND. For fourteen days Aegis operators aboard USS Princeton watched anomalous radar returns drop from 80,000 feet to sea level in under a second.",
            "When VFA-41 Black Aces Super Hornets from USS Nimitz closed in on a 40-foot white capsule hovering above churning water, it mirrored their climb, jammed their radar, and beat them to their classified CAP point sixty miles away.",
            "Hours later plainclothes liaisons landed by helicopter to wipe the Aegis data bricks and seal the ATFLIR targeting tapes. Three frames survived the strike group purge.",
        ),
        scenes = listOf(
            SceneTableauSpec(
                id = "scene_nm_flight_deck",
                title = "USS Nimitz — Flight Deck Catapult 2",
                shortTabLabel = "FLIGHT DECK",
                subtitle = "14:20Z recovery — inspect Fast Eagle 01's pilot, the ATFLIR pod reel, the APG-73 jamming log, and the debrief board.",
                sceneAssetKey = "scene_nm_deck_freeze",
                hotspots = listOf(
                    SceneHotspotSpec(
                        id = "hs_nm_callahan_speech",
                        label = "FAST EAGLE 01",
                        kind = HotspotKind.SPEECH,
                        xFraction = 0.15f,
                        yFraction = 0.45f,
                        zoomScale = 1.75f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.156f, 0.264f,
                                0.176f, 0.293f,
                                0.174f, 0.349f,
                                0.195f, 0.391f,
                                0.205f, 0.495f,
                                0.207f, 0.586f,
                                0.190f, 0.612f,
                                0.185f, 0.729f,
                                0.190f, 0.833f,
                                0.211f, 0.866f,
                                0.174f, 0.875f,
                                0.151f, 0.898f,
                                0.116f, 0.898f,
                                0.115f, 0.781f,
                                0.109f, 0.612f,
                                0.102f, 0.573f,
                                0.081f, 0.534f,
                                0.086f, 0.430f,
                                0.109f, 0.371f,
                                0.137f, 0.349f,
                                0.137f, 0.293f,
                            ),
                        ),
                        portraitAssetKey = "portrait_cmdr_callahan",
                        speakerName = "Cmdr. Pete Callahan",
                        speakerRole = "VFA-41 BLACK ACES • F/A-18F",
                        summaryText = "\"CMDR. CALLAHAN, Fast Eagle 01. At 14:20Z off USS NIMITZ my wingman LT. DIETRICH held high cover while I ENGAGED a smooth white capsule over whitewater—it MIRRORED my climb and vanished without a contrail.\"",
                        extractableWordIds = listOf(wCallahan, w1420, wUssNimitz, wDietrich, wEngaged, wMirrored),
                    ),
                    SceneHotspotSpec(
                        id = "hs_nm_atflir_scan",
                        label = "ATFLIR GIMBAL REEL",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.35f,
                        yFraction = 0.71f,
                        zoomScale = 2.5f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.262f, 0.651f,
                                0.407f, 0.658f,
                                0.440f, 0.703f,
                                0.447f, 0.768f,
                                0.422f, 0.781f,
                                0.392f, 0.768f,
                                0.276f, 0.755f,
                                0.256f, 0.723f,
                            ),
                        ),
                        artifactAssetKey = "artifact_atflir_gimbal",
                        summaryText = "Raytheon ATFLIR infrared targeting tape pulled from the Super Hornet pod. Counter lens-glare drift and skip phantom peaks on the Optical Gate Scrubber.",
                        scannedText = "ATFLIR LOCKED: Frame 22 isolates a solid wingless craft executing a sharp GIMBAL ROTATION directly against a 120-knot headwind with zero infrared exhaust plume.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.FRAME_SCRUBBER,
                            difficulty = 2,
                            targetFrame = 22,
                            totalFrames = 30,
                            phantomFrames = listOf(7, 15, 26),
                            targetSecondary = 0.68f,
                            targetTertiary = 0.56f,
                            driftRate = 0.020f,
                            lockHoldSeconds = 1.8f,
                        ),
                        extractableWordIds = listOf(wGimbal),
                    ),
                    SceneHotspotSpec(
                        id = "hs_nm_tictac_visual",
                        label = "DEBRIEF BOARD",
                        kind = HotspotKind.VISUAL,
                        xFraction = 0.78f,
                        yFraction = 0.36f,
                        zoomScale = 2.4f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.689f,
                                0.232f,
                                0.872f,
                                0.228f,
                                0.872f,
                                0.492f,
                                0.690f,
                                0.497f,
                            ),
                        ),
                        summaryText = "Pilot debrief diagram mounted beside the carrier island: a smooth white 40-FT TIC TAC with two tiny underside appendages, zero control surfaces, and no rotors or exhaust.",
                        extractableWordIds = listOf(wTicTac),
                    ),
                    SceneHotspotSpec(
                        id = "hs_nm_jam_scan",
                        label = "APG-73 JAMMING LOG",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.83f,
                        yFraction = 0.68f,
                        zoomScale = 2.2f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.723f, 0.553f,
                                0.945f, 0.547f,
                                0.948f, 0.781f,
                                0.916f, 0.885f,
                                0.807f, 0.833f,
                                0.756f, 0.846f,
                                0.658f, 0.931f,
                                0.585f, 0.885f,
                                0.727f, 0.749f,
                            ),
                        ),
                        artifactAssetKey = "artifact_apg73_jam_log",
                        summaryText = "Super Hornet APG-73 fire-control radar log captured during the visual merge. Counter active ECM drift across all 3 axes on the Harmonic Oscilloscope.",
                        scannedText = "ECM CONFIRMED: Coherent active noise burst deliberately JAMMED Fast Eagle 01's range-gate radar—ruling out passive atmospheric clutter.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.OSCILLOSCOPE,
                            difficulty = 2,
                            targetPrimary = 0.46f,
                            targetSecondary = 0.74f,
                            targetTertiary = 0.34f,
                            harmonicOrder = 3,
                            driftRate = 0.026f,
                            lockHoldSeconds = 1.9f,
                        ),
                        extractableWordIds = listOf(wJammed),
                    ),
                ),
            ),
            SceneTableauSpec(
                id = "scene_nm_aegis_cic",
                title = "USS Princeton — Aegis CIC",
                shortTabLabel = "AEGIS CIC",
                subtitle = "Guided-missile cruiser combat information center running SPY-1B radar and ATFLIR thermal analysis.",
                sceneAssetKey = "scene_nm_cic_freeze",
                hotspots = listOf(
                    SceneHotspotSpec(
                        id = "hs_nm_delgado_speech",
                        label = "AEGIS RADAR CHIEF",
                        kind = HotspotKind.SPEECH,
                        xFraction = 0.19f,
                        yFraction = 0.49f,
                        zoomScale = 1.9f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.211f, 0.059f,
                                0.251f, 0.078f,
                                0.270f, 0.156f,
                                0.262f, 0.254f,
                                0.254f, 0.280f,
                                0.287f, 0.332f,
                                0.299f, 0.443f,
                                0.304f, 0.547f,
                                0.291f, 0.612f,
                                0.273f, 0.729f,
                                0.283f, 0.807f,
                                0.312f, 0.833f,
                                0.320f, 0.911f,
                                0.287f, 0.944f,
                                0.084f, 0.944f,
                                0.080f, 0.781f,
                                0.062f, 0.651f,
                                0.055f, 0.521f,
                                0.073f, 0.417f,
                                0.109f, 0.326f,
                                0.164f, 0.267f,
                                0.164f, 0.221f,
                                0.154f, 0.182f,
                                0.167f, 0.091f,
                            ),
                        ),
                        portraitAssetKey = "portrait_cpo_delgado",
                        speakerName = "CPO Ray Delgado",
                        speakerRole = "USS PRINCETON • AEGIS SPY-1B",
                        summaryText = "\"I'm CPO DELGADO on USS Princeton. Even after CAPT. BOYD REBOOTED SPY-1B, the contacts returned—so I VECTORED Fast Eagle 01 onto the drop, and seconds later it was waiting at his secret CAP POINT.\"",
                        extractableWordIds = listOf(wDelgado, wBoyd, wRebooted, wVectored, wCapPoint),
                    ),
                    SceneHotspotSpec(
                        id = "hs_nm_spy1_scan",
                        label = "SPY-1B TRACK SCOPE",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.47f,
                        yFraction = 0.38f,
                        zoomScale = 2.0f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.291f, 0.049f,
                                0.661f, 0.049f,
                                0.661f, 0.514f,
                                0.549f, 0.514f,
                                0.549f, 0.716f,
                                0.291f, 0.716f,
                            ),
                        ),
                        artifactAssetKey = "artifact_spy1_track_plot",
                        summaryText = "USS Princeton Aegis SPY-1B surface-to-air radar reel off San Clemente Island. Converge all 3 strike-group receivers across both flight stages on the PPI Radar Scope.",
                        scannedText = "AEGIS TELEMETRY LOCKED: Hard metallic return executed an 80,000 FT DROP to sea level in 0.78 seconds before accelerating instantaneously to the strike group's classified CAP point.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.RADAR_TRIANGULATOR,
                            difficulty = 2,
                            lockHoldSeconds = 1.4f,
                            radar = RadarTriangulationSpec(
                                stations = listOf(
                                    RadarStationSpec("NIMITZ", 0.14f, 0.26f),
                                    RadarStationSpec("PRINCETON", 0.85f, 0.27f),
                                    RadarStationSpec("SAN CLEMENTE", 0.49f, 0.88f),
                                ),
                                blips = listOf(
                                    RadarBlipSpec(0.37f, 0.39f, isTarget = true, stage = 0, label = "80K DROP"),
                                    RadarBlipSpec(0.66f, 0.63f, isTarget = true, stage = 1, label = "CAP POINT"),
                                    RadarBlipSpec(0.67f, 0.33f, isTarget = false, stage = -1, label = "F/A-18 WING"),
                                    RadarBlipSpec(0.32f, 0.66f, isTarget = false, stage = -1, label = "CARGO-SHIP"),
                                    RadarBlipSpec(0.51f, 0.23f, isTarget = false, stage = -1, label = "CHAFF-CLOUD"),
                                ),
                                stages = 2,
                                bearingToleranceDeg = 7.0f,
                                sweepPeriodSec = 3.5f,
                            ),
                        ),
                        extractableWordIds = listOf(w80kDrop),
                    ),
                    SceneHotspotSpec(
                        id = "hs_nm_thermal_scan",
                        label = "GO FAST IR ASSAY",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.76f,
                        yFraction = 0.71f,
                        zoomScale = 2.2f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.556f, 0.521f,
                                0.756f, 0.523f,
                                0.763f, 0.547f,
                                0.938f, 0.544f,
                                0.959f, 0.586f,
                                0.961f, 0.898f,
                                0.734f, 0.911f,
                                0.698f, 0.911f,
                                0.683f, 0.885f,
                                0.574f, 0.866f,
                                0.552f, 0.833f,
                            ),
                        ),
                        artifactAssetKey = "artifact_gofast_ir_frame",
                        summaryText = "Companion ATFLIR infrared spectral recording of a low-altitude sea-skimmer. Balance all 5 coupled emitter coils — including the Phase Inverter — on the Mass Spectrometer.",
                        scannedText = "THERMAL ASSAY LOCKED: The GO FAST TRACK registered colder than the ocean swell with zero turbine heat signature—ruling out any Navy TARGET DRONE.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.SPECTROMETER,
                            difficulty = 2,
                            spectrometer = SpectrometerSpec(
                                channelLabels = listOf("MWIR-3", "MWIR-5", "LWIR-8", "PLUME", "GLINT"),
                                targetLevels = listOf(5, 2, 8, 4, 8),
                                coilEffects = listOf(
                                    listOf(2, 1, 0, 0, 0),
                                    listOf(0, 2, 1, 0, 0),
                                    listOf(0, 0, 2, 1, 0),
                                    listOf(0, 0, 0, 2, 1),
                                    listOf(1, -1, 0, -1, 2),
                                ),
                                solutionCoils = listOf(1, 2, 3, 2, 3),
                                maxCoilStep = 4,
                            ),
                        ),
                        extractableWordIds = listOf(wGoFast, wTargetDrone),
                    ),
                ),
            ),
            SceneTableauSpec(
                id = "scene_nm_ready_room",
                title = "USS Nimitz — Intel Ready Room",
                shortTabLabel = "READY ROOM",
                subtitle = "Below-decks carrier vault after plainclothes liaisons arrived by helicopter.",
                sceneAssetKey = "scene_nm_ready_room_freeze",
                hotspots = listOf(
                    SceneHotspotSpec(
                        id = "hs_nm_sloane_speech",
                        label = "PENTAGON LIAISON",
                        kind = HotspotKind.SPEECH,
                        xFraction = 0.17f,
                        yFraction = 0.49f,
                        zoomScale = 2.0f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.193f, 0.098f,
                                0.217f, 0.130f,
                                0.214f, 0.195f,
                                0.240f, 0.254f,
                                0.251f, 0.326f,
                                0.275f, 0.319f,
                                0.265f, 0.404f,
                                0.251f, 0.456f,
                                0.256f, 0.573f,
                                0.233f, 0.599f,
                                0.222f, 0.833f,
                                0.246f, 0.885f,
                                0.233f, 0.901f,
                                0.174f, 0.898f,
                                0.169f, 0.938f,
                                0.134f, 0.931f,
                                0.120f, 0.859f,
                                0.124f, 0.599f,
                                0.105f, 0.521f,
                                0.100f, 0.391f,
                                0.116f, 0.267f,
                                0.164f, 0.215f,
                                0.167f, 0.156f,
                                0.174f, 0.111f,
                            ),
                        ),
                        portraitAssetKey = "portrait_victor_sloane",
                        speakerName = "Victor Sloane",
                        speakerRole = "PENTAGON SPECIAL ACCESS LIAISON",
                        summaryText = "\"VICTOR SLOANE, Pentagon Oversight. We have already DISMISSED these carrier targeting clips as routine PARALLAX GLARE on the pod—and anything on Princeton's screens was a drifting WEATHER BALLOON.\"",
                        extractableWordIds = listOf(wSloane, wDismissed, wParallaxGlare, wWeatherBalloon),
                    ),
                    SceneHotspotSpec(
                        id = "hs_nm_brick_pocket",
                        label = "CUSTODY RECEIPT",
                        kind = HotspotKind.POCKET,
                        xFraction = 0.51f,
                        yFraction = 0.68f,
                        zoomScale = 2.4f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.360f, 0.592f,
                                0.574f, 0.579f,
                                0.694f, 0.638f,
                                0.698f, 0.697f,
                                0.625f, 0.781f,
                                0.465f, 0.807f,
                                0.422f, 0.788f,
                                0.371f, 0.736f,
                                0.358f, 0.677f,
                            ),
                        ),
                        artifactAssetKey = "artifact_custody_receipt",
                        summaryText = "Red-stamped helicopter custody receipt tucked atop the open Pelican case of seized data drives: \"Plainclothes team aboard USS Princeton collected and WIPED all Aegis SPY-1 BRICKS before the strike group returned to San Diego.\"",
                        extractableWordIds = listOf(wWiped, wSpy1Bricks),
                    ),
                    SceneHotspotSpec(
                        id = "hs_nm_brick_scan",
                        label = "CEC DATA RELAY",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.69f,
                        yFraction = 0.36f,
                        zoomScale = 2.2f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.578f, 0.124f,
                                0.770f, 0.072f,
                                0.796f, 0.098f,
                                0.799f, 0.573f,
                                0.785f, 0.677f,
                                0.789f, 0.833f,
                                0.727f, 0.859f,
                                0.716f, 0.703f,
                                0.709f, 0.625f,
                                0.632f, 0.573f,
                                0.589f, 0.547f,
                                0.578f, 0.417f,
                            ),
                        ),
                        artifactAssetKey = "artifact_cec_relay",
                        summaryText = "Cooperative Engagement Capability (CEC) transfer terminal left on the ready-room rack. Route both Amber and Teal telemetry buses across the 5x5 Signal Patchbay without shorting.",
                        scannedText = "ROUTING RECOVERED: Uncompressed ATFLIR Tic Tac, Gimbal, and Go Fast reels were transmitted off-ship straight into the Pentagon's AATIP VAULT.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.SIGNAL_PATCHBAY,
                            difficulty = 2,
                            patchbay = SignalPatchbaySpec(
                                rows = 5,
                                cols = 5,
                                cells = listOf(
                                    // Row 0: decoy(0,0); JAMMED(0,1); T(0,2)E-S -> T(0,3)W-E[CP] -> T(0,4)S-W
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 0, solvedRotation = 3),
                                    PatchCellSpec(PatchTileKind.JAMMED, locked = true),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 3, solvedRotation = 1),
                                    PatchCellSpec(
                                        PatchTileKind.STRAIGHT,
                                        initialRotation = 1,
                                        solvedRotation = 0,
                                        isCheckpoint = true,
                                    ),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 0, solvedRotation = 2),
                                    // Row 1: A(1,0)W-E -> A(1,1)W-E[CP] -> BRIDGE(1,2) -> A(1,3)S-W; T(1,4)N-E -> OUT T
                                    PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 1, solvedRotation = 0),
                                    PatchCellSpec(
                                        PatchTileKind.STRAIGHT,
                                        initialRotation = 1,
                                        solvedRotation = 0,
                                        isCheckpoint = true,
                                    ),
                                    PatchCellSpec(PatchTileKind.BRIDGE, locked = true),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 0, solvedRotation = 2),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 2, solvedRotation = 0),
                                    // Row 2: JAMMED(2,0); JAMMED(2,1); T(2,2)N-S; A(2,3)N-S; decoy(2,4)
                                    PatchCellSpec(PatchTileKind.JAMMED, locked = true),
                                    PatchCellSpec(PatchTileKind.JAMMED, locked = true),
                                    PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 0, solvedRotation = 1),
                                    PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 0, solvedRotation = 1),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 3, solvedRotation = 1),
                                    // Row 3: T(3,0)S-W; JAMMED(3,1); T(3,2)N-S; A(3,3)N-E -> A(3,4)W-E -> OUT A
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 0, solvedRotation = 2),
                                    PatchCellSpec(PatchTileKind.JAMMED, locked = true),
                                    PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 0, solvedRotation = 1),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 2, solvedRotation = 0),
                                    PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 1, solvedRotation = 0),
                                    // Row 4: T(4,0)N-E -> T(4,1)W-E[CP] -> T(4,2)W-N; decoy(4,3); decoy(4,4)
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 2, solvedRotation = 0),
                                    PatchCellSpec(
                                        PatchTileKind.STRAIGHT,
                                        initialRotation = 1,
                                        solvedRotation = 0,
                                        isCheckpoint = true,
                                    ),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 1, solvedRotation = 3),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 3, solvedRotation = 1),
                                    PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 0, solvedRotation = 2),
                                ),
                                inputs = listOf(
                                    PatchPortSpec(row = 1, col = 0, side = 3, channel = 0),
                                    PatchPortSpec(row = 3, col = 0, side = 3, channel = 1),
                                ),
                                outputs = listOf(
                                    PatchPortSpec(row = 3, col = 4, side = 1, channel = 0),
                                    PatchPortSpec(row = 1, col = 4, side = 1, channel = 1),
                                ),
                            ),
                        ),
                        extractableWordIds = listOf(wAatip),
                    ),
                ),
            ),
        ),
        wordPool = listOf(
            WordTokenSpec(wCallahan, "CMDR. CALLAHAN", WordCategory.PERSON),
            WordTokenSpec(wDelgado, "CPO DELGADO", WordCategory.PERSON),
            WordTokenSpec(wSloane, "VICTOR SLOANE", WordCategory.PERSON),
            WordTokenSpec(wDietrich, "LT. DIETRICH", WordCategory.PERSON),
            WordTokenSpec(wBoyd, "CAPT. BOYD", WordCategory.PERSON),
            WordTokenSpec(wEngaged, "ENGAGED", WordCategory.ACTION),
            WordTokenSpec(wVectored, "VECTORED", WordCategory.ACTION),
            WordTokenSpec(wWiped, "WIPED", WordCategory.ACTION),
            WordTokenSpec(wJammed, "JAMMED", WordCategory.ACTION),
            WordTokenSpec(wDismissed, "DISMISSED", WordCategory.ACTION),
            WordTokenSpec(wMirrored, "MIRRORED", WordCategory.ACTION),
            WordTokenSpec(wRebooted, "REBOOTED", WordCategory.ACTION),
            WordTokenSpec(w1420, "14:20Z", WordCategory.DETAIL),
            WordTokenSpec(wUssNimitz, "USS NIMITZ", WordCategory.DETAIL),
            WordTokenSpec(wTicTac, "40-FT TIC TAC", WordCategory.DETAIL),
            WordTokenSpec(wCapPoint, "CAP POINT", WordCategory.DETAIL),
            WordTokenSpec(w80kDrop, "80,000 FT DROP", WordCategory.DETAIL),
            WordTokenSpec(wGimbal, "GIMBAL ROTATION", WordCategory.DETAIL),
            WordTokenSpec(wGoFast, "GO FAST TRACK", WordCategory.DETAIL),
            WordTokenSpec(wTargetDrone, "TARGET DRONE", WordCategory.DETAIL),
            WordTokenSpec(wParallaxGlare, "PARALLAX GLARE", WordCategory.DETAIL),
            WordTokenSpec(wWeatherBalloon, "WEATHER BALLOON", WordCategory.DETAIL),
            WordTokenSpec(wSpy1Bricks, "SPY-1 BRICKS", WordCategory.DETAIL),
            WordTokenSpec(wAatip, "AATIP VAULT", WordCategory.DETAIL),
        ),
        panels = listOf(
            DeductionPanelSpec(
                id = "panel_nm_identities",
                kind = DeductionPanelKind.IDENTITIES,
                title = "STRIKE GROUP 11 PERSONNEL",
                subtitle = "Match each Carrier Strike Group 11 figure to their actions on Nov 14, 2004.",
                blanks = listOf(
                    BlankSlotSpec("nm_id_1_who", setOf(wCallahan), WordCategory.PERSON),
                    BlankSlotSpec("nm_id_1_act", setOf(wEngaged), WordCategory.ACTION),
                    BlankSlotSpec("nm_id_2_who", setOf(wDelgado), WordCategory.PERSON),
                    BlankSlotSpec("nm_id_2_act", setOf(wVectored), WordCategory.ACTION),
                    BlankSlotSpec("nm_id_3_who", setOf(wSloane), WordCategory.PERSON),
                    BlankSlotSpec("nm_id_3_act", setOf(wWiped), WordCategory.ACTION),
                ),
                identityCards = listOf(
                    IdentityCardSpec(
                        id = "card_callahan",
                        portraitAssetKey = "portrait_cmdr_callahan",
                        caption = "VFA-41 • FAST EAGLE 01",
                        segments = listOf(
                            PanelSegment.Blank("nm_id_1_who"),
                            PanelSegment.Blank("nm_id_1_act"),
                            PanelSegment.Text("the smooth white capsule hovering over churning whitewater."),
                        ),
                    ),
                    IdentityCardSpec(
                        id = "card_delgado",
                        portraitAssetKey = "portrait_cpo_delgado",
                        caption = "USS PRINCETON • AEGIS CIC",
                        segments = listOf(
                            PanelSegment.Blank("nm_id_2_who"),
                            PanelSegment.Blank("nm_id_2_act"),
                            PanelSegment.Text("the Super Hornet onto descending SPY-1 radar returns."),
                        ),
                    ),
                    IdentityCardSpec(
                        id = "card_sloane",
                        portraitAssetKey = "portrait_victor_sloane",
                        caption = "PENTAGON SPECIAL LIAISON",
                        segments = listOf(
                            PanelSegment.Blank("nm_id_3_who"),
                            PanelSegment.Blank("nm_id_3_act"),
                            PanelSegment.Text("the cruiser's Aegis data bricks after landing by helicopter."),
                        ),
                    ),
                ),
                solvedSummary = "Cmdr. Callahan engaged the Tic Tac, CPO Delgado vectored Fast Eagle 01 via SPY-1 radar, and Victor Sloane wiped the Aegis data bricks.",
            ),
            DeductionPanelSpec(
                id = "panel_nm_forensics",
                kind = DeductionPanelKind.FORENSICS,
                title = "ATFLIR & AEGIS TELEMETRY",
                subtitle = "Record the verified radar drops, infrared locks, and electronic countermeasures.",
                blanks = listOf(
                    BlankSlotSpec("nm_for_drop", setOf(w80kDrop), WordCategory.DETAIL),
                    BlankSlotSpec("nm_for_cap", setOf(wCapPoint), WordCategory.DETAIL),
                    BlankSlotSpec("nm_for_gimbal", setOf(wGimbal), WordCategory.DETAIL),
                    BlankSlotSpec("nm_for_gofast", setOf(wGoFast), WordCategory.DETAIL),
                    BlankSlotSpec("nm_for_jam", setOf(wJammed), WordCategory.ACTION),
                ),
                proseLines = listOf(
                    listOf(
                        PanelSegment.Text("SPY-1 RADAR: Logged an"),
                        PanelSegment.Blank("nm_for_drop"),
                        PanelSegment.Text("before the craft beat Fast Eagle 01 to its classified"),
                        PanelSegment.Blank("nm_for_cap"),
                        PanelSegment.Text("."),
                    ),
                    listOf(
                        PanelSegment.Text("ATFLIR TAPES: Isolated a zero-plume"),
                        PanelSegment.Blank("nm_for_gimbal"),
                        PanelSegment.Text("and a cold ocean-skimming"),
                        PanelSegment.Blank("nm_for_gofast"),
                        PanelSegment.Text("while active ECM"),
                        PanelSegment.Blank("nm_for_jam"),
                        PanelSegment.Text("the jet's radar."),
                    ),
                ),
                solvedSummary = "Verified 80,000 ft drop to the classified CAP point, zero-plume Gimbal rotation, cold Go Fast sea-skimmer, and active radar jamming.",
            ),
            DeductionPanelSpec(
                id = "panel_nm_summary",
                kind = DeductionPanelKind.SUMMARY,
                title = "DECLASSIFIED CARRIER REPORT",
                subtitle = "Complete the final Strike Group 11 incident and tape-transfer summary.",
                blanks = listOf(
                    BlankSlotSpec("nm_sum_time", setOf(w1420), WordCategory.DETAIL),
                    BlankSlotSpec("nm_sum_ship", setOf(wUssNimitz), WordCategory.DETAIL),
                    BlankSlotSpec("nm_sum_craft", setOf(wTicTac), WordCategory.DETAIL),
                    BlankSlotSpec("nm_sum_dismiss", setOf(wDismissed), WordCategory.ACTION),
                    BlankSlotSpec("nm_sum_cover", setOf(wParallaxGlare), WordCategory.DETAIL),
                    BlankSlotSpec("nm_sum_bricks", setOf(wSpy1Bricks), WordCategory.DETAIL),
                    BlankSlotSpec("nm_sum_vault", setOf(wAatip), WordCategory.DETAIL),
                ),
                proseLines = listOf(
                    listOf(
                        PanelSegment.Text("At"),
                        PanelSegment.Blank("nm_sum_time"),
                        PanelSegment.Text("off"),
                        PanelSegment.Blank("nm_sum_ship"),
                        PanelSegment.Text("a wingless"),
                        PanelSegment.Blank("nm_sum_craft"),
                        PanelSegment.Text("was publicly"),
                        PanelSegment.Blank("nm_sum_dismiss"),
                        PanelSegment.Text("as"),
                        PanelSegment.Blank("nm_sum_cover"),
                        PanelSegment.Text("."),
                    ),
                    listOf(
                        PanelSegment.Text("Behind closed doors, liaisons confiscated the cruiser's"),
                        PanelSegment.Blank("nm_sum_bricks"),
                        PanelSegment.Text("and routed the ATFLIR reels straight into the"),
                        PanelSegment.Blank("nm_sum_vault"),
                        PanelSegment.Text("."),
                    ),
                ),
                solvedSummary = "14:20Z USS Nimitz 40-ft Tic Tac dismissed as parallax glare while contractors seized the SPY-1 bricks and routed ATFLIR reels to the AATIP vault.",
            ),
        ),
    )
}
