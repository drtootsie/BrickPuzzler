# Brick Puzzler — Product Requirements Document (PRD)

## Purpose & Target User

- **Purpose:** Offline-first, tactile digital building-block studio combining guided spatial puzzles, stud-based early math, and open-ended creative play.
- **Target User:** Theo (preschool/early-elementary child), supported by cheerful `TextToSpeech` voice narration (`SpeechManager`), high-contrast dark slate UI, and zero reading prerequisites.
- **Experience Goal:** Deliver immediate physical-toy satisfaction on touch screens through custom 3D-shaded bricks, synthesized snap tones, and haptic clicks.

## Core Capabilities

### 1. Home Studio & Starlight Star Vault (`HomeScreen`, `StarlightManager`)
- Greets Theo via Android `TextToSpeech` on entry (`"Welcome back, Master Builder Theo!..."`).
- Displays the persistent Starlight Stars counter (`SharedPreferences`, seeded with 12 bonus stars) and `Level: Master` badge.
- Routes into three distinct play modes via gradient cards (`Blueprint Puzzles`, `Lego Stud Math`, `Free Build Sandbox`).

### 2. Blueprint Puzzles (`BlueprintPuzzleScreen`, `BlueprintRepository`)
- Provides six themed builds: Space Rocket (`🚀`), Numberblock Four (`🟥`), Dog Man's Badge (`🐶`), Lightning Racer (`🏎️`), T-Rex Dino (`🦖`), and Knight's Fortress (`🏰`).
- Renders translucent target slots on `LegoBaseplateView`, snaps matching bricks from the part tray, plays `CelebrationOverlay`, and awards `+2` stars per completed build.

### 3. Lego Stud Math (`StudMathScreen`)
- Presents six visual stud-counting, addition, and `2×N` multiplication prompts (e.g., `2×2 = 4`, `2 + 4 = 6`, `2×3 = 6`, `2×4 = 8`).
- Speaks each prompt aloud, provides 4 multiple-choice buttons, and speaks/displays an explanation on selection.

### 4. Free Build Sandbox (`FreeBuildScreen`)
- Offers an open `10×10` baseplate with 8 selectable brick types (`1×1`, `1×2`, `1×3`, `1×4`, `2×2`, `2×4`, `2×2` Roof Slope, `1×1` Eye Brick).
- Supports all 9 `BrickColor` palettes (`RED`, `BLUE`, `YELLOW`, `GREEN`, `ORANGE`, `PURPLE`, `WHITE`, `BLACK`, `GOLD`), `0°`/`90°` rotation, undo, and clear.

### 5. Tactile Audio & Haptics (`SoundHapticManager`)
- Synthesizes snap (`880 Hz`), pickup (`520 Hz`), pop (`600 Hz`), and celebration arpeggio (`C5-E5-G5-C6`) tones via `AudioTrack` paired with `Vibrator` waveforms.

## Non-Goals & Guardrails

- **Child Device Fleet Isolation:** Strictly deploys to Theo's dedicated Pixel 7a (`lynx`, ADB serial `35161JEHN05573`); NEVER deploy to Paul's Pixel 10 Pro (`57261FDCH003E7`).
- **Portrait Lock & Simplicity:** Locked to `portrait` orientation in `AndroidManifest.xml` (`screenOrientation="portrait"`) with `configChanges` preserving state across minor config events.
- **Zero External Surface:** No `INTERNET` permission, no ads, no analytics/telemetry SDKs, and no account or IAP flows.
- **Local-Only State:** Starlight Stars and skin unlock flags remain strictly on-device with no cloud sync.
- **No Skin Shop Yet:** Skin unlock helpers exist in `StarlightManager`, but no storefront UI is exposed in this release.

## Success Metrics

- **Build & Install Reliability:** Debug APK builds cleanly and launches on `35161JEHN05573` with `PIN_TO_HOME` launcher shortcut pinning.
- **Play Mode Completion:** All 6 `BlueprintRepository` builds and 6 `StudMathScreen` prompts resolve cleanly to `CelebrationOverlay` with TTS and haptic feedback.
- **Zero Crash / Stuck States:** Brick placement, rotation, and undo on `LegoBaseplateView` operate smoothly without layout clipping or unresponsive slots.
- **Offline Integrity:** App launches and operates identically in Airplane Mode with zero network dependencies.
- **Audio/Haptic Responsiveness:** `SoundHapticManager` plays `AudioTrack` tones and `Vibrator` feedback cleanly across rapid taps.
