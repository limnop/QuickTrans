plugins {
    id("com.android.application") version "8.9.1"
    id("org.jetbrains.kotlin.android") version "2.1.20"
}
repositories { google(); mavenCentral() }
android {
    namespace = "dev.limnop.quicktrans"
    compileSdk = 35
    defaultConfig {
        minSdk = 29
        testInstrumentationRunner = "dev.limnop.quicktrans.ProtocolTest"
        targetSdk = 35
        versionCode = 3
        versionName = "0.3"
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
