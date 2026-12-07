// La base que comparten la app, los muebles y las escenas: los temas (`TemaId`, `Temas` y sus nombres, las letras y la escala
// de tonos de los muebles), las fechas de los temas que llevan calendario propio y sus trazos, la página de cada tema, la luz
// de los muebles y las fechas de la app. Salió de :app en diciembre de 2026 (fase 2 de los módulos) para que los muebles
// puedan compilarse fuera de la app. Lo que lee la base de datos o el estado de la app (Estilo, CaraTema, Tonos) se quedó en
// :app.
//
// Biblioteca de Android, porque lleva recursos: las letras de `res/font` (su `R` es `io.github.ruddy2003.vestigium.base.R`).
// Con el complemento de Compose (sin él cambiaría la inferencia de estabilidad) y el de serialización (`CambioZona` se guarda
// en la configuración), con las mismas versiones y opciones que :app.
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "io.github.ruddy2003.vestigium.base"
    compileSdk = 35

    defaultConfig {
        minSdk = 30
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")

    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
}
