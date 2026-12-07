// Los cuadros de «Otras vidas»: el dibujo de `ui/escenas/` y su biblioteca de paisaje (`ui/escenas/paisaje/`).
// Salió de :app en noviembre de 2026 para que el compilador de Kotlin no tenga que tragarse toda la app de una vez.
// Lo de pantalla de `ui/escenas/` (el cuadro de Hoy, el cuadro completo, el ambiente, la vista con el gato) se quedó en
// :app, en el mismo paquete, porque usa media app (el gato, la configuración, Android).
//
// Biblioteca de Android con el complemento de Compose, con las mismas versiones y opciones que :app: sin el complemento
// cambiaría la inferencia de estabilidad y, con ella, las recomposiciones.
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    // Para las pruebas: pone layoutlib (los gráficos de Android de verdad) donde corren, como en :app. Sin él, `Path`,
    // `ImageBitmap` y `Canvas` son de mentira («not mocked»). Ver ArranqueDeGraficosPrueba.
    id("app.cash.paparazzi")
}

android {
    namespace = "io.github.ruddy2003.vestigium.escenas"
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
    // Las escenas leen la ficha del día de cada personaje (sus tipos salen en lo público de :escenas).
    api(project(":vidas"))
    // Desde la fase 2 (dic 2026) `TemaId` y `Epoca` viven en :base; las escenas eligen su cuadro por tema (sale en lo público).
    api(project(":base"))

    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")

    testImplementation("junit:junit:4.13.2")
}

// Como en :app: cada prueba deja en el registro cuándo empieza.
tasks.withType<Test>().configureEach {
    maxHeapSize = "2g"
    testLogging { events("started", "failed") }
}
