package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import io.github.ruddy2003.vestigium.ui.LetraExtra
import io.github.ruddy2003.vestigium.ui.TemaId
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaColonos as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.juegoTonos

/**
 * Las formas de una pestaña, armadas una vez por tamaño: el cuadernillo de pie (la tapa de lona, el lomo cosido, la cantonera de
 * lata, la etiqueta de gaceta y las hojas de colores que asoman por el pie) y, sin ánimo, el pliego suelto con el borde de arriba
 * rasgado y su lazada de cordel.
 */
private class FormasPestanaColonos(val w: Float, val h: Float, u: Float) {
    val b = Rect(3.5f * u, 2.5f * u, w - 4f * u, h - 4f * u)
    /** La tapa de lona (más de la mitad de la pestaña) y las hojas que asoman por el pie, en tres franjas. */
    val tapa = Rect(b.left, b.top, b.right, b.bottom - 3.6f * u)
    val sombra = Path().apply { addRect(Rect(tapa.left + 1.2f * u, tapa.top + 1.6f * u, tapa.right + 1.2f * u, b.bottom + 1.4f * u)) }
    val franjas = listOf(
        Rect(b.left + 1f * u, tapa.bottom, b.right - 0.6f * u, tapa.bottom + 1.3f * u),
        Rect(b.left + 1.6f * u, tapa.bottom + 1.2f * u, b.right - 1.4f * u, tapa.bottom + 2.5f * u),
        Rect(b.left + 0.8f * u, tapa.bottom + 2.4f * u, b.right - 0.2f * u, b.bottom),
    )
    /** La luz de la lona (de arriba a la izquierda) y el lomo de cuero cosido. */
    val luz: Brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.16f), Color.Transparent, Color.Black.copy(alpha = 0.16f)), tapa.topLeft, tapa.bottomRight)
    val lomo = Rect(tapa.left, tapa.top, tapa.left + 5f * u, tapa.bottom)
    val puntadas = listOf(0.2f, 0.5f, 0.8f).map { f -> tapa.top + tapa.height * f }
    /** La cantonera de lata de arriba a la derecha. */
    val cantonera = Path().apply { moveTo(tapa.right, tapa.top); lineTo(tapa.right - 7f * u, tapa.top); lineTo(tapa.right, tapa.top + 7f * u); close() }
    /** La etiqueta de gaceta con el día, su sombra y dónde va la letra de la semana (en la lona, arriba). */
    val etiqueta = Rect(lomo.right + 2f * u, tapa.top + 14f * u, tapa.right - 2.5f * u, tapa.top + 34f * u)
    val sombraEtiqueta = Rect(etiqueta.left + 0.7f * u, etiqueta.top + 0.9f * u, etiqueta.right + 0.7f * u, etiqueta.bottom + 0.9f * u)
    val cajaSemana = Rect(lomo.right + 1f * u, tapa.top + 3f * u, tapa.right - 7f * u, etiqueta.top - 1.5f * u)
    val cajaDia = Rect(etiqueta.left + 0.5f * u, etiqueta.top + 0.5f * u, etiqueta.right - 0.5f * u, etiqueta.bottom - 0.5f * u)
    /** Dónde se ve la luz de la lona: alrededor de la etiqueta, sin el lomo (lo demás lo tapan, y el degradado es lo más caro). */
    val zonasLuz = listOf(
        Rect(lomo.right, tapa.top, tapa.right, etiqueta.top), Rect(lomo.right, etiqueta.bottom, tapa.right, tapa.bottom),
        Rect(lomo.right, etiqueta.top, etiqueta.left, etiqueta.bottom), Rect(etiqueta.right, etiqueta.top, tapa.right, etiqueta.bottom),
    )

    /** Sin ánimo: el pliego suelto, más bajo, con el borde de arriba rasgado y la lazada de cordel por el agujero del cosido. */
    val alto = b.top + 7f * u
    val pliego = Path().apply {
        moveTo(b.left + 1f * u, b.bottom); lineTo(b.left + 1f * u, alto + 1f * u)
        val n = 8
        for (k in 1..n) {
            val x = b.left + 1f * u + (b.width - 1.6f * u) * k / n
            lineTo(x - (b.width / n) * 0.5f, alto - (0.6f + 1.4f * azar(5890, k)) * u); lineTo(x, alto + (0.2f + 0.9f * azar(5891, k)) * u)
        }
        lineTo(b.right - 0.6f * u, b.bottom); close()
    }
    val sombraPliego = Path().apply { addPath(pliego, Offset(1.1f * u, 1.5f * u)) }
    val luzPliego: Brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.18f), Color.Transparent, Color.Black.copy(alpha = 0.12f)), Offset(b.left, alto), Offset(b.right, b.bottom))
    val agujero = Offset(b.left + 4.5f * u, alto + 9f * u)
    val lazada = Path().apply {
        moveTo(agujero.x, agujero.y); cubicTo(agujero.x - 7f * u, agujero.y - 3f * u, agujero.x - 6f * u, agujero.y + 9f * u, agujero.x - 1f * u, agujero.y + 5f * u)
        moveTo(agujero.x, agujero.y); quadraticTo(agujero.x - 2f * u, agujero.y + 10f * u, agujero.x - 3.5f * u, agujero.y + 16f * u)
    }
    val cajaSemanaPliego = Rect(b.left + 8f * u, alto + 3f * u, b.right - 3f * u, alto + 12f * u)
    val cajaDiaPliego = Rect(b.left + 4f * u, alto + 13f * u, b.right - 2f * u, alto + 35f * u)
    /** Los renglones a lápiz del pliego (dos rayas cortas). */
    val renglones = listOf(b.bottom - 8f * u, b.bottom - 4.5f * u)
}

/** La escala del ánimo de Colonos, la de día y la de noche (bajo, medio, alto). */
private val TONOS_COLONOS: Pair<List<Color>, List<Color>> by lazy { juegoTonos(TemaId.COLONOS, false) to juegoTonos(TemaId.COLONOS, true) }

/** Dónde cae [t] en la escala [escala] (bajo, medio, alto): de 0 a 1 a lo largo de ella, o null si no está en ella. */
private fun enEscalaLibretaColonos(t: Color, escala: List<Color>): Float? {
    if (escala.size < 3) return null
    var mejor: Float? = null
    var error = 0.03f
    for (seg in 0 until 2) {
        val a0 = escala[seg]; val a1 = escala[seg + 1]
        val dr = a1.red - a0.red; val dg = a1.green - a0.green; val db = a1.blue - a0.blue
        val largo = dr * dr + dg * dg + db * db
        if (largo < 1e-5f) continue
        val f = (((t.red - a0.red) * dr + (t.green - a0.green) * dg + (t.blue - a0.blue) * db) / largo).coerceIn(0f, 1f)
        val ex = t.red - a0.red - dr * f; val ey = t.green - a0.green - dg * f; val ez = t.blue - a0.blue - db * f
        val er = ex * ex + ey * ey + ez * ez
        if (er < error) { error = er; mejor = (seg + f) / 2f }
    }
    return mejor
}

/**
 * Los tintes de la lona del pueblo para el ánimo: ladrillo, terracota, crudo (un paso más hondo que la gaceta de la etiqueta),
 * azul de dril y azul marino. Las dos paradas del medio evitan que los tonos entre el crudo y los extremos salgan grises.
 */
private val TINTES_COLONOS = listOf(Color(0xFF9E3A28), Color(0xFFC47A4A), Color(0xFFD0BF96), Color(0xFF7C93B6), Color(0xFF2E4466))

/**
 * El color del ánimo en la lona del cuadernillo, de día o de noche: se ubica en la escala del tema (de noche, en la de noche) y se
 * toma el mismo punto entre los tintes del pueblo. De noche es el mismo color de día: el ánimo se lee igual.
 */
internal fun lonaDelAnimoLibretaColonos(t: Color, oscuro: Boolean): Color {
    val (dia, noche) = TONOS_COLONOS
    val x = enEscalaLibretaColonos(t, if (oscuro) noche else dia) ?: return t
    val m = TINTES_COLONOS
    val p = x * (m.size - 1)
    val s = p.toInt().coerceAtMost(m.size - 2)
    return mezcla(m[s], m[s + 1], p - s)
}

/** La luminancia relativa (WCAG) de [c]. */
internal fun luminanciaLibretaColonos(c: Color): Float {
    fun ch(v: Float) = if (v <= 0.04045f) v / 12.92f else Math.pow(((v + 0.055f) / 1.055f).toDouble(), 2.4).toFloat()
    return 0.2126f * ch(c.red) + 0.7152f * ch(c.green) + 0.0722f * ch(c.blue)
}

/**
 * El índice de la libreta de Colonos. Cada día, un cuadernillo de pie, cosido como el cuaderno del pueblo: con ánimo, forrado de
 * lona del color del ánimo llevado a los tintes del pueblo (de ladrillo a azul marino: más de la mitad de la pestaña), con el
 * lomo de cuero cosido con cordel, la cantonera de lata, la letra de la semana en la lona, la etiqueta de gaceta con el día y las
 * hojas de colores asomando por el pie. Sin ánimo, el pliego suelto, sin forro: más bajo, con el borde de arriba rasgado y la
 * lazada de cordel por el agujero (lo dice la forma). El rótulo del mes es la tabla de pino de siempre ([EstanteColonos]).
 */
internal object IndiceLibretaColonos {
    private var formas: FormasPestanaColonos? = null

    private fun formas(w: Float, h: Float, u: Float): FormasPestanaColonos =
        formas?.takeIf { it.w == w && it.h == h } ?: FormasPestanaColonos(w, h, u).also { formas = it }

    /** Los textos ya medidos, con su tinta: uno por modo; se vacían si cambian la escala o el tamaño. */
    private val medidas = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())
    private val claveMedidas = FloatArray(3)

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, tinta: Color, tam: Float, oscuro: Boolean) {
        val k = claveMedidas
        if (k[0] != density || k[1] != fontScale || k[2] != size.width) { medidas.forEach { it.clear() }; k[0] = density; k[1] = fontScale; k[2] = size.width }
        val mapa = medidas[if (oscuro) 1 else 0]
        if (mapa.size > 160) mapa.clear()
        val clave = "$tam:${tinta.value}:${caja.width}:$texto"
        val capa = mapa[clave] ?: (capaEn(medidor, texto, caja, LetraExtra.fell, tinta, tam, minimo = tam * 0.55f) ?: return).also { mapa[clave] = it }
        drawText(capa, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    private val GACETA = P.GACETA
    private val PLIEGO = mezcla(P.GACETA, P.MANILA, 0.35f)
    private val SOMBRA = P.SOMBRA.copy(alpha = 0.34f)
    private val SOMBRA_NOCHE = P.SOMBRA_NOCHE.copy(alpha = 0.6f)
    private val PAPELES = listOf(P.MANILA, P.PAPEL_AZUL, P.ESTRAZA)

    /** De noche, la lona y el papel un poco hundidos en el azul marino del almacén, sin dejar de leerse. */
    private fun hondo(c: Color, oscuro: Boolean, f: Float) = if (oscuro) mezcla(c, P.AIRE, f) else c

    /** La tinta de la letra de la semana sobre la lona: la clara o la oscura, la que más se lea sobre ese color. */
    private fun tintaSobre(c: Color, clara: Color): Color {
        val l = luminanciaLibretaColonos(c)
        val conClara = (luminanciaLibretaColonos(clara) + 0.05f) / (l + 0.05f)
        val conOscura = (l + 0.05f) / (luminanciaLibretaColonos(P.TINTA) + 0.05f)
        return if (conClara >= conOscura) clara else P.TINTA
    }

    fun DrawScope.pestana(e: EstadoPestana, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val f = formas(w, h, u)
        val sombra = if (oscuro) SOMBRA_NOCHE else SOMBRA
        val giro = -2f + 4f * azar(e.semilla, 3)
        rotate(giro, Offset(w / 2f, h / 2f)) {
            if (e.tono != null) {
                val lona = hondo(lonaDelAnimoLibretaColonos(e.tono, oscuro), oscuro, 0.08f)
                val gaceta = hondo(GACETA, oscuro, 0.16f)
                drawPath(f.sombra, sombra)
                for ((k, r) in f.franjas.withIndex()) drawRect(hondo(PAPELES[((k + e.semilla) and 0x7fffffff) % 3], oscuro, 0.18f), r.topLeft, r.size)
                drawRect(lona, f.tapa.topLeft, f.tapa.size)
                for (r in f.zonasLuz) drawRect(f.luz, r.topLeft, r.size)
                // El lomo de cuero cosido.
                drawRect(hondo(P.CUERO, oscuro, 0.12f), f.lomo.topLeft, f.lomo.size)
                val cord = hondo(P.CUERDA, oscuro, 0.15f)
                for (y in f.puntadas) drawLine(cord, Offset(f.lomo.left + 0.5f * u, y), Offset(f.lomo.right + 1f * u, y + 0.4f * u), 1f * u, cap = StrokeCap.Round)
                drawPath(f.cantonera, hondo(P.LATA, oscuro, 0.15f))
                drawLine(Color.White.copy(alpha = if (oscuro) 0.14f else 0.35f), Offset(f.lomo.right, f.tapa.top + 0.4f * u), Offset(f.tapa.right - 7f * u, f.tapa.top + 0.4f * u), 0.6f * u)
                texto(medidor, e.semana, f.cajaSemana, tintaSobre(lona, gaceta), 10f, oscuro)
                // La etiqueta de gaceta con el día.
                drawRect(sombra, f.sombraEtiqueta.topLeft, f.sombraEtiqueta.size)
                drawRect(gaceta, f.etiqueta.topLeft, f.etiqueta.size)
                drawRect(P.TINTA.copy(alpha = 0.45f), f.etiqueta.topLeft, f.etiqueta.size, style = Stroke(0.6f * u))
                texto(medidor, e.dia, f.cajaDia, P.TINTA, 16f, oscuro)
            } else {
                val papel = hondo(PLIEGO, oscuro, 0.16f)
                drawPath(f.sombraPliego, sombra)
                drawPath(f.pliego, papel)
                drawPath(f.pliego, f.luzPliego)
                for (y in f.renglones) drawLine(P.TINTA.copy(alpha = 0.22f), Offset(f.b.left + 6f * u, y), Offset(f.b.right - 4f * u - (y - f.renglones[0]) * 1.5f, y), 0.5f * u)
                drawCircle(hondo(P.TINTA, oscuro, 0f).copy(alpha = 0.55f), 0.9f * u, f.agujero)
                drawPath(f.lazada, hondo(P.CUERDA, oscuro, 0.15f), style = Stroke(1f * u, cap = StrokeCap.Round))
                texto(medidor, e.semana, f.cajaSemanaPliego, P.TINTA.copy(alpha = 0.78f), 9f, oscuro)
                texto(medidor, e.dia, f.cajaDiaPliego, P.TINTA, 17f, oscuro)
            }
        }
    }
}
