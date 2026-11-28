# UFO Dossier: notes for agents

- Modules (packages are unchanged by module, e.g. `:feature:terminal` holds `com.ufo.dossier.feature.terminal`):
  - `:androidApp`, `:desktopApp`: launchers. `:composeApp`: app shell (navigation in `app/`, Koin graph in `di/`).
  - `:feature:{start,archive,terminal,settings}`: one screen each (screen, ViewModel, components, previews).
    Features never depend on each other: shared pieces go down into `:core:*` or `:domain`.
  - `:core:ui` (art registry + drawables, shortcuts, back handling, savers, preview fixtures),
    `:core:designsystem` (theme, terminal components, shaders), `:core:audio` (router, engines, `res/raw`),
    `:core:preferences` (DataStore), `:core:common` (clock, logging, desktop dirs).
  - `:domain` (models, reducer, puzzles, scenarios; no Compose), `:data` (Room, repository, `schemas/`).
  - `:core:testing`: shared fakes (`InMemoryCaseDao`, `FakeSoundEngine`, `awaitMatching`) for `commonTest`.
  - Convention plugins in `build-logic/` (`ufo.kmp.library`, `ufo.kmp.compose`, `ufo.kmp.feature`) hold the
    Android/JVM target, lint and test setup; a new module applies one and lists only its own dependencies.

- UI work: check changes with Compose previews before reaching for an emulator. Shared preview
  states are in `core/ui/src/commonMain/kotlin/com/ufo/dossier/core/ui/preview/PreviewFixtures.kt`;
  how to list and render previews with the `android` CLI is in `docs/previews.md`.
  Render through `"?:androidApp" --all`; KMP library modules alone are rejected by the CLI.
- Tests and screenshot references: `docs/testing.md`. commonTest also runs on the JVM: `./gradlew jvmTest`.
- Desktop (macOS/Windows/Linux): `./gradlew :desktopApp:run`; package with `:desktopApp:packageDmg` (or `packageMsi`/`packageDeb`).
  Desktop actuals live in each module's `src/jvmMain` (Skia shaders in `:core:designsystem`, software audio
  mixer and Opus decoder in `:core:audio`); audio is read from `core/audio/src/androidMain/res/raw` on the
  classpath, so don't duplicate it into composeResources.
- Lint: run `./gradlew lintAll` (detekt + ktlint + Compose rules + Android Lint) before finishing a change;
  `./gradlew detekt -PdetektAutoCorrect=true` fixes formatting. Details in `docs/linting.md`.
- Before finishing a change: `./gradlew testAndroidHostTest lintAll` (or `/verify-change`).
- VCS is jj, colocated with git: HEAD is detached and `git status` can look clean while work exists.
  Commit with `jj describe -m "..."` then `jj new` (or `/jj-commit`), not `git commit`; check `jj st` lists
  every new file, since jj skips large ones (screenshot PNGs) with only a warning.
- CI/CD (GitHub Actions: PR checks, tag-driven releases, signing secrets): `docs/ci.md`.
- Game design and content: `docs/GAME_DESIGN_DOCUMENT.md`, assets in `docs/ASSETS.md`.
