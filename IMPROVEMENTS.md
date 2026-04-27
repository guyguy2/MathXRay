# MathXRay - Codebase Improvement Report

_Last refreshed: 2026-04-27 against current `main` source tree._

---

## 1. Project Overview

MathXRay is an Android education app that teaches step-by-step subtraction and addition with regrouping/carrying for early-grade learners. Users pick an operation from a bottom navigation bar (Subtract / Add / Settings), enter or randomize two numbers, and tap "Advance" to walk through 3-5 lesson steps. Each lesson screen shows two synchronized views: a numerical "long-arithmetic" view that animates crossed-out digits and carry numerals, and a visual "X-Ray proof drawing" view using hundreds-blocks, tens-sticks, and ones-dots. A Settings screen persists theme mode (system/light/dark), dynamic-color toggle, and a 1-/2-/3-digit range selector via Jetpack DataStore Preferences.

The tech stack is Kotlin 2.3.21, Jetpack Compose (BOM 2026.04.01), Material 3 with optional dynamic color, Window Size Class for tablet/foldable layout switching, and `androidx.datastore.preferences` (1.2.1) for settings persistence. Single `:app` module; AGP 9.2.0 with the preview `compileSdk { release(36) { minorApiLevel = 1 } }` syntax. No KMP, no backend, no Room, no DI framework.

---

## 2. Architecture & Module Structure

### Current state
Single-module monolith with four packages under `com.happypuppy.mathx_ray`:
- `data/` - `SettingsRepository.kt` wraps a `DataStore<Preferences>` and exposes a `Flow<AppSettings>` plus suspend setters
- `domain/` - `SubtractionModel.kt` (`Stage`, `SubtractionStep`, `Digits`, `digits()`, `generateSteps()`) and `AdditionModel.kt` (`AdditionStage`, `AdditionStep`, `generateAdditionSteps()`)
- `ui/` - `MathXRayApp.kt` (root scaffold + tab routing), `SettingsState.kt` (`ThemeMode`, `DigitRange` enums)
- `ui/screens/` - `SubtractionScreen.kt`, `AdditionScreen.kt`, `SettingsScreen.kt`
- `ui/components/` - `InputCard`, `NumericalView`, `DrawingView`, `NumericalViewAdd`, `DrawingViewAdd`, `LessonPanel`, `StrikeThrough`
- `ui/theme/` - color, type, theme

### Issues

**`data/SettingsRepository.kt` depends on `ui/SettingsState.kt`.** `SettingsRepository.kt:10-11` imports `com.happypuppy.mathx_ray.ui.DigitRange` and `com.happypuppy.mathx_ray.ui.ThemeMode`. The data layer should not depend on the UI layer. Move these enums to `domain/` (or a new `model/` package) so the dependency direction is `ui -> data -> domain`.

**No `kotlin-android` plugin declared** (`app/build.gradle.kts:1-4`). The `kotlin-compose` plugin handles Compose compiler injection, but the base `org.jetbrains.kotlin.android` plugin is conspicuously absent. Android Studio's Kotlin plugin resolution pulls it in transitively through AGP today, but relying on that is fragile; declare it explicitly.

```kotlin
// app/build.gradle.kts - add to plugins block
alias(libs.plugins.kotlin.android)
```

and in `gradle/libs.versions.toml`:
```toml
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
```

**`kotlinOptions { jvmTarget }` not set** (`app/build.gradle.kts:33-36`). `compileOptions` sets Java source/target to 11, but the corresponding Kotlin JVM target is not pinned. Add:

```kotlin
kotlinOptions {
    jvmTarget = "11"
}
```

**`org.gradle.parallel` commented out** (`gradle.properties:13`). Single module so no benefit yet, but the dangling comment is misleading. Remove or enable.

**`kotlin` plugin alias missing from `libs.versions.toml` `[plugins]`** for `kotlin.android`. Only `android-application` and `kotlin-compose` exist (`gradle/libs.versions.toml:32-34`).

**No convention plugin / `build-logic` module.** Not needed at this scale, but worth a one-line README/comment so contributors know where shared build config will go when a second module appears.

---

## 3. Dependency Injection

No DI container (Koin/Hilt/manual). `SettingsRepository` is instantiated inline inside `MathXRayApp` via `remember(context) { SettingsRepository(context.applicationContext) }` (`MathXRayApp.kt:50`). Acceptable at current scope, but if a second repository or a ViewModel is added, a tiny manual graph (or a single `koin` module) becomes worthwhile to avoid `LocalContext` lookups in composables.

---

## 4. Presentation Layer (Compose + ViewModels)

### No ViewModel - state lives directly in composables

Top-level state (`subTopInput`, `subBottomInput`, `addTopInput`, `addBottomInput`, `selectedTab`) is owned by `MathXRayApp` via `rememberSaveable` (`MathXRayApp.kt:58-62`). Each screen owns its own `step` (`SubtractionScreen.kt:39`, `AdditionScreen.kt:39`). `generateSteps()` / `generateAdditionSteps()` run inside `remember(topInput, bottomInput) { ... }` blocks inside the screen composables (`SubtractionScreen.kt:41`, `AdditionScreen.kt:41`), so domain logic still runs on the recomposition clock. The functions are pure and fast today, but hoisting to a tiny `ScreenViewModel` per operation would let unit tests run without Compose instrumentation and would decouple state restoration from `rememberSaveable`.

```kotlin
// Sketch
class SubtractionViewModel(handle: SavedStateHandle) : ViewModel() {
    var step by mutableIntStateOf(handle["step"] ?: 0)
        private set
    fun onInputsChanged() { step = 0 }
    fun advance(total: Int) { step = if (step < total - 1) step + 1 else 0 }
}
```

### `LaunchedEffect` for step reset is racy - now in *two* screens

`SubtractionScreen.kt:43` and `AdditionScreen.kt:43` both reset `step = 0` in a `LaunchedEffect(topInput, bottomInput)`. The effect fires asynchronously, so for one frame after the user changes a number the previous `step` value still indexes into the new `steps` list. The `steps.getOrNull(step) ?: steps.first()` fallback at `SubtractionScreen.kt:47` and `AdditionScreen.kt:47` masks this race.

Fix: reset `step` synchronously inside the `onTopChange`/`onBottomChange` lambdas (or inside ViewModel setters). Currently the change lambdas live one level up in `MathXRayApp.kt:183-198`, so the reset has to be plumbed via a callback or moved entirely into the screens.

```kotlin
// Current (SubtractionScreen.kt)
LaunchedEffect(topInput, bottomInput) { step = 0 }

// Better - have MathXRayApp pass down a key that bumps when inputs change,
// or move ownership of (top, bottom, step) into a single state holder.
```

### Duplicate state computation in `NumericalView`, `DrawingView`, and now their addition cousins

`NumericalView.kt:61-71` and `DrawingView.kt:65-72` independently re-derive the same six booleans (`needsUngroupOnes`, `ungroupedOnes`, `currentT`, `needsUngroupTens`, `ungroupedTens`, `showResult`) plus `finalOnes`/`finalTens`/`finalHundreds` from the same `(top, bottom, stage)` triple. The new `NumericalViewAdd` / `DrawingViewAdd` files almost certainly do the same with carry flags. Extract a `SubtractionDisplayState` (and parallel `AdditionDisplayState`) builder in `domain/` and pass it to both views:

```kotlin
data class SubtractionDisplayState(
    val top: Digits, val bottom: Digits,
    val needsUngroupOnes: Boolean, val ungroupedOnes: Boolean,
    val currentT: Int,
    val needsUngroupTens: Boolean, val ungroupedTens: Boolean,
    val showResult: Boolean,
)
fun subtractionDisplayState(top: Int, bottom: Int, stage: Stage): SubtractionDisplayState { ... }
```

### Hardcoded input bounds vs. `DigitRange` setting

`InputCard.kt:51,57` clamps via `coerceIn(1, 999)` and `coerceIn(0, bottomMax)` with `bottomMax: Int = top` (or `999` for addition, see `AdditionScreen.kt:78`). `MathXRayApp.kt:184-197` clamps onChange to `digitRange.max`. The `DigitRange` enum defines `min`/`max` (`SettingsState.kt:9-13`), but `InputCard` is unaware of the active range and re-applies the legacy `1..999` bound, so a user who picks "1-digit" can still type 999 directly into the field before `MathXRayApp`'s outer onChange clamps it back. Plumb `DigitRange` (or just `min`/`max`) into `InputCard` so the field-level clamp matches the active range.

Also: `MathXRayApp.kt:70-76` uses `LaunchedEffect(digitRange)` to coerce existing inputs when the range narrows. That works, but it relies on the same async-effect pattern criticised above.

### Random generation logic for addition is asymmetric

`MathXRayApp.kt:96-107` randomizes addition by picking a `primary` value in `[min, max]` and a `secondary` value in `[max(min/10, 1), max]`, then flips a coin to assign them. The intent (allow the smaller addend to dip below the digit-range minimum) is reasonable, but the asymmetry is undocumented and lives inline. Lift to a domain helper with a clear name and a unit test.

### Per-screen state holder duplication

`SubtractionScreen.kt:38-95` and `AdditionScreen.kt:38-95` are near-identical scaffolds: `step` state + `LaunchedEffect` reset + `onAdvance` + `Scaffold { LessonPanel(...) }` + wide/narrow `NumericalView*`/`DrawingView*` rendering. Factor a `LessonScaffold<TStep>` composable that takes the step list and the two view composables as slot lambdas. This will pay back the next time a third operation (multiplication?) is added.

### Infinite bounce animation has no exit transition

`LessonPanel.kt:158-176` creates `rememberInfiniteTransition` inside `if (showWarning)`. When the stage changes away from `UngroupOnes` the warning Row simply disappears mid-bounce. Wrap in `AnimatedVisibility` with an explicit `exit = fadeOut()` for a graceful disappearance.

---

## 5. Data Layer

### `SettingsRepository` is sound but has minor issues

`SettingsRepository.kt:27-52` exposes a `Flow<AppSettings>` mapped from `DataStore<Preferences>` plus three suspend setters and a `resetAll()`. This is the canonical DataStore pattern. Specifics:

- **No IOException handling** on the cold flow. If the preferences file is corrupted, the flow will throw to the collector, blowing up `MathXRayApp`. Wrap with `.catch { emit(emptyPreferences()) }` per the official DataStore guide.
- **Settings deserialization is silently lenient** (`SettingsRepository.kt:31-33` uses `getOrNull(...) ?: default`). That is fine for ordinal-based serialization, but it hides corruption. If a write fails mid-flight, the next read silently reverts. Worth a debug log at minimum.
- **`AppSettings` lives in the `data` package** but transitively pulls in UI enums (`ThemeMode`, `DigitRange`). See section 2 - these enums belong below the data layer.
- **Ordinal-based persistence** (`mode.ordinal`, `range.ordinal`) is fragile: reordering enum values silently invalidates stored prefs across releases. Persist a stable `String` token (e.g. `"system" / "light" / "dark"`) instead.

### No repository abstraction for the lesson data

`generateSteps()` and `generateAdditionSteps()` are top-level functions called directly from screens. That is fine for pure functions, but if they ever need to read configuration (e.g. step text from string resources, see section 12) they will become non-pure. A thin `LessonGenerator` interface keeps the door open.

---

## 6. Concurrency & Coroutines

`MathXRayApp.kt:51` now uses `rememberCoroutineScope()` to launch DataStore writes (`scope.launch { settingsRepo.setThemeMode(mode) }`, lines 201-205,113). The scope is composition-bound, so cancellations on tab change or recomposition are safe. Two notes:

- **Fire-and-forget writes have no error handling.** `setThemeMode` / `setDynamicColor` / `setDigitRange` are `suspend` and can throw `IOException` if the prefs file is unwritable. Currently any failure is silent. Either log inside the repository or surface via a `Channel<UiEvent>` that the screen displays as a `Snackbar`.
- **`onResetDefaults`** (`MathXRayApp.kt:112-118`) launches `settingsRepo.resetAll()` and then synchronously resets the inputs. The two are not ordered; if `resetAll()` is slow the user could see inputs reset before the theme reverts. Acceptable in practice but worth noting.

`kotlinx-coroutines` is pulled in transitively via DataStore but is not declared in the version catalog. Add an explicit `kotlinx-coroutines-core` entry so a future ViewModel/test does not have to figure out which transitive version it gets.

---

## 7. Error Handling

### No validation at the domain boundary

`generateSteps()` (`SubtractionModel.kt:20`) assumes `top > bottom` and that both fit in 3 digits. `generateAdditionSteps()` (`AdditionModel.kt:12`) assumes 3-digit operands - it has no special case for sums >= 1000 (see `AdditionModel.kt:55`, which casually mentions "carry to the Thousands"). The UI clamps via `coerceIn` but the functions silently produce nonsense for invalid input. Add `require` guards:

```kotlin
fun generateSteps(top: Int, bottom: Int): List<SubtractionStep> {
    require(top in 0..999) { "top must be 0-999, was $top" }
    require(bottom in 0..top) { "bottom must be 0..top, was $bottom" }
    ...
}

fun generateAdditionSteps(top: Int, bottom: Int): List<AdditionStep> {
    require(top in 0..999 && bottom in 0..999) { "operands must be 0-999" }
    ...
}
```

### `steps.getOrNull(step) ?: steps.first()` is a silent fallback

`SubtractionScreen.kt:47` and `AdditionScreen.kt:47` both swallow out-of-range indices. Once the step-reset race in section 4 is fixed, these guards can become a hard `steps[step]`.

### `DataStore` reads have no fallback

See section 5 - missing `.catch { emit(emptyPreferences()) }`.

---

## 8. Testing

### Still near-zero coverage

The only tests are the generated scaffolding:
- `app/src/test/java/com/happypuppy/mathx_ray/ExampleUnitTest.kt` - asserts `2 + 2 == 4`
- `app/src/androidTest/java/com/happypuppy/mathx_ray/ExampleInstrumentedTest.kt` - asserts the package name

Neither test exercises any app code. The `gradle test --tests` command in `CLAUDE.md` references a `SubtractionModelTest` that does not yet exist.

### High-value, easy unit tests for the domain layer

`generateSteps()` and `generateAdditionSteps()` are pure - ideal for fast JUnit tests.

| Operation | Case | Example |
|---|---|---|
| Subtract | No regrouping | 555 - 111 |
| Subtract | Regroup ones only | 423 - 156 |
| Subtract | Regroup tens only | 500 - 270 |
| Subtract | Regroup both | 312 - 194 |
| Subtract | Bottom has zero digits | 423 - 100 |
| Subtract | Minimum / maximum bounds | 100 - 10, 999 - 1 |
| Add | No carries | 111 + 222 |
| Add | Carry from ones | 158 + 27 |
| Add | Carry from tens | 90 + 30 |
| Add | Carry chain (ones->tens->hundreds) | 999 + 1 |
| Add | Sum >= 1000 | 800 + 250 |

```kotlin
class SubtractionModelTest {
    @Test fun `no regrouping produces three steps`() {
        val steps = generateSteps(555, 111)
        assertEquals(3, steps.size)
        assertEquals(Stage.Start, steps[0].stage)
        assertEquals(Stage.SubtractOnes, steps[1].stage)
        assertEquals(Stage.Finish, steps[2].stage)
    }

    @Test fun `regroup ones produces four steps`() {
        val steps = generateSteps(423, 156)
        assertEquals(4, steps.size)
        assertEquals(Stage.UngroupOnes, steps[1].stage)
    }
}

class AdditionModelTest {
    @Test fun `addition is always five steps`() {
        listOf(111 to 222, 999 to 1, 800 to 250).forEach { (a, b) ->
            assertEquals(5, generateAdditionSteps(a, b).size)
        }
    }
}
```

### `digits()` is untested

A single parameterized test guards against future refactoring (`digits(423) == Digits(4, 2, 3)`).

### No Compose UI tests beyond the instrumented scaffold

Worth a few targeted tests: tapping "Advance" advances the step counter; switching tabs preserves per-screen step (the `SaveableStateProvider(key = selectedTab)` in `MathXRayApp.kt:177` does this - test it); the wide-layout breakpoint switches between stacked and side-by-side at `WindowWidthSizeClass.Medium`.

### No tests for `SettingsRepository`

A single fake `DataStore<Preferences>` (or `tmpFolder` + real one) covers serialization round-trips and ordinal-corruption recovery.

---

## 9. Build & Gradle

### `isMinifyEnabled = false` in release build (`app/build.gradle.kts:26`)

Release builds ship un-minified. Compose ProGuard rules are bundled with the library, so enabling R8 + resource shrinking is safe:

```kotlin
release {
    isMinifyEnabled = true
    isShrinkResources = true
    proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro"
    )
}
```

### `compileSdk` uses experimental block syntax (`app/build.gradle.kts:8-12`)

```kotlin
compileSdk {
    version = release(36) {
        minorApiLevel = 1
    }
}
```

This is the AGP 9.x preview API targeting Android 16 Preview SDK extension level 36.1. CLAUDE.md confirms this is intentional. No action needed, but note that contributors using older AGP/Studio will see an error.

### `org.gradle.parallel` commented out (`gradle.properties:13`)

Still commented. With one module there is no parallel benefit; just delete the line.

### Stale lint output in `app/build/`

`app/build/reports/lint-results-debug.txt` exists but is from a much older build. The repo does not run `lint` in CI. Add a GitHub Actions workflow (or a Gradle alias) to run `./gradlew lint test` on every PR.

### Version catalog is missing several entries

- `kotlin-android` plugin alias (see section 2)
- explicit `kotlinx-coroutines-core` library (currently only transitive via DataStore)
- `androidx-lifecycle-viewmodel-compose` for when a ViewModel is introduced
- `kotlinx-coroutines-test` for upcoming test coverage

```toml
[versions]
coroutines = "1.10.1"

[libraries]
kotlinx-coroutines-core = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-core", version.ref = "coroutines" }
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "coroutines" }
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycleRuntimeKtx" }
```

---

## 10. Performance

### `DrawingView` has a fixed `height(180.dp)` (`DrawingView.kt:90`)

Down from 380.dp in the previous report, but still a hard pixel value. On compact-height landscape phones the contents may clip; on tall tablets it leaves whitespace. Compute height from the active row count, or use `wrapContentHeight()` with `heightIn(min = 160.dp, max = 280.dp)`.

### Recomposition scope of `MathXRayApp` and the screens

`MathXRayApp` reads `selectedTab`, all four input states, plus `settings`. Any change recomposes the whole composable, which then dispatches into the `when` block. The current factoring (per-tab screens, `SaveableStateProvider`) keeps inactive tabs idle, so this is acceptable.

Inside the screens, the `onAdvance` lambda is recreated on every recompose (`SubtractionScreen.kt:45`, `AdditionScreen.kt:45`). Wrap in `remember(steps.size)` so child `Button` callbacks are referentially stable:

```kotlin
val onAdvance = remember(steps.size) {
    { step = if (step < steps.size - 1) step + 1 else 0 }
}
```

The `onRandomize` lambda in `MathXRayApp.kt:86-110` is also recreated per recompose; wrap in `remember(selectedTab, digitRange)`.

### `OnesGrid` / `HundredsGrid` use nested `for` loops

`DrawingView.kt:138-243` renders dot/stick grids with nested `for`-loops creating one composable per dot. At max digit-range Three this is at most ~30 nodes total; not a concern. If `DigitRange` ever expands to four digits this will need a `Layout` or `LazyVerticalGrid` rewrite.

### Bounce animation in `LessonPanel`

`LessonPanel.kt:158-164` creates an `InfiniteTransition` only when `showWarning` is true; the `if` block scopes the `remember`. Cheap, but see section 4 about the missing exit animation.

---

## 11. Security

App still has no network access, no auth, no secrets, no permissions. The DataStore file holds only enum ordinals and a boolean - no PII, no credentials. `android:allowBackup="true"` remains acceptable. No security action required.

---

## 12. Accessibility & UX

### `contentDescription = null` on the lesson step-status icon

`LessonPanel.kt:128-133`: the `CheckCircle` / `HelpOutline` icon communicates step completion state. TalkBack users miss this:

```kotlin
Icon(
    if (isFinish) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.HelpOutline,
    contentDescription = if (isFinish) "Step complete" else "Step in progress",
    ...
)
```

### Other `contentDescription = null` cases - now mostly correct

- `MathXRayApp.kt:144`: Casino icon now has `contentDescription = "Randomize"` (improvement since last report)
- `MathXRayApp.kt:158,164,170`: Bottom-nav icons are `null`, but each `NavigationBarItem` has a `Text` label so this is fine
- `LessonPanel.kt:201-203`: Advance-button trailing icon is decorative inside a labeled button - `null` is correct
- `NumericalView.kt:90` and `DrawingView.kt:83`: small Info icon next to a section header - decorative, `null` is fine, though grouping the Row with `Modifier.semantics(mergeDescendants = true) { }` would clean up reading order

### "STEP n/m" badge is plain `Text`

`LessonPanel.kt:146-150` shows e.g. "1/5" inside a pill `Box`. TalkBack reads the literal "1 slash 5". Replace with `Text("Step ${stepIndex + 1} of $totalSteps", ...)` or add an explicit `Modifier.semantics { contentDescription = "..." }`.

### Bouncing "MORE ON THE FLOOR? GO NEXT DOOR!" warning has no live-region semantics

`LessonPanel.kt:165-176`: when the stage changes to `UngroupOnes` this row appears with no announcement. Add:

```kotlin
Row(
    modifier = Modifier
        .padding(bottom = 4.dp)
        .graphicsLayer { translationY = y }
        .semantics { liveRegion = LiveRegionMode.Polite },
    ...
)
```

### All UI strings are hardcoded

`MathXRayApp.kt:129,134,159,165,171`, `LessonPanel.kt:64`, `InputCard.kt`, `NumericalView.kt:91`, `DrawingView.kt:84,118`, the section labels in `PlaceColumn`, plus every step text in `SubtractionModel.kt:23-74` and `AdditionModel.kt:25-67`. Localization is impossible. Extract to `res/values/strings.xml` and use `stringResource` for static strings; use `getQuantityString` / parameterized strings for the lesson text.

```xml
<string name="app_title">Math X-Ray</string>
<string name="tab_subtract">Subtract</string>
<string name="tab_add">Add</string>
<string name="tab_settings">Settings</string>
<string name="action_randomize">Randomize</string>
<string name="label_numerical_view">NUMERICAL VIEW</string>
<string name="label_proof_drawing">X-RAY PROOF DRAWING</string>
<string name="label_step_progress">Step %1$d of %2$d</string>
<string name="warn_more_on_floor">MORE ON THE FLOOR? GO NEXT DOOR!</string>
```

### `NumField` in `InputCard` has no label

`InputCard.kt:65-83`: the `OutlinedTextField`s have no `label`, no `placeholder`, and no `semantics { contentDescription = ... }`. TalkBack announces the digit value but not which operand. Pass a label parameter:

```kotlin
private fun NumField(value: Int, onChange: (Int) -> Unit, label: String, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value.toString(),
        label = { Text(label) },
        ...
    )
}
```

and have `InputCard` pass `"Top"` and `"Bottom"` (themselves stringRes-wrapped).

### Hardcoded semantic colors

`DrawingView.kt` and `NumericalView.kt` reference fixed palette colors (`Red500`, `Red600`, `Emerald300/500/700`, `Orange300/500/700`, `Blue400/600`, `Slate200/400/800`). These do not respond to dark mode. With dynamic color enabled (default in `Theme.kt:62`), the surface around them shifts but the dot/stick colors do not, leading to occasional poor contrast on dark dynamic schemes. Either add dark-mode variants (`@Composable fun primaryDot() = if (isSystemInDarkTheme()) Orange300 else Orange500`) or move toward `MaterialTheme.colorScheme.tertiaryContainer` etc. for the educational palette.

### Large-screen / foldable handling

`SubtractionScreen.kt:48` and `AdditionScreen.kt:48` switch between stacked and side-by-side at `WindowWidthSizeClass.Medium`. This works for tablets and unfolded foldables. The bottom-bar `LessonPanel` inside a `Scaffold` per screen is correct.

### Dynamic-color toggle is now user-visible

`SettingsScreen` exposes a "Dynamic color" toggle (verified via `MathXRayApp.kt:202-203`). Users who hit poor contrast can disable it. Worth documenting in the README.

---

## 13. Code Quality

### `colors.xml` still contains seven unused legacy colors (`app/src/main/res/values/colors.xml`)

`purple_200`, `purple_500`, `purple_700`, `teal_200`, `teal_700`, `black`, `white` - all Android Studio scaffolding leftovers. The Compose theme uses `Color.kt`. Delete the file.

### `themes.xml` minimal theme

`Theme.MathXRay` exists only to set the Activity window background before Compose composes. Necessary, but a one-line XML comment explaining its purpose would help.

### Duplicate `"?"` placeholder string

`NumericalView.kt:151,156,158`: three literal `"?"` strings. Extract:

```kotlin
private const val UNKNOWN_DIGIT = "?"
```

### `NumericalView.kt:82` uses fully-qualified `BorderStroke`

```kotlin
border = androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primaryContainer),
```

`DrawingView.kt:79` already imports `androidx.compose.foundation.BorderStroke` and uses the short name. Add the import to `NumericalView.kt` and drop the FQN.

### `BigDigit` and `SmallLabel` are file-private to `NumericalView.kt`

`NumericalView.kt:40-52`. `DrawingView.kt:120` builds a similar inline `TextStyle` for column labels. Extract a `MathTypography` (or extend `Type.kt`) and share.

### `DiagonalTick` is misleadingly named

`DrawingView.kt:258-267` draws a horizontal line (a `Box(Modifier.fillMaxWidth().height(2.dp))`), not a diagonal tick. The existing `StrikeThrough.kt` correctly draws a diagonal via `Canvas`. Either rename to `StrikeBar` and use it consistently, or rewrite to actually draw a diagonal.

### `Slot` parameter named `width` is actually a fixed width

`NumericalView.kt:169-171`: `Slot(width: Dp, height: Dp = 22.dp, content: ...)` applies `Modifier.width(width)`. The name is fine, but a `// fixed width` comment or rename to `slotWidth` would help.

### `InputCard` `bottomMax: Int = top` defaults to subtraction semantics

`InputCard.kt:34`. The default is convenient for `SubtractionScreen` but means every caller must remember to pass `bottomMax = 999` for addition (`AdditionScreen.kt:78`). Consider two named factories: `SubtractionInputCard` and `AdditionInputCard`, or a single composable that takes a sealed `OperandConstraint` parameter.

---

## 14. Quick Wins vs. Larger Refactors

### Legend: Effort S = < 1 hour, M = half day, L = 1+ days | Priority P0 = critical, P1 = important, P2 = nice-to-have

| # | Issue | File(s) | Effort | Priority |
|---|---|---|---|---|
| 1 | Enable R8/minification in release build | `app/build.gradle.kts:26` | S | P0 |
| 2 | Add `contentDescription` to step-status icon | `LessonPanel.kt:128-133` | S | P0 |
| 3 | Fix `data` -> `ui` package dependency: move `ThemeMode` and `DigitRange` out of `ui/SettingsState.kt` | `data/SettingsRepository.kt:10-11`, new `domain/Settings.kt` | S | P0 |
| 4 | Add `.catch { emit(emptyPreferences()) }` to DataStore flow | `data/SettingsRepository.kt:29` | S | P0 |
| 5 | Delete unused legacy colors in `colors.xml` | `app/src/main/res/values/colors.xml` | S | P1 |
| 6 | Add `kotlinOptions { jvmTarget = "11" }` | `app/build.gradle.kts:33-36` | S | P1 |
| 7 | Declare `kotlin-android` plugin explicitly | `app/build.gradle.kts:1-4`, `libs.versions.toml:32-34` | S | P1 |
| 8 | Fix step-reset race: synchronous reset in change lambdas (or move state ownership into screens) | `SubtractionScreen.kt:43`, `AdditionScreen.kt:43`, `MathXRayApp.kt:183-198` | S | P1 |
| 9 | Stabilize `onAdvance` / `onRandomize` lambdas with `remember(...)` | `SubtractionScreen.kt:45`, `AdditionScreen.kt:45`, `MathXRayApp.kt:86-118` | S | P1 |
| 10 | Plumb `DigitRange` into `InputCard` so per-field clamp matches the active range | `InputCard.kt:51,57`, `MathXRayApp.kt:183-198` | S | P1 |
| 11 | Add `require()` guards to `generateSteps()` and `generateAdditionSteps()` | `domain/SubtractionModel.kt:20`, `domain/AdditionModel.kt:12` | S | P1 |
| 12 | Persist `ThemeMode` and `DigitRange` as stable string tokens, not `ordinal` | `data/SettingsRepository.kt:31-46` | S | P1 |
| 13 | Add unit tests for `generateSteps()` and `generateAdditionSteps()` covering all branches | `app/src/test/.../domain/` | M | P1 |
| 14 | Add `label` parameter to `NumField` `OutlinedTextField` | `InputCard.kt:65-83` | S | P1 |
| 15 | Add `semantics { liveRegion = Polite }` to bouncing warning | `LessonPanel.kt:165-176` | S | P1 |
| 16 | Wrap warning Row in `AnimatedVisibility` for graceful exit | `LessonPanel.kt:157-177` | S | P2 |
| 17 | Extract all UI strings to `strings.xml` | All composables, both domain models | M | P1 |
| 18 | Hoist screen state to ViewModels with `SavedStateHandle` | `MathXRayApp.kt`, `SubtractionScreen.kt`, `AdditionScreen.kt` | M | P1 |
| 19 | Extract `SubtractionDisplayState` and `AdditionDisplayState` to eliminate duplicate derivation in views | `domain/`, `NumericalView.kt:61-71`, `DrawingView.kt:65-72`, `NumericalViewAdd.kt`, `DrawingViewAdd.kt` | M | P1 |
| 20 | Factor a `LessonScaffold` composable to deduplicate `SubtractionScreen` and `AdditionScreen` | `ui/screens/`, new `ui/components/LessonScaffold.kt` | M | P2 |
| 21 | Replace fixed `height(180.dp)` in `DrawingView`/`DrawingViewAdd` with `heightIn(min, max)` | `DrawingView.kt:90` | S | P2 |
| 22 | Add Compose UI tests for tab switching, advance behaviour, and layout breakpoint | `androidTest/` | L | P1 |
| 23 | Add `SettingsRepository` round-trip tests including ordinal-corruption recovery | `app/src/test/.../data/` | M | P1 |
| 24 | Surface DataStore write failures (log or Snackbar) | `MathXRayApp.kt:201-205,113`, `data/SettingsRepository.kt` | S | P2 |
| 25 | Remove `org.gradle.parallel` comment noise | `gradle.properties:13` | S | P2 |
| 26 | Add `kotlinx-coroutines-core`, `kotlinx-coroutines-test`, `lifecycle-viewmodel-compose` to version catalog | `gradle/libs.versions.toml` | S | P2 |
| 27 | Extract `UNKNOWN_DIGIT = "?"` constant | `NumericalView.kt:151-158` | S | P2 |
| 28 | Add import for `BorderStroke`, drop FQN | `NumericalView.kt:82` | S | P2 |
| 29 | Rename `DiagonalTick` to `StrikeBar` (or fix to actually draw a diagonal) | `DrawingView.kt:258-267` | S | P2 |
| 30 | Share `BigDigit` / `SmallLabel` text styles via `Type.kt` | `NumericalView.kt:40-52`, `DrawingView.kt:120` | S | P2 |
| 31 | Add CI lint workflow (`./gradlew lint test`) on PRs | `.github/workflows/` | S | P1 |
| 32 | Map hardcoded semantic colors to dark-mode variants | `DrawingView.kt`, `NumericalView.kt`, `ui/theme/Color.kt` | M | P2 |
| 33 | Document `compileSdk` preview-block syntax in `app/build.gradle.kts` | `app/build.gradle.kts:8-12` | S | P2 |

### Resolved since previous report
- `rememberCoroutineScope` is now used in `MathXRayApp.kt:51` (no longer dead).
- Casino/Random icon now has `contentDescription = "Randomize"` (`MathXRayApp.kt:144`).
- `AppHeader` composable removed (the leading-spaces hack `"  Random"` is gone with it).
- `DrawingView` height reduced from 380.dp to 180.dp - clipping risk lower but still fixed.
- A real persistence layer (DataStore-backed `SettingsRepository`) now exists, exercising coroutines.
