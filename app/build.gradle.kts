plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.utxicotepec.proyecto_integrador_android_studio"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.utxicotepec.proyecto_integrador_android_studio"
        minSdk = 30
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    // Para cargas de imágenes opcionales
    implementation("com.github.bumptech.glide:glide:4.16.0")
}