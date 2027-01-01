plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "id.mabar.rcadventure"
    compileSdk = 35

    defaultConfig {
        applicationId = "id.mabar.rcadventure"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        manifestPlaceholders["hostName"] = "mabar-rc.ai.studio"
        manifestPlaceholders["defaultUrl"] = "https://mabar-rc.ai.studio/"
        manifestPlaceholders["fileProviderAuthority"] = "id.mabar.rcadventure.fileprovider"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            manifestPlaceholders["fileProviderAuthority"] = "id.mabar.rcadventure.debug.fileprovider"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(libs.google.androidbrowserhelper)
    implementation(libs.androidx.browser)
    implementation(libs.androidx.core.ktx)
}
