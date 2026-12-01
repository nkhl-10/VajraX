package com.vajrax.platform

import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * UI-triggered platform capabilities. Android implements these in MainActivity
 * (Storage Access Framework export, POST_NOTIFICATIONS permission); other targets use no-ops.
 */
interface PlatformActions {
    /** Lets the user pick where to save [content]; never uploads anywhere. */
    fun exportFile(fileName: String, content: String, onResult: (ExportResult) -> Unit)
    fun notificationsPermitted(): Boolean
    fun requestNotificationPermission(onResult: (Boolean) -> Unit)
    /** Status / navigation bar icon contrast for the in-app theme. */
    fun setSystemBarsDark(dark: Boolean) {}
    /** Live backdrop blur for glass surfaces (Android 12+); otherwise a more opaque tint is used. */
    val supportsBackdropBlur: Boolean get() = false
    /** Whether the launcher supports adding the Today widget from inside the app. */
    fun canPinWidget(): Boolean = false
    /** [list] = the "Today" list widget (every habit); otherwise the compact "Now" widget. */
    fun requestPinWidget(list: Boolean) {}
    /** Opens the system notification settings for this app (after the permission was denied). */
    fun openNotificationSettings() {}

    /**
     * Occurrence the app was opened for from outside, or null. A bare id comes from a widget's
     * "Start" or "Log" and runs that check-in (a timer starts); "[SHOW_HABIT_PREFIX]<id>" comes from
     * a reminder tap and only opens the habit's check-in sheet. Home handles it once and calls
     * [consumeOpenHabitRequest].
     */
    val openHabitRequest: StateFlow<String?> get() = NoOpenRequest
    fun consumeOpenHabitRequest() {}
    /** Live gyroscope tilt for shadows; null where the platform has none. */
    val deviceTilt: DeviceTilt? get() = null
    /** Posts a reminder for the current habit right away so the user can check how reminders look. */
    fun sendTestReminder() {}
    val appVersion: String

    /** The web keeps data in the account (no lasting local storage), so it starts at sign-in. */
    val requiresAccount: Boolean get() = false

    /** Home-screen widgets exist (Android). */
    val supportsWidgets: Boolean get() = true

    /** Habit reminders can ring (not in the browser). */
    val supportsReminders: Boolean get() = true

    /** In-app feedback backed by cloud storage (Android). */
    val supportsFeedback: Boolean get() = false

    /** Milliseconds remaining before the next feedback can be submitted (0 = allowed now). */
    fun feedbackCooldownRemainingMs(): Long = 0L

    /** Submits feedback and invokes [onResult] with (success, errorMessageOrNull). */
    fun submitFeedback(email: String, description: String, onResult: (Boolean, String?) -> Unit) {
        onResult(false, "Unavailable on this platform")
    }

    /**
     * The user tapped Get started (or sign in) under the Welcome notice that names ads and crash
     * reports. Android starts crash reporting from here on (unless turned off in Profile).
     */
    fun acceptPrivacyNotice() {}

    /** Crash reports can be sent (Android: Firebase Crashlytics), so Profile shows their switch. */
    val supportsCrashReports: Boolean get() = false

    /** The user's Profile › Crash reports switch. */
    fun crashReportsEnabled(): Boolean = false
    fun setCrashReportsEnabled(enabled: Boolean) {}

    /**
     * Where the law requires it (EEA, UK, Switzerland, some US states) the user must be able to
     * reopen the ad consent form; Profile then shows "Ad privacy options". Read in composition.
     */
    val adPrivacyOptionsRequired: Boolean get() = false
    fun showAdPrivacyOptions(onError: () -> Unit = {}) {}

    /** The app has a store page (Android: Google Play), so Profile › About shows "Rate VAJRAX". */
    val supportsStoreRating: Boolean get() = false
    fun openStoreListing() {}

    /**
     * The user just finished every habit for the day. The platform may ask for a store review here,
     * rarely (Android: Google Play in-app review, with its own limits on top of ours).
     */
    fun onGoodMoment() {}
}

/** See [PlatformActions.openHabitRequest]. */
const val SHOW_HABIT_PREFIX = "show:"

enum class ExportResult { SAVED, CANCELLED, FAILED }

private val NoOpenRequest: StateFlow<String?> = MutableStateFlow(null)

object NoopPlatformActions : PlatformActions {
    override fun exportFile(fileName: String, content: String, onResult: (ExportResult) -> Unit) =
        onResult(ExportResult.CANCELLED)
    override fun notificationsPermitted(): Boolean = false
    override fun requestNotificationPermission(onResult: (Boolean) -> Unit) = onResult(false)
    override val appVersion: String = "1.0"
}

val LocalPlatformActions = staticCompositionLocalOf<PlatformActions> { NoopPlatformActions }
