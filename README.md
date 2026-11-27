# UFO Dossier (*UAP Field Terminal*)

An offline, deterministic **freeze-frame conspiracy mystery and fill-in-the-blank deduction game** built with Kotlin Multiplatform and Jetpack Compose, inspired by *The Case of the Golden Idol* and *Return of the Obra Dinn*.

Explore 1990s UAP incident tableaux through an optical loupe, run tactile forensic lab scans, extract highlighted vocabulary (and spot cover-story red herrings), and declassify redacted intelligence dossiers using **"Two or Fewer"** verification feedback—with zero timers, zero action points, and zero fail-state lockouts.

---

## Gameplay Highlights

* **Explore ↔ Deduce Loop:** Flip seamlessly between **1 · EXPLORE** and **2 · DEDUCE** at any time without losing your active scene, hotspot, or panel.
* **Freeze-Frame Tableaux & Optical Loupe:** Inspect 3 scenes per case across 5 hotspot types (`TALK`, `ITEM`, `NOTE`, `SCAN`, `LOOK`), zoom into staged illustrations, and tap physically lettered in-scene marks (`SceneWordMark`) directly on the artwork to collect terms.
* **4 Integrated Compose `Canvas` Lab Instruments:** Unlock hidden forensic readouts with quick tactile mini-puzzles—**Oscilloscope Tuner**, **UV / Isotope Scanner**, **4-Rotor Cipher Tumbler**, and **16mm / X-Ray Scrubber**.
* **Docked Word Bank & Dual Input:** Filter collected terms (`WHO`, `ACT`, `DATA`) and fill redacted blanks via **Tap-to-Slot (with auto-advance)** or **long-press Drag-and-Drop**.
* **"Two or Fewer" Feedback & Clean Ranks:** Submitting a filled panel returns `DECLASSIFIED ✓` (`0` mistakes), `CLOSE — 2 OR FEWER MISTAKES` (`1–2` mistakes, unpinpointed), or `REJECTED` (`3+` mistakes). Closing all 3 panels awards **`S-RANK`** (`≤ 4` submissions), **`A-RANK`** (`5–7`), or **`B-RANK`** (`8+`).
* **1990s Field Terminal Polish:** Consistent status vs. category color grammar, teletype dispatch banner, a procedurally composed two-track looping score that crossfades between the title screens and active cases, 12 procedurally synthesized stereo `.wav` SFX via Android `SoundPool`, and semantic haptics.

---

## Curated 3-Case Anthology

| Case | Code | Date & Location | Focus |
| :--- | :--- | :--- | :--- |
| **01. Incident 1994: Hangar 18** | `94-H18` | 1994-07-19 · Nevada Test Range | Arroyo Seco crash ring, Hangar 18 tarmac, Sub-Level 3 bunker |
| **02. Incident 1980: Rendlesham Corridor** | `80-RC2` | 1980-12-27 · Suffolk, UK | RAF Woodbridge clearing, East Gate checkpoint, Bentwaters nuclear bunker |
| **03. Incident 1991: High Plains Mesa** | `91-DM4` | 1991-10-14 · Archuleta Mesa, NM | Boone Ranch north pasture, Chama Motel war room, Sandia Annex Hangar 9 |

---

## Tech Stack & Architecture

* **Kotlin Multiplatform + Compose Multiplatform** (`Kotlin 2.3.20`, `Compose Multiplatform 1.10.1`, `AGP 9.5.2`, `minSdk 26`, `compileSdk/targetSdk 37`)
* **Pure Deterministic Engine (`commonMain`):** Unidirectional data flow via `CaseReducer` (`(CaseScenario, CaseState, CaseEvent) -> ReductionResult`) with `kotlinx.serialization` JSON snapshots.
* **Offline Persistence:** Room KMP (`DossierDatabase` v2 with `androidx.sqlite:sqlite-bundled`) storing case state, truth records, and chronological turn logs.
* **Dependency Injection:** Koin (`CoreModule`, `DataModule`, `DomainModule`, `FeatureModule`, `PlatformModule`).
* **Audio:** Platform-abstracted `TerminalSoundEngine` + `TerminalAudioRouter` backed by `AndroidSoundPoolEngine`, plus a scene-aware `TerminalAmbientEngine` score backed by Media3 (`Media3AmbientAudioEngine`).

### Project Structure

```text
├── androidApp/                         # Android launcher module (MainActivity, Application, adaptive icons)
├── composeApp/
│   ├── schemas/                        # Exported Room database schemas (v1, v2)
│   └── src/
│       ├── commonMain/
│       │   ├── composeResources/       # 32 bundled WebP drawables (portraits, artifacts, scenes)
│       │   └── kotlin/com/ufo/dossier/
│       │       ├── app/                # Root navigation (Case Archive <-> Field Terminal)
│       │       ├── core/               # Asset registry, audio router, design system, time/back handlers
│       │       ├── data/               # Room entities, DAO, DossierDatabase, RoomCaseRepository
│       │       ├── di/                 # Koin module graph
│       │       ├── domain/             # Models, deterministic CaseReducer, 3 curated scenarios
│       │       └── feature/            # CaseArchiveScreen & FieldTerminalScreen + workbench components
│       ├── androidMain/                # SoundPool + Media3 audio, Room Android factory, raw .wav SFX and .ogg score
│       └── commonTest/                 # Scenario integrity, reducer, audio router, Koin & ViewModel tests
├── docs/
│   ├── GAME_DESIGN_DOCUMENT.md         # Full v4.0 Game Design Document
│   ├── ASSETS.md                       # Visual, audio & icon asset inventory
│   └── previews.md                     # Compose previews, fixtures, and rendering them with the android CLI
└── scripts/
    ├── synthesize_sfx.py               # Procedural 16-bit 44.1 kHz stereo WAV SFX generator
    └── synthesize_music.py             # Procedural seamless-looping score composer (Ogg/Opus)
```

---

## Getting Started

### Prerequisites
* JDK 17+
* Android Studio (with Android SDK 37 installed) or Gradle CLI

### Build & Run (Android)
```bash
# Assemble debug APK
./gradlew :androidApp:assembleDebug

# Install on a connected device or emulator
./gradlew :androidApp:installDebug
```

### Run Unit Tests
```bash
# Run shared domain, reducer, scenario integrity, audio router, Koin, and ViewModel tests
./gradlew :composeApp:testAndroidHostTest
```

### Regenerate Sound Effects & Score (Optional)
Requires [`uv`](https://docs.astral.sh/uv/) (each script declares its NumPy/SciPy dependencies inline); the score also needs `ffmpeg` with libopus:
```bash
uv run scripts/synthesize_sfx.py
```
```bash
uv run scripts/synthesize_music.py
```

---

## Documentation
* [Game Design Document (v4.0)](docs/GAME_DESIGN_DOCUMENT.md)
* [Asset Inventory & Production Guide](docs/ASSETS.md)
