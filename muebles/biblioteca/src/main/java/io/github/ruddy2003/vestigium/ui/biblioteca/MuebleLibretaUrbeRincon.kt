package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaUrbe as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * Una superficie grande pintada con el color que le da la luz en cada punto: se calcula [color] en una rejilla de [paso] píxeles
 * (una imagen chica) y se estira sobre [r] con filtro, así el charco del farol y la luz del bar quedan sin escalones ni bordes.
 * Solo se usa al armar la imagen guardada del rincón.
 */
internal fun DrawScope.mapaLuzUrbe(r: Rect, paso: Float, color: (Offset) -> Color) {
    if (r.width < 1f || r.height < 1f) return
    val nx = ceil(r.width / paso).toInt() + 1
    val ny = ceil(r.height / paso).toInt() + 1
    val img = ImageBitmap(nx, ny)
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(img), Size(nx.toFloat(), ny.toFloat())) {
        for (j in 0 until ny) for (i in 0 until nx) {
            drawRect(color(Offset(r.left + i * paso, r.top + j * paso)), Offset(i.toFloat(), j.toFloat()), Size(1f, 1f))
        }
    }
    val x0 = floor(r.left - paso / 2f).roundToInt(); val y0 = floor(r.top - paso / 2f).roundToInt()
    clipRect(r.left, r.top, r.right, r.bottom) {
        drawImage(img, IntOffset.Zero, IntSize(nx, ny), IntOffset(x0, y0), IntSize((nx * paso).roundToInt(), (ny * paso).roundToInt()), filterQuality = FilterQuality.Low)
    }
}

/** Una mancha de contorno irregular (un desconchón, una mancha de agua) alrededor de [c], de [rx] por [ry]. */
internal fun manchaUrbe(c: Offset, rx: Float, ry: Float, semilla: Int, puntas: Int = 11): Path = Path().apply {
    for (k in 0 until puntas) {
        val a = 2.0 * Math.PI * k / puntas
        val f = 0.72f + 0.46f * azar(semilla, k)
        val p = Offset(c.x + rx * f * kotlin.math.cos(a).toFloat(), c.y + ry * f * kotlin.math.sin(a).toFloat())
        if (k == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
    }
    close()
}

/**
 * El rincón de la libreta de Urbe, sin el cuaderno: el muro de la calle con su luz, los desconchones, el cable con su caja de
 * empalme, el farol de brazo, la puerta del bar, el zócalo, los sampietrini, la caja de botellas, las ménsulas, la repisa de
 * mármol y lo que hay en ella. Se pinta una vez en la imagen guardada ([MuebleLibretaUrbe]).
 */
internal object RinconLibretaUrbe {

    fun DrawScope.rincon(s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        muro(s, l)
        cable(s, l)
        farol(s, l)
        zocaloYSuelo(s, l)
        puerta(s, l)
        mensulas(s, l)
        repisa(s, l)
        caja(s, l)
        vaso(s, l)
        tazzina(s, l)
        s.diario?.let { diario(s, l, it) }
    }

    /** Lo que va delante del cuaderno: el lápiz en el canto de la repisa. */
    fun DrawScope.delante(s: SitioLibretaUrbe, l: LuzLibretaUrbe) = lapiz(s, l)

    // ---------------------------------------------------------------- el muro

    private fun DrawScope.muro(s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        val U = s.U
        val r = Rect(0f, 0f, s.w, s.zocalo)
        if (!l.oscuro) {
            // Al sol, de arriba (más encendido) abajo (más hondo); la cuña de sombra va encima, con borde nítido.
            drawRect(Brush.verticalGradient(listOf(P.ESTUCO_SOL, P.ESTUCO, P.ESTUCO_BAJO), 0f, s.zocalo), r.topLeft, r.size)
        } else {
            mapaLuzUrbe(r, 4f * U) { p -> l.c(P.ESTUCO, p, pared = true) }
        }
        // El estuco, de llanas de distinto tono, y las aguas que bajan.
        val claro = if (l.oscuro) l.noche(P.ESTUCO_SOL, 0.2f, 0f) else P.ESTUCO_SOL
        val hondo = if (l.oscuro) P.HONDO else P.ESTUCO_SOMBRA
        pinceladas(r, hondo, 4101, 46, U * 1.6f, if (l.oscuro) 0.025f else 0.07f)
        pinceladas(r, claro, 4102, 34, U * 1.8f, if (l.oscuro) 0.035f else 0.09f)
        listOf(0.18f to 0.55f, 0.64f to 0.35f).forEachIndexed { k, (fx, fy) ->
            val c = Offset(s.w * fx, s.zocalo * fy)
            drawPath(manchaUrbe(c, 30f * U, 22f * U, 4110 + k, 9), hondo.copy(alpha = if (l.oscuro) 0.03f else 0.06f))
        }
        // Los desconchones: el ladrillo, con el borde de enlucido y la sombra del estuco que queda encima.
        desconchon(s, l, Offset(s.farol.x + 12f * U, 116f * U), 24f * U, 14f * U, 4120)
        desconchon(s, l, Offset(s.jamba - 40f * U, 60f * U), 15f * U, 10f * U, 4121)
        desconchon(s, l, Offset(minOf(s.jamba - 30f * U, s.cx + 112f * U), 150f * U), 11f * U, 7f * U, 4122)
        if (!l.oscuro) cuna(s, r)
    }

    /** La cuña de sombra de la casa de enfrente, arriba a la derecha, con el borde de las tejas que la recorta. */
    private fun DrawScope.cuna(s: SitioLibretaUrbe, r: Rect) {
        val U = s.U
        val borde = Path().apply {
            moveTo(-2f, -2f)
            var x = -2f
            lineTo(x, s.cunaY(x))
            // Las tejas del alero de enfrente: cada teja deja en el borde de la sombra una onda redonda.
            while (x < s.w + 10f * U) {
                quadraticTo(x + 3.2f * U, s.cunaY(x + 3.2f * U) + 3.4f * U, x + 6.4f * U, s.cunaY(x + 6.4f * U))
                x += 6.4f * U
            }
            lineTo(s.w + 10f * U, -2f); close()
        }
        clipRect(r.left, r.top, r.right, r.bottom) {
            // Más honda arriba; abajo, junto al borde, la devuelve un poco la calle al sol.
            drawPath(borde, Brush.verticalGradient(listOf(mezcla(P.ESTUCO_SOMBRA, P.SOMBRA, 0.1f), P.ESTUCO_SOMBRA, mezcla(P.ESTUCO_SOMBRA, P.ESTUCO, 0.14f)), 0f, s.zocalo * 0.6f))
            pinceladas(Rect(s.cx, 0f, s.w, s.zocalo * 0.55f), P.SOMBRA, 4130, 14, U * 1.6f, 0.05f)
        }
    }

    /** Un desconchón: el estuco caído deja ver el ladrillo, con su borde de enlucido blanco y la sombra del estuco arriba. */
    private fun DrawScope.desconchon(s: SitioLibretaUrbe, l: LuzLibretaUrbe, c: Offset, rx: Float, ry: Float, semilla: Int) {
        val U = s.U
        val borde = manchaUrbe(c, rx * 1.2f, ry * 1.25f, semilla, 12)
        val hueco = manchaUrbe(c, rx, ry, semilla + 50, 12)
        drawPath(borde, l.c(P.ENLUCIDO, c))
        drawPath(hueco, l.c(P.LADRILLO, c))
        clipPath(hueco) {
            val junta = l.c(P.JUNTA, c).copy(alpha = 0.85f)
            var y = c.y - ry * 1.3f; var fila = 0
            while (y < c.y + ry * 1.3f) {
                drawLine(junta, Offset(c.x - rx * 1.3f, y), Offset(c.x + rx * 1.3f, y), 0.9f * U)
                var x = c.x - rx * 1.3f + (if (fila % 2 == 0) 0f else 4.5f * U)
                while (x < c.x + rx * 1.3f) { drawLine(junta, Offset(x, y), Offset(x, y + 4.2f * U), 0.8f * U); x += 9f * U }
                // Un ladrillo más oscuro de cada tanto.
                drawRect(l.c(mezcla(P.LADRILLO, P.HONDO, 0.25f), c).copy(alpha = 0.5f), Offset(c.x - rx + azar(semilla, fila) * rx, y + 0.5f * U), Size(8f * U, 3.4f * U))
                y += 4.2f * U; fila++
            }
            // La sombra del estuco que queda encima, en el ladrillo.
            drawPath(manchaUrbe(c + Offset(1.6f * U, 2.2f * U), rx, ry, semilla + 50, 12), Color.Transparent)
            drawRect(l.sombra(if (l.oscuro) 0.4f else 0.32f), Offset(c.x - rx * 1.4f, c.y - ry * 1.4f), Size(rx * 2.8f, ry * 0.55f))
        }
        drawPath(hueco, l.sombra(0.35f), style = Stroke(0.9f * U))
    }

    // ---------------------------------------------------------------- el cable y el farol

    private fun DrawScope.cable(s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        val U = s.U
        val caja = Offset(s.jamba - 30f * U, 16f * U)
        val a = Path().apply {
            moveTo(-4f, 44f * U)
            quadraticTo(s.placa.x * 0.5f, 49f * U, s.placa.x - 1f * U, s.placa.y - 6f * U)
            lineTo(s.placa.x + 5f * U, 12f * U)
            quadraticTo((s.placa.x + caja.x) / 2f, 15f * U, caja.x - 6f * U, caja.y)
        }
        val b = Path().apply { moveTo(caja.x + 6f * U, caja.y + 2f * U); quadraticTo(caja.x + 18f * U, caja.y + 4f * U, s.jamba + 1f * U, 30f * U) }
        val color = l.c(P.HIERRO, Offset(s.cx, 18f * U))
        if (!l.oscuro) clipRect(0f, 0f, s.cx - 12f * U, s.h) {
            drawPath(Path().apply { addPath(a, Offset(1.6f * U, 2.4f * U)) }, l.sombra(0.22f), style = Stroke(1.6f * U))
        }
        listOf(a, b).forEach { p -> drawPath(p, color, style = Stroke(1.7f * U, cap = StrokeCap.Round)) }
        // Las grapas que lo sujetan al muro.
        listOf(0.3f, 0.62f).forEach { f ->
            val x = s.placa.x + (caja.x - s.placa.x) * f
            drawRect(l.c(P.ALUMINIO, Offset(x, 14f * U)), Offset(x - 1f * U, 12.5f * U), Size(2f * U, 3.6f * U))
        }
        // La caja de empalme, gris, con su tapa.
        val r = Rect(caja.x - 7f * U, caja.y - 8f * U, caja.x + 7f * U, caja.y + 8f * U)
        if (!l.oscuro) drawRect(l.sombra(0.25f), r.topLeft + Offset(2f * U, 2.6f * U), r.size)
        drawRect(l.c(P.ALUMINIO_OSC, caja, 2f), r.topLeft, r.size)
        drawRect(l.c(P.ALUMINIO, caja, 2f), r.topLeft + Offset(1.2f * U, 1.2f * U), Size(r.width - 2.4f * U, r.height - 2.4f * U))
        drawLine(l.filo(r.topLeft, 0.5f, 2f), r.topLeft, Offset(r.right, r.top), 0.8f * U)
        listOf(Offset(r.left + 3f * U, r.top + 3f * U), Offset(r.right - 3f * U, r.bottom - 3f * U)).forEach { drawCircle(l.c(P.ALUMINIO_OSC, caja), 0.9f * U, it) }
    }

    /** El farol de brazo: la placa, el brazo con su voluta, el tejadillo, el vidrio (de noche, la bombilla encendida) y el remate. */
    private fun DrawScope.farol(s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        val U = s.U
        val pl = s.placa; val f = s.farol
        val hierro = l.c(P.HIERRO, f, 20f)
        val filo = if (l.oscuro) P.BOMBILLA.copy(alpha = 0.55f) else l.filo(f, 0.5f, 20f)
        val top = f.y - 22f * U
        val techo = Path().apply {
            moveTo(f.x - 3f * U, top - 5f * U); lineTo(f.x + 3f * U, top - 5f * U); lineTo(f.x + 13f * U, top + 2f * U); lineTo(f.x - 13f * U, top + 2f * U); close()
        }
        // El cuerpo: un tronco de pirámide al revés, con dos vidrios de frente separados por el montante; el remate de abajo.
        val cuerpo = Path().apply {
            moveTo(f.x - 11f * U, top + 2f * U); lineTo(f.x + 11f * U, top + 2f * U); lineTo(f.x + 7.5f * U, top + 27f * U); lineTo(f.x - 7.5f * U, top + 27f * U); close()
        }
        val pie = Path().apply { moveTo(f.x - 7.5f * U, top + 27f * U); lineTo(f.x + 7.5f * U, top + 27f * U); lineTo(f.x + 2f * U, top + 33f * U); lineTo(f.x - 2f * U, top + 33f * U); close() }
        // La sombra en el muro (de día, a la derecha y abajo), con la forma del farol, del gancho y del brazo.
        if (!l.oscuro) {
            val so = Offset(10f * U, 8f * U)
            val sombra = l.sombra(0.22f)
            drawPath(Path().apply { addPath(techo, so); addPath(cuerpo, so); addPath(pie, so) }, sombra)
            drawLine(sombra, Offset(f.x, pl.y) + so, Offset(f.x, top - 4f * U) + so, 1.4f * U)
            drawLine(sombra, Offset(pl.x + 3f * U, pl.y + 2.4f * U), Offset(f.x, pl.y) + so, 2.2f * U)
        }
        // La placa y el brazo, con la voluta que lo sostiene y la bola del remate.
        drawRoundRect(hierro, Offset(pl.x - 3f * U, pl.y - 8f * U), Size(6f * U, 18f * U), CornerRadius(1.5f * U))
        drawLine(hierro, Offset(pl.x, pl.y), Offset(f.x + 2f * U, pl.y), 2.4f * U)
        drawCircle(hierro, 2.2f * U, Offset(pl.x + 2f * U, pl.y))
        val voluta = Path().apply {
            moveTo(pl.x + 1f * U, pl.y + 9f * U)
            cubicTo(pl.x + 10f * U, pl.y + 9f * U, pl.x + 9f * U, pl.y + 1f * U, pl.x + 18f * U, pl.y + 1f * U)
        }
        drawPath(voluta, hierro, style = Stroke(1.6f * U))
        drawCircle(hierro, 2.4f * U, Offset(pl.x + 4f * U, pl.y + 7.5f * U), style = Stroke(1.2f * U))
        drawLine(filo, Offset(pl.x, pl.y - 1.1f * U), Offset(f.x, pl.y - 1.1f * U), 0.6f * U)
        // El gancho y el tejadillo, con su remate.
        drawLine(hierro, Offset(f.x, pl.y), Offset(f.x, top - 4f * U), 1.4f * U)
        drawPath(techo, hierro)
        drawLine(filo, Offset(f.x - 3f * U, top - 5f * U), Offset(f.x - 13f * U, top + 2f * U), 0.8f * U)
        drawCircle(hierro, 1.8f * U, Offset(f.x, top - 6.5f * U))
        if (l.oscuro) {
            // Encendido: la luz tiene el vidrio por fuente; un halo corto alrededor.
            drawCircle(Brush.radialGradient(listOf(P.BOMBILLA.copy(alpha = 0.34f), P.BOMBILLA.copy(alpha = 0.1f), Color.Transparent), f, 26f * U), 26f * U, f)
            drawPath(cuerpo, Brush.radialGradient(listOf(P.LLAMA, P.BOMBILLA, mezcla(P.BOMBILLA, Color(0xFFB0602A), 0.5f)), f + Offset(0f, 2f * U), 14f * U))
            drawOval(Color.White.copy(alpha = 0.85f), Offset(f.x - 2.6f * U, f.y - 2f * U), Size(5.2f * U, 6.4f * U))
            // El tejadillo, encendido por debajo.
            drawLine(P.BOMBILLA.copy(alpha = 0.75f), Offset(f.x - 12f * U, top + 2.6f * U), Offset(f.x + 12f * U, top + 2.6f * U), 0.9f * U)
        } else {
            drawPath(cuerpo, Brush.linearGradient(listOf(mezcla(P.VIDRIO_BRILLO, P.SOL, 0.35f), mezcla(P.VIDRIO, P.ESTUCO_SOMBRA, 0.3f)), Offset(f.x - 11f * U, top), Offset(f.x + 8f * U, top + 27f * U)))
            // La bombilla apagada, que se ve a través del vidrio.
            drawOval(mezcla(P.LOZA, P.VIDRIO, 0.3f), Offset(f.x - 2.6f * U, f.y - 2f * U), Size(5.2f * U, 6.4f * U))
            drawLine(Color.White.copy(alpha = 0.5f), Offset(f.x - 8f * U, top + 4f * U), Offset(f.x - 5.6f * U, top + 22f * U), 1f * U)
        }
        drawPath(cuerpo, hierro, style = Stroke(1.3f * U))
        drawLine(hierro, Offset(f.x, top + 2f * U), Offset(f.x, top + 27f * U), 1.1f * U)
        drawLine(hierro, Offset(f.x - 9.6f * U, top + 11f * U), Offset(f.x + 9.6f * U, top + 11f * U), 0.6f * U)
        drawPath(pie, hierro)
        drawCircle(hierro, 1.6f * U, Offset(f.x, top + 34.5f * U))
        if (l.oscuro) drawLine(P.BOMBILLA.copy(alpha = 0.7f), Offset(f.x - 7f * U, top + 27.6f * U), Offset(f.x + 7f * U, top + 27.6f * U), 0.7f * U)
    }

    // ---------------------------------------------------------------- el zócalo y el suelo

    private fun DrawScope.zocaloYSuelo(s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        val U = s.U
        val z = Rect(0f, s.zocalo, s.w, s.suelo)
        if (l.oscuro) mapaLuzUrbe(z, 4f * U) { p -> l.c(P.TRAVERTINO, p, 3f, pared = true) }
        else drawRect(Brush.verticalGradient(listOf(P.TRAVERTINO, mezcla(P.TRAVERTINO, P.SOMBRA, 0.12f)), z.top, z.bottom), z.topLeft, z.size)
        // El remate: el bocel con su filo y la sombra que echa debajo.
        drawRect(l.c(mezcla(P.TRAVERTINO, Color.White, 0.25f), Offset(s.cx, s.zocalo), 6f), Offset(0f, s.zocalo), Size(s.w, 3f * U))
        drawLine(l.filo(Offset(s.cx * 0.6f, s.zocalo), 0.6f, 6f), Offset(0f, s.zocalo + 0.4f * U), Offset(s.w, s.zocalo + 0.4f * U), 0.7f * U)
        drawRect(l.sombra(0.22f), Offset(0f, s.zocalo + 3f * U), Size(s.w, 1.6f * U))
        // Las juntas de las losas, los poros y alguna mancha.
        val junta = l.c(P.TRAVERTINO_OSC, Offset(s.cx, s.zocalo + 12f * U), 3f)
        var x = -20f * U + 30f * U * azar(4140, 0); var k = 0
        while (x < s.w) {
            drawLine(junta, Offset(x, s.zocalo + 3f * U), Offset(x, s.suelo), 0.9f * U)
            x += (58f + 22f * azar(4140, ++k)) * U
        }
        val poro = l.c(P.PORO, Offset(s.cx, s.zocalo + 14f * U), 3f).copy(alpha = 0.6f)
        for (j in 0 until (s.w / (6f * U)).toInt()) {
            val px = s.w * azar(4141, j); val py = s.zocalo + 6f * U + (s.suelo - s.zocalo - 9f * U) * azar(4142, j)
            drawLine(poro, Offset(px, py), Offset(px + (1.4f + 3f * azar(4143, j)) * U, py), 0.8f * U)
        }
        // Los sampietrini, en dos hileras (la de delante, más grande), cada uno con su luz.
        drawRect(l.c(P.ADOQUIN_JUNTA, Offset(s.cx, s.suelo + 6f * U), 16f), Offset(0f, s.suelo), Size(s.w, s.h - s.suelo))
        drawRect(l.sombra(0.3f), Offset(0f, s.suelo), Size(s.w, 1.5f * U))
        hilera(s, l, s.suelo + 0.8f * U, 5f * U, 7.5f * U, 0)
        hilera(s, l, s.suelo + 6.6f * U, 6.6f * U, 9.5f * U, 1)
    }

    /** Una hilera de sampietrini; de noche, la luz del bar sale por la puerta y se abre por el suelo hacia aquí y a la izquierda. */
    private fun DrawScope.hilera(s: SitioLibretaUrbe, l: LuzLibretaUrbe, y: Float, alto: Float, ancho: Float, fila: Int) {
        val U = s.U
        var x = -ancho * azar(4150, fila)
        var k = 0
        while (x < s.w) {
            val a = ancho * (0.82f + 0.3f * azar(4151 + fila, k))
            val c = Offset(x + a / 2f, y + alto / 2f)
            val base = mezcla(P.ADOQUIN, if (k % 3 == 0) P.TRAVERTINO_OSC else P.ADOQUIN_JUNTA, 0.18f * azar(4152 + fila, k))
            val color = if (l.oscuro) l.noche(base, s.calido(c) * 0.7f, enLuzDelBar(s, c)) else l.c(base, c, 16f)
            drawRoundRect(color, Offset(x + 0.5f * U, y), Size(a - 1f * U, alto), CornerRadius(1.6f * U))
            drawLine((if (l.oscuro) P.FRIO else P.SOL).copy(alpha = if (l.oscuro) 0.35f * enLuzDelBar(s, c) else 0.28f), Offset(x + 1.4f * U, y + 0.6f * U), Offset(x + a - 1.8f * U, y + 0.6f * U), 0.7f * U)
            x += a; k++
        }
    }

    /**
     * La luz del bar en el suelo: el paño que sale del vidrio y se abre hacia delante y a la izquierda, partido por la sombra del
     * marco de la puerta (una raya oscura que baja en la misma dirección).
     */
    private fun enLuzDelBar(s: SitioLibretaUrbe, p: Offset): Float {
        val U = s.U
        val hondo = ((p.y - s.suelo) / U).coerceAtLeast(0f)
        val borde = s.vidrio - hondo * 2.6f * U
        val dentro = ((p.x - borde) / (10f * U) + 0.5f).coerceIn(0f, 1f)
        val marco = s.marco - hondo * 2.6f * U
        val sombraMarco = if (kotlin.math.abs(p.x - marco) < 3f * U) 0.45f else 1f
        return (0.85f * dentro * sombraMarco).coerceAtLeast(s.frio(p, 16f) * 0.6f)
    }

    // ---------------------------------------------------------------- la puerta del bar

    private fun DrawScope.puerta(s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        val U = s.U
        val alto = s.suelo
        // El vidrio: de día, la calle en sombra reflejada con un brillo; de noche, la luz blanca y fría de dentro.
        val v = Rect(s.vidrio, 0f, s.w + 1f, alto)
        if (l.oscuro) {
            // Dentro del bar, la luz blanca y fría está al fondo y abajo, sobre la barra: arriba el vidrio queda oscuro (la pared del
            // fondo en penumbra, el estante alto y sus botellas apenas), se aclara hacia la barra y, más adentro, a la derecha, hay
            // un charco de luz sobre ella; debajo, el frente de la barra y el suelo, otra vez en penumbra. Todo un poco borroso
            // detrás del vidrio, y nada tan claro como la etiqueta del cuaderno.
            val fondo = Size(v.width, 150f * U)
            drawRect(Brush.verticalGradient(listOf(Color(0xFF1D2430), Color(0xFF263241), Color(0xFF3A4B5E), Color(0xFF61788E)), 0f, 150f * U), v.topLeft, fondo)
            drawRect(Brush.radialGradient(listOf(Color(0xFF9CB4C9).copy(alpha = 0.75f), Color(0xFF7E97AE).copy(alpha = 0.3f), Color.Transparent),
                Offset(v.right + 8f * U, 140f * U), 52f * U), v.topLeft, fondo)
            listOf(58f, 90f).forEachIndexed { k, y ->
                val a = if (k == 0) 0.22f else 0.42f
                for (q in 0 until 6) {
                    val bx = v.left + 4f * U + q * 7f * U + 2f * U * azar(4300 + k, q)
                    val ba = (8f + 6f * azar(4302 + k, q)) * U
                    val tono = listOf(Color(0xFF7E9A8E), Color(0xFFA89276), Color(0xFF8FA3B6), Color(0xFF9A8AA0))[(q + k) % 4]
                    drawRoundRect(tono.copy(alpha = a), Offset(bx, y * U - ba), Size(4.2f * U, ba), CornerRadius(1.6f * U))
                }
                drawRect(Color(0xFF52667A).copy(alpha = a + 0.2f), Offset(v.left, y * U), Size(v.width, 2.2f * U))
                drawRect(Color(0xFF151B24).copy(alpha = 0.4f), Offset(v.left, y * U + 2.2f * U), Size(v.width, 2.4f * U))
            }
            drawRect(Brush.verticalGradient(listOf(Color(0xFF46596C), Color(0xFF232D39)), 150f * U, alto), Offset(v.left, 150f * U), Size(v.width, alto - 150f * U))
            drawRect(Brush.horizontalGradient(listOf(Color(0xFF768C9F), Color(0xFF9CB2C4)), v.left, v.right), Offset(v.left, 150f * U), Size(v.width, 1.6f * U))
            drawRect(Color(0xFF5E7489), Offset(v.left, 150f * U + 1.6f * U), Size(v.width, 3f * U))
            // La sombra del marco en el vidrio, a la izquierda, y el reflejo de la calle: una raya en diagonal, apenas.
            drawRect(Brush.horizontalGradient(listOf(Color(0xFF0E1218).copy(alpha = 0.45f), Color.Transparent), v.left, v.left + 9f * U), v.topLeft, Size(9f * U, alto))
            drawLine(Color.White.copy(alpha = 0.06f), Offset(v.left + 26f * U, 30f * U), Offset(v.left + 40f * U, 128f * U), 6f * U)
        } else {
            drawRect(Brush.verticalGradient(listOf(mezcla(P.VIDRIO, P.VIDRIO_BRILLO, 0.35f), P.VIDRIO, mezcla(P.VIDRIO, P.HIERRO, 0.3f)), 0f, alto), v.topLeft, v.size)
            // El reflejo del muro de enfrente, al sol, arriba, y la sombra de la jamba en el vidrio.
            drawRect(mezcla(P.VIDRIO, P.ESTUCO, 0.35f), Offset(v.left, 0f), Size(v.width, 22f * U))
            drawRect(l.sombra(0.3f), v.topLeft, Size(6f * U, v.height))
            drawLine(Color.White.copy(alpha = 0.22f), Offset(v.left + 18f * U, 40f * U), Offset(v.left + 30f * U, 120f * U), 5f * U)
        }
        // El tirador de acero, vertical, con sus dos soportes.
        val tx = s.vidrio + 13f * U
        if (tx < s.w - 2f * U) {
            val acero = if (l.oscuro) mezcla(P.ACERO, P.HONDO, 0.55f) else P.ACERO
            listOf(112f, 168f).forEach { y -> drawRect(acero, Offset(tx - 4f * U, y * U - 1f * U), Size(4f * U, 2f * U)) }
            drawRoundRect(acero, Offset(tx - 1.6f * U, 104f * U), Size(3.2f * U, 72f * U), CornerRadius(1.6f * U))
            drawLine(if (l.oscuro) P.HONDO.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.6f), Offset(tx - 0.6f * U, 106f * U), Offset(tx - 0.6f * U, 174f * U), 0.7f * U)
        }
        // El marco de aluminio: de noche, silueta con un filo frío.
        val m = Rect(s.marco, 0f, s.vidrio, alto)
        drawRect(if (l.oscuro) mezcla(P.ALUMINIO_OSC, P.HONDO, 0.5f) else P.ALUMINIO_OSC, m.topLeft, m.size)
        // Su filo junto al vidrio: de noche, frío abajo, donde está la luz, y casi nada arriba.
        if (l.oscuro) drawLine(Brush.verticalGradient(listOf(P.FRIO.copy(alpha = 0.08f), P.FRIO.copy(alpha = 0.5f)), 30f * U, alto), Offset(m.right - 0.6f * U, 0f), Offset(m.right - 0.6f * U, alto), 0.8f * U)
        else drawLine(Color.White.copy(alpha = 0.35f), Offset(m.right - 0.6f * U, 0f), Offset(m.right - 0.6f * U, alto), 0.8f * U)
        drawRect(if (l.oscuro) mezcla(P.ALUMINIO, P.HONDO, 0.4f) else P.ALUMINIO, Offset(s.marco, alto - 9f * U), Size(s.w - s.marco + 1f, 9f * U))
        // El derrame de la jamba (mira a la puerta): de día en sombra; de noche, el plano que más luz fría recibe (abajo, a la altura
        // de la luz del bar; arriba se hunde).
        val d = Rect(s.derrame, 0f, s.marco, alto)
        if (l.oscuro) drawRect(Brush.verticalGradient(listOf(mezcla(frioUrbe(mezcla(P.TRAVERTINO, P.HONDO, 0.25f)), P.HONDO, 0.55f), frioUrbe(mezcla(P.TRAVERTINO, P.HONDO, 0.25f)),
            frioUrbe(P.TRAVERTINO)), 0f, alto), d.topLeft, d.size)
        else drawRect(mezcla(P.TRAVERTINO, P.SOMBRA, 0.42f), d.topLeft, d.size)
        // La cara de la jamba, con sus poros, el filo de su canto y la sombra que echa en el muro. De noche, la luz del bar la pinta
        // de frío desde el canto de la derecha y desde abajo.
        val j = Rect(s.jamba, 0f, s.derrame, alto)
        if (!l.oscuro) {
            drawRect(l.sombra(0.12f), Offset(j.left - 4f * U, 0f), Size(4f * U, alto))
            drawRect(Brush.verticalGradient(listOf(l.c(P.TRAVERTINO, Offset(j.center.x, 10f * U), 5f), l.c(P.TRAVERTINO, Offset(j.center.x, 60f * U), 5f),
                l.c(P.TRAVERTINO, Offset(j.center.x, alto), 5f)), 0f, alto), j.topLeft, j.size)
        } else mapaLuzUrbe(j, 3f * U) { p ->
            val abajo = ((p.y - 50f * U) / (130f * U)).coerceIn(0f, 1f)
            val canto = ((p.x - j.left) / j.width).coerceIn(0f, 1f)
            l.noche(P.TRAVERTINO, s.calido(p), (s.frio(p, 5f) * (0.35f + 0.9f * abajo) + 0.3f * canto * canto * abajo).coerceAtMost(0.75f))
        }
        val poro = l.c(P.PORO, Offset(j.center.x, 120f * U), 5f).copy(alpha = 0.55f)
        for (k in 0 until 26) {
            val py = alto * azar(4160, k); val px = j.left + 1.5f * U + (j.width - 5f * U) * azar(4161, k)
            drawLine(poro, Offset(px, py), Offset(px + (1.2f + 2.4f * azar(4162, k)) * U, py), 0.7f * U)
        }
        drawLine(l.filo(Offset(j.left, 120f * U), 0.55f, 5f), Offset(j.left + 0.5f * U, 0f), Offset(j.left + 0.5f * U, alto), 0.8f * U)
        if (l.oscuro) drawLine(Brush.verticalGradient(listOf(P.FRIO.copy(alpha = 0.1f), P.FRIO.copy(alpha = 0.5f)), 30f * U, alto), Offset(j.right - 0.5f * U, 0f), Offset(j.right - 0.5f * U, alto), 0.8f * U)
        // El escalón de travertino de la puerta.
        val esc = Rect(s.jamba - 2f * U, alto - 3f * U, s.w + 1f, alto + 3f * U)
        drawRect(if (l.oscuro) frioUrbe(mezcla(P.TRAVERTINO, P.HONDO, 0.2f)) else mezcla(P.TRAVERTINO, Color.White, 0.15f), esc.topLeft, esc.size)
        drawRect(l.sombra(0.3f), Offset(esc.left, esc.bottom), Size(esc.width, 1.4f * U))
    }

    // ---------------------------------------------------------------- la repisa y sus ménsulas

    /** Los colores de algo largo a lo ancho, tomados en [n] puntos, para un degradado sin escalones. */
    private fun colores(s: SitioLibretaUrbe, l: LuzLibretaUrbe, base: Color, y: Float, delante: Float, x0: Float, x1: Float, n: Int = 9): List<Color> =
        List(n) { k -> l.c(base, Offset(x0 + (x1 - x0) * k / (n - 1), y), delante) }

    /**
     * Las ménsulas de hierro verde del quiosco: la pletina atornillada al muro, el brazo bajo la repisa y la ese que los une, con su
     * voluta abajo y su rizo arriba; su sombra en el muro (de día, a la derecha y abajo; de noche, la del farol, más corta).
     */
    private fun DrawScope.mensulas(s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        val U = s.U
        s.mensulas.forEach { x ->
            if (x > s.repisaDer - 14f * U) return@forEach
            val top = s.repisaPie; val bot = s.zocalo - 2f * U
            val ese = Path().apply {
                moveTo(x + 10.5f * U, top + 1.2f * U)
                cubicTo(x + 10.5f * U, top + 10f * U, x + 1.2f * U, top + 6f * U, x + 1.6f * U, bot - 6.2f * U)
            }
            val voluta = Offset(x + 3.8f * U, bot - 5f * U)
            val rizo = Offset(x + 10.2f * U, top + 4.2f * U)
            val grueso = 1.8f * U
            val so = if (l.oscuro) Offset(3f * U, 1.6f * U) else Offset(4.5f * U, 3.2f * U)
            val sombra = l.sombra(if (l.oscuro) 0.4f else 0.26f)
            drawLine(sombra, Offset(x, top) + so, Offset(x, bot) + so, grueso)
            drawPath(Path().apply { addPath(ese, so) }, sombra, style = Stroke(grueso))
            drawCircle(sombra, 2.6f * U, voluta + so, style = Stroke(1.4f * U))
            val c = Offset(x, (top + bot) / 2f)
            val color = l.c(P.VERDE, c, 6f)
            drawLine(color, Offset(x, top), Offset(x, bot), grueso)
            drawLine(color, Offset(x - 0.9f * U, top + 0.9f * U), Offset(x + 11.4f * U, top + 0.9f * U), grueso)
            drawPath(ese, color, style = Stroke(grueso, cap = StrokeCap.Round))
            drawCircle(color, 2.6f * U, voluta, style = Stroke(1.4f * U))
            drawCircle(color, 1.5f * U, rizo, style = Stroke(1.1f * U))
            // El filo de luz de la pletina y de la ese (de noche, el frío del bar del otro lado); los tornillos.
            drawLine(l.filo(c, 0.5f, 6f), Offset(x - 0.6f * U, top + 1.8f * U), Offset(x - 0.6f * U, bot), 0.6f * U)
            drawPath(ese, l.filo(c, 0.35f, 6f), style = Stroke(0.5f * U))
            if (l.oscuro) drawLine(l.filoFrio(c, 0.6f, 6f), Offset(x + 0.7f * U, top + 1.8f * U), Offset(x + 0.7f * U, bot), 0.5f * U)
            val tornillo = l.c(P.VERDE_LUZ, c, 6f)
            drawCircle(tornillo, 0.9f * U, Offset(x, top + 5f * U)); drawCircle(tornillo, 0.9f * U, Offset(x, bot - 2f * U))
        }
    }

    private fun DrawScope.repisa(s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        val U = s.U
        val x0 = -2f; val x1 = s.repisaDer
        // La sombra que la repisa echa en el muro, debajo (de día, más larga a la derecha).
        if (!l.oscuro) drawRect(Brush.verticalGradient(listOf(l.sombra(0.34f), l.sombra(0f)), s.repisaPie, s.repisaPie + 9f * U), Offset(x0 + 5f * U, s.repisaPie), Size(x1 - x0, 9f * U))
        else drawRect(Brush.verticalGradient(listOf(l.sombra(0.45f), l.sombra(0f)), s.repisaPie, s.repisaPie + 6f * U), Offset(x0, s.repisaPie), Size(x1 - x0, 6f * U))
        // La cara de arriba en escorzo y el canto redondo, de mármol, con la luz del momento a lo ancho.
        val arriba = Rect(x0, s.repisaFondo, x1, s.repisaFrente)
        drawRect(Brush.horizontalGradient(colores(s, l, P.MARMOL, (s.repisaFondo + s.repisaFrente) / 2f, 8f, x0, x1), x0, x1), arriba.topLeft, arriba.size)
        val canto = Rect(x0, s.repisaFrente, x1, s.repisaPie)
        drawRect(Brush.horizontalGradient(colores(s, l, P.MARMOL_CANTO, s.repisaFrente + 4f * U, 12f, x0, x1), x0, x1), canto.topLeft, canto.size)
        drawRect(l.sombra(if (l.oscuro) 0.3f else 0.16f), Offset(x0, s.repisaPie - 2.4f * U), Size(x1 - x0, 2.4f * U))
        // El fondo de la repisa contra el muro, el bocel con su filo de luz y las vetas.
        drawLine(l.sombra(0.4f), Offset(x0, s.repisaFondo + 0.4f * U), Offset(x1, s.repisaFondo + 0.4f * U), 1f * U)
        drawRect(Brush.horizontalGradient(List(9) { k -> l.filo(Offset(x0 + (x1 - x0) * k / 8f, s.repisaFrente), 0.75f, 14f) }, x0, x1),
            Offset(x0, s.repisaFrente - 0.2f * U), Size(x1 - x0, 1.4f * U))
        val veta = l.c(P.VETA, Offset(s.cx, s.repisaFrente), 10f).copy(alpha = 0.45f)
        clipRect(x0, s.repisaFondo, x1, s.repisaPie) {
            for (k in 0 until (s.w / (34f * U)).toInt() + 1) {
                val vx = s.w * azar(4170, k)
                drawPath(Path().apply {
                    moveTo(vx, s.repisaFondo); cubicTo(vx + 10f * U, s.repisaFondo + 3f * U, vx - 6f * U, s.repisaFrente + 2f * U, vx + 14f * U, s.repisaPie)
                }, veta.copy(alpha = 0.18f + 0.3f * azar(4171, k)), style = Stroke((0.5f + 0.7f * azar(4172, k)) * U))
            }
        }
        // El extremo de la repisa junto a la jamba (mira a la derecha: de noche, a la luz del bar).
        val fin = Path().apply {
            moveTo(x1, s.repisaFondo); lineTo(x1 + 2.6f * U, s.repisaFondo - 1.2f * U); lineTo(x1 + 2.6f * U, s.repisaPie - 1.6f * U); lineTo(x1, s.repisaPie); close()
        }
        drawPath(fin, if (l.oscuro) l.noche(P.MARMOL_CANTO, 0f, 0.95f) else mezcla(P.MARMOL_CANTO, P.SOMBRA, 0.25f))
        if (l.oscuro) {
            // La punta de la repisa, junto a la puerta: la luz del bar la pinta de frío (la cara de arriba más que el canto, y el
            // bocel con su filo) y se apaga hacia el cuaderno.
            val largo = 30f * U
            drawRect(Brush.horizontalGradient(listOf(Color.Transparent, frioUrbe(P.MARMOL).copy(alpha = 0.6f)), x1 - largo, x1), Offset(x1 - largo, s.repisaFondo),
                Size(largo, s.repisaFrente - s.repisaFondo))
            drawRect(Brush.horizontalGradient(listOf(Color.Transparent, frioUrbe(P.MARMOL_CANTO).copy(alpha = 0.4f)), x1 - 0.7f * largo, x1), Offset(x1 - 0.7f * largo, s.repisaFrente),
                Size(0.7f * largo, s.repisaPie - s.repisaFrente))
            drawLine(Brush.horizontalGradient(listOf(Color.Transparent, P.FRIO.copy(alpha = 0.55f)), x1 - largo, x1), Offset(x1 - largo, s.repisaFrente + 0.3f * U),
                Offset(x1, s.repisaFrente + 0.3f * U), 0.8f * U)
        }
    }

    // ---------------------------------------------------------------- la caja de botellas

    private fun DrawScope.caja(s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        val U = s.U
        val r = s.caja
        if (r.left > s.jamba - 10f * U) return
        val d = 24f
        // La sombra en el zócalo y en el suelo.
        if (!l.oscuro) drawRect(l.sombra(0.28f), Offset(r.left + 6f * U, r.top + 4f * U), Size(r.width, r.height - 4f * U))
        drawOval(l.sombra(0.4f), Offset(r.left - 2f * U, r.bottom - 3f * U), Size(r.width + 6f * U, 5f * U))
        // Las botellas vacías: el cuello y el hombro asoman de la caja.
        for (k in 0 until 6) {
            val bx = r.left + r.width * (0.1f + 0.155f * k) + 1.5f * U * azar(4180, k)
            val ambar = k == 2
            val alto = (16f + 4f * azar(4181, k)) * U
            val base = if (ambar) P.AMBAR else P.BOTELLA
            val c = Offset(bx, r.top - 6f * U)
            val col = l.c(base, c, d)
            val cuello = Path().apply {
                moveTo(bx - 6.5f * U, r.top + 6f * U); cubicTo(bx - 6.5f * U, r.top - 4f * U, bx - 2.2f * U, r.top - 4f * U, bx - 2.2f * U, r.top + 6f * U - alto)
                lineTo(bx + 2.2f * U, r.top + 6f * U - alto); cubicTo(bx + 2.2f * U, r.top - 4f * U, bx + 6.5f * U, r.top - 4f * U, bx + 6.5f * U, r.top + 6f * U); close()
            }
            drawPath(cuello, col)
            drawRect(mezcla(col, Color.Black, 0.25f), Offset(bx - 2.8f * U, r.top + 4.8f * U - alto), Size(5.6f * U, 2.4f * U))
            // El brillo del vidrio: del lado del sol de día; de noche, el del farol o el frío del bar.
            if (!l.oscuro) drawLine(Color.White.copy(alpha = 0.5f), Offset(bx - 1.2f * U, r.top + 2f - alto + 9f * U), Offset(bx - 3.6f * U, r.top + 2f * U), 0.9f * U)
            else {
                drawLine(l.filoFrio(c, 0.9f, d), Offset(bx + 1.3f * U, r.top + 8f * U - alto), Offset(bx + 4.6f * U, r.top + 2f * U), 0.9f * U)
                drawLine(P.BOMBILLA.copy(alpha = 0.6f * s.calido(c)), Offset(bx - 1.3f * U, r.top + 8f * U - alto), Offset(bx - 4.6f * U, r.top + 2f * U), 0.8f * U)
            }
        }
        // La caja: los dos listones del frente con su hueco, los costados y el agarradero.
        val madera = colores(s, l, P.MADERA, r.center.y, d, r.left, r.right, 5)
        val oscura = colores(s, l, P.MADERA_OSC, r.center.y, d, r.left, r.right, 5)
        drawRect(Brush.horizontalGradient(oscura, r.left, r.right), Offset(r.left, r.top + 5f * U), Size(r.width, r.height - 5f * U))
        listOf(r.top to 13f, r.top + 19f * U to 14f).forEach { (y, alto) ->
            drawRect(Brush.horizontalGradient(madera, r.left, r.right), Offset(r.left, y), Size(r.width, alto * U))
            drawLine(l.filo(Offset(r.left + 10f * U, y), 0.5f, d), Offset(r.left, y + 0.5f * U), Offset(r.right, y + 0.5f * U), 0.7f * U)
            drawLine(l.sombra(0.3f), Offset(r.left, y + alto * U - 0.5f * U), Offset(r.right, y + alto * U - 0.5f * U), 0.8f * U)
            // La veta.
            for (k in 0 until 3) drawLine(mezcla(madera[2], P.MADERA_OSC, 0.4f).copy(alpha = 0.35f), Offset(r.left + 3f * U, y + (3f + 3.5f * k) * U),
                Offset(r.right - 3f * U, y + (3.6f + 3.5f * k) * U), 0.5f * U)
        }
        val agarre = Rect(r.center.x - 9f * U, r.top + 4f * U, r.center.x + 9f * U, r.top + 9f * U)
        drawRoundRect(l.c(P.HONDO, r.center, d), agarre.topLeft, agarre.size, CornerRadius(2.5f * U))
        listOf(r.left, r.right - 4f * U).forEach { x -> drawRect(Brush.horizontalGradient(oscura, r.left, r.right), Offset(x, r.top), Size(4f * U, r.height)) }
        if (l.oscuro) {
            // El lado derecho de la caja mira a la puerta: la luz del bar pinta de frío el listón de ese costado y el extremo de
            // las tablas, y se apaga hacia el medio.
            val ancho = 24f * U
            val frio = Brush.horizontalGradient(listOf(Color.Transparent, frioUrbe(P.MADERA).copy(alpha = 0.5f)), r.right - ancho, r.right)
            listOf(r.top to 13f, r.top + 19f * U to 14f).forEach { (y, alto) -> drawRect(frio, Offset(r.right - ancho, y), Size(ancho, alto * U)) }
            drawRect(Brush.verticalGradient(listOf(frioUrbe(P.MADERA_OSC).copy(alpha = 0.5f), frioUrbe(P.MADERA_OSC).copy(alpha = 0.75f)), r.top, r.bottom),
                Offset(r.right - 4f * U, r.top), Size(4f * U, r.height))
        }
        if (l.oscuro) drawLine(l.filoFrio(Offset(r.right, r.center.y), 0.8f, d), Offset(r.right - 0.5f * U, r.top), Offset(r.right - 0.5f * U, r.bottom), 0.9f * U)
    }

    // ---------------------------------------------------------------- lo de la repisa

    /** El vaso de agua: el muro que se ve a través, el agua, el culo grueso, el borde y el brillo. */
    private fun DrawScope.vaso(s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        val U = s.U
        val b = s.vaso
        if (b.x < 8f * U) return
        val d = 8f
        val forma = Path().apply {
            moveTo(b.x - 7.6f * U, b.y - 26f * U); lineTo(b.x + 7.6f * U, b.y - 26f * U); lineTo(b.x + 6.4f * U, b.y); lineTo(b.x - 6.4f * U, b.y); close()
        }
        if (!l.oscuro) drawPath(Path().apply { addPath(forma, Offset(6f * U, 2f * U)) }, l.sombra(0.12f))
        drawOval(l.sombra(0.3f), Offset(b.x - 7f * U, b.y - 1.6f * U), Size(17f * U, 3.4f * U))
        val vidrio = l.c(P.VASO, b + Offset(0f, -12f * U), d)
        drawPath(forma, vidrio.copy(alpha = 0.3f))
        // El agua: un poco más honda y con su menisco.
        drawPath(Path().apply { moveTo(b.x - 7f * U, b.y - 16f * U); lineTo(b.x + 7f * U, b.y - 16f * U); lineTo(b.x + 6.4f * U, b.y); lineTo(b.x - 6.4f * U, b.y); close() },
            l.c(Color(0xFF8FB3BF), b, d).copy(alpha = 0.32f))
        drawOval(l.c(Color(0xFFD8E8EC), b, d).copy(alpha = 0.6f), Offset(b.x - 7f * U, b.y - 17.2f * U), Size(14f * U, 2.4f * U), style = Stroke(0.7f * U))
        drawRect(vidrio.copy(alpha = 0.55f), Offset(b.x - 6.4f * U, b.y - 3f * U), Size(12.8f * U, 3f * U))
        drawOval(vidrio.copy(alpha = 0.8f), Offset(b.x - 7.6f * U, b.y - 27.4f * U), Size(15.2f * U, 2.8f * U), style = Stroke(0.8f * U))
        drawPath(forma, vidrio.copy(alpha = 0.6f), style = Stroke(0.7f * U))
        val brillo = if (l.oscuro) P.LLAMA.copy(alpha = 0.75f * s.calido(b)) else Color.White.copy(alpha = 0.7f)
        drawLine(brillo, Offset(b.x - 4.6f * U, b.y - 23f * U), Offset(b.x - 4f * U, b.y - 4f * U), 1.2f * U)
        if (l.oscuro) drawLine(l.filoFrio(b, 0.5f, d), Offset(b.x + 5.8f * U, b.y - 23f * U), Offset(b.x + 5.2f * U, b.y - 4f * U), 0.8f * U)
    }

    /** La tazzina en su plato, ya bebida (el poso), con la cucharilla y el sobre de azúcar abierto al lado. */
    private fun DrawScope.tazzina(s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        val U = s.U
        val b = s.tazzina
        if (b.x < 10f * U) return
        val d = 9f
        val loza = l.c(P.LOZA, b + Offset(-2f * U, -8f * U), d)
        val lozaSombra = l.c(mezcla(P.LOZA, P.SOMBRA, 0.3f), b + Offset(6f * U, -6f * U), d)
        // El sobre de azúcar, rasgado, a la izquierda.
        val sobre = Rect(b.x - 30f * U, b.y - 3.2f * U, b.x - 18f * U, b.y + 0.6f * U)
        drawRect(l.c(Color(0xFFF2EEE4), sobre.center, d), sobre.topLeft, sobre.size)
        drawRect(l.c(Color(0xFF7FA0B8), sobre.center, d), Offset(sobre.left + 3f * U, sobre.top), Size(3f * U, sobre.height))
        drawPath(Path().apply { moveTo(sobre.right, sobre.top); lineTo(sobre.right + 1.2f * U, sobre.top + 1f * U); lineTo(sobre.right - 0.6f * U, sobre.top + 2f * U); lineTo(sobre.right + 0.8f * U, sobre.bottom); lineTo(sobre.right, sobre.bottom); close() },
            l.c(Color(0xFFF2EEE4), sobre.center, d))
        // El plato, con su sombra y su borde.
        drawOval(l.sombra(0.3f), Offset(b.x - 13f * U, b.y - 1.6f * U), Size(30f * U, 4.4f * U))
        drawOval(lozaSombra, Offset(b.x - 15f * U, b.y - 4.6f * U), Size(30f * U, 6.4f * U))
        drawOval(loza, Offset(b.x - 15f * U, b.y - 5.4f * U), Size(30f * U, 6f * U))
        drawOval(lozaSombra.copy(alpha = 0.6f), Offset(b.x - 9f * U, b.y - 4.2f * U), Size(18f * U, 3.4f * U), style = Stroke(0.7f * U))
        // La cucharilla, apoyada en el plato.
        drawLine(l.c(P.ACERO, b, d), Offset(b.x + 5f * U, b.y - 2.2f * U), Offset(b.x + 17f * U, b.y - 4.6f * U), 1.2f * U)
        drawOval(l.c(P.ACERO, b, d), Offset(b.x + 2f * U, b.y - 3.4f * U), Size(5f * U, 2.6f * U))
        // La taza: el cuerpo que se cierra abajo, el asa, la boca con el poso.
        val cuerpo = Path().apply {
            moveTo(b.x - 8f * U, b.y - 16f * U); lineTo(b.x + 8f * U, b.y - 16f * U)
            cubicTo(b.x + 8f * U, b.y - 8f * U, b.x + 6f * U, b.y - 4f * U, b.x + 3.5f * U, b.y - 3.6f * U)
            lineTo(b.x - 3.5f * U, b.y - 3.6f * U); cubicTo(b.x - 6f * U, b.y - 4f * U, b.x - 8f * U, b.y - 8f * U, b.x - 8f * U, b.y - 16f * U); close()
        }
        drawArc(lozaSombra, -80f, 170f, false, Offset(b.x + 5.4f * U, b.y - 14.6f * U), Size(6.6f * U, 6.4f * U), style = Stroke(1.6f * U))
        drawPath(cuerpo, Brush.horizontalGradient(listOf(loza, loza, lozaSombra), b.x - 8f * U, b.x + 8f * U))
        drawOval(loza, Offset(b.x - 8f * U, b.y - 17.6f * U), Size(16f * U, 3.4f * U))
        drawOval(l.c(P.CAFE, b, d), Offset(b.x - 6.6f * U, b.y - 17f * U), Size(13.2f * U, 2.4f * U))
        drawOval(l.c(P.CREMA_CAFE, b, d).copy(alpha = 0.7f), Offset(b.x - 6.2f * U, b.y - 17f * U), Size(8f * U, 1.4f * U))
        drawLine(l.filo(b, 0.6f, d), Offset(b.x - 7.2f * U, b.y - 14f * U), Offset(b.x - 5.6f * U, b.y - 6f * U), 0.9f * U)
    }

    /** El diario doblado en la repisa, con unas monedas encima: columnas grises, sin letras. */
    private fun DrawScope.diario(s: SitioLibretaUrbe, l: LuzLibretaUrbe, r: Rect) {
        val U = s.U
        val d = 8f
        val inc = 5f * U
        val cara = Path().apply { moveTo(r.left + inc, r.top); lineTo(r.right + inc * 0.4f, r.top); lineTo(r.right, r.bottom); lineTo(r.left, r.bottom); close() }
        drawPath(Path().apply { addPath(cara, Offset(3f * U, 1.4f * U)) }, l.sombra(0.3f))
        val papel = l.c(P.DIARIO, r.center, d)
        drawPath(cara, papel)
        // El lomo del doblez, delante, con su grueso.
        drawRect(l.c(mezcla(P.DIARIO, P.SOMBRA, 0.2f), r.center, d), Offset(r.left, r.bottom), Size(r.width, 2.2f * U))
        clipPath(cara) {
            val tinta = l.c(P.DIARIO_TINTA, r.center, d).copy(alpha = 0.5f)
            drawRect(tinta.copy(alpha = 0.35f), Offset(r.left + inc * 0.9f + 2f * U, r.top + 1.2f * U), Size(r.width * 0.32f, 6f * U))
            for (k in 0 until 4) {
                val y = r.top + (1.6f + 2.1f * k) * U
                val x0 = r.left + inc * (1f - k * 0.2f) + r.width * 0.42f
                drawLine(tinta, Offset(x0, y), Offset(r.right - 2f * U, y), 0.7f * U)
            }
        }
        drawLine(l.filo(r.topLeft, 0.5f, d), Offset(r.left + inc, r.top), Offset(r.right + inc * 0.4f, r.top), 0.6f * U)
        // Las monedas: tres discos lisos, latón y acero.
        listOf(Triple(0.3f, 0.55f, P.LATON), Triple(0.46f, 0.7f, P.ACERO), Triple(0.62f, 0.45f, P.LATON)).forEach { (fx, fy, m) ->
            val c = Offset(r.left + r.width * fx, r.top + r.height * fy)
            drawOval(l.sombra(0.3f), Offset(c.x - 3.2f * U, c.y - 1f * U), Size(7.4f * U, 2.6f * U))
            drawOval(l.c(mezcla(m, Color.Black, 0.25f), c, d), Offset(c.x - 3.6f * U, c.y - 1.5f * U), Size(7.2f * U, 2.8f * U))
            drawOval(l.c(m, c, d), Offset(c.x - 3.6f * U, c.y - 2f * U), Size(7.2f * U, 2.6f * U))
        }
    }

    /** El lápiz rojo, tumbado en la repisa delante del cuaderno, con la punta hacia la derecha. */
    private fun DrawScope.lapiz(s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        val U = s.U
        val a = Offset(s.tapa.left + 10f * U, s.repisaFrente + 1.6f * U)
        val b = Offset(s.tapa.left + 64f * U, s.repisaFrente - 0.6f * U)
        val d = 10f
        drawLine(l.sombra(0.32f), a + Offset(1.2f * U, 1.8f * U), b + Offset(1.2f * U, 1.8f * U), 3f * U)
        val cuerpo = l.c(P.LAPIZ, (a + b) / 2f, d)
        val dir = (b - a) / (b - a).getDistance()
        val punta = b + dir * 7f * U
        drawLine(cuerpo, a, b, 3.2f * U)
        drawLine(mezcla(cuerpo, Color.Black, 0.3f), a + Offset(0f, 0.9f * U), b + Offset(0f, 0.9f * U), 0.8f * U)
        drawLine(l.filo((a + b) / 2f, 0.6f, d), a - Offset(0f, 1f * U), b - Offset(0f, 1f * U), 0.6f * U)
        val n = Offset(-dir.y, dir.x)
        drawPath(Path().apply { moveTo(b.x + n.x * 1.6f * U, b.y + n.y * 1.6f * U); lineTo(punta.x, punta.y); lineTo(b.x - n.x * 1.6f * U, b.y - n.y * 1.6f * U); close() }, l.c(P.LAPIZ_MADERA, b, d))
        drawPath(Path().apply {
            val m = b + dir * 4.6f * U
            moveTo(m.x + n.x * 0.6f * U, m.y + n.y * 0.6f * U); lineTo(punta.x, punta.y); lineTo(m.x - n.x * 0.6f * U, m.y - n.y * 0.6f * U); close()
        }, l.c(P.GRAFITO, b, d))
        drawCircle(l.c(mezcla(P.LAPIZ, Color.Black, 0.2f), a, d), 1.6f * U, a)
    }
}
