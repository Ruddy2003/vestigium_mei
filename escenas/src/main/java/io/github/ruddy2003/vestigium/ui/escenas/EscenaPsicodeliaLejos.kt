package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.astros
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cielo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.curva
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.nube
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.nubes
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * La lejanía, de atrás adelante: el cielo, **la niebla que asoma por detrás de la loma**, la loma con su hendidura y la
 * lengua de niebla que se descuelga por ella (el hito del cuadro), los tejados de la ladera de enfrente y la franja oscura de los
 * árboles del Panhandle, con sus eucaliptos y sus cipreses.
 */
internal object LejosPsicodelia {
    private val C = ColorPsicodelia
    private const val H = CamaraPsicodelia.H

    /** La cresta de la loma; la hendidura, en x = [HENDIDURA]. */
    private const val HENDIDURA = 91f
    private val CRESTA = listOf(Offset(-12f, 72f), Offset(6f, 65f), Offset(24f, 60.5f), Offset(42f, 60.5f), Offset(56f, 66f), Offset(68f, 77f), Offset(80f, 86f), Offset(93f, 89f), Offset(106f, 86f),
        Offset(118f, 79.5f), Offset(134f, 74.5f), Offset(156f, 72.5f), Offset(180f, 74f), Offset(208f, 80f), Offset(240f, 90f))

    private fun suave(x: Float, a: Float, b: Float): Float { val k = ((x - a) / (b - a)).coerceIn(0f, 1f); return k * k * (3f - 2f * k) }

    // ---------------------------------------------------------------- El cielo

    fun DrawScope.firmamento(v: VistaPsicodelia) {
        if (v.tinta) { with(TintaPsicodelia) { cielo(v) }; return }
        if (v.clima == Clima.NIEBLA) { techoDeNiebla(v); return }
        cielo(v.l, H, v.m.semilla("cielo")); astros(v.l, H, v.m.semilla("astros"))
        val az = v.m.azar("nubes")
        if (v.clima == Clima.DESPEJADO && v.noche < 0.6f) {
            // El cielo abierto de esta calle: cúmulos grandes que vienen del mar, unos detrás de otros.
            nube(v.l, 152f + az.entre(-8f, 8f), 53f, 116f, az, 0.05f, 0.3f, 0.95f)
            nube(v.l, 84f + az.entre(-6f, 6f), 66f, 50f, az, 0.05f, 0.55f)
            nube(v.l, 352f + az.entre(-4f, 4f), 74f, 52f, az, 0f, 0.5f)
        } else nubes(v.l, H, v.clima, v.m.semilla("nubes"))
        bancoTras(v)
    }

    /** El cielo del día de niebla: no hay cielo, sino la panza clara de la niebla, con sus bolsas, y la mancha del sol o el resplandor de la ciudad detrás. */
    private fun DrawScope.techoDeNiebla(v: VistaPsicodelia) {
        val luz = lerp(v.nieblaLuz, Color.White, 0.16f * v.dia); val sombra = lerp(v.nieblaLuz, v.nieblaSombra, 0.55f)
        val bajo = lerp(luz, C.AMBAR, 0.09f * v.noche) // de noche, el resplandor de la ciudad
        drawRect(Brush.verticalGradient(0f to lerp(luz, sombra, 0.8f), 0.45f to lerp(luz, sombra, 0.35f), 1f to bajo, startY = 0f, endY = H), Offset.Zero, Size(380f, H)); drawRect(bajo, Offset(0f, H - 0.5f), Size(380f, 100f))
        val az = Azar(Semilla.de("psicodelia", "techo"))
        for (i in 0..10) { val x = -20f + 42f * i + az.entre(-14f, 14f); val y = az.entre(4f, 74f); val rx = az.entre(46f, 80f); val ry = az.entre(8f, 15f); if (v.noche < 0.6f || i % 2 == 0) mancha(Offset(x, y), rx, ry, if (i % 3 == 0) sombra else luz, 0.55f) }
        val h = v.m.hora.toFloat()
        if (v.dia > 0.2f) { val q = Offset(if (h < 12f) 214f else if (h < 16f) 176f else 112f, if (h < 9f || h > 17f) 62f else 26f); mancha(q, 70f, 40f, lerp(luz, v.l.solColor, 0.45f), 0.7f * v.dia); mancha(q, 17f, 15f, lerp(Color.White, v.l.solColor, 0.2f), 0.75f * v.dia) }
    }

    /**
     * El banco de niebla que viene del mar, por detrás de la loma: apenas una franja a mediodía, que se ve por la hendidura, y una pared con sus
     * borbotones de mañana y al atardecer.
     */
    private fun DrawScope.bancoTras(v: VistaPsicodelia) {
        val n = v.niebla; val az = Azar(Semilla.de("psicodelia", "banco"))
        banco(v, az, -20f, 250f, { x -> minOf(alturaLoma(x) + 2f - 30f * suave(n, 0.1f, 0.95f), 79f - 4f * n) }, 100f, 16f + 8f * n, 0.55f)
    }

    private fun alturaLoma(x: Float): Float {
        val i = CRESTA.indexOfLast { it.x <= x }.coerceIn(0, CRESTA.size - 2); val a = CRESTA[i]; val b = CRESTA[i + 1]
        return a.y + (b.y - a.y) * ((x - a.x) / (b.x - a.x)).coerceIn(0f, 1f)
    }

    /**
     * Un banco de niebla con cuerpo: una fila de borbotones de [grano] unidades de ancho, con la espalda a la altura que dice
     * [arriba] en cada x, la luz por encima y del lado del sol, la sombra dentro, y abajo deshecho hasta [fondo].
     */
    private fun DrawScope.banco(v: VistaPsicodelia, az: Azar, x0: Float, x1: Float, arriba: (Float) -> Float, fondo: Float, grano: Float, lejos: Float) {
        val luz = lerp(v.nieblaLuz, v.l.bajo, 0.35f * lejos); val sombra = lerp(v.nieblaSombra, v.l.bajo, 0.4f * lejos)
        val bolas = ArrayList<Pair<Offset, Float>>(); var x = x0
        while (x < x1) { val r = grano * az.entre(0.55f, 1.05f); bolas += Offset(x, arriba(x) + r * az.entre(0.75f, 1.15f)) to r; x += r * az.entre(0.7f, 1.1f) }
        val techo = bolas.minOf { it.first.y - it.second }
        val forma = Path().apply {
            bolas.forEach { (c, r) -> addOval(Rect(Offset(c.x - r * 1.35f, c.y - r), Size(r * 2.7f, r * 2f))) }
            moveTo(x0, fondo); bolas.forEach { (c, _) -> lineTo(c.x, c.y) }; lineTo(x1, fondo); close()
        }
        val lado = if (v.sol.s > 0.1f) -1f else if (v.sol.s < -0.1f) 1f else 0f
        drawPath(forma, Brush.verticalGradient(0f to luz, 0.5f to lerp(luz, sombra, 0.45f), 0.85f to sombra.copy(alpha = 0.7f), 1f to sombra.copy(alpha = 0f), startY = techo, endY = fondo))
        clipPath(forma) {
            for ((c, r) in bolas) {
                mancha(c + Offset(-lado * r * 0.7f, r * 0.55f), r * 1.1f, r * 0.7f, sombra, 0.5f)
                mancha(c + Offset(lado * r * 0.45f, -r * 0.45f), r * 1.05f, r * 0.5f, luz, 0.85f)
            }
        }
    }

    // ---------------------------------------------------------------- La loma y su niebla

    fun DrawScope.loma(v: VistaPsicodelia) {
        if (v.tinta) {
            // La loma, de una sola tinta con el filo negro, y la niebla que rebosa por la hendidura.
            with(TintaPsicodelia) { borbotones(58f, 124f, 12f, "niebla de atrás") { 80f }; drawPath(curva(CRESTA.map { it + Offset(0f, -2.4f) }, 170f), C.NEGRO); drawPath(curva(CRESTA, 170f), VIOLETA)
                borbotones(-10f, 216f, 10f, "niebla de tinta") { x -> 97f - 13f * kotlin.math.exp(-(x - HENDIDURA) * (x - HENDIDURA) / 700f) + 3f * kotlin.math.sin(x / 19f) } }
            return
        }
        if (v.clima == Clima.NIEBLA && v.noche > 0.6f) return // de noche y con niebla no se ve
        val tierra = lerp(C.LOMA_SECA, C.LOMA, EscenaPsicodelia.verdor(v.m)); val propio = lerp(tierra, VistaPsicodelia.gris(tierra), 0.12f + 0.3f * v.noche)
        val forma = curva(CRESTA, 150f); val c = v.p.medio(propio, 0.46f); val claro = v.p.luz(lerp(propio, C.OCRE, 0.25f), 0.42f); val oscuro = v.p.sombra(propio, 0.4f)
        drawPath(forma, Brush.verticalGradient(0f to lerp(c, claro, 0.5f), 0.45f to c, 1f to lerp(c, v.l.bruma, 0.5f), startY = 64f, endY = 140f))
        clipPath(forma) {
            // Cada loma tiene su lado de luz y su lado de sombra, y los dos se juntan en la hendidura.
            val tarde = v.sol.s >= 0f; val izq = if (tarde) claro else oscuro; val der = if (tarde) oscuro else claro
            drawPath(poligonoCurvo(30f, 60f, 48f, 84f, 70f, 100f, 82f, 128f, 96f, 128f, 88f, 84f, 60f, 64f), der.copy(alpha = 0.42f))
            drawPath(poligonoCurvo(140f, 60f, 126f, 84f, 108f, 100f, 98f, 128f, 80f, 128f, 84f, 86f, 106f, 66f), izq.copy(alpha = 0.42f))
            drawPath(poligonoCurvo(150f, 60f, 168f, 82f, 182f, 104f, 214f, 128f, 240f, 120f, 236f, 80f, 190f, 66f), der.copy(alpha = 0.45f))
            drawPath(poligonoCurvo(20f, 60f, 4f, 82f, -8f, 110f, -20f, 110f, -20f, 66f, 0f, 62f), izq.copy(alpha = 0.45f))
        }
        if (v.clima != Clima.NIEBLA) lengua(v)
        // De mañana y al atardecer, el banco que ha pasado al lado de acá y tapa media loma.
        val n = suave(v.niebla, 0.35f, 0.85f)
        if (n > 0f) banco(v, Azar(Semilla.de("psicodelia", "delante")), -20f, 230f, { x -> 118f - (if (v.clima == Clima.NIEBLA) 42f else 21f) * n + 5f * kotlin.math.sin(x / 31f + 0.6f) + 14f * n * kotlin.math.exp(-(x - 88f) * (x - 88f) / 420f) }, 146f, 11f, 0.42f)
    }

    /** Una mancha de contorno redondeado que pasa por esos puntos. */
    private fun poligonoCurvo(vararg xy: Float): Path = Path().apply {
        val q = (0 until xy.size / 2).map { Offset(xy[2 * it], xy[2 * it + 1]) }; val n = q.size
        moveTo((q[0].x + q[1].x) / 2f, (q[0].y + q[1].y) / 2f)
        for (i in 1..n) { val a = q[i % n]; val b = q[(i + 1) % n]; val m = Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f); val d = Offset(a.x, a.y); val u = q[(i - 1) % n]; val e = Offset((u.x + a.x) / 2f, (u.y + a.y) / 2f)
            cubicTo(e.x + (d.x - e.x) * 0.66f, e.y + (d.y - e.y) * 0.66f, m.x + (d.x - m.x) * 0.66f, m.y + (d.y - m.y) * 0.66f, m.x, m.y) }
        close()
    }

    /**
     * **La niebla que se derrama por la hendidura**: el hito del cuadro. Ancha y maciza arriba, donde rebosa entre los dos hombros de la loma con el
     * lomo iluminado; hacia abajo se afloja en jirones y se deshace antes de llegar a los tejados. Sin bordes: son manchas blandas.
     */
    private fun DrawScope.lengua(v: VistaPsicodelia) {
        val n = v.niebla; val az = Azar(Semilla.de("psicodelia", "lengua")); val largo = 25f + 16f * suave(n, 0f, 0.8f); val y0 = 84f - 3f * n
        val luz = lerp(v.nieblaLuz, v.l.bajo, 0.06f); val sombra = lerp(v.nieblaSombra, v.l.bajo, 0.15f)
        for (fila in 0..6) {
            val k = fila / 6f; val medio = 25f * (1f - 0.42f * k) + 5f * n; val y = y0 + 5f + largo * k * (0.55f + 0.45f * k)
            for (i in 0..3) {
                val u = -1f + 2f * i / 3f; val x = HENDIDURA + 6f * k + medio * u + az.entre(-3f, 3f); val cae = 5f * k * (1f - u * u) + az.entre(-1.4f, 1.4f)
                mancha(Offset(x, y + cae), 14f - 3f * k + 3f * n, 6.4f - 1.2f * k, lerp(luz, sombra, 0.3f * k), (0.95f - 0.72f * k) * (if (fila > 3 && (i + fila) % 2 == 0) 0.45f else 1f))
            }
        }
        // Los hoyos en sombra entre los borbotones y el lomo, que coge la luz de arriba.
        for (i in 0..4) mancha(Offset(HENDIDURA - 19f + 10f * i + az.entre(-2f, 2f), y0 + 11f + az.entre(-2f, 4f)), 6.5f, 3f, sombra, 0.4f)
        for (i in 0..5) mancha(Offset(HENDIDURA - 25f + 10f * i, y0 + 1.6f - 2.2f * kotlin.math.sin(1.3f * i + 0.4f)), 9.5f, 3.4f, lerp(luz, Color.White, 0.35f * (1f - v.noche)), 0.85f)
    }

    // ---------------------------------------------------------------- La ladera de enfrente

    /** Los tejados de la ladera, tres filas de casas menudas; por delante, la niebla que se queda en el fondo. */
    fun DrawScope.ladera(v: VistaPsicodelia) {
        val az = Azar(Semilla.de("psicodelia", "ladera"))
        val muros = listOf(C.PERLA, C.CREMA, C.OCRE, C.PERLA, C.SALVIA, C.MOLDURA)
        for (fila in 0..2) {
            val base = 112f + 9f * fila; val lejos = 0.56f - 0.1f * fila; val k = 1f + 0.22f * fila; var x = -6f + 3f * fila
            while (x < 214f) {
                val w = az.entre(6.5f, 10f) * k; val h = az.entre(5f, 10.5f) * k; val y = base + az.entre(-2.2f, 2.2f) + 4.5f * kotlin.math.sin(x / 34f + 0.8f * fila)
                val c = muros[az.entero(muros.size)]
                val frente = tono(v, c, v.sol.t(CamaraPsicodelia.N_FACHADA), lejos); val lado = tono(v, c, v.sol.t(CamaraPsicodelia.N_ARRIBA_DE_LA_CUESTA), lejos)
                val teja = tono(v, C.TEJA, 0.2f, lejos)
                drawRect(frente, Offset(x, y - h), Size(w * 0.68f, h + 12f)); drawRect(lado, Offset(x + w * 0.68f, y - h), Size(w * 0.32f, h + 12f))
                if (az.real() < 0.6f) drawPath(poligono(Offset(x - 0.5f, y - h + 0.3f), Offset(x + w * 0.34f, y - h - 3.2f * k), Offset(x + w * 0.72f, y - h + 0.3f)), teja)
                else drawRect(teja, Offset(x - 0.4f, y - h - 0.9f), Size(w + 0.6f, 1.3f))
                if (v.noche > 0.4f && !v.tinta && az.real() < 0.3f) drawRect(C.VENTANA.copy(alpha = 0.75f * v.noche * (1f - 0.6f * v.niebla)), Offset(x + w * 0.24f, y - h * 0.6f), Size(1.3f, 1.7f))
                x += w * az.entre(0.94f, 1.12f)
            }
        }
        if (v.tinta) return
        val n = suave(v.niebla, 0.25f, 0.85f)
        if (n > 0f) banco(v, Azar(Semilla.de("psicodelia", "fondo")), -20f, 220f, { x -> 124f - 15f * n + 5f * kotlin.math.sin(x / 27f) }, 156f, 9f, 0.2f)
    }

    private fun tono(v: VistaPsicodelia, c: Color, t: Float, lejos: Float): Color =
        if (v.tinta) TintaPsicodelia.plancha((0.3f * c.red + 0.59f * c.green + 0.11f * c.blue) * (0.42f + 0.15f * t))
        else v.p.por(if (v.noche > 0f) lerp(c, VistaPsicodelia.gris(c), 0.4f * v.noche) else c, t, lejos)

    // ---------------------------------------------------------------- Los árboles del Panhandle

    /**
     * La franja oscura al fondo de la cuesta: los eucaliptos, altos y de copa a jirones, y los cipreses, en masas macizas. Es lo
     * más oscuro de lo lejano: contra ella se recortan la esquina y los tejados.
     */
    fun DrawScope.arboles(v: VistaPsicodelia) {
        val az = Azar(Semilla.de("psicodelia", "arboles")); val lejos = 0.26f + 0.24f * v.niebla
        val oscuro = tono(v, lerp(C.ARBOL, C.TINTA, 0.22f), -0.7f, lejos); val medio = tono(v, C.ARBOL, 0f, lejos); val claro = tono(v, lerp(C.ARBOL, C.SALVIA, 0.35f), 0.9f, lejos)
        val lado = if (v.sol.s >= 0f) -1f else 1f
        // El prado del parque, claro, por delante de los árboles.
        drawRect(tono(v, lerp(C.SALVIA, C.OCRE, 0.25f), 0.3f, lejos), Offset(0f, 156f), Size(215f, 60f))
        var x = -8f
        while (x < 214f) {
            val eucalipto = az.real() < 0.55f; val w = if (eucalipto) az.entre(11f, 16f) else az.entre(15f, 23f)
            val cima = if (eucalipto) az.entre(112f, 121f) else az.entre(123f, 131f); val pie = 163f
            val copa = (0..8).map { i ->
                val k = i / 8f; val ancho = w * (if (eucalipto) 0.34f + 0.3f * kotlin.math.sin(3.1f * k) else 0.3f + 0.42f * k)
                Triple(Offset(x + w / 2f + az.entre(-0.5f, 0.5f) * ancho, cima + 4f + (pie - cima - 14f) * k), ancho * az.entre(0.6f, 0.95f), az.entre(4f, 6.5f))
            }
            drawRect(oscuro, Offset(x + w * 0.42f, pie - 16f), Size(w * 0.14f, 17f))
            copa.forEach { (c, rx, ry) -> drawOval(oscuro, Offset(c.x - rx, c.y - ry), Size(rx * 2f, ry * 2f)) }
            copa.forEach { (c, rx, ry) -> drawOval(medio, Offset(c.x - rx * 0.78f + lado * rx * 0.2f, c.y - ry * 0.95f), Size(rx * 1.5f, ry * 1.4f)) }
            if (!v.tinta) copa.forEachIndexed { i, (c, rx, ry) -> if (i % 2 == 0) drawOval(lerp(medio, claro, 0.55f), Offset(c.x - rx * 0.65f + lado * rx * 0.3f, c.y - ry * 0.98f), Size(rx * 1.3f, ry * 0.8f)) }
            x += w * az.entre(0.55f, 0.85f)
        }
        // Al pie se juntan en una sola sombra.
        drawPath(curva((0..12).map { Offset(-6f + 19f * it, 153f + az.entre(-2f, 2f)) }, 164f), oscuro)
        if (v.tinta || v.clima == Clima.NIEBLA && v.noche > 0.6f) return
        val n = suave(v.niebla, 0.4f, 0.9f)
        for (i in 0..8) mancha(Offset(-6f + 27f * i + az.entre(-9f, 9f), az.entre(134f, 166f)), 34f, az.entre(5f, 9f), lerp(v.nieblaLuz, v.nieblaSombra, 0.3f), 0.62f * n)
    }

    /**
     * **El día de niebla**, una capa entre casa y casa: lo que queda detrás se pierde [cuanto] más, hasta x = [hasta], con jirones que cruzan a distinta
     * altura. Así la calle se va por capas y no detrás de un velo.
     */
    fun DrawScope.velo(v: VistaPsicodelia, cuanto: Float, hasta: Float, cual: Int) {
        if (v.clima != Clima.NIEBLA || v.tinta) return
        val c = lerp(v.nieblaLuz, v.nieblaSombra, 0.22f); val az = Azar(Semilla.de(Semilla.de("psicodelia", "velo"), "$cual"))
        // Lo de la izquierda, liso, y solo el borde de la derecha se deshace: es lo que más pesa del día de niebla.
        val firme = (hasta * 0.6f).toInt().toFloat(); val b = 285f; drawRect(c.copy(alpha = cuanto), Offset.Zero, Size(firme, b))
        drawRect(Brush.horizontalGradient(0f to c.copy(alpha = cuanto), 0.45f to c.copy(alpha = cuanto * 0.62f), 1f to c.copy(alpha = 0f), startX = firme, endX = hasta), Offset(firme, 0f), Size(hasta - firme, b))
        repeat(5) { i -> val x = az.entre(-10f, hasta - 26f); val y = 92f + 26f * i + az.entre(-9f, 9f); mancha(Offset(x, y), az.entre(30f, 52f), az.entre(5f, 10f), lerp(v.nieblaLuz, Color.White, 0.2f * v.dia), 0.62f * cuanto + 0.12f) }
    }

    /** La cortina de la lluvia, detrás de las casas: se lleva la loma y la ladera, no lo que está cerca. Con nieve, más clara. */
    fun DrawScope.cortina(v: VistaPsicodelia) {
        if (v.tinta || v.clima != Clima.LLUVIA && v.clima != Clima.TORMENTA && v.clima != Clima.NIEVE) return
        val c = lerp(v.l.bruma, v.l.medio, if (v.clima == Clima.NIEVE) 0.15f else 0.4f)
        drawRect(Brush.verticalGradient(0f to c.copy(alpha = 0.1f), 0.5f to c.copy(alpha = 0.55f), 0.85f to c.copy(alpha = 0.4f), 1f to c.copy(alpha = 0f), startY = 0f, endY = 176f), Offset.Zero, Size(380f, 176f))
    }

    private data class Cercano(val forma: Path, val color: Color, val y0: Float, val y1: Float)

    /** El día de niebla, la que se arrastra por la calzada, por delante del coche, y la que se desfleca contra la casa grande. */
    fun DrawScope.nieblaDelSuelo(v: VistaPsicodelia) {
        if (v.clima != Clima.NIEBLA || v.tinta) return
        // Lo que está al pie de nuestra casa se ve: la acera y el asfalto de cerca salen de la niebla poco a poco.
        for ((forma, c, y0, y1) in listOf(Cercano(CallePsicodelia.losa(-6f, 9f, CamaraPsicodelia.BORDILLO, 11.5f), C.ASFALTO, 206f, 262f), Cercano(CallePsicodelia.losa(1f, 9f, 0.4f, CamaraPsicodelia.BORDILLO), C.ACERA, 218f, 290f))) {
            val t = v.cara(c, CamaraPsicodelia.N_CIELO, CamaraPsicodelia.calle(4f, 4f, 0f), mate = 0.4f); drawPath(forma, Brush.verticalGradient(listOf(t.copy(alpha = 0f), t.copy(alpha = 0.62f)), y0, y1)) }
        val az = Azar(Semilla.de("psicodelia", "arrastre")); val luz = lerp(v.nieblaLuz, Color.White, 0.2f * v.dia)
        for (i in 0..8) mancha(Offset(-14f + 23f * i + az.entre(-8f, 8f), 214f - 0.06f * i + az.entre(-13f, 15f)), az.entre(26f, 42f), az.entre(4f, 8f), luz, 0.6f - 0.055f * i)
        for ((x, y, r) in listOf(Triple(196f, 66f, 34f), Triple(232f, 58f, 30f), Triple(170f, 80f, 40f), Triple(206f, 150f, 30f), Triple(222f, 178f, 38f), Triple(330f, 74f, 34f), Triple(345f, 150f, 26f))) mancha(Offset(x + az.entre(-6f, 6f), y + az.entre(-4f, 4f)), r, r * 0.2f, luz, 0.42f)
    }

    /** La niebla que, al atardecer y de mañana, se mete por el fondo de la calle, por delante de las casas de abajo. */
    fun DrawScope.nieblaEnLaCalle(v: VistaPsicodelia) {
        val n = suave(v.niebla, 0.35f, 0.95f); if (n <= 0f || v.tinta) return
        val az = Azar(Semilla.de("psicodelia", "calle"))
        for (i in 0..9) { val x = -12f + 13f * i; mancha(Offset(x + az.entre(-6f, 6f), 178f - 0.12f * x + az.entre(-20f, 18f)), 30f, az.entre(6f, 11f), v.nieblaLuz, 0.6f * n * (1f - i / 11f)) }
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, v.nieblaLuz.copy(alpha = 0.22f * n), Color.Transparent), 120f, 214f), Offset(0f, 120f), Size(64f, 94f))
    }

}
