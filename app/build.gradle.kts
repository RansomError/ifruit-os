plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "org.ifruit.os"
    compileSdk = 35

    defaultConfig {
        applicationId = "org.ifruit.os"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // Kotlin 2.0.x needs an explicit target matching the Java compiler.
    kotlinOptions {
        jvmTarget = "17"
    }
}
