package io.github.ruddy2003.vestigium.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

// Cómo se ve la página abierta de cada tema (la clase; los papeles de cada tema, `pagina()`, siguen en ui/Libros.kt, en :app).
// La usan los muebles del Ideario y de la biblioteca. Se mudó tal cual a :base en la fase 2 de los módulos (dic 2026).

enum class Rayas { NADA, RENGLONES, CUADRICULA, NUMEROS }

/** Cómo se ve una página abierta en cada tema. */
class Pagina(val fondo: Int?, val color: Color, val tinta: Color, val tenue: Color, val acento: Color, val detalle: Color,
             val texto: FontFamily, val tam: Float, val interlinea: Float, val oscura: Boolean, val rayas: Rayas = Rayas.NADA,
             val capitular: FontFamily? = null)
