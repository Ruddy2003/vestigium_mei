package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.granoMueble
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.sqrt

// =====================================================================
//  Urbe: la libreta de momentos (el cuaderno de boletos en la repisa del bar)
// =====================================================================

/**
 * La paleta de la libreta de Urbe: la de la calle del Ideario (el estuco ocre anaranjado con su ladrillo, el travertino, los
 * sampietrini, el hierro verde del quiosco, el zinc y la bombilla), el mármol de la repisa del bar, el azul de Prusia del cuaderno
 * con su elástico rojo, el papel y los boletos.
 */
internal object PaletaLibretaUrbe {
    /** El estuco del muro: al sol, en la cuña de sombra de la casa de enfrente y abajo; el ladrillo, su junta y el enlucido. */
    val ESTUCO = Color(0xFFE2AE75)
    val ESTUCO_SOL = Color(0xFFEDBC84)
    val ESTUCO_SOMBRA = Color(0xFFAA7D58)
    val ESTUCO_BAJO = Color(0xFFD59C64)
    val LADRILLO = Color(0xFF9C4C33)
    val JUNTA = Color(0xFFCDB394)
    val ENLUCIDO = Color(0xFFEADFC8)
    /** El travertino del zócalo y de la jamba, sus poros; el mármol de la repisa y sus vetas. */
    val TRAVERTINO = Color(0xFFDDD0B2)
    val TRAVERTINO_OSC = Color(0xFFB9A784)
    val PORO = Color(0xFFA08D6A)
    val MARMOL = Color(0xFFF0ECE3)
    val MARMOL_CANTO = Color(0xFFD9D3C6)
    val VETA = Color(0xFFA7A196)
    /** El hierro verde del quiosco (las ménsulas), el hierro negro del farol y del cable, el aluminio de la puerta del bar. */
    val VERDE = Color(0xFF2F4A36)
    val VERDE_LUZ = Color(0xFF557858)
    val HIERRO = Color(0xFF28272A)
    val HIERRO_LUZ = Color(0xFF6A6B6E)
    val ALUMINIO = Color(0xFFA9AEB1)
    val ALUMINIO_OSC = Color(0xFF61676B)
    /** El vidrio de la puerta del bar de día (la calle en sombra reflejada) y su brillo. */
    val VIDRIO = Color(0xFF44535E)
    val VIDRIO_BRILLO = Color(0xFF93AAB6)
    /** Los sampietrini, su junta y la caja de botellas: la madera, el vidrio verde y el ámbar. */
    val ADOQUIN = Color(0xFF77706A)
    val ADOQUIN_JUNTA = Color(0xFF4C4642)
    val MADERA = Color(0xFFB38E5E)
    val MADERA_OSC = Color(0xFF7A5C3A)
    val BOTELLA = Color(0xFF3D6A4B)
    val AMBAR = Color(0xFF7E4B1F)
    /** El cuaderno: la cartulina azul de Prusia, la tela del lomo, el papel, la tinta azul, el rojo del marco y del elástico. */
    val PRUSIA = Color(0xFF2E4A78)
    val PRUSIA_LUZ = Color(0xFF41639A)
    val TELA = Color(0xFF1F2C48)
    val PAPEL = Color(0xFFF5F0E2)
    val PAPEL_CANTO = Color(0xFFE2D9C4)
    val TINTA = Color(0xFF2B2420)
    val TINTA_AZUL = Color(0xFF1F2F66)
    val ROJO = Color(0xFFB0413A)
    val ELASTICO = Color(0xFFB4372B)
    /** Los boletos: amarillo, naranja, rosa, verde claro y celeste; su banda y el timbre violeta de la validadora. */
    val BOLETOS = listOf(Color(0xFFEAD46A), Color(0xFFE79C4F), Color(0xFFE8A6B0), Color(0xFFA9CF96), Color(0xFFA6CBE0))
    val BANDA = Color(0xFF3A3436)
    val TIMBRE = Color(0xFF5B3E86)
    /** La loza de la tazzina, el café y su crema; el vidrio del vaso; el lápiz; el diario y las monedas. */
    val LOZA = Color(0xFFF4F1EA)
    val CAFE = Color(0xFF4A2E18)
    val CREMA_CAFE = Color(0xFFB98552)
    val VASO = Color(0xFFBFD4DA)
    val LAPIZ = Color(0xFFB8392C)
    val LAPIZ_MADERA = Color(0xFFE6C99A)
    val GRAFITO = Color(0xFF3B3B3E)
    val DIARIO = Color(0xFFE4DBC6)
    val DIARIO_TINTA = Color(0xFF6B6660)
    val LATON = Color(0xFFCFA857)
    val ACERO = Color(0xFFC2C6C8)

    /** Las luces: el sol, la sombra con color del día, la bombilla del farol, la luz blanca y fría del bar, el hondo de la noche. */
    val SOL = Color(0xFFFFF0D2)
    val SOMBRA = Color(0xFF5C4058)
    val BOMBILLA = Color(0xFFFFC56E)
    val LLAMA = Color(0xFFFFE6B0)
    val FRIO = Color(0xFFD6ECFF)
    /** El vino violeta hondo del muro del Ideario de noche, lejos de la bombilla. */
    val HONDO = Color(0xFF1C1420)
    val SOMBRA_NOCHE = Color(0xFF120B14)
}

/**
 * Dónde va cada cosa del rincón de la libreta de Urbe, en píxeles, para un lienzo de [w] por [h] y un cuaderno de [hojas] hojas.
 * Todo se mide en [U] (un dp del alto de diseño), así el rincón no se deforma si cambia el ancho: el cuaderno va al medio, la
 * puerta del bar a la derecha y el farol a la izquierda (en un teléfono angosto se arriman sin salirse).
 */
internal class SitioLibretaUrbe(val w: Float, val h: Float, u: Float, hojas: Int) {
    val U = u * (h / (MuebleLibretaUrbe.ALTO.value * u)).coerceIn(0.5f, 2f)
    val cx = w * 0.5f

    // ---------------------------------------------------------------- el muro, la repisa y el suelo

    /** La repisa de mármol: el borde de atrás (contra el muro), el de delante de la cara de arriba y el pie del canto. */
    val repisaFondo = 168f * U
    val repisaFrente = 184f * U
    val repisaPie = 192f * U
    /** El zócalo de travertino (su remate y el suelo) y donde empiezan los sampietrini. */
    val zocalo = 214f * U
    val suelo = 238f * U

    /** La puerta del bar: la jamba de travertino (su cara y su derrame), el marco de aluminio y el vidrio, cortado por el borde. */
    val jamba = w - 66f * U
    val jambaAncho = 15f * U
    val derrame = jamba + jambaAncho
    val marco = derrame + 5f * U
    val vidrio = marco + 5f * U
    /** La repisa llega hasta un poco antes de la jamba; por la izquierda se va por el borde. */
    val repisaDer = jamba - 4f * U

    /** El farol de brazo: la placa en el muro, el brazo y el farol que cuelga (el medio del vidrio, donde arde la bombilla). */
    val placa = Offset(maxOf(cx - 150f * U, 12f * U), 34f * U)
    val farol = Offset(placa.x + 25f * U, 61f * U)

    // ---------------------------------------------------------------- el cuaderno

    /** Cuánto engorda: de 0 (ninguna hoja) a 1 (240 o más); rápido al principio y cada vez más despacio. */
    val lleno = sqrt(hojas.coerceIn(0, 240) / 240f)
    /** El grueso de las hojas (de 4 a 30 dp) y adónde corre de la tapa de delante a la de atrás: arriba y a la derecha. */
    val g = (4f + 26f * lleno) * U
    val v = Offset(0.62f * g, -0.3f * g)
    /** El medio del cuaderno y la tapa de delante, de pie en la repisa, contra el muro. */
    val nx = cx - 8f * U
    val bw = 120f * U
    val bh = 140f * U
    val tapa = Rect(nx - (bw + v.x) / 2f, 182f * U - bh, nx - (bw + v.x) / 2f + bw, 182f * U)
    /** El lomo de tela a la izquierda; el elástico, cerca del canto; la etiqueta de colegio con el nombre y la cuenta. */
    val lomo = 14f * U
    val elastico = tapa.right - 15f * U
    val etiqueta = Rect(tapa.left + lomo + 8f * U, tapa.top + 20f * U, elastico - 7f * U, tapa.top + 88f * U)
    /** Hasta dónde llega el cuaderno con su grueso, a la derecha (para no chocar con lo de la repisa). */
    val derecha = tapa.right + v.x + 2f * U

    /** Los objetos de la repisa: la tazzina y el vaso a la izquierda; el diario doblado a la derecha, si cabe. */
    val tazzina = Offset(tapa.left - 26f * U, 180f * U)
    val vaso = Offset(tapa.left - 58f * U, 180f * U)
    val diario: Rect? = run {
        val l = derecha + 8f * U; val r = minOf(repisaDer - 6f * U, l + 58f * U)
        if (r - l >= 40f * U) Rect(l, 172f * U, r, 182f * U) else null
    }
    /** La caja de botellas, en los sampietrini contra el zócalo, bajo la repisa. */
    val caja = Rect(nx + 6f * U, 212f * U, nx + 84f * U, 248f * U)
    /** Las ménsulas de hierro bajo la repisa. */
    val mensulas = listOf(tapa.left - 4f * U, minOf(tapa.right + 26f * U, repisaDer - 22f * U))

    // ---------------------------------------------------------------- la luz

    /** El borde de la cuña de sombra de la casa de enfrente (de día): baja hacia la derecha, como en el Ideario. */
    private val cunaX0 = cx - 34f * U
    private val cunaPendiente = 0.5f

    /** Cuánto sol le llega a un punto del muro, o a algo [delante] dp más cerca de la calle (el borde le sube): de 0 a 1. */
    fun sol(p: Offset, delante: Float = 0f): Float {
        val borde = (p.x - cunaX0) * cunaPendiente - delante * 0.9f * U
        return ((p.y - borde) / (1.6f * U) + 0.5f).coerceIn(0f, 1f)
    }

    /** El borde de la cuña en el muro, a la altura de [x] (para pintarla). */
    fun cunaY(x: Float, delante: Float = 0f) = (x - cunaX0) * cunaPendiente - delante * 0.9f * U

    private fun dist(a: Offset, b: Offset, fx: Float = 1f, fy: Float = 1f): Float {
        val dx = (a.x - b.x) / U * fx; val dy = (a.y - b.y) / U * fy
        return sqrt(dx * dx + dy * dy)
    }

    /**
     * Cuánto alumbra el farol un punto (de noche): un charco ancho y sin borde, de lado y por debajo del vidrio (el tejadillo
     * tapa lo de arriba). En el muro, más corto que en lo que está delante (lo lejano del muro se hunde en la noche).
     */
    fun calido(p: Offset, pared: Boolean = false): Float {
        val abajo = ((p.y - (farol.y - 30f * U)) / (24f * U)).coerceIn(0f, 1f)
        val d = dist(p, farol + Offset(0f, 8f * U), 0.82f, 0.62f)
        val k = if (pared) 1.12f * exp(-d / 64f) else 1.25f * exp(-d / 92f)
        return k.coerceAtMost(1f) * (0.3f + 0.7f * abajo)
    }

    /**
     * Cuánto alumbra la luz blanca del bar (de noche): sale del vidrio y da en lo que está delante del muro, cerca de la puerta
     * ([delante] en dp: el muro casi nada, la repisa más, el suelo y la caja de lleno). Al cuaderno no le da en la tapa: solo
     * en el canto de las hojas y en el elástico.
     */
    fun frio(p: Offset, delante: Float = 0f, mira: Boolean = false): Float {
        val lejos = ((vidrio - p.x) / U).coerceAtLeast(0f)
        // Un plano que mira a la puerta (el canto de las hojas, un canto a la derecha) la recibe de lleno y desde más lejos.
        val k = if (mira) exp(-lejos / 120f) else exp(-lejos / 46f)
        val frente = (0.18f + 0.82f * (delante / 16f).coerceIn(0f, 1f))
        return (0.9f * k * frente).coerceIn(0f, 1f)
    }
}

/**
 * El color de una cosa del rincón según la luz que le llega. De día: al sol, apenas más cálida; en la cuña de sombra de la casa de
 * enfrente, virada a violeta pardo (la sombra con color), y un poco más honda abajo. De noche: hundida en el vino violeta del
 * Ideario lejos de todo, encendida en su propio color virado a cálido junto al farol y virada a frío y un paso más clara junto al
 * vidrio del bar. Así la luz pinta cada plano con su color, sin velos encima.
 */
internal class LuzLibretaUrbe(val s: SitioLibretaUrbe, val oscuro: Boolean) {
    private val P = PaletaLibretaUrbe

    fun c(base: Color, p: Offset, delante: Float = 0f, pared: Boolean = false): Color {
        if (!oscuro) {
            val sol = s.sol(p, delante)
            val abajo = (p.y / s.h).coerceIn(0f, 1f)
            val alSol = mezcla(base, P.SOL, 0.05f)
            val enSombra = mezcla(base, P.SOMBRA, 0.3f)
            return mezcla(mezcla(enSombra, alSol, sol), P.SOMBRA, 0.07f * abajo * abajo)
        }
        return noche(base, s.calido(p, pared), s.frio(p, delante))
    }

    /** El color de noche con [kc] de farol y [kf] de bar. */
    fun noche(base: Color, kc: Float, kf: Float): Color {
        var r = mezcla(hundidoUrbe(base), calidoUrbe(base), kc.coerceIn(0f, 1f))
        if (kf > 0.004f) r = mezcla(r, frioUrbe(base), (kf * (1f - 0.6f * kc)).coerceIn(0f, 1f))
        return r
    }

    /** La sombra que algo echa en lo de detrás (de día, violeta parda; de noche, el hondo). */
    fun sombra(a: Float): Color = (if (oscuro) P.SOMBRA_NOCHE else P.SOMBRA).copy(alpha = a.coerceIn(0f, 1f))

    /** El filo de luz de un canto en [p] que mira arriba o a la izquierda: el sol de día; de noche, el del farol si llega. */
    fun filo(p: Offset, a: Float, delante: Float = 0f): Color {
        if (!oscuro) return P.SOL.copy(alpha = (a * (0.35f + 0.65f * s.sol(p, delante))).coerceIn(0f, 1f))
        return P.BOMBILLA.copy(alpha = (a * s.calido(p)).coerceIn(0f, 1f))
    }

    /** El filo frío de un canto que mira a la derecha (de noche, hacia el bar). */
    fun filoFrio(p: Offset, a: Float, delante: Float = 10f): Color =
        if (!oscuro) Color.Transparent else P.FRIO.copy(alpha = (a * s.frio(p, delante)).coerceIn(0f, 1f))
}

/** Un color hundido en la noche de la calle (lejos de toda luz), sin perder del todo el suyo. */
internal fun hundidoUrbe(c: Color): Color = mezcla(c, PaletaLibretaUrbe.HONDO, 0.88f)

/**
 * Un color bajo la bombilla del farol: el mismo, un paso más claro y virado a cálido, sin matar el local (el estuco, naranja
 * encendido). La tapa azul de Prusia del cuaderno no lo usa de noche: va con su propio `azulNoche`, en
 * `MuebleLibretaUrbeCuaderno.kt`.
 */
internal fun calidoUrbe(c: Color): Color {
    val r = c.red + (1f - c.red) * 0.12f; val g = c.green + (1f - c.green) * 0.12f; val b = c.blue + (1f - c.blue) * 0.12f
    return Color((r + 0.08f).coerceAtMost(1f), (g * 0.9f + 0.03f).coerceAtMost(1f), (b * 0.78f).coerceAtMost(1f), c.alpha)
}

/** Un color bajo la luz blanca del bar: el mismo, virado a frío y un paso más claro que la noche. */
internal fun frioUrbe(c: Color): Color =
    Color((c.red * 0.44f + 0.09f).coerceAtMost(1f), (c.green * 0.52f + 0.13f).coerceAtMost(1f), (c.blue * 0.58f + 0.22f).coerceAtMost(1f), c.alpha)

/**
 * La libreta de momentos de Urbe: el «Cuaderno de boletos», de pie en la repisa de mármol que el bar de la esquina tiene
 * atornillada al muro de la calle, para el café de pie; la misma calle del Ideario (la edícola está unos pasos más allá): el
 * estuco ocre anaranjado con sus desconchones de ladrillo, el zócalo de travertino, los sampietrini, el cable negro con su caja de
 * empalme y el hierro verde, aquí en las ménsulas. El cuaderno, de cartulina azul de Prusia con lomo de tela, de pie contra el
 * muro y un poco girado: enseña la cabeza y el canto de las hojas, con los boletos de colores metidos entre ellas (asoman por la
 * cabeza y rayan el canto; más cuantas más hojas), el elástico rojo con un boleto metido debajo y la etiqueta de colegio con el
 * nombre y la cuenta escritos a mano. En la repisa, la tazzina con su cucharilla y el sobre de azúcar, el vaso de agua, el lápiz
 * y el diario doblado con unas monedas; al pie, la caja de botellas vacías del bar. A la izquierda, el farol de brazo; a la
 * derecha, la jamba de travertino y la puerta de vidrio del bar.
 *
 * La luz: de día, el sol de arriba a la izquierda, con la cuña de sombra de la casa de enfrente arriba a la derecha (la del
 * Ideario); el farol, apagado. De noche, el farol enciende su charco en el muro, la tazzina, la mitad izquierda del cuaderno y el
 * canto de la repisa, y la luz blanca del bar sale por el vidrio y da en la jamba, el canto de las hojas, el extremo de la
 * repisa, la caja de botellas y los sampietrini; lo demás, en el vino violeta hondo del muro del Ideario.
 *
 * Cerrada, la libreta no cambia mientras no cambien el tamaño, el modo, las hojas, el nombre o la cuenta: el rincón con el
 * cuaderno (sin la tapa de delante) se pinta una vez en una imagen por modo, y la tapa con su etiqueta escrita en otra imagen
 * chica; cada dibujo pega las dos y pone encima el elástico. Al abrirse, la tapa se estrecha hacia el lomo y deja ver la hoja.
 */
internal object MuebleLibretaUrbe {
    val ALTO: Dp = 250.dp

    /** Las imágenes de cada modo (0 claro, 1 oscuro): el rincón y la tapa, y de qué son. */
    private val claves = arrayOf("", "")
    private val rincones = arrayOfNulls<ImageBitmap>(2)
    private val tapas = arrayOfNulls<ImageBitmap>(2)
    private val origenes = arrayOfNulls<IntOffset>(2)

    fun DrawScope.libreta(e: EstadoLibreta, medidor: TextMeasurer, oscuro: Boolean) {
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val s = SitioLibretaUrbe(w, h, density, e.hojas)
        val l = LuzLibretaUrbe(s, oscuro)
        val i = if (oscuro) 1 else 0
        clipRect(0f, 0f, w, h) {
            val k = "${w.toInt()}:${h.toInt()}:$density:$fontScale:${e.hojas}:${e.nombre}:${e.cuenta}"
            if (rincones[i] == null || tapas[i] == null || claves[i] != k) {
                val fondo = ImageBitmap(ceil(w).toInt().coerceAtLeast(1), ceil(h).toInt().coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(fondo), Size(fondo.width.toFloat(), fondo.height.toFloat())) {
                    with(RinconLibretaUrbe) { rincon(s, l) }
                    with(CuadernoLibretaUrbe) { detras(e, s, l) }
                    with(RinconLibretaUrbe) { delante(s, l) }
                    granoMueble(Rect(0f, 0f, w, h), oscuro, 0.7f)
                }
                // La tapa de delante, en su imagen: desde el píxel entero de su esquina (así se pega sin correrse).
                val o = IntOffset(floor(s.tapa.left - 2f * s.U).toInt(), floor(s.tapa.top - 3f * s.U).toInt())
                val tam = IntSize(ceil(s.tapa.width + 12f * s.U).toInt(), ceil(s.tapa.height + 6f * s.U).toInt())
                val tapa = ImageBitmap(tam.width.coerceAtLeast(1), tam.height.coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(tapa), Size(tam.width.toFloat(), tam.height.toFloat())) {
                    with(CuadernoLibretaUrbe) { tapa(e, s, l, medidor, Offset(-o.x.toFloat(), -o.y.toFloat())) }
                }
                rincones[i] = fondo; tapas[i] = tapa; origenes[i] = o; claves[i] = k
            }
            drawImage(rincones[i]!!)
            val ab = e.abierto.coerceIn(0f, 1f)
            with(CuadernoLibretaUrbe) { cerrar(tapas[i]!!, origenes[i]!!, e, s, l, ab) }
        }
    }
}
