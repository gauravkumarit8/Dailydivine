# Hinduism: Sanskrit plus translations in other languages (design, 2026-11-27)

Decision by the owner: work on Hinduism only for now; every other tradition is paused.
Goal: for Hinduism, always show the Sanskrit, with the translation in the language the user chose (Hindi first, others later),
in a way that stays correct as content and languages grow.

## 1. What exists today (verified in the code)

| Part | How it works now | Weakness |
|---|---|---|
| Daily verses (Room `verses`) | 95 Hinduism rows: 46 Arnold passages, 49 Gita verses. English in `translatedText`, Sanskrit in `originalText` | one text per row; no notion of "this verse in Hindi" |
| Hindi | `VerseLocalizer` overlay (`assets/content_overlays/hinduism_hi.json`), keyed by verse id; daily verse picks from a block of consecutive day numbers | Hindi exists for 49 of 95 daily verses and 49 of 700 Gita verses; the overlay is Hinduism+Hindi only, works only for the Gita rows, and assumes consecutive day numbers |
| Gita reader (`assets/gita/gita_reader.json`) | 701 passages: Sanskrit, Besant English, and two hard-wired fields `meaningEn`, `meaningHi` | a third language means new fields in the model, the builder and the screen |
| Language setting | `LanguageSupport` derives options from `VerseLocalizer.OVERLAY_ASSETS` | one overlay per (religion, language) |
| Daily pick | `day mod total` | changes when the list grows, even mid-day after an update |
| Read aloud | Sanskrit by a Hindi voice, then the meaning; skips a part with no voice | no way to install a missing voice |
| Credits | static text in code and on the website | can drift from what is really shipped |
| Search | SQL `LIKE` over the English text and the Sanskrit | Hindi text cannot be found |

The same Gita verse can therefore exist in three places (an Arnold row, a Gita row, a reader passage) with three separate texts.

## 2. The stable design (evolve, do not rewrite)

**Principle: separate three things.** (a) what the verse is: a canonical key plus the Sanskrit; (b) how it is rendered in a language: translation packs; (c) which verses are featured each day: a curated rotation.

1. **Canonical key.** Every Gita verse is `chapter.verse` in the standard 700-verse numbering (`2.47`). The Arnold rows already map to keys (their reference ends "· Gita 2.47"); the Gita rows say "Bhagavad Gita 2.47". This key is the single identity across the daily list, the reader, favourites and journal links.
2. **Translation packs.** One file per translation: `assets/gita/tr/<id>.json`.
   `{ "id": "hi-dailydivine", "language": "hi", "kind": "plain-words", "translator": "...", "license": "...", "credit": "text shown to the user", "status": "published", "reviewedBy": "...", "verses": { "2.47": "..." } }`
   Today's packs: `en-besant-1922` (700 verses), `en-dailydivine` (49), `hi-dailydivine` (49). A new language is a new file, with no code change and no new fields.
3. **Resolver with a fallback chain.** For the user's language: the pack(s) for that language, then English, then nothing; the Sanskrit is always shown. When the chosen language has no text for a verse, the screen shows the English fallback with a small note ("Hindi meaning not yet available"), never a blank.
4. **Daily verse.** A curated, append-only rotation list of keys (`hinduism_daily.json`). The pick for a language uses only verses that have a text in that language, so a Hindi reader sees Hindi every day, and coverage growth widens the rotation. Today's pick is pinned (date and key stored in DataStore at first display), so an update can never change the verse mid-day, and the sequence does not jump on release day.
5. **Generalise `VerseLocalizer`.** Look up the verse's key and read the active pack, instead of a hard-wired overlay file. Result: Arnold rows gain Hindi as soon as the pack has it, the Gita reader and the daily verse read the same packs, and a new language needs no new Kotlin.
6. **Credits generated from pack metadata.** The reader footer and the in-app credits list the `credit` of each pack that is shown or available, so they cannot drift from the data. (The website still needs its own update.)
7. **Quality gates in CI.** A test over every pack: published packs must have license, credit, translator, reviewer and `status`; every key exists in the corpus; no empty text; coverage is printed so we see it grow.

## 3. What must improve (honest list)

1. **Hindi coverage is the real limit: 49 of 700 verses (7%).** Everything above only matters if the content grows. Ways to grow, safest first:
   - our own plain-words meanings, in reviewed batches of about 45 (the owner reviewed the first 50 in one sitting). Realistic aim before launch: 200 to 250 of the best-known verses;
   - Gandhi's *Anasakti Yoga* (Hindi, from Hindi Wikisource): public domain in India; in the US it may still be protected, so it needs legal advice before shipping to Play Store worldwide, and its transcription is unproofread with 6 verses missing;
   - written permission from a publisher (Gita Press, Divine Life Society): possible but slow.
2. **Duplicated verses** (Arnold row, Gita row, reader passage): fix by the canonical key (point 1 of the design). No change to Room ids.
3. **Daily sequence stability**: the pinning in point 4.
4. **Voices**: show a clear "Install the Hindi voice" action (opens the phone's text-to-speech settings) when a voice is missing, and say plainly that Sanskrit is read by a Hindi voice.
5. **Search**: add an in-memory search over the active pack for the 700-verse reader (cheap); the Room search keeps English and Sanskrit.
6. **Scripts and fonts**: Devanagari renders correctly on the test phone (card, share image, wallpaper). For Tamil, Bengali and others, test on a real phone before promising them; no font needs to be bundled unless a device fails.
7. **Per-pack attribution in the UI**: "Hindi: DailyDivine" now; the translator's name when a third-party pack is added.
8. **Proofreading debt**: about 37 Besant readings are unchecked against the scan.

## 4. Languages beyond Hindi: what is known

- Sources must be found language by language. Leads (not verified, not downloaded): a Tamil Gita translation by Sir Ponnampalam Ramanathan (first published 1914), Subramania Bharati (died 1921), older Gujarati/Marathi/Bengali translations. Each needs: legal status in India and the US, a digital text, and a proofread.
- If no legal source exists for a language, the fallback rule still gives that reader the Sanskrit plus English, which is honest.

## 5. Proposed order

- **Phase 1 (foundation, 3 rounds):** packs and registry; `VerseLocalizer` on packs and keys; pinned daily verse; reader on packs with fallback note and generated credits; CI test over packs. No new content needed.
- **Phase 2 (Hindi coverage):** reviewed batches of about 45 verses, with coverage-aware rotation.
- **Phase 3 (next languages):** by priority and source availability.

## 6. Decisions needed
1. Approve the design (packs plus keys plus resolver, evolving the current code)?
2. Hindi strategy: our own reviewed batches, Gandhi's *Anasakti Yoga* after legal advice, or both?
3. Which languages after Hindi, in what order?
4. When the chosen language has no text for a verse: show English with a small note (recommended), or hide that verse from the daily rotation (default for the daily verse)?

## 7. Decisions taken and research notes (2026-11-30)

The owner said: "you decide and start". Defaults taken, and logged in CHECKLIST.md:
1. The design above is adopted (packs, canonical key, resolver with English fallback, curated rotation, pinned daily pick).
2. Hindi grows only through our own reviewed batches. Gandhi's *Anasakti Yoga* is NOT used (see the copyright note below).
3. When the chosen language has no text for a verse: the reader shows English with a plain note; the daily verse (Round AL) will choose only verses that have the chosen language.
4. Languages after Hindi: decided later, after Hindi coverage is useful; each needs a legal source first.

Research that shaped this:
- **Voices.** Google's speech service lists Hindi, Gujarati, Kannada, Malayalam, Marathi, Tamil, Telugu, Bengali (India), Odia, Punjabi, Urdu and others; one list also shows Sanskrit, but it does not say whether that is for reading text aloud or for recognising speech. Voice data has to be installed per language. So the app asks the phone at run time (try a Sanskrit voice, then a Hindi voice) and must help the user install a missing voice (Round AM).
- **US copyright for older Indian works.** The URAA (1996) restored US copyright for foreign works from Berne/WTO countries that were still protected in their home country on 1 January 1996, for 95 years from first publication; works published before 1 January 1931 are never affected. Gandhi died in 1948 and India's term then ran at least to 1998, so a 1949 Hindi edition was protected on the URAA date and is likely protected in the US until 2044; its unnamed translator may have rights of their own. Besant (1922) is safe in the US. This is my reading of the sources, not legal advice.
- **Why not a bigger framework.** Scripture apps use OSIS/USX/SWORD-style modules with per-module licence metadata. For one tradition and a handful of translations, a small JSON pack with the same kind of metadata gives the same safety (licence, credit, review status) without the weight.

## 8. Status
- Round AK (done): corpus plus translation packs, resolver with English fallback, reader on packs, credits from packs, tests.
- Round AL (done): the daily verse and the Arnold passages read the same packs through the Gita key (`GitaRefs`); the rotation offers only rows that have the chosen language (`DailyRotation`, 54 of 95 rows in Hindi, each verse set once); today's pick is pinned; a localized Arnold row takes the plain "Bhagavad Gita x.y" reference so the credit names the right author; the old overlay file and its code are gone; `LanguageSupport` is checked against the packs by a test.
- Round AM (done): voice chain (a Sanskrit voice, then Hindi) with an "Open settings" dialog when a voice is missing; search inside the reader; the translator named on plain-words texts.
- Next: Hindi growth in reviewed batches of about 45 verses (the real limit), then other languages one legal source at a time.
