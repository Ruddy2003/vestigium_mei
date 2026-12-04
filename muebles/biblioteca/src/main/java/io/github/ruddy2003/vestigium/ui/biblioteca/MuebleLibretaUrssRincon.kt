package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaUrss as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mancha
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas
import kotlin.math.ceil

/**
 * Lo fijo del rincón de la libreta de Soviético, pintado una vez por tamaño, modo y grueso del cuaderno: la pared a dos tonos del
 * club (la cal amarillenta arriba, el óleo azul apagado abajo, la raya a pulso) con sus brochazos, chorreones, una grieta y los
 * desconchones; el cable trenzado de la instalación vista sobre sus aisladores de porcelana, que baja al interruptor de baquelita
 * y al aplique; el aplique de pared con la campana de vidrio verde; la tabla del atril de contrachapado con su puntal; la mesa de
 * lectura de roble barnizado (tablero, canto, faldón con el cajón, patas) sobre el parquet en espiga; el garrafón de agua con su
 * vaso facetado ([VidrioLibretaUrss]), y el frasco de tinta violeta con la estilográfica. De noche, la luna deja su paño por la izquierda: cada cosa que
 * toca (la pared, el interruptor, la tabla, el tablero, el garrafón) se pinta otra vez encima, recortada a él, con su luz.
 */
internal object RinconLibretaUrss {
    /** El contrachapado de abedul del atril, barnizado: la cara, las capas del canto. */
    internal val CONTRA = Color(0xFFD3B385)
    internal val CONTRA_CAPA = Color(0xFF8E6E44)
    /** La tinta violeta del frasco (la del Ideario, honda dentro del vidrio) y el celuloide de la estilográfica. */
    private val TINTA = Color(0xFF34265E)
    private val CELULOIDE = Color(0xFF3A1E22)
    /** La porcelana de los aisladores y el cable de tela trenzada. */
    private val PORCELANA = Color(0xFFEDEADF)
    private val CABLE = Color(0xFF4A3528)

    fun DrawScope.rincon(s: SitioLibretaUrss, a: AireUrss) {
        pared(s, a, 0f)
        // La luna: la misma pared, pintada otra vez dentro del paño con su luz (la penumbra en dos pasos: la ventana queda lejos).
        if (a.oscuro) SitioLibretaUrss.PASOS_LUNA.forEach { (e, l) ->
            val p = s.panoPared(e * s.U)
            clipPath(p) { pared(s, a, l, p.getBounds()) }
        }
        val v = VidrioLibretaUrss
        if (a.oscuro) with(v) { sombraLunaGarrafon(s, a) }
        cable(s, a)
        interruptor(s, a, 0f)
        if (a.oscuro) clipPath(s.lunaEn(SitioLibretaUrss.EN_INTERRUPTOR)) { interruptor(s, a, 0.8f) }
        aplique(s, a)
        atril(s, a, 0f)
        if (a.oscuro) clipPath(s.lunaEn(SitioLibretaUrss.EN_ATRIL)) { atril(s, a, 0.9f) }
        mesa(s, a)
        with(v) { vaso(s, a, 0f); garrafon(s, a, 0f) }
        if (a.oscuro) clipPath(s.lunaEn(SitioLibretaUrss.EN_GARRAFON)) { with(v) { vaso(s, a, 0.8f); garrafon(s, a, 0.8f) } }
        tintero(s, a)
        pluma(s, a)
    }

    /**
     * Un rectángulo pintado del [color] con la luz de cada sitio: franjas a lo alto, cada una con su degradado a lo ancho (de día,
     * la luz de arriba; de noche, el cono del aplique y la luna). Solo para lo que se pinta una vez.
     */
    private fun DrawScope.campo(s: SitioLibretaUrss, a: AireUrss, r: Rect, color: Color, pared: Boolean, luna: Float, muestras: Int = 15, frio: Float = 0f) {
        if (r.width < 1f || r.height < 1f) return
        val paso = maxOf(2f, 1.8f * s.U)
        val franjas = ceil(r.height / paso).toInt().coerceIn(1, 300)
        val alto = r.height / franjas
        fun col(p: Offset) = s.tono(a, p, pared, maxOf(luna, frioMesa(s, a, p) * frio)).c(color)
        drawRect(col(r.center), r.topLeft, r.size)
        for (i in 0 until franjas) {
            val y = r.top + alto * (i + 0.5f)
            val cols = List(muestras) { j -> col(Offset(r.left + r.width * j / (muestras - 1f), y)) }
            drawRect(Brush.horizontalGradient(cols, r.left, r.right), Offset(r.left, r.top + alto * i), Size(r.width, minOf(alto + 1.2f, r.bottom - r.top - alto * i)))
        }
    }

    /** De noche, cuánto le da a la mesa (a la izquierda, lejos del aplique) el frío de la luna que entra por la ventana. */
    private fun frioMesa(s: SitioLibretaUrss, a: AireUrss, p: Offset): Float =
        if (!a.oscuro) 0f else (0.42f * ((s.cx - 40f * s.U - p.x) / (150f * s.U))).coerceIn(0f, 0.42f)

    // ---------------------------------------------------------------- la pared

    /** La pared; con [luna], dentro del paño de la luna, y solo lo de [zona] (lo demás queda fuera del recorte). */
    private fun DrawScope.pared(s: SitioLibretaUrss, a: AireUrss, luna: Float, zona: Rect? = null) {
        val w = s.w; val U = s.U; val u = density
        val m = if (a.oscuro) 23 else 13
        fun en(r: Rect) = if (zona == null) r else r.intersect(zona)
        campo(s, a, en(Rect(0f, 0f, w, s.raya)), P.CAL, true, luna, if (zona == null) m else 9)
        campo(s, a, en(Rect(0f, s.raya, w, s.suelo + 1f)), P.OLEO, true, luna, if (zona == null) m else 9)
        // De día, la mancha de luz arriba a la izquierda (de fuera del cuadro), como en el Ideario y la estantería.
        if (a.dia) {
            mancha(Offset(s.cx - 230f * U, -10f * U), 300f * U, Color(0xFFFFF6E4).copy(alpha = 0.42f))
            drawRect(Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.1f), Color.Transparent, P.OLEO_OSC.copy(alpha = 0.07f)), 0f, w), Offset.Zero, Size(w, s.suelo))
        }
        // Los brochazos de la cal y lo amarillo de la cal vieja; los del óleo, de arriba abajo, en su baldosa.
        pinceladas(Rect(0f, 0f, w, s.raya), if (a.oscuro) a.hondo else P.CAL_OSC, 7401, 30, u, if (a.oscuro) 0.1f else 0.15f)
        pinceladas(Rect(0f, 0f, w, s.raya), if (a.oscuro) mezcla(P.CAL, a.hondo, 0.6f) else Color(0xFFFFF4DE), 7402, 16, u, if (a.oscuro) 0.05f else 0.16f)
        for (k in 0 until 5) {
            val c = Offset(w * (0.1f + 0.8f * azar(7403, k)), s.raya * (0.1f + 0.6f * azar(7404, k)))
            drawOval(s.tono(a, c, true, luna).c(mezcla(P.CAL_OSC, P.LATON, 0.4f)).copy(alpha = 0.09f), c - Offset(26f * U, 9f * U), Size((30f + 30f * azar(7405, k)) * U, 18f * U))
        }
        // (a la luna, la textura del óleo se ve más: la luz rasante la saca)
        drawRect(TexturasUrss.oleo(u), Offset(0f, s.raya), Size(w, s.suelo - s.raya), alpha = if (a.oscuro) 0.55f + 0.35f * luna else 1f)
        // El techo, en penumbra.
        drawRect(Brush.verticalGradient(listOf(a.sombra(if (a.oscuro) 0.45f else 0.24f), a.sombra(0f)), 0f, 34f * U), Offset.Zero, Size(w, 34f * U))
        raya(s, a, luna)
        // Los chorreones del óleo que se pasó de la raya.
        listOf(-150f to 8f, -132f to 5f, -40f to 6.5f, 64f to 9f, 172f to 5.5f).forEach { (dx, largo) ->
            val x = s.cx + dx * U
            val t = s.tono(a, Offset(x, s.raya + largo * U), true, luna)
            drawLine(t.c(P.OLEO_OSC).copy(alpha = 0.34f), Offset(x, s.raya + 2f * u), Offset(x, s.raya + largo * U), 1.1f * u, StrokeCap.Round)
            drawCircle(t.c(P.OLEO_OSC).copy(alpha = 0.45f), 1.3f * u, Offset(x, s.raya + largo * U))
        }
        // La grieta de la cal y los desconchones.
        grieta(s, a, luna, Offset(s.cx - 34f * U, 0f), 7430)
        grieta(s, a, luna, Offset(s.cx + 182f * U, 40f * U), 7431)
        desconchon(s, a, luna, Offset(s.cx - 150f * U, 64f * U), 6.5f * U, 7440, 1.5f, P.CAL_OSC)
        desconchon(s, a, luna, Offset(s.cx + 178f * U, 156f * U), 7.5f * U, 7441, 0.9f, mezcla(P.CAL_OSC, P.OLEO, 0.25f))
        desconchon(s, a, luna, Offset(s.cx - 96f * U, 168f * U), 5f * U, 7442, 1.3f, mezcla(P.CAL_OSC, P.OLEO, 0.25f))
        // De noche, junto al aplique: el halo de la bombilla bajo la campana y el resplandor verde por encima.
        if (a.oscuro && luna < 0.01f) {
            mancha(s.bombilla + Offset(0f, 20f * U), 70f * U, P.LLAMA.copy(alpha = 0.16f))
            mancha(s.bombilla - Offset(0f, 22f * U), 38f * U, P.VERDE_LUZ.copy(alpha = 0.12f))
        }
    }

    /** La raya de remate, pintada a pulso, con su filo de luz debajo. */
    private fun DrawScope.raya(s: SitioLibretaUrss, a: AireUrss, luna: Float) {
        val w = s.w; val u = density; val y = s.raya; val U = s.U
        val p = Path().apply {
            moveTo(0f, y - 1.6f * U)
            for (j in 1..12) lineTo(w * j / 12f, y - 1.6f * U + (azar(7420, j) - 0.5f) * 2f * u)
            for (j in 12 downTo 0) lineTo(w * j / 12f, y + 1.6f * U + (azar(7421, j) - 0.5f) * 2f * u)
            close()
        }
        drawPath(p, Brush.horizontalGradient(List(13) { j -> s.tono(a, Offset(w * j / 12f, y), true, luna).c(P.OLEO_OSC) }, 0f, w))
        drawLine(s.tono(a, Offset(w * 0.2f, y), true, luna).b(if (a.dia) 0.25f else 0.12f), Offset(0f, y + 2.4f * U), Offset(w, y + 2.4f * U), 0.8f * u)
    }

    /** Una grieta fina que baja en zigzag, con su sombra y su filo claro. */
    private fun DrawScope.grieta(s: SitioLibretaUrss, a: AireUrss, luna: Float, p0: Offset, semilla: Int) {
        val u = density; val U = s.U
        val p = Path().apply {
            moveTo(p0.x, p0.y)
            var q = p0
            for (j in 0 until 6) { q += Offset((1f + 3f * azar(semilla, j)) * U * (if (j % 2 == 0) 1f else -0.7f), (4f + 6f * azar(semilla + 10, j)) * U); lineTo(q.x, q.y) }
        }
        val t = s.tono(a, p0, true, luna)
        drawPath(p, t.s(0.3f), style = Stroke(0.7f * u))
        translate(0.7f * u, 0.4f * u) { drawPath(p, t.b(0.35f), style = Stroke(0.4f * u)) }
    }

    /** Un desconchón: la pintura saltada deja ver el yeso, con el escalón de la capa en sombra arriba y con luz abajo. */
    private fun DrawScope.desconchon(s: SitioLibretaUrss, a: AireUrss, luna: Float, c: Offset, r: Float, semilla: Int, estira: Float, yeso: Color) {
        val u = density
        val t = s.tono(a, c, true, luna)
        val p = escamaUrss(c, r * estira, r, semilla, 12)
        drawPath(p, t.c(yeso))
        translate(1.4f * u, 1.6f * u) { drawPath(p, t.s(0.34f), style = Stroke(1.8f * u)) }
        translate(-0.8f * u, -0.9f * u) { drawPath(p, t.b(0.45f), style = Stroke(1f * u)) }
        for (j in 0 until 3) drawCircle(t.c(yeso), (0.6f + azar(semilla, 70 + j)) * u,
            Offset(c.x + r * (1.4f + 0.6f * azar(semilla, 80 + j)) * estira * (if (j == 1) -1f else 1f), c.y + r * (0.8f * azar(semilla, 90 + j) - 0.3f)))
    }

    // ---------------------------------------------------------------- el cable, el interruptor

    /**
     * El cable de tela trenzada de la instalación vista: corre arriba por la pared sobre sus aisladores de porcelana, baja por la
     * izquierda al interruptor y por la derecha a la roseta del aplique.
     */
    private fun DrawScope.cable(s: SitioLibretaUrss, a: AireUrss) {
        val U = s.U; val u = density
        val y = s.cable
        val xi = s.interruptor.x; val xd = s.roseta.x
        val tramo = Path().apply {
            moveTo(-4f * U, y + 1f * U); lineTo(xd - 3f * U, y); quadraticTo(xd, y, xd, y + 3f * U); lineTo(xd, s.roseta.y - 8f * U)
            moveTo(xi, y + 1f * U); lineTo(xi, s.interruptor.y - 11f * U)
        }
        val t = s.tono(a, Offset(s.cx, y), true)
        val sa = if (a.oscuro) Offset(0.6f * U, 1.6f * U) else Offset(1.6f * U, 1.8f * U)
        translate(sa.x, sa.y) { drawPath(tramo, t.s(0.3f), style = Stroke(2.6f * U)) }
        drawPath(tramo, t.c(CABLE), style = Stroke(2.4f * U))
        // El trenzado: dos hilos retorcidos, con el brillo a trechos.
        drawPath(tramo, t.c(mezcla(P.BRAMANTE, CABLE, 0.45f)).copy(alpha = 0.6f), style = Stroke(1f * U, pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.4f * U, 2.2f * U))))
        drawPath(tramo, t.c(P.NEGRO).copy(alpha = 0.55f), style = Stroke(0.7f * U, pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.4f * U, 2.2f * U), 1.8f * U)))
        // Los aisladores de porcelana (rodillos blancos clavados a la pared), en las esquinas y cada tanto.
        val xs = mutableListOf(xi, xd)
        var x = s.cx - 96f * U
        while (x < xd - 30f * U) { if (x > xi + 30f * U) xs.add(x); x += 86f * U }
        xs.forEach { xx ->
            val c = Offset(xx, y)
            val ta = s.tono(a, c, true)
            drawCircle(ta.s(0.35f), 3.6f * U, c + sa)
            drawCircle(ta.c(PORCELANA), 3.6f * U, c)
            drawCircle(ta.c(mezcla(PORCELANA, P.CAL_OSC, 0.6f)), 3.6f * U, c, style = Stroke(0.8f * U))
            drawLine(ta.c(CABLE), Offset(c.x - 3.4f * U, c.y + 0.4f * U), Offset(c.x + 3.4f * U, c.y + 0.4f * U), 1.6f * U)
            drawCircle(ta.b(0.7f), 1.1f * U, c - Offset(1.4f * U, 1.6f * U))
        }
        // La bajada del interruptor lleva otro aislador a media altura.
        val cm = Offset(xi, (y + s.interruptor.y) * 0.5f)
        val tm = s.tono(a, cm, true)
        drawCircle(tm.s(0.3f), 3.2f * U, cm + sa)
        drawCircle(tm.c(PORCELANA), 3.2f * U, cm)
        drawRect(tm.c(CABLE), Offset(xi - 1.2f * U, cm.y - 3.4f * U), Size(2.4f * U, 6.8f * U))
        drawCircle(tm.b(0.6f), 1f * U, cm - Offset(1.2f * U, 1.4f * U))
    }

    /** El interruptor de giro: el taco redondo de madera pintado con la pared, la caja de baquelita negra y su llave. */
    private fun DrawScope.interruptor(s: SitioLibretaUrss, a: AireUrss, luna: Float) {
        val U = s.U; val c = s.interruptor
        val t = s.tono(a, c, false, luna)
        val sa = if (a.oscuro) Offset(1f * U, 2f * U) else Offset(2.2f * U, 2.4f * U)
        drawCircle(t.s(0.3f), 12f * U, c + sa)
        drawCircle(t.c(mezcla(P.CAL_OSC, P.OLEO, 0.45f)), 12f * U, c)
        drawCircle(t.s(0.25f), 12f * U, c, style = Stroke(1f * U))
        drawCircle(t.s(0.3f), 8.4f * U, c + sa * 0.6f)
        drawCircle(t.c(P.NEGRO), 8.4f * U, c)
        drawCircle(t.c(mezcla(P.NEGRO, P.CAL, 0.12f)), 6.6f * U, c)
        drawArc(t.b(0.45f), 190f, 80f, false, Offset(c.x - 7.6f * U, c.y - 7.6f * U), Size(15.2f * U, 15.2f * U), style = Stroke(1.1f * U, cap = StrokeCap.Round))
        // La llave de giro: una barra ancha de lado a lado (un mando, no una aguja), con su lomo de luz.
        rotate(-30f, c) {
            drawRoundRect(t.s(0.4f), Offset(c.x - 7.6f * U + sa.x * 0.5f, c.y - 2.6f * U + sa.y * 0.5f), Size(15.2f * U, 5.2f * U), CornerRadius(2.4f * U))
            drawRoundRect(t.c(mezcla(P.NEGRO, P.CAL, 0.16f)), Offset(c.x - 7.6f * U, c.y - 2.6f * U), Size(15.2f * U, 5.2f * U), CornerRadius(2.4f * U))
            drawRect(t.b(0.55f), Offset(c.x - 6f * U, c.y - 1.6f * U), Size(12f * U, 0.9f * U))
        }
    }

    // ---------------------------------------------------------------- el aplique

    /** La campana de vidrio verde del aplique (la de la lámpara del Ideario y de la colgada de la biblioteca), con su boca en [yb]. */
    private fun campana(cx: Float, yb: Float, an: Float, alto: Float, U: Float): Path = Path().apply {
        val ya = yb - alto
        moveTo(cx - an, yb)
        cubicTo(cx - an * 0.98f, yb - alto * 0.4f, cx - an * 0.62f, ya + alto * 0.05f, cx - an * 0.24f, ya)
        lineTo(cx + an * 0.24f, ya)
        cubicTo(cx + an * 0.62f, ya + alto * 0.05f, cx + an * 0.98f, yb - alto * 0.4f, cx + an, yb)
        cubicTo(cx + an * 0.5f, yb + 2.4f * U, cx - an * 0.5f, yb + 2.4f * U, cx - an, yb)
        close()
    }

    /**
     * El aplique de pared: la roseta de latón, el brazo en cuello de cisne, el portalámparas de baquelita con su galería y la campana
     * de vidrio verde forrada de blanco, con la bombilla que asoma. De día, apagado, con su sombra en la pared; de noche, encendido
     * por dentro: verde en el vidrio, el borde cálido y la bombilla, lo más claro del cuadro.
     */
    private fun DrawScope.aplique(s: SitioLibretaUrss, a: AireUrss) {
        val U = s.U
        val r = s.roseta
        val bx = s.bombilla.x
        val yb = s.bombilla.y - 2f * U
        val an = 19f * U; val alto = 17f * U
        val ya = yb - alto
        val enc = a.oscuro
        val l = s.tono(a, Offset(bx, ya), false)
        val f = campana(bx, yb, an, alto, U)
        val brazo = Path().apply {
            moveTo(r.x, r.y)
            cubicTo(r.x - 16f * U, r.y - 1f * U, bx + 12f * U, r.y - 9f * U, bx + 2f * U, r.y - 2f * U)
            quadraticTo(bx, r.y + 1f * U, bx, ya - 9f * U)
        }
        // De día, la sombra del brazo y de la campana en la pared, abajo a la derecha.
        if (!enc) {
            val sa = Offset(7f * U, 6f * U)
            drawPath(corridoUrss(f, sa.x, sa.y), l.s(0.2f))
            translate(sa.x, sa.y) { drawPath(brazo, l.s(0.18f), style = Stroke(2.6f * U)) }
        }
        // La roseta de latón y el brazo.
        val lr = s.tono(a, r, false)
        drawCircle(lr.s(0.3f), 8f * U, r + Offset(1.4f * U, 1.8f * U))
        drawCircle(lr.c(P.LATON), 8f * U, r)
        drawCircle(lr.c(P.LATON_OSC), 8f * U, r, style = Stroke(1f * U))
        drawCircle(lr.c(mezcla(P.LATON, P.LATON_OSC, 0.4f)), 4.6f * U, r)
        drawArc(lr.b(0.6f), 200f, 70f, false, Offset(r.x - 6.6f * U, r.y - 6.6f * U), Size(13.2f * U, 13.2f * U), style = Stroke(1f * U, cap = StrokeCap.Round))
        drawPath(brazo, lr.c(P.LATON_OSC), style = Stroke(3f * U, cap = StrokeCap.Round))
        drawPath(brazo, lr.c(P.LATON), style = Stroke(2.1f * U, cap = StrokeCap.Round))
        translate(-0.5f * U, -0.6f * U) { drawPath(brazo, lr.b(0.55f), style = Stroke(0.7f * U, cap = StrokeCap.Round)) }
        // El portalámparas de baquelita y la galería de latón que abraza el cuello de la campana.
        val porta = Rect(bx - 4.4f * U, ya - 10f * U, bx + 4.4f * U, ya + 1f * U)
        drawRoundRect(l.c(P.NEGRO), porta.topLeft, porta.size, CornerRadius(1.6f * U))
        drawRect(l.b(0.5f), Offset(porta.left + 1.4f * U, porta.top + 1f * U), Size(1f * U, porta.height - 2f * U))
        val gal = Rect(bx - an * 0.32f, ya - 1.6f * U, bx + an * 0.32f, ya + 1.6f * U)
        drawRoundRect(l.c(P.LATON), gal.topLeft, gal.size, CornerRadius(1f * U))
        drawRect(l.b(0.6f), Offset(gal.left + 1f * U, gal.top), Size(gal.width - 2f * U, 0.8f * U))
        // La bombilla, que asoma por debajo del borde.
        val bc = s.bombilla
        if (enc) {
            mancha(bc, 22f * U, P.LLAMA.copy(alpha = 0.6f))
            drawOval(P.LLAMA, Offset(bc.x - 6.4f * U, bc.y - 4.6f * U), Size(12.8f * U, 8.4f * U))
            drawOval(Color(0xFFFFF7E2), Offset(bc.x - 4f * U, bc.y - 3.2f * U), Size(8f * U, 5.4f * U))
        } else {
            drawOval(l.c(mezcla(P.CARTULINA, P.OLEO, 0.2f)), Offset(bc.x - 5.6f * U, bc.y - 4.6f * U), Size(11.2f * U, 7.6f * U))
            drawOval(l.b(0.7f), Offset(bc.x - 3f * U, bc.y - 3.6f * U), Size(2.6f * U, 2.4f * U))
        }
        // La campana.
        if (!enc) {
            drawPath(f, l.c(P.VERDE))
            clipPath(f) {
                translate(-an * 0.75f, -0.5f * U) { drawPath(f, l.b(0.2f)) }
                translate(an * 0.65f, 0.3f * U) { drawPath(f, l.s(0.3f)) }
                translate(0f, alto * 0.62f) { drawPath(f, mezcla(P.VERDE, P.VERDE_LUZ, 0.45f).copy(alpha = 0.28f)) }
                drawPath(Path().apply { moveTo(bx - an * 0.84f, yb - alto * 0.3f); cubicTo(bx - an * 0.76f, yb - alto * 0.62f, bx - an * 0.56f, ya + alto * 0.12f, bx - an * 0.26f, ya + alto * 0.1f) },
                    l.b(0.8f), style = Stroke(1.6f * U, cap = StrokeCap.Round))
            }
        } else {
            drawPath(f, mezcla(P.VERDE, P.VERDE_LUZ, 0.55f))
            clipPath(f) {
                drawOval(P.VERDE_LUZ.copy(alpha = 0.5f), Offset(bx - an * 0.75f, yb - alto * 0.7f), Size(an * 1.5f, alto * 1.1f))
                drawOval(mezcla(P.VERDE_LUZ, P.LLAMA, 0.5f).copy(alpha = 0.55f), Offset(bx - an * 0.45f, yb - alto * 0.38f), Size(an * 0.9f, alto * 0.6f))
                drawRect(a.hondo.copy(alpha = 0.32f), Offset(bx - an, ya), Size(an * 2f, alto * 0.2f))
                drawRect(a.hondo.copy(alpha = 0.3f), Offset(bx - an, ya), Size(an * 0.3f, alto * 1.2f))
            }
        }
        // El filo del vidrio forrado de blanco; de noche, encendido.
        val filo = Path().apply { moveTo(bx - an, yb); cubicTo(bx - an * 0.5f, yb + 2.4f * U, bx + an * 0.5f, yb + 2.4f * U, bx + an, yb) }
        if (enc) drawPath(filo, Color(0xFFFFF4DA), style = Stroke(1.8f * U))
        else {
            drawPath(corridoUrss(filo, 0f, 1.2f * U), l.c(mezcla(P.VERDE, P.NEGRO, 0.3f)), style = Stroke(1.2f * U))
            drawPath(filo, l.c(mezcla(P.CARTULINA, P.VERDE, 0.12f)), style = Stroke(2f * U))
        }
    }

    // ---------------------------------------------------------------- el atril

    /**
     * La tabla del atril de contrachapado de abedul, detrás del cuaderno: la cara barnizada, las capas en el canto de arriba y en el
     * de la izquierda (el atril está girado: se ve desde ahí), su sombra en la pared y, por ese costado, el puntal de chapa que baja
     * a su cremallera.
     */
    private fun DrawScope.atril(s: SitioLibretaUrss, a: AireUrss, luna: Float) {
        val U = s.U; val u = density
        val r = s.tabla
        val t = s.tono(a, r.center, false, luna)
        // La sombra en la pared: de día abajo a la derecha; de noche, la del aplique, a la izquierda (en el paño de la luna, apenas:
        // la luna sigue dando ahí).
        val sa = if (a.oscuro) Offset(-9f * U, 5f * U) else Offset(10f * U, 6f * U)
        if (luna < 0.5f) {
            val o = Offset(r.left + sa.x, r.top + sa.y); val z = Size(r.width, r.bottom - r.top - sa.y)
            if (a.oscuro) {
                val pp = s.panoPared(0f)
                clipPath(pp, ClipOp.Difference) { drawRect(t.s(0.4f), o, z) }
                clipPath(pp) { drawRect(t.s(0.12f), o, z) }
            } else drawRect(t.s(0.22f), o, z)
        }
        // El puntal y su cremallera, por el costado izquierdo, detrás.
        val p0 = Offset(r.left + 3f * U, r.top + 30f * U)
        val p1 = Offset(r.left - 15f * U, 198f * U)
        val tp = s.tono(a, p1, false, luna)
        drawLine(tp.s(0.3f), p0 + Offset(1.5f * U, 1.5f * U), p1 + Offset(1.5f * U, 1f * U), 2.4f * U)
        drawLine(tp.c(P.ACERO_OSC), p0, p1, 2.6f * U, StrokeCap.Round)
        drawLine(if (a.oscuro) tp.frio(0.8f) else tp.c(P.ACERO_LUZ), p0 + Offset(-0.6f * U, 0f), p1 + Offset(-0.6f * U, 0f), 0.8f * U)
        val dientes = Path().apply {
            moveTo(r.left - 4f * U, 199f * U)
            var x = r.left - 4f * U; var k = 0
            while (x > r.left - 28f * U) { x -= 2.2f * U; lineTo(x, if (k % 2 == 0) 196.4f * U else 198.6f * U); k++ }
            lineTo(x, 199.5f * U); lineTo(r.left - 4f * U, 199.5f * U); close()
        }
        drawPath(dientes, tp.c(P.ACERO))
        drawLine(tp.b(0.5f), Offset(r.left - 28f * U, 196.6f * U), Offset(r.left - 4f * U, 196.6f * U), 0.5f * u)
        // La cara, con la luz a lo ancho y la veta suave del abedul.
        val xs = List(9) { j -> r.left + r.width * j / 8f }
        drawRect(Brush.horizontalGradient(xs.map { s.tono(a, Offset(it, r.center.y), false, luna).c(CONTRA) }, r.left, r.right), r.topLeft, r.size)
        drawRect(TexturasUrss.vetaV(u), r.topLeft, r.size, alpha = 0.28f)
        drawRect(Brush.verticalGradient(listOf(t.b(0.18f), Color.Transparent), r.top, r.top + 20f * U), r.topLeft, Size(r.width, 20f * U))
        drawRect(t.s(0.25f), Offset(r.left, r.bottom - 8f * U), Size(r.width, 8f * U))
        // Las capas: en el canto de arriba (la tabla se recuesta) y en el de la izquierda (de día, a la luz; de noche, a la luna).
        val capa = t.c(CONTRA_CAPA)
        val arriba = Rect(r.left - 2.4f * U, r.top - 2.6f * U, r.right, r.top)
        drawRect(t.c(mezcla(CONTRA, Color.White, 0.18f)), arriba.topLeft, arriba.size)
        for (k in 1..2) drawLine(capa.copy(alpha = 0.7f), Offset(arriba.left, arriba.top + arriba.height * k / 3f), Offset(arriba.right, arriba.top + arriba.height * k / 3f), 0.5f * u)
        val izq = Rect(r.left - 2.6f * U, r.top - 2.6f * U, r.left, r.bottom)
        val ti = s.tono(a, izq.center, false, if (a.oscuro) maxOf(luna, 0.5f) else 0f)
        drawRect(ti.c(mezcla(CONTRA, Color.White, 0.1f)), izq.topLeft, izq.size)
        for (k in 1..2) drawLine(ti.c(CONTRA_CAPA).copy(alpha = 0.7f), Offset(izq.left + izq.width * k / 3f, izq.top), Offset(izq.left + izq.width * k / 3f, izq.bottom), 0.5f * u)
        // Los filos: de día, arriba con luz; de noche, el cálido del aplique a la derecha y el frío de la luna en el canto izquierdo.
        drawLine(if (a.oscuro) ti.frio(0.7f) else t.b(0.6f), Offset(izq.left, izq.top), Offset(izq.left, izq.bottom - 6f * U), 1f * u)
        drawLine(t.b(0.45f), Offset(r.left - 2.4f * U, r.top - 2.6f * U), Offset(r.right, r.top - 2.6f * U), 0.8f * u)
        if (a.oscuro) drawLine(s.tono(a, Offset(r.right, r.top + 30f * U)).filo(0.8f), Offset(r.right, r.top), Offset(r.right, r.bottom - 4f * U), 1f * u)
        drawLine(t.s(0.35f), Offset(r.left, r.top), Offset(r.right, r.top), 0.6f * u)
        // La sombra del listón y del pie en el tablero, a la derecha (de día) o a la izquierda (de noche).
        if (luna < 0.5f) {
            val l0 = s.liston
            val sm = if (a.oscuro) poligonoUrss(listOf(Offset(l0.left, l0.bottom), Offset(l0.left - 16f * U, l0.bottom + 2f * U), Offset(l0.left - 10f * U, l0.bottom + 4.5f * U), Offset(l0.right, l0.bottom + 3f * U), Offset(l0.right, l0.bottom)))
                else poligonoUrss(listOf(Offset(l0.left, l0.bottom), Offset(l0.right, l0.bottom), Offset(l0.right + 24f * U, l0.bottom + 2f * U), Offset(l0.right + 18f * U, l0.bottom + 4.5f * U), Offset(l0.left + 4f * U, l0.bottom + 3f * U)))
            drawPath(sm, t.s(if (a.oscuro) 0.5f else 0.3f))
        }
    }

    // ---------------------------------------------------------------- la mesa

    /**
     * La mesa de lectura de roble barnizado: el tablero visto un poco desde arriba (con su veta y el charco del aplique de noche), el
     * canto con su filete, el faldón con el cajón (el portaetiquetas de latón con su tarjeta en blanco y el tirador de concha, como
     * los del fichero del Ideario), las patas en los extremos y, debajo, la pared en sombra y el parquet en espiga.
     */
    private fun DrawScope.mesa(s: SitioLibretaUrss, a: AireUrss) {
        val w = s.w; val U = s.U; val u = density
        val x0 = s.mesaIzq; val x1 = s.mesaDer
        // Debajo: la sombra de la mesa en la pared y el parquet.
        drawRect(Brush.verticalGradient(listOf(a.sombra(if (a.oscuro) 0.75f else 0.5f), a.sombra(if (a.oscuro) 0.55f else 0.3f)), s.faldon, s.suelo), Offset(x0, s.faldon - 1f), Size(x1 - x0, s.suelo - s.faldon + 1f))
        campo(s, a, Rect(0f, s.suelo, w, s.h), P.PARQUET, false, 0f, 9, frio = 1f)
        drawRect(TexturasUrss.parquet(u, 15f * U), Offset(0f, s.suelo), Size(w, s.h - s.suelo), alpha = if (a.oscuro) 0.5f else 0.85f)
        drawRect(a.sombra(if (a.oscuro) 0.6f else 0.42f), Offset(x0 + 6f * U, s.suelo), Size(x1 - x0 - 12f * U, s.h - s.suelo))
        drawRect(a.sombra(0.5f), Offset(0f, s.suelo), Size(w, 1.2f * U))
        // Las patas, en los extremos (con un teléfono angosto quedan fuera).
        listOf(x0 + 5f * U, x1 - 5f * U - s.pata).forEach { px ->
            if (px + s.pata < 0f || px > w) return@forEach
            val pr = Rect(px, s.canto, px + s.pata, s.h)
            val tp = s.tono(a, pr.center, false, frioMesa(s, a, pr.center))
            drawRect(Brush.horizontalGradient(listOf(tp.c(P.ROBLE_LUZ), tp.c(P.ROBLE), tp.c(P.ROBLE_OSC)), pr.left, pr.right), pr.topLeft, pr.size)
            drawRect(TexturasUrss.vetaV(u), pr.topLeft, pr.size, alpha = 0.5f)
            drawLine(tp.b(0.5f), Offset(pr.left + 0.6f * u, pr.top), Offset(pr.left + 0.6f * u, pr.bottom), 0.9f * u)
            drawRect(a.sombra(0.4f), Offset(pr.left, s.faldon), Size(pr.width, 3f * U))
        }
        // El tablero, el canto y el faldón, con la luz de cada sitio (de noche, el frío de la luna a la izquierda).
        campo(s, a, Rect(x0, s.mesa, x1, s.frente), mezcla(P.ROBLE, P.ROBLE_LUZ, 0.25f), false, 0f, 17, frio = 1f)
        drawRect(TexturasUrss.vetaH(u), Offset(x0, s.mesa), Size(x1 - x0, s.frente - s.mesa), alpha = 0.55f)
        // De noche, el paño de la luna en el tablero, que sigue al de la pared quebrado en la arista, hasta el listón del atril.
        if (a.oscuro) SitioLibretaUrss.PASOS_LUNA.forEach { (e, l) ->
            val r = Rect(maxOf(x0, 0f), s.mesa, s.liston.left, s.frente)
            clipPath(s.panoMesa(e * U * 0.6f)) {
                campo(s, a, r, mezcla(P.ROBLE, P.ROBLE_LUZ, 0.25f), false, l, 9)
                drawRect(TexturasUrss.vetaH(u), r.topLeft, r.size, alpha = 0.7f)
            }
        }
        drawRect(a.sombra(if (a.oscuro) 0.5f else 0.35f), Offset(x0, s.mesa), Size(x1 - x0, 1.6f * U))
        campo(s, a, Rect(x0, s.frente, x1, s.canto), P.ROBLE_OSC, false, 0f, 13, frio = 1f)
        drawRect(TexturasUrss.vetaH(u), Offset(x0, s.frente), Size(x1 - x0, s.canto - s.frente), alpha = 0.4f)
        drawRect(Brush.horizontalGradient(List(9) { j -> s.tono(a, Offset(x0 + (x1 - x0) * j / 8f, s.frente), false, frioMesa(s, a, Offset(x0 + (x1 - x0) * j / 8f, s.frente))).b(0.55f) }, x0, x1),
            Offset(x0, s.frente), Size(x1 - x0, 1f * U))
        if (a.oscuro) drawRect(Brush.horizontalGradient(listOf(P.LUNA.copy(alpha = 0.28f), P.LUNA.copy(alpha = 0f)), 0f, s.cx), Offset(x0, s.frente + 1f * U), Size(s.cx - x0, 0.8f * U))
        val fx0 = x0 + 4f * U; val fx1 = x1 - 4f * U
        campo(s, a, Rect(fx0, s.canto, fx1, s.faldon), mezcla(P.ROBLE, P.ROBLE_OSC, 0.35f), false, 0f, 13, frio = 1f)
        drawRect(TexturasUrss.vetaH(u), Offset(fx0, s.canto), Size(fx1 - fx0, s.faldon - s.canto), alpha = 0.45f)
        drawRect(a.sombra(if (a.oscuro) 0.45f else 0.3f), Offset(fx0, s.canto), Size(fx1 - fx0, 2.4f * U))
        drawRect(a.sombra(0.35f), Offset(fx0, s.faldon - 1.2f * U), Size(fx1 - fx0, 1.2f * U))
        // El cajón, bajo el cuaderno.
        val cj = Rect(s.tapa.left - 2f * U, s.canto + 4f * U, s.tapa.right + 8f * U, s.faldon - 4f * U)
        val tc = s.tono(a, cj.center, false, frioMesa(s, a, cj.center))
        drawRect(Brush.horizontalGradient(List(7) { j -> s.tono(a, Offset(cj.left + cj.width * j / 6f, cj.center.y), false, frioMesa(s, a, Offset(cj.left + cj.width * j / 6f, cj.center.y))).c(mezcla(P.ROBLE, P.ROBLE_LUZ, 0.2f)) }, cj.left, cj.right), cj.topLeft, cj.size)
        drawRect(TexturasUrss.vetaH(u), cj.topLeft, cj.size, alpha = 0.4f)
        drawRect(tc.s(0.55f), cj.topLeft, cj.size, style = Stroke(1f * U))
        drawLine(tc.b(0.5f), Offset(cj.left + 1f * U, cj.top + 1.2f * U), Offset(cj.right - 1f * U, cj.top + 1.2f * U), 0.8f * u)
        // El portaetiquetas de latón con su tarjeta en blanco, y el tirador de concha.
        val pe = Rect(cj.center.x - 13f * U, cj.top + 3.6f * U, cj.center.x + 13f * U, cj.top + 11.6f * U)
        drawRect(tc.s(0.35f), pe.topLeft + Offset(0.8f * U, 1f * U), pe.size)
        drawRect(tc.c(P.LATON), pe.topLeft, pe.size)
        drawRect(tc.c(mezcla(P.CARTULINA_OSC, P.CARTON, 0.2f)), Offset(pe.left + 2f * U, pe.top + 1.6f * U), Size(pe.width - 4f * U, pe.height - 2.6f * U))
        drawLine(tc.b(0.6f), Offset(pe.left, pe.top + 0.5f * U), Offset(pe.right, pe.top + 0.5f * U), 0.8f * u)
        drawCircle(tc.c(P.LATON_OSC), 0.8f * U, Offset(pe.left + 1f * U, pe.center.y)); drawCircle(tc.c(P.LATON_OSC), 0.8f * U, Offset(pe.right - 1f * U, pe.center.y))
        val ti = Rect(cj.center.x - 8f * U, cj.top + 14f * U, cj.center.x + 8f * U, cj.top + 21f * U)
        drawArc(tc.s(0.4f), 0f, 180f, true, Offset(ti.left + 0.8f * U, ti.top - ti.height + 1f * U), Size(ti.width, ti.height * 2f))
        drawArc(tc.c(P.LATON), 0f, 180f, true, Offset(ti.left, ti.top - ti.height), Size(ti.width, ti.height * 2f))
        drawArc(tc.c(P.LATON_OSC), 20f, 140f, false, Offset(ti.left + 2f * U, ti.top - ti.height + 2f * U), Size(ti.width - 4f * U, ti.height * 2f - 4f * U), style = Stroke(1.2f * U))
        drawLine(tc.b(0.6f), Offset(ti.left, ti.top), Offset(ti.right, ti.top), 0.9f * u)
    }

    // ---------------------------------------------------------------- el frasco de tinta y la estilográfica

    /** El frasco de tinta violeta: el vidrio cuadrado con la tinta honda dentro, la etiqueta en blanco y el tapón de baquelita. */
    private fun DrawScope.tintero(s: SitioLibretaUrss, a: AireUrss) {
        val U = s.U; val u = density
        val c = s.tintero
        val t = s.tono(a, c - Offset(0f, 10f * U), false)
        val hacia = s.hacia(a, c)
        val an = 8.6f * U; val alto = 16f * U
        val sa = if (a.oscuro) Offset(-10f * U, 0f) else Offset(9f * U, 0f)
        drawOval(t.s(if (a.oscuro) 0.32f else 0.3f), Offset(c.x - an + minOf(0f, sa.x) - 2f * U, c.y - 2.4f * U), Size(an * 2f + kotlin.math.abs(sa.x) + 4f * U, 4.8f * U))
        val cuerpo = Path().apply {
            moveTo(c.x - an, c.y); lineTo(c.x - an, c.y - alto + 3f * U)
            quadraticTo(c.x - an, c.y - alto, c.x - an + 3f * U, c.y - alto)
            lineTo(c.x - 4.2f * U, c.y - alto - 1.5f * U); lineTo(c.x + 4.2f * U, c.y - alto - 1.5f * U)
            lineTo(c.x + an - 3f * U, c.y - alto); quadraticTo(c.x + an, c.y - alto, c.x + an, c.y - alto + 3f * U)
            lineTo(c.x + an, c.y); close()
        }
        drawPath(cuerpo, t.c(mezcla(TINTA, VidrioLibretaUrss.VIDRIO, 0.12f)))
        clipPath(cuerpo) {
            drawRect(t.c(mezcla(VidrioLibretaUrss.VIDRIO, P.OLEO, 0.4f)), Offset(c.x - an, c.y - alto - 2f * U), Size(an * 2f, 5f * U))
            val hs = if (hacia < 0f) c.x + an * 0.4f else c.x - an
            drawRect(t.s(0.35f), Offset(hs, c.y - alto - 2f * U), Size(an * 0.6f, alto + 2f * U))
            drawRect(t.c(mezcla(TINTA, Color.White, 0.25f)), Offset(c.x - an, c.y - 1.6f * U), Size(an * 2f, 1.6f * U))
        }
        // La etiqueta de papel, en blanco, con una raya violeta.
        val et = Rect(c.x - an + 2.2f * U, c.y - alto + 5f * U, c.x + an - 2.2f * U, c.y - 3.4f * U)
        drawRect(t.c(P.CARTULINA_OSC), et.topLeft, et.size)
        drawLine(t.c(P.VIOLETA), Offset(et.left + 1.4f * U, et.top + 2.4f * U), Offset(et.right - 1.4f * U, et.top + 2.4f * U), 1.1f * U)
        drawRect(t.s(0.2f), Offset(et.left, et.bottom - 1.6f * U), Size(et.width, 1.6f * U))
        val bx = if (hacia < 0f) c.x - an + 1.6f * U else c.x + an - 2.6f * U
        drawRect(t.b(0.8f), Offset(bx, c.y - alto + 2.4f * U), Size(1f * U, alto - 4f * U))
        if (a.oscuro) drawLine(s.tono(a, c + Offset(an, -8f * U)).filo(0.9f), Offset(c.x + an, c.y - alto + 3f * U), Offset(c.x + an, c.y - 1f * U), 1f * U)
        // El tapón de baquelita, con sus estrías.
        val tp = Rect(c.x - 5.4f * U, c.y - alto - 8.6f * U, c.x + 5.4f * U, c.y - alto - 1.2f * U)
        drawRoundRect(t.c(P.NEGRO), tp.topLeft, tp.size, CornerRadius(1.2f * U))
        for (k in 1..5) drawLine(t.c(mezcla(P.NEGRO, P.CAL, 0.18f)), Offset(tp.left + tp.width * k / 6f, tp.top + 1f * U), Offset(tp.left + tp.width * k / 6f, tp.bottom - 1f * U), 0.5f * u)
        drawLine(t.b(0.5f), Offset(tp.left + 1f * U, tp.top + 0.6f * U), Offset(tp.right - 1f * U, tp.top + 0.6f * U), 0.7f * u)
    }

    /** La estilográfica, tumbada en diagonal en el tablero: el celuloide, la capucha con su clip y su anillo dorados, y la plumilla. */
    private fun DrawScope.pluma(s: SitioLibretaUrss, a: AireUrss) {
        val U = s.U
        val p0 = Offset(s.tintero.x + 13f * U, 206f * U)
        val ang = -9f
        val largo = 62f * U
        val t = s.tono(a, p0 + Offset(30f * U, -4f * U), false)
        rotate(ang, p0) {
            val y = p0.y
            // La sombra, la plumilla (a la izquierda, hacia el cuaderno), el cuerpo, la capucha.
            drawRoundRect(t.s(if (a.oscuro) 0.45f else 0.3f), Offset(p0.x + 1f * U, y - 1.2f * U), Size(largo, 4.4f * U), CornerRadius(2f * U))
            drawPath(poligonoUrss(Offset(p0.x - 8f * U, y - 0.2f * U), Offset(p0.x + 1f * U, y - 1.9f * U), Offset(p0.x + 1f * U, y + 1.5f * U)), t.c(P.METAL))
            drawLine(t.c(P.ACERO_OSC), Offset(p0.x - 6f * U, y - 0.2f * U), Offset(p0.x + 0.6f * U, y - 0.2f * U), 0.4f * U)
            drawRoundRect(t.c(P.NEGRO), Offset(p0.x, y - 1.8f * U), Size(9f * U, 3.6f * U), CornerRadius(1.4f * U))
            val cuerpo = Rect(p0.x + 8f * U, y - 2.1f * U, p0.x + largo - 22f * U, y + 2.1f * U)
            drawRoundRect(Brush.verticalGradient(listOf(t.c(mezcla(CELULOIDE, Color.White, 0.2f)), t.c(CELULOIDE), t.c(mezcla(CELULOIDE, P.NEGRO, 0.4f))), cuerpo.top, cuerpo.bottom), cuerpo.topLeft, cuerpo.size, CornerRadius(1.8f * U))
            val cap = Rect(p0.x + largo - 23f * U, y - 2.4f * U, p0.x + largo, y + 2.4f * U)
            drawRoundRect(Brush.verticalGradient(listOf(t.c(mezcla(CELULOIDE, Color.White, 0.2f)), t.c(CELULOIDE), t.c(mezcla(CELULOIDE, P.NEGRO, 0.4f))), cap.top, cap.bottom), cap.topLeft, cap.size, CornerRadius(2.2f * U))
            drawRect(t.c(P.LATON), Offset(cap.left + 1.2f * U, cap.top), Size(1.6f * U, cap.height))
            drawRoundRect(t.c(P.LATON), Offset(cap.left + 5f * U, cap.top - 0.8f * U), Size(15f * U, 1.4f * U), CornerRadius(0.7f * U))
            drawLine(t.b(0.6f), Offset(cuerpo.left + 1f * U, cuerpo.top + 0.8f * U), Offset(cap.right - 2f * U, cap.top + 1f * U), 0.6f * U)
            if (a.oscuro) drawLine(t.filo(0.8f), Offset(cuerpo.left + 1f * U, cuerpo.top + 0.4f * U), Offset(cap.right - 2f * U, cap.top + 0.5f * U), 0.6f * U)
        }
    }
}
