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
 * Los colores de la libreta de Renacimiento: los de la bottega del pintor del Ideario (la cal tibia, el almagre del zócalo, el
 * barro del suelo, el nogal, el latón del candelero, el pórfido y los pigmentos) y los del cuaderno (la vitela tostada, el papel,
 * la carta tinta, la piel de la correa y el hueso del botón).
 */
internal object PaletaLibretaRenacimiento {
    /** La cal de la pared, su sombra y el almagre del zócalo; el barro de las baldosas. */
    val CAL = Color(0xFFE6DAC2)
    val CAL_OSC = Color(0xFFBFAF92)
    val ALMAGRE = Color(0xFFB17154)
    val BARRO = Color(0xFFB4694A)
    /** El nogal de la mesa y del tablero de dibujo: su cara, su luz, lo hondo y la veta. */
    val NOGAL = Color(0xFF5E3E22)
    val NOGAL_LUZ = Color(0xFF8A6240)
    val NOGAL_OSC = Color(0xFF3A2614)
    val VETA = Color(0xFF22140A)
    /** La vitela tostada de las tapas del cuaderno, lo sobado de sus bordes y la piel blanca de los nervios. */
    val VITELA = Color(0xFFDCC69C)
    val VITELA_OSC = Color(0xFFAE9264)
    val ALUMBRE = Color(0xFFEEE6D2)
    /** El papel de las hojas, el del cartellino y la carta tinta: azul, ocre y rosa. */
    val PAPEL = Color(0xFFEFE2C2)
    val CARTELLINO = Color(0xFFF5ECD3)
    val AZZURRA = Color(0xFF8C9FB2)
    val OCRA = Color(0xFFD0AE72)
    val ROSA = Color(0xFFD8A08A)
    /** La correa de piel curtida y el botón de hueso. */
    val CUERO = Color(0xFF7A4526)
    val HUESO = Color(0xFFEDE3C8)
    /** La tinta sepia, la sanguina, la tiza blanca (la biacca) y el carboncillo. */
    val SEPIA = Color(0xFF3E2817)
    val SANGUINA = Color(0xFFA8472A)
    val BIACCA = Color(0xFFF7F2E4)
    val CARBON = Color(0xFF2B2622)
    /** Los pigmentos: el azul de ultramar a medio moler y el bermellón de la cinta. */
    val ULTRAMAR = Color(0xFF34508A)
    val BERMELLON = Color(0xFFC2452D)
    /** El pórfido de la losa de moler y de la moleta, y sus motas. */
    val PORFIDO = Color(0xFF6B2F3A)
    val MOTA = Color(0xFFC7A39A)
    /** El latón del candelero, su brillo y lo hondo; la cera; la mayólica del tintero. */
    val LATON = Color(0xFFC9A450)
    val LATON_LUZ = Color(0xFFF2DC98)
    val LATON_OSC = Color(0xFF7A5A22)
    val CERA = Color(0xFFEFE3C2)
    val MAYOLICA = Color(0xFFEDE8DA)
    val OCRE = Color(0xFFC9973F)
    /** El fresno claro del tiento y la gamuza de su bola. */
    val FRESNO = Color(0xFFA27E52)
    val GAMUZA = Color(0xFFC9AC80)
    /**
     * La luz: el sol de día (de arriba a la izquierda, fuera del cuadro), la noche de la bottega (el pardo azulado hondo del
     * Ideario), la llama, lo que deja en lo que alumbra, su fuego, y la luna (fría, de una ventana fuera del cuadro).
     */
    val SOL = LUZ_MUEBLE
    val NOCHE = Color(0xFF14121B)
    val LLAMA = Color(0xFFFFC56E)
    val AMBAR = Color(0xFFE9A55C)
    val FUEGO = Color(0xFFFFE6AE)
    val LUNA = Color(0xFFB6C3DE)
    /** El azul de las sombras de noche: lo que la vela no alcanza, teñido por la luna. */
    val FRIA = Color(0xFF1A2032)
    /** El azul hondo en que la luna tiñe lo que la vela no alcanza (la luna no aclara: enfría y ahonda). */
    val AZUL_NOCHE = Color(0xFF1E2E58)
    val SOMBRA = SOMBRA_MUEBLE

    val LETRA: FontFamily = LetraExtra.cormorant
}

/**
 * La luz del momento en la libreta de Renacimiento: de día (de arriba a la izquierda, fuera del cuadro, como en el Ideario) o
 * de noche (la vela del candelero a la derecha y la luna de una ventana fuera del cuadro a la izquierda; lo demás, en el pardo
 * azulado hondo de la bottega).
 */
internal class AireLibretaRenacimiento(val oscuro: Boolean) {
    private val P = PaletaLibretaRenacimiento

    /**
     * El color [c] con la luz del momento. [f] es el plano: positivo, el que mira a la luz (de día, arriba a la izquierda; de
     * noche, a la fuente que más le llega); negativo, el que le da la espalda. [sol] es cuánta luz de día le llega; [vela] y
     * [luna], cuánta de la vela y de la luna de noche.
     */
    fun luz(c: Color, f: Float = 0f, sol: Float = 0.5f, vela: Float = 0f, luna: Float = 0f): Color {
        if (!oscuro) {
            val b = if (f >= 0f) mezcla(c, P.SOL, 0.36f * f) else mezcla(c, P.SOMBRA, -0.45f * f)
            return mezcla(mezcla(b, P.SOMBRA, 0.15f * (1f - sol)), P.SOL, 0.12f * sol)
        }
        val k = vela.coerceIn(0f, 1f)
        val l = luna.coerceIn(0f, 1f)
        var r = mezcla(c, P.NOCHE, 0.93f - 0.79f * k.pow(0.75f))
        // El ámbar de la llama tiñe más lo pálido (la cal, la vitela) que lo de color hondo (el nogal guarda su pardo).
        val alto = maxOf(c.red, c.green, c.blue)
        val sat = if (alto > 0f) (alto - minOf(c.red, c.green, c.blue)) / alto else 0f
        r = mezcla(r, P.AMBAR, 0.5f * k * (1f - 0.5f * sat))
        // La luna no aclara: tiñe de azul hondo lo que la vela no alcanza (sus filos, en los planos que la miran).
        if (l > 0f) r = mezcla(r, P.AZUL_NOCHE, 1.25f * l * (1f - k))
        if (f > 0f) r = mezcla(r, if (k >= l) P.FUEGO else P.LUNA, 0.24f * f * maxOf(k, l))
        else if (f < 0f) r = mezcla(r, P.NOCHE, -0.4f * f)
        return r
    }

    /** La sombra con color: de día, violeta; de noche, el azul negro de lo que no alcanza la vela. */
    fun sombra(a: Float): Color = if (oscuro) P.FRIA.copy(alpha = (a * 1.15f).coerceIn(0f, 1f)) else P.SOMBRA.copy(alpha = a.coerceIn(0f, 1f))

    /** El brillo: de día, crema; de noche, el de la llama si le llega o el de la luna (si no, nada). */
    fun brillo(a: Float, vela: Float = 0f, luna: Float = 0f): Color =
        if (!oscuro) P.SOL.copy(alpha = a.coerceIn(0f, 1f))
        else if (vela >= luna) P.FUEGO.copy(alpha = (a * vela).coerceIn(0f, 1f))
        else P.LUNA.copy(alpha = (a * (0.3f + luna)).coerceIn(0f, 1f))
}

/**
 * Dónde va cada cosa del rincón de la libreta de Renacimiento, en píxeles, para un lienzo de [w] por [h]. Todo se mide en [U]
 * (un dp del alto de diseño, 262), así el rincón no se deforma si cambia el ancho: la mesa con el tablero y el cuaderno va al
 * centro, y lo de los lados se corta por el borde.
 */
internal class SitioLibretaRenacimiento(val w: Float, val h: Float, u: Float) {
    val U = u * (h / (MuebleLibretaRenacimiento.ALTO.value * u)).coerceIn(0.5f, 2f)
    /** El eje del cuaderno (un poco a la izquierda: a la derecha va la vela). */
    val cx = w * 0.5f - 6f * U

    /** La pared y el suelo: el zócalo de almagre y la junta con las baldosas. */
    val zocalo = 198f * U
    val suelo = 224f * U

    /** La mesa de trabajo: lo de atrás y lo de delante del tablero, su canto, el faldón con el cajón y las patas. */
    val mesaAtras = 166f * U
    val mesaDelante = 176f * U
    val canto = 184f * U
    val faldon = 205f * U
    val mesaIzq = cx - 172f * U
    val mesaDer = cx + 176f * U
    val cajon = Rect(cx - 60f * U, 188f * U, cx + 60f * U, 202f * U)
    val pataX = listOf(cx - 150f * U, cx + 154f * U)
    val pataAbajo = 254f * U
    val travesano = 240f * U

    /** El tablero de dibujo, recostado en la mesa: su cara (más angosta arriba), su grueso y la regla donde apoya el cuaderno. */
    val tableroAbajo = 171f * U
    val tableroArriba = 10f * U
    val tableroMedio = 92f * U
    val tableroSesgo = 5f * U
    val reglaArriba = 158f * U
    val reglaAbajo = 168f * U

    /** La tapa de delante del cuaderno, de pie en la regla, y lo que se angosta arriba (recostada). */
    val tapa = Rect(cx - 58f * U, 24f * U, cx + 58f * U, 160f * U)
    val sesgo = 3.5f * U
    /** Hacia dónde se va lo hondo (atrás: a la derecha y arriba), para el grueso del tablero y del cuaderno. */
    val dir = Offset(0.62f, -0.5f)

    /** El candelero: el pie en la mesa y la llama. */
    val velaX = cx + 124f * U
    val pieVela = 173f * U
    val llama = Offset(velaX, 96f * U)

    /** La losa de moler (su cara de arriba y su canto) y el tintero, a la izquierda; el tiento, apoyado en la pared. */
    val losa = Rect(cx - 168f * U, 164f * U, cx - 124f * U, 173f * U)
    val tintero = Offset(cx - 110f * U, 173.5f * U)
    val tientoAbajo = Offset(cx - 100f * U, 168.5f * U)
    val tientoArriba = Offset(cx - 156f * U, 22f * U)

    /** La hoja de carta azul clavada en la cal, a la derecha, arriba de la vela. */
    val hojaAzul = Rect(cx + 104f * U, 20f * U, cx + 152f * U, 74f * U)

    /** Cuánto alumbra la vela un punto (de noche): de golpe cerca y, más blando, hasta el cuaderno y la mesa; abajo llega más estirada. */
    fun kVela(p: Offset): Float {
        val dx = (p.x - llama.x) / U; val dy = (p.y - llama.y) / U * (if (p.y > llama.y) 0.8f else 1f)
        return (1.6f * exp(-sqrt(dx * dx + dy * dy) / 105f)).coerceIn(0f, 1f)
    }

    /**
     * Cuánto le llega a [p] la luna de la ventana de fuera del cuadro, a la izquierda (de noche): la izquierda y lo alto. Se
     * satura en blando (sin tope de golpe), para que en la cal no quede ningún quiebre.
     */
    fun kLuna(p: Offset): Float {
        val dx = (p.x - (cx - 250f * U)) / U; val dy = (p.y + 30f * U) / U
        val crudo = 0.8f * exp(-sqrt(dx * dx * 0.8f + dy * dy) / 220f)
        return 0.7f * (1f - exp(-crudo / 0.7f))
    }

    /** Cuánto se angosta arriba el tablero de dibujo a la altura [y]: de 1 en su arista de arriba a 0 abajo. */
    private fun angosto(y: Float): Float = 1f - ((y - tableroArriba) / (tableroAbajo - tableroArriba)).coerceIn(0f, 1f)

    /**
     * Cuánto tapa el tablero de dibujo la vela en la cal (de noche): la vela, baja y a la derecha, tira la sombra del tablero a
     * la izquierda; angosta arriba, donde el tablero toca la pared, y ancha abajo, donde se separa; 1 junto al canto y nada lejos.
     */
    fun sombraTablero(p: Offset): Float {
        val borde = cx - 92f * U + tableroSesgo * angosto(p.y)
        // Arriba del tablero, la sombra se apaga en blando (el tablero toca la pared por arriba).
        val v = ((p.y - (tableroArriba - 10f * U)) / (14f * U)).coerceIn(0f, 1f)
        val arriba = v * v * (3f - 2f * v)
        // Detrás del tablero (no se ve) cuenta como sombra; a su derecha la vela llega entera.
        if (p.x >= borde) return if (p.x <= cx + 92f * U - tableroSesgo * angosto(p.y)) arriba else 0f
        val f = ((p.y - tableroArriba) / (mesaAtras - tableroArriba)).coerceIn(0f, 1f)
        val ancho = (8f + 48f * f) * U
        val t = ((borde - p.x) / ancho).coerceIn(0f, 1f)
        return (1f - t * t * (3f - 2f * t)) * arriba
    }

    /** La luz de día, alta, de arriba a la izquierda (fuera del cuadro). */
    fun sol(p: Offset): Float {
        val dx = (p.x - (cx - 250f * U)) / U; val dy = (p.y + 90f * U) / U
        return (1.1f * exp(-sqrt(dx * dx * 0.7f + dy * dy) / 340f)).coerceIn(0f, 1f)
    }

    /** El color de [c] en [p] con la luz del momento, en un plano [f] (ver [AireLibretaRenacimiento.luz]). */
    fun en(a: AireLibretaRenacimiento, c: Color, p: Offset, f: Float = 0f): Color =
        if (!a.oscuro) a.luz(c, f, sol(p)) else a.luz(c, f, 0f, kVela(p), kLuna(p))

    /** Lo mismo con un plano de día y otro de noche (un plano que mira a la vela no es el que mira a la ventana). */
    fun en2(a: AireLibretaRenacimiento, c: Color, p: Offset, dia: Float, noche: Float, fv: Float = 1f, fl: Float = 1f): Color =
        if (!a.oscuro) a.luz(c, dia, sol(p)) else a.luz(c, noche, 0f, kVela(p) * fv, kLuna(p) * fl)

    /** Un degradado a lo ancho de [r] con el color de [c] en cinco puntos, con la luz de cada uno. */
    fun pincel(a: AireLibretaRenacimiento, c: Color, r: Rect, f: Float = 0f): Brush {
        val y = r.center.y
        return Brush.horizontalGradient(
            0f to en(a, c, Offset(r.left, y), f), 0.25f to en(a, c, Offset(r.left + r.width * 0.25f, y), f),
            0.5f to en(a, c, Offset(r.center.x, y), f), 0.75f to en(a, c, Offset(r.left + r.width * 0.75f, y), f),
            1f to en(a, c, Offset(r.right, y), f), startX = r.left, endX = maxOf(r.left + 1f, r.right))
    }

    /** Lo mismo, de arriba abajo. */
    fun pincelV(a: AireLibretaRenacimiento, c: Color, r: Rect, f: Float = 0f): Brush {
        val x = r.center.x
        return Brush.verticalGradient(
            0f to en(a, c, Offset(x, r.top), f), 0.5f to en(a, c, Offset(x, r.center.y), f), 1f to en(a, c, Offset(x, r.bottom), f),
            startY = r.top, endY = maxOf(r.top + 1f, r.bottom))
    }
}

/**
 * La libreta de momentos de Renacimiento: el «Cuaderno de taller» de pie en el tablero de dibujo, sobre la mesa de trabajo del
 * maestro, en otro rincón de la misma bottega del Ideario (la cal tibia con su zócalo de almagre, las baldosas de barro y la luz
 * alta de la izquierda). El cuaderno es grueso, de vitela floja tostada, visto un poco desde la derecha y desde arriba: la
 * cabeza con el canto de las hojas (de papel y de carta tinta, que engorda con ellas y deja asomar hojas sueltas), la solapa que
 * envuelve el canto y dobla en punta sobre la tapa, la correa que sale de la punta y se enrolla en el botón de hueso (lo que se
 * desata al tocarlo), los nervios de piel que pasan por la vitela junto al lomo y, en la tapa, el cartellino pegado con el
 * nombre y la cuenta, un toque de azul, un roce de sanguina y unos arcos de compás de prueba. Lo acompañan la losa de pórfido
 * con la moleta y el azul a medio moler, el tintero de mayólica con su pluma, el tiento apoyado en la pared, el candelero del
 * Ideario con su vela, la hoja de carta azul clavada con su estudio a la tiza y, bajo la mesa, un cartón enrollado.
 *
 * La luz: de día, alta, de arriba a la izquierda (fuera del cuadro): la mancha clara en la cal, el filo en los cantos que la
 * miran y la sombra violeta a la derecha y abajo. De noche arde la vela: su charco enciende la cal, la hoja azul, la mitad
 * derecha del cuaderno, la solapa y el cartellino, el canto de la mesa y el faldón de ese lado; del otro, la luna de una ventana
 * fuera del cuadro pinta en frío cada plano de la izquierda (la cal, la losa, el lomo, el tablero, la mesa); lo demás se hunde
 * en el pardo azulado del Ideario. Lo fijo (la pared, la mesa, el tablero, lo de los lados) se pinta una vez por tamaño y modo;
 * el cuaderno, que engorda y se abre, en cada dibujo.
 */
internal object MuebleLibretaRenacimiento {
    val ALTO: Dp = 262.dp

    private var clave = ""
    private var imagen: ImageBitmap? = null

    fun DrawScope.libreta(e: EstadoLibreta, medidor: TextMeasurer, oscuro: Boolean) {
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val s = SitioLibretaRenacimiento(w, h, density)
        val a = AireLibretaRenacimiento(oscuro)
        clipRect(0f, 0f, w, h) {
            val k = "${w.toInt()}:${h.toInt()}:$oscuro:$density"
            var img = imagen
            if (img == null || clave != k) {
                val nueva = ImageBitmap(ceil(w).toInt().coerceAtLeast(1), ceil(h).toInt().coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(nueva), Size(nueva.width.toFloat(), nueva.height.toFloat())) {
                    with(RinconLibretaRenacimiento) { rincon(s, a) }
                    granoMueble(Rect(0f, 0f, w, h), oscuro, 0.7f)
                }
                imagen = nueva; clave = k; img = nueva
            }
            drawImage(img, Offset.Zero)
            with(CuadernoLibretaRenacimiento) { cuaderno(e, s, a, medidor) }
        }
    }
}
