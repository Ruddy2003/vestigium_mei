package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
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
import io.github.ruddy2003.vestigium.ui.muebles.SOMBRA_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.granoMueble
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sqrt

/** Los colores de la libreta de Gótico: los de la sala capitular de la biblioteca y de la sacristía del Ideario. */
internal object PaletaLibretaGotico {
    /** La caliza de los sillares, su cara en sombra y el mortero de las juntas. */
    val CALIZA = Color(0xFFD6CAAC)
    val CALIZA_OSC = Color(0xFFA69779)
    val JUNTA = Color(0xFF877C68)
    /** La piedra oscura pulida de las columnillas de la arquería y su brillo. */
    val COLUMNA = Color(0xFF4C4F49)
    val COLUMNA_LUZ = Color(0xFF8A8E84)
    /** Las losas del suelo. */
    val LOSA = Color(0xFF9A8F7E)
    /** El roble del pupitre: su luz, lo hondo de la talla y la veta. */
    val ROBLE = Color(0xFF5A3E24)
    val ROBLE_LUZ = Color(0xFF8A6842)
    val ROBLE_OSC = Color(0xFF2E1F12)
    val VETA = Color(0xFF1B120B)
    /** El hierro de las bisagras y la cerradura. */
    val HIERRO = Color(0xFF34323A)
    val HIERRO_LUZ = Color(0xFF7A7680)
    /** El latón de las cantoneras, el candelero y el marco de la etiqueta; el oro del canto. */
    val LATON = Color(0xFFC29A46)
    val LATON_LUZ = Color(0xFFF2DC98)
    val LATON_OSC = Color(0xFF6A4E22)
    val ORO = Color(0xFFD2A445)
    /** La vitela de la etiqueta y de las hojas, la tinta y el rojo de las rúbricas. */
    val VITELA = Color(0xFFF1E8D2)
    val TINTA = Color(0xFF1E140C)
    val GRANA = Color(0xFF9C2A30)
    val ULTRAMAR = Color(0xFF34518E)
    val HIEDRA = Color(0xFF3F6E3A)
    /** El terciopelo carmesí del libro y lo hondo de su pelo. */
    val TERCIOPELO = Color(0xFF7E1626)
    val PELO = Color(0xFF1C1220)
    /** El cuero de las correas de los broches y del estuche de las plumas; el cuerno del tintero. */
    val CUERO = Color(0xFF6E4428)
    val CUERNO = Color(0xFFD9AE62)
    /** La cera de la vela y la loza verde de la jarra con su barro. */
    val CERA = Color(0xFFF0E3B4)
    val LOZA = Color(0xFF6B8040)
    val BARRO = Color(0xFFB07A4A)
    /** Los registros de seda. */
    val REGISTROS = listOf(Color(0xFFC9A24E), Color(0xFF9C2A30), Color(0xFF2E7A4C), Color(0xFF34518E))
    /** La luz: el sol de la ventana, la noche de la sala (la del Ideario), la llama, su fuego y la piedra bajo la luna. */
    val SOL = Color(0xFFFFF0CF)
    val NOCHE = Color(0xFF0D0F1B)
    val LLAMA = Color(0xFFFFC56E)
    /** Lo que la llama deja en lo que alumbra: un ámbar más hondo que ella (la piedra y el roble a la luz de la vela). */
    val AMBAR = Color(0xFFE8A458)
    val FUEGO = Color(0xFFFFE2A8)
    val LUNA = Color(0xFFB4C2E2)
    /** El azul de las sombras grandes de noche: lo que la vela no alcanza, teñido por la luna. */
    val FRIA = Color(0xFF1B2643)
    val SOMBRA = SOMBRA_MUEBLE
    /** Los tintes leves que deja la vidriera en la mancha de sol: azul, grana y oro. */
    val VIDRIO_AZUL = Color(0xFF5A78C0)
    val VIDRIO_GRANA = Color(0xFFC0505A)
    val VIDRIO_ORO = Color(0xFFE8C060)

    val LETRA: FontFamily = LetraExtra.goudy
    val TEXTURA: FontFamily = LetraExtra.textura
}

/**
 * La luz del momento en la libreta de Gótico: de día (la ventana de fuera del cuadro, arriba a la izquierda) o de noche (la
 * vela de horas a la derecha y la luna por la misma ventana, a la izquierda; lo demás, en el azul negro de la sala).
 */
internal class AireGotico(val oscuro: Boolean) {
    private val P = PaletaLibretaGotico

    /**
     * El color [c] con la luz del momento. [f] es el plano: positivo, el que mira a la luz (de día, arriba a la izquierda; de
     * noche, a la fuente que más le llega); negativo, el que le da la espalda. [sol] es cuánta luz de la ventana le llega de día;
     * [vela] y [luna], cuánta de la vela y de la luna de noche.
     */
    fun luz(c: Color, f: Float = 0f, sol: Float = 0.5f, vela: Float = 0f, luna: Float = 0f): Color {
        if (!oscuro) {
            val b = if (f >= 0f) mezcla(c, P.SOL, 0.4f * f) else mezcla(c, P.SOMBRA, -0.5f * f)
            return mezcla(mezcla(b, P.SOMBRA, 0.16f * (1f - sol)), P.SOL, 0.14f * sol)
        }
        val k = vela.coerceIn(0f, 1f)
        val l = luna.coerceIn(0f, 1f)
        var r = mezcla(c, P.NOCHE, 0.87f - 0.7f * k.pow(0.8f) - 0.14f * l)
        // El ámbar de la llama tiñe más lo pálido (la piedra, la vitela) que lo de color hondo (el terciopelo guarda su carmesí).
        val alto = maxOf(c.red, c.green, c.blue)
        val sat = if (alto > 0f) (alto - minOf(c.red, c.green, c.blue)) / alto else 0f
        r = mezcla(r, P.AMBAR, 0.6f * k * (1f - 0.55f * sat))
        if (l > 0f) r = mezcla(r, P.LUNA, 0.24f * l)
        if (f > 0f) r = mezcla(r, if (k >= l) P.FUEGO else P.LUNA, 0.22f * f * maxOf(k, l))
        else if (f < 0f) r = mezcla(r, P.NOCHE, -0.42f * f)
        return r
    }

    /** La sombra con color: de día, violeta; de noche, el azul negro. */
    fun sombra(a: Float): Color = if (oscuro) P.NOCHE.copy(alpha = (a * 1.2f).coerceIn(0f, 1f)) else P.SOMBRA.copy(alpha = a.coerceIn(0f, 1f))

    /** El brillo: de día, crema de la ventana; de noche, el de la llama si le llega (si no, nada). */
    fun brillo(a: Float, vela: Float = 0f, luna: Float = 0f): Color =
        if (!oscuro) P.SOL.copy(alpha = a.coerceIn(0f, 1f))
        else if (vela >= luna) P.FUEGO.copy(alpha = (a * vela).coerceIn(0f, 1f))
        else P.LUNA.copy(alpha = (a * 0.8f * luna).coerceIn(0f, 1f))
}

/**
 * Dónde va cada cosa del rincón de la libreta de Gótico, en píxeles, para un lienzo de [w] por [h]. Todo se mide en [U] (un dp
 * del alto de diseño, 268), así el rincón no se deforma si cambia el ancho: el pupitre va al centro, en la arquería, y lo de los
 * lados se corta por el borde.
 */
internal class SitioLibretaGotico(val w: Float, val h: Float, u: Float) {
    val U = u * (h / (MuebleLibretaGotico.ALTO.value * u)).coerceIn(0.5f, 2f)
    /** El eje de la tapa del libro (un poco a la izquierda: a la derecha va la vela). */
    val cx = w * 0.5f - 8f * U

    /** El banco corrido de piedra: la cara de arriba, el frente y donde empieza el suelo. */
    val bancoArriba = 208f * U
    val bancoFrente = 213f * U
    val suelo = 240f * U

    /** La arquería ciega: el paso de los arcos, el arranque (los capiteles) y la clave, y el ancho de las columnillas. */
    val paso = 64f * U
    val arranque = 104f * U
    val clave = 58f * U
    val columna = 6.5f * U

    /** El pupitre: el tablero empinado (detrás del libro), su listón, el cuerpo con su moldura y su zócalo, y el costado. */
    val tablero = Rect(cx - 86f * U, 66f * U, cx + 90f * U, 192f * U)
    val liston = Rect(cx - 90f * U, 189f * U, cx + 94f * U, 198f * U)
    val moldura = Rect(cx - 88f * U, 198f * U, cx + 92f * U, 204f * U)
    val cuerpo = Rect(cx - 84f * U, 204f * U, cx + 88f * U, 253f * U)
    val zocalo = Rect(cx - 88f * U, 253f * U, cx + 92f * U, 261f * U)
    /** Hacia dónde se va lo hondo (atrás: a la derecha y arriba), para el costado del pupitre y el grueso del libro. */
    val dir = Offset(0.72f, -0.5f)
    val hondoPupitre = 13f * U

    /** La tapa de delante del libro, de pie en el listón, y lo que se angosta arriba (recostada). */
    val tapa = Rect(cx - 62f * U, 36f * U, cx + 62f * U, 190f * U)
    val sesgo = 6f * U

    /** La vela de horas: el pie del candelero en el banco, la arandela, el cirio y la llama. */
    val velaX = cx + 104f * U
    val pieVela = 210f * U
    val arandela = 164f * U
    val cirioArriba = 116f * U
    val llama = Offset(velaX, 108f * U)

    /** El cuerno de tinta en el ala izquierda del tablero, y la jarra en el banco. */
    val cuerno = Offset(cx - 75f * U, 112f * U)
    val jarra = Offset(cx - 152f * U, bancoArriba + 1f * U)

    /**
     * La mancha de la ventana de la izquierda (de día el sol, de noche la luna): una lanceta torcida en el muro por la luz que
     * entra de arriba a la izquierda, encogida [d] por cada lado (la mancha se pinta en capas de afuera adentro, así su borde
     * se funde).
     */
    fun mancha(d: Float): Path = Path().apply {
        val corre = 0.38f
        val base = 2f * U
        val x0 = cx - 173f * U + d; val ancho = 31f * U - 2f * d
        val y0 = base + d; val alto = 134f * U - 2f * d; val flecha = 28f * U - 0.5f * d
        fun q(x: Float, y: Float) = Offset(x + (y - base) * corre, y)
        val a = q(x0, y0 + alto); val b = q(x0, y0 + flecha); val c = q(x0 + ancho / 2f, y0); val e = q(x0 + ancho, y0 + flecha); val f = q(x0 + ancho, y0 + alto)
        moveTo(a.x, a.y); lineTo(b.x, b.y)
        val c1 = q(x0, y0 + flecha * 0.4f); val c2 = q(x0 + ancho, y0 + flecha * 0.4f)
        quadraticTo(c1.x, c1.y, c.x, c.y); quadraticTo(c2.x, c2.y, e.x, e.y)
        lineTo(f.x, f.y); close()
    }

    /** Cuánto alumbra la vela un punto (de noche): de golpe cerca, poco lejos; abajo llega más estirada. */
    fun kVela(p: Offset): Float {
        val dx = (p.x - llama.x) / U; val dy = (p.y - llama.y) / U * (if (p.y > llama.y) 0.78f else 1f)
        return (1.5f * exp(-sqrt(dx * dx + dy * dy) / 92f)).coerceIn(0f, 1f)
    }

    /** Cuánto le llega a [p] la luna de la ventana de la izquierda (de noche): la izquierda y lo alto. */
    fun kLuna(p: Offset): Float {
        val dx = (p.x - (cx - 230f * U)) / U; val dy = (p.y + 40f * U) / U
        return (0.8f * exp(-sqrt(dx * dx * 0.8f + dy * dy) / 210f)).coerceIn(0f, 0.6f)
    }

    /** La luz de la ventana de día, de arriba a la izquierda (fuera del cuadro). */
    fun sol(p: Offset): Float {
        val dx = (p.x - (cx - 260f * U)) / U; val dy = (p.y + 80f * U) / U
        return (1.1f * exp(-sqrt(dx * dx * 0.7f + dy * dy) / 330f)).coerceIn(0f, 1f)
    }

    /** El color de [c] en [p] con la luz del momento, en un plano [f] (ver [AireGotico.luz]). */
    fun en(a: AireGotico, c: Color, p: Offset, f: Float = 0f): Color =
        if (!a.oscuro) a.luz(c, f, sol(p)) else a.luz(c, f, 0f, kVela(p), kLuna(p))

    /** Lo mismo, con el plano según de qué lado lo mira: [haciaVela] para los planos que miran a la derecha (a la vela). */
    fun enLado(a: AireGotico, c: Color, p: Offset, dia: Float, noche: Float): Color = en(a, c, p, if (a.oscuro) noche else dia)

    /** Un degradado a lo ancho de [r] con el color de [c] en cinco puntos, con la luz de cada uno. */
    fun pincel(a: AireGotico, c: Color, r: Rect, f: Float = 0f): Brush {
        val y = r.center.y
        return Brush.horizontalGradient(
            0f to en(a, c, Offset(r.left, y), f), 0.25f to en(a, c, Offset(r.left + r.width * 0.25f, y), f),
            0.5f to en(a, c, Offset(r.center.x, y), f), 0.75f to en(a, c, Offset(r.left + r.width * 0.75f, y), f),
            1f to en(a, c, Offset(r.right, y), f), startX = r.left, endX = maxOf(r.left + 1f, r.right))
    }

    /** Lo mismo, de arriba abajo. */
    fun pincelV(a: AireGotico, c: Color, r: Rect, f: Float = 0f): Brush {
        val x = r.center.x
        return Brush.verticalGradient(
            0f to en(a, c, Offset(x, r.top), f), 0.5f to en(a, c, Offset(x, r.center.y), f), 1f to en(a, c, Offset(x, r.bottom), f),
            startY = r.top, endY = maxOf(r.top + 1f, r.bottom))
    }
}

/**
 * La libreta de momentos de Gótico: el «Libro de horas» recostado en el pupitre de lectura, en otro tramo de la sala capitular
 * de la biblioteca (el mismo muro de sillares de caliza de la sacristía del Ideario), delante de la arquería ciega sobre el banco
 * corrido de piedra. El libro grueso, visto un poco desde la derecha y desde arriba: tapas de terciopelo carmesí con cuatro
 * cantoneras de latón dorado, un bullón y dos broches cuyas correas abrazan el canto; el bloque de los folios dorado y cincelado,
 * a la vista en la cabeza y en el canto, que engorda con las hojas; el lomo redondo con sus nervios; arriba, la etiqueta de vitela
 * bajo su lámina de cuerno en un marco de latón, con el nombre y la cuenta; un folio con su orla de hiedra asoma de la cabeza y
 * las cintas de registro cuelgan del pie. El pupitre de roble, con el tablero empinado y su listón, el frente tallado con la
 * portezuela y sus bisagras en flor de lis. A la izquierda, el cuerno de tinta con su pluma en el tablero y el estuche de las
 * plumas colgado; en el banco, la jarra de loza verde. A la derecha, la vela de horas en su candelero de púa.
 *
 * La luz: de día, la ventana de fuera del cuadro, arriba a la izquierda, deja en el muro una sola lanceta, pintada como piedra
 * encendida y de borde fundido (se ve a través de una máscara de lancetas anidadas y tenues); la vela está apagada. De noche arde
 * la vela de horas: su charco enciende el canto dorado, la mitad derecha de la tapa, la etiqueta y el lado derecho del pupitre;
 * la luna, por la misma ventana, deja su mancha fría y más discreta a la izquierda; las sombras del pupitre y del libro son
 * blandas y de un azul frío; lo demás, en el azul negro. Lo fijo (el
 * muro, la arquería, el banco, el suelo, el pupitre y lo de los lados) se pinta una vez por tamaño y modo; el libro, que engorda y
 * se abre, en cada dibujo.
 */
internal object MuebleLibretaGotico {
    val ALTO: Dp = 268.dp

    private var clave = ""
    private var imagen: ImageBitmap? = null

    fun DrawScope.libreta(e: EstadoLibreta, medidor: TextMeasurer, oscuro: Boolean) {
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val s = SitioLibretaGotico(w, h, density)
        val a = AireGotico(oscuro)
        clipRect(0f, 0f, w, h) {
            val k = "${w.toInt()}:${h.toInt()}:$oscuro:$density"
            var img = imagen
            if (img == null || clave != k) {
                val nueva = ImageBitmap(ceil(w).toInt().coerceAtLeast(1), ceil(h).toInt().coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(nueva), Size(nueva.width.toFloat(), nueva.height.toFloat())) {
                    with(RinconLibretaGotico) { rincon(s, a) }
                    granoMueble(Rect(0f, 0f, w, h), oscuro, 0.7f)
                }
                imagen = nueva; clave = k; img = nueva
            }
            drawImage(img, Offset.Zero)
            with(LibroLibretaGotico) { libro(e, s, a, medidor) }
        }
    }
}
