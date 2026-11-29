---
name: verify-change
description: Check a finished change in the UFO Dossier repo before calling it done. Runs ./kotlin check (tests + detekt), checks UI changes in the desktop app, and reports the results. Use when wrapping up a code change.
---

# Verify a change

1. See what changed: `jj diff --stat` (the repo is jj-colocated, so `git status` can look clean).
2. Run JVM tests (including the Compose interaction suites), Android host tests and detekt together:
   `./kotlin check`. There is no detekt auto-correct: fix formatting findings by hand and rerun.
3. If any UI file changed (`feature/**`, `core/ui/**`, `core/designsystem/**`), run the desktop app
   (`./kotlin run -m desktopApp`) and look at the changed screen; the `android preview render` CLI is
   Gradle-only and no longer works.
4. Screenshot, device and E2E tests are parked (`SPIKE_FINDINGS.md`); say that they were not run.
5. Report: what ran, what passed, what failed (with the failing output), and anything skipped.
   Don't call the change verified if a step failed or was skipped.
