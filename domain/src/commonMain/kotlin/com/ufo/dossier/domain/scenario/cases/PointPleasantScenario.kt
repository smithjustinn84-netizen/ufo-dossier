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
import com.ufo.dossier.domain.model.SceneWordMark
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
    val wDrake = "w_pp_drake" // Decoy: the sheriff stayed at the station
    val wHolt = "w_pp_holt" // Decoy: the foreman heard the surge, recorded nothing

    // Word IDs — ACTIONS
    val wPursued = "w_pp_pursued"
    val wRecorded = "w_pp_recorded"
    val wConfiscated = "w_pp_confiscated"
    val wDismissed = "w_pp_dismissed"
    val wEmitted = "w_pp_emitted"
    val wRadioed = "w_pp_radioed" // Decoy
    val wIgnored = "w_pp_ignored" // Decoy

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
        briefingSummary = "For thirteen months a winged, crimson-eyed figure stalked the abandoned WWII munitions bunkers north of Point Pleasant—then vanished the evening the Silver Bridge collapsed. Inspect TNT Igloo 4, the Silver Bridge north tower, and the Point Pleasant newsroom to expose what the federal blackout erased.",
        initialSceneAssetKey = "scene_point_pleasant_cover",
        initialDispatchNote = "EXPLORE MODE: Inspect TNT Igloo 4, the Silver Bridge catwalk, and the newsroom to separate wildlife cover stories from physical evidence.",
        introduction = listOf(
            "15 DECEMBER 1967 — POINT PLEASANT, WEST VIRGINIA. For thirteen months motorists along Route 62 reported a seven-foot winged figure with luminous crimson eyes perched above the abandoned WWII TNT bunkers.",
            "The evening the Silver Bridge buckled into the Ohio River, the sightings stopped overnight—and unmarked sedans rolled into Mason County to seize patrol sketches and bridge strain logs.",
            "Three frames escaped the riverfront blackout: TNT Igloo 4, the north suspension tower, and the local newsroom. Separate folklore from what actually nested in Mason County.",
        ),
        scenes = listOf(
            SceneTableauSpec(
                id = "scene_pp_tnt_woods",
                title = "TNT Area — Munitions Igloo 4",
                shortTabLabel = "TNT AREA",
                subtitle = "22:40Z freeze-frame — inspect Deputy Calloway, the roosting figure atop Igloo 4, the vent dust, and the radar unit.",
                sceneAssetKey = "scene_pp_tnt_freeze",
                hotspots = listOf(
                    SceneHotspotSpec(
                        id = "hs_pp_calloway_speech",
                        label = "DEPUTY CALLOWAY",
                        kind = HotspotKind.SPEECH,
                        xFraction = 0.22f,
                        yFraction = 0.38f,
                        zoomScale = 1.9f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.205f, 0.098f,
                                0.242f, 0.140f,
                                0.278f, 0.155f,
                                0.252f, 0.215f,
                                0.254f, 0.285f,
                                0.315f, 0.300f,
                                0.335f, 0.265f,
                                0.310f, 0.215f,
                                0.378f, 0.165f,
                                0.386f, 0.215f,
                                0.362f, 0.258f,
                                0.386f, 0.345f,
                                0.382f, 0.400f,
                                0.315f, 0.415f,
                                0.278f, 0.648f,
                                0.162f, 0.648f,
                                0.115f, 0.560f,
                                0.068f, 0.620f,
                                0.042f, 0.595f,
                                0.095f, 0.460f,
                                0.118f, 0.355f,
                                0.180f, 0.290f,
                                0.178f, 0.230f,
                                0.148f, 0.220f,
                                0.172f, 0.152f,
                            ),
                            ClueOutline.smooth(
                                0.196f, 0.578f,
                                0.218f, 0.596f,
                                0.222f, 0.630f,
                                0.214f, 0.665f,
                                0.194f, 0.676f,
                                0.174f, 0.662f,
                                0.170f, 0.625f,
                                0.176f, 0.592f,
                            ),
                        ),
                        wordMarks = listOf(
                            SceneWordMark(wCalloway, x = 0.160f, y = 0.418f, width = 0.046f, height = 0.032f),
                            SceneWordMark(w2240, x = 0.174f, y = 0.602f, width = 0.044f, height = 0.050f),
                        ),
                        portraitAssetKey = "portrait_sheriff",
                        speakerName = "Deputy Ray Calloway",
                        speakerRole = "MASON COUNTY SHERIFF",
                        summaryText = "\"I'm DEPUTY CALLOWAY. At 22:40Z a towering shadow dropped straight onto my cruiser hood along Route 62—I PURSUED it for three miles at highway speed without seeing a single wingbeat. SHERIFF DRAKE only RADIOED it in from the station.\"",
                        extractableWordIds = listOf(wCalloway, w2240, wPursued, wDrake, wRadioed),
                    ),
                    SceneHotspotSpec(
                        id = "hs_pp_entity_visual",
                        label = "ROOSTING ENTITY",
                        kind = HotspotKind.VISUAL,
                        xFraction = 0.68f,
                        yFraction = 0.25f,
                        zoomScale = 2.1f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.684f, 0.062f,
                                0.715f, 0.105f,
                                0.742f, 0.185f,
                                0.768f, 0.288f,
                                0.728f, 0.285f,
                                0.692f, 0.280f,
                                0.655f, 0.285f,
                                0.618f, 0.292f,
                                0.648f, 0.185f,
                                0.668f, 0.105f,
                            ),
                            ClueOutline.sharp(
                                0.612f,
                                0.342f,
                                0.746f,
                                0.342f,
                                0.746f,
                                0.388f,
                                0.612f,
                                0.388f,
                            ),
                        ),
                        wordMarks = listOf(
                            SceneWordMark(wTntIgloo, x = 0.612f, y = 0.340f, width = 0.135f, height = 0.050f),
                        ),
                        summaryText = "Visual inspection atop concrete munitions dome TNT IGLOO 4: a seven-foot, ash-gray WINGED ENTITY with folded ten-foot wings and luminous crimson eyes perched directly over the blast vent.",
                        extractableWordIds = listOf(wTntIgloo, wWingedEntity),
                    ),
                    SceneHotspotSpec(
                        id = "hs_pp_scales_scan",
                        label = "BLAST VENT RESIDUE",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.58f,
                        yFraction = 0.76f,
                        zoomScale = 2.3f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.472f, 0.648f,
                                0.635f, 0.628f,
                                0.638f, 0.758f,
                                0.716f, 0.778f,
                                0.714f, 0.805f,
                                0.582f, 0.886f,
                                0.474f, 0.845f,
                            ),
                        ),
                        artifactAssetKey = "artifact_phosphor_scales",
                        summaryText = "Pale iridescent dust dusting the concrete sill beneath Igloo 4's rusted blast louver. Sweep all 3 UV bands to isolate genuine non-avian residue from woodland decoys.",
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
                    SceneHotspotSpec(
                        id = "hs_pp_radar_scan",
                        label = "ROUTE 62 RADAR UNIT",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.85f,
                        yFraction = 0.71f,
                        zoomScale = 2.4f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.816f, 0.598f,
                                0.910f, 0.614f,
                                0.896f, 0.798f,
                                0.864f, 0.822f,
                                0.800f, 0.790f,
                            ),
                        ),
                        artifactAssetKey = "artifact_river_radar",
                        summaryText = "Portable Ohio Valley tracking scope left on the perimeter bollard after Calloway's chase. Converge all 3 valley stations across both flight stages on the PPI Radar Scope.",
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
                ),
            ),
            SceneTableauSpec(
                id = "scene_pp_bridge",
                title = "Silver Bridge — North Tower",
                shortTabLabel = "BRIDGE",
                subtitle = "Riveted suspension catwalk over the fog-choked Ohio River with active strain gauges.",
                sceneAssetKey = "scene_pp_bridge_freeze",
                hotspots = listOf(
                    SceneHotspotSpec(
                        id = "hs_pp_thornton_speech",
                        label = "INSPECTOR THORNTON",
                        kind = HotspotKind.SPEECH,
                        xFraction = 0.17f,
                        yFraction = 0.48f,
                        zoomScale = 1.9f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.152f, 0.222f,
                                0.195f, 0.258f,
                                0.208f, 0.292f,
                                0.198f, 0.388f,
                                0.200f, 0.438f,
                                0.238f, 0.490f,
                                0.242f, 0.550f,
                                0.296f, 0.545f,
                                0.278f, 0.648f,
                                0.278f, 0.715f,
                                0.238f, 0.742f,
                                0.258f, 0.942f,
                                0.088f, 0.942f,
                                0.105f, 0.745f,
                                0.072f, 0.688f,
                                0.076f, 0.520f,
                                0.122f, 0.440f,
                                0.110f, 0.375f,
                                0.108f, 0.278f,
                            ),
                        ),
                        wordMarks = listOf(
                            SceneWordMark(wThornton, x = 0.135f, y = 0.246f, width = 0.056f, height = 0.044f),
                        ),
                        portraitAssetKey = "portrait_bridge_inspector",
                        speakerName = "Maeve Thornton",
                        speakerRole = "WV BRIDGE TELEMETRY ENGINEER",
                        summaryText = "\"MAEVE THORNTON, State Bridge Engineering. Minutes before the suspension chains groaned, I saw two crimson eyes atop the north tower. FOREMAN HOLT IGNORED the shudder, but I RECORDED the full vibration surge on our catwalk seismograph.\"",
                        extractableWordIds = listOf(wThornton, wRecorded, wHolt, wIgnored),
                    ),
                    SceneHotspotSpec(
                        id = "hs_pp_vibro_scan",
                        label = "CATWALK SEISMOGRAPH",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.60f,
                        yFraction = 0.77f,
                        zoomScale = 2.3f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.556f, 0.682f,
                                0.635f, 0.712f,
                                0.662f, 0.768f,
                                0.678f, 0.878f,
                                0.625f, 0.920f,
                                0.542f, 0.865f,
                                0.522f, 0.752f,
                            ),
                            ClueOutline.smooth(
                                0.524f,
                                0.214f,
                                0.546f,
                                0.236f,
                                0.524f,
                                0.258f,
                                0.502f,
                                0.236f,
                            ),
                        ),
                        artifactAssetKey = "artifact_bridge_seismograph",
                        summaryText = "Brass drum seismograph clamped to the Silver Bridge railing as two crimson eyes glow high in the north truss. Counter active harmonic drift across all 3 axes on the Harmonic Oscilloscope.",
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
                        label = "EYEBAR 330 RADIOGRAPH",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.86f,
                        yFraction = 0.60f,
                        zoomScale = 2.1f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.748f,
                                0.320f,
                                0.866f,
                                0.328f,
                                0.866f,
                                0.464f,
                                0.748f,
                                0.462f,
                            ),
                            ClueOutline.sharp(
                                0.822f, 0.502f,
                                0.946f, 0.502f,
                                0.955f, 0.675f,
                                0.970f, 0.695f,
                                0.970f, 0.768f,
                                0.875f, 0.780f,
                                0.822f, 0.728f,
                            ),
                        ),
                        wordMarks = listOf(
                            SceneWordMark(wEyebar330, x = 0.752f, y = 0.326f, width = 0.112f, height = 0.132f),
                        ),
                        artifactAssetKey = "artifact_implant_xray",
                        summaryText = "Portable gamma-ray weld inspection lightbox propped beside the riveted Eyebar 330 gusset. Counter thermal lens drift and skip phantom slices on the Optical Gate Scrubber.",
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
                id = "scene_pp_newsroom",
                title = "Point Pleasant Register — Newsroom",
                shortTabLabel = "NEWSROOM",
                subtitle = "Late-night press office during the federal seizure of Mason County notebooks.",
                sceneAssetKey = "scene_pp_newsroom_freeze",
                hotspots = listOf(
                    SceneHotspotSpec(
                        id = "hs_pp_cole_speech",
                        label = "AGENT ARTHUR COLE",
                        kind = HotspotKind.SPEECH,
                        xFraction = 0.20f,
                        yFraction = 0.44f,
                        zoomScale = 1.9f,
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.186f, 0.098f,
                                0.222f, 0.135f,
                                0.248f, 0.195f,
                                0.226f, 0.252f,
                                0.220f, 0.312f,
                                0.290f, 0.375f,
                                0.312f, 0.560f,
                                0.324f, 0.790f,
                                0.312f, 0.945f,
                                0.062f, 0.945f,
                                0.052f, 0.750f,
                                0.068f, 0.440f,
                                0.112f, 0.360f,
                                0.148f, 0.285f,
                                0.125f, 0.205f,
                                0.152f, 0.132f,
                            ),
                            ClueOutline.sharp(
                                0.250f,
                                0.135f,
                                0.340f,
                                0.135f,
                                0.340f,
                                0.428f,
                                0.250f,
                                0.428f,
                            ),
                        ),
                        wordMarks = listOf(
                            SceneWordMark(wCole, x = 0.220f, y = 0.492f, width = 0.052f, height = 0.064f),
                            SceneWordMark(wSandhillCrane, x = 0.254f, y = 0.172f, width = 0.084f, height = 0.066f),
                        ),
                        portraitAssetKey = "portrait_man_in_black",
                        speakerName = "Agent Arthur Cole",
                        speakerRole = "FEDERAL LIAISON DESK",
                        summaryText = "\"AGENT COLE, Federal Liaison. We have already DISMISSED these Mason County rumors as a stray SANDHILL CRANE—and your engineer's bridge shudder was nothing more than a routine BARGE COLLISION.\"",
                        extractableWordIds = listOf(wCole, wDismissed, wSandhillCrane, wBargeCollision),
                    ),
                    SceneHotspotSpec(
                        id = "hs_pp_seizure_pocket",
                        label = "COLE'S BRIEFCASE",
                        kind = HotspotKind.POCKET,
                        xFraction = 0.51f,
                        yFraction = 0.56f,
                        zoomScale = 2.1f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.344f, 0.262f,
                                0.568f, 0.198f,
                                0.580f, 0.468f,
                                0.656f, 0.625f,
                                0.656f, 0.742f,
                                0.468f, 0.888f,
                                0.370f, 0.688f,
                            ),
                        ),
                        wordMarks = listOf(
                            SceneWordMark(wConfiscated, x = 0.476f, y = 0.576f, width = 0.106f, height = 0.145f),
                        ),
                        artifactAssetKey = "artifact_redacted_memo",
                        summaryText = "Stamped federal seizure folder resting atop witness sketches inside Cole's open briefcase: \"Deputy Calloway's sketches and Thornton's bridge strain reels CONFISCATED effective immediately under emergency transport silence.\"",
                        extractableWordIds = listOf(wConfiscated),
                    ),
                    SceneHotspotSpec(
                        id = "hs_pp_cipher_scan",
                        label = "COURIER CIPHER CASE",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.83f,
                        yFraction = 0.49f,
                        zoomScale = 2.1f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.722f, 0.338f,
                                0.892f, 0.318f,
                                0.935f, 0.352f,
                                0.934f, 0.628f,
                                0.762f, 0.664f,
                                0.724f, 0.602f,
                            ),
                        ),
                        artifactAssetKey = "artifact_silverwing_cipher",
                        summaryText = "Heavy olive-steel federal cipher courier box locked beside the newsroom teletype. Deduce the 4-rotor clearance code in 5 probes on the Crypto Rotor Lock.",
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
            WordTokenSpec(wDrake, "SHERIFF DRAKE", WordCategory.PERSON),
            WordTokenSpec(wHolt, "FOREMAN HOLT", WordCategory.PERSON),
            WordTokenSpec(wPursued, "PURSUED", WordCategory.ACTION),
            WordTokenSpec(wRecorded, "RECORDED", WordCategory.ACTION),
            WordTokenSpec(wConfiscated, "CONFISCATED", WordCategory.ACTION),
            WordTokenSpec(wDismissed, "DISMISSED", WordCategory.ACTION),
            WordTokenSpec(wEmitted, "EMITTED", WordCategory.ACTION),
            WordTokenSpec(wRadioed, "RADIOED", WordCategory.ACTION),
            WordTokenSpec(wIgnored, "IGNORED", WordCategory.ACTION),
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
                        portraitAssetKey = "portrait_bridge_inspector",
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
                        PanelSegment.Text("ROOST ASSAY: Igloo 4 vent dust yielded bioluminescent"),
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
