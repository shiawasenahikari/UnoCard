plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.github.hikari_toyama.uno"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.github.hikari_toyama.uno"
        minSdk = 24
        targetSdk = 37
        versionCode = 20270101
        versionName = "4.0.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    splits {
        abi {
            isEnable = true
            reset()
            include("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
            isUniversalApk = false
        }
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.customactivityoncrash)
    implementation(libs.material)
    implementation(libs.opencv)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}