package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// =====================================================================
//  Arcontes: negro a la encáustica, de ojos de luz, con el cordón y la gema de jaspe verde y su filo violeta
// =====================================================================
//
// Sale del gato de pixel del tema (`assets/gato/arcontes_*`, `herramientas/gato/gato21.py`): negro cálido (#2A2226),
// pintado a la encáustica como los retratos de El Fayum, con los ojos de luz (el blanco violeta de la grieta), la nariz
// parda (#5E3E44) y, al cuello, un cordón de cuero con una gema ovalada de jaspe verde (#3E6B4E). De noche, la luz de la
// grieta le deja un filo violeta en el lomo (el #44397A del de pixel).
//
// - **Los ojos:** el motor aclara el ojo sobre un pelo tan oscuro hasta casi el blanco; se le da el violeta del halo de la
//   grieta (#B9A3FF, el del de pixel) para que quede en blanco violeta y no en blanco crema.
// - **El filo violeta** **[Diseño propio]**: va con el `filo` del motor, que sigue la silueta entera (lomo, nuca, orejas y
//   cola) en todas las posturas y desde todos los lados. El motor lo deja más fiel a su color que el resto del gato, así
//   que de noche, cuando el negro se apaga, el filo violeta queda; de día es el brillo azulado del pelo negro al sol. (El
//   `Pelaje` de hoy no deja encenderlo solo de noche.)
// - **La encáustica:** encima del negro, unos toques cortos de cera a lo largo del lomo, del ocre del brillo de la cera
//   del de pixel (#97805C) de día y gris violáceo de noche, solo de perfil y de tres cuartos. Le dan forma al negro, que
//   si no se lee como un agujero.
// - **La gema, lisa** **[Diseño propio]**: el de pixel le graba una figura de Abraxas; aquí va pulida y sin grabado (ni
//   gallo ni serpientes), con su brillo. El cordón, del cuero del códice del tema (#6B4A2E), un poco más claro que el del
//   de pixel (#4A321E), para que sobre el negro se vea de dónde cuelga la gema.
//
// Sus dos acciones están en `PelajeArcontesAcciones.kt`.
//
// Lo que no se puede con el `Pelaje` de hoy (se anota para el autor): el filo no se enciende solo de noche (el del motor
// es de un color fijo); los ojos no llevan el halo del de pixel (el accesorio no sabe dónde quedan ni si están abiertos).

internal val AR_MANTO = Color(0xFF2A2226)
private val AR_CLARO = Color(0xFF3B2F33)
private val AR_MARCA = Color(0xFF0B0709)
internal val AR_OJOS = Color(0xFFB9A3FF)
private val AR_NARIZ = Color(0xFF5E3E44)
internal val AR_CORDON = Color(0xFF6B4A2E)
internal val AR_JASPE = Color(0xFF3E6B4E)
private val AR_JASPE_OSC = Color(0xFF2B4C38)
private val AR_JASPE_LUZ = Color(0xFF57876A)
private val AR_JASPE_BRILLO = Color(0xFFE8F4E6)
private val AR_CERA = Color(0xFF97805C)
private val AR_CERA_NOCHE = Color(0xFF766A92)
/** El filo violeta: el del de pixel (#44397A), un poco más claro para que de noche se vea sobre el negro apagado. */
internal val AR_FILO = Color(0xFF54459A)
/** La luz de la grieta (`TrazosArcontes`): el blanco y su halo violeta. */
internal val AR_GRIETA = Color(0xFFF4F1FF)
internal val AR_GRIETA_HALO = Color(0xFF9C7BFF)

private fun unidadAr(v: Offset, siNo: Offset = Offset(1f, 0f)) = sqrt(v.x * v.x + v.y * v.y).let { if (it < 0.001f) siNo else v / it }

/**
 * El tronco del gato en una postura (como `Tronco` en `Pelajes.kt`): [en] da el punto a [t] del camino de la cadera (0)
 * al hombro (1), a [h] (de 0 a 1) del eje hacia el lomo; [s] y [co], desde dónde se le ve.
 */
private class TroncoAr(val p: PuntosGato) {
    private val angulo = (PI / 2 * (1f - p.giro.coerceIn(-1f, 1f))).toFloat()
    val s = sin(angulo).coerceIn(0f, 1f); val co = cos(angulo).coerceIn(-1f, 1f)
    val deEspaldas = p.giro < -0.75f; val deFrente = p.giro > 0.75f
    private val medio = p.lomo + Offset(0f, 3.9f)
    val dir = unidadAr(p.hombro - p.cadera)
    /** Hacia el lomo. */
    val arriba = Offset(dir.y, -dir.x)
    private fun centro(t: Float): Offset = if (t < 0.5f) p.cadera + (medio - p.cadera) * (t * 2f) else medio + (p.hombro - medio) * ((t - 0.5f) * 2f)
    private fun radio(t: Float) = if (t < 0.5f) Gatuno.R_GRUPA + (3.9f - Gatuno.R_GRUPA) * t * 2f else 3.9f + (Gatuno.R_PECHO - 3.9f) * (t - 0.5f) * 2f
    fun en(t: Float, h: Float): Offset = centro(t) + arriba * (h * radio(t))
}

/** Pinta [bloque] sin tapar la cabeza (salvo de espaldas, que queda detrás del cuerpo). */
private inline fun DrawScope.sinTaparCabezaAr(p: PuntosGato, crossinline bloque: DrawScope.() -> Unit) {
    if (p.giro < -0.25f) { bloque(); return }
    clipPath(Path().apply { addOval(Rect(p.cabeza, Gatuno.R_CABEZA + 0.2f)) }, ClipOp.Difference) { bloque() }
}

/** Lo puesto: los toques de cera y el cordón con la gema. */
private val puestoArcontes: DrawScope.(PuntosGato, LuzGato) -> Unit = { p, luz ->
    val k = TroncoAr(p)
    if (!k.deEspaldas && !k.deFrente && k.s > 0.45f) sinTaparCabezaAr(p) { cera(k, luz) }
    gema(p, k, luz)
}

/** Dónde caen los toques de cera: (a qué altura del camino de la cadera al hombro; a qué altura del lomo al vientre). */
private val TOQUES = listOf(
    0.1f to 0.62f, 0.2f to 0.78f, 0.27f to 0.48f, 0.36f to 0.7f, 0.44f to 0.84f, 0.5f to 0.55f,
    0.58f to 0.74f, 0.66f to 0.86f, 0.72f to 0.5f, 0.8f to 0.7f, 0.88f to 0.58f, 0.16f to 0.34f, 0.62f to 0.3f,
)

/**
 * Los toques de cera del lomo: cortos, a lo largo de la forma, del ocre del brillo de la cera de día y gris violáceo de
 * noche; más claros cuanto más arriba, donde le da la luz.
 */
private fun DrawScope.cera(k: TroncoAr, luz: LuzGato) {
    val tinte = lerp(AR_CERA, AR_CERA_NOCHE, luz.noche)
    for ((i, th) in TOQUES.withIndex()) {
        val (t, h) = th
        val c = k.en(t, h)
        val giro = ((i * 37) % 9 - 4) * 0.05f
        val u = unidadAr(k.dir + k.arriba * giro)
        val largo = 1.1f + (i % 3) * 0.3f
        val fuerza = (0.09f + 0.17f * h) * (0.75f + 0.25f * (i % 2))
        drawLine(luz.tono(tinte).copy(alpha = fuerza), c - u * largo, c + u * largo, 0.55f, StrokeCap.Round)
    }
}

/**
 * La gema: un óvalo de jaspe verde pulido, sin grabado, colgado del cordón por un lazo corto, por delante del cuello; con
 * su luz arriba, su canto oscuro abajo y su brillo (de noche, del blanco violeta de la grieta). De espaldas no se ve.
 */
private fun DrawScope.gema(p: PuntosGato, k: TroncoAr, luz: LuzGato) {
    if (p.giro < -0.25f) return
    val nuca = unidadAr(p.cabeza - p.hombro, Offset(0f, -1f)).let { Offset(it.y, -it.x) }
    val nudo = p.cuello - nuca * (3.4f * k.s) + Offset(0f, 1.3f + 2.3f * k.co.coerceAtLeast(0f))
    // Echado, la gema descansa en el suelo: no baja de él.
    val c = Offset(nudo.x + 0.1f, minOf(nudo.y + 2.1f, -1.9f))
    drawLine(luz.tono(AR_CORDON), nudo + Offset(0f, -0.9f), nudo + Offset(0.05f, 0.5f), 0.45f, StrokeCap.Round)
    drawOval(luz.tono(AR_JASPE_OSC), Offset(c.x - 1.38f, c.y - 1.72f), Size(2.76f, 3.44f))
    drawOval(luz.tono(AR_JASPE), Offset(c.x - 1.2f, c.y - 1.62f), Size(2.3f, 3.1f))
    drawOval(luz.tono(AR_JASPE_LUZ), Offset(c.x - 1.0f, c.y - 1.45f), Size(1.45f, 1.85f))
    // Las vetas del jaspe, apenas.
    drawLine(luz.tono(AR_JASPE_OSC).copy(alpha = 0.5f), c + Offset(-0.7f, 0.5f), c + Offset(0.6f, 0.9f), 0.18f)
    val brillo = lerp(AR_JASPE_BRILLO, AR_GRIETA, luz.noche)
    drawCircle(brillo.copy(alpha = 0.85f), 0.34f, c + Offset(-0.45f, -0.75f))
    drawCircle(lerp(AR_JASPE_LUZ, AR_GRIETA_HALO, luz.noche).copy(alpha = 0.4f + 0.3f * luz.noche), 0.22f, c + Offset(0.55f, 0.95f))
}

/** El gato de Arcontes. Sus dos acciones están en `PelajeArcontesAcciones.kt`. */
internal val PELAJE_ARCONTES = Pelaje(
    manto = AR_MANTO, claro = AR_CLARO, marca = AR_MARCA, dibujo = DibujoPelaje.LISO, ojos = AR_OJOS,
    nariz = AR_NARIZ, collar = AR_CORDON, accesorio = puestoArcontes, filo = AR_FILO,
    especiales = listOf(
        EspecialGato("alza la punta de un paño y asoma la luz", true, 8, ::posePano, panoDelGato),
        EspecialGato("eriza el lomo ante una sombra que no se ve", false, 8, ::poseSombra, sombraQuePasa),
    ),
)
