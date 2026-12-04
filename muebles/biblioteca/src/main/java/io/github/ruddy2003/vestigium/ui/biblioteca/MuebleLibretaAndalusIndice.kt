package io.github.ruddy2003.vestigium.ui.biblioteca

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
import androidx.compose.ui.text.font.FontWeight
import io.github.ruddy2003.vestigium.ui.TemaId
import io.github.ruddy2003.vestigium.ui.biblioteca.ColorLibretaAndalus.PAPEL
import io.github.ruddy2003.vestigium.ui.biblioteca.ColorLibretaAndalus.PIEL
import io.github.ruddy2003.vestigium.ui.biblioteca.ColorLibretaAndalus.PIEL_CLARA
import io.github.ruddy2003.vestigium.ui.biblioteca.ColorLibretaAndalus.PIEL_HONDA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.LLAMA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.NOCHE
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.ORO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.TINTA
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.juegoTonos

/**
 * Los caminos y pinceles de una pestaña, armados una vez por tamaño: el folio del manuscrito con su cabecera iluminada (el
 * recuadro del color del ánimo, la palmeta que sale al margen y la cartelita del día de la semana) y, sin ánimo, el folio sin
 * iluminar, solo pautado, con la esquina de arriba doblada.
 */
private class FormasPestanaAndalus(val w: Float, val h: Float, u: Float) {
    val folio = Rect(2.5f * u, 2.5f * u, w - 3.5f * u, h - 3f * u)
    /** La luz del papel: clara arriba a la izquierda y honda abajo a la derecha (blanco y negro con transparencia). */
    val luz: Brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.14f), Color.Transparent, Color.Black.copy(alpha = 0.12f)),
        Offset(folio.left, folio.top), Offset(folio.right, folio.bottom))
    /** La cabecera iluminada: más de un tercio de la pestaña (con la palmeta y sin la cartelita, un 36 % de los 44 × 56 dp). */
    val cabecera = Rect(folio.left + 2f * u, folio.top + 2f * u, folio.right - 4.4f * u, folio.top + 34f * u)
    val luzCabecera: Brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.16f), Color.Transparent, Color.Black.copy(alpha = 0.16f)), cabecera.top, cabecera.bottom)
    /** La palmeta que sale del recuadro al margen de la derecha. */
    val palmeta: Path = Path().apply {
        val y = cabecera.center.y; val x = cabecera.right
        moveTo(x, y - 3.4f * u)
        cubicTo(x + 2.6f * u, y - 3.6f * u, x + 4f * u, y - 1.6f * u, x + 4.6f * u, y)
        cubicTo(x + 4f * u, y + 1.6f * u, x + 2.6f * u, y + 3.6f * u, x, y + 3.4f * u)
        close()
    }
    /** El marco de oro, por dentro, y los puntos de oro que corren por la orla. */
    val filete = Rect(cabecera.left + 1.6f * u, cabecera.top + 1.6f * u, cabecera.right - 1.6f * u, cabecera.bottom - 1.6f * u)
    val puntos: Path = Path().apply {
        var x = filete.left + 2.5f * u
        while (x < filete.right - 1.5f * u) {
            addOval(Rect(x - 0.5f * u, filete.bottom - 2.3f * u, x + 0.5f * u, filete.bottom - 1.3f * u))
            addOval(Rect(x - 0.5f * u, filete.top + 1.3f * u, x + 0.5f * u, filete.top + 2.3f * u))
            x += 3f * u
        }
    }
    /** La cartelita de papel de en medio, de puntas en pico, con la letra de la semana. */
    val cartela: Path = Path().apply {
        val c = cabecera.center; val an = 7.8f * u; val al = 5.2f * u; val pico = 2.4f * u
        moveTo(c.x - an, c.y); lineTo(c.x - an + pico, c.y - al); lineTo(c.x + an - pico, c.y - al); lineTo(c.x + an, c.y)
        lineTo(c.x + an - pico, c.y + al); lineTo(c.x - an + pico, c.y + al); close()
    }
    val cajaSemana = Rect(cabecera.center.x - 6.4f * u, cabecera.center.y - 5f * u, cabecera.center.x + 6.4f * u, cabecera.center.y + 5.2f * u)
    val cajaDia = Rect(folio.left + 1f * u, cabecera.bottom + 0.5f * u, folio.right - 1f * u, folio.bottom - 1f * u)
    /** Sin ánimo: el folio con la esquina de arriba a la derecha doblada hacia delante, y su pauta de renglones en seco. */
    val doblado: Path = Path().apply {
        val d = 9f * u
        moveTo(folio.left, folio.top); lineTo(folio.right - d, folio.top); lineTo(folio.right, folio.top + d)
        lineTo(folio.right, folio.bottom); lineTo(folio.left, folio.bottom); close()
    }
    val oreja: Path = Path().apply {
        val d = 9f * u
        moveTo(folio.right - d, folio.top); lineTo(folio.right - d + 1f * u, folio.top + d - 1f * u); lineTo(folio.right, folio.top + d); close()
    }
    val pauta: Path = Path().apply {
        var y = folio.top + 12.5f * u
        while (y < folio.top + 32f * u) { moveTo(folio.left + 3.5f * u, y); lineTo(folio.right - 3.5f * u, y); y += 3.6f * u }
        moveTo(folio.left + 3.5f * u, folio.top + 3f * u); lineTo(folio.left + 3.5f * u, folio.bottom - 3f * u)
        moveTo(folio.right - 3.5f * u, folio.top + 10f * u); lineTo(folio.right - 3.5f * u, folio.bottom - 3f * u)
    }
    val cajaSemanaSola = Rect(folio.left + 1f * u, folio.top + 1.5f * u, folio.right - 9f * u, folio.top + 11f * u)
}

/**
 * El índice de la libreta de Al-Ándalus. Cada día es un folio del manuscrito, del papel de sus hojas: arriba, la cabecera
 * iluminada del color del ánimo (más de un tercio de la pestaña), con su marco de oro, los puntos de oro de la orla, la palmeta
 * que sale al margen y, en medio, la cartelita de papel con la letra de la semana; abajo, el día a tinta. El color del ánimo son
 * pigmentos de iluminar que siguen la escala del tema (el carmín, el azafrán, el oro en medio, el verde): el ánimo de en medio,
 * crema en la escala, aquí es oro y no se pierde en el papel. Sin ánimo: el folio sin iluminar, solo pautado en seco, con la
 * esquina doblada (lo dice la forma). De noche el papel se apaga un poco, la iluminación casi nada (se lee igual que de día) y la
 * llama deja un filo cálido a la derecha. El rótulo del mes: una banda de cordobán verde con su gofrado y la cartela de piel
 * clara del manuscrito, del ancho del texto.
 */
internal object IndiceLibretaAndalus {
    private var formas: FormasPestanaAndalus? = null

    private fun formas(w: Float, h: Float, u: Float): FormasPestanaAndalus =
        formas?.takeIf { it.w == w && it.h == h } ?: FormasPestanaAndalus(w, h, u).also { formas = it }

    /** Los textos ya medidos, con su tinta: uno por modo; se vacían si cambian la escala o el tamaño. */
    private val medidas = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())
    private val claveMedidas = FloatArray(3)

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, tinta: Color, tam: Float, peso: FontWeight, oscuro: Boolean) {
        val k = claveMedidas
        if (k[0] != density || k[1] != fontScale || k[2] != size.width) { medidas.forEach { it.clear() }; k[0] = density; k[1] = fontScale; k[2] = size.width }
        val mapa = medidas[if (oscuro) 1 else 0]
        if (mapa.size > 160) mapa.clear()
        val clave = "$tam:${tinta.value}:${caja.width}:$texto"
        val capa = mapa[clave] ?: (capaEn(medidor, texto, caja, MuebleEstanteAndalus.LETRA, tinta, tam, peso = peso, minimo = tam * 0.55f) ?: return).also { mapa[clave] = it }
        drawText(capa, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    /** El papel de noche: apenas hundido hacia el azul del cuarto y tibio de la llama, para que el día se siga leyendo a tinta. */
    private fun papel(c: Color, oscuro: Boolean, f: Float = 0.3f) = if (oscuro) mezcla(mezcla(c, NOCHE, f), LLAMA, 0.07f) else c

    private val SOMBRA = Color(0xFF2A2436).copy(alpha = 0.28f)
    private val SOMBRA_NOCHE = Color(0xFF05070F).copy(alpha = 0.55f)
    private val PAUTA = Color(0xFF8A7A5C).copy(alpha = 0.35f)
    /** El filo cálido de la llama en el borde derecho del folio, de noche. */
    private val FILO_LLAMA_INDICE = Color(0xFFFFC56E).copy(alpha = 0.32f)

    fun DrawScope.pestana(e: EstadoPestana, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val f = formas(w, h, u)
        val sombra = if (oscuro) SOMBRA_NOCHE else SOMBRA
        val hoja = papel(PAPEL, oscuro)
        val tinta = TINTA
        val tono = tintaAnimoAndalus(e.tono, oscuro)
        if (tono != null) {
            val c = f.folio
            drawRect(sombra, Offset(c.left + 1.2f * u, c.top + 1.6f * u), c.size)
            drawRect(hoja, c.topLeft, c.size)
            drawRect(f.luz, c.topLeft, c.size)
            // La cabecera: el recuadro del ánimo con su luz, la palmeta al margen, el marco de oro con su línea de tinta y la orla.
            val oro = papel(ORO, oscuro, 0.12f)
            val ilum = if (oscuro) mezcla(tono, NOCHE, 0.08f) else tono
            val cb = f.cabecera
            drawPath(f.palmeta, ilum)
            drawPath(f.palmeta, oro, style = Stroke(0.7f * u))
            drawRect(ilum, cb.topLeft, cb.size)
            drawRect(f.luzCabecera, cb.topLeft, cb.size)
            drawRect(tinta.copy(alpha = 0.7f), cb.topLeft, cb.size, style = Stroke(0.6f * u))
            drawRect(oro, f.filete.topLeft, f.filete.size, style = Stroke(0.9f * u))
            drawPath(f.puntos, oro)
            drawPath(f.cartela, papel(PAPEL, oscuro, 0.18f))
            drawPath(f.cartela, oro, style = Stroke(0.8f * u))
            texto(medidor, e.semana, f.cajaSemana, tinta, 8.5f, FontWeight.Bold, oscuro)
            texto(medidor, e.dia, f.cajaDia, tinta, 18f, FontWeight.SemiBold, oscuro)
            if (oscuro) drawRect(FILO_LLAMA_INDICE, Offset(c.right - 1.2f * u, c.top), Size(1.2f * u, c.height))
        } else {
            // Sin ánimo: el folio sin iluminar, pautado en seco, con la esquina doblada (otra forma).
            translate(1.2f * u, 1.6f * u) { drawPath(f.doblado, sombra) }
            drawPath(f.doblado, hoja)
            drawRect(f.luz, f.folio.topLeft, f.folio.size)
            drawPath(f.pauta, PAUTA, style = Stroke(0.5f * u))
            drawPath(f.oreja, papel(mezcla(PAPEL, Color(0xFFB59A6A), 0.35f), oscuro))
            drawPath(f.oreja, tinta.copy(alpha = 0.3f), style = Stroke(0.5f * u))
            texto(medidor, e.semana, f.cajaSemanaSola, tinta.copy(alpha = 0.8f), 8.5f, FontWeight.Bold, oscuro)
            texto(medidor, e.dia, f.cajaDia, tinta, 18f, FontWeight.SemiBold, oscuro)
            if (oscuro) drawRect(FILO_LLAMA_INDICE, Offset(f.folio.right - 1.2f * u, f.folio.top + 9f * u), Size(1.2f * u, f.folio.height - 9f * u))
        }
    }

    // ---------------------------------------------------------------- el rótulo del mes

    private val rotulos = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())

    fun DrawScope.rotuloMes(texto: String, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val piel = papel(PIEL, oscuro, 0.35f)
        val hondo = papel(PIEL_HONDA, oscuro, 0.3f)
        val oro = papel(ORO, oscuro, 0.2f)
        // La banda de cordobán con su gofrado: dos filetes en seco y uno de oro, y su sombra en la pared.
        val b = Rect(0f, 9f * u, w, h - 7f * u)
        drawRect(if (oscuro) SOMBRA_NOCHE else SOMBRA, Offset(0f, b.bottom), Size(w, 2.6f * u))
        drawRect(piel, b.topLeft, b.size)
        drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = if (oscuro) 0.06f else 0.14f), Color.Transparent, Color.Black.copy(alpha = 0.22f)), b.top, b.bottom), b.topLeft, b.size)
        drawRect(hondo, Offset(0f, b.top + 2f * u), Size(w, 0.8f * u))
        drawRect(hondo, Offset(0f, b.bottom - 2.8f * u), Size(w, 0.8f * u))
        drawRect(oro, Offset(0f, b.center.y - 0.3f * u), Size(w, 0.6f * u))
        // La cartela de piel clara, de puntas en pico, del ancho del texto.
        val mapa = rotulos[if (oscuro) 1 else 0]
        if (mapa.size > 24) mapa.clear()
        val clave = "$w:$density:$fontScale:$texto"
        val maxAncho = w - 44f * u
        val capa = mapa[clave] ?: (capaEn(medidor, texto, Rect(0f, 0f, maxAncho, 18f * u), MuebleEstanteAndalus.LETRA, TINTA, 13f, peso = FontWeight.Bold, minimo = 7f) ?: return).also { mapa[clave] = it }
        val an = minOf(w - 12f * u, capa.size.width + 30f * u)
        val r = Rect(w / 2f - an / 2f, 3f * u, w / 2f + an / 2f, h - 3f * u)
        val pico = 9f * u
        val cartela = Path().apply {
            moveTo(r.left, r.center.y); lineTo(r.left + pico, r.top); lineTo(r.right - pico, r.top); lineTo(r.right, r.center.y)
            lineTo(r.right - pico, r.bottom); lineTo(r.left + pico, r.bottom); close()
        }
        translate(1.2f * u, 1.6f * u) { drawPath(cartela, if (oscuro) SOMBRA_NOCHE else SOMBRA) }
        drawPath(cartela, papel(PIEL_CLARA, oscuro, 0.22f))
        drawPath(cartela, oro, style = Stroke(1.2f * u))
        drawText(capa, topLeft = Offset(r.center.x - capa.size.width / 2f, r.center.y - capa.size.height / 2f))
    }

    // ---------------------------------------------------------------- el color del ánimo

    /**
     * Los pigmentos de iluminar, de bajo a alto: el carmín, el almagre anaranjado, el azafrán, el oro (el ánimo de en medio), el
     * oro verdoso y los dos verdes. Siguen la escala del tema (`juegoTonos`: la almagra, la crema y el verde).
     */
    private val TINTES = listOf(
        0f to Color(0xFFA5302A), 0.22f to Color(0xFFBE5530), 0.4f to Color(0xFFCB8634), 0.5f to Color(0xFFD1A34C),
        0.62f to Color(0xFFA9A24C), 0.8f to Color(0xFF4F8A5C), 1f to Color(0xFF1E6B5C),
    )
    private val ESCALAS: Pair<List<Color>, List<Color>> by lazy { juegoTonos(TemaId.ANDALUS, false) to juegoTonos(TemaId.ANDALUS, true) }
    private val HECHOS = HashMap<Long, Color>()

    /**
     * El pigmento del ánimo [t] (el color que la app da al día): se ubica en la escala del tema (la de noche, si es de noche) y se
     * toma el mismo punto en [TINTES]; si no está en la escala, queda igual. Se guarda lo ya buscado.
     */
    fun tintaAnimoAndalus(t: Color?, oscuro: Boolean): Color? {
        if (t == null) return null
        val clave = t.value.toLong() xor (if (oscuro) 1L else 0L)
        HECHOS[clave]?.let { return it }
        val (dia, noche) = ESCALAS
        val x = (if (oscuro) enEscala(t, noche) else null) ?: enEscala(t, dia)
        val v = if (x == null) t else {
            var c = TINTES.last().second
            for (i in 0 until TINTES.size - 1) {
                val (f0, c0) = TINTES[i]; val (f1, c1) = TINTES[i + 1]
                if (x <= f1) { c = mezcla(c0, c1, ((x - f0) / maxOf(1e-4f, f1 - f0)).coerceIn(0f, 1f)); break }
            }
            c
        }
        if (HECHOS.size > 256) HECHOS.clear()
        HECHOS[clave] = v
        return v
    }

    /** Dónde cae [t] en la escala (bajo, medio, alto): de 0 a 1 a lo largo de ella, o null si no está en ella. */
    private fun enEscala(t: Color, escala: List<Color>): Float? {
        if (escala.size < 3) return null
        var mejor: Float? = null
        var error = 0.03f
        for (seg in 0 until 2) {
            val a0 = escala[seg]; val a1 = escala[seg + 1]
            val dr = a1.red - a0.red; val dg = a1.green - a0.green; val db = a1.blue - a0.blue
            val largo = dr * dr + dg * dg + db * db
            if (largo < 1e-5f) continue
            val f = (((t.red - a0.red) * dr + (t.green - a0.green) * dg + (t.blue - a0.blue) * db) / largo).coerceIn(0f, 1f)
            val er = (t.red - a0.red - dr * f).let { it * it } + (t.green - a0.green - dg * f).let { it * it } + (t.blue - a0.blue - db * f).let { it * it }
            if (er < error) { error = er; mejor = (seg + f) / 2f }
        }
        return mejor
    }
}
