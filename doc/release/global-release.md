# VAJRAX global release: requirements and status

Scope: the offline Android release with ads (`com.vajrax.android` 1.0, targetSdk 36, minSdk 26): no account or sync, AdMob ads behind Google UMP consent, Firebase Crashlytics (after the Welcome notice, switchable in Profile) and the Firestore feedback form. Firebase Analytics was removed. Every rule below is either met in the build, done in Play Console, or not applicable, with the reason. Status as of 30 Nov 2026: commit `398289b` plus that day's uncommitted blocker fixes.

Console answers, the ads plan and the release blockers live in `doc/release/play-store-listing.md`; the full audit is `doc/release/play-store-audit-report.md`. If this file and the listing doc disagree, the listing doc wins.

Legend: **Done** = in the app/build now · **Console** = a Play Console step, nothing to build · **N/A** = does not apply to this release (reason given) · **Open** = still to do before release.

## 1. Rules that apply to this release

| Area | Rule | Status | Evidence / action |
|---|---|---|---|
| Target API | The app MUST target the current Play floor. | Done | `targetSdk = 36`, `compileSdk = 36`. |
| 16 KB pages | Native libraries MUST be 16 KB aligned (apps targeting API 35+). | Done | `libandroidx.graphics.path.so` and `libdatastore_shared_counter.so`; all LOAD segments align to 0x4000 on 4 ABIs (re-checked 30 Nov 2026). |
| Permissions | Request only what the core features need. | Done | Merged release manifest (re-checked 30 Nov 2026 after the Analytics removal): `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`, `INTERNET` and `ACCESS_NETWORK_STATE` (ads, crash reports, feedback), `WAKE_LOCK`, plus SDK-added `AD_ID` and `ACCESS_ADSERVICES_AD_ID` / `_ATTRIBUTION` / `_TOPICS`. `FOREGROUND_SERVICE` is removed. No exact alarms, location, storage or restricted permissions. |
| Privacy policy | MUST be linked in Play Console, readable in the app, and match what the app does. | Done / Console | One policy, `doc/legal/privacy-policy.md` (effective 30 Nov 2026): AdMob, UMP consent, Crashlytics, Firestore feedback, retention, rights, contact. The in-app copy is generated from it and pinned by `LegalTextsMatchPublicCopiesTest`. Still to do: host it (the site build renders `/privacy-policy`) and paste the URL into App content › Privacy policy (B7). |
| Data safety | The form MUST match what the app does. | Console | Ads build answers: `play-store-listing.md` § 9 (approximate location, app interactions, crash logs, diagnostics, device or other IDs; e-mail and user content only if the Firestore feedback form stays). No account in 1.0. |
| Ads | Ads MUST be declared, placed so they are not tapped by accident, and rewards MUST be real. | Done / Console | Anchored adaptive banners pinned near the top of Today and Report (never scrolled under the nav bar; ≥24 dp from controls; no slot at all when offline). A full-screen ad only at a natural break: after starting a routine from Discover, at most once every 6 h, never on launch, during onboarding, in the first 24 h after install or during an ad-free day. The rewarded "Ad-free day" offer sits at the end of Today's list and really hides all ads for 24 h. Declare "Contains ads". The release build refuses missing or Google-test AdMob IDs (`verifyReleaseConfig`), so the owner must add the real IDs (B4). |
| Consent | SDKs that collect data MUST NOT run before the user is told; EEA/UK ads need a Google-certified CMP. | Done | Google UMP consent on every launch; `MobileAds.initialize` only when `canRequestAds()`; ad measurement delayed until then. Crashlytics off in the manifest, on only after the Welcome notice and while Profile › Crash reports is on. Profile › Ad privacy options when UMP requires it. Analytics removed. |
| User data | Personal data MUST be stored securely and its handling disclosed. | Done | App-private storage only; device backup scope set by `data_extraction_rules.xml` / `backup_rules.xml`; export goes only to a file the user picks (SAF) after a warning. |
| Account deletion | Apps with accounts MUST offer in-app deletion and a web link. | N/A in 1.0 | Release has no `vajrax.api.url`, so no account can be created. When accounts ship: in app: Profile › Backup & sync › Delete account (password confirm; removes the account and all server data at once, backups expire in 7 days). Web: `https://<your domain>/delete-account`; enter that URL in Play Console › Data safety › Data deletion. |
| Content rating | The IARC questionnaire MUST be completed; ads MUST NOT be more mature than the app. | Console | Utility/productivity app: no violence, sexual content, language, drugs, gambling, user interaction, location sharing or purchases. Expected result: Everyone / PEGI 3. Set AdMob max ad content rating to PG. |
| Target audience | Apps not designed for children MUST NOT target them. | Done / Console | Terms set a minimum age of 13; for the ads release select **18 and over**, so the Families policy does not apply. |
| Health | Health features MUST be declared; wellness content MUST NOT be presented as medical advice. | Done / Console | Health notice in Profile › About; wellness templates show "General wellness ideas, not medical advice." Complete the Health apps declaration as general wellness (habit tracking with fitness, sleep and meditation habits), with no medical function and no Health Connect. |
| Intellectual property | Third-party material MUST carry its licence. | Done | Profile › About › Open-source licenses lists the Apache-2.0 libraries (now with Firebase and AndroidX Fragment/Lifecycle), Google Mobile Ads SDK + UMP under the Android SDK licence, and the full Lucide ISC notice. Confirm the VAJRAX name and icon are yours to use. |
| Deceptive behaviour | Content MUST NOT misrepresent its source or promise features that don't exist. | Done | Templates no longer credit invented authors; the "no ads / no tracking" claims are gone from the app and the website; the rewarded ad grants what it states. |
| Device and network abuse | Background work MUST be proportionate. | Done | Inexact `setAndAllowWhileIdle` reminders, rescheduled only on data change, boot, package update, time or time-zone change. No services. |
| Metadata | Store listing MUST describe the real app. | Ready (B6) | Screenshots show the real 1.0 screens (debug build, same UI as release) without ads, because test ads carry a "Test Ad" label; the description and Play's "Contains ads" label disclose ads. Feature graphic 1024×500. Say "supported by ads"; don't say "private", "no tracking" or "distraction-free"; don't mention accounts, sync, the web app, AI or community features in 1.0. |
| Developer account | Identity and contact MUST be verified and current. | Console | The in-app policy points users to the Play listing's developer contact, so that contact must be monitored. |

## 2. Not applicable to this release

| Area | Why |
|---|---|
| Payments, subscriptions, taxes, currency | Free app with no purchases, so no Play Billing. |
| Financial services | "Finance" templates are saving habits, not a financial service. |
| User-generated content | Nothing is posted or shared; custom templates stay on the device. |
| AI-generated content | No generative features in the shipped screens. |
| Network handling | Moved to section 1: the app is offline-first; sync retries in the background (WorkManager, network constraint) and every failure keeps the change on the device. |
| Fraud and abuse protection | Server: Argon2id passwords, per-address rate limits, account lock-out with back-off, rotating refresh tokens with reuse detection, audit log (see doc/api). |
| Regional features and restrictions | Same features everywhere; nothing is geo-restricted. Release in all countries. |

## 3. Global quality (done in the app)

| Area | Rule | Status | Evidence |
|---|---|---|---|
| RTL | Layout and directional icons MUST mirror in right-to-left locales. | Done | `supportsRtl="true"`; Compose start/end padding; arrow and chevron icons use `autoMirror`. |
| 12/24-hour time | Times MUST follow the device setting. | Done | `TimeFormat.use24Hour` is set at start-up, on resume and on `TIME_SET`; used by Home, Calendar, notifications, widgets and the time picker. |
| Time zones and DST | Reminders MUST fire at local wall-clock time after zone or clock changes. | Done | `TIMEZONE_CHANGED` / `TIME_SET` / boot / update → materialize + reschedule; times are stored as local `HH:mm` and converted per day. |
| Notifications | Ask at opt-in; give a way back after denial. | Done | Permission asked when reminders are turned on; after a denial the snackbar opens system notification settings; three lock-screen privacy levels. |
| Large screens | Apps targeting API 36 cannot lock orientation on screens ≥ 600 dp. | Done | Content is capped at 640 dp and centred; phones stay portrait. |
| Backup and restore | Data SHOULD move to a new phone. | Done | Database and preferences are included in cloud backup and device transfer; reminders are rescheduled on the first launch after restore. |
| Accessibility | 48 dp targets, labels on icon buttons, headings, contrast. | Done / Open | Components use 48 dp minimum targets and content descriptions; legal pages mark headings. Still to check on a device: TalkBack order and 200 % font scale. |

## 4. Open before release

| # | Item | Action |
|---|---|---|
| 0 | Release blockers B1–B7 | B1–B3 fixed in code; B4 and B5 enforced by the release build. Left: real AdMob IDs, upload key, hosted policy URL + `app-ads.txt` (store graphics are ready). Status table: `play-store-listing.md` § 1. |
| 1 | Release toolchain | AGP 8.5.2's bundled R8 predates Kotlin 2.4. `bundleRelease` / `assembleRelease` succeed (30 Nov 2026, with `-Pvajrax.skipReleaseChecks=true` until the AdMob IDs and upload key exist), with 284 "parsing kotlin metadata" warnings. Upgrade AGP (with its matching R8), rebuild, then smoke-test the minified build: onboarding, consent, ads, check-in, export, reminders, widgets. |
| 2 | Signing and bundle | No upload key exists on the release machine yet; the release build now refuses to run without one (`verifyReleaseConfig`). Create the upload key, enrol in Play App Signing, ship `bundleRelease` (AAB), and increase `versionCode` on every upload. Upload `mapping.txt` so crash reports can be read. |
| 3 | Device QA matrix | Android 8 (minSdk) and Android 16; a 2 GB RAM phone; a tablet or foldable; dark mode; font scale 200 %; an RTL locale (Arabic); 24-hour time; time-zone change and a DST boundary; notification permission denied, then granted. |
| 4 | Translations | English only. Translation is not required for release. Localising later means moving UI strings to resources; dates currently use English names to match the UI, and weeks start on Monday (ISO) for all users. |
| 5 | Testing track | Personal developer accounts created after 13 Nov 2023 must run a closed test with at least 12 opted-in testers for 14 days before production access. |
| 6 | Rollout | Internal → closed → production staged rollout (for example 5 % → 20 % → 50 % → 100 %). Watch Android vitals (crash and ANR rates by device and country) at each step; halt the rollout to roll back. |
| 7 | Dormant online code | Supabase code removed (2026-11-30); no Supabase URL or key is built in any more. Removed 2026-12-01: the unreachable Path, Grow, Learn and Review screens, the AI companion and AI client, the legacy engines and repositories behind them, the unwired passive-intelligence code (fake steps and sleep) and the old notification controller. Before sync ships: confirm row-level security and add the consent and Data safety changes. |
| 8 | Feedback storage | Rules are in the repo: `firebase/firestore.rules`. Anyone may create a `feedback` document with exactly the six fields the app sends (e-mail ≤ 120 chars, message 10–1000 chars, `platform` = android, server timestamp). Reading, listing, changing and deleting are denied, and every other path is closed. 12 emulator tests: in `firebase/`, `npm ci` then `npm test` (needs Java 21+ as `JAVA_HOME`). **Owner:** deploy before testers get the build, with `npm run deploy:rules` after `npx firebase login`, or paste the file into Firebase console › Firestore › Rules › Publish. Optional: App Check (Play Integrity) so only the real app can write. |

## 5. Updates must keep 1.0 users' data (release 2 and later)

Release 1.0 ships database schema **version 3** (`VajraDatabase.sq` + `1.sqm`, `2.sqm`). Every later release MUST open a 1.0 user's database, migrate it and keep every habit, check-in, note, goal and reflection.

| # | Rule | How it is enforced |
|---|---|---|
| 1 | Same package (`com.vajrax.android`), same upload key (Play App Signing), and a higher `versionCode` for every upload. | Play rejects the upload otherwise. Back up the upload key. |
| 2 | Any change to a table in `VajraDatabase.sq` MUST add the next migration: `3.sqm` (version 3 → 4), then `4.sqm`, and so on. Never edit `1.sqm`, `2.sqm` or any migration that has shipped. | `ReleaseUpgradeTest` fails: a 1.0 database after the migrations must match a fresh install. |
| 3 | Prefer additive migrations: new tables, `ADD COLUMN` that is nullable or has a `DEFAULT`, new indexes. To rename or drop a column, create the new table, copy the rows, drop the old table and rename, all inside the migration. Never drop a table that holds user data. | Code review, then rule 4. |
| 4 | The current code must read and use 1.0 data. | `ReleaseUpgradeTest` loads `shared/src/androidUnitTest/resources/release_1_0_user_db.sql` (a real 1.0 database: routine, renamed and archived habits, a week of check-ins, a Hindi note, skips, goal, reflection, profile), migrates it, starts the app code, checks all of it, exports, and checks in today. **Never edit that file.** |
| 5 | Tests run before every release build. | `:androidApp:verifyReleaseConfig` depends on `:shared:testDebugUnitTest`, so `bundleRelease` stops on a failing test. |
| 6 | `Schema.version` never goes down. | `ReleaseUpgradeTest.theSchemaNeverGoesBelowTheReleasedVersion`. |
| 7 | Keep stored keys stable: `SettingEntity` keys (`onboarding_done`, `template_library_version`, …), the SharedPreferences files `vajrax_privacy` and `vajrax_ads`, the feedback cooldown prefs, widget state, and notification channel IDs (a new channel ID drops the user's sound and importance choices). Rename only with code that reads the old key once and copies it. | Code review. |
| 8 | Reminders come back after an update without opening the app. | `MY_PACKAGE_REPLACED` is in the boot receiver's intent filter. |
| 9 | When release 2 ships, freeze its database too: add `release_2_0_user_db.sql`, made by the release-2 code the same way, and run the same checks on it. Users can skip versions, so keep the 1.0 fixture. | `ReleaseUpgradeTest` (add the 2.0 case then). |
| 10 | Before production: install the current release from the internal track, use it, then **update** (don't reinstall) to the new build through the same track. Check the routine, history, reminders and widgets. Roll out in stages and watch Crashlytics and Android vitals for `no such column` or `no such table` errors. | Owner, with the internal testing track. |

## 6. Review log

| Date | Change set | Reviewer result |
|---|---|---|
| 2026-12-01 | cbff3b0..20b3b3e (UX fixes, Report banner, break ad, Calendar, welcome) | 11 findings (5 medium: reminder tap started a timer and could overwrite one; break ad appeared after Home loaded; break ad loaded once per process; test tool could pass falsely and tap other apps). All fixed in the next commit; re-review verdict: safe to ship. Low follow-ups also fixed (navigate behind the ad once shown, dial offer never moves the dial, defer reminder taps on edit screens, strings in resources). |
| 2026-12-01 | Device runs | Nokia 5.3 (Android 12, 480 dp, font 1.15) and emulator (Android 17, 411 dp): journey passes; 2000-tap monkey without crash or ANR. One emulator-only ANR seen earlier during a monkey run: main thread busy in AdMob's banner WebView under a software-GPU emulator (no focused window); not seen on the phone. Watch the pre-launch report and Android vitals. |
| 2026-12-01 | Tablet layout (windows ≥ 600 dp) | Navigation rail instead of the bottom bar; tab screens beside it, other screens centred at 640 dp; Today and Calendar month in two panes in wide landscape windows; Report in two columns and Discover in an adaptive grid from about 780 dp. Phones unchanged. Reviewer: 4 medium findings, all fixed before commit (nav labels ellipsize instead of clipping; the rail scrolls and stays inside the system bars in short windows; Home widens smoothly when the focus timer hides the rail; the status-bar strip stays pinned over the dashboard pane). Also fixed during testing: grid items stacked their parts on top of each other (Discover header). Build, 87 unit tests, detekt and lint pass; checked on the emulator at phone, 7-inch portrait, 10-inch portrait and landscape sizes; phone journey 35/35 and a 2000-tap monkey without crash or ANR. |
| 2026-12-01 | Dial fit on 16:9 phones + store screenshots | 2 medium findings, both fixed before commit: the width cap also shrank the dial where the view scrolls (now full width there); the routine header could wrap at large font sizes and push the dial buttons under the nav bar (its texts are now single-line). Build, 87 unit tests, detekt and lint pass. Screenshots checked at phone, 7-inch and 10-inch sizes. |
| 2026-12-01 | UI/UX release audit (every entry point a 1.0 Android user can reach) | Verdict: with no server address, no account, sync or server UI is reachable; every visible feature works offline or is a kept network feature (ads, crash reports, feedback). Fixed from it: debug builds no longer default to a dev server (so they show exactly what 1.0 shows); feedback reports "offline" or a 15 s timeout instead of hanging; notification status also detects notifications blocked in system settings or the reminders channel turned off; Ad privacy options and export report failures; Discover category chips only for templates the tab shows; "Draft saved" message; widget and builder copy no longer promise actions or sharing that don't exist; legal texts no longer promise future backup; the web app's licences are listed only in the web app. Not reachable but still in the code: Path, Grow, Review and Learn screens and the AI companion; delete before 2.0 work. |
