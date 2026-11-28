plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.salman.health.mobile"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.salman.health.mobile"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Sunucu tarafı AI yemek-analizi proxy'si ve USDA anahtarı: gerçek değerler
        // local.properties veya CI secret'larından gelir; burada boş varsayılanlar güvenlidir
        // (repository katmanı boş anahtarla "yapılandırılmadı" durumuna düşer, çökmez).
        buildConfigField("String", "FOOD_VISION_BASE_URL", "\"${project.findProperty("FOOD_VISION_BASE_URL") ?: ""}\"")
        buildConfigField("String", "FOOD_VISION_API_KEY", "\"${project.findProperty("FOOD_VISION_API_KEY") ?: ""}\"")
        buildConfigField("String", "USDA_API_KEY", "\"${project.findProperty("USDA_API_KEY") ?: ""}\"")
        buildConfigField("String", "ADMOB_APP_ID", "\"${project.findProperty("ADMOB_APP_ID") ?: "ca-app-pub-3940256099942544~3347511713"}\"")
        buildConfigField("String", "ADMOB_BANNER_UNIT_ID", "\"${project.findProperty("ADMOB_BANNER_UNIT_ID") ?: "ca-app-pub-3940256099942544/9214589741"}\"")
        buildConfigField("String", "ADMOB_INTERSTITIAL_UNIT_ID", "\"${project.findProperty("ADMOB_INTERSTITIAL_UNIT_ID") ?: "ca-app-pub-3940256099942544/1033173712"}\"")
        buildConfigField("String", "ADMOB_REWARDED_UNIT_ID", "\"${project.findProperty("ADMOB_REWARDED_UNIT_ID") ?: "ca-app-pub-3940256099942544/5224354917"}\"")

        manifestPlaceholders["admobAppId"] =
            (project.findProperty("ADMOB_APP_ID") as String? ?: "ca-app-pub-3940256099942544~3347511713")
    }

    buildFeatures {
        compose = true
        buildConfig = true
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
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material3.adaptive)
    implementation(libs.androidx.material.icons.extended)
    debugImplementation(libs.androidx.ui.tooling)

    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    ksp(libs.hilt.compiler)

    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    // CameraX'in ListenableFuture (ProcessCameraProvider.getInstance) kullanımı, AdMob'un
    // taşıdığı tam Guava ile aksi halde çakışıp "Cannot access class ListenableFuture"
    // derleme hatası veriyor; sürümü açıkça sabitleyerek çakışmayı çözüyoruz.
    implementation(libs.guava)

    implementation(libs.play.services.location)
    implementation(libs.androidx.work.runtime.ktx)

    // Wear OS veri katmanı: saatten gelen canlı nabız mesajlarını almak için
    // (AdMob'un aksine bu bağımlılık :wear modülüyle paylaşılabilir, sorun teşkil etmez).
    implementation(libs.play.services.wearable)

    // AdMob + UMP: yalnızca :mobile modülünde, :wear'da KESİNLİKLE YOK.
    implementation(libs.play.services.ads)
    implementation(libs.user.messaging.platform)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
}
