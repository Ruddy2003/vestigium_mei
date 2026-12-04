package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaRenacimiento as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.contornoIrregular
import io.github.ruddy2003.vestigium.ui.ideario.mezcla

/**
 * Los caminos y los pinceles de una pestaña de Renacimiento, armados una vez por tamaño y modo: la hoja de carta tinta clavada
 * (su forma, su esquina de abajo levantada, el cartellino pegado, el trazo de tiza y la tachuela) y el
 * recorte de papel sin teñir (más bajo, con el borde de arriba rasgado y su fibra blanca).
 */
private class FormasPestanaRenacimiento(val w: Float, val h: Float, val oscuro: Boolean, u: Float) {
    /** La hoja de carta tinta: 36 por 49 dp; el color del ánimo llena casi la mitad de la pestaña. */
    val hoja: Path
    val oreja: Path
    val orejaSombra: Path
    val cartellino = Rect(8f * u, 13.5f * u, 36f * u, 36.5f * u)
    val cartellinoForma: Path
    val filete = Path()
    val tiza = Path()
    val tachuela = Offset(22f * u, 8.6f * u)
    /** El recorte sin teñir. */
    val recorte: Path
    val rasgado = Path()
    val renglones = Path()
    private val caja = Rect(4f * u, 5f * u, 40f * u, 54f * u)
    /** La carta tinta de cada color ya con su luz pintada (un pincel por color de ánimo; se arman la primera vez). */
    private val pieles = HashMap<ULong, Brush>()
    val luzRecorte: Brush

    init {
        val r = caja
        hoja = contornoIrregular(r, 6700, 26, 0.01f)
        // La esquina de abajo a la derecha, que se levanta: el revés más claro y la sombra que deja.
        val e = Offset(r.right - 0.6f * u, r.bottom - 0.6f * u)
        oreja = poligonoLibretaRenacimiento(e.x - 7f * u, e.y, e.x, e.y - 6.5f * u, e.x - 3f * u, e.y - 1.8f * u)
        orejaSombra = poligonoLibretaRenacimiento(e.x - 7f * u, e.y, e.x, e.y - 6.5f * u, e.x + 0.6f * u, e.y + 0.6f * u)
        cartellinoForma = contornoIrregular(cartellino, 6704, 18, 0.015f)
        val c = cartellino
        filete.moveTo(c.left + 6f * u, c.top + 8.4f * u); filete.lineTo(c.right - 6f * u, c.top + 8.4f * u)
        tiza.moveTo(10.5f * u, 45.5f * u); tiza.quadraticTo(19f * u, 41.6f * u, 30.5f * u, 43.8f * u)
        tiza.moveTo(13f * u, 47.6f * u); tiza.quadraticTo(20f * u, 45.2f * u, 26f * u, 46.4f * u)
        // El recorte: más angosto y más bajo, rasgado arriba en dientes desiguales.
        val q = Rect(6f * u, 17f * u, 38f * u, 54f * u)
        recorte = Path().apply {
            moveTo(q.left, q.bottom); lineTo(q.left, q.top + 1.6f * u)
            rasgado.moveTo(q.left, q.top + 1.6f * u)
            val n = 9
            for (k in 1..n) {
                val x = q.left + q.width * k / n
                val y = q.top + (if (k % 2 == 0) 0.2f else 2.2f) * u + 1.6f * u * azar(6705, k)
                lineTo(x, y); rasgado.lineTo(x, y)
            }
            lineTo(q.right, q.bottom); close()
        }
        var y = q.top + 9f * u
        while (y < q.bottom - 3f * u) {
            if (y < 26f * u || y > 46f * u) { renglones.moveTo(q.left + 4f * u, y); renglones.lineTo(q.right - 4f * u, y) }
            y += 4.4f * u
        }
        luzRecorte = if (oscuro) Brush.horizontalGradient(listOf(mezcla(P.PAPEL, P.FRIA, 0.22f), mezcla(P.PAPEL, P.AMBAR, 0.16f)), q.left, q.right)
        else Brush.linearGradient(listOf(mezcla(P.PAPEL, P.SOL, 0.4f), P.PAPEL, mezcla(P.PAPEL, P.CAL_OSC, 0.3f)), q.topLeft, q.bottomRight)
    }

    /** El papel [papel] con la luz: de noche, frío del lado de la luna y tibio del de la vela; de día, del sol a la sombra. */
    fun piel(papel: Color): Brush = pieles.getOrPut(papel.value) {
        if (oscuro) Brush.horizontalGradient(listOf(mezcla(papel, P.FRIA, 0.3f), papel, mezcla(papel, P.LLAMA, 0.12f)), caja.left, caja.right)
        else Brush.linearGradient(listOf(mezcla(papel, P.SOL, 0.26f), papel, mezcla(papel, P.SOMBRA, 0.16f)), caja.topLeft, caja.bottomRight)
    }
}

/**
 * El índice de la libreta de Renacimiento: cada día con ánimo, una hoja de carta tinta del color del ánimo (las pieles de la
 * biblioteca: rojo hondo, pardo rojizo, ocre, verde y azul pizarra), clavada con una tachuela, con el cartellino pegado arriba
 * (la letra de la semana en sanguina y el día en sepia) y un trazo de tiza blanca debajo. Sin ánimo, un recorte de papel sin
 * teñir, más bajo, con el borde de arriba rasgado y sin tachuela, con la letra y el día escritos directo. El rótulo del mes, un
 * cartellino largo pegado en un listón de nogal.
 */
internal object IndiceLibretaRenacimiento {
    private val formas = arrayOfNulls<FormasPestanaRenacimiento>(2)

    private fun formas(w: Float, h: Float, u: Float, oscuro: Boolean): FormasPestanaRenacimiento {
        val i = if (oscuro) 1 else 0
        return formas[i]?.takeIf { it.w == w && it.h == h } ?: FormasPestanaRenacimiento(w, h, oscuro, u).also { formas[i] = it }
    }

    /** Los textos ya medidos, uno por modo; se vacían si cambian la escala o el tamaño de la pestaña. */
    private val medidas = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())
    private val claveMedidas = FloatArray(3)

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, tinta: Color, tam: Float, oscuro: Boolean, peso: FontWeight = FontWeight.Bold) {
        val k = claveMedidas
        if (k[0] != density || k[1] != fontScale || k[2] != size.width) { medidas.forEach { it.clear() }; k[0] = density; k[1] = fontScale; k[2] = size.width }
        val mapa = medidas[if (oscuro) 1 else 0]
        val clave = "$tam:${tinta.value}:$texto"
        val capa = mapa[clave] ?: (capaEn(medidor, texto, caja, P.LETRA, tinta, tam, peso = peso, minimo = tam * 0.6f) ?: return).also { mapa[clave] = it }
        drawText(capa, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    private val SOMBRA_DIA = P.SOMBRA.copy(alpha = 0.36f)
    private val SOMBRA_NOCHE = Color(0xFF05060C).copy(alpha = 0.6f)
    private val TINTA = Color(0xFF2E1D10)
    private val ROJA = Color(0xFF8E3420)

    fun DrawScope.pestana(e: EstadoPestana, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val f = formas(w, h, u, oscuro)
        val t = tonoDeDiaRenacimiento(e.tono, oscuro)
        if (t != null) hoja(e, f, pielDelAnimo(t), medidor, oscuro) else recorte(e, f, medidor, oscuro)
    }

    /** La hoja de carta tinta del color del ánimo, clavada, con su cartellino, la tiza y la tachuela. */
    private fun DrawScope.hoja(e: EstadoPestana, f: FormasPestanaRenacimiento, piel: Color, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val sombra = if (oscuro) SOMBRA_NOCHE else SOMBRA_DIA
        // La carta tinta es papel teñido: algo más clara y mate que el cuero de los volúmenes; de noche se apaga poco.
        val papel = if (oscuro) mezcla(mezcla(piel, P.PAPEL, 0.1f), P.NOCHE, 0.14f) else mezcla(piel, P.PAPEL, 0.12f)
        translate(1.2f * u, 1.6f * u) { drawPath(f.hoja, sombra) }
        drawPath(f.hoja, f.piel(papel))
        drawPath(f.orejaSombra, sombra.copy(alpha = 0.35f))
        drawPath(f.oreja, mezcla(papel, P.PAPEL, 0.4f))
        drawPath(f.hoja, mezcla(papel, P.SEPIA, 0.45f).copy(alpha = 0.6f), style = Stroke(0.6f * u))
        // El trazo de tiza blanca, debajo del cartellino.
        drawPath(f.tiza, P.BIACCA.copy(alpha = if (oscuro) 0.6f else 0.75f), style = Stroke(1.1f * u, cap = StrokeCap.Round))
        // El cartellino pegado, con la letra de la semana en sanguina y el día en sepia.
        val c = f.cartellino
        drawPath(f.cartellinoForma, if (oscuro) mezcla(P.CARTELLINO, P.AMBAR, 0.08f) else P.CARTELLINO)
        drawPath(f.filete, ROJA.copy(alpha = 0.5f), style = Stroke(0.45f * u))
        texto(medidor, e.semana, Rect(c.left, c.top + 0.6f * u, c.right, c.top + 8.4f * u), ROJA, 8.5f, oscuro)
        texto(medidor, e.dia, Rect(c.left + 1f * u, c.top + 8.6f * u, c.right - 1f * u, c.bottom - 0.6f * u), TINTA, 15f, oscuro)
        // La tachuela de hierro, con su sombra y su brillo.
        val o = f.tachuela
        drawCircle(sombra, 2f * u, o + Offset(0.7f * u, 0.9f * u))
        drawCircle(if (oscuro) Color(0xFF3A332E) else Color(0xFF4A4038), 2f * u, o)
        drawCircle(Color.White.copy(alpha = if (oscuro) 0.3f else 0.55f), 0.7f * u, o - Offset(0.6f * u, 0.6f * u))
    }

    /** El recorte de papel sin teñir, sin ánimo: rasgado arriba, sin tachuela, con la letra y el día escritos directo. */
    private fun DrawScope.recorte(e: EstadoPestana, f: FormasPestanaRenacimiento, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val sombra = if (oscuro) SOMBRA_NOCHE else SOMBRA_DIA
        translate(1.2f * u, 1.6f * u) { drawPath(f.recorte, sombra) }
        drawPath(f.recorte, f.luzRecorte)
        drawPath(f.renglones, P.CAL_OSC.copy(alpha = 0.6f), style = Stroke(0.5f * u))
        drawPath(f.rasgado, P.BIACCA.copy(alpha = 0.8f), style = Stroke(1f * u))
        drawPath(f.recorte, (if (oscuro) P.NOCHE else P.CAL_OSC).copy(alpha = 0.55f), style = Stroke(0.5f * u))
        texto(medidor, e.semana, Rect(8f * u, 20.5f * u, 36f * u, 27.5f * u), ROJA, 8.5f, oscuro)
        texto(medidor, e.dia, Rect(8f * u, 27f * u, 36f * u, 46f * u), TINTA, 16f, oscuro)
    }

    // ---------------------------------------------------------------- el rótulo del mes

    /** Lo de un rótulo ya medido: el texto, el cartellino a su medida y su borde. */
    private class RotuloRenacimiento(val capa: TextLayoutResult, val cartel: Rect, val forma: Path)

    /** El listón de nogal, armado una vez por ancho y modo: su pincel y sus vetas. */
    private class ListonRenacimiento(val w: Float, val h: Float, val oscuro: Boolean, u: Float) {
        val r = Rect(0f, 9f * u, w, 26f * u)
        val madera: Brush = Brush.verticalGradient(
            if (oscuro) listOf(mezcla(P.NOGAL_LUZ, P.NOCHE, 0.35f), mezcla(P.NOGAL, P.NOCHE, 0.4f), mezcla(P.NOGAL_OSC, P.NOCHE, 0.5f))
            else listOf(mezcla(P.NOGAL_LUZ, P.SOL, 0.2f), P.NOGAL, P.NOGAL_OSC), r.top, r.bottom)
        val vetas = Path().apply {
            for (k in 0 until 6) {
                val y = r.top + 2f * u + (r.height - 4f * u) * (k + azar(6710, k)) / 6f
                moveTo(0f, y)
                var x = 0f; var j = 0
                while (x < w) { val nx = x + (30f + 30f * azar(6711, j + k * 50)) * u; quadraticTo((x + nx) / 2f, y + (azar(6712, j + k * 50) - 0.5f) * 2.4f * u, nx, y); x = nx; j++ }
            }
        }
    }

    private var liston: ListonRenacimiento? = null
    private val rotulos = arrayOf(HashMap<String, RotuloRenacimiento>(), HashMap<String, RotuloRenacimiento>())
    private val claveRotulos = FloatArray(3)

    fun DrawScope.rotuloMes(texto: String, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val l = liston?.takeIf { it.w == w && it.h == h && it.oscuro == oscuro } ?: ListonRenacimiento(w, h, oscuro, u).also { liston = it }
        val k = claveRotulos
        if (k[0] != density || k[1] != fontScale || k[2] != w) { rotulos.forEach { it.clear() }; k[0] = density; k[1] = fontScale; k[2] = w }
        val mapa = rotulos[if (oscuro) 1 else 0]
        val tinta = if (oscuro) Color(0xFF2A1A0E) else P.SEPIA
        val rot = mapa[texto] ?: run {
            val caja = Rect(26f * u, 6f * u, w - 26f * u, 29f * u)
            val capa = capaEn(medidor, texto, caja, P.LETRA, tinta, 16f, peso = FontWeight.Bold, minimo = 10f) ?: return
            val ancho = minOf(w - 28f * u, capa.size.width + 40f * u)
            val cartel = Rect(w / 2f - ancho / 2f, 5f * u, w / 2f + ancho / 2f, 29.5f * u)
            RotuloRenacimiento(capa, cartel, contornoIrregular(cartel, 6713 + texto.length, 40, 0.012f)).also { mapa[texto] = it }
        }
        val sombra = if (oscuro) SOMBRA_NOCHE else SOMBRA_DIA
        // El listón: la madera, sus vetas, el filo de luz arriba y su sombra abajo.
        drawRect(sombra.copy(alpha = 0.3f), Offset(0f, l.r.bottom), Size(w, 2.4f * u))
        drawRect(l.madera, l.r.topLeft, l.r.size)
        drawPath(l.vetas, P.VETA.copy(alpha = if (oscuro) 0.3f else 0.35f), style = Stroke(0.6f * u))
        drawRect((if (oscuro) P.LLAMA else P.SOL).copy(alpha = if (oscuro) 0.25f else 0.4f), l.r.topLeft, Size(w, 0.8f * u))
        // El cartellino pegado: su sombra, el papel, la cola de los bordes, el doble filete de sanguina y el mes.
        val c = rot.cartel
        translate(1f * u, 1.4f * u) { drawPath(rot.forma, sombra.copy(alpha = 0.4f)) }
        drawPath(rot.forma, if (oscuro) Brush.horizontalGradient(listOf(mezcla(P.CARTELLINO, P.FRIA, 0.18f), mezcla(P.CARTELLINO, P.AMBAR, 0.1f)), c.left, c.right)
            else Brush.horizontalGradient(listOf(mezcla(P.CARTELLINO, P.SOL, 0.4f), P.CARTELLINO, mezcla(P.CARTELLINO, P.CAL_OSC, 0.25f)), c.left, c.right))
        drawPath(rot.forma, mezcla(P.CARTELLINO, P.OCRA, 0.6f).copy(alpha = 0.45f), style = Stroke(1.4f * u))
        val m = c.deflate(2.6f * u)
        drawRect(ROJA.copy(alpha = 0.5f), m.topLeft, m.size, style = Stroke(0.5f * u))
        val capa = rot.capa
        drawText(capa, topLeft = Offset(c.center.x - capa.size.width / 2f, c.center.y - capa.size.height / 2f))
    }
}
