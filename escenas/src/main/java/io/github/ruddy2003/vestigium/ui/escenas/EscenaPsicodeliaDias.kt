package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.FACHADA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.calle
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.pie
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.suelo
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.trazo
import io.github.ruddy2003.vestigium.ui.escenas.FormasPsicodelia.caja
import io.github.ruddy2003.vestigium.ui.escenas.FormasPsicodelia.trozo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.banderines
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cuerda
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.haloDeBruma
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * Lo que el cuento cambia un día en la calle ([EscenaPsicodelia.senales]) y no es parte de una casa: la radio en la repisa de David, la luz
 * negra de su cuarto, las cajas de la mudanza, el andamio de los pintores, los banderines camino del parque y las luces de
 * fiesta. Nunca personas.
 */
internal object DiasPsicodelia {
    private val C = ColorPsicodelia
    private val CARTON = Color(0xFFC09A68)

    /** La radio de pilas, en la repisa de la ventana de David, con la antena fuera. Va algo más grande que de verdad, para que se vea. */
    fun DrawScope.radio(v: VistaPsicodelia, w: ParedPsicodelia, y: Float) {
        val k = CamaraPsicodelia.k(w.en(0.6f, y).z); val q = p(w.en(0.66f, y - 0.1f)); val ancho = 0.95f * k; val alto = 0.6f * k; val en = w.en(0.6f, y)
        val cuerpo = if (v.tinta) C.MAGENTA else lerp(v.cara(C.PUERTA, w.n, en), Color(0xFFD0573A), 0.35f + 0.4f * v.noche)
        drawLine(if (v.tinta) C.PAPEL else v.cara(C.MOLDURA, w.n, en), q + Offset(ancho * 0.36f, -alto), q + Offset(ancho * 0.9f, -alto - 0.95f * k), 0.9f, StrokeCap.Round)
        drawRect(cuerpo, Offset(q.x - ancho / 2f, q.y - alto), Size(ancho, alto)); drawRect(if (v.tinta) C.PAPEL else v.cara(C.MOLDURA, w.n, en), Offset(q.x - ancho * 0.42f, q.y - alto * 0.86f), Size(ancho * 0.46f, alto * 0.7f))
        drawCircle(if (v.tinta) C.PAPEL else lerp(v.cara(C.MOLDURA, w.n, en), C.VENTANA, v.noche), alto * 0.24f, q + Offset(ancho * 0.28f, -alto * 0.55f))
        for (i in 0..2) drawLine(if (v.tinta) C.NEGRO else v.cara(C.TINTA, w.n, en), q + Offset(-ancho * 0.38f, -alto * (0.32f + 0.2f * i)), q + Offset(0f, -alto * (0.32f + 0.2f * i)), 0.5f)
    }

    /** La ventana de David con la luz negra encendida: el cuarto violeta y, dentro, un cartel de tinta fluorescente que brilla solo. */
    fun DrawScope.luzNegra(v: VistaPsicodelia, w: ParedPsicodelia, cara: Int, m: Float, y0: Float, y1: Float, marco: Color) {
        val mm = 0.17f / w.largo; val enciende = if (v.david) 0.35f + 0.65f * v.noche else 0.16f; val en = w.en(0.5f, y0)
        for ((u0, u1) in if (cara == 1) listOf(m to 0.47f, 0.53f to 1f - m) else listOf(m to 1f - m)) {
            trozo(v, w, u0 - mm, u1 + mm, y0 - 0.16f, y1 + 0.3f, marco); val vidrio = w.trozo(u0, u1, y0, y1)
            drawPath(vidrio, if (v.tinta) (if (v.david) C.ULTRAMAR else C.NEGRO) else lerp(v.cara(C.VIDRIO, w.n, en, enSombra = true), LUZ_NEGRA, enciende))
            trozo(v, w, u0, u1, (y0 + y1) / 2f - 0.05f, (y0 + y1) / 2f + 0.07f, marco)
        }
        if (cara != 1) return
        // El cartel, colgado detrás del vidrio, sobre terciopelo negro: un sol de anillos y su banda de letras.
        val k = CamaraPsicodelia.k(en.z); val q = p(w.en(0.29f, y0 + 1.15f)); val fuerza = (0.45f + 0.55f * enciende)
        drawPath(w.trozo(0.1f, 0.48f, y0, y1), if (v.tinta) C.NEGRO else Color(0xFF150C28))
        for (i in 0..2) drawPath(w.trozo(0.13f + 0.115f * i, 0.225f + 0.115f * i, y0 + 0.12f, y0 + 0.45f), if (v.tinta) C.PAPEL else lerp(v.l.tono(Color(0xFFFFB03A)), Color(0xFFFFB03A), fuerza))
        for ((r, c) in listOf(0.56f to Color(0xFFFF5FC0), 0.39f to Color(0xFFB9FF5A), 0.2f to Color(0xFFFFB03A))) drawCircle(if (v.tinta) (if (r == 0.39f) C.PAPEL else C.MAGENTA) else lerp(v.l.tono(c), c, fuerza), r * k, q)
        if (!v.tinta && v.david) haloDeBruma(p(w.en(0.5f, y0 + 0.9f)), 4.6f * k, 3.8f * k, LUZ_NEGRA, 0.2f + 1.1f * v.noche)
    }
    val LUZ_NEGRA = Color(0xFF8A56FF)

    /** Las cajas de la mudanza en la escalera de la casa y en la acera, con una lámpara de pie y un colchón enrollado. */
    fun DrawScope.cajasDeLaMudanza(v: VistaPsicodelia, h: CasaPsicodelia) {
        val b = h.base; val s = h.puerta
        fun carton(s0: Float, d0: Float, y: Float, a: Float, alto: Float, tono: Float = 0f) { val c = lerp(CARTON, C.CREMA, tono)
            caja(v, s0, s0 + a, d0, d0 + a * 0.8f, y, y + alto, c, tapa = lerp(c, C.MOLDURA, 0.35f)); val q = calle(s0 + a / 2f, d0 - 0.01f, y + alto / 2f)
            drawPath(trazo(calle(s0 + a * 0.42f, d0 - 0.01f, y), calle(s0 + a * 0.58f, d0 - 0.01f, y), calle(s0 + a * 0.58f, d0 - 0.01f, y + alto), calle(s0 + a * 0.42f, d0 - 0.01f, y + alto)), v.cara(lerp(c, C.MOLDURA, 0.5f), CamaraPsicodelia.N_FACHADA, q)) }
        // En los escalones, dos; en la acera, al pie, el montón.
        carton(s - 0.6f, FACHADA - 1.9f, b + 0.75f, 0.8f, 0.7f); carton(s - 0.1f, FACHADA - 2.6f, b + 0.3f, 0.75f, 0.6f, 0.3f)
        val d = FACHADA - 3.5f
        carton(s + 1.35f, d, suelo(s + 1.9f), 1.15f, 0.85f); carton(s + 1.5f, d + 0.05f, suelo(s + 1.9f) + 0.85f, 0.85f, 0.65f, 0.35f); carton(s + 2.75f, d - 0.1f, suelo(s + 3.2f), 0.95f, 0.75f, 0.15f)
        // El colchón enrollado y atado, de pie, y la lámpara con su pantalla.
        val x = s - 1.75f; val y = suelo(x); val en = calle(x, d, y + 0.7f); val k = CamaraPsicodelia.k(en.z); val q = p(x, d, y)
        with(FormasPsicodelia) { palo(v, q, q + Offset(0f, -1.35f * k), 0.75f * k, 0.72f * k, C.PERLA, en) }
        drawOval(v.cara(C.MOLDURA, CamaraPsicodelia.N_CIELO, en), Offset(q.x - 0.36f * k, q.y - 1.35f * k - 0.12f * k), Size(0.72f * k, 0.26f * k)); drawRect(v.cara(C.PUERTA, CamaraPsicodelia.N_FACHADA, en), Offset(q.x - 0.37f * k, q.y - 0.85f * k), Size(0.74f * k, 0.1f * k))
        val g = p(s + 4.2f, d, suelo(s + 4.2f)); val hierro = v.cara(C.TINTA, CamaraPsicodelia.N_FACHADA, en); drawLine(hierro, g, g + Offset(0f, -1.7f * k), 0.9f); drawLine(hierro, g + Offset(-0.25f * k, 0f), g + Offset(0.25f * k, 0f), 1.4f, StrokeCap.Round)
        drawPath(poligono(g + Offset(-0.2f * k, -2.1f * k), g + Offset(0.2f * k, -2.1f * k), g + Offset(0.38f * k, -1.55f * k), g + Offset(-0.38f * k, -1.55f * k)), v.cara(C.AMARILLO, CamaraPsicodelia.N_FACHADA, en))
    }

    /** El andamio de los pintores delante de la casa de la señora Petrakis: dos pisos de tablones, la escalera, los botes y la lona. */
    fun DrawScope.andamio(v: VistaPsicodelia, h: CasaPsicodelia) {
        val b = h.base; val d = FACHADA - 1.75f; val s0 = 4.9f; val s1 = 10.1f; val en = calle((s0 + s1) / 2f, d, b + 4f); val k = CamaraPsicodelia.k(en.z)
        val palo = v.cara(C.PINO, CamaraPsicodelia.N_FACHADA, en); val detras = v.cara(lerp(C.PINO, C.MADERA, 0.45f), CamaraPsicodelia.N_FACHADA, en, enSombra = true)
        // La lona en la acera.
        drawPath(poligono(pie(s0 - 0.8f, d - 0.9f), pie(s1 + 0.2f, d - 0.9f), pie(s1 + 0.3f, FACHADA - 0.3f), pie(s0 - 0.6f, FACHADA - 0.3f)), v.cara(C.MOLDURA, CamaraPsicodelia.N_CIELO, en, enSombra = false))
        for ((dd, c) in listOf(FACHADA - 1.2f to detras, d to palo)) for (s in listOf(s0, (s0 + s1) / 2f, s1)) drawLine(c, p(s, dd, suelo(s)), p(s, dd, b + 7.9f), 0.11f * k, StrokeCap.Round)
        for (y in listOf(b + 1.9f, b + 7.4f)) drawLine(palo, p(s0, d, y), p(s1, d, y), 0.08f * k)
        drawLine(palo, p(s0, d, b + 0.2f), p((s0 + s1) / 2f, d, b + 4.2f), 0.08f * k); drawLine(palo, p((s0 + s1) / 2f, d, b + 4.2f), p(s1, d, b + 0.4f), 0.08f * k)
        // Los tablones, por debajo de las ventanas de cada piso, y lo que hay encima.
        for (y in listOf(b + 1.35f, b + 4.5f)) caja(v, s0 - 0.5f, s1 + 0.4f, d - 0.1f, FACHADA - 1.1f, y, y + 0.14f, C.PINO, tapa = C.GASTADO)
        for ((s, y, c) in listOf(Triple(6f, b + 4.64f, C.TURQUESA), Triple(6.7f, b + 4.64f, C.AMARILLO), Triple(9.3f, b + 1.49f, C.TURQUESA), Triple(8.5f, b + 1.49f, C.TURQUESA))) {
            val q = p(s, d, y); val r = 0.24f * k; val t = calle(s, d, y); drawRect(v.cara(C.PERLA, CamaraPsicodelia.N_FACHADA, t), Offset(q.x - r, q.y - 2f * r), Size(2f * r, 2f * r)); drawRect(if (v.tinta) C.PAPEL else v.cara(c, CamaraPsicodelia.N_FACHADA, t), Offset(q.x - r, q.y - 2f * r), Size(2f * r, 0.75f * r))
        }
        // La escalera de mano, apoyada en la esquina de la casa.
        val a = p(3f, FACHADA - 2.9f, suelo(3f)); val z = p(3.1f, FACHADA - 0.4f, b + 8.6f); val ancho = Offset(0.46f * k, 0f)
        drawLine(palo, a, z, 0.1f * k, StrokeCap.Round); drawLine(palo, a + ancho, z + ancho * 0.8f, 0.1f * k, StrokeCap.Round); for (i in 1..13) { val t = i / 14f; drawLine(palo, a + (z - a) * t, a + (z - a) * t + ancho * (1f - 0.2f * t), 0.07f * k) }
    }

    /** Camino del parque: dos cuerdas de banderines, del poste a los tejados, y flores en la baranda y en la calle. */
    fun DrawScope.camino(v: VistaPsicodelia, poste: Offset) {
        val colores = if (v.tinta) listOf(C.PAPEL, C.MAGENTA, C.BERMELLON, C.ULTRAMAR) else listOf(C.PUERTA, C.AMARILLO, C.MOLDURA, C.TURQUESA, C.OCRE)
        val l = v.l; val h = CasasPsicodelia.FILA[2]; val a = p(h.s0 + 0.4f, FACHADA - 0.7f, h.base + h.cornisa + 0.2f); val b = p(CasasPsicodelia.LAVANDERIA.s1 - 0.6f, FACHADA - 0.5f, CasasPsicodelia.LAVANDERIA.base + 8.3f)
        if (v.tinta) { for ((q, r, c) in listOf(Triple(poste, a, 12f), Triple(b, poste + Offset(0f, 26f), 4f))) { val ps = cuerda(q, r, c, 24); for (i in 0 until 12) drawPath(poligono(ps[2 * i], ps[2 * i + 1], (ps[2 * i] + ps[2 * i + 1]) / 2f + Offset(0f, 8f)), colores[i % 4]) } }
        else { banderines(l, poste, a, 12f, colores, 7.5f); banderines(l, poste + Offset(-2f, 20f), p(CasasPsicodelia.TIENDA_1 - 2f, FACHADA, suelo(CasasPsicodelia.TIENDA_0) + 7f), 5f, colores, 6f) }
        flores(v)
    }

    /** Ramos atados a la baranda y flores sueltas en la calzada, calle abajo. */
    private fun DrawScope.flores(v: VistaPsicodelia) {
        val az = Azar(Semilla.de("psicodelia", "flores")); val tonos = if (v.tinta) listOf(C.PAPEL, C.MAGENTA, C.BERMELLON) else listOf(C.MOLDURA, C.AMARILLO, Color(0xFFD88A78), C.MOLDURA)
        repeat(34) { val q = pie(az.entre(4f, 30f), az.entre(6f, 11.5f)); val r = az.entre(0.7f, 1.7f); drawOval(if (v.tinta) tonos[it % 3] else v.l.tono(tonos[it % 4]), Offset(q.x - r, q.y - r * 0.5f), Size(2f * r, r)) }
    }

    /** Las flores del pilar y de la baranda del rellano: un ramo de margaritas, grande. */
    fun DrawScope.ramo(v: VistaPsicodelia, c: Offset, r: Float) {
        val az = Azar(Semilla.de("psicodelia", "ramo")); fun t(q: Color) = if (v.tinta) q else v.cara(q, CamaraPsicodelia.N_FACHADA, calle(2f, 3f, 1.8f))
        repeat(16) { val q = c + Offset(az.entre(-1f, 1f) * r * 1.2f, az.entre(-0.8f, 0.9f) * r); drawOval(t(if (v.tinta) C.ULTRAMAR else Color(0xFF5B6E45)), Offset(q.x - r * 0.4f, q.y - r * 0.2f), Size(r * 0.8f, r * 0.4f)) }
        for (i in 0..6) { val g = i * 2.4f; val q = c + Offset(kotlin.math.cos(g), kotlin.math.sin(g) * 0.75f) * (r * (0.25f + 0.11f * i)); val petalos = r * 0.34f
            for (j in 0..5) { val a = j * 1.047f + i; drawCircle(t(if (v.tinta) C.PAPEL else if (i % 3 == 1) C.AMARILLO else C.MOLDURA), petalos * 0.5f, q + Offset(kotlin.math.cos(a), kotlin.math.sin(a)) * petalos * 0.7f) }
            drawCircle(t(if (v.tinta) C.BERMELLON else C.OCRE), petalos * 0.42f, q) }
    }

    /** Las luces de las fiestas de invierno: una guirnalda de bombillas por el frontón, la cornisa de la casa de al lado y el toldo de la esquina. */
    fun DrawScope.lucesDeFiesta(v: VistaPsicodelia) {
        val tonos = if (v.tinta) listOf(C.PAPEL, C.BERMELLON, C.MAGENTA, C.ULTRAMAR) else listOf(Color(0xFFFFD27A), Color(0xFFF0705A), Color(0xFF7FC6A0), Color(0xFF7FA8E8)); val noche = v.noche
        val h = CasasPsicodelia.PETRAKIS; val o = CasasPsicodelia.FILA[1]; val t = CasasPsicodelia.FILA[2]; val e = CasasPsicodelia.LAVANDERIA; val d = FACHADA - 0.9f
        val tramos = listOf(p(h.s0 - 0.4f, d, h.base + h.cornisa + 0.3f) to p(h.medio, d, h.base + h.alto), p(h.medio, d, h.base + h.alto) to p(h.s1 + 0.4f, d, h.base + h.cornisa + 0.3f),
            p(o.s0, d, o.base + o.alto) to p(o.s1, d, o.base + o.alto), p(t.s0, d, t.base + t.cornisa) to p(t.s1, d, t.base + t.cornisa), p(e.s0, d, e.base + 4.5f) to p(e.s1, d, e.base + 4.5f))
        for ((j, tr) in tramos.withIndex()) { val (a, b) = tr; val n = ((b - a).getDistance() / 6.5f).toInt().coerceAtLeast(3)
            for (i in 0..n) { val q = a + (b - a) * (i / n.toFloat()) + Offset(0f, if (i % 2 == 0) 0.6f else 1.6f); val c = tonos[(i + j) % 4]
                if (noche > 0.2f && !v.tinta) haloDeBruma(q, 5f, 5f, c, 0.55f * noche); drawCircle(if (v.tinta) c else lerp(v.l.tono(c), lerp(c, Color.White, 0.3f), noche), if (j < 2) 1.5f else 1.2f, q) } }
    }
}
