/*
 * CaseConnect – App Module Build Configuration
 *
 * This file defines the application-level build configuration for CaseConnect.
 * It enables Jetpack Compose, configures SDK targets, and declares only the
 * libraries required to support the UI, navigation, media handling, and
 * metadata extraction used throughout the app.
 *
 * Dependencies are intentionally limited to keep the project focused on
 * core platform features aligned with the portfolio design and coursework
 * requirements.
 */
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.jared.caseconnect"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.jared.caseconnect"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        // Enables Jetpack Compose for all UI development in the application
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    // Used to manage screen-to-screen navigation following a linear submission flow
    implementation("androidx.navigation:navigation-compose:2.7.7")
    // Used to extract timestamp metadata from selected media files
    implementation("androidx.exifinterface:exifinterface:1.3.7")
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}