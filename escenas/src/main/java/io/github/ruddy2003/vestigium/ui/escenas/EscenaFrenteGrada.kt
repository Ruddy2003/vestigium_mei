package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.eje
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.p
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.cos
import kotlin.math.sin

/**
 * Lo que no se mueve de su sitio en la grada, haya o no casco: la losa con sus raíles, los **picaderos** de madera, la
 * **rampa** de la compuerta y la **grúa pórtico**, baja y solo sobre la grada (no pasa de x = 225, para que el cielo del
 * barrio quede limpio). Detrás del casco crece, mientras él mengua, el montón de chapa.
 */
internal object GradaFrente {
    private val C = ColorFrente
    private val PROA = CamaraFrente.dir(-1f, 0f, 0f)

    /** La losa de la grada con sus raíles, por donde se arrastran los cascos: baja hacia quien mira. */
    fun DrawScope.grada(v: VistaFrente) {
        val losa = listOf(eje(-7f, -4.8f, 0f), eje(-7f, 4.8f, 0f), eje(25f, 4.8f, 0f), eje(25f, -4.8f, 0f)).map { p(it) }
        val claro = v.piso(v.nevado(lerp(C.HORMIGON, C.POLVO, 0.15f)), 18f); val hondo = v.piso(v.nevado(lerp(C.HORMIGON, C.TIERRA, 0.3f)), 40f)
        drawPath(poligono(losa), Brush.linearGradient(listOf(claro, hondo), losa[1], losa[2]))
        val junta = lerp(claro, v.l.tono(C.TINTA), 0.45f); var t = -4f; while (t < 25f) { drawLine(junta.copy(alpha = 0.5f), p(eje(t, -4.8f, 0f)), p(eje(t, 4.8f, 0f)), 0.7f); t += 4f }
        for (u in listOf(-1.7f, 1.7f)) {
            drawPath(poligono(p(eje(-7f, u - 0.2f, 0.02f)), p(eje(-7f, u + 0.2f, 0.02f)), p(eje(25f, u + 0.2f, 0.02f)), p(eje(25f, u - 0.2f, 0.02f))), v.piso(lerp(C.HIERRO, C.OXIDO_HONDO, 0.4f), 24f))
            drawLine(lerp(claro, Color.White, 0.25f), p(eje(-7f, u, 0.03f)), p(eje(4f, u, 0.03f)), 0.8f)
        }
    }

    /** Lo que queda detrás del casco: su sombra de contacto, el montón de chapa, la pata lejana del pórtico y los picaderos. */
    fun DrawScope.detras(v: VistaFrente) {
        monton(v)
        val k = if (v.casco.chapa > 0.2f) 0.75f else 0.34f
        drawPath(poligono(listOf(eje(0.6f, 3.1f, 0f), eje(CascoFrente.LARGO, 3.6f, 0f), eje(CascoFrente.LARGO, -3.6f, 0f), eje(0.6f, -3.1f, 0f)).map { p(it) }), lerp(v.l.tono(C.OXIDO_HONDO), C.TINTA, 0.55f).copy(alpha = k))
        pata(v, -PORTICO_U)
        for (u in listOf(-1.7f, 1.7f)) { for (t in listOf(18.4f, 13.9f, 9.4f, 5.4f, 1.7f)) picadero(v, t, u) }
    }

    /** Un picadero: maderos cruzados, una tanda a lo largo y otra a lo ancho, hasta la panza; entre las cabezas se ve lo oscuro. */
    private fun DrawScope.picadero(v: VistaFrente, t: Float, u: Float) {
        val b = 0.72f; val madera = lerp(C.OXIDO_HONDO, C.HIERRO, 0.22f); val a = eje(t, u, 1f)
        val lado = v.cara(madera, CamaraFrente.DERECHA, a); val frente = v.cara(madera, PROA, a); val testa = v.cara(lerp(madera, C.HUESO_VIEJO, 0.2f), PROA, a); val testaLado = v.cara(lerp(madera, C.HUESO_VIEJO, 0.2f), CamaraFrente.DERECHA, a)
        val hueco = lerp(v.cara(madera, PROA, a, enSombra = true), C.TINTA, 0.4f); val alto = 0.5f
        drawPath(poligono(p(eje(t - b, u - b, 0f)), p(eje(t - b, u + b, 0f)), p(eje(t - b, u + b, 2f)), p(eje(t - b, u - b, 2f))), hueco); drawPath(poligono(p(eje(t - b, u + b, 0f)), p(eje(t + b, u + b, 0f)), p(eje(t + b, u + b, 2f)), p(eje(t - b, u + b, 2f))), hueco)
        fun deFrente(u0: Float, u1: Float, h: Float, c: Color) = drawPath(poligono(p(eje(t - b, u0, h)), p(eje(t - b, u1, h)), p(eje(t - b, u1, h + alto - 0.05f)), p(eje(t - b, u0, h + alto - 0.05f))), c)
        fun deLado(t0: Float, t1: Float, h: Float, c: Color) = drawPath(poligono(p(eje(t0, u + b, h)), p(eje(t1, u + b, h)), p(eje(t1, u + b, h + alto - 0.05f)), p(eje(t0, u + b, h + alto - 0.05f))), c)
        for (k in 0..3) { val h = k * alto
            if (k % 2 == 0) { deFrente(u - b, u + b, h, frente); deLado(t - b, t - b + 0.5f, h, testaLado); deLado(t + b - 0.5f, t + b, h, testaLado) }
            else { deFrente(u - b, u - b + 0.5f, h, testa); deFrente(u + b - 0.5f, u + b, h, testa); deLado(t - b, t + b, h, lado) } }
    }

    /** El montón de chapa: lo que se le quita al casco se apila a su izquierda, y crece mientras él mengua. */
    private fun DrawScope.monton(v: VistaFrente) {
        val cuanto = 1f - v.casco.chapa; if (cuanto < 0.1f) return
        val az = Azar(Semilla.de("frente", "monton")); val n = (3 + 9 * cuanto).toInt()
        for (i in 0 until n) {
            val fila = i / 4; val t = 2f + 3.6f * (i % 4) + az.entero(100) / 90f; val u = -8f + az.entero(100) / 80f; val alto = 0.1f + 0.6f * fila
            val largo = 2.6f + az.entero(100) / 60f; val sube = 0.6f + az.entero(100) / 100f
            val propio = when (az.entero(5)) { 0 -> C.OXIDO; 1 -> C.HIERRO_CLARO; 2 -> C.OXIDO_HONDO; else -> C.HUESO_VIEJO }
            val q = listOf(eje(t, u + 1.6f, alto), eje(t + largo, u + 1.8f, alto + 0.1f), eje(t + largo * 0.9f, u + 0.2f, alto + sube), eje(t + largo * 0.15f, u, alto + sube * 1.15f))
            drawPath(poligono(q.map { p(it) }), v.cara(v.nevado(propio), CamaraFrente.dir(-0.2f, 0.8f, 0.55f), q[0])); drawLine(v.cara(lerp(propio, C.TINTA, 0.5f), PROA, q[0]), p(q[0]), p(q[1]), 1f)
        }
    }

    /** Lo que queda delante del casco: la rampa y el pórtico. */
    fun DrawScope.delante(v: VistaFrente) { if (v.casco.chapa > 0.3f) rampa(v); portico(v) }

    private fun hierro(v: VistaFrente, en: V3, claro: Float = 0f) = v.cara(lerp(C.HIERRO, C.HIERRO_CLARO, claro), CamaraFrente.dir(-0.9f, 0.3f, 0.1f), en)

    /** La rampa de tablones por donde se entra al casco: del suelo al umbral de la compuerta, con su pasamanos de tubo. */
    private fun DrawScope.rampa(v: VistaFrente) {
        val t0 = 10.2f; val t1 = 11.6f; val u0 = 3f; val u1 = 6.4f; val h = 2f; val en = eje(10.9f, 4.6f, 1f)
        val tabla = v.cara(v.nevado(lerp(C.TIERRA, C.HUESO_VIEJO, 0.55f), v.nieve * 0.7f), CamaraFrente.dir(0f, 0.45f, 0.9f), en); val canto = lerp(tabla, C.TINTA, 0.5f)
        fun q(t: Float, k: Float, alza: Float = 0f) = p(eje(t, u1 + (u0 - u1) * k, h * k + alza))
        drawPath(poligono(q(t0, 0f), q(t0, 1f), p(eje(t0, u0, 0f))), lerp(v.l.tono(C.OXIDO_HONDO), C.TINTA, 0.6f).copy(alpha = 0.7f))
        drawPath(poligono(q(t0, 0f), q(t1, 0f), q(t1, 1f), q(t0, 1f)), tabla); drawLine(canto, q(t0, 0f), q(t0, 1f), 1.8f)
        for (k in 1..6) drawLine(canto.copy(alpha = 0.6f), q(t0, k / 7f), q(t1, k / 7f), 0.8f)
        val palo = hierro(v, en, 0.35f); for (k in listOf(0.05f, 0.95f)) drawLine(palo, q(t0, k), q(t0, k, 1f), 1.1f); drawLine(palo, q(t0, 0.05f, 1f), q(t0, 0.95f, 1f), 1.1f)
    }

    private const val PORTICO_T = 17.6f
    private const val PORTICO_U = 5.1f
    private const val PORTICO_ALTO = 10.9f

    /** Una pata del pórtico, en A, a [u] del eje. */
    private fun DrawScope.pata(v: VistaFrente, u: Float) {
        val arriba = eje(PORTICO_T, u, PORTICO_ALTO); val luz = hierro(v, arriba, 0.45f); val som = hierro(v, arriba, 0f)
        for ((dt, c) in listOf(1.3f to som, -1.3f to luz)) {
            val g = 0.26f
            drawPath(poligono(p(eje(PORTICO_T + dt - g, u, 0f)), p(eje(PORTICO_T + dt + g, u, 0f)), p(eje(PORTICO_T + dt * 0.2f + g, u, PORTICO_ALTO)), p(eje(PORTICO_T + dt * 0.2f - g, u, PORTICO_ALTO))), c)
        }
        drawLine(som, p(eje(PORTICO_T - 0.85f, u, 4.6f)), p(eje(PORTICO_T + 0.85f, u, 4.6f)), 0.28f * CamaraFrente.k(arriba.z))
    }

    /** La manga de viento, en la punta del pórtico: caída en calma, tendida cuando sopla. */
    private fun DrawScope.manga(v: VistaFrente) {
        val o = p(eje(PORTICO_T, PORTICO_U - 0.6f, PORTICO_ALTO + 0.4f)); val a = o + Offset(0f, -13f); drawLine(hierro(v, eje(PORTICO_T, PORTICO_U, 12f), 0.4f), o, a, 1.2f)
        val w = v.m.viento; val g = Math.toRadians((84.0 - 92.0 * w).coerceIn(-6.0, 84.0)); val d = Offset(-cos(g).toFloat(), sin(g).toFloat()); val n = Offset(-d.y, d.x); val largo = 15f
        fun r(t: Float) = 3f - 1.5f * t
        for (i in 0..4) { val t0 = i / 5f; val t1 = (i + 1) / 5f; val b = a + d * (largo * t0); val e = a + d * (largo * t1)
            drawPath(poligono(b - n * r(t0), e - n * r(t1), e + n * r(t1), b + n * r(t0)), v.cara(if (i % 2 == 0) C.OXIDO else C.HUESO, CamaraFrente.dir(-0.8f, 0.4f, 0.3f), eje(PORTICO_T, PORTICO_U, 12f))) }
    }

    /** Un punto de la viga del pórtico: a [u] metros del eje, [h] metros por debajo (o por encima) de su canto de abajo. */
    fun enLaViga(u: Float, h: Float) = p(eje(PORTICO_T - 0.6f, u, PORTICO_ALTO - 0.5f + h))

    /** La viga del pórtico con su pata de este lado, el carro y el gancho con sus cadenas. */
    private fun DrawScope.portico(v: VistaFrente) {
        val a = -PORTICO_U - 0.7f; val b = PORTICO_U + 0.55f; val h0 = PORTICO_ALTO - 0.5f; val h1 = PORTICO_ALTO + 0.5f; val t = PORTICO_T - 0.5f
        fun q(u: Float, h: Float) = p(eje(t, u, h))
        pata(v, PORTICO_U)
        drawPath(poligono(q(a, h0), q(b, h0), q(b, h1), q(a, h1)), hierro(v, eje(t, 0f, h1), 0.2f)); drawLine(if (v.nieve > 0.3f) v.l.tono(v.blanca) else hierro(v, eje(t, 0f, h1), 0.8f), q(a, h1), q(b, h1), 1f)
        manga(v)
        val u = 1.2f
        drawPath(poligono(q(u - 0.7f, h0 - 0.6f), q(u + 0.7f, h0 - 0.6f), q(u + 0.7f, h0 + 0.1f), q(u - 0.7f, h0 + 0.1f)), hierro(v, eje(t, u, h0), 0f))
        drawLine(hierro(v, eje(t, u, h0)), q(u, h0 - 0.5f), q(u, 8.2f), 0.8f); drawCircle(hierro(v, eje(t, u, 9f)), 1.5f, q(u, 8.1f))
        if (v.noche > 0.2f && !v.apagado) for (e in listOf(a, b)) { mancha(q(e, h1 + 0.3f), 6f, 6f, C.PILOTO_ROJO, 0.5f * v.noche); drawCircle(lerp(C.PILOTO_ROJO, Color.White, 0.3f), 1.1f, q(e, h1 + 0.2f)) }
    }
}
