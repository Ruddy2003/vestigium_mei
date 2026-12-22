package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.p
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.brillo
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.caja
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.cara
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.cilindro
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.conGrueso
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.esquinas
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.gotas
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.nieve
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.sombra
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.trazo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.cos
import kotlin.math.sin

/**
 * Los objetos grandes del banco: la radio de maleta abierta, con su pantalla redonda encendida; la carta estelar, con sus
 * dobleces, sujeta con una tuerca y colgando por el canto; el soplete con sus dos mangueras; y la chaqueta de vuelo, colgada
 * de la esquina.
 */
internal object GrandesFrente {
    private val C = ColorFrente
    private val K = ColorObjFrente
    private val X = V3(1f, 0f, 0f)
    private val Y = V3(0f, 1f, 0f)
    private val FRENTE = V3(0f, 0f, -1f)

    fun DrawScope.grande(id: String, L: LuzObjFrente, m: MarcoObjFrente) = when (id) {
        "radio" -> radio(L, m)
        "carta_estelar" -> carta(L)
        "soplete" -> soplete(L, m)
        else -> Unit
    }

    // ---------------------------------------------------------------- La radio de maleta

    /** La radio de maleta, abierta: la tapa levantada, con su tarjeta y su altavoz; el tablero inclinado, con la pantalla redonda, el dial y las perillas; y la antena de tres tramos, recogida debajo de la campana. */
    private fun DrawScope.radio(L: LuzObjFrente, m: MarcoObjFrente) {
        val negro = K.BAQUELITA; val w = 0.23f; val arde = 0.45f + 0.55f * maxOf(L.v.noche, L.lampara)
        val tapa = m.otro(0f, 0.1f, 0.1f, 0f, 0.14f)
        sombra(L, esquinas(m, -w, w, 0f, 0.12f, -0.15f, 0.15f) + esquinas(tapa, -w, w, 0f, 0.36f, 0f, 0.05f))
        if (!L.tapado) {
            val a = V3(0.236f, 0.2f, 0.1f); val tramos = listOf(0f to 0.0085f, 0.2f to 0.006f, 0.36f to 0.004f, 0.5f to 0.002f)
            for (i in 0..2) cilindro(L, m, a + V3(0.05f, 1f, 0f) * tramos[i].first, a + V3(0.05f, 1f, 0f) * tramos[i + 1].first, tramos[i].second, K.CROMO, brillo = 1f, dureza = 6f)
            drawCircle(L.c(C.PILOTO_ROJO, Y), 1.3f, m.q(a + V3(0.05f, 1f, 0f) * 0.5f))
        }
        // La tapa: baquelita por fuera, forro por dentro.
        val e = 0.028f; fun marco(d: Float) = listOf(Offset(-w + d, d), Offset(w - d, d), Offset(w - d, 0.36f - e), Offset(w - e, 0.36f - d), Offset(-w + e, 0.36f - d), Offset(-w + d, 0.36f - e))
        conGrueso(L, tapa, marco(0f), 0f, 0.055f, negro, lerp(negro, C.CHAPA, 0.12f), brillo = 0.7f)
        val b = PlanoObjFrente(tapa, V3(0f, 0f, -0.001f), X, Y, FRENTE); val n = tapa.n(FRENTE); val forro = L.c(lerp(C.HIERRO_CLARO, C.HIERRO, 0.2f), n)
        drawPath(poligono(marco(0.018f).map { b.q(it.x, it.y) }), forro); trazo(listOf(b.q(-w + 0.004f, 0.36f - e), b.q(-w + e, 0.356f), b.q(w - e, 0.356f), b.q(w - 0.004f, 0.36f - e)), L.liso(K.CROMO, tapa.n(V3(0f, 0.7f, -0.7f)), 0.7f), 1f)
        drawPath(poligono(b.caja(-0.19f, 0.17f, -0.03f, 0.32f)), L.c(K.PAPEL, n)); drawPath(poligono(b.caja(-0.19f, 0.292f, -0.03f, 0.32f)), L.c(C.OXIDO, n)); for (i in 0..3) drawLine(L.c(K.PETROLEO, n), b.q(-0.176f, 0.272f - 0.026f * i), b.q(-0.05f - 0.03f * (i % 2), 0.272f - 0.026f * i), 0.9f, StrokeCap.Butt)
        drawPath(poligono(b.disco(0.09f, 0.235f, 0.088f)), L.c(lerp(C.HIERRO, C.TINTA, 0.3f), n)); trazo(b.disco(0.09f, 0.235f, 0.088f).let { it + it[0] }, L.liso(K.CROMO, n, 0.6f), 1f)
        for (i in -3..3) { val y = 0.022f * i; val x = kotlin.math.sqrt(0.0056f - y * y); drawLine(L.c(lerp(C.HIERRO_CLARO, C.HUESO_VIEJO, 0.35f), n), b.q(0.09f - x, 0.235f + y), b.q(0.09f + x, 0.235f + y), 0.9f, StrokeCap.Butt) }
        // La caja: el frente bajo, los costados y el tablero, que sube hacia la tapa.
        val y0 = 0.062f; val y1 = 0.24f; val z0 = -0.15f; val z1 = 0.03f
        cara(L, m, listOf(V3(-w, 0f, z0), V3(-w, y0, z0), V3(-w, y1, z1), V3(-w, 0.12f, 0.15f), V3(-w, 0f, 0.15f)), X * -1f, negro, 0.6f); cara(L, m, listOf(V3(w, 0f, z0), V3(w, y0, z0), V3(w, y1, z1), V3(w, 0.12f, 0.15f), V3(w, 0f, 0.15f)), X, negro, 0.6f)
        caja(L, m, -w, w, 0f, y0, z0, 0.15f, negro, filo = 0f, brillo = 0.6f)
        val sube = CamaraFrente.unidad(V3(0f, y1 - y0, z1 - z0)); val nn = V3(0f, sube.z, -sube.y); val alto = kotlin.math.sqrt((y1 - y0) * (y1 - y0) + (z1 - z0) * (z1 - z0)); val t = PlanoObjFrente(m, V3(-w, y0, z0), X, sube, nn); val nt = m.n(nn)
        cara(L, m, listOf(V3(-w, y0, z0), V3(w, y0, z0), V3(w, y1, z1), V3(-w, y1, z1)), nn, lerp(negro, C.CHAPA, 0.14f), 0.5f)
        drawPath(poligono(t.caja(0.014f, 0.014f, 0.446f, alto - 0.014f)), L.c(lerp(C.HIERRO, K.BAQUELITA, 0.35f), nt)); trazo(listOf(t.q(0f, 0f), t.q(0.46f, 0f)), L.liso(K.CROMO, m.n(V3(0f, 0.6f, -0.8f)), 0.7f), 0.9f)
        // La pantalla redonda, con su retícula y el trazo que barre.
        val s = Offset(0.13f, 0.124f); val r = 0.092f; val centro = t.q(s.x, s.y); val verde = lerp(L.v.l.tono(K.RADAR), K.RADAR, arde)
        drawPath(poligono(t.disco(s.x, s.y, r + 0.014f)), L.liso(K.CROMO, nt, 0.9f, 8f)); drawPath(poligono(t.disco(s.x, s.y, r)), Brush.radialGradient(listOf(lerp(K.PANTALLA, C.VIDRIO, 0.34f * arde), K.PANTALLA), centro, r * m.k))
        clipPath(poligono(t.disco(s.x, s.y, r))) {
            drawPath(poligono(listOf(centro) + t.arco(s.x, s.y, r, 28f, 78f)), Brush.radialGradient(listOf(verde.copy(alpha = 0.8f), verde.copy(alpha = 0.3f)), centro, r * m.k))
            for (k in listOf(0.036f, 0.066f)) trazo(t.disco(s.x, s.y, k).let { it + it[0] }, verde.copy(alpha = 0.55f), 0.6f); drawLine(verde.copy(alpha = 0.5f), t.q(s.x - r, s.y), t.q(s.x + r, s.y), 0.6f); drawLine(verde.copy(alpha = 0.5f), t.q(s.x, s.y - r), t.q(s.x, s.y + r), 0.6f)
            drawLine(lerp(verde, Color.White, 0.35f), centro, t.arco(s.x, s.y, r, 78f, 78f, 1)[0], 1.1f); for ((x, y) in listOf(0.045f to 0.03f, -0.035f to 0.02f, 0.02f to -0.045f)) drawCircle(lerp(verde, Color.White, 0.4f), 1f, t.q(s.x + x, s.y + y))
        }
        trazo(t.arco(s.x, s.y, r * 0.86f, 110f, 160f), L.colorBrillo.copy(alpha = 0.6f), 1f); mancha(centro, 17f, 14f, C.VIDRIO, 0.42f * arde * arde)
        // El dial encendido, la perilla de sintonía, la chica y los pilotos.
        drawPath(poligono(t.caja(0.258f, 0.182f, 0.436f, 0.226f)), L.c(C.TINTA, nt)); drawPath(poligono(t.caja(0.263f, 0.187f, 0.431f, 0.221f)), L.propia(lerp(C.AMBAR, C.VENTANA, 0.4f), arde)); for (i in 0..7) drawLine(C.OXIDO_HONDO, t.q(0.276f + 0.02f * i, 0.187f), t.q(0.276f + 0.02f * i, if (i % 2 == 0) 0.207f else 0.199f), 0.6f); drawLine(C.PILOTO_ROJO, t.q(0.352f, 0.187f), t.q(0.352f, 0.221f), 1f)
        fun perilla(a: Float, b: Float, r: Float, h: Float) { val o = t.en(a, b); cilindro(L, m, o, o + nn * h, r, lerp(negro, C.TINTA, 0.3f), brillo = 1f, dureza = 8f); val q = PlanoObjFrente(m, o + nn * (h + 0.0005f), X, sube, nn); drawPath(poligono(q.disco(0f, 0f, r * 0.66f)), L.liso(K.CROMO, nt, 0.9f, 8f)); drawLine(L.c(C.TINTA, nt), q.q(0f, 0f), q.q(-r * 0.4f, r * 0.55f), 1f) }
        perilla(0.306f, 0.108f, 0.046f, 0.022f); perilla(0.404f, 0.124f, 0.026f, 0.016f)
        for ((x, c) in listOf(0.38f to C.AMBAR, 0.425f to C.PILOTO_ROJO)) { val q = t.q(x, 0.05f); drawCircle(L.c(C.TINTA, nt), 2f, q); drawCircle(L.propia(c, 0.9f), 1.3f, q); mancha(q, 4.4f, 4f, c, 0.4f * arde) }
        for (x in listOf(0.258f, 0.285f, 0.312f, 0.339f)) drawPath(poligono(t.caja(x, 0.026f, x + 0.015f, 0.045f)), L.c(C.HUESO_VIEJO, nt))
        // El asa y los cierres, en el frente.
        val f = PlanoObjFrente(m, V3(0f, 0f, z0 - 0.001f), X, Y, FRENTE); val nf = m.n(FRENTE); for (x in listOf(-0.165f, 0.165f)) drawPath(poligono(f.caja(x - 0.016f, 0.018f, x + 0.016f, 0.062f)), L.liso(K.CROMO, nf, 0.8f))
        val asa = listOf(m.q(-0.075f, 0.042f, z0 - 0.004f), m.q(-0.062f, 0.022f, z0 - 0.04f), m.q(0.062f, 0.022f, z0 - 0.04f), m.q(0.075f, 0.042f, z0 - 0.004f)); trazo(asa, L.c(C.TINTA, nf), 3.4f); trazo(asa, L.liso(lerp(C.OXIDO_HONDO, K.BAQUELITA, 0.2f), m.n(V3(0f, 0.6f, -0.8f)), 0.2f), 2.1f)
    }

    // ---------------------------------------------------------------- La carta estelar

    /** Un punto de la carta, [u] de 0 a 4 dobleces a lo ancho y [w] de 0 (atrás) a 2 (abajo): lo da la forma en que está puesta. */
    private class Pliego(val x: List<Float>, val filas: List<List<V3>>) {
        fun en(u: Float, w: Float): Offset {
            val i = u.toInt().coerceIn(0, 3); val j = w.toInt().coerceIn(0, filas.size - 2); val a = u - i; val b = w - j
            val arriba = filas[j][i] + (filas[j][i + 1] - filas[j][i]) * a; val abajo = filas[j + 1][i] + (filas[j + 1][i + 1] - filas[j + 1][i]) * a; return p(arriba + (abajo - arriba) * b)
        }
        fun normal(i: Int, j: Int): V3 = CamaraFrente.normalDe(filas[j][i], filas[j][i + 1], filas[j + 1][i], V3(0f, 0.6f, -1f))
    }

    /**
     * La carta estelar, impresa en papel grueso: los mundos como puntos, las rutas de salto a rayas y, en rojo y a mano, la ruta
     * de más; sin sello. Se dobla en ocho: hoy está a medio desplegar, con una tuerca encima, y cae por el canto del banco. Los
     * días de lluvia está recogida, de pie en sus dobleces, debajo de la campana.
     */
    private fun DrawScope.carta(L: LuzObjFrente) {
        val v = L.v; val alto = ObjetosFrente.ALTO; val e = ObjetosFrente.escala("carta_estelar"); val h = 0.3f * e; val z0 = ObjetosFrente.TABLA[0].z
        val g = if (L.tapado) { val xs = listOf(1.5f, 1.7f, 1.92f, 2.14f, 2.33f); val zs = listOf(6.62f, 6.44f, 6.62f, 6.42f, 6.6f); Pliego(xs, listOf(1.36f * h, 0f).map { y -> xs.indices.map { V3(xs[it], alto + 0.01f + y, zs[it]) } }) }
        else { val xs = listOf(1.4f, 1.64f, 1.92f, 2.2f, 2.47f); val sale = listOf(0.21f, 0f, 0.075f, 0f, 0.06f); val sube = listOf(0.05f, 0.13f, 0.03f, 0.12f, 0.06f)
            Pliego(xs, listOf(xs.indices.map { V3(xs[it] + 0.02f, alto + 0.01f + sube[it], z0 + 0.42f) }, xs.indices.map { V3(xs[it], alto + 0.012f, z0 - 0.012f - sale[it] * 0.4f) }, xs.indices.map { V3(xs[it], alto + 0.012f - h, z0 - 0.02f - sale[it]) })) }
        val filas = g.filas.size - 1; val arriba = if (L.tapado) 1f else 0f
        if (L.tapado) sombra(L, g.filas.flatten())
        else {
            sombra(L, g.filas[0] + g.filas[1].map { V3(it.x, alto, z0) }, contacto = false)
            val s = g.filas[1].map { p(it) } + g.filas[2].reversed().map { p(it) }; drawPath(poligono(s.map { it + Offset(-4f, 3f) }), C.TINTA.copy(alpha = 0.34f)); drawPath(poligono(s.map { it + Offset(-1.6f, 1.4f) }), C.TINTA.copy(alpha = 0.3f))
        }
        for (j in 0 until filas) for (i in 0..3) { val q = listOf(g.filas[j][i], g.filas[j][i + 1], g.filas[j + 1][i + 1], g.filas[j + 1][i]).map { p(it) }; val c = L.c(lerp(K.PAPEL, C.HUESO_VIEJO, if ((i + j) % 2 == 0) 0.1f else 0.3f), g.normal(i, j)); drawPath(poligono(q), c); drawPath(poligono(q), c, style = Stroke(0.4f)) }
        fun q(u: Float, w: Float) = g.en(u.coerceIn(0f, 4f), (w - arriba).coerceIn(0f, filas.toFloat()))
        fun seVe(w: Float) = w >= arriba
        fun raya(ps: List<Offset>, c: Color, g: Float) { val l = ps.filter { seVe(it.y) }; if (l.size > 1) trazo(l.map { q(it.x, it.y) }, c, g) }
        val tinta = v.l.tono(K.PETROLEO); val azul = lerp(L.c(K.PETROLEO, FRENTE), L.c(K.PAPEL, FRENTE), 0.45f); val oxido = L.c(C.OXIDO, V3(0.2f, 0.4f, -0.9f)); val rojo = L.c(C.PILOTO_ROJO, V3(0.2f, 0.4f, -0.9f))
        // El marco impreso, las órbitas y las rutas.
        fun tramo(a: Offset, b: Offset, n: Int = 12) = (0..n).map { a + (b - a) * (it / n.toFloat()) }
        for ((a, b) in listOf(Offset(0.08f, 0.07f) to Offset(3.92f, 0.07f), Offset(0.08f, 1.92f) to Offset(3.92f, 1.92f), Offset(0.08f, 0.07f) to Offset(0.08f, 1.92f), Offset(3.92f, 0.07f) to Offset(3.92f, 1.92f))) raya(tramo(a, b), azul, 0.8f)
        fun orbita(u: Float, w: Float, r: Float, g0: Float, g1: Float) = raya((0..26).map { val t = Math.toRadians((g0 + (g1 - g0) * it / 26f).toDouble()); Offset(u + r * cos(t).toFloat(), w + r * 0.7f * sin(t).toFloat()) }.filter { it.x in 0.08f..3.92f && it.y in 0.07f..1.92f }, azul, 0.8f)
        orbita(2.55f, 1.42f, 0.42f, 0f, 360f); orbita(2.55f, 1.42f, 0.78f, 0f, 360f); orbita(2.55f, 1.42f, 1.2f, 150f, 300f); orbita(0.75f, 1.5f, 0.38f, 0f, 360f)
        class Mundo(val u: Float, val w: Float, val r: Float, val c: Color)
        val mundos = listOf(Mundo(2.55f, 1.42f, 2.5f, oxido), Mundo(0.75f, 1.5f, 2f, tinta), Mundo(1.55f, 1.2f, 1.6f, tinta), Mundo(1.42f, 1.74f, 1.3f, oxido), Mundo(3.4f, 1.24f, 1.8f, tinta), Mundo(3.26f, 1.7f, 1.2f, tinta), Mundo(1.1f, 0.5f, 1.3f, tinta), Mundo(2.1f, 0.36f, 1.5f, oxido), Mundo(3.1f, 0.6f, 1.3f, tinta), Mundo(1.95f, 1.78f, 0.9f, tinta), Mundo(0.35f, 1.2f, 0.9f, tinta))
        for ((a, b) in listOf(1 to 2, 2 to 0, 0 to 4, 2 to 6, 0 to 7, 4 to 8, 3 to 1, 0 to 5)) { val l = tramo(Offset(mundos[a].u, mundos[a].w), Offset(mundos[b].u, mundos[b].w), 14); for (i in 0 until 13 step 2) raya(listOf(l[i], l[i + 1]), tinta, 0.9f) }
        raya(tramo(Offset(1.42f, 1.74f), Offset(2.2f, 1.62f), 4) + tramo(Offset(2.2f, 1.62f), Offset(3.26f, 1.7f), 4), rojo, 1.5f)
        for (k in mundos) if (seVe(k.w)) { val o = q(k.u, k.w); drawCircle(k.c, k.r, o) }
        if (seVe(1.7f)) drawCircle(rojo, 3f, q(3.26f, 1.7f), style = Stroke(1.1f))
        // Los dobleces: un filo claro y su sombra.
        for (i in 1..3) { val l = (0..filas).map { g.en(i.toFloat(), it.toFloat()) }; trazo(l, (if (i % 2 == 0) L.colorBrillo else v.l.tono(C.HUESO_VIEJO)).copy(alpha = 0.6f), 0.7f) }
        if (!L.tapado) {
            trazo((0..4).map { g.en(it.toFloat(), 1f) }, L.colorBrillo.copy(alpha = 0.65f), 0.9f)
            // La tuerca que la sujeta.
            val m = MarcoObjFrente(V3(2.3f, alto + 0.03f, 6.2f), 0.3f, 1f); val hierro = lerp(C.HIERRO_CLARO, C.CHAPA, 0.4f); val hex = List(6) { val t = it * 1.0472f; Offset(0.115f * cos(t), 0.115f * sin(t)) }; val hh = 0.085f
            val pie = p(m.en(0f, 0f, 0f)); mancha(pie + Offset(-2f, 0f), 10f, 3.4f, C.TINTA, 0.6f)
            for (i in 0..5) { val a = hex[i]; val b = hex[(i + 1) % 6]; cara(L, m, listOf(V3(a.x, 0f, a.y), V3(b.x, 0f, b.y), V3(b.x, hh, b.y), V3(a.x, hh, a.y)), CamaraFrente.unidad(V3(a.x + b.x, 0f, a.y + b.y)), hierro, 0.7f) }
            cara(L, m, hex.map { V3(it.x, hh, it.y) }, Y, lerp(hierro, C.HUESO, 0.15f), 0.6f); drawPath(poligono(PiezasObjFrente.aro(V3(0f, hh, 0f), Y, 0.058f).map { m.q(it) }), L.c(C.TINTA, Y)); trazo(PiezasObjFrente.aro(V3(0f, hh, 0f), Y, 0.058f).filter { it.z > 0f }.sortedBy { it.x }.map { m.q(it) }, L.c(C.OXIDO, Y), 0.9f)
        }
    }

    // ---------------------------------------------------------------- El soplete

    /** El soplete: la lanza de cobre con sus dos tubos, sus llaves y su boquilla, apoyada en dos ladrillos; las gafas de soldar; y las dos mangueras, que bajan por la esquina del banco hasta el rollo del suelo. */
    private fun DrawScope.soplete(L: LuzObjFrente, m: MarcoObjFrente) {
        val a = V3(-0.3f, 0.03f, -0.03f); val b = V3(0.27f, 0.172f, 0.03f); fun s(t: Float) = a + (b - a) * t
        sombra(L, esquinas(m, 0.12f, 0.25f, 0f, 0.11f, -0.02f, 0.07f)); sombra(L, listOf(m.en(s(0f)), m.en(s(1f)), m.en(V3(-0.3f, 0f, -0.05f)), m.en(V3(0.1f, 0f, 0f)), m.en(V3(0.31f, 0.21f, 0.03f))))
        // Las mangueras: la roja es la que ya cruza el patio; la otra, la del oxígeno. Las dos salen del rollo del suelo.
        val cola = m.q(s(0f)); val negra = lerp(L.v.l.tono(C.HIERRO), C.TINTA, 0.35f); val roja = L.v.cara(C.OXIDO, V3(0f, 0.8f, -0.5f), V3(1f, 0.6f, 6f)); val verde = L.v.cara(lerp(C.HIERRO_CLARO, C.CHAPA, 0.4f), V3(0f, 0.8f, -0.5f), V3(1f, 0.6f, 6f))
        for ((i, c) in listOf(verde, roja).withIndex()) { val d = 3.4f * i
            val f = Path().apply { moveTo(cola.x + 1f, cola.y - 1.2f + 2f * i); cubicTo(cola.x - 9f, cola.y - 1f + 2f * i, 241f + d, 207f + d * 0.4f, 234f + d, 214f); cubicTo(227f + d, 221f, 233f + d * 0.7f, 232f, 231f + d * 0.5f, 239f); cubicTo(230f + d * 0.4f, 243f, 227f, 244f + d * 0.4f, 222f, 243f + d * 0.5f) }
            drawPath(f, C.TINTA.copy(alpha = 0.4f), style = Stroke(5f, cap = StrokeCap.Round)); drawPath(f, negra, style = Stroke(3.6f, cap = StrokeCap.Round)); drawPath(f, c, style = Stroke(1.7f, cap = StrokeCap.Round))
            // El filo de la lámpara del banco, por arriba: entero en el tablero, y se apaga según bajan.
            if (L.lampara > 0.05f) translate(0.7f, -0.8f) { drawPath(f, Brush.verticalGradient(0f to C.VENTANA.copy(alpha = 0.85f * L.lampara), 0.35f to C.VENTANA.copy(alpha = 0.6f * L.lampara), 1f to C.VENTANA.copy(alpha = 0.14f * L.lampara), startY = 205f, endY = 246f), style = Stroke(0.9f, cap = StrokeCap.Round)) } }
        // Los dos ladrillos refractarios, el de arriba un poco corrido.
        val barro = lerp(C.LADRILLO_CLARO, C.HUESO_VIEJO, 0.45f)
        caja(L, m, 0.105f, 0.255f, 0f, 0.056f, -0.02f, 0.07f, lerp(barro, C.OXIDO_HONDO, 0.22f)); caja(L, m, 0.122f, 0.243f, 0.056f, 0.116f, -0.012f, 0.066f, barro); drawOval(L.c(C.TINTA, Y).copy(alpha = 0.5f), m.q(0.185f, 0.1162f, 0.03f) + Offset(-3.6f, -0.9f), Size(7.2f, 1.8f))
        // La lanza: el mango con sus anillos, el cuerpo de las llaves, los dos tubos y la palanca.
        val mango = lerp(K.BAQUELITA, C.OXIDO_HONDO, 0.45f); val arr = V3(0f, 0.019f, 0f)
        for (d in listOf(arr * -1f, arr)) cilindro(L, m, s(0.36f) + d, s(0.97f) + d * 0.8f, 0.013f, K.COBRE, brillo = 1f, dureza = 8f)
        cilindro(L, m, s(0f), s(0.33f), 0.027f, mango, brillo = 0.6f); for (t in listOf(0.03f, 0.085f, 0.14f, 0.195f, 0.25f)) cilindro(L, m, s(t), s(t + 0.02f), 0.0295f, lerp(mango, C.TINTA, 0.4f), brillo = 0.5f)
        cilindro(L, m, s(0.3f), s(0.4f), 0.031f, K.LATON, brillo = 0.9f, dureza = 9f); cilindro(L, m, s(0.64f), s(0.68f), 0.029f, K.LATON, brillo = 0.9f, dureza = 9f)
        trazo(listOf(m.q(s(0.37f) + V3(0f, 0.034f, 0f)), m.q(s(0.31f) + V3(0f, 0.05f, 0f)), m.q(s(0.06f) + V3(0f, 0.055f, 0f))), L.liso(K.CROMO, V3(0.1f, 0.8f, -0.6f), 0.9f), 1.5f)
        for ((t, y, c) in listOf(Triple(0.355f, 0.052f, K.TRAPO_ROJO), Triple(0.44f, -0.045f, C.HIERRO_CLARO))) { val o = m.q(s(t) + V3(0f, y, -0.02f)); drawLine(L.c(K.LATON, FRENTE), m.q(s(t)), o, 1.6f); drawCircle(L.c(C.TINTA, FRENTE), 3.1f, o); drawCircle(L.liso(c, V3(0.2f, 0.5f, -0.85f), 0.6f), 2.5f, o); drawCircle(L.c(lerp(c, C.TINTA, 0.55f), FRENTE), 0.9f, o) }
        // La cabeza y la boquilla, vuelta hacia arriba y ennegrecida.
        val c = s(1f); val z = V3(0.33f, 0.272f, 0.035f); val med = c + (z - c) * 0.42f
        cilindro(L, m, s(0.93f), c + V3(0.008f, 0f, 0f), 0.026f, K.LATON, brillo = 0.9f, dureza = 9f); cilindro(L, m, c - V3(0f, 0.01f, 0f), med, 0.026f, K.LATON, brillo = 0.9f, dureza = 9f); cilindro(L, m, med, c + (z - c) * 0.84f, 0.022f, K.COBRE, rb = 0.016f, brillo = 1f, dureza = 8f); cilindro(L, m, c + (z - c) * 0.84f, z, 0.0145f, lerp(K.COBRE, C.TINTA, 0.7f), rb = 0.011f, brillo = 0.4f)
        // Las gafas de soldar, delante del ladrillo.
        val g = MarcoObjFrente(V3(2.13f, ObjetosFrente.ALTO, 6.13f), 0.25f, 3f, 0.35f); sombra(L, esquinas(g, -0.066f, 0.066f, 0f, 0.05f, -0.01f, 0.02f)); val cuero = lerp(C.OXIDO_HONDO, C.TINTA, 0.35f)
        val correa = listOf(g.q(0.062f, 0.028f, 0f), g.q(0.09f, 0.022f, 0.03f), g.q(0.08f, 0.012f, 0.07f), g.q(0.02f, 0.008f, 0.08f)); trazo(correa, L.c(C.TINTA, Y), 2.6f); trazo(correa, L.c(cuero, Y), 1.6f)
        conGrueso(L, g, listOf(Offset(-0.064f, 0.008f), Offset(-0.05f, 0f), Offset(-0.016f, 0.002f), Offset(-0.006f, 0.016f), Offset(0.006f, 0.016f), Offset(0.016f, 0.002f), Offset(0.05f, 0f), Offset(0.064f, 0.008f), Offset(0.064f, 0.044f), Offset(0.05f, 0.053f), Offset(-0.05f, 0.053f), Offset(-0.064f, 0.044f)), 0f, 0.02f, cuero, lerp(cuero, C.TINTA, 0.3f))
        for (x in listOf(-0.034f, 0.034f)) { val o = V3(x, 0.027f, 0f); cilindro(L, g, o, o + V3(0f, 0f, -0.012f), 0.0265f, K.CROMO, brillo = 0.9f, dureza = 7f); val h = PlanoObjFrente(g, o + V3(0f, 0f, -0.0125f), X, Y, FRENTE); drawPath(poligono(h.disco(0f, 0f, 0.0205f)), L.c(lerp(C.HIERRO, C.TINTA, 0.55f), g.n(FRENTE))); trazo(h.arco(0f, 0f, 0.0145f, 100f, 170f), lerp(L.colorBrillo, C.VIDRIO, 0.35f).copy(alpha = 0.85f), 1f) }
        nieve(L, listOf(m.q(0.13f, 0.117f, 0.03f), m.q(0.235f, 0.117f, 0.03f)), 2f); nieve(L, listOf(m.q(s(0.02f) + V3(0f, 0.029f, 0f)), m.q(s(0.28f) + V3(0f, 0.029f, 0f))), 1.8f); nieve(L, listOf(g.q(-0.05f, 0.054f, 0f), g.q(0.04f, 0.054f, 0f)), 1.6f)
        gotas(L, listOf(m.q(s(0.5f) + V3(0f, -0.026f, 0f)), m.q(s(0.2f) + V3(0f, -0.028f, 0f)), m.q(s(0.8f) + V3(0f, -0.026f, 0f))))
    }

    // ---------------------------------------------------------------- La chaqueta

    /**
     * La chaqueta de vuelo, de cuero gastado y cuello de borrego, colgada por la tirilla de un gancho en la esquina del banco:
     * entreabierta, con las mangas caídas, los puños y la cintura de punto y, por dentro, el bolsillo hondo con un papel que asoma.
     */
    fun DrawScope.chaqueta(L: LuzObjFrente) {
        val o = Offset(259f, 215f)
        fun q(x: Float, y: Float) = Offset(o.x + x, o.y + y)
        fun forma(ps: List<Offset>, cerrar: Boolean = true) = Path().apply { moveTo(q(ps[0].x, ps[0].y).x, q(ps[0].x, ps[0].y).y); var i = 1; while (i + 2 < ps.size) { val a = q(ps[i].x, ps[i].y); val b = q(ps[i + 1].x, ps[i + 1].y); val c = q(ps[i + 2].x, ps[i + 2].y); cubicTo(a.x, a.y, b.x, b.y, c.x, c.y); i += 3 }; if (cerrar) close() }
        fun n(x: Float, y: Float = 0.12f) = CamaraFrente.unidad(V3(x, y, -1f))
        val cuero = K.CUERO; val punto = lerp(C.OXIDO_HONDO, C.TINTA, 0.45f); val costura = lerp(L.c(cuero, n(0f)), C.TINTA, 0.5f)
        /** El color de una pieza de cuero, de su lado izquierdo al derecho. */
        fun rollo(c: Color, a: Float, b: Float, x0: Float, x1: Float) = Brush.horizontalGradient(listOf(L.c(c, n(a)), L.liso(c, n((a + b) / 2f + 0.15f), 0.25f, 8f), L.c(lerp(c, C.LADRILLO_CLARO, 0.12f), n(b))), q(x0, 0f).x, q(x1, 0f).x)
        // La sombra que deja en el banco.
        val bulto = forma(listOf(Offset(-9f, 1f), Offset(-16f, 5f), Offset(-22f, 14f), Offset(-23f, 26f), Offset(-23f, 34f), Offset(-21f, 40f), Offset(-15f, 44f), Offset(-6f, 47f), Offset(6f, 47f), Offset(14f, 45f), Offset(22f, 42f), Offset(24f, 32f), Offset(23f, 22f), Offset(21f, 10f), Offset(16f, 4f), Offset(9f, 1f)))
        translate(-3f, 2f) { drawPath(bulto, C.TINTA.copy(alpha = 0.45f), blendMode = BlendMode.Multiply) }
        // El forro y el bolsillo de dentro, con su papel.
        val forro = L.c(lerp(K.PETROLEO, C.HIERRO_CLARO, 0.35f), n(0f)); drawPath(forma(listOf(Offset(-7f, 4f), Offset(-6f, 16f), Offset(-6f, 30f), Offset(-6f, 42f), Offset(0f, 43f), Offset(6f, 43f), Offset(10f, 42f), Offset(9f, 30f), Offset(8f, 16f), Offset(7f, 4f))), forro)
        drawPath(poligono(listOf(q(1.6f, 18.4f), q(6f, 17.4f), q(6.4f, 24f), q(2f, 24f))), L.c(K.PAPEL, n(0.2f))); drawPath(poligono(listOf(q(0.6f, 21.6f), q(8f, 21f), q(8.2f, 32f), q(1f, 32f))), L.c(lerp(K.PETROLEO, C.TINTA, 0.25f), n(0f))); drawLine(L.c(C.AMBAR, n(0.2f)), q(0.6f, 21.6f), q(8f, 21f), 0.8f)
        // Las mangas, por detrás de los delanteros.
        drawPath(forma(listOf(Offset(-13f, 6.5f), Offset(-19f, 9f), Offset(-22f, 16f), Offset(-22.4f, 24f), Offset(-22.8f, 30f), Offset(-21.6f, 34f), Offset(-20.6f, 38f), Offset(-18.4f, 39f), Offset(-16f, 39f), Offset(-13.8f, 38f), Offset(-14f, 30f), Offset(-13f, 22f), Offset(-12f, 14f))), rollo(cuero, -0.9f, 0.2f, -22f, -13f))
        drawPath(forma(listOf(Offset(13f, 6.5f), Offset(19f, 9f), Offset(21.6f, 15f), Offset(22f, 23f), Offset(22.6f, 29f), Offset(23f, 33f), Offset(22f, 38f), Offset(20f, 39.6f), Offset(17f, 39.6f), Offset(15f, 38f), Offset(14.8f, 30f), Offset(13.6f, 22f), Offset(12.6f, 14f))), rollo(cuero, -0.2f, 1f, 13f, 22f))
        for ((ps, a) in listOf(listOf(Offset(-20.8f, 37.4f), Offset(-13.6f, 37.4f), Offset(-14f, 42.4f), Offset(-20f, 42.6f)) to -0.4f, listOf(Offset(14.8f, 37.6f), Offset(22.2f, 37.4f), Offset(21.6f, 42.6f), Offset(15.4f, 43f)) to 0.4f)) { drawPath(poligono(ps.map { q(it.x, it.y) }), L.c(punto, n(a))); for (i in 1..3) { val t = i / 4f; val h = ps[0] + (ps[1] - ps[0]) * t; val j = ps[3] + (ps[2] - ps[3]) * t; drawLine(L.c(lerp(punto, C.HUESO_VIEJO, 0.25f), n(a)), q(h.x, h.y + 0.8f), q(j.x, j.y - 0.6f), 0.6f) } }
        // Los dos delanteros.
        val izq = forma(listOf(Offset(-6f, 3f), Offset(-10f, 4f), Offset(-13f, 5.6f), Offset(-14.6f, 8f), Offset(-14.4f, 18f), Offset(-14.6f, 30f), Offset(-14f, 40f), Offset(-10f, 41f), Offset(-6f, 41.4f), Offset(-2.4f, 41.4f), Offset(-2.2f, 30f), Offset(-3f, 16f), Offset(-5f, 6f))); val der = forma(listOf(Offset(6f, 3f), Offset(10f, 4f), Offset(13f, 5.6f), Offset(14.6f, 8f), Offset(14.2f, 18f), Offset(15f, 30f), Offset(14.6f, 40f), Offset(12f, 41f), Offset(10f, 41.6f), Offset(7.4f, 41.6f), Offset(8f, 30f), Offset(6.6f, 16f), Offset(5f, 6f)))
        drawPath(izq, rollo(cuero, -0.7f, 0.35f, -14.6f, -2.4f)); drawPath(der, rollo(cuero, -0.2f, 0.9f, 6f, 15f))
        // Las cinturas de punto, los cierres, los bolsillos y las costuras.
        for ((x0, x1, a) in listOf(Triple(-14.2f, -2.2f, -0.2f), Triple(7.2f, 14.8f, 0.4f))) { drawPath(poligono(q(x0, 40f), q(x1, 41.2f), q(x1 - 0.2f, 46f), q(x0 + 0.8f, 45f)), L.c(punto, n(a))); var x = x0 + 1.6f; while (x < x1 - 0.6f) { drawLine(L.c(lerp(punto, C.HUESO_VIEJO, 0.25f), n(a)), q(x, 41.4f), q(x, 45f), 0.6f); x += 1.9f } }
        val cierre = L.liso(K.CROMO, n(0.3f), 0.6f); drawPath(forma(listOf(Offset(-5f, 7f), Offset(-3f, 16f), Offset(-2.2f, 30f), Offset(-2.4f, 45.6f)), false), cierre, style = Stroke(1.1f)); drawPath(forma(listOf(Offset(5f, 7f), Offset(6.6f, 16f), Offset(8f, 30f), Offset(7.4f, 45.6f)), false), cierre, style = Stroke(1.1f))
        for (r in listOf(listOf(Offset(-12.6f, 28f), Offset(-6.6f, 31.6f)), listOf(Offset(10.4f, 31f), Offset(13.6f, 28.4f)))) { drawLine(costura, q(r[0].x, r[0].y), q(r[1].x, r[1].y), 1.3f, StrokeCap.Round); drawLine(L.c(lerp(cuero, C.HUESO_VIEJO, 0.35f), n(0f, 0.6f)), q(r[0].x, r[0].y + 1f), q(r[1].x, r[1].y + 1f), 0.6f, StrokeCap.Round) }
        drawPath(forma(listOf(Offset(-14.6f, 8f), Offset(-12f, 13f), Offset(-12.6f, 22f), Offset(-13.4f, 27f)), false), costura, style = Stroke(0.9f)); drawPath(forma(listOf(Offset(14.6f, 8f), Offset(12.4f, 13f), Offset(13f, 22f), Offset(14f, 27f)), false), costura, style = Stroke(0.9f)); drawLine(costura, q(-13.6f, 17f), q(-3.4f, 18f), 0.7f)
        // El cuero gastado: los codos, los hombros y los pliegues.
        val gasto = L.c(lerp(cuero, C.HUESO_VIEJO, 0.42f), n(0.2f, 0.4f)); for ((ps, a) in listOf(listOf(Offset(-20.6f, 24f), Offset(-18f, 25.6f), Offset(-16.6f, 25f), Offset(-15.4f, 23.4f)) to 0.8f, listOf(Offset(-20.4f, 27.4f), Offset(-18f, 29f), Offset(-16.6f, 28.4f), Offset(-15.4f, 27f)) to 0.6f, listOf(Offset(16f, 23f), Offset(17.6f, 25f), Offset(19.4f, 25f), Offset(20.8f, 23.6f)) to 0.9f, listOf(Offset(16.4f, 26.6f), Offset(18f, 28.4f), Offset(19.6f, 28f), Offset(21.2f, 27f)) to 0.7f, listOf(Offset(10f, 5.4f), Offset(13f, 6.4f), Offset(16f, 7.6f), Offset(18.4f, 10.6f)) to 0.9f, listOf(Offset(-10f, 5.4f), Offset(-13f, 6.4f), Offset(-16f, 7.6f), Offset(-18.4f, 10.6f)) to 0.55f, listOf(Offset(-9.6f, 20f), Offset(-9f, 26f), Offset(-9.6f, 33f), Offset(-8.6f, 38f)) to 0.35f)) drawPath(forma(ps, false), gasto.copy(alpha = a), style = Stroke(1f, cap = StrokeCap.Round))
        // De noche: el filo cálido de la lámpara, por la derecha, y el frío del reflector, por la izquierda.
        if (L.v.noche > 0.05f) {
            val calido = C.VENTANA.copy(alpha = 0.75f * L.lampara); val frio = lerp(L.v.l.bajo, C.HUESO, 0.35f).copy(alpha = 0.5f * L.v.noche)
            for (ps in listOf(listOf(Offset(12.6f, 6.4f), Offset(19f, 8.6f), Offset(21.2f, 15f), Offset(21.5f, 23f), Offset(22f, 29f), Offset(22.4f, 33f), Offset(21.6f, 37.6f)), listOf(Offset(14f, 9f), Offset(13.6f, 18f), Offset(14.4f, 30f), Offset(14f, 39.6f)))) drawPath(forma(ps, false), calido, style = Stroke(1.3f, cap = StrokeCap.Round))
            drawPath(forma(listOf(Offset(-12.6f, 6.4f), Offset(-18.6f, 8.8f), Offset(-21.6f, 16f), Offset(-21.9f, 24f), Offset(-22.2f, 30f), Offset(-21.2f, 34f), Offset(-20.4f, 37.4f)), false), frio, style = Stroke(1.1f, cap = StrokeCap.Round))
        }
        // El parche del pecho.
        drawCircle(L.c(C.HUESO, n(0f)), 3f, q(-9f, 13f)); drawCircle(L.c(K.PETROLEO, n(0f)), 2.3f, q(-9f, 13f)); drawLine(L.c(C.AMBAR, n(0f)), q(-10.4f, 14.2f), q(-7.6f, 11.8f), 1f)
        // El cuello de borrego: dos solapas anchas y macizas, de borde rizado, con su sombra debajo.
        val sol = listOf(Offset(-1f, -3f), Offset(-4.6f, -3f), Offset(-8.4f, -1.4f), Offset(-11.4f, 1.6f), Offset(-13f, 5.4f), Offset(-12.8f, 9.6f), Offset(-10.6f, 13f), Offset(-7.4f, 14f), Offset(-5f, 11.4f), Offset(-3.6f, 7.8f), Offset(-1.6f, 4.6f)); val sol2 = sol.map { Offset(-it.x * 0.98f, it.y * 0.97f) }
        for (s in listOf(sol, sol2)) drawPath(poligono(s.map { q(it.x, it.y + 2f) }), C.TINTA.copy(alpha = 0.4f), style = Stroke(3.4f, join = StrokeJoin.Round))
        drawPath(poligono(listOf(q(-5f, -2.4f), q(5f, -2.4f), q(3.4f, 5.6f), q(0f, 7.4f), q(-3.4f, 5.6f))), L.c(lerp(K.BORREGO, C.OXIDO_HONDO, 0.45f), n(0f)))
        for ((s, a) in listOf(sol to -0.25f, sol2 to 0.6f)) {
            val lado = if (s === sol) -1f else 1f; val base = L.c(K.BORREGO, n(a, 0.35f)); val hondo = lerp(base, L.c(C.OXIDO_HONDO, n(a)), 0.38f); val claro = L.c(lerp(K.BORREGO, Color.White, 0.4f), n(a + 0.3f, 0.8f))
            for ((i, z) in s.withIndex()) { drawCircle(base, 1.5f, q(z.x, z.y)); val h = s[(i + 1) % s.size]; if (i < s.size - 1) drawCircle(base, 1.4f, q((z.x + h.x) / 2f, (z.y + h.y) / 2f)) }
            drawPath(poligono(s.map { q(it.x, it.y) }), Brush.linearGradient(listOf(claro, base, hondo), q(7f * lado, -3f), q(7f * lado, 15f)))
            for ((x, y, k) in listOf(Triple(4.2f, 0.4f, 0), Triple(7.4f, 1.4f, 1), Triple(9.8f, 4.4f, 0), Triple(6f, 4.4f, 1), Triple(8f, 7.4f, 0), Triple(10.8f, 8.4f, 1), Triple(6f, 8.6f, 0), Triple(8.2f, 11f, 1), Triple(3.4f, 3.4f, 0))) { val o = q(x * lado, y); drawArc(if (k == 0) hondo else claro, 190f, 200f, false, o - Offset(1.4f, 1.1f), Size(2.8f, 2.2f), style = Stroke(0.8f, cap = StrokeCap.Round)) }
        }
        // La tirilla y el gancho del canto.
        trazo(listOf(q(-2f, -1.4f), q(-1.4f, -4f), q(1.4f, -4f), q(2f, -1.4f)), costura, 1.2f); val hierro = L.liso(K.CROMO, V3(0.2f, 0.6f, -0.75f), 0.8f); trazo(listOf(q(0f, -5.6f), q(0f, -2.6f), q(1.8f, -2.2f)), C.TINTA.copy(alpha = 0.7f), 2.4f); trazo(listOf(q(0f, -5.6f), q(0f, -2.6f), q(1.8f, -2.2f)), hierro, 1.3f)
        nieve(L, listOf(q(-9.6f, -0.4f), q(-5f, -2.8f), q(-3f, -2.6f)), 2.2f); nieve(L, listOf(q(4f, -2.8f), q(8.6f, -1f), q(10.4f, 1f)), 2.2f); nieve(L, listOf(q(-18.4f, 8.4f), q(-15f, 6.4f), q(-13.4f, 5.8f)), 2f); nieve(L, listOf(q(14f, 5.8f), q(17f, 7.4f), q(19.4f, 10f)), 2f)
        gotas(L, listOf(q(-17f, 42.6f), q(-9f, 45.6f), q(11f, 46f), q(18.6f, 42.8f)), 3f)
        if (L.mojado > 0.5f) for ((x, y) in listOf(-17.6f to 14f, 17.4f to 13f, 11.4f to 20f)) brillo(L, q(x, y), 0.7f, 3.4f, 0.5f)
    }
}
