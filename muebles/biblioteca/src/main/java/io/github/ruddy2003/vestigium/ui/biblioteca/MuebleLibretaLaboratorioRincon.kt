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
import androidx.compose.ui.graphics.drawscope.rotate
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaLab as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mancha
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas

/** Un cuadrilátero cerrado. */
internal fun cuadLab(a: Offset, b: Offset, c: Offset, d: Offset): Path = Path().apply {
    moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
}

/** Un punto entre [a] y [b]. */
internal fun entreLab(a: Offset, b: Offset, f: Float) = Offset(a.x + (b.x - a.x) * f, a.y + (b.y - a.y) * f)

/**
 * Lo fijo del rincón de la libreta de Laboratorio, que se pinta una vez por tamaño y modo: la pared (la pintura gris verdosa con la
 * canaleta de los cables y sus enchufes, el remate y el azulejo blanco frío), de noche la mancha fría del ventanillo de la puerta
 * con la malla del vidrio armado, la poyata (el copete, la encimera de resina negra con su canto y el mueble de laminado blanco con
 * sus cajones), la balanza analítica, el flexo y el dispensador de la cinta de muestras.
 */
internal object RinconLibretaLab {

    fun DrawScope.rincon(s: SitioLibretaLab, a: AireLibretaLab) {
        pintura(s, a)
        canaleta(s, a)
        azulejo(s, a)
        juntas(s, a)
        if (a.oscuro) ventanillo(s, a)
        sombrasEnLaPared(s, a)
        hojaPegada(s, a)
        cables(s, a)
        copete(s, a)
        encimera(s, a)
        mueble(s, a)
        tiradores(s, a)
        balanzaCuerpo(s, a)
        balanzaUrna(s, a)
        espatula(s, a)
        frascoLavador(s, a)
        flexoPie(s, a)
        flexoBrazo(s, a)
        flexoCabeza(s, a)
        dispensador(s, a)
    }

    /**
     * La hoja de calibración pegada en el azulejo, a la derecha del flexo, con dos tiras de cinta de carrocero: la cabecera de
     * color, la tabla y los renglones a lápiz (rayas, no letras). De noche le da el borde del charco del flexo.
     */
    private fun DrawScope.hojaPegada(s: SitioLibretaLab, a: AireLibretaLab) {
        val U = s.U
        val r = Rect(s.cx + 150f * U, 64f * U, s.cx + 186f * U, 112f * U)
        rotate(2.5f, r.center) {
            drawRect(a.sombra(if (a.oscuro) 0.45f else 0.18f), r.topLeft + Offset(2f * U, 2.5f * U), r.size)
            drawRect(s.pincel(a, P.PAPEL, r, 0.1f, 1f), r.topLeft, r.size)
            drawRect(s.en(a, P.CIAN, r.topLeft, 0f), Offset(r.left + 3f * U, r.top + 4f * U), Size(r.width - 6f * U, 4f * U))
            val raya = s.en(a, P.JUNTA, r.center, -0.15f)
            for (k in 0 until 4) drawRect(raya, Offset(r.left + 3f * U, r.top + 12f * U + k * 3.6f * U), Size(r.width * (0.5f + 0.35f * azar(41, k)), 0.7f * U))
            val t = Rect(r.left + 3f * U, r.top + 28f * U, r.right - 3f * U, r.bottom - 4f * U)
            drawRect(raya, t.topLeft, t.size, style = Stroke(0.6f * U))
            for (k in 1 until 4) drawRect(raya, Offset(t.left, t.top + t.height * k / 4f), Size(t.width, 0.5f * U))
            drawRect(raya, Offset(t.left + t.width * 0.4f, t.top), Size(0.5f * U, t.height))
            val cinta = s.en(a, Color(0xFFE6D9AE), r.topLeft, 0.05f)
            rotate(-12f, Offset(r.left + 2f * U, r.top)) { drawRect(cinta, Offset(r.left - 4f * U, r.top - 2.5f * U), Size(12f * U, 5f * U)) }
            rotate(14f, Offset(r.right - 2f * U, r.top)) { drawRect(cinta, Offset(r.right - 8f * U, r.top - 2.5f * U), Size(12f * U, 5f * U)) }
        }
    }

    /**
     * El frasco lavador de polietileno, de pie entre el atril y el flexo: el cuerpo blando y lechoso con su etiqueta en blanco, el
     * tapón y el pitorro curvo que sale hacia la izquierda.
     */
    private fun DrawScope.frascoLavador(s: SitioLibretaLab, a: AireLibretaLab) {
        val U = s.U
        val b = Rect(s.cx + 89f * U, 166f * U, s.cx + 107f * U, 203f * U)
        drawOval(a.sombra(if (a.oscuro) 0.55f else 0.35f), Offset(b.left + 2f * U, b.bottom - 3f * U), Size(b.width + 6f * U, 5f * U))
        val cuerpo = Color(0xFFE9EEEC)
        drawRoundRect(s.pincel(a, cuerpo, b, 0f), b.topLeft, b.size, CornerRadius(5f * U))
        drawRoundRect(s.en(a, cuerpo, b.center, 0.25f).copy(alpha = 0.7f), Offset(b.left + 2.5f * U, b.top + 4f * U), Size(2.4f * U, b.height - 9f * U), CornerRadius(1.2f * U))
        drawRect(s.en(a, P.CIAN, b.center, 0f), Offset(b.left, b.top + 15f * U), Size(b.width, 9f * U))
        drawRect(s.en(a, P.BLANCO, b.center, 0.1f), Offset(b.left + 3f * U, b.top + 17f * U), Size(b.width - 6f * U, 5f * U))
        // El tapón y el pitorro.
        val t = Rect(b.center.x - 5f * U, b.top - 6f * U, b.center.x + 5f * U, b.top + 1f * U)
        drawRoundRect(s.en(a, P.CIAN, t.center, -0.1f), t.topLeft, t.size, CornerRadius(1.5f * U))
        val p = Path().apply {
            moveTo(b.center.x, t.top); cubicTo(b.center.x, t.top - 10f * U, b.center.x - 6f * U, t.top - 12f * U, b.center.x - 13f * U, t.top - 4f * U)
        }
        drawPath(p, s.en(a, cuerpo, t.center, -0.05f), style = Stroke(1.6f * U, cap = StrokeCap.Round))
        drawRect(a.filo(0.7f, s.kFlexo(b.topLeft)), Offset(b.left + 1f * U, b.top + 2f * U), Size(b.width - 2f * U, 1f * U))
    }

    // ------------------------------------------------------------------ la pared

    /** La pintura mate gris verdosa de arriba, con la mancha clara de los tubos (de día) y sus pinceladas. */
    private fun DrawScope.pintura(s: SitioLibretaLab, a: AireLibretaLab) {
        val U = s.U
        val r = Rect(0f, 0f, s.w, s.remate)
        drawRect(s.pincel(a, P.PINTURA, r, 0f, 1f), r.topLeft, r.size)
        val b = Rect(0f, r.top + r.height * 0.55f, s.w, r.bottom)
        drawRect(s.pincel(a, P.PINTURA, b, -0.06f, 1f), b.topLeft, b.size)
        pinceladas(r, if (a.oscuro) P.NOCHE else Color(0xFF7E928A), 811, 14, U, if (a.oscuro) 0.12f else 0.1f)
        pinceladas(r, if (a.oscuro) Color(0xFF2E4A50) else Color(0xFFC3D1CA), 812, 9, U, 0.08f)
    }

    /** La canaleta blanca de los cables, de lado a lado, con su tapa, sus juntas y los enchufes que salen de ella. */
    private fun DrawScope.canaleta(s: SitioLibretaLab, a: AireLibretaLab) {
        val U = s.U
        val r = Rect(0f, s.canaletaArriba, s.w, s.canaletaAbajo)
        // La sombra en la pared, abajo (de día) y la de contacto.
        drawRect(a.sombra(if (a.oscuro) 0.4f else 0.22f), Offset(0f, r.bottom), Size(s.w, 3.2f * U))
        drawRect(a.sombra(if (a.oscuro) 0.3f else 0.12f), Offset(0f, r.bottom + 3.2f * U), Size(s.w, 2.4f * U))
        drawRect(s.pincel(a, P.PVC, r, 0f, 1f), r.topLeft, r.size)
        val arriba = Rect(r.left, r.top, r.right, r.top + 2.6f * U)
        drawRect(s.pincel(a, P.PVC, arriba, 0.35f, 1f), arriba.topLeft, arriba.size)
        val abajo = Rect(r.left, r.bottom - 2.4f * U, r.right, r.bottom)
        drawRect(s.pincel(a, P.CANTO_PVC, abajo, -0.1f, 1f), abajo.topLeft, abajo.size)
        // Las juntas de los tramos y las dos cajas de derivación por donde salen los cables.
        var x = s.cx - 157f * U
        while (x < s.w) {
            drawRect(s.en(a, P.CANTO_PVC, Offset(x, r.center.y), -0.15f), Offset(x, r.top), Size(1.1f * U, r.height))
            x += 141f * U
        }
        for (cx in floatArrayOf(s.cx - 132f * U, s.cx + 104f * U)) caja(s, a, Offset(cx, r.bottom + 1f * U))
    }

    /** Una caja de derivación bajo la canaleta: la caja gris, su tapa con el tornillo y el prensaestopas negro del cable. */
    private fun DrawScope.caja(s: SitioLibretaLab, a: AireLibretaLab, c: Offset) {
        val U = s.U
        val m = Rect(c.x - 7f * U, c.y - 4f * U, c.x + 7f * U, c.y + 6f * U)
        drawRect(a.sombra(0.25f), m.topLeft + Offset(1f * U, 1.4f * U), m.size)
        drawRect(s.en(a, P.LAMINADO_OSC, c, 0f), m.topLeft, m.size)
        drawRect(s.en(a, P.PVC, c, 0.15f), Offset(m.left + 1f * U, m.top), Size(m.width - 2f * U, 2f * U))
        drawRect(s.en(a, P.CANTO_PVC, c, -0.1f), Offset(m.left, m.bottom - 1f * U), Size(m.width, 1f * U))
        drawCircle(s.en(a, P.ACERO, c, 0f), 1f * U, Offset(c.x, c.y + 1.5f * U))
        drawRect(s.en(a, P.PIZARRA, c, -0.2f), Offset(c.x - 2.2f * U, m.bottom), Size(4.4f * U, 2.6f * U))
    }

    /**
     * El azulejo blanco frío, de 30 por 30, con el remate arriba: cada pieza con su color apenas distinto, el esmalte con su brillo
     * arriba a la izquierda (de día) y su canto. De noche, el charco del flexo lo vira a crema y lo demás se hunde.
     */
    private fun DrawScope.azulejo(s: SitioLibretaLab, a: AireLibretaLab) {
        val U = s.U
        val rem = Rect(0f, s.remate, s.w, s.azulejo)
        drawRect(s.pincel(a, P.AZULEJO, rem, 0.05f), rem.topLeft, rem.size)
        drawRect(s.pincel(a, P.AZULEJO, Rect(0f, rem.top, s.w, rem.top + 1.6f * U), 0.4f), rem.topLeft, Size(s.w, 1.6f * U))
        drawRect(s.pincel(a, P.JUNTA, Rect(0f, rem.bottom - 1.6f * U, s.w, rem.bottom), -0.1f), Offset(0f, rem.bottom - 1.6f * U), Size(s.w, 1.6f * U))
        val x0 = s.cx + 15f * U - s.lado * 7f
        var fila = 0
        var y = s.azulejo
        while (y < s.copete) {
            var x = x0; var col = 0
            val y1 = minOf(y + s.lado, s.copete)
            while (x < s.w) {
                val t = Rect(maxOf(x, 0f), y, minOf(x + s.lado, s.w), y1)
                if (t.width > 0.5f) {
                    val k = azar(fila * 31 + col, 7)
                    val c = mezcla(P.AZULEJO, if (k > 0.5f) P.VIDRIO else P.JUNTA, 0.12f * k)
                    drawRect(s.pincel(a, c, t, 0f, 1f), t.topLeft, t.size)
                    // El esmalte: el canto de arriba y el de la izquierda, más claros (de noche, solo cerca del flexo).
                    val brillo = s.en(a, Color.White, t.topLeft, 0f, 1f).copy(alpha = if (a.oscuro) 0.5f * s.kFlexo(t.center) else 0.55f + 0.25f * k)
                    drawRect(brillo, Offset(t.left + 0.6f * U, y + 0.6f * U), Size(t.width - 2.4f * U, 0.9f * U))
                    drawRect(brillo, Offset(t.left + 0.6f * U, y + 0.6f * U), Size(0.9f * U, t.height - 2.4f * U))
                    drawRect(s.en(a, P.JUNTA, t.center, -0.05f).copy(alpha = 0.55f), Offset(t.left, y1 - 1.6f * U), Size(t.width, 1.2f * U))
                    drawRect(s.en(a, P.JUNTA, t.center, 0f).copy(alpha = 0.4f), Offset(minOf(x + s.lado, s.w) - 1.4f * U, y), Size(1f * U, y1 - y))
                }
                x += s.lado; col++
            }
            y += s.lado; fila++
        }
    }

    /** Las juntas grises del azulejo, con la luz de cada lugar. */
    private fun DrawScope.juntas(s: SitioLibretaLab, a: AireLibretaLab) {
        val U = s.U
        val alto = Rect(0f, s.azulejo, s.w, s.copete)
        var y = s.azulejo + s.lado
        while (y < s.copete) {
            val r = Rect(0f, y - 0.55f * U, s.w, y + 0.55f * U)
            drawRect(s.pincel(a, P.JUNTA, r, -0.08f), r.topLeft, r.size)
            y += s.lado
        }
        var x = s.cx + 15f * U - s.lado * 7f
        while (x < s.w) {
            if (x > 0f) {
                val r = Rect(x - 0.55f * U, alto.top, x + 0.55f * U, alto.bottom)
                drawRect(s.pincelAlto(a, P.JUNTA, r, -0.08f), r.topLeft, r.size)
            }
            x += s.lado
        }
    }

    /**
     * De noche, la luz fría del pasillo que entra por el ventanillo de vidrio armado de la puerta, fuera del cuadro a la izquierda:
     * no un velo sino la pared misma, más clara y virada al frío donde le da, con la malla del alambre en su sombra fina, el borde
     * que se quiebra en el remate y en la canaleta (que sale de la pared) y la penumbra de un paso.
     */
    private fun DrawScope.ventanillo(s: SitioLibretaLab, a: AireLibretaLab) {
        val U = s.U
        val q = s.ventanillo
        fun anillo(d: Float) = cuadLab(q[0] + Offset(-d * U, -d * U), q[1] + Offset(d * U, -d * U), q[2] + Offset(d * U, d * U), q[3] + Offset(-d * U, d * U))
        val lejos = anillo(7f)
        val fuera = anillo(3.5f)
        val dentro = cuadLab(q[0], q[1], q[2], q[3])
        val c = entreLab(q[0], q[2], 0.5f)
        fun fria(col: Color, f: Float) = mezcla(mezcla(col, P.NOCHE, 0.6f), P.FRIO, f)
        // La penumbra: dos pasos entre la pared a oscuras y la mancha.
        fun media(col: Color, k: Float) = mezcla(s.en(a, col, c), fria(col, 0.26f), k)
        // La luz, más viva del lado de la puerta (la izquierda).
        val viva = Brush.horizontalGradient(listOf(P.FRIO.copy(alpha = 0.12f), P.FRIO.copy(alpha = 0f)), startX = q[0].x, endX = q[1].x)
        // La pintura y el azulejo, cada uno en su plano.
        clipRect(0f, s.canaletaAbajo, s.w, s.remate) {
            drawPath(lejos, media(P.PINTURA, 0.2f)); drawPath(fuera, media(P.PINTURA, 0.5f)); drawPath(dentro, fria(P.PINTURA, 0.26f))
            drawPath(dentro, viva)
        }
        clipRect(0f, s.azulejo, s.w, s.copete) {
            drawPath(lejos, media(P.AZULEJO, 0.2f)); drawPath(fuera, media(P.AZULEJO, 0.5f)); drawPath(dentro, fria(P.AZULEJO, 0.26f))
            drawPath(dentro, viva)
            clipPath(lejos) {
                val junta = fria(P.JUNTA, 0.12f)
                val esmalte = fria(Color.White, 0.3f)
                var y = s.azulejo
                while (y < s.copete) {
                    if (y > s.azulejo) drawRect(junta, Offset(0f, y - 0.55f * U), Size(s.w, 1.1f * U))
                    drawRect(esmalte, Offset(0f, y + 0.9f * U), Size(s.w, 0.8f * U))
                    y += s.lado
                }
                var x = s.cx + 15f * U - s.lado * 7f
                while (x < s.w) { drawRect(junta, Offset(x - 0.55f * U, s.azulejo), Size(1.1f * U, s.copete - s.azulejo)); x += s.lado }
            }
        }
        // El remate y la canaleta salen de la pared: ahí la mancha se corre a la izquierda y se quiebra.
        val corrida = Path().apply { addPath(dentro, Offset(-4f * U, -1.5f * U)) }
        clipRect(0f, s.remate, s.w, s.azulejo) { drawPath(corrida, fria(P.AZULEJO, 0.32f)) }
        val canal = Path().apply { addPath(dentro, Offset(-7f * U, -2.5f * U)) }
        clipRect(0f, s.canaletaArriba, s.w, s.canaletaAbajo) {
            drawPath(canal, fria(P.PVC, 0.3f))
            clipPath(canal) { drawRect(fria(Color.White, 0.42f), Offset(0f, s.canaletaArriba), Size(s.w, 2.6f * U)) }
        }
        // La malla del alambre: su sombra, apenas más honda que la mancha (manda la luz, no la reja), en las dos direcciones del vidrio.
        val malla = Path()
        val n = 12
        for (i in 1 until n) {
            val f = i / n.toFloat()
            val p0 = entreLab(q[0], q[1], f); val p1 = entreLab(q[3], q[2], f)
            malla.moveTo(p0.x, p0.y); malla.lineTo(p1.x, p1.y)
            val r0 = entreLab(q[0], q[3], f); val r1 = entreLab(q[1], q[2], f)
            malla.moveTo(r0.x, r0.y); malla.lineTo(r1.x, r1.y)
        }
        clipRect(0f, s.canaletaAbajo, s.w, s.copete) {
            clipPath(dentro) { drawPath(malla, P.NOCHE.copy(alpha = 0.16f), style = Stroke(0.5f * U)) }
        }
        mancha(c, 40f * U, P.FRIO.copy(alpha = 0.06f))
    }

    /**
     * Las sombras de lo fijo en la pared: de día, la de la balanza y la del flexo, abajo a la derecha (los tubos están arriba a la
     * izquierda); de noche, la del flexo con su propia luz no cae en la pared, y la balanza deja la suya a la derecha por el frío.
     */
    private fun DrawScope.sombrasEnLaPared(s: SitioLibretaLab, a: AireLibretaLab) {
        val U = s.U
        val b = s.balanza
        clipRect(0f, s.azulejo, s.w, s.copete) {
            val d = if (a.oscuro) Offset(10f * U, 3f * U) else Offset(9f * U, 6f * U)
            drawPath(cuadLab(Offset(b.left + 6f * U, b.top) + d, Offset(b.right, b.top) + d, Offset(b.right + d.x, s.copete), Offset(b.left + d.x, s.copete)),
                a.sombra(if (a.oscuro) 0.38f else 0.2f))
            drawPath(cuadLab(Offset(b.left + 6f * U, b.top) + d * 1.6f, Offset(b.right, b.top) + d * 1.6f, Offset(b.right + d.x * 1.6f, s.copete), Offset(b.left + d.x * 1.6f, s.copete)),
                a.sombra(if (a.oscuro) 0.16f else 0.08f))
        }
        if (!a.oscuro) {
            val d = Offset(8f * U, 7f * U)
            val brazo = Path().apply {
                moveTo(s.flexoPie.x + d.x, s.flexoPie.y - 12f * U); lineTo(s.codo.x + d.x, s.codo.y + d.y); lineTo(s.cabeza.x + d.x, s.cabeza.y + d.y)
            }
            clipRect(0f, s.canaletaAbajo, s.w, s.copete) {
                drawPath(brazo, a.sombra(0.16f), style = Stroke(3.2f * U, cap = StrokeCap.Round))
                drawCircle(a.sombra(0.14f), 12f * U, entreLab(s.cabeza, s.boca, 0.6f) + d * 1.2f)
            }
        }
    }

    /** Los cables: el de la balanza baja de la canaleta por detrás; el del flexo, a su enchufe. */
    private fun DrawScope.cables(s: SitioLibretaLab, a: AireLibretaLab) {
        val U = s.U
        val b = s.balanza
        val x1 = s.cx - 132f * U
        val cable = Path().apply {
            moveTo(x1, s.canaletaAbajo + 9f * U)
            cubicTo(x1 + 2f * U, 60f * U, b.right - 4f * U, 70f * U, b.right - 12f * U, b.top + 30f * U)
        }
        drawPath(cable, a.sombra(0.2f), style = Stroke(2.4f * U))
        drawPath(cable, s.en(a, P.PIZARRA, Offset(x1, 60f * U), -0.1f), style = Stroke(1.6f * U))
        val x2 = s.cx + 104f * U
        val cable2 = Path().apply {
            moveTo(x2, s.canaletaAbajo + 9f * U)
            cubicTo(x2 - 3f * U, 90f * U, s.flexoPie.x - 16f * U, 150f * U, s.flexoPie.x - 12f * U, s.fondo + 2f * U)
        }
        drawPath(cable2, a.sombra(0.2f), style = Stroke(2.4f * U))
        drawPath(cable2, s.en(a, P.PIZARRA, Offset(x2, 120f * U), -0.1f), style = Stroke(1.6f * U))
    }

    // ------------------------------------------------------------------ la poyata

    /** El copete de resina contra la pared, con su filo de arriba. */
    private fun DrawScope.copete(s: SitioLibretaLab, a: AireLibretaLab) {
        val U = s.U
        val r = Rect(0f, s.copete, s.w, s.fondo)
        drawRect(s.pincel(a, P.RESINA, r, 0.05f, 1f), r.topLeft, r.size)
        drawRect(s.pincel(a, P.RESINA_LUZ, Rect(0f, r.top, s.w, r.top + 1.4f * U), 0.2f, 1f), r.topLeft, Size(s.w, 1.4f * U))
        drawRect(a.sombra(0.35f), Offset(0f, r.top - 1.2f * U), Size(s.w, 1.2f * U))
    }

    /**
     * La cara de la encimera de resina negra, semimate: de día el reflejo largo y blando de los tubos, a la izquierda; de noche el
     * charco del flexo (que en la resina se ve como un brillo cálido) y, a la izquierda, la mancha fría del ventanillo; el canto
     * de delante con su filo.
     */
    private fun DrawScope.encimera(s: SitioLibretaLab, a: AireLibretaLab) {
        val U = s.U
        val r = Rect(0f, s.fondo, s.w, s.delante)
        drawRect(s.pincel(a, P.RESINA, r, 0f, 1f), r.topLeft, r.size)
        if (!a.oscuro) {
            drawRect(Brush.horizontalGradient(listOf(P.RESINA_LUZ.copy(alpha = 0f), mezcla(P.RESINA_LUZ, P.INOX, 0.3f), P.RESINA_LUZ.copy(alpha = 0f)),
                startX = s.cx - 260f * U, endX = s.cx + 20f * U), Offset(0f, r.top + 2f * U), Size(s.w, r.height - 5f * U))
        } else {
            // El brillo del flexo en la resina, bajo la boca de la pantalla, y la mancha fría que entra por la izquierda.
            val c = Offset(s.bombilla.x - 34f * U, r.center.y)
            drawOval(Brush.radialGradient(listOf(mezcla(P.RESINA_LUZ, P.FLEXO, 0.45f), mezcla(P.RESINA, P.FLEXO, 0.12f), s.en(a, P.RESINA, c)), c, 70f * U),
                Offset(c.x - 70f * U, r.top), Size(140f * U, r.height))
            val q = listOf(Offset(s.cx - 236f * U, r.top + 1f * U), Offset(s.cx - 142f * U, r.top + 1f * U), Offset(s.cx - 156f * U, r.bottom - 1f * U), Offset(s.cx - 254f * U, r.bottom - 1f * U))
            val fria = mezcla(mezcla(P.RESINA_LUZ, P.NOCHE, 0.3f), P.FRIO, 0.16f)
            drawPath(cuadLab(q[0] + Offset(-2f * U, 0f), q[1] + Offset(2f * U, 0f), q[2] + Offset(2f * U, 0f), q[3] + Offset(-2f * U, 0f)), mezcla(fria, s.en(a, P.RESINA, q[1]), 0.5f))
            drawPath(cuadLab(q[0], q[1], q[2], q[3]), fria)
        }
        // El canto de delante: su cara, el filo de arriba y la sombra que deja en el mueble.
        val c = Rect(0f, s.delante, s.w, s.canto)
        drawRect(s.pincel(a, P.RESINA, c, -0.1f, 1f), c.topLeft, c.size)
        drawRect(s.pincel(a, P.RESINA_LUZ, Rect(0f, c.top, s.w, c.top + 1.3f * U), if (a.oscuro) 0.05f else 0.3f, 1f), c.topLeft, Size(s.w, 1.3f * U))
        if (a.oscuro) {
            // El charco y la mancha fría llegan al borde y bajan por el canto: el filo cálido bajo el charco, el frío a la izquierda.
            val x = s.bombilla.x - 34f * U
            drawRect(Brush.horizontalGradient(listOf(P.FLEXO.copy(alpha = 0f), mezcla(P.RESINA_LUZ, P.FLEXO, 0.55f), P.FLEXO.copy(alpha = 0f)),
                startX = x - 62f * U, endX = x + 62f * U), Offset(x - 62f * U, c.top), Size(124f * U, 1.6f * U))
            drawRect(Brush.horizontalGradient(listOf(P.FLEXO.copy(alpha = 0f), mezcla(P.RESINA, P.FLEXO, 0.16f), P.FLEXO.copy(alpha = 0f)),
                startX = x - 70f * U, endX = x + 70f * U), Offset(x - 70f * U, c.top + 1.6f * U), Size(140f * U, c.height - 1.6f * U))
            val fria = mezcla(mezcla(P.RESINA_LUZ, P.NOCHE, 0.3f), P.FRIO, 0.22f)
            drawRect(fria, Offset(s.cx - 258f * U, c.top), Size(100f * U, 1.4f * U))
            drawRect(mezcla(fria, s.en(a, P.RESINA, c.center), 0.6f), Offset(s.cx - 260f * U, c.top + 1.4f * U), Size(100f * U, c.height - 1.4f * U))
        }
        drawRect(a.sombra(if (a.oscuro) 0.85f else 0.55f), Offset(0f, s.canto), Size(s.w, s.mueble - s.canto))
    }

    /**
     * El mueble de abajo, de laminado blanco: cajones de 92 de ancho con su canto de PVC gris, la sombra del vuelo de la encimera
     * arriba y la luz de los tubos que baja. De noche, el vuelo de la encimera le tapa el flexo: solo le llega el rebote.
     */
    private fun DrawScope.mueble(s: SitioLibretaLab, a: AireLibretaLab) {
        val U = s.U
        val r = Rect(0f, s.mueble, s.w, s.h)
        val rebote = 0.3f
        drawRect(s.pincel(a, P.LAMINADO_OSC, r, -0.1f, 1f, rebote), r.topLeft, r.size)
        var x = s.cx - 46f * U - 92f * U * 3
        while (x < s.w) {
            val c = Rect(x + 1.5f * U, s.mueble + 2f * U, x + 92f * U - 1.5f * U, s.h + 4f * U)
            if (c.right > 0f) {
                drawRect(s.pincel(a, P.LAMINADO, c, 0f, 1f, rebote), c.topLeft, c.size)
                drawRect(s.pincel(a, P.CANTO_PVC, Rect(c.left, c.top, c.right, c.top + 1.3f * U), 0.1f, 1f, rebote), c.topLeft, Size(c.width, 1.3f * U))
                drawRect(s.en(a, P.CANTO_PVC, Offset(c.left, c.center.y), 0.15f, 0.5f, rebote), c.topLeft, Size(1.2f * U, c.height))
                drawRect(s.en(a, P.CANTO_PVC, Offset(c.right, c.center.y), -0.2f, 0.5f, rebote), Offset(c.right - 1.4f * U, c.top), Size(1.4f * U, c.height))
                // La sombra del vuelo de la encimera, arriba del frente.
                drawRect(a.sombra(if (a.oscuro) 0.4f else 0.2f), c.topLeft, Size(c.width, 5f * U))
                // De noche, el frío del pasillo, que viene rasante de la izquierda: el canto izquierdo de cada cajón y un poco del frente.
                val k = s.kFrio(Offset(c.left, c.center.y))
                if (a.oscuro && k > 0.05f) {
                    drawRect(Brush.horizontalGradient(listOf(a.frio(0.16f, k), Color.Transparent), startX = c.left, endX = c.left + 34f * U),
                        Offset(c.left, c.top + 5f * U), Size(34f * U, c.height - 5f * U))
                    drawRect(a.frio(0.55f, k), Offset(c.left, c.top + 3f * U), Size(1.2f * U, c.height - 3f * U))
                }
            }
            x += 92f * U
        }
        pinceladas(r, if (a.oscuro) P.NOCHE else P.LAMINADO_OSC, 823, 10, U, 0.1f)
    }

    /** Los herrajes de los cajones: el tirador de acero, el portaetiquetas con su cartulina en blanco y, en uno, la cerradura. */
    private fun DrawScope.tiradores(s: SitioLibretaLab, a: AireLibretaLab) {
        val U = s.U
        var x = s.cx - 46f * U - 92f * U * 3
        var k = 0
        while (x < s.w) {
            val m = x + 46f * U
            if (m > -40f * U && m < s.w + 40f * U) {
                val y = s.mueble + 21f * U
                // El tirador: las dos patas, la barra y su sombra en el frente.
                val t = Rect(m - 17f * U, y - 1.6f * U, m + 17f * U, y + 1.6f * U)
                drawRoundRect(a.sombra(if (a.oscuro) 0.5f else 0.3f), t.topLeft + Offset(1.5f * U, 2.6f * U), t.size, CornerRadius(1.6f * U))
                val rb = 0.4f
                drawRect(s.en(a, P.ACERO_OSC, t.center, 0f, 0.5f, rb), Offset(t.left + 2f * U, y - 1f * U), Size(2f * U, 4.2f * U))
                drawRect(s.en(a, P.ACERO_OSC, t.center, 0f, 0.5f, rb), Offset(t.right - 4f * U, y - 1f * U), Size(2f * U, 4.2f * U))
                drawRoundRect(s.pincel(a, P.ACERO, t, 0f, 1f, rb), t.topLeft, t.size, CornerRadius(1.6f * U))
                drawRect(s.en(a, P.INOX_LUZ, t.center, 0.2f, 0.5f, 0.7f).copy(alpha = if (a.oscuro) 0.6f else 0.9f), Offset(t.left + 1.5f * U, t.top + 0.5f * U), Size(t.width - 3f * U, 0.8f * U))
                // El portaetiquetas, arriba, con la cartulina en blanco.
                val p = Rect(m - 11f * U, s.mueble + 7f * U, m + 11f * U, s.mueble + 14f * U)
                drawRect(s.en(a, P.ACERO, p.center, -0.05f, 0.5f, rb), p.topLeft, p.size)
                drawRect(s.en(a, if (k % 3 == 1) Color(0xFFF2E7C8) else P.BLANCO, p.center, 0.05f, 0.5f, rb), Offset(p.left + 1.2f * U, p.top + 1.2f * U), Size(p.width - 2.4f * U, p.height - 1.8f * U))
                if (k % 2 == 0) {
                    val c = Offset(m + 34f * U, s.mueble + 10.5f * U)
                    drawCircle(s.en(a, P.ACERO, c, 0.05f, 0.5f, rb), 2.3f * U, c)
                    drawRect(s.en(a, P.ACERO_OSC, c, -0.3f, 0.5f, rb), Offset(c.x - 0.35f * U, c.y - 1.4f * U), Size(0.7f * U, 2.8f * U))
                }
            }
            x += 92f * U; k++
        }
    }

    // ------------------------------------------------------------------ la balanza analítica

    /** El cuerpo de la balanza: la tapa de arriba, el frente inclinado con la pantalla apagada (sin cifras) y las teclas, las patas. */
    private fun DrawScope.balanzaCuerpo(s: SitioLibretaLab, a: AireLibretaLab) {
        val U = s.U
        val b = s.balanza
        val cuerpo = Rect(b.left, b.bottom - 30f * U, b.right, b.bottom)
        // Su sombra en la resina: de día abajo a la derecha; de noche, la que le da el frío, a la derecha.
        drawOval(a.sombra(if (a.oscuro) 0.6f else 0.4f), Offset(cuerpo.left + 6f * U, b.bottom - 3f * U), Size(cuerpo.width + 10f * U, 8f * U))
        drawRect(s.pincel(a, P.LAMINADO, cuerpo, 0f, 1f), cuerpo.topLeft, cuerpo.size)
        // La tapa de arriba, que se ve desde arriba, y el frente inclinado.
        val arriba = Rect(b.left, cuerpo.top, b.right, cuerpo.top + 4f * U)
        drawRect(s.pincel(a, P.LAMINADO, arriba, 0.25f, 1f), arriba.topLeft, arriba.size)
        val frente = cuadLab(Offset(b.left + 4f * U, cuerpo.top + 9f * U), Offset(b.right - 4f * U, cuerpo.top + 9f * U), Offset(b.right, b.bottom - 3f * U), Offset(b.left, b.bottom - 3f * U))
        drawPath(frente, s.pincel(a, P.LAMINADO_OSC, cuerpo, -0.05f, 1f))
        val pan = Rect(b.left + 12f * U, cuerpo.top + 12f * U, b.left + 46f * U, cuerpo.top + 22f * U)
        drawRoundRect(s.en(a, P.PIZARRA, pan.center, -0.4f), pan.topLeft, pan.size, CornerRadius(1.2f * U))
        drawRoundRect(if (a.oscuro) Color(0xFF173A3A) else Color(0xFF7D8F86), Offset(pan.left + 1.4f * U, pan.top + 1.4f * U), Size(pan.width - 2.8f * U, pan.height - 2.8f * U), CornerRadius(0.8f * U))
        drawRect(Color.White.copy(alpha = if (a.oscuro) 0.06f else 0.22f), Offset(pan.left + 2f * U, pan.top + 1.8f * U), Size(pan.width - 4f * U, 1.4f * U))
        for (k in 0 until 4) {
            val c = Offset(b.left + 54f * U + k * 7.5f * U, cuerpo.top + 17f * U)
            drawCircle(s.en(a, P.GRIS_PLASTICO, c, -0.1f), 2.3f * U, c)
            drawCircle(s.en(a, if (k == 0) P.CIAN else P.LAMINADO, c, 0.1f), 1.5f * U, c - Offset(0.3f * U, 0.4f * U))
        }
        // El nivel de burbuja, en la esquina, y la tira de luz del canto de la izquierda (de noche, el frío).
        drawCircle(s.en(a, P.ACERO, Offset(b.right - 9f * U, cuerpo.top + 4.8f * U), 0f), 2.4f * U, Offset(b.right - 9f * U, cuerpo.top + 5.6f * U))
        drawCircle(s.en(a, P.VIDRIO, Offset(b.right - 9f * U, cuerpo.top + 4.8f * U), 0.1f), 1.5f * U, Offset(b.right - 9f * U, cuerpo.top + 5.6f * U))
        drawRect(a.claro(0.5f), cuerpo.topLeft, Size(1.4f * U, cuerpo.height))
        drawRect(a.frio(0.75f, s.kFrio(cuerpo.topLeft)), cuerpo.topLeft, Size(2.2f * U, cuerpo.height))
        drawRect(a.frio(0.4f, s.kFrio(cuerpo.topLeft)), cuerpo.topLeft, Size(cuerpo.width * 0.4f, 1.6f * U))
        drawRect(s.en(a, P.LAMINADO_OSC, cuerpo.center, -0.25f), Offset(cuerpo.right - 1.6f * U, cuerpo.top), Size(1.6f * U, cuerpo.height))
    }

    /**
     * La urna de vidrio de la balanza: los perfiles de acero, el platillo con la navecilla de pesar, los vidrios con su reflejo y,
     * de noche, el frío del ventanillo en el vidrio de la izquierda y en el de arriba.
     */
    private fun DrawScope.balanzaUrna(s: SitioLibretaLab, a: AireLibretaLab) {
        val U = s.U
        val b = s.balanza
        val u = Rect(b.left + 4f * U, b.top, b.right - 4f * U, b.bottom - 30f * U)
        val fondo = s.en(a, P.AZULEJO, u.center, -0.06f)
        drawRect(mezcla(fondo, s.en(a, P.VIDRIO, u.center, 0.1f), 0.35f), u.topLeft, u.size)
        // La cara de arriba de la urna (se ve desde arriba).
        val cima = cuadLab(Offset(u.left, u.top), Offset(u.right, u.top), Offset(u.right - 3f * U, u.top - 5f * U), Offset(u.left + 3f * U, u.top - 5f * U))
        drawPath(cima, mezcla(s.en(a, P.VIDRIO, u.topLeft, 0.2f), fondo, 0.3f))
        // El platillo y la navecilla de pesar.
        val c = Offset(u.center.x - 2f * U, u.bottom - 12f * U)
        drawRect(s.en(a, P.ACERO_OSC, c, 0f), Offset(c.x - 1.2f * U, c.y), Size(2.4f * U, 12f * U))
        drawOval(a.sombra(0.25f), Offset(c.x - 18f * U, u.bottom - 4f * U), Size(36f * U, 4f * U))
        drawOval(s.en(a, P.INOX_OSC, c, 0f), Offset(c.x - 17f * U, c.y - 3f * U), Size(34f * U, 7f * U))
        drawOval(s.en(a, P.INOX, c, 0.15f), Offset(c.x - 16f * U, c.y - 3.4f * U), Size(32f * U, 5.6f * U))
        val nave = cuadLab(Offset(c.x - 9f * U, c.y - 2f * U), Offset(c.x + 9f * U, c.y - 2f * U), Offset(c.x + 7f * U, c.y - 7f * U), Offset(c.x - 7f * U, c.y - 7f * U))
        drawPath(nave, s.en(a, P.BLANCO, c, 0f))
        drawRect(s.en(a, P.AMARILLO, c, 0f), Offset(c.x - 4f * U, c.y - 5.6f * U), Size(8f * U, 2.2f * U))
        drawRect(s.en(a, P.BLANCO, c, 0.3f), Offset(c.x - 7f * U, c.y - 7f * U), Size(14f * U, 0.9f * U))
        // Los vidrios: el reflejo de los tubos (dos franjas inclinadas), de día; de noche, el frío en el de la izquierda.
        if (!a.oscuro) {
            drawPath(cuadLab(Offset(u.left + 8f * U, u.top), Offset(u.left + 20f * U, u.top), Offset(u.left + 8f * U, u.bottom), Offset(u.left - 4f * U, u.bottom)), Color.White.copy(alpha = 0.32f))
            drawPath(cuadLab(Offset(u.left + 26f * U, u.top), Offset(u.left + 30f * U, u.top), Offset(u.left + 18f * U, u.bottom), Offset(u.left + 14f * U, u.bottom)), Color.White.copy(alpha = 0.22f))
        } else {
            // El vidrio de la izquierda y el de arriba, de cara al ventanillo: el frío los pinta enteros, con el reflejo de la malla.
            val pano = cuadLab(Offset(u.left, u.top), Offset(u.left + 22f * U, u.top), Offset(u.left + 8f * U, u.bottom), Offset(u.left, u.bottom))
            drawPath(pano, mezcla(mezcla(P.VIDRIO, P.NOCHE, 0.6f), P.FRIO, 0.16f))
            drawPath(cima, mezcla(mezcla(P.VIDRIO, P.NOCHE, 0.5f), P.FRIO, 0.22f))
            drawLine(mezcla(P.FRIO, P.NOCHE, 0.3f), Offset(u.left + 6f * U, u.top + 4f * U), Offset(u.left + 2f * U, u.bottom - 6f * U), 0.8f * U)
        }
        // Los perfiles de acero de la urna: los cuatro cantos y el del medio, con su filo.
        val perfil = s.en(a, P.ACERO, u.center, 0.05f)
        drawRect(perfil, u.topLeft, Size(2f * U, u.height))
        drawRect(s.en(a, P.ACERO_OSC, u.center, 0f), Offset(u.right - 2f * U, u.top), Size(2f * U, u.height))
        drawRect(perfil, Offset(u.left, u.top - 1f * U), Size(u.width, 2f * U))
        drawPath(cima, s.en(a, P.ACERO, u.topLeft, 0.2f), style = Stroke(1.2f * U))
        drawRect(perfil, Offset(u.left, u.bottom - 1.5f * U), Size(u.width, 1.5f * U))
        drawRect(a.claro(0.6f), u.topLeft, Size(0.9f * U, u.height))
        drawRect(a.frio(0.8f, s.kFrio(u.topLeft)), u.topLeft, Size(2f * U, u.height))
        // El tirador de la puerta de vidrio de la derecha.
        drawRect(s.en(a, P.ACERO_OSC, u.center, -0.1f), Offset(u.right - 9f * U, u.top + 16f * U), Size(2f * U, 18f * U))
    }

    /** La espátula de acero en la resina, delante de la balanza. */
    private fun DrawScope.espatula(s: SitioLibretaLab, a: AireLibretaLab) {
        val U = s.U
        val p0 = Offset(s.balanza.left + 22f * U, s.delante - 4f * U); val p1 = Offset(s.balanza.right + 8f * U, s.delante - 7.5f * U)
        drawLine(a.sombra(if (a.oscuro) 0.6f else 0.35f), p0 + Offset(1f * U, 2f * U), p1 + Offset(1f * U, 2f * U), 2f * U, StrokeCap.Round)
        drawLine(s.en(a, P.INOX, p0, 0.1f), p0, p1, 1.4f * U, StrokeCap.Round)
        drawLine(s.en(a, P.INOX_LUZ, p0, 0.1f).copy(alpha = if (a.oscuro) 0.4f else 0.8f), p0, entreLab(p0, p1, 0.3f), 0.6f * U, StrokeCap.Round)
        drawOval(s.en(a, P.INOX, p1, 0.2f), Offset(p1.x - 3.5f * U, p1.y - 1.6f * U), Size(7f * U, 3.2f * U))
    }

    // ------------------------------------------------------------------ el flexo

    /** El pie del flexo, de fundición, con su sombra en la resina. */
    private fun DrawScope.flexoPie(s: SitioLibretaLab, a: AireLibretaLab) {
        val U = s.U
        val p = s.flexoPie
        drawOval(a.sombra(if (a.oscuro) 0.6f else 0.42f), Offset(p.x - 14f * U, p.y - 2f * U), Size(34f * U, 7f * U))
        drawOval(s.en(a, P.PIZARRA, p, -0.2f), Offset(p.x - 15f * U, p.y - 6f * U), Size(30f * U, 8f * U))
        drawOval(s.en(a, P.PIZARRA, p, 0.05f), Offset(p.x - 15f * U, p.y - 8f * U), Size(30f * U, 7f * U))
        drawOval(s.en(a, P.PIZARRA, p, 0.25f).copy(alpha = 0.8f), Offset(p.x - 12f * U, p.y - 7.8f * U), Size(14f * U, 2.4f * U))
        drawRect(s.en(a, P.ACERO_OSC, p, 0f), Offset(p.x - 3f * U, p.y - 14f * U), Size(6f * U, 8f * U))
        drawRect(a.filo(0.7f, s.kFlexo(p)), Offset(p.x - 4f * U, p.y - 8.2f * U), Size(12f * U, 1f * U))
    }

    /** Los dos tramos del brazo, de tubo pintado, con el muelle y las rótulas. */
    private fun DrawScope.flexoBrazo(s: SitioLibretaLab, a: AireLibretaLab) {
        val U = s.U
        val p = Offset(s.flexoPie.x, s.flexoPie.y - 13f * U)
        val tubo = s.en(a, P.PIZARRA, s.codo, 0.1f)
        drawLine(tubo, p, s.codo, 3f * U, StrokeCap.Round)
        drawLine(a.claro(0.55f), p + Offset(-1f * U, 0f), s.codo + Offset(-1f * U, 0f), 0.8f * U)
        drawLine(a.filo(0.6f, 0.6f), p + Offset(-1f * U, 0f), s.codo + Offset(-1f * U, 0f), 0.8f * U)
        // El muelle, al lado del tramo de abajo.
        val m = Path()
        val m0 = entreLab(p, s.codo, 0.12f) + Offset(4f * U, 0f); val m1 = entreLab(p, s.codo, 0.5f) + Offset(4f * U, 0f)
        for (k in 0..16) {
            val q = entreLab(m0, m1, k / 16f) + Offset(if (k % 2 == 0) -1.3f * U else 1.3f * U, 0f)
            if (k == 0) m.moveTo(q.x, q.y) else m.lineTo(q.x, q.y)
        }
        drawPath(m, s.en(a, P.ACERO, m0, 0.1f), style = Stroke(0.8f * U))
        drawLine(tubo, s.codo, s.cabeza, 2.8f * U, StrokeCap.Round)
        drawLine(a.claro(0.55f), s.codo + Offset(0f, -1f * U), s.cabeza + Offset(0f, -1f * U), 0.8f * U)
        drawCircle(s.en(a, P.ACERO_OSC, s.codo, 0.1f), 3.4f * U, s.codo)
        drawCircle(s.en(a, P.ACERO, s.codo, 0.3f), 1.4f * U, s.codo - Offset(0.6f * U, 0.6f * U))
    }

    /**
     * La cabeza del flexo: la pantalla cónica de chapa esmaltada cian (la del Ideario), que mira abajo a la izquierda, con su rótula.
     * De día, apagada: la luz de los tubos en el lomo de la pantalla. De noche, encendida: la boca blanca de la bombilla, el labio
     * de la pantalla que recibe su luz y el brillo chico alrededor (el charco lo pinta cada plano).
     */
    private fun DrawScope.flexoCabeza(s: SitioLibretaLab, a: AireLibretaLab) {
        val U = s.U
        val c = s.cabeza; val b = s.boca
        // La pantalla: un cono del cuello (en la rótula) a la boca, que es una elipse inclinada.
        val eje = Offset(b.x - c.x, b.y - c.y)
        val largo = kotlin.math.sqrt(eje.x * eje.x + eje.y * eje.y)
        val n = Offset(-eje.y / largo, eje.x / largo)
        val r0 = 4.5f * U; val r1 = 15f * U
        val cuello = c + Offset(eje.x * 0.12f, eje.y * 0.12f)
        val cono = cuadLab(cuello + n * r0, b + n * r1, b - n * r1, cuello - n * r0)
        val esmalte = Color(0xFF2E8E9E)
        drawPath(cono, Brush.linearGradient(listOf(s.en(a, esmalte, c, 0.3f), s.en(a, esmalte, c, -0.1f), s.en(a, esmalte, c, -0.45f)),
            cuello + n * r0, cuello - n * r0))
        if (!a.oscuro) drawLine(a.claro(0.7f), cuello + n * (r0 - 1f * U), b + n * (r1 - 1.5f * U), 1.2f * U)
        // La boca: el aro y lo de dentro (de día, la sombra; de noche, la bombilla encendida).
        val ang = Math.toDegrees(kotlin.math.atan2(eje.y.toDouble(), eje.x.toDouble())).toFloat()
        rotate(ang + 90f, b) {
            drawOval(s.en(a, esmalte, b, -0.3f), Offset(b.x - r1, b.y - 4.2f * U), Size(2f * r1, 8.4f * U))
            if (a.oscuro) {
                drawOval(Color(0xFFFFE3B0), Offset(b.x - r1 + 1.4f * U, b.y - 3f * U), Size(2f * r1 - 2.8f * U, 6f * U))
                drawOval(Color(0xFFFFF6E2), Offset(b.x - 6f * U, b.y - 1.8f * U), Size(12f * U, 3.6f * U))
            } else {
                drawOval(mezcla(esmalte, P.NOCHE, 0.55f), Offset(b.x - r1 + 1.4f * U, b.y - 3f * U), Size(2f * r1 - 2.8f * U, 6f * U))
                drawOval(s.en(a, P.BLANCO, b, -0.15f), Offset(b.x - 5f * U, b.y - 1.6f * U), Size(10f * U, 3.2f * U))
            }
        }
        if (a.oscuro) mancha(b, 22f * U, P.FLEXO.copy(alpha = 0.22f))
        drawCircle(s.en(a, P.ACERO_OSC, c, 0.1f), 3.6f * U, c)
        drawCircle(s.en(a, P.ACERO, c, 0.3f), 1.4f * U, c - Offset(0.7f * U, 0.7f * U))
    }

    // ------------------------------------------------------------------ el dispensador

    /** El dispensador de la cinta de muestras: la caja de plástico gris, los tres rollos de colores en su eje y la sierra. */
    private fun DrawScope.dispensador(s: SitioLibretaLab, a: AireLibretaLab) {
        val U = s.U
        val d = s.dispensador
        drawRoundRect(a.sombra(if (a.oscuro) 0.6f else 0.4f), Offset(d.left + 4f * U, d.bottom - 4f * U), Size(d.width + 4f * U, 6f * U), CornerRadius(3f * U))
        val caja = Rect(d.left, d.top + 10f * U, d.right, d.bottom)
        drawRoundRect(s.pincel(a, P.GRIS_PLASTICO, caja, 0f), caja.topLeft, caja.size, CornerRadius(2.4f * U))
        drawRect(s.pincel(a, P.GRIS_PLASTICO, Rect(caja.left, caja.top, caja.right, caja.top + 2.5f * U), 0.3f), Offset(caja.left + 1f * U, caja.top), Size(caja.width - 2f * U, 2.5f * U))
        val cols = listOf(P.PLASTICOS[0], P.PLASTICOS[1], P.PLASTICOS[2])
        for ((k, col) in cols.withIndex()) {
            val c = Offset(d.left + 13f * U + k * 15f * U, d.top + 9f * U)
            drawCircle(s.en(a, mezcla(col, Color.Black, 0.25f), c, 0f), 8.5f * U, c)
            drawCircle(s.en(a, col, c, 0.1f), 8.5f * U, c - Offset(1.2f * U, 0.6f * U))
            drawCircle(s.en(a, mezcla(col, Color.White, 0.3f), c, 0.1f), 4.4f * U, c - Offset(1.2f * U, 0.6f * U))
            drawCircle(s.en(a, P.LAMINADO, c, -0.2f), 3.2f * U, c - Offset(1.2f * U, 0.6f * U))
            drawRect(a.filo(0.5f, s.kFlexo(c)), Offset(c.x - 9f * U, c.y - 8f * U), Size(5f * U, 1f * U))
        }
        // La sierra, delante, y la punta de la cinta que cuelga.
        drawRect(s.en(a, P.ACERO, caja.center, 0.15f), Offset(caja.left + 3f * U, caja.top + 3f * U), Size(caja.width - 6f * U, 1.4f * U))
        drawRect(s.en(a, P.PLASTICOS[1], caja.center, 0.05f), Offset(d.left + 24f * U, caja.top + 3f * U), Size(6f * U, 6f * U))
        drawRect(a.filo(0.6f, s.kFlexo(caja.topLeft)), Offset(caja.left + 2f * U, caja.top), Size(caja.width - 4f * U, 1f * U))
    }
}
