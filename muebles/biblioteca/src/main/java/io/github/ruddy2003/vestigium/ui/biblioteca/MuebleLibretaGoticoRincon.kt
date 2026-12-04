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
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaGotico as P
import io.github.ruddy2003.vestigium.ui.ideario.arcoApuntado
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.ideario.vetas
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas

/** Un polígono cerrado por sus vértices (x, y, x, y…). */
internal fun poligonoGotico(vararg xy: Float) = Path().apply {
    moveTo(xy[0], xy[1])
    for (i in 1 until xy.size / 2) lineTo(xy[2 * i], xy[2 * i + 1])
    close()
}

/** Lo que queda de [p] al quitarle la misma forma corrida: el borde del lado contrario al corrimiento. */
internal fun bordeGotico(p: Path, dx: Float, dy: Float) = Path().apply {
    op(p, Path().apply { addPath(p, Offset(dx, dy)) }, PathOperation.Difference)
}

/**
 * Lo fijo del rincón de la libreta de Gótico, pintado una vez por tamaño y modo: el muro de sillares de caliza con la arquería
 * ciega (los nichos de arco apuntado, sus molduras, los cuadrifolios de las enjutas y las columnillas de piedra oscura con sus
 * capiteles y sus basas), la mancha de la ventana (de día el sol, de noche la luna), el banco corrido de piedra, las losas, el
 * pupitre de roble sin el libro (el tablero, el listón, el cuerpo tallado con la portezuela y sus herrajes, el costado y el
 * zócalo), la vela de horas en su candelero, el cuerno de tinta con su pluma y el estuche, y la jarra de loza verde.
 */
internal object RinconLibretaGotico {

    fun DrawScope.rincon(s: SitioLibretaGotico, a: AireGotico) {
        muro(s, a, false)
        columnas(s, a, false)
        manchaVentana(s, a)
        sombrasEnMuro(s, a)
        banco(s, a)
        suelo(s, a)
        sombraPupitre(s, a)
        with(PiezasLibretaGotico) {
            jarra(s, a)
            vela(s, a)
            pupitre(s, a)
            cuerno(s, a)
        }
    }

    // ---------------------------------------------------------------- el muro

    /** El color de la piedra del muro en [p]: [m], dentro de la mancha de la ventana (el sol de día, la luna de noche). */
    private fun piedra(s: SitioLibretaGotico, a: AireGotico, c: Color, p: Offset, f: Float, m: Boolean): Color {
        if (!m) return s.en(a, c, p, f)
        // Dentro de la mancha la luz es más fuerte arriba (cerca de la ventana) y se gasta hacia abajo.
        val alto = (1f - p.y / (136f * s.U)).coerceIn(0f, 1f)
        if (!a.oscuro) return mezcla(s.en(a, c, p, f + 0.5f + 0.4f * alto), P.SOL, 0.12f + 0.14f * alto)
        return a.luz(mezcla(c, P.LUNA, 0.08f), f + 0.15f, 0f, s.kVela(p), 0.5f + 0.32f * alto)
    }

    /** Las columnillas de la arquería: una cada [SitioLibretaGotico.paso] desde el eje del libro. */
    private fun columnasX(s: SitioLibretaGotico): List<Float> {
        val r = ArrayList<Float>()
        var k = -8
        while (k <= 8) { val x = s.cx + k * s.paso; if (x > -s.paso && x < s.w + s.paso) r.add(x); k++ }
        return r
    }

    private fun DrawScope.muro(s: SitioLibretaGotico, a: AireGotico, m: Boolean) {
        val U = s.U; val w = s.w
        val r = Rect(0f, 0f, w, s.bancoArriba)
        // El fondo: de día, la luz de la ventana de arriba a la izquierda, que se apaga hacia abajo y a la derecha; de noche, la
        // luna fría a la izquierda y, encima, el charco de la vela. Dentro de la mancha, la piedra encendida.
        if (m) {
            drawRect(Brush.verticalGradient(0f to piedra(s, a, P.CALIZA, Offset(s.cx - 180f * U, 0f), 0f, true),
                0.5f to piedra(s, a, P.CALIZA, Offset(s.cx - 150f * U, 68f * U), -0.05f, true),
                1f to piedra(s, a, P.CALIZA, Offset(s.cx - 120f * U, 136f * U), -0.1f, true), startY = 0f, endY = 136f * U), r.topLeft, r.size)
        } else if (!a.oscuro) {
            val c = Offset(s.cx - 260f * U, -80f * U)
            val radio = 620f * U
            val paradas = Array(6) { i ->
                val f = i / 5f
                f to s.en(a, P.CALIZA, Offset(c.x + radio * f * 0.8f, c.y + radio * f * 0.6f))
            }
            drawRect(Brush.radialGradient(*paradas, center = c, radius = radio), r.topLeft, r.size)
        } else {
            val y = 110f * U
            drawRect(Brush.horizontalGradient(*Array(5) { i ->
                val f = i / 4f
                val p = Offset(w * f, y)
                f to a.luz(P.CALIZA, 0f, 0f, 0f, s.kLuna(p))
            }, startX = 0f, endX = w), r.topLeft, r.size)
            val radio = 230f * U
            val paradas = Array(6) { i ->
                val f = i / 5f
                val p = Offset(s.llama.x + radio * f, s.llama.y)
                f to a.luz(P.CALIZA, 0f, 0f, s.kVela(p), s.kLuna(p)).copy(alpha = 1f - f * f)
            }
            drawCircle(Brush.radialGradient(*paradas, center = s.llama, radius = radio), radio, s.llama)
        }
        if (!m) pinceladas(r, if (a.oscuro) P.NOCHE else P.CALIZA_OSC, 4171, 26, U, if (a.oscuro) 0.08f else 0.1f)
        nichos(s, a, m)
        juntas(s, a, m)
        molduras(s, a, m)
    }

    /** El nicho de cada arco: la piedra hundida, con la sombra del arco en su borde de arriba a la izquierda. */
    private fun DrawScope.nichos(s: SitioLibretaGotico, a: AireGotico, m: Boolean) {
        val U = s.U
        val xs = columnasX(s)
        for (i in 0 until xs.size - 1) {
            val x0 = xs[i] + s.columna / 2f; val x1 = xs[i + 1] - s.columna / 2f
            val arco = arcoApuntado(Rect(x0, s.clave, x1, s.bancoArriba), s.arranque - s.clave)
            val c = Offset((x0 + x1) / 2f, 150f * U)
            drawPath(arco, piedra(s, a, P.CALIZA, c, -0.32f, m))
            // La sombra del intradós y de la jamba en el fondo del nicho: de día, arriba y a la izquierda; de noche, del lado
            // contrario a la vela.
            val haciaVela = a.oscuro && c.x > s.llama.x
            drawPath(bordeGotico(arco, if (haciaVela) -3.5f * U else 3.5f * U, 3f * U), a.sombra(if (a.oscuro) 0.3f else 0.22f))
        }
    }

    /** Las juntas de mortero de los sillares, en hiladas de 19.5 dp con las llagas alternas. */
    private fun DrawScope.juntas(s: SitioLibretaGotico, a: AireGotico, m: Boolean) {
        val U = s.U; val w = s.w
        val juntas = Path()
        var y = s.bancoArriba; var k = 0
        while (y > -20f * U) {
            juntas.moveTo(0f, y); juntas.lineTo(w, y)
            var x = s.cx - 400f * U + (if (k % 2 == 0) 0f else 21f * U) + 14f * azar(4201, k) * U
            while (x < w) {
                if (x > 0f) { juntas.moveTo(x, y); juntas.lineTo(x, y - 19.5f * U) }
                x += (36f + 18f * azar(4203 + k, (x / U).toInt())) * U
            }
            y -= 19.5f * U; k++
        }
        val col = piedra(s, a, P.JUNTA, Offset(s.cx - 100f * U, 100f * U), 0f, m)
        drawPath(juntas, col.copy(alpha = if (a.oscuro) 0.55f else 0.6f), style = Stroke(0.9f * U))
        // El canto de luz de cada hilada (la arista de arriba del sillar, que mira a la ventana).
        if (!a.oscuro || m) {
            val canto = Path()
            y = s.bancoArriba; k = 0
            while (y > -20f * U) { canto.moveTo(0f, y + 1.1f * U); canto.lineTo(w, y + 1.1f * U); y -= 19.5f * U; k++ }
            drawPath(canto, (if (a.oscuro) P.LUNA else P.SOL).copy(alpha = if (m) 0.3f else 0.18f), style = Stroke(0.7f * U))
        }
    }

    /** Las molduras de los arcos (un bocel claro y su media caña honda) y los cuadrifolios de las enjutas. */
    private fun DrawScope.molduras(s: SitioLibretaGotico, a: AireGotico, m: Boolean) {
        val U = s.U
        val xs = columnasX(s)
        val bocel = Path(); val cana = Path()
        val flecha = s.arranque - s.clave
        for (i in 0 until xs.size - 1) {
            val x0 = xs[i] + s.columna / 2f; val x1 = xs[i + 1] - s.columna / 2f
            listOf(bocel to 0f, cana to 2.6f * U).forEach { (p, e) ->
                val r = Rect(x0 + e, s.clave + e * 1.4f, x1 - e, s.arranque)
                val cx = r.center.x; val f = flecha - e * 1.4f
                p.moveTo(r.left, s.arranque); p.lineTo(r.left, r.top + f)
                p.cubicTo(r.left, r.top + f * 0.45f, cx - r.width * 0.22f, r.top + f * 0.1f, cx, r.top)
                p.cubicTo(cx + r.width * 0.22f, r.top + f * 0.1f, r.right, r.top + f * 0.45f, r.right, r.top + f)
                p.lineTo(r.right, s.arranque)
            }
        }
        val c = Offset(s.cx - 100f * U, 70f * U)
        drawPath(bocel, a.sombra(0.25f), style = Stroke(4f * U))
        translate(-0.8f * U, -0.8f * U) { drawPath(bocel, piedra(s, a, P.CALIZA, c, 0.45f, m), style = Stroke(3.4f * U)) }
        drawPath(cana, piedra(s, a, P.CALIZA_OSC, c, -0.4f, m), style = Stroke(1.1f * U))
        // Los cuadrifolios ciegos de las enjutas, sobre cada columnilla.
        val hondo = piedra(s, a, P.CALIZA_OSC, c, -0.45f, m)
        val filo = piedra(s, a, P.CALIZA, c, 0.6f, m)
        xs.forEach { x ->
            val o = Offset(x, 72f * U)
            val r = 3.1f * U
            val lobulos = Path()
            for (q in 0 until 4) {
                val ang = Math.toRadians(45.0 + q * 90.0)
                val p = Offset(o.x + r * 0.95f * kotlin.math.cos(ang).toFloat(), o.y + r * 0.95f * kotlin.math.sin(ang).toFloat())
                lobulos.addOval(Rect(p.x - r, p.y - r, p.x + r, p.y + r))
            }
            translate(0.7f * U, 0.7f * U) { drawPath(lobulos, filo) }
            drawPath(lobulos, hondo)
            drawCircle(piedra(s, a, P.CALIZA, c, 0f, m), 1.3f * U, o)
        }
    }

    // ---------------------------------------------------------------- las columnillas

    private fun DrawScope.columnas(s: SitioLibretaGotico, a: AireGotico, m: Boolean) {
        val U = s.U
        val c2 = s.columna / 2f
        columnasX(s).forEach { x ->
            if (x < -10f * U || x > s.w + 10f * U) return@forEach
            val fuste = Rect(x - c2, s.arranque + 9f * U, x + c2, s.bancoArriba - 7.5f * U)
            val p = fuste.center
            // La sombra en el muro, a la derecha (de día) o lejos de la vela (de noche).
            if (!m) {
                val dx = if (!a.oscuro) 2.2f * U else if (x > s.llama.x) 2.5f * U else -5f * U
                drawRect(a.sombra(if (a.oscuro) 0.35f else 0.2f), Offset(fuste.left + dx, fuste.top), Size(fuste.width + 1.5f * U, fuste.height))
            }
            // El fuste de piedra oscura pulida: el claro del lado de la luz y el brillo.
            val luzIzq = !a.oscuro || m || x < s.llama.x - 30f * U && s.kLuna(p) > s.kVela(p)
            val claro = piedra(s, a, P.COLUMNA, p, 0.6f, m); val hondo = piedra(s, a, P.COLUMNA, p, -0.6f, m)
            drawRect(Brush.horizontalGradient(if (luzIzq) listOf(claro, hondo) else listOf(hondo, claro), fuste.left, fuste.right), fuste.topLeft, fuste.size)
            val bx = if (luzIzq) fuste.left + fuste.width * 0.22f else fuste.right - fuste.width * 0.38f
            drawRect(piedra(s, a, P.COLUMNA_LUZ, p, 0.4f, m).copy(alpha = 0.55f), Offset(bx, fuste.top), Size(fuste.width * 0.16f, fuste.height))
            // El anillo de media altura, de caliza.
            val ya = fuste.top + fuste.height * 0.46f
            val anillo = Rect(x - c2 - 1.2f * U, ya, x + c2 + 1.2f * U, ya + 2.6f * U)
            drawRect(piedra(s, a, P.CALIZA, p, 0.2f, m), anillo.topLeft, anillo.size)
            drawRect(a.sombra(0.3f), Offset(anillo.left, anillo.bottom - 0.8f * U), Size(anillo.width, 0.8f * U))
            // El capitel de campana con su ábaco, y la basa con su toro y su plinto.
            val yc = s.arranque
            val campana = poligonoGotico(x - c2 + 0.3f * U, yc + 9f * U, x + c2 - 0.3f * U, yc + 9f * U, x + c2 + 3.2f * U, yc + 2.6f * U, x - c2 - 3.2f * U, yc + 2.6f * U)
            drawPath(campana, piedra(s, a, P.CALIZA, Offset(x, yc), 0.1f, m))
            drawPath(poligonoGotico(x + 0.5f * U, yc + 9f * U, x + c2 - 0.3f * U, yc + 9f * U, x + c2 + 3.2f * U, yc + 2.6f * U, x + 1.5f * U, yc + 2.6f * U),
                a.sombra(0.22f))
            drawRect(a.sombra(0.35f), Offset(x - c2, yc + 9f * U), Size(s.columna, 1f * U))
            val abaco = Rect(x - c2 - 4.2f * U, yc, x + c2 + 4.2f * U, yc + 2.6f * U)
            drawRect(piedra(s, a, P.CALIZA, Offset(x, yc), 0.5f, m), abaco.topLeft, abaco.size)
            drawRect(a.sombra(0.3f), Offset(abaco.left, abaco.bottom - 0.7f * U), Size(abaco.width, 0.7f * U))
            val yb = s.bancoArriba
            drawOval(piedra(s, a, P.CALIZA, Offset(x, yb), 0.2f, m), Offset(x - c2 - 2.2f * U, yb - 7.5f * U), Size(s.columna + 4.4f * U, 3.4f * U))
            drawRect(piedra(s, a, P.CALIZA, Offset(x, yb), 0f, m), Offset(x - c2 - 3f * U, yb - 4.4f * U), Size(s.columna + 6f * U, 4.4f * U))
            drawRect(a.sombra(0.25f), Offset(x + c2, yb - 4.4f * U), Size(3f * U, 4.4f * U))
        }
    }

    // ---------------------------------------------------------------- la ventana

    /**
     * La mancha de la ventana de la izquierda (fuera del cuadro): una lanceta torcida en el muro. De día, el sol; de noche, la
     * luna, fría y más discreta (no compite con la vela). No es un panel encima: se pinta otra vez el muro, con sus nichos, sus
     * juntas, sus molduras y sus columnillas, con esa luz, y se deja ver a través de una máscara de lancetas anidadas, tenues,
     * que suman luz de afuera adentro: el borde se funde. El relieve la recibe a su modo: el bocel de los arcos y el fuste de
     * las columnillas, con su canto claro del lado de la ventana, y cada columnilla deja su sombrita en la piedra encendida, del
     * otro lado.
     */
    private fun DrawScope.manchaVentana(s: SitioLibretaGotico, a: AireGotico) {
        val U = s.U
        val afuera = s.mancha(-8f * U)
        val limites = afuera.getBounds().inflate(2f * U)
        drawContext.canvas.saveLayer(limites, Paint())
        clipPath(afuera) {
            muro(s, a, true)
            columnasX(s).forEach { x ->
                // La sombrita de la columnilla en la piedra encendida, a su derecha (la luz viene de la izquierda): la piedra sin
                // la luz de la ventana, que se gasta hacia afuera.
                val x0 = x + s.columna * 0.5f + 0.6f * U
                val sombra = piedra(s, a, P.CALIZA, Offset(x, 150f * U), -0.3f, false)
                drawRect(Brush.horizontalGradient(listOf(sombra, sombra.copy(alpha = 0f)), x0, x0 + s.columna * 1.3f),
                    Offset(x0, s.arranque + 3f * U), Size(s.columna * 1.3f, s.bancoArriba - s.arranque - 3f * U))
            }
            columnas(s, a, true)
        }
        // La máscara: nueve lancetas, de 8 dp afuera a 8 dp adentro; en el centro la luz llega a tres cuartos (de día) o a
        // menos de la mitad (de noche, la luna, que no compite con la vela).
        drawContext.canvas.saveLayer(limites, Paint().apply { blendMode = BlendMode.DstIn })
        val capa = Color.Black.copy(alpha = if (a.oscuro) 0.062f else 0.135f)
        for (k in 0 until 9) drawPath(s.mancha((-8f + 2f * k) * U), capa)
        drawContext.canvas.restore()
        drawContext.canvas.restore()
    }

    /** Las sombras del pupitre y de la vela en el muro (de día, a la derecha; de noche, lejos de la vela). */
    private fun DrawScope.sombrasEnMuro(s: SitioLibretaGotico, a: AireGotico) {
        val U = s.U
        val t = s.tablero
        if (!a.oscuro) {
            drawPath(poligonoGotico(t.right, t.top + 4f * U, t.right + 12f * U, t.top + 10f * U, t.right + 14f * U, s.bancoArriba, t.right, s.bancoArriba), a.sombra(0.2f))
            drawRect(a.sombra(0.14f), Offset(s.velaX + 6f * U, s.cirioArriba + 6f * U), Size(9f * U, s.bancoArriba - s.cirioArriba - 6f * U))
        } else {
            // El tablero y el libro tapan la vela al muro de la izquierda: una sombra blanda, sin bordes, que nace debajo del
            // pupitre y se gasta hacia la izquierda; fría, porque lo que queda en ella es la luz de la luna.
            sombraFria(Offset(t.left + 14f * U, s.bancoArriba), 112f * U, 1.3f, 0.3f)
        }
    }

    /** Una sombra blanda de noche: un óvalo [ancho] veces más ancho que alto, de radio [r], que se funde del centro afuera. */
    private fun DrawScope.sombraFria(c: Offset, r: Float, ancho: Float, a: Float) {
        scale(ancho, 1f, c) {
            drawCircle(Brush.radialGradient(0f to P.FRIA.copy(alpha = a), 0.45f to P.FRIA.copy(alpha = a * 0.6f), 1f to P.FRIA.copy(alpha = 0f),
                center = c, radius = r), r, c)
        }
    }

    // ---------------------------------------------------------------- el banco y el suelo

    private fun DrawScope.banco(s: SitioLibretaGotico, a: AireGotico) {
        val U = s.U; val w = s.w
        val arriba = Rect(0f, s.bancoArriba, w, s.bancoFrente)
        drawRect(s.pincel(a, P.CALIZA, arriba, 0.6f), arriba.topLeft, arriba.size)
        val frente = Rect(0f, s.bancoFrente, w, s.suelo)
        drawRect(s.pincel(a, P.CALIZA_OSC, frente, -0.1f), frente.topLeft, frente.size)
        // El bocel del canto, la sombra bajo él y el roce del uso.
        drawRect(s.pincel(a, P.CALIZA, Rect(0f, s.bancoFrente, w, s.bancoFrente + 3f * U), 0.3f), Offset(0f, s.bancoFrente), Size(w, 3f * U))
        drawRect(a.sombra(0.3f), Offset(0f, s.bancoFrente + 3f * U), Size(w, 1.4f * U))
        drawRect(a.sombra(0.4f), Offset(0f, s.suelo - 2f * U), Size(w, 2f * U))
        pinceladas(frente, if (a.oscuro) P.NOCHE else P.JUNTA, 4251, 14, U, 0.1f)
        // Las juntas de los bloques del banco.
        val juntas = Path()
        var x = s.cx - 600f * U + 30f * U
        while (x < w) { if (x > 0f) { juntas.moveTo(x, s.bancoArriba); juntas.lineTo(x, s.suelo) }; x += 71f * U }
        drawPath(juntas, s.en(a, P.JUNTA, Offset(s.cx, 225f * U), -0.2f).copy(alpha = 0.7f), style = Stroke(0.9f * U))
    }

    private fun DrawScope.suelo(s: SitioLibretaGotico, a: AireGotico) {
        val U = s.U; val w = s.w; val h = s.h
        val r = Rect(0f, s.suelo, w, h)
        drawRect(s.pincel(a, P.LOSA, r, 0.25f), r.topLeft, r.size)
        drawRect(Brush.verticalGradient(listOf(a.sombra(0.3f), Color.Transparent), s.suelo, s.suelo + 10f * U), r.topLeft, Size(w, 10f * U))
        // Las losas en perspectiva: las juntas de las hileras y las que van hacia el fondo.
        val juntas = Path()
        listOf(8f, 19f).forEach { d -> juntas.moveTo(0f, s.suelo + d * U); juntas.lineTo(w, s.suelo + d * U) }
        val fuga = Offset(s.cx, s.suelo - 260f * U)
        var x = s.cx - 640f * U + 12f * U
        var k = 0
        while (x < w + 200f * U) {
            val abajo = Offset(x, h)
            val t = (s.suelo - fuga.y) / (h - fuga.y)
            val arriba = Offset(fuga.x + (abajo.x - fuga.x) * t, s.suelo)
            val medio = Offset(fuga.x + (abajo.x - fuga.x) * ((s.suelo + (if (k % 2 == 0) 8f else 19f) * U - fuga.y) / (h - fuga.y)), s.suelo + (if (k % 2 == 0) 8f else 19f) * U)
            juntas.moveTo(if (k % 2 == 0) arriba.x else medio.x, if (k % 2 == 0) arriba.y else medio.y); juntas.lineTo(abajo.x, abajo.y)
            x += 46f * U; k++
        }
        drawPath(juntas, s.en(a, P.JUNTA, Offset(s.cx, 255f * U), -0.3f).copy(alpha = 0.65f), style = Stroke(0.9f * U))
        pinceladas(r, if (a.oscuro) P.NOCHE else P.SOMBRA, 4263, 10, U, 0.08f)
    }

    /** La sombra del pupitre en el banco y en las losas: de día, a la derecha; de noche, larga hacia la izquierda. */
    private fun DrawScope.sombraPupitre(s: SitioLibretaGotico, a: AireGotico) {
        val U = s.U
        val c = s.cuerpo; val z = s.zocalo
        if (!a.oscuro) {
            drawPath(poligonoGotico(c.right, s.bancoArriba, c.right + 30f * U, s.bancoArriba, z.right + 34f * U, z.bottom, z.right, z.bottom), a.sombra(0.26f))
        } else {
            // La vela está en el banco, a la derecha del pupitre: la sombra del pupitre cae a la izquierda en el banco y en las
            // losas, blanda y fría como la del muro.
            clipRect(0f, s.bancoArriba, s.w, s.h) { sombraFria(Offset(c.left + 4f * U, s.h - 4f * U), 64f * U, 1.5f, 0.3f) }
        }
        clipRect(0f, s.suelo, s.w, s.h) { drawOval(a.sombra(0.4f), Offset(z.left - 4f * U, z.bottom - 4f * U), Size(z.width + 14f * U, 8f * U)) }
    }
}
