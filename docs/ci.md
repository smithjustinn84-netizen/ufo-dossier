# CI/CD

GitHub Actions, in `.github/workflows/`. Action versions are bumped weekly by Dependabot
(`.github/dependabot.yml`); Gradle dependencies are not, because they are pinned on purpose.

## CI: `ci.yml`

Runs on every pull request, every push to `main`, and on demand (`workflow_dispatch`). A newer push
to a PR cancels the older run.

| Job | Runner | Runs |
|---|---|---|
| Host tests + lint | ubuntu | `./gradlew testAndroidHostTest lintAll --continue` (the same check as before finishing a change locally) |
| JVM tests + builds | ubuntu | `jvmTest`, `:desktopApp:compileKotlin`, `:androidApp:assembleDebug`; the debug APK is uploaded as the `debug-apk` artifact |
| Screenshot tests | macOS | `:androidApp:testDebugScreenshotTestDefaultTestSuite` against the committed references |
| Room device tests | ubuntu + emulator (API 34) | `:data:connectedAndroidDeviceTest`; pushes to `main` and manual runs only, not PRs |

- When a job fails, its reports are uploaded as artifacts (`check-reports`, `jvm-reports`,
  `screenshot-results` with the diff images, `device-test-reports`).
- Screenshots run on macOS because the references were recorded on a Mac, and Linux font rendering
  differs. If the runner ever produces diffs for an unchanged UI, re-record the references on the same
  kind of machine and commit them. Don't loosen the comparison threshold.
- Only `:data` runs device tests. Don't switch the job to `connectedCheck`, because the androidApp E2E
  test `openingACase…` has a known hang in `performScrollTo`.

## Releases: `release.yml`

Pushing a `v*` tag builds everything and publishes a GitHub Release:

- **Android**: a signed release APK and an AAB (`ufo-dossier-vX.Y.Z-…`).
- **Desktop**: `.dmg` on macOS, `.msi` on Windows and `.deb` on Linux. jpackage can't cross-build, so
  each installer is built on its own OS. The DMG is not signed or notarized: on first launch, right-click
  the app and choose Open.
- Release notes are generated from the commits. A tag that contains `-` (for example `v0.3.0-beta1`)
  is published as a prerelease.

The tag has to match `versionName` in `androidApp/build.gradle.kts`, or the release fails. For example,
`v0.2.0` needs `versionName = "0.2.0"`. Bump `versionName` and `versionCode` there first. Desktop
`packageVersion` in `desktopApp/build.gradle.kts` is bumped by hand, because jpackage needs MAJOR > 0.

Running the workflow by hand (Actions → Release → Run workflow) is a dry run: everything is built and
uploaded as workflow artifacts, but no release is published. Without the keystore secrets the APK is
unsigned.

### Cutting a release

The commit has to be on `origin/main` already, with CI green.

```bash
jj git fetch
jj tag set v0.2.0 -r main@origin
git push origin v0.2.0
# or, with plain git: git tag v0.2.0 origin/main && git push origin v0.2.0
```

### Signing secrets

Release signing reads `UFO_KEYSTORE_PATH`, `UFO_KEYSTORE_PASSWORD`, `UFO_KEY_ALIAS` and `UFO_KEY_PASSWORD`
from the environment (`androidApp/build.gradle.kts`). Without `UFO_KEYSTORE_PATH`, `assembleRelease`
builds an unsigned APK. In CI they come from these repository secrets (Settings → Secrets and
variables → Actions):

| Secret | Value |
|---|---|
| `ANDROID_KEYSTORE_BASE64` | the keystore, base64-encoded: `base64 -i upload.jks \| pbcopy` |
| `ANDROID_KEYSTORE_PASSWORD` | the keystore password |
| `ANDROID_KEY_ALIAS` | the key alias |
| `ANDROID_KEY_PASSWORD` | the key password |

If you don't have a keystore yet, create one. Keep it and its passwords somewhere safe outside the
repo: losing it means you can't ship updates to the same app. `*.jks` is gitignored.

```bash
keytool -genkeypair -v -keystore upload.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
```

To sign locally, export the same four `UFO_*` variables before running `./gradlew :androidApp:assembleRelease`.
