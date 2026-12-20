plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.bussidlang"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.bussidlang"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("org.lsposed.hiddenapibypass:hiddenapibypass:4.3")
}
