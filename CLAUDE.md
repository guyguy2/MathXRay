# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# Build
./gradlew assembleDebug

# Unit tests (JVM, no device needed)
./gradlew test

# Single unit test class
./gradlew test --tests "com.happypuppy.mathx_ray.domain.SubtractionModelTest"

# Instrumented tests (requires emulator or device)
./gradlew connectedAndroidTest

# Lint
./gradlew lint

# Release build (minification currently disabled — see IMPROVEMENTS.md)
./gradlew assembleRelease
```

## Architecture

Single `:app` module. Three packages under `com.happypuppy.mathx_ray`:

- **`domain/`** - Pure Kotlin, no Android deps. `SubtractionModel.kt` contains all data classes (`Stage`, `SubtractionStep`, `Digits`) and the core `generateSteps(top, bottom)` function that produces an ordered list of lesson steps for a 3-digit subtraction problem.

- **`ui/`** - `MathXRayApp.kt` is the root composable. It owns all state (`topInput`, `bottomInput`, `step`) via `rememberSaveable` and passes derived values down. No ViewModel exists; `generateSteps()` runs inside `remember(topInput, bottomInput)`.

- **`ui/components/`** - Five leaf composables:
  - `AppHeader` - logo + Random button
  - `InputCard` - two number input fields (top/bottom)
  - `NumericalView` - animated long-subtraction view with crossed-out digits
  - `DrawingView` - X-Ray proof view (hundreds-blocks, tens-sticks, ones-dots)
  - `LessonPanel` - step text + Advance button

- **`ui/theme/`** - Material3 dynamic color theme (`Color.kt`, `Theme.kt`, `Type.kt`)

## Key Behaviors

`generateSteps()` produces 3-5 steps depending on whether ones and/or tens regrouping is needed. `Stage` enum drives what both `NumericalView` and `DrawingView` render - the same six booleans (`needsUngroupOnes`, `ungroupedOnes`, etc.) are re-derived independently in each composable from `(top, bottom, stage)`.

Layout switches between stacked (phone) and side-by-side (tablet/foldable) at `WindowWidthSizeClass.Medium` in `MathXRayApp.kt`.

`compileSdk` uses the AGP 9.x preview block syntax targeting API 36.1 (Android 16 Preview) - this is intentional.

## Dependencies

- Never downgrade library versions. Only upgrade.
- Before adding or updating any dependency (Kotlin, Jetpack, Android API, AGP, etc.), look up the latest version online via search or official docs.

## Known Issues (from IMPROVEMENTS.md)

- `LaunchedEffect` step reset is racy; step should reset synchronously in change lambdas
- `rememberCoroutineScope` imported but unused in `MathXRayApp.kt`
- `kotlin-android` plugin not declared explicitly in `app/build.gradle.kts`
- `kotlinOptions { jvmTarget = "11" }` missing
- Release build has `isMinifyEnabled = false`
- No real unit tests exist beyond scaffolding; `generateSteps()` is the prime candidate
- Hardcoded semantic colors (`Red500`, `Emerald500`, etc.) don't respond to dark mode
- All UI strings are hardcoded (not in `strings.xml`)
