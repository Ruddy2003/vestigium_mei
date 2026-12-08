package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_FRENTE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.SOLAR_Z
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.derecha
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.trazo
import io.github.ruddy2003.vestigium.ui.escenas.EscenaNouveau.Senal
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.sin

/**
 * La calle de la Exposición de 1900 (el estado `exposicion`, del 14 abr al 11 nov 2029) **[Diseño propio]**: la misma
 * calle con **banderolas** de lado a lado (una guirnalda de gallardetes de la casa del taller al farol de la valla), una
 * oriflama larga en la medianera y dos banderas cruzadas sobre el café; **la torre**, muy lejos al final de la calle,
 * delgada y oscura y chica (no más de 20 de alto: el cuento la deja «solo de lejos» y la guía prohíbe «la torre en todo»,
 * así que sale solo el año en que es noticia); y, de noche hasta las 23:00, **el resplandor del oeste**, «como un amanecer
 * equivocado». La noche de la electricidad, más fuerte, de colores, con los haces de los reflectores. Aquí sí entra el
 * rojo: en las banderas. El día del cierre, la guirnalda descolgada.
 */
internal object FeriaNouveau {
    private val C = ColorNouveau

    /** La torre, en el lienzo: el eje, el pie (tapado por los tejados) y el alto (lo que asoma no pasa de 20). */
    private const val TORRE_X = 165f
    private const val TORRE_PIE = 97f
    private const val TORRE_ALTO = 22f

    /** Los colores de las banderas: el rojo, el oro, el azul de Prusia y el crema. */
    private val TELAS = listOf(C.ROJO, C.AMARILLO, C.PRUSIA, C.PAPEL, C.ROJO, C.PRUSIA, C.AMARILLO, C.PAPEL)

    // ---------------------------------------------------------------- Al oeste, detrás de los tejados

    /** El resplandor de la Exposición, los reflectores de la noche de la electricidad y la torre: detrás de los tejados del oeste. */
    fun DrawScope.alOeste(v: MiradaNouveau) {
        resplandor(v)
        if (v.feria) torre(v)
    }

    /**
     * El resplandor: un cielo rosado y oro sobre los tejados del oeste, mucho más ancho que el de los bulevares; la noche de
     * la electricidad, con manchas verdes y lilas (las cinco mil lámparas de colores) y dos haces que cruzan el cielo.
     */
    private fun DrawScope.resplandor(v: MiradaNouveau) {
        val k = v.resplandor; if (k <= 0.02f) return
        val claro = 1f - 0.55f * v.niebla
        mancha(Offset(TORRE_X, 90f), 92f, 50f, Color(0xFFE89A8C), (0.32f * k * claro).coerceAtMost(0.5f))
        mancha(Offset(TORRE_X + 4f, 98f), 54f, 20f, Color(0xFFF8DCA8), (0.45f * k * claro).coerceAtMost(0.62f))
        if (!v.hay(Senal.REFLECTORES)) return
        // La noche de la electricidad: las nubes, encendidas por debajo, y los colores del palacio donde se ve el cielo (en
        // la boca de la calle y por encima del plátano, lejos de los astros).
        mancha(Offset(185f, 22f), 120f, 34f, Color(0xFFF0B49C), (0.22f + 0.3f * v.l.nublado) * k * claro)
        mancha(Offset(152f, 70f), 30f, 26f, Color(0xFF9ED8B4), 0.38f * claro)
        mancha(Offset(200f, 14f), 46f, 16f, Color(0xFFC0A6EC), 0.34f * claro)
        // Los haces: dos cuñas pálidas que salen de lo alto de la torre y se abren hacia arriba, una por la boca de la calle
        // y otra por encima del plátano (lejos de los astros).
        val o = Offset(TORRE_X, TORRE_PIE - TORRE_ALTO + 1f)
        for ((x1, a) in listOf(136f to 0.55f, 238f to 0.45f)) {
            val haz = poligono(o, Offset(x1 - 10f, -4f), Offset(x1 + 10f, -4f))
            drawPath(haz, Brush.verticalGradient(0f to Color(0xFFFFF0C8).nv(0f), 0.5f to Color(0xFFFFF0C8).nv(0.5f * a * claro), 1f to Color(0xFFFFF0C8).nv(a * claro), startY = -4f, endY = o.y))
        }
    }

    /**
     * La torre, del color del aire de lejos pero más oscura (la vara de la guía: «delgada y oscura»): las cuatro patas que se
     * abren abajo, los dos pisos y la aguja. De noche, encendida en sus pisos con una fila de puntos de oro y el faro arriba.
     */
    private fun DrawScope.torre(v: MiradaNouveau) {
        val x = TORRE_X; val y0 = TORRE_PIE; val h = TORRE_ALTO
        // El perfil de un lado (ancho a cada fracción de alto), cóncavo como el de la torre.
        val perfil = listOf(0f to 4.6f, 0.19f to 2.5f, 0.38f to 1.45f, 0.62f to 0.75f, 0.9f to 0.32f, 0.95f to 0.2f, 1f to 0.06f)
        val izq = perfil.map { (f, w) -> Offset(x - w, y0 - f * h) }
        val der = perfil.reversed().map { (f, w) -> Offset(x + w, y0 - f * h) }
        val oscura = lerp(lerp(C.NOCHE, C.PIZARRA, 0.35f * v.dia), v.l.bruma, 0.22f + 0.2f * v.dia)
        val alfa = if (v.niebla > 0.5f) 0.25f else if (v.mojado > 0.9f) 0.6f else 0.92f
        drawPath(poligono(izq + der), oscura.nv(alfa))
        // El hueco entre las patas, de abajo (casi siempre detrás de los tejados).
        drawPath(poligono(Offset(x - 3f, y0), Offset(x, y0 - 2.6f), Offset(x + 3f, y0)), lerp(v.l.bruma, v.l.bajo, 0.5f).nv(alfa))
        // Los pisos: una raya más clara (de día) o una fila de luces (de noche).
        val noche = (v.noche - 0.4f) / 0.4f
        for ((f, w) in listOf(0.19f to 2.7f, 0.38f to 1.6f, 0.9f to 0.45f)) {
            val y = y0 - f * h
            if (noche > 0.05f) drawLine(C.GAS.nv(0.85f * noche.coerceAtMost(1f) * alfa), Offset(x - w, y), Offset(x + w, y), 0.7f)
            else drawLine(lerp(oscura, v.l.tono(Color.White), 0.25f).nv(0.7f * alfa), Offset(x - w, y), Offset(x + w, y), 0.5f)
        }
        if (noche > 0.05f) {
            val faro = Offset(x, y0 - h + 0.5f)
            mancha(faro, 3.5f, 3.5f, C.GAS, 0.5f * noche.coerceAtMost(1f) * alfa)
            drawCircle(lerp(C.GAS, Color.White, 0.5f).nv(noche.coerceAtMost(1f) * alfa), 0.9f, faro)
        }
    }

    // ---------------------------------------------------------------- En las casas de más allá del solar

    /** La oriflama larga, roja con su faja de oro, colgada de lo alto de la medianera; y dos banderas cruzadas sobre el café. */
    fun DrawScope.enLasCasas(v: MiradaNouveau) {
        if (!v.hay(Senal.BANDEROLAS)) return
        val z = SOLAR_Z - 0.1f; val lejos = CamaraNouveau.lejos(z)
        fun tela(c: Color) = v.cara(c, N_FRENTE, lejos)
        // La oriflama: cuelga de un palo en el remate de la medianera y acaba en dos puntas.
        val x0 = 7.2f; val x1 = 8.3f; val y1 = 15.4f; val y0 = 9.2f
        drawLine(lerp(C.HIERRO_OSC, v.l.bruma, 0.3f), p(x0 - 0.3f, y1 + 0.15f, z), p(x1 + 0.3f, y1 + 0.15f, z), 1.1f, StrokeCap.Round)
        drawPath(trazo(V3(x0, y1, z), V3(x1, y1, z), V3(x1, y0, z), V3((x0 + x1) / 2f, y0 + 0.9f, z), V3(x0, y0, z)), tela(C.ROJO))
        drawPath(trazo(V3(x0 + 0.38f, y1, z), V3(x1 - 0.38f, y1, z), V3(x1 - 0.38f, y0 + 0.7f, z), V3(x0 + 0.38f, y0 + 0.7f, z)), tela(C.AMARILLO))
        drawPath(trazo(V3(x0, y1, z), V3(x1, y1, z), V3(x1, y1 - 0.5f, z), V3(x0, y1 - 0.5f, z)), lerp(tela(C.ROJO), C.NOCHE, 0.3f).nv(0.6f))
        // Las dos banderas cruzadas sobre la puerta del café, en sus astas.
        val ox = derecha(z) + 1.7f; val oy = 4.3f
        for ((i, lado) in listOf(-1f, 1f).withIndex()) {
            val punta = V3(ox + lado * 1.5f, oy + 1.5f, z - 0.4f)
            drawLine(lerp(C.TRONCO, v.l.bruma, 0.3f), p(ox, oy, z), p(punta), 0.9f)
            val a = V3(punta.x - lado * 0.1f, punta.y - 0.1f, punta.z); val b = V3(a.x - lado * 0.55f, a.y - 0.55f, a.z)
            val colgada = 0.95f
            val franjas = if (i == 0) listOf(C.PRUSIA, C.PAPEL, C.ROJO) else listOf(C.AMARILLO, C.ROJO, C.AMARILLO)
            for ((j, c) in franjas.withIndex()) {
                val t0 = j / 3f; val t1 = (j + 1) / 3f
                fun en(t: Float, abajo: Float) = V3(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t - abajo, a.z)
                drawPath(trazo(en(t0, 0f), en(t1, 0f), en(t1, colgada), en(t0, colgada)), tela(c))
            }
        }
    }

    // ---------------------------------------------------------------- De lado a lado de la calle

    /** Las puntas de la guirnalda (x, y, z): en la casa del taller, bajo el balcón; en el farol de la valla. */
    private val DESDE = V3(-2.12f, 5.4f, 9.0f)
    private val HASTA = V3(VallaNouveau.FAROL.x, 3.7f, VallaNouveau.FAROL.y)

    /**
     * La guirnalda de gallardetes de lado a lado de la calle, de la casa del taller al farol de la valla, con su comba; los
     * gallardetes, de colores, con su cara de luz y su cara de sombra según se vuelven.
     */
    fun DrawScope.guirnalda(v: MiradaNouveau) {
        if (!v.hay(Senal.BANDEROLAS)) return
        val n = 13
        fun en(t: Float) = V3(DESDE.x + (HASTA.x - DESDE.x) * t, DESDE.y + (HASTA.y - DESDE.y) * t - 0.75f * 4f * t * (1f - t), DESDE.z + (HASTA.z - DESDE.z) * t)
        val cuerda = lerp(C.TRONCO, v.l.bruma, 0.2f)
        drawPath(Path().apply { for (i in 0..24) { val q = p(en(i / 24f)); if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y) } }, cuerda.nv(0.85f), style = Stroke(0.7f))
        for (i in 0 until n) {
            val t0 = (i + 0.15f) / n; val t1 = (i + 0.85f) / n
            val a = en(t0); val b = en(t1); val m = en((t0 + t1) / 2f)
            val punta = V3(m.x, m.y - 0.5f, m.z)
            // Cada uno se vuelve un poco: unos dan la cara a la luz y otros no. De noche, les queda su color donde les llega
            // el gas: entero junto al farol de la valla, un resto en el resto de la cuerda.
            val gira = sin(i * 2.1f)
            val cerca = (1f - kotlin.math.hypot(m.x - HASTA.x, m.z - HASTA.z) / 4.5f).coerceIn(0f, 1f)
            val tela = v.cara(TELAS[i % TELAS.size], V3(0.3f * gira, 0.1f, -0.95f), CamaraNouveau.lejos(m.z), v.gas * (0.3f + 0.65f * cerca))
            drawPath(poligono(p(a), p(b), p(punta)), tela)
            drawLine(lerp(tela, C.NOCHE, 0.25f).nv(0.5f), p(b), p(punta), 0.5f)
        }
    }

    /** El día del cierre: la guirnalda desatada del farol, que cuelga a plomo de la casa del taller con sus gallardetes. */
    fun DrawScope.caida(v: MiradaNouveau) {
        if (!v.hay(Senal.BANDEROLA_CAIDA)) return
        val cuerda = lerp(C.TRONCO, v.l.bruma, 0.2f)
        val arriba = DESDE; val abajo = V3(DESDE.x + 0.15f, 0.9f, DESDE.z - 0.2f)
        fun en(t: Float) = V3(arriba.x + (abajo.x - arriba.x) * t + 0.1f * sin(t * 6f), arriba.y + (abajo.y - arriba.y) * t, arriba.z + (abajo.z - arriba.z) * t)
        drawPath(Path().apply { for (i in 0..16) { val q = p(en(i / 16f)); if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y) } }, cuerda.nv(0.85f), style = Stroke(0.7f))
        for (i in 0 until 8) {
            val q = en((i + 0.5f) / 8.5f); val k = CamaraNouveau.k(q.z)
            val c = p(q); val lado = if (i % 2 == 0) 1f else -1f
            val tela = v.cara(TELAS[i % TELAS.size], V3(0.3f * lado, 0f, -0.95f), CamaraNouveau.lejos(q.z), 0.3f * v.gas)
            drawPath(poligono(Offset(c.x, c.y - 0.15f * k), Offset(c.x, c.y + 0.2f * k), Offset(c.x + lado * 0.42f * k, c.y + 0.12f * k)), tela)
        }
    }
}
