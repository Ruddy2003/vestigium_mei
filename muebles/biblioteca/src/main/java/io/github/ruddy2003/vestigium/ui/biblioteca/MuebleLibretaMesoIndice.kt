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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import io.github.ruddy2003.vestigium.ui.LetraExtra
import io.github.ruddy2003.vestigium.ui.TemaId
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.AMATE
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.AMATE_CLARO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.AZUL
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.CINABRIO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.ESTUCO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.LLAMA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.NEGRO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.NOCHE
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.juegoTonos

/**
 * Los caminos de una pestaña, armados una vez por tamaño: la página del códice doblada en dos y de pie, con el pliegue hacia
 * delante (por eso su orilla de arriba y la de abajo bajan un poco hacia el pliegue), su marco rojo, el registro de arriba que se
 * pinta del color del ánimo y la guía roja de debajo; y, sin ánimo, la hoja de amate en crudo, plana, de orilla rota.
 */
private class FormasPestanaMeso(val w: Float, val h: Float, private val u: Float) {
    val caja = Rect(2.5f * u, 2.5f * u, w - 3f * u, h - 3f * u)
    private val cx = caja.center.x
    /** Lo que baja el pliegue, que viene hacia delante. */
    private val v = 2.6f * u

    private fun vee(l: Float, t: Float, r: Float, b: Float) = Path().apply {
        moveTo(l, t); lineTo(cx, t + v); lineTo(r, t); lineTo(r, b - v); lineTo(cx, b); lineTo(l, b - v); close()
    }

    val hoja: Path = vee(caja.left, caja.top, caja.right, caja.bottom)
    /** El marco rojo, apenas dentro de la orilla. */
    val marco: Path = vee(caja.left + 1.2f * u, caja.top + 1.2f * u, caja.right - 1.2f * u, caja.bottom - 1.2f * u)
    /** Las dos mitades: la de la izquierda mira a la puerta; la de la derecha, a la tea. */
    val izquierda: Path = Path().apply {
        moveTo(caja.left, caja.top); lineTo(cx, caja.top + v); lineTo(cx, caja.bottom); lineTo(caja.left, caja.bottom - v); close()
    }
    val derecha: Path = Path().apply {
        moveTo(cx, caja.top + v); lineTo(caja.right, caja.top); lineTo(caja.right, caja.bottom - v); lineTo(cx, caja.bottom); close()
    }
    /** El registro pintado: más de un tercio de la pestaña (34.9 × 25.2 dp de los 44 × 56, y el pliegue que baja). */
    private val rt = caja.top + 1.8f * u
    private val rb = caja.top + 27f * u
    val registro: Path = Path().apply {
        val l = caja.left + 1.8f * u; val r = caja.right - 1.8f * u
        moveTo(l, rt); lineTo(cx, rt + v); lineTo(r, rt); lineTo(r, rb); lineTo(cx, rb + v); lineTo(l, rb); close()
    }
    /** La guía roja bajo el registro. */
    val guia: Path = Path().apply {
        val y = rb + 1.7f * u
        moveTo(caja.left + 1.8f * u, y); lineTo(cx, y + v); lineTo(caja.right - 1.8f * u, y)
    }
    val pliegueArriba = Offset(cx, caja.top + v)
    val pliegueAbajo = Offset(cx, caja.bottom)
    val cajaSemana = Rect(caja.left + 2f * u, rt + v, caja.right - 2f * u, rb)
    val cajaDia = Rect(caja.left + 1f * u, rb + 2.6f * u + v * 0.5f, caja.right - 1f * u, caja.bottom - 2.2f * u)

    // ---- sin ánimo
    /** La hoja de amate sin estucar: plana, con la orilla de arriba rota y las de los lados un poco desparejas. */
    val amate: Path = Path().apply {
        val l = caja.left; val r = caja.right; val t = caja.top + 3f * u; val b = caja.bottom
        moveTo(l + 0.3f * u, t + 1.4f * u)
        val dientes = floatArrayOf(0.2f, -1.2f, 0.9f, -0.4f, 1.6f, -0.8f, 0.4f, -1.5f, 0.7f, -0.2f, 1.1f)
        for (i in dientes.indices) lineTo(l + (r - l) * (i + 1) / (dientes.size + 1), t + dientes[i] * u)
        lineTo(r - 0.2f * u, t + 0.8f * u); lineTo(r + 0.3f * u, t + 20f * u); lineTo(r, b)
        lineTo(l + 18f * u, b + 0.3f * u); lineTo(l, b - 0.2f * u); lineTo(l - 0.3f * u, t + 22f * u); close()
    }
    /** Las fibras de la corteza machacada: una trama suelta, sesgada. */
    val fibras: Path = Path().apply {
        val t = caja.top + 4f * u
        for (i in 0 until 5) {
            val x = caja.left + (i * 7.6f + 2.5f) * u
            moveTo(x, t); lineTo(x + 5f * u, caja.bottom - 1f * u)
            moveTo(x + 6f * u, t + 1f * u); lineTo(x - 2f * u, caja.bottom - 1.5f * u)
        }
    }
    val cajaSemanaSola = Rect(caja.left + 1f * u, caja.top + 7f * u, caja.right - 1f * u, caja.top + 19f * u)
    val cajaDiaSola = Rect(caja.left + 1f * u, caja.top + 22f * u, caja.right - 1f * u, caja.bottom - 2f * u)
}

/**
 * El índice de la libreta de Mesoamérica. Cada día es una página del códice doblada en dos y de pie, con el pliegue hacia
 * delante: de estuco, con su marco rojo, el registro de arriba pintado del color del ánimo (más de un tercio de la pestaña) con
 * su contorno negro y la guía roja debajo, la letra de la semana en él y el día a tinta. El ánimo sigue los pigmentos del códice
 * (el cinabrio, el almagre, el ocre amarillo en medio, el verde y el azul maya). Sin ánimo: la hoja de amate en crudo, sin estucar
 * ni doblar, plana y de orilla rota (lo dice la forma). De noche, la mitad de la izquierda toma el frío de la luna y la de la
 * derecha el calor de la tea. El rótulo del mes: la banda de grecas del muro, con el mes en medio.
 */
internal object IndiceLibretaMeso {
    private val LETRA = LetraExtra.codice
    private var formas: FormasPestanaMeso? = null

    private fun formas(w: Float, h: Float, u: Float): FormasPestanaMeso =
        formas?.takeIf { it.w == w && it.h == h } ?: FormasPestanaMeso(w, h, u).also { formas = it }

    /** Los textos ya medidos, con su tinta: uno por modo; se vacían si cambian la escala o el tamaño. */
    private val medidas = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())
    private val claveMedidas = FloatArray(3)

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, tinta: Color, tam: Float, peso: FontWeight, oscuro: Boolean) {
        val k = claveMedidas
        if (k[0] != density || k[1] != fontScale || k[2] != size.width) { medidas.forEach { it.clear() }; k[0] = density; k[1] = fontScale; k[2] = size.width }
        val mapa = medidas[if (oscuro) 1 else 0]
        if (mapa.size > 160) mapa.clear()
        val clave = "$tam:${tinta.value}:${caja.width}:$texto"
        val capa = mapa[clave] ?: (capaEn(medidor, texto, caja, LETRA, tinta, tam, peso = peso, minimo = tam * 0.55f) ?: return).also { mapa[clave] = it }
        drawText(capa, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    /** El papel de noche: hundido en el azul negro del cuarto y apenas tibio de la tea, para que el día se siga leyendo. */
    private fun papel(c: Color, oscuro: Boolean, f: Float = 0.3f) = if (oscuro) mezcla(mezcla(c, NOCHE, f), LLAMA, 0.06f) else c

    private val SOMBRA = Color(0xFF3A2436).copy(alpha = 0.3f)
    private val SOMBRA_NOCHE = Color(0xFF05040C).copy(alpha = 0.55f)
    private val LUZ_IZQ = Color.White.copy(alpha = 0.12f)
    private val SOMBRA_DER = Color(0xFF3A2436).copy(alpha = 0.13f)
    private val LUNA_IZQ = Color(0xFFAEC4E6).copy(alpha = 0.1f)
    private val TEA_DER = Color(0xFFFFB25A).copy(alpha = 0.1f)
    private val FIBRA = AMATE.copy(alpha = 0.55f)
    private val CLARA = Color(0xFFFFF4DC)
    private val FINO = Stroke(0f)

    fun DrawScope.pestana(e: EstadoPestana, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val f = formas(w, h, u)
        val sombra = if (oscuro) SOMBRA_NOCHE else SOMBRA
        val tono = tintaAnimoMeso(e.tono, oscuro)
        val negro = papel(NEGRO, oscuro, 0.1f)
        if (tono != null) {
            translate(1.2f * u, 1.6f * u) { drawPath(f.hoja, sombra) }
            drawPath(f.hoja, papel(ESTUCO, oscuro))
            val pintura = if (oscuro) mezcla(tono, NOCHE, 0.08f) else tono
            drawPath(f.registro, pintura)
            // El doblez: la mitad que mira a la puerta, clara (de noche, con la luna); la otra, en sombra (de noche, con la tea).
            drawPath(f.izquierda, if (oscuro) LUNA_IZQ else LUZ_IZQ)
            drawPath(f.derecha, if (oscuro) TEA_DER else SOMBRA_DER)
            drawPath(f.registro, negro, style = Stroke(0.9f * u))
            val rojo = papel(CINABRIO, oscuro, 0.12f)
            drawPath(f.marco, rojo, style = Stroke(0.9f * u))
            drawPath(f.guia, rojo, style = Stroke(0.8f * u))
            drawLine(sombra, f.pliegueArriba, f.pliegueAbajo, 0.8f * u)
            texto(medidor, e.semana, f.cajaSemana, tintaSobre(pintura, negro), 11f, FontWeight.Bold, oscuro)
            texto(medidor, e.dia, f.cajaDia, negro, 17f, FontWeight.SemiBold, oscuro)
        } else {
            // Sin ánimo: la hoja de amate en crudo, plana y de orilla rota (otra forma, otro papel).
            translate(1f * u, 1.4f * u) { drawPath(f.amate, sombra) }
            drawPath(f.amate, papel(AMATE_CLARO, oscuro))
            drawPath(f.fibras, papel(FIBRA, oscuro, 0.2f), style = FINO)
            drawPath(f.amate, papel(AMATE, oscuro).copy(alpha = 0.6f), style = Stroke(0.6f * u))
            texto(medidor, e.semana, f.cajaSemanaSola, if (oscuro) negro else negro.copy(alpha = 0.75f), 9.5f, FontWeight.Bold, oscuro)
            texto(medidor, e.dia, f.cajaDiaSola, negro, 17f, FontWeight.SemiBold, oscuro)
        }
    }

    /** La tinta de la letra sobre la pintura: negra si alcanza 4.5:1; si no, clara de estuco. */
    private fun tintaSobre(c: Color, negro: Color): Color {
        val l = c.luminance()
        return if ((l + 0.05f) / (negro.luminance() + 0.05f) >= 4.5f) negro else CLARA
    }

    // ---------------------------------------------------------------- el rótulo del mes

    private val rotulos = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())
    private var grecas: Pair<Float, Array<Path>>? = null

    /** Las grecas escalonadas de las dos puntas (el escalón que sube y el gancho que se enrosca), rojas y azules, por ancho. */
    private fun grecas(w: Float, h: Float, u: Float): Array<Path> = grecas?.takeIf { it.first == w * 1000f + h }?.second
        ?: arrayOf(Path(), Path()).also { ps ->
            val g0 = 7f * u; val g1 = h - 7f * u
            val gh = (g1 - g0) * 0.78f
            var k = 0
            for (x0 in floatArrayOf(12f * u, w - 12f * u - gh * 2.37f)) {
                for (j in 0 until 2) {
                    val o = Offset(x0 + j * gh * 1.25f, g0 + (g1 - g0) * 0.11f)
                    ps[k % 2].apply {
                        moveTo(o.x, o.y + gh); lineTo(o.x, o.y + gh * 0.66f); lineTo(o.x + gh * 0.22f, o.y + gh * 0.66f); lineTo(o.x + gh * 0.22f, o.y + gh * 0.33f)
                        lineTo(o.x + gh * 0.44f, o.y + gh * 0.33f); lineTo(o.x + gh * 0.44f, o.y); lineTo(o.x + gh * 1.12f, o.y); lineTo(o.x + gh * 1.12f, o.y + gh * 0.62f)
                        lineTo(o.x + gh * 0.78f, o.y + gh * 0.62f); lineTo(o.x + gh * 0.78f, o.y + gh * 0.32f)
                    }
                    k++
                }
            }
            grecas = (w * 1000f + h) to ps
        }

    fun DrawScope.rotuloMes(texto: String, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        // La banda de estuco crema entre sus filetes de negro de humo, con su sombra y la raya azul de debajo.
        val banda = Rect(6f * u, 6f * u, w - 6f * u, h - 7f * u)
        drawRect(if (oscuro) SOMBRA_NOCHE else SOMBRA, Offset(banda.left + 1.2f * u, banda.top + 1.8f * u), banda.size)
        drawRect(papel(ESTUCO, oscuro, 0.32f), banda.topLeft, banda.size)
        drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = if (oscuro) 0.04f else 0.12f), Color.Transparent, Color.Black.copy(alpha = 0.1f)), banda.top, banda.bottom), banda.topLeft, banda.size)
        val g = grecas(w, h, u)
        val gh = (h - 14f * u) * 0.78f
        drawPath(g[0], papel(CINABRIO, oscuro, 0.12f), style = Stroke(gh * 0.17f))
        drawPath(g[1], papel(AZUL, oscuro, 0.12f), style = Stroke(gh * 0.17f))
        val negro = papel(NEGRO, oscuro, 0.1f)
        drawRect(negro, Offset(banda.left, banda.top - 1.2f * u), Size(banda.width, 2f * u))
        drawRect(negro, Offset(banda.left, banda.bottom - 0.6f * u), Size(banda.width, 1.8f * u))
        drawRect(papel(AZUL, oscuro, 0.12f), Offset(banda.left, banda.bottom + 2.4f * u), Size(banda.width, 1.6f * u))
        val mapa = rotulos[if (oscuro) 1 else 0]
        if (mapa.size > 24) mapa.clear()
        val clave = "$w:$density:$fontScale:$texto"
        val ancho = w - 24f * u - gh * 2.37f * 2f - 12f * u
        val capa = mapa[clave] ?: (capaEn(medidor, texto, Rect(0f, 0f, ancho, 15f * u), LETRA, legibleMeso(papel(ESTUCO, oscuro, 0.32f), negro), 14f,
            peso = FontWeight.Bold, espaciado = 0.5f, minimo = 8f) ?: return).also { mapa[clave] = it }
        drawText(capa, topLeft = Offset(w / 2f - capa.size.width / 2f, banda.center.y - capa.size.height / 2f))
    }

    // ---------------------------------------------------------------- el color del ánimo

    /**
     * Los pigmentos del códice, de bajo a alto: el cinabrio, el almagre, el ocre amarillo (el ánimo de en medio), el verde y el
     * azul maya. Siguen la escala del tema (`juegoTonos`: el cinabrio, el estuco y el azul maya).
     */
    private val TINTES = listOf(
        0f to Color(0xFFA3301E), 0.25f to Color(0xFFBC5A3C), 0.5f to Color(0xFFD9A645),
        0.7f to Color(0xFF8E9E4A), 0.85f to Color(0xFF3E8A5E), 1f to Color(0xFF2C7F9C),
    )
    private val ESCALAS: Pair<List<Color>, List<Color>> by lazy { juegoTonos(TemaId.MESO, false) to juegoTonos(TemaId.MESO, true) }
    private val HECHOS = HashMap<Long, Color>()

    /**
     * El pigmento del ánimo [t] (el color que la app da al día): se ubica en la escala del tema (la de noche, si es de noche) y se
     * toma el mismo punto en [TINTES]; si no está en la escala, queda igual. Se guarda lo ya buscado.
     */
    fun tintaAnimoMeso(t: Color?, oscuro: Boolean): Color? {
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
