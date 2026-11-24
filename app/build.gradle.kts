plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp")
    // Enable Firebase configuration for the Android app.
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.marioneduapp"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.marioneduapp"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    testImplementation(libs.androidx.junit)
    testImplementation("androidx.test:core:1.7.0")
    testImplementation("org.robolectric:robolectric:4.18.1")
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.navigation.compose)
    implementation("androidx.room:room-runtime:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")
    implementation("androidx.room:room-ktx:2.8.5")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.11.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.1")
// Mock repositories during ViewModel tests.
    testImplementation("org.mockito:mockito-core:5.18.0")

// Control the Main coroutine dispatcher during tests.
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
// Retrofit: communicate with the external API
    implementation("com.squareup.retrofit2:retrofit:3.0.0")

// Gson converter: transform JSON into Kotlin objects
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")

    // Background learning progress summaries
    implementation("androidx.work:work-runtime-ktx:2.12.0")
    // Koin: manage application dependencies.
// Koin dependency injection for Android and Compose.
    implementation("io.insert-koin:koin-android:4.1.1")
    implementation("io.insert-koin:koin-androidx-compose:4.1.1")

// Firebase dependencies compatible with the project.
    implementation(platform("com.google.firebase:firebase-bom:34.14.1"))
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-auth")

    // Allow Kotlin coroutines to await Firebase operations.
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.10.2")
}