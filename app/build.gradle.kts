import java.util.Properties
import java.io.FileInputStream

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")

if (localPropertiesFile.exists()) {
    localProperties.load(FileInputStream(localPropertiesFile))
}

val devApiKey: String = localProperties.getProperty("DEV_API_KEY") ?: "REPLACE_ME"
val uatApiKey: String = localProperties.getProperty("UAT_API_KEY") ?: "REPLACE_ME"
val prdApiKey: String = localProperties.getProperty("PROD_API_KEY") ?: "REPLACE_ME"
val deeplinkScheme: String = localProperties.getProperty("DEEPLINK_SCHEME") ?: "cfttpsampleapp"
val deeplinkHost: String = localProperties.getProperty("DEEPLINK_HOST") ?: "taptopay"

android {
    namespace = "com.cardfree.sample.taptopay"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.cardfree.sample.taptopay"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        buildConfigField("String", "DEV_API_KEY", "\"$devApiKey\"")
        buildConfigField("String", "UAT_API_KEY", "\"$uatApiKey\"")
        buildConfigField("String", "PRD_API_KEY", "\"$prdApiKey\"")
        resValue("string", "deeplink_scheme", "\"$deeplinkScheme\"")
        resValue("string", "deeplink_host", "\"$deeplinkHost\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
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

    kotlin {
        jvmToolchain(11)
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    // Network
    implementation(libs.okhttp)
    implementation(libs.moshi)
    implementation(libs.moshi.kotlin)
}