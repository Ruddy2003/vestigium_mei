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
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaGotico as P
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.juegoTonos

/** Las escalas del ánimo de Gótico, de día y de noche (las de la interfaz). */
private val TONOS_GOTICO: Pair<List<Color>, List<Color>> by lazy { juegoTonos(TemaId.GOTICO, false) to juegoTonos(TemaId.GOTICO, true) }

private fun cuadradoGotico(x: Float) = x * x

/** Dónde cae [t] en la escala de tres colores [escala] (de 0, bajo, a 1, alto), o null si no está en ella. */
private fun enEscalaGotico(t: Color, escala: List<Color>): Float? {
    if (escala.size < 3) return null
    var mejor: Float? = null
    var error = 0.03f
    for (seg in 0 until 2) {
        val a0 = escala[seg]; val a1 = escala[seg + 1]
        val dr = a1.red - a0.red; val dg = a1.green - a0.green; val db = a1.blue - a0.blue
        val largo = dr * dr + dg * dg + db * db
        if (largo < 1e-5f) continue
        val f = (((t.red - a0.red) * dr + (t.green - a0.green) * dg + (t.blue - a0.blue) * db) / largo).coerceIn(0f, 1f)
        val er = cuadradoGotico(t.red - a0.red - dr * f) + cuadradoGotico(t.green - a0.green - dg * f) + cuadradoGotico(t.blue - a0.blue - db * f)
        if (er < error) { error = er; mejor = (seg + f) / 2f }
    }
    return mejor
}

/**
 * El color del ánimo tal como es de día. En el modo oscuro la escala del tema cambia de colores (pensada para la interfaz: el
 * medio es un azul de noche que se perdía en el fondo). Aquí el librito es un objeto de la sala: conserva el terciopelo de día
 * (carmesí, crema o azul) y la noche solo lo apaga un poco. Si el color no está en la escala de noche, queda igual.
 */
internal fun tonoDeDiaGotico(t: Color?, oscuro: Boolean): Color? {
    if (t == null || !oscuro) return t
    val (dia, noche) = TONOS_GOTICO
    val x = enEscalaGotico(t, noche) ?: return t
    return if (x < 0.5f) mezcla(dia[0], dia[1], x * 2) else mezcla(dia[1], dia[2], (x - 0.5f) * 2)
}

/**
 * Los caminos y los pinceles de una pestaña de Gótico, armados una vez por tamaño y modo: el librito de horas de pie (la
 * contratapa, el bloque dorado, la tapa, el lomo, las cantoneras, el bullón, la etiqueta y el folio que asoma) y el folio
 * suelto (la hoja con su esquina doblada, el pautado rojo y las rayas).
 */
private class FormasPestanaGotico(val w: Float, val h: Float, val oscuro: Boolean, u: Float) {
    /** La tapa de delante: 29 por 42 dp, la mitad de la pestaña. */
    val tapa = Rect(5f * u, 11.5f * u, 34f * u, 53.5f * u)
    private val d = Offset(4.4f * u, -3.2f * u)
    val contratapa: Path
    val cabeza: Path
    val canto: Path
    val lomo: Path
    val cantoneras = Path()
    val bullon = Offset(tapa.center.x, tapa.bottom - 7f * u)
    val etiqueta = Rect(9f * u, 16f * u, 30f * u, 32f * u)
    val asoma = Rect(12.5f * u, 0.5f * u, 26f * u, 12f * u)
    val asomaForma: Path
    val rayas = Path()
    /** El folio suelto: la hoja, su esquina doblada, la sombra del doblez, el pautado y las rayas. */
    val hoja: Path
    val oreja: Path
    val pautado = Path()
    val renglones = Path()
    val sombraHoja: Path
    val oro: Brush
    val oroCanto: Brush
    val vitela: Brush
    val vitelaHoja: Brush

    init {
        val t = tapa
        contratapa = poligonoGotico(t.left + d.x, t.top + d.y, t.right + d.x, t.top + d.y, t.right + d.x, t.bottom + d.y, t.left + d.x, t.bottom + d.y)
        val c = 1.2f * u
        cabeza = poligonoGotico(t.left + 1f * u, t.top + c, t.right - c, t.top + c, t.right - c + d.x * 0.9f, t.top + c + d.y * 0.9f, t.left + 1f * u + d.x * 0.9f, t.top + c + d.y * 0.9f)
        canto = poligonoGotico(t.right - c, t.top + c, t.right - c + d.x * 0.9f, t.top + c + d.y * 0.9f, t.right - c + d.x * 0.9f, t.bottom - c + d.y * 0.9f, t.right - c, t.bottom - c)
        for (j in 1..3) {
            val f = j / 4f
            rayas.moveTo(t.right - c + d.x * f, t.top + c + d.y * f + 1f * u); rayas.lineTo(t.right - c + d.x * f, t.bottom - c + d.y * f - 1f * u)
        }
        lomo = Path().apply {
            moveTo(t.left, t.top); quadraticTo(t.left - 2.6f * u, t.top + 1f * u, t.left - 2.2f * u, t.top + 3f * u)
            lineTo(t.left - 2.2f * u, t.bottom - 2f * u); quadraticTo(t.left - 2.6f * u, t.bottom, t.left, t.bottom); close()
        }
        val l = 5.4f * u
        listOf(t.topLeft to Offset(1f, 1f), Offset(t.right, t.top) to Offset(-1f, 1f), t.bottomRight to Offset(-1f, -1f), Offset(t.left, t.bottom) to Offset(1f, -1f)).forEach { (o, sg) ->
            cantoneras.moveTo(o.x, o.y); cantoneras.lineTo(o.x + sg.x * l, o.y)
            cantoneras.quadraticTo(o.x + sg.x * l * 0.35f, o.y + sg.y * l * 0.35f, o.x, o.y + sg.y * l); cantoneras.close()
        }
        val a = asoma
        asomaForma = poligonoGotico(a.left, a.bottom, a.left + 0.6f * u, a.top + 1f * u, a.right - 1f * u, a.top, a.right, a.bottom)
        // El folio suelto: un poco más angosto que el librito, con la esquina de arriba a la derecha doblada hacia delante.
        val r = Rect(6f * u, 3.5f * u, 37f * u, 53.5f * u)
        val o = 8f * u
        hoja = poligonoGotico(r.left, r.top, r.right - o, r.top, r.right, r.top + o, r.right, r.bottom, r.left, r.bottom)
        oreja = poligonoGotico(r.right - o, r.top, r.right - o + 1f * u, r.top + o - 1f * u, r.right, r.top + o)
        sombraHoja = poligonoGotico(r.right - o, r.top, r.right - o + 1f * u, r.top + o - 1f * u, r.right, r.top + o, r.right - o + 3f * u, r.top + o + 1.4f * u)
        pautado.moveTo(r.left + 5f * u, r.top + 2f * u); pautado.lineTo(r.left + 5f * u, r.bottom - 2f * u)
        pautado.moveTo(r.left + 6.6f * u, r.top + 2f * u); pautado.lineTo(r.left + 6.6f * u, r.bottom - 2f * u)
        var y = r.top + 16f * u
        while (y < r.bottom - 2f * u) {
            if (y < 22f * u || y > 41f * u) { renglones.moveTo(r.left + 9f * u, y); renglones.lineTo(r.right - (if (y < r.top + o + 2f * u) o else 3f * u), y) }
            y += 4.6f * u
        }
        oro = Brush.linearGradient(
            if (oscuro) listOf(mezcla(P.ORO, P.LLAMA, 0.3f), mezcla(P.ORO, P.NOCHE, 0.3f)) else listOf(mezcla(P.ORO, P.SOL, 0.4f), P.ORO, mezcla(P.ORO, P.LATON_OSC, 0.4f)),
            start = t.topLeft, end = t.bottomRight)
        oroCanto = Brush.verticalGradient(
            if (oscuro) listOf(mezcla(P.ORO, P.NOCHE, 0.2f), mezcla(P.ORO, P.NOCHE, 0.5f)) else listOf(mezcla(P.ORO, P.SOMBRA, 0.15f), mezcla(P.ORO, P.SOMBRA, 0.35f)),
            startY = t.top, endY = t.bottom)
        vitela = Brush.linearGradient(
            if (oscuro) listOf(mezcla(P.VITELA, P.LLAMA, 0.12f), mezcla(P.VITELA, P.NOCHE, 0.16f)) else listOf(mezcla(P.VITELA, P.SOL, 0.4f), P.VITELA),
            start = etiqueta.topLeft, end = etiqueta.bottomRight)
        vitelaHoja = Brush.linearGradient(
            if (oscuro) listOf(mezcla(P.VITELA, P.LLAMA, 0.1f), mezcla(P.VITELA, P.NOCHE, 0.22f)) else listOf(mezcla(P.VITELA, P.SOL, 0.4f), P.VITELA, mezcla(P.VITELA, P.CALIZA_OSC, 0.22f)),
            start = r.topLeft, end = r.bottomRight)
    }
}

/**
 * El índice de la libreta de Gótico: cada día con ánimo, un librito de horas de pie, encuadernado en terciopelo del color del
 * ánimo (la tapa entera, la mitad de la pestaña: carmesí, crema o azul, la escala del tema), con el canto dorado arriba y a la
 * derecha, cuatro cantoneras de oro, un bullón y la etiqueta de vitela con el día; de la cabeza asoma un folio con la letra de la
 * semana en rojo de rúbrica. Sin ánimo, un folio suelto de vitela con la esquina doblada y su pautado rojo (otra forma: una hoja
 * delgada, sin tapa ni canto), con la letra de la semana en rojo y el día en tinta.
 */
internal object IndiceLibretaGotico {
    private val formas = arrayOfNulls<FormasPestanaGotico>(2)

    private fun formas(w: Float, h: Float, u: Float, oscuro: Boolean): FormasPestanaGotico {
        val i = if (oscuro) 1 else 0
        return formas[i]?.takeIf { it.w == w && it.h == h } ?: FormasPestanaGotico(w, h, oscuro, u).also { formas[i] = it }
    }

    /** Los textos ya medidos, uno por modo; se vacían si cambian la escala o el tamaño de la pestaña. */
    private val medidas = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())
    private val claveMedidas = FloatArray(3)

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, tinta: Color, tam: Float, oscuro: Boolean) {
        val k = claveMedidas
        if (k[0] != density || k[1] != fontScale || k[2] != size.width) { medidas.forEach { it.clear() }; k[0] = density; k[1] = fontScale; k[2] = size.width }
        val mapa = medidas[if (oscuro) 1 else 0]
        val clave = "$tam:${tinta.value}:$texto"
        val capa = mapa[clave] ?: (capaEn(medidor, texto, caja, P.LETRA, tinta, tam, peso = FontWeight.Bold, minimo = tam * 0.6f) ?: return).also { mapa[clave] = it }
        drawText(capa, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    private val SOMBRA_DIA = P.SOMBRA.copy(alpha = 0.38f)
    private val SOMBRA_NOCHE = Color(0xFF05060C).copy(alpha = 0.6f)
    private val TINTA = Color(0xFF1E140C)
    private val RUBRICA = Color(0xFF962028)
    private val RUBRICA_NOCHE = Color(0xFF8A1E26)

    fun DrawScope.pestana(e: EstadoPestana, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val f = formas(w, h, u, oscuro)
        val tono = tonoDeDiaGotico(e.tono, oscuro)
        if (tono != null) librito(e, f, tono, medidor, oscuro) else folio(e, f, medidor, oscuro)
    }

    /** El librito de horas de pie, con su tapa de terciopelo del color del ánimo. */
    private fun DrawScope.librito(e: EstadoPestana, f: FormasPestanaGotico, tono: Color, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val t = f.tapa
        val sombra = if (oscuro) SOMBRA_NOCHE else SOMBRA_DIA
        val tela = if (oscuro) mezcla(tono, P.NOCHE, 0.16f) else tono
        val hondo = mezcla(tela, if (oscuro) P.NOCHE else P.PELO, 0.38f)
        translate(1.6f * u, 1.8f * u) { drawPath(f.contratapa, sombra) }
        drawRect(sombra, t.topLeft + Offset(1.4f * u, 1.8f * u), t.size)
        drawPath(f.contratapa, hondo)
        drawPath(f.cabeza, f.oro)
        drawPath(f.canto, f.oroCanto)
        drawPath(f.rayas, P.LATON_OSC.copy(alpha = 0.5f), style = Stroke(0.5f * u))
        // El folio que asoma de la cabeza, con la letra de la semana en rojo.
        drawPath(f.asomaForma, f.vitela)
        drawPath(f.asomaForma, P.LATON_OSC.copy(alpha = 0.45f), style = Stroke(0.5f * u))
        val a = f.asoma
        texto(medidor, e.semana, Rect(a.left, a.top + 0.3f * u, a.right, a.top + 8.6f * u), if (oscuro) RUBRICA_NOCHE else RUBRICA, 10f, oscuro)
        // La tapa de terciopelo, el lomo y el pelo.
        drawPath(f.lomo, hondo)
        // El terciopelo: más claro arriba a la izquierda, hondo abajo a la derecha, en su mismo color (no en gris).
        drawRect(Brush.linearGradient(listOf(mezcla(tela, if (oscuro) P.LLAMA else P.SOL, 0.22f), tela, mezcla(tela, if (oscuro) P.NOCHE else P.ROBLE_OSC, 0.3f)),
            t.topLeft, t.bottomRight), t.topLeft, t.size)
        drawRect(mezcla(tela, if (oscuro) P.LLAMA else P.SOL, 0.3f).copy(alpha = 0.5f), t.topLeft, Size(t.width, 0.9f * u))
        drawRect(hondo.copy(alpha = 0.7f), t.topLeft, t.size, style = Stroke(0.6f * u))
        // Las cantoneras y el bullón.
        drawPath(f.cantoneras, f.oro)
        drawCircle(sombra, 2.1f * u, f.bullon + Offset(0.5f * u, 0.7f * u))
        drawCircle(f.oro, 2.1f * u, f.bullon)
        drawCircle(Color.White.copy(alpha = if (oscuro) 0.35f else 0.6f), 0.7f * u, f.bullon - Offset(0.6f * u, 0.6f * u))
        // La etiqueta de vitela con el día, en su marco de oro.
        val et = f.etiqueta
        drawRect(sombra, et.topLeft + Offset(0.6f * u, 0.9f * u), et.size)
        drawRect(f.vitela, et.topLeft, et.size)
        drawRect(f.oro, et.topLeft, et.size, style = Stroke(1.1f * u))
        texto(medidor, e.dia, Rect(et.left + 1f * u, et.top + 1f * u, et.right - 1f * u, et.bottom - 0.5f * u), TINTA, 14f, oscuro)
    }

    /** El folio suelto, sin ánimo: la hoja de vitela con su esquina doblada, el pautado rojo, la letra de la semana y el día. */
    private fun DrawScope.folio(e: EstadoPestana, f: FormasPestanaGotico, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val sombra = if (oscuro) SOMBRA_NOCHE else SOMBRA_DIA
        translate(1.4f * u, 1.8f * u) { drawPath(f.hoja, sombra) }
        drawPath(f.hoja, f.vitelaHoja)
        drawPath(f.renglones, (if (oscuro) P.CALIZA_OSC else P.CALIZA_OSC).copy(alpha = 0.55f), style = Stroke(0.5f * u))
        drawPath(f.pautado, RUBRICA.copy(alpha = 0.5f), style = Stroke(0.5f * u))
        drawPath(f.sombraHoja, sombra.copy(alpha = 0.25f))
        drawPath(f.oreja, if (oscuro) mezcla(P.VITELA, P.NOCHE, 0.36f) else mezcla(P.VITELA, P.CALIZA_OSC, 0.4f))
        drawPath(f.hoja, (if (oscuro) P.NOCHE else P.CALIZA_OSC).copy(alpha = 0.5f), style = Stroke(0.6f * u))
        texto(medidor, e.semana, Rect(10f * u, 5f * u, 22f * u, 15f * u), if (oscuro) RUBRICA_NOCHE else RUBRICA, 9f, oscuro)
        texto(medidor, e.dia, Rect(9f * u, 22f * u, 37f * u, 41f * u), TINTA, 17f, oscuro)
    }
}
