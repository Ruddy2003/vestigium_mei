package io.github.ruddy2003.vestigium.ui.biblioteca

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
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaGotico as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import kotlin.math.sqrt

/** Un polígono cerrado por sus esquinas ya puestas en el lienzo. */
private fun Path.caraGotico(o: List<Offset>): Path {
    moveTo(o[0].x, o[0].y)
    for (i in 1 until o.size) lineTo(o[i].x, o[i].y)
    close()
    return this
}

/**
 * Los caminos del libro de horas, armados una vez por tamaño y grueso: las caras de las dos tapas y sus cantos, el bloque de los
 * folios (la cabeza y el canto de delante, dorados, con las rayas de las hojas y el cincelado de puntos), el lomo redondo con sus
 * nervios, las cuatro cantoneras caladas, el bullón, la etiqueta, los broches y el folio iluminado que asoma de la cabeza.
 * [g] es el grueso del bloque; [n], cuántas rayas de hojas lleva.
 */
private class FormasLibroGotico(s: SitioLibretaGotico, val g: Float, val n: Int) {
    val t = s.tapa
    val U = s.U
    private val sesgo = s.sesgo
    private val dir = s.dir
    /** El grueso de cada tapa, lo hondo del libro entero y lo que las tapas vuelan sobre el bloque (la ceja). */
    val tabla = 2.4f * U
    val d0 = tabla + g
    val hondo = d0 + tabla
    val ceja = 2.4f * U
    val cy = ceja / t.height
    val fr = 1f - ceja / t.width

    /** Un punto de la tapa de delante ([fx], [fy] de 0 a 1) llevado [d] hacia atrás. */
    fun p(fx: Float, fy: Float, d: Float = 0f): Offset {
        val ins = sesgo * (1f - fy)
        return Offset(t.left + ins + (t.width - 2f * ins) * fx + dir.x * d, t.top + t.height * fy + dir.y * d)
    }

    val cara = Path().caraGotico(listOf(p(0f, 0f), p(1f, 0f), p(1f, 1f), p(0f, 1f)))
    val tablaArriba = Path().caraGotico(listOf(p(0f, 0f), p(1f, 0f), p(1f, 0f, tabla), p(0f, 0f, tabla)))
    val tablaDerecha = Path().caraGotico(listOf(p(1f, 0f), p(1f, 1f), p(1f, 1f, tabla), p(1f, 0f, tabla)))
    val atrasCara = Path().caraGotico(listOf(p(0f, 0f, d0), p(1f, 0f, d0), p(1f, 1f, d0), p(0f, 1f, d0)))
    val atrasArriba = Path().caraGotico(listOf(p(0f, 0f, d0), p(1f, 0f, d0), p(1f, 0f, hondo), p(0f, 0f, hondo)))
    val atrasDerecha = Path().caraGotico(listOf(p(1f, 0f, d0), p(1f, 1f, d0), p(1f, 1f, hondo), p(1f, 0f, hondo)))
    val cabeza = Path().caraGotico(listOf(p(0f, cy, tabla), p(fr, cy, tabla), p(fr, cy, d0), p(0f, cy, d0)))
    val canto = Path().caraGotico(listOf(p(fr, cy, tabla), p(fr, 1f - cy, tabla), p(fr, 1f - cy, d0), p(fr, cy, d0)))
    val rayasCabeza = Path(); val rayasCanto = Path()
    val cincelado = Path(); val cinceladoLuz = Path()
    val cejas = Path()
    /** El lomo: la tira redonda que asoma a la izquierda, su cofia, sus nervios y la silueta del libro entero (para su sombra). */
    val lomoLado: Path; val cofia: Path
    val nervios = Path(); val nerviosLuz = Path(); val nerviosSombra = Path()
    val lomoIzq: Offset; val lomoIzqAbajo: Offset
    val silueta: Path
    /** Las cantoneras de latón dorado: el metal, los calados, los clavos de cabeza redonda y sus brillos. */
    val cantoneras = Path(); val calados = Path(); val clavos = Path(); val clavosBrillo = Path(); val grabado = Path()
    /** El bullón del centro, abajo, con su roseta de ocho pétalos. */
    val bullon: Offset
    val roseta = Path()
    /** La etiqueta: el marco de latón y la vitela bajo su lámina de cuerno. */
    val marco: Rect; val vitela: Rect
    /** Los broches: las correas sobre el canto y sobre la cara, las placas de enganche y los pasadores. */
    val correasCanto = Path(); val correasCara = Path(); val correasFilo = Path()
    val placas = ArrayList<Path>(2); val pasadores = ArrayList<Offset>(2)
    /** El folio iluminado que asoma de la cabeza: la hoja, su sombra, la vid de la orla, las hojas de hiedra y los puntos de oro. */
    val folio = Path(); val folioSombra = Path(); val vid = Path()
    val hiedraAzul = Path(); val hiedraGrana = Path(); val puntosOro = Path(); val filete = Path(); val renglonesFolio = Path()
    val folioCentro: Offset

    init {
        rayas()
        lomoLado = Path(); cofia = Path()
        val tl0 = p(0f, 0f); val tlh = p(0f, 0f, hondo)
        val c = Offset((tl0.x + tlh.x) / 2f - 1.2f * hondo, (tl0.y + tlh.y) / 2f - 0.2f * hondo)
        cofia.moveTo(tl0.x, tl0.y); cofia.quadraticTo(c.x, c.y, tlh.x, tlh.y); cofia.close()
        lomoIzq = tl0 * 0.36f + c * 0.48f + tlh * 0.16f
        val bl0 = p(0f, 1f)
        lomoIzqAbajo = lomoIzq + (bl0 - tl0)
        lomoLado.caraGotico(listOf(tl0, lomoIzq, lomoIzqAbajo, bl0))
        val sale = lomoIzq - tl0
        for (i in 0 until 4) {
            val a = p(0f, 0.16f + i * 0.22f)
            val b = a + sale * 1.15f
            nervios.moveTo(a.x + 1f * U, a.y); nervios.lineTo(b.x, b.y)
            nerviosLuz.moveTo(a.x + 1f * U, a.y - 1.1f * U); nerviosLuz.lineTo(b.x, b.y - 1.1f * U)
            nerviosSombra.moveTo(a.x + 1f * U, a.y + 1.8f * U); nerviosSombra.lineTo(b.x, b.y + 1.8f * U)
        }
        silueta = Path().caraGotico(listOf(lomoIzq, tlh, p(1f, 0f, hondo), p(1f, 1f, hondo), p(1f, 1f), bl0, lomoIzqAbajo))
        cantoneras()
        bullon = p(0.5f, 0.71f)
        val rr = 10.5f * U
        for (q in 0 until 8) {
            val ang = Math.toRadians(q * 45.0 + 22.5)
            val o = Offset(bullon.x + rr * 0.62f * kotlin.math.cos(ang).toFloat(), bullon.y + rr * 0.62f * kotlin.math.sin(ang).toFloat())
            roseta.addOval(Rect(o.x - rr * 0.36f, o.y - rr * 0.36f, o.x + rr * 0.36f, o.y + rr * 0.36f))
        }
        val m0 = p(0.19f, 0.085f); val m1 = p(0.81f, 0.385f)
        marco = Rect(m0.x, m0.y, m1.x, m1.y)
        vitela = marco.deflate(2.6f * U)
        broches()
        folioCentro = p(0.64f, cy, tabla + g * 0.42f) - Offset(0f, 8f * U)
        folio()
    }

    /** Las rayas de las hojas en la cabeza y en el canto, la sombra de las cejas y el cincelado de puntos del canto dorado. */
    private fun rayas() {
        for (j in 1..n) {
            val d = tabla + g * j / (n + 1f)
            val a0 = p(0.04f, cy, d); val a1 = p(fr, cy, d); val a2 = p(fr, 1f - cy, d)
            rayasCabeza.moveTo(a0.x, a0.y); rayasCabeza.lineTo(a1.x, a1.y)
            rayasCanto.moveTo(a1.x, a1.y); rayasCanto.lineTo(a2.x, a2.y)
        }
        val e0 = p(0.02f, cy, tabla); val e1 = p(fr, cy, tabla); val e2 = p(fr, 1f - cy, tabla)
        cejas.moveTo(e0.x, e0.y); cejas.lineTo(e1.x, e1.y); cejas.lineTo(e2.x, e2.y)
        // El cincelado: puntos hundidos en red de rombos a lo largo del canto (cada uno con su chispa de luz abajo).
        val paso = 5.2f * U / t.height
        val col = (g / (4.4f * U)).toInt().coerceIn(1, 6)
        var fy = cy + 0.03f; var fila = 0
        while (fy < 1f - cy - 0.02f) {
            for (k in 0 until col) {
                val f = (k + if (fila % 2 == 0) 0.5f else 1f) / (col + 0.5f)
                val o = p(fr, fy, tabla + g * f)
                val r = 0.55f * U
                cincelado.addOval(Rect(o.x - r, o.y - r, o.x + r, o.y + r))
                cinceladoLuz.addOval(Rect(o.x - r * 0.5f, o.y + r * 0.2f, o.x + r * 0.5f, o.y + r * 1.1f))
            }
            fy += paso; fila++
        }
    }

    /** Las cuatro cantoneras: un triángulo con el borde de dentro en dos arcos que se juntan en punta, dos calados y un clavo. */
    private fun cantoneras() {
        val lx = 25f * U / t.width; val ly = 25f * U / t.height
        listOf(0f to 0f, 1f to 0f, 1f to 1f, 0f to 1f).forEach { (ex, ey) ->
            val sx = if (ex == 0f) 1f else -1f; val sy = if (ey == 0f) 1f else -1f
            fun q(x: Float, y: Float) = p(ex + sx * x * lx, ey + sy * y * ly)
            val a = q(0f, 0f); val b = q(1f, 0f); val b1 = q(1f, 0.14f); val c1 = q(0.62f, 0.2f); val m = q(0.48f, 0.48f)
            val c2 = q(0.2f, 0.62f); val d1 = q(0.14f, 1f); val d = q(0f, 1f)
            cantoneras.moveTo(a.x, a.y); cantoneras.lineTo(b.x, b.y); cantoneras.lineTo(b1.x, b1.y)
            cantoneras.quadraticTo(c1.x, c1.y, m.x, m.y); cantoneras.quadraticTo(c2.x, c2.y, d1.x, d1.y)
            cantoneras.lineTo(d.x, d.y); cantoneras.close()
            // El filete grabado que sigue el borde de dentro.
            val g1 = q(0.84f, 0.12f); val gc1 = q(0.52f, 0.17f); val gm = q(0.36f, 0.36f); val gc2 = q(0.17f, 0.52f); val g2 = q(0.12f, 0.84f)
            grabado.moveTo(g1.x, g1.y); grabado.quadraticTo(gc1.x, gc1.y, gm.x, gm.y); grabado.quadraticTo(gc2.x, gc2.y, g2.x, g2.y)
            listOf(q(0.62f, 0.09f), q(0.09f, 0.62f)).forEach { o ->
                val r = 1.3f * U
                calados.addOval(Rect(o.x - r, o.y - r * 0.8f, o.x + r, o.y + r * 0.8f))
            }
            val cl = q(0.2f, 0.2f)
            val r = 2.6f * U
            clavos.addOval(Rect(cl.x - r, cl.y - r, cl.x + r, cl.y + r))
            clavosBrillo.addOval(Rect(cl.x - r * 0.7f, cl.y - r * 0.75f, cl.x - r * 0.05f, cl.y - r * 0.1f))
        }
    }

    /** Los dos broches: la correa de cuero que abraza el canto y la placa de latón con su pasador en la cara de delante. */
    private fun broches() {
        listOf(0.27f, 0.74f).forEach { fy ->
            val hw = 3.4f * U / t.height
            correasCanto.caraGotico(listOf(p(1f, fy - hw, 0f), p(1f, fy - hw, hondo), p(1f, fy + hw, hondo), p(1f, fy + hw, 0f)))
            correasCara.caraGotico(listOf(p(0.93f, fy - hw), p(1f, fy - hw), p(1f, fy + hw), p(0.93f, fy + hw)))
            val a = p(1f, fy - hw); val b = p(1f, fy - hw, hondo)
            correasFilo.moveTo(a.x, a.y); correasFilo.lineTo(b.x, b.y)
            val ph = 5.2f * U / t.height
            placas.add(Path().caraGotico(listOf(p(0.8f, fy - ph * 0.8f), p(0.94f, fy - ph), p(0.97f, fy), p(0.94f, fy + ph), p(0.8f, fy + ph * 0.8f), p(0.77f, fy))))
            pasadores.add(p(0.84f, fy))
        }
    }

    /**
     * El folio que asoma de entre las hojas de la cabeza, un poco torcido: la vitela con su orla iluminada (una vid de tinta con
     * hojas de hiedra azules y granas y puntos de oro). Sin letras ni figuras.
     */
    private fun folio() {
        val d = tabla + g * 0.42f
        val a = p(0.47f, cy, d); val b = p(0.76f, cy, d)
        val alto = 19f * U
        val a1 = Offset(a.x + 2f * U, a.y - alto); val b1 = Offset(b.x + 4.2f * U, b.y - alto + 3.2f * U)
        folio.caraGotico(listOf(a, a1, b1, b))
        folioSombra.caraGotico(listOf(a, Offset(a1.x + 2.4f * U, a1.y + 3.4f * U), Offset(b1.x + 2.4f * U, b1.y + 3.4f * U), b))
        // La vid: un tallo de tinta en ondas suaves a lo largo del filo de arriba, con hojas de hiedra en sus rabillos, alternas
        // de un lado y del otro (azules, granas y de oro), y debajo el filete rojo y dos renglones de la hoja.
        val ux = (b1.x - a1.x); val uy = (b1.y - a1.y)
        val largo = sqrt(ux * ux + uy * uy).coerceAtLeast(1f)
        val vx = -uy / largo; val vy = ux / largo
        fun en(t: Float, baja: Float) = Offset(a1.x + ux * t + vx * baja, a1.y + uy * t + vy * baja)
        fun onda(t: Float) = en(t, (6f + 1.8f * kotlin.math.sin(t * 2f * Math.PI.toFloat() * 1.5f)) * U)
        val m = 10
        val p0 = onda(0.06f)
        vid.moveTo(p0.x, p0.y)
        for (i in 1..m) {
            val t0 = 0.06f + 0.88f * (i - 0.5f) / m; val t1 = 0.06f + 0.88f * i / m
            val c = onda(t0); val q = onda(t1)
            vid.quadraticTo(c.x, c.y, q.x, q.y)
        }
        listOf(0.14f, 0.3f, 0.47f, 0.63f, 0.8f).forEachIndexed { i, t ->
            val s0 = onda(t)
            val lado = if (i % 2 == 0) -1f else 1f
            val punta = Offset(s0.x + vx * lado * 3.4f * U + ux / largo * 1.2f * U, s0.y + vy * lado * 3.4f * U + uy / largo * 1.2f * U)
            val h = when (i % 3) { 0 -> hiedraAzul; 1 -> hiedraGrana; else -> puntosOro }
            val ax = ux / largo * 1.5f * U; val ay = uy / largo * 1.5f * U
            val med = Offset((s0.x + punta.x) / 2f, (s0.y + punta.y) / 2f)
            h.moveTo(s0.x, s0.y)
            h.quadraticTo(med.x - ax, med.y - ay, punta.x, punta.y)
            h.quadraticTo(med.x + ax, med.y + ay, s0.x, s0.y); h.close()
            val o = en(t + 0.08f, (6f - lado * 3.4f) * U)
            val r = 0.6f * U
            puntosOro.addOval(Rect(o.x - r, o.y - r, o.x + r, o.y + r))
        }
        val f0 = en(0.06f, 12.5f * U); val f1 = en(0.94f, 12.5f * U)
        filete.moveTo(f0.x, f0.y); filete.lineTo(f1.x, f1.y)
        listOf(15.2f, 17.8f).forEach { y ->
            val r0 = en(0.08f, y * U); val r1 = en(0.86f, y * U)
            renglonesFolio.moveTo(r0.x, r0.y); renglonesFolio.lineTo(r1.x, r1.y)
        }
    }
}

/**
 * El libro de horas de la libreta de Gótico, recostado en el tablero del pupitre y apoyado en su listón, visto un poco desde la
 * derecha y desde arriba: la contratapa, el bloque de los folios (dorado y cincelado, que engorda con las hojas), el folio
 * iluminado que asoma, el lomo redondo con sus nervios, la tapa de terciopelo carmesí con sus cantoneras, el bullón, la etiqueta
 * con el nombre y la cuenta, los broches y las cintas de registro. Al abrirse, la tapa gira sobre el lomo y deja ver la primera
 * hoja, con su orla.
 */
internal object LibroLibretaGotico {
    private var formas: FormasLibroGotico? = null

    /** Las paradas del degradado de la cara y el plano de cada una, de día y de noche. */
    private val PARADAS = floatArrayOf(0f, 0.3f, 0.55f, 0.8f, 1f)
    private val FD = floatArrayOf(0.2f, 0.5f, 0.05f, -0.25f, -0.35f)
    private val FN = floatArrayOf(-0.45f, -0.25f, 0f, 0.3f, 0.55f)

    private fun formas(s: SitioLibretaGotico, hojas: Int): FormasLibroGotico {
        val g = (9f + 16f * sqrt(hojas.coerceIn(0, 300) / 300f)) * s.U
        val n = (3 + hojas / 12).coerceAtMost(18)
        return formas?.takeIf { it.t == s.tapa && it.U == s.U && it.g == g && it.n == n } ?: FormasLibroGotico(s, g, n).also { formas = it }
    }

    /**
     * El color de [c] en [p] con la luz del momento, en un plano [f]; de noche, con [fv] de lo que le llega de la vela y [fl] de
     * la luna (un plano que no mira a la vela no recibe su luz aunque esté cerca).
     */
    private fun SitioLibretaGotico.luzEn(a: AireGotico, c: Color, p: Offset, fDia: Float, fNoche: Float, fv: Float = 1f, fl: Float = 1f): Color =
        if (!a.oscuro) a.luz(c, fDia, sol(p)) else a.luz(c, fNoche, 0f, kVela(p) * fv, kLuna(p) * fl)

    fun DrawScope.libro(e: EstadoLibreta, s: SitioLibretaGotico, a: AireGotico, medidor: TextMeasurer) {
        val U = s.U
        val f = formas(s, e.hojas)
        val ab = e.abierto.coerceIn(0f, 1f)
        sombra(s, a, f)
        contratapa(s, a, f)
        bloque(s, a, f)
        folio(s, a, f)
        lomo(s, a, f)
        if (ab > 0.01f) primeraHoja(s, a, f)
        val sx = 1f - 0.94f * ab
        val eje = f.p(0f, 0.5f)
        scale(sx, 1f, eje) {
            cantos(s, a, f)
            cara(s, a, f)
            herrajes(s, a, f)
            etiqueta(e, s, a, f, medidor)
        }
        if (ab > 0.01f) {
            val x = eje.x + (f.p(1f, 0.5f).x - eje.x) * sx
            drawRect(a.sombra(0.45f * ab), Offset(x, f.t.top), Size(10f * U, f.t.height))
        } else broches(s, a, f)
        registros(e, s, a, f)
    }

    /** La sombra del libro: cerca y honda en el tablero en que se recuesta; arriba, en el muro, más corrida y más suave. */
    private fun DrawScope.sombra(s: SitioLibretaGotico, a: AireGotico, f: FormasLibroGotico) {
        val U = s.U
        val tb = s.tablero
        // De día cae abajo a la derecha (la ventana, arriba a la izquierda); de noche, a la izquierda (la vela, a la derecha).
        val d = if (a.oscuro) Offset(-9f * U, -1.5f * U) else Offset(5f * U, 4.5f * U)
        clipRect(0f, tb.top, size.width, s.liston.top + 1f * s.U) {
            translate(d.x, d.y) { drawPath(f.silueta, a.sombra(if (a.oscuro) 0.5f else 0.34f)) }
            translate(d.x * 0.45f, d.y * 0.45f) { drawPath(f.silueta, a.sombra(if (a.oscuro) 0.25f else 0.16f)) }
        }
        clipRect(0f, 0f, size.width, tb.top) {
            if (a.oscuro) {
                // De noche, la vela está cerca y baja: la sombra del libro en el muro es grande, sube y se funde; cuatro pasadas
                // tenues, cada una más corrida, y fría, como la del pupitre.
                for (k in 0 until 4) translate(d.x * (1.7f + 0.45f * k), d.y * (1.4f + 0.3f * k) - 1.5f * k * U) { drawPath(f.silueta, P.FRIA.copy(alpha = 0.08f)) }
            } else translate(d.x * 2.4f, d.y * 1.8f) { drawPath(f.silueta, a.sombra(0.15f)) }
        }
    }

    /** La contratapa: su cara de dentro (se ve en las cejas) y sus cantos de terciopelo, el de arriba y el de la derecha. */
    private fun DrawScope.contratapa(s: SitioLibretaGotico, a: AireGotico, f: FormasLibroGotico) {
        val ar = f.p(0.55f, 0f, f.hondo); val de = f.p(1f, 0.5f, f.hondo)
        drawPath(f.atrasCara, s.luzEn(a, P.TERCIOPELO, ar, -0.5f, -0.6f))
        drawPath(f.atrasArriba, s.luzEn(a, P.TERCIOPELO, ar, 0.45f, 0.3f, 0.2f, 1.1f))
        drawPath(f.atrasDerecha, Brush.verticalGradient(listOf(s.luzEn(a, P.TERCIOPELO, f.p(1f, 0.1f, f.hondo), -0.45f, 0.5f),
            s.luzEn(a, P.TERCIOPELO, f.p(1f, 0.95f, f.hondo), -0.55f, 0.4f)), f.p(1f, 0f, f.hondo).y, f.p(1f, 1f).y))
        drawPath(f.atrasDerecha, a.sombra(0.18f), style = Stroke(0.6f * s.U))
        if (a.oscuro) drawLine(P.FUEGO.copy(alpha = 0.5f * s.kVela(de)), f.p(1f, 0.04f, f.hondo), f.p(1f, 0.96f, f.hondo), 0.9f * s.U)
    }

    /**
     * El bloque de los folios, dorado: la cabeza (mira arriba: de día a la ventana, de noche a la luna, no a la vela) y el canto
     * de delante (de día en su sombra, de noche de cara a la vela, que lo enciende), con las rayas de las hojas, el cincelado y la
     * sombra de las cejas de la tapa.
     */
    private fun DrawScope.bloque(s: SitioLibretaGotico, a: AireGotico, f: FormasLibroGotico) {
        val U = s.U
        val i0 = f.p(0.05f, f.cy, f.tabla); val i1 = f.p(f.fr, f.cy, f.d0)
        drawPath(f.cabeza, Brush.linearGradient(listOf(s.luzEn(a, P.ORO, i0, 0.55f, 0.5f, 0.15f, 1.2f), s.luzEn(a, P.ORO, i1, 0.3f, 0.25f, 0.3f, 1f)), start = i0, end = i1))
        drawPath(f.rayasCabeza, s.luzEn(a, P.LATON_OSC, i0, 0f, -0.3f).copy(alpha = 0.55f), style = Stroke(0.55f * U))
        val c0 = f.p(f.fr, 0.08f, f.tabla); val c1 = f.p(f.fr, 0.92f, f.tabla)
        drawPath(f.canto, Brush.verticalGradient(
            listOf(s.luzEn(a, P.ORO, c0, -0.3f, 0.9f, 1.4f), s.luzEn(a, P.ORO, Offset(c0.x, (c0.y + c1.y) / 2f), -0.35f, 1f, 1.5f),
                s.luzEn(a, P.ORO, c1, -0.45f, 0.75f, 1.35f)), c0.y, c1.y))
        drawPath(f.rayasCanto, s.luzEn(a, P.LATON_OSC, c0, -0.3f, 0f).copy(alpha = 0.45f), style = Stroke(0.55f * U))
        drawPath(f.cincelado, s.luzEn(a, P.LATON_OSC, c0, -0.5f, -0.2f).copy(alpha = 0.75f))
        drawPath(f.cinceladoLuz, a.brillo(if (a.oscuro) 0.75f else 0.4f, s.kVela(c0), 0f))
        // El brillo del oro a media altura del canto: el filo que mira a la luz.
        val b0 = f.p(f.fr, 0.12f, f.tabla + f.g * 0.18f); val b1 = f.p(f.fr, 0.88f, f.tabla + f.g * 0.18f)
        drawLine(a.brillo(if (a.oscuro) 0.6f else 0.35f, s.kVela(b0)), b0, b1, 0.9f * U)
        drawPath(f.cejas, a.sombra(0.5f), style = Stroke(1.6f * U))
    }

    /** El folio iluminado que asoma de entre las hojas de la cabeza, con su sombra y su orla. */
    private fun DrawScope.folio(s: SitioLibretaGotico, a: AireGotico, f: FormasLibroGotico) {
        val U = s.U
        val c = f.folioCentro
        drawPath(f.folioSombra, a.sombra(0.3f))
        drawPath(f.folio, s.luzEn(a, P.VITELA, c, 0.35f, 0.2f, 0.6f, 1f))
        drawPath(f.vid, s.luzEn(a, P.TINTA, c, 0f, 0f).copy(alpha = 0.75f), style = Stroke(0.5f * U))
        drawPath(f.hiedraAzul, s.luzEn(a, P.ULTRAMAR, c, 0.1f, 0.1f, 0.6f))
        drawPath(f.hiedraGrana, s.luzEn(a, P.GRANA, c, 0.1f, 0.1f, 0.6f))
        drawPath(f.puntosOro, s.luzEn(a, P.ORO, c, 0.6f, 0.5f, 0.8f))
        drawPath(f.filete, s.luzEn(a, P.GRANA, c, 0f, 0f, 0.6f).copy(alpha = 0.7f), style = Stroke(0.6f * U))
        drawPath(f.renglonesFolio, s.luzEn(a, P.TINTA, c, 0f, 0f).copy(alpha = 0.3f), style = Stroke(0.7f * U))
        drawPath(f.folio, a.sombra(0.25f), style = Stroke(0.5f * U))
    }

    /** El lomo redondo de terciopelo que asoma a la izquierda: de día, de cara a la ventana; de noche, el filo frío de la luna. */
    private fun DrawScope.lomo(s: SitioLibretaGotico, a: AireGotico, f: FormasLibroGotico) {
        val U = s.U
        val pm = f.p(0f, 0.4f)
        val c = s.luzEn(a, P.TERCIOPELO, pm, 0.1f, -0.2f, 0.4f, 1f)
        val claro = if (a.oscuro) mezcla(c, P.LUNA, 0.3f * s.kLuna(pm) + 0.08f) else s.luzEn(a, P.TERCIOPELO, pm, 0.8f, 0f)
        drawPath(f.lomoLado, Brush.horizontalGradient(listOf(claro, c, mezcla(c, P.NOCHE, 0.35f)), f.lomoIzq.x, pm.x))
        drawPath(f.nerviosSombra, a.sombra(0.5f), style = Stroke(1.2f * U))
        drawPath(f.nervios, mezcla(c, claro, 0.6f), style = Stroke(2.4f * U, cap = StrokeCap.Round))
        drawPath(f.nerviosLuz, mezcla(claro, if (a.oscuro) P.LUNA else P.SOL, 0.35f), style = Stroke(0.7f * U))
        drawPath(f.cofia, s.luzEn(a, P.TERCIOPELO, f.lomoIzq, 0.5f, 0.3f, 0.2f, 1.1f))
        drawLine(if (a.oscuro) P.LUNA.copy(alpha = 0.25f + 0.4f * s.kLuna(pm)) else P.SOL.copy(alpha = 0.4f),
            f.lomoIzq + Offset(0.5f * U, 1.5f * U), f.lomoIzqAbajo + Offset(0.5f * U, -3f * U), 1.1f * U)
    }

    /** Los cantos de la tapa de delante: el de arriba (de día a la ventana, de noche a la luna) y el de la derecha (a la vela). */
    private fun DrawScope.cantos(s: SitioLibretaGotico, a: AireGotico, f: FormasLibroGotico) {
        val ar = f.p(0.4f, 0f); val de = f.p(1f, 0.45f)
        drawPath(f.tablaArriba, Brush.horizontalGradient(listOf(s.luzEn(a, P.TERCIOPELO, f.p(0f, 0f), 0.7f, 0.45f, 0.15f, 1.2f),
            s.luzEn(a, P.TERCIOPELO, f.p(1f, 0f), 0.45f, 0.45f, 0.5f, 0.8f)), f.p(0f, 0f).x, f.p(1f, 0f, f.tabla).x))
        drawPath(f.tablaDerecha, s.luzEn(a, P.TERCIOPELO, de, -0.45f, 0.75f, 1.2f))
        if (!a.oscuro) drawLine(P.SOL.copy(alpha = 0.5f), f.p(0.02f, 0f) + Offset(0f, 0.4f * s.U), f.p(0.98f, 0f) + Offset(0f, 0.4f * s.U), 0.8f * s.U)
        else drawLine(P.FUEGO.copy(alpha = 0.6f * s.kVela(de)), f.p(1f, 0.03f), f.p(1f, 0.97f), 0.9f * s.U)
        if (a.oscuro) drawLine(P.LUNA.copy(alpha = 0.45f * s.kLuna(ar)), f.p(0.02f, 0f, f.tabla), f.p(0.6f, 0f, f.tabla), 0.8f * s.U)
    }

    /**
     * La cara de terciopelo: el carmesí con la luz del momento (de día, más claro arriba a la izquierda; de noche, encendido hacia
     * la vela, a la derecha, y hundido en el azul negro hacia el lomo), el pelo aplastado en los bordes y en los roces, y la
     * pátina.
     */
    private fun DrawScope.cara(s: SitioLibretaGotico, a: AireGotico, f: FormasLibroGotico) {
        val U = s.U
        val t = f.t
        // El terciopelo con su luz. De día, de la esquina de arriba a la izquierda (la ventana) a la de abajo a la derecha, con el
        // brillo del pelo en una banda ancha y suave cerca de la luz. De noche, del lomo (hundido en el azul negro, con algo de
        // luna arriba) al canto de la derecha, de cara a la vela, que lo enciende.
        val ini = if (a.oscuro) f.p(-0.05f, 0.42f) else f.p(0f, 0f)
        val fin = if (a.oscuro) f.p(1.05f, 0.36f) else f.p(1f, 1f)
        val fd = FD; val fn = FN
        drawPath(f.cara, Brush.linearGradient(*Array(5) { i ->
            val k = PARADAS[i]
            val q = Offset(ini.x + (fin.x - ini.x) * k, ini.y + (fin.y - ini.y) * k)
            k to s.luzEn(a, P.TERCIOPELO, q, fd[i], fn[i], 1.15f, 0.6f)
        }, start = ini, end = fin))
        // Lo de arriba recibe más (está recostado hacia la luz) y lo de abajo menos.
        drawPath(f.cara, Brush.verticalGradient(listOf(Color.Transparent, a.sombra(if (a.oscuro) 0.2f else 0.12f)), t.center.y, t.bottom))
        // El cajo: el surco junto al lomo, donde la tapa dobla.
        val j0 = f.p(0.045f, 0.01f); val j1 = f.p(0.045f, 0.99f)
        drawLine(a.sombra(0.45f), j0, j1, 1.3f * U)
        drawLine(s.luzEn(a, P.TERCIOPELO, j0, 0.8f, 0.3f, 0.4f, 1f), j0 + Offset(1.2f * U, 0f), j1 + Offset(1.2f * U, 0f), 0.7f * U)
        // El pelo aplastado en los bordes, que agarra la luz (de día, arriba y a la izquierda; de noche, el de la derecha).
        if (a.oscuro) {
            val de = f.p(1f, 0.5f)
            drawLine(mezcla(s.luzEn(a, P.TERCIOPELO, de, 0.9f, 0.9f, 1.2f), P.FUEGO, 0.15f * s.kVela(de)), f.p(1f, 0.02f) - Offset(0.9f * U, 0f), f.p(1f, 0.98f) - Offset(0.9f * U, 0f), 1.6f * U)
        } else {
            val borde = s.luzEn(a, P.TERCIOPELO, f.p(0f, 0f), 0.9f, 0f)
            drawLine(borde, f.p(0.02f, 0f) + Offset(0f, 0.9f * U), f.p(0.98f, 0f) + Offset(0f, 0.9f * U), 1.6f * U)
            drawLine(borde.copy(alpha = 0.7f), f.p(0f, 0.02f) + Offset(0.9f * U, 0f), f.p(0f, 0.98f) + Offset(0.9f * U, 0f), 1.4f * U)
        }
        drawPath(f.cara, a.sombra(0.35f), style = Stroke(0.5f * U))
    }

    /** Los herrajes de la tapa: las cuatro cantoneras caladas de latón dorado con su clavo, y el bullón del centro con su roseta. */
    private fun DrawScope.herrajes(s: SitioLibretaGotico, a: AireGotico, f: FormasLibroGotico) {
        val U = s.U
        val t = f.t
        translate(1f * U, 1.2f * U) { drawPath(f.cantoneras, a.sombra(0.45f)) }
        drawPath(f.cantoneras, s.pincel(a, P.LATON, t, 0.15f))
        drawPath(f.grabado, s.en(a, P.LATON_OSC, t.center, 0f).copy(alpha = 0.7f), style = Stroke(0.6f * U))
        drawPath(f.cantoneras, s.en(a, P.LATON_OSC, t.center, 0f).copy(alpha = 0.6f), style = Stroke(0.6f * U))
        drawPath(f.calados, s.luzEn(a, P.TERCIOPELO, t.center, -0.6f, -0.6f))
        translate(0.6f * U, 0.8f * U) { drawPath(f.clavos, a.sombra(0.45f)) }
        drawPath(f.clavos, s.pincel(a, P.LATON, t, 0.35f))
        drawPath(f.clavosBrillo, a.brillo(0.8f, 1f, 0.6f))
        // El bullón: la roseta de ocho pétalos y la cabeza redonda, con su sombra y su brillo.
        val o = f.bullon
        translate(1.2f * U, 1.6f * U) { drawPath(f.roseta, a.sombra(0.45f)) }
        drawPath(f.roseta, s.en(a, P.LATON, o, 0f))
        drawPath(f.roseta, s.en(a, P.LATON_OSC, o, 0f).copy(alpha = 0.7f), style = Stroke(0.6f * U))
        drawCircle(a.sombra(0.45f), 5.6f * U, o + Offset(0.8f * U, 1.2f * U))
        drawCircle(Brush.radialGradient(listOf(s.en(a, P.LATON_LUZ, o, 0.3f), s.en(a, P.LATON, o, 0f), s.en(a, P.LATON_OSC, o, -0.3f)),
            o - Offset(1.8f * U, 1.8f * U), 7f * U), 5.6f * U, o)
        drawCircle(a.brillo(0.85f, s.kVela(o), s.kLuna(o)), 1.3f * U, o - Offset(2f * U, 2f * U))
    }

    /**
     * La etiqueta: el marco de latón clavado, la vitela bajo su lámina de cuerno, el nombre arriba (en letra de textura, rojo de
     * rúbrica) y la cuenta abajo, en dos renglones (corta por « · »), separados por un filete. La vitela queda siempre clara de
     * más (de noche, la vela la alcanza), para que la tinta dé más de 4.5 a 1.
     */
    private fun DrawScope.etiqueta(e: EstadoLibreta, s: SitioLibretaGotico, a: AireGotico, f: FormasLibroGotico, medidor: TextMeasurer) {
        val U = s.U
        val m = f.marco; val v = f.vitela
        drawRect(a.sombra(0.5f), m.topLeft + Offset(1f * U, 1.4f * U), m.size)
        drawRect(s.pincel(a, P.LATON, m, 0.2f), m.topLeft, m.size)
        drawRect(s.en(a, P.LATON_OSC, m.center, 0f), v.topLeft - Offset(0.7f * U, 0.7f * U), Size(v.width + 1.4f * U, v.height + 1.4f * U))
        val k = s.kVela(v.center)
        val fondo = if (a.oscuro) Brush.horizontalGradient(listOf(mezcla(a.luz(P.VITELA, 0.3f, 0f, maxOf(0.72f, k), 0.2f), P.VITELA, 0.2f), mezcla(a.luz(P.VITELA, 0.3f, 0f, maxOf(0.86f, k), 0.1f), P.VITELA, 0.3f)), v.left, v.right)
        else Brush.linearGradient(listOf(mezcla(P.VITELA, P.SOL, 0.25f), P.VITELA, mezcla(P.VITELA, P.CUERNO, 0.12f)), v.topLeft, v.bottomRight)
        drawRect(fondo, v.topLeft, v.size)
        // La sombra del marco en la vitela (arriba y a la izquierda: el marco vuela sobre ella).
        drawRect(a.sombra(0.22f), v.topLeft, Size(v.width, 1.3f * U))
        drawRect(a.sombra(0.16f), v.topLeft, Size(1.3f * U, v.height))
        val tintaNombre = if (a.oscuro) mezcla(P.GRANA, P.NOCHE, 0.3f) else mezcla(P.GRANA, P.TINTA, 0.12f)
        val tinta = if (a.oscuro) mezcla(P.TINTA, P.NOCHE, 0.2f) else P.TINTA
        val linea = v.top + v.height * 0.47f
        drawLine(tintaNombre.copy(alpha = 0.6f), Offset(v.left + 12f * U, linea), Offset(v.right - 12f * U, linea), 0.7f * U)
        textoEn(medidor, e.nombre, Rect(v.left + 4f * U, v.top + 2f * U, v.right - 4f * U, linea - 1f * U), P.TEXTURA, tintaNombre, 15f, minimo = 9f)
        val partes = e.cuenta.split(" · ", limit = 2)
        if (partes.size == 2) {
            textoEn(medidor, partes[0], Rect(v.left + 5f * U, linea + 1f * U, v.right - 5f * U, linea + 11.5f * U), P.LETRA, tinta, 9.5f, minimo = 6.5f)
            textoEn(medidor, partes[1], Rect(v.left + 5f * U, linea + 10.5f * U, v.right - 5f * U, v.bottom - 1f * U), P.LETRA, tinta, 9.5f, minimo = 6.5f)
        } else textoEn(medidor, e.cuenta, Rect(v.left + 5f * U, linea + 2f * U, v.right - 5f * U, v.bottom - 2f * U), P.LETRA, tinta, 9.5f, minimo = 6.5f)
        // La lámina de cuerno: un velo ámbar muy leve y el reflejo en diagonal (fuera de las letras: va por el borde de abajo).
        drawRect(P.CUERNO.copy(alpha = if (a.oscuro) 0.05f else 0.08f), v.topLeft, v.size)
        drawLine(a.brillo(if (a.oscuro) 0.4f else 0.55f, maxOf(k, 0.6f)), Offset(v.right - 16f * U, v.bottom - 0.8f * U), Offset(v.right - 4f * U, v.bottom - 4f * U), 0.8f * U)
        // Los cuatro clavos del marco.
        listOf(m.topLeft, Offset(m.right, m.top), Offset(m.right, m.bottom), Offset(m.left, m.bottom)).forEach { q ->
            val c = Offset(q.x + (if (q.x < m.center.x) 1.3f else -1.3f) * U, q.y + (if (q.y < m.center.y) 1.3f else -1.3f) * U)
            drawCircle(s.en(a, P.LATON_OSC, c, 0f), 0.95f * U, c)
            drawCircle(a.brillo(0.7f, maxOf(k, 0.5f)), 0.4f * U, c - Offset(0.3f * U, 0.3f * U))
        }
        drawLine(a.brillo(0.6f, k, 0f), Offset(m.left + 1f * U, m.top + 0.4f * U), Offset(m.right - 1f * U, m.top + 0.4f * U), 0.6f * U)
    }

    /** Los dos broches cerrados: la correa de cuero que abraza el canto, la de la cara, la placa de latón y el pasador. */
    private fun DrawScope.broches(s: SitioLibretaGotico, a: AireGotico, f: FormasLibroGotico) {
        val U = s.U
        val de = f.p(1f, 0.5f)
        drawPath(f.correasCanto, s.luzEn(a, P.CUERO, de, -0.4f, 0.7f, 1.2f))
        drawPath(f.correasFilo, a.brillo(0.5f, s.kVela(de)), style = Stroke(0.6f * U))
        translate(0.8f * U, 1.2f * U) { drawPath(f.correasCara, a.sombra(0.4f)) }
        drawPath(f.correasCara, s.luzEn(a, P.CUERO, de, 0.1f, 0.4f, 1f))
        f.placas.forEachIndexed { i, pl ->
            translate(0.9f * U, 1.3f * U) { drawPath(pl, a.sombra(0.45f)) }
            drawPath(pl, s.pincel(a, P.LATON, f.t, 0.2f))
            drawPath(pl, s.en(a, P.LATON_OSC, de, 0f).copy(alpha = 0.7f), style = Stroke(0.6f * U))
            val o = f.pasadores[i]
            drawCircle(s.en(a, P.LATON_OSC, o, 0f), 1.5f * U, o)
            drawCircle(a.brillo(0.75f, s.kVela(o)), 0.6f * U, o - Offset(0.4f * U, 0.4f * U))
        }
    }

    /** Las cintas de registro, que salen del pie del libro y cuelgan por delante del listón: más cuantas más hojas (hasta cuatro). */
    private fun DrawScope.registros(e: EstadoLibreta, s: SitioLibretaGotico, a: AireGotico, f: FormasLibroGotico) {
        val U = s.U
        val t = f.t
        val n = (1 + e.hojas / 40).coerceAtMost(4)
        val y0 = t.bottom - 0.5f * U
        for (j in 0 until n) {
            val x = t.left + t.width * (0.22f + 0.13f * j) + (azar(4801, j) - 0.5f) * 5f * U
            val largo = (16f + 8f * azar(4802, j) + 3f * j) * U
            val y1 = y0 + largo
            val ancho = 3.2f * U
            val dx = (azar(4803, j) - 0.4f) * 4f * U
            val cinta = Path().apply {
                moveTo(x, y0); lineTo(x + ancho, y0)
                quadraticTo(x + ancho + 0.5f * U, y0 + 4f * U, x + ancho + dx, y1)
                lineTo(x + ancho / 2f + dx, y1 - 2.2f * U); lineTo(x + dx, y1)
                quadraticTo(x - 0.5f * U, y0 + 4f * U, x, y0)
                close()
            }
            val col = s.luzEn(a, P.REGISTROS[j % P.REGISTROS.size], Offset(x, (y0 + y1) / 2f), 0.1f, 0.2f, 0.9f)
            translate(1.2f * U, 1f * U) { drawPath(cinta, a.sombra(0.35f)) }
            drawPath(cinta, col)
            drawLine(mezcla(col, if (a.oscuro) P.FUEGO else P.SOL, if (a.oscuro) 0.3f * s.kVela(Offset(x, y0)) else 0.35f),
                Offset(x + 0.6f * U, y0 + 3f * U), Offset(x + 0.6f * U + dx * 0.5f, y1 - 3f * U), 0.7f * U)
            // El doblez sobre el canto del listón.
            drawRect(a.sombra(0.4f), Offset(x, s.liston.top + 2.4f * U), Size(ancho, 1.2f * U))
        }
    }

    /** La primera hoja, que se ve al abrir la tapa: la vitela con su orla de hiedra, un cuadro de oro con follaje y los renglones. */
    private fun DrawScope.primeraHoja(s: SitioLibretaGotico, a: AireGotico, f: FormasLibroGotico) {
        val U = s.U
        val r0 = f.p(0.015f, f.cy, f.tabla); val r1 = f.p(f.fr, 1f - f.cy, f.tabla)
        val r = Rect(r0.x, r0.y, r1.x, r1.y)
        drawRect(s.pincel(a, P.VITELA, r, 0.3f), r.topLeft, r.size)
        drawRect(Brush.horizontalGradient(listOf(a.sombra(0.3f), Color.Transparent), r.left, r.left + 12f * U), r.topLeft, Size(12f * U, r.height))
        val c = r.center
        val tinta = s.luzEn(a, P.TINTA, c, 0f, 0f).copy(alpha = 0.55f)
        val grana = s.luzEn(a, P.GRANA, c, 0f, 0f, 0.8f)
        // La orla: una vid de tinta por el margen de fuera (a la derecha), en ondas suaves, con hojas de hiedra azules y granas y
        // puntos de oro; es lo primero que se ve al girar la tapa.
        val xv = r.right - 11f * U
        val vid = Path()
        var y = r.top + 8f * U; var i = 0
        vid.moveTo(xv, y)
        while (y < r.bottom - 10f * U) {
            val lado = if (i % 2 == 0) 1f else -1f
            vid.quadraticTo(xv + lado * 3.2f * U, y + 3f * U, xv, y + 6f * U); y += 6f * U; i++
        }
        drawPath(vid, tinta, style = Stroke(0.6f * U))
        val azul = s.luzEn(a, P.ULTRAMAR, c, 0f, 0f, 0.8f)
        val oro = s.luzEn(a, P.ORO, c, 0.5f, 0.5f, 0.9f)
        for (k in 0 until i) {
            val yy = r.top + 11f * U + k * 6f * U
            val lado = if (k % 2 == 0) 1f else -1f
            drawOval(if (k % 3 == 0) grana else if (k % 3 == 1) azul else oro, Offset(xv + lado * 3.6f * U - 1.4f * U, yy - 1f * U), Size(2.8f * U, 2f * U))
        }
        // El cuadro de oro con follaje azul y grana (sin letra) y los renglones, con dos rúbricas.
        val x0 = r.left + 12f * U
        val cu = Rect(x0, r.top + 10f * U, x0 + 12f * U, r.top + 22f * U)
        drawRect(s.luzEn(a, P.ORO, cu.center, 0.4f, 0.4f), cu.topLeft, cu.size)
        drawCircle(azul, 3.4f * U, cu.center)
        drawCircle(grana, 1.4f * U, cu.center)
        var ly = r.top + 12f * U; var k = 0
        while (ly < r.bottom - 10f * U) {
            val xi = if (ly < cu.bottom + 2f * U) cu.right + 3f * U else x0
            drawLine(if (k == 4 || k == 11) grana else tinta, Offset(xi, ly), Offset(xv - 7f * U - 5f * U * azar(4901, k), ly), 0.9f * U)
            ly += 5f * U; k++
        }
    }
}
