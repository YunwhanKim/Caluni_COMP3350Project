plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "ca.umanitoba.cs.code.caluni"
    compileSdk {
        version = release(34)
    }

    defaultConfig {
        applicationId = "ca.umanitoba.cs.code.caluni"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
            enableAndroidTestCoverage = true
        }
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

    buildFeatures {
        viewBinding = true
    }

    testFixtures {
        enable = true
    }
}

dependencies {

    implementation(libs.password4j)
    implementation(libs.fuzzywuzzy)

    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)
    implementation(libs.recyclerview)
    testImplementation(libs.junit)
    testFixturesImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.espresso.contrib)
    androidTestImplementation(libs.ext.junit)

    // Required for persistence
    implementation(libs.sqlite)
    implementation(libs.sqlite.framework)
    implementation(libs.sqlite.bundled)

    // Required for Calendar UI
    implementation(libs.kizitonwose.calendar.view)

    // Mockito testing imports
    testImplementation(libs.mockito.core)
    testFixturesImplementation(libs.mockito.core)
    androidTestImplementation(libs.mockito.android)
}
