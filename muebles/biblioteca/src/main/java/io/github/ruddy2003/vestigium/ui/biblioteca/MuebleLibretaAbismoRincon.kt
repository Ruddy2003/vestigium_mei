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
import androidx.compose.ui.graphics.drawscope.translate
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mancha
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.ideario.vetas
import io.github.ruddy2003.vestigium.ui.muebles.luzMueble
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Lo fijo del rincón de la libreta de Abismo ([MuebleLibretaAbismo]), pintado una vez por tamaño y modo: la pared de tablas con la
 * mancha del ojo de buey, el bao con su curva, la tubería de cobre de la bomba, el reloj de bolsillo en su clavo, el farol, el
 * pupitre (el tablero, su canto y los cajones), el tintero de barco con su pluma, la pizarra de buceo con su lápiz y los
 * candeleros de la barandilla de mar (la varilla, que pasa por delante del libro, va con él).
 */
internal object RinconLibretaAbismo {
    private val P = PaletaAbismo
    /** Lo que crece el óvalo en los tres pasos de la penumbra, en U, de noche (la luna, más neta) y de día (el sol, más suave)... */
    private val PENUMBRA_NOCHE = floatArrayOf(9f, 5.5f, 2.5f)
    private val PENUMBRA_DIA = floatArrayOf(15f, 9f, 4f)
    /** ...y la luz de cada paso. */
    private val PASOS = floatArrayOf(0.15f, 0.4f, 0.7f)

    fun DrawScope.rincon(s: SitioLibretaAbismo, l: LuzLibretaAbismo) {
        pared(s, l)
        curva(s, l)
        bao(s, l)
        tuberia(s, l)
        reloj(s, l)
        pupitre(s, l)
        tintero(s, l)
        pizarra(s, l)
        candeleros(s, l)
        farol(s, l)
    }

    // ---------------------------------------------------------------- la pared

    /** La pared entera y, donde cae la mancha del ojo de buey, la misma pared pintada con esa luz (y su penumbra, más ancha de día). */
    private fun DrawScope.pared(s: SitioLibretaAbismo, l: LuzLibretaAbismo) {
        paredCon(s, l, 0f)
        val pen = if (l.oscuro) PENUMBRA_NOCHE else PENUMBRA_DIA
        for (i in pen.indices) clipPath(s.pano(l.oscuro, 0f, pen[i])) { paredCon(s, l, PASOS[i]) }
        clipPath(s.pano(l.oscuro)) { paredCon(s, l, 1f) }
    }

    /**
     * Pinta [cuerpo] (un plano y lo que lleva) como lo deja la mancha del ojo de buey corrida [corrido]: fuera de ella, en los tres
     * pasos de su penumbra y dentro, estos recortados a [zona] y al óvalo. Así la luz pinta la superficie con su propio color y el
     * borde es el del óvalo en ese plano. [cuerpo] tiene que empezar por algo opaco que cubra [zona].
     */
    private inline fun DrawScope.conMancha(s: SitioLibretaAbismo, l: LuzLibretaAbismo, zona: Rect, corrido: Float, cuerpo: () -> Unit) {
        l.forzar = 0f
        cuerpo()
        val pen = if (l.oscuro) PENUMBRA_NOCHE else PENUMBRA_DIA
        clipRect(zona.left, zona.top, zona.right, zona.bottom) {
            for (i in pen.indices) clipPath(s.pano(l.oscuro, corrido, pen[i])) { l.forzar = PASOS[i]; cuerpo() }
            clipPath(s.pano(l.oscuro, corrido)) { l.forzar = 1f; cuerpo() }
        }
        l.forzar = -1f
    }

    /** El forro de tablas pintadas de blanco roto (el mamparo del Ideario), con la luz [lit] de la mancha. */
    private fun DrawScope.paredCon(s: SitioLibretaAbismo, l: LuzLibretaAbismo, lit: Float) {
        val w = size.width; val h = size.height; val U = s.U; val u = density
        fun c(col: Color, f: Float, p: Offset) = l.color(col, f, l.k(p), lit)
        // El fondo: de día, más claro hacia la escotilla y en sombra a la derecha y abajo; de noche, el charco del farol.
        if (l.oscuro) {
            val dist = floatArrayOf(0f, 25f, 55f, 95f, 140f, 200f, 270f, 360f)
            val radio = 360f * U
            val paradas = Array(dist.size) { i -> (dist[i] / 360f) to c(P.MAMPARO, 0f, Offset(s.llama.x - dist[i] * U * 0.7f, s.llama.y + dist[i] * U * 0.7f)) }
            drawRect(Brush.radialGradient(*paradas, center = s.llama, radius = radio), Offset.Zero, Size(w, h))
        } else {
            val claro = c(mezcla(P.MAMPARO, P.MAMPARO_LUZ, 0.4f), 0f, Offset.Zero)
            val medio = c(P.MAMPARO, 0f, Offset.Zero)
            val hondo = c(mezcla(P.MAMPARO, P.MAMPARO_OSC, 0.7f), 0f, Offset.Zero)
            drawRect(Brush.horizontalGradient(listOf(claro, medio, hondo), s.cx - 200f * U, s.cx + 200f * U), Offset.Zero, Size(w, h))
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, l.a.sombra(0.14f)), s.mesa - 90f * U, s.mesa), Offset(0f, s.mesa - 90f * U), Size(w, h - s.mesa + 90f * U))
        }
        // Las tablas: la junta de cada una (luz arriba, sombra abajo), una de cada tres un poco más honda, y alguna testa.
        val tabla = 19f * U
        var y = s.bao + tabla * 0.6f
        var i = 0
        while (y < h) {
            val k = l.k(Offset(s.cx + 60f * U, y))
            val luzJunta = if (l.oscuro) l.a.brillo(0.42f, k) else luzMueble(0.42f * (if (lit > 0f) 1.35f else 1f))
            if (i % 3 == 1) drawRect(l.a.sombra(0.05f), Offset(0f, y), Size(w, tabla))
            drawRect(l.a.sombra(0.3f), Offset(0f, y - 1.2f * u), Size(w, 1.2f * u))
            drawRect(l.a.sombra(0.1f), Offset(0f, y), Size(w, 2.5f * u))
            drawRect(luzJunta, Offset(0f, y - 2.4f * u), Size(w, 1f * u))
            // Las testas, alternas, a lo ancho del lienzo (cada 150 U, corridas en cada tabla).
            var xt = s.cx - 330f * U + 150f * U * azar(8801, i)
            while (xt < w) {
                if (xt > 0f) {
                    drawRect(l.a.sombra(0.22f), Offset(xt, y), Size(1f * u, tabla))
                    drawRect(if (l.oscuro) l.a.brillo(0.3f, l.k(Offset(xt, y))) else luzMueble(0.3f), Offset(xt + 1f * u, y), Size(0.8f * u, tabla))
                }
                xt += 150f * U
            }
            y += tabla; i++
        }
        val zona = Rect(0f, s.bao, w, h)
        pinceladas(zona, if (l.oscuro) P.NOCHE else P.MAMPARO_OSC, 8802, 40, u, if (l.oscuro) 0.05f else 0.1f)
        pinceladas(zona, if (l.oscuro) P.LLAMA else mezcla(P.MAMPARO, luzMueble(1f), 0.5f), 8803, 16, u, if (l.oscuro) 0.025f else 0.12f)
        // El salitre: manchas blanquecinas y aguadas, más abajo.
        for (k in 0 until 9) {
            val p = Offset(s.cx + (-200f + 400f * azar(8804, k)) * U, (60f + 150f * azar(8805, k)) * U)
            val col = c(mezcla(P.MAMPARO, Color(0xFFF6F3EA), 0.6f), 0f, p)
            val an = (18f + 26f * azar(8806, k)) * U
            drawOval(col.copy(alpha = if (l.oscuro) 0.22f else 0.55f), Offset(p.x, p.y), Size(an, 4.5f * U))
            drawOval(l.a.sombra(0.06f), Offset(p.x + 4f * U, p.y + 4f * U), Size(an * 0.8f, 3f * U))
        }
        // Los desconchones: la pintura saltada y la teca debajo.
        listOf(Offset(-178f, 132f), Offset(-30f, 22f), Offset(150f, 150f), Offset(100f, 32f), Offset(-150f, 46f), Offset(186f, 64f)).forEachIndexed { j, f ->
            val p = Offset(s.cx + f.x * U, f.y * U)
            val sz = (5f + 4f * azar(8810, j)) * U
            val forma = poligonoAbismo(p.x, p.y, p.x + sz, p.y - sz * 0.3f, p.x + sz * 1.6f, p.y + sz * 0.2f, p.x + sz * 0.9f, p.y + sz * 0.7f, p.x + sz * 0.2f, p.y + sz * 0.5f)
            drawPath(forma, c(mezcla(P.TECA, P.MAMPARO_OSC, 0.45f), 0f, p))
            translate(0.8f * u, 0.8f * u) { drawPath(forma, l.a.sombra(0.25f), style = Stroke(0.6f * u)) }
        }
        // Los clavos de las tablas, con su chorrera de óxido.
        listOf(-196f, -52f, 92f, 182f).forEachIndexed { j, fx ->
            var yc = s.bao + tabla * 1.1f + tabla * (j % 2)
            while (yc < h - tabla * 0.3f) {
                val p = Offset(s.cx + fx * U, yc)
                val largo = (7f + 14f * azar(8820 + j, (yc / tabla).toInt())) * U
                drawRect(c(P.OXIDO, 0f, p).copy(alpha = 0.3f), Offset(p.x - 0.8f * u, p.y), Size(1.6f * u, largo))
                drawRect(c(P.OXIDO, 0f, p).copy(alpha = 0.15f), Offset(p.x - 1.6f * u, p.y + largo * 0.2f), Size(3.2f * u, largo * 0.5f))
                drawCircle(c(mezcla(P.OXIDO, P.TINTA, 0.35f), 0f, p), 1.4f * u, p)
                drawCircle(l.a.brillo(0.3f, l.k(p)), 0.6f * u, p - Offset(0.5f * u, 0.5f * u))
                yc += tabla * 2
            }
        }
    }

    /** La sombra de [forma] en la pared: de día, corrida abajo a la derecha; de noche, lejos del farol (y no dentro de la mancha de la luna). */
    private fun DrawScope.sombraPared(s: SitioLibretaAbismo, l: LuzLibretaAbismo, forma: Path, centro: Offset, d: Float = 9f, fuerza: Float = 0.2f) {
        val U = s.U
        if (!l.oscuro) {
            translate(d * U, d * 0.6f * U) { drawPath(forma, l.a.sombra(fuerza)) }
        } else {
            val dx = centro.x - s.llama.x; val dy = centro.y - s.llama.y
            val n = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
            translate(dx / n * d * U, dy / n * d * U) { drawPath(forma, P.NOCHE.copy(alpha = (fuerza * 1.8f).coerceAtMost(0.55f))) }
        }
    }

    // ---------------------------------------------------------------- el bao, su curva y la tubería

    /** El bao de teca que cruza arriba: su cara, las vetas, el canto de abajo y su sombra en la pared. */
    private fun DrawScope.bao(s: SitioLibretaAbismo, l: LuzLibretaAbismo) {
        val w = size.width; val U = s.U; val u = density
        val r = Rect(0f, 0f, w, s.bao)
        if (l.oscuro) {
            val paradas = Array(5) { i -> (i / 4f) to l.t(Offset(w * i / 4f, s.bao * 0.5f)).c(P.TECA, -0.05f) }
            drawRect(Brush.horizontalGradient(*paradas, startX = 0f, endX = w), r.topLeft, r.size)
        } else {
            drawRect(Brush.horizontalGradient(listOf(l.t(Offset(s.cx - 150f * U, 4f * U)).c(P.TECA, 0.06f), l.t(Offset(s.cx, 4f * U)).c(P.TECA), l.t(Offset(w, 4f * U)).c(P.TECA, -0.1f)), 0f, w), r.topLeft, r.size)
        }
        vetas(r, l.a.dia(P.TECA_OSC, 0f, 0.5f).copy(alpha = 0.35f), 8830, densidad = 0.8f, grosor = 0.6f)
        drawRect(l.a.sombra(0.4f), Offset(0f, s.bao - 2.2f * U), Size(w, 2.2f * U))
        drawRect(l.a.brillo(0.3f, l.k(Offset(s.cx, 0f))), Offset(0f, s.bao - 3.2f * U), Size(w, 0.9f * u))
        // La sombra del bao en la pared, más ancha a la derecha (la luz baja por la izquierda).
        drawPath(poligonoAbismo(0f, s.bao, w, s.bao, w, s.bao + 7f * U, 0f, s.bao + 3f * U), l.a.sombra(if (l.oscuro) 0.3f else 0.22f))
        // Los pernos del bao.
        var x = s.cx - 300f * U
        while (x < w) {
            if (x > 0f) clavoAbismo(Offset(x, s.bao * 0.5f), 1.6f * u, l.a, l.k(Offset(x, s.bao)), mezcla(P.PLOMO, P.OXIDO, 0.35f))
            x += 120f * U
        }
    }

    /** La curva del bao (la consola de teca que lo ata al costado), a la izquierda: enmarca la escotilla por debajo. */
    private fun DrawScope.curva(s: SitioLibretaAbismo, l: LuzLibretaAbismo) {
        val U = s.U; val u = density
        val x0 = s.cx - 232f * U; val x1 = s.cx - 166f * U
        val y0 = s.bao; val y1 = s.bao + 84f * U
        val forma = Path().apply {
            moveTo(x0, y0); lineTo(x1, y0)
            cubicTo(x1 - 24f * U, y0 + 6f * U, x0 + 22f * U, y1 - 40f * U, x0 + 8f * U, y1)
            lineTo(x0, y1); close()
        }
        sombraPared(s, l, forma, Offset((x0 + x1) / 2f, (y0 + y1) / 2f), 7f, 0.22f)
        conMancha(s, l, Rect(x0, y0, x1, y1), -4f * U) {
            drawPath(forma, l.t(Offset(x0 + 20f * U, y0 + 30f * U), -4f * U).c(P.TECA, -0.04f))
            clipPath(forma) { vetas(Rect(x0, y0, x1, y1), l.a.dia(P.TECA_OSC, 0f, 0.5f).copy(alpha = 0.35f), 8831, densidad = 0.8f, vertical = true, grosor = 0.6f) }
        }
        val t = l.t(Offset(x0 + 20f * U, y0 + 30f * U), -4f * U)
        // El canto de la curva, con su luz o su filo frío.
        val canto = Path().apply { moveTo(x1, y0); cubicTo(x1 - 24f * U, y0 + 6f * U, x0 + 22f * U, y1 - 40f * U, x0 + 8f * U, y1) }
        drawPath(canto, t.s(0.4f), style = Stroke(2.2f * u))
        drawPath(canto, if (l.oscuro) t.frio(0.5f) else t.b(0.4f), style = Stroke(0.9f * u))
        clavoAbismo(Offset(x0 + 12f * U, y0 + 18f * U), 1.6f * u, l.a, t.k, mezcla(P.PLOMO, P.OXIDO, 0.35f))
        clavoAbismo(Offset(x0 + 10f * U, y0 + 52f * U), 1.6f * u, l.a, t.k, mezcla(P.PLOMO, P.OXIDO, 0.35f))
    }

    /** La tubería de cobre de la bomba (la del Ideario): baja por el bao a la izquierda y corre bajo él, con sus abrazaderas. */
    private fun DrawScope.tuberia(s: SitioLibretaAbismo, l: LuzLibretaAbismo) {
        val w = size.width; val U = s.U; val u = density
        val g = 6.5f * U
        val y = s.tubo
        val xb = s.cx - 150f * U
        val tubo = Path().apply {
            moveTo(xb, -2f * U); lineTo(xb, y - 9f * U)
            cubicTo(xb, y - 2f * U, xb + 2f * U, y, xb + 9f * U, y); lineTo(w + 4f * U, y)
        }
        if (!l.oscuro) translate(5f * U, 4f * U) { drawPath(tubo, l.a.sombra(0.2f), style = Stroke(g)) }
        else translate(-4f * U, 4f * U) { drawPath(tubo, P.NOCHE.copy(alpha = 0.4f), style = Stroke(g)) }
        // El cobre, con su luz arriba; de noche, encendido junto al farol (en tramos, para que el color siga la distancia).
        val tramos = 6
        for (j in 0 until tramos) {
            val xa = w * j / tramos; val xz = w * (j + 1) / tramos
            val t = l.t(Offset((xa + xz) / 2f, y))
            clipRect(xa, -4f * U, xz + 0.5f * u, y + g) {
                drawPath(tubo, t.c(P.COBRE), style = Stroke(g))
                drawPath(tubo, t.c(P.COBRE_OSC).copy(alpha = 0.6f), style = Stroke(g * 0.3f))
                translate(-g * 0.22f, -g * 0.24f) { drawPath(tubo, t.c(P.COBRE_LUZ), style = Stroke(g * 0.28f)) }
                translate(-g * 0.22f, -g * 0.3f) { drawPath(tubo, if (l.oscuro) t.calido(0.7f) else t.b(0.6f), style = Stroke(g * 0.1f)) }
            }
        }
        // Las abrazaderas y una unión con su verdín.
        listOf(-60f, 40f, 160f, 250f).forEach { fx ->
            val x = s.cx + fx * U
            if (x < 0f || x > w) return@forEach
            val t = l.t(Offset(x, y))
            drawRect(t.c(mezcla(P.PLOMO, P.OXIDO, 0.3f)), Offset(x - 2f * U, y - g * 0.75f), Size(4f * U, g * 1.5f))
            drawRect(t.b(0.3f), Offset(x - 2f * U, y - g * 0.75f), Size(1f * u, g * 1.5f))
            clavoAbismo(Offset(x, y - g * 1.05f), 1.1f * u, l.a, t.k, mezcla(P.PLOMO, P.OXIDO, 0.4f))
        }
        val pu = Offset(s.cx + 100f * U, y)
        val tu = l.t(pu)
        drawRect(tu.c(mezcla(P.COBRE, P.LATON, 0.5f)), Offset(pu.x - g * 0.7f, pu.y - g * 0.7f), Size(g * 1.4f, g * 1.4f))
        drawRect(tu.b(0.4f), Offset(pu.x - g * 0.7f, pu.y - g * 0.7f), Size(g * 1.4f, 1f * u))
        drawOval(tu.c(P.VERDIN).copy(alpha = 0.65f), Offset(pu.x - g * 0.5f, pu.y + g * 0.1f), Size(g * 1.1f, g * 0.5f))
        val pb = Offset(xb, y - 30f * U)
        val tb = l.t(pb)
        drawRect(tb.c(mezcla(P.COBRE, P.LATON, 0.5f)), Offset(pb.x - g * 0.7f, pb.y - g * 0.6f), Size(g * 1.4f, g * 1.2f))
        drawOval(tb.c(P.VERDIN).copy(alpha = 0.6f), Offset(pb.x - g * 0.4f, pb.y + g * 0.2f), Size(g * 0.9f, g * 0.45f))
    }

    // ---------------------------------------------------------------- el reloj

    /**
     * El reloj de bolsillo del que lleva la bomba, colgado de su clavo por la cadena (con él se toma el tiempo de cada bajada): la
     * caja de latón con su asa y su corona, la esfera de esmalte con sus marcas (sin cifras), las agujas y el vidrio.
     */
    private fun DrawScope.reloj(s: SitioLibretaAbismo, l: LuzLibretaAbismo) {
        val U = s.U; val u = density
        val clavo = s.reloj
        val c = Offset(clavo.x + 1f * U, clavo.y + 21f * U)
        val r = 10.5f * U
        val t = l.t(c)
        // La cadena: dos ramales del clavo al asa, uno más largo que cuelga en curva.
        val cad = t.c(mezcla(P.LATON, P.LATON_OSC, 0.3f))
        val asa = Offset(c.x, c.y - r - 3.2f * U)
        drawLine(cad, clavo, asa, 1.1f * u)
        val bucle = Path().apply { moveTo(clavo.x, clavo.y); cubicTo(clavo.x + 14f * U, clavo.y + 6f * U, clavo.x + 16f * U, clavo.y + 30f * U, c.x + r * 0.9f, c.y + 2f * U) }
        drawPath(bucle, l.a.sombra(0.2f), style = Stroke(1.6f * u))
        drawPath(bucle, cad, style = Stroke(1f * u, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(1.6f * u, 0.8f * u))))
        // La sombra en la pared.
        val caja = Path().apply { addOval(Rect(c, r)); addOval(Rect(asa, 2.6f * U)) }
        sombraPared(s, l, caja, c, 5f, 0.22f)
        // La caja, el asa y la corona.
        drawCircle(t.c(P.LATON_OSC), 3f * U, asa, style = Stroke(1.4f * u))
        drawRect(t.c(P.LATON), Offset(c.x - 2f * U, c.y - r - 2.6f * U), Size(4f * U, 3.4f * U))
        drawCircle(t.c(P.LATON), r, c)
        drawCircle(t.c(P.LATON_OSC), r, c, style = Stroke(1.2f * u))
        drawArc(if (l.oscuro) t.frio(0.7f) else t.b(0.6f), 150f, 110f, false, Offset(c.x - r + 1f * U, c.y - r + 1f * U), Size(r * 2 - 2f * U, r * 2 - 2f * U), style = Stroke(1.2f * u))
        // La esfera, con doce marcas y las dos agujas.
        val re = r * 0.78f
        drawCircle(t.c(Color(0xFFF1EBDA)), re, c)
        for (k in 0 until 12) {
            val an = k * PI / 6
            val largo = if (k % 3 == 0) 0.24f else 0.14f
            drawLine(t.c(P.TINTA).copy(alpha = 0.7f), Offset(c.x + re * 0.9f * cos(an).toFloat(), c.y + re * 0.9f * sin(an).toFloat()),
                Offset(c.x + re * (0.9f - largo) * cos(an).toFloat(), c.y + re * (0.9f - largo) * sin(an).toFloat()), 0.6f * u)
        }
        drawLine(t.c(P.TINTA), c, Offset(c.x + re * 0.38f, c.y - re * 0.42f), 1.1f * u, StrokeCap.Round)
        drawLine(t.c(P.TINTA), c, Offset(c.x - re * 0.1f, c.y + re * 0.68f), 0.8f * u, StrokeCap.Round)
        drawCircle(t.c(P.TINTA), 0.9f * u, c)
        drawArc(Color.White.copy(alpha = if (l.oscuro) 0.12f else 0.4f), 200f, 60f, false, Offset(c.x - re * 0.8f, c.y - re * 0.8f), Size(re * 1.6f, re * 1.6f), style = Stroke(1.2f * u))
        // El clavo.
        clavoAbismo(clavo, 1.5f * u, l.a, t.k, mezcla(P.PLOMO, P.OXIDO, 0.4f))
    }

    // ---------------------------------------------------------------- el pupitre

    /** El pupitre: el tablero de teca, su canto con la chapa de latón y el cuerpo con los cajones. */
    private fun DrawScope.pupitre(s: SitioLibretaAbismo, l: LuzLibretaAbismo) {
        val w = size.width; val h = size.height; val U = s.U; val u = density
        val x0 = s.mesaIzq; val x1 = s.mesaDer
        // La sombra del pupitre en la pared: de día a la derecha; de noche, a la izquierda (el farol está a la derecha).
        if (!l.oscuro) drawRect(l.a.sombra(0.2f), Offset(x1, s.mesa + 2f * U), Size(12f * U, h))
        else drawRect(Brush.horizontalGradient(listOf(P.NOCHE.copy(alpha = 0f), P.NOCHE.copy(alpha = 0.4f)), x0 - 14f * U, x0), Offset(x0 - 14f * U, s.mesa + 4f * U), Size(14f * U, h))
        // El tablero, en escorzo: más ancho delante. La mancha le llega corrida (está delante de la pared) y su borde se quiebra.
        val tablero = poligonoAbismo(x0, s.mesa, x1, s.mesa, x1 + 4f * U, s.frente, x0 - 4f * U, s.frente)
        conMancha(s, l, Rect(x0 - 4f * U, s.mesa, x1 + 4f * U, s.frente), -14f * U) {
            val paradas = Array(5) { i -> (i / 4f) to l.t(Offset(x0 + (x1 - x0) * i / 4f, s.mesa + 4f * U), -14f * U).c(mezcla(P.TECA, P.TECA_LUZ, 0.45f), 0.02f) }
            drawPath(tablero, Brush.horizontalGradient(*paradas, startX = x0, endX = x1))
            clipPath(tablero) { vetas(Rect(x0 - 4f * U, s.mesa, x1 + 4f * U, s.frente), l.a.dia(P.TECA_OSC, 0f, 0.5f).copy(alpha = 0.3f), 8850, densidad = 0.9f, grosor = 0.5f) }
        }
        drawRect(l.a.sombra(0.3f), Offset(x0, s.mesa), Size(x1 - x0, 1.4f * U))
        // El canto del tablero, con su chapa de latón arriba, y el cuerpo con los cajones: el plano de delante, más corrido aún.
        val ca = Rect(x0 - 4f * U, s.frente, x1 + 4f * U, s.canto)
        conMancha(s, l, ca, -26f * U) {
            franja(s, l, ca, P.TECA, 0f, -26f * U)
            drawRect(l.a.sombra(0.35f), Offset(ca.left, ca.bottom - 1.2f * u), Size(ca.width, 1.2f * u))
            franja(s, l, Rect(ca.left, ca.top, ca.right, ca.top + 2f * U), P.LATON, 0.04f, -26f * U)
            drawRect(l.t(Offset(x0, s.frente), -26f * U).let { t -> if (l.oscuro) t.frio(0.7f) else t.b(0.6f) }, Offset(ca.left, ca.top), Size(ca.width * 0.5f, 0.8f * u))
            drawRect(l.a.brillo(0.6f, l.k(Offset(x1, s.frente))), Offset(ca.center.x, ca.top), Size(ca.width * 0.5f, 0.8f * u))
        }
        val cu = Rect(x0, s.canto, x1, h + 2f * U)
        val medio = s.cx + 12f * U
        conMancha(s, l, Rect(x0, s.canto, x1, h), -26f * U) {
            franja(s, l, cu, P.TECA_OSC, 0.05f, -26f * U)
            listOf(Rect(x0 + 7f * U, s.cajones, medio - 3f * U, s.cajones + 36f * U), Rect(medio + 3f * U, s.cajones, x1 - 7f * U, s.cajones + 36f * U),
                Rect(x0 + 7f * U, s.cajones + 42f * U, medio - 3f * U, h + 6f * U), Rect(medio + 3f * U, s.cajones + 42f * U, x1 - 7f * U, h + 6f * U)).forEachIndexed { j, r ->
                cajon(s, l, r, j)
            }
        }
        // Las cantoneras de latón de las esquinas de arriba.
        listOf(x0 - 4f * U, x1 + 4f * U).forEachIndexed { j, x ->
            val t = l.t(Offset(x, s.canto), -26f * U)
            val sg = if (j == 0) 1f else -1f
            drawPath(poligonoAbismo(x, s.frente, x + sg * 9f * U, s.frente, x + sg * 9f * U, s.frente + 3f * U, x + sg * 3f * U, s.frente + 3f * U, x + sg * 3f * U, s.canto + 12f * U, x, s.canto + 12f * U), t.c(P.LATON, -0.02f))
            clavoAbismo(Offset(x + sg * 1.6f * U, s.canto + 7f * U), 0.9f * u, l.a, t.k, P.LATON_OSC)
        }
        // Lo lejano, abajo, se hunde (más de noche y en el lado contrario al farol).
        if (l.oscuro) drawRect(Brush.verticalGradient(listOf(Color.Transparent, P.NOCHE.copy(alpha = 0.45f)), s.cajones, h), Offset(0f, s.cajones), Size(w, h - s.cajones))
        else drawRect(Brush.verticalGradient(listOf(Color.Transparent, l.a.sombra(0.16f)), s.cajones + 10f * U, h), Offset(x0, s.cajones + 10f * U), Size(x1 - x0, h - s.cajones))
    }

    /** Una franja de [col] a lo ancho de [r], con la luz del momento en cinco tramos (de noche, el farol de un lado y la luna del otro). */
    private fun DrawScope.franja(s: SitioLibretaAbismo, l: LuzLibretaAbismo, r: Rect, col: Color, f: Float, corrido: Float) {
        val paradas = Array(6) { i -> (i / 5f) to l.t(Offset(r.left + r.width * i / 5f, r.center.y), corrido).c(col, f) }
        drawRect(Brush.horizontalGradient(*paradas, startX = r.left, endX = r.right), r.topLeft, r.size)
    }

    /** Un cajón: el frente con su bisel, el tirador de concha de latón y, en el de la derecha, el bocallave. */
    private fun DrawScope.cajon(s: SitioLibretaAbismo, l: LuzLibretaAbismo, r: Rect, j: Int) {
        val U = s.U; val u = density
        drawRect(l.a.sombra(0.45f), Offset(r.left - 1f * u, r.top - 1f * u), Size(r.width + 2f * u, r.height + 2f * u))
        franja(s, l, r, P.TECA, -0.02f, -26f * U)
        vetas(r, l.a.dia(P.TECA_OSC, 0f, 0.5f).copy(alpha = 0.3f), 8860 + j, densidad = 0.7f, grosor = 0.5f)
        val tA = l.t(Offset(r.center.x, r.top), -26f * U)
        drawRect(tA.b(0.45f), r.topLeft, Size(r.width, 1f * u))
        drawRect(tA.b(0.25f), r.topLeft, Size(1f * u, r.height))
        drawRect(tA.s(0.35f), Offset(r.left, r.bottom - 1.6f * u), Size(r.width, 1.6f * u))
        drawRect(tA.s(0.25f), Offset(r.right - 1.4f * u, r.top), Size(1.4f * u, r.height))
        // El panel rebajado.
        val pa = Rect(r.left + 6f * U, r.top + 5f * U, r.right - 6f * U, r.bottom - 5f * U)
        if (pa.height > 4f * U) {
            drawRect(tA.s(0.25f), pa.topLeft, Size(pa.width, 1f * u))
            drawRect(tA.b(0.3f), Offset(pa.left, pa.bottom - 1f * u), Size(pa.width, 1f * u))
        }
        // El tirador de concha.
        val c = Offset(r.center.x, r.top + 17f * U)
        if (c.y > r.bottom - 4f * U) return
        val t = l.t(c, -26f * U)
        drawArc(t.s(0.4f), 0f, 180f, true, Offset(c.x - 9f * U + 1.2f * u, c.y - 5f * U + 2f * u), Size(18f * U, 11f * U))
        drawArc(t.c(P.LATON), 0f, 180f, true, Offset(c.x - 9f * U, c.y - 5f * U), Size(18f * U, 11f * U))
        drawRect(t.c(P.LATON, 0.04f), Offset(c.x - 11f * U, c.y - 2f * U), Size(22f * U, 3f * U))
        drawRect(t.b(0.55f), Offset(c.x - 11f * U, c.y - 2f * U), Size(22f * U, 0.9f * u))
        drawArc(t.s(0.35f), 20f, 140f, false, Offset(c.x - 7f * U, c.y - 2f * U), Size(14f * U, 7f * U), style = Stroke(1f * u))
        listOf(-9f, 9f).forEach { dx -> drawCircle(t.c(P.LATON_OSC), 0.9f * u, Offset(c.x + dx * U, c.y - 0.5f * U)) }
        if (j == 1) {
            val b = Offset(r.center.x + 34f * U, r.top + 14f * U)
            drawOval(t.c(P.LATON), Offset(b.x - 3f * U, b.y - 4.5f * U), Size(6f * U, 9f * U))
            drawCircle(t.c(P.TINTA), 1.1f * U, Offset(b.x, b.y - 1f * U))
            drawRect(t.c(P.TINTA), Offset(b.x - 0.5f * U, b.y - 1f * U), Size(1f * U, 3f * U))
        }
    }

    /**
     * Los candeleros de la barandilla de mar, a lo largo del canto del tablero (que nada se caiga con el balanceo): fuera de donde
     * pisa el libro. La varilla que los une pasa por delante del libro y se pinta con él ([LibroLibretaAbismo]).
     */
    private fun DrawScope.candeleros(s: SitioLibretaAbismo, l: LuzLibretaAbismo) {
        val U = s.U
        val y = s.frente - 7f * U
        val xa = s.mesaIzq + 4f * U; val xb = s.mesaDer - 4f * U
        val n = 7
        for (i in 0..n) {
            val x = xa + (xb - xa) * i / n
            if (x > s.libroIzq - 4f * U && x < s.libroDer + 4f * U) continue
            val t = l.t(Offset(x, y), -12f * U)
            drawRect(t.s(0.3f), Offset(x + 1f * U, y), Size(2f * U, s.frente - y))
            drawRect(t.c(P.LATON_OSC), Offset(x - 1f * U, y), Size(2f * U, s.frente - y))
            drawRect(t.b(0.4f), Offset(x - 1f * U, y), Size(0.6f * density, s.frente - y))
            drawRect(t.c(P.LATON), Offset(x - 2f * U, s.frente - 1.6f * U), Size(4f * U, 1.6f * U))
        }
    }

    // ---------------------------------------------------------------- lo de encima

    /** El tintero de barco: el vidrio de base ancha con la tinta dentro, el cuello y la tapa de latón abierta, y la pluma. */
    private fun DrawScope.tintero(s: SitioLibretaAbismo, l: LuzLibretaAbismo) {
        val U = s.U; val u = density
        val p = s.tintero
        val t = l.t(Offset(p.x, p.y - 8f * U), -12f * U)
        contactoAbismo(Offset(p.x + (if (l.oscuro) -4f else 5f) * U, p.y), 44f * U, 6f * U, l.a, 0.3f)
        // La pluma, apoyada en la boca, por detrás del cuello.
        val boca = Offset(p.x, p.y - 21f * U)
        val punta = Offset(boca.x - 2f * U, boca.y + 6f * U)
        val cabo = Offset(boca.x + 26f * U, boca.y - 44f * U)
        drawLine(t.s(0.25f), punta + Offset(4f * U, 3f * U), cabo + Offset(6f * U, 4f * U), 2.6f * U, StrokeCap.Round)
        drawLine(t.c(Color(0xFF6E4024)), punta + Offset(2.8f * U, -4.8f * U), cabo, 2.4f * U, StrokeCap.Round)
        drawLine(if (l.oscuro) t.frio(0.5f) else t.b(0.4f), punta + Offset(2.4f * U, -5.4f * U), cabo + Offset(-0.6f * U, -0.4f * U), 0.7f * u)
        drawLine(t.c(P.HOJALATA, 0.05f), punta + Offset(1.2f * U, -2f * U), punta + Offset(3.4f * U, -5.8f * U), 2.2f * U)
        // El vidrio: ancho abajo, en dos planos (el claro a la izquierda), con la tinta dentro.
        val cuerpo = poligonoAbismo(p.x - 20f * U, p.y, p.x + 20f * U, p.y, p.x + 8f * U, p.y - 15f * U, p.x - 8f * U, p.y - 15f * U)
        drawPath(cuerpo, t.c(mezcla(P.VIDRIO, Color(0xFF1C2A3E), 0.4f)))
        drawPath(poligonoAbismo(p.x - 20f * U, p.y, p.x - 2f * U, p.y, p.x - 2f * U, p.y - 15f * U, p.x - 8f * U, p.y - 15f * U), t.c(mezcla(P.VIDRIO, P.AZUL_CARTA, 0.4f), 0.08f))
        drawPath(poligonoAbismo(p.x - 16f * U, p.y - 2f * U, p.x + 16f * U, p.y - 2f * U, p.x + 9f * U, p.y - 9f * U, p.x - 9f * U, p.y - 9f * U), t.c(Color(0xFF141A2A)))
        drawLine(if (l.oscuro) t.frio(0.8f) else t.b(0.75f), Offset(p.x - 17f * U, p.y - 2f * U), Offset(p.x - 8f * U, p.y - 13.5f * U), 1.1f * u)
        drawLine(t.calido(0.6f), Offset(p.x + 17f * U, p.y - 2f * U), Offset(p.x + 8f * U, p.y - 13.5f * U), 1f * u)
        drawRect(t.s(0.3f), Offset(p.x - 20f * U, p.y - 1.6f * U), Size(40f * U, 1.6f * U))
        // El cuello de latón y la tapa abierta hacia atrás.
        val cu = Rect(p.x - 6f * U, p.y - 21f * U, p.x + 6f * U, p.y - 15f * U)
        drawRect(t.c(P.LATON), cu.topLeft, cu.size)
        clipRect(cu.left, cu.top, cu.right, cu.bottom) { cilindroAbismo(cu, l.a, t.k, if (l.oscuro) 1f else -1f) }
        drawRect(t.c(P.LATON_OSC), Offset(cu.left - 1f * U, cu.top), Size(cu.width + 2f * U, 1.6f * U))
        rotate(-58f, Offset(p.x + 6f * U, cu.top)) {
            drawOval(t.c(P.LATON_OSC), Offset(p.x - 1f * U, cu.top - 2.4f * U), Size(14f * U, 3.6f * U))
            drawOval(t.c(P.LATON, 0.04f), Offset(p.x - 1f * U, cu.top - 3f * U), Size(14f * U, 3f * U))
        }
        drawCircle(t.c(P.LATON_OSC), 1.2f * U, Offset(p.x + 6f * U, cu.top))
        destelloAbismo(Offset(p.x - 3f * U, cu.top + 2f * U), 1f * u, l.a, t.k)
    }

    /**
     * La pizarra de buceo de las fichas del Ideario, de pie en el tablero y apoyada en la pared: lo apuntado a lápiz abajo, junto a
     * la bomba (renglones que no se leen), el agujero con su cordón amarillo y el lápiz que cuelga.
     */
    private fun DrawScope.pizarra(s: SitioLibretaAbismo, l: LuzLibretaAbismo) {
        val U = s.U; val u = density
        val pie = s.pizarra
        val r = Rect(pie.x - 20f * U, pie.y - 62f * U, pie.x + 20f * U, pie.y)
        val t = l.t(r.center, -10f * U)
        contactoAbismo(Offset(pie.x + (if (l.oscuro) -6f else 6f) * U, pie.y - 1f * U), 48f * U, 6f * U, l.a, 0.3f)
        rotate(-7f, Offset(r.center.x, r.bottom)) {
            val sombra = if (l.oscuro) Offset(-6f * U, 3f * U) else Offset(6f * U, 4f * U)
            drawRoundRect(if (l.oscuro) P.NOCHE.copy(alpha = 0.45f) else l.a.sombra(0.25f), r.topLeft + sombra, r.size, CornerRadius(3f * U))
            // El grueso de la tabla, abajo y a un lado.
            drawRoundRect(t.c(Color(0xFF9C9C92)), r.topLeft + Offset(if (l.oscuro) -2.4f * U else 2.4f * U, 1.6f * U), r.size, CornerRadius(3f * U))
            drawRoundRect(t.c(Color(0xFFD9D8CD)), r.topLeft, r.size, CornerRadius(3f * U))
            // El lado de la sombra, el canto con su grueso y la luz del borde.
            val lado = if (l.oscuro) r.left else r.right - 8f * U
            drawRect(t.s(0.12f), Offset(lado, r.top + 2f * U), Size(8f * U, r.height - 4f * U))
            drawRoundRect(t.s(0.35f), r.topLeft, r.size, CornerRadius(3f * U), style = Stroke(0.8f * u))
            drawRect(if (l.oscuro) t.calido(0.55f) else t.b(0.55f), Offset(r.left + 3f * U, r.top), Size(r.width - 6f * U, 1f * u))
            if (l.oscuro) drawRect(t.calido(0.5f), Offset(r.right - 1f * u, r.top + 3f * U), Size(1f * u, r.height - 6f * U))
            // Lo apuntado: renglones grises de largos distintos, sin letras.
            for (i in 0 until 5) {
                val y = r.top + (17f + 8.5f * i) * U
                val largo = r.width * (0.35f + 0.45f * azar(8870, i))
                drawLine(t.c(P.PLOMO).copy(alpha = 0.55f), Offset(r.left + 6f * U, y), Offset(r.left + 6f * U + largo, y), 0.9f * u)
            }
            drawCircle(t.s(0.6f), 2f * U, Offset(r.center.x, r.top + 6f * U))
        }
        // El cordón por el agujero y el lápiz que cuelga por delante.
        val agujero = Offset(r.center.x - 0.8f * U, r.top + 6f * U)
        val lapiz = Offset(r.right + 4f * U, r.top + 32f * U)
        val cor = t.c(P.AMARILLO_CORDON)
        drawPath(Path().apply { moveTo(agujero.x, agujero.y); cubicTo(agujero.x + 8f * U, agujero.y - 6f * U, r.right + 6f * U, r.top + 4f * U, lapiz.x, lapiz.y) }, cor, style = Stroke(1.1f * u))
        rotate(10f, lapiz) {
            drawRect(t.s(0.3f), Offset(lapiz.x - 1f * U + 2f * U, lapiz.y + 2f * U), Size(3.4f * U, 26f * U))
            drawRect(t.c(Color(0xFF8E5A2C)), Offset(lapiz.x - 1.7f * U, lapiz.y), Size(3.4f * U, 24f * U))
            drawRect(t.b(0.35f), Offset(lapiz.x - 1.7f * U, lapiz.y), Size(1f * u, 24f * U))
            drawPath(poligonoAbismo(lapiz.x - 1.7f * U, lapiz.y + 24f * U, lapiz.x + 1.7f * U, lapiz.y + 24f * U, lapiz.x, lapiz.y + 29f * U), t.c(Color(0xFFD9B98A)))
            drawCircle(t.c(P.PLOMO), 0.8f * U, Offset(lapiz.x, lapiz.y + 28f * U))
        }
    }

    // ---------------------------------------------------------------- el farol

    /**
     * El farol de barco del Ideario, colgado del bao por su cadena: el gancho, la argolla, la chimenea y el sombrerete, el cristal con
     * sus costillas y su jaula, el depósito de latón. De día, apagado; de noche, encendido, con su halo por encima de lo cercano.
     */
    private fun DrawScope.farol(s: SitioLibretaAbismo, l: LuzLibretaAbismo) {
        val U = s.U; val u = density
        val cx = s.farolX
        val ll = s.llama
        val fw = 30f * U
        val sombT = ll.y - 30f * U; val sombB = ll.y - 20f * U
        val crT = sombB; val crB = ll.y + 13f * U
        val depB = crB + 11f * U
        val todo = Path().apply { addRect(Rect(cx - fw * 0.5f, sombT, cx + fw * 0.5f, depB)) }
        if (!l.oscuro) sombraPared(s, l, todo, Offset(cx, ll.y), 9f, 0.18f)
        val t = if (l.oscuro) TonoLibretaAbismo(l, 0.9f, 0f) else l.t(Offset(cx, ll.y), -8f * U)
        // El gancho del bao, la cadena y la argolla.
        drawArc(t.c(mezcla(P.PLOMO, P.OXIDO, 0.4f)), 0f, 180f, false, Offset(cx - 3f * U, s.bao - 1f * U), Size(6f * U, 5f * U), style = Stroke(1.8f * u))
        var yc = s.bao + 3f * U
        var j = 0
        while (yc < sombT - 12f * U) {
            val esl = if (j % 2 == 0) Rect(cx - 2f * U, yc, cx + 2f * U, yc + 6f * U) else Rect(cx - 0.6f * U, yc, cx + 0.6f * U, yc + 6f * U)
            drawOval(t.c(P.LATON_OSC), esl.topLeft, esl.size, style = Stroke(1.3f * u))
            yc += 4.6f * U; j++
        }
        drawOval(t.c(P.LATON), Offset(cx - 4f * U, sombT - 14f * U), Size(8f * U, 9f * U), style = Stroke(1.5f * u))
        // La chimenea y el sombrerete.
        val chim = Rect(cx - fw * 0.13f, sombT - 7f * U, cx + fw * 0.13f, sombT)
        drawRect(t.c(P.LATON), chim.topLeft, chim.size)
        drawRect(t.c(mezcla(P.LATON, P.COBRE, 0.3f)), Offset(chim.left - 1.5f * u, chim.top), Size(chim.width + 3f * u, 2f * u))
        val somb = poligonoAbismo(cx - fw * 0.15f, sombT, cx + fw * 0.15f, sombT, cx + fw * 0.52f, sombB, cx - fw * 0.52f, sombB)
        drawPath(somb, t.c(P.LATON))
        clipPath(somb) {
            drawRect(if (l.oscuro) P.LLAMA.copy(alpha = 0.18f) else luzMueble(0.32f), Offset(cx - fw * 0.5f, sombT), Size(fw * 0.3f, sombB - sombT))
            drawRect(l.a.sombra(0.28f), Offset(cx + fw * 0.15f, sombT), Size(fw * 0.4f, sombB - sombT))
        }
        // El cristal: de día, el vidrio con su reflejo; de noche, la llama.
        val cr = Rect(cx - fw * 0.42f, crT, cx + fw * 0.42f, crB)
        if (l.oscuro) {
            drawRoundRect(Color(0xFFFFD98E), cr.topLeft, cr.size, CornerRadius(fw * 0.12f))
            drawRect(P.LLAMA.copy(alpha = 0.6f), Offset(cr.left, cr.bottom - cr.height * 0.35f), Size(cr.width, cr.height * 0.35f))
            drawOval(Color(0xFFFFB24A), Offset(ll.x - fw * 0.1f, ll.y - fw * 0.22f), Size(fw * 0.2f, fw * 0.36f))
            drawOval(P.FUEGO, Offset(ll.x - fw * 0.05f, ll.y - fw * 0.12f), Size(fw * 0.1f, fw * 0.22f))
        } else {
            drawRoundRect(mezcla(P.MAMPARO, P.VIDRIO, 0.25f), cr.topLeft, cr.size, CornerRadius(fw * 0.12f))
            drawRect(l.a.sombra(0.2f), Offset(cx + fw * 0.12f, cr.top), Size(fw * 0.3f, cr.height))
            drawRect(mezcla(P.TINTA, P.TECA, 0.3f), Offset(cx - fw * 0.03f, crB - cr.height * 0.3f), Size(fw * 0.06f, cr.height * 0.1f))
            drawRect(l.a.sombra(0.18f), Offset(cr.left, cr.top), Size(cr.width, cr.height * 0.18f))
            drawRect(luzMueble(0.65f), Offset(cx - fw * 0.3f, cr.top + 2f * u), Size(1.6f * u, cr.height * 0.7f))
        }
        listOf(-0.22f, 0f, 0.22f).forEach { fx -> drawLine(if (l.oscuro) Color(0xFFB57A2E).copy(alpha = 0.45f) else l.a.sombra(0.15f), Offset(cx + fw * fx, cr.top), Offset(cx + fw * fx, cr.bottom), 0.8f * u) }
        listOf(-0.42f, -0.14f, 0.14f, 0.42f).forEach { fx -> drawLine(t.c(mezcla(P.LATON, P.TINTA, 0.35f)), Offset(cx + fw * fx, cr.top), Offset(cx + fw * fx, cr.bottom), 1.1f * u) }
        listOf(0.35f, 0.7f).forEach { fy -> drawLine(t.c(mezcla(P.LATON, P.TINTA, 0.35f)), Offset(cr.left - 1f * u, cr.top + cr.height * fy), Offset(cr.right + 1f * u, cr.top + cr.height * fy), 1.2f * u) }
        // El depósito de latón.
        val dep = Rect(cx - fw * 0.5f, crB, cx + fw * 0.5f, depB)
        drawRect(t.c(P.LATON), dep.topLeft, dep.size)
        clipRect(dep.left, dep.top, dep.right, dep.bottom) { cilindroAbismo(dep, l.a, if (l.oscuro) 0.9f else 1f, if (l.oscuro) 1f else -1f, 1.4f) }
        drawRect(t.c(mezcla(P.LATON, P.COBRE, 0.3f)), Offset(dep.left - 1f * u, dep.top), Size(dep.width + 2f * u, 2f * u))
        if (l.oscuro) drawRect(P.LLAMA.copy(alpha = 0.7f), Offset(dep.left, dep.top), Size(dep.width, 1.2f * u))
        drawOval(t.c(P.VERDIN).copy(alpha = 0.45f), Offset(dep.left + dep.width * 0.55f, dep.bottom - dep.height * 0.4f), Size(dep.width * 0.3f, dep.height * 0.3f))
        if (!l.oscuro) destelloAbismo(Offset(dep.left + dep.width * 0.25f, dep.top + dep.height * 0.35f), 1.2f * u, l.a, 1f)
        // La luz del farol, por encima de lo que tiene cerca.
        if (l.oscuro) {
            mancha(ll + Offset(0f, 14f * U), 170f * U, P.LLAMA.copy(alpha = 0.08f))
            mancha(ll + Offset(0f, 6f * U), 72f * U, P.LLAMA.copy(alpha = 0.18f))
            mancha(ll, 24f * U, Color(0xFFFFE2A8).copy(alpha = 0.35f))
        }
    }
}
