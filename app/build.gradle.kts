plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("io.github.takahirom.roborazzi")
}

val ksPath: String? = System.getenv("OL_KEYSTORE")

android {
    namespace = "dev.mainstein.openlingo"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "dev.mainstein.openlingo"
        minSdk = 26
        targetSdk = 36
        // Kept as plain literals so app stores (F-Droid) can read them.
        // versionCode = major * 10000 + minor * 100 + patch; CI checks that the two agree.
        versionCode = 10003
        versionName = "1.0.3"
        // Builds that are not releases get a suffix such as "-dev.42".
        System.getenv("OL_VERSION_SUFFIX")?.let { versionNameSuffix = it }
    }

    signingConfigs {
        if (ksPath != null) {
            create("release") {
                storeFile = file(ksPath)
                storePassword = System.getenv("OL_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("OL_KEY_ALIAS")
                keyPassword = System.getenv("OL_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Without the release key (e.g. forks) fall back to the debug key so the APK still installs.
            signingConfig = signingConfigs.getByName(if (ksPath != null) "release" else "debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true }
    testOptions { unitTests.isIncludeAndroidResources = true }
    // Do not embed the dependency list (signed blob readable by anyone) in the APK.
    dependenciesInfo { includeInApk = false; includeInBundle = false }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}

dependencies {
    val bom = platform("androidx.compose:compose-bom:2026.12.00")
    implementation(bom)
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.navigation:navigation-compose:2.10.2")
    implementation("androidx.window:window:1.3.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended:1.7.8")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.81.0")
    testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.81.0")
    testImplementation(bom)
    testImplementation("androidx.compose.ui:ui-test-junit4")
}
