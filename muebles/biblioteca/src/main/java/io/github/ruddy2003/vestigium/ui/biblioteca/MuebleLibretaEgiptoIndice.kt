package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import io.github.ruddy2003.vestigium.ui.TemaId
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.AZUL
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.LLAMA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.NEGRO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.NOCHE
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.PAPIRO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.PAPIRO_HONDO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.PAPIRO_LUZ
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.ROJO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.TINTA
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.juegoTonos
import kotlin.math.ceil
import kotlin.math.floor

/**
 * Los caminos y pinceles de una pestaña, armados una vez por tamaño: el recorte de papiro de pie con su cabecera pintada (el
 * recuadro del color del ánimo con su filete negro y la fila de pétalos que cuelga de él) y, sin ánimo, el papiro sin pintar con
 * la cabeza enrollada.
 */
private class FormasPestanaEgipto(val w: Float, val h: Float, private val u: Float) {
    /** El recorte de papiro, con los bordes apenas mordidos. */
    val hoja: Path = Path().apply {
        val l = 2.5f * u; val t = 2.5f * u; val r = w - 3.5f * u; val b = h - 3f * u
        moveTo(l, t); lineTo(l + 9f * u, t + 0.4f * u); lineTo(l + 21f * u, t - 0.2f * u); lineTo(r, t + 0.3f * u)
        lineTo(r + 0.3f * u, t + 18f * u); lineTo(r - 0.2f * u, t + 36f * u); lineTo(r, b)
        lineTo(l + 26f * u, b - 0.3f * u); lineTo(l + 12f * u, b + 0.2f * u); lineTo(l, b)
        lineTo(l - 0.3f * u, t + 30f * u); close()
    }
    val caja = Rect(2.5f * u, 2.5f * u, w - 3.5f * u, h - 3f * u)
    /** La cabecera pintada: más de un tercio de la pestaña (35 × 26.5 dp de los 44 × 56). */
    val cabecera = Rect(caja.left + 1.4f * u, caja.top + 1.4f * u, caja.right - 1.4f * u, caja.top + 27.9f * u)

    // Las luces ya pintadas, una vez por tamaño: un degradado se paga por píxel en cada dibujo; una imagen estirada, casi nada.
    /** La caja y la cabecera llevadas a píxeles enteros (lo que cubren sus luces). */
    val marco = IntRect(floor(caja.left).toInt(), floor(caja.top).toInt(), ceil(caja.right).toInt(), ceil(caja.bottom).toInt())
    val marcoCabecera = IntRect(floor(cabecera.left).toInt(), floor(cabecera.top).toInt(), ceil(cabecera.right).toInt(), ceil(cabecera.bottom).toInt())
    /**
     * La luz del papiro, clara arriba a la izquierda y honda abajo a la derecha (de esquina a esquina de la caja), pintada a un
     * cuarto: estirada con suavizado da el mismo degradado, porque es lineal.
     */
    val luz: ImageBitmap = run {
        val iw = ceil(marco.width / 4f).toInt(); val ih = ceil(marco.height / 4f).toInt()
        val sx = iw / marco.width.toFloat(); val sy = ih / marco.height.toFloat()
        pintada(iw, ih, Brush.linearGradient(LUZ, Offset((caja.left - marco.left) * sx, (caja.top - marco.top) * sy),
            Offset((caja.right - marco.left) * sx, (caja.bottom - marco.top) * sy)))
    }
    /** La luz de la cabecera, de arriba abajo: una columna de un píxel que se estira a lo ancho. */
    val luzCabecera: ImageBitmap = pintada(1, marcoCabecera.height, Brush.verticalGradient(LUZ_CABECERA,
        cabecera.top - marcoCabecera.top, cabecera.bottom - marcoCabecera.top))
    /** Las fibras del papiro, a lo ancho y a lo alto (en seco), desde [desde]: con ánimo, solo las que deja ver la cabecera. */
    private fun fibras(desde: Float) = Path().apply {
        var y = desde + 2f * u; var k = 0
        while (y < caja.bottom - 1f * u) { moveTo(caja.left + 0.5f * u, y); lineTo(caja.right - 0.5f * u, y + (if (k % 2 == 0) 0.3f else -0.3f) * u); y += 2.3f * u + (k % 3) * 0.5f * u; k++ }
        moveTo(caja.left + 13f * u, desde + 1f * u); lineTo(caja.left + 13.3f * u, caja.bottom - 1f * u)
        moveTo(caja.left + 29f * u, desde + 1f * u); lineTo(caja.left + 28.8f * u, caja.bottom - 1f * u)
    }
    val fibras: Path = fibras(caja.top)
    val fibrasBajo: Path = fibras(cabecera.bottom + 4f * u)
    /** Los pétalos que cuelgan del borde de abajo de la cabecera, del color del ánimo. */
    val petalos: Path = Path().apply {
        val n = 5; val an = cabecera.width / n
        for (i in 0 until n) {
            val x = cabecera.left + an * i
            moveTo(x + 0.6f * u, cabecera.bottom); quadraticTo(x + an / 2f, cabecera.bottom + 5.6f * u, x + an - 0.6f * u, cabecera.bottom); close()
        }
    }
    /** El filete de dentro de la cabecera y la letra de la semana en su medio. */
    val filete = Rect(cabecera.left + 2f * u, cabecera.top + 2f * u, cabecera.right - 2f * u, cabecera.bottom - 2f * u)
    val cajaSemana = Rect(cabecera.left + 2f * u, cabecera.top + 2f * u, cabecera.right - 2f * u, cabecera.bottom - 2f * u)
    val cajaDia = Rect(caja.left + 1f * u, cabecera.bottom + 3.5f * u, caja.right - 1f * u, caja.bottom - 1f * u)
    /** Sin ánimo: la cabeza del papiro enrollada hacia delante (un rollito de lado a lado con su espiral a la derecha). */
    val rollito = Rect(caja.left - 0.6f * u, caja.top + 0.5f * u, caja.right + 0.4f * u, caja.top + 9.5f * u)
    val luzRollito: Brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.22f), Color.Transparent, Color.Black.copy(alpha = 0.26f)), rollito.top, rollito.bottom)
    val espiral: Path = Path().apply {
        val c = Offset(rollito.right - 2.2f * u, rollito.center.y)
        moveTo(c.x + 0.2f * u, c.y)
        for (q in 1..22) {
            val a = q / 22f * 2.5f * 2f * Math.PI.toFloat()
            val ro = 0.2f + 3.6f * q / 22f
            lineTo(c.x + kotlin.math.cos(a) * ro * 0.55f * u, c.y + kotlin.math.sin(a) * ro * u)
        }
    }
    val sinRollito = Rect(caja.left, rollito.bottom - 1f * u, caja.right, caja.bottom)
    /**
     * Lo que tapan enteros, sin dejar ver nada debajo, la pintura de la cabecera y el rollito (dos píxeles dentro de su borde): la
     * luz del papiro no se pinta ahí.
     */
    val tapada = cabecera.deflate(2f)
    val tapadaRollito = Rect(rollito.left + rollito.height / 2f, rollito.top + 2f, rollito.right - rollito.height / 2f, rollito.bottom - 2f)
    val cajaSemanaSola = Rect(caja.left + 1f * u, rollito.bottom + 1f * u, caja.right - 1f * u, rollito.bottom + 13f * u)

    private companion object {
        val LUZ = listOf(Color.White.copy(alpha = 0.14f), Color.Transparent, Color.Black.copy(alpha = 0.12f))
        val LUZ_CABECERA = listOf(Color.White.copy(alpha = 0.16f), Color.Transparent, Color.Black.copy(alpha = 0.18f))

        /** Una imagen de [ancho]×[alto] llena de [pincel]. */
        fun pintada(ancho: Int, alto: Int, pincel: Brush): ImageBitmap = ImageBitmap(ancho, alto).also {
            CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(it), Size(ancho.toFloat(), alto.toFloat())) { drawRect(pincel) }
        }
    }
}

/**
 * El índice de la libreta de Egipto. Cada día es un recorte de papiro de pie, de la hoja del escriba: arriba, la cabecera pintada
 * a pincel del color del ánimo (más de un tercio de la pestaña), con su filete negro y una fila de pétalos que cuelga de ella, y
 * la letra de la semana en su medio; abajo, el día a tinta. El color del ánimo son los pigmentos de las pinturas, que siguen la
 * escala del tema (la cornalina, el ocre rojo, el ocre amarillo en medio, el verde y la fayenza). Sin ánimo: el papiro sin pintar
 * con la cabeza enrollada (lo dice la forma). De noche el papiro se apaga un poco, la pintura casi nada (se lee igual que de
 * día) y la lámpara deja un filo cálido a la derecha. El rótulo del mes: una tira de papiro con la banda de colores de las
 * pinturas arriba y abajo y las puntas enrolladas.
 */
internal object IndiceLibretaEgipto {
    private var formas: FormasPestanaEgipto? = null

    private fun formas(w: Float, h: Float, u: Float): FormasPestanaEgipto =
        formas?.takeIf { it.w == w && it.h == h } ?: FormasPestanaEgipto(w, h, u).also { formas = it }

    /** Los textos ya medidos, con su tinta: uno por modo; se vacían si cambian la escala o el tamaño. */
    private val medidas = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())
    private val claveMedidas = FloatArray(3)

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, tinta: Color, tam: Float, peso: FontWeight, oscuro: Boolean) {
        val k = claveMedidas
        if (k[0] != density || k[1] != fontScale || k[2] != size.width) { medidas.forEach { it.clear() }; k[0] = density; k[1] = fontScale; k[2] = size.width }
        val mapa = medidas[if (oscuro) 1 else 0]
        if (mapa.size > 160) mapa.clear()
        val clave = "$tam:${tinta.value}:${caja.width}:$texto"
        val capa = mapa[clave] ?: (capaEn(medidor, texto, caja, MuebleEstanteEgipto.LETRA, tinta, tam, peso = peso, minimo = tam * 0.55f) ?: return).also { mapa[clave] = it }
        drawText(capa, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    /** El papiro de noche: apenas hundido hacia el violeta del cuarto y tibio de la lámpara, para que el día se siga leyendo. */
    private fun papel(c: Color, oscuro: Boolean, f: Float = 0.3f) = if (oscuro) mezcla(mezcla(c, NOCHE, f), LLAMA, 0.07f) else c

    private val SOMBRA = Color(0xFF2A2436).copy(alpha = 0.3f)
    private val SOMBRA_NOCHE = Color(0xFF05040C).copy(alpha = 0.55f)
    private val FIBRA = PAPIRO_HONDO.copy(alpha = 0.3f)
    private val FILO_LAMPARA = Color(0xFFFFC56E).copy(alpha = 0.34f)
    private val CLARA = Color(0xFFFFF4DC)
    /** Las fibras, a un píxel (el trazo más barato de pintar). */
    private val FINO = Stroke(0f)

    fun DrawScope.pestana(e: EstadoPestana, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val f = formas(w, h, u)
        val sombra = if (oscuro) SOMBRA_NOCHE else SOMBRA
        val hoja = papel(PAPIRO, oscuro)
        val tono = tintaAnimoEgipto(e.tono, oscuro)
        drawRect(sombra, Offset(f.caja.left + 1.2f * u, f.caja.top + 1.6f * u), f.caja.size)
        if (tono != null) {
            drawPath(f.hoja, hoja)
            drawPath(f.fibrasBajo, FIBRA, style = FINO)
            // La luz del papiro, solo donde se ve: lo de dentro de la cabecera lo tapa entero su pintura.
            val cb = f.cabecera
            clipRect(f.tapada.left, f.tapada.top, f.tapada.right, f.tapada.bottom, ClipOp.Difference) { luz(f, f.caja) }
            // La cabecera pintada: el color del ánimo con su luz, los pétalos, el filete negro y la letra de la semana. La luz de la
            // cabecera se pasa de su borde menos de un píxel, que queda bajo el filete.
            val pintura = if (oscuro) mezcla(tono, NOCHE, 0.08f) else tono
            drawPath(f.petalos, pintura)
            drawRect(pintura, cb.topLeft, cb.size)
            val mc = f.marcoCabecera
            drawImage(f.luzCabecera, IntOffset.Zero, IntSize(1, mc.height), mc.topLeft, mc.size, filterQuality = FilterQuality.None)
            drawRect(TINTA, cb.topLeft, cb.size, style = Stroke(0.9f * u))
            drawRect(TINTA.copy(alpha = 0.55f), f.filete.topLeft, f.filete.size, style = Stroke(0.5f * u))
            texto(medidor, e.semana, f.cajaSemana, tintaSobre(pintura), 11f, FontWeight.Bold, oscuro)
            texto(medidor, e.dia, f.cajaDia, TINTA, 17f, FontWeight.SemiBold, oscuro)
            if (oscuro) drawRect(FILO_LAMPARA, Offset(f.caja.right - 1.2f * u, f.caja.top), Size(1.2f * u, f.caja.height))
        } else {
            // Sin ánimo: el papiro sin pintar, con la cabeza enrollada hacia delante (otra forma).
            val r = f.sinRollito
            drawRect(hoja, r.topLeft, r.size)
            drawPath(f.fibras, FIBRA, style = FINO)
            clipRect(f.tapadaRollito.left, f.tapadaRollito.top, f.tapadaRollito.right, f.tapadaRollito.bottom, ClipOp.Difference) { luz(f, r) }
            val ro = f.rollito
            drawRoundRect(papel(mezcla(PAPIRO, PAPIRO_LUZ, 0.4f), oscuro), ro.topLeft, ro.size, CornerRadius(ro.height / 2f))
            drawRoundRect(f.luzRollito, ro.topLeft, ro.size, CornerRadius(ro.height / 2f))
            drawPath(f.espiral, papel(PAPIRO_HONDO, oscuro), style = Stroke(0.6f * u))
            drawLine(sombra, Offset(ro.left + 2f * u, ro.bottom + 0.6f * u), Offset(ro.right - 2f * u, ro.bottom + 0.6f * u), 1.2f * u)
            texto(medidor, e.semana, f.cajaSemanaSola, TINTA.copy(alpha = 0.8f), 9.5f, FontWeight.Bold, oscuro)
            texto(medidor, e.dia, f.cajaDia, TINTA, 17f, FontWeight.SemiBold, oscuro)
            if (oscuro) drawRect(FILO_LAMPARA, Offset(r.right - 1.2f * u, r.top), Size(1.2f * u, r.height))
        }
    }

    /** La luz del papiro (ya pintada a un cuarto, estirada con suavizado sobre la caja), recortada a [r]. */
    private fun DrawScope.luz(f: FormasPestanaEgipto, r: Rect) = clipRect(r.left, r.top, r.right, r.bottom) {
        drawImage(f.luz, IntOffset.Zero, IntSize(f.luz.width, f.luz.height), f.marco.topLeft, f.marco.size, filterQuality = FilterQuality.Low)
    }

    /** La tinta de la letra sobre la pintura: negra si alcanza 4.5:1; si no, clara de papiro. */
    private fun tintaSobre(c: Color): Color {
        val l = c.luminance()
        return if ((l + 0.05f) / (TINTA.luminance() + 0.05f) >= 4.5f) TINTA else CLARA
    }

    // ---------------------------------------------------------------- el rótulo del mes

    private val rotulos = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())
    private var bandas: Pair<Float, List<Path>>? = null

    /** Las bandas de colores de arriba y de abajo, una figura por color (azul, rojo, verde, rojo), armadas una vez por ancho. */
    private fun bandas(w: Float, h: Float, u: Float): List<Path> = bandas?.takeIf { it.first == w * 1000f + h }?.second
        ?: List(3) { Path() }.also { ps ->
            for (y0 in floatArrayOf(5.2f * u, h - 10f * u)) {
                var x = 11f * u; var k = 0
                while (x < w - 11f * u) { ps[ORDEN[k % 4]].addRect(Rect(x, y0, minOf(x + 5.2f * u, w - 11f * u), y0 + 2.8f * u)); x += 6.8f * u; k++ }
            }
            bandas = (w * 1000f + h) to ps
        }

    fun DrawScope.rotuloMes(texto: String, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val papiro = papel(PAPIRO, oscuro, 0.32f)
        // La tira de papiro, con su sombra; las puntas, enrolladas.
        val tira = Rect(8f * u, 3.5f * u, w - 8f * u, h - 4f * u)
        drawRect(if (oscuro) SOMBRA_NOCHE else SOMBRA, Offset(tira.left + 1.2f * u, tira.top + 2f * u), tira.size)
        drawRect(papiro, tira.topLeft, tira.size)
        drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = if (oscuro) 0.05f else 0.14f), Color.Transparent, Color.Black.copy(alpha = 0.14f)), tira.top, tira.bottom), tira.topLeft, tira.size)
        val negro = papel(NEGRO, oscuro, 0.1f)
        val ps = bandas(w, h, u)
        val colores = listOf(papel(AZUL, oscuro, 0.15f), papel(ROJO, oscuro, 0.15f), papel(Color(0xFF3E7A4A), oscuro, 0.15f))
        for (i in 0 until 3) drawPath(ps[i], colores[i])
        for (y in floatArrayOf(5.2f * u, 8f * u, h - 10f * u, h - 7.2f * u)) drawRect(negro, Offset(tira.left + 3f * u, y - 0.35f * u), Size(tira.width - 6f * u, 0.7f * u))
        for (x in floatArrayOf(2f * u, w - 14f * u)) {
            val r = Rect(x, 1.5f * u, x + 12f * u, h - 2f * u)
            drawRoundRect(if (oscuro) SOMBRA_NOCHE else SOMBRA, Offset(r.left + 1f * u, r.top + 1.6f * u), r.size, CornerRadius(5f * u))
            drawRoundRect(papel(mezcla(PAPIRO, PAPIRO_LUZ, 0.3f), oscuro, 0.3f), r.topLeft, r.size, CornerRadius(5f * u))
            drawRoundRect(Brush.horizontalGradient(listOf(Color.White.copy(alpha = if (oscuro) 0.06f else 0.2f), Color.Transparent, Color.Black.copy(alpha = 0.24f)), r.left, r.right), r.topLeft, r.size, CornerRadius(5f * u))
            drawOval(papel(PAPIRO_HONDO, oscuro, 0.3f), Offset(r.left + 2f * u, r.top + 0.6f * u), Size(r.width - 4f * u, 3.6f * u))
        }
        val mapa = rotulos[if (oscuro) 1 else 0]
        if (mapa.size > 24) mapa.clear()
        val clave = "$w:$density:$fontScale:$texto"
        val capa = mapa[clave] ?: (capaEn(medidor, texto, Rect(0f, 0f, w - 40f * u, 15f * u), MuebleEstanteEgipto.LETRA, TINTA, 14f, peso = FontWeight.Bold, espaciado = 0.5f, minimo = 8f) ?: return).also { mapa[clave] = it }
        drawText(capa, topLeft = Offset(w / 2f - capa.size.width / 2f, (h - 0.5f * u) / 2f - capa.size.height / 2f))
    }

    // ---------------------------------------------------------------- el color del ánimo

    /** Cada rectángulo de la banda, a qué color va: azul, rojo, verde, rojo. */
    private val ORDEN = intArrayOf(0, 1, 2, 1)

    /**
     * Los pigmentos de las pinturas, de bajo a alto: la cornalina, el ocre rojo, el ocre amarillo (el ánimo de en medio), el verde
     * de malaquita y la fayenza. Siguen la escala del tema (`juegoTonos`: la cornalina, el papiro y la fayenza).
     */
    private val TINTES = listOf(
        0f to Color(0xFFAE3F1C), 0.25f to Color(0xFFC0602A), 0.5f to Color(0xFFCF9A36),
        0.72f to Color(0xFF7C9446), 0.86f to Color(0xFF3A8660), 1f to Color(0xFF1F7A6C),
    )
    private val ESCALAS: Pair<List<Color>, List<Color>> by lazy { juegoTonos(TemaId.EGIPTO, false) to juegoTonos(TemaId.EGIPTO, true) }
    private val HECHOS = HashMap<Long, Color>()

    /**
     * El pigmento del ánimo [t] (el color que la app da al día): se ubica en la escala del tema (la de noche, si es de noche) y se
     * toma el mismo punto en [TINTES]; si no está en la escala, queda igual. Se guarda lo ya buscado.
     */
    fun tintaAnimoEgipto(t: Color?, oscuro: Boolean): Color? {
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
