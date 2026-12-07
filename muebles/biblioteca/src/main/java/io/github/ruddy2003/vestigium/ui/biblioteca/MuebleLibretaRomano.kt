package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.granoMueble
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sqrt

// =====================================================================
//  Roma antigua: la libreta de momentos (el volumen abierto en el pupitre del tablinum)
// =====================================================================

/**
 * La paleta de la libreta de Roma antigua: la del tablinum del Ideario (el rojo pompeyano al fresco con su filete ocre, el friso y
 * el zócalo negros, el cocciopesto con teselas blancas, el nogal y el bronce del armario), el atrio que se ve por el vano, el
 * papiro del volumen con su minio y su tinta, el hueso y el ébano de las perillas, el cuero de la capsa y las luces.
 */
internal object PaletaLibretaRomano {
    /** El fresco: el rojo del paño (su luz y su hondo), el negro del friso y del zócalo, el filete ocre y su raya crema. */
    val ROJO = Color(0xFF9A3326)
    val ROJO_LUZ = Color(0xFFB5503A)
    val ROJO_HONDO = Color(0xFF6E2118)
    val NEGRO = Color(0xFF1E1714)
    val NEGRO_LUZ = Color(0xFF3B2F2A)
    val FILETE = Color(0xFFC9A54A)
    val CREMA = Color(0xFFE8DCC0)
    /** La pintura fina del friso (un tallo con hojitas y unos botones, sin figuras) y el jaspe del zócalo. */
    val TALLO = Color(0xFF6F8A5E)
    val BOTON = Color(0xFFC98B3A)
    val JASPES = listOf(Color(0xFF7A5A44), Color(0xFF8E8064), Color(0xFF4E3C48), Color(0xFF9A4A34))
    /** La pilastra del vano: estuco ocre amarillo, con su canto. */
    val GIALLO = Color(0xFFD6A853)
    val GIALLO_CANTO = Color(0xFFA77A35)
    /** El cocciopesto del piso (el rosa del ladrillo molido), su hondo y las teselas blancas. */
    val COCCIO = Color(0xFFAE6A4C)
    val COCCIO_HONDO = Color(0xFF7E4634)
    val TESELA = Color(0xFFEFE8D8)
    /** El atrio: su pared revocada, la columna estucada, el piso de losas y el umbral de mármol. */
    val REVOQUE = Color(0xFFDCC79E)
    val ESTUCO = Color(0xFFEDE5D2)
    val LOSA = Color(0xFFC7B08A)
    val MARMOL = Color(0xFFEDE7DA)
    /** El nogal del pupitre (su luz y su hondo), el boj de los filetes y el bronce de los herrajes. */
    val NOGAL = Color(0xFF5E3C22)
    val NOGAL_LUZ = Color(0xFF8C6340)
    val NOGAL_OSC = Color(0xFF331F10)
    val BOJ = Color(0xFFD8B978)
    val BRONCE = Color(0xFFB07A3A)
    val BRONCE_LUZ = Color(0xFFEBC273)
    val BRONCE_OSC = Color(0xFF6A4520)
    /** El papiro del volumen: la hoja, su sombra, el canto de las vueltas, la fibra y la juntura de las hojas pegadas. */
    val PAPIRO = Color(0xFFEBDCAE)
    val PAPIRO_SOMBRA = Color(0xFFC4A974)
    val PAPIRO_CANTO = Color(0xFFB0905A)
    val FIBRA = Color(0xFFB99C63)
    /** El hueso y el ébano de las perillas, el minio de la rúbrica y del sillybos, la tinta, la púrpura de la correa. */
    val HUESO = Color(0xFFE6DCC4)
    val EBANO = Color(0xFF2B1C12)
    val MINIO = Color(0xFFA82D25)
    val TINTA = Color(0xFF231710)
    val PURPURA = Color(0xFF5B2A4E)
    /** El cuero de la capsa, la esponja de borrar y la caña del cálamo. */
    val CUERO = Color(0xFFA0703F)
    val CUERO_OSC = Color(0xFF6A4325)
    val ESPONJA = Color(0xFFC6A466)
    val CANA = Color(0xFFCDB077)

    /** Las luces: el sol del atrio, la sombra con color del día, la lucerna, la luna del compluvio y el vino violeta de la noche. */
    val SOL = Color(0xFFFFF2D4)
    val SOMBRA = Color(0xFF5A3848)
    val LLAMA = Color(0xFFFFC56E)
    val FUEGO = Color(0xFFFFE8B0)
    val LUNA = Color(0xFFDCE6F6)
    val NOCHE = Color(0xFF150F18)
    val SOMBRA_NOCHE = Color(0xFF0A060C)
}

/** Una subida suave de 0 a 1 (sin el codo de una recta). */
internal fun suaveRomano(x: Float): Float { val t = x.coerceIn(0f, 1f); return t * t * (3f - 2f * t) }

/**
 * Dónde va cada cosa del rincón de la libreta de Roma antigua, en píxeles, para un lienzo de [w] por [h] y un volumen de [hojas]
 * columnas. Todo se mide en [U] (un dp del alto de diseño): el pupitre va al medio, el vano del atrio con su pilastra a la
 * izquierda y el candelabro a la derecha (en un teléfono angosto se arriman sin salirse).
 */
internal class SitioLibretaRomano(val w: Float, val h: Float, u: Float, hojas: Int) {
    val U = u * (h / (MuebleLibretaRomano.ALTO.value * u)).coerceIn(0.5f, 2f)
    val cx = w * 0.5f

    // ---------------------------------------------------------------- la pared y el piso

    /** El friso negro (hasta [friso]), el paño rojo (hasta [zocalo]), el zócalo negro (hasta [piso]) y el piso. */
    val friso = 20f * U
    val zocalo = 176f * U
    val piso = 212f * U

    /** El vano del atrio: el hueco llega hasta [vano]; la cara de la pilastra, hasta [pilastra]; su costado, hasta [costado]. */
    val vano = maxOf(22f * U, cx - 160f * U)
    val pilastra = vano + 11f * U
    val costado = pilastra + 3.5f * U

    // ---------------------------------------------------------------- el pupitre

    /** El tablero inclinado: su borde de atrás y el de delante, y la mitad de su ancho en cada uno (el de atrás, más angosto). */
    val tabAtras = 48f * U
    val tabDelante = 138f * U
    val mitadAtras = 104f * U
    val mitadDelante = 116f * U
    /** La bandeja de arriba (de [bandeja] a [tabAtras]), el listón de delante (su cara de arriba y su frente) y la faja. */
    val bandeja = 39f * U
    val liston = 138f * U
    val listonFrente = 142f * U
    val faja = Rect(cx - 118f * U, 148f * U, cx + 118f * U, 161f * U)
    /** Las patas: las de delante y las de atrás (más adentro y más arriba: están más lejos) y la repisa de abajo. */
    val pataDelante = 109f * U
    val pataAtras = 95f * U
    val pie = 244f * U
    val pieAtras = 226f * U
    val repisa = 199f * U
    val repisaFrente = 204f * U

    /** Dónde cae, a la altura [y] del tablero, un punto que en su borde de delante está en [x] (el escorzo hacia atrás). */
    fun enTablero(x: Float, y: Float): Float {
        val f = ((tabDelante - y) / (tabDelante - tabAtras)).coerceIn(-0.2f, 1.2f)
        return cx + (x - cx) * (1f - f * (1f - mitadAtras / mitadDelante))
    }

    // ---------------------------------------------------------------- el volumen

    /** Cuánto ha engordado el rollo de lo escrito: de 0 (ninguna columna) a 1 (300 o más); rápido al principio. */
    val lleno = sqrt(hojas.coerceIn(0, 300) / 300f)
    /** El grueso del rollo escrito (de 8 a 46 dp) y el del rollo en blanco. */
    val dIzq = (8f + 38f * lleno) * U
    val dDer = 22f * U
    /** Los rollos van de [rolloArriba] a [rolloAbajo]; su medio, en el borde de delante. */
    val rolloArriba = 54f * U
    val rolloAbajo = 133f * U
    val xIzq = cx - 106f * U + dIzq / 2f
    val xDer = cx + 96f * U
    /** La hoja tendida entre los dos: de arriba abajo, y sus bordes (en el de delante; el escorzo los arrima arriba). */
    val hojaArriba = 57f * U
    val hojaAbajo = 130f * U
    val hojaIzq = xIzq + dIzq / 2f
    val hojaDer = xDer - dDer / 2f

    // ---------------------------------------------------------------- la lucerna

    /** El candelabro: su fuste, y la llama de la lucerna en el pico, que mira a la izquierda. */
    val candelabro = minOf(cx + 137f * U, w - 25f * U)
    val llama = Offset(candelabro - 14f * U, 49f * U)

    // ---------------------------------------------------------------- la luz

    /** De día: cuánto le da a un punto la luz del atrio, que entra de arriba a la izquierda (de 0 a 1). */
    fun dia(p: Offset): Float {
        val fx = ((p.x - vano) / (w - vano).coerceAtLeast(1f)).coerceIn(0f, 1f)
        return (1f - 0.62f * fx - 0.38f * (p.y / h)).coerceIn(0f, 1f)
    }

    /**
     * La mancha de luz que entra por el vano al piso del tablinum (de día, el sol; de noche, la luna del compluvio): sale del umbral
     * y se abre hacia delante y a la derecha, de borde blando. De 0 a 1.
     */
    fun mancha(p: Offset): Float {
        if (p.y < piso) return 0f
        val t = ((p.y - piso) / (h - piso)).coerceIn(0f, 1f)
        val x0 = vano * 0.15f + t * 26f * U
        val x1 = vano + 4f * U + t * 62f * U
        val dentro = suaveRomano((p.x - x0) / (9f * U)) * suaveRomano((x1 - p.x) / (14f * U))
        return dentro * (1f - 0.35f * t)
    }

    private fun dist(a: Offset, b: Offset, fx: Float, fy: Float): Float {
        val dx = (a.x - b.x) / U * fx; val dy = (a.y - b.y) / U * fy
        return sqrt(dx * dx + dy * dy)
    }

    /**
     * De noche: cuánto alumbra la lucerna un punto. Un charco ancho y sin borde alrededor de la llama; en el muro, más corto que
     * en lo que está delante (la hoja del volumen, que mira arriba, lo recibe de lleno y desde más lejos).
     */
    fun calido(p: Offset, pared: Boolean = false): Float {
        val d = dist(p, llama + Offset(0f, 6f * U), 0.9f, 0.62f)
        return if (pared) (1.02f * exp(-d / 60f)).coerceAtMost(1f) else (1.18f * exp(-d / 118f)).coerceAtMost(1f)
    }

    /**
     * De noche, en la hoja del volumen (que mira arriba y bebe la luz): un charco ancho que llega de la lucerna y se recoge en lo
     * alto de la hoja, donde está la rúbrica, que así queda como lo más claro después de la llama.
     */
    fun calidoHoja(p: Offset): Float {
        val dx = (p.x - (cx + 18f * U)) / (125f * U); val dy = (p.y - 70f * U) / (55f * U)
        return maxOf(0.8f * exp(-(dx * dx + dy * dy)), 0.6f * calido(p))
    }

    /**
     * De noche: cuánta luna llega a un punto por el vano. Lo que está cerca del vano y abajo, más; un canto que mira al vano
     * ([mira]) la recibe desde más lejos; y la mancha del piso, de lleno.
     */
    fun frio(p: Offset, mira: Boolean = false): Float {
        val lejos = ((p.x - vano) / U).coerceAtLeast(0f)
        val k = if (mira) exp(-lejos / 150f) else exp(-lejos / 34f)
        val abajo = ((p.y - friso) / (h - friso)).coerceIn(0f, 1f)
        return maxOf(0.62f * k * (0.3f + 0.7f * abajo), 0.78f * mancha(p)).coerceIn(0f, 1f)
    }
}

/**
 * El color de una cosa del rincón según la luz que le llega. De día: cerca del vano, apenas más cálida; lejos (abajo a la
 * derecha), virada a violeta pardo (la sombra con color). De noche: hundida en el vino violeta del Ideario lejos de todo,
 * encendida en su propio color virado a cálido junto a la lucerna y virada a frío y un paso más clara donde llega la luna.
 * Así la luz pinta cada plano con su color, sin velos encima. El papiro va aparte ([papiroNoche] y [papiro]): de noche no se
 * hunde en el vino, se apaga en su propio color. Las sombras blandas del pupitre y del candelabro son capas transparentes
 * encima del muro ([mapaLuzRomano]).
 */
internal class LuzLibretaRomano(val s: SitioLibretaRomano, val oscuro: Boolean) {
    private val P = PaletaLibretaRomano

    fun c(base: Color, p: Offset, pared: Boolean = false): Color =
        if (!oscuro) dia(base, s.dia(p)) else noche(base, s.calido(p, pared), s.frio(p))

    /** El color de algo en la hoja del volumen: de día, como lo demás; de noche, con el charco de la hoja ([SitioLibretaRomano.calidoHoja]). */
    fun hoja(base: Color, p: Offset): Color =
        if (!oscuro) c(base, p) else noche(base, s.calidoHoja(p), 0.6f * s.frio(p, mira = true))

    /** El color de día con [k] de luz del atrio. */
    fun dia(base: Color, k: Float): Color = mezcla(mezcla(base, P.SOL, 0.08f * k), P.SOMBRA, 0.24f * (1f - k))

    /** El color de noche con [kc] de lucerna y [kf] de luna. */
    fun noche(base: Color, kc: Float, kf: Float): Color {
        var r = mezcla(hundidoRomano(base), calidoRomano(base), kc.coerceIn(0f, 1f))
        if (kf > 0.004f) r = mezcla(r, frioRomano(base), (kf * (1f - 0.6f * kc)).coerceIn(0f, 1f))
        return r
    }

    /** El color del piso: el de [c] más la mancha de sol o de luna que entra por el vano. */
    fun piso(base: Color, p: Offset): Color {
        val m = s.mancha(p)
        if (oscuro) return c(base, p)
        val k = s.dia(p)
        val suelo = mezcla(mezcla(base, P.SOL, 0.06f * k), P.SOMBRA, 0.12f * (1f - k))
        return mezcla(suelo, mezcla(base, P.SOL, 0.4f), 0.7f * m)
    }

    /** La sombra que algo echa en lo de detrás (de día, violeta parda; de noche, el hondo). */
    fun sombra(a: Float): Color = (if (oscuro) P.SOMBRA_NOCHE else P.SOMBRA).copy(alpha = a.coerceIn(0f, 1f))

    /** El filo de luz de un canto en [p] que mira a la izquierda o arriba: de día, el sol del atrio; de noche, la luna si llega. */
    fun filoIzq(p: Offset, a: Float): Color =
        if (!oscuro) P.SOL.copy(alpha = (a * (0.45f + 0.55f * s.dia(p))).coerceIn(0f, 1f))
        else P.LUNA.copy(alpha = (a * s.frio(p, mira = true)).coerceIn(0f, 1f))

    /** El filo de un canto que mira a la derecha: de día, nada; de noche, el de la lucerna si llega. */
    fun filoDer(p: Offset, a: Float): Color =
        if (!oscuro) Color.Transparent else P.LLAMA.copy(alpha = (a * s.calido(p)).coerceIn(0f, 1f))

    /**
     * Los cuatro tonos de un cilindro de pie (una pata, el fuste, el bronce, el cuero; los rollos usan [papiro], que solo de día
     * devuelve estos) de [base] en [p], de su borde izquierdo al derecho:
     * de día, encendido a la izquierda y hundido a la derecha; de noche, la luna en el borde izquierdo si llega y la lucerna a la
     * derecha, con el borde de más allá un poco más hondo.
     */
    fun cilindro(base: Color, p: Offset, fuerza: Float = 1f): List<Color> {
        if (!oscuro) {
            val k = s.dia(p)
            return listOf(dia(mezcla(base, P.SOL, 0.08f), k), dia(mezcla(base, P.SOL, 0.2f), k), dia(mezcla(base, P.SOMBRA, 0.12f), k * 0.7f), dia(mezcla(base, P.SOMBRA, 0.5f), k * 0.4f))
        }
        val kc = s.calido(p) * fuerza; val kf = s.frio(p, mira = true)
        return listOf(noche(base, 0.18f * kc, kf), noche(base, 0.4f * kc, 0.3f * kf), noche(base, kc, 0f), noche(base, 0.72f * kc, 0f))
    }

    /** El degradado de [cilindro] entre [x0] y [x1]. */
    fun brochaCilindro(base: Color, p: Offset, x0: Float, x1: Float, fuerza: Float = 1f): Brush = Brush.horizontalGradient(cilindro(base, p, fuerza), x0, x1)

    /**
     * De noche, el filo frío y decidido de la luna del atrio en un canto en [p] que mira al vano (el de la pilastra, el del pupitre,
     * el del rollo escrito): el canto la recoge de lleno, así que se apaga poco con la distancia, a diferencia de [filoIzq].
     */
    fun filoLuna(p: Offset, a: Float): Color {
        val lejos = ((p.x - s.vano) / s.U).coerceAtLeast(0f)
        return P.LUNA.copy(alpha = (a * (0.62f + 0.38f * exp(-lejos / 140f))).coerceIn(0f, 1f))
    }

    /**
     * De noche, un papiro (o un hueso, o un ébano) con [k] de luz, de 0 (lo hondo) a 1 (de lleno bajo la lucerna). Lo hondo es un
     * pardo tibio; a 0.35, el papiro apagado, su mismo color con menos luz; de ahí arriba, encendido por la llama. Así no se hunde
     * en el vino de la noche ni se vuelve gris: sigue siendo papiro.
     */
    fun papiroNoche(base: Color, k: Float): Color {
        val hondo = mezcla(Color(base.red * 0.25f, base.green * 0.2f, base.blue * 0.14f, base.alpha), P.NOCHE, 0.25f)
        val apagado = Color(base.red * 0.45f, base.green * 0.41f, base.blue * 0.41f, base.alpha)
        val t = k.coerceIn(0f, 1f)
        return if (t < 0.35f) mezcla(hondo, apagado, t / 0.35f) else mezcla(apagado, mezcla(calidoRomano(base), P.LLAMA, 0.2f), (t - 0.35f) / 0.65f)
    }

    /**
     * Los tonos de un rollo de [base] en [p] (su cuerpo, su cabo, sus perillas), de su borde izquierdo al derecho. De día, los de
     * [cilindro]. De noche, en su propio color: la lucerna ([fuerza]) enciende el flanco derecho y deja la sombra propia del
     * cilindro a la izquierda; [luna] (de 0 a 1) enfría el borde izquierdo, el que mira al vano.
     */
    fun papiro(base: Color, p: Offset, fuerza: Float, luna: Float = 0f): List<Color> {
        if (!oscuro) return cilindro(base, p, fuerza)
        val kc = (s.calido(p) * fuerza).coerceIn(0f, 0.72f)
        return listOf(
            mezcla(papiroNoche(base, 0.14f + 0.3f * luna), P.LUNA, 0.24f * luna), papiroNoche(base, 0.1f + 0.2f * luna + 0.1f * kc),
            papiroNoche(base, 0.14f + 0.12f * luna + 0.45f * kc), papiroNoche(base, 0.14f + 0.06f * luna + 0.9f * kc),
            papiroNoche(base, 0.12f + 0.06f * luna + 0.75f * kc))
    }
}

/** Un color hundido en la noche del tablinum (lejos de toda luz), sin perder del todo el suyo. */
internal fun hundidoRomano(c: Color): Color = mezcla(c, PaletaLibretaRomano.NOCHE, 0.84f)

/** Un color bajo la lucerna: el mismo, un paso más claro y virado a cálido, sin matar el local (el rojo se enciende, no se vuelve pardo). */
internal fun calidoRomano(c: Color): Color {
    val r = c.red + (1f - c.red) * 0.12f; val g = c.green + (1f - c.green) * 0.1f; val b = c.blue + (1f - c.blue) * 0.08f
    return Color((r + 0.07f).coerceAtMost(1f), (g * 0.92f + 0.02f).coerceAtMost(1f), (b * 0.76f).coerceAtMost(1f), c.alpha)
}

/** Un color bajo la luna: el mismo, virado a frío y un paso más claro que la noche. */
internal fun frioRomano(c: Color): Color =
    Color((c.red * 0.42f + 0.08f).coerceAtMost(1f), (c.green * 0.5f + 0.12f).coerceAtMost(1f), (c.blue * 0.58f + 0.22f).coerceAtMost(1f), c.alpha)

/**
 * Una superficie grande pintada con el color que le da la luz en cada punto: se calcula [color] en una rejilla de [paso] píxeles
 * (una imagen chica) y se estira sobre [r] con filtro, así el charco de la lucerna y la luna quedan sin escalones ni bordes.
 * También pinta las sombras blandas del pupitre y del candelabro, con colores transparentes (las celdas del todo transparentes
 * se saltan). Se usa en el rincón, el tablero del pupitre y la hoja, siempre dentro de la imagen guardada de la libreta.
 */
internal fun DrawScope.mapaLuzRomano(r: Rect, paso: Float, color: (Offset) -> Color) {
    if (r.width < 1f || r.height < 1f) return
    val nx = ceil(r.width / paso).toInt() + 1
    val ny = ceil(r.height / paso).toInt() + 1
    val img = ImageBitmap(nx, ny)
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(img), Size(nx.toFloat(), ny.toFloat())) {
        for (j in 0 until ny) for (i in 0 until nx) {
            val c = color(Offset(r.left + i * paso, r.top + j * paso))
            if (c.alpha > 0f) drawRect(c, Offset(i.toFloat(), j.toFloat()), Size(1f, 1f))
        }
    }
    val x0 = floor(r.left - paso / 2f).roundToInt(); val y0 = floor(r.top - paso / 2f).roundToInt()
    clipRect(r.left, r.top, r.right, r.bottom) {
        drawImage(img, IntOffset.Zero, IntSize(nx, ny), IntOffset(x0, y0), IntSize((nx * paso).roundToInt(), (ny * paso).roundToInt()), filterQuality = FilterQuality.Low)
    }
}

/**
 * La libreta de momentos de Roma antigua: el «Rollo de momentos», un volumen grande de papiro abierto en el pupitre de nogal del
 * tablinum, el mismo cuarto del Ideario (el paño rojo pompeyano con su doble filete ocre, el friso negro con su tallo pintado, el
 * zócalo negro jaspeado, el cocciopesto con teselas blancas). A la izquierda, el rollo de lo ya escrito, que engorda con cada
 * columna (la espiral de sus vueltas en el cabo, las perillas de hueso o de ébano y el sillybos de minio colgando del listón); a la
 * derecha, el rollo del papiro en blanco. Entre los dos, la hoja tendida: el nombre como rúbrica en minio, la cuenta en tinta y
 * las últimas columnas en trazos sin forma de letra, con el cálamo encima. En la bandeja del pupitre, el tintero doble de bronce
 * con sus cálamos; en el listón, la esponja de borrar; en la repisa de abajo, la capsa de cuero con sus rollos. A la izquierda,
 * la pilastra del vano y un trozo del atrio; a la derecha, el candelabro alto de bronce con la lucerna.
 *
 * La luz: de día, la del atrio, de arriba a la izquierda, con las sombras teñidas de violeta pardo hacia la derecha y la mancha
 * del sol en el piso junto al vano. De noche, la lucerna enciende su charco en el fresco, la mitad derecha de la hoja, el rollo en
 * blanco, las patas de ese lado y el piso; la luna del compluvio entra por el vano: el atrio, la pilastra, el filo izquierdo del
 * rollo escrito y del pupitre y un paño del piso. Lo demás, en el vino violeta del Ideario.
 *
 * La libreta no cambia mientras no cambien el tamaño, el modo, las columnas, el nombre o la cuenta: todo, salvo el rollo en
 * blanco, se pinta una vez en una imagen por modo y cada dibujo la pega y pone encima ese rollo. Al abrirse, el rollo en blanco
 * corre a la derecha y deja a la vista el papiro nuevo que tenía debajo.
 */
internal object MuebleLibretaRomano {
    val ALTO: Dp = 256.dp

    /** La imagen de cada modo (0 claro, 1 oscuro) y de qué es. */
    private val claves = arrayOf("", "")
    private val fondos = arrayOfNulls<ImageBitmap>(2)

    fun DrawScope.libreta(e: EstadoLibreta, medidor: TextMeasurer, oscuro: Boolean) {
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val s = SitioLibretaRomano(w, h, density, e.hojas)
        val l = LuzLibretaRomano(s, oscuro)
        val i = if (oscuro) 1 else 0
        clipRect(0f, 0f, w, h) {
            val k = "${w.toInt()}:${h.toInt()}:$density:$fontScale:${e.hojas}:${e.nombre}:${e.cuenta}"
            if (fondos[i] == null || claves[i] != k) {
                val fondo = ImageBitmap(ceil(w).toInt().coerceAtLeast(1), ceil(h).toInt().coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(fondo), Size(fondo.width.toFloat(), fondo.height.toFloat())) {
                    with(RinconLibretaRomano) { rincon(s, l) }
                    with(PupitreLibretaRomano) { pupitre(s, l) }
                    with(RolloLibretaRomano) { volumen(e, s, l, medidor) }
                    granoMueble(Rect(0f, 0f, w, h), oscuro, 0.7f)
                }
                fondos[i] = fondo; claves[i] = k
            }
            drawImage(fondos[i]!!)
            with(RolloLibretaRomano) { enBlanco(s, l, e.abierto.coerceIn(0f, 1f)) }
        }
    }
}

/**
 * Lo que no cambia de un cuadro a otro, pintado una vez en una imagen y luego solo pegado (la mesa de la tapa, su lucerna): lo que
 * cae en una [zona] del lienzo, en una de cuatro ranuras (modo y noche), que se pinta de nuevo cuando cambian el tamaño del lienzo,
 * la densidad o la zona. Con [escala] menor que 1 se guarda a menos resolución y se estira con filtro (para degradados y manchas
 * blandas): la imagen ocupa menos y se copia menos donde el dibujo se graba copiando sus imágenes (el arnés de escritorio).
 */
internal class ImagenGuardadaRomano(private val escala: Float) {
    private val claves = FloatArray(20)
    private val imagenes = arrayOfNulls<ImageBitmap>(4)

    /** Pega lo guardado de [zona] (y lo pinta antes, si hace falta): [dibujo] dibuja en las coordenadas del lienzo entero. */
    fun DrawScope.guardada(ranura: Int, zona: Rect, dibujo: DrawScope.() -> Unit) {
        val x0 = floor(zona.left); val y0 = floor(zona.top)
        val ancho = ceil(zona.right) - x0; val alto = ceil(zona.bottom) - y0
        if (ancho < 1f || alto < 1f) return
        val iw = ceil(ancho * escala).toInt(); val ih = ceil(alto * escala).toInt()
        val k = ranura * 5
        if (imagenes[ranura] == null || claves[k] != size.width || claves[k + 1] != size.height || claves[k + 2] != density ||
            claves[k + 3] != x0 || claves[k + 4] != y0) {
            val img = ImageBitmap(iw, ih)
            CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(img), Size(iw.toFloat(), ih.toFloat())) {
                scale(escala, escala, Offset.Zero) { translate(-x0, -y0) { dibujo() } }
            }
            imagenes[ranura] = img
            claves[k] = size.width; claves[k + 1] = size.height; claves[k + 2] = density; claves[k + 3] = x0; claves[k + 4] = y0
        }
        drawImage(imagenes[ranura]!!, IntOffset.Zero, IntSize(iw, ih), IntOffset(x0.toInt(), y0.toInt()),
            IntSize((iw / escala).roundToInt(), (ih / escala).roundToInt()), filterQuality = FilterQuality.Low)
    }
}
