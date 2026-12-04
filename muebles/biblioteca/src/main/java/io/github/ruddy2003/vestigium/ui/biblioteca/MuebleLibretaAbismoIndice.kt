package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import io.github.ruddy2003.vestigium.ui.ideario.mezcla

/**
 * Los caminos de una pestaña del índice de Abismo, armados una vez por tamaño: el cuaderno chico (el canto de sus hojas arriba y a
 * la derecha, las puntas de cuero y sus cantoneras, los nervios del lomo) y, sin ánimo, la hoja de inmersión suelta con su
 * esquina doblada.
 */
private class FormasPestanaAbismo(val w: Float, val h: Float, u: Float) {
    /** La tapa del cuaderno, el lomo de cuero y la etiqueta de papel con el día. */
    val tapa = Rect(8f * u, 7f * u, w - 4f * u, h - 3f * u)
    val lomo = Rect(tapa.left, tapa.top, tapa.left + 7f * u, tapa.bottom)
    val etiqueta = Rect(lomo.right + 3f * u, tapa.top + 8f * u, tapa.right - 4f * u, tapa.top + 28f * u)
    val cajaDia = Rect(etiqueta.left + 1f * u, etiqueta.top + 1f * u, etiqueta.right - 1f * u, etiqueta.bottom - 1f * u)
    val cajaSemana = Rect(lomo.left, tapa.bottom - 14f * u, lomo.right, tapa.bottom - 3f * u)
    /** El canto de las hojas arriba y el lomo redondo a la izquierda, en escorzo, como el libro grande. */
    private val dx = -3.4f * u; private val dy = -2.6f * u
    val cantoArriba = poligonoAbismo(tapa.left + 1f * u, tapa.top, tapa.right - 1f * u, tapa.top, tapa.right - 1f * u + dx, tapa.top + dy, tapa.left + 1f * u + dx, tapa.top + dy)
    val cantoLado = poligonoAbismo(tapa.left, tapa.top, tapa.left + dx, tapa.top + dy, tapa.left + dx, tapa.bottom + dy, tapa.left, tapa.bottom)
    val rayas = Path().apply {
        listOf(0.35f, 0.7f).forEach { k -> moveTo(tapa.left + 1f * u + dx * k, tapa.top + dy * k); lineTo(tapa.right - 1f * u + dx * k, tapa.top + dy * k) }
    }
    /** Las puntas de cuero de la derecha y sus cantoneras de latón. */
    val puntas = Path().apply {
        addPath(poligonoAbismo(tapa.right - 9f * u, tapa.top, tapa.right, tapa.top, tapa.right, tapa.top + 9f * u))
        addPath(poligonoAbismo(tapa.right - 9f * u, tapa.bottom, tapa.right, tapa.bottom, tapa.right, tapa.bottom - 9f * u))
    }
    val cantoneras = Path().apply {
        addPath(poligonoAbismo(tapa.right - 3.4f * u, tapa.top, tapa.right, tapa.top, tapa.right, tapa.top + 3.4f * u))
        addPath(poligonoAbismo(tapa.right - 3.4f * u, tapa.bottom, tapa.right, tapa.bottom, tapa.right, tapa.bottom - 3.4f * u))
    }
    val nervios = Path().apply {
        listOf(0.16f, 0.36f, 0.56f, 0.76f).forEach { k -> val y = tapa.top + tapa.height * k; moveTo(tapa.left, y); lineTo(tapa.left + dx, y + dy) }
    }

    /** Sin ánimo: la hoja de inmersión suelta, con su esquina de arriba a la derecha doblada, sus renglones impresos y el día. */
    val hoja: Path
    val doblez: Path
    val renglones = Path()
    val cajaHoja = Rect(8f * u, 17f * u, w - 8f * u, 37f * u)
    val cajaSemanaHoja = Rect(7f * u, 5f * u, w - 18f * u, 14f * u)

    init {
        val l = 5f * u; val r = w - 5f * u; val t = 3.5f * u; val b = h - 3.5f * u; val d = 10f * u
        hoja = poligonoAbismo(l, t, r - d, t, r, t + d, r, b, l, b)
        doblez = poligonoAbismo(r - d, t, r - d - 0.6f * u, t + d + 0.6f * u, r, t + d)
        listOf(41f, 45.5f, 50f).forEach { y -> renglones.moveTo(l + 4f * u, y * u); renglones.lineTo(r - 4f * u, y * u) }
        renglones.moveTo(l + 3f * u, cajaHoja.top - 1f * u); renglones.lineTo(r - 3f * u, cajaHoja.top - 1f * u)
        renglones.lineTo(r - 3f * u, cajaHoja.bottom + 1f * u); renglones.lineTo(l + 3f * u, cajaHoja.bottom + 1f * u); renglones.close()
    }
}

/**
 * El índice de la libreta de Abismo: cada día, un cuaderno chico de la misma media pasta que el libro de inmersiones, con la tela
 * del color del ánimo (los tintes de las bitácoras de la biblioteca: el coral, el gris azulado de la lona vieja y el azul del agua
 * honda), el lomo de cuero con la letra de la semana, sus puntas y cantoneras, el canto de las hojas arriba y a la derecha y la
 * etiqueta de papel con el día. Sin ánimo no hay cuaderno: la hoja de inmersión suelta, de papel, con la esquina doblada y sus
 * renglones impresos (lo dice la forma, no solo el color). El rótulo del mes es la placa de latón estampada de los meses de la
 * biblioteca, clavada en un listón de teca.
 */
internal object IndiceLibretaAbismo {
    private val P = PaletaAbismo
    private var formas: FormasPestanaAbismo? = null

    private fun formas(w: Float, h: Float, u: Float): FormasPestanaAbismo =
        formas?.takeIf { it.w == w && it.h == h } ?: FormasPestanaAbismo(w, h, u).also { formas = it }

    /** Los textos ya medidos, con su tinta, uno por modo (el medidor de la pantalla guarda solo 8 medidas). */
    private val medidas = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())
    private val claveMedidas = FloatArray(2)

    private fun medida(medidor: TextMeasurer, texto: String, caja: Rect, tinta: Color, tam: Float, peso: FontWeight, oscuro: Boolean,
                       densidad: Float, escala: Float, espaciado: Float = 0f): TextLayoutResult? {
        val k = claveMedidas
        if (k[0] != densidad || k[1] != escala) { medidas.forEach { it.clear() }; k[0] = densidad; k[1] = escala }
        val mapa = medidas[if (oscuro) 1 else 0]
        val clave = "$tam:${caja.width.toInt()}:${tinta.value}:$texto"
        return mapa[clave] ?: (capaEn(medidor, texto, caja, P.LETRA, tinta, tam, peso = peso, espaciado = espaciado, minimo = tam * 0.55f) ?: return null).also { mapa[clave] = it }
    }

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, tinta: Color, tam: Float, peso: FontWeight, oscuro: Boolean) {
        val capa = medida(medidor, texto, caja, tinta, tam, peso, oscuro, density, fontScale) ?: return
        drawText(capa, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    /** Los colores de cada modo: en oscuro, los del pañol de noche a media luz del farol (sin perder la lectura de la etiqueta). */
    private class Colores(oscuro: Boolean) {
        val a = AireAbismo(oscuro, false)
        val k = 0.72f
        val sombra = if (oscuro) P.NOCHE.copy(alpha = 0.6f) else a.sombra(0.32f)
        val papel = if (oscuro) a.etiqueta(mezcla(P.PAPEL, P.ETIQUETA, 0.3f), k) else mezcla(P.PAPEL, P.ETIQUETA, 0.3f)
        val hojas = a.luz(P.PAPEL, k)
        val cuero = a.luz(P.CUERO, k)
        val cueroLuz = a.dia(P.CUERO, 0.12f, k)
        val laton = a.luz(P.LATON, k)
        val tinta = if (oscuro) Color(0xFF15181B) else P.TINTA
        val letraLomo = if (oscuro) mezcla(P.PAPEL, P.LLAMA, 0.25f) else P.PAPEL
        val brillo = if (oscuro) P.LLAMA.copy(alpha = 0.32f) else a.claro(0.4f)
        val hondo = a.sombra(0.3f)
        val hojaSuelta = if (oscuro) a.etiqueta(Color(0xFFD9DED6), k) else Color(0xFFD9DED6)
        val dobleces = mezcla(hojaSuelta, P.MANILA_OSC, 0.3f)
        val impreso = P.AZUL_CARTA.copy(alpha = 0.6f)
        // El rótulo del mes.
        val teca = a.luz(P.TECA, k)
        val tecaLuz = a.dia(P.TECA_LUZ, 0f, k)
        val tecaOsc = a.dia(P.TECA_OSC, 0f, k)
        val placa = if (oscuro) a.etiqueta(P.LATON_PLACA, k) else P.LATON_PLACA
        val placaFilo = a.dia(mezcla(P.LATON, P.TECA_OSC, 0.3f), 0f, k).copy(alpha = 0.6f)
        val verdin = a.dia(P.VERDIN, 0f, k).copy(alpha = 0.35f)
        val letraPlaca = Color(0xFF1A1C1E)
    }

    private val colores = arrayOfNulls<Colores>(2)
    private fun colores(oscuro: Boolean) = colores[if (oscuro) 1 else 0] ?: Colores(oscuro).also { colores[if (oscuro) 1 else 0] = it }

    fun DrawScope.pestana(e: EstadoPestana, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val f = formas(w, h, u)
        val c = colores(oscuro)
        val tono = tonoDeDiaAbismo(e.tono, oscuro)
        if (tono != null) {
            val tela = c.a.animo(tono, c.k)
            val t = f.tapa
            // La sombra, el canto de las hojas, la tela con su luz y su pie, las puntas y el lomo.
            translate(1.4f * u, 1.8f * u) { drawRect(c.sombra, t.topLeft, t.size) }
            drawPath(f.cantoArriba, c.hojas)
            drawPath(f.rayas, c.hondo, style = Stroke(0.5f * u))
            drawPath(f.cantoLado, c.cueroLuz)
            drawPath(f.nervios, c.hondo, style = Stroke(1.2f * u))
            drawRect(tela, t.topLeft, t.size)
            drawRect(mezcla(tela, Color.White, 0.16f), t.topLeft, Size(t.width, 1.2f * u))
            drawRect(mezcla(tela, Color.Black, 0.28f), Offset(t.left, t.bottom - 5f * u), Size(t.width, 5f * u))
            drawRect(mezcla(tela, Color.Black, 0.18f), Offset(t.right - 1.4f * u, t.top), Size(1.4f * u, t.height))
            drawPath(f.puntas, c.cuero)
            drawPath(f.cantoneras, c.laton)
            drawRect(c.cuero, f.lomo.topLeft, f.lomo.size)
            drawLine(c.hondo, Offset(f.lomo.right, t.top), Offset(f.lomo.right, t.bottom), 0.9f * u)
            // La etiqueta de papel con el día; la letra de la semana, en el lomo.
            val et = f.etiqueta
            drawRect(c.sombra, Offset(et.left + 0.8f * u, et.top + 1f * u), et.size)
            drawRect(c.papel, et.topLeft, et.size)
            drawRect(c.tinta.copy(alpha = 0.45f), Offset(et.left + 1.6f * u, et.top + 1.6f * u), Size(et.width - 3.2f * u, et.height - 3.2f * u), style = Stroke(0.5f * u))
            texto(medidor, e.semana, f.cajaSemana, c.letraLomo, 7.5f, FontWeight.SemiBold, oscuro)
            texto(medidor, e.dia, f.cajaDia, c.tinta, 15f, FontWeight.SemiBold, oscuro)
        } else {
            // Sin ánimo: la hoja de inmersión suelta, con la esquina doblada, sus renglones impresos y el recuadro del día.
            translate(1.2f * u, 1.6f * u) { drawPath(f.hoja, c.sombra) }
            drawPath(f.hoja, c.hojaSuelta)
            drawPath(f.doblez, c.dobleces)
            drawPath(f.hoja, c.tinta.copy(alpha = 0.2f), style = Stroke(0.6f * u))
            drawPath(f.renglones, c.impreso, style = Stroke(0.6f * u))
            texto(medidor, e.semana, f.cajaSemanaHoja, c.tinta.copy(alpha = 0.85f), 7.5f, FontWeight.Medium, oscuro)
            texto(medidor, e.dia, f.cajaHoja, c.tinta, 15f, FontWeight.SemiBold, oscuro)
        }
    }

    /** El rótulo del mes: la placa de latón estampada de la biblioteca, clavada en un listón de teca que cruza la franja. */
    fun DrawScope.rotuloMes(texto: String, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val c = colores(oscuro)
        val liston = Rect(4f * u, h * 0.5f - 6f * u, w - 4f * u, h * 0.5f + 6f * u)
        drawRect(c.sombra, liston.topLeft + Offset(1.2f * u, 2f * u), liston.size)
        drawRect(c.teca, liston.topLeft, liston.size)
        drawRect(c.tecaLuz, liston.topLeft, Size(liston.width, 1.4f * u))
        drawRect(c.tecaOsc, Offset(liston.left, liston.bottom - 2f * u), Size(liston.width, 2f * u))
        listOf(liston.left + 8f * u, liston.right - 8f * u).forEach { x -> clavoAbismo(Offset(x, liston.center.y), 1.6f * u, c.a, c.k, mezcla(P.PLOMO, P.OXIDO, 0.35f)) }
        val mes = texto.uppercase()
        val capa = medida(medidor, mes, Rect(0f, 0f, w - 60f * u, h - 10f * u), c.letraPlaca, 11f, FontWeight.SemiBold, oscuro, density, fontScale, 0.8f) ?: return
        val ancho = (capa.size.width + 30f * u).coerceAtMost(w - 30f * u)
        val r = Rect(w / 2 - ancho / 2, 4f * u, w / 2 + ancho / 2, h - 5f * u)
        drawRoundRect(c.sombra, Offset(r.left + 1.5f * u, r.top + 2f * u), r.size, CornerRadius(2f * u))
        drawRoundRect(c.placa, r.topLeft, r.size, CornerRadius(2f * u))
        drawRoundRect(c.placaFilo, Offset(r.left + 2.5f * u, r.top + 2.5f * u), Size(r.width - 5f * u, r.height - 5f * u), CornerRadius(1.5f * u), style = Stroke(0.7f * u))
        drawRect(c.brillo, r.topLeft, Size(r.width, 1f * u))
        drawOval(c.verdin, Offset(r.left + r.width * 0.7f, r.bottom - r.height * 0.34f), Size(r.width * 0.08f, r.height * 0.22f))
        listOf(Offset(r.left + 5f * u, r.center.y), Offset(r.right - 5f * u, r.center.y)).forEach { clavoAbismo(it, 1.4f * u, c.a, c.k) }
        drawText(capa, topLeft = Offset(r.center.x - capa.size.width / 2f, r.center.y - capa.size.height / 2f))
    }
}
