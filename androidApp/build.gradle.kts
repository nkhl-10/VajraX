import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.google.gms.google.services)
    alias(libs.plugins.google.firebase.crashlytics)
}

kotlin {
    androidTarget {
        // Same bytecode level as compileOptions below (BuildConfig is compiled by javac).
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    sourceSets {
        androidMain.dependencies {
            implementation(project(":shared"))
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.fragment)
            implementation(libs.koin.core)
            implementation(libs.coroutines.core)
            implementation(libs.datetime)
            implementation(libs.glance.appwidget)
            implementation(libs.work.runtime)
            implementation(libs.play.services.ads)
            implementation(libs.play.review)
            implementation(project.dependencies.platform(libs.firebase.bom))
            implementation(libs.firebase.crashlytics)
            implementation(libs.firebase.firestore)
        }
    }
}

// Local, untracked settings (local.properties): keys never live in source control.
val localProperties = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}

fun localSetting(key: String): String = (localProperties.getProperty(key) ?: "").replace("\"", "")

val signingProperties = Properties().apply {
    rootProject.file("keystore.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}

fun signingSetting(propKey: String, envKey: String): String =
    signingProperties.getProperty(propKey)
        ?: localProperties.getProperty(propKey)
        ?: System.getenv(envKey)
        ?: ""

val releaseStorePath = signingSetting("vajrax.signing.storeFile", "VAJRAX_KEYSTORE_PATH").trim().removeSurrounding("\"")
val releaseStorePassword = signingSetting("vajrax.signing.storePassword", "VAJRAX_KEYSTORE_PASSWORD")
val releaseKeyAlias = signingSetting("vajrax.signing.keyAlias", "VAJRAX_KEY_ALIAS").trim()
val releaseKeyPassword = signingSetting("vajrax.signing.keyPassword", "VAJRAX_KEY_PASSWORD")
val releaseKeystoreFile = releaseStorePath.takeIf { it.isNotEmpty() }?.let { rootProject.file(it) }
val hasReleaseSigning = releaseKeystoreFile?.exists() == true &&
    releaseStorePassword.isNotEmpty() &&
    releaseKeyAlias.isNotEmpty() &&
    releaseKeyPassword.isNotEmpty()

android {
    namespace = "com.vajrax.android"
    compileSdk = 36

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        applicationId = "com.vajrax.android"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        // VAJRAX server for accounts and sync (local.properties `vajrax.api.url`); empty = offline-only.
        buildConfigField("String", "API_BASE_URL", "\"${localSetting("vajrax.api.url")}\"")
        manifestPlaceholders["admobAppId"] = localSetting("vajrax.admob.app_id").ifEmpty { "ca-app-pub-3940256099942544~3347511713" }
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = releaseKeystoreFile
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    sourceSets {
        getByName("main") {
            manifest.srcFile("src/androidMain/AndroidManifest.xml")
            res.srcDirs("src/main/res")
            java.srcDirs("src/main/java")
        }
    }

    buildTypes {
        debug {
            // Offline like release 1.0 (no account or sync UI) unless local.properties sets vajrax.api.url
            // for 2.0 development against a server.
            buildConfigField("String", "API_BASE_URL", "\"${localSetting("vajrax.api.url")}\"")
            // Always use Google test ad unit IDs in debug builds to stay policy-safe.
            buildConfigField("String", "ADMOB_BANNER_ID", "\"ca-app-pub-3940256099942544/6300978111\"")
            buildConfigField("String", "ADMOB_REWARDED_ID", "\"ca-app-pub-3940256099942544/5224354917\"")
            buildConfigField("String", "ADMOB_INTERSTITIAL_ID", "\"ca-app-pub-3940256099942544/1033173712\"")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            buildConfigField("String", "ADMOB_BANNER_ID", "\"${localSetting("vajrax.admob.banner_id")}\"")
            buildConfigField("String", "ADMOB_REWARDED_ID", "\"${localSetting("vajrax.admob.rewarded_id")}\"")
            buildConfigField("String", "ADMOB_INTERSTITIAL_ID", "\"${localSetting("vajrax.admob.interstitial_id")}\"")
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    // Existing warnings live in lint-baseline.xml; new errors fail `lintDebug`. Refresh: `updateLintBaseline`.
    lint {
        baseline = file("lint-baseline.xml")
        abortOnError = true
        checkReleaseBuilds = false
        htmlReport = true
        xmlReport = true
    }
}

tasks.whenTaskAdded {
    if (name.contains("AarMetadata", ignoreCase = true)) {
        enabled = false
    }
}

// A release build must never ship Google's test ads or go out unsigned. Debug builds are not checked.
// For a throwaway local release build only: -Pvajrax.skipReleaseChecks=true (never for an upload).
val releaseAdIds = mapOf(
    "vajrax.admob.app_id" to localSetting("vajrax.admob.app_id"),
    "vajrax.admob.banner_id" to localSetting("vajrax.admob.banner_id"),
    "vajrax.admob.rewarded_id" to localSetting("vajrax.admob.rewarded_id"),
    "vajrax.admob.interstitial_id" to localSetting("vajrax.admob.interstitial_id")
)
val verifyReleaseConfig by tasks.registering {
    group = "verification"
    description = "Fails the release build on missing or test AdMob IDs, a missing upload key, a server URL, or failing tests."
    // The shared tests include ReleaseUpgradeTest: a 1.0 user's database must migrate and stay readable.
    dependsOn(":shared:testDebugUnitTest")
    // Plain values only: the configuration cache can't keep references to the build script.
    val adIds = releaseAdIds.toMap()
    val signed = hasReleaseSigning
    // 1.0 is offline-only: its Terms and privacy policy say the app has no accounts.
    val apiUrl = localSetting("vajrax.api.url")
    val skip = providers.gradleProperty("vajrax.skipReleaseChecks").orNull == "true"
    val testPublisher = "3940256099942544"
    doLast {
        if (skip) {
            logger.warn("vajrax.skipReleaseChecks=true: this release build is NOT for upload.")
            return@doLast
        }
        val problems = buildList {
            adIds.forEach { (key, value) ->
                when {
                    value.isBlank() -> add("$key is not set (local.properties)")
                    testPublisher in value -> add("$key is a Google test ID")
                }
            }
            if (!signed) add("upload key missing: set vajrax.signing.* (keystore.properties) or the VAJRAX_* env vars")
            if (apiUrl.isNotBlank()) {
                add("vajrax.api.url is set: release 1.0 is offline-only (no accounts per the Terms and privacy policy); empty it")
            }
        }
        check(problems.isEmpty()) {
            "Release build blocked (doc/release/play-store-listing.md § 2.4, § 3):\n- " + problems.joinToString("\n- ")
        }
    }
}
tasks.matching { it.name == "preReleaseBuild" }.configureEach { dependsOn(verifyReleaseConfig) }
