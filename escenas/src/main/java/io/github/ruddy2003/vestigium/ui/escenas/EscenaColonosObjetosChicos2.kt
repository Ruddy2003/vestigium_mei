package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.ChicosColonos.asiento
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.bloque
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.brillo
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.cara
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.cruz
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.lerp3
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.mas
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.nevado
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.normalDe
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.ovalo
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.trazo
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.tubo
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.unidad
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Dos chicos más de Ruth: la ristra de mazorcas (tendida en el canto del tablón, con unas mazorcas colgando) y la revista
 * en su caja de lata. Aquí está también la caja de tablas que los sostiene en el encierro, donde no hay escalón. Los llama
 * [ChicosColonos].
 */
internal object ChicosColonos2 {
    private val C = ColorColonos
    private val O = ColorObjColonos
    private val ARRIBA = V3(0f, 1f, 0f)

    /**
     * Lo que sostiene a la manta y a la ristra, que necesitan un canto: el tablón del escalón o, en el encierro, una caja de
     * tablas en el piso de nieve. Devuelve su alto y dónde está su canto (en x), en los ejes del objeto.
     */
    internal fun DrawScope.tablas(v: VistaObjColonos): Pair<Float, Float> {
        val t = v.tam
        if (!v.enElSuelo) return 0f to 0.24f / t
        val x0 = -0.18f / t; val x1 = 0.2f / t; val z0 = -0.22f / t; val z1 = 0.18f / t; val alto = 0.26f / t
        asiento(v, (x0 + x1) / 2f, (z0 + z1) / 2f, (x1 - x0) / 2f, (z1 - z0) / 2f, listOf(V3(x0, 0f, z0), V3(x1, 0f, z0), V3(x1, 0f, z1), V3(x0, 0f, z1)).flatMap { listOf(it, it.mas(ARRIBA, alto)) })
        bloque(v, V3(x0, 0f, z0), V3(x1 - x0, 0f, 0f), V3(0f, alto, 0f), V3(0f, 0f, z1 - z0), C.TABLA, lerp(C.TABLA, C.PINO, 0.3f))
        for (y in listOf(alto / 3f, alto * 2f / 3f)) {
            trazo(v, listOf(V3(x1 + 0.001f, y, z0), V3(x1 + 0.001f, y, z1)), v.c(C.TABLA_OSC, 1f, 0f, 0f), (0.005f * v.k).coerceAtLeast(0.5f))
            trazo(v, listOf(V3(x0, y, z0 - 0.001f), V3(x1, y, z0 - 0.001f)), v.c(C.TABLA_OSC, 0f, 0f, -1f), (0.005f * v.k).coerceAtLeast(0.5f))
        }
        nevado(v, V3((x0 + x1) / 2f, alto + 0.002f, (z0 + z1) / 2f), (x1 - x0) * 0.5f, (z1 - z0) * 0.5f)
        return alto to x1
    }

    // ---------------------------------------------------------------- La mazorca

    /** Los colores de grano de las mazorcas de semilla: amarillo, rojo, morado, blanco y naranja. */
    private val GRANOS = listOf(C.ESPIGA, lerp(C.LADRILLO, C.OXIDO, 0.2f), lerp(lerp(C.AZUL, C.LADRILLO, 0.35f), C.NEGRA, 0.3f), lerp(C.CAL, C.ESPIGA, 0.3f), lerp(C.ESPIGA, C.OXIDO, 0.55f))

    /**
     * La ristra de mazorcas de semilla, bajada de la viga: la trenza de hojas tendida a lo largo del canto del tablón, unas
     * mazorcas echadas en él y otras colgando por el canto, de granos de varios colores **[Diseño propio]**.
     */
    fun DrawScope.mazorca(v: VistaObjColonos) {
        val (base, borde) = tablas(v)
        val xt = borde - 0.035f
        val echadas = listOf(-0.075f to -0.38f, 0f to 0.05f, 0.07f to 0.4f).mapIndexed { i, (z, giro) -> Triple(V3(xt - 0.02f, base + 0.02f, z), unidad(V3(-cos(giro), 0.03f, sin(giro))), i) }
        val colgadas = listOf(-0.105f, -0.04f, 0.025f, 0.09f).mapIndexed { i, z -> Triple(V3(borde + 0.014f, base - 0.006f, z), unidad(V3(0.16f, -1f, 0.08f * (i - 1.5f))), i + 3) }
        val puntas = (echadas + colgadas).map { (a, d, _) -> a.mas(d, 0.155f) }
        asiento(v, xt, 0f, 0.09f, 0.13f, (echadas + colgadas).map { it.first } + puntas)
        for ((nace, dir, i) in echadas) { hojas(v, nace, V3(xt, base + 0.016f, nace.z), i); espiga(v, nace, dir, 0.15f, 0.022f, i % GRANOS.size, i) }
        trenza(v, xt, base + 0.016f, -0.135f, 0.12f)
        for ((nace, dir, i) in colgadas) { hojas(v, nace, V3(xt, base + 0.016f, nace.z + 0.01f), i, V3(borde + 0.004f, base + 0.012f, nace.z)); espiga(v, nace, dir, 0.155f, 0.022f, (i + 1) % GRANOS.size, i) }
        nevado(v, V3(xt, base + 0.03f, 0f), 0.04f, 0.09f)
    }

    /** La trenza de hojas secas, a lo largo del canto, con la gaza de colgarla en una punta. */
    private fun DrawScope.trenza(v: VistaObjColonos, x: Float, y: Float, z0: Float, z1: Float) {
        val hoja = lerp(lerp(C.GACETA, C.ESPIGA, 0.3f), C.TABLA, 0.22f)
        val n = 11
        for (i in 0 until n) {
            val z = z0 + (z1 - z0) * i / n; val s = if (i % 2 == 0) 1f else -1f
            tubo(v, listOf(V3(x - 0.011f * s, y, z), V3(x + 0.011f * s, y + 0.006f, z + (z1 - z0) / n * 1.2f)), 0.011f, if (i % 2 == 0) hoja else lerp(hoja, C.TABLA_OSC, 0.25f))
        }
        val gaza = V3(x - 0.01f, y + 0.004f, z1 + 0.03f)
        drawPath(ovalo(v, gaza, V3(0.025f, 0f, 0f), V3(0f, 0.008f, 0.03f), 12), v.c(lerp(hoja, C.TABLA, 0.3f), 0f, 1f, -0.4f), style = androidx.compose.ui.graphics.drawscope.Stroke((0.008f * v.k).coerceAtLeast(0.7f)))
    }

    /** Las hojas de una mazorca, anchas y de papel, que van de su nacimiento a la trenza (por encima del canto, si cuelga). */
    private fun DrawScope.hojas(v: VistaObjColonos, nace: V3, trenza: V3, i: Int, canto: V3? = null) {
        val color = lerp(C.GACETA, C.ESPIGA, 0.12f + 0.08f * (i % 3))
        val medio = canto ?: lerp3(nace, trenza, 0.5f).mas(ARRIBA, 0.012f)
        for (k in listOf(-1f, 1f)) {
            val lado = V3(0f, 0f, 0.012f * k)
            val puntos = listOf(nace.mas(lado, 1f), medio.mas(lado, 1.6f), trenza.mas(lado, 0.6f), trenza.mas(lado, -0.2f), medio.mas(lado, 0.4f), nace.mas(lado, -0.2f))
            val n = normalDe(v, puntos[0], puntos[1], puntos[2])
            drawPath(poligono(puntos.map { v.q(it) }), v.c(lerp(color, C.TABLA, 0.12f * (k + 1f)), n.x, n.y, n.z))
            trazo(v, listOf(nace.mas(lado, 0.4f), medio.mas(lado, 1f), trenza.mas(lado, 0.2f)), v.c(lerp(color, C.TABLA_OSC, 0.4f), n.x, n.y, n.z).a(0.5f), (0.0025f * v.k).coerceAtLeast(0.3f))
        }
    }

    /**
     * Una mazorca: el olote cubierto de grano, ahusada, con el lado de la luz y el de la sombra y sus hileras de granos de
     * varios colores (los más, del suyo).
     */
    private fun DrawScope.espiga(v: VistaObjColonos, nace: V3, dir: V3, largo: Float, r: Float, color: Int, semilla: Int) {
        val medio = nace.mas(dir, largo * 0.5f)
        val haciaOjo = v.ojo - medio
        val lado = unidad(cruz(dir, haciaOjo))
        val frente = unidad(cruz(lado, dir)).let { if (haciaOjo.x * it.x + haciaOjo.y * it.y + haciaOjo.z * it.z < 0f) it * -1f else it }
        fun radio(s: Float) = r * if (s < 0.14f) 0.72f + 2f * s else 1f - 0.62f * ((s - 0.14f) / 0.86f).let { it * it }
        val pasos = (0..12).map { it / 12f }
        val izq = pasos.map { s -> v.q(nace.mas(dir, largo * s).mas(lado, radio(s))) }
        val der = pasos.map { s -> v.q(nace.mas(dir, largo * s).mas(lado, -radio(s))) }
        val base = GRANOS[color]
        val a = v.q(medio.mas(lado, r)); val b = v.q(medio.mas(lado, -r))
        drawPath(poligono(izq + der.reversed()), Brush.linearGradient(listOf(v.c(base, lado.x, lado.y, lado.z), v.c(base, frente.x, frente.y, frente.z), v.c(base, -lado.x, -lado.y, -lado.z)), a, b))
        val grano = (0.0075f * v.k).coerceAtLeast(0.45f)
        for (fila in 0 until 5) {
            val u = -0.72f + 0.36f * fila; val hondo = sqrt(1f - u * u)
            val n = lado * u + frente * hondo
            for (j in 0 until 10) {
                val s = 0.06f + 0.088f * j + (if (fila % 2 == 0) 0f else 0.044f)
                if (s > 0.95f) continue
                val h = (semilla * 31 + fila * 7 + j * 13) % 11
                val col = if (h < 7) base else GRANOS[(color + h) % GRANOS.size]
                drawCircle(v.c(lerp(col, C.CAL, 0.08f), n.x, n.y, n.z), grano * (1f - 0.35f * s), v.q(nace.mas(dir, largo * s).mas(n, radio(s) * 0.92f)))
            }
        }
        brillo(v, v.q(medio.mas(frente, r * 0.6f).mas(if (v.t(lado.x, lado.y, lado.z) > v.t(-lado.x, -lado.y, -lado.z)) lado else lado * -1f, r * 0.45f)), 0.004f * v.k, 0.004f * v.k, 0.35f)
    }

    // ---------------------------------------------------------------- La revista

    /** Los colores de las portadas viejas, desteñidas. */
    private val PORTADAS = listOf(lerp(C.LADRILLO, C.CAL, 0.25f), lerp(C.AZUL, C.CAL, 0.3f), lerp(C.ESPIGA, C.CAL, 0.2f), lerp(C.MAIZ, C.CAL, 0.35f), lerp(C.OXIDO, C.CAL, 0.3f), lerp(C.CAL, C.LAMINA, 0.2f))

    /**
     * Las revistas de antes en su caja de lata (sin tapa, desteñida, con óxido), de pie como en un archivo, y una sacada y
     * abierta, recostada delante de la caja: anuncios de manchas de color con cosas que nadie sabe para qué servían y
     * renglones sin letras; sin gente.
     */
    fun DrawScope.revista(v: VistaObjColonos) {
        val m = Marco(V3(0f, 0f, 0f), -14f)
        val w = 0.3f; val h = 0.085f; val b0 = -0.04f; val b1 = 0.11f
        val lata = lerp(lerp(C.AZUL, C.CAL, 0.32f), C.MAIZ, 0.12f)
        val caja = listOf(m.en(-w / 2f, 0f, b0), m.en(w / 2f, 0f, b0), m.en(w / 2f, 0f, b1), m.en(-w / 2f, 0f, b1))
        asiento(v, 0f, 0.035f, 0.17f, 0.1f, caja + caja.map { it.mas(ARRIBA, 0.18f) } + m.en(0f, 0f, -0.13f))
        drawPath(poligono(caja.map { v.q(it.mas(ARRIBA, h)) }), v.c(lerp(lata, C.NEGRA, 0.45f), 0f, 1f, 0f))
        archivo(v, m, w, b0, b1)
        cara(v, listOf(caja[0], caja[1], caja[1].mas(ARRIBA, h), caja[0].mas(ARRIBA, h)), lata, m.frente)
        cara(v, listOf(caja[1], caja[2], caja[2].mas(ARRIBA, h), caja[1].mas(ARRIBA, h)), lata, m.a)
        laLata(v, m, w, h, b0, b1, lata)
        val alza = m.dir(0f, 0.125f, 0.062f)
        pagina(v, m.en(-0.04f, 0.002f, b0 - 0.06f), m.en(-0.135f, 0.002f, b0 - 0.075f), alza, true)
        pagina(v, m.en(-0.04f, 0.002f, b0 - 0.06f), m.en(0.055f, 0.002f, b0 - 0.074f), alza, false)
    }

    /** Las revistas de pie dentro de la caja, con el lomo hacia quien mira, unas más altas, unas inclinadas. */
    private fun DrawScope.archivo(v: VistaObjColonos, m: Marco, w: Float, b0: Float, b1: Float) {
        var x = -w / 2f + 0.012f; var i = 0
        while (x < w / 2f - 0.03f) {
            val grueso = 0.009f + 0.004f * ((i * 5) % 3); val alto = 0.15f + 0.022f * ((i * 7) % 4)
            val inclina = 0.06f * ((i * 3) % 5 - 2)
            bloque(v, m.en(x, 0.005f, b0 + 0.012f), m.a * grueso, unidad(m.dir(inclina, 1f, 0f)) * alto, m.b * (b1 - b0 - 0.03f), PORTADAS[(i * 5) % PORTADAS.size], O.PAPEL)
            x += grueso + 0.0015f; i++
        }
    }

    /** Lo de la caja: el filo de la lata, la franja pintada y el óxido de las esquinas. */
    private fun DrawScope.laLata(v: VistaObjColonos, m: Marco, w: Float, h: Float, b0: Float, b1: Float, lata: Color) {
        val fr = m.frente
        cara(v, listOf(m.en(w / 2f + 0.001f, 0.026f, b0), m.en(w / 2f + 0.001f, 0.026f, b1), m.en(w / 2f + 0.001f, 0.044f, b1), m.en(w / 2f + 0.001f, 0.044f, b0)), lerp(lata, C.CAL, 0.4f), m.a)
        cara(v, listOf(m.en(-w / 2f, 0.026f, b0 - 0.001f), m.en(w / 2f, 0.026f, b0 - 0.001f), m.en(w / 2f, 0.044f, b0 - 0.001f), m.en(-w / 2f, 0.044f, b0 - 0.001f)), lerp(lata, C.CAL, 0.4f), fr)
        val ox = lerp(C.OXIDO, C.TABLA_OSC, 0.25f)
        for ((x, y) in listOf(w / 2f - 0.035f to 0f, w / 2f - 0.03f to h - 0.024f)) cara(v, listOf(m.en(x, y, b0 - 0.002f), m.en(x + 0.034f, y + 0.004f, b0 - 0.002f), m.en(x + 0.028f, y + 0.022f, b0 - 0.002f), m.en(x + 0.004f, y + 0.018f, b0 - 0.002f)), ox, fr)
        drawPath(ovalo(v, m.en(w / 2f + 0.002f, 0.02f, b1 - 0.03f), m.b * 0.02f, ARRIBA * 0.014f, 10), v.c(ox, m.a.x, 0f, m.a.z).a(0.8f))
        trazo(v, listOf(m.en(-w / 2f, h, b0), m.en(w / 2f, h, b0), m.en(w / 2f, h, b1)), v.c(lerp(lata, C.CAL, 0.55f), 0f, 1f, -0.5f), (0.0045f * v.k).coerceAtLeast(0.5f))
    }

    /** Una página: del lomo [lomo] al canto [canto], [alza] de alto. Los anuncios y los renglones van en (u, w): de 0 a 1 desde el lomo y desde abajo. */
    private fun DrawScope.pagina(v: VistaObjColonos, lomo: V3, canto: V3, alza: V3, izquierda: Boolean) {
        fun p(u: Float, w: Float) = lerp3(lomo, canto, u).mas(alza, w)
        fun cuadro(u0: Float, u1: Float, w0: Float, w1: Float) = poligono(listOf(p(u0, w0), p(u1, w0), p(u1, w1), p(u0, w1)).map { v.q(it) })
        val n = normalDe(v, lomo, canto, lomo + alza)
        drawPath(cuadro(0f, 1f, 0f, 1f), v.c(O.PAPEL, n.x, n.y, n.z))
        trazo(v, listOf(p(1f, 0f), p(1f, 1f)), v.c(lerp(O.PAPEL, C.TABLA, 0.4f), n.x, n.y, n.z), 0.005f * v.k)
        drawPath(cuadro(0f, 0.14f, 0f, 1f), C.NEGRA.a(0.16f))
        val renglon = v.c(lerp(C.NEGRA, O.PAPEL, 0.5f), n.x, n.y, n.z)
        val grueso = (0.0042f * v.k).coerceAtLeast(0.4f)
        if (izquierda) {
            drawPath(cuadro(0.14f, 0.9f, 0.4f, 0.92f), v.c(lerp(C.ESPIGA, O.PAPEL, 0.25f), n.x, n.y, n.z))
            drawPath(cuadro(0.26f, 0.56f, 0.5f, 0.82f), v.c(lerp(C.LADRILLO, C.CAL, 0.15f), n.x, n.y, n.z))
            drawPath(cuadro(0.56f, 0.7f, 0.56f, 0.66f), v.c(lerp(C.LADRILLO, C.NEGRA, 0.2f), n.x, n.y, n.z))
            drawPath(ovalo(v, p(0.74f, 0.75f), (lerp3(lomo, canto, 0.07f) - lomo), alza * 0.06f, 12), v.c(lerp(C.AZUL, C.CAL, 0.2f), n.x, n.y, n.z))
            for (i in 0 until 4) trazo(v, listOf(p(0.16f, 0.3f - 0.065f * i), p(if (i == 3) 0.55f else 0.88f, 0.3f - 0.065f * i)), renglon, grueso)
        } else {
            drawPath(cuadro(0.2f, 0.88f, 0.66f, 0.92f), v.c(lerp(C.AZUL, O.PAPEL, 0.2f), n.x, n.y, n.z))
            drawPath(cuadro(0.3f, 0.52f, 0.72f, 0.86f), v.c(lerp(C.CAL, C.ESPIGA, 0.2f), n.x, n.y, n.z))
            for (col in 0 until 2) for (i in 0 until 7) {
                val u0 = 0.18f + 0.38f * col; val ww = 0.56f - 0.075f * i
                trazo(v, listOf(p(u0, ww), p(u0 + (if ((i + col) % 4 == 3) 0.18f else 0.31f), ww)), renglon, grueso)
            }
        }
    }
}
