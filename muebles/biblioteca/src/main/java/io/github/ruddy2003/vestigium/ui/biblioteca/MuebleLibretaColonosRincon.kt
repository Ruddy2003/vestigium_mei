package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaColonos as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * Una superficie grande pintada con el color que le da la luz en cada punto: se calcula [color] en una rejilla de [paso] píxeles
 * (una imagen chica) y se estira sobre [r] con filtro, así el charco del quinqué y la mancha de la ventana quedan sin escalones ni
 * bordes. Solo se usa al armar la imagen guardada del rincón.
 */
internal fun DrawScope.mapaLuzColonos(r: Rect, paso: Float, color: (Offset) -> Color) {
    if (r.width < 1f || r.height < 1f) return
    val nx = ceil(r.width / paso).toInt() + 1
    val ny = ceil(r.height / paso).toInt() + 1
    val img = ImageBitmap(nx, ny)
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(img), Size(nx.toFloat(), ny.toFloat())) {
        for (j in 0 until ny) for (i in 0 until nx) {
            drawRect(color(Offset(r.left + i * paso, r.top + j * paso)), Offset(i.toFloat(), j.toFloat()), Size(1f, 1f))
        }
    }
    val x0 = floor(r.left - paso / 2f).roundToInt(); val y0 = floor(r.top - paso / 2f).roundToInt()
    clipRect(r.left, r.top, r.right, r.bottom) {
        drawImage(img, IntOffset.Zero, IntSize(nx, ny), IntOffset(x0, y0), IntSize((nx * paso).roundToInt(), (ny * paso).roundToInt()), filterQuality = FilterQuality.Low)
    }
}

/**
 * El rincón de la libreta de Colonos, sin el pupitre ni el cuaderno: la pared del fondo de tablas encaladas con la mancha de la
 * ventana, la chapa ondulada, la pared de la ventana en escorzo con el campo de fuera, el piso de tablones, el listón de arriba con
 * la ristra de mazorcas y la gaceta clavada. Se pinta una vez en la imagen guardada ([MuebleLibretaColonos]).
 */
internal object RinconLibretaColonos {

    fun DrawScope.rincon(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        paredFondo(s, l)
        tablasFondo(s, l)
        chapa(s, l)
        piso(s, l)
        paredVentana(s, l)
        ventana(s, l)
        liston(s, l)
        s.gaceta?.let { gaceta(s, l, it) }
        s.mazorcas?.let { mazorcas(s, l, it) }
    }

    // ---------------------------------------------------------------- la pared del fondo

    /** El color de la cal de la pared del fondo en [p]: la luz del cuarto y la mancha de la ventana (de día, sol; de noche, luna). */
    private fun cal(s: SitioLibretaColonos, l: LuzLibretaColonos, p: Offset): Color {
        val m = s.mancha(p, l.oscuro)
        if (!l.oscuro) return mezcla(l.c(P.CAL, p, 0.62f, pared = true), MANCHA_SOL, 0.92f * m)
        val c = l.c(P.CAL, p, pared = true)
        return mezcla(c, frioColonos(P.CAL), 0.55f * m * (1f - s.calido(p, true)))
    }

    /** El sol en la cal: crema encendida, un paso más cálida que la cal. */
    private val MANCHA_SOL = Color(0xFFFFEDC2)

    private fun DrawScope.paredFondo(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U
        val r = Rect(s.xc, 0f, s.w, s.suelo)
        mapaLuzColonos(r, 3f * U) { p -> cal(s, l, p) }
        // La cal, de brochazos de distinto tono, y la madera que asoma donde se cayó (apenas).
        pinceladas(r, if (l.oscuro) P.AIRE else P.CAL_OSC, 5701, 30, U * 1.5f, if (l.oscuro) 0.04f else 0.08f)
        pinceladas(r, if (l.oscuro) hondoColonos(P.PINO) else P.PINO, 5702, 8, U * 1.2f, if (l.oscuro) 0.05f else 0.07f)
    }

    /**
     * Las tablas de la pared del fondo: cada una monta sobre la de abajo, así que debajo de su canto queda una raya de sombra y
     * encima un filo de luz; las uniones de testa, con sus dos clavos y el hilo de óxido que baja.
     */
    private fun DrawScope.tablasFondo(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U
        val alto = 13f * U
        var y = alto
        var fila = 0
        clipRect(s.xc, 0f, s.chapa + 2f * U, s.suelo) {
            while (y < s.suelo) {
                val xs = listOf(s.xc, (s.xc + s.chapa) / 2f, s.chapa)
                val cs = xs.map { x -> cal(s, l, Offset(x, y)) }
                drawRect(Brush.horizontalGradient(cs.map { mezcla(it, P.JUNTA, 0.55f) }, s.xc, s.chapa), Offset(s.xc, y - 0.5f * U), Size(s.chapa - s.xc, 1.3f * U))
                drawRect(Brush.horizontalGradient(cs.map { mezcla(it, P.JUNTA, 0.2f) }, s.xc, s.chapa), Offset(s.xc, y + 0.8f * U), Size(s.chapa - s.xc, 1.6f * U))
                drawRect(Brush.horizontalGradient(cs.map { mezcla(it, P.SOL, if (l.oscuro) 0.06f else 0.35f) }, s.xc, s.chapa), Offset(s.xc, y - alto + 0.3f * U), Size(s.chapa - s.xc, 0.7f * U))
                // Una unión de testa en una de cada dos tablas, en un sitio distinto, con su clavo y el hilo de óxido.
                if (fila % 2 == 1) {
                    val xt = s.xc + (s.chapa - s.xc) * (0.12f + 0.76f * azar(5710, fila))
                    val ct = cal(s, l, Offset(xt, y - alto / 2f))
                    drawLine(mezcla(ct, P.JUNTA, 0.35f), Offset(xt, y - alto + 0.8f * U), Offset(xt, y - 0.5f * U), 0.6f * U)
                    val c = Offset(xt + 2.2f * U, y - alto * 0.45f)
                    drawLine(mezcla(ct, P.OXIDO, 0.45f).copy(alpha = 0.35f), c, c + Offset(0.2f * U, (3f + 4f * azar(5711, fila)) * U), 0.7f * U)
                    drawCircle(mezcla(ct, P.HIERRO, 0.6f), 0.75f * U, c)
                }
                y += alto; fila++
            }
        }
    }

    // ---------------------------------------------------------------- la chapa ondulada

    /** La chapa ondulada rescatada, clavada a la derecha: las ondas de arriba abajo, el óxido que baja de los clavos. */
    private fun DrawScope.chapa(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U
        val r = Rect(s.chapa, 0f, s.w, s.suelo)
        val base = mezcla(P.LATA, P.MARINO, 0.18f)
        mapaLuzColonos(r, 4f * U) { p -> l.c(base, p, 0.8f, pared = true) }
        val onda = 6f * U
        var x = r.left + 1.5f * U
        while (x < r.right) {
            val p = Offset(x, s.llama.y + 20f * U)
            // El lomo de la onda: la luz del cuarto de día; de noche, el reflejo del quinqué, más fuerte cerca de la llama.
            val brillo = if (!l.oscuro) P.SOL.copy(alpha = 0.18f + 0.1f * s.dia(p)) else P.QUINQUE.copy(alpha = (0.75f * s.calido(p, true)).coerceIn(0f, 1f))
            drawRect(Brush.verticalGradient(listOf(brillo.copy(alpha = brillo.alpha * 0.4f), brillo, brillo.copy(alpha = brillo.alpha * 0.5f)), 0f, s.suelo), Offset(x, 0f), Size(1.6f * U, s.suelo))
            drawRect(l.sombra(if (l.oscuro) 0.3f else 0.16f), Offset(x + 2.6f * U, 0f), Size(2.2f * U, s.suelo))
            x += onda
        }
        // El canto cortado de la izquierda, montado sobre las tablas, y su sombra en la cal.
        drawRect(Brush.horizontalGradient(listOf(l.sombra(if (l.oscuro) 0.4f else 0.22f), Color.Transparent), r.left - 5f * U, r.left), Offset(r.left - 5f * U, 0f), Size(5f * U, s.suelo))
        drawLine(mezcla(l.c(base, Offset(r.left, 100f * U), 1.2f, pared = true), P.SOL, if (l.oscuro) 0f else 0.25f), Offset(r.left, 0f), Offset(r.left, s.suelo), 0.8f * U)
        // Los clavos, de a dos en tres alturas, con el óxido que baja.
        for (k in 0..2) {
            val y = (34f + 74f * k) * U
            for (q in 0..1) {
                val c = Offset(r.left + (3f + 24f * q) * U, y + 2f * U * q)
                if (c.x > r.right - 2f * U) continue
                drawRect(Brush.verticalGradient(listOf(P.OXIDO.copy(alpha = if (l.oscuro) 0.25f else 0.45f), Color.Transparent), c.y, c.y + 22f * U), Offset(c.x - 1.3f * U, c.y), Size(2.6f * U, 22f * U))
                drawCircle(l.c(P.HIERRO, c, pared = true), 1.2f * U, c)
            }
        }
    }

    // ---------------------------------------------------------------- el piso

    /** El piso de tablones, que corren hacia la pared del fondo; de noche, la luna de la ventana en lo de la izquierda. */
    private fun DrawScope.piso(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U
        val r = Rect(0f, s.suelo - 1f * U, s.w, s.h)
        val base = mezcla(P.TABLON, P.PINO_OSC, 0.4f)
        mapaLuzColonos(r, 4f * U) { p -> l.c(base, p, 0.95f, 0.5f, 0.9f) }
        // Las juntas: rectas que salen del punto de fuga.
        var x = s.xc - 64f * U
        while (x < s.w + 120f * U) {
            val a = Offset(x, s.suelo)
            val t = (s.h - s.vy) / (s.suelo - s.vy)
            val b = Offset(s.vx + (x - s.vx) * t, s.h)
            drawLine(l.c(P.RENDIJA, a, 0.95f, 0.5f, 0.6f).copy(alpha = 0.75f), a, b, 0.9f * U)
            drawLine(l.filo(b, 0.14f), a + Offset(1.1f * U, 0f), b + Offset(1.6f * U, 0f), 0.6f * U)
            x += 17f * U
        }
        pinceladas(r, if (l.oscuro) P.AIRE else P.PINO, 5720, 10, U * 1.2f, 0.08f)
        // El zócalo: la sombra donde la pared se junta con el piso.
        drawRect(Brush.verticalGradient(listOf(l.sombra(if (l.oscuro) 0.35f else 0.22f), Color.Transparent), s.suelo - 1f * U, s.suelo + 4f * U), Offset(0f, s.suelo - 1f * U), Size(s.w, 5f * U))
    }

    // ---------------------------------------------------------------- la pared de la ventana

    /** La pared de la ventana en escorzo: de cal en su sombra (de día no le da el sol: entra por ella); de noche, honda. */
    private fun DrawScope.paredVentana(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U
        if (s.xc <= 0f) return
        val pared = Path().apply {
            moveTo(0f, 0f); lineTo(s.xc, 0f); lineTo(s.xc, s.suelo)
            lineTo(0f, s.lateral(s.suelo, 0f)); close()
        }
        clipPath(pared) {
            mapaLuzColonos(Rect(0f, 0f, s.xc, s.h), 4f * U) { p ->
                if (!l.oscuro) mezcla(l.c(P.CAL, p, 0.6f, pared = true), P.SOMBRA, 0.16f)
                else l.noche(P.CAL, s.calido(p, true) * 0.8f, 0.02f)
            }
            // Las tablas, que corren hacia el rincón.
            var y0 = 13f * U
            while (y0 < s.suelo) {
                val a = Offset(s.xc, y0 - 0.5f * U); val b = Offset(0f, s.lateral(y0, 0f) - 0.5f * U)
                drawLine(l.c(P.JUNTA, a, 0.7f, 0.7f).copy(alpha = 0.6f), a, b, 1f * U)
                y0 += 13f * U
            }
            pinceladas(Rect(0f, 0f, s.xc, s.h), if (l.oscuro) P.AIRE else P.CAL_OSC, 5730, 8, U * 1.4f, 0.05f)
        }
        // El rincón: la sombra blanda donde se juntan las dos paredes.
        drawRect(Brush.horizontalGradient(listOf(Color.Transparent, l.sombra(if (l.oscuro) 0.28f else 0.16f)), s.xc - 7f * U, s.xc), Offset(s.xc - 7f * U, 0f), Size(7f * U, s.suelo))
        drawRect(Brush.horizontalGradient(listOf(l.sombra(if (l.oscuro) 0.2f else 0.1f), Color.Transparent), s.xc, s.xc + 6f * U), Offset(s.xc, 0f), Size(6f * U, s.suelo))
    }

    /** Un punto del vano de la ventana: [a] del borde del rincón (0) al de delante (1) y [t] de arriba (0) al alféizar (1). */
    private fun vano(s: SitioLibretaColonos, a: Float, t: Float): Offset {
        // En escorzo, lo de delante se abre más rápido: el medio del vidrio queda más cerca del rincón.
        val x = s.ventanaFondo + (s.ventanaFrente - s.ventanaFondo) * a
        val y0 = s.ventanaArriba + (s.ventanaAbajo - s.ventanaArriba) * t
        return Offset(x, s.lateral(y0, x))
    }

    private fun cuadro(s: SitioLibretaColonos, a0: Float, t0: Float, a1: Float, t1: Float, ext: Float = 0f): Path = Path().apply {
        val p1 = vano(s, a0, t0); val p2 = vano(s, a1, t0); val p3 = vano(s, a1, t1); val p4 = vano(s, a0, t1)
        moveTo(p1.x + ext, p1.y - ext); lineTo(p2.x - ext, p2.y - ext); lineTo(p3.x - ext, p3.y + ext); lineTo(p4.x + ext, p4.y + ext); close()
    }

    /**
     * La ventana: el marco de tablas pintadas de salvia, el campo de fuera en los vidrios (de día: el cielo, el campo, el camino, un
     * árbol joven y el armazón de una casa que se levanta; de noche: el vidrio azul hondo con el campo en plata y la luna), los
     * palillos, el vidrio repuesto con una lata clavada, el derrame del rincón y el alféizar.
     */
    private fun DrawScope.ventana(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U
        if (s.ventanaFondo < 4f * U) return
        val marco = l.c(mezcla(P.SALVIA, P.CAL, 0.25f), vano(s, 0f, 0.5f), 0.8f, 0.6f)
        // El marco por fuera del vano.
        drawPath(cuadro(s, 0f, 0f, 1f, 1f, -4.5f * U), marco)
        drawPath(cuadro(s, 0f, 0f, 1f, 1f, -4.5f * U), mezcla(marco, P.SOMBRA, 0.4f), style = Stroke(0.8f * U))
        val vidrio = cuadro(s, 0f, 0f, 1f, 1f)
        clipPath(vidrio) { fuera(s, l) }
        // El derrame del rincón (el grueso de la pared, que mira hacia aquí): de día, encendido; de noche, con la luna.
        val d1 = vano(s, 0f, 0f); val d2 = vano(s, 0f, 1f)
        val derrame = Path().apply { moveTo(d1.x, d1.y); lineTo(d1.x - 5f * U, d1.y); lineTo(d2.x - 5f * U, d2.y); lineTo(d2.x, d2.y); close() }
        drawPath(derrame, if (!l.oscuro) mezcla(P.CAL, P.SOL, 0.4f) else mezcla(hondoColonos(P.CAL), frioColonos(P.CAL), 0.7f))
        // Los palillos: uno de arriba abajo y dos de lado a lado; el vidrio repuesto con lata, abajo, del lado de delante.
        lata(s, l)
        val palo = mezcla(marco, P.SOL, if (l.oscuro) 0f else 0.1f)
        drawLine(palo, vano(s, 0.42f, 0f), vano(s, 0.42f, 1f), 1.8f * U)
        for (t in listOf(0.34f, 0.67f)) drawLine(palo, vano(s, 0f, t), vano(s, 1f, t), 1.6f * U)
        drawLine(l.filoFrio(vano(s, 0.42f, 0.5f), 0.7f), vano(s, 0.42f, 0f) + Offset(-0.7f * U, 0f), vano(s, 0.42f, 1f) + Offset(-0.7f * U, 0f), 0.5f * U)
        // El alféizar: una tabla que sale, con su cara de arriba (que se ve desde arriba) y su canto.
        val a1 = vano(s, 0f, 1f); val a2 = vano(s, 1f, 1f)
        val alf = Path().apply {
            moveTo(a1.x + 3f * U, a1.y + 4f * U); lineTo(a2.x - 8f * U, a2.y + 4f * U)
            lineTo(a2.x - 12f * U, a2.y + 9f * U); lineTo(a1.x + 3f * U, a1.y + 7.5f * U); close()
        }
        drawPath(alf, l.c(mezcla(P.SALVIA, P.CAL, 0.15f), a1, 1.1f, 0.8f, 0.4f))
        drawLine(if (l.oscuro) l.filoFrio(a1, 0.8f) else l.filo(a1, 0.5f), a1 + Offset(3f * U, 4f * U), a2 + Offset(-8f * U, 4f * U), 0.7f * U)
        drawPath(Path().apply { moveTo(a1.x + 3f * U, a1.y + 7.5f * U); lineTo(a2.x - 12f * U, a2.y + 9f * U); lineTo(a2.x - 12f * U, a2.y + 13f * U); lineTo(a1.x + 3f * U, a1.y + 10f * U); close() },
            l.sombra(if (l.oscuro) 0.4f else 0.22f))
    }

    /** Lo de fuera, en los vidrios. */
    private fun DrawScope.fuera(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U
        val r = Rect(minOf(s.ventanaFrente, 0f) - 2f, 0f, s.ventanaFondo + 2f, s.h * 0.75f)
        val hz = s.vy + 6f * U
        if (!l.oscuro) {
            drawRect(Brush.verticalGradient(listOf(P.CIELO, P.CIELO_BAJO), r.top, hz), r.topLeft, Size(r.width, hz - r.top))
            drawRect(P.CAMPO_LEJOS, Offset(r.left, hz), Size(r.width, 6f * U))
            drawRect(Brush.verticalGradient(listOf(P.CAMPO, mezcla(P.CAMPO, P.HOJA, 0.35f)), hz + 6f * U, r.bottom), Offset(r.left, hz + 6f * U), Size(r.width, r.bottom - hz))
        } else {
            drawRect(Brush.verticalGradient(listOf(P.CIELO_NOCHE, mezcla(P.CIELO_NOCHE, P.CAMPO_NOCHE, 0.5f)), r.top, hz), r.topLeft, Size(r.width, hz - r.top))
            drawRect(mezcla(P.CAMPO_NOCHE, P.CIELO_NOCHE, 0.3f), Offset(r.left, hz), Size(r.width, 6f * U))
            drawRect(Brush.verticalGradient(listOf(P.CAMPO_NOCHE, mezcla(P.CAMPO_NOCHE, P.CIELO_NOCHE, 0.45f)), hz + 6f * U, r.bottom), Offset(r.left, hz + 6f * U), Size(r.width, r.bottom - hz))
        }
        // Los surcos del campo, que se abren hacia aquí.
        val surco = if (l.oscuro) mezcla(P.CAMPO_NOCHE, P.LUNA, 0.25f).copy(alpha = 0.5f) else mezcla(P.CAMPO, P.TABLON, 0.25f).copy(alpha = 0.35f)
        for (k in 0 until 7) {
            val y = hz + (9f + k * k * 2.2f) * U
            drawLine(surco, Offset(r.left, y), Offset(r.right, y + 1.5f * U), (0.5f + 0.12f * k) * U)
        }
        // El camino, que baja desde el horizonte hacia la izquierda.
        val cx = s.ventanaFondo - 14f * U
        val camino = Path().apply {
            moveTo(cx - 1f * U, hz + 6f * U); lineTo(cx + 2f * U, hz + 6f * U); lineTo(cx - 14f * U, r.bottom); lineTo(cx - 44f * U, r.bottom); close()
        }
        drawPath(camino, if (l.oscuro) mezcla(P.CAMPO_NOCHE, P.LUNA, 0.14f) else P.CAMINO)
        // El armazón de la casa que se levanta, en el horizonte: los postes, la viga y las tijeras del techo (sin cruces).
        val ax = s.ventanaFondo - 30f * U
        val madera = if (l.oscuro) P.RECORTE_NOCHE else mezcla(P.MADERA_NUEVA, P.TABLON, 0.25f)
        for (k in 0..3) drawLine(madera, Offset(ax + k * 4f * U, hz + 6f * U), Offset(ax + k * 4f * U, hz - 3f * U), 0.6f * U)
        drawLine(madera, Offset(ax - 1f * U, hz - 3f * U), Offset(ax + 13f * U, hz - 3f * U), 0.6f * U)
        drawPath(Path().apply { moveTo(ax - 1.5f * U, hz - 3f * U); lineTo(ax + 6f * U, hz - 8f * U); lineTo(ax + 13.5f * U, hz - 3f * U) }, madera, style = Stroke(0.6f * U))
        // El árbol joven, más cerca: el tronco fino y la copa redonda.
        val ar = Offset(s.ventanaFondo - 10f * U, hz + 26f * U)
        val tronco = if (l.oscuro) P.RECORTE_NOCHE else P.TABLON
        drawLine(tronco, ar, ar + Offset(0.6f * U, -16f * U), 1.1f * U)
        val copa = if (l.oscuro) mezcla(P.RECORTE_NOCHE, P.CAMPO_NOCHE, 0.25f) else P.HOJA
        drawOval(copa, Offset(ar.x - 6f * U, ar.y - 27f * U), Size(13f * U, 13f * U))
        drawOval(if (l.oscuro) mezcla(copa, P.LUNA, 0.18f) else mezcla(P.HOJA, P.MAIZ, 0.35f), Offset(ar.x - 5f * U, ar.y - 26.5f * U), Size(7f * U, 6f * U))
        if (l.oscuro) {
            // La luna, alta, y su reflejo apenas en el vidrio.
            val lu = Offset(s.ventanaFondo - 22f * U, s.lateral(s.ventanaArriba, s.ventanaFondo - 22f * U) + 9f * U)
            drawCircle(P.LUNA.copy(alpha = 0.22f), 5.5f * U, lu)
            drawCircle(mezcla(P.LUNA, Color.White, 0.3f), 3.2f * U, lu)
        } else {
            // El brillo del vidrio: una veta clara, sesgada.
            drawLine(Color.White.copy(alpha = 0.22f), vano(s, 0.15f, 0.08f), vano(s, 0.55f, 0.45f), 3f * U)
        }
    }

    /** El vidrio repuesto con un trozo de lata clavado (abajo, del lado de delante), con sus clavos y el óxido. */
    private fun DrawScope.lata(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U
        val p = cuadro(s, 0.42f, 0.67f, 1f, 1f)
        val c = vano(s, 0.7f, 0.83f)
        drawPath(p, l.c(P.LATA, c, 0.8f, 0.6f, 0.5f))
        clipPath(p) {
            drawLine(l.c(P.LATA_LUZ, c, 0.9f).copy(alpha = 0.5f), vano(s, 0.42f, 0.75f), vano(s, 1f, 0.9f), 1.2f * U)
            drawRect(Brush.verticalGradient(listOf(P.OXIDO.copy(alpha = 0.4f), Color.Transparent), c.y - 6f * U, c.y + 14f * U), Offset(c.x - 4f * U, c.y - 6f * U), Size(5f * U, 20f * U))
        }
        for (k in 0..3) drawCircle(l.c(P.HIERRO, c), 0.8f * U, vano(s, if (k % 2 == 0) 0.48f else 0.92f, if (k < 2) 0.72f else 0.95f))
    }

    // ---------------------------------------------------------------- el listón, las mazorcas y la gaceta

    /** El listón de madera vieja que cruza arriba por las dos paredes, con sus tirafondos, y la sombra que deja en la cal. */
    private fun DrawScope.liston(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U
        val a = s.listonArriba; val b = s.listonAbajo
        val madera = P.TABLON
        // En la pared del fondo.
        drawRect(Brush.verticalGradient(listOf(l.sombra(if (l.oscuro) 0.4f else 0.24f), Color.Transparent), b, b + 4f * U), Offset(s.xc, b), Size(s.w - s.xc, 4f * U))
        drawRect(Brush.horizontalGradient(listOf(l.c(madera, Offset(s.xc, b), 1.1f), l.c(madera, Offset((s.xc + s.w) / 2f, b), 1.1f), l.c(madera, Offset(s.w, b), 1.1f)), s.xc, s.w),
            Offset(s.xc, a), Size(s.w - s.xc, b - a))
        drawLine(l.filo(Offset(s.xc, a), 0.5f), Offset(s.xc, a + 0.4f * U), Offset(s.w, a + 0.4f * U), 0.7f * U)
        pinceladas(Rect(s.xc, a, s.w, b), P.RENDIJA, 5740, 10, U * 0.6f, 0.25f)
        // En la pared de la ventana, en escorzo (sube y se va por arriba).
        if (s.xc > 0f) {
            val lado = Path().apply {
                moveTo(s.xc, a); lineTo(s.xc, b); lineTo(0f, s.lateral(b, 0f)); lineTo(0f, s.lateral(a, 0f)); close()
            }
            drawPath(lado, l.c(mezcla(madera, P.SOMBRA, 0.12f), Offset(s.xc / 2f, a), 0.9f, 0.7f))
        }
        // Los tirafondos, con su arandela.
        var x = s.xc + 30f * U
        while (x < s.w - 6f * U) {
            val c = Offset(x, (a + b) / 2f)
            drawCircle(l.c(P.LATA, c, 1f), 2f * U, c)
            drawCircle(l.c(P.HIERRO, c, 1f), 1.2f * U, c)
            drawCircle(l.filo(c, 0.5f), 0.5f * U, c + Offset(-0.5f * U, -0.5f * U))
            x += 78f * U
        }
    }

    /**
     * La ristra de mazorcas colgada del listón junto al rincón: el cordel y tres mazorcas (dos amarillas y una roja) que cuelgan del
     * nudo con la chala doblada hacia arriba, trenzada en él; de día, al sol de la ventana por la izquierda; de noche, la luna por ese
     * lado y la sombra hacia el otro.
     */
    private fun DrawScope.mazorcas(s: SitioLibretaColonos, l: LuzLibretaColonos, c: Offset) {
        val U = s.U
        val nudo = c + Offset(0f, 6f * U)
        drawLine(l.c(P.CUERDA, c), c, nudo, 1f * U)
        val d = if (l.oscuro) Offset(-1.2f * U, 1.6f * U) else Offset(2.6f * U, 1.8f * U)
        val datos = listOf(-17f to P.MAIZ, 15f to mezcla(P.LADRILLO, P.MAIZ, 0.22f), -2f to mezcla(P.MAIZ, P.OXIDO, 0.12f))
        for ((giro, color) in datos) rotate(giro, nudo) {
            val cuerpo = Rect(nudo.x - 3.3f * U, nudo.y + 8f * U, nudo.x + 3.3f * U, nudo.y + 28f * U)
            val esquina = CornerRadius(3.3f * U, 4.5f * U)
            drawRoundRect(l.sombra(if (l.oscuro) 0.3f else 0.2f), cuerpo.topLeft + d, cuerpo.size, esquina)
            val luz = l.c(color, cuerpo.center, 1.05f, 0.8f, 0.6f)
            drawRoundRect(luz, cuerpo.topLeft, cuerpo.size, esquina)
            // El lado de la sombra (de día, la derecha) y los granos: hileras de puntos.
            val lado = if (l.oscuro) Rect(cuerpo.left, cuerpo.top, cuerpo.center.x, cuerpo.bottom) else Rect(cuerpo.center.x + 0.6f * U, cuerpo.top, cuerpo.right, cuerpo.bottom)
            drawRoundRect(mezcla(luz, if (l.oscuro) P.AIRE else P.SOMBRA, 0.35f).copy(alpha = 0.7f), lado.topLeft, lado.size, CornerRadius(2f * U, 4f * U))
            for (f in 0 until 6) for (q in 0..2) {
                drawCircle(mezcla(luz, P.TABLON, 0.3f + 0.1f * q).copy(alpha = 0.5f), 0.6f * U, Offset(cuerpo.left + (1.4f + q * 1.9f) * U, cuerpo.top + (2.5f + f * 3.1f) * U))
            }
            drawLine(if (l.oscuro) l.filoFrio(cuerpo.centerLeft, 0.6f) else l.filo(cuerpo.centerLeft, 0.6f), Offset(cuerpo.left + 0.8f * U, cuerpo.top + 3f * U), Offset(cuerpo.left + 0.8f * U, cuerpo.bottom - 3f * U), 0.8f * U)
            // La chala: dos hojas angostas que suben del pico de la mazorca al nudo.
            val chala = l.c(mezcla(P.CAMINO, P.GACETA, 0.3f), cuerpo.topCenter, 1.1f, 0.8f)
            for (q in -1..1 step 2) {
                drawPath(Path().apply {
                    moveTo(nudo.x + q * 2.8f * U, cuerpo.top + 1.5f * U); quadraticTo(nudo.x + q * 4.2f * U, nudo.y + 4f * U, nudo.x + q * 0.4f * U, nudo.y)
                    lineTo(nudo.x + q * 1.2f * U, nudo.y + 0.5f * U); quadraticTo(nudo.x + q * 1.6f * U, nudo.y + 5f * U, nudo.x, cuerpo.top + 1f * U); close()
                }, if (q < 0) chala else mezcla(chala, P.SOMBRA, 0.2f))
            }
        }
        drawCircle(l.c(P.CUERDA, nudo), 1.7f * U, nudo)
        drawCircle(l.filo(nudo, 0.4f), 0.6f * U, nudo + Offset(-0.5f * U, -0.5f * U))
    }

    /**
     * La gaceta clavada en la pared con dos tachuelas: un pliego amarillento, un poco torcido, con los titulares en bloques (sin
     * letras), las columnas en rayas grises, un grabado de surcos y la esquina de abajo levantada. De día, en la mancha del sol.
     */
    private fun DrawScope.gaceta(s: SitioLibretaColonos, l: LuzLibretaColonos, r: Rect) {
        val U = s.U
        val papel = l.c(mezcla(P.GACETA, P.MANILA, 0.2f), r.center, 1.05f, 0.8f, 0.3f)
        val sol = if (l.oscuro) 0f else s.mancha(r.center, false)
        val cara = mezcla(papel, P.SOL, 0.45f * sol)
        val tinta = mezcla(cara, P.TINTA, 0.72f)
        val gris = mezcla(cara, P.TINTA, 0.32f)
        rotate(-2.5f, r.center) {
            val d = if (l.oscuro) Offset(-1.6f * U, 2.2f * U) else Offset(2.4f * U, 2.6f * U)
            drawRect(l.sombra(if (l.oscuro) 0.4f else 0.2f), r.topLeft + d, r.size)
            drawRect(l.sombra(if (l.oscuro) 0.2f else 0.1f), r.topLeft + d * 1.6f, r.size)
            drawRect(cara, r.topLeft, r.size)
            val x0 = r.left + 2.5f * U; val x1 = r.right - 2.5f * U
            // La cabecera: un bloque y una raya doble (sin letras).
            drawRect(tinta, Offset(x0 + 3f * U, r.top + 3f * U), Size(x1 - x0 - 6f * U, 3.2f * U))
            drawLine(tinta, Offset(x0, r.top + 8f * U), Offset(x1, r.top + 8f * U), 0.5f * U)
            drawLine(tinta, Offset(x0, r.top + 9.2f * U), Offset(x1, r.top + 9.2f * U), 0.3f * U)
            // El titular en bloques y el grabado de surcos.
            drawRect(tinta.copy(alpha = 0.85f), Offset(x0, r.top + 11.5f * U), Size((x1 - x0) * 0.82f, 2.2f * U))
            val g = Rect(x0, r.top + 16f * U, x0 + (x1 - x0) * 0.55f, r.top + 28f * U)
            drawRect(gris.copy(alpha = 0.5f), g.topLeft, g.size)
            for (k in 0 until 6) drawLine(tinta.copy(alpha = 0.55f), Offset(g.left, g.top + (3f + k * 1.6f) * U), Offset(g.right, g.top + (2f + k * 1.8f) * U), 0.35f * U)
            // Las columnas: rayas grises de largo desparejo.
            val colX = listOf(g.right + 2f * U to x1, x0 to (x0 + x1) / 2f - 1f * U, (x0 + x1) / 2f + 1f * U to x1)
            for ((k, c) in colX.withIndex()) {
                val y0 = if (k == 0) g.top else g.bottom + 2.5f * U
                val y1 = if (k == 0) g.bottom else r.bottom - 3f * U
                var y = y0 + 0.8f * U; var n = 0
                while (y < y1) {
                    val largo = if (n % 6 == 5) 0.55f else 1f
                    drawLine(gris, Offset(c.first, y), Offset(c.first + (c.second - c.first) * largo, y), 0.4f * U)
                    y += 1.55f * U; n++
                }
            }
            // La esquina de abajo a la derecha, levantada: el revés del papel y su sombra.
            val e = Offset(r.right, r.bottom)
            drawPath(Path().apply { moveTo(e.x - 7f * U, e.y); lineTo(e.x, e.y - 6f * U); lineTo(e.x, e.y); close() }, l.sombra(if (l.oscuro) 0.5f else 0.25f))
            drawPath(Path().apply { moveTo(e.x - 7f * U, e.y); lineTo(e.x, e.y - 6f * U); lineTo(e.x - 4.5f * U, e.y - 5f * U); close() }, mezcla(cara, P.MANILA, 0.4f))
            drawLine(l.filo(r.topLeft, 0.5f), r.topLeft + Offset(0f, 0.3f * U), Offset(r.right, r.top + 0.3f * U), 0.5f * U)
            // Las tachuelas.
            for (x in listOf(r.left + 3.5f * U, r.right - 3.5f * U)) {
                val c = Offset(x, r.top + 3f * U)
                drawCircle(l.sombra(0.3f), 1.6f * U, c + Offset(0.6f * U, 0.8f * U))
                drawCircle(l.c(P.LATON, c, 1.1f), 1.5f * U, c)
                drawCircle(l.filo(c, 0.8f), 0.5f * U, c + Offset(-0.4f * U, -0.4f * U))
            }
        }
    }
}

/** El cordel suelto del rincón: un trazo redondo de cordel con su sombra. */
internal fun DrawScope.cordelColonos(p: Path, color: Color, sombra: Color, ancho: Float, d: Offset) {
    drawPath(Path().apply { addPath(p, d) }, sombra, style = Stroke(ancho, cap = StrokeCap.Round))
    drawPath(p, color, style = Stroke(ancho, cap = StrokeCap.Round))
}
