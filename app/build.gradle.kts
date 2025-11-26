plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.twoyou"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.twoyou"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Default (will be overridden per buildType)
        buildConfigField("String", "API_BASE_URL", "\"https://rsy04-twoyou.hf.space/\"")
    }

    buildTypes {
        // Use hosted HTTPS for debug too (avoids cleartext issues)
        getByName("debug") {
            buildConfigField("String", "API_BASE_URL", "\"https://rsy04-twoyou.hf.space/\"")
        }
        getByName("release") {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            buildConfigField("String", "API_BASE_URL", "\"https://rsy04-twoyou.hf.space/\"")
        }
    }

    // Ensure BuildConfig is generated
    buildFeatures {
        buildConfig = true
        // viewBinding = true // optional
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // Google Maps + Location
    implementation("com.google.android.gms:play-services-maps:18.2.0")
    implementation("com.google.android.gms:play-services-location:21.3.0")

    // Networking
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // Room (Java)
    implementation("androidx.room:room-runtime:2.6.1")
    annotationProcessor("androidx.room:room-compiler:2.6.1")

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
