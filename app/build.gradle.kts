plugins {
    id("com.android.application") version "9.4.0"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.10"
}

android {
    namespace = "com.tempusrevolve.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.tempusrevolve.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 21
        versionName = "0.1.20"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
    }
    androidResources {
        noCompress += listOf("glb", "filamat", "ktx")
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.02.01"))
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.material3:material3")
    implementation("io.github.sceneview:arsceneview:4.76.0")
    testImplementation("junit:junit:4.13.2")
}
