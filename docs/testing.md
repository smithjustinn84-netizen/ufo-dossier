# Testing strategy

UFO Dossier is a Kotlin Multiplatform + Compose app whose game logic is a pure reducer over a
serializable `CaseState`, persisted as JSON in Room. Most of the risk is in that logic and in
the save format, so most of the tests sit at the bottom of the pyramid.

> **Kotlin Toolchain:** the build moved from Gradle to the Kotlin Toolchain (`./kotlin`). Only the host
> tests (section 1) run today. The device, screenshot and E2E suites (sections 2–4) have no toolchain
> equivalent yet, so their sources are parked in `data/_gradle_only/` and `androidApp/_gradle_only/` and
> nothing builds or runs them. Their Gradle commands below are kept for when they come back; see
> `SPIKE_FINDINGS.md`.

```
          journeys/*.xml        Android CLI agent journeys (manual / agent-run)
        androidApp androidTest  E2E Compose smoke tests against the real app        (parked)
     data androidDeviceTest        Real SQLite: Room DAO + schema migrations         (parked)
    androidApp screenshotTest     Layoutlib renders of each screen at several sizes (parked)
   <module> test/ (host)           Reducer, repository, ViewModels, puzzles, formatters
```

## 1. Host tests: `<module>/test`

These are fast and need no device. Run them on every change.

```bash
./kotlin test -p android                 # every module as Android host tests
./kotlin test -p jvm                     # the same tests on the JVM, plus the Compose interaction suites
./kotlin test -p jvm -m domain           # one module (module names are the leaf directory)
./kotlin check                           # both platforms plus detekt
```

| Area | Tests |
|---|---|
| Game engine (`CaseReducer`) | `CuratedScenarioEngineTest` (scenario integrity, clean S-rank solves, Wrong/Close/Solved feedback, scan gating) and `CaseReducerTest` (unknown ids, re-inspect/re-scan, extraction filtering, placement and clearing, locked panels, partial submits, S/A/B rank boundaries, closed-case guard) |
| Lab puzzles | `LabPuzzleLogicTest` |
| Persistence boundary | `RoomCaseRepositoryTest` (JSON round-trip, unknown keys, corrupt/legacy/old-schema fallback, recency ordering, reset scoping) |
| DAO fake | `InMemoryCaseDaoContractTest` (`:core:testing`) holds `InMemoryCaseDao` to the same contract as the device `CaseDaoTest` |
| ViewModels / DI | one `*ViewModelTest` per feature module (Turbine flows over the real repository + fake DAO), `CrossFeatureViewModelsTest` and `KoinModulesTest` in `:composeApp` |
| Terminal gestures | `DeductionSlotCursorTest`, `WordDragControllerTest`, `SceneZoomStateTest` (cursor/UNDO, drop targeting, pinch maths and loupe framing); UI-level versions in `test@jvm` (below) |
| Core | preferences + audio router/ambient engine (`:core:audio`), shaders, `RedactedTextFormatterTest`, `ScenarioAssetIntegrityTest` (`:core:ui`: every scenario asset key is bundled and every bundled asset is used), clue outline geometry |

### Coverage

There is no coverage report at the moment: the Gradle build collected JaCoCo coverage through AGP, and the
Kotlin Toolchain has no equivalent yet.

Conventions:
- Use fakes, not mocks: `InMemoryCaseDao` and `FakeSoundEngine` (shared from `:core:testing`, added as a test dependency), `InMemoryTerminalPreferences`, and a fake `ClockProvider`.
- Real Room/SQLite does **not** run on the host, because `sqlite-bundled` ships Android `.so` files only. SQL belongs in device tests.
- When `CaseDao` changes, update `InMemoryCaseDao`, `CaseDaoTest` and `InMemoryCaseDaoContractTest` together.

### Compose interaction tests: `feature/terminal/test@jvm`

Gesture behaviour that screenshots can't see runs headless on the desktop JVM with Compose
Multiplatform's `runDesktopComposeUiTest` (`org.jetbrains.compose.ui:ui-test` + `compose.desktop.currentOs`,
added to `:feature:terminal`'s JVM tests only).

```bash
./kotlin test -p jvm -m terminal
```

- `DeductionWorkbenchInteractionTest`: tap-to-slot with auto-advance, tap-again-to-clear, long-press
  drag onto a blank (and a miss), CLEAR/UNDO, category filter, collapsed bank re-opening.
- `FreezeFrameExplorerInteractionTest`: tap to select a clue, tap again for the loupe, collect a lettered
  word in the loupe, pinch out / `1×` reset, pinch back to full size, pan without selecting, HUD isolation.
- The panels' callbacks go through the real `CaseReducer` (`GameHarness` in `InteractionTestSupport.kt`),
  so assertions read game state. Gesture targets without unique text carry tags from `TerminalTestTags`.
- Same clock rule as the E2E tests: `mainClock.autoAdvance = false`, then step with `settle()`. A long press
  needs the clock advanced between `down` and the first move (`longPressDrag` does this).
- The holders behind these panels (`DeductionSlotCursor`, `WordDragController`, `SceneZoomState`) also have
  plain unit tests in `test/`.

## 2. Device tests: `data/_gradle_only/androidDeviceTest` (parked)

These run against real SQLite through the bundled driver on an emulator or device.

- `CaseDaoTest`: REPLACE upsert, first-write-wins `case_truth`, newest-first turn history, per-case deletes, Flow emissions.
- `DossierDatabaseMigrationTest`: `MigrationTestHelper` validates `MIGRATION_1_2` against the exported schemas in `data/schemas/`, and checks that a v1 database opens through the production builder.

**Every schema change** must bump `DATABASE_VERSION`, add a migration, commit the new `schemas/.../N.json`, and add a `migrateXToY` test.

## 3. Screenshot tests: `androidApp/_gradle_only/screenshotTest` (parked)

These use Compose Preview Screenshot Testing as an AGP test suite (`testOptions { screenshotTests.create("screenshotTest") }` in `androidApp/build.gradle.kts`, enabled by the two `android.experimental.*` flags in `gradle.properties`). They render on the host through layoutlib and need no device.

The suite lives in `:androidApp` because the KMP library DSL (`:feature:*`, `:core:*`) has no `screenshotTests`; `:androidApp` depends on those modules directly so it can call their previews. `ScreenScreenshots.kt` wraps the existing screen previews (`UfoStartScreenResumePreview`, `CaseArchivePreview`, `SettingsScreenPreview`, `Incident1994Turn0Preview`) and renders each one with:
- `@FormFactorPreviews`: Phone 412dp (compact), Foldable 673dp (medium), Phone landscape 892dp, Tablet 1280dp and Desktop 1920dp (expanded).
- `@FontScalePreview`: 400×500dp at font scale 1.5.

That gives 4 screens × 6 configurations = 24 images. The first run on a machine downloads the layoutlib engine and can take 15–20 minutes. Later runs take about 30 seconds.

Check the screens against the reference images:

```bash
./gradlew :androidApp:testDebugScreenshotTestDefaultTestSuite
```

Record or update the reference images after an intended UI change, then review the PNG diff before committing:

```bash
./gradlew :androidApp:updateDebugScreenshotTestDefaultTestSuite
```

- **Reference images** are in `androidApp/_gradle_only/screenshotTestDefaultDebug/reference/` and are committed.
- **Report**: `androidApp/build/reports/tests/testDebugScreenshotTestDefaultTestSuite/index.html`.
- **Rendered and diff images** from the last run: `androidApp/build/intermediates/debug/testDebugScreenshotTestDefaultTestSuite/results/` (`rendered/`, `diffs/`).

`ComponentScreenshots.kt` wraps the component and game-state previews from `docs/previews.md` (design-system gallery, archive cards, top/bottom bars, EXPLORE and DEDUCE panels at each stage, all seven lab benches, the notes sheet, intro dialogs and whole-terminal states for every case), each once at the size its preview declares. Their states come from `PreviewFixtures`, so a change to a fixture changes these references. To add one, write the preview in its feature or core module, make it public, and add a `@PreviewTest` wrapper there.

Rules for screenshot previews:
- Make previews deterministic. Layoutlib captures a single frame, so anything driven by a `delay` or a one-shot tween may be caught mid-way and fail at random. Use `previewSettled` (start screen) or `LocalInspectionMode` (e.g. the freeze-frame clue-outline reveal) to start in the settled state.
- Don't put a `.` in a `@Preview` name. The engine treats it as an extension, and the reference files of different tests collide.
- The suite adds `androidx.compose.animation:animation-core` at the `androidx-compose` version. `ui-tooling` 1.13 needs its tooling classes, and the version that Compose Multiplatform resolves is older. Without it, screens with `animate*AsState` fail to render.

## 4. End-to-end: `androidApp/_gradle_only/androidTest` (parked)

`AppNavigationE2ETest` drives the real app (Koin graph, Room, DataStore): title → archive, title → settings → back, and archive → case → terminal → back. Its assertions hold whatever progress the device already has.

The app runs endless animations, so Compose never goes idle on its own. These tests turn off `mainClock.autoAdvance` and step the clock by hand in `waitUntil`. Follow the same pattern in any new UI test.

## Running device and E2E tests

> **Warning:** `connected*` Gradle tasks **uninstall the app afterwards, which wipes saved progress** on that device. On a device whose data you care about, install the APKs and use `am instrument` instead.

These two commands run everything on the device and wipe the app's data afterwards:

```bash
ANDROID_SERIAL=emulator-5554 ./gradlew :data:connectedAndroidDeviceTest
```

```bash
ANDROID_SERIAL=emulator-5554 ./gradlew :androidApp:connectedDebugAndroidTest
```

To keep the app's data, install the APKs and run the instrumentation directly:

```bash
ANDROID_SERIAL=emulator-5554 ./gradlew :data:installAndroidDeviceTest :androidApp:installDebug :androidApp:installDebugAndroidTest
```

```bash
adb -s emulator-5554 shell am instrument -w com.ufo.dossier.data.test/androidx.test.runner.AndroidJUnitRunner
```

```bash
adb -s emulator-5554 shell am instrument -w com.ufo.dossier.app.test/androidx.test.runner.AndroidJUnitRunner
```

## 5. Agent journeys: `journeys/`

Journeys are plain-language XML user journeys, run by an agent with the Android CLI (`android layout`, `android screen capture`, `adb shell input`) as described by the `android-cli` skill. Reports go to `journeys/reports/`.

- `collect_word_to_bank.xml`: the core loop (archive → case → collect a word → word bank). Placing words into blanks is not covered yet.
- `settings_round_trip.xml`: open settings, toggle CRT shaders off and back on, then return.

## Known gaps / next steps

- Screen-level screenshot tests cover four screens at every form factor; component and state tests (`ComponentScreenshots.kt`) run at one size each. Not yet covered: the Hangar 18 intro, case-closed ceremony and field manual dialogs (their previews are private), the splash screen, and the nine-size height grid (400/500/1000dp) from the testing-setup skill.
- Compose UI behaviour tests cover only the DEDUCE and EXPLORE panels; none yet for other screens or the lab puzzle dialogs. No state-restoration or window-size (`DeviceConfigurationOverride`) tests.
- No coverage report, and the device, screenshot and E2E suites are parked until the Kotlin Toolchain supports them.
