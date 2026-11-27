# Math X-Ray — Play Store Launch & Polish Roadmap

**Source of truth for multi-session work.** Read this file plus [AGENTS.md](../AGENTS.md) and `/Users/guy/dev/android/cicd/app-state.md` at the start of every session. Update checkboxes and the **Session Resume State** block at the end of every wave or session.

---

## Locked Product & Launch Decisions (2026-11-27)

1. **Clean Baseline:** `main` synced to `origin/main` at `9d5856c` (Wave 1 audit + Audit Waves A–C all merged, 84/84 unit tests, 0 lint errors, stale branches/worktrees cleaned).
2. **v1.0 Launch Scope:** Ship polished **Guided X-Ray** (**Waves 1 + 2 + 4 + 5**). Interactive **Quiz / "Try It!" Mode & Stickers (Wave 3)** are saved for **v1.1**.
3. **Wave 2 Fun, Graphics & Sound Picks:**
   - Tactile Canvas base-ten blocks (10x10 grids on hundred-flats, 10 segment notches on ten-sticks, highlights on ones-dots) + synced active-column X-Ray spotlight + spring regroup/carry animations.
   - Expressive `+ / -` Buddy mascot reactions in the lesson header + Finish celebration confetti (reduced-motion safe).
   - Synthesized classroom sound effects (`AudioTrack`/`SoundPool`, zero MP3 bloat: step pops, regroup chime, clamp thud, finish fanfare) + persisted Settings toggle.
   - Step Back button + tappable progress dots + Problem Challenge presets (`Across Zero`, `Double Regroup`, `Carry to 1000`, etc.).
   - *(Offline TextToSpeech Read-Aloud deferred out of v1.0.)*
4. **Typography:** Warm kid-friendly OFL font pair bundled offline in `res/font/`: **Nunito** (rounded UI & lesson copy) + **JetBrains Mono** (`tnum` tabular numerals for crisp aligned math digits).
5. **Google Play Audience:** **Kids & Families (`6–8`, `9–12`, `13+`)**. Zero ads, zero analytics/SDKs, zero network permission, zero data collected. Requires a public **Privacy Policy URL** (GitHub Pages) and parent-safe handling of any external links.

---

## Session Resume State

- **Current branch:** `main` (Wave 1 merged; ready to branch `wave-2/delight-fonts-sound`)
- **Completed waves:** Wave 1 (verified green: 88/88 unit tests, 30/30 `Pixel_10` instrumented tests, 0 lint errors / 13 dependency-only warnings)
- **Active wave:** Ready for **Wave 2** (bundled Nunito + JetBrains Mono fonts, M3 5-tier tonal surfaces, tactile Canvas base-ten blocks, active-column X-Ray spotlight, spring regroup animations, Buddy reactions + Finish confetti, synthesized classroom sound pack + Settings toggle, Challenge problem presets)
- **Play Console draft:** **Created** (`Math X-Ray`, `com.happypuppy.mathx_ray`, App ID **`4974206405729599259`**, [Dashboard](https://play.google.com/console/u/0/developers/8893200196755101944/app/4974206405729599259/app-dashboard))
- **Next action:** Push `main` (Wave 1 + roadmap update) and start **Wave 2**, or continue filling out Play Console **Set up your app** tasks (Privacy Policy URL, App Content, Store Listing).

---

## Wave 1 — Correctness, Adaptive Icon, Design Tokens & Step Back *(DONE)*

- [x] **P0 — Fix subtraction across zero** (e.g. `403 - 156`, `300 - 125`, `502 - 237`, `100 - 1`):
  - Added `Stage.UngroupHundredsForOnes`, `NeedOnesAcrossZero`, `TradeHundredsForOnes`, `acrossZero`, `isBorrowedTenStickTraded`, `isBorrowedTenStickSubtracted`, plus full numerical/drawing/TalkBack summary coverage and unit + instrumented tests.
- [x] **P0 — Fix Android 13+ monochrome launcher icon & `IconDuplicates`:**
  - Added `app/src/main/res/drawable/ic_launcher_monochrome.xml` (`evenOdd` Buddy cutout silhouette), updated `mipmap-anydpi/ic_launcher.xml` and `AndroidManifest.xml`, and removed duplicate `ic_launcher_round.*` files (cleared all 5 `IconDuplicates` lint warnings).
- [x] **P1 — Wire remaining Wave C design tokens & tablet layout hygiene:**
  - Wired `MaterialTheme.shapes`, `MathCardElevation`, `LessonTitle`, `LessonInstruction`, `LessonWarning`, `LessonAdvance`, and `PracticeRangeCaption` into `LessonPanel.kt` and `SettingsScreen.kt`; raised `Typography.labelSmall` to `12.sp`; capped `SettingsScreen` at `widthIn(max = 840.dp)` centered on tablets.
- [x] **P1 — Fix `PluralsCandidate` & small lint warnings:**
  - Converted lesson count strings in `res/values/strings.xml` + `LessonCopy.kt` to `<plurals>` (`1 Hundred / 1 Ten / 1 One`); fixed `Theme.kt` `UseKtx` (`toDrawable()`) and `LayoutResilienceTest.kt` `ComposableNaming` + `v2.createComposeRule`; removed `ExampleUnitTest.kt` and `ExampleInstrumentedTest.kt`.
- [x] **P1 — Respect Reduced Motion (`ANIMATOR_DURATION_SCALE == 0f`):**
  - Added `LocalReducedMotion` in `MathXRayTheme`; gated warning bounce in `LessonPanel.kt` and clamp shake in `InputCard.kt` (spring settle when motion is on).
- [x] **P1 — Step Back button & tappable step progress dots:**
  - Added `48.dp` Step Back `FilledTonalIconButton` and `48.dp` tappable `StepProgressDots` to `LessonPanel.kt`, wired in `SubtractionScreen.kt` and `AdditionScreen.kt`, and covered in `LessonAccessibilityTest`.

---

## Wave 2 — Visual Delight, Bundled Fonts, Tactile Graphics & Synthesized Sound

- [ ] **OFL Bundled Typography:**
  - Bundle **Nunito** (variable/weights) and **JetBrains Mono** (`tnum`) in `app/src/main/res/font/`.
  - Wire into `Type.kt` and `MathTypography.kt` with proper `lineHeight` (`1.2x-1.45x`) and `letterSpacing`.
- [ ] **M3 5-Tier Tonal Surface Hierarchy:**
  - Define `surfaceContainerLowest` through `surfaceContainerHighest` in `LightColorScheme` and `DarkColorScheme` (`Theme.kt`) + crisp `outlineVariant` borders in dark mode.
- [ ] **Tactile Canvas Base-Ten Manipulatives:**
  - Upgrade `DrawingView.kt` and `DrawingViewAdd.kt` from flat `Box`es to Canvas-drawn manipulatives: 10x10 grid lines on hundred-flats, 10 segment notches on ten-sticks, subtle highlight on ones-dots, and crisp animated strike-through strokes.
- [ ] **Active-Column X-Ray Spotlight & Spring Regroup Animations:**
  - Synchronize a subtle column highlight across both `NumericalView*` and `DrawingView*` matching the active lesson step (Ones / Tens / Hundreds).
  - Use physics springs for borrowed pieces fanning out and carried pieces appearing (gated by `LocalReducedMotion`).
- [ ] **Expressive Buddy Mascot & Finish Confetti:**
  - Render a compact `+ / -` Buddy badge in `LessonPanel` that reacts to `StepKind` (curious, surprised on "More on the Floor!", celebrating on Finish).
  - Add a lightweight Canvas confetti celebration burst on `Finish` (gated by `LocalReducedMotion`).
- [ ] **Synthesized Classroom Sound Pack (`AudioTrack` / `SoundPool`):**
  - Generate warm offline chimes in code (zero audio asset bloat): ascending step marimba pop, regroup/carry sparkle glide, soft clamp thud, and 3-note finish fanfare.
  - Add persisted `sound_effects` toggle (default `true`) in `SettingsRepository` + `SettingsScreen`.
- [ ] **Problem Challenge Presets:**
  - Add a quick Challenge picker (compact sheet/dialog or top-bar menu next to Randomize) with targeted instructive generators: *No Regroup*, *Borrow Once*, *Double Regroup*, *Across Zero (e.g. 403 - 156)*, and *Carry to 1,000!* (with unit tests in `RandomProblemTest`).

---

## Wave 3 — Interactive Practice Mode & Stickers *(Planned for v1.1, post-launch)*

- [ ] **"Try It!" Quiz toggle:** Ask the learner to predict the regroup choice or next digit before X-Ray reveals it; reveal X-Ray automatically on a miss.
- [ ] **Local Progress & Sticker Tray:** Track solved problems locally in DataStore and unlock cheerful Buddy stickers (zero accounts, zero dark patterns).
- [ ] **Optional Read-Aloud TTS:** Speaker button in `LessonPanel` using offline Android `TextToSpeech`.

---

## Wave 4 — Automated UX Guards, Toolchain Sync & Pre-Release Verification

- [ ] **UX Verification Ladder (`android-ux-design §7`):**
  - Add Compose ATF (`enableAccessibilityChecks()`) instrumented test suite across Subtraction, Addition, and Settings (portrait + landscape/rail).
  - Add fast JVM guards: `BrandColorSchemeTest` (pins all M3 color roles + typography), `StringLiteralGuardTest` (blocks raw UI strings outside theme/tests).
  - Add `androidx.core:core-splashscreen` with branded Buddy `ic_splash.xml` + `values*/colors.xml` splash parity test.
- [ ] **Toolchain Sync (check latest versions online first, never downgrade):**
  - Align Gradle, AGP, Kotlin, Compose BOM, and `compileSdk` with sibling apps (`MemoryLights`, `SimpleDayCounter`) while keeping `targetSdk >= 36`.
- [ ] **Full `Pixel_10` (`emulator-5560`) & Local Preflight Verification:**
  - Run all unit tests, instrumented + ATF tests, `2.0x` font scale, reduced motion (`animator_duration_scale 0`), pseudolocales (`en-XA`, `ar-XB`), `lintRelease`, signed `bundleRelease`, `gplay preflight`, 16 KB ELF alignment, and R8 minified APK smoke test.

---

## Wave 5 — Google Play Store Onboarding & v1.0.0 Launch

- [x] **Play Console App Draft created (`HappyPuppyApps`, App ID `4974206405729599259`):**
  - Created **Math X-Ray** (`com.happypuppy.mathx_ray`, `App`, `Free`, `en-US`) on 2026-11-27.
- [ ] **Play Console App Content & Declarations:**
  - Complete App Content declarations: Privacy Policy URL, Ads (`No`), Content Rating (IARC `Everyone`), Target Audience & Kids/Families (`6-8`, `9-12`, `13+`), Data Safety (`No data collected or shared`), Government/Health/Financial (`No`).
  - Verify Account-level CI service account permissions (`play-ci-testing`, `play-ci-production`).
- [ ] **Privacy Policy & Parent-Safe About:**
  - Publish `privacy.html` via GitHub Pages (`https://guyguy2.github.io/MathXRay/privacy.html`) and add a parent-safe Privacy Policy link in `SettingsScreen`.
- [ ] **Upload Keystore:**
  - Generate `~/.config/android-cicd/keystores/key_mathXRay.p12` (PKCS12, alias `upload`), back up in LastPass + Dropbox, configure local git-ignored `keystore.properties`.
- [ ] **Store Listing & Graphics:**
  - Update [docs/play-store-listing.md](play-store-listing.md) (accurate button labels, `HappyPuppyApps`, Privacy Policy URL, support email).
  - Produce `512x512` hi-res icon, `1024x500` feature graphic, and phone + 7"/10" tablet screenshots from `Pixel_10`.
- [ ] **First Manual Internal Upload + Local Rex Release:**
  - Upload first signed `app-release.aab` (`1.0.0`, `versionCode 1`) manually to `internal` and choose **Google-generated Play App Signing key**.
  - Smoke test via Play Internal opt-in, then ship/promote to Production via `/Users/guy/dev/android/cicd` local Rex pipeline and update `cicd/app-state.md` + `cicd/release-log.md`.
