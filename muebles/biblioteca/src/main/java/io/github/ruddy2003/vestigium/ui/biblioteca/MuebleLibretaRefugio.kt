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
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaRefugio as P
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.granoMueble
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Dónde va cada cosa del rincón de la libreta de Refugio, en píxeles, para un lienzo de [w] por [h] y una carpeta de [hojas]
 * informes. Todo se mide en [U] (un dp del alto de diseño), así el rincón no se deforma si cambia el ancho: la consola y la
 * carpeta van al centro y lo de los lados se corta por el borde.
 */
internal class SitioLibretaRefugio(val w: Float, val h: Float, u: Float, hojas: Int) {
    val U = u * (h / (MuebleLibretaRefugio.ALTO.value * u)).coerceIn(0.5f, 2f)
    val cx = w * 0.5f
    /** La canaleta de cables, arriba de lado a lado. */
    val canaleta = 5f * U
    /** La consola de la depuradora: el remate de cromo, el tablero de mando inclinado, su pie con el canal, la cubierta de formica, el canto y el frente. */
    val remate = 122f * U
    val tableroArriba = 130f * U
    val pie = 193f * U
    val mesa = 202f * U
    val canto = 220f * U
    val frente = 227f * U
    /** La carpeta de pinza: el tablero de fibra, de pie en la cubierta, apoyado en el canal. */
    val bw = minOf(146f * U, w * 0.46f)
    val bx = cx - 10f * U
    val tabla = Rect(bx - bw / 2, 28f * U, bx + bw / 2, 214f * U)
    /** El grueso del montón de informes (de 1.6 a 16.6 dp, con los informes) y hacia dónde se corre la hoja de arriba. */
    val g = if (hojas <= 0) 0.6f * U else (1.6f + 15f * sqrt(min(hojas, 240) / 240f)) * U
    val v = Offset(-0.42f * g, -0.62f * g)
    /** El papel: dónde queda la hoja de abajo (la de arriba, corrida [v]). */
    val papel = Rect(tabla.left + 8f * U, tabla.top + 21f * U, tabla.right - 8f * U, tabla.bottom - 7f * U)
    val arriba = Rect(papel.left + v.x, papel.top + v.y, papel.right + v.x, papel.bottom + v.y)
    /** La lámpara de bala, a la derecha: el pie, la rótula y la boca de la pantalla (que mira abajo a la izquierda). */
    val lamparaPie = Offset(tabla.right + 50f * U, mesa + 11f * U)
    val rotula = Offset(tabla.right + 44f * U, 44f * U)
    val boca = Offset(tabla.right + 12f * U, 80f * U)
    val bombilla = Offset(boca.x - 3f * U, boca.y + 3f * U)
    /** La pantalla de fósforo de la depuradora, en el tablero de mando, a la izquierda. */
    val pantalla = Rect(tabla.left - 82f * U, 139f * U, tabla.left - 18f * U, 183f * U)
    /** El altavoz del refugio, en el muro arriba a la izquierda. */
    val altavoz = Rect(tabla.left - 112f * U, 34f * U, tabla.left - 58f * U, 72f * U)
    /** La tubería que baja por la derecha hasta la consola. */
    val tuboX = tabla.right + 112f * U

    private fun dist(a: Offset, b: Offset, fy: Float): Float {
        val dx = (a.x - b.x) / U; val dy = (a.y - b.y) / U * fy
        return sqrt(dx * dx + dy * dy)
    }

    /** Cuánto alumbra la bombilla un punto (de noche): de golpe cerca y hacia donde mira la pantalla (abajo a la izquierda). */
    fun kLampara(p: Offset): Float {
        val dx = p.x - bombilla.x; val dy = p.y - bombilla.y
        val d = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
        // La pantalla mira hacia (-0.62, 0.78): lo de ese lado recibe todo; lo de detrás de la pantalla, poco.
        val cono = ((-0.62f * dx + 0.78f * dy) / d).coerceIn(-1f, 1f)
        val f = (0.22f + 0.78f * ((cono + 0.35f) / 1.35f).coerceIn(0f, 1f))
        return (1.85f * exp(-dist(p, bombilla, 0.95f) / 80f) * f).coerceIn(0f, 1f)
    }

    /** Cuánto alumbra la pantalla de fósforo un punto (de noche): un charco ancho y flojo, frío. */
    fun kPantalla(p: Offset): Float = (1.05f * exp(-dist(p, pantalla.center, 0.9f) / 72f)).coerceIn(0f, 0.85f)

    /**
     * De noche, lo que rebosa por el canto de la cubierta y baja por el frente: el charco de la lámpara a la derecha (bajo su pie)
     * y el del fósforo a la izquierda (bajo la pantalla); fuerte en el canto y apagándose hacia el zócalo.
     */
    private fun rebose(p: Offset, x0: Float, ancho: Float, fuerza: Float): Float {
        if (p.y < canto) return 0f
        val dx = (p.x - x0) / (ancho * U)
        return fuerza * exp(-dx * dx) * exp(-(p.y - canto) / (34f * U))
    }
    fun reboseLampara(p: Offset): Float = rebose(p, tabla.right + 30f * U, 64f, 1.4f)
    fun rebosePantalla(p: Offset): Float = rebose(p, pantalla.center.x, 66f, 0.8f)

    /**
     * La luz de un punto: de día, la de las luminarias del techo (fuera del cuadro, arriba a la izquierda); de noche, la lámpara
     * de bala (ámbar, a la derecha) y la pantalla de fósforo (verde, a la izquierda), con lo demás en el verde negro azulado del
     * refugio. [pared]: en el muro, el rebote ancho del fósforo en el cuarto.
     */
    fun luz(a: AireRefugio, p: Offset, pared: Boolean = false): LuzRefugio {
        val xr = (p.x - (cx - 190f * U)) / (380f * U)
        val yr = p.y / (380f * U)
        val amb = (1.04f - 0.5f * xr - 0.24f * yr).coerceIn(0.25f, 1f)
        if (!a.oscuro) return a.en(0f, P.FOSFORO_CLARO, amb)
        val kl = kLampara(p) * (if (pared) 0.75f else 1f) + reboseLampara(p)
        val kp = kPantalla(p) * (if (pared) 0.7f else 1f) + rebosePantalla(p)
        val k = (kl + kp).coerceIn(0f, 1f)
        val tinte = if (k < 0.001f) P.FOSFORO_CLARO else mezcla(P.FOSFORO_CLARO, P.AMBAR, kl / (kl + kp + 0.0001f))
        val lav = if (pared) (0.55f * exp(-dist(p, pantalla.center, 0.9f) / 150f)).coerceAtMost(0.5f) else 0f
        return a.en(k, tinte, amb, lav)
    }

    /** De qué lado le llega la luz a [p]: -1 si de la izquierda (las luminarias de día; de noche, la pantalla), 1 si de la derecha (la lámpara). */
    fun hacia(a: AireRefugio, p: Offset): Float = if (!a.oscuro) -1f else if (kLampara(p) + reboseLampara(p) >= kPantalla(p) + rebosePantalla(p)) (if (p.x < bombilla.x) 1f else -1f) else (if (p.x > pantalla.center.x) -1f else 1f)

    /**
     * Un rectángulo del [color] con la luz de cada sitio: franjas a lo alto de [paso] px, cada una con su degradado a lo ancho
     * (para lo que se pinta una sola vez, en la imagen guardada).
     */
    fun DrawScope.campo(a: AireRefugio, r: Rect, color: Color, pared: Boolean = false, paso: Float = 4f, muestras: Int = 13) {
        if (r.width < 1f || r.height < 1f) return
        val franjas = ceil(r.height / maxOf(1f, paso)).toInt().coerceIn(1, 300)
        val alto = r.height / franjas
        for (i in 0 until franjas) {
            val y = r.top + alto * (i + 0.5f)
            val cols = List(muestras) { j -> luz(a, Offset(r.left + r.width * j / (muestras - 1f), y), pared).c(color) }
            drawRect(Brush.horizontalGradient(cols, r.left, r.right), Offset(r.left, r.top + alto * i), Size(r.width, minOf(alto + 1f, r.bottom - r.top - alto * i)))
        }
    }
}

/**
 * La libreta de momentos de Refugio: la «Carpeta del supervisor», la carpeta de pinza del supervisor de turno, de pie en la
 * consola de la depuradora, en el mismo cuarto de registros del refugio que el Ideario y la librería (el muro de bloques
 * pintado de crema, el zócalo verde azulado, la canaleta de cables arriba, la tubería que baja con su llave). El tablero de
 * fibra pardo con la pinza de palanca de cromo y el montón de informes: arriba, el formulario de turno con la cabecera impresa
 * (el nombre) y la cuenta escrita a máquina; debajo, las copias de calco de colores que asoman por abajo y a la derecha, más
 * cuantos más informes. La consola es un pupitre de mando de los años cincuenta, de esmalte verde agua con cromo: el tablero
 * inclinado con la pantalla de fósforo y los manómetros, la cubierta de formica y el frente con sus rejillas, el cajón de los
 * partes (tirador y portaetiquetas en blanco) y la portezuela del filtro, con sus golpes y el zócalo rozado. En la cubierta,
 * la gradilla con los tubos de muestra del agua, la lámpara de bala de esmalte coral, el termo del Ideario con su taza y el
 * lápiz; en el muro, el altavoz del refugio.
 *
 * La luz: de día, las luminarias del techo, fuera del cuadro arriba a la izquierda (la lámpara apagada). De noche (el turno de
 * noche, con las luces bajas) arde la lámpara de bala a la derecha de la carpeta, con su charco ámbar, y del otro lado la
 * pantalla de fósforo alumbra en verde frío; los dos charcos rebosan por el canto de la cubierta y bajan por el frente, cada
 * uno de su lado; lo demás se hunde en el verde negro azulado del refugio. Lo fijo (el muro, la
 * consola y lo que hay en ella) se pinta una vez por tamaño y modo; la carpeta, que engorda y se abre, en cada dibujo.
 */
internal object MuebleLibretaRefugio {
    val ALTO: Dp = 266.dp

    private var clave = ""
    private var imagen: ImageBitmap? = null

    fun DrawScope.libreta(e: EstadoLibreta, medidor: TextMeasurer, oscuro: Boolean) {
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val s = SitioLibretaRefugio(w, h, density, e.hojas)
        val a = AireRefugio(oscuro, false)
        clipRect(0f, 0f, w, h) {
            val k = "${w.toInt()}:${h.toInt()}:$oscuro:$density"
            var img = imagen
            if (img == null || clave != k) {
                val nueva = ImageBitmap(ceil(w).toInt().coerceAtLeast(1), ceil(h).toInt().coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(nueva), Size(nueva.width.toFloat(), nueva.height.toFloat())) {
                    with(RinconLibretaRefugio) { rincon(s, a) }
                    with(CarpetaLibretaRefugio) { tablero(s, a) }
                    with(RinconLibretaRefugio) { cubierta(s, a) }
                    granoMueble(Rect(0f, 0f, w, h), oscuro, 0.75f)
                }
                imagen = nueva; clave = k; img = nueva
            }
            drawImage(img)
            with(CarpetaLibretaRefugio) { carpeta(e, s, a, medidor) }
            with(RinconLibretaRefugio) { delante(s, a) }
        }
    }
}
