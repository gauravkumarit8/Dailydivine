# DailyDivine: premium tier plan (v1, 2026-12-18)

**Status: PLAN ONLY. No billing code exists, and none may be written before phase 1 (policy and checks) is done.**
Decision taken with the owner (2026-12): **no server and no accounts.** The app stays offline; a paid unlock is bought through Google Play Billing and remembered on the phone. See "Why no server" at the end.

## 1. Principles (keep these true)
1. The core stays free forever: daily verse, prayer alarm, wallpaper, Gita reader, all content, Hindi meanings, journal, favourites, history, reading aloud. Putting scripture or the alarm behind a paywall would hurt trust, and trust and privacy are the app's edge.
2. Premium sells **extras that cost the owner effort**, never access to the faith content itself.
3. No ads, ever, on the alarm screen or the wallpaper (existing decision). Optional rewarded ads are NOT part of this plan.
4. No dark patterns: no countdown timers, no hidden auto-renew, no guilt text. Price and terms shown before any purchase.
5. Nothing leaves the phone except what Google Play Billing itself does.

## 2. What goes in premium (proposal, owner to confirm)
| Feature | Exists? | Effort | Note |
|---|---|---|---|
| Journal export (a file the user saves: text or PDF) | no | small | the "backup" story without a server |
| Extra wallpaper and share-card styles / more themes | partly (theme mode only) | medium | purely visual |
| Home-screen widget (verse of the day) | no | medium | |
| Extra alarm tones | partly | small | licensing of any new audio must be checked (public domain or own recording) |
| Supporter badge ("thank you" screen) | no | tiny | optional |

Not premium: anything that is content, Hindi, reading aloud, or the number of alarms.

## 3. Pricing model (hypotheses to test, not facts)
- **One-time unlock** ("DailyDivine Plus", a Play in-app product), not a subscription. Google's rule is that subscriptions must give sustained, recurring value and may not disguise one-time benefits; a bundle of static extras is a one-time product. It also matches the app's trust position against competitors that sell weekly subscriptions.
- Price: start low for India (owner to choose; compare local prices in Play Console, which can set a price per country). Review after 60 to 90 days of real data.
- Expectation check (from CONTENT/market research in the handoff): freemium conversion is about 2% (1.4% India); with a small user base the income will be small. Treat premium as a way to cover costs, not a business plan.

## 4. Technical design (no server)
- Dependency: Play Billing Library (KTX). **The repo's own check notes that Play requires Billing 8.0 or newer: confirm the current minimum version on the day of implementation.**
- `billing/BillingRepository` (Hilt singleton): connects, loads the one product's details, starts the purchase flow, handles `PurchasesUpdatedListener`, **acknowledges** the purchase (otherwise Play refunds it after 3 days), and on every app start calls `queryPurchasesAsync` so a reinstall or a new phone restores the unlock for the same Google account.
- `domain/Entitlement` (DataStore key `plus_unlocked`, plus a timestamp of the last Play confirmation). Features read `entitlement.isPlus: Flow<Boolean>`. If Play cannot be reached, keep the last known state (never lock a paying user out because they are offline).
- UI: Settings > "DailyDivine Plus" screen: what is included, the price from Play (never hard-coded), Buy and Restore buttons, plain text that it is a one-time purchase handled by Google Play. Extras show a small "Plus" tag and open that screen.
- **Known limit:** with no server there is no server-side purchase check, so a rooted phone with a modified app could fake the unlock. For a low-priced cosmetic bundle this is accepted. Server-side verification can be added later only if abuse is seen.
- Tests: pure-Kotlin tests for the entitlement rules (offline keeps state, restore sets state, refund clears it); the billing flow itself can only be tested with Play license testers on an uploaded build.

## 5. The one technical risk to settle first (phase 1 spike)
The privacy policy, the Data safety answers and the release checks say **no INTERNET permission**. Play Billing talks to the Play Store app on the phone, so the app itself should not need INTERNET. But the library adds the permission `com.android.vending.BILLING`, which `check_merged_manifest.py` currently forbids. The spike must show in a real CI build that (a) the merged manifest has BILLING and still no INTERNET, (b) R8 and resource shrinking are fine. If INTERNET shows up through a dependency, stop and report; do not remove it with a manifest override without testing a purchase.

## 6. Policy and paperwork (phase 1, BEFORE any code)
1. `docs/privacy.html` (and the mirror/website repo): add that an optional one-time purchase is processed by Google Play, that the app receives no name, e-mail or payment details, and that the unlock state is stored only on the phone.
2. `play-store/DATA_SAFETY_AND_DECLARATIONS.md` and the Data safety form: re-check each data type with the Play Console help (purchase history in particular); do not assume.
3. `play-store/LISTING.md`: Google requires the listing to say clearly that payment is required for the paid features, so list exactly what Plus contains and that it is optional.
4. `tools/check_release_readiness.py` and `tools/check_merged_manifest.py`: allow the Billing library and `com.android.vending.BILLING` (and only that), keep INTERNET and the advertising ID forbidden.
5. Terms page: refund and restore text (Google handles refunds; the owner may refund directly).

## 7. Phases
| Phase | Content | Needs from the owner |
|---|---|---|
| 0 | confirm features, price model and rough price (section 2 and 3) | answers |
| 1 | paperwork and checks (section 6) + the manifest spike (section 5) | push, run CI, send the log |
| 2 | Plus screen, entitlement, billing repository (no extras yet), behind a build flag | none |
| 3 | the extras, easiest first: journal export, then themes/wallpaper styles, then widget | review of the look |
| 4 | Play Console: create the in-app product, add license testers, upload to the internal track, buy and refund on a real phone | Play Console account (not yet created) and signing key |
| 5 | release; watch crash and refund reports; adjust | |

**Order against the rest of the launch:** the Play account, signing key, Data safety, exact-alarm declaration and the closed test (12+ testers for 14 days) come first and do not depend on premium. Phase 4 needs the account anyway. A sensible path is: launch free, 100% offline, as planned; add Plus in a later update once real users exist.

## 8. Why no server (summary of the decision)
- The content is a few MB of text and ships in the app; more content = more JSON in an update.
- A server plus login would break the privacy promises (no INTERNET, nothing leaves the device), force an account-deletion flow in the app and on the web (Play rule for any app that lets users create an account, even if free users never log in), and make the owner the keeper of people's religious writing (security and data-protection duty).
- A paid unlock does not need a login: Play Billing restores it from the Google account.
- Revisit only for cross-device journal sync, content updates without an app update, or user-submitted content; each would be its own release with a full policy review.
