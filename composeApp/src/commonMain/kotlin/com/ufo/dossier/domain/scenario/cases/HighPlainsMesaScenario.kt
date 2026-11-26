package com.ufo.dossier.domain.scenario.cases

import com.ufo.dossier.domain.model.BenchPuzzleSpec
import com.ufo.dossier.domain.model.BlankSlotSpec
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.DeductionPanelKind
import com.ufo.dossier.domain.model.DeductionPanelSpec
import com.ufo.dossier.domain.model.HotspotKind
import com.ufo.dossier.domain.model.IdentityCardSpec
import com.ufo.dossier.domain.model.MiniPuzzleType
import com.ufo.dossier.domain.model.PanelSegment
import com.ufo.dossier.domain.model.SceneHotspotSpec
import com.ufo.dossier.domain.model.SceneTableauSpec
import com.ufo.dossier.domain.model.SceneWordMark
import com.ufo.dossier.domain.model.SpectrometerSpec
import com.ufo.dossier.domain.model.UvMarkerSpec
import com.ufo.dossier.domain.model.WordCategory
import com.ufo.dossier.domain.model.WordTokenSpec
import com.ufo.dossier.domain.scenario.CaseIds

/**
 * CASE 03: INCIDENT 1991 — HIGH PLAINS MESA (RIO ARRIBA, NEW MEXICO)
 * Freeze-Frame Exploration + Word Bank Extraction + Redacted Fill-in-the-Blank Deduction.
 */
internal fun highPlainsMesaScenario(): CaseScenario {
    val wBoone = "w_dm_boone"
    val wVasquez = "w_dm_vasquez"
    val wSato = "w_dm_sato"

    val wWitnessed = "w_dm_witnessed"
    val wUncovered = "w_dm_uncovered"
    val wPlanted = "w_dm_planted"
    val wTracked = "w_dm_tracked"

    val w0112 = "w_dm_0112z"
    val wBlueBeam = "w_dm_blue_beam"
    val wFreq42 = "w_dm_4_2_ghz"
    val wZeroAnthrax = "w_dm_zero_anthrax"
    val wAnthrax = "w_dm_seasonal_anthrax" // Red herring / cover story
    val wBalloons = "w_dm_weather_balloons" // Red herring
    val wImplant = "w_dm_subdermal_implant"
    val wUsdaDecoy = "w_dm_forged_usda_memo"
    val wDarpa = "w_dm_darpa_division"

    return CaseScenario(
        id = CaseIds.HIGH_PLAINS_MESA,
        caseCode = "91-DM4",
        title = "Incident 1991: High Plains Mesa",
        subtitle = "Rio Arriba Range // Biotelemetry Anomaly",
        dateLabel = "1991-10-14",
        locationSummary = "SECTOR 7 • ARCHULETA MESA",
        briefingSummary = "Six tagged cattle were found drained beneath a silent blue beam on Boone Ranch, while three locals arrived at Chama Clinic with scarless micro-implants. Explore the pasture, motel war room, and Hangar 9 to separate Sandia's forged memos from the truth.",
        initialSceneAssetKey = "scene_crash_perimeter",
        initialDispatchNote = "EXPLORE MODE: Inspect Boone Ranch, the Chama Motel War Room, and Sandia Hangar 9 to extract clues and spot forged cover stories.",
        scenes = listOf(
            SceneTableauSpec(
                id = "scene_dm_pasture",
                title = "Boone Ranch — North Pasture",
                shortTabLabel = "PASTURE",
                subtitle = "Sterilized 14-meter pasture circle beneath the Archuleta Mesa rim.",
                sceneAssetKey = "scene_dm_pasture_freeze",
                hotspots = listOf(
                    SceneHotspotSpec(
                        id = "hs_dm_boone_speech",
                        label = "RANCHER BOONE",
                        kind = HotspotKind.SPEECH,
                        xFraction = 0.22f,
                        yFraction = 0.44f,
                        zoomScale = 1.9f,
                        wordMarks = listOf(
                            SceneWordMark(wBoone, x = 0.080f, y = 0.640f, width = 0.214f, height = 0.080f),
                            SceneWordMark(w0112, x = 0.344f, y = 0.652f, width = 0.056f, height = 0.044f),
                        ),
                        portraitAssetKey = "portrait_rancher",
                        speakerName = "Harlan Boone",
                        speakerRole = "ARCHULETA MESA RANCHER",
                        summaryText = "\"Name's HARLAN BOONE. At 01:12Z I WITNESSED a silent silver orb hover over my north pasture—not a single tire track or chopper blade anywhere.\"",
                        extractableWordIds = listOf(wBoone, w0112, wWitnessed),
                    ),
                    SceneHotspotSpec(
                        id = "hs_dm_blue_beam_visual",
                        label = "SILVER ORB & BEAM",
                        kind = HotspotKind.VISUAL,
                        xFraction = 0.74f,
                        yFraction = 0.30f,
                        zoomScale = 2.2f,
                        summaryText = "Visual inspection above Archuleta Mesa: a smooth metallic orb projecting a sharp vertical BLUE BEAM directly down onto the sterilized pasture circle.",
                        extractableWordIds = listOf(wBlueBeam),
                    ),
                    SceneHotspotSpec(
                        id = "hs_dm_tag_scan",
                        label = "EAR TAG 418",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.52f,
                        yFraction = 0.72f,
                        zoomScale = 2.4f,
                        artifactAssetKey = "artifact_cattle_tag",
                        summaryText = "Warped aluminum livestock ear tag 418 recovered inside the ring. Balance all 5 coupled coils — including the Phase Inverter — on the Mass Spectrometer.",
                        scannedText = "METALLURGY VERIFIED: Micro-pitting matches absorption of a coherent 4.2 GHZ BURST — ruling out lightning or predators.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.SPECTROMETER,
                            difficulty = 2,
                            spectrometer = SpectrometerSpec(
                                channelLabels = listOf("Al-27", "Cu-63", "Fe-56", "RF-2.1", "RF-4.2"),
                                targetLevels = listOf(6, 6, 7, 3, 6),
                                coilEffects = listOf(
                                    listOf(2, 1, 0, 0, 0),
                                    listOf(0, 2, 1, 0, 0),
                                    listOf(0, 0, 2, 1, 0),
                                    listOf(0, 0, 0, 2, 1),
                                    listOf(1, -1, 1, -1, 2),
                                ),
                                solutionCoils = listOf(2, 3, 1, 2, 2),
                                maxCoilStep = 4,
                            ),
                        ),
                        extractableWordIds = listOf(wFreq42),
                    ),
                    SceneHotspotSpec(
                        id = "hs_dm_soil_scan",
                        label = "PASTURE SOIL RING",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.74f,
                        yFraction = 0.60f,
                        zoomScale = 2.1f,
                        artifactAssetKey = "artifact_burn_ring_soil",
                        summaryText = "Sterilized topsoil ring around the herd. Sweep all 3 UV bands and isolate genuine RF dehydration signatures from biological spore decoys.",
                        scannedText = "SOIL ASSAY: Confirmed ZERO ANTHRAX spores—the topsoil was flash-dehydrated by directed RF energy.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.UV_SCANNER,
                            difficulty = 2,
                            uvBands = listOf("254nm", "312nm", "365nm"),
                            uvMarkers = listOf(
                                UvMarkerSpec(0.26f, 0.34f, bandIndex = 0, isDecoy = false, label = "RF CRUST"),
                                UvMarkerSpec(0.76f, 0.68f, bandIndex = 0, isDecoy = false, label = "STERILE RING"),
                                UvMarkerSpec(0.52f, 0.42f, bandIndex = 0, isDecoy = true, label = "SPORE DECOY"),
                                UvMarkerSpec(0.68f, 0.30f, bandIndex = 1, isDecoy = false, label = "DEHYDRATION"),
                                UvMarkerSpec(0.30f, 0.72f, bandIndex = 1, isDecoy = true, label = "FERTILIZER"),
                                UvMarkerSpec(0.42f, 0.78f, bandIndex = 2, isDecoy = false, label = "NITRATE VOID"),
                                UvMarkerSpec(0.74f, 0.48f, bandIndex = 2, isDecoy = true, label = "ALKALI SALT"),
                            ),
                        ),
                        extractableWordIds = listOf(wZeroAnthrax),
                    ),
                ),
            ),
            SceneTableauSpec(
                id = "scene_dm_motel",
                title = "Chama Motel — Press War Room",
                shortTabLabel = "WAR ROOM",
                subtitle = "Blacked-out motel desk lined with clinic radiographs and RF logs.",
                sceneAssetKey = "scene_dm_motel_freeze",
                hotspots = listOf(
                    SceneHotspotSpec(
                        id = "hs_dm_vasquez_speech",
                        label = "REPORTER VASQUEZ",
                        kind = HotspotKind.SPEECH,
                        xFraction = 0.24f,
                        yFraction = 0.44f,
                        zoomScale = 2.0f,
                        wordMarks = listOf(
                            SceneWordMark(wVasquez, x = 0.236f, y = 0.618f, width = 0.050f, height = 0.078f),
                        ),
                        portraitAssetKey = "portrait_local_journalist",
                        speakerName = "Nadia Vasquez",
                        speakerRole = "SANTA FE CHRONICLE",
                        summaryText = "\"I'm NADIA VASQUEZ. Through clinic records I UNCOVERED three ranchers admitted with identical metallic traces behind the ear after the 01:12Z flash.\"",
                        extractableWordIds = listOf(wVasquez, wUncovered),
                    ),
                    SceneHotspotSpec(
                        id = "hs_dm_xray_scan",
                        label = "CLINIC X-RAY",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.59f,
                        yFraction = 0.60f,
                        zoomScale = 2.2f,
                        artifactAssetKey = "artifact_implant_xray",
                        summaryText = "Chama Clinic radiograph clipped to the motel lightbox. Counteract thermal lens drift and skip phantom slices on the Optical Gate Scrubber.",
                        scannedText = "RADIOGRAPH ISOLATED: Scarless 3mm SUBDERMAL IMPLANT crystalline lattice tuned precisely to 4.2 GHz.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.FRAME_SCRUBBER,
                            difficulty = 2,
                            targetFrame = 19,
                            totalFrames = 30,
                            phantomFrames = listOf(8, 13, 25),
                            targetSecondary = 0.72f,
                            targetTertiary = 0.42f,
                            driftRate = 0.020f,
                            lockHoldSeconds = 1.8f,
                        ),
                        extractableWordIds = listOf(wImplant),
                    ),
                    SceneHotspotSpec(
                        id = "hs_dm_rf_scan",
                        label = "FENCE-POST RF LOGGER",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.82f,
                        yFraction = 0.66f,
                        zoomScale = 2.1f,
                        artifactAssetKey = "artifact_geiger_spike",
                        summaryText = "Nadia's fence-post spectrum tape from Boone's pasture. Counter active RF drift across all 3 axes on the Harmonic Oscilloscope.",
                        scannedText = "SPECTRUM PEAK LOCKED: Unmarked helicopters TRACKED the 4.2 GHz beacon immediately after the pasture surge.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.OSCILLOSCOPE,
                            difficulty = 2,
                            targetPrimary = 0.74f,
                            targetSecondary = 0.62f,
                            targetTertiary = 0.78f,
                            harmonicOrder = 3,
                            driftRate = 0.028f,
                            lockHoldSeconds = 2.1f,
                        ),
                        extractableWordIds = listOf(wTracked),
                    ),
                ),
            ),
            SceneTableauSpec(
                id = "scene_dm_hangar9",
                title = "Sandia Annex — Hangar 9",
                shortTabLabel = "HANGAR 9",
                subtitle = "Unmarked Bell-412 flight pad and federal press briefing desk.",
                sceneAssetKey = "scene_dm_hangar9_freeze",
                hotspots = listOf(
                    SceneHotspotSpec(
                        id = "hs_dm_sato_speech",
                        label = "DR. KENJI SATO",
                        kind = HotspotKind.SPEECH,
                        xFraction = 0.26f,
                        yFraction = 0.42f,
                        zoomScale = 1.9f,
                        wordMarks = listOf(
                            SceneWordMark(wSato, x = 0.270f, y = 0.562f, width = 0.044f, height = 0.056f),
                            SceneWordMark(wAnthrax, x = 0.072f, y = 0.398f, width = 0.118f, height = 0.095f),
                        ),
                        portraitAssetKey = "portrait_aerospace_engineer",
                        speakerName = "Dr. Kenji Sato",
                        speakerRole = "SANDIA ACOUSTIC LAB",
                        summaryText = "\"DR. SATO, Sandia Labs. Boone's herd died of routine SEASONAL ANTHRAX—and our Bell-412 choppers only haul WEATHER BALLOONS for White Sands.\"",
                        extractableWordIds = listOf(wSato, wAnthrax, wBalloons),
                    ),
                    SceneHotspotSpec(
                        id = "hs_dm_decoy_pocket",
                        label = "PRESS BRIEFING TRAY",
                        kind = HotspotKind.POCKET,
                        xFraction = 0.54f,
                        yFraction = 0.60f,
                        zoomScale = 2.4f,
                        wordMarks = listOf(
                            SceneWordMark(wUsdaDecoy, x = 0.498f, y = 0.566f, width = 0.088f, height = 0.105f),
                        ),
                        artifactAssetKey = "artifact_redacted_memo",
                        summaryText = "Backdated Sandia printer proof left in Sato's briefcase: \"Ensure the FORGED USDA MEMO is PLANTED with local radio stations before sunrise.\"",
                        extractableWordIds = listOf(wUsdaDecoy, wPlanted),
                    ),
                    SceneHotspotSpec(
                        id = "hs_dm_manifest_scan",
                        label = "CHOPPER FLIGHT LOG",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.80f,
                        yFraction = 0.62f,
                        zoomScale = 2.1f,
                        artifactAssetKey = "artifact_flight_manifest",
                        summaryText = "Locked Bell-412 cargo manifest from Hangar 9. Deduce the 4-rotor clearance code in 5 probes on the Crypto Rotor Lock.",
                        scannedText = "MANIFEST UNLOCKED: Airborne 4.2 GHz receiver arrays belong to the DARPA BIO-ACOUSTIC retrieval division.",
                        benchPuzzle = BenchPuzzleSpec(
                            type = MiniPuzzleType.CIPHER_TUMBLER,
                            difficulty = 2,
                            cipherCode = "D628",
                            cipherClue = "ALL 4 UNIQUE · ONE LETTER IN SLOT 1 OR 4 · 3 EVEN DIGITS SUM TO 16",
                            rotorCharset = "12468AD",
                            maxAttempts = 5,
                        ),
                        extractableWordIds = listOf(wDarpa),
                    ),
                ),
            ),
        ),
        wordPool = listOf(
            WordTokenSpec(wBoone, "HARLAN BOONE", WordCategory.PERSON),
            WordTokenSpec(wVasquez, "NADIA VASQUEZ", WordCategory.PERSON),
            WordTokenSpec(wSato, "DR. SATO", WordCategory.PERSON),
            WordTokenSpec(wWitnessed, "WITNESSED", WordCategory.ACTION),
            WordTokenSpec(wUncovered, "UNCOVERED", WordCategory.ACTION),
            WordTokenSpec(wPlanted, "PLANTED", WordCategory.ACTION),
            WordTokenSpec(wTracked, "TRACKED", WordCategory.ACTION),
            WordTokenSpec(w0112, "01:12Z", WordCategory.DETAIL),
            WordTokenSpec(wBlueBeam, "BLUE BEAM", WordCategory.DETAIL),
            WordTokenSpec(wFreq42, "4.2 GHZ BURST", WordCategory.DETAIL),
            WordTokenSpec(wZeroAnthrax, "ZERO ANTHRAX", WordCategory.DETAIL),
            WordTokenSpec(wAnthrax, "SEASONAL ANTHRAX", WordCategory.DETAIL),
            WordTokenSpec(wBalloons, "WEATHER BALLOONS", WordCategory.DETAIL),
            WordTokenSpec(wImplant, "SUBDERMAL IMPLANT", WordCategory.DETAIL),
            WordTokenSpec(wUsdaDecoy, "FORGED USDA MEMO", WordCategory.DETAIL),
            WordTokenSpec(wDarpa, "DARPA BIO-ACOUSTIC", WordCategory.DETAIL),
        ),
        panels = listOf(
            DeductionPanelSpec(
                id = "panel_dm_identities",
                kind = DeductionPanelKind.IDENTITIES,
                title = "RIO ARRIBA KEY FIGURES",
                subtitle = "Match each witness portrait to what they saw, uncovered, or fabricated.",
                blanks = listOf(
                    BlankSlotSpec("dm_id_1_who", setOf(wBoone), WordCategory.PERSON),
                    BlankSlotSpec("dm_id_1_act", setOf(wWitnessed), WordCategory.ACTION),
                    BlankSlotSpec("dm_id_2_who", setOf(wVasquez), WordCategory.PERSON),
                    BlankSlotSpec("dm_id_2_act", setOf(wUncovered), WordCategory.ACTION),
                    BlankSlotSpec("dm_id_3_who", setOf(wSato), WordCategory.PERSON),
                    BlankSlotSpec("dm_id_3_act", setOf(wPlanted), WordCategory.ACTION),
                ),
                identityCards = listOf(
                    IdentityCardSpec(
                        id = "card_boone",
                        portraitAssetKey = "portrait_rancher",
                        caption = "ARCHULETA MESA RANCHER",
                        segments = listOf(
                            PanelSegment.Blank("dm_id_1_who"),
                            PanelSegment.Blank("dm_id_1_act"),
                            PanelSegment.Text("the silent silver orb hovering over North Pasture."),
                        ),
                    ),
                    IdentityCardSpec(
                        id = "card_vasquez",
                        portraitAssetKey = "portrait_local_journalist",
                        caption = "SANTA FE CHRONICLE",
                        segments = listOf(
                            PanelSegment.Blank("dm_id_2_who"),
                            PanelSegment.Blank("dm_id_2_act"),
                            PanelSegment.Text("three matching clinic cases with metallic filaments."),
                        ),
                    ),
                    IdentityCardSpec(
                        id = "card_sato",
                        portraitAssetKey = "portrait_aerospace_engineer",
                        caption = "SANDIA ACOUSTIC LAB",
                        segments = listOf(
                            PanelSegment.Blank("dm_id_3_who"),
                            PanelSegment.Blank("dm_id_3_act"),
                            PanelSegment.Text("a backdated livestock disease bulletin with local press."),
                        ),
                    ),
                ),
                solvedSummary = "Harlan Boone witnessed the orb, Nadia Vasquez uncovered the clinic cases, and Dr. Sato planted the forged USDA memo.",
            ),
            DeductionPanelSpec(
                id = "panel_dm_forensics",
                kind = DeductionPanelKind.FORENSICS,
                title = "BIOTELEMETRY & SOIL LOG",
                subtitle = "Match the verified pasture and clinic forensic signatures.",
                blanks = listOf(
                    BlankSlotSpec("dm_for_freq", setOf(wFreq42), WordCategory.DETAIL),
                    BlankSlotSpec("dm_for_soil", setOf(wZeroAnthrax), WordCategory.DETAIL),
                    BlankSlotSpec("dm_for_xray", setOf(wImplant), WordCategory.DETAIL),
                    BlankSlotSpec("dm_for_decoy", setOf(wUsdaDecoy), WordCategory.DETAIL),
                ),
                proseLines = listOf(
                    listOf(
                        PanelSegment.Text("TAG 418 ASSAY: Aluminum warped by a"),
                        PanelSegment.Blank("dm_for_freq"),
                        PanelSegment.Text("; pasture soil showed"),
                        PanelSegment.Blank("dm_for_soil"),
                        PanelSegment.Text("."),
                    ),
                    listOf(
                        PanelSegment.Text("CLINIC LINK: Scarless"),
                        PanelSegment.Blank("dm_for_xray"),
                        PanelSegment.Text("resonates at the same band, refuting Sandia's"),
                        PanelSegment.Blank("dm_for_decoy"),
                        PanelSegment.Text("."),
                    ),
                ),
                solvedSummary = "Verified 4.2 GHz burst, zero anthrax spores, scarless subdermal implant, and Sandia's forged USDA memo.",
            ),
            DeductionPanelSpec(
                id = "panel_dm_summary",
                kind = DeductionPanelKind.SUMMARY,
                title = "DECLASSIFIED MESA REPORT",
                subtitle = "Complete the final Archuleta Mesa reconstruction.",
                blanks = listOf(
                    BlankSlotSpec("dm_sum_time", setOf(w0112), WordCategory.DETAIL),
                    BlankSlotSpec("dm_sum_beam", setOf(wBlueBeam), WordCategory.DETAIL),
                    BlankSlotSpec("dm_sum_cover", setOf(wAnthrax), WordCategory.DETAIL),
                    BlankSlotSpec("dm_sum_org", setOf(wDarpa), WordCategory.DETAIL),
                    BlankSlotSpec("dm_sum_act", setOf(wTracked), WordCategory.ACTION),
                ),
                proseLines = listOf(
                    listOf(
                        PanelSegment.Text("At"),
                        PanelSegment.Blank("dm_sum_time"),
                        PanelSegment.Text("a silent"),
                        PanelSegment.Blank("dm_sum_beam"),
                        PanelSegment.Text("swept Boone Ranch, which Sandia dismissed as"),
                        PanelSegment.Blank("dm_sum_cover"),
                        PanelSegment.Text("."),
                    ),
                    listOf(
                        PanelSegment.Text("In truth, unmarked Bell-412 helicopters from"),
                        PanelSegment.Blank("dm_sum_org"),
                        PanelSegment.Text("actively"),
                        PanelSegment.Blank("dm_sum_act"),
                        PanelSegment.Text("the 4.2 GHz biotelemetry beacons from Hangar 9."),
                    ),
                ),
                solvedSummary = "01:12Z blue beam dismissed as seasonal anthrax while DARPA Bio-Acoustic helicopters tracked 4.2 GHz beacons.",
            ),
        ),
    )
}
