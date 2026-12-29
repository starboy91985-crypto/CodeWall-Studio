plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.codewall.studio"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.codewall.studio"
        minSdk = 26
        targetSdk = 35
        versionCode = 16
        versionName = "1.1.8"

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    flavorDimensions += "compat"
    productFlavors {
        create("standard") {
            dimension = "compat"
            minSdk = 26
        }
        create("legacy") {
            dimension = "compat"
            minSdk = 21
            versionNameSuffix = "-legacy"
        }
    }

    signingConfigs {
        create("release") {
            storeFile = file("codewall-release.jks")
            storePassword = System.getenv("CODEWALL_KEYSTORE_PASS") ?: "CodeWallStudio2026!"
            keyAlias = "codewall_release"
            keyPassword = System.getenv("CODEWALL_KEY_PASS") ?: "CodeWallStudio2026!"
            enableV1Signing = true
            enableV2Signing = true
            enableV3Signing = true
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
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

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(project(":core-runtime"))
    implementation(project(":core-wallpaper"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.play.services.ads)
    implementation(libs.androidx.work.runtime.ktx)
}
