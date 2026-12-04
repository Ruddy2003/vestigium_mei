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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaRefugio as P
import io.github.ruddy2003.vestigium.ui.ideario.mezcla

/**
 * Los caminos de una pestaña, armados una vez por tamaño: el informe chico (la hoja con su cabecera y su pinza) y, sin ánimo, la
 * papeleta suelta con el borde de arriba rasgado por el trepado; lo impreso abajo, en los dos.
 */
private class FormasPestanaRefugio(val w: Float, val h: Float, u: Float) {
    val hoja = Rect(2.5f * u, 5f * u, w - 4.5f * u, h - 3.5f * u)
    /** La cabecera impresa del color del ánimo: algo más de un tercio de la pestaña. */
    val cabecera = Rect(hoja.left, hoja.top, hoja.right, hoja.top + 24f * u)
    /** La pinza chica de cromo, arriba en medio: la placa y la mordaza. */
    val placa = Rect(w / 2 - 1f * u - 7f * u, 1.5f * u, w / 2 - 1f * u + 7f * u, 6.5f * u)
    val mordaza = Rect(w / 2 - 1f * u - 9.5f * u, 5.5f * u, w / 2 - 1f * u + 9.5f * u, 10f * u)
    /** Sin ánimo: la papeleta, con los dientes del trepado arriba. */
    val suelta: Path
    val sueltaRect = Rect(3f * u, 7f * u, w - 5f * u, h - 3.5f * u)
    /** Lo impreso: el renglón de abajo (en los dos) y, en la papeleta, el de arriba. */
    val impreso = Path()
    val impresoSuelta = Path()
    /** Dónde van el día y la letra de la semana, en el papel. */
    val cajaDia: Rect
    val cajaSemana: Rect
    val cajaDiaSuelta: Rect
    val cajaSemanaSuelta: Rect

    init {
        val r = sueltaRect
        suelta = Path().apply {
            moveTo(r.left, r.bottom); lineTo(r.left, r.top)
            val dientes = 7
            val paso = r.width / dientes
            for (k in 0 until dientes) {
                val x0 = r.left + k * paso
                // Cada diente: el puente de papel que quedó y la mella del agujero del trepado.
                lineTo(x0 + paso * 0.3f, r.top - 0.6f * u)
                quadraticTo(x0 + paso * 0.62f, r.top + 2.2f * u, x0 + paso, r.top + (if (k % 2 == 0) 0.4f else -0.3f) * u)
            }
            lineTo(r.right, r.bottom); close()
        }
        val base = hoja.bottom - 4f * u
        impreso.addRect(Rect(hoja.left + 3f * u, base, hoja.right - 3f * u, base + 0.5f * u))
        cajaDia = Rect(hoja.left + 1f * u, cabecera.bottom + 0.5f * u, hoja.right - 10f * u, base - 0.5f * u)
        cajaSemana = Rect(hoja.right - 11f * u, cabecera.bottom + 2f * u, hoja.right - 1.5f * u, base - 2f * u)
        cajaDiaSuelta = Rect(r.left + 1f * u, r.top + 6f * u, r.right - 10f * u, base - 0.5f * u)
        cajaSemanaSuelta = Rect(r.right - 11f * u, r.top + 8f * u, r.right - 1.5f * u, base - 2f * u)
        impresoSuelta.addRect(Rect(hoja.left + 3f * u, base, hoja.right - 3f * u, base + 0.5f * u))
        impresoSuelta.addRect(Rect(r.left + 3f * u, r.top + 4.5f * u, r.right - 3f * u, r.top + 4.9f * u))
    }
}

/**
 * El índice de la libreta de Refugio: cada día, un informe chico del papel crema de la carpeta, mordido arriba por una pinza chica
 * de cromo, con la cabecera impresa del color del ánimo (el vinilo de la época: coral, mantequilla, verde azulado; algo más de un
 * tercio de la pestaña, sin tinta encima) y, en el papel, el día grande y la letra de la semana a máquina. Sin ánimo no hay
 * cabecera ni pinza: la papeleta suelta, con el borde de arriba rasgado por el trepado (lo dice la forma, no solo el color).
 */
internal object IndiceLibretaRefugio {
    private var formas: FormasPestanaRefugio? = null

    private fun formas(w: Float, h: Float, u: Float): FormasPestanaRefugio =
        formas?.takeIf { it.w == w && it.h == h } ?: FormasPestanaRefugio(w, h, u).also { formas = it }

    /** Los textos ya medidos, con su tinta: uno por modo; se vacían si cambian la escala o el tamaño de la pestaña. */
    private val medidas = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())
    private val claveMedidas = FloatArray(3)

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, letra: FontFamily, tinta: Color, tam: Float, oscuro: Boolean) {
        val k = claveMedidas
        val ancho = formas?.w ?: 0f
        if (k[0] != density || k[1] != fontScale || k[2] != ancho) { medidas.forEach { it.clear() }; k[0] = density; k[1] = fontScale; k[2] = ancho }
        val mapa = medidas[if (oscuro) 1 else 0]
        val clave = "$tam:${tinta.value}:$texto"
        val capa = mapa[clave] ?: (capaEn(medidor, texto, caja, letra, tinta, tam, peso = FontWeight.Normal, minimo = tam * 0.55f) ?: return).also { mapa[clave] = it }
        drawText(capa, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    /** El papel y el vinilo en oscuro: hundidos hacia el verde negro azulado del refugio, sin dejar de leerse. */
    private fun hondo(c: Color, oscuro: Boolean, f: Float) = if (oscuro) mezcla(c, P.NOCHE, f) else c

    private val PAPEL = Color(0xFFF1E8CF)
    private val SOMBRA = Color(0xFF1E3230).copy(alpha = 0.32f)
    private val SOMBRA_OSC = Color(0xFF020605).copy(alpha = 0.6f)

    fun DrawScope.pestana(e: EstadoPestana, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val f = formas(w, h, u)
        val sombra = if (oscuro) SOMBRA_OSC else SOMBRA
        val papel = hondo(PAPEL, oscuro, 0.26f)
        val tinta = if (oscuro) Color(0xFF0E1411) else P.TINTA
        val impreso = hondo(CarpetaLibretaRefugio.CABECERA, oscuro, 0.2f).copy(alpha = 0.55f)
        val tono = tonoDeDiaRefugio(e.tono, oscuro)
        if (tono != null) {
            val vinilo = hondo(materialDelAnimoRefugio(tono, P.VINILOS), oscuro, 0.22f)
            val c = f.cabecera
            // La sombra, la hoja, la cabecera del ánimo con su luz arriba y su pie, lo impreso y el canto de luz.
            translate(1.2f * u, 1.6f * u) { drawRect(sombra, f.hoja.topLeft, f.hoja.size) }
            drawRect(papel, f.hoja.topLeft, f.hoja.size)
            drawRect(vinilo, c.topLeft, c.size)
            drawRect(mezcla(vinilo, Color.White, 0.18f), Offset(c.left, c.top), Size(c.width, 1.2f * u))
            drawRect(mezcla(vinilo, Color.Black, 0.22f), Offset(c.left, c.bottom - 1.6f * u), Size(c.width, 1.6f * u))
            drawPath(f.impreso, impreso)
            drawRect(mezcla(papel, Color.Black, 0.12f), Offset(f.hoja.right - 0.8f * u, c.bottom), Size(0.8f * u, f.hoja.bottom - c.bottom))
            // La pinza chica: su sombra en la cabecera, la placa y la mordaza de cromo con su labio claro.
            val cromo = hondo(P.CROMO, oscuro, 0.3f); val cromoOsc = hondo(P.CROMO_OSC, oscuro, 0.2f)
            drawRoundRect(sombra, f.mordaza.topLeft + Offset(0.8f * u, 1.4f * u), f.mordaza.size, CornerRadius(1.5f * u))
            drawRoundRect(cromoOsc, f.placa.topLeft, f.placa.size, CornerRadius(1.5f * u))
            drawRoundRect(cromoOsc, f.mordaza.topLeft, f.mordaza.size, CornerRadius(1.5f * u))
            drawRoundRect(cromo, f.mordaza.topLeft + Offset(0.6f * u, 0.5f * u), Size(f.mordaza.width - 1.2f * u, f.mordaza.height - 1.6f * u), CornerRadius(1.2f * u))
            drawRect(hondo(P.CROMO_LUZ, oscuro, 0.3f), Offset(f.mordaza.left + 1f * u, f.mordaza.bottom - 1.6f * u), Size(f.mordaza.width - 2f * u, 0.7f * u))
            texto(medidor, e.semana, f.cajaSemana, P.LETRA, tinta.copy(alpha = 0.85f), 12f, oscuro)
            texto(medidor, e.dia, f.cajaDia, P.LETRA, tinta, 21f, oscuro)
        } else {
            // Sin ánimo: la papeleta suelta, más pálida, con la mella del trepado arriba.
            val palido = mezcla(papel, hondo(P.CREMA_OSC, oscuro, 0.26f), 0.3f)
            translate(1.2f * u, 1.6f * u) { drawPath(f.suelta, sombra) }
            drawPath(f.suelta, palido)
            drawPath(f.suelta, P.TINTA.copy(alpha = 0.16f), style = Stroke(0.6f * u))
            drawPath(f.impresoSuelta, impreso)
            texto(medidor, e.semana, f.cajaSemanaSuelta, P.LETRA, tinta.copy(alpha = 0.8f), 12f, oscuro)
            texto(medidor, e.dia, f.cajaDiaSuelta, P.LETRA, tinta, 21f, oscuro)
        }
    }
}
