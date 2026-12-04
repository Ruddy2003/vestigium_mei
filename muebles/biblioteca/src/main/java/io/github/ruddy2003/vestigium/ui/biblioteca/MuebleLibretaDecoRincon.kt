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
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaDeco as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.luzMueble
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas
import io.github.ruddy2003.vestigium.ui.muebles.sombraMueble
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

/**
 * El rincón de la libreta de Art déco, sin la libreta: la pared de paneles de madera de raíz del vestíbulo del Ideario, con sus
 * juntas de latón y la cornisa de laca; el aplique de bronce con la media pantalla de vidrio esmerilado en tres pisos; el
 * escritorio de laca del salón de escribir, con la escribanía de cuero verde, el canto de latón, los cajones con su chapa de raíz
 * y el zócalo escalonado, sobre la alfombra granate con su greca; y, delante, el tintero, el secante y la llave.
 */
internal object RinconLibretaDeco {

    /** Lo de detrás de la libreta: la pared, la cornisa, el aplique y el escritorio. */
    fun DrawScope.detras(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        pared(s, l)
        juntas(s, l)
        cornisa(s, l)
        aplique(s, l)
        cubierta(s, l)
        frente(s, l)
        zocalo(s, l)
    }

    /** Lo de delante, en la cubierta: la escribanía con el tintero y la estilográfica, el secante y la llave. */
    fun DrawScope.delante(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        escribania(s, l)
        estilografica(s, l)
        secante(s, l)
        llave(s, l)
    }

    // ---------------------------------------------------------------- la pared

    /**
     * La pared de paneles de raíz. De día, más clara y cálida arriba a la izquierda (la luz de fuera del cuadro, como en el
     * Ideario) y más honda abajo, detrás del escritorio. De noche, hundida en el negro azulado, con el frío de la calle a la
     * izquierda y, alrededor del aplique, la raíz encendida en su color: una mancha más alta que ancha, sin borde.
     */
    private fun DrawScope.pared(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val w = s.w; val alto = s.mesaFondo
        if (!l.oscuro) {
            drawRect(Brush.horizontalGradient(listOf(mezcla(P.RAIZ, P.RAIZ_LUZ, 0.7f), P.RAIZ, mezcla(P.RAIZ, P.RAIZ_OSC, 0.42f)), 0f, w), Offset.Zero, Size(w, alto))
            drawRect(Brush.radialGradient(listOf(luzMueble(0.34f), luzMueble(0.12f), Color.Transparent), Offset(w * 0.02f, -12f * s.U), w * 0.78f), Offset.Zero, Size(w, alto))
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, sombraMueble(0.24f)), alto * 0.55f, alto), Offset(0f, alto * 0.55f), Size(w, alto * 0.45f))
        } else {
            val medio = alto * 0.5f
            drawRect(Brush.horizontalGradient(List(7) { i -> l.noche(P.RAIZ, 0f, s.frio(Offset(w * i / 6f, medio))) }, 0f, w), Offset.Zero, Size(w, alto))
            // La raíz encendida alrededor del aplique: su propio color, cálido, que se apaga hacia fuera.
            val caliente = calidoLibretaDeco(P.RAIZ)
            val radio = s.radioPared * s.U
            val pasos = listOf(0f, 0.05f, 0.11f, 0.19f, 0.29f, 0.42f, 0.58f, 0.78f, 1f)
            val estopas = pasos.map { f -> f to caliente.copy(alpha = (1.25f * exp(-f * s.radioPared / 48f)).coerceAtMost(1f) * (1f - f * f)) }.toTypedArray()
            clipRect(0f, 0f, w, alto) {
                scale(1f, 1.61f, s.aplique) { drawCircle(Brush.radialGradient(*estopas, center = s.aplique, radius = radio), radio, s.aplique) }
            }
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, P.NOCHE.copy(alpha = 0.3f)), alto * 0.6f, alto), Offset(0f, alto * 0.6f), Size(w, alto * 0.4f))
        }
        raiz(Rect(0f, s.cornisa, w, alto), s, l, 7101)
    }

    /**
     * La veta de la raíz: nubes más oscuras y más claras y, encima, los nudos (cada uno un racimo de ojos chicos con las aguas de
     * la veta alrededor), del color que les da la luz donde están. Detrás de la libreta no se pinta (no se ve).
     */
    private fun DrawScope.raiz(r: Rect, s: SitioLibretaDeco, l: LuzLibretaDeco, semilla: Int) {
        val u = s.U
        val nubeOsc = if (l.oscuro) P.NOCHE else P.RAIZ_OSC
        val nubeLuz = if (l.oscuro) hondoLibretaDeco(P.RAIZ_LUZ) else P.RAIZ_LUZ
        val n = (r.width / u * r.height / u / 5200f).toInt().coerceIn(6, 16)
        pinceladas(r, nubeOsc, semilla, n * 4, u, 0.07f)
        pinceladas(r, nubeLuz, semilla + 1, n * 2, u, 0.1f)
        val tapa = Rect(s.izq - 4f * u, s.pie - s.bh - 4f * u, s.der + s.v.x + 2f * u, s.pie)
        clipRect(r.left, r.top, r.right, r.bottom) {
            for (k in 0 until n) {
                val c = Offset(r.left + r.width * azar(semilla + 2, k), r.top + r.height * azar(semilla + 3, k))
                if (tapa.contains(c)) continue
                val veta = l.c(P.RAIZ_OSC, c, pared = true)
                val rr = (6f + 8f * azar(semilla + 4, k)) * u
                for (j in 0 until 3) {
                    val f = 1.4f + 1.1f * j
                    drawArc(veta.copy(alpha = 0.11f - 0.025f * j), 360f * azar(semilla + 6, k + 7 * j), 70f + 90f * azar(semilla + 7, k + 7 * j), false,
                        Offset(c.x - rr * f * 1.7f, c.y - rr * f * 0.7f), Size(rr * f * 3.4f, rr * f * 1.4f), style = Stroke((0.6f + 0.25f * j) * u))
                }
                val ojos = 3 + (4 * azar(semilla + 8, k)).toInt()
                val brillo = l.brillo(c, 0.2f)
                for (j in 0 until ojos) {
                    val a = 6.28f * azar(semilla + 9 + j, k)
                    val d = rr * (0.1f + 0.9f * azar(semilla + 20 + j, k))
                    val p = Offset(c.x + d * 1.3f * cos(a), c.y + d * 0.75f * sin(a))
                    val ro = u * (0.8f + 1.5f * azar(semilla + 40 + j, k))
                    drawCircle(veta.copy(alpha = 0.4f), ro, p)
                    drawCircle(veta.copy(alpha = 0.2f), ro * 2.1f, p, style = Stroke(0.6f * u))
                    drawCircle(brillo, ro * 0.45f, p + Offset(ro * 1.3f, ro * 1.3f))
                }
            }
        }
    }

    /** Las juntas de los paneles: la ranura en sombra y su filete de latón, por tramos (de noche se encienden cerca del aplique). */
    private fun DrawScope.juntas(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U
        for (k in -3..3) {
            val x = s.cx + k * 140f * u
            if (x < -2f * u || x > s.w + 2f * u) continue
            val y0 = s.cornisa; val y1 = s.mesaFondo
            val tramos = 6
            val paso = (y1 - y0) / tramos
            for (j in 0 until tramos) {
                val p = Offset(x, y0 + paso * (j + 0.5f))
                drawRect(l.sombra(0.4f), Offset(x - 1.6f * u, y0 + paso * j), Size(1.6f * u, paso + 0.5f))
                drawRect(l.c(P.ORO, p, pared = true, piso = 0.12f), Offset(x, y0 + paso * j), Size(1.5f * u, paso + 0.5f))
                drawRect(l.brillo(p, 0.5f), Offset(x, y0 + paso * j), Size(0.55f * u, paso + 0.5f))
            }
        }
    }

    /** La cornisa de laca de arriba con su brillo largo, el doble filete de oro y la sombra que deja en la raíz. */
    private fun DrawScope.cornisa(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U; val w = s.w; val cor = s.cornisa
        val laca = mezcla(P.LACA, P.LACA_LUZ, 0.35f)
        drawRect(Brush.horizontalGradient(List(9) { i -> l.c(laca, Offset(w * i / 8f, cor / 2f)) }, 0f, w), Offset.Zero, Size(w, cor))
        drawRect(Brush.horizontalGradient(List(9) { i -> l.brillo(Offset(w * i / 8f, cor), 0.1f) }, 0f, w), Offset(0f, cor * 0.28f), Size(w, cor * 0.26f))
        drawRect(l.sombra(0.34f), Offset(0f, cor + 2f * u), Size(w, 2.6f * u))
        drawRect(l.sombra(0.16f), Offset(0f, cor + 4.6f * u), Size(w, 5f * u))
        filete(0f, w, cor, 2f * u, s, l)
        filete(0f, w, cor + 3.6f * u, 1f * u, s, l)
    }

    /** Un filete de oro a lo ancho, con su luz arriba, por tramos. */
    private fun DrawScope.filete(x0: Float, x1: Float, y: Float, g: Float, s: SitioLibretaDeco, l: LuzLibretaDeco, tramos: Int = 8) {
        val paso = (x1 - x0) / tramos
        for (k in 0 until tramos) {
            val p = Offset(x0 + paso * (k + 0.5f), y)
            drawRect(l.c(P.ORO, p, piso = 0.14f), Offset(x0 + paso * k, y), Size(paso + 0.5f, g))
            drawRect(l.brillo(p, 0.55f), Offset(x0 + paso * k, y), Size(paso + 0.5f, g * 0.35f))
        }
    }

    // ---------------------------------------------------------------- el aplique

    /** Los tres pisos de la media pantalla: (medio ancho abajo, medio ancho arriba, alto de arriba, alto de abajo), en [U]. */
    private val PISOS = listOf(floatArrayOf(19f, 16.5f, 1f, 13f), floatArrayOf(14f, 11.5f, -10f, 1f), floatArrayOf(9f, 6.5f, -19f, -10f))

    /**
     * El aplique de bronce de la derecha: la placa escalonada en la pared y la media pantalla de vidrio esmerilado en tres pisos
     * con sus aros (la de la lámpara del Ideario, aquí de pared). De día, apagado: el vidrio frío y mate, con su claro a la
     * izquierda y su sombra en la pared; de noche, encendido.
     */
    private fun DrawScope.aplique(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U; val a = s.aplique
        val placa = listOf(Rect(a.x - 3f * u, a.y - 40f * u, a.x + 3f * u, a.y - 36f * u), Rect(a.x - 5.5f * u, a.y - 36f * u, a.x + 5.5f * u, a.y + 20f * u),
            Rect(a.x - 3.5f * u, a.y + 20f * u, a.x + 3.5f * u, a.y + 25f * u))
        val pisos = PISOS.map { p -> poligonoLibretaDeco(a.x - p[0] * u, a.y + p[3] * u, a.x - p[1] * u, a.y + p[2] * u, a.x + p[1] * u, a.y + p[2] * u, a.x + p[0] * u, a.y + p[3] * u) }
        // De día, su sombra blanda en la pared, abajo a la derecha; de noche no echa sombra de sí mismo: es la fuente.
        if (!l.oscuro) {
            val sombra = Path().apply { placa.forEach { addRect(it) }; pisos.forEach { addPath(it) } }
            sombraBlandaLibretaDeco(sombra, Offset(9f * u, 7f * u), sombraMueble(0.22f), 10)
        }
        // La placa escalonada de bronce.
        placa.forEach { r ->
            drawRect(if (l.oscuro) l.noche(P.BRONCE, 0.85f, 0f) else l.c(P.BRONCE, r.center), r.topLeft, r.size)
            drawRect(if (l.oscuro) P.LLAMA.copy(alpha = 0.5f) else luzMueble(0.4f), r.topLeft, Size(1f * u, r.height))
            drawRect(l.sombra(0.3f), Offset(r.right - 1.6f * u, r.top), Size(1.6f * u, r.height))
        }
        // La media pantalla, de abajo arriba.
        pisos.forEachIndexed { i, f ->
            val p = PISOS[i]
            val r = Rect(a.x - p[0] * u, a.y + p[2] * u, a.x + p[0] * u, a.y + p[3] * u)
            if (l.oscuro) {
                drawPath(f, mezcla(P.PANTALLA, P.LLAMA, 0.32f))
                clipPath(f) {
                    drawOval(P.PANTALLA, Offset(r.left + r.width * 0.12f, r.top - r.height * 0.3f), Size(r.width * 0.76f, r.height * 1.9f))
                    drawOval(Color(0xFFFFF7DE), Offset(r.left + r.width * 0.3f, r.top + r.height * (0.2f - 0.2f * i)), Size(r.width * 0.4f, r.height * 1.4f))
                    drawRect(mezcla(P.LLAMA, P.BRONCE, 0.35f).copy(alpha = 0.35f), Offset(r.right - r.width * 0.1f, r.top), Size(r.width * 0.1f, r.height))
                }
            } else {
                drawPath(f, l.c(P.VIDRIO, r.center))
                clipPath(f) {
                    drawRect(luzMueble(0.42f), Offset(r.left + r.width * 0.08f, r.top), Size(r.width * 0.2f, r.height))
                    drawRect(luzMueble(0.5f), Offset(r.left + r.width * 0.14f, r.top), Size(r.width * 0.05f, r.height))
                    drawRect(sombraMueble(0.14f), Offset(r.left + r.width * 0.56f, r.top), Size(r.width * 0.44f, r.height))
                    drawRect(sombraMueble(0.16f), Offset(r.left + r.width * 0.8f, r.top), Size(r.width * 0.2f, r.height))
                    drawRect(sombraMueble(0.12f), Offset(r.left, r.bottom - r.height * 0.22f), Size(r.width, r.height * 0.22f))
                }
            }
            clipPath(f) {
                val nervios = 9 - 2 * i
                for (k in 1 until nervios) {
                    val nx = r.left + r.width * k / nervios
                    drawLine(if (l.oscuro) mezcla(P.LLAMA, P.BRONCE, 0.5f).copy(alpha = 0.22f) else sombraMueble(0.1f), Offset(nx, r.top), Offset(nx + (nx - a.x) * 0.1f, r.bottom), 0.8f * u)
                }
            }
            val aro = Rect(r.left - 0.8f * u, r.bottom - 1.6f * u, r.right + 0.8f * u, r.bottom)
            drawRect(if (l.oscuro) mezcla(P.BRONCE, P.LACA, 0.25f) else l.c(P.BRONCE, aro.center), aro.topLeft, aro.size)
            drawRect(if (l.oscuro) P.LLAMA.copy(alpha = 0.6f) else luzMueble(0.45f), aro.topLeft, Size(aro.width, 0.6f * u))
        }
        // El remate de arriba y la bellota de abajo.
        val bronce = if (l.oscuro) l.noche(P.BRONCE, 0.9f, 0f) else l.c(P.BRONCE, a)
        drawRect(bronce, Offset(a.x - 4f * u, a.y - 21f * u), Size(8f * u, 2f * u))
        drawCircle(mezcla(bronce, P.ORO, 0.3f), 1.8f * u, Offset(a.x, a.y - 22.5f * u))
        drawRect(bronce, Offset(a.x - 2.5f * u, a.y + 13f * u), Size(5f * u, 2.6f * u))
        drawCircle(mezcla(bronce, P.ORO, 0.3f), 2f * u, Offset(a.x, a.y + 17f * u))
        drawCircle(if (l.oscuro) Color(0xFFFFF0CF).copy(alpha = 0.9f) else luzMueble(0.8f), 0.7f * u, Offset(a.x - 0.6f * u, a.y + 16.3f * u))
    }

    // ---------------------------------------------------------------- el escritorio

    /** Un degradado a lo ancho con el color [base] según la luz en cada punto de la línea [y]. */
    private fun anchoLuz(base: Color, y: Float, s: SitioLibretaDeco, l: LuzLibretaDeco, mira: Boolean = false, piso: Float = 0f): Brush =
        Brush.horizontalGradient(List(11) { i -> l.c(base, Offset(s.w * i / 10f, y), mira = mira, piso = piso) }, 0f, s.w)

    /**
     * La cubierta del escritorio, vista de canto: la tira de laca de atrás, la escribanía de cuero verde con su filete de oro
     * gofrado y la tira de laca de delante con su brillo; la sombra de la pared en el borde de atrás.
     */
    private fun DrawScope.cubierta(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U; val w = s.w
        val y0 = s.mesaFondo; val y1 = s.mesaFrente
        drawRect(l.sombra(0.3f), Offset(0f, y0 - 3f * u), Size(w, 3f * u))
        drawRect(anchoLuz(P.LACA_LUZ, y0, s, l), Offset(0f, y0), Size(w, 1.8f * u))
        val cuero = Rect(0f, y0 + 1.8f * u, w, y1 - 2.8f * u)
        drawRect(anchoLuz(P.CUERO, cuero.center.y, s, l), cuero.topLeft, cuero.size)
        drawRect(Brush.verticalGradient(listOf(l.sombra(0.3f), Color.Transparent), cuero.top, cuero.top + 4f * u), cuero.topLeft, Size(w, 4f * u))
        pinceladas(cuero, if (l.oscuro) P.NOCHE else P.CUERO_OSC, 7201, 14, u, 0.12f)
        // El filete de oro gofrado del cuero, por tramos.
        val tramos = 10
        val paso = w / tramos
        for (k in 0 until tramos) {
            val p = Offset(paso * (k + 0.5f), y1 - 4.2f * u)
            drawRect(l.c(P.ORO, p, piso = 0.1f), Offset(paso * k, y1 - 4.4f * u), Size(paso + 0.5f, 0.7f * u))
        }
        drawRect(anchoLuz(P.LACA_LUZ, y1, s, l), Offset(0f, y1 - 2.8f * u), Size(w, 2.8f * u))
        drawRect(Brush.horizontalGradient(List(11) { i -> l.brillo(Offset(w * i / 10f, y1), 0.22f) }, 0f, w), Offset(0f, y1 - 2.8f * u), Size(w, 0.9f * u))
    }

    /**
     * El canto de latón y el frente de laca del escritorio, con sus brillos largos, y los tres cajones: la chapa de raíz en su
     * marco de laca con su filete de oro, los tiradores escalonados de níquel y, en el del medio, la bocallave.
     */
    private fun DrawScope.frente(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U; val w = s.w
        val y0 = s.mesaFrente; val y1 = s.canto
        drawRect(anchoLuz(P.ORO, y0, s, l, piso = 0.12f), Offset(0f, y0), Size(w, y1 - y0))
        drawRect(Brush.horizontalGradient(List(11) { i -> l.brillo(Offset(w * i / 10f, y0), 0.6f) }, 0f, w), Offset(0f, y0), Size(w, 0.9f * u))
        drawRect(l.sombra(0.35f), Offset(0f, y1 - 1f * u), Size(w, 1f * u))
        // El frente de laca.
        val f = Rect(0f, y1, w, s.cajones)
        drawRect(anchoLuz(P.LACA, f.center.y, s, l), f.topLeft, f.size)
        drawRect(l.sombra(0.4f), Offset(0f, y1), Size(w, 2.2f * u))
        // Los cajones.
        val medio = Rect(s.nx - 64f * u, y1 + 3.5f * u, s.nx + 64f * u, s.cajones - 3f * u)
        cajon(medio, s, l, 0)
        cajon(Rect(medio.left - 136f * u, medio.top, medio.left - 6f * u, medio.bottom), s, l, 1)
        cajon(Rect(medio.right + 6f * u, medio.top, medio.right + 136f * u, medio.bottom), s, l, 2)
        // Los brillos largos de la laca, a lo alto (de noche, el del aplique a la derecha).
        for (k in 0 until 3) {
            val x = if (l.oscuro) s.aplique.x - (10f + 26f * k) * u else w * (0.08f + 0.2f * k)
            val p = Offset(x, f.center.y)
            drawRect(l.brillo(p, if (k == 0) 0.1f else 0.06f), Offset(x, f.top + 2.2f * u), Size((7f - 2f * k) * u, f.height - 2.2f * u))
        }
    }

    /** Un cajón: la chapa de raíz en su marco, el filete de oro, la ranura en sombra y los tiradores. [n]: 0 el del medio. */
    private fun DrawScope.cajon(r: Rect, s: SitioLibretaDeco, l: LuzLibretaDeco, n: Int) {
        val u = s.U
        if (r.right < 0f || r.left > s.w) return
        drawRect(l.sombra(0.55f), Offset(r.left - 0.8f * u, r.top - 0.8f * u), Size(r.width + 1.6f * u, 1.2f * u))
        drawRect(l.sombra(0.4f), Offset(r.right, r.top), Size(1f * u, r.height))
        val chapa = r.deflate(2.6f * u)
        // De noche, la chapa recibe un poco más del calor del aplique (sobre todo la del cajón de la derecha, que está debajo).
        fun raiz(x: Float): Color {
            val p = Offset(x, chapa.center.y)
            return if (l.oscuro) l.noche(P.RAIZ_CAJON, s.calido(p) * 1.7f, s.frio(p)) else l.c(P.RAIZ_CAJON, p)
        }
        drawRect(Brush.horizontalGradient(listOf(raiz(chapa.left), raiz(chapa.right)), chapa.left, chapa.right), chapa.topLeft, chapa.size)
        pinceladas(chapa, if (l.oscuro) P.NOCHE else P.RAIZ_OSC, 7300 + n, 6, u, 0.16f)
        pinceladas(chapa, if (l.oscuro) hondoLibretaDeco(P.RAIZ_LUZ) else P.RAIZ_LUZ, 7310 + n, 4, u, 0.14f)
        drawRect(l.c(P.ORO, chapa.center, piso = 0.1f), chapa.topLeft, chapa.size, style = Stroke(0.8f * u))
        drawRect(l.brillo(chapa.center, if (l.oscuro) 0.7f else 0.35f), chapa.topLeft, Size(chapa.width, 0.6f * u))
        val tiradores = if (n == 0) listOf(r.left + r.width * 0.22f, r.right - r.width * 0.22f) else listOf(r.center.x)
        tiradores.forEach { x -> tirador(Offset(x, r.center.y), s, l) }
        if (n == 0) bocallave(r.center, s, l)
    }

    /** El tirador de níquel: la placa escalonada en tres gradas y la barra, con su brillo y su sombra. */
    private fun DrawScope.tirador(c: Offset, s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U
        val niquel = l.c(P.NIQUEL, c, piso = 0.1f)
        val osc = l.c(P.NIQUEL_OSC, c)
        val placa = poligonoLibretaDeco(c.x - 7f * u, c.y + 1f * u, c.x - 7f * u, c.y - 1f * u, c.x - 4.5f * u, c.y - 1f * u, c.x - 4.5f * u, c.y - 2.8f * u,
            c.x + 4.5f * u, c.y - 2.8f * u, c.x + 4.5f * u, c.y - 1f * u, c.x + 7f * u, c.y - 1f * u, c.x + 7f * u, c.y + 1f * u)
        translate(0.8f * u, 1f * u) { drawPath(placa, l.sombra(0.45f)) }
        drawPath(placa, osc)
        drawRect(niquel, Offset(c.x - 4.5f * u, c.y - 2.8f * u), Size(9f * u, 1f * u))
        val barra = Rect(c.x - 6f * u, c.y + 1.4f * u, c.x + 6f * u, c.y + 3.4f * u)
        drawRect(l.sombra(0.4f), barra.topLeft + Offset(0.6f * u, 1f * u), barra.size)
        drawRect(niquel, barra.topLeft, barra.size)
        drawRect(l.brillo(c, 0.8f).takeIf { !l.oscuro } ?: P.LLAMA.copy(alpha = (0.8f * s.calido(c)).coerceIn(0f, 1f)), barra.topLeft, Size(barra.width, 0.6f * u))
        drawRect(osc, Offset(barra.left, barra.bottom - 0.6f * u), Size(barra.width, 0.6f * u))
    }

    /** La bocallave de níquel escalonada, con el ojo de la cerradura. */
    private fun DrawScope.bocallave(c: Offset, s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U
        val rombo = poligonoLibretaDeco(c.x, c.y - 5f * u, c.x + 3.6f * u, c.y, c.x, c.y + 5f * u, c.x - 3.6f * u, c.y)
        translate(0.6f * u, 0.8f * u) { drawPath(rombo, l.sombra(0.4f)) }
        drawPath(rombo, l.c(P.NIQUEL, c, piso = 0.1f))
        drawPath(rombo, l.c(P.NIQUEL_OSC, c), style = Stroke(0.5f * u))
        drawCircle(P.TINTA, 0.9f * u, Offset(c.x, c.y - 0.8f * u))
        drawPath(poligonoLibretaDeco(c.x - 0.5f * u, c.y - 0.6f * u, c.x + 0.5f * u, c.y - 0.6f * u, c.x + 0.8f * u, c.y + 2f * u, c.x - 0.8f * u, c.y + 2f * u), P.TINTA)
    }

    /**
     * El zócalo escalonado del escritorio (la grada de arriba con su filete de oro y la de abajo, metida, con el escalonado de
     * oro en el medio) y la alfombra granate con su greca de oro, como la del vestíbulo del Ideario.
     */
    private fun DrawScope.zocalo(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U; val w = s.w
        val y0 = s.cajones; val y2 = s.alfombra
        val y1 = y0 + 5f * u
        drawRect(anchoLuz(P.LACA_LUZ, y0, s, l), Offset(0f, y0), Size(w, y1 - y0))
        filete(0f, w, y0 + 1.2f * u, 0.9f * u, s, l, 10)
        drawRect(l.sombra(0.3f), Offset(0f, y1 - 1f * u), Size(w, 1f * u))
        drawRect(anchoLuz(P.LACA, y1, s, l), Offset(0f, y1), Size(w, y2 - y1))
        drawRect(l.sombra(0.35f), Offset(0f, y1), Size(w, 2f * u))
        // El escalonado de oro del medio, bajo la libreta.
        val c = Offset(s.nx, y2 - 2f * u)
        val zig = Path().apply {
            moveTo(c.x - 40f * u, c.y); lineTo(c.x - 26f * u, c.y); lineTo(c.x - 26f * u, c.y - 2f * u); lineTo(c.x - 14f * u, c.y - 2f * u)
            lineTo(c.x - 14f * u, c.y - 4f * u); lineTo(c.x + 14f * u, c.y - 4f * u); lineTo(c.x + 14f * u, c.y - 2f * u); lineTo(c.x + 26f * u, c.y - 2f * u)
            lineTo(c.x + 26f * u, c.y); lineTo(c.x + 40f * u, c.y)
        }
        drawPath(zig, l.c(P.ORO, c, piso = 0.1f), style = Stroke(0.8f * u))
        // La alfombra, con su greca y la sombra del escritorio.
        val a = Rect(0f, y2, w, s.h)
        drawRect(anchoLuz(P.ALFOMBRA, a.center.y, s, l), a.topLeft, a.size)
        pinceladas(a, if (l.oscuro) P.NOCHE else Color(0xFF3E0E16), 7401, 10, u, 0.18f)
        val yg = y2 + 4.5f * u
        val greca = Path().apply {
            var x = -6f * u
            moveTo(x, yg + 3f * u)
            while (x < w + 12f * u) {
                lineTo(x + 3f * u, yg + 3f * u); lineTo(x + 3f * u, yg); lineTo(x + 9f * u, yg); lineTo(x + 9f * u, yg + 3f * u); lineTo(x + 12f * u, yg + 3f * u)
                x += 12f * u
            }
        }
        drawPath(greca, Brush.horizontalGradient(List(11) { i -> l.c(P.ORO, Offset(w * i / 10f, yg), piso = 0.08f).copy(alpha = 0.85f) }, 0f, w), style = Stroke(1f * u))
        drawRect(l.c(P.ORO, Offset(s.cx, yg), piso = 0.08f).copy(alpha = 0.6f), Offset(0f, yg + 6.2f * u), Size(w, 0.7f * u))
        drawRect(Brush.verticalGradient(listOf(l.sombra(0.5f), Color.Transparent), y2, y2 + 4f * u), Offset(0f, y2), Size(w, 4f * u))
    }

    // ---------------------------------------------------------------- lo de la cubierta

    /** La sombra de contacto de lo que pisa la cubierta: de día, a la derecha; de noche, hacia fuera del aplique. */
    private fun DrawScope.contacto(c: Offset, ancho: Float, alto: Float, s: SitioLibretaDeco, l: LuzLibretaDeco, a: Float = 0.4f) {
        val dx = if (l.oscuro) (if (c.x < s.aplique.x) -0.25f else 0.25f) else 0.12f
        drawOval(l.sombra(a), Offset(c.x - ancho / 2f + ancho * dx, c.y - alto / 2f), Size(ancho, alto))
    }

    /**
     * La escribanía: la peana de ónix verde con sus vetas y su bisel, y el tintero de vidrio tallado (tres caras, la tinta que se
     * ve por dentro) con su tapa de níquel escalonada. El ónix y el vidrio de la izquierda reciben de noche el frío de la calle.
     */
    private fun DrawScope.escribania(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U; val t = s.tintero
        val base = Rect(t.x - 28f * u, t.y - 6f * u, t.x + 28f * u, t.y)
        contacto(Offset(base.center.x, base.bottom), base.width * 1.05f, 4f * u, s, l, 0.45f)
        drawRect(l.c(P.ONIX, base.center), base.topLeft, base.size)
        drawRect(l.c(mezcla(P.ONIX, P.ONIX_VETA, 0.35f), base.center), base.topLeft, Size(base.width, 1.6f * u))
        clipRect(base.left, base.top + 1.6f * u, base.right, base.bottom) {
            for (k in 0 until 3) {
                val y = base.top + (2.6f + 1.2f * k) * u
                drawLine(l.c(P.ONIX_VETA, base.center).copy(alpha = 0.4f), Offset(base.left + 4f * u * k, y), Offset(base.right, y + (1.8f - 1.6f * k) * u), 0.6f * u)
            }
            drawRect(l.sombra(0.3f), Offset(base.right - 9f * u, base.top), Size(9f * u, base.height))
            drawRect(l.filoFrio(base.center, 1.3f), Offset(base.left, base.top), Size(1.4f * u, base.height))
        }
        drawRect(l.brillo(base.center, 0.5f), base.topLeft, Size(base.width, 0.6f * u))
        // El tintero de vidrio tallado.
        val v = Rect(t.x - 18f * u, base.top - 13f * u, t.x - 2f * u, base.top)
        contacto(Offset(v.center.x, v.bottom), v.width * 1.1f, 2.4f * u, s, l, 0.35f)
        val tercio = v.width / 3f
        drawRect(l.c(mezcla(P.CRISTAL, P.LUZ, 0.35f), v.center, mira = true, piso = 0.05f), v.topLeft, Size(tercio, v.height))
        drawRect(l.c(P.CRISTAL, v.center), Offset(v.left + tercio, v.top), Size(tercio, v.height))
        drawRect(l.c(mezcla(P.CRISTAL, P.ONIX, 0.45f), v.center), Offset(v.left + 2f * tercio, v.top), Size(tercio, v.height))
        // La tinta que se ve por dentro, y los filos de las caras.
        drawRect(l.c(Color(0xFF1C2333), v.center).copy(alpha = 0.85f), Offset(v.left + 2.4f * u, v.top + v.height * 0.45f), Size(v.width - 4.8f * u, v.height * 0.45f))
        drawRect(l.filoFrio(v.center, 1.6f), v.topLeft, Size(1.2f * u, v.height))
        drawLine(l.brillo(v.center, 0.7f), Offset(v.left + tercio, v.top + 1f * u), Offset(v.left + tercio, v.bottom - 1f * u), 0.7f * u)
        drawLine(l.sombra(0.3f), Offset(v.left + 2f * tercio, v.top + 1f * u), Offset(v.left + 2f * tercio, v.bottom - 1f * u), 0.6f * u)
        // La tapa de níquel escalonada, con su pomo.
        val niquel = l.c(P.NIQUEL, v.center, piso = 0.1f)
        drawRect(niquel, Offset(v.left - 1f * u, v.top - 2.4f * u), Size(v.width + 2f * u, 2.4f * u))
        drawRect(niquel, Offset(v.left + 3f * u, v.top - 4.4f * u), Size(v.width - 6f * u, 2f * u))
        drawCircle(niquel, 1.6f * u, Offset(v.center.x, v.top - 5.6f * u))
        drawRect(l.brillo(v.center, 0.8f), Offset(v.left - 1f * u, v.top - 2.4f * u), Size(v.width + 2f * u, 0.6f * u))
        drawRect(l.sombra(0.35f), Offset(v.right - 3f * u, v.top - 2.4f * u), Size(4f * u, 2.4f * u))
        drawRect(l.filoFrio(v.center, 1.6f), Offset(v.left - 1f * u, v.top - 2.4f * u), Size(1f * u, 2.4f * u))
        // De noche, el frío de la calle en lo de arriba de la tapa y en el canto de la copa: que se lean contra la pared honda.
        if (l.oscuro) {
            drawRect(l.filoFrio(v.center, 1.2f), Offset(v.left - 1f * u, v.top - 2.4f * u), Size((v.width + 2f * u) * 0.6f, 0.6f * u))
            drawRect(l.filoFrio(v.center, 1.2f), Offset(v.left + 3f * u, v.top - 4.4f * u), Size((v.width - 6f * u) * 0.6f, 0.5f * u))
        }
        // El portaplumas: la copa de ónix donde se mete la estilográfica.
        val cp = Offset(t.x + 14f * u, base.top)
        val copa = poligonoLibretaDeco(cp.x - 2.6f * u, cp.y, cp.x - 4.4f * u, cp.y - 7f * u, cp.x + 4.4f * u, cp.y - 7f * u, cp.x + 2.6f * u, cp.y)
        drawPath(copa, l.c(P.ONIX, cp))
        drawRect(l.c(mezcla(P.ONIX, P.ONIX_VETA, 0.4f), cp), Offset(cp.x - 4.4f * u, cp.y - 7.6f * u), Size(8.8f * u, 1.2f * u))
        drawLine(l.sombra(0.3f), Offset(cp.x + 2f * u, cp.y - 6.6f * u), Offset(cp.x + 1.4f * u, cp.y - 0.4f * u), 1.6f * u)
        if (l.oscuro) drawLine(l.filoFrio(cp, 1.6f), Offset(cp.x - 4.2f * u, cp.y - 7f * u), Offset(cp.x - 2.5f * u, cp.y), 0.7f * u)
    }

    /** La estilográfica de laca negra en su copa, inclinada hacia la libreta: el capuchón con su anilla y su clip de oro. */
    private fun DrawScope.estilografica(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U
        val p = Offset(s.tintero.x + 14f * u, s.tintero.y - 13f * u)
        val largo = 40f * u; val g = 3.4f * u
        val ang = -58f
        rotate(ang, p) {
            val r = Rect(p.x, p.y - g / 2f, p.x + largo, p.y + g / 2f)
            if (!l.oscuro) translate(2f * u, 3f * u) { drawRoundRect(sombraMueble(0.14f), r.topLeft, r.size, androidx.compose.ui.geometry.CornerRadius(g / 2f)) }
            drawRoundRect(l.c(P.LACA_LUZ, r.center), r.topLeft, r.size, androidx.compose.ui.geometry.CornerRadius(g / 2f))
            drawRect(l.brillo(r.center, 0.4f), Offset(r.left + 2f * u, r.top + 0.5f * u), Size(r.width - 4f * u, 0.7f * u))
            // De noche, el filo frío de la calle en el canto que mira arriba a la izquierda: la pluma se lee contra la pared.
            if (l.oscuro) drawRect(l.filoFrio(r.center, 1.8f), Offset(r.left + 1f * u, r.top), Size(r.width - 2f * u, 0.7f * u))
            val oro = l.c(P.ORO, r.center, piso = 0.15f)
            drawRect(oro, Offset(r.left + largo * 0.56f, r.top), Size(1.6f * u, g))
            drawRect(oro, Offset(r.left + largo * 0.62f, r.top - 0.6f * u), Size(largo * 0.26f, 0.8f * u))
            drawCircle(oro, 0.9f * u, Offset(r.left + largo * 0.88f, r.top - 0.2f * u))
        }
    }

    /**
     * El secante de balancín: la suela curva de laca con el papel secante (marfil teñido de granate, con dos manchas de tinta) que
     * sube por las puntas, la tabla de arriba con su filete de oro y el pomo de latón.
     */
    private fun DrawScope.secante(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U; val x = s.secante.x; val y = s.secante.y
        val m = 18f * u
        contacto(Offset(x, y), m * 2.2f, 3.4f * u, s, l, 0.45f)
        val suela = Path().apply {
            moveTo(x - m, y - 8f * u); lineTo(x + m, y - 8f * u)
            cubicTo(x + m * 0.88f, y + 1.2f * u, x - m * 0.88f, y + 1.2f * u, x - m, y - 8f * u)
            close()
        }
        val c = Offset(x, y - 4f * u)
        drawPath(suela, l.c(mezcla(P.LACA, P.LACA_LUZ, 0.7f), c))
        clipPath(suela) {
            drawRect(l.brillo(c, 0.14f), Offset(x - m, y - 8f * u), Size(m * 0.6f, 10f * u))
            drawRect(l.sombra(0.25f), Offset(x + m * 0.35f, y - 8f * u), Size(m, 10f * u))
        }
        val papel = Path().apply { moveTo(x - m, y - 8f * u); cubicTo(x - m * 0.88f, y + 1.2f * u, x + m * 0.88f, y + 1.2f * u, x + m, y - 8f * u) }
        drawPath(papel, l.c(mezcla(P.GRANATE, P.MARFIL, 0.68f), c), style = Stroke(2.6f * u))
        drawCircle(l.c(P.TINTA, c).copy(alpha = 0.5f), 1f * u, Offset(x - 5f * u, y - 1.3f * u))
        drawCircle(l.c(P.TINTA, c).copy(alpha = 0.4f), 0.8f * u, Offset(x + 6f * u, y - 1.6f * u))
        val tabla = Rect(x - m - 1.2f * u, y - 11.4f * u, x + m + 1.2f * u, y - 8f * u)
        drawRect(l.c(mezcla(P.LACA, P.LACA_LUZ, 0.45f), c), tabla.topLeft, tabla.size)
        drawRect(l.c(P.ORO, c, piso = 0.15f), tabla.topLeft, Size(tabla.width, 1.1f * u))
        drawRect(l.sombra(0.3f), Offset(tabla.right - 8f * u, tabla.top + 1.1f * u), Size(8f * u, tabla.height - 1.1f * u))
        val oro = l.c(P.ORO, c, piso = 0.15f)
        drawRect(mezcla(oro, P.ORO_OSC, 0.4f), Offset(x - 1.6f * u, y - 15f * u), Size(3.2f * u, 3.6f * u))
        drawCircle(oro, 3.6f * u, Offset(x, y - 17.6f * u))
        drawCircle(l.sombra(0.3f), 2f * u, Offset(x + 1.3f * u, y - 16.8f * u))
        drawCircle(if (l.oscuro) P.LLAMA.copy(alpha = (0.95f * s.calido(c)).coerceIn(0f, 1f)) else luzMueble(0.85f), 1f * u, Offset(x - 1.2f * u, y - 18.8f * u))
    }

    /**
     * La llave de la habitación, dejada en la cubierta: el ojo, la caña y el paletón de latón, y la chapa granate ovalada con su
     * cerco de latón (sin número), unidas por la anilla.
     */
    private fun DrawScope.llave(s: SitioLibretaDeco, l: LuzLibretaDeco) {
        val u = s.U; val p = s.llave
        val laton = l.c(P.ORO, p, piso = 0.15f)
        val sombra = l.sombra(0.4f)
        rotate(-9f, p) {
            // La chapa, tumbada (un óvalo ancho), a la izquierda.
            val ch = Rect(p.x - 13f * u, p.y - 2.6f * u, p.x - 1f * u, p.y + 2.6f * u)
            drawOval(sombra, ch.topLeft + Offset(1f * u, 1f * u), ch.size)
            drawOval(laton, ch.topLeft, ch.size)
            drawOval(l.c(P.GRANATE, p), ch.deflate(0.9f * u).topLeft, ch.deflate(0.9f * u).size)
            drawOval(l.brillo(p, 0.35f), Offset(ch.left + 2.5f * u, ch.top + 1.1f * u), Size(ch.width * 0.4f, 1f * u))
            drawLine(laton.copy(alpha = 0.7f), Offset(ch.left + 3.5f * u, ch.center.y + 0.6f * u), Offset(ch.right - 3.5f * u, ch.center.y + 0.6f * u), 0.5f * u)
            // La anilla, el ojo y la caña con su paletón.
            drawCircle(laton, 1.4f * u, Offset(p.x + 0.6f * u, p.y), style = Stroke(0.7f * u))
            drawCircle(sombra, 2.4f * u, Offset(p.x + 4.6f * u, p.y + 0.8f * u), style = Stroke(1.1f * u))
            drawCircle(laton, 2.4f * u, Offset(p.x + 4.2f * u, p.y), style = Stroke(1.1f * u))
            drawLine(sombra, Offset(p.x + 7f * u, p.y + 0.8f * u), Offset(p.x + 20f * u, p.y + 0.8f * u), 1.2f * u, cap = StrokeCap.Round)
            drawLine(laton, Offset(p.x + 6.6f * u, p.y), Offset(p.x + 19.6f * u, p.y), 1.2f * u, cap = StrokeCap.Round)
            drawRect(laton, Offset(p.x + 15.6f * u, p.y), Size(1.3f * u, 2.6f * u))
            drawRect(laton, Offset(p.x + 18.2f * u, p.y), Size(1.3f * u, 2f * u))
            drawLine(l.brillo(p, 0.6f), Offset(p.x + 7f * u, p.y - 0.4f * u), Offset(p.x + 18f * u, p.y - 0.4f * u), 0.4f * u)
        }
    }
}
