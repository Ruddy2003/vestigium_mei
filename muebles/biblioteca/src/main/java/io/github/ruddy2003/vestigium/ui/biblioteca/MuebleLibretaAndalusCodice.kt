package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import io.github.ruddy2003.vestigium.ui.biblioteca.ColorLibretaAndalus.PAPEL
import io.github.ruddy2003.vestigium.ui.biblioteca.ColorLibretaAndalus.PIEL
import io.github.ruddy2003.vestigium.ui.biblioteca.ColorLibretaAndalus.PIEL_CLARA
import io.github.ruddy2003.vestigium.ui.biblioteca.ColorLibretaAndalus.PIEL_HONDA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.ANIL
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.CARMESI
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.CEDRO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.CEDRO_LUZ
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.CEDRO_OSC
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.ORO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.SEDA_VERDE
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.TINTA
import io.github.ruddy2003.vestigium.ui.biblioteca.SitioLibretaAndalus.Companion.EN_TABLA
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.vetas
import io.github.ruddy2003.vestigium.ui.muebles.LUZ_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas
import kotlin.math.PI
import kotlin.math.cos

/**
 * El «Manuscrito de momentos» de Al-Ándalus y su atril de mesa: el códice de cordobán verde hondo, encuadernado a la manera
 * andalusí (el lomo a la izquierda, como el libro del día; a la derecha, la solapa que tapa el canto y dobla su lengüeta sobre la
 * tapa), recostado en la tabla inclinada del atril de cedro y de pie en su listón. Se ven la tapa, la cabeza (las hojas, las
 * tapas, la cabezada de seda en zigzag del lado del lomo) y el canto cubierto por la solapa.
 */
internal object CodiceLibretaAndalus {

    /** Las sedas de los registros que asoman por la cabeza, una más cada tanto (de 1 a 5). */
    private val SEDAS = arrayOf(CARMESI, ColorLibretaAndalus.AZAFRAN, ANIL, SEDA_VERDE, CARMESI)

    // ---------------------------------------------------------------- el atril

    /** La tabla inclinada del atril (lo que asoma a los lados del códice), su costado derecho y su sombra en el tablero. */
    fun DrawScope.atril(s: SitioLibretaAndalus, l: LuzLibretaAndalus) {
        val U = s.U; val t = s.tabla
        val p0 = PincelAndalus(l)
        // La sombra del atril en el tablero: de día, a la derecha; de noche, la del candil, a la izquierda.
        val dx = if (l.oscuro) -12f * U else 7f * U
        drawRect(p0.sombra(0.3f), Offset(t.left + dx, s.mesa + 2f * U), Size(t.width + 9f * U, s.frente - s.mesa - 3f * U))
        // El costado derecho: un triángulo de tabla que va de la punta de arriba de la tabla al tablero, hacia el muro.
        val mejilla = Path().apply {
            moveTo(t.right - 0.5f * U, t.top + 5f * U); quadraticTo(t.right + 2f * U, t.top + 4f * U, t.right + 4f * U, t.top + 12f * U)
            lineTo(t.right + 14f * U, s.mesa + 2f * U); lineTo(t.right - 0.5f * U, t.bottom); close()
        }
        val rm = Rect(t.right, t.top, t.right + 14f * U, t.bottom)
        drawPath(mejilla, brochaAndalus(p0, CEDRO, rm, sol = 0.35f, vela = 1f))
        clipPath(mejilla) { vetas(rm, p0.c(CEDRO_OSC, t.center).porAndalus(0.3f), 2211, densidad = 0.7f, vertical = true, grosor = 0.6f) }
        drawPath(TrazoAndalus.borde(mejilla, -1f * U, 0f), if (l.oscuro) p0.filo(0.7f, Offset(t.right + 4f * U, s.llama.y)) else p0.sombra(0.2f))
        conPanoAndalus(l, { s.enPlano(it, EN_TABLA) }, s.tabla.inflate(2f * U)) { p -> tabla(s, p) }
    }

    private fun DrawScope.tabla(s: SitioLibretaAndalus, p: PincelAndalus) {
        val U = s.U; val t = s.tabla
        // La tabla, con las esquinas de arriba redondas en oreja.
        val r6 = 6f * U
        val cara = Path().apply {
            moveTo(t.left, t.bottom); lineTo(t.left + 1f * U, t.top + r6)
            quadraticTo(t.left + 1.2f * U, t.top - 0.6f * U, t.left + 1.6f * U + r6, t.top)
            lineTo(t.right - 1.6f * U - r6, t.top)
            quadraticTo(t.right - 1.2f * U, t.top - 0.6f * U, t.right - 1f * U, t.top + r6)
            lineTo(t.right, t.bottom); close()
        }
        drawPath(cara, brochaAndalus(p, CEDRO, t, sol = 0.85f, vela = 0.8f))
        clipPath(cara) {
            vetas(t, p.c(CEDRO_OSC, t.center).porAndalus(0.32f), 2212, densidad = 0.8f, vertical = true, grosor = 0.7f, ondulacion = 0.6f)
            // El canto de arriba de la tabla, redondo, con su filo, y la moldura que corre por los bordes.
            drawRect(brochaAndalus(p, CEDRO_LUZ, t, sol = 1f, vela = 0.6f), Offset(t.left, t.top), Size(t.width, 2.6f * U))
            drawRect(p.filo(0.5f, t.topLeft), Offset(t.left, t.top), Size(t.width, 0.8f * U))
            drawRect(p.sombra(0.3f), Offset(t.left, t.top + 2.6f * U), Size(t.width, 0.7f * U))
            drawRect(p.sombra(0.22f), Offset(t.left + 3.4f * U, t.top + 5f * U), Size(0.6f * U, t.height))
            drawRect(p.frio(0.6f), Offset(t.left, t.top), Size(1.5f * U, t.height))
        }
    }

    /** El listón de delante del atril, en el que el códice está de pie: la cara de arriba con su luz y el frente. */
    fun DrawScope.liston(s: SitioLibretaAndalus, l: LuzLibretaAndalus) {
        val U = s.U; val r = s.liston
        val p0 = PincelAndalus(l)
        drawRect(p0.sombra(0.35f), Offset(r.left + (if (l.oscuro) -4f else 3f) * U, r.bottom - 0.5f * U), Size(r.width, 2.6f * U))
        // (El `let` es lo que quedó de la antigua llamada a [conPanoAndalus]; no cambia nada y se puede quitar.)
        p0.let { p ->
            drawRect(brochaAndalus(p, CEDRO, r, sol = 0.75f, vela = 0.95f), r.topLeft, r.size)
            drawRect(brochaAndalus(p, CEDRO_LUZ, r, sol = 1f, vela = 0.7f), r.topLeft, Size(r.width, 2.4f * U))
            // La luz de la celosía en el listón, sin trama, como en la mesa: blanda, desde la punta de la izquierda.
            val luz = l.pano(CEDRO_LUZ, r.center, sol = 1f)
            drawRect(Brush.horizontalGradient(listOf(luz.copy(alpha = 0.72f), luz.copy(alpha = 0.4f), luz.copy(alpha = 0f)), r.left, s.cx - 20f * U), r.topLeft, r.size)
            drawRect(p.filo(0.55f, r.center), r.topLeft, Size(r.width, 0.8f * U))
            drawRect(p.sombra(0.28f), Offset(r.left, r.top + 2.4f * U), Size(r.width, 0.6f * U))
            drawRect(p.sombra(0.25f), Offset(r.left, r.bottom - 1.6f * U), Size(r.width, 1.6f * U))
            vetas(Rect(r.left, r.top + 3f * U, r.right, r.bottom - 1.6f * U), p.c(CEDRO_OSC, r.center).porAndalus(0.3f), 2213, densidad = 0.6f, grosor = 0.6f, ondulacion = 0.3f)
            // Las dos puntas torneadas.
            for (x in floatArrayOf(r.left, r.right)) {
                val c = Offset(x, r.center.y)
                drawCircle(p.c(CEDRO, c, sol = 0.8f), 3.2f * U, c)
                drawCircle(p.filo(0.45f, c), 1.1f * U, c - Offset(1.2f * U, 1.2f * U))
            }
        }
    }

    // ---------------------------------------------------------------- el códice

    fun DrawScope.codice(e: EstadoLibreta, s: SitioLibretaAndalus, l: LuzLibretaAndalus, medidor: TextMeasurer) {
        sombraEnTabla(s, l)
        canto(s, PincelAndalus(l))
        cabeza(e, s, PincelAndalus(l))
        tapaDelante(e, s, PincelAndalus(l), medidor, conLengua = true)
        registros(e, s, PincelAndalus(l))
    }

    /** La sombra del códice en lo que asoma de la tabla: de día a la derecha, de noche (el candil) a la izquierda. */
    private fun DrawScope.sombraEnTabla(s: SitioLibretaAndalus, l: LuzLibretaAndalus) {
        val U = s.U
        val sil = s.silueta()
        clipRect(s.tabla.left, s.tabla.top, s.tabla.right + 9f * U, s.tabla.bottom) {
            if (!l.oscuro) {
                translate(6f * U, 2.6f * U) { drawPath(sil, l.sombra(0.2f)) }
                translate(3f * U, 1.3f * U) { drawPath(sil, l.sombra(0.16f)) }
            } else {
                withTransform({ scale(1.06f, 1.06f, s.llama) }) { drawPath(sil, l.sombra(0.4f)) }
            }
        }
    }

    /** El canto, tapado por la solapa de cuero que lo envuelve: mira a la derecha (al candil de noche, a la sombra de día). */
    private fun DrawScope.canto(s: SitioLibretaAndalus, p: PincelAndalus) {
        val U = s.U; val v = s.v
        val a = s.esqTD; val b = s.esqBD
        val cara = Path().apply { moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(b.x + v.x, b.y + v.y); lineTo(a.x + v.x, a.y + v.y); close() }
        val r = Rect(a.x, a.y + v.y, b.x + v.x, b.y)
        drawPath(cara, brochaAndalus(p, PIEL, r, sol = 0.3f, vela = 1f))
        // Dos filetes en seco a lo largo y el filo de la arista con la tapa.
        val f = Path()
        for (t in floatArrayOf(0.3f, 0.72f)) { f.moveTo(a.x + v.x * t, a.y + v.y * t + 2f * U); f.lineTo(b.x + v.x * t, b.y + v.y * t - 2f * U) }
        drawPath(f, p.c(PIEL_HONDA, b), style = Stroke(0.6f * U))
        drawLine(p.c(ORO, b, sol = 0.5f, vela = 1f).porAndalus(0.8f), Offset(a.x + v.x * 0.5f, a.y + v.y * 0.5f + 3f * U), Offset(b.x + v.x * 0.5f, b.y + v.y * 0.5f - 3f * U), 0.5f * U)
        if (p.oscuro) {
            drawPath(TrazoAndalus.borde(cara, -1.2f * U, 0f), p.filo(0.55f, b))
        } else {
            drawPath(cara, p.sombra(0.12f))
            drawLine(LUZ_MUEBLE.copy(alpha = 0.3f), a, Offset(a.x + v.x, a.y + v.y), 0.7f * U)
        }
        // La lengüeta sale de la solapa a media altura: el doblez se ve como un bulto en la arista.
        val d0 = s.enTapa(1f, 0.4f); val d1 = s.enTapa(1f, 0.8f)
        drawLine(p.sombra(0.3f), d0 + Offset(0.8f * U, 0f), d1 + Offset(0.8f * U, 0f), 1.4f * U)
    }

    /**
     * La cabeza: el borde de la tapa de delante y el de la de atrás, las hojas entre ellas (con sus capas) y, del lado del lomo,
     * la cabezada de seda tejida en zigzag. Mira arriba: de día, a la luz; de noche, lejos del candil.
     */
    private fun DrawScope.cabeza(e: EstadoLibreta, s: SitioLibretaAndalus, p: PincelAndalus) {
        val U = s.U; val v = s.v
        val a = s.esqTI; val b = s.esqTD
        fun en(fx: Float, fv: Float) = Offset(a.x + (b.x - a.x) * fx + v.x * fv, a.y + v.y * fv)
        fun cuad(f0: Float, f1: Float, x0: Float = 0f, x1: Float = 1f) = Path().apply {
            val q0 = en(x0, f0); val q1 = en(x1, f0); val q2 = en(x1, f1); val q3 = en(x0, f1)
            moveTo(q0.x, q0.y); lineTo(q1.x, q1.y); lineTo(q2.x, q2.y); lineTo(q3.x, q3.y); close()
        }
        val r = Rect(a.x, a.y + v.y, b.x + v.x, a.y)
        val g = (s.g / U).coerceAtLeast(1f)
        val tabla = (1.4f / g).coerceAtMost(0.3f)
        drawPath(cuad(0f, 1f), brochaAndalus(p, PIEL, r, sol = 1f, vela = 0.25f))
        val hojas = cuad(tabla, 1f - tabla, 0.012f, 1f)
        drawPath(hojas, brochaAndalus(p, PAPEL, r, sol = 1f, vela = 0.3f, claro = true))
        // Las capas de los cuadernillos: rayas finas a lo largo, más cuantas más hojas.
        val capas = Path()
        val n = (2 + e.hojas / 30).coerceIn(2, 9)
        for (k in 1 until n) {
            val f = tabla + (1f - 2f * tabla) * (k + (azar(e.hojas, k) - 0.5f) * 0.3f) / n
            val q0 = en(0.02f, f); val q1 = en(1f, f)
            capas.moveTo(q0.x, q0.y); capas.lineTo(q1.x, q1.y)
        }
        drawPath(capas, p.c(CEDRO, r.center, vela = 0.3f).porAndalus(0.3f), style = Stroke(0.4f * U))
        drawPath(TrazoAndalus.borde(hojas, 0f, -0.7f * U), p.sombra(0.18f))
        // La cabezada: seda carmesí y azafrán en zigzag, a lo ancho del lomo.
        val cab = cuad(0f, 1f, 0f, (3.2f * U / (b.x - a.x)).coerceAtMost(0.08f))
        drawPath(cab, p.c(CARMESI, a, sol = 1f, vela = 0.3f))
        val zig = Path()
        val pasos = (g / 1.6f).toInt().coerceIn(3, 16)
        for (k in 0..pasos) {
            val q = en(if (k % 2 == 0) 0.012f else 0.05f, k / pasos.toFloat())
            if (k == 0) zig.moveTo(q.x, q.y) else zig.lineTo(q.x, q.y)
        }
        drawPath(zig, p.c(ColorLibretaAndalus.AZAFRAN, a, sol = 1f, vela = 0.3f), style = Stroke(0.7f * U))
        if (!p.oscuro) drawLine(LUZ_MUEBLE.copy(alpha = 0.55f), en(0f, 1f), en(1f, 1f), 0.8f * U)
        else drawLine(p.frio(0.3f), en(0f, 1f), en(1f, 1f), 0.7f * U)
        // Con muchos folios, unos sueltos que asoman doblados por la cabeza.
        val sueltos = ((e.hojas - 40) / 55).coerceIn(0, 3)
        for (k in 0 until sueltos) {
            val fx = floatArrayOf(0.34f, 0.74f, 0.16f)[k]
            val q = en(fx, 0.45f + 0.15f * k)
            val alto = (6f + 3f * azar(e.hojas, 40 + k)) * U
            rotate(floatArrayOf(-6f, 5f, -3f)[k], q) {
                val hoja = Rect(q.x - 9f * U, q.y - alto, q.x + 9f * U, q.y + 0.5f * U)
                drawRect(p.claro(PAPEL, q, sol = 1f, vela = 0.5f), hoja.topLeft, hoja.size)
                drawRect(p.sombra(0.16f), Offset(hoja.left, hoja.bottom - alto * 0.4f), Size(hoja.width, alto * 0.4f))
                drawLine(p.c(TINTA, q).porAndalus(0.35f), Offset(hoja.left + 2.5f * U, hoja.top + 2f * U), Offset(hoja.right - 3f * U, hoja.top + 2f * U), 0.4f * U)
            }
        }
    }

    /** Las sedas que marcan los folios: salen de la cabeza, cuelgan por la tapa y acaban en una borlita. */
    private fun DrawScope.registros(e: EstadoLibreta, s: SitioLibretaAndalus, p: PincelAndalus) {
        val U = s.U
        val n = (1 + (s.lleno * 4.2f).toInt()).coerceIn(1, 5)
        val pos = floatArrayOf(0.22f, 0.66f, 0.44f, 0.84f, 0.56f)
        for (k in 0 until n) {
            val sale = Offset(s.esqTI.x + (s.esqTD.x - s.esqTI.x) * pos[k] + s.v.x * 0.5f, s.esqTI.y + s.v.y * 0.5f)
            val largo = (8f + 4f * azar(e.hojas + 3, k)) * U
            val cae = Offset(sale.x - s.v.x * 0.45f + (azar(9, k) - 0.5f) * 3f * U, s.tapa.top + largo)
            val hilo = Path().apply { moveTo(sale.x, sale.y); quadraticTo(sale.x - s.v.x * 0.2f, sale.y - 3f * U, cae.x + 0.6f * U, s.tapa.top + 1.5f * U); lineTo(cae.x, cae.y) }
            val c = p.c(SEDAS[k], cae, sol = 0.9f, vela = 0.8f)
            translate(if (p.oscuro) -0.7f * U else 0.9f * U, 0.9f * U) { drawPath(hilo, p.sombra(0.3f), style = Stroke(0.9f * U)) }
            drawPath(hilo, c, style = Stroke(0.9f * U))
            val borla = Path().apply { moveTo(cae.x - 0.6f * U, cae.y - 0.8f * U); lineTo(cae.x + 0.6f * U, cae.y - 0.8f * U); lineTo(cae.x + 1.5f * U, cae.y + 3.6f * U); lineTo(cae.x - 1.5f * U, cae.y + 3.6f * U); close() }
            drawPath(borla, c)
            drawLine(p.sombra(0.35f), Offset(cae.x - 1f * U, cae.y + 0.2f * U), Offset(cae.x + 1f * U, cae.y + 0.2f * U), 0.6f * U)
        }
    }

    /**
     * La tapa de delante: el cordobán con su luz, el marco gofrado en seco con su punteado de oro, el filete de oro, las
     * cantoneras, la cartela del nombre, la almendra con sus colgantes, la cartela de la cuenta y, con [conLengua], la lengüeta de
     * la solapa doblada sobre ella. Todo en unidades de la tapa (118 por 150) puestas en su trapecio.
     */
    fun DrawScope.tapaDelante(e: EstadoLibreta, s: SitioLibretaAndalus, p: PincelAndalus, medidor: TextMeasurer, conLengua: Boolean) {
        val U = s.U
        val cara = trapecio(s, 0f, 0f, 118f, 150f)
        drawPath(cara, brochaAndalus(p, PIEL, s.tapa, sol = 0.85f, vela = 0.95f))
        clipPath(cara) {
            pinceladas(s.tapa, if (p.oscuro) Color(0xFF6F8C88) else Color(0xFF6FA287), 9001, 16, U, 0.07f)
            pinceladas(s.tapa, PIEL_HONDA, 9002, 12, U, 0.12f)
            // La luz de la celosía en el cuero, sin trama: un resplandor blando abajo a la izquierda (de día, el sol; de noche, la
            // luna), debajo del marco y de las cartelas, que quedan limpias.
            val foco = tt(s, 8f, 108f)
            val brillo = p.l.pano(PIEL, foco, sol = 1f)
            val fuerza = if (p.oscuro) 0.8f else 0.95f
            drawRect(Brush.radialGradient(listOf(brillo.copy(alpha = fuerza), brillo.copy(alpha = fuerza * 0.5f), brillo.copy(alpha = 0f)), foco, 86f * U), s.tapa.topLeft, s.tapa.size)
            // El canto de la tabla, redondo: de día, luz arriba y a la izquierda; de noche, el candil a la derecha y la luna fría a la izquierda.
            // (El códice ya no tiene pasada bajo el paño, así que aquí [p] nunca va al sol: `p.alSol` siempre es falso y sobra.)
            if (!p.oscuro || p.alSol) {
                drawPath(TrazoAndalus.borde(cara, 1.3f * U, 1.3f * U), p.filo(0.42f, s.tapa.topLeft))
                drawPath(TrazoAndalus.borde(cara, -1.6f * U, -1.6f * U), p.sombra(0.3f))
            } else {
                drawPath(TrazoAndalus.borde(cara, -1.4f * U, 0f), p.filo(0.75f, s.esqBD))
                drawPath(TrazoAndalus.borde(cara, 1.8f * U, 0f), p.frio(0.6f))
                drawPath(TrazoAndalus.borde(cara, 0f, 1.4f * U), p.sombra(0.3f))
            }
        }
        marco(s, p)
        cartela(s, p, 11f, 12.5f, 107f, 50f, 7f)
        almendra(s, p)
        cartela(s, p, 11f, 117f, 107f, 145f, 6f)
        textos(e, s, p, medidor)
        if (conLengua) lengua(s, p)
    }

    /** Un trapecio de la tapa dado en sus unidades. */
    private fun trapecio(s: SitioLibretaAndalus, x0: Float, y0: Float, x1: Float, y1: Float): Path = Path().apply {
        val a = tt(s, x0, y0); val b = tt(s, x1, y0); val c = tt(s, x1, y1); val d = tt(s, x0, y1)
        moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
    }

    private fun tt(s: SitioLibretaAndalus, x: Float, y: Float): Offset = s.enTapa(x / 118f, y / 150f)

    /** El marco: dos filetes gofrados en seco con el punteado de oro entre ellos, el filete de oro y las cantoneras. */
    private fun DrawScope.marco(s: SitioLibretaAndalus, p: PincelAndalus) {
        val U = s.U
        val hondo = brochaAndalus(p, PIEL_HONDA, s.tapa, sol = 0.85f, vela = 0.8f)
        val oro = brochaAndalus(p, ORO, s.tapa, sol = 0.9f, vela = 1f)
        drawPath(trapecio(s, 4f, 4f, 114f, 146f), hondo, style = Stroke(0.9f * U))
        drawPath(trapecio(s, 8f, 8f, 110f, 142f), hondo, style = Stroke(0.9f * U))
        drawPath(trapecio(s, 10.5f, 10.5f, 107.5f, 139.5f), oro, style = Stroke(0.7f * U))
        val puntos = Path()
        fun punto(x: Float, y: Float) { val q = tt(s, x, y); puntos.addOval(Rect(q.x - 0.55f * U, q.y - 0.55f * U, q.x + 0.55f * U, q.y + 0.55f * U)) }
        var x = 6f
        while (x <= 112f) { punto(x, 6f); punto(x, 144f); x += 3.6f }
        var y = 9.6f
        while (y <= 140.4f) { punto(6f, y); punto(112f, y); y += 3.6f }
        drawPath(puntos, oro)
        // Las cantoneras: un triángulo de lados curvos en cada esquina, en seco con el filo de oro y un punto.
        val esquinas = Path()
        for ((cx, cy) in listOf(10.5f to 10.5f, 107.5f to 10.5f, 107.5f to 139.5f, 10.5f to 139.5f)) {
            val sx = if (cx < 59f) 1f else -1f; val sy = if (cy < 75f) 1f else -1f
            val a = tt(s, cx, cy); val b = tt(s, cx + sx * 15f, cy); val c = tt(s, cx, cy + sy * 15f)
            val m = tt(s, cx + sx * 5.5f, cy + sy * 5.5f)
            esquinas.moveTo(a.x, a.y); esquinas.lineTo(b.x, b.y); esquinas.quadraticTo(m.x, m.y, c.x, c.y); esquinas.close()
        }
        drawPath(esquinas, hondo)
        drawPath(esquinas, oro, style = Stroke(0.6f * U))
    }

    /** Una cartela de piel clara de puntas en pico (como la del libro del día), con su filete de oro y la línea de tinta. */
    private fun DrawScope.cartela(s: SitioLibretaAndalus, p: PincelAndalus, x0: Float, y0: Float, x1: Float, y1: Float, pico: Float) {
        val U = s.U
        val ym = (y0 + y1) / 2f
        fun forma(e: Float) = Path().apply {
            val q = listOf(tt(s, x0 + e, ym), tt(s, x0 + pico + e * 0.4f, y0 + e), tt(s, x1 - pico - e * 0.4f, y0 + e), tt(s, x1 - e, ym), tt(s, x1 - pico - e * 0.4f, y1 - e), tt(s, x0 + pico + e * 0.4f, y1 - e))
            moveTo(q[0].x, q[0].y); for (k in 1 until q.size) lineTo(q[k].x, q[k].y); close()
        }
        val fuera = forma(0f)
        val r = Rect(tt(s, x0, y0), tt(s, x1, y1))
        translate(if (p.oscuro && !p.alSol) -0.6f * U else 0.7f * U, 0.9f * U) { drawPath(fuera, p.sombra(0.35f)) }
        drawPath(fuera, brochaAndalus(p, PIEL_CLARA, r, sol = 0.9f, vela = 0.85f, claro = true))
        drawPath(fuera, brochaAndalus(p, ORO, r, sol = 0.9f, vela = 1f), style = Stroke(1f * U))
        drawPath(forma(2.2f), p.c(TINTA, r.center).porAndalus(0.45f), style = Stroke(0.45f * U))
        if (!p.oscuro) drawPath(TrazoAndalus.borde(fuera, 0f, 0.9f * U), LUZ_MUEBLE.copy(alpha = 0.35f))
    }

    /**
     * La almendra del centro, gofrada en seco con su retícula de rombos de oro (inventada) y un rombito en medio, con un colgante
     * arriba y otro abajo.
     */
    private fun DrawScope.almendra(s: SitioLibretaAndalus, p: PincelAndalus) {
        val U = s.U
        val c = tt(s, 59f, 83.5f)
        val hw = 15.5f * U; val hh = 24f * U
        val forma = Path().apply {
            moveTo(c.x, c.y - hh)
            cubicTo(c.x + hw * 1.32f, c.y - hh * 0.5f, c.x + hw * 1.32f, c.y + hh * 0.5f, c.x, c.y + hh)
            cubicTo(c.x - hw * 1.32f, c.y + hh * 0.5f, c.x - hw * 1.32f, c.y - hh * 0.5f, c.x, c.y - hh)
            close()
        }
        val r = Rect(c.x - hw, c.y - hh, c.x + hw, c.y + hh)
        val oro = brochaAndalus(p, ORO, r, sol = 0.9f, vela = 1f)
        drawPath(forma, brochaAndalus(p, PIEL_HONDA, r, sol = 0.85f, vela = 0.8f))
        clipPath(forma) {
            val red = Path()
            var x = c.x - hh * 2f
            while (x < c.x + hh * 2f) {
                red.moveTo(x, c.y - hh); red.lineTo(x + hh * 1.2f, c.y + hh)
                red.moveTo(x, c.y + hh); red.lineTo(x + hh * 1.2f, c.y - hh)
                x += 6.4f * U
            }
            drawPath(red, oro, style = Stroke(0.45f * U))
        }
        drawPath(forma, oro, style = Stroke(1.1f * U))
        val rombo = TrazoAndalus.poligono(c.x, c.y - 4.6f * U, c.x + 3.4f * U, c.y, c.x, c.y + 4.6f * U, c.x - 3.4f * U, c.y)
        drawPath(rombo, p.c(PIEL, c, sol = 0.85f, vela = 0.8f))
        drawPath(rombo, oro, style = Stroke(0.8f * U))
        drawCircle(oro, 1f * U, c)
        // Los colgantes: un vástago y una gota de oro, arriba y abajo.
        for (sg in floatArrayOf(-1f, 1f)) {
            val a = Offset(c.x, c.y + sg * hh)
            drawLine(oro, a, a + Offset(0f, sg * 3.2f * U), 0.8f * U)
            drawCircle(oro, 1.4f * U, a + Offset(0f, sg * 4.6f * U))
        }
        if (!p.oscuro) drawPath(TrazoAndalus.borde(forma, -0.8f * U, -0.8f * U), LUZ_MUEBLE.copy(alpha = 0.25f))
    }

    /** El nombre (en dos renglones) y la cuenta (partida en el «·»), a tinta en sus cartelas. */
    private fun DrawScope.textos(e: EstadoLibreta, s: SitioLibretaAndalus, p: PincelAndalus, medidor: TextMeasurer) {
        val letra = MuebleEstanteAndalus.LETRA
        val tinta = p.c(TINTA, s.tapa.center, sol = 0.9f, vela = 0.85f)
        val (n1, n2) = partir(e.nombre)
        if (n2.isEmpty()) {
            textoEn(medidor, n1, Rect(tt(s, 19f, 15f), tt(s, 99f, 48f)), letra, tinta, 13.5f, peso = FontWeight.Bold, minimo = 8f)
        } else {
            textoEn(medidor, n1, Rect(tt(s, 19f, 15f), tt(s, 99f, 31.5f)), letra, tinta, 13.5f, peso = FontWeight.Bold, minimo = 8f)
            textoEn(medidor, n2, Rect(tt(s, 19f, 30f), tt(s, 99f, 47.5f)), letra, tinta, 13.5f, peso = FontWeight.Bold, minimo = 8f)
        }
        val corte = e.cuenta.indexOf(" · ")
        if (corte < 0) {
            textoEn(medidor, e.cuenta, Rect(tt(s, 17f, 119f), tt(s, 101f, 143f)), letra, tinta, 11f, peso = FontWeight.SemiBold, minimo = 7f)
        } else {
            textoEn(medidor, e.cuenta.substring(0, corte), Rect(tt(s, 17f, 118.5f), tt(s, 101f, 131.5f)), letra, tinta, 11f, peso = FontWeight.Bold, minimo = 7f)
            textoEn(medidor, e.cuenta.substring(corte + 3), Rect(tt(s, 17f, 130.5f), tt(s, 101f, 143.5f)), letra, tinta, 9.5f, peso = FontWeight.Medium, minimo = 7f)
        }
    }

    /** [texto] en dos renglones por el espacio más cercano a la mitad (o entero, si no tiene espacios). */
    private fun partir(texto: String): Pair<String, String> {
        val medio = texto.length / 2
        var mejor = -1
        for (i in texto.indices) if (texto[i] == ' ' && (mejor < 0 || kotlin.math.abs(i - medio) < kotlin.math.abs(mejor - medio))) mejor = i
        return if (mejor < 0 || texto.length < 14) texto to "" else texto.substring(0, mejor) to texto.substring(mejor + 1)
    }

    /** La forma de la lengüeta de la solapa sobre la tapa (en pico hacia la izquierda). */
    private fun formaLengua(s: SitioLibretaAndalus, e: Float = 0f): Path {
        val a = tt(s, 118f, 60f + e * 1.6f); val b = tt(s, 86f + e * 1.8f, 90f); val c = tt(s, 118f, 120f - e * 1.6f)
        return Path().apply { moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); close() }
    }

    /** La lengüeta de la solapa, doblada sobre la tapa: su grueso con la sombra, el filete de oro y el nudo junto al pico. */
    private fun DrawScope.lengua(s: SitioLibretaAndalus, p: PincelAndalus) {
        val U = s.U
        val forma = formaLengua(s)
        val r = Rect(tt(s, 86f, 60f), tt(s, 118f, 120f))
        val noche = p.oscuro && !p.alSol
        translate(if (noche) -1.2f * U else 1f * U, if (noche) -0.6f * U else 1.4f * U) { drawPath(forma, p.sombra(0.42f)) }
        drawPath(forma, brochaAndalus(p, PIEL, r, sol = 0.9f, vela = 0.9f))
        if (noche) drawPath(TrazoAndalus.borde(forma, 1.1f * U, 0f), p.frio(0.3f))
        else drawPath(TrazoAndalus.borde(forma, 1f * U, 1f * U), p.filo(0.4f, r.center))
        drawPath(TrazoAndalus.borde(forma, if (noche) -1.2f * U else -0.9f * U, if (noche) 0.3f * U else -1.1f * U), if (noche) p.filo(0.7f, r.center) else p.sombra(0.3f))
        drawPath(formaLengua(s, 3.2f), brochaAndalus(p, ORO, r, sol = 0.9f, vela = 1f), style = Stroke(0.6f * U))
        val q = tt(s, 97f, 90f)
        val nudo = TrazoAndalus.poligono(q.x, q.y - 3f * U, q.x + 2.4f * U, q.y, q.x, q.y + 3f * U, q.x - 2.4f * U, q.y)
        drawPath(nudo, brochaAndalus(p, ORO, r, sol = 0.9f, vela = 1f), style = Stroke(0.6f * U))
        drawCircle(p.c(ORO, q, sol = 0.9f), 0.8f * U, q)
        // El doblez en la arista: la piel da la vuelta y se abomba.
        val d0 = tt(s, 118f, 60f); val d1 = tt(s, 118f, 120f)
        drawLine(p.c(PIEL, r.center, sol = 0.6f, vela = 1f), d0 + Offset(-1f * U, 0f), d1 + Offset(-1f * U, 0f), 2f * U)
        drawLine(if (noche) p.filo(0.6f, d1) else LUZ_MUEBLE.copy(alpha = 0.3f), d0 + Offset(-1.6f * U, 1f * U), d1 + Offset(-1.6f * U, -1f * U), 0.6f * U)
    }

    // ---------------------------------------------------------------- al abrirse

    /**
     * Al tocarla: primero la lengüeta se suelta y gira hacia la derecha, sobre el canto (hasta 0.3); después la tapa gira sobre
     * el lomo, a la izquierda, y deja ver el primer folio, con su cabecera iluminada y renglones de tinta (ondas, sin letra).
     * Se dibuja encima de la imagen del códice cerrado, sin el paño de la celosía (es un instante).
     */
    fun DrawScope.abriendo(e: EstadoLibreta, s: SitioLibretaAndalus, l: LuzLibretaAndalus, medidor: TextMeasurer, ab: Float) {
        val U = s.U
        val p = PincelAndalus(l)
        val t1 = (ab / 0.3f).coerceIn(0f, 1f)
        val t2 = ((ab - 0.3f) / 0.7f).coerceIn(0f, 1f)
        val giroLengua = cos(PI.toFloat() * t1)
        val bordeDer = s.tapa.right
        if (t2 <= 0f) {
            tapaDelante(e, s, p, medidor, conLengua = false)
        } else {
            folio(s, p)
            val k = cos(PI.toFloat() * t2)
            withTransform({ scale(k, 1f, Offset(s.tapa.left, s.tapa.center.y)) }) {
                if (k > 0f) tapaDelante(e, s, p, medidor, conLengua = false)
                else contratapa(s, p)
            }
        }
        // La lengüeta, girando sobre la arista de la derecha: de frente, el cuero; vuelta, su forro de papel.
        withTransform({ scale(giroLengua, 1f, Offset(bordeDer, s.tapa.center.y)) }) {
            val forma = formaLengua(s)
            if (giroLengua > 0f) lengua(s, p)
            else {
                drawPath(forma, p.claro(PAPEL, s.esqBD, sol = 0.8f))
                drawPath(forma, p.c(PIEL, s.esqBD), style = Stroke(2.4f * U))
            }
        }
    }

    /** El primer folio, a la vista con la tapa abierta: el papel, la cabecera iluminada de oro y añil y renglones de tinta. */
    private fun DrawScope.folio(s: SitioLibretaAndalus, p: PincelAndalus) {
        val U = s.U
        val hoja = trapecio(s, 1f, 1f, 117f, 149f)
        drawPath(trapecio(s, 0f, 0f, 118f, 150f), p.c(PIEL_HONDA, s.tapa.center))
        drawPath(hoja, brochaAndalus(p, PAPEL, s.tapa, sol = 0.9f, vela = 0.85f, claro = true))
        drawPath(TrazoAndalus.borde(hoja, 1.6f * U, 0f), p.sombra(0.22f))
        val cab = Rect(tt(s, 16f, 16f), tt(s, 102f, 34f))
        drawRect(brochaAndalus(p, ANIL, cab, sol = 0.9f), cab.topLeft, cab.size)
        drawRect(brochaAndalus(p, ORO, cab, sol = 0.9f), cab.topLeft, cab.size, style = Stroke(1.2f * U))
        val ondas = Path()
        var y = 42f
        while (y < 138f) {
            val a = tt(s, 18f, y); val b = tt(s, 100f, y)
            ondas.moveTo(a.x, a.y)
            var x = a.x
            while (x < b.x) { ondas.quadraticTo(x + 1.5f * U, a.y - 1.1f * U, (x + 3f * U).coerceAtMost(b.x), a.y); x += 3f * U }
            y += 7.5f
        }
        drawPath(ondas, p.c(TINTA, s.tapa.center).porAndalus(0.6f), style = Stroke(0.5f * U))
    }

    /** El revés de la tapa, abierta a la izquierda: la guarda de papel y las vueltas del cuero alrededor. */
    private fun DrawScope.contratapa(s: SitioLibretaAndalus, p: PincelAndalus) {
        val U = s.U
        drawPath(trapecio(s, 0f, 0f, 118f, 150f), brochaAndalus(p, PIEL, s.tapa, sol = 0.8f))
        drawPath(trapecio(s, 6f, 6f, 112f, 144f), brochaAndalus(p, PAPEL, s.tapa, sol = 0.8f, claro = true))
        drawPath(trapecio(s, 6f, 6f, 112f, 144f), p.sombra(0.12f))
    }
}
