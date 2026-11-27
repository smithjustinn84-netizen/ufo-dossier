# Journey: Settings open, toggle and return

Run 2026-11-26 on AVD `amper-37` (emulator-5554), debug build, with the Android CLI (`android layout --flat`) and `adb shell input`.

## Results

### Action: Launch the app and wait for the title screen showing "UFO DOSSIER" ✅

### Action: Tap the "Open Terminal Settings" button ✅
- **Commands**:
  - `adb shell input tap 986 159`

### Action: Verify that "SYSTEM CONFIG" and "MASTER AUDIO & SFX" are shown ✅

### Action: Tap the toggle next to "CRT SCANLINES & SHADERS" ✅
- **Commands**:
  - `adb shell input tap 877 1101`

### Action: Verify that the "CRT SCANLINES & SHADERS" toggle now reads "OFF" ✅
- **Comment**: The label changed to "OFF". Its centre moved from x=877 to x=959 because the toggle thumb repositions the text.

### Action: Tap the toggle next to "CRT SCANLINES & SHADERS" ✅
- **Commands**:
  - `adb shell input tap 877 1101`

### Action: Verify that the "CRT SCANLINES & SHADERS" toggle now reads "ON" ✅

### Action: Tap the "Back" button ✅
- **Commands**:
  - `adb shell input tap 109 137`

### Action: Verify that the title screen showing "UFO DOSSIER" and "CASE ARCHIVE" is displayed ✅

**Result: PASS** (9/9 actions). Preferences were left as found.
