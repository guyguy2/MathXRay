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

- **Current branch:** `main` (Waves 1-5 + Option A complete; `1.0.0 (1)` in Google Play Production review; `1.1.0 (2)` verified locally and ready for post-launch release)
- **Completed waves:**
  - Wave 1 (verified green: 88/88 unit tests, 30/30 `Pixel_10` instrumented tests, 0 lint errors)
  - Wave 2 (verified green: 104/104 unit tests, 31/31 `Pixel_10` instrumented tests, 0 lint errors, R8 `assembleRelease` green)
  - Wave 3 + Option A (`1.1.0 (2)` verified green: 4 WCAG-verified color themes, synced place-value column hues, tap-bounce blocks + X-Ray scan beam + parabolic regroup/carry bursts, full-screen confetti, 3 synthesized sound packs + offline Read-Aloud TTS, "Try It!" Quiz mode + 8 Buddy Stickers, Option A Settings + dedicated `AboutScreen` with Happy Puppy logo & parent-gated Rate on Google Play, refreshed `docs/store-assets/` screenshots; `127/127` unit tests, `43/43` `Pixel_10` instrumented/ATF tests, `lintDebug`/`lintRelease` `0` errors, `gplay preflight` `0` errors, 16 KB ELF aligned, R8 minified release APK smoke green)
  - Wave 4 (verified green: Gradle `9.9.2`, AGP `9.5.3`, Kotlin `2.4.21`, Compose BOM `2026.11.01`, `compileSdk 37.1`, `targetSdk 36`, `core-splashscreen 1.2.0`; 117/117 unit tests, 39/39 `Pixel_10` instrumented/ATF tests with zero allow-list, 0 lint errors, `gplay preflight` 0 errors, 16 KB ELF aligned, R8 minified release APK smoke green)
  - Wave 5 (Play Console App ID `4974206405729599259`, 10/10 App Content declarations incl. Kids/Families & Teacher Approved opt-in, Privacy Policy live, `key_mathXRay.p12` backed up to Dropbox & LastPass, signed `1.0.0 (1)` AAB submitted to Production for review on 2026-11-28)
- **Active wave:** Monitoring `1.0.0 (1)` initial Google Play review; `1.1.0 (2)` staged locally on `main`
- **Play Console:** **In Initial Review** (`Math X-Ray`, `com.happypuppy.mathx_ray`, App ID **`4974206405729599259`**, [Dashboard](https://play.google.com/console/u/0/developers/8893200196755101944/app/4974206405729599259/app-dashboard))
- **Next action:** Confirm `1.0.0 (1)` goes live on Google Play, then ship `1.1.0 (2)` (plus refreshed `docs/store-assets/` screenshots) via `/Users/guy/dev/android/cicd` local Rex/GPP pipeline.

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

## Wave 2 — Visual Delight, Bundled Fonts, Tactile Graphics & Synthesized Sound *(DONE)*

- [x] **OFL Bundled Typography:**
  - Bundled variable **Nunito** (regular + italic) and **JetBrains Mono** (`tnum`) in `app/src/main/res/font/`.
  - Wired into `Type.kt` and `MathTypography.kt` with tuned `lineHeight` (`1.2x-1.45x`) and `letterSpacing`, plus OFL credits in Settings About.
- [x] **M3 5-Tier Tonal Surface Hierarchy:**
  - Defined `surfaceContainerLowest` through `surfaceContainerHighest` + `outlineVariant` in `LightColorScheme` and `DarkColorScheme` (`Color.kt`, `Theme.kt`), wired across cards, bars, and proof boards, and verified >= 4.5:1 contrast in `ThemeContrastTest`.
- [x] **Tactile Canvas Base-Ten Manipulatives:**
  - Added `BaseTenBlocks.kt` and upgraded `DrawingView.kt` and `DrawingViewAdd.kt` to Canvas-drawn manipulatives: 10x10 grid lines on hundred-flats, 10 segment notches on ten-sticks, glossy highlights on ones-dots, 3D-hint thousand cubes, and animated strike-through strokes (`StrikeThrough.kt`).
- [x] **Active-Column X-Ray Spotlight & Spring Regroup Animations:**
  - Added `ActivePlace.kt` and synchronized primary/secondary column spotlights across `NumericalView*` (`drawBehind`) and `ProofDrawing`/`ProofPlace`.
  - Added spring physics for borrowed pieces fanning out and carried pieces hopping across (strictly gated by `LocalReducedMotion`).
- [x] **Expressive Buddy Mascot & Finish Confetti:**
  - Added `BuddyMascot.kt` (`+ / −` Buddy badge in `LessonPanel` reacting to Curious / Thinking / Surprised / Proud moods) and `FinishConfetti.kt` (lightweight Canvas confetti burst on Finish, gated by `LocalReducedMotion`).
- [x] **Synthesized Classroom Sound Pack (`AudioTrack`):**
  - Added pure-Kotlin `ClassroomSoundSynth.kt` + off-main-thread `ClassroomSoundPlayer.kt` (`LocalSoundPlayer`, zero audio asset bloat): ascending pentatonic marimba step pops, regroup sparkle chime, soft clamp thud, and 3-note finish fanfare + unit tests in `ClassroomSoundSynthTest`.
  - Added persisted `sound_effects` toggle (default `true`) in `SettingsRepository` + `SettingsScreen`.
- [x] **Problem Challenge Presets:**
  - Added `SubtractionChallenge` (*No Regroup*, *Borrow Once*, *Double Regroup*, *Across Zero*) and `AdditionChallenge` (*No Regroup*, *Carry Once*, *Double Regroup*, *Carry to 1,000!*) generators in `RandomProblem.kt`, `ChallengeSheet.kt` picker next to Randomize, unit tests in `RandomProblemTest`, and instrumented flow test in `NavigationTest`.

---

## Wave 3 — Interactive Practice Mode & Stickers *(DONE - staged for v1.1.0)*

- [x] **"Try It!" Quiz toggle:** Predict regroup choices or column digits before X-Ray reveals them, with encouraging hints and a `"Show X-Ray"` reveal fallback.
- [x] **Local Progress & Sticker Tray:** Track solved problems locally in DataStore and unlock 8 cheerful Buddy stickers (`StickerTrayDialog`).
- [x] **Optional Read-Aloud TTS:** Speaker button in `LessonPanel` using offline Android `TextToSpeech`.
- [x] **Option A Settings, Dedicated `AboutScreen`, Color Themes & Sound Packs:** 4 WCAG-verified palettes (`Playroom`, `X-Ray Lab`, `Sunny Studio`, `Ocean`), 3 synthesized sound packs (`Marimba`, `Arcade`, `Toy Pop`), interactive tap-bounce blocks + X-Ray scan beam + flying regroup/carry bursts, full-screen confetti, dedicated `AboutScreen` with Happy Puppy Apps logo & parent-gated Rate on Google Play.

---

## Wave 4 — Automated UX Guards, Toolchain Sync & Pre-Release Verification *(DONE)*

- [x] **UX Verification Ladder (`android-ux-design §7`):**
  - Added Compose ATF (`enableAccessibilityChecks()`, zero allow-list) instrumented test suite in `ScreenAccessibilityTest.kt` (`ScreenAccessibilityTest`, `AdaptiveScreenAccessibilityTest`, `StartupSplashInstrumentedTest`) across Subtraction, Addition, Settings, and Challenge sheets (portrait + wide landscape, Light + Dark, reduced motion).
  - Added fast JVM guards: `BrandColorSchemeTest` (pins all M3 color roles, 5-tier monotonic surface ladder, Nunito + JetBrains Mono typography), `StringLiteralGuardTest` (blocks raw UI strings, `Color.Gray*`, and raw `.sp` overrides outside `ui/theme`), and `SplashParityTest`.
  - Added `androidx.core:core-splashscreen:1.2.0` with branded Buddy `ic_splash.xml`, `Theme.MathXRay.Starting`, and `values*/colors.xml` parity (`#FFF8FAFC` / `#FF0F172A`).
- [x] **Toolchain Sync (checked latest stable versions online, zero downgrades):**
  - Upgraded to Gradle `9.9.2`, AGP `9.5.3`, Kotlin `2.4.21`, Compose BOM `2026.11.01`, `compileSdk 37.1`, `targetSdk 36`, `core-ktx 1.19.1`, `lifecycle 2.11.1`, `datastore 1.3.0`, `coroutines-test 1.11.0`, `concurrent-futures 1.3.0` (removed obsolete `Instantiatable` lint workaround).
- [x] **Full `Pixel_10` (`emulator-5560`) & Local Preflight Verification:**
  - Verified `115/115` unit tests, `38/38` instrumented + ATF tests on `Pixel_10`, `lintDebug`/`lintRelease` (`0` errors), `bundleRelease`, `gplay preflight` (`0` errors), 16 KB ELF alignment (`p_align == 16384`) on all 64-bit `.so` libraries, and R8-minified release APK smoke test on `Pixel_10`.

---

## Wave 5 - Google Play Store Onboarding & v1.0.0 Launch *(DONE - IN REVIEW)*

- [x] **Play Console App Draft created (`HappyPuppyApps`, App ID `4974206405729599259`):**
  - Created **Math X-Ray** (`com.happypuppy.mathx_ray`, `App`, `Free`, `en-US`) on 2026-11-27.
- [x] **Play Console App Content & Declarations:**
  - Completed all 10/10 App Content declarations on 2026-11-28: Privacy Policy URL, Ads (`No`), Content Rating (IARC `Everyone` / PEGI 3 / USK All ages), Target Audience & Kids/Families (`6-8`, `9-12`, `13-15`, `16-17`, `18+`, Teacher Approved opted in), Data Safety (`No data collected or shared` + Families Policy badge), Government/Health/Financial (`No`).
  - Account-level CI service account permissions (`play-ci-testing`, `play-ci-production`) active.
- [x] **Privacy Policy & Parent-Safe About:**
  - Published `docs/privacy.html` via GitHub Pages (`https://guyguy2.github.io/MathXRay/privacy.html`) and added a parent-safe Privacy Policy link (`ParentGateDialog` adult multiplication gate + `ActivityNotFoundException` fallback) in `SettingsScreen`.
- [x] **Upload Keystore:**
  - Generated `~/.config/android-cicd/keystores/key_mathXRay.p12` (PKCS12, RSA 4096-bit, alias `upload`, SHA-256 `E8:93:CE:E9:58:3C:20:71:9D:6E:D0:C6:7A:4A:81:11:58:D7:64:4B:61:DD:A1:A7:67:39:A3:7B:59:13:29:58`), saved password in macOS Login Keychain (`android-cicd:com.happypuppy.mathx_ray` / `upload`), configured git-ignored `keystore.properties`, backed up to Dropbox & LastPass (`Android upload key: Math X-Ray`), and built/verified signed `1.0.0 (1)` AAB (`~/.local/share/android-cicd/artifacts/com.happypuppy.mathx_ray/1/app-release.aab`).
- [x] **Store Listing & Graphics:**
  - Updated [docs/play-store-listing.md](play-store-listing.md) and added [docs/store-assets/store_listing.md](store-assets/store_listing.md) for `play-store-sync.py validate mathxray`.
  - Rolled out **Glossy Base-Ten Math Magnifier** across adaptive launcher mipmaps, monochrome icon, splash icon, `512x512` store icon (`docs/store-assets/icon_512.png`), `1024x500` feature graphic (`docs/store-assets/feature_graphic_1024x500.png`), 6 phone screenshots + 2 tablet screenshots from `Pixel_10`, and rebuilt signed `1.0.0 (1)` AAB (`4.53 MB`).
- [x] **First Manual Production Upload & Submission (2026-11-28):**
  - Uploaded signed `app-release.aab` (`1.0.0`, `versionCode 1`) manually to **Production** with **Google-generated Play App Signing key** (`0` errors, 177 countries + Rest of World, 100% rollout, Managed publishing off), submitted all 11 changes for Google Play review, and updated `cicd/app-state.md`. Future releases can use `/Users/guy/dev/android/cicd` local Rex/GPP pipeline directly.
