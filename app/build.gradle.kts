plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "nl.schijfcatalogus.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "nl.schijfcatalogus.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    // Vaste sleutel: elke nieuwe APK installeert over de vorige heen, je lijst blijft bewaard.
    signingConfigs {
        create("vast") {
            storeFile = file("schijfcatalogus.keystore")
            storePassword = "schijfcatalogus"
            keyAlias = "schijfcatalogus"
            keyPassword = "schijfcatalogus"
        }
    }

    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("vast")
        }
        getByName("release") {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("vast")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.gms:play-services-code-scanner:16.1.0")
}
