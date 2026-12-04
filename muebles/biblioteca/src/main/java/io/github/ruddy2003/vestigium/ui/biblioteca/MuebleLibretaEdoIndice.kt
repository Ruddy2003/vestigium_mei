package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import io.github.ruddy2003.vestigium.ui.LetraExtra
import io.github.ruddy2003.vestigium.ui.biblioteca.TintaLibretaEdo as T
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.LUZ_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.SOMBRA_MUEBLE
import kotlin.math.ceil

/**
 * Los caminos y los pinceles de una pestaña de Edo, armados una vez por tamaño: el cuadernito cosido cerrado (la tapa de delante,
 * el bloque de hojas con sus pliegues en la cabeza y sus cantos en el lomo, la tapa de atrás, las puntadas y las esquinas de seda)
 * y la hoja doblada suelta, de pie y un poco abierta, de los días sin ánimo.
 */
private class FormasPestanaEdo(val w: Float, val h: Float, private val u: Float) {
    private fun atras(p: Offset, d: Float) = Offset(p.x + 0.55f * d * u, p.y - 0.5f * d * u)

    /** La cara de la tapa de delante: más de la mitad de la pestaña. */
    val cara = Rect(4f * u, 9.5f * u, 36f * u, 54.5f * u)
    private val tapa = 1f
    private val hojas = 4.2f

    /** La franja en L (cabeza y lomo) entre dos honduras detrás de la cara. */
    private fun banda(d0: Float, d1: Float): Path {
        val a = atras(cara.topLeft, d0); val b = atras(cara.topLeft, d1); val c = atras(cara.topRight, d1)
        val d = atras(cara.bottomRight, d1); val e = atras(cara.bottomRight, d0); val f = atras(cara.topRight, d0)
        return poliLibretaEdo(a.x, a.y, b.x, b.y, c.x, c.y, d.x, d.y, e.x, e.y, f.x, f.y)
    }

    val tapaDelante = banda(0f, tapa)
    val bloque = banda(tapa, tapa + hojas)
    val tapaAtras = banda(tapa + hojas, 2 * tapa + hojas)
    /** El lomo de las hojas (mira a la derecha), para pintarlo un paso más hondo que la cabeza. */
    val lomo = atras(cara.topRight, tapa).let { a -> atras(cara.topRight, tapa + hojas).let { b -> atras(cara.bottomRight, tapa + hojas).let { c ->
        atras(cara.bottomRight, tapa).let { d -> poliLibretaEdo(a.x, a.y, b.x, b.y, c.x, c.y, d.x, d.y) } } } }
    /** Los pliegues de las hojas en la cabeza y sus cantos en el lomo. */
    val pliegues = Path().apply {
        for (i in 1 until 4) {
            val d = tapa + hojas * i / 4
            val a = atras(cara.topLeft, d); val b = atras(cara.topRight, d); val c = atras(cara.bottomRight, d)
            moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y)
        }
    }
    val silueta = Path().apply {
        val d = 2 * tapa + hojas
        val a = atras(cara.topLeft, d); val b = atras(cara.topRight, d); val c = atras(cara.bottomRight, d)
        addPath(poliLibretaEdo(cara.left, cara.top, a.x, a.y, b.x, b.y, c.x, c.y, cara.right, cara.bottom, cara.left, cara.bottom))
    }
    /** Las cuatro puntadas cerca del lomo, el hilo que las une y el que da la vuelta al lomo. */
    private val px = cara.right - 3.2f * u
    private val ys = listOf(0.1f, 0.37f, 0.63f, 0.9f).map { cara.top + cara.height * it }
    val hilo = Path().apply {
        moveTo(px, cara.top); ys.forEach { lineTo(px, it) }; lineTo(px, cara.bottom)
        ys.forEach { y -> moveTo(px, y); lineTo(cara.right, y); val q = atras(Offset(cara.right, y), 2 * tapa + hojas); lineTo(q.x, q.y) }
        val q = atras(Offset(px, cara.top), 2 * tapa + hojas); moveTo(px, cara.top); lineTo(q.x, q.y)
    }
    val agujeros = Path().apply { ys.forEach { y -> addOval(Rect(px - 0.55f * u, y - 0.55f * u, px + 0.55f * u, y + 0.55f * u)) } }
    /** Las esquinas de seda del lomo, arriba y abajo, en la cara. */
    val esquinas = Path().apply {
        addPath(poliLibretaEdo(cara.right - 4.5f * u, cara.top, cara.right, cara.top, cara.right, cara.top + 4f * u, cara.right - 4.5f * u, cara.top + 4f * u))
        addPath(poliLibretaEdo(cara.right - 4.5f * u, cara.bottom - 4f * u, cara.right, cara.bottom - 4f * u, cara.right, cara.bottom, cara.right - 4.5f * u, cara.bottom))
    }
    /** El gofrado de cáñamo, apenas marcado: la red de triángulos con sus radios. */
    val gofrado = Path().apply {
        val p = 6f * u; val hh = p * 0.866f
        var j = 0; var y = cara.top
        while (y < cara.bottom) {
            var x = cara.left - p + (if (j % 2 == 0) 0f else p / 2)
            while (x < cara.right) {
                val a = Offset(x, y); val b = Offset(x + p, y); val c = Offset(x + p / 2, y + hh)
                moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); close()
                val g = Offset(x + p / 2, y + hh / 3)
                moveTo(g.x, g.y); lineTo(a.x, a.y); moveTo(g.x, g.y); lineTo(b.x, b.y); moveTo(g.x, g.y); lineTo(c.x, c.y)
                x += p
            }
            y += hh; j++
        }
    }
    /** La tira de washi con la letra de la semana y el día. */
    val tira = Rect(8.5f * u, 16f * u, 27f * u, 42.5f * u)
    val cajaSemana = Rect(tira.left, tira.top + 1.2f * u, tira.right, tira.top + 9f * u)
    val cajaDia = Rect(tira.left - 0.5f * u, tira.top + 8.2f * u, tira.right + 0.5f * u, tira.bottom - 0.8f * u)
    val filete = tira.deflate(1.4f * u)

    /** La luz en la tapa: de día, la del shōji de la izquierda; de noche, la luna a la izquierda y el andon a la derecha. */
    val brillo = arrayOf(
        Brush.horizontalGradient(0f to LUZ_MUEBLE.copy(alpha = 0.24f), 0.45f to Color.Transparent, 1f to SOMBRA_MUEBLE.copy(alpha = 0.2f), startX = cara.left, endX = cara.right),
        Brush.horizontalGradient(0f to T.LUNA.copy(alpha = 0.2f), 0.45f to Color.Transparent, 1f to T.LLAMA.copy(alpha = 0.16f), startX = cara.left, endX = cara.right))
    val pie = arrayOf(
        Brush.verticalGradient(0.5f to Color.Transparent, 1f to SOMBRA_MUEBLE.copy(alpha = 0.22f), startY = cara.top, endY = cara.bottom),
        Brush.verticalGradient(0.5f to Color.Transparent, 1f to T.NOCHE.copy(alpha = 0.3f), startY = cara.top, endY = cara.bottom))

    // ------------------------------------------------ la hoja doblada suelta (sin ánimo)

    /** El doblez, a la izquierda; la cara de atrás, derecha; la de delante, abierta hacia quien mira (se angosta y baja). */
    val hojaAtras = poliLibretaEdo(7f * u, 8f * u, 37.5f * u, 8f * u, 37.5f * u, 52f * u, 7f * u, 52f * u)
    val hojaDentro = poliLibretaEdo(7f * u, 9f * u, 37.5f * u, 8f * u, 37.5f * u, 52f * u, 7f * u, 54.5f * u)
    val hojaDelante = poliLibretaEdo(7f * u, 10f * u, 32f * u, 12.5f * u, 32f * u, 55.5f * u, 7f * u, 54.5f * u)
    val hojaSombra = Path().apply { addPath(poliLibretaEdo(7f * u, 10f * u, 37.5f * u, 8f * u, 37.5f * u, 52f * u, 32f * u, 55.5f * u, 7f * u, 54.5f * u), Offset(1.4f * u, 1.2f * u)) }
    val hojaDoblez = Path().apply { moveTo(7f * u, 9f * u); lineTo(7f * u, 54.5f * u) }
    val hojaCanto = Path().apply { moveTo(32f * u, 12.5f * u); lineTo(32f * u, 55.5f * u) }
    /** La pauta de la hoja, abajo, lejos del día: dos columnas de puntos de tinta muy suaves. */
    val hojaPauta = Path().apply {
        listOf(13f, 26f).forEach { x -> moveTo(x * u, 45f * u); lineTo(x * u, 51.5f * u) }
    }
    val hojaSemana = Rect(8f * u, 15f * u, 31f * u, 23f * u)
    val hojaDia = Rect(8f * u, 22f * u, 31f * u, 43f * u)
    /** De qué lado viene la luz en la hoja suelta: el doblez a la izquierda (al shōji, o a la luna) y la cara que se abre. */
    val hojaLuz = arrayOf(
        Brush.horizontalGradient(0f to LUZ_MUEBLE.copy(alpha = 0.3f), 0.5f to Color.Transparent, 1f to SOMBRA_MUEBLE.copy(alpha = 0.1f), startX = 7f * u, endX = 32f * u),
        Brush.horizontalGradient(0f to T.LUNA.copy(alpha = 0.18f), 0.5f to Color.Transparent, 1f to T.LLAMA.copy(alpha = 0.12f), startX = 7f * u, endX = 32f * u))
}

/**
 * El índice de la libreta de Japón Edo. Cada día, un cuadernito cosido de pie, como el de la libreta: con ánimo, la tapa del color
 * del ánimo (más de un tercio de la pestaña) con su gofrado de cáñamo apenas marcado, las hojas en la cabeza y en el lomo, las
 * cuatro puntadas con su hilo, las esquinas de seda y la tira de washi con la letra de la semana y el día a tinta. Sin ánimo, la
 * hoja doblada suelta, sin coser y sin tapa, de pie y un poco abierta: la forma lo dice, no solo el color.
 */
internal object IndiceLibretaEdo {
    private val LETRA = LetraExtra.zenMincho
    private var formas: FormasPestanaEdo? = null

    private fun formas(w: Float, h: Float, u: Float): FormasPestanaEdo =
        formas?.takeIf { it.w == w && it.h == h } ?: FormasPestanaEdo(w, h, u).also { formas = it }

    // Los colores, uno por modo (de día, de noche): el papel casi no se apaga, para que el día se lea siempre.
    private val papeles = arrayOf(T.WASHI, mezcla(T.WASHI, T.NOCHE, 0.3f))
    private val papelesCabeza = arrayOf(mezcla(T.KAMI, LUZ_MUEBLE, 0.4f), mezcla(mezcla(T.KAMI, T.NOCHE, 0.42f), T.LUNA, 0.12f))
    private val papelesLomo = arrayOf(mezcla(T.KAMI, SOMBRA_MUEBLE, 0.22f), mezcla(mezcla(T.KAMI, T.NOCHE, 0.36f), T.LLAMA, 0.12f))
    private val papelesDentro = arrayOf(mezcla(T.KAMI, SOMBRA_MUEBLE, 0.3f), mezcla(T.KAMI, T.NOCHE, 0.55f))
    private val papelesAtras = arrayOf(mezcla(T.WASHI, SOMBRA_MUEBLE, 0.1f), mezcla(T.WASHI, T.NOCHE, 0.38f))
    private val tintas = arrayOf(T.SUMI, T.SUMI)
    private val sombras = arrayOf(SOMBRA_MUEBLE.copy(alpha = 0.3f), T.NOCHE.copy(alpha = 0.6f))
    private val rayas = arrayOf(SOMBRA_MUEBLE.copy(alpha = 0.3f), T.NOCHE.copy(alpha = 0.45f))
    private val hilos = arrayOf(T.HILO, mezcla(T.HILO, T.NOCHE, 0.3f))
    private val agujeros = arrayOf(SOMBRA_MUEBLE.copy(alpha = 0.6f), Color.Black.copy(alpha = 0.6f))
    private val sedas = arrayOf(T.KADOGIRE, mezcla(T.KADOGIRE, T.NOCHE, 0.3f))
    private val gofrados = arrayOf(Color.White.copy(alpha = 0.13f), Color.White.copy(alpha = 0.08f))
    private val filos = arrayOf(LUZ_MUEBLE.copy(alpha = 0.6f), T.LUNA.copy(alpha = 0.5f))
    private val cantos = arrayOf(SOMBRA_MUEBLE.copy(alpha = 0.3f), T.LLAMA.copy(alpha = 0.45f))
    private val bermellones = arrayOf(T.SHU, mezcla(T.SHU, T.NOCHE, 0.2f))
    private val pautas = arrayOf(T.SUMI.copy(alpha = 0.16f), T.SUMI.copy(alpha = 0.22f))
    /** Lo hondo de las tapas (su canto), sobre el color del ánimo. */
    private val hondos = arrayOf(SOMBRA_MUEBLE, Color.Black)

    /** El canto de las tapas (la de atrás, más honda; la de delante, menos), por ánimo y modo: hay pocos ánimos y se guardan. */
    private val gruesos = HashMap<Long, Color>()
    private fun grueso(t: Color, m: Int, atras: Boolean): Color {
        val k = (t.value.toLong() * 4) + m * 2 + (if (atras) 1 else 0)
        return gruesos[k] ?: mezcla(t, hondos[m], if (atras) 0.4f else 0.25f).also { if (gruesos.size > 64) gruesos.clear(); gruesos[k] = it }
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

    /**
     * Lo que no depende del ánimo, pintado una vez por tamaño y modo: con ánimo, lo que va encima del color (el gofrado, la luz,
     * las hojas, el hilo, las esquinas de seda y la tira); sin ánimo, la hoja suelta entera.
     */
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

    /** Lo de encima del color del ánimo. */
    private fun DrawScope.encima(f: FormasPestanaEdo, m: Int) {
        val u = density
        drawPath(f.bloque, papelesCabeza[m])
        drawPath(f.lomo, papelesLomo[m])
        drawPath(f.pliegues, rayas[m], style = Stroke(0.45f * u))
        clipRect(f.cara.left, f.cara.top, f.cara.right, f.cara.bottom) { drawPath(f.gofrado, gofrados[m], style = Stroke(0.4f * u)) }
        drawRect(f.brillo[m], f.cara.topLeft, f.cara.size)
        drawRect(f.pie[m], f.cara.topLeft, f.cara.size)
        drawPath(f.esquinas, sedas[m])
        drawPath(f.hilo, hilos[m], style = Stroke(0.7f * u, cap = StrokeCap.Round))
        drawPath(f.agujeros, agujeros[m])
        drawLine(filos[m], f.cara.topLeft, f.cara.topRight, 0.8f * u)
        drawLine(filos[m], f.cara.topLeft, f.cara.bottomLeft, 0.6f * u)
        drawLine(cantos[m], f.cara.topRight, f.cara.bottomRight, 0.8f * u)
        translate(if (m == 1) -0.9f * u else 0.9f * u, 1.1f * u) { drawRect(sombras[m], f.tira.topLeft, f.tira.size) }
        drawRect(papeles[m], f.tira.topLeft, f.tira.size)
        drawRect(bermellones[m], f.filete.topLeft, f.filete.size, style = Stroke(0.6f * u))
    }

    /** Sin ánimo: la hoja doblada suelta, de pie y un poco abierta. */
    private fun DrawScope.hoja(f: FormasPestanaEdo, m: Int) {
        val u = density
        drawPath(f.hojaSombra, sombras[m])
        drawPath(f.hojaAtras, papelesAtras[m])
        drawPath(f.hojaDentro, papelesDentro[m])
        drawPath(f.hojaDelante, papeles[m])
        drawPath(f.hojaDelante, f.hojaLuz[m])
        drawPath(f.hojaPauta, pautas[m], style = Stroke(0.6f * u))
        drawPath(f.hojaCanto, cantos[m], style = Stroke(0.7f * u))
        drawPath(f.hojaDoblez, filos[m], style = Stroke(0.8f * u))
        drawPath(f.hojaAtras, rayas[m], style = Stroke(0.5f * u))
        drawPath(f.hojaDelante, rayas[m], style = Stroke(0.5f * u))
    }

    fun DrawScope.pestana(e: EstadoPestana, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val f = formas(w, h, u)
        val m = if (oscuro) 1 else 0
        val tono = e.tono
        if (tono != null) {
            // El cuadernito cerrado: su sombra, las dos tapas del color del ánimo (con su canto) y, encima, lo fijo.
            translate(if (oscuro) -1.2f * u else 1.2f * u, 1.4f * u) { drawPath(f.silueta, sombras[m]) }
            drawPath(f.tapaAtras, grueso(tono, m, true))
            drawPath(f.tapaDelante, grueso(tono, m, false))
            drawRect(tono, f.cara.topLeft, f.cara.size)
            drawImage(capa(m) { encima(f, m) })
            texto(medidor, e.semana, f.cajaSemana, tintas[m], 8.5f, w, FontWeight.SemiBold)
            texto(medidor, e.dia, f.cajaDia, tintas[m], 16f, w, FontWeight.SemiBold)
        } else {
            drawImage(capa(2 + m) { hoja(f, m) })
            texto(medidor, e.semana, f.hojaSemana, tintas[m], 8.5f, w, FontWeight.SemiBold)
            texto(medidor, e.dia, f.hojaDia, tintas[m], 16f, w, FontWeight.SemiBold)
        }
    }
}
