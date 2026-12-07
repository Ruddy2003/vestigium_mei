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
import androidx.compose.ui.graphics.drawscope.translate
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaVapor as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.engrane
import io.github.ruddy2003.vestigium.ui.ideario.vetas
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas
import kotlin.math.cos
import kotlin.math.sin

/**
 * El rincón de la caseta donde está el cuaderno de patentes: la pared de ladrillo tiznado y tabla verde con su moldura, el suelo
 * de losas con polvo de carbón, la tubería de vapor con su calorifugado que cruza arriba y baja por el borde derecho, el manómetro
 * colgado de ella por su sifón de cobre, la cianotipia clavada a la izquierda, y el pupitre alto de caoba: la galería y la tira de
 * arriba (con el farol y el tintero), el tablero inclinado, el listón con su riel de latón y el faldón con el cajón.
 */
internal object RinconLibretaVapor {

    /** Lo que va detrás del cuaderno. */
    fun DrawScope.detras(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        pared(s, l)
        cianotipiaPared(s, l)
        suelo(s, l)
        sombraPupitre(s, l)
        tuberia(s, l)
        pupitre(s, l)
        tablero(s, l)
        tintero(s, l)
        farol(s, l)
        manometro(s, l)
    }

    /** Lo que va delante del pie del cuaderno: el listón con su riel y el faldón del pupitre con el cajón. */
    fun DrawScope.delante(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        liston(s, l)
        faldon(s, l)
    }

    // ---------------------------------------------------------------- la pared y el suelo

    private fun DrawScope.pared(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        val U = s.U; val w = s.w
        // El mortero de fondo del ladrillo, con la luz (de día) o el charco del farol (de noche) en un solo degradado.
        if (!l.oscuro) {
            drawRect(Brush.horizontalGradient(listOf(l.c(P.MORTERO, Offset(0f, 60f * U), true), l.c(P.MORTERO, Offset(w * 0.5f, 60f * U), true),
                l.c(P.MORTERO, Offset(w, 60f * U), true)), 0f, w), Offset.Zero, Size(w, s.moldura))
        } else {
            fun k(d: Float) = l.c(P.MORTERO, s.lente + Offset(d * U, 0f), true)
            drawRect(Brush.radialGradient(0f to k(0f), 0.1f to k(25f), 0.24f to k(60f), 0.45f to k(112f), 1f to k(250f), center = s.lente, radius = 250f * U),
                Offset.Zero, Size(w, s.moldura))
        }
        // Los ladrillos, uno por uno, a soga; cada hilada corrida media pieza. Los que tapa el pupitre no se pintan.
        val hl = 7f * U; val lb = 21f * U; val junta = 1.2f * U
        var fila = 0
        var y = 0f
        while (y < s.moldura) {
            var x = if (fila % 2 == 0) -lb * 0.5f else -lb * 0.05f
            var j = 0
            while (x < w) {
                val r = Rect(x + junta / 2, y + junta / 2, x + lb - junta / 2, minOf(y + hl - junta / 2, s.moldura))
                val tapado = (r.top > s.galeria + 1f * U && r.left > s.xIzq(r.top) + 1f * U && r.right < s.xDer(r.top) - 1f * U) ||
                    (r.top > s.tuboY - s.tuboR && r.bottom < s.tuboY + s.tuboR && r.right < s.bajada - s.tuboR)
                if (!tapado) {
                    val v = azar(6100 + fila, j)
                    var col = when {
                        v < 0.18f -> mezclaLibretaVapor(P.LADRILLO, P.HOLLIN, 0.35f)
                        v < 0.34f -> mezclaLibretaVapor(P.LADRILLO, P.MOSTAZA, 0.18f)
                        v < 0.5f -> mezclaLibretaVapor(P.LADRILLO, P.CAOBA, 0.4f)
                        else -> P.LADRILLO
                    }
                    // El tizne del humo: más espeso arriba, junto a la tubería.
                    col = mezclaLibretaVapor(col, P.HOLLIN, 0.4f * (1f - r.center.y / (52f * U)).coerceAtLeast(0f))
                    drawRect(l.c(col, r.center, pared = true), r.topLeft, r.size)
                    drawRect(l.brillo(r.center, 0.22f, true), r.topLeft, Size(r.width, 0.9f * U))
                    drawRect(l.sombra(0.2f), Offset(r.left, r.bottom - 1.1f * U), Size(r.width, 1.1f * U))
                    if (azar(6200 + fila, j) < 0.16f) drawOval(l.sombra(0.16f), Offset(r.left + r.width * 0.3f, r.top + r.height * 0.25f), Size(r.width * 0.3f, r.height * 0.4f))
                }
                x += lb; j++
            }
            y += hl; fila++
        }
        pinceladas(Rect(0f, 0f, w, s.moldura), if (l.oscuro) P.NOCHE else P.HOLLIN, 6101, 30, U, 0.09f)
        tabla(s, l)
    }

    /** La tabla verde machihembrada (solo se ve a los lados del pupitre), su moldura de arriba y el rodapié. */
    private fun DrawScope.tabla(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        val U = s.U; val w = s.w
        val y0 = s.moldura; val y1 = s.rodapie
        val ym = (y0 + y1) / 2f
        drawRect(Brush.horizontalGradient(listOf(l.c(P.VERDE, Offset(0f, ym), true), l.c(P.VERDE, Offset(s.izq, ym), true),
            l.c(P.VERDE, Offset(s.der, ym), true), l.c(P.VERDE, Offset(w, ym), true, mira = false)), 0f, w), Offset(0f, y0), Size(w, y1 - y0))
        var x = 4f * U
        var i = 0
        while (x < w) {
            if (x < s.izq || x > s.der) {
                val p = Offset(x, ym)
                drawLine(l.sombra(0.42f), Offset(x, y0), Offset(x, y1), 1.2f * U)
                drawLine(l.brillo(p, 0.22f, true), Offset(x + 1.2f * U, y0), Offset(x + 1.2f * U, y1), 0.8f * U)
                // La pintura saltada en el borde de algunas tablas.
                if (azar(6300, i) < 0.35f) drawOval(l.c(mezclaLibretaVapor(P.CAOBA_LUZ, P.YESO, 0.3f), p, true),
                    Offset(x + 1.6f * U, y0 + (y1 - y0) * (0.2f + 0.65f * azar(6301, i))), Size(4.5f * U, 2.2f * U))
            }
            x += 9f * U; i++
        }
        pinceladas(Rect(0f, y0, w, y1), if (l.oscuro) P.NOCHE else P.HOLLIN, 6302, 14, U, 0.1f)
        // La moldura entre el ladrillo y la tabla.
        val pm = Offset(s.cx, y0)
        drawRect(l.sombra(0.3f), Offset(0f, y0 + 3f * U), Size(w, 2f * U))
        drawRect(l.c(mezclaLibretaVapor(P.VERDE, P.HOLLIN, 0.35f), pm, true), Offset(0f, y0 - 3f * U), Size(w, 6f * U))
        drawRect(l.brillo(pm, 0.45f, true), Offset(0f, y0 - 3f * U), Size(w, 1f * U))
        // El rodapié, hollinado.
        val pr = Offset(s.cx, y1)
        drawRect(l.c(mezclaLibretaVapor(P.VERDE, P.HOLLIN, 0.6f), pr, true), Offset(0f, y1 - 6f * U), Size(w, 6f * U))
        drawRect(l.brillo(pr, 0.3f, true), Offset(0f, y1 - 6f * U), Size(w, 0.9f * U))
    }

    /** La cianotipia clavada en la pared de la izquierda: el pliego azul con su dibujo de trazo blanco y la punta de abajo alzada. */
    private fun DrawScope.cianotipiaPared(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        val r = s.cianotipia ?: return
        val U = s.U
        val forma = poligonoLibretaVapor(r.left, r.top + 1f * U, r.right, r.top, r.right - 0.5f * U, r.bottom - 6f * U, r.right - 6f * U, r.bottom - 1f * U, r.left + 0.6f * U, r.bottom + 0.5f * U)
        sombraBlandaLibretaVapor(forma, l.caida(r.center, 4f * U), l.sombra(0.3f), 4)
        drawPath(forma, l.c(P.CIANOTIPIA, r.center, true))
        // El dibujo: dos engranes que engranan (con sus cubos), el eje y las cotas, en trazo blanco.
        val c = Offset(r.left + r.width * 0.38f, r.top + r.height * 0.36f)
        val rr = minOf(r.width, r.height) * 0.22f
        val c2 = Offset(c.x + rr * 1.75f, c.y + rr * 0.9f)
        val trazo = l.c(P.TRAZO, r.center, true).copy(alpha = 0.75f)
        drawPath(engrane(c, rr, 12), trazo, style = Stroke(0.6f * U))
        drawPath(engrane(c2, rr * 0.62f, 8), trazo, style = Stroke(0.6f * U))
        drawCircle(trazo, rr * 0.3f, c, style = Stroke(0.5f * U))
        drawCircle(trazo, rr * 0.22f, c2, style = Stroke(0.5f * U))
        drawPath(rayasLibretaVapor(listOf(
            Offset(r.left + 3f * U, r.bottom - 7f * U), Offset(r.right - 8f * U, r.bottom - 7f * U),
            Offset(r.left + 3f * U, r.bottom - 9f * U), Offset(r.left + 3f * U, r.bottom - 5f * U),
            Offset(r.right - 8f * U, r.bottom - 9f * U), Offset(r.right - 8f * U, r.bottom - 5f * U),
            Offset(r.left + 2f * U, r.top + 3.5f * U), Offset(r.right - 2f * U, r.top + 3f * U))), trazo, style = Stroke(0.5f * U))
        // La punta de abajo a la derecha, alzada: su revés, más claro, y su sombra.
        val oreja = poligonoLibretaVapor(r.right - 0.5f * U, r.bottom - 6f * U, r.right - 6f * U, r.bottom - 1f * U, r.right - 4f * U, r.bottom - 7.5f * U)
        drawPath(oreja, l.c(mezclaLibretaVapor(P.CIANOTIPIA, P.YESO, 0.45f), r.center, true))
        // Las dos chinchetas de latón.
        listOf(Offset(r.left + 2.5f * U, r.top + 2.5f * U), Offset(r.right - 2.5f * U, r.top + 2f * U)).forEach { p ->
            drawCircle(l.sombra(0.35f), 1.6f * U, p + Offset(0.7f * U, 0.8f * U))
            drawCircle(l.c(P.LATON, p, true), 1.5f * U, p)
            drawCircle(l.brillo(p, 0.8f, true), 0.6f * U, p - Offset(0.4f * U, 0.4f * U))
        }
    }

    /** El suelo de losas de piedra, con sus juntas que se abren hacia quien mira y el polvo de carbón. */
    private fun DrawScope.suelo(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        val U = s.U; val w = s.w
        val y0 = s.rodapie; val y1 = s.h
        drawRect(Brush.horizontalGradient(listOf(l.c(P.PIEDRA, Offset(0f, y1)), l.c(P.PIEDRA, Offset(s.cx, y1)), l.c(P.PIEDRA, Offset(w, y1))), 0f, w),
            Offset(0f, y0), Size(w, y1 - y0))
        val ym = y0 + (y1 - y0) * 0.45f
        val juntas = ArrayList<Offset>()
        juntas += Offset(0f, ym); juntas += Offset(w, ym)
        for (k in -2..10) {
            val x0 = w * (k + 0.35f * (k % 2)) / 7f
            val x1 = w / 2 + (x0 - w / 2) * 1.3f
            if (k % 2 == 0) { juntas += Offset(x0, y0); juntas += Offset(x0 + (x1 - x0) * 0.45f, ym) }
            else { juntas += Offset(x0 + (x1 - x0) * 0.45f, ym); juntas += Offset(x1, y1) }
        }
        drawPath(rayasLibretaVapor(juntas), l.sombra(0.42f), style = Stroke(1.2f * U))
        drawPath(rayasLibretaVapor(juntas.map { it + Offset(1.2f * U, 0.8f * U) }), l.brillo(Offset(s.cx, y1), 0.18f), style = Stroke(0.6f * U))
        pinceladas(Rect(0f, y0, w, y1), if (l.oscuro) P.NOCHE else P.HOLLIN, 6400, 20, U, 0.18f)
        // Las motas de carbón.
        val motas = List(16) { k -> Offset(w * azar(6401, k), y0 + (y1 - y0) * (0.25f + 0.7f * azar(6402, k))) }
        drawPath(puntosLibretaVapor(motas, 0.9f * U), l.c(P.HOLLIN, Offset(s.cx, y1)))
        // La sombra del rincón con la pared.
        drawRect(l.sombra(0.3f), Offset(0f, y0), Size(w, 2f * U))
    }

    // ---------------------------------------------------------------- la tubería y el manómetro

    /**
     * La tubería de vapor (la del Ideario): el calorifugado de yeso con las vueltas de la cuerda y el tizne de arriba, las
     * abrazaderas al muro, una brida con sus tornillos, el codo y la bajada por el borde derecho, hasta el suelo.
     */
    private fun DrawScope.tuberia(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        val U = s.U; val w = s.w
        val py = s.tuboY; val pr = s.tuboR; val xc = s.bajada
        val silueta = Path().apply {
            addRect(Rect(-2f * U, py - pr, xc + pr, py + pr))
            addRect(Rect(xc - pr, py, xc + pr, s.rodapie + 4f * U))
        }
        clipRect(0f, 0f, w, s.rodapie) {
            if (!l.oscuro) sombraBlandaLibretaVapor(silueta, Offset(6f * U, 5f * U), l.sombra(0.3f), 5)
            else sombraBlandaLibretaVapor(silueta, Offset(3f * U, -4f * U), l.sombra(0.25f), 4)
        }
        // Las abrazaderas al muro, detrás.
        listOf(s.cx - 90f * U, s.cx + 60f * U).forEach { x ->
            val p = Offset(x, py)
            drawRect(l.c(P.HIERRO, p), Offset(x - 2.5f * U, py - pr * 1.35f), Size(5f * U, pr * 2.7f))
            drawCircle(l.c(P.HOJALATA, p), 1.2f * U, Offset(x, py - pr * 1.2f))
            drawCircle(l.c(P.HOJALATA, p), 1.2f * U, Offset(x, py + pr * 1.2f))
        }
        // El tramo de arriba, por trozos (cada uno con su luz): el yeso, la luz arriba y la sombra abajo; de noche, el filo de
        // abajo encendido por el farol.
        val pasos = 10
        for (k in 0 until pasos) {
            val x0 = -2f * U + (xc + 2f * U) * k / pasos
            val x1 = -2f * U + (xc + 2f * U) * (k + 1) / pasos + 0.5f
            val r = Rect(x0, py - pr, x1, py + pr)
            val c = r.center
            drawRect(l.c(P.YESO, c), r.topLeft, r.size)
            if (!l.oscuro) {
                drawRect(l.brillo(c, 0.36f), r.topLeft, Size(r.width, pr * 0.55f))
                drawRect(l.sombra(0.18f), Offset(r.left, py + pr * 0.15f), Size(r.width, pr * 0.85f))
                drawRect(l.sombra(0.22f), Offset(r.left, py + pr * 0.55f), Size(r.width, pr * 0.45f))
            } else {
                drawRect(l.sombra(0.22f), r.topLeft, Size(r.width, pr * 0.6f))
                drawRect(l.brillo(Offset(c.x, py + pr), 0.5f), Offset(r.left, py + pr * 0.55f), Size(r.width, pr * 0.45f))
            }
        }
        // Las vueltas de la cuerda (en diagonal) y el tizne de arriba.
        val vueltas = ArrayList<Offset>()
        var x = -pr
        while (x < xc - pr) { vueltas += Offset(x, py + pr); vueltas += Offset(x + pr * 0.7f, py - pr); x += 4.4f * U }
        var yv = py + pr
        while (yv < s.rodapie) { vueltas += Offset(xc - pr, yv + pr * 0.7f); vueltas += Offset(xc + pr, yv); yv += 4.4f * U }
        val cuerda = rayasLibretaVapor(vueltas)
        drawPath(cuerda, l.sombra(0.24f), style = Stroke(1f * U))
        drawRect(l.c(P.HOLLIN, Offset(s.cx, py)).copy(alpha = 0.28f), Offset(-2f * U, py - pr), Size(xc + 2f * U, pr * 0.45f))
        // La bajada por el borde derecho, un cilindro de una pieza (sin escalones): el yeso con la luz de arriba abajo y, a lo
        // ancho, de día la luz de la ventana a la izquierda que rueda hasta la sombra de la derecha; de noche, hondo, con el filo
        // frío del patio a la derecha.
        val baja = Rect(xc - pr, py, xc + pr, s.rodapie + 4f * U)
        val arriba = Offset(xc, baja.top); val abajo = Offset(xc, baja.bottom)
        drawRect(Brush.verticalGradient(listOf(l.c(P.YESO, arriba), l.c(P.YESO, abajo)), baja.top, baja.bottom), baja.topLeft, baja.size)
        fun aLoAncho(vararg paradas: Pair<Float, Color>) =
            drawRect(Brush.horizontalGradient(*paradas, startX = baja.left, endX = baja.right), baja.topLeft, baja.size)
        if (!l.oscuro) {
            val luz = l.brillo(baja.center, 0.34f); val sombra = l.sombra(0.28f)
            aLoAncho(0f to luz.copy(alpha = luz.alpha * 0.5f), 0.3f to luz, 0.58f to luz.copy(alpha = 0f), 0.62f to sombra.copy(alpha = 0f), 1f to sombra)
        } else {
            val hondo = l.sombra(0.5f); val frio = l.filoFrio(Offset(baja.right, baja.center.y), 0.3f)
            aLoAncho(0f to hondo, 0.6f to hondo.copy(alpha = hondo.alpha * 0.84f), 1f to hondo.copy(alpha = hondo.alpha * 0.76f))
            aLoAncho(0.62f to frio.copy(alpha = 0f), 0.82f to frio, 1f to frio.copy(alpha = frio.alpha * 0.4f))
        }
        // El codo: un cuarto de vuelta, con su sombra adentro.
        val codo = Offset(xc, py)
        drawRect(l.c(P.YESO, codo), Offset(xc - pr, py - pr), Size(pr * 2f, pr * 2f))
        drawArc(l.sombra(0.22f), 0f, 90f, true, Offset(xc - pr, py - pr), Size(pr * 2f, pr * 2f))
        if (!l.oscuro) drawArc(l.brillo(codo, 0.3f), 180f, 90f, false, Offset(xc - pr * 0.7f, py - pr * 0.7f), Size(pr * 1.4f, pr * 1.4f), style = Stroke(1.2f * U))
        // La brida: un disco de hierro con sus tornillos.
        val bx = s.cx + 18f * U
        val bp = Offset(bx, py)
        val br = Rect(bx - 2.6f * U, py - pr * 1.35f, bx + 2.6f * U, py + pr * 1.35f)
        drawRect(l.sombra(0.3f), br.topLeft + l.caida(bp, 1.6f * U), br.size)
        drawRect(l.c(P.HIERRO, bp), br.topLeft, br.size)
        drawRect(l.brillo(bp, 0.4f), br.topLeft, Size(1f * U, br.height))
        listOf(-0.95f, 0f, 0.95f).forEach { f ->
            val p = Offset(bx, py + pr * f)
            drawCircle(l.c(P.HOJALATA, p), 1.1f * U, p)
        }
    }

    /**
     * El manómetro colgado de la tubería: el sifón de cobre en espiral, la llave de paso, la caja de latón con su bisel y la
     * esfera de hueso con las marcas (rayas, ni letras ni números), el sector rojo y la aguja. De día, sombra en la pared; de
     * noche, lejos del farol, el frío del patio en su cristal.
     */
    private fun DrawScope.manometro(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        val U = s.U
        val c = s.manometro
        val r = 10f * U
        val top = s.tuboY + s.tuboR
        val espiral = Offset(c.x, top + 7f * U)
        // El sifón: baja del tubo, da la vuelta y entra en la llave.
        val sifon = Path().apply {
            moveTo(c.x, top - 1f * U); lineTo(c.x, espiral.y - 3.2f * U)
            addOval(Rect(espiral.x - 3.4f * U, espiral.y - 3.2f * U, espiral.x + 3.4f * U, espiral.y + 3.2f * U))
            moveTo(c.x, espiral.y + 3.2f * U); lineTo(c.x, c.y - r)
        }
        val caja = Path().apply { addOval(Rect(c.x - r - 1.6f * U, c.y - r - 1.6f * U, c.x + r + 1.6f * U, c.y + r + 1.6f * U)) }
        // De noche el metal sigue siendo latón y cobre: hundido en lo hondo de la caseta, sin el gris del frío (el frío queda en
        // un canto fino del lado del patio).
        fun metal(x: Color, p: Offset, mira: Boolean = false) = if (l.oscuro) mezclaLibretaVapor(x, P.NOCHE, 0.62f) else l.c(x, p, mira = mira)
        sombraBlandaLibretaVapor(caja, l.caida(c, 5f * U), l.sombra(0.3f), 4)
        drawPath(sifon, l.sombra(0.3f), style = Stroke(1.6f * U))
        drawPath(sifon, metal(P.COBRE, espiral), style = Stroke(1.3f * U))
        drawPath(sifon, l.brillo(espiral, 0.45f), style = Stroke(0.4f * U))
        // La llave de paso, cuadrada.
        val llave = Rect(c.x - 2.2f * U, c.y - r - 4.6f * U, c.x + 2.2f * U, c.y - r - 1.2f * U)
        drawRect(metal(P.LATON_OSC, llave.center), llave.topLeft, llave.size)
        drawRect(metal(P.LATON, llave.center), Offset(llave.left - 2.2f * U, llave.top + 1f * U), Size(llave.width + 4.4f * U, 1.4f * U))
        // La caja de latón y el bisel.
        drawPath(caja, metal(P.LATON_OSC, c, mira = true))
        drawCircle(metal(P.LATON, c), r + 0.8f * U, c)
        drawArc(l.brillo(c, 0.7f), 160f, 120f, false, Offset(c.x - r, c.y - r), Size(2f * r, 2f * r), style = Stroke(1f * U))
        drawArc(l.filoFrio(c, 0.8f), -60f, 100f, false, Offset(c.x - r, c.y - r), Size(2f * r, 2f * r), style = Stroke(if (l.oscuro) 0.6f * U else 1f * U))
        // La esfera de hueso con sus marcas y el sector rojo (de -135° a 135°, el rojo al final).
        val esfera = r - 1.6f * U
        drawCircle(l.c(P.HUESO, c, piso = 0.1f), esfera, c)
        val marcas = ArrayList<Offset>()
        for (k in 0..10) {
            val a = Math.toRadians(135.0 + 27.0 * k)
            val largo = if (k % 5 == 0) 2.6f * U else 1.5f * U
            marcas += Offset(c.x + (esfera - 0.6f * U) * cos(a).toFloat(), c.y + (esfera - 0.6f * U) * sin(a).toFloat())
            marcas += Offset(c.x + (esfera - 0.6f * U - largo) * cos(a).toFloat(), c.y + (esfera - 0.6f * U - largo) * sin(a).toFloat())
        }
        drawPath(rayasLibretaVapor(marcas), l.c(P.TINTA, c, piso = 0.3f), style = Stroke(0.45f * U))
        drawArc(l.c(P.ROJO, c, piso = 0.2f), 351f, 54f, false, Offset(c.x - esfera + 1.4f * U, c.y - esfera + 1.4f * U),
            Size(2f * (esfera - 1.4f * U), 2f * (esfera - 1.4f * U)), style = Stroke(1.3f * U))
        // La aguja, casi en lo alto.
        val a = Math.toRadians(-62.0)
        drawLine(l.c(P.TINTA, c, piso = 0.3f), c - Offset(2.2f * U * cos(a).toFloat(), 2.2f * U * sin(a).toFloat()),
            Offset(c.x + (esfera - 1.8f * U) * cos(a).toFloat(), c.y + (esfera - 1.8f * U) * sin(a).toFloat()), 0.8f * U, cap = StrokeCap.Round)
        drawCircle(metal(P.LATON_OSC, c), 1.1f * U, c)
        // El reflejo del cristal: de día, la ventana de arriba a la izquierda; de noche, el frío del patio.
        if (!l.oscuro) drawArc(l.brillo(c, 0.6f), 195f, 60f, false, Offset(c.x - esfera * 0.75f, c.y - esfera * 0.75f), Size(esfera * 1.5f, esfera * 1.5f), style = Stroke(1.1f * U, cap = StrokeCap.Round))
        else drawArc(l.filoFrio(c, 0.9f), -40f, 60f, false, Offset(c.x - esfera * 0.75f, c.y - esfera * 0.75f), Size(esfera * 1.5f, esfera * 1.5f), style = Stroke(1.1f * U, cap = StrokeCap.Round))
    }

    // ---------------------------------------------------------------- el pupitre

    /** La silueta del pupitre entero (para su sombra en la pared y el suelo). */
    private fun siluetaPupitre(s: SitioLibretaVapor): Path = poligonoLibretaVapor(
        s.izqAtras - 1f * s.U, s.galeria, s.derAtras + 1f * s.U, s.galeria, s.derAtras + 1f * s.U, s.atras,
        s.der + 3f * s.U, s.liston, s.der + 3f * s.U, s.frente, s.der - 2f * s.U, s.faldon, s.der - 2f * s.U, s.suelo,
        s.izq + 2f * s.U, s.suelo, s.izq + 2f * s.U, s.faldon, s.izq - 3f * s.U, s.frente, s.izq - 3f * s.U, s.liston,
        s.izqAtras - 1f * s.U, s.atras)

    /** La sombra del pupitre: de día, en la pared y el suelo de la derecha; de noche, solo la del pie en el suelo. */
    private fun DrawScope.sombraPupitre(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        val U = s.U
        if (!l.oscuro) clipRect(0f, 0f, s.w, s.h) { sombraBlandaLibretaVapor(siluetaPupitre(s), Offset(9f * U, 3f * U), l.sombra(0.32f), 6) }
        val pie = poligonoLibretaVapor(s.izq + 2f * U, s.suelo - 1f * U, s.der - 2f * U, s.suelo - 1f * U, s.der + 6f * U, s.suelo + 3.5f * U, s.izq + 8f * U, s.suelo + 3.5f * U)
        sombraBlandaLibretaVapor(pie, Offset(if (l.oscuro) 2f * U else 4f * U, 2.5f * U), l.sombra(0.4f), 4)
    }

    /** La galería de atrás y la tira plana de arriba, con su canto. */
    private fun DrawScope.pupitre(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        val U = s.U
        val x0 = s.izqAtras - 1f * U; val x1 = s.derAtras + 1f * U
        fun degradado(y: Float, base: Color, mas: Float = 0f) = Brush.horizontalGradient(listOf(l.c(base, Offset(x0, y), mas = mas),
            l.c(base, Offset(s.lente.x + 20f * U, y), mas = mas), l.c(base, Offset(s.cx, y), mas = mas), l.c(base, Offset(x1, y), mas = mas)), x0, x1)
        // La galería: una tabla baja contra la pared, con su canto de arriba.
        drawRect(degradado(s.galeria, P.CAOBA), Offset(x0, s.galeria), Size(x1 - x0, s.tira - s.galeria))
        drawRect(l.brillo(Offset(s.lente.x, s.galeria), 0.4f), Offset(x0, s.galeria), Size(x1 - x0, 0.9f * U))
        // La tira plana: mira arriba (más luz), con la veta, y su canto de delante.
        drawRect(degradado(s.tira, P.CAOBA_LUZ, 0.1f), Offset(x0, s.tira), Size(x1 - x0, s.tiraFrente - s.tira))
        vetas(Rect(x0, s.tira, x1, s.tiraFrente), l.c(P.CAOBA_OSC, Offset(s.cx, s.tira)).copy(alpha = 0.35f), 6501, densidad = 0.8f, grosor = 0.6f)
        drawRect(degradado(s.tiraFrente, P.CAOBA_OSC), Offset(x0, s.tiraFrente), Size(x1 - x0, s.atras - s.tiraFrente))
        drawRect(l.brillo(Offset(s.lente.x, s.tiraFrente), 0.5f), Offset(x0, s.tiraFrente), Size(x1 - x0, 0.8f * U))
    }

    /**
     * El tablero inclinado: un trapecio (más angosto al fondo) de caoba con su veta a lo ancho y, embutido, el cuero de escribir
     * granate oscuro con su doble filete dorado; la luz de arriba a la izquierda o el charco del farol, y los cantos de la tapa a
     * los lados (el de la izquierda mira a la luz del día; el de la derecha, a la puerta del patio).
     */
    private fun DrawScope.tablero(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        val U = s.U
        val forma = poligonoLibretaVapor(s.izqAtras, s.atras, s.derAtras, s.atras, s.der, s.liston, s.izq, s.liston)
        // Los cantos de la tapa del pupitre, a los lados.
        val cantoI = poligonoLibretaVapor(s.izqAtras - 3f * U, s.atras, s.izqAtras, s.atras, s.izq, s.liston, s.izq - 3f * U, s.liston)
        val cantoD = poligonoLibretaVapor(s.derAtras, s.atras, s.derAtras + 3f * U, s.atras, s.der + 3f * U, s.liston, s.der, s.liston)
        val ym = (s.atras + s.liston) / 2f
        drawPath(cantoI, l.c(P.CAOBA_LUZ, Offset(s.izq, ym)))
        drawPath(cantoD, l.c(P.CAOBA_OSC, Offset(s.der, ym), mira = true))
        if (l.oscuro) drawPath(cantoD, l.filoFrio(Offset(s.der, ym), 0.3f))
        superficie(s, l, forma, P.CAOBA)
        clipPath(forma) {
            vetas(Rect(s.izq, s.atras, s.der, s.liston), l.c(P.CAOBA_OSC, Offset(s.cx, ym)).copy(alpha = 0.4f), 6502, densidad = 0.45f, grosor = 0.7f, ondulacion = 1.4f)
        }
        // El cuero de escribir, embutido: su canto hundido (sombra arriba y a la izquierda), el cuero y el doble filete dorado.
        val m = 11f * U
        val y0 = s.atras + 7f * U; val y1 = s.liston - 4f * U
        fun cuero(d: Float) = poligonoLibretaVapor(s.xIzq(y0) + m + d, y0 + d, s.xDer(y0) - m - d, y0 + d, s.xDer(y1) - m - d, y1 - d, s.xIzq(y1) + m + d, y1 - d)
        val piel = cuero(0f)
        drawPath(piel, l.sombra(0.5f))
        val dentro = cuero(0.9f * U)
        superficie(s, l, dentro, P.CUERO_PUPITRE)
        clipPath(dentro) {
            pinceladas(Rect(s.izq, y0, s.der, y1), if (l.oscuro) P.NOCHE else P.CUERO_LUZ, 6504, 22, U, 0.16f)
            drawPath(piel, l.sombra(0.45f), style = Stroke(2.4f * U))
        }
        val oro = l.c(P.LATON, Offset(s.cx, y0), mas = 0.1f).copy(alpha = 0.75f)
        drawPath(cuero(4f * U), oro, style = Stroke(0.7f * U))
        drawPath(cuero(5.6f * U), oro.copy(alpha = 0.45f), style = Stroke(0.4f * U))
        drawLine(l.brillo(Offset(s.cx, y1), 0.3f), Offset(s.xIzq(y1) + m, y1 + 0.4f * U), Offset(s.xDer(y1) - m, y1 + 0.4f * U), 0.7f * U)
    }

    /**
     * Una superficie del tablero: de día, el degradado de arriba a la izquierda hacia la sombra con color abajo a la derecha; de
     * noche, el charco del farol (un degradado radial con el color de cada distancia).
     */
    private fun DrawScope.superficie(s: SitioLibretaVapor, l: LuzLibretaVapor, forma: Path, base: Color) {
        val U = s.U
        val ym = (s.atras + s.liston) / 2f
        if (!l.oscuro) {
            drawPath(forma, Brush.linearGradient(listOf(l.c(base, Offset(s.izqAtras, s.atras), mas = 0.1f), l.c(base, Offset(s.cx, ym), mas = 0.1f),
                l.c(base, Offset(s.der, s.liston), mas = 0.1f)), Offset(s.izqAtras, s.atras), Offset(s.der, s.liston)))
        } else {
            val o = Offset(s.lente.x, s.atras)
            fun k(d: Float) = l.c(base, o + Offset(d * U * 0.8f, d * U * 0.6f), mas = 0.08f)
            drawPath(forma, Brush.radialGradient(0f to k(0f), 0.15f to k(40f), 0.35f to k(95f), 0.6f to k(160f), 1f to k(270f), center = o, radius = 270f * U))
        }
    }

    /** El tintero de vidrio prensado con tapa de latón, y la pluma tumbada delante, en la tira. */
    private fun DrawScope.tintero(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        val U = s.U
        val p = s.tintero
        val cuerpo = Rect(p.x - 7f * U, p.y - 9f * U, p.x + 7f * U, p.y)
        val silueta = Path().apply { addRect(cuerpo); addOval(Rect(p.x - 5.5f * U, p.y - 12.5f * U, p.x + 5.5f * U, p.y - 7.5f * U)) }
        if (!l.oscuro) sombraBlandaLibretaVapor(silueta, Offset(4f * U, 1.5f * U), l.sombra(0.32f), 4)
        drawOval(l.sombra(0.4f), Offset(cuerpo.left, p.y - 1.6f * U), Size(cuerpo.width + 4f * U, 3f * U))
        // El vidrio en tres caras (la de la izquierda con luz), la tinta adentro y el canto de arriba.
        val c = cuerpo.center
        drawRect(l.c(P.TINTA_FRASCO, c, piso = 0.2f), cuerpo.topLeft, cuerpo.size)
        drawRect(l.c(P.VIDRIO, c).copy(alpha = 0.55f), cuerpo.topLeft, Size(4f * U, cuerpo.height))
        drawRect(l.c(P.VIDRIO, c).copy(alpha = 0.3f), Offset(cuerpo.left + 4f * U, cuerpo.top), Size(6f * U, cuerpo.height))
        drawRect(l.c(P.VIDRIO, c, mira = true).copy(alpha = 0.18f), Offset(cuerpo.right - 4f * U, cuerpo.top), Size(4f * U, cuerpo.height))
        drawRect(l.brillo(c, 0.8f), Offset(cuerpo.left + 1f * U, cuerpo.top + 1.5f * U), Size(0.9f * U, cuerpo.height - 3f * U))
        // La tapa de latón abombada, con su bisagra.
        drawOval(l.c(P.LATON_OSC, c), Offset(p.x - 5.5f * U, p.y - 11.5f * U), Size(11f * U, 4f * U))
        drawOval(l.c(P.LATON, c, mas = 0.1f), Offset(p.x - 5f * U, p.y - 12.5f * U), Size(10f * U, 4f * U))
        drawOval(l.brillo(c, 0.7f), Offset(p.x - 3.6f * U, p.y - 12.2f * U), Size(4f * U, 1.4f * U))
        // La pluma: el mango de madera, la virola y el plumín, tumbada en la tira a la izquierda del tintero.
        val a = Offset(p.x - 40f * U, p.y + 0.6f * U); val b = Offset(p.x - 14f * U, p.y - 0.4f * U)
        drawLine(l.sombra(0.35f), a + Offset(1f * U, 1.2f * U), b + Offset(1f * U, 1.2f * U), 2f * U, cap = StrokeCap.Round)
        drawLine(l.c(P.CAOBA_OSC, a, mas = 0.1f), a, b, 2f * U, cap = StrokeCap.Round)
        drawLine(l.c(P.LATON, b), b, b + Offset(3.5f * U, -0.15f * U), 1.6f * U)
        drawLine(l.c(P.HOJALATA, b), b + Offset(3.5f * U, -0.15f * U), b + Offset(7f * U, -0.2f * U), 0.9f * U, cap = StrokeCap.Round)
        drawLine(l.brillo(a, 0.4f), a + Offset(0f, -0.6f * U), b + Offset(0f, -0.6f * U), 0.5f * U)
    }

    /**
     * El farol de mano de señales (el del Ideario), en escorzo sobre la tira: la chapa verde ennegrecida del cuerpo redondo, el
     * aro de la base, el tejadillo, la chimenea con sus respiraderos y el sombrerete, el asa de alambre; el ojo de buey con su
     * bisel de latón mira a la derecha, al cuaderno, y la lente roja, a la izquierda. De noche arde: la llama en el ojo de buey es
     * lo más claro del cuadro y la chapa queda a media luz (el farol no se alumbra a sí mismo).
     */
    private fun DrawScope.farol(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        val U = s.F
        val p = s.farol
        val o = l.oscuro
        // La chapa: de noche, a media luz y con el filo del lado de la lente.
        fun chapa(c: Color, q: Offset, f: Float = 0f): Color = if (!o) l.c(c, q, mas = f) else l.noche(c, 0.28f, 0f, 0f, 0.1f)
        val aro = Rect(p.x - 12f * U, p.y - 3f * U, p.x + 12f * U, p.y)
        val cuerpo = Rect(p.x - 10f * U, p.y - 25f * U, p.x + 10f * U, p.y - 2.5f * U)
        val tej = Path().apply {
            moveTo(cuerpo.left - 1f * U, cuerpo.top + 0.5f * U)
            cubicTo(cuerpo.left + 1f * U, cuerpo.top - 4f * U, p.x - 5f * U, p.y - 30f * U, p.x - 4f * U, p.y - 31f * U)
            lineTo(p.x + 4f * U, p.y - 31f * U)
            cubicTo(p.x + 5f * U, p.y - 30f * U, cuerpo.right - 1f * U, cuerpo.top - 4f * U, cuerpo.right + 1f * U, cuerpo.top + 0.5f * U)
            close()
        }
        val chim = Rect(p.x - 3.4f * U, p.y - 38f * U, p.x + 3.4f * U, p.y - 30.5f * U)
        val som = Path().apply {
            moveTo(p.x - 6.2f * U, chim.top + 0.8f * U)
            cubicTo(p.x - 6f * U, chim.top - 5f * U, p.x + 6f * U, chim.top - 5f * U, p.x + 6.2f * U, chim.top + 0.8f * U)
            close()
        }
        val asa = Path().apply {
            moveTo(cuerpo.left - 0.5f * U, cuerpo.top + 2f * U)
            cubicTo(cuerpo.left - 2f * U, p.y - 52f * U, cuerpo.right + 5f * U, p.y - 52f * U, cuerpo.right + 0.5f * U, cuerpo.top + 2f * U)
        }
        val silueta = Path().apply { addRect(aro); addRect(cuerpo); addPath(tej); addRect(chim); addPath(som) }
        if (!o) {
            clipRect(0f, 0f, s.w, s.tira) { sombraBlandaLibretaVapor(silueta, Offset(7f * U, 2.5f * U), l.sombra(0.3f), 5) }
            clipRect(0f, 0f, s.w, s.tira) { drawPath(asa, l.sombra(0.2f), style = Stroke(1.6f * U)) }
        }
        drawOval(l.sombra(0.45f), Offset(aro.left + 1f * U, p.y - 1.6f * U), Size(aro.width + 6f * U, 3.4f * U))
        // El asa de alambre, por detrás de la chimenea.
        drawPath(asa, chapa(P.HIERRO, p), style = Stroke(1.6f * U, cap = StrokeCap.Round))
        drawPath(asa, if (o) P.LLAMA.copy(alpha = 0.35f) else l.brillo(p, 0.5f), style = Stroke(0.5f * U))
        // El aro de la base y el cuerpo redondo (la luz a la izquierda de día; de noche, oscuro con el filo de la lente).
        drawRect(chapa(mezclaLibretaVapor(P.PINTURA, P.HOLLIN, 0.3f), p), aro.topLeft, aro.size)
        drawRect(chapa(P.PINTURA, p), cuerpo.topLeft, cuerpo.size)
        if (!o) {
            drawRect(l.brillo(p, 0.22f), Offset(cuerpo.left + 2.5f * U, cuerpo.top), Size(5f * U, cuerpo.height))
            drawRect(l.sombra(0.22f), Offset(cuerpo.right - 7f * U, cuerpo.top), Size(7f * U, cuerpo.height))
        } else {
            drawRect(P.LLAMA.copy(alpha = 0.28f), Offset(cuerpo.right - 2.2f * U, cuerpo.top + 2f * U), Size(1.6f * U, cuerpo.height - 4f * U))
        }
        // La pintura gastada donde se agarra: asoma la chapa.
        listOf(Offset(0.1f, 0.74f), Offset(0.78f, 0.2f), Offset(0.2f, 0.12f), Offset(0.66f, 0.92f)).forEachIndexed { k, f ->
            drawOval(chapa(P.HOJALATA, p).copy(alpha = 0.6f), Offset(cuerpo.left + cuerpo.width * f.x, cuerpo.top + cuerpo.height * f.y), Size((1.2f + 1.2f * azar(6600, k)) * U, 0.8f * U))
        }
        // Los aros de refuerzo arriba y abajo, y la costura con remaches a la izquierda.
        listOf(cuerpo.top + 1f * U, cuerpo.bottom - 3f * U).forEach { y ->
            drawRect(chapa(mezclaLibretaVapor(P.PINTURA, P.HOLLIN, 0.4f), p), Offset(cuerpo.left - 1f * U, y), Size(cuerpo.width + 2f * U, 2.4f * U))
            drawRect(if (o) P.LLAMA.copy(alpha = 0.25f) else l.brillo(p, 0.45f), Offset(cuerpo.left - 1f * U, y), Size(cuerpo.width * 0.5f, 0.7f * U))
        }
        drawPath(puntosLibretaVapor(List(5) { k -> Offset(cuerpo.left + 1.4f * U, cuerpo.top + 5f * U + 3.6f * U * k) }, 0.55f * U), chapa(mezclaLibretaVapor(P.PINTURA, P.HOJALATA, 0.45f), p))
        lentes(s, l, cuerpo)
        // El tejadillo, la chimenea con sus respiraderos y el sombrerete.
        drawPath(tej, chapa(mezclaLibretaVapor(P.PINTURA, P.HOLLIN, 0.2f), p))
        if (!o) clipPath(tej) { drawRect(l.brillo(p, 0.2f), Offset(cuerpo.left, p.y - 32f * U), Size(8f * U, 8f * U)) }
        drawRect(chapa(P.PINTURA, p), chim.topLeft, chim.size)
        for (k in 0 until 3) {
            val c = Offset(chim.left + chim.width * (0.22f + 0.28f * k), chim.top + chim.height * 0.58f)
            drawOval(if (o) P.LLAMA.copy(alpha = 0.9f) else l.c(P.HOLLIN, c), Offset(c.x - 0.8f * U, c.y - 1.5f * U), Size(1.6f * U, 3f * U))
        }
        drawPath(som, chapa(mezclaLibretaVapor(P.PINTURA, P.HOLLIN, 0.25f), p))
        if (!o) drawLine(l.brillo(p, 0.5f), Offset(p.x - 5f * U, chim.top - 1.5f * U), Offset(p.x - 1f * U, chim.top - 3f * U), 0.7f * U)
        drawCircle(chapa(mezclaLibretaVapor(P.PINTURA, P.HOJALATA, 0.2f), p), 1.4f * U, Offset(p.x, chim.top - 3.6f * U))
        // Las orejas del asa.
        listOf(Offset(cuerpo.left - 0.5f * U, cuerpo.top + 2f * U), Offset(cuerpo.right + 0.5f * U, cuerpo.top + 2f * U)).forEach { q ->
            drawCircle(chapa(mezclaLibretaVapor(P.PINTURA, P.HOLLIN, 0.3f), p), 1.8f * U, q)
            drawCircle(chapa(P.HOJALATA, p), 0.7f * U, q)
        }
    }

    /** El ojo de buey (en escorzo, mirando a la derecha) y la lente roja del costado izquierdo, con sus biseles de latón. */
    private fun DrawScope.lentes(s: SitioLibretaVapor, l: LuzLibretaVapor, cuerpo: Rect) {
        val U = s.F
        val o = l.oscuro
        val c = s.lente
        val rx = 5.6f * U; val ry = 7.6f * U
        // La lente roja del costado: un tubo corto con su vidrio, en escorzo hacia la izquierda.
        val cr = s.lenteRoja
        drawOval(if (o) l.noche(P.LATON_OSC, 0.3f, 0f, 0f) else l.c(P.LATON_OSC, cr), Offset(cr.x - 3.2f * U, cr.y - 5f * U), Size(6.4f * U, 10f * U))
        drawOval(if (o) P.ROJO_SENAL else mezclaLibretaVapor(P.ROJO, P.HOLLIN, 0.15f), Offset(cr.x - 2.6f * U, cr.y - 4.2f * U), Size(4.4f * U, 8.4f * U))
        if (o) drawOval(Color(0xFFFFB9A2), Offset(cr.x - 1.8f * U, cr.y - 2.6f * U), Size(1.8f * U, 4f * U))
        else drawOval(l.brillo(cr, 0.7f), Offset(cr.x - 1.9f * U, cr.y - 3.4f * U), Size(1.2f * U, 2.2f * U))
        // El ojo de buey: el bisel de latón, el vidrio y, de noche, la llama.
        drawOval(l.sombra(0.4f), Offset(c.x - rx + 1.2f * U, c.y - ry - 1f * U + 1.8f * U), Size(rx * 2f + 2.4f * U, ry * 2f + 2f * U))
        drawOval(if (o) l.noche(P.LATON, 0.75f, 0f, 0f) else l.c(P.LATON, c), Offset(c.x - rx - 1.2f * U, c.y - ry - 1.2f * U), Size(rx * 2f + 2.4f * U, ry * 2f + 2.4f * U))
        drawOval(if (o) l.noche(P.LATON_OSC, 0.6f, 0f, 0f) else l.c(P.LATON_OSC, c), Offset(c.x - rx - 0.3f * U, c.y - ry - 0.3f * U), Size(rx * 2f + 0.6f * U, ry * 2f + 0.6f * U))
        if (o) {
            drawOval(P.LLAMA, Offset(c.x - rx, c.y - ry), Size(rx * 2f, ry * 2f))
            drawOval(Color(0xFFFFE2A8), Offset(c.x - rx * 0.72f, c.y - ry * 0.72f), Size(rx * 1.44f, ry * 1.44f))
            drawOval(Color(0xFFFFF6E0), Offset(c.x - rx * 0.4f, c.y - ry * 0.42f), Size(rx * 0.8f, ry * 0.84f))
            drawOval(Color(0xFFFFB050).copy(alpha = 0.6f), Offset(c.x - rx * 0.86f, c.y - ry * 0.86f), Size(rx * 1.72f, ry * 1.72f), style = Stroke(0.8f * U))
            drawOval(Color(0xFFFFE0A0).copy(alpha = 0.85f), Offset(c.x - rx - 1.2f * U, c.y - ry - 1.2f * U), Size(rx * 2f + 2.4f * U, ry * 2f + 2.4f * U), style = Stroke(0.8f * U))
        } else {
            drawOval(mezclaLibretaVapor(P.PIZARRA, P.HOJALATA, 0.6f), Offset(c.x - rx, c.y - ry), Size(rx * 2f, ry * 2f))
            drawOval(mezclaLibretaVapor(P.HOLLIN, P.PIZARRA, 0.3f), Offset(c.x - rx * 0.6f, c.y - ry * 0.55f), Size(rx * 1.3f, ry * 1.25f))
            drawRect(mezclaLibretaVapor(P.LATON_OSC, P.HOLLIN, 0.7f), Offset(c.x - rx * 0.25f, c.y + ry * 0.22f), Size(rx * 0.5f, ry * 0.2f))
            drawArc(l.brillo(c, 0.9f), 195f, 75f, false, Offset(c.x - rx * 0.8f, c.y - ry * 0.8f), Size(rx * 1.6f, ry * 1.6f), style = Stroke(1.4f * U, cap = StrokeCap.Round))
            drawCircle(l.brillo(c, 0.95f), 0.7f * U, c + Offset(-rx * 0.36f, -ry * 0.44f))
        }
        // Las dos bisagras de la puerta de la lente, a la izquierda del ojo de buey.
        listOf(0.28f, 0.72f).forEach { f ->
            val y = cuerpo.top + cuerpo.height * f
            drawRect(if (o) l.noche(P.LATON_OSC, 0.35f, 0f, 0f) else l.c(P.LATON_OSC, c), Offset(cuerpo.left + 5.4f * U, y - 1.2f * U), Size(2f * U, 2.4f * U))
        }
    }

    // ---------------------------------------------------------------- delante

    /**
     * El listón de delante del tablero (donde apoya el pie del cuaderno) con su riel de latón y tres soportes, y el canto de la
     * tapa del pupitre debajo.
     */
    private fun DrawScope.liston(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        val U = s.U
        val x0 = s.izq - 3f * U; val x1 = s.der + 3f * U
        fun degradado(y: Float, base: Color, mas: Float = 0f) = Brush.horizontalGradient(listOf(l.c(base, Offset(x0, y), mas = mas),
            l.c(base, Offset(s.lente.x + 30f * U, y), mas = mas), l.c(base, Offset(s.cx, y), mas = mas), l.c(base, Offset(x1, y), mira = true, mas = mas)), x0, x1)
        // La sombra del listón en el tablero, arriba.
        drawRect(l.sombra(0.3f), Offset(s.izq, s.liston - 2f * U), Size(s.der - s.izq, 2f * U))
        // La cara de arriba (con luz) y la de delante, con su veta.
        drawRect(degradado(s.liston, P.CAOBA_LUZ, 0.12f), Offset(x0, s.liston), Size(x1 - x0, 3f * U))
        drawRect(degradado(s.liston + 6f * U, P.CAOBA), Offset(x0, s.liston + 3f * U), Size(x1 - x0, s.frente - s.liston - 3f * U))
        vetas(Rect(x0, s.liston + 3f * U, x1, s.frente), l.c(P.CAOBA_OSC, Offset(s.cx, s.frente)).copy(alpha = 0.35f), 6701, densidad = 0.9f, grosor = 0.6f)
        drawRect(l.brillo(Offset(s.lente.x, s.liston), 0.45f), Offset(x0, s.liston), Size(x1 - x0, 0.8f * U))
        drawRect(l.sombra(0.3f), Offset(x0, s.frente - 1.4f * U), Size(x1 - x0, 1.4f * U))
        // El riel de latón: la varilla y sus tres soportes.
        val yr = s.liston - 1.2f * U
        listOf(s.izq + 8f * U, s.cx, s.der - 8f * U).forEach { x ->
            val p = Offset(x, yr)
            drawRect(l.c(P.LATON_OSC, p), Offset(x - 1.5f * U, yr - 0.5f * U), Size(3f * U, 3.5f * U))
        }
        drawLine(l.sombra(0.35f), Offset(s.izq + 6f * U, yr + 1.4f * U), Offset(s.der - 6f * U, yr + 1.4f * U), 1.4f * U)
        drawLine(degradado(yr, P.LATON), Offset(s.izq + 6f * U, yr), Offset(s.der - 6f * U, yr), 1.6f * U, cap = StrokeCap.Round)
        drawLine(if (l.oscuro) degradado(yr, P.LATON_LUZ, 0.3f) else Brush.horizontalGradient(listOf(l.brillo(Offset(x0, yr), 0.9f), l.brillo(Offset(x1, yr), 0.5f)), x0, x1),
            Offset(s.izq + 6f * U, yr - 0.45f * U), Offset(s.der - 6f * U, yr - 0.45f * U), 0.5f * U)
        // El canto de la tapa del pupitre.
        drawRect(degradado(s.frente, P.CAOBA_OSC), Offset(s.izq - 1f * U, s.frente), Size(s.der - s.izq + 2f * U, s.faldon - s.frente))
        drawRect(l.brillo(Offset(s.lente.x, s.frente), 0.3f), Offset(s.izq - 1f * U, s.frente), Size(s.der - s.izq + 2f * U, 0.7f * U))
    }

    /**
     * El faldón del pupitre: el frente de caoba con el cajón ancho (su marco con luz arriba y a la izquierda), los dos tiradores
     * de concha de latón, el portatarjetas con su cartulina en blanco y la bocallave; el zócalo y la moldura de abajo.
     */
    private fun DrawScope.faldon(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        val U = s.U
        val x0 = s.izq + 2f * U; val x1 = s.der - 2f * U
        val ym = (s.faldon + s.zocalo) / 2f
        fun degradado(y: Float, base: Color, mas: Float = 0f) = Brush.horizontalGradient(listOf(l.c(base, Offset(x0, y), mas = mas),
            l.c(base, Offset(s.cx, y), mas = mas), l.c(base, Offset(x1, y), mira = false, mas = mas)), x0, x1)
        drawRect(degradado(ym, P.CAOBA), Offset(x0, s.faldon), Size(x1 - x0, s.zocalo - s.faldon))
        // La sombra del canto de la tapa en el faldón.
        drawRect(l.sombra(0.32f), Offset(x0, s.faldon), Size(x1 - x0, 2.5f * U))
        // El cajón: el frente un paso más claro, la veta, el bisel (luz arriba y a la izquierda, sombra abajo y a la derecha).
        val cajon = Rect(s.izq + 14f * U, s.faldon + 6f * U, s.der - 14f * U, s.zocalo - 6f * U)
        drawRect(degradado(cajon.center.y, mezclaLibretaVapor(P.CAOBA, P.CAOBA_LUZ, 0.25f)), cajon.topLeft, cajon.size)
        vetas(cajon, l.c(P.CAOBA_OSC, cajon.center).copy(alpha = 0.32f), 6801, densidad = 0.7f, grosor = 0.6f, ondulacion = 1.3f)
        drawRect(l.brillo(cajon.topLeft, 0.4f), cajon.topLeft, Size(cajon.width, 1f * U))
        drawRect(l.brillo(cajon.topLeft, 0.25f), cajon.topLeft, Size(1f * U, cajon.height))
        drawRect(l.sombra(0.4f), Offset(cajon.left, cajon.bottom - 1.2f * U), Size(cajon.width, 1.2f * U))
        drawRect(l.sombra(0.32f), Offset(cajon.right - 1.2f * U, cajon.top), Size(1.2f * U, cajon.height))
        if (l.oscuro) drawRect(l.filoFrio(Offset(cajon.right, cajon.center.y), 0.45f), Offset(cajon.right - 1.2f * U, cajon.top), Size(1.2f * U, cajon.height))
        // Los dos tiradores de concha de latón.
        listOf(cajon.left + cajon.width * 0.2f, cajon.right - cajon.width * 0.2f).forEach { x -> tirador(s, l, Offset(x, cajon.center.y)) }
        // El portatarjetas con su cartulina en blanco (un renglón a lápiz) y la bocallave.
        val pt = Rect(s.cx - 11f * U, cajon.top + 4f * U, s.cx + 11f * U, cajon.top + 13f * U)
        drawRect(l.sombra(0.35f), pt.topLeft + Offset(0.8f * U, 1f * U), pt.size)
        drawRect(l.c(P.LATON_OSC, pt.center), pt.topLeft, pt.size)
        drawRect(l.c(P.CARTULINA, pt.center, piso = 0.08f), Offset(pt.left + 1.4f * U, pt.top + 1.4f * U), Size(pt.width - 2.8f * U, pt.height - 2.4f * U))
        drawLine(l.c(P.LAPIZ, pt.center).copy(alpha = 0.5f), Offset(pt.left + 4f * U, pt.center.y + 0.6f * U), Offset(pt.right - 6f * U, pt.center.y + 0.3f * U), 0.5f * U)
        drawRect(l.brillo(pt.center, 0.7f), pt.topLeft, Size(pt.width, 0.7f * U))
        val bl = Offset(s.cx, cajon.bottom - 6f * U)
        drawOval(l.c(P.LATON, bl), Offset(bl.x - 2.6f * U, bl.y - 3.4f * U), Size(5.2f * U, 6.8f * U))
        drawOval(l.brillo(bl, 0.6f), Offset(bl.x - 2.2f * U, bl.y - 3f * U), Size(2.4f * U, 2f * U))
        drawCircle(l.c(P.HOLLIN, bl), 0.9f * U, bl - Offset(0f, 0.8f * U))
        drawRect(l.c(P.HOLLIN, bl), Offset(bl.x - 0.45f * U, bl.y - 0.6f * U), Size(0.9f * U, 2.2f * U))
        // El zócalo, un paso más adelante, con su moldura.
        drawRect(degradado(s.zocalo, P.CAOBA_OSC), Offset(s.izq, s.zocalo), Size(s.der - s.izq, s.suelo - s.zocalo))
        drawRect(degradado(s.zocalo, P.CAOBA_LUZ, 0.1f), Offset(s.izq, s.zocalo), Size(s.der - s.izq, 1.6f * U))
        drawRect(l.sombra(0.3f), Offset(s.izq, s.suelo - 1.2f * U), Size(s.der - s.izq, 1.2f * U))
        reposapies(s, l)
    }

    /**
     * El reposapiés de latón del pupitre alto: una barra delante del zócalo, sobre tres soportes, gastada en el medio por las botas;
     * su sombra con color en el zócalo y en el suelo.
     */
    private fun DrawScope.reposapies(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        val U = s.U
        val y = s.zocalo + 2.5f * U
        val x0 = s.izq + 16f * U; val x1 = s.der - 16f * U
        val soportes = listOf(x0 + 4f * U, s.cx, x1 - 4f * U)
        // La sombra de la barra en el zócalo y la de los soportes en el suelo.
        val d = l.caida(Offset(s.cx, y), 2.5f * U)
        drawLine(l.sombra(0.35f), Offset(x0, y + d.y + 1f * U), Offset(x1, y + d.y + 1f * U), 2.2f * U)
        soportes.forEach { x ->
            val p = Offset(x, y)
            drawRect(l.sombra(0.3f), Offset(x - 1.2f * U + d.x, y), Size(2.4f * U, s.suelo - y + 1f * U))
            drawRect(l.c(P.LATON_OSC, p), Offset(x - 1.2f * U, y), Size(2.4f * U, s.suelo - y))
            drawOval(l.c(P.LATON, p), Offset(x - 2.4f * U, s.suelo - 1.6f * U), Size(4.8f * U, 2.4f * U))
        }
        drawLine(Brush.horizontalGradient(listOf(l.c(P.LATON, Offset(x0, y), mas = 0.05f), l.c(P.LATON, Offset(s.cx, y)), l.c(P.LATON, Offset(x1, y), mira = true)), x0, x1),
            Offset(x0, y), Offset(x1, y), 2.4f * U, cap = StrokeCap.Round)
        drawLine(Brush.horizontalGradient(listOf(l.brillo(Offset(x0, y), 0.8f), l.brillo(Offset(s.cx, y), 0.6f), l.brillo(Offset(x1, y), 0.35f)), x0, x1),
            Offset(x0, y - 0.6f * U), Offset(x1, y - 0.6f * U), 0.6f * U)
        // Lo gastado por las botas: el latón más claro en el medio.
        drawLine(l.c(P.LATON_LUZ, Offset(s.cx, y)).copy(alpha = 0.6f), Offset(s.cx - 40f * U, y), Offset(s.cx + 30f * U, y), 1.2f * U, cap = StrokeCap.Round)
    }

    /** Un tirador de concha de latón: la placa, la concha (una media copa vista de frente) y su sombra con color. */
    private fun DrawScope.tirador(s: SitioLibretaVapor, l: LuzLibretaVapor, c: Offset) {
        val U = s.U
        val placa = Rect(c.x - 8f * U, c.y - 4.5f * U, c.x + 8f * U, c.y + 1.5f * U)
        drawRoundRect(l.c(P.LATON_OSC, c), placa.topLeft, placa.size, CornerRadius(1.6f * U))
        val concha = Path().apply {
            moveTo(c.x - 7f * U, c.y - 1.5f * U)
            cubicTo(c.x - 7f * U, c.y + 5.5f * U, c.x + 7f * U, c.y + 5.5f * U, c.x + 7f * U, c.y - 1.5f * U)
            close()
        }
        val d = l.caida(c, 1.6f * U)
        translate(d.x, d.y) { drawPath(concha, l.sombra(0.35f)) }
        drawPath(concha, l.c(P.LATON, c, mas = 0.05f))
        drawPath(Path().apply { moveTo(c.x - 5.5f * U, c.y + 0.2f * U); cubicTo(c.x - 5f * U, c.y + 3.8f * U, c.x + 1f * U, c.y + 4.2f * U, c.x + 3f * U, c.y + 3.4f * U) },
            l.brillo(c, 0.75f), style = Stroke(0.7f * U, cap = StrokeCap.Round))
        drawCircle(l.c(P.LATON_LUZ, c), 0.9f * U, Offset(c.x - 6f * U, c.y - 3f * U))
        drawCircle(l.c(P.LATON_LUZ, c), 0.9f * U, Offset(c.x + 6f * U, c.y - 3f * U))
    }
}
