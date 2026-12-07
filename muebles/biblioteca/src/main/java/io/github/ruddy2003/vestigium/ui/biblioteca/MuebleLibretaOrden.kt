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
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.ruddy2003.vestigium.ui.muebles.granoMueble
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.sqrt

/**
 * Dónde va cada cosa del rincón de la libreta de Orden, en píxeles, para un lienzo de [w] por [h] y un códice de [hojas] láminas.
 * Todo se mide en [U] (un dp del alto de diseño), así el rincón no se deforma si cambia el ancho: el atril va al centro, en su
 * arco, y lo de los lados se corta por el borde.
 */
internal class SitioLibretaOrden(val w: Float, val h: Float, u: Float, hojas: Int) {
    val U = u * (h / (MuebleLibretaOrden.ALTO.value * u)).coerceIn(0.5f, 2f)
    /** El eje del atril (un poco a la derecha: a la izquierda van la vela y la ampolleta). */
    val cx = w * 0.5f + 8f * U
    /** Donde el muro se encuentra con el suelo, y las costuras de las placas. */
    val suelo = 228f * U
    val costuras = floatArrayOf(66f * U, 166f * U)
    /** El arco de la arquería que enmarca el atril (la rosca, de [banda] de ancho) y el alto de su parte curva. */
    val arco = Rect(cx - 118f * U, 6f * U, cx + 118f * U, suelo)
    val flecha = 112f * U
    val banda = 9f * U

    /**
     * El códice, recostado en el atril y visto un poco desde la derecha y desde arriba: el bloque de las láminas ([g], de 7 a 26
     * dp, lo que engorda con las hojas) entre las dos tapas de chapa ([tabla] cada una); [dir] es hacia dónde se va el grueso
     * (atrás: a la derecha y arriba), así se ven la cabeza y el canto de delante; [v], el grueso entero.
     */
    val g = (7f + 19f * sqrt(hojas.coerceIn(0, 300) / 300f)) * U
    val tabla = 2.6f * U
    val hondo = g + 2f * tabla
    val dir = Offset(0.78f, -0.5f)
    val v = Offset(dir.x * hondo, dir.y * hondo)
    /** Lo que las tapas vuelan sobre el bloque (la ceja), en la cabeza y en el canto. */
    val ceja = 2.6f * U
    /**
     * La tapa de delante, apoyada en el listón: el rectángulo que la encierra (más alta que ancha; corrida a la izquierda la
     * mitad del grueso, para que el libro entero quede al centro) y lo que se angosta arriba, recostada ([sesgo] de cada lado).
     */
    val liston = 192f * U
    private val cxL = cx - 0.5f * v.x - 2f * U
    val tapa = Rect(cxL - 59f * U, liston - 146f * U, cxL + 59f * U, liston + 1f * U)
    val sesgo = 4f * U
    /** El tablero empinado del atril, detrás del códice (más bajo que él), y su listón de latón, delante del pie del códice. */
    val tablero = Rect(cx - 90f * U, liston - 112f * U, cx + 86f * U, liston + 2f * U)
    val barra = Rect(cx - 92f * U, liston - 1f * U, cx + 88f * U, liston + 7f * U)
    /** El frente del pupitre, del que cuelga el paño; el paño, el capitel, el fuste y la basa. */
    val frente = Rect(cx - 80f * U, liston + 7f * U, cx + 76f * U, liston + 15f * U)
    val pano = Rect(cx - 74f * U, liston + 9f * U, cx + 70f * U, liston + 28f * U)
    val capitel = Rect(cx - 22f * U, pano.bottom + 3f * U, cx + 22f * U, pano.bottom + 11f * U)
    val fuste = Rect(cx - 14f * U, capitel.bottom, cx + 14f * U, 247f * U)
    val basa = Rect(cx - 36f * U, fuste.bottom, cx + 36f * U, 256f * U)

    /** La vela del aplique del muro, a la izquierda del atril: la arandela y la llama. */
    val velaX = cx - 124f * U
    val arandela = 152f * U
    val llama = Offset(velaX, 116f * U)
    /** La ampolleta de la guardia en su ménsula (el pie de su caja), en el muro de la izquierda. */
    val ampolleta = Offset(cx - 163f * U, 195f * U)
    /**
     * La lámpara de guardia enjaulada, en lo alto, junto al arco de la derecha (el centro de la bombilla), y el tubo que cruza.
     * En lo angosto se arrima hacia dentro, para que la jaula y su luz queden enteras.
     */
    val lampara = Offset(minOf(cx + 140f * U, w - 26f * U), 62f * U)
    val tubo = 18f * U
    /** El escabel (a la izquierda) y los códices viejos (a la derecha), al pie. */
    val escabel = Rect(cx - 180f * U, 216f * U, cx - 112f * U, 260f * U)
    val viejos = Offset(cx + 146f * U, 259f * U)

    /**
     * Un punto del códice: [fx] y [fy] (de 0 a 1) en el plano de la tapa de delante, de la izquierda (el lomo) a la derecha y de
     * arriba abajo, angostándose hacia arriba; [d], cuánto hacia atrás (de 0, la cara de la tapa, a [hondo]).
     */
    fun punto(fx: Float, fy: Float, d: Float = 0f): Offset {
        val ins = sesgo * (1f - fy)
        return Offset(tapa.left + ins + (tapa.width - 2f * ins) * fx + dir.x * d, tapa.top + tapa.height * fy + dir.y * d)
    }

    private fun dist(a: Offset, b: Offset, fy: Float): Float {
        val dx = (a.x - b.x) / U; val dy = (a.y - b.y) / U * fy
        return sqrt(dx * dx + dy * dy)
    }

    /** Cuánto alumbra la vela un punto (de noche): de golpe cerca, poco lejos; abajo llega más estirada. */
    fun kVela(p: Offset): Float = (1.55f * exp(-dist(p, llama, if (p.y > llama.y) 0.8f else 1f) / 78f)).coerceIn(0f, 1f)

    /** Cuánto le llega a [p] la luz azul de la lámpara de guardia (de noche, de 0 a 1): la derecha y lo alto. */
    fun kFrio(p: Offset): Float = (1.15f * exp(-dist(p, lampara, 0.75f) / 118f)).coerceIn(0f, 0.9f)

    /** La mancha de la luminaria de día, de arriba a la izquierda (fuera del cuadro). */
    fun sol(p: Offset): Float {
        val dx = (p.x - (cx - 250f * U)) / U; val dy = (p.y + 70f * U) / U
        return (1.05f * exp(-sqrt(dx * dx + dy * dy * 0.8f) / 300f)).coerceIn(0f, 1f)
    }

    /**
     * El color de [c] en [p] con la luz del momento: de día, [f] lo aclara (positivo) o lo hunde (negativo) y la luminaria lo
     * pinta según [dia]; de noche, la vela y la guardia según lo cerca.
     */
    fun en(a: AireOrden, c: Color, p: Offset, f: Float = 0f, dia: Float = 0.45f): Color =
        if (!a.oscuro) a.luminaria(a.dia(c, f), sol(p) * dia)
        else a.dia(c, f, kVela(p), kFrio(p))

    /** La vela y la guardia en [p], solo de noche (de día, 0: para los destellos y los remaches). */
    fun k(a: AireOrden, p: Offset): Float = if (a.oscuro) kVela(p) else 0f
    fun fr(a: AireOrden, p: Offset): Float = if (a.oscuro) kFrio(p) else 0f

    /** Un degradado a lo ancho de [r] con el color de [c] en cinco puntos, con la luz de cada uno. */
    fun pincel(a: AireOrden, c: Color, r: Rect, f: Float = 0f, dia: Float = 0.45f): Brush {
        val y = r.center.y
        return Brush.horizontalGradient(
            0f to en(a, c, Offset(r.left, y), f, dia), 0.25f to en(a, c, Offset(r.left + r.width * 0.25f, y), f, dia),
            0.5f to en(a, c, Offset(r.center.x, y), f, dia), 0.75f to en(a, c, Offset(r.left + r.width * 0.75f, y), f, dia),
            1f to en(a, c, Offset(r.right, y), f, dia), startX = r.left, endX = maxOf(r.left + 1f, r.right))
    }
}

/**
 * La libreta de momentos de Orden: el «Códice técnico» recostado en el atril de los partes, en otro arco de la misma sala
 * capitular del Ideario y de la librería encadenada (el muro de placas de acero con su arquería ciega). El códice grueso, visto
 * un poco desde la derecha y desde arriba: el bloque de las láminas a la vista en la cabeza y en el canto de delante, rehundido
 * bajo las tapas (es lo que engorda con las hojas), con una lámina azul de plano doblada que sale de entre las hojas; la tapa de
 * chapa pavonada en escorzo, con la media piel carmesí del lomo, el campo rehundido con su filete gofrado, la orla de remaches,
 * las cantoneras de latón del canto y la cartela con el nombre y la cuenta; el lomo redondo que asoma con sus nervios y su
 * cofia; los dos broches que abrazan el canto; las cintas de registro, que cuelgan del pie; va encadenado al atril. El atril:
 * el tablero empinado con su listón de latón,
 * el paño carmesí con su galón y su fleco, el fuste de viga remachada con capitel y basa de latón. A la izquierda, el aplique de
 * vela del muro, la ampolleta de la guardia en su ménsula y el escabel; a la derecha, la lámpara de guardia enjaulada con su tubo,
 * que cruza el muro, y dos códices llenos de otros años en el suelo.
 *
 * La luz: de día, la luminaria enrejada de fuera del cuadro, arriba a la izquierda (la mancha con su reja en el muro), y la vela
 * baja, que no alumbra. De noche arde la vela del aplique: su charco enciende el lomo, media tapa, la cartela, la ampolleta, el paño y el
 * escabel; del otro lado, la lámpara de guardia, azul y baja, deja su plano frío en la derecha (el canto de las láminas); lo demás, en el azul hondo del
 * acero. Lo fijo (el muro, el atril, la vela y lo de los lados) se pinta una vez por tamaño y modo; el códice, que engorda y se
 * abre, en cada dibujo.
 */
internal object MuebleLibretaOrden {
    val ALTO: Dp = 264.dp

    private var clave = ""
    private var imagen: ImageBitmap? = null

    fun DrawScope.libreta(e: EstadoLibreta, medidor: TextMeasurer, oscuro: Boolean) {
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val s = SitioLibretaOrden(w, h, density, e.hojas)
        val a = AireOrden(oscuro, false)
        clipRect(0f, 0f, w, h) {
            val k = "${w.toInt()}:${h.toInt()}:$oscuro:$density"
            var img = imagen
            if (img == null || clave != k) {
                val nueva = ImageBitmap(ceil(w).toInt().coerceAtLeast(1), ceil(h).toInt().coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(nueva), Size(nueva.width.toFloat(), nueva.height.toFloat())) {
                    with(RinconLibretaOrden) { rincon(s, a) }
                    granoMueble(Rect(0f, 0f, w, h), oscuro, 0.7f)
                }
                imagen = nueva; clave = k; img = nueva
            }
            drawImage(img, Offset.Zero)
            with(CodiceLibretaOrden) { codice(e, s, a, medidor) }
        }
    }
}
