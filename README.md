# Math X-Ray

> A visual, step-by-step Android app that teaches kids 3-digit subtraction and addition by "x-raying" the math — showing hundreds-blocks, tens-sticks, and ones-dots alongside the standard algorithm.

Built with Jetpack Compose, Material 3, and pure Kotlin domain logic.

## Features

- **Guided lessons** — `generateSteps()` produces an ordered 3–5 step walkthrough for any 3-digit problem, including ones- and tens-regrouping ("ungrouping next door").
- **Side-by-side views** — a numerical long-form view with crossed-out/regrouped digits, paired with a manipulative-style drawing view (hundreds blocks, tens sticks, ones dots).
- **Subtraction and addition modes** — separate screens with mode-specific lesson logic.
- **Random problems** — one tap generates a fresh problem.
- **Adaptive layout** — stacks vertically on phones, splits side-by-side on tablets/foldables at `WindowWidthSizeClass.Medium`.
- **Material 3 dynamic color** — picks up the system theme on Android 12+.
- **Persisted settings** — Jetpack DataStore for user preferences.

## Screenshots

_Coming soon._

## Tech Stack

- **Kotlin** 2.3.21
- **Jetpack Compose** (BOM 2026.04.01) + Material 3
- **AGP** 9.2.0 — uses the AGP 9.x preview `compileSdk` block targeting **API 36.1** (Android 16 Preview)
- **DataStore Preferences** for settings
- **JUnit 4** for unit tests, Espresso + Compose UI Test for instrumented tests
- **min SDK** 31 · **target SDK** 36

## Project Structure

Single `:app` module. Three packages under `com.happypuppy.mathx_ray`:

```
app/src/main/java/com/happypuppy/mathx_ray/
├── domain/                  # Pure Kotlin, no Android deps
│   ├── SubtractionModel.kt  # Stage, SubtractionStep, generateSteps()
│   └── AdditionModel.kt
├── data/
│   └── SettingsRepository.kt
├── ui/
│   ├── MathXRayApp.kt       # Root composable, owns top-level state
│   ├── SettingsState.kt
│   ├── screens/             # SubtractionScreen, AdditionScreen, SettingsScreen
│   ├── components/          # InputCard, NumericalView, DrawingView, LessonPanel, ...
│   └── theme/               # Material 3 dynamic color theme
└── MainActivity.kt
```

The `Stage` enum drives both `NumericalView` and `DrawingView` — each composable independently re-derives the same booleans (`needsUngroupOnes`, `ungroupedOnes`, etc.) from `(top, bottom, stage)`.

## Build & Run

Requires **JDK 17+** and the Android SDK with API 36 (Android 16 Preview) installed.

```bash
# Debug build
./gradlew assembleDebug

# Install on a connected device/emulator
./gradlew installDebug

# Release build (note: minification currently disabled)
./gradlew assembleRelease
```

Or open the project in **Android Studio** (Hedgehog or newer recommended for AGP 9.x) and run the `app` configuration.

## Testing

```bash
# JVM unit tests
./gradlew test

# A single test class
./gradlew test --tests "com.happypuppy.mathx_ray.domain.SubtractionModelTest"

# Instrumented tests (requires emulator or device)
./gradlew connectedAndroidTest

# Lint
./gradlew lint
```

The `domain/` package has no Android dependencies, so `generateSteps()` is the prime candidate for fast JVM-side tests.

## Roadmap / Known Issues

See [`IMPROVEMENTS.md`](IMPROVEMENTS.md) for the full list. Highlights:

- `LaunchedEffect` step reset is racy; should reset synchronously in change lambdas
- Release build has `isMinifyEnabled = false`
- Hardcoded semantic colors don't respond to dark mode
- All UI strings are hardcoded (not yet in `strings.xml`)
- Real unit test coverage for `generateSteps()` still needed

## Contributing

Issues and pull requests welcome. When opening a PR:

1. Run `./gradlew test lint` and make sure both pass.
2. Match the existing Compose/Kotlin style.
3. Keep changes focused — one problem per PR.

## License

_TBD._
