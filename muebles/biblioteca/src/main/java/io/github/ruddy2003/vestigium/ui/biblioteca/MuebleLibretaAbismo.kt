package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.ruddy2003.vestigium.ui.muebles.granoMueble
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.sqrt

/**
 * Dónde va cada cosa del rincón de la libreta de Abismo, en píxeles, para un lienzo de [w] por [h] y un libro de [hojas]
 * inmersiones. Todo se mide en [U] (un dp del alto de diseño), así el rincón no se deforma si cambia el ancho: el pupitre y el
 * libro van al centro y lo de los lados se corta por el borde.
 */
internal class SitioLibretaAbismo(val w: Float, val h: Float, u: Float, hojas: Int) {
    val U = u * (h / (MuebleLibretaAbismo.ALTO.value * u)).coerceIn(0.5f, 2f)
    val cx = w * 0.5f
    /** El canto de abajo del bao que cruza arriba, y el eje de la tubería de cobre que corre bajo él. */
    val bao = 14f * U
    val tubo = 27f * U
    /** El tablero del pupitre: su fondo (contra la pared), su canto de delante, el pie del canto y el de los cajones. */
    val mesa = 191f * U
    val frente = 200f * U
    val canto = 207f * U
    val cajones = 211f * U
    val mesaIzq = cx - 142f * U
    val mesaDer = cx + 164f * U
    /**
     * El grueso del libro (de 6 a 32 dp, con las hojas) y su escorzo: el libro está de pie en el tablero, apoyado en la pared, y se
     * le ven el lomo a la izquierda y el canto de las hojas arriba ([d] va de la tapa de delante a la de atrás).
     */
    val g = (6f + 26f * sqrt(hojas.coerceIn(0, 240) / 240f)) * U
    val d = Offset(-0.62f * g, -0.34f * g)
    /** Dónde pisa el libro en el tablero y su tapa de delante; [lomo], el cuero que la envuelve por la izquierda. */
    val pie = mesa + 4f * U
    val tapa = Rect(cx - 44f * U, pie - 150f * U, cx + 72f * U, pie)
    val lomo = 12f * U
    /** Lo que ocupa el libro más grueso (lo que la barandilla deja libre de candeleros). */
    val libroIzq = cx - 70f * U
    val libroDer = cx + 80f * U
    /** El farol de latón del Ideario, colgado del bao a la derecha del libro: el gancho y el centro de la llama. */
    val farolX = cx + 126f * U
    val llama = Offset(farolX, 72f * U)
    /** El tintero (el pie, en el tablero), el reloj (el clavo de la pared) y la pizarra (el pie, en el tablero). */
    val tintero = Offset(cx - 100f * U, mesa + 5f * U)
    val reloj = Offset(cx - 104f * U, 84f * U)
    val pizarra = Offset(cx + 118f * U, mesa + 5f * U)

    private fun dist(a: Offset, b: Offset, fy: Float): Float {
        val dx = (a.x - b.x) / U; val dy = (a.y - b.y) / U * fy
        return sqrt(dx * dx + dy * dy)
    }

    /** Cuánto alumbra el farol un punto (de noche, de 0 a 1): de golpe cerca, poco lejos; el sombrerete apaga lo de encima. */
    fun kFarol(p: Offset): Float {
        val abajo = ((p.y - (llama.y - 34f * U)) / (22f * U)).coerceIn(0f, 1f)
        val k = 1.6f * exp(-dist(p, llama, 0.85f) / 74f)
        return (k * (0.45f + 0.55f * abajo)).coerceIn(0f, 1f)
    }

    /**
     * La mancha de la escotilla en la pared (fuera del cuadro, arriba a la izquierda): de día, el sol; de noche, la luna. [corrido]
     * la corre a la izquierda en lo que está más adelante que la pared; [crece], la penumbra.
     */
    fun pano(oscuro: Boolean, corrido: Float = 0f, crece: Float = 0f): Path {
        val q = esquinas(oscuro)
        val y0 = bao - 2f * U; val y1 = h + 4f * U
        val c = crece * U
        return Path().apply {
            moveTo(cx + q[0] * U + corrido - c, y0)
            lineTo(cx + q[1] * U + corrido + c, y0)
            lineTo(cx + q[2] * U + corrido + c, y1)
            lineTo(cx + q[3] * U + corrido - c, y1)
            close()
        }
    }

    /** Dónde empieza y acaba la mancha arriba (izquierda, derecha) y abajo (derecha, izquierda), en U desde el centro. */
    private fun esquinas(oscuro: Boolean) = if (oscuro) PANO_LUNA else PANO_SOL

    /** Cuánto le toca a [p] de la mancha de la escotilla (en el plano corrido [corrido]): 1 dentro, 0 fuera, con un borde corto. */
    fun enPano(p: Offset, oscuro: Boolean, corrido: Float = 0f): Float {
        val q = esquinas(oscuro)
        val y0 = bao - 2f * U; val y1 = h + 4f * U
        val f = ((p.y - y0) / (y1 - y0)).coerceIn(0f, 1f)
        val izq = cx + (q[0] + (q[3] - q[0]) * f) * U + corrido
        val der = cx + (q[1] + (q[2] - q[1]) * f) * U + corrido
        val borde = 4f * U
        return (minOf(p.x - izq, der - p.x) / borde + 0.5f).coerceIn(0f, 1f)
    }

    private companion object {
        val PANO_SOL = floatArrayOf(-190f, -84f, -12f, -122f)
        val PANO_LUNA = floatArrayOf(-178f, -116f, -48f, -118f)
    }
}

/**
 * La luz del rincón: de día, la escotilla de arriba a la izquierda (su mancha pinta la pared y lo que toca, opaca, y deja las
 * sombras a la derecha); de noche ([oscuro]), el farol a la derecha del libro (el charco cálido, con la receta del Ideario: el
 * color propio hundido en el azul verdoso del pañol y encendido según la distancia) y la luna que baja por la escotilla a la
 * izquierda (la misma mancha, más angosta: el material virado al frío y un paso más claro).
 */
internal class LuzLibretaAbismo(val s: SitioLibretaAbismo, val oscuro: Boolean) {
    val a = AireAbismo(oscuro, false)
    /** Lo que aclara la mancha: el sol de día, la luna de noche. */
    val fuerza = if (oscuro) 0.72f else 0.62f

    fun k(p: Offset): Float = if (!oscuro) 1f else s.kFarol(p)

    fun color(c: Color, f: Float, k: Float, lit: Float): Color {
        val base = a.dia(c, f, k)
        return if (lit > 0f) a.sol(c, base, lit * fuerza) else base
    }

    /** El tono de [p], en el plano corrido [corrido] respecto de la pared (para la mancha). */
    fun t(p: Offset, corrido: Float = 0f): TonoLibretaAbismo = TonoLibretaAbismo(this, k(p), s.enPano(p, oscuro, corrido))

    /** El mismo punto sin la mancha (lo que está en la sombra de otra cosa). */
    fun tSin(p: Offset): TonoLibretaAbismo = TonoLibretaAbismo(this, k(p), 0f)
}

/** El color de un sitio: [k], lo que le llega del farol (de noche); [lit], lo que le toca de la mancha de la escotilla. */
internal class TonoLibretaAbismo(val l: LuzLibretaAbismo, val k: Float, val lit: Float) {
    fun c(col: Color, f: Float = 0f): Color = l.color(col, f, k, lit)
    /** Sin la mancha, aunque esté dentro (lo que queda a la sombra). */
    fun cs(col: Color, f: Float = 0f): Color = l.color(col, f, k, 0f)
    fun s(a: Float): Color = l.a.sombra(a)
    /** El brillo de lo que mira a la luz: de día, crema (más en la mancha); de noche, el filo del farol. */
    fun b(a: Float): Color = if (l.oscuro) l.a.brillo(a, k) else l.a.brillo(a * (0.75f + 0.5f * lit), k)
    /** El roce frío de la luna en lo que mira a la escotilla (solo de noche y dentro de su mancha). */
    fun frio(a: Float): Color = if (l.oscuro) PaletaAbismo.LUNA_RAS.copy(alpha = (a * (0.25f + 0.75f * lit)).coerceIn(0f, 1f)) else Color.Transparent
    /** El filo cálido del farol (solo de noche). */
    fun calido(a: Float): Color = if (l.oscuro) PaletaAbismo.LLAMA.copy(alpha = (a * k).coerceIn(0f, 1f)) else Color.Transparent
}

/**
 * La libreta de momentos de Abismo: el libro de inmersiones del patrón, recostado en el atril de su pupitre, al pie de la escotilla
 * del mismo pañol de buceo del barco esponjero que el Ideario y la biblioteca (el forro de tablas pintadas de blanco roto, la teca,
 * el latón, el bao con su curva y la tubería de cobre de la bomba). El libro, en media pasta: las tapas forradas de tela azul
 * petróleo, el lomo y las puntas de cuero con sus cantoneras de latón, la etiqueta de papel con el nombre y la cuenta, el cerco de
 * la sal y la correa con su hebilla; su grueso (el canto de las hojas arriba y a la derecha, con las hojas de inmersión sueltas
 * que asoman) crece con las inmersiones. En el pupitre, el tintero de barco con su pluma y la pizarra de buceo del Ideario con su
 * lápiz atado; en la pared, el reloj de bolsillo colgado de su clavo; del bao cuelga el farol de latón del Ideario.
 *
 * La luz: de día, la de la escotilla, fuera del cuadro arriba a la izquierda (la del Ideario y la biblioteca), con el farol
 * apagado. De noche arde el farol: su charco enciende media tapa, la etiqueta, la pizarra y los cajones de ese lado; del otro, la
 * luna baja por la escotilla y pinta de frío la pared, el reloj, el tintero y el costado izquierdo del pupitre; lo demás se hunde
 * en el azul verdoso del pañol. Lo fijo (la pared, el bao, la tubería, el farol, el pupitre y lo de encima) se pinta una vez por
 * tamaño y modo; el libro, que engorda y se abre, en cada dibujo.
 */
internal object MuebleLibretaAbismo {
    val ALTO: Dp = 258.dp

    private var clave = ""
    private var imagen: ImageBitmap? = null

    fun DrawScope.libreta(e: EstadoLibreta, medidor: TextMeasurer, oscuro: Boolean) {
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val s = SitioLibretaAbismo(w, h, density, e.hojas)
        val l = LuzLibretaAbismo(s, oscuro)
        clipRect(0f, 0f, w, h) {
            val k = "${w.toInt()}:${h.toInt()}:$oscuro:$density"
            var img = imagen
            if (img == null || clave != k) {
                val nueva = ImageBitmap(ceil(w).toInt().coerceAtLeast(1), ceil(h).toInt().coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(nueva), Size(nueva.width.toFloat(), nueva.height.toFloat())) {
                    with(RinconLibretaAbismo) { rincon(s, l) }
                    granoMueble(Rect(0f, 0f, w, h), oscuro, 0.7f)
                }
                imagen = nueva; clave = k; img = nueva
            }
            drawImage(img)
            with(LibroLibretaAbismo) { libro(e, s, l, medidor) }
        }
    }
}
