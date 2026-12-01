package com.vajrax.android

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.format.DateFormat
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.vajrax.android.privacy.CrashReporting
import com.vajrax.android.reminders.ReminderReceiver
import com.vajrax.android.widget.NowWidgetReceiver
import com.vajrax.android.widget.TodayWidgetReceiver
import com.vajrax.app.VajraApp
import com.vajrax.core.time.TimeFormat
import com.vajrax.platform.PlatformActions
import com.vajrax.platform.SHOW_HABIT_PREFIX
import com.vajrax.ui.ads.AdsGate

class MainActivity : ComponentActivity() {

    private var pendingExport: String? = null
    private var exportCallback: ((Boolean) -> Unit)? = null
    private var permissionCallback: ((Boolean) -> Unit)? = null
    private var barsDark: Boolean? = null
    private val tilt = com.vajrax.platform.DeviceTilt()
    private val openHabit = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    private val tiltSensor by lazy { TiltSensor(this, tilt) }

    private val createDocument = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val content = pendingExport
        val ok = if (uri != null && content != null) {
            runCatching {
                contentResolver.openOutputStream(uri)?.use { it.write(content.toByteArray(Charsets.UTF_8)) } != null
            }.getOrDefault(false)
        } else false
        pendingExport = null
        exportCallback?.invoke(ok)
        exportCallback = null
    }

    private val requestPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionCallback?.invoke(granted)
        permissionCallback = null
    }

    private val platform = object : PlatformActions {
        override fun exportFile(fileName: String, content: String, onResult: (Boolean) -> Unit) {
            pendingExport = content
            exportCallback = onResult
            createDocument.launch(fileName)
        }

        override fun notificationsPermitted(): Boolean =
            Build.VERSION.SDK_INT < 33 ||
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

        override fun requestNotificationPermission(onResult: (Boolean) -> Unit) {
            if (notificationsPermitted()) {
                onResult(true)
                return
            }
            permissionCallback = onResult
            requestPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        override fun setSystemBarsDark(dark: Boolean) {
            if (barsDark == dark) return
            barsDark = dark
            val style = if (dark) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
        }

        override val supportsBackdropBlur: Boolean get() = Build.VERSION.SDK_INT >= 31

        override val deviceTilt get() = tilt

        override val openHabitRequest: kotlinx.coroutines.flow.StateFlow<String?> get() = openHabit

        override fun consumeOpenHabitRequest() {
            openHabit.value = null
        }

        override fun canPinWidget(): Boolean =
            AppWidgetManager.getInstance(this@MainActivity).isRequestPinAppWidgetSupported

        override fun requestPinWidget(list: Boolean) {
            val manager = AppWidgetManager.getInstance(this@MainActivity)
            if (manager.isRequestPinAppWidgetSupported) {
                val provider = if (list) TodayWidgetReceiver::class.java else NowWidgetReceiver::class.java
                manager.requestPinAppWidget(ComponentName(this@MainActivity, provider), null, null)
            }
        }

        override fun openNotificationSettings() {
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            runCatching { startActivity(intent) }.onFailure {
                startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.fromParts("package", packageName, null)))
            }
        }

        override fun sendTestReminder() {
            sendBroadcast(Intent(this@MainActivity, ReminderReceiver::class.java).setAction(ReminderReceiver.ACTION_TEST))
        }

        override val appVersion: String
            get() = runCatching { packageManager.getPackageInfo(packageName, 0).versionName }.getOrNull() ?: "1.0"

        override val supportsFeedback: Boolean = true

        override fun feedbackCooldownRemainingMs(): Long {
            val prefs = getSharedPreferences(FEEDBACK_PREFS, MODE_PRIVATE)
            val lastAt = prefs.getLong(KEY_LAST_FEEDBACK_AT, 0L)
            if (lastAt <= 0L) return 0L
            return (FEEDBACK_COOLDOWN_MS - (System.currentTimeMillis() - lastAt)).coerceAtLeast(0L)
        }

        override fun submitFeedback(email: String, description: String, onResult: (Boolean, String?) -> Unit) {
            if (feedbackCooldownRemainingMs() > 0L) {
                onResult(false, "You can submit your next feedback after 24 hours.")
                return
            }
            val payload = hashMapOf(
                "email" to email.trim(),
                "description" to description.trim(),
                "appVersion" to appVersion,
                "platform" to "android",
                "deviceModel" to "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}",
                "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("feedback")
                .add(payload)
                .addOnSuccessListener {
                    getSharedPreferences(FEEDBACK_PREFS, MODE_PRIVATE)
                        .edit()
                        .putLong(KEY_LAST_FEEDBACK_AT, System.currentTimeMillis())
                        .apply()
                    onResult(true, null)
                }
                .addOnFailureListener { error ->
                    com.google.firebase.crashlytics.FirebaseCrashlytics.getInstance().recordException(error)
                    onResult(false, error.localizedMessage ?: "Failed to send feedback")
                }
        }

        override fun acceptPrivacyNotice() = CrashReporting.acceptNotice(this@MainActivity)

        override val supportsCrashReports: Boolean = true

        override fun crashReportsEnabled(): Boolean = CrashReporting.userEnabled(this@MainActivity)

        override fun setCrashReportsEnabled(enabled: Boolean) = CrashReporting.setUserEnabled(this@MainActivity, enabled)

        override val adPrivacyOptionsRequired: Boolean get() = AdsGate.privacyOptionsRequired

        override fun showAdPrivacyOptions() = AdsGate.showPrivacyOptions(this@MainActivity)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // Google UMP consent check on every launch; ads start only once it allows them.
        AdsGate.gatherConsent(this)
        setContent { VajraApp(platform) }
        if (savedInstanceState == null) handleShortcut(intent)
    }

    override fun onResume() {
        super.onResume()
        // The 12/24-hour setting can change while the app is in the background.
        TimeFormat.use24Hour = DateFormat.is24HourFormat(this)
        tiltSensor.start()
    }

    override fun onPause() {
        tiltSensor.stop()
        super.onPause()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShortcut(intent)
    }

    /** App-icon long-press shortcuts (res/xml/shortcuts.xml), and widgets opening a habit. */
    private fun handleShortcut(intent: Intent?) {
        intent ?: return
        // Relaunched from Recents: the original intent comes back; don't open that habit again.
        if (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0) {
            intent.removeExtra(EXTRA_OPEN_OCCURRENCE)
            intent.removeExtra(EXTRA_SHOW_OCCURRENCE)
            return
        }
        // Widget "Start"/"Log" runs the check-in; a reminder tap only shows it.
        val run = intent.getStringExtra(EXTRA_OPEN_OCCURRENCE)
        val show = intent.getStringExtra(EXTRA_SHOW_OCCURRENCE)
        if (run != null || show != null) {
            openHabit.value = run ?: (SHOW_HABIT_PREFIX + show)
            // Consume them so a configuration change doesn't open the habit again.
            intent.removeExtra(EXTRA_OPEN_OCCURRENCE)
            intent.removeExtra(EXTRA_SHOW_OCCURRENCE)
            return
        }
        val list = when (intent.action) {
            ACTION_ADD_WIDGET_TODAY -> true
            ACTION_ADD_WIDGET_NOW -> false
            else -> return
        }
        if (platform.canPinWidget()) {
            platform.requestPinWidget(list)
        } else {
            Toast.makeText(this, getString(R.string.widget_pin_manual), Toast.LENGTH_LONG).show()
        }
        // Consume the action so a configuration change doesn't ask again.
        intent.action = Intent.ACTION_MAIN
    }

    companion object {
        private const val FEEDBACK_PREFS = "vajrax_feedback_prefs"
        private const val KEY_LAST_FEEDBACK_AT = "last_submitted_at_ms"
        private const val FEEDBACK_COOLDOWN_MS = 24L * 60L * 60L * 1000L
        const val ACTION_ADD_WIDGET_TODAY = "com.vajrax.android.action.ADD_WIDGET_TODAY"
        const val ACTION_ADD_WIDGET_NOW = "com.vajrax.android.action.ADD_WIDGET_NOW"
        /** Widget "Start" / "Log": open Home on this occurrence (timer or value entry). */
        const val EXTRA_OPEN_OCCURRENCE = "open_occurrence"

        /** Reminder tap: open Home with this occurrence's check-in sheet, nothing more. */
        const val EXTRA_SHOW_OCCURRENCE = "show_occurrence"
    }
}
