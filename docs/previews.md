# Compose previews

Previews are the fastest way to see a UI change: no emulator, no save file, no playing through a
case. They live next to the code in each feature/core module's `src/` and use shared, deterministic game
states, so a developer in Android Studio and an agent on the command line see the same pixels.

## Where they are

| File | What it shows |
|---|---|
| `core/designsystem/DesignSystemPreviews.kt` | Colour tokens, type scale, `TerminalChip` variants + status LEDs, every `Terminal*Icon`, `RubberStampBadge` |
| `feature/archive/components/CaseArchiveCardPreviews.kt` | Archive card: new / in progress / declassified |
| `feature/archive/CaseArchiveStatePreviews.kt` | Archive screen with one case of each status (phone + tablet) |
| `feature/terminal/components/TerminalComponentPreviews.kt` | Top + bottom bars, EXPLORE panel (each case, plus a finished clue), DEDUCE panel (empty → part filled → close → partly confirmed → wrong → solved → closed), one lab bench per instrument, notes sheet, intro dialog per case |
| `feature/terminal/FieldTerminalStatePreviews.kt` | Whole terminal screen across progression, tablet layout, all five cases |
| Screen files (`UfoStartScreen.kt`, `UfoSplashScreen.kt`, `SettingsScreen.kt`, `CaseArchiveScreen.kt`, `FieldTerminalScreen.kt`, dialog files) | The original previews. Four of them backed the (now parked) screenshot tests; see `docs/testing.md`. |

Paths are relative to `<module>/src/com/ufo/dossier/`: `core/designsystem/...` is in
`:core:designsystem`, `feature/<name>/...` in `:feature:<name>`.

## Fixtures: `core/ui/preview/PreviewFixtures.kt` (`:core:ui`)

Build preview state from `PreviewFixtures`, not from hand-written `CaseState.copy(...)`. Every
builder derives its state from the real curated scenario, so it is one the game can reach (the
word bank only holds words from inspected clues, solved panels hold their expected words).

| Builder | State |
|---|---|
| `fresh(scenario)` | Case just opened, intro read |
| `midInvestigation(scenario, inspectedCount, scanLocked)` | First N clues examined and their words collected |
| `inspectedHotspot(scenario, scanLocked) { predicate }` | The first matching clue inspected and its scene on screen; select its id to show its inspection card |
| `readyToDeduce(scenario)` | Every clue examined and scanned, every word collected |
| `firstPanelPartFilled(scenario)` | Half the first panel's blanks filled correctly, not checked |
| `firstPanelChecked(scenario, mistakes)` | First panel checked through the reducer: 0 = solved, 1–2 = close, 3+ = wrong; correct cards lock when two or more are right |
| `panelPartlyConfirmed(scenario)` | Forensic log checked with only its last line wrong: the other lines are confirmed and locked |
| `closed(scenario, rank)` | All panels solved, case declassified at rank S/A/B |
| `mixedArchive()` | Saved states for the archive: one in progress, one declassified, one new |
| `hotspotWithPuzzle(type)` | A hotspot whose lab bench runs the given `MiniPuzzleType` |
| `turnLogs(scenario, count)` | Timeline entries with fixed timestamps |

Scenarios: `PreviewFixtures.hangar18`, `.rendlesham`, `.highPlains`, `.pointPleasant`, `.nimitz`, or `.catalog.all`.

## Rendering from the command line (agents, CI, no IDE)

> **Not available under the Kotlin Toolchain.** The `android` CLI resolves previews through the Gradle
> project model, and the build no longer uses Gradle. The commands below are kept for when that changes.
> Meanwhile, look at previews in Android Studio, or run the desktop app (`./kotlin run -m desktopApp`).

The `android` CLI renders previews through layoutlib. Point it at `:androidApp`: the feature and core modules
are KMP libraries and the CLI rejects them ("not an Android application or library project").
`--all` includes previews from the modules `:androidApp` depends on (every feature module,
`:core:designsystem` and `:core:ui`).

```bash
android preview list "?:androidApp" --all
```

```bash
android preview render "?:androidApp" --fqn=com.ufo.dossier.feature.terminal.components.TerminalComponentPreviewsKt.DeduceClosePreview -o build/previews
```

- The FQN is `<package>.<FileName>Kt.<FunctionName>`. Pass `--fqn` several times to render a batch.
- Add `--component-tree` to also write a JSON file with bounds, semantics, modifiers and source
  locations for each node. That is the most useful output for an agent checking layout or
  accessibility without looking at the image.
- Add `--daemon` when rendering repeatedly in one session.
- The first run downloads the CLI's preview pack (a few hundred MB), which can take several minutes.
- The CLI may log `ClassNotFoundException: ...AnimateValueAsStateToolingHandle` and "Rendering failed with errors". That is the IDE animation-inspector hook missing from its renderer; the PNG is still written and correct. Check the output folder rather than the exit message.

A typical agent loop: edit a composable → render its preview(s) → read the PNG (and tree JSON) →
adjust. Prefer the most specific preview (a component, one state) over a whole screen.

## Writing a new preview

- Wrap in `FieldTerminalTheme`. Pass state and no-op lambdas; never use Koin or a ViewModel.
- One function per state, with a descriptive name (`DeduceClosePreview`, not a
  `@PreviewParameter`): a name is what `--fqn` targets, and one image per function is easier to read.
- Keep it deterministic: layoutlib captures a single frame. Use `previewSettled`, `skipTyping`,
  `startStage`, `pulsing = false`, or a `LocalInspectionMode` check to start in the settled state. Anything
  driven by a `delay` loop (for example the radar sweep) must stop under `LocalInspectionMode`, or the
  screenshot test will fail at random.
- No `.` in a `@Preview(name = ...)` (it breaks screenshot reference file names).
- Use `@FormFactorPreviews` (`core/ui/FormFactorPreviews.kt`) when layout depends on window size.
- Every preview in the table above was screenshot-tested through `androidApp/_gradle_only/screenshotTest/.../ComponentScreenshots.kt`; that suite is parked until the Kotlin Toolchain supports screenshot tests (see `docs/testing.md`).
