package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.luminance
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.ACACIA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.ACACIA_HONDA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.ACACIA_LUZ
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.AZUL
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.BARRO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.JUNCO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.LINO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.NEGRO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.PAPIRO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.PAPIRO_HONDO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.PAPIRO_LUZ
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.ROJO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.TINTA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.TINTA_ROJA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.YESO
import io.github.ruddy2003.vestigium.ui.biblioteca.RinconLibretaEgipto.porTiras
import io.github.ruddy2003.vestigium.ui.biblioteca.RinconLibretaEgipto.sombraBlanda
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.granoMueble
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * El papiro del escriba y lo que hay junto a él en la mesa: la hoja tendida con sus columnas (pautas y trazos sin forma de
 * signo: tinta negra y rúbricas rojas), el rollo de lo escrito con su canto en espiral, el rollo en blanco, la paleta con sus
 * pastillas y sus cálamos, el jarrito del agua y la tablilla estucada con el nombre y la cuenta.
 */
internal object PapiroLibretaEgipto {

    // ---------------------------------------------------------------- la hoja

    /**
     * Un trozo de la hoja tendida, de [x0] a [x1] (dp desde el medio): el papiro con su luz, el paño de la puerta y sus fibras
     * (de noche, con [tiras], cada tira de la hoja con la luz de su sitio).
     */
    fun DrawScope.trozoHoja(s: SitioLibretaEgipto, l: LuzLibretaEgipto, x0: Float, x1: Float, tiras: Boolean = false) {
        val U = s.U
        val forma = s.trozo(x0, x1, s.tN, s.tF)
        val caja = forma.getBounds()
        planoEgipto(l, forma, PAPIRO, caja, vela = 1f, pano = true)
        // Las fibras de la cara escrita: a lo ancho, a trozos.
        val fibras = Path()
        var t = s.tN + 0.012f; var k = 0
        while (t < s.tF) {
            var xa = x0 - 20f * azar(914, k)
            while (xa < x1) {
                val largo = 18f + 40f * azar(915, k + (xa * 7).toInt())
                val a = s.mesa(xa, t); val b = s.mesa(xa + largo, t + (azar(916, k) - 0.5f) * 0.006f)
                fibras.moveTo(a.x, a.y); fibras.lineTo(b.x, b.y)
                xa += largo + 6f + 14f * azar(917, k + (xa * 3).toInt())
            }
            t += 0.014f + 0.018f * azar(913, k); k++
        }
        // Las juntas de las hojas pegadas: una franja apenas más honda cada tanto.
        val juntas = ArrayList<Path>()
        var j = s.xR - 31f
        while (j > x0) {
            if (j < x1) juntas.add(s.trozo(j - 1.6f, j + 1.6f, s.tN, s.tF))
            j -= 64f
        }
        clipPath(forma) {
            val pintar: DrawScope.(Offset) -> Unit = { p ->
                drawPath(fibras, l.c(PAPIRO_HONDO, p).copy(alpha = 0.13f), style = Stroke(0.45f * U))
                for (junta in juntas) drawPath(junta, l.c(PAPIRO_HONDO, p).copy(alpha = 0.16f))
            }
            if (tiras) porTiras(l, caja.center, pintar) else pintar(caja.center)
        }
        // El canto de delante, más claro; el de atrás, con su sombrita en el tablero.
        val a = s.mesa(x0, s.tN); val b = s.mesa(x1, s.tN)
        drawLine(l.sombra(0.3f), Offset(a.x, a.y + 0.9f * U), Offset(b.x, b.y + 0.9f * U), 1.1f * U)
        drawLine(l.claro(PAPIRO_LUZ, a), a, b, 0.6f * U)
        val c = s.mesa(x0, s.tF); val d = s.mesa(x1, s.tF)
        drawLine(l.filo(0.4f, d), c, d, 0.7f * U)
    }

    /**
     * La hoja tendida en el tablero, de [desde] (dp desde el medio; el resto queda bajo el rollo en blanco) hasta debajo del rollo
     * escrito, con las últimas columnas escritas: la de más a la izquierda, a medias (es la que se está escribiendo), y el cálamo
     * suelto junto a ella.
     */
    fun DrawScope.hoja(s: SitioLibretaEgipto, l: LuzLibretaEgipto, desde: Float) {
        val U = s.U
        trozoHoja(s, l, desde, s.xR + 6f, tiras = true)
        // Las columnas: renglones de rasgos de cálamo (ligaduras con su remate y rasgos tendidos, sin forma de signo), a tinta negra
        // que se va gastando y se vuelve a mojar cada pocos renglones; la rúbrica roja, al empezar una columna de cada tres.
        val tintas = Array(3) { Path() }; val rojo = Path()
        for (i in 0 until s.columnas) {
            val der = s.xR - 6f - i * PASO
            val ancho = PASO - 4f
            var t = s.tF - 0.05f - 0.02f * azar(4000, i)
            val fin = if (i == s.columnas - 1) s.tF - 0.14f - 0.4f * azar(4009, s.columnas) else s.tN + 0.05f
            var j = 0
            while (t > fin) {
                val sem = i * 61 + j * 7
                val p = if (i % 3 == 1 && j < 2) rojo else tintas[minOf(2, (j + i) % 5 / 2)]
                var x = der - ancho + ancho * 0.12f * azar(4001, sem)
                val n = 1 + (azar(4002, sem) * 2.7f).toInt()
                for (q in 0 until n) {
                    if (x > der - 1.4f) break
                    val tipo = azar(4003, sem + q)
                    if (tipo < 0.6f) {
                        val largo = (3f + 6f * azar(4004, sem + q)).coerceAtMost(der - x)
                        val a = s.mesa(x, t); val b = s.mesa(x + largo, t + 0.005f)
                        p.moveTo(a.x, a.y); p.quadraticTo((a.x + b.x) / 2f, a.y + (azar(4005, sem + q) - 0.3f) * 1.4f * U, b.x, b.y)
                        p.lineTo(b.x - 0.5f * U, b.y + 1.2f * U)
                        x += largo + 1.4f + 1.6f * azar(4006, sem + q)
                    } else {
                        val largo = 1.4f + 1.2f * azar(4007, sem + q)
                        val a = s.mesa(x + largo, t + 0.016f); val b = s.mesa(x, t - 0.004f)
                        p.moveTo(a.x, a.y); p.lineTo(b.x, b.y)
                        x += largo + 1.2f + 1.4f * azar(4008, sem + q)
                    }
                }
                t -= 0.05f + 0.026f * azar(4010, sem)
                j++
            }
        }
        val m = s.mesa(s.xR - 40f, 0.6f)
        for (k in 0 until 3) drawPath(tintas[k], l.c(TINTA, m).copy(alpha = 0.92f - 0.16f * k), style = Stroke(0.72f * U, cap = StrokeCap.Round))
        drawPath(rojo, l.c(TINTA_ROJA, m).copy(alpha = 0.9f), style = Stroke(0.72f * U, cap = StrokeCap.Round))
        // El cálamo suelto, a la izquierda de la columna que se está escribiendo, con la punta mojada.
        val xc = s.xR - 10f - s.columnas * PASO
        val a = s.mesa(xc - 12f, s.tN + 0.08f, 0.8f); val b = s.mesa(xc + 4f, s.tN + 0.5f, 0.8f)
        val dx = if (l.oscuro) -1.4f * U else 1.6f * U
        drawLine(l.sombra(0.35f), Offset(a.x + dx, a.y + 1.2f * U), Offset(b.x + dx, b.y + 1.2f * U), 1.4f * U, StrokeCap.Round)
        drawLine(l.c(JUNCO, a, 0.9f), a, b, 1.5f * U, StrokeCap.Round)
        drawLine(l.filo(0.5f, b), Offset(a.x, a.y - 0.4f * U), Offset(b.x, b.y - 0.4f * U), 0.5f * U)
        drawLine(l.c(TINTA, a), a, Offset(a.x + (b.x - a.x) * 0.08f, a.y + (b.y - a.y) * 0.08f), 1.6f * U, StrokeCap.Round)
    }

    // ---------------------------------------------------------------- los rollos

    /**
     * Un rollo tendido a lo hondo del tablero, de [x0] (dp desde el medio, su borde izquierdo) y [d] dp de grueso: su sombra, el
     * cuerpo redondo con su luz (de día, la puerta por la izquierda; de noche, la lámpara por la derecha y la luna por la
     * izquierda), las fibras y el canto de delante con su espiral de [vueltas].
     */
    fun DrawScope.rollo(s: SitioLibretaEgipto, l: LuzLibretaEgipto, x0: Float, d: Float, vueltas: Int, sombraIzq: Boolean) {
        val U = s.U
        val r = d / 2f
        val fN = 1f - 0.1f * s.tN; val fF = 1f - 0.1f * s.tF
        val cf = s.mesa(x0 + r, s.tN, r); val cb = s.mesa(x0 + r, s.tF, r)
        val rxN = r * fN * s.angosto * U; val ryN = r * 0.85f * fN * U
        val rxF = r * fF * s.angosto * U; val ryF = r * 0.85f * fF * U
        val cuerpo = Path().apply {
            moveTo(cf.x - rxN, cf.y); lineTo(cb.x - rxF, cb.y)
            arcTo(Rect(cb.x - rxF, cb.y - ryF, cb.x + rxF, cb.y + ryF), 180f, 180f, false)
            lineTo(cf.x + rxN, cf.y)
            arcTo(Rect(cf.x - rxN, cf.y - ryN, cf.x + rxN, cf.y + ryN), 0f, 180f, false)
            close()
        }
        // La sombra en la hoja o en el tablero: de día a la derecha; de noche, hacia delante y lejos de la lámpara.
        val pie = Path().apply {
            val a = s.mesa(x0 + 0.1f * d, s.tN - 0.02f); val b = s.mesa(x0 + 0.1f * d, s.tF)
            val c = s.mesa(x0 + 0.9f * d, s.tF); val e = s.mesa(x0 + 0.9f * d, s.tN - 0.02f)
            moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(e.x, e.y); close()
        }
        val pm = s.mesa(x0 + r, (s.tN + s.tF) / 2f, r)
        if (l.oscuro && sombraIzq) {
            // De noche, la del rollo escrito cae a la izquierda, lejos de la llama: blanda (se abre y se aclara al alejarse) y con
            // color (la hoja sin la lámpara, no negro).
            // Una cuña: corta atrás (junto a la lámpara) y larga delante.
            val sombra = l.c(PAPIRO_HONDO, pm, 0.5f, 0f)
            for (k in 6 downTo 1) {
                val e = 0.09f * k * d
                val cuna = Path().apply {
                    val a = s.mesa(x0 + 0.1f * d - e, s.tN - 0.03f); val b = s.mesa(x0 + 0.1f * d - 0.25f * e, s.tF)
                    val c = s.mesa(x0 + 0.9f * d, s.tF); val f = s.mesa(x0 + 0.9f * d, s.tN - 0.03f)
                    moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(f.x, f.y); close()
                }
                drawPath(cuna, sombra.copy(alpha = 0.12f))
            }
            drawPath(pie, sombra.copy(alpha = 0.35f))
        } else {
            val (dx, dy, a) = if (l.oscuro) Triple(0.5f * d * U, 2.4f * U, 0.6f) else Triple(0.45f * d * U, 1f * U, 0.42f)
            for (k in 1..3) translate(dx * k / 3f, dy * k / 3f) { drawPath(pie, l.sombra(a / 3f)) }
            drawPath(pie, l.sombra(0.4f))
        }
        // El cuerpo: el color de cada franja según a qué mira. De día, la puerta arriba a la izquierda; de noche, un cilindro entre
        // dos luces: el flanco derecho, cálido de la llama; el izquierdo, frío de luna; y entre los dos, su sombra propia.
        val n = if (l.oscuro) 9 else 7
        val paradas = Array(n) { i ->
            val ang = (i / (n - 1f) * PI).toFloat()
            val nx = -cos(ang); val nz = sin(ang)
            val x = pm.x + nx * r * U
            val col = if (l.oscuro) {
                val vela = (0.9f * nx + 0.6f * nz + 0.1f).coerceIn(0f, 1f)
                l.noche(PAPIRO, s.k(Offset(x, pm.y)) * vela, LUNA_ROLLO * (-1.2f * nx - 0.35f).coerceIn(0f, 1f), 0.6f)
            } else {
                val sol = (-0.6f * nx + 0.8f * nz).coerceIn(0f, 1f)
                l.c(PAPIRO, Offset(x, pm.y), 0.15f + 0.85f * sol, 0.15f + 0.85f * (0.7f * nx + 0.7f * nz).coerceIn(0f, 1f))
            }
            ((1f - cos(ang)) / 2f) to col
        }
        drawPath(cuerpo, Brush.horizontalGradient(*paradas, startX = cf.x - rxN, endX = cf.x + rxN))
        clipPath(cuerpo) {
            val fib = Path()
            for (k in 0 until 6) {
                val fx = -0.85f + 1.7f * k / 5f + (azar(77, k) - 0.5f) * 0.12f
                val ey = sqrt((1f - fx * fx).coerceAtLeast(0f))
                fib.moveTo(cf.x + rxN * fx, cf.y - ryN * ey); fib.lineTo(cb.x + rxF * fx, cb.y - ryF * ey)
            }
            drawPath(fib, l.c(PAPIRO_HONDO, pm).copy(alpha = 0.28f), style = Stroke(0.5f * U))
        }
        // El filo de luz: de día, arriba a la izquierda (la puerta); de noche, en el flanco de la llama.
        val (fx, fy) = if (l.oscuro) 0.74f to 0.67f else -0.6f to 0.8f
        drawLine(l.filo(0.45f, cb), Offset(cf.x + rxN * fx, cf.y - ryN * fy), Offset(cb.x + rxF * fx, cb.y - ryF * fy), 0.8f * U)
        drawLine(l.frio(0.55f, cb), Offset(cf.x - rxN * 0.92f, cf.y - ryN * 0.38f), Offset(cb.x - rxF * 0.92f, cb.y - ryF * 0.38f), 0.9f * U)
        // El canto de delante: la espiral de las vueltas del papiro y el hueco del medio.
        val canto = Rect(cf.x - rxN, cf.y - ryN, cf.x + rxN, cf.y + ryN)
        drawOval(l.c(mezcla(PAPIRO, PAPIRO_HONDO, 0.45f), cf, 0.6f, 0.25f), canto.topLeft, canto.size)
        val espiral = Path()
        val pasos = vueltas * 28
        for (q in 0..pasos) {
            val a = q / pasos.toFloat()
            val ang = a * vueltas * 2f * PI.toFloat()
            val ro = 0.96f - 0.8f * a
            val x = cf.x + rxN * ro * cos(ang); val y = cf.y + ryN * ro * sin(ang)
            if (q == 0) espiral.moveTo(x, y) else espiral.lineTo(x, y)
        }
        drawPath(espiral, l.c(mezcla(PAPIRO_HONDO, ACACIA_HONDA, 0.5f), cf, 0.6f, 0.25f).copy(alpha = 0.75f), style = Stroke(0.55f * U))
        drawOval(l.c(mezcla(ACACIA_HONDA, NEGRO, 0.4f), cf, 0.4f), Offset(cf.x - rxN * 0.15f, cf.y - ryN * 0.15f), Size(rxN * 0.3f, ryN * 0.3f))
        drawArc(l.filo(0.6f, cf), if (l.oscuro) 275f else 160f, 110f, false, canto.topLeft, canto.size, style = Stroke(0.9f * U))
        drawArc(l.frio(0.6f, cf), 150f, 90f, false, canto.topLeft, canto.size, style = Stroke(0.9f * U))
        drawOval(l.c(PAPIRO_HONDO, cf, 0.4f).copy(alpha = 0.7f), canto.topLeft, canto.size, style = Stroke(0.5f * U))
    }

    /** El rollo de lo escrito, a la derecha de la hoja: engorda con las columnas; lleva atado el cordel de la tablilla. */
    fun DrawScope.rolloEscrito(s: SitioLibretaEgipto, l: LuzLibretaEgipto) {
        val U = s.U
        rollo(s, l, s.xR, s.dR, (3f + 9f * s.lleno).toInt(), sombraIzq = true)
        // El cordel de lino: una vuelta al rollo cerca de delante y baja por el canto de la mesa hasta la tablilla.
        val r = s.dR / 2f
        val t = s.tN + 0.07f
        val c = s.mesa(s.xR + r, t, r)
        val f = 1f - 0.1f * t
        val lino = l.c(LINO, c, 0.8f, 0.6f)
        val rx = r * f * s.angosto * U
        drawArc(lino, 180f, 180f, false, Offset(c.x - rx, c.y - r * 0.85f * f * U), Size(2f * rx, 2f * r * 0.85f * f * U), style = Stroke(1.2f * U))
        val a = s.mesa(s.xR + 1f, t, 1f)
        val canto = s.mesa(s.xR + 9f, 0f)
        val nudo = Offset(s.tablilla.center.x, s.tablilla.top + 4.4f * U)
        val cordel = Path().apply {
            moveTo(a.x, a.y); quadraticTo(a.x + 2f * U, (a.y + canto.y) / 2f, canto.x, canto.y)
            quadraticTo(canto.x + 2f * U, canto.y + 4f * U, nudo.x, nudo.y)
        }
        drawPath(cordel, l.sombra(0.3f), style = Stroke(1.2f * U))
        drawPath(cordel, lino, style = Stroke(1.1f * U))
    }

    /**
     * El rollo en blanco, a la izquierda (se pinta en cada dibujo, encima de la imagen): adelgaza con las columnas y, al abrirse
     * la libreta ([ab] de 0 a 1), rueda a la izquierda hasta el borde de la mesa y tiende más hoja.
     */
    fun DrawScope.rolloBlanco(s: SitioLibretaEgipto, l: LuzLibretaEgipto, ab: Float) {
        val U = s.U
        val corre = 13f * ab
        val x0 = s.xL - s.dL - corre
        if (ab > 0.01f) trozoHoja(s, l, x0 + s.dL / 2f, s.xL - s.dL / 2f + 0.5f)
        rollo(s, l, x0, s.dL, 7, sombraIzq = false)
        val a = s.mesa(x0 - 2f, s.tF, s.dL + 2f); val b = s.mesa(x0 + s.dL + 2f, s.tN - 0.04f, -1f)
        granoMueble(Rect(a.x, a.y, b.x, b.y), l.oscuro, 0.7f)
    }

    // ---------------------------------------------------------------- la paleta y el jarrito

    /** La paleta del escriba, tendida delante de la hoja: sus dos pastillas (negra y roja), la ranura con dos cálamos; y el jarrito. */
    fun DrawScope.paleta(s: SitioLibretaEgipto, l: LuzLibretaEgipto) {
        val U = s.U
        val x0 = -98f; val x1 = 6f; val t0 = 0.03f; val t1 = 0.115f; val z = 2.4f
        val arriba = s.trozo(x0, x1, t0, t1, z)
        val a = s.mesa(x0, t0); val b = s.mesa(x1, t0); val c = s.mesa(x1, t0, z); val d = s.mesa(x0, t0, z)
        val frente = Path().apply { moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close() }
        val todo = Path().apply { addPath(arriba); addPath(frente) }
        val m = s.mesa((x0 + x1) / 2f, (t0 + t1) / 2f, z)
        if (l.oscuro) sombraBlanda(todo, -2.4f * U, 2f * U, l.sombra(0.45f)) else sombraBlanda(todo, 3.4f * U, 0.8f * U, l.sombra(0.32f))
        drawPath(frente, l.c(ACACIA, m, 0.55f, 0.2f))
        drawPath(arriba, Brush.horizontalGradient(listOf(l.c(ACACIA_LUZ, a, 1f), l.c(ACACIA_LUZ, b, 1f)), a.x, b.x))
        drawLine(l.filo(0.5f, m), d, c, 0.7f * U)
        drawLine(l.frio(0.5f, d), d, Offset((d.x + c.x) / 2f, (d.y + c.y) / 2f), 0.7f * U)
        // Las pastillas de tinta, en sus pocillos.
        for ((i, col) in listOf(NEGRO, ROJO).withIndex()) {
            val p = s.mesa(x0 + 8f + i * 10.5f, (t0 + t1) / 2f, z)
            val pocillo = Rect(p.x - 3.8f * U, p.y - 2.3f * U, p.x + 3.8f * U, p.y + 2.3f * U)
            drawOval(l.c(ACACIA_HONDA, p, 0.4f), pocillo.topLeft, pocillo.size)
            drawOval(l.c(col, p, 0.9f), Offset(pocillo.left + 0.8f * U, pocillo.top + 0.6f * U), Size(pocillo.width - 1.6f * U, pocillo.height - 1.2f * U))
            drawArc(l.filo(0.4f, p), 200f, 100f, false, Offset(pocillo.left + 1.4f * U, pocillo.top + 1f * U), Size(pocillo.width - 2.8f * U, pocillo.height - 2f * U), style = Stroke(0.6f * U))
        }
        // La ranura con sus dos cálamos.
        val r0 = s.mesa(x0 + 30f, (t0 + t1) / 2f, z); val r1 = s.mesa(x1 - 5f, (t0 + t1) / 2f, z)
        drawLine(l.c(ACACIA_HONDA, r0, 0.3f), r0, r1, 2.4f * U)
        drawLine(l.c(JUNCO, r0, 0.9f), Offset(r0.x + 2f * U, r0.y - 0.5f * U), Offset(r1.x + 9f * U, r1.y - 1.6f * U), 1.2f * U, StrokeCap.Round)
        drawLine(l.c(mezcla(JUNCO, ACACIA, 0.4f), r0, 0.8f), Offset(r0.x + 6f * U, r0.y + 0.5f * U), Offset(r1.x + 4f * U, r1.y + 1f * U), 1.1f * U, StrokeCap.Round)
        drawCircle(l.c(TINTA_ROJA, r1), 0.8f * U, Offset(r1.x + 9f * U, r1.y - 1.6f * U))
        // El jarrito del agua, a la derecha de delante.
        val j = s.mesa(126f, 0.1f)
        val jarro = Path().apply {
            moveTo(j.x - 4f * U, j.y)
            cubicTo(j.x - 9f * U, j.y - 3f * U, j.x - 8.5f * U, j.y - 10f * U, j.x - 3.4f * U, j.y - 11.5f * U)
            lineTo(j.x - 3.6f * U, j.y - 14f * U); lineTo(j.x + 3.6f * U, j.y - 14f * U); lineTo(j.x + 3.4f * U, j.y - 11.5f * U)
            cubicTo(j.x + 8.5f * U, j.y - 10f * U, j.x + 9f * U, j.y - 3f * U, j.x + 4f * U, j.y)
            close()
        }
        val pj = Offset(j.x, j.y - 7f * U)
        if (l.oscuro) sombraBlanda(jarro, -3f * U, 1.5f * U, l.sombra(0.45f)) else sombraBlanda(jarro, 5f * U, 0.6f * U, l.sombra(0.3f))
        drawPath(jarro, Brush.horizontalGradient(listOf(l.c(BARRO, pj, 0.8f, 0.4f), l.c(BARRO, pj, 1f, 0.6f), l.c(BARRO, pj, 0.4f, 1f), l.c(BARRO, pj, 0.25f, 1f)), j.x - 9f * U, j.x + 9f * U))
        drawRect(l.c(AZUL, pj, 0.8f), Offset(j.x - 7.4f * U, j.y - 9f * U), Size(14.8f * U, 1.3f * U))
        drawOval(l.c(mezcla(BARRO, NEGRO, 0.5f), pj, 0.5f), Offset(j.x - 3.4f * U, j.y - 15f * U), Size(6.8f * U, 2f * U))
        drawLine(l.filo(0.5f, pj), Offset(j.x - 6f * U, j.y - 9.5f * U), Offset(j.x - 6.6f * U, j.y - 4f * U), 0.9f * U, StrokeCap.Round)
        drawLine(l.filo(0.6f, pj), Offset(j.x + 5.8f * U, j.y - 9f * U), Offset(j.x + 6.4f * U, j.y - 4f * U), 0.9f * U, StrokeCap.Round)
    }

    // ---------------------------------------------------------------- la tablilla

    /**
     * La tablilla de escriba, de madera estucada de yeso, colgada del cordel por el canto de la mesa: el nombre a tinta negra,
     * la raya roja y la cuenta, partida en dos renglones, en rojo.
     */
    fun DrawScope.tablilla(e: EstadoLibreta, s: SitioLibretaEgipto, l: LuzLibretaEgipto, medidor: TextMeasurer) {
        val U = s.U
        val t = s.tablilla
        val p = t.center
        val forma = Path().apply { addRoundRect(RoundRect(t, CornerRadius(2.4f * U))) }
        rotate(-1.6f, Offset(t.center.x, t.top)) {
            sombraBlanda(forma, (if (l.oscuro) 2f else 3.4f) * U, 3f * U, l.sombra(0.4f))
            drawRoundRect(l.c(ACACIA_HONDA, p, 0.4f, 0.4f), Offset(t.left + 1.4f * U, t.top + 1.4f * U), t.size, CornerRadius(2.4f * U))
            // De noche, lo más claro después de la llama, con algo de su calor.
            val yeso = if (l.oscuro) mezcla(mezcla(YESO, LuzLibretaEgipto.NOCHE, 0.04f), PaletaLibretaEgipto.LLAMA, 0.05f + 0.08f * s.k(p)) else l.c(YESO, p, 0.95f)
            val yesoHondo = if (l.oscuro) mezcla(yeso, LuzLibretaEgipto.NOCHE, 0.14f) else l.c(YESO, Offset(t.right, t.bottom), 0.7f)
            drawPath(forma, Brush.linearGradient(listOf(yeso, yesoHondo), t.topLeft, t.bottomRight))
            // El yeso gastado en las esquinas: asoma la madera.
            drawOval(l.c(ACACIA, p, 0.7f).copy(alpha = 0.28f), Offset(t.right - 9f * U, t.bottom - 3.4f * U), Size(7f * U, 2.6f * U))
            drawOval(l.c(ACACIA, p, 0.7f).copy(alpha = 0.22f), Offset(t.left + 1.6f * U, t.top + 2.4f * U), Size(4f * U, 2f * U))
            drawRoundRect(l.c(ACACIA_HONDA, p).copy(alpha = 0.5f), t.topLeft, t.size, CornerRadius(2.4f * U), style = Stroke(0.6f * U))
            drawLine(l.filo(0.6f, p), Offset(t.left + 2f * U, t.top + 0.6f * U), Offset(t.right - 2f * U, t.top + 0.6f * U), 0.8f * U)
            // El agujero del cordel, con su nudo.
            val nudo = Offset(t.center.x, t.top + 4.4f * U)
            drawCircle(l.c(NEGRO, p), 1.5f * U, nudo)
            drawCircle(l.c(LINO, p, 0.8f, 0.8f), 1.2f * U, Offset(nudo.x, nudo.y - 1.4f * U))
            // El nombre, la raya roja y la cuenta.
            val tinta = legibleEgipto(yeso, TINTA)
            val roja = legibleEgipto(yesoHondo, if (l.oscuro) mezcla(TINTA_ROJA, NEGRO, 0.2f) else TINTA_ROJA)
            textoEn(medidor, e.nombre, Rect(t.left + 7f * U, t.top + 7f * U, t.right - 7f * U, t.top + 22f * U), MuebleEstanteEgipto.LETRA, tinta, 14f, peso = FontWeight.Bold, minimo = 8f)
            drawLine(roja, Offset(t.left + 16f * U, t.top + 23.4f * U), Offset(t.right - 16f * U, t.top + 23.4f * U), 0.9f * U, StrokeCap.Round)
            val partes = e.cuenta.split(" · ", limit = 2)
            if (partes.size == 2) {
                textoEn(medidor, partes[0], Rect(t.left + 6f * U, t.top + 25.4f * U, t.right - 6f * U, t.top + 35.6f * U), MuebleEstanteEgipto.LETRA, roja, 10.5f, peso = FontWeight.SemiBold, minimo = 7f)
                textoEn(medidor, partes[1], Rect(t.left + 6f * U, t.top + 35.4f * U, t.right - 6f * U, t.bottom - 2f * U), MuebleEstanteEgipto.LETRA, roja, 10.5f, minimo = 7f)
            } else {
                textoEn(medidor, e.cuenta, Rect(t.left + 6f * U, t.top + 26f * U, t.right - 6f * U, t.bottom - 3f * U), MuebleEstanteEgipto.LETRA, roja, 10.5f, minimo = 7f)
            }
        }
    }

    /** La tinta sobre [fondo] con al menos 4.5:1 de contraste: si no llega, se oscurece (o se aclara, en un fondo oscuro). */
    fun legibleEgipto(fondo: Color, tinta: Color): Color {
        val lf = fondo.luminance()
        val hacia = if (lf > 0.18f) Color(0xFF0C0804) else Color(0xFFFFF4DC)
        var c = tinta
        for (i in 0 until 10) {
            val lc = c.luminance()
            val r = (maxOf(lf, lc) + 0.05f) / (minOf(lf, lc) + 0.05f)
            if (r >= 4.6f) return c
            c = mezcla(c, hacia, 0.2f)
        }
        return c
    }

    /** El ancho de una columna con su calle, en dp del tablero. */
    const val PASO = 14.5f
    /** Cuánta luna le da de noche al flanco izquierdo de un rollo. */
    private const val LUNA_ROLLO = 0.9f
}
