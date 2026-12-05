# Brick Puzzler — Technical Specification

## Architecture & Stack

- **Package / Application ID:** `com.pancoast.brickpuzzler` (`compileSdk = 36`, `minSdk = 26`, `targetSdk = 36`, `versionCode = 1`, `versionName = "1.0"`).
- **Language & Toolchain:** Kotlin `2.3.20`, AGP `9.0.1`, Java/JVM `17` (`jvmToolchain(17)`), Compose Compiler & `kotlin-serialization` plugins, `buildConfig = false`.
- **UI Stack:** Single-activity Jetpack Compose (`Compose BOM 2026.03.01`), Material 3, `material-icons-extended`, `activity-compose` `1.13.0` (`enableEdgeToEdge()`).
- **Lifecycle & Core KTX:** `androidx.core:core-ktx:1.18.0`, `lifecycle-runtime-ktx`, `lifecycle-runtime-compose`, `lifecycle-viewmodel-compose` (`2.10.0`).
- **Permissions (`AndroidManifest.xml`):** `VIBRATE` only (`allowBackup="true"`, `screenOrientation="portrait"`).
- **Navigation:** Local Compose state (`ScreenState` enum: `HOME`, `BLUEPRINTS`, `STUD_MATH`, `FREE_BUILD`) inside `BrickPuzzlerApp` in `MainActivity.kt`.

## Key Modules & Data Flow

- **`MainActivity.kt`:**
  - Instantiates `SoundHapticManager`, `SpeechManager`, and `StarlightManager` and passes them into `BrickPuzzlerApp`.
  - Handles `PIN_TO_HOME` intent extra via `ShortcutManager.requestPinShortcut` (API 26+) and calls `speechManager.shutdown()` in `onDestroy()`.
- **`model/Brick.kt` & `model/BlueprintRepository.kt`:**
  - `BrickType` (9 shapes with `studsX`, `studsY`, `isSlope`, `hasEyes`), `BrickColor` (9 palettes with primary/highlight/shadow/stud tokens), `PlacedBrick`, `BlueprintSlot`, and `Blueprint`.
  - `BlueprintRepository.allBlueprints` defines 6 static puzzle layouts on `8×8`, `8×9`, `10×8`, and `10×9` grids.
- **`ui/components/` (`LegoBaseplateView`, `LegoBrickCanvas`, `CelebrationOverlay`):**
  - Custom Compose `Canvas` rendering of 3D-shaded bricks, cylindrical studs, roof slopes, eyes, ghost target slots, and completion celebrations.
- **`ui/screens/`:**
  - `HomeScreen`: Collects `StarlightManager.stars` (`StateFlow<Int>`) and routes between modes.
  - `BlueprintPuzzleScreen`: Tracks `placedBricks` (`mutableStateListOf`) against `Blueprint.slots`, triggers TTS hints/cheers, and calls `starlightManager.addStars(2)`.
  - `StudMathScreen`: Steps through 6 static `StudQuestion` prompts with TTS narration and `CelebrationOverlay`.
  - `FreeBuildScreen`: Manages `placedBricks`, selected `BrickType`/`BrickColor`, and `0`/`90` rotation on a `10×10` grid.
- **`util/StarlightManager.kt`:** `SharedPreferences` (`brick_puzzler_starlight`) backing `MutableStateFlow<Int>` for star balance and skin unlock flags.
- **`util/SoundHapticManager.kt`:** Synthesizes 44.1 kHz PCM sine tones via `AudioTrack` (`MODE_STATIC`) on background threads, triggers `Vibrator`/`VibratorManager`, and wraps Android `TextToSpeech` (`SpeechManager`, pitch `1.2f`, rate `0.95f`).

## Build, Test & Deploy Commands

- **Debug Build:** `./gradlew assembleDebug`
- **Unit / Instrumented Tests:** No test files currently exist under `app/src/test` or `app/src/androidTest`.
- **Deploy to Theo's Pixel 7a (`35161JEHN05573`):**
  ```bash
  ./gradlew assembleDebug
  adb -s 35161JEHN05573 install -r app/build/outputs/apk/debug/app-debug.apk
  adb -s 35161JEHN05573 shell am start -n com.pancoast.brickpuzzler/.MainActivity --ez PIN_TO_HOME true
  ```

## Known Constraints

- **No Automated Tests:** Verification currently relies on Gradle compilation and manual/device smoke testing.
- **Ephemeral Board State:** `FreeBuildScreen` and `BlueprintPuzzleScreen` store `placedBricks` in Compose `remember`, so in-progress builds reset on process termination.
- **Unwired Skin Unlock Flow:** `StarlightManager` exposes `spendStars()`, `isSkinUnlocked()`, and `unlockSkin()`, which do not yet have a UI storefront.
- **Static Content:** Blueprints and stud-math questions are hardcoded in Kotlin source without external content loading.
