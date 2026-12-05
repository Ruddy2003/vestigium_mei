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
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaVapor as P
import io.github.ruddy2003.vestigium.ui.ideario.azar

/**
 * Las formas de una pestaña de Vapor, armadas una vez por tamaño: el cuadernito de media pasta tumbado (la tapa de tela, el
 * lomo de becerro con su filete, la cantonera de latón, el grueso por el pie con su canto salpicado, su sombra y la cartulina
 * en su marco de latón) y, sin ánimo, la etiqueta de cartulina suelta de esquinas cortadas, con su ojal reforzado y el bramante.
 */
private class FormasPestanaVapor(val w: Float, val h: Float, u: Float) {
    /** La tapa y el grueso por el pie (con el cartón de atrás asomando a la derecha). */
    val tapa = Rect(3f * u, 3f * u, w - 3.5f * u, h - 8.5f * u)
    val pie = Rect(tapa.left + 1.6f * u, tapa.bottom, tapa.right, tapa.bottom + 3f * u)
    val carton = Rect(tapa.left + 1f * u, pie.bottom - 1f * u, tapa.right + 1f * u, pie.bottom)
    val curva = Path().apply {
        moveTo(tapa.left + 2.4f * u, tapa.bottom); cubicTo(tapa.left - 0.6f * u, tapa.bottom, tapa.left - 0.6f * u, pie.bottom, tapa.left + 2.4f * u, pie.bottom); close()
    }
    val salpicado: Path = puntosLibretaVapor(List(7) { k -> Offset(pie.left + 2f * u + (pie.width - 4f * u) * azar(8501, k), pie.top + 0.6f * u + (pie.height - 2.2f * u) * azar(8502, k)) }, 0.4f * u)
    /** La sombra: la tapa y el pie, corridos abajo a la derecha, en dos pasos (blanda, solo de ese lado). */
    val sombra1 = Rect(tapa.left + 1f * u, tapa.top + 1.3f * u, tapa.right + 2f * u, pie.bottom + 1.3f * u)
    val sombra2 = Rect(tapa.left + 2f * u, tapa.top + 2.6f * u, tapa.right + 3f * u, pie.bottom + 2.6f * u)

    /** El lomo de becerro a la izquierda, su arista con luz y el filete en seco. */
    val lomo = Rect(tapa.left, tapa.top, tapa.left + 4.5f * u, tapa.bottom)
    val arista = Offset(lomo.left + 1f * u, lomo.top) to Offset(lomo.left + 1f * u, lomo.bottom)
    val filete = Offset(lomo.right, lomo.top) to Offset(lomo.right, lomo.bottom)
    /** La luz de la tela: de arriba a la izquierda hacia la sombra con color abajo a la derecha. */
    val luzTela: Brush = Brush.linearGradient(listOf(Color(0x24FFF1D2), Color.Transparent, Color(0x302A2436)), tapa.topLeft, tapa.bottomRight)
    val filo = Offset(tapa.left, tapa.top + 0.4f * u) to Offset(tapa.right, tapa.top + 0.4f * u)
    /** La cantonera de latón, abajo a la derecha, y su remache. */
    val cantonera: Path = poligonoLibretaVapor(tapa.right - 7f * u, tapa.bottom + 0.6f * u, tapa.right + 0.6f * u, tapa.bottom + 0.6f * u, tapa.right + 0.6f * u, tapa.bottom - 7f * u)
    val remache = Offset(tapa.right - 2f * u, tapa.bottom - 2f * u)

    /** El marco de latón de la cartulina (deja ver más de un tercio de la pestaña en tela) y la cartulina. */
    val marco = Rect((lomo.right + tapa.right) / 2f - 10.5f * u, tapa.top + 5f * u, (lomo.right + tapa.right) / 2f + 10.5f * u, tapa.top + 31f * u)
    val cartulina = Rect(marco.left + 1.3f * u, marco.top + 1.8f * u, marco.right - 1.3f * u, marco.bottom - 1.3f * u)
    val cajaSemana = Rect(cartulina.left, cartulina.top + 0.2f * u, cartulina.right, cartulina.top + 6.8f * u)
    val raya = Offset(cartulina.left + 3.5f * u, cartulina.top + 7.2f * u) to Offset(cartulina.right - 3.5f * u, cartulina.top + 7.4f * u)
    val cajaDia = Rect(cartulina.left - 1.5f * u, cartulina.top + 7.6f * u, cartulina.right + 1.5f * u, cartulina.bottom)
    val trazo = Stroke(0.6f * u)

    /** Sin ánimo: la etiqueta de cartulina suelta, de esquinas cortadas, con su ojal reforzado arriba y el bramante. */
    private val e = Rect(7f * u, 9f * u, w - 7f * u, h - 5f * u)
    private val corte = 5f * u
    val etiqueta: Path = poligonoLibretaVapor(e.left + corte, e.top, e.right - corte, e.top, e.right, e.top + corte, e.right, e.bottom, e.left, e.bottom, e.left, e.top + corte)
    val sombraEtiqueta = Path().apply { addPath(etiqueta, Offset(1.1f * u, 1.5f * u)) }
    val ojal = Offset(e.center.x, e.top + 4.5f * u)
    val rOjal = 2.6f * u
    val bramante = Path().apply {
        moveTo(ojal.x, ojal.y)
        cubicTo(ojal.x - 3f * u, ojal.y - 6f * u, ojal.x - 9f * u, 2f * u, ojal.x - 12f * u, 1f * u)
        moveTo(ojal.x, ojal.y)
        cubicTo(ojal.x + 2f * u, ojal.y - 5f * u, ojal.x + 6f * u, 3f * u, ojal.x + 11f * u, 0.5f * u)
    }
    val trazoBramante = Stroke(0.9f * u)
    val cajaSemanaSuelta = Rect(e.left, ojal.y + 3f * u, e.right, ojal.y + 10f * u)
    val cajaDiaSuelta = Rect(e.left - 1f * u, ojal.y + 10f * u, e.right + 1f * u, e.bottom - 2f * u)
    val luzEtiqueta: Brush = Brush.linearGradient(listOf(Color(0x30FFF1D2), Color.Transparent, Color(0x182A2436)), e.topLeft, e.bottomRight)
}

/**
 * El índice de la libreta de Vapor. Cada día con ánimo, un cuadernito de la misma media pasta que el cuaderno de patentes,
 * tumbado: la tela del color del ánimo (los tintes del cuero de la biblioteca: granate, teja, crema, cardenillo y verde hondo; más
 * de un tercio de la pestaña), el lomo de becerro con su filete, la cantonera de latón, el grueso por el pie con el canto
 * salpicado de rojo y la cartulina en su marco de latón, con la letra de la semana y el día en tinta. Sin ánimo no hay cuaderno:
 * la etiqueta de cartulina suelta, de esquinas cortadas, con su ojal reforzado y el bramante (lo dice la forma: sin tapa ni
 * lomo). De noche cada cosa guarda su color, apenas hundida, y el ánimo se lee igual. El rótulo del mes es el de [EstanteVapor]
 * (la placa de latón en la viga de hierro remachada).
 */
internal object IndiceLibretaVapor {
    private var formas: FormasPestanaVapor? = null

    private fun formas(w: Float, h: Float, u: Float): FormasPestanaVapor =
        formas?.takeIf { it.w == w && it.h == h } ?: FormasPestanaVapor(w, h, u).also { formas = it }

    /** Los textos ya medidos, con su tinta: uno por modo; se vacían si cambian la escala o el tamaño. */
    private val medidas = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())
    private val claveMedidas = FloatArray(3)

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, tinta: Color, tam: Float, oscuro: Boolean, peso: FontWeight) {
        val k = claveMedidas
        if (k[0] != density || k[1] != fontScale || k[2] != size.width) { medidas.forEach { it.clear() }; k[0] = density; k[1] = fontScale; k[2] = size.width }
        val mapa = medidas[if (oscuro) 1 else 0]
        if (mapa.size > 160) mapa.clear()
        val clave = "$tam:${tinta.value}:${caja.width}:$texto"
        val capa = mapa[clave] ?: (capaEn(medidor, texto, caja, LetraExtra.caldera, tinta, tam, peso = peso, minimo = tam * 0.55f) ?: return)
            .also { mapa[clave] = it }
        drawText(capa, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    /** Los colores de cada modo (0 día, 1 noche): cada cosa guarda su color; de noche, apenas hundida en el azul de hollín. */
    private class Tintas(oscuro: Boolean) {
        private fun n(c: Color, f: Float) = if (oscuro) mezclaLibretaVapor(c, P.NOCHE, f) else c
        val becerro = n(P.BECERRO, 0.18f)
        val becerroLuz = n(P.BECERRO_LUZ, 0.2f).copy(alpha = 0.7f)
        val becerroOsc = n(P.BECERRO_OSC, 0.15f)
        val canto = n(P.CANTO, 0.2f)
        val salpicado = n(P.SALPICADO, 0.15f)
        val carton = n(P.TELA_OSC, 0.2f)
        val laton = n(P.LATON, 0.2f)
        val latonLuz = n(P.LATON_LUZ, 0.2f)
        val latonOsc = n(P.LATON_OSC, 0.2f)
        val cartulina = n(P.CARTULINA, 0.1f)
        val tinta = P.TINTA
        val bramante = n(Color(0xFFB59A6A), 0.2f)
        val sombra = if (oscuro) Color(0xFF07060A).copy(alpha = 0.34f) else P.SOMBRA.copy(alpha = 0.2f)
        val filo = if (oscuro) P.LLAMA.copy(alpha = 0.22f) else P.LUZ.copy(alpha = 0.45f)
        val oscuro = oscuro
    }

    private val tintas = arrayOf(Tintas(false), Tintas(true))

    /** La tela del ánimo: el tinte del cuero de la biblioteca en el mismo punto de la escala; de noche, apenas hundido. */
    private fun tela(t: Color, oscuro: Boolean): Color {
        val c = tinteVapor(tonoDeDiaVapor(t, oscuro)) ?: t
        return if (oscuro) mezclaLibretaVapor(c, P.NOCHE, 0.12f) else c
    }

    fun DrawScope.pestana(e: EstadoPestana, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val f = formas(w, h, u)
        val t = tintas[if (oscuro) 1 else 0]
        if (e.tono == null) { suelta(e, f, t, medidor); return }
        // La sombra blanda (dos pasos), el cartón de atrás, el canto de las hojas salpicado y la curva del lomo.
        drawRect(t.sombra, f.sombra1.topLeft, f.sombra1.size)
        drawRect(t.sombra, f.sombra2.topLeft, f.sombra2.size)
        drawRect(t.carton, f.carton.topLeft, f.carton.size)
        drawRect(t.canto, f.pie.topLeft, f.pie.size)
        drawPath(f.salpicado, t.salpicado)
        drawPath(f.curva, t.becerro)
        // La tapa de tela en el color del ánimo, con su luz, el lomo de becerro y la cantonera.
        drawRect(tela(e.tono, oscuro), f.tapa.topLeft, f.tapa.size)
        drawRect(f.luzTela, f.tapa.topLeft, f.tapa.size)
        drawRect(t.becerro, f.lomo.topLeft, f.lomo.size)
        drawLine(t.becerroLuz, f.arista.first, f.arista.second, 0.9f * u)
        drawLine(t.becerroOsc, f.filete.first, f.filete.second, 0.7f * u)
        drawLine(t.filo, f.filo.first, f.filo.second, 0.7f * u)
        drawPath(f.cantonera, t.laton)
        drawCircle(t.latonOsc, 0.7f * u, f.remache)
        // La cartulina en su marco de latón: la letra de la semana, la raya y el día.
        drawRect(t.laton, f.marco.topLeft, f.marco.size)
        drawRect(t.latonLuz, f.marco.topLeft, androidx.compose.ui.geometry.Size(f.marco.width, 0.7f * u))
        drawRect(t.cartulina, f.cartulina.topLeft, f.cartulina.size)
        texto(medidor, e.semana, f.cajaSemana, t.tinta, 7.5f, oscuro, FontWeight.Bold)
        drawLine(t.tinta.copy(alpha = 0.5f), f.raya.first, f.raya.second, 0.5f * u)
        texto(medidor, e.dia, f.cajaDia, t.tinta, 15f, oscuro, FontWeight.Bold)
    }

    /** Sin ánimo: la etiqueta de cartulina suelta, un poco ladeada, con su ojal reforzado de latón y el bramante. */
    private fun DrawScope.suelta(e: EstadoPestana, f: FormasPestanaVapor, t: Tintas, medidor: TextMeasurer) {
        val u = density
        rotate(-4f, Offset(f.w / 2f, f.h / 2f)) {
            drawPath(f.sombraEtiqueta, t.sombra)
            drawPath(f.etiqueta, t.cartulina)
            drawPath(f.etiqueta, f.luzEtiqueta)
            drawPath(f.bramante, t.bramante, style = f.trazoBramante)
            drawCircle(t.laton, f.rOjal, f.ojal)
            drawCircle(t.latonOsc, f.rOjal * 0.5f, f.ojal)
            texto(medidor, e.semana, f.cajaSemanaSuelta, t.tinta, 7.5f, t.oscuro, FontWeight.Bold)
            texto(medidor, e.dia, f.cajaDiaSuelta, t.tinta, 15f, t.oscuro, FontWeight.Bold)
        }
    }
}
