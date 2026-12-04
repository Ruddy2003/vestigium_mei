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
import io.github.ruddy2003.vestigium.ui.TemaId
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaLab as P
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.juegoTonos
import kotlin.math.pow

/**
 * Los caminos de una pestaña del índice de Laboratorio, armados una vez por tamaño: la hoja cuadriculada con su reja y, arriba, la
 * pestaña de índice de plástico (algo más de un tercio del alto); sin ánimo, la hoja más corta, sin pestaña y con la esquina
 * doblada.
 */
private class FormasPestanaLab(val w: Float, val h: Float, u: Float) {
    val hoja = Rect(2.5f * u, 12f * u, w - 4.5f * u, h - 3f * u)
    /** La pestaña de plástico del color del ánimo: de arriba hasta un poco dentro de la hoja (algo más de un tercio de la pestaña). */
    val plasticoRect = Rect(3f * u, 1f * u, w - 5f * u, 24.5f * u)
    val plastico = Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(plasticoRect, CornerRadius(4f * u, 4f * u))) }
    /** El ojal reforzado de la pestaña (el agujero por donde se archiva) y su aro. */
    val ojal = Offset(8.5f * u, 7f * u)
    /** Sin ánimo: la hoja más corta con la esquina de arriba a la derecha doblada hacia delante. */
    val corta: Path
    val doblez: Path
    val cortaRect = Rect(2.5f * u, 19f * u, w - 4.5f * u, h - 3f * u)
    /** La reja de la hoja (cada 3.2), en las dos. */
    val reja = Path()
    val rejaCorta = Path()
    val cajaDia: Rect
    val cajaSemana: Rect
    val cajaDiaCorta: Rect
    val cajaSemanaCorta: Rect

    init {
        val r = cortaRect
        val e = 9f * u
        corta = Path().apply {
            moveTo(r.left, r.top); lineTo(r.right - e, r.top); lineTo(r.right, r.top + e); lineTo(r.right, r.bottom); lineTo(r.left, r.bottom); close()
        }
        doblez = Path().apply { moveTo(r.right - e, r.top); lineTo(r.right, r.top + e); lineTo(r.right - e + 1f * u, r.top + e + 0.6f * u); close() }
        fun rejaEn(p: Path, q: Rect) {
            var x = q.left + 3.2f * u
            while (x < q.right - 0.5f * u) { p.moveTo(x, q.top + 0.5f * u); p.lineTo(x, q.bottom - 0.5f * u); x += 3.2f * u }
            var y = q.top + 3.2f * u
            while (y < q.bottom - 0.5f * u) { p.moveTo(q.left + 0.5f * u, y); p.lineTo(q.right - 0.5f * u, y); y += 3.2f * u }
        }
        rejaEn(reja, hoja)
        rejaEn(rejaCorta, Rect(r.left, r.top, r.right - e, r.bottom))
        cajaDia = Rect(hoja.left + 0.5f * u, 25f * u, hoja.right - 9f * u, hoja.bottom - 0.5f * u)
        cajaSemana = Rect(hoja.right - 10f * u, 25.5f * u, hoja.right - 0.5f * u, 38f * u)
        cajaDiaCorta = Rect(r.left + 0.5f * u, r.top + 6f * u, r.right - 9f * u, r.bottom - 0.5f * u)
        cajaSemanaCorta = Rect(r.right - 10f * u, r.top + 10f * u, r.right - 0.5f * u, r.top + 22.5f * u)
    }
}

/**
 * El índice de la libreta de Laboratorio: cada día, una hoja del mismo cuaderno, cuadriculada, con arriba la pestaña de índice de
 * plástico del color del ánimo (más de un tercio de la pestaña, con su ojal y su brillo) y, en el papel, el día grande y la letra
 * de la semana. Sin ánimo no hay pestaña: la hoja es más corta y tiene la esquina doblada (lo dice la forma, no solo el color).
 * De noche el papel se apaga hacia el azul petróleo sin dejar de leerse, y el plástico conserva su color de día.
 */
internal object IndiceLibretaLab {
    private var formas: FormasPestanaLab? = null

    private fun formas(w: Float, h: Float, u: Float): FormasPestanaLab =
        formas?.takeIf { it.w == w && it.h == h } ?: FormasPestanaLab(w, h, u).also { formas = it }

    /** Los textos ya medidos, con su tinta: uno por modo; se vacían si cambian la escala o el tamaño de la pestaña. */
    private val medidas = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())
    private val claveMedidas = FloatArray(3)

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, tinta: Color, tam: Float, peso: FontWeight, oscuro: Boolean) {
        val k = claveMedidas
        val ancho = formas?.w ?: 0f
        if (k[0] != density || k[1] != fontScale || k[2] != ancho) { medidas.forEach { it.clear() }; k[0] = density; k[1] = fontScale; k[2] = ancho }
        val mapa = medidas[if (oscuro) 1 else 0]
        val clave = "$tam:${caja.top.toInt()}:${tinta.value}:$texto"
        val capa = mapa[clave] ?: (capaEn(medidor, texto, caja, P.LETRA, tinta, tam, peso = peso, minimo = tam * 0.55f) ?: return).also { mapa[clave] = it }
        drawText(capa, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    private val SOMBRA = Color(0xFF2A2436).copy(alpha = 0.3f)
    private val SOMBRA_OSC = Color(0xFF02080A).copy(alpha = 0.6f)

    fun DrawScope.pestana(e: EstadoPestana, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val f = formas(w, h, u)
        val sombra = if (oscuro) SOMBRA_OSC else SOMBRA
        val papel = if (oscuro) mezcla(P.PAPEL, P.NOCHE, 0.3f) else P.PAPEL
        val reja = if (oscuro) mezcla(P.CIAN_CLARO, P.NOCHE, 0.3f).copy(alpha = 0.55f) else P.CIAN_CLARO.copy(alpha = 0.6f)
        val tinta = if (oscuro) Color(0xFF0A1218) else P.TINTA
        val tono = tonoDeDiaLab(e.tono, oscuro)
        if (tono != null) {
            val plastico = materialDelAnimoLab(tono).let { if (oscuro) mezcla(it, P.NOCHE, 0.14f) else it }
            val r = f.plasticoRect
            // La sombra, la hoja con su reja y su canto, y encima la pestaña de plástico: su cuerpo, el brillo, el pie y el ojal.
            translate(1.2f * u, 1.6f * u) { drawRect(sombra, f.hoja.topLeft, f.hoja.size) }
            drawRect(papel, f.hoja.topLeft, f.hoja.size)
            drawPath(f.reja, reja, style = Stroke(0.4f * u))
            drawRect(mezcla(papel, P.JUNTA, 0.5f), Offset(f.hoja.right - 0.8f * u, f.hoja.top), Size(0.8f * u, f.hoja.height))
            translate(0.8f * u, 1.3f * u) { drawPath(f.plastico, sombra) }
            drawPath(f.plastico, plastico)
            drawRoundRect(mezcla(plastico, Color.White, 0.32f), Offset(r.left + 1.5f * u, r.top + 1.2f * u), Size(r.width - 3f * u, 2.2f * u), CornerRadius(1.1f * u))
            drawRect(mezcla(plastico, Color.Black, 0.2f), Offset(r.left, r.bottom - 2f * u), Size(r.width, 2f * u))
            drawRect(mezcla(plastico, Color.Black, 0.12f), Offset(r.right - 1.2f * u, r.top + 3f * u), Size(1.2f * u, r.height - 5f * u))
            drawCircle(mezcla(plastico, Color.White, 0.5f), 3.2f * u, f.ojal)
            drawCircle(papel, 1.9f * u, f.ojal)
            texto(medidor, e.semana, f.cajaSemana, tinta.copy(alpha = 0.85f), 11.5f, FontWeight.Medium, oscuro)
            texto(medidor, e.dia, f.cajaDia, tinta, 20f, FontWeight.Medium, oscuro)
        } else {
            // Sin ánimo: la hoja más corta, sin pestaña, con la esquina doblada hacia delante.
            translate(1.2f * u, 1.6f * u) { drawPath(f.corta, sombra) }
            drawPath(f.corta, papel)
            drawPath(f.rejaCorta, reja, style = Stroke(0.4f * u))
            drawPath(f.doblez, mezcla(papel, P.JUNTA, 0.55f))
            drawPath(f.doblez, tinta.copy(alpha = 0.25f), style = Stroke(0.5f * u))
            texto(medidor, e.semana, f.cajaSemanaCorta, tinta.copy(alpha = 0.85f), 11.5f, FontWeight.Medium, oscuro)
            texto(medidor, e.dia, f.cajaDiaCorta, tinta, 20f, FontWeight.Medium, oscuro)
        }
    }
}

// ---------------------------------------------------------------- el ánimo

/** Las escalas del ánimo de Laboratorio, la de día y la de noche (bajo, medio, alto). */
private val TONOS_LAB: Pair<List<Color>, List<Color>> by lazy { juegoTonos(TemaId.LABORATORIO, false) to juegoTonos(TemaId.LABORATORIO, true) }

/** Los plásticos del ánimo (de lo malo a lo bueno): el rosa de las pestañas, el gris perla del plástico neutro y el cian. */
private val PLASTICOS_ANIMO = listOf(Color(0xFFD24A72), Color(0xFFB9B6C0), Color(0xFF1298AC))

/** Dónde cae [t] en la escala [escala] (bajo, medio, alto): de 0 a 1 a lo largo de ella, o null si no está en ella. */
private fun enEscalaLab(t: Color, escala: List<Color>): Float? {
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
 * El color del ánimo tal como es de día. En el modo oscuro la escala del tema cambia (el ánimo de en medio pasa de casi blanco a
 * casi negro); aquí la pestaña es un plástico del laboratorio y conserva su color: se ubica el color en la escala de noche y se
 * toma el mismo punto en la de día. Si no está, queda igual.
 */
internal fun tonoDeDiaLab(t: Color?, oscuro: Boolean): Color? {
    if (t == null || !oscuro) return t
    val (dia, noche) = TONOS_LAB
    val x = enEscalaLab(t, noche) ?: return t
    return if (x < 0.5f) mezcla(dia[0], dia[1], x * 2) else mezcla(dia[1], dia[2], (x - 0.5f) * 2)
}

/**
 * El plástico del ánimo: se ubica el color (de día) en la escala del tema y se toma el mismo punto en los plásticos de la pestaña;
 * el ánimo de en medio, casi blanco en la escala, es aquí un gris azulado que se distingue del papel. Si no está, queda igual.
 */
internal fun materialDelAnimoLab(t: Color): Color {
    val x = enEscalaLab(t, TONOS_LAB.first) ?: return t
    val m = PLASTICOS_ANIMO
    // Lejos del medio el color llega pronto: un ánimo algo bajo ya es rosa y uno algo alto ya es cian, y se ven en la reja del mes.
    val k = (kotlin.math.abs(x - 0.5f) * 2f).pow(0.6f)
    return mezcla(m[1], if (x < 0.5f) m[0] else m[2], k)
}
