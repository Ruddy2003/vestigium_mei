package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.humo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * Lo que el cuento pone en la llanura, lejos y en chico: **los campamentos de César** (arco `romanos`: dos recintos de
 * empalizada con las tiendas en filas y una zanja doble que los une, su humo todo el día y, de noche, sus hogueras en
 * hilera; el rojo de Roma es solo suyo), **las granjas quemadas** (arco `danos`: negras y sin techo; al bajar el arco,
 * con el techo nuevo, más claro) y el día que arden (`humo`), **las antorchas** que corren de noche por los caminos
 * (`grito`), **el roble viejo** que arde en el bosque de la otra ladera (`tormenta`), **los fuegos sembrados** de
 * Samonios en los altos y **la siega** (gavillas en filas en las parcelas).
 */
internal object LlanoGalia {
    private val C = ColorGalia
    private val ROMA = Color(0xFFA33A2A)

    /** Los dos campamentos: centro, ancho y hondo en el lienzo (del lado derecho, sin tapar el hito). */
    private val CAMPAMENTOS = listOf(Triple(Offset(270f, 140f), 36f, 7f), Triple(Offset(336f, 131f), 26f, 5f))
    /** Donde arde el roble del rayo: en la línea del bosque de la otra ladera. */
    private val ROBLE_DEL_RAYO = Offset(240f, CamaraGalia.H - 2.2f)

    fun DrawScope.senales(v: VistaGalia) {
        val m = v.m
        if (EscenaGalia.campamentos(m)) campamentos(v)
        if (EscenaGalia.siega(m)) siega(v)
        if (EscenaGalia.siembra(m)) arado(v)
        if (EscenaGalia.rayoEnElRobledal(m)) {
            resplandor(ROBLE_DEL_RAYO, 10f + 6f * v.noche, 0.85f, C.LUMBRE)
            drawPath(poligono(ROBLE_DEL_RAYO + Offset(-1.6f, 0.8f), ROBLE_DEL_RAYO + Offset(1.6f, 0.8f), ROBLE_DEL_RAYO + Offset(0.2f, -3.6f)), lerp(C.LUMBRE, Color.White, 0.35f))
        }
        if (EscenaGalia.fuegosSembrados(m) && v.lumbres > 0.05f) {
            val az = Azar(Semilla.de("galia", "samonios"))
            repeat(14) {
                val q = Offset(az.entre(150f, 398f), az.entre(CamaraGalia.H - 14f, CamaraGalia.H + 22f))
                if (q.x in 262f..338f && q.y < 114f) return@repeat
                resplandor(q, 5f, 0.7f * v.lumbres, C.LUMBRE); drawCircle(lerp(C.LUMBRE, Color.White, 0.4f), 0.6f, q)
            }
        }
        if (EscenaGalia.antorchas(m) && v.lumbres > 0.05f) {
            // Una fila de antorchas por el camino de la llanura, y otra que viene del río.
            val filas = listOf(listOf(LejosGalia.llano(60f, 260f), LejosGalia.llano(110f, 340f), LejosGalia.llano(90f, 460f), LejosGalia.llano(170f, 650f)),
                listOf(LejosGalia.llano(420f, 300f), LejosGalia.llano(360f, 420f), LejosGalia.llano(300f, 600f)))
            for (fila in filas) for (i in 0 until fila.size - 1) for (k in 0..3) {
                val q = fila[i] + (fila[i + 1] - fila[i]) * (k / 4f)
                resplandor(q, 3.5f, 0.8f * v.lumbres, C.LUMBRE); drawCircle(lerp(C.LUMBRE, Color.White, 0.5f), 0.55f, q)
            }
        }
    }

    /** Una granja según el arco `danos`: entera, quemada (negra y sin techo) o con el techo nuevo. */
    fun DrawScope.granja(v: VistaGalia, pie: Offset, k: Float, estado: EscenaGalia.Granja) {
        val lejos = 0.45f
        val izquierda = v.sol.dir.x < 0f
        val quemada = when (estado) { EscenaGalia.Granja.QUEMADA, EscenaGalia.Granja.ARDE -> true; EscenaGalia.Granja.SANA, EscenaGalia.Granja.NUEVA -> false }
        val paja = when (estado) { EscenaGalia.Granja.NUEVA -> lerp(C.PAJA, Color.White, 0.22f); EscenaGalia.Granja.SANA, EscenaGalia.Granja.QUEMADA, EscenaGalia.Granja.ARDE -> C.PAJA }
        if (quemada) drawOval(v.l.tono(lerp(C.TIERRA_OSC, C.ROCA, 0.3f), lejos).copy(alpha = 0.7f), pie + Offset(-16f * k, -2f * k), Size(40f * k, 5f * k))
        fun casa(c: Offset, ancho: Float, muro: Float, techo: Float) {
            val w = ancho * k; val hm = muro * k; val ht = techo * k
            drawRect(v.cara(if (quemada) Color(0xFF2E2622) else C.ZARZO, V3(0f, 0f, -1f), lejos), Offset(c.x - w / 2f, c.y - hm), Size(w, hm))
            if (quemada) {
                // Sin techo: dos postes negros que asoman.
                drawLine(Color(0xFF1E1A18), Offset(c.x - w * 0.3f, c.y - hm), Offset(c.x - w * 0.22f, c.y - hm - ht * 0.6f), maxOf(0.4f, 0.5f * k))
                drawLine(Color(0xFF1E1A18), Offset(c.x + w * 0.25f, c.y - hm), Offset(c.x + w * 0.2f, c.y - hm - ht * 0.45f), maxOf(0.4f, 0.5f * k))
                return
            }
            val tejado = poligono(listOf(Offset(c.x - w * 0.62f, c.y - hm + 0.3f), Offset(c.x - w * 0.18f, c.y - hm - ht), Offset(c.x + w * 0.18f, c.y - hm - ht), Offset(c.x + w * 0.62f, c.y - hm + 0.3f)))
            drawPath(tejado, Brush.horizontalGradient(listOf(v.cara(paja, V3(if (izquierda) -1f else 1f, 0.8f, -0.4f), lejos), v.cara(paja, V3(if (izquierda) 1f else -1f, 0.8f, -0.4f), lejos)), c.x - w * 0.6f, c.x + w * 0.6f))
        }
        casa(pie, 11f, 1.8f, 4.5f)
        casa(pie + Offset(9.5f * k, -0.6f * k * 0.4f), 8f, 1.5f, 3.5f)
        drawLine(v.l.tono(C.MADERA, lejos), pie + Offset(-8f * k, 1.2f), pie + Offset(14f * k, 1.2f), 0.5f)
        if (estado == EscenaGalia.Granja.ARDE) {
            resplandor(pie + Offset(2f * k, -3f * k), 9f, 0.9f, C.LUMBRE)
            drawPath(poligono(pie + Offset(-1.5f, -1f), pie + Offset(3f, -1f), pie + Offset(0.6f, -6f)), lerp(C.LUMBRE, Color.White, 0.3f))
        }
    }

    /** Los campamentos: la empalizada, las tiendas en filas (cuero y algún paño rojo), la zanja doble que los une; de noche, sus hogueras en hilera. */
    private fun DrawScope.campamentos(v: VistaGalia) {
        val lejos = 0.5f
        val empalizada = v.cara(lerp(C.MADERA, C.ROCA, 0.3f), V3(0f, 0f, -1f), lejos)
        val tierra = v.cara(lerp(C.BARRO, C.PIEDRA, 0.2f), V3(0f, 1f, -0.3f), lejos)
        val zanja = v.l.tono(lerp(C.TIERRA_OSC, C.ROCA, 0.2f), lejos)
        val (a, _, _) = CAMPAMENTOS[0]; val (b, _, _) = CAMPAMENTOS[1]
        drawLine(zanja, a + Offset(14f, -1.2f), b + Offset(-10f, 1.4f), 0.6f); drawLine(zanja, a + Offset(14f, 0.6f), b + Offset(-10f, 2.8f), 0.6f)
        for ((c, w, h) in CAMPAMENTOS) {
            val caja = poligono(c + Offset(-w / 2f, -h / 2f), c + Offset(w / 2f, -h / 2f), c + Offset(w / 2f + 2f, h / 2f), c + Offset(-w / 2f - 2f, h / 2f))
            drawPath(caja, tierra)
            // Las tiendas, en filas.
            var fila = 0; var y = c.y - h / 2f + 1.3f
            while (y < c.y + h / 2f - 0.8f) {
                var x = c.x - w / 2f + 1.5f
                while (x < c.x + w / 2f - 1.5f) {
                    val roja = ((x.toInt() / 3 + fila) % 5 == 0)
                    drawPath(poligono(Offset(x, y + 1.1f), Offset(x + 1.6f, y + 1.1f), Offset(x + 0.8f, y)), v.cara(if (roja) ROMA else lerp(C.PAJA, C.PIEDRA, 0.4f), V3(0f, 0.6f, -0.8f), lejos))
                    x += 2.4f
                }
                y += 1.6f; fila++
            }
            drawPath(caja, empalizada, style = androidx.compose.ui.graphics.drawscope.Stroke(0.6f))
            if (v.lumbres > 0.05f) for (i in 0..5) {
                val q = Offset(c.x - w / 2f + w * i / 5f, c.y + h / 2f + 0.4f)
                resplandor(q, 3.5f, 0.75f * v.lumbres, C.LUMBRE); drawCircle(lerp(C.LUMBRE, Color.White, 0.4f), 0.5f, q)
            }
        }
    }

    /** La siega: la llanura de un amarillo sucio, con las gavillas en filas en las parcelas cercanas. */
    private fun DrawScope.siega(v: VistaGalia) {
        val sucio = v.l.tono(lerp(C.PAJA, C.BARRO, 0.35f), 0.35f)
        drawRect(sucio.copy(alpha = 0.35f), Offset(200f, CamaraGalia.H + 4f), Size(ANCHO - 200f, 50f))
        val gavilla = v.cara(lerp(C.PAJA, Color.White, 0.15f), V3(0.3f, 0.6f, -0.7f), 0.3f)
        val az = Azar(Semilla.de("galia", "gavillas"))
        for (z in listOf(260f, 300f, 350f, 420f)) {
            var x = -60f + az.entre(0f, 20f)
            while (x < 600f) {
                val q = LejosGalia.llano(x, z); val k = 300f / z
                if (q.x > 236f && q.x < ANCHO) drawLine(gavilla, q, q + Offset(0f, -2.4f * k), maxOf(0.5f, 0.8f * k), StrokeCap.Round)
                x += 14f
            }
        }
    }

    /** La siembra: unas parcelas cercanas recién aradas, oscuras, con los surcos que se van hacia el fondo. */
    private fun DrawScope.arado(v: VistaGalia) {
        val tierra = v.cara(lerp(C.TIERRA_OSC, C.BARRO, 0.3f), V3(0f, 0.9f, -0.4f), 0.3f)
        val surco = v.cara(C.TIERRA_OSC, V3(0f, 0.3f, -0.9f), 0.3f)
        for ((x, z0, w) in listOf(Triple(60f, 250f, 120f), Triple(260f, 290f, 160f), Triple(-120f, 350f, 140f), Triple(420f, 430f, 200f))) {
            val z1 = z0 * 1.22f
            drawPath(poligono(LejosGalia.llano(x, z0), LejosGalia.llano(x + w, z0), LejosGalia.llano(x + w, z1), LejosGalia.llano(x, z1)), tierra)
            for (k in 1..4) { val xx = x + w * k / 5f; drawLine(surco, LejosGalia.llano(xx, z0), LejosGalia.llano(xx, z1), 0.5f) }
        }
    }

    /** La parte viva: el humo de los campamentos todo el día, el de las granjas que arden y el del roble del rayo. */
    fun DrawScope.humos(v: VistaGalia, reloj: Float) {
        val m = v.m
        if (EscenaGalia.campamentos(m)) for ((i, t) in CAMPAMENTOS.withIndex()) humo(v.l, t.first + Offset(-4f, -2f), 14f, 4f, reloj, v.viento, 0.2f, 0.5f, semilla = 51 + i, bocanadas = 6, fuerza = 0.7f)
        if (EscenaGalia.rayoEnElRobledal(m)) humo(v.l, ROBLE_DEL_RAYO, 26f, 6f, reloj, v.viento, 0.55f, 0.45f, semilla = 61, bocanadas = 8, fuerza = 0.9f)
        for ((i, g) in LejosGalia.GRANJAS.withIndex()) if (EscenaGalia.granja(m, i) == EscenaGalia.Granja.ARDE) {
            val q = LejosGalia.llano(g.first, g.second)
            humo(v.l, q + Offset(0f, -3f), 34f, 7f, reloj, v.viento, 0.7f, 0.4f, semilla = 71 + i, bocanadas = 9, fuerza = 1f)
        }
    }
}
