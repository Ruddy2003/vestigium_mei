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
import androidx.compose.ui.graphics.drawscope.translate
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaRenacimiento as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.contornoIrregular
import io.github.ruddy2003.vestigium.ui.ideario.mancha
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.ideario.vetas
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas

/** Un polígono cerrado por sus esquinas, en pares x, y ya puestos en el lienzo. */
internal fun poligonoLibretaRenacimiento(vararg xy: Float): Path = Path().apply {
    moveTo(xy[0], xy[1])
    var i = 2
    while (i < xy.size) { lineTo(xy[i], xy[i + 1]); i += 2 }
    close()
}

/**
 * El rincón fijo de la libreta de Renacimiento, que se pinta una vez por tamaño y modo: la pared de cal con su zócalo de almagre,
 * las baldosas de barro, la mesa de trabajo de nogal (el tablero, el canto, el faldón con el cajón y las patas de balaustre),
 * el tablero de dibujo con su regla, y lo que acompaña (el tiento, la losa de pórfido con la moleta, el tintero con la pluma, el
 * candelero con su vela, la hoja de carta azul clavada en la cal y el cartón enrollado bajo la mesa), con la luz del momento.
 */
internal object RinconLibretaRenacimiento {

    fun DrawScope.rincon(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento) {
        pared(s, a)
        zocaloYSuelo(s, a)
        bajoMesa(s, a)
        hojaAzul(s, a)
        mesa(s, a)
        tiento(s, a)
        tablero(s, a)
        with(PiezasLibretaRenacimiento) {
            losa(s, a)
            tintero(s, a)
            tizas(s, a)
            candelero(s, a)
        }
    }

    /**
     * Pinta [r] del color [c] con la luz que le llega a cada punto: franjas de arriba abajo, cada una con un degradado a lo ancho
     * de [n] paradas. Así la luz de la vela y la de la luna (o la del día) se pintan juntas en la superficie, sin velos encima.
     */
    fun DrawScope.superficie(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento, c: Color, r: Rect, f: Float = 0f, paso: Float = 3f, n: Int = 17,
                             tapa: ((Offset) -> Float)? = null) {
        // Las franjas van en filas enteras de píxeles, montadas una sobre otra, para que no queden costuras.
        val alto = kotlin.math.ceil(paso * s.U)
        var y = r.top
        while (y < r.bottom) {
            val y1 = minOf(r.bottom, kotlin.math.floor(y) + alto)
            val ym = (y + y1) / 2f
            val paradas = Array(n) { i ->
                val k = i / (n - 1f)
                val p = Offset(r.left + r.width * k, ym)
                k to (if (tapa != null && a.oscuro) a.luz(c, f, 0f, s.kVela(p) * (1f - 0.85f * tapa(p)), s.kLuna(p)) else s.en(a, c, p, f))
            }
            drawRect(Brush.horizontalGradient(*paradas, startX = r.left, endX = r.right), Offset(r.left, y), Size(r.width, minOf(r.bottom, y1 + 1f) - y))
            y = y1
        }
    }

    /**
     * La pared de cal: la luz pintada en ella (de día, la mancha alta de la izquierda; de noche, el charco de la vela y el frío
     * de la luna a la izquierda), las pasadas de la llana, las pinceladas, la humedad de la esquina de arriba a la derecha, un
     * desconchón, grietas finas y agujeros de clavos viejos.
     */
    private fun DrawScope.pared(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento) {
        val U = s.U; val w = s.w
        val r = Rect(0f, 0f, w, s.zocalo)
        // De noche, la sombra del tablero de dibujo es parte de la luz de la cal: donde el tablero tapa la vela, queda el azul de
        // la luna, fundido, sin raya.
        if (a.oscuro) superficie(s, a, P.CAL, r, 0f, 3f, 41, s::sombraTablero) else superficie(s, a, P.CAL, r, 0f, 3f, 21)
        if (!a.oscuro) {
            // La luz alta de la izquierda: una mancha blanda en la cal, y lo de abajo (detrás de la mesa) más apagado.
            mancha(Offset(s.cx - 190f * U, -20f * U), 250f * U, P.SOL.copy(alpha = 0.42f))
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, a.sombra(0.12f)), 110f * U, s.zocalo), Offset(0f, 110f * U), Size(w, s.zocalo - 110f * U))
        } else {
            // Lo de abajo, detrás de la mesa, queda bajo el tablero: la vela, que está encima, no lo alcanza.
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, a.sombra(0.28f)), s.mesaAtras - 8f * U, s.zocalo), Offset(0f, s.mesaAtras - 8f * U), Size(w, s.zocalo - s.mesaAtras + 8f * U))
        }
        // Las pasadas de la llana: arcos largos, unos con luz y otros con sombra.
        for (j in 0 until 24) {
            val c = Offset(w * azar(6301, j), s.zocalo * 0.9f * azar(6302, j))
            val rr = (24f + 50f * azar(6303, j)) * U
            val k = if (a.oscuro) s.kVela(c) else 1f
            // De noche apenas se adivinan: textura, no arcos.
            val col = if (j % 3 == 0) a.brillo(if (a.oscuro) 0.04f else 0.16f, k, 0f) else a.sombra(if (a.oscuro) 0.02f else 0.035f)
            drawArc(col, 180f + 150f * azar(6304, j), 40f + 70f * azar(6305, j), false, c - Offset(rr, rr * 0.6f), Size(2f * rr, 1.2f * rr),
                style = Stroke((1.2f + 3f * azar(6306, j)) * U, cap = StrokeCap.Round))
        }
        pinceladas(r, if (a.oscuro) P.NOCHE else P.CAL_OSC, 6307, 34, U, if (a.oscuro) 0.025f else 0.07f)
        if (!a.oscuro) pinceladas(r, mezcla(P.CAL, P.SOL, 0.6f), 6308, 14, U, 0.1f)
        // La humedad de la esquina de arriba a la derecha: manchas pardas con verdín, su cerco y una chorrera.
        val ph = Offset(w - 14f * U, 8f * U)
        val hum = s.en(a, mezcla(P.CAL_OSC, Color(0xFF6F8560), 0.4f), ph)
        listOf(Triple(-6f, -4f, 30f), Triple(-30f, -10f, 20f), Triple(4f, 22f, 16f)).forEachIndexed { i, (dx, dy, rr) ->
            val o = ph + Offset(dx * U, dy * U)
            mancha(o, rr * 1.1f * U, hum.copy(alpha = 0.22f))
            if (i < 2) drawArc(s.en(a, mezcla(P.CAL_OSC, P.NOGAL, 0.35f), o).copy(alpha = if (a.oscuro) 0.04f else 0.12f), 20f + 40f * i, 200f, false, o - Offset(rr * U, rr * 0.75f * U), Size(2f * rr * U, 1.5f * rr * U), style = Stroke(1f * U))
        }
        drawLine(hum.copy(alpha = 0.16f), ph + Offset(-10f * U, 14f * U), ph + Offset(-9.4f * U, 40f * U), 1.6f * U, StrokeCap.Round)
        // Grietas finas y agujeros de clavos viejos.
        listOf(Offset(s.cx - 40f * U, 0f), Offset(s.cx + 170f * U, 96f * U), Offset(s.cx - 196f * U, 124f * U)).forEachIndexed { i, p0 ->
            val g = Path().apply {
                moveTo(p0.x, p0.y)
                var q = p0
                for (j in 0 until 5) {
                    q += Offset((3f + 5f * azar(6340 + i, j)) * U * (if (j % 2 == 0) 1f else -0.5f), (5f + 5f * azar(6350 + i, j)) * U)
                    lineTo(q.x, q.y)
                }
            }
            drawPath(g, a.sombra(0.24f), style = Stroke(0.7f * U))
            translate(0.8f * U, 0.8f * U) { drawPath(g, a.brillo(0.3f, s.kVela(p0), s.kLuna(p0)), style = Stroke(0.5f * U)) }
        }
        listOf(Offset(s.cx + 8f * U, 6f * U), Offset(s.cx - 116f * U, 40f * U), Offset(s.cx + 166f * U, 128f * U), Offset(s.cx + 72f * U, 4f * U)).forEach { p ->
            drawCircle(a.sombra(0.4f), 1.1f * U, p)
            drawCircle(a.brillo(0.4f, s.kVela(p), s.kLuna(p)), 0.7f * U, p + Offset(0.7f * U, 0.7f * U))
        }
    }

    /**
     * El zócalo de almagre, gastado, con su raya de arriba y la mugre del rincón; las baldosas de barro a matajunta, que se abren
     * hacia quien mira, cada una de su tono, con sus juntas y el filo de luz de su borde.
     */
    private fun DrawScope.zocaloYSuelo(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento) {
        val U = s.U; val w = s.w
        val z = Rect(0f, s.zocalo, w, s.suelo)
        superficie(s, a, P.ALMAGRE, z, 0f, 4f, 13)
        pinceladas(z, if (a.oscuro) P.NOCHE else mezcla(P.CAL, P.SANGUINA, 0.3f), 6360, 20, U, if (a.oscuro) 0.08f else 0.1f)
        drawRect(s.en(a, P.NOGAL_OSC, Offset(s.cx, s.zocalo)).copy(alpha = 0.55f), Offset(0f, s.zocalo), Size(w, 1.3f * U))
        drawRect(a.brillo(0.25f, s.kVela(Offset(s.velaX, s.zocalo)) * 0.6f, s.kLuna(Offset(0f, s.zocalo))), Offset(0f, s.zocalo + 1.3f * U), Size(w, 0.7f * U))
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, a.sombra(0.3f)), s.suelo - 7f * U, s.suelo), Offset(0f, s.suelo - 7f * U), Size(w, 7f * U))
        // Las baldosas: tres filas en perspectiva (el punto de fuga, arriba, en el eje del cuaderno).
        val alto = s.h
        val filas = floatArrayOf(0f, 0.24f, 0.56f, 1.06f)
        val ancho = 46f * U
        fun x(i: Float, f: Float): Float { val x0 = s.cx + ancho * i; return x0 + (x0 - s.cx) * 0.55f * f }
        val n = (w / ancho).toInt() / 2 + 3
        for (r in 0 until 3) for (i in -n..n) {
            val f0 = filas[r]; val f1 = filas[r + 1]
            val y0 = s.suelo + (alto - s.suelo) * f0; val y1 = s.suelo + (alto - s.suelo) * f1
            val des = if (r % 2 == 0) 0f else 0.5f
            val x00 = x(i + des, f0); val x01 = x(i + 1f + des, f0)
            if (x01 < -ancho || x00 > w + ancho) continue
            val p = poligonoLibretaRenacimiento(x00, y0, x01, y0, x(i + 1f + des, f1), y1, x(i + des, f1), y1)
            val c = Offset((x00 + x01) / 2f, (y0 + y1) / 2f)
            val col = mezcla(mezcla(P.BARRO, P.NOGAL, 0.3f * azar(6370 + r, i + 50)), P.SOL, 0.1f * azar(6375 + r, i + 50))
            drawPath(p, s.en(a, col, c, 0.25f))
            drawPath(p, a.sombra(0.38f), style = Stroke(1.1f * U))
            drawLine(a.brillo(0.22f, s.kVela(c) * 0.5f, s.kLuna(c)), Offset(x00 + 1.2f * U, y0 + 1.1f * U), Offset(x01 - 1.2f * U, y0 + 1.1f * U), 0.7f * U)
        }
        val piso = Rect(0f, s.suelo, w, alto)
        pinceladas(piso, if (a.oscuro) P.NOCHE else P.NOGAL_OSC, 6380, 16, U, 0.07f)
        if (!a.oscuro) pinceladas(piso, P.CAL, 6381, 8, U, 0.05f)
        drawRect(a.sombra(0.3f), Offset(0f, s.suelo), Size(w, 2.2f * U))
    }

    /**
     * Lo de debajo de la mesa: la sombra que el tablero deja en el zócalo y en las baldosas (de día, corrida a la derecha; de
     * noche, entera: la vela está encima), las patas de atrás en esa sombra y el cartón enrollado, atado con su cinta roja.
     */
    private fun DrawScope.bajoMesa(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento) {
        val U = s.U
        // De día, la mesa tapa la luz alta: su sombra cae a la derecha; de noche, la vela está encima y la sombra queda debajo.
        val corre = if (a.oscuro) 0f else 10f * U
        val m0 = s.mesaIzq + 6f * U + corre; val m1 = s.mesaDer - 6f * U + corre
        val alto = s.suelo + 14f * U - s.canto
        val fuerte = if (a.oscuro) 0.42f else 0.32f
        // Tres pasadas cada vez más angostas: la sombra es honda al centro y se abre blanda hacia las puntas y hacia abajo.
        for (k in 0 until 3) {
            val m = (10f + 14f * k) * U
            drawRect(Brush.verticalGradient(listOf(a.sombra(fuerte / 3f), a.sombra(fuerte / 3f), Color.Transparent), s.canto, s.canto + alto),
                Offset(m0 + m * 0.5f, s.canto), Size(m1 - m0 - m, alto))
        }
        // Las patas de atrás, más adentro y más altas (están más lejos), en la sombra de la mesa.
        s.pataX.forEachIndexed { i, x00 ->
            val x = x00 + (if (i == 0) 16f else -8f) * U
            val col = mezcla(s.en(a, P.NOGAL, Offset(x, s.suelo), -0.3f), if (a.oscuro) P.NOCHE else P.SOMBRA, 0.25f)
            drawRect(col, Offset(x - 2.6f * U, s.faldon - 2f * U), Size(5.2f * U, s.suelo + 8f * U - s.faldon))
            drawOval(col, Offset(x - 4f * U, s.suelo + 5f * U), Size(8f * U, 5f * U))
        }
        // El cartón enrollado en el suelo, delante de la pata izquierda: el rollo de papel grueso, su boca en espiral a la derecha,
        // su sombra y la cinta bermeja con su lazo.
        val y0 = 239f * U; val y1 = 251f * U
        val x0 = s.cx - 150f * U; val x1 = s.cx - 76f * U
        val rr = (y1 - y0) / 2f
        val cy = (y0 + y1) / 2f
        drawOval(a.sombra(if (a.oscuro) 0.45f else 0.35f), Offset(x0 - 2f * U + (if (a.oscuro) -3f else 4f) * U, y1 - 3f * U), Size(x1 - x0 + 10f * U, 7f * U))
        val papel = P.PAPEL
        val rollo = Rect(x0, y0, x1, y1)
        drawRect(Brush.verticalGradient(listOf(
            s.en2(a, papel, Offset(rollo.center.x, y0), 0.55f, 0.1f, 0.3f), s.en2(a, papel, Offset(rollo.center.x, cy - 2f * U), 0.25f, 0f, 0.3f),
            s.en2(a, papel, Offset(rollo.center.x, y1), -0.45f, -0.5f, 0.2f)), y0, y1), Offset(x0 + rr * 0.5f, y0), Size(x1 - x0 - rr * 0.5f, y1 - y0))
        drawOval(s.en2(a, papel, Offset(x0, cy), 0.1f, -0.3f, 0.3f), Offset(x0, y0), Size(rr, 2f * rr))
        // La boca del rollo: el óvalo con la espiral de las vueltas del papel.
        val boca = Offset(x1, cy)
        drawOval(s.en2(a, mezcla(papel, P.CAL_OSC, 0.3f), boca, -0.2f, 0f, 0.4f), Offset(x1 - rr * 0.5f, y0), Size(rr, 2f * rr))
        val espiral = Path().apply {
            var rx = rr * 0.42f; var ry = rr * 0.9f
            moveTo(boca.x, boca.y - ry)
            for (k in 0 until 3) {
                quadraticTo(boca.x + rx, boca.y - ry, boca.x + rx, boca.y); quadraticTo(boca.x + rx, boca.y + ry, boca.x, boca.y + ry)
                rx *= 0.72f; ry *= 0.72f
                quadraticTo(boca.x - rx, boca.y + ry, boca.x - rx, boca.y); quadraticTo(boca.x - rx, boca.y - ry, boca.x, boca.y - ry)
                rx *= 0.72f; ry *= 0.72f
            }
        }
        drawPath(espiral, a.sombra(0.45f), style = Stroke(0.6f * U))
        drawLine(a.brillo(0.4f, 0.4f, s.kLuna(rollo.center)), Offset(x0 + rr, y0 + 1.3f * U), Offset(x1 - 2f * U, y0 + 1.3f * U), 0.8f * U)
        // La cinta bermeja: dos vueltas, el nudo y las dos puntas sueltas.
        val bx = x0 + (x1 - x0) * 0.42f
        val cinta = s.en2(a, P.BERMELLON, Offset(bx, cy), 0.15f, -0.1f, 0.4f)
        listOf(-3.6f, 3.2f).forEach { dx ->
            drawLine(cinta, Offset(bx + dx * U, y0), Offset(bx + dx * U + 1.2f * U, y1), 1.7f * U)
            drawLine(a.sombra(0.3f), Offset(bx + dx * U + 0.9f * U, y0), Offset(bx + dx * U + 2.1f * U, y1), 0.6f * U)
        }
        drawOval(cinta, Offset(bx - 2.4f * U, cy - 1.6f * U), Size(4.8f * U, 3f * U))
        drawLine(cinta, Offset(bx, cy + 1f * U), Offset(bx - 3.6f * U, y1 + 1.6f * U), 1.1f * U, StrokeCap.Round)
        drawLine(cinta, Offset(bx + 1f * U, cy + 1f * U), Offset(bx + 4.2f * U, y1 + 1f * U), 1.1f * U, StrokeCap.Round)
    }

    /**
     * La hoja de carta azul clavada en la cal, a la derecha: el papel teñido con su borde barbado y una esquina que se levanta,
     * el estudio a la tiza blanca (un hexágono en su círculo, sus diagonales y los arcos con que se trazó) y las dos tachuelas.
     * De noche, la vela, que está debajo, la enciende desde abajo.
     */
    private fun DrawScope.hojaAzul(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento) {
        val U = s.U
        val r = s.hojaAzul
        val forma = contornoIrregular(r, 6400, 30, 0.018f)
        // La sombra en la cal: de día abajo a la derecha; de noche, la vela de abajo la sube.
        val d = if (a.oscuro) Offset(-1.5f * U, -3.2f * U) else Offset(2.2f * U, 2.6f * U)
        translate(d.x, d.y) { drawPath(forma, a.sombra(if (a.oscuro) 0.36f else 0.22f)) }
        val arriba = Offset(r.center.x, r.top); val abajo = Offset(r.center.x, r.bottom)
        drawPath(forma, Brush.verticalGradient(listOf(s.en(a, P.AZZURRA, arriba, 0.1f), s.en(a, P.AZZURRA, r.center, 0.1f), s.en(a, P.AZZURRA, abajo, 0.2f)), r.top, r.bottom))
        pinceladas(r, if (a.oscuro) P.NOCHE else mezcla(P.AZZURRA, P.CARBON, 0.3f), 6401, 6, U * 0.6f, if (a.oscuro) 0.05f else 0.1f)
        // El estudio a la tiza: el círculo, el hexágono inscrito, sus diagonales y los arcos del compás que lo partieron.
        val c = Offset(r.center.x - 1f * U, r.center.y + 3f * U)
        val rad = 15f * U
        val tiza = s.en(a, P.BIACCA, c, 0.1f).copy(alpha = 0.82f)
        val tizaTenue = tiza.copy(alpha = 0.42f)
        drawCircle(tizaTenue, rad, c, style = Stroke(0.55f * U))
        val hex = Path()
        for (k in 0..6) {
            val ang = Math.toRadians(k * 60.0 - 90.0)
            val q = Offset(c.x + rad * kotlin.math.cos(ang).toFloat(), c.y + rad * kotlin.math.sin(ang).toFloat())
            if (k == 0) hex.moveTo(q.x, q.y) else hex.lineTo(q.x, q.y)
        }
        drawPath(hex, tiza, style = Stroke(0.8f * U))
        for (k in 0 until 3) {
            val ang = Math.toRadians(k * 60.0 - 90.0)
            val dx = rad * kotlin.math.cos(ang).toFloat(); val dy = rad * kotlin.math.sin(ang).toFloat()
            drawLine(tizaTenue, Offset(c.x - dx, c.y - dy), Offset(c.x + dx, c.y + dy), 0.5f * U)
        }
        for (k in 0 until 6) {
            val ang = k * 60.0 - 90.0
            val q = Offset(c.x + rad * kotlin.math.cos(Math.toRadians(ang)).toFloat(), c.y + rad * kotlin.math.sin(Math.toRadians(ang)).toFloat())
            drawArc(tizaTenue, (ang + 180.0 - 38.0).toFloat(), 76f, false, q - Offset(rad, rad), Size(2f * rad, 2f * rad), style = Stroke(0.45f * U))
        }
        drawCircle(tiza, 0.9f * U, c)
        // La esquina de abajo a la derecha, que se levanta de la cal: su revés más claro y su sombra.
        val e = Offset(r.right - 0.5f * U, r.bottom - 0.5f * U)
        val oreja = poligonoLibretaRenacimiento(e.x - 7f * U, e.y, e.x, e.y - 6f * U, e.x - 2.5f * U, e.y - 1.2f * U)
        drawPath(poligonoLibretaRenacimiento(e.x - 7f * U, e.y, e.x, e.y - 6f * U, e.x + 0.5f * U, e.y + 0.5f * U), s.en(a, P.CAL, e, 0f))
        drawPath(oreja, s.en(a, mezcla(P.AZZURRA, P.BIACCA, 0.4f), e, 0.4f))
        drawPath(oreja, a.sombra(0.25f), style = Stroke(0.5f * U))
        drawPath(forma, a.sombra(0.25f), style = Stroke(0.5f * U))
        // Las tachuelas de hierro de arriba.
        listOf(Offset(r.left + 6f * U, r.top + 4f * U), Offset(r.right - 6f * U, r.top + 3.5f * U)).forEach { t ->
            drawCircle(a.sombra(0.45f), 1.6f * U, t + Offset(0.5f * U, 0.7f * U))
            drawCircle(s.en(a, Color(0xFF4A4038), t, 0.1f), 1.6f * U, t)
            drawCircle(a.brillo(0.6f, s.kVela(t), s.kLuna(t)), 0.55f * U, t - Offset(0.5f * U, 0.5f * U))
        }
    }

    /**
     * El tiento: la vara de fresno del pintor, con su bola de gamuza atada arriba, apoyada en la mesa y recostada en la pared,
     * cruzando en diagonal; su sombra en la cal (de día, a la derecha; de noche, la vela la manda a la izquierda).
     */
    private fun DrawScope.tiento(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento) {
        val U = s.U
        val p0 = s.tientoAbajo; val p1 = s.tientoArriba
        val sd = if (a.oscuro) Offset(-7f * U, 2f * U) else Offset(5f * U, 3f * U)
        drawLine(a.sombra(if (a.oscuro) 0.24f else 0.2f), p0 + Offset(sd.x * 0.2f, 0f), p1 + sd, 2.6f * U, StrokeCap.Round)
        drawCircle(a.sombra(if (a.oscuro) 0.2f else 0.18f), 5.4f * U, p1 + sd + Offset(0f, -1f * U))
        val m = (p0 + p1) / 2f
        // La vara: el lado de la izquierda mira a la luz de día (o a la luna); el de la derecha, a la vela.
        val claro = s.en2(a, P.FRESNO, m, 0.5f, 0.3f, 0.2f, 1.3f)
        val oscuro = s.en2(a, P.FRESNO, m, -0.4f, 0.4f, 1f, 0f)
        drawLine(oscuro, p0, p1, 2.6f * U, StrokeCap.Round)
        drawLine(claro, p0 - Offset(0.6f * U, 0.1f * U), p1 - Offset(0.6f * U, 0.1f * U), 1.1f * U, StrokeCap.Round)
        // De noche, el filo frío de la luna en el lado de la izquierda, para que la vara no se pierda en la cal.
        if (a.oscuro) drawLine(a.brillo(0.6f, 0f, s.kLuna(m)), p0 - Offset(1f * U, 0.15f * U), p1 - Offset(1f * U, 0.15f * U), 0.6f * U, StrokeCap.Round)
        // La bola de gamuza atada con hilo, con su sombra propia.
        val b = p1 + Offset(0f, -1f * U)
        drawCircle(s.en2(a, P.GAMUZA, b, -0.2f, -0.1f, 0.3f, 1f), 4.6f * U, b)
        drawCircle(s.en2(a, P.GAMUZA, b, 0.5f, 0.3f, 0.2f, 1.3f), 3f * U, b - Offset(1.2f * U, 1.3f * U))
        drawArc(a.sombra(0.3f), 10f, 160f, false, b - Offset(4.6f * U, 4.6f * U), Size(9.2f * U, 9.2f * U), style = Stroke(1.2f * U))
        if (a.oscuro) drawArc(a.brillo(0.85f, 0f, s.kLuna(b)), 140f, 130f, false, b - Offset(4.1f * U, 4.1f * U), Size(8.2f * U, 8.2f * U), style = Stroke(0.9f * U))
        drawLine(s.en(a, P.SEPIA, b, 0f), b + Offset(-1.6f * U, 4f * U), b + Offset(2.4f * U, 3.4f * U), 0.8f * U)
        drawLine(s.en(a, P.SEPIA, b, 0f), b + Offset(-1.2f * U, 5.1f * U), b + Offset(2.2f * U, 4.6f * U), 0.7f * U)
    }

    /**
     * El tablero de dibujo, recostado en la mesa contra la pared: la cara de nogal (de día, más clara arriba a la izquierda; de
     * noche, la vela la enciende por la derecha y la luna enfría la izquierda), sus vetas, los agujeros de chinchetas y el polvo
     * de carboncillo, el canto de arriba y el de la derecha, su sombra en la pared, y la regla de abajo donde apoya el cuaderno.
     */
    private fun DrawScope.tablero(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento) {
        val U = s.U
        val x0 = s.cx - 92f * U; val x1 = s.cx + 92f * U
        val yA = s.tableroArriba; val yB = s.tableroAbajo
        val sg = s.tableroSesgo
        val grueso = 4.4f * U
        val dd = Offset(s.dir.x * grueso, s.dir.y * grueso)
        val cara = poligonoLibretaRenacimiento(x0 + sg, yA, x1 - sg, yA, x1, yB, x0, yB)
        // La sombra en la pared: de día, a la derecha y poco (el tablero está pegado arriba); de noche, la vela, baja y a la
        // derecha, la tira a la izquierda, grande y blanda.
        clipRect(0f, 0f, s.w, s.mesaAtras) {
            // De noche, la sombra del tablero en la cal va pintada en la cal misma (ver [SitioLibretaRenacimiento.sombraTablero]).
            if (!a.oscuro) {
                val r0 = x1 + dd.x - 1f * U
                drawPath(poligonoLibretaRenacimiento(x1 - sg + dd.x, yA + dd.y + 3f * U, x1 - sg + dd.x + 14f * U, yA + dd.y + 6f * U, x1 + dd.x + 14f * U, yB, x1 + dd.x, yB),
                    Brush.horizontalGradient(listOf(a.sombra(0.2f), a.sombra(0.08f), Color.Transparent), r0, r0 + 15f * U))
            }
        }
        // El canto de arriba (mira arriba: al día o a la luna) y el de la derecha (de día en sombra; de noche, de cara a la vela).
        drawPath(poligonoLibretaRenacimiento(x0 + sg, yA, x1 - sg, yA, x1 - sg + dd.x, yA + dd.y, x0 + sg + dd.x, yA + dd.y), s.en2(a, P.NOGAL, Offset(s.cx, yA), 0.7f, 0.3f, 0.5f, 1.2f))
        drawPath(poligonoLibretaRenacimiento(x1 - sg, yA, x1, yB, x1 + dd.x, yB + dd.y, x1 - sg + dd.x, yA + dd.y),
            Brush.verticalGradient(listOf(s.en2(a, P.NOGAL, Offset(x1, yA + 20f * U), -0.5f, 0.5f, 1.2f, 0f), s.en2(a, P.NOGAL, Offset(x1, yB), -0.55f, 0.6f, 1.3f, 0f)), yA, yB))
        // La cara, con la luz de cada parte.
        val r = Rect(x0, yA, x1, yB)
        clipPath(cara) {
            superficie(s, a, P.NOGAL_LUZ, r, 0.2f, 4f, 9)
            vetas(r, s.en(a, P.VETA, r.center).copy(alpha = 0.45f), 6420, 0.7f, vertical = true, grosor = 0.9f, ondulacion = 0.8f)
            vetas(r, (if (a.oscuro) P.AMBAR else P.SOL).copy(alpha = if (a.oscuro) 0.06f else 0.1f), 6421, 0.3f, vertical = true, grosor = 1.2f)
            // Lo de arriba recibe más (el tablero se recuesta hacia la luz); lo de abajo, la sombra de la regla.
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, a.sombra(0.28f)), s.reglaArriba - 30f * U, s.reglaArriba), Offset(x0, s.reglaArriba - 30f * U), Size(x1 - x0, 30f * U))
            // El polvo de carboncillo y los agujeros de las chinchetas de las hojas que se clavaron.
            mancha(Offset(s.cx - 80f * U, 120f * U), 14f * U, P.CARBON.copy(alpha = if (a.oscuro) 0.1f else 0.14f))
            mancha(Offset(s.cx + 78f * U, 40f * U), 10f * U, P.CARBON.copy(alpha = if (a.oscuro) 0.08f else 0.12f))
            for (k in 0 until 10) {
                val p = Offset(s.cx + (if (k % 2 == 0) -1f else 1f) * (66f + 20f * azar(6422, k)) * U, (16f + 128f * azar(6423, k)) * U)
                drawCircle(a.sombra(0.45f), 0.6f * U, p)
            }
        }
        // El filo de la luz en la arista de arriba (de día) o en la de la derecha (de noche: la vela).
        if (!a.oscuro) drawLine(P.SOL.copy(alpha = 0.55f), Offset(x0 + sg + 1f * U, yA + 0.4f * U), Offset(x1 - sg - 1f * U, yA + 0.4f * U), 0.8f * U)
        else {
            val de = Offset(x1, s.llama.y)
            drawLine(P.FUEGO.copy(alpha = 0.55f * s.kVela(de)), Offset(x1 - sg * 0.6f, yA + 20f * U), Offset(x1 - 0.3f * U, yB - 4f * U), 0.9f * U)
            drawLine(P.LUNA.copy(alpha = 0.4f * s.kLuna(Offset(x0, yA))), Offset(x0 + sg + 1f * U, yA + 0.4f * U), Offset(s.cx, yA + 0.4f * U), 0.7f * U)
        }
        drawPath(cara, a.sombra(0.3f), style = Stroke(0.5f * U))
        regla(s, a, x0, x1)
    }

    /** La regla de nogal del pie del tablero, donde apoya el cuaderno: su cara de arriba (ancha, vista desde arriba) y su canto. */
    private fun DrawScope.regla(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento, x0: Float, x1: Float) {
        val U = s.U
        val y0 = s.reglaArriba - 10f * U; val y1 = s.reglaArriba + 2f * U; val y2 = s.reglaAbajo + 2f * U
        val l0 = x0 - 3f * U; val l1 = x1 + 3f * U
        val arriba = Rect(l0, y0, l1, y1)
        // La sombra de la regla en la cara del tablero (de día abajo, en lo que sobresale) y su sombra de contacto en la mesa.
        drawPath(poligonoLibretaRenacimiento(l0 + 2f * U, y0, l1 - 2f * U, y0, l1 + 6f * U, y0 - 1f * U, l0 + 6f * U, y0 - 1f * U), a.sombra(0.2f))
        drawPath(poligonoLibretaRenacimiento(l0 + 6f * U, y0, l1 + 6f * U, y0, l1 + 6f * U, y1, l0 + 6f * U, y1), a.sombra(0.12f))
        drawRect(s.pincel(a, mezcla(P.NOGAL, P.NOGAL_LUZ, 0.5f), arriba, 0.5f), arriba.topLeft, arriba.size)
        vetas(arriba, s.en(a, P.VETA, arriba.center).copy(alpha = 0.35f), 6430, 0.6f, grosor = 0.8f)
        drawRect(Brush.verticalGradient(listOf(a.sombra(0.3f), Color.Transparent), y0, y0 + 4f * U), Offset(l0, y0), Size(l1 - l0, 4f * U))
        val canto = Rect(l0, y1, l1, y2)
        drawRect(s.pincel(a, P.NOGAL, canto, -0.1f), canto.topLeft, canto.size)
        vetas(canto, s.en(a, P.VETA, canto.center).copy(alpha = 0.4f), 6431, 0.5f, grosor = 0.7f)
        drawLine(a.brillo(if (a.oscuro) 0.7f else 0.5f, s.kVela(Offset(l1, y1)), s.kLuna(Offset(l0, y1))), Offset(l0, y1 + 0.3f * U), Offset(l1, y1 + 0.3f * U), 0.8f * U)
        drawRect(a.sombra(0.35f), Offset(l0, y2 - 1f * U), Size(l1 - l0, 1f * U))
        // El canto de la derecha de la regla.
        drawPath(poligonoLibretaRenacimiento(l1, y1, l1, y2, l1 + 3f * U, y2 - 2.4f * U, l1 + 3f * U, y0 - 2.4f * U, l1, y0),
            s.en2(a, P.NOGAL_OSC, Offset(l1, y1), -0.3f, 0.5f, 1.2f, 0f))
    }

    /**
     * La mesa de trabajo del maestro, de nogal: el tablero visto desde arriba (con la luz pintada: de día, más clara a la
     * izquierda; de noche, el charco de la vela alrededor de su pie), el canto grueso con su moldura, el faldón con el cajón y
     * su botón de bronce, y las patas de balaustre con su travesaño.
     */
    private fun DrawScope.mesa(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento) {
        val U = s.U
        val l = s.mesaIzq; val r = s.mesaDer
        // El tablero, visto desde arriba: lo de atrás lo tapa casi todo el tablero de dibujo.
        val top = Rect(l, s.mesaAtras, r, s.mesaDelante)
        clipRect(top.left, top.top, top.right, top.bottom) {
            superficie(s, a, P.NOGAL_LUZ, top, 0.45f, 2.5f, 21)
            vetas(top, s.en(a, P.VETA, top.center).copy(alpha = 0.4f), 6440, 0.9f, grosor = 0.8f)
        }
        // La sombra de contacto del tablero de dibujo en la mesa, y su sombra corrida (de día a la derecha; de noche a la izquierda).
        val tb0 = s.cx - 92f * U; val tb1 = s.cx + 92f * U
        if (a.oscuro) drawRect(Brush.horizontalGradient(listOf(Color.Transparent, a.sombra(0.4f)), tb0 - 40f * U, tb0), Offset(tb0 - 40f * U, s.mesaAtras), Size(40f * U, s.tableroAbajo - s.mesaAtras + 3f * U))
        else drawRect(Brush.horizontalGradient(listOf(a.sombra(0.35f), Color.Transparent), tb1, tb1 + 24f * U), Offset(tb1, s.mesaAtras), Size(24f * U, s.tableroAbajo - s.mesaAtras + 2f * U))
        drawRect(a.sombra(0.45f), Offset(tb0 - 2f * U, s.tableroAbajo - 0.5f * U), Size(tb1 - tb0 + 6f * U, 2.4f * U))
        // La arista de delante del tablero: el filo de luz.
        val filo0 = Offset(l, s.mesaDelante + 0.2f * U); val filo1 = Offset(r, s.mesaDelante + 0.2f * U)
        if (!a.oscuro) drawLine(P.SOL.copy(alpha = 0.55f), filo0, filo1, 0.9f * U)
        else {
            // De noche, el filo de luz nace junto a la vela y se apaga lejos; a la izquierda, un hilo frío de la luna.
            val fv = ((s.velaX - l) / (r - l)).coerceIn(0.3f, 1f)
            drawLine(Brush.horizontalGradient(0f to P.LUNA.copy(alpha = 0.25f), fv * 0.35f to Color.Transparent, fv * 0.7f to P.FUEGO.copy(alpha = 0.3f),
                fv to P.FUEGO.copy(alpha = 0.85f), 1f to P.FUEGO.copy(alpha = 0.45f), startX = l, endX = r), filo0, filo1, 0.9f * U)
        }
        // El canto grueso de la mesa: su cara de delante, la moldura y la sombra que deja en el faldón.
        val canto = Rect(l, s.mesaDelante + 0.6f * U, r, s.canto)
        superficie(s, a, P.NOGAL, canto, -0.05f, 4f, 13)
        vetas(canto, s.en(a, P.VETA, canto.center).copy(alpha = 0.45f), 6441, 0.8f, grosor = 0.8f)
        drawRect(a.sombra(0.3f), Offset(l, s.canto - 1.4f * U), Size(r - l, 1.4f * U))
        // El faldón, un poco más adentro que el canto, con el cajón.
        val fal = Rect(l + 6f * U, s.canto, r - 6f * U, s.faldon)
        superficie(s, a, P.NOGAL, fal, -0.25f, 4f, 13)
        vetas(fal, s.en(a, P.VETA, fal.center).copy(alpha = 0.45f), 6442, 0.7f, grosor = 0.8f)
        drawRect(Brush.verticalGradient(listOf(a.sombra(0.5f), Color.Transparent), s.canto, s.canto + 5f * U), fal.topLeft, Size(fal.width, 5f * U))
        drawRect(a.sombra(0.3f), Offset(fal.left, fal.bottom - 1.2f * U), Size(fal.width, 1.2f * U))
        cajon(s, a)
        s.pataX.forEach { pata(s, a, it) }
        // El travesaño que une las patas, cerca del suelo.
        val tr = Rect(s.pataX[0], s.travesano - 3f * U, s.pataX[1], s.travesano + 3f * U)
        drawRect(a.sombra(if (a.oscuro) 0.4f else 0.3f), Offset(tr.left + (if (a.oscuro) -2f else 3f) * U, tr.bottom + 1f * U), Size(tr.width, 3f * U))
        drawRect(Brush.verticalGradient(listOf(s.en2(a, P.NOGAL, tr.center, 0.4f, -0.1f, 0.5f, 1f), s.en2(a, P.NOGAL, tr.center, -0.4f, -0.5f, 0.4f, 1f)), tr.top, tr.bottom), tr.topLeft, tr.size)
        drawLine(a.brillo(0.35f, 0.4f, s.kLuna(tr.center)), Offset(tr.left, tr.top + 0.4f * U), Offset(tr.right, tr.top + 0.4f * U), 0.7f * U)
        s.pataX.forEach { pataAbajo(s, a, it) }
    }

    /** El cajón del faldón: su frente con el marco rehundido, la rendija y el botón de bronce torneado. */
    private fun DrawScope.cajon(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento) {
        val U = s.U
        val c = s.cajon
        drawRect(a.sombra(0.55f), c.topLeft - Offset(0.8f * U, 0.8f * U), Size(c.width + 1.6f * U, c.height + 1.6f * U), style = Stroke(1f * U))
        drawRect(s.pincel(a, mezcla(P.NOGAL, P.NOGAL_LUZ, 0.3f), c, -0.1f), c.topLeft, c.size)
        val m = c.deflate(2.4f * U)
        drawRect(a.sombra(0.3f), m.topLeft, Size(m.width, 1f * U))
        drawRect(a.sombra(0.22f), m.topLeft, Size(1f * U, m.height))
        drawRect(a.brillo(0.3f, s.kVela(m.center) * 0.6f, s.kLuna(m.center)), Offset(m.left, m.bottom - 0.7f * U), Size(m.width, 0.7f * U))
        val o = c.center
        drawCircle(a.sombra(0.5f), 2.4f * U, o + Offset((if (a.oscuro) -1f else 0.8f) * U, 1.2f * U))
        drawCircle(Brush.radialGradient(listOf(s.en(a, P.LATON_LUZ, o, 0.3f), s.en(a, P.LATON, o, 0f), s.en(a, P.LATON_OSC, o, -0.3f)),
            o - Offset(0.8f * U, 0.9f * U), 3.2f * U), 2.2f * U, o)
        drawCircle(a.brillo(0.85f, s.kVela(o) + 0.3f, s.kLuna(o)), 0.6f * U, o - Offset((if (a.oscuro) -0.6f else 0.7f) * U, 0.8f * U))
    }

    /** Una pata de balaustre: el dado de arriba, el jarrón torneado con su anillo, y la luz de su lado. */
    private fun DrawScope.pata(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento, x: Float) {
        val U = s.U
        val y0 = s.faldon
        val dado = Rect(x - 6f * U, y0, x + 6f * U, y0 + 7f * U)
        val jarron = Path().apply {
            moveTo(x - 3.2f * U, dado.bottom)
            cubicTo(x - 3f * U, dado.bottom + 5f * U, x - 7.5f * U, dado.bottom + 10f * U, x - 6.8f * U, dado.bottom + 17f * U)
            cubicTo(x - 6.2f * U, dado.bottom + 22f * U, x - 3.4f * U, dado.bottom + 23f * U, x - 2.8f * U, dado.bottom + 26f * U)
            lineTo(x + 2.8f * U, dado.bottom + 26f * U)
            cubicTo(x + 3.4f * U, dado.bottom + 23f * U, x + 6.2f * U, dado.bottom + 22f * U, x + 6.8f * U, dado.bottom + 17f * U)
            cubicTo(x + 7.5f * U, dado.bottom + 10f * U, x + 3f * U, dado.bottom + 5f * U, x + 3.2f * U, dado.bottom)
            close()
        }
        val m = Offset(x, dado.bottom + 12f * U)
        // El torneado: de día, claro a la izquierda; de noche, la luna a la izquierda y la vela a la derecha (poca: está abajo).
        val bandas = Brush.horizontalGradient(listOf(
            s.en2(a, P.NOGAL, m, 0.5f, 0.3f, 0.3f, 1.4f), s.en2(a, P.NOGAL_LUZ, m, 0.3f, 0f, 0.3f, 0.8f),
            s.en2(a, P.NOGAL, m, -0.1f, -0.2f, 0.3f, 0.3f), s.en2(a, P.NOGAL_OSC, m, -0.5f, 0.2f, 0.6f, 0f)), x - 7f * U, x + 7f * U)
        drawRect(bandas, dado.topLeft, dado.size)
        drawRect(a.sombra(0.35f), Offset(dado.left, dado.bottom - 1f * U), Size(dado.width, 1f * U))
        drawPath(jarron, bandas)
        drawPath(jarron, a.sombra(0.3f), style = Stroke(0.5f * U))
        val anillo = Rect(x - 4.4f * U, dado.bottom + 25f * U, x + 4.4f * U, dado.bottom + 28f * U)
        drawRect(bandas, anillo.topLeft, anillo.size)
        drawLine(a.brillo(0.4f, 0.3f, s.kLuna(m)), Offset(anillo.left, anillo.top + 0.3f * U), Offset(anillo.right, anillo.top + 0.3f * U), 0.6f * U)
        drawRect(bandas, Offset(x - 3f * U, anillo.bottom), Size(6f * U, s.travesano - 3f * U - anillo.bottom))
    }

    /** El pie de la pata, bajo el travesaño: el dado, la bola aplastada y su sombra en las baldosas. */
    private fun DrawScope.pataAbajo(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento, x: Float) {
        val U = s.U
        val y0 = s.travesano + 3f * U
        val m = Offset(x, y0 + 6f * U)
        val bandas = Brush.horizontalGradient(listOf(
            s.en2(a, P.NOGAL, m, 0.5f, 0.3f, 0.3f, 1.4f), s.en2(a, P.NOGAL_LUZ, m, 0.3f, 0f, 0.3f, 0.8f),
            s.en2(a, P.NOGAL, m, -0.1f, -0.2f, 0.3f, 0.3f), s.en2(a, P.NOGAL_OSC, m, -0.5f, 0.2f, 0.6f, 0f)), x - 7f * U, x + 7f * U)
        drawOval(a.sombra(if (a.oscuro) 0.5f else 0.4f), Offset(x - 9f * U + (if (a.oscuro) -2f else 3f) * U, s.pataAbajo - 2.5f * U), Size(19f * U, 5f * U))
        drawRect(bandas, Offset(x - 3.2f * U, y0), Size(6.4f * U, 4f * U))
        drawOval(bandas, Offset(x - 6f * U, y0 + 3f * U), Size(12f * U, s.pataAbajo - y0 - 3f * U))
        drawArc(a.sombra(0.35f), 0f, 180f, false, Offset(x - 6f * U, y0 + 3f * U), Size(12f * U, s.pataAbajo - y0 - 3f * U), style = Stroke(0.6f * U))
    }
}
