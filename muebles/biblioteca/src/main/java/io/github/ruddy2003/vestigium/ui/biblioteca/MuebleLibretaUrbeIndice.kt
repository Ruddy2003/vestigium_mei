package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import io.github.ruddy2003.vestigium.ui.Letra
import io.github.ruddy2003.vestigium.ui.TemaId
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaUrbe as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.juegoTonos

/**
 * Las formas de una pestaña, armadas una vez por tamaño: el boleto entero (la franja de arriba con su esquina cortada y el papel de
 * abajo), su sombra, su luz, el punteado del timbre y, sin ánimo, el resguardo arrancado con el borde de arriba en dientes.
 */
private class FormasPestanaUrbe(val w: Float, val h: Float, u: Float) {
    val b = Rect(3f * u, 3f * u, w - 3.5f * u, h - 3.5f * u)
    /** Dónde acaba la franja del ánimo (algo menos de la mitad del boleto: más de un tercio de la pestaña). */
    val corte = b.top + b.height * 0.48f
    private val esquina = 4.2f * u
    val franja = Path().apply {
        moveTo(b.left, b.top); lineTo(b.right - esquina, b.top); lineTo(b.right, b.top + esquina); lineTo(b.right, corte); lineTo(b.left, corte); close()
    }
    val todo = Path().apply {
        moveTo(b.left, b.top); lineTo(b.right - esquina, b.top); lineTo(b.right, b.top + esquina); lineTo(b.right, b.bottom); lineTo(b.left, b.bottom); close()
    }
    val sombra = Path().apply { addPath(todo, Offset(1.1f * u, 1.5f * u)) }
    val papel = Rect(b.left, corte, b.right, b.bottom)
    val luz: Brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.2f), Color.Transparent, Color.Black.copy(alpha = 0.14f)),
        Offset(b.left, b.top), Offset(b.right, b.bottom))
    val cajaSemana = Rect(b.left + 2f * u, b.top + 2f * u, b.right - 3f * u, corte - 1.5f * u)
    val cajaDia = Rect(b.left + 1f * u, corte + 0.8f * u, b.right - 1f * u, b.bottom - 7.6f * u)
    /** El timbre de la validadora (una hilera de puntos violeta, sin cifras) y la banda oscura del pie. */
    val timbre = Offset(b.left + 5f * u, b.bottom - 6.2f * u) to Offset(b.right - 5f * u, b.bottom - 6.2f * u)
    val puntos: PathEffect = PathEffect.dashPathEffect(floatArrayOf(0.9f * u, 1.1f * u))
    val pie = Rect(b.left, b.bottom - 3.6f * u, b.right, b.bottom - 1.6f * u)

    /** Sin ánimo: el resguardo, más bajo, con el borde de arriba rasgado en dientes donde estaba la perforación. */
    val alto = b.top + 11f * u
    val resguardo = Path().apply {
        moveTo(b.left, b.bottom); lineTo(b.left, alto)
        val n = 9
        for (k in 1..n) {
            val x = b.left + b.width * k / n
            lineTo(x - b.width / n / 2f, alto - (1.2f + 0.8f * azar(4290, k)) * u); lineTo(x, alto + 0.4f * azar(4291, k) * u)
        }
        lineTo(b.right, b.bottom); close()
    }
    val sombraResguardo = Path().apply { addPath(resguardo, Offset(1.1f * u, 1.5f * u)) }
    val luzResguardo: Brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.18f), Color.Transparent, Color.Black.copy(alpha = 0.12f)),
        Offset(b.left, alto), Offset(b.right, b.bottom))
    val cajaSemanaResguardo = Rect(b.left + 2f * u, alto + 1.4f * u, b.right - 2f * u, corte - 0.5f * u)
}

/** La escala del ánimo de Urbe, la de día y la de noche (bajo, medio, alto). */
private val TONOS_URBE: Pair<List<Color>, List<Color>> by lazy { juegoTonos(TemaId.URBE, false) to juegoTonos(TemaId.URBE, true) }

/** Dónde cae [t] en la escala [escala] (bajo, medio, alto): de 0 a 1 a lo largo de ella, o null si no está en ella. */
private fun enEscalaLibretaUrbe(t: Color, escala: List<Color>): Float? {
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
 * El color del ánimo como se ve en la cartulina del boleto, de día o de noche: se ubica en la escala del tema (de noche, en la de
 * noche) y se toma el mismo punto entre el rojo pompeyano, el travertino tostado (el de en medio, un paso más hondo que el papel del
 * boleto para que la franja se vea) y el verde de las persianas. De noche es el mismo color de día: el ánimo se lee igual.
 */
internal fun materialDelAnimoLibretaUrbe(t: Color, oscuro: Boolean): Color {
    val (dia, noche) = TONOS_URBE
    val x = enEscalaLibretaUrbe(t, if (oscuro) noche else dia) ?: return t
    val m = MATERIALES_ANIMO_URBE
    return if (x < 0.5f) mezcla(m[0], m[1], x * 2) else mezcla(m[1], m[2], (x - 0.5f) * 2)
}

private val MATERIALES_ANIMO_URBE = listOf(Color(0xFFA8432A), Color(0xFFD3BE92), Color(0xFF3D5E45))

/** La luminancia relativa (WCAG) de [c]. */
internal fun luminanciaLibretaUrbe(c: Color): Float {
    fun ch(v: Float) = if (v <= 0.04045f) v / 12.92f else Math.pow(((v + 0.055f) / 1.055f).toDouble(), 2.4).toFloat()
    return 0.2126f * ch(c.red) + 0.7152f * ch(c.green) + 0.0722f * ch(c.blue)
}

/**
 * El índice de la libreta de Urbe. Cada día, un boleto de pie, de la cartulina de los del cuaderno: la franja de arriba, con su
 * esquina cortada, en el color del ánimo (más de un tercio de la pestaña), con la letra de la semana; abajo, el papel con el día, el
 * timbre violeta de la validadora (puntos, sin cifras) y la banda oscura del pie. Sin ánimo no hay franja: el resguardo arrancado,
 * más bajo y con el borde de arriba rasgado en dientes (lo dice la forma). El rótulo del mes: la placa de travertino de una calle de
 * Roma atornillada en el mismo estuco ocre de la libreta.
 */
internal object IndiceLibretaUrbe {
    private var formas: FormasPestanaUrbe? = null

    private fun formas(w: Float, h: Float, u: Float): FormasPestanaUrbe =
        formas?.takeIf { it.w == w && it.h == h } ?: FormasPestanaUrbe(w, h, u).also { formas = it }

    /** Los textos ya medidos, con su tinta: uno por modo; se vacían si cambian la escala o el tamaño. */
    private val medidas = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())
    private val claveMedidas = FloatArray(3)

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, tinta: Color, tam: Float, oscuro: Boolean, espaciado: Float = 0f) {
        val k = claveMedidas
        if (k[0] != density || k[1] != fontScale || k[2] != size.width) { medidas.forEach { it.clear() }; k[0] = density; k[1] = fontScale; k[2] = size.width }
        val mapa = medidas[if (oscuro) 1 else 0]
        if (mapa.size > 160) mapa.clear()
        val clave = "$tam:${tinta.value}:${caja.width}:$texto"
        val capa = mapa[clave] ?: (capaEn(medidor, texto, caja, Letra.placa, tinta, tam, peso = FontWeight.Bold, espaciado = espaciado, minimo = tam * 0.55f) ?: return)
            .also { mapa[clave] = it }
        drawText(capa, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    private val PAPEL = Color(0xFFF4F1EA)
    private val TINTA = Color(0xFF1C1714)
    private val SOMBRA = Color(0xFF5C4058).copy(alpha = 0.34f)
    private val SOMBRA_NOCHE = Color(0xFF07040A).copy(alpha = 0.6f)

    /** De noche, el papel y la cartulina un poco hundidos en el vino violeta de la calle, sin dejar de leerse. */
    private fun hondo(c: Color, oscuro: Boolean, f: Float) = if (oscuro) mezcla(c, P.HONDO, f) else c

    /**
     * La tinta de la letra de la semana sobre la franja: la clara (el papel, de noche también sin hundir: hundida como el papel,
     * sobre el rojo y el verde de los extremos del ánimo quedaba cerca de 3 a 1) o la oscura, la que más se lea sobre ese color.
     * De noche se mide sobre la franja con el velo de luz de la pestaña ([FormasPestanaUrbe.luz]), que bajo la letra la aclara.
     */
    private fun tintaSobre(franja: Color, clara: Color, oscuro: Boolean): Color {
        val c = if (oscuro) Color.White.copy(alpha = 0.08f).compositeOver(franja) else franja
        val l = luminanciaLibretaUrbe(c)
        val conClara = (luminanciaLibretaUrbe(clara) + 0.05f) / (l + 0.05f)
        val conOscura = (l + 0.05f) / (luminanciaLibretaUrbe(TINTA) + 0.05f)
        return if (conClara >= conOscura) clara else TINTA
    }

    fun DrawScope.pestana(e: EstadoPestana, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val f = formas(w, h, u)
        val sombra = if (oscuro) SOMBRA_NOCHE else SOMBRA
        val papel = hondo(PAPEL, oscuro, 0.2f)
        val timbre = hondo(P.TIMBRE, oscuro, 0.1f)
        val giro = -2.2f + 4.4f * azar(e.semilla, 3)
        rotate(giro, Offset(w / 2f, h / 2f)) {
            if (e.tono != null) {
                val franja = hondo(materialDelAnimoLibretaUrbe(e.tono, oscuro), oscuro, 0.08f)
                drawPath(f.sombra, sombra)
                drawRect(papel, f.papel.topLeft, f.papel.size)
                drawPath(f.franja, franja)
                drawPath(f.todo, f.luz)
                // El filete impreso al pie de la franja y el filo de luz de arriba.
                drawLine(mezcla(franja, P.BANDA, 0.45f), Offset(f.b.left, f.corte), Offset(f.b.right, f.corte), 0.9f * u)
                drawLine(Color.White.copy(alpha = if (oscuro) 0.16f else 0.4f), Offset(f.b.left + 0.5f * u, f.b.top + 0.4f * u), Offset(f.b.right - 4.5f * u, f.b.top + 0.4f * u), 0.6f * u)
                texto(medidor, e.semana, f.cajaSemana, tintaSobre(franja, PAPEL, oscuro), 12f, oscuro)
            } else {
                drawPath(f.sombraResguardo, sombra)
                drawPath(f.resguardo, papel)
                drawPath(f.resguardo, f.luzResguardo)
                texto(medidor, e.semana, f.cajaSemanaResguardo, TINTA.copy(alpha = 0.78f), 10f, oscuro)
            }
            texto(medidor, e.dia, f.cajaDia, TINTA, 17f, oscuro)
            drawLine(timbre, f.timbre.first, f.timbre.second, 1.1f * u, pathEffect = f.puntos)
            drawRect(hondo(P.BANDA, oscuro, 0.2f), f.pie.topLeft, f.pie.size)
        }
    }

    // ---------------------------------------------------------------- el rótulo del mes

    /** La medida del texto del mes, por modo (el texto cambia pocas veces). */
    private val rotulos = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())

    /** El mes, en la placa de travertino de una calle de Roma, con su marco y sus cuatro clavos, en el estuco ocre de la calle. */
    fun DrawScope.rotuloMes(texto: String, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        fun c(x: Color, k: Float) = if (oscuro) mezcla(hundidoUrbe(x), calidoUrbe(x), k) else x
        // El estuco: de día, al sol; de noche, con algo de la luz del farol por la izquierda.
        drawRect(Brush.horizontalGradient(listOf(c(P.ESTUCO_SOL, 0.42f), c(P.ESTUCO, 0.22f), c(P.ESTUCO_BAJO, 0.06f)), 0f, w))
        val mapa = rotulos[if (oscuro) 1 else 0]
        if (mapa.size > 24) mapa.clear()
        val tinta = if (oscuro) mezcla(P.TINTA, P.HONDO, 0.2f) else P.TINTA
        val clave = "$w:$density:$fontScale:$texto"
        val capa = mapa[clave] ?: (capaEn(medidor, texto, Rect(0f, 0f, w - 44f * u, h - 12f * u), Letra.placa, tinta, 13f, peso = FontWeight.Bold,
            espaciado = 1f, minimo = 7f) ?: return).also { mapa[clave] = it }
        val ancho = (capa.size.width + 32f * u).coerceIn(w * 0.4f, w - 12f * u)
        val pl = Rect(w / 2f - ancho / 2f, 3.5f * u, w / 2f + ancho / 2f, h - 3.5f * u)
        // De noche, la placa la alumbra el farol de la calle: lo bastante para que el mes se lea (más de 4.5 a 1).
        val k = 0.64f
        drawRect(if (oscuro) SOMBRA_NOCHE else SOMBRA, pl.topLeft + Offset(1.4f * u, 1.8f * u), pl.size)
        drawRect(Brush.verticalGradient(listOf(c(mezcla(P.TRAVERTINO, Color.White, 0.2f), k), c(P.TRAVERTINO, k), c(P.TRAVERTINO_OSC, k)), pl.top, pl.bottom), pl.topLeft, pl.size)
        drawRect(c(P.TRAVERTINO_OSC, k), pl.deflate(3f * u).topLeft, pl.deflate(3f * u).size, style = Stroke(1.1f * u))
        drawLine(Color.White.copy(alpha = if (oscuro) 0.12f else 0.45f), Offset(pl.left, pl.top + 0.4f * u), Offset(pl.right, pl.top + 0.4f * u), 0.8f * u)
        listOf(Offset(pl.left + 6.5f * u, pl.top + 6.5f * u), Offset(pl.right - 6.5f * u, pl.top + 6.5f * u),
            Offset(pl.left + 6.5f * u, pl.bottom - 6.5f * u), Offset(pl.right - 6.5f * u, pl.bottom - 6.5f * u)).forEach { p ->
            drawCircle(c(P.HIERRO, k), 1.6f * u, p); drawCircle(c(P.HIERRO_LUZ, k), 0.7f * u, p + Offset(-0.4f * u, -0.4f * u))
        }
        drawText(capa, topLeft = Offset(pl.center.x - capa.size.width / 2f, pl.center.y - capa.size.height / 2f))
    }
}
