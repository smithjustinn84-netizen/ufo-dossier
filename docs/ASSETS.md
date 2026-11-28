# Asset Inventory & Production Guide

This document tracks all bundled visual, audio, launcher, and UI assets in *UFO Dossier* (v4.0 — Freeze-Frame Deduction Edition), along with optional polish and expansion assets.

---

## 1. Currently Bundled Assets

### 1.1 Visual Assets (`core/ui/src/commonMain/composeResources/drawable/`)
34 WebP illustrations are registered in [`DossierAssetRegistry.kt`](../core/ui/src/commonMain/kotlin/com/ufo/dossier/core/assets/DossierAssetRegistry.kt) and validated by [`ScenarioAssetIntegrityTest.kt`](../core/ui/src/commonTest/kotlin/com/ufo/dossier/core/assets/ScenarioAssetIntegrityTest.kt) (which asserts that every registered asset is used across the curated 4-case anthology):

* **Staged Freeze-Frame Tableaux (9 WebP — Cases 01–03):**
  * `scene_arroyo_freeze_frame.webp` *(Case 01 Scene 1 — Arroyo Seco Crash Ring)*
  * `scene_h18_tarmac_freeze.webp` *(Case 01 Scene 2 — Hangar 18 Tarmac; includes `SceneWordMark`s)*
  * `scene_h18_bunker_freeze.webp` *(Case 01 Scene 3 — Sub-Level 3 Command Bunker; includes `SceneWordMark`s)*
  * `scene_rc_forest_freeze.webp` *(Case 02 Scene 1 — RAF Woodbridge Forest Clearing; includes `SceneWordMark`s)*
  * `scene_rc_east_gate_freeze.webp` *(Case 02 Scene 2 — East Gate Whitehall Checkpoint; includes `SceneWordMark`s)*
  * `scene_rc_bunker_freeze.webp` *(Case 02 Scene 3 — Bentwaters Nuclear Radar Bunker; includes `SceneWordMark`s)*
  * `scene_dm_pasture_freeze.webp` *(Case 03 Scene 1 — Boone Ranch North Pasture; includes `SceneWordMark`s)*
  * `scene_dm_motel_freeze.webp` *(Case 03 Scene 2 — Chama Motel Press War Room; includes `SceneWordMark`s)*
  * `scene_dm_hangar9_freeze.webp` *(Case 03 Scene 3 — Sandia Annex Hangar 9; includes `SceneWordMark`s)*
* **Archive Covers & Case 04 Establishing Tableaux (5 registered WebP):**
  * `scene_crash_perimeter.webp` *(Case 03 archive cover)*
  * `scene_desert_hangar.webp` *(Case 01 archive cover)*
  * `scene_forest_clearing.webp` *(Case 02 archive cover & Case 04 Scene 1 — TNT Area North Clearing)*
  * `scene_motel_war_room.webp` *(Case 04 archive cover & Case 04 Scene 3 — Point Pleasant Investigator's War Room)*
  * `scene_radar_bunker.webp` *(Case 04 Scene 2 — Ohio Valley Telemetry Bunker)*
* **Witness & Operative Portraits (10 WebP):**
  * `portrait_aerospace_engineer.webp`
  * `portrait_fighter_pilot.webp`
  * `portrait_local_journalist.webp`
  * `portrait_man_in_black.webp`
  * `portrait_mi6_liaison.webp`
  * `portrait_project_director.webp`
  * `portrait_radar_operator.webp`
  * `portrait_rancher.webp`
  * `portrait_sheriff.webp`
  * `portrait_whistleblower.webp`
* **Forensic Evidence Artifacts (10 WebP):**
  * `artifact_burn_ring_soil.webp`
  * `artifact_cattle_tag.webp`
  * `artifact_encrypted_floppy.webp`
  * `artifact_flight_manifest.webp`
  * `artifact_geiger_spike.webp`
  * `artifact_gun_camera_still.webp`
  * `artifact_implant_xray.webp`
  * `artifact_metamaterial_shard.webp`
  * `artifact_radar_tape.webp`
  * `artifact_redacted_memo.webp`

### 1.2 Audio Assets (`core/audio/src/androidMain/res/raw/`)
12 procedurally synthesized 16-bit PCM, 44.1 kHz stereo `.wav` files normalized to -3 dBFS via [`scripts/synthesize_sfx.py`](../scripts/synthesize_sfx.py) and wired through [`TerminalAudioRouter.kt`](../core/audio/src/commonMain/kotlin/com/ufo/dossier/core/audio/TerminalAudioRouter.kt) and [`AndroidSoundPoolEngine.kt`](../core/audio/src/androidMain/kotlin/com/ufo/dossier/core/audio/AndroidSoundPoolEngine.kt):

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

2 procedurally composed, seamless-looping 48 kHz stereo Ogg/Opus score tracks via [`scripts/synthesize_music.py`](../scripts/synthesize_music.py), played by [`Media3AmbientAudioEngine.kt`](../core/audio/src/androidMain/kotlin/com/ufo/dossier/core/audio/Media3AmbientAudioEngine.kt) and crossfaded by `TerminalAmbientScene`:

* `mus_title_theme.ogg` — 64 s title / Case Archive theme (`TerminalAmbientScene.TITLE`)
* `mus_investigation.ogg` — 96 s in-case underscore (`TerminalAmbientScene.INVESTIGATION`)

### 1.3 App Packaging & Procedural UI Graphics
* **Adaptive Android Launcher Icons (`androidApp/src/main/res/`):** Bundled `ic_launcher` and `ic_launcher_round` across `mipmap-mdpi` through `mipmap-xxxhdpi`, plus `mipmap-anydpi-v26` adaptive XMLs (`ic_launcher_foreground.xml`, `ic_launcher_background.xml`, `ic_launcher_monochrome.xml`) wired in [`AndroidManifest.xml`](../androidApp/src/main/AndroidManifest.xml).
* **Compose `Canvas` Forensic Instruments ([`LabBenchPuzzleDialog.kt`](../feature/terminal/src/commonMain/kotlin/com/ufo/dossier/feature/terminal/components/LabBenchPuzzleDialog.kt)):** All 4 lab tools (*Oscilloscope Tuner*, *UV / Isotope Scanner*, *Cipher Tumbler*, *16mm / X-Ray Scrubber*) are rendered procedurally in Compose `Canvas` layered over the existing `artifact_*.webp` images.
* **Tactile Terminal Components ([`TerminalJuice.kt`](../core/designsystem/src/commonMain/kotlin/com/ufo/dossier/core/designsystem/components/TerminalJuice.kt)):** Procedural CRT scanline overlay, breathing phosphor status LEDs, expanding radar pin pulses, and animated rubber-stamp badges.

---

## 2. Optional Polish & Expansion Assets

| Asset | Current State | How to Create / Wire | Target Location |
| :--- | :--- | :--- | :--- |
| **Staged Freeze-Frames for Case 03 Scenes 2 & 3** | Case 03 Scene 2 (`scene_motel_war_room`) and Scene 3 (`scene_desert_hangar`) currently use establishing art without in-scene `SceneWordMark` lettering. | Illustrate staged 16:9 freeze-frames with legible in-scene props, convert to `.webp`, register in `DossierAssetRegistry.kt`, and add `SceneWordMark` coordinates in `HighPlainsMesaScenario.kt`. | `core/ui/src/commonMain/composeResources/drawable/` |
| **Custom Monospace / Typewriter Font** | [`FieldTerminalTypography.kt`](../core/designsystem/src/commonMain/kotlin/com/ufo/dossier/core/designsystem/theme/FieldTerminalTypography.kt) uses system `FontFamily.Monospace`. | Add a permissively licensed `.ttf` (e.g., *IBM Plex Mono* or *JetBrains Mono* for CRT telemetry, *Special Elite* for dossier stamps) and load via `Font(Res.font.*)`. | `core/ui/src/commonMain/composeResources/font/` |
| **Per-Case Score Variations** | All 3 cases share `mus_investigation.ogg`. | Add a `compose_*` function to [`scripts/synthesize_music.py`](../scripts/synthesize_music.py), a `TerminalAmbientScene` entry, and its `rawRes` mapping in `Media3AmbientAudioEngine.kt`. | `core/audio/src/androidMain/res/raw/` |
| **Custom Art Upgrade for Case 04 (Point Pleasant)** | Case 04 (*Incident 1967: Point Pleasant*) is currently powered by bundled scenes (`scene_forest_clearing`, `scene_radar_bunker`, `scene_motel_war_room`), portraits, and artifacts. | Generate matching vintage ink-and-manila `.webp` art using the prompts below (`1376x768` freeze-frames with diegetic lettering, `1024x576` cover, `512x512` portraits/artifacts), register in `DossierAssetRegistry.kt`, re-measure `ClueOutline` / `SceneWordMark` bounds in `PointPleasantScenario.kt`, and run `CuratedScenarioEngineTest` and `ScenarioAssetIntegrityTest`. | `core/ui/src/commonMain/composeResources/drawable/` |

### 2.1 Case 04 (*Incident 1967: Point Pleasant*) Custom Art Prompts

**Shared Style Anchor (apply to all prompts):**
> Vintage noir ink-and-wash graphic novel illustration printed on aged warm manila/parchment paper, framed by a clean thin black ink rectangular border with a narrow aged cream paper margin around all four sides. Bold black ink contours, fine crosshatching, stippling, muted charcoal, warm dark olive, and sepia wash palette with only tiny restrained muted crimson accents. No speech bubbles, no UI chrome, no watermarks.

* **Archive Cover (`scene_point_pleasant_cover.webp`, 1024×576):** Nocturnal wide shot of the 1967 Silver Bridge steel eyebar suspension bridge spanning the fog-shrouded Ohio River in West Virginia; dark pines and a domed concrete WWII munitions igloo on the far bank; a towering 7-foot winged humanoid silhouette (Mothman) with two tiny faintly glowing crimson eyes perched high atop the central bridge tower.
* **Scene 1 Freeze-Frame (`scene_pp_tnt_freeze.webp`, 1376×768):** Left foreground: Deputy Ray Calloway by his cruiser door with crisp uniform badge `CALLOWAY` and dash clock `22:40Z`. Upper center-right: concrete WWII munitions dome stenciled `TNT IGLOO 4` with the 7-foot winged crimson-eyed figure perched above. Lower center: open rusted bunker blast vent dusted with iridescent scales beside an evidence swab. Lower right: vintage 1960s portable valley radar unit on a concrete post.
* **Scene 2 Freeze-Frame (`scene_pp_bridge_freeze.webp`, 1376×768):** Left foreground: bridge engineer Maeve Thornton in a safety hard hat stenciled `THORNTON` on a riveted steel suspension catwalk. Center: steel bridge truss disappearing into fog with a brass drum seismograph clamped to the railing showing a violent frequency spike. Right side: riveted gusset plate stenciled `EYEBAR 330` beside an open inspection case holding a backlit steel eyebar X-ray radiograph.
* **Scene 3 Freeze-Frame (`scene_pp_newsroom_freeze.webp`, 1376×768):** Left side: Agent Arthur Cole in a dark trench coat and fedora with lapel ID `AGENT COLE` standing before a corkboard pinning a bold wildlife bulletin reading `SANDHILL CRANE`. Center foreground: open black briefcase stuffed with sketches and a crimson-stamped slip reading `CONFISCATED`. Right side: heavy olive-steel federal cipher courier case with four brass rotor wheels beside a teletype machine.
* **Portraits (`512x512`):** `portrait_deputy_calloway.webp` (weathered 1960s WV deputy in campaign hat), `portrait_bridge_inspector.webp` (1960s female structural engineer in hard hat & wool coat), `portrait_federal_agent.webp` (gaunt impassive 1960s Man in Black in fedora and narrow glasses).
* **Forensic Artifacts (`512x512`):** `artifact_phosphor_scales.webp` (steel lab tray, glass slide dusted with iridescent chitin scales & tweezers), `artifact_river_radar.webp` (polar radar plotting acetate over Ohio River chart), `artifact_bridge_seismograph.webp` (gridded seismograph drum strip showing 19 Hz spike), `artifact_eyebar_fracture.webp` (backlit industrial X-ray of hairline fracture inside steel eyebar pin joint), `artifact_silverwing_cipher.webp` (olive-steel federal courier box with four brass rotor dials).
