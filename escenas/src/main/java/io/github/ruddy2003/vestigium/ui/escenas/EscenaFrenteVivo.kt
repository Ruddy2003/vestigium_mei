package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.p
import io.github.ruddy2003.vestigium.ui.escenas.EscenaFrente.Senal
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.destellos
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.humo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.llama
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.tiempoVivo
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** Lo que se mueve en el puerto, sin capas: el humo de la mina, la luz del radar, el soplete, el agua, los fuegos y el tiempo. */
internal object VivoFrente {
    private val C = ColorFrente

    /** Hasta dónde llega el cielo limpio, entre el pórtico y el mástil: lo de allá no puede pasar por delante de ellos. */
    private const val CIELO_X0 = 226f
    private const val CIELO_X1 = 362f

    fun DrawScope.todo(v: VistaFrente, reloj: Float) {
        haz(v, reloj); humos(v, reloj); reflectores(v, reloj)
        // El agua de la dársena: por delante del remolcador y por detrás, sin tocarlo.
        destellos(v.l, Rect(206f, 181f, 356f, 191f), reloj, Semilla.de("frente", "agua"), 14); destellos(v.l, Rect(288f, 151f, 322f, 176f), reloj, Semilla.de("frente", "agua", 2), 9)
        if (EscenaFrente.cortando(v.m)) soplete(v, reloj)
        fuegos(v, reloj)
        tiempoVivo(v.l, v.clima, reloj, CamaraFrente.H, v.m.semilla("tiempo"))
        if (v.mojado > 0.8f) ondas(v, reloj)
    }

    /** La luz de la estación, que da una vuelta por minuto sobre la sierra; mientras él está arriba, en la Cresta, parpadea. */
    private fun DrawScope.haz(v: VistaFrente, reloj: Float) {
        if (!v.estacionEncendida || v.noche < 0.15f) return
        val o = LejosFrente.PUNTA; val parpadea = v.m.estado == "cresta"
        val k = v.noche * (if (parpadea) (if (sin(reloj * 5.1f) + sin(reloj * 1.7f) > 0.1f) 1f else 0.08f) else 1f)
        val g = reloj * 2f * PI.toFloat() / 60f + 0.55f; val lado = cos(g); val lejos = 104f * lado; val ancho = 3f + 7f * abs(lado)
        clipRect(CIELO_X0, 0f, CIELO_X1, CamaraFrente.H) {
            val fin = Offset(o.x + lejos, o.y - 11f * abs(lado)); val fuerza = (0.2f + 0.3f * (1f - abs(lado))) * k
            if (abs(lado) > 0.12f) drawPath(poligono(o, fin + Offset(0f, -ancho), fin + Offset(0f, ancho)), Brush.horizontalGradient(listOf(C.AMBAR.copy(alpha = fuerza), C.AMBAR.copy(alpha = 0f)).let { if (lado > 0f) it else it.reversed() }, minOf(o.x, fin.x), maxOf(o.x, fin.x)))
            // Cuando mira hacia aquí, deslumbra un momento.
            val deFrente = (-sin(g)).coerceIn(0f, 1f).let { it * it * it * it }
            mancha(o, 7f + 13f * deFrente, 7f + 13f * deFrente, C.AMBAR, (0.45f + 0.4f * deFrente) * k); drawCircle(lerp(C.AMBAR, Color.White, 0.55f), 1.2f + 1.1f * deFrente, o, alpha = k)
        }
    }

    /** El humo: el de las dos chimeneas de la mina, «día y noche», naranja por abajo cuando oscurece; y los del calendario. */
    private fun DrawScope.humos(v: VistaFrente, reloj: Float) {
        val aire = -0.35f - 0.75f * v.m.viento
        clipRect(CIELO_X0, 0f, CIELO_X1, 130f) {
            if (!v.apagado) for ((i, q) in LejosFrente.CHIMENEAS.withIndex()) {
                humo(v.l, q, 46f - 8f * i, 11f, reloj, aire, 0.42f, 0.34f, 3 + i, 7, 0.8f)
                if (v.noche > 0.3f) mancha(q + Offset(-1f, -4f), 7f, 6f, C.OXIDO, 0.55f * v.noche)
            }
            if (Senal.HUMO_EN_LA_MINA in v.senales) humo(v.l, Offset(338f, 88f), 84f, 34f, reloj, aire * 0.6f, 0.95f, 0.12f, 6, 13, 1.35f)
            if (Senal.HUMO_EN_LA_CRESTA in v.senales) humo(v.l, Offset(285f, 80f), 72f, 22f, reloj, aire * 0.6f, 0.92f, 0.22f, 7, 12, 1.3f)
        }
        if (Senal.INCENDIO in v.senales) {
            val q = PuebloFrente.RELOJERIA; clipRect(CIELO_X0, 0f, CIELO_X1, 140f) { humo(v.l, q + Offset(0f, -8f), 108f, 38f, reloj, aire * 0.5f, 1f, 0.05f, 9, 14, 1.4f) }
            resplandor(q + Offset(0f, 2f), 46f, 0.35f + 0.6f * v.noche); for ((i, d) in listOf(Offset(-6f, 4f), Offset(1f, 7f), Offset(7f, 2f), Offset(0f, 20f)).withIndex()) llama(q + d, 13f + 3f * (i % 2), reloj, i)
        }
    }

    /** La noche del toque de queda, dos reflectores barren el cielo desde la Prefectura y desde el muelle. */
    private fun DrawScope.reflectores(v: VistaFrente, reloj: Float) {
        if (Senal.REFLECTORES !in v.senales || v.noche < 0.3f) return
        clipRect(CIELO_X0, 0f, CIELO_X1, 118f) {
            for ((i, o) in listOf(Offset(333f, 78f), Offset(240f, 112f)).withIndex()) {
                val g = (if (i == 0) -112f else -66f) + 24f * sin(reloj * 0.21f + 2.1f * i); val a = Math.toRadians(g.toDouble()); val d = Offset(cos(a).toFloat(), sin(a).toFloat()); val n = Offset(-d.y, d.x); val fin = o + d * 130f
                drawPath(poligono(o - n * 1.2f, fin - n * 11f, fin + n * 11f, o + n * 1.2f), Brush.linearGradient(listOf(VistaFrente.REFLECTOR.color.copy(alpha = 0.42f * v.noche), Color.Transparent), o, fin)); mancha(o, 6f, 6f, VistaFrente.REFLECTOR.color, 0.8f * v.noche)
            }
        }
    }

    /** El soplete en la grada: el punto blanco azulado, las chispas que caen y un hilo de humo. Corta un rato, para, y vuelve. */
    private fun DrawScope.soplete(v: VistaFrente, reloj: Float) {
        val en = CascoFrente.corte(v.casco); val o = p(en); val k = CamaraFrente.k(en.z) / 12f; val fase = reloj % 9f
        humo(v.l, o, 26f * k, 9f * k, reloj, -0.4f, 0.3f, 0.1f, 5, 4, 0.7f)
        if (fase > 6.4f) return
        val late = 0.75f + 0.25f * sin(reloj * 31f) * sin(reloj * 17f); val frio = Color(0xFFD8FFF6)
        mancha(o, 8f * k * late, 8f * k * late, frio, 0.7f); drawCircle(Color.White, 1.7f * k * late, o)
        for (i in 0 until 12) {
            val t = (reloj * (1.1f + 0.13f * (i % 4)) + i * 0.173f) % 1f; val vx = (sin(i * 2.4f) * 11f - 2f) * k; val q = o + Offset(vx * t, (-5f * t + 27f * t * t) * k); val d = Offset(vx * 0.07f, (-0.35f + 3.6f * t) * k)
            drawLine(lerp(C.VENTANA, C.OXIDO, t).copy(alpha = 1f - 0.7f * t), q, q + d, 0.9f * k, StrokeCap.Round)
        }
    }

    /** Las hogueras de la Noche Larga: el bidón de aquí y los dos fuegos del barrio. */
    private fun DrawScope.fuegos(v: VistaFrente, reloj: Float) {
        if (Senal.HOGUERAS !in v.senales) return
        for ((i, q) in DiasFrente.FUEGOS_LEJOS.withIndex()) { resplandor(q + Offset(0f, -6f), 24f, 0.3f + 0.6f * v.noche); llama(q + Offset(0f, -3f), 10f, reloj, 4 + i) }
        val q = DiasFrente.FUEGO; humo(v.l, q + Offset(0f, -22f), 46f, 12f, reloj, -0.4f, 0.35f, 0f, 2, 5, 0.6f)
        resplandor(q + Offset(0f, -10f), 62f, 0.3f + 0.6f * v.noche); for ((i, d) in listOf(-6f, 6f, 0f).withIndex()) llama(q + Offset(d, 1f), if (d == 0f) 27f else 18f, reloj, i)
    }

    /** Las gotas en el suelo: aros que se abren y se borran, en el charco y en las losas. */
    private fun DrawScope.ondas(v: VistaFrente, reloj: Float) {
        val az = Azar(Semilla.de("frente", "ondas")); val c = lerp(v.l.bajo, Color.White, 0.4f)
        repeat(16) {
            val x = if (it < 6) az.entre(160f, 226f) else az.entre(60f, 236f); val y = if (it < 6) az.entre(221f, 230f) else az.entre(196f, 272f); val t = (reloj * 1.4f + az.entre(0f, 1f)) % 1f; val r = (1.5f + 6f * t) * (y - 128f) / 110f
            drawOval(c.copy(alpha = 0.55f * (1f - t)), Offset(x - r, y - r * 0.3f), Size(2f * r, 0.6f * r), style = Stroke(0.8f))
        }
    }
}
