// «Otras vidas»: los personajes, sus calendarios y sus cuentos (el paquete `vidas` y `data/OtrasVidas.kt`).
// Salió de :app en noviembre de 2026 para que el compilador de Kotlin no tenga que tragarse toda la app de una vez.
//
// Es biblioteca de Android con el complemento de Compose, igual que :app, aunque su código no usa Compose: sus clases
// (la ficha del día, las vidas, los climas…) llegan como parámetros a los composables de :escenas y de :app, y el
// complemento es el que les marca la estabilidad. Sin él, Compose las tomaría por inestables y cambiarían las
// recomposiciones.
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "io.github.ruddy2003.vestigium.vidas"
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
    // Solo para el complemento de Compose (pide el runtime para marcar la estabilidad de cada clase).
    implementation("androidx.compose.runtime:runtime")

    testImplementation("junit:junit:4.13.2")
}

// Como en :app: cada prueba deja en el registro cuándo empieza.
tasks.withType<Test>().configureEach {
    maxHeapSize = "2g"
    testLogging { events("started", "failed") }
}
