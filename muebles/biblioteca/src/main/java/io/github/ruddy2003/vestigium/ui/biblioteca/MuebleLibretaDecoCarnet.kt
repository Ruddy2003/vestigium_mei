package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.ruddy2003.vestigium.ui.LetraExtra
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaDeco as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.granoMueble
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * La «Libreta de laca» de Art déco y su atril: el respaldo de laca con las alas escalonadas y su borde de níquel, la peana de dos
 * gradas, la tapa de atrás, el grueso de las páginas (la cabeza y el canto) con lo que se guarda entre ellas, la primera página
 * (la que se ve al abrir) y, en su imagen aparte, la tapa de delante: laca negra con el lomo de galuchat, el marco de oro
 * escalonado, las cantoneras de latón, el sol naciente de cáscara de huevo y la cartela de marfil con el nombre y la cuenta.
 */
internal object CarnetLibretaDeco {

    /** El grueso de un tablero de laca, hacia atrás (en la dirección de [SitioLibretaDeco.v]). */
    private fun tablero(s: SitioLibretaDeco): Offset = Offset(1.46f * s.U, -1.05f * s.U)

    /** Un punto de la tapa de delante en sus propias medidas: [x] desde el lomo y [y] desde arriba, en píxeles. */
    private fun q(s: SitioLibretaDeco, x: Float, y: Float): Offset = s.enTapa(x / s.bw, y / s.bh)

    /** Un camino cerrado por los puntos de la tapa ([x], [y] alternados, en sus propias medidas). */
    private fun enTapa(s: SitioLibretaDeco, vararg xy: Float): Path = Path().apply {
        var i = 0
        while (i < xy.size) { val p = q(s, xy[i], xy[i + 1]); if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y); i += 2 }
        close()
    }

    /** Un rectángulo de la tapa con las cuatro esquinas metidas en dos escalones de [e] / 2, como las cartelas déco. */
    private fun escalonado(s: SitioLibretaDeco, x0: Float, y0: Float, x1: Float, y1: Float, e: Float): Path {
        val m = e / 2f
        return enTapa(s, x0 + e, y0, x1 - e, y0, x1 - e, y0 + m, x1 - m, y0 + m, x1 - m, y0 + e, x1, y0 + e, x1, y1 - e, x1 - m, y1 - e,
            x1 - m, y1 - m, x1 - e, y1 - m, x1 - e, y1, x0 + e, y1, x0 + e, y1 - m, x0 + m, y1 - m, x0 + m, y1 - e, x0, y1 - e,
            x0, y0 + e, x0 + m, y0 + e, x0 + m, y0 + m, x0 + e, y0 + m)
    }

    /** Un degradado a lo ancho, de [x0] a [x1], con el color [base] según la luz en la línea [y]. */
    private fun ancho(base: Color, x0: Float, x1: Float, y: Float, l: LuzLibretaDeco, mira: Boolean = false, piso: Float = 0f): Brush =
        Brush.horizontalGradient(List(6) { i -> l.c(base, Offset(x0 + (x1 - x0) * i / 5f, y), mira = mira, piso = piso) }, x0, x1)

    // ================================================================ lo de detrás de la tapa (en la imagen del rincón)

    fun DrawScope.detras(e: EstadoLibreta, s: SitioLibretaDeco, l: LuzLibretaDeco) {
        sombras(s, l)
        respaldo(s, l)
        peanaArriba(s, l)
        trasera(s, l)
        lomo(s, l)
        cabeza(s, l)
        canto(s, l)
        asomados(e, s, l)
        primeraPagina(s, l)
        peanaFrente(s, l)
    }

    /** Las gradas del respaldo: (cuánto asoman a cada lado, en [U]; a qué parte del alto de la libreta llegan). */
    private val GRADAS = listOf(24f to 0.4f, 15f to 0.64f, 7f to 0.84f)

    /** El respaldo del atril: un tablero escalonado en tres gradas, un poco más atrás que la tapa de atrás. */
    private fun respaldoForma(s: SitioLibretaDeco, d: Offset = Offset.Zero): Path = Path().apply {
        val a = s.atras + d; val u = s.U
        val baja = s.pie + 2f * u + d.y
        moveTo(s.izq + a.x - GRADAS[0].first * u, baja)
        GRADAS.forEachIndexed { i, (sale, alto) ->
            val x = s.izq + a.x - sale * u
            if (i > 0) lineTo(x, s.pie + a.y - s.bh * GRADAS[i - 1].second)
            lineTo(x, s.pie + a.y - s.bh * alto)
        }
        for (i in GRADAS.indices.reversed()) {
            val (sale, alto) = GRADAS[i]
            val x = s.der + a.x + sale * u
            lineTo(x, s.pie + a.y - s.bh * alto)
            lineTo(x, if (i > 0) s.pie + a.y - s.bh * GRADAS[i - 1].second else baja)
        }
        close()
    }

    /** La tapa de atrás, con su vuelo sobre las páginas: su cara de delante (en [d] = v) o su canto (en v + el grueso). */
    private fun trasera(s: SitioLibretaDeco, d: Offset): Path {
        val vu = 1.6f * s.U
        return poligonoLibretaDeco(s.tl.x + d.x, s.tl.y + d.y - vu, s.tr.x + d.x + vu, s.tr.y + d.y - vu, s.br.x + d.x + vu, s.br.y + d.y,
            s.bl.x + d.x, s.bl.y + d.y)
    }

    /**
     * La sombra blanda de la libreta y su atril en la pared de raíz: de día, abajo a la derecha (la luz viene de arriba a la
     * izquierda); de noche, hacia la izquierda, lejos del aplique. En capas, cada una más lejos y más tenue, y con color.
     */
    private fun DrawScope.sombras(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U
        val silueta = Path().apply { addPath(respaldoForma(s)); addPath(trasera(s, s.v + tablero(s))) }
        // Una sola sombra blanda en la pared: de día, abajo a la derecha; de noche, hacia fuera del aplique.
        val hasta = if (!l.oscuro) Offset(15f * u, 9f * u) else Offset(-20f * u, 6f * u)
        // Solo se ve del lado al que cae (lo de dentro lo tapan el atril y la libreta, y ambos se angostan hacia arriba): se pinta
        // nada más esa franja, desde el borde más adentro de ese lado, y cuesta mucho menos.
        val d = s.v + tablero(s); val vu = 1.6f * u; val grada = GRADAS.last().first * u
        val x0 = if (!l.oscuro) minOf(s.der + s.atras.x + grada, s.tr.x + d.x + vu, s.br.x + d.x + vu) - u else 0f
        val x1 = if (!l.oscuro) s.w else maxOf(s.izq + s.atras.x - grada, s.tl.x + d.x, s.bl.x + d.x) + u
        clipRect(x0, s.cornisa, x1, s.mesaFondo) {
            sombraBlandaLibretaDeco(silueta, hasta, l.sombra(if (!l.oscuro) 0.36f else 0.41f), 12)
        }
        // En la cubierta, la sombra de la peana.
        val p = s.peanaBaja
        val dx = if (l.oscuro) -6f * u else 4f * u
        drawOval(l.sombra(0.34f), Offset(p.left + dx - 2f * u, p.bottom - 2.4f * u), Size(p.width + 4f * u, 5f * u))
        drawRect(l.sombra(0.4f), Offset(p.left + dx * 0.5f, p.bottom - 1f * u), Size(p.width, 1.8f * u))
    }

    /**
     * El respaldo de laca del atril: la cara de delante con su borde de níquel por fuera y el filete de oro por dentro, las caras
     * de arriba de cada grada (con luz) y las de la derecha (de día en sombra, de noche hacia el aplique). El borde de la izquierda,
     * de noche, recibe el frío de la calle.
     */
    private fun DrawScope.respaldo(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U; val a = s.atras
        val fondo = Offset(4f * u, -2.9f * u)
        val medio = s.pie - s.bh * 0.4f
        val x0 = s.izq + a.x - 24f * u; val x1 = s.der + a.x + 24f * u
        // Las caras de arriba de las gradas y las de la derecha, detrás de la de delante.
        GRADAS.forEachIndexed { i, (sale, alto) ->
            val y = s.pie + a.y - s.bh * alto
            val izq = s.izq + a.x - sale * u
            val der = s.der + a.x + sale * u
            val arriba = poligonoLibretaDeco(izq, y, der, y, der + fondo.x, y + fondo.y, izq + fondo.x, y + fondo.y)
            drawPath(arriba, ancho(P.LACA_CANTO, izq, der, y, l, piso = 0.05f))
            drawPath(arriba, l.brillo(Offset(izq, y), 0.18f))
            val bajo = if (i == 0) s.pie + 2f * u else s.pie + a.y - s.bh * GRADAS[i - 1].second
            val lado = poligonoLibretaDeco(der, y, der + fondo.x, y + fondo.y, der + fondo.x, bajo + fondo.y, der, bajo)
            drawPath(lado, if (l.oscuro) l.noche(P.LACA_CANTO, s.calido(Offset(der, y)) * 1.3f, 0f) else mezcla(l.c(P.LACA, Offset(der, y)), P.SOMBRA, 0.3f))
        }
        val forma = respaldoForma(s)
        drawPath(forma, ancho(P.LACA_LUZ, x0, x1, medio, l, piso = 0.04f))
        clipPath(forma) {
            // El brillo largo de la laca, a lo alto, en cada ala.
            listOf(x0 + 6f * u, x1 - 12f * u).forEach { x ->
                drawRect(l.brillo(Offset(x, medio), 0.12f), Offset(x, 0f), Size(4f * u, s.pie + 4f * u))
            }
        }
        // El filete de oro por dentro (un trazo ancho de oro recortado a la forma, tapado por otro de laca más angosto) y el borde
        // de níquel por fuera (de noche, el de la izquierda toma el frío de la calle).
        clipPath(forma) {
            drawPath(forma, ancho(P.ORO, x0, x1, medio, l, piso = 0.12f), style = Stroke(10f * u))
            drawPath(forma, ancho(P.LACA_LUZ, x0, x1, medio, l, piso = 0.04f), style = Stroke(8.6f * u))
        }
        val niquel = if (!l.oscuro) ancho(P.NIQUEL, x0, x1, medio, l)
        else Brush.horizontalGradient(List(6) { i -> Offset(x0 + (x1 - x0) * i / 5f, medio).let { p -> l.noche(P.NIQUEL, s.calido(p) * 0.75f, s.frio(p) * 0.6f) } }, x0, x1)
        drawPath(forma, niquel, style = Stroke(2.4f * u))
        clipRect(0f, 0f, s.izq, s.h) { drawPath(forma, l.filoFrio(Offset(x0, medio), 0.7f), style = Stroke(1.2f * u)) }
    }

    /** Las caras de arriba de las dos gradas de la peana (debajo de la libreta y del respaldo). */
    private fun DrawScope.peanaArriba(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U
        val f = Offset(3f * u, -2.2f * u)
        listOf(s.peana, s.peanaBaja).forEach { r ->
            val cara = poligonoLibretaDeco(r.left, r.top, r.right, r.top, r.right + f.x, r.top + f.y, r.left + f.x, r.top + f.y)
            drawPath(cara, ancho(P.LACA_CANTO, r.left, r.right, r.top, l, piso = 0.05f))
            drawPath(cara, l.brillo(r.center, 0.16f))
        }
    }

    /** La tapa de atrás: su canto (arriba y a la derecha) y la franja de su cara que vuela sobre las páginas. */
    private fun DrawScope.trasera(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U
        val b = tablero(s)
        val y = s.pie - s.bh * 0.5f
        val canto = trasera(s, s.v + b)
        drawPath(canto, if (l.oscuro) l.noche(P.LACA_CANTO, s.calido(Offset(s.der, y)) * 1.2f, 0f) else mezcla(P.LACA_CANTO, P.LUZ, 0.12f))
        drawPath(trasera(s, s.v), ancho(P.LACA, s.izq, s.der + s.v.x, y, l))
        drawLine(l.brillo(Offset(s.der, s.tr.y), 0.5f), Offset(s.tl.x + s.v.x + b.x, s.tl.y + s.v.y + b.y - 1.6f * u),
            Offset(s.tr.x + s.v.x + b.x + 1.6f * u, s.tr.y + s.v.y + b.y - 1.6f * u), 0.6f * u)
    }

    /**
     * El lomo redondo de galuchat: su cabeza (arriba a la izquierda, entre las dos tapas) y la tira que asoma a la izquierda de
     * la tapa de delante, con su grano. De noche, mira a la calle.
     */
    private fun DrawScope.lomo(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U; val v = s.v
        val panza = (0.22f * (abs(v.x) + abs(v.y))).coerceIn(0.8f * u, 2.6f * u)
        val tira = poligonoLibretaDeco(s.tl.x, s.tl.y, s.tl.x - panza, s.tl.y + 3f * u, s.bl.x - panza, s.bl.y - 2f * u, s.bl.x, s.bl.y)
        drawPath(tira, l.c(P.GALUCHAT_OSC, Offset(s.izq, s.pie - s.bh / 2f), mira = true, piso = 0.08f))
        drawLine(l.filoFrio(Offset(s.izq, s.pie - s.bh / 2f), 1f), Offset(s.tl.x - panza, s.tl.y + 3f * u), Offset(s.bl.x - panza, s.bl.y - 2f * u), 0.8f * u)
        val cabeza = Path().apply {
            moveTo(s.tl.x, s.tl.y)
            quadraticTo(s.tl.x + v.x * 0.5f - panza, s.tl.y + v.y * 0.5f - panza * 0.4f, s.tl.x + v.x, s.tl.y + v.y)
            lineTo(s.tl.x + v.x + 4f * u, s.tl.y + v.y)
            quadraticTo(s.tl.x + v.x * 0.5f + 4f * u - panza * 0.5f, s.tl.y + v.y * 0.5f - panza * 0.2f, s.tl.x + 4f * u, s.tl.y)
            close()
        }
        drawPath(cabeza, l.c(P.GALUCHAT, s.tl, piso = 0.08f))
        drawPath(cabeza, l.brillo(s.tl, 0.25f))
    }

    /** La cabeza de las páginas: el papel visto desde arriba, entre las dos tapas, con las rayas de los pliegos. */
    private fun DrawScope.cabeza(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U; val b = tablero(s); val v = s.v
        val a0 = s.tl + b; val a1 = s.tr + b
        val cara = poligonoLibretaDeco(a0.x, a0.y, a1.x, a1.y, s.tr.x + v.x, s.tr.y + v.y, s.tl.x + v.x, s.tl.y + v.y)
        drawPath(cara, Brush.horizontalGradient(List(5) { i ->
            val p = Offset(s.izq + s.bw * i / 4f, s.tr.y)
            if (l.oscuro) l.c(P.CANTO, p, piso = 0.12f) else mezcla(l.c(P.PAPEL, p), P.LUZ, 0.12f)
        }, s.izq, s.der))
        rayas(a0, a1, s.tl + v, s.tr + v, l.c(P.RAYA, s.tr, piso = 0.1f), u)
    }

    /** Las rayas de los pliegos entre dos bordes (el de delante [a0]-[a1] y el de atrás [b0]-[b1]), una cada poco más de 2 [u]. */
    private fun DrawScope.rayas(a0: Offset, a1: Offset, b0: Offset, b1: Offset, color: Color, u: Float) {
        val largo = (b0 - a0).getDistance()
        val n = (largo / (2.2f * u)).toInt().coerceIn(1, 12)
        val puntos = ArrayList<Offset>(n * 2)
        for (k in 1..n) {
            val t = k / (n + 1f)
            puntos.add(a0 + (b0 - a0) * t); puntos.add(a1 + (b1 - a1) * t)
        }
        drawPath(rayasLibretaDeco(puntos), color.copy(alpha = 0.45f), style = Stroke(0.35f * u))
    }

    /** El canto de las páginas, a la derecha: de día en sombra (mira lejos de la luz); de noche, hacia el aplique, encendido. */
    private fun DrawScope.canto(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U; val b = tablero(s); val v = s.v
        val a0 = s.tr + b; val a1 = s.br + b
        val cara = poligonoLibretaDeco(a0.x, a0.y, s.tr.x + v.x, s.tr.y + v.y, s.br.x + v.x, s.br.y + v.y, a1.x, a1.y)
        drawPath(cara, Brush.verticalGradient(List(5) { i ->
            val p = Offset(s.der, s.pie - s.bh * (1f - i / 4f))
            if (l.oscuro) l.noche(P.CANTO, s.calido(p) * 1.35f, 0f, 0.1f) else mezcla(l.c(P.CANTO, p), P.SOMBRA, 0.2f)
        }, s.tr.y, s.pie))
        rayas(a0, a1, s.tr + v, s.br + v, l.c(P.RAYA, s.br, piso = 0.1f), u)
    }

    // ---------------------------------------------------------------- lo que se guarda entre las páginas

    /** Dónde va el papel [j] entre las páginas: de 0 (junto a la tapa de delante) a 1 (junto a la de atrás). */
    private fun hondo(j: Int): Float = 0.18f + 0.66f * ((j * 0.618f + 0.27f) % 1f)

    /**
     * Lo que se guarda del día, asomando entre las páginas (uno más cada 25 páginas, hasta 6; ninguno sin páginas): por la cabeza,
     * el telegrama, la tarjeta de visita, el talón de entrada y el programa; por el canto, el borde del sobre de correo aéreo y
     * otra tarjeta. Se dibujan de atrás adelante.
     */
    private fun DrawScope.asomados(e: EstadoLibreta, s: SitioLibretaDeco, l: LuzLibretaDeco) {
        if (e.hojas <= 0) return
        val n = (1 + e.hojas / 25).coerceAtMost(6)
        (0 until n).sortedByDescending { hondo(it) }.forEach { j ->
            if (j == 2 || j == 5) porElCanto(j, s, l) else porLaCabeza(j, s, l)
        }
    }

    /** Un papel que asoma por la cabeza: su base en la línea de su página, recortado ahí (lo de delante lo tapa el papel). */
    private fun DrawScope.porLaCabeza(j: Int, s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U; val b = tablero(s)
        val t = hondo(j)
        val fx = listOf(0.22f, 0.58f, 0f, 0.36f, 0.72f, 0f)[j]
        val ancho = listOf(30f, 24f, 0f, 20f, 26f, 0f)[j] * u
        val alto = listOf(9f, 12f, 0f, 7f, 10.5f, 0f)[j] * u
        val base = s.tl + b + (s.v - b) * t + Offset((s.tr.x - s.tl.x) * fx, 0f)
        val r = Rect(base.x, base.y - alto, base.x + ancho, base.y + 1f * u)
        val giro = listOf(-3f, 2.5f, 0f, -1.5f, 3.5f, 0f)[j]
        clipRect(0f, 0f, s.w, base.y) {
            rotate(giro, Offset(r.center.x, base.y)) {
                drawRect(l.sombra(0.22f), r.topLeft + Offset(if (l.oscuro) -1.4f * u else 1.4f * u, 0.4f * u), r.size)
                papel(j, r, s, l)
            }
        }
    }

    /** Un papel que asoma por el canto, a la derecha: su base en la línea de su página. */
    private fun DrawScope.porElCanto(j: Int, s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U; val b = tablero(s)
        val t = hondo(j)
        val fy = if (j == 2) 0.3f else 0.62f
        val alto = (if (j == 2) 30f else 22f) * u
        val sale = (if (j == 2) 7f else 5f) * u
        val p = s.tr + b + (s.v - b) * t
        val base = Offset(p.x + (s.br.x - s.tr.x) * fy, s.tr.y + s.bh * fy)
        val r = Rect(base.x - 1f * u, base.y, base.x + sale, base.y + alto)
        clipRect(base.x, 0f, s.w, s.h) {
            drawRect(l.sombra(0.2f), r.topLeft + Offset(if (l.oscuro) -0.8f * u else 0.8f * u, 1.2f * u), r.size)
            papel(if (j == 2) 2 else 1, r, s, l)
        }
    }

    /** Un papel guardado, según su clase: 0 el telegrama, 1 la tarjeta, 2 el sobre de correo aéreo, 3 el talón y 4 el programa. */
    private fun DrawScope.papel(j: Int, r: Rect, s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U; val c = r.center
        val base = listOf(P.TELEGRAMA, P.TARJETA, P.SOBRE, P.TALON, P.MARFIL, P.TARJETA)[j % 6]
        val cara = l.c(base, c, piso = 0.12f)
        drawRect(cara, r.topLeft, r.size)
        drawRect(l.brillo(c, 0.4f), r.topLeft, Size(r.width, 0.5f * u))
        when (j % 6) {
            // El telegrama: las dos tiras de papel pegadas, con su renglón sin letras.
            0 -> for (k in 0 until 2) {
                val y = r.top + (2f + 3.4f * k) * u
                drawRect(mezcla(cara, Color.White, 0.5f), Offset(r.left + 3f * u, y), Size(r.width * (0.7f - 0.2f * k), 2.2f * u))
                drawLine(l.c(Color(0xFF6E6A62), c).copy(alpha = 0.5f), Offset(r.left + 4f * u, y + 1.1f * u), Offset(r.left + r.width * (0.64f - 0.2f * k), y + 1.1f * u), 0.4f * u)
            }
            // La tarjeta de visita: el canto dorado.
            1, 5 -> drawRect(l.c(P.ORO, c, piso = 0.15f), r.topLeft + Offset(0.8f * u, 0.8f * u), Size(r.width - 1.6f * u, r.height - 1.6f * u), style = Stroke(0.45f * u))
            // El sobre de correo aéreo: la orla de rombos rojos y azules por el borde.
            2 -> {
                val paso = 3f * u
                var y = r.top
                var k = 0
                while (y < r.bottom) {
                    val col = l.c(if (k % 2 == 0) P.ROJO else P.AZUL, c, piso = 0.12f)
                    drawPath(poligonoLibretaDeco(r.right - 2.2f * u, y, r.right, y + paso * 0.5f, r.right, y + paso, r.right - 2.2f * u, y + paso * 0.5f), col)
                    y += paso; k++
                }
            }
            // El talón: la orilla picada y el adorno escalonado.
            3 -> {
                for (k in 0 until 5) drawCircle(l.sombra(0.35f), 0.4f * u, Offset(r.right - 3f * u, r.top + (1.5f + 1.6f * k) * u))
                drawLine(l.c(P.GRANATE, c, piso = 0.12f).copy(alpha = 0.7f), Offset(r.left + 2f * u, r.top + 3f * u), Offset(r.right - 5f * u, r.top + 3f * u), 0.6f * u)
            }
            // El programa: la cabecera escalonada de oro.
            else -> {
                val oro = l.c(P.ORO, c, piso = 0.15f)
                drawLine(oro, Offset(r.left + 2f * u, r.top + 3f * u), Offset(r.right - 2f * u, r.top + 3f * u), 0.5f * u)
                drawRect(oro, Offset(c.x - 3f * u, r.top + 1.4f * u), Size(6f * u, 1.6f * u))
                drawRect(oro, Offset(c.x - 1.5f * u, r.top + 0.6f * u), Size(3f * u, 0.8f * u))
            }
        }
    }

    // ---------------------------------------------------------------- la primera página y la peana

    /**
     * La primera página (la que se ve al abrir): papel marfil con su cabecera escalonada de oro, los renglones sin letra y un
     * talón pegado con sus cuatro esquineros; la sombra del lomo a la izquierda.
     */
    private fun DrawScope.primeraPagina(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U
        val hoja = enTapa(s, 0f, 0f, s.bw, 0f, s.bw, s.bh, 0f, s.bh)
        val y = s.pie - s.bh * 0.5f
        drawPath(hoja, ancho(P.PAPEL, s.izq, s.der, y, l, piso = 0.3f))
        clipPath(hoja) {
            drawRect(Brush.horizontalGradient(listOf(l.sombra(0.4f), Color.Transparent), s.izq, s.izq + 16f * u), Offset(s.izq, s.pie - s.bh), Size(16f * u, s.bh))
        }
        val oro = l.c(P.ORO, Offset(s.cx, y), piso = 0.2f)
        val a = q(s, 22f * u, 15f * u); val b = q(s, s.bw - 12f * u, 15f * u)
        drawLine(oro, a, b, 0.7f * u)
        drawLine(oro, a + Offset(0f, 2f * u), b + Offset(0f, 2f * u), 0.35f * u)
        val m = Offset((a.x + b.x) / 2f, a.y)
        for (k in 0 until 3) drawRect(oro, Offset(m.x - (9f - 3f * k) * u, m.y - (1.6f + 1.6f * k) * u), Size((18f - 6f * k) * u, 1.6f * u))
        val raya = l.c(P.RAYA, Offset(s.cx, y), piso = 0.2f).copy(alpha = 0.55f)
        var yy = 32f * u
        while (yy < s.bh - 12f * u) {
            drawLine(raya, q(s, 22f * u, yy), q(s, s.bw - 12f * u, yy), 0.4f * u); yy += 9f * u
        }
        // El talón pegado, un poco torcido, con sus esquineros de laca.
        val t = q(s, 74f * u, 88f * u)
        val r = Rect(t.x - 20f * u, t.y - 10f * u, t.x + 20f * u, t.y + 10f * u)
        rotate(-4f, t) {
            drawRect(l.sombra(0.18f), r.topLeft + Offset(0.8f * u, 1f * u), r.size)
            papel(3, r, s, l)
            val laca = l.c(P.LACA_LUZ, t)
            listOf(r.topLeft, Offset(r.right, r.top), Offset(r.right, r.bottom), Offset(r.left, r.bottom)).forEachIndexed { i, p ->
                val sx = if (i == 0 || i == 3) 1f else -1f; val sy = if (i < 2) 1f else -1f
                drawPath(poligonoLibretaDeco(p.x - sx * 1f * u, p.y - sy * 1f * u, p.x + sx * 5f * u, p.y - sy * 1f * u, p.x - sx * 1f * u, p.y + sy * 5f * u), laca)
            }
        }
    }

    /**
     * Las caras de delante de las dos gradas de la peana, con el filete de oro de la de arriba y el escalonado de la de abajo, y
     * sus cabos de la derecha (de noche, hacia el aplique).
     */
    private fun DrawScope.peanaFrente(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U
        val f = Offset(3f * u, -2.2f * u)
        listOf(s.peanaBaja, s.peana).forEachIndexed { i, r ->
            val lado = poligonoLibretaDeco(r.right, r.top, r.right + f.x, r.top + f.y, r.right + f.x, r.bottom + f.y, r.right, r.bottom)
            drawPath(lado, if (l.oscuro) l.noche(P.LACA_CANTO, s.calido(r.center) * 1.3f, 0f) else mezcla(l.c(P.LACA, r.center), P.SOMBRA, 0.25f))
            drawRect(ancho(P.LACA_LUZ, r.left, r.right, r.center.y, l, piso = 0.04f), r.topLeft, r.size)
            drawRect(l.brillo(r.center, 0.3f), r.topLeft, Size(r.width, 0.6f * u))
            drawRect(l.filoFrio(r.center, 0.8f), r.topLeft, Size(1.2f * u, r.height))
            val oro = ancho(P.ORO, r.left, r.right, r.center.y, l, piso = 0.14f)
            if (i == 1) drawRect(oro, Offset(r.left + 2f * u, r.center.y), Size(r.width - 4f * u, 0.8f * u))
            else {
                val c = Offset(s.nx + s.v.x * 0.5f, r.center.y)
                val z = Path().apply {
                    moveTo(r.left + 3f * u, c.y + 1.4f * u); lineTo(c.x - 22f * u, c.y + 1.4f * u); lineTo(c.x - 22f * u, c.y); lineTo(c.x - 12f * u, c.y)
                    lineTo(c.x - 12f * u, c.y - 1.4f * u); lineTo(c.x + 12f * u, c.y - 1.4f * u); lineTo(c.x + 12f * u, c.y); lineTo(c.x + 22f * u, c.y)
                    lineTo(c.x + 22f * u, c.y + 1.4f * u); lineTo(r.right - 3f * u, c.y + 1.4f * u)
                }
                drawPath(z, oro, style = Stroke(0.7f * u))
            }
            drawRect(l.sombra(0.35f), Offset(r.left, r.bottom - 0.8f * u), Size(r.width, 0.8f * u))
        }
    }

    // ================================================================ la tapa de delante (en su imagen)

    /**
     * La tapa de delante, desplazada en [d] (el origen de su imagen): el canto del tablero arriba y a la derecha, la laca con sus
     * reflejos, el galuchat del lomo, el marco de oro escalonado, el sol de cáscara de huevo, las cantoneras de latón y la
     * cartela de marfil con el nombre y la cuenta; el grano del papel pintado encima.
     */
    fun DrawScope.tapa(e: EstadoLibreta, s: SitioLibretaDeco, l: LuzLibretaDeco, medidor: TextMeasurer, d: Offset) = translate(d.x, d.y) {
        cantos(s, l)
        laca(s, l)
        galuchat(s, l)
        marco(s, l)
        sol(s, l)
        cantoneras(s, l)
        cartela(e, s, l, medidor)
        clipPath(siluetaTapa(s)) { granoMueble(s.cajaTapa, l.oscuro, 0.6f) }
    }

    /** La silueta de la cara de la tapa (para recortar y, al abrir, para ensombrecerla). Se guarda la última. */
    private var silueta: Path? = null
    private var sitioSilueta: SitioLibretaDeco? = null

    fun siluetaTapa(s: SitioLibretaDeco): Path {
        if (sitioSilueta !== s || silueta == null) {
            silueta = poligonoLibretaDeco(s.tl.x, s.tl.y, s.tr.x, s.tr.y, s.br.x, s.br.y, s.bl.x, s.bl.y)
            sitioSilueta = s
        }
        return silueta!!
    }

    /** El canto del tablero de delante: arriba (con luz de día) y a la derecha (de día en sombra; de noche, hacia el aplique). */
    private fun DrawScope.cantos(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val b = tablero(s); val u = s.U
        val g = q(s, s.galuchat, 0f)
        val arriba = poligonoLibretaDeco(g.x, g.y, s.tr.x, s.tr.y, s.tr.x + b.x, s.tr.y + b.y, g.x + b.x, g.y + b.y)
        drawPath(arriba, if (l.oscuro) l.c(P.LACA_CANTO, s.tr, piso = 0.1f) else mezcla(l.c(P.LACA_CANTO, s.tl), P.LUZ, 0.2f))
        drawPath(arriba, l.brillo(s.tr, 0.3f))
        val lomo = poligonoLibretaDeco(s.tl.x, s.tl.y, g.x, g.y, g.x + b.x, g.y + b.y, s.tl.x + b.x, s.tl.y + b.y)
        drawPath(lomo, l.c(P.GALUCHAT_LUZ, s.tl, piso = 0.08f))
        val der = poligonoLibretaDeco(s.tr.x, s.tr.y, s.br.x, s.br.y, s.br.x + b.x, s.br.y + b.y, s.tr.x + b.x, s.tr.y + b.y)
        drawPath(der, Brush.verticalGradient(List(4) { i ->
            val p = Offset(s.der, s.tr.y + s.bh * i / 3f)
            if (l.oscuro) l.noche(P.LACA_CANTO, s.calido(p) * 1.4f, 0f) else mezcla(l.c(P.LACA, p), P.SOMBRA, 0.2f)
        }, s.tr.y, s.br.y))
        drawLine(l.brillo(s.tr, 0.4f), s.tr + Offset(0.3f * u, 0f), s.br + Offset(0.3f * u, 0f), 0.5f * u)
    }

    /**
     * La laca negra de la tapa: de día, el reflejo cálido de la pared arriba y dos brillos largos en diagonal (la luz de arriba a
     * la izquierda); de noche, el reflejo dorado del aplique a la derecha y un filo frío de la calle a la izquierda.
     */
    private fun DrawScope.laca(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U
        val cara = siluetaTapa(s)
        val y = s.pie - s.bh * 0.5f
        // De noche, la laca toma el aplique por la derecha (su propio negro virado a dorado) y el frío de la calle por la izquierda.
        val base = if (!l.oscuro) ancho(P.LACA, s.izq, s.der, y, l)
        else Brush.horizontalGradient(List(7) { i -> Offset(s.izq + s.bw * i / 6f, y).let { p -> l.noche(P.LACA, s.calido(p) * 1.15f, s.frio(p, true) * 0.45f) } }, s.izq, s.der)
        drawPath(cara, base)
        clipPath(cara) {
            val top = s.pie - s.bh
            if (!l.oscuro) {
                drawRect(Brush.verticalGradient(listOf(P.RAIZ.copy(alpha = 0.16f), Color.Transparent), top, top + s.bh * 0.45f), Offset(s.izq, top), Size(s.bw, s.bh * 0.45f))
                diagonal(s, 40f, 34f, P.LUZ.copy(alpha = 0.1f))
                diagonal(s, 74f, 9f, P.LUZ.copy(alpha = 0.13f))
            } else {
                // El reflejo de la pantalla del aplique en la laca: una mancha blanda, más alta que ancha, a la altura de la lámpara.
                val r = Offset(s.der - 7f * u, s.aplique.y)
                scale(1f, 2.2f, r) {
                    drawCircle(Brush.radialGradient(listOf(P.PANTALLA.copy(alpha = 0.3f), P.LLAMA.copy(alpha = 0.12f), Color.Transparent), r, 8f * u), 8f * u, r)
                }
            }
        }
    }

    /**
     * Un brillo largo de la laca en diagonal: arriba en [x] (en [U] desde el lomo), de [ancho] [U], corrido hacia abajo a la
     * izquierda; sin borde (se enciende hacia el medio y se apaga hacia los lados).
     */
    private fun DrawScope.diagonal(s: SitioLibretaDeco, x: Float, ancho: Float, color: Color) {
        val u = s.U
        val f = poligonoLibretaDeco(s.izq + x * u, s.pie - s.bh, s.izq + (x + ancho) * u, s.pie - s.bh, s.izq + (x + ancho - 60f) * u, s.pie, s.izq + (x - 60f) * u, s.pie)
        val y = s.pie - s.bh * 0.5f
        // El degradado va de través a la franja (la franja corre 60 a lo ancho por cada bh a lo alto).
        val k = 60f * u / s.bh
        val n = 1f / kotlin.math.sqrt(1f + k * k)
        val a = Offset(s.izq + (x - 30f) * u, y); val b = a + Offset(n, k * n) * (ancho * u * n)
        drawPath(f, Brush.linearGradient(listOf(Color.Transparent, color, color.copy(alpha = color.alpha * 0.6f), Color.Transparent), a, b))
    }

    /**
     * El galuchat del lomo (media encuadernación): verde celadón, más oscuro donde el lomo da la vuelta, con la canal de la
     * bisagra, el grano de perlas chicas y el filete de oro que lo separa de la laca.
     */
    private fun DrawScope.galuchat(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U; val gw = s.galuchat
        val franja = enTapa(s, 0f, 0f, gw, 0f, gw, s.bh, 0f, s.bh)
        val y = s.pie - s.bh * 0.45f
        val izq = l.c(P.GALUCHAT_OSC, Offset(s.izq, y), mira = true, piso = 0.1f)
        val medio = l.c(P.GALUCHAT, Offset(s.izq + gw * 0.6f, y), piso = 0.1f)
        drawPath(franja, Brush.horizontalGradient(listOf(izq, mezcla(izq, medio, 0.6f), medio, l.c(P.GALUCHAT, Offset(s.izq + gw, y), piso = 0.1f)), s.izq, s.izq + gw))
        clipPath(franja) {
            // El grano: perlas claras y, entre ellas, puntos hundidos.
            val claras = ArrayList<Offset>(240); val hondas = ArrayList<Offset>(160)
            val n = (s.bh / u * gw / u / 6f).toInt().coerceIn(120, 420)
            for (k in 0 until n) {
                val p = q(s, gw * azar(8101, k), s.bh * azar(8102, k))
                if (k % 3 == 0) hondas.add(p) else claras.add(p)
            }
            drawPath(granoLibretaDeco(claras, 0.55f * u), l.c(P.GALUCHAT_LUZ, Offset(s.izq + gw * 0.6f, y), piso = 0.12f).copy(alpha = 0.6f))
            drawPath(granoLibretaDeco(hondas, 0.3f * u), l.c(P.GALUCHAT_OSC, Offset(s.izq, y), piso = 0.08f).copy(alpha = 0.7f))
            // La canal de la bisagra y su filo de luz.
            drawLine(l.sombra(0.45f), q(s, 4.5f * u, 0f), q(s, 4.5f * u, s.bh), 1.2f * u)
            drawLine(l.brillo(Offset(s.izq, y), 0.35f), q(s, 5.6f * u, 0f), q(s, 5.6f * u, s.bh), 0.5f * u)
            drawLine(l.filoFrio(Offset(s.izq, y), 0.8f), q(s, 0.5f * u, 0f), q(s, 0.5f * u, s.bh), 0.9f * u)
        }
        drawLine(l.c(P.ORO, Offset(s.izq + gw, y), piso = 0.16f), q(s, gw, 0f), q(s, gw, s.bh), 1f * u)
        drawLine(l.brillo(Offset(s.izq + gw, y), 0.5f), q(s, gw - 0.3f * u, 0f), q(s, gw - 0.3f * u, s.bh), 0.35f * u)
    }

    /** El marco de oro escalonado de la laca y su filete fino por dentro. */
    private fun DrawScope.marco(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U
        val y = s.pie - s.bh * 0.5f
        val x0 = s.galuchat + 5f * u; val x1 = s.bw - 5f * u
        drawPath(escalonado(s, x0, 5f * u, x1, s.bh - 5f * u, 6f * u), ancho(P.ORO, s.izq, s.der, y, l, piso = 0.14f), style = Stroke(1.1f * u))
        drawPath(escalonado(s, x0 + 2.4f * u, 7.4f * u, x1 - 2.4f * u, s.bh - 7.4f * u, 6f * u), ancho(P.ORO_OSC, s.izq, s.der, y, l, piso = 0.12f), style = Stroke(0.45f * u))
    }

    /** El medio de la laca (entre el galuchat y el canto), en las medidas de la tapa. */
    private fun medio(s: SitioLibretaDeco): Float = (s.galuchat + s.bw) / 2f

    /**
     * El sol naciente de cáscara de huevo incrustada, en la mitad de abajo: el medio sol con su aro de oro, trece rayos (largos
     * de cáscara, cortos de oro) sobre una base escalonada de tres filetes; la cáscara cuarteada en teselas, con la laca en las
     * grietas.
     */
    private fun DrawScope.sol(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U
        val c = q(s, medio(s), s.bh - 18f * u)
        val r0 = 16f * u
        val cascara = l.c(P.CASCARA, c, piso = 0.2f)
        val oro = l.c(P.ORO, c, piso = 0.16f)
        val forma = Path().apply {
            addArc(Rect(c.x - r0, c.y - r0, c.x + r0, c.y + r0), 180f, 180f); lineTo(c.x - r0, c.y); close()
            val n = 13
            for (i in 0 until n) {
                if (i % 2 == 1) continue
                val a = Math.toRadians(180.0 + (i + 0.5) * 180.0 / n)
                val ri = r0 + 3.4f * u; val re = 52f * u
                val ai = 0.035; val ae = 0.06
                fun p(r: Float, ang: Double) = Offset(c.x + r * cos(ang).toFloat(), c.y + r * sin(ang).toFloat())
                val p0 = p(ri, a - ai); val p1 = p(re, a - ae); val p2 = p(re, a + ae); val p3 = p(ri, a + ai)
                moveTo(p0.x, p0.y); lineTo(p1.x, p1.y); lineTo(p2.x, p2.y); lineTo(p3.x, p3.y); close()
            }
        }
        val campo = escalonado(s, s.galuchat + 8.5f * u, 8.5f * u, s.bw - 8.5f * u, s.bh - 8.5f * u, 6f * u)
        clipPath(campo) {
            drawPath(forma, cascara)
            clipPath(forma) {
                drawRect(Brush.verticalGradient(listOf(P.LUZ.copy(alpha = if (l.oscuro) 0f else 0.15f), Color.Transparent), c.y - 52f * u, c.y), Offset(c.x - 52f * u, c.y - 52f * u), Size(104f * u, 52f * u))
                drawPath(rayasLibretaDeco(grietas(c, 52f * u, u)), mezcla(l.c(P.LACA, c), P.GRIETA, 0.35f).copy(alpha = 0.75f), style = Stroke(0.38f * u))
            }
            for (i in 0 until 13) {
                if (i % 2 == 0) continue
                val a = Math.toRadians(180.0 + (i + 0.5) * 180.0 / 13)
                drawLine(oro, Offset(c.x + (r0 + 4f * u) * cos(a).toFloat(), c.y + (r0 + 4f * u) * sin(a).toFloat()),
                    Offset(c.x + 40f * u * cos(a).toFloat(), c.y + 40f * u * sin(a).toFloat()), 0.9f * u)
            }
        }
        drawArc(oro, 180f, 180f, false, Offset(c.x - r0 - 1.7f * u, c.y - r0 - 1.7f * u), Size(2 * r0 + 3.4f * u, 2 * r0 + 3.4f * u), style = Stroke(1f * u))
        // La base escalonada.
        listOf(36f, 26f, 16f).forEachIndexed { k, m ->
            drawRect(oro, Offset(c.x - m * u, c.y + (1.2f + 2.6f * k) * u), Size(2f * m * u, 1.1f * u))
        }
        drawRect(l.brillo(c, 0.4f), Offset(c.x - 36f * u, c.y + 1.2f * u), Size(72f * u, 0.35f * u))
    }

    /** Las grietas de la cáscara de huevo: una red de teselas irregulares de unos 3 [u], alrededor de [c] hasta [r]. */
    private fun grietas(c: Offset, r: Float, u: Float): List<Offset> {
        val paso = 3.1f * u
        val nx = (2f * r / paso).toInt() + 1; val ny = (r / paso).toInt() + 1
        fun p(i: Int, j: Int): Offset {
            val k = i * 131 + j * 17
            return Offset(c.x - r + i * paso + paso * 0.7f * (azar(8201, k) - 0.5f), c.y - r + j * paso + paso * 0.7f * (azar(8202, k) - 0.5f))
        }
        val puntos = ArrayList<Offset>(nx * ny * 4)
        for (i in 0..nx) for (j in 0..ny) {
            val a = p(i, j)
            if (i < nx && azar(8203, i * 7 + j * 101) < 0.86f) { puntos.add(a); puntos.add(p(i + 1, j)) }
            if (j < ny && azar(8204, i * 11 + j * 97) < 0.86f) { puntos.add(a); puntos.add(p(i, j + 1)) }
        }
        return puntos
    }

    /**
     * Las cantoneras de latón de las dos puntas del canto, escalonadas en tres gradas (el marco anida en sus escalones), con su
     * vuelta sobre el canto del tablero. De día, el claro arriba a la izquierda; de noche, encendidas por el aplique.
     */
    private fun DrawScope.cantoneras(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U; val w = s.bw; val h = s.bh; val b = tablero(s)
        val k = 3f * u
        listOf(true, false).forEach { arriba ->
            val y0 = if (arriba) 0f else h
            val sy = if (arriba) 1f else -1f
            val forma = enTapa(s, w - 3 * k, y0, w, y0, w, y0 + sy * 3 * k, w - k, y0 + sy * 3 * k, w - k, y0 + sy * 2 * k, w - 2 * k, y0 + sy * 2 * k,
                w - 2 * k, y0 + sy * k, w - 3 * k, y0 + sy * k)
            val p = q(s, w - k, y0 + sy * k)
            val laton = l.c(P.ORO, p, piso = 0.2f)
            translate(if (l.oscuro) -0.8f * u else 0.8f * u, 0.9f * u) { drawPath(forma, l.sombra(0.4f)) }
            drawPath(forma, laton)
            drawPath(forma, Brush.linearGradient(listOf(if (l.oscuro) Color.Transparent else P.LUZ.copy(alpha = 0.4f), Color.Transparent,
                if (l.oscuro) P.LLAMA.copy(alpha = (0.5f * s.calido(p)).coerceIn(0f, 1f)) else P.SOMBRA.copy(alpha = 0.22f)),
                q(s, w - 3 * k, y0), q(s, w, y0 + sy * 3 * k)))
            drawPath(forma, mezcla(laton, P.ORO_OSC, 0.5f), style = Stroke(0.4f * u))
            // La vuelta sobre el canto del tablero.
            val e = q(s, w, y0); val e2 = q(s, w, y0 + sy * 3 * k)
            drawPath(poligonoLibretaDeco(e.x, e.y, e2.x, e2.y, e2.x + b.x, e2.y + b.y, e.x + b.x, e.y + b.y),
                if (l.oscuro) l.noche(P.ORO, s.calido(p) * 1.3f, 0f, 0.2f) else mezcla(laton, P.SOMBRA, 0.25f))
            if (arriba) {
                val f = q(s, w - 3 * k, 0f)
                drawPath(poligonoLibretaDeco(f.x, f.y, e.x, e.y, e.x + b.x, e.y + b.y, f.x + b.x, f.y + b.y), mezcla(laton, P.ORO_LUZ, if (l.oscuro) 0.2f else 0.45f))
            }
        }
    }

    /**
     * La cartela de laca marfil de esquinas escalonadas, arriba: el filete de oro de dentro, el nombre en tinta de laca (en uno o
     * dos renglones), una raya de oro con su rombo y la cuenta (en dos renglones si trae « · »). De noche, es lo más claro de la
     * libreta: guarda casi todo su color y toma el del aplique.
     */
    private fun DrawScope.cartela(e: EstadoLibreta, s: SitioLibretaDeco, l: LuzLibretaDeco, medidor: TextMeasurer) {
        val u = s.U
        val m = medio(s)
        val x0 = m - 42f * u; val x1 = m + 42f * u
        val y0 = 13f * u; val y1 = 63f * u
        val forma = escalonado(s, x0, y0, x1, y1, 7f * u)
        val c = q(s, m, (y0 + y1) / 2f)
        fun marfil(p: Offset) = l.c(P.MARFIL, p, piso = 0.62f)
        drawPath(forma, Brush.horizontalGradient(listOf(marfil(q(s, x0, 38f * u)), marfil(c), marfil(q(s, x1, 38f * u))), q(s, x0, 0f).x, q(s, x1, 0f).x))
        clipPath(forma) {
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, P.SOMBRA.copy(alpha = if (l.oscuro) 0.1f else 0.07f)), c.y, q(s, m, y1).y),
                Offset(q(s, x0, 0f).x, c.y), Size(84f * u, (y1 - y0) / 2f))
        }
        val oro = l.c(P.ORO, c, piso = 0.2f)
        drawPath(forma, oro, style = Stroke(1f * u))
        drawPath(escalonado(s, x0 + 2.6f * u, y0 + 2.6f * u, x1 - 2.6f * u, y1 - 2.6f * u, 5f * u), oro, style = Stroke(0.5f * u))
        // El nombre, la raya con su rombo y la cuenta.
        val tinta = l.c(P.TINTA, c, piso = 0.9f)
        val tx0 = q(s, x0 + 7f * u, 0f).x; val tx1 = q(s, x1 - 7f * u, 0f).x
        val top = s.pie - s.bh
        val renglones = partir(medidor, e.nombre, tx1 - tx0, 14f)
        if (renglones.size == 1) linea(medidor, renglones[0], Rect(tx0, top + 18f * u, tx1, top + 36f * u), tinta, 14f)
        else {
            linea(medidor, renglones[0], Rect(tx0, top + 16.5f * u, tx1, top + 29.5f * u), tinta, 13f)
            linea(medidor, renglones[1], Rect(tx0, top + 28.5f * u, tx1, top + 41.5f * u), tinta, 13f)
        }
        val yr = top + 44.5f * u
        drawLine(oro, Offset(tx0 + 8f * u, yr), Offset(c.x - 4f * u, yr), 0.6f * u)
        drawLine(oro, Offset(c.x + 4f * u, yr), Offset(tx1 - 8f * u, yr), 0.6f * u)
        drawPath(poligonoLibretaDeco(c.x, yr - 2f * u, c.x + 2.4f * u, yr, c.x, yr + 2f * u, c.x - 2.4f * u, yr), oro)
        val i = e.cuenta.indexOf(" · ")
        if (i > 0) {
            linea(medidor, e.cuenta.substring(0, i), Rect(tx0, top + 46.5f * u, tx1, top + 53.5f * u), tinta, 9.5f, FontWeight.Bold)
            linea(medidor, e.cuenta.substring(i + 3), Rect(tx0, top + 53f * u, tx1, top + 60f * u), tinta, 8.5f)
        } else linea(medidor, e.cuenta, Rect(tx0, top + 47f * u, tx1, top + 59f * u), tinta, 9.5f, FontWeight.Bold)
    }

    /** Un renglón en la letra del tema, achicado si no cabe y centrado en [r]. */
    private fun DrawScope.linea(medidor: TextMeasurer, texto: String, r: Rect, color: Color, tam: Float, peso: FontWeight = FontWeight.Bold) {
        val capa = capaEn(medidor, texto, r, LetraExtra.pasaje, color, tam, peso = peso, minimo = 6.5f) ?: return
        drawText(capa, topLeft = Offset(r.center.x - capa.size.width / 2f, r.center.y - capa.size.height / 2f))
    }

    /** El nombre en un renglón si cabe a [tam]; si no, en dos, cortado en el espacio más cerca del medio. */
    private fun partir(medidor: TextMeasurer, texto: String, ancho: Float, tam: Float): List<String> {
        val estilo = TextStyle(fontFamily = LetraExtra.pasaje, fontSize = tam.sp, fontWeight = FontWeight.Bold)
        if (medidor.measure(texto, estilo, maxLines = 1, softWrap = false).size.width <= ancho) return listOf(texto)
        val espacios = texto.indices.filter { texto[it] == ' ' }
        if (espacios.isEmpty()) return listOf(texto)
        val corte = espacios.minByOrNull { abs(it - texto.length / 2) } ?: return listOf(texto)
        return listOf(texto.substring(0, corte), texto.substring(corte + 1))
    }

    // ================================================================ en cada dibujo: el listón y la cinta

    /** Lo de delante, ya hecho (los caminos y los colores), para el sitio y el modo con que se hizo. */
    private class Delante(val s: SitioLibretaDeco, val hojas: Int) {
        val liston = Path(); val cabo = Path(); val cintas = ArrayList<Pair<Path, Color>>(2)
        val sombrasCinta = ArrayList<Path>(2); val pliegues = ArrayList<Rect>(2)
        var cara: Brush? = null
        var luz = Color.Transparent; var oscuro = Color.Transparent; var ladoCabo = Color.Transparent
        var sombra = Color.Transparent; var pliegue = Color.Transparent
    }

    private val hechos = arrayOfNulls<Delante>(2)

    /**
     * El listón de níquel donde apoya el pie de la libreta (por delante de la tapa, con sus cabos escalonados) y la cinta de seda
     * de registro, jade, que cuelga por delante (con 60 páginas o más, también una granate). No crea caminos ni pinceles en cada
     * dibujo: los hace una vez por sitio y modo.
     */
    fun DrawScope.delante(s: SitioLibretaDeco, oscuro: Boolean, hojas: Int) {
        val i = if (oscuro) 1 else 0
        val d = hechos[i]?.takeIf { it.s === s && it.hojas == hojas } ?: hacer(s, oscuro, hojas).also { hechos[i] = it }
        val r = s.liston
        drawPath(d.cabo, d.ladoCabo)
        drawPath(d.liston, d.cara!!)
        drawRect(d.luz, r.topLeft, Size(r.width, 0.7f * s.U))
        drawRect(d.oscuro, Offset(r.left, r.bottom - 0.8f * s.U), Size(r.width, 0.8f * s.U))
        d.sombrasCinta.forEach { drawPath(it, d.sombra) }
        d.cintas.forEach { (p, c) -> drawPath(p, c) }
        d.pliegues.forEach { drawRect(d.pliegue, it.topLeft, it.size) }
    }

    private fun hacer(s: SitioLibretaDeco, oscuro: Boolean, hojas: Int): Delante {
        val l = LuzLibretaDeco(s, oscuro)
        val u = s.U; val r = s.liston
        val d = Delante(s, hojas)
        // El listón con sus cabos escalonados.
        d.liston.addPath(poligonoLibretaDeco(r.left, r.top, r.right, r.top, r.right, r.bottom, r.left, r.bottom))
        listOf(r.left - 3f * u, r.right).forEach { x ->
            d.liston.addPath(poligonoLibretaDeco(x, r.top - 1f * u, x + 3f * u, r.top - 1f * u, x + 3f * u, r.bottom + 0.6f * u, x, r.bottom + 0.6f * u))
        }
        d.cabo.addPath(poligonoLibretaDeco(r.right + 3f * u, r.top - 1f * u, r.right + 4.6f * u, r.top - 2.2f * u, r.right + 4.6f * u, r.bottom - 0.6f * u, r.right + 3f * u, r.bottom + 0.6f * u))
        d.cara = Brush.horizontalGradient(List(6) { k -> l.c(P.NIQUEL, Offset(r.left + r.width * k / 5f, r.center.y), mira = k == 0, piso = 0.1f) }, r.left - 3f * u, r.right + 3f * u)
        d.ladoCabo = if (oscuro) l.noche(P.NIQUEL, s.calido(Offset(r.right, r.center.y)) * 1.3f, 0f) else mezcla(P.NIQUEL_OSC, P.SOMBRA, 0.3f)
        d.luz = if (oscuro) P.LLAMA.copy(alpha = 0.5f) else P.NIQUEL_LUZ
        d.oscuro = l.c(P.NIQUEL_OSC, r.center)
        d.sombra = l.sombra(0.35f)
        // Las cintas: cuelgan del listón, por delante, con la punta en cola de golondrina.
        val cuantas = if (hojas >= 60) 2 else 1
        for (k in 0 until cuantas) {
            val x = s.izq + s.bw * 0.64f + k * 6.5f * u
            val largo = (if (k == 0) 15f else 10.5f) * u
            val an = 4f * u
            val cinta = poligonoLibretaDeco(x, r.top - 0.6f * u, x + an, r.top - 0.6f * u, x + an + 1.4f * u, s.pie + largo, x + an * 0.5f + 1.4f * u, s.pie + largo - 2.6f * u,
                x + 1.4f * u, s.pie + largo)
            val dx = if (oscuro) -1.2f * u else 1.2f * u
            d.sombrasCinta.add(Path().apply { addPath(cinta, Offset(dx, 0.6f * u)) })
            d.cintas.add(cinta to l.c(if (k == 0) P.JADE else P.GRANATE, Offset(x, s.pie), piso = 0.16f))
            d.pliegues.add(Rect(x, r.top - 0.6f * u, x + an, r.top + 0.8f * u))
        }
        d.pliegue = l.sombra(0.3f)
        return d
    }
}
