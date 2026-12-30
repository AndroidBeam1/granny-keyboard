plugins { id("com.android.application") }
android {
    namespace = "com.auliam.grannykeyboard"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.auliam.grannykeyboard"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }
    buildTypes {
        release { isMinifyEnabled = true; isShrinkResources = true }
        debug { isMinifyEnabled = true; isShrinkResources = true }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    packaging { resources.excludes += "/META-INF/*" }
}
