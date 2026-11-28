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
import com.ufo.dossier.domain.model.RadarBlipSpec
import com.ufo.dossier.domain.model.RadarStationSpec
import com.ufo.dossier.domain.model.RadarTriangulationSpec
import com.ufo.dossier.domain.model.SceneHotspotSpec
import com.ufo.dossier.domain.model.SceneTableauSpec
import com.ufo.dossier.domain.model.UvMarkerSpec
import com.ufo.dossier.domain.model.WordCategory
import com.ufo.dossier.domain.model.WordTokenSpec
import com.ufo.dossier.domain.scenario.CaseIds

/**
 * CASE 04: INCIDENT 1967 — POINT PLEASANT (MASON COUNTY, WEST VIRGINIA)
 * Cryptid Anomaly Investigation: TNT Area Roost + Silver Bridge Telemetry + Federal Blackout.
 */
internal fun pointPleasantScenario(): CaseScenario {
    // Word IDs — PEOPLE
    val wCalloway = "w_pp_calloway"
    val wThornton = "w_pp_thornton"
    val wCole = "w_pp_cole"

    // Word IDs — ACTIONS
    val wPursued = "w_pp_pursued"
    val wRecorded = "w_pp_recorded"
    val wConfiscated = "w_pp_confiscated"
    val wDismissed = "w_pp_dismissed"
    val wEmitted = "w_pp_emitted"

    // Word IDs — DATA & CLUES (including plausible cover-story red herrings)
    val w2240 = "w_pp_2240z"
    val wTntIgloo = "w_pp_tnt_igloo_4"
    val wWingedEntity = "w_pp_winged_entity"
    val wPhosphorScales = "w_pp_phosphor_scales"
    val wBarredOwl = "w_pp_barred_owl" // Red herring
    val w100Mph = "w_pp_100_mph_glide"
    val w19Hz = "w_pp_19_hz_infrasound"
    val wEyebar330 = "w_pp_eyebar_330"
    val wSandhillCrane = "w_pp_sandhill_crane" // Official cover story
    val wBargeCollision = "w_pp_barge_collision" // Red herring
    val wSilverwing = "w_pp_project_silverwing"

    return CaseScenario(
        id = CaseIds.POINT_PLEASANT,
        caseCode = "67-PP4",
        title = "Incident 1967: Point Pleasant",
        subtitle = "Mason County TNT Area // Crimson-Eyed Entity",
        dateLabel = "1967-12-15",
        locationSummary = "OHIO RIVER • MASON COUNTY TNT AREA",
        briefingSummary = "For thirteen months a winged, crimson-eyed figure stalked the abandoned WWII munitions bunkers north of Point Pleasant—then vanished the evening the Silver Bridge collapsed. Inspect the TNT Area clearing, the Ohio Valley telemetry bunker, and the riverfront war room to expose what the federal blackout erased.",
        initialSceneAssetKey = "scene_motel_war_room",
        initialDispatchNote = "EXPLORE MODE: Inspect the TNT Area clearing, telemetry bunker, and war room to separate wildlife cover stories from physical evidence.",
        introduction = listOf(
            "15 DECEMBER 1967 — POINT PLEASANT, WEST VIRGINIA. For thirteen months motorists along Route 62 reported a seven-foot winged figure with luminous crimson eyes perched above the abandoned WWII TNT bunkers.",
            "The evening the Silver Bridge buckled into the Ohio River, the sightings stopped overnight—and unmarked sedans rolled into Mason County to seize patrol sketches and bridge strain logs.",
            "Three frames escaped the riverfront blackout: the pine clearing beside Igloo 4, the valley telemetry bunker, and the war room desk. Separate folklore from what actually nested in Mason County.",
        ),
        scenes = listOf(
            SceneTableauSpec(
                id = "scene_pp_tnt_woods",
                title = "TNT Area — North Clearing",
                shortTabLabel = "TNT AREA",
                subtitle = "22:40Z clearing beside Igloo 4 with snapped pines and a chilled roost depression.",
                sceneAssetKey = "scene_forest_clearing",
                hotspots = listOf(
                    SceneHotspotSpec(
                        id = "hs_pp_calloway_speech",
                        label = "ROUTE 62 PATROL",
                        kind = HotspotKind.SPEECH,
                        xFraction = 0.21f,
                        yFraction = 0.72f,
                        zoomScale = 2.1f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.085f, 0.720f,
                                0.140f, 0.620f,
                                0.265f, 0.560f,
                                0.355f, 0.585f,
                                0.325f, 0.695f,
                                0.235f, 0.810f,
                                0.135f, 0.865f,
                                0.070f, 0.825f,
                            ),
                        ),
                        portraitAssetKey = "portrait_sheriff",
                        speakerName = "Deputy Ray Calloway",
                        speakerRole = "MASON COUNTY SHERIFF",
                        summaryText = "\"I'm DEPUTY CALLOWAY. At 22:40Z a towering shadow dropped straight onto my cruiser hood along Route 62—I PURSUED it for three miles at highway speed without seeing a single wingbeat.\"",
                        extractableWordIds = listOf(wCalloway, w2240, wPursued),
                    ),
                    SceneHotspotSpec(
                        id = "hs_pp_canopy_visual",
                        label = "PINE CANOPY PERCH",
                        kind = HotspotKind.VISUAL,
                        xFraction = 0.50f,
                        yFraction = 0.21f,
                        zoomScale = 2.2f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.435f, 0.065f,
                                0.565f, 0.065f,
                                0.618f, 0.175f,
                                0.605f, 0.325f,
                                0.530f, 0.388f,
                                0.468f, 0.388f,
                                0.392f, 0.320f,
                                0.382f, 0.175f,
                            ),
                        ),
                        summaryText = "Visual inspection above the timberline beside TNT IGLOO 4: sheared branches and claw-gouged pine crowns where a seven-foot WINGED ENTITY with glowing crimson eyes vaulted silently into the fog.",
                        extractableWordIds = listOf(wTntIgloo, wWingedEntity),
                    ),
                    SceneHotspotSpec(
                        id = "hs_pp_scales_scan",
                        label = "MISTY ROOST CRATER",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.50f,
                        yFraction = 0.58f,
                        zoomScale = 2.3f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.345f, 0.575f,
                                0.405f, 0.505f,
                                0.505f, 0.482f,
                                0.608f, 0.508f,
                                0.662f, 0.578f,
                                0.612f, 0.652f,
                                0.500f, 0.676f,
                                0.392f, 0.648f,
                            ),
                        ),
                        artifactAssetKey = "artifact_burn_ring_soil",
                        summaryText = "Chilled clearing depression ringed by radially downed timber and pale iridescent dust clinging to the bark. Sweep all 3 UV bands to isolate genuine non-avian residue from woodland decoys.",
                        scannedText = "UV ASSAY COMPLETE: Specimen consists of bioluminescent PHOSPHOR SCALES with dense chitin ribs—zero BARRED OWL feather keratin detected.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.UV_SCANNER,
                            difficulty = 2,
                            uvBands = listOf("254nm", "312nm", "365nm"),
                            uvMarkers = listOf(
                                UvMarkerSpec(0.24f, 0.32f, bandIndex = 0, isDecoy = false, label = "CHITIN RIB"),
                                UvMarkerSpec(0.74f, 0.64f, bandIndex = 0, isDecoy = false, label = "PHOSPHOR DUST"),
                                UvMarkerSpec(0.50f, 0.44f, bandIndex = 0, isDecoy = true, label = "OWL DANDER"),
                                UvMarkerSpec(0.66f, 0.28f, bandIndex = 1, isDecoy = false, label = "SCALE LATTICE"),
                                UvMarkerSpec(0.28f, 0.72f, bandIndex = 1, isDecoy = true, label = "PINE RESIN"),
                                UvMarkerSpec(0.42f, 0.76f, bandIndex = 2, isDecoy = false, label = "LUMINESCENCE"),
                                UvMarkerSpec(0.76f, 0.42f, bandIndex = 2, isDecoy = true, label = "TNT ASH"),
                            ),
                        ),
                        extractableWordIds = listOf(wPhosphorScales, wBarredOwl),
                    ),
                ),
            ),
            SceneTableauSpec(
                id = "scene_pp_monitoring_bunker",
                title = "Ohio Valley — Telemetry Bunker",
                shortTabLabel = "BUNKER",
                subtitle = "Sub-surface valley monitoring room wired to Route 62 radar and Silver Bridge sensors.",
                sceneAssetKey = "scene_radar_bunker",
                hotspots = listOf(
                    SceneHotspotSpec(
                        id = "hs_pp_thornton_speech",
                        label = "BRIDGE ENGINEER",
                        kind = HotspotKind.SPEECH,
                        xFraction = 0.19f,
                        yFraction = 0.70f,
                        zoomScale = 2.0f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.112f, 0.585f,
                                0.268f, 0.558f,
                                0.282f, 0.800f,
                                0.188f, 0.905f,
                                0.112f, 0.875f,
                            ),
                        ),
                        portraitAssetKey = "portrait_project_director",
                        speakerName = "Maeve Thornton",
                        speakerRole = "WV BRIDGE TELEMETRY ENGINEER",
                        summaryText = "\"MAEVE THORNTON, State Bridge Engineering. Minutes before the suspension chains groaned, I saw two crimson eyes atop the north tower—and I RECORDED the full vibration surge on our catwalk gauges.\"",
                        extractableWordIds = listOf(wThornton, wRecorded),
                    ),
                    SceneHotspotSpec(
                        id = "hs_pp_radar_scan",
                        label = "VALLEY PPI CONSOLE",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.34f,
                        yFraction = 0.61f,
                        zoomScale = 2.3f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.274f,
                                0.532f,
                                0.398f,
                                0.525f,
                                0.398f,
                                0.728f,
                                0.276f,
                                0.722f,
                            ),
                        ),
                        artifactAssetKey = "artifact_radar_tape",
                        summaryText = "Auxiliary Ohio Valley air-traffic scope logged during Calloway's Route 62 chase. Converge all 3 valley stations across both flight stages on the PPI Radar Scope.",
                        scannedText = "RADAR TRACK LOCKED: Unpowered silhouette sustained a level 100 MPH GLIDE from TNT Igloo 4 straight to the Silver Bridge north tower—nearly triple the top speed of any Sandhill Crane.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.RADAR_TRIANGULATOR,
                            difficulty = 2,
                            lockHoldSeconds = 1.4f,
                            radar = RadarTriangulationSpec(
                                stations = listOf(
                                    RadarStationSpec("GALLIPOLIS", 0.15f, 0.28f),
                                    RadarStationSpec("PT PLEASANT", 0.86f, 0.25f),
                                    RadarStationSpec("KANAWHA", 0.50f, 0.89f),
                                ),
                                blips = listOf(
                                    RadarBlipSpec(0.35f, 0.37f, isTarget = true, stage = 0, label = "IGLOO-4 LIFT"),
                                    RadarBlipSpec(0.67f, 0.61f, isTarget = true, stage = 1, label = "BRIDGE PERCH"),
                                    RadarBlipSpec(0.65f, 0.34f, isTarget = false, stage = -1, label = "HERON-FLOCK"),
                                    RadarBlipSpec(0.33f, 0.68f, isTarget = false, stage = -1, label = "COAL-BARGE"),
                                    RadarBlipSpec(0.52f, 0.24f, isTarget = false, stage = -1, label = "CESSNA-172"),
                                ),
                                stages = 2,
                                bearingToleranceDeg = 7.0f,
                                sweepPeriodSec = 3.6f,
                            ),
                        ),
                        extractableWordIds = listOf(w100Mph),
                    ),
                    SceneHotspotSpec(
                        id = "hs_pp_vibro_scan",
                        label = "STRAIN OSCILLOSCOPE",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.50f,
                        yFraction = 0.59f,
                        zoomScale = 2.3f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.412f,
                                0.542f,
                                0.588f,
                                0.542f,
                                0.592f,
                                0.678f,
                                0.408f,
                                0.678f,
                            ),
                        ),
                        artifactAssetKey = "artifact_geiger_spike",
                        summaryText = "Live Silver Bridge suspension strain-gauge feed wired into the center scope. Counter active harmonic drift across all 3 axes on the Harmonic Oscilloscope.",
                        scannedText = "WAVEFORM LOCKED: Truss pickups captured a sustained 19 HZ INFRASOUND wave EMITTED from the upper tower perch—matching both human visual dread and steel fatigue resonance.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.OSCILLOSCOPE,
                            difficulty = 2,
                            targetPrimary = 0.38f,
                            targetSecondary = 0.68f,
                            targetTertiary = 0.54f,
                            harmonicOrder = 3,
                            driftRate = 0.024f,
                            lockHoldSeconds = 1.9f,
                        ),
                        extractableWordIds = listOf(w19Hz, wEmitted),
                    ),
                    SceneHotspotSpec(
                        id = "hs_pp_eyebar_scan",
                        label = "TRUSS RADIOGRAPH",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.80f,
                        yFraction = 0.66f,
                        zoomScale = 2.3f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.722f,
                                0.562f,
                                0.888f,
                                0.590f,
                                0.892f,
                                0.865f,
                                0.718f,
                                0.790f,
                            ),
                        ),
                        artifactAssetKey = "artifact_implant_xray",
                        summaryText = "Gamma-ray weld inspection reel of the Silver Bridge suspension chain loaded on the right diagnostic station. Counter thermal lens drift and skip phantom slices on the Optical Gate Scrubber.",
                        scannedText = "RADIOGRAPH ISOLATED: Acoustic resonance cleaved a hairline fracture deep inside EYEBAR 330—zero lateral impact scoring, ruling out any river barge strike.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.FRAME_SCRUBBER,
                            difficulty = 2,
                            targetFrame = 17,
                            totalFrames = 28,
                            phantomFrames = listOf(6, 12, 23),
                            targetSecondary = 0.64f,
                            targetTertiary = 0.48f,
                            driftRate = 0.018f,
                            lockHoldSeconds = 1.7f,
                        ),
                        extractableWordIds = listOf(wEyebar330),
                    ),
                ),
            ),
            SceneTableauSpec(
                id = "scene_pp_motel_desk",
                title = "Point Pleasant — Investigator's War Room",
                shortTabLabel = "WAR ROOM",
                subtitle = "Riverfront motel desk lined with silhouette Polaroids, seizure slips, and a ringing phone.",
                sceneAssetKey = "scene_motel_war_room",
                hotspots = listOf(
                    SceneHotspotSpec(
                        id = "hs_pp_pinboard_note",
                        label = "SIGHTING PINBOARD",
                        kind = HotspotKind.NOTE,
                        xFraction = 0.52f,
                        yFraction = 0.36f,
                        zoomScale = 1.9f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.285f,
                                0.082f,
                                0.750f,
                                0.082f,
                                0.750f,
                                0.678f,
                                0.285f,
                                0.678f,
                            ),
                        ),
                        artifactAssetKey = "artifact_gun_camera_still",
                        summaryText = "Thirteen months of silhouette Polaroids wired across Mason County—every red string converges on TNT Igloo 4 and the bridge approach, next to a pinned press bulletin insisting witnesses only saw a SANDHILL CRANE.",
                        extractableWordIds = listOf(wSandhillCrane),
                    ),
                    SceneHotspotSpec(
                        id = "hs_pp_cole_speech",
                        label = "ROTARY PHONE CALL",
                        kind = HotspotKind.SPEECH,
                        xFraction = 0.70f,
                        yFraction = 0.79f,
                        zoomScale = 2.3f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.662f, 0.720f,
                                0.742f, 0.722f,
                                0.764f, 0.775f,
                                0.752f, 0.838f,
                                0.658f, 0.838f,
                                0.646f, 0.772f,
                            ),
                        ),
                        portraitAssetKey = "portrait_man_in_black",
                        speakerName = "Agent Arthur Cole",
                        speakerRole = "FEDERAL LIAISON DESK",
                        summaryText = "\"AGENT COLE, Federal Liaison. We have already DISMISSED these Mason County rumors as wildlife hysteria—and your engineer's bridge shudder was nothing more than a routine BARGE COLLISION.\"",
                        extractableWordIds = listOf(wCole, wDismissed, wBargeCollision),
                    ),
                    SceneHotspotSpec(
                        id = "hs_pp_seizure_pocket",
                        label = "SEIZURE RECEIPTS",
                        kind = HotspotKind.POCKET,
                        xFraction = 0.51f,
                        yFraction = 0.87f,
                        zoomScale = 2.4f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.405f,
                                0.818f,
                                0.602f,
                                0.812f,
                                0.608f,
                                0.945f,
                                0.402f,
                                0.945f,
                            ),
                        ),
                        artifactAssetKey = "artifact_redacted_memo",
                        summaryText = "Carbon-copy federal seizure slip tucked inside the open war-room folder: \"Deputy Calloway's patrol sketches and Thornton's bridge strain reels CONFISCATED effective immediately under emergency transport silence.\"",
                        extractableWordIds = listOf(wConfiscated),
                    ),
                    SceneHotspotSpec(
                        id = "hs_pp_cipher_scan",
                        label = "LOCKED DISPATCH STACK",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.31f,
                        yFraction = 0.87f,
                        zoomScale = 2.4f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.222f,
                                0.812f,
                                0.396f,
                                0.808f,
                                0.398f,
                                0.938f,
                                0.220f,
                                0.935f,
                            ),
                        ),
                        artifactAssetKey = "artifact_encrypted_floppy",
                        summaryText = "Cipher-sealed federal transfer ledger hidden beneath the desk lamp. Deduce the 4-rotor clearance code in 5 probes on the Crypto Rotor Lock.",
                        scannedText = "CIPHER UNLOCKED: Eyes-only mandate confirms PROJECT SILVERWING monitored the Mason County acoustic entity for thirteen months before ordering total riverfront silence.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.CIPHER_TUMBLER,
                            difficulty = 2,
                            cipherCode = "M67B",
                            cipherClue = "ALL 4 UNIQUE · TWO LETTERS ON OUTER SLOTS · MIDDLE DIGITS SUM TO 13",
                            rotorCharset = "2679BM",
                            maxAttempts = 5,
                        ),
                        extractableWordIds = listOf(wSilverwing),
                    ),
                ),
            ),
        ),
        wordPool = listOf(
            WordTokenSpec(wCalloway, "DEPUTY CALLOWAY", WordCategory.PERSON),
            WordTokenSpec(wThornton, "MAEVE THORNTON", WordCategory.PERSON),
            WordTokenSpec(wCole, "AGENT COLE", WordCategory.PERSON),
            WordTokenSpec(wPursued, "PURSUED", WordCategory.ACTION),
            WordTokenSpec(wRecorded, "RECORDED", WordCategory.ACTION),
            WordTokenSpec(wConfiscated, "CONFISCATED", WordCategory.ACTION),
            WordTokenSpec(wDismissed, "DISMISSED", WordCategory.ACTION),
            WordTokenSpec(wEmitted, "EMITTED", WordCategory.ACTION),
            WordTokenSpec(w2240, "22:40Z", WordCategory.DETAIL),
            WordTokenSpec(wTntIgloo, "TNT IGLOO 4", WordCategory.DETAIL),
            WordTokenSpec(wWingedEntity, "WINGED ENTITY", WordCategory.DETAIL),
            WordTokenSpec(wPhosphorScales, "PHOSPHOR SCALES", WordCategory.DETAIL),
            WordTokenSpec(wBarredOwl, "BARRED OWL", WordCategory.DETAIL),
            WordTokenSpec(w100Mph, "100 MPH GLIDE", WordCategory.DETAIL),
            WordTokenSpec(w19Hz, "19 HZ INFRASOUND", WordCategory.DETAIL),
            WordTokenSpec(wEyebar330, "EYEBAR 330", WordCategory.DETAIL),
            WordTokenSpec(wSandhillCrane, "SANDHILL CRANE", WordCategory.DETAIL),
            WordTokenSpec(wBargeCollision, "BARGE COLLISION", WordCategory.DETAIL),
            WordTokenSpec(wSilverwing, "PROJECT SILVERWING", WordCategory.DETAIL),
        ),
        panels = listOf(
            DeductionPanelSpec(
                id = "panel_pp_identities",
                kind = DeductionPanelKind.IDENTITIES,
                title = "MASON COUNTY WITNESSES",
                subtitle = "Match each Point Pleasant figure to what they witnessed, measured, or suppressed.",
                blanks = listOf(
                    BlankSlotSpec("pp_id_1_who", setOf(wCalloway), WordCategory.PERSON),
                    BlankSlotSpec("pp_id_1_act", setOf(wPursued), WordCategory.ACTION),
                    BlankSlotSpec("pp_id_2_who", setOf(wThornton), WordCategory.PERSON),
                    BlankSlotSpec("pp_id_2_act", setOf(wRecorded), WordCategory.ACTION),
                    BlankSlotSpec("pp_id_3_who", setOf(wCole), WordCategory.PERSON),
                    BlankSlotSpec("pp_id_3_act", setOf(wConfiscated), WordCategory.ACTION),
                ),
                identityCards = listOf(
                    IdentityCardSpec(
                        id = "card_calloway",
                        portraitAssetKey = "portrait_sheriff",
                        caption = "MASON COUNTY SHERIFF",
                        segments = listOf(
                            PanelSegment.Blank("pp_id_1_who"),
                            PanelSegment.Blank("pp_id_1_act"),
                            PanelSegment.Text("the silent winged shadow at highway speed down Route 62."),
                        ),
                    ),
                    IdentityCardSpec(
                        id = "card_thornton",
                        portraitAssetKey = "portrait_project_director",
                        caption = "WV BRIDGE TELEMETRY",
                        segments = listOf(
                            PanelSegment.Blank("pp_id_2_who"),
                            PanelSegment.Blank("pp_id_2_act"),
                            PanelSegment.Text("the anomalous vibration surge pulsing through the north tower."),
                        ),
                    ),
                    IdentityCardSpec(
                        id = "card_cole",
                        portraitAssetKey = "portrait_man_in_black",
                        caption = "FEDERAL LIAISON DESK",
                        segments = listOf(
                            PanelSegment.Blank("pp_id_3_who"),
                            PanelSegment.Blank("pp_id_3_act"),
                            PanelSegment.Text("patrol sketches and strain reels under emergency silence."),
                        ),
                    ),
                ),
                solvedSummary = "Deputy Calloway pursued the entity on Route 62, Maeve Thornton recorded the tower vibrations, and Agent Cole confiscated the evidence.",
            ),
            DeductionPanelSpec(
                id = "panel_pp_forensics",
                kind = DeductionPanelKind.FORENSICS,
                title = "BIOLOGICAL & STRUCTURAL LOG",
                subtitle = "Record the verified roost assay, valley radar track, and bridge telemetry.",
                blanks = listOf(
                    BlankSlotSpec("pp_for_scales", setOf(wPhosphorScales), WordCategory.DETAIL),
                    BlankSlotSpec("pp_for_speed", setOf(w100Mph), WordCategory.DETAIL),
                    BlankSlotSpec("pp_for_freq", setOf(w19Hz), WordCategory.DETAIL),
                    BlankSlotSpec("pp_for_eyebar", setOf(wEyebar330), WordCategory.DETAIL),
                ),
                proseLines = listOf(
                    listOf(
                        PanelSegment.Text("ROOST ASSAY: Clearing dust yielded bioluminescent"),
                        PanelSegment.Blank("pp_for_scales"),
                        PanelSegment.Text("; valley radar clocked an unpowered"),
                        PanelSegment.Blank("pp_for_speed"),
                        PanelSegment.Text("."),
                    ),
                    listOf(
                        PanelSegment.Text("BRIDGE TELEMETRY: Tower gauges logged"),
                        PanelSegment.Blank("pp_for_freq"),
                        PanelSegment.Text("cleaving a resonant fracture inside"),
                        PanelSegment.Blank("pp_for_eyebar"),
                        PanelSegment.Text("."),
                    ),
                ),
                solvedSummary = "Verified non-avian phosphor scales, a 100 mph unpowered glide, 19 Hz infrasound waves, and resonant cleavage inside Eyebar 330.",
            ),
            DeductionPanelSpec(
                id = "panel_pp_summary",
                kind = DeductionPanelKind.SUMMARY,
                title = "DECLASSIFIED POINT PLEASANT REPORT",
                subtitle = "Complete the final Mason County incident and blackout summary.",
                blanks = listOf(
                    BlankSlotSpec("pp_sum_time", setOf(w2240), WordCategory.DETAIL),
                    BlankSlotSpec("pp_sum_entity", setOf(wWingedEntity), WordCategory.DETAIL),
                    BlankSlotSpec("pp_sum_roost", setOf(wTntIgloo), WordCategory.DETAIL),
                    BlankSlotSpec("pp_sum_dismiss", setOf(wDismissed), WordCategory.ACTION),
                    BlankSlotSpec("pp_sum_cover", setOf(wSandhillCrane), WordCategory.DETAIL),
                    BlankSlotSpec("pp_sum_emit", setOf(wEmitted), WordCategory.ACTION),
                    BlankSlotSpec("pp_sum_prog", setOf(wSilverwing), WordCategory.DETAIL),
                ),
                proseLines = listOf(
                    listOf(
                        PanelSegment.Text("At"),
                        PanelSegment.Blank("pp_sum_time"),
                        PanelSegment.Text("the"),
                        PanelSegment.Blank("pp_sum_entity"),
                        PanelSegment.Text("from"),
                        PanelSegment.Blank("pp_sum_roost"),
                        PanelSegment.Text("was publicly"),
                        PanelSegment.Blank("pp_sum_dismiss"),
                        PanelSegment.Text("as a"),
                        PanelSegment.Blank("pp_sum_cover"),
                        PanelSegment.Text("."),
                    ),
                    listOf(
                        PanelSegment.Text("In reality, it"),
                        PanelSegment.Blank("pp_sum_emit"),
                        PanelSegment.Text("acoustic pulses over the Silver Bridge while"),
                        PanelSegment.Blank("pp_sum_prog"),
                        PanelSegment.Text("buried the Mason County dossier."),
                    ),
                ),
                solvedSummary = "22:40Z winged entity from TNT Igloo 4 dismissed as a Sandhill Crane while Project Silverwing buried records of its infrasound pulses.",
            ),
        ),
    )
}
