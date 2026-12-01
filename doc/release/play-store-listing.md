# VAJRAX — Google Play release plan and Console data (v1.0: offline + ads)

Single source for the first Play release of **VAJRAX** (`com.vajrax.android`): what ships, what still blocks upload, how ads are added, and every Play Console answer.
Checked on **30 Nov 2026** against commit `398289b` (branch `development`); the code fixes for B1–B5 and F1, F3–F5 were made the same day on top of it (see "Status" in section 1). The full rule-by-rule audit is in `doc/release/play-store-audit-report.md`.

**Play Store readiness: 5 / 10 at `398289b` → 7 / 10 with the code fixes.** What is left is owner work: real AdMob IDs, the upload key, screenshots and the feature graphic, hosting the policy and `app-ads.txt`, and a device smoke test of the minified build (section 12).

---

## 0. Release scope (v1.0)

| Item | v1.0 decision |
|---|---|
| Accounts, cloud sync, web app | **Off.** `vajrax.api.url` is not set for release, so `ApiConfig` is absent and the account UI is hidden. Do not declare account creation. |
| Habit data | Local only (SQLDelight, app-private storage, Android backup rules). JSON export goes only to a file the user picks. |
| Ads | **Google AdMob only.** Anchored adaptive banners on Today and Report, one capped interstitial after starting a routine from Discover, and an optional rewarded ad whose reward is real (24 h ad-free). No app-open or native ads in v1. |
| Consent | **Google UMP** (User Messaging Platform) consent before any ad request; "Privacy & ads" entry in Profile. |
| Crash reports | Firebase Crashlytics: starts only after the Welcome notice, Profile › Crash reports switch, never in debug builds. |
| Analytics | **Removed** (Firebase Analytics dependency and calls deleted). AdMob and Play Console report revenue, installs and retention. |
| Feedback | Firestore feedback form **kept** (user-initiated; email + message). Create-only rules with field and size checks are in `firebase/firestore.rules` (`global-release.md` § 4 item 8); the owner deploys them. |
| Supabase / AI code | Removed, with every other unreachable screen and its code (2026-12-01). |

---

## 1. Release blockers (fix before the first upload)

| # | Blocker | Where | Fix |
|---|---|---|---|
| B1 | The in-app privacy policy and the website say **"There are no ads, analytics or trackers"** and "nothing is sent". The app runs AdMob, Crashlytics, Analytics and Firestore. | `shared/.../legal/LegalTexts.kt:38,45,79-83,128`; `doc/legal/privacy-policy.md:12`; `web/site/index.html` ("No ads. No tracking."); site build renders `doc/legal/*` (`server/build.gradle.kts:119-124`) | Keep **one** policy. Merge `doc/website/privacy-policy.md` into `doc/legal/privacy-policy.md` (the file the site build and `LegalTextsMatchPublicCopiesTest` use), regenerate `LegalTexts.kt`, and remove "No ads / No tracking" from `web/site/*`. Reword "Stays on this device" (Welcome) and "Offline · on this device" (Profile) so they only cover habit data. |
| B2 | Ads, Analytics and Crashlytics start in `Application.onCreate` before any notice or consent. There is no UMP/CMP, so the EEA/UK consent requirement is not met. The SDKs also start on boot and widget wake-ups. | `androidApp/.../VajraApplication.kt:43-48` | Follow section 2.2: UMP first, then `MobileAds.initialize`; Crashlytics/Analytics collection off in the manifest and turned on after the Welcome notice. |
| B3 | The rewarded ad promises "today's focus boost". Nothing is unlocked; the reward only shows a snackbar. The tile is framed as "Support VAJRAX". | `TodayScreen.kt:68-77`; `composeResources/values/strings.xml:464-467` | Make the reward real: **24 h without the banner** (store `adFreeUntil`, hide `AdBanner` while active). Rename the tile to "Ad-free day". Or remove the rewarded ad from v1. |
| B4 | A release build ships **Google's test AdMob IDs**. The merged manifest has App ID `ca-app-pub-3940256099942544~3347511713`, and the release `BuildConfig.ADMOB_*` values are `""`, so they fall back to test units. The result is zero revenue and an AdMob policy problem. | `androidApp/build.gradle.kts:83,117-118`; `shared/src/androidMain/.../ads/AdMobConfig.kt:14-18` | Set the real IDs (section 2.4) and make `bundleRelease` fail when any of them is missing or is a test ID. |
| B5 | The release AAB/APK is **unsigned**. The release machine has no upload keystore. | `androidApp/build.gradle.kts:45-63,86-95` | Create an upload key outside the repo, supply it through `keystore.properties` or `VAJRAX_*` env vars, enrol in Play App Signing, and make `bundleRelease` fail when signing is missing. |
| B6 | **No feature graphic and no screenshots exist.** `doc/VajraXScreen/*.png` are design mock-ups (393×852, with clipped text and no ad), so they cannot be used. | — | Capture 2–8 phone screenshots (9:16) from the minified release build with the banner visible, plus 7" and 10" tablet shots. Make a 1024×500 feature graphic. |
| B7 | The privacy policy URL is not hosted. The site's support e-mail and Play link are still `SET at release` placeholders. | `web/site/support.html:38`, `web/site/index.html:34` | Host the fixed policy at a stable public URL (static hosting is enough, no server needed). Put `app-ads.txt` at the root of the same domain. Fill in the placeholders. |

**Status (30 Nov 2026, uncommitted on `development`):**

| # | Status | What changed |
|---|---|---|
| B1 | **Fixed** | One policy: `doc/legal/privacy-policy.md` (effective 30 Nov 2026) covers AdMob, UMP consent, Crashlytics, Firestore feedback, retention and rights; `LegalTexts.kt` regenerated from it (sync test passes); Terms gain an "Ads" section. `doc/website/privacy-policy.md` now points to it. Site copy no longer says "no ads / no tracking"; Welcome and Profile say only habit data stays on the device. |
| B2 | **Fixed** | `AdsGate` (shared/androidMain): UMP `requestConsentInfoUpdate` + `loadAndShowConsentFormIfRequired` on every launch, `MobileAds.initialize` once and only when `canRequestAds()`, max ad rating PG, `DELAY_APP_MEASUREMENT_INIT`. Nothing ads-related runs in `Application.onCreate`. Crashlytics is off in the manifest and enabled by `CrashReporting` only after Get started on the Welcome notice, unless turned off in Profile. Profile › Ad privacy options appears when UMP requires it. Analytics removed. |
| B3 | **Fixed** | Rewarded "Ad-free day": the earned-reward callback stores 24 h in `AdsGate.adFreeUntilMs`; the banner and the offer disappear and come back when it ends. The offer shows only when an ad is loaded; copy states the reward before the ad. |
| B4 | **Guarded** | `verifyReleaseConfig` (runs before every release build) fails on a missing or Google-test `vajrax.admob.*` value. Owner: create the AdMob app and units, add the IDs (§ 2.3–2.4). |
| B5 | **Guarded** | The same task fails when no upload key is configured. Owner: create the key and enrol in Play App Signing (§ 3). |
| B6 | **Ready** | Feature graphic, 8 phone, 8 seven-inch and 8 ten-inch tablet screenshots in `androidApp/src/main/play/` (§ 6). Owner uploads them. |
| B7 | Open | Owner: host `doc/legal/privacy-policy.md` (the site build already renders it at `/privacy-policy`), add `app-ads.txt`, fill the `SET at release` placeholders. |
| F1 | **Fixed** | No `\'` left in Compose strings. |
| F2 | Open | Smoke-test the minified build on a device through internal testing (AGP upgrade still advised). |
| F3 | **Fixed** | Licences list Google Mobile Ads SDK + UMP, Firebase, AndroidX Fragment/Lifecycle. |
| U1 | **Fixed** | 1.0 shows only offline-working features (UI/UX audit 2026-12-01, `global-release.md` § 6); a "Rate VAJRAX on Google Play" row (Profile › About) and the Play in-app review after a completed day (at most once in 60 days, after 7 days installed and 3 completed days). Online features: `release-2.0-plan.md`. |
| Rules | **Written, not deployed** | `firebase/firestore.rules`: feedback is create-only (exact fields, sizes, server time), never readable from a client; everything else closed. 12 emulator tests pass. Owner: deploy (`global-release.md` § 4 item 8). |
| F4 | **Fixed** | Anchored adaptive banner pinned above the list with at least 24 dp clear space on both sides (2026-11-30 device test), space reserved while loading, no slot when offline, dropped on load failure, `pause`/`resume`/`destroy` follow the activity; rewarded ad cached per process; the Ad-free day offer moved to the end of the list so its late arrival never moves the banner. |
| F5 | **Fixed** | Crashlytics never sends from debug builds; unused `src/main/AndroidManifest.xml` deleted; manifest comment corrected. |

Also fix before upload (these do not block upload, but each one ships a visible defect or adds release risk):

| # | Item | Fix |
|---|---|---|
| F1 | `today\'s` shows a literal backslash in the UI. Compose resources keep `\'`; this was verified in the compiled `.cvr`. | Write `today's` without the backslash in `strings.xml:465-466`. |
| F2 | AGP 8.5.2's R8 predates Kotlin 2.4.10 and gives **284** "parsing kotlin metadata" warnings. The minified build has never been smoke-tested on a device. | Upgrade AGP, or at minimum smoke-test the minified build through the internal testing track: onboarding, check-in, timer, export, reminders, widgets and ads. |
| F3 | The Open-source licences screen does not list Google Mobile Ads, Firebase or AndroidX Fragment. | Add them to `LegalTexts.kt` (Firebase: Apache-2.0; Mobile Ads / Play services: Google terms). |
| F4 | The banner is 4 dp from tappable controls (the dashboard prompt strip, and the edit and toggle icon buttons about 12 dp away). It is a fixed 320×50 size, and the inline `AdView` is recreated on every scroll. | Use ≥16 dp clear space and an anchored adaptive size; call `pause`/`resume`/`destroy` on the `AdView`. |
| F5 | Crashlytics is on in debug builds. `androidApp/src/main/AndroidManifest.xml` is unused and declares a provider that does not exist. The manifest comment says INTERNET is "account only". | Disable Crashlytics in debug, delete the unused manifest, and correct the comment. |

---

## 2. Ads plan (AdMob, offline v1.0)

### 2.1 Formats and placement

| Placement | Format | Rules |
|---|---|---|
| Today screen, below the dashboard card | Anchored **adaptive** banner (`AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize`) | Pinned (never scrolls). ≥24 dp clear space from every tappable element; nothing above it appears late and pushes it down. No slot when offline. One banner per screen. |
| Report screen, under the header | Same banner unit | Pinned under the week/month switch (24 dp from it), so it never scrolls under the floating nav bar. Only once the report has data. |
| After starting a routine from Discover | **Interstitial** ("Routine break", `BreakAd`) | A natural break: shown right after "Start my routine", before anything else appears; Today opens behind the ad once it covers the screen, so no ad can land under a finger already tapping Home. Loaded only when Customize opens from Discover (fresh, rarely wasted). At most once every 6 h; never on app launch, during onboarding, in the first 24 h after install (debug builds: no grace), during an ad-free day, or when the app isn't in front; shown only if already loaded, so it never makes the user wait. Every decision is logged (`VajraX/Ads: Break ad …`). |
| End of Today's list, "Ad-free day" | Rewarded | User-initiated only. Shown only when an ad is loaded (one cached ad per process), shown only on tap. Reward: no ads for 24 h (banners and the interstitial), granted in the earned-reward callback. States the reward before the ad. |
| Never | — | Onboarding/Welcome, template pick, focus timer, value sheet, dialogs, widgets, notifications, Legal and Profile pages. No app-open ads, and no full-screen ad on opening any screen: they interrupt the check-in loop and Play's Better Ads rules forbid unexpected interstitials. |

### 2.2 Consent and initialisation order (as built, 30 Nov 2026)

1. **Manifest:** `firebase_crashlytics_collection_enabled=false` and `com.google.android.gms.ads.DELAY_APP_MEASUREMENT_INIT=true`. `VajraApplication.onCreate` only sets the ad unit IDs and applies the crash-report choice; it never starts the ads SDK, so boot, widget and reminder wake-ups don't touch it.
2. **Welcome screen:** "Free with ads. Your habits stay on this device; ads and crash reports send device data to Google." above the Privacy and Terms links. Get started (or sign in) calls `acceptPrivacyNotice()` → `CrashReporting` turns Crashlytics on, unless Profile › Crash reports is off. Reports captured before that are deleted unsent.
3. **`MainActivity.onCreate` → `AdsGate.gatherConsent`:** `requestConsentInfoUpdate`, then `loadAndShowConsentFormIfRequired`; `canRequestAds()` is also checked at once, so a returning user's consent applies without waiting.
4. When `canRequestAds()` is true: `RequestConfiguration` with `MAX_AD_CONTENT_RATING_PG`, then `MobileAds.initialize` once (`AtomicBoolean`, background thread). Only then do `AdBanner` render and the rewarded ad load; otherwise the slot renders nothing.
5. **Profile › Data & privacy:** "Crash reports" switch, and "Ad privacy options" (`showPrivacyOptionsForm`) when `privacyOptionsRequirementStatus == REQUIRED`.
6. Firebase Analytics was removed, so there is no Analytics consent mode to map.

### 2.3 AdMob and Console set-up (owner steps)

1. In the AdMob account, complete the payments profile and tax details.
2. Add the app (Android, "not yet published"), and link it to the Play listing after the first production release. Wait for AdMob **app readiness** review.
3. Create three ad units: **Banner** (used on Today and Report), **Ad-free day** (Rewarded; reward item `ad_free_day`, amount 1) and **Routine break** (Interstitial; frequency capping in AdMob optional, the app already caps it at 1 per 6 h).
4. In Privacy & messaging, create and publish the **European regulations (GDPR)** message and the **US states regulations** message. UMP shows these.
5. In Blocking controls, set the max ad content rating to **PG** and block sensitive categories (gambling, dating, alcohol, politics, get-rich-quick).
6. Publish `app-ads.txt` at `https://<your-domain>/app-ads.txt` using the line AdMob gives you, and use the same domain as the Play listing "Website".
7. Register test devices for QA. Never tap live ads during testing.

### 2.4 Build keys (release machine `local.properties` or CI env, never in git)

```properties
vajrax.admob.app_id=ca-app-pub-XXXXXXXXXXXXXXXX~XXXXXXXXXX
vajrax.admob.banner_id=ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX
vajrax.admob.rewarded_id=ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX
vajrax.admob.interstitial_id=ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX
# leave empty for the offline release:
vajrax.api.url=
```

The release build fails (task `:androidApp:verifyReleaseConfig`, before `preReleaseBuild`) if any `vajrax.admob.*` value is empty or contains `3940256099942544` (Google's test publisher), if no upload key is configured, or if `vajrax.api.url` is set (1.0 is offline-only: its Terms and privacy policy say there are no accounts). Debug builds keep the test IDs. For a throwaway local release build only: `-Pvajrax.skipReleaseChecks=true` (never upload that build).

---

## 3. Build, sign and upload

```bash
bash ./gradlew :shared:testDebugUnitTest :androidApp:lintDebug :androidApp:bundleRelease
# artifact : androidApp/build/outputs/bundle/release/androidApp-release.aab
# mapping  : androidApp/build/outputs/mapping/release/mapping.txt  (upload with every AAB)
```

- Verified on 30 Nov 2026 with the blocker fixes: 84 tests, 0 failures; `lintDebug` and detekt (both modules) pass; `bundleRelease` stops at `verifyReleaseConfig` on the release machine (no AdMob IDs, no upload key), as intended; with `-Pvajrax.skipReleaseChecks=true` `bundleRelease` and `assembleRelease` succeed (unsigned, test App ID, 284 R8 metadata warnings as before). UMP is in the minified APK; Firebase Analytics is not.
- Merged release permissions: `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`, `INTERNET`, `ACCESS_NETWORK_STATE`, `WAKE_LOCK`, `com.google.android.gms.permission.AD_ID`, `ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, `ACCESS_ADSERVICES_TOPICS` (from the SDKs), plus the app-private `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. `BIND_GET_INSTALL_REFERRER_SERVICE` left with Analytics. None is restricted.
- Native libraries `libandroidx.graphics.path.so` and `libdatastore_shared_counter.so` are 16 KB aligned (`0x4000`) on all 4 ABIs.
- `versionCode = 1`, `versionName = "1.0"`. Increase `versionCode` on every upload, including internal and closed tracks.

---

## 4. App details

| Field | Value |
|---|---|
| App name | `VAJRAX` |
| Package name | `com.vajrax.android` |
| Default language | English (United States) – en-US |
| App or game | App |
| Free or paid | Free (contains ads, no in-app purchases) |

---

## 5. Main store listing

The listing is kept in `androidApp/src/main/play/` (Gradle Play Publisher layout); paste from there into Play Console, or upload it with the plugin later.

| Field | File | Limit |
|---|---|---|
| App name | `listings/en-US/title.txt` ("VAJRAX: Habits & Routines") | 30 |
| Short description | `listings/en-US/short-description.txt` | 80 |
| Full description | `listings/en-US/full-description.txt` | 4000 |
| Release notes 1.0 | `release-notes/en-US/default.txt` | 500 |
| Contact e-mail | `contact-email.txt` | |

Every claim in the description matches a feature in the 1.0 Android app. Do not add "private", "no tracking", "distraction-free", accounts, sync, the web app or AI.

---

## 6. Graphics assets

| Asset | Spec | Status |
|---|---|---|
| App icon | 512×512 PNG, 32-bit | Ready: `play/listings/en-US/graphics/icon/1.png` |
| Feature graphic | 1024×500 | Ready: `play/listings/en-US/graphics/feature-graphic/1.png` (brand gradient, real Today cards) |
| Phone screenshots | 2–8; 9:16 at 1080×1920 or more to be eligible for Play recommendations | Ready: 8 × 1080×1920 (9:16, 24-bit PNG) in `play/listings/en-US/graphics/phone-screenshots/`: Today, dial, check-in sheet, calendar week, month, report, Discover, themed plans |
| 7-inch tablet screenshots | Not required; at least 4 (1080–7680 px, 9:16 or 16:9) to show on large-screen devices | Ready: the same 8 screens, 1080×1920 portrait at 617 dp wide (navigation rail, one column), in `tablet-screenshots/` |
| 10-inch tablet screenshots | Same as 7-inch | Ready: the same 8 screens, 2560×1440 landscape (16:9) at 1280×720 dp (two-pane Today, month and day side by side, two-column Report, three-column Discover), in `large-tablet-screenshots/` |

Screenshots come from the debug build on the emulator with two weeks of demo data (`tools/device-test/store_screens.py`, `WxH [density]` per device type): clean status bar (demo mode, Wi-Fi shown as connected), airplane mode so no test-ad label shows. The debug build shows the same screens as release (no account UI in either). The listing says the app is supported by ads. The tablet shots show the app's own tablet layout (windows 600 dp and wider): a navigation rail instead of the bottom bar, readable 640 dp columns, and side-by-side panes in wide landscape windows.

Screenshot alt text (Play Console › Store listing, ≤ 140 characters each; the same for phone and tablets):

| File | Alt text |
|---|---|
| `1-01-today` | Today screen: greeting, progress ring at 60 %, and the habit list with the next habit, Read 10 pages, ready to check in. |
| `2-03-today-dial` | Dial view of the day: the current habit in the centre with Snooze, Done and Skip buttons, done habits ticked. |
| `3-02-check-in-sheet` | Check-in options for one habit: mark as done, do the minimum, snooze, move to another time, skip today or add a note. |
| `4-04-calendar` | Calendar week view: every habit of the routine with its done, missed and upcoming days. |
| `5-05-calendar-month` | Calendar month view coloured by how much was done each day, with the habits done on the selected day. |
| `6-07-report-more` | Weekly report: done versus planned by day, current and best streak, and the most consistent habits. |
| `7-08-discover` | Discover: ready-made routines such as Morning Discipline and Deep Work Block, filtered by category. |
| `8-09-themed-plans` | Themed plans: full-day routines built around one goal, such as fitness, study, career or focus. |

---

## 7. Store settings

| Field | Value |
|---|---|
| Category | **Productivity** (recommended; avoids health-service account questions). Alternative: Health & Fitness. |
| Tags | Habit tracker, Productivity, Self-improvement |
| Email | `nkhl0128@gmail.com` (must be monitored; it is the only support channel the in-app policy points to) |
| Website | Domain that hosts the privacy policy and `app-ads.txt` |
| External marketing | On |

---

## 8. App content (policy declarations)

| Declaration | Answer |
|---|---|
| Privacy policy | `https://<your-domain>/privacy-policy`. It must be the fixed ads-aware policy (B1) and match the in-app copy word for word. |
| App access | All functionality available without special access (no login). |
| Ads | **Yes, my app contains ads.** |
| Advertising ID | Yes. Purpose: **Advertising or marketing**. |
| Content rating (IARC) | Category: Utility / Productivity. No violence, sexual content, profanity, drugs, gambling, user interaction, location sharing or digital purchases. Expected: Everyone / PEGI 3. AdMob max ad content rating PG. |
| Target audience | **18 and over** for v1 (simplest with ads). Never select under 13. Store listing is not designed to appeal to children. |
| News app | No |
| Health apps | General wellness only (activity tracking and habit routines; no medical function, no Health Connect). Templates already state "General wellness ideas, not medical advice." |
| Financial features | **My app doesn't provide any financial features.** ("Finance" templates are saving habits.) |
| Government app | No |
| Data safety | Section 9 |

---

## 9. Data safety (v1.0 offline + ads)

- **Does your app collect or share any of the required user data types?** Yes
- **Is all of the user data collected by your app encrypted in transit?** Yes
- **Which of the following methods of account creation does your app support?** My app does not allow users to create an account
- **Data deletion:** users can request deletion of data sent to us (feedback) by e-mail; local data is erased in Profile › Delete all data.

| Data type | Collected / Shared | Required or optional | Purposes | Source |
|---|---|---|---|---|
| Location › Approximate location | Collected + Shared | Required | Advertising or marketing, Fraud prevention | AdMob (IP-derived) |
| App activity › App interactions | Collected + Shared | Required | Advertising or marketing, Analytics | AdMob |
| App info and performance › Crash logs | Collected | Optional (Profile toggle) | App functionality, Analytics | Crashlytics |
| App info and performance › Diagnostics | Collected + Shared | Required | App functionality, Analytics, Advertising | Crashlytics, AdMob |
| Device or other IDs | Collected + Shared | Required | Advertising or marketing, Analytics, Fraud prevention/security, App functionality | AD_ID (AdMob), Firebase installation ID |
| Personal info › Email address | Collected | Optional | App functionality, Developer communications | Firestore feedback form |
| App activity › Other user-generated content | Collected | Optional | App functionality, Developer communications | Firestore feedback form (message text) |

Habit titles, check-ins, notes, goals and reflections never leave the device in v1, so do not declare them. Re-check every row against the AdMob and Firebase data-disclosure pages for the pinned versions (ads 23.6.0, Firebase BoM 35.2.0) before submitting.

---

## 10. Testing and rollout

0. **Automated device journey (before every upload):** `VXD_SERIAL=<serial> python3 tools/device-test/journey.py androidApp-debug.apk` (needs Pillow; refuses a release build and needs `VXD_SERIAL`) runs a first-time user through onboarding, Today, check-in, Add habit, reminders, Calendar, Report, the Discover routine break ad, its 6-hour cap (checked from the app's log after a fresh start, with a positive control that clears only the cap), the Android 13+ notification permission, and the Terms, then 2000 monkey taps. Each step checks crashes, ANRs, labels and 48 dp targets and saves a screenshot. It uninstalls the app first (erases its data on that device). Use a debug build (test ads) and a device with internet.
1. **Internal testing:** upload the signed AAB and `mapping.txt`, and install from Play on 3–4 devices: Android 8 (minSdk 26), Android 16, a 2 GB RAM phone and a tablet. Smoke test: onboarding, consent form (use an EEA VPN or UMP debug geography), banner, rewarded ad-free day, check-in, timer, reminders, widgets, export, dark mode, 200 % font and RTL.
2. **Closed testing:** required for personal developer accounts created after 13 Nov 2023, with **≥12 testers opted in for 14 consecutive days**. Turn on the pre-launch report and fix critical issues.
3. **Production access:** apply after the closed test, then do a staged rollout of 10 % → 20 % → 50 % → 100 %.
4. **Watch:** Android vitals (user-perceived crash rate under 1.09 %, ANR under 0.47 %), Crashlytics, AdMob match rate and invalid-traffic notices. Halt the rollout on regression.
5. **Console:** complete developer identity verification and app registration (Android developer verification) before the first upload.

---

## 11. After v1.0 (do not ship in 1.0)

Turning on accounts and sync (`vajrax.api.url`) requires all of these at once: privacy policy update, Data safety rows for e-mail, name and user content, in-app account deletion plus the web deletion URL, and the account-creation answer change.

---

## 12. Readiness score

**5 / 10 at `398289b`; 7 / 10 with the 30 Nov 2026 code fixes.**

What is already strong:
- targetSdk 36, AAB, R8 and resource shrinking
- 16 KB-aligned native libraries
- Minimal, non-restricted permissions
- Inexact reminders, no services
- 84 passing tests, lint and detekt gates
- Accessible UI, RTL, 12/24 h support, backup rules
- Hidden account UI in the offline build
- Correct 512 px icon

Fixed in code: B1 privacy text, B2 consent order, B3 real reward, F1, F3–F5; B4 and B5 are now enforced by the build.

What still holds it back (owner steps, no code):
- Real AdMob IDs and an upload key (the release build refuses to run without them).
- Screenshots and feature graphic (B6); hosted policy URL and `app-ads.txt` (B7).
- The minified build has not been run on a device yet (F2).
- Firestore rules written and tested, not yet deployed to the Firebase project.

**About 8.5 / 10 once those are done**, with the closed test and staged rollout still to come.
