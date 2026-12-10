import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

val signingPropsFile = rootProject.file("signing.properties")
val signingProps = Properties().apply {
    if (signingPropsFile.isFile) {
        signingPropsFile.inputStream().use { load(it) }
    }
}

fun signingProp(name: String): String? =
    signingProps.getProperty(name)?.takeIf { it.isNotBlank() }
        ?: (project.findProperty(name) as String?)?.takeIf { it.isNotBlank() }
        ?: System.getenv(name)?.takeIf { it.isNotBlank() }

android {
    namespace = "com.rvoidex7.floatingghostimage"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.rvoidex7.floatingghostimage"
        minSdk = 26
        targetSdk = 36
        versionCode = 7
        versionName = "1.6"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        val keystorePath = signingProp("RELEASE_KEYSTORE_PATH")
        val storePass = signingProp("RELEASE_STORE_PASSWORD")
        val alias = signingProp("RELEASE_KEY_ALIAS")
        val keyPass = signingProp("RELEASE_KEY_PASSWORD")

        if (keystorePath != null && storePass != null && alias != null && keyPass != null) {
            create("release") {
                storeFile = file(keystorePath).takeIf { it.exists() } ?: rootProject.file(keystorePath)
                storePassword = storePass
                keyAlias = alias
                keyPassword = keyPass
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.findByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Disable debugging for smaller APK
            isDebuggable = false
            // Disable JNI debugging
            isJniDebuggable = false
        }
    }

    // Build features - disable unused features
    buildFeatures {
        buildConfig = true
        viewBinding = false
        dataBinding = false
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}