plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.kotlinAndroid)
    alias(libs.plugins.parcelize)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.composeCompiler)
}

android {
    namespace = "com.aivanovski.playground.android"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.aivanovski.playground.android"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        debug {
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    kotlin {
        compilerOptions {
            jvmToolchain(21)
            freeCompilerArgs.add("-Xexplicit-backing-fields")
        }
    }

    buildFeatures {
        viewBinding = true
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.navigationevent)
    implementation(libs.androidx.compose.runtime.livedata)
    testImplementation(libs.junit4)
    testImplementation(libs.truth)
    testImplementation(libs.coroutinesTest)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    androidTestImplementation(libs.truth)

    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    // Android
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.vm)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.lifecycle.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.viewMaterial)
    implementation(libs.androidx.icons)
    implementation(libs.androidx.navigationCompose)
    implementation(libs.androidx.constraintLayoutCompose)

    implementation(libs.androidx.recyclerView)
    implementation(libs.androidx.constraintLayout)

    // Room
    implementation(libs.room.runtime)
    ksp(libs.room.compiler)

    // Timber
    implementation(libs.timber)

    // Koin
    implementation(libs.koin)
    implementation(libs.koin.android)

    // Network
    implementation(libs.retrofit)
    implementation(libs.retrofitMoshiConverter)
    implementation(libs.okHttpLogger)
    implementation(libs.moshi)
    ksp(libs.moshiComplier)

    // Images
    implementation(libs.coil)

    // implementation("io.github.oleksandrbalan:lazytable:1.10.0")

    // RxJava
    implementation("io.reactivex.rxjava2:rxjava:2.2.17")
    implementation("io.reactivex.rxjava2:rxandroid:2.1.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-rx2:1.10.2")

    // Network for Rx
    implementation(libs.retrofit)
    implementation(libs.retrofitMoshiConverter)
    implementation(libs.okHttpLogger)
    implementation(libs.moshi)
    implementation("com.squareup.retrofit2:adapter-rxjava2:2.4.0")
    implementation("com.github.skydoves:retrofit-adapters-arrow:1.1.0")
    implementation("com.jakewharton.retrofit:retrofit2-kotlinx-serialization-converter:1.0.0")
    ksp(libs.moshiComplier)
}