# Math X-Ray

A visual, step-by-step Android app that teaches 1- to 3-digit subtraction and addition by "x-raying" the math - pairing the standard vertical algorithm with hundreds-blocks, tens-sticks, and ones-dots.

Fully free, offline-first, no ads, no accounts, and no internet permission required.

---

## Features

- **Guided step-by-step lessons** - Walks through each column in 3-5 clear steps, including ones and tens regrouping ("go next door") and carrying.
- **Numerical + X-Ray proof views** - Displays the standard long-form calculation with crossed-out/regrouped digits alongside a manipulative-style drawing of hundreds blocks, tens sticks, and ones dots.
- **Subtraction and addition modes** - Dedicated screens for both operations with independent problem and step state.
- **Practice difficulty ranges** - Switch between Easy (1 digit), Medium (2 digits), and Hard (3 digits), plus one-tap random problem generation.
- **Adaptive Material 3 layout** - Stacks vertically on compact phones, adapts for compact-height screens, and splits side-by-side on tablets and foldables.
- **Light, Dark, System & Dynamic Color themes** - Material 3 theme support with edge-to-edge layout and persisted DataStore preferences.

## Privacy

All data stays on your device. No accounts, no analytics, no tracking, and no internet permission.

## Requirements

- Android 12 (API 31) or higher (`targetSdk 36`)

## Tech Stack

- Kotlin `2.3.21` + Jetpack Compose (BOM `2026.04.01`)
- Material 3 + `material3-window-size-class`
- DataStore Preferences
- Kotlin Coroutines & Flow
- AGP `9.2.0` + Gradle `9.4.1`

## Building & Testing

Requires JDK 17+ locally.

```bash
# Run unit tests, lint, and assemble debug APK
./gradlew testDebugUnitTest lintDebug assembleDebug

# Unit tests only (JVM, no device required)
./gradlew testDebugUnitTest

# Single unit test class
./gradlew testDebugUnitTest --tests "com.happypuppy.mathx_ray.domain.SubtractionModelTest"

# Release APK (R8-minified; unsigned unless a signing config is configured)
./gradlew assembleRelease
```

## Architecture

Single-module `:app` project with pure Kotlin domain models and Jetpack Compose UI.

```text
app/src/main/java/com/happypuppy/mathx_ray/
├── MainActivity.kt              # Entry point, edge-to-edge setup, first-frame settings hold
├── domain/                      # Pure Kotlin models, display states, random problem generators, settings enums
│   ├── SubtractionModel.kt
│   ├── SubtractionDisplayState.kt
│   ├── AdditionModel.kt
│   ├── AdditionDisplayState.kt
│   ├── RandomProblem.kt
│   ├── Settings.kt
│   └── StepKind.kt
├── data/
│   └── SettingsRepository.kt    # Preferences DataStore (theme, dynamic color, digit range)
└── ui/
    ├── MathXRayApp.kt           # Root composable, tab state, scaffold, settings wiring
    ├── screens/                 # SubtractionScreen, AdditionScreen, SettingsScreen
    ├── components/              # LessonScaffold, InputCard, NumericalView*, DrawingView*, LessonPanel, StrikeThrough
    └── theme/                   # Material 3 Light/Dark/Dynamic theme, typography, colors
```

## License

[MIT](LICENSE)
