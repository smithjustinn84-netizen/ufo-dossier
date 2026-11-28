---
name: verify-change
description: Check a finished change in the UFO Dossier repo before calling it done. Runs host tests and lintAll, renders the Compose previews the change touches, and reports the results. Use when wrapping up a code change.
---

# Verify a change

1. See what changed: `jj diff --stat` (the repo is jj-colocated, so `git status` can look clean).
2. Run host tests, the desktop-JVM Compose interaction tests and lint together:
   `./gradlew testAndroidHostTest jvmTest lintAll`
   If detekt fails only on formatting, run `./gradlew detekt -PdetektAutoCorrect=true` and rerun.
3. If any UI file changed (`feature/**`, `core/ui/**`, `core/designsystem/**`), render the previews
   in the changed files as `docs/previews.md` describes, then open the PNGs and look at them.
4. If a screen preview that backs a screenshot test changed, run
   `./gradlew :androidApp:testDebugScreenshotTestDefaultTestSuite` and say whether references need updating.
5. Report: what ran, what passed, what failed (with the failing output), and anything skipped.
   Don't call the change verified if a step failed or was skipped.
