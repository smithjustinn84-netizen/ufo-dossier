# CI/CD

GitHub Actions, in `.github/workflows/`. Action versions are bumped weekly by Dependabot
(`.github/dependabot.yml`); library versions are not, because they are pinned on purpose
(`gradle/libs.versions.toml`, still the version catalog for the Kotlin Toolchain build).

Every job runs the `./kotlin` wrapper, which provisions its own JRE, the Kotlin Toolchain and the
Android SDK, so there is no `setup-java`/`setup-android` (except where jpackage needs a full JDK).
`~/.cache/JetBrains/Kotlin` is cached between runs, keyed on the wrapper and the build files.

## CI: `ci.yml`

Runs on every pull request, every push to `main`, and on demand (`workflow_dispatch`). A newer push
to a PR cancels the older run.

| Job | Runner | Runs |
|---|---|---|
| Tests + detekt | ubuntu | `./kotlin check`: JVM tests, Android host tests and detekt (the same check as before finishing a change locally) |
| Debug APK + desktop jar | ubuntu | `./kotlin build -m androidApp -p android` and `./kotlin package -m desktopApp -f executable-jar`; the debug APK is uploaded as the `debug-apk` artifact |

- When `check` fails, its reports are uploaded as the `check-reports` artifact.
- Compose screenshot tests and the `:data` Room device tests used to run here too. The Kotlin Toolchain
  has no equivalent yet, so their sources and the 69 reference PNGs are parked in
  `androidApp/_gradle_only` (see `SPIKE_FINDINGS.md`).

## Releases: `release.yml`

Pushing a `v*` tag builds everything and publishes a GitHub Release:

- **Android**: a signed release APK and an AAB (`ufo-dossier-vX.Y.Z-…`).
- **Desktop**: `.dmg` on macOS, `.msi` on Windows and `.deb` on Linux. jpackage can't cross-build, so
  each installer is built on its own OS. The DMG is not signed or notarized: on first launch, right-click
  the app and choose Open.
- Release notes are generated from the commits. A tag that contains `-` (for example `v0.3.0-beta1`)
  is published as a prerelease.

The tag has to match `versionName` in `androidApp/module.yaml`, or the release fails. For example,
`v0.2.0` needs `versionName: 0.2.0`. Bump `versionName` and `versionCode` there first. The desktop
installers take their version from the same field; jpackage needs MAJOR > 0, so `0.y.z` ships as `1.y.z`.

Desktop installers are built by `scripts/package_desktop.sh <dmg|msi|deb>`, which packages the
executable jar with `jpackage` (the toolchain has no native-installer packaging). The Windows job
installs WiX 3 for the MSI. You can run the script locally on each OS too.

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

Release signing (`signing: enabled` in `androidApp/module.yaml`) reads `androidApp/keystore.properties`,
which is gitignored. Without it, the release build is unsigned (the toolchain prints a warning). In CI the
release workflow writes that file from these repository secrets (Settings → Secrets and variables → Actions):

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

To sign locally, create `androidApp/keystore.properties`:

```properties
storeFile=/absolute/path/to/upload.jks
storePassword=...
keyAlias=upload
keyPassword=...
```

then run `./kotlin build -m androidApp -p android -v release` (APK in
`build/tasks/_androidApp_buildAndroidRelease/`) or `./kotlin package -m androidApp -p android -f aab`.
