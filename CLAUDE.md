# UFO Dossier: notes for agents

- Build: Kotlin Toolchain 0.14 (`./kotlin`, `project.yaml`, one `module.yaml` per module); there is no Gradle.
  Module names are the leaf directory (`terminal`, `ui`, `testing`). Source layout: `src/` (common), `src@android/`,
  `src@jvm/`, `test/` (common tests), `test@jvm/`.
- Modules (packages are unchanged by module, e.g. `:feature:terminal` holds `com.ufo.dossier.feature.terminal`):
  - `:androidApp`, `:desktopApp`: launchers. `:composeApp`: app shell (navigation in `app/`, Koin graph in `di/`).
  - `:feature:{start,archive,terminal,settings}`: one screen each (screen, ViewModel, components, previews).
    Features never depend on each other: shared pieces go down into `:core:*` or `:domain`.
  - `:core:ui` (art registry + drawables, shortcuts, back handling, savers, preview fixtures),
    `:core:designsystem` (theme, terminal components, shaders), `:core:audio` (router, engines),
    `:core:preferences` (DataStore), `:core:common` (clock, logging, desktop dirs).
  - `:domain` (models, reducer, puzzles, scenarios; no Compose), `:data` (Room, repository, `schemas/`).
  - `:core:testing`: shared fakes (`InMemoryCaseDao`, `FakeSoundEngine`, `awaitMatching`) for `test/`.
  - Module templates in `templates/` (`kmp-library`, `kmp-compose`, `kmp-feature`) hold the Android/JVM target,
    detekt and test setup; a new module applies one and lists only its own dependencies. The detekt check is a
    local plugin in `build-config/detekt`.

- UI work: shared preview states are in `core/ui/src/com/ufo/dossier/core/ui/preview/PreviewFixtures.kt`.
  The `android preview render` CLI is Gradle-only and no longer works (`docs/previews.md`); check UI changes in the
  desktop app (`./kotlin run -m desktopApp`) or Android Studio's preview pane.
- Tests: `docs/testing.md`. `./kotlin test -p jvm` runs common tests on the JVM plus the Compose interaction suites;
  `./kotlin test -p android` runs them as Android host tests. Screenshot, Room device and E2E tests have no
  toolchain equivalent yet; their sources are parked in `androidApp/_gradle_only` (`SPIKE_FINDINGS.md`).
- Desktop (macOS/Windows/Linux): `./kotlin run -m desktopApp`; build an installer with
  `scripts/package_desktop.sh dmg` (or `msi`/`deb`; needs a JDK 17+ with jpackage).
  Desktop actuals live in each module's `src@jvm` (Skia shaders in `:core:designsystem`, software audio
  mixer and Opus decoder in `:core:audio`). Audio clips live in `androidApp/res/raw` (looked up by name on Android);
  `core/audio/resources@jvm` symlinks to it for the JVM classpath, so don't duplicate them into composeResources.
- Lint: `./kotlin check` runs every test plus detekt (detekt + ktlint + Compose rules) on the library modules;
  `./kotlin check -m <module>` for one module. There is no auto-correct and no Android Lint. Details in
  `docs/linting.md`.
- Before finishing a change: `./kotlin check` (or `/verify-change`).
- VCS is jj, colocated with git: HEAD is detached and `git status` can look clean while work exists.
  Commit with `jj describe -m "..."` then `jj new` (or `/jj-commit`), not `git commit`; check `jj st` lists
  every new file, since jj skips large ones (screenshot PNGs) with only a warning.
- CI/CD (GitHub Actions: PR checks, tag-driven releases, signing secrets): `docs/ci.md`.
- Game design and content: `docs/GAME_DESIGN_DOCUMENT.md`, assets in `docs/ASSETS.md`.
