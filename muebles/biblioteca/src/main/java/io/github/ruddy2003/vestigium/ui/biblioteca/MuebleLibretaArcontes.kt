package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.muebles.granoMueble
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Dónde va cada cosa del rincón de la libreta de Arcontes, en píxeles, para un lienzo de [w] por [h] y una jarra de [hojas]
 * hojas. Todo se mide en [U] (un dp, ajustado al alto: el alto de la libreta es fijo y el ancho cambia con el teléfono). La jarra
 * va algo a la izquierda del medio: a su izquierda, el velo de la boca y el nicho de la lámpara; a su derecha, el poyo con la
 * tablilla de cera, bajo la grieta.
 */
internal class SitioLibretaArcontes(val w: Float, val h: Float, u: Float, val hojas: Int) {
    val U = u * (h / (MuebleLibretaArcontes.ALTO.value * u)).coerceIn(0.5f, 2f)

    // ---------------------------------------------------------------- la cueva

    /** El ancho del velo de lino del borde izquierdo (se angosta en un teléfono angosto). */
    val velo = (w * 0.08f).coerceIn(20f * U, 34f * U)
    /** Donde la pared se encuentra con el suelo de tierra. */
    val suelo = 236f * U
    /** La grieta de la pared, arriba a la derecha, sobre el poyo. */
    val grietaA = Offset(w - 42f * U, 28f * U)
    val grietaB = Offset(w - 51f * U, 104f * U)

    // ---------------------------------------------------------------- la jarra

    /** El eje de la jarra. */
    val jx = (w * 0.42f).coerceIn(118f * U, maxOf(118f * U, w - 158f * U))
    /** La mitad del ancho del cuerpo, donde pisa (en el rodete) y lo alto del labio de la boca. */
    val hw = 52f * U
    val pie = 249f * U
    val labio = 73f * U
    /** La boca: la mitad del ancho y del alto del hueco y del canto del labio (se ve un poco desde arriba), y la del cuello. */
    val bocaA = 31f * U
    val bocaB = 5.5f * U
    val bordeA = 38f * U
    val bordeB = 7f * U
    val cuelloA = 34f * U
    /** Donde el cuello corto se abre en el hombro, y donde el hombro llega a todo el ancho. */
    val cuello = 86f * U
    val hombro = 116f * U
    /** El letrero del engobe crema, pintado en la panza, con el nombre y la cuenta a tinta. */
    val letrero = Rect(jx - 44f * U, 128f * U, jx + 44f * U, 204f * U)
    /** El rodete de caliza en que se encaja el pie: su cara de arriba (centro y radios) y su canto. */
    val rodete = Rect(jx - 63f * U, pie - 5f * U, jx + 63f * U, pie + 5f * U)
    val rodeteCanto = 9f * U

    // ---------------------------------------------------------------- el nicho y la lámpara

    val nichoDer = jx - hw - 10f * U
    val nicho = Rect(maxOf(velo + 6f * U, nichoDer - 58f * U), 84f * U, nichoDer, 136f * U)
    /** El ancho de la lámpara y el centro de su cuerpo (en el piso del nicho). */
    val lw = minOf(30f * U, nicho.width - 6f * U).coerceAtLeast(16f * U)
    val lampara = Offset(nicho.center.x - lw * 0.08f, nicho.bottom - 4.5f * U)
    /** Donde arde la llama (la de [io.github.ruddy2003.vestigium.ui.TrazosArcontes.lampara]). */
    val llama = Offset(lampara.x + lw * 0.39f, lampara.y - lw * 0.36f * 0.4f - lw * 0.27f * 0.5f)

    // ---------------------------------------------------------------- el poyo y lo de encima

    val poyoIzq = jx + hw + 14f * U
    val poyoDer = w - 6f * U
    /** Donde la cara de arriba del poyo toca la pared, su canto de delante y donde pisa. */
    val poyoAtras = 190f * U
    val poyoCanto = 199f * U
    val poyoPie = 245f * U
    /** Cuánto sale el poyo de la pared, en dp (para el sol: la cara de arriba va de 0 a esto; el frente, todo en esto). */
    val poyoHondo = 14f
    /** La tablilla de cera, con su marco de olivo, recostada en la pared sobre el poyo. */
    val tablilla = Rect(poyoIzq + 18f * U, 128f * U, poyoIzq + 64f * U, poyoAtras + 4f * U)
    /** El tintero de bronce (el medio de su pie). */
    val tintero = Offset(minOf(tablilla.right + 20f * U, poyoDer - 22f * U), poyoCanto - 2.5f * U)
    /** La tapa de la jarra, boca abajo en el suelo, al pie (el medio de su borde). */
    val tapa = Offset(jx + hw + 18f * U, 259f * U)

    // ---------------------------------------------------------------- cuánto tiene

    /** Cuánto se ha llenado: de 0 (una hoja) a 1 (240 o más); rápido al principio y cada vez más despacio. */
    val lleno = sqrt((hojas.coerceIn(1, 240) - 1) / 239f)
    /** Cuántos rollos asoman de la boca (ninguno sin hojas). */
    val rollos = if (hojas <= 0) 0 else (1 + (lleno * 7.4f).toInt()).coerceIn(1, 8)
}

/**
 * La luz del rincón de la libreta de Arcontes, con los tonos de la biblioteca ([TonoArcontes]). De día, el sol que entra por la
 * boca de la cueva (fuera del cuadro, arriba a la izquierda, junto al velo) deja su mancha de borde quebrado en la pared y en el
 * suelo; lo demás, con la luz de fondo, más hondo lejos de la boca. De noche, la lámpara del nicho (el charco cálido a la
 * izquierda: la pared, el hombro de la jarra, el letrero) y, del otro lado, la grieta (el blanco violeta en el poyo, la tablilla y
 * el costado derecho de la jarra); lo demás, en el azul violáceo de la cueva.
 */
internal class LuzLibretaArcontes(val s: SitioLibretaArcontes, val oscuro: Boolean) {
    val aire = AireArcontes(oscuro, false)
    private val U = s.U
    private val W = s.w / s.U

    /**
     * La mancha del sol en la pared y en el suelo, en dp (en el orden de las agujas del reloj). En la pared alcanza la punta
     * izquierda del poyo y la tablilla: ahí la luz pinta la piedra y su borde se quiebra en cada plano ([bordeSol]).
     */
    val manchaPared = floatArrayOf(-12f, -6f, 0.75f * W, -6f, 0.69f * W, 150f, 0.655f * W, 222f, 0.43f * W, 236f, -12f, 236f)
    val manchaSuelo = floatArrayOf(-12f, 236f, 0.43f * W, 236f, 0.35f * W, 272f, -12f, 272f)

    /**
     * Hasta dónde llega el sol (en px) en un plano que está [adelante] dp delante de la pared, a la altura [y] (px): el borde
     * derecho de la mancha, corrido arriba y a la izquierda cuanto más adelante (la luz entra de arriba a la izquierda).
     */
    fun bordeSol(y: Float, adelante: Float): Float {
        val yy = y / U + adelante * 0.45f
        val q = manchaPared
        var x = q[2]
        for (i in 1 until 4) {
            val ax = q[2 * i]; val ay = q[2 * i + 1]; val bx = q[2 * i + 2]; val by = q[2 * i + 3]
            if (yy <= ay) break
            x = if (yy >= by) bx else ax + (bx - ax) * (yy - ay) / (by - ay)
        }
        return (x - adelante * 0.75f) * U
    }

    /**
     * Lo que el sol alumbra de un plano [r] (px) que está [a0] dp delante de la pared arriba y [a1] abajo: de su borde izquierdo
     * al de la mancha, quebrado en tramos cortos; [crece] (px) lo corre a la derecha (la penumbra). Null de noche o sin sol.
     */
    fun solEn(r: Rect, a0: Float, a1: Float, crece: Float = 0f, semilla: Int = 4130): Path? {
        if (oscuro) return null
        val n = (r.height / (6f * U)).toInt().coerceIn(2, 10)
        val izq = r.left - 2f * U
        val p = Path()
        var dentro = false
        p.moveTo(izq, r.top)
        for (i in 0..n) {
            val f = i / n.toFloat()
            val y = r.top + r.height * f
            val q = if (i == 0 || i == n) 0f else (azar(semilla, i) - 0.5f) * 2.4f * U
            val x = (bordeSol(y, a0 + (a1 - a0) * f) + crece + q).coerceIn(izq, r.right + 2f * U)
            if (x > r.left) dentro = true
            p.lineTo(x, y)
        }
        p.lineTo(izq, r.bottom); p.close()
        return if (dentro) p else null
    }

    /** El medio de la grieta. */
    private val grieta = Offset((s.grietaA.x + s.grietaB.x) / 2, (s.grietaA.y + s.grietaB.y) / 2)

    /** La lumbre de la lámpara que le llega a [p] (1 junto a la llama); de día, nada. */
    fun k(p: Offset): Float {
        if (!oscuro) return 0f
        val dx = (p.x - s.llama.x) / U; val dy = (p.y - s.llama.y) / U
        val d = sqrt(dx * dx + dy * dy * (if (dy > 0f) 0.75f else 1.3f))
        return (1.9f * exp(-d / 108f)).coerceIn(0.03f, 1f)
    }

    /** La luz fría de la grieta que le llega a [p]; de día, nada. */
    fun frio(p: Offset): Float {
        if (!oscuro) return 0f
        val dx = (p.x - grieta.x) / U; val dy = (p.y - grieta.y) / U
        val d = sqrt(dx * dx + dy * dy * 0.55f)
        return (1.3f * exp(-d / 92f)).coerceIn(0f, 1f)
    }

    /**
     * Cuánto le da el sol a [p] (de día): 1 dentro de la mancha, 0 fuera, con un borde decidido que se quiebra. [adelante]: lo que
     * está delante de la pared (en dp) recibe la luz que caería más abajo y a la derecha.
     */
    fun sol(p: Offset, adelante: Float = 0f): Float {
        if (oscuro) return 0f
        val x = p.x / U + adelante * 0.75f; val y = p.y / U + adelante * 0.45f
        val q = if (y > 236f) manchaSuelo else manchaPared
        val m = AireArcontes.distancia(q, x, y) + 1.3f * sin(x * 0.37f + y * 0.23f) + 0.8f * sin(x * 0.91f - y * 0.53f)
        val f = (m / 5f).coerceIn(0f, 1f)
        return f * f * (3f - 2f * f)
    }

    /** La luz de fondo de día: más clara arriba a la izquierda, junto a la boca; más honda abajo a la derecha. */
    fun amb(p: Offset): Float {
        if (oscuro) return 0f
        val dx = p.x / (380f * U) + 0.04f; val dy = p.y / (380f * U) * 0.6f
        return exp(-1.3f * sqrt(dx * dx + dy * dy))
    }

    /** El tono de lo que está en [p]; [cuerpo]: el olivo (se hunde más de noche); [conSol]: si le puede dar la mancha. */
    fun t(p: Offset, cuerpo: Boolean = false, adelante: Float = 0f, conSol: Boolean = true): TonoArcontes =
        TonoArcontes(aire, k(p), if (conSol) sol(p, adelante) else 0f, amb(p), 0f, cuerpo, frio(p))

    /** Un degradado a lo ancho con el color que da [col] en cada punto (de noche, sin escalones; de día, con la luz de fondo). */
    fun aLoAncho(x0: Float, x1: Float, y: Float, cuerpo: Boolean = false, conSol: Boolean = false, col: (TonoArcontes) -> Color): Brush {
        if (x1 - x0 < 2f) return SolidColor(col(t(Offset((x0 + x1) / 2, y), cuerpo, conSol = conSol)))
        val n = if (oscuro) ((x1 - x0) / (22f * U)).toInt().coerceIn(3, 14) else 3
        return Brush.horizontalGradient(List(n) { i -> col(t(Offset(x0 + (x1 - x0) * i / (n - 1), y), cuerpo, conSol = conSol)) }, x0, x1)
    }

    /** Lo mismo a lo alto. */
    fun aLoAlto(y0: Float, y1: Float, x: Float, cuerpo: Boolean = false, conSol: Boolean = false, col: (TonoArcontes) -> Color): Brush {
        if (y1 - y0 < 2f) return SolidColor(col(t(Offset(x, (y0 + y1) / 2), cuerpo, conSol = conSol)))
        val n = if (oscuro) ((y1 - y0) / (22f * U)).toInt().coerceIn(3, 12) else 3
        return Brush.verticalGradient(List(n) { i -> col(t(Offset(x, y0 + (y1 - y0) * i / (n - 1)), cuerpo, conSol = conSol)) }, y0, y1)
    }

    /**
     * La mancha [q] (en dp) como camino de borde quebrado, agrandada [crece] dp desde su centro (su penumbra): cada lado, en
     * tramos cortos que se corren un poco hacia dentro y hacia fuera.
     */
    fun camino(q: FloatArray, crece: Float = 0f, semilla: Int = 4100): Path {
        val n = q.size / 2
        var cx = 0f; var cy = 0f
        for (i in 0 until n) { cx += q[2 * i]; cy += q[2 * i + 1] }
        cx /= n; cy /= n
        val p = Path()
        var k = 0
        for (i in 0 until n) {
            val ax = q[2 * i]; val ay = q[2 * i + 1]
            val bx = q[(2 * i + 2) % q.size]; val by = q[(2 * i + 3) % q.size]
            val largo = sqrt((bx - ax) * (bx - ax) + (by - ay) * (by - ay))
            val tramos = (largo / 14f).toInt().coerceIn(1, 30)
            val nx = (by - ay) / largo.coerceAtLeast(1e-3f); val ny = -(bx - ax) / largo.coerceAtLeast(1e-3f)
            for (j in 0 until tramos) {
                val f = j / tramos.toFloat()
                var x = ax + (bx - ax) * f; var y = ay + (by - ay) * f
                val dx = x - cx; val dy = y - cy
                val l = sqrt(dx * dx + dy * dy).coerceAtLeast(1e-3f)
                val q2 = if (j == 0) 0f else (azar(semilla, k) - 0.5f) * 5f
                x += dx / l * crece + nx * q2; y += dy / l * crece + ny * q2
                if (i == 0 && j == 0) p.moveTo(x * U, y * U) else p.lineTo(x * U, y * U)
                k++
            }
        }
        p.close()
        return p
    }
}

/**
 * La libreta de momentos de Arcontes: la jarra de los destellos, en otro rincón de la misma cueva del Ideario y de la biblioteca,
 * junto a la boca. La jarra alta de guardar escritos (la de Qumrán: el cuerpo de barro casi cilíndrico, el hombro redondo, el
 * cuello corto con su labio, las dos asitas y las estrías del torno) pisa su rodete de caliza en la tierra; en la panza, el
 * letrero de engobe crema con el nombre y la cuenta a tinta, como las jarras de entonces. De la boca asoman las hojas de papiro
 * enrolladas, unas desnudas y otras en su camisa de lino con el cordel: un rollo con pocas hojas, la boca llena y más alta con
 * muchas, y alguno de más fuera. Entre ellos, los destellos: un brillo blanco violeta, chico. Al pie, la tapa (el cuenco boca
 * abajo) con su cordel suelto. A la izquierda, el velo de lino recogido de la boca y el nicho tallado con la lámpara; a la
 * derecha, el poyo de sillares con la tablilla de cera (el marco de olivo y la cera oscura rascada a medio escribir) y su punzón,
 * el cálamo y el tintero, y en la pared, la grieta. Al tocarla, el rollo de delante sube y el brillo crece.
 *
 * Lo fijo (la cueva, la jarra con su letrero y los rollos de atrás) se pinta una vez por tamaño, modo y cuenta; el rollo de
 * delante y el brillo, en cada dibujo.
 */
internal object MuebleLibretaArcontes {
    val ALTO: Dp = 268.dp

    private var clave = ""
    private var imagen: ImageBitmap? = null
    private var vivo: JarraLibretaArcontes.Vivo? = null

    fun DrawScope.libreta(e: EstadoLibreta, medidor: TextMeasurer, oscuro: Boolean) {
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val s = SitioLibretaArcontes(w, h, density, e.hojas)
        val l = LuzLibretaArcontes(s, oscuro)
        clipRect(0f, 0f, w, h) {
            // La cueva, la jarra con su letrero y los rollos de atrás: una imagen por tamaño, modo y cuenta.
            val k = "${w.toInt()}:${h.toInt()}:$oscuro:$density:$fontScale:${e.hojas}:${e.nombre}:${e.cuenta}"
            var img = imagen
            var v = vivo
            if (img == null || v == null || clave != k) {
                val nueva = ImageBitmap(ceil(w).toInt().coerceAtLeast(1), ceil(h).toInt().coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(nueva), Size(nueva.width.toFloat(), nueva.height.toFloat())) {
                    with(RinconLibretaArcontes) { fondo(s, l) }
                    with(JarraLibretaArcontes) { jarra(e, s, l, medidor) }
                    with(RinconLibretaArcontes) { delante(s, l) }
                }
                v = JarraLibretaArcontes.Vivo(s, l)
                imagen = nueva; vivo = v; clave = k; img = nueva
            }
            drawImage(img)
            // El rollo de delante (que sube al tocar) y los destellos, en vivo.
            with(JarraLibretaArcontes) { enVivo(s, l, v, e.abierto.coerceIn(0f, 1f)) }
            granoMueble(Rect(0f, 0f, w, h), oscuro, 0.6f)
        }
    }
}
