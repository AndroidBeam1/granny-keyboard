plugins { id("com.android.application") }
android {
    namespace = "com.auliam.grannykeyboard"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.auliam.grannykeyboard"
        minSdk = 26
        targetSdk = 34
        versionCode = 4
        versionName = "1.3"
    }
    flavorDimensions += "version"
    productFlavors {
        // For older phones: works on Android 5 (API 21) and up.
        create("old") {
            dimension = "version"
            applicationIdSuffix = ".old"
            versionNameSuffix = "-old"
            minSdk = 21
            targetSdk = 34
        }
        // v14 = Android versions 1 through 4. InputMethodService (the
        // keyboard framework) first exists in Android 1.5 (API 3), so
        // API 3 is the lowest minSdk a keyboard can honestly use;
        // Android 1.0/1.1 have no way to be a keyboard at all.
        create("v14") {
            dimension = "version"
            applicationIdSuffix = ".v14"
            versionNameSuffix = "-v14"
            minSdk = 3
            targetSdk = 34
        }
        // For newest phones: Android 13 (API 33) and up, newest target.
        create("new") {
            dimension = "version"
            applicationIdSuffix = ".new"
            versionNameSuffix = "-new"
            minSdk = 33
            targetSdk = 34
        }
    }
    buildTypes {
        release { isMinifyEnabled = true; isShrinkResources = true }
        debug { isMinifyEnabled = true; isShrinkResources = true }
    }
    compileOptions {
        // Java 8 bytecode so D8 can desugar for very old Android (v14).
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    packaging { resources.excludes += "/META-INF/*" }
}
