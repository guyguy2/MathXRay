# Math X-Ray

A visual, step-by-step Android app that teaches 1- to 3-digit subtraction and addition by "x-raying" the math - pairing the standard pencil-and-paper algorithm with tactile hundreds-flats, tens-sticks, and ones-dots.

Fully free, open source, built for kids & families: zero ads, zero in-app purchases, zero accounts, zero tracking SDKs, and zero permissions. Works 100% offline.

- **Google Play:** [`com.happypuppy.mathx_ray`](https://play.google.com/store/apps/details?id=com.happypuppy.mathx_ray)
- **Privacy Policy:** [guyguy2.github.io/MathXRay/privacy.html](https://guyguy2.github.io/MathXRay/privacy.html)

---

## Features

- **Guided step-by-step lessons & "Try It!" Quiz mode** - Walks through each column ("Check the Ones", "Ungroup Tens", "Check the Tens") with friendly hints, Step Back & progress dots, optional interactive "Try It!" quiz prompts, and 8 collectible Buddy Stickers.
- **Synced Numerical + X-Ray proof views** - Pairs the standard vertical calculation (crossed-out digits, regrouping, and carries) with tactile Canvas base-ten blocks (`10x10` hundreds-flats, 10-segment tens-sticks, ones-dots, and a 3D Thousand cube), an X-Ray scan beam, parabolic regroup bursts, tap-bounce blocks, and celebration confetti.
- **Subtraction & addition modes** - Covers No Regroup, Borrow Once, Double Regroup, Borrowing Across Zero (e.g., `403 - 156`), and Carrying to `1,000+`.
- **Challenges picker & difficulty ranges** - Pick targeted skill presets or tap Randomize, and switch between Easy (1 digit), Medium (2 digits), and Hard (3 digits) in Settings.
- **3 synthesized sound packs & offline narration** - Offline PCM classroom sounds (`Marimba`, `Arcade`, `Toy Pop`) plus on-demand offline Text-to-Speech step narration.
- **4 WCAG-verified themes, adaptive layout & parent-gated About** - Choose between `Playroom`, `X-Ray Lab`, `Sunny Studio`, and `Ocean` palettes (plus Light/Dark/System and optional Material You), bundled OFL Nunito + JetBrains Mono fonts, `200%` font scale, TalkBack, Reduced Motion, and a dedicated About screen with parent-gated Privacy Policy and Rate on Google Play links.

## Privacy

All data stays on your device. Math X-Ray has no accounts, no analytics, no ads, no tracking SDKs, and requests zero Android permissions (no internet access). External links are protected behind a parent multiplication gate. See the full [Privacy Policy](https://guyguy2.github.io/MathXRay/privacy.html).

## Requirements

- Android 12 (API 31) or higher (`targetSdk 36`)

## Tech Stack

- Kotlin + Jetpack Compose
- Material 3 + Adaptive Layouts + `core-splashscreen`
- Preferences DataStore + Kotlin Coroutines & Flow
- Offline PCM audio synthesis (`AudioTrack`) + Android `TextToSpeech`

## Building & Testing

Requires JDK 17+ locally (compiles JVM 11 bytecode).

```bash
# Run unit tests, lint, and assemble debug APK
./gradlew testDebugUnitTest lintDebug assembleDebug

# Unit tests only (JVM, no device required)
./gradlew testDebugUnitTest

# Single unit test class
./gradlew testDebugUnitTest --tests "com.happypuppy.mathx_ray.domain.SubtractionModelTest"

# Release bundle (R8-minified; unsigned unless keystore.properties or ANDROID_KEYSTORE_* is configured)
./gradlew bundleRelease
```

## Architecture

Single-module `:app` project with zero DI framework, zero Room database, pure Kotlin domain models, offline audio/TTS, and Jetpack Compose UI.

```text
app/src/main/java/com/happypuppy/mathx_ray/
├── MainActivity.kt              # Entry point, SplashScreen API, edge-to-edge
├── audio/                       # Offline PCM synth (3 packs), AudioTrack player, offline TTS
│   ├── ClassroomSoundSynth.kt
│   ├── ClassroomSoundPlayer.kt
│   └── LessonTtsSpeaker.kt
├── data/
│   └── SettingsRepository.kt    # Preferences DataStore (theme, palette, sound pack, quiz, stickers)
├── domain/                      # Pure Kotlin models, display states, quiz, stickers, parent gate
│   ├── ActivePlace.kt
│   ├── AdditionModel.kt / AdditionDisplayState.kt
│   ├── SubtractionModel.kt / SubtractionDisplayState.kt
│   ├── LessonAction.kt / LessonSummary.kt
│   ├── ParentGate.kt
│   ├── QuizModel.kt
│   ├── RandomProblem.kt
│   ├── Settings.kt
│   ├── StepKind.kt
│   └── StickerCollection.kt
├── ui/
│   ├── MathXRayApp.kt           # Root composable, navigation, scaffold, settings wiring
│   ├── screens/                 # SubtractionScreen, AdditionScreen, SettingsScreen, AboutScreen
│   ├── components/              # BaseTenBlocks, BuddyMascot, ChallengeSheet, DrawingView*,
│   │                            # FinishConfetti, InputCard, LessonCopy, LessonPanel,
│   │                            # LessonScaffold, NumericalView*, ProofDrawing, StickerTrayDialog,
│   │                            # StrikeThrough, XRayEffectsOverlay
│   └── theme/                   # 4 WCAG palettes, ExtendedColors, Shape, Nunito/JetBrains Mono typography
└── util/                        # AppVersionInfo, ExternalLinkLauncher
```

## License

[MIT](LICENSE)
