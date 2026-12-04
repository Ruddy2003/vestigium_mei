package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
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
import io.github.ruddy2003.vestigium.ui.biblioteca.TintaLibretaSeda as T
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.LUZ_MUEBLE
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * La cara de la tapa del libro y su labrado, armados una vez por tamaño (no dependen de la cuenta): el trapecio de la tapa (más
 * angosta arriba, por el escorzo), el filete de oro y la seda labrada con medallones de perlas, cada uno con su roseta de ocho
 * pétalos, y un rombo chico entre medallón y medallón.
 */
internal class CaraLibroSeda(val s: SitioLibretaSeda) {
    private val U = s.U
    fun izq(y: Float) = s.bl.x + (s.tl.x - s.bl.x) * ((s.pieLibro - y) / (s.pieLibro - s.cabeza))
    fun der(y: Float) = s.br.x + (s.tr.x - s.br.x) * ((s.pieLibro - y) / (s.pieLibro - s.cabeza))
    /** Un punto de la cara: [u] a lo ancho (0 a 1) y [v] a lo alto (0 arriba, 1 abajo). */
    fun en(u: Float, v: Float): Offset {
        val y = s.cabeza + (s.pieLibro - s.cabeza) * v
        return Offset(izq(y) + (der(y) - izq(y)) * u, y)
    }
    val cara = poliLibretaSeda(s.tl.x, s.tl.y, s.tr.x, s.tr.y, s.br.x, s.br.y, s.bl.x, s.bl.y)
    private val iu = 4.5f * U / s.anchoLibro
    private val iv = 4.5f * U / (s.pieLibro - s.cabeza)
    val filete = en(iu, iv).let { a -> en(1f - iu, iv).let { b -> en(1f - iu, 1f - iv).let { c -> en(iu, 1f - iv).let { d ->
        poliLibretaSeda(a.x, a.y, b.x, b.y, c.x, c.y, d.x, d.y) } } } }
    /** Las perlas de los cercos, los pétalos y el corazón de las rosetas, y los rombos de entre medallones. */
    val perlas = Path()
    val rosetas = Path()
    val rombos = Path()

    init {
        val r = 9.5f * U
        val pasoX = s.anchoLibro * 0.25f
        val pasoY = 23f * U
        var fila = 0
        var y = s.cabeza + 3f * U
        while (y < s.pieLibro + r) {
            var x = s.bx - (if (fila % 2 == 0) pasoX * 0.5f else 0f)
            while (x < s.bx + s.anchoLibro + r) {
                val c = Offset(x, y)
                for (k in 0 until 12) {
                    val a = 2f * PI.toFloat() * k / 12
                    val p = Offset(c.x + r * cos(a), c.y + r * sin(a))
                    perlas.addOval(Rect(p.x - 0.95f * U, p.y - 0.95f * U, p.x + 0.95f * U, p.y + 0.95f * U))
                }
                for (k in 0 until 8) {
                    val a = 2f * PI.toFloat() * k / 8 + PI.toFloat() / 8
                    val p = Offset(c.x + r * 0.46f * cos(a), c.y + r * 0.46f * sin(a))
                    rosetas.addOval(Rect(p.x - 1.5f * U, p.y - 1.5f * U, p.x + 1.5f * U, p.y + 1.5f * U))
                }
                rosetas.addOval(Rect(c.x - 1.4f * U, c.y - 1.4f * U, c.x + 1.4f * U, c.y + 1.4f * U))
                // El rombo del hueco de la derecha, entre este medallón y el de la fila de abajo.
                val q = Offset(x + pasoX * 0.5f, y + pasoY * 0.5f)
                rombos.moveTo(q.x, q.y - 2.6f * U); rombos.lineTo(q.x + 1.8f * U, q.y); rombos.lineTo(q.x, q.y + 2.6f * U)
                rombos.lineTo(q.x - 1.8f * U, q.y); rombos.close()
                x += pasoX
            }
            y += pasoY; fila++
        }
    }
}

/**
 * El libro plegado de momentos en su atril: la tabla del atril que asoma a la izquierda, el bloque de los pliegues (la tabla de
 * atrás, el papel con el zigzag de los pliegues en la cabeza y en el canto, que engorda con las hojas, y el grueso de la tabla
 * de delante), la tapa de seda carmesí labrada con su rótulo, su tira y el cordón con el botón de hueso, el listón del atril, las
 * cintas de registro, el cuenco de tinta con el cálamo y el sello de piedra con su cordón. Al abrirse, la tapa gira sobre su
 * canto izquierdo y deja ver el primer pliegue.
 */
internal object LibroLibretaSeda {
    private val LETRA = LetraExtra.almendra
    /** El grueso de cada tabla del libro, en dp. */
    private const val TABLA = 2.2f

    private var cara: CaraLibroSeda? = null
    private fun cara(s: SitioLibretaSeda): CaraLibroSeda =
        cara?.takeIf { it.s.w == s.w && it.s.h == s.h && it.s.U == s.U } ?: CaraLibroSeda(s).also { cara = it }

    /** La franja en L (la cabeza arriba y el canto a la derecha) entre las honduras [d0] y [d1] detrás de la cara de la tapa. */
    private fun banda(s: SitioLibretaSeda, d0: Float, d1: Float): Path {
        val a = s.atras(s.tl, d0); val b = s.atras(s.tl, d1); val c = s.atras(s.tr, d1)
        val d = s.atras(s.br, d1); val e = s.atras(s.br, d0); val f = s.atras(s.tr, d0)
        return poliLibretaSeda(a.x, a.y, b.x, b.y, c.x, c.y, d.x, d.y, e.x, e.y, f.x, f.y)
    }

    /** El papel del rótulo y de los pliegues: de noche, casi no se apaga cerca de la lámpara (es lo más claro del libro). */
    private fun papel(l: LuzLibretaSeda, p: Offset): Color {
        if (!l.oscuro) return l.t(T.PAPEL, p)
        val k = l.k(p)
        return mezcla(mezcla(T.PAPEL, T.NOCHE, 0.46f - 0.4f * k), T.LLAMA, 0.12f * k)
    }

    private fun tinta(l: LuzLibretaSeda) = if (l.oscuro) mezcla(T.TINTA, T.NOCHE, 0.25f) else T.TINTA

    fun DrawScope.libro(e: EstadoLibreta, s: SitioLibretaSeda, l: LuzLibretaSeda, medidor: TextMeasurer) {
        val f = cara(s)
        sombras(s, l)
        atril(s, l)
        bloque(s, l)
        tapa(e, s, l, medidor, f, 1f)
        cordon(s, l, f)
        liston(s, l)
        cintas(s, l)
        cuenco(s, l)
        sello(s, l)
    }

    // ---------------------------------------------------------------- las sombras que echa

    /**
     * De día, el sol de la reja (arriba a la izquierda) tira la sombra del libro y del atril a la derecha: en el fieltro y, más
     * arriba, en el muro, violeta y blanda. De noche, la lámpara del nicho (arriba a la derecha, en el muro) la tira a la izquierda
     * por la tapa del arcón, hacia delante; en el muro no deja sombra (la lámpara está en el mismo muro).
     */
    private fun DrawScope.sombras(s: SitioLibretaSeda, l: LuzLibretaSeda) {
        val U = s.U; val g = s.grueso / U
        val d3 = 2 * TABLA + g
        val a = s.atras(s.tl, d3); val b = s.atras(s.tr, d3); val c = s.atras(s.br, d3)
        val silueta = poliLibretaSeda(s.tl.x, s.tl.y, a.x, a.y, b.x, b.y, c.x, c.y, s.br.x, s.br.y, s.bl.x, s.bl.y)
        if (!l.oscuro) {
            clipRect(0f, 0f, s.w, s.tapaAtras) {
                for (i in 0 until 4) translate((10f + 3f * i) * U, (6f + 2f * i) * U) { drawPath(silueta, l.sombra(0.055f)) }
            }
            val x0 = c.x + 2f * U
            drawPath(poliLibretaSeda(s.br.x + 6f * U, 177f * U, x0, s.tapaAtras + 3f * U, x0 + 26f * U, s.tapaAtras + 2f * U, s.br.x + 30f * U, 178f * U),
                l.sombra(0.22f))
        } else {
            // Solo en la tapa, y se apaga al alejarse del libro: más allá la lámpara ya casi no llega y alumbra la luna, a la que
            // el libro no le tapa nada (no un velo encima de la madera en luna).
            val y0 = s.enTapa(3f, 1.5f)
            clipPath(s.caraTapa()) {
                drawPath(poliLibretaSeda(s.bx - 6f * U, 168f * U, s.bx - 6f * U, 177f * U, s.bx - 52f * U, y0 + 2f * U, s.bx - 70f * U, 169f * U),
                    Brush.horizontalGradient(listOf(l.sombra(0f), l.sombra(0.12f), l.sombra(0.32f)), s.bx - 46f * U, s.bx - 6f * U))
            }
        }
    }

    // ---------------------------------------------------------------- el atril

    /** La tabla inclinada del atril, detrás del libro: asoma a la izquierda (con su veta) y un poco a la derecha del bloque. */
    private fun DrawScope.atril(s: SitioLibretaSeda, l: LuzLibretaSeda) {
        val U = s.U; val g = s.grueso / U
        val dA = 2 * TABLA + g + 1.4f
        val arriba = 70f * U; val abajo = 172f * U
        val ti = Offset(s.bx - 5f * U, arriba); val bi = Offset(s.bx - 8f * U, abajo)
        val td = s.atras(Offset(s.br.x + 4f * U, arriba), dA); val bd = s.atras(Offset(s.br.x + 4f * U, abajo), dA)
        val tabla = poliLibretaSeda(bi.x, bi.y, ti.x, ti.y, td.x, td.y, bd.x, bd.y)
        drawPath(tabla, l.aLoAlto(arriba, abajo, ti.x, 0.25f, mezcla(T.ALAMO, T.ALAMO_OSC, 0.45f)))
        clipPath(tabla) {
            with(l) { rejaEn(tabla, 20f, T.ALAMO_OSC, ti, 0.9f) }
            for (j in 0 until 4) {
                val x = ti.x + (1.5f + 2.6f * j) * U
                drawLine(l.sombra(0.14f), Offset(x, arriba), Offset(x - 2.5f * U, abajo), 0.6f * U)
            }
            // La sombra del libro en la tabla, junto a su lomo.
            drawRect(l.sombra(if (l.oscuro) 0.45f else 0.3f), Offset(s.bx - 2.2f * U, arriba), Size(4f * U, abajo - arriba))
        }
        drawLine(l.filo(0.6f, ti), ti, Offset(s.bx + 1f * U, arriba - 0.3f * U), 0.9f * U)
        drawLine(l.helado(0.6f, ti), bi, ti, 0.8f * U)
        // La punta derecha de la tabla, más allá del bloque: su canto mira a la lámpara.
        if (l.oscuro) drawLine(l.filo(0.7f, td), td, bd, 0.9f * U)
    }

    /** El listón del atril, delante del pie del libro: su cara de arriba en luz, su cara de delante y la moldura. */
    private fun DrawScope.liston(s: SitioLibretaSeda, l: LuzLibretaSeda) {
        val U = s.U; val r = s.liston
        drawRect(l.sombra(if (l.oscuro) 0.5f else 0.4f), Offset(r.left + 1f * U, r.bottom - 0.4f * U), Size(r.width + 1f * U, 2.2f * U))
        val arriba = poliLibretaSeda(r.left, r.top, r.left + 2.2f * U, r.top - 2f * U, r.right + 2.2f * U, r.top - 2f * U, r.right, r.top)
        drawPath(arriba, l.aLoAncho(r.left, r.right, r.top, col = mezcla(T.ALAMO, T.ALAMO_LUZ, 0.55f)))
        drawRect(l.aLoAncho(r.left, r.right, r.center.y, 0.2f, T.ALAMO), r.topLeft, r.size)
        with(l) { rejaEn(Path().apply { addRect(r) }, 29f, T.ALAMO, r.topLeft, 0.9f) }
        drawLine(l.sombra(0.3f), Offset(r.left, r.top + 2.6f * U), Offset(r.right, r.top + 2.6f * U), 0.6f * U)
        drawLine(l.filo(0.4f, Offset(r.right, r.top)), Offset(r.left, r.top + 3.4f * U), Offset(r.right, r.top + 3.4f * U), 0.5f * U)
        drawLine(l.filo(0.7f, Offset(r.right, r.top)), Offset(r.left, r.top), Offset(r.right, r.top), 0.8f * U)
        // Su cabeza derecha, que mira a la lámpara (de noche) y a la sombra (de día).
        val cab = poliLibretaSeda(r.right, r.top, r.right + 2.2f * U, r.top - 2f * U, r.right + 2.2f * U, r.bottom - 2f * U, r.right, r.bottom)
        drawPath(cab, l.t(T.ALAMO_OSC, Offset(r.right, r.center.y)))
        drawPath(cab, l.filo(0.5f, Offset(r.right, r.top)))
        drawLine(l.helado(0.7f, r.topLeft), r.topLeft, Offset(r.left, r.bottom), 0.9f * U)
    }

    // ---------------------------------------------------------------- el bloque de los pliegues

    /**
     * Lo que se ve detrás de la cara de la tapa: el grueso de la tabla de atrás, el papel plegado (la cabeza, de cara al cielo;
     * el canto, de cara a la derecha) con el zigzag de los pliegues, y el grueso de la tabla de delante. En el canto, cada doblez
     * es una cresta en luz con su valle en sombra; en la cabeza, cada hoja es una raya fina.
     */
    private fun DrawScope.bloque(s: SitioLibretaSeda, l: LuzLibretaSeda) {
        val U = s.U; val g = s.grueso / U
        val d1 = TABLA; val d2 = TABLA + g; val d3 = 2 * TABLA + g
        val rojoHondo = mezcla(T.CARMESI, T.HOLLIN, 0.35f)
        drawPath(banda(s, d2, d3), l.aLoAncho(s.tl.x, s.atras(s.tr, d3).x, s.cabeza, 0.3f, rojoHondo))
        drawLine(l.t(T.ORO, s.atras(s.tr, d3)).copy(alpha = 0.6f), s.atras(s.tl, d3), s.atras(s.tr, d3), 0.6f * U)
        // El papel: la cabeza en luz de día (de noche, la luna); el canto, hacia la lámpara.
        val a1 = s.atras(s.tl, d1); val b1 = s.atras(s.tr, d1); val c1 = s.atras(s.br, d1)
        val a2 = s.atras(s.tl, d2); val b2 = s.atras(s.tr, d2); val c2 = s.atras(s.br, d2)
        val cabeza = poliLibretaSeda(a1.x, a1.y, b1.x, b1.y, b2.x, b2.y, a2.x, a2.y)
        val canto = poliLibretaSeda(b1.x, b1.y, c1.x, c1.y, c2.x, c2.y, b2.x, b2.y)
        val cabezaColor = if (l.oscuro) mezcla(l.t(T.PAPEL, b1, 0.6f), T.LUNA, 0.18f * l.frio(a1) + 0.05f)
        else mezcla(l.t(T.PAPEL, a1), LUZ_MUEBLE, 0.3f)
        drawPath(cabeza, Brush.horizontalGradient(listOf(cabezaColor, if (l.oscuro) l.t(T.PAPEL, b1, 0.3f) else l.t(T.PAPEL, b1, 0.15f)), a1.x, b2.x))
        drawPath(canto, l.aLoAlto(b1.y, c1.y, b1.x, if (l.oscuro) 0f else 0.55f, T.PAPEL))
        // Los pliegues.
        val n = (g / 1.9f).toInt().coerceIn(1, 11)
        for (i in 1 until n) {
            val d = d1 + g * i / n
            val t = s.atras(s.tl, d); val r = s.atras(s.tr, d); val b = s.atras(s.br, d)
            drawLine(l.sombra(0.28f), t, r, 0.45f * U)
            if (i % 2 == 1) {
                drawLine(l.sombra(if (l.oscuro) 0.4f else 0.32f), r, b, 0.55f * U)
            } else {
                drawLine(if (l.oscuro) l.filo(0.7f, r) else LUZ_MUEBLE.copy(alpha = 0.32f), r, b, 0.7f * U)
                drawCircle(cabezaColor, 0.75f * U, r)
            }
        }
        // Cada hoja asoma un poco distinta en la cabeza (no es un taco liso).
        for (i in 0 until n) {
            val d = d1 + g * (i + 0.5f) / n
            val t = s.atras(s.tl, d)
            val x = t.x + (6f + 70f * azar(6201, i)) * U * (s.anchoLibro / (100f * U))
            drawLine(l.sombra(0.16f), Offset(x, t.y - 0.1f * U), Offset(x + (4f + 6f * azar(6202, i)) * U, t.y - 0.1f * U), 0.4f * U)
        }
        drawPath(canto, l.sombra(0.25f), style = Stroke(0.5f * U))
        // La tabla de delante: su grueso, forrado de la misma seda que se dobla por el canto.
        drawPath(banda(s, 0f, d1), l.aLoAncho(s.tl.x, b1.x, s.cabeza, 0.15f, T.CARMESI))
        drawLine(if (l.oscuro) l.helado(0.4f, s.tl) else LUZ_MUEBLE.copy(alpha = 0.5f), s.tl, a1, 0.8f * U)
        drawLine(if (l.oscuro) l.filo(0.8f, s.tr) else LUZ_MUEBLE.copy(alpha = 0.3f), s.tr, b1, 0.8f * U)
    }

    // ---------------------------------------------------------------- la tapa

    /**
     * La cara de la tapa: la seda carmesí con su labrado de medallones de perlas en oro (apenas marcados), su brillo, el filete de
     * oro y, pegados, el rótulo de papel con su filete bermellón y el nombre en dos renglones, y la tira con la cuenta. [texto]: lo
     * que se ve de lo escrito (al abrirse, se desvanece; no se deforma).
     */
    private fun DrawScope.tapa(e: EstadoLibreta, s: SitioLibretaSeda, l: LuzLibretaSeda, medidor: TextMeasurer, f: CaraLibroSeda, texto: Float) {
        val U = s.U
        val x0 = s.bx; val x1 = s.bx + s.anchoLibro; val ym = (s.cabeza + s.pieLibro) / 2
        drawPath(f.cara, l.aLoAncho(x0, x1, ym, col = T.CARMESI))
        clipPath(f.cara) {
            with(l) { rejaEn(f.cara, s.hondoTapa - s.hondoLibro, T.CARMESI, s.bl, 0.85f) }
            // La sombra propia de arriba abajo (la tapa se recuesta: arriba recibe más cielo).
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, l.sombra(if (l.oscuro) 0.25f else 0.16f)), s.cabeza, s.pieLibro),
                Offset(x0, s.cabeza), Size(s.anchoLibro, s.pieLibro - s.cabeza))
            val oro = l.aLoAncho(x0, x1, ym, col = T.ORO)
            drawPath(f.rombos, oro, alpha = 0.26f)
            drawPath(f.perlas, oro, alpha = 0.44f)
            drawPath(f.rosetas, oro, alpha = 0.34f)
            // El brillo de la seda: de día, una faja clara en diagonal; de noche, el lado de la lámpara.
            if (!l.oscuro) drawRect(Brush.linearGradient(listOf(Color.Transparent, LUZ_MUEBLE.copy(alpha = 0.2f), Color.Transparent),
                Offset(x0, s.cabeza), Offset(x1, s.pieLibro)), Offset(x0, s.cabeza), Size(s.anchoLibro, s.pieLibro - s.cabeza))
            else drawRect(Brush.horizontalGradient(listOf(Color.Transparent, T.LLAMA.copy(alpha = 0.16f * l.k(s.tr) + 0.03f)), x0 + s.anchoLibro * 0.45f, x1),
                Offset(x0, s.cabeza), Size(s.anchoLibro, s.pieLibro - s.cabeza))
        }
        drawPath(f.filete, l.aLoAncho(x0, x1, ym, col = T.ORO), alpha = 0.75f, style = Stroke(0.9f * U))
        // Los filos: el de arriba y el de la izquierda; el de la derecha, de noche, con la lámpara.
        drawLine(if (l.oscuro) l.helado(0.55f, s.tl) else LUZ_MUEBLE.copy(alpha = 0.55f), s.tl, s.tr, 0.9f * U)
        drawLine(if (l.oscuro) l.helado(0.7f, s.bl) else LUZ_MUEBLE.copy(alpha = 0.35f), s.tl, s.bl, 0.9f * U)
        drawLine(if (l.oscuro) l.filo(0.75f, s.tr) else l.sombra(0.3f), s.tr, s.br, 0.9f * U)
        rotulo(e, s, l, medidor, texto)
    }

    /** El rótulo de papel con el nombre y, debajo, la tira con la cuenta; con su sombra hacia el lado contrario a la luz. */
    private fun DrawScope.rotulo(e: EstadoLibreta, s: SitioLibretaSeda, l: LuzLibretaSeda, medidor: TextMeasurer, texto: Float) {
        val U = s.U
        val corre = if (l.oscuro) Offset(-1.5f * U, 1.3f * U) else Offset(1.3f * U, 1.7f * U)
        listOf(s.rotulo, s.tira).forEachIndexed { i, r ->
            drawRect(l.sombra(if (l.oscuro) 0.5f else 0.3f), r.topLeft + corre, r.size)
            drawRect(Brush.horizontalGradient(listOf(papel(l, r.centerLeft), papel(l, r.centerRight)), r.left, r.right), r.topLeft, r.size)
            if (!l.oscuro) with(l) { rejaEn(Path().apply { addRect(r) }, s.hondoTapa - s.hondoLibro, T.PAPEL, r.centerLeft, 0.6f) }
            // El papel no es liso: unas fibras y el canto de arriba en luz.
            for (k in 0 until 5) {
                val y = r.top + r.height * (0.15f + 0.17f * k)
                drawLine(l.sombra(0.06f), Offset(r.left + 2f * U, y), Offset(r.right - 2f * U, y + (azar(6210 + i, k) - 0.5f) * U), 0.5f * U)
            }
            drawLine(if (l.oscuro) l.helado(0.5f, r.topLeft) else LUZ_MUEBLE.copy(alpha = 0.7f), r.topLeft, r.topRight, 0.7f * U)
            if (i == 0) drawRect(l.t(T.BERMELLON, r.center), r.deflate(2.6f * U).topLeft, r.deflate(2.6f * U).size, style = Stroke(0.9f * U))
            else drawRect(l.aLoAncho(r.left, r.right, r.center.y, col = T.ORO), r.topLeft, r.size, style = Stroke(0.8f * U))
        }
        if (texto <= 0.01f) return
        val tinta = tinta(l).copy(alpha = texto)
        fun linea(t: String, r: Rect, tam: Float, peso: FontWeight) {
            val capa = capaEn(medidor, t, r, LETRA, tinta, tam, peso = peso, minimo = tam * 0.6f) ?: return
            drawText(capa, topLeft = Offset(r.center.x - capa.size.width / 2f, r.center.y - capa.size.height / 2f))
        }
        val r = s.rotulo.deflate(4.5f * U)
        val (n1, n2) = partir(medidor, e.nombre, r.width, 15f)
        if (n2 == null) linea(n1, r, 15f, FontWeight.Bold)
        else {
            linea(n1, Rect(r.left, r.top, r.right, r.center.y + 0.6f * U), 14f, FontWeight.Bold)
            linea(n2, Rect(r.left, r.center.y - 0.6f * U, r.right, r.bottom), 14f, FontWeight.Bold)
        }
        val q = s.tira.deflate(2.5f * U)
        val i = e.cuenta.indexOf(" · ")
        if (i > 0) {
            linea(e.cuenta.substring(0, i), Rect(q.left, q.top, q.right, q.center.y + 0.5f * U), 10.5f, FontWeight.Normal)
            linea(e.cuenta.substring(i + 3), Rect(q.left, q.center.y - 0.5f * U, q.right, q.bottom), 9.5f, FontWeight.Normal)
        } else linea(e.cuenta, q, 10.5f, FontWeight.Normal)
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

    /**
     * El cordón de seda azafrán que ciñe el libro, abajo (lejos del nombre y de la cuenta): cruza la tapa, da la vuelta por el
     * canto y se ata en el botón de hueso, cerca del borde derecho.
     */
    private fun DrawScope.cordon(s: SitioLibretaSeda, l: LuzLibretaSeda, f: CaraLibroSeda) {
        val U = s.U; val g = s.grueso / U
        val y = s.cordon
        val a = Offset(f.izq(y) - 0.6f * U, y + 0.8f * U); val b = Offset(f.der(y), y)
        val c = s.atras(b, 2 * TABLA + g + 0.4f)
        val boton = Offset(b.x - 10f * U, y - 0.2f * U)
        val color = l.aLoAncho(a.x, c.x, y, col = T.AZAFRAN)
        drawLine(l.sombra(0.35f), a + Offset(0.6f * U, 1.4f * U), b + Offset(0.4f * U, 1.4f * U), 1.6f * U)
        drawLine(color, a, b, 1.8f * U)
        drawLine(color, b, c, 1.6f * U)
        // La torsión de la seda.
        drawLine(l.sombra(0.35f), a, b, 1.8f * U, pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.8f * U, 1.6f * U)))
        drawLine(if (l.oscuro) l.filo(0.6f, b) else LUZ_MUEBLE.copy(alpha = 0.45f), a - Offset(0f, 0.5f * U), b - Offset(0f, 0.5f * U), 0.5f * U)
        // El botón de hueso: un tarugo con su lazada.
        drawOval(l.sombra(0.4f), Offset(boton.x - 4.4f * U, boton.y - 1.3f * U), Size(9.6f * U, 4.2f * U))
        drawOval(l.t(mezcla(T.PAPEL, T.ADOBE, 0.25f), boton), Offset(boton.x - 5f * U, boton.y - 2.1f * U), Size(9.4f * U, 3.8f * U))
        drawLine(if (l.oscuro) l.filo(0.8f, boton) else LUZ_MUEBLE.copy(alpha = 0.7f), Offset(boton.x - 3.6f * U, boton.y - 1.3f * U), Offset(boton.x + 3f * U, boton.y - 1.4f * U), 0.6f * U)
        drawArc(color, 200f, 220f, false, Offset(boton.x - 2.4f * U, boton.y - 3.2f * U), Size(4.8f * U, 6.4f * U), style = Stroke(1.2f * U))
    }

    // ---------------------------------------------------------------- las cintas

    /** Las cintas de seda de registro: salen del pie, pasan por el listón y el fieltro y cuelgan por el canto del arcón. */
    private fun DrawScope.cintas(s: SitioLibretaSeda, l: LuzLibretaSeda) {
        val U = s.U
        val colores = listOf(T.VERDE, T.ANIL, T.AZAFRAN, T.BERMELLON, mezcla(T.PAPEL, T.AZAFRAN, 0.2f))
        for (i in 0 until s.cintas) {
            val x = s.bx + s.anchoLibro * (0.1f + 0.085f * i) + (azar(6220, i) - 0.5f) * 2f * U
            val fin = s.tapaCanto + (14f + 5f * i + 7f * azar(6221, i)) * U
            val y0 = s.liston.top - 1.5f * U
            val an = 1.5f * U
            val lado = (azar(6222, i) - 0.5f) * 3f * U
            val cinta = Path().apply {
                moveTo(x - an, y0)
                lineTo(x - an + lado * 0.3f, s.tapaCanto + 4f * U)
                lineTo(x - an + lado, fin)
                lineTo(x + lado, fin - 2.4f * U)
                lineTo(x + an + lado, fin)
                lineTo(x + an + lado * 0.3f, s.tapaCanto + 4f * U)
                lineTo(x + an, y0)
                close()
            }
            val p = Offset(x, s.tapaCanto)
            translate(if (l.oscuro) -1.2f * U else 1.2f * U, 1f * U) { drawPath(cinta, l.sombra(0.3f)) }
            drawPath(cinta, l.aLoAlto(y0, fin, x, 0.1f, colores[i % colores.size]))
            // El doblez sobre el listón y el del canto del fieltro.
            drawLine(if (l.oscuro) l.filo(0.5f, p) else LUZ_MUEBLE.copy(alpha = 0.45f), Offset(x - an, s.liston.top), Offset(x + an, s.liston.top), 0.8f * U)
            drawLine(l.sombra(0.35f), Offset(x - an, s.liston.bottom + 0.6f * U), Offset(x + an, s.liston.bottom + 0.6f * U), 0.9f * U)
            drawLine(if (l.oscuro) l.filo(0.4f, p) else LUZ_MUEBLE.copy(alpha = 0.35f), Offset(x - an + lado * 0.3f, s.tapaCanto + 4f * U), Offset(x + an + lado * 0.3f, s.tapaCanto + 4f * U), 0.6f * U)
            drawLine(l.helado(0.5f, p), Offset(x - an, y0), Offset(x - an + lado, fin), 0.5f * U)
        }
    }

    // ---------------------------------------------------------------- el cuenco y el sello

    /** El cuenco de tinta vidriado de turquesa, con la tinta negra dentro y el cálamo de caña recostado en su borde. */
    private fun DrawScope.cuenco(s: SitioLibretaSeda, l: LuzLibretaSeda) {
        val U = s.U; val p = s.cuenco
        val boca = Rect(p.x - 11f * U, p.y - 13f * U, p.x + 11f * U, p.y - 7f * U)
        // Su sombra, a la derecha: de día la echa el sol de la reja; de noche, la luna de la misma reja (la lámpara aquí ya no llega).
        drawOval(l.sombra(0.4f), Offset(p.x - 9f * U, p.y - 2.6f * U), Size(24f * U, 5f * U))
        // El cálamo, por detrás, apoyado en el borde: de la tinta hacia arriba a la izquierda.
        val pluma0 = Offset(p.x + 3f * U, p.y - 9f * U); val pluma1 = Offset(p.x - 13f * U, p.y - 35f * U)
        drawLine(l.sombra(0.3f), pluma0 + Offset(1.4f * U, 0.6f * U), pluma1 + Offset(1.4f * U, 0.6f * U), 2.2f * U)
        drawLine(l.t(T.PAJA, pluma1), pluma0, pluma1, 2.2f * U, StrokeCap.Round)
        drawLine(if (l.oscuro) l.helado(0.6f, pluma1) else LUZ_MUEBLE.copy(alpha = 0.55f), pluma0 - Offset(0.7f * U, 0.2f * U), pluma1 - Offset(0.7f * U, 0.2f * U), 0.6f * U)
        listOf(0.42f, 0.78f).forEach { k ->
            val q = Offset(pluma0.x + (pluma1.x - pluma0.x) * k, pluma0.y + (pluma1.y - pluma0.y) * k)
            drawLine(l.t(T.ALAMO_OSC, q), q - Offset(1.1f * U, -0.6f * U), q + Offset(1.1f * U, -0.6f * U), 0.7f * U)
        }
        // El cuerpo vidriado, la boca con su labio y la tinta.
        val cuerpo = Path().apply {
            moveTo(boca.left, boca.center.y)
            cubicTo(boca.left + 1f * U, p.y - 3f * U, p.x - 7f * U, p.y - 0.5f * U, p.x - 4.5f * U, p.y - 0.5f * U)
            lineTo(p.x + 4.5f * U, p.y - 0.5f * U)
            cubicTo(p.x + 7f * U, p.y - 0.5f * U, boca.right - 1f * U, p.y - 3f * U, boca.right, boca.center.y)
            close()
        }
        drawPath(cuerpo, l.aLoAncho(boca.left, boca.right, p.y - 5f * U, 0.2f, T.TURQUESA))
        clipPath(cuerpo) {
            drawOval(if (l.oscuro) l.helado(0.6f, boca.centerLeft) else LUZ_MUEBLE.copy(alpha = 0.55f), Offset(boca.left + 2.5f * U, p.y - 8f * U), Size(4f * U, 5f * U))
            drawRect(l.sombra(0.3f), Offset(p.x + 3f * U, boca.center.y), Size(10f * U, 12f * U))
        }
        drawRect(l.t(mezcla(T.ARCILLA, T.ADOBE, 0.5f), p), Offset(p.x - 4.5f * U, p.y - 1.2f * U), Size(9f * U, 1.4f * U))
        drawOval(l.t(mezcla(T.TURQUESA, T.PAPEL, 0.3f), boca.center), boca.topLeft, boca.size)
        drawOval(l.t(mezcla(T.TINTA, T.HOLLIN, 0.4f), boca.center), boca.deflate(1.4f * U).topLeft, boca.deflate(1.4f * U).size)
        drawOval(if (l.oscuro) l.helado(0.55f, boca.centerLeft) else Color.White.copy(alpha = 0.3f),
            Offset(boca.left + 4f * U, boca.top + 1.8f * U), Size(5f * U, 1.4f * U))
        drawLine(l.t(T.PAJA, pluma0), pluma0, pluma0 + Offset(-1.6f * U, -2.6f * U), 2.2f * U, StrokeCap.Round)
    }

    /**
     * El sello de piedra del mercader: una calcedonia pálida en forma de cúpula (la cara que sella, abajo, no se ve), perforada
     * arriba, con su cordón de seda carmesí que se le enrosca y deja caer los cabos en la tapa del arcón.
     */
    private fun DrawScope.sello(s: SitioLibretaSeda, l: LuzLibretaSeda) {
        val U = s.U; val p = s.sello
        val piedra = mezcla(T.TURQUESA, T.PAPEL, 0.6f)
        drawOval(l.sombra(0.42f), Offset(p.x - (if (l.oscuro) 10f else 5f) * U, p.y - 2.2f * U), Size(16f * U, 4.4f * U))
        // Los cabos del cordón, sueltos en la tapa.
        val cabo = Path().apply {
            moveTo(p.x + 6f * U, p.y - 4f * U)
            cubicTo(p.x + 11f * U, p.y - 4f * U, p.x + 10f * U, p.y - 0.5f * U, p.x + 16f * U, p.y - 0.4f * U)
            moveTo(p.x + 6f * U, p.y - 4f * U)
            cubicTo(p.x + 9f * U, p.y - 2f * U, p.x + 8f * U, p.y + 0.8f * U, p.x + 13f * U, p.y + 1.6f * U)
        }
        drawPath(cabo, l.t(T.CARMESI, p), style = Stroke(1.1f * U, cap = StrokeCap.Round))
        val cupula = Path().apply {
            moveTo(p.x - 7.5f * U, p.y)
            cubicTo(p.x - 8f * U, p.y - 4.5f * U, p.x - 4f * U, p.y - 7.5f * U, p.x, p.y - 7.5f * U)
            cubicTo(p.x + 4f * U, p.y - 7.5f * U, p.x + 8f * U, p.y - 4.5f * U, p.x + 7.5f * U, p.y)
            close()
        }
        drawPath(cupula, l.aLoAncho(p.x - 6f * U, p.x + 6f * U, p.y - 5f * U, 0.2f, piedra))
        clipPath(cupula) {
            // Las vetas de la calcedonia y la media luna de sombra del lado contrario a la luz.
            for (k in 0 until 3) drawOval(l.t(mezcla(piedra, T.ANIL, 0.25f), p).copy(alpha = 0.35f),
                Offset(p.x - (8f - 2f * k) * U, p.y - (6f - 1.5f * k) * U), Size((16f - 4f * k) * U, 10f * U), style = Stroke(0.5f * U))
            drawOval(l.sombra(0.32f), Offset(if (l.oscuro) p.x - 12f * U else p.x - 1f * U, p.y - 9f * U), Size(12f * U, 11f * U))
        }
        drawArc(if (l.oscuro) l.filo(0.8f, p) else LUZ_MUEBLE.copy(alpha = 0.7f), if (l.oscuro) 290f else 200f, 60f, false,
            Offset(p.x - 6.5f * U, p.y - 7f * U), Size(13f * U, 8f * U), style = Stroke(0.7f * U))
        // El cordón que pasa por la perforación, de lado a lado de la cúpula.
        drawLine(l.t(T.CARMESI, p), Offset(p.x - 7.6f * U, p.y - 3.6f * U), Offset(p.x - 5.6f * U, p.y - 4.2f * U), 1.1f * U, StrokeCap.Round)
        drawArc(l.t(T.CARMESI, p), 180f, 180f, false, Offset(p.x - 9.5f * U, p.y - 7.6f * U), Size(4f * U, 7f * U), style = Stroke(1.1f * U))
        drawCircle(l.t(mezcla(piedra, T.HOLLIN, 0.5f), p), 0.8f * U, Offset(p.x + 5.6f * U, p.y - 4f * U))
    }

    // ---------------------------------------------------------------- al abrirse

    /**
     * La tapa que se abre ([a], de 0 a 1): sobre la imagen guardada del libro cerrado se pinta el primer pliegue (el papel con
     * sus columnas de pauta y unos trazos sueltos, sin forma de letra, y un sello bermellón liso) y, encima, la tapa que gira
     * sobre su canto izquierdo hacia quien mira: se angosta, se vuelve de canto y enseña su forro de papel. Lo escrito en el
     * rótulo se desvanece al empezar (no se deforma).
     */
    fun DrawScope.abriendo(e: EstadoLibreta, s: SitioLibretaSeda, l: LuzLibretaSeda, medidor: TextMeasurer, a: Float) {
        val U = s.U
        val f = cara(s)
        val th = a * 0.88f * PI.toFloat()
        val co = cos(th); val si = sin(th)
        // El primer pliegue, donde estaba la tapa (y su grueso).
        drawPath(banda(s, 0f, TABLA + 0.3f), papel(l, s.tr))
        drawPath(f.cara, Brush.horizontalGradient(listOf(papel(l, s.bl), papel(l, s.br)), s.bx, s.bx + s.anchoLibro))
        clipPath(f.cara) {
            with(l) { rejaEn(f.cara, s.hondoTapa - s.hondoLibro, T.PAPEL, s.bl, 0.7f) }
            val pauta = l.t(T.BERMELLON, s.tl).copy(alpha = 0.22f)
            val trazo = tinta(l).copy(alpha = 0.6f)
            var j = 0
            var x = s.bx + s.anchoLibro - 12f * U
            while (x > s.bx + 14f * U) {
                drawLine(pauta, Offset(x + 4f * U, s.cabeza + 8f * U), Offset(x + 4f * U, s.pieLibro - 8f * U), 0.5f * U)
                var y = s.cabeza + 12f * U; var k = 0
                val fin = s.pieLibro - (if (j >= 4) 36f else 14f) * U
                while (y < fin) {
                    val largo = (1.6f + 4.4f * azar(e.semilla + j, k)) * U
                    drawLine(trazo, Offset(x, y), Offset(x + (azar(6230 + j, k) - 0.5f) * 1.2f * U, minOf(y + largo, fin)), 1.1f * U, StrokeCap.Round)
                    y += largo + (2f + 2.4f * azar(6240 + j, k)) * U; k++
                }
                x -= 9f * U; j++
            }
            val sello = Rect(s.bx + 10f * U, s.pieLibro - 30f * U, s.bx + 21f * U, s.pieLibro - 19f * U)
            drawRect(l.t(T.BERMELLON, sello.center).copy(alpha = 0.85f), sello.topLeft, sello.size)
            drawRect(papel(l, sello.center).copy(alpha = 0.6f), sello.deflate(1.5f * U).topLeft, sello.deflate(1.5f * U).size, style = Stroke(0.6f * U))
            // La sombra de la tapa que se levanta, junto al lomo.
            drawRect(Brush.horizontalGradient(listOf(l.sombra(0.4f * si), Color.Transparent), s.bx, s.bx + s.anchoLibro * (0.15f + 0.5f * si)),
                Offset(s.bx, s.cabeza), Size(s.anchoLibro, s.pieLibro - s.cabeza))
        }
        // La tapa que gira: x' = bisagra + A·(x − bisagra) e y' = y + B·(x − bisagra) (lo que se acerca baja un poco).
        val bisagra = s.bx + s.escorzo / 2
        val A = co - 0.2f * si
        val B = 0.16f * si
        val m = Matrix()
        m.values[0] = A; m.values[1] = B
        m.values[12] = bisagra - A * bisagra; m.values[13] = -B * bisagra
        val texto = (1f - a / 0.1f).coerceIn(0f, 1f)
        withTransform({ transform(m) }) {
            if (A >= 0f) {
                tapa(e, s, l, medidor, f, texto)
                drawPath(f.cara, l.sombra(0.35f * si))
            } else {
                // El forro: la seda vuelta por los bordes y el papel pegado.
                drawPath(f.cara, l.aLoAncho(s.bx, s.bx + s.anchoLibro, s.cabeza, col = mezcla(T.CARMESI, T.HOLLIN, 0.15f)))
                val forro = f.filete
                drawPath(forro, papel(l, s.bl))
                drawPath(forro, l.sombra(0.12f + 0.25f * (1f + A)))
            }
        }
        // El canto libre de la tapa: el grueso de la tabla, que se ve más cuanto más de canto está.
        val p1 = Offset(bisagra + A * (s.tr.x - bisagra), s.tr.y + B * (s.tr.x - bisagra))
        val p2 = Offset(bisagra + A * (s.br.x - bisagra), s.br.y + B * (s.br.x - bisagra))
        drawLine(l.t(mezcla(T.CARMESI, T.HOLLIN, 0.25f), p1), p1, p2, (TABLA * (0.4f + 0.6f * si)) * U)
        drawLine(if (l.oscuro) l.filo(0.6f, p1) else LUZ_MUEBLE.copy(alpha = 0.4f * si), p1, p2, 0.5f * U)
    }
}
