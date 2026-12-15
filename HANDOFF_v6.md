# DailyDivine: Session Handoff (v6)

You are continuing development of **DailyDivine**, a native Android app (Kotlin, Jetpack Compose): a multi-faith daily devotional, prayer alarm and daily-verse wallpaper. This prompt carries everything you need. **Read all of it before acting.** It supersedes handoff v5 (v4 and v5 are gone). Facts come from the previous sessions' logs and CHECKLIST entries.
Do NOT put this file under `docs/` (that folder is the public website mirror).

---
## 0. Most important things first
1. **The sandbox is wiped without warning** (it happened TWICE in the last session and destroyed a finished round once). The only durable copies are the GitHub repo and the zips in `/mnt/user-data/outputs`. Deliver a zip early and often; never hold a finished round only in the sandbox; after any command that begins with `cd ... &&` check it did not silently fail.
2. **Step 1 of every session:** `git clone https://github.com/gauravkumarit8/Dailydivine.git DailyDivine`. The clone holds the owner's real name/email in `AppLinks.kt` and `docs/*.html`, which makes the full-mirror delivery safe.
3. **State of GitHub `main`: everything through Round AP** (commit 060471e "Rounds AO+AP: Gita batches 3 and 4 ..."; the owner confirmed on 2026-12-13 that all AO and AP changes are applied and pushed). Hinduism content file `hinduism_en.json` is **version 7**: 224 rows, ids 1101 to 1324; the Gita packs `en-dailydivine` and `hi-dailydivine` hold 178 verses each.
4. **Last owner-confirmed result:** "earlier all the fix has worked" (rounds up to about AL built and behaved). **Unknown, and the owner has never answered it directly: the CI result of Rounds AM, AN, AO and AP; device behaviour of the Gita reader search, voice dialog and Hindi packs; whether the website update was pushed; whether review files for batches 2, 3 and 4 were looked at.** `api.github.com` is rate-limited from the sandbox, so CI status cannot be read by you: ask for "green" or the failing log, and do not build more code on top of an unconfirmed CI.
5. The owner mostly says **"continue"** or **"yes"** (three "continue" in a row once, with no answer to the questions): pick the next item from section 11, or ask ONE short question when a decision is truly open. They rarely answer open questions: make a sensible default, say so, log it in CHECKLIST.
6. **Scope decision (owner, 2026-11):** work on **Hinduism only** for now. Christianity (357), Islam (175) and Buddhism (57) are paused as they are; Sikhism, Judaism and Spiritual stay empty. Do not start other religions unless the owner changes this.
7. **Language decision (owner):** the app's menus, buttons and screens are ALWAYS English. Only the shlokas/verses may appear in Sanskrit, Hindi or (later) other languages.

---
## 1. Sources of truth
- **App repo (branch `main`):** https://github.com/gauravkumarit8/Dailydivine
- **Website repo (separate):** https://github.com/gauravkumarit8/gauravkumarit8.github.io, folder `daily-divine/` (index, privacy, terms, css, assets); live at https://grvthakur.bid/daily-divine/. The app's links point there. The app repo's `docs/` is only a mirror. **Whether the owner has pushed `daily-divine_site_update2.zip` to the website repo is UNKNOWN** (it adds the Gita credits, the Besant credit with the CC BY-SA 4.0 link and the language FAQ). Ask, and re-check the live pages.
- **`CHECKLIST.md`** (repo root): living log, one dated entry per round (A to AN), with symptom, cause, fix and "NOT verified". Read the last ~12 entries first and add an entry for everything you do.
- Planning documents in the repo root: `DailyDivine_PRD_v1.1.md` (spec), `UI_AUDIT_AND_REVAMP_PLAN.md`, `CONTENT_EXPANSION_PLAN.md` (all traditions; now paused except Hinduism), **`HINDUISM_MULTILANGUAGE_DESIGN.md`** (the architecture in section 7, with status), `licenses/CONTENT_SOURCES.md` (every source and its licence), `licenses/API_RESEARCH.md`, `play-store/RELEASE.md`, `LISTING.md`, `DATA_SAFETY_AND_DECLARATIONS.md`.
- `tools/`: checks (`check_imports.py`, `check_symbols.py`, `check_release_readiness.py`, `check_merged_manifest.py`, **`check_string_resources.py`**, `kotlinc_syntax_check.py`), content builders (`build_christianity_en.py`, `build_islam_en.py`, `build_buddhism_en.py`, `build_hinduism_en.py`, **`build_gita_reader.py`**, **`build_hinduism_gita.py`**), `tools/gita/` (`parse_besant.py`, `extract_arnold_sanskrit.py`, `besant_1922.json`, `arnold_sanskrit.json`, `gita_pilot.json`, `gita_batch2.json`), `fetch_besant_pages.ps1`.

---
## 2. How we work together
- Owner: **Windows, local VS Code, PowerShell**; cannot receive pushes from you. They run **Actions > Android CI** and paste failing logs. Device: **Redmi Note 15 SE (HyperOS)**, notifications for the app were off at system level, density about 2.75. Support email shown in the app: gaurav954624@gmail.com (the owner chose to keep it).
- **Loop:** edit in your clone, run the sweeps (section 4), add a CHECKLIST entry, `zip -qr /mnt/user-data/outputs/DailyDivine_roundX.zip . -x ".git/*" "*/build/*" "build/*" ".gradle/*" "*/.gradle/*" "*/__pycache__/*"`, `present_files`, then give PowerShell: `Expand-Archive` to `$env:TEMP\dd_roundX`, `cd <repo>`, `git pull`, `Copy-Item "$src\app\src\*" ".\app\src\" -Recurse -Force`, plus changed root files (`CHECKLIST.md`, docs, `tools\*`), `Remove-Item` lines for anything you deleted (a stale test or asset breaks the build), `git status` (say what it should show), `git add .`, `git commit -m ...`, `git push`. Rounds are lettered; **next is AO**.
- **End every turn with explanatory text, never a bare tool call or file card** (this was violated several times: the cards then appear without any explanation).
- Style that worked: honest certainty ("strong reasoning, not proven"), say when an earlier claim was wrong, scope down explicitly, log every fix, always say "none of this is a compile" unless CI confirmed it, give an honest strict review when asked (the owner asked for "don't sugar coat").
- The owner reviews content (they read Hindi). Content review files are Markdown with OK / change / drop per item.

---
## 3. Sandbox facts and tooling
- Network from bash: GitHub hosts reachable (clone works; `api.github.com` is rate-limited), PyPI works (`pip install ... --break-system-packages`: beautifulsoup4, lxml, pyspellchecker were used). NOT reachable: gutenberg.org, Wikisource, sefaria's file host, Maven. `web_search` and `web_fetch` are separate tools (fetch only opens URLs seen in earlier results or given by the owner). No PowerShell/pwsh. **No Android SDK: a real compile is impossible**; `python3 tools/kotlinc_syntax_check.py` (downloads kotlinc 1.9.22 from GitHub) finds syntax errors and unresolved references to project names (about 4,600 expected library errors, ignore them).
- Things only CI catches: resource-compiler errors (an unescaped apostrophe in `strings.xml` broke CI; `check_string_resources.py` now guards it and runs first in CI), Compose/Android API misuse, Room query validity, Hilt wiring.
- Shell pitfalls: `cat > file` without a heredoc hangs; no brace expansion; commands time out at 300 s; write long Python patch scripts with a heredoc and use `assert s.count(old) == 1` before every replace; Python `'\u0964'`-style escapes inside non-raw strings are easy to get wrong when generating Kotlin source (check the result).
- Old tool output is cleared from context: re-read exact text before editing.

---
## 4. Standing verification before every delivery (none replaces CI)
1. `python3 tools/check_imports.py`, `check_symbols.py`, `check_release_readiness.py`, **`check_string_resources.py`**; `python3 tools/kotlinc_syntax_check.py | grep "SYNTAX ERRORS"` must say 0.
2. XML parse of all `res/`, JSON parse of everything under `assets/`, lowercase resource file names; YAML-validate workflows.
3. A DAO method added to an interface breaks test fakes: update `FakeVerseDao` (in `ContentMigrationManagerTest`); annotation-only changes do not.
4. Generated resource keys must avoid Java/Kotlin reserved words; string resources must escape apostrophes (`\'`).
5. Content builders must be idempotent: run them twice and compare. Frozen content has a SHA-256 test (Christianity first 79 `4ee2f245c31919e5da8526281a896e5b0ea1162d03e541beb4da374b2b79eb95`, Islam first 34 `6e0809b64d49a99c4f05e0198a8b743fba4c2699c3786958bacc989e4e483e99`).

---
## 5. Tech stack and constraints (all deliberate)
- compileSdk 34, minSdk 26, **targetSdk 36**; Kotlin 1.9.22, AGP 8.2.2, Compose compiler 1.5.8, Compose BOM 2024.04.01, Gradle 8.4, CI JDK 17; Hilt 2.50 + KSP, Room 2.6.1 (**schema v2, additive migrations only**, no schema change in these rounds), DataStore, Navigation Compose 2.7.6, WorkManager 2.9.0, Gson, material-icons-extended. Robolectric layout tests are opt-in (`-PuiTests`, non-blocking CI step).
- Privacy promises that must stay true (policy and Data safety first if any breaks): **no INTERNET permission, no ads, no analytics, no billing, backups off, nothing leaves the device.** R8 + resource shrinking ON; `proguard-rules.pro` keeps `com.dailydivine.app.data.content.**` and Room entities (all Gson model classes live in `data.content`).
- Package `com.dailydivine.app`. Permissions: SCHEDULE_EXACT_ALARM, USE_EXACT_ALARM, RECEIVE_BOOT_COMPLETED, WAKE_LOCK, FOREGROUND_SERVICE(+MEDIA_PLAYBACK), POST_NOTIFICATIONS, USE_FULL_SCREEN_INTENT, VIBRATE, SET_WALLPAPER.
- Policy decisions already taken: **no ads on the alarm screen or the wallpaper** (Google Play bans monetising the locked display; accidental-click risk), and ads in general are avoided; monetisation, when users exist, = small premium tier (themes, journal export, extra content), optional rewarded ads only after privacy/Data-safety updates, never a hidden autopay. Billing/ads would need the policy, Data safety and readiness scripts updated FIRST.

## 6. Hard-won gotchas (carry-over plus new)
Carried over: `installSplashScreen()` before `enableEdgeToEdge()`; nested `Scaffold`s double the insets; `Modifier.widthIn(max)` after `fillMaxSize()` does nothing; `ListItem` in a `Card` needs transparent colours; `FlowRow` needs `@OptIn(ExperimentalLayoutApi)`; AlarmManager facts (`setAlarmClock` is the only exact Doze-exempt call); `ContentMigrationManager` inserts new verse ids; XML comments must not contain `--`; no capitalised file in `res/`; a Room DAO addition breaks test fakes.
New:
- **Verse numbering:** the gita/gita dataset and Besant count Arjuna's question as 13.1, so every chapter-13 number is one higher than in printed Gitas. The app shows the **standard 700-verse numbering** (`std_ref`: 13.n -> 13.(n-1); "13.0" = Arjuna's question). One shipped verse was mislabelled 13.28 and is now 13.27.
- **The dataset's Sanskrit has 26 mis-ordered conjuncts** (virama + vowel sign + consonant, e.g. कश्िचद्): `fix_conjuncts()` in three builders, guarded by a test (Round AN).
- The dataset breaks each verse into quarter-lines, sometimes mid-word; joins without a space are decided from Besant's own Sanskrit (14 found).
- **A second GitHub copy of Besant (ArunaSivaram/Samvad) is probably another edition**: do not use it as a referee for the 4th-edition text.
- Wikisource's pages carry malformed verse markers (17.19 and 18.14); the verse numbers come from the Devanagari numerals instead.
- Android has no guaranteed Sanskrit voice and voice data is installed per language; the speech plan tries `sa` then `hi`.
- Do not `get_text(' ')` on HTML where page breaks split words; `get_text('')`.

---
## 7. Architecture of Hinduism content and languages (read this before touching it)
- **Daily verses** = Room table `verses` (religion 1: 224 rows after Round AP, ids 1101 to 1324). Rows 1101-1146 are Arnold's *Song Celestial* passages (English = Arnold; Sanskrit and a "· Gita 2.47-48" reference added in Round AA); rows 1147-1195 are the first 49 Gita verses; 1196-1241 the 46 of batch 2, 1242-1284 the 43 of batch 3, 1285-1324 the 40 of batch 4. Content file `hinduism_en.json` is **version 7**. `ContentMigrationManager` only INSERTS new ids and, when the file version rises, refreshes `originalText` and `sourceReference` of installed rows (`VerseDao.refreshOriginalAndReference`); it never touches translated text, ids, days or categories.
- **Canonical verse key** = `chapter.verse`, standard numbering (`GitaRefs.keysOf(sourceReference)`; `referenceOf`).
- **Gita corpus** `assets/gita/gita_corpus.json` (18 chapters, 701 passages: key, label, speaker, Sanskrit only) and **translation packs** `assets/gita/tr/<id>.json` + `index.json`: `en-besant-1922` (701), `en-dailydivine` and `hi-dailydivine` (our plain-words meanings; 178 each after Round AP). A pack has language, kind (translation | plain-words), title, translator, licence, credit, status (published|draft), origin (public-domain-text | original-work), reviewedBy, priority, verses. A new language is a new pack file.
- **Resolver** (`domain/TranslationResolver`): published packs only; the wanted language's packs by priority; else the English packs with `usedFallback = true` (the reader shows "Hindi meaning not yet available for this verse. Showing English."); `textFor(keys, lang, packs)` needs ALL verses of a passage; `credits()` is generated from the packs.
- **`VerseLocalizer`** (data/content): shows a row in the chosen language through the packs (replaces text, language AND reference line, so credit lines name the right author). **`DailyRotation`**: English = every row (identical to the old `day mod total`); another language = only rows whose verses all have that language, each verse set once; Hindi coverage now larger (recompute: rows whose verses all have Hindi). **Pinned pick**: DataStore `daily_pin_key` ("epochDay|religionId|language") + `daily_pin_verse_id` in `VerseRepository.getDailyVerse`, so an update cannot change a day's verse mid-day.
- **Settings > Language**: options from `LanguageSupport.PACK_LANGUAGES` (Hinduism -> hi), kept in step with the packs by `LanguageSupportMatchesPacksTest`.
- **Gita reader**: Library > Browse shows a "Bhagavad Gita, 700 verses" card for Hinduism; route `gita`; `GitaReaderScreen/ViewModel`, `GitaReaderRepository`, `TranslationRepository` (async) and `TranslationPackLoader` (blocking, used by the localizer); search box with `GitaSearch` (verse number, or words in Sanskrit/speaker/language text/English).
- **Read aloud**: `VerseSpeech.plan` = Sanskrit first (candidate voices `sa`, then `hi`), then the meaning in the verse's language; `TTSManager.speakParts` (generation counter, pause between parts); results STARTED / SANSKRIT_SKIPPED / ENGINE_NOT_READY / LANGUAGE_UNAVAILABLE; a dialog with "Open settings" (`VoiceSettings`) replaces the old Toast.
- **Builders, run in this order:** `build_gita_reader.py /path/to/gita/data/verse.json` (corpus + packs; reads `gita_pilot.json` and every `gita_batch*.json`), then `build_hinduism_gita.py` (rows; appends batches after the frozen rows). `extract_arnold_sanskrit.py` only when the Arnold map changes. Get the dataset with `git clone --depth 1 https://github.com/gita/gita.git` (file `data/verse.json`, Unlicense; ONLY its Sanskrit is used).
- **Other UI facts:** theme setting System/Light/Dark (`ThemeMode`); daily wallpaper (alarm + WorkManager + also refreshed when an alarm rings; retry after failure; "Turn off and reset to default"); Home verse card shows Sanskrit above the meaning; credits line `VerseAttribution`; `VerseDisplayRules.quote` (no English quotes around Devanagari); `PoemText` hanging indent; `BatteryGuidance` (Xiaomi/Samsung extra steps).

---
## 8. Round log (each has a CHECKLIST entry)
| Rounds | What |
|---|---|
| A to P | (from v4) alarm safety and behaviour, empty traditions disabled, responsive layouts, UI polish, onboarding language step, string resources step 1, share Story format, journal editing |
| Q | Christianity 79 -> 357 KJV passages (frozen v1 hash, `CategoryDao` REPLACE, `ContentIntegrityTest`) |
| R | 49 Gita verses with Sanskrit in Hinduism (own meanings reviewed by the owner); Sanskrit on the Home card |
| S, T, V | wallpaper: refresh when an alarm rings; "turn off and reset to default"; retry after a failed run |
| U | Settings language choice (Hindi for Hinduism), first as an overlay (later replaced) |
| W, X | fixes from the owner's screenshots; Gita credit line; no English quotes on Devanagari; streak chip; alarm warning only once an alarm exists |
| Y, AG | credits/website/listing updated; free-source research; Besant download script |
| Z | read aloud: Sanskrit first then the meaning; Sanskrit on share image, wallpaper and Library |
| AA | the 46 Arnold passages mapped to Sanskrit; chapter-13 numbering fix (13.28 -> 13.27); safe refresh of Sanskrit/reference on installed phones |
| AB, AC | shared poem text, two-letter badges; theme setting; compact alarm warning; ring preview cut at word boundary; single credit line |
| AD | CI hotfix (apostrophe in a string) + `check_string_resources.py` in CI |
| AE, AJ | content expansion plan; Hinduism multi-language design |
| AF | Islam 34 -> 175 (Pickthall, by reference from github.com/Kristories/quran) |
| AH, AI | Besant parsed (701 passages); the Gita reader screen |
| AK, AL, AM | corpus + packs + resolver; daily verse on packs, rotation, pinned pick; voice chain and dialog, reader search, translator names |
| AN | 26 Sanskrit spelling fixes; batch 2 of 46 meanings (English + Hindi); content version 5 |
| AO | batch 3: 43 meanings; content version 6 (chapters 2-18, categories 111-114) |
| **AP** | **batch 4: 40 meanings; content version 7; test count 138 -> 178. Pushed 2026-12-13. Batches 2, 3 and 4 are NOT reviewed by the owner (`gita_batch3_review.md`, `gita_batch4_review.md` in the repo root; batch 2's was delivered earlier); CI result unknown** |

---
## 9. Content state and provenance
| Tradition | Rows | Source and licence | Notes |
|---|---|---|---|
| Hinduism | 224 (v7) | Sanskrit: gita/gita (Unlicense) - Sanskrit only. English: Besant 1922 (public domain; Wikisource transcription CC BY-SA 4.0, credit "English Wikisource, Bhagavad-Gita (Besant 4th)"); Arnold 1885 (PD); plain-words meanings written by us and reviewed by the owner | Hindi meanings only ours (178 verses). **Gandhi's *Anasakti Yoga* NOT used**: public domain in India, probably still protected in the US to 2044 (URAA restoration). 37 Besant readings still unchecked against the scan (`besant_proofread_list.md`); 5 certain typos auto-fixed in the reader builder |
| Christianity | 357 (v2) | KJV by reference (aruljohn/Bible-kjv) | World English Bible (public domain, modern) is the modern option, not used |
| Islam | 175 (v2) | Pickthall 1930 (US public domain since 2026) by reference from Kristories/quran | selection is mine: **needs a Muslim reviewer** (`islam_selection_review.md` delivered) |
| Buddhism | 57 (v1) | Müller 1881, hand-copied, never spot-checked | rebuild planned from **SuttaCentral Bhikkhu Sujato's translations, CC0** (verified in the repo licence, modern English, fetchable from GitHub `suttacentral/bilara-data`): PAUSED by the owner's Hinduism-only decision |
| Sikhism, Judaism, Spiritual | 0 | candidate sources in `CONTENT_EXPANSION_PLAN.md` | still shown as "Coming soon"; plan was to hide empty traditions at launch (never answered) |
- Do not use: Access to Insight translations (free but copyrighted, some non-commercial), the vedicscriptures GPL dataset, Gita Press / Ramsukhdas / Sivananda texts (copyright), "CC0" labels that uploaders put on others' scans.
- **Never write scripture** except the Gita plain-words meanings (the owner reads Hindi and reviews them). Everything else is pulled by reference from a verified text.

---
## 10. Research worth remembering
- Market: faith apps are growing (Hallow about $40M 2025, Gen Z driven, AI and audio features); typical retention 25% / 8% / 4% at day 1 / 7 / 30; indie devotional apps earn little; India banner ads about $0.10-0.50 per thousand; freemium conversion about 2% (1.4% India). The strict review rated DailyDivine a quiet, private niche app, not on the audio/AI/community money trends; its edge is privacy, multi-faith, alarm + verse, Sanskrit with meanings.
- Competitor *Sanatan App* (com.duolop.sanatan, 10M+ downloads): bhajan/aarti audio, mantras, ringtones, AI status videos, films, live wallpapers, rashifal, virtual mandir, scriptures; subscription for everything (₹99/week, ₹299/month, ₹1,999/year), many billing complaints; collects and shares IDs. Not decompiled (and should not be). Lesson: do not compete on media; compete on trust, privacy and text quality.
- Google speech service languages for reading text aloud include Hindi, Tamil, Telugu, Marathi, Gujarati, Kannada, Malayalam, Bengali, Odia, Punjabi; Sanskrit support is uncertain; voice data is installed per language.
- URAA: foreign works protected in their home country on 1 Jan 1996 had US copyright restored for 95 years from publication; works published before 1931 are not affected.

---
## 11. Open items, in priority order
1. **Ask the owner:** did Android CI go green for the current `main` (AM to AP)? Did the website update (`daily-divine_site_update2.zip`) get pushed? Any device findings?
2. **Owner reviews pending:** `gita_batch2_review.md`, `gita_batch3_review.md`, `gita_batch4_review.md` (46 + 43 + 40 meanings, Hindi first; close looks: 12.16 and 14.25 share one clause, 3.16, 13.28, 4.19); `arnold_sanskrit_review.md` (the Arnold-to-Sanskrit map, never returned); `besant_proofread_list.md` (scan checks, only for verses the app shows); `islam_selection_review.md` (needs a Muslim reviewer).
3. **Device checks never done:** Gita reader (chapter list, long chapters, search), Hindi in the reader (fallback note), the voice dialog and whether `com.android.settings.TTS_SETTINGS` opens on HyperOS, dark mode, onboarding, alarm ring on time over several mornings, wallpaper over several days, the signed R8 **release** build (never run), TalkBack, notifications.
4. **Hinduism content growth** (the real limit): more batches of about 40 verses (Hindi coverage is 178 of 700 verses after AP). Prefer waiting for review marks and CI before writing batch 5. Candidates left: chapters 1, 10, 11, 13, 14, 15, 16, 17 and 18 are still thin; skip battlefield-killing lines (2.21, 2.37, 3.30), 3.35, 9.32 and 18.45-18.48 unless the owner asks, then other languages one legal source each. Also possible later: Hanuman Chalisa/aarti text and a festival calendar from public-domain sources (the hindi-library project lists a 1925 Ramcharitmanas with Hindi explanation tagged public domain on Wikisource: unverified).
5. UI leftovers: Library category badges, History grouped by month, alarm delete undo, share chooser spacing, ring screen without Sanskrit/reference, version still 0.0.11 (set 1.0.0 at release).
6. Play Console: not started (account, signing key and GitHub secrets from `play-store/RELEASE.md`, listing, content rating, Data safety, exact-alarm and full-screen declarations with a 20-30 s demo video, internal test, then closed test with 12+ testers for 14 days). Decide whether to hide empty traditions at launch.
7. Later: Buddhism rebuild from SuttaCentral (CC0), Islam reviewer, premium tier and the policy changes it needs, widget, festival data, toolchain upgrade (own round).

## 12. Mistake log (do not repeat)
Earlier: wrong status claims; property declared after `init`; new DAO method breaking test fakes; partial copy lists; placeholder zips; long-delay WorkManager; trusting "PendingIntent exists"; scripted edit failing halfway; ending turns without text; assuming hand-copied texts are verified; `enableEdgeToEdge()` before the splash; nested Scaffolds; reserved-word resource keys.
This period: an unescaped apostrophe in a string resource broke CI (XML parse cannot see it; use `check_string_resources.py`); a mislabelled Gita verse number (13.28) from trusting the dataset's numbering; 26 dataset Sanskrit spelling slips shipped unnoticed; two parser bugs (first Sanskrit line lost; spaces inside words split by page breaks) found only by cross-checking against a second source; treating a second Besant copy as a referee when it was another edition; website edits applied to the wrong repo and never pushed; a finished round lost to a sandbox reset because a `cd && python` chain failed silently; claiming a fix before checking the PRD; stacking many unbuilt rounds (the owner was asked to run CI before more was built).

## 13. First actions for the new session
1. Fresh-clone `main`; read the last CHECKLIST entries and `HINDUISM_MULTILANGUAGE_DESIGN.md`; run the section 4 sweeps for a baseline.
2. Ask the owner ONE message: CI/device result of Rounds AM and AN, whether the website update was pushed, and the review files from item 11.2 (a one-line "your call" is fine).
3. If Round AN is not yet applied, re-deliver it from `/mnt/user-data/outputs` if it is still there; otherwise redo it from `tools/gita/gita_batch2.json` (in the repo only after AN is pushed) or from the CHECKLIST entry.
4. Continue with section 11, one verified, logged, zipped round at a time.
5. Content tip learned in Round AP: before choosing a verse, compare the STANDARD ref against what the builders use (`build_gita_reader.py` rejects duplicates with an assertion); the pilot file stores chapter-13 verses under the dataset's shifted numbers, so raw JSON refs mislead. Also `/tmp/show.py`-style helper: print Sanskrit from `assets/gita/gita_corpus.json` and Besant from `tools/gita/besant_1922.json` (chapter 13: Besant number = standard + 1).
