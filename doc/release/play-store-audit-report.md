# VAJRAX — Google Play compliance audit (v1.0 offline + ads)

- **App:** `com.vajrax.android` 1.0 (versionCode 1), targetSdk 36, minSdk 26
- **Source:** commit `398289b`, branch `development`, audited 30 Nov 2026
- **Method:** static review of all 14 play-store policy references, run as five parallel reviews. The release was built on the release machine (`:shared:testDebugUnitTest :androidApp:lintDebug :androidApp:bundleRelease :androidApp:assembleRelease`) and the merged APK was inspected. Nothing was installed on a device.
- **Release plan and Console answers:** `doc/release/play-store-listing.md`

## Fix status (30 Nov 2026, after this audit)

The findings below describe commit `398289b`. The code fixes made the same day (uncommitted on `development`) change their status as follows. Details: `play-store-listing.md` § 1 "Status".

| Finding | Status now |
|---|---|
| GP-00001 privacy text contradicts the app | **Resolved**: one ads-aware policy (`doc/legal/privacy-policy.md`, effective 30 Nov 2026), regenerated in-app copy, website copy fixed |
| GP-00002 SDKs before notice / no consent | **Resolved**: Google UMP before any ad request, `MobileAds.initialize` only when `canRequestAds()`, Crashlytics off until the Welcome notice and switchable in Profile, Analytics removed |
| GP-00003 rewarded ad grants nothing | **Resolved**: "Ad-free day" hides the banner for 24 h |
| GP-00004 unsigned release | **Guarded**: release build fails without an upload key; the owner must create it |
| GP-00005 no listing assets | Open (owner) |
| GP-00006 listing copy | Open (owner; copy in `play-store-listing.md` § 5) |
| GP-00007 licences | **Resolved** |
| GP-00008 R8 / smoke test | Open: smoke-test the minified build on a device |
| N-items: test AdMob IDs | **Guarded**: release build fails on missing or Google-test IDs |
| GP-00011 Firestore rules | **Written**: `firebase/firestore.rules` (feedback create-only, never readable from a client) with 12 emulator tests; the owner must deploy them |

**Readiness now: 7 / 10** (code side ready; owner steps above remain). About 8.5 / 10 when they are done.

## Summary

**Verdict at `398289b`: not ready to submit. Readiness 5 / 10.**

| Severity | Count |
|---|---|
| BLOCKER | 5 |
| WARNING | 3 |
| INFO | 7 |
| NEEDS_CONFIRMATION (Console state unknown; not part of the verdict) | 10 |
| Non-policy release blockers (build) | 2 |

The engineering base is strong:
- targetSdk 36, AAB, R8 + resource shrinking
- 16 KB-aligned `.so` files
- Minimal permissions, none restricted; inexact reminders; no services
- 84/84 tests and lint pass
- The account UI is hidden in the offline build

The blockers are disclosure and deception problems introduced by the ads/Firebase commit, plus missing release inputs (signing key, real AdMob IDs, store graphics).

Build facts verified on the release machine:
- `bundleRelease` succeeded with 284 R8 "parsing kotlin metadata" warnings, and the outputs are **unsigned**.
- Merged manifest AdMob App ID is `ca-app-pub-3940256099942544~3347511713`, which is Google's test ID. Release `BuildConfig.ADMOB_BANNER_ID` and `ADMOB_REWARDED_ID` are `""`, so the app falls back to the test units.
- Release `BuildConfig` contained `SUPABASE_URL` and `SUPABASE_KEY` (a publishable key). Fixed 2026-11-30: Supabase code and both fields removed.
- Merged permissions: `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`, `INTERNET`, `ACCESS_NETWORK_STATE`, `WAKE_LOCK`, `AD_ID`, `ACCESS_ADSERVICES_AD_ID/ATTRIBUTION/TOPICS`, `BIND_GET_INSTALL_REFERRER_SERVICE`.
- `lib/*/libandroidx.graphics.path.so` and `libdatastore_shared_counter.so` have LOAD alignment `0x4000` on all 4 ABIs.
- The compiled Compose string `today_reward_body` contains a literal `today\'s`.

---

## Findings — BLOCKER

```
[GP-00001] status: BLOCKER
  Category: 10.4 / 7.2 — Disclosure-vs-reality gap; privacy policy content
  Finding: The privacy policy shipped in the app, and the copy the website build publishes, say there are no ads, analytics or trackers and that nothing is sent without an account. The build runs AdMob, Firebase Analytics, Crashlytics and a Firestore feedback upload. The Welcome screen says "Stays on this device".
  Evidence: shared/.../ui/features/legal/LegalTexts.kt:38 ("There are no ads, analytics or trackers"), :45, :79-83, :128; doc/legal/privacy-policy.md:12 (pinned to the in-app text by LegalTextsMatchPublicCopiesTest.kt:22; rendered to /privacy-policy by server/build.gradle.kts:119-124); web/site/index.html ("No ads. No tracking."); OnboardingScreen.kt:166-169; ProfileScreen.kt:258. Actual behaviour: VajraApplication.kt:43-48 starts Crashlytics/Analytics/MobileAds; MainActivity.kt:130-140 uploads email, description and device model to Firestore. Only doc/website/privacy-policy.md (not wired to any build) discloses this.
  Reference: deceptive-behavior.md#104-disclosure-vs-reality-gap; data-privacy.md#72-content-must-include
  Policy Source: https://support.google.com/googleplay/android-developer/answer/10144311 ; https://support.google.com/googleplay/android-developer/answer/16680223
  Declaration Channel: None
  Declaration Status: Not Applicable
  Required by policy: The privacy policy must disclose "Types of personal and sensitive user data accessed, collected, used, and shared" and "Parties with which personal or sensitive user data is shared" (answer/10144311); "An app is deceptive if it collects data that users would not reasonably expect based on its description and disclosures."
  Suggested implementation: non-policy, auditor's suggestion only — make one ads-aware policy the single source (doc/legal → LegalTexts.kt → website), remove "No ads / No tracking" from web/site, and limit "on this device" wording to habit data.
  Deadline: Active
```

```
[GP-00002] status: BLOCKER
  Category: 11.1 / 11.2 / 13.1 — Data sent before notice; SDK init before consent
  Finding: AdMob, Analytics and Crashlytics (collection forced on) start in Application.onCreate on every process start, including boot and widget wake-ups. That is before any screen, disclosure or choice. There is no consent SDK (no UMP/CMP) and no in-app opt-out.
  Evidence: VajraApplication.kt:43-48; AndroidManifest.xml:76-85 (BOOT_COMPLETED receiver); grep for ConsentInformation / UserMessagingPlatform / setAnalyticsCollectionEnabled finds nothing; AdMobRewarded.kt:21-23 preloads a rewarded ad when Today opens.
  Reference: spyware-policy.md#112-category-2-covert-data-transmission; deceptive-behavior.md#103-undisclosed-data-collection; consent-flow.md#131-consent-flow-sequence-audit
  Policy Source: https://support.google.com/googleplay/android-developer/answer/11150561 ; https://support.google.com/googleplay/android-developer/answer/9888380#spyware
  Declaration Channel: None
  Declaration Status: Not Applicable
  Required by policy: "Disclosure must be inside the app (not just in privacy policy or Play Store listing)" and "Disclosure must appear before data collection begins"; covert transmission includes "Sending data before showing consent".
  Suggested implementation: non-policy, auditor's suggestion only — Google UMP before MobileAds.initialize (guarded by canRequestAds()); Crashlytics/Analytics collection disabled in the manifest and enabled after a Welcome-screen notice; Profile › Privacy & ads with privacy options and toggles. (Separately, AdMob's EU User Consent Policy requires a Google-certified CMP for EEA/UK traffic.)
  Deadline: Active
  Note: once GP-00001 is fixed and the listing says "Contains ads", the reference's own rule (#10.3) still rates SDK-before-disclosure as BLOCKER; the UMP + Welcome notice fix closes both.
```

```
[GP-00003] status: BLOCKER
  Category: 10.1 — Misleading claims (rewarded ad)
  Finding: A tile labelled "Support VAJRAX" offers to "unlock today's focus boost" for watching a rewarded ad. No such feature exists. After the ad, the app only shows "Focus boost unlocked"; no state, feature or content changes.
  Evidence: composeResources/values/strings.xml:464-467; TodayScreen.kt:68-77 (onReward → snackbar only); AdMobRewarded.kt:84; "boost" appears nowhere else in the code.
  Reference: deceptive-behavior.md#101-misleading-claims--metadata-mismatch
  Policy Source: https://support.google.com/googleplay/android-developer/answer/16680223
  Declaration Channel: None
  Declaration Status: Not Applicable
  Required by policy: "No claims of features that don't exist or require undisclosed conditions."
  Suggested implementation: non-policy, auditor's suggestion only — grant a real, persisted reward (24 h without the banner) and rename the tile "Ad-free day", or remove the rewarded ad from 1.0.
  Deadline: Active
```

```
[GP-00004] status: BLOCKER
  Category: 2.1 / 1.2 — Play App Signing; signed AAB
  Finding: The release AAB and APK are unsigned. The release machine has no keystore.properties, no .jks and no vajrax.signing.* values, and the build does not fail.
  Evidence: androidApp/build.gradle.kts:45-63, 86-95, 119-121; build output androidApp-release-unsigned.apk; jarsigner on the AAB reports "no manifest".
  Reference: build-and-signing.md#21-play-app-signing-mandatory-for-new-apps
  Policy Source: https://support.google.com/googleplay/android-developer/answer/9842756
  Declaration Channel: None
  Declaration Status: Not Applicable
  Required by policy: "All new apps MUST use Play App Signing … Upload key (you keep) → signs AAB for upload"; "Google Play requires AAB (Android App Bundle), NOT APK".
  Suggested implementation: non-policy, auditor's suggestion only — create an upload key outside the repo, supply it via keystore.properties or VAJRAX_* env vars, and fail bundleRelease when signing is missing.
  Deadline: Active
```

```
[GP-00005] status: BLOCKER
  Category: 8.1 — Required listing assets
  Finding: No feature graphic, phone screenshots or tablet screenshots exist. doc/VajraXScreen/*.png are design mock-ups (393×852, clipped text, no banner ad), not captures of the app.
  Evidence: doc/release/play-store-listing.md (only the icon was listed); no 1024×500 image, screenshots or fastlane metadata anywhere in the repo; the manifest does not exclude large screens.
  Reference: store-listing.md#81-required-assets; store-listing.md#84-metadata-anti-patterns-rejection-triggers
  Policy Source: https://support.google.com/googleplay/android-developer/answer/9866151
  Declaration Channel: None
  Declaration Status: Not Applicable
  Required by policy: "Feature graphic | 1024x500 PNG or JPEG"; "Screenshots | Min 2, max 8 per device type"; "Tablet screenshots | Required if app supports tablets"; "NEVER show content in screenshots that differs from actual app".
  Suggested implementation: non-policy, auditor's suggestion only — capture from the minified release build with the banner visible.
  Deadline: Active
```

## Findings — WARNING

```
[GP-00006] status: WARNING
  Category: 8.2 / 10.1 — Listing copy vs app
  Finding: The listing leads with "Private & Offline-First" and a "distraction-free layout", and never mentions ads. Today shows a banner and a rewarded-ad prompt, and the app shares AD_ID, approximate location and app interactions for advertising.
  Evidence: doc/release/play-store-listing.md (previous revision) short and full descriptions; TodayScreen.kt:187-189, 471-477.
  Reference: store-listing.md#82-listing-quality; deceptive-behavior.md#101-misleading-claims--metadata-mismatch
  Policy Source: https://support.google.com/googleplay/android-developer/answer/16680223
  Declaration Channel: None
  Declaration Status: Not Applicable
  Required by policy: "No misleading claims about functionality"; "App description precisely matches actual functionality — no exaggeration".
  Suggested implementation: non-policy, auditor's suggestion only — rewritten copy is in play-store-listing.md § 5 ("Works offline … free and supported by ads").
  Deadline: Active
```

```
[GP-00007] status: WARNING
  Category: IP.1 / IP.3 — Open-source licence notices
  Finding: The in-app Open-source licences screen does not list Google Mobile Ads, Firebase (Crashlytics, Analytics, Firestore) or AndroidX Fragment.
  Evidence: LegalTexts.kt:289-324; androidApp/build.gradle.kts:28-33; no oss-licenses plugin.
  Reference: intellectual-property.md#ip1-core-prohibition
  Policy Source: https://support.google.com/googleplay/android-developer/answer/9888072
  Declaration Channel: None
  Declaration Status: Not Applicable
  Required by policy: "We don't allow apps or developer accounts that infringe on the intellectual property rights of others (including trademark, copyright, patent, trade secret, and other proprietary rights)."
  Suggested implementation: non-policy, auditor's suggestion only — add the entries, or generate them with the oss-licenses plugin.
  Deadline: Active
```

```
[GP-00008] status: WARNING
  Category: 16.2 / 17 — Pre-launch quality of the minified build
  Finding: AGP 8.5.2's R8 predates Kotlin 2.4.10. bundleRelease logs 284 "parsing kotlin metadata" warnings, and the minified build has not been smoke-tested on a device.
  Evidence: gradle/libs.versions.toml (agp 8.5.2, kotlin 2.4.10); build log 30 Nov 2026; doc/release/global-release.md § 4 item 1.
  Reference: deployment.md#162-pre-launch-report; deployment.md#171-play-vitals-thresholds
  Policy Source: https://developer.android.com/topic/performance/vitals
  Declaration Channel: None
  Declaration Status: Not Applicable
  Required by policy: "Fix critical issues before promotion to production"; "Crash rate | 1.09% … App may be deprioritized in search".
  Suggested implementation: non-policy, auditor's suggestion only — upgrade AGP, or at least smoke-test the internal-track build on minSdk and current Android.
  Deadline: Active
```

## Findings — INFO

| ID | Category | Finding | Evidence | Reference / Policy Source |
|---|---|---|---|---|
| GP-00009 | 10.7 Ads placement | (Fixed 2026-11-30: ≥24 dp clear space measured on a Nokia 5.3, no late-arriving strip above the banner, Report banner pinned.) Was: banner 4 dp from the tappable dashboard prompt strip and about 12 dp from the header icon buttons. Fixed 320×50 size; the inline AdView is recreated on scroll. This is an accidental-tap risk, not a proven violation. | TodayScreen.kt:187-189, 232-236, 351-357 | deceptive-behavior.md#107 · answer/12271244 — "No ads triggered by accidental taps" |
| GP-00010 | 10.5 Hidden functionality | Nothing transmits today. (Fixed 2026-11-30: the Supabase URL/key and its unused upload path for habit titles and check-ins were removed.) Still open: unwired `AndroidPassiveIntelligence` code returning fake steps and sleep. | AndroidPassiveIntelligence.kt:15-24 | deceptive-behavior.md#105 · answer/16680223 |
| GP-00011 | 7.2 Secure handling | The Firestore `feedback` collection is written without auth, and no rules file is in the repo, so we can't verify that e-mails are unreadable. | MainActivity.kt:138-140 | data-privacy.md#72 · answer/10144311 — "Secure data handling procedures" |
| GP-00012 | 7.2 Policy precision | The website policy calls Analytics "aggregated" (it uses per-install IDs) and gives no retention periods for SDK data. | doc/website/privacy-policy.md:44, 63-66 | data-privacy.md#72 · answer/10144311 |
| GP-00013 | IP.2 Trademark | The unused Compose Multiplatform logo is still packaged as a Compose resource. | composeResources/drawable/compose-multiplatform.xml | intellectual-property.md#ip2 · answer/9888072 |
| GP-00014 | 19 Release notes | No 1.0 "What's new" text existed (drafted now in play-store-listing.md § 5). | — | SKILL.md#19 · answer/9859348 |
| GP-00015 | 6.1 Account deletion | Not triggered in 1.0: no API URL means no account can be created. It applies as soon as `vajrax.api.url` is set (in-app deletion and `web/site/delete-account.html` exist). | DataModule.kt:137-165; AccountSection.kt:80 | data-privacy.md#61 · answer/13327111 |

## Pending confirmation (NEEDS_CONFIRMATION, not part of the verdict)

| ID | Declaration Channel | What needs to be confirmed | Evidence |
|---|---|---|---|
| GP-00016 | Data Safety + Advertising ID form | "Contains ads = Yes" and AD_ID for advertising are submitted, and the Data safety rows match the merged manifest and SDKs (play-store-listing.md § 9). | Merged permissions above; VajraApplication.kt:43-48 |
| GP-00017 | Data Safety | If the Firestore feedback form stays: the description text is declared as "Other user-generated content". | MainActivity.kt:130-140 |
| GP-00018 | Data Safety | The deletion answer is "users can request deletion" (feedback by e-mail), consistent with the policy. | doc/website/privacy-policy.md:74 |
| GP-00019 | Data Safety / Ads | Console answers were not copied from the old global-release.md ("No ads", "nothing collected"). Both docs are corrected in this pass; confirm the Console matches. | doc/release/global-release.md (fixed) |
| GP-00020 | Financial Declaration | "No financial features" is submitted. | DefaultTemplates.kt (saving-habit templates only) |
| GP-00021 | IARC (Console) | The content rating questionnaire is completed for the ads build, and the AdMob max ad content rating is set (PG). | No RequestConfiguration in code |
| GP-00022 | Testing track | Closed test with ≥12 testers for 14 days (personal account created after 13 Nov 2023). | global-release.md § 4 item 5 |
| GP-00023 | Developer verification | Identity verification and app registration are complete. | — |
| GP-00024 | Health declaration / account type | General-wellness Health declaration accepted on a personal account; if Console requires an organisation account, use the Productivity category. | play-store-listing.md § 7–8 |
| GP-00025 | Privacy policy URL | The fixed policy is hosted at a stable public URL; the contact e-mail is monitored; `app-ads.txt` is live. | web/site placeholders `SET at release` |

## Non-policy release blockers and engineering notes

| # | Item | Evidence | Fix |
|---|---|---|---|
| N1 | **Release ships Google test AdMob IDs** (zero revenue; AdMob policy risk) | Merged manifest App ID `ca-app-pub-3940256099942544~3347511713`; BuildConfig `ADMOB_*=""` → `AdMobConfig.TEST_*` | Set the `vajrax.admob.*` keys; fail release on empty or test IDs |
| N2 | **No EEA/UK consent (AdMob EU User Consent Policy)** | No UMP | See GP-00002 |
| N3 | `today\'s` renders with a backslash | Compiled `strings.commonMain.cvr` | Remove `\` in strings.xml:465-466 |
| N4 | SDK init on boot and widget process starts (network on boot) | VajraApplication.kt:43-48 | Move ads init to MainActivity after consent |
| N5 | Crashlytics enabled in debug builds | VajraApplication.kt:44 | Disable for debuggable builds |
| N6 | `lint { checkReleaseBuilds = false }`; AarMetadata checks disabled | build.gradle.kts:132, 138-142 | Re-enable once the toolchain is upgraded |
| N7 | Unused `androidApp/src/main/AndroidManifest.xml` declares a non-existent provider | build.gradle.kts:99 points to src/androidMain | Delete the file |
| N8 | ProGuard keeps all of `io.ktor.**`, `androidx.compose.**`, `com.vajrax.ui.**` | proguard-rules.pro:27, 30-31 | Narrow the rules after the AGP upgrade |
| N9 | Debug default API URL still points at the old box address `192.168.203.180` | build.gradle.kts:108 | Debug only; update or read from local.properties |

## Reference Coverage Report

| # | Reference | Loaded | Findings | Notes |
|---|---|---|---|---|
| 1 | build-and-signing.md | ✅ | 1 | GP-00004 |
| 2 | permissions.md | ✅ | 1 | GP-00016 (AD_ID); §3.1–3.9 not triggered (no restricted permissions) |
| 3 | financial-declaration.md | ✅ | 1 | GP-00020; §4.3–4.5 Not Applicable (no loans/credit) |
| 4 | data-privacy.md | ✅ | 7 | GP-00001, 11, 12, 15, 17, 18, 19 |
| 5 | store-listing.md | ✅ | 3 | GP-00005, 06, 21 |
| 6 | deceptive-behavior.md | ✅ | 5 | GP-00001, 03, 06, 09, 10 |
| 7 | spyware-policy.md | ✅ | 1 | GP-00002; §11.4 Not Applicable (no SMS/call log) |
| 8 | device-abuse.md | ✅ | 0 | Clean: inexact alarms, no accessibility/overlay/VPN; FLAG_SECURE N/A |
| 9 | consent-flow.md | ✅ | 1 | GP-00002 |
| 10 | loan-harassment.md | ⏭ Not Applicable | 0 | Not a lending app; no contacts/SMS/call-log permissions |
| 11 | deployment.md | ✅ | 5 | GP-00008, 22, 23, 24, 25 |
| 12 | code-audit.md | ✅ | — | Used as grep pattern source |
| 13 | intellectual-property.md | ✅ | 2 | GP-00007, 13 |
| 14 | restricted-content.md | ✅ | 0 | Clean: strings, notifications, templates |

Coverage: 14/14 loaded, 1 marked Not Applicable.
Total findings: 15 (5 BLOCKER, 3 WARNING, 7 INFO).
Pending confirmation: 10 NEEDS_CONFIRMATION (not part of the verdict; require developer evidence to resolve).

## Launch Day Checklist

### Pre-submit
- [x] Target API ≥ 35 (36)
- [x] AAB builds
- [x] R8 + shrinkResources on
- [x] 16 KB alignment
- [x] FGS: none
- [x] No SMS/call log/contacts/location/media permissions
- [ ] AAB signed with the upload key (GP-00004)
- [ ] Real AdMob IDs; build fails on test IDs (N1)
- [ ] UMP consent + Welcome disclosure + Profile privacy options (GP-00002)
- [ ] Privacy policy single source, in-app = hosted (GP-00001)
- [ ] Rewarded reward made real or removed (GP-00003)
- [ ] `today\'s` string fix (N3); licences screen updated (GP-00007)
- [ ] AGP upgrade or minified smoke test (GP-00008)
- [x] Supabase code and `vajrax.supabase.*` build fields removed (GP-00010)
- [ ] Firestore rules deployed from `firebase/` and shown as live in the Firebase console (GP-00011)
- [ ] `mapping.txt` saved with every AAB; versionCode increased per upload

### Play Console
- [ ] Play App Signing enrolled
- [ ] Store listing: icon ✅, feature graphic, phone + tablet screenshots (GP-00005), copy from play-store-listing.md § 5
- [ ] Privacy policy URL live (GP-00025); `app-ads.txt` live
- [ ] Ads = Yes; Advertising ID = Advertising (GP-00016)
- [ ] Data safety per play-store-listing.md § 9
- [ ] Content rating (GP-00021); Target audience 18+; Financial features = none (GP-00020); Health = general wellness (GP-00024)
- [ ] Developer verification + app registration (GP-00023)

### Testing and submit
- [ ] Internal track smoke test on Android 8 / 16 / tablet, EEA consent path
- [ ] Closed test ≥12 testers × 14 days (GP-00022); pre-launch report clean
- [ ] Release notes 1.0; staged rollout 10 → 20 → 50 → 100 %; vitals + Crashlytics + AdMob invalid-traffic monitored

Financial, loan and harassment checklist items: Not Applicable (no financial features).
