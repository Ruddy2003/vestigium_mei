package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaGotico as P
import io.github.ruddy2003.vestigium.ui.ideario.arcoApuntado
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mancha
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.ideario.vetas

/**
 * Las piezas del rincón de la libreta de Gótico (van en la imagen guardada): el pupitre de roble, la vela de horas en su
 * candelero de púa, el cuerno de tinta con su pluma y el estuche de las plumas, y la jarra de loza verde.
 */
internal object PiezasLibretaGotico {

    // ---------------------------------------------------------------- el pupitre

    fun DrawScope.pupitre(s: SitioLibretaGotico, a: AireGotico) {
        costado(s, a)
        tablero(s, a)
        cuerpo(s, a)
        frente(s, a)
        val U = s.U
        // La moldura de arriba del cuerpo: vuela un poco, con su bocel de luz y la sombra que deja.
        val m = s.moldura
        drawRect(s.pincel(a, P.ROBLE, m, 0.1f), m.topLeft, m.size)
        drawRect(s.pincel(a, P.ROBLE_LUZ, Rect(m.left, m.top, m.right, m.top + 1.8f * U), 0.5f), m.topLeft, Size(m.width, 1.8f * U))
        drawRect(a.sombra(0.45f), Offset(s.cuerpo.left, m.bottom), Size(s.cuerpo.width, 1.8f * U))
        // El zócalo, gastado por el fregado.
        val z = s.zocalo
        drawRect(s.pincel(a, P.ROBLE_OSC, z, -0.1f), z.topLeft, z.size)
        drawRect(s.pincel(a, P.ROBLE, Rect(z.left, z.top, z.right, z.top + 1.6f * U), 0.4f), z.topLeft, Size(z.width, 1.6f * U))
        for (q in 0 until 6) {
            val x = z.left + z.width * azar(4401, q)
            drawOval(s.en(a, P.ROBLE_LUZ, Offset(x, z.bottom), 0.1f).copy(alpha = 0.4f), Offset(x, z.bottom - 2.2f * U), Size((6f + 10f * azar(4402, q)) * U, 2.4f * U))
        }
        liston(s, a)
    }

    /** El costado del pupitre, a la derecha, con su grueso hacia atrás: en sombra de día, encendido por la vela de noche. */
    private fun DrawScope.costado(s: SitioLibretaGotico, a: AireGotico) {
        val U = s.U
        val d = s.dir * s.hondoPupitre
        val x = s.zocalo.right
        val y0 = s.moldura.top; val y1 = s.zocalo.bottom
        val cara = poligonoGotico(x, y0, x + d.x, y0 + d.y, x + d.x, y1 + d.y, x, y1)
        val p = Offset(x + d.x / 2f, (y0 + y1) / 2f)
        drawPath(cara, Brush.verticalGradient(listOf(s.en(a, P.ROBLE, Offset(p.x, y0), if (a.oscuro) 0.7f else -0.55f),
            s.en(a, P.ROBLE_OSC, Offset(p.x, y1), if (a.oscuro) 0.5f else -0.5f)), y0, y1))
        clipPath(cara) { vetas(Rect(x, y0 + d.y, x + d.x, y1), s.en(a, P.VETA, p, 0f).copy(alpha = 0.4f), 4411, densidad = 0.7f, vertical = true, grosor = 0.6f) }
        if (a.oscuro) drawLine(P.FUEGO.copy(alpha = 0.5f * s.kVela(p)), Offset(x + d.x, y0 + d.y), Offset(x + d.x, y1 + d.y), 1.2f * U)
        drawLine(a.sombra(0.4f), Offset(x, y0), Offset(x, y1), 0.8f * U)
    }

    /** El tablero empinado, detrás del libro: el roble con su veta, el canto de arriba y el grueso de la derecha. */
    private fun DrawScope.tablero(s: SitioLibretaGotico, a: AireGotico) {
        val U = s.U
        val t = s.tablero
        val cara = poligonoGotico(t.left + 3f * U, t.top, t.right - 3f * U, t.top, t.right, t.bottom, t.left, t.bottom)
        drawPath(cara, s.pincel(a, P.ROBLE, t, 0.2f))
        clipPath(cara) {
            vetas(t, s.en(a, P.VETA, t.center, 0f).copy(alpha = 0.35f), 4421, densidad = 0.5f, vertical = true, grosor = 0.6f)
            drawRect(Brush.verticalGradient(listOf(a.sombra(0.3f), a.sombra(0f)), t.top, t.top + 30f * U), t.topLeft, Size(t.width, 30f * U))
        }
        // El canto de arriba (mira a la ventana) y el grueso de la derecha.
        drawPath(poligonoGotico(t.left + 3f * U, t.top, t.right - 3f * U, t.top, t.right - 1f * U, t.top - 2.6f * U, t.left + 4f * U, t.top - 2.6f * U),
            s.en(a, P.ROBLE_LUZ, Offset(t.center.x, t.top), 0.6f))
        val d = s.dir * (4f * U)
        drawPath(poligonoGotico(t.right - 3f * U, t.top, t.right - 3f * U + d.x, t.top + d.y, t.right + d.x, t.bottom + d.y, t.right, t.bottom),
            s.en(a, P.ROBLE_OSC, Offset(t.right, t.center.y), if (a.oscuro) 0.5f else -0.4f))
    }

    /** El cuerpo del pupitre: el roble con su veta y el marco. */
    private fun DrawScope.cuerpo(s: SitioLibretaGotico, a: AireGotico) {
        val U = s.U
        val c = s.cuerpo
        drawRect(s.pincel(a, P.ROBLE, c, -0.05f), c.topLeft, c.size)
        vetas(c, s.en(a, P.VETA, c.center, 0f).copy(alpha = 0.35f), 4431, densidad = 0.6f, vertical = true, grosor = 0.6f)
        drawRect(a.sombra(0.2f), Offset(c.right - 3f * U, c.top), Size(3f * U, c.height))
    }

    /**
     * El frente tallado: a los lados, dos lancetas ciegas; al centro, la portezuela con su cuadrifolio, sus dos bisagras de
     * hierro en flor de lis y la cerradura con su ojo.
     */
    private fun DrawScope.frente(s: SitioLibretaGotico, a: AireGotico) {
        val U = s.U
        val c = s.cuerpo
        val y0 = c.top + 5f * U; val y1 = c.bottom - 5f * U
        val puerta = Rect(c.center.x - 30f * U, y0, c.center.x + 30f * U, y1)
        val izq = Rect(c.left + 9f * U, y0, puerta.left - 7f * U, y1)
        val der = Rect(puerta.right + 7f * U, y0, c.right - 9f * U, y1)
        listOf(izq, der).forEach { p ->
            val arco = arcoApuntado(p.deflate(4f * U), 14f * U)
            drawPath(arcoApuntado(p, 16f * U), s.en(a, P.ROBLE_LUZ, p.center, 0.1f).copy(alpha = 0.35f), style = Stroke(1.2f * U))
            drawPath(arco, s.en(a, P.ROBLE_OSC, p.center, -0.5f))
            drawPath(bordeGotico(arco, 1.8f * U, 1.8f * U), a.sombra(0.45f))
            drawPath(bordeGotico(arco, -1.2f * U, -1.2f * U), s.en(a, P.ROBLE_LUZ, p.center, 0.6f).copy(alpha = 0.55f))
            // El trébol de la cabeza de la lanceta.
            val tc = Offset(p.center.x, p.top + 12f * U)
            for (q in 0 until 3) {
                val ang = Math.toRadians(-90.0 + q * 120.0)
                drawCircle(s.en(a, P.ROBLE, tc, 0f), 2.6f * U, Offset(tc.x + 2.4f * U * kotlin.math.cos(ang).toFloat(), tc.y + 2.4f * U * kotlin.math.sin(ang).toFloat()))
            }
        }
        // La portezuela: el marco con su bisel, el cuadrifolio tallado, las bisagras y la cerradura.
        drawRect(s.en(a, P.ROBLE, puerta.center, 0.05f), puerta.topLeft, puerta.size)
        drawRect(s.en(a, P.ROBLE_LUZ, puerta.center, 0.5f).copy(alpha = 0.6f), puerta.topLeft, Size(puerta.width, 1.2f * U))
        drawRect(s.en(a, P.ROBLE_LUZ, puerta.center, 0.5f).copy(alpha = 0.45f), puerta.topLeft, Size(1.2f * U, puerta.height))
        drawRect(a.sombra(0.45f), Offset(puerta.left, puerta.bottom - 1.4f * U), Size(puerta.width, 1.4f * U))
        drawRect(a.sombra(0.4f), Offset(puerta.right - 1.4f * U, puerta.top), Size(1.4f * U, puerta.height))
        val o = puerta.center
        val lob = Path()
        for (q in 0 until 4) {
            val ang = Math.toRadians(q * 90.0)
            val p = Offset(o.x + 5.4f * U * kotlin.math.cos(ang).toFloat(), o.y + 5.4f * U * kotlin.math.sin(ang).toFloat())
            lob.addOval(Rect(p.x - 5.2f * U, p.y - 5.2f * U, p.x + 5.2f * U, p.y + 5.2f * U))
        }
        drawCircle(s.en(a, P.ROBLE_LUZ, o, 0.3f).copy(alpha = 0.4f), 13.5f * U, o, style = Stroke(1.1f * U))
        drawPath(lob, s.en(a, P.ROBLE_OSC, o, -0.5f))
        drawPath(bordeGotico(lob, 1.4f * U, 1.4f * U), a.sombra(0.4f))
        drawCircle(s.en(a, P.ROBLE, o, 0.2f), 2.4f * U, o)
        bisagras(s, a, puerta)
        // La cerradura: la chapa de hierro con sus clavos y el ojo de la llave.
        val ch = Rect(puerta.right - 13f * U, o.y - 7f * U, puerta.right - 4f * U, o.y + 7f * U)
        drawRect(a.sombra(0.4f), Offset(ch.left + 1f * U, ch.top + 1.2f * U), ch.size)
        drawRect(s.en(a, P.HIERRO, o, 0f), ch.topLeft, ch.size)
        drawRect(s.en(a, P.HIERRO_LUZ, o, 0.5f).copy(alpha = 0.5f), ch.topLeft, Size(ch.width, 0.9f * U))
        drawCircle(P.NOCHE, 1.2f * U, Offset(ch.center.x, ch.center.y - 1f * U))
        drawPath(poligonoGotico(ch.center.x - 0.8f * U, ch.center.y - 0.6f * U, ch.center.x + 0.8f * U, ch.center.y - 0.6f * U, ch.center.x + 1.1f * U, ch.center.y + 3.2f * U,
            ch.center.x - 1.1f * U, ch.center.y + 3.2f * U), P.NOCHE)
        listOf(ch.topLeft, ch.topRight, ch.bottomLeft, ch.bottomRight).forEach { q ->
            drawCircle(s.en(a, P.HIERRO_LUZ, o, 0.3f), 0.8f * U, Offset(q.x + (if (q.x < ch.center.x) 1.6f else -1.6f) * U, q.y + (if (q.y < ch.center.y) 1.6f else -1.6f) * U))
        }
    }

    /** Las dos bisagras de la portezuela: fajas de hierro que acaban en flor de lis, con sus clavos y su pernio en el marco. */
    private fun DrawScope.bisagras(s: SitioLibretaGotico, a: AireGotico, puerta: Rect) {
        val U = s.U
        listOf(puerta.top + 7f * U, puerta.bottom - 9f * U).forEach { y ->
            val x0 = puerta.left - 4f * U; val x1 = puerta.left + 25f * U
            val faja = Path().apply {
                moveTo(x0, y); lineTo(x1 - 4f * U, y + 0.2f * U)
                lineTo(x1 - 4f * U, y - 1.6f * U); quadraticTo(x1 + 1f * U, y - 4f * U, x1 + 3.6f * U, y + 1f * U)
                quadraticTo(x1 + 1f * U, y + 6f * U, x1 - 4f * U, y + 3.6f * U); lineTo(x1 - 4f * U, y + 2f * U)
                lineTo(x0, y + 2.2f * U); close()
            }
            val p = Offset((x0 + x1) / 2f, y)
            translate(0.8f * U, 1f * U) { drawPath(faja, a.sombra(0.45f)) }
            drawPath(faja, s.en(a, P.HIERRO, p, 0f))
            drawLine(s.en(a, P.HIERRO_LUZ, p, 0.5f).copy(alpha = 0.6f), Offset(x0, y + 0.3f * U), Offset(x1 - 4f * U, y + 0.5f * U), 0.6f * U)
            // Los pétalos de los lados de la lis.
            drawPath(poligonoGotico(x1 - 5f * U, y + 1f * U, x1 - 1f * U, y - 4.2f * U, x1 - 2.2f * U, y + 1f * U), s.en(a, P.HIERRO, p, 0f))
            drawPath(poligonoGotico(x1 - 5f * U, y + 1.2f * U, x1 - 1f * U, y + 6.4f * U, x1 - 2.2f * U, y + 1.2f * U), s.en(a, P.HIERRO, p, 0f))
            listOf(x0 + 6f * U, x0 + 14f * U).forEach { cx -> drawCircle(s.en(a, P.HIERRO_LUZ, p, 0.4f), 0.75f * U, Offset(cx, y + 1.1f * U)) }
            drawRect(s.en(a, P.HIERRO, p, 0.1f), Offset(x0 - 1.4f * U, y - 2.4f * U), Size(2.6f * U, 6.8f * U))
        }
    }

    /** El listón del tablero, donde se apoya el libro. Lo vuelve a pintar el libro por delante de su pie ([labio]). */
    private fun DrawScope.liston(s: SitioLibretaGotico, a: AireGotico) {
        val l = s.liston
        drawRect(s.pincel(a, P.ROBLE_LUZ, Rect(l.left, l.top, l.right, l.top + 2.6f * s.U), 0.5f), l.topLeft, Size(l.width, 2.6f * s.U))
        labio(s, a)
    }

    /** El frente del listón, con su sombra debajo: va por delante del pie del libro. */
    fun DrawScope.labio(s: SitioLibretaGotico, a: AireGotico) {
        val U = s.U
        val l = s.liston
        val f = Rect(l.left, l.top + 2.6f * U, l.right, l.bottom)
        drawRect(s.pincel(a, P.ROBLE, f, 0.05f), f.topLeft, f.size)
        drawRect(s.en(a, P.ROBLE_LUZ, f.center, 0.6f).copy(alpha = 0.5f), f.topLeft, Size(f.width, 0.9f * U))
        val d = s.dir * (4f * U)
        drawPath(poligonoGotico(l.right, l.top, l.right + d.x, l.top + d.y, l.right + d.x, l.bottom + d.y, l.right, l.bottom),
            s.en(a, P.ROBLE_OSC, Offset(l.right, l.center.y), if (a.oscuro) 0.6f else -0.4f))
    }

    // ---------------------------------------------------------------- la vela de horas

    /**
     * La vela de horas en su candelero de púa de latón, sobre el banco: el pie abombado, el astil con dos nudos, la arandela y el
     * cirio con los anillos de las horas y un clavo de latón hincado. De día, apagada; de noche, arde y su charco alumbra.
     */
    fun DrawScope.vela(s: SitioLibretaGotico, a: AireGotico) {
        val U = s.U
        val x = s.velaX
        val k = if (a.oscuro) 1f else 0f
        fun laton(y: Float, f: Float) = s.en(a, P.LATON, Offset(x, y), f)
        // La sombra en el banco.
        drawOval(a.sombra(0.4f), Offset(x - (if (a.oscuro) 14f else 6f) * U, s.pieVela - 2f * U), Size(24f * U, 4f * U))
        // El pie abombado y el astil con sus nudos.
        val pie = s.pieVela
        drawPath(poligonoGotico(x - 11f * U, pie, x + 11f * U, pie, x + 4f * U, pie - 8f * U, x - 4f * U, pie - 8f * U),
            Brush.horizontalGradient(listOf(laton(pie, 0.6f), laton(pie, -0.5f)), x - 11f * U, x + 11f * U))
        drawOval(laton(pie, 0.4f), Offset(x - 11.5f * U, pie - 2.2f * U), Size(23f * U, 3.4f * U))
        drawRect(Brush.horizontalGradient(listOf(laton(pie - 20f * U, 0.5f), laton(pie - 20f * U, -0.5f)), x - 1.6f * U, x + 1.6f * U),
            Offset(x - 1.6f * U, s.arandela), Size(3.2f * U, pie - 8f * U - s.arandela))
        listOf(pie - 17f * U, s.arandela + 12f * U).forEach { y ->
            drawOval(Brush.horizontalGradient(listOf(laton(y, 0.6f), laton(y, -0.5f)), x - 4f * U, x + 4f * U), Offset(x - 4f * U, y - 2.4f * U), Size(8f * U, 4.8f * U))
            drawCircle(a.brillo(0.6f, k * s.kVela(Offset(x, y))), 0.9f * U, Offset(x - 1.8f * U, y - 1f * U))
        }
        // La arandela.
        drawOval(laton(s.arandela, -0.2f), Offset(x - 11f * U, s.arandela - 1.4f * U), Size(22f * U, 5f * U))
        drawOval(laton(s.arandela, 0.5f), Offset(x - 11f * U, s.arandela - 2.4f * U), Size(22f * U, 4.2f * U))
        // El cirio: la cera redonda, los anillos de las horas, el clavo, los chorretones y la mecha.
        val cirio = Rect(x - 4.6f * U, s.cirioArriba, x + 4.6f * U, s.arandela - 0.5f * U)
        val ceraLuz = s.en(a, P.CERA, Offset(x, cirio.top), if (a.oscuro) 0.9f else 0.5f)
        val ceraSombra = s.en(a, P.CERA, Offset(x, cirio.bottom), -0.5f)
        drawRect(Brush.horizontalGradient(listOf(ceraLuz, mezcla(ceraLuz, ceraSombra, 0.45f), ceraSombra), cirio.left, cirio.right), cirio.topLeft, cirio.size)
        if (a.oscuro) drawRect(Brush.verticalGradient(listOf(P.FUEGO.copy(alpha = 0.55f), P.FUEGO.copy(alpha = 0f)), cirio.top, cirio.top + 16f * U), cirio.topLeft, Size(cirio.width, 16f * U))
        val anillos = Path()
        var y = cirio.top + 7f * U
        while (y < cirio.bottom - 3f * U) { anillos.moveTo(cirio.left, y); anillos.lineTo(cirio.right, y); y += 6.5f * U }
        drawPath(anillos, s.en(a, P.GRANA, Offset(x, cirio.center.y), 0f).copy(alpha = 0.55f), style = Stroke(0.7f * U))
        val yc = cirio.top + 7f * U + 6.5f * U * 2
        drawLine(laton(yc, 0.3f), Offset(cirio.right - 1f * U, yc), Offset(cirio.right + 2.4f * U, yc - 0.6f * U), 0.8f * U, cap = StrokeCap.Round)
        drawCircle(laton(yc, 0.6f), 1.1f * U, Offset(cirio.right + 2.4f * U, yc - 0.6f * U))
        drawPath(poligonoGotico(cirio.left, cirio.top + 2f * U, cirio.left + 2.2f * U, cirio.top + 2f * U, cirio.left + 1.8f * U, cirio.top + 15f * U, cirio.left + 0.6f * U, cirio.top + 16f * U), ceraLuz)
        drawOval(mezcla(ceraLuz, P.CERA, 0.3f), Offset(cirio.left, cirio.top - 1.4f * U), Size(cirio.width, 2.8f * U))
        drawLine(P.TINTA, Offset(x, cirio.top), Offset(x + 0.4f * U, cirio.top - 3f * U), 0.8f * U)
        if (a.oscuro) llama(s)
    }

    /** La llama de la vela, con su resplandor cercano. */
    private fun DrawScope.llama(s: SitioLibretaGotico) {
        val U = s.U
        val o = s.llama
        mancha(o, 46f * U, P.LLAMA.copy(alpha = 0.2f))
        mancha(o, 16f * U, P.FUEGO.copy(alpha = 0.45f))
        val gota = Path().apply {
            moveTo(o.x, o.y - 8f * U)
            quadraticTo(o.x + 3.6f * U, o.y + 0.5f * U, o.x, o.y + 5f * U)
            quadraticTo(o.x - 3.6f * U, o.y + 0.5f * U, o.x, o.y - 8f * U); close()
        }
        drawPath(gota, P.LLAMA)
        translate(0f, 1.6f * U) { scaleGota(gota, o, 0.55f) }
        drawOval(P.ULTRAMAR.copy(alpha = 0.6f), Offset(o.x - 1.2f * U, o.y + 2.4f * U), Size(2.4f * U, 2.2f * U))
    }

    private fun DrawScope.scaleGota(gota: Path, o: Offset, f: Float) {
        scale(f, f, o) { drawPath(gota, P.FUEGO) }
    }

    // ---------------------------------------------------------------- el cuerno de tinta y el estuche

    /**
     * El cuerno de tinta, encajado en su agujero del ala izquierda del tablero, con la pluma de ave; el estuche de las plumas
     * (cuero hervido, con sus fajas y su tapa) cuelga de su cordón por el canto del tablero.
     */
    fun DrawScope.cuerno(s: SitioLibretaGotico, a: AireGotico) {
        val U = s.U
        val o = s.cuerno
        // La pluma: su sombra en el muro (de día), el cañón y las barbas.
        val punta = Offset(o.x - 21f * U, o.y - 60f * U)
        val pluma = Path().apply {
            val m0 = Offset(o.x - 8f * U, o.y - 22f * U)
            moveTo(m0.x, m0.y)
            quadraticTo(o.x - 9f * U, o.y - 44f * U, punta.x - 2f * U, punta.y)
            quadraticTo(o.x - 21f * U, o.y - 38f * U, o.x - 11.5f * U, o.y - 20f * U); close()
        }
        if (!a.oscuro) translate(9f * U, 6f * U) { drawPath(pluma, a.sombra(0.16f)) }
        drawLine(s.en(a, P.VITELA, o, 0.3f), Offset(o.x - 1f * U, o.y), punta, 1f * U, cap = StrokeCap.Round)
        drawPath(pluma, s.en(a, mezcla(P.VITELA, P.CALIZA_OSC, 0.2f), punta, 0.2f))
        val barbas = Path()
        for (q in 0 until 7) {
            val f = 0.2f + q * 0.11f
            val b = Offset(o.x - 1f * U + (punta.x - o.x + 1f * U) * f, o.y + (punta.y - o.y) * f)
            barbas.moveTo(b.x, b.y); barbas.lineTo(b.x - 4f * U - 2f * U * azar(4501, q), b.y + 2.4f * U)
        }
        drawPath(barbas, s.en(a, P.CALIZA_OSC, o, -0.4f).copy(alpha = 0.6f), style = Stroke(0.6f * U))
        // El cuerno: el cuerpo que asoma del agujero, la boca con su aro de latón y la tinta.
        val cuerpo = Path().apply {
            moveTo(o.x - 4.6f * U, o.y)
            quadraticTo(o.x - 4.8f * U, o.y + 6f * U, o.x - 2.6f * U, o.y + 11f * U)
            lineTo(o.x + 3f * U, o.y + 11f * U)
            quadraticTo(o.x + 5f * U, o.y + 6f * U, o.x + 4.6f * U, o.y); close()
        }
        drawOval(a.sombra(0.4f), Offset(o.x - 4f * U, o.y + 9f * U), Size(11f * U, 3.4f * U))
        drawPath(cuerpo, Brush.horizontalGradient(listOf(s.en(a, P.CUERNO, o, 0.6f), s.en(a, P.CUERNO, o, -0.1f), s.en(a, mezcla(P.CUERNO, P.CUERO, 0.5f), o, -0.5f)),
            o.x - 4.8f * U, o.x + 5f * U))
        drawOval(s.en(a, P.LATON, o, 0.4f), Offset(o.x - 5f * U, o.y - 1.8f * U), Size(10f * U, 3.6f * U))
        drawOval(P.TINTA, Offset(o.x - 3.6f * U, o.y - 1.1f * U), Size(7.2f * U, 2.2f * U))
        // El cordón y el estuche de las plumas, colgado por el canto izquierdo del tablero.
        val t = s.tablero
        val e = Rect(t.left - 10.5f * U, 150f * U, t.left - 3f * U, 182f * U)
        val cordon = Path().apply {
            moveTo(o.x - 4.6f * U, o.y + 1f * U)
            cubicTo(o.x - 9f * U, o.y + 14f * U, e.center.x + 3f * U, e.top - 16f * U, e.center.x, e.top - 2f * U)
        }
        drawPath(cordon, s.en(a, P.CUERO, o, -0.2f), style = Stroke(0.9f * U))
        if (!a.oscuro) drawRect(a.sombra(0.2f), Offset(e.right, e.top + 3f * U), Size(3f * U, e.height - 2f * U))
        drawRoundRect(Brush.horizontalGradient(listOf(s.en(a, P.CUERO, e.center, 0.5f), s.en(a, P.CUERO, e.center, -0.6f)), e.left, e.right),
            e.topLeft, e.size, androidx.compose.ui.geometry.CornerRadius(3f * U))
        listOf(e.top + 7f * U, e.top + 20f * U).forEach { y -> drawRect(s.en(a, P.CUERO, e.center, 0.6f).copy(alpha = 0.6f), Offset(e.left, y), Size(e.width, 0.9f * U)) }
        drawRect(s.en(a, P.CUERO, e.center, 0.2f), Offset(e.left - 0.6f * U, e.top - 1f * U), Size(e.width + 1.2f * U, 5f * U))
        drawRect(a.sombra(0.3f), Offset(e.left - 0.6f * U, e.top + 4f * U), Size(e.width + 1.2f * U, 0.8f * U))
    }

    // ---------------------------------------------------------------- la jarra

    /** La jarra de loza: el barro desnudo abajo y el vidriado verde que chorrea desde el cuello, el asa y el pico. */
    fun DrawScope.jarra(s: SitioLibretaGotico, a: AireGotico) {
        val U = s.U
        val o = s.jarra
        if (o.x < -20f * U) return
        val cuerpo = Path().apply {
            moveTo(o.x - 6f * U, o.y)
            cubicTo(o.x - 13f * U, o.y - 6f * U, o.x - 12f * U, o.y - 19f * U, o.x - 4.8f * U, o.y - 25f * U)
            lineTo(o.x - 5.6f * U, o.y - 30f * U); lineTo(o.x - 8f * U, o.y - 31.5f * U)
            lineTo(o.x + 5.6f * U, o.y - 30.5f * U); lineTo(o.x + 4.8f * U, o.y - 25f * U)
            cubicTo(o.x + 12f * U, o.y - 19f * U, o.x + 13f * U, o.y - 6f * U, o.x + 6f * U, o.y); close()
        }
        // Las sombras: en el banco y, de día, en el muro.
        drawOval(a.sombra(0.4f), Offset(o.x - 7f * U, o.y - 2f * U), Size(20f * U, 4f * U))
        if (!a.oscuro) translate(6f * U, -2f * U) { drawPath(cuerpo, a.sombra(0.14f)) }
        val asa = Path().apply {
            moveTo(o.x + 4.4f * U, o.y - 27f * U)
            cubicTo(o.x + 13f * U, o.y - 28f * U, o.x + 14f * U, o.y - 18f * U, o.x + 9f * U, o.y - 13f * U)
        }
        drawPath(asa, s.en(a, P.LOZA, o, -0.3f), style = Stroke(2.6f * U, cap = StrokeCap.Round))
        drawPath(cuerpo, Brush.horizontalGradient(listOf(s.en(a, P.BARRO, o, 0.5f), s.en(a, P.BARRO, o, -0.6f)), o.x - 12f * U, o.x + 12f * U))
        // El vidriado: cubre de arriba hasta el vientre y acaba en chorretones.
        val vidriado = Path().apply {
            moveTo(o.x - 13f * U, o.y - 34f * U); lineTo(o.x + 13f * U, o.y - 34f * U); lineTo(o.x + 13f * U, o.y - 12f * U)
            var x = o.x + 13f * U; var q = 0
            while (x > o.x - 13f * U) {
                val gota = (3f + 6f * azar(4601, q)) * U
                lineTo(x - 1.5f * U, o.y - 12f * U + gota); lineTo(x - 3f * U, o.y - 12f * U); x -= 3.6f * U; q++
            }
            lineTo(o.x - 13f * U, o.y - 12f * U); close()
        }
        clipPath(cuerpo) {
            drawPath(vidriado, Brush.horizontalGradient(listOf(s.en(a, P.LOZA, o, 0.6f), s.en(a, P.LOZA, o, -0.1f), s.en(a, P.LOZA, o, -0.7f)), o.x - 12f * U, o.x + 12f * U))
            drawOval(a.brillo(if (a.oscuro) 0.35f else 0.5f, 0f, s.kLuna(o)), Offset(o.x - 8f * U, o.y - 22f * U), Size(3f * U, 7f * U))
        }
        drawOval(P.NOCHE.copy(alpha = 0.7f), Offset(o.x - 5f * U, o.y - 31.6f * U), Size(10f * U, 2.4f * U))
    }

    @Suppress("unused")
    private fun nada() = Unit
}
