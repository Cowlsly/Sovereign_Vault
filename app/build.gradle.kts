plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.dagger.hilt.android")
    id("com.google.devtools.ksp")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.cowlsly.sovereignvault"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.cowlsly.sovereignvault"
        minSdk = 30
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables.useSupportLibrary = true
        
    }

    // Local debug builds must not require a release signing identity.
    val releaseSigning = listOf("KEYSTORE_PATH", "KEYSTORE_PASSWORD", "KEY_ALIAS", "KEY_PASSWORD")
        .associateWith { System.getenv(it)?.takeIf { value -> value.isNotBlank() } }
    require(releaseSigning.values.all { it == null } || releaseSigning.values.all { it != null }) {
        "Release signing environment is incomplete"
    }
    if (releaseSigning.values.all { it != null }) {
        signingConfigs.create("release") {
            storeFile = file(requireNotNull(releaseSigning["KEYSTORE_PATH"]))
            storePassword = releaseSigning["KEYSTORE_PASSWORD"]
            keyAlias = releaseSigning["KEY_ALIAS"]
            keyPassword = releaseSigning["KEY_PASSWORD"]
        }
    }

    buildTypes {
        debug {
            isDebuggable = true
            isMinifyEnabled = false
            isShrinkResources = false
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            matchingFallbacks += "release"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.findByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf(
            "-Xopt-in=kotlin.RequiresOptIn",
            "-Xopt-in=kotlinx.coroutines.ExperimentalCoroutinesApi",
            "-Xopt-in=kotlinx.serialization.ExperimentalSerializationApi",
            "-Xopt-in=androidx.lifecycle.ExperimentalLifecycleApi"
        )
    }

    buildFeatures {
        compose = true
        viewBinding = true
        dataBinding = true
    }


    packagingOptions {
        resources {
            excludes += listOf("META-INF/*")
        }
        jniLibs {
            useLegacyPackaging = true
        }
    }

    // KSP configuration
    ksp {
        arg("room.schemaLocation", "$projectDir/schemas")
        arg("hilt.disableUnusedModulesCheck", "true")
        arg("kotlinx.serialization.ignoreUnknownKeys", "true")
    }
}

dependencies {
    // ============================================================
    // CORE ANDROID - Aligned with Verdroid versions
    // ============================================================
    val core_ktx_version = "1.15.0"
    val lifecycle_version = "2.8.7"
    val activity_version = "1.9.3"
    val fragment_version = "1.8.5"
    
    implementation("androidx.core:core-ktx:$core_ktx_version")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:$lifecycle_version")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:$lifecycle_version")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:$lifecycle_version")
    implementation("androidx.activity:activity-ktx:$activity_version")
    implementation("androidx.activity:activity-compose:$activity_version")
    implementation("androidx.fragment:fragment-ktx:$fragment_version")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")

    // ============================================================
    // MATERIAL3 & COMPOSE - Aligned with Verdroid (BOM 2024.12.01)
    // ============================================================
    val compose_bom_version = "2024.12.01"
    val material3_version = "1.3.1"
    val material_icons_version = "1.3.1"
    
    implementation(platform("androidx.compose:compose-bom:$compose_bom_version"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.ui:ui-util")
    implementation("androidx.compose.material3:material3:$material3_version")
    implementation("androidx.compose.material3:material3-window-size-class:$material3_version")
    implementation("androidx.compose.material:material-icons-extended:$material_icons_version")
    implementation("androidx.compose.runtime:runtime-livedata")
    implementation("androidx.compose.runtime:runtime-rxjava3")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.animation:animation-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.foundation:foundation-layout")
    implementation("androidx.window:window:1.3.0")
    
    // Compose Compiler (handled by Kotlin 2.0 plugin)

    // ============================================================
    // HILT DEPENDENCY INJECTION - Aligned with Verdroid (2.57.2)
    // ============================================================
    val hilt_version = "2.57.2"
    
    implementation("com.google.dagger:hilt-android:$hilt_version")
    implementation("com.google.dagger:hilt-android-testing:$hilt_version")
    ksp("com.google.dagger:hilt-compiler:$hilt_version")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")
    implementation("androidx.hilt:hilt-work:1.2.0")

    // ============================================================
    // ROOM DATABASE - Aligned with Verdroid (2.7.2)
    // ============================================================
    val room_version = "2.7.2"
    
    implementation("androidx.room:room-runtime:$room_version")
    implementation("androidx.room:room-ktx:$room_version")
    implementation("androidx.room:room-paging:$room_version")
    ksp("androidx.room:room-compiler:$room_version")

    // ============================================================
    // COROUTINES & FLOW - Aligned with Verdroid (1.11.0)
    // ============================================================
    val coroutines_version = "1.11.0"
    
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:$coroutines_version")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutines_version")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:$coroutines_version")

    // ============================================================
    // SERIALIZATION (JSON) - Aligned with Verdroid (1.7.3)
    // ============================================================
    val serialization_version = "1.7.3"
    
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:$serialization_version")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-protobuf:$serialization_version")

    // ============================================================
    // NETWORK (OKHTTP, RETROFIT, GSON) - Aligned with Verdroid
    // ============================================================
    val okhttp_version = "4.12.0"
    val retrofit_version = "2.11.0"
    val gson_version = "2.11.0"
    
    implementation("com.squareup.okhttp3:okhttp:$okhttp_version")
    implementation("com.squareup.okhttp3:logging-interceptor:$okhttp_version")
    implementation("com.squareup.retrofit2:retrofit:$retrofit_version")
    implementation("com.squareup.retrofit2:converter-gson:$retrofit_version")
    implementation("com.squareup.retrofit2:converter-scalars:$retrofit_version")
    implementation("com.google.code.gson:gson:$gson_version")

    // ============================================================
    // WORKMANAGER (BACKGROUND SYNC) - Aligned with Verdroid
    // ============================================================
    val work_version = "2.9.1"
    
    implementation("androidx.work:work-runtime-ktx:$work_version")
    implementation("androidx.work:work-rxjava3:$work_version")
    implementation("androidx.work:work-gcm:$work_version")
    implementation("androidx.work:work-multiprocess:$work_version")
    implementation("androidx.hilt:hilt-work:1.2.0")

    // ============================================================
    // SECURITY (BIOMETRIC, KEYSTORE, ENCRYPTION) - Aligned with Verdroid
    // ============================================================
    val biometric_version = "1.2.0-alpha05"
    val security_crypto_version = "1.1.0-alpha06"
    val security_identity_credential_version = "1.0.0-alpha03"
    
    implementation("androidx.biometric:biometric:$biometric_version")
    implementation("androidx.biometric:biometric-ktx:$biometric_version")
    implementation("androidx.security:security-crypto-ktx:$security_crypto_version")
    implementation("androidx.security:security-identity-credential:$security_identity_credential_version")

    // ============================================================
    // GOOGLE PLAY SERVICES AUTH (FOR GCP) - Aligned with Verdroid
    // ============================================================
    val play_services_auth_version = "21.2.0"
    val google_auth_library_version = "1.19.0"
    val google_api_client_version = "2.4.0"
    
    implementation("com.google.android.gms:play-services-auth:$play_services_auth_version")
    implementation("com.google.android.gms:play-services-auth-base:$play_services_auth_version")
    implementation("com.google.auth:google-auth-library-oauth2-http:$google_auth_library_version")
    implementation("com.google.auth:google-auth-library-credentials:$google_auth_library_version")
    implementation("com.google.api-client:google-api-client:$google_api_client_version")
    implementation("com.google.api-client:google-api-client-android:$google_api_client_version")
    implementation("com.google.api-client:google-api-client-gson:$google_api_client_version")
    implementation("com.google.apis:google-api-services-iamcredentials:v1-rev20240603-2.0.0")
    implementation("com.google.apis:google-api-services-secretmanager:v1-rev20240603-2.0.0")
    implementation("com.google.apis:google-api-services-run:v2-rev20240603-2.0.0")
    implementation("com.google.apis:google-api-services-cloudresourcemanager:v3-rev20240603-2.0.0")

    // ============================================================
    // NAVIGATION - Aligned with Verdroid
    // ============================================================
    val nav_version = "2.8.5"
    
    implementation("androidx.navigation:navigation-fragment-ktx:$nav_version")
    implementation("androidx.navigation:navigation-ui-ktx:$nav_version")
    implementation("androidx.navigation:navigation-compose:$nav_version")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    // ============================================================
    // PAGING
    // ============================================================
    val paging_version = "3.3.0"
    
    implementation("androidx.paging:paging-runtime-ktx:$paging_version")
    implementation("androidx.paging:paging-compose:3.3.0")

    // ============================================================
    // COIL (IMAGE LOADING) - Aligned with Verdroid if present
    // ============================================================
    val coil_version = "2.7.0"
    
    implementation("io.coil-kt:coil-compose:$coil_version")
    implementation("io.coil-kt:coil-network-okhttp:$coil_version")

    // ============================================================
    // ACCOMPANIST (PERMISSIONS, SYSTEM UI CONTROLLER)
    // ============================================================
    val accompanist_version = "0.32.0"
    
    implementation("com.google.accompanist:accompanist-permissions:$accompanist_version")
    implementation("com.google.accompanist:accompanist-systemuicontroller:$accompanist_version")
    implementation("com.google.accompanist:accompanist-inset:$accompanist_version")

    // ============================================================
    // SPLASH SCREEN
    // ============================================================
    implementation("androidx.core:core-splashscreen:1.0.1")

    // ============================================================
    // LOGGING (TIMBER)
    // ============================================================
    implementation("com.jakewharton.timber:timber:5.0.1")

    // ============================================================
    // TESTING - Aligned with Verdroid
    // ============================================================
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.mockito:mockito-core:5.14.0")
    testImplementation("org.mockito.kotlin:mockito-kotlin:5.4.0")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:$coroutines_version")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    testImplementation("androidx.test:core:1.5.0")
    testImplementation("androidx.test:rules:1.5.0")
    testImplementation("androidx.test.ext:junit:1.2.1")
    testImplementation("com.google.dagger:hilt-android-testing:$hilt_version")
    kspTest("com.google.dagger:hilt-compiler:$hilt_version")
    
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("androidx.test.espresso:espresso-contrib:3.5.1")
    androidTestImplementation("androidx.test.espresso:espresso-intents:3.5.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.compose.ui:ui-test-manifest")
    androidTestImplementation("com.google.dagger:hilt-android-testing:$hilt_version")
    kspAndroidTest("com.google.dagger:hilt-compiler:$hilt_version")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-tooling-preview")
    
    // ============================================================
    // KOINE (OPTIONAL - FOR LEGACY COMPONENTS)
    // ============================================================
    val koin_version = "3.5.6"
    
    implementation("io.insert.koin:koin-android:$koin_version")
    implementation("io.insert.koin:koin-androidx-compose:$koin_version")
    implementation("io.insert.koin:koin-androidx-viewmodel:$koin_version")
    implementation("io.insert.koin:koin-androidx-workmanager:$koin_version")
    implementation("io.insert.koin:koin-core:$koin_version")
}

// ============================================================
// KSP PROCESSOR OPTIONS
// ============================================================
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("hilt.disableUnusedModulesCheck", "true")
    arg("kotlinx.serialization.ignoreUnknownKeys", "true")
}
