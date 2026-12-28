import java.io.StringReader
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val versionPropsText = providers
    .fileContents(rootProject.layout.projectDirectory.file("version.properties"))
    .asText
    .get()
val versionProps = Properties().apply { load(StringReader(versionPropsText)) }

val appVersionMajor = versionProps.getProperty("VERSION_MAJOR")?.trim()?.toInt()
    ?: error("VERSION_MAJOR tidak ditemukan di version.properties")
val appVersionMinor = versionProps.getProperty("VERSION_MINOR")?.trim()?.toInt()
    ?: error("VERSION_MINOR tidak ditemukan di version.properties")
val appVersionPatch = versionProps.getProperty("VERSION_PATCH")?.trim()?.toInt()
    ?: error("VERSION_PATCH tidak ditemukan di version.properties")
val appVersionBuild = versionProps.getProperty("VERSION_BUILD")?.trim()?.toInt() ?: 0

val computedVersionCode =
    (appVersionMajor * 1_000_000) +
        (appVersionMinor * 10_000) +
        (appVersionPatch * 100) +
        appVersionBuild
val computedVersionName = "$appVersionMajor.$appVersionMinor.$appVersionPatch"

// Kunci rilis: env var CI (SIGNING_* / KEYSTORE_FILE) diutamakan, lalu fallback ANDROID_KEYSTORE_* dan keystore.properties lokal.
val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

fun signingValue(envNames: List<String>, propertyName: String): String? =
    envNames.firstNotNullOfOrNull { System.getenv(it)?.takeIf { v -> v.isNotBlank() } }
        ?: keystoreProperties.getProperty(propertyName)?.takeIf { it.isNotBlank() }

val releaseStoreFile = signingValue(listOf("KEYSTORE_FILE", "ANDROID_KEYSTORE_PATH"), "storeFile")
    ?.let { rootProject.file(it) }
val releaseStorePassword = signingValue(listOf("SIGNING_STORE_PASSWORD", "ANDROID_KEYSTORE_PASSWORD"), "storePassword")
val releaseKeyAlias = signingValue(listOf("SIGNING_KEY_ALIAS", "ANDROID_KEY_ALIAS"), "keyAlias")
val releaseKeyPassword = signingValue(listOf("SIGNING_KEY_PASSWORD", "ANDROID_KEY_PASSWORD"), "keyPassword")
val hasReleaseSigning = releaseStoreFile?.exists() == true &&
    !releaseStorePassword.isNullOrBlank() &&
    !releaseKeyAlias.isNullOrBlank() &&
    !releaseKeyPassword.isNullOrBlank()

android {
    namespace = "com.massbim.adhunter"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "com.massbim.adhunter"
        minSdk = 26
        targetSdk = 37
        versionCode = computedVersionCode
        versionName = computedVersionName
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = releaseStoreFile
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        if (hasReleaseSigning) {
            getByName("debug").signingConfig = signingConfigs.getByName("release")
        }
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            if (hasReleaseSigning) signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.12.00")
    implementation(composeBom)

    implementation("com.github.bimofakot.android-core:core-common:v0.5.0")

    implementation("androidx.core:core-ktx:1.20.0")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")

    debugImplementation("androidx.compose.ui:ui-tooling")

    testImplementation("junit:junit:4.13.2")
}
