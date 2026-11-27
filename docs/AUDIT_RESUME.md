# Audit fixes: resume notes (written 2026-11-27)

Plan: `docs/AUDIT.md` section 4. Wave A (Steps 1 and 2) is done and merged. Wave B (Steps 3 and 4) and Wave C (Step 5) are left. Nothing has been pushed and no PR exists.

## State of `main`
- HEAD `2564248` (merge of Step 2), after `d5e04bc` (merge of Step 1) and `3f29bd1` ("docs: add audit").
- `./gradlew test lint assembleDebug` passes. `connectedDebugAndroidTest`: 11 of 11 pass on a Pixel_10 emulator (API 37).
- Leftover branches and worktrees (safe to delete once you no longer need them):
  - `worktree-agent-a2e431224f95b4c60` (Step 1) at `.claude/worktrees/agent-a2e431224f95b4c60`
  - `worktree-agent-a5f9a9fb9385c552f` (Step 2) at `.claude/worktrees/agent-a5f9a9fb9385c552f`
- This file is untracked. Commit it or delete it as you like.

## What Wave A did
- Step 1 (theme, system bars): system bars follow the in-app Light/Dark override via `enableEdgeToEdge(SystemBarStyle.auto)` in `MathXRayTheme`; `values-night/themes.xml`; window background from the color scheme; first frame held until settings load (1s timeout, `initialSettings` seeds `MathXRayApp`); light `tertiary` Orange700, dark `error` Red400, `LessonPanel` warning uses `colorScheme.error`; contrast helper and tests in `ui/theme/`.
- Step 2 (layout): `compactHeight` in `LessonScaffold` (panel scrolls with content on compact-height windows), `imePadding`, `Slot` uses `widthIn/heightIn`, `maxLines` removed from step text and title, `LayoutResilienceTest` (androidTest), `fontScale = 2f` and landscape previews.

## What the audit got wrong (already dropped)
- `android:Theme.Material.DayNight.NoActionBar` does not exist; used a `values-night` override.
- Light `error` (Red600) already passes 4.5:1. No Red700 needed.
- 36sp digits do not clip at font scale 1.3 or 2.0 on API 37, and column alignment did not break. API 31-33 (minSdk) is unchecked.
- Keyboard overlap was only partly real in portrait. Hiding the `NavigationBar` for the IME would not help. Hiding the lesson panel while the keyboard is open was tried and reverted (it reset the scroll position on close).
- Panel height measured about 134dp, not 170-190dp.

## Left to do

### Wave B (run Steps 3 and 4 in parallel, separate worktrees)
**Step 3, accessibility semantics (P1-4 and section 3.5 of the audit).**
- Summary builders in `domain/` next to the display-state builders, with unit tests; sentence templates in `strings.xml` with plurals.
- `clearAndSetSemantics` on `NumericalView`, `NumericalViewAdd`, `DrawingView`, `DrawingViewAdd`; "crossed out" reading in `StrikeThroughText`.
- `toggleable` on the Settings switch rows, group labels and `selectableGroup()` on the segmented rows, `heading()` on section titles and the step title, `liveRegion` on the step text.
- Section 3.5: replace the `TextHandleMove` haptics (verify `HapticFeedbackType.Reject`, `Confirm`, `ContextClick`, `SegmentTick` exist in the Compose BOM in use, `2026.04.01`); `stateDescription` ("Step 2 of 5") on Advance and a "Start over" label on the last step.
- Compose test asserting the content description changes with the stage.
- Files: the four view files, `StrikeThrough.kt`, `LessonPanel.kt`, `InputCard.kt` (haptics), `SettingsScreen.kt`, `domain/`, `strings.xml`.

**Step 4, state and navigation tidy-up (sections 3.1 and 3.3).**
- `collectAsStateWithLifecycle()` (needs `androidx.lifecycle:lifecycle-runtime-compose`, not in the catalog yet).
- One helper for the three DataStore write blocks in `MathXRayApp.kt`.
- `BackHandler(enabled = selectedTab != 0)`.
- Replace `calculateWindowSizeClass` (experimental, in `MainActivity.kt`) with `currentWindowAdaptiveInfo()` from the adaptive library, or `LocalConfiguration`.
- `NavigationRail` on Medium and Expanded widths (this also recovers the roughly 145dp the top bar and bottom nav bar take on a landscape phone).
- Optional: `LessonPanelImpl` `warning: String?` instead of `showWarning` plus `warningText`.
- Files: `MathXRayApp.kt`, `MainActivity.kt`, `gradle/libs.versions.toml`, `app/build.gradle.kts`, the two screens only if the size-class type changes.
- Dependency rule: look up the latest versions online (WebSearch or the Google Maven pages) and report them BEFORE adding anything. Current catalog: `lifecycleRuntimeKtx = 2.10.0`, `activityCompose = 1.13.0`, `composeBom = 2026.04.01`, `kotlin = 2.3.21`, `agp = 9.2.0`. Never downgrade. I started this lookup but did not finish it, so no versions have been checked yet.

Step 3 and 4 file overlap is small (`strings.xml` and possibly `LessonPanel.kt`); expect to resolve a trivial merge.

### Wave C
**Step 5, token and string cleanup (audit 3.4, 3.6, 3.7, 3.8):** centralize type sizes and shapes in the theme; `ExtendedColors` for the manipulatives (closes the dark-mode palette item, IMPROVEMENTS #32); typed step content instead of English strings in `SubtractionModel.kt` and `AdditionModel.kt`; fix `APP_VERSION` ("1.0.0" vs `versionName = "1.0"`); prune the version catalog (`lifecycle-viewmodel-compose`, `kotlinx-coroutines-core`, `kotlin-android` alias); explicit backup rules; rewrite `CLAUDE.md` to match the code. Run `./gradlew test lint assembleRelease` after each sub-step.

### Open decisions (yours)
1. Use the compact layout also when `fontScale >= 1.5`? A 360x740dp phone at font scale 2.0 leaves 125-193dp of scroll viewport. Untested. A 411x891dp phone at 2.0 leaves 306-344dp, which is fine.
2. Fix the three failing contrast pairs, currently pinned in `ThemeContrastTest` so they cannot get worse: dark `onPrimary` on `primary` 4.47 (Advance label), light `onSurfaceVariant` on `surfaceVariant` 4.34, light `onSecondary` on `secondary` 2.54. Related: `Red500` carry digits in `NumericalView.kt` and `NumericalViewAdd.kt` at about 3.8:1.
3. Light system splash for a forced-Dark user on a Light system lasts about 1s on cold start. Fixing it needs `UiModeManager.setApplicationNightMode`.

### Small follow-ups noticed, not done
- `NumericalView.kt:131` and `NumericalViewAdd.kt:98` use `width(slot * 3)` and `width(slot * 4)` for the underline; it will not follow wider slots with an OEM font.
- `DrawingView.kt` around lines 164 and 171: the 12sp "X" overflows slightly at 2.0.
- `selectedTab` reset to Subtract after a night-mode toggle even though it is `rememberSaveable`. Not investigated.
- `rememberCoroutineScope` in `MathXRayApp.kt` is now used for settings writes; the audit's dead-code note is probably stale.
- Not yet verified: API 31-33 font scaling, whether the `@Preview`s render (they only compile), landscape with the keyboard open on the final build.

## Gotchas for the next session
- Agent worktrees were created from an old commit (`5ab87bb`), not from `main`. Tell each implementer to run `git merge --ff-only main` (or check `git log`) first.
- Emulator: `IMPROVEMENTS.md` section 17 says emulators are off-limits on the shared machine, but this audit run used them because the task asked for screenshots. Check which rule applies. If using one: `$HOME/Library/Android/sdk/emulator/emulator -avd Pixel_10 -read-only -no-window -no-audio -no-boot-anim -port 5570`, then `export ANDROID_SERIAL=emulator-5570`. `connectedDebugAndroidTest` uninstalls the app afterwards, so reinstall the APK. Force system night mode with `adb shell cmd uimode night yes|no`. Use a `mkdir` lock if two agents share a device.
- `ANDROID_HOME=$HOME/Library/Android/sdk` is needed in worktrees (no `local.properties`).
- Commit trailer: `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`. No emojis, no em dashes anywhere.
- Reviewer notifications arrive truncated; ask for the rest, or tell reviewers to write their report to a file.
- Process per step: implementer (worktree) writes the failing test first, then reviewer on the branch, then fixes, then merge into `main`, then pause for sign-off.
