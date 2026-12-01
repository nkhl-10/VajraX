package com.vajrax.ui.features.legal

import com.vajrax.platform.isWebPlatform

/**
 * In-app legal documents, bundled so they can be read offline. The privacy policy and terms are
 * generated from the Markdown files in doc/legal, which the website also publishes (LegalTextsMatchPublicCopiesTest
 * fails when they differ). Change [EFFECTIVE_DATE] whenever the substance changes.
 */
enum class LegalDoc(val title: String) {
    PRIVACY("Privacy policy"),
    TERMS("Terms of use"),
    HEALTH("Health notice"),
    LICENSES("Open-source licenses");

    companion object {
        fun of(name: String): LegalDoc = entries.firstOrNull { it.name == name } ?: PRIVACY
    }
}

/** [bullets] render as a list under the section's [paragraphs]. */
data class LegalSection(val heading: String?, val paragraphs: List<String>, val bullets: List<String> = emptyList())

object LegalTexts {
    const val EFFECTIVE_DATE = "30 November 2026"

    fun sections(doc: LegalDoc): List<LegalSection> = when (doc) {
        LegalDoc.PRIVACY -> privacy
        LegalDoc.TERMS -> terms
        LegalDoc.HEALTH -> health
        LegalDoc.LICENSES -> licenses
    }

    private val privacy = listOf(
        LegalSection(
            "In short",
            listOf(
                "Your habits, routines and notes stay on your device. VAJRAX has no account and never uploads them. " +
                    "The app is free and shows ads from Google AdMob, sends crash reports so we can fix problems, and " +
                    "sends the feedback you choose to write. We never sell your data."
            )
        ),
        LegalSection(
            "Data that stays on your device",
            listOf(
                "Everything you enter is kept in the app's private storage, which other apps cannot read. We cannot " +
                    "see it."
            ),
            listOf(
                "Your name and email, only if you add them to your profile",
                "Your goals, wake-up time and preferences",
                "Routines, habits, check-ins, notes, skip reasons, goals and reflections",
                "Reminder, widget and display settings"
            )
        ),
        LegalSection(
            "Ads (Google AdMob)",
            listOf(
                "VAJRAX shows a banner on the Today and Report screens and, now and then, a full-screen ad after you " +
                    "start a routine from a template (at most once every 6 hours, and never when you open the app). You " +
                    "can also choose to watch a rewarded ad to hide all ads for 24 hours. Google AdMob, a service of " +
                    "Google LLC, chooses and serves these ads. To do so, Google may collect your device's advertising ID, " +
                    "your IP address (from which it can estimate an approximate location), device and app information, " +
                    "and how you interact with ads. Google uses this to deliver and measure ads, limit how often you see " +
                    "the same ad and prevent fraud, and, only if you allow it, to personalise ads.",
                "In the European Economic Area, the UK and Switzerland, and wherever else the law requires it, the " +
                    "app asks for your choice on Google's consent form before any ad is requested. You can change it at " +
                    "any time in Profile › Ad privacy options. On any phone you can reset or delete your advertising ID " +
                    "in the phone's settings.",
                "Your habit data is never shared with Google or used for ads."
            )
        ),
        LegalSection(
            "Crash reports (Firebase Crashlytics)",
            listOf(
                "If the app crashes or hits an error, Firebase Crashlytics, a service of Google LLC, sends us a crash " +
                    "report: the error and where it happened in the code, the app version, device model, Android version, " +
                    "a random installation identifier and short technical log lines. Crash reports never include your " +
                    "habits, notes or profile. They start only after you tap Get started on the welcome screen, and you " +
                    "can turn them off at any time in Profile › Crash reports."
            )
        ),
        LegalSection(
            "Feedback (Cloud Firestore)",
            listOf(
                "When you send feedback from Profile › Send feedback, we store the email address and message you " +
                    "enter, with the app version, platform, device model and time, in Google Cloud Firestore. We use it " +
                    "only to read your feedback, fix problems and reply to you. You can send feedback once every 24 " +
                    "hours."
            )
        ),
        LegalSection(
            "Who receives data",
            emptyList(),
            listOf(
                "Google LLC, which runs AdMob, Firebase Crashlytics and Cloud Firestore for us under its own terms " +
                    "and privacy policy (https://policies.google.com/privacy). Google may process this data on servers " +
                    "outside your country.",
                "Authorities, only when the law requires it"
            )
        ),
        LegalSection(
            null,
            listOf(
                "We do not sell your data or share it with anyone else, and the app has no other analytics or " +
                    "trackers."
            )
        ),
        LegalSection(
            "How long data is kept",
            emptyList(),
            listOf(
                "Data on your device: until you delete it in Profile › Delete all data, clear the app's storage or " +
                    "uninstall the app",
                "Crash reports: 90 days",
                "Feedback: as long as we need it to handle your message; ask us and we delete it sooner",
                "Ad data: as described in Google's retention policy " +
                    "(https://policies.google.com/technologies/retention)"
            )
        ),
        LegalSection(
            "Your choices and rights",
            emptyList(),
            listOf(
                "Ads: where the law requires a choice, change your consent in Profile › Ad privacy options; on any " +
                    "phone, reset or delete your advertising ID in your phone's settings",
                "Crash reports: turn them off in Profile › Crash reports",
                "Your habit data: Profile › Export my data saves a full copy as a JSON file, and Profile › Delete all " +
                    "data erases it",
                "Depending on where you live (for example the EU or UK GDPR, India's Digital Personal Data Protection " +
                    "Act or California's CCPA), you may also have the right to access, correct, delete or object to the " +
                    "use of your data. Contact us and we will reply within 30 days"
            )
        ),
        LegalSection(
            "Permissions (Android)",
            emptyList(),
            listOf(
                "Internet and network state: to load ads, send crash reports and send the feedback you write",
                "Advertising ID: used by Google AdMob for ads and ad measurement",
                "Notifications: to show the habit reminders you turn on",
                "Run at start-up: to restore your reminders after the phone restarts"
            )
        ),
        LegalSection(
            null,
            listOf(
                "The app does not ask for location, contacts, photos, camera, microphone or your files."
            )
        ),
        LegalSection(
            "Device backup",
            listOf(
                "If backup is on for your phone, Android may include VAJRAX data in your device backup so you can " +
                    "restore it on a new phone. Google handles these backups under your Google account settings; we " +
                    "cannot access them."
            )
        ),
        LegalSection(
            "Reminders, widgets and exports",
            listOf(
                "Reminders and widgets can show habit names on the lock screen and home screen. To keep them private, " +
                    "choose Generic or No details in Profile › Notifications, and hide names on the widget.",
                "An export file holds your full history and notes. It is saved only where you choose; keep it and " +
                    "share it with care."
            )
        ),
        LegalSection(
            "Security",
            listOf(
                "Your data on the phone is protected by Android's app sandbox. Crash reports, feedback and ad " +
                    "requests travel over encrypted connections (HTTPS)."
            )
        ),
        LegalSection(
            "Accounts",
            listOf(
                "The Android app has no accounts. Your habits are never sent to our servers."
            )
        ),
        LegalSection(
            "Children",
            listOf(
                "VAJRAX is not directed at children under 13, and we do not knowingly collect personal information " +
                    "from them."
            )
        ),
        LegalSection(
            "Changes",
            listOf(
                "We will update this policy and its effective date before we change how your data is handled, and " +
                    "tell you in the app about significant changes."
            )
        ),
        LegalSection(
            "Contact",
            listOf(
                "Nikhil Prajapati, nkhl0128@gmail.com. You can also use the developer contact details on the VAJRAX " +
                    "page in Google Play."
            )
        )
    )

    private val terms = listOf(
        LegalSection(
            "Using VAJRAX",
            listOf(
                "You may use VAJRAX for your own personal habit tracking. You must be at least 13 years old, or the " +
                    "minimum age required where you live, to use it."
            )
        ),
        LegalSection(
            "Ads",
            listOf(
                "VAJRAX is free and shows ads served by Google AdMob: banners on some screens and, now and then, a " +
                    "full-screen ad after you start a routine from a template. Watching a rewarded ad is always your " +
                    "choice; its reward (24 hours without ads) has no cash value and cannot be transferred."
            )
        ),
        LegalSection(
            "Your data",
            listOf(
                "Your data belongs to you. It stays on your device, so we cannot restore it if it is lost; use Export " +
                    "my data or your device backup to keep a copy."
            )
        ),
        LegalSection(
            "Accounts",
            listOf(
                "The Android app has no accounts. Your habits are never sent to our servers."
            )
        ),
        LegalSection(
            "Fair use",
            listOf(
                "Don't misuse VAJRAX or its feedback form: no attempts to break or overload it, to tamper with its " +
                    "ads, or to use it for anything unlawful."
            )
        ),
        LegalSection(
            "Changes to the app",
            listOf(
                "We may change VAJRAX or remove features. The app keeps working on your device without any server of " +
                    "ours."
            )
        ),
        LegalSection(
            "Templates and health",
            listOf(
                "Templates are general suggestions. Change or skip anything that isn't right for you. VAJRAX is not " +
                    "medical advice; see the Health notice."
            )
        ),
        LegalSection(
            "Health notice",
            listOf(
                "VAJRAX helps you plan and track habits. It is not a medical device and does not diagnose, treat or " +
                    "prevent any condition.",
                "Templates that involve exercise, fasting, cold showers, sleep changes or diet are general wellness " +
                    "ideas, not advice for you personally. Talk to a doctor or qualified professional before starting " +
                    "them, especially if you have a health condition, are pregnant or take medication.",
                "Stop any activity that causes pain, dizziness or discomfort. Report figures describe your own " +
                    "check-ins. They are not health measurements."
            )
        ),
        LegalSection(
            "No warranty",
            listOf(
                "VAJRAX is provided as is, without warranties of any kind, to the extent the law allows."
            )
        ),
        LegalSection(
            "Liability",
            listOf(
                "To the extent the law allows, we are not liable for indirect or consequential losses from using the " +
                    "app, including lost data."
            )
        ),
        LegalSection(
            "Your rights",
            listOf(
                "Nothing in these terms limits rights you have under the consumer laws of your country."
            )
        ),
        LegalSection(
            "Changes",
            listOf(
                "These terms may change. The effective date above changes when they do, and we tell you in the app " +
                    "about significant changes."
            )
        )
    )

    private val health = listOf(
        LegalSection(
            null,
            listOf(
                "VAJRAX helps you plan and track habits. It is not a medical device and does not diagnose, treat or " +
                    "prevent any condition.",
                "Templates that involve exercise, fasting, cold showers, sleep changes or diet are general wellness " +
                    "ideas, not advice for you personally. Talk to a doctor or qualified professional before starting " +
                    "them, especially if you have a health condition, are pregnant or take medication.",
                "Stop any activity that causes pain, dizziness or discomfort.",
                "Report figures describe your own check-ins. They are not health measurements."
            )
        )
    )

    private const val APACHE = "Apache License 2.0"

    private val licenses = listOf(
        LegalSection(
            "Libraries",
            listOf(
                "VAJRAX is built with the open-source software below. Libraries marked $APACHE are licensed under " +
                    "the Apache License, Version 2.0 (https://www.apache.org/licenses/LICENSE-2.0) and are " +
                    "distributed on an \"AS IS\" basis, without warranties or conditions of any kind."
            ),
            buildList {
                addAll(
                    listOf(
                        "Kotlin, kotlinx.coroutines, kotlinx-datetime, kotlinx.serialization · JetBrains s.r.o. · $APACHE",
                        "Compose Multiplatform, Navigation · JetBrains s.r.o. and The Android Open Source Project · $APACHE",
                        "AndroidX Activity, Core, Fragment, Lifecycle, Glance, WorkManager · The Android Open Source " +
                            "Project · $APACHE",
                        "Firebase Crashlytics, Cloud Firestore · Google LLC · $APACHE",
                        "Koin · Kotzilla and Koin contributors · $APACHE",
                        "SQLDelight · Square, Inc. · $APACHE",
                        "Ktor · JetBrains s.r.o. · $APACHE",
                        "OkHttp, Okio · Square, Inc. · $APACHE"
                    )
                )
                // The web app's own libraries are listed only there.
                if (isWebPlatform) {
                    add("Web app: sql.js · sql.js contributors · MIT License; js-joda · js-joda contributors · BSD 3-Clause License")
                }
            }
        ),
        LegalSection(
            "Google Play services",
            listOf(
                "Google Mobile Ads SDK and the User Messaging Platform (ads and the ad consent form) · Google LLC · " +
                    "Android Software Development Kit License (https://developer.android.com/studio/terms) and the " +
                    "Google Mobile Ads SDK terms (https://developers.google.com/admob/terms).",
                "Google Play In-App Review library (the rating prompt) · Google LLC · Play Core Software " +
                    "Development Kit Terms of Service (https://developer.android.com/guide/playcore/license)."
            )
        ),
        LegalSection(
            "Lucide icons · ISC License",
            listOf(
                "Copyright (c) for portions of Lucide are held by Cole Bemis 2013-2022 as part of Feather (MIT). " +
                    "All other copyright (c) for Lucide are held by Lucide Contributors 2022.",
                "Permission to use, copy, modify, and/or distribute this software for any purpose with or without fee " +
                    "is hereby granted, provided that the above copyright notice and this permission notice appear in " +
                    "all copies.",
                "THE SOFTWARE IS PROVIDED \"AS IS\" AND THE AUTHOR DISCLAIMS ALL WARRANTIES WITH REGARD TO THIS " +
                    "SOFTWARE INCLUDING ALL IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS. IN NO EVENT SHALL THE " +
                    "AUTHOR BE LIABLE FOR ANY SPECIAL, DIRECT, INDIRECT, OR CONSEQUENTIAL DAMAGES OR ANY DAMAGES " +
                    "WHATSOEVER RESULTING FROM LOSS OF USE, DATA OR PROFITS, WHETHER IN AN ACTION OF CONTRACT, " +
                    "NEGLIGENCE OR OTHER TORTIOUS ACTION, ARISING OUT OF OR IN CONNECTION WITH THE USE OR PERFORMANCE " +
                    "OF THIS SOFTWARE."
            )
        )
    )
}
