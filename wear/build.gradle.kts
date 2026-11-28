plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.salman.health.wear"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.salman.health.wear"
        minSdk = 30 // Wear OS 3+
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
}

dependencies {
    implementation(project(":shared"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    implementation(libs.wear.compose.material)
    implementation(libs.wear.compose.foundation)
    implementation(libs.wear.tooling.preview)
    implementation(libs.play.services.wearable)
    implementation(libs.kotlinx.coroutines.play.services)

    implementation(libs.androidx.health.services.client)
    implementation(libs.androidx.health.connect.client)
    // health-services-client'ın ListenableFuture (unregisterMeasureCallbackAsync) kullanımı,
    // :mobile'daki CameraX+AdMob çakışmasıyla aynı kökten: "Cannot access class
    // ListenableFuture" derleme hatasını, sürümü açıkça sabitleyerek çözüyoruz.
    implementation(libs.guava)

    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    ksp(libs.hilt.compiler)

    // KRİTİK: AdMob / play-services-ads BU MODÜLE KESİNLİKLE EKLENMEYECEK.

    testImplementation(libs.junit)
}
