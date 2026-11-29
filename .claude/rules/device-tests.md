---
paths:
  - "androidApp/_gradle_only/androidTest/**"
  - "data/_gradle_only/androidDeviceTest/**"
---

# Device and E2E tests

- Parked: these suites need Gradle and don't build under the Kotlin Toolchain (`SPIKE_FINDINGS.md`).

- A physical phone may be attached as well as the emulator: always set `ANDROID_SERIAL=emulator-5554`.
- Gradle `connected*` tasks uninstall the app afterwards, which wipes the save. To keep it, install the
  APKs and run `am instrument` directly (commands in `docs/testing.md`).
- Compose UI tests never go idle because of the infinite CRT/radar animations. Set
  `mainClock.autoAdvance = false` and step the clock by hand, as `AppNavigationE2ETest` does.
- Known test bug: `AppNavigationE2ETest.openingACase...` can hang in `performScrollTo()` on the archive.
  It is not caused by app code. Run E2E tests one at a time with a timeout.
