package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaPirata as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.contornoIrregular
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import kotlin.math.ceil

/**
 * Lo fijo de una pestaña de Pirata, armado una vez por tamaño y modo: el retal de lona de vela (su forma, el dobladillo cosido
 * de arriba, la trama, el parche de pergamino con sus puntadas, el ollao de latón y la gaza de cabo que sale de él) y el retal
 * crudo sin pintar (más bajo, sin dobladillo ni ollao, con el borde de abajo deshilachado). Todo lo que no depende del color
 * del ánimo queda horneado en dos imágenes: [encima] (lo que va sobre la lona pintada, con su sombra) y [crudo] (el retal
 * crudo entero). Cada pestaña pinta solo la lona de su color, pega la imagen y escribe la letra y el día.
 */
private class FormasPestanaPirata(val w: Float, val h: Float, val oscuro: Boolean, den: Density) {
    private val u = den.density
    /** El retal pintado: 34 por 47 dp; el color del ánimo llena más de un tercio de la pestaña. */
    val caja = Rect(5f * u, 6f * u, 39f * u, 53f * u)
    val retal: Path = contornoIrregular(caja, 7301, 26, 0.008f)
    val parche = Rect(10f * u, 17f * u, 34f * u, 42f * u)
    /** El retal crudo. */
    val crudoCaja = Rect(7f * u, 15f * u, 37f * u, 50f * u)
    val encima: ImageBitmap
    val crudo: ImageBitmap

    init {
        val sombra = if (oscuro) SOMBRA_NOCHE else SOMBRA_DIA
        encima = hornear(den) { encimaDelRetal(sombra) }
        crudo = hornear(den) { retalCrudo(sombra) }
    }

    private fun hornear(den: Density, pintar: DrawScope.() -> Unit): ImageBitmap {
        val img = ImageBitmap(ceil(w).toInt().coerceAtLeast(1), ceil(h).toInt().coerceAtLeast(1))
        CanvasDrawScope().draw(den, androidx.compose.ui.unit.LayoutDirection.Ltr, Canvas(img), Size(img.width.toFloat(), img.height.toFloat()), pintar)
        return img
    }

    /**
     * Lo que va sobre la lona pintada: la sombra del retal (solo por fuera), la luz (de día, de la luz a la sombra; de noche,
     * fría del lado de la luna y tibia del del farol), la trama, el dobladillo con sus puntadas, el borde, el parche, la gaza y
     * el ollao. Oscurecer con alquitrán a un alfa dado es lo mismo que mezclar el color de la lona con él en esa medida.
     */
    private fun DrawScope.encimaDelRetal(sombra: Color) {
        clipPath(retal, ClipOp.Difference) { translate(1.2f * u, 1.6f * u) { drawPath(retal, sombra) } }
        val luz = if (oscuro) Brush.horizontalGradient(0f to P.LUNA.copy(alpha = 0.14f), 0.5f to P.LUNA.copy(alpha = 0f),
            0.5f to P.LLAMA.copy(alpha = 0f), 1f to P.LLAMA.copy(alpha = 0.1f), startX = caja.left, endX = caja.right)
        else Brush.linearGradient(0f to P.SOL.copy(alpha = 0.24f), 0.5f to P.SOL.copy(alpha = 0f), 0.5f to P.SOMBRA.copy(alpha = 0f),
            1f to P.SOMBRA.copy(alpha = 0.18f), start = caja.topLeft, end = caja.bottomRight)
        val alquitran = P.ALQUITRAN
        clipPath(retal) {
            drawRect(luz, caja.topLeft, caja.size)
            val trama = Path()
            var y = caja.top + 5.6f * u
            while (y < caja.bottom) { trama.moveTo(caja.left, y); trama.lineTo(caja.right, y); y += 1.7f * u }
            var x = caja.left + 0.9f * u
            while (x < caja.right) { trama.moveTo(x, caja.top + 4.6f * u); trama.lineTo(x, caja.bottom); x += 1.7f * u }
            drawPath(trama, alquitran.copy(alpha = 0.08f), style = Stroke(0.4f * u))
            drawRect(alquitran.copy(alpha = 0.22f), caja.topLeft, Size(caja.width, 4.6f * u))
        }
        val puntadas = Path()
        var x = caja.left + 2f * u
        while (x < caja.right - 1.5f * u) { puntadas.moveTo(x, caja.top + 3.6f * u); puntadas.lineTo(x + 1.6f * u, caja.top + 3.6f * u); x += 3f * u }
        drawPath(puntadas, mezcla(P.CABO, P.LONA, 0.4f).copy(alpha = 0.85f), style = Stroke(0.6f * u, cap = StrokeCap.Round))
        drawPath(retal, alquitran.copy(alpha = 0.3f), style = Stroke(0.6f * u))
        // El parche de pergamino cosido, donde van la letra de la semana y el día.
        val parcheForma = contornoIrregular(parche, 7302, 20, 0.012f)
        translate(0.6f * u, 0.8f * u) { drawPath(parcheForma, sombra.copy(alpha = 0.3f)) }
        drawPath(parcheForma, if (oscuro) Brush.horizontalGradient(listOf(mezcla(P.PERGAMINO, P.LUNA, 0.12f), mezcla(P.PERGAMINO, P.AMBAR, 0.1f)), parche.left, parche.right)
            else Brush.linearGradient(listOf(mezcla(P.PERGAMINO, P.SOL, 0.4f), P.PERGAMINO, mezcla(P.PERGAMINO, P.HOJA_OSC, 0.2f)), parche.topLeft, parche.bottomRight))
        val r = parche.deflate(1.4f * u)
        val cosido = Path()
        x = r.left + 1.5f * u
        while (x < r.right - 1f * u) {
            cosido.moveTo(x, r.top - 0.8f * u); cosido.lineTo(x, r.top + 0.8f * u)
            cosido.moveTo(x, r.bottom - 0.8f * u); cosido.lineTo(x, r.bottom + 0.8f * u)
            x += 4.4f * u
        }
        var y = r.top + 2.5f * u
        while (y < r.bottom - 1f * u) {
            cosido.moveTo(r.left - 0.8f * u, y); cosido.lineTo(r.left + 0.8f * u, y)
            cosido.moveTo(r.right - 0.8f * u, y); cosido.lineTo(r.right + 0.8f * u, y)
            y += 4.4f * u
        }
        drawPath(cosido, mezcla(P.CABO_OSC, P.TINTA, 0.3f).copy(alpha = 0.7f), style = Stroke(0.55f * u, cap = StrokeCap.Round))
        // La gaza: un ojo de cabo que sube del ollao (de ahí cuelga el retal), y el ollao de latón.
        val o = Offset(22f * u, 8.4f * u)
        val gaza = Path()
        gaza.moveTo(o.x - 1.2f * u, o.y - 0.8f * u)
        gaza.cubicTo(o.x - 5f * u, o.y - 5f * u, o.x - 3f * u, 0.6f * u, o.x, 0.6f * u)
        gaza.cubicTo(o.x + 3f * u, 0.6f * u, o.x + 5f * u, o.y - 5f * u, o.x + 1.2f * u, o.y - 0.8f * u)
        drawPath(gaza, sombra, style = Stroke(2.4f * u))
        drawPath(gaza, if (oscuro) CABO_NOCHE else P.CABO, style = Stroke(1.7f * u))
        drawPath(gaza, Color.White.copy(alpha = if (oscuro) 0.12f else 0.3f), style = Stroke(0.5f * u))
        drawCircle(if (oscuro) LATON_NOCHE else LATON, 2.4f * u, o, style = Stroke(1.5f * u))
        drawCircle(alquitran.copy(alpha = 0.65f), 1.5f * u, o)
        drawCircle(Color.White.copy(alpha = if (oscuro) 0.3f else 0.55f), 0.6f * u, o - Offset(1.4f * u, 1.2f * u))
    }

    /** El retal de lona cruda, sin ánimo: cortado derecho arriba y a los lados, deshilachado abajo, con su trama. */
    private fun DrawScope.retalCrudo(sombra: Color) {
        val q = crudoCaja
        val forma = Path()
        forma.moveTo(q.left, q.top); forma.lineTo(q.right, q.top); forma.lineTo(q.right - 0.4f * u, q.bottom)
        val n = 12
        for (k in 1 until n) forma.lineTo(q.right - q.width * k / n, q.bottom - (if (k % 2 == 0) 0.3f else 1.6f) * u - 0.8f * u * azar(7303, k))
        forma.lineTo(q.left + 0.4f * u, q.bottom); forma.close()
        val hilachas = Path()
        for (k in 0 until 14) {
            val xx = q.left + 1f * u + (q.width - 2f * u) * (k + azar(7304, k)) / 14f
            hilachas.moveTo(xx, q.bottom - 1.2f * u); hilachas.lineTo(xx + (azar(7305, k) - 0.5f) * 1.6f * u, q.bottom + (1.2f + 2.6f * azar(7306, k)) * u)
        }
        val trama = Path()
        var yy = q.top + 1.2f * u
        while (yy < q.bottom - 1.5f * u) { trama.moveTo(q.left, yy); trama.lineTo(q.right, yy); yy += 1.7f * u }
        var xx = q.left + 0.9f * u
        while (xx < q.right) { trama.moveTo(xx, q.top); trama.lineTo(xx, q.bottom - 1.5f * u); xx += 1.7f * u }
        translate(1.2f * u, 1.6f * u) { drawPath(forma, sombra) }
        drawPath(forma, if (oscuro) Brush.horizontalGradient(listOf(mezcla(mezcla(P.LONA, P.LUNA, 0.18f), P.NOCHE, 0.12f), mezcla(mezcla(P.LONA, P.AMBAR, 0.14f), P.NOCHE, 0.08f)), q.left, q.right)
            else Brush.linearGradient(listOf(mezcla(P.LONA, P.SOL, 0.4f), P.LONA, mezcla(P.LONA, P.LONA_OSC, 0.45f)), q.topLeft, q.bottomRight))
        drawPath(trama, P.LONA_OSC.copy(alpha = 0.35f), style = Stroke(0.4f * u))
        drawPath(hilachas, P.LONA_OSC, style = Stroke(0.5f * u, cap = StrokeCap.Round))
        drawPath(forma, (if (oscuro) P.NOCHE else P.LONA_OSC).copy(alpha = 0.6f), style = Stroke(0.5f * u))
    }

    companion object {
        val SOMBRA_DIA = P.SOMBRA.copy(alpha = 0.36f)
        val SOMBRA_NOCHE = Color(0xFF05060C).copy(alpha = 0.6f)
        val LATON = Color(0xFFC9A24A)
        val LATON_NOCHE = Color(0xFF9A7A3A)
        val CABO_NOCHE = mezcla(P.CABO, P.NOCHE, 0.3f)
    }
}

/**
 * El índice de la libreta de Pirata: cada día con ánimo, un retal de la lona de vela de la bitácora pintado del color del ánimo
 * (los materiales de la biblioteca: lona y cuero teñidos del azul verde del mar hondo, vitela cruda, cordobán dorado), con su
 * dobladillo cosido arriba, colgado de una gaza de cabo por su ollao de latón, y un parche de pergamino cosido con la letra de la
 * semana y el día. Sin ánimo, un retal de lona cruda sin pintar, más bajo, sin dobladillo ni ollao y deshilachado abajo, con la
 * letra y el día escritos directo. Por pestaña: la lona de su color, una imagen guardada y los dos textos ya medidos.
 */
internal object IndiceLibretaPirata {
    private val formas = arrayOfNulls<FormasPestanaPirata>(2)

    private fun DrawScope.formas(oscuro: Boolean): FormasPestanaPirata {
        val i = if (oscuro) 1 else 0
        val w = size.width; val h = size.height
        return formas[i]?.takeIf { it.w == w && it.h == h } ?: FormasPestanaPirata(w, h, oscuro, Density(density, fontScale)).also { formas[i] = it }
    }

    /** Los textos ya medidos, uno por modo; se vacían si cambian la escala o el tamaño de la pestaña. */
    private val medidas = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())
    private val claveMedidas = FloatArray(3)

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, tinta: Color, tam: Float, oscuro: Boolean) {
        val k = claveMedidas
        if (k[0] != density || k[1] != fontScale || k[2] != size.width) { medidas.forEach { it.clear() }; k[0] = density; k[1] = fontScale; k[2] = size.width }
        val mapa = medidas[if (oscuro) 1 else 0]
        val clave = "$tam:$texto"
        val capa = mapa[clave] ?: (capaEn(medidor, texto, caja, P.LETRA, tinta, tam, peso = FontWeight.Bold, minimo = tam * 0.6f) ?: return).also { mapa[clave] = it }
        drawText(capa, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    private val ROJA = Color(0xFF8A2E1E)

    fun DrawScope.pestana(e: EstadoPestana, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        if (size.width < 2f || size.height < 2f) return
        val f = formas(oscuro)
        val t = materialPirata(e.tono, oscuro)
        if (t != null) {
            // La lona pintada es mate y algo más honda que el cuero de los volúmenes; de noche se apaga poco.
            drawPath(f.retal, if (oscuro) mezcla(t, P.NOCHE, 0.14f) else mezcla(t, P.LONA_OSC, 0.08f))
            drawImage(f.encima, Offset.Zero)
            val c = f.parche
            texto(medidor, e.semana, Rect(c.left, c.top + 1f * u, c.right, c.top + 8.6f * u), ROJA, 8.5f, oscuro)
            texto(medidor, e.dia, Rect(c.left + 1f * u, c.top + 8f * u, c.right - 1f * u, c.bottom - 1f * u), P.TINTA, 15f, oscuro)
        } else {
            drawImage(f.crudo, Offset.Zero)
            val q = f.crudoCaja
            texto(medidor, e.semana, Rect(q.left, q.top + 3.5f * u, q.right, q.top + 11f * u), ROJA, 8.5f, oscuro)
            texto(medidor, e.dia, Rect(q.left, q.top + 10.5f * u, q.right, q.bottom - 4f * u), P.TINTA, 16f, oscuro)
        }
    }
}
