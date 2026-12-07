package io.github.ruddy2003.vestigium.ui.escenas

import io.github.ruddy2003.vestigium.vidas.Clima
import kotlin.math.abs

// =====================================================================
//  El cuadro sin animar y el gato sentado (salió de `GatoCuadro.kt` y `VistaEscena.kt` el 30 nov 2026)
// =====================================================================
//
// `GatoCuadro.kt` (cómo se porta el gato) y `VistaEscena.kt` (el cuadro en pantalla) se quedaron en :app al partir la
// app en módulos, porque usan el ánimo del gato de la app (`Gato.Humor`). Estas cuatro piezas, tal cual estaban, las
// necesitan el dibujo y sus pruebas, así que viven aquí, en :escenas: el instante en que queda la parte viva sin
// animar, el cuadro del gato, el sitio donde se sienta cuando no se anima y si el tiempo lo moja.

/** El instante en que queda la parte viva cuando no se anima (animaciones apagadas, ahorro de energía, capturas). */
const val RELOJ_QUIETO = 3.7f

/**
 * Un cuadro del gato: qué animación y cuál de sus cuadros, dónde pisa ([x], en las unidades del lienzo) y hacia dónde
 * mira ([dir]: 1 a la derecha, −1 a la izquierda). [dy]: cuánto está en el aire. [marcha]: lo larga que es su
 * zancada (1 es la normal). [especial]: cuál de las acciones propias del tema, si [anim] es [AnimGato.ESPECIAL].
 * [alza]: cuánto más arriba que el suelo pisa (negativo: está subido al mirador). [escala]: su tamaño respecto al de
 * abajo (subido queda un poco más lejos, y más chico).
 */
class PasoGato(
    val anim: AnimGato, val i: Int, val x: Float, val dir: Int, val dy: Float = 0f, val marcha: Float = 1f, val especial: Int = -1,
    val alza: Float = 0f, val escala: Float = 1f,
)

/**
 * El gato sentado en su tramo de suelo: lo que se ve cuando no se anima. Se pone en medio, salvo que ahí estorbe: con
 * [anclas], busca el sitio más despejado, lejos del fuego y del objeto del día (para no taparlos ni quedar encima), y
 * lejos de lo que la escena diga que hay plantado en el suelo ([plantado], de `EscenaVida.estorbos`).
 */
fun gatoQuieto(suelo: Ancla, anclas: List<Ancla> = emptyList(), talla: Float = 1f, plantado: List<Float> = emptyList()): PasoGato {
    val medio = (suelo.x + suelo.hasta) / 2f
    val estorbos = anclas.filter { it.tipo == TipoAncla.FUEGO || it.tipo == TipoAncla.OBJETO }.flatMap { listOf(it.x, it.hasta) } + plantado
    val margen = Gatuno.MEDIO_LARGO * talla
    if (estorbos.isEmpty() || suelo.hasta - suelo.x < 2 * margen + 8f) return PasoGato(AnimGato.SENTADO, 0, medio, 1)
    val despejado = 2.4f * margen
    var mejor = medio; var nota = -1f
    var x = suelo.x + margen
    while (x <= suelo.hasta - margen) {
        // Cuánto le queda libre a los lados (hasta lo que basta para no tapar nada); a igualdad, lo más cerca del medio.
        val n = minOf(estorbos.minOf { abs(it - x) }, despejado) - 0.02f * abs(x - medio)
        if (n > nota) { nota = n; mejor = x }
        x += 2f
    }
    return PasoGato(AnimGato.SENTADO, 0, mejor, if (estorbos.minByOrNull { abs(it - mejor) }!! >= mejor) 1 else -1)
}

/** Si llueve o nieva: el gato busca dónde guarecerse. */
fun mojaAlGato(clima: Clima): Boolean = when (clima) {
    Clima.LLUVIA -> true
    Clima.TORMENTA -> true
    Clima.NIEVE -> true
    Clima.DESPEJADO -> false
    Clima.NUBES -> false
    Clima.NIEBLA -> false
    Clima.VIENTO -> false
    Clima.POLVO -> false
    Clima.SIN_CLIMA -> false
}
