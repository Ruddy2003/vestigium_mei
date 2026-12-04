package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.ruddy2003.vestigium.ui.LetraExtra
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaLab as P
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.LUZ_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.SOMBRA_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.granoMueble
import io.github.ruddy2003.vestigium.ui.muebles.luzMueble
import io.github.ruddy2003.vestigium.ui.muebles.sombraMueble
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * La paleta de la libreta de Laboratorio: la del Ideario y la de la biblioteca (el azulejo blanco frío y sus juntas grises, la
 * pintura mate gris verdosa, la resina negra de la encimera, el laminado blanco, el acero), más el violeta del cuaderno (el de las
 * tapas del cuaderno abierto del Ideario), la tela negra, el inoxidable del atril y las luces: el flexo, el frío del pasillo y la
 * noche de azul petróleo.
 */
internal object PaletaLibretaLab {
    val PINTURA = Color(0xFF9DAEA6)
    val AZULEJO = Color(0xFFE3EAEC)
    val JUNTA = Color(0xFFA9B5BC)
    val RESINA = Color(0xFF262C2F)
    val RESINA_LUZ = Color(0xFF465055)
    val LAMINADO = Color(0xFFEDF0EC)
    val LAMINADO_OSC = Color(0xFFC6CDCB)
    val CANTO_PVC = Color(0xFFA4ACAF)
    val PVC = Color(0xFFE6EAE7)
    val INOX = Color(0xFFC3CDD3)
    val INOX_OSC = Color(0xFF6F7E87)
    val INOX_LUZ = Color(0xFFF2F6F8)
    val ACERO = Color(0xFF8E9CA4)
    val ACERO_OSC = Color(0xFF4C5A63)
    val PIZARRA = Color(0xFF3C4C55)
    val TELA = Color(0xFF2C3239)
    val TAPA = Color(0xFF5A46A6)
    val TAPA_LUZ = Color(0xFF7C68C6)
    val PAPEL = Color(0xFFF4F6F1)
    val PAPEL_CANTO = Color(0xFFDDE2DD)
    val BLANCO = Color(0xFFF4F6F3)
    val CIAN = Color(0xFF0B8FA3)
    val CIAN_CLARO = Color(0xFF8AD6E0)
    val VIOLETA = Color(0xFF7A5AC8)
    val ROSA = Color(0xFFE0557A)
    val AMARILLO = Color(0xFFF2C84A)
    val VERDE = Color(0xFF4AB86A)
    val GRIS_PLASTICO = Color(0xFF66737B)
    val TINTA = Color(0xFF1B2733)
    val VIDRIO = Color(0xFFD5ECF1)
    val VINILO = Color(0xFF8B9895)
    /** La noche del laboratorio cerrado (la del Ideario), la bombilla del flexo y la luz fría del pasillo. */
    val NOCHE = Color(0xFF0A1A20)
    val NOCHE_FRIA = Color(0xFF16303B)
    val FLEXO = Color(0xFFFFCF8A)
    val FRIO = Color(0xFFCFE7F5)
    /** Las pestañas de índice y la cinta de muestras: los plásticos de colores del laboratorio. */
    val PLASTICOS = listOf(Color(0xFF2FB4C6), Color(0xFFE0557A), Color(0xFFF2C84A), Color(0xFF8E73D6), Color(0xFF4AB86A), Color(0xFFF08A4B))
    val LETRA: FontFamily = LetraExtra.jost
}

/**
 * Una luz blanda y redonda sobre un plano: su centro [c], su radio [r] y su fuerza en el centro [k]. Se apaga sin borde hacia el
 * radio; [pincel] la pinta con el color que toma el plano donde le da y [en] dice cuánto alumbra un punto (con la misma caída).
 */
internal class LuzBlandaLab(val c: Offset, val r: Float, val k: Float) {
    fun en(p: Offset): Float {
        val d = ((p - c).getDistance() / r).coerceIn(0f, 1f)
        var i = 1
        while (i < PASOS.size - 1 && PASOS[i] < d) i++
        val f = (d - PASOS[i - 1]) / (PASOS[i] - PASOS[i - 1])
        return k * (CAIDA[i - 1] + (CAIDA[i] - CAIDA[i - 1]) * f)
    }

    fun pincel(color: Color): Brush {
        val a = color.alpha * k
        return Brush.radialGradient(
            PASOS[0] to color.copy(alpha = a * CAIDA[0]), PASOS[1] to color.copy(alpha = a * CAIDA[1]), PASOS[2] to color.copy(alpha = a * CAIDA[2]),
            PASOS[3] to color.copy(alpha = a * CAIDA[3]), PASOS[4] to color.copy(alpha = 0f), center = c, radius = r)
    }

    private companion object {
        val PASOS = floatArrayOf(0f, 0.3f, 0.6f, 0.85f, 1f)
        val CAIDA = floatArrayOf(1f, 0.74f, 0.32f, 0.08f, 0f)
    }
}

/** El aire del momento: de día o de noche (el modo oscuro), con su sombra y su claro. */
internal class AireLibretaLab(val oscuro: Boolean) {
    /** La sombra con color: de día, el violeta apagado de los muebles; de noche, el azul petróleo. */
    fun sombra(a: Float): Color = if (oscuro) P.NOCHE.copy(alpha = (a * 1.15f).coerceIn(0f, 1f)) else sombraMueble(a)
    /** El filo de luz de lo que mira arriba a la izquierda (de día); de noche, casi nada. */
    fun claro(a: Float): Color = luzMueble(if (oscuro) a * 0.1f else a)
    /** El filo cálido del flexo, de noche, según lo cerca ([k]); de día, nada. */
    fun filo(a: Float, k: Float): Color = P.FLEXO.copy(alpha = if (oscuro) (a * k).coerceIn(0f, 1f) else 0f)
    /** El filo frío del pasillo, de noche, según lo cerca ([k]); de día, nada. */
    fun frio(a: Float, k: Float): Color = P.FRIO.copy(alpha = if (oscuro) (a * k).coerceIn(0f, 1f) else 0f)
}

/**
 * Dónde va cada cosa del rincón de la libreta de Laboratorio, en píxeles, para un lienzo de [w] por [h] y un cuaderno de [hojas]
 * experimentos. Todo se mide en [U] (un dp del alto de diseño), así el rincón no se deforma si cambia el ancho: el atril va al
 * centro y lo de los lados (la balanza, el flexo, el dispensador) se corta por el borde.
 */
internal class SitioLibretaLab(val w: Float, val h: Float, u: Float, hojas: Int) {
    val U = u * (h / (MuebleLibretaLaboratorio.ALTO.value * u)).coerceIn(0.5f, 2f)
    val cx = w * 0.5f

    // ---- la pared y la poyata
    /** La canaleta de los cables, arriba de lado a lado (la de la biblioteca), y el remate del azulejo. */
    val canaletaArriba = 9f * U
    val canaletaAbajo = 22f * U
    val remate = 44f * U
    val azulejo = 49f * U
    /** El lado del azulejo, como el del Ideario. */
    val lado = 30f * U
    /** El copete de resina contra la pared, la cara de arriba de la encimera (de atrás a delante), su canto y el mueble de abajo. */
    val copete = 186f * U
    val fondo = 197f * U
    val delante = 212f * U
    val canto = 220f * U
    val mueble = 223f * U

    // ---- el cuaderno en su atril
    /**
     * El cuaderno, recostado en el atril y visto un poco desde la derecha y desde arriba: el bloque de las hojas ([g], de 5 a 22
     * dp, lo que engorda con los experimentos) entre las dos tapas de cartón ([tabla] cada una); [dir] es hacia dónde se va el
     * grueso (atrás: a la derecha y arriba), así se ven la cabeza y el canto de delante; [v], el grueso entero.
     */
    val g = (4f + 18f * sqrt(hojas.coerceIn(0, 300) / 300f)) * U
    val tabla = 2.4f * U
    val hondo = g + 2f * tabla
    val dir = Offset(0.74f, -0.56f)
    val v = Offset(dir.x * hondo, dir.y * hondo)
    /** Lo que las tapas vuelan sobre el bloque (la ceja). */
    val ceja = 2.4f * U
    /** El labio del atril, donde descansa el pie del cuaderno, y la tapa de delante (más estrecha arriba: [sesgo] de cada lado). */
    val liston = 201f * U
    private val cxL = cx - 10f * U
    val tapa = Rect(cxL - 61f * U, liston - 150f * U, cxL + 61f * U, liston)
    val sesgo = 4.5f * U
    /** El respaldo del atril, detrás del cuaderno (más bajo que él), y el labio, por delante del pie. */
    val respaldoArriba = liston - 96f * U
    val labio = Rect(tapa.left - 12f * U, liston - 9f * U, tapa.right + 16f * U, liston + 5f * U)

    // ---- la balanza, el flexo y el dispensador
    /** La balanza analítica, a la izquierda: el cuerpo con su pantalla y la urna de vidrio encima. */
    val balanza = Rect(cx - 190f * U, 106f * U, cx - 100f * U, 200f * U)
    /**
     * El flexo, a la derecha: el pie, el codo, la rótula de la cabeza y la boca de la pantalla, que mira al cuaderno (a la izquierda
     * y un poco abajo): [eje] es hacia dónde.
     */
    val flexoPie = Offset(cx + 126f * U, 203f * U)
    val codo = Offset(cx + 148f * U, 56f * U)
    val cabeza = Offset(cx + 108f * U, 48f * U)
    val eje = Offset(-0.85f, 0.53f)
    val boca = Offset(cabeza.x + eje.x * 32f * U, cabeza.y + eje.y * 32f * U)
    val bombilla = Offset(cabeza.x + eje.x * 27f * U, cabeza.y + eje.y * 27f * U)
    /** El dispensador de cinta de muestras, delante a la derecha. */
    val dispensador = Rect(cx + 128f * U, 180f * U, cx + 186f * U, 210f * U)

    /**
     * De noche, la luz del flexo en la pared, blanda: un halo ancho alrededor del cuaderno (donde cae su sombra) y el chorro que sale
     * de la pantalla y cae hacia abajo y a la izquierda, en tres manchas, cada una más grande y más tenue.
     */
    val flexoPared = listOf(
        LuzBlandaLab(Offset(cx - 8f * U, 132f * U), 160f * U, 0.4f),
        LuzBlandaLab(Offset(boca.x - 6f * U, boca.y + 14f * U), 32f * U, 0.85f),
        LuzBlandaLab(Offset(boca.x - 14f * U, boca.y + 44f * U), 50f * U, 0.75f),
        LuzBlandaLab(Offset(boca.x - 22f * U, boca.y + 82f * U), 64f * U, 0.55f),
    )
    /** Cuánto alumbra el flexo la pared en [p] (de noche), con las manchas de [flexoPared]. */
    fun kPared(p: Offset): Float {
        var k = 0f
        for (l in flexoPared) k += l.en(p)
        return k.coerceAtMost(1f)
    }
    /**
     * De noche, el frío del pasillo, que entra por la puerta (fuera del cuadro, a la izquierda): en la pared, una luz blanda desde
     * el borde izquierdo; en la poyata, la misma, a la altura de la encimera.
     */
    val frioPared = LuzBlandaLab(Offset(-75f * U, 96f * U), 285f * U, 0.74f)
    val frioPoyata = LuzBlandaLab(Offset(-75f * U, 205f * U), 250f * U, 0.62f)

    private fun dist(a: Offset, b: Offset, fy: Float): Float {
        val dx = (a.x - b.x) / U; val dy = (a.y - b.y) / U * fy
        return sqrt(dx * dx + dy * dy)
    }

    /**
     * Un punto del cuaderno: [fx] y [fy] (de 0 a 1) en el plano de la tapa de delante, de la izquierda (el lomo) a la derecha y de
     * arriba abajo, angostándose hacia arriba; [d], cuánto hacia atrás (de 0, la cara de la tapa, a [hondo]).
     */
    fun punto(fx: Float, fy: Float, d: Float = 0f): Offset {
        val ins = sesgo * (1f - fy)
        return Offset(tapa.left + ins + (tapa.width - 2f * ins) * fx + dir.x * d, tapa.top + tapa.height * fy + dir.y * d)
    }

    /**
     * Cuánto alumbra el flexo un punto (de noche): de golpe cerca y hacia donde mira la pantalla; detrás de ella (a la derecha y
     * arriba del flexo) casi nada.
     */
    fun kFlexo(p: Offset): Float {
        val dx = p.x - bombilla.x; val dy = p.y - bombilla.y
        val d = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
        val cono = ((eje.x * dx + eje.y * dy) / d).coerceIn(-1f, 1f)
        val f = ((cono + 0.2f) / 1.2f).coerceIn(0f, 1f).let { it * it }
        return (2.1f * exp(-dist(p, bombilla, 0.9f) / 78f) * f).coerceIn(0f, 1f)
    }

    /** Cuánto le llega a [p] el frío del pasillo (de noche): lo de la izquierda, y apenas en medio. */
    fun kFrio(p: Offset): Float {
        val x = (p.x - (cx - 150f * U)) / U
        return (0.75f * exp(-x.coerceAtLeast(0f) / 80f)).coerceIn(0f, 0.75f)
    }

    /** La luz de los tubos del techo de día (fuera del cuadro, arriba a la izquierda): 1 allí, menos abajo a la derecha. */
    fun sol(p: Offset): Float {
        val dx = (p.x - (cx - 260f * U)) / U; val dy = (p.y + 90f * U) / U
        return (1.15f * exp(-sqrt(dx * dx + dy * dy * 0.8f) / 330f)).coerceIn(0f, 1f)
    }

    /**
     * El color de [c] en [p] con la luz del momento: [f] lo aclara (positivo, hacia la luz) o lo hunde (negativo, hacia la sombra).
     * De día, los tubos del techo lo pintan según [dia]; de noche, el flexo y el pasillo según lo cerca, y lo demás se hunde en
     * el azul petróleo sin perder su color. [luz] es cuánto del flexo se pinta aquí (de noche): con 0, nada; así se pintan los
     * planos de la pared, que luego alumbra, blanda, `RinconLibretaLab.luzEnLaPared`.
     */
    fun en(a: AireLibretaLab, c: Color, p: Offset, f: Float = 0f, dia: Float = 0.5f, luz: Float = 1f): Color {
        if (!a.oscuro) {
            val r = if (f >= 0f) mezcla(c, LUZ_MUEBLE, f) else mezcla(c, SOMBRA_MUEBLE, -f)
            val s = sol(p)
            return mezcla(mezcla(r, SOMBRA_MUEBLE, 0.22f * (1f - s) * dia), LUZ_MUEBLE, 0.13f * s * dia)
        }
        val kf = kFlexo(p) * luz; val kc = kFrio(p)
        val propio = if (f >= 0f) mezcla(c, Color.White, 0.4f * f) else mezcla(c, P.NOCHE, -f)
        // Lo que alumbra el flexo, con su color cálido; lo que no, hundido en el azul petróleo (algo más frío a la izquierda).
        val luz = mezcla(propio, P.FLEXO, 0.26f)
        val hondo = mezcla(mezcla(propio, P.NOCHE, 0.88f), P.NOCHE_FRIA, 0.3f * kc)
        return mezcla(hondo, luz, 0.88f * kf.pow(0.9f))
    }

    /** Un degradado a lo ancho de [r] con el color de [c] en cinco puntos, con la luz de cada uno ([f], [dia] y [luz], como en [en]). */
    fun pincel(a: AireLibretaLab, c: Color, r: Rect, f: Float = 0f, dia: Float = 0.5f, luz: Float = 1f): Brush {
        val y = r.center.y
        return Brush.horizontalGradient(
            0f to en(a, c, Offset(r.left, y), f, dia, luz), 0.25f to en(a, c, Offset(r.left + r.width * 0.25f, y), f, dia, luz),
            0.5f to en(a, c, Offset(r.center.x, y), f, dia, luz), 0.75f to en(a, c, Offset(r.left + r.width * 0.75f, y), f, dia, luz),
            1f to en(a, c, Offset(r.right, y), f, dia, luz), startX = r.left, endX = maxOf(r.left + 1f, r.right))
    }

    /** Lo mismo a lo alto de [r], en cuatro puntos. */
    fun pincelAlto(a: AireLibretaLab, c: Color, r: Rect, f: Float = 0f, dia: Float = 0.5f, luz: Float = 1f): Brush {
        val x = r.center.x
        return Brush.verticalGradient(
            0f to en(a, c, Offset(x, r.top), f, dia, luz), 0.33f to en(a, c, Offset(x, r.top + r.height * 0.33f), f, dia, luz),
            0.66f to en(a, c, Offset(x, r.top + r.height * 0.66f), f, dia, luz), 1f to en(a, c, Offset(x, r.bottom), f, dia, luz),
            startY = r.top, endY = maxOf(r.top + 1f, r.bottom))
    }
}

/**
 * La libreta de momentos de Laboratorio: el «Cuaderno de laboratorio», de pie y recostado en un atril de acero inoxidable sobre la
 * poyata de la balanza, en otro rincón del mismo laboratorio del Ideario y de la estantería de los cuadernos: el azulejo blanco
 * frío hasta media altura con su remate, la pintura gris verdosa arriba, cruzada por la canaleta de los cables con su regleta, y
 * la encimera de resina negra con su copete sobre el mueble de laminado blanco con sus cajones. El cuaderno es el mismo que el
 * Ideario tiene abierto (las tapas de tela violeta), aquí cerrado y gordo: el lomo y las esquinas de tela negra, la etiqueta
 * impresa con su franja cian (el nombre y la cuenta), el código de barras, las tiras de cinta de muestras pegadas en la tapa, las
 * pestañas de índice de plástico que salen por el canto y, de la cabeza, la hoja cuadriculada doblada con su curva y las tiras de
 * papel térmico de la balanza, más cuantos más experimentos. A la izquierda, la balanza analítica con su urna de vidrio, la
 * navecilla en el platillo y la espátula; a la derecha, el flexo de base pesada y, delante, el dispensador de la cinta.
 *
 * La luz: de día, los tubos del techo, fuera del cuadro arriba a la izquierda (el flexo, apagado). De noche, el flexo encendido a la
 * derecha del cuaderno: enciende la mitad derecha de la tapa, la etiqueta, el canto de las hojas con sus pestañas, la encimera y,
 * blanda, la pared de ese lado, donde el cuaderno deja su sombra a la izquierda; del otro, la luz fría del pasillo, que entra por la
 * puerta (fuera del cuadro, a la izquierda), pinta sin borde la pared, la poyata y la balanza; lo demás se hunde en el azul
 * petróleo del Ideario. Lo fijo (la pared, la poyata y lo de los lados) se pinta una vez por tamaño y modo; el cuaderno, que
 * engorda y se abre, y el atril, que crece con su grueso (el respaldo, `CuadernoLibretaLab.atrilAtras`), en cada dibujo.
 */
internal object MuebleLibretaLaboratorio {
    val ALTO: Dp = 262.dp

    private var clave = ""
    private var imagen: ImageBitmap? = null

    fun DrawScope.libreta(e: EstadoLibreta, medidor: TextMeasurer, oscuro: Boolean) {
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val s = SitioLibretaLab(w, h, density, e.hojas)
        val a = AireLibretaLab(oscuro)
        clipRect(0f, 0f, w, h) {
            val k = "${w.toInt()}:${h.toInt()}:$oscuro:$density"
            var img = imagen
            if (img == null || clave != k) {
                val nueva = ImageBitmap(ceil(w).toInt().coerceAtLeast(1), ceil(h).toInt().coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(nueva), Size(nueva.width.toFloat(), nueva.height.toFloat())) {
                    with(RinconLibretaLab) { rincon(s, a) }
                    granoMueble(Rect(0f, 0f, w, h), oscuro, 0.7f)
                }
                imagen = nueva; clave = k; img = nueva
            }
            drawImage(img, Offset.Zero)
            with(CuadernoLibretaLab) { cuaderno(e, s, a, medidor) }
        }
    }
}
