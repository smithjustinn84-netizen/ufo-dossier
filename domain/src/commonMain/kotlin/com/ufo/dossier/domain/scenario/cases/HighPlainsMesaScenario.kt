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
    val wPell = "w_dm_pell" // Decoy: clinic doctor who misdiagnosed the cases
    val wKelso = "w_dm_kelso" // Decoy: copied on the memo, not its author

    val wWitnessed = "w_dm_witnessed"
    val wUncovered = "w_dm_uncovered"
    val wPlanted = "w_dm_planted"
    val wTracked = "w_dm_tracked"
    val wDiagnosed = "w_dm_diagnosed" // Decoy
    val wShredded = "w_dm_shredded" // Decoy

    val w0112 = "w_dm_0112z"
    val wBlueBeam = "w_dm_blue_beam"
    val wFreq42 = "w_dm_4_2_ghz"
    val wZeroAnthrax = "w_dm_zero_anthrax"
    val wAnthrax = "w_dm_seasonal_anthrax" // Red herring / cover story
    val wBalloons = "w_dm_weather_balloons" // Red herring
    val wRustlers = "w_dm_cattle_rustlers" // Red herring / cover story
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
        introduction = listOf(
            "14 OCTOBER 1991 — RIO ARRIBA COUNTY, NEW MEXICO. Six tagged cattle were found dead in a perfect circle on Boone Ranch, in the shadow of Archuleta Mesa.",
            "That same week three locals walked into the Chama clinic with something under their skin and no memory of how it got there. Days later a Sandia press team arrived with an explanation already printed.",
            "Three frames survived: the pasture, the motel war room and Hangar 9. Separate the evidence from the paperwork.",
        ),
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
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.205f, 0.122f,
                                0.244f, 0.195f,
                                0.292f, 0.165f,
                                0.278f, 0.215f,
                                0.260f, 0.275f,
                                0.268f, 0.365f,
                                0.312f, 0.400f,
                                0.335f, 0.445f,
                                0.380f, 0.415f,
                                0.402f, 0.455f,
                                0.324f, 0.468f,
                                0.316f, 0.610f,
                                0.075f, 0.612f,
                                0.098f, 0.515f,
                                0.132f, 0.425f,
                                0.175f, 0.370f,
                                0.124f, 0.352f,
                                0.138f, 0.248f,
                            ),
                            ClueOutline.sharp(
                                0.066f,
                                0.625f,
                                0.308f,
                                0.640f,
                                0.306f,
                                0.738f,
                                0.066f,
                                0.720f,
                            ),
                            ClueOutline.sharp(
                                0.334f,
                                0.635f,
                                0.408f,
                                0.635f,
                                0.408f,
                                0.732f,
                                0.336f,
                                0.734f,
                            ),
                        ),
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
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.738f, 0.105f,
                                0.768f, 0.125f,
                                0.778f, 0.178f,
                                0.768f, 0.230f,
                                0.738f, 0.248f,
                                0.708f, 0.230f,
                                0.698f, 0.178f,
                                0.708f, 0.125f,
                            ),
                            ClueOutline.sharp(
                                0.704f,
                                0.240f,
                                0.704f,
                                0.655f,
                                closed = false,
                            ),
                            ClueOutline.sharp(
                                0.772f,
                                0.240f,
                                0.772f,
                                0.655f,
                                closed = false,
                            ),
                        ),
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
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.464f, 0.680f,
                                0.484f, 0.670f,
                                0.512f, 0.724f,
                                0.560f, 0.760f,
                                0.595f, 0.842f,
                                0.578f, 0.875f,
                                0.500f, 0.935f,
                                0.482f, 0.920f,
                                0.456f, 0.822f,
                                0.472f, 0.748f,
                            ),
                        ),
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
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.548f, 0.688f,
                                0.605f, 0.656f,
                                0.735f, 0.646f,
                                0.865f, 0.660f,
                                0.922f, 0.690f,
                                0.862f, 0.725f,
                                0.735f, 0.738f,
                                0.605f, 0.722f,
                            ),
                        ),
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
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.245f, 0.200f,
                                0.305f, 0.245f,
                                0.320f, 0.355f,
                                0.295f, 0.495f,
                                0.278f, 0.530f,
                                0.305f, 0.678f,
                                0.360f, 0.745f,
                                0.432f, 0.772f,
                                0.435f, 0.818f,
                                0.355f, 0.812f,
                                0.325f, 0.860f,
                                0.270f, 0.880f,
                                0.175f, 0.892f,
                                0.072f, 0.855f,
                                0.068f, 0.725f,
                                0.078f, 0.500f,
                                0.145f, 0.438f,
                                0.160f, 0.335f,
                                0.192f, 0.228f,
                            ),
                        ),
                        wordMarks = listOf(
                            SceneWordMark(wVasquez, x = 0.236f, y = 0.618f, width = 0.050f, height = 0.078f),
                        ),
                        portraitAssetKey = "portrait_local_journalist",
                        speakerName = "Nadia Vasquez",
                        speakerRole = "SANTA FE CHRONICLE",
                        summaryText = "\"I'm NADIA VASQUEZ. DR. PELL DIAGNOSED them all as tick bites, but through clinic records I UNCOVERED three ranchers admitted with identical metallic traces behind the ear after the 01:12Z flash.\"",
                        extractableWordIds = listOf(wVasquez, wUncovered, wPell, wDiagnosed),
                    ),
                    SceneHotspotSpec(
                        id = "hs_dm_xray_scan",
                        label = "CLINIC X-RAY",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.59f,
                        yFraction = 0.60f,
                        zoomScale = 2.2f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.520f, 0.452f,
                                0.688f, 0.452f,
                                0.700f, 0.472f,
                                0.698f, 0.785f,
                                0.655f, 0.832f,
                                0.484f, 0.805f,
                                0.484f, 0.765f,
                            ),
                        ),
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
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.734f, 0.535f,
                                0.792f, 0.522f,
                                0.798f, 0.496f,
                                0.868f, 0.496f,
                                0.880f, 0.532f,
                                0.942f, 0.542f,
                                0.944f, 0.865f,
                                0.898f, 0.896f,
                                0.734f, 0.842f,
                            ),
                            ClueOutline.smooth(
                                0.782f, 0.725f,
                                0.848f, 0.738f,
                                0.815f, 0.865f,
                                0.750f, 0.942f,
                                0.662f, 0.976f,
                                0.576f, 0.938f,
                                0.642f, 0.868f,
                                0.734f, 0.858f,
                                0.758f, 0.780f,
                            ),
                        ),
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
                        outlines = listOf(
                            ClueOutline.smooth(
                                0.264f, 0.230f,
                                0.302f, 0.268f,
                                0.304f, 0.388f,
                                0.352f, 0.458f,
                                0.380f, 0.625f,
                                0.376f, 0.785f,
                                0.355f, 0.955f,
                                0.214f, 0.955f,
                                0.208f, 0.680f,
                                0.135f, 0.618f,
                                0.095f, 0.558f,
                                0.112f, 0.525f,
                                0.175f, 0.572f,
                                0.215f, 0.485f,
                                0.244f, 0.415f,
                                0.226f, 0.340f,
                                0.230f, 0.260f,
                            ),
                            ClueOutline.sharp(
                                0.056f,
                                0.372f,
                                0.195f,
                                0.380f,
                                0.205f,
                                0.736f,
                                0.072f,
                                0.752f,
                            ),
                        ),
                        wordMarks = listOf(
                            SceneWordMark(wSato, x = 0.270f, y = 0.562f, width = 0.044f, height = 0.056f),
                            SceneWordMark(wAnthrax, x = 0.072f, y = 0.398f, width = 0.118f, height = 0.095f),
                        ),
                        portraitAssetKey = "portrait_aerospace_engineer",
                        speakerName = "Dr. Kenji Sato",
                        speakerRole = "SANDIA ACOUSTIC LAB",
                        summaryText = "\"DR. SATO, Sandia Labs. Boone's herd died of routine SEASONAL ANTHRAX, any cut hides were CATTLE RUSTLERS—and our Bell-412 choppers only haul WEATHER BALLOONS for White Sands.\"",
                        extractableWordIds = listOf(wSato, wAnthrax, wBalloons, wRustlers),
                    ),
                    SceneHotspotSpec(
                        id = "hs_dm_decoy_pocket",
                        label = "PRESS BRIEFING TRAY",
                        kind = HotspotKind.POCKET,
                        xFraction = 0.54f,
                        yFraction = 0.60f,
                        zoomScale = 2.4f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.488f, 0.482f,
                                0.630f, 0.488f,
                                0.634f, 0.512f,
                                0.610f, 0.692f,
                                0.610f, 0.770f,
                                0.550f, 0.800f,
                                0.408f, 0.762f,
                                0.408f, 0.700f,
                                0.472f, 0.678f,
                            ),
                        ),
                        wordMarks = listOf(
                            SceneWordMark(wUsdaDecoy, x = 0.498f, y = 0.566f, width = 0.088f, height = 0.105f),
                        ),
                        artifactAssetKey = "artifact_redacted_memo",
                        summaryText = "Backdated Sandia printer proof left in Sato's briefcase: \"Ensure the FORGED USDA MEMO is PLANTED with local radio stations before sunrise. MAJ. KELSO has SHREDDED all other drafts.\"",
                        extractableWordIds = listOf(wUsdaDecoy, wPlanted, wKelso, wShredded),
                    ),
                    SceneHotspotSpec(
                        id = "hs_dm_manifest_scan",
                        label = "CHOPPER FLIGHT LOG",
                        kind = HotspotKind.FORENSIC,
                        xFraction = 0.80f,
                        yFraction = 0.62f,
                        zoomScale = 2.1f,
                        outlines = listOf(
                            ClueOutline.sharp(
                                0.758f,
                                0.654f,
                                0.830f,
                                0.664f,
                                0.798f,
                                0.832f,
                                0.722f,
                                0.810f,
                            ),
                            ClueOutline.smooth(
                                0.670f, 0.570f,
                                0.695f, 0.488f,
                                0.738f, 0.448f,
                                0.820f, 0.415f,
                                0.896f, 0.442f,
                                0.922f, 0.490f,
                                0.936f, 0.620f,
                                0.885f, 0.662f,
                                0.790f, 0.648f,
                                0.698f, 0.635f,
                            ),
                        ),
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
            WordTokenSpec(wPell, "DR. PELL", WordCategory.PERSON),
            WordTokenSpec(wKelso, "MAJ. KELSO", WordCategory.PERSON),
            WordTokenSpec(wWitnessed, "WITNESSED", WordCategory.ACTION),
            WordTokenSpec(wUncovered, "UNCOVERED", WordCategory.ACTION),
            WordTokenSpec(wPlanted, "PLANTED", WordCategory.ACTION),
            WordTokenSpec(wTracked, "TRACKED", WordCategory.ACTION),
            WordTokenSpec(wDiagnosed, "DIAGNOSED", WordCategory.ACTION),
            WordTokenSpec(wShredded, "SHREDDED", WordCategory.ACTION),
            WordTokenSpec(w0112, "01:12Z", WordCategory.DETAIL),
            WordTokenSpec(wBlueBeam, "BLUE BEAM", WordCategory.DETAIL),
            WordTokenSpec(wFreq42, "4.2 GHZ BURST", WordCategory.DETAIL),
            WordTokenSpec(wZeroAnthrax, "ZERO ANTHRAX", WordCategory.DETAIL),
            WordTokenSpec(wAnthrax, "SEASONAL ANTHRAX", WordCategory.DETAIL),
            WordTokenSpec(wBalloons, "WEATHER BALLOONS", WordCategory.DETAIL),
            WordTokenSpec(wRustlers, "CATTLE RUSTLERS", WordCategory.DETAIL),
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
