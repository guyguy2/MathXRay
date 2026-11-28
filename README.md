# Math X-Ray

A visual, step-by-step Android app that teaches 1- to 3-digit subtraction and addition by "x-raying" the math — pairing the standard pencil-and-paper algorithm with tactile hundreds-flats, tens-sticks, and ones-dots.

Fully free, open source, built for kids & families: zero ads, zero in-app purchases, zero accounts, zero tracking SDKs, and zero permissions. Works 100% offline.

- **Google Play:** [`com.happypuppy.mathx_ray`](https://play.google.com/store/apps/details?id=com.happypuppy.mathx_ray)
- **Privacy Policy:** [guyguy2.github.io/MathXRay/privacy.html](https://guyguy2.github.io/MathXRay/privacy.html)

---

## Features

- **Guided step-by-step lessons** — Walks through each column ("Check the Ones", "Ungroup Tens", "Check the Tens") with friendly hints like *"More on the floor? Go next door!"*, Step Back & progress dots, and an expressive Buddy guide with celebration confetti.
- **Synced Numerical + X-Ray proof views** — Pairs the standard vertical calculation (crossed-out digits, regrouping, and carries) with tactile Canvas base-ten blocks (`10×10` hundreds-flats, 10-segment tens-sticks, ones-dots, and a 3D Thousand cube) with an active-column spotlight.
- **Subtraction & addition modes** — Covers No Regroup, Borrow Once, Double Regroup, Borrowing Across Zero (e.g., `403 − 156`), and Carrying to `1,000+`.
- **Challenges picker & difficulty ranges** — Pick targeted skill presets or tap Randomize, and switch between Easy (1 digit), Medium (2 digits), and Hard (3 digits) in Settings.
- **Gentle classroom sound effects** — Offline synthesized marimba pops, regroup chimes, and a finish celebration fanfare (toggleable in Settings).
- **Adaptive & accessible Material 3 UI** — Stacks cleanly on phones, splits side-by-side on tablets and foldables, supports Light/Dark/System themes + Material You, bundled OFL Nunito + JetBrains Mono fonts, `200%` font scale, TalkBack, and Reduced Motion.

## Privacy

All data stays on your device. Math X-Ray has no accounts, no analytics, no ads, no tracking SDKs, and requests zero Android permissions (no internet access). See the full [Privacy Policy](https://guyguy2.github.io/MathXRay/privacy.html).

## Requirements

- Android 12 (API 31) or higher (`compileSdk 37.1`, `targetSdk 36`)

## Tech Stack

- Kotlin `2.4.21` + Jetpack Compose (BOM `2026.11.01`)
- Material 3 + adaptive layouts + Jetpack `core-splashscreen 1.2.0`
- Preferences DataStore `1.3.0` + Kotlin Coroutines & Flow
- AGP `9.5.3` + Gradle `9.9.2` + Gradle Play Publisher `4.1.2`

## Building & Testing

Requires JDK 17+ locally (JDK 21 recommended).

```bash
# Run unit tests, lint, and assemble debug APK
./gradlew testDebugUnitTest lintDebug assembleDebug

# Unit tests only (JVM, no device required — 117 tests)
./gradlew testDebugUnitTest

# Single unit test class
./gradlew testDebugUnitTest --tests "com.happypuppy.mathx_ray.domain.SubtractionModelTest"

# Release bundle (R8-minified; unsigned unless keystore.properties or ANDROID_KEYSTORE_* is configured)
./gradlew bundleRelease
```

## Architecture

Single-module `:app` project with pure Kotlin domain models, offline PCM classroom audio synthesis, and Jetpack Compose UI.

```text
app/src/main/java/com/happypuppy/mathx_ray/
├── MainActivity.kt              # Entry point, SplashScreen API, edge-to-edge polarity
├── audio/                       # Offline PCM classroom sound synth + AudioTrack player
│   ├── ClassroomSoundSynth.kt
│   └── ClassroomSoundPlayer.kt
├── data/
│   └── SettingsRepository.kt    # Preferences DataStore (theme, dynamic color, digit range, sound)
├── domain/                      # Pure Kotlin models, display states, challenges, parent gate
│   ├── ActivePlace.kt
│   ├── AdditionModel.kt / AdditionDisplayState.kt
│   ├── SubtractionModel.kt / SubtractionDisplayState.kt
│   ├── LessonAction.kt / LessonSummary.kt
│   ├── ParentGate.kt
│   ├── RandomProblem.kt
│   ├── Settings.kt
│   └── StepKind.kt
└── ui/
    ├── MathXRayApp.kt           # Root composable, navigation, scaffold, settings wiring
    ├── screens/                 # SubtractionScreen, AdditionScreen, SettingsScreen
    ├── components/              # BaseTenBlocks, BuddyMascot, ChallengeSheet, DrawingView*,
    │                            # FinishConfetti, InputCard, LessonCopy, LessonPanel,
    │                            # LessonScaffold, NumericalView*, ProofDrawing, StrikeThrough
    └── theme/                   # Material 3 5-tier tonal surfaces, Nunito/JetBrains Mono typography, shapes
```

## License

[MIT](LICENSE)
