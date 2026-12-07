package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.ruddy2003.vestigium.ui.LetraExtra
import io.github.ruddy2003.vestigium.ui.biblioteca.TintaLibretaEdo as T
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.LUZ_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.sombraContacto
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** La cara de la tapa del cuaderno de Edo (un trapecio: se angosta arriba) y su gofrado, medidos una vez por tamaño. */
internal class CaraLibroEdo(val s: SitioLibretaEdo) {
    private val U = s.U
    fun izq(y: Float) = s.bl.x + (s.tl.x - s.bl.x) * ((s.pieLibro - y) / (s.pieLibro - s.cabeza))
    fun der(y: Float) = s.br.x + (s.tr.x - s.br.x) * ((s.pieLibro - y) / (s.pieLibro - s.cabeza))
    val cara = poliLibretaEdo(s.tl.x, s.tl.y, s.tr.x, s.tr.y, s.br.x, s.br.y, s.bl.x, s.bl.y)
    /** Por dónde se dobla la tapa al abrirse: una línea vertical un poco a la izquierda de las puntadas. */
    val bisagra = (s.tr.x + s.br.x) / 2 - 10f * U
    /** Las cuatro puntadas, a lo alto, cerca del lomo. */
    val puntadas = listOf(0.09f, 0.36f, 0.64f, 0.91f).map { v ->
        val y = s.cabeza + (s.pieLibro - s.cabeza) * v
        Offset(der(y) - 5.2f * U, y)
    }

    /**
     * El gofrado en seco de cáñamo (asanoha) de la tapa: la red de triángulos y, en cada uno, los tres radios de su centro a sus
     * puntas. Una trama genérica, apenas marcada.
     */
    val gofrado = Path().apply {
        val p = 10f * U; val hh = p * 0.866f
        val x0 = s.bx - p; val x1 = s.bx + s.anchoLibro + p
        var j = 0; var y = s.cabeza - hh
        while (y < s.pieLibro + hh) {
            val o = if (j % 2 == 0) 0f else p / 2
            var x = x0 + o
            while (x < x1) {
                val a = Offset(x, y); val b = Offset(x + p, y); val c = Offset(x + p / 2, y + hh); val d = Offset(x + p * 1.5f, y + hh)
                moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); close()
                val g1 = Offset((a.x + b.x + c.x) / 3, (a.y + b.y + c.y) / 3)
                moveTo(g1.x, g1.y); lineTo(a.x, a.y); moveTo(g1.x, g1.y); lineTo(b.x, b.y); moveTo(g1.x, g1.y); lineTo(c.x, c.y)
                val g2 = Offset((b.x + c.x + d.x) / 3, (b.y + c.y + d.y) / 3)
                moveTo(g2.x, g2.y); lineTo(b.x, b.y); moveTo(g2.x, g2.y); lineTo(c.x, c.y); moveTo(g2.x, g2.y); lineTo(d.x, d.y)
                x += p
            }
            y += hh; j++
        }
    }
}

/**
 * El cuaderno cosido de momentos en su atril de mesa (la tabla con su listón, sobre la mesa baja): un fukuro-toji de washi
 * doblado, cosido a cuatro agujeros por el lomo de la derecha, con la tapa de papel índigo gofrada, las esquinas de seda, la tira
 * del título con el nombre, la tira chica con la cuenta y las señales de papel que asoman por la cabeza. Al abrirse, la tapa se
 * dobla junto a las puntadas y gira hacia la derecha (como se abren allá) y deja ver la primera hoja.
 */
internal object LibroLibretaEdo {
    private val LETRA = LetraExtra.shippori
    private val CUENTA = LetraExtra.zenMincho

    private var cara: CaraLibroEdo? = null
    private fun cara(s: SitioLibretaEdo): CaraLibroEdo =
        cara?.takeIf { it.s.w == s.w && it.s.h == s.h && it.s.U == s.U && it.s.hojas == s.hojas } ?: CaraLibroEdo(s).also { cara = it }

    /** El papel de la tira y de las hojas: de noche, casi no se apaga (es lo más claro después del andon). */
    private fun papel(l: LuzLibretaEdo, p: Offset): Color {
        if (!l.oscuro) return mezcla(l.t(T.WASHI, p), T.SOL, 0.12f)
        val k = l.k(p)
        return mezcla(mezcla(T.WASHI, T.NOCHE, 0.17f - 0.1f * k), T.LLAMA, 0.07f + 0.08f * k)
    }

    private fun tinta(l: LuzLibretaEdo) = if (l.oscuro) mezcla(T.SUMI, T.NOCHE, 0.2f) else T.SUMI

    fun DrawScope.libro(e: EstadoLibreta, s: SitioLibretaEdo, l: LuzLibretaEdo, medidor: TextMeasurer) {
        val f = cara(s)
        sombraEnMesa(s, l)
        tabla(s, l)
        listonArriba(s, l)
        bloque(s, l, f)
        senales(s, l)
        tapa(e, s, l, medidor, f, 1f)
        listonDelante(s, l)
    }

    // ---------------------------------------------------------------- las sombras

    /** La silueta del cuaderno, para su sombra en la pared. */
    private fun silueta(s: SitioLibretaEdo): Path {
        val a = s.atras(s.tl, s.hondo); val b = s.atras(s.tr, s.hondo); val c = s.atras(s.br, s.hondo)
        return poliLibretaEdo(s.bl.x, s.bl.y, s.tl.x, s.tl.y, a.x, a.y, b.x, b.y, c.x, c.y, s.br.x, s.br.y)
    }

    /**
     * La sombra del cuaderno en la pared: de día, larga y blanda a la derecha (la luz baja del shōji); de noche, a la izquierda (el
     * andon), más blanda todavía: siete copias leves, cada una más corrida y un poco más grande, que se funden en el muro.
     */
    private fun DrawScope.sombraEnPared(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val U = s.U
        val sil = silueta(s)
        clipRect(0f, 0f, s.w, s.suelo) {
            if (!l.oscuro) {
                val o = Offset(24f * U, 5f * U)
                for (i in 0 until 4) {
                    val q = 0.7f + 0.2f * i
                    translate(o.x * q, o.y * q) { drawPath(sil, l.sombra(0.075f)) }
                }
            } else {
                val o = Offset(-19f * U, 8f * U)
                val pie = Offset((s.bl.x + s.br.x) / 2, s.pieLibro)
                val col = mezcla(T.NOCHE, Color(0xFF2A1E3A), 0.35f)
                for (i in 0 until 7) {
                    val q = 0.25f + 0.22f * i
                    withTransform({ translate(o.x * q, o.y * q); scale(1f + 0.03f * i, 1f + 0.03f * i, pie) }) { drawPath(sil, col.copy(alpha = 0.075f)) }
                }
            }
        }
    }

    /** La sombra del cuaderno en el tablero de la mesa, desde su pie: de día, a la derecha; de noche, a la izquierda. */
    private fun DrawScope.sombraEnMesa(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val U = s.U
        val y = s.pieLibro + 2f * U
        val fondo = s.atras(s.br, s.hondo + 4f)
        if (!l.oscuro) {
            drawPath(poliLibretaEdo(s.bl.x + 10f * U, y, s.br.x + 34f * U, y, fondo.x + 30f * U, fondo.y, fondo.x, fondo.y),
                Brush.horizontalGradient(listOf(l.sombra(0.3f), l.sombra(0f)), s.br.x - 10f * U, s.br.x + 36f * U))
        } else {
            drawPath(poliLibretaEdo(s.bl.x - 30f * U, y, s.br.x, y, fondo.x, fondo.y, s.bl.x - 24f * U, fondo.y),
                Brush.horizontalGradient(listOf(l.sombra(0f), l.sombra(0.35f)), s.bl.x - 30f * U, s.bl.x + 10f * U))
        }
    }

    // ---------------------------------------------------------------- la mesa

    /**
     * La mesa baja de escribir (fuzukue) de keyaki con laca frotada: lo hondo de debajo, las dos patas de tabla con su travesaño,
     * el tablero con su veta y su canto; y antes, la sombra del cuaderno en la pared, que la mesa tapa en parte.
     */
    fun DrawScope.mesa(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        sombraEnPared(s, l)
        bajoMesa(s, l)
        pata(s, l, s.mesaIzq + 3f * s.U, false)
        pata(s, l, s.mesaDer - 3f * s.U - s.pata, true)
        tablero(s, l)
    }

    /** Debajo de la mesa: la penumbra en la pared, el koshibari y el tatami, y la sombra que la mesa echa en el tatami. */
    private fun DrawScope.bajoMesa(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val U = s.U
        val x0 = s.mesaIzq; val x1 = s.mesaDer
        val atras0 = s.atras(Offset(x0, s.mesaDelante), s.mesaHondo); val atras1 = s.atras(Offset(x1, s.mesaDelante), s.mesaHondo)
        val y0 = atras0.y + s.mesaGrueso
        // La sombra en el tatami: de día a la derecha, de noche a la izquierda.
        val lado = if (l.oscuro) -1f else 1f
        val xs = if (l.oscuro) x0 else atras1.x
        drawPath(poliLibretaEdo(xs, s.suelo + 4f * U, xs + lado * 30f * U, s.suelo + 6f * U, xs + lado * 20f * U, s.pataAbajo + 2f * U,
            if (l.oscuro) x0 else x1, s.pataAbajo + 2f * U), Brush.horizontalGradient(
            if (l.oscuro) listOf(l.sombra(0f), l.sombra(0.3f)) else listOf(l.sombra(0.3f), l.sombra(0f)), minOf(xs, xs + lado * 30f * U), maxOf(xs, xs + lado * 30f * U)))
        // Lo hondo de debajo del tablero: más oscuro arriba, junto a la madera.
        val bajo = poliLibretaEdo(x0, s.mesaDelante + s.mesaGrueso, x1, s.mesaDelante + s.mesaGrueso, atras1.x, y0, atras0.x, y0)
        drawPath(bajo, l.sombra(0.3f))
        drawRect(Brush.verticalGradient(listOf(l.sombra(if (l.oscuro) 0.45f else 0.4f), l.sombra(0.14f)), y0, s.pataAbajo),
            Offset(x0, y0), Size(atras1.x - x0, s.pataAbajo - y0))
    }

    /** Una pata de tabla: su canto de delante, la cara que se ve (la de dentro a la izquierda; la de fuera a la derecha) y el travesaño. */
    private fun DrawScope.pata(s: SitioLibretaEdo, l: LuzLibretaEdo, x: Float, derecha: Boolean) {
        val U = s.U
        val y0 = s.mesaDelante + s.mesaGrueso; val y1 = s.pataAbajo
        val d = s.mesaHondo - 4f
        val cara = x + s.pata
        val a = s.atras(Offset(cara, y0), d); val b = s.atras(Offset(cara, y1), d)
        sombraContacto(Offset(x + 10f * U, y1), 34f * U, 4f * U, if (l.oscuro) 0.38f else 0.3f)
        // La cara de la tabla, a lo hondo.
        drawPath(poliLibretaEdo(cara, y0, a.x, a.y, b.x, b.y, cara, y1), l.t(T.KEYAKI, Offset(cara, (y0 + y1) / 2), if (derecha) 0.35f else 0.75f))
        if (!derecha) drawPath(poliLibretaEdo(cara, y0, a.x, a.y, b.x, b.y, cara, y1), l.sombra(0.25f))
        // El travesaño del pie, a lo hondo, un poco más ancho que la pata.
        val t0 = Offset(x - 1.5f * U, y1 - 4f * U); val t1 = Offset(cara + 1.5f * U, y1 - 4f * U)
        val t2 = s.atras(t1, d); val t3 = s.atras(t0, d)
        drawPath(poliLibretaEdo(t0.x, t0.y, t1.x, t1.y, t2.x, t2.y, t3.x, t3.y), l.t(T.KEYAKI_LUZ, t1, 0.2f))
        drawPath(poliLibretaEdo(t1.x, t1.y, t2.x, t2.y, t2.x, t2.y + 4f * U, t1.x, y1), l.t(T.KEYAKI_OSC, t1, 0.4f))
        drawRect(l.aLoAncho(t0.x, t1.x, y1, col = T.KEYAKI), Offset(t0.x, t0.y), Size(t1.x - t0.x, 4f * U))
        // El canto de delante de la pata.
        drawRect(l.aLoAlto(y0, y1 - 4f * U, x, col = T.KEYAKI), Offset(x, y0), Size(s.pata, y1 - 4f * U - y0))
        drawLine(if (l.oscuro) l.helado(0.5f, Offset(x, y0)) else LUZ_MUEBLE.copy(alpha = 0.45f), Offset(x + 0.3f * U, y0), Offset(x + 0.3f * U, y1 - 4f * U), 0.5f * U)
        if (l.oscuro && derecha) drawLine(l.filo(0.6f, Offset(cara, y0)), Offset(cara, y0), Offset(cara, y1 - 4f * U), 0.6f * U)
        drawLine(if (l.oscuro) l.filo(0.5f, t1) else LUZ_MUEBLE.copy(alpha = 0.45f), Offset(t0.x, t0.y), Offset(t1.x, t1.y), 0.5f * U)
    }

    /** El tablero: su cara de arriba con la veta y el brillo de la laca frotada, su canto de delante y su costado. */
    private fun DrawScope.tablero(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val U = s.U
        val x0 = s.mesaIzq; val x1 = s.mesaDer; val y = s.mesaDelante; val g = s.mesaGrueso
        val a = s.atras(Offset(x0, y), s.mesaHondo); val b = s.atras(Offset(x1, y), s.mesaHondo)
        val cara = poliLibretaEdo(x0, y, x1, y, b.x, b.y, a.x, a.y)
        drawPath(cara, l.aLoAncho(x0, b.x, (y + a.y) / 2, col = T.KEYAKI_LUZ))
        clipPath(cara) {
            // El brillo de la laca: de día, el reflejo del shōji a la izquierda; de noche, el charco del andon a la derecha.
            if (l.oscuro) drawRect(l.charco(T.KEYAKI_LUZ, 150f * U, 1f), Offset(x0, a.y), Size(b.x - x0, y - a.y))
            else drawRect(Brush.horizontalGradient(listOf(LUZ_MUEBLE.copy(alpha = 0.3f), Color.Transparent), x0, x0 + (x1 - x0) * 0.5f), Offset(x0, a.y), Size(b.x - x0, y - a.y))
            val veta = l.t(T.KEYAKI_OSC, Offset((x0 + x1) / 2, y)).copy(alpha = 0.4f)
            val vetas = Path().apply {
                for (k in 0 until 9) {
                    val d = 2f + 3.8f * k + 1.2f * azar(7270, k)
                    val p0 = s.atras(Offset(x0, y), d); val p1 = s.atras(Offset(x1, y), d)
                    moveTo(p0.x, p0.y)
                    quadraticTo((p0.x + p1.x) / 2 + (azar(7271, k) - 0.5f) * 40f * U, p0.y + (azar(7272, k) - 0.5f) * 2.4f * U, p1.x, p1.y)
                }
            }
            drawPath(vetas, veta, style = Stroke(0.45f * U))
        }
        drawLine(l.sombra(0.25f), a, b, 0.6f * U)
        // El costado de la derecha y el canto de delante, con su filo.
        drawPath(poliLibretaEdo(x1, y, b.x, b.y, b.x, b.y + g, x1, y + g), l.t(T.KEYAKI_OSC, Offset(x1, y), 0.3f))
        drawRect(l.aLoAncho(x0, x1, y + g / 2, 0.2f, T.KEYAKI), Offset(x0, y), Size(x1 - x0, g))
        drawLine(l.t(T.KEYAKI_OSC, Offset(x0, y)).copy(alpha = 0.5f), Offset(x0 + 6f * U, y + g * 0.55f), Offset(x1 - 8f * U, y + g * 0.45f), 0.4f * U)
        drawLine(if (l.oscuro) l.filo(0.65f, Offset(x1, y)) else LUZ_MUEBLE.copy(alpha = 0.6f), Offset(x0, y + 0.3f * U), Offset(x1, y + 0.3f * U), 0.7f * U)
        drawLine(if (l.oscuro) l.helado(0.6f, Offset(x0, y)) else LUZ_MUEBLE.copy(alpha = 0.45f), Offset(x0 + 0.3f * U, y), Offset(x0 + 0.3f * U, y + g), 0.6f * U)
        drawLine(if (l.oscuro) l.helado(0.45f, a) else LUZ_MUEBLE.copy(alpha = 0.4f), Offset(x0, y), a, 0.6f * U)
        drawRect(l.sombra(0.35f), Offset(x0, y + g - 0.8f * U), Size(x1 - x0, 0.8f * U))
    }

    /** La tabla inclinada del atril, detrás del cuaderno: se ve a los lados, con su canto. */
    private fun DrawScope.tabla(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val U = s.U
        val arriba = s.cabeza + 30f * U - 0.5f * s.hondo * U
        val x0 = s.bx - 7f * U; val x1 = s.derLibro + 7f * U
        val y1 = s.liston.top
        val t = poliLibretaEdo(x0 + 2.2f * U, arriba + 2f * U, x1, arriba - 2f * U, x1 + 1.6f * U, y1, x0, y1)
        drawPath(t, l.aLoAncho(x0, x1, (arriba + y1) / 2, 0.2f, T.KEYAKI))
        // El canto de arriba (mira hacia arriba: recibe luz) y el de la izquierda.
        drawLine(if (l.oscuro) l.filo(0.55f, Offset(x1, arriba)) else LUZ_MUEBLE.copy(alpha = 0.5f), Offset(x0 + 2.2f * U, arriba + 1.3f * U), Offset(x1, arriba - 2.7f * U), 2f * U)
        drawLine(l.t(T.KEYAKI_LUZ, Offset(x0, (arriba + y1) / 2)), Offset(x0 + 2.2f * U, arriba + 2f * U), Offset(x0, y1), 2.2f * U)
        drawLine(if (l.oscuro) l.helado(0.5f, Offset(x0, 120f * U)) else LUZ_MUEBLE.copy(alpha = 0.45f), Offset(x0 + 1.4f * U, arriba + 2f * U), Offset(x0 - 0.8f * U, y1), 0.5f * U)
        clipPath(t) {
            val veta = l.t(T.KEYAKI_OSC, Offset(x0, 120f * U)).copy(alpha = 0.5f)
            for (k in 0 until 6) {
                val x = x0 + (2f + 1.6f * k) * U
                drawLine(veta, Offset(x + 2f * U, arriba), Offset(x, y1), 0.4f * U)
                val xr = x1 - (2f + 1.7f * k) * U
                drawLine(veta, Offset(xr, arriba), Offset(xr + 0.6f * U, y1), 0.4f * U)
            }
        }
    }

    /** La cara de arriba del listón, donde descansa el pie del cuaderno (va antes del cuaderno). */
    private fun DrawScope.listonArriba(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val r = s.liston
        val d = s.hondo + 5f
        val a = s.atras(r.topLeft, d); val b = s.atras(r.topRight, d)
        drawPath(poliLibretaEdo(r.left, r.top, r.right, r.top, b.x, b.y, a.x, a.y), l.aLoAncho(r.left, b.x, r.top, col = T.KEYAKI_LUZ))
    }

    /** La cara de delante del listón y su costado (van después del cuaderno: tapan el pie de la tapa). */
    private fun DrawScope.listonDelante(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val U = s.U; val r = s.liston
        val d = s.hondo + 5f
        val b = s.atras(r.topRight, d); val c = s.atras(r.bottomRight, d)
        drawPath(poliLibretaEdo(r.right, r.top, b.x, b.y, c.x, c.y, r.right, r.bottom), l.t(T.KEYAKI_OSC, r.topRight, 0.5f))
        // La sombra del listón sobre la tapa (una tira justo encima).
        drawRect(Brush.verticalGradient(listOf(l.sombra(0f), l.sombra(0.3f)), r.top - 3f * U, r.top), Offset(s.bx, r.top - 3f * U), Size(s.anchoLibro, 3f * U))
        drawRect(l.aLoAncho(r.left, r.right, r.center.y, 0.15f, T.KEYAKI), r.topLeft, r.size)
        clipRect(r.left, r.top, r.right, r.bottom) {
            val veta = l.t(T.KEYAKI_OSC, r.center).copy(alpha = 0.55f)
            for (k in 0 until 3) {
                val y = r.top + (1.8f + 1.8f * k) * U
                drawLine(veta, Offset(r.left, y), Offset(r.right, y + (azar(7210, k) - 0.5f) * 1.4f * U), 0.4f * U)
            }
        }
        drawLine(if (l.oscuro) l.filo(0.6f, r.topRight) else LUZ_MUEBLE.copy(alpha = 0.6f), r.topLeft, r.topRight, 0.7f * U)
        drawLine(if (l.oscuro) l.helado(0.55f, r.topLeft) else LUZ_MUEBLE.copy(alpha = 0.4f), r.topLeft, r.bottomLeft, 0.6f * U)
        drawRect(l.sombra(0.3f), Offset(r.left, r.bottom - 1f * U), Size(r.width, 1f * U))
    }

    // ---------------------------------------------------------------- el bloque de hojas

    /** Una franja en L (la cabeza arriba y el lomo a la derecha) entre las honduras [d0] y [d1] detrás de la cara de la tapa. */
    private fun banda(s: SitioLibretaEdo, d0: Float, d1: Float): Path {
        val a = s.atras(s.tl, d0); val b = s.atras(s.tl, d1); val c = s.atras(s.tr, d1)
        val d = s.atras(s.br, d1); val e = s.atras(s.br, d0); val f = s.atras(s.tr, d0)
        return poliLibretaEdo(a.x, a.y, b.x, b.y, c.x, c.y, d.x, d.y, e.x, e.y, f.x, f.y)
    }

    /**
     * El grueso del cuaderno: la tapa de atrás, las hojas dobladas (en la cabeza se ven los pliegues; en el lomo, los cantos
     * cortados) y el hilo de seda que da la vuelta al lomo en cada puntada y en las dos esquinas.
     */
    private fun DrawScope.bloque(s: SitioLibretaEdo, l: LuzLibretaEdo, f: CaraLibroEdo) {
        val U = s.U
        val g = s.grueso / U
        val tapa = MuebleLibretaEdo.TAPA
        // La tapa de atrás.
        drawPath(banda(s, tapa + g, s.hondo), l.t(T.AI_HONDO, s.atras(s.tr, s.hondo), 0.3f, 0.45f))
        // Las hojas: la cabeza (mira arriba) y el lomo (mira a la derecha: de día en sombra; de noche, al andon).
        val cabeza = poliLibretaEdo(s.atras(s.tl, tapa).x, s.atras(s.tl, tapa).y, s.atras(s.tr, tapa).x, s.atras(s.tr, tapa).y,
            s.atras(s.tr, tapa + g).x, s.atras(s.tr, tapa + g).y, s.atras(s.tl, tapa + g).x, s.atras(s.tl, tapa + g).y)
        val lomo = poliLibretaEdo(s.atras(s.tr, tapa).x, s.atras(s.tr, tapa).y, s.atras(s.tr, tapa + g).x, s.atras(s.tr, tapa + g).y,
            s.atras(s.br, tapa + g).x, s.atras(s.br, tapa + g).y, s.atras(s.br, tapa).x, s.atras(s.br, tapa).y)
        drawPath(cabeza, Brush.horizontalGradient(listOf(l.alumbrado(T.KAMI, s.tl), l.t(T.KAMI, s.tr)), s.tl.x, s.atras(s.tr, tapa + g).x))
        drawPath(lomo, l.aLoAlto(s.tr.y, s.br.y, s.tr.x, 0.55f, T.KAMI))
        // De noche el lomo mira al andon: se calienta, más abajo (más cerca de la llama).
        if (l.oscuro) drawPath(lomo, Brush.verticalGradient(listOf(l.filo(0.6f, s.tr), l.filo(1f, s.br)), s.tr.y, s.br.y))
        // Los pliegues de las hojas en la cabeza y los cantos en el lomo: líneas finas, más juntas cuanto más hojas.
        // En la cabeza, entre pliegue y pliegue, el lomo claro de cada hoja: el grueso se lee por las hojas.
        val n = (g / 1.1f).toInt().coerceIn(1, 22)
        val raya = l.sombra(0.26f)
        val claro = if (l.oscuro) l.helado(0.4f, s.tl) else LUZ_MUEBLE.copy(alpha = 0.45f)
        for (i in 1..n) {
            val d = tapa + g * i / (n + 1)
            val a = s.atras(s.tl, d); val b = s.atras(s.tr, d); val c = s.atras(s.br, d)
            drawLine(raya, a + Offset(1f * U, 0f), b, 0.35f * U)
            drawLine(raya, b, c, 0.35f * U)
            val e = s.atras(s.tl, d - g * 0.5f / (n + 1)); val q = s.atras(s.tr, d - g * 0.5f / (n + 1))
            drawLine(claro, e + Offset(2f * U, 0f), q - Offset(3f * U, 0f), 0.3f * U)
        }
        // El gris del borde de las hojas junto a la tapa de atrás, y el filo de luz de la cabeza.
        drawLine(if (l.oscuro) l.helado(0.45f, s.tl) else LUZ_MUEBLE.copy(alpha = 0.6f), s.atras(s.tl, tapa), s.atras(s.tr, tapa), 0.5f * U)
        // La tapa de delante, de canto (en la cabeza y en el lomo).
        drawPath(banda(s, 0f, tapa), l.t(mezcla(T.AI, T.HILO, 0.15f), s.tr, 0.2f, 0.5f))
        // El hilo: de cada puntada, por encima del lomo hacia atrás; en las dos de las puntas, también por la cabeza y el pie.
        val hilo = l.t(T.HILO, s.tr, 0.3f)
        for ((i, p) in f.puntadas.withIndex()) {
            val borde = Offset(f.der(p.y), p.y)
            val fin = s.atras(borde, s.hondo)
            drawLine(l.sombra(0.3f), borde + Offset(0f, 0.8f * U), fin + Offset(0f, 0.8f * U), 0.9f * U)
            drawLine(hilo, borde, fin, 0.9f * U, StrokeCap.Round)
            if (i == 0) {
                val q = Offset(p.x, s.cabeza)
                drawLine(hilo, q, s.atras(q, s.hondo), 0.9f * U, StrokeCap.Round)
            }
        }
        // Las esquinas de seda del lomo (kadogire), arriba y abajo.
        val seda = l.t(T.KADOGIRE, s.tr, 0.2f)
        drawPath(poliLibretaEdo(s.tr.x, s.tr.y, s.atras(s.tr, s.hondo).x, s.atras(s.tr, s.hondo).y,
            s.atras(s.tr, s.hondo).x, s.atras(s.tr, s.hondo).y + 6f * U, s.tr.x + 0.17f * s.escorzo, s.tr.y + 6f * U), seda)
        drawPath(poliLibretaEdo(s.br.x - 0.04f * s.escorzo, s.br.y - 6f * U, s.atras(s.br, s.hondo).x, s.atras(s.br, s.hondo).y - 6f * U,
            s.atras(s.br, s.hondo).x, s.atras(s.br, s.hondo).y, s.br.x, s.br.y), seda)
        // La arista de atrás del lomo, en la luz que le toque.
        drawLine(if (l.oscuro) l.filo(0.6f, s.tr) else l.sombra(0.25f), s.atras(s.tr, s.hondo), s.atras(s.br, s.hondo), 0.6f * U)
    }

    /** Las señales de papel de colores (tanzaku cortos) que asoman por la cabeza, entre las hojas: más cuantas más hojas. */
    private fun DrawScope.senales(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val U = s.U
        val g = s.grueso / U
        for (i in 0 until s.senales) {
            val u = 0.14f + 0.12f * i + 0.04f * azar(7220, i)
            val base0 = Offset(s.tl.x + (s.tr.x - s.tl.x) * u, s.cabeza)
            val p = s.atras(base0, MuebleLibretaEdo.TAPA + g * (0.2f + 0.6f * azar(7221, i)))
            val alto = (8f + 6f * azar(7222, i)) * U
            val tuerce = (azar(7223, i) - 0.5f) * 2.4f * U
            val an = 3.4f * U
            val tira = poliLibretaEdo(p.x, p.y + 1f * U, p.x + an, p.y + 1f * U, p.x + an + tuerce, p.y - alto, p.x + tuerce, p.y - alto)
            translate(if (l.oscuro) -1.4f * U else 1.4f * U, 0.6f * U) { drawPath(tira, l.sombra(0.25f)) }
            val color = T.SENALES[(i + 2) % T.SENALES.size]
            drawPath(tira, l.t(color, p))
            drawLine(if (l.oscuro) l.filo(0.5f, p) else LUZ_MUEBLE.copy(alpha = 0.5f), Offset(p.x + tuerce, p.y - alto), Offset(p.x + an + tuerce, p.y - alto), 0.5f * U)
            drawLine(l.sombra(0.25f), Offset(p.x + an, p.y), Offset(p.x + an + tuerce, p.y - alto), 0.4f * U)
        }
    }

    // ---------------------------------------------------------------- la tapa

    /**
     * La cara de la tapa: el papel índigo con su gofrado de cáñamo, su sombra propia, las puntadas con el hilo que las une, las
     * esquinas de seda y las tiras del título y de la cuenta. [texto]: lo que se ve de lo escrito (al abrirse, se desvanece).
     */
    private fun DrawScope.tapa(e: EstadoLibreta, s: SitioLibretaEdo, l: LuzLibretaEdo, medidor: TextMeasurer, f: CaraLibroEdo, texto: Float) {
        val U = s.U
        val x0 = s.bx; val x1 = s.bx + s.anchoLibro; val ym = (s.cabeza + s.pieLibro) / 2
        drawPath(f.cara, l.aLoAncho(x0, x1, ym, col = T.AI, propio = 0.55f))
        clipPath(f.cara) {
            drawPath(f.gofrado, l.aLoAncho(x0, x1, ym, col = mezcla(T.AI, T.HILO, 0.22f), propio = 0.55f), alpha = 0.32f, style = Stroke(0.45f * U))
            // La tapa se recuesta: arriba recibe más luz; abajo, junto al listón, se hunde.
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, l.sombra(if (l.oscuro) 0.22f else 0.14f)), s.cabeza, s.pieLibro),
                Offset(x0, s.cabeza), Size(s.anchoLibro, s.pieLibro - s.cabeza))
            // De noche, la luna fría en la orilla izquierda y el andon en la derecha (el último cuarto, junto a las puntadas). Cada
            // lado se apaga en su mismo color (sin pasar por el negro transparente, que ensucia el medio). Sobre el añil, la llama
            // sola se vuelve gris: se le mezcla algo de bermellón para que la tela se vea tibia.
            if (l.oscuro) {
                val luna = l.helado(0.22f, s.bl)
                drawRect(Brush.horizontalGradient(listOf(luna, luna.copy(alpha = 0f)), x0, x0 + s.anchoLibro * 0.4f), Offset(x0, s.cabeza), Size(s.anchoLibro * 0.4f, s.pieLibro - s.cabeza))
                val llama = mezcla(T.LLAMA, T.SHU, 0.35f).copy(alpha = 0.16f + 0.4f * l.k((s.tr + s.br) / 2f))
                drawRect(Brush.horizontalGradient(listOf(llama.copy(alpha = 0f), llama), x1 - s.anchoLibro * 0.3f, x1), Offset(x1 - s.anchoLibro * 0.3f, s.cabeza), Size(s.anchoLibro * 0.3f, s.pieLibro - s.cabeza))
            }
            else drawRect(Brush.horizontalGradient(listOf(LUZ_MUEBLE.copy(alpha = 0.16f), Color.Transparent, l.sombra(0.08f)), x0, x1),
                Offset(x0, s.cabeza), Size(s.anchoLibro, s.pieLibro - s.cabeza))
            // El papel de la tapa no es liso: unas fibras.
            for (k in 0 until 14) {
                val y = s.cabeza + (s.pieLibro - s.cabeza) * azar(7230, k)
                val x = x0 + s.anchoLibro * azar(7231, k)
                drawLine(l.t(mezcla(T.AI, T.HILO, 0.3f), Offset(x, y)).copy(alpha = 0.35f), Offset(x, y), Offset(x + (3f + 4f * azar(7232, k)) * U, y + 0.6f * U), 0.4f * U)
            }
        }
        // El hilo de la tapa: de puntada en puntada, y de la primera a la cabeza y de la última al pie.
        val hilo = l.t(T.HILO, s.tr, 0.1f)
        val pp = f.puntadas
        val corre = Offset(if (l.oscuro) -0.6f * U else 0.6f * U, 0.7f * U)
        val tramo = Path().apply {
            moveTo(pp[0].x, s.cabeza); pp.forEach { lineTo(it.x, it.y) }; lineTo(pp.last().x, s.pieLibro)
            pp.forEach { moveTo(it.x, it.y); lineTo(f.der(it.y), it.y) }
        }
        translate(corre.x, corre.y) { drawPath(tramo, l.sombra(0.4f), style = Stroke(1f * U)) }
        drawPath(tramo, hilo, style = Stroke(0.95f * U))
        pp.forEach { drawCircle(l.t(mezcla(T.AI_HONDO, T.SUMI, 0.5f), it), 0.75f * U, it) }
        // Las esquinas de seda en la cara, arriba y abajo a la derecha.
        val seda = l.t(T.KADOGIRE, s.tr)
        drawPath(poliLibretaEdo(f.der(s.cabeza) - 7f * U, s.cabeza, s.tr.x, s.tr.y, f.der(s.cabeza + 6f * U), s.cabeza + 6f * U, f.der(s.cabeza + 6f * U) - 7f * U, s.cabeza + 6f * U), seda)
        drawPath(poliLibretaEdo(f.der(s.pieLibro - 6f * U) - 7f * U, s.pieLibro - 6f * U, f.der(s.pieLibro - 6f * U), s.pieLibro - 6f * U, s.br.x, s.br.y, s.br.x - 7f * U, s.br.y), seda)
        drawLine(l.t(T.ORO, s.tr).copy(alpha = 0.6f), Offset(f.der(s.cabeza + 6f * U) - 7f * U, s.cabeza + 6f * U), Offset(f.der(s.cabeza) - 7f * U, s.cabeza), 0.4f * U)
        // Los filos: el de arriba y el de la izquierda (al shōji, o a la luna); el del lomo, de noche, con el andon.
        drawLine(if (l.oscuro) l.helado(0.6f, s.tl) else LUZ_MUEBLE.copy(alpha = 0.65f), s.tl, s.tr, 0.8f * U)
        drawLine(if (l.oscuro) l.helado(0.75f, s.bl) else LUZ_MUEBLE.copy(alpha = 0.45f), s.tl, s.bl, 0.8f * U)
        drawLine(if (l.oscuro) l.filo(1.2f, (s.tr + s.br) / 2f) else l.sombra(0.3f), s.tr, s.br, 0.9f * U)
        rotulo(e, s, l, medidor, texto)
    }

    /** La tira del título con el nombre y, debajo, la tira chica con la cuenta; con su sombra hacia el lado contrario a la luz. */
    private fun DrawScope.rotulo(e: EstadoLibreta, s: SitioLibretaEdo, l: LuzLibretaEdo, medidor: TextMeasurer, texto: Float) {
        val U = s.U
        val corre = if (l.oscuro) Offset(-1.4f * U, 1.2f * U) else Offset(1.3f * U, 1.6f * U)
        listOf(s.titulo, s.tira).forEachIndexed { i, r ->
            drawRect(l.sombra(if (l.oscuro) 0.55f else 0.32f), r.topLeft + corre, r.size)
            drawRect(Brush.horizontalGradient(listOf(papel(l, r.centerLeft), papel(l, r.centerRight)), r.left, r.right), r.topLeft, r.size)
            // El papel: unas fibras, unas motas de oro (en la del título) y el canto de arriba en luz.
            for (k in 0 until 5) {
                val y = r.top + r.height * (0.12f + 0.19f * k)
                drawLine(l.sombra(0.05f), Offset(r.left + 2f * U, y), Offset(r.right - 2f * U, y + (azar(7240 + i, k) - 0.5f) * U), 0.5f * U)
            }
            if (i == 0) for (k in 0 until 9) {
                val p = Offset(r.left + r.width * azar(7242, k), r.top + r.height * azar(7243, k))
                drawCircle(mezcla(papel(l, p), T.ORO, 0.55f).copy(alpha = 0.6f), (0.4f + 0.4f * azar(7244, k)) * U, p)
            }
            drawLine(if (l.oscuro) l.helado(0.5f, r.topLeft) else LUZ_MUEBLE.copy(alpha = 0.75f), r.topLeft, r.topRight, 0.6f * U)
            drawLine(l.sombra(0.25f), r.bottomLeft, r.bottomRight, 0.5f * U)
            if (i == 0) drawRect(l.t(T.SHU, r.center), r.deflate(2.4f * U).topLeft, r.deflate(2.4f * U).size, style = Stroke(0.8f * U))
            else drawRect(l.t(T.AI, r.center).copy(alpha = 0.7f), r.deflate(1.6f * U).topLeft, r.deflate(1.6f * U).size, style = Stroke(0.5f * U))
        }
        if (texto <= 0.01f) return
        val tinta = tinta(l).copy(alpha = texto)
        fun linea(t: String, r: Rect, letra: androidx.compose.ui.text.font.FontFamily, tam: Float, peso: FontWeight) {
            val capa = capaEn(medidor, t, r, letra, tinta, tam, peso = peso, minimo = tam * 0.6f) ?: return
            drawText(capa, topLeft = Offset(r.center.x - capa.size.width / 2f, r.center.y - capa.size.height / 2f))
        }
        val r = s.titulo.deflate(3.6f * U)
        val (n1, n2) = partir(medidor, e.nombre, r.width, 14f)
        if (n2 == null) linea(n1, r, LETRA, 14f, FontWeight.Bold)
        else {
            // Los dos renglones, a la misma letra: la que deja caber al más largo.
            val estilo = TextStyle(fontFamily = LETRA, fontSize = 13.5f.sp, fontWeight = FontWeight.Bold)
            val largo = maxOf(medidor.measure(n1, estilo, maxLines = 1, softWrap = false).size.width,
                medidor.measure(n2, estilo, maxLines = 1, softWrap = false).size.width)
            val tam = 13.5f * minOf(1f, r.width * 0.97f / largo.coerceAtLeast(1))
            linea(n1, Rect(r.left, r.top, r.right, r.center.y + 0.6f * U), LETRA, tam, FontWeight.Bold)
            linea(n2, Rect(r.left, r.center.y - 0.6f * U, r.right, r.bottom), LETRA, tam, FontWeight.Bold)
        }
        val q = s.tira.deflate(3f * U)
        val i = e.cuenta.indexOf(" · ")
        if (i > 0) {
            linea(e.cuenta.substring(0, i), Rect(q.left, q.top, q.right, q.center.y + 0.5f * U), CUENTA, 10f, FontWeight.SemiBold)
            linea(e.cuenta.substring(i + 3), Rect(q.left, q.center.y - 0.5f * U, q.right, q.bottom), CUENTA, 9.5f, FontWeight.Normal)
        } else linea(e.cuenta, q, CUENTA, 10f, FontWeight.SemiBold)
    }

    /** El nombre en un renglón si cabe a [tam]; si no, partido en el espacio más cercano a su mitad. */
    private fun partir(medidor: TextMeasurer, texto: String, ancho: Float, tam: Float): Pair<String, String?> {
        val una = medidor.measure(texto, TextStyle(fontFamily = LETRA, fontSize = tam.sp, fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false).size.width
        if (una <= ancho) return texto to null
        val medio = texto.length / 2
        var mejor = -1
        for (i in texto.indices) if (texto[i] == ' ' && (mejor < 0 || abs(i - medio) < abs(mejor - medio))) mejor = i
        return if (mejor <= 0) texto to null else texto.substring(0, mejor) to texto.substring(mejor + 1)
    }

    // ---------------------------------------------------------------- al abrirse

    /**
     * La tapa que se abre ([a], de 0 a 1): sobre la imagen guardada del cuaderno cerrado se pinta la primera hoja (el washi con su
     * marco de tinta, columnas de trazos sueltos sin forma de letra, leídas de derecha a izquierda, y un sello bermellón liso) y,
     * encima, la tapa que se dobla junto a las puntadas y gira hacia quien mira y a la derecha: se angosta, se vuelve de canto y
     * enseña su forro. Lo escrito en las tiras se desvanece al empezar (no se deforma).
     */
    fun DrawScope.abriendo(e: EstadoLibreta, s: SitioLibretaEdo, l: LuzLibretaEdo, medidor: TextMeasurer, a: Float) {
        val U = s.U
        val f = cara(s)
        val th = a * 0.88f * PI.toFloat()
        val co = cos(th); val si = sin(th)
        val bis = f.bisagra
        clipRect(0f, 0f, bis, s.liston.top) { hoja(e, s, l, f, si) }
        // La tapa que gira: x' = bisagra + A·(x − bisagra) e y' = y + B·(x − bisagra) (lo que se acerca baja un poco).
        val A = co + 0.3f * si
        val B = -0.25f * si
        val m = Matrix()
        m.values[0] = A; m.values[1] = B
        m.values[12] = bis - A * bis; m.values[13] = -B * bis
        val texto = (1f - a / 0.1f).coerceIn(0f, 1f)
        withTransform({ transform(m) }) {
            clipRect(0f, 0f, bis, s.h) {
                if (A >= 0f) {
                    tapa(e, s, l, medidor, f, texto)
                    drawPath(f.cara, l.sombra(0.3f * si))
                } else {
                    // El forro: el papel de dentro, con el índigo doblado por los bordes.
                    drawPath(f.cara, l.aLoAncho(s.bx, bis, s.cabeza, col = T.AI_HONDO))
                    val forro = Rect(s.bx + 3f * U, s.cabeza + 3f * U, bis, s.pieLibro - 3f * U)
                    clipPath(f.cara) { drawRect(papel(l, forro.center), forro.topLeft, forro.size) }
                    clipPath(f.cara) { drawRect(l.sombra(0.12f + 0.25f * (1f + A)), forro.topLeft, forro.size) }
                }
            }
        }
        // El canto libre de la tapa: el grueso del papel, que se ve más cuanto más de canto está.
        val p1 = Offset(bis + A * (s.tl.x - bis), s.tl.y + B * (s.tl.x - bis))
        val p2 = Offset(bis + A * (s.bl.x - bis), s.bl.y + B * (s.bl.x - bis))
        drawLine(l.t(T.AI_HONDO, p1), p1, p2, (MuebleLibretaEdo.TAPA * (0.5f + 0.8f * si)) * U)
        drawLine(if (l.oscuro) l.filo(0.6f, p1) else LUZ_MUEBLE.copy(alpha = 0.4f * si), p1, p2, 0.5f * U)
    }

    /** La primera hoja: el washi, su marco de tinta, las columnas de trazos y el sello liso; con la sombra de la tapa que se levanta. */
    private fun DrawScope.hoja(e: EstadoLibreta, s: SitioLibretaEdo, l: LuzLibretaEdo, f: CaraLibroEdo, si: Float) {
        val U = s.U
        drawPath(f.cara, Brush.horizontalGradient(listOf(papel(l, s.bl), papel(l, s.br)), s.bx, s.bx + s.anchoLibro))
        clipPath(f.cara) {
            drawPath(f.cara, l.sombra(0.08f))
            val marco = Rect(s.bx + 9f * U, s.cabeza + 11f * U, f.bisagra - 5f * U, s.pieLibro - 13f * U)
            val linea = tinta(l).copy(alpha = 0.7f)
            drawRect(linea, marco.topLeft, marco.size, style = Stroke(0.9f * U))
            drawRect(linea.copy(alpha = 0.4f), marco.deflate(1.6f * U).topLeft, marco.deflate(1.6f * U).size, style = Stroke(0.4f * U))
            // Las columnas, de derecha a izquierda: trazos sueltos, sin forma de letra.
            val trazo = tinta(l).copy(alpha = 0.62f)
            var x = marco.right - 6f * U; var j = 0
            while (x > marco.left + 4f * U) {
                drawLine(linea.copy(alpha = 0.18f), Offset(x + 4f * U, marco.top + 2f * U), Offset(x + 4f * U, marco.bottom - 2f * U), 0.4f * U)
                var y = marco.top + (if (j == 0) 5f else 4f) * U; var k = 0
                val fin = marco.bottom - (if (j % 3 == 2) 34f else 6f) * U
                while (y < fin) {
                    val largo = (1.4f + 3.8f * azar(e.semilla + j, k)) * U
                    drawLine(trazo, Offset(x, y), Offset(x + (azar(7250 + j, k) - 0.5f) * 1.4f * U, minOf(y + largo, fin)), 1f * U, StrokeCap.Round)
                    y += largo + (1.8f + 2.2f * azar(7260 + j, k)) * U; k++
                }
                x -= 8.5f * U; j++
            }
            val sello = Rect(marco.right - 13f * U, marco.top + 3f * U, marco.right - 3f * U, marco.top + 13f * U)
            drawRect(l.t(T.SHU, sello.center).copy(alpha = 0.85f), sello.topLeft, sello.size)
            drawRect(papel(l, sello.center).copy(alpha = 0.55f), sello.deflate(1.4f * U).topLeft, sello.deflate(1.4f * U).size, style = Stroke(0.6f * U))
            // La sombra de la tapa que se levanta, junto a la bisagra.
            drawRect(Brush.horizontalGradient(listOf(Color.Transparent, l.sombra(0.4f * si)), f.bisagra - s.anchoLibro * (0.15f + 0.5f * si), f.bisagra),
                Offset(s.bx, s.cabeza), Size(s.anchoLibro, s.pieLibro - s.cabeza))
        }
    }
}
