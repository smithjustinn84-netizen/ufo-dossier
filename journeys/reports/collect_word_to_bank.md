# Journey: Collect a clue word into the word bank

Run 2026-11-26 on AVD `amper-37` (emulator-5554), debug build, with the Android CLI (`android layout`, `android screen capture`) and `adb shell input`.

## Results

### Action: Launch the app and wait for the title screen showing "UFO DOSSIER" ✅
- **Commands**:
  - `adb shell am start -n com.ufo.dossier.app/.MainActivity`
  - `android layout --flat`
- **Comment**: "UFO DOSSIER" and "CASE ARCHIVE" present after the splash.

### Action: Tap "CASE ARCHIVE" ✅
- **Commands**:
  - `adb shell input tap 540 1865`

### Action: Verify that the archive lists the three incidents ✅
- **Comment**: Rendlesham Corridor, Hangar 18 and High Plains Mesa all present in the layout dump.

### Action: Tap the "INCIDENT 1994: HANGAR 18" case card ✅
- **Commands**:
  - `adb shell input tap 363 974`

### Action: If a briefing with "BEGIN INVESTIGATION" is shown, tap it ✅
- **Comment**: No briefing was shown. The E2E instrumented test had already opened Hangar 18 on this install and acknowledged the intro. Run on a truly fresh install to exercise the briefing.

### Action: Verify that the field terminal shows EXPLORE, DEDUCE and NOTES ✅

### Action: Tap the "HOVERING CRAFT" clue chip ✅
- **Commands**:
  - `adb shell input tap 214 1036`

### Action: Tap the "+ OBLATE CRAFT" word button ✅
- **Commands**:
  - `adb shell input tap 349 1618`
- **Comment**: The button changed to "OBLATE CRAFT ✓" and the dispatch line read "WORD BANK +1: Collected OBLATE CRAFT (1/20)."

### Action: Verify that the DEDUCE tab shows a word count of at least 1 ✅
- **Comment**: "W 1/20".

### Action: Tap the "DEDUCE" tab ✅
- **Commands**:
  - `adb shell input tap 579 2247`

### Action: Verify that "OBLATE CRAFT" is available as a word bank token ✅
- **Comment**: Word bank shows "WORD BANK 1/20" with an "OBLATE CRAFT" token; the IDENTITIES panel shows 6 blanks to fill.

**Result: PASS** (11/11 actions).
