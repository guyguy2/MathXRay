# MathXRay - Codebase Improvement Report

_Last refreshed: 2026-09-12 (Wave 1) against current `main` source tree._

---

## 1. Project Overview

MathXRay is an Android education app that teaches step-by-step subtraction and addition with regrouping/carrying for early-grade learners. Users pick an operation from a bottom navigation bar (Subtract / Add / Settings), enter or randomize two numbers, and tap "Advance" to walk through 3-5 lesson steps. Each lesson screen shows two synchronized views: a numerical "long-arithmetic" view that animates crossed-out digits and carry numerals, and a visual "X-Ray proof drawing" view using hundreds-blocks, tens-sticks, and ones-dots. A Settings screen persists theme mode (system/light/dark), dynamic-color toggle, and a 1-/2-/3-digit range selector via Jetpack DataStore Preferences.

The tech stack is Kotlin 2.3.21, Jetpack Compose (BOM 2026.04.01), Material 3 with optional dynamic color, Window Size Class for tablet/foldable layout switching, and `androidx.datastore.preferences` (1.2.1) for settings persistence. Single `:app` module; AGP 9.2.0 with the preview `compileSdk { release(36) { minorApiLevel = 1 } }` syntax. AGP 9 has built-in Kotlin support, so no separate `kotlin-android` plugin is declared. No KMP, no backend, no Room, no DI framework.

---

## 2. Architecture & Module Structure

### Current state
Single-module monolith with four packages under `com.happypuppy.mathx_ray`:
- `data/` - `SettingsRepository.kt` wraps a `DataStore<Preferences>` (constructor-injected; `Context` overload provided) and exposes a `Flow<AppSettings>` plus suspend setters with IOException catch + log.
- `domain/` - `SubtractionModel.kt` (`Stage`, `SubtractionStep`, `Digits`, `digits()`, `generateSteps()` with `require()` guards), `AdditionModel.kt` (`AdditionStage`, `AdditionStep`, `generateAdditionSteps()` with `require()` guards), `Settings.kt` (`ThemeMode`, `DigitRange` enums with stable string tokens), `SubtractionDisplayState.kt` and `AdditionDisplayState.kt` (pure builders for the booleans / final-digit values consumed by the views).
- `ui/` - `MathXRayApp.kt` (root scaffold + tab routing; owns `subTopInput`, `subBottomInput`, `subStep`, `addTopInput`, `addBottomInput`, `addStep`, `selectedTab` via `rememberSaveable`; passes synchronous reset callbacks down to screens).
- `ui/screens/` - `SubtractionScreen.kt`, `AdditionScreen.kt`, `SettingsScreen.kt`. Both arithmetic screens are now thin wrappers around `LessonScaffold` + the operation-specific views.
- `ui/components/` - `InputCard`, `LessonScaffold`, `LessonPanel`, `NumericalView`, `DrawingView`, `NumericalViewAdd`, `DrawingViewAdd`, `StrikeThrough`.
- `ui/theme/` - `Color.kt`, `Theme.kt`, `Type.kt`, `MathTypography.kt` (`BigDigit`, `SmallLabel`, `PlaceColumnLabel` shared text styles).

The dependency direction is now `ui -> data -> domain` (no inversions). Settings enums live in `domain/`, so `data/SettingsRepository.kt` no longer imports from `ui/`.

### Open issues
- **No convention plugin / `build-logic` module.** Not needed at this scale, but worth a one-line README/comment so contributors know where shared build config will go when a second module appears.

---

## 3. Dependency Injection

Still no DI container. `SettingsRepository` is instantiated inline inside `MathXRayApp` via `remember(context) { SettingsRepository(context.applicationContext) }`. Acceptable at current scope, but if a second repository or a ViewModel is added, a tiny manual graph (or a single Koin module) becomes worthwhile to avoid `LocalContext` lookups in composables.

---

## 4. Presentation Layer (Compose + ViewModels)

### State ownership
- `MathXRayApp.kt` owns all top-level state (`subTopInput`, `subBottomInput`, `subStep`, `addTopInput`, `addBottomInput`, `addStep`, `selectedTab`) via `rememberSaveable`. The screens are stateless: they receive `step`, `onStepChange`, and synchronous-reset onChange lambdas from `MathXRayApp`.
- `generateSteps()` and `generateAdditionSteps()` still run inside `remember(topInput, bottomInput) { ... }` blocks in the screens. They are pure and fast.
- A future `ScreenViewModel` per operation (with `SavedStateHandle`) would let unit tests run without Compose instrumentation. Lower priority now that the inputs/step are hoisted and synchronously coordinated.

### Step-reset race resolved
Step is reset synchronously inside each onChange lambda in `MathXRayApp.kt`. The fragile `LaunchedEffect(topInput, bottomInput) { step = 0 }` pattern is gone from both screens. Screens now use `step.coerceIn(0, steps.lastIndex)` defensively, which is a soft guard; the synchronous reset means the index can only ever be valid in practice.

### DisplayState extracted
`SubtractionDisplayState` / `AdditionDisplayState` builders in `domain/` produce the booleans and final-digit values once per screen recomposition. `NumericalView` and `DrawingView` (and their addition cousins) now accept the state as a parameter, eliminating the duplicate derivation.

### LessonScaffold extracted
`SubtractionScreen` and `AdditionScreen` are now thin wrappers around `LessonScaffold` (slot-based: `inputCard`, `numericalView`, `drawingView`, `bottomBar`). Adding a third operation (multiplication, division) is now ~30 lines.

### Hardcoded input bounds resolved
`InputCard` accepts `topMin`, `topMax`, `bottomMin`, `bottomMax` parameters and the screens pass `digitRange.min` / `digitRange.max`. Field-level clamp now matches the active range setting.

### Random generation logic for addition is asymmetric
`MathXRayApp.kt` randomizes addition by picking a `primary` value in `[min, max]` and a `secondary` value in `[max(min/10, 1), max]`, then flips a coin to assign them. The intent (allow the smaller addend to dip below the digit-range minimum) is reasonable, but the asymmetry is undocumented and lives inline. Lift to a domain helper with a clear name and a unit test. **Open.**

### Infinite bounce animation now has an exit transition
Wrapped in `AnimatedVisibility(visible = showWarning, enter = fadeIn(), exit = fadeOut())`. The warning row also carries `Modifier.semantics { liveRegion = LiveRegionMode.Polite }` for TalkBack announcement.

---

## 5. Data Layer

### `SettingsRepository`
- IOException is caught on the cold flow and the repository emits `emptyPreferences()` after logging.
- Settings persisted as stable string tokens (`"system"`, `"light"`, `"dark"`, `"one"`, `"two"`, `"three"`); `ThemeMode.fromToken` / `DigitRange.fromToken` fall back to defaults for unknown tokens.
- Repository is constructor-injected with `DataStore<Preferences>` (Context overload provided), so unit tests can supply a `PreferenceDataStoreFactory.create(...)` instance pointed at a temp file. Round-trip and unknown-token tests cover this in `SettingsRepositoryTest`.

### No repository abstraction for the lesson data
`generateSteps()` and `generateAdditionSteps()` are top-level functions called directly from screens. That is fine for pure functions, but if they ever need to read configuration (e.g. step text from string resources, see section 12) they will become non-pure. A thin `LessonGenerator` interface keeps the door open. **Open, low priority.**

---

## 6. Concurrency & Coroutines

`MathXRayApp.kt` uses `rememberCoroutineScope()` to launch DataStore writes. Each write is wrapped in a try/catch on `IOException` with `Log.w` so failures are no longer silent. A future improvement is to surface them through a `Channel<UiEvent>` rendered as a Snackbar.

`kotlinx-coroutines-core` and `kotlinx-coroutines-test` are now declared explicitly in the version catalog.

---

## 7. Error Handling

- `generateSteps()` and `generateAdditionSteps()` now `require(top in 0..999)` etc.
- `DataStore` cold flow has `.catch { emit(emptyPreferences()) }`.
- `steps.getOrNull(step) ?: steps.first()` fallback removed; the screens use `step.coerceIn(0, steps.lastIndex)` then index normally. Could be tightened to `steps[step]` since the synchronous reset prevents stale indices, but the coerce is cheap insurance.

---

## 8. Testing

### Coverage
- `domain/SubtractionModelTest.kt` (16 tests) covers no-regrouping, regroup-ones, regroup-tens, regroup-both, boundary values, and `require()` guards plus the `digits()` helper.
- `domain/AdditionModelTest.kt` (11 tests) covers no-carry, carry-from-ones, carry-from-tens, chain-carry, sum >= 1000, and `require()` guards.
- `domain/SubtractionDisplayStateTest.kt` (5 tests) covers the booleans and final-digit derivations across stages.
- `domain/AdditionDisplayStateTest.kt` (6 tests) covers carries, stages, and `sum`.
- `data/SettingsRepositoryTest.kt` (7 tests) round-trips each setting, verifies defaults, exercises `resetAll()`, and confirms unknown-token recovery using `PreferenceDataStoreFactory` over a `TemporaryFolder` file.
- `domain/RandomProblemTest.kt` (10 tests, Wave 1) seeds `Random` across 200 seeds per range and checks bounds, non-trivial problems, regroup/carry bias, and the `fitSubtractionToRange` / `fitAdditionToRange` helpers.
- `ui/components/NumFieldInputTest.kt` (10 tests, Wave 1) covers the pure sanitize/commit logic behind `NumField` (below-min intermediate input, empty text, max clamp, blur commit).
- `SubtractionDisplayStateTest` gained 4 tests for `isTenStickSubtracted` / `isTenStickTraded`; `SubtractionModelTest` gained 2 for sequential step numbering.

Total: 73 unit tests, all green (47 before Wave 1; `ExampleUnitTest` scaffold included).

### Open
- **No Compose UI tests beyond the instrumented scaffold.** Worth a few targeted tests: tapping "Advance" advances the step counter; switching tabs preserves per-screen step (the `SaveableStateProvider(key = selectedTab)` in `MathXRayApp.kt` does this - test it); the wide-layout breakpoint switches between stacked and side-by-side at `WindowWidthSizeClass.Medium`. **Open, larger effort.**

---

## 9. Build & Gradle

### R8 / minification enabled
`release { isMinifyEnabled = true; isShrinkResources = true }` is set. `./gradlew assembleRelease` succeeds end-to-end with R8 + resource shrinking + Compose mapping.

### `compileSdk` uses experimental block syntax
`compileSdk { version = release(36) { minorApiLevel = 1 } }` is intentional (AGP 9.x preview API targeting Android 16 Preview SDK extension level 36.1). A short comment in `app/build.gradle.kts` documents this for future contributors.

### Lint warnings
Down from `1 error + 9 warnings` to `0 errors + 2 warnings`:
- `targetSdk = 36`: waiting for stable SDK 37.
- `compileSdk` newer version available (37): preview block intentional.
The Instantiatable false positive (lint cannot resolve `ComponentActivity` superclass on AGP 9.2 preview) is suppressed via `lint { disable += "Instantiatable" }`.

### CI
A GitHub Actions workflow at `.github/workflows/ci.yml` runs `./gradlew lint test` and `assembleDebug` on push and PR to `main`, uploading the lint and test reports as artifacts.

### Version catalog
Now declares `kotlinx-coroutines-core`, `kotlinx-coroutines-test`, and `androidx-lifecycle-viewmodel-compose`. The `kotlin-android` plugin is intentionally absent: AGP 9.0+ has built-in Kotlin support and rejects the explicit plugin with "no longer required for Kotlin support since AGP 9.0".

`kotlinOptions { jvmTarget = "11" }` is set via the AGP 9 idiomatic top-level `kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_11) } }` block.

`org.gradle.parallel` comment removed from `gradle.properties`.

---

## 10. Performance

### `DrawingView` / `DrawingViewAdd` heights flexible
`heightIn(min = 160.dp, max = 280.dp)` (subtract) and `heightIn(min = 200.dp, max = 320.dp)` (add) replace the prior fixed heights, reducing clipping risk on compact landscape phones and wasted whitespace on tall tablets.

### Recomposition scope of `MathXRayApp` and the screens
`MathXRayApp` reads `selectedTab`, four input states, two step states, plus `settings`. Any change recomposes the whole composable, which then dispatches into the `when` block. The current factoring (per-tab screens, `SaveableStateProvider`) keeps inactive tabs idle, so this is acceptable.

`onAdvance`, `onRandomize`, and `onResetDefaults` are wrapped in `remember(...)` with appropriate keys, so child Buttons receive referentially-stable callbacks across recompositions.

### `OnesGrid` / `HundredsGrid` use nested `for` loops
At max digit-range Three this is at most ~30 nodes total; not a concern. If `DigitRange` ever expands to four digits this will need a `Layout` or `LazyVerticalGrid` rewrite.

---

## 11. Security

App still has no network access, no auth, no secrets, no permissions. The DataStore file holds enum tokens and a boolean - no PII, no credentials. `android:allowBackup="true"` remains acceptable. No security action required.

---

## 12. Accessibility & UX

### Resolved
- `LessonPanel` step-status icon has `contentDescription` (`"Step complete"` / `"Step in progress"`, both via `stringResource`).
- "STEP n/m" badge has `Modifier.semantics { contentDescription = "Step ${i+1} of $n" }` so TalkBack reads it as natural language.
- Bouncing warning row has `liveRegion = LiveRegionMode.Polite` for announcement on stage change.
- `NumField` `OutlinedTextField` has a `label` (`"Top"` / `"Bottom"`).
- All static UI strings extracted to `res/values/strings.xml` (app title, tab labels, action labels, view labels, place-value labels, separators, lesson chrome, settings sections, theme/digit labels). The composables call `stringResource(...)`.

### Open
- Step text in `SubtractionModel.kt` and `AdditionModel.kt` is still inline Kotlin string templates, not `strings.xml`, because moving them out would force the domain layer to depend on Android `Context`. A `LessonGenerator` interface in section 5 would solve this; left for future. **Open.**
- **Hardcoded semantic colors.** `DrawingView.kt`, `DrawingViewAdd.kt`, `NumericalView.kt`, `NumericalViewAdd.kt`, `LessonPanel.kt`, and `StrikeThrough.kt` still reference fixed palette colors (`Red500/600`, `Emerald300/500/700`, `Orange300/500/700`, `Blue400/600`, `Indigo500/700`). These do not respond to dark mode. Wave 1 moved the place-column label and divider chrome to `colorScheme.onSurfaceVariant` / `colorScheme.outline`; the manipulative fills (blocks, sticks, dots, strike marks) are intentionally still fixed because they carry meaning and need a deliberate dark palette. Either add dark-mode variants or move toward `MaterialTheme.colorScheme.tertiaryContainer` etc. for the educational palette. **Open, design work.**
- Small Info icon next to section headers in `NumericalView.kt` and `DrawingView.kt` is decorative - `null` is correct, though grouping the Row with `Modifier.semantics(mergeDescendants = true) { }` would clean up reading order.

### Large-screen / foldable handling
`LessonScaffold` switches between stacked and side-by-side at `WindowWidthSizeClass.Medium`. Bottom-bar `LessonPanel` inside a `Scaffold` is correct.

### Dynamic-color toggle is user-visible
`SettingsScreen` exposes a "Dynamic color" toggle. Users who hit poor contrast can disable it. Worth documenting in the README.

---

## 13. Code Quality

### Resolved
- `colors.xml` legacy entries (`purple_*`, `teal_*`, `black`, `white`) deleted.
- `themes.xml` minimal theme retained as-is; the comment about its purpose is still pending.
- `UNKNOWN_DIGIT = "?"` constant in `NumericalView.kt`, used by both `NumericalView` and `NumericalViewAdd`.
- `BorderStroke` import added to `NumericalView.kt`; FQN dropped.
- `BigDigit`, `SmallLabel`, `PlaceColumnLabel` text styles moved to `ui/theme/MathTypography.kt`; all four view files use the shared instances.
- `DiagonalTick` renamed to `StrikeBar` (still draws a horizontal bar; the misleading-as-diagonal comment is gone). Could still be rewritten to draw a true diagonal via `Canvas` if desired, but the name no longer lies.

### Open
- `Slot` parameter named `width` is actually a fixed width. `NumericalView.kt`/`NumericalViewAdd.kt` `Slot(width: Dp, height: Dp = 22.dp, content: ...)` applies `Modifier.width(width)`. The name is fine, but a `// fixed width` comment or rename to `slotWidth` would help.
- `InputCard`'s `bottomMax: Int = top` default still defaults to subtraction semantics. Convenient for `SubtractionScreen` but every caller must remember to pass appropriate bounds for addition. Consider two named factories: `SubtractionInputCard` and `AdditionInputCard`, or a single composable that takes a sealed `OperandConstraint` parameter. **Open, low priority.**

---

## 14. Assets

### Launch icon is the Android Studio default
`app/src/main/res/mipmap-*/ic_launcher.{webp,png}` are the unmodified Android Studio template icons (green Android-head). The app deserves a custom launcher icon that reflects the "Math X-Ray" brand: e.g. an X-ray-style outline of stacked digits, or a translucent hundreds-block / ones-dot motif aligned with the in-app illustrations. Provide both adaptive (foreground + background drawable) and legacy raster fallbacks at the standard mdpi/hdpi/xhdpi/xxhdpi/xxxhdpi densities, plus a monochrome layer for Android 13+ themed icons. **Open, asset work.**

---

## 15. Quick Wins vs. Larger Refactors

### Legend: Effort S = < 1 hour, M = half day, L = 1+ days | Priority P0 = critical, P1 = important, P2 = nice-to-have

| # | Issue | File(s) | Effort | Priority | Status |
|---|---|---|---|---|---|
| 1 | Enable R8/minification in release build | `app/build.gradle.kts` | S | P0 | Resolved |
| 2 | Add `contentDescription` to step-status icon | `LessonPanel.kt` | S | P0 | Resolved |
| 3 | Fix `data` -> `ui` package dependency | `data/SettingsRepository.kt`, `domain/Settings.kt` | S | P0 | Resolved |
| 4 | Add `.catch { emit(emptyPreferences()) }` to DataStore flow | `data/SettingsRepository.kt` | S | P0 | Resolved |
| 5 | Delete unused legacy colors in `colors.xml` | `res/values/colors.xml` | S | P1 | Resolved |
| 6 | Set Kotlin `jvmTarget = "11"` (AGP 9 DSL) | `app/build.gradle.kts` | S | P1 | Resolved |
| 7 | ~~Declare `kotlin-android` plugin explicitly~~ | n/a | S | P1 | Stale: AGP 9.0+ rejects explicit plugin |
| 8 | Fix step-reset race | `SubtractionScreen.kt`, `AdditionScreen.kt`, `MathXRayApp.kt` | S | P1 | Resolved |
| 9 | Stabilize `onAdvance` / `onRandomize` lambdas with `remember(...)` | `SubtractionScreen.kt`, `AdditionScreen.kt`, `MathXRayApp.kt` | S | P1 | Resolved |
| 10 | Plumb `DigitRange` into `InputCard` | `InputCard.kt`, `MathXRayApp.kt` | S | P1 | Resolved |
| 11 | Add `require()` guards | `domain/SubtractionModel.kt`, `domain/AdditionModel.kt` | S | P1 | Resolved |
| 12 | Persist `ThemeMode` and `DigitRange` as stable string tokens | `data/SettingsRepository.kt` | S | P1 | Resolved |
| 13 | Add unit tests for domain layer | `app/src/test/.../domain/` | M | P1 | Resolved |
| 14 | Add `label` parameter to `NumField` | `InputCard.kt` | S | P1 | Resolved |
| 15 | Add `liveRegion = Polite` to bouncing warning | `LessonPanel.kt` | S | P1 | Resolved |
| 16 | Wrap warning Row in `AnimatedVisibility` | `LessonPanel.kt` | S | P2 | Resolved |
| 17 | Extract UI strings to `strings.xml` | All composables | M | P1 | Resolved (chrome strings); domain step text still inline |
| 18 | Hoist screen state to ViewModels with `SavedStateHandle` | `MathXRayApp.kt`, screens | M | P1 | Open (mostly mitigated by current hoisting) |
| 19 | Extract `SubtractionDisplayState` / `AdditionDisplayState` | `domain/`, view files | M | P1 | Resolved |
| 20 | Factor `LessonScaffold` composable | `ui/components/LessonScaffold.kt` | M | P2 | Resolved |
| 21 | Replace fixed `height(180.dp)` in `DrawingView`/`DrawingViewAdd` with `heightIn(min, max)` | `DrawingView.kt`, `DrawingViewAdd.kt` | S | P2 | Resolved |
| 22 | Add Compose UI tests for tab switching, advance, layout breakpoint | `androidTest/` | L | P1 | Open |
| 23 | Add `SettingsRepository` round-trip tests | `app/src/test/.../data/` | M | P1 | Resolved |
| 24 | Surface DataStore write failures (log or Snackbar) | `MathXRayApp.kt`, `data/SettingsRepository.kt` | S | P2 | Resolved (log; Snackbar still future) |
| 25 | Remove `org.gradle.parallel` comment noise | `gradle.properties` | S | P2 | Resolved |
| 26 | Add `kotlinx-coroutines-core`, `kotlinx-coroutines-test`, `lifecycle-viewmodel-compose` to version catalog | `gradle/libs.versions.toml` | S | P2 | Resolved |
| 27 | Extract `UNKNOWN_DIGIT = "?"` constant | `NumericalView.kt`, `NumericalViewAdd.kt` | S | P2 | Resolved |
| 28 | Drop FQN `BorderStroke` | `NumericalView.kt` | S | P2 | Resolved |
| 29 | Rename `DiagonalTick` to `StrikeBar` | `DrawingView.kt` | S | P2 | Resolved |
| 30 | Share `BigDigit` / `SmallLabel` / `PlaceColumnLabel` text styles | `ui/theme/MathTypography.kt` | S | P2 | Resolved |
| 31 | Add CI lint workflow | `.github/workflows/ci.yml` | S | P1 | Resolved |
| 32 | Map hardcoded semantic colors to dark-mode variants | `DrawingView.kt`, `DrawingViewAdd.kt`, `NumericalView.kt`, `ui/theme/Color.kt` | M | P2 | Partial: column chrome themed in `1276758`; manipulative fills still fixed |
| 33 | Document `compileSdk` preview-block syntax | `app/build.gradle.kts` | S | P2 | Resolved |
| 34 | Document `Slot` `width` parameter or rename to `slotWidth` | `NumericalView.kt`, `NumericalViewAdd.kt` | S | P2 | Open |
| 35 | Reshape `InputCard` API (`SubtractionInputCard` / `AdditionInputCard` or sealed `OperandConstraint`) | `InputCard.kt`, screens | S | P2 | Open |
| 36 | Lift addition-randomize logic to a domain helper with a unit test | `MathXRayApp.kt`, `domain/` | S | P2 | Resolved (helper landed with #44; tests added in `46be999`) |
| 37 | Replace generic Android Studio launcher icon with a custom Math X-Ray launch icon (adaptive foreground + background drawable, monochrome layer for themed icons, mdpi-xxxhdpi raster fallbacks) | `app/src/main/res/mipmap-*` | M | P1 | Open |
| 38 | Surface DataStore write failures in UI (Snackbar via `Channel<UiEvent>`) | `MathXRayApp.kt`, screens | M | P2 | Open |
| 39 | Add `LessonGenerator` interface to keep step text source pluggable (enables future `strings.xml` extraction of domain step text) | `domain/`, screens | M | P2 | Open |
| 40 | Bump `targetSdk` (and stable `compileSdk`) to 37 once Android 17 stable lands | `app/build.gradle.kts` | S | P2 | Open |

### Open (found in Wave 1, not fixed)

| # | Issue | File(s) | Effort | Priority | Status |
|---|---|---|---|---|---|
| 56 | `CLAUDE.md` and `README.md` "Known Issues" / architecture sections are stale (list resolved items such as `isMinifyEnabled = false`, missing `data/` package, "Three packages") | `CLAUDE.md`, `README.md` | S | P2 | Open |
| 57 | Settings -> About shows hardcoded `APP_VERSION = "1.0.0"` while `versionName` is `"1.0"`; read it from `PackageManager` or enable `buildConfig` and use `BuildConfig.VERSION_NAME` | `ui/screens/SettingsScreen.kt`, `app/build.gradle.kts` | S | P2 | Open |
| 58 | Lint `IconDuplicates`: `ic_launcher.webp` and `ic_launcher_round.webp` are byte-identical in all five densities; drop the round rasters or point the round alias at the same file | `app/src/main/res/mipmap-*` | S | P2 | Open |
| 59 | `ExampleUnitTest` / `ExampleInstrumentedTest` template scaffolds still present and counted in test totals | `app/src/test/`, `app/src/androidTest/` | S | P2 | Open |
| 60 | `NumField` focus-loss commit (below-min text raised to min, empty text restored) has no automated coverage; needs a Compose UI test (folds into #22) | `ui/components/InputCard.kt`, `androidTest/` | M | P2 | Open |
| 61 | Lint report now lists 18 issues, all informational: `GradleDependency` / `NewerVersionAvailable` / `AndroidGradlePluginVersion` (newer library versions), `OldTargetApi`, and #58. Re-baseline the "0 errors + 2 warnings" claim in section 9 when dependencies are next bumped | `gradle/libs.versions.toml` | S | P2 | Open |

### Resolved in Wave 1 (2026-09-12)

| # | Issue | File(s) | Effort | Priority | Status |
|---|---|---|---|---|---|
| 51 | **P0** `NumField` could not be edited below the range minimum: since #10 plumbed `digitRange.min`, every keystroke was clamped, so in Hard mode deleting a digit snapped to `100` and typing was truncated; the clear icon reset to `min` and had the same problem. Field now owns its text; below-min/empty input is intermediate and committed on focus loss (IME Done clears focus) | `ui/components/InputCard.kt`, new `ui/components/NumFieldInput.kt` | S | P0 | Resolved `0f56a9d` |
| 52 | Subtraction step titles hardcoded `1.`-`5.`, so a no-regroup lesson read `1., 2., 4.` next to "Step 3 of 3" | `domain/SubtractionModel.kt` | S | P1 | Resolved `a5e7fa4` |
| 53 | `DrawingView.TensRow` crossed out `bottom.tens + 1` sticks when no ones-trade happened (`i <= subtract`); predicate extracted to `SubtractionDisplayState.isTenStickSubtracted` and tested | `domain/SubtractionDisplayState.kt`, `ui/components/DrawingView.kt` | S | P1 | Resolved `76dbbfb` |
| 54 | Range change clamped operands into degenerate problems (423-156 -> 9-9 in Easy, 99-99 in Medium) and, because the effect ran against default settings before DataStore emitted, discarded a restored 1-/2-digit problem on every activity recreation. Now waits for the first emission and calls `fitSubtractionToRange` / `fitAdditionToRange` | `ui/MathXRayApp.kt`, `domain/RandomProblem.kt` | S | P1 | Resolved `46be999` |
| 55 | `UseOfNonLambdaOffsetOverload` lint on the shake offset | `ui/components/InputCard.kt` | S | P2 | Resolved `a334851` |

Note: rows 51-55 above reuse numbers already used by section 16's table (41-55). Treat section-16 numbers as the emulator-walkthrough series and these as the Wave 1 series; new work should continue from #62.

### Resolved since previous report (2026-04-27 -> 2026-04-28)
- R8 + resource shrinking enabled on release.
- `data` no longer imports from `ui` (enums moved to `domain/Settings.kt`).
- DataStore flow has `.catch` + `Log.w`; writes wrapped in try/catch.
- `ThemeMode` / `DigitRange` persisted as stable string tokens.
- `kotlinOptions` set via AGP 9 idiomatic block.
- `colors.xml` legacy entries deleted.
- `gradle.properties` parallel comment removed.
- Version catalog gained `kotlinx-coroutines-core`, `kotlinx-coroutines-test`, `lifecycle-viewmodel-compose`.
- Step-icon `contentDescription`, NumField `label`, warning `liveRegion`, warning `AnimatedVisibility`, step-progress `semantics`, all wired up; all chrome strings localized to `strings.xml`.
- `require()` guards on both step generators.
- Step-reset race resolved by hoisting `step` into `MathXRayApp` and resetting synchronously in onChange lambdas.
- `onAdvance`, `onRandomize`, `onResetDefaults` wrapped in `remember(...)`.
- `InputCard` accepts `topMin`/`topMax`/`bottomMin`/`bottomMax`.
- `SubtractionDisplayState` / `AdditionDisplayState` extracted; views accept the state.
- `LessonScaffold` factored; screens are now thin wrappers.
- `heightIn(min, max)` replaces fixed heights in both drawing views.
- `BigDigit`, `SmallLabel`, `PlaceColumnLabel` shared in `ui/theme/MathTypography.kt`.
- `UNKNOWN_DIGIT` constant; FQN `BorderStroke` import dropped; `DiagonalTick` -> `StrikeBar`.
- 45 unit tests added across `domain/` and `data/`; all green.
- GitHub Actions CI workflow runs lint + test + build on push and PR.
- Lint suppression for the `Instantiatable` false positive (AGP 9.2 preview cannot resolve `ComponentActivity` superclass).

---

## 16. Emulator Walkthrough Findings (2026-04-28)

Captured from a live `android` CLI session driving a Pixel 8 API 34 emulator. Steps exercised: full 5-step subtraction lesson on 423-156, switch to Add tab, switch to Settings tab, swap to Light theme, swap range to 1-digit, hit Random twice, then restore Dark + 3-digit.

### Bugs

- **Light-theme status bar icons invisible.** Status bar background switches to white but the system icons stay light. Need `WindowCompat.getInsetsController(window, decor).isAppearanceLightStatusBars = true` driven by the active `ThemeMode` so dark icons are drawn on the light surface. Repro: Settings -> Theme -> Light, observe top inset goes blank. **Open, P1.**
- **Lesson narration ignores `DigitRange`.** In 1-digit mode the panel still reads "We draw the top number: 0 Hundreds, 0 Tens, and 9 Ones." That phrasing is pedagogically wrong for a 9-9 problem - it teaches a child that single digits have hundreds and tens. `SubtractionModel.generateSteps` / `AdditionModel.generateAdditionSteps` should accept the active `DigitRange` (or be parameterized by an "active places" set) and emit narration that omits empty place values. Couples to issue #39 (`LessonGenerator` interface). **Open, P1.**
- **`HUNDREDS` and `TENS` columns render empty in 1-digit mode.** `DrawingView` / `DrawingViewAdd` always draw three labelled columns. In 1-digit mode roughly two-thirds of the proof area is dead space with column headers but no contents. Hide unused place-value columns (or collapse to a single Ones column) when `digitRange == DigitRange.One`; same for 2-digit hiding hundreds. **Open, P1.**
- **Random can produce trivial / pedagogically poor problems.** Subtraction Random landed on 9 - 9 = 0 in 1-digit mode (no regrouping path, zero answer). Generator should bias toward instructive problems: `top > bottom`, distinct digits, and at least one regrouping case when range >= 2-digit. Lift to a domain helper (already tracked partially as issue #36 for addition asymmetry; extend to subtraction with the same treatment + tests). **Open, P2.**
- **Initial Random values appear deterministic across cold launches.** Both first opens of the Subtract tab showed 423 - 156. Worth verifying the seed is `Random.Default` (or `SecureRandom`) rather than a fixed seed; if intentional for first-launch demo, leave a one-line comment. **Open, P2.**

### UX polish

- **Bottom-nav bar lacks a top divider in either theme.** Tabs visually float against the surface. A single 1.dp divider at the top of the `NavigationBar` (or a small elevation tonal-elevation) would anchor it.
- **Step-counter pill ("1 / 5") is small and low-contrast against the violet step header.** Increase pill background opacity or bump the typography weight; current rendering is hard to read at arm's length on a phone.
- **All advance buttons share the same primary purple.** "Check the Ones", "Ungroup Tens", "Ungroup Hundreds", "Check the Tens", "Finish Subtraction" all read identically at a glance. Color-code (or icon-code) by step kind: regroup vs. compute vs. finish. Helps a learner skim where they are.
- **Numerical View shows three large `?` glyphs before the lesson starts.** A child may parse this as "I don't know". Replace with soft underscores (`___`) or empty bordered slots; reveal each digit as the corresponding step completes.
- **App-bar wastes vertical space.** "Math X-Ray" + mode subtitle ("Subtraction" / "Addition" / "Settings") could collapse to a single line on phones, freeing pixels for the proof drawing on compact heights.
- **Settings -> About card is a stub.** Just version + tagline. Add a privacy-policy link, third-party licenses entry, and a small icon to make the card feel like real content.
- **Number-range chip labels are mechanical.** "1-digit / 2-digit / 3-digit" reads like a developer setting; this is a child-facing app. Consider "Easy / Medium / Hard" with the digit count as small caption text.
- **Inputs lack affordances.** Top/Bottom `OutlinedTextField`s have no clear (x) button, no keyboard auto-popup on first focus, no visible feedback when the user types beyond `digitRange.max` (the field clamps silently). Add a trailing clear icon and a brief shake / red border when input is clamped.
- **No haptic or audio feedback on Advance.** A subtle `HapticFeedbackType.LongPress` on each step transition (and a small chime on Finish) would lift engagement for the target audience.

### Quick Wins (extending Section 15 table numbering)

| #  | Issue                                                                                         | File(s)                                                                | Effort | Priority | Status |
|----|-----------------------------------------------------------------------------------------------|------------------------------------------------------------------------|--------|----------|--------|
| 41 | Drive `isAppearanceLightStatusBars` from `ThemeMode`                                          | `ui/theme/Theme.kt`                                                    | S      | P1       | Resolved |
| 42 | Pass `DigitRange` (or active-places set) into step generators; omit empty places in narration | `domain/SubtractionModel.kt`, `domain/AdditionModel.kt`, screens       | M      | P1       | Resolved |
| 43 | Hide unused place-value columns in `DrawingView` / `DrawingViewAdd` for 1- and 2-digit ranges | `ui/components/DrawingView.kt`, `ui/components/DrawingViewAdd.kt`, screens | S      | P1       | Resolved |
| 44 | Bias Random generator toward instructive problems (top>bottom, regroup at least once)         | `MathXRayApp.kt`, new `domain/RandomProblem.kt`                        | S      | P2       | Resolved |
| 45 | Verify Random seed is non-deterministic across cold launches                                  | `MathXRayApp.kt`                                                       | S      | P2       | Resolved |
| 46 | Add top divider / tonal elevation to `NavigationBar`                                          | `ui/MathXRayApp.kt`                                                    | S      | P2       | Resolved |
| 47 | Increase contrast on step-counter pill                                                        | `ui/components/LessonPanel.kt`                                         | S      | P2       | Resolved |
| 48 | Color- or icon-code advance buttons by step kind                                              | `ui/components/LessonPanel.kt`, `domain/SubtractionModel.kt`           | S      | P2       | Resolved |
| 49 | Replace placeholder `?` digits with empty slots; reveal as steps progress                     | `ui/components/NumericalView.kt`, `ui/components/NumericalViewAdd.kt`  | M      | P2       | Resolved |
| 50 | Collapse app-bar title + subtitle to one line on compact heights                              | `ui/MathXRayApp.kt`                                                    | S      | P2       | Resolved |
| 51 | Flesh out Settings -> About (privacy link, OSS licenses, icon)                                | `ui/screens/SettingsScreen.kt`                                         | S      | P2       | Resolved |
| 52 | Reword `DigitRange` chips to learner-friendly labels                                          | `res/values/strings.xml`, `ui/screens/SettingsScreen.kt`               | S      | P2       | Resolved |
| 53 | Add trailing clear icon + clamp feedback to `NumField`                                        | `ui/components/InputCard.kt`                                           | S      | P2       | Resolved |
| 54 | Haptic on Advance (LongPress on Finish/loop, TextHandleMove on regular advance)               | `ui/components/LessonPanel.kt`                                         | S      | P2       | Resolved |
| 55 | Equals-bar invisible in dark theme (hardcoded `Slate800` matched dark surface)                | `ui/components/NumericalView.kt`, `ui/components/NumericalViewAdd.kt`  | S      | **P1**   | Resolved |

---

## 17. Next-session resume block (after Wave 1, 2026-09-12)

**State of `main`:** `./gradlew assembleDebug testDebugUnitTest lint` is green. 73 unit tests, 0 failures. Lint: 0 errors, 18 informational issues (see #61). No uncommitted changes. Wave numbering started at Wave 1 in this session; the next session is **Wave 2**.

**What Wave 1 did:** fixed the P0 uneditable `NumField` (0f56a9d), sequential subtraction step titles (a5e7fa4), the extra crossed-out tens stick (76dbbfb), range-change / recreation problem loss (46be999), themed the drawing-view column chrome (1276758), and the offset-lambda lint (a334851).

**Suggested Wave 2 picks, in order:**
1. **#22 Compose UI tests** (P1, L). The device is shared and emulators are off-limits, so keep it to a handful of `createComposeRule` tests and run them only once: Advance increments the badge; tab switch preserves per-tab step; `NumField` blur commit (#60). `ui-test-junit4` and `ui-test-manifest` are already declared.
2. **#18 ViewModels with `SavedStateHandle`** (P1, M). `MathXRayApp.kt` still owns seven `rememberSaveable` fields plus the DataStore write lambdas; a `LessonViewModel` per operation would make the range-fit and randomize logic unit-testable without Compose. `lifecycle-viewmodel-compose` is in the catalog but not yet a dependency.
3. **#32 remaining palette** (P2, M): manipulative fills in `DrawingView*`, `NumericalView*`, `LessonPanel`, `StrikeThrough` (see section 12 for the file list).
4. Quick wins #56-#59 (docs refresh, About version, duplicate icons, scaffold tests).

**Gotchas for the next session:**
- Build times on the shared machine ranged from 20 s (warm daemon) to 14 min (cold daemon under load). Run `assembleDebug testDebugUnitTest lint` in one invocation.
- `NumField` deliberately does not call `onChange` for below-min or empty text; the lesson keeps the previous problem until focus leaves. Do not "fix" this back to per-keystroke clamping.
- `MathXRayApp` collects settings with `initial = null`; anything keyed on `digitRange` that must not run against defaults should key on `loadedSettings?.digitRange` like the range-fit effect does.
- Table numbering in section 15/16 collides (see the note under "Resolved in Wave 1"); continue from #62.
