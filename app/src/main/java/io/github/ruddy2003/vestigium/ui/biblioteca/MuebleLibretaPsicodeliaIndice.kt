package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.sp
import io.github.ruddy2003.vestigium.ui.Cara
import io.github.ruddy2003.vestigium.ui.EstadoTema
import io.github.ruddy2003.vestigium.ui.LetraExtra
import io.github.ruddy2003.vestigium.ui.TemaId
import io.github.ruddy2003.vestigium.ui.TrazosCiudad
import io.github.ruddy2003.vestigium.ui.TrazosTinta
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.juegoTonos

/**
 * Las formas de una pestaña, armadas una vez por tamaño: la edición chiquita entera (la plana con su sombra), la franja de la
 * cabecera (más de un tercio de la pestaña), el doble filete, las cajas de la letra y del día, las columnas; y, sin ánimo, el
 * recorte hecho a tijera (más chico, de cortes torcidos y una esquina al sesgo, sin franja).
 */
private class FormasPestanaPsicodelia(val w: Float, val h: Float, u: Float) {
    val b = Rect(3f * u, 3f * u, w - 3.5f * u, h - 3.5f * u)
    val corte = b.top + 19.5f * u
    val plana = Path().apply { addRect(b) }
    val sombra = Path().apply { addRect(b.translate(1.1f * u, 1.6f * u)) }
    val franja = Rect(b.left, b.top, b.right, corte)
    val filetes = Path().apply {
        moveTo(b.left + 1.5f * u, corte + 1.2f * u); lineTo(b.right - 1.5f * u, corte + 1.2f * u)
        moveTo(b.left + 1.5f * u, corte + 2.8f * u); lineTo(b.right - 1.5f * u, corte + 2.8f * u)
    }
    val cajaSemana = Rect(b.left + 1f * u, b.top + 1f * u, b.right - 1f * u, corte - 0.5f * u)
    val cajaDia = Rect(b.left + 0.5f * u, corte + 3.6f * u, b.right - 0.5f * u, b.bottom - 6.4f * u)
    /** Dos columnas chicas al pie, a pulso (renglones de largo desigual partidos en palabras). */
    val columnas = Path().apply {
        val x0 = b.left + 3.5f * u
        val anchoC = (b.width - 9f * u) / 2f
        for (c in 0 until 2) for (r in 0 until 2) {
            val y = b.bottom - 4.8f * u + r * 2.2f * u
            val xa = x0 + c * (anchoC + 2f * u)
            val l = anchoC * (if (r == 1 && c == 1) 0.5f else 0.92f - 0.1f * r)
            moveTo(xa, y); lineTo(xa + l * 0.45f, y + 0.15f * u)
            moveTo(xa + l * 0.55f, y); lineTo(xa + l, y - 0.1f * u)
        }
    }

    /** Sin ánimo: el recorte, cortado a tijera con lados un poco torcidos y la esquina de arriba a la izquierda al sesgo. */
    val alto = b.top + 6f * u
    val recorte = Path().apply {
        moveTo(b.left + 1f * u, alto + 4.5f * u); lineTo(b.left + 5.5f * u, alto); lineTo(b.right - 0.5f * u, alto + 1.2f * u)
        lineTo(b.right - 1.5f * u, b.bottom - 2f * u); lineTo(b.left + 2f * u, b.bottom - 0.5f * u); close()
    }
    val sombraRecorte = Path().apply { addPath(recorte, Offset(1.1f * u, 1.6f * u)) }
    val cajaSemanaRecorte = Rect(b.left + 4f * u, alto + 1.5f * u, b.right - 3f * u, alto + 10f * u)
    val columnasRecorte = Path().apply {
        val x0 = b.left + 4.5f * u
        for (r in 0 until 2) {
            val y = b.bottom - 6f * u + r * 2.2f * u
            val l = (b.width - 10f * u) * (0.9f - 0.3f * r)
            moveTo(x0, y); lineTo(x0 + l * 0.4f, y); moveTo(x0 + l * 0.5f, y + 0.1f * u); lineTo(x0 + l, y)
        }
    }
}

/** La escala del ánimo de Psicodelia, la de día y la de noche (bajo, medio, alto). */
private val TONOS_PSICODELIA: Pair<List<Color>, List<Color>> by lazy { juegoTonos(TemaId.PSICODELIA, false) to juegoTonos(TemaId.PSICODELIA, true) }

/** Dónde cae [t] en la escala [escala] (bajo, medio, alto): de 0 a 1 a lo largo de ella, o null si no está en ella. */
private fun enEscalaPsicodelia(t: Color, escala: List<Color>): Float? {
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

/** Los materiales del ánimo en la cabecera chica: en la ciudad, el magenta, el papel tostado y el verde; en la tinta, el ultramar arriba. */
private val ANIMO_CIUDAD = listOf(Color(0xFFA63D62), Color(0xFFCDBB92), Color(0xFF3F6B48))

/**
 * El color del ánimo impreso en la cabecera de la edición chica, de día o de noche: se ubica en la escala del tema (de noche, en
 * la de noche) y se toma el mismo punto entre los tres materiales de la cara. De noche es el mismo color que de día.
 */
private fun animoPsicodelia(t: Color, oscuro: Boolean, tinta: Boolean, i: Float): Color {
    val (dia, noche) = TONOS_PSICODELIA
    val x = enEscalaPsicodelia(t, if (oscuro) noche else dia) ?: return t
    val m = if (!tinta) ANIMO_CIUDAD else {
        val mag = TrazosTinta.tinta(TrazosTinta.Tinta.MAGENTA, false, i)
        val ult = TrazosTinta.tinta(TrazosTinta.Tinta.ULTRAMAR, false, i)
        listOf(mag, mezclaPsi(TrazosTinta.PAPEL, ult, 0.24f), ult)
    }
    return if (x < 0.5f) mezclaPsi(m[0], m[1], x * 2) else mezclaPsi(m[1], m[2], (x - 0.5f) * 2)
}

/**
 * El índice de la libreta de Psicodelia: cada día, una edición chiquita del periódico del barrio, de pie y un poco ladeada. La
 * franja de la cabecera, del color del ánimo (más de un tercio de la pestaña), lleva la letra de la semana; debajo, el doble
 * filete, el número del día en el titular y dos columnas a pulso. Sin ánimo no hay cabecera: un recorte hecho a tijera, más chico
 * y de lados torcidos (lo dice la forma). Cada pestaña son unas diez operaciones: las formas se arman una vez por tamaño y los
 * textos se miden una vez.
 */
internal object IndiceLibretaPsicodelia {
    private var formas: FormasPestanaPsicodelia? = null
    private fun formas(w: Float, h: Float, u: Float): FormasPestanaPsicodelia =
        formas?.takeIf { it.w == w && it.h == h } ?: FormasPestanaPsicodelia(w, h, u).also { formas = it }

    /** Los textos ya medidos, con su tinta: uno por modo; se vacían si cambian la escala o el tamaño. */
    private val medidas = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())
    private val claveMedidas = FloatArray(3)

    private fun capa(medidor: TextMeasurer, texto: String, caja: Rect, letra: FontFamily, tinta: Color, tam: Float): TextLayoutResult? {
        if (texto.isBlank() || caja.width <= 1f || caja.height <= 1f) return null
        var estilo = TextStyle(fontFamily = letra, fontSize = tam.sp, lineHeight = (tam * 1.02f).sp, color = tinta)
        var c = medidor.measure(texto, estilo, maxLines = 1, softWrap = false)
        val k = minOf(1f, caja.width / c.size.width.coerceAtLeast(1), caja.height / c.size.height.coerceAtLeast(1))
        if (k < 1f) {
            val nuevo = maxOf(tam * 0.55f, tam * k * 0.97f)
            estilo = estilo.copy(fontSize = nuevo.sp, lineHeight = (nuevo * 1.02f).sp)
            c = medidor.measure(texto, estilo, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis,
                constraints = Constraints(maxWidth = (kotlin.math.ceil(caja.width).toInt() + 1).coerceAtLeast(1)))
        }
        return c
    }

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, letra: FontFamily, tinta: Color, tam: Float, oscuro: Boolean) {
        val k = claveMedidas
        if (k[0] != density || k[1] != fontScale || k[2] != size.width) { medidas.forEach { it.clear() }; k[0] = density; k[1] = fontScale; k[2] = size.width }
        val mapa = medidas[if (oscuro) 1 else 0]
        if (mapa.size > 200) mapa.clear()
        val clave = "$tam:${tinta.value}:${caja.width}:${caja.height}:$texto"
        val c = mapa[clave] ?: (capa(medidor, texto, caja, letra, tinta, tam) ?: return).also { mapa[clave] = it }
        drawText(c, topLeft = Offset(caja.center.x - c.size.width / 2f, caja.center.y - c.size.height / 2f))
    }

    private val TINTA = PaletaLibretaPsicodelia.TINTA

    /** La tinta de la letra de la semana sobre la franja: la clara o la oscura, la que más se lea sobre ese color. */
    private fun tintaSobre(c: Color, clara: Color, oscura: Color): Color =
        if (contrastePsi(clara, c) >= contrastePsi(oscura, c)) clara else oscura

    fun DrawScope.pestana(e: EstadoPestana, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val f = formas(w, h, u)
        val tinta = EstadoTema.cara == Cara.INTENSA
        val i = if (tinta) EstadoTema.escalon(EstadoTema.intensidad) else 0f
        // El papel: la prensa de la ciudad (de noche, un poco hundida) o el papel del cartel; la tinta, la del periódico.
        val papel = when {
            tinta -> if (oscuro) mezclaPsi(TrazosTinta.CREMA, TrazosTinta.NEGRO, 0.12f) else TrazosTinta.PAPEL
            oscuro -> mezclaPsi(PaletaLibretaPsicodelia.PRENSA, TrazosCiudad.PARED_NOCHE, 0.16f)
            else -> PaletaLibretaPsicodelia.PRENSA
        }
        val ink = if (tinta) TrazosTinta.GRABAR else TINTA
        val sombra = if (oscuro) Color.Black.copy(alpha = 0.5f) else (if (tinta) TrazosTinta.GRABAR.copy(alpha = 0.3f) else TrazosCiudad.SOMBRA.copy(alpha = 0.32f))
        rotate(-2f + 4f * azar(e.semilla, 3), Offset(w / 2f, h / 2f)) {
            // En una variable local: `tono` es de otro módulo (:muebles:biblioteca) y Kotlin no puede dar por hecho que no es nulo.
            val tono = e.tono
            if (tono != null) {
                val franja = animoPsicodelia(tono, oscuro, tinta, i).let { if (oscuro && !tinta) mezclaPsi(it, TrazosCiudad.PARED_NOCHE, 0.08f) else it }
                drawPath(f.sombra, sombra)
                drawPath(f.plana, papel)
                drawRect(franja, f.franja.topLeft, f.franja.size)
                drawPath(f.filetes, ink, style = Stroke(0.7f * u))
                texto(medidor, e.semana, f.cajaSemana, LetraExtra.franklinTitular, tintaSobre(franja, papel, ink), 11f, oscuro)
                texto(medidor, e.dia, f.cajaDia, LetraExtra.franklinTitular, ink, 17f, oscuro)
                drawPath(f.columnas, ink.copy(alpha = 0.5f), style = Stroke(0.9f * u, cap = StrokeCap.Round))
                if (tinta) drawPath(f.plana, if (oscuro) TrazosTinta.CREMA.copy(alpha = 0.5f) else TrazosTinta.GRABAR, style = Stroke(0.9f * u))
                else drawLine(Color.White.copy(alpha = if (oscuro) 0.12f else 0.4f), Offset(f.b.left, f.b.top + 0.4f * u), Offset(f.b.right, f.b.top + 0.4f * u), 0.6f * u)
            } else {
                drawPath(f.sombraRecorte, sombra)
                drawPath(f.recorte, papel)
                texto(medidor, e.semana, f.cajaSemanaRecorte, LetraExtra.franklinRotulo, ink.copy(alpha = 0.8f), 9.5f, oscuro)
                texto(medidor, e.dia, f.cajaDia, LetraExtra.franklinTitular, ink, 17f, oscuro)
                drawPath(f.columnasRecorte, ink.copy(alpha = 0.5f), style = Stroke(0.9f * u, cap = StrokeCap.Round))
                if (tinta) drawPath(f.recorte, if (oscuro) TrazosTinta.CREMA.copy(alpha = 0.5f) else TrazosTinta.GRABAR, style = Stroke(0.9f * u))
            }
        }
    }
}
