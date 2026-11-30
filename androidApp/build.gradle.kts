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
            implementation(project.dependencies.platform(libs.firebase.bom))
            implementation(libs.firebase.crashlytics)
            implementation(libs.firebase.analytics)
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
        buildConfigField("String", "SUPABASE_URL", "\"${localSetting("vajrax.supabase.url")}\"")
        buildConfigField("String", "SUPABASE_KEY", "\"${localSetting("vajrax.supabase.key")}\"")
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
            // Debug talks to the development server on the box unless local.properties says otherwise.
            buildConfigField("String", "API_BASE_URL", "\"${localSetting("vajrax.api.url").ifEmpty { "http://192.168.203.180:8080" }}\"")
            // Always use Google test ad unit IDs in debug builds to stay policy-safe.
            buildConfigField("String", "ADMOB_BANNER_ID", "\"ca-app-pub-3940256099942544/6300978111\"")
            buildConfigField("String", "ADMOB_REWARDED_ID", "\"ca-app-pub-3940256099942544/5224354917\"")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            buildConfigField("String", "ADMOB_BANNER_ID", "\"${localSetting("vajrax.admob.banner_id")}\"")
            buildConfigField("String", "ADMOB_REWARDED_ID", "\"${localSetting("vajrax.admob.rewarded_id")}\"")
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
