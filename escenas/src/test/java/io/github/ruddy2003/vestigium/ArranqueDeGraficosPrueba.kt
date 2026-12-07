package io.github.ruddy2003.vestigium

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import org.junit.Rule
import org.junit.Test

/**
 * Arranca los gráficos de Android de verdad antes que las demás pruebas de :escenas. No prueba ni captura nada.
 *
 * Hasta el 30 nov 2026 estas pruebas corrían en :app, después de las capturas de Paparazzi (Gradle corre las clases en
 * orden alfabético, y «Capturas…» va antes que «Escena…»), que dejaban layoutlib y sus bibliotecas nativas cargados en
 * la JVM de pruebas. Así `Path`, `ImageBitmap` y `Canvas` dibujaban de verdad: las pruebas que dibujan corrían y las
 * que miden caminos pasaban. En :escenas solo, sin esto, las primeras se saltan (`Assume`) y las segundas fallan con
 * «Method … not mocked». Esta clase va primero por su nombre y deja cargado lo mismo, con la misma configuración que
 * `Capturas`: basta con que la regla prepare la sesión.
 */
class ArranqueDeGraficosPrueba {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_6, theme = "android:Theme.Material.NoActionBar", showSystemUi = false, useDeviceResolution = true)

    @Test fun cargaLosGraficosDeAndroid() {
        paparazzi.context
    }
}
