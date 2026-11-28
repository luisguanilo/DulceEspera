plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace  = "com.dulceespera.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.dulceespera.app"
        minSdk        = 26
        targetSdk     = 35
        versionCode   = 2
        versionName   = "0.2.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Configuración de seguridad por tipo de compilación (ISO/IEC 27002:2022 – 8.31 y 8.33)
    buildTypes {
        debug {
            // Depuración: datos sintéticos, capturas permitidas para documentar evidencias
            // y cierre por inactividad corto para poder probarlo.
            buildConfigField("boolean", "CARGAR_DATOS_DEMO", "true")
            buildConfigField("boolean", "BLOQUEAR_CAPTURAS", "false")
            buildConfigField("int", "INACTIVIDAD_MINUTOS", "2")
        }
        release {
            // Release: sin cuentas ni datos precargados, capturas bloqueadas y código ofuscado.
            buildConfigField("boolean", "CARGAR_DATOS_DEMO", "false")
            buildConfigField("boolean", "BLOQUEAR_CAPTURAS", "true")
            buildConfigField("int", "INACTIVIDAD_MINUTOS", "10")
            isMinifyEnabled   = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose     = true
        buildConfig = true
    }
}

// Exporta el esquema de Room para versionar y revisar cada cambio de la base (8.32)
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    androidTestImplementation(composeBom)

    // Compose UI
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation(libs.androidx.compose.ui.tooling)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // Google Fonts — Inter + Roboto
    implementation("androidx.compose.ui:ui-text-google-fonts")

    // Navigation
    implementation("androidx.navigation:navigation-compose:2.8.5")

    // Lifecycle + ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    // Room
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // Hilt
    implementation("com.google.dagger:hilt-android:2.60.1")
    ksp("com.google.dagger:hilt-compiler:2.54")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    // Cifrado de la base local en reposo (SQLCipher, AES-256) – ISO/IEC 27002:2022 8.24
    implementation("net.zetetic:sqlcipher-android:4.6.1@aar")
    implementation("androidx.sqlite:sqlite-ktx:2.4.0")

    // Se retiraron Retrofit, OkHttp logging-interceptor y WorkManager: no se usaban y
    // ampliaban la superficie de ataque de la cadena de suministro (5.21 y 8.8).

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    // Core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    // Tests
    testImplementation(libs.junit)
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)




    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
}