import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ToucanKMP"
            isStatic = true
        }
    }
    
    sourceSets {
        androidMain.dependencies {
            implementation(compose.preview)
            implementation(libs.androidx.activity.compose)

            // Google Play Billing for in-app purchases
            implementation(libs.play.billing.ktx)
        }
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.materialIconsExtended)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.multiplatform.settings)
            implementation(libs.navigation.compose)

            // Ktor - Network layer for multiplayer
            implementation(libs.ktor.server.core)
            implementation(libs.ktor.server.cio)
            implementation(libs.ktor.server.websockets)
            implementation(libs.ktor.server.content.negotiation)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.cio)
            implementation(libs.ktor.client.websockets)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.json)
            implementation(libs.kotlinx.coroutines.core)

            // Service Discovery for multiplayer
            implementation(libs.dns.sd.kt)

            // Coil - Image loading with GIF support
            implementation(libs.coil.compose)
            implementation(libs.coil.gif)
            implementation(libs.coil.network.ktor3)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

android {
    namespace = "com.kelson.toucan"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.kelson.toucan"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1003
        versionName = "1.0.3"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    // Release signing secrets are NOT stored in the repo. Provide them via
    // ~/.gradle/gradle.properties or environment variables (see docs/release/RELEASING.md):
    //   toucan.keystore.path      / TOUCAN_KEYSTORE_PATH
    //   toucan.keystore.password  / TOUCAN_KEYSTORE_PASSWORD
    //   toucan.key.alias          / TOUCAN_KEY_ALIAS      (defaults to "toucan")
    //   toucan.key.password       / TOUCAN_KEY_PASSWORD   (defaults to the keystore password)
    // When the keystore path is not provided, the release build type is left unsigned so
    // debug builds and CI keep working.
    fun signingValue(property: String, env: String): String? =
        providers.gradleProperty(property)
            .orElse(providers.environmentVariable(env))
            .orNull

    val releaseKeystorePath = signingValue("toucan.keystore.path", "TOUCAN_KEYSTORE_PATH")
    val releaseKeystorePassword = signingValue("toucan.keystore.password", "TOUCAN_KEYSTORE_PASSWORD")

    signingConfigs {
        if (releaseKeystorePath != null && releaseKeystorePassword != null) {
            create("release") {
                storeFile = File(releaseKeystorePath)
                storePassword = releaseKeystorePassword
                keyAlias = signingValue("toucan.key.alias", "TOUCAN_KEY_ALIAS") ?: "toucan"
                keyPassword = signingValue("toucan.key.password", "TOUCAN_KEY_PASSWORD")
                    ?: releaseKeystorePassword
            }
        }
    }
    buildTypes {
        getByName("release") {
            // R8 shrinking/optimization. Required by Google Play's DEX product requirement
            // (apps with >10 MB of DEX need >=25% optimization coverage, enforced from 2027-02-15).
            // IMPORTANT: test a RELEASE build on a device (multiplayer, decks, purchases) after changes here.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
    }
    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    coreLibraryDesugaring(libs.desugar.jdk.libs)
    debugImplementation(compose.uiTooling)
}

