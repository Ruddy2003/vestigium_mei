// Las piezas comunes de cada tema (`ui/comun/`, `DisenoComun`): botones, campos, tarjetas, filas, avisos, cifras…
// Salió de :app en diciembre de 2026 (fase 2 de los módulos) para que el compilador de Kotlin no tenga que tragarse toda
// la app de una vez y para que un cambio en un mueble no recompile los demás. Lo que conecta el mueble con la app (el
// reparto `diseno<Mueble>(tema)`, la entrada que lee el tema elegido o los datos, y Psicodelia, que lee la intensidad) se
// quedó en :app, en el mismo paquete.
//
// Biblioteca de Android con el complemento de Compose, con las mismas versiones y opciones que :app: sin el complemento
// cambiaría la inferencia de estabilidad y, con ella, las recomposiciones.
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "io.github.ruddy2003.vestigium.muebles.comun"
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
    // Los temas, sus letras y la luz de los muebles (sus tipos salen en lo público de este módulo).
    api(project(":base"))
    // Las utilidades de dibujo de los muebles (`mezcla`, `azar`, `vetas`…).
    implementation(project(":muebles:ideario"))
    // `textoEn`, el texto encajado en un rectángulo de la biblioteca.
    implementation(project(":muebles:biblioteca"))

    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
}
