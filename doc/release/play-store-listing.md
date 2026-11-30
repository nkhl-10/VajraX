# VAJRAX — Google Play Store Listing & Console Data

Reference record of all Play Console metadata, store listing copy, and policy declarations for **VAJRAX** (`com.vajrax.android`).

---

## 1. App Details

| Field | Value |
|---|---|
| **App name** | `VAJRAX` |
| **Package name** | `com.vajrax.android` |
| **Default language** | `English (United States) – en-US` |
| **App or game** | `App` |
| **Free or paid** | `Free` |
| **Release artifact** | `androidApp/build/outputs/bundle/release/androidApp-release.aab` |
| **Deobfuscation mapping** | `androidApp/build/outputs/mapping/release/mapping.txt` |

---

## 2. Main Store Listing

- **Short description** *(73 / 80 chars)*:
  `Calm, offline-first habit & routine tracker with focus timer and widgets.`

- **Full description**:
  ```text
  VAJRAX is a minimal, offline-first habit and routine companion built for calm daily execution.

  Key Features:
  • Today Dashboard & Rotary Dial: Check in on habits in seconds with a clean, distraction-free layout.
  • Flexible Check-Ins: Track daily completions, numeric counts, timed focus sessions, and custom values.
  • Home-Screen Widgets: Log progress or see what's next right from your home screen ("Now" and "Today" widgets).
  • Reports, Streaks & Reflections: Review weekly and monthly completion trends, goals, and written reflections.
  • Custom Templates & Routines: Start from curated routines or build your own schedule.
  • Private & Offline-First: Your habits and check-ins stay stored locally on your device, with JSON export anytime.
  ```

- **App icon (512 × 512 px)**: `androidApp/src/androidMain/ic_launcher-playstore.png`

---

## 3. Store Settings

| Field | Value |
|---|---|
| **App or game** | `App` |
| **Category** | `Health & Fitness` *(or `Productivity`)* |
| **Tags** | `Activity tracker`, `Productivity`, `Lifestyle` |
| **Email address** | `nkhl0128@gmail.com` |
| **Phone number** | *(Not provided)* |
| **Website** | Public website hosting Privacy Policy & Home page |
| **External marketing** | `On` (Checked) |

---

## 4. App Content & Policy Declarations

### Privacy Policy & Terms
- Website copy files:
  - `doc/website/home.md`
  - `doc/website/privacy-policy.md`
  - `doc/website/terms-and-conditions.md`

### Ads & Advertising ID
- **Contains ads**: `Yes` (Google AdMob Banner + optional Rewarded ads on Dashboard)
- **Advertising ID (`AD_ID`)**: Declared for **Advertising or marketing**

### Target Audience and Content
- **Target age group**: `18 and over` *(or `13–15`, `16–17`, `18 and over` — never under 13)*
- **Could store listing appeal to children?**: `No`

### Health Features
- **General Wellness & Fitness**:
  - `Activity and fitness`
  - `Stress management, relaxation, mental acuity`
- **Clinical / Medical**: None selected (non-medical habit & wellness tracker)

### Data Safety
- **Collect or share required user data?**: `Yes`
- **Encrypted in transit?**: `Yes`
- **Account creation supported?**: `My app does not allow users to create an account` *(offline-only release; `API_BASE_URL` unset)*
- **External login?**: `No`
- **Data deletion request URL**: `No` *(no account creation)*

**Declared Data Types:**

| Data Type | Collection / Sharing | Requirement | Purpose |
|---|---|---|---|
| **Approximate location** | Collected & Shared (AdMob / Analytics) | Collected automatically | Analytics, Advertising or marketing |
| **Email address** | Collected only (Firestore `feedback`) | Optional (user choice) | App functionality, Developer communications |
| **App interactions** | Collected & Shared (AdMob / Analytics) | Collected automatically | Analytics, Advertising or marketing |
| **Crash logs** | Collected only (Firebase Crashlytics) | Collected automatically | App functionality, Analytics |
| **Diagnostics** | Collected only (Firebase Crashlytics / Analytics) | Collected automatically | App functionality, Analytics |
| **Device or other IDs** | Collected & Shared (`AD_ID` / Firebase ID) | Collected automatically | Analytics, Advertising or marketing, Fraud prevention, security, and compliance |
