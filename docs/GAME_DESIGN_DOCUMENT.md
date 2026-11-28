# Game Design Document: *UFO Dossier* (v4.0 — Freeze-Frame Deduction Edition)

> **Title:** *UFO Dossier* (Android app label: *UAP Field Terminal*)  
> **Genre:** Offline Freeze-Frame Conspiracy Mystery & Fill-in-the-Blank Deduction  
> **Core Inspirations:** *The Case of the Golden Idol*, *Return of the Obra Dinn*  
> **Platform & Stack:** Kotlin Multiplatform (`composeApp` shared engine & UI, `androidApp` launcher), Compose Multiplatform (`Canvas` + touch drag-and-drop), Koin DI, Room KMP (`DossierDatabase`) with bundled SQLite, 100% offline deterministic architecture.

---

## 1. High Concept & Design Philosophy

*UFO Dossier* places the player at a 1990s declassified UAP field terminal tasked with reconstructing suppressed aerospace incidents. Every case strips away timers, turn limits, action points, random draws, and fail states so **pure detective reasoning** takes center stage.

Players freely flip between **1 · EXPLORE** (inspecting freeze-frame scene tableaux, scanning physical exhibits, and extracting vocabulary) and **2 · DEDUCE** (slotting collected words into redacted intelligence reports), preserving their active scene, selected hotspot, and active panel across every mode switch.

---

## 2. Core Loop: Explore ↔ Deduce

```mermaid
flowchart LR
    E["1 · EXPLORE SCENES<br/>Inspect 3 Freeze-Frame Tableaux<br/>Loupe Zoom • Tap In-Scene Marks<br/>Run Integrated Lab Scans"] --> W["WORD BANK EXTRACTION<br/>Collect Highlighted Terms<br/>(WHO • ACT • DATA)<br/>Includes Cover-Story Red Herrings"]
    W --> D["2 · DEDUCE DOSSIER<br/>Tap-to-Slot or Drag-and-Drop<br/>into 3 Redacted Panels<br/>(Identities • Forensic Log • Incident)"]
    D --> F["TWO OR FEWER VERIFICATION<br/>0 Errors: DECLASSIFIED ✓<br/>1–2 Errors: CLOSE (Unpinpointed)<br/>3+ Errors: REJECTED"]
    F -->|"Cross-check clues"| E
```

---

## 3. The Four Gameplay Pillars

### 3.1 Freeze-Frame Scene Exploration & Optical Loupe
Each case spans **3 static event tableaux** representing distinct moments or locations in the incident timeline. Every scene is overlaid with interactive reticle pins across **5 hotspot kinds**:

| Kind | Badge | Short Code | Role |
| :--- | :--- | :--- | :--- |
| `SPEECH` | `SPEECH BUBBLE` | `TALK` | Witness radio traffic, dialogue, and hostile cover stories |
| `POCKET` | `POCKET / GEAR` | `ITEM` | Briefcases, flight bags, personal effects, and badges |
| `NOTE` | `DOCUMENT / NOTE` | `NOTE` | Clipboards, telex memos, and redacted directives |
| `FORENSIC` | `FORENSIC SCAN` | `SCAN` | Physical exhibits that require a Lab Bench instrument scan before unlocking findings |
| `VISUAL` | `VISUAL CLUE` | `LOOK` | Environmental details observed directly in the staged freeze-frame artwork |

* **Optical Loupe Zoom:** Selecting any pin smoothly zooms the scene viewport (`1.9×`–`2.6×` per hotspot) onto the subject so small details in the artwork are legible on mobile screens.
* **In-Scene `SceneWordMark` Collection:** Staged freeze-frame illustrations contain physically lettered details (name tapes, tail numbers, timestamps, dosimeter readouts, chalkboards). Players can tap these regions directly on the zoomed image to pull terms straight into the Word Bank, in addition to tapping the underlined terms inside the clue card text. There is no collect-all and no chip list: the card only shows a `TERMS FOUND n/m` tally (and how many are lettered in the scene), so players have to read each clue to find its words.
* **Self-Directed Search:** Clue cards do not route players to the next unfinished hotspot. Once every clue is complete, the card offers `ALL CLUES FOUND — START DEDUCING ›`; until then the `NOTES` clue checklist is the opt-in way to see what is left.

### 3.2 Integrated Lab Bench Forensic Instruments
Forensic (`SCAN`) hotspots launch tactile **Compose `Canvas` + AGSL shader** mini-games directly inside the investigation flow (`LabBenchPuzzleDialog`), spanning **7 distinct instruments** across Tier I (Field Lab) and Tier II (Classified) difficulty with zero duplicate instrument types inside any single case. Completing a scan unlocks the hotspot's `scannedText` readout and its gated vocabulary:

| Instrument | Enum | Interaction & Challenge |
| :--- | :--- | :--- |
| **Harmonic Oscilloscope** | `OSCILLOSCOPE` | Match **Frequency**, **Gain**, and **Harmonic Phase** against active RF signal drift and hold lock until the signal capacitor charges. |
| **Multi-Band UV Assay** | `UV_SCANNER` | Switch UV wavelength bands (`254nm`/`312nm`/`365nm`), center the narrow AGSL UV lens on high-SNR (`>70%`) isotope peaks, and capture them while avoiding contaminant decoys. |
| **Crypto Rotor Lock** | `CIPHER_TUMBLER` | Deduce the 4-rotor key from intel constraints and **Mastermind Exact/Shift** audit logs before hitting the security lockout limit. |
| **Optical Gate Scrubber** | `FRAME_SCRUBBER` | Scrub 24–30 film/radiograph frames past decoy **ghost peaks**, balance **Focal Plane** and **Contrast** against thermal drift, and hold optical lock. |
| **Isotope Mass Spectrometer** | `SPECTROMETER` | Balance **5 coupled emitter coils** (including negative-crosstalk Phase Inverters on Tier II) so all 5 spectral channels hit their exact amber calibration gates. |
| **PPI Radar Triangulator** | `RADAR_TRIANGULATOR` | Compare station range telemetry against fading sweep blips and converge **3 perimeter bearing rays** onto the true UAP target (with 2-stage 90° egress vector tracking on Tier II). |
| **Crypto Signal Patchbay** | `SIGNAL_PATCHBAY` | Rotate PCB conduit tiles on a `4×4` or `5×5` switchboard to route dual **Amber** and **Teal** buses through every mandatory relay checkpoint using insulated bridges without triggering a bus short. |

### 3.3 Categorized Word Bank & Red Herrings
Extracted terms populate a categorized Word Bank:
* **`WHO`** (`WordCategory.PERSON`) — Witnesses, officers, directors, and operatives.
* **`ACT`** (`WordCategory.ACTION`) — Key verbs distinguishing testimony from cover-up (`SURVEYED`, `FABRICATED`, `IMPOUNDED`, `PLANTED`, etc.).
* **`DATA`** (`WordCategory.DETAIL`) — Timestamps, craft profiles, telemetry readings, program codenames, and plausible cover-story red herrings (`AURORA DRONE`, `WEATHER BALLOON`, `JP-7 JET FUEL`, `ORFORD LIGHTHOUSE`, `SOVIET PAYLOAD`, `SEASONAL ANTHRAX`).

Red herrings are collected alongside genuine facts from hostile witnesses and forged memos; only cross-referencing physical scans against testimony separates truth from disinformation. Every category a case asks for offers at least two decoys beyond its answers (bystanders who were present but did not act, cover-story verbs, forged timestamps), so no blank can be filled by elimination alone (`CuratedScenarioEngineTest`).

### 3.4 Fill-in-the-Blank Deduction & "Two or Fewer" Verification
Each case has **3 Redacted Dossier Panels**:
1. **Personnel Identities (`IDENTITIES`)** — Portrait-backed identity cards pairing faces with names and roles.
2. **Forensic Log (`FORENSIC LOG`)** — Structured physical and sensor findings.
3. **Declassified Incident Report (`INCIDENT`)** — Chronological reconstruction of what happened and who concealed it.

* **Dual Input Ergonomics (Docked Word Bank):** The Word Bank stays docked on screen in `DEDUCE` mode with category filters (`ALL`, `WHO`, `ACT`, `DATA`). Players can fill `[ _____ ]` blanks via:
  * **Tap-to-Slot with Auto-Advance:** Tap a word chip to fill the active blank and automatically advance the cursor to the next empty slot.
  * **Long-Press Drag-and-Drop:** Drag a word chip directly onto any visible blank in the scrollable dossier viewport.
* **Partial Locks (Obra Dinn-style):** When a `CLOSE` or `REJECTED` verification has at least two groups (identity cards or prose lines) entirely right, those groups lock green with a ✓ and can no longer be edited. One correct group alone is never confirmed, so a single line cannot be brute-forced.
* **"Two or Fewer" Verification Feedback:** Submitting a completely filled panel evaluates `countPanelMistakes` deterministically:
  * **`DECLASSIFIED ✓` (`SOLVED`)** — `0` mistakes. Permanently locks the panel with a rubber-stamp badge and reveals its `solvedSummary`.
  * **`CLOSE — 2 OR FEWER MISTAKES` (`CLOSE_TWO_OR_FEWER`)** — `1–2` mistakes. Confirms the player is nearly right without pinpointing which blanks are wrong.
  * **`REJECTED — 3+ MISTAKES` (`WRONG_THREE_PLUS`)** — `3+` mistakes.
  * Editing any blank clears stale `CLOSE` / `REJECTED` banners until the player submits again.
* **Zero Lockouts & Case Ranking:** Solving all 3 panels automatically declassifies the case and awards a clean rank based on total panel verifications across the case:
  * **`S-RANK` (`MASTER INVESTIGATOR`)** — `≤ 4` verifications
  * **`A-RANK` (`SENIOR ANALYST`)** — `5–7` verifications
  * **`B-RANK` (`FIELD AGENT`)** — `8+` verifications

---

## 4. Visual Direction, Audio & Tactile Feedback

### 4.1 Aesthetic & Consistent State Color Grammar
The UI blends a **1990s matte-charcoal CRT field terminal** (`#121413` / `#1B1F1D`) with **aged manila dossier sheets** (`#E8DFCA`) and subtle CRT scanlines, status LEDs, and rubber ink stamps (`TerminalJuice.kt`).

To keep state readable at a glance, status colors and Word Bank category colors are strictly separated (`FieldTerminalColors.kt`):
* **Amber (`#FFB300` `AmberPhosphor`)** — Currently selected/active element (mode tab, scene tab, panel tab, active blank slot) and `CLOSE` caution state.
* **Green (`#4ADE80` `NominalPhosphor` / `#1B5E20` `SolvedInk`)** — Completed clues, solved/declassified panels, and closed cases.
* **Teal (`#5EEAD4` `SkepticalTeal`)** — Forensic scan required or scan telemetry action.
* **Crimson (`#D9463E` `RedactedCrimson`)** — Rejected verification (`3+` mistakes) and classified redaction stamps.
* **Word Bank Categories** — `WHO` (`#D8B4FE` lavender), `ACT` (`#7DD3FC` sky blue), `DATA` (`#E8DFCA` aged manila).

### 4.2 Streaming Dispatch, Field Notes & Case Archive
* **Top Bar:** Compact header with `‹ FILES` (return to Case Archive), case title/code/rank, `SFX ON/OFF`, and `NOTES`.
* **Field Dispatch Banner:** Teletype-streamed status readout with color-coded outcome tags (`EXPLORE`, `SCAN`, `WORD BANK`, `DECLASSIFIED`, `CLOSE`, `REJECTED`).
* **Field Log Bottom Sheet (`NOTES`):** Displays clue checklist with one-tap jump straight back to any hotspot, chronological turn history, and case reset controls.
* **Case Archive (`CaseArchiveScreen`):** Lists all 5 anthology cases with progress, declassification status, and earned rank badges, persisted locally via Room.

### 4.3 Audio & Semantic Haptics
* **Procedural Score (`scripts/synthesize_music.py`):** Two seamless-looping stereo Ogg/Opus tracks played by `Media3AmbientAudioEngine`. `mus_title_theme` (64 s, D minor pads, FM bell motif, muted sequencer arpeggio) plays on the splash, title, and Case Archive screens; `mus_investigation` (96 s, slow D drone, sparse bells, faint evidence-room clock) plays inside a case. Changing screens crossfades over 1.8 s, and a faded-out track resumes where it left off. Both carry the CRT/bunker room tone.
* **12 Procedural SFX (`scripts/synthesize_sfx.py`):** 16-bit PCM, 44.1 kHz stereo `.wav` effects placed in a shared synthetic room and routed through `TerminalAudioRouter` to Android `SoundPool` (`AndroidSoundPoolEngine`), covering UI clicks, teletype ticks, word extraction, artifact inspection, Geiger bursts on radioactive exhibits, radar pings, lab-instrument locks, near misses (`CLOSE`), anomaly alerts (lab errors), credibility drops (`REJECTED`), redaction reveals (`SOLVED`), and case closure stamps. Taps, ticks, and pickups play with slight random pitch variation.
* **4 Semantic Haptic Cues (`TerminalHapticCue`):** `DIRECTIVE_TAP` (`VirtualKey`), `SPECIMEN_INSPECT` (`TextHandleMove`), `CONFIRM_DECLASSIFIED` (`Confirm`), and `WARNING_ALERT` (`Reject`).

---

## 5. Curated 5-Case Anthology

All 41 registered visual assets in `DossierAssetRegistry` are actively used across the 5 curated cases (enforced by automated tests).

| Case | Code | Date & Location | Scenes (3) | Hotspots | Lab Scans | Word Pool | Blanks |
| :--- | :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| **01. Incident 1994: Hangar 18** | `94-H18` | 1994-07-19 · Nevada Test Range | Arroyo Seco Crash Ring · Hangar 18 Tarmac · Sub-Level 3 Command Bunker | 13 | 5 | 23 | 17 |
| **02. Incident 1980: Rendlesham Corridor** | `80-RC2` | 1980-12-27 · Suffolk Pine Corridor, UK | RAF Woodbridge Forest Clearing · East Gate Whitehall Checkpoint · Bentwaters Nuclear Radar Bunker | 8 | 4 | 21 | 15 |
| **03. Incident 1991: High Plains Mesa** | `91-DM4` | 1991-10-14 · Archuleta Mesa, NM | Boone Ranch North Pasture · Chama Motel Press War Room · Sandia Annex Hangar 9 | 10 | 5 | 21 | 15 |
| **04. Incident 1967: Point Pleasant** | `67-PP4` | 1967-12-15 · Mason County TNT Area, WV | TNT Area Munitions Igloo 4 · Silver Bridge North Tower · Point Pleasant Register Newsroom | 10 | 5 | 23 | 17 |
| **05. Incident 2004: Nimitz Strike Group** | `04-CSG11` | 2004-11-14 · SOCAL OPAREA / USS Nimitz CVN-68 | USS Nimitz Flight Deck Catapult 2 · USS Princeton Aegis CIC · USS Nimitz Intel Ready Room | 10 | 5 | 24 | 18 |

### Case Briefs
1. **Case 01 — *Incident 1994: Hangar 18* (`94-H18`):** At 02:11Z an unidentified craft dropped beside Groom Lake and the perimeter was sealed by dawn. Inspect the Arroyo Seco crash ring, Hangar 18 tarmac, and Sub-Level 3 bunker to test the official cover story against soil, radar, and encrypted disk evidence.
2. **Case 02 — *Incident 1980: Rendlesham Corridor* (`80-RC2`):** An obsidian delta descended into Rendlesham Forest beside NATO nuclear storage bunkers, triggering an immediate US–UK communications blackout. Cross-check RAF pilot testimony, 16mm gun-camera film, dosimeter logs, and Whitehall cables.
3. **Case 03 — *Incident 1991: High Plains Mesa* (`91-DM4`):** Six tagged cattle were found beneath a silent blue beam on Boone Ranch while locals arrived at Chama Clinic with scarless micro-implants. Separate forged agricultural cover memos from RF telemetry and X-ray evidence across the pasture, motel war room, and Hangar 9.
4. **Case 04 — *Incident 1967: Point Pleasant* (`67-PP4`):** For thirteen months a seven-foot winged, crimson-eyed entity haunted the abandoned WWII TNT bunkers north of Point Pleasant before vanishing the night the Silver Bridge buckled into the Ohio River. Cross-check Deputy Calloway's Route 62 pursuit, phosphor chitin assays, 19 Hz bridge strain gauges, Eyebar 330 radiographs, and federal confiscation slips to separate wildlife cover stories from Project Silverwing.
5. **Case 05 — *Incident 2004: Nimitz Strike Group* (`04-CSG11`):** Off the Southern California coast, USS Princeton's Aegis SPY-1B radar tracked objects dropping from 80,000 feet before VFA-41 Super Hornets from USS Nimitz engaged a 40-foot white Tic Tac over churning whitewater. Cross-check pilot testimony, ATFLIR Gimbal & Go Fast infrared reels, APG-73 radar jamming logs, and wiped Aegis data bricks to trace the tapes into the Pentagon's AATIP vault.

---

## 6. Architecture & Automated Quality Invariants

* **Deterministic State Engine:** `CaseReducer` is a pure function `(CaseScenario, CaseState, CaseEvent) -> ReductionResult` handling `SceneSelected`, `HotspotInspected`, `HotspotScanCompleted`, `WordsExtracted`, `BlankWordAssigned`, and `PanelSubmitted`.
* **Local Persistence:** `DossierDatabase` (Room KMP v2, bundled SQLite) stores serialized `CaseState` (`schemaVersion = 4`, auto-resetting incompatible legacy saves cleanly), `CaseTruthEntity`, and `TurnHistoryEntity`.
* **Content & Asset Integrity (`CuratedScenarioEngineTest`):** Automated tests verify that every scenario has 3 scenes and 3 panels, all hotspot coordinates and `SceneWordMark` bounds stay within `[0, 1]`, cipher rotor wheels stay `≤ 7` characters, every word in `wordPool` is extractable, every panel blank maps to valid words, every registered bundled asset is referenced, and all 5 cases deterministically achieve `S-RANK` on a clean 3-submission solve.
