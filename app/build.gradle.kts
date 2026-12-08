plugins {
    alias(libs.plugins.android.application)
}


android {
    namespace = "com.example.myapplication"

    compileSdk {
        version = release(37)
    }

    buildFeatures {
        viewBinding = true
    }

    defaultConfig {
        applicationId = "com.example.myapplication"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    // Two separate app installations
    flavorDimensions += "userType"

    productFlavors {
        create("artisan") {
            dimension = "userType"
            applicationIdSuffix = ".artisan"
            versionNameSuffix = "-artisan"
        }

        create("shopOwner") {
            dimension = "userType"
            applicationIdSuffix = ".shopowner"
            versionNameSuffix = "-shopowner"
        }
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}


dependencies {
    implementation("androidx.compose.ui:ui-text-google-fonts:1.13.0")
    implementation(libs.cardview)
    implementation(libs.coordinatorlayout)
    implementation(libs.glide)
    implementation("org.mindrot:jbcrypt:0.4")
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.recyclerview)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("com.google.android.material:material:1.11.0")
}
