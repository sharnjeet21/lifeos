plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.lifeos.ml"
    compileSdk = 35
    defaultConfig {
        minSdk = 26
        targetSdk = 35
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf("-opt-in=kotlin.RequiresOptIn")
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
    // Ensure .gguf model files are not compressed in the APK (required for memory-mapped loading)
    aaptOptions {
        noCompress("gguf")
    }
    // 16KB page size alignment for native .so libs from Llamatik (llama.cpp) — required on Android 15+
    packaging {
        jniLibs {
            useLegacyPackaging = false
        }
    }
}

// Force kotlin-stdlib to 2.0.21 to match project Kotlin version
configurations.all {
    resolutionStrategy {
        force("org.jetbrains.kotlin:kotlin-stdlib:2.0.21")
        force("org.jetbrains.kotlin:kotlin-stdlib-common:2.0.21")
        force("org.jetbrains.kotlin:kotlin-stdlib-jdk7:2.0.21")
        force("org.jetbrains.kotlin:kotlin-stdlib-jdk8:2.0.21")
    }
}

dependencies {
    implementation(project(":core-common"))
    implementation(project(":core-domain"))
    // llama.cpp Android bindings (Llamatik library-android 1.10.1) — native GGUF support, CPU backend
    // Accessed via reflection (LlamaCppBridge) to avoid Kotlin metadata version incompatibility.
    // Uses a locally-cleaned AAR (kotlin_module removed) since the published AAR has Kotlin 2.2 metadata.
    compileOnly(files("libs/llamatik-clean.aar"))

    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.2")
    implementation("org.jetbrains.kotlin:kotlin-stdlib:2.0.21")

    testImplementation("junit:junit:4.13.2")
    testImplementation("io.mockk:mockk:1.13.13")
}
