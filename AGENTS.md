# AGENTS.md

This file provides guidance to AI coding agents when working with code in this repository.

## Project

Math X-Ray is a single-module Android app (`:app`, package `com.happypuppy.mathx_ray`) that teaches 1- to 3-digit subtraction and addition step by step by pairing the standard vertical algorithm with an X-Ray proof drawing of hundreds-blocks, tens-sticks, and ones-dots. Stack: Kotlin `2.4.21`, Jetpack Compose (BOM `2026.11.01`) + Material 3, `core-splashscreen 1.2.0`, DataStore Preferences (`settings`), Kotlin Coroutines. No network layer, no Room database, no DI framework. `minSdk 31`, `compileSdk 37.1` (AGP `9.5.3`), `targetSdk 36`, Gradle `9.9.2`, JVM 11. Source root: `app/src/main/java/com/happypuppy/mathx_ray`.

## Commands

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug                            # local CI verification
./gradlew testDebugUnitTest                                                    # JVM unit tests only (no device needed)
./gradlew testDebugUnitTest --tests "com.happypuppy.mathx_ray.domain.SubtractionModelTest"
./gradlew assembleRelease                                                      # R8-minified APK (unsigned unless keystore configured)
./gradlew lintRelease bundleRelease -PversionCode=N -PversionName=X.Y.Z        # release AAB (once signing/version overrides are wired)
```

Instrumented tests (`app/src/androidTest`) run on an emulator only, never on a personal device. Never run bare `connectedDebugAndroidTest`, `connectedAndroidTest`, or bare `adb`; always target an explicit emulator serial:

```bash
./gradlew assembleDebug assembleDebugAndroidTest
adb -s emulator-5560 install -r -t app/build/outputs/apk/debug/app-debug.apk
adb -s emulator-5560 install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb -s emulator-5560 shell am instrument -w -r com.happypuppy.mathx_ray.test/androidx.test.runner.AndroidJUnitRunner
```

When multiple agents or sessions share the `Pixel_10` AVD, start each instance with `-read-only` on its own port (`5560` default for Math X-Ray; `5554` Day Counter; `5556` Speech Timer; `5558` Memory Lights).

## Agent Workflow & Tooling

- **Use subagents as needed:** Delegate parallel codebase research, independent code/architecture reviews, or multi-file analysis to subagents to keep the main context focused; pass bounded scope and concrete deliverables.
- **Use the `android` CLI when needed:** Use `android docs`, `android preview`, `android analyze`, `android emulator`/`device`/`run`/`install`, and `android screen`/`layout`/`input` proactively.
- **Use the `Pixel_10` emulator for testing as needed:** Verify UI changes, accessibility, large font scale (`2.0x`), reduced motion (`animator_duration_scale == 0`), and R8-minified release builds on `Pixel_10` before shipping. Always pass `-s emulator-5560` and use `-read-only` for parallel instances.
- **Always prefer local CI/CD steps over GitHub Actions whenever possible:** Run verification, builds, emulator tests, releases, and promotion locally via `/Users/guy/dev/android/cicd` (`rex/pipeline.lua` and `scripts/local-*.sh`) rather than GitHub Actions.
- **Dependencies:** Never downgrade library versions; only upgrade. Before adding or updating any dependency (Kotlin, Jetpack, Android API, AGP, etc.), look up the latest version online via search or official docs.

## Android & UX Best Practices

Follow workspace skills `android-ux-design` (Material 3 tokens, typography, tonal colors, contrast, adaptive layouts, motion, testable UX guards) and `android-compose-ui` (state hoisting, stability, recomposition, semantics):
- Keep unidirectional data flow with pure, testable domain helpers and immutable display states.
- Ensure `>= 48.dp x 48.dp` touch targets, non-color-only state cues, WCAG contrast (`>= 4.5:1` body/labels, `>= 3.0:1` large text/icons/borders), `2.0x` font scale, reduced-motion (`animator_duration_scale == 0`), and TalkBack semantics.
- Keep user-visible strings, plurals, and content descriptions in `res/values/strings.xml` using XML entities (`&#169;`, `&#8211;`, `&#8230;`); never leak raw exceptions into UI.
- Maintain explicit `app/proguard-rules.pro` keep rules, `targetSdk >= 36`, 16 KB ELF alignment, `ndk.debugSymbolLevel = "SYMBOL_TABLE"`, and clean semantic `versionName` (never commit hashes).

## Architecture

- **Entry point (`MainActivity.kt`):** Enables edge-to-edge and holds the first frame via `OnPreDrawListener` (with a `1000L` ms timeout) until `SettingsRepository.settings.first()` resolves, so saved Light/Dark and dynamic color settings apply on the first frame without flashing defaults. Passes `WindowSizeClass` (`calculateWindowSizeClass`) and `initialSettings` into `MathXRayApp`.
- **Domain (`domain/`):** Pure Kotlin, no Android dependencies.
  - `SubtractionModel.kt`, `AdditionModel.kt`, `StepKind.kt`: step models and `generateSteps(top, bottom)` producing ordered 3-5 step lessons covering ones and tens regrouping/carrying.
  - `SubtractionDisplayState.kt`, `AdditionDisplayState.kt`: pure display-state derivation for the numerical and drawing views.
  - `RandomProblem.kt`: problem generators and range-fitting helpers (`fitSubtractionToRange`, `fitAdditionToRange`).
  - `Settings.kt`: `ThemeMode` (`System`, `Light`, `Dark`) and `DigitRange` (`One` 1-9, `Two` 10-99, `Three` 100-999) enums with stable storage tokens.
- **Data (`data/SettingsRepository.kt`):** Single-instance Preferences DataStore (`settings`) storing `theme_mode`, `dynamic_color` (default `true`), and `digit_range` (default `Three`), with `IOException` fallback to defaults. Constructor accepts a `DataStore<Preferences>` directly for JVM unit testing.
- **UI (`ui/`):**
  - `MathXRayApp.kt`: root composable owning tab selection (`Subtract`, `Add`, `Settings`), per-tab inputs and step state via `rememberSaveable` + `rememberSaveableStateHolder`, DataStore writes, and `Scaffold` with `TopAppBar` (plus Randomize action) and `NavigationBar`.
  - `ui/screens/`: `SubtractionScreen`, `AdditionScreen`, `SettingsScreen`.
  - `ui/components/`: `LessonScaffold` (adaptive compact-height and tablet/foldable layout switching), `InputCard`, `NumFieldInput`, `NumericalView`, `NumericalViewAdd`, `DrawingView`, `DrawingViewAdd`, `LessonPanel`, `StrikeThrough`.
  - `ui/theme/`: `Color.kt`, `Theme.kt` (`MathXRayTheme` syncing `SystemBarStyle.auto` with active dark/light mode), `Type.kt`, `MathTypography.kt`.

## Testing

- **JVM unit tests (`app/src/test`, `./gradlew testDebugUnitTest`):** `SubtractionModelTest`, `AdditionModelTest`, `SubtractionDisplayStateTest`, `AdditionDisplayStateTest`, `RandomProblemTest`, `SettingsRepositoryTest`, `NumFieldInputTest`, `ThemeContrastTest` (with `ContrastRatio.kt`).
- **Instrumented tests (`app/src/androidTest`):** `LayoutResilienceTest`, `ExampleInstrumentedTest`. Run on `Pixel_10` via `-s emulator-5560`.

## Build, versioning and release

- `versionCode` / `versionName` default to `1` / `"1.0"` in `app/build.gradle.kts` and are overridden by `-PversionCode`/`-PversionName` or `VERSION_CODE`/`VERSION_NAME` env vars. Always use clean semantic `versionName` (never commit hashes - see `../../cicd/AGENTS.md`).
- Release builds enable R8 (`isMinifyEnabled = true`), resource shrinking (`isShrinkResources = true`), `ndk.debugSymbolLevel = "SYMBOL_TABLE"`, and fail the build if `targetSdk < 36` (Play policy gate in `app/build.gradle.kts`). Debug builds enable pseudolocales (`en-XA`, `ar-XB`).
- Local signing reads `keystore.properties` (git-ignored) or `ANDROID_KEYSTORE_*` env vars; without them the release build is unsigned. Never commit keystores, `keystore.properties`, or service-account files.
- Gradle Play Publisher (`com.github.triplet.play`) is configured for keyless ADC auth (`internal` track, `COMPLETED`, app bundles). `app/src/main/play/release-notes/` is git-ignored.
- `app/build.gradle.kts` enables Play-readiness gates (`targetSdk >= 36`), R8 + resource shrinking, `SYMBOL_TABLE`, and `core-splashscreen` (`Theme.MathXRay.Starting`).
- Dependency versions live in `gradle/libs.versions.toml`. Dependabot is configured in `.github/dependabot.yml`; GitHub Actions in `.github/workflows/ci.yml` are pinned by commit SHA.

## Release and CI/CD (linked repos)

This repo does not hold the release tooling. **Always prefer local CI/CD steps (`rex/pipeline.lua` + `scripts/local-*.sh`) over GitHub Actions whenever possible.**

- CI/CD hub: `/Users/guy/dev/android/cicd` (app alias `mathxray` in `cicd/apps.json`, GCP project `happypuppy-play-cicd`, service accounts `play-ci-testing` and `play-ci-production`, keyless `gcloud` ADC impersonation). Read before any Play or release work:
  - `cicd/app-state.md`: living source of truth (MathXRay is tracked as Pilot 2 / not yet on Play).
  - `cicd/AGENTS.md`: workspace rules (clean semver `versionName`, local-first CI/CD policy).
  - `cicd/10-use-case-new-app.md`: first-time Play Console setup for a new app.
  - `cicd/14-local-and-self-hosted-pipelines.md` and `cicd/release-log.md`.
- Sibling apps on the same pipeline:
  - `SimpleDayCounter` (`com.happypuppy.daycounter`, alias `daycounter`) at `/Users/guy/dev/android/prod/SimpleDayCounter`
  - `SpeechTimer_Jetpack` (`com.happypuppy.toastmasterstimer`, alias `speechtimer`) at `/Users/guy/dev/android/prod/SpeechTimer_Jetpack`
  - `MemoryLights` (`com.happypuppy.memorylights`, alias `memorylights`) at `/Users/guy/dev/android/prod/MemoryLights`
  - `SimpleRandomReminders` (`com.happypuppy.simplerandomreminders`, alias `randomreminders`) at `/Users/guy/dev/android/prod/SimpleRandomReminders`
- Run local CI/CD from the hub directory:

```bash
cd /Users/guy/dev/android/cicd
scripts/local-ci.sh --app mathxray
rex do /Users/guy/dev/android/cicd/rex/pipeline.lua app=mathxray mode=verify
```

- Rules: Uploading to Play, promoting, or changing a rollout is outward-facing - only with the owner's explicit yes. Release from a clean, merged `main` unless the owner says otherwise.

## Known gaps

- Active v1.0 launch roadmap, locked product decisions, and multi-session resume state live in [`docs/ROADMAP.md`](docs/ROADMAP.md) (read it at the start of every session).
- Historical audit notes remain in [`docs/AUDIT.md`](docs/AUDIT.md), [`docs/AUDIT_RESUME.md`](docs/AUDIT_RESUME.md), and [`IMPROVEMENTS.md`](IMPROVEMENTS.md).
- Play Console new-app onboarding (upload keystore generation, Create app, App content declarations, and first manual AAB upload with Google-generated Play App Signing) is still pending before first release.
