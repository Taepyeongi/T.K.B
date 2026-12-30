plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.taepyeong.keyboard"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.taepyeong.keyboard"
        minSdk = 26
        targetSdk = 35
        versionCode = 11
        versionName = "2.1"
    }
}

dependencies {
    // On-device neural translation. Models are downloaded once, then work offline.
    implementation("com.google.mlkit:translate:17.0.3")
}
