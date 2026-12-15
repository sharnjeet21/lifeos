plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.kapt")
}

android {
    namespace = "com.lifeos.feature.backup"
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
        freeCompilerArgs += listOf("-Xopt-in=kotlin.RequiresOptIn")
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.12"
    }
}

dependencies {
    implementation(project(":core-common"))
    implementation(project(":core-domain"))
    implementation(project(":core-data"))
    implementation(project(":core-ml"))
    implementation(project(":core-ui"))
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.2")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation(platform(libs.androidx.compose.bom))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("com.google.dagger:hilt-android:2.50")
    kapt("com.google.dagger:hilt-compiler:2.50")
    implementation(libs.androidx.hilt.navigation.compose.alias)
implementation(libs.androidx.navigation.compose)
implementation("org.jetbrains.kotlin:kotlin-stdlib:2.0.0")

    // Encryption
    implementation("org.bouncycastle:bcprov-jdk18on:1.76")
    implementation("org.bouncycastle:bcpkix-jdk18on:1.76")

    // Argon2id for key derivation
    implementation("de.mkammerer:argon2-jvm:2.11")

    // Zstd compression
    implementation("com.github.luben:zstd-jni:1.5.5-4")

    // BLAKE3 for integrity - using local implementation instead
    // implementation("com.github.jonatino:blake3:1.3.0")

    // Cloud storage - using placeholder for now
    // implementation("com.google.api-client:google-api-client-android:1.32.1")
    // implementation("com.google.apis:google-api-services-drive:v3-rev20221107-2.0.0")

    // WorkManager for scheduled backups
    implementation("androidx.work:work-runtime-ktx:2.9.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("io.mockk:mockk:1.13.13")
}