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
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.ruddy2003.vestigium.ui.LetraExtra
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaVapor as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * El cuaderno de patentes: lo de detrás de la tapa (su sombra en el tablero, las cianotipias que asoman por el canto, el calco por
 * la cabeza, el grueso por el pie con el canto salpicado y la curva del lomo, y la primera hoja con su dibujo de patente a
 * lápiz), la tapa (en su imagen: la tela verde con el filete en seco, el lomo y las puntas de becerro, las cantoneras y el
 * portaetiquetas con la cartulina), la cinta roja que cuelga por el listón y la correa con su hebilla, que se suelta al abrirlo.
 */
internal object CuadernoLibretaVapor {

    /** Cuántas cianotipias asoman por el canto: una con pocas patentes, hasta seis. */
    private fun cianotipias(s: SitioLibretaVapor) = if (s.hojas <= 0) 0 else min(6, 1 + s.hojas / 20)

    /** Una cianotipia que asoma por el canto: su forma (en el plano del tablero) y su doblez. */
    private fun pliego(s: SitioLibretaVapor, k: Int, n: Int): Path {
        val U = s.U
        val fy = 0.1f + 0.78f * (k + 0.5f * azar(7001, k)) / n.coerceAtLeast(1)
        val alto = (11f + 10f * azar(7002, k)) * U
        val sale = (7f + 9f * azar(7003, k)) * U
        val y0 = s.arriba + s.bh * fy
        val x0 = s.enTapa(1f, fy).x - 4f * U
        val inclina = (azar(7004, k) - 0.5f) * 5f * U
        return poligonoLibretaVapor(x0, y0, x0 + sale, y0 + inclina, x0 + sale + 0.5f * U, y0 + alto + inclina, x0, y0 + alto)
    }

    /** Lo de detrás de la tapa, en la imagen del rincón. */
    fun DrawScope.detras(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        val U = s.U
        val n = cianotipias(s)
        // La sombra del cuaderno en el tablero, con lo que asoma: blanda, abajo a la derecha (de noche, lejos del farol).
        val silueta = Path().apply {
            addPath(s.siluetaTapa)
            addRect(Rect(s.bl.x, s.bajo, s.br.x, s.pie))
            for (k in 0 until n) addPath(pliego(s, k, n))
        }
        val largo = 3f * U + 0.55f * s.g
        sombraBlandaLibretaVapor(silueta, if (l.oscuro) Offset(largo, largo * 0.5f) else Offset(largo, largo * 0.45f), l.sombra(0.4f), 6)
        // Las cianotipias que asoman por el canto: el azul de Prusia con su trazo blanco y el doblez más claro.
        for (k in 0 until n) {
            val f = pliego(s, k, n)
            val c = s.enTapa(1f, 0.1f + 0.78f * (k + 0.5f) / n)
            drawPath(f, l.c(P.CIANOTIPIA, c, mira = true))
            clipPath(f) {
                val b = f.getBounds()
                drawLine(l.c(P.TRAZO, c, mira = true).copy(alpha = 0.7f), Offset(b.left, b.top + b.height * 0.4f), Offset(b.right, b.top + b.height * (0.35f + 0.1f * azar(7005, k))), 0.5f * U)
                drawCircle(l.c(P.TRAZO, c, mira = true).copy(alpha = 0.6f), b.height * 0.32f, Offset(b.left + b.width * 0.7f, b.top + b.height * 0.66f), style = Stroke(0.45f * U))
                drawRect(l.c(mezclaLibretaVapor(P.CIANOTIPIA, P.TRAZO, 0.3f), c, mira = true), Offset(b.right - 1.4f * U, b.top), Size(1.4f * U, b.height))
                drawRect(l.filoFrio(c, 0.5f), Offset(b.right - 1f * U, b.top), Size(1f * U, b.height))
            }
        }
        // El calco por la cabeza (con muchas patentes): translúcido, con dos rayas de lápiz.
        if (s.hojas > 40) {
            val a = s.enTapa(0.56f, 0f); val b = s.enTapa(0.74f, 0f)
            val calco = poligonoLibretaVapor(a.x, a.y + 3f * U, a.x + 1f * U, a.y - 5f * U, b.x - 2f * U, b.y - 6.5f * U, b.x, b.y + 3f * U)
            drawPath(calco, l.c(P.CALCO, a, mas = 0.1f).copy(alpha = 0.88f))
            drawLine(l.c(P.LAPIZ, a).copy(alpha = 0.5f), Offset(a.x + 4f * U, a.y - 3f * U), Offset(b.x - 6f * U, b.y - 4f * U), 0.45f * U)
            drawLine(l.brillo(a, 0.5f), Offset(a.x + 1f * U, a.y - 5f * U), Offset(b.x - 2f * U, b.y - 6.5f * U), 0.6f * U)
        }
        pie(s, l)
        primeraHoja(s, l)
    }

    /**
     * El grueso del cuaderno por el pie: el cartón de la tapa de atrás, el canto de las hojas (salpicado de rojo, con los pliegos)
     * y, a la izquierda, la curva del lomo de becerro.
     */
    private fun DrawScope.pie(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        val U = s.U
        val g = s.g
        val y0 = s.bajo; val y1 = s.pie
        val m = Offset(s.nx, (y0 + y1) / 2f)
        // El cartón de atrás (forrado de tela) asoma un poco a la derecha; el canto de las hojas, metido.
        drawRect(l.c(P.TELA_OSC, Offset(s.br.x, y1)), Offset(s.bl.x, y1 - 1.6f * U), Size(s.bw + 1.5f * U, 1.6f * U))
        val hojas = Rect(s.bl.x + 0.55f * g + 1.5f * U, y0, s.br.x - 0.6f * U, y1 - 1.6f * U)
        // El canto mira a quien mira y un poco abajo: menos luz que la tapa.
        drawRect(Brush.horizontalGradient(listOf(l.c(P.CANTO, Offset(hojas.left, m.y), piso = 0.05f), l.c(P.CANTO, Offset(s.cx, m.y), piso = 0.05f),
            l.c(P.CANTO, Offset(hojas.right, m.y), mira = true)), hojas.left, hojas.right), hojas.topLeft, hojas.size)
        drawRect(l.sombra(0.16f), hojas.topLeft, hojas.size)
        // Los pliegos (rayas finas a lo largo) y el salpicado rojo.
        if (hojas.height > 3f * U) {
            val rayas = ArrayList<Offset>()
            val cuantas = (hojas.height / (2.2f * U)).toInt().coerceIn(1, 7)
            for (k in 1..cuantas) {
                val y = hojas.top + hojas.height * k / (cuantas + 1)
                rayas += Offset(hojas.left + 1f * U, y); rayas += Offset(hojas.right - 0.5f * U, y + (azar(7101, k) - 0.5f) * 0.5f * U)
            }
            drawPath(rayasLibretaVapor(rayas), l.c(P.CAOBA_OSC, m).copy(alpha = 0.28f), style = Stroke(0.35f * U))
        }
        val gotas = (hojas.width * hojas.height / (14f * U * U)).toInt().coerceIn(12, 220)
        drawPath(puntosLibretaVapor(List(gotas) { k -> Offset(hojas.left + hojas.width * azar(7102, k), hojas.top + hojas.height * azar(7103, k)) }, 0.45f * U),
            l.c(P.SALPICADO, m, piso = 0.1f).copy(alpha = 0.75f))
        // La curva del lomo: el becerro da la vuelta por la izquierda, de una tapa a la otra (una media luna), con la luz en su
        // lomo y la sombra donde se mete el canto de las hojas.
        val x0 = s.bl.x - 0.3f * g; val x1 = hojas.left + 0.5f * U
        val lomo = Path().apply {
            moveTo(x1, y0)
            cubicTo(x0, y0, x0, y1, x1, y1)
            cubicTo(x1 - 0.35f * g, y1 - 0.2f * g, x1 - 0.35f * g, y0 + 0.2f * g, x1, y0)
            close()
        }
        drawPath(lomo, l.c(P.BECERRO, Offset(s.bl.x, m.y), piso = 0.08f))
        drawPath(Path().apply { moveTo(x1 - 0.2f * g, y0 + 0.5f * U); cubicTo(x0 + 0.25f * g, y0 + 0.15f * g, x0 + 0.2f * g, m.y, x0 + 0.25f * g, m.y + 0.1f * g) },
            l.brillo(Offset(s.bl.x, m.y), 0.55f), style = Stroke(0.8f * U))
        drawPath(Path().apply { moveTo(x1, y0); cubicTo(x1 - 0.35f * g, y0 + 0.2f * g, x1 - 0.35f * g, y1 - 0.2f * g, x1, y1) }, l.sombra(0.4f), style = Stroke(0.7f * U))
    }

    /**
     * La primera hoja, debajo de la tapa (se ve al abrirla): el papel con su marco y un dibujo de patente a lápiz: un engrane con
     * su cubo y sus radios, el corte de un cilindro con su rayado y el vástago, las cotas con sus flechas y la cartela de rayas, sin
     * letras.
     */
    private fun DrawScope.primeraHoja(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        val U = s.U
        val a = s.enTapa(0.03f, 0.02f); val b = s.enTapa(0.985f, 0.02f); val c = s.enTapa(0.985f, 0.98f); val d = s.enTapa(0.03f, 0.98f)
        val hoja = poligonoLibretaVapor(a.x, a.y, b.x, b.y, c.x, c.y, d.x, d.y)
        if (!l.oscuro) drawPath(hoja, Brush.linearGradient(listOf(l.c(P.PAPEL, a, mas = 0.1f), l.c(P.PAPEL, c, mas = 0.1f)), a, c))
        else {
            val o = s.lente
            fun k(d: Float) = l.c(P.PAPEL, o + Offset(d * U * 0.85f, d * U * 0.52f), piso = 0.06f)
            drawPath(hoja, Brush.radialGradient(0f to k(20f), 0.2f to k(60f), 0.42f to k(110f), 0.7f to k(180f), 1f to k(260f), center = o, radius = 260f * U))
        }
        // El dibujo, en un solo trazo de lápiz.
        val lapiz = l.c(P.LAPIZ, s.enTapa(0.4f, 0.5f), piso = 0.15f).copy(alpha = 0.75f)
        val e = s.enTapa(0.3f, 0.45f)
        val r = s.bh * 0.2f
        val dibujo = Path().apply {
            // El marco.
            val m0 = s.enTapa(0.06f, 0.07f); val m1 = s.enTapa(0.96f, 0.93f)
            addRect(Rect(m0.x, m0.y, m1.x, m1.y))
            // El engrane: el aro, los dientes, el cubo y los radios.
            addOval(Rect(e.x - r, e.y - r, e.x + r, e.y + r))
            addOval(Rect(e.x - r * 0.28f, e.y - r * 0.28f, e.x + r * 0.28f, e.y + r * 0.28f))
            for (k in 0 until 14) {
                val t = k * Math.PI * 2 / 14
                val t0 = t - 0.1; val t1 = t + 0.1
                moveTo(e.x + r * cos(t0).toFloat(), e.y + r * sin(t0).toFloat())
                lineTo(e.x + r * 1.16f * cos(t0).toFloat(), e.y + r * 1.16f * sin(t0).toFloat())
                lineTo(e.x + r * 1.16f * cos(t1).toFloat(), e.y + r * 1.16f * sin(t1).toFloat())
                lineTo(e.x + r * cos(t1).toFloat(), e.y + r * sin(t1).toFloat())
            }
            for (k in 0 until 4) {
                val t = k * Math.PI / 2 + 0.4
                moveTo(e.x + r * 0.28f * cos(t).toFloat(), e.y + r * 0.28f * sin(t).toFloat())
                lineTo(e.x + r * 0.9f * cos(t).toFloat(), e.y + r * 0.9f * sin(t).toFloat())
            }
            // El cilindro en corte, con el émbolo y el vástago.
            val c0 = s.enTapa(0.56f, 0.24f); val c1 = s.enTapa(0.74f, 0.66f)
            addRect(Rect(c0.x, c0.y, c1.x, c1.y))
            val ce = Rect(c0.x + 2.5f * U, c0.y + 2.5f * U, c1.x - 2.5f * U, c1.y - 2.5f * U)
            addRect(ce)
            val em = ce.top + ce.height * 0.45f
            addRect(Rect(ce.left, em - 2.5f * U, ce.right, em + 2.5f * U))
            moveTo(ce.center.x, em + 2.5f * U); lineTo(ce.center.x, c1.y + 12f * U)
            moveTo(ce.center.x + 1.6f * U, em + 2.5f * U); lineTo(ce.center.x + 1.6f * U, c1.y + 12f * U)
            // Las cotas: la del engrane abajo y la del cilindro a la derecha, con sus flechas.
            val yc = e.y + r * 1.16f + 7f * U
            cota(this, Offset(e.x - r * 1.16f, yc), Offset(e.x + r * 1.16f, yc), U, false)
            val xc = c1.x + 6f * U
            cota(this, Offset(xc, c0.y), Offset(xc, c1.y), U, true)
            // La cartela de rayas, abajo a la derecha.
            val k0 = s.enTapa(0.72f, 0.74f); val k1 = s.enTapa(0.94f, 0.91f)
            addRect(Rect(k0.x, k0.y, k1.x, k1.y))
            for (k in 1..2) { val y = k0.y + (k1.y - k0.y) * k / 3f; moveTo(k0.x, y); lineTo(k1.x, y) }
            moveTo(k0.x + (k1.x - k0.x) * 0.4f, k0.y + (k1.y - k0.y) / 3f); lineTo(k0.x + (k1.x - k0.x) * 0.4f, k1.y)
        }
        drawPath(dibujo, lapiz, style = Stroke(0.5f * U))
        // El rayado del corte, aparte (más fino).
        val c0 = s.enTapa(0.56f, 0.24f); val c1 = s.enTapa(0.74f, 0.66f)
        val rayado = ArrayList<Offset>()
        var x = c0.x - (c1.y - c0.y)
        while (x < c1.x) {
            listOf(c0.y to c0.y + 2.5f * U, c1.y - 2.5f * U to c1.y).forEach { (ya, yb) ->
                val xa = (x + (ya - c0.y)).coerceIn(c0.x, c1.x); val xb = (x + (yb - c0.y)).coerceIn(c0.x, c1.x)
                if (xb > xa) { rayado += Offset(xa, ya); rayado += Offset(xb, yb) }
            }
            x += 2f * U
        }
        drawPath(rayasLibretaVapor(rayado), lapiz.copy(alpha = 0.5f), style = Stroke(0.35f * U))
        // La sombra de la tapa en la hoja, junto al lomo (al abrirse se ve).
        drawPath(poligonoLibretaVapor(a.x, a.y, a.x + 6f * U, a.y, d.x + 6f * U, d.y, d.x, d.y), l.sombra(0.25f))
    }

    /** Una cota: la raya con sus dos flechas y los dos topes. */
    private fun cota(p: Path, a: Offset, b: Offset, U: Float, vertical: Boolean) {
        p.moveTo(a.x, a.y); p.lineTo(b.x, b.y)
        val f = 2.2f * U; val m = 1f * U
        if (!vertical) {
            p.moveTo(a.x + f, a.y - m); p.lineTo(a.x, a.y); p.lineTo(a.x + f, a.y + m)
            p.moveTo(b.x - f, b.y - m); p.lineTo(b.x, b.y); p.lineTo(b.x - f, b.y + m)
            p.moveTo(a.x, a.y - 3f * U); p.lineTo(a.x, a.y + 3f * U); p.moveTo(b.x, b.y - 3f * U); p.lineTo(b.x, b.y + 3f * U)
        } else {
            p.moveTo(a.x - m, a.y + f); p.lineTo(a.x, a.y); p.lineTo(a.x + m, a.y + f)
            p.moveTo(b.x - m, b.y - f); p.lineTo(b.x, b.y); p.lineTo(b.x + m, b.y - f)
            p.moveTo(a.x - 3f * U, a.y); p.lineTo(a.x + 3f * U, a.y); p.moveTo(b.x - 3f * U, b.y); p.lineTo(b.x + 3f * U, b.y)
        }
    }

    /**
     * La tapa, en coordenadas del lienzo (su imagen se pinta trasladada): la tela verde con su luz y su trama, el filete en seco,
     * el lomo y las puntas de becerro con su filete, las cantoneras de latón, el canto del cartón abajo y el portaetiquetas con la
     * cartulina del nombre y la cuenta.
     */
    fun DrawScope.tapa(e: EstadoLibreta, s: SitioLibretaVapor, l: LuzLibretaVapor, medidor: TextMeasurer) {
        val U = s.U
        // El canto del cartón de delante, abajo (forrado de tela).
        drawRect(l.c(P.TELA_OSC, s.br), Offset(s.bl.x + 1f * U, s.bajo - 0.4f * U), Size(s.bw + 1.2f * U, 2f * U))
        // La tela: de día, la luz de arriba a la izquierda; de noche, el charco del farol desde la izquierda.
        if (!l.oscuro) {
            drawPath(s.siluetaTapa, Brush.linearGradient(listOf(l.c(P.TELA, s.tl, mas = 0.1f), l.c(P.TELA, s.enTapa(0.5f, 0.5f), mas = 0.1f),
                l.c(P.TELA, s.br, mas = 0.1f)), s.tl, s.br))
        } else {
            val o = s.lente
            fun k(d: Float) = l.c(P.TELA, o + Offset(d * U * 0.85f, d * U * 0.52f), mas = 0.1f)
            drawPath(s.siluetaTapa, Brush.radialGradient(0f to k(20f), 0.2f to k(60f), 0.42f to k(110f), 0.7f to k(180f), 1f to k(260f), center = o, radius = 260f * U))
        }
        clipPath(s.siluetaTapa) {
            // La trama de la tela (rayas finas cruzadas) y las pinceladas.
            val trama = ArrayList<Offset>()
            var y = s.arriba + 1f * U
            while (y < s.bajo) { trama += Offset(s.bl.x, y); trama += Offset(s.br.x, y + 0.6f * U); y += 1.7f * U }
            drawPath(rayasLibretaVapor(trama), l.c(P.TELA_OSC, s.enTapa(0.5f, 0.5f)).copy(alpha = 0.3f), style = Stroke(0.4f * U))
            pinceladas(Rect(s.bl.x, s.arriba, s.br.x, s.bajo), if (l.oscuro) P.NOCHE else P.TELA_LUZ, 7201, 16, U, 0.12f)
            // El filete en seco: un marco hundido (la raya oscura y, debajo, la luz).
            val f0 = s.enTapa(0f, 0f) + Offset(s.lomo + 6f * U, 6f * U)
            val f1 = s.enTapa(1f, 1f) - Offset(6f * U, 6f * U)
            val filete = Rect(f0.x, f0.y, f1.x, f1.y)
            drawRect(l.sombra(0.32f), filete.topLeft, filete.size, style = Stroke(0.8f * U))
            drawRect(l.brillo(s.enTapa(0.5f, 0.5f), 0.16f), filete.topLeft + Offset(0.8f * U, 0.8f * U), filete.size, style = Stroke(0.5f * U))
            becerro(s, l)
        }
        cantoneras(s, l)
        etiqueta(e, s, l, medidor)
        // La luz en el borde de arriba (mira a la luz) y la sombra en el de la derecha.
        drawLine(l.brillo(s.tl, 0.4f), s.tl + Offset(0f, 0.5f * U), s.tr + Offset(0f, 0.5f * U), 0.9f * U)
        drawLine(l.sombra(0.3f), s.tr, s.br, 1f * U)
        if (l.oscuro) drawLine(l.filoFrio(s.br, 0.6f), s.tr, s.br, 0.9f * U)
    }

    /** El lomo y las dos puntas de becerro castaño, con su jaspeado y el filete en seco donde se encuentran con la tela. */
    private fun DrawScope.becerro(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        val U = s.U
        val ml = s.enTapa(0.04f, 0.5f)
        val lomo = poligonoLibretaVapor(s.tl.x - 1f, s.tl.y - 1f, s.tl.x + s.lomo, s.tl.y - 1f, s.bl.x + s.lomo, s.bl.y + 1f, s.bl.x - 1f, s.bl.y + 1f)
        drawPath(lomo, Brush.verticalGradient(listOf(l.c(P.BECERRO, s.tl, mas = 0.08f), l.c(P.BECERRO, ml, mas = 0.08f), l.c(P.BECERRO, s.bl, mas = 0.08f)), s.arriba, s.bajo))
        // La curva del lomo: luz a la izquierda (la arista), sombra en la junta.
        drawLine(l.brillo(ml, 0.45f), s.tl + Offset(1.5f * U, 0f), s.bl + Offset(1.5f * U, 0f), 1.4f * U)
        drawLine(l.sombra(0.3f), Offset(s.tl.x + s.lomo * 0.55f, s.arriba), Offset(s.bl.x + s.lomo * 0.55f, s.bajo), 1.6f * U)
        // Las puntas: dos triángulos en las esquinas del canto.
        val p = s.punta
        val sup = poligonoLibretaVapor(s.tr.x - p * 1.15f, s.tr.y - 1f, s.tr.x + 1f, s.tr.y - 1f, s.tr.x + 1f, s.tr.y + p)
        val inf = poligonoLibretaVapor(s.br.x - p * 1.15f, s.br.y + 1f, s.br.x + 1f, s.br.y + 1f, s.br.x + 1f, s.br.y - p)
        drawPath(sup, l.c(P.BECERRO, s.tr, mira = true, mas = 0.08f))
        drawPath(inf, l.c(P.BECERRO, s.br, mira = true, mas = 0.08f))
        // El jaspeado del becerro, en un solo camino.
        val motas = List(34) { k ->
            if (k < 24) Offset(s.bl.x + s.lomo * azar(7301, k), s.arriba + s.bh * azar(7302, k))
            else { val esq = if (k % 2 == 0) s.tr else s.br; Offset(esq.x - p * 0.55f * azar(7303, k), esq.y + (if (k % 2 == 0) 1f else -1f) * p * 0.35f * azar(7304, k)) }
        }
        drawPath(puntosLibretaVapor(motas, 1.1f * U), l.c(P.BECERRO_OSC, ml).copy(alpha = 0.35f))
        // El filete en seco donde el becerro se encuentra con la tela.
        val filetes = listOf(Offset(s.tl.x + s.lomo, s.arriba), Offset(s.bl.x + s.lomo, s.bajo),
            Offset(s.tr.x - p * 1.15f, s.tr.y), Offset(s.tr.x, s.tr.y + p), Offset(s.br.x - p * 1.15f, s.br.y), Offset(s.br.x, s.br.y - p))
        drawPath(rayasLibretaVapor(filetes), l.c(P.BECERRO_OSC, ml), style = Stroke(0.9f * U))
        drawPath(rayasLibretaVapor(filetes.map { it + Offset(0.9f * U, 0f) }), l.brillo(ml, 0.25f), style = Stroke(0.5f * U))
    }

    /** Las cantoneras de latón en las dos puntas del canto, con sus remaches. */
    private fun DrawScope.cantoneras(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        val U = s.U
        val k = 9f * U
        listOf(s.tr to 1f, s.br to -1f).forEach { (q, dir) ->
            val forma = poligonoLibretaVapor(q.x - k, q.y - dir * 0.8f * U, q.x + 0.8f * U, q.y - dir * 0.8f * U, q.x + 0.8f * U, q.y + dir * k)
            translate(0.8f * U, 1.2f * U) { drawPath(forma, l.sombra(0.3f)) }
            drawPath(forma, l.c(P.LATON, q, mira = true, mas = 0.06f))
            drawLine(l.brillo(q, 0.7f), Offset(q.x - k + 1f * U, q.y - dir * 0.3f * U), Offset(q.x - 1f * U, q.y - dir * 0.3f * U), 0.6f * U)
            drawLine(l.c(P.LATON_OSC, q), Offset(q.x - k, q.y - dir * 0.8f * U), Offset(q.x + 0.8f * U, q.y + dir * k), 0.6f * U)
            val r = Offset(q.x - k * 0.3f, q.y + dir * k * 0.3f)
            drawCircle(l.c(P.LATON_OSC, q), 0.9f * U, r)
            drawCircle(l.brillo(q, 0.8f), 0.35f * U, r - Offset(0.3f * U, 0.3f * U))
        }
    }

    /**
     * El portaetiquetas de latón atornillado (el marco con su ceja arriba, por donde entra la cartulina, y un tornillo a cada
     * lado) y la cartulina con el nombre (en uno o dos renglones), la raya y la cuenta (las patentes y, debajo, desde cuándo). De
     * noche la cartulina es lo más claro después de la llama.
     */
    private fun DrawScope.etiqueta(e: EstadoLibreta, s: SitioLibretaVapor, l: LuzLibretaVapor, medidor: TextMeasurer) {
        val U = s.U
        val r = s.etiqueta
        val c = r.center
        val laton = l.c(P.LATON, c, mas = 0.1f)
        translate(l.caida(c, 1.4f * U).x, l.caida(c, 1.4f * U).y) { drawRoundRect(l.sombra(0.4f), r.topLeft, r.size, CornerRadius(3f * U)) }
        drawRoundRect(laton, r.topLeft, r.size, CornerRadius(3f * U))
        drawRoundRect(l.c(P.LATON_OSC, c), r.topLeft, r.size, CornerRadius(3f * U), style = Stroke(0.8f * U))
        drawLine(l.brillo(c, 0.7f), Offset(r.left + 3f * U, r.top + 0.8f * U), Offset(r.right - 3f * U, r.top + 0.8f * U), 0.8f * U)
        // La cartulina, metida en el marco (la ceja de arriba la tapa un poco).
        val papel = Rect(r.left + 9f * U, r.top + 4f * U, r.right - 9f * U, r.bottom - 3f * U)
        val tinta = l.c(P.TINTA, c, piso = 0.6f)
        val carton = if (l.oscuro) l.noche(P.CARTULINA, maxOf(s.calido(c), 0.74f), 0f, 0f, 0.2f) else l.c(P.CARTULINA, c, mas = 0.15f)
        drawRect(carton, papel.topLeft, papel.size)
        drawRect(l.sombra(0.25f), papel.topLeft, Size(papel.width, 1.4f * U))
        drawRect(l.c(P.LATON_OSC, c), Offset(r.left + 7f * U, r.top + 3f * U), Size(r.width - 14f * U, 1.6f * U))
        // Los tornillos de cabeza ranurada, a los lados.
        listOf(Offset(r.left + 4.5f * U, c.y), Offset(r.right - 4.5f * U, c.y)).forEachIndexed { k, p ->
            drawCircle(l.c(P.LATON_OSC, p), 2.2f * U, p)
            drawCircle(l.c(P.LATON_LUZ, p), 1.6f * U, p - Offset(0.2f * U, 0.2f * U))
            val a = 0.6 + k * 1.1
            drawLine(l.c(P.LATON_OSC, p), p - Offset(1.4f * U * cos(a).toFloat(), 1.4f * U * sin(a).toFloat()), p + Offset(1.4f * U * cos(a).toFloat(), 1.4f * U * sin(a).toFloat()), 0.6f * U)
        }
        // El nombre, en uno o dos renglones; la raya; la cuenta, partida en el punto medio si no cabe.
        val letra = LetraExtra.caldera
        val ancho = papel.width - 6f * U
        val nombre = partirLibretaVapor(medidor, e.nombre, ancho, letra, 12.5f, 10.5f)
        val cuenta = partirLibretaVapor(medidor, e.cuenta, ancho, letra, 8.5f, 7.5f, " · ")
        val altoN = if (nombre.size > 1) 26f * U else 15f * U
        val altoC = if (cuenta.size > 1) 18f * U else 10f * U
        var y = papel.center.y - (altoN + 4f * U + altoC) / 2f
        val hN = altoN / nombre.size
        nombre.forEach { t -> textoEn(medidor, t, Rect(papel.left + 3f * U, y, papel.right - 3f * U, y + hN), letra, tinta, 12.5f, peso = FontWeight.Bold, minimo = 8f); y += hN }
        y += 1.6f * U
        drawLine(tinta.copy(alpha = 0.55f), Offset(papel.left + 10f * U, y), Offset(papel.right - 10f * U, y + 0.3f * U), 0.6f * U)
        y += 2.4f * U
        val hC = altoC / cuenta.size
        cuenta.forEach { t -> textoEn(medidor, t, Rect(papel.left + 3f * U, y, papel.right - 3f * U, y + hC), letra, tinta, 8.5f, minimo = 6f); y += hC }
    }

    /**
     * La cinta roja de registro: sale del canto por el pie, pasa por encima del listón y cuelga por delante del pupitre, con su
     * corte en cola de golondrina; su sombra con color en el listón y el faldón.
     */
    fun DrawScope.cinta(s: SitioLibretaVapor, l: LuzLibretaVapor) {
        val U = s.U
        val x = s.bl.x + s.bw * 0.3f
        val a = 2.6f * U
        val fin = s.faldon + 16f * U
        val forma = Path().apply {
            moveTo(x - a, s.bajo + s.g * 0.4f)
            lineTo(x + a, s.bajo + s.g * 0.4f)
            cubicTo(x + a + 0.5f * U, s.liston + 2f * U, x + a + 2f * U, s.frente, x + a + 1.6f * U, fin)
            lineTo(x + 0.6f * U, fin - 3f * U)
            lineTo(x - a + 1.2f * U, fin + 0.5f * U)
            cubicTo(x - a + 1.2f * U, s.frente, x - a - 0.5f * U, s.liston + 2f * U, x - a, s.bajo + s.g * 0.4f)
            close()
        }
        val m = Offset(x, s.frente)
        translate(l.caida(m, 2.2f * U).x, 1f * U) { drawPath(forma, l.sombra(0.3f)) }
        drawPath(forma, Brush.verticalGradient(listOf(l.c(P.CINTA, Offset(x, s.liston), mas = 0.1f), l.c(P.CINTA, Offset(x, fin))), s.liston, fin))
        // El doblez sobre el canto del listón y el brillo de la seda.
        drawLine(l.brillo(Offset(x, s.liston), 0.55f), Offset(x - a + 0.3f * U, s.liston + 0.4f * U), Offset(x + a, s.liston + 0.4f * U), 0.8f * U)
        drawLine(l.brillo(m, 0.3f), Offset(x - 0.8f * U, s.liston + 3f * U), Offset(x - 0.3f * U, fin - 5f * U), 0.6f * U)
    }

    /**
     * La correa de cuero que abraza el canto, con su hebilla de latón, la presilla y la punta con sus agujeros. Se pinta en cada
     * dibujo (encima de la tapa): al abrirse, se suelta, corre hacia el canto y se va.
     */
    fun DrawScope.correa(s: SitioLibretaVapor, l: LuzLibretaVapor, abre: Float) {
        if (abre > 0.4f) return
        val U = s.U
        val f = (1f - abre / 0.4f).coerceIn(0f, 1f)
        val dx = abre * 70f * U
        val y0 = s.correaY - s.correaAlto / 2f
        val alto = s.correaAlto
        val hb = s.hebilla
        val x0 = hb.x - 20f * U + dx
        val x1 = s.cantoCorrea + 3f * U
        val c = Offset(hb.x, s.correaY)
        val cuero = l.c(P.CORREA, c, mira = true, mas = 0.05f).copy(alpha = f)
        // La sombra en la tela, la correa (el tramo hasta la hebilla y la punta con sus agujeros) y la vuelta por el canto.
        drawRect(l.sombra(0.35f * f), Offset(x0 + 1f * U, y0 + 1.6f * U), Size(x1 - x0, alto))
        drawRoundRect(cuero, Offset(x0, y0), Size(x1 - x0, alto), CornerRadius(alto / 2f))
        drawRoundRect(l.c(P.CORREA, Offset(x1, s.correaY), mira = true).copy(alpha = f), Offset(x1 - 4f * U, y0 - 0.6f * U), Size(4f * U, alto + 1.2f * U), CornerRadius(2f * U))
        drawLine(l.brillo(c, 0.4f * f), Offset(x0 + 3f * U, y0 + 1f * U), Offset(x1 - 4f * U, y0 + 1f * U), 0.7f * U)
        drawLine(l.filoFrio(Offset(x1, s.correaY), 0.6f * f), Offset(x1 - 0.6f * U, y0), Offset(x1 - 0.6f * U, y0 + alto), 0.9f * U)
        drawPath(puntosLibretaVapor(listOf(Offset(x0 + 5f * U, s.correaY), Offset(x0 + 10f * U, s.correaY)), 0.9f * U), l.sombra(0.6f * f))
        // La hebilla de latón: el marco y el clavillo.
        val h = Rect(hb.x - 2f * U + dx, y0 - 2.2f * U, hb.x + 6f * U + dx, y0 + alto + 2.2f * U)
        drawRect(l.sombra(0.35f * f), h.topLeft + Offset(1f * U, 1.4f * U), h.size, style = Stroke(1.8f * U))
        drawRect(l.c(P.LATON, c, mas = 0.1f).copy(alpha = f), h.topLeft, h.size, style = Stroke(1.8f * U))
        drawLine(l.brillo(c, 0.8f * f), Offset(h.left, h.top - 0.4f * U), Offset(h.right, h.top - 0.4f * U), 0.6f * U)
        drawLine(l.c(P.LATON_OSC, c).copy(alpha = f), Offset(h.left, s.correaY), Offset(h.left + 5.5f * U, s.correaY), 0.9f * U, cap = StrokeCap.Round)
        // La presilla de cuero, a la derecha de la hebilla.
        drawRect(l.c(P.CORREA, c, mira = true).let { mezclaLibretaVapor(it, P.HOLLIN, 0.25f) }.copy(alpha = f), Offset(h.right + 3f * U, y0 - 1f * U), Size(3f * U, alto + 2f * U))
    }

    /**
     * Un texto partido para que quepa en [ancho]: entero si cabe a [tam] (o achicado no menos que [corte]); si no, en dos
     * renglones por el separador [sep] más cercano al medio (o por el espacio).
     */
    private fun partirLibretaVapor(medidor: TextMeasurer, texto: String, ancho: Float, letra: androidx.compose.ui.text.font.FontFamily,
                                   tam: Float, corte: Float, sep: String = " "): List<String> {
        val t = texto.trim()
        if (t.isEmpty()) return emptyList()
        val medida = medidor.measure(t, TextStyle(fontFamily = letra, fontSize = tam.sp, fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false).size.width
        if (medida * corte / tam <= ancho || medida <= ancho) return listOf(t)
        var mejor = -1
        var i = t.indexOf(sep)
        while (i >= 0) {
            if (mejor < 0 || kotlin.math.abs(i - t.length / 2) < kotlin.math.abs(mejor - t.length / 2)) mejor = i
            i = t.indexOf(sep, i + 1)
        }
        if (mejor <= 0) return listOf(t)
        return listOf(t.substring(0, mejor).trim(), t.substring(mejor + sep.length).trim())
    }
}
