# MathXRay - Code, Architecture and UX Audit

_Date: 2026-11-26. Scope: all of `app/` on `main` at commit 9d66ee0 (build files, manifest, theme, all composables, DataStore layer, domain model)._

**Method and limits.** Static review only. I did not build, run lint, or run the app on a device or emulator. Layout-height numbers below are estimated from the dp values in the code. Contrast ratios are computed by hand from the hex values in `Color.kt`. Dependency versions were not checked against upstream for currency. Per project rules, check the latest version online before adding any dependency named here.

Decisions taken with the owner before writing: report only (no code changes), a missing ViewModel is rated P2 rather than a defect, stale `CLAUDE.md` is listed as a finding only.

---

## 1. Executive Summary and Scorecard

The codebase is in good shape for its size. State is hoisted and saved, the domain layer is pure and tested, `Modifier.offset {}` and `graphicsLayer {}` lambdas are already used for animation, coroutine handling is correct (no `GlobalScope`, `CancellationException` is not swallowed), the manifest is minimal (no permissions, one exported launcher activity), and R8 is on. There is no P0 (no crash, data loss, or security hole found). I checked the one candidate crash: `generateSteps()` only `require()`s `0..999` and `bottom <= top`, independent of `DigitRange`, so a range change cannot throw before the fit effect runs.

The real weaknesses are all in UX and accessibility: the layout does not survive landscape phones or large font scale, system bars and the window background ignore the in-app theme override, the math views are invisible to TalkBack, two color pairs fail contrast, and the keyboard hides the live preview.

| Priority | Category | Issue Summary | Impact |
| :--- | :--- | :--- | :--- |
| P1 | UX/UI | Landscape phone and short windows: fixed `LessonPanel` bottom bar plus top bar plus nav bar leave almost no content viewport | High |
| P1 | UX/UI | Font scale above 1.0 clips digits and truncates lesson text (fixed-dp slots, `maxLines = 3`) | High |
| P1 | UX/UI | In-app theme override not applied to system bars or window background; dark flash/light flash at cold start | Med |
| P1 | Accessibility | `NumericalView` and `DrawingView` expose no semantics; `Switch` and segmented rows have no label association | High |
| P1 | Accessibility | Contrast failures: white on `Orange500` (2.8:1) and `Red500` text (3.8:1) | Med |
| P1 | UX/UI | No IME handling: keyboard covers the live preview and the content cannot scroll above it | Med |
| P2 | Architecture | No ViewModel; 7 state vars and reset rules live in `MathXRayApp` (accepted, see 3.1) | Low |
| P2 | Architecture | `collectAsState` instead of `collectAsStateWithLifecycle` | Low |
| P2 | Performance | `subStep` and inputs read at the root, so top bar and nav bar recompose on every step | Low |
| P2 | Modernization | `calculateWindowSizeClass` (experimental, width only); no `BackHandler` for tab history | Low |
| P2 | UX/UI | Hardcoded type sizes, shapes, and strings; `APP_VERSION` disagrees with `versionName` | Low |
| P2 | Docs | `CLAUDE.md` is stale | Low |

---

## 2. Critical Findings (P0 / P1)

No P0 items. Six P1 items follow.

### P1-1. Landscape phones and short windows have no usable content area

- **Location:** `ui/MathXRayApp.kt` (`Scaffold` with `TopAppBar` and `NavigationBar`), `ui/components/LessonScaffold.kt` (`bottomBar`), `ui/screens/SubtractionScreen.kt` and `AdditionScreen.kt` (`wide` derived from width only).
- **Root Problem:** A landscape phone is about 800dp wide, so `widthSizeClass >= Medium` selects the side-by-side layout, but its height is only about 360-400dp. Stacked vertically outside the scroll area are the top app bar (64dp), the navigation bar (80dp plus a 1dp divider), and `LessonPanel` (roughly 170-190dp: header, up to 3 text lines, button footer, plus 8dp padding). That is about 330dp, leaving little or nothing for the two views, which live in the scroll column. The panel is also stretched to full width on tablets with no maximum width.
- **Remediation:**
  - *Current code:*
    ```kotlin
    // LessonScaffold.kt
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = bottomBar,
    ) { pad -> /* scrolling Column with inputCard + views */ }
    ```
  - *Improved code:*
    ```kotlin
    // LessonScaffold.kt - add compactHeight; keep the pinned panel only when there is room.
    @Composable
    fun LessonScaffold(
        wide: Boolean,
        compactHeight: Boolean,
        inputCard: @Composable () -> Unit,
        numericalView: @Composable (Modifier) -> Unit,
        drawingView: @Composable (Modifier) -> Unit,
        bottomBar: @Composable () -> Unit,
    ) {
        val content: @Composable ColumnScope.() -> Unit = {
            inputCard()
            if (wide) { Row(/* unchanged */) { numericalView(Modifier.weight(1f)); drawingView(Modifier.weight(1f)) } }
            else { numericalView(Modifier.fillMaxWidth()); drawingView(Modifier.fillMaxWidth()) }
        }
        if (compactHeight) {
            Column(
                Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) { content(); bottomBar() }   // panel scrolls with the content
        } else {
            Scaffold(/* existing */ bottomBar = bottomBar) { pad -> /* existing Column { content() } */ }
        }
    }
    // Callers: compactHeight = windowSizeClass.heightSizeClass == WindowHeightSizeClass.Compact
    ```
    Also constrain the panel with `Modifier.widthIn(max = 640.dp)` on Expanded widths, and consider a `NavigationRail` instead of the bottom `NavigationBar` when `wide && compactHeight`.

### P1-2. Large font scale clips digits and truncates the lesson text

- **Location:** `ui/components/NumericalView.kt` (`Slot(width = 44.dp, height = 22.dp or 52.dp)`), `NumericalViewAdd.kt` (same), `LessonPanel.kt` (`maxLines = 3` on the step text, `maxLines = 1` on the title, fixed `13.sp` overrides), `theme/MathTypography.kt` (`BigDigit` 36sp, `SmallLabel` 14sp, `PlaceColumnLabel` 9sp).
- **Root Problem:** Text scales with `sp` but its container is fixed `dp`. A 36sp monospace digit needs about 56dp of line height at font scale 1.3 and about 22dp of width at 1.0 (44dp at 2.0), so it clips or collides with its neighbor in a 52dp by 44dp slot. The 14sp carry labels live in a 22dp-high slot and clip from about 1.3x. In `LessonPanel` the step text is the lesson itself; with `maxLines = 3` it is cut off silently (no ellipsis set) as font scale grows, and the title (`maxLines = 1`) is clipped too.
- **Remediation:**
  - *Current code:*
    ```kotlin
    private fun Slot(width: Dp, height: Dp = 22.dp, content: @Composable () -> Unit) {
        Box(modifier = Modifier.width(width).height(height), contentAlignment = Alignment.Center) { content() }
    }
    // LessonPanel
    Text("\"$text\"", style = ...copy(fontSize = 13.sp, ...), textAlign = TextAlign.Center, maxLines = 3)
    ```
  - *Improved code:*
    ```kotlin
    private fun Slot(slotWidth: Dp, minHeight: Dp = 22.dp, content: @Composable () -> Unit) {
        Box(Modifier.widthIn(min = slotWidth).heightIn(min = minHeight), contentAlignment = Alignment.Center) { content() }
    }
    // LessonPanel: let the text wrap fully (the panel scrolls on compact heights, see P1-1)
    Text("\"$text\"", style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
        textAlign = TextAlign.Center)
    ```
    The digit grid is aligned column by column, so if `widthIn` growth breaks alignment at extreme scales, wrap only `NumericalView` in a `CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = d.fontScale.coerceAtMost(1.5f)))` as a last resort, and test at 1.0, 1.3, 2.0.

### P1-3. In-app theme override does not reach system bars or the window; cold-start flash

- **Location:** `MainActivity.kt` (`enableEdgeToEdge()` with defaults), `ui/theme/Theme.kt` (`SideEffect` sets only `isAppearanceLightStatusBars`), `res/values/themes.xml` (parent `android:Theme.Material.Light.NoActionBar`, no `values-night`), `ui/MathXRayApp.kt:62-63`.
- **Root Problem:**
  1. `enableEdgeToEdge()` styles the bars from the system dark setting. If the user forces Dark in Settings while the system is Light (or the reverse), the navigation bar icons and scrim use the wrong style; `isAppearanceLightNavigationBars` is never set.
  2. The window theme is always Light, so a dark-mode user sees a white window before first frame, and a forced-Dark user sees white behind the content on resize or rotation.
  3. `settings` falls back to `AppSettings()` (System, dynamic color on) until DataStore emits, so a user who chose Dark or turned dynamic color off sees one frame of the wrong theme at every cold start.
- **Remediation:**
  - *Current code:*
    ```kotlin
    SideEffect {
        val activity = view.context as? Activity
        activity?.window?.let { window ->
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }
    ```
  - *Improved code:*
    ```kotlin
    // Theme.kt
    val activity = LocalActivity.current as? ComponentActivity
    if (!view.isInEditMode && activity != null) {
        DisposableEffect(darkTheme) {
            activity.enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { darkTheme },
                navigationBarStyle = SystemBarStyle.auto(LightScrim, DarkScrim) { darkTheme },
            )
            onDispose {}
        }
    }
    ```
    ```xml
    <!-- themes.xml: follow the system for the pre-Compose window -->
    <style name="Theme.MathXRay" parent="android:Theme.Material.DayNight.NoActionBar" />
    ```
    For the settings flash, either hold the system splash until the first emission (`installSplashScreen().setKeepOnScreenCondition { !loaded }`, which needs `androidx.core:core-splashscreen`; look up its latest version first) or read the first value in `onCreate` before `setContent`. Hoisting the repository and theme resolution into the activity makes both easy.

### P1-4. Math views expose nothing to TalkBack; toggles and segmented rows lack labels

- **Location:** `NumericalView.kt`, `NumericalViewAdd.kt`, `DrawingView.kt`, `DrawingViewAdd.kt`, `StrikeThrough.kt`, `LessonPanel.kt`, `screens/SettingsScreen.kt` (`SettingRow`).
- **Root Problem:** `rg contentDescription|semantics` finds semantics only in `LessonPanel` and the clear button. A screen reader walks `NumericalView` as 12 or more separate single-digit texts, never says a digit is crossed out, never mentions the carried values, and ignores the drawing entirely (boxes and sticks have no text). The visual lesson is the product, so a TalkBack user gets only the step sentence. In Settings, `SettingRow` puts a `Text` beside a `Switch` and segmented buttons without associating them, so TalkBack says "switch, on" and "Light, selected" with no subject. Section titles and the step title are not marked as headings. The new step text is not announced when Advance is pressed.
- **Remediation:**
  - *Current code:*
    ```kotlin
    SettingRow(label = stringResource(R.string.settings_label_dynamic_color)) {
        Switch(checked = dynamicColor, onCheckedChange = onDynamicColorChange)
    }
    ```
  - *Improved code:*
    ```kotlin
    // Toggle row: whole row is the target, one label, switch is passive.
    Row(
        Modifier.fillMaxWidth().toggleable(value = dynamicColor, role = Role.Switch, onValueChange = onDynamicColorChange)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(stringResource(R.string.settings_label_dynamic_color))
        Switch(checked = dynamicColor, onCheckedChange = null)
    }

    // Math views: replace the digit soup with one spoken sentence per state.
    Card(
        modifier = modifier.clearAndSetSemantics { contentDescription = numericalSummary },   // built from DisplayState
    ) { ... }
    // numericalSummary example: "423 minus 156. Ones: 13 minus 6 equals 7. Tens: 1 crossed out, 11 minus 5 equals 6."
    // drawingSummary example:   "Proof drawing: 4 hundreds, 2 tens, 3 ones. 1 ten crossed out, 10 ones added."

    // Headings and step announcement
    Text(title, modifier = Modifier.semantics { heading() })
    Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) { /* step text */ }
    ```
    Put the summary builders in `domain/` next to `SubtractionDisplayState` (pure, unit-testable) and the sentence templates in `strings.xml` with plurals. Wrap `StrikeThroughText` so the crossed-out digit reads as "5, crossed out".

### P1-5. Two color pairs fail WCAG AA contrast

- **Location:** `theme/Theme.kt` (`tertiary = Orange500`, `onTertiary = Color.White`), `LessonPanel.kt` (Regroup button, `Red500` warning text), `theme/Color.kt`.
- **Root Problem:** White on `Orange500` (`#F97316`) is about 2.8:1; the Regroup step button label is 14sp bold, not "large text", so 4.5:1 is required. `Red500` (`#EF4444`) at 12sp on white is about 3.8:1 and about 3.9:1 on `Slate800` in dark mode. The most important instruction in the lesson ("More on the Floor!") is the lowest-contrast text. Related: the manipulative palette (`Blue400`, `Emerald*`, `Orange*`, `Red*`) is fixed in both themes (already tracked in IMPROVEMENTS.md), and `PlaceColumnLabel` is 9sp.
- **Remediation:**
  - *Current code:*
    ```kotlin
    tertiary = Orange500, onTertiary = Color.White,          // Light
    Icon(Icons.Rounded.Warning, null, tint = Red500, ...)
    Text(warningText, color = Red500, style = ...copy(fontSize = 12.sp, ...))
    ```
  - *Improved code:*
    ```kotlin
    tertiary = Orange700, onTertiary = Color.White,          // Light: about 5.2:1
    // Dark keeps Orange500 with onTertiary = Color.Black (already about 7:1)
    // Warning text: use the error role, which already has a light/dark pair.
    Text(warningText, color = MaterialTheme.colorScheme.error, ...)
    // and set error = Red700 (light) so text clears 4.5:1; keep Red500 for non-text strike marks.
    ```
    Longer term, add a small `ExtendedColors` `CompositionLocal` (hundreds, tens, ones, strike) with light and dark variants so the manipulatives follow the theme.

### P1-6. Keyboard covers the live preview and nothing scrolls above it

- **Location:** `ui/MathXRayApp.kt` (outer `Scaffold`), `ui/components/LessonScaffold.kt`, `InputCard.kt`. `rg imePadding|windowSoftInputMode` returns nothing.
- **Root Problem:** With `enableEdgeToEdge()` the window no longer resizes for the keyboard, and no composable consumes `WindowInsets.ime`. While the user types a number, the numerical view, the drawing, and the Advance button sit under the keyboard, and the scroll column cannot move them into view. On a landscape phone the field itself can be covered.
- **Remediation:**
  - *Current code:*
    ```kotlin
    Column(
        modifier = Modifier.fillMaxSize().padding(pad)
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .verticalScroll(rememberScrollState()),
    ```
  - *Improved code:*
    ```kotlin
    Column(
        modifier = Modifier.fillMaxSize().padding(pad)
            .imePadding()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .verticalScroll(rememberScrollState()),
    ```
    Also hide `NavigationBar` while the IME is open (`WindowInsets.isImeVisible`) so the pinned bars do not eat the remaining space. Keep the `ImeAction.Done` handler that already clears focus.

---

## 3. Polish, Accessibility and Medium Improvements (P2)

### 3.1 Architecture and state
- **No ViewModel (accepted as P2).** `MathXRayApp` holds seven `rememberSaveable` values and the reset rules (`subStep = 0` on every change, top/bottom coupling) inline in lambdas. This works and is saved across rotation and process death. If you later add a third operation, a single `LessonViewModel` with `SavedStateHandle`, a `StateFlow<LessonUiState>` marked `@Immutable`, and `collectAsStateWithLifecycle()` would make the reset rules unit-testable without Compose. Optional.
- **Lifecycle-aware collection.** `settingsRepo.settings.collectAsState(initial = null)` (`MathXRayApp.kt:62`) should be `collectAsStateWithLifecycle()`. That needs `androidx.lifecycle:lifecycle-runtime-compose`, which is not in the catalog (only `lifecycle-runtime-ktx` is). Look up the latest version before adding. Impact is small because the flow is a cheap DataStore read.
- **Triplicated write handling.** The three `scope.launch { try { ... } catch (IOException) { Log.w } }` blocks in `MathXRayApp.kt:220-248` should be one helper (or live in the repository). Failures are silent to the user (already tracked as IMPROVEMENTS #38). Writes run on a composition-scoped scope; a write launched just before the activity is destroyed can be cancelled.
- **Fully qualified names inline** (`java.io.IOException`, `android.util.Log`, `androidx.compose.foundation.layout.PaddingValues`, `androidx.compose.ui.unit.Dp`): add imports.
- **`LessonPanelImpl` takes `showWarning: Boolean` plus `warningText: String`** (the addition overload passes `""`). Use a single `warning: String?`.

### 3.2 Compose performance
- `subStep` and the problem inputs are read in `MathXRayApp`, so the `TopAppBar`, `NavigationBar` and divider are in the recompose scope on every Advance tap. Strong skipping (default in Kotlin 2.x) limits the cost, but moving per-tab state into the tab composables, or passing `step: () -> Int`, removes it.
- Positives to keep: `generateSteps()` and `subtractionDisplayState()` are in `remember`, the shake uses `Modifier.offset {}`, the warning bounce uses `graphicsLayer {}`, and there is no Canvas allocation trap (`StrikeThroughText` draws with value-class `Offset` only).
- The bounce `rememberInfiniteTransition` runs for as long as the warning is visible; fine, but consider stopping it when the system reduce-motion setting is on.

### 3.3 Adaptive layout and navigation
- Replace `calculateWindowSizeClass` (experimental opt-in in `MainActivity`) with `currentWindowAdaptiveInfo()` from the adaptive library, or derive sizes from `LocalConfiguration`. Check the current recommended API and version first.
- Add `BackHandler(enabled = selectedTab != 0) { selectedTab = 0 }` so Back from Add or Settings returns to the first tab, which matches Material navigation guidance.
- Use `NavigationRail` on Medium and Expanded widths.

### 3.4 Theming consistency
- Type sizes are overridden with `copy(fontSize = 13.sp / 12.sp / 14.sp / 22.sp / 10.sp)` in `LessonPanel`, `InputCard`, `SettingsScreen`, `DrawingView`, bypassing the M3 type scale (and breaking uniform scaling). Define the sizes once in `Type.kt` and use roles.
- Shapes are literal `RoundedCornerShape(12/16/20/24/28.dp)` and elevations vary 1-4dp by file. Define `MaterialTheme.shapes` and reference `shapes.medium/large/extraLarge`.
- `PlaceColumnLabel` at 9sp and the 10sp segmented-button caption are below a readable minimum; raise to at least 12sp.
- Replace `Color.White` / `Color.Black` in the color schemes with theme-derived on-colors.

### 3.5 Accessibility polish
- Haptics: the clear button and Advance use `TextHandleMove`, which has no meaning here. Use `HapticFeedbackType.Reject` for the clamp buzz, `Confirm` for the last step, and `ContextClick` or `SegmentTick` for intermediate taps (confirm these exist in the Compose BOM in use).
- Give the segmented rows a group label (`Modifier.semantics { contentDescription = label }` on the row) and use `selectableGroup()` where not already applied.
- Add `stateDescription` such as "Step 2 of 5" to the Advance button, and a distinct label when it will restart the lesson ("Start over") since the icon changes to Refresh on the last step.
- `Icon(Icons.Rounded.Info, null, ...)` on the two view headers is decorative; correct as is. The step-status icon has a description that duplicates the step badge; consider keeping only one.

### 3.6 Strings and localization
- Domain step text (`SubtractionModel.kt`, `AdditionModel.kt`) is English string templates (open item already in IMPROVEMENTS.md). Cleanest fix: have the models return a typed `StepContent` (kind plus numeric arguments) and format with `stringResource`/plurals in the UI.
- Remaining literals: `"X"` and `"−"` in the views, `"\"$text\""`, and `"${app_title} · $tabName"` in `MathXRayApp.kt:135` (concatenation breaks RTL and translation order; use one format string).
- **Version mismatch:** `SettingsScreen.kt` hardcodes `APP_VERSION = "1.0.0"` while `build.gradle.kts` has `versionName = "1.0"`. Read the real value from `PackageManager` or enable `buildFeatures { buildConfig = true }`.

### 3.7 Security, manifest and build hygiene
- Manifest is clean: no `uses-permission`, only the launcher activity is exported, and DataStore holds non-sensitive preferences, so plain DataStore is the right choice.
- `allowBackup="true"` with template (empty) `backup_rules.xml` and `data_extraction_rules.xml`: behavior is "back up everything". Harmless today; replace the template comments with explicit rules so the choice is deliberate.
- Version catalog has unreferenced entries: `androidx-lifecycle-viewmodel-compose`, `kotlinx-coroutines-core`, and the `kotlin-android` plugin alias. Remove or use them.
- `material-icons-extended` is large for roughly 15 icons; R8 strips unused ones in release, but debug builds and IDE indexing pay for it. Optional: copy the needed vectors into `res/drawable`.
- Tests: only `ExampleInstrumentedTest` exists under `androidTest`. Add Compose UI tests for Advance, tab switching with `SaveableStateProvider`, and the layout breakpoint (already IMPROVEMENTS #22).

### 3.8 Stale `CLAUDE.md` (finding only, not edited)
`CLAUDE.md` still describes a subtraction-only app with five components and a two-argument `generateSteps(top, bottom)`. The code now has addition, a Settings screen, DataStore, `DigitRange`, `LessonScaffold`, `*DisplayState` builders, and 3-argument `generateSteps`. Its "Known Issues" list is also out of date: the step-reset race, unused `rememberCoroutineScope`, missing `jvmTarget`, `isMinifyEnabled = false`, scaffold-only tests, and hardcoded UI strings are all resolved in the code (UI strings are in `strings.xml`; only domain step text remains). The "hardcoded colors do not respond to dark mode" item is still true. Its description of `NumericalView` and `DrawingView` re-deriving the booleans is no longer accurate.

---

## 4. Step-by-Step Refactoring Plan

Each step is independently shippable and leaves the app working. Per project rules, a bug fix gets a failing test first.

1. **Theme and system bars (P1-3, P1-5).** Add `values-night` or a DayNight parent in `themes.xml`; move system-bar styling into `MathXRayTheme` with `enableEdgeToEdge(SystemBarStyle...)`; fix `tertiary` and warning colors; hold the first frame until settings load. Verify: force Dark on a Light system and vice versa, check status and nav bar icon colors, cold start with Dark set. Unit-test a small contrast helper over the color pairs so the 4.5:1 rule cannot regress.
2. **Layout resilience (P1-1, P1-2, P1-6).** Add `compactHeight`, move the panel into scroll content on short windows, add `imePadding()`, switch `Slot` to `widthIn/heightIn`, remove `maxLines` on step text. Verify on a landscape phone, a foldable, and font scale 1.0 / 1.3 / 2.0 (add `@Preview(fontScale = 2f)` and `@Preview(device = "spec:width=891dp,height=411dp")` previews for each view).
3. **Accessibility semantics (P1-4, 3.5).** Add summary builders in `domain/` with unit tests, `clearAndSetSemantics` on both views per operation, `toggleable` on the settings switch, headings, and the live region for the step text. Verify with TalkBack and the Accessibility Scanner, and add a Compose test asserting the content description changes with the stage.
4. **State and navigation tidy-up (3.1, 3.3).** Add `collectAsStateWithLifecycle()` (after checking the latest `lifecycle-runtime-compose`), consolidate the DataStore write handling, add `BackHandler`, replace `calculateWindowSizeClass`, and add `NavigationRail` for wide windows. If you decide to introduce a ViewModel, do it here so the reset rules get unit tests.
5. **Design-token and string cleanup (3.4, 3.6, 3.7, 3.8).** Centralize type sizes and shapes in the theme, add the `ExtendedColors` palette for manipulatives (closes the open dark-mode item), move domain step text behind a typed content model, fix `APP_VERSION`, prune the version catalog, write explicit backup rules, and rewrite `CLAUDE.md` to match the code. Run `./gradlew test lint assembleRelease` after each sub-step.
