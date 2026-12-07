package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.CornerRadius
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
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaColonos as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas

/**
 * El pupitre del registro de Colonos, hecho por el carpintero del pueblo con tablas rescatadas: la repisa de arriba con el frasco de
 * los lápices y el quinqué, el tablero inclinado de cuatro tablas con su listón de tope, el faldón pintado de azul marino con el
 * cajón (el tirador de cuchara doblada y el parche de lata), las patas, el fardo de gacetas viejas entre ellas y la alcuza al pie.
 * Todo va en la imagen guardada; [delante] pone, después del cuaderno, el lápiz de carpintero en el listón de tope.
 */
internal object PupitreLibretaColonos {

    fun DrawScope.pupitre(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        debajo(s, l)
        fardo(s, l)
        tablero(s, l)
        repisa(s, l)
        frente(s, l)
        frasco(s, l)
        quinque(s, l)
        alcuza(s, l)
    }

    fun DrawScope.delante(s: SitioLibretaColonos, l: LuzLibretaColonos) = lapiz(s, l)

    // ---------------------------------------------------------------- lo de debajo y detrás

    /** Las patas de atrás, la sombra del pupitre en la pared y en el piso, y el travesaño de abajo. */
    private fun DrawScope.debajo(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U
        // La sombra blanda que el pupitre deja en la pared (a la derecha y abajo de día; de noche, todo lo de debajo).
        val d = if (l.oscuro) 0f else 9f * U
        drawRect(Brush.horizontalGradient(listOf(l.sombra(if (l.oscuro) 0.3f else 0.2f), Color.Transparent), s.repisaDer, s.repisaDer + 12f * U + d),
            Offset(s.repisaDer, s.repisaFrente), Size(12f * U + d, s.suelo - s.repisaFrente))
        val bajo = Rect(s.repisaIzq, s.faldonPie - 4f * U, s.repisaDer + d * 0.6f, s.suelo)
        drawRect(Brush.verticalGradient(listOf(l.sombra(if (l.oscuro) 0.6f else 0.42f), l.sombra(if (l.oscuro) 0.4f else 0.2f)), bajo.top, bajo.bottom), bajo.topLeft, bajo.size)
        // En el piso, la sombra de debajo, más honda junto a la pared.
        val piso = Path().apply {
            moveTo(s.repisaIzq, s.suelo); lineTo(s.repisaDer + d, s.suelo); lineTo(s.xR + d * 1.4f, s.pataPie); lineTo(s.xL, s.pataPie); close()
        }
        drawPath(piso, Brush.verticalGradient(listOf(l.sombra(if (l.oscuro) 0.5f else 0.34f), l.sombra(if (l.oscuro) 0.25f else 0.12f)), s.suelo, s.pataPie))
        // Las patas de atrás, contra la pared.
        for (x in listOf(s.repisaIzq, s.repisaDer - 7f * U)) {
            val c = l.c(P.PINO_OSC, Offset(x, s.suelo - 8f * U), 0.7f, 0.4f, 0.3f)
            drawRect(mezcla(c, P.SOMBRA, 0.25f), Offset(x, s.faldonPie - 6f * U), Size(7f * U, s.suelo - s.faldonPie + 5f * U))
        }
    }

    /**
     * El fardo de gacetas viejas, en el piso entre las patas: el canto de los pliegos en rayas desparejas, de papeles de distinto
     * tono, atado en cruz con cordel; en la sombra del pupitre, con la luz de la ventana de día y la luna de noche por la izquierda.
     */
    private fun DrawScope.fardo(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U; val r = s.fardo
        val arriba = Rect(r.left + 3f * U, r.top, r.right + 2f * U, r.top + 4f * U)
        val frente = Rect(r.left, r.top + 4f * U, r.right, r.bottom)
        fun c(x: Color, p: Offset, ks: Float) = mezcla(l.c(x, p, ks, 0.35f, 0.8f), P.SOMBRA, if (l.oscuro) 0f else 0.18f)
        drawRect(l.sombra(if (l.oscuro) 0.5f else 0.3f), Offset(r.left + 2f * U, r.bottom - 1f * U), Size(r.width + 4f * U, 3f * U))
        drawPath(Path().apply {
            moveTo(arriba.left, arriba.top); lineTo(arriba.right, arriba.top); lineTo(frente.right, frente.top); lineTo(frente.left, frente.top); close()
        }, c(mezcla(P.GACETA, P.MANILA, 0.3f), arriba.center, 0.95f))
        drawRect(Brush.horizontalGradient(listOf(c(P.GACETA, frente.centerLeft, 0.8f), c(P.GACETA, frente.centerRight, 0.8f)), frente.left, frente.right), frente.topLeft, frente.size)
        // Los cantos de los pliegos: rayas de distinto papel y largo.
        var y = frente.top + 1.2f * U; var k = 0
        val papeles = listOf(P.MANILA, P.ESTRAZA, P.GACETA, P.PAPEL_AZUL)
        while (y < frente.bottom - 0.8f * U) {
            val col = c(papeles[(azar(5750, k) * 4).toInt().coerceIn(0, 3)], frente.center, 0.8f)
            val sale = (azar(5751, k) - 0.5f) * 3f * U
            drawLine(col, Offset(frente.left + sale.coerceAtLeast(0f), y), Offset(frente.right + sale, y), 1.1f * U)
            drawLine(mezcla(col, P.TINTA, 0.35f).copy(alpha = 0.5f), Offset(frente.left, y + 0.7f * U), Offset(frente.right, y + 0.7f * U), 0.3f * U)
            y += 1.7f * U; k++
        }
        // El cordel, en cruz, con su nudo arriba.
        val cord = c(P.CUERDA, frente.center, 1f)
        val mx = r.center.x + 4f * U
        drawLine(cord, Offset(mx, arriba.top), Offset(mx - 1f * U, frente.bottom), 1.2f * U)
        drawLine(cord, Offset(frente.left, frente.center.y + 1f * U), Offset(frente.right, frente.center.y), 1.2f * U)
        drawCircle(cord, 1.8f * U, Offset(mx + 1f * U, arriba.center.y))
        drawLine(l.filoFrio(frente.centerLeft, 0.6f), Offset(frente.left + 0.3f * U, frente.top), Offset(frente.left + 0.3f * U, frente.bottom), 0.6f * U)
    }

    // ---------------------------------------------------------------- el tablero inclinado

    /** Las cuatro tablas del tablero, de atrás adelante: pino, pino más claro, una con restos de azul marino, pino viejo. */
    private val TABLAS = listOf(P.PINO, mezcla(P.PINO, P.PINO_LUZ, 0.45f), mezcla(P.PINO, P.MARINO, 0.16f), mezcla(P.PINO, P.PINO_OSC, 0.3f))

    private fun DrawScope.tablero(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U
        val ai = s.tab(0f, 0f); val ad = s.tab(1f, 0f); val bd = s.tab(1f, 1f); val bi = s.tab(0f, 1f)
        val forma = Path().apply { moveTo(ai.x, ai.y); lineTo(ad.x, ad.y); lineTo(bd.x, bd.y); lineTo(bi.x, bi.y); close() }
        val caja = Rect(bi.x, ai.y, bd.x, bd.y)
        clipPath(forma) {
            mapaLuzColonos(caja, 3f * U) { p ->
                val v = ((p.y - s.tableroAtras) / (s.topeArriba - s.tableroAtras)).coerceIn(0f, 0.999f)
                l.c(TABLAS[(v * 4).toInt()], p, 1.12f, km = 0.45f)
            }
            pinceladas(caja, if (l.oscuro) P.AIRE else P.PINO_OSC, 5760, 18, U * 0.9f, if (l.oscuro) 0.06f else 0.08f)
            // La veta: rayas finas a lo largo de cada tabla, desparejas.
            for (k in 0 until 24) {
                val v = (k + 0.5f) / 24f + 0.01f * azar(5761, k)
                val a0 = 0.05f + 0.4f * azar(5762, k); val a1 = a0 + 0.2f + 0.4f * azar(5763, k)
                val p0 = s.tab(a0, v); val p1 = s.tab(a1.coerceAtMost(1f), v)
                drawLine(l.c(P.PINO_OSC, p0, 1f).copy(alpha = 0.35f), p0, p1, 0.4f * U)
            }
            // Las juntas entre tablas, con su filo.
            for (k in 1..3) {
                val v = k / 4f
                val p0 = s.tab(0f, v); val p1 = s.tab(1f, v)
                drawLine(l.c(P.RENDIJA, p0, 0.8f).copy(alpha = 0.8f), p0, p1, 0.9f * U)
                drawLine(l.filo(p0, 0.25f), p0 + Offset(0f, 1f * U), p1 + Offset(0f, 1f * U), 0.5f * U)
            }
        }
        // El canto izquierdo del tablero, con el filo de la ventana (de noche, de la luna).
        drawLine(if (l.oscuro) l.filoFrio(bi, 0.6f) else l.filo(bi, 0.45f), ai, bi, 0.8f * U)
        // El listón de tope: su cara de arriba (encendida) y su frente.
        val top = Rect(s.xL - 1f * U, s.topeArriba, s.xR + 1f * U, s.topeFrente)
        drawRect(Brush.horizontalGradient(listOf(l.c(P.PINO_LUZ, top.centerLeft, 1.15f), l.c(P.PINO_LUZ, top.center, 1.15f), l.c(P.PINO_LUZ, top.centerRight, 1.15f)), top.left, top.right), top.topLeft, top.size)
        val fr = Rect(top.left, s.topeFrente, top.right, s.canto)
        drawRect(Brush.horizontalGradient(listOf(l.c(P.PINO, fr.centerLeft, 0.85f, 0.55f), l.c(P.PINO, fr.center, 0.85f, 0.55f), l.c(P.PINO, fr.centerRight, 0.85f, 0.55f)), fr.left, fr.right), fr.topLeft, fr.size)
        drawLine(l.filo(top.centerLeft, 0.5f), Offset(top.left, top.top + 0.3f * U), Offset(top.right, top.top + 0.3f * U), 0.6f * U)
        drawLine(l.sombra(0.3f), Offset(fr.left, fr.top + 0.3f * U), Offset(fr.right, fr.top + 0.3f * U), 0.5f * U)
        // El gastado del listón donde se apoya el cuaderno: más claro.
        drawRect(mezcla(l.c(P.PINO_LUZ, top.center, 1.2f), P.CAL, 0.2f).copy(alpha = 0.5f), Offset(s.apoyoBI.x + 10f * U, top.top + 0.8f * U), Size(s.apoyoBD.x - s.apoyoBI.x - 20f * U, 1.4f * U))
    }

    /** La repisa de arriba del pupitre, contra la pared: su cara de arriba y su frente. */
    private fun DrawScope.repisa(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U
        val r = Rect(s.repisaIzq - 3f * U, s.repisaArriba, s.repisaDer + 3f * U, s.repisaFrente)
        drawRect(Brush.horizontalGradient(listOf(l.c(P.PINO_LUZ, r.centerLeft, 1.12f), l.c(P.PINO_LUZ, r.center, 1.12f), l.c(P.PINO_LUZ, r.centerRight, 1.12f)), r.left, r.right), r.topLeft, r.size)
        val fr = Rect(r.left, s.repisaFrente, r.right, s.tableroAtras)
        drawRect(Brush.horizontalGradient(listOf(l.c(P.PINO, fr.centerLeft, 0.85f, 0.5f), l.c(P.PINO, fr.center, 0.85f, 0.5f), l.c(P.PINO, fr.centerRight, 0.85f, 0.5f)), fr.left, fr.right), fr.topLeft, fr.size)
        drawLine(l.filo(r.centerLeft, 0.55f), Offset(r.left, r.top + 0.3f * U), Offset(r.right, r.top + 0.3f * U), 0.6f * U)
        drawLine(l.sombra(0.35f), Offset(fr.left, fr.bottom - 0.4f * U), Offset(fr.right, fr.bottom - 0.4f * U), 0.8f * U)
        for (x in listOf(fr.left + 5f * U, fr.right - 5f * U)) drawCircle(l.c(P.HIERRO, Offset(x, fr.center.y), 0.9f), 0.8f * U, Offset(x, fr.center.y))
    }

    // ---------------------------------------------------------------- el frente

    /** El canto del tablero, el faldón de azul marino con el cajón y las patas de delante. */
    private fun DrawScope.frente(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U
        val canto = Rect(s.xL - 1f * U, s.canto, s.xR + 1f * U, s.faldon)
        drawRect(Brush.horizontalGradient(listOf(l.c(P.PINO_OSC, canto.centerLeft, 0.9f, 0.4f), l.c(P.PINO_OSC, canto.centerRight, 0.9f, 0.4f)), canto.left, canto.right), canto.topLeft, canto.size)
        // El faldón: una tabla rescatada con su azul marino gastado (asoma el pino) y la sombra del tablero arriba.
        val f = Rect(s.xL, s.faldon, s.xR, s.faldonPie)
        val azul = mezcla(P.MARINO, P.CAL, 0.12f)
        drawRect(Brush.horizontalGradient(listOf(l.c(azul, f.centerLeft, 0.85f, 0.35f, 0.5f), l.c(azul, f.center, 0.85f, 0.35f, 0.3f), l.c(azul, f.centerRight, 0.85f, 0.35f)), f.left, f.right), f.topLeft, f.size)
        // Donde la pintura se gastó asoma el pino, en rayas a lo largo de la veta (más en las orillas y abajo).
        for (k in 0 until 22) {
            val y = f.top + f.height * (0.08f + 0.9f * azar(5770, k))
            val x0 = f.left + f.width * azar(5771, k) * 0.9f
            val largo = (6f + 30f * azar(5772, k) * azar(5773, k)) * U
            drawLine(l.c(P.PINO, Offset(x0, y), 0.9f, 0.35f).copy(alpha = 0.35f + 0.25f * azar(5774, k)), Offset(x0, y), Offset((x0 + largo).coerceAtMost(f.right), y + 0.3f * U), (0.6f + 0.8f * azar(5775, k)) * U)
        }
        drawRect(Brush.verticalGradient(listOf(l.sombra(if (l.oscuro) 0.45f else 0.3f), Color.Transparent), f.top, f.top + 6f * U), f.topLeft, Size(f.width, 6f * U))
        // El cajón de pino con su rendija, el parche de lata y el tirador de cuchara doblada.
        val cw = (f.width * 0.42f).coerceAtMost(96f * U)
        val cj = Rect(f.center.x - cw / 2f, f.top + 4f * U, f.center.x + cw / 2f, f.bottom - 4f * U)
        drawRect(l.c(P.RENDIJA, cj.center, 0.8f, 0.3f), cj.inflate(1f * U).topLeft, cj.inflate(1f * U).size)
        drawRect(Brush.horizontalGradient(listOf(l.c(P.PINO, cj.centerLeft, 0.9f, 0.4f, 0.4f), l.c(P.PINO, cj.centerRight, 0.9f, 0.4f)), cj.left, cj.right), cj.topLeft, cj.size)
        drawLine(l.filo(cj.topLeft, 0.35f), cj.topLeft + Offset(0f, 0.3f * U), cj.topRight + Offset(0f, 0.3f * U), 0.5f * U)
        val parche = Rect(cj.right - 15f * U, cj.top + 2f * U, cj.right - 3f * U, cj.top + 11f * U)
        drawRect(l.c(P.LATA, parche.center, 1f, 0.4f), parche.topLeft, parche.size)
        drawRect(Brush.verticalGradient(listOf(P.OXIDO.copy(alpha = 0.35f), Color.Transparent), parche.top, parche.bottom), parche.topLeft, parche.size)
        for (p in listOf(parche.topLeft, parche.topRight, parche.bottomLeft, parche.bottomRight)) drawCircle(l.c(P.HIERRO, p, 0.9f), 0.6f * U, p + Offset(if (p.x < parche.center.x) 1.2f * U else -1.2f * U, if (p.y < parche.center.y) 1.2f * U else -1.2f * U))
        val t = Offset(cj.center.x, cj.center.y + 1f * U)
        val cuchara = l.c(P.LATA, t, 1f, 0.4f)
        drawLine(l.sombra(0.35f), t + Offset(-7f * U, 2.2f * U), t + Offset(7f * U, 2.2f * U), 1.6f * U, cap = StrokeCap.Round)
        drawPath(Path().apply { moveTo(t.x - 8f * U, t.y - 1f * U); quadraticTo(t.x, t.y + 4f * U, t.x + 8f * U, t.y - 1f * U) }, cuchara, style = Stroke(1.4f * U, cap = StrokeCap.Round))
        drawOval(cuchara, Offset(t.x + 6.5f * U, t.y - 3.2f * U), Size(4.4f * U, 3f * U))
        drawLine(l.filo(t, 0.6f), t + Offset(-6f * U, 0.2f * U), t + Offset(-1f * U, 1.6f * U), 0.5f * U)
        // Las patas de delante: listones de pino con su canto de luz y su sombra en el piso.
        for ((k, x) in listOf(s.xL, s.xR - 10f * U).withIndex()) {
            val r = Rect(x, f.bottom, x + 10f * U, s.pataPie)
            drawOval(l.sombra(if (l.oscuro) 0.55f else 0.4f), Offset(r.left - 2f * U, r.bottom - 2f * U), Size(r.width + 7f * U, 4f * U))
            drawRect(Brush.verticalGradient(listOf(l.c(P.PINO, r.topCenter, 0.85f, 0.3f, 0.6f), l.c(P.PINO, r.bottomCenter, 0.75f, 0.3f, 0.6f)), r.top, r.bottom), r.topLeft, r.size)
            drawRect(l.sombra(if (l.oscuro) 0.4f else 0.22f), Offset(r.right - 3f * U, r.top), Size(3f * U, r.height))
            drawLine(if (l.oscuro) l.filoFrio(r.centerLeft, 0.55f) else l.filo(r.centerLeft, 0.45f), r.topLeft + Offset(0.4f * U, 0f), r.bottomLeft + Offset(0.4f * U, 0f), 0.7f * U)
            if (k == 0) drawRect(Brush.verticalGradient(listOf(l.sombra(if (l.oscuro) 0.4f else 0.3f), Color.Transparent), r.top, r.top + 5f * U), r.topLeft, Size(r.width, 5f * U))
        }
        // El travesaño de abajo, entre las patas.
        val tr = Rect(s.xL + 10f * U, 241f * U, s.xR - 10f * U, 245.5f * U)
        drawRect(Brush.horizontalGradient(listOf(l.c(P.PINO_OSC, tr.centerLeft, 0.85f, 0.3f, 0.6f), l.c(P.PINO_OSC, tr.centerRight, 0.85f, 0.3f)), tr.left, tr.right), tr.topLeft, tr.size)
        drawLine(l.filo(tr.centerLeft, 0.3f), tr.topLeft, tr.topRight, 0.5f * U)
        drawRect(l.sombra(if (l.oscuro) 0.4f else 0.25f), Offset(tr.left, tr.bottom), Size(tr.width, 2f * U))
    }

    // ---------------------------------------------------------------- en la repisa y al pie

    /**
     * El frasco de conserva de los lápices, en la repisa a la izquierda: el vidrio con su boca, tres lápices y una pluma de gallina;
     * de día, el brillo de la ventana a su izquierda; de noche, el del quinqué a su derecha.
     */
    private fun DrawScope.frasco(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U; val b = s.frasco
        val r = Rect(b.x - 6.5f * U, b.y - 17f * U, b.x + 6.5f * U, b.y)
        // La sombra en la pared y en la repisa (de día a la derecha; de noche a la izquierda).
        val d = if (l.oscuro) -1f else 1f
        drawOval(l.sombra(if (l.oscuro) 0.4f else 0.25f), Offset(r.left + d * 4f * U, r.bottom - 3f * U), Size(r.width + 2f * U, 4f * U))
        drawRoundRect(l.sombra(if (l.oscuro) 0.28f else 0.14f), Offset(r.left + d * 5f * U, r.top + 2f * U), Size(r.width, r.height - 3f * U), CornerRadius(3f * U))
        // Los lápices y la pluma, por detrás del vidrio.
        val lapices = listOf(Triple(-3f, -14f, P.MAIZ), Triple(1.5f, -6f, P.LADRILLO), Triple(4f, 10f, mezcla(P.PINO_LUZ, P.CAL, 0.2f)))
        for ((dx, giro, col) in lapices) {
            val p0 = Offset(b.x + dx * U, b.y - 2f * U)
            val rad = Math.toRadians(giro.toDouble())
            val p1 = p0 + Offset((kotlin.math.sin(rad) * 27f * U).toFloat(), -(kotlin.math.cos(rad) * 27f * U).toFloat())
            drawLine(l.c(col, p1, 1.05f), p0, p1, 2f * U)
            drawLine(l.c(P.PINO_LUZ, p1, 1.05f), p1, p1 + (p1 - p0) * (3f / 27f), 1.6f * U)
        }
        val pluma = Path().apply {
            moveTo(b.x - 1f * U, b.y - 3f * U); quadraticTo(b.x - 9f * U, b.y - 24f * U, b.x - 15f * U, b.y - 37f * U)
            quadraticTo(b.x - 4f * U, b.y - 28f * U, b.x + 1f * U, b.y - 3f * U); close()
        }
        val plumaC = l.c(mezcla(P.GACETA, P.ESTRAZA, 0.35f), Offset(b.x - 8f * U, b.y - 24f * U), 1.05f)
        drawPath(pluma, plumaC)
        drawPath(Path().apply { moveTo(b.x - 0.5f * U, b.y - 3f * U); quadraticTo(b.x - 6f * U, b.y - 24f * U, b.x - 15f * U, b.y - 37f * U) }, mezcla(plumaC, P.TINTA, 0.4f), style = Stroke(0.4f * U))
        drawPath(Path().apply { moveTo(b.x - 11f * U, b.y - 31f * U); quadraticTo(b.x - 13.5f * U, b.y - 35f * U, b.x - 15f * U, b.y - 37f * U); lineTo(b.x - 10f * U, b.y - 33f * U); close() }, mezcla(plumaC, P.TABLON, 0.55f))
        // El vidrio: casi transparente, con su boca de rosca y los brillos.
        val vidrio = l.c(P.VIDRIO, r.center, 1f)
        drawRoundRect(vidrio.copy(alpha = 0.32f), r.topLeft, r.size, CornerRadius(3f * U))
        drawRoundRect(mezcla(vidrio, P.SOMBRA, 0.3f).copy(alpha = 0.6f), r.topLeft, r.size, CornerRadius(3f * U), style = Stroke(0.6f * U))
        drawRect(l.c(P.VIDRIO, r.topCenter, 1.1f).copy(alpha = 0.7f), Offset(r.left + 1f * U, r.top - 1.5f * U), Size(r.width - 2f * U, 2.5f * U))
        val lado = if (l.oscuro) r.right - 3f * U else r.left + 1.6f * U
        val brillo = if (l.oscuro) P.QUINQUE.copy(alpha = (0.9f * s.calido(r.centerRight)).coerceIn(0f, 1f)) else P.SOL.copy(alpha = 0.75f)
        drawLine(brillo, Offset(lado, r.top + 3f * U), Offset(lado, r.bottom - 3f * U), 1f * U)
        if (l.oscuro) drawLine(l.filoFrio(r.centerLeft, 0.5f), Offset(r.left + 1f * U, r.top + 4f * U), Offset(r.left + 1f * U, r.bottom - 4f * U), 0.6f * U)
    }

    /**
     * El quinqué de hojalata esmaltada del Ideario, en la punta derecha de la repisa: el pie, el depósito, el quemador de latón con su
     * perilla y el tubo de vidrio. De noche, la llama encendida: su resplandor en el vidrio, el depósito alumbrado desde arriba.
     */
    private fun DrawScope.quinque(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U; val b = s.quinque
        val esmalte = P.ESMALTE
        fun col(c: Color, p: Offset, ks: Float = 1f) = if (!l.oscuro) l.c(c, p, ks) else l.noche(c, 0.55f + 0.4f * ((b.y - p.y) / (26f * U)).coerceIn(0f, 1f), 0.1f)
        // La sombra en la pared (de día, a la derecha) y en la repisa.
        if (!l.oscuro) drawRoundRect(l.sombra(0.14f), Offset(b.x - 4f * U, b.y - 40f * U), Size(16f * U, 38f * U), CornerRadius(6f * U))
        drawOval(l.sombra(if (l.oscuro) 0.5f else 0.3f), Offset(b.x - 10f * U, b.y - 2.5f * U), Size(22f * U, 4f * U))
        // El pie y el depósito.
        drawPath(Path().apply { moveTo(b.x - 9f * U, b.y); lineTo(b.x + 9f * U, b.y); lineTo(b.x + 3.5f * U, b.y - 5f * U); lineTo(b.x - 3.5f * U, b.y - 5f * U); close() }, col(esmalte, Offset(b.x, b.y - 2f * U)))
        drawLine(col(P.LATA_LUZ, b, 1.2f), Offset(b.x - 9f * U, b.y - 0.4f * U), Offset(b.x + 9f * U, b.y - 0.4f * U), 0.7f * U)
        val dep = Rect(b.x - 9f * U, b.y - 18f * U, b.x + 9f * U, b.y - 5f * U)
        drawOval(Brush.verticalGradient(listOf(col(esmalte, dep.topCenter, 1.2f), col(esmalte, dep.center), col(mezcla(esmalte, P.SOMBRA, 0.3f), dep.bottomCenter, 0.8f)), dep.top, dep.bottom), dep.topLeft, dep.size)
        drawOval(if (l.oscuro) P.QUINQUE.copy(alpha = 0.55f) else P.SOL.copy(alpha = 0.5f), Offset(dep.left + 3f * U, dep.top + 1.5f * U), Size(dep.width * 0.5f, 2.5f * U))
        // El quemador de latón, la perilla de la mecha y el tubo de vidrio.
        val q = Rect(b.x - 4.5f * U, dep.top - 3.5f * U, b.x + 4.5f * U, dep.top + 0.5f * U)
        drawRect(col(P.LATON, q.center, 1.1f), q.topLeft, q.size)
        drawLine(col(P.LATON, q.center, 1.1f), Offset(q.right, q.center.y), Offset(q.right + 3f * U, q.center.y + 0.5f * U), 0.8f * U)
        drawCircle(col(P.LATON, q.centerRight, 1.1f), 1.3f * U, Offset(q.right + 3.5f * U, q.center.y + 0.5f * U))
        val tubo = Path().apply {
            val y0 = q.top; val x = b.x
            moveTo(x - 3f * U, y0); lineTo(x - 3f * U, y0 - 3f * U); cubicTo(x - 6.5f * U, y0 - 6f * U, x - 6.5f * U, y0 - 13f * U, x - 2.6f * U, y0 - 15f * U)
            lineTo(x - 2.4f * U, y0 - 24f * U); lineTo(x + 2.4f * U, y0 - 24f * U); lineTo(x + 2.6f * U, y0 - 15f * U)
            cubicTo(x + 6.5f * U, y0 - 13f * U, x + 6.5f * U, y0 - 6f * U, x + 3f * U, y0 - 3f * U); lineTo(x + 3f * U, y0); close()
        }
        if (l.oscuro) {
            // La llama: el resplandor en el vidrio, la lengua y el centro casi blanco.
            val f = s.llama
            drawCircle(Brush.radialGradient(listOf(P.QUINQUE.copy(alpha = 0.55f), P.QUINQUE.copy(alpha = 0.12f), Color.Transparent), f, 16f * U), 16f * U, f)
            drawPath(tubo, P.LLAMA.copy(alpha = 0.3f))
            drawPath(Path().apply { moveTo(f.x, f.y - 6f * U); quadraticTo(f.x + 3f * U, f.y, f.x, f.y + 3.5f * U); quadraticTo(f.x - 3f * U, f.y, f.x, f.y - 6f * U); close() }, P.QUINQUE)
            drawOval(P.LLAMA, Offset(f.x - 1.2f * U, f.y - 2.5f * U), Size(2.4f * U, 5f * U))
        } else {
            drawPath(tubo, l.c(P.VIDRIO, q.topCenter, 1.1f).copy(alpha = 0.35f))
            drawLine(P.TINTA.copy(alpha = 0.6f), Offset(b.x - 1.2f * U, q.top), Offset(b.x + 1.2f * U, q.top), 1f * U)
        }
        drawPath(tubo, (if (l.oscuro) P.QUINQUE else mezcla(P.VIDRIO, P.SOMBRA, 0.35f)).copy(alpha = 0.6f), style = Stroke(0.5f * U))
        drawLine((if (l.oscuro) P.LLAMA else Color.White).copy(alpha = 0.7f), Offset(b.x - 3.6f * U, q.top - 6f * U), Offset(b.x - 3.4f * U, q.top - 11f * U), 0.7f * U)
    }

    /** La alcuza del petróleo del quinqué, al pie a la derecha: la lata con su pico largo y su asa. */
    private fun DrawScope.alcuza(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U; val b = s.alcuza
        if (b.x > s.w - 6f * U) return
        val lata = mezcla(P.LATA, P.LADRILLO, 0.2f)
        val r = Rect(b.x - 7f * U, b.y - 17f * U, b.x + 7f * U, b.y)
        drawOval(l.sombra(if (l.oscuro) 0.5f else 0.35f), Offset(r.left - 1f * U, r.bottom - 2f * U), Size(r.width + 8f * U, 4f * U))
        drawPath(Path().apply { moveTo(r.left, r.bottom); lineTo(r.right, r.bottom); lineTo(r.right - 2.5f * U, r.top); lineTo(r.left + 2.5f * U, r.top); close() },
            Brush.horizontalGradient(listOf(l.c(lata, r.centerLeft, 1.05f, 0.5f, 0.8f), l.c(lata, r.center, 0.9f, 0.5f), l.c(lata, r.centerRight, 0.7f, 0.6f)), r.left, r.right))
        drawOval(l.c(P.LATA_LUZ, r.topCenter, 1.1f, 0.6f), Offset(r.left + 2.5f * U, r.top - 1.5f * U), Size(r.width - 5f * U, 3f * U))
        drawLine(l.c(P.LATA, r.topCenter, 1f, 0.6f), Offset(r.left + 4f * U, r.top), Offset(r.left - 6f * U, r.top - 13f * U), 1.3f * U)
        drawPath(Path().apply { moveTo(r.right - 2f * U, r.top + 2f * U); quadraticTo(r.right + 6f * U, r.top + 4f * U, r.right - 1f * U, r.top + 12f * U) },
            l.c(P.HIERRO, r.centerRight, 0.9f, 0.6f), style = Stroke(1.1f * U))
        drawRect(Brush.verticalGradient(listOf(P.OXIDO.copy(alpha = 0.4f), Color.Transparent), r.top + 6f * U, r.bottom), Offset(r.left + 3f * U, r.top + 6f * U), Size(5f * U, 11f * U))
        drawLine(if (l.oscuro) l.filoFrio(r.centerLeft, 0.5f) else l.filo(r.centerLeft, 0.4f), Offset(r.left + 0.6f * U, r.bottom - 1f * U), Offset(r.left + 2.9f * U, r.top + 1f * U), 0.6f * U)
    }

    /**
     * El lápiz de carpintero (chato, pintado de maíz, con la punta tallada a cuchillo) echado en el listón de tope a la izquierda del
     * cuaderno, y el cordel que lo ata al lomo.
     */
    private fun DrawScope.lapiz(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U
        val y = s.topeArriba - 1.6f * U
        val x1 = s.apoyoBI.x - 6f * U
        val x0 = maxOf(s.xL + 3f * U, x1 - 44f * U)
        if (x1 - x0 < 20f * U) return
        val d = if (l.oscuro) Offset(-1.4f * U, 1.6f * U) else Offset(1.6f * U, 1.8f * U)
        // El cordel: sale del lomo, arriba, y baja por el tablero hasta el lápiz.
        val nudo = Offset(s.apoyoAI.x + s.gv.x * 0.5f, s.apoyoAI.y + s.gv.y * 0.5f + 6f * U)
        val cord = Path().apply {
            moveTo(nudo.x, nudo.y); cubicTo(nudo.x - 12f * U, nudo.y + 30f * U, x1 - 16f * U, y - 40f * U, x0 + (x1 - x0) * 0.55f, y)
        }
        cordelColonos(cord, l.c(P.CUERDA, Offset(x0, y - 30f * U), 1.1f), l.sombra(if (l.oscuro) 0.45f else 0.25f), 0.9f * U, d * 0.6f)
        drawRect(l.sombra(if (l.oscuro) 0.5f else 0.3f), Offset(x0 + d.x, y - 1.6f * U + d.y), Size(x1 - x0, 3.2f * U))
        val cuerpo = l.c(P.MAIZ, Offset((x0 + x1) / 2f, y), 1.05f, 0.9f)
        drawRect(cuerpo, Offset(x0 + 5f * U, y - 1.8f * U), Size(x1 - x0 - 5f * U, 3.6f * U))
        drawRect(mezcla(cuerpo, P.SOMBRA, 0.3f), Offset(x0 + 5f * U, y + 0.6f * U), Size(x1 - x0 - 5f * U, 1.2f * U))
        drawLine(l.filo(Offset(x0, y), 0.6f), Offset(x0 + 5f * U, y - 1.5f * U), Offset(x1, y - 1.5f * U), 0.5f * U)
        // La punta tallada y la mina chata.
        drawPath(Path().apply { moveTo(x0 + 5f * U, y - 1.8f * U); lineTo(x0 + 1f * U, y - 0.7f * U); lineTo(x0 + 1f * U, y + 0.9f * U); lineTo(x0 + 5f * U, y + 1.8f * U); close() }, l.c(P.PINO_LUZ, Offset(x0, y), 1.05f, 0.9f))
        drawRect(l.c(P.HIERRO, Offset(x0, y), 1f), Offset(x0, y - 0.6f * U), Size(1.4f * U, 1.2f * U))
        drawRect(l.c(P.TABLON, Offset(x1, y), 1f), Offset(x1 - 1.2f * U, y - 1.8f * U), Size(1.2f * U, 3.6f * U))
    }
}
