package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima

/**
 * La materia de la tierra del pueblo (`revision_1_colonos.md`, punto 2): el grano de la tierra a pinceladas, **las
 * rodadas del carro** del portón a la entrada de la milpa (rotas, con su lomo: bajan de la plaza cruzando el tercio de
 * abajo hasta la esquina de la derecha), **las pisadas** hacia el portón y la milpa,
 * **los charcos secos** cuarteados y **la zanja del agua** que baja a la milpa, con su orilla de luz. Ninguna raya de regla.
 */
internal object TierraColonos {
    private val C = ColorColonos

    /** La zanja, con los ejes del pueblo: de junto al muro del este, por el borde de la plaza, a la puerta de la milpa. */
    private val ZANJA: List<Offset> by lazy { listOf(Offset(12.0f, 8.6f), Offset(11.0f, 7.0f), Offset(10.0f, 5.6f), Offset(8.5f, 3.9f), Offset(7.7f, 3.2f)).map { SitioColonos.mundo(it.x, it.y) } }
    /** Por donde va el carro (en el mundo): del portón a la plaza y, bajando, a la entrada de la milpa. */
    private val RODADA: List<Offset> by lazy { PuebloColonos.PORTON_CAMINO.reversed() + listOf(Offset(6.6f, 1.9f), Offset(4.8f, 1.1f), Offset(3.6f, 0.5f), Offset(3.0f, 0.15f)) }

    private fun g(q: Offset) = SitioColonos.s(q.x, q.y)

    /** Un punto a lo largo de [eje] (en el mundo) a la fracción [t], y la dirección de allí. */
    private fun sobre(eje: List<Offset>, t: Float): Pair<Offset, Offset> {
        val largos = eje.zipWithNext { a, b -> (b - a).getDistance() }; var falta = t * largos.sum()
        for (i in largos.indices) {
            if (falta <= largos[i] || i == largos.lastIndex) {
                val a = eje[i]; val b = eje[i + 1]; val d = (b - a) / largos[i].coerceAtLeast(0.01f)
                return (a + d * falta.coerceAtMost(largos[i])) to d
            }
            falta -= largos[i]
        }
        return eje.last() to Offset(1f, 0f)
    }

    fun DrawScope.materia(v: VistaColonos, tierra: Color, arriba: Float) {
        val az = SitioColonos.fijo("materia")
        grano(v, tierra, arriba, az)
        charcosSecos(v, tierra, arriba, az)
        rodadas(v, tierra, arriba, az)
        pisadas(v, tierra, arriba, az)
        zanja(v, tierra, arriba)
    }

    /** El grano de la tierra: pinceladas cortas, tendidas, más claras y más oscuras; grandes cerca y chicas lejos. */
    private fun DrawScope.grano(v: VistaColonos, tierra: Color, arriba: Float, az: Azar) {
        repeat(150) {
            val w = SitioColonos.mundo(az.entre(1.5f, 14f), az.entre(1.2f, 16f)); val q = g(w); val k = SitioColonos.k(w.x, w.y)
            val rx = az.entre(0.18f, 0.55f) * k; val ry = rx * az.entre(0.12f, 0.22f); val claro = az.real() < 0.5f
            if (!SitioColonos.dentro(w.x, w.y, 0.2f)) return@repeat
            val c = v.p.por(lerp(tierra, if (claro) C.CAL else C.NEGRA, if (claro) 0.18f else 0.22f), arriba, 0.04f)
            drawOval(c.copy(alpha = az.entre(0.14f, 0.28f)), Offset(q.x - rx, q.y - ry), Size(rx * 2f, ry * 2f))
        }
    }

    /** Las rodadas del carro: dos huellas hundidas, rotas a tramos, con el lomo de tierra empujada al lado. */
    private fun DrawScope.rodadas(v: VistaColonos, tierra: Color, arriba: Float, az: Azar) {
        val hondo = v.p.por(lerp(tierra, C.NEGRA, 0.4f), -0.2f, 0.04f); val lomo = v.p.por(lerp(tierra, C.CAL, 0.25f), arriba + 0.3f, 0.04f)
        for (lado in listOf(-0.62f, 0.62f)) {
            var t = 0f
            while (t < 1f) {
                val largo = az.entre(0.035f, 0.09f); val fin = (t + largo).coerceAtMost(1f)
                if (az.real() < 0.82f) {
                    val puntos = (0..4).map { i -> val (q, d) = sobre(RODADA, t + (fin - t) * i / 4f); q + Offset(-d.y, d.x) * (lado + az.entre(-0.03f, 0.03f)) }
                    val k = SitioColonos.k(puntos[2].x, puntos[2].y)
                    val linea = PiezasColonos.linea(puntos.map { g(it) })
                    drawPath(linea, hondo.copy(alpha = 0.55f), style = Stroke((0.09f * k).coerceIn(0.5f, 6f)))
                    drawPath(PiezasColonos.linea(puntos.map { g(it) + Offset(0f, -(0.06f * k).coerceIn(0.3f, 3f)) }), lomo.copy(alpha = 0.3f), style = Stroke((0.035f * k).coerceIn(0.3f, 2.4f)))
                }
                t = fin + az.entre(0f, 0.02f)
            }
        }
    }

    /** Las pisadas: de la vereda de Ruth a la fogata y de allí al portón, y a la puerta de la milpa; hoyitos por pares. */
    private fun DrawScope.pisadas(v: VistaColonos, tierra: Color, arriba: Float, az: Azar) {
        if (v.nieve > 0.05f) return
        val c = v.p.por(lerp(tierra, C.NEGRA, 0.35f), -0.3f, 0.04f)
        val ejes = listOf(PuebloColonos.CAMINO_RUTH + PuebloColonos.PORTON_CAMINO, listOf(Offset(6.0f, 2.3f), Offset(4.6f, 1.25f), Offset(3.3f, 0.35f)))
        for (eje in ejes) {
            val cuantas = (eje.zipWithNext { a, b -> (b - a).getDistance() }.sum() / 0.38f).toInt()
            for (i in 0 until cuantas) {
                if (az.real() < 0.3f) continue
                val (q, d) = sobre(eje, (i + 0.5f) / cuantas); val lado = if (i % 2 == 0) 0.13f else -0.13f
                val w = q + Offset(-d.y, d.x) * lado; val p = g(w); val k = SitioColonos.k(w.x, w.y); val rx = (0.07f * k).coerceAtLeast(0.6f)
                drawOval(c.copy(alpha = 0.3f), Offset(p.x - rx, p.y - rx * 0.28f), Size(rx * 2f, rx * 0.56f))
            }
        }
    }

    /** Los charcos secos: la tierra fina que dejó el agua, más clara, cuarteada en losetas; con lluvia, los charcos son otros. */
    private fun DrawScope.charcosSecos(v: VistaColonos, tierra: Color, arriba: Float, az: Azar) {
        if (v.clima == Clima.LLUVIA || v.clima == Clima.TORMENTA || v.nieve > 0.2f) return
        for ((e, n, r) in listOf(Triple(4.3f, 1.3f, 0.55f), Triple(9.4f, 3.2f, 0.9f), Triple(12.4f, 5.6f, 0.8f))) {
            val k = SitioColonos.k(e, n)
            val borde = (0 until 16).map { i -> val a = i / 16f * 6.2832f; val rr = r * az.entre(0.8f, 1.15f); g(Offset(e + rr * kotlin.math.cos(a), n + rr * 0.7f * kotlin.math.sin(a))) }
            drawPath(poligono(borde), v.p.por(lerp(tierra, C.CAL, 0.3f), arriba + 0.2f, 0.04f).copy(alpha = 0.55f))
            val grieta = v.p.por(lerp(tierra, C.NEGRA, 0.4f), -0.3f, 0.04f).copy(alpha = 0.55f)
            repeat(7) {
                val a = g(Offset(e + az.entre(-0.7f, 0.7f) * r, n + az.entre(-0.5f, 0.5f) * r)); val b = a + Offset(az.entre(-0.25f, 0.25f) * k * r, az.entre(-0.06f, 0.06f) * k * r)
                drawPath(Path().apply { moveTo(a.x, a.y); lineTo((a.x + b.x) / 2f + az.entre(-1f, 1f), (a.y + b.y) / 2f); lineTo(b.x, b.y) }, grieta, style = Stroke((0.012f * k).coerceIn(0.3f, 1f)))
            }
        }
    }

    /** La zanja del agua: el hondo oscuro, la orilla de allá encendida, la de acá en sombra; con lluvia, con agua. */
    private fun DrawScope.zanja(v: VistaColonos, tierra: Color, arriba: Float) {
        val izq = ArrayList<Offset>(); val der = ArrayList<Offset>(); val medio = ArrayList<Offset>()
        for (i in 0..16) {
            val (q, d) = sobre(ZANJA, i / 16f); val nrm = Offset(-d.y, d.x) * (0.12f + 0.03f * kotlin.math.sin(i * 1.7f))
            izq += g(q + nrm); der += g(q - nrm); medio += g(q)
        }
        val k = SitioColonos.k(ZANJA[2].x, ZANJA[2].y)
        drawPath(poligono(izq + der.reversed()), v.p.por(lerp(tierra, C.NEGRA, 0.3f), -0.4f, 0.04f).copy(alpha = 0.6f))
        val agua = v.clima == Clima.LLUVIA || v.clima == Clima.TORMENTA
        if (agua) {
            // El agua turbia que corre: el cielo apagado en tramos, no una raya blanca seguida.
            val brillo = lerp(lerp(v.l.medio, tierra, 0.35f), Color.White, 0.08f)
            for (j in 0 until 16 step 3) drawPath(PiezasColonos.linea(medio.subList(j, (j + 2).coerceAtMost(16) + 1)), brillo.copy(alpha = 0.5f), style = Stroke((0.09f * k).coerceIn(0.6f, 2.2f)))
        }
        else if (v.nieve > 0.3f) drawPath(PiezasColonos.linea(medio), v.p.por(C.NIEVE_SOMBRA, -0.2f, 0.04f), style = Stroke((0.14f * k).coerceIn(0.8f, 3f)))
        val (lejos, cerca) = if (izq[8].y < der[8].y) izq to der else der to izq
        drawPath(PiezasColonos.linea(lejos), v.p.por(lerp(tierra, C.CAL, 0.3f), arriba + 0.5f, 0.04f).copy(alpha = 0.7f), style = Stroke((0.04f * k).coerceIn(0.4f, 2f)))
        drawPath(PiezasColonos.linea(cerca), v.p.por(lerp(tierra, C.NEGRA, 0.25f), -0.2f, 0.04f).copy(alpha = 0.5f), style = Stroke((0.03f * k).coerceIn(0.3f, 1.5f)))
        // La tabla para cruzarla, donde pasa la vereda del portón.
        val (q, d) = sobre(ZANJA, 0.42f); val nrm = Offset(-d.y, d.x) * 0.38f; val a = d * 0.2f
        val tabla = listOf(g(q + nrm - a), g(q + nrm + a), g(q - nrm + a), g(q - nrm - a)).map { it + Offset(0f, -0.04f * k) }
        drawPath(poligono(tabla), v.p.por(lerp(C.TABLA, C.PINO, 0.2f), arriba, 0.04f))
        drawLine(v.p.por(C.TABLA_OSC, -0.3f, 0.04f), tabla[2], tabla[3], (0.03f * k).coerceIn(0.4f, 1.4f))
    }
}
