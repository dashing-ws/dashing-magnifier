import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        keystorePropertiesFile.inputStream().use { load(it) }
    }
}

android {
    namespace = "com.dashingmagnifier.app"

    // Target the newest stable API (37 / Android 17). Google Play only requires 36 by
    // Aug 31, 2026, but targeting 37 also satisfies the Aug 31, 2027 deadline, so the next
    // forced update is Aug 31, 2028. See PUBLISHING.md for the deadline table.
    compileSdk = 37

    defaultConfig {
        applicationId = "com.dashingmagnifier.app"

        // API 35 (Android 15) is the floor where the framework itself enforces edge-to-edge
        // for targetSdk 35+. That lets MainActivity skip enableEdgeToEdge(), whose internals
        // pull six APIs deprecated in API 35 into the DEX (Play flags them). On API 34 there
        // is no non-deprecated way to go edge-to-edge, so 35 is the floor.
        minSdk = 35
        targetSdk = 37
        versionCode = 6
        versionName = "1.2.0"
    }

    signingConfigs {
        create("release") {
            if (keystorePropertiesFile.exists()) {
                storeFile = file(keystoreProperties["storeFile"] as String)
                storePassword = keystoreProperties["storePassword"] as String
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = if (keystorePropertiesFile.exists()) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // AGP 9 built-in Kotlin: jvmTarget defaults to compileOptions.targetCompatibility (17),
    // so the old kotlinOptions block is no longer needed.

    buildFeatures {
        compose = true
    }
}

dependencies {
    // Transitive-only version bumps. androidx.camera:camera-view 1.6.1 still declares
    // appcompat 1.1.0, which drags in fragment 1.1.0 (2019). Play flags that as an
    // outdated SDK. Constraints raise the resolved versions without making either
    // library part of this module's own dependency surface.
    constraints {
        implementation(libs.appcompat) {
            because("camera-view 1.6.1 resolves appcompat 1.1.0, the source of fragment 1.1.0")
        }
        implementation(libs.fragment) {
            because("Play Console: outdated SDK version of androidx.fragment:fragment")
        }
    }

    // Compose BOM
    val composeBom = platform(libs.compose.bom)
    implementation(composeBom)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)

    // Activity & Lifecycle
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.compose)

    // Core
    implementation(libs.core.ktx)

    // CameraX
    implementation(libs.camerax.core)
    implementation(libs.camerax.camera2)
    implementation(libs.camerax.lifecycle)
    implementation(libs.camerax.view)

    // Glance (widget)
    implementation(libs.glance.appwidget)
    implementation(libs.glance.material3)
}
