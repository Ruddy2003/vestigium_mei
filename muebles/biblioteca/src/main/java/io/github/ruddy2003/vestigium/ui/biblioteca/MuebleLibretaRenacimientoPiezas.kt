package io.github.ruddy2003.vestigium.ui.biblioteca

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
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaRenacimiento as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mancha
import io.github.ruddy2003.vestigium.ui.ideario.mezcla

/**
 * Lo que acompaña al cuaderno en la mesa de Renacimiento: la losa de pórfido con la moleta, el azul a medio moler y la espátula;
 * el tintero de mayólica con su pluma; las barras de carboncillo, tiza y sanguina en la regla del tablero; y el candelero de
 * latón del Ideario con su vela (de noche, encendida: la llama, su halo y la luz en el propio candelero).
 */
internal object PiezasLibretaRenacimiento {

    /** Un cuerpo torneado de [r], con la luz de su lado: de día, clara a la izquierda; de noche, la vela a la derecha y la luna a la izquierda. */
    private fun torneado(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento, c: Color, luz: Color, hondo: Color, r: Rect, fv: Float = 1f): Brush {
        val m = r.center
        return Brush.horizontalGradient(listOf(
            s.en2(a, c, m, 0.3f, 0.2f, 0.15f * fv, 1.3f), s.en2(a, luz, m, 0.4f, 0f, 0.2f * fv, 0.9f), s.en2(a, c, m, 0f, -0.1f, 0.4f * fv, 0.3f),
            s.en2(a, c, m, -0.3f, 0.35f, 1.1f * fv, 0f), s.en2(a, hondo, m, -0.5f, 0.5f, 1.2f * fv, 0f)), r.left, r.right)
    }

    /**
     * La losa de pórfido: su cara de arriba (vista desde arriba, pulida, con las motas claras de la piedra y el brillo que le
     * deja la luz), su canto, la moleta en forma de campana, el montoncito de azul a medio moler con su polvo esparcido, y la
     * espátula de hierro con mango de madera.
     */
    fun DrawScope.losa(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento) {
        val U = s.U
        val r = s.losa
        val yc = r.top + 5f * U
        val sd = if (a.oscuro) -4f * U else 4f * U
        // La sombra en la mesa.
        drawRect(a.sombra(if (a.oscuro) 0.45f else 0.38f), Offset(r.left + sd, r.bottom - 1.5f * U), Size(r.width, 3f * U))
        val cara = poligonoLibretaRenacimiento(r.left + 2f * U, r.top, r.right + 1.5f * U, r.top, r.right, yc, r.left, yc)
        val canto = Rect(r.left, yc, r.right, r.bottom)
        drawPath(cara, Brush.horizontalGradient(listOf(s.en2(a, P.PORFIDO, Offset(r.left, yc), 0.55f, 0.2f, 0.3f, 1.4f),
            s.en2(a, P.PORFIDO, Offset(r.center.x, yc), 0.35f, 0.1f, 0.6f, 0.6f), s.en2(a, P.PORFIDO, Offset(r.right, yc), 0.2f, 0.3f, 1f, 0f)), r.left, r.right))
        drawRect(Brush.horizontalGradient(listOf(s.en2(a, P.PORFIDO, Offset(r.left, r.bottom), -0.1f, -0.2f, 0.2f, 1f),
            s.en2(a, P.PORFIDO, Offset(r.right, r.bottom), -0.35f, 0.1f, 0.8f, 0f)), r.left, r.right), canto.topLeft, canto.size)
        // Las motas del pórfido, en las dos caras.
        val mota = s.en(a, P.MOTA, r.center, 0.1f).copy(alpha = 0.6f)
        for (k in 0 until 26) {
            val p = Offset(r.left + r.width * azar(6501, k), r.top + (r.height - 0.8f * U) * azar(6502, k))
            drawCircle(mota, (0.25f + 0.35f * azar(6503, k)) * U, p)
        }
        drawLine(a.brillo(if (a.oscuro) 0.6f else 0.5f, s.kVela(Offset(r.right, yc)), s.kLuna(Offset(r.left, yc))), Offset(r.left + 0.6f * U, yc + 0.2f * U), Offset(r.right, yc + 0.2f * U), 0.7f * U)
        // El brillo de la piedra pulida, de la luz (de día, de arriba a la izquierda; de noche, la luna en lo de la izquierda).
        drawOval(a.brillo(if (a.oscuro) 0.25f else 0.3f, 0f, s.kLuna(r.topLeft) + 0.2f), Offset(r.left + 4f * U, r.top + 1f * U), Size(14f * U, 2.4f * U))
        // El montoncito de azul a medio moler, con su polvo.
        val az = Offset(r.left + 31f * U, r.top + 3f * U)
        drawOval(s.en(a, P.ULTRAMAR, az, 0.1f).copy(alpha = 0.5f), Offset(az.x - 8f * U, az.y - 1f * U), Size(15f * U, 3.4f * U))
        val monton = Path().apply {
            moveTo(az.x - 5.5f * U, az.y + 1.4f * U)
            quadraticTo(az.x - 2.6f * U, az.y - 3.8f * U, az.x + 0.6f * U, az.y - 3.6f * U)
            quadraticTo(az.x + 4f * U, az.y - 3f * U, az.x + 6f * U, az.y + 1.4f * U)
            close()
        }
        drawPath(monton, Brush.horizontalGradient(listOf(s.en2(a, P.ULTRAMAR, az, 0.6f, 0.1f, 0.2f, 1.3f), s.en2(a, P.ULTRAMAR, az, -0.3f, 0.3f, 1f, 0f)), az.x - 5.5f * U, az.x + 6f * U))
        for (k in 0 until 7) drawCircle(s.en(a, mezcla(P.ULTRAMAR, P.BIACCA, 0.4f), az, 0.3f), 0.35f * U, Offset(az.x - 3f * U + 6f * U * azar(6504, k), az.y - 2.4f * U + 3f * U * azar(6505, k)))
        // La moleta: la campana de pórfido de pie en la losa, con su sombra y su brillo.
        val mx = r.left + 13f * U; val my = r.top + 3.4f * U
        val moleta = Path().apply {
            moveTo(mx - 6f * U, my)
            cubicTo(mx - 6f * U, my - 3f * U, mx - 2.6f * U, my - 4f * U, mx - 2.4f * U, my - 8f * U)
            quadraticTo(mx - 2.6f * U, my - 11.5f * U, mx, my - 11.8f * U)
            quadraticTo(mx + 2.6f * U, my - 11.5f * U, mx + 2.4f * U, my - 8f * U)
            cubicTo(mx + 2.6f * U, my - 4f * U, mx + 6f * U, my - 3f * U, mx + 6f * U, my)
            close()
        }
        drawOval(a.sombra(0.4f), Offset(mx - 6f * U + sd * 0.5f, my - 1.4f * U), Size(12f * U, 2.8f * U))
        drawPath(moleta, torneado(s, a, P.PORFIDO, mezcla(P.PORFIDO, P.MOTA, 0.35f), mezcla(P.PORFIDO, P.NOCHE, 0.4f), Rect(mx - 6f * U, my - 12f * U, mx + 6f * U, my)))
        clipPath(moleta) { for (k in 0 until 9) drawCircle(mota, 0.3f * U, Offset(mx - 5f * U + 10f * U * azar(6506, k), my - 11f * U + 10f * U * azar(6507, k))) }
        drawOval(s.en(a, mezcla(P.PORFIDO, P.ULTRAMAR, 0.5f), Offset(mx, my), 0f), Offset(mx - 6f * U, my - 0.8f * U), Size(12f * U, 1.6f * U))
        drawCircle(a.brillo(0.6f, s.kVela(Offset(mx, my)), s.kLuna(Offset(mx, my)) + 0.1f), 0.8f * U, Offset(mx + (if (a.oscuro) 1.3f else -1.3f) * U, my - 9.5f * U))
        // La espátula: la hoja de hierro en la losa, el mango de madera que vuela sobre el canto.
        val e0 = Offset(r.left + 38f * U, r.top + 2.2f * U); val e1 = Offset(r.right + 8f * U, r.bottom + 1.5f * U)
        drawLine(a.sombra(0.35f), e0 + Offset(sd * 0.3f, 1.3f * U), e1 + Offset(sd * 0.4f, 2.2f * U), 1.6f * U, StrokeCap.Round)
        val medio = e0 + (e1 - e0) * 0.42f
        drawLine(s.en2(a, Color(0xFF7D7C80), e0, 0.5f, 0.3f, 0.6f, 1.2f), e0, medio, 2f * U, StrokeCap.Round)
        drawLine(a.brillo(0.6f, s.kVela(e0), s.kLuna(e0)), e0 + Offset(0.3f * U, -0.6f * U), medio + Offset(0f, -0.6f * U), 0.5f * U)
        drawLine(s.en2(a, P.NOGAL_LUZ, e1, 0.3f, 0.2f, 0.8f, 0.6f), medio, e1, 2.2f * U, StrokeCap.Round)
    }

    /**
     * El tintero de mayólica: el cuerpo blanco esmaltado con sus fajas azules y ocres, la boca con la tinta, el brillo del
     * vidriado y la pluma de ave, con sus barbas, que sale inclinada a la izquierda.
     */
    fun DrawScope.tintero(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento) {
        val U = s.U
        val b = s.tintero
        val sd = if (a.oscuro) -3.5f * U else 3.5f * U
        drawOval(a.sombra(if (a.oscuro) 0.45f else 0.38f), Offset(b.x - 6f * U + sd, b.y - 1.6f * U), Size(13f * U, 3.2f * U))
        val cuerpo = Path().apply {
            moveTo(b.x - 5.6f * U, b.y)
            cubicTo(b.x - 7.2f * U, b.y - 3f * U, b.x - 7f * U, b.y - 7.5f * U, b.x - 3.6f * U, b.y - 9f * U)
            lineTo(b.x - 3.2f * U, b.y - 10.6f * U); lineTo(b.x + 3.2f * U, b.y - 10.6f * U); lineTo(b.x + 3.6f * U, b.y - 9f * U)
            cubicTo(b.x + 7f * U, b.y - 7.5f * U, b.x + 7.2f * U, b.y - 3f * U, b.x + 5.6f * U, b.y)
            close()
        }
        val r = Rect(b.x - 7f * U, b.y - 11f * U, b.x + 7f * U, b.y)
        drawPath(cuerpo, torneado(s, a, P.MAYOLICA, mezcla(P.MAYOLICA, P.SOL, 0.5f), mezcla(P.MAYOLICA, P.CAL_OSC, 0.6f), r))
        clipPath(cuerpo) {
            val azul = s.en(a, P.ULTRAMAR, r.center, 0f)
            drawRect(azul, Offset(r.left, b.y - 8.2f * U), Size(r.width, 1.3f * U))
            drawRect(s.en(a, P.OCRE, r.center, 0f), Offset(r.left, b.y - 6.4f * U), Size(r.width, 0.8f * U))
            drawRect(azul, Offset(r.left, b.y - 2.4f * U), Size(r.width, 1.1f * U))
            for (k in 0 until 4) drawCircle(azul.copy(alpha = 0.8f), 0.8f * U, Offset(b.x - 4.5f * U + 3f * U * k, b.y - 4.4f * U))
            drawRect(Brush.horizontalGradient(listOf(Color.Transparent, a.sombra(0.35f)), b.x, r.right), Offset(b.x, r.top), Size(r.width / 2f, r.height))
        }
        drawOval(s.en(a, P.CARBON, b, -0.3f), Offset(b.x - 3.2f * U, b.y - 11.4f * U), Size(6.4f * U, 1.8f * U))
        drawCircle(a.brillo(0.8f, s.kVela(b), s.kLuna(b) + 0.15f), 0.9f * U, Offset(b.x + (if (a.oscuro) 3.6f else -3.8f) * U, b.y - 7.4f * U))
        // La pluma de oca: el cañón desnudo que sale de la tinta y el ástil que sube curvo a la izquierda, con la barba ancha
        // de un lado y angosta del otro, dos rasgaduras, y la punta gris parda.
        val p0 = Offset(b.x + 0.6f * U, b.y - 10.8f * U)
        val p1 = Offset(b.x - 30f * U, b.y - 41f * U)
        val dx = p1.x - p0.x; val dy = p1.y - p0.y
        val largo = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
        val ctl = Offset((p0.x + p1.x) / 2f + dy / largo * 3.5f * U, (p0.y + p1.y) / 2f - dx / largo * 3.5f * U)
        fun q(f: Float) = Offset((1 - f) * (1 - f) * p0.x + 2 * f * (1 - f) * ctl.x + f * f * p1.x, (1 - f) * (1 - f) * p0.y + 2 * f * (1 - f) * ctl.y + f * f * p1.y)
        fun n(f: Float): Offset {
            val t = Offset(2 * (1 - f) * (ctl.x - p0.x) + 2 * f * (p1.x - ctl.x), 2 * (1 - f) * (ctl.y - p0.y) + 2 * f * (p1.y - ctl.y))
            val l = kotlin.math.sqrt(t.x * t.x + t.y * t.y).coerceAtLeast(1e-3f)
            return Offset(t.y / l, -t.x / l)
        }
        val desde = 0.36f
        fun forma(f: Float): Float = kotlin.math.sin(Math.PI * ((f - desde) / (1f - desde)).coerceIn(0f, 1f)).toFloat().let { kotlin.math.sqrt(it) } * (0.75f + 0.25f * f)
        val barbas = Path(); val rayas = Path()
        val pasos = 16
        for (k in 0..pasos) {
            val f = desde + (1f - desde) * k / pasos
            val o = q(f); val nn = n(f)
            val muesca = if (k == 6 || k == 11) 0.55f else 1f
            val w = 3.2f * U * forma(f) * muesca
            if (k == 0) barbas.moveTo(o.x, o.y) else barbas.lineTo(o.x - nn.x * w, o.y - nn.y * w)
        }
        for (k in pasos downTo 0) {
            val f = desde + (1f - desde) * k / pasos
            val o = q(f); val nn = n(f)
            val w = 1.7f * U * forma(f)
            barbas.lineTo(o.x + nn.x * w, o.y + nn.y * w)
        }
        barbas.close()
        // Las barbas sueltas: rayitas que salen del ástil hacia la punta.
        for (k in 1 until pasos step 2) {
            val f = desde + (1f - desde) * k / pasos
            val o = q(f); val nn = n(f)
            val w = 3f * U * forma(f)
            val hacia = (q(minOf(1f, f + 0.06f)) - o)
            rayas.moveTo(o.x, o.y); rayas.lineTo(o.x - nn.x * w + hacia.x * 0.6f, o.y - nn.y * w + hacia.y * 0.6f)
        }
        val raquis = Path().apply { moveTo(p0.x, p0.y); quadraticTo(ctl.x, ctl.y, p1.x, p1.y) }
        val sombra = if (a.oscuro) Offset(-3f * U, 1f * U) else Offset(3f * U, 2f * U)
        translate(sombra.x, sombra.y) { drawPath(barbas, a.sombra(0.16f)) }
        drawPath(barbas, Brush.linearGradient(listOf(s.en2(a, mezcla(P.MAYOLICA, P.CARBON, 0.42f), p1, 0.2f, 0.1f, 0.3f, 1.2f),
            s.en2(a, mezcla(P.MAYOLICA, P.CAL_OSC, 0.2f), q(0.7f), 0.4f, 0.1f, 0.5f, 1f), s.en2(a, mezcla(P.MAYOLICA, P.CAL_OSC, 0.45f), q(desde), 0f, 0.2f, 0.8f, 0.5f)), p1, q(desde)))
        drawPath(rayas, s.en(a, P.CAL_OSC, q(0.7f), -0.2f).copy(alpha = 0.7f), style = Stroke(0.35f * U))
        drawPath(barbas, s.en(a, P.SEPIA, p1, 0f).copy(alpha = 0.3f), style = Stroke(0.4f * U))
        drawPath(raquis, s.en2(a, mezcla(P.MAYOLICA, P.OCRE, 0.35f), q(0.3f), 0.3f, 0.2f, 0.8f, 0.8f), style = Stroke(0.75f * U, cap = StrokeCap.Round))
        // La tinta en la punta del cañón, que asoma de la boca.
        drawLine(s.en(a, P.CARBON, p0, 0f), p0, q(0.06f), 0.8f * U, StrokeCap.Round)
    }

    /**
     * En la regla del tablero, a los lados del cuaderno: a la izquierda, una barra de carboncillo y un cabo de tiza blanca; a la
     * derecha, una barra de sanguina gastada en punta. Con su sombra en la regla.
     */
    fun DrawScope.tizas(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento) {
        val U = s.U
        val y = s.reglaArriba - 3f * U
        val sd = if (a.oscuro) -1.6f * U else 1.6f * U
        fun barra(x0: Float, x1: Float, dy: Float, c: Color, grueso: Float, punta: Boolean) {
            val p0 = Offset(x0, y + dy); val p1 = Offset(x1, y - dy)
            drawLine(a.sombra(0.4f), p0 + Offset(sd, 1.3f * U), p1 + Offset(sd, 1.3f * U), grueso, StrokeCap.Round)
            drawLine(s.en2(a, c, (p0 + p1) / 2f, -0.1f, -0.1f, 0.8f, 0.5f), p0, p1, grueso, if (punta) StrokeCap.Butt else StrokeCap.Round)
            drawLine(s.en2(a, c, (p0 + p1) / 2f, 0.5f, 0.4f, 0.8f, 1f), p0 + Offset(0f, -grueso * 0.25f), p1 + Offset(0f, -grueso * 0.25f), grueso * 0.35f, StrokeCap.Round)
            if (punta) drawPath(poligonoLibretaRenacimiento(p1.x, p1.y - grueso / 2f, p1.x + 3f * U, p1.y - 0.4f * U, p1.x, p1.y + grueso / 2f), s.en(a, c, p1, 0.1f))
        }
        barra(s.cx - 88f * U, s.cx - 70f * U, 1.2f * U, P.CARBON, 2.2f * U, false)
        barra(s.cx - 80f * U, s.cx - 74f * U, -0.6f * U, P.BIACCA, 2.6f * U, false)
        barra(s.cx + 74f * U, s.cx + 87f * U, 0.6f * U, P.SANGUINA, 2.4f * U, true)
        // El polvo que dejaron en la regla.
        mancha(Offset(s.cx - 79f * U, y + 1.5f * U), 6f * U, P.CARBON.copy(alpha = 0.18f))
        mancha(Offset(s.cx + 82f * U, y + 1.5f * U), 5f * U, P.SANGUINA.copy(alpha = 0.2f))
    }

    /**
     * El candelero de latón del Ideario: el pie de campana con sus molduras, el fuste con dos nudos, el platillo con la cera
     * caída, el cubo y la vela con sus chorreones. De noche, la llama: el halo, la lágrima, el corazón claro y el azul del
     * arranque; y la luz que le deja al propio candelero (el platillo, arriba, encendido; el pie, abajo, en la sombra del
     * platillo). De día, el pabilo apagado y su sombra en la pared.
     */
    fun DrawScope.candelero(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento) {
        val U = s.U
        val x = s.velaX; val y = s.pieVela
        val plato = y - 34f * U
        val campana = Path().apply {
            moveTo(x - 13f * U, y); lineTo(x - 13f * U, y - 1.6f * U)
            cubicTo(x - 12f * U, y - 7.8f * U, x - 3.4f * U, y - 7.3f * U, x - 2.6f * U, y - 12f * U)
            lineTo(x + 2.6f * U, y - 12f * U)
            cubicTo(x + 3.4f * U, y - 7.3f * U, x + 12f * U, y - 7.8f * U, x + 13f * U, y - 1.6f * U)
            lineTo(x + 13f * U, y); close()
        }
        val fuste = Rect(x - 1.7f * U, plato + 3.6f * U, x + 1.7f * U, y - 11.4f * U)
        val nudo1 = Rect(x - 4.4f * U, y - 18.2f * U, x + 4.4f * U, y - 12.5f * U)
        val nudo2 = Rect(x - 3.1f * U, y - 24.2f * U, x + 3.1f * U, y - 20.5f * U)
        val platillo = Path().apply {
            moveTo(x - 11.4f * U, plato); lineTo(x + 11.4f * U, plato)
            cubicTo(x + 9.4f * U, plato + 3.1f * U, x + 3.1f * U, plato + 3.1f * U, x + 2.1f * U, plato + 5.2f * U)
            lineTo(x - 2.1f * U, plato + 5.2f * U)
            cubicTo(x - 3.1f * U, plato + 3.1f * U, x - 9.4f * U, plato + 3.1f * U, x - 11.4f * U, plato)
            close()
        }
        val cubo = Rect(x - 3.2f * U, plato - 5.2f * U, x + 3.2f * U, plato)
        val vela = Rect(x - 2.5f * U, s.llama.y + 9f * U, x + 2.5f * U, plato - 4.4f * U)
        val todo = Path().apply { addPath(campana); addRect(fuste); addOval(nudo1); addOval(nudo2); addPath(platillo); addRect(cubo); addRect(vela) }
        if (!a.oscuro) {
            // De día, la sombra en la pared, a la derecha y abajo, y la de contacto en la mesa.
            translate(5f * U, 1.5f * U) { drawPath(todo, a.sombra(0.07f)) }
            translate(9f * U, 2.5f * U) { drawPath(todo, a.sombra(0.05f)) }
            drawOval(a.sombra(0.4f), Offset(x - 11f * U + 3f * U, y - 2.2f * U), Size(26f * U, 4.4f * U))
        } else {
            // De noche, la llama está encima: el platillo tapa el pie y deja en la mesa un anillo de sombra alrededor.
            drawOval(a.sombra(0.5f), Offset(x - 15f * U, y - 2.6f * U), Size(30f * U, 5.2f * U))
        }
        // De noche la llama está justo encima: el latón brilla de lleno (más a la derecha, que da a la pared encendida) y la
        // luna le pone un filo frío a la izquierda.
        val laton = if (!a.oscuro) torneado(s, a, P.LATON, P.LATON_LUZ, P.LATON_OSC, Rect(x - 13f * U, plato, x + 13f * U, y), 0.6f)
        else Brush.horizontalGradient(listOf(mezcla(a.luz(P.LATON_OSC, 0f, 0f, 0.55f, 0f), P.LUNA, 0.12f), a.luz(P.LATON, 0.2f, 0f, 0.85f, 0f),
            a.luz(P.LATON_LUZ, 0.4f, 0f, 1f, 0f), a.luz(P.LATON, 0.1f, 0f, 0.9f, 0f), a.luz(P.LATON_OSC, 0f, 0f, 0.7f, 0f)), x - 13f * U, x + 13f * U)
        drawPath(campana, laton)
        clipPath(campana) {
            drawRect(a.sombra(0.3f), Offset(x - 13f * U, y - 2f * U), Size(26f * U, 1f * U))
            drawRect(a.brillo(0.5f, 0.6f, 0.6f), Offset(x - 13f * U, y - 1f * U), Size(26f * U, 0.8f * U))
            drawRect(a.sombra(0.25f), Offset(x - 13f * U, y - 7.6f * U), Size(26f * U, 0.9f * U))
            if (a.oscuro) drawRect(Brush.verticalGradient(listOf(a.sombra(0.05f), a.sombra(0.3f)), y - 12f * U, y), Offset(x - 13f * U, y - 12f * U), Size(26f * U, 12f * U))
        }
        drawRect(laton, fuste.topLeft, fuste.size)
        listOf(nudo1, nudo2).forEach { n ->
            drawOval(laton, n.topLeft, n.size)
            drawArc(a.sombra(0.3f), 10f, 160f, false, n.topLeft, n.size, style = Stroke(0.7f * U))
            drawCircle(a.brillo(0.8f, 0.7f, s.kLuna(n.center) + 0.2f), 0.8f * U, Offset(n.left + n.width * (if (a.oscuro) 0.72f else 0.28f), n.top + n.height * 0.35f))
        }
        if (a.oscuro) drawRect(Brush.verticalGradient(listOf(a.sombra(0.4f), Color.Transparent), plato + 5f * U, plato + 16f * U), Offset(x - 5f * U, plato + 5f * U), Size(10f * U, 11f * U))
        drawPath(platillo, laton)
        drawOval(s.en(a, mezcla(P.LATON, P.NOGAL_OSC, 0.45f), Offset(x, plato), 0.3f), Offset(x - 11.4f * U, plato - 1.3f * U), Size(22.8f * U, 2.6f * U))
        drawOval(if (a.oscuro) P.LLAMA.copy(alpha = 0.75f) else P.SOL.copy(alpha = 0.6f), Offset(x - 11.4f * U, plato - 1.3f * U), Size(22.8f * U, 2.6f * U), style = Stroke(0.9f * U))
        drawOval(s.en(a, P.CERA, Offset(x, plato), 0.4f), Offset(x - 6.6f * U, plato - 1f * U), Size(7.6f * U, 1.6f * U))
        drawRect(laton, cubo.topLeft, cubo.size)
        drawRect(a.brillo(0.6f, 0.9f, 0.4f), Offset(cubo.left - 0.8f * U, cubo.top), Size(cubo.width + 1.6f * U, 1.1f * U))
        // La vela: la cera, su luz y su sombra, los chorreones y el pabilo.
        val cera = if (a.oscuro) Brush.horizontalGradient(listOf(mezcla(P.CERA, P.LUNA, 0.1f).let { mezcla(it, P.NOCHE, 0.35f) }, mezcla(P.CERA, P.LLAMA, 0.35f), mezcla(P.CERA, P.AMBAR, 0.4f)), vela.left, vela.right)
        else Brush.horizontalGradient(listOf(mezcla(P.CERA, P.SOL, 0.5f), P.CERA, mezcla(P.CERA, P.CAL_OSC, 0.6f)), vela.left, vela.right)
        drawRect(cera, vela.topLeft, vela.size)
        if (a.oscuro) {
            drawRect(P.LLAMA.copy(alpha = 0.5f), vela.topLeft, Size(vela.width, 3f * U))
            drawRect(P.LLAMA.copy(alpha = 0.25f), Offset(vela.left, vela.top + 3f * U), Size(vela.width, 5f * U))
        }
        listOf(Triple(-2.5f, 7f, 1f), Triple(-1f, 12f, 0.9f), Triple(1.4f, 5f, 0.8f)).forEach { (dx, largo, g) ->
            drawLine(if (a.oscuro) mezcla(P.CERA, P.LLAMA, 0.3f) else mezcla(P.CERA, P.CARTELLINO, 0.5f), Offset(x + dx * U, vela.top + 0.5f * U), Offset(x + dx * U, vela.top + largo * U), g * 2f * U, StrokeCap.Round)
            drawLine(a.sombra(0.14f), Offset(x + (dx + g) * U, vela.top + 1f * U), Offset(x + (dx + g) * U, vela.top + largo * U), 0.6f * U)
        }
        drawOval(s.en(a, mezcla(P.CERA, P.OCRE, 0.2f), vela.center, 0.3f), Offset(vela.left, vela.top - 0.8f * U), Size(vela.width, 1.6f * U))
        val pabilo = Offset(x, vela.top - 2f * U)
        drawLine(Color(0xFF241A14), Offset(x, vela.top), pabilo, 0.9f * U, StrokeCap.Round)
        if (a.oscuro) llama(s, pabilo) else drawLine(Color(0xFF241A14), pabilo, pabilo + Offset(1.2f * U, -1.3f * U), 0.8f * U, StrokeCap.Round)
    }

    /** La llama de la vela: el halo en el aire, la lágrima, su corazón claro y el azul del arranque. */
    private fun DrawScope.llama(s: SitioLibretaRenacimiento, pabilo: Offset) {
        val U = s.U
        val x = pabilo.x; val yb = pabilo.y + 1f * U
        mancha(Offset(x, yb - 5f * U), 34f * U, P.LLAMA.copy(alpha = 0.22f))
        drawCircle(P.LLAMA.copy(alpha = 0.3f), 8.5f * U, Offset(x, yb - 5f * U))
        drawPath(Path().apply {
            moveTo(x, yb)
            cubicTo(x + 2.8f * U, yb - 1.5f * U, x + 1.8f * U, yb - 6.6f * U, x + 0.25f * U, yb - 11.2f * U)
            cubicTo(x - 1.5f * U, yb - 6.6f * U, x - 2.8f * U, yb - 1.5f * U, x, yb)
            close()
        }, P.LLAMA)
        drawOval(Color(0xFFFFF6DC), Offset(x - 1f * U, yb - 6.6f * U), Size(2f * U, 5.6f * U))
        drawOval(P.ULTRAMAR.copy(alpha = 0.55f), Offset(x - 0.9f * U, yb - 1.8f * U), Size(1.8f * U, 1.5f * U))
    }
}
