package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import io.github.ruddy2003.vestigium.ui.biblioteca.TintaLibretaMongol as T
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.LUZ_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas
import kotlin.math.floor

/**
 * El rincón de la libreta de Mongol: la pared de la ger (el fieltro crema con el khana, la cuerda de crin y las varas pintadas
 * del techo), lo colgado (el látigo de montar y el rollo de cuerda de crin), el suelo de fieltro con la alfombra roja acolchada
 * y la mesa baja pintada.
 */
internal object RinconLibretaMongol {

    // ---------------------------------------------------------------- la pared

    fun DrawScope.pared(s: SitioLibretaMongol, l: LuzLibretaMongol) {
        val U = s.U
        val w = s.w
        // El fieltro crema, más hondo hacia abajo y hacia la derecha (de día) o lejos de la lámpara (de noche).
        drawRect(l.aLoAncho(0f, w, s.mancha.y + 20f * U, T.FIELTRO), Offset(0f, s.techo), Size(w, s.pieMuro - s.techo))
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, l.sombra(if (l.oscuro) 0.3f else 0.16f)), s.mancha.y, s.pieMuro),
            Offset(0f, s.mancha.y), Size(w, s.pieMuro - s.mancha.y))
        if (!l.oscuro) drawRect(Brush.horizontalGradient(listOf(Color.Transparent, l.sombra(0.13f)), w * 0.3f, w), Offset(0f, s.techo), Size(w, s.pieMuro - s.techo))
        pinceladas(Rect(0f, s.techo, w, s.pieMuro), l.t(T.FIELTRO_OSC, Offset(w * 0.6f, 120f * U)), 911, 26, U, 0.16f)
        // La mancha del toono (de día el sol, de noche la luna) y, de noche, el charco de la lámpara: pintan el fieltro.
        manchaEnPared(s, l, T.FIELTRO)
        if (l.oscuro) drawRect(l.charco(T.FIELTRO, 165f * U), Offset(0f, s.techo), Size(w, s.pieMuro - s.techo))
        khana(s, l)
        if (!l.oscuro) sombraDelRollo(s, l)
        techo(s, l)
        // La sombra del pie de la pared, donde el fieltro toca el suelo.
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, l.sombra(0.22f)), s.pieMuro - 14f * U, s.pieMuro), Offset(0f, s.pieMuro - 14f * U), Size(w, 14f * U))
    }

    /** La mancha del toono en la pared: un óvalo alto y blando, del material alumbrado; se apaga hacia fuera. */
    private fun DrawScope.manchaEnPared(s: SitioLibretaMongol, l: LuzLibretaMongol, material: Color) {
        val U = s.U
        val c = s.mancha
        val r = (if (l.oscuro) 72f else 92f) * U
        clipRect(0f, s.techo, s.w, s.pieMuro) {
            withTransform({ scale(1f, 1.3f, c); rotate(-12f, c) }) { drawCircle(l.manchaToono(material, c, r, if (l.oscuro) 0.6f else 1.15f), r, c) }
        }
    }

    /**
     * De día, la sombra blanda del rollo en la pared de detrás (la luz baja del toono, arriba a la izquierda): cae a la derecha y
     * abajo, una sola, hecha de copias corridas solo hacia ese lado; la corta el tablero.
     */
    private fun DrawScope.sombraDelRollo(s: SitioLibretaMongol, l: LuzLibretaMongol) {
        val U = s.U
        val r = s.radio; val rx = 0.36f * r
        val fondo = s.mesaArriba - 0.5f * s.mesaHondo * U
        clipRect(0f, s.cuerda1, s.w, fondo) {
            for (i in 0 until 3) {
                val d = Offset((12f + 5f * i) * U, (8f + 3.5f * i) * U)
                drawRoundRect(l.sombra(0.07f), Offset(s.rolloIzq - rx + d.x, s.yc - r + d.y), Size(s.rolloDer - s.rolloIzq + 2 * rx, 2 * r),
                    androidx.compose.ui.geometry.CornerRadius(rx, r))
            }
        }
    }

    /** Cuánto de la mancha del toono cae en [p] (0 fuera, 1 en su centro), para teñir los listones que pasan por ella. */
    private fun enMancha(s: SitioLibretaMongol, p: Offset): Float {
        val dx = (p.x - s.mancha.x) / (92f * s.U); val dy = (p.y - s.mancha.y) / (120f * s.U)
        val d = dx * dx + dy * dy
        return if (d >= 1f) 0f else (1f - d) * (1f - d)
    }

    /**
     * El enrejado del khana: los listones rojizos en rombos, cada uno con su sombra en el fieltro, su canto a la luz y su color
     * según la luz de cada tramo; en cada cruce, una vuelta de cuero crudo.
     */
    private fun DrawScope.khana(s: SitioLibretaMongol, l: LuzLibretaMongol) {
        val U = s.U
        val w = s.w
        val top = s.cuerda1; val bot = s.pieMuro
        val alto = bot - top
        val lw = s.liston
        val sx = if (l.oscuro) -1.9f * U else 2.3f * U
        val sy = 2.4f * U
        val tramo = 24f * U
        clipRect(0f, top, w, bot) {
            for (capa in 0..1) {
                var x = -alto
                var j = 0
                while (x < w + alto) {
                    val ini = Offset(x, top)
                    val fin = if (capa == 0) Offset(x + alto, bot) else Offset(x - alto, bot)
                    val largo = (fin - ini).getDistance()
                    val n = (largo / tramo).toInt().coerceAtLeast(1)
                    val col = mezcla(mezcla(T.KHANA, T.FIELTRO, 0.14f), T.ALERCE, 0.28f * azar(930 + capa, j))
                    for (i in 0 until n) {
                        val a = ini + (fin - ini) * (i / n.toFloat())
                        val b = ini + (fin - ini) * ((i + 1) / n.toFloat())
                        val m = (a + b) / 2f
                        if (m.x < -lw || m.x > w + lw) continue
                        val luz = enMancha(s, m)
                        val c = if (luz > 0f) mezcla(l.t(col, m), l.alumbrado(col, m), luz) else l.t(col, m)
                        drawLine(l.sombra(0.18f + 0.1f * luz), a + Offset(sx, sy), b + Offset(sx, sy), lw, StrokeCap.Butt)
                        drawLine(c, a, b, lw, StrokeCap.Butt)
                        // El canto que mira a la luz: de día, arriba a la izquierda; de noche, a la lámpara o a la luna.
                        val filo = if (l.oscuro) (if (m.x > s.llama.x - 160f * U) l.filo(0.6f, m) else l.helado(0.5f, m)) else l.helado(0.35f + 0.4f * luz, m)
                        val off = if (capa == 1) Offset(-lw * 0.3f, -lw * 0.1f) else Offset(lw * 0.3f, -lw * 0.1f)
                        drawLine(filo, a + off, b + off, lw * 0.26f, StrokeCap.Butt)
                    }
                    x += s.paso; j++
                }
            }
            // Las ataduras: los listones se cruzan cada medio paso a lo alto; una vuelta de cuero crudo en cada cruce.
            var m = 1
            while (top + m * s.paso / 2 < bot + s.paso) {
                val y = top + m * s.paso / 2
                val x0 = -alto + m * s.paso / 2
                var x = x0 - s.paso * floor((x0 + s.paso) / s.paso)
                m++
                while (x < w + s.paso) {
                    val p = Offset(x, y)
                    if (x > -lw && x < w + lw) {
                        val c = mezcla(l.t(T.CRUDO, p), l.alumbrado(T.CRUDO, p), enMancha(s, p))
                        drawOval(l.sombra(0.26f), Offset(p.x - lw * 0.62f + sx * 0.5f, p.y - lw * 0.45f + sy * 0.5f), Size(lw * 1.6f, lw * 1.25f))
                        drawOval(c, Offset(p.x - lw * 0.8f, p.y - lw * 0.62f), Size(lw * 1.6f, lw * 1.25f))
                        drawLine(l.t(mezcla(T.CUERO, T.CRUDO, 0.4f), p), Offset(p.x - lw * 0.55f, p.y - lw * 0.35f), Offset(p.x + lw * 0.5f, p.y + lw * 0.35f), 0.8f * U)
                    }
                    x += s.paso
                }
            }
        }
    }

    /** La cubierta de fieltro del techo con las varas pintadas que suben al toono, sobre la cuerda de crin que ciñe el khana. */
    private fun DrawScope.techo(s: SitioLibretaMongol, l: LuzLibretaMongol) {
        val U = s.U
        val w = s.w
        drawRect(l.aLoAncho(0f, w, s.techo * 0.5f, T.TECHO), Offset.Zero, Size(w, s.cuerda1))
        pinceladas(Rect(0f, 0f, w, s.techo), l.t(T.FIELTRO_OSC, Offset(w * 0.5f, 10f * U)), 912, 14, U, 0.16f)
        if (!l.oscuro) drawRect(Brush.horizontalGradient(listOf(l.alumbrado(T.TECHO, s.mancha).copy(alpha = 0.6f), Color.Transparent), 0f, w * 0.6f), Offset.Zero, Size(w * 0.6f, s.techo))
        else drawRect(l.charco(T.TECHO, 150f * U), Offset.Zero, Size(w, s.techo))
        // Las varas (uni): madera pintada de rojizo, con la punta bermellón, una franja de añil y un filete de oro.
        val fuga = Offset(w * 0.42f, -960f * U)
        var xv = -8f * U; var iv = 0
        while (xv < w + 12f * U) {
            val pie = Offset(xv, s.cuerda0 + 1f * U)
            val dir = (fuga - pie) / (fuga - pie).getDistance()
            val arriba = pie + dir * (s.techo * 1.5f)
            val gv = 6f * U
            val p = Offset(xv, s.techo * 0.5f)
            drawLine(l.sombra(0.3f), pie + Offset(gv * 0.55f, 0f), arriba + Offset(gv * 0.55f, 0f), gv * 0.8f)
            drawLine(l.t(T.KHANA, p), pie, arriba, gv)
            drawLine(l.t(T.BERMELLON, p), pie, pie + dir * (s.techo * 0.22f), gv)
            drawLine(l.t(mezcla(T.ANIL, T.FUNDA_LUZ, 0.4f), p), pie + dir * (s.techo * 0.34f), pie + dir * (s.techo * 0.45f), gv)
            drawLine(l.t(T.ORO, p), pie + dir * (s.techo * 0.47f), pie + dir * (s.techo * 0.51f), gv)
            val filo = if (l.oscuro) l.filo(0.5f, p) else l.helado(0.45f, p)
            drawLine(filo, pie + Offset(-gv * 0.3f, 0f), arriba + Offset(-gv * 0.3f, 0f), gv * 0.22f)
            xv += (27f + 5f * azar(913, iv)) * U; iv++
        }
        // La cuerda de crin, torcida, que ciñe la cabeza del khana.
        val pc = Offset(w * 0.5f, s.cuerda0)
        drawRect(l.sombra(0.3f), Offset(0f, s.cuerda1), Size(w, 2.2f * U))
        drawRect(l.aLoAncho(0f, w, s.cuerda0, T.CRIN), Offset(0f, s.cuerda0), Size(w, s.cuerda1 - s.cuerda0))
        val torcida = Path()
        var xc = 0f
        while (xc < w) { torcida.moveTo(xc, s.cuerda1); torcida.lineTo(xc + 4.4f * U, s.cuerda0); xc += 4f * U }
        drawPath(torcida, l.t(T.CRIN_LUZ, pc), style = Stroke(1.3f * U))
        if (l.oscuro) drawRect(l.charco(T.CRIN_LUZ, 120f * U), Offset(0f, s.cuerda0), Size(w, s.cuerda1 - s.cuerda0))
    }

    // ---------------------------------------------------------------- lo colgado

    /** El látigo de montar colgado del khana a la izquierda (cruza en diagonal) y el rollo de cuerda de crin a la derecha. */
    fun DrawScope.colgado(s: SitioLibretaMongol, l: LuzLibretaMongol) {
        latigo(s, l)
        cuerda(s, l)
    }

    private fun DrawScope.latigo(s: SitioLibretaMongol, l: LuzLibretaMongol) {
        val U = s.U
        val clavo = s.clavoLatigo
        // El mango de alerce cuelga de su lazo de cuero, ladeado; de su punta baja la tralla trenzada hasta salir por el borde.
        val m0 = clavo + Offset(2f * U, 9f * U)
        val m1 = m0 + Offset(13f * U, 50f * U)
        val tralla = Path().apply {
            moveTo(m1.x, m1.y)
            cubicTo(m1.x + 6f * U, m1.y + 30f * U, m1.x - 14f * U, m1.y + 44f * U, m1.x - 30f * U, m1.y + 58f * U)
            cubicTo(m1.x - 38f * U, m1.y + 64f * U, m1.x - 46f * U, m1.y + 62f * U, m1.x - 58f * U, m1.y + 78f * U)
        }
        val sx = if (l.oscuro) -1.6f * U else 3f * U
        val sy = 3.2f * U
        // Su sombra en el fieltro, una sola y blanda.
        translate(sx, sy) {
            drawLine(l.sombra(0.2f), m0, m1, 5f * U, StrokeCap.Round)
            drawPath(tralla, l.sombra(0.16f), style = Stroke(3.4f * U, cap = StrokeCap.Round))
        }
        // El lazo de cuero del clavo.
        drawLine(l.t(T.CUERO, clavo), clavo, m0 + Offset(-2f * U, 0f), 1.4f * U, StrokeCap.Round)
        drawLine(l.t(T.CUERO, clavo), clavo, m0 + Offset(2.5f * U, 1f * U), 1.4f * U, StrokeCap.Round)
        drawCircle(l.t(T.HIERRO, clavo), 1.9f * U, clavo)
        drawCircle(l.helado(0.6f, clavo), 0.7f * U, clavo - Offset(0.5f * U, 0.5f * U))
        // La tralla de cuero trenzado: su cuerpo, el trenzado en espiga y su filo.
        drawPath(tralla, l.t(T.CUERO, m1), style = Stroke(2.4f * U, cap = StrokeCap.Round))
        drawPath(tralla, l.t(T.CUERO_LUZ, m1).copy(alpha = 0.5f), style = Stroke(1.1f * U, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.6f * U, 1.4f * U))))
        // El mango: alerce torneado, con sus dos anillos de cuero y el remate pintado de bermellón.
        val mp = (m0 + m1) / 2f
        drawLine(l.t(T.ALERCE, mp, cuerpo = 0.2f), m0, m1, 4.6f * U, StrokeCap.Round)
        drawLine(l.helado(0.55f, mp), m0 + Offset(-1.3f * U, 0.3f * U), m1 + Offset(-1.3f * U, 0.3f * U), 1f * U, StrokeCap.Round)
        listOf(0.3f, 0.62f).forEach { f ->
            val a = m0 + (m1 - m0) * f
            drawLine(l.t(T.CUERO, a), a + Offset(-2.8f * U, 0.6f * U), a + Offset(2.8f * U, -0.6f * U), 2.2f * U)
        }
        drawCircle(l.t(T.BERMELLON, m0), 3f * U, m0)
        drawCircle(l.helado(0.5f, m0), 1f * U, m0 - Offset(1f * U, 1f * U))
    }

    /** El rollo de cuerda de crin colgado de su clavija, con la cola que cuelga; de noche, cerca de la lámpara. */
    private fun DrawScope.cuerda(s: SitioLibretaMongol, l: LuzLibretaMongol) {
        val U = s.U
        val c = s.cuerdaColgada
        val clavija = c - Offset(0f, 22f * U)
        val sx = if (l.oscuro) -3f * U else 3f * U
        // La sombra del rollo en el fieltro.
        drawOval(l.sombra(0.22f), Offset(c.x - 16f * U + sx, c.y - 20f * U + 3f * U), Size(32f * U, 44f * U), style = Stroke(6f * U))
        // La clavija de alerce clavada en un cruce del khana.
        drawLine(l.t(T.ALERCE_OSC, clavija), clavija, clavija + Offset(5f * U, 2f * U), 3.4f * U, StrokeCap.Round)
        // Las vueltas: óvalos de crin torcida, de atrás adelante, cada una con su filo.
        for (i in 0 until 5) {
            val dx = (i - 2) * 1.6f * U
            val r = Rect(c.x - 15f * U + dx, c.y - 21f * U + i * 0.6f * U, c.x + 15f * U + dx, c.y + 21f * U + i * 0.8f * U)
            val p = Offset(r.center.x, r.bottom)
            drawOval(l.t(T.CRIN, p, cuerpo = 0.3f), r.topLeft, r.size, style = Stroke(2.6f * U))
            drawArc(l.t(T.CRIN_LUZ, p), 200f, 120f, false, r.topLeft, r.size, style = Stroke(0.9f * U))
            if (l.oscuro) drawArc(l.filo(0.5f, Offset(r.left, r.center.y)), 140f, 70f, false, r.topLeft, r.size, style = Stroke(1f * U))
        }
        // El nudo que las ata arriba y la cola que cuelga.
        drawOval(l.t(T.CRIN, clavija), Offset(c.x - 5f * U, clavija.y - 1f * U), Size(10f * U, 6f * U))
        val cola = Path().apply { moveTo(c.x + 4f * U, c.y + 20f * U); cubicTo(c.x + 8f * U, c.y + 32f * U, c.x + 2f * U, c.y + 40f * U, c.x + 6f * U, c.y + 52f * U) }
        drawPath(cola, l.t(T.CRIN, c), style = Stroke(2.2f * U, cap = StrokeCap.Round))
        drawPath(cola, l.t(T.CRIN_LUZ, c), style = Stroke(0.8f * U, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.4f * U, 1.6f * U))))
    }

    // ---------------------------------------------------------------- el suelo

    /** El suelo de fieltro gris y la alfombra de fieltro rojo acolchada, con su orla y sus pespuntes (ningún signo). */
    fun DrawScope.suelo(s: SitioLibretaMongol, l: LuzLibretaMongol) {
        val U = s.U
        val w = s.w; val h = s.h
        val y0 = s.pieMuro
        drawRect(l.aLoAncho(0f, w, (y0 + h) / 2, T.SUELO), Offset(0f, y0 - 1f), Size(w, h - y0 + 1f))
        pinceladas(Rect(0f, y0, w, h), l.t(mezcla(T.SUELO, T.CUERO, 0.3f), Offset(w * 0.5f, h)), 914, 10, U, 0.18f)
        // La alfombra: un trapecio que se tiende hacia quien mira, de borde a borde.
        val a0 = 214f * U
        val alfombra = poligonoMongol(-4f * U, a0, w + 4f * U, a0, w + 20f * U, h + 2f, -20f * U, h + 2f)
        drawPath(corridoMongol(alfombra, 0f, -2f * U), l.sombra(0.22f))
        drawPath(alfombra, l.aLoAncho(0f, w, (a0 + h) / 2, T.ALFOMBRA))
        clipPath(alfombra) {
            if (l.oscuro) drawRect(l.charco(T.ALFOMBRA, 230f * U), Offset(0f, a0), Size(w, h - a0))
            pinceladas(Rect(0f, a0, w, h), l.t(T.ALFOMBRA_OSC, Offset(w * 0.5f, h)), 915, 14, U, 0.2f)
            // La orla de atrás (un ribete más hondo con su pespunte) y las hileras del acolchado, en líneas que se abren.
            drawRect(l.aLoAncho(0f, w, a0, T.ALFOMBRA_OSC), Offset(0f, a0), Size(w, 5f * U))
            val hilo = l.t(T.PESPUNTE, Offset(w * 0.4f, (a0 + h) / 2))
            val pespunte = PathEffect.dashPathEffect(floatArrayOf(3.2f * U, 2.2f * U), 0f)
            drawLine(hilo.copy(alpha = 0.85f), Offset(0f, a0 + 2.5f * U), Offset(w, a0 + 2.5f * U), 1.1f * U, pathEffect = pespunte)
            // La orla de fieltro aplicado: una fila de dientes de sierra de fieltro crudo entre dos cordoncillos (un adorno de
            // fieltro común, sin signo).
            val d0 = a0 + 7f * U; val d1 = a0 + 12.5f * U
            val dientes = Path()
            var xd = -4f * U
            while (xd < w + 8f * U) { dientes.moveTo(xd, d1); dientes.lineTo(xd + 3.6f * U, d0); dientes.lineTo(xd + 7.2f * U, d1); dientes.close(); xd += 7.2f * U }
            drawPath(dientes, l.aLoAncho(0f, w, d0, mezcla(T.CRUDO, T.FIELTRO, 0.4f)))
            drawLine(l.t(T.ANIL, Offset(s.cx, d0)), Offset(0f, d0 - 0.5f * U), Offset(w, d0 - 0.5f * U), 1.2f * U)
            drawLine(l.t(T.ANIL, Offset(s.cx, d1)), Offset(0f, d1 + 0.5f * U), Offset(w, d1 + 0.5f * U), 1.2f * U)
            for (q in 0 until 2) {
                val yy = a0 + (22f + 12f * q) * U
                drawLine(hilo.copy(alpha = 0.55f - 0.1f * q), Offset(0f, yy), Offset(w, yy), 1.1f * U, pathEffect = pespunte)
            }
            // Lo gastado donde se sienta a escribir.
            drawOval(l.sombra(0.1f), Offset(s.cx - 70f * U, h - 18f * U), Size(140f * U, 26f * U))
        }
    }

    // ---------------------------------------------------------------- la mesa

    /**
     * La mesa baja pintada, en ligero escorzo: el tablero naranja con su filete de oro, su canto de bermellón, el costado de la
     * izquierda, el faldón con dos tableros de añil con su rombo escalonado crema, y las patas cortas y curvas. La pintura gastada
     * en los cantos deja ver el alerce. Su sombra en el suelo, una sola y blanda.
     */
    fun DrawScope.mesa(s: SitioLibretaMongol, l: LuzLibretaMongol) {
        val U = s.U
        val fl = Offset(s.mesaIzq, s.mesaArriba); val fr = Offset(s.mesaDer, s.mesaArriba)
        val bl = s.atras(fl, s.mesaHondo); val br = s.atras(fr, s.mesaHondo)
        val g = s.mesaGrueso
        // La sombra de la mesa en el suelo: blanda, hacia la derecha de día y hacia la izquierda de noche.
        val hacia = if (l.oscuro) -1f else 1f
        val sombra = poligonoMongol(fl.x + 6f * U * hacia, s.pisa - 4f * U, fr.x + 14f * U * hacia, s.pisa - 4f * U, fr.x + 22f * U * hacia, s.pisa + 6f * U, fl.x + 10f * U * hacia, s.pisa + 6f * U)
        for (i in 0 until 3) drawPath(corridoMongol(sombra, 0f, (i - 1) * 2f * U), l.sombra(0.12f))
        // Las patas de atrás (asoman bajo el faldón, a la izquierda y a la derecha).
        val pataAtrasIzq = s.atras(Offset(fl.x + 3f * U, s.faldon), s.mesaHondo - 5f)
        pata(s, l, pataAtrasIzq, s.pisa - 0.5f * (s.mesaHondo - 5f) * U, true, atras = true)
        val pataAtrasDer = s.atras(Offset(fr.x - 3f * U, s.faldon), s.mesaHondo - 5f)
        pata(s, l, pataAtrasDer, s.pisa - 0.5f * (s.mesaHondo - 5f) * U, false, atras = true)
        // El costado de la izquierda: el grueso del tablero y el faldón, que se van hacia atrás.
        val costado = poligonoMongol(bl.x, bl.y, fl.x, fl.y, fl.x, s.faldon, bl.x, s.faldon - (fl.y - bl.y))
        drawPath(costado, l.aLoAlto(bl.y, s.faldon, fl.x - 8f * U, T.BERMELLON, cuerpo = 0.15f))
        drawPath(costado, if (l.oscuro) l.helado(0.35f, fl).copy(alpha = l.helado(0.35f, fl).alpha * 0.6f) else l.helado(0.18f, fl))
        val filoCostado = poligonoMongol(bl.x, bl.y + g, fl.x, fl.y + g, fl.x, fl.y + g + 1.2f * U, bl.x, bl.y + g + 1.2f * U)
        drawPath(filoCostado, l.t(T.ORO, fl))
        // El tablero: naranja, con su filete de oro, la veta del alerce asomando donde se gastó y lo que la luz le pone.
        val tablero = poligonoMongol(bl.x, bl.y, br.x, br.y, fr.x, fr.y, fl.x, fl.y)
        drawPath(tablero, l.aLoAncho(fl.x, fr.x, fl.y - 8f * U, T.NARANJA))
        clipPath(tablero) {
            if (!l.oscuro) drawRect(Brush.horizontalGradient(listOf(l.alumbrado(T.NARANJA, fl).copy(alpha = 0.55f), Color.Transparent), bl.x, s.cx + 30f * U),
                Offset(bl.x, bl.y), Size(s.cx + 30f * U - bl.x, fl.y - bl.y))
            else {
                drawRect(l.charco(T.NARANJA, 210f * U), Offset(bl.x, bl.y), Size(fr.x - bl.x, fl.y - bl.y))
                drawRect(Brush.horizontalGradient(listOf(l.alumbrado(T.NARANJA, bl).copy(alpha = 0.35f), Color.Transparent), bl.x, bl.x + 90f * U),
                    Offset(bl.x, bl.y), Size(90f * U, fl.y - bl.y))
            }
            pinceladas(Rect(bl.x, bl.y, fr.x, fl.y), l.t(T.NARANJA_LUZ, fl), 916, 10, U, 0.14f)
            val i0 = s.atras(fl + Offset(6f * U, -3f * U), 4f); val i1 = s.atras(fr + Offset(-6f * U, -3f * U), 4f)
            val i2 = s.atras(fr + Offset(-6f * U, 0f), s.mesaHondo - 6f); val i3 = s.atras(fl + Offset(6f * U, 0f), s.mesaHondo - 6f)
            drawPath(poligonoMongol(i0.x, i0.y, i1.x, i1.y, i2.x, i2.y, i3.x, i3.y), l.t(T.ORO, fl).copy(alpha = 0.75f), style = Stroke(1.1f * U))
            // La pintura gastada: el alerce asoma junto al canto de delante, donde apoyan las manos.
            for (k in 0 until 4) {
                val x = fl.x + (fr.x - fl.x) * (0.08f + 0.24f * k + 0.06f * azar(917, k))
                drawLine(l.t(mezcla(T.ALERCE, T.NARANJA, 0.35f), Offset(x, fl.y)).copy(alpha = 0.5f), Offset(x, fl.y - 1.3f * U),
                    Offset(x + (5f + 8f * azar(918, k)) * U, fl.y - 1.1f * U), 1f * U, StrokeCap.Round)
            }
        }
        drawLine(l.helado(0.45f, bl), bl, br, 1f * U)
        drawLine(l.helado(0.5f, bl), bl, fl, 1f * U)
        // El canto del tablero, de bermellón, con su filo de luz arriba.
        drawRect(l.aLoAncho(fl.x, fr.x, fl.y + g / 2, T.BERMELLON), Offset(fl.x, fl.y), Size(fr.x - fl.x, g))
        drawRect(l.aLoAncho(fl.x, fr.x, fl.y, T.NARANJA_LUZ), Offset(fl.x, fl.y), Size(fr.x - fl.x, 1.1f * U))
        drawRect(l.sombra(0.35f), Offset(fl.x, fl.y + g - 1f * U), Size(fr.x - fl.x, 1f * U))
        // El faldón: bermellón, metido un poco, con el filete de oro y dos tableros de añil con su rombo escalonado crema.
        val f0 = fl.y + g
        drawRect(l.aLoAncho(fl.x, fr.x, (f0 + s.faldon) / 2, T.BERMELLON), Offset(fl.x + 2f * U, f0), Size(fr.x - fl.x - 4f * U, s.faldon - f0))
        drawRect(l.sombra(0.3f), Offset(fl.x + 2f * U, f0), Size(fr.x - fl.x - 4f * U, 2.2f * U))
        if (l.oscuro) clipRect(fl.x, f0, fr.x, s.faldon) { drawRect(l.charco(T.BERMELLON, 200f * U), Offset(fl.x, f0), Size(fr.x - fl.x, s.faldon - f0)) }
        drawLine(l.t(T.ORO, Offset(s.cx, f0)), Offset(fl.x + 4f * U, s.faldon - 2.5f * U), Offset(fr.x - 4f * U, s.faldon - 2.5f * U), 1f * U)
        val anchoTablero = ((s.tiraIzq - fl.x) - 22f * U).coerceIn(26f * U, 58f * U)
        listOf(fl.x + 12f * U, fr.x - 12f * U - anchoTablero).forEach { x0 ->
            val r = Rect(x0, f0 + 5f * U, x0 + anchoTablero, s.faldon - 6f * U)
            val p = r.center
            drawRect(l.t(T.ANIL, p), r.topLeft, r.size)
            drawRect(l.sombra(0.28f), r.topLeft, Size(r.width, 1.6f * U))
            drawRect(l.t(T.ORO, p), r.topLeft, r.size, style = Stroke(1.1f * U))
            val rombo = romboEscalonadoMongol(p, minOf(r.height * 0.36f, 8f * U), 3)
            drawPath(rombo, l.t(mezcla(T.FIELTRO, T.ORO, 0.1f), p))
            drawCircle(l.t(T.BERMELLON, p), 1.5f * U, p)
            listOf(r.left + 4f * U, r.right - 4f * U).forEach { x -> drawCircle(l.t(T.ORO, p), 1f * U, Offset(x, p.y)) }
        }
        // Las patas de delante, en las esquinas: cortas, con el pie que se curva hacia fuera.
        pata(s, l, Offset(fl.x, s.faldon), s.pisa, true)
        pata(s, l, Offset(fr.x, s.faldon), s.pisa, false)
        // El canto de la esquina de delante, a la izquierda: filo de la luz de día o de la luna.
        drawLine(l.helado(0.5f, fl), fl, Offset(fl.x, s.faldon), 1.2f * U)
        if (l.oscuro) drawLine(l.filo(0.55f, fr), fr, Offset(fr.x, s.faldon), 1.2f * U)
    }

    /**
     * Una pata corta y recia, de [arriba] (la esquina de fuera, al pie del faldón) a [abajo] (el suelo): baja derecha y, abajo, el
     * pie se vuelve hacia fuera en una voluta que apoya en el suelo ([izq]: hacia la izquierda). [atras]: una de las de atrás,
     * más angosta y en la sombra de debajo de la mesa.
     */
    private fun DrawScope.pata(s: SitioLibretaMongol, l: LuzLibretaMongol, arriba: Offset, abajo: Float, izq: Boolean, atras: Boolean = false) {
        val U = s.U
        val a = (if (atras) 7f else 10f) * U
        val k = if (atras) 0.65f else 1f
        val sg = if (izq) 1f else -1f
        fun x(d: Float) = arriba.x + sg * d
        val top = arriba.y; val alto = abajo - top
        val forma = Path().apply {
            moveTo(x(0f), top); lineTo(x(a), top); lineTo(x(a), top + 0.5f * alto)
            cubicTo(x(a), top + 0.84f * alto, x(a * 0.35f), abajo - 0.8f * U, x(-3f * U * k), abajo)
            lineTo(x(-6.6f * U * k), abajo)
            cubicTo(x(-7.8f * U * k), abajo - 2.6f * U * k, x(-5.4f * U * k), abajo - 5f * U * k, x(-2.6f * U * k), abajo - 5f * U * k)
            cubicTo(x(-0.4f * U), top + 0.8f * alto, x(0f), top + 0.64f * alto, x(0f), top + 0.46f * alto)
            close()
        }
        val p = Offset(x(a / 2), top + alto / 2)
        val izqX = minOf(x(-7.8f * U * k), x(a)); val derX = maxOf(x(-7.8f * U * k), x(a))
        drawPath(forma, l.t(if (atras) T.BERMELLON_OSC else T.BERMELLON, p, cuerpo = if (atras) 0.6f else 0.1f))
        if (atras) return
        clipPath(forma) {
            // La luz a lo ancho: de día, del toono a la izquierda; de noche, la luna a la izquierda y la lámpara a la derecha.
            val luz = if (l.oscuro) l.helado(0.4f, p) else LUZ_MUEBLE.copy(alpha = 0.32f)
            val sombra = if (l.oscuro) l.filo(0.45f, p) else l.sombra(0.3f)
            drawRect(Brush.horizontalGradient(listOf(luz, Color.Transparent, sombra), izqX, derX), Offset(izqX, top), Size(derX - izqX, alto))
            drawRect(Brush.verticalGradient(listOf(l.sombra(0.3f), Color.Transparent), top, top + 6f * U), Offset(izqX, top), Size(derX - izqX, 6f * U))
            // El anillo de oro de arriba y el filete de la voluta.
            drawRect(l.t(T.ORO, p).copy(alpha = 0.85f), Offset(izqX, top + 2.2f * U), Size(derX - izqX, 1.4f * U))
        }
        drawLine(l.t(T.ORO, p).copy(alpha = 0.7f), Offset(x(-2.6f * U), abajo - 5f * U), Offset(x(-6f * U), abajo - 2.4f * U), 0.8f * U, StrokeCap.Round)
        drawLine(l.sombra(0.4f), Offset(x(-6.6f * U), abajo + 0.4f * U), Offset(x(a * 0.4f), abajo + 0.4f * U), 1f * U)
    }
}
