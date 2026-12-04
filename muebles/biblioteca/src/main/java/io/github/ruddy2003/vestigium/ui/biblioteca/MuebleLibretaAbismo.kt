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
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.granoMueble
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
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
     * El grueso del libro (de 6 a 32 dp, con las hojas) y su escorzo: el libro está de pie en el atril de latón del tablero,
     * recostado en él, y se le ven el lomo a la izquierda y el canto de las hojas arriba ([d] va de la tapa de delante a la de atrás).
     */
    val g = (6f + 26f * sqrt(hojas.coerceIn(0, 240) / 240f)) * U
    val d = Offset(-0.62f * g, -0.34f * g)
    /** Dónde pisa el atril en el tablero ([pie]) y dónde el libro en el atril ([apoyo], el suelo de su repisa). */
    val pie = mesa + 4f * U
    val apoyo = pie - 9f * U
    /** La tapa de delante (sin recostar) y [lomo], el cuero que la envuelve por la izquierda. */
    val tapa = Rect(cx - 44f * U, apoyo - 141f * U, cx + 72f * U, apoyo)
    val lomo = 12f * U
    /**
     * Lo recostado del libro y del atril: la cabeza va hacia atrás (arriba a la izquierda, como el canto de las hojas), [recuesto]
     * por cada píxel de alto.
     */
    val recuesto = 0.035f
    /** Lo que ocupan el atril y el libro más grueso (lo que la barandilla deja libre de candeleros). */
    val libroIzq = cx - 84f * U
    val libroDer = cx + 96f * U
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
     * La mancha del ojo de buey del costado (fuera del cuadro, arriba a la izquierda) en la pared: el redondo del ojo de buey tendido
     * en óvalo por la luz, que baja de lado hacia la derecha; de día el sol, de noche la luna. Lo que está más adelante que la pared
     * la recibe corrida hacia la luz ([corrido], negativo: a la izquierda y arriba), y por eso el borde se quiebra al pasar de la
     * pared al tablero y del tablero al frente del pupitre. [crece], la penumbra, en U.
     */
    fun pano(oscuro: Boolean, corrido: Float = 0f, crece: Float = 0f): Path {
        val o = ovalo(oscuro)
        val c = Offset(cx + o[0] * U + corrido, o[1] * U + corrido * SUBE)
        val a = (o[2] + crece) * U; val b = (o[3] + crece) * U
        val r = Math.toRadians(o[4].toDouble()); val co = cos(r).toFloat(); val si = sin(r).toFloat()
        val k = 0.5523f
        fun x(px: Float, py: Float) = c.x + px * co - py * si
        fun y(px: Float, py: Float) = c.y + px * si + py * co
        return Path().apply {
            moveTo(x(a, 0f), y(a, 0f))
            cubicTo(x(a, k * b), y(a, k * b), x(k * a, b), y(k * a, b), x(0f, b), y(0f, b))
            cubicTo(x(-k * a, b), y(-k * a, b), x(-a, k * b), y(-a, k * b), x(-a, 0f), y(-a, 0f))
            cubicTo(x(-a, -k * b), y(-a, -k * b), x(-k * a, -b), y(-k * a, -b), x(0f, -b), y(0f, -b))
            cubicTo(x(k * a, -b), y(k * a, -b), x(a, -k * b), y(a, -k * b), x(a, 0f), y(a, 0f))
            close()
        }
    }

    /** El óvalo de la mancha: el centro (en U desde el centro del lienzo y desde arriba), los dos semiejes y el giro, en grados. */
    private fun ovalo(oscuro: Boolean) = if (oscuro) PANO_LUNA else PANO_SOL

    /** Cuánto le toca a [p] de la mancha del ojo de buey (en el plano corrido [corrido]): 1 dentro, 0 fuera, con un borde corto. */
    fun enPano(p: Offset, oscuro: Boolean, corrido: Float = 0f): Float {
        val o = ovalo(oscuro)
        val qx = p.x - (cx + o[0] * U + corrido); val qy = p.y - (o[1] * U + corrido * SUBE)
        val r = Math.toRadians(o[4].toDouble()); val co = cos(r).toFloat(); val si = sin(r).toFloat()
        val lx = (qx * co + qy * si) / (o[2] * U); val ly = (-qx * si + qy * co) / (o[3] * U)
        val n = sqrt(lx * lx + ly * ly)
        return ((1f - n) * o[2] / 4f + 0.5f).coerceIn(0f, 1f)
    }

    private companion object {
        /** Lo que sube la mancha por cada píxel que se corre a la izquierda (la luz baja más de lo que avanza). */
        const val SUBE = 1.2f
        val PANO_SOL = floatArrayOf(-128f, 136f, 66f, 112f, -20f)
        val PANO_LUNA = floatArrayOf(-120f, 150f, 62f, 118f, -26f)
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
    val fuerza = if (oscuro) 0.9f else 0.55f
    /** Si pasa de 0, lo que le toca de la mancha a todo lo que se pinte (para pintar un plano entero dentro o fuera de ella). */
    var forzar = -1f

    fun k(p: Offset): Float = if (!oscuro) 1f else s.kFarol(p)

    fun color(c: Color, f: Float, k: Float, lit: Float): Color {
        val base = a.dia(c, f, k)
        if (lit <= 0f) return base
        return if (oscuro) mezcla(base, lunar(c, f), (lit * fuerza).coerceAtMost(1f)) else a.sol(c, base, lit * fuerza)
    }

    /**
     * De noche, [c] bajo la luna: su propio color (no el verde azulado de la noche, que lo iguala todo), más apagado y virado al
     * frío, un paso más claro que lo hundido. Las tablas blancas salen azul gris pálido; la teca, un pardo frío; el latón, gris dorado.
     */
    private fun lunar(c: Color, f: Float): Color {
        val v = if (f < 0f) mezcla(c, Color.Black, -f * 0.5f) else mezcla(c, Color.White, f * 0.3f)
        val gris = 0.3f * v.red + 0.59f * v.green + 0.11f * v.blue
        return Color((v.red * 0.65f + gris * 0.35f) * 0.44f, (v.green * 0.65f + gris * 0.35f) * 0.55f, ((v.blue * 0.65f + gris * 0.35f) * 0.66f + 0.03f).coerceAtMost(1f), c.alpha)
    }

    /** El tono de [p], en el plano corrido [corrido] respecto de la pared (para la mancha). */
    fun t(p: Offset, corrido: Float = 0f): TonoLibretaAbismo = TonoLibretaAbismo(this, k(p), if (forzar >= 0f) forzar else s.enPano(p, oscuro, corrido))

    /** El mismo punto sin la mancha (lo que está en la sombra de otra cosa). */
    fun tSin(p: Offset): TonoLibretaAbismo = TonoLibretaAbismo(this, k(p), 0f)
}

/** El color de un sitio: [k], lo que le llega del farol (de noche); [lit], lo que le toca de la mancha de la escotilla. */
internal class TonoLibretaAbismo(val l: LuzLibretaAbismo, val k: Float, val lit: Float) {
    fun c(col: Color, f: Float = 0f): Color = l.color(col, f, k, lit)
    /** Sin la mancha, aunque esté dentro (lo que queda a la sombra). */
    fun cs(col: Color, f: Float = 0f): Color = l.color(col, f, k, 0f)
    /** El mismo sitio, de lleno en la mancha (para la pasada que se recorta a ella). */
    fun lleno(): TonoLibretaAbismo = TonoLibretaAbismo(l, k, 1f)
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
