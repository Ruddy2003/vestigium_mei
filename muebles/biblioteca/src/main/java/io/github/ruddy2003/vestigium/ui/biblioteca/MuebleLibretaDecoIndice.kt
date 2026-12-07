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
import io.github.ruddy2003.vestigium.ui.LetraExtra
import io.github.ruddy2003.vestigium.ui.TemaId
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaDeco as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.juegoTonos
import kotlin.math.cos
import kotlin.math.sin

/**
 * Las formas de una pestaña de Art déco, armadas una vez por tamaño: el carnet chico de pie (la tapa, la cabeza y el canto de las
 * páginas, la franja de galuchat con su grano, el marco escalonado, el brillo de la laca, las cantoneras, la cartela y el sol) y,
 * sin ánimo, la página suelta con su esquina doblada.
 */
private class FormasPestanaDeco(val w: Float, val h: Float, u: Float) {
    /** La tapa de delante y el grueso de las páginas (arriba y a la derecha). */
    val tapa = Rect(3.5f * u, 5.5f * u, w - 6f * u, h - 3.5f * u)
    private val d = Offset(2.4f * u, -2f * u)
    val bloque = Path().apply {
        moveTo(tapa.left, tapa.top); lineTo(tapa.left + d.x, tapa.top + d.y); lineTo(tapa.right + d.x, tapa.top + d.y)
        lineTo(tapa.right + d.x, tapa.bottom + d.y); lineTo(tapa.right, tapa.bottom); lineTo(tapa.right, tapa.top); close()
    }
    val canto = Path().apply {
        moveTo(tapa.right, tapa.top); lineTo(tapa.right + d.x, tapa.top + d.y); lineTo(tapa.right + d.x, tapa.bottom + d.y); lineTo(tapa.right, tapa.bottom); close()
    }
    /** Las rayas de los pliegos en la cabeza y en el canto. */
    val pliegos: Path = rayasLibretaDeco(listOf(0.35f, 0.7f).flatMap { t ->
        listOf(Offset(tapa.left + d.x * t, tapa.top + d.y * t), Offset(tapa.right + d.x * t, tapa.top + d.y * t),
            Offset(tapa.right + d.x * t, tapa.top + d.y * t), Offset(tapa.right + d.x * t, tapa.bottom + d.y * t))
    })
    val trazoPliegos = Stroke(0.35f * u)
    val sombra = Path().apply { addRect(tapa.translate(1.2f * u, 1.6f * u)); addPath(bloque, Offset(1.2f * u, 1.6f * u)) }

    /** La franja de galuchat del lomo, su grano y el filete de oro. */
    val galuchat = Rect(tapa.left, tapa.top, tapa.left + 4f * u, tapa.bottom)
    val grano: Path = granoLibretaDeco(List(34) { k -> Offset(galuchat.left + galuchat.width * azar(8301, k), galuchat.top + galuchat.height * azar(8302, k)) }, 0.45f * u)

    /** El campo de laca (sin el galuchat), su medio y el marco escalonado. */
    val campo = Rect(galuchat.right, tapa.top, tapa.right, tapa.bottom)
    val cx = campo.center.x
    val marco = escalon(campo.deflate(2.2f * u), 3f * u)

    /** El brillo largo de la laca: una franja en diagonal, sin borde. */
    val brillo = Path().apply {
        moveTo(campo.left + 11f * u, tapa.top); lineTo(campo.left + 18f * u, tapa.top); lineTo(campo.left + 7f * u, tapa.bottom); lineTo(campo.left + 0.5f * u, tapa.bottom); close()
    }
    val brilloLuz: Brush = Brush.linearGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.16f), Color.Transparent),
        Offset(campo.left + 6f * u, campo.center.y + 1f * u), Offset(campo.left + 12.5f * u, campo.center.y + 3f * u))

    /** Las cantoneras de latón de las dos puntas del canto, escalonadas. */
    val cantoneras = Path().apply {
        val k = 1.6f * u
        listOf(tapa.top to 1f, tapa.bottom to -1f).forEach { (y, s) ->
            val x = tapa.right
            moveTo(x - 3 * k, y); lineTo(x, y); lineTo(x, y + s * 3 * k); lineTo(x - k, y + s * 3 * k); lineTo(x - k, y + s * 2 * k)
            lineTo(x - 2 * k, y + s * 2 * k); lineTo(x - 2 * k, y + s * k); lineTo(x - 3 * k, y + s * k); close()
        }
    }

    /** La cartela de marfil con la letra de la semana y el día, y su filete. */
    val cartela = Rect(cx - 10f * u, tapa.top + 5f * u, cx + 10f * u, tapa.top + 28f * u)
    val formaCartela = escalon(cartela, 3.2f * u)
    val cajaSemana = Rect(cartela.left + 2f * u, cartela.top + 1.4f * u, cartela.right - 2f * u, cartela.top + 8.2f * u)
    val raya = Offset(cartela.left + 4f * u, cartela.top + 8.8f * u) to Offset(cartela.right - 4f * u, cartela.top + 8.8f * u)
    val cajaDia = Rect(cartela.left + 1f * u, cartela.top + 9.2f * u, cartela.right - 1f * u, cartela.bottom - 1.2f * u)

    /** El sol chico de abajo: el medio disco y cinco rayos de oro. */
    val sol = Offset(cx, tapa.bottom - 3.2f * u)
    val rayos: Path = rayasLibretaDeco((0 until 5).flatMap { i ->
        val a = Math.toRadians(180.0 + (i + 0.5) * 36.0)
        listOf(Offset(sol.x + 4.6f * u * cos(a).toFloat(), sol.y + 4.6f * u * sin(a).toFloat()), Offset(sol.x + 9f * u * cos(a).toFloat(), sol.y + 9f * u * sin(a).toFloat()))
    })
    val trazoRayos = Stroke(0.8f * u)

    /** Sin ánimo: la página suelta del carnet, con la esquina de arriba a la derecha doblada. */
    private val p = Rect(4f * u, 5f * u, w - 5f * u, h - 3.5f * u)
    private val doblez = 7f * u
    val hoja = Path().apply {
        moveTo(p.left, p.top); lineTo(p.right - doblez, p.top); lineTo(p.right, p.top + doblez); lineTo(p.right, p.bottom); lineTo(p.left, p.bottom); close()
    }
    val oreja = Path().apply { moveTo(p.right - doblez, p.top); lineTo(p.right - doblez, p.top + doblez); lineTo(p.right, p.top + doblez); close() }
    val sombraOreja = Path().apply { moveTo(p.right - doblez, p.top + doblez); lineTo(p.right, p.top + doblez); lineTo(p.right - 1.2f * u, p.top + doblez + 1.6f * u); close() }
    val sombraHoja = Path().apply { addPath(hoja, Offset(1.1f * u, 1.5f * u)) }
    /** La cabecera escalonada de oro y los renglones sin letra de la página. */
    val cabecera = Offset(p.left + 3f * u, p.top + 4f * u) to Offset(p.right - doblez - 1.5f * u, p.top + 4f * u)
    val gradaCabecera = Rect(p.center.x - 3f * u, p.top + 2.6f * u, p.center.x + 3f * u, p.top + 4f * u)
    val renglones: Path = rayasLibretaDeco((0 until 3).flatMap { k -> val y = p.bottom - (4f + 4f * k) * u; listOf(Offset(p.left + 3f * u, y), Offset(p.right - 3f * u, y)) })
    val trazoRenglones = Stroke(0.45f * u)
    val trazoMarco = Stroke(0.6f * u)
    val trazoCartela = Stroke(0.7f * u)
    val luzHoja: Brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.2f), Color.Transparent, Color.Black.copy(alpha = 0.08f)), p.topLeft, p.bottomRight)

    companion object {
        /** Un rectángulo con las cuatro esquinas metidas en dos escalones de [e] / 2. */
        fun escalon(r: Rect, e: Float): Path = Path().apply {
            val m = e / 2f
            moveTo(r.left + e, r.top); lineTo(r.right - e, r.top); lineTo(r.right - e, r.top + m); lineTo(r.right - m, r.top + m); lineTo(r.right - m, r.top + e)
            lineTo(r.right, r.top + e); lineTo(r.right, r.bottom - e); lineTo(r.right - m, r.bottom - e); lineTo(r.right - m, r.bottom - m); lineTo(r.right - e, r.bottom - m)
            lineTo(r.right - e, r.bottom); lineTo(r.left + e, r.bottom); lineTo(r.left + e, r.bottom - m); lineTo(r.left + m, r.bottom - m); lineTo(r.left + m, r.bottom - e)
            lineTo(r.left, r.bottom - e); lineTo(r.left, r.top + e); lineTo(r.left + m, r.top + e); lineTo(r.left + m, r.top + m); lineTo(r.left + e, r.top + m); close()
        }
    }
}

/** La escala del ánimo de Art déco, la de día y la de noche (bajo, medio, alto). */
private val TONOS_DECO: Pair<List<Color>, List<Color>> by lazy { juegoTonos(TemaId.DECO, false) to juegoTonos(TemaId.DECO, true) }

/** La laca de cada punto de la escala: coral, marfil tostado (un paso más hondo que la cartela, para que se vea) y jade. */
private val LACAS_ANIMO_DECO = listOf(Color(0xFFB5523B), Color(0xFFD3C29A), Color(0xFF1F6B57))

/** Dónde cae [t] en la escala [escala] (bajo, medio, alto): de 0 a 1 a lo largo de ella, o null si no está en ella. */
private fun enEscalaLibretaDeco(t: Color, escala: List<Color>): Float? {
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
 * El color del ánimo como laca de la tapa del carnet chico, de día o de noche: se ubica en la escala del tema (de noche, en la de
 * noche) y se toma el mismo punto entre el coral, el marfil tostado y el jade. De noche es la misma laca de día, apenas hundida: el
 * ánimo se lee igual.
 */
internal fun lacaDelAnimoLibretaDeco(t: Color, oscuro: Boolean): Color {
    val (dia, noche) = TONOS_DECO
    val x = enEscalaLibretaDeco(t, if (oscuro) noche else dia) ?: return t
    val m = LACAS_ANIMO_DECO
    return if (x < 0.5f) mezcla(m[0], m[1], x * 2) else mezcla(m[1], m[2], (x - 0.5f) * 2)
}

/**
 * El índice de la libreta de Art déco. Cada día, un carnet chico de pie, del mismo material que la libreta: la tapa de laca en el
 * color del ánimo (coral, marfil tostado o jade; más de un tercio de la pestaña), con la franja de galuchat del lomo, el grueso de
 * las páginas arriba y a la derecha, el marco escalonado de oro, las cantoneras de latón y el sol chico; la letra de la semana y el
 * día, en tinta de laca sobre la cartela de marfil (así se leen sobre cualquier ánimo). Sin ánimo no hay tapa: una página suelta del
 * carnet, de papel marfil, con la esquina doblada, la cabecera escalonada y sus renglones (lo dice la forma). El rótulo del mes es
 * el de [EstanteDeco] (la banda de laca con sus remates escalonados y los abanicos de oro y nácar).
 */
internal object IndiceLibretaDeco {
    private var formas: FormasPestanaDeco? = null

    private fun formas(w: Float, h: Float, u: Float): FormasPestanaDeco =
        formas?.takeIf { it.w == w && it.h == h } ?: FormasPestanaDeco(w, h, u).also { formas = it }

    /** Los textos ya medidos, con su tinta: uno por modo; se vacían si cambian la escala o el tamaño. */
    private val medidas = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())
    private val claveMedidas = FloatArray(3)

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, tinta: Color, tam: Float, oscuro: Boolean, peso: FontWeight) {
        val k = claveMedidas
        if (k[0] != density || k[1] != fontScale || k[2] != size.width) { medidas.forEach { it.clear() }; k[0] = density; k[1] = fontScale; k[2] = size.width }
        val mapa = medidas[if (oscuro) 1 else 0]
        if (mapa.size > 160) mapa.clear()
        val clave = "$tam:${tinta.value}:${caja.width}:$texto"
        val capa = mapa[clave] ?: (capaEn(medidor, texto, caja, LetraExtra.pasaje, tinta, tam, peso = peso, minimo = tam * 0.55f) ?: return)
            .also { mapa[clave] = it }
        drawText(capa, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    /** De noche, todo un poco hundido en el negro azulado del vestíbulo, sin dejar de leerse. */
    private fun hondo(c: Color, oscuro: Boolean, f: Float) = if (oscuro) mezcla(c, P.NOCHE, f) else c

    private val SOMBRA = P.SOMBRA.copy(alpha = 0.34f)
    private val SOMBRA_NOCHE = Color(0xFF020306).copy(alpha = 0.62f)

    fun DrawScope.pestana(e: EstadoPestana, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val f = formas(w, h, u)
        val sombra = if (oscuro) SOMBRA_NOCHE else SOMBRA
        val tinta = P.TINTA
        if (e.tono == null) { hoja(e, f, medidor, oscuro, sombra); return }
        val laca = hondo(lacaDelAnimoLibretaDeco(e.tono, oscuro), oscuro, 0.1f)
        val oro = hondo(P.ORO, oscuro, 0.22f)
        drawPath(f.sombra, sombra)
        // El grueso de las páginas (la cabeza y el canto, éste un paso más oscuro) y sus pliegos.
        drawPath(f.bloque, hondo(P.PAPEL, oscuro, 0.3f))
        drawPath(f.canto, hondo(P.CANTO, oscuro, 0.36f))
        drawPath(f.pliegos, hondo(P.RAYA, oscuro, 0.3f), style = f.trazoPliegos)
        // La tapa de laca en el color del ánimo, con su brillo, el galuchat y el marco.
        drawRect(laca, f.tapa.topLeft, f.tapa.size)
        drawPath(f.brillo, f.brilloLuz)
        drawRect(hondo(P.GALUCHAT, oscuro, 0.3f), f.galuchat.topLeft, f.galuchat.size)
        drawPath(f.grano, hondo(P.GALUCHAT_LUZ, oscuro, 0.3f))
        drawLine(oro, Offset(f.galuchat.right, f.tapa.top), Offset(f.galuchat.right, f.tapa.bottom), 0.8f * u)
        drawPath(f.marco, oro, style = f.trazoMarco)
        drawLine(Color.White.copy(alpha = if (oscuro) 0.14f else 0.35f), Offset(f.tapa.left, f.tapa.top + 0.3f * u), Offset(f.tapa.right, f.tapa.top + 0.3f * u), 0.6f * u)
        drawPath(f.cantoneras, oro)
        // El sol chico.
        drawArc(oro, 180f, 180f, true, Offset(f.sol.x - 3.2f * u, f.sol.y - 3.2f * u), androidx.compose.ui.geometry.Size(6.4f * u, 6.4f * u))
        drawPath(f.rayos, oro, style = f.trazoRayos)
        // La cartela de marfil, con la letra de la semana, la raya y el día.
        drawPath(f.formaCartela, hondo(P.MARFIL, oscuro, 0.18f))
        drawPath(f.formaCartela, oro, style = f.trazoCartela)
        texto(medidor, e.semana, f.cajaSemana, tinta, 7.5f, oscuro, FontWeight.Normal)
        drawLine(oro, f.raya.first, f.raya.second, 0.5f * u)
        texto(medidor, e.dia, f.cajaDia, tinta, 15f, oscuro, FontWeight.Bold)
    }

    /** Sin ánimo: la página suelta del carnet, un poco torcida, con la esquina doblada, la cabecera de oro y los renglones. */
    private fun DrawScope.hoja(e: EstadoPestana, f: FormasPestanaDeco, medidor: TextMeasurer, oscuro: Boolean, sombra: Color) {
        val u = density
        val papel = hondo(P.PAPEL, oscuro, 0.18f)
        val oro = hondo(P.ORO, oscuro, 0.22f)
        rotate(-2.5f, Offset(f.w / 2f, f.h / 2f)) {
            drawPath(f.sombraHoja, sombra)
            drawPath(f.hoja, papel)
            drawPath(f.hoja, f.luzHoja)
            drawPath(f.sombraOreja, sombra)
            drawPath(f.oreja, hondo(P.CANTO, oscuro, 0.22f))
            drawLine(oro, f.cabecera.first, f.cabecera.second, 0.6f * u)
            drawRect(oro, f.gradaCabecera.topLeft, f.gradaCabecera.size)
            drawPath(f.renglones, hondo(P.RAYA, oscuro, 0.2f), style = f.trazoRenglones)
            texto(medidor, e.semana, f.cajaSemana, P.TINTA, 7.5f, oscuro, FontWeight.Normal)
            texto(medidor, e.dia, f.cajaDia, P.TINTA, 15f, oscuro, FontWeight.Bold)
        }
    }
}
