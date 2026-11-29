# Asset Inventory & Production Guide

This document tracks all bundled visual, audio, launcher, and UI assets in *UFO Dossier* (v4.0 — Freeze-Frame Deduction Edition), along with optional polish and expansion assets.

---

## 1. Currently Bundled Assets

### 1.1 Visual Assets (`core/ui/composeResources/drawable/`)
54 WebP illustrations are registered in [`DossierAssetRegistry.kt`](../core/ui/src/com/ufo/dossier/core/assets/DossierAssetRegistry.kt) and validated by [`ScenarioAssetIntegrityTest.kt`](../core/ui/test/com/ufo/dossier/core/assets/ScenarioAssetIntegrityTest.kt) (which asserts that every registered asset is used across the curated 5-case anthology):

* **Staged Freeze-Frame Tableaux (15 WebP — all 15 scenes across Cases 01–05):**
  * `scene_arroyo_freeze_frame.webp` *(Case 01 Scene 1 — Arroyo Seco Crash Ring)*
  * `scene_h18_tarmac_freeze.webp` *(Case 01 Scene 2 — Hangar 18 Tarmac; includes `SceneWordMark`s)*
  * `scene_h18_bunker_freeze.webp` *(Case 01 Scene 3 — Sub-Level 3 Command Bunker; includes `SceneWordMark`s)*
  * `scene_rc_forest_freeze.webp` *(Case 02 Scene 1 — RAF Woodbridge Forest Clearing; includes `SceneWordMark`s)*
  * `scene_rc_east_gate_freeze.webp` *(Case 02 Scene 2 — East Gate Whitehall Checkpoint; includes `SceneWordMark`s)*
  * `scene_rc_bunker_freeze.webp` *(Case 02 Scene 3 — Bentwaters Nuclear Radar Bunker; includes `SceneWordMark`s)*
  * `scene_dm_pasture_freeze.webp` *(Case 03 Scene 1 — Boone Ranch North Pasture; includes `SceneWordMark`s)*
  * `scene_dm_motel_freeze.webp` *(Case 03 Scene 2 — Chama Motel Press War Room; includes `SceneWordMark`s)*
  * `scene_dm_hangar9_freeze.webp` *(Case 03 Scene 3 — Sandia Annex Hangar 9; includes `SceneWordMark`s)*
  * `scene_pp_tnt_freeze.webp` *(Case 04 Scene 1 — TNT Area Munitions Igloo 4; includes `SceneWordMark`s)*
  * `scene_pp_bridge_freeze.webp` *(Case 04 Scene 2 — Silver Bridge North Tower; includes `SceneWordMark`s)*
  * `scene_pp_newsroom_freeze.webp` *(Case 04 Scene 3 — Point Pleasant Register Newsroom; includes `SceneWordMark`s)*
  * `scene_nm_deck_freeze.webp` *(Case 05 Scene 1 — USS Nimitz Flight Deck)*
  * `scene_nm_cic_freeze.webp` *(Case 05 Scene 2 — USS Princeton Aegis CIC)*
  * `scene_nm_ready_room_freeze.webp` *(Case 05 Scene 3 — Intel Ready Room)*
* **Archive Cover Scenes (5 registered WebP + 2 unreferenced legacy plates):**
  * `scene_crash_perimeter.webp` *(Case 03 archive cover)*
  * `scene_desert_hangar.webp` *(Case 01 archive cover)*
  * `scene_forest_clearing.webp` *(Case 02 archive cover)*
  * `scene_point_pleasant_cover.webp` *(Case 04 archive cover)*
  * `scene_nimitz_cover.webp` *(Case 05 archive cover)*
  * `scene_motel_war_room.webp` *(present in `drawable/`, superseded by staged freeze-frames)*
  * `scene_radar_bunker.webp` *(present in `drawable/`, superseded by staged freeze-frames)*
* **Witness & Operative Portraits (14 WebP):**
  * `portrait_aerospace_engineer.webp`
  * `portrait_bridge_inspector.webp`
  * `portrait_fighter_pilot.webp`
  * `portrait_local_journalist.webp`
  * `portrait_man_in_black.webp`
  * `portrait_mi6_liaison.webp`
  * `portrait_project_director.webp`
  * `portrait_radar_operator.webp`
  * `portrait_rancher.webp`
  * `portrait_sheriff.webp`
  * `portrait_whistleblower.webp`
  * `portrait_cmdr_callahan.webp` *(Case 05)*
  * `portrait_cpo_delgado.webp` *(Case 05)*
  * `portrait_victor_sloane.webp` *(Case 05)*
* **Forensic Evidence Artifacts (20 WebP):**
  * `artifact_bridge_seismograph.webp`
  * `artifact_burn_ring_soil.webp`
  * `artifact_cattle_tag.webp`
  * `artifact_encrypted_floppy.webp`
  * `artifact_flight_manifest.webp`
  * `artifact_geiger_spike.webp`
  * `artifact_gun_camera_still.webp`
  * `artifact_implant_xray.webp`
  * `artifact_metamaterial_shard.webp`
  * `artifact_phosphor_scales.webp`
  * `artifact_radar_tape.webp`
  * `artifact_redacted_memo.webp`
  * `artifact_river_radar.webp`
  * `artifact_silverwing_cipher.webp`
  * `artifact_apg73_jam_log.webp` *(Case 05)*
  * `artifact_atflir_gimbal.webp` *(Case 05)*
  * `artifact_cec_relay.webp` *(Case 05)*
  * `artifact_custody_receipt.webp` *(Case 05)*
  * `artifact_gofast_ir_frame.webp` *(Case 05)*
  * `artifact_spy1_track_plot.webp` *(Case 05)*

### 1.2 Audio Assets (`androidApp/res/raw/`)
12 procedurally synthesized 16-bit PCM, 44.1 kHz stereo `.wav` files normalized to -3 dBFS via [`scripts/synthesize_sfx.py`](../scripts/synthesize_sfx.py) and wired through [`TerminalAudioRouter.kt`](../core/audio/src/com/ufo/dossier/core/audio/TerminalAudioRouter.kt) and [`AndroidSoundPoolEngine.kt`](../core/audio/src@android/com/ufo/dossier/core/audio/AndroidSoundPoolEngine.kt):

* `sfx_directive_tap.wav` — Mode/scene/panel tabs, hotspot taps, archive navigation, and cipher rotor detents
* `sfx_token_tick.wav` — Word Bank blank assignment, teletype dispatch streaming ticks, UV sweep, and 16mm frame steps
* `sfx_word_extract.wav` — Keywords lifted from a hotspot into the Word Bank
* `sfx_artifact_inspect.wav` — Standard forensic lab scan completion
* `sfx_redaction_unblack.wav` — Deduction panel verified with `0` mistakes (`DECLASSIFIED ✓`)
* `sfx_credibility_drop.wav` — Deduction panel rejected (`3+` mistakes)
* `sfx_geiger_burst.wav` — Radioactive/anomalous forensic scan completion (`geiger`, `burn_ring`, `metamaterial`, `soil`, `radiation`) and UV scanner isotope captures
* `sfx_instrument_lock.wav` — Oscilloscope, spectrometer, radar triangulator, and patchbay signal locks
* `sfx_radar_ping.wav` — Splash boot radar lock and title-screen radar taps
* `sfx_near_miss.wav` — Deduction panel `CLOSE — 2 OR FEWER MISTAKES` feedback
* `sfx_anomaly_alert.wav` — Lab-bench error / decoy rejection
* `sfx_case_closed.wav` — All 3 panels declassified and final case rank sealed

2 procedurally composed, seamless-looping 48 kHz stereo Ogg/Opus score tracks via [`scripts/synthesize_music.py`](../scripts/synthesize_music.py), played by [`Media3AmbientAudioEngine.kt`](../core/audio/src@android/com/ufo/dossier/core/audio/Media3AmbientAudioEngine.kt) and crossfaded by `TerminalAmbientScene`:

* `mus_title_theme.ogg` — 64 s title / Case Archive theme (`TerminalAmbientScene.TITLE`)
* `mus_investigation.ogg` — 96 s in-case underscore (`TerminalAmbientScene.INVESTIGATION`)

### 1.3 App Packaging & Procedural UI Graphics
* **Adaptive Android Launcher Icons (`androidApp/src/main/res/`):** Bundled `ic_launcher` and `ic_launcher_round` across `mipmap-mdpi` through `mipmap-xxxhdpi`, plus `mipmap-anydpi-v26` adaptive XMLs (`ic_launcher_foreground.xml`, `ic_launcher_background.xml`, `ic_launcher_monochrome.xml`) wired in [`AndroidManifest.xml`](../androidApp/src/main/AndroidManifest.xml).
* **Compose `Canvas` Forensic Instruments ([`LabBenchPuzzleDialog.kt`](../feature/terminal/src/com/ufo/dossier/feature/terminal/components/LabBenchPuzzleDialog.kt)):** All 4 lab tools (*Oscilloscope Tuner*, *UV / Isotope Scanner*, *Cipher Tumbler*, *16mm / X-Ray Scrubber*) are rendered procedurally in Compose `Canvas` layered over the existing `artifact_*.webp` images.
* **Tactile Terminal Components ([`TerminalJuice.kt`](../core/designsystem/src/com/ufo/dossier/core/designsystem/components/TerminalJuice.kt)):** Procedural CRT scanline overlay, breathing phosphor status LEDs, expanding radar pin pulses, and animated rubber-stamp badges.

---

## 2. Optional Polish & Expansion Assets

| Asset | Current State | How to Create / Wire | Target Location |
| :--- | :--- | :--- | :--- |
| **Staged Freeze-Frames for Case 03 Scenes 2 & 3** | Case 03 Scene 2 (`scene_motel_war_room`) and Scene 3 (`scene_desert_hangar`) currently use establishing art without in-scene `SceneWordMark` lettering. | Illustrate staged 16:9 freeze-frames with legible in-scene props, convert to `.webp`, register in `DossierAssetRegistry.kt`, and add `SceneWordMark` coordinates in `HighPlainsMesaScenario.kt`. | `core/ui/composeResources/drawable/` |
| **Custom Monospace / Typewriter Font** | [`FieldTerminalTypography.kt`](../core/designsystem/src/com/ufo/dossier/core/designsystem/theme/FieldTerminalTypography.kt) uses system `FontFamily.Monospace`. | Add a permissively licensed `.ttf` (e.g., *IBM Plex Mono* or *JetBrains Mono* for CRT telemetry, *Special Elite* for dossier stamps) and load via `Font(Res.font.*)`. | `core/ui/src/commonMain/composeResources/font/` |
| **Per-Case Score Variations** | All 3 cases share `mus_investigation.ogg`. | Add a `compose_*` function to [`scripts/synthesize_music.py`](../scripts/synthesize_music.py), a `TerminalAmbientScene` entry, and its `rawRes` mapping in `Media3AmbientAudioEngine.kt`. | `androidApp/res/raw/` |
| **Optional Remaining Case 04 Portraits & Artifacts** | Case 04's 3 freeze-frame scenes, archive cover, Maeve Thornton portrait, and 4 forensic artifacts are custom-generated; Calloway (`portrait_sheriff`), Cole (`portrait_man_in_black`), Eyebar X-ray (`artifact_implant_xray`), and seizure folder (`artifact_redacted_memo`) reuse existing matching plates. | Generate the 4 optional `512x512` plates below (`portrait_deputy_calloway`, `portrait_federal_agent`, `artifact_eyebar_fracture`, `artifact_suppression_order`), register in `DossierAssetRegistry.kt`, wire in `PointPleasantScenario.kt`, and run `ScenarioAssetIntegrityTest`. | `core/ui/composeResources/drawable/` |

### 2.1 Optional Remaining Case 04 Art Prompts

**Shared Style Anchor:**
> Vintage noir ink-and-wash graphic novel illustration printed on aged warm manila/parchment paper, framed by a clean thin black ink square border with a narrow aged cream paper margin around all four sides. Bold black ink contours, fine crosshatching, stippling, muted charcoal, warm dark olive, and sepia wash palette. No text, no watermarks.

* **Portraits (`512x512`):** `portrait_deputy_calloway.webp` (weathered 1960s WV deputy in campaign hat), `portrait_federal_agent.webp` (gaunt impassive 1960s Man in Black in fedora and narrow glasses).
* **Forensic Artifacts (`512x512`):** `artifact_eyebar_fracture.webp` (backlit industrial X-ray of hairline fracture inside steel eyebar pin joint), `artifact_suppression_order.webp` (open leather folder with crumpled winged-entity witness sketch clipped beneath a heavily redacted seizure order).

### 2.2 Case 05 (*Incident 2004: Nimitz Strike Group*) Custom Art Prompts

*Done (2026-11-28):* the cover, 3 freeze-frames, 3 portraits and 6 artifacts were generated with Recraft (recraftv4.1, private custom style "UFO Dossier Noir Ink" built from `scene_pp_bridge_freeze`, `scene_dm_motel_freeze`, `portrait_sheriff`, `artifact_radar_tape` and `artifact_redacted_memo`), then refined with Gemini Nano Banana (`portrait_cpo_delgado`, `artifact_custody_receipt`, `artifact_atflir_gimbal`, `scene_nm_deck_freeze`, `scene_nm_cic_freeze`, and `scene_nimitz_cover`) for character likeness, spelling, and scene-to-artifact consistency, resized to the house sizes and saved with `cwebp -q 85`. The scenes have no in-scene lettering, so there are no `SceneWordMark`s; the prompts below are kept for reference.

**Shared Style Anchor:** Same vintage noir ink-and-wash graphic novel style on aged manila paper with a thin black ink rectangular border and narrow cream margin.

* **Archive Cover (`scene_nimitz_cover.webp`, 1024×576):** Nocturnal/twilight wide shot of aircraft carrier `USS NIMITZ (CVN-68)` cutting through Pacific swells with an F/A-18F Super Hornet parked near Catapult 2, cruiser `USS PRINCETON` silhouetted on the horizon, and a smooth bright-white 40-foot Tic Tac capsule hovering silently above churning whitewater off the bow.
* **Scene 1 Freeze-Frame (`scene_nm_deck_freeze.webp`, 1376×768):** Left foreground: VFA-41 F/A-18F pilot Cmdr. Pete Callahan beside his Super Hornet nose on the flight deck with legible flight-suit patch `CALLAHAN`, tail stencil `USS NIMITZ`, and helmet kneeboard timestamp `14:20Z`. Center-left: technician pulling a ruggedized Raytheon `ATFLIR` targeting pod cartridge. Upper right: chalk debrief board sketched with a smooth white `40-FT TIC TAC` over churning waves. Lower right: portable APG-73 radar ECM diagnostic unit on a deck cart.
* **Scene 2 Freeze-Frame (`scene_nm_cic_freeze.webp`, 1376×768):** Left foreground: CPO Ray Delgado in naval khakis & headset in the darkened USS Princeton Aegis CIC with chest tape `DELGADO` standing before a glowing blue-green `SPY-1B` wall plot reading `80,000 FT` and `CAP POINT`. Right foreground: dual infrared ATFLIR analysis monitors displaying the rotating `GIMBAL` silhouette and cold `GO FAST` ocean-skimming crosshair frame.
* **Scene 3 Freeze-Frame (`scene_nm_ready_room_freeze.webp`, 1376×768):** Left side: plainclothes liaison Victor Sloane in dark overcoat holding a stamped briefing board reading `PARALLAX GLARE` with lapel badge `SLOANE`. Center foreground: open rugged Pelican transit case packed with pulled `SPY-1 BRICKS` hard drives and a crimson `WIPED` custody slip. Right side: shipboard CEC encrypted data relay rack with amber/teal patch cables beside a bulkhead hatch.
