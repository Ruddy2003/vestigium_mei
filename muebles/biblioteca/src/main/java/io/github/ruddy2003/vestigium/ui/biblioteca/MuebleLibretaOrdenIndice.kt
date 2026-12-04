package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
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
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaOrden as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla

/**
 * Los caminos y los pinceles de una pestaña de Orden, armados una vez por tamaño y modo: la placa de remate apuntado (con ánimo)
 * y la de remate recto (sin él), la ojiva de esmalte con su orla, el botón de latón de la letra de la semana, la cartela del día,
 * los remaches y la pátina.
 */
private class FormasPestanaOrden(val w: Float, val h: Float, val oscuro: Boolean, u: Float) {
    val placa = Rect(3.5f * u, 1.5f * u, w - 4.5f * u, h - 2.5f * u)
    val arco: Path
    val recta: Path
    /** El campo de esmalte: la ojiva entera, de 36 por 32 dp (más de un tercio de la pestaña). */
    val ojiva: Path
    val boton = Offset(w / 2f - 0.5f * u, 19.5f * u)
    val radioBoton = 6.2f * u
    val cartela = Rect(8.5f * u, 35.5f * u, w - 9.5f * u, h - 4f * u)
    val ocho: Path
    val remaches = Path(); val brillos = Path()
    val agujeros = Path()
    val patina = Path()
    val acero: Brush
    val esmalte: Brush
    val laton: Brush
    val botonLaton: Brush

    private fun ojivaEn(r: Rect, flecha: Float) = Path().apply {
        val cx = r.center.x
        moveTo(r.left, r.bottom); lineTo(r.left, r.top + flecha)
        cubicTo(r.left, r.top + flecha * 0.45f, cx - r.width * 0.22f, r.top + flecha * 0.1f, cx, r.top)
        cubicTo(cx + r.width * 0.22f, r.top + flecha * 0.1f, r.right, r.top + flecha * 0.45f, r.right, r.top + flecha)
        lineTo(r.right, r.bottom); close()
    }

    init {
        val p = placa
        arco = ojivaEn(p, 17f * u)
        val ch = 3f * u
        recta = poligonoOrden(p.left + ch, p.top + 5f * u, p.right - ch, p.top + 5f * u, p.right, p.top + 5f * u + ch, p.right, p.bottom, p.left, p.bottom, p.left, p.top + 5f * u + ch)
        ojiva = ojivaEn(Rect(p.left + 2.2f * u, p.top + 2.6f * u, p.right - 2.2f * u, 33.5f * u), 15f * u)
        val c = cartela; val k = 3f * u
        ocho = poligonoOrden(c.left + k, c.top, c.right - k, c.top, c.right, c.top + k, c.right, c.bottom - k, c.right - k, c.bottom, c.left + k, c.bottom, c.left, c.bottom - k, c.left, c.top + k)
        listOf(Offset(p.left + 2.4f * u, c.center.y), Offset(p.right - 2.4f * u, c.center.y)).forEach { q ->
            val r = 1.35f * u
            remaches.addOval(Rect(q.x - r, q.y - r, q.x + r, q.y + r))
            brillos.addOval(Rect(q.x - r * 0.7f, q.y - r * 0.75f, q.x - r * 0.05f, q.y - r * 0.1f))
        }
        listOf(p.left + 7f * u, p.right - 7f * u).forEach { x -> agujeros.addOval(Rect(x - 1.3f * u, p.top + 9f * u, x + 1.3f * u, p.top + 11.6f * u)) }
        for (q in 0 until 5) {
            val x = p.left + p.width * azar(1301, q); val y = p.top + p.height * azar(1302, q)
            val r = (2.5f + 4f * azar(1303, q)) * u
            patina.addOval(Rect(x - r, y - r * 0.6f, x + r, y + r * 0.6f))
        }
        acero = Brush.linearGradient(
            if (oscuro) listOf(mezcla(P.PAVON, P.PAVON_LUZ, 0.25f), mezcla(P.PAVON, P.NOCHE, 0.2f), mezcla(P.PAVON_HONDO, P.NOCHE, 0.3f))
            else listOf(mezcla(P.PAVON_LUZ, P.LUZ_FRIA, 0.15f), P.PAVON, mezcla(P.PAVON, P.SOMBRA, 0.3f)),
            start = Offset(p.left, p.top), end = Offset(p.right, p.bottom))
        esmalte = Brush.verticalGradient(
            0f to Color.White.copy(alpha = if (oscuro) 0.16f else 0.24f), 0.35f to Color.Transparent,
            0.8f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.22f), startY = p.top, endY = 33.5f * u)
        laton = Brush.verticalGradient(
            if (oscuro) listOf(mezcla(P.PLACA_NOCHE, P.PLACA_VELA, 0.45f), mezcla(P.PLACA_NOCHE, P.PLACA_VELA, 0.25f))
            else listOf(mezcla(P.LATON_PLACA, P.LATON_BRILLO, 0.3f), P.LATON_PLACA),
            startY = c.top, endY = c.bottom)
        botonLaton = Brush.radialGradient(
            if (oscuro) listOf(mezcla(P.PLACA_NOCHE, P.PLACA_VELA, 0.55f), mezcla(P.PLACA_NOCHE, P.PLACA_VELA, 0.3f))
            else listOf(mezcla(P.LATON_PLACA, P.LATON_BRILLO, 0.45f), P.LATON_PLACA),
            center = boton - Offset(2f * u, 2f * u), radius = radioBoton * 1.6f)
    }
}

/**
 * El índice de la libreta de Orden: cada día, una placa de acero pavonado remachada, del material de las tapas del códice. Con
 * ánimo, la placa acaba en arco apuntado y su ojiva (más de un tercio de la pestaña) es de esmalte del color del ánimo (los
 * materiales de la biblioteca: carmesí, vitela, azul de acero templado), con su orla de latón; en medio, el botón de latón con la
 * letra de la semana. Sin ánimo, la placa es de remate recto, de acero desnudo, con los dos agujeros donde iría la ojiva (lo
 * dice la forma, no solo el color). Abajo, siempre, la cartela de latón con el día.
 */
internal object IndiceLibretaOrden {
    private val formas = arrayOfNulls<FormasPestanaOrden>(2)

    private fun formas(w: Float, h: Float, u: Float, oscuro: Boolean): FormasPestanaOrden {
        val i = if (oscuro) 1 else 0
        return formas[i]?.takeIf { it.w == w && it.h == h } ?: FormasPestanaOrden(w, h, oscuro, u).also { formas[i] = it }
    }

    /** Los textos ya medidos, uno por modo; se vacían si cambian la escala o el tamaño de la pestaña. */
    private val medidas = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())
    private val claveMedidas = FloatArray(3)

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, tinta: Color, tam: Float, peso: FontWeight, oscuro: Boolean) {
        val k = claveMedidas
        if (k[0] != density || k[1] != fontScale || k[2] != size.width) { medidas.forEach { it.clear() }; k[0] = density; k[1] = fontScale; k[2] = size.width }
        val mapa = medidas[if (oscuro) 1 else 0]
        val clave = "$tam:$texto"
        val capa = mapa[clave] ?: (capaEn(medidor, texto, caja, P.LETRA, tinta, tam, peso = peso, minimo = tam * 0.6f) ?: return).also { mapa[clave] = it }
        drawText(capa, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    private val SOMBRA_DIA = P.SOMBRA.copy(alpha = 0.4f)
    private val SOMBRA_NOCHE = Color(0xFF05080D).copy(alpha = 0.6f)
    private val ORLA = mezcla(P.LATON, P.LATON_HONDO, 0.35f)
    private val LUZ = P.LUZ_FRIA.copy(alpha = 0.45f)
    private val TINTA = Color(0xFF17130C)

    fun DrawScope.pestana(e: EstadoPestana, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val f = formas(w, h, u, oscuro)
        val sombra = if (oscuro) SOMBRA_NOCHE else SOMBRA_DIA
        val material = materialOrden(e.tono, oscuro)
        val forma = if (material != null) f.arco else f.recta
        // La placa de acero: su sombra, el pavonado, la pátina y el canto de luz.
        translate(1.2f * u, 1.6f * u) { drawPath(forma, sombra) }
        drawPath(forma, f.acero)
        drawPath(f.patina, (if (oscuro) P.NOCHE else P.SOMBRA).copy(alpha = 0.14f))
        drawPath(forma, if (oscuro) P.DESTELLO.copy(alpha = 0.25f) else LUZ, style = Stroke(0.8f * u))
        if (material != null) {
            // La ojiva de esmalte del ánimo, con su brillo, su orla de latón y el filo de luz de la orla.
            drawPath(f.ojiva, if (oscuro) mezcla(material, P.NOCHE, 0.18f) else material)
            drawPath(f.ojiva, f.esmalte)
            drawPath(f.ojiva, if (oscuro) mezcla(ORLA, P.NOCHE, 0.3f) else ORLA, style = Stroke(1.5f * u))
            translate(-0.5f * u, -0.5f * u) { drawPath(f.ojiva, P.LATON_BRILLO.copy(alpha = if (oscuro) 0.25f else 0.45f), style = Stroke(0.6f * u)) }
        } else {
            // Sin ánimo: el acero desnudo, con los dos agujeros de los remaches de la ojiva que no está.
            drawPath(f.agujeros, Color.Black.copy(alpha = 0.55f))
            translate(0.4f * u, 0.6f * u) { drawPath(f.agujeros, (if (oscuro) P.DESTELLO else P.LUZ_FRIA).copy(alpha = 0.25f), style = Stroke(0.5f * u)) }
        }
        // El botón de latón con la letra de la semana.
        drawCircle(sombra, f.radioBoton, f.boton + Offset(0.8f * u, 1f * u))
        drawCircle(f.botonLaton, f.radioBoton, f.boton)
        drawCircle(P.LATON_HONDO.copy(alpha = 0.7f), f.radioBoton, f.boton, style = Stroke(0.7f * u))
        // Los remaches y la cartela del día.
        translate(0.5f * u, 0.6f * u) { drawPath(f.remaches, sombra) }
        drawPath(f.remaches, if (oscuro) mezcla(P.ACERO_MEDIO, P.NOCHE, 0.3f) else P.ACERO_MEDIO)
        drawPath(f.brillos, if (oscuro) P.DESTELLO.copy(alpha = 0.5f) else P.LUZ_FRIA.copy(alpha = 0.8f))
        translate(0.8f * u, 1.1f * u) { drawPath(f.ocho, sombra) }
        drawPath(f.ocho, f.laton)
        drawPath(f.ocho, P.LATON_HONDO.copy(alpha = 0.8f), style = Stroke(0.8f * u))
        val tinta = TINTA
        val b = f.boton; val rb = f.radioBoton
        texto(medidor, e.semana, Rect(b.x - rb, b.y - rb, b.x + rb, b.y + rb), tinta, 8.5f, FontWeight.Bold, oscuro)
        val c = f.cartela
        texto(medidor, e.dia, Rect(c.left + 1f * u, c.top + 0.5f * u, c.right - 1f * u, c.bottom - 0.5f * u), tinta, 17f, FontWeight.Bold, oscuro)
    }
}
