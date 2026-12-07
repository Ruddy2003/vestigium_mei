package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.LuzArcontes.columna
import io.github.ruddy2003.vestigium.ui.escenas.LuzArcontes.punto
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.cerrado
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.suave
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.llama
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.vidas.Azar
import kotlin.math.sin

/**
 * Magdala: casas de piedra negra y de adobe en tres cuartos y en fuga (cada una con su cara de luz y su cara de sombra),
 * azoteas con ropa y redes, una escalera de fuera, higueras, el humo de las cocinas y la torre: un cubo ancho de sillares
 * negros junto al agua, algo más alto que las casas, con las hiladas de arriba más claras, sin luz arriba (no es faro ni atalaya); de noche, una
 * silueta con una lámpara en su puerta, abajo. Las lámparas se encienden una a una ([EscenaArcontes.lamparas]).
 */
internal object PuebloArcontes {
    /** Una casa: el pie de la esquina de delante a la izquierda, el ancho de la cara de delante, el alto, el fondo de la cara del lado. */
    class Casa(val x: Float, val y: Float, val ancho: Float, val alto: Float, val fondo: Float, val piedra: Boolean, val cosa: Int)

    private const val SUBE = 0.36f                                                // la fuga de las caras del lado, hacia el nordeste
    private const val ALZA = 1.7f                                                 // el alto de las casas, a escala de pintor (se leen a tamaño de teléfono)

    /** De atrás adelante. [Casa.cosa]: 0 nada, 1 ropa tendida, 2 redes, 3 higuera, 4 escalera de fuera. */
    val CASAS = listOf(
        Casa(164f, 120.6f, 9f, 4.6f, 5f, true, 0), Casa(176f, 119.9f, 8f, 4.2f, 5f, false, 1), Casa(188f, 119.6f, 10f, 5f, 6f, true, 2),
        Casa(202f, 119.3f, 8f, 4.2f, 5f, false, 0), Casa(213f, 119.7f, 9f, 4.6f, 5f, true, 3), Casa(225f, 120.2f, 7f, 4f, 4f, false, 0),
        Casa(158f, 125.2f, 12f, 6f, 6f, false, 3), Casa(173f, 124.3f, 11f, 6.6f, 6f, true, 1), Casa(188f, 123.8f, 10f, 5.6f, 6f, false, 4),
        Casa(201f, 124.1f, 12f, 6.2f, 7f, true, 2), Casa(216f, 125.1f, 9f, 5.6f, 5f, false, 1),
        Casa(163f, 131.2f, 13f, 7.6f, 7f, true, 4), Casa(179f, 130.3f, 12f, 7.2f, 7f, false, 2), Casa(194f, 129.8f, 12f, 7f, 6f, true, 1),
        Casa(208f, 130.8f, 10f, 6.6f, 5f, true, 0),
    )

    /** La torre: pie de su esquina de delante, ancho, alto y fondo (más ancha y más alta que cualquier casa). */
    val TORRE = Casa(226.5f, 132f, 15f, 21f, 8f, true, 0)

    /** Las lámparas, en el orden en que se encienden: la primera, la de la puerta de la torre. */
    val LAMPARAS = listOf(
        Offset(231.6f, 130.4f), Offset(172f, 128.6f), Offset(186f, 127.6f), Offset(200f, 127.4f), Offset(213.5f, 128.6f), Offset(164f, 122.8f),
        Offset(180.5f, 122.2f), Offset(195f, 121.8f), Offset(207f, 121.9f), Offset(169f, 118.6f), Offset(194f, 117.6f), Offset(219f, 118.6f),
    )

    /** Las puertas que llevan lucecitas en Janucá. */
    private val PUERTAS = listOf(Offset(167f, 130.6f), Offset(183f, 129.7f), Offset(198f, 129.2f), Offset(211f, 130.2f), Offset(161f, 124.8f), Offset(205f, 123.7f), Offset(177f, 123.8f))

    private fun esquinas(c: Casa): List<Offset> {
        val a = Offset(c.x, c.y); val b = Offset(c.x + c.ancho, c.y - c.ancho * 0.05f); val d = Offset(b.x + c.fondo, b.y - c.fondo * SUBE)
        return listOf(a, b, d)
    }

    fun DrawScope.pueblo(v: VistaArcontes) {
        playaNorte(v)
        with(BarcasArcontes) { deFuera(v) }
        for (c in CASAS) casa(v, c)
        torre(v)
        humos(v)
    }

    /** La playa del norte, una franja de arena gris de la torre hacia la otra orilla, con su borde mojado. */
    private fun DrawScope.playaNorte(v: VistaArcontes) {
        val o = SitioArcontes.ORILLA.filter { it.x >= 238f && it.y < 135f }
        val forma = cerrado(o + listOf(Offset(330f, 119.8f), Offset(300f, 119.4f), Offset(240f, 120.5f)))
        drawPath(forma, v.p.arriba(ColorArcontes.ARENA, 0.7f))
        drawPath(suave(o), v.p.sombra(ColorArcontes.ARENA, 0.6f).a(0.7f), style = Stroke(0.6f))
    }

    /** Una casa en tres cuartos: la cara de delante, la del lado, la azotea con su pretil, un hueco o dos y su cosa. */
    private fun DrawScope.casa(v: VistaArcontes, c: Casa) {
        val (a, b, d) = esquinas(c)
        val alto = c.alto * ALZA
        val up = Offset(0f, -alto)
        val p = v.pincel(c.x + c.ancho / 2f, c.y)
        val lejos = 0.34f
        val propio = if (c.piedra) ColorArcontes.BASALTO else ColorArcontes.ADOBE
        drawPath(cerrado(listOf(a, b, b + up, a + up)), p.frente(propio, lejos))
        drawPath(cerrado(listOf(b, d, d + up, b + up)), p.lado(propio, lejos))
        // Piedra negra y adobe: las de adobe, sobre un zócalo de basalto; las de piedra, negras enteras con las juntas claras.
        if (c.piedra) {
            val junta = lerp(ColorArcontes.BASALTO, ColorArcontes.CALIZA, 0.4f)
            for (i in 1..3) { val z = Offset(0f, -alto * i / 4f); drawLine(p.frente(junta, lejos).a(0.5f), a + z, b + z, 0.35f); drawLine(p.lado(junta, lejos).a(0.5f), b + z, d + z, 0.35f) }
        } else {
            val zocalo = Offset(0f, -alto * 0.38f)
            drawPath(cerrado(listOf(a, b, b + zocalo, a + zocalo)), p.frente(ColorArcontes.BASALTO, lejos))
            drawPath(cerrado(listOf(b, d, d + zocalo, b + zocalo)), p.lado(ColorArcontes.BASALTO, lejos))
        }
        val pretil = if (c.piedra) lerp(ColorArcontes.BASALTO, ColorArcontes.CALIZA, 0.35f) else lerp(ColorArcontes.ADOBE, ColorArcontes.SAL, 0.3f)
        drawPath(cerrado(listOf(a + up, b + up, d + up, Offset(a.x + c.fondo, a.y - c.fondo * SUBE) + up)), p.arriba(pretil, lejos))
        // Los huecos: una puerta baja, un ventanuco.
        val hueco = lerp(ColorArcontes.BREA, v.l.tono(ColorArcontes.BREA), 0.5f)
        drawRect(hueco, Offset(a.x + c.ancho * 0.3f, a.y - alto * 0.4f), Size(1.6f, alto * 0.4f))
        drawRect(hueco, Offset(b.x + c.fondo * 0.45f, b.y - c.fondo * 0.45f * SUBE - alto * 0.7f), Size(1.1f, 1.3f))
        if (c.ancho > 9f) drawRect(hueco, Offset(a.x + c.ancho * 0.7f, a.y - alto * 0.75f), Size(1.1f, 1.3f))
        cosa(v, c, p, a + up, b + up)
        if (EscenaArcontes.sucot(v.m) && c.cosa != 4) cabana(v, Offset(a.x + c.ancho * 0.55f, a.y - alto - 1.2f), 0.9f)
    }

    /** Lo de cada azotea o pared: la ropa tendida, las redes, la higuera, la escalera de fuera. */
    private fun DrawScope.cosa(v: VistaArcontes, c: Casa, p: Pincel, arriba: Offset, arribaDer: Offset) {
        when (c.cosa) {
            1 -> for (i in 0..2) drawLine(p.medio(listOf(ColorArcontes.LINO, ColorArcontes.VELA_ROJA, ColorArcontes.CEDRO)[i], 0.4f), Offset(arriba.x + 1.5f + 2.6f * i, arriba.y - 2.2f), Offset(arriba.x + 1.5f + 2.6f * i, arriba.y - 0.6f), 1.6f)
            2 -> drawPath(Path().apply { moveTo(arriba.x + 1f, arriba.y - 0.5f); cubicTo(arriba.x + 3f, arriba.y - 2.6f, arribaDer.x - 3f, arribaDer.y - 2.6f, arribaDer.x - 1f, arribaDer.y - 0.5f) },
                p.medio(ColorArcontes.LINO, 0.45f).a(0.6f), style = Stroke(1.2f))
            3 -> { val q = Offset(arriba.x - 2.4f, arriba.y + 1.5f); mancha(q, 3.6f, 3f, p.medio(ColorArcontes.OLIVO, 0.4f), 0.95f); drawCircle(p.luz(ColorArcontes.OLIVO, 0.4f).a(0.6f), 1.4f, q + Offset(0.8f, -1f)) }
            4 -> drawLine(p.sombra(lerp(ColorArcontes.BASALTO, ColorArcontes.CALIZA, 0.3f), 0.4f), Offset(arriba.x + 1f, arriba.y + c.alto * ALZA - 0.5f), Offset(arriba.x + c.ancho * 0.55f, arriba.y + 0.4f), 1.4f)
            else -> Unit
        }
    }

    /** Una cabaña de ramas de Sucot: un montoncito verde de ramas con su sombra. */
    fun DrawScope.cabana(v: VistaArcontes, pie: Offset, escala: Float) {
        val p = v.pincel(pie.x, pie.y)
        val w = 5f * escala; val h = 3.4f * escala
        drawPath(cerrado(listOf(Offset(pie.x - w / 2f, pie.y), Offset(pie.x - w * 0.4f, pie.y - h), Offset(pie.x + w * 0.45f, pie.y - h * 1.05f), Offset(pie.x + w / 2f, pie.y))),
            p.medio(lerp(ColorArcontes.OLIVO, ColorArcontes.CEBADA, 0.4f), 0.35f))
        drawLine(p.luz(ColorArcontes.CEBADA, 0.35f).a(0.7f), Offset(pie.x - w * 0.4f, pie.y - h), Offset(pie.x + w * 0.45f, pie.y - h * 1.05f), 0.8f * escala)
    }

    /** La torre: ancha y algo más alta que las casas, de sillares negros, con las tres hiladas de arriba claras; la puerta abajo. */
    private fun DrawScope.torre(v: VistaArcontes) {
        val c = TORRE; val (a, b, d) = esquinas(c)
        val up = Offset(0f, -c.alto)
        val p = v.pincel(c.x + 4f, c.y); val lejos = 0.24f
        val frente = cerrado(listOf(a, b, b + up, a + up)); val lado = cerrado(listOf(b, d, d + up, b + up))
        drawPath(frente, p.frente(ColorArcontes.BASALTO, lejos))
        drawPath(lado, p.lado(ColorArcontes.BASALTO, lejos))
        drawPath(cerrado(listOf(a + up, b + up, d + up, Offset(a.x + c.fondo, a.y - c.fondo * SUBE) + up)), p.arriba(lerp(ColorArcontes.BASALTO, ColorArcontes.CALIZA, 0.5f), lejos))
        // Los sillares: hiladas con las juntas a tresbolillo; las tres de arriba, de caliza clara.
        val clara = lerp(ColorArcontes.BASALTO, ColorArcontes.CALIZA, 0.62f)
        val hilada = 1.75f; val n = (c.alto / hilada).toInt()
        for (i in 0 until n) {
            val y0 = -i * hilada; val arriba = i >= n - 3
            if (arriba) {
                drawPath(cerrado(listOf(a + Offset(0f, y0), b + Offset(0f, y0), b + Offset(0f, y0 - hilada), a + Offset(0f, y0 - hilada))), p.frente(clara, lejos))
                drawPath(cerrado(listOf(b + Offset(0f, y0), d + Offset(0f, y0), d + Offset(0f, y0 - hilada), b + Offset(0f, y0 - hilada))), p.lado(clara, lejos))
            }
            val junta = if (arriba) p.sombra(clara, lejos).a(0.6f) else p.luz(ColorArcontes.BASALTO, lejos).a(0.32f)
            drawLine(junta, a + Offset(0f, y0 - hilada), b + Offset(0f, y0 - hilada), 0.3f)
            drawLine(junta, b + Offset(0f, y0 - hilada), d + Offset(0f, y0 - hilada), 0.3f)
            var s = if (i % 2 == 0) 0.18f else 0.36f
            while (s < 1f) { val q = Offset(a.x + (b.x - a.x) * s, a.y + (b.y - a.y) * s + y0); drawLine(junta, q, q + Offset(0f, -hilada), 0.3f); s += 0.36f }
        }
        drawRect(lerp(ColorArcontes.BREA, Color.Black, 0.3f), Offset(a.x + c.ancho * 0.3f, a.y - 5.2f), Size(2.4f, 5f))
        drawRect(lerp(ColorArcontes.BREA, Color.Black, 0.3f), Offset(b.x + c.fondo * 0.5f, b.y - c.fondo * 0.5f * SUBE - c.alto * 0.6f), Size(1f, 1.6f))
    }

    /** El reflejo de la torre en el agua de su pie, vuelto y roto por el viento ([k], la calma). */
    fun DrawScope.reflejo(v: VistaArcontes, k: Float) {
        val c = TORRE; val (a, b, d) = esquinas(c)
        val up = Offset(0f, -c.alto)
        val forma = cerrado(listOf(a, b, d, d + up, b + up, a + up))
        val color = lerp(v.pincel(c.x, c.y).frente(ColorArcontes.BASALTO, 0.38f), v.l.tono(ColorArcontes.LAGO_HONDO), 0.3f)
        scale(1f, -0.95f, Offset(0f, c.y)) { drawPath(forma, color.a(0.7f * k)) }
    }

    /** El humo de las cocinas: hilos que suben y se tuercen con el viento; más por la mañana temprano y al caer la tarde. */
    private fun DrawScope.humos(v: VistaArcontes) {
        val h = v.hora
        val fuerza = when { h >= 5.5f && h < 8f -> 0.9f; h >= 17.5f && h < 20.5f -> 1f; h >= 11f && h < 13f -> 0.5f; else -> 0.25f } * (1f - 0.7f * v.l.nublado)
        if (fuerza < 0.05f) return
        val c = lerp(v.l.tono(Color(0xFFD8D4CC), 0.4f), v.l.bajo, 0.3f)
        for ((i, pie) in listOf(Offset(183f, 119.6f), Offset(206f, 118.6f), Offset(170f, 124f)).withIndex()) {
            val az = Azar(320L + i)
            for (j in 0 until 9) {
                val k = j / 8f
                val q = Offset(pie.x + (6f + 26f * v.viento) * k * k + sin(j * 1.3f + i) * 1.2f, pie.y - 2f - 26f * k)
                mancha(q, 1.4f + 4.5f * k, 1.2f + 2.6f * k, c, (0.28f - 0.2f * k) * fuerza * az.entre(0.7f, 1f))
            }
        }
    }

    /** Cuánto arde la lámpara [i] del pueblo (de 0 a 1), con todas encendidas en Janucá al anochecer. */
    private fun encendida(v: VistaArcontes, i: Int): Float {
        if (EscenaArcontes.lucesDeJanuca(v.m) > 0) return 1f
        return if (i < EscenaArcontes.lamparas(v.m)) 1f else 0f
    }

    /** Las lámparas del pueblo con su halo y, las que dan al agua, con su reflejo largo; en Janucá, las lucecitas de las puertas. */
    fun DrawScope.lumbres(v: VistaArcontes) {
        val n = maxOf(v.noche, EscenaArcontes.oscuridad(v.m))
        for ((i, q) in LAMPARAS.withIndex()) {
            val f = encendida(v, i) * n; if (f < 0.02f) continue
            punto(q, 0.45f, 0.9f * f)
            val agua = if (i == 0) TORRE.y + 0.5f else aguaBajo(q.x)
            if (agua != null) columna(Offset(q.x, agua + 0.8f), 24f, (if (i == 0) 0.65f else 0.4f) * f)
        }
        val j = EscenaArcontes.lucesDeJanuca(v.m)
        if (j > 0) for (pt in PUERTAS) for (k in 0 until j) drawCircle(ColorArcontes.HALO.a(0.9f * n), 0.32f, Offset(pt.x - 1.6f + 0.46f * k, pt.y - 0.6f))
    }

    /** La y del agua delante del pueblo en [x] (la orilla de la playa), o null si en esa x no hay agua delante. */
    private fun aguaBajo(x: Float): Float? {
        val o = SitioArcontes.ORILLA
        for (i in 13 until o.size - 1) { val a = o[i]; val b = o[i + 1]; if ((x - a.x) * (x - b.x) <= 0f && a.x != b.x) return a.y + (b.y - a.y) * (x - a.x) / (b.x - a.x) }
        return null
    }

    /** Las llamas de las lámparas que dan al agua y su reflejo, temblando. */
    fun DrawScope.vivo(v: VistaArcontes, reloj: Float) {
        val n = maxOf(v.noche, EscenaArcontes.oscuridad(v.m))
        if (encendida(v, 0) * n > 0.05f) llama(LAMPARAS[0] + Offset(0f, 0.6f), 1.6f, reloj, 3)
    }
}
