package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import io.github.ruddy2003.vestigium.ui.biblioteca.TintaLibretaSeda as T
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.LUZ_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas
import kotlin.math.cos
import kotlin.math.sin

/** Un polígono cerrado con los puntos (x, y) dados en orden. */
internal fun poliLibretaSeda(vararg xy: Float) = Path().apply {
    moveTo(xy[0], xy[1])
    var i = 2
    while (i + 1 < xy.size) { lineTo(xy[i], xy[i + 1]); i += 2 }
    close()
}

/**
 * El rincón de la libreta de la Ruta de la Seda: el muro de adobe enlucido con barro (con su paja, sus grietas y un desconchón
 * con el ladrillo cocido), la viga de álamo que cruza arriba, el friso de almagre con medallones de perlas del Ideario, el
 * nicho de arco apuntado con su marco de ladrillo y la lámpara de barro, la mancha de la reja, el suelo de tierra y el arcón
 * de álamo del mercader con sus herrajes de bronce, la aldaba y la bula; delante, el cojín.
 */
internal object RinconLibretaSeda {

    fun DrawScope.fondo(s: SitioLibretaSeda, l: LuzLibretaSeda) {
        muro(s, l)
        friso(s, l)
        viga(s, l)
        madejas(s, l)
        nicho(s, l)
        suelo(s, l)
        arcon(s, l)
        fieltro(s, l)
        legajo(s, l)
    }

    fun DrawScope.delante(s: SitioLibretaSeda, l: LuzLibretaSeda) {
        cojin(s, l)
    }

    // ---------------------------------------------------------------- el muro

    private fun DrawScope.muro(s: SitioLibretaSeda, l: LuzLibretaSeda) {
        val U = s.U; val w = s.w
        val pared = Rect(0f, 0f, w, s.suelo)
        // El enlucido: a lo ancho según la luz, y de noche el charco de la lámpara en torno al nicho.
        drawRect(l.aLoAncho(0f, w, 110f * U, col = T.ADOBE), pared.topLeft, pared.size)
        if (l.oscuro) {
            val c = s.llama
            val n = 9
            val r = 150f * U
            drawRect(Brush.radialGradient(List(n) { i ->
                val f = i / (n - 1f)
                val q = Offset(c.x - r * f * 0.7f, c.y + r * f * 0.7f)
                l.t(T.ADOBE, q).copy(alpha = 0.9f * (1f - f * f))
            }, center = c, radius = r), pared.topLeft, pared.size)
        } else {
            // La luz de fondo de arriba a la izquierda y la penumbra de abajo a la derecha.
            drawRect(Brush.radialGradient(listOf(LUZ_MUEBLE.copy(alpha = 0.3f), LUZ_MUEBLE.copy(alpha = 0f)), center = Offset(0f, 20f * U), radius = w * 0.7f), pared.topLeft, pared.size)
        }
        with(l) { rejaEn(Path().apply { addRect(pared) }, 0f, T.ADOBE, Offset(40f * U, 110f * U), 1f) }
        // Pinceladas del barro, unas hondas y otras claras, y la paja.
        pinceladas(pared, l.t(T.ADOBE_OSC, Offset(w * 0.5f, 120f * U)), 6101, 40, U, 0.1f)
        pinceladas(pared, l.t(mezcla(T.ADOBE, LUZ_MUEBLE, 0.45f), Offset(w * 0.3f, 80f * U)), 6102, 18, U, if (l.oscuro) 0.05f else 0.1f)
        for (k in 0 until 70) {
            val p = Offset(w * azar(6103, k), s.suelo * azar(6104, k))
            val a = azar(6105, k) * 3.14f
            val largo = (2.2f + 3.4f * azar(6106, k)) * U
            val q = Offset(p.x + largo * cos(a), p.y + largo * sin(a))
            if (k % 3 == 0) drawLine(l.sombra(0.26f), p, q, 0.7f * U, StrokeCap.Round)
            else drawLine(l.t(T.PAJA, p).copy(alpha = 0.7f), p, q, 0.6f * U, StrokeCap.Round)
        }
        // Grietas del enlucido.
        grieta(Offset(w * 0.06f, 40f * U), 0, s, l)
        grieta(Offset(w - 86f * U, 141f * U), 1, s, l)
        // La mancha de la reja en el muro: de día el sol, de noche la luna.
        // Un desconchón donde asoma el ladrillo cocido (a la derecha, entre el libro y el nicho).
        desconchon(Rect(w - 122f * U, 124f * U, w - 86f * U, 143f * U), 6120, s, l)
        // El muro se oscurece al bajar hacia el suelo (el arcón le quita luz).
        drawRect(Brush.verticalGradient(listOf(l.sombra(0f), l.sombra(if (l.oscuro) 0.2f else 0.12f)), s.tapaAtras - 30f * U, s.suelo),
            Offset(0f, s.tapaAtras - 30f * U), Size(w, s.suelo - s.tapaAtras + 30f * U))
    }

    private fun DrawScope.grieta(p0: Offset, i: Int, s: SitioLibretaSeda, l: LuzLibretaSeda) {
        val U = s.U
        val g = Path().apply {
            moveTo(p0.x, p0.y)
            var q = p0
            for (j in 0 until 7) {
                q += Offset((1f + 2.2f * azar(6110 + i, j)) * U * (if (j % 3 == 1) -1f else 0.7f), (1.8f + 2.4f * azar(6114 + i, j)) * U)
                lineTo(q.x, q.y)
            }
        }
        drawPath(g, l.sombra(0.24f), style = Stroke(0.55f * U))
        translate(0.6f * U, 0.6f * U) { drawPath(g, if (l.oscuro) l.filo(0.2f, p0) else LUZ_MUEBLE.copy(alpha = 0.3f), style = Stroke(0.4f * U)) }
    }

    /** Un desconchón del enlucido: el ladrillo cocido con sus juntas, y el canto del barro alrededor. */
    private fun DrawScope.desconchon(r: Rect, semilla: Int, s: SitioLibretaSeda, l: LuzLibretaSeda) {
        val U = s.U
        val q = List(16) { k ->
            val a = 6.283f * k / 16
            val rr = 0.5f * (0.6f + 0.55f * azar(semilla, k))
            Offset(r.center.x + r.width * rr * cos(a), r.center.y + r.height * rr * sin(a))
        }
        val hueco = Path().apply { moveTo(q[0].x, q[0].y); q.drop(1).forEach { lineTo(it.x, it.y) }; close() }
        translate(0.8f * U, 0.9f * U) { drawPath(hueco, if (l.oscuro) l.filo(0.4f, r.center) else LUZ_MUEBLE.copy(alpha = 0.35f)) }
        drawPath(hueco, l.t(mezcla(T.ADOBE_OSC, T.ADOBE, 0.4f), r.center))
        clipPath(hueco) {
            val la = 5f * U; val ll = 15f * U
            var y = r.top - 1f * U; var f = 0
            while (y < r.bottom) {
                var x = r.left - (if (f % 2 == 0) 0f else ll / 2)
                var k = 0
                while (x < r.right) {
                    drawRect(l.t(mezcla(T.LADRILLO, T.CARMESI, 0.15f * azar(semilla + f, k)), Offset(x, y)), Offset(x + 0.8f * U, y + 0.8f * U), Size(ll - 1.6f * U, la - 1.6f * U))
                    drawRect(l.filo(0.2f, r.center), Offset(x + 0.8f * U, y + 0.8f * U), Size(ll - 1.6f * U, 0.6f * U))
                    x += ll; k++
                }
                y += la; f++
            }
            translate(1.4f * U, 1.6f * U) { drawPath(hueco, l.sombra(0.32f), style = Stroke(2.4f * U)) }
        }
        drawPath(hueco, l.sombra(0.35f), style = Stroke(0.8f * U))
    }

    // ---------------------------------------------------------------- el friso y la viga

    /** El friso de almagre del Ideario: dos filetes, medallones de perlas con su roseta, gastado y con saltos. */
    private fun DrawScope.friso(s: SitioLibretaSeda, l: LuzLibretaSeda) {
        val U = s.U; val w = s.w
        val y0 = s.friso0; val y1 = s.friso1; val hf = y1 - y0; val cy = (y0 + y1) / 2
        drawRect(l.aLoAncho(0f, w, cy, col = T.ALMAGRE), Offset(0f, y0), Size(w, hf))
        val filete = l.aLoAncho(0f, w, cy, col = mezcla(T.PAPEL, T.ADOBE, 0.25f))
        drawRect(filete, Offset(0f, y0 + 2f * U), Size(w, 0.8f * U), alpha = 0.7f)
        drawRect(filete, Offset(0f, y1 - 2.8f * U), Size(w, 0.8f * U), alpha = 0.7f)
        drawRect(l.sombra(0.3f), Offset(0f, y1), Size(w, 1.2f * U))
        val paso = 58f * U
        var x = 30f * U; var j = 0
        while (x < w + paso) {
            val c = Offset(x, cy)
            val r = hf * 0.36f
            drawCircle(l.t(mezcla(T.ALMAGRE, T.HOLLIN, 0.25f), c), r * 1.08f, c)
            drawCircle(l.t(T.PAPEL, c), r, c, style = Stroke(1.3f * U, pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.01f, 2.35f * U)), cap = StrokeCap.Round))
            for (q in 0 until 6) {
                val a = q * 1.0472f + 0.26f
                drawCircle(l.t(if (j % 2 == 0) T.TURQUESA else T.AZAFRAN, c), r * 0.17f, Offset(c.x + r * 0.45f * cos(a), c.y + r * 0.45f * sin(a)))
            }
            drawCircle(l.t(T.PAPEL, c), r * 0.15f, c)
            // Entre medallón y medallón, una hoja de palmeta.
            val pc = Offset(x + paso / 2, cy)
            drawPath(poliLibretaSeda(pc.x, pc.y - hf * 0.26f, pc.x + hf * 0.13f, pc.y, pc.x, pc.y + hf * 0.26f, pc.x - hf * 0.13f, pc.y), l.t(mezcla(T.PAPEL, T.AZAFRAN, 0.3f), pc).copy(alpha = 0.65f))
            x += paso; j++
        }
        // Lo gastado: saltos donde asoma el barro.
        listOf(0.17f to 0.03f, 0.61f to 0.022f, 0.91f to 0.04f).forEachIndexed { i, (fx, fw) ->
            val r = Rect(w * fx, y0 + hf * (0.1f + 0.3f * i), w * (fx + fw), y0 + hf * (0.6f + 0.15f * i))
            val q = List(10) { k ->
                val a = 6.283f * k / 10
                val rr = 0.5f * (0.7f + 0.45f * azar(6130 + i, k))
                Offset(r.center.x + r.width * rr * cos(a), r.center.y + r.height * rr * sin(a))
            }
            val salto = Path().apply { moveTo(q[0].x, q[0].y); q.drop(1).forEach { lineTo(it.x, it.y) }; close() }
            drawPath(salto, l.t(mezcla(T.ADOBE, T.ALMAGRE, 0.12f), r.center))
            clipPath(salto) { translate(0.6f * U, 0.8f * U) { drawPath(salto, l.sombra(0.22f), style = Stroke(1f * U)) } }
        }
    }

    /** La viga de álamo que cruza arriba, desbastada a azuela, con su sombra en el friso. */
    private fun DrawScope.viga(s: SitioLibretaSeda, l: LuzLibretaSeda) {
        val U = s.U; val w = s.w; val v = s.viga
        drawRect(l.sombra(if (l.oscuro) 0.4f else 0.22f), Offset(0f, v), Size(w, 3.5f * U))
        drawRect(l.aLoAncho(0f, w, v / 2, col = T.ALAMO_OSC), Offset.Zero, Size(w, v))
        drawRect(l.aLoAncho(0f, w, v / 2, col = mezcla(T.ALAMO, T.ALAMO_OSC, 0.35f)), Offset(0f, v * 0.35f), Size(w, v * 0.45f))
        drawRect(l.filo(0.35f, Offset(w * 0.8f, v)), Offset(0f, v * 0.35f), Size(w, 0.8f * U))
        // Los golpes de la azuela y las grietas de la madera.
        var x = 6f * U; var j = 0
        while (x < w) {
            val lw = (10f + 14f * azar(6140, j)) * U
            drawLine(l.sombra(0.22f), Offset(x, v * (0.4f + 0.3f * azar(6141, j))), Offset(x + lw, v * (0.45f + 0.3f * azar(6142, j))), 0.7f * U)
            x += lw + (8f + 20f * azar(6143, j)) * U; j++
        }
        drawRect(l.sombra(0.4f), Offset(0f, v - 1.2f * U), Size(w, 1.2f * U))
    }

    // ---------------------------------------------------------------- las madejas de seda

    /**
     * Las madejas de seda teñida (azafrán, carmesí y añil) colgadas de una clavija de álamo bajo el friso, a la izquierda: lo
     * que compra y lo que vende. Cruzan el muro junto a la reja; la luz les da abajo y dejan su sombra a la derecha.
     */
    private fun DrawScope.madejas(s: SitioLibretaSeda, l: LuzLibretaSeda) {
        val U = s.U; val c = s.clavija
        val colores = listOf(T.ANIL, T.CARMESI, T.AZAFRAN)
        val formas = colores.indices.map { i ->
            val x = c.x + (i - 1) * 7.5f * U
            val arriba = c.y + 1.5f * U
            val largo = (60f + 7f * i - 4f * azar(6180, i)) * U
            val lado = (azar(6181, i) - 0.4f) * 4f * U
            Path().apply {
                moveTo(x - 2.4f * U, arriba)
                quadraticTo(x - 8.4f * U + lado * 0.3f, arriba + largo * 0.4f, x - 2.6f * U + lado, arriba + largo * 0.8f)
                cubicTo(x - 6.4f * U + lado, arriba + largo * 0.88f, x - 3.6f * U + lado, arriba + largo, x + lado, arriba + largo)
                cubicTo(x + 3.6f * U + lado, arriba + largo, x + 6.4f * U + lado, arriba + largo * 0.88f, x + 2.6f * U + lado, arriba + largo * 0.8f)
                quadraticTo(x + 8.4f * U + lado * 0.3f, arriba + largo * 0.4f, x + 2.4f * U, arriba)
                close()
            }
        }
        formas.forEach { f -> translate(5f * U, 3.5f * U) { drawPath(f, l.sombra(if (l.oscuro) 0.25f else 0.16f)) } }
        formas.forEachIndexed { i, f ->
            val x = c.x + (i - 1) * 7.5f * U
            val p = Offset(x, c.y + 30f * U)
            drawPath(f, l.aLoAncho(x - 7f * U, x + 7f * U, p.y, 0.15f, colores[i]))
            clipPath(f) {
                with(l) { rejaEn(f, 5f, colores[i], p, 0.9f) }
                // Las hebras, la sombra del lado de la derecha y el sol (o la luna) de la reja abajo.
                for (k in 0 until 6) {
                    val dx = (-5f + 2f * k) * U
                    drawLine(l.sombra(0.14f), Offset(x + dx * 0.3f, c.y), Offset(x + dx, c.y + 48f * U), 0.5f * U)
                }
                drawLine(if (l.oscuro) l.helado(0.5f, p) else LUZ_MUEBLE.copy(alpha = 0.35f), Offset(x - 1.4f * U, c.y + 4f * U), Offset(x - 4.6f * U, c.y + 36f * U), 0.9f * U)
                drawRect(l.sombra(0.25f), Offset(x + 2.2f * U, c.y), Size(8f * U, 80f * U))
            }
            // El nudo que ata la madeja, donde se tuerce.
            val nudo = Offset(x + (azar(6181, i) - 0.4f) * 4f * U * 0.9f, c.y + 1.5f * U + (60f + 7f * i - 4f * azar(6180, i)) * U * 0.8f)
            drawLine(l.t(mezcla(colores[i], T.HOLLIN, 0.35f), nudo), nudo - Offset(2.4f * U, 0f), nudo + Offset(2.4f * U, 0f), 1.2f * U)
        }
        // La clavija: la cabeza redonda de la madera, con su luz arriba a la izquierda.
        drawCircle(l.sombra(0.35f), 3f * U, c + Offset(1.2f * U, 1.2f * U))
        drawCircle(l.t(T.ALAMO_OSC, c), 2.8f * U, c)
        drawCircle(l.t(T.ALAMO, c), 1.9f * U, c - Offset(0.4f * U, 0.4f * U))
        drawArc(if (l.oscuro) l.helado(0.6f, c) else LUZ_MUEBLE.copy(alpha = 0.6f), 190f, 80f, false, c - Offset(2.3f * U, 2.3f * U), Size(4.6f * U, 4.6f * U), style = Stroke(0.6f * U))
    }

    // ---------------------------------------------------------------- el legajo de pliegos

    /**
     * Los pliegos en blanco que esperan su turno: una tira plegada en zigzag, tumbada en la tapa del arcón y atada con un cordel,
     * a la derecha del sello (de cara se ven las capas; de lado, el zigzag de los dobleces).
     */
    private fun DrawScope.legajo(s: SitioLibretaSeda, l: LuzLibretaSeda) {
        val U = s.U
        val a = s.legajoAncho
        if (a < 22f * U) return
        val x0 = s.legajoIzq
        val yF = s.enTapa(7f)
        val alto = 7f * U
        val hx = 0.55f * 14f * U; val hy = 0.5f * 14f * U
        val p = Offset(x0 + a / 2, yF - alto)
        // La sombra en la tapa.
        drawPath(poliLibretaSeda(x0 + (if (l.oscuro) -9f else 2f) * U, yF + 0.6f * U, x0 + a + (if (l.oscuro) -4f else 7f) * U, yF + 0.6f * U,
            x0 + a + hx + (if (l.oscuro) -4f else 8f) * U, yF - hy, x0 + hx, yF - hy), l.sombra(0.32f))
        val frente = Rect(x0, yF - alto, x0 + a, yF)
        val arriba = poliLibretaSeda(x0, yF - alto, x0 + a, yF - alto, x0 + a + hx, yF - alto - hy, x0 + hx, yF - alto - hy)
        val lado = poliLibretaSeda(x0 + a, yF - alto, x0 + a + hx, yF - alto - hy, x0 + a + hx, yF - hy, x0 + a, yF)
        drawPath(lado, l.aLoAlto(yF - alto - hy, yF, x0 + a, 0.5f, T.PAPEL))
        drawRect(l.aLoAncho(frente.left, frente.right, frente.center.y, 0.2f, T.PAPEL), frente.topLeft, frente.size)
        drawPath(arriba, l.aLoAncho(x0, x0 + a + hx, p.y, col = mezcla(T.PAPEL, LUZ_MUEBLE, 0.25f)))
        // Las capas de delante y el zigzag de los dobleces en el lado.
        for (k in 1 until 6) {
            val y = yF - alto * k / 6
            drawLine(l.sombra(if (k % 2 == 0) 0.3f else 0.14f), Offset(x0, y), Offset(x0 + a, y), 0.5f * U)
        }
        val zig = Path().apply {
            moveTo(x0 + a, yF)
            for (k in 1..6) {
                val f = k / 6f
                val y = yF - alto * f
                lineTo(x0 + a + (if (k % 2 == 1) 1.6f * U else 0f), y)
            }
        }
        drawPath(zig, l.sombra(0.35f), style = Stroke(0.5f * U))
        drawPath(arriba, if (l.oscuro) l.filo(0.5f, p) else LUZ_MUEBLE.copy(alpha = 0.4f), style = Stroke(0.5f * U))
        // El cordel, por delante y por arriba, con su nudo.
        val cx = x0 + a * 0.62f
        val cordel = l.t(mezcla(T.PAJA, T.ADOBE_OSC, 0.4f), p)
        drawLine(cordel, Offset(cx, yF), Offset(cx, yF - alto), 0.9f * U)
        drawLine(cordel, Offset(cx, yF - alto), Offset(cx + hx, yF - alto - hy), 0.9f * U)
        drawCircle(cordel, 1.3f * U, Offset(cx + hx * 0.4f, yF - alto - hy * 0.4f))
        drawLine(cordel, Offset(cx + hx * 0.4f, yF - alto - hy * 0.4f), Offset(cx + hx * 0.4f + 5f * U, yF - alto - hy * 0.4f + 1.2f * U), 0.7f * U)
        drawLine(cordel, Offset(cx + hx * 0.4f, yF - alto - hy * 0.4f), Offset(cx + hx * 0.4f - 3f * U, yF - alto - hy * 0.4f + 2.4f * U), 0.7f * U)
    }

    // ---------------------------------------------------------------- el nicho de la lámpara

    private fun arco(r: Rect, flecha: Float) = Path().apply {
        val cx = r.center.x
        moveTo(r.left, r.bottom); lineTo(r.left, r.top + flecha)
        cubicTo(r.left, r.top + flecha * 0.45f, cx - r.width * 0.2f, r.top + flecha * 0.12f, cx, r.top)
        cubicTo(cx + r.width * 0.2f, r.top + flecha * 0.12f, r.right, r.top + flecha * 0.45f, r.right, r.top + flecha)
        lineTo(r.right, r.bottom); close()
    }

    /**
     * El nicho de la lámpara: un arco apuntado chico abierto en el muro, con su marco de ladrillo cocido (el del nicho del
     * Ideario), el fondo de barro en sombra, el alféizar gastado, el tizne que sube por el enlucido y la lámpara de barro de un
     * pico; de noche, encendida.
     */
    private fun DrawScope.nicho(s: SitioLibretaSeda, l: LuzLibretaSeda) {
        val U = s.U
        val r = s.nicho; val c = s.llama
        // El tizne de tantas noches, que sube del nicho hasta la viga.
        val alto = r.top - s.viga
        val hollin = l.t(T.HOLLIN, c)
        drawRect(Brush.radialGradient(listOf(hollin.copy(alpha = 0.4f), hollin.copy(alpha = 0.16f), hollin.copy(alpha = 0f)),
            center = Offset(c.x + 2f * U, r.top - alto * 0.2f), radius = alto * 0.85f), Rect(r.left - 30f * U, 0f, r.right + 30f * U, r.top + 20f * U).topLeft,
            Size(r.width + 60f * U, r.top + 20f * U))
        // El marco de ladrillo: dovelas en el arco y sogas en las jambas.
        val e = 5.5f * U
        val fuera = arco(Rect(r.left - e, r.top - e, r.right + e, r.bottom + 2f * U), s.flecha + e * 0.3f)
        val dentro = arco(r, s.flecha)
        translate(1.6f * U, 1.4f * U) { drawPath(fuera, l.sombra(0.25f)) }
        drawPath(fuera, l.aLoAncho(r.left - e, r.right + e, r.center.y, col = T.LADRILLO))
        clipPath(fuera) {
            var y = r.top - e; var f = 0
            while (y < r.bottom + 2f * U) {
                drawLine(l.t(mezcla(T.ADOBE, T.PAPEL, 0.3f), Offset(r.left, y)).copy(alpha = 0.7f), Offset(r.left - e, y), Offset(r.right + e, y), 0.7f * U)
                val x0 = if (f % 2 == 0) r.left - e * 0.5f else r.left - e * 0.2f
                drawLine(l.sombra(0.25f), Offset(x0, y), Offset(x0, y + 4f * U), 0.6f * U)
                drawLine(l.sombra(0.25f), Offset(r.right + e - (x0 - r.left + e), y), Offset(r.right + e - (x0 - r.left + e), y + 4f * U), 0.6f * U)
                y += 4f * U; f++
            }
        }
        drawPath(fuera, l.filo(0.3f, r.topLeft), style = Stroke(0.7f * U))
        // El hueco: el fondo de barro, la sombra del arco y del costado izquierdo, el alféizar.
        drawPath(dentro, l.aLoAlto(r.top, r.bottom, r.center.x, 0.3f, mezcla(T.ADOBE_OSC, T.HOLLIN, 0.25f)))
        clipPath(dentro) {
            drawRect(l.sombra(if (l.oscuro) 0.2f else 0.35f), Offset(r.left, r.top), Size(r.width, s.flecha + 6f * U))
            drawRect(l.sombra(0.3f), r.topLeft, Size(5f * U, r.height))
            if (l.oscuro) drawCircle(Brush.radialGradient(listOf(T.LLAMA.copy(alpha = 0.55f), T.LLAMA.copy(alpha = 0f)), center = c, radius = r.width * 0.75f), r.width * 0.75f, c)
        }
        drawRect(l.t(mezcla(T.ADOBE, T.PAJA, 0.3f), Offset(r.center.x, r.bottom)), Offset(r.left - e, r.bottom - 1.5f * U), Size(r.width + 2 * e, 3.5f * U))
        drawRect(l.sombra(0.35f), Offset(r.left - e, r.bottom + 2f * U), Size(r.width + 2 * e, 1.2f * U))
        lampara(s, l)
    }

    /** La lámpara de barro de un pico, sin vidriar, con la asita atrás y la mecha en el pico (a la izquierda, donde arde). */
    private fun DrawScope.lampara(s: SitioLibretaSeda, l: LuzLibretaSeda) {
        val U = s.U
        val m = s.llama
        val pie = s.nicho.bottom - 1.5f * U
        val c = Offset(m.x + 9f * U, pie - 3.5f * U)
        val an = 17f * U; val al = 7f * U
        val barro = l.t(T.ARCILLA, c)
        drawOval(l.sombra(0.4f), Offset(c.x - an * 0.55f, pie - 1.5f * U), Size(an * 1.2f, 3f * U))
        val pico = poliLibretaSeda(c.x - an * 0.3f, c.y - al * 0.35f, m.x - 1.5f * U, m.y + 2.2f * U, m.x + 0.5f * U, m.y + 4.2f * U, c.x - an * 0.2f, c.y + al * 0.35f)
        drawPath(pico, barro)
        drawOval(barro, Offset(c.x - an / 2, c.y - al / 2), Size(an, al))
        drawOval(l.sombra(0.3f), Offset(c.x - an * 0.1f, c.y - al * 0.1f), Size(an * 0.6f, al * 0.6f))
        drawOval(l.t(mezcla(T.ARCILLA, T.HOLLIN, 0.6f), c), Offset(c.x - an * 0.3f, c.y - al * 0.5f), Size(an * 0.6f, al * 0.38f))
        drawArc(barro, -80f, 170f, false, Offset(c.x + an * 0.36f, c.y - al * 0.5f), Size(an * 0.22f, al * 0.8f), style = Stroke(1.6f * U))
        drawArc(l.filo(0.6f, c), 190f, 120f, false, Offset(c.x - an * 0.45f, c.y - al * 0.5f), Size(an * 0.8f, al * 0.6f), style = Stroke(0.8f * U))
        drawLine(l.t(T.HOLLIN, m), m + Offset(0f, 2.5f * U), m + Offset(-0.4f * U, 0.5f * U), 1.3f * U, StrokeCap.Round)
        if (l.oscuro) llama(m, U)
    }

    /** La llama, con su color propio. */
    fun DrawScope.llama(p: Offset, U: Float) {
        val sz = 9f * U
        drawCircle(T.LLAMA.copy(alpha = 0.2f), sz * 1.2f, p - Offset(0f, sz * 0.45f))
        drawCircle(T.LLAMA.copy(alpha = 0.28f), sz * 0.66f, p - Offset(0f, sz * 0.45f))
        fun lengua(k: Float) = Path().apply {
            moveTo(p.x - sz * 0.17f * k, p.y)
            cubicTo(p.x - sz * 0.3f * k, p.y - sz * 0.4f * k, p.x - sz * 0.08f * k, p.y - sz * 0.7f * k, p.x - sz * 0.03f, p.y - sz * 1.15f * k)
            cubicTo(p.x + sz * 0.1f * k, p.y - sz * 0.6f * k, p.x + sz * 0.3f * k, p.y - sz * 0.35f * k, p.x + sz * 0.17f * k, p.y)
            close()
        }
        drawPath(lengua(1f), Color(0xFFFF9A2E))
        drawPath(lengua(0.72f), T.LLAMA)
        drawPath(lengua(0.4f), Color(0xFFFFF6DC))
    }

    // ---------------------------------------------------------------- el suelo

    private fun DrawScope.suelo(s: SitioLibretaSeda, l: LuzLibretaSeda) {
        val U = s.U; val w = s.w; val h = s.h
        val r = Rect(0f, s.suelo, w, h)
        drawRect(l.aLoAncho(0f, w, s.suelo + 10f * U, col = T.TIERRA), r.topLeft, r.size)
        with(l) { rejaEn(Path().apply { addRect(r) }, 34f, T.TIERRA, Offset(30f * U, h), 0.8f) }
        pinceladas(r, l.t(T.ADOBE_OSC, Offset(w / 2, h)), 6150, 22, U, 0.18f)
        pinceladas(r, l.t(mezcla(T.ADOBE, LUZ_MUEBLE, 0.3f), Offset(w / 4, h)), 6151, 10, U, if (l.oscuro) 0.05f else 0.12f)
        for (k in 0 until 16) {
            val p = Offset(w * azar(6152, k), s.suelo + (h - s.suelo) * (0.15f + 0.8f * azar(6153, k)))
            val a = azar(6154, k) * 3.14f
            drawLine(l.t(T.PAJA, p).copy(alpha = 0.6f), p, p + Offset(4f * U * cos(a), 4f * U * sin(a)), 0.7f * U)
        }
        drawRect(l.sombra(0.35f), Offset(0f, s.suelo), Size(w, 2f * U))
    }

    // ---------------------------------------------------------------- el arcón

    /**
     * El arcón de álamo del mercader: la tapa con su veta (su cara de arriba y su canto), el frente de tablas con el friso tallado
     * de perlas arriba y dos tableros, las cantoneras de bronce clavadas en las cuatro esquinas, la aldaba con su cordón y la
     * bula de arcilla sellada, los pies de taco y su sombra en la tierra. La reja pinta su lado izquierdo; la lámpara, el derecho.
     */
    private fun DrawScope.arcon(s: SitioLibretaSeda, l: LuzLibretaSeda) {
        val U = s.U
        val x0 = s.arconIzq; val x1 = s.arconDer
        val dx = 0.55f * s.hondoTapa * U
        // La sombra del arcón en el muro (de día, a la derecha) y en el suelo.
        if (!l.oscuro) drawPath(poliLibretaSeda(x1 + dx, s.tapaAtras, x1 + dx + 16f * U, s.tapaAtras + 10f * U, x1 + dx + 16f * U, s.suelo, x1 + dx, s.suelo), l.sombra(0.2f))
        drawPath(poliLibretaSeda(x0 + 4f * U, s.pies, x1 + 10f * U, s.pies, x1 + dx + 6f * U, s.pies - 0.5f * s.hondoTapa * U, x0 + dx, s.pies - 0.5f * s.hondoTapa * U), l.sombra(0.4f))
        drawRect(l.sombra(0.5f), Offset(x0, s.pies - 2f * U), Size(x1 - x0 + 4f * U, 2.5f * U))
        // El costado derecho, en escorzo (se ve porque el arcón queda a la izquierda del ojo).
        val costado = poliLibretaSeda(x1, s.tapaCanto, x1 + dx, s.tapaCanto - 0.5f * s.hondoTapa * U, x1 + dx, s.frente1 - 0.5f * s.hondoTapa * U, x1, s.frente1)
        drawPath(costado, l.aLoAlto(s.tapaCanto, s.frente1, x1 + dx / 2, 0.6f, T.ALAMO))
        drawPath(costado, l.sombra(if (l.oscuro) 0.1f else 0.28f))
        // La tapa: la cara de arriba, con la veta a lo largo.
        val cara = poliLibretaSeda(x0, s.tapaDelante, x1 + 2f * U, s.tapaDelante, x1 + dx + 2f * U, s.tapaAtras, x0 + dx, s.tapaAtras)
        drawPath(cara, l.aLoAncho(x0, x1 + dx, s.tapaAtras, col = mezcla(T.ALAMO, T.ALAMO_LUZ, 0.35f)))
        clipPath(cara) {
            // De día, la mancha del sol de la reja; de noche, la luna, que en la tapa (mira arriba) da más que en el frente.
            if (l.oscuro) drawRect(l.ladoLuna(l.lunaMadera(mezcla(T.ALAMO, T.ALAMO_LUZ, 0.35f)), 0.85f), Offset(x0, s.tapaAtras), Size(160f * U - x0, s.tapaDelante - s.tapaAtras))
            else with(l) { rejaEn(cara, 22f, mezcla(T.ALAMO, T.ALAMO_LUZ, 0.35f), Offset(x0, s.tapaDelante), 0.9f) }
            var y = s.tapaAtras + 1.6f * U; var j = 0
            while (y < s.tapaDelante) {
                drawLine(l.sombra(0.12f + 0.1f * azar(6160, j)), Offset(x0, y), Offset(x1 + dx, y + (azar(6161, j) - 0.5f) * 1.2f * U), 0.6f * U)
                y += (2f + 1.6f * azar(6162, j)) * U; j++
            }
        }
        // El canto de la tapa, que vuela un poco sobre el frente.
        val canto = Rect(x0 - 2f * U, s.tapaDelante, x1 + 2f * U, s.tapaCanto)
        drawRect(l.aLoAncho(canto.left, canto.right, canto.center.y, col = T.ALAMO), canto.topLeft, canto.size)
        if (l.oscuro) drawRect(l.ladoLuna(l.lunaMadera(T.ALAMO), 0.7f), canto.topLeft, Size(160f * U - canto.left, canto.height))
        drawRect(l.filo(0.5f, Offset(x1, canto.top)), canto.topLeft, Size(canto.width, 0.9f * U))
        // De noche, el borde de la tapa recibe la luna de lleno: su filo frío.
        if (l.oscuro) drawRect(filoLuna(l, 0.5f, canto.left, 160f * U, canto.top), canto.topLeft, Size(160f * U - canto.left, 0.9f * U))
        drawRect(l.sombra(0.4f), Offset(canto.left, canto.bottom), Size(canto.width, 1.6f * U))
        // El frente.
        val frente = Rect(x0, s.tapaCanto, x1, s.frente1)
        drawRect(l.aLoAncho(x0, x1, frente.center.y, 0.15f, T.ALAMO), frente.topLeft, frente.size)
        if (l.oscuro) lunaFrente(s, l, frente) else with(l) { rejaEn(Path().apply { addRect(frente) }, 34f, T.ALAMO, Offset(x0, frente.center.y), 0.9f) }
        clipRect(frente.left, frente.top, frente.right, frente.bottom) {
            // Las tablas, a lo largo, con su veta.
            var y = frente.top; var j = 0
            while (y < frente.bottom) {
                val th = 15.5f * U
                drawLine(l.sombra(0.35f), Offset(x0, y + th), Offset(x1, y + th), 0.8f * U)
                for (q in 0 until 3) {
                    val yy = y + th * (0.25f + 0.25f * q) + (azar(6163, j * 3 + q) - 0.5f) * 2f * U
                    drawLine(l.sombra(0.1f), Offset(x0, yy), Offset(x1, yy + (azar(6164, j * 3 + q) - 0.5f) * 2f * U), 0.6f * U)
                }
                y += th; j++
            }
        }
        // El friso tallado de perlas, arriba del frente, y los dos tableros rehundidos.
        val fy = frente.top + 5f * U
        drawLine(l.sombra(0.3f), Offset(x0 + 6f * U, fy + 1f * U), Offset(x1 - 6f * U, fy + 1f * U), 2.6f * U, cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.01f, 4.4f * U)))
        drawLine(l.t(mezcla(T.ALAMO, T.ALAMO_LUZ, 0.6f), Offset(x0, fy)), Offset(x0 + 6f * U, fy), Offset(x1 - 6f * U, fy), 2.4f * U, cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.01f, 4.4f * U)))
        val mitad = (x0 + x1) / 2
        val tableros = listOf(Rect(x0 + 14f * U, frente.top + 12f * U, mitad - 16f * U, frente.bottom - 6f * U), Rect(mitad + 16f * U, frente.top + 12f * U, x1 - 14f * U, frente.bottom - 6f * U))
        tableros.forEach { t ->
            if (t.width > 8f * U) {
                drawRect(l.sombra(0.3f), t.topLeft, Size(t.width, 1.6f * U))
                drawRect(l.sombra(0.22f), t.topLeft, Size(1.6f * U, t.height))
                drawRect(l.filo(0.45f, t.center), Offset(t.left, t.bottom - 0.9f * U), Size(t.width, 0.9f * U))
                drawRect(l.filo(0.3f, t.center), Offset(t.right - 0.9f * U, t.top), Size(0.9f * U, t.height))
                val c = t.center; val r = minOf(t.height, t.width) * 0.3f
                val perlas = Stroke(1.6f * U, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.01f, 3f * U)))
                drawCircle(l.sombra(0.32f), r, c + Offset(0.5f * U, 0.6f * U), style = perlas)
                drawCircle(l.t(mezcla(T.ALAMO, T.ALAMO_LUZ, 0.5f), c), r, c, style = perlas)
                drawCircle(l.sombra(0.25f), r * 0.32f, c + Offset(0.4f * U, 0.5f * U))
                drawCircle(l.t(mezcla(T.ALAMO, T.ALAMO_LUZ, 0.4f), c), r * 0.3f, c)
            }
        }
        // La luz de la reja en el frente (la izquierda).
        // Las cantoneras de bronce, en las cuatro esquinas, con sus clavos.
        listOf(Offset(x0, frente.top) to 0, Offset(x1, frente.top) to 1, Offset(x0, frente.bottom) to 2, Offset(x1, frente.bottom) to 3).forEach { (p, i) ->
            val sx = if (i % 2 == 0) 1f else -1f; val sy = if (i < 2) 1f else -1f
            val a = 13f * U; val b = 4.6f * U
            val chapa = poliLibretaSeda(p.x, p.y, p.x + sx * a, p.y, p.x + sx * a, p.y + sy * b, p.x + sx * b, p.y + sy * b, p.x + sx * b, p.y + sy * a, p.x, p.y + sy * a)
            translate(1f * U, 1.2f * U) { drawPath(chapa, l.sombra(0.3f)) }
            drawPath(chapa, l.t(T.BRONCE, p))
            drawPath(chapa, l.filo(0.4f, p), style = Stroke(0.6f * U))
            listOf(Offset(sx * a * 0.72f, sy * b * 0.5f), Offset(sx * b * 0.5f, sy * a * 0.72f)).forEach { o ->
                drawCircle(l.t(mezcla(T.BRONCE, T.HOLLIN, 0.5f), p), 0.9f * U, p + o)
            }
        }
        if (l.oscuro) lunaRelieve(s, l, frente, fy, tableros)
        // Los pies de taco.
        listOf(x0 + 2f * U, mitad - 6f * U, x1 - 14f * U).forEach { x ->
            val pie = Rect(x, s.frente1, x + 12f * U, s.pies)
            drawRect(l.aLoAlto(pie.top, pie.bottom, pie.center.x, 0.3f, T.ALAMO_OSC), pie.topLeft, pie.size)
            drawRect(l.sombra(0.35f), Offset(pie.right - 3f * U, pie.top), Size(3f * U, pie.height))
            drawRect(l.sombra(0.4f), pie.topLeft, Size(pie.width, 1.5f * U))
        }
        aldaba(s, l, Offset(mitad, frente.top))
    }

    /** De noche, el filo frío de la luna a lo largo de [y], de [x0] a [x1], con la fuerza [a] donde le da de lleno. */
    private fun filoLuna(l: LuzLibretaSeda, a: Float, x0: Float, x1: Float, y: Float): Brush =
        Brush.horizontalGradient(List(12) { i -> T.LUNA.copy(alpha = (a * l.lunaArcon(Offset(x0 + (x1 - x0) * i / 11f, y))).coerceIn(0f, 1f)) }, x0, x1)

    /** De noche, el color [col] a lo largo de [y], de [x0] a [x1], con la luna que le da en cada punto (con la fuerza [a]). */
    private fun conLuna(l: LuzLibretaSeda, col: Color, a: Float, x0: Float, x1: Float, y: Float): Brush =
        Brush.horizontalGradient(List(12) { i ->
            val p = Offset(x0 + (x1 - x0) * i / 11f, y)
            mezcla(l.t(col, p), l.lunaMadera(col), (a * l.lunaArcon(p)).coerceIn(0f, 1f))
        }, x0, x1)

    /**
     * De noche, la luna de la reja en el frente del arcón, como superficie: el álamo alumbrado en frío, más flojo que en la tapa
     * (el frente no mira arriba), con el borde de abajo en la diagonal del muro y el de la derecha en la diagonal empinada, los
     * dos blandos: el degradado del lado, en una capa, recortado por el del borde de abajo.
     */
    private fun DrawScope.lunaFrente(s: SitioLibretaSeda, l: LuzLibretaSeda, frente: Rect) {
        val caja = Rect(frente.left, frente.top, minOf(frente.right, 160f * s.U), frente.bottom)
        if (caja.width <= 1f) return
        drawContext.canvas.saveLayer(caja, Paint())
        drawRect(l.ladoLuna(l.lunaMadera(T.ALAMO), 0.55f), caja.topLeft, caja.size)
        drawRect(l.pieLuna(), caja.topLeft, caja.size, blendMode = BlendMode.DstIn)
        drawContext.canvas.restore()
    }

    /**
     * De noche, el relieve del frente recibe la luna de la reja donde le da: el labio de arriba de cada tabla bajo su junta, la
     * moldura de perlas (cada perla, alumbrada, con su brillo frío arriba), el labio de abajo de cada tablero rehundido, su roseta
     * de perlas y la cantonera de arriba a la izquierda. La sombrita de abajo de cada cosa ya la tienen.
     */
    private fun DrawScope.lunaRelieve(s: SitioLibretaSeda, l: LuzLibretaSeda, frente: Rect, fy: Float, tableros: List<Rect>) {
        val U = s.U
        val x0 = frente.left; val x1 = minOf(frente.right, 160f * U)
        if (x1 <= x0 + 1f) return
        clipRect(frente.left, frente.top, frente.right, frente.bottom) {
            var y = frente.top + 15.5f * U
            while (y < frente.bottom) {
                drawLine(filoLuna(l, 0.22f, x0, x1, y + 0.8f * U), Offset(x0, y + 0.8f * U), Offset(x1, y + 0.8f * U), 0.5f * U)
                y += 15.5f * U
            }
        }
        // La moldura: las perlas desde el mismo punto que las de noche, para que caigan encima.
        val a = Offset(x0 + 6f * U, fy); val b = Offset(minOf(frente.right - 6f * U, x1), fy)
        if (b.x > a.x) {
            val perlas = PathEffect.dashPathEffect(floatArrayOf(0.01f, 4.4f * U))
            drawLine(conLuna(l, mezcla(T.ALAMO, T.ALAMO_LUZ, 0.6f), 0.85f, a.x, b.x, fy), a, b, 2.4f * U, cap = StrokeCap.Round, pathEffect = perlas)
            drawLine(filoLuna(l, 0.6f, a.x, b.x, fy), a - Offset(0f, 0.55f * U), b - Offset(0f, 0.55f * U), 1.1f * U, cap = StrokeCap.Round, pathEffect = perlas)
        }
        tableros.forEach { t ->
            if (t.width > 8f * U && t.left < x1) {
                drawRect(filoLuna(l, 0.28f, t.left, minOf(t.right, x1), t.bottom), Offset(t.left, t.bottom - 0.9f * U), Size(minOf(t.right, x1) - t.left, 0.9f * U))
                val c = t.center; val r = minOf(t.height, t.width) * 0.3f
                val m = l.lunaArcon(c)
                if (m > 0.02f) {
                    val perla = mezcla(T.ALAMO, T.ALAMO_LUZ, 0.5f); val boton = mezcla(T.ALAMO, T.ALAMO_LUZ, 0.4f)
                    val dash = PathEffect.dashPathEffect(floatArrayOf(0.01f, 3f * U))
                    drawCircle(mezcla(l.t(perla, c), l.lunaMadera(perla), 0.85f * m), r, c, style = Stroke(1.6f * U, cap = StrokeCap.Round, pathEffect = dash))
                    drawCircle(T.LUNA.copy(alpha = 0.6f * m), r, c - Offset(0.3f * U, 0.35f * U), style = Stroke(0.8f * U, cap = StrokeCap.Round, pathEffect = dash))
                    drawCircle(mezcla(l.t(boton, c), l.lunaMadera(boton), 0.85f * m), r * 0.3f, c)
                    drawArc(T.LUNA.copy(alpha = 0.6f * m), 180f, 90f, false, c - Offset(r * 0.3f, r * 0.3f), Size(r * 0.6f, r * 0.6f), style = Stroke(0.6f * U))
                }
            }
        }
        // La cantonera de arriba a la izquierda: el filo frío en su canto de arriba y en el de la izquierda.
        val p = Offset(x0, frente.top)
        val m = l.lunaArcon(p + Offset(4f * U, 4f * U))
        if (m > 0.02f) {
            drawLine(T.LUNA.copy(alpha = 0.4f * m), p + Offset(0f, 0.35f * U), p + Offset(13f * U, 0.35f * U), 0.7f * U)
            drawLine(T.LUNA.copy(alpha = 0.22f * m), p + Offset(0.35f * U, 0f), p + Offset(0.35f * U, 13f * U), 0.7f * U)
        }
    }

    /** La aldaba de bronce, que baja de la tapa al frente, con su cordón trenzado y la bula de arcilla sellada. */
    private fun DrawScope.aldaba(s: SitioLibretaSeda, l: LuzLibretaSeda, arriba: Offset) {
        val U = s.U
        val c = arriba
        val chapa = poliLibretaSeda(c.x - 4f * U, c.y - 3f * U, c.x + 4f * U, c.y - 3f * U, c.x + 3f * U, c.y + 15f * U, c.x, c.y + 18f * U, c.x - 3f * U, c.y + 15f * U)
        translate(1.2f * U, 1.4f * U) { drawPath(chapa, l.sombra(0.35f)) }
        drawPath(chapa, l.t(T.BRONCE, c))
        drawPath(chapa, l.filo(0.45f, c), style = Stroke(0.6f * U))
        val armella = Offset(c.x, c.y + 14f * U)
        drawCircle(l.t(mezcla(T.BRONCE, T.HOLLIN, 0.3f), armella), 2.6f * U, armella, style = Stroke(1.2f * U))
        // El cordón que pasa por la armella y baja a la bula.
        val bula = Offset(c.x + 5f * U, c.y + 27f * U)
        val cordon = Path().apply { moveTo(armella.x - 1f * U, armella.y + 1.6f * U); quadraticTo(c.x - 3f * U, bula.y - 4f * U, bula.x - 2f * U, bula.y - 2f * U) }
        val cordon2 = Path().apply { moveTo(armella.x + 1f * U, armella.y + 1.6f * U); quadraticTo(c.x + 6f * U, bula.y - 8f * U, bula.x + 1f * U, bula.y - 3f * U) }
        listOf(cordon, cordon2).forEach { drawPath(it, l.t(T.CARMESI, bula), style = Stroke(1.2f * U, cap = StrokeCap.Round)) }
        drawOval(l.sombra(0.35f), Offset(bula.x - 4.5f * U, bula.y - 3f * U), Size(10f * U, 8.4f * U))
        drawOval(l.t(T.ARCILLA, bula), Offset(bula.x - 5f * U, bula.y - 4f * U), Size(10f * U, 8f * U))
        drawOval(l.t(mezcla(T.ARCILLA, T.HOLLIN, 0.25f), bula), Offset(bula.x - 2.8f * U, bula.y - 2.3f * U), Size(5.6f * U, 4.6f * U), style = Stroke(0.7f * U))
        drawArc(l.filo(0.5f, bula), 190f, 100f, false, Offset(bula.x - 5f * U, bula.y - 4f * U), Size(10f * U, 8f * U), style = Stroke(0.8f * U))
        // Los cabos del cordón, sueltos bajo la bula.
        drawLine(l.t(T.CARMESI, bula), Offset(bula.x - 1f * U, bula.y + 4f * U), Offset(bula.x - 2.5f * U, bula.y + 10f * U), 1f * U, StrokeCap.Round)
        drawLine(l.t(T.CARMESI, bula), Offset(bula.x + 1.5f * U, bula.y + 4f * U), Offset(bula.x + 2.2f * U, bula.y + 8.5f * U), 1f * U, StrokeCap.Round)
    }

    /** El fieltro añil doblado en la tapa del arcón, bajo el atril: su cara de arriba, el doblez que cae por el canto y su orla cruda. */
    private fun DrawScope.fieltro(s: SitioLibretaSeda, l: LuzLibretaSeda) {
        val U = s.U
        val a = s.fieltroIzq; val b = s.fieltroDer
        val d0 = 3f; val d1 = 26f
        val y0 = s.enTapa(d0, 1.5f); val y1 = s.enTapa(d1, 1.5f)
        val dx0 = 0.55f * d0 * U; val dx1 = 0.55f * d1 * U
        val cara = poliLibretaSeda(a + dx0, y0, b + dx0, y0, b + dx1, y1, a + dx1, y1)
        val caida = Path().apply {
            moveTo(a + dx0, y0); lineTo(b + dx0, y0)
            lineTo(b + 0.5f * U, s.tapaCanto + 4f * U)
            quadraticTo((a + b) / 2, s.tapaCanto + 6.5f * U, a - 0.5f * U, s.tapaCanto + 3.5f * U); close()
        }
        translate(1.5f * U, 2f * U) { drawPath(caida, l.sombra(0.35f)) }
        drawPath(caida, l.aLoAncho(a, b, s.tapaCanto, 0.25f, T.ANIL))
        drawPath(cara, l.aLoAncho(a, b + dx1, y0, col = T.ANIL))
        with(l) { rejaEn(cara, 24f, T.ANIL, Offset(a, y0), 0.8f) }
        // La orla de lana cruda en el borde de delante y el filo del doblez.
        drawLine(l.t(mezcla(T.PAPEL, T.ADOBE, 0.2f), Offset(a, y0)), Offset(a + 1f * U, s.tapaCanto + 1.5f * U), Offset(b, s.tapaCanto + 2f * U), 1.4f * U)
        drawLine(l.filo(0.5f, Offset(b, y0)), Offset(a + dx0, y0), Offset(b + dx0, y0), 0.8f * U)
        pinceladas(Rect(a, y1, b + dx1, s.tapaCanto + 6f * U), l.t(mezcla(T.ANIL, T.PAPEL, 0.3f), Offset(a, y0)), 6170, 12, U, 0.12f)
    }

    // ---------------------------------------------------------------- el cojín

    /** El cojín de fieltro verde con su ribete azafrán, en el suelo a la izquierda, cortado por el borde. */
    private fun DrawScope.cojin(s: SitioLibretaSeda, l: LuzLibretaSeda) {
        val U = s.U
        val r = s.cojin
        val cuerpo = Path().apply {
            moveTo(r.left, r.top + 10f * U)
            cubicTo(r.left + r.width * 0.3f, r.top - 2f * U, r.right - r.width * 0.25f, r.top + 1f * U, r.right - 3f * U, r.top + 9f * U)
            cubicTo(r.right + 4f * U, r.top + 18f * U, r.right + 2f * U, r.bottom - 12f * U, r.right - 6f * U, r.bottom - 3f * U)
            lineTo(r.left, r.bottom - 3f * U); close()
        }
        drawOval(l.sombra(0.4f), Offset(r.left, r.bottom - 7f * U), Size(r.width + 10f * U, 8f * U))
        drawPath(cuerpo, l.aLoAncho(r.left, r.right, r.center.y, col = T.VERDE))
        clipPath(cuerpo) {
            with(l) { rejaEn(cuerpo, 48f, T.VERDE, r.center, 0.7f) }
            val by = r.top + 13f * U
            drawRect(l.aLoAncho(r.left, r.right, by, col = T.CARMESI), Offset(r.left, by), Size(r.width + 6f * U, 6f * U))
            with(l) { rejaEn(Path().apply { addRect(Rect(r.left, by, r.right + 6f * U, by + 6f * U)) }, 48f, T.CARMESI, r.center, 0.7f) }
            var x = r.left + 3f * U
            while (x < r.right + 4f * U) {
                drawPath(poliLibretaSeda(x, by + 0.8f * U, x + 2.4f * U, by + 3f * U, x, by + 5.2f * U, x - 2.4f * U, by + 3f * U), l.t(T.AZAFRAN, Offset(x, by)))
                x += 6.5f * U
            }
            drawRect(l.sombra(0.3f), Offset(r.left, r.center.y + 6f * U), Size(r.width + 6f * U, r.height))
        }
        drawPath(cuerpo, l.t(T.AZAFRAN, r.center), style = Stroke(1.4f * U))
        drawPath(cuerpo, l.filo(0.4f, r.topLeft), style = Stroke(0.5f * U))
        // De noche, el lomo recibe la luna de la reja (de la izquierda): el verde alumbrado en frío bajo el lomo y su filo.
        if (l.oscuro) {
            val lomo = Path().apply {
                moveTo(r.left, r.top + 10f * U)
                cubicTo(r.left + r.width * 0.3f, r.top - 2f * U, r.right - r.width * 0.25f, r.top + 1f * U, r.right - 3f * U, r.top + 9f * U)
            }
            val verde = l.lunaMadera(T.VERDE)
            clipPath(cuerpo) {
                translate(0f, 2.4f * U) {
                    drawPath(lomo, Brush.horizontalGradient(listOf(verde.copy(alpha = 0.5f), verde.copy(alpha = 0.3f), verde.copy(alpha = 0f)), r.left + 6f * U, r.right),
                        style = Stroke(4.5f * U))
                }
            }
            drawPath(lomo, Brush.horizontalGradient(listOf(T.LUNA.copy(alpha = 0.7f), T.LUNA.copy(alpha = 0.45f), T.LUNA.copy(alpha = 0f)), r.left + 8f * U, r.right - 2f * U),
                style = Stroke(0.9f * U, cap = StrokeCap.Round))
        }
        // El botón del medio, hundido.
        val b = Offset(r.center.x + 4f * U, r.top + 18f * U)
        drawCircle(l.sombra(0.35f), 2.6f * U, b)
        drawCircle(l.t(T.AZAFRAN, b), 1.6f * U, b)
    }
}
