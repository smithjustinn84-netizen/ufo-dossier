# UFO Dossier: notes for agents

- UI work: check changes with Compose previews before reaching for an emulator. Shared preview
  states are in `composeApp/src/commonMain/kotlin/com/ufo/dossier/core/ui/preview/PreviewFixtures.kt`;
  how to list and render previews with the `android` CLI is in `docs/previews.md`.
  Render through `"?:androidApp" --all`; `:composeApp` alone is rejected by the CLI.
- Tests and screenshot references: `docs/testing.md`. commonTest also runs on the JVM: `./gradlew :composeApp:jvmTest`.
- Desktop (macOS/Windows/Linux): `./gradlew :desktopApp:run`; package with `:desktopApp:packageDmg` (or `packageMsi`/`packageDeb`).
  Desktop actuals live in `composeApp/src/jvmMain` (Skia shaders, software audio mixer, Opus decoder);
  audio is read from `androidMain/res/raw` on the classpath, so don't duplicate it into composeResources.
- Lint: run `./gradlew lintAll` (detekt + ktlint + Compose rules + Android Lint) before finishing a change;
  `./gradlew detekt -PdetektAutoCorrect=true` fixes formatting. Details in `docs/linting.md`.
- Game design and content: `docs/GAME_DESIGN_DOCUMENT.md`, assets in `docs/ASSETS.md`.
