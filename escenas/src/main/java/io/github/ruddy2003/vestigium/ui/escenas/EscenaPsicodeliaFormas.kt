package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.calle
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.p
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono

/** Una pared de pie sobre la calle, de ([sa], [da]) a ([sb], [db]) en medidas de la calle. Un punto suyo va de 0 (en a) a 1 (en b). */
internal class ParedPsicodelia(val sa: Float, val da: Float, val sb: Float, val db: Float) {
    /** La normal que mira a quien mira. */
    val n: V3 = CamaraPsicodelia.unidad(calle(db - da, sa - sb, 0f)).let { if (CamaraPsicodelia.porPunto(it, en(0.5f, 0f)) > 0f) it * -1f else it }
    val largo: Float = kotlin.math.hypot(sb - sa, db - da)
    fun en(u: Float, y: Float): V3 = calle(sa + (sb - sa) * u, da + (db - da) * u, y)
    /** El trozo de pared de [u0] a [u1] y de la altura [y0] a la [y1]. */
    fun trozo(u0: Float, u1: Float, y0: Float, y1: Float): Path = CamaraPsicodelia.trazo(en(u0, y0), en(u1, y0), en(u1, y1), en(u0, y1))
}

/** Las formas con que se levanta la calle: paredes, cajas y tablas en perspectiva, cada cara con su luz. */
internal object FormasPsicodelia {
    private val CIELO = CamaraPsicodelia.N_CIELO
    private val SUELO = V3(0f, -1f, 0f)
    private val FRENTE = CamaraPsicodelia.N_FACHADA
    private val CUESTA_ARRIBA = CamaraPsicodelia.N_ARRIBA_DE_LA_CUESTA

    /** Un trozo de pared de un solo color. */
    fun DrawScope.trozo(v: VistaPsicodelia, w: ParedPsicodelia, u0: Float, u1: Float, y0: Float, y1: Float, c: Color, enSombra: Boolean = false) =
        drawPath(w.trozo(u0, u1, y0, y1), v.cara(c, w.n, w.en((u0 + u1) / 2f, (y0 + y1) / 2f), enSombra = enSombra))

    /**
     * Una caja a escuadra con la calle, con las caras que se ven desde el rellano: el costado que mira calle arriba, el
     * frente, y la tapa o la panza, según quede por debajo o por encima de los ojos.
     */
    fun DrawScope.caja(v: VistaPsicodelia, s0: Float, s1: Float, d0: Float, d1: Float, y0: Float, y1: Float, c: Color, tapa: Color = c, enSombra: Boolean = false) {
        val medio = calle((s0 + s1) / 2f, (d0 + d1) / 2f, (y0 + y1) / 2f)
        if (y1 < CamaraPsicodelia.OJO) drawPath(CamaraPsicodelia.trazo(calle(s0, d0, y1), calle(s1, d0, y1), calle(s1, d1, y1), calle(s0, d1, y1)), v.cara(tapa, CIELO, medio, enSombra = enSombra))
        if (y0 > CamaraPsicodelia.OJO) drawPath(CamaraPsicodelia.trazo(calle(s0, d0, y0), calle(s1, d0, y0), calle(s1, d1, y0), calle(s0, d1, y0)), v.cara(c, SUELO, medio, enSombra = true))
        if (s0 > 0f) drawPath(CamaraPsicodelia.trazo(calle(s0, d0, y0), calle(s0, d1, y0), calle(s0, d1, y1), calle(s0, d0, y1)), v.cara(c, CUESTA_ARRIBA, medio, enSombra = enSombra))
        if (s1 < 0f) drawPath(CamaraPsicodelia.trazo(calle(s1, d0, y0), calle(s1, d1, y0), calle(s1, d1, y1), calle(s1, d0, y1)), v.cara(c, CUESTA_ARRIBA * -1f, medio, enSombra = enSombra))
        drawPath(CamaraPsicodelia.trazo(calle(s0, d0, y0), calle(s1, d0, y0), calle(s1, d0, y1), calle(s0, d0, y1)), v.cara(c, FRENTE, medio, enSombra = enSombra))
    }

    /**
     * Las tablas solapadas de una pared: la raya de sombra que deja cada una sobre la de abajo, cada [paso] metros, en un solo trazo.
     */
    fun DrawScope.tablas(v: VistaPsicodelia, w: ParedPsicodelia, u0: Float, u1: Float, y0: Float, y1: Float, paso: Float, c: Color, fuerza: Float = 0.5f) {
        val en = w.en((u0 + u1) / 2f, (y0 + y1) / 2f); val lejos = v.lejos(en.z); val rayas = Path(); var y = y0 + paso
        while (y < y1 - paso * 0.4f) { val a = p(w.en(u0, y)); val b = p(w.en(u1, y)); rayas.moveTo(a.x, a.y); rayas.lineTo(b.x, b.y); y += paso }
        if (v.tinta) { // la trama del grabado
            if (v.cara(c, w.n, en).let { it != ColorPsicodelia.NEGRO && it != TintaPsicodelia.VIOLETA } && en.z < 24f) drawPath(rayas, TintaPsicodelia.VIOLETA, style = Stroke(0.7f)); return
        }
        drawPath(rayas, v.cara(lerp(c, ColorPsicodelia.SOMBRA, 0.5f), w.n, en, enSombra = true).copy(alpha = fuerza * (1f - 0.8f * lejos)), style = Stroke((0.045f * CamaraPsicodelia.k(en.z)).coerceIn(0.4f, 0.8f)))
    }

    /** Cuánto baja por la pared la sombra de algo que sale de ella [vuelo] metros. */
    fun cuelga(v: VistaPsicodelia, vuelo: Float): Float =
        if (v.sol.d > -0.12f || v.sol.fuerza < 0.05f) 0.8f * vuelo else (vuelo * v.sol.dir.y / -v.sol.d).coerceIn(0.35f * vuelo, 1.7f * vuelo)

    /** Hacia dónde (en metros calle abajo) se corre la sombra de algo que sale de la pared [vuelo] metros. */
    fun corre(v: VistaPsicodelia, vuelo: Float): Float =
        if (v.sol.fuerza < 0.05f) 0f else (-vuelo * v.sol.s / (-v.sol.d).coerceAtLeast(0.35f)).coerceIn(-1.7f * vuelo, 1.7f * vuelo)

    /** Una tabla tendida en diagonal en el plano `d` = [d]: del punto (s, y) [a] al [b], de [grueso] metros de canto. */
    fun DrawScope.tabla(v: VistaPsicodelia, a: Offset, b: Offset, d: Float, grueso: Float, c: Color, enSombra: Boolean = false) =
        drawPath(CamaraPsicodelia.trazo(calle(a.x, d, a.y), calle(b.x, d, b.y), calle(b.x, d, b.y - grueso), calle(a.x, d, a.y - grueso)),
            v.cara(c, FRENTE, calle((a.x + b.x) / 2f, d, (a.y + b.y) / 2f), enSombra = enSombra))

    /** Un polígono en el plano `d` = [d], dado por sus puntos (s, y). */
    fun plano(d: Float, puntos: List<Offset>): Path = poligono(puntos.map { p(it.x, d, it.y) })

    /** Un palo redondo de pie, en el lienzo: del pie [abajo] a la punta [arriba], con el lado de la luz, el propio y el de la sombra. */
    fun DrawScope.palo(v: VistaPsicodelia, abajo: Offset, arriba: Offset, ancho0: Float, ancho1: Float, c: Color, en: V3, enSombra: Boolean = false) {
        // Tres tiras, como un gouache: la que mira a la luz, la del medio y la de la sombra, más ancha del lado contrario.
        if (v.tinta) TintaPsicodelia.REGISTRO.let { r -> // la plancha corrida, que lo despega de lo oscuro
            drawPath(poligono(Offset(abajo.x - ancho0 / 2f + r.x, abajo.y), Offset(abajo.x + ancho0 / 2f + r.x, abajo.y), Offset(arriba.x + ancho1 / 2f + r.x, arriba.y), Offset(arriba.x - ancho1 / 2f + r.x, arriba.y)), ColorPsicodelia.ULTRAMAR)
            drawPath(poligono(Offset(abajo.x - ancho0 / 2f - r.x, abajo.y), Offset(abajo.x + ancho0 / 2f - r.x, abajo.y), Offset(arriba.x + ancho1 / 2f - r.x, arriba.y), Offset(arriba.x - ancho1 / 2f - r.x, arriba.y)), ColorPsicodelia.MAGENTA)
        }
        val tiras = listOf(-1f to -0.3f, -0.3f to 0.35f, 0.35f to 1f)
        for ((a, b) in tiras) {
            val t = (a + b) / 2f; val n = CamaraPsicodelia.unidad(V3(t, 0f, -kotlin.math.sqrt((1f - t * t).coerceAtLeast(0.05f))))
            drawPath(poligono(Offset(abajo.x + ancho0 / 2f * a - 0.1f, abajo.y), Offset(abajo.x + ancho0 / 2f * b + 0.1f, abajo.y), Offset(arriba.x + ancho1 / 2f * b + 0.1f, arriba.y), Offset(arriba.x + ancho1 / 2f * a - 0.1f, arriba.y)),
                v.cara(c, n, en, enSombra = enSombra))
        }
    }
}
