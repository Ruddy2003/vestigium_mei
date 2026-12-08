package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.curva
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.cos
import kotlin.math.sin

/**
 * Las cosas que dejan los días del cuento y los arcos, sin personas: **los carros** de los mercaderes con sus ánforas
 * atadas con paja (arco `comercio`), parados en el arranque del camino, sin bueyes ni gente, y el carro con los sacos de
 * grano de la siembra; **el manto blanco** del día del muérdago al pie del roble, con el manojo de muérdago y la hoz
 * pequeña y dorada (y, en 2030, el manto lejos, al pie de otro roble); y **las huellas** de los lobos en la nieve del claro.
 */
internal object CosasGalia {
    private val C = ColorGalia
    private val ANFORA = Color(0xFFA8643C)
    private val LINO = Color(0xFFE6E0CE)
    private val ORO = Color(0xFFD6AE4E)

    /** Qué lleva un carro. */
    private enum class Carga { ANFORAS, SACOS }

    // ---------------------------------------------------------------- Los carros

    /** Los carros del prado: los de los mercaderes (uno o dos, por `comercio`) y, los días de la siembra, el del grano. */
    fun DrawScope.carros(v: VistaGalia) {
        val n = EscenaGalia.carros(v.m)
        if (n >= 2) carro(v, Offset(214f, 161f), 9f, Carga.ANFORAS, 1f)
        if (n >= 1) carro(v, Offset(236f, 167f), 10f, Carga.ANFORAS, -1f)
        if (EscenaGalia.siembra(v.m)) carro(v, Offset(174f, 168f), 10f, Carga.SACOS, 1f)
    }

    /**
     * Un carro de dos ruedas, parado y de tres cuartos: la caja de tablas (su cara de delante y la de arriba), la rueda de
     * este lado con sus radios, la del otro asomando más oscura, las varas apoyadas en el suelo, y la carga. [pie]: el suelo
     * bajo el eje; [k]: puntos por metro; [mira]: hacia dónde van las varas (1, a la derecha).
     */
    private fun DrawScope.carro(v: VistaGalia, pie: Offset, k: Float, carga: Carga, mira: Float) {
        val madera = lerp(C.MADERA, C.PIEDRA, 0.2f)
        val sombraSuelo = v.caraEnSombra(lerp(LejosGalia.pastoDe(v), C.TIERRA_OSC, 0.5f), V3(0f, 1f, 0f), 0.12f)
        val fondo = Offset(0.45f * k * mira, -0.3f * k)                         // el ancho de la caja, hacia atrás
        fun q(x: Float, y: Float) = Offset(pie.x + x * k * mira, pie.y - y * k)
        drawOval(sombraSuelo, Rect(q(-1.3f, 0f).x.coerceAtMost(q(1.4f, 0f).x) - 1f, pie.y - 0.25f * k, q(-1.3f, 0f).x.coerceAtLeast(q(1.4f, 0f).x) + 1f, pie.y + 0.15f * k))
        // La rueda del otro lado.
        val eje = q(0f, 0.55f)
        drawOval(v.cara(lerp(madera, Color(0xFF221C18), 0.45f), V3(0f, 0f, -1f), 0.12f), Rect(eje + fondo + Offset(-0.5f * k, -0.55f * k), eje + fondo + Offset(0.5f * k, 0.55f * k)), style = Stroke(0.16f * k))
        // Las varas, al suelo por delante.
        val vara = v.cara(madera, V3(0f, 0.6f, -0.8f), 0.12f)
        drawLine(vara, q(1.05f, 0.62f), q(2.3f, 0.02f), 0.12f * k, StrokeCap.Round)
        drawLine(lerp(vara, Color(0xFF221C18), 0.3f), q(1.05f, 0.62f) + fondo, q(2.3f, 0.02f) + fondo * 0.8f, 0.12f * k, StrokeCap.Round)
        // La caja: la cara de arriba (lo que se ve de dentro, con la carga) y la de delante.
        val a = q(-1.1f, 1.1f); val b = q(1.05f, 1.1f)
        val dentro = poligono(a, b, b + fondo, a + fondo)
        drawPath(dentro, v.caraEnSombra(madera, V3(0f, 1f, 0f), 0.12f))
        cargar(v, carga, a, b, fondo, k)
        val frente = poligono(q(-1.1f, 0.62f), q(1.05f, 0.62f), b, a)
        drawPath(frente, v.cara(madera, V3(0f, 0.1f, -1f), 0.12f))
        drawLine(v.cara(madera, V3(0f, 1f, -0.2f), 0.12f), a, b, 0.1f * k)
        for (x in listOf(-0.4f, 0.3f)) drawLine(lerp(v.cara(madera, V3(0f, 0.1f, -1f), 0.12f), Color(0xFF221C18), 0.3f), q(x, 0.64f), q(x, 1.08f), 0.06f * k)
        // La rueda de este lado: la llanta, los radios y el cubo.
        val rueda = v.cara(lerp(madera, C.ROCA, 0.15f), V3(0f, 0f, -1f), 0.12f)
        val r = Rect(eje + Offset(-0.5f * k, -0.55f * k), eje + Offset(0.5f * k, 0.55f * k))
        for (i in 0 until 4) { val ang = 0.39f + i * 0.785f; drawLine(rueda, eje + Offset(cos(ang) * 0.48f * k, sin(ang) * 0.53f * k), eje - Offset(cos(ang) * 0.48f * k, sin(ang) * 0.53f * k), 0.07f * k) }
        drawOval(rueda, r.topLeft, r.size, style = Stroke(0.15f * k))
        drawCircle(lerp(rueda, Color(0xFF221C18), 0.4f), 0.11f * k, eje)
    }

    /** La carga: las ánforas acostadas y atadas con paja, o los sacos de grano. */
    private fun DrawScope.cargar(v: VistaGalia, carga: Carga, a: Offset, b: Offset, fondo: Offset, k: Float) {
        val izq = v.sol.dir.x < 0f
        when (carga) {
            Carga.ANFORAS -> {
                val barro = v.cara(ANFORA, V3(if (izq) -0.4f else 0.4f, 0.8f, -0.4f), 0.12f)
                val sombra = v.cara(ANFORA, V3(if (izq) 0.6f else -0.6f, -0.4f, -0.6f), 0.12f)
                for (i in 0 until 4) {
                    val c = a + (b - a) * ((i + 0.6f) / 4.4f) + fondo * 0.4f + Offset(0f, -0.18f * k)
                    // De lado y algo inclinada: el cuerpo, el cuello y el pie en punta.
                    val cuerpo = Path().apply { addOval(Rect(c.x - 0.22f * k, c.y - 0.38f * k, c.x + 0.22f * k, c.y + 0.3f * k)) }
                    drawPath(cuerpo, Brush.horizontalGradient(listOf(if (izq) barro else sombra, if (izq) sombra else barro), c.x - 0.22f * k, c.x + 0.22f * k))
                    drawLine(sombra, c + Offset(0f, -0.36f * k), c + Offset(0.02f * k, -0.58f * k), 0.1f * k, StrokeCap.Round)
                }
                val paja = v.cara(C.PAJA, V3(0f, 0.8f, -0.6f), 0.12f)
                drawLine(paja, a + Offset(0f, -0.18f * k) + fondo * 0.2f, b + Offset(0f, -0.18f * k) + fondo * 0.2f, 0.12f * k)
                drawLine(paja, a + Offset(0f, -0.05f * k), b + Offset(0f, -0.05f * k), 0.18f * k)
            }
            Carga.SACOS -> {
                val lino = v.cara(LINO, V3(0f, 0.8f, -0.6f), 0.12f); val pliegue = v.cara(LINO, V3(0f, -0.3f, -0.9f), 0.12f)
                for (i in 0 until 3) {
                    val c = a + (b - a) * ((i + 0.6f) / 3.4f) + fondo * 0.5f + Offset(0f, -0.2f * k)
                    drawOval(lino, Offset(c.x - 0.34f * k, c.y - 0.3f * k), Size(0.68f * k, 0.5f * k))
                    drawLine(pliegue, c + Offset(-0.2f * k, 0.12f * k), c + Offset(0.22f * k, 0.14f * k), 0.06f * k)
                }
            }
        }
    }

    // ---------------------------------------------------------------- El muérdago

    /**
     * El día del muérdago, al pie del roble: el manto blanco extendido (con sus pliegues), encima el manojo de muérdago
     * (hojas verde amarillo y bayas blancas) y la hoz pequeña y dorada. Sin nadie.
     */
    fun DrawScope.manto(v: VistaGalia) {
        if (EscenaGalia.Senal.MANTO_Y_HOZ !in EscenaGalia.senales(v.m)) return
        val c = EscenaGalia.MANTO
        // El manto tendido en el suelo: blando, de borde ondulado, sin canto; dos pliegues en sombra y la orla.
        val borde = listOf(Offset(-24f, -3f), Offset(-10f, -5.5f), Offset(6f, -4.5f), Offset(21f, -5f), Offset(25.5f, 1f), Offset(22f, 6f), Offset(6f, 7.5f), Offset(-8f, 6.5f), Offset(-25f, 7f), Offset(-27.5f, 2f)).map { c + it }
        val forma = curva(borde + borde.first())
        val arriba = v.cara(LINO, V3(0f, 1f, -0.2f)); val pliegue = v.cara(LINO, V3(0.3f, 0.2f, -0.9f))
        // La sombra de contacto, que lo despega del suelo (y de la nieve).
        drawOval(lerp(v.caraEnSombra(C.TIERRA_OSC, V3(0f, 1f, -0.2f)), Color(0xFF1C1814), 0.3f).copy(alpha = 0.6f), c + Offset(-27f, 2.5f), Size(54f, 7.5f))
        drawPath(forma, arriba)
        clipPath(forma) {
            drawPath(poligono(c + Offset(-14f, -6f), c + Offset(-9f, -6f), c + Offset(-11f, 8f), c + Offset(-18f, 8f)), pliegue.copy(alpha = 0.7f))
            drawPath(poligono(c + Offset(9f, -6f), c + Offset(13f, -6f), c + Offset(16f, 8f), c + Offset(10f, 8f)), pliegue.copy(alpha = 0.5f))
            // La orla tejida, roja de rubia, cerca del borde de delante [Diseño propio].
            drawPath(curva(listOf(Offset(-27f, 4.4f), Offset(-8f, 4.2f), Offset(6f, 5.4f), Offset(24f, 3.4f)).map { c + it }), v.cara(Color(0xFF9A3A2A), V3(0f, 0.9f, -0.4f)), style = Stroke(1.3f))
        }
        // El manojo de muérdago: ramitas en horquilla con sus hojas en pares y las bayas.
        val az = Azar(Semilla.de("galia", "manojo"))
        val hoja = v.cara(C.MUERDAGO, V3(-0.2f, 0.9f, -0.3f)); val hojaSombra = v.cara(C.MUERDAGO, V3(0.4f, -0.2f, -0.8f))
        val centro = c + Offset(-6f, -0.5f)
        drawOval(hojaSombra.copy(alpha = 0.8f), centro + Offset(-8f, -2.5f), Size(15f, 5f))
        repeat(14) {
            val a = az.entre(-3f, -0.15f); val largo = az.entre(4f, 7.5f)
            val punta = centro + Offset(cos(a) * largo * 1.4f, sin(a) * largo * 0.6f)
            drawLine(lerp(hojaSombra, C.MADERA, 0.3f), centro, punta, 0.6f)
            drawOval(if (it % 3 == 0) hojaSombra else hoja, Offset(punta.x - 2.2f, punta.y - 1f), Size(4.4f, 2f))
        }
        repeat(8) { drawCircle(lerp(LINO, Color.White, 0.5f), 0.8f, centro + Offset(az.entre(-6f, 5f), az.entre(-3f, 0.5f))) }
        // La hoz pequeña y dorada: la hoja en media luna y el mango corto.
        val hoz = c + Offset(12f, 1f)
        val fuera = (0..10).map { i -> val a = 3.4f + 2.6f * i / 10f; hoz + Offset(cos(a) * 6f, sin(a) * 3.1f) }
        val dentro = (10 downTo 0).map { i -> val a = 3.6f + 2.2f * i / 10f; hoz + Offset(cos(a) * 4.4f + 0.6f, sin(a) * 2.1f + 0.3f) }
        drawPath(poligono(fuera + dentro), Brush.horizontalGradient(listOf(v.cara(ORO, V3(-0.4f, 0.9f, -0.2f)), lerp(v.cara(ORO, V3(0f, 1f, 0f)), Color.White, 0.3f), v.cara(ORO, V3(0.6f, 0.2f, -0.6f))), hoz.x - 5f, hoz.x + 5f))
        drawLine(v.cara(C.MADERA, V3(0f, 0.8f, -0.6f)), fuera.last(), fuera.last() + Offset(4.6f, 1.8f), 1.4f, StrokeCap.Round)
    }

    /** El muérdago de 2030 se corta lejos: el manto blanco, chico, al pie de otro roble, en el borde del prado. */
    fun DrawScope.mantoLejos(v: VistaGalia) {
        val c = Offset(172f, 173f)
        drawPath(poligono(c + Offset(-4f, -0.8f), c + Offset(3.5f, -1f), c + Offset(4.2f, 1f), c + Offset(-4.4f, 1.1f)), v.cara(LINO, V3(0f, 1f, -0.3f), 0.15f))
        drawLine(v.cara(LINO, V3(0f, -0.2f, -1f), 0.15f), c + Offset(-4.4f, 1.1f), c + Offset(4.2f, 1f), 0.6f)
    }

    // ---------------------------------------------------------------- Lo del suelo del claro

    /** Las huellas de los lobos (el 20 ene 2028): dos rastros que salen del bosque por la nieve del claro, hacia el roble. */
    fun DrawScope.enElSuelo(v: VistaGalia) {
        if (EscenaGalia.Senal.HUELLAS !in EscenaGalia.senales(v.m) || v.nieve < 0.02f) return
        val hueco = v.caraEnSombra(lerp(C.NIEVE, C.SOMBRA, 0.4f), V3(0f, 1f, -0.2f))
        for ((desde, hasta, lado) in listOf(Triple(Offset(132f, 203f), Offset(92f, 284f), 1f), Triple(Offset(176f, 204f), Offset(150f, 284f), -1f))) {
            for (i in 0..13) {
                val s = i / 13f
                val q = desde + (hasta - desde) * s + Offset(lado * 6f * sin(s * 3.1f), 0f)
                val k = 0.5f + 1.5f * s                                          // más grandes cerca
                val par = if (i % 2 == 0) 1f else -1f
                drawOval(hueco, Offset(q.x + par * 1.6f * k - 0.9f * k, q.y - 0.4f * k), Size(1.8f * k, 0.8f * k))
            }
        }
    }
}
