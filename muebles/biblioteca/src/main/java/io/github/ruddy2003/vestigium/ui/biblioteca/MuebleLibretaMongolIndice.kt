package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import io.github.ruddy2003.vestigium.ui.LetraExtra
import io.github.ruddy2003.vestigium.ui.biblioteca.TintaLibretaMongol as T
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.LUZ_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.SOMBRA_MUEBLE
import kotlin.math.ceil

/**
 * Los caminos de una pestaña de Mongol, armados una vez por tamaño: la funda de fieltro de pie (su cara, la solapa abierta detrás,
 * el pespunte), el rollito de papel que asoma arriba con su perilla, la tablilla de abedul cosida; y, para los días sin ánimo, el
 * mandato suelto (el rollito tumbado con su tira que cuelga hasta el rizo).
 */
private class FormasPestanaMongol(val w: Float, val h: Float, private val u: Float) {
    /** La cara de la funda: más de la mitad de la pestaña; se ensancha un poco abajo, con las esquinas redondas. */
    val funda = Path().apply {
        moveTo(5.5f * u, 14f * u); lineTo(38.5f * u, 14f * u); lineTo(40f * u, 50.5f * u)
        quadraticTo(40.2f * u, 54.6f * u, 36f * u, 54.6f * u); lineTo(8f * u, 54.6f * u)
        quadraticTo(3.8f * u, 54.6f * u, 4f * u, 50.5f * u); close()
    }
    val caja = Rect(4f * u, 14f * u, 40f * u, 54.6f * u)
    /** La solapa abierta detrás (se le ve el revés del fieltro) y el dobladillo de la boca de la funda. */
    val solapa = Path().apply {
        moveTo(8f * u, 14.5f * u); lineTo(8.6f * u, 8.5f * u); quadraticTo(22f * u, 4.2f * u, 35.4f * u, 8.5f * u); lineTo(36f * u, 14.5f * u); close()
    }
    val boca = Rect(5.5f * u, 14f * u, 38.5f * u, 16.4f * u)
    val silueta = Path().apply { addPath(funda); addPath(solapa) }
    /** El pespunte de los lados y del fondo. */
    val pespunte = Path().apply {
        moveTo(7.6f * u, 17.5f * u); lineTo(6.8f * u, 50.4f * u); quadraticTo(6.8f * u, 52.2f * u, 9f * u, 52.2f * u); lineTo(35f * u, 52.2f * u)
        quadraticTo(37.2f * u, 52.2f * u, 37.2f * u, 50.4f * u); lineTo(36.4f * u, 17.5f * u)
    }
    /** El rollito de pie que asoma por la boca: el cuerpo, la boca de arriba con su espiral, la vara y la perilla. */
    val rollo = Rect(13.5f * u, 7f * u, 30.5f * u, 15f * u)
    val rolloBoca = Rect(13.5f * u, 5.4f * u, 30.5f * u, 8.6f * u)
    val espiral = Path().apply {
        listOf(0.72f, 0.48f, 0.26f).forEach { f ->
            val c = rolloBoca.center
            addOval(Rect(c.x - rolloBoca.width / 2 * f, c.y - rolloBoca.height / 2 * f, c.x + rolloBoca.width / 2 * f, c.y + rolloBoca.height / 2 * f))
        }
    }
    val vara = Rect(21f * u, 3.8f * u, 23f * u, 7f * u)
    val perilla = Rect(19.2f * u, 0.8f * u, 24.8f * u, 5f * u)
    /** La tablilla de abedul cosida en la cara, con la letra de la semana y el día. */
    val tablilla = Rect(12.6f * u, 22.6f * u, 31.4f * u, 48.2f * u)
    val cajaSemana = Rect(tablilla.left, tablilla.top + 0.8f * u, tablilla.right, tablilla.top + 8.2f * u)
    val cajaDia = Rect(tablilla.left - 0.6f * u, tablilla.top + 7f * u, tablilla.right + 0.6f * u, tablilla.bottom - 0.8f * u)
    /** Las cuatro puntadas en cruz que la cosen, y las lenticelas de la corteza, en sus esquinas (lejos de la letra). */
    val puntadas = Path().apply {
        listOf(tablilla.topLeft + Offset(1.6f * u, 1.6f * u), tablilla.topRight + Offset(-1.6f * u, 1.6f * u),
            tablilla.bottomLeft + Offset(1.6f * u, -1.6f * u), tablilla.bottomRight + Offset(-1.6f * u, -1.6f * u)).forEach { p ->
            moveTo(p.x - 0.9f * u, p.y - 0.9f * u); lineTo(p.x + 0.9f * u, p.y + 0.9f * u)
            moveTo(p.x + 0.9f * u, p.y - 0.9f * u); lineTo(p.x - 0.9f * u, p.y + 0.9f * u)
        }
    }
    val lenticelas = Path().apply {
        moveTo(tablilla.left + 4f * u, tablilla.top + 2f * u); lineTo(tablilla.left + 7f * u, tablilla.top + 2f * u)
        moveTo(tablilla.right - 8f * u, tablilla.bottom - 2.2f * u); lineTo(tablilla.right - 4f * u, tablilla.bottom - 2.2f * u)
        moveTo(tablilla.left + 3f * u, tablilla.bottom - 2.4f * u); lineTo(tablilla.left + 5f * u, tablilla.bottom - 2.4f * u)
    }

    /** La luz en la funda: de día, el toono arriba a la izquierda; de noche, la luna a la izquierda y la lámpara a la derecha. */
    val brillo = arrayOf(
        Brush.horizontalGradient(0f to LUZ_MUEBLE.copy(alpha = 0.26f), 0.4f to Color.Transparent, 1f to SOMBRA_MUEBLE.copy(alpha = 0.24f), startX = caja.left, endX = caja.right),
        Brush.horizontalGradient(0f to T.LUNA.copy(alpha = 0.2f), 0.45f to Color.Transparent, 1f to T.LLAMA.copy(alpha = 0.2f), startX = caja.left, endX = caja.right))
    val pie = arrayOf(
        Brush.verticalGradient(0.55f to Color.Transparent, 1f to SOMBRA_MUEBLE.copy(alpha = 0.24f), startY = caja.top, endY = caja.bottom),
        Brush.verticalGradient(0.55f to Color.Transparent, 1f to T.NOCHE.copy(alpha = 0.36f), startY = caja.top, endY = caja.bottom))
    val bocaSombra = arrayOf(
        Brush.verticalGradient(listOf(SOMBRA_MUEBLE.copy(alpha = 0.3f), Color.Transparent), boca.bottom, boca.bottom + 4f * u),
        Brush.verticalGradient(listOf(T.NOCHE.copy(alpha = 0.45f), Color.Transparent), boca.bottom, boca.bottom + 4f * u))
    val rolloLuz = arrayOf(
        Brush.horizontalGradient(0f to LUZ_MUEBLE.copy(alpha = 0.4f), 0.45f to Color.Transparent, 1f to SOMBRA_MUEBLE.copy(alpha = 0.3f), startX = rollo.left, endX = rollo.right),
        Brush.horizontalGradient(0f to T.LUNA.copy(alpha = 0.3f), 0.45f to Color.Transparent, 1f to T.LLAMA.copy(alpha = 0.3f), startX = rollo.left, endX = rollo.right))

    // ------------------------------------------------ el mandato suelto (sin ánimo)

    /** El rollito tumbado arriba, con sus dos perillas, y la tira que cuelga combada hasta su rizo. */
    val sueltoRollo = Rect(9.5f * u, 5f * u, 34.5f * u, 15f * u)
    val sueltoCanto = Rect(7.8f * u, 5f * u, 11.2f * u, 15f * u)
    val sueltoPerillas = listOf(Rect(2.6f * u, 7.2f * u, 7.4f * u, 12.8f * u), Rect(36.6f * u, 7.2f * u, 41.4f * u, 12.8f * u))
    val sueltoVaras = listOf(Rect(6.6f * u, 9.2f * u, 9.6f * u, 10.8f * u), Rect(34.4f * u, 9.2f * u, 37.4f * u, 10.8f * u))
    val tira = Path().apply {
        moveTo(11.5f * u, 13.5f * u); lineTo(32.5f * u, 13.5f * u); quadraticTo(33.6f * u, 31f * u, 32.5f * u, 48.5f * u)
        lineTo(11.5f * u, 48.5f * u); quadraticTo(11f * u, 31f * u, 11.5f * u, 13.5f * u); close()
    }
    val tiraSombra = Path().apply { addPath(tira, Offset(1.4f * u, 1.2f * u)); addRect(Rect(12.9f * u, 47.4f * u, 34.4f * u, 55.4f * u)) }
    val rizo = Rect(11.5f * u, 47.4f * u, 32.6f * u, 54.2f * u)
    val rizoCanto = Rect(11.5f * u, 47.4f * u, 14f * u, 54.2f * u)
    val tiraLuz = arrayOf(
        Brush.horizontalGradient(0f to LUZ_MUEBLE.copy(alpha = 0.3f), 0.5f to Color.Transparent, 1f to SOMBRA_MUEBLE.copy(alpha = 0.14f), startX = 11f * u, endX = 34f * u),
        Brush.horizontalGradient(0f to T.LUNA.copy(alpha = 0.18f), 0.5f to Color.Transparent, 1f to T.LLAMA.copy(alpha = 0.2f), startX = 11f * u, endX = 34f * u))
    val rizoLuz = arrayOf(
        Brush.verticalGradient(0f to LUZ_MUEBLE.copy(alpha = 0.4f), 0.4f to Color.Transparent, 1f to SOMBRA_MUEBLE.copy(alpha = 0.34f), startY = rizo.top, endY = rizo.bottom),
        Brush.verticalGradient(0f to T.LUNA.copy(alpha = 0.26f), 0.4f to Color.Transparent, 1f to T.NOCHE.copy(alpha = 0.5f), startY = rizo.top, endY = rizo.bottom))
    val sueltoLuz = arrayOf(
        Brush.verticalGradient(0f to Color.Transparent, 0.2f to LUZ_MUEBLE.copy(alpha = 0.45f), 0.5f to Color.Transparent, 1f to SOMBRA_MUEBLE.copy(alpha = 0.34f), startY = sueltoRollo.top, endY = sueltoRollo.bottom),
        Brush.verticalGradient(0f to Color.Transparent, 0.2f to T.LUNA.copy(alpha = 0.3f), 0.5f to Color.Transparent, 1f to T.NOCHE.copy(alpha = 0.5f), startY = sueltoRollo.top, endY = sueltoRollo.bottom))
    /** Unas columnas cortas de trazos abajo en la tira, lejos del día. */
    val sueltoEscrito = Path().apply {
        listOf(14.5f, 18.5f, 26f, 29.5f).forEachIndexed { i, x ->
            moveTo(x * u, (41.5f + i % 2) * u); lineTo(x * u, (44.5f + i % 2) * u)
            if (i % 2 == 0) { moveTo(x * u, 45.8f * u); lineTo(x * u, 47.2f * u) }
        }
    }
    val sueltoSemana = Rect(11.5f * u, 16.5f * u, 32.5f * u, 24.5f * u)
    val sueltoDia = Rect(11f * u, 23.5f * u, 33f * u, 41f * u)
}

/**
 * El índice de la libreta de Mongol. Cada día, un mandato guardado en su funda de fieltro teñida del color del ánimo (los tintes del
 * estante), de pie, que llena más de la mitad de la pestaña: la solapa abierta detrás, el pespunte, el rollito de papel que asoma por
 * la boca con su perilla bermellón y la tablilla de abedul cosida con la letra de la semana y el día. Sin ánimo, el mandato suelto,
 * sin funda: el rollito tumbado con su tira de papel desenrollada colgando hasta el rizo, con el día escrito en ella (la forma lo
 * dice, no solo el color). El rótulo del mes es la tabla pintada de la mesa con el rótulo de papel.
 */
internal object IndiceLibretaMongol {
    private val LETRA = LetraExtra.filosofo
    private var formas: FormasPestanaMongol? = null

    private fun formas(w: Float, h: Float, u: Float): FormasPestanaMongol =
        formas?.takeIf { it.w == w && it.h == h } ?: FormasPestanaMongol(w, h, u).also { formas = it }

    // Los colores, uno por modo (de día, de noche): el abedul y el papel casi no se apagan, para que el día se lea siempre.
    private val abedules = arrayOf(mezcla(T.ABEDUL, LUZ_MUEBLE, 0.15f), mezcla(mezcla(T.ABEDUL, T.NOCHE, 0.16f), T.LLAMA, 0.06f))
    private val papeles = arrayOf(T.PAPEL, mezcla(mezcla(T.PAPEL, T.NOCHE, 0.2f), T.LLAMA, 0.06f))
    private val papelesOsc = arrayOf(mezcla(T.PAPEL_OSC, SOMBRA_MUEBLE, 0.1f), mezcla(T.PAPEL_OSC, T.NOCHE, 0.4f))
    private val cantos = arrayOf(mezcla(T.PAPEL_CANTO, LUZ_MUEBLE, 0.2f), mezcla(mezcla(T.PAPEL_CANTO, T.NOCHE, 0.35f), T.LUNA, 0.14f))
    private val tintas = arrayOf(T.TINTA, T.TINTA)
    private val sombras = arrayOf(SOMBRA_MUEBLE.copy(alpha = 0.3f), Color.Black.copy(alpha = 0.55f))
    private val rayas = arrayOf(SOMBRA_MUEBLE.copy(alpha = 0.3f), T.NOCHE.copy(alpha = 0.5f))
    private val hilos = arrayOf(T.PESPUNTE.copy(alpha = 0.85f), mezcla(T.PESPUNTE, T.NOCHE, 0.3f).copy(alpha = 0.85f))
    private val crudos = arrayOf(mezcla(T.CUERO, T.CRUDO, 0.3f), mezcla(T.CUERO, T.NOCHE, 0.2f))
    private val lenticelas = arrayOf(T.LENTICELA.copy(alpha = 0.6f), T.LENTICELA.copy(alpha = 0.6f))
    private val bermellones = arrayOf(T.BERMELLON, mezcla(T.BERMELLON, T.NOCHE, 0.25f))
    private val oros = arrayOf(T.ORO, mezcla(T.ORO, T.NOCHE, 0.25f))
    private val alerces = arrayOf(T.ALERCE, mezcla(T.ALERCE, T.NOCHE, 0.3f))
    private val filos = arrayOf(LUZ_MUEBLE.copy(alpha = 0.6f), T.LUNA.copy(alpha = 0.5f))
    private val escritos = arrayOf(T.TINTA.copy(alpha = 0.5f), T.TINTA.copy(alpha = 0.55f))

    /** El fieltro del ánimo, su revés (la solapa) y su dobladillo, por ánimo y modo: hay pocos ánimos y se guardan. */
    private val fieltros = HashMap<Long, Color>()
    private fun fieltro(t: Color, m: Int, que: Int): Color {
        val k = (t.value.toLong() * 8) + m * 4 + que
        return fieltros[k] ?: run {
            val base = fieltroDelAnimo(tonoDeDiaMongol(t, m == 1) ?: t)
            val f = if (m == 1) mezcla(mezcla(base, T.NOCHE, 0.22f), T.LLAMA, 0.05f) else base
            when (que) { 0 -> f; 1 -> mezcla(f, if (m == 1) Color.Black else SOMBRA_MUEBLE, 0.36f); else -> mezcla(f, if (m == 1) Color.Black else SOMBRA_MUEBLE, 0.22f) }
        }.also { if (fieltros.size > 96) fieltros.clear(); fieltros[k] = it }
    }

    /** Los textos ya medidos (el color se pone al pintar); se vacían si cambian la escala o el tamaño de la pestaña. */
    private val medidas = HashMap<String, TextLayoutResult>()
    private val claveMedidas = FloatArray(3)

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, tinta: Color, tam: Float, ancho: Float, peso: FontWeight) {
        val k = claveMedidas
        if (k[0] != density || k[1] != fontScale || k[2] != ancho) { medidas.clear(); k[0] = density; k[1] = fontScale; k[2] = ancho }
        val clave = "$tam:${caja.width}:$texto"
        val capa = medidas[clave] ?: (capaEn(medidor, texto, caja, LETRA, tinta, tam, peso = peso, minimo = tam * 0.55f) ?: return)
            .also { if (medidas.size > 200) medidas.clear(); medidas[clave] = it }
        drawText(capa, color = tinta, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    /** Lo que no depende del ánimo, pintado una vez por tamaño y modo (con ánimo, lo de encima del fieltro; sin ánimo, todo). */
    private val capas = arrayOfNulls<ImageBitmap>(4)
    private val claveCapas = FloatArray(3)

    private fun DrawScope.capa(i: Int, pinta: DrawScope.() -> Unit): ImageBitmap {
        val k = claveCapas
        if (k[0] != size.width || k[1] != size.height || k[2] != density) { capas.fill(null); k[0] = size.width; k[1] = size.height; k[2] = density }
        return capas[i] ?: ImageBitmap(ceil(size.width).toInt(), ceil(size.height).toInt()).also { img ->
            CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(img), Size(img.width.toFloat(), img.height.toFloat()), pinta)
            capas[i] = img
        }
    }

    /** Lo de encima del fieltro: la luz, el dobladillo, el pespunte, el rollito que asoma y la tablilla cosida. */
    private fun DrawScope.encima(f: FormasPestanaMongol, m: Int) {
        val u = density
        clipPath(f.funda) {
            drawRect(f.brillo[m], f.caja.topLeft, f.caja.size)
            drawRect(f.pie[m], f.caja.topLeft, f.caja.size)
            drawRect(f.bocaSombra[m], f.caja.topLeft, f.caja.size)
        }
        drawPath(f.pespunte, hilos[m], style = Stroke(0.7f * u, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.2f * u, 1.5f * u))))
        drawLine(filos[m], Offset(f.caja.left + 1.4f * u, f.boca.bottom), Offset(f.caja.left + 0.2f * u, f.caja.bottom - 4f * u), 0.7f * u)
        // El rollito de pie: el cuerpo de papel, su boca con la espiral, la vara y la perilla.
        drawRect(papeles[m], f.rollo.topLeft, f.rollo.size)
        drawRect(f.rolloLuz[m], f.rollo.topLeft, f.rollo.size)
        drawOval(cantos[m], f.rolloBoca.topLeft, f.rolloBoca.size)
        drawPath(f.espiral, rayas[m], style = Stroke(0.45f * u))
        drawRect(alerces[m], f.vara.topLeft, f.vara.size)
        drawOval(bermellones[m], f.perilla.topLeft, f.perilla.size)
        drawLine(oros[m], Offset(f.perilla.left + 0.6f * u, f.perilla.bottom - 1f * u), Offset(f.perilla.right - 0.6f * u, f.perilla.bottom - 1f * u), 0.9f * u)
        drawCircle(filos[m], 0.8f * u, Offset(f.perilla.left + 1.8f * u, f.perilla.top + 1.2f * u))
        // La tablilla de abedul: su sombra, la corteza, las puntadas en cruz y las lenticelas.
        translate(if (m == 1) -0.9f * u else 1f * u, 1.1f * u) { drawRect(sombras[m], f.tablilla.topLeft, f.tablilla.size) }
        drawRect(abedules[m], f.tablilla.topLeft, f.tablilla.size)
        drawLine(filos[m], f.tablilla.topLeft, f.tablilla.topRight, 0.6f * u)
        drawPath(f.lenticelas, lenticelas[m], style = Stroke(0.6f * u))
        drawPath(f.puntadas, crudos[m], style = Stroke(0.7f * u, cap = StrokeCap.Round))
    }

    /** Sin ánimo: el mandato suelto, el rollito tumbado con su tira colgando hasta el rizo. */
    private fun DrawScope.suelto(f: FormasPestanaMongol, m: Int) {
        val u = density
        drawPath(f.tiraSombra, sombras[m])
        drawPath(f.tira, papeles[m])
        drawPath(f.tira, f.tiraLuz[m])
        drawPath(f.sueltoEscrito, escritos[m], style = Stroke(0.8f * u, cap = StrokeCap.Round))
        drawRect(papelesOsc[m], f.rizo.topLeft, f.rizo.size)
        drawRect(f.rizoLuz[m], f.rizo.topLeft, f.rizo.size)
        drawOval(cantos[m], f.rizoCanto.topLeft, f.rizoCanto.size)
        drawLine(rayas[m], Offset(f.rizo.left + 2.5f * u, f.rizo.top + 0.8f * u), Offset(f.rizo.right - 1f * u, f.rizo.top + 0.8f * u), 0.5f * u)
        f.sueltoVaras.forEach { drawRect(alerces[m], it.topLeft, it.size) }
        f.sueltoPerillas.forEach { r ->
            drawOval(bermellones[m], r.topLeft, r.size)
            drawLine(oros[m], Offset(r.center.x, r.top + 0.6f * u), Offset(r.center.x, r.bottom - 0.6f * u), 0.9f * u)
        }
        drawRect(papeles[m], f.sueltoRollo.topLeft, f.sueltoRollo.size)
        drawRect(f.sueltoLuz[m], f.sueltoRollo.topLeft, f.sueltoRollo.size)
        drawOval(cantos[m], f.sueltoCanto.topLeft, f.sueltoCanto.size)
        drawOval(rayas[m], f.sueltoCanto.deflate(1.4f * u).topLeft, f.sueltoCanto.deflate(1.4f * u).size, style = Stroke(0.45f * u))
        drawLine(filos[m], Offset(f.sueltoRollo.left, f.sueltoRollo.top + 1.2f * u), Offset(f.sueltoRollo.right, f.sueltoRollo.top + 1.2f * u), 0.6f * u)
    }

    fun DrawScope.pestana(e: EstadoPestana, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val f = formas(w, h, u)
        val m = if (oscuro) 1 else 0
        val tono = e.tono
        if (tono != null) {
            // La funda: su sombra, la solapa (el revés del fieltro), la cara del color del ánimo y su dobladillo; encima, lo fijo.
            translate(if (oscuro) -1.2f * u else 1.3f * u, 1.4f * u) { drawPath(f.silueta, sombras[m]) }
            drawPath(f.solapa, fieltro(tono, m, 1))
            drawPath(f.funda, fieltro(tono, m, 0))
            drawRect(fieltro(tono, m, 2), f.boca.topLeft, f.boca.size)
            drawImage(capa(m) { encima(f, m) })
            texto(medidor, e.semana, f.cajaSemana, tintas[m], 8.5f, w, FontWeight.Bold)
            texto(medidor, e.dia, f.cajaDia, tintas[m], 16f, w, FontWeight.Bold)
        } else {
            drawImage(capa(2 + m) { suelto(f, m) })
            texto(medidor, e.semana, f.sueltoSemana, tintas[m], 8.5f, w, FontWeight.Bold)
            texto(medidor, e.dia, f.sueltoDia, tintas[m], 16f, w, FontWeight.Bold)
        }
    }

    // ---------------------------------------------------------------- el rótulo del mes

    /** La tabla pintada, sin el mes, una vez por tamaño y modo. */
    private val tablas = arrayOfNulls<ImageBitmap>(2)
    private val claveTablas = FloatArray(3)

    /**
     * El rótulo de un mes: la tabla pintada de la mesa a todo el ancho (bermellón, con su filete de oro arriba y abajo y una fila de
     * tableros de añil, cada uno con su rombo escalonado crema) y, en medio, el rótulo de papel con su filete de añil y el mes.
     */
    fun DrawScope.rotuloMes(texto: String, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val m = if (oscuro) 1 else 0
        val k = claveTablas
        if (k[0] != w || k[1] != h || k[2] != density) { tablas.fill(null); k[0] = w; k[1] = h; k[2] = density }
        val img = tablas[m] ?: ImageBitmap(ceil(w).toInt(), ceil(h).toInt()).also { img ->
            CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(img), Size(img.width.toFloat(), img.height.toFloat())) { tabla(m) }
            tablas[m] = img
        }
        drawImage(img)
        // El mes, medido una vez por tamaño y escala (aparte de los días: sus medidas no se pisan).
        val caja = rotuloCaja(w, h, u).deflate(3.4f * u)
        val clave = "$w:$density:$fontScale:$texto"
        val capa = meses[clave] ?: (capaEn(medidor, texto, caja, LETRA, tintas[m], 13.5f, peso = FontWeight.Bold, minimo = 8f) ?: return)
            .also { if (meses.size > 40) meses.clear(); meses[clave] = it }
        drawText(capa, color = tintas[m], topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    private val meses = HashMap<String, TextLayoutResult>()

    /** El rótulo de papel, casi a todo el ancho: el mes del tema y el común son largos. */
    private fun rotuloCaja(w: Float, h: Float, u: Float) = Rect(31f * u, 5.5f * u, w - 31f * u, h - 5f * u)

    private fun DrawScope.tabla(m: Int) {
        val u = density
        val w = size.width; val h = size.height
        val noche = m == 1
        fun c(x: Color, luz: Float = 0f) = if (noche) mezcla(mezcla(x, T.NOCHE, 0.38f), T.LLAMA, 0.04f + luz) else mezcla(x, LUZ_MUEBLE, luz)
        val tabla = Rect(0f, 3f * u, w, h - 3f * u)
        drawRect(sombras[m], Offset(tabla.left, tabla.top + 1.6f * u), tabla.size)
        drawRect(Brush.horizontalGradient(listOf(c(T.BERMELLON, 0.06f), c(T.BERMELLON), mezcla(c(T.BERMELLON), SOMBRA_MUEBLE, 0.14f)), 0f, w), tabla.topLeft, tabla.size)
        // El canto de arriba (a la luz), los filetes de oro y la pintura gastada en el canto.
        drawRect(c(T.NARANJA, 0.1f), tabla.topLeft, Size(w, 2.2f * u))
        drawLine(c(T.ORO), Offset(0f, tabla.top + 3.6f * u), Offset(w, tabla.top + 3.6f * u), 0.9f * u)
        drawLine(c(T.ORO), Offset(0f, tabla.bottom - 2.4f * u), Offset(w, tabla.bottom - 2.4f * u), 0.9f * u)
        drawRect(if (noche) T.NOCHE.copy(alpha = 0.5f) else SOMBRA_MUEBLE.copy(alpha = 0.3f), Offset(0f, tabla.bottom - 1f * u), Size(w, 1f * u))
        for (i in 0 until (w / (60f * u)).toInt() + 1) {
            val x = (i * 61f + 17f) * u
            drawOval(c(T.ALERCE).copy(alpha = 0.5f), Offset(x, tabla.top + 0.4f * u), Size((4f + (i % 3) * 3f) * u, 1.4f * u))
        }
        // Los tableros de añil con su rombo escalonado crema, a los dos lados del rótulo.
        val r = rotuloCaja(w, h, u)
        val alto = tabla.height - 10f * u
        val y0 = tabla.top + 5.4f * u
        val ancho = 21f * u; val hueco = 5f * u
        listOf(-1f, 1f).forEach { lado ->
            var x = if (lado < 0) r.left - hueco - ancho else r.right + hueco
            while (if (lado < 0) x > 2f * u else x + ancho < w - 2f * u) {
                val t = Rect(x, y0, x + ancho, y0 + alto)
                drawRect(c(T.ANIL), t.topLeft, t.size)
                drawRect(sombras[m], t.topLeft, Size(t.width, 1.3f * u))
                drawRect(c(T.ORO), t.topLeft, t.size, style = Stroke(0.9f * u))
                drawPath(romboEscalonadoMongol(t.center, minOf(alto * 0.36f, 6.5f * u), 3), c(mezcla(T.FIELTRO, T.ORO, 0.1f)))
                drawCircle(c(T.BERMELLON), 1.2f * u, t.center)
                x += lado * (ancho + hueco)
            }
        }
        // El rótulo de papel pegado, con su sombra, su filete de añil y el canto de arriba en luz.
        drawRect(sombras[m], r.topLeft + Offset(if (noche) -1.2f * u else 1.3f * u, 1.4f * u), r.size)
        val papel = if (noche) mezcla(mezcla(T.ROTULO, T.NOCHE, 0.16f), T.LLAMA, 0.06f) else T.ROTULO
        drawRect(Brush.horizontalGradient(listOf(papel, mezcla(papel, SOMBRA_MUEBLE, 0.08f)), r.left, r.right), r.topLeft, r.size)
        drawLine(filos[m], r.topLeft, r.topRight, 0.6f * u)
        drawRect(c(T.ANIL), r.deflate(2f * u).topLeft, r.deflate(2f * u).size, style = Stroke(0.7f * u))
    }
}
