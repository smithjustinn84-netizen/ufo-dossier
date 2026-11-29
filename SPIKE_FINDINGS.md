# Kotlin Toolchain spike: findings (2026-11-28)

Toolchain 0.14.0 (wrapper pinned; 0.14.1 differs only by a CVE fix), Kotlin 2.3.20, CMP 1.12.2, KSP 2.3.6, all 15 modules converted.
Workspace: `../ufo-ktc-spike` (jj workspace, commit "SPIKE (do not merge)").

| Area | Result | Notes |
|---|---|---|
| Layout move | ✅ | Mechanical: `src/commonMain/kotlin`→`src/`, `androidMain`→`src@android/`, `jvmMain`→`src@jvm/`, `commonTest`→`test/`, `jvmTest`→`test@jvm/`. jj tracked all 80 png, 43 webp, 14 audio renames. |
| Convention plugins | ✅ | 3 `templates/*.module-template.yaml`; module.yaml files are 10–40 lines. |
| compileSdk 37.1 | ✅ | `compileSdk: { apiLevel: 37, minorApiLevel: 1 }` (undocumented; found in schema). |
| JVM tests | ✅ parity | 26 classes / 151 tests, same as Gradle `jvmTest`. ~67s cold. |
| Android host tests | ✅ parity | 124 tests, same as Gradle `testAndroidHostTest`. ~48s. |
| KSP + Room 2.8.5 | ✅ | Schema output identical. Needs a schema dir per platform (`schemas/` jvm, `schemas@android/`). |
| Compose resources (core:ui) | ✅ | `packageName: com.ufo.dossier.resources`, `exposedAccessors: true`. |
| Android `R` in KMP libs | ❌ → workaround | kmp/lib has no Android resource processing. Moved clips to `androidApp/res/raw`, `:core:audio` looks them up by name (`getIdentifier`, `android.resource://pkg/raw/name`), `keep.xml` for R8. Verified on emulator: launches, save intact, title music plays. |
| Audio as JVM resources | ✅ | Symlink `core/audio/resources@jvm → ../../androidApp/res/raw`; `OggOpusDecoderTest` passes; all 14 clips are inside `audio-jvm.jar` in the packaged desktop jar. |
| Debug APK | ✅ | `kotlin build -p android`. |
| Release AAB + R8 + signing | ✅ | `signing: enabled` + `androidApp/keystore.properties` (CI must write this file instead of `UFO_*` env vars). Signed release APK via `kotlin build -m androidApp -p android -v release` (18 MB, V2-signed). |
| Desktop run / jar | ✅ | `kotlin package -m desktopApp -f executable-jar` (67 MB, Spring Boot loader). |
| Desktop DMG/MSI/DEB | ⚠️ workaround | No built-in. `jpackage` (from provisioned JDK) on the executable jar produced a working DMG (launch verified). Needs a CI script per OS; add `--java-options --enable-native-access=ALL-UNNAMED`. |
| detekt + ktlint + compose-rules | ✅ via local plugin | `build-config/detekt` (≈50 lines Kotlin) registers a `detekt` check; `kotlin check detekt` green on the 13 library modules; not yet on the 2 app modules. |
| Android Lint | ❌ | No built-in; would need a plugin driving the SDK lint CLI (untested). |
| Debug-only deps (leakcanary, ui-test-manifest) | ❌ | No debug scoping; dropped. |
| Screenshot tests (69 refs) | ❌ | No equivalent. |
| Device tests (`:data` migrations, app E2E) | ❌ | `test@android` is host-only; no instrumented tests. |
| `android preview render "?:androidApp"` | ❌ | Gradle-based CLI. |
| JaCoCo coverage | ❌ | Not found. |
| Android Studio | ❓ | AS 2026.2 has the Kotlin Toolchain plugin (262.10968.245) loaded; project import not yet tried. |
| Toolchain quirks | — | Android packaging runs an embedded Gradle/AGP internally; failures surface as "Internal error, file a KTC bug". Version-alignment warnings (stdlib 2.3.21, serialization 1.11.0 bumped by toolchain). Module names are the leaf dir (`settings`, `ui`, `testing`). |

## Gradle fully removed
With build-logic, settings/build scripts, gradlew and gradle/wrapper deleted (only `gradle/libs.versions.toml` kept):
clean `kotlin build` 24s; `kotlin check` (JVM + Android host tests + detekt) green in 50s.

## Recommendation
**Conditional go**, on two constraints:
1. **Android Studio import must work** (hard gate, untested). If AS 2026.2 can't import, resolve and run the project
   through the Kotlin Toolchain plugin, it's no-go.
2. **Accept permanent losses** (until the toolchain adds them): Compose screenshot tests + CI job, `:data` Room
   migration device tests and app E2E, Android Lint, LeakCanary/debug-only deps, JaCoCo coverage, and the
   `android preview render` workflow CLAUDE.md prescribes for UI checks. Plus maintaining a jpackage script and a
   detekt plugin ourselves, and the name-based audio lookup.

If either constraint fails, stay on Gradle and re-check at the next toolchain release.
