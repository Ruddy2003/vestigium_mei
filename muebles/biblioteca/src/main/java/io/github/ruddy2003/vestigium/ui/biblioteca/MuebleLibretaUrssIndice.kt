package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaUrss as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla

/**
 * Los caminos y pinceles de una pestaña, armados una vez por tamaño: la тетрадка (el cuaderno delgado de tapa de papel, con el
 * canto de las hojas que asoma, el doblez del lomo y sus dos grapas, y la etiqueta) y, sin ánimo, la hoja de cuadritos arrancada,
 * con el borde rasgado del lado del doblez y los agujeros de las grapas.
 */
private class FormasPestanaUrss(val w: Float, val h: Float, u: Float) {
    val cuerpo = Rect(3f * u, 4.5f * u, w - 4.5f * u, h - 3.5f * u)
    /** La luz de la tapa: clara arriba a la izquierda y honda abajo (solo blanco y negro con transparencia, sobre cualquier color). */
    val luz: Brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.16f), Color.Transparent, Color.Black.copy(alpha = 0.18f)),
        Offset(cuerpo.left, cuerpo.top), Offset(cuerpo.right, cuerpo.bottom))
    val etiqueta = Rect(cuerpo.left + 7f * u, 20f * u, cuerpo.right - 3.5f * u, 45f * u)
    val cajaDia = Rect(etiqueta.left + 1f * u, etiqueta.top + 1.5f * u, etiqueta.right - 1f * u, etiqueta.bottom - 1f * u)
    val cajaSemana = Rect(cuerpo.left + 6f * u, cuerpo.top + 2f * u, cuerpo.right - 2f * u, etiqueta.top - 1.5f * u)
    /** Las dos grapas, en el doblez. */
    val grapas = Path().apply {
        listOf(0.28f, 0.72f).forEach { f -> addRect(Rect(cuerpo.left + 0.9f * u, cuerpo.top + cuerpo.height * f - 3f * u, cuerpo.left + 2.1f * u, cuerpo.top + cuerpo.height * f + 3f * u)) }
    }
    /** Sin ánimo: la hoja suelta, rasgada a la izquierda (donde estaba el doblez), y los agujeritos de las grapas. */
    val hoja: Path = Path().apply {
        val l = 3.5f * u; val r = w - 4f * u; val t = 3f * u; val b = h - 3f * u
        moveTo(l + 1f * u, t); lineTo(r, t); lineTo(r, b); lineTo(l + 1f * u, b)
        val n = 14
        for (j in n - 1 downTo 1) lineTo(l + (if (j % 2 == 0) 0f else 1.6f * u) + azar(7980, j) * 1.2f * u, t + (b - t) * j / n)
        close()
    }
    val hojaCaja = Rect(3.5f * u, 3f * u, w - 4f * u, h - 3f * u)
    val agujeros = Path().apply {
        listOf(0.28f, 0.72f).forEach { f -> addOval(Rect(5.6f * u, hojaCaja.top + hojaCaja.height * f - 2.6f * u, 6.8f * u, hojaCaja.top + hojaCaja.height * f + 2.6f * u)) }
    }
    val margen = hojaCaja.right - 6f * u
    val cajaDiaHoja = Rect(7f * u, 16f * u, margen - 1f * u, 44f * u)
    val cajaSemanaHoja = Rect(7f * u, 4f * u, margen - 1f * u, 15f * u)
}

/**
 * El índice de la libreta de Soviético. Cada día, una тетрадка: el cuaderno escolar delgado de tapa de papel del color del ánimo
 * (los papeles de cartel de la escala del tema: rojo, coral, crudo, topo, negro; la tapa es casi toda la pestaña), con el canto de
 * las hojas que asoma, el doblez del lomo con sus dos grapas, la letra de la semana arriba y el día en la etiqueta de cartulina.
 * Sin ánimo no hay tapa: la hoja de cuadritos arrancada, con el borde rasgado, los agujeros de las grapas y el margen rojo (lo dice
 * la forma, no solo el color). El rótulo del mes: la tarjeta en su portaetiquetas de latón (el de los cajones del fichero del
 * Ideario), atornillado en un listón de roble.
 */
internal object IndiceLibretaUrss {
    private var formas: FormasPestanaUrss? = null

    private fun formas(w: Float, h: Float, u: Float): FormasPestanaUrss =
        formas?.takeIf { it.w == w && it.h == h } ?: FormasPestanaUrss(w, h, u).also { formas = it }

    /** Los textos ya medidos, con su tinta: uno por modo; se vacían si cambian la escala o el tamaño. */
    private val medidas = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())
    private val claveMedidas = FloatArray(3)

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, letra: FontFamily, tinta: Color, tam: Float, peso: FontWeight, oscuro: Boolean, espaciado: Float = 0f) {
        val k = claveMedidas
        if (k[0] != density || k[1] != fontScale || k[2] != size.width) { medidas.forEach { it.clear() }; k[0] = density; k[1] = fontScale; k[2] = size.width }
        val mapa = medidas[if (oscuro) 1 else 0]
        if (mapa.size > 160) mapa.clear()
        val clave = "$tam:${tinta.value}:${caja.width}:$texto"
        val capa = mapa[clave] ?: (capaEn(medidor, texto, caja, letra, tinta, tam, peso = peso, espaciado = espaciado, minimo = tam * 0.55f) ?: return).also { mapa[clave] = it }
        drawText(capa, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    /** El papel y el cartón de noche: hundidos hacia el azul verdoso del cuarto, sin dejar de leerse. */
    private fun hondo(c: Color, oscuro: Boolean, f: Float = 0.3f) = if (oscuro) mezcla(c, P.NOCHE_CUERPO, f) else c

    private val HOJA = Color(0xFFF1ECDD)
    private val CARTULINA = Color(0xFFEDE3C8)
    private val TINTA = Color(0xFF221C2E)
    private val VIOLETA = Color(0xFF3E2C80)
    private val CLARA = Color(0xFFF3ECD8)
    private val SOMBRA = Color(0xFF2A2A22).copy(alpha = 0.3f)
    private val SOMBRA_NOCHE = Color(0xFF020708).copy(alpha = 0.55f)

    fun DrawScope.pestana(e: EstadoPestana, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val f = formas(w, h, u)
        val sombra = if (oscuro) SOMBRA_NOCHE else SOMBRA
        val tono = tonoDeDiaUrss(e.tono, oscuro)
        if (tono != null) {
            val c = f.cuerpo
            val tapa = hondo(materialDelAnimoUrss(tono, P.PAPELES), oscuro, 0.2f)
            val hoja = hondo(HOJA, oscuro, 0.28f)
            // La sombra, el canto de las hojas que asoma abajo y a la derecha, la tapa con su luz.
            drawRect(sombra, Offset(c.left + 1.4f * u, c.top + 2f * u), Size(c.width + 1.2f * u, c.height + 1.2f * u))
            drawRect(hoja, Offset(c.left + 1.2f * u, c.top + 1.2f * u), c.size)
            drawRect(tapa, c.topLeft, c.size)
            drawRect(f.luz, c.topLeft, c.size)
            // El doblez del lomo, con su filo, y las dos grapas.
            drawLine(mezcla(tapa, Color.Black, 0.3f), Offset(c.left + 3f * u, c.top), Offset(c.left + 3f * u, c.bottom), 0.8f * u)
            drawLine(mezcla(tapa, Color.White, 0.3f), Offset(c.left + 3.8f * u, c.top), Offset(c.left + 3.8f * u, c.bottom), 0.5f * u)
            drawPath(f.grapas, hondo(P.METAL, oscuro, 0.25f))
            // La etiqueta de cartulina con su marco y el día; la letra de la semana, en la tapa.
            val et = f.etiqueta
            drawRect(hondo(CARTULINA, oscuro, 0.2f), et.topLeft, et.size)
            drawRect(TINTA.copy(alpha = 0.6f), et.topLeft + Offset(1.2f * u, 1.2f * u), Size(et.width - 2.4f * u, et.height - 2.4f * u), style = Stroke(0.6f * u))
            texto(medidor, e.semana, f.cajaSemana, P.LETRA, tintaSobre(tapa), 8.5f, FontWeight.Normal, oscuro)
            texto(medidor, e.dia, f.cajaDia, P.LETRA, VIOLETA, 17f, FontWeight.Normal, oscuro)
        } else {
            // Sin ánimo: la hoja de cuadritos arrancada (el borde rasgado, los agujeros de las grapas) con su margen rojo.
            val hoja = hondo(HOJA, oscuro, 0.24f)
            translate(1.2f * u, 1.6f * u) { drawPath(f.hoja, sombra) }
            drawPath(f.hoja, hoja)
            drawRect(TexturasLibretaUrss.cuadricula(u, 4f), f.hojaCaja.topLeft, f.hojaCaja.size)
            drawLine(hondo(P.ROJO, oscuro, 0.15f), Offset(f.margen, f.hojaCaja.top), Offset(f.margen, f.hojaCaja.bottom), 0.9f * u)
            drawPath(f.agujeros, hondo(P.NOCHE_CUERPO, false).copy(alpha = 0.55f))
            texto(medidor, e.semana, f.cajaSemanaHoja, P.LETRA, TINTA.copy(alpha = 0.75f), 8.5f, FontWeight.Normal, oscuro)
            texto(medidor, e.dia, f.cajaDiaHoja, P.LETRA, VIOLETA, 18f, FontWeight.Normal, oscuro)
        }
    }

    /** La tinta de la letra de la semana sobre la tapa: la clara o la oscura, la que más se lea sobre ese color. */
    private fun tintaSobre(c: Color): Color {
        val l = luminanciaUrss(c)
        val conClara = (luminanciaUrss(CLARA) + 0.05f) / (l + 0.05f)
        val conOscura = (l + 0.05f) / (luminanciaUrss(TINTA) + 0.05f)
        return if (conClara >= conOscura) CLARA else TINTA
    }

    // ---------------------------------------------------------------- el rótulo del mes

    /** La medida del texto del mes y el ancho de su tarjeta, por modo (el texto cambia pocas veces). */
    private val rotulos = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())

    fun DrawScope.rotuloMes(texto: String, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val a = AireUrss(oscuro, false)
        fun c(x: Color, x0: Float) = if (oscuro) mezcla(a.hundido(x), x, 0.42f + 0.12f * (1f - x0 / w)) else mezcla(x, P.DIA, 0.12f * (1f - x0 / w))
        // El listón de roble, con su canto de arriba, la veta y la sombra en la pared.
        val l = Rect(0f, 8f * u, w, h - 5f * u)
        drawRect(if (oscuro) a.sombra(0.6f) else SOMBRA, Offset(0f, l.bottom), Size(w, 3f * u))
        drawRect(Brush.horizontalGradient(listOf(c(P.ROBLE_LUZ, 0f), c(P.ROBLE, w * 0.5f), c(P.ROBLE, w)), 0f, w), l.topLeft, l.size)
        drawRect(TexturasUrss.vetaH(u), l.topLeft, l.size, alpha = 0.5f)
        drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = if (oscuro) 0.08f else 0.2f), Color.Transparent, Color.Black.copy(alpha = 0.22f)), l.top, l.bottom), l.topLeft, l.size)
        drawLine(Color.White.copy(alpha = if (oscuro) 0.12f else 0.3f), Offset(0f, l.top + 0.6f * u), Offset(w, l.top + 0.6f * u), 0.9f * u)
        // La tarjeta en su portaetiquetas de latón, del ancho del texto.
        val mapa = rotulos[if (oscuro) 1 else 0]
        if (mapa.size > 24) mapa.clear()
        val tinta = TINTA
        // El mes sin repetir el año, como la tarjeta del estante: «СЕНТЯБРЬ · septiembre de 2026».
        val mes = ObraEstanteUrss.sinAnioRepetido(texto)
        val clave = "$w:$density:$fontScale:$mes"
        val maxAncho = w - 48f * u
        val capa = mapa[clave] ?: (capaEn(medidor, mes, Rect(0f, 0f, maxAncho, 16f * u), P.LETRA, tinta, 12.5f, espaciado = 0.4f, minimo = 7f) ?: return).also { mapa[clave] = it }
        val an = minOf(w - 24f * u, capa.size.width + 26f * u)
        val pe = Rect(w / 2f - an / 2f, 4f * u, w / 2f + an / 2f, h - 3f * u)
        drawRect(if (oscuro) a.sombra(0.5f) else SOMBRA, pe.topLeft + Offset(1.2f * u, 1.6f * u), pe.size)
        drawRoundRect(Brush.verticalGradient(listOf(c(mezcla(P.LATON, Color.White, 0.25f), pe.left), c(P.LATON, pe.center.x), c(P.LATON_OSC, pe.right)), pe.top, pe.bottom), pe.topLeft, pe.size, CornerRadius(2f * u))
        val tj = Rect(pe.left + 9f * u, pe.top + 3f * u, pe.right - 9f * u, pe.bottom - 3f * u)
        drawRect(hondo(CARTULINA, oscuro, 0.18f), tj.topLeft, tj.size)
        drawRect(Color.Black.copy(alpha = 0.18f), tj.topLeft, Size(tj.width, 1.4f * u))
        drawLine(c(P.LATON_OSC, pe.left), Offset(tj.left, tj.top), Offset(tj.left, tj.bottom), 1f * u)
        drawLine(c(mezcla(P.LATON, Color.White, 0.4f), pe.left), Offset(tj.right, tj.top), Offset(tj.right, tj.bottom), 1f * u)
        // Los dos tornillos del portaetiquetas.
        listOf(pe.left + 4.5f * u, pe.right - 4.5f * u).forEach { x ->
            val p = Offset(x, pe.center.y)
            drawCircle(c(P.LATON_OSC, x), 2.2f * u, p)
            drawLine(c(mezcla(P.LATON_OSC, P.NEGRO, 0.5f), x), p - Offset(1.5f * u, 0.6f * u), p + Offset(1.5f * u, 0.6f * u), 0.7f * u)
        }
        drawText(capa, topLeft = Offset(tj.center.x - capa.size.width / 2f, tj.center.y - capa.size.height / 2f))
    }
}
