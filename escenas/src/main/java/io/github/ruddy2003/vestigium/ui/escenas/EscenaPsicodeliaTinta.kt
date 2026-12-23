package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * **La noche de tinta**: el cuadro entero en tres tintas planas sobre el negro (magenta, bermellón y ultramar), a la manera del
 * cartel. En la fase 1 es solo una prueba de que las masas se leen con tres valores: cada cara se queda con una de cuatro planchas según
 * su claridad (negro, ultramar, magenta, bermellón) y lo encendido, en el crema del papel; el cielo y la niebla son bandas de
 * borde plano que fluyen. No se mueve ni parpadea.
 */
internal object TintaPsicodelia {
    private val C = ColorPsicodelia

    private fun claridad(c: Color) = 0.3f * c.red + 0.59f * c.green + 0.11f * c.blue

    /** La plancha de lo lejano, según su claridad: el negro o el ultramar. */
    fun plancha(k: Float): Color = if (k < 0.3f) C.NEGRO else C.ULTRAMAR

    /**
     * La plancha de una cara. Las tres tintas tienen casi la misma claridad, así que las masas se separan con **el negro y el
     * crema**: lo oscuro y lo que queda en sombra honda, en negro; las molduras, en el crema del papel; y entre medias, cada
     * casa con su tinta (lo cálido, bermellón; lo frío y lo que mira al cielo, ultramar; lo gris, magenta).
     */
    fun cara(v: VistaPsicodelia, c: Color, n: V3, en: V3, enSombra: Boolean): Color {
        var luz = if (enSombra) 0.42f else 0.62f + 0.12f * n.y
        for (f in v.focos) {
            val d = f.en - en; val dist = sqrt(CamaraPsicodelia.porPunto(d, d)).coerceAtLeast(0.2f)
            luz += 0.5f * f.fuerza * (CamaraPsicodelia.porPunto(n, d) / dist).coerceAtLeast(0f) / (1f + (dist / f.alcance) * (dist / f.alcance))
        }
        val propia = claridad(c); val k = propia * luz
        return when {
            k < (if (enSombra) 0.235f else 0.33f) -> C.NEGRO
            enSombra -> C.ULTRAMAR
            propia > 0.84f -> C.PAPEL
            n.y > 0.7f || c.blue >= c.red -> C.ULTRAMAR
            c.red - c.blue > 0.19f -> C.BERMELLON
            else -> C.MAGENTA
        }
    }

    /** Una banda que ondula desde la izquierda, de [y0] a [y1], y se afila hasta acabar en x = [fin]. */
    private fun banda(y0: Float, y1: Float, onda: Float, fase: Float, fin: Float): Path = Path().apply {
        fun y(x: Float) = onda * sin(2f * PI.toFloat() * x / 190f + fase) + 0.3f * onda * sin(2f * PI.toFloat() * x / 83f + 1.7f * fase) - 0.08f * x
        fun grueso(x: Float) = (y1 - y0) / 2f * ((fin - x) / 110f).coerceIn(0f, 1f).let { sqrt(it) }
        moveTo(-4f, (y0 + y1) / 2f + y(-4f) - grueso(-4f)); var x = -4f
        while (x < fin) { lineTo(x, (y0 + y1) / 2f + y(x) - grueso(x)); x += 4f }
        while (x > -6f) { lineTo(x, (y0 + y1) / 2f + y(x) + grueso(x)); x -= 4f }
        close()
    }

    /** El cielo de tinta: el negro del papel y las bandas que salen de la loma y se afilan antes de llegar a la casa grande, que se recorta sobre el negro. */
    fun DrawScope.cielo() {
        drawRect(C.NEGRO, Offset.Zero, Size(ANCHO, ALTO))
        drawPath(banda(6f, 13f, 6f, 0.4f, 214f), C.ULTRAMAR); drawPath(banda(22f, 32f, 7f, 0.9f, 226f), C.MAGENTA)
        drawPath(banda(41f, 50f, 7f, 1.4f, 208f), C.ULTRAMAR); drawPath(banda(58f, 70f, 6f, 1.9f, 196f), C.BERMELLON)
    }

    /** Lo que va encima de todo: por ahora, el contorno de luz de los faroles, en anillos planos. */
    fun DrawScope.bandas(v: VistaPsicodelia) {
        for (f in v.focos.take(2)) {
            val q = CamaraPsicodelia.p(f.en); val k = CamaraPsicodelia.k(f.en.z)
            for (i in 1..2) drawCircle(if (i == 1) C.PAPEL else C.BERMELLON, k * (0.35f + 0.55f * i), q, style = Stroke(k * 0.13f, cap = StrokeCap.Round))
            drawCircle(C.PAPEL, k * 0.4f, q)
        }
    }
}
