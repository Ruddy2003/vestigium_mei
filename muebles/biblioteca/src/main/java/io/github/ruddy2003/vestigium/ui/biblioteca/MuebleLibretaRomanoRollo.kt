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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import io.github.ruddy2003.vestigium.ui.Letra
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaRomano as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/** El contraste (WCAG) entre dos colores. */
internal fun contrasteRomano(a: Color, b: Color): Float {
    val la = a.luminance(); val lb = b.luminance()
    return (maxOf(la, lb) + 0.05f) / (minOf(la, lb) + 0.05f)
}

/** [tinta] sobre [fondo], ahondada hacia [honda] lo justo para leerse a 4.5 a 1 o más. */
internal fun legibleRomano(fondo: Color, tinta: Color, honda: Color): Color {
    var c = tinta
    var k = 0
    while (contrasteRomano(fondo, c) < 4.5f && k < 10) { k++; c = mezcla(tinta, honda, k / 10f) }
    return c
}

/**
 * El volumen abierto en el pupitre de la libreta de Roma antigua: la hoja tendida con su rúbrica, su cuenta y sus columnas, el
 * cálamo encima, el rollo de lo escrito a la izquierda (con el sillybos y la correa que caen por el listón) y la esponja. Todo eso
 * va en la imagen guardada; el rollo en blanco de la derecha se pinta encima en cada dibujo ([enBlanco]), porque es lo que se
 * mueve al abrirse.
 */
internal object RolloLibretaRomano {

    fun DrawScope.volumen(e: EstadoLibreta, s: SitioLibretaRomano, l: LuzLibretaRomano, medidor: TextMeasurer) {
        hoja(s, l)
        columnas(e, s, l)
        rubrica(e, s, l, medidor)
        calamo(e, s, l)
        correa(s, l)
        rollo(s, l, s.xIzq, s.dIzq, 2 + (s.lleno * 12f).toInt(), P.HUESO, espiral = true, fuerza = 0.8f, luna = 1f)
        sillybos(s, l)
        esponja(s, l)
    }

    /**
     * El rollo en blanco, corrido [ab] de lo abierto (de 0, cerrado, a 1): al abrirse corre a la derecha y deja papiro nuevo. De
     * noche está pegado a la lucerna: su flanco derecho la recibe de lleno.
     */
    fun DrawScope.enBlanco(s: SitioLibretaRomano, l: LuzLibretaRomano, ab: Float) {
        val x = s.xDer + 20f * s.U * suaveRomano(ab)
        rollo(s, l, x, s.dDer, 5, P.EBANO, espiral = false, fuerza = 0.9f, luna = 0f)
    }

    // ---------------------------------------------------------------- la hoja

    /** Los bordes visibles de la hoja a la altura [y] (del rollo escrito al rollo en blanco). */
    private fun izq(s: SitioLibretaRomano, y: Float) = s.enTablero(s.hojaIzq, y)
    private fun der(s: SitioLibretaRomano, y: Float) = s.enTablero(s.hojaDer, y)

    /** La hoja tendida: de debajo del rollo escrito a debajo del rollo en blanco, con su luz, sus fibras y sus junturas. */
    private fun DrawScope.hoja(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val a = s.hojaArriba; val b = s.hojaAbajo
        val x0 = s.xIzq; val x1 = s.xDer + 9f * U
        val forma = Path().apply {
            moveTo(s.enTablero(x0, a), a); lineTo(s.enTablero(x1, a), a); lineTo(s.enTablero(x1, b), b); lineTo(s.enTablero(x0, b), b); close()
        }
        // Su sombra en el tablero: de día abajo a la derecha; de noche, a la izquierda.
        val dx = if (l.oscuro) -1.6f * U else 1.4f * U
        drawPath(Path().apply { addPath(forma, Offset(dx, 1.4f * U)) }, l.sombra(0.3f))
        val r = Rect(s.enTablero(x0, b), a, s.enTablero(x1, b), b)
        clipPath(forma) {
            mapaLuzRomano(r, 3f * U) { p -> l.hoja(P.PAPIRO, p) }
            // Las fibras de la cara escrita, a lo ancho: tramos sueltos de largo distinto, no renglones.
            var y = a + 1.2f * U; var k = 0
            while (y < b) {
                var x = r.left + r.width * 0.3f * azar(5204, k)
                var m = 0
                while (x < r.right) {
                    val largo = r.width * (0.15f + 0.35f * azar(5205, k * 5 + m))
                    val c = l.hoja(P.FIBRA, Offset(x + largo / 2f, y)).copy(alpha = 0.05f + 0.1f * azar(5200, k * 5 + m))
                    drawLine(c, Offset(x, y), Offset(x + largo, y + (azar(5201, k + m) - 0.5f) * 0.6f * U), (0.3f + 0.35f * azar(5202, k)) * U)
                    x += largo + r.width * 0.12f * azar(5206, k * 5 + m); m++
                }
                y += (1.7f + 1.6f * azar(5203, k)) * U; k++
            }
            // Las junturas de las hojas pegadas (la kollesis), cada tanto, de arriba abajo.
            var xj = s.hojaIzq + 38f * U
            while (xj < s.hojaDer - 4f * U) {
                val p = Offset(s.enTablero(xj, (a + b) / 2f), (a + b) / 2f)
                drawLine(l.hoja(P.PAPIRO_SOMBRA, p).copy(alpha = 0.18f), Offset(s.enTablero(xj, a), a), Offset(s.enTablero(xj, b), b), 0.4f * U)
                drawLine(l.hoja(mezcla(P.PAPIRO, P.SOL, 0.4f), p).copy(alpha = 0.22f), Offset(s.enTablero(xj + 1.4f * U, a), a), Offset(s.enTablero(xj + 1.4f * U, b), b), 1.6f * U)
                xj += 46f * U
            }
        }
        // Los cantos de arriba y de abajo, un poco más oscuros, y la luz del de arriba.
        drawLine(l.hoja(P.PAPIRO_CANTO, Offset(s.cx, b)), Offset(s.enTablero(x0, b), b), Offset(s.enTablero(x1, b), b), 0.6f * U)
        drawLine(l.hoja(P.PAPIRO_SOMBRA, Offset(s.cx, a)), Offset(s.enTablero(x0, a), a), Offset(s.enTablero(x1, a), a), 0.5f * U)
    }

    // ---------------------------------------------------------------- las columnas y la rúbrica

    /** Cuántas columnas caben a la vista (de 1 a 4) y cuántas se ven de verdad. */
    private fun columnasALaVista(s: SitioLibretaRomano, hojas: Int): Int {
        val caben = ((s.hojaDer - s.hojaIzq - 40f * s.U) / (32f * s.U)).toInt().coerceIn(1, 4)
        return minOf(hojas, caben)
    }

    /** Dónde empieza (en el borde de delante) la columna [j] de las [n] que se ven, con lo corrido si hay más escondidas. */
    private fun inicioColumna(s: SitioLibretaRomano, hojas: Int, n: Int, j: Int): Float =
        s.hojaIzq + 5f * s.U + j * 32f * s.U - (if (hojas > n) 14f * s.U else 0f)

    /** La tinta de los renglones: un pardo negro de hollín, que en el papiro se ve algo menos negra que la de la cuenta. */
    private val TRAZO = Color(0xFF3A2618)

    /** Las filas de las columnas: de dónde a dónde, y cuántas. */
    private const val FILAS = 9

    private fun filaY(s: SitioLibretaRomano, i: Int) = (94.5f + 3.9f * i) * s.U

    /**
     * Las últimas columnas escritas: renglones de trazos sin forma de letra, sobre las pautas secas del rayado; la más nueva, a
     * medias, donde descansa el cálamo. Las de más atrás, un poco más desvaídas. Con pulso de mano: el cálamo se moja cada tantos
     * trazos (sale negro y grueso y se va secando), los trazos y los huecos son de largo desigual y se tuercen apenas, cada renglón
     * arranca un poco más a la izquierda que el de arriba (las columnas de los papiros se inclinan así), el borde derecho queda
     * desparejo, un párrafo acaba en un renglón corto y alguna columna empieza con un trazo de minio. Cada columna guarda su mano
     * aunque se corra: la suerte va con su número, no con su sitio.
     */
    private fun DrawScope.columnas(e: EstadoLibreta, s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val n = columnasALaVista(s, e.hojas)
        if (n <= 0) return
        val clipI = izq(s, filaY(s, 0))
        for (j in 0 until n) {
            val x0 = inicioColumna(s, e.hojas, n, j)
            val ultima = j == n - 1
            val filas = if (ultima) 5 else FILAS
            val alfa = 0.9f - 0.12f * (n - 1 - j)
            val cn = (e.hojas - n + j) % 997
            // Las pautas: dos rayas secas a los lados de la columna.
            for (xx in listOf(x0 - 1f * U, x0 + 25f * U)) {
                val y0 = filaY(s, 0) - 3f * U; val y1 = filaY(s, FILAS - 1) + 2f * U
                drawLine(l.hoja(P.PAPIRO_SOMBRA, Offset(s.enTablero(xx, y0), y0)).copy(alpha = 0.3f), Offset(maxOf(clipI, s.enTablero(xx, y0)), y0), Offset(maxOf(clipI, s.enTablero(xx, y1)), y1), 0.35f * U)
            }
            var tinta = 1f
            for (i in 0 until filas) {
                val y = filaY(s, i)
                val parrafo = !ultima && i < filas - 2 && azar(5211, cn * 11 + i) > 0.86f
                val fin = when {
                    i == filas - 1 -> if (ultima) 14f else 7f + 12f * azar(5210, cn * 11 + i)
                    parrafo -> 6f + 9f * azar(5212, cn * 11 + i)
                    else -> 22.6f + 1.8f * azar(5213, cn * 11 + i)
                }
                var x = -0.24f * i + 0.5f * (azar(5214, cn * 11 + i) - 0.5f)
                var k = 0
                val deriva = (azar(5215, cn * 11 + i) - 0.5f) * 0.5f * U
                while (x < fin - 1f) {
                    val q = cn * 131 + i * 17 + k
                    if (azar(5216, q) > 0.86f) tinta = 1f
                    val minio = i == 0 && k == 0 && azar(5217, cn) > 0.6f
                    val largo = minOf(if (minio) 3.2f + 1.8f * azar(5220, q) else 1.2f + 4.6f * azar(5220, q), fin - x).coerceAtLeast(0.6f)
                    val ya = y + (azar(5230, q) - 0.5f) * 0.4f * U + deriva * x / 24f
                    val yb = ya + (azar(5231, q) - 0.5f) * 0.5f * U
                    val pa = Offset(s.enTablero(x0 + x * U, ya), ya); val pb = Offset(s.enTablero(x0 + (x + largo) * U, yb), yb)
                    if (pb.x > clipI + 0.5f * U) {
                        val base = if (minio) mezcla(P.MINIO, TRAZO, 0.15f) else TRAZO
                        val c = l.hoja(base, pa).copy(alpha = alfa * (0.58f + 0.42f * tinta))
                        drawLine(c, Offset(maxOf(pa.x, clipI), pa.y), pb, (0.46f + 0.4f * tinta + 0.12f * azar(5250, q)) * U, StrokeCap.Round)
                    }
                    tinta *= 0.88f - 0.08f * azar(5251, q)
                    val hueco = azar(5260, q)
                    x += largo + 0.45f + 1.3f * hueco * hueco; k++
                }
            }
        }
    }

    /** Dónde queda la punta del cálamo: al final del último renglón de la columna nueva o, sin columnas, en lo limpio. */
    private fun puntaCalamo(e: EstadoLibreta, s: SitioLibretaRomano): Offset {
        val n = columnasALaVista(s, e.hojas)
        if (n <= 0) { val y = 112f * s.U; return Offset(s.enTablero(s.hojaIzq + 34f * s.U, y), y) }
        val x0 = inicioColumna(s, e.hojas, n, n - 1)
        val y = filaY(s, 4)
        return Offset(s.enTablero(x0 + 15f * s.U, y), y - 0.4f * s.U)
    }

    /** La rúbrica: el nombre en minio, una raya y la cuenta en tinta, en lo alto de la hoja; siempre a 4.5 a 1 o más. */
    private fun DrawScope.rubrica(e: EstadoLibreta, s: SitioLibretaRomano, l: LuzLibretaRomano, medidor: TextMeasurer) {
        val U = s.U
        val ym = 66.5f * U
        val caja = Rect(izq(s, ym) + 7f * U, 60f * U, der(s, ym) - 7f * U, 73f * U)
        val fondo = l.hoja(P.PAPIRO, caja.center)
        val minio = legibleRomano(fondo, l.hoja(P.MINIO, caja.center), Color(0xFF3A0B08))
        capaEn(medidor, e.nombre.uppercase(), caja, Letra.inscripcion, minio, 12.5f, peso = FontWeight.Bold, espaciado = 0.8f, minimo = 8f)?.let { capa ->
            drawText(capa, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
            // La raya bajo el nombre, del ancho del nombre, con un punto en cada punta.
            val y = 75.2f * U
            val m = capa.size.width / 2f + 4f * U
            drawLine(minio.copy(alpha = 0.8f), Offset(caja.center.x - m, y), Offset(caja.center.x + m, y), 0.5f * U)
            drawCircle(minio, 0.8f * U, Offset(caja.center.x - m - 2f * U, y)); drawCircle(minio, 0.8f * U, Offset(caja.center.x + m + 2f * U, y))
        }
        val ym2 = 82f * U
        val caja2 = Rect(izq(s, ym2) + 6f * U, 77.5f * U, der(s, ym2) - 6f * U, 87f * U)
        val tinta = legibleRomano(l.hoja(P.PAPIRO, caja2.center), l.hoja(P.TINTA, caja2.center), Color(0xFF0A0604))
        capaEn(medidor, e.cuenta, caja2, Letra.garamond, tinta, 10.5f, minimo = 7f)?.let { capa ->
            drawText(capa, topLeft = Offset(caja2.center.x - capa.size.width / 2f, caja2.center.y - capa.size.height / 2f))
        }
    }

    // ---------------------------------------------------------------- el cálamo

    /** El cálamo, descansando en la hoja con la punta en el renglón que se estaba escribiendo, y su sombra. */
    private fun DrawScope.calamo(e: EstadoLibreta, s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val punta = puntaCalamo(e, s)
        val cola = punta + Offset(34f * U, 21f * U)
        val dx = if (l.oscuro) -2.2f * U else 1.8f * U
        drawLine(l.sombra(0.32f), punta + Offset(dx * 0.4f, 0.8f * U), cola + Offset(dx, 2.6f * U), 2f * U, StrokeCap.Round)
        val p = (punta + cola) / 2f
        drawLine(l.hoja(P.CANA, p), punta + Offset(3.4f * U, 2.1f * U), cola, 2f * U, StrokeCap.Round)
        drawLine(l.filoIzq(p, 0.6f), punta + Offset(4f * U, 1.6f * U), cola + Offset(-0.6f * U, -0.8f * U), 0.5f * U)
        drawLine(l.filoDer(p, 0.7f), punta + Offset(4.4f * U, 2.9f * U), cola + Offset(0.2f * U, 0.6f * U), 0.5f * U)
        // Los nudos de la caña.
        listOf(0.45f, 0.8f).forEach { f ->
            val q = punta + (cola - punta) * f
            drawLine(l.c(mezcla(P.CANA, P.NOGAL, 0.45f), q), q + Offset(0.6f * U, -1f * U), q + Offset(-0.6f * U, 1f * U), 0.7f * U)
        }
        // La punta tallada y negra de tinta, y la gota que dejó en el renglón.
        drawPath(Path().apply {
            moveTo(punta.x, punta.y); lineTo(punta.x + 4f * U, punta.y + 1.4f * U); lineTo(punta.x + 3f * U, punta.y + 2.9f * U); close()
        }, l.c(P.TINTA, punta))
        drawCircle(l.c(P.TINTA, punta).copy(alpha = 0.75f), 0.7f * U, punta + Offset(-0.6f * U, 0.2f * U))
    }

    // ---------------------------------------------------------------- los rollos

    /**
     * Un rollo tumbado en el tablero, de [d] de grueso, con su medio en [x] en el borde de delante (el escorzo lo inclina hacia
     * atrás): la perilla de arriba, el cuerpo con su luz de cilindro, el cabo de delante con la espiral de sus [vueltas] (si
     * [espiral]; si no, unos anillos) y la perilla de delante. Su sombra: de día a la derecha; de noche, a la izquierda. De noche
     * guarda su color de papiro ([LuzLibretaRomano.papiro]): la lucerna ([fuerza]) lo enciende por la derecha, más arriba (cerca de
     * la llama) que abajo, y [luna] le pone el filo frío en el borde que mira al vano.
     */
    private fun DrawScope.rollo(s: SitioLibretaRomano, l: LuzLibretaRomano, x: Float, d: Float, vueltas: Int, perilla: Color, espiral: Boolean, fuerza: Float, luna: Float) {
        val U = s.U
        val arriba = s.rolloArriba; val abajo = s.rolloAbajo
        val giro = Math.toDegrees(atan2((s.enTablero(x, arriba) - x).toDouble(), (abajo - arriba).toDouble())).toFloat()
        val e = d * 0.34f
        val p = Offset(x, (arriba + abajo) / 2f)
        rotate(giro, Offset(x, abajo)) {
            // La sombra en la hoja o en el tablero, y el pliegue de la hoja que entra en el rollo.
            if (!l.oscuro) drawRect(Brush.horizontalGradient(listOf(l.sombra(0.34f), l.sombra(0f)), x + d / 2f - 1f * U, x + d / 2f + 6f * U), Offset(x + d / 2f - 1f * U, arriba), Size(7f * U, abajo - arriba + e / 2f))
            else drawRect(Brush.horizontalGradient(listOf(l.sombra(0f), l.sombra(0.5f)), x - d / 2f - 8f * U, x - d / 2f + 1f * U), Offset(x - d / 2f - 8f * U, arriba), Size(9f * U, abajo - arriba + e / 2f))
            // La perilla de atrás, que asoma por arriba.
            perillaRollo(l, Offset(x, arriba - e * 0.2f - 4.6f * U), 2.3f * U, perilla, U, fuerza, luna)
            val tonos = l.papiro(P.PAPIRO, p, fuerza, luna)
            val brocha = Brush.horizontalGradient(tonos, x - d / 2f, x + d / 2f)
            drawOval(brocha, Offset(x - d / 2f, arriba - e / 2f), Size(d, e))
            drawRect(brocha, Offset(x - d / 2f, arriba), Size(d, abajo - arriba))
            // De noche, la luz de la lucerna baja por el rollo: abajo, lejos de la llama, se apaga un poco.
            if (l.oscuro) drawRect(Brush.verticalGradient(listOf(tonos[1].copy(alpha = 0f), tonos[1].copy(alpha = 0.3f * s.calido(p) * fuerza)), arriba, abajo), Offset(x - d / 2f, arriba), Size(d, abajo - arriba))
            // Las fibras de la vuelta de fuera.
            for (k in 0 until 4) {
                val y = arriba + (abajo - arriba) * (0.15f + 0.22f * k)
                drawLine(if (l.oscuro) tonos[1].copy(alpha = 0.3f) else l.c(P.FIBRA, p).copy(alpha = 0.22f), Offset(x - d / 2f + 0.5f * U, y), Offset(x + d / 2f - 0.5f * U, y + 0.3f * U), 0.4f * U)
            }
            if (l.oscuro && luna > 0f) drawLine(l.filoLuna(p, 0.16f * luna), Offset(x - d / 2f + 1.7f * U, arriba), Offset(x - d / 2f + 1.7f * U, abajo), 2.6f * U)
            drawLine(if (l.oscuro && luna > 0f) l.filoLuna(p, 0.72f * luna) else l.filoIzq(p, 0.7f), Offset(x - d / 2f + 0.5f * U, arriba), Offset(x - d / 2f + 0.5f * U, abajo), 0.7f * U)
            drawLine(l.filoDer(p, 0.8f), Offset(x + d / 2f - 0.6f * U, arriba), Offset(x + d / 2f - 0.6f * U, abajo), 0.7f * U)
            cabo(s, l, x, abajo, d, e, vueltas, espiral, p, fuerza, luna)
            perillaRollo(l, Offset(x, abajo + e / 2f + 4f * U), 2.8f * U, perilla, U, fuerza, luna)
        }
    }

    /** El cabo de delante de un rollo: el canto de las vueltas, la espiral (o los anillos) y el ombligo del umbilicus. */
    private fun DrawScope.cabo(s: SitioLibretaRomano, l: LuzLibretaRomano, x: Float, y: Float, d: Float, e: Float, vueltas: Int, espiral: Boolean, p: Offset, fuerza: Float, luna: Float) {
        val U = s.U
        val c = l.papiro(P.PAPIRO_CANTO, p, fuerza, luna)
        drawOval(Brush.horizontalGradient(c, x - d / 2f, x + d / 2f), Offset(x - d / 2f, y - e / 2f), Size(d, e))
        val linea = if (l.oscuro) c[1].copy(alpha = 0.85f) else l.c(mezcla(P.PAPIRO_CANTO, P.NOGAL_OSC, 0.45f), p).copy(alpha = 0.75f)
        if (espiral) {
            val giro = Path()
            val pasos = (vueltas * 18).coerceAtLeast(18)
            val r0 = 1.2f * U; val r1 = d / 2f - 0.5f * U
            for (k in 0..pasos) {
                val t = k / pasos.toFloat()
                val ang = t * vueltas * 2.0 * Math.PI
                val r = r0 + (r1 - r0) * t
                val px = x + r * cos(ang).toFloat(); val py = y + r * (e / d) * sin(ang).toFloat()
                if (k == 0) giro.moveTo(px, py) else giro.lineTo(px, py)
            }
            drawPath(giro, linea, style = Stroke(0.4f * U))
        } else {
            for (k in 1..3) { val f = k / 4f; drawOval(linea, Offset(x - d / 2f * f, y - e / 2f * f), Size(d * f, e * f), style = Stroke(0.4f * U)) }
        }
        drawOval((if (l.oscuro) c[3] else mezcla(c[1], P.SOL, 0.2f)).copy(alpha = 0.6f), Offset(x - d / 2f, y - e / 2f), Size(d, e), style = Stroke(0.5f * U))
    }

    /**
     * Una perilla del umbilicus: el palito, la bola torneada con su anillo y su brillo (de día, a la izquierda; de noche, del lado
     * de la lucerna, o de la luna en el rollo que mira al vano).
     */
    private fun DrawScope.perillaRollo(l: LuzLibretaRomano, c: Offset, r: Float, base: Color, U: Float, fuerza: Float, luna: Float) {
        val col = l.papiro(base, c, fuerza, luna)
        val noche = l.oscuro
        drawRect(col[2], Offset(c.x - 0.8f * U, c.y - r * 1.4f), Size(1.6f * U, r * 2.8f))
        drawCircle(Brush.horizontalGradient(col, c.x - r, c.x + r), r, c)
        drawLine(if (noche) col[1] else col[3], Offset(c.x - r * 0.9f, c.y + r * 0.2f), Offset(c.x + r * 0.9f, c.y + r * 0.2f), 0.4f * U)
        val brillo = if (!noche) col[1] else if (luna > 0f) col[0] else col[3]
        drawCircle(brillo.copy(alpha = 0.8f), r * 0.32f, c + Offset((if (noche && luna <= 0f) 0.35f else -0.35f) * r, -r * 0.35f))
    }

    // ---------------------------------------------------------------- lo que cae por el listón

    /** La correa de púrpura del rollo escrito, suelta: sale de debajo del rollo y cae por el listón y la faja. */
    private fun DrawScope.correa(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val x = s.xIzq - s.dIzq * 0.2f - 1f * U
        val camino = Path().apply {
            moveTo(x, s.rolloAbajo - 6f * U)
            cubicTo(x - 1f * U, s.liston, x + 2f * U, s.listonFrente + 2f * U, x - 0.5f * U, s.faja.top + 4f * U)
            quadraticTo(x - 2.5f * U, s.faja.top + 10f * U, x + 1.4f * U, s.faja.bottom + 3f * U)
        }
        val dx = if (l.oscuro) -1.6f * U else 1.4f * U
        drawPath(Path().apply { addPath(camino, Offset(dx, 1.2f * U)) }, l.sombra(0.38f), style = Stroke(2.8f * U, cap = StrokeCap.Butt))
        val p = Offset(x, s.faja.top)
        drawPath(camino, l.c(P.PURPURA, p), style = Stroke(2.8f * U, cap = StrokeCap.Butt))
        drawPath(camino, l.filoIzq(p, 0.4f), style = Stroke(0.5f * U))
        drawPath(camino, l.filoDer(p, 0.5f), style = Stroke(0.4f * U))
    }

    /** El sillybos de minio, colgado de la perilla de delante del rollo escrito, que cae por delante del listón. Sin letras. */
    private fun DrawScope.sillybos(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val perilla = Offset(s.xIzq, s.rolloAbajo + s.dIzq * 0.17f + 4f * U)
        val tope = Offset(s.xIzq + 5.5f * U, s.listonFrente + 0.5f * U)
        val dx = if (l.oscuro) -1.6f * U else 1.5f * U
        drawLine(l.c(P.HUESO, perilla).copy(alpha = 0.85f), perilla + Offset(0.6f * U, 1.6f * U), tope + Offset(-1.5f * U, 1f * U), 0.5f * U)
        drawLine(l.c(P.HUESO, perilla).copy(alpha = 0.85f), perilla + Offset(1f * U, 1.6f * U), tope + Offset(2f * U, 1f * U), 0.5f * U)
        rotate(-5f, tope) {
            val r = Rect(tope.x - 6f * U, tope.y + 0.6f * U, tope.x + 6f * U, tope.y + 18f * U)
            drawRect(l.sombra(0.4f), r.topLeft + Offset(dx, 1.4f * U), r.size)
            val c = l.c(P.MINIO, r.center)
            drawRect(c, r.topLeft, r.size)
            drawRect(l.c(mezcla(P.MINIO, P.NOGAL_OSC, 0.4f), r.center), r.topLeft, r.size, style = Stroke(0.5f * U))
            drawLine(l.c(mezcla(P.MINIO, P.SOL, 0.35f), r.center), Offset(r.left + 1.4f * U, r.top + 2.2f * U), Offset(r.right - 1.4f * U, r.top + 2.2f * U), 0.5f * U)
            drawLine(l.filoIzq(r.center, 0.5f), r.topLeft, r.bottomLeft, 0.6f * U)
            drawLine(l.filoDer(r.center, 0.6f), r.topRight, r.bottomRight, 0.6f * U)
            drawCircle(l.c(mezcla(P.MINIO, P.NOGAL_OSC, 0.5f), r.center), 0.8f * U, Offset(r.center.x, r.top + 1.2f * U))
        }
    }

    /** La esponja de borrar en el listón, a la derecha: un terrón poroso con su sombra. */
    private fun DrawScope.esponja(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val c = Offset(s.cx + 46f * U, s.liston - 2.6f * U)
        val forma = Path()
        val n = 14
        for (k in 0..n) {
            val a = 2.0 * Math.PI * k / n
            val f = 0.82f + 0.3f * azar(5260, k % n)
            val px = c.x + 6f * U * f * cos(a).toFloat(); val py = c.y + 4.4f * U * f * sin(a).toFloat() * (if (sin(a) > 0) 0.7f else 1f)
            if (k == 0) forma.moveTo(px, py) else forma.lineTo(px, py)
        }
        forma.close()
        val dx = if (l.oscuro) -2f * U else 2f * U
        drawOval(l.sombra(0.4f), Offset(c.x - 6f * U + dx, c.y + 1.2f * U), Size(13f * U, 3.4f * U))
        val col = l.cilindro(P.ESPONJA, c)
        drawPath(forma, Brush.horizontalGradient(col, c.x - 6f * U, c.x + 6f * U))
        for (k in 0 until 11) {
            val q = c + Offset((azar(5261, k) - 0.5f) * 9f * U, (azar(5262, k) - 0.6f) * 5.4f * U)
            drawCircle(col[3].copy(alpha = 0.7f), (0.35f + 0.4f * azar(5263, k)) * U, q)
        }
        drawCircle(col[1].copy(alpha = 0.6f), 1.2f * U, c + Offset(-2.4f * U, -1.8f * U))
    }
}
