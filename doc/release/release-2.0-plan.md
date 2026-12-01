# VAJRAX 2.0: online release plan (Android)

Release 1.0 is offline-only. 2.0 adds accounts, backup and sync, and community templates. 2.0 is an update of the same Play listing, so 1.0 users keep their data and their app keeps working if they never sign in.

## 1. Scope

| Feature | In 2.0 | Notes |
|---|---|---|
| Account: sign up, sign in, password reset, sign out | Yes | Optional. The app MUST stay fully usable without an account. |
| Backup and sync of habits, check-ins, notes, goals, reflections, templates | Yes | Last-write-wins sync with the VAJRAX server (`server/`, Ktor + PostgreSQL 17). |
| Account deletion in the app and on the web | Yes | Already built: Profile and `web/site/delete-account.html`. Play requires both. |
| Admin template library | Yes | Built: the app fetches it only when the library version changes. |
| Community templates (users upload, others browse) | Yes, after the rest is stable | Needs upload, moderation and reporting (section 5). |

## 2. Server

1. The server MUST be deployed and monitored before the 2.0 rollout starts: Cloud Run + Cloud SQL in `asia-south1` (`deploy/DEPLOY.md`). The owner runs the deployment with their Google Cloud account.
2. All traffic MUST use HTTPS. Release builds MUST point `vajrax.api.url` at the HTTPS server address.
3. `verifyReleaseConfig` currently fails when `vajrax.api.url` is set (the 1.0 rule). For 2.0 it MUST instead fail when the URL is empty or not `https://`.
4. The API stays versioned (`/v1/…`). A server change MUST NOT break any 2.x app still in use; breaking changes go to `/v2/`.
5. Health checks (`/healthz`, `/readyz`) MUST be wired to Cloud Run, with an alert on errors and on latency.

## 3. Updating from 1.0 (no data loss)

1. Same package `com.vajrax.android`, same app-signing key (Play App Signing), the same upload key or a Play-approved reset, and a higher `versionCode`.
2. Database: 1.0 ships schema version 3, which already contains the sync tables (`SyncOutbox`, `SyncMeta`, `SyncState`). Any further table change MUST add the next `N.sqm`. `ReleaseUpgradeTest` (frozen 1.0 database) MUST pass; release builds run it automatically.
3. First sign-in on a phone that already has 1.0 data MUST upload that data and MUST NOT replace or delete it. Signing in on a second phone MUST merge (the existing first-sync choice screen) and never silently overwrite.
4. Freeze a 2.0 database fixture (`release_2_0_user_db.sql`) the same way as the 1.0 one, and keep both fixtures in `ReleaseUpgradeTest`.
5. Test on real phones: install 1.0 from the internal track, use it for several days, then **update** (not reinstall) to 2.0 and check routine, history, reminders, widgets, and first sign-in.

## 4. Play Console (all MUST be done with the 2.0 upload)

| Item | Change for 2.0 |
|---|---|
| Data safety | Add: email address and name (account), user IDs, app activity and habit data stored on our server for backup and sync. Encrypted in transit. Users can request deletion (in app and web). Not shared, not sold. |
| Privacy policy | Bring back the account, server and sync wording (in git history, version of 5 Oct 2026), updated. Hosting region India (Mumbai). Same URL. |
| Terms | Restore the account sections. |
| In-app notice | Show a one-time "privacy policy updated" notice to updating users: the policy promises in-app notice of significant changes. |
| App access | If any feature needs a sign-in, give Google reviewers a test account and steps. |
| Account deletion | In-app path plus the web link `…/delete-account` in the Data deletion form. |
| Store listing | Describe backup and sync; new screenshots from the 2.0 release build. |
| Target API | Check Play's target-API deadline for that year before the upload. |
| Content rating | Answer again if community templates (user content) ship. |

## 5. Community templates

1. Discover MUST open with the bundled templates and make **no** network request.
2. The admin library: at most one version check per day; data is downloaded only when the version changed.
3. Community templates load only when the user opens the Community section: 20 per page, the next page on "Load more" or near the end of the list, cursor-based.
4. Sorting:
   - Top rated by an average that weighs the number of ratings (Bayesian), so one 5-star template doesn't outrank 200 ratings of 4.8.
   - New.
   - Most used.

   Filter: only templates with a description and at least 3 habits.
5. Search runs on the server, sent 400 ms after the user stops typing.
6. Fetched pages are cached on the phone for 24 h. The server answers "not modified" (ETag) when nothing changed. Switching tabs never refetches; refresh is pull-to-refresh only.
7. User content (Play UGC policy): uploading needs an account and acceptance of content rules. Every template has Report, the user can hide an author, and moderators can remove templates and suspend uploaders. A "Reported" queue MUST exist before uploads open.
8. Backend: the VAJRAX server and PostgreSQL, not Firestore. Firestore bills every document read and can't do rating sorts or text search cheaply. Firestore stays only for feedback.

## 6. Rollout

1. Internal track, then a closed test (at least 12 testers for 14 days if Play still requires it for the account), then production at 5 % → 20 % → 50 % → 100 %.
2. At each step watch Crashlytics, Android vitals (crash rate under 1.09 %, ANR rate under 0.47 %), server error rate and sync conflicts. Halt the rollout on regression; the server MUST keep serving 2.0 apps already updated.
3. Users who stay on 1.0 are unaffected: 1.0 never contacts the server.

## 7. Done before 2.0 work starts (in 1.0)

- Account and sync UI never shows in 1.0, debug included, unless `vajrax.api.url` is set.
- Release guard blocks a server URL in 1.0.
- Frozen 1.0 database and upgrade test.
- Sync tables are in the 1.0 schema.
