package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaLab as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.luzMueble
import io.github.ruddy2003.vestigium.ui.muebles.sombraMueble

/**
 * Los caminos del cuaderno de Laboratorio y de su atril, armados una vez por tamaño y por grueso: las dos tapas con sus cantos, el
 * bloque de las hojas con sus líneas, la tela negra del lomo y de las esquinas, la etiqueta con su franja, la pegatina del código,
 * las cintas de muestras de la tapa, las pestañas de índice que salen por el canto, lo que asoma por la cabeza y la primera hoja.
 * [n] dice cuánto se ha llenado (de 0 a 8).
 */
private class FormasCuadernoLab(val s: SitioLibretaLab, val n: Int) {
    val U = s.U
    val t = s.tapa
    val g = s.g
    private val cx = s.ceja / t.width
    private val cy = s.ceja / t.height
    private val d0 = s.tabla
    private val d1 = s.hondo - s.tabla
    private val dh = s.hondo
    private fun p(fx: Float, fy: Float, d: Float = 0f) = s.punto(fx, fy, d)
    private fun cara(fx0: Float, fy0: Float, fx1: Float, fy1: Float, d: Float = 0f) = cuadLab(p(fx0, fy0, d), p(fx1, fy0, d), p(fx1, fy1, d), p(fx0, fy1, d))

    /** El contorno de todo el cuaderno, para su sombra. */
    val silueta = Path().apply {
        val a = p(0f, 1f); val b = p(0f, 0f); val c = p(0f, 0f, dh); val d = p(1f, 0f, dh); val e = p(1f, 1f, dh); val f = p(1f, 1f)
        moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); lineTo(e.x, e.y); lineTo(f.x, f.y); close()
    }

    // ---- el atril
    private val fyAtril = (s.respaldoArriba - t.top) / t.height
    private val atras = dh + 1.6f * U
    val respaldo = cara(-0.09f, fyAtril, 1.09f, 1f, atras)
    val respaldoFilo = cara(-0.09f, fyAtril, 1.09f, fyAtril + 2.2f * U / t.height, atras)
    /** Las mejillas: escuadras chicas de chapa a cada lado, del labio a media altura del respaldo. */
    private val fyMejilla = 1f - 0.42f * (1f - fyAtril)
    val mejillaDer = Path().apply {
        val a = p(1.09f, 1f, -2f * U); val b = p(1.09f, 1f, atras + 6f * U); val c = p(1.09f, fyMejilla, atras)
        moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); close()
    }
    val mejillaDerFilo = Path().apply {
        val a = p(1.09f, 1f, -2f * U); val c = p(1.09f, fyMejilla, atras)
        moveTo(a.x, a.y); lineTo(c.x, c.y); lineTo(c.x + 1.4f * U, c.y + 0.5f * U); lineTo(a.x + 1.4f * U, a.y); close()
    }
    val mejillaIzq = Path().apply {
        val a = p(-0.09f, 1f, -2f * U); val c = p(-0.09f, fyMejilla, atras)
        moveTo(a.x - 1.8f * U, a.y); lineTo(c.x - 1.8f * U, c.y); lineTo(c.x, c.y + 0.6f * U); lineTo(a.x, a.y); close()
    }
    val labio = Rect(t.left - 13f * U, s.liston - 9f * U, t.right + 17f * U, s.liston + 4.5f * U)

    // ---- la contratapa y el bloque
    val atrasCara = cara(0f, 0f, 1f, 1f, dh)
    val atrasArriba = cuadLab(p(0f, 0f, d1), p(1f, 0f, d1), p(1f, 0f, dh), p(0f, 0f, dh))
    val atrasDerecha = cuadLab(p(1f, 0f, d1), p(1f, 1f, d1), p(1f, 1f, dh), p(1f, 0f, dh))
    val cabeza = cuadLab(p(0f, cy, d0), p(1f - cx, cy, d0), p(1f - cx, cy, d1), p(0f, cy, d1))
    val canto = cuadLab(p(1f - cx, cy, d0), p(1f - cx, cy, d1), p(1f - cx, 1f - cy, d1), p(1f - cx, 1f - cy, d0))
    /** Las líneas de las hojas, en la cabeza y en el canto: más juntas cuanto más gordo. */
    val lineas = Path().apply {
        val k = (g / (1.1f * U)).toInt().coerceIn(3, 22)
        for (i in 1 until k) {
            val d = d0 + (d1 - d0) * (i + 0.3f * azar(17, i)) / k
            val a = p(0.04f, cy, d); val b = p(1f - cx, cy, d); val c = p(1f - cx, 1f - cy - 0.01f * azar(19, i), d)
            moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y)
        }
    }

    // ---- la tapa de delante
    val frenteArriba = cuadLab(p(0f, 0f), p(1f, 0f), p(1f, 0f, d0), p(0f, 0f, d0))
    val frenteDerecha = cuadLab(p(1f, 0f), p(1f, 1f), p(1f, 1f, d0), p(1f, 0f, d0))
    val frente = cara(0f, 0f, 1f, 1f)
    val lomo = 0.15f
    val telaLomo = cara(0f, 0f, lomo, 1f)
    val telaLomoArriba = cuadLab(p(0f, 0f), p(lomo, 0f), p(lomo, 0f, d0), p(0f, 0f, d0))
    private val ex = 0.16f
    private val ey = ex * t.width / t.height
    val esquinas = Path().apply {
        val a = p(1f - ex, 0f); val b = p(1f, 0f); val c = p(1f, ey)
        moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); close()
        val e = p(1f, 1f - ey); val f = p(1f, 1f); val h = p(1f - ex, 1f)
        moveTo(e.x, e.y); lineTo(f.x, f.y); lineTo(h.x, h.y); close()
    }
    val esquinasCanto = Path().apply {
        addPath(cuadLab(p(1f - ex, 0f), p(1f, 0f), p(1f, 0f, d0), p(1f - ex, 0f, d0)))
        addPath(cuadLab(p(1f, 0f), p(1f, ey), p(1f, ey, d0), p(1f, 0f, d0)))
        addPath(cuadLab(p(1f, 1f - ey), p(1f, 1f), p(1f, 1f, d0), p(1f, 1f - ey, d0)))
    }
    /** La trama de la tela, fina, en diagonal. */
    val trama = Path().apply {
        var k = -t.height
        while (k < t.width) {
            moveTo(t.left + k, t.bottom); lineTo(t.left + k + t.height * 0.6f, t.top)
            k += 3.2f * U
        }
    }
    /** La etiqueta impresa, su franja cian, la raya entre el nombre y la cuenta y las cajas de los textos. */
    val etiqueta = cara(0.24f, 0.12f, 0.95f, 0.5f)
    val franja = cara(0.24f, 0.12f, 0.95f, 0.17f)
    val etiquetaSombra = cara(0.25f, 0.13f, 0.965f, 0.515f)
    val raya = Path().apply { val a = p(0.29f, 0.36f); val b = p(0.9f, 0.36f); moveTo(a.x, a.y); lineTo(b.x, b.y) }
    private fun caja(fx0: Float, fy0: Float, fx1: Float, fy1: Float): Rect {
        val a = p(fx0, fy0); val b = p(fx1, fy1)
        return Rect(a.x, a.y, b.x, b.y)
    }
    val cajaNombre1 = caja(0.28f, 0.185f, 0.91f, 0.27f)
    val cajaNombre2 = caja(0.28f, 0.27f, 0.91f, 0.355f)
    val cajaNombre = caja(0.28f, 0.2f, 0.91f, 0.34f)
    val cajaCuenta1 = caja(0.27f, 0.375f, 0.92f, 0.435f)
    val cajaCuenta2 = caja(0.27f, 0.435f, 0.92f, 0.495f)
    /** La pegatina del código, abajo a la derecha, con sus barras (inventadas: no dicen nada). */
    val pegatina = cara(0.56f, 0.8f, 0.9f, 0.9f)
    val barras = Path().apply {
        var x = 0.585f
        var i = 0
        while (x < 0.875f) {
            val a = 0.004f + 0.008f * azar(23, i)
            addPath(cara(x, 0.815f, x + a, 0.885f))
            x += a + 0.006f + 0.007f * azar(29, i); i++
        }
    }
    /** Las tiras de cinta de muestras: rosa, ámbar y cian, pegadas un poco torcidas; la última con la esquina levantada. */
    val cintas = listOf(
        cuadLab(p(0.21f, 0.585f), p(0.93f, 0.565f), p(0.932f, 0.62f), p(0.212f, 0.64f)),
        cuadLab(p(0.3f, 0.665f), p(0.78f, 0.672f), p(0.779f, 0.722f), p(0.299f, 0.715f)),
        cuadLab(p(0.22f, 0.79f), p(0.47f, 0.785f), p(0.5f, 0.84f), p(0.222f, 0.842f)),
    )
    val cintasLuz = listOf(
        cuadLab(p(0.21f, 0.585f), p(0.93f, 0.565f), p(0.93f, 0.572f), p(0.21f, 0.592f)),
        cuadLab(p(0.3f, 0.665f), p(0.78f, 0.672f), p(0.78f, 0.679f), p(0.3f, 0.672f)),
        cuadLab(p(0.22f, 0.79f), p(0.47f, 0.785f), p(0.47f, 0.792f), p(0.22f, 0.797f)),
    )
    val levantada = Path().apply {
        val a = p(0.44f, 0.786f); val b = p(0.5f, 0.84f); val c = p(0.545f, 0.79f)
        moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); close()
    }
    val levantadaSombra = Path().apply {
        val a = p(0.44f, 0.786f); val b = p(0.5f, 0.84f); val c = p(0.56f, 0.81f)
        moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); close()
    }

    // ---- lo que sale: las pestañas por el canto, la hoja doblada y las tiras térmicas por la cabeza
    val pestanas: List<Path>
    val pestanasLuz: List<Path>
    val coloresPestana: List<Int>
    init {
        val ps = ArrayList<Path>(); val ls = ArrayList<Path>(); val cs = ArrayList<Int>()
        val k = n.coerceAtMost(7)
        for (i in 0 until k) {
            val d = d0 + (d1 - d0) * (0.12f + 0.76f * ((i * 0.618f + 0.2f) % 1f))
            val fy = 0.1f + 0.75f * (i + 0.5f) / k.coerceAtLeast(1)
            val alto = 0.075f
            val sale = 7f * U / t.width
            val a = p(1f - cx - 0.02f, fy, d); val b = p(1f - cx + sale, fy + 0.01f, d); val c = p(1f - cx + sale, fy + alto - 0.01f, d); val e = p(1f - cx - 0.02f, fy + alto, d)
            ps.add(cuadLab(a, b, c, e))
            ls.add(cuadLab(a, b, b + Offset(0f, 1f * U), a + Offset(0f, 1f * U)))
            cs.add((i * 5 + 1) % P.PLASTICOS.size)
        }
        pestanas = ps; pestanasLuz = ls; coloresPestana = cs
    }
    /** La hoja cuadriculada que asoma por la cabeza, doblada en su esquina, y su reja. */
    val hoja: Path?
    val hojaDoblez: Path?
    val hojaReja: Path?
    init {
        if (n >= 2) {
            val d = d0 + (d1 - d0) * 0.35f
            val a = p(0.42f, cy, d); val b = p(0.8f, cy, d)
            val sube = (9f + 1.2f * n) * U
            val c = b + Offset(-1f * U, -sube + 5f * U); val e = b + Offset(-6f * U, -sube); val f = a + Offset(0.5f * U, -sube - 0.6f * U)
            hoja = Path().apply { moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(e.x, e.y); lineTo(f.x, f.y); close() }
            hojaDoblez = Path().apply { moveTo(c.x, c.y); lineTo(e.x, e.y); lineTo(e.x + 1.4f * U, e.y + 6.4f * U); close() }
            hojaReja = Path().apply {
                var x = a.x + 3f * U
                while (x < b.x - 2f * U) { moveTo(x, a.y); lineTo(x, a.y - sube + 1f * U); x += 3.2f * U }
                var y = a.y - 3f * U
                while (y > a.y - sube + 1f * U) { moveTo(a.x + 0.5f * U, y); lineTo(b.x - 1.5f * U, y); y -= 3.2f * U }
            }
        } else { hoja = null; hojaDoblez = null; hojaReja = null }
    }
    /** Las tiras de papel térmico de la balanza, curvadas, que asoman por la cabeza (más cuantas más hojas). */
    val tiras: List<Path> = (0 until (n - 3).coerceIn(0, 3)).map { i ->
        val d = d0 + (d1 - d0) * (0.6f + 0.13f * i)
        val fx = 0.12f + 0.11f * i
        val a = p(fx, cy, d); val b = p(fx + 0.045f, cy, d)
        val sube = (8f + 3.5f * i) * U
        val ladeo = (-1.5f + 1.5f * i) * U
        // Una tira recta y angosta, un poco ladeada, con la punta cortada en sesgo por la sierra de la impresora.
        cuadLab(a, b, Offset(b.x + ladeo, b.y - sube + 1.2f * U), Offset(a.x + ladeo, a.y - sube))
    }
    val tirasLinea: List<Path> = tiras.map { q ->
        val r = q.getBounds()
        Path().apply { moveTo(r.left + 1f * U, r.top + 3f * U); lineTo(r.right - 1f * U, r.top + 3.4f * U); moveTo(r.left + 1f * U, r.top + 5f * U); lineTo(r.right - 1.5f * U, r.top + 5.3f * U) }
    }

    // ---- la primera hoja (se ve al abrirse)
    val primera = cara(0f, cy, 1f - cx, 1f - cy, d0)
    val primeraReja = Path().apply {
        var fx = 0.1f
        while (fx < 0.97f) { val a = p(fx, cy + 0.02f, d0); val b = p(fx, 1f - cy - 0.02f, d0); moveTo(a.x, a.y); lineTo(b.x, b.y); fx += 0.05f }
        var fy = 0.06f
        while (fy < 0.96f) { val a = p(0.06f, fy, d0); val b = p(0.97f, fy, d0); moveTo(a.x, a.y); lineTo(b.x, b.y); fy += 0.04f }
    }
    val grafica = Path().apply {
        for (i in 0..14) {
            val f = i / 14f
            val q = p(0.15f + 0.75f * f, 0.48f - 0.28f * (f * f * (3f - 2f * f)) + 0.02f * azar(31, i), d0)
            if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y)
        }
    }
    val ejes = Path().apply {
        val a = p(0.14f, 0.12f, d0); val b = p(0.14f, 0.5f, d0); val c = p(0.92f, 0.5f, d0)
        moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y)
    }
    val tiraPegada = cuadLab(p(0.2f, 0.6f, d0), p(0.7f, 0.59f, d0), p(0.71f, 0.82f, d0), p(0.21f, 0.83f, d0))

    /** Las luces y sombras del cuaderno que no cambian con el estado, guardadas. */
    val luces = LucesCuadernoLab(s, canto.getBounds(), respaldo.getBounds())
    /** Dónde está cada pestaña (para la luz de cada una). */
    val pestanaCentro: List<Offset> = pestanas.map { it.getBounds().center }
}

/**
 * Los degradados de la luz del cuaderno de Laboratorio, por tamaño: la tapa recostada, más clara arriba (mira un poco al techo) y
 * con la sombra de contacto abajo, contra el labio del atril; de noche, el flexo en la cara de la tapa (fuerte a la derecha y
 * arriba, cayendo hacia el lomo), en el canto de las hojas (de cara a él) y en la tira derecha del respaldo.
 */
private class LucesCuadernoLab(s: SitioLibretaLab, canto: Rect, respaldo: Rect) {
    private val t = s.tapa
    private val U = s.U
    private val luzFlexo = mezcla(mezcla(P.TAPA, Color.White, 0.22f), P.FLEXO, 0.3f)
    val flexoTapa: Brush = Brush.radialGradient(
        0f to luzFlexo.copy(alpha = 0.85f), 0.35f to luzFlexo.copy(alpha = 0.55f), 0.7f to luzFlexo.copy(alpha = 0.16f), 1f to luzFlexo.copy(alpha = 0f),
        center = Offset(t.right + 8f * U, t.top + 30f * U), radius = t.width * 1.1f)
    val arribaDia: Brush = Brush.verticalGradient(0f to luzMueble(0.3f), 0.2f to luzMueble(0.15f), 0.55f to Color.Transparent, startY = t.top, endY = t.bottom)
    val arribaNoche: Brush = Brush.verticalGradient(0f to luzFlexo.copy(alpha = 0.16f), 0.4f to Color.Transparent, startY = t.top, endY = t.bottom)
    val contactoDia: Brush = Brush.verticalGradient(0.78f to Color.Transparent, 1f to sombraMueble(0.34f), startY = t.top, endY = t.bottom)
    val contactoNoche: Brush = Brush.verticalGradient(0.74f to Color.Transparent, 1f to P.NOCHE.copy(alpha = 0.5f), startY = t.top, endY = t.bottom)
    val cantoNoche: Brush = Brush.verticalGradient(
        0f to mezcla(P.PAPEL_CANTO, P.FLEXO, 0.5f), 0.55f to mezcla(mezcla(P.PAPEL_CANTO, P.FLEXO, 0.42f), P.NOCHE, 0.14f),
        1f to mezcla(mezcla(P.PAPEL_CANTO, P.FLEXO, 0.32f), P.NOCHE, 0.4f), startY = canto.top, endY = canto.bottom)
    val respaldoNoche: Brush = Brush.horizontalGradient(0f to Color.Transparent, 1f to mezcla(P.INOX, P.FLEXO, 0.4f).copy(alpha = 0.42f),
        startX = t.right - 2f * U, endX = respaldo.right)
}

/**
 * El cuaderno de laboratorio de pie en su atril: la sombra, el respaldo y las mejillas de chapa, la contratapa, el bloque de las
 * hojas con las pestañas de índice y lo que asoma por la cabeza, la tapa de tela violeta con el lomo y las esquinas de tela negra,
 * la etiqueta (el nombre y la cuenta), la pegatina del código y las cintas de muestras, y delante el labio del atril.
 */
internal object CuadernoLibretaLab {
    private var formas: FormasCuadernoLab? = null

    private fun formas(s: SitioLibretaLab, hojas: Int): FormasCuadernoLab {
        val n = when { hojas <= 0 -> 0; hojas < 3 -> 1; else -> (1 + hojas / 6).coerceAtMost(8) }
        return formas?.takeIf { it.t == s.tapa && it.U == s.U && it.g == s.g && it.n == n } ?: FormasCuadernoLab(s, n).also { formas = it }
    }

    /** Los textos de la etiqueta, ya medidos (el medidor de la pantalla guarda pocos): se vacían si cambian la escala o la letra. */
    private val medidas = HashMap<String, TextLayoutResult>()
    private var claveMedidas = ""

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, color: Color, tam: Float, peso: FontWeight, espaciado: Float = 0f) {
        val k = "$density:$fontScale"
        if (k != claveMedidas || medidas.size > 24) { medidas.clear(); claveMedidas = k }
        val clave = "$tam:${caja.width.toInt()}:${caja.height.toInt()}:${color.value}:$texto"
        val capa = medidas[clave] ?: (capaEn(medidor, texto, caja, P.LETRA, color, tam, peso = peso, espaciado = espaciado, minimo = tam * 0.6f) ?: return).also { medidas[clave] = it }
        drawText(capa, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    fun DrawScope.cuaderno(e: EstadoLibreta, s: SitioLibretaLab, a: AireLibretaLab, medidor: TextMeasurer) {
        val f = formas(s, e.hojas)
        val t = s.tapa
        val ab = e.abierto.coerceIn(0f, 1f)
        sombras(s, a, f)
        atrilAtras(s, a, f)
        contratapa(s, a, f)
        bloque(s, a, f)
        asoma(s, a, f)
        if (ab > 0.01f) primeraHoja(s, a, f)
        val sx = 1f - 0.93f * ab
        scale(sx, 1f, Offset(t.left, t.center.y)) {
            tapaCantos(s, a, f)
            tapaCara(s, a, f)
            etiqueta(e, s, a, f, medidor)
            cintas(s, a, f)
            // La sombra de contacto abajo, donde la tapa se apoya en el labio del atril (encima de lo pegado, que está en el mismo plano).
            drawPath(f.frente, if (a.oscuro) f.luces.contactoNoche else f.luces.contactoDia)
        }
        if (ab > 0.01f) drawRect(a.sombra(0.4f * ab), Offset(t.left + t.width * sx, t.top), Size(9f * s.U, t.height))
        atrilDelante(s, a, f)
    }

    /**
     * La sombra del cuaderno: de día, abajo a la derecha, en la pared (lejos, más corrida y blanda) y en la encimera (cerca, honda);
     * de noche, la que le da el flexo, a la izquierda, en la pared que su halo alumbra.
     */
    private fun DrawScope.sombras(s: SitioLibretaLab, a: AireLibretaLab, f: FormasCuadernoLab) {
        val U = s.U
        val d = if (a.oscuro) Offset(-12f * U, 5f * U) else Offset(10f * U, 6f * U)
        clipRect(0f, 0f, size.width, s.copete) {
            translate(d.x, d.y) { drawPath(f.silueta, a.sombra(if (a.oscuro) 0.5f else 0.2f)) }
            translate(d.x * 1.7f, d.y * 1.5f) { drawPath(f.silueta, a.sombra(if (a.oscuro) 0.26f else 0.1f)) }
        }
        clipRect(0f, s.copete, size.width, s.delante) {
            translate(d.x * 0.5f, 3f * U) { drawPath(f.silueta, a.sombra(if (a.oscuro) 0.5f else 0.32f)) }
        }
    }

    /** El atril por detrás del cuaderno: el respaldo de chapa con su pliegue de arriba y la mejilla de la izquierda (de canto). */
    private fun DrawScope.atrilAtras(s: SitioLibretaLab, a: AireLibretaLab, f: FormasCuadernoLab) {
        val r = f.respaldo.getBounds()
        drawPath(f.respaldo, s.pincel(a, P.INOX, r, -0.32f))
        drawPath(f.respaldoFilo, s.pincel(a, P.INOX, r, 0.1f))
        if (a.oscuro) {
            // De noche: la tira de la derecha, de cara al flexo, alumbrada; la de la izquierda, en la sombra del cuaderno.
            drawPath(f.respaldo, f.luces.respaldoNoche)
            clipPath(f.respaldo) { translate(-7f * s.U, 3f * s.U) { drawPath(f.silueta, a.sombra(0.5f)) } }
        }
        val iz = f.mejillaIzq.getBounds()
        drawPath(f.mejillaIzq, s.en(a, P.INOX, iz.center, 0.1f))
        if (a.oscuro) drawPath(f.mejillaIzq, P.FRIO.copy(alpha = 0.6f * s.kFrio(iz.center) + 0.15f))
    }

    /** La contratapa: su cara (se ve en las cejas), su canto de arriba y el de la derecha. */
    private fun DrawScope.contratapa(s: SitioLibretaLab, a: AireLibretaLab, f: FormasCuadernoLab) {
        val t = s.tapa
        val ar = Offset(t.center.x, t.top); val de = Offset(t.right, t.center.y)
        drawPath(f.atrasCara, s.en(a, P.TAPA, de, -0.3f, 0.5f))
        drawPath(f.atrasArriba, s.en(a, P.TAPA_LUZ, ar, 0.05f, 0.8f))
        drawPath(f.atrasDerecha, s.en(a, P.TAPA, de, -0.25f, 0.5f))
    }

    /**
     * El bloque de las hojas: la cabeza, de cara al techo (a la luz), y el canto, de cara a la derecha: de día en su sombra propia,
     * de noche encendido por el flexo, que lo tiene enfrente. Las líneas de las hojas, encima.
     */
    private fun DrawScope.bloque(s: SitioLibretaLab, a: AireLibretaLab, f: FormasCuadernoLab) {
        val t = s.tapa
        val de = Offset(t.right, t.center.y)
        drawPath(f.cabeza, s.pincel(a, P.PAPEL, f.cabeza.getBounds(), 0.18f, 0.8f))
        drawPath(f.canto, if (a.oscuro) f.luces.cantoNoche else s.pincelAlto(a, P.PAPEL_CANTO, f.canto.getBounds(), -0.12f, 0.6f))
        drawPath(f.lineas, s.en(a, P.JUNTA, de, -0.1f).copy(alpha = 0.7f), style = Stroke(0.5f * s.U))
    }

    /** Lo que sale del bloque: las pestañas de índice por el canto, la hoja cuadriculada doblada y las tiras térmicas por la cabeza. */
    private fun DrawScope.asoma(s: SitioLibretaLab, a: AireLibretaLab, f: FormasCuadernoLab) {
        val U = s.U
        val t = s.tapa
        val de = Offset(t.right + 4f * U, t.center.y)
        for (i in f.pestanas.indices) {
            val c = P.PLASTICOS[f.coloresPestana[i]]
            if (a.oscuro) {
                // De noche, cada una con la luz de su sitio (las de arriba, más cerca del flexo), y el plástico entibiado.
                val q = f.pestanaCentro[i]
                drawPath(f.pestanas[i], mezcla(s.en(a, mezcla(c, Color.White, 0.12f), q, 0.25f, 0.6f), P.FLEXO, 0.14f))
                drawPath(f.pestanasLuz[i], mezcla(s.en(a, mezcla(c, Color.White, 0.55f), q, 0.2f, 0.6f), P.FLEXO, 0.3f))
            } else {
                drawPath(f.pestanas[i], s.en(a, c, de, -0.05f, 0.6f))
                drawPath(f.pestanasLuz[i], s.en(a, mezcla(c, Color.White, 0.45f), de, 0.1f, 0.6f))
            }
        }
        // El papel que asoma es opaco: deja su sombra detrás (de día, abajo a la derecha; de noche, a la izquierda) y tiene su filo.
        val ar = Offset(t.center.x, t.top - 12f * U)
        val d = if (a.oscuro) Offset(-1.6f * U, 1.2f * U) else Offset(1.5f * U, 1.3f * U)
        val sombra = a.sombra(if (a.oscuro) 0.45f else 0.3f)
        for (i in f.tiras.indices) {
            translate(d.x, d.y) { drawPath(f.tiras[i], sombra) }
            drawPath(f.tiras[i], s.en(a, Color(0xFFF2F0E6), ar, 0.1f, 0.8f))
            drawPath(f.tiras[i], s.en(a, P.JUNTA, ar, -0.1f), style = Stroke(0.5f * U))
            drawPath(f.tirasLinea[i], s.en(a, P.GRIS_PLASTICO, ar, 0f).copy(alpha = 0.6f), style = Stroke(0.5f * U))
        }
        val h = f.hoja ?: return
        translate(d.x, d.y) { drawPath(h, sombra) }
        drawPath(h, s.en(a, Color(0xFFF2EFE6), ar, 0.1f, 0.8f))
        f.hojaReja?.let { clipPath(h) { drawPath(it, s.en(a, P.CIAN_CLARO, ar, -0.1f).copy(alpha = 0.45f), style = Stroke(0.45f * U)) } }
        drawPath(h, s.en(a, P.JUNTA, ar, -0.2f), style = Stroke(0.5f * U))
        f.hojaDoblez?.let {
            drawPath(it, s.en(a, P.PAPEL_CANTO, ar, -0.15f, 0.8f))
            drawPath(it, a.sombra(0.25f), style = Stroke(0.5f * U))
        }
    }

    /** Al abrirse, la primera hoja: cuadriculada, con los ejes y la curva a lápiz y una tira térmica pegada. */
    private fun DrawScope.primeraHoja(s: SitioLibretaLab, a: AireLibretaLab, f: FormasCuadernoLab) {
        val U = s.U
        val c = s.tapa.center
        drawPath(f.primera, s.pincel(a, P.PAPEL, f.primera.getBounds(), 0.1f, 0.7f))
        drawPath(f.primeraReja, s.en(a, P.CIAN_CLARO, c, 0f).copy(alpha = 0.6f), style = Stroke(0.45f * U))
        drawPath(f.ejes, s.en(a, P.TINTA, c, 0f).copy(alpha = 0.7f), style = Stroke(0.7f * U))
        drawPath(f.grafica, s.en(a, P.ROSA, c, -0.1f), style = Stroke(1.1f * U))
        drawPath(f.tiraPegada, s.en(a, Color(0xFFF2F0E6), c, 0.05f))
        drawPath(f.tiraPegada, a.sombra(0.25f), style = Stroke(0.5f * U))
    }

    /** Los cantos de la tapa de delante: el de arriba (de cara al techo) y el de la derecha, con la tela negra donde la lleva. */
    private fun DrawScope.tapaCantos(s: SitioLibretaLab, a: AireLibretaLab, f: FormasCuadernoLab) {
        val t = s.tapa
        val ar = Offset(t.center.x, t.top); val de = Offset(t.right, t.center.y)
        drawPath(f.frenteArriba, s.en(a, P.TAPA_LUZ, ar, 0.15f, 1f))
        // El canto derecho mira al flexo: de noche, de lo más encendido.
        drawPath(f.frenteDerecha, if (a.oscuro) mezcla(s.en(a, P.TAPA_LUZ, de, 0.35f, 0.6f), P.FLEXO, 0.3f) else s.en(a, P.TAPA, de, -0.2f, 0.6f))
        drawPath(f.telaLomoArriba, s.en(a, P.TELA, ar, 0.25f, 1f))
        drawPath(f.esquinasCanto, if (a.oscuro) mezcla(s.en(a, P.TELA, de, 0.4f, 0.8f), P.FLEXO, 0.22f) else s.en(a, P.TELA, de, 0.05f, 0.8f))
    }

    /**
     * La cara de la tapa: la tela violeta con su trama, el lomo y las esquinas de tela negra. Está recostada: más clara arriba,
     * donde mira al techo (y la sombra de contacto abajo, después). De día, el filo de luz arriba y a la izquierda y la sombra propia
     * a la derecha; de noche, el flexo la enciende desde la derecha y arriba, cayendo hacia el lomo, donde deja su filo el frío.
     */
    private fun DrawScope.tapaCara(s: SitioLibretaLab, a: AireLibretaLab, f: FormasCuadernoLab) {
        val U = s.U
        val t = s.tapa
        drawPath(f.frente, s.pincel(a, P.TAPA, t, 0f, 1f))
        clipPath(f.frente) { drawPath(f.trama, (if (a.oscuro) P.NOCHE else Color(0xFF3B2C78)).copy(alpha = 0.16f), style = Stroke(0.4f * U)) }
        // De día, la tapa se va a su sombra propia hacia la derecha (los tubos están a la izquierda); de noche, el flexo.
        if (!a.oscuro) drawPath(f.frente, Brush.horizontalGradient(0.3f to Color.Transparent, 1f to a.sombra(0.2f), startX = t.left, endX = t.right))
        else drawPath(f.frente, f.luces.flexoTapa)
        val lomo = Rect(t.left, t.top, t.left + t.width * f.lomo, t.bottom)
        drawPath(f.telaLomo, s.pincel(a, P.TELA, lomo, 0.05f, 1f))
        drawPath(f.esquinas, if (a.oscuro) mezcla(s.en(a, P.TELA, Offset(t.right, t.center.y), 0.3f, 1f), P.FLEXO, 0.16f) else s.en(a, P.TELA, Offset(t.right, t.center.y), 0.05f, 1f))
        drawPath(f.frente, if (a.oscuro) f.luces.arribaNoche else f.luces.arribaDia)
        // El borde de la tela del lomo sobre el violeta, con su relieve.
        drawRect(a.sombra(0.3f), Offset(lomo.right, t.top + 1f * U), Size(1.2f * U, t.height - 1f * U))
        if (!a.oscuro) {
            drawRect(a.claro(0.5f), Offset(t.left + s.sesgo, t.top), Size(t.width - 2f * s.sesgo, 1.1f * U))
            drawRect(a.claro(0.35f), Offset(lomo.right + 1.2f * U, t.top), Size(1f * U, t.height))
        } else {
            // El lomo redondeado mira un poco a la izquierda: allí lo pinta el frío del pasillo, un plano y su filo.
            val frio = mezcla(mezcla(P.TELA, P.NOCHE, 0.2f), P.FRIO, 0.2f + 0.3f * s.kFrio(lomo.center))
            drawRect(frio, Offset(t.left + 0.5f * s.sesgo, t.top + 1f * U), Size(3.2f * U, t.height - 1f * U))
            drawRect(mezcla(frio, P.FRIO, 0.4f), Offset(t.left + 0.5f * s.sesgo, t.top + 1f * U), Size(1f * U, t.height - 1f * U))
            drawRect(a.filo(0.75f, s.kFlexo(Offset(t.right, t.top))), Offset(t.right - 1.4f * U - s.sesgo * 0.2f, t.top + 2f * U), Size(1.4f * U, t.height - 4f * U))
        }
    }

    /** La etiqueta impresa: su sombra, el papel, la franja cian, el nombre y la cuenta (en dos renglones si no caben), la raya. */
    private fun DrawScope.etiqueta(e: EstadoLibreta, s: SitioLibretaLab, a: AireLibretaLab, f: FormasCuadernoLab, medidor: TextMeasurer) {
        val U = s.U
        val r = f.etiqueta.getBounds()
        drawPath(f.etiquetaSombra, a.sombra(0.3f))
        drawPath(f.etiqueta, s.pincel(a, P.BLANCO, r, if (a.oscuro) 0.35f else 0.1f, 0.6f))
        drawPath(f.franja, s.pincel(a, P.CIAN, r, 0f, 0.6f))
        drawPath(f.raya, s.en(a, P.CIAN, r.center, 0f), style = Stroke(0.6f * U))
        val tinta = if (a.oscuro) Color(0xFF101820) else P.TINTA
        val nombre = e.nombre
        val corte = nombre.indexOf(' ', nombre.length / 2 - 2).takeIf { it > 0 } ?: nombre.lastIndexOf(' ')
        if (nombre.length > 14 && corte > 0) {
            texto(medidor, nombre.substring(0, corte), f.cajaNombre1, tinta, 12.5f, FontWeight.Medium)
            texto(medidor, nombre.substring(corte + 1), f.cajaNombre2, tinta, 12.5f, FontWeight.Medium)
        } else texto(medidor, nombre, f.cajaNombre, tinta, 13f, FontWeight.Medium)
        val partes = e.cuenta.split(" · ", limit = 2)
        texto(medidor, partes[0], f.cajaCuenta1, tinta.copy(alpha = 0.9f), 8.5f, FontWeight.Normal)
        if (partes.size > 1) texto(medidor, partes[1], f.cajaCuenta2, tinta.copy(alpha = 0.9f), 8.5f, FontWeight.Normal)
        // La pegatina del código, abajo a la derecha.
        val pr = f.pegatina.getBounds()
        drawPath(f.pegatina, s.en(a, P.BLANCO, pr.center, if (a.oscuro) 0.3f else 0.05f, 0.6f))
        drawPath(f.barras, s.en(a, P.TINTA, pr.center, 0f))
    }

    /** Las cintas de muestras pegadas en la tapa, con su brillo arriba; la última con la esquina levantada y su sombra. */
    private fun DrawScope.cintas(s: SitioLibretaLab, a: AireLibretaLab, f: FormasCuadernoLab) {
        val c = s.tapa.center
        val cols = listOf(P.PLASTICOS[1], P.PLASTICOS[2], P.PLASTICOS[0])
        for (i in f.cintas.indices) {
            val r = f.cintas[i].getBounds()
            drawPath(f.cintas[i], s.pincel(a, cols[i], r, 0f, 0.7f))
            drawPath(f.cintasLuz[i], s.en(a, mezcla(cols[i], Color.White, 0.4f), r.center, 0.05f))
        }
        drawPath(f.levantadaSombra, a.sombra(0.3f))
        drawPath(f.levantada, s.en(a, mezcla(cols[2], Color.White, 0.5f), c, 0f, 0.7f))
    }

    /** Lo del atril que está delante: la mejilla de la derecha (de cara al flexo) y el labio de chapa en el que se apoya el pie. */
    private fun DrawScope.atrilDelante(s: SitioLibretaLab, a: AireLibretaLab, f: FormasCuadernoLab) {
        val U = s.U
        val r = f.mejillaDer.getBounds()
        drawPath(f.mejillaDer, s.pincel(a, P.INOX, r, if (a.oscuro) 0.25f else -0.15f))
        drawPath(f.mejillaDerFilo, s.en(a, P.INOX_LUZ, r.center, 0.1f))
        val l = f.labio
        drawRect(a.sombra(0.35f), Offset(l.left + 1.5f * U, l.top - 2.2f * U), Size(l.width - 3f * U, 2.2f * U))
        drawRect(s.pincel(a, P.INOX, l, -0.05f), l.topLeft, l.size)
        drawRect(s.pincel(a, P.INOX_LUZ, Rect(l.left, l.top, l.right, l.top + 2f * U), if (a.oscuro) 0f else 0.25f), l.topLeft, Size(l.width, 2f * U))
        drawRect(a.filo(0.85f, s.kFlexo(Offset(l.right, l.top))), Offset(l.center.x, l.top), Size(l.width / 2f, 1.2f * U))
        drawRect(a.frio(0.6f, s.kFrio(l.topLeft) + 0.2f), Offset(l.left, l.top), Size(l.width * 0.3f, 1.2f * U))
        drawRect(s.en(a, P.INOX_OSC, l.center, -0.1f), Offset(l.left, l.bottom - 1.4f * U), Size(l.width, 1.4f * U))
    }
}
