# AdivinUp

A native Android *Heads Up!*-style party word-guessing game built with **Kotlin**, **Jetpack Compose**, and **Material 3**.

## Features
- **8 Bilingual Themes (EN / ES switchable in-app):** Videogames, Cars, Animals, Actors, Movies & TV, Food & Drinks, Sports, and World Places (35 words per theme per language).
- **Forehead Landscape Gameplay:** Automatically locks to sensor landscape, keeps the screen awake, and uses immersive fullscreen during rounds.
- **Gravity Z-Axis Tilt Detection:**
  - **Tilt Down** → **Correct (+1 point)** with green banner, chime, and double haptic pulse.
  - **Tilt Up** → **Pass** with orange banner, tone, and haptic pulse.
  - Includes initial upright arming guard, neutral-return hysteresis, cooldown debounce, and an optional **Invert Tilt** setting.
- **Configurable Round Timer:** 30s, 45s, 60s (default), 90s, or 120s, persisted across sessions.
- **On-Screen Fallback Controls:** Optional Pass / Correct buttons for quick emulator testing or tap play.

## Spec-Driven Development (OpenSpec)
This project uses **OpenSpec** for living specifications and structured feature development:
- **Baseline Specs:** `openspec/specs/` (`word-decks`, `round-gameplay`, `tilt-controls`, `game-settings`, `audio-haptics`)
- **Project Config:** `openspec/config.yaml`
- **Antigravity Skills:** `.agents/skills/openspec*`

Workflow for new features:
1. Propose a change: `/openspec-propose "<feature idea>"`
2. Implement tasks: `/openspec-apply-change`
3. Archive and merge delta specs into `openspec/specs/`: `/openspec-archive-change`
4. Validate anytime: `openspec validate --all`

## Build & Run

```powershell
# Run unit tests and assemble the debug APK
.\gradlew.bat testDebugUnitTest assembleDebug

# Build the signed Google Play release Android App Bundle (.aab)
# (requires local git-ignored keystore.properties — see keystore.properties.example)
.\gradlew.bat bundleRelease

# Start the Android emulator
android emulator start medium_phone

# Build, deploy, and launch on a connected device or emulator
android run
```

## Testing on a Physical Android Phone
1. On your phone, enable **Developer Options** and turn on **USB Debugging** (or **Wireless Debugging**).
2. Connect via USB (or `adb connect <ip>:<port>`) and accept the debugging prompt.
3. Verify the device with `adb devices`, then deploy with `android run` (or `adb install -r app\build\outputs\apk\debug\app-debug.apk` and `adb shell am start -n com.zeneke.adivinup/com.adivinup.app.MainActivity`).
