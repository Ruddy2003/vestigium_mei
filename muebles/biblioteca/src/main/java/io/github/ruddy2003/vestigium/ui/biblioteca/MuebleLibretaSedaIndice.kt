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
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import io.github.ruddy2003.vestigium.ui.LetraExtra
import io.github.ruddy2003.vestigium.ui.biblioteca.TintaLibretaSeda as T
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.LUZ_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.SOMBRA_MUEBLE
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

/**
 * Los caminos y los pinceles de una pestaña, armados una vez por tamaño: el librito plegado cerrado (la tabla de delante, el
 * bloque de papel con sus pliegues en la cabeza y en el canto, y la tabla de atrás) y la tira de papel plegada en zigzag, abierta
 * y de pie, de los días sin ánimo.
 */
private class FormasPestanaSeda(val w: Float, val h: Float, private val u: Float) {
    private fun atras(p: Offset, d: Float) = Offset(p.x + 0.55f * d * u, p.y - 0.5f * d * u)

    /** La cara de la tabla de delante: más de la mitad de la pestaña. */
    val cara = Rect(4f * u, 9.5f * u, 36f * u, 54.5f * u)
    private val tabla = 1.2f
    private val papel = 4.4f

    /** La franja en L (cabeza y canto) entre dos honduras detrás de la cara. */
    private fun banda(d0: Float, d1: Float): Path {
        val a = atras(cara.topLeft, d0); val b = atras(cara.topLeft, d1); val c = atras(cara.topRight, d1)
        val d = atras(cara.bottomRight, d1); val e = atras(cara.bottomRight, d0); val f = atras(cara.topRight, d0)
        return poliLibretaSeda(a.x, a.y, b.x, b.y, c.x, c.y, d.x, d.y, e.x, e.y, f.x, f.y)
    }

    val tablaDelante = banda(0f, tabla)
    val bloque = banda(tabla, tabla + papel)
    val tablaAtras = banda(tabla + papel, 2 * tabla + papel)
    /** Los pliegues: rayas en la cabeza y, en el canto, los valles (los dobleces de este lado van en luz, en [crestas]). */
    val pliegues = Path().apply {
        for (i in 1 until 4) {
            val d = tabla + papel * i / 4
            val a = atras(cara.topLeft, d); val b = atras(cara.topRight, d); val c = atras(cara.bottomRight, d)
            moveTo(a.x, a.y); lineTo(b.x, b.y)
            if (i % 2 == 1) lineTo(c.x, c.y)
        }
    }
    val crestas = Path().apply {
        val d = tabla + papel * 2 / 4
        val b = atras(cara.topRight, d); val c = atras(cara.bottomRight, d)
        moveTo(b.x, b.y); lineTo(c.x, c.y)
    }
    val silueta = Path().apply {
        val d = 2 * tabla + papel
        val a = atras(cara.topLeft, d); val b = atras(cara.topRight, d); val c = atras(cara.bottomRight, d)
        addPath(poliLibretaSeda(cara.left, cara.top, a.x, a.y, b.x, b.y, c.x, c.y, cara.right, cara.bottom, cara.left, cara.bottom))
    }
    /** El cerco de perlas de la tabla: perlas sueltas, ya puestas (un trazo punteado se recalcula en cada dibujo y pesa). */
    val perlas = Path().apply {
        val r = cara.deflate(2.4f * u)
        fun perla(x: Float, y: Float) = addOval(Rect(x - 0.72f * u, y - 0.72f * u, x + 0.72f * u, y + 0.72f * u))
        val nx = (r.width / (2.7f * u)).toInt(); val ny = (r.height / (2.7f * u)).toInt()
        for (i in 0..nx) { val x = r.left + r.width * i / nx; perla(x, r.top); perla(x, r.bottom) }
        for (j in 1 until ny) { val y = r.top + r.height * j / ny; perla(r.left, y); perla(r.right, y) }
    }
    /** El rótulo de papel con la letra de la semana y el día. */
    val rotulo = Rect(10.5f * u, 15.5f * u, 29.5f * u, 41.5f * u)
    val cajaSemana = Rect(rotulo.left, rotulo.top + 1.2f * u, rotulo.right, rotulo.top + 9.4f * u)
    val cajaDia = Rect(rotulo.left - 0.5f * u, rotulo.top + 8.4f * u, rotulo.right + 0.5f * u, rotulo.bottom - 0.6f * u)
    val filete = rotulo.deflate(1.6f * u)

    /** El brillo de la seda (de lado: la luz de la izquierda) y su sombra propia de abajo, de día y de noche. */
    val brillo = arrayOf(
        Brush.horizontalGradient(0f to LUZ_MUEBLE.copy(alpha = 0.26f), 0.4f to Color.Transparent, 1f to SOMBRA_MUEBLE.copy(alpha = 0.22f), startX = cara.left, endX = cara.right),
        Brush.horizontalGradient(0f to T.LUNA.copy(alpha = 0.2f), 0.45f to Color.Transparent, 1f to T.LLAMA.copy(alpha = 0.14f), startX = cara.left, endX = cara.right))
    val pie = arrayOf(
        Brush.verticalGradient(0.55f to Color.Transparent, 1f to SOMBRA_MUEBLE.copy(alpha = 0.22f), startY = cara.top, endY = cara.bottom),
        Brush.verticalGradient(0.55f to Color.Transparent, 1f to T.NOCHE.copy(alpha = 0.3f), startY = cara.top, endY = cara.bottom))

    // ------------------------------------------------ la tira en zigzag (sin ánimo)

    /** Los dobleces de la tira: los de delante, más abajo; los de atrás, más arriba (se ve desde un poco más arriba). */
    private val xs = FloatArray(5) { (5.5f + 8.25f * it) * u }
    private fun arriba(i: Int) = (if (i % 2 == 0) 10f else 6.5f) * u
    private fun abajo(i: Int) = (if (i % 2 == 0) 54.5f else 51f) * u
    private fun panel(i: Int) = poliLibretaSeda(xs[i], arriba(i), xs[i + 1], arriba(i + 1), xs[i + 1], abajo(i + 1), xs[i], abajo(i))
    /** Los paneles que miran a la izquierda (a la luz) y los que miran a la derecha. */
    val zigLuz = Path().apply { addPath(panel(0)); addPath(panel(2)) }
    val zigSombra = Path().apply { addPath(panel(1)); addPath(panel(3)) }
    val zigContorno = Path().apply {
        moveTo(xs[0], arriba(0)); for (i in 1..4) lineTo(xs[i], arriba(i))
        lineTo(xs[4], abajo(4)); for (i in 3 downTo 0) lineTo(xs[i], abajo(i)); close()
    }
    val zigPliegues = Path().apply { for (i in 1..3) { moveTo(xs[i], arriba(i)); lineTo(xs[i], abajo(i)) } }
    /** La pauta de las columnas, abajo, lejos del día. */
    val zigPauta = Path().apply {
        for (i in 0 until 4) {
            val x = (xs[i] + xs[i + 1]) / 2
            val y0 = maxOf(arriba(i), arriba(i + 1)) + 35f * u
            moveTo(x, y0); lineTo(x, minOf(abajo(i), abajo(i + 1)) - 3f * u)
        }
    }
    val zigSombraCaida = Path().apply { addPath(zigContorno, Offset(1.2f * u, 1.4f * u)) }
    val zigSemana = Rect(xs[0], 12.5f * u, xs[4], 21f * u)
    val zigDia = Rect(xs[0], 20f * u, xs[4], 42f * u)
}

/**
 * El índice de la libreta de la Ruta de la Seda. Cada día, un librito plegado de pie, como el de la libreta: con ánimo, la tabla
 * de delante forrada de seda del color del ánimo (más de la mitad de la pestaña), con su cerco de perlas y su brillo, el papel de
 * los pliegues asomando en la cabeza y en el canto, la tabla de atrás, y el rótulo de papel con la letra de la semana y el día a
 * tinta. Sin ánimo, la tira de papel sola, abierta en zigzag, sin tablas: la forma lo dice, no solo el color. El rótulo del mes:
 * la banda de almagre del friso del Ideario, con sus perlas, y la tira de papel con el mes.
 */
internal object IndiceLibretaSeda {
    private val LETRA = LetraExtra.almendra
    private var formas: FormasPestanaSeda? = null

    private fun formas(w: Float, h: Float, u: Float): FormasPestanaSeda =
        formas?.takeIf { it.w == w && it.h == h } ?: FormasPestanaSeda(w, h, u).also { formas = it }

    // Los colores, uno por modo (de día, de noche): el papel casi no se apaga, para que el día se lea siempre.
    private val papeles = arrayOf(T.PAPEL, mezcla(T.PAPEL, T.NOCHE, 0.3f))
    private val papelesCabeza = arrayOf(mezcla(T.PAPEL, LUZ_MUEBLE, 0.4f), mezcla(mezcla(T.PAPEL, T.NOCHE, 0.45f), T.LUNA, 0.12f))
    private val papelesCanto = arrayOf(mezcla(T.PAPEL, SOMBRA_MUEBLE, 0.2f), mezcla(mezcla(T.PAPEL, T.NOCHE, 0.36f), T.LLAMA, 0.1f))
    private val papelesSombra = arrayOf(mezcla(T.PAPEL, SOMBRA_MUEBLE, 0.16f), mezcla(T.PAPEL, T.NOCHE, 0.42f))
    private val tintas = arrayOf(T.TINTA, T.TINTA)
    private val sombras = arrayOf(SOMBRA_MUEBLE.copy(alpha = 0.3f), Color.Black.copy(alpha = 0.5f))
    private val rayas = arrayOf(SOMBRA_MUEBLE.copy(alpha = 0.3f), T.NOCHE.copy(alpha = 0.45f))
    private val crestas = arrayOf(LUZ_MUEBLE.copy(alpha = 0.7f), T.LLAMA.copy(alpha = 0.5f))
    private val perlas = arrayOf(T.PAPEL.copy(alpha = 0.8f), mezcla(T.PAPEL, T.LLAMA, 0.15f).copy(alpha = 0.7f))
    private val filos = arrayOf(LUZ_MUEBLE.copy(alpha = 0.55f), T.LUNA.copy(alpha = 0.5f))
    private val cantos = arrayOf(SOMBRA_MUEBLE.copy(alpha = 0.3f), T.LLAMA.copy(alpha = 0.45f))
    private val bermellones = arrayOf(T.BERMELLON, mezcla(T.BERMELLON, T.NOCHE, 0.2f))
    private val pautas = arrayOf(T.BERMELLON.copy(alpha = 0.22f), T.BERMELLON.copy(alpha = 0.3f))
    /** Lo hondo de las tablas (su grueso), sobre el color del ánimo. */
    private val hondos = arrayOf(SOMBRA_MUEBLE, Color.Black)

    /** El grueso de las tablas (la de atrás, más honda; la de delante, menos), por ánimo y modo: hay pocos ánimos y se guardan. */
    private val gruesos = HashMap<Long, Color>()
    private fun grueso(t: Color, m: Int, atras: Boolean): Color {
        val k = (t.value.toLong() * 4) + m * 2 + (if (atras) 1 else 0)
        return gruesos[k] ?: mezcla(t, hondos[m], if (atras) 0.38f else 0.24f).also { if (gruesos.size > 64) gruesos.clear(); gruesos[k] = it }
    }

    /** Los textos ya medidos (el color se pone al pintar); se vacían si cambian la escala o el tamaño de la pestaña. */
    private val medidas = HashMap<String, TextLayoutResult>()
    private val claveMedidas = FloatArray(3)

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, tinta: Color, tam: Float, ancho: Float) {
        val k = claveMedidas
        if (k[0] != density || k[1] != fontScale || k[2] != ancho) { medidas.clear(); k[0] = density; k[1] = fontScale; k[2] = ancho }
        val clave = "$tam:${caja.width}:$texto"
        val capa = medidas[clave] ?: (capaEn(medidor, texto, caja, LETRA, tinta, tam, peso = FontWeight.Bold, minimo = tam * 0.55f) ?: return)
            .also { if (medidas.size > 200) medidas.clear(); medidas[clave] = it }
        drawText(capa, color = tinta, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    /**
     * Lo que no depende del ánimo, pintado una vez por tamaño y modo: con ánimo, lo que va encima del color (el papel de los
     * pliegues, el brillo, las perlas, los filos y el rótulo); sin ánimo, la tira entera. El índice de un año son cientos de
     * pestañas iguales salvo el color y el día.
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

    /** Lo de encima del color del ánimo: el papel de los pliegues, el brillo y el cerco de perlas de la seda, sus filos y el rótulo. */
    private fun DrawScope.encima(f: FormasPestanaSeda, m: Int) {
        val u = density
        drawPath(f.bloque, papelesCanto[m])
        drawPath(f.pliegues, rayas[m], style = Stroke(0.5f * u))
        drawPath(f.crestas, crestas[m], style = Stroke(0.7f * u))
        drawRect(f.brillo[m], f.cara.topLeft, f.cara.size)
        drawRect(f.pie[m], f.cara.topLeft, f.cara.size)
        drawPath(f.perlas, perlas[m])
        drawLine(filos[m], f.cara.topLeft, f.cara.topRight, 0.8f * u)
        drawLine(cantos[m], f.cara.topRight, f.cara.bottomRight, 0.8f * u)
        translate(if (m == 1) -0.9f * u else 0.9f * u, 1.1f * u) { drawRect(sombras[m], f.rotulo.topLeft, f.rotulo.size) }
        drawRect(papeles[m], f.rotulo.topLeft, f.rotulo.size)
        drawRect(bermellones[m], f.filete.topLeft, f.filete.size, style = Stroke(0.7f * u))
    }

    /** Sin ánimo: la tira de papel sola, abierta en zigzag. */
    private fun DrawScope.tira(f: FormasPestanaSeda, m: Int) {
        val u = density
        drawPath(f.zigSombraCaida, sombras[m])
        drawPath(f.zigLuz, papeles[m])
        drawPath(f.zigSombra, papelesSombra[m])
        drawPath(f.zigPauta, pautas[m], style = Stroke(0.6f * u))
        drawPath(f.zigPliegues, rayas[m], style = Stroke(0.6f * u))
        drawPath(f.zigContorno, rayas[m], style = Stroke(0.6f * u))
    }

    fun DrawScope.pestana(e: EstadoPestana, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val f = formas(w, h, u)
        val m = if (oscuro) 1 else 0
        val tono = e.tono
        if (tono != null) {
            // El librito cerrado: su sombra, las dos tablas forradas de seda del color del ánimo (con su grueso) y, encima, lo fijo.
            translate(if (oscuro) -1.2f * u else 1.2f * u, 1.4f * u) { drawPath(f.silueta, sombras[m]) }
            drawPath(f.tablaAtras, grueso(tono, m, true))
            drawPath(f.tablaDelante, grueso(tono, m, false))
            drawRect(tono, f.cara.topLeft, f.cara.size)
            drawImage(capa(m) { encima(f, m) })
            texto(medidor, e.semana, f.cajaSemana, tintas[m], 8.5f, w)
            texto(medidor, e.dia, f.cajaDia, tintas[m], 16f, w)
        } else {
            drawImage(capa(2 + m) { tira(f, m) })
            texto(medidor, e.semana, f.zigSemana, tintas[m], 8.5f, w)
            texto(medidor, e.dia, f.zigDia, tintas[m], 16f, w)
        }
    }

    // ---------------------------------------------------------------- el rótulo del mes

    private class FormasMesSeda(val w: Float, val h: Float, u: Float) {
        val banda = Rect(2f * u, 3f * u, w - 2f * u, h - 3f * u)
        val tira = Rect(banda.left + 36f * u, banda.top + 4.5f * u, banda.right - 36f * u, banda.bottom - 4.5f * u)
        val filetes = Path().apply {
            listOf(banda.top + 2f * u, banda.bottom - 2.6f * u).forEach { y -> addRect(Rect(banda.left, y, banda.right, y + 0.7f * u)) }
        }
        /** Un medallón de perlas en cada punta: el cerco, la roseta de seis pétalos y el corazón; y una hoja de palmeta a su lado. */
        val centros = listOf(Offset(banda.left + 17f * u, banda.center.y), Offset(banda.right - 17f * u, banda.center.y))
        val radio = banda.height * 0.36f
        val cerco = Path().apply {
            centros.forEach { c ->
                for (k in 0 until 12) {
                    val a = 0.5236f * k
                    val p = Offset(c.x + radio * cos(a), c.y + radio * sin(a))
                    addOval(Rect(p.x - 0.7f * u, p.y - 0.7f * u, p.x + 0.7f * u, p.y + 0.7f * u))
                }
            }
        }
        val petalos = Path().apply {
            centros.forEach { c ->
                for (q in 0 until 6) {
                    val a = q * 1.0472f + 0.26f
                    val p = Offset(c.x + radio * 0.45f * cos(a), c.y + radio * 0.45f * sin(a))
                    addOval(Rect(p.x - radio * 0.17f, p.y - radio * 0.17f, p.x + radio * 0.17f, p.y + radio * 0.17f))
                }
            }
        }
        val corazones = Path().apply { centros.forEach { c -> addOval(Rect(c.x - radio * 0.15f, c.y - radio * 0.15f, c.x + radio * 0.15f, c.y + radio * 0.15f)) } }
        val palmetas = Path().apply {
            listOf(banda.left + 31f * u, banda.right - 31f * u).forEach { x ->
                val c = Offset(x, banda.center.y); val r = banda.height * 0.26f
                addPath(poliLibretaSeda(c.x, c.y - r, c.x + r * 0.5f, c.y, c.x, c.y + r, c.x - r * 0.5f, c.y))
            }
        }
        val almagre = arrayOf(
            Brush.verticalGradient(0f to mezcla(T.ALMAGRE, LUZ_MUEBLE, 0.12f), 1f to mezcla(T.ALMAGRE, SOMBRA_MUEBLE, 0.22f), startY = banda.top, endY = banda.bottom),
            Brush.verticalGradient(0f to mezcla(T.ALMAGRE, T.NOCHE, 0.35f), 1f to mezcla(T.ALMAGRE, T.NOCHE, 0.55f), startY = banda.top, endY = banda.bottom))
    }

    private var formasMes: FormasMesSeda? = null
    private val crudos = arrayOf(mezcla(T.PAPEL, T.ADOBE, 0.25f).copy(alpha = 0.75f), mezcla(T.PAPEL, T.NOCHE, 0.4f).copy(alpha = 0.7f))
    private val turquesas = arrayOf(T.TURQUESA, mezcla(T.TURQUESA, T.NOCHE, 0.3f))
    private val azafranes = arrayOf(mezcla(T.PAPEL, T.AZAFRAN, 0.35f).copy(alpha = 0.7f), mezcla(T.AZAFRAN, T.NOCHE, 0.35f).copy(alpha = 0.7f))
    private val tiras = arrayOf(mezcla(T.PAPEL, T.ADOBE, 0.12f), mezcla(T.PAPEL, T.NOCHE, 0.3f))
    private val hollines = arrayOf(mezcla(T.ALMAGRE, T.HOLLIN, 0.3f), mezcla(T.ALMAGRE, T.NOCHE, 0.7f))
    private val medidasMes = HashMap<String, TextLayoutResult>()
    private val claveMes = FloatArray(3)

    fun DrawScope.rotuloMes(texto: String, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density; val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val f = formasMes?.takeIf { it.w == w && it.h == h } ?: FormasMesSeda(w, h, u).also { formasMes = it }
        val m = if (oscuro) 1 else 0
        translate(if (oscuro) -1.2f * u else 1.2f * u, 1.6f * u) { drawRect(sombras[m], f.banda.topLeft, f.banda.size) }
        drawRect(f.almagre[m], f.banda.topLeft, f.banda.size)
        drawPath(f.filetes, crudos[m])
        f.centros.forEach { c -> drawCircle(hollines[m], f.radio * 1.1f, c) }
        drawPath(f.cerco, crudos[m])
        drawPath(f.petalos, turquesas[m])
        drawPath(f.corazones, crudos[m])
        drawPath(f.palmetas, azafranes[m])
        drawLine(filos[m], f.banda.topLeft, f.banda.topRight, 0.8f * u)
        // La tira de papel con el mes.
        translate(if (oscuro) -0.9f * u else 0.9f * u, 1.1f * u) { drawRect(sombras[m], f.tira.topLeft, f.tira.size) }
        drawRect(tiras[m], f.tira.topLeft, f.tira.size)
        drawRect(bermellones[m], f.tira.deflate(1.6f * u).topLeft, f.tira.deflate(1.6f * u).size, style = Stroke(0.7f * u))
        val k = claveMes
        if (k[0] != density || k[1] != fontScale || k[2] != w) { medidasMes.clear(); k[0] = density; k[1] = fontScale; k[2] = w }
        val caja = f.tira.deflate(3.2f * u)
        val capa = medidasMes[texto] ?: (capaEn(medidor, texto, caja, LETRA, T.TINTA, 13f, peso = FontWeight.Bold, minimo = 7.5f) ?: return)
            .also { if (medidasMes.size > 60) medidasMes.clear(); medidasMes[texto] = it }
        drawText(capa, color = tintas[m], topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }
}
