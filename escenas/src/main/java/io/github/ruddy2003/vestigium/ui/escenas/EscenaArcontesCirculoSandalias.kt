package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CosasCirculo.vasija
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.ARRIBA
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Azar
import kotlin.math.cos
import kotlin.math.sin

/**
 * Las sandalias junto a la puerta: un par por cada uno de dentro, en fila al pie de la pared, cada par a su manera (uno bien
 * puesto, otro con una vuelta, otro separado); los dos últimos en llegar las dejaron sueltas delante de la puerta, donde
 * cae la franja de la hora azul **[Diseño propio]** (que se rompe en ellas). Con lluvia, con barro. Y las lamparillas de
 * camino, apagadas, y la noche del sello el cuenco de la entrada.
 */
internal object SandaliasCirculo {
    /** Lo que alza una sandalia del suelo (la suela y la tira), para la franja que cae encima. */
    const val ALTO = 0.025f

    /** Una suela: dónde, hacia dónde mira (radianes, en el suelo), su cuero, si está volteada y si es de las sueltas. */
    class Suela(val c: V3, val giro: Float, val cuero: Color, val volteada: Boolean, val suelta: Boolean)

    private val CUEROS = listOf(ColorCirculo.CUERO, Color(0xFF9A7048), Color(0xFF5E4030), Color(0xFFB08A5A), ColorCirculo.CUERO, Color(0xFF6E4A2E), Color(0xFFA27A50), Color(0xFF4E3A2C))

    /** Dónde quedaron, delante de la puerta, las suelas de los dos últimos pares: (x, z, giro). */
    private val SUELTAS = listOf(
        Triple(0.84f, 1.72f, 0.4f), Triple(0.97f, 1.84f, 2.7f),
        Triple(0.53f, 2.27f, -0.6f), Triple(0.42f, 2.16f, 1.1f),
    )

    fun suelas(m: Momento): List<Suela> = buildList {
        val n = CirculoArcontes.sandalias(m)
        val az = Azar(7700L)
        val barro = CirculoArcontes.mantosMojados(m)
        for (i in (0 until n).reversed()) {
            val z = 0.62f + 0.125f * i + az.entre(-0.02f, 0.02f)
            val x = 0.18f + az.entre(0f, 0.1f) + (if (i % 3 == 2) 0.08f else 0f)
            val giro = az.entre(-0.5f, 0.5f) + (if (i == 4) 1.2f else 0f)
            val cuero = if (barro) lerp(CUEROS[i], Color(0xFF3A2A20), 0.35f) else CUEROS[i]
            // Los dos últimos pares (los de más cerca de la puerta), sueltos delante de ella.
            val suelto = i >= n - 2
            for ((j, lado) in listOf(-1f, 1f).withIndex()) {
                val separa = if (i == 6) 0.11f else 0.055f
                val c = V3(x + az.entre(-0.02f, 0.02f), 0.004f, z + lado * separa)
                val g = giro + az.entre(-0.15f, 0.15f) + (if (i == 2 && lado > 0f) 2.6f else 0f)
                if (!suelto) { add(Suela(c, g, cuero, volteada = i == 5 && lado > 0f, suelta = false)); continue }
                val (sx, sz, sg) = SUELTAS[(n - 1 - i) * 2 + j]
                add(Suela(V3(sx, 0.004f, sz), sg, cuero, volteada = false, suelta = true))
            }
        }
    }

    /** El contorno de una suela en el suelo (a la altura [y]). */
    fun contorno(s: Suela, y: Float = s.c.y): List<V3> {
        val largo = 0.125f; val ancho = 0.045f
        val a = V3(cos(s.giro), 0f, sin(s.giro)); val b = V3(-sin(s.giro), 0f, cos(s.giro))
        return (0 until 10).map { i ->
            val t = i / 10f * 6.2832f
            val ensancha = if (cos(t) > 0f) 1f else 0.82f
            s.c.copy(y = y) + a * (largo * cos(t)) + b * (ancho * sin(t) * ensancha)
        }
    }

    fun forma(s: Suela): Path = TrazoArcontes.suave(contorno(s).map { CamCirculo.p(it) }, cerrar = true, tension = 0.5f)

    /**
     * Lo que las sueltas tapan de una luz que va hacia [d]: la suela y lo que tumba su canto (la suela corrida por la luz lo
     * que alza), en tres pasos.
     */
    fun sombras(m: Momento, d: V3, en: Path) {
        for (s in suelas(m)) if (s.suelta) for (paso in listOf(0f, 0.5f, 1f)) {
            val corre = d * (-ALTO / d.y * paso)
            en.addPath(poligono(contorno(s).map { CamCirculo.p(it + V3(corre.x, 0f, corre.z)) }))
        }
    }

    fun DrawScope.sandalias(v: VistaCirculo) {
        for (s in suelas(v.m)) suela(v, s)
        for (k in 0 until CirculoArcontes.lamparillasDeCamino(v.m)) lamparita(v, V3(0.2f + 0.09f * (k % 2), 0f, 1.56f + 0.07f * k))
        if (CirculoArcontes.cuencoDeLaEntrada(v.m)) {
            vasija(v, RuedoCirculo.CUENCO_DE_LA_ENTRADA, listOf(0f to 0.1f, 0.05f to 0.17f, 0.08f to 0.19f), lerp(ColorCirculo.BARRO_COCIDO, ColorCirculo.CAL, 0.2f), boca = lerp(Color(0xFF2E3A4E), v.colorFuera, 0.3f))
        }
    }

    /** Una suela de sandalia con su tira, tendida en el suelo (o volteada, la suela arriba). */
    private fun DrawScope.suela(v: VistaCirculo, s: Suela) {
        val c = s.c; val cuero = s.cuero
        val forma = forma(s)
        drawPath(forma, v.c(c, if (s.volteada) lerp(cuero, ColorCirculo.CAL, 0.12f) else lerp(cuero, ColorCirculo.HOLLIN, 0.15f), ARRIBA))
        drawPath(forma, v.c(c, lerp(cuero, ColorCirculo.CAL, 0.3f), ARRIBA).copy(alpha = 0.6f), style = Stroke(0.5f))
        if (s.volteada) return
        // La tira: del dedo a los lados del talón (en «Y», no en cruz).
        val largo = 0.125f; val ancho = 0.045f
        val a = V3(cos(s.giro), 0f, sin(s.giro)); val b = V3(-sin(s.giro), 0f, cos(s.giro))
        val dedo = CamCirculo.p(c + a * (largo * 0.55f)); val iz = CamCirculo.p(c + b * (ancho * 0.9f) - a * (largo * 0.1f)); val de = CamCirculo.p(c - b * (ancho * 0.9f) - a * (largo * 0.1f))
        val tira = v.c(c + V3(0f, 0.02f, 0f), lerp(cuero, ColorCirculo.CAL, 0.2f), V3(0.3f, 0.6f, 0.7f))
        drawLine(tira, dedo, iz, 0.6f, StrokeCap.Round); drawLine(tira, dedo, de, 0.6f, StrokeCap.Round)
    }

    /** Una lamparita de camino, de barro, apagada. */
    private fun DrawScope.lamparita(v: VistaCirculo, w: V3) {
        val k = CamCirculo.k(w); val p = CamCirculo.p(w + V3(0f, 0.02f, 0f))
        drawOval(v.c(w + V3(0f, 0.03f, 0f), ColorCirculo.BARRO_COCIDO, V3(0.5f, 0.6f, 0.6f)), p - Offset(0.05f * k, 0.022f * k), Size(0.1f * k, 0.035f * k))
        drawLine(v.c(w, ColorCirculo.BARRO_COCIDO, ARRIBA), p + Offset(0.04f * k, -0.005f * k), p + Offset(0.07f * k, -0.012f * k), 0.035f * k, StrokeCap.Round)
        drawCircle(ColorCirculo.HOLLIN, 0.4f, p + Offset(0.07f * k, -0.013f * k))
    }
}
