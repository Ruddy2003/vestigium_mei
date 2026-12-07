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
import io.github.ruddy2003.vestigium.ui.biblioteca.TintaLibretaEdo as T
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.LUZ_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas
import io.github.ruddy2003.vestigium.ui.muebles.sombraContacto
import kotlin.math.cos
import kotlin.math.sin

/**
 * El rincón de la libreta de Japón Edo: la pared de barro enlucido del Ideario (con su paja, una grieta y un remiendo de barro
 * más nuevo), la mancha de luz del shōji de la izquierda, el nageshi de cedro ahumado con su tapaclavos, el pilar con el andon de
 * colgar, el sugegasa colgado, el koshibari del pie del muro, el tatami con su borde índigo, el fajo de hojas por coser, la caja
 * de escribir abierta y, delante, el cojín.
 */
internal object RinconLibretaEdo {

    fun DrawScope.pared(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        muro(s, l)
        koshibari(s, l)
        shoji(s, l)
        textura(s, l)
        nageshi(s, l)
        pilar(s, l)
        if (s.radioSombrero >= 15f * s.U) sombrero(s, l)
        andon(s, l)
    }

    // ---------------------------------------------------------------- la pared

    private fun DrawScope.muro(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val U = s.U; val w = s.w
        val pared = Rect(0f, 0f, w, s.suelo)
        drawRect(l.aLoAncho(0f, w, 100f * U, col = T.KABE), pared.topLeft, pared.size)
        if (l.oscuro) drawRect(l.charco(T.KABE, 185f * U), pared.topLeft, pared.size)
        else drawRect(Brush.radialGradient(listOf(LUZ_MUEBLE.copy(alpha = 0.24f), LUZ_MUEBLE.copy(alpha = 0f)), center = Offset(-20f * U, 120f * U), radius = w * 0.8f),
            pared.topLeft, pared.size)
        // Arriba, bajo el techo, la pared recibe menos luz; el paño más allá del pilar mira hacia otro lado.
        drawRect(Brush.verticalGradient(listOf(l.sombra(if (l.oscuro) 0.32f else 0.2f), l.sombra(0f)), 0f, 52f * U), Offset.Zero, Size(w, 52f * U))
        drawRect(l.sombra(if (l.oscuro) 0.18f else 0.1f), Offset(s.pilarDer, 0f), Size(w - s.pilarDer, s.suelo))
        // El muro se oscurece al bajar hacia el tatami.
        drawRect(Brush.verticalGradient(listOf(l.sombra(0f), l.sombra(if (l.oscuro) 0.16f else 0.1f)), 110f * U, s.koshi), Offset(0f, 110f * U), Size(w, s.koshi - 110f * U))
    }

    /** Las pinceladas del barro, unas hondas y otras claras, la paja del amasado, una grieta y el remiendo. */
    private fun DrawScope.textura(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val U = s.U; val w = s.w
        val pared = Rect(0f, s.nageshi1, w, s.koshi)
        pinceladas(pared, l.t(T.KABE_OSC, Offset(w * 0.5f, 100f * U)), 7101, 30, U, if (l.oscuro) 0.05f else 0.06f)
        pinceladas(pared, l.t(mezcla(T.KABE, LUZ_MUEBLE, 0.5f), Offset(w * 0.3f, 80f * U)), 7102, 16, U, if (l.oscuro) 0.04f else 0.09f)
        for (k in 0 until 80) {
            val p = Offset(w * azar(7103, k), s.nageshi1 + (s.koshi - s.nageshi1) * azar(7104, k))
            if (p.x > s.pilarIzq - 1f * U && p.x < s.pilarDer + 1f * U) continue
            val a = azar(7105, k) * 3.14f
            val largo = (2f + 3.6f * azar(7106, k)) * U
            val q = Offset(p.x + largo * cos(a), p.y + largo * sin(a))
            if (k % 4 == 0) drawLine(l.sombra(0.22f), p, q, 0.6f * U, StrokeCap.Round)
            else drawLine(l.t(T.PAJA, p).copy(alpha = 0.75f), p, q, 0.55f * U, StrokeCap.Round)
        }
        grieta(Offset(w * 0.07f, s.nageshi1 + 1f * U), s, l)
        val x0 = s.derLibro + 14f * U
        val x1 = minOf(x0 + 32f * U, s.andon.left - 6f * U)
        if (x1 - x0 > 14f * U) remiendo(Rect(x0, 118f * U, x1, 141f * U), s, l)
    }

    private fun DrawScope.grieta(p0: Offset, s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val U = s.U
        val g = Path().apply {
            moveTo(p0.x, p0.y)
            var q = p0
            for (j in 0 until 8) {
                q += Offset((0.8f + 1.8f * azar(7110, j)) * U * (if (j % 3 == 1) -1f else 0.6f), (1.7f + 2.2f * azar(7111, j)) * U)
                lineTo(q.x, q.y)
                if (j == 4) { val r = q; moveTo(r.x, r.y); lineTo(r.x + 3.4f * U, r.y + 2.6f * U); moveTo(r.x, r.y) }
            }
        }
        drawPath(g, l.sombra(0.26f), style = Stroke(0.55f * U))
        translate(0.6f * U, 0.6f * U) { drawPath(g, if (l.oscuro) l.helado(0.3f, p0) else LUZ_MUEBLE.copy(alpha = 0.35f), style = Stroke(0.4f * U)) }
    }

    /** Un remiendo de barro más nuevo: más liso, de otro tono, con el canto un poco levantado. */
    private fun DrawScope.remiendo(r: Rect, s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val U = s.U
        val q = List(14) { k ->
            val a = 6.283f * k / 14
            val rr = 0.5f * (0.8f + 0.3f * azar(7120, k))
            Offset(r.center.x + r.width * rr * cos(a), r.center.y + r.height * rr * sin(a))
        }
        val p = Path().apply { moveTo(q[0].x, q[0].y); q.drop(1).forEach { lineTo(it.x, it.y) }; close() }
        translate(0.7f * U, 0.8f * U) { drawPath(p, l.sombra(0.2f)) }
        drawPath(p, l.aLoAncho(r.left, r.right, r.center.y, col = T.REMIENDO))
        clipPath(p) { pinceladas(r, l.t(T.KABE_OSC, r.center), 7121, 6, U, 0.1f) }
        drawPath(p, if (l.oscuro) l.filo(0.2f, r.center) else LUZ_MUEBLE.copy(alpha = 0.18f), style = Stroke(0.4f * U))
    }

    // ---------------------------------------------------------------- la luz del shōji

    /**
     * La luz del shōji de la izquierda, que no se ve: en la pared y en el koshibari, una superficie alumbrada (de día, el sol; de
     * noche, la luna), con la sombra de los listones (kumiko) y una penumbra blanda. Es la pared misma alumbrada, no un velo.
     */
    private fun DrawScope.shoji(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val U = s.U
        val x0 = -6f * U; val x1 = minOf(72f * U, s.bx - 4f * U)
        if (x1 - x0 < 30f * U) return
        val pend = 0.24f
        val top0 = 56f * U; val top1 = top0 + (x1 - x0) * pend
        val mancha = poliLibretaEdo(x0, top0, x1, top1, x1, s.suelo, x0, s.suelo)
        val pen = poliLibretaEdo(x0 - 3f * U, top0 - 3f * U, x1 + 3f * U, top1 - 2f * U, x1 + 3f * U, s.suelo, x0 - 3f * U, s.suelo)
        // De noche la luna es discreta (manda el andon): la mancha queda a medio paso entre la pared hundida y la pared con luna.
        val pp = Offset(x0 + 30f * U, 100f * U); val pq = Offset(x0 + 30f * U, 160f * U)
        val luzPared = if (l.oscuro) mezcla(l.t(T.KABE, pp), l.alumbrado(T.KABE, pp), 0.42f) else l.alumbrado(T.KABE, pp)
        val luzPapel = if (l.oscuro) mezcla(l.t(T.KAMI, pq), l.alumbrado(T.KAMI, pq), 0.42f) else l.alumbrado(T.KAMI, pq)
        clipRect(0f, 0f, s.w, s.koshi) {
            drawPath(pen, luzPared.copy(alpha = 0.4f))
            drawPath(mancha, Brush.verticalGradient(listOf(luzPared, mezcla(luzPared, l.t(T.KABE, Offset(30f * U, 140f * U)), 0.3f)), top0, s.koshi))
        }
        clipRect(0f, s.koshi, s.w, s.suelo) {
            drawPath(pen, luzPapel.copy(alpha = 0.4f))
            drawPath(mancha, luzPapel)
        }
        // La sombra de los listones: verticales cada 14 dp y, paralelos al borde de arriba, cada 21.
        val listones = Path().apply {
            var x = x0 + 12f * U
            while (x < x1 - 4f * U) { moveTo(x, top0 + (x - x0) * pend); lineTo(x, s.suelo); x += 14f * U }
            var d = 21f * U
            while (top0 + d < s.suelo) { moveTo(x0, top0 + d); lineTo(x1, top1 + d); d += 21f * U }
        }
        clipPath(mancha) {
            clipRect(0f, 0f, s.w, s.koshi) {
                val c = l.t(T.KABE, Offset(30f * U, 100f * U))
                drawPath(listones, c.copy(alpha = 0.45f), style = Stroke(2.8f * U))
                drawPath(listones, c, style = Stroke(1.3f * U))
            }
            clipRect(0f, s.koshi, s.w, s.suelo) {
                val c = l.t(T.KAMI, Offset(30f * U, 160f * U))
                drawPath(listones, c.copy(alpha = 0.45f), style = Stroke(2.8f * U))
                drawPath(listones, c, style = Stroke(1.3f * U))
            }
        }
    }

    // ---------------------------------------------------------------- el koshibari

    /** El koshibari: hojas de papel viejo pegadas al pie del muro, en una fila, con sus juntas montadas y el borde de arriba deshilachado. */
    private fun DrawScope.koshibari(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val U = s.U; val w = s.w
        val y0 = s.koshi; val y1 = s.suelo
        val borde = Path().apply {
            moveTo(0f, y0 + 0.6f * U)
            var x = 0f; var k = 0
            while (x < w) { x += 3f * U; lineTo(x, y0 + (azar(7130, k) - 0.3f) * 1.2f * U); k++ }
            lineTo(w, y1); lineTo(0f, y1); close()
        }
        drawPath(borde, l.aLoAncho(0f, w, (y0 + y1) / 2, col = T.KAMI))
        if (l.oscuro) clipPath(borde) { drawRect(l.charco(T.KAMI, 185f * U), Offset(0f, y0 - 2f * U), Size(w, y1 - y0 + 2f * U)) }
        clipPath(borde) {
            // Cada hoja, de un tono un poco distinto, con el canto montado sobre la de al lado.
            var x = -5f * U; var k = 0
            while (x < w) {
                val ancho = (21f + 5f * azar(7131, k)) * U
                val p = Offset(x + ancho / 2, (y0 + y1) / 2)
                if (k % 2 == 1) drawRect(l.t(T.KABE_OSC, p).copy(alpha = 0.1f), Offset(x, y0 - 2f * U), Size(ancho, y1 - y0 + 2f * U))
                drawLine(l.sombra(0.22f), Offset(x + 0.6f * U, y0), Offset(x + 0.6f * U, y1), 0.7f * U)
                drawLine(if (l.oscuro) l.filo(0.35f, p) else LUZ_MUEBLE.copy(alpha = 0.55f), Offset(x, y0), Offset(x, y1), 0.5f * U)
                x += ancho; k++
            }
            pinceladas(Rect(0f, y0, w, y1), l.t(T.KABE_OSC, Offset(w / 2, y1)), 7132, 14, U, 0.08f)
        }
        drawPath(borde, l.sombra(0.18f), style = Stroke(0.5f * U))
    }

    // ---------------------------------------------------------------- el nageshi y el pilar

    /** El nageshi: la viga de cedro ahumado que cruza arriba, delante del pilar, con su sombra blanda en la pared y su tapaclavos. */
    private fun DrawScope.nageshi(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val U = s.U; val w = s.w
        val y0 = s.nageshi0; val y1 = s.nageshi1; val cy = (y0 + y1) / 2
        drawRect(Brush.verticalGradient(listOf(l.sombra(if (l.oscuro) 0.42f else 0.3f), l.sombra(0f)), y1, y1 + 7f * U), Offset(0f, y1), Size(w, 7f * U))
        drawRect(l.aLoAncho(0f, w, cy, col = T.SUGI), Offset(0f, y0), Size(w, y1 - y0))
        // La cara biselada de arriba (mira a la luz) y la de abajo (en sombra).
        drawRect(l.aLoAncho(0f, w, y0, col = T.SUGI_LUZ), Offset(0f, y0), Size(w, 2.4f * U))
        drawRect(l.sombra(0.3f), Offset(0f, y1 - 2f * U), Size(w, 2f * U))
        clipRect(0f, y0 + 2.4f * U, w, y1 - 2f * U) {
            val veta = l.t(mezcla(T.SUGI, T.SUMI, 0.4f), Offset(w / 2, cy)).copy(alpha = 0.45f)
            for (k in 0 until 5) {
                val y = y0 + (3.5f + 1.7f * k) * U
                drawLine(veta, Offset(0f, y), Offset(w, y + (azar(7140, k) - 0.5f) * 2f * U), 0.45f * U)
            }
        }
        drawLine(if (l.oscuro) l.filo(0.5f, Offset(s.pilarIzq, y0)) else LUZ_MUEBLE.copy(alpha = 0.45f), Offset(0f, y0 + 0.3f * U), Offset(w, y0 + 0.3f * U), 0.6f * U)
        // El tapaclavos de bronce donde la viga cruza el pilar: un óvalo liso con su anillo.
        val c = Offset((s.pilarIzq + s.pilarDer) / 2, cy)
        drawOval(l.sombra(0.35f), Offset(c.x - 3.6f * U, c.y - 1.8f * U), Size(8f * U, 4.6f * U))
        drawOval(l.t(T.BRONCE, c), Offset(c.x - 4f * U, c.y - 2.3f * U), Size(8f * U, 4.6f * U))
        drawOval(l.t(mezcla(T.BRONCE, T.SUMI, 0.4f), c), Offset(c.x - 1.6f * U, c.y - 1f * U), Size(3.2f * U, 2f * U), style = Stroke(0.5f * U))
        drawArc(if (l.oscuro) l.filo(0.8f, c) else LUZ_MUEBLE.copy(alpha = 0.6f), 190f, 80f, false, Offset(c.x - 3.4f * U, c.y - 1.9f * U), Size(6.8f * U, 3.8f * U), style = Stroke(0.5f * U))
    }

    /** El pilar de cedro ahumado de la derecha, con sus cantos achaflanados; detrás del nageshi y del andon. */
    private fun DrawScope.pilar(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val U = s.U
        val x0 = s.pilarIzq; val x1 = s.pilarDer; val cx = (x0 + x1) / 2
        val y1 = s.suelo + 3f * U
        // Su sombra en la pared: de día a la derecha; de noche, el andon la echa a los lados (casi no se ve).
        if (!l.oscuro) drawRect(Brush.horizontalGradient(listOf(l.sombra(0.3f), l.sombra(0f)), x1, x1 + 6f * U), Offset(x1, 0f), Size(6f * U, y1))
        drawRect(l.aLoAlto(0f, y1, cx, col = T.SUGI), Offset(x0, 0f), Size(x1 - x0, y1))
        clipRect(x0, 0f, x1, y1) {
            val veta = l.t(mezcla(T.SUGI, T.SUMI, 0.45f), Offset(cx, 120f * U)).copy(alpha = 0.5f)
            for (k in 0 until 4) {
                val x = x0 + (2.5f + 3f * k + azar(7150, k)) * U
                drawLine(veta, Offset(x, 0f), Offset(x + (azar(7151, k) - 0.5f) * 1.4f * U, y1), 0.45f * U)
            }
        }
        // El chaflán de la izquierda (mira a la luz del shōji, o a la luna) y el de la derecha.
        drawRect(if (l.oscuro) l.helado(0.4f, Offset(x0, 60f * U)) else LUZ_MUEBLE.copy(alpha = 0.3f), Offset(x0, 0f), Size(1.2f * U, y1))
        drawRect(l.sombra(0.35f), Offset(x1 - 1.4f * U, 0f), Size(1.4f * U, y1))
        if (l.oscuro) drawRect(Brush.verticalGradient(listOf(l.filo(0f, s.luzAndon), l.filo(0.4f, s.luzAndon), l.filo(0f, s.luzAndon)), s.andon.top - 34f * U, s.andon.bottom + 50f * U),
            Offset(x0, s.andon.top - 34f * U), Size(x1 - x0, s.andon.height + 84f * U))
    }

    // ---------------------------------------------------------------- el sugegasa

    /** El sugegasa de junco colgado de un clavo, visto de frente e inclinado: los radios, los anillos, el remate y el cordón. */
    private fun DrawScope.sombrero(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val U = s.U; val c = s.sombrero; val R = s.radioSombrero
        val rx = R; val ry = R * 0.9f
        val caja = Rect(c.x - rx, c.y - ry, c.x + rx, c.y + ry)
        // El cordón de la barbilla, que cuelga en lazo por debajo.
        val cordon = Path().apply {
            moveTo(c.x - rx * 0.35f, c.y + ry * 0.5f)
            cubicTo(c.x - rx * 0.4f, c.y + ry + 16f * U, c.x + rx * 0.25f, c.y + ry + 18f * U, c.x + rx * 0.3f, c.y + ry * 0.55f)
        }
        val corre = if (l.oscuro) Offset(-5f * U, 4f * U) else Offset(7f * U, 5f * U)
        translate(corre.x, corre.y) {
            drawOval(l.sombra(if (l.oscuro) 0.16f else 0.12f), caja.inflate(2f * U).topLeft, caja.inflate(2f * U).size)
            drawOval(l.sombra(if (l.oscuro) 0.22f else 0.18f), caja.topLeft, caja.size)
            drawPath(cordon, l.sombra(0.2f), style = Stroke(0.9f * U))
        }
        drawPath(cordon, l.t(T.HILO, Offset(c.x, c.y + ry)), style = Stroke(0.9f * U, cap = StrokeCap.Round))
        drawOval(l.aLoAncho(caja.left, caja.right, c.y, 0.1f, T.SUGE), caja.topLeft, caja.size)
        clipPath(Path().apply { addOval(caja) }) {
            // El cono: la mitad que mira a la luz, más clara; la otra, en sombra (de noche, al revés: el andon está a la derecha).
            if (l.oscuro) {
                drawRect(Brush.horizontalGradient(listOf(l.helado(0.25f, caja.centerLeft), Color.Transparent, l.filo(0.35f, caja.centerRight)), caja.left, caja.right), caja.topLeft, caja.size)
            } else {
                drawRect(Brush.horizontalGradient(listOf(LUZ_MUEBLE.copy(alpha = 0.3f), Color.Transparent, l.sombra(0.22f)), caja.left, caja.right), caja.topLeft, caja.size)
            }
            val radio = l.t(mezcla(T.SUGE, T.SUGI, 0.45f), c).copy(alpha = 0.5f)
            val radios = Path().apply {
                for (k in 0 until 36) {
                    val a = 6.283f * k / 36
                    moveTo(c.x, c.y); lineTo(c.x + rx * 1.05f * cos(a), c.y + ry * 1.05f * sin(a))
                }
            }
            drawPath(radios, radio, style = Stroke(0.4f * U))
            for (k in 1..3) {
                val f = 0.26f * k
                drawOval(radio, Offset(c.x - rx * f, c.y - ry * f), Size(2 * rx * f, 2 * ry * f), style = Stroke(0.6f * U))
            }
        }
        drawOval(l.t(mezcla(T.SUGE, T.SUGI, 0.55f), c), caja.topLeft, caja.size, style = Stroke(1.2f * U))
        drawArc(if (l.oscuro) l.helado(0.5f, caja.centerLeft) else LUZ_MUEBLE.copy(alpha = 0.6f), 150f, 90f, false, caja.topLeft, caja.size, style = Stroke(0.7f * U))
        if (l.oscuro) drawArc(l.filo(0.7f, caja.centerRight), 300f, 110f, false, caja.topLeft, caja.size, style = Stroke(0.8f * U))
        // El remate del vértice.
        drawCircle(l.t(mezcla(T.SUGE, T.SUGI, 0.6f), c), 2.4f * U, c)
        drawCircle(if (l.oscuro) l.filo(0.6f, c) else LUZ_MUEBLE.copy(alpha = 0.5f), 1f * U, c - Offset(0.8f * U, 0.8f * U))
    }

    // ---------------------------------------------------------------- el andon

    /**
     * El andon de colgar, en el pilar: el bastidor de cedro, el papel con su travesaño, el gancho y el platillo de aceite. De día,
     * apagado: el papel con su tizne, y adentro la sombra del platillo. De noche, encendido: el papel es lo más claro del cuadro.
     */
    private fun DrawScope.andon(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val U = s.U; val r = s.andon; val c = r.center
        // El gancho de hierro y el clavo.
        val clavo = Offset(c.x, r.top - 10f * U)
        drawLine(l.t(T.HIERRO, clavo), clavo, Offset(c.x - 4f * U, r.top), 0.7f * U)
        drawLine(l.t(T.HIERRO, clavo), clavo, Offset(c.x + 4f * U, r.top), 0.7f * U)
        drawCircle(l.t(T.HIERRO, clavo), 1.2f * U, clavo)
        if (!l.oscuro) translate(5f * U, 3f * U) { drawRect(l.sombra(0.28f), r.topLeft, r.size) }
        else drawCircle(Brush.radialGradient(listOf(T.LLAMA.copy(alpha = 0.32f), T.LLAMA.copy(alpha = 0f)), center = c, radius = 46f * U), 46f * U, c)
        val papel = Rect(r.left + 2f * U, r.top + 3f * U, r.right - 2f * U, r.bottom - 4f * U)
        if (l.oscuro) {
            val llama = Offset(c.x, papel.bottom - 9f * U)
            drawRect(Brush.radialGradient(listOf(Color(0xFFFFF4D8), T.LLAMA, mezcla(T.LLAMA, Color(0xFFE9683A), 0.35f)), center = llama, radius = papel.height * 0.95f), papel.topLeft, papel.size)
        } else {
            drawRect(Brush.verticalGradient(listOf(l.t(mezcla(T.WASHI, T.KABE_OSC, 0.35f), papel.topCenter), l.t(T.WASHI, papel.center), l.t(T.WASHI, papel.bottomCenter)), papel.top, papel.bottom),
                papel.topLeft, papel.size)
            // Adentro, a contraluz, el platillo y su soporte.
            val sombra = l.sombra(0.16f)
            drawRect(sombra, Offset(c.x - 0.6f * U, papel.bottom - 12f * U), Size(1.2f * U, 12f * U))
            drawOval(sombra, Offset(c.x - 6f * U, papel.bottom - 13.5f * U), Size(12f * U, 3f * U))
            drawRect(Brush.horizontalGradient(listOf(LUZ_MUEBLE.copy(alpha = 0.25f), l.sombra(0.12f)), papel.left, papel.right), papel.topLeft, papel.size)
        }
        // El travesaño y los listones del bastidor.
        val madera = l.t(T.SUGI, c)
        drawRect(madera, Offset(papel.left, papel.top + papel.height * 0.52f), Size(papel.width, 1.2f * U))
        drawRect(madera, Offset(r.left, r.top), Size(2.2f * U, r.height))
        drawRect(madera, Offset(r.right - 2.2f * U, r.top), Size(2.2f * U, r.height))
        drawRect(l.t(T.SUGI_LUZ, r.topCenter), Offset(r.left - 1f * U, r.top - 0.5f * U), Size(r.width + 2f * U, 3.5f * U))
        drawRect(l.t(T.SUGI_LUZ, r.bottomCenter), Offset(r.left - 0.6f * U, r.bottom - 4f * U), Size(r.width + 1.2f * U, 4f * U))
        drawRect(l.sombra(0.3f), Offset(r.left - 0.6f * U, r.bottom - 1.2f * U), Size(r.width + 1.2f * U, 1.2f * U))
        if (l.oscuro) {
            drawLine(T.LLAMA.copy(alpha = 0.7f), Offset(r.left - 1f * U, r.top - 0.4f * U), Offset(r.right + 1f * U, r.top - 0.4f * U), 0.6f * U)
            drawLine(T.LLAMA.copy(alpha = 0.55f), Offset(r.left + 2.2f * U, r.top), Offset(r.left + 2.2f * U, r.bottom - 4f * U), 0.5f * U)
            drawLine(T.LLAMA.copy(alpha = 0.55f), Offset(r.right - 2.2f * U, r.top), Offset(r.right - 2.2f * U, r.bottom - 4f * U), 0.5f * U)
        } else {
            drawLine(LUZ_MUEBLE.copy(alpha = 0.5f), Offset(r.left, r.top), Offset(r.left, r.bottom), 0.5f * U)
        }
    }

    // ---------------------------------------------------------------- el tatami

    /** El tatami: el listón de madera junto a la pared, la paja con su tejido y el borde índigo. */
    fun DrawScope.tatami(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val U = s.U; val w = s.w; val h = s.h
        val y0 = s.suelo + 3f * U
        drawRect(l.aLoAncho(0f, w, s.suelo, col = T.SUGI_LUZ), Offset(0f, s.suelo), Size(w, 3f * U))
        drawLine(if (l.oscuro) l.filo(0.4f, Offset(w * 0.8f, s.suelo)) else LUZ_MUEBLE.copy(alpha = 0.4f), Offset(0f, s.suelo + 0.3f * U), Offset(w, s.suelo + 0.3f * U), 0.5f * U)
        drawRect(l.aLoAncho(0f, w, 214f * U, col = T.TATAMI), Offset(0f, y0), Size(w, h - y0))
        if (l.oscuro) drawRect(l.charco(T.TATAMI, 200f * U, 1.1f), Offset(0f, y0), Size(w, h - y0))
        else drawRect(Brush.radialGradient(listOf(LUZ_MUEBLE.copy(alpha = 0.22f), LUZ_MUEBLE.copy(alpha = 0f)), center = Offset(-10f * U, 200f * U), radius = w * 0.7f), Offset(0f, y0), Size(w, h - y0))
        // Junto a la pared, la sombra del rincón.
        drawRect(Brush.verticalGradient(listOf(l.sombra(if (l.oscuro) 0.3f else 0.22f), l.sombra(0f)), y0, y0 + 9f * U), Offset(0f, y0), Size(w, 9f * U))
        // El tejido de la paja: renglones que se abren al acercarse.
        val heri0 = 238f * U
        val tejido = Path()
        var y = y0 + 1.2f * U; var paso = 1.5f * U
        while (y < h) {
            if (y < heri0 - 0.5f * U || y > heri0 + 5f * U) { tejido.moveTo(0f, y); tejido.lineTo(w, y) }
            y += paso; paso *= 1.035f
        }
        drawPath(tejido, l.t(T.TATAMI_OSC, Offset(w * 0.4f, 215f * U)).copy(alpha = 0.45f), style = Stroke(0.45f * U))
        // El borde (heri) de algodón índigo, con su filo y su sombra.
        drawRect(l.aLoAncho(0f, w, heri0, col = T.HERI), Offset(0f, heri0), Size(w, 5f * U))
        drawLine(if (l.oscuro) l.helado(0.3f, Offset(0f, heri0)) else LUZ_MUEBLE.copy(alpha = 0.22f), Offset(0f, heri0 + 0.4f * U), Offset(w, heri0 + 0.4f * U), 0.5f * U)
        drawRect(l.sombra(0.25f), Offset(0f, heri0 + 5f * U), Size(w, 1f * U))
    }

    // ---------------------------------------------------------------- el fajo de hojas por coser

    /** Las hojas dobladas que esperan su turno, en un fajo en la mesa, con su pisapapeles de hierro encima. */
    fun DrawScope.fajo(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val U = s.U; val r = s.fajo
        if (r.width < 18f * U) return
        val hondo = 12f
        val alto = r.height
        sombraContacto(Offset(r.center.x + 3f * U, r.bottom), r.width * 1.1f, 4f * U, if (l.oscuro) 0.3f else 0.26f)
        if (!l.oscuro) drawPath(poliLibretaEdo(r.right, r.bottom, r.right + 10f * U, r.bottom - 1f * U, r.right + 8f * U - 0.55f * hondo * U, r.bottom - 0.5f * hondo * U,
            r.right + 0.55f * hondo * U, r.bottom - 0.5f * hondo * U - alto), l.sombra(0.16f))
        // Las hojas, de abajo arriba, cada una un poco corrida.
        val n = 7
        for (i in 0 until n) {
            val dx = (azar(7160, i) - 0.5f) * 2.4f * U
            val yb = r.bottom - alto * i / n
            val yt = yb - alto / n
            val a = Offset(r.left + dx, yb); val b = Offset(r.right + dx, yb)
            val tope = poliLibretaEdo(a.x, yt, b.x, yt, s.atras(Offset(b.x, yt), hondo).x, s.atras(Offset(b.x, yt), hondo).y,
                s.atras(Offset(a.x, yt), hondo).x, s.atras(Offset(a.x, yt), hondo).y)
            drawRect(l.aLoAncho(a.x, b.x, yb, col = mezcla(T.WASHI, T.KAMI, 0.3f + 0.1f * (i % 2))), Offset(a.x, yt), Size(b.x - a.x, yb - yt))
            drawPath(poliLibretaEdo(b.x, yt, s.atras(Offset(b.x, yt), hondo).x, s.atras(Offset(b.x, yt), hondo).y,
                s.atras(Offset(b.x, yb), hondo).x, s.atras(Offset(b.x, yb), hondo).y, b.x, yb), l.t(T.KAMI, b, 0.5f))
            if (i == n - 1) drawPath(tope, l.alumbrado(T.WASHI, a))
            drawLine(l.sombra(0.22f), Offset(a.x, yb), Offset(b.x, yb), 0.4f * U)
            drawLine(if (l.oscuro) l.helado(0.5f, a) else LUZ_MUEBLE.copy(alpha = 0.6f), Offset(a.x, yt), Offset(a.x, yb), 0.5f * U)
        }
        // El pisapapeles: una barra de hierro con su remate.
        val yt = r.bottom - alto
        val p0 = s.atras(Offset(r.left + 4f * U, yt), 5f); val p1 = s.atras(Offset(r.right - 4f * U, yt), 5f)
        drawLine(l.sombra(0.35f), p0 + Offset(1f * U, 1.4f * U), p1 + Offset(1f * U, 1.4f * U), 3f * U)
        drawLine(l.t(T.HIERRO, p0), p0 - Offset(0f, 1f * U), p1 - Offset(0f, 1f * U), 3.2f * U, StrokeCap.Round)
        drawLine(if (l.oscuro) l.helado(0.6f, p0) else LUZ_MUEBLE.copy(alpha = 0.35f), p0 - Offset(0f, 2.2f * U), p1 - Offset(0f, 2.2f * U), 0.6f * U)
    }

    // ---------------------------------------------------------------- la caja de escribir

    /**
     * La caja de escribir (suzuribako) de laca negra, abierta en la mesa y puesta sobre su tapa (asoma por debajo, con su filete de
     * oro): adentro la piedra de tinta con su pocito, la barra de sumi, el pincel y el gotero de bronce.
     */
    fun DrawScope.caja(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val U = s.U; val r = s.caja
        if (r.width < 30f * U) return
        val ancho = minOf(40f * U, r.width)
        val hondo = 22f; val alto = 5.5f * U
        // La tapa, debajo: un poco más grande, de canto fino.
        val ta = Offset(r.left - 2f * U, r.bottom); val tb = Offset(r.left + ancho + 2f * U, r.bottom)
        val tc = s.atras(tb, hondo + 3f); val td = s.atras(ta, hondo + 3f)
        val corre = if (l.oscuro) -8f * U else 11f * U
        drawPath(poliLibretaEdo(ta.x, ta.y, tb.x, tb.y, tb.x + corre + 4f * U, tb.y - 1f * U, tc.x + corre, tc.y + 2f * U, td.x, td.y), l.sombra(if (l.oscuro) 0.34f else 0.28f))
        sombraContacto(Offset((ta.x + tb.x) / 2, ta.y), ancho * 1.2f, 2.6f * U, 0.3f)
        drawRect(l.aLoAncho(ta.x, tb.x, ta.y, 0.15f, T.URUSHI), Offset(ta.x, ta.y - 2f * U), Size(tb.x - ta.x, 2f * U))
        drawPath(poliLibretaEdo(tb.x, tb.y - 2f * U, tc.x, tc.y - 2f * U, tc.x, tc.y, tb.x, tb.y), l.t(T.URUSHI, tb, 0.6f))
        drawLine(l.t(T.ORO, ta).copy(alpha = 0.7f), Offset(ta.x, ta.y - 1.9f * U), Offset(tb.x, tb.y - 1.9f * U), 0.5f * U)
        drawPath(poliLibretaEdo(ta.x, ta.y - 2f * U, tb.x, tb.y - 2f * U, tc.x, tc.y - 2f * U, td.x, td.y - 2f * U), l.t(mezcla(T.URUSHI, T.KEYAKI_OSC, 0.15f), ta))
        // La caja, encima.
        val a = Offset(r.left, r.bottom - 2.6f * U); val b = Offset(r.left + ancho, r.bottom - 2.6f * U)
        val at = Offset(a.x, a.y - alto); val bt = Offset(b.x, b.y - alto)
        val ct = s.atras(bt, hondo); val dt = s.atras(at, hondo)
        drawRect(l.aLoAncho(a.x, b.x, a.y, 0.15f, T.URUSHI), Offset(at.x, at.y), Size(ancho, alto))
        drawRect(Brush.horizontalGradient(listOf(Color.Transparent, if (l.oscuro) l.filo(0.3f, b) else LUZ_MUEBLE.copy(alpha = 0.18f), Color.Transparent), a.x, b.x),
            Offset(at.x, at.y), Size(ancho, alto))
        drawPath(poliLibretaEdo(bt.x, bt.y, ct.x, ct.y, ct.x, ct.y + alto, b.x, b.y), l.t(T.URUSHI, b, 0.6f))
        // La boca: el canto de laca y el fondo, con las cosas.
        drawPath(poliLibretaEdo(at.x, at.y, bt.x, bt.y, ct.x, ct.y, dt.x, dt.y), l.t(mezcla(T.URUSHI, T.KEYAKI_OSC, 0.2f), at))
        val f0 = s.atras(at + Offset(1.6f * U, 0f), 1.6f); val f1 = s.atras(bt - Offset(1.6f * U, 0f), 1.6f)
        val f2 = s.atras(f1, hondo - 3.2f); val f3 = s.atras(f0, hondo - 3.2f)
        val fondo = poliLibretaEdo(f0.x, f0.y, f1.x, f1.y, f2.x, f2.y, f3.x, f3.y)
        drawPath(fondo, l.t(mezcla(T.URUSHI, T.SHU, 0.18f), f0))
        clipPath(fondo) {
            drawRect(Brush.verticalGradient(listOf(l.sombra(0.5f), l.sombra(0f)), f3.y, f3.y + 5f * U), Offset(f0.x - 5f * U, f3.y), Size(ancho + 20f * U, 5f * U))
            cosasDeEscribir(s, l, f0, f1, hondo - 3.2f)
        }
        // Los filos: el canto de arriba y la arista de delante.
        drawLine(if (l.oscuro) l.filo(0.6f, bt) else LUZ_MUEBLE.copy(alpha = 0.5f), at, bt, 0.6f * U)
        drawLine(if (l.oscuro) l.filo(0.75f, ct) else l.sombra(0.2f), bt, ct, 0.6f * U)
        drawLine(if (l.oscuro) l.helado(0.4f, at) else LUZ_MUEBLE.copy(alpha = 0.45f), at, a, 0.5f * U)
        drawLine(l.t(T.ORO, at).copy(alpha = 0.55f), Offset(at.x, at.y + 1.4f * U), Offset(bt.x, bt.y + 1.4f * U), 0.4f * U)
    }

    /** Lo que hay en la caja: la piedra de tinta con su pocito, la barra de sumi, el pincel y el gotero. */
    private fun DrawScope.cosasDeEscribir(s: SitioLibretaEdo, l: LuzLibretaEdo, f0: Offset, f1: Offset, hondo: Float) {
        val U = s.U
        val largo = f1.x - f0.x
        // La piedra, a la izquierda, a lo hondo.
        val p0 = s.atras(f0 + Offset(2f * U, 0f), 2f); val p1 = Offset(p0.x + largo * 0.4f, p0.y)
        val p2 = s.atras(p1, hondo - 4f); val p3 = s.atras(p0, hondo - 4f)
        drawPath(poliLibretaEdo(p0.x, p0.y + 1.4f * U, p1.x, p1.y + 1.4f * U, p2.x, p2.y + 1.4f * U, p3.x, p3.y + 1.4f * U), l.sombra(0.4f))
        drawPath(poliLibretaEdo(p0.x, p0.y, p1.x, p1.y, p2.x, p2.y, p3.x, p3.y), l.t(Color(0xFF3A3A40), p0))
        val m0 = s.atras(Offset(p0.x + 2f * U, p0.y), hondo - 10f); val m1 = s.atras(Offset(p1.x - 2f * U, p1.y), hondo - 10f)
        val m2 = s.atras(m1, 4.5f); val m3 = s.atras(m0, 4.5f)
        drawPath(poliLibretaEdo(m0.x, m0.y, m1.x, m1.y, m2.x, m2.y, m3.x, m3.y), l.t(T.SUMI, m0))
        drawLine(if (l.oscuro) l.helado(0.6f, m0) else Color.White.copy(alpha = 0.35f), m0 + Offset(1.5f * U, -0.6f * U), m1 + Offset(-1.5f * U, -0.6f * U), 0.5f * U)
        drawLine(if (l.oscuro) l.helado(0.45f, p0) else LUZ_MUEBLE.copy(alpha = 0.4f), p0, p3, 0.5f * U)
        // La barra de sumi y el pincel, cruzados a la derecha.
        val b0 = s.atras(f0 + Offset(largo * 0.5f, 0f), 6f); val b1 = s.atras(f0 + Offset(largo * 0.62f, 0f), hondo - 4f)
        drawLine(l.sombra(0.4f), b0 + Offset(1f * U, 1f * U), b1 + Offset(1f * U, 1f * U), 2.6f * U)
        drawLine(l.t(T.SUMI, b0), b0, b1, 2.6f * U)
        drawLine(l.t(T.ORO, b0).copy(alpha = 0.5f), b0, b0 + (b1 - b0) * 0.3f, 0.5f * U)
        val q0 = s.atras(f0 + Offset(largo * 0.52f, 0f), hondo - 7f); val q1 = s.atras(f0 + Offset(largo * 0.98f, 0f), 4f)
        drawLine(l.sombra(0.35f), q0 + Offset(0.8f * U, 1f * U), q1 + Offset(0.8f * U, 1f * U), 1.6f * U)
        drawLine(l.t(T.SUGE, q0), q0, q1 - (q1 - q0) * 0.18f, 1.5f * U, StrokeCap.Round)
        drawLine(l.t(T.SUMI, q1), q1 - (q1 - q0) * 0.2f, q1, 1.9f * U, StrokeCap.Round)
        drawLine(if (l.oscuro) l.filo(0.6f, q0) else LUZ_MUEBLE.copy(alpha = 0.5f), q0 - Offset(0f, 0.5f * U), q1 - (q1 - q0) * 0.2f - Offset(0f, 0.5f * U), 0.4f * U)
        // El gotero de bronce, redondo, en la esquina del fondo a la derecha.
        val g = s.atras(f0 + Offset(largo * 0.84f, 0f), hondo - 7f)
        drawOval(l.sombra(0.4f), Offset(g.x - 3f * U, g.y + 0.2f * U), Size(7f * U, 2.4f * U))
        drawCircle(l.t(T.BRONCE, g), 3f * U, g)
        drawCircle(if (l.oscuro) l.filo(0.7f, g) else LUZ_MUEBLE.copy(alpha = 0.55f), 1f * U, g - Offset(1.1f * U, 1.1f * U))
        drawCircle(l.t(T.SUMI, g), 0.7f * U, g - Offset(0f, 2.4f * U))
    }

    // ---------------------------------------------------------------- el cojín

    /** Un cojín visto desde arriba: los cuatro lados hinchados hacia fuera ([hincha], en px) y las esquinas redondeadas y pellizcadas. */
    private fun almohada(p: List<Offset>, hincha: Float): Path = Path().apply {
        fun en(i: Int, f: Float) = p[i % 4] + (p[(i + 1) % 4] - p[i % 4]) * f
        val centro = Offset(p.sumOf { it.x.toDouble() }.toFloat() / 4, p.sumOf { it.y.toDouble() }.toFloat() / 4)
        val ini = en(0, 0.2f)
        moveTo(ini.x, ini.y)
        for (i in 0 until 4) {
            val m = en(i, 0.5f); val fuera = (m - centro).let { it / it.getDistance().coerceAtLeast(1f) } * hincha
            val q = en(i, 0.8f); val esquina = p[(i + 1) % 4]; val sig = en(i + 1, 0.2f)
            quadraticTo(m.x + fuera.x, m.y + fuera.y, q.x, q.y)
            quadraticTo(esquina.x, esquina.y, sig.x, sig.y)
        }
        close()
    }

    /**
     * El zabuton de algodón caqui con cuadros de añil (kōshi), entero en el tatami delante de la mesa: su sombra blanda, su
     * costado redondo, la cara de arriba hinchada con los cuadros (franjas anchas y translúcidas que se cruzan, con un hilo
     * oscuro en medio, y que se curvan con lo hinchado), el abombado (claro hacia la luz y hundido hacia el borde, dibujado
     * en el plano del cojín), el filo de la luz en su borde y las borlas del centro.
     */
    fun DrawScope.zabuton(s: SitioLibretaEdo, l: LuzLibretaEdo) {
        val U = s.U; val r = s.zabuton
        val g = 6f * U
        val hondo = 54f
        val a = Offset(r.left, r.bottom); val b = Offset(r.right, r.bottom)
        val c = s.atras(b, hondo); val d = s.atras(a, hondo)
        val cara = almohada(listOf(a, b, c, d), 6f * U)
        val medio = (a.y + d.y) / 2
        val m = s.atras(Offset((a.x + b.x) / 2, a.y), hondo / 2)
        // Un punto del plano del cojín: u a lo ancho y v a lo hondo, de −1 a 1; lo hinchado lo sube hasta [hincha] en el centro.
        val medioAncho = (b.x - a.x) / 2; val hondoX = 0.275f * hondo * U; val hondoY = 0.25f * hondo * U
        fun plano(u: Float, v: Float, hincha: Float = 0f) =
            Offset(m.x + u * medioAncho + v * hondoX, m.y - v * hondoY - hincha * (1f - u * u).coerceAtLeast(0f) * (1f - v * v).coerceAtLeast(0f))
        // La sombra en el tatami, del lado contrario a la luz: dos capas, la de fuera más corrida y más leve.
        val corre = if (l.oscuro) Offset(-6f * U, 1.5f * U) else Offset(8f * U, 2f * U)
        translate(corre.x * 1.6f, corre.y * 1.6f + g) { drawPath(cara, l.sombra(if (l.oscuro) 0.16f else 0.11f)) }
        translate(corre.x, corre.y + g) { drawPath(cara, l.sombra(if (l.oscuro) 0.26f else 0.2f)) }
        // El costado: la cara más abajo, que se oscurece hacia el tatami, con las franjas de añil que bajan por él.
        val ai = T.AI
        translate(0f, g) {
            drawPath(cara, l.aLoAncho(a.x, c.x, a.y + g, 0.45f, T.KAKI))
            clipPath(cara) {
                drawRect(Brush.verticalGradient(listOf(Color.Transparent, l.sombra(0.3f)), a.y - 4f * U, a.y + 6f * U), Offset(a.x - 10f * U, d.y), Size(c.x - a.x + 20f * U, a.y - d.y + 12f * U))
                for (u in listOf(-0.62f, 0f, 0.62f)) {
                    val p = plano(u, -1f)
                    drawLine(l.t(ai, p, 0.45f).copy(alpha = 0.4f), Offset(p.x, p.y - g), Offset(p.x, p.y + 2f * U), 3.6f * U)
                }
            }
        }
        drawPath(cara, l.aLoAncho(a.x, c.x, medio, col = mezcla(T.KAKI, T.KAKI_CLARO, 0.7f)))
        clipPath(cara) {
            // Los cuadros de añil: tres franjas a lo hondo y dos a lo ancho, translúcidas (donde se cruzan, más oscuras), con un
            // hilo oscuro en medio de cada una; se curvan hacia arriba en el centro, como la tela sobre el algodón.
            val franjas = Path(); val hilos = Path()
            fun curva(p: Path, desde: Offset, medio: Offset, hasta: Offset) {
                p.moveTo(desde.x, desde.y); p.quadraticTo(2 * medio.x - (desde.x + hasta.x) / 2, 2 * medio.y - (desde.y + hasta.y) / 2, hasta.x, hasta.y)
            }
            val sube = 3.2f * U
            for (u in listOf(-0.62f, 0f, 0.62f)) curva(franjas, plano(u, -1.3f), plano(u, 0f, sube), plano(u, 1.3f))
            for (v in listOf(-0.45f, 0.45f)) curva(franjas, plano(-1.3f, v), plano(0f, v, sube), plano(1.3f, v))
            for (u in listOf(-0.62f, 0f, 0.62f)) curva(hilos, plano(u, -1.3f), plano(u, 0f, sube), plano(u, 1.3f))
            for (v in listOf(-0.45f, 0.45f)) curva(hilos, plano(-1.3f, v), plano(0f, v, sube), plano(1.3f, v))
            val tinta = l.aLoAncho(a.x, c.x, medio, col = ai)
            drawPath(franjas, tinta, alpha = 0.4f, style = Stroke(4.2f * U))
            drawPath(hilos, tinta, alpha = 0.6f, style = Stroke(0.6f * U))
            // El abombado, en el plano del cojín: un degradado redondo que va de la luz (hacia el shōji de día, hacia el andon de
            // noche) a la sombra del borde, donde el algodón se dobla hacia el costado.
            val enPlano = Matrix()
            enPlano.values[0] = medioAncho; enPlano.values[4] = hondoX; enPlano.values[5] = -hondoY
            enPlano.values[12] = m.x; enPlano.values[13] = m.y - 1.5f * U
            val luz = if (l.oscuro) l.filo(0.34f, m) else LUZ_MUEBLE.copy(alpha = 0.34f)
            val borde = l.sombra(if (l.oscuro) 0.3f else 0.26f)
            val foco = Offset(if (l.oscuro) 0.22f else -0.22f, 0.12f)
            withTransform({ transform(enPlano) }) {
                drawCircle(Brush.radialGradient(0f to luz, 0.45f to luz.copy(alpha = 0f), 0.62f to borde.copy(alpha = 0f), 1f to borde,
                    center = foco, radius = 1.15f), 1.6f, Offset.Zero)
            }
            if (l.oscuro) {
                val luna = l.helado(0.3f, a)
                drawRect(Brush.horizontalGradient(listOf(luna, luna.copy(alpha = 0f)), a.x, (a.x + b.x) / 2), Offset(a.x - 8f * U, d.y - 8f * U), Size(c.x - a.x + 16f * U, a.y - d.y + 16f * U))
            }
            // La costura del borde, apenas.
            drawPath(cara, l.sombra(0.16f), style = Stroke(1.6f * U))
        }
        // El filo de la luz en el borde de arriba de la cara: de día, a la izquierda (el shōji); de noche, el andon a la derecha
        // y la luna a la izquierda.
        clipRect(a.x - 10f * U, d.y - 10f * U, c.x + 10f * U, medio) {
            if (l.oscuro) {
                val luna = l.helado(0.7f, a); val llama = l.filo(0.95f, c)
                drawPath(cara, Brush.horizontalGradient(listOf(luna, luna.copy(alpha = 0f), llama.copy(alpha = 0f), llama), a.x, c.x), style = Stroke(0.8f * U))
            } else {
                drawPath(cara, Brush.horizontalGradient(listOf(LUZ_MUEBLE.copy(alpha = 0.75f), LUZ_MUEBLE.copy(alpha = 0.1f)), a.x, c.x), style = Stroke(0.8f * U))
            }
        }
        // Las borlas del centro, de hilo crudo, que hunden el algodón en lo alto del abombado.
        val n = m - Offset(0f, 2.2f * U)
        drawOval(l.sombra(0.28f), Offset(n.x - 5f * U, n.y - 1.4f * U), Size(10f * U, 3.6f * U))
        drawCircle(l.t(T.HILO, n), 1.3f * U, n - Offset(0.6f * U, 0.6f * U))
        drawCircle(l.t(T.HILO, n), 1.1f * U, n + Offset(1.2f * U, 0f))
    }
}
