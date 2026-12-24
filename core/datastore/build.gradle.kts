plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.example.skywise.core.datastore"
    compileSdk = 37
    defaultConfig {
        minSdk = 26
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(project(":domain"))
    implementation(libs.koin.android)
    api(libs.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)
}