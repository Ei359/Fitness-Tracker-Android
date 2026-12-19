plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.fitlifecoach"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.fitlifecoach"

        minSdk = 26
        targetSdk = 37

        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }

    compileOptions {
        sourceCompatibility =
            JavaVersion.VERSION_11

        targetCompatibility =
            JavaVersion.VERSION_11
    }
}

dependencies {

    // AndroidX
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)

    // RecyclerView
    implementation(
        "androidx.recyclerview:recyclerview:1.4.0"
    )

    // Location
    implementation(
        "com.google.android.gms:play-services-location:21.4.0"
    )

    // MapLibre
    implementation(
        "org.maplibre.gl:android-sdk-opengl:13.6.1"
    )

    // Material Design
    implementation(libs.material)

    // Retrofit
    implementation(
        "com.squareup.retrofit2:retrofit:3.0.0"
    )

    implementation(
        "com.squareup.retrofit2:converter-gson:3.0.0"
    )

    // Testing
    testImplementation(libs.junit)

    androidTestImplementation(
        libs.androidx.espresso.core
    )

    androidTestImplementation(
        libs.androidx.junit
    )
}