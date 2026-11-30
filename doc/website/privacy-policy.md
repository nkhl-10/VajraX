# Privacy Policy — VAJRAX

**Effective Date:** 29 November 2026  
**Application:** VAJRAX (`com.vajrax.android`)

VAJRAX ("we", "our", or "us") respects your privacy and is committed to protecting it through this Privacy Policy. This document explains how information is handled when you use the **VAJRAX** mobile application and related services.

---

## 1. Overview

VAJRAX is designed with an offline-first architecture. Your habits, routines, check-ins, notes, goals, and reflections are stored locally on your device. To keep the app free, stable, and responsive to user feedback, VAJRAX integrates **Google AdMob** for advertisements and **Google Firebase** services (**Firebase Crashlytics**, **Google Analytics for Firebase**, and **Cloud Firestore**) for crash diagnostics, usage analytics, and in-app feedback. We do not sell your personal data.

---

## 2. Local Data Storage

All habit and routine data created within the app is stored locally on your device, including:
- Profile display name and optional email address (only if you enter them)
- Routines, habits, check-in history, notes, and skip reasons
- Goals, streaks, and written reflections
- App preferences (theme, reminder settings, and widget configuration)

You can export a full JSON copy of your local data anytime via **Profile → Export my data**, or delete it permanently via **Profile → Delete all data**.

---

## 3. In-App Feedback Data (Cloud Firestore)

When you voluntarily submit feedback via **Profile → Send feedback**, we collect and store:
- Your **email address**
- Your **feedback description**
- Technical context (**app version**, **platform**, **device model**, and **submission timestamp**)

This information is stored securely in **Google Cloud Firestore** solely to review your feedback, investigate bugs, and contact you if needed. To prevent spam, submissions are limited to once every 24 hours.

---

## 4. Third-Party Services, Ads & Analytics

VAJRAX uses trusted third-party SDKs provided by **Google LLC**, which may automatically collect certain device and diagnostic data:

- **Google AdMob (Advertising):** Serves banner ads and optional user-initiated rewarded ads. AdMob may collect and process your **Android Advertising ID (`AD_ID`)**, IP address (for approximate location), device information, and ad interaction data for ad delivery, frequency capping, fraud prevention, and measurement.
- **Google Analytics for Firebase:** Collects aggregated app usage events (such as app opens and feedback submission events), device model, OS version, and session metrics to improve app performance and features.
- **Firebase Crashlytics:** Collects crash logs, stack traces, non-fatal error logs, device state, and installation UUIDs to diagnose and fix crashes.

For more information on how Google handles data, please review Google's Privacy Policy:  
https://policies.google.com/privacy

---

## 5. Permissions Usage (Android)

VAJRAX requests only the necessary permissions:
- **Notifications (`POST_NOTIFICATIONS`) & Run at Startup (`RECEIVE_BOOT_COMPLETED`):** Used only to deliver and reschedule local habit reminders you turn on.
- **Internet & Network State (`INTERNET`, `ACCESS_NETWORK_STATE`):** Used to load AdMob ads, send Crashlytics/Analytics diagnostics, and submit voluntary feedback.
- **Advertising ID (`AD_ID`):** Used by Google AdMob for advertising and measurement.

VAJRAX does **not** access your contacts, camera, microphone, photos, SMS, call logs, or precise GPS location.

---

## 6. Data Security & Retention

- **Local Data:** Remains in your device's private app storage until you clear it in **Profile → Delete all data** or uninstall the app. Uninstalling the app or clearing app storage permanently deletes local data unless you exported a JSON backup.
- **Feedback Data:** Retained in Cloud Firestore only as long as needed to review and address user feedback.

---

## 7. Your Choices

- **Ad Personalization:** You can reset or limit your Advertising ID anytime in Android **Settings → Google → Ads**.
- **Data Export & Deletion:** Export or erase all local app data anytime inside **Profile**.
- **Feedback Deletion Requests:** Contact us at **nkhl0128@gmail.com** to request deletion of feedback submitted with your email.

---

## 8. Children's Privacy

VAJRAX is not directed at children under the age of 13, and we do not knowingly collect personal information from children under 13.

---

## 9. Changes to This Privacy Policy

We may update this Privacy Policy from time to time to reflect improvements or legal requirements. Updates will be posted on this page with a revised Effective Date.

---

## 10. Your Consent & Contact Information

By using VAJRAX, you agree to this Privacy Policy. If you have any questions, concerns, or requests regarding this Privacy Policy, contact:

- **Developer:** Nikhil Prajapati  
- **Email:** nkhl0128@gmail.com
