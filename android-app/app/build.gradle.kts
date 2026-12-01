import java.io.File

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// Apply google-services plugin automatically once google-services.json is placed in app/
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}

// Load non-secret runtime config from .env (with .env.example fallback) so Kotlin classes never hardcode config names.
fun loadDotEnv(vararg files: File): Map<String, String> {
    val env = mutableMapOf<String, String>()
    files.filter { it.exists() }.forEach { file ->
        file.readLines().forEach { raw ->
            val line = raw.trim()
            if (line.isNotEmpty() && !line.startsWith("#") && line.contains("=")) {
                val idx = line.indexOf("=")
                val key = line.substring(0, idx).trim()
                val value = line.substring(idx + 1).trim()
                    .removeSurrounding("\"")
                    .removeSurrounding("'")
                if (key.isNotEmpty()) env[key] = value
            }
        }
    }
    return env
}

val appEnv = loadDotEnv(
    rootProject.file(".env.example"),
    rootProject.file(".env")
)

fun envField(key: String): String {
    val value = appEnv[key] ?: throw GradleException("Missing required key '$key' in .env or .env.example")
    val escaped = value.replace("\\", "\\\\").replace("\"", "\\\"")
    return "\"$escaped\""
}

android {
    namespace = "com.ediblefin.app"
    compileSdk = 36 // VERIFY against Android Studio installed SDK

    defaultConfig {
        applicationId = "com.ediblefin.app"
        minSdk = 26
        targetSdk = 36 // VERIFY current recommended targetSdk
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "FIRESTORE_COLLECTION_SPECIES", envField("FIRESTORE_COLLECTION_SPECIES"))
        buildConfigField("String", "FIRESTORE_COLLECTION_CATEGORIES", envField("FIRESTORE_COLLECTION_CATEGORIES"))
        buildConfigField("String", "SEED_CATALOG_ASSET_FILE", envField("SEED_CATALOG_ASSET_FILE"))
        buildConfigField("String", "TFLITE_MODEL_FILE", envField("TFLITE_MODEL_FILE"))
        buildConfigField("String", "TFLITE_LABELS_FILE", envField("TFLITE_LABELS_FILE"))
        buildConfigField("String", "DATASTORE_CATALOG_NAME", envField("DATASTORE_CATALOG_NAME"))
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("debug")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    // Critical for TensorFlow Lite FileUtil.loadMappedFile()
    androidResources {
        noCompress += "tflite"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.appcompat)
    implementation(libs.google.material)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    // Compose + Material 3
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.androidx.navigation.compose)

    // CameraX + EXIF
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.androidx.exifinterface)
    implementation(libs.guava)

    // TensorFlow Lite (100% on-device)
    implementation(libs.tensorflow.lite)
    implementation(libs.tensorflow.lite.support)

    // Cloud Firestore (Read-only, zero Auth)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.firestore)

    // DataStore Offline Cache + JSON Serialization + Coroutines
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
