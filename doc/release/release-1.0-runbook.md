# VAJRAX 1.0: release runbook (Android, production)

The developer account predates 13 Nov 2023, so production can be released without the 12-tester closed test. Run an internal test first anyway: it checks the signed build from Play before any user gets it.

Owner = the Play Console and AdMob account holder. Agent = the coding assistant on the build machine. No step marked Owner may be done by the agent.

| # | Who | Step | Done when |
|---|---|---|---|
| 1 | Owner | **Upload key.** Run on the build machine: `keytool -genkeypair -v -keystore ~/keys/vajrax-upload.jks -alias vajrax-upload -keyalg RSA -keysize 4096 -validity 10000`. Choose the passwords yourself. Back the .jks file and the passwords up in two places; never commit them. | `~/keys/vajrax-upload.jks` exists |
| 2 | Owner | Create `keystore.properties` in the repo root (git-ignored): `vajrax.signing.storeFile=/home/…/keys/vajrax-upload.jks`, `vajrax.signing.storePassword=…`, `vajrax.signing.keyAlias=vajrax-upload`, `vajrax.signing.keyPassword=…` | file exists |
| 3 | Owner | **AdMob:** add the app (Android, not yet published), create 3 units: Banner, Rewarded "Ad-free day" (reward `ad_free_day` × 1), Interstitial "Routine break". Publish the GDPR and US-states messages. Max content rating PG. Put the 4 IDs in `local.properties`: `vajrax.admob.app_id`, `…banner_id`, `…rewarded_id`, `…interstitial_id` | IDs set |
| 4 | Owner | **Privacy policy online** at a stable HTTPS URL (the text is `doc/legal/privacy-policy.md`), and `app-ads.txt` on the website domain you will list | URL opens |
| 5 | Owner | **Firestore rules:** in `firebase/`: `npx firebase login`, then `npm run deploy:rules` | console shows the new rules |
| 6 | Agent | Build: `bash ./gradlew :androidApp:bundleRelease` (runs all tests and the release checks first). Verify the signature, the release AdMob App ID in the manifest, 16 KB alignment; keep `mapping.txt` | signed AAB + mapping |
| 7 | Agent | Smoke-test the minified release build on the emulator (journey with real ad units: no ad taps) | journey passes |
| 8 | Owner | **Play Console › Create app:** name "VAJRAX: Habits & Routines", app, free, default language English (US) | app created |
| 9 | Owner | **App content:** privacy policy URL; Ads: yes; App access: all functionality without special access; Content rating questionnaire; Target audience 13+ (not designed for children); Data safety from `play-store-listing.md` § 9; Advertising ID: yes (ads); Health apps: not a health app (general wellness); Financial features: none; Government and News: no | all green |
| 10 | Owner | **Store listing:** paste texts and upload graphics from `androidApp/src/main/play/` (icon, feature graphic, 8 phone, 8 seven-inch and 8 ten-inch tablet screenshots, with the alt texts in `play-store-listing.md` § 6); category Health & Fitness or Productivity; contact e-mail; website | listing saved |
| 11 | Owner | **Play App Signing:** accept Google-managed app signing on the first upload | enrolled |
| 12 | Owner | **Internal testing:** upload the AAB + `mapping.txt`, add yourself, install from the Play link, check onboarding, ads consent, a check-in, a reminder, a widget | works from Play |
| 13 | Owner | **Production:** same AAB, release notes from `play/release-notes/en-US/default.txt`, countries, staged rollout 20 % → 50 % → 100 % | sent for review |
| 14 | Owner + Agent | Watch Android vitals, Crashlytics and AdMob for 7 days; halt the rollout on a regression | stable |
| 15 | Owner | After it is live: link the app in AdMob to the Play listing; check `app-ads.txt` verification | AdMob linked |

Automation (optional, later): the `play/` folder follows Gradle Play Publisher. With a Play Console service account (owner creates it and keeps the JSON key off git), the agent could upload the listing and the AAB to the internal track; publishing to production stays an owner action.
