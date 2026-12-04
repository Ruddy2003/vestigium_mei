package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import io.github.ruddy2003.vestigium.ui.Letra
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaRomano as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla

/**
 * Las formas de una pestaña de Roma antigua, armadas una vez por tamaño: el sillybos (la etiqueta de pergamino de un rollo) con su
 * parte teñida arriba, su sombra, su luz y su contorno; el hilo y la perilla de la que cuelga; y, sin ánimo, el recorte de papiro
 * con el pie rasgado.
 */
private class FormasPestanaRomano(val w: Float, val h: Float, u: Float) {
    /** La perilla del rollo (arriba, al medio) y el hilo que baja a la etiqueta en dos hebras. */
    val perilla = Offset(w / 2f, 3.4f * u)
    val radioPerilla = 3f * u
    val b = Rect(5f * u, 11f * u, w - 5f * u, h - 3f * u)
    val hebras = listOf(Offset(w / 2f - 0.6f * u, 6f * u) to Offset(b.left + 7f * u, b.top + 1.6f * u), Offset(w / 2f + 0.6f * u, 6f * u) to Offset(b.right - 7f * u, b.top + 1.6f * u))
    /** Hasta dónde llega el tinte: los dos tercios de arriba de la etiqueta (más de un tercio de la pestaña). */
    val corte = b.top + b.height * 0.64f
    /** La etiqueta: un rectángulo de pergamino con las esquinas de abajo cortadas al sesgo. */
    private val sesgo = 2.6f * u
    val etiqueta = Path().apply {
        moveTo(b.left, b.top); lineTo(b.right, b.top); lineTo(b.right + 0.3f * u, b.bottom - sesgo); lineTo(b.right - sesgo, b.bottom)
        lineTo(b.left + sesgo, b.bottom); lineTo(b.left - 0.2f * u, b.bottom - sesgo); close()
    }
    val tenido = Path().apply {
        moveTo(b.left, b.top); lineTo(b.right, b.top); lineTo(b.right + 0.1f * u, corte + 0.5f * u)
        // El borde del tinte, un poco irregular (el pergamino lo bebió desparejo).
        val n = 6
        for (k in n downTo 0) lineTo(b.left + b.width * k / n, corte + (azar(5300, k) - 0.5f) * 1.2f * u)
        close()
    }
    val sombra = Path().apply { addPath(etiqueta, Offset(1.3f * u, 1.8f * u)) }
    val luz: Brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.22f), Color.Transparent, Color.Black.copy(alpha = 0.16f)), Offset(b.left, b.top), Offset(b.right, b.bottom))
    val cajaDia = Rect(b.left + 1f * u, b.top + 1.5f * u, b.right - 1f * u, corte - 1f * u)
    val cajaSemana = Rect(b.left + 2f * u, corte + 1f * u, b.right - 2f * u, b.bottom - 1f * u)

    /** Sin ánimo: el recorte de papiro, sin hilo ni perilla, con el pie rasgado en dientes. */
    val recorte = Path().apply {
        val top = b.top - 2f * u
        moveTo(b.left + 0.5f * u, top); lineTo(b.right - 0.4f * u, top + 0.6f * u); lineTo(b.right, b.bottom - 5f * u)
        val n = 8
        for (k in n downTo 0) {
            val x = b.left + b.width * k / n
            lineTo(x, b.bottom - 5f * u + (if (k % 2 == 0) 0.6f else 3f) * u * (0.6f + 0.8f * azar(5310, k)))
        }
        close()
    }
    val sombraRecorte = Path().apply { addPath(recorte, Offset(1.3f * u, 1.8f * u)) }
    val fibras = listOf(0.2f, 0.47f, 0.71f).map { f -> b.top + (b.height - 4f * u) * f }
    val cajaDiaRecorte = Rect(b.left + 1f * u, b.top, b.right - 1f * u, b.top + b.height * 0.6f)
    val cajaSemanaRecorte = Rect(b.left + 2f * u, b.top + b.height * 0.58f, b.right - 2f * u, b.bottom - 4.5f * u)
}

/**
 * Los tintes con que el ánimo se dice en el pergamino, los mismos de la biblioteca y en su orden (de lo peor a lo mejor): granate,
 * rojo teja, ocre, verde y verde azulado.
 */
private val TINTES_LIBRETA_ROMANO = listOf(Color(0xFF85252A), Color(0xFFA5452B), Color(0xFFB8872F), Color(0xFF4E7A41), Color(0xFF2C5E5E))

/**
 * El índice de la libreta de Roma antigua. Cada día, un sillybos colgado de su hilo, con la perilla del rollo arriba: los dos
 * tercios de arriba teñidos del color del ánimo (los tintes de la biblioteca), con el día en la tinta clara o en la oscura, la
 * que más se lea; abajo, el pergamino crudo con la letra de la semana. Sin ánimo: un recorte de papiro sin teñir, sin hilo ni
 * perilla, con el pie rasgado (lo dice la forma). El rótulo del mes es la tabula ansata del estante ([EstanteRomano]).
 */
internal object IndiceLibretaRomano {
    private var formas: FormasPestanaRomano? = null

    private fun formas(w: Float, h: Float, u: Float): FormasPestanaRomano =
        formas?.takeIf { it.w == w && it.h == h } ?: FormasPestanaRomano(w, h, u).also { formas = it }

    /** Los textos ya medidos, con su tinta: uno por modo; se vacían si cambian la escala o el tamaño. */
    private val medidas = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())
    private val claveMedidas = FloatArray(3)

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, tinta: Color, tam: Float, oscuro: Boolean) {
        val k = claveMedidas
        if (k[0] != density || k[1] != fontScale || k[2] != size.width) { medidas.forEach { it.clear() }; k[0] = density; k[1] = fontScale; k[2] = size.width }
        val mapa = medidas[if (oscuro) 1 else 0]
        if (mapa.size > 160) mapa.clear()
        val clave = "$tam:${tinta.value}:${caja.width}:$texto"
        val capa = mapa[clave] ?: (capaEn(medidor, texto, caja, Letra.inscripcion, tinta, tam, peso = FontWeight.Bold, minimo = tam * 0.6f) ?: return)
            .also { mapa[clave] = it }
        drawText(capa, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    /** El tinte y su tinta de cada color del ánimo, por modo (se calculan una vez). */
    private val tintes = arrayOf(HashMap<ULong, Pair<Color, Color>>(), HashMap<ULong, Pair<Color, Color>>())

    private val PERGAMINO = Color(0xFFEDE2C6)
    private val PAPIRO = Color(0xFFE6D3A0)
    private val CLARA = Color(0xFFF6EEDC)
    private val TINTA = Color(0xFF1E140C)
    private val SOMBRA = P.SOMBRA.copy(alpha = 0.36f)
    private val SOMBRA_NOCHE = Color(0xFF07040A).copy(alpha = 0.62f)

    /**
     * El tinte del pergamino para [t] y la tinta del día encima: se busca el punto de [t] en la escala del tema y se toma el mismo
     * punto entre los tintes; de los dos tintas (la clara y la oscura) va la que más se lea, y si ninguna llega a 4.5 a 1 el tinte
     * se ahonda un poco (un verde algo más hondo, el mismo ánimo) hasta que la clara llega.
     */
    private fun tinte(t: Color, oscuro: Boolean): Pair<Color, Color> {
        val mapa = tintes[if (oscuro) 1 else 0]
        mapa[t.value]?.let { return it }
        val x = puntoEnEscalaRomano(t, oscuro)
        var c = if (x == null) t else {
            val f = x.coerceIn(0f, 1f) * (TINTES_LIBRETA_ROMANO.size - 1)
            val i = f.toInt().coerceAtMost(TINTES_LIBRETA_ROMANO.size - 2)
            mezcla(TINTES_LIBRETA_ROMANO[i], TINTES_LIBRETA_ROMANO[i + 1], f - i)
        }
        if (oscuro) c = mezcla(c, P.NOCHE, 0.1f)
        var k = 0
        while (maxOf(contrasteRomano(c, CLARA), contrasteRomano(c, TINTA)) < 4.5f && k < 8) { k++; c = mezcla(c, Color(0xFF120A08), 0.06f) }
        val tinta = if (contrasteRomano(c, CLARA) >= contrasteRomano(c, TINTA)) CLARA else TINTA
        return (c to tinta).also { if (mapa.size > 64) mapa.clear(); mapa[t.value] = it }
    }

    fun DrawScope.pestana(e: EstadoPestana, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val f = formas(w, h, u)
        val sombra = if (oscuro) SOMBRA_NOCHE else SOMBRA
        val giro = -2.4f + 4.8f * azar(e.semilla, 5)
        if (e.tono != null) {
            val (tinte, tintaDia) = tinte(e.tono, oscuro)
            val perg = if (oscuro) mezcla(PERGAMINO, P.NOCHE, 0.16f) else PERGAMINO
            // El hilo y la perilla quedan fijos; la etiqueta se mece un poco.
            drawLine(if (oscuro) Color(0xFF8A7A62) else Color(0xFFB8A27A), f.hebras[0].first, f.hebras[0].second, 0.6f * u)
            drawLine(if (oscuro) Color(0xFF8A7A62) else Color(0xFFB8A27A), f.hebras[1].first, f.hebras[1].second, 0.6f * u)
            val perilla = if (e.semilla and 1 == 0) (if (oscuro) Color(0xFFB8AE98) else P.HUESO) else P.EBANO
            drawCircle(perilla, f.radioPerilla, f.perilla)
            drawCircle(Color.White.copy(alpha = if (oscuro) 0.25f else 0.5f), f.radioPerilla * 0.35f, f.perilla + Offset(-1f * u, -1f * u))
            rotate(giro, Offset(w / 2f, f.b.top)) {
                drawPath(f.sombra, sombra)
                drawPath(f.etiqueta, perg)
                drawPath(f.tenido, tinte)
                drawPath(f.etiqueta, f.luz)
                drawLine(mezcla(tinte, TINTA, 0.35f).copy(alpha = 0.7f), Offset(f.b.left, f.corte), Offset(f.b.right, f.corte), 0.6f * u)
                drawPath(f.etiqueta, mezcla(perg, TINTA, 0.4f).copy(alpha = 0.6f), style = Stroke(0.6f * u))
                texto(medidor, e.dia, f.cajaDia, tintaDia, 17f, oscuro)
                texto(medidor, e.semana.uppercase(), f.cajaSemana, TINTA, 10f, oscuro)
            }
        } else {
            val papiro = if (oscuro) mezcla(PAPIRO, P.NOCHE, 0.18f) else PAPIRO
            rotate(giro * 1.6f, Offset(w / 2f, h / 2f)) {
                drawPath(f.sombraRecorte, sombra)
                drawPath(f.recorte, papiro)
                f.fibras.forEach { y -> drawLine(Color(0xFF9C8450).copy(alpha = 0.3f), Offset(f.b.left + 1f * u, y), Offset(f.b.right - 1f * u, y + 0.4f * u), 0.5f * u) }
                drawPath(f.recorte, f.luz)
                texto(medidor, e.dia, f.cajaDiaRecorte, TINTA, 16f, oscuro)
                texto(medidor, e.semana.uppercase(), f.cajaSemanaRecorte, TINTA.copy(alpha = 0.8f), 9.5f, oscuro)
            }
        }
    }
}
