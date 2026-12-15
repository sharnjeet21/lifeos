plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.dagger.hilt.android")
    id("org.jetbrains.kotlin.kapt")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.lifeos.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.lifeos.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
        vectorDrawables.useSupportLibrary = true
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
    buildFeatures {
        compose = true
    }
    packagingOptions {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1,LICENSE,NOTICE}"
        }
        jniLibs {
            pickFirsts += "libsqlite_vec.so"
            useLegacyPackaging = false
        }
    }
}

// 16KB page size alignment: re-align all arm64-v8a .so files to 16KB (0x4000) alignment
// after mergeDebugNativeLibs so the app passes Android 16KB ELF alignment checks.
// Uses patchelf (brew install patchelf) if available; otherwise skips silently.
afterEvaluate {
    val alignTask = tasks.register("alignNativeLibs16KB") {
        val mergedDir = layout.buildDirectory.dir("intermediates/merged_native_libs/debug/mergeDebugNativeLibs/out/lib/arm64-v8a")
        val patchelfPath = "/opt/homebrew/bin/patchelf"
        doLast {
            val dir = mergedDir.get().asFile
            if (!dir.exists()) {
                logger.lifecycle("alignNativeLibs16KB: directory does not exist, skipping: ${dir.absolutePath}")
                return@doLast
            }
            val patchelf = File(patchelfPath)
            if (!patchelf.exists()) {
                logger.warn("alignNativeLibs16KB: patchelf not found at $patchelfPath, skipping alignment")
                return@doLast
            }
            dir.listFiles()?.filter { it.name.endsWith(".so") }?.forEach { soFile ->
                logger.lifecycle("alignNativeLibs16KB: aligning ${soFile.name}")
                exec {
                    commandLine(patchelfPath, "--page-size", "16384", soFile.absolutePath)
                }
            }
        }
    }

    // Hook into the build: run after mergeDebugNativeLibs, before packageDebug
    tasks.matching { it.name == "mergeDebugNativeLibs" }.configureEach {
        finalizedBy(alignTask)
    }
}

// NOTE: Do NOT run zipalign on the final APK after packaging. Rewriting the zip strips
// the APK Signing Block (v2/v3 signatures) and produces an unsigned APK that fails
// `adb install` with INSTALL_PARSE_FAILED_NO_CERTIFICATES.
// 16KB page alignment of the APK's native libs is handled automatically by AGP via
// `android.16kbPageSize.enabled=true` in gradle.properties (AGP runs zipalign -P 16
// internally during packaging, before signing). The patchelf-based alignNativeLibs16KB
// task above additionally re-aligns the merged arm64-v8a .so files themselves.

dependencies {
    implementation(project(":core-common"))
    implementation(project(":core-domain"))
    implementation(project(":core-data"))
    implementation(project(":core-ml"))
    // Llamatik llama.cpp AAR — runtimeOnly in app so native .so libs are packaged into the APK
    // Uses the same locally-cleaned AAR (kotlin_module removed) as core-ml
    runtimeOnly(files(rootProject.file("core-ml/libs/llamatik-clean.aar")))
    implementation(project(":core-ui"))
    implementation(project(":feature-context"))
    implementation(project(":feature-scheduler"))
    implementation(project(":feature-health"))
    implementation(project(":feature-finance"))
    implementation(project(":feature-home"))
    implementation(project(":feature-safety"))
    implementation(project(":feature-focus"))
    implementation(project(":feature-ai"))
    implementation(project(":feature-lifelog"))
    implementation(project(":feature-voice"))
    implementation(project(":feature-habits"))
    implementation(project(":feature-nutrition"))
    implementation(project(":feature-meditation"))
    implementation(project(":feature-calendar"))
    implementation(project(":feature-learning"))
    implementation(project(":feature-social"))
    implementation(project(":feature-travel"))
    implementation(project(":feature-home"))
    implementation(project(":feature-backup"))

    // Firebase (Firestore cloud sync)
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("com.google.firebase:firebase-analytics-ktx")

    // Hilt
    implementation("com.google.dagger:hilt-android:2.50")
    implementation(libs.androidx.hilt.navigation.compose.alias)
    kapt("com.google.dagger:hilt-compiler:2.50")
    
    // Core AndroidX
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.2")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.fragment:fragment-ktx:1.6.2")
    
    // Material Components (for XML themes)
    implementation("com.google.android.material:material:1.12.0")
    
    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material:material-icons-extended")
    
    // Room
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")
    
    // WorkManager
    implementation("androidx.work:work-runtime-ktx:2.9.0")
    
    // Navigation
    implementation(libs.androidx.navigation.compose)
    
    // Coil
    implementation("io.coil-kt:coil-compose:2.6.0")
    
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    
    // Flow
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")
    
    // Serialization
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")
    
        
    // Hilt Navigation Compose
    implementation(libs.androidx.hilt.navigation.compose.alias)
    
    // Protobuf
    implementation("com.google.protobuf:protobuf-javalite:3.24.4")
    
    // Logging
    implementation("com.jakewharton.timber:timber:5.0.1")
    
    // Location
    implementation("com.google.android.gms:play-services-location:21.0.1")
    
    // Health Connect (optional, requires separate build)
    // implementation("androidx.health.connect:connect-client:1.1.0-alpha03")
    
    // Test
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation("androidx.compose.ui:ui-test-manifest")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-tooling-preview")
}
