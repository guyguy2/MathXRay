# AGENTS.md

## Project

Math X-Ray (`:app`, package `com.happypuppy.mathx_ray`) teaches 1- to 3-digit subtraction and addition step by step by pairing the vertical algorithm with an X-Ray base-ten proof drawing. Architecture is zero-DI, zero-Room, and zero-permission: Kotlin, Jetpack Compose + Material 3, `core-splashscreen`, DataStore Preferences, Coroutines. `minSdk 31`, `compileSdk 37.1`, `targetSdk 36`, **JVM 11** bytecode target. Source root: `app/src/main/java/com/happypuppy/mathx_ray`.

## Commands

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug                            # local CI gate
./gradlew testDebugUnitTest                                                    # JVM unit tests only
./gradlew assembleRelease                                                      # R8-minified APK
./gradlew lintRelease bundleRelease -PversionCode=N -PversionName=X.Y.Z        # release AAB
```

- **Emulator tests (`app/src/androidTest`):** Run on `Pixel_10` only (`adb -s emulator-5560 ...`), never on a physical phone.

## Architecture & Invariants

- **Families Policy & `ParentGate` (`domain/ParentGate.kt`, `ui/screens/AboutScreen.kt`):**
  - Built for Kids & Families with zero Android permissions and zero network calls.
  - `ParentGateChallenge` (`generateParentGateChallenge`) gates external browser/Play Store links (Privacy Policy, Rate on Google Play via `ExternalLinkLauncher`) behind a multiplication check (`6..9 x 6..9`).
- **Entry Point & Splash (`MainActivity.kt`):**
  - Calls `installSplashScreen()`, enables edge-to-edge, and holds `splashScreen.setKeepOnScreenCondition { !firstFrameReady }` while `SettingsRepository.settings.first()` resolves (`FIRST_READ_TIMEOUT_MS = 1000L` via `withTimeoutOrNull`).
  - Passes `initialSettings` into `MathXRayApp` so saved theme, palette, and dynamic color apply on frame 1 without flash.
- **Persistence (`data/SettingsRepository.kt`):**
  - Single-instance Preferences DataStore (`settings`) storing 10 keys (`theme_mode`, `dynamic_color` default `false`, `digit_range` default `Three`, `sound_effects` default `true`, `color_palette` default `Playroom`, `sound_pack` default `Marimba`, `quiz_mode` default `false`, `solved_count`, `quiz_solved_count`, `unlocked_stickers`), with `IOException` fallback.
  - Constructor accepts `DataStore<Preferences>` directly for JVM unit testing.
- **Domain (`domain/`):**
  - Pure Kotlin with zero Android dependencies: `SubtractionModel`, `AdditionModel`, `SubtractionDisplayState`, `AdditionDisplayState`, `StepKind`, `ActivePlace`, `LessonAction`, `LessonSummary`, `RandomProblem`, `QuizModel` ("Try It!" prompts), `StickerCollection` (8 `MathSticker`s via `evaluateNewStickers`), `ParentGate`, and `Settings` (`ThemeMode`, `DigitRange`, `ColorPalette`, `SoundPack`).
- **Audio (`audio/`):**
  - `ClassroomSoundSynth` synthesizes 22,050 Hz mono 16-bit PCM waveforms for 3 packs (`Marimba`, `Arcade`, `ToyPop`) played via `ClassroomSoundPlayer` (`AudioTrack`).
  - `LessonTtsSpeaker` / `AndroidLessonTtsSpeaker` wraps offline Android `TextToSpeech` for step narration and degrades to a no-op if unavailable.
- **UI & Themes (`ui/`):**
  - `MathXRayApp` manages `NavigationBar` / `NavigationRail` (`>= 600.dp`), `AboutScreen`, `SubtractionScreen`, `AdditionScreen`, and `SettingsScreen`; `util/AppVersionInfo.kt` reads `PackageManager`.
  - Components: `LessonScaffold`, `BaseTenBlocks`, `BuddyMascot`, `ChallengeSheet`, `FinishConfetti`, `StickerTrayDialog`, `XRayEffectsOverlay`, `InputCard`, `NumFieldInput`, `LessonCopy`, `LessonPanel`, `NumericalView*`, `DrawingView*`, `ProofDrawing`, `StrikeThrough`.
  - `ui/theme/` defines 4 WCAG-verified `ColorPalette`s (`Playroom`, `XRayLab`, `SunnyStudio`, `Ocean`) with `ExtendedColors`, `Shape`, and `MathTypography` (Nunito + JetBrains Mono).
- **ProGuard & Guards:** `app/proguard-rules.pro` keeps `MainActivity` and `SourceFile,LineNumberTable`. `StringLiteralGuardTest`, `BrandColorSchemeTest`, `ThemeContrastTest`, `SplashParityTest`, and `EdgeToEdgeConfigTest` enforce UX invariants on the JVM.
- **Roadmap:** Active roadmap and locked product decisions live in [`docs/ROADMAP.md`](docs/ROADMAP.md) (historical notes in `docs/AUDIT.md`, `docs/AUDIT_RESUME.md`, `IMPROVEMENTS.md`).

## Release & Emulator Pointer

- **Alias:** `mathxray` | **Package:** `com.happypuppy.mathx_ray` | **Canonical `Pixel_10` port:** `emulator-5560`
- **Local CI/CD & release:** `cd /Users/guy/dev/android/cicd && rex do rex/pipeline.lua app=mathxray mode=verify` (or `scripts/local-ci.sh --app mathxray`)
- **Workspace rules & live Play status:** `/Users/guy/dev/android/cicd/AGENTS.md` and `/Users/guy/dev/android/cicd/app-state.md`

## Agent Execution

- Use subagents (`invoke_subagent`, `run_workflow`, `/swarm`) and/or Rex panes running separate `agy` instances (`rex split` / `rex window new ... -- agy -i "..."` or `agy -p "..."`) as needed when parallelism, context isolation, or a live monitorable session makes sense. Skip delegation for trivial edits; isolate concurrent writers via `workspace: "share"` or `git worktree add`, and follow `/Users/guy/dev/android/AGENTS.md` (Section 4) and `android-orchestration`.
- Prompt the user **one decision or action at a time** (multiple choice via `ask_question` when available, with `(Recommended)` first and a brief reason; see `/Users/guy/dev/android/AGENTS.md` Section 5).
- **UI Controls:** Prefer clear, recognizable icons over text labels in buttons, toolbars, and compact controls whenever the meaning is obvious (pair icon-only controls with localized `contentDescription`, tooltips where helpful, and `>= 48.dp` touch targets; keep concise text only when an icon alone would be ambiguous).
