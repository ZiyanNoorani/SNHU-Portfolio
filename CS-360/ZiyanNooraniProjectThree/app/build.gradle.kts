plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.ziyannoorani.inventoryapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.ziyannoorani.inventoryapp"
        minSdk = 34      // Android 14
        targetSdk = 36   // Android 16, the Google Play minimum for new apps since August 31, 2026
        versionCode = 1
        versionName = "1.0"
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
    implementation(libs.recyclerview)

    // Plain JVM unit tests (no device needed): app/src/test
    testImplementation(libs.junit)
}
