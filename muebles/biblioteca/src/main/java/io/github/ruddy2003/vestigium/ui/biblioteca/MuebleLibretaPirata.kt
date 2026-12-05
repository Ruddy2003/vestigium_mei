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
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.LUZ_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.SOMBRA_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.granoMueble
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Los colores de la libreta de Pirata: los de la bodega del Ideario (el pino embreado del forro, el roble de las cuadernas y del
 * durmiente, la brea y la estopa de las costuras, el hierro y su óxido, la sal) y los de lo que hay en este rincón (el cofre
 * pintado de azul gastado, el latón de sus cantoneras, el cáñamo de los cabos, el peltre y el asta del farol, el cuerno del
 * tintero) y de la bitácora (la lona de vela curtida, rojiza, la badana del lomo, el pergamino de la etiqueta y las hojas, la
 * tinta de agallas y el lacre).
 */
internal object PaletaLibretaPirata {
    /** El pino embreado del forro (su tono medio y su sombra), la brea de las costuras y la estopa. */
    val CASCO = Color(0xFF7A5A3A)
    val CASCO_OSC = Color(0xFF4E3826)
    val ALQUITRAN = Color(0xFF2E2622)
    val ESTOPA = Color(0xFFB59C70)
    /** El roble de la cuaderna, del durmiente, de la escala y del plan, gastado. */
    val ROBLE = Color(0xFF8E6A44)
    val ROBLE_LUZ = Color(0xFFB08A58)
    val ROBLE_OSC = Color(0xFF5A4028)
    val VETA = Color(0xFF2A1C10)
    /** El hierro de los clavos y su óxido; el latón de las cantoneras; el peltre del farol. */
    val HIERRO = Color(0xFF4C4E58)
    val OXIDO = Color(0xFF9A5A2E)
    val BRONCE = Color(0xFFDAB556)
    val PELTRE = Color(0xFF9EA09A)
    /** El cofre pintado de azul gastado (el del Ideario) y la madera que asoma en los desconchones. */
    val AZUL = Color(0xFF3E5A6A)
    val AZUL_LUZ = Color(0xFF5E7A88)
    /** La lona cruda (la sal, el asta del farol) y el cáñamo de los cabos. */
    val LONA = Color(0xFFE9DEC2)
    val LONA_OSC = Color(0xFFB9A886)
    val CABO = Color(0xFFCDB47C)
    val CABO_OSC = Color(0xFF8E7444)
    /**
     * La bitácora: la lona de vela curtida (la de las velas teñidas con corteza y almagre, rojiza), su luz y su sombra; la badana
     * parda del lomo y de las puntas.
     */
    val VELA = Color(0xFF8E4630)
    val VELA_LUZ = Color(0xFFB8704E)
    val VELA_OSC = Color(0xFF5A2A1C)
    val BADANA = Color(0xFF4E3828)
    val BADANA_OSC = Color(0xFF2C2018)
    /** El pergamino de la etiqueta, el papel de las hojas (con su canto), la carta doblada, la tinta y el lacre. */
    val PERGAMINO = Color(0xFFF0E5C8)
    val HOJA = Color(0xFFE6D8B4)
    val HOJA_OSC = Color(0xFFB9A57C)
    val CARTA = Color(0xFFC9CDBE)
    val TINTA = Color(0xFF22170E)
    val LACRE = Color(0xFFA02C1C)
    /** El cuerno del tintero y de la pluma; el boj del carretel. */
    val CUERNO = Color(0xFFD9C08A)
    val CUERNO_OSC = Color(0xFF8C6E3E)
    val BOJ = Color(0xFFC79A5C)

    /**
     * La luz: de día, la de la escotilla (crema, de arriba a la izquierda); de noche, el azul negro de brea de la bodega (el del
     * Ideario), la llama de sebo del farol, su ámbar en lo que alumbra, su fuego, y la luna que baja por el enjaretado, fría.
     */
    val SOL = LUZ_MUEBLE
    val SOMBRA = SOMBRA_MUEBLE
    val NOCHE = Color(0xFF0B1426)
    val LLAMA = Color(0xFFFFB860)
    val AMBAR = Color(0xFFE3A055)
    val FUEGO = Color(0xFFFFF0CF)
    val LUNA = Color(0xFFB8CBE6)
    /** El azul hondo con que la luna tiñe lo que el farol no alcanza (no aclara: enfría). */
    val AZUL_LUNA = Color(0xFF2A4470)

    val LETRA: FontFamily = LetraExtra.caslon
}

/**
 * La luz del momento en la libreta de Pirata: de día, la de la escotilla, fuera del cuadro arriba a la izquierda (como en el
 * Ideario); de noche, el farol de pie en el cofre, a la derecha, y la luna por el enjaretado, a la izquierda; lo demás se hunde en
 * el azul negro de brea de la bodega, cada cosa en su color.
 */
internal class AireLibretaPirata(val oscuro: Boolean) {
    private val P = PaletaLibretaPirata

    /**
     * El color [c] con la luz del momento. [f] es el plano: positivo, el que mira a la luz (de día, arriba a la izquierda; de noche,
     * a la fuente que más le llega); negativo, el que le da la espalda. [sol] es cuánta luz de día le llega; [farol] y [luna],
     * cuánta de cada una de noche.
     */
    fun luz(c: Color, f: Float = 0f, sol: Float = 0.5f, farol: Float = 0f, luna: Float = 0f): Color {
        if (!oscuro) {
            val b = if (f >= 0f) mezcla(c, P.SOL, 0.32f * f) else mezcla(c, P.SOMBRA, -0.42f * f)
            return mezcla(mezcla(b, P.SOMBRA, 0.16f * (1f - sol)), P.SOL, 0.1f * sol)
        }
        val k = farol.coerceIn(0f, 1f)
        val l = luna.coerceIn(0f, 1f)
        // Hundido: de su mismo tono, oscuro, con el aire de la bodega; el farol lo devuelve a su color.
        val hondo = Color(c.red * 0.24f + P.NOCHE.red * 0.5f, c.green * 0.24f + P.NOCHE.green * 0.5f, c.blue * 0.24f + P.NOCHE.blue * 0.5f, c.alpha)
        var r = mezcla(hondo, c, k.pow(0.85f).coerceAtMost(0.94f))
        // La llama de sebo tiñe de ámbar, más lo pálido (el pergamino, la lona) que lo de color hondo.
        val alto = maxOf(c.red, c.green, c.blue)
        val sat = if (alto > 0f) (alto - minOf(c.red, c.green, c.blue)) / alto else 0f
        r = mezcla(r, P.AMBAR, 0.36f * k * (1f - 0.45f * sat))
        // La luna no aclara: tiñe de azul hondo, y un poco más claro, lo que el farol no alcanza.
        if (l > 0f) r = mezcla(r, P.AZUL_LUNA, 0.7f * l * (1f - k))
        if (f > 0f) r = mezcla(r, if (k >= l) P.FUEGO else P.LUNA, 0.22f * f * maxOf(k, l))
        else if (f < 0f) r = mezcla(r, P.NOCHE, -0.38f * f)
        return r
    }

    /** La sombra con color: de día, violeta; de noche, el azul negro de la bodega. */
    fun sombra(a: Float): Color = if (oscuro) P.NOCHE.copy(alpha = (a * 1.25f).coerceIn(0f, 1f)) else P.SOMBRA.copy(alpha = a.coerceIn(0f, 1f))

    /** El brillo: de día, crema; de noche, el de la llama si le llega o el de la luna. */
    fun brillo(a: Float, farol: Float = 0f, luna: Float = 0f): Color =
        if (!oscuro) P.SOL.copy(alpha = a.coerceIn(0f, 1f))
        else if (farol >= luna) P.FUEGO.copy(alpha = (a * farol).coerceIn(0f, 1f))
        else P.LUNA.copy(alpha = (a * (0.25f + luna)).coerceIn(0f, 1f))
}

/**
 * Dónde va cada cosa del rincón de la libreta de Pirata, en píxeles, para un lienzo de [w] por [h]. Todo se mide en [U] (un dp
 * del alto de diseño, 256), así el rincón no se deforma si cambia el ancho: el cofre con la bitácora va al centro y lo de los
 * lados (la escala, la cuaderna, el carretel) se corta por el borde en un teléfono angosto.
 */
internal class SitioLibretaPirata(val w: Float, val h: Float, u: Float) {
    val U = u * (h / (MuebleLibretaPirata.ALTO.value * u)).coerceIn(0.5f, 2f)
    /** El eje de la escena. */
    val cx = w * 0.5f

    /** Hacia dónde se va lo hondo (hacia el forro): arriba a la izquierda, porque se mira desde la izquierda y desde arriba. */
    val dir = Offset(-0.76f, -0.6f)

    /** El techo de la bodega (la cubierta vista por debajo), el durmiente con sus pernos y el plan (el piso), junto al forro. */
    val techo = 7f * U
    val durmiente = 21f * U
    val plan = 226f * U
    /** El alto de una traca del forro y lo que se comban hacia los lados. */
    val traca = 17f * U

    /** La cuaderna de la derecha: su borde izquierdo y derecho, y dónde termina el codo arriba. */
    val cuadernaIzq = cx + 158f * U
    val cuadernaDer = cx + 178f * U
    val codo = 54f * U

    /** La escala de la escotilla, de perfil: el pie (abajo, a la izquierda) y la cabeza (arriba), de la gualdera de delante. */
    val escalaPie = Offset(cx - 236f * U, 262f * U)
    val escalaCabeza = Offset(cx - 130f * U, -6f * U)

    /**
     * El cofre: el frente (más ancho abajo), la tapa (su cara de arriba, que se ve, y su canto) y lo hondo (el costado de la
     * izquierda y la cara de arriba de la tapa van [fondo] hacia el forro, en [dir]).
     */
    val cofreIzq = cx - 98f * U
    val cofreDer = cx + 98f * U
    val cofreEnsancha = 7f * U
    val tapaFrente = 174f * U
    val tapaCanto = 184f * U
    val cofreAbajo = 246f * U
    val vuelo = 3f * U
    val fondo = 30f * U

    /** La bitácora: la tapa de delante, de pie en el cofre, y lo que se angosta arriba (recostada en el forro). */
    val tapa = Rect(cx - 52f * U, 32f * U, cx + 62f * U, 171.5f * U)
    val sesgo = 3f * U

    /** El farol de pie en el cofre (a la derecha): el pie y la llama; el tintero de cuerno (a la izquierda). */
    val farolX = cx + 86f * U
    val farolPie = 168f * U
    val llama = Offset(farolX, 143f * U)
    val tintero = Offset(cx - 86f * U, 169f * U)

    /** El carretel de la corredera, de pie en el plan a la derecha del cofre; el cabo adujado en el plan, a la izquierda. */
    val carretel = Offset(cx + 138f * U, 238f * U)
    val adujada = Offset(cx - 154f * U, 243f * U)

    /** El enjaretado de la escotilla: dónde cae su cuadrícula en el forro (de día, el sol; de noche, la luna). */
    val rejaA = Offset(cx - 204f * U, 30f * U)
    val rejaB = Offset(cx - 98f * U, 44f * U)
    val rejaD = Offset(cx - 226f * U, 142f * U)

    /**
     * Cuánto alumbra el farol un punto (de noche): fuerte cerca y, más blando, hasta la bitácora y el cofre; arriba, el sombrerete
     * corta. Lo que está debajo de la tapa del cofre (su frente y el plan a su izquierda) queda a la sombra del propio cofre: el
     * farol está encima, casi en su esquina derecha.
     */
    fun kFarol(p: Offset): Float {
        val dx = (p.x - llama.x) / U
        var dy = (p.y - llama.y) / U
        if (dy < 0f) dy *= 1.15f else dy *= 0.85f
        var k = 2.6f * exp(-sqrt(dx * dx + dy * dy) / 58f)
        if (p.y > tapaFrente + 1f * U) {
            val t = ((cofreDer + 4f * U - p.x) / (26f * U)).coerceIn(0f, 1f)
            k *= 1f - 0.8f * t * t * (3f - 2f * t)
        }
        return k.coerceIn(0f, 1f)
    }

    /** Cuánto le llega a [p] la luna del enjaretado (de noche): la izquierda y lo alto, en blando. */
    fun kLuna(p: Offset): Float {
        val dx = (p.x - (cx - 230f * U)) / U; val dy = (p.y + 10f * U) / U
        val crudo = 0.9f * exp(-sqrt(dx * dx * 0.9f + dy * dy * 0.7f) / 190f)
        return 0.7f * (1f - exp(-crudo / 0.7f))
    }

    /** La luz de día, alta, de arriba a la izquierda (la escotilla, fuera del cuadro). */
    fun sol(p: Offset): Float {
        val dx = (p.x - (cx - 230f * U)) / U; val dy = (p.y + 60f * U) / U
        return (1.15f * exp(-sqrt(dx * dx * 0.6f + dy * dy) / 330f)).coerceIn(0f, 1f)
    }

    /** El color de [c] en [p] con la luz del momento, en un plano [f] (ver [AireLibretaPirata.luz]). */
    fun en(a: AireLibretaPirata, c: Color, p: Offset, f: Float = 0f): Color =
        if (!a.oscuro) a.luz(c, f, sol(p)) else a.luz(c, f, 0f, kFarol(p), kLuna(p))

    /** Lo mismo con un plano de día y otro de noche (lo que mira a la escotilla no es lo que mira al farol). */
    fun en2(a: AireLibretaPirata, c: Color, p: Offset, dia: Float, noche: Float, ff: Float = 1f, fl: Float = 1f): Color =
        if (!a.oscuro) a.luz(c, dia, sol(p)) else a.luz(c, noche, 0f, kFarol(p) * ff, kLuna(p) * fl)

    /** Un degradado a lo ancho de [r] con el color de [c] en [n] puntos, con la luz de cada uno (a la altura de en medio). */
    fun pincel(a: AireLibretaPirata, c: Color, r: Rect, f: Float = 0f, n: Int = 7, y: Float = r.center.y): Brush {
        val paradas = Array(n) { i ->
            val t = i / (n - 1f)
            t to en(a, c, Offset(r.left + r.width * t, y), f)
        }
        return Brush.horizontalGradient(*paradas, startX = r.left, endX = maxOf(r.left + 1f, r.right))
    }

    /** Lo mismo, de arriba abajo. */
    fun pincelV(a: AireLibretaPirata, c: Color, r: Rect, f: Float = 0f, n: Int = 4, x: Float = r.center.x): Brush {
        val paradas = Array(n) { i ->
            val t = i / (n - 1f)
            t to en(a, c, Offset(x, r.top + r.height * t), f)
        }
        return Brush.verticalGradient(*paradas, startY = r.top, endY = maxOf(r.top + 1f, r.bottom))
    }
}

/**
 * La libreta de momentos de Pirata: la «Bitácora de a bordo», de pie en la tapa del cofre de marino, recostada en el forro de la
 * bodega del Ideario, junto a la escala de la escotilla. El libro es grueso, forrado a mano de lona de vela curtida (rojiza, la
 * de las velas teñidas con corteza), con el lomo y las puntas de badana, la costura de velero en los bordes, una mancha de sal y la etiqueta de pergamino con
 * el nombre y la cuenta; lo atan dos vueltas de un cabo de cáñamo con su nudo y su lacre (lo que se desata al tocarlo). Se ve
 * en escorzo: el lomo con sus nervios y la cabeza con el canto de las hojas, que engorda con ellas y deja asomar papeles y una
 * carta doblada. En el cofre, el farol de asta del Ideario (aquí de pie) y el tintero de cuerno con su pluma; al pie, el
 * carretel de la corredera con su barquilla.
 *
 * La luz: de día, la de la escotilla, de arriba a la izquierda, con la cuadrícula del enjaretado en el forro y en la escala; de
 * noche arde el farol (su charco enciende el forro, la tapa del cofre, la mitad derecha del libro y la etiqueta) y, del otro lado,
 * la luna baja fría por el enjaretado. Lo fijo (el forro, la escala, la cuaderna, el cofre y lo que hay en él) se pinta una vez
 * por tamaño y modo; la bitácora, que engorda y se abre, en cada dibujo.
 */
internal object MuebleLibretaPirata {
    val ALTO: Dp = 256.dp

    private var clave = ""
    private var imagen: ImageBitmap? = null

    fun DrawScope.libreta(e: EstadoLibreta, medidor: TextMeasurer, oscuro: Boolean) {
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val s = SitioLibretaPirata(w, h, density)
        val a = AireLibretaPirata(oscuro)
        clipRect(0f, 0f, w, h) {
            val k = "${w.toInt()}:${h.toInt()}:$oscuro:$density"
            var img = imagen
            if (img == null || clave != k) {
                val nueva = ImageBitmap(ceil(w).toInt().coerceAtLeast(1), ceil(h).toInt().coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(nueva), Size(nueva.width.toFloat(), nueva.height.toFloat())) {
                    with(RinconLibretaPirata) { rincon(s, a) }
                    granoMueble(Rect(0f, 0f, w, h), oscuro, 0.7f)
                }
                imagen = nueva; clave = k; img = nueva
            }
            drawImage(img, Offset.Zero)
            with(BitacoraLibretaPirata) { bitacora(e, s, a, medidor) }
        }
    }
}
