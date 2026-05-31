plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.monitoracao.wear"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.monitoracao.wear"
        minSdk = 30
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        // Substitui pelos teus valores reais do Supabase
        buildConfigField("String", "SUPABASE_URL", "\"https://qljfdhsefzchltjgxyup.supabase.co\"")
        buildConfigField("String", "SUPABASE_ANON_KEY", "\"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InFsamZkaHNlZnpjaGx0amd4eXVwIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODAxNDUzMzAsImV4cCI6MjA5NTcyMTMzMH0.TZgweMBCUGDWEUFNRzlNaaXul8pEmEfXXLywMxxZHnQ\"")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    // Wear OS + Compose (BOM para versões consistentes)
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.wear.compose:compose-material:1.4.0")
    implementation("androidx.wear.compose:compose-foundation:1.4.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.compose.ui:ui-tooling-preview")

    // Samsung Health Sensor SDK (AAR local)
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("**/*.aar"))))

    // Supabase Kotlin
    implementation(platform("io.github.jan-tennert.supabase:bom:3.1.4"))
    implementation("io.github.jan-tennert.supabase:postgrest-kt")

    // Ktor engine
    implementation("io.ktor:ktor-client-okhttp:3.1.3")

    // Kotlin serialization
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.1")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.10.2")
}
