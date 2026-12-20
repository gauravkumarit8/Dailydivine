# Bhagavad Gita: completion plan (2026-12-20)

Owner decision: finish the Gita content for all verses and all languages BEFORE the premium tier. This file says what "complete" means, what is done, and what each language needs. Update the table after every round.

## 1. What is already complete
- The reader: all 18 chapters, 701 passages, Sanskrit (gita/gita, Unlicense) and Besant's 1922 English for every passage, with search and read-aloud.

## 2. Plain-words meanings in English and Hindi (our own, reviewed by the owner)
Done after Round AZ: **349 of 701** passages (batches 1 to 8). Remaining: **352**, of which one is left out on purpose (3.35, "own duty" can be misread as "stay in your own religion"), so **351 to write**, about 6 more batches of about 55.

| Chapter | Passages | Still without a meaning |
|---|---|---|
| 1 | 47 | 47 |
| 2 | 72 | 0 (done in batch 6) |
| 3 | 43 | 1 (3.35, left out on purpose) |
| 4 | 42 | 0 (done in batch 7) |
| 5 | 29 | 0 (done in batch 8) |
| 6 | 47 | 0 (done in batch 8) |
| 7 | 30 | 0 (done in batch 8) |
| 8 | 28 | 21 |
| 9 | 34 | 23 |
| 10 | 42 | 36 |
| 11 | 55 | 53 |
| 12 | 20 | 6 |
| 13 | 35 | 28 |
| 14 | 27 | 22 |
| 15 | 20 | 14 |
| 16 | 24 | 18 |
| 17 | 28 | 24 |
| 18 | 78 | 59 |

Rules for the rest:
- A meaning may be **reader only** (`"daily": false` in the batch file): it appears in the Gita reader and in all packs but does not become a daily verse. Use it for the battle setting (chapter 1, the lists of warriors and conch shells), arguments about fighting, long lists (the manifestations in chapter 10, the cosmic vision in chapter 11), questions, and lines that can be misread standing alone. Daily verses stay the ones that read well on a wallpaper.
- Candidates are taken from a list generated from the built pack (`assets/gita/tr/en-dailydivine.json`), never from memory (this caused duplicates three times; the builder's duplicate check catches them).
- Each batch ships with a review file, Hindi first. Unreviewed so far: batches 2 to 8.

## 3. Other languages
The menus stay English; only the verses can appear in another language (owner decision). A language is one more pack file (`assets/gita/tr/<id>.json` plus `index.json` and `LanguageSupport`), so the code work per language is small. **The work is the text.**

A language can be added only if BOTH are true:
1. **A legal source.** Either a full public-domain translation (published before 1931, or the translator died long enough ago, and the US status is checked), or meanings written fresh by a person who is paid or volunteers and who signs the work over under a licence we can ship. Machine translation is not accepted as the text of scripture.
2. **A native-speaker reviewer** who checks every verse, as the owner does for Hindi. Without a reviewer the language is not published, only kept as a draft pack (`status: draft` is already supported and is never shown).

Leads to CHECK, none verified, none to be used before checking the licence and the US status: a Tamil translation by Subramania Bharati (died 1921); Marathi: the Jnaneshwari is a 13th-century commentary, not a verse-by-verse translation; Gujarati: Gandhi's Anasakti Yoga is NOT usable (see CONTENT_SOURCES). Gita Press, Sivananda, Ramsukhdas, ISKCON texts and Access to Insight stay excluded. The Sanskrit itself can also be shown in other scripts by an automatic script conversion (a transliteration, not a translation); that is a possible low-risk step for Tamil, Telugu, Kannada, Malayalam, Bengali, Gujarati, Odia and Punjabi readers, but it needs the same native-reader check for typesetting (conjunct letters).

What I need from the owner for each extra language: do you have a reviewer, and which language first? Without that answer the plan stops at Hindi.

## 4. Order of work
1. Finish English + Hindi meanings: chapters 1 and 8 to 18 remain (next: 8 and 9, then 10 and 11, 12 to 14, 15 to 17, 18, and chapter 1 last), with review files.
2. Owner reviews in batches; fixes are applied in one pass.
3. Per-language research (source and reviewer) once the owner names the languages.
4. Then the premium tier (PREMIUM_TIER_PLAN.md).
