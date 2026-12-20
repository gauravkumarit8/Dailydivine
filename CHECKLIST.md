# DailyDivine — Implementation Checklist

Tracks actual engineering progress against the PRD (v1.1) Section 29 sprint plan.
Updated as work lands in this repo — not aspirational, reflects what's really here.

Legend: ✅ done & present in repo · 🟡 partial/stubbed · ⬜ not started

---

## Sprint 1 — Foundation

| Task | Status | Notes |
|---|---|---|
| Project setup (Gradle, `settings.gradle.kts`, `.devcontainer`) | ✅ | Builds against Gradle 8.4, AGP 8.2.2, Kotlin 1.9.22 |
| Working `./gradlew` wrapper | ✅ | Generated and verified locally — points at Gradle 8.4 |
| Room database with all entities | ✅ | 9 entities incl. `ContentVersion` (v1.1) — see `data/local/entity/` |
| Additive schema migration (no data loss) | ✅ | `AppDatabase.MIGRATION_1_2`, wired in `DatabaseModule` — deliberately **not** `fallbackToDestructiveMigration()` |
| Content loader (JSON → Room) | ✅ | `ContentLoader.kt` — parses `assets/content/*.json` |
| Sample content file | 🟡 | `hinduism_en.json` has 5 real verses in the correct schema; full 730×11 content library is a **content-authoring task**, not engineering — not attempted here |
| Base theme / design system | ✅ | `ui/theme/` — per-religion color palettes (Section 20.1), typography scale |
| Navigation graph | ✅ | `ui/navigation/NavGraph.kt` — onboarding + Home wired; Library/Alarm/Settings routes reserved |
| Hilt DI setup | ✅ | `DailyDivineApp`, `di/DatabaseModule.kt`, `di/AppModule.kt` |
| Launcher icons | ✅ | Generated at all 5 mipmap densities (placeholder art — swap before release) |

## Sprint 2 — Onboarding + Home

| Task | Status | Notes |
|---|---|---|
| Onboarding flow (5 screens) | ✅ | `WelcomeScreen`, `ReligionSelectScreen`, `LanguageSelectScreen`, `AlarmSetupScreen`, `PermissionScreen` |
| Religion/language selection UI | ✅ | 7-religion grid (S03), language list filtered per religion (S04) via `util/Religions.kt`. **Now also editable post-onboarding from Settings** (F001-R04) — see Sprint 7 section |
| DataStore preferences | ✅ | `data/local/datastore/UserPreferences.kt` — religion, language, install date, onboarding-completed, notifications-granted all persisted. Wired into onboarding via a shared `OnboardingViewModel` scoped to a nested nav graph (all 5 screens share one instance/one set of in-progress selections) |
| Home screen UI | ✅ | `HomeScreen.kt` — greeting (now shows the real selected religion name), verse card, streak card |
| Daily verse display logic | ✅ | `VerseRepository.getDailyVerse()` — deterministic day-number algorithm (API Contract 1), now fed by the **real** persisted `religionId`/install date via `HomeViewModel`, not a hardcoded placeholder |
| Day number calculation | ✅ | Implemented + matches PRD Section 19 contract exactly |
| Returning-user start destination | ✅ | `MainViewModel` resolves `onboardingCompleted` from DataStore and gates the splash screen (`setKeepOnScreenCondition`) until known — a returning user lands on Home directly, never re-sees Welcome |
| Content actually loads on onboarding completion | ✅ | `OnboardingViewModel.completeOnboarding()` now calls `ContentMigrationManager.migrateIfNeeded()` for the selected religion — previously built (Sprint 1) but never invoked anywhere. Only Hinduism has real sample content (`hinduism_en.json`); other religions show a clear empty-state message rather than a blank/confusing screen |
| Real Android notification permission (`POST_NOTIFICATIONS`) | ⬜ | Permission screen (S06) records the user's stated preference to DataStore but does not yet trigger the actual system permission dialog — needs an `ActivityResultContracts.RequestPermission` launcher wired from `MainActivity`. Flagged inline in `PermissionScreen.kt` |

## Sprint 3 — Core Features (Streaks, Bookmarks, Share)

| Task | Status | Notes |
|---|---|---|
| Streak tracking | ✅ | `StreakRepository.calculateStreak()` — consecutive-day walk, milestone lookup |
| Milestone badges (data) | ✅ | `StreakInfo.MILESTONES` — all 10 badges from Section 6.2 |
| Milestone badge animations | ⬜ | Needs Lottie asset + `BadgeAnimation.kt` composable |
| Bookmark/Favorites | ✅ | `BookmarkRepository` wraps `BookmarkDao`; wired into `HomeViewModel`/`HomeScreen` so the bookmark icon on the daily verse toggles and persists. **Real Favorites list screen added this session** — `LibraryScreen` now shows all bookmarked verses via `LibraryViewModel`, previously `getBookmarkedVerses()` existed unused |
| Copy/share functionality | ✅ | Copy uses Compose's `LocalClipboardManager`. **Share as image now wired this session** — see F008 row below |
| Share image generation | ✅ | **New this session.** `ShareImageGenerator` renders a real 1080x1080 PNG via `android.graphics.Canvas` (religion-themed gradient background reusing existing palettes, verse text, source, "DailyDivine" watermark), saved via `FileProvider` and shared through Android's native share sheet. Scope note: 1 template per religion (not PRD's full "10 templates," which is design-asset work), square format only (1080x1920 story variant is a follow-up) |

## Sprint 4 — Alarm System ⭐ (v1.1 changes live here)

| Task | Status | Notes |
|---|---|---|
| `AlarmScheduler` (schedule/cancel/snooze) | ✅ | Includes v1.1 exact-alarm fallback |
| **F004-R25 (v1.1): exact-alarm permission fallback** | ✅ | `canScheduleExactAlarms()` gates `setAlarmClock()` vs `setWindow()`; reliability banner in `AlarmSetupScreen` |
| **F004-R19 (v1.1): escalation / auto-snooze cap** | ✅ | `AlarmEscalationController` — **unit-tested and verified standalone** (11/11 assertions pass) |
| `AlarmService` (foreground service, tone playback) | ✅ | Drives the escalation loop, volume ramp, WakeLock. Now also handles `ACTION_STOP` (sent by `AlarmRingActivity`) and launches the ring screen via a full-screen notification intent |
| `AlarmReceiver` | ✅ | Starts the foreground service |
| `BootReceiver` (reschedule after reboot) | ✅ | Now a real `@AndroidEntryPoint` receiver, Hilt-injects `AlarmRepository`, calls `rescheduleAllEnabled()` on `ACTION_BOOT_COMPLETED` — was a TODO stub before this session |
| `AlarmRepository` (Room + AlarmScheduler wiring) | ✅ | **New this session.** Closes the gap where `Alarm` entities and `AlarmScheduler` existed but were never connected — every create/update/delete now both persists to Room AND (re)schedules or cancels the real system alarm in one call, so they can't drift out of sync |
| **Onboarding actually creates a real alarm** | ✅ | **New this session.** Previously "Set Alarm →" and "Skip, I'll set up later" did the *exact same thing* (both just navigated forward) — no alarm was ever created either way, regardless of which button was tapped. `OnboardingViewModel` now tracks `wantsAlarm` distinctly per button and calls `AlarmRepository.createAndSchedule()` on completion only when true |
| Alarm ring screen (S08) | ✅ | **New this session.** `AlarmRingActivity.kt` — Snooze / Wake Up & Read buttons, current time display, back-press absorbed (can't silently dismiss an alarm). Verse preview (first line of today's verse) deliberately deferred — needs a `VerseRepository` lookup keyed off the alarm, tracked below |
| **API 26 lock-screen fallback** | ✅ | **New this session.** `showWhenLocked`/`turnScreenOn` manifest attributes only take effect on API 27+; `AlarmRingActivity` now also sets the older `WindowManager.LayoutParams` flags (`FLAG_SHOW_WHEN_LOCKED`, `FLAG_TURN_SCREEN_ON`, `FLAG_DISMISS_KEYGUARD`) for exactly API 26, this project's `minSdk` floor |
| Alarm tone playback (real audio) | 🟡 | `AlarmService` plays from `res/raw/`; only a **placeholder** `temple_bell.mp3` exists — needs real royalty-free audio (Appendix B) |
| Alarm configuration UI (S11) | ✅ | `AlarmListScreen` — list, toggle enable/disable, edit time (reuses the shared `TimePickerDialog`), toggle TTS, delete, and add a new alarm. Everything routes through `AlarmRepository` so Room and the real scheduled alarm never drift apart. **Now also surfaces two reliability banners** (exact-alarm permission, battery optimization) with buttons that genuinely open the relevant system Settings screens — see the 2026-09-22 log entry |
| **Exact-alarm permission actually requestable** | ✅ | **Fixed this session — see log.** The "Enable exact alarms" button previously did nothing useful (only re-checked a status, never opened Settings); now launches the real system screen and re-checks automatically on return |
| **Battery-optimization exemption (F004-R24)** | ✅ | **New this session.** Explicitly required by the PRD, never implemented. Banner + button in the Alarm tab launches the real system exemption dialog |
| **Per-religion theming actually applied** | ✅ | **Fixed this session.** `MainActivity` never passed the user's religion into `DailyDivineTheme`, so every user always saw the default teal palette regardless of selection |
| Verse preview on the ring screen | ✅ | `AlarmRingViewModel` fetches today's verse for the user's religion and shows its first sentence on `AlarmRingActivity` |
| Time picker in onboarding (S05) | ✅ | **New this session.** Real Material3 `TimePicker` in an `AlertDialog`, replacing the static "5:30 AM" text — user can now actually pick their alarm time |
| Real notification permission request | ✅ | **New this session.** `PermissionScreen` now triggers Android's actual `POST_NOTIFICATIONS` runtime dialog (API 33+) via `rememberLauncherForActivityResult`, called directly from the composable — no `MainActivity`-level plumbing needed |
| Unit tests: `AlarmEscalationControllerTest` | ✅ | 4 test cases, verified passing |

## Sprint 5 — Audio & TTS

| Task | Status | Notes |
|---|---|---|
| TTS integration | ✅ | `TTSManager.kt` — matches PRD Section 12.1 exactly |
| TTS wired into Home screen play button | ✅ | `HomeViewModel` owns a `TTSManager` instance (initialized once, shut down in `onCleared()`), Play button actually speaks the verse aloud and toggles to a Stop icon. **Completion callback added this session** — `isSpeaking` now reflects real TTS engine state via `UtteranceProgressListener`, not just "we asked it to speak" |
| Mini player UI | ⬜ | Not started |
| Background playback service (prayers) | ⬜ | Not started |

## Sprint 6 — Library & Search
Library route now has a real (if minimal) screen — see the "What's Next" entry below. Category browsing, search, verse detail, history: still ⬜, not started.

## Sprint 7 — Monetization & Polish

| Task | Status | Notes |
|---|---|---|
| **SEC-11 (v1.1): UMP dependency added** | ✅ | `user-messaging-platform:2.2.0` in `app/build.gradle.kts` |
| `ConsentManager` wrapper | ⬜ | Dependency present, class not yet written |
| AdMob integration | ⬜ | Not started (gate on ConsentManager per SEC-11) |
| Play Billing integration | ⬜ | Dependency present (`billing-ktx`), no code yet |
| Dark mode | ✅ | `DailyDivineTheme` supports `darkTheme` param via system default |

## Sprint 8 — Content & Testing

| Task | Status | Notes |
|---|---|---|
| **F002-R13 (v1.1): Content Migration Manager** | ✅ | `ContentMigrationManager.kt` — diff-based insert, version-gated, never truncates |
| Migration unit tests | ✅ | `ContentMigrationManagerTest.kt` — 3 test cases (first install, version bump, no-op) using DAO fakes |
| Full 730-verse content × 11 files | ⬜ | Content-authoring task, out of scope for this engineering pass |
| Integration/instrumented tests | ⬜ | Needs a connected device/emulator — not runnable in this sandbox |

## Sprint 9 — Launch Prep
All ⬜ — not started this pass (widget, notifications, Play Store assets).

## Sprint 10 — Launch
Not applicable yet.

---

## v1.1 Change Verification Summary

| Change | Implemented | Verified |
|---|---|---|
| F004-R19 — alarm escalation/auto-snooze | ✅ `AlarmEscalationController.kt` | ✅ Compiled + ran standalone with `kotlinc`; **11/11 assertions passed**, incl. proof the loop always terminates within 6 cycles instead of looping forever or going silent |
| F004-R25 — exact-alarm permission fallback | ✅ `AlarmScheduler.kt` | 🟡 Logic reviewed; needs a physical API 31+ device to verify the real `setWindow()` fallback fires (can't emulate `AlarmManager.canScheduleExactAlarms()` outside Android) |
| F002-R13 — Content Migration Manager | ✅ `ContentMigrationManager.kt` | ✅ Diff/insert/version-stamp contract verified via `ContentMigrationManagerTest.kt` (DAO-fake based — see in-file note on the one known gap: `ContentLoader` itself needs a `ContentSource` interface extraction to be exercised end-to-end in a plain JVM test) |
| SEC-11 — UMP consent gate | 🟡 Dependency wired | ⬜ `ConsentManager` class not yet written |
| ASO workstream | N/A (process, not code) | — Tracked in `DailyDivine_Implementation_Task_Plan.docx`, Sprint 9 |

---

## Known Gaps / Honest Limitations

1. **This was built in a sandboxed environment without the Android SDK or an emulator.** Every file here is real, hand-written Kotlin — not templated boilerplate — but the project has **not** been run through a full `./gradlew assembleDebug`. What *has* been verified:
   - `AlarmEscalationController` compiled and executed standalone with `kotlinc` (zero Android dependencies by design), all assertions passing.
   - The Gradle wrapper (`./gradlew`) was actually generated and points at a real Gradle 8.4 distribution.
   - JSON content matches the Kotlin data classes field-for-field.
   - The Room migration is additive-only (no `fallbackToDestructiveMigration()`), which is the actual mechanism the F002-R13 fix depends on.
2. **First real build should happen in GitHub Codespaces** per the PRD's own Section 17 — that's where `./gradlew assembleDebug` will surface any remaining wiring issues (e.g. the `BootReceiver` DB access TODO).
3. Full religious content (730 verses × 11 religion/language files) is a content-authoring and licensing effort, not something to fabricate — only a 5-verse Hinduism sample is included to prove the pipeline.
4. Placeholder assets: launcher icon (generated, not designed) and one placeholder `temple_bell.mp3` (a stub file, not real audio) — both flagged inline in code comments.

---

## Next Session Priorities (suggested order)
1. Open in Codespaces, run `./gradlew assembleDebug`, fix whatever the real compiler finds.
2. Wire DataStore into onboarding (closes the Sprint 2 gap).
3. Build `AlarmRingActivity` (S08) — the escalation controller has nothing to interact with yet.
4. Extract `ContentSource` interface so `ContentMigrationManager` gets a true end-to-end unit test, not just its DAO contract.

---

## Environment / Build Issues Log

Real problems hit while actually running this in Codespaces, and how they were fixed. Append to this, don't just overwrite — it's the debugging history.

### 2026-09-09 — `./gradlew assembleDebug` fails immediately, `BUILD FAILED`, cryptic `* What went wrong: 25.0.4.1`

**Symptom:** first real build attempt in the pushed Codespace failed before compiling anything. `java -version` in that terminal showed **OpenJDK 25.0.4.1** (Microsoft build) as the active JDK.

**Root cause:** Gradle 8.4 (this project's wrapper version) officially only runs on JVM 17–21 (some later 8.x patches stretch to 24). It does **not** run on JDK 25 — that requires **Gradle 9.1.0+**, confirmed against Gradle's own compatibility matrix. The Codespace's default `java` resolved to a JDK 25 the base machine ships, overriding/ignoring the JDK 17 our `.devcontainer/devcontainer.json` asks for — almost certainly because **the container was never rebuilt** after `.devcontainer/` was pushed (GitHub Codespaces doesn't auto-rebuild an already-running codespace when devcontainer config changes land on `main`).

**Why not just upgrade Gradle to 9.1+?** Because AGP (Android Gradle Plugin) 9.0+ requires Gradle 9.1+ *and* is a major release with breaking changes (built-in Kotlin support replaces the separate `org.jetbrains.kotlin.android` plugin, DSL changes). That's a real migration, not a quick fix, and this project doesn't need JDK 25 for anything — it only needs *a* supported JDK to run the Gradle daemon. Pinning to JDK 17 (which the devcontainer already installs) is the lower-risk fix.

**Fix applied:**
1. `.devcontainer/devcontainer.json` — added `containerEnv.JAVA_HOME` pinned to the SDKMAN-managed `.../candidates/java/current` path the `java:17` feature maintains, so the Gradle daemon uses 17 regardless of what else is on the base image's `PATH`.
2. `.devcontainer/setup.sh` — now explicitly runs `sdk default java <17.x-tem>` and exports/persists `JAVA_HOME`/`PATH` to `~/.bashrc`, with a printed fallback recovery procedure if SDKMAN isn't where expected.

**What you need to do:** Command Palette → **"Codespaces: Rebuild Container"** (or delete and recreate the Codespace from the latest `main`) so the updated devcontainer config actually takes effect — pushing the file alone doesn't retroactively fix an already-running container.

**If you can't rebuild right now**, unblock the current terminal directly:
```bash
ls /usr/local/sdkman/candidates/java/        # find the 17.x-tem folder name
export JAVA_HOME=/usr/local/sdkman/candidates/java/<that-folder>
export PATH=$JAVA_HOME/bin:$PATH
java -version                                 # confirm it now says 17.x
./gradlew assembleDebug
```
If there's no `/usr/local/sdkman` directory at all, the `java:17` devcontainer feature never ran — that's the rebuild-container case, not a JAVA_HOME problem.

**Status:** ✅ Fixed and verified — the JDK/SDK environment issues are resolved. See the next entry for the first real code bug this build actually caught.

### 2026-09-09 — First real code bug, caught by an actual `./gradlew assembleDebug`: `processDebugResources FAILED`

**Symptom:** with JDK and Android SDK both correctly resolved, the build reached real resource linking and failed:
```
error: style attribute 'android:attr/windowShowWhenLocked' not found.
error: style attribute 'android:attr/windowTurnScreenOn' not found.
```

**Root cause:** genuinely my mistake, not an environment problem. `res/values/themes.xml` declared `Theme.DailyDivine.AlarmRing` with `<item name="android:windowShowWhenLocked">` and `<item name="android:windowTurnScreenOn">` — **these theme attributes don't exist in the Android framework.** I conflated them with the real mechanism: `showWhenLocked` and `turnScreenOn` are **`<activity>` manifest attributes** (added API 27), not style/theme items. On top of that, the manifest itself had the attribute name slightly wrong too (`android:showOnLockScreen`, which also isn't real — the correct name is `android:showWhenLocked`).

**Fix applied:**
1. `AndroidManifest.xml` — `android:showOnLockScreen` → `android:showWhenLocked` (the real attribute) on `AlarmRingActivity`.
2. `res/values/themes.xml` — removed both invalid `<item>` lines; `Theme.DailyDivine.AlarmRing` is now just a plain style with no bogus attributes, since the lock-screen behavior lives on the `<activity>` element instead.
3. Swept every other XML resource in the project for the same class of mistake (`grep` for `android:window*`/`android:show*`/`android:turn*`) — this was the only occurrence.
4. Noted a real follow-up: `showWhenLocked`/`turnScreenOn` only take effect on API 27+, but this project's `minSdk` is 26. `AlarmRingActivity` (not yet built) should additionally set `WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED`/`FLAG_TURN_SCREEN_ON` at runtime as an API 26 fallback.

**Status:** ✅ Fixed in this repo. **Not yet re-verified against a real Gradle build** — please pull and re-run `./gradlew assembleDebug`; if resource linking passes, that confirms this specific fix and the build should move on to actually compiling the Kotlin sources, which is the first real test of everything in `alarm/`, `data/`, and `ui/`.

### 2026-09-09 — Second real code bug, caught by KSP during Kotlin compilation: `kspDebugKotlin FAILED`

**Symptom:** resource linking passed (previous fix confirmed working). Next failure was in annotation processing:
```
e: [ksp] .../Converters.kt:8: Class is referenced as a converter but it does not have any converter methods.
w: [ksp] .../AppDatabase.kt:27: Schema export directory was not provided...
e: Error occurred in KSP, check log for detail
```

**Root cause (the blocking error):** `AppDatabase` declared `@TypeConverters(Converters::class)`, but `Converters.kt` was an intentionally-empty placeholder class with zero `@TypeConverter`-annotated methods. Room's KSP processor now hard-fails on that combination rather than silently ignoring it — reasonable behavior on Room's part, this was genuinely dead/premature code on mine. None of the current entities need a converter (every field is a Room-native primitive), so the annotation shouldn't have been there yet.

**Root cause (the warning, non-blocking but fixed anyway):** `exportSchema = true` was set with no `room.schemaLocation` configured, so Room had nowhere to write schema snapshots.

**Fix applied:**
1. `AppDatabase.kt` — removed `@TypeConverters(Converters::class)` and the now-unused `import androidx.room.TypeConverters`. Left a comment explaining exactly when to re-add it (once a field actually needs a converter, e.g. `List<Int>` stored as JSON).
2. `Converters.kt` — comment updated to explain it's deliberately unreferenced for now, not accidentally orphaned.
3. `app/build.gradle.kts` — added a `ksp { arg("room.schemaLocation", "$projectDir/schemas") }` block so Room exports schema JSON on every build.
4. Created `app/schemas/` (with a `.gitkeep`) so the directory exists and its exported contents get committed — useful later for testing `MIGRATION_1_2` against a real prior-schema snapshot rather than just the hand-written SQL.
5. Re-swept **every** `.kt` and `.gradle.kts` file in the project for brace/paren balance after these edits (I broke and had to re-fix `app/build.gradle.kts`'s `packaging {}` block mid-edit — caught by the same sweep before it ever reached you this time).

**Status:** ✅ Fixed in this repo. **Not yet re-verified against a real Gradle build.**

### 2026-09-09 — GitHub Actions CI added (build + test + downloadable APK)

**What changed:** upgraded `.github/workflows/build.yml` from the original PRD scaffold to actually be usable for on-demand device testing:
- Added `workflow_dispatch` trigger — you can hit "Run workflow" in the Actions tab any time, no push needed.
- Swapped the manual `actions/cache` block for `gradle/actions/setup-gradle@v4`, the currently-recommended official caching action (confirmed current as of this session — the older `android-actions/setup-android@v3` was also confirmed still correct/maintained, not deprecated).
- Split `./gradlew test` into `testDebugUnitTest` specifically (faster — doesn't also run release-variant tests) and run it *before* `assembleDebug`, so a broken unit test fails fast instead of after a slow APK build.
- `--stacktrace` on both, so a CI failure gives you a real stack trace instead of a one-line summary.
- Uploads the debug APK as a downloadable artifact (`DailyDivine-debug-apk`, 14-day retention) and, separately, unit test result XML even when the build fails (`if: always()`), so a red run still tells you *why*.

**Why this build won't hit the JDK-25 problem:** `actions/setup-java@v4` pins JDK 17 explicitly on a clean runner — the whole Codespace issue was a pre-existing default JDK colliding with what we asked for. That can't happen here the same way.

**How to use it (once pushed):**
1. GitHub → your repo → **Actions** tab → **Android CI** (left sidebar) → **Run workflow** button (top right) → pick `main` → **Run workflow**.
2. Wait for the green check (first run will be slower — no Gradle cache yet; subsequent runs are faster).
3. Click into the completed run → scroll to **Artifacts** at the bottom → download **DailyDivine-debug-apk** (downloads as a `.zip` containing the `.apk`).
4. Get it onto your phone (any of: email it to yourself, upload to Google Drive and download on-device, or `adb install app-debug.apk` over USB with the phone connected to your PC) → tap the `.apk` on your phone → allow "install from unknown sources" if prompted → install.
5. This is a **debug build**, auto-signed with a debug key — it installs fine for testing but is not suitable for the Play Store (that needs the release signing setup from PRD Section 25, not yet done).

**Status:** ✅ Workflow written, YAML-validated locally. **Not yet run for real** — first live run on your push will also serve as the actual verification that everything fixed in the last three sessions (JDK pin, SDK, theme attrs, Room converters) genuinely compiles clean, independent of your Codespace's environment quirks.

### 2026-09-09 — First real CI run, caught immediately: `android-actions/setup-android@v3` fails on `Failed to find package 'tools'`

**Symptom:** the very first Actions run failed before Gradle even started, inside the "Set up Android SDK" step:
```
Warning: Failed to find package 'tools'
Error: The process '.../sdkmanager' failed with exit code 1
```

**Root cause:** confirmed via research, not a guess — `android-actions/setup-android@v3`'s default `packages` input is `"tools platform-tools"`. The standalone `tools` package (the old, pre-`cmdline-tools` Android SDK Tools bundle) was removed from Google's SDK repository years ago and no longer exists at any version. Any workflow using this action's defaults with no `packages:` override hits this immediately on a fresh runner — this isn't specific to our project.

**Fix applied:** pass `packages: ''` to the action so it only sets up licenses/environment without trying to install the dead `tools` package, then explicitly install exactly what we need via a separate `sdkmanager "platforms;android-34" "build-tools;34.0.0" "platform-tools"` step. This is also more explicit/predictable than relying on the action's implicit defaults.

**Status:** ✅ Fixed in this repo. **Not yet re-verified** — next push's Actions run is the real test.

### 2026-09-09 — CI blocked by Gradle Wrapper security validation: our wrapper jar wasn't "genuine"

**Symptom:** past the `setup-android` fix, `gradle/actions/setup-gradle@v4` failed immediately with:
```
✗ Found unknown Gradle Wrapper JAR files:
  b5173cbc...02bf365 gradle/wrapper/gradle-wrapper.jar
Error: At least one Gradle Wrapper Jar failed validation!
```

**Root cause — and this one is a real, useful security control, not a bug to just silence:** `setup-gradle@v4` automatically runs Gradle's [Wrapper Validation](https://github.com/gradle/actions/blob/main/docs/wrapper-validation.md) check on every run. It compares the SHA-256 of every `gradle-wrapper.jar` in the repo against Gradle's own published list of checksums for legitimate, official releases — specifically to catch supply-chain attacks where someone slips a tampered wrapper jar into a repo (the wrapper jar is executable code that runs on every build). Our `gradle-wrapper.jar` failed because it was never actually an official Gradle release artifact — back when this project was first scaffolded, it was generated locally using a very old Gradle 4.4.1 (from Ubuntu's `apt` package) running `gradle wrapper --gradle-version 8.4`, which produces a *functionally* correct but *byte-different* jar from Gradle's real 8.4.0 release. Same root issue affected `gradlew`/`gradlew.bat` — diffing them against the genuine v8.4.0 scripts showed they were generated by that same old, different wrapper-template generator, not actual Gradle 8.4 output.

**Fix applied:** replaced all three wrapper files with the genuine, official versions:
1. Downloaded `gradle-wrapper.jar` directly from Gradle's own `gradle/gradle` GitHub repo at tag `v8.4.0` (`raw.githubusercontent.com/gradle/gradle/v8.4.0/gradle/wrapper/gradle-wrapper.jar`).
2. **Verified, not assumed:** cross-checked its SHA-256 (`0336f591...aa0ef15`) against `gradle/actions`' own published `wrapper-checksums.json` — it's the exact, listed checksum for version `8.4`. This is the same list `setup-gradle` validates against, so this specific failure is now provably fixed, not just "should probably work."
3. Replaced `gradlew` and `gradlew.bat` with the matching genuine v8.4.0 scripts from the same source, and re-set the executable bit on `gradlew` (lost by default when downloading a fresh file).
4. `gradle-wrapper.properties` was already correctly pointing at `gradle-8.4-bin.zip` — no change needed there, it just wasn't consistent with the jar/scripts until now.

**Follow-up not yet done:** `gradle-wrapper.properties` could additionally pin `distributionSha256Sum` for the distribution zip itself (extra integrity layer beyond just the wrapper jar) — skipped for now since it wasn't blocking anything and `services.gradle.org` isn't reachable from this session's sandboxed environment to fetch that checksum; low priority, can add later.

**Status:** ✅ Fixed and independently verified against Gradle's own checksum list. **Not yet run in a real Actions build** — this should be the last environment-layer fix; if this goes green, everything downstream is finally testing the actual app code.

### 2026-09-09 — First real Kotlin compilation attempt: 2 genuine API-usage bugs found and fixed

**This is the milestone we've been building toward.** Every previous fix in this log was environment/tooling (JDK, SDK, wrapper security). This run got past all of that and reached `:app:compileDebugKotlin` — the actual Kotlin compiler, checking the actual app code, for the first time. It found exactly two real bugs, both API-version mismatches, no environment issues at all:

```
e: HomeScreen.kt:95:13 None of the following functions can be called with the arguments supplied:
   public fun LinearProgressIndicator(progress: Float, ...)   [only this overload exists]
e: ReligionSelectScreen.kt:35:17 This material API is experimental and is likely to change or to be removed in the future.
```

**Bug 1 — `HomeScreen.kt`:** I wrote `LinearProgressIndicator(progress = { streak.progressToNext }, ...)`, using the lambda-based `progress: () -> Float` overload. That overload was added in a **newer** Compose Material3 release than the one this project's `compose-bom:2024.01.00` pins — that BOM version only exposes the plain `progress: Float` overload. **Fix:** `progress = streak.progressToNext` (no lambda).

**Bug 2 — `ReligionSelectScreen.kt`:** the clickable `Card(onClick = { ... }, ...)` overload (used for the tappable religion-selection cards) is marked `@ExperimentalMaterial3Api` in this BOM version, and Kotlin treats using an experimental API without opting in as a hard compile **error**, not a warning. **Fix:** added `@OptIn(ExperimentalMaterial3Api::class)` to `ReligionSelectScreen`.

**Verification beyond just fixing the two reported lines:** swept the entire `app/src/main/java/` tree for (a) any other `progress = { ... }` lambda usages — none found beyond the fixed one — and (b) every other Material3 component actually in use in the project (`grep` for `Scaffold`, `TopAppBar`, `ModalBottomSheet`, etc.) — `Card` was the *only* one in use, and its one clickable instance is now the fixed one. So this isn't "fixed the two lines the compiler happened to mention" — it's "confirmed these are the only two instances of these two bug classes anywhere in the codebase."

**Status:** ✅ Fixed in this repo, and swept for recurrence elsewhere. **Not yet re-verified against a real Gradle build** — but for the first time, a green run here means the actual Compose UI code compiles, not just the environment around it.

### 2026-09-19 — First real runtime crash, caught on an actual physical device: AdMob's auto-init `ContentProvider` crashes on launch, unconditionally

**This is a different class of bug than everything above.** The build succeeded, the APK installed — and then the app crashed immediately on open, before showing anything. This can't be caught by a compiler; it only shows up by actually running the app, which is exactly what happened here (via `adb logcat --uid=<app-uid>`, filtered to just this app's process).

**The actual crash** (from `adb logcat AndroidRuntime:E`):
```
FATAL EXCEPTION: main
Process: com.dailydivine.app, PID: 32695
java.lang.RuntimeException: Unable to get provider com.google.android.gms.ads.MobileAdsInitProvider: java.lang.IllegalStateException:
*** The Google Mobile Ads SDK was initialized incorrectly. AdMob publishers should follow the instructions here... to add a valid App ID inside the AndroidManifest. ***
    at android.app.ActivityThread.installProvider(...)
    at android.app.ActivityThread.installContentProviders(...)
    at android.app.ActivityThread.handleBindApplication(...)
```

**Root cause:** the `play-services-ads` (AdMob) dependency auto-registers a `ContentProvider` (`MobileAdsInitProvider`) via its own bundled manifest, which gets merged into ours. Android installs all `ContentProvider`s during `handleBindApplication` — **before `Application.onCreate()`, before Hilt, before `MainActivity`, before anything in our code runs at all.** That provider's `attachInfo()` unconditionally requires an AdMob App ID `<meta-data>` entry in the manifest, and throws `IllegalStateException` if it's missing. We added this dependency back in the initial Sprint 1 scaffold (forward-looking, for Sprint 7's monetization work), but Sprint 7 hasn't started — no App ID, no `ConsentManager`, nothing configured. So the dependency sat there as a live landmine: the very first time the app was actually run on a device (this session — every prior "success" was compile-only), it went off.

**Fix applied:**
1. Commented out `play-services-ads` and `user-messaging-platform` in `app/build.gradle.kts`, with an inline comment explaining exactly why, quoting the crash, and instructing that both must be re-enabled *together* with the required manifest App ID as a single Sprint 7 change — never the dependency alone.
2. Verified via `grep` that zero lines of actual code reference `com.google.android.gms.ads.*` or `com.google.android.ump.*` — confirms removing the dependency breaks nothing currently working.
3. **Proactively checked for the same bug class elsewhere** rather than declaring victory after one fix: Firebase Analytics is also in `build.gradle.kts`, also unconfigured (no `google-services.json`, `google-services` plugin not applied), also has zero real code references. Researched whether `FirebaseInitProvider` has the same unconditional-crash behavior as AdMob's provider — **it doesn't**: it degrades gracefully when unconfigured rather than throwing during provider install, and only fails if code later calls a Firebase API (ours doesn't). So it's **not** a confirmed live crash risk the way AdMob was, and I left it in place rather than making an unverified speculative change. **Flagged here for Sprint 7:** apply the `google-services` plugin and add `google-services.json` at the same time Firebase Analytics logging actually gets wired into `AlarmService.kt`'s commented-out `alarm_missed` event — don't let it sit configured-but-unused the way AdMob just did.

**Status:** ✅ Fixed and root-caused with a real stack trace, not a guess. **Not yet re-verified** — next build + device install is the real test. This is also the first crash in the whole project that a `./gradlew assembleDebug` (or even the CI pipeline) *cannot* catch — worth remembering that "CI is green" and "the app actually runs" are genuinely different levels of verification, and Sprint 7+ should budget for real device testing before assuming a green build means a working app.

### 2026-09-20 — Second real runtime crash: Compose BOM version skew via `androidx.glance`, `NoSuchMethodError` in the loading spinner

**Symptom:** the AdMob crash fix worked — the app now opens, and onboarding (Religion → Language → Alarm setup) works correctly. Crash happens on reaching the **Home screen**, specifically while the loading spinner (`CircularProgressIndicator`) is showing:
```
FATAL EXCEPTION: main
java.lang.NoSuchMethodError: No virtual method at(Ljava/lang/Object;I)Landroidx/compose/animation/core/KeyframesSpec$KeyframeEntity;
  in class Landroidx.compose.animation.core.KeyframesSpec$KeyframesSpecConfig
    at androidx.compose.material3.ProgressIndicatorKt$CircularProgressIndicator$endAngle$1.invoke(ProgressIndicator.kt:371)
    ...
    at com.dailydivine.app.ui.home.HomeScreenKt.HomeScreen(HomeScreen.kt:37)
```

**Root cause:** a classic **Compose BOM version-skew bug**, not a logic error in our code. `material3`'s `CircularProgressIndicator` (from `compose-bom:2024.01.00`) was compiled against a specific version of `androidx.compose.animation:animation-core` and calls a method (`KeyframesSpecConfig.at(...)`) that exists with that exact signature only in that version. But the actual `animation-core` .jar that ended up bundled in the final APK was a **different, incompatible version** — meaning some other dependency pulled its own transitive `animation-core` version that "won" Gradle's dependency resolution instead of the BOM's. `androidx.glance:*:1.0.0` (added early for the still-unbuilt Sprint 9 home screen widget) is a well-known culprit for exactly this: it predates our Jan-2024 BOM (released mid/late-2023) and has documented history of fighting Compose BOM version alignment.

**Fix applied:** commented out `androidx.glance:glance-appwidget` and `androidx.glance:glance-material3` in `app/build.gradle.kts`, same pattern as the AdMob fix — confirmed via `grep` that zero code currently references Glance (the widget feature is Sprint 9, not started), so nothing breaks. Also checked Lottie (also unused) as a weaker secondary suspect and left it alone — Lottie has its own internal animation engine and doesn't typically depend on `compose.animation.core`, so it's a much less likely contributor and I didn't want to remove more than the evidence supports in one change.

**Being honest about confidence level here:** unlike the AdMob fix (where the stack trace pointed at AdMob's own code directly), this fix is **strong circumstantial reasoning, not a proven-certain root cause** — I don't have a way to run `./gradlew :app:dependencies` myself in this sandbox to confirm Glance was definitively the version that "won" resolution. If the *exact same* `KeyframesSpecConfig.at()` crash recurs after this fix, that disproves Glance as the cause and the next suspects to isolate (one at a time) are `lottie-compose` and then `navigation-compose`'s pinned version against this BOM.

**Status:** 🟡 Fix applied based on strong (not certain) reasoning. **Needs a real device re-test to confirm** — please rebuild, reinstall, and get all the way to the Home screen again.

### 2026-09-21 — Same crash recurred after the Glance fix: the Glance hypothesis was WRONG. Real root cause found: confirmed Google bug, not our dependency graph

**What happened:** rebuilt with Glance disabled, reinstalled, got past onboarding (Religion → Language → Alarm setup all working now) — then hit the **exact same** `NoSuchMethodError` on `KeyframesSpecConfig.at()` on reaching the Home screen. Identical stack trace, identical crash point.

**This disproves the previous entry's hypothesis.** Disabling Glance did not fix it, which means Glance was never the cause — worth stating plainly rather than quietly moving past it. The earlier fix wasn't wrong to *attempt* (it was well-reasoned circumstantial evidence at the time, and removing an unused dependency was low-risk either way), but it wasn't the actual root cause, and I said so explicitly at the time precisely so this could be caught and corrected here.

**Actual root cause — this time confirmed, not inferred:** found the exact same crash reported against **Google's own official JetNews sample app**, plus multiple unrelated third-party apps, all with the identical stack trace. It traces to a real, acknowledged bug on Google's issue tracker ([issuetracker.google.com/issues/322214617](https://issuetracker.google.com/issues/322214617)): a **binary compatibility break** in `KeyframesSpecConfig.at()`/`atFraction()` shipped in the `androidx.compose.animation` release that our `compose-bom:2024.01.00` pinned. Google's own fix commit (merged Jan 25, 2024, days after our pinned BOM was cut) states directly: *"Fix binary compatibility of KeyframesSpec... makes sure the signature of `at` and `atFraction` of KeyframesSpecConfig is binary compatible with previous releases."* This has nothing to do with any dependency in our project fighting the BOM — it's a bug **inside that specific BOM release itself**, and it explains why removing Glance changed nothing: there was no version conflict to remove.

**Fix applied:** bumped `compose-bom` from `2024.01.00` → `2024.04.01` in `app/build.gradle.kts` — safely past Google's fix, still within the same "Compose 1.6.x" runtime family as our pinned `kotlinCompilerExtensionVersion = "1.5.8"` / Kotlin 1.9.22, so no compiler or Kotlin version bump needed alongside it (lower risk than jumping further forward). Left Glance still disabled for this round on purpose — re-enabling it at the same time as the BOM bump would muddy verification of whether the BOM bump alone actually fixes this. Its build.gradle.kts comment now correctly says it's safe to re-enable in Sprint 9, with the wrong original theory called out rather than silently erased.

**Status:** ✅ Root-caused against a real, external, confirmed source (Google's issue tracker) rather than inference from our own dependency list — this is a materially higher confidence level than the previous attempt. **Not yet re-verified** — next device test is the real confirmation, same as always. If this crash recurs a third time with the identical trace, the BOM-bug theory would also need to be reconsidered, but that's now a low-probability outcome given the direct match to a documented, fixed Google bug.

### 2026-09-21 — App confirmed working end-to-end on device. Closed the Sprint 2 gap: onboarding now actually persists and drives Home

**Confirmed by you:** the compose-bom fix worked — full onboarding flow (Religion → Language → Alarm → Notifications) completes without crashing, Home screen loads. This closes out the crash-debugging arc from the last several sessions.

**What this session actually built** (real feature work, not a bug fix):

1. **`data/local/datastore/UserPreferences.kt` (new).** DataStore-backed persistence for `religionId`, `languageCode`, `onboardingCompleted`, `installEpochDay` (anchors the day-number algorithm), `notificationsGranted`. This is the piece that was completely missing before — every onboarding selection was previously discarded the moment the user tapped "Continue."

2. **`util/Religions.kt` (new).** Single source of truth for the 7 religions, their taglines, supported languages, and (where one exists) their content JSON filename — replaces the hardcoded religion list that used to live directly inside `ReligionSelectScreen.kt` with no connection to the rest of the app.

3. **`ui/onboarding/OnboardingViewModel.kt` (new).** A single `@HiltViewModel` shared across all 5 onboarding screens (scoped to a nested Navigation Compose sub-graph's back stack entry — the standard pattern for this exact situation). Holds in-progress selections as the user moves screen to screen, and on completion: persists everything, stamps the install date exactly once (idempotent — never overwrites a returning user's original install date), and **calls `ContentMigrationManager.migrateIfNeeded()` for the selected religion** — this Sprint-1-built class existed but was never actually invoked anywhere until now.

4. **`ui/MainViewModel.kt` (new) + `MainActivity.kt` (updated).** Resolves `onboardingCompleted` from DataStore and uses it to gate the splash screen via `setKeepOnScreenCondition` — the idiomatic `core-splashscreen` pattern for "don't render anything until we know where to start." A returning user now lands directly on Home; a new user still sees Welcome. Previously the app *always* started at Welcome regardless of prior completion.

5. **`ui/navigation/NavGraph.kt` (rewritten).** Onboarding screens moved into a nested `navigation(route = "onboarding") { ... }` graph specifically so they can share one `OnboardingViewModel` instance via `hiltViewModel(parentBackStackEntry)`. This is the standard, documented way to share state across a multi-screen flow in Navigation Compose — avoids threading every selection through navigation arguments by hand.

6. **`ui/home/HomeViewModel.kt` + `HomeScreen.kt` (updated).** `load()` now reads the real `religionId` and install date from `UserPreferences` instead of the `religionId = 1, LocalDate.now()` placeholders that were hardcoded in `HomeScreen.kt` since Sprint 1. Home screen's greeting now shows the actual selected religion's name, and the empty-state message is explicit about *why* most religions show no verse yet (only Hinduism has sample content loaded — this is expected, not a bug, until real content is authored for the other 6).

**Known, explicitly-flagged gap left for later:** the Permission screen (S06) records the user's *stated* preference ("Allow Notifications" vs "Maybe Later") to DataStore, but doesn't yet trigger Android's real `POST_NOTIFICATIONS` runtime permission dialog (API 33+) — that needs an `ActivityResultContracts.RequestPermission` launcher wired from `MainActivity`, deliberately scoped out of this pass to keep it focused. Flagged inline in `PermissionScreen.kt` and in the Sprint 2 table above, not silently skipped.

**Verification performed:** full brace/paren balance sweep across every new and modified file (all clean), cross-checked every new call site against the actual target function signatures (`AlarmScheduler.canScheduleExactAlarms()`, `ContentMigrationManager.migrateIfNeeded()`, `hiltViewModel(NavBackStackEntry)`) rather than assuming they'd match, and grepped for any stale references to the old `HomeViewModel.load(religionId, installDate)` signature (none found). **Not yet compiled** — same as every previous round, the real test is your next `./gradlew assembleDebug` + device install.

**Status:** 🟡 Substantial new feature code, carefully self-reviewed, not yet build-verified. This is a bigger single change than the recent one-file bug fixes — if the build fails, the error will likely point at one specific file rather than being a systemic issue, given how contained each piece is.

### 2026-09-21 — Crashed on every launch: nested navigation graph start destination bug

**Symptom:** app crashed immediately on open, before any UI rendered — happened on every single launch attempt (3 in a row in the log), 100% reproducible, not intermittent:
```
FATAL EXCEPTION: main
java.lang.IllegalArgumentException: navigation destination onboarding/welcome is not a direct child of this NavGraph
    at androidx.navigation.NavGraphNavigator.navigate(...)
    at androidx.navigation.compose.NavHostKt.NavHost(...)
    at com.dailydivine.app.ui.navigation.NavGraphKt.DailyDivineNavGraph(NavGraph.kt:24)
```

**Root cause:** a genuine bug in the previous session's nested-navigation-graph work, caught immediately by the first real test — exactly the value of testing every change on a device rather than assuming compile-clean means correct. The 5 onboarding screens were (correctly) nested inside their own sub-graph (route `"onboarding"`) so they could share one `OnboardingViewModel`. But `Screen.Welcome.route` (`"onboarding/welcome"`) is a child of *that sub-graph*, not of the *root* graph — and `NavHost`'s `startDestination` parameter must always be a direct child of the graph it's building. Both `NavGraph.kt`'s default parameter and `MainViewModel.kt`'s "not yet onboarded" branch were passing `Screen.Welcome.route` straight to the root `NavHost`, which can't find it there and throws immediately, before any composable ever renders — explaining why it crashed before even reaching Welcome, and why every retry hit the same wall.

**Fix applied:**
1. Added `Screen.OnboardingGraph` (route `"onboarding"`) to `Screen.kt` as the single source of truth for the sub-graph's own route, with an explanatory comment on exactly this failure mode so it can't quietly regress again.
2. `NavGraph.kt`: root `NavHost`'s default `startDestination` now correctly points at `Screen.OnboardingGraph.route` (which Navigation then automatically descends into that sub-graph's own `startDestination`, `Screen.Welcome.route` — a separate, correct usage that legitimately stays as-is). Also removed the private, duplicated `ONBOARDING_GRAPH_ROUTE` string constant in favor of the single shared `Screen.OnboardingGraph.route`, since a second hardcoded copy of that string is exactly how this class of bug could resurface later.
3. `MainViewModel.kt`: the "onboarding not completed" branch now also resolves to `Screen.OnboardingGraph.route` instead of `Screen.Welcome.route`, for the identical reason.

**Verification:** grepped for any remaining problematic usage of `Screen.Welcome.route` as a start-destination argument (only the one *correct* usage remains — the sub-graph's own internal `startDestination`, which is right by design) and re-ran the full brace/paren balance sweep across every file (clean).

**Status:** ✅ Fixed and the specific mechanism is well understood (not a guess) — this was a straightforward, well-documented Navigation Compose API contract violation, not a mysterious runtime issue. **Not yet re-verified on device.**

### 2026-09-21 — Confirmed working end-to-end. Continued development: made the alarm system actually functional

**Confirmed by you:** full onboarding-to-Home flow works cleanly now. Moving on to real feature work per the checklist's "What's Next."

**The gap closed this session:** the app's entire core feature — the prayer alarm — was completely inert. `AlarmScheduler`, `AlarmEscalationController`, and `AlarmService` all existed and were individually correct (the v1.1 fixes), but **nothing in the UI ever actually created a real alarm.** Tapping "Set Alarm →" during onboarding just navigated to the next screen with no side effect at all — same as tapping "Skip, I'll set up later," since both buttons called the identical navigation lambda. And even if an alarm *had* been scheduled, there was no `AlarmRingActivity` for it to launch when it fired — the manifest declared the activity, but the class didn't exist.

**What this session built:**

1. **`data/repository/AlarmRepository.kt` (new).** Wraps `AlarmDao` together with `AlarmScheduler` so every create/update/delete of an alarm both persists to Room *and* schedules/cancels the real system alarm in one call — previously these two pieces existed independently with nothing connecting them. Also exposes `rescheduleAllEnabled()` for boot recovery.

2. **`OnboardingViewModel.kt` (updated).** Added a `wantsAlarm: Boolean` field distinguishing "Set Alarm →" (`confirmAlarm()`) from "Skip, I'll set up later" (`skipAlarm()`) — these were indistinguishable before. `completeOnboarding()` now actually calls `alarmRepository.createAndSchedule()` when the user didn't skip, using the TTS preference already collected on that screen.

3. **`NavGraph.kt` (updated).** Wired `AlarmSetupScreen`'s `onContinue`/`onSkip` callbacks to call `confirmAlarm()`/`skipAlarm()` before navigating, instead of both doing the exact same thing.

4. **`ui/alarm/AlarmRingActivity.kt` (new).** Screen S08 — the full-screen UI that appears when an alarm actually fires. Snooze (reschedules via `AlarmScheduler.scheduleSnooze()` using the alarm's own configured duration) and "Wake Up & Read" (opens `MainActivity`/Home) buttons, both of which first send `AlarmService.ACTION_STOP` so the escalation loop stops cleanly rather than continuing to ring in the background. Back button is absorbed (can't silently dismiss an alarm — matches F004-R14's intent). **Also implements the API 26 fallback** noted as a follow-up in an earlier session: `showWhenLocked`/`turnScreenOn` manifest attributes only apply on API 27+, so this activity additionally sets the older `WindowManager.LayoutParams` flags for exactly this project's `minSdk` floor (26).

5. **`AlarmService.kt` (updated).** Now handles an `ACTION_STOP` intent (stops the escalation loop and tone cleanly when sent by `AlarmRingActivity`) and, more importantly, **actually launches `AlarmRingActivity`** — previously the service played the tone and showed a notification but nothing ever displayed the ring screen. Uses the notification's `setFullScreenIntent()` mechanism specifically (not a direct `startActivity()` call from the service), since that's the officially correct approach for alarm/call-style interruptions — a direct `startActivity()` from a background service is subject to Android 10+'s background-activity-launch restrictions and can silently fail to show anything, which `setFullScreenIntent()` is specifically exempted from.

6. **`BootReceiver.kt` (rewritten).** Was a stub with a TODO comment and zero real logic. Now a real `@AndroidEntryPoint` `BroadcastReceiver` (the standard, documented pattern for injecting Hilt dependencies into a receiver, which isn't part of the normal Activity/Fragment Hilt graph) that calls `AlarmRepository.rescheduleAllEnabled()` on `ACTION_BOOT_COMPLETED`, using `goAsync()` to keep the process alive long enough for the coroutine to finish.

**A smaller thing worth noting:** while writing `AlarmRingActivity`, I initially reached for overriding the classic `onBackPressed()` method, then caught myself — given this exact toolchain's history of hard-failing on deprecated/experimental APIs (the `Card(onClick=...)` opt-in issue from an earlier session), I switched to the modern `onBackPressedDispatcher.addCallback()` API instead, before it became a problem rather than after.

**Explicitly scoped out, not silently skipped** (all listed in the Sprint 4 table above): the verse preview on the ring screen shows a generic greeting instead of today's actual verse text; the alarm always fires at the PRD's default 5:30 AM since `AlarmSetupScreen` still has no interactive time picker (a real `TimePicker` is experimental in this Compose BOM, same class of issue as the `Card` fix); and there's still no Alarm screen (S11) to view, edit, or delete the alarm afterward.

**Verification performed:** full brace/paren balance sweep across every new and modified file (all clean), and — learning from earlier sessions where I stated call signatures from memory without checking — explicitly grepped each new cross-file call site against its actual target function signature side-by-side (`AlarmRepository.createAndSchedule()`, `AlarmScheduler.scheduleSnooze()`, `AlarmService.ACTION_STOP`) rather than assuming they'd match. **Not yet compiled or device-tested** — same as every substantial round, that's the next real checkpoint.

**Status:** 🟡 The largest single feature addition so far, carefully self-reviewed and cross-checked, but unverified against a real build. Given how many distinct pieces this touches (new repository, rewritten service, new activity, rewritten receiver, updated ViewModel and nav graph), a build failure here is more likely to be a genuine typo/import miss than in recent single-file rounds — worth budgeting for at least one fix-and-retest cycle.

### 2026-09-21 (continued) — Closed the three gaps flagged in the previous entry

Continuing directly on the alarm-system work above, closing every item that round's entry had explicitly deferred rather than leaving them to accumulate:

1. **Real `TimePicker` in `AlarmSetupScreen` (`util/TimeFormat.kt` new).** Was static "5:30 AM" text; now a genuine Material3 `TimePicker` in an `AlertDialog`, wired through a new `OnboardingViewModel.setAlarmTime()` into the `OnboardingUiState.alarmHour`/`alarmMinute` fields that `completeOnboarding()` was already reading (previously always reading the unchangeable defaults). `TimePicker` is an experimental Material3 API in this BOM, same class of thing as the `Card(onClick=...)` fix from an earlier session — added the same `@OptIn(ExperimentalMaterial3Api::class)` annotation, applying a lesson already learned rather than re-discovering it via another crash.

2. **Real `POST_NOTIFICATIONS` permission request (`PermissionScreen.kt`).** Previously recorded the user's tap but never showed Android's actual system permission dialog. Turned out simpler than originally scoped: `rememberLauncherForActivityResult` works directly inside a composable (registration just needs to happen during composition, which a `@Composable` function body satisfies) — no `MainActivity`-level launcher plumbing needed after all, which the original "needs Activity-level plumbing" note undersold.

3. **Verse preview on the alarm ring screen (`AlarmRingViewModel.kt`, new).** A small dedicated `@HiltViewModel`, consistent with the rest of the app's architecture rather than ad hoc Activity state, fetches today's verse for the user's persisted religion and extracts its first sentence (capped at 120 chars) for display on `AlarmRingActivity`. Same graceful-empty-state pattern as Home: shows nothing extra (not an error) when the user's religion has no sample content yet.

**Verification performed:** full brace/paren sweep (clean), and explicitly cross-checked `DailyVerse`'s actual field names (`verse.verse.translatedText`) against what `AlarmRingViewModel` assumed, rather than trusting memory — this exact kind of assumption-without-checking is what caused two separate bugs in earlier sessions (the `LinearProgressIndicator` overload and the wrong manifest attribute name), so it's now a standing habit for every new cross-file reference, not just novel ones.

**Status:** 🟡 Same caveat as the previous entry — real, careful work, not yet build-verified. This round is more contained than the previous one (3 files changed/added vs. 7), so somewhat lower risk of a build break, but the `TimePicker` experimental-API usage is the single most likely point of failure if something's still off.

### 2026-09-21 (continued again) — Bottom navigation + real Alarm/Library/Settings screens

Continuing straight on: the app had a "Home screen" but no actual navigation structure — `Screen.Library`/`Screen.Alarm`/`Screen.Settings` were routes that existed in `Screen.kt` with literally nothing behind them, and there was no way to ever see or manage the alarm the last two sessions' work now actually creates.

**What this session built:**

1. **`ui/components/TimePickerDialog.kt` (new).** Extracted the time-picker dialog out of `AlarmSetupScreen` into a shared, reusable composable — needed it a second time for the new Alarm list screen, and duplicating it would have meant two copies that could silently drift apart (exactly the kind of thing the `Screen.OnboardingGraph` route-string fix a few sessions ago was about avoiding). `AlarmSetupScreen` now uses this shared version instead of its own inline copy.

2. **`AlarmRepository` extended** with `getAllAlarms()`, `updateAndReschedule()`, `delete()` (already had `createAndSchedule()` from the previous session) — all of it already existed, this session just gave it a UI.

3. **`ui/alarm/AlarmListViewModel.kt` + `AlarmListScreen.kt` (new) — Screen S11.** Real list of alarms with toggle enable/disable, tap-to-edit time (via the shared `TimePickerDialog`), toggle TTS, delete, and a FAB to add another. Every mutation routes through `AlarmRepository`, never `AlarmDao` directly, so the displayed list and the real scheduled alarms can't drift apart.

4. **`ui/library/LibraryScreen.kt` (new) — Screen S09, honest placeholder.** Category browsing, search, and verse detail are genuinely Sprint 6 scope and weren't attempted — this is a real screen with real copy explaining that, not a silent crash-avoidance stub pretending to be more than it is.

5. **`ui/settings/SettingsViewModel.kt` + `SettingsScreen.kt` (new) — Screen S12, partial.** Shows the user's actual persisted religion and language (read-only for now), plus a working "Clear all data" flow with a real confirmation dialog (F012-R16) that resets `UserPreferences` and navigates back to onboarding. **Explicitly noted in the code, not hidden:** this currently only clears DataStore — it does *not* yet wipe Room (streaks, bookmarks, scheduled alarms) or cancel the real system alarm, so "clear all data" is presently narrower than its name promises. Flagged as a follow-up below.

6. **`ui/navigation/BottomNavBar.kt` (new) + `NavGraph.kt` (restructured).** The whole `NavHost` is now wrapped in a `Scaffold` whose `bottomBar` only renders for the four "returning user" destinations (Home/Library/Alarm/Settings per PRD Section 8) — onboarding correctly stays full-screen with no bottom bar, checked via the current route from `navController.currentBackStackEntryAsState()`.

**A small self-correction during this round, worth noting rather than hiding:** first draft of the Settings "clear all data" navigation used `popUpTo(0) { inclusive = true }` — a common but slightly hacky community idiom for "clear the whole back stack" that relies on `0` never coinciding with a real destination ID. Caught it before shipping and switched to the explicit, unambiguous `popUpTo(navController.graph.id) { inclusive = true }` instead, which says precisely what it means rather than relying on an implicit assumption.

**Verification performed:** full brace/paren sweep (clean) after every file, including the two follow-up fixes made mid-review — and, having been burned twice before by assuming a signature rather than checking it, explicitly grepped every new cross-file call (`AlarmRepository`'s four methods, `Alarm` entity field names, `SettingsScreen`'s parameter, `UserPreferences.clearAll()`) against its actual declaration side-by-side before considering this done.

**Status:** 🟡 Six new/changed files, careful review, not yet build-verified. Same standing caveat as every substantial round — the next `./gradlew assembleDebug` + device walkthrough is the real test, particularly the `Scaffold`/bottom-nav restructuring since that changes how every existing screen is laid out (padding via `innerPadding`), not just the new ones.

### 2026-09-21 (continued a third time) — Fixed "Clear all data," wired Home screen's action buttons

**Confirmed by you:** bottom nav, alarm edit/delete/add all working. Continuing with the two items flagged at the end of the previous entry.

1. **`SettingsViewModel.clearAllData()` fixed.** Previously only cleared DataStore — explicitly flagged as narrower than the button's name promised. Now cancels every real scheduled alarm first (via `AlarmRepository.delete()`, which calls `AlarmScheduler.cancel()` before removing the Room row — order matters, since clearing Room first would orphan any scheduled `AlarmManager` entry with no way to reach it afterward), then calls Room's built-in `AppDatabase.clearAllTables()`, then clears DataStore last.

2. **`BookmarkRepository.kt` (new).** `BookmarkDao` existed since Sprint 1 but nothing wrapped it — same "built but never connected" pattern as the alarm system before two sessions ago.

3. **Home screen's three of four action buttons wired** (`HomeViewModel`, `HomeScreen`) — these had been inert `IconButton`s with comments like "Sprint 5"/"Sprint 3" since the very first version of this screen, despite Home being the screen a user sees every single day:
   - **Play (TTS):** `HomeViewModel` now owns a `TTSManager` instance directly (initialized once in `init`, shut down exactly once in `onCleared()` — not left to the Composable, so playback survives recomposition correctly). Button toggles between Play/Stop icons.
   - **Copy:** uses Compose's own `LocalClipboardManager` — no manual `ClipboardManager` service lookup needed.
   - **Bookmark:** wired to the new `BookmarkRepository`, persists and reflects in the icon (filled vs. outline) immediately.
   - **Share (image)** deliberately left alone — that's real image-generation work (F008), a meaningfully bigger feature than the other three, not something to rush into this round.

**Verification performed:** full brace/paren sweep (clean), and — continuing the now-standard habit — explicitly diffed `DailyVerseCard`'s 7-parameter signature against its call site side by side (all match), plus cross-checked `BookmarkDao` and `TTSManager`'s actual method signatures against every new call site rather than trusting memory.

**Status:** 🟡 Four files changed/added, moderate scope, same not-yet-build-verified caveat as every round. `TTSManager`'s `isSpeaking` state is honestly approximate (noted in a code comment) — it reflects "we asked the engine to speak," not true completion, since `TTSManager` doesn't yet expose a completion callback; the Stop icon may show slightly longer than actual audio playback until that's added.

### 2026-09-21 (continued a fourth time) — Sandbox reset mid-session; recovered from GitHub, then closed two more follow-ups

**Environment note, not a code issue:** partway through this continuation, the local working copy in the assistant's sandbox was unexpectedly wiped (a container/session reset, not something in this repo). Recovered cleanly by cloning `https://github.com/gauravkumarit8/Dailydivine` directly — since every round's changes have been pushed to `main` immediately after each fix, GitHub was already the actual source of truth, not the sandbox. Verified the clone matched expectations (commit log, 65 `.kt` files) before continuing. **This is exactly why the discipline of pushing every round rather than batching changes locally matters** — a lost local sandbox here cost nothing.

**Two follow-ups closed after recovery:**

1. **`TTSManager` completion callback.** Previously `isSpeaking` was honestly documented as approximate ("we asked it to speak," not confirmed playback). Added a real `UtteranceProgressListener` (`onDone`/`onError` both resolve the callback) so `HomeViewModel.togglePlayVerse()` now flips back to the Play icon exactly when speech genuinely finishes, not based on a guess.

2. **Real Favorites list (`LibraryViewModel.kt` new, `LibraryScreen.kt` rewritten).** `BookmarkRepository.getBookmarkedVerses()` existed since last round with nothing calling it. `LibraryScreen` (Screen S09) now shows the real bookmarked-verses list; category browsing and search remain an honest "coming in a future update" note rather than a silently missing feature, since those are genuinely Sprint 6 scope.

**Verification performed:** full brace/paren sweep (clean) after the sandbox recovery — re-ran this on the freshly-cloned repo before making any further edits, to establish a clean baseline rather than assuming the clone was correct. Cross-checked `TTSManager.speak()`'s new `onDone` parameter against its call site, and `BookmarkRepository.getBookmarkedVerses()`'s return type against `LibraryViewModel`'s usage.

**Status:** 🟡 Small, contained round (2 files changed, 2 new). Same standing caveat — next build is the real test.

### 2026-09-21 (continued a fifth time) — Religion/language now editable from Settings; fixed a real staleness bug in the process

**Closing F001-R04**, explicitly stated in the PRD: "User MUST be able to change religion later in Settings." Settings only ever displayed the religion read-only until now.

1. **`SettingsViewModel.changeReligion()`/`changeLanguage()` (new).** Switching religion resets the language to the new religion's first supported one (a stale language code from the old religion could be meaningless for the new one) and runs the same `ContentMigrationManager` path onboarding uses, so switching to a religion with real sample content works immediately.

2. **`SettingsScreen`** — Religion and Language rows are now tappable, opening a real selection dialog (radio-button list, same interaction pattern as onboarding's own screens).

3. **Caught and fixed a real bug while wiring this up, before it ever reached a device:** switching religion in Settings would update the persisted data correctly, but `HomeViewModel.load()` was a one-shot call that only ever ran once when the Home screen first composed. Since `hiltViewModel()` scopes a ViewModel to its destination's back-stack entry, and that entry is *retained* (not recreated) across bottom-nav tab switches, Home would keep showing the old religion's verse until the user force-closed and reopened the whole app — a real, would-be-confusing gap between "the setting changed" and "the screen reflects it." Fixed by making `HomeViewModel` reactively observe `UserPreferences.state` in its own `init` block (`.map { religionId to installEpochDay }.distinctUntilChanged().collect { ... }`) instead of a one-shot load — any change now propagates automatically the moment the user returns to Home. Removed the now-obsolete `LaunchedEffect(Unit) { viewModel.load() }` from `HomeScreen` accordingly.

**Verification performed:** full brace/paren sweep (clean), explicitly grepped for any remaining references to the removed `HomeViewModel.load()` function before considering the refactor complete (none found — would have been a compile error if missed), and cross-checked `changeReligion`/`changeLanguage`/`migrateIfNeeded` signatures against their call sites.

**Status:** 🟡 Three files changed. The `HomeViewModel` reactivity change is architecturally the most significant part of this round despite touching "only" one file — worth extra attention on the next device test specifically: confirm switching religion in Settings and returning to Home shows the new religion's data without needing to restart the app.

### 2026-09-21 (continued a sixth time) — Share-as-image (F008), real this time

The Share icon had been sitting inert since the very first version of the Home screen. Built the actual feature rather than deferring it again:

1. **`AndroidManifest.xml` + `res/xml/file_paths.xml` (new).** Added a `FileProvider` declaration — required for sharing images cross-app on API 24+; a plain `file://` Uri is blocked by Android's `StrictMode` for exactly this use case, so this isn't optional scaffolding.

2. **`util/ShareImageGenerator.kt` (new).** Renders a real 1080x1080 PNG using `android.graphics.Canvas` directly (not a Compose-capture approach, which is more fragile for this exact case): a gradient background reusing the same per-religion `ReligionPalette` values `ui/theme/Color.kt` already defines (so it's consistent with the app's own theming, not a separately-invented palette), the verse text word-wrapped and centered via `StaticLayout`, the source reference, and a "DailyDivine" watermark. Saves to `context.cacheDir/images/` and returns a `content://` Uri via `FileProvider`.

3. **`HomeViewModel.generateShareImage()` (new)** — runs the Canvas/disk work on `Dispatchers.Default` rather than inline on whatever dispatcher the caller happens to be on, since it's real work (bitmap allocation, PNG encoding, disk write), not free. Returns `null` on any failure so the caller can skip launching a share sheet with nothing to share, rather than crashing.

4. **`HomeScreen`'s Share button** — launches a coroutine that generates the image, then hands the resulting Uri to Android's own share sheet via `Intent.ACTION_SEND` + `Intent.createChooser()`. Deliberately does *not* pick a destination app itself — the whole point of `ACTION_SEND` + chooser is leaving that choice to the user and whatever apps they have installed.

**Explicitly scoped down from the full PRD spec, not silently under-delivered:** F008-R03 calls for "10 pre-designed background templates per religion" — this implements one gradient template per religion, reusing palettes that already exist rather than fabricating 70 template designs that would need real design work to look good. F008-R06 (1080x1920 Instagram Stories format) isn't implemented either — square (1080x1080) only for now. Both noted in the code's own doc comment, not just here.

**Verification performed:** full brace/paren sweep (clean); both edited XML files (`AndroidManifest.xml`, `file_paths.xml`) parsed successfully with Python's `xml.etree.ElementTree` as a well-formedness check, not just eyeballed; and — continuing the standing habit — explicitly diffed `DailyVerseCard`'s now-8-parameter signature against its call site, and `ShareImageGenerator.generate()`'s signature against `HomeViewModel`'s call, side by side rather than trusting memory.

**Status:** 🟡 Four files changed/added (two of them XML, both independently validated). The Canvas rendering code is new territory for this project — everything else so far has been Compose UI, Room, or plain Kotlin logic — so it's the most likely single point of failure if something's off, even though it doesn't touch anything Compose-BOM-related (the actual source of every crash so far).

### 2026-09-22 — "Alarm doesn't fire at the set time" + "design not proper": two real bugs found, one caught by validation before shipping

**Reported by you:** Sprint 4's alarm feature is implemented but the alarm doesn't fire at the set time, and the styling/design looks off.

**Alarm timing — real root cause found in our own code:** the "Enable exact alarms" button in `AlarmSetupScreen` was wired to `viewModel::refreshExactAlarmPermission`, which only *re-reads* the current permission status. It **never opened Android's system Settings screen** where the user can actually grant "Alarms & reminders." So the button silently did nothing, the permission was almost certainly never granted, and `AlarmScheduler` correctly fell back to `setWindow()` with a 10-minute delivery window for **every alarm** — which looks exactly like "the alarm doesn't fire at the time." The fallback logic itself was working as designed; the bug was that the UI gave the user no working way to avoid it. Also: the Alarm tab (`AlarmListScreen`) had **no visibility into this at all** — a user who skipped it during onboarding could never discover or fix it afterward.

**Fixes for alarm timing:**
1. `AlarmSetupScreen` — button now launches `Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM` (API 31+), and a `DisposableEffect` + `LifecycleEventObserver` re-checks permission status on every `ON_RESUME`, so the banner correctly disappears the moment the user returns after granting it.
2. `AlarmListViewModel` + `AlarmListScreen` — same banner and same real settings launch, now also on the Alarm tab.
3. **Battery-optimization exemption (F004-R24, explicitly required by the PRD, never implemented until now).** Aggressive background-process killing (especially on some OEM Android skins) can stop `AlarmReceiver`'s broadcast from ever starting `AlarmService`, which looks identical to "the alarm didn't fire" from the user's side. Added a second banner + button (`Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`) plus the `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` manifest permission it requires.

**Design — real bug found:** `MainActivity` called `DailyDivineTheme { ... }` with **no `religionId` argument**, silently defaulting to `0` — the "Spiritual" teal palette — for every user, regardless of which of the seven religions they selected. The whole point of defining seven distinct `ReligionPalette` values back in Sprint 1 was per-religion theming, but it was never actually wired to anything. Fixed: `MainViewModel` now reactively exposes `currentReligionId` (observes `UserPreferences` continuously, so switching religion in Settings re-themes the whole app immediately), and `MainActivity` passes it through. Also set explicit `onPrimary`/`onSecondary = White` in the color scheme, since those were left at Material3 defaults that don't account for our custom colors, risking poor text/icon contrast on buttons and FABs.

**A near-miss worth recording — caught by validation before it could ship:** while adding the battery-optimization permission comment to `AndroidManifest.xml`, I wrote a comment containing `--` (used as an em-dash). **That is illegal in XML comments** — the spec only permits `--` as part of the closing `-->`. It would have been a hard manifest-merge failure in the real build. Caught because I ran the manifest through Python's real XML parser after the edit (the same check added two rounds ago for the FileProvider work) rather than eyeballing it — and then validated *every* XML file in the project, not just the one edited (all valid now). This is exactly the class of mistake that's invisible to my brace-balance sweep (which only checks Kotlin) and only shows up as a confusing build error afterward.

**Being honest about certainty:** the exact-alarm-permission bug is a real, confirmed defect and a very plausible cause of the symptom — but I can't be 100% certain it's the *only* cause without knowing more about how the alarm is misbehaving on your device. **If alarms still don't fire correctly after this update, I need specifics to debug properly:** does it fire late, or never at all? What phone brand/Android version? After tapping the new banner buttons, do Settings → Apps → DailyDivine → "Alarms & reminders" and battery settings show as allowed?

**On "design not proper":** the per-religion theming bug and the contrast fix are concrete, real improvements — but "design" is broad and subjective, and this app has only ever had a functionality-first pass (default Material3 components, no custom fonts, minimal visual hierarchy). If specific screens look wrong to you, screenshots or a description of what's off would let me fix concrete things rather than guess.

**Verification performed:** full Kotlin brace/paren sweep (clean), *every* XML file in the project parsed with a real XML parser (all valid, after fixing the one real error), and cross-checked `DailyDivineTheme`'s actual signature against its new call site.

**Status:** 🟡 Seven files changed. The alarm-permission fix is high-confidence for the specific bug it targets; whether it fully resolves the reported symptom depends on your device's actual behavior.

### 2026-09-29 — Alarm engine audit: four real defects found by reading the code end to end

Started the new session by cloning the repo and tracing the whole alarm path (Scheduler → Receiver → Service → Ring screen) instead of waiting for logcat. Found four defects; the first is the suspect flagged in the handoff, the other three were not known.

1. **Placeholder audio crash (confirmed).** `res/raw/temple_bell.mp3` was 4 bytes of junk. `AlarmService.startTone()` called `MediaPlayer.prepare()` on it right after `startForeground()`, so the service could crash at the moment of ringing even with perfect scheduling. **Fix:** replaced with a real 6 s synthesized bell tone (`temple_bell.wav`, original work, no licensing issue; inharmonic partials with exponential decay, two strikes, silent tail for a clean loop). `startTone()` is now fail-safe: bundled tone, then the system default alarm sound, then silent-but-alive (logged), and never an uncaught exception. `stop()` guarded against `IllegalStateException`.
2. **NEW: daily alarm rang once, then never again.** `setAlarmClock`/`setWindow` are one-shot and nothing re-armed the next occurrence. **Fix:** `AlarmReceiver` is now `@AndroidEntryPoint`; after starting the service it calls `AlarmRepository.rescheduleNextOccurrence()` (via `goAsync()`) for non-snooze fires. Re-arm requires the next trigger to be at least 2 min ahead, so an alarm delivered slightly early by the inexact fallback cannot re-arm itself for "now".
3. **NEW: snooze overwrote tomorrow's alarm.** Snooze and daily alarm shared one `PendingIntent` request code (`alarm.id`), so a snooze replaced the daily alarm in AlarmManager. **Fix:** snoozes use `SNOOZE_REQUEST_OFFSET (100000) + id`; `cancel()` now cancels both.
4. **Auto-snooze cap never triggered.** `cyclesUsed` lived in the service instance, which is destroyed between cycles. **Fix:** carried in the re-fire Intent (`EXTRA_SNOOZE_CYCLES`) and read in `onStartCommand`.

**Also done:** `repeatDays` is now honored (ISO weekdays 1=Mon..7=Sun; empty/unparseable means every day). Added a debug-only "ring a test alarm in 10 seconds" button on the Alarm tab (hidden unless the APK is debuggable) that exercises the full Receiver → Service → Ring path without touching saved alarms.

**Still open / not done:** `alarmToneId` is still ignored (only one tone exists; 15 tones are roadmap item 2). `TTSManager` still uses `Locale.getDefault()`. A stale `AlarmRingActivity` is not dismissed when an auto-snooze fires while it is open (harmless, cosmetic).

**Verification performed:** brace/paren sweep over all `.kt`/`.kts` (clean); every XML file parsed (clean); grep-compared every call site of `schedule`, `scheduleSnooze`, `scheduleTest`, `rescheduleNextOccurrence` and `EXTRA_SNOOZE_CYCLES` against the new signatures; confirmed no remaining `.mp3` references. Not compiled (no Android SDK here), so **CI plus a device test are still the real proof.**

**Status:** 🟡 Eight files changed, one asset replaced. Confidence: high that items 1-3 are real defects; **not yet verified that they explain the user's "doesn't fire at the set time" report.**

### 2026-09-29 (b) — Real alarm tones + working tone picker + design pass v1

**Audio (roadmap item 2, partial).** 11 original synthesized tones bundled in `res/raw/` (16 kHz mono WAV, ~3 MB total): temple_bell, bamboo_flute, church_bell, tibetan_bowl, meditation_gong, soft_chimes, gentle_harp, peaceful_piano, nature_birds, nature_rain, nature_ocean. Generator is committed at `tools/generate_tones.py` so they are reproducible. Meets F004-R09 ("10+ tones"). **Deliberately NOT faked:** T02 Om Chanting, T05 Choir Hymn, T06 Azaan, T09 Shabad, T10 Shofar. Synthesized imitations of sacred recitation would be inaccurate and disrespectful; these need properly licensed real recordings. Numerically sanity-checked (no NaN/clipping, silent tails) but **not listened to by me; judge by ear on device.**

**Tone selection now works (`alarmToneId` no longer ignored).** New `AlarmTones` catalog with explicit `R.raw` references (release-shrinker-safe). `AlarmService.resolveToneResource` uses it, unknown ids fall back to temple_bell. New `TonePickerDialog` (tap a row to preview, Select to save, player released on dismiss); each alarm card shows "Tone: X"; the user's religion's tones are listed first. Saving goes through `AlarmRepository.updateAndReschedule`, so the PendingIntent carries the new tone. The `alarm_tones` Room table stays unused (catalog is in code, avoiding a migration).

**Design pass v1 (PRD 20.1), done without screenshots, so treat as a first cut:** Poppins 4 weights bundled (`res/font`, OFL license in `/licenses`), full type scale; verse text in the platform serif (Noto Serif on Android); shape scale 8/12/16 dp; page background tinted from the religion palette with white cards; Home: time-aware greeting, scrollable, elevated cards, serif verse with quotes, tinted bookmark/streak icons, thicker progress bar; alarm ring screen (S08): religion gradient, 64sp time, pulsing "Wake Up & Read", outlined Snooze.

**Verification:** brace/paren sweep, duplicate-import check, all XML parsed, resource file names validated (a capitalised license file inside `res/` would have broken the build, so it lives in `/licenses`), call-site signatures grep-compared. Not compiled here; CI is the compile check. Log from the device shows no crash on launch/alarm cleanup.

**Follow-ups:** onboarding alarm screen still has no tone selector (PRD S05); Om/Choir/Azaan/Shabad/Shofar recordings; per-screen polish for Library/Settings/Alarm list beyond the theme-level changes; user screenshots needed for the next design round.

### 2026-09-29 (c) — Library (browse/search/detail), Christianity content, content-loading fixes

**Two handoff claims were wrong; corrected here.** (1) "Settings has editable religion and language": false. Settings only *displayed* them (the code comment even said editing was a follow-up). Without an edit path, no one could ever reach a second religion's content. (2) Content migration only ran once, in onboarding, so (a) a shipped content update never reached existing users and (b) switching religion would have shown an empty state. Both fixed below.

**Fixes.**
- `SettingsViewModel.changeReligion()` + a religion picker dialog in Settings (F001-R04): loads the new religion's content *before* persisting the preference, so Home/Library never query an empty table. Streaks, bookmarks, alarms untouched. Religions with no content are labelled "Verses coming soon". Language remains read-only (only English content exists).
- `MainViewModel` now runs `ContentMigrationManager.migrateIfNeeded` for the current religion on every launch (F002-R13 as the PRD intended); a cheap no-op when already current.

**Library (S09/S10, F006).** Browse tab: categories for the user's religion, then verses in a category; search across the religion's verses (text and reference); tap any verse for a detail dialog (serif text, source, bookmark toggle); Favorites tab (existing, now tappable); honest "coming soon" empty state for religions without content. Category verse counts come from the *loaded* verses, not the JSON `verseCount` (Hinduism's JSON claims 700, only 5 exist).

**Content: Christianity, 79 verses (KJV).** Four categories: Psalms (22), Proverbs (18), Gospels (14), Letters & Prophets (25). Built by `tools/build_christianity_en.py` from the KJV text *by reference*, aborting on any missing reference, so no verse is typed from memory; day numbers 1-79 are contiguous with categories interleaved so consecutive days vary. Sources and licensing: `licenses/CONTENT_SOURCES.md`.

**Licensing risk flagged (needs your decision).** The 5 existing Hindu sample verses read like a modern, probably copyrighted translation; I could not verify their origin. Do not ship publicly until replaced with a verified public-domain translation (Edwin Arnold 1885 is the obvious candidate). Also: `originalText` is empty for Christianity (original Hebrew/Greek not included); nothing in the UI displays `originalText` yet.

**Verification:** brace/paren sweep, duplicate-import check, all XML and JSON parsed, constructor call sites grepped (no tests construct the changed ViewModels), DAO/prefs signatures compared against actual declarations. Not compiled here; CI is the compile check. Content verified by construction (pulled from source, reference-checked), not by reading all 79 verses by eye.

**Still open:** Hindu content replacement and expansion; Islam/Buddhism/Sikhism/Judaism/Spiritual content (each needs a verified public-domain source: e.g. Dhammapada in Max Muller's 1881 translation, JPS 1917 for Tanakh, Pickthall 1930 for the Quran, Macauliffe 1909 for Sikh scripture; licensing differs by country, so confirm); verse history screen; Library search is a plain substring match (no ranking); streak milestones/badges; notifications; journal; Sprint 7 items.

### 2026-09-29 (d) — Hinduism content replaced with public-domain Arnold translation

**Why:** the 5 sample Hindu verses had unverifiable (probably copyrighted) wording; flagged in entry (c). **Now:** `hinduism_en.json` v2 = 46 passages from Sir Edwin Arnold, *The Song Celestial* (1885), Project Gutenberg #2388 (page metadata states "Public domain in the USA"), in four categories: Wisdom of the Soul (11), Duty & Action (10), Peace & Self-Mastery (12), Devotion & Virtue (13). Chapters used: II-VII, IX, X, XII, XIII, XVI-XVIII. Arnold's text is not verse-numbered, so citations read "The Song Celestial, Ch. IV (Arnold, 1885)". Poetic line breaks are preserved.

**Provenance caveat (honest):** unlike the KJV builder, these passages were **hand-copied** from the Gutenberg HTML (sandbox cannot reach gutenberg.org), via `tools/build_hinduism_en.py`. I copied carefully but this is not machine-verified: spot-check several passages against gutenberg.org/ebooks/2388 before release.

**Existing installs (important):** the migration manager only inserts new verses, never deletes. New ids are 1101+ and categories 111-114, but the old verses (ids 1001-1005, category 101) remain on any install that already had them, and the unique (religionId, dayNumber) index will silently ignore new verses colliding on days 1-5. **Do Settings > Clear all data once (or reinstall)** on your phone. Fresh installs are fine. Not an issue for users who never had v1. (If we ever need to retire shipped verses for real users, the manager needs a `retiredVerseIds` feature; deliberately not built now.)

**Also fixed:** share-as-image used a fixed 56px font and would clip 10+ line passages; it now shrinks the font (down to 28px) until the text fits. Alarm ring preview flattens line breaks before taking the first sentence.

**Verification:** brace/paren sweep, XML and JSON parsed, contiguous day numbers and unique ids asserted by the build script, tests checked (they use fakes, not the asset files). Not compiled here; CI is the compile check.

**Still open:** Buddhism (Muller 1881 Dhammapada), Judaism (JPS 1917), Islam (Pickthall 1930; rights vary by country, verify), Sikhism (Macauliffe 1909), Spiritual/Universal; retired-verse support; notifications; streak milestones; journal.

### 2026-09-29 (e) — Buddhism content (Dhammapada, Müller 1881)

`buddhism_en.json` v1: **57 verses** from F. Max Müller's 1881 Dhammapada translation (Sacred Books of the East vol. X; Project Gutenberg #2017), four categories: Mind & Thought (11), Love & Anger (11), Wisdom & Right Living (22), Peace & Happiness (13). Cited by real verse number, e.g. "Dhammapada 183 (Müller, 1881)". Registered in `Religions.kt` (Buddhism no longer shows "coming soon"). Builder: `tools/build_buddhism_en.py` (asserts every selected verse has text, day numbers contiguous, ids unique).

**Provenance caveat (same as Hinduism):** hand-copied from the Gutenberg HTML, not machine-extracted, so spot-check a handful against gutenberg.org/ebooks/2017. Gutenberg's text drops diacritics. Müller's 1881 wording is dated Victorian English; modern translations (e.g. Buddharakkhita, Thanissaro) are still copyrighted, so the PD one is the only safe choice for now.

**No migration problem:** Buddhism was never loaded before, so installs just pick it up on selection (the launch-time migration from entry (c) handles it).

**Content status:** Hinduism 46, Christianity 79, Buddhism 57. Still empty: Islam, Sikhism, Judaism, Spiritual.

### 2026-09-29 (f) — Notifications (F009) and streak milestones

**Built.** Three notification types on three channels (Daily verse = default, Streak reminders = low, Milestones = default; the Alarm channel stays in `AlarmService`).
- **Daily verse (R01-R05):** WorkManager one-time work that renews itself each day (chosen over PeriodicWork because periodic work drifts inside its flex window). Shows the first 100 characters (line breaks flattened), tap opens the app, has a "Read" action. Default 7:00 AM, editable in Settings. `finally` always re-arms tomorrow, so an exception can't end the chain.
- **Streak reminder (R06-R09):** 8 PM, only if the app wasn't opened today AND the streak going into today is over 3 days. Uses the new `StreakRepository.streakEndingYesterday()`: the existing `calculateStreak()` starts at today and returns 0 when the app hasn't been opened yet, which is exactly the reminder's situation.
- **Milestones (R10/R11):** detected when Home loads; each milestone fires once (`lastMilestoneDays` persisted), as a notification plus an in-app congratulations dialog.
- **Controls (R13/R15):** Settings > Notifications: independent switches, delivery-time picker, and a banner with an "Open system settings" button if the system has notifications off. Debug builds also get "send test notifications now".
- **Plumbing:** workers reach Hilt singletons via an `@EntryPoint` (no `@HiltWorker`, so WorkManager's default initializer in the manifest is untouched). `MainViewModel` keeps scheduled work in sync with prefs: KEEP on app launch (opening the app never pushes a pending run back, but a dead chain is revived), REPLACE on real setting changes, cancel-all when data is cleared.

**Bug found and fixed along the way.** Home only recorded "opened today" when its ViewModel first loaded. A ViewModel kept alive in memory across midnight never recorded the new day and showed yesterday's verse, which would also have made the streak reminder wrong. Home now refreshes on every app start (`ON_START`), serialised with a mutex so the start-up load and the refresh can't both treat a milestone as new.

**Tests:** `NotificationSchedulerTest` (5 cases: later today, already past, exactly on the minute, seconds before, crossing midnight). The delay math was also cross-checked independently in Python. Not compiled or run here; CI runs it.

**Not done / simplified (deliberate):** quiet hours (R14); the milestone deep link goes to Home, not a badge screen (R12; no badge screen or Lottie animation yet); daily-verse time defaults to 7:00 rather than "same as alarm time" (R02); streak freeze still unbuilt; notifications use system icons (no custom drawable yet); delivery is inexact (Doze can delay by minutes, so AC1 "arrives at configured time" means approximately); `longestStreak`/`totalDaysActive` are still just the current streak.

**Verification:** brace/paren sweep, duplicate-import check, XML parsed, call-site signatures compared (`getDailyVerse`, `getEntryForDate`, `UserPrefsState` defaults). Not compiled here; CI is the compile check, then a device test.

### 2026-09-29 (g) — Journal / reflection with mood (F011) + History tab

**Built.**
- **Home reflection card (R01/R02/R03/R05):** text field under the verse with the PRD placeholder "What does this verse mean to you today?", five optional mood emojis (tap again to clear), autosave debounced at 500 ms. Mood taps save immediately. A flush on `ON_STOP` means text typed in the last 500 ms is not lost when the app is backgrounded. Reopening the app the same day shows the saved reflection (AC2); a refresh never overwrites text the user is mid-typing.
- **Storage (R06/R08):** no schema change. The existing `streaks` table already had `journalText` and `moodEmoji`, so a reflection is linked to the day's verse and date by construction. Saves use a new `StreakDao.updateJournal` UPDATE query, *not* `insertStreakEntry` (REPLACE would reset the row).
- **Library > History tab (R04, F006 AC5):** past days newest first with date, verse reference, mood, reflection snippet; tap for a detail dialog with the verse and the full reflection.
- **Fixed on the way:** Home's empty state still said "only Hinduism has sample content in this build" (stale since Christianity/Buddhism shipped); it now says verses are coming soon and points to Settings.

**Correctness details worth knowing.** A debounced save captures the date the text was written, so a save firing just after midnight still lands on the right day (unit-tested). Saving for a day with no entry is a deliberate no-op: an entry only exists once that day's verse was shown, so religions with no content have no journal.

**Tests:** new `JournalRepositoryTest` (6 cases: read-back, blank-to-null, save doesn't reset/duplicate the entry, no-op without an entry, date correctness, history order and verse join). **Adding `getVerseById` to the `VerseDao` interface would have broken the unit-test compile** because `ContentMigrationManagerTest.FakeVerseDao` implements that interface; caught by grep and fixed. Not compiled or run here; CI runs them.

**Not done (deliberate):** export (F011-R07 is premium-only and F012-R15; premium gating/billing doesn't exist yet, and shipping it ungated would give away a premium feature); editing past reflections (History is read-only); `journal_entry_written` analytics (no analytics wired); reflection search.

**Verification:** brace/paren sweep, duplicate-import check, XML parsed, DAO implementors grepped. Not compiled here.

### 2026-09-29 (h) — Streak & Badges screen, milestone celebration, streak-stat fix

**Bug fixed first.** `StreakRepository.calculateStreak()` reported `longestStreak` and `totalDaysActive` as simply the *current* streak (a TODO from Sprint 3). Consequences: Home's "Day N of your journey" was really the current streak, and any "badge earned" logic would have taken badges back the moment a streak broke. Extracted a pure `StreakCalculator` (current = consecutive days ending today; longest = best run anywhere in history, never below current; total = distinct days opened) and the repository now uses it via a new `StreakDao.getAllDates()`.

**Built.**
- **Streak & Badges screen** (route `badges`, reached by tapping the Home streak card or the milestone notification): Current / Longest / Total stats with an 800 ms count-up, progress to the next milestone, and all 10 PRD badges in a grid. A badge counts as earned if the *longest* streak reached it; unearned badges are grey with a lock and show "Reach N days".
- **Milestone celebration (F003-R06):** replaces the plain dialog from the notifications round with a full-screen overlay: 2 s confetti, the badge popping in with scale + bounce (PRD animation table), and "View my badges".
- **Deep link (F009-R12):** the milestone notification now opens the badges screen (extra `open_badges`; only on a genuine launch from the notification, not after rotation; only for returning users; Back returns to Home).
- Badge unlock bounce on earned tiles (PRD animation table).

**Honest deviation: confetti is not Lottie.** The PRD specifies a Lottie confetti. No Lottie asset is bundled and none could be fetched offline, so it is drawn natively on a Compose `Canvas` (70 particles, fixed seed so it is identical each time). `lottie-compose` stays as a dependency; swapping in a `LottieAnimation` later does not touch any caller. Also, `Card(onClick=)` is experimental in this BOM, so the clickable streak card uses `Modifier.clickable`.

**Tests:** new `StreakCalculatorTest` (8 cases: empty, first open, consecutive, missed day, old-run-beats-current, "yesterday is not today", duplicates, month/year boundary). All 8 expectations were cross-checked by running the same algorithm independently in Python (all true). **Adding `getAllDates()` to `StreakDao` would have broken the unit-test compile** because `JournalRepositoryTest.FakeStreakDao` implements that interface; found by grep and fixed (second time this pattern has bitten, so: any new DAO method means grep `: *Dao {` in tests first). Not compiled or run here; CI runs them.

**Not done (deliberate):** streak freeze (F003-R07..R09: free users 1/month, premium 1/week) needs per-user freeze tracking plus premium gating; deferred to Sprint 7 with billing. `streakEndingYesterday()` (for the 8 PM reminder) still uses its own loop rather than the calculator (works, could be unified). Badge share-image and the home-screen widget streak counter (F003 AC6) not built.

**Verification:** brace/paren sweep, duplicate-import check, XML/JSON parsed, call sites grepped (`HomeScreen`, `StreakCard`, `calculateStreak`, `DailyDivineNavGraph`), DAO implementors grepped. Not compiled here.

### 2026-10-03 — Launch crash: HomeViewModel property-initialisation order (PROBABLE cause, not yet confirmed by a stack trace)

**Symptom (user):** app crashes when opened, after installing the notifications + journal + badges builds.

**Root cause (strong reasoning, not proven; awaiting `adb logcat -b crash`):** in `HomeViewModel`, `loadMutex` (added in the notifications round) and `saveJob`/`pendingDate` (journal round) were declared *below* the `init` block. Kotlin initialises properties top to bottom, and `init` immediately starts collecting `userPreferences.state`. DataStore can emit an already-cached value without suspending (MainViewModel has already read it by the time Home is created), so the collector can reach `loadMutex.withLock` before `loadMutex` has been assigned: a `NullPointerException` inside the constructor, thrown the moment Home is built. It would not show on every device/timing, which is why it slipped through; CI cannot see it.

**Fix:** the three properties now sit above `init`, with a comment explaining why the order matters. Swept every class with an `init` block for the same pattern: `HomeViewModel` was the only offender (`MainViewModel`, `SettingsViewModel`, `BadgesViewModel`, `AlarmRingViewModel`, `OnboardingViewModel` declare everything they use before `init`).

**Lesson / standing habit (add to the verification list):** when adding a property to a class that has an `init` block, declare it above `init`; grep for properties after `init` before every delivery.

**Status:** 🟡 fix delivered; if the user still crashes after this build, the stack trace is needed, because this was diagnosed by reading, not from a log.

### 2026-10-04 — Alarm TTS made real, repeat days UI, alarm card polish, voice speed

**User question:** "what is the TTS toggle on the alarm card; is it implemented; will it work?" **Honest answer: it was NOT implemented.** `Alarm.isTTSEnabled` was stored and passed into the ring Intent as `EXTRA_TTS_ENABLED`, but nothing ever read it, so the switch did nothing (AC7 / F004-R18 unmet). Onboarding defaults it ON, so every user who finished onboarding had a dead switch. Should have been flagged in the original status; it was listed as "implemented" in the handoff.

**Fixed.**
- **F004-R18 / AC7:** tapping *Wake Up & Read* looks up the alarm; if TTS is on, MainActivity is launched with `auto_read`, flows through `NavGraph` to Home, and `HomeViewModel.autoRead()` speaks the verse once (waits up to 5 s for the engine, which was only just created; guarded so it never repeats). The alarm is silenced *before* the DB lookup so waking up is never delayed; a failed lookup just means no auto-read.
- **TTS honesty (F005-R06):** `TTSManager.speak` now returns `SpeakResult` (STARTED / ENGINE_NOT_READY / LANGUAGE_UNAVAILABLE) instead of failing silently; Home shows a toast ("voice still starting" / "no voice installed for this language").
- **Language:** previously `Locale.getDefault()` (the phone's language). Now the verse's own `languageCode` (the long-standing follow-up).
- **F012-R06:** Settings > Voice > Reading speed (Slow 0.75x / Normal / Fast 1.25x), persisted; used by Home playback and auto-read.
- **Label clarity:** alarm card "TTS" is now "Read verse aloud" with the line "Speaks today's verse after you tap Wake Up & Read"; onboarding wording matches.

**Also found and fixed: repeat days had no UI.** The scheduler has honored `repeatDays` since the alarm audit, but nothing let a user set it, so every alarm was permanently daily (F004-R08). The alarm card now has seven day circles (M-S), at least one must stay selected (an empty set would be read as "every day", which would look like the tap did the opposite), with TalkBack descriptions.

**Polish.** Alarm card redesign: large time, live "Rings in 7h 30m" line (refreshes every 30 s), dimmed when off, tone row with icon, clearer spacing. Next-trigger maths extracted to a pure public `AlarmScheduler.computeNextTriggerTime(..., nowMs)` so it could finally be unit-tested.

**Tests (new, 21 cases).** `AlarmSchedulerTest` (11: today/tomorrow, weekday skipping weekend, Fri before/after, Sunday = ISO 7, strictly-after at the exact minute, re-arm lead, empty/garbage = daily, parse/format) and `AlarmTimeFormatTest` (4 groups). Every expectation was cross-checked against an independent Python implementation (all true). Not compiled/run here; CI runs them.

**Not done / limits to know.** TTS needs a voice installed on the phone (usually Google TTS is present; other languages may need a download) and the verse content is English-only today. The debug "ring a test alarm" button does not auto-read (its alarm id has no saved TTS setting): test with a real alarm 2 minutes out. Auto-read speaks over the lock screen if the phone is still locked when Home opens. Settings has no TTS voice picker (F012-R05) or pitch.

**Verification:** brace/paren, duplicate imports, XML/JSON, call-site greps (`speak`, `calculateNextTriggerTime`, `TTSManager(`), plus the new **property-after-`init` scan** (lesson from the launch crash): clean. Not compiled here.

### 2026-10-04 (b) — CI compile failure: files from an earlier round missing in the repo; delivery method changed

**Symptom (CI `testDebugUnitTest`):** `Unresolved reference: MilestoneCelebration` (HomeScreen.kt), and `badges` / `Badges` / `BadgesScreen` (NavGraph.kt).

**Root cause:** the repo had this round's `HomeScreen.kt` and `NavGraph.kt` (which reference the badges feature) but not the badges-round files they depend on: `ui/badges/*`, `ui/components/{BadgeMedal,Confetti,MilestoneCelebration}.kt`, `Screen.Badges` in `Screen.kt`, `domain/StreakCalculator.kt` and related DAO/test changes. Those were delivered in the badges round, but the later rounds' PowerShell commands listed **only that round's changed files** (the launch-crash round and the TTS round), so a skipped round could never self-heal. **My delivery process was the weak point**, not the code: verified the delivered tree is complete (88 Kotlin files, 0 unresolved project imports).

**Process fix:** (1) from now on every round ships a **full mirror** command (`app\src`, `licenses`, `tools`, CHECKLIST) instead of a per-round file list, so the repo always matches the zip regardless of what was skipped; (2) new `tools/check_imports.py` (cross-file import resolution sweep; run in the sandbox before every delivery and runnable locally with `python tools/check_imports.py`). Added to the standing verification list next to the brace sweep, the XML sweep, the signature grep and the property-after-`init` scan.

**Status:** 🟡 awaiting a green CI run after the mirror sync.

### 2026-10-04 (c) — Pre-CI static review (no compiler available): what was checked, what was found

Because several rounds were never compiled here, a systematic review was done before CI's first full compile.
- **Declarations vs. usages:** `StreakEntry` fields vs. `JournalRepositoryTest` constructors; all 7 `StreakDao` methods vs. the test fake; `StreakInfo`/`MilestoneBadge` members vs. `BadgesScreen`; `isoFormatter`; `TimePickerDialog` closes itself after confirm (so Settings' picker does not stay open). All consistent.
- **Dependencies:** `work-runtime-ktx:2.9.0`, `mockk`, `junit`, `coroutines-test`, Hilt 2.50 all present; no warnings-as-errors flag.
- **New sweeps (both saved in `tools/`, both clean):** `check_imports.py` (every project import resolves; 88 files) and `check_symbols.py` (a file USING a project class or distinctively-named top-level function from another package without importing it).
- **Found:** `SettingsScreen` carried a private duplicate of the shared `formatTime12h` (same output); removed, now uses `util.formatTime12h`. Not an error, but duplicated logic.
- **Read end-to-end:** `HomeViewModel` (patched by string edits across five rounds): declaration order correct, types consistent.

**Standing pre-delivery checklist (all run in the sandbox):** brace/paren balance; XML validity; JSON validity; duplicate imports; `tools/check_imports.py`; `tools/check_symbols.py`; property-after-`init` scan; DAO-implementor grep whenever a DAO method is added; grep call sites when a signature changes. **None of these replaces a compile**: CI plus a device run remain the real proof.

### 2026-10-04 (d) — Accessibility pass (PRD section 21 / 20.3)

**Measured first, then fixed.** WCAG contrast of the PRD palettes (white-on-primary and primary text on white / the tinted page): **Hinduism 3.16:1 and Sikhism 3.79:1 FAILED the PRD's own 4.5:1 minimum** (also 2.88 / 3.46 on the tinted page); the other five passed. Dark theme had never been checked at all (Christianity's blue on the dark surface is ~3:1).

**Fixes.**
- **Contrast (new `ui/theme/Contrast.kt`):** brand colours are nudged only as far as needed, never replaced. A colour that already passes is returned *unchanged* (Christianity, Buddhism, Judaism etc. are exactly as designed). Estimated result: Hinduism ~`#C5431A` (~5.0:1), Sikhism ~`#C54500` (~4.95:1). Dark theme: primary is *lightened* until it passes on all three M3 dark container colours, and `onPrimary` is chosen automatically (dark text on a light primary).
- **Ring screen / badges:** white text sits on a gradient that is darkened to guarantee white >= 4.5:1 in either theme; locked-badge grey darkened so the white lock icon passes; subtitle text no longer 90% alpha.
- **A11Y-09 Reduce Motion (new `rememberReduceMotion()`):** if the system animator scale is 0, confetti is omitted and the ring-screen pulse, badge bounce, medal pop and streak count-up all snap to their end state.
- **A11Y-05 TalkBack / A11Y-06 Switch Access:** every switch is now one labelled control (`toggleable`, role Switch): "Daily verse, switch, on" and "7:00 AM, ..., switch, on" instead of an unlabelled switch beside loose text. Mood emojis are radio buttons named "Feeling Calm" etc. with selection announced (A11Y-04: state not conveyed by colour alone); weekday circles already had names. Mood buttons grow with font size (min 48 dp) instead of clipping (A11Y-07).
- **Theme consistency:** `primaryContainer` was never set, so the onboarding religion picker's selected card showed Material's default lavender in every religion; it is now tinted from the religion's colour with readable text.

**Tests (new `ContrastTest`, 9 cases):** every palette in light and dark passes 4.5:1 for primary-on-white, primary-on-surface, white-on-primary, primary-on-dark-containers, text-on-dark-primary and text-on-selected-card; passing palettes are exactly unchanged; failing ones only get darker. The loop's termination guarantees the invariant; numbers cross-checked in Python (worst dark selected-card contrast ~8.8:1).

**Honest limits (not verified on a device):** nothing here was run with TalkBack, a 200% font size or dark mode on a real phone; contrast is verified by calculation, not by eye. At very large font sizes the seven weekday circles (fixed 40 dp) may crowd. They are below the 48 dp touch target (A11Y-02): a deliberate trade-off so seven fit across a phone; revisit with a two-row layout. Onboarding screens were not reviewed in detail. No images need `contentDescription` beyond decorative icons (set to null on purpose). A11Y-11 (announce errors) has nothing to apply to yet (no validated forms).

**Verification:** brace/paren, duplicate imports, XML/JSON, `check_imports.py` and `check_symbols.py` (91 files), property-after-`init` scan: all clean. Not compiled here.

### 2026-10-05 — Onboarding refresh + NEW FEATURE: daily verse wallpaper (home / lock screen)

**New requirement from the user (not in the PRD):** the phone wallpaper changes daily to that day's verse; the user can upload their own background and the app keeps updating the verse on it; home screen and/or lock screen, user's choice.

**Daily wallpaper (built).**
- **Where:** Settings > Personalise > Daily wallpaper (route `wallpaper`). Live preview of exactly what would be applied; apply to **Off / Home / Lock / Both**; background = **theme gradient** (religion colour, darkened to guarantee white text >= 4.5:1) or **the user's own photo**; verse position **Upper / Middle / Lower** (home screens are busy with icons, lock screens show a clock near the top, so the user can move the text); daily update time (default 5:00 AM); "Update wallpaper now"; last-updated date.
- **How it works:** `WallpaperRenderer` draws the verse (serif, shrink-to-fit up to 10+ line passages, shadow for legibility; photos centre-cropped and dimmed ~45%); `WallpaperUpdater` (Singleton + mutex) sets it with `WallpaperManager.setBitmap(..., FLAG_SYSTEM and/or FLAG_LOCK)`. Daily work uses the same self-renewing WorkManager pattern as notifications (`WallpaperScheduler`/`WallpaperWorker`, via the existing Hilt entry point). **Because WorkManager is inexact and Doze can delay it, the app also catches up every time it comes to the foreground** (`HomeViewModel.refresh`), so the wallpaper is current as soon as the user opens the app.
- **Photo upload:** system photo picker (no storage permission; the app sees only the chosen photo). The photo is copied to private app storage, EXIF-rotated upright, and capped at 3200 px with a decoded-pixel budget (a 108 MP photo would otherwise be ~430 MB), so a later background run never depends on an expiring content:// Uri. "Clear all data" deletes it.
- **Consent & honesty:** OFF by default; first enable shows "Replace your wallpaper?" because the app **cannot restore the previous wallpaper**; the screen says so plainly, and says turning it off leaves the last wallpaper in place. Unknown stored values fall back to OFF (never applies by accident). Only new permission: `SET_WALLPAPER` (normal, install-time, no prompt).
- **Tests:** `WallpaperRulesTest` (14 cases: update rules, target parsing and screen mapping, text-position safe band, photo sample size for 12/48/108 MP incl. memory budget and power-of-two). Expectations cross-checked in Python (all true). Rendering itself (Canvas/StaticLayout) needs a device, as does `setBitmap`.

**Not verified / limits (be honest with the user):** NOT run on a device. Some phones (custom lock-screen or theme engines, managed/work profiles) ignore or override lock-screen changes; `setBitmap` may fail on such devices (reported to the user as "this phone wouldn't let DailyDivine change the wallpaper"). Launchers may crop a screen-sized bitmap slightly differently. Not built: a true live wallpaper service, rotating several photos, font choice, a different background per day, undo/restore of the previous wallpaper, premium gating (billing doesn't exist yet; decide whether this is a premium feature before release). Play Store: the listing/data-safety text should state that the app sets the wallpaper.

**Onboarding refresh (all 5 screens, signatures unchanged so navigation is untouched).** New shared `OnboardingScaffold` (step indicator "Step N of 5" announced by TalkBack, heading, scrolling content so large fonts never push buttons off-screen, pinned action area), `HeroMedal`, `FeatureRow`. Welcome: hero + three benefit rows. Religion: 2-column cards, each in its **own religion colour**, selected = border + tint + check, selectable radio semantics. Language: one selectable row per language and an honest note that verses are English-only for now. Alarm: big tappable time card (48 sp), labelled toggle for read-aloud, exact-alarm banner kept. Notifications: hero + three benefit rows. All logic (permission launcher, lifecycle re-check, time picker) preserved.

**Verification:** brace/paren, duplicate imports, XML/JSON, `check_imports.py` + `check_symbols.py` (101 files), property-after-`init` scan: all clean. No DAO methods added. Not compiled here.

### 2026-10-12 — Pulled latest main; public-APIs research; Islam content (Pickthall)

**Repo state.** Fresh clone of `main` (HEAD `5b2f21e`) is **byte-identical to the tree delivered last round** (160 files, zero diffs), so the full-mirror sync landed. CI result could not be read (GitHub's anonymous API rate limit was exhausted); **still need the user's CI result** (first full compile since the badges round).

**Research: public-apis/public-apis and alternatives** (full write-up in `licenses/API_RESEARCH.md`). Conclusions:
1. The list is a directory of APIs, **not of content licences**. The aggregated Quran dataset has no licence field for any of its 492 editions and mixes modern copyrighted translations with public-domain ones. Sefaria records a licence per version (JPS 1917 = Public Domain; JPS 1985 and 2023 = CC-BY-NC, unusable commercially).
2. **Scripture must not be a runtime API dependency** (offline alarm/verse/wallpaper, API churn, per-version rights). Chosen approach, same as KJV/Arnold/Muller: use APIs and datasets at **build time behind a licence gate**, ship JSON.
3. Most "helpful" extras can be computed **offline**: Hijri calendar (`HijrahChronology`), Hebrew calendar (`android.icu.util.HebrewCalendar`), Easter (Computus), prayer times and sun/moon (Adhan MIT, commons-suncalc Apache 2.0). Only Hindu festivals (lunisolar panchang) genuinely need an external dataset.
4. Quote-of-the-day APIs: avoid for scripture (attribution, rate limits, murky provenance); for a Spiritual category curate public-domain classics.
Limit: live endpoints cannot be called from the sandbox, so uptime/rate limits/terms must be re-checked at integration time.

**Islam content (new): 34 Quran passages, Pickthall 1930, public domain.** Four categories: Mercy & Forgiveness (6), Patience & Trust (12), Guidance & Knowledge (7), Character & Kindness (9). Built by `tools/build_islam_en.py`, **machine-extracted by reference** (aborts on a missing reference), cited "Quran 94:5-6 (Pickthall, 1930)". English only: Arabic deliberately excluded (Tanzil's Arabic is CC BY 3.0 with a no-modification clause and attribution/link requirements). Dataset drops verse-final punctuation; not patched, multi-verse passages use one line per verse. **Review caught two bad selections** (printed every passage and read them): 65:2-3 opens with divorce rulings; 7:156 opens with Moses's prayer and a punishment clause; replaced with 6:54 and 93:3-5; 40:60 skipped (hell clause). Registered in `Religions.kt`. **The editorial selection must still be vetted by a Muslim reviewer before release.** Pickthall's 1930 English is archaic.

**Content status:** Hinduism 46, Christianity 79, Buddhism 57, **Islam 34**. Still empty: Judaism (needs sandbox access to `storage.googleapis.com`, Sefaria's export host), Sikhism (blocked on translation permission, see API_RESEARCH.md), Spiritual.

**Verification:** brace/paren, XML/JSON, `check_imports.py`, `check_symbols.py` (101 files). No Kotlin logic changed beyond the registry entry. Not compiled here.

### 2026-10-13 — Bug: daily wallpaper only changes when the app is opened (also affects daily-verse and streak notifications)

**Symptom (user):** the wallpaper does not change by itself; it updates once the app is opened.

**Root cause (strong reasoning from the code, not proven on the device):** the wallpaper, the daily-verse notification and the 8 PM streak reminder were all scheduled as WorkManager one-time work with an hours-long initial delay. WorkManager rides JobScheduler: on an idle phone overnight (Doze, App Standby buckets, OEM battery managers) such a job runs only in a maintenance window, which can be hours after the requested time, or when the user next wakes the phone. The user's alarms never showed the problem because they use `setAlarmClock`, the one call Doze exempts. The app-open catch-up (`HomeViewModel.refresh`) is why the wallpaper "fixed itself" on opening. **The daily notifications very likely had the same lateness; they were never reported because the user may not have waited for them.**

**Fix.**
- New `jobs` package: `DailyJob` (WALLPAPER / DAILY_VERSE / STREAK_REMINDER), `DailyAlarmScheduler` (AlarmManager `setAndAllowWhileIdle`, delivered in Doze, no extra permission), `DailyJobReceiver` (Hilt, `goAsync`; runs the job, then ALWAYS arms tomorrow's alarm in `finally`). This is now the **primary** trigger; the WorkManager chains stay as a **backup** and each mechanism re-arms the other, so either can revive a dead chain.
- Jobs are idempotent per day (`wallpaperLastEpochDay`, new `lastVerseNotifEpochDay` / `lastStreakNotifEpochDay`): if both triggers fire, the user gets one wallpaper update and one notification.
- `BootReceiver` now also re-arms the daily alarms after reboot and on `MY_PACKAGE_REPLACED` (app update), because AlarmManager forgets alarms on reboot.
- **Design correction found while writing it:** I first used "skip if a PendingIntent exists" on app launch. A PendingIntent persists after its alarm has fired, so that cannot tell a live chain from a dead one. Launch/boot now always re-arm (safe: the trigger is an absolute wall-clock time). A 30 s minimum delay stops a job re-arming itself for "now".
- **Diagnostics in the app:** Wallpaper screen shows "Last check: today 5:02 AM, background alarm: wallpaper updated" (who triggered the last run and the result), so the next report can say exactly whether the background path ran. Plus a battery tip card with a button to allow background activity (shown only while the feature is on and the app is restricted).
- Tests: `DailyJobPlanTest` (8: distinct PendingIntent request codes, unknown job names ignored, nothing scheduled before onboarding, each job's switch and time) and `WallpaperLastCheckTest` (6). Expectations cross-checked in Python.

**Limits (honest).** Doze can still delay `setAndAllowWhileIdle` by several minutes (it is inexact by design; exactness would need the exact-alarm permission and is not worth it for a wallpaper). Aggressive OEM task killers (MIUI, ColorOS, Funtouch and similar) treat swiping the app away like a force-stop and clear ALL alarms and jobs until the app is opened again; the app cannot override that: the battery card and the phone's "autostart/unrestricted battery" setting are the only remedies. **Not tested on a device.**

**Verification:** brace/paren, duplicate imports, XML, `check_imports.py` + `check_symbols.py` (107 files), property-after-`init` scan: clean. A scripted edit failed halfway on a wrong relative path; the state was re-verified marker by marker before continuing. Not compiled here.

**Device diagnostics (PowerShell, phone connected):** `adb shell dumpsys alarm | Select-String -Context 0,8 dailydivine` (is the alarm armed?), `adb shell dumpsys jobscheduler | Select-String -Context 0,10 dailydivine` (is the WorkManager backup queued?), `adb shell am get-standby-bucket com.dailydivine.app` (a "rare" or "restricted" bucket explains lateness).

### 2026-10-19 — Google Play release readiness: signed AAB pipeline, policy fixes, privacy policy, landing page

**Repo state.** Sandbox working copy was wiped (as warned); re-cloned `main` (HEAD `72a7dbf`, the wallpaper/alarm fix): the repo is the source of truth. CI result for that commit still not seen by me.

**Blocker found by research: Google Play now requires new apps to target Android 16 (API 36)** (since 2026-08-31). The app targeted 34, so an AAB would have been **rejected at upload**. **Chosen fix (lowest risk): `targetSdk = 36`, `compileSdk` stays 34.** The official Android build docs state targetSdk is independent of compileSdk ("higher, the same, or lower"), so no AGP/Kotlin/Compose migration was needed. **This is the single biggest unverified assumption** (cannot compile here): if the first release build rejects it, the fallback is a planned toolchain upgrade (AGP 8.10+, Gradle 8.11+, Kotlin 2.x with the Compose compiler plugin, KSP/Hilt/Room matched). Also needed for API 35/36 runtime behaviour: `enableEdgeToEdge()` in MainActivity, edge-to-edge handling + light system-bar icons on the always-dark alarm screen, `imePadding()` on Home (journal field above the keyboard), `enableOnBackInvokedCallback` (the ring screen already used the back-dispatcher callback, so predictive back is safe).

**Build and CI.**
- `app/build.gradle.kts`: version from `-PappVersionCode/-PappVersionName` (defaults 2 / 1.0.0: a lower default code would block installing over a phone's existing build); release **signing from env vars** (unsigned bundle if absent, so an unsigned/debug-signed build can never reach Play); **R8 + resource shrinking ON**; lint report kept but non-blocking.
- `proguard-rules.pro`: keep `data.content.**` (**Gson fills the verse files by reflection; without it a minified build would silently ship with no content**), Room entities, readable stack traces.
- New `release.yml` (manual): readiness gate, unit tests, restore keystore from secrets (fails clearly if missing), `bundleRelease`, then verifies: jar signature, **merged-manifest guardrails** (fails on INTERNET, AD_ID, BILLING, REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, ACCESS_NETWORK_STATE; requires targetSdk 36), `bundletool validate`, bundle versionCode/versionName equal the inputs, R8 mapping embedded; uploads AAB + mapping + manifest + lint report; optional Play internal-testing upload (draft); deletes the keystore from the runner. New `pages.yml` publishes `docs/`.
- `tools/check_release_readiness.py` (gate, tested on a copy: passes when configured; fails on added INTERNET, re-added Firebase, placeholders) and `tools/configure_release.py` (fills name/email/Play URL everywhere).

**Policy and privacy fixes (things that would have caused rejection or contradicted the privacy promise).**
- Removed unused **Play Billing 6.1** (Play requires 8.0+ for apps that include it), **Firebase Analytics** (advertising-ID permission + data-collection disclosure), **Media3, Coil, Lottie** (zero uses in code). Result: "no data collected" in the Data safety form is true.
- Removed `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` (Play restricts it); both battery tips now open the plain system list (`ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS`, no permission).
- `allowBackup=false` and removed the backup XML files: restoring only part of the data (database yes, DataStore preferences no) onto a new phone would have produced an inconsistent state with alarms not scheduled; also matches the privacy policy.
- Real **adaptive icon** (dawn sunrise, vector, Android 13 themed layer) replacing the placeholder bitmaps; Play icon 512, feature graphic 1024x500, website images generated by `tools/generate_brand_assets.py` (checked by eye; fixed a clipped title and grey "reflection" lines).
- Settings > **About**: privacy policy, terms, content sources & credits (attribution for the public-domain texts and Tanzil), contact, version.

**Website (`docs/`, GitHub Pages):** landing page (features, illustrated screens clearly labelled as illustrations, traditions with honest "coming soon", privacy promise, FAQ, no external requests, dark mode, accessible), **privacy policy written from the verified facts** (what is stored on-device, religion flagged as sensitive, permissions table, TTS note, no internet permission, backups off, deletion, children, rights), terms (not a religious authority, alarm-reliability and wallpaper disclaimers, sources). HTML structure validated.

**Play Console materials (`play-store/`):** listing copy (length-checked: 26/30, 78/80, 2069/4000), content-rating and audience answers (13+; not 'children'), Data safety answers, and ready-to-paste declarations for exact alarms (alarm clock), full-screen intent (alarm) and the media-playback foreground service (plus the demo-video instructions), and `RELEASE.md` (keystore, secrets, Pages, first manual upload, closed test, production).

**Timeline fact (researched):** personal developer accounts created after 2023-11-13 need a closed test with >= 12 testers for 14 continuous days before production access; internal testing does not count.

**Needs the user:** developer name + email (`configure_release.py`), keystore + 4 GitHub secrets, enable Pages (Source: GitHub Actions), own phone screenshots, a Play Console account/app, a short alarm demo video for the foreground-service declaration, and a human review of the policy and terms (accurate to the app, not legal advice) and of each tradition's passage selection.

**Not verified:** nothing here was compiled or run (no SDK); the workflows are YAML-validated only. The gate script, configure script, HTML structure and listing lengths were tested.

**Verification:** brace/paren, duplicate imports, XML (res and manifest), `check_imports.py` + `check_symbols.py` (109 files), property-after-`init` scan, resource-name validity, stale-reference grep, readiness gate (happy path and 3 deliberate failures). Still open from before: CI result for the last commit; alarm confirmation; Judaism (needs `storage.googleapis.com` allowed in the sandbox); Sikhism (needs translation permission).

### 2026-10-21 — First release-workflow run failed: `versionCode is set to 0`

**Symptom (CI, step "Build signed release bundle"):** `android.defaultConfig.versionCode is set to 0, but it should be a positive integer.`

**Root cause:** the workflow was started with `version_code = 0`. My input check (`^[0-9]+$`) accepted 0, and the Gradle default only applies when the property is *missing*, so an explicit 0 went straight to the Android plugin, which rejects it with a long stack trace. The user input had no default, which made 0 an easy value to type. **My validation gap, not a setup problem.**

**Fix:** (1) workflow check is now `^[1-9][0-9]*$` with an explicit "never 0" message; (2) `version_code` input defaults to `1`; (3) `app/build.gradle.kts` fails immediately with a plain message for any `appVersionCode` below 1 or non-numeric; (4) RELEASE.md says "never 0". Rules tested (0, 00, empty, negative, decimal, text rejected; 1, 2, 10 accepted).

**What this run proved (steps before the failure all succeeded):** the readiness gate passed (placeholders were filled in), `testDebugUnitTest` passed with `targetSdk = 36` / `compileSdk = 34` (so the biggest assumption from the release round, that AGP 8.2.2 accepts that combination, held), and the keystore secret was restored. Still unproven: R8-minified release compile, signing, the merged-manifest guardrails, bundletool validation.

**Process note:** the zip still contains the placeholders (`REPLACE_ME_*`). Do NOT mirror `docs/` or `app/src/` from the zip onto the user's repo any more: it would overwrite the name/email the user already filled in. From now on deliver targeted file lists.

### 2026-10-22 — Second release-run failure: my merged-manifest guard forbade `ACCESS_NETWORK_STATE`

**Symptom (CI, step "Verify the merged manifest"):** `Forbidden permission present in the merged manifest: android.permission.ACCESS_NETWORK_STATE`. The build, R8 minification and signing had all succeeded; the run stopped at my own guardrail.

**Root cause:** `ACCESS_NETWORK_STATE` is added automatically by WorkManager (a library we use). It is a normal permission that only lets an app *see* whether the phone is online; it cannot send or receive data, so it does not contradict "no INTERNET permission / no data collected". My guard used a fixed forbidden list that wrongly included it. **My assumption was wrong; the app and the policy were not.** The failed run's merged-manifest permissions were: the 10 declared ones + `ACCESS_NETWORK_STATE` + `<package>.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (AndroidX Core).

**Fix.** `tools/check_merged_manifest.py` replaces the inline shell check: an **allow-list** (the app's own 10 + the two reviewed library permissions) plus an explicit forbidden list (INTERNET, AD_ID, BILLING, battery-optimization request) with reasons, plus targetSdk = 36. Anything unreviewed fails with "review it, then update the privacy policy, Data safety answers and this allow-list". Tested against the exact permission list from the failed run (passes) and 4 violations (INTERNET, AD_ID, an unreviewed CAMERA, wrong targetSdk: all blocked).

**Transparency:** the privacy policy permissions table gets a "Network state (read-only)" row; `DATA_SAFETY_AND_DECLARATIONS.md` documents the two library permissions.

**Hosting change found:** the user hosts the site on their own domain (https://grvthakur.bid/daily-divine/), not GitHub Pages. The live privacy page was fetched and verified (name/contact filled, accurate). **Bug:** `AppLinks.SITE_URL` still pointed at github.io, so Settings > Privacy/Terms would open a dead link; fixed (delivered as an in-place patch so the user's filled-in email is not overwritten). `pages.yml` is now manual-only (an automatic deploy would show a red X on every push); LISTING.md/RELEASE.md use the real URLs.

**Verification:** manifest checker tests; YAML validity; the readiness gate still passes on a configured copy with the new URL patched; `check_imports`/`check_symbols` (109 files). Not yet proven: bundletool validation and the version check (they run after this step).

### 2026-10-26 — Round A (safety audit fixes): alarm engine, re-arming, Clear all data

**Origin:** a full code audit of HEAD `fc0e1e0` (engine and logic layers read; Compose screen layouts only grepped). Findings were checked against the Android docs where possible. Round A fixes the crash and "alarm cannot be stopped / is not armed" class of bugs. Rounds B (ringing behaviour) and C (product/content) are still open.

| # | Problem (cause) | Fix | Confidence |
|---|---|---|---|
| 1 | **Clear all data likely crashed**: `appDatabase.clearAllTables()` ran on the main thread (`viewModelScope`); Room allows it only on a worker thread | `withContext(Dispatchers.IO)` around the blocking work; dialog now lists what is really deleted | High (documented Room behaviour), not run on a device |
| 2 | **Tapping the system next-alarm icon fired the alarm**: the `AlarmClockInfo` show-intent was the same broadcast PendingIntent that rings the alarm | show-intent is now an activity PendingIntent that opens the app | High |
| 3 | **Ring screen can be unavailable** (notifications muted on Android 13+, full-screen intent revoked on Android 14+) and the notification had no actions, so the alarm could not be stopped | new `AlarmNotifications` (Snooze + Dismiss actions); Alarm tab banners via `AlarmReadiness` for both cases; ringing channel is now `alarm_ring` and SILENT (the old `alarm_channel` had the default sound on top of the tone; it is deleted) | Reasoning + docs, needs device test |
| 5 | **Alarms not re-armed**: no re-arm on app start; no handling of time-zone change, clock change, or exact-alarm permission change | `RearmTriggers` + 3 new actions on `BootReceiver`; `MainViewModel` re-arms all enabled alarms at every start (idempotent) | High |
| 6 | **Second ring leaked a looping MediaPlayer** (reference overwritten) | `stopTickerAndTone()` before starting a new ring | High |
| 10 | **"Wake Up & Read" left a pending auto-snooze** (rang again 5 min later) | `AlarmScheduler.cancelSnooze()` called from `wakeUpAndRead()`; notification Dismiss does the same | High |
| 14 | **`startForegroundService` unguarded** in `AlarmReceiver` (Android 12+ can refuse it from the background) | try/catch, then a loud backup notification (`alarm_fallback`, alarm-stream sound); re-arm of tomorrow still runs | Medium |

Also: the snooze length now travels in the alarm Intent (`EXTRA_SNOOZE_MINUTES`) so the notification label and the auto-snooze placeholder use the alarm's real value.

**Tests added:** `RearmTriggersTest` (4 tests). The Android-framework parts (notifications, receivers, banners) cannot be unit-tested without a device.

**Verification run:** brace/paren balance (false alarm from my scanner on a `//` inside a URI string, re-checked and balanced), duplicate imports, XML + JSON parse, `check_imports` (113 files, 0 unresolved), `check_symbols` (0), `check_release_readiness` OK, no DAO change (no test fakes affected), no property declared below an `init` block. **None of this is a compile.**

**NOT verified (needs CI + device):**
1. CI compile (new classes, `Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT`, `canUseFullScreenIntent` at compileSdk 34).
2. Settings > Clear all data no longer crashes and returns to onboarding.
3. Alarm rings on time; Snooze and Dismiss in the notification work; no double sound at ring start.
4. Change the phone's time zone: the alarm time on the Alarm tab updates and the next ring is right.
5. Turn notifications off for the app: the banner shows. On Android 14+ turn "full-screen alerts" off: the second banner shows.
6. Tapping the alarm icon in the status bar opens the app and does NOT ring.

**Known gaps left on purpose:** the ring screen does not close itself when the alarm is dismissed from the notification (it stays visible but silent); `AlarmRingActivity` does not handle `onNewIntent` (singleInstance); notification permission is still requested only in onboarding, plus the banner. Round B covers vibration, volume, the 30-second ramp, and the up-to-4-hour ring window.

### 2026-10-26 — Round B (alarm ringing behaviour: volume, ramp, vibration, snooze length)

**Correction to my own audit:** finding #8 ("rings up to ~4 hours") is what PRD F004-R19 specifies (30-minute window, then 6 x 5-minute auto-snoozes), so the window, snooze gap and cycle count are UNCHANGED. What did conflict with the PRD was the volume: it crawled from 15 % to 100 % over 30 minutes, while R11 asks for a 30-second ramp.

| PRD | Before | Now |
|---|---|---|
| R10 volume control | `alarm.volume` stored, never used | per-alarm slider 10-100 %, applied to the player (never silent; 10 % floor). Saved when the finger lifts |
| R11 gradual option | 30-minute crawl, no toggle | toggle; ON = 15 % to chosen volume in 30 s, OFF = starts at chosen volume |
| R19 escalation | same crawl | after the first 30 s, an ignored alarm keeps rising from the chosen volume to 100 % across the 30-minute window (`AlarmVolumeCurve`, pure + tested). **Interpretation, my reconciliation of R11 and R19** |
| R12 snooze 5/10/15 | field only, no UI | 3 buttons per alarm; the ring screen says "Snooze - X min" (S08); notification action says the same |
| R13 vibration | no vibration code at all | repeating waveform (700 ms on / 500 ms off, alarm usage) while ringing, if the alarm has it on; cancelled on stop |
| (new) | snoozes lost the alarm's settings (service has no DB) | `RingSettings` travels in every Intent: alarm, snooze, auto-snooze, notification actions |
| (new) | no audio focus | requests transient focus so music/podcasts pause; abandoned on stop (failure never blocks ringing) |
| (new) | alarm stream at 0 rings silently | Alarm tab banner (with a button to sound settings) when the phone's alarm volume is 0 |

**No schema change:** all alarm fields already existed (Room stays at v2, no migration, no DAO change, so no test fakes affected).

**Tests added:** `AlarmVolumeCurveTest` (8). The curve maths was also checked numerically outside Kotlin; the expectations match.

**Verification run:** balance/duplicate imports/XML, `check_imports` (116 files, 0), `check_symbols` (0), `check_release_readiness` OK. **None of this is a compile.**

**NOT verified (needs CI + device):**
1. CI compile (`VibratorManager`, `AudioFocusRequest`, `Slider`, `mutableFloatStateOf`).
2. Ring a test alarm: it starts quiet and reaches your volume in about 30 s with Gradual on; at the chosen volume straight away with it off.
3. Vibration starts and stops with the alarm (also after Snooze / Dismiss / Wake Up).
4. Change snooze to 5 or 15 min: the ring-screen button label and the actual snooze delay follow it.
5. Start music, then ring the alarm: music pauses.
6. Turn the phone's alarm volume to 0: the banner appears on the Alarm tab.

**Still open from the audit:** R20 swipe-to-dismiss; R06 Do Not Disturb (alarms use the alarm usage, which DND allows by default, not tested); the ring screen does not close itself when dismissed from the notification; `AlarmRingActivity.onNewIntent`; religion-specific tones. Round C (content, empty traditions, milestones, daily-verse index) is next.

### 2026-10-28 — Round C (product logic: empty traditions, milestones, daily-verse index) + UI audit

**Round C fixes**

| # | Problem | Fix | Confidence |
|---|---|---|---|
| 4 | Sikhism, Judaism and Spiritual were selectable but have no verses: an install that picked them got an empty app (no verse, no streak, no notification) | `ReligionMeta.hasContent`; onboarding cards for them are disabled with a "Coming soon" label and a note; `selectReligion` and Settings `changeReligion` ignore them; Settings rows disabled; Home empty state is now a card with a "Choose another tradition" button (opens Settings) | Certain (logic), UI untested |
| 11 | After a broken streak, 7/14/30-day milestones were never celebrated again until the old record was beaten (`lastMilestoneDays` never reset) | `MilestoneRules.decide` (pure): a streak shorter than the stored value resets it | Certain, unit-tested (6) |
| 12a | Daily-verse index used `%`, which goes negative if the clock is before the install date, giving dayNumber <= 0 and an empty Home | `DailyVerseSelector.dayNumber` with `floorMod` | Certain, unit-tested (4) |

`ReligionsContentTest` (4 tests) checks ids are unique, every declared content file exists, and at least
one tradition has content.

**Not done on purpose (item 12b):** the verse sequence still depends on the verse count, so adding verses
in an update reshuffles the sequence. Fixing it properly needs a design choice (pin per-day verses in the
journal, or an anchor per religion). **No new content was added**: Judaism needs `storage.googleapis.com`
on the sandbox allow-list, Sikhism needs a licensing decision, and passage selections need review by
members of each tradition (see section 10B of the handoff).

**Verification run:** balance/duplicate imports/XML, `check_imports` (121 files, 0), `check_symbols` (0),
`check_release_readiness` OK. **None of this is a compile.** (A scripted step hung once on a stray
`cat >` with no input; state was re-verified marker by marker before re-running.)

**NOT verified (device + CI):** CI compile; onboarding shows the three cards disabled and Continue stays
disabled until a tradition with verses is chosen; Settings picker rows are disabled; for a legacy install
already on an empty tradition, Home shows the new card and its button opens Settings.

**UI audit:** see `UI_AUDIT_AND_REVAMP_PLAN.md` (static review, no device). Headlines: the ring screen does
not scroll (can clip on small phones, large fonts, landscape); dark mode flashes white at launch (white
splash, no `values-night`); there is no adaptive layout for tablets/foldables/landscape; no string
resources (about 99 literals); no `@Preview`s or screenshot tests; the Alarm rows became very tall after
Round B; the time picker dialog is not scroll-safe and ignores the 24-hour setting.

### 2026-10-28 — Round D (responsive UI, Phase 1 of the revamp plan)

**Origin:** the user reported the screens are "not properly responsive". This round fixes the layout problems found by the static audit (`UI_AUDIT_AND_REVAMP_PLAN.md`). **No device or screenshot was available, so none of it has been seen rendering.**

| Area | Problem | Fix |
|---|---|---|
| App frame (every screen) | Content stretched edge to edge on wide windows; a full-width bottom bar on tablets/landscape | `NavGraph`: from 600 dp window width a `NavigationRail` replaces the bottom bar (more height in landscape); screens capped at 640 dp and centred (`MAX_CONTENT_WIDTH`). Phones under 600 dp are unchanged |
| Ring screen | One centred, non-scrolling column: buttons could fall off-screen on small phones, large fonts, landscape | `BoxWithConstraints` layout: clock + verse scroll, the two buttons are pinned; landscape puts the buttons beside the text; clock font scaling capped at 1.3x for the clock only, 52 sp on windows under 360 dp wide |
| Dark mode | White splash and white window behind the app (no `values-night`) | `values-night/themes.xml`: dark window theme and dark splash background |
| Time picker | Dial (about 256 dp) does not fit short windows; always 12-hour | switches to keyboard entry (`TimeInput`) under 480 dp window height; body scrolls; follows the phone's 12/24-hour setting |
| Alarm day circles | seven fixed 40 dp circles in one row overflowed 320 dp-wide phones; 40 dp tap targets | seven equal-width cells, each at least 48 dp tall, `Checkbox` semantics |
| Alarm rows | very tall since Round B | sound settings (volume, gradual, vibrate, snooze) collapsed behind a "Sound & feel" button, state kept across rotation |
| Dialog bodies, wallpaper preview | fixed 380-420 dp heights | heights are a share of the window (`dialogMaxHeight`, `previewMaxHeight`) |

New shared helper file `ui/components/AdaptiveLayout.kt`.

**Verification run:** balance/duplicate imports/XML, `check_imports` (122 files, 0), `check_symbols` (0), `check_release_readiness` OK. **None of this is a compile.**

**NOT verified (needs CI + device):** CI compile (`BoxWithConstraints`, `TimeInput`, `NavigationRail`, `Density(...)`); then on devices: (1) ring screen at font scale 2.0, on a small phone, and in landscape: both buttons reachable; (2) rotate a phone to landscape: rail appears, bottom bar disappears, nothing clipped; (3) a tablet/foldable: content centred, not stretched; (4) dark mode cold start: no white flash; (5) a 320 dp-wide phone (or display size "largest"): day circles fit; (6) time picker in landscape.

**Still open (Phase 0 and 2 of the plan):** no `@Preview`s or screenshot tests yet (needs new Gradle dependencies, so it is its own CI round); strings are still hard-coded; Home/Library/Settings/Wallpaper/Badges have only the width cap, not redesigned layouts; error states; delete-undo; RTL review.

### 2026-10-28 — Round E (automated responsive-layout tests)

**Why:** Round D fixed layouts that nobody (neither the assistant nor CI) could see. This round adds a way to check them automatically, on the JVM, without an emulator or Android Studio.

**What:** `ResponsiveLayoutTest` (9 tests, Compose UI test + Robolectric 4.11.1). It renders the alarm ring screen (320x568 at font 1.0 and 2.0, 360x640 at 1.3, landscape 800x360 at 1.0 and 2.0, tablet), the Welcome screen and the religion picker (320x568 at font 2.0, landscape) and asserts the primary controls (clock, Wake Up & Read, Snooze, Begin, Continue) are displayed, i.e. inside the window and not clipped.

**Safety design:** the tests carry the JUnit category `UiLayoutTests`; `tasks.withType<Test>` in `app/build.gradle.kts` excludes that category unless `-PuiTests` is passed. So the existing `Run unit tests` step and the release gate are unchanged. A new CI step "UI layout tests" in `build.yml` runs them with `continue-on-error: true` (non-blocking while the setup is new). `AlarmRingScreen` became `internal` for this. New Gradle pieces: `testOptions.unitTests.isIncludeAndroidResources`, `testImplementation` ui-test-junit4 + Robolectric 4.11.1 + BOM platform, `debugImplementation` ui-test-manifest (debug only, not in the release manifest).

**How to read the result:** Actions > Android CI > step "UI layout tests". A red step with green job = at least one test failed (a failed assertion is a real layout finding, e.g. a button clipped at that size; the unit-test-results artifact names the test). A failure before any test runs (resolution/compile) is a setup problem, not a layout problem. Once stable, remove `continue-on-error`.

**NOT verified:** everything: dependency resolution, Robolectric on targetSdk 36 (tests pin `@Config(sdk = [34])`), the test clock handling of the infinite pulse animation (`mainClock.autoAdvance = false`), and `assertIsDisplayed` semantics for scrolled content. The first CI run may need a fix round.

**Verification run:** balance/duplicate imports, `check_imports`, `check_symbols`, `check_release_readiness`, YAML of `build.yml`. **None of this is a compile.**

### 2026-10-28 — Round F (fixes from the user's phone screenshots: Redmi Note 15 SE)

**Evidence:** 3 screenshots (Home, Alarm, Settings). The user said the UI revamp "didn't happen properly"; correct: Round D was responsive plumbing only, and Phase 2 (screen redesigns) had not started. The screenshots also showed a real bug.

| # | Finding on the device | Cause | Fix |
|---|---|---|---|
| 1 | **A grey "DailyDivine" ActionBar on every screen** (pushed all content down, clashed with the theme colours) | `MainActivity.onCreate` called `enableEdgeToEdge()` BEFORE `installSplashScreen()`. `enableEdgeToEdge()` builds the window decor, so it was built under the splash theme and an ActionBar was baked in; the later switch to the real theme could not remove it. Present since the release-pipeline commit (`ab256c1`), not from Rounds A to E | `installSplashScreen()` is now the first call; the splash themes (light and night) also set `windowActionBar=false` and `windowNoTitle=true` as a second guard. `WindowSetupTest` fails if the order or the theme flags regress |
| 2 | Navigation pill was Material lavender on a peach page | `secondaryContainer` was never set | set from the religion palette (light and dark) |
| 3 | Alarm tab: a stack of 2 to 5 banners ate half the screen; buttons misaligned; empty message left-aligned in large type | separate cards, default 12 dp button padding | one "reliability" panel (1 problem = full card; several = a summary with Fix/Hide); aligned buttons; centred empty state with icon |
| 4 | Home verse: 10-line poem wrapped at 20 sp, card filled the screen; "memory--all betrayed--" shown with raw double hyphens | one fixed size; Gutenberg dashes | `VerseDisplayRules`: 24/21/18 sp by length; "--" shown as an em dash (display only, data untouched) |
| 5 | Settings: Language showed "en"; notification card button misaligned | raw code; default padding | "English"; aligned |

Tests added: `WindowSetupTest` (3), `VerseDisplayRulesTest` (4). The new guard logic was also run in Python against the real files (order and theme flags pass).

**Verification run:** balance/duplicate imports/XML, `check_imports` (127 files, 0), `check_symbols` (0), `check_release_readiness` OK. **None of this is a compile.**

**NOT verified (device):** the ActionBar is gone on Redmi/HyperOS (the strongest cause I could find, but I cannot see the device); status bar icons readable; content starts below the status bar (Scaffold insets) with no overlap; nav pill colour; Alarm panel collapse; verse sizes.

**Still open:** Phase 2 redesigns (Home hierarchy, Library, Settings grouping, onboarding), string extraction, pixel screenshot tests.

### 2026-10-29 — Round G (visual consistency pass from the second set of phone screenshots)

**Evidence:** 7 screenshots from a Redmi Note 15 SE after Round F (CI build green). Round F worked: the ActionBar is gone, status bar sits on the page colour, nav pill is themed, Alarm warnings are one panel, Language reads "English". What the screenshots still showed:

| # | Seen on the phone | Cause | Fix |
|---|---|---|---|
| 1 | Alarm tab: large empty gap above the panel and above the + button | nested `Scaffold` applied the system-bar insets a second time | inner Scaffold uses `WindowInsets(0)` |
| 2 | Alarm tab had no title; every other tab did | none was added | `ScreenHeader("Alarms", ...)`, new shared component `ui/components/ScreenHeader.kt` with `ScreenHorizontalPadding = 20 dp` |
| 3 | Alarm card: Tone / Sound & feel / Change time indented from the "7:00 AM" text; "Read verse aloud" subtitle touching the divider | default 12 dp TextButton padding | button padding aligned to 0, row padding added, chevron on "Sound & feel" |
| 4 | Margins differed per tab (16, 20, 24 dp); Settings headings sat 16 dp left of the rows' text | per-screen paddings, `ListItem` internal 16 dp | one 20 dp margin: Alarm list and panel, Settings root 4 dp + 16 dp on headings/cards/Clear button, Settings title now the same headline style as Library |
| 5 | Library tabs: selected and unselected the same colour | default colours | unselected tabs use `onSurfaceVariant` |
| 6 | Home verse: straight `"` inside the curly outer quotes | display used raw quotes | `VerseDisplayRules.normalize`: inner quotes become curly single quotes, apostrophes curly (display only); 3 new unit tests (7 total in that file) |
| 7 | Alarm warning panel "Fix" looked like plain text; last alarm could sit under the + button | text button; 16 dp list padding | tonal "Review" button; 96 dp bottom list padding |

**Verification run:** quote logic mirrored in Python against the test expectations; balance/duplicate imports/XML; `check_imports` (128 files, 0), `check_symbols` (0), `check_release_readiness` OK. **None of this is a compile.**

**NOT verified (device):** the Alarm tab gap is gone and the + button sits normally; Settings text and headings line up; tab colours; verse quotes; alarm card spacing.

**Observed but NOT changed (need a decision):** Library category cards are plain rows (no counts or icons), and the last card looked clipped at its bottom edge in the screenshot; Home is one long scroll of three equal white cards; the emoji mood row has no visible labels; Settings is a long flat list. These belong to the Phase 2 redesign.

### 2026-10-31 — Round H (Home redesign, Phase 2 step 1: refine, not replace)

**Direction assumed (the user did not choose):** keep the warm card look, improve hierarchy. Home was one long scroll of three equal white cards with icon-only actions.

| Change | Why |
|---|---|
| Header: one quiet line "Hinduism · Day 4 of your journey" (was two stacked lines) | less vertical space, clearer |
| Streak is now a compact tappable chip under the greeting ("3-day streak / Next: Week Warrior in 4 days"), the bottom streak card is removed | the card sat below the fold; the chip still opens Streak & Badges |
| Verse card: faint tint of the tradition colour, so today's verse leads | all three cards looked equal |
| Verse actions: Listen / Copy / Save / Share with visible labels, spread evenly, 56 dp tall (Stop / Saved when active) | icon-only buttons bunched on the left; TalkBack had only icons |
| Reflection: mood row spread across the card, the chosen mood named in words ("Feeling Grateful") | selection was only a tint behind an emoji |

New: `util/StreakCopy.kt` (+ `StreakCopyTest`, 3 tests) for the singular/plural wording.

**Verification run:** balance/duplicate imports; `check_imports`, `check_symbols`, `check_release_readiness`. **None of this is a compile.**

**NOT verified (device):** the chip, tinted card and labelled actions render as intended; nothing clips at large font (the ResponsiveLayoutTest does not cover Home yet); dark mode contrast of the tinted card.

**Next in Phase 2:** Library (category cards), Settings grouping, onboarding polish.

### 2026-10-31 — Round I (Library and Settings, Phase 2 steps 2 and 3)

**Library** (from the phone screenshot: four plain rows, no counts, last card looked cut off)

| Change | Why |
|---|---|
| Category cards: round badge with the category's initial, the name, "N verses", chevron | plain text rows told you nothing about what was inside |
| `contentPadding(bottom = 16.dp)` on all three lists | the list's bounds ended exactly at the last card, clipping its shadow and corners (the "cut off" look) |
| Search: leading search icon, rounded field, a Close icon button instead of a text "Clear" | clearer, a proper touch target |
| Empty states (no matches, no saved verses, empty history) now have an icon and softer text | were a bare line of text |
| Verse text in lists and dialogs passes through `VerseDisplayRules.normalize` (real dashes, curly quotes) | same typography as Home |

**Settings** (long flat list of rows on the page background)

| Change | Why |
|---|---|
| Each section (Religion/Language, Personalise, Notifications, Voice, About) is one rounded card with thin dividers, headings above | scannable groups instead of one long list |
| `SettingsRow` wrapper (a `ListItem` with a transparent container) and `SettingsGroup`/`GroupDivider` | rows must not paint the page colour inside a white card |

New: `util/LibraryCopy.kt` (verse-count wording, category initial) + `LibraryCopyTest` (3 tests).

**Verification run:** balance/duplicate imports; the initial() logic mirrored in Python against the tests; `check_imports` (132 files, 0), `check_symbols` (0), `check_release_readiness` OK. **None of this is a compile.**

**NOT verified (device):** cards and groups render as intended in light and dark mode; the Library last card is no longer clipped; Settings rows keep their click/toggle behaviour inside the cards; nothing clips at large font.

**Remaining Phase 2:** onboarding polish; History tab calendar strip (optional); string extraction; screenshot tests; Wallpaper and Badges screens use the old card style.

### 2026-10-31 — Round J (onboarding polish)

Read all five onboarding screens (not yet seen on a device). The structure was already good (step indicator, hero medal, feature rows, scrolling content with pinned buttons). Real problems found:

| # | Problem | Fix |
|---|---|---|
| 1 | **Language step let people pick Hindi, Tamil, Arabic, etc., then silently showed English** (only English content exists) | `LanguageSupport` (pure, tested): only available languages are selectable; the others are disabled and labelled "Coming soon"; `selectLanguage` ignores them. Note on the screen reworded |
| 2 | Notification permission step did not say it also affects the alarm (denying it can stop the alarm screen from opening, found in Round A) | 4th feature row: "Your alarm screen: needed so the alarm can open and be snoozed or dismissed when you wake" |
| 3 | Welcome screen did not state the privacy promise | 4th row: "Private by design: no account, no ads, and your journal never leaves your phone" (true: no INTERNET permission, no analytics, no ads, backups off; keep it true, see handoff section 9) |
| 4 | Alarm step's exact-alarm banner: 12 sp text, misaligned button | 14 sp text, aligned button, 16 dp padding |
| 5 | Onboarding margin 24 dp vs 20 dp on the tabs | `ScreenHorizontalPadding` (20 dp) |

Tests added: `LanguageSupportTest` (3). `ResponsiveLayoutTest` (non-blocking CI step) now also covers the Language, Alarm setup and Notification steps at 320x568 and font 2.0 (12 tests in total).

**Verification run:** balance/duplicate imports; every tradition lists English (so the Language step can always be finished); `check_imports` (134 files, 0), `check_symbols` (0), `check_release_readiness` OK. **None of this is a compile.**

**NOT verified (device):** the disabled language rows look right and Continue works with English; the extra feature rows do not push the pinned buttons off screen (they scroll); the permission step still requests the notification permission.

**Remaining Phase 2:** Wallpaper and Badges screens (old card style); History tab polish; string extraction; pixel screenshot tests.

### 2026-11-04 — Round K (Wallpaper, Badges and chip rows)

Read both screens (not yet seen on a device). Real problems found:

| # | Problem | Fix |
|---|---|---|
| 1 | Wallpaper: the four "Apply to" chips, the "Background" chips, the photo buttons and the three "Verse position" chips each sat in a plain `Row`, which does not wrap: at a large system font or a 320 dp-wide phone they overflow off the screen edge | `FlowRow` (wraps to a second line) for all four rows, plus the Reading speed chips in Settings |
| 2 | Wallpaper: "Update time" row text sat at 36 dp while everything else is at 20 dp; "Last check / Last updated" lines had a stray 16 dp indent | the row is now in a card (like the Settings groups); the lines align with the rest |
| 3 | Wallpaper: battery banner had 12 sp text and a misaligned button (same issue fixed on the Alarm tab in Round F) | readable text, aligned button |
| 4 | Badges: stat tiles and badge tiles had different heights when a label wrapped (large fonts, "Total days") | `IntrinsicSize.Max` rows with `fillMaxHeight` tiles: equal heights |

`@OptIn(ExperimentalLayoutApi::class)` added on `WallpaperScreen` and `SettingsScreen` (FlowRow is experimental in this BOM). No unit tests: UI-only; these two screens use `hiltViewModel()`, so the JVM layout tests cannot render them without Hilt test setup (not built).

**Verification run:** balance/duplicate imports, `check_imports` (134 files, 0), `check_symbols` (0), `check_release_readiness` OK. **None of this is a compile.**

**NOT verified (device):** chips wrap at the largest font; the Update time card and last-check lines look aligned; badge tiles are equal height; wallpaper still applies as before.

**Remaining:** History tab polish; string extraction (about 99 literals, blocks translations); pixel screenshot tests; Hilt-enabled layout tests for the screens that use a ViewModel.

### 2026-11-04 — Round L (UI text moved to strings.xml, step 1 of localisation)

**What:** a script (`/tmp/extract_strings.py` during the session; the logic is in this entry) converted every plain `Text("literal")` call under `ui/` to `Text(stringResource(R.string.key))` and wrote the strings to `res/values/strings.xml`: **102 call sites, 89 distinct strings, 15 files**. Keys are slugs of the text (`begin_your_journey`), identical texts share one key, literals are decoded from Kotlin escapes (`\u2014` becomes the real character) and XML-escaped (apostrophes, quotes, `&`, `<`).

**Deliberately NOT converted (still hard-coded):**
- 17 strings with interpolation (`"Tone: ${...}"`, `"$minutes min"`, verse quotes, `"Last check: $line"`): they need parameterised resources (`%1$s`, plurals) and a human decision on wording;
- `contentDescription` strings, strings passed as plain arguments (`ScreenHeader("Alarms", ...)`, `AlarmWarning(...)`, `EmptyNote(...)`, dialog button labels passed outside `Text(`), notification texts, Toasts, and everything outside `ui/`.
So the app is NOT yet translatable end to end; this is the first step.

**Guard:** `StringResourcesTest` (4 tests): no duplicate keys; every `R.string.x` used in code exists; no unescaped apostrophe or quote; no bare `%`. The same checks were run in Python against the real files (90 keys, 89 used, 0 missing, 0 unused, 0 escape problems).

**Verification run:** balance/duplicate imports, `check_imports` (135 files; note: it cannot see the generated `R` class, which comes from namespace `com.dailydivine.app`), `check_symbols` (0), `check_release_readiness` OK. **None of this is a compile.** A missing `R` import or a non-composable context would show as a CI compile error.

**NOT verified:** CI compile; that screens look identical (the text is unchanged, so they should); the Round E layout tests still match text such as "Wake Up & Read" because the resource values are the same strings.

**Known wart:** key names come from the English text, so if the copy changes the key is stale (harmless; rename keys when a translator needs stable names).

**Next for localisation:** parameterised strings and plurals; contentDescriptions; notification texts; then a first `values-hi/strings.xml` once Hindi content exists.

### 2026-11-04 — Round M (medium items left from the original audit)

| # | Problem (audit) | Fix |
|---|---|---|
| 1 | **Speech kept playing after leaving the app** (TTS was never stopped on ON_STOP) | `HomeViewModel.stopSpeaking()` called from the lifecycle observer on `ON_STOP` |
| 2 | **Share image text could be unreadable**: white text on the raw tradition gradient, no contrast check (the wallpaper and ring screen already had one) | both gradient colours go through `darkenUntilContrast(..., white)` (4.5:1) |
| 3 | **Share images piled up in the cache forever** (a new 1080x1080 PNG per share, never deleted) | `ShareCachePolicy` (pure, tested): our own `verse_share_*` files older than 1 hour are deleted before a new one is written; the last hour is kept because the receiving app may still be reading it |
| 4 | **Generic system icons on every notification** (`ic_dialog_info`, `ic_popup_reminder`, `ic_lock_idle_alarm`) | one custom monochrome vector `ic_stat_dailydivine` (a sunrise: half sun, horizon, three rays) for the alarm, daily verse, streak reminder and milestone notifications |

Tests added: `ShareCachePolicyTest` (3).

**Verification run:** balance/duplicate imports/XML (the new vector parses), `check_imports` (137 files, 0), `check_symbols` (0), `check_release_readiness` OK. **None of this is a compile.**

**NOT verified (device):** the sunrise icon looks right in the status bar and shade at small size (I drew it by hand from path data and could not render it; if it looks off, send a screenshot); speech stops when you press Home during playback; a shared image is readable for every tradition's colours; old share images disappear from the cache.

**Assessed and deliberately NOT done:** the daily-verse sequence still shifts once when the verse count grows after the first cycle. With a single fixed install date the index is `day mod total`, so after a content update an existing user can see one repeated or skipped verse. Severity is low before launch; the proper fix (anchor per religion, or pin each day's verse) changes behaviour and needs a decision. **Still open:** story share format (1080x1920), History tab, parameterised strings, screenshot tests.

### 2026-11-05 — Round N (CI hotfix for Round L) + a partial compile check for the sandbox

**CI failure (user pasted the log):** `./gradlew testDebugUnitTest` stopped in `:app:mergeDebugResources`: `strings.xml: Error: continue is not a valid resource name (reserved Java keyword)`.

**Cause (mine):** the Round L extraction script generated each key from the English text; the button "Continue" became the key `continue`. aapt rejects Java keywords (and in Kotlin `R.string.continue` would need backticks anyway). My Round L validation checked escaping, duplicates, missing and unused keys, but not reserved words.

**Fix:** the key is now `action_continue` (strings.xml and the two uses in `ReligionSelectScreen` and `LanguageSelectScreen`). All 90 keys were checked against the Java and Kotlin keyword lists: `continue` was the only clash. `StringResourcesTest` gained `keysAreValidAndNotReservedWords` (valid identifier and not a reserved word), so this cannot recur unnoticed.

**New capability, `tools/kotlinc_syntax_check.py`:** github.com is on the sandbox allow-list, so the Kotlin 1.9.22 compiler can be downloaded from its GitHub release (the handoff said "no kotlinc"; that was only true for the Android SDK and Compose libraries, which are NOT available). The tool compiles every source file without the Android/Compose classpath and reports (a) syntax errors and (b) unresolved references to names declared in this project. Run on the current tree: **0 syntax errors in all 137 files** and no real project-level error among the 56 "project name unresolved" reports (they are all explained by missing libraries: `Settings`, extension functions on `RowScope`, and so on). It cannot check Compose/Android API usage, which only the CI build can.

**What is still unknown:** this was the FIRST error CI reached. Rounds G to M were never compiled by CI as far as the logs show (the last confirmed green build was after Round F), so further compile errors in those rounds are possible. If the build fails again, paste the failing step.

**Mistake log addition:** generated identifiers (resource keys) must be checked against reserved words; validate by running the real aapt rules, not only my own list of problems.

### 2026-11-05 — Round O (share as Story, PRD F008-R06)

CI was green for Round N (user confirmed), so Rounds G to N all compile.

**What:** tapping Share on Home now asks "Share as: Square post / Story". Story is a 1080x1920 image (the PRD's second format, which had been marked a follow-up since the first share pass).

| Piece | Detail |
|---|---|
| `util/ShareFormat` (pure, enum) | `SQUARE` (1080x1080) and `STORY` (1080x1920) with their font size, tallest allowed verse block, watermark position and top safe margin. `blockTop` / `blockBottom` compute where the centred verse block lands |
| Story safe area | Instagram and WhatsApp cover roughly the top and bottom 340 px with their own UI, so the story keeps text between y=340 and y=1560 (watermark at 1560); verse text starts larger (64 px) and shrinks to fit as before |
| `ShareImageGenerator.generate(..., format)` | the hard-coded 1080 square is replaced by the format's width and height; the verse now also goes through `VerseDisplayRules.normalize` (real dashes, curly quotes), like Home |
| Home | `ShareFormatDialog` (two rows with a hint each, Cancel); strings `share_as`, `share_square`, `share_square_hint`, `share_story`, `share_story_hint` in strings.xml |

Tests added: `ShareFormatTest` (6): dimensions; the longest verse never reaches the watermark; never starts above the safe area; story watermark above the bottom 340 px; a short verse is centred. The same invariants were recomputed in Python (square: block 176 to 916, watermark 1016; story: 436 to 1496, watermark 1560).

**Verification run:** balance/duplicate imports, strings.xml parses (no duplicate keys), `check_imports` (139 files, 0), `check_symbols` (0), `check_release_readiness` OK, `tools/kotlinc_syntax_check.py` (0 syntax errors). **None of this is a full compile.**

**NOT verified (device):** the chooser dialog; the story image looks balanced and is not covered by Instagram/WhatsApp UI; both formats open in the system share sheet; very long verses (the 10-line Gita passages) fit the story height.

**Still open:** History tab polish; parameterised strings; screenshot tests; Hilt-enabled layout tests; verse-sequence decision; Judaism/Sikhism/Spiritual content.

### 2026-11-05 — Round P (edit past journal entries, roadmap item)

**What:** in Library > History, tapping a day opens its detail dialog; it now has an **Edit** button. Editing shows a text field and the five mood choices (the same emojis as Home; tapping the selected mood clears it); **Save** writes the change, **Cancel** discards it. Before this, only today's reflection could be written (on Home).

| Piece | Detail |
|---|---|
| `LibraryViewModel.saveHistoryEntry(item, text, mood)` | calls the existing `JournalRepository.save(date, text, mood)` (blank text clears the reflection; a date with no entry is a no-op) and refreshes the open dialog; the History list updates itself from the database flow. `journalRepository` became a `private val` (it was only a constructor parameter) |
| `LibraryScreen` | edit state per entry in the dialog; new private `MoodPicker` (radio semantics, spoken labels) |
| strings | `edit_entry`, `save_entry`, `history_reflection_hint` ("What did this verse mean to you?", not "today") |

No DAO or schema change (so no test fakes affected); the save logic is already covered by `JournalRepositoryTest`.

**Verification run:** balance/duplicate imports, strings.xml valid and no duplicate keys, `check_imports` (139 files, 0), `check_symbols` (0), `check_release_readiness` OK, `tools/kotlinc_syntax_check.py` (0 syntax errors). **None of this is a full compile.**

**NOT verified (device):** the dialog fits with the keyboard open and at large font; saving updates both the dialog and the History row; clearing text and mood leaves "No reflection". **Known edge:** editing today's entry here while Home's autosave is also active could overwrite one with the other; low risk, last write wins.

**Still open:** History list grouped by month (not built); parameterised strings; screenshot tests; Hilt-enabled layout tests; verse-sequence decision; Judaism/Sikhism/Spiritual content; more verses per tradition.

### 2026-11-10 — Round Q (Christianity 79 -> 357 passages, redone after the sandbox wipe)

**Why:** 79 passages repeat after about 11 weeks.

| Piece | Detail |
|---|---|
| `tools/build_christianity_en.py` | old list kept as frozen `R_V1`; new `V2_TEXT` (278 references: Psalms 106 total, Proverbs 62, Gospels 61, Letters/Prophets/Law 128); v2 ordered by spreading each category evenly; JSON `version` 2; aborts on a missing chapter/verse, any duplicate or overlapping passage, unexpected ALL-CAPS words (only LORD, GOD, JEHOVAH allowed), double spaces, text over 450 chars, or if the first 79 verses differ from the shipped file |
| source quirks | Psalm 92:1 and Proverbs 22:1 are printed in capitals by the dataset: exact asserted `CASE_FIXES` |
| `christianity_en.json` | 357 passages, ids 2001-2357, dayNumbers 1..357, longest 409 chars; first 79 byte-identical to v1 |
| `CategoryDao.insertAll` | `IGNORE` -> `REPLACE` (annotation only, no foreign keys, so test fakes unaffected) so `verseCount` refreshes on existing installs; `ContentMigrationManager` already inserts only missing verse ids and refreshes categories when the version rises |
| `ContentIntegrityTest` (new) | all content files: unique ids, dayNumbers 1..N, no empty text/source, known categories, verseCount matches; SHA-256 freeze of the first 79 Christianity verses (`4ee2f245...eb95`, recomputed from the repo file) |
| `licenses/CONTENT_SOURCES.md` | passage count, version, quirks, review note |

**Side effect (known):** the daily verse is `day mod total`, so growing the file shifts the sequence once for users past their first cycle.

**NOT verified:** none of this is a compile; CI has not run. Passage selection is editorial and needs review by someone from the tradition. Texts are pulled by reference from the dataset, not typed. Not checked on a device.

### 2026-11-10 — Round R (Bhagavad Gita verses in Sanskrit with English; Hindi reviewed)

**Why:** Hinduism had 46 passages; the user asked for Gita verses in sequence from free sources, with no server, and agreed to review Hindi translations written by me.

| Piece | Detail |
|---|---|
| Sources | Sanskrit text only from github.com/gita/gita `data/verse.json` (Unlicense). The other Gita datasets found (e.g. vedicscriptures, GPL-3.0) bundle modern translators (Ramsukhdas, Sivananda, Tejomayananda...), so none of their translations were used |
| `tools/gita/gita_pilot.json` | 50 verses: cleaned Sanskrit, Hindi and English meanings written from the Sanskrit; the user reviewed the Markdown review file and replied that it is correct |
| `tools/build_hinduism_gita.py` | rebuilds `hinduism_en.json` from the 46 Arnold passages plus 49 verses (3.35 excluded: "dharma" = own duty, misreadable as "stay in your own religion"), version 3, ids 1147-1195, dayNumbers 47-95, spread across the four existing categories; idempotent |
| `HomeScreen` | `DailyVerseCard` shows `originalText` (Sanskrit) above the English when a verse has one |
| Not shown yet | Hindi (needs a Hindi UI / localisation), Sanskrit in Library, share image, wallpaper and notification (English only there) |

**Content notes:** flagged verses 5.18 (names a caste group), 18.66 and 4.18 (contested wording), 2.38 and 8.7 (war context) were kept as reviewed; revisit if a reviewer objects. 12.13 and 12.18 end with "..." because the sentence continues.

**Known side effect:** daily verse is `day mod total`, so the Hinduism sequence shifts once for users past their first cycle.

**NOT verified:** none of this is a compile or a device run. Devanagari rendering and line wrapping on the Home card have not been seen; the Sanskrit and Hindi are an AI translation reviewed by one person, so a Sanskrit/Hindi scholar should check before release. The Sanskrit text itself is not proofread against a printed edition.

### 2026-11-10 — Round S (daily wallpaper reliability, first step)

**Decision:** the user chose to focus on making the daily wallpaper reliable before anything else, and to consider paid plans only after real users exist. Honest assessment given: the feature is not unique (other apps do it), it is the least reliable part of the app, and it was never confirmed on a device.

**Code review findings (wallpaper path):** the wallpaper was applied only by (1) the daily `setAndAllowWhileIdle` alarm (inexact, can be delayed), (2) a WorkManager backup (also delayed by Doze) and (3) when the user opens the app. The user's own morning alarm (the one trigger Doze does not delay) never refreshed it.

| Change | Detail |
|---|---|
| `AlarmService.refreshWallpaperForToday()` | when an alarm rings, call `WallpaperUpdater.updateIfNeeded(Trigger.MORNING_ALARM)`; a cheap no-op if already applied or the feature is off; errors are logged and never affect the alarm |
| `WallpaperUpdater.Trigger.MORNING_ALARM` | new trigger, recorded like the other background triggers |
| `describeLastCheck` | shows "your morning alarm" on the Wallpaper screen diagnostics |
| test | `WallpaperLastCheckTest` covers the new label |

**Deliberately NOT done:** switching the daily wallpaper job to exact alarms. The app declares USE_EXACT_ALARM for the alarm feature; using exact alarms for the wallpaper is not core alarm functionality and risks a Play policy problem.

**Known remaining weak points (not fixed):** Xiaomi/HyperOS and other theme engines can override or block wallpaper changes and kill background work; no retry after a FAILED attempt; the app replaces the user's wallpaper and cannot restore the old one; the whole wallpaper path has never been confirmed on a device.

**NOT verified:** none of this is a compile or a device run. Whether the alarm trigger actually updates the wallpaper on the Redmi is unknown.

### 2026-11-10 — Round T (wallpaper: reset to default; debug buttons checked)

**Checked, no change needed:** both debug-only buttons ("Ring a test alarm" in the Alarm tab, "Send test notifications now" in Settings) are already gated on `FLAG_DEBUGGABLE`, so release builds do not show them.

**Why this change:** turning the daily wallpaper off left the last verse on the phone forever, and the screen said so in small print. That hurts trust, and trust is the app's selling point.

| Change | Detail |
|---|---|
| `WallpaperUpdater.restoreSystemDefault(target)` | `WallpaperManager.clear(flags)` for the home and/or lock screen the app had replaced, under the same mutex; returns false if the phone refuses |
| `WallpaperViewModel.turnOffAndRestoreDefault()` | resets the wallpaper, sets the target to Off, resets `wallpaperLastEpochDay` to 0 so turning it on again applies today's wallpaper, then shows a message |
| `WallpaperScreen` | new "Turn off and reset to default wallpaper" button under "Update wallpaper now" (shown while the feature is on); "Good to know" text updated |
| `strings.xml` | key `turn_off_and_reset_to_default_wallpaper` (checked against reserved words by `StringResourcesTest`) |

**Limits (said honestly in the app):** it cannot bring back the user's exact previous picture; reading it needs a storage permission the app does not hold and would not ask for.

**NOT verified:** none of this is a compile or device run. `clear()` behaviour differs between phones (some theme engines ignore it); not tried on the Redmi. No unit test: the logic is one platform call.

### 2026-11-11 — Round U (verse language in Settings: Hindi for Hinduism)

**Why:** the user noticed Settings had no way to change the language, although Hinduism now has Sanskrit (shown above the English) and reviewed Hindi meanings.

**How the app handles language (found in the code):** the database holds ONE language per religion; queries do not filter by language; `LanguageSupport` allowed English only; one content version per religion. A second full language in the database would have meant a schema change and rewriting selection logic, so Hindi is an **overlay**: the stored verse stays English and the Hindi text (same verse ids) replaces it on the way to the screen.

| Piece | Detail |
|---|---|
| `assets/content_overlays/hinduism_hi.json` | 49 Gita verses (ids 1147-1195, days 47-95). Kept outside `assets/content` on purpose so the content-integrity rules do not apply to it. Written by `tools/build_hinduism_gita.py` from the reviewed `gita_pilot.json` |
| `VerseLocalizer` (new, singleton) | loads the overlay lazily; `localize(verse, lang)` swaps `translatedText` and `languageCode` (so TTS speaks Hindi); a verse without an entry, a blank entry, or a broken file all fall back to English |
| `VerseRepository.getDailyVerse` | in Hindi mode the day's verse is chosen among the 49 translated verses (`DailyVerseSelector.dayNumberInBlock`), so a Hindi reader gets Hindi every day. This also covers the notification, wallpaper, share image, alarm preview and read-aloud, which all use this call |
| `LibraryViewModel` | browse, search results, favourites and history are localized and refresh when the language changes |
| `HomeViewModel` | reloads the verse when the language preference changes |
| `LanguageSupport` | English everywhere; other languages per religion, derived from `VerseLocalizer.OVERLAY_ASSETS` (Hindi for Hinduism only). Onboarding Language step uses the same rule |
| Settings | Language row is tappable only when the tradition has more than one language; dialog "Verse language" with a note that Hindi covers the Gita verses and the menus stay English. Changing language resets the wallpaper's "applied today" marker so the next check redraws it. Changing tradition resets an unavailable language to English |
| Tests | `VerseLocalizerTest` (overlay swap, fallbacks, daily block, per-religion availability); `ContentIntegrityTest.hindiOverlayMatchesTheHinduismContent` |

**Honest limits:** Hindi covers 49 of the 95 Hinduism passages (the Arnold passages have no Hindi), so the Hindi daily rotation is 49 days. App menus and buttons are still English (no `values-hi`). Library search is run against the English text and the Sanskrit, so a Hindi query finds nothing. Hindi text in the share image and wallpaper relies on the phone's Devanagari font fallback and has not been seen.

**NOT verified:** none of this is a compile or device run. The new `combine(...)` of four flows in `LibraryViewModel` and the overlay asset loading are the parts most worth watching in CI and on the phone.

### 2026-11-11 — Round V (wallpaper: retry after a failed attempt)

**Gap found in Round S review:** when an attempt returned FAILED (or NO_VERSE), nothing tried again until the next day or the next time the user opened the app. Both the alarm path (`DailyJobReceiver`) and the WorkManager path (`WallpaperWorker`) ignored the result.

| Change | Detail |
|---|---|
| `WallpaperRules.shouldRetry(result, attempt)` | retry only FAILED and NO_VERSE, at most `MAX_RETRIES` = 3 times, `RETRY_DELAY_MINUTES` = 10 (pure, unit-tested) |
| `WallpaperWorker` | returns `Result.retry()` (linear 10-minute backoff set on the request) while retries remain; **tomorrow's alarm and work are re-armed only on the final attempt** (re-enqueueing the unique work with REPLACE from inside the running worker would cancel it) |
| `WallpaperScheduler.scheduleRetry()` | unique work `wallpaper_retry`, KEEP, one extra worker run 10 minutes later; `cancel()` also cancels it |
| `DailyJobReceiver` | the alarm path asks for that retry when its own run failed |
| tests | `WallpaperRulesTest`: two new cases |

**Still not fixed:** theme engines (Xiaomi/HyperOS and others) that override or block wallpaper changes; the app cannot restore the user's old picture; the wallpaper path has never been confirmed on a device.

**NOT verified:** none of this is a compile or device run. `Result.retry()` timing is decided by Android and may be later than 10 minutes in Doze.

### 2026-11-11 — Round W (fixes from the user's first device screenshots, build 0.0.11)

**Confirmed on the Redmi by the user:** the daily wallpaper is applied and removed successfully (the Wallpaper screen showed "Update now: wallpaper updated"); Round U's Hindi + Sanskrit Home card, the Language row and the Hinduism library render. First real device evidence for any of rounds A-V that is not just a CI result.

**Defects seen in the 10 screenshots, and what was done:**

| Finding | Fix |
|---|---|
| Sanskrit line broke so that the final danda "॥" sat alone on its own line (Gita 9.29) | `tools/build_hinduism_gita.py` joins each danda to the previous word with a no-break space; `hinduism_en.json` regenerated |
| English poem (Arnold 2.47) wrapped so continuation fragments ("deeds be", "equable") looked like separate lines | Home verse card: each source line is its own paragraph with a hanging indent for the wrapped part |
| Settings: the first card (Religion, Language) had no heading while every other group did | heading "Your tradition" |
| Wallpaper battery tip was drawn in the error colour and gave only the Pixel-style instruction; the phone is a Redmi (HyperOS) | tip now uses the neutral secondary container; new `BatteryGuidance` adds the Xiaomi/Redmi/POCO step (Autostart + Battery saver "No restrictions") and a Samsung step; the same extra step is added to the Alarm tab's battery warning; `BatteryGuidanceTest` |

**Seen but NOT changed (listed with the user, decisions or larger work):** support email is the owner's personal Gmail; version 0.0.11 shown in About; alarm warning banner shows before any alarm exists; streak chip is narrower than the cards; Library category badges use first letters (two "D"); the add-alarm button has low contrast against the background; Hindi mode leaves English menus and mixes English (Arnold) and Hindi verses in the Library; the Home card does not say the Hindi is a DailyDivine translation; Hindi text is wrapped in English curly quotes; Library/History/ring screen/share image still show poems without the hanging indent.

**NOT verified:** none of this is a compile. The `ParagraphStyle`/`TextIndent` code is the most likely thing to need a CI fix.

### 2026-11-12 — Round X (visual fixes from the screenshot review; owner decisions)

**Decisions by the owner (user):** (1) the support address stays `gaurav954624@gmail.com`; (2) **only the shlokas may be in Hindi or Sanskrit (or another language later); every menu, button and screen stays English.** So there will be no `values-hi`, and the earlier "Hindi menus" idea is dropped. The Settings note now says "Menus and screens are always in English." Version 0.0.11 is left until release (set 1.0.0 then).

| Finding (screenshots) | Change |
|---|---|
| The Gita meaning was shown with only "Bhagavad Gita 9.29", unlike Arnold/KJV passages which name their translator | `VerseAttribution.line` adds "Hindi/English meaning by DailyDivine" to Gita references on the Home card (and its copy text), Library list/detail/favourites/history, the share image, the wallpaper and the daily notification. Stored data is not changed |
| Hindi/Sanskrit wrapped in English curly quotes | `VerseDisplayRules.quote` leaves Devanagari text unquoted; used by Home, Library, ring screen, share image, wallpaper |
| Streak chip narrower than the cards below it | chip fills the width, text column takes the slack, chevron sits at the right edge |
| Alarm tab warned "2 things may stop your alarm from ringing" before any alarm existed | the warning panel is shown only once an alarm exists |
| Add-alarm button was pale peach on cream | primary colour with `onPrimary` icon |
| Tests | `VerseAttributionTest`; two `quote` tests in `VerseDisplayRulesTest` |

**Left as they are (reasons):** Library category badges still show first letters (two "D"): needs an icon per category and a content decision; the wallpaper status line wording ("..., Update now: wallpaper updated") is clumsy but its exact text is covered by existing tests; the hanging indent for poems is only on the Home card.

**NOT verified:** none of this is a compile or a device run.

### 2026-11-13 — Round Y (store, website and in-app credits brought up to date)

**CI:** the user confirmed that Android CI is green and successful for the build including Rounds Q to X (first confirmed green since Round N).

**Why:** the store listing, website and in-app credits still described Hinduism as Arnold's text only and said verses were English only, while the app now has Gita verses in Sanskrit with English and Hindi meanings (Rounds R and U). A credits screen that omits who wrote the meanings is a trust and licensing problem, not a cosmetic one.

| File | Change |
|---|---|
| `ContentCredits.kt` (Settings > About > Content sources & credits) | Hinduism entry also credits the Gita verses: Sanskrit public domain from github.com/gita/gita (Unlicense); English and Hindi meanings written for DailyDivine and reviewed by the app's author |
| `docs/terms.html` | same credit |
| `docs/index.html` | Hinduism line mentions Sanskrit with Hindi and English meanings; FAQ "Can I read in my own language?" now says: English app and menus, Gita verses in Sanskrit with Hindi meanings in Settings |
| `play-store/LISTING.md` | share "square or Story size"; Hinduism line; language sentence |

**The user must re-upload `docs/` to https://grvthakur.bid/daily-divine/** for the website changes to go live (the in-app link points there).

**NOT verified:** none of the Kotlin change is a compile (a string constant only). The listing copy has not been entered in Play Console.

### 2026-11-13 — Round Z (read aloud: Sanskrit first, then the meaning; Sanskrit on images and in the Library)

**Request (user):** read-aloud read only the Hindi meaning. Wanted the Sanskrit read first and then the meaning in the chosen language; and for Hinduism the Sanskrit should be shown for every language with the chosen language's meaning below it.

| Piece | Detail |
|---|---|
| `audio/VerseSpeech` (new, pure) | plan = [Sanskrit read by a **Hindi voice** (Android has no Sanskrit voice), then the meaning in the verse's language]; `cleanForSpeech` removes no-break spaces/newlines and turns dandas into pauses |
| `TTSManager.speakParts` | speaks the parts in turn with a 700 ms pause, each with its own language; a part whose voice is missing is skipped, but if the MEANING's voice is missing nothing is read and the existing "No voice is installed" message appears (no half-read verse). A generation counter makes `stop()` and late engine callbacks safe. The old `speak()` shares the same completion path |
| `HomeViewModel.togglePlayVerse` | uses `VerseSpeech.plan`. "Wake Up & Read" auto-read goes through the same call |
| `VerseComposer` (new) | the share image and the wallpaper now draw the Sanskrit above the meaning (smaller, cream) inside the same shrink-to-fit text block |
| `LibraryScreen` | verse detail and history detail dialogs show the Sanskrit above the meaning |
| Tests | `VerseSpeechTest` (4) |

**Already true before this round:** the Home card shows the Sanskrit above the meaning in every language (English and Hindi), because the Sanskrit is part of the verse itself.

**NOT done, needs a decision:** the 46 Arnold passages have no Sanskrit (they are chapter excerpts, not numbered verses), so on those days Hinduism shows English only. Mapping each to its Sanskrit verses needs a review by the owner. The alarm ring screen and the notification still show the meaning only.

**NOT verified:** none of this is a compile or a device run. Sanskrit read by a Hindi voice has not been heard (pronunciation of "ऽ" and of conjuncts may be imperfect); it needs a Hindi voice installed in the phone's text-to-speech settings.

### 2026-11-17 — Round AA (Sanskrit for the 46 Arnold passages; a Gita numbering error found and fixed)

**Request (user):** "yes" to mapping the 46 Arnold passages to their Sanskrit, so every Hinduism passage shows Sanskrit.

**ERROR FOUND AND FIXED (mine, from Round R):** the dataset (gita/gita `verse.json`) counts Arjuna's question at the start of chapter 13 as an extra verse (701 verses; chapter 13 has 35 instead of 34), so every chapter-13 number in it is one higher than in printed Gitas. The app showed the verse "samam sarveshu bhuteshu..." as **Bhagavad Gita 13.28**; the printed number is **13.27**. The Sanskrit, Hindi and English were right; only the reference was off by one. Fixed with `std_ref()` in `tools/build_hinduism_gita.py`. The review file sent for Round R also said 13.28.

| Piece | Detail |
|---|---|
| `tools/gita/extract_arnold_sanskrit.py` (new) | holds the passage -> verse map (58 distinct verses) and writes `tools/gita/arnold_sanskrit.json`; converts chapter-13 numbers; the only two mid-word line breaks (2.20, 2.22) are repaired with asserted exact fixes; every other line join was inspected |
| Verification | for each of the 58 verses a distinctive Sanskrit word was matched against the verse's text; the 12 flagged were only sandhi spelling differences in my check strings and were confirmed by reading the printed text |
| `build_hinduism_gita.py` | adds the Sanskrit to the 46 Arnold passages and appends " · Gita 2.47-48" to their reference line (idempotent); content version 3 -> **4** |
| `VerseDao.refreshOriginalAndReference` (new) | updates ONLY `originalText` and `sourceReference`, only where they differ. `ContentMigrationManager` calls it for already-installed verses when the file version rises, so phones that already have the Arnold passages receive the Sanskrit and the corrected 13.27. Translated text, ids, days, categories are never touched. `FakeVerseDao` updated |
| Tests | `ContentIntegrityTest.everyHinduismVerseHasDevanagariSanskrit` |

**Hindi mode is unchanged:** Hindi meanings exist only for the 49 Gita verses, so Hindi readers still rotate through those 49; the Arnold passages show in English readers' days, with Sanskrit above.

**Needs the owner's review:** `arnold_sanskrit_review.md` (46 entries). The mapping is my identification, not an authoritative index.

**NOT verified:** none of this is a compile or a device run. The `@Query` update and the migration backfill have not run on a device (the user's phone already has content version 3, so it should migrate to 4 on the next launch).

### 2026-11-17 — Round AB (polish items left over from the screenshot review)

**CI / device:** the user confirmed Round AA works on the phone (Sanskrit for every Hinduism passage, number fix).

| Item | Change |
|---|---|
| Poems wrapped as if each wrapped part were a new line on every screen except Home | the Home card's inline code became a shared composable `ui/components/PoemText` (each source line a paragraph, wrapped part indented); the Library verse detail and history detail dialogs now use it too |
| Library category badges showed one letter, so "Duty & Action" and "Devotion & Virtue" (and Psalms / Proverbs) looked identical | `LibraryCopy.initials` gives two letters (Du, De, Ps, Pr); `initial` stays for compatibility; tests added |
| Wallpaper status read "today 7:03 PM, Update now: wallpaper updated" | now "..., you tapped Update now: ..."; one test updated |

**Still open (honest list):** the alarm ring screen, the add/edit alarm screen, onboarding, Favorites, History, dark mode and the share image have never been looked at on a device by me; the ring screen is centred text so it was left without the poem indent; Hindi words are not searchable; version is still 0.0.11.

**NOT verified:** none of this is a compile or a device run.

### 2026-11-19 — Round AC (theme setting; fixes from the second set of device screenshots)

**Reported by the user:** "i didn't find the theme in my setting". Cause: there was never a theme setting. The app followed the phone's light/dark mode only (`DailyDivineTheme(darkTheme = isSystemInDarkTheme())`), and `UserProfile.themeMode` existed in the schema but nothing used it.

| Finding (screenshots, build with Rounds Q-AB) | Change |
|---|---|
| No way to choose light/dark | new **Appearance** group in Settings: System / Light / Dark chips. `UserPrefsState.themeMode` (DataStore key `theme_mode`), `ThemeMode.isDark`, applied live from `MainActivity` through `MainViewModel.themeMode`. Status/navigation bar icons now follow the app's theme (`SideEffect` in `DailyDivineTheme`), so a dark app on a light phone does not get invisible dark icons. Default stays "system", so nothing changes for existing users. `ThemeModeTest` |
| Alarm tab: a single reliability warning opened in full (long Xiaomi steps) and filled about 40% of the screen, pinned above the list, so the alarm itself was half off screen | the panel is always one short line ("1 thing may stop your alarm from ringing") with a Review button; the details are shown only on tap |
| Ring screen cut the verse in the middle of a word ("आत्मा ही अपन...") because the first-sentence rule knew only . ! ? and then cut at 120 chars | `VersePreview.firstSentence`: also stops at the Hindi danda, cap raised to 170, cuts at a word boundary with an ellipsis; `VersePreviewTest` |
| The "Hindi meaning by DailyDivine" credit was repeated on every History row, and twice in the verse detail dialog (title and again below) | list/history rows and dialog titles show the plain reference; the credit stays once under the verse |

**Seen, deliberately not changed (needs a decision or a design):** the Story/Square image gradient for Hinduism ends in a muddy olive-mustard (primary to secondary) while the wallpaper goes orange to deep red-brown; the Share chooser dialog has a lot of empty space; the black round button on the Home tab in one screenshot is the phone's own rotate suggestion, not the app; the ring screen does not show the Sanskrit or the verse reference.

**NOT verified:** none of this is a compile or a device run.

### 2026-11-19 — Round AD (CI hotfix: unescaped apostrophe in a string resource)

**CI failure (user's log):** `strings.xml:80: Failed to flatten XML for resource 'theme_help' ... Invalid unicode escape sequence` at `:app:mergeDebugResources`.

**Cause (mine, Round AC):** I wrote the new string with a plain apostrophe ("phone's"). aapt2 needs `\'` (or a typographic ’) in a string resource. The file is valid XML, so the XML parse in my sweeps could not see it, and the Kotlin syntax check does not read resources.

**Fix:** `theme_help` now uses `phone\'s`.

**Guard added so this class of mistake is caught before delivery and on CI:** `tools/check_string_resources.py` (unescaped apostrophe or double quote, or a value starting with @ or ?), run by me before every delivery from now on and as the first CI step in `.github/workflows/build.yml`. It flagged exactly this one string and no other when first run.

**NOT verified:** a green CI run after this fix.

### 2026-11-19 — Round AE (planning only: content expansion plan)

The owner asked for a plan to fill the content gaps after the strict review. Added `CONTENT_EXPANSION_PLAN.md` (repo root): current counts, launch decision (four traditions, hide the empty three), targets, sources with their legal status and whether the sandbox can fetch them, order of work, quality bar, risks and four decisions for the owner.

**Feasibility checked this round:** the Quran source (github.com/Kristories/quran, Pickthall, 114 chapters) clones and parses; the Sefaria export is not in git (the repository holds only scripts and README) so Judaism needs a user-side download; Project Gutenberg is blocked from the sandbox so Buddhism's full Dhammapada, Spiritual and Sikhism need a user-side download.

**Not done:** no code or content changed. **CI status:** Round AD (the string-resource hotfix) is not yet confirmed green.

### 2026-11-23 — Round AF (Islam 34 -> 175 passages; first step of CONTENT_EXPANSION_PLAN.md)

**Decision recorded:** the owner said "Continue" after the plan, so work started with the item that needs nothing from the owner (Islam). The questions in the plan (hide empty traditions at launch, reviewers, Arabic) are still open; defaults assumed: keep the Islam English-only for now (no Arabic), hide empty traditions in a later round.

| Piece | Detail |
|---|---|
| Verification of what shipped | the 34 existing passages were compared verse by verse with the Pickthall text in github.com/Kristories/quran: identical apart from the closing punctuation that version 1 drops (and the app's one-verse-per-line format) |
| `tools/build_islam_en.py` | rewritten like the Christianity builder: frozen `R_V1` (copied byte for byte), new `R_V2` of 141 passages spread evenly across the four categories, version 2; aborts on a missing reference, any duplicate or overlapping verse, unexpected capitals, double spaces, text over 460 characters (new passages only), or if the first 34 differ from the file |
| Selection | about 180 candidates were drafted, pulled and READ; about 40 were dropped (battle context, hell clauses, fragments, rulings, text hostile to another faith, or too long). The reasons are listed in the script. Final: 175 passages (Mercy & Forgiveness 37, Patience & Trust 44, Guidance & Knowledge 41, Character & Kindness 53); longest new passage 454 characters |
| `ContentIntegrityTest.islamFirst34VersesAreFrozen` | SHA-256 freeze of the first 34 (`6e0809b6...3e99`), identical to the hash of the file that shipped |
| `licenses/CONTENT_SOURCES.md` | count, version, sources |
| `islam_selection_review.md` (for the reviewer) | the 141 new passages with reference and category |

**Needs a Muslim reviewer before release.** The selection is mine, not an authority's; drop whatever the reviewer drops (the builder makes that a one-line change).

**Known side effects:** the daily verse is `day mod total`, so Islam's sequence shifts once for users past their first cycle; Islam is now just under six months before a repeat, below the plan's 180 target (5 more are easy to add).

**NOT verified:** none of this is a compile or a device run. CI for Rounds AC/AD is not yet confirmed green.

### 2026-11-24 — Round AG (finding Besant's Gita on GitHub; a download script for the owner)

**Question (owner):** is there a free source for the Gita meanings (and the other traditions); can we bundle the full Gita; look for a GitHub copy of Besant and find the sources.

**Findings (recorded here, summarised in CONTENT_EXPANSION_PLAN.md):**
- Sanskrit: gita/gita `data/verse.json` (Unlicense), 701 entries (chapter 13 counted with Arjuna's question), already used; the same file's transliteration, word meanings and translations are modern, copyrighted and NOT used.
- English, verified public domain: Annie Besant, *The Bhagavad-Gita*, 4th ed. (1922). Published 1922 and Besant died in 1933: public domain in the US and in India. Source of the digital text: English Wikisource (transcription CC BY-SA 4.0: credit "English Wikisource, Bhagavad-Gita (Besant 4th)").
- GitHub copies found: `tiwari91/hindi-library` (`sources/en-pd/gita-besant.json`, 700 verses, standard numbering) and `ArunaSivaram/Samvad` (`data/gita_besant.json`, 701 verses with speakers). Neither repository has a licence file, so their files and scripts are NOT copied. Compared verse by verse they agree on 636 of 700; 64 differ in small ways and each copy has transcription typos from Wikisource's scan (e.g. "ablation" for "oblation" 9.16, "rapidity" for "sapidity" 7.8, "arid" for "and" 2.33, "bath" for "hath" 4.41). Every verse used must therefore be proofread.
- Hindi: `hindi-library` also ships Gandhi's *Anasakti Yoga* (the 1949 Hindi edition, unnamed translator) from Hindi Wikisource, unproofread, 6 verses missing. Public domain in India; its US status may be different (restored copyright for older Indian works is possible, 95 years from publication, not verified): NOT used without legal advice. Our own reviewed Hindi meanings remain the safe option.
- Other traditions: Buddhism, SuttaCentral (Bhikkhu Sujato's translations, CC0; read in the repository LICENSE; fetchable from GitHub); Christianity, World English Bible (public domain, per ebible.org); Islam, Pickthall only; Judaism, JPS 1917; Sikhism, original Gurmukhi and Macauliffe 1909 only (the Shabad OS database lists redoing its English under an open licence as a todo); Spiritual, public-domain classics. Access to Insight translations are free to distribute but copyrighted (some non-commercial): avoid.

**New:** `tools/fetch_besant_pages.ps1`. It downloads the 18 Wikisource discourse pages as served (MediaWiki API, 2 s between requests, identifying user agent) and zips them; the parser will be written and tested offline against those real files, not guessed. The sandbox cannot reach Wikisource.

**Not done / NOT verified:** the script has not been run (no PowerShell here, and Wikisource is unreachable); no content changed.

### 2026-11-24 — Round AH (Besant's Gita parsed from the owner's Wikisource download)

**Input:** `besant_raw.zip` (the owner ran `fetch_besant_pages.ps1`; 18 valid MediaWiki API replies, no failed pages).

**New:** `tools/gita/parse_besant.py` (original code; needs beautifulsoup4 + lxml) and its output `tools/gita/besant_1922.json`: 701 passages covering all 701 verse numbers, in Besant's numbering (chapter 13 = 35 verses because Arjuna's question is verse 1; subtract one from chapter-13 verses 2+ for the standard number, as in Round AA). Each passage has the English, the Sanskrit as printed by Besant, the English and Sanskrit speaker, the Wikisource scan page(s) and the Wikisource revision ids.

**How it was checked:**
- the verse number of each passage is read from the Devanagari numeral in its Sanskrit block (`॥ १२ ॥`), because the English "(12)" markers are sometimes malformed in Wikisource (17.19 and 18.14 carry marker typos "(20)" and "(15)"); every chapter's verse numbers are exactly 1..N with no gap or duplicate;
- Besant's Sanskrit was compared with the gita/gita Sanskrit verse by verse: the same verse in all 701 passages; the differences are spelling conventions (the nasal conjunct versus the anusvara, a few Wikisource OCR slips) and seven passages where Wikisource itself omits a line of Sanskrit; English is not affected;
- two bugs found and fixed in my own parser during this check: (1) it read only the `<p>` tags of the Sanskrit block and lost the first line of many verses, (2) it put a space wherever a page break fell inside a word ("griev ed");
- Wikisource page quality: 249 pages proofread, 15 validated, none unproofread.

**The English is not error-free.** Wikisource's own transcription has mistakes. Compared with the GitHub copy by ArunaSivaram/Samvad there are 42 real disagreements, each side right in some ("sapidity" 7.8 is right in Wikisource, "oblation" 9.16 right in Samvad, "ablation" in Wikisource is wrong, 11.25 has a truncated word). `besant_proofread_list.md` (delivered to the owner) lists them with scan links. **Every verse the app will show must be proofread against its scan before release.** Verses are not yet used by the app.

**Licence:** Besant's text is public domain; the Wikisource transcription is CC BY-SA 4.0. Credit: "English Wikisource, Bhagavad-Gita (Besant 4th)" with revision ids. Share-alike: keep this credit and licence note with `besant_1922.json`; have it checked before shipping text taken from it.

**Not done:** nothing in the app uses Besant yet; no proofreading by a human yet; the Gita reader screen is not built.

### 2026-11-27 — Round AI (the Bhagavad Gita reader: 18 chapters, 701 passages)

**Request (owner):** "yes continue with Bhagavad gita" after Besant's text was parsed (Round AH).

| Piece | Detail |
|---|---|
| `tools/build_gita_reader.py` | builds `app/src/main/assets/gita/gita_reader.json` (329 KB) from `besant_1922.json` (English), the gita/gita Sanskrit (Unlicense, Sanskrit only) and our own reviewed meanings (`gita_pilot.json`). Standard 700-verse numbering (Besant's chapter 13 is one higher; Arjuna's question is passage `13.0`, "Arjuna's question"). Chapter titles are Besant's, title-cased (one Wikisource typo, INDESCTRUCTIBLE, fixed). All 701 passages are single verses |
| Sanskrit line joins | the dataset breaks each verse into quarter-lines, sometimes inside a word. A join is made without a space only where Besant's own Sanskrit proves it (14 found, all genuine sandhi, e.g. 2.20, 2.22, 3.35); the 521 joins that could not be confirmed default to a space, so a missed mid-word break would show as one extra space |
| English typos fixed (certain only) | 3.20 "he world", 6.43 "this former body", 9.16 "ablation", 10.26 "all tree", 11.25 "re of all the worlds". About 37 other places where a second copy reads differently are left exactly as Wikisource has them: that second copy may be another edition of Besant, so it is not a referee. They are listed in `besant_proofread_list.md` with scan links |
| App code | `GitaModels.kt`, `GitaReaderRepository.kt` (loads the asset once, falls back to an empty book), `GitaReaderViewModel.kt` (book + the Settings verse language), `GitaReaderScreen.kt` (chapter list, chapter view, back handling, credits), route `Screen.GitaReader`, Library > Browse shows a "Bhagavad Gita, 700 verses" card for Hinduism only |
| Each passage shows | verse label, speaker (where Besant gives one), Sanskrit, Besant's English, and "In simple words" (our English, or Hindi when Hindi is chosen) for the 49 verses that have one |
| Credits | in-app credits, `docs/terms.html` (Besant, CC BY-SA 4.0 with link), `licenses/CONTENT_SOURCES.md` |
| Tests | `GitaReaderDataTest` (18 chapters; every chapter covers exactly 1..N in standard numbering; unique ids; Sanskrit and English on every passage; 49 meanings in pairs, none on 3.35) |

**Website docs discovery:** the Round Y wording (Gita credit, FAQ about language) never reached either repo: the app repo's `docs/` and the live website repo both still had the old text. Re-applied here to `docs/index.html` and `docs/terms.html`, and delivered as `daily-divine_site_update2.zip` for the website repo (`daily-divine/`). The owner must copy those three files into the website repo and push.

**Not verified:** none of this is a compile or a device run; the screen has never been seen. Scrolling performance of the 70-passage chapter 2 and the look of the long Sanskrit are unchecked. The proofreading of the remaining about 37 disagreements is still open.

### 2026-11-27 — Round AJ (planning only: Hinduism with Sanskrit plus translations in other languages)

**Owner's direction:** do not work on other religions for now; focus on Hinduism and find a stable way to show the Sanskrit with the translation in other languages (Hindi and later others). The Buddhism rebuild from SuttaCentral was about to start and is **paused** (nothing changed).

**Result:** `HINDUISM_MULTILANGUAGE_DESIGN.md` (repo root): how it works today, the stable design (canonical `chapter.verse` key; translation packs with metadata; a resolver with a fallback chain; a curated append-only daily rotation with today's pick pinned; `VerseLocalizer` generalised to packs; credits generated from pack metadata; a CI test over packs), an honest list of what must improve (Hindi coverage 49/700, duplicated verses, daily sequence stability, voice install, search, fonts, attribution, Besant proofreading debt), what is known about other languages (leads only, not verified) and four decisions for the owner.

**Facts found while researching:** the hindi-library project records Gandhi's *Anasakti Yoga* (Hindi Wikisource) as public domain in India, with unproofread text and 6 verses missing; its US status is unknown (not used). It also records a Ramcharitmanas with Hindi explanation (1925, tagged PD-1996 on Wikisource, not verified by me) which could become further Hinduism content later. English Wikisource states Besant's 4th edition was published before 1 January 1931, so it is public domain in the US.

**No code or content changed this round.**

### 2026-11-30 — Round AK (Hinduism languages, foundation 1 of 3: corpus plus translation packs)

**Owner:** "you decide and start, but first tell me your ideas and approach, do the real research." Research and approach were given first (voices, US copyright for older Indian works, pack metadata); defaults taken are in `HINDUISM_MULTILANGUAGE_DESIGN.md` section 7.

**Changed**
| Piece | Detail |
|---|---|
| Data | `assets/gita/gita_reader.json` is replaced by `assets/gita/gita_corpus.json` (chapters, key, label, speaker, Sanskrit only; 206 KB) and one pack per translation in `assets/gita/tr/`: `en-besant-1922` (701 passages), `en-dailydivine` (49), `hi-dailydivine` (49), plus `index.json`. Each pack carries language, kind (translation or plain-words), title, translator, licence, credit, status, origin (public-domain-text or original-work), reviewer, priority. Built by `tools/build_gita_reader.py` (rewritten; idempotent) |
| `TranslationResolver` (pure, `domain/`) | published packs only; every pack of the wanted language that covers the verse, in priority order; otherwise the English packs with `usedFallback = true`; English has no further fallback; `credits()` generated from the packs |
| `TranslationRepository` | loads the packs listed in `index.json` once; a missing or damaged pack is skipped and logged, never fatal |
| Reader | the screen resolves each passage through the resolver; a verse without the chosen language shows a plain note ("Hindi meaning not yet available for this verse. Showing English.") then the English; the credit footer is built from the packs, so it cannot drift from the data |
| Models | `GitaPassage` no longer has `english`/`meaningEn`/`meaningHi`; new `TranslationPack`, `TranslationIndex` |
| Tests | `GitaCorpusAndPacksTest` (replaces `GitaReaderDataTest`): 18 chapters, exact verse coverage, unique ids, Sanskrit everywhere; every pack key exists in the corpus; published packs need language, kind, origin, translator, licence, credit, title and (for original works) a reviewer; coverage is Besant 701, our packs 49 each with the same keys, none on 3.35. `TranslationResolverTest` (8 cases) |

**Result for the user:** the reader looks the same in English; in Hindi, the 49 verses with a Hindi meaning show it and every other verse shows English with the note instead of nothing.

**Next:** Round AL (daily verse and the Arnold rows read the same packs through the canonical key; the daily rotation chooses only verses that have the chosen language; today's pick is pinned so an update cannot change it mid-day); Round AM (voice: try a Sanskrit voice then Hindi, "install voice" action; in-reader search; per-pack attribution).

**NOT verified:** none of this is a compile or a device run. The Kotlin that changed is the reader screen, view model and the new repository.

### 2026-12-02 — Round AL (Hinduism languages, foundation 2 of 3: the daily verse on the same packs)

**Includes Round AK** (the owner had not yet applied it; this zip is a superset).

| Piece | Detail |
|---|---|
| `GitaRefs` (pure) | the Gita key(s) of any Hinduism row from its reference line: "Bhagavad Gita 2.47" -> [2.47]; "... (Arnold, 1885) · Gita 2.47-48" -> [2.47, 2.48]; `referenceOf(keys)` rebuilds a plain "Bhagavad Gita 2.47-48" |
| `TranslationResolver.textFor(keys, lang, packs)` | the text of one verse or a whole passage in a language; null unless a published pack covers ALL the verses (no partial meaning); several verses joined by a line break; lowest priority number wins |
| `VerseLocalizer` (rewritten) | no overlay file any more: looks the row's keys up in the packs (`TranslationPackLoader`, loaded once). When a pack covers the row the text, the language AND the reference line change, so an Arnold passage shown with DailyDivine's Hindi no longer says "The Song Celestial (Arnold, 1885)" underneath |
| `DailyRotation` (pure) | English: every row (exactly the old `day mod total` sequence, proved by a test, so English readers see no shift). Another language: only rows whose verses all have that language, each verse set once (earlier day wins); if none qualify, every row. With today's data Hindi offers **54 of 95** rows (37 Gita + 17 Arnold passages) instead of 49 |
| Pinned pick | DataStore keys `daily_pin_key` ("epochDay\|religionId\|language") and `daily_pin_verse_id`; `VerseRepository.getDailyVerse` returns today's pinned row if the key matches, otherwise picks, pins and returns. An update can no longer change the verse in the middle of a day (notification, wallpaper and Home stay the same); changing language or tradition re-picks |
| Room | new query `VerseDao.getDayRefs(religionId)` returning `DayRef(dayNumber, sourceReference)` (no schema change, no migration); `FakeVerseDao` updated |
| `LanguageSupport` | the options are a small registry (`PACK_LANGUAGES`, Hinduism -> hi) checked against the packs by `LanguageSupportMatchesPacksTest`; add a code only with its pack |
| Removed | `assets/content_overlays/hinduism_hi.json`, `OverlayVerse`/`OverlayFile`/`rangeOf`/`dailyRange`, `DailyVerseSelector.dayNumberInBlock`, the overlay writing in `tools/build_hinduism_gita.py` |
| Tests | `GitaRefsTest` (6), `DailyRotationTest` (9), 4 new `TranslationResolverTest` cases, `VerseLocalizerTest` (4, rewritten), `HinduismRotationRealDataTest` (4, real rows and packs), `LanguageSupportMatchesPacksTest` (2) |

**Behaviour changes the owner will notice:** Hindi readers get 54 distinct days instead of 49 before it repeats; the daily verse can no longer change after an update on the same day.

**Known limits:** a row's pin is by row id, so deleting a row from a future content file simply re-picks; the Hindi rotation still has only 54 days (Hindi coverage is the limiting factor); search does not look at pack text yet (Round AM).

**NOT verified:** none of this is a compile or a device run. The Room query returning a plain data class (`DayRef`) and the new DataStore keys are the parts most worth watching in CI.

### 2026-12-03 — Round AM (Hinduism languages, foundation 3 of 3: voices, reader search, attribution)

**Owner:** "earlier all the fix has worked": the earlier rounds built and worked for the owner (recorded as the owner's report; the exact CI run was not pasted).

| Piece | Detail |
|---|---|
| Voice chain | `SpeechPart` now has candidate voices (`candidates()`); the Sanskrit is read by a Sanskrit voice (`sa`) if the phone has one, otherwise by a Hindi voice (`hi`); `TTSManager.speakParts` picks the first candidate the phone has. The meaning's own voice is still required: if it is missing nothing is read |
| New result `SPEAK SANSKRIT_SKIPPED` | the meaning IS being read but the phone has no Sanskrit or Hindi voice; the app says so once per session |
| Dialog instead of a Toast | a missing voice (or a skipped Sanskrit part) opens a dialog "Install the Hindi voice..." with an **Open settings** button (`VoiceSettings.open`: the phone's text-to-speech settings, falling back to the main Settings app). The "voice is still starting" case stays a Toast |
| Reader search (`GitaSearch`, pure) | a verse number (2.47, 2:47, 2 47) finds that verse; otherwise every typed word must appear in the Sanskrit, the speaker, or the text in the reader's language or in English (so a Hindi reader can search Hindi, English or Devanagari); two characters minimum; 40 results; unpublished packs never searched. The chapter list has a search box; results show the chapter and the full passage card |
| Attribution | `ResolvedTranslation` carries the translator; plain-words texts are labelled "In simple words · DailyDivine" |
| Tests | `GitaSearchTest` (10 cases); `VerseSpeechTest` updated for the voice chain |

**NOT verified:** none of this is a compile or a device run. The dialog flow, whether `com.android.settings.TTS_SETTINGS` opens on HyperOS, and whether the Redmi offers a Sanskrit voice are unknown. Search has not been tried on the phone.

**What remains for Hinduism languages:** Hindi coverage (54 of 95 daily rows, 49 of 700 reader verses) grows only through reviewed batches; other languages need a legal source each.

### 2026-12-05 — Round AN (Hinduism: Sanskrit spelling fixes and the second batch of 46 meanings)

**Context:** the sandbox was reset twice during this work; this round was lost once and rebuilt from the conversation. The repository on GitHub already held everything through Round AM when the rebuild started.

| Piece | Detail |
|---|---|
| **Sanskrit defect found and fixed** | the source dataset spells 26 conjuncts with the vowel sign before the second consonant (virama + sign + consonant): कश्िचद् instead of कश्चिद् (6.40), भक्ितयोगेन instead of भक्तियोगेन (14.26). Some were already shipped in daily rows. `fix_conjuncts()` swaps the sign and the consonant; applied in `extract_arnold_sanskrit.py`, `build_gita_reader.py`, `build_hinduism_gita.py`; corpus and rows now have 0. `ContentIntegrityTest.noDevanagariConjunctIsMisordered` guards it |
| Batch 2 | `tools/gita/gita_batch2.json`: 46 verses (standard numbering) with English and Hindi plain-words meanings and a category each, chosen as well-known, uplifting and not easily misread; 17.14 was dropped for a caste term ("twice-born") and 18.20 used instead. Written from the Sanskrit and read against Besant. **NOT YET REVIEWED by the owner**: `gita_batch2_review.md` was delivered for that |
| Builders | `build_gita_reader.py` also reads `gita_batch*.json` (standard -> dataset numbering for chapter 13): `en-dailydivine` and `hi-dailydivine` hold 95 verses each; `build_hinduism_gita.py` appends the batch as rows 1196-1241 AFTER the frozen rows and the Hinduism content file is **version 5** (installed phones get the corrected Sanskrit through the Round AA refresh). **Run order: `extract_arnold_sanskrit.py` (only if the Arnold map changes), then `build_gita_reader.py`, then `build_hinduism_gita.py`** (the second reads the corpus the first writes). All three are idempotent |
| Effect | Hinduism daily rows 95 -> 141; Hindi daily rotation 54 -> 100 distinct days; Hindi reader coverage 49 -> 95 of 700 verses |
| Tests | pack coverage test 95/95; real-data rotation test needs at least 95 Hindi days; conjunct guard |

**If the owner rejects or edits a verse:** change `gita_batch2.json` (or delete the entry) and rebuild in the order above, before any release.

**NOT verified:** none of this is a compile or a device run.

### 2026-12-11 — Round AO (Hinduism: the third batch of 43 meanings)

**Context:** GitHub `main` already held Round AN (commit ab84ba3) when this round started. The owner said "continue" without answering the CI, device, website or batch 2 review questions, so those are still UNKNOWN; this round follows the default plan (next reviewed batch).

| Piece | Detail |
|---|---|
| Batch 3 | `tools/gita/gita_batch3.json`: 43 new single-verse passages (standard numbering) with English and Hindi plain-words meanings and a category each, from chapters 2 to 18; written from the Sanskrit and read against Besant (1922). **NOT YET REVIEWED by the owner**: `gita_batch3_review.md` (Hindi first) is delivered for that. Two flagged for a close look: 12.16 (wording for sarvarambha-parityagi) and 3.16 (the wheel) |
| Left out on purpose | 2.21, 2.37, 3.30 (battlefield killing wording on a daily wallpaper), 9.32, 18.45, 18.47, 18.48 (caste, gender or svadharma wording that can be misread, same reason as the 3.35 exclusion). Fragment verses 12.6 and 14.22 skipped because they do not stand alone |
| Builders | unchanged except the content version: `build_hinduism_gita.py` now writes **version 6**. Run order as in Round AN. Both builders run twice with identical output (md5 of every asset json) |
| Effect | Hinduism rows 141 -> 184 (ids 1101 to 1284, days 1..184, no gaps); packs `en-dailydivine` and `hi-dailydivine` 95 -> 138 verses; Hindi reader coverage 95 -> 138 of 700. Installed phones: `ContentMigrationManager` inserts the new ids; nothing existing changes; the pinned daily pick keeps today's verse |
| Tests | `GitaCorpusAndPacksTest` pack coverage 95 -> 138. Other tests only use lower bounds (>= 95) or dayNumbers 1..N |

**If the owner rejects or edits a verse:** change or delete the entry in `gita_batch3.json` and rebuild in the order above, before any release.

**NOT verified:** none of this is a compile or a device run; no CI result for Rounds AM to AO is known.

### 2026-12-13 — Round AP (Hinduism: the fourth batch of 40 meanings; includes Round AO)

**Context:** the owner said "continue" three times without answering the CI / device / review questions, and Round AO was never pushed (`main` still at ab84ba3). So AP is delivered as a FULL mirror: applying it covers AO as well. Still UNKNOWN: CI result of AM, AN, AO, AP; whether batches 2, 3, 4 were reviewed. This stacks another unbuilt round, against the standing advice; the batch is content only (no Kotlin change except one test count).

| Piece | Detail |
|---|---|
| Batch 4 | `tools/gita/gita_batch4.json`: 40 passages (English + Hindi plain-words meanings), chapters 2 to 18, about half from chapters 10-18 which were thin. Review file `gita_batch4_review.md`. **NOT reviewed by the owner** |
| Collisions caught | the builder's duplicate guard rejected 3.37 and 13.27 (already covered; the earlier batch stores the chapter-13 verse under the dataset's shifted number and the builder converts it). Replaced 13.27 by 13.28. Lesson: check candidates against the builder's own refs, not the raw JSON refs |
| Left out | 14.24 (sentence only ends in 14.25), 17.14, 18.50, and the exclusions of Round AO |
| Builders | `build_hinduism_gita.py` writes **version 7**. Run twice: identical output |
| Effect | Hinduism rows 141 -> 224 (ids 1101 to 1324, days 1..224, no gaps); packs `en-dailydivine` and `hi-dailydivine` 138 -> 178 verses (Hindi reader coverage 178 of 700). Sanskrit duplicate groups: 20 (before AO) -> 27, i.e. 7 verses now appear both as an Arnold passage and as a plain-words meaning (different English; accepted design) |
| Tests | `GitaCorpusAndPacksTest` pack coverage 138 -> 178 |

**NOT verified:** none of this is a compile or a device run.

### 2026-12-13 — Round AQ (documentation only: handoff v6)

The owner confirmed Rounds AO and AP are applied; `main` = 060471e (checked with `git fetch`). CI result still not given and not readable from the sandbox (GitHub API rate limit). Only change: `HANDOFF_v5.md` renamed to `HANDOFF_v6.md` with the current state (224 rows, content v7, 178 meanings, rounds AN to AP, unreviewed batches 2-4, the 13.27/13.28 numbering lesson, do-not-stack advice). No app, asset or test file touched.

**NOT verified:** CI of AM to AP.

### 2026-12-14 — Round AR (alarm delete can be undone)

**Context:** CI result of AM to AQ is still unknown (owner has not reported it; the GitHub API is rate-limited from the sandbox). The owner asked to continue with the next items, so one small UI leftover from the handoff list was done; the rest stay open.

| Piece | Detail |
|---|---|
| Symptom | deleting an alarm was instant and permanent (one mis-tap on the trash icon lost the alarm and its settings) |
| Fix | `AlarmListScreen`: a `SnackbarHost` ("Alarm deleted", action "Undo", long duration); only the latest delete can be undone (an older bar is dismissed first). `AlarmListViewModel.restore(alarm)`; `AlarmRepository.restore(alarm)` re-inserts the same row (same id and settings; `insertAlarm` is REPLACE) and re-arms the system alarm if it was enabled. No schema change, no DAO change (so no test fake to update) |
| Not changed | the delete itself still cancels the system alarm immediately; strings are literals in this screen like the others around it (no `strings.xml` entry, so no apostrophe risk) |
| Left open from the handoff list | Library category badges, History grouped by month, share chooser spacing, ring screen without Sanskrit/reference |

**NOT verified:** none of this is a compile or a device run. To test on the phone: add an alarm, set a distinctive time and tone, delete it, tap Undo within a few seconds: the same row (time, tone, days, volume) should return in its sorted place and ring at that time; delete without Undo: it stays gone and does not ring.

### 2026-12-14 — Round AS (History grouped by month)

**Context:** CI result of AM to AR is still unknown (not reported; GitHub API rate-limited from the sandbox). One more small item from the handoff UI list.

| Piece | Detail |
|---|---|
| Symptom | the History tab was one long list of day cards, hard to scan after a few weeks |
| Fix | new `ui/library/HistoryGrouping.kt` (pure functions `monthKey`, `monthLabel`, `groupByMonth`); `LibraryScreen` History tab shows a month heading ("December 2026", in the phone's language) above that month's cards. Order unchanged (newest first, months too). The heading is marked as a heading for TalkBack. The cards, the detail dialog and the view model are unchanged |
| Test | new `HistoryGroupingTest` (4 cases: grouping and order, same month in two years, empty list, label and fallback) |
| Left open | Library category badges, share chooser spacing, ring screen without Sanskrit/reference |

**NOT verified:** none of this is a compile or a device run. On the phone: open Library > History; with entries from more than one month you should see a month heading above each month's cards; with a single month, one heading.

### 2026-12-14 — Round AT (ring screen shows the verse reference)

**Context:** the owner reported "build is successful" (Android CI green) for the push that held Rounds up to AS. That is the first CI confirmation since Round AL (so AM to AS compile and pass the CI checks; device behaviour of them is still unreported).

| Piece | Detail |
|---|---|
| Symptom | the alarm ring screen showed the first sentence of the day's meaning with no hint of which verse it was |
| Fix | `AlarmRingViewModel.verseReference` (the verse's `sourceReference`, trimmed, null if blank); `AlarmRingScreen` gets an optional last parameter `verseReference: String? = null` and shows it in small white text under the preview (only when a preview is shown). White like the rest of this screen, so the contrast rule of the screen holds. Existing callers (named arguments) unchanged |
| Deliberately not done | the Sanskrit line on the ring screen (long, would crowd the screen a half-asleep user must operate; the Home card, share image, wallpaper and read-aloud already carry it) and the longer credit line ("... meaning by DailyDivine"). Revisit only if the owner asks |
| Test | `ResponsiveLayoutTest` (opt-in) now passes a reference to the ring screen, so the large-font and small-phone cases cover the extra line |
| Left open | Library category badges, share chooser spacing |

**NOT verified:** device behaviour. On the phone: let an alarm ring (or the debug test alarm): under the first sentence you should see e.g. "Bhagavad Gita 2.47"; the Wake Up and Snooze buttons must stay on screen at the largest font size.

### 2026-12-16 — Round AU (Hinduism: the fifth batch of 31 meanings)

**Context:** the owner asked whether the Hinduism / Gita content was complete (answer given: 178 of 700 meanings then; reader complete with Sanskrit and Besant for all 701 passages), then said "continue" without choosing a target. Default taken: aim for about 300 to 350 meanings and keep writing batches. CI was confirmed green up to Round AS. Round AT (ring screen reference) delivered earlier; not reported yet. This zip is a full mirror and includes AT.

| Piece | Detail |
|---|---|
| Batch 5 | `tools/gita/gita_batch5.json`: 31 passages (English + Hindi), chapters 2 to 18; review file `gita_batch5_review.md`. **NOT reviewed by the owner** (same for batches 2 to 4) |
| Collisions caught | the builder's duplicate guard rejected 17.15, 17.16, 18.61, 18.62 and 18.63 (already covered). Cause: I picked from memory instead of re-checking my own unused list. Rule for next time: generate the candidate list from the built pack (`assets/gita/tr/en-dailydivine.json`) and pick only from that list |
| Builders | `build_hinduism_gita.py` writes **version 8**; run twice, identical output |
| Effect | Hinduism rows 224 -> 255 (ids 1101 to 1355, days 1..255, no gaps); packs 178 -> 209 verses each |
| Tests | `GitaCorpusAndPacksTest` pack coverage 178 -> 209 |

**NOT verified:** compile and device. Content only except the one test number.

### 2026-12-16 — Round AV (Play listing text brought up to date; documentation only)

**Context:** the owner said "continue"; no report on Round AU (CI) yet. The two remaining UI items (Library category badges, share chooser spacing) are underspecified polish, and the badge idea of colour-coding risks the contrast rule, so they were NOT changed: ask the owner what looks wrong before touching them.

| Piece | Detail |
|---|---|
| Stale text | `play-store/LISTING.md` still described Hinduism as Arnold's Song Celestial only and said verses are all public-domain English translations; no mention of the Gita reader, Sanskrit, Hindi meanings or theme |
| Fix | full description now lists the Gita reader (700 verses, Sanskrit + English, search), Hindi meanings for "a growing selection", the theme setting; the Hinduism source line names Besant 1922, Arnold 1885 and the plain-words meanings written for the app; one sentence says menus stay English and only verses can be Sanskrit or Hindi. 2,612 of 4,000 characters. Wording matches `docs/index.html` |
| Honest caveat | the Hindi (and English) plain-words meanings of batches 2 to 5 are not yet reviewed by the owner; the listing says "growing selection" with no number so it stays true, but do not publish until that review is done |
| Not touched | app code, assets, tests |

**NOT verified:** CI of AT and AU.

### 2026-12-18 — Round AW (premium tier plan; documentation only)

**Context:** the owner asked whether to add a server with a free database (no login for free users, login only for paid users) and whether Play would block it. Answer given: Play does not block servers, but accounts trigger the in-app plus web account-deletion rules (even if free users never log in), paid unlocks of app features must use Google Play Billing, and a server breaks the no-INTERNET / nothing-leaves-the-device promises; the content is small enough to ship in the app. Decision (owner: "continue with your suggestion"): **no server, no accounts**; premium later as a one-time Play Billing unlock stored on the phone.

| Piece | Detail |
|---|---|
| New file | `PREMIUM_TIER_PLAN.md`: principles, proposed Plus features, pricing hypotheses, technical design, the one risk to spike first (BILLING permission vs the no-INTERNET checks), policy paperwork, phases, why no server |
| Checks seen | `check_release_readiness.py` forbids "billing" in the dependencies and `check_merged_manifest.py` forbids `com.android.vending.BILLING` on purpose; both must be updated in phase 1, before any billing code |
| Repo state found | `origin/main` ends at Round AT (6d273c7): **Rounds AU (Gita batch 5, content v8) and AV (listing text) are NOT pushed yet**; this zip is a full mirror and includes them. The owner's "builds are green" therefore covers up to AT |
| Not touched | app code, assets, tests |

**NOT verified:** CI of AU and AV. Billing details (library version, Data safety wording for purchase history, per-country pricing) must be checked against current Play documentation when phase 1 starts.

### 2026-12-20 — Round AX (Gita completion: chapter 2 finished, reader-only meanings, completion plan)

**Context:** the owner decided the Gita (all verses, all languages) must be finished before the premium tier. The owner reported "all batches work fine" and "builds are green" (that covers `main` up to Round AT; AU to AW are in this zip).

| Piece | Detail |
|---|---|
| Builder | `build_hinduism_gita.py`: a batch entry with `"daily": false` gets a meaning in every pack (reader, Hindi, English) but NO daily-verse row. Content version 9. The reader builder needed no change (it already uses every entry) |
| Batch 6 | `tools/gita/gita_batch6.json`: the 33 chapter-2 passages that had no meaning (2.1-10, 2.12, 2.18, 2.21, 2.24-26, 2.28-29, 2.31-37, 2.42-46, 2.54, 2.61, 2.68). 10 are daily verses, 23 reader-only. Review file `gita_batch6_review.md`. 3.35 remains deliberately without a meaning |
| Collisions caught | the builder rejected 5 entries I had added by mistake (2.11, 2.16, 2.17, 2.38, 2.41); removed |
| Effect | meanings 209 -> 242 per pack; daily rows 255 -> 265 (ids 1101 to 1365, days 1..265) |
| Tests | `GitaCorpusAndPacksTest` count 209 -> 242. `HinduismRotationRealDataTest` lower bounds still hold |
| Plan | `GITA_COMPLETION_PLAN.md`: 458 more meanings to write (about 11 batches), the reader-only rule, and what another language needs (a legal source AND a native reviewer; leads are unverified) |

**NOT verified:** compile and device (CI result of AU to AX unknown).

### 2026-12-20 — Round AY (Gita completion: chapters 3 and 4 finished)

**Context:** the owner said "continue" (finish the Gita first, then premium). CI for AU to AX not yet reported.

| Piece | Detail |
|---|---|
| Batch 7 | `tools/gita/gita_batch7.json`: the 50 passages of chapters 3 and 4 that had no meaning (all but 3.35, left out on purpose). 24 are daily verses, 26 reader-only (Arjuna's questions, the arguments about fighting, ritual-sacrifice lists 4.25-4.32, 3.24 and 4.13 about the social orders, 3.30 which ends with "fight"). Generated candidate list = built pack vs corpus; the batch matches it exactly (no collisions, nothing missing). Review file `gita_batch7_review.md` |
| Builder | content version 10 |
| Effect | meanings 242 -> 292 per pack; daily rows 265 -> 289 (ids 1101 to 1389) |
| Tests | `GitaCorpusAndPacksTest` count 242 -> 292 |
| Plan | `GITA_COMPLETION_PLAN.md` updated: 409 passages without a meaning, 408 to write, chapters 5 to 18 left |

**NOT verified:** compile and device; none of the meanings of batches 2 to 7 is reviewed by the owner yet.

### 2026-12-22 — Round AZ (Gita in Hindi: chapters 5, 6 and 7 finished)

**Context:** the owner asked not to be asked about builds every time ("when it fails I will mention it here") and to complete the Gita in Hindi. CI result of AU to AY not reported, taken as fine unless reported.

| Piece | Detail |
|---|---|
| Batch 8 | `tools/gita/gita_batch8.json`: the 57 passages of chapters 5 to 7 without a meaning. 35 daily verses, 22 reader-only (Arjuna's questions, seat and posture lines, sentences that only end in the next verse, technical terms, lines about other gods or people). Matches the pack-generated candidate list exactly. Review file `gita_batch8_review.md` |
| Builder | content version 11 |
| Effect | meanings 292 -> 349 per pack; daily rows 289 -> 324 (ids 1101 to 1424) |
| Tests | `GitaCorpusAndPacksTest` count 292 -> 349 |
| Plan | `GITA_COMPLETION_PLAN.md`: 352 passages left (351 to write); chapters 1 and 8 to 18 remain |

**NOT verified:** compile and device; batches 2 to 8 unreviewed by the owner.

---

## What's Next (as of this session)

1. **Build + device-test the alarm fix specifically.** After updating: go to the Alarm tab, you should see one or both banners. Tap "Enable exact alarms" — it should open Android's "Alarms & reminders" settings for this app. Grant it, press back, confirm the banner disappears. Do the same for battery optimization. Then set an alarm 2 minutes out and see if it fires on time. Also confirm the app's colors now match the religion you selected (e.g. orange for Hinduism, blue for Christianity) instead of always teal.
2. If it still misbehaves: tell me exactly how (late? never? crashes?) plus your phone brand and Android version, and grab `adb logcat` output around the alarm time.
3. If it works, next real gaps:
   - Library screen's category browsing/search (Sprint 6) — Favorites is real now, the rest isn't.
   - The 1080x1920 Instagram Stories share format (F008-R06).
   - A real design pass, if you can point me at what specifically looks wrong.
   - Re-enable `androidx.glance` whenever Sprint 9's widget work starts; confirmed safe, no rush.
