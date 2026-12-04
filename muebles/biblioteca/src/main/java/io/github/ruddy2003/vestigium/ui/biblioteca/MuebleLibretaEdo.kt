package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.LUZ_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.SOMBRA_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.granoMueble
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.sqrt

/**
 * La paleta del rincón de la libreta de Japón Edo: la del cuarto de atrás de la casa de té de la posta del Ideario (el barro
 * enlucido color arena verdosa con sus pajas, el cedro ahumado de la viga y del pilar, el keyaki con laca frotada del tansu, el
 * hierro negro, el washi, el sumi, el bermellón y el índigo, el tatami con su borde) y sus luces (la llama del andon, la luna
 * por el shōji y la noche índigo del Ideario).
 */
internal object TintaLibretaEdo {
    /** El barro enlucido de la pared (tsuchikabe), su sombra, la paja del amasado y un remiendo de barro más nuevo. */
    val KABE = Color(0xFFCFC196)
    val KABE_OSC = Color(0xFF978A62)
    val PAJA = Color(0xFFE0CB8E)
    val REMIENDO = Color(0xFFBDAF84)
    /** El cedro ahumado de la viga, del pilar y del bastidor del andon, y su luz. */
    val SUGI = Color(0xFF46301F)
    val SUGI_LUZ = Color(0xFF7D5C43)
    /** El keyaki del atril, con laca frotada: su cara, su sombra y su luz; la laca negra de los cantos. */
    val KEYAKI = Color(0xFF8B5A2E)
    val KEYAKI_OSC = Color(0xFF55331A)
    val KEYAKI_LUZ = Color(0xFFB98552)
    val URUSHI = Color(0xFF231C18)
    /** El hierro negro y el bronce. */
    val HIERRO = Color(0xFF1E1B1A)
    val BRONCE = Color(0xFF9A7A44)
    /** El washi nuevo, el papel viejo del koshibari, la tinta y el bermellón del sello. */
    val WASHI = Color(0xFFF4EEDF)
    val KAMI = Color(0xFFE4D6B2)
    val SUMI = Color(0xFF1B1A1E)
    val SHU = Color(0xFFC9442E)
    /** El índigo de la tapa del cuaderno y del borde del tatami; el hilo de seda cruda; la seda de las esquinas. */
    val AI = Color(0xFF1E3A5F)
    val AI_HONDO = Color(0xFF14273F)
    val HILO = Color(0xFFEDE6D6)
    val KADOGIRE = Color(0xFF8A6A3A)
    val ORO = Color(0xFFC9A24C)
    /** El tatami (la paja de igusa, ya dorada) y su borde (heri) índigo; el junco del sombrero. */
    val TATAMI = Color(0xFFC8BB80)
    val TATAMI_OSC = Color(0xFF9C8F5C)
    val HERI = Color(0xFF22324C)
    val SUGE = Color(0xFFCDB47A)
    /** El algodón del cojín, caqui con cuadros de añil. */
    val KAKI = Color(0xFF9A5530)
    val KAKI_CLARO = Color(0xFFC88A55)
    /** Los tintes de los tanzaku del Ideario, que asoman como señales entre las hojas. */
    val SENALES = listOf(Color(0xFFF4EEDF), Color(0xFFBCCADC), Color(0xFFEBB9A8), Color(0xFFE9DCA4), Color(0xFFCFBEDB), Color(0xFFBFD6B9))
    /** Las luces: la llama del andon, la luna por el shōji, la luz de día y la noche índigo del Ideario. */
    val LLAMA = Color(0xFFFFC56E)
    val LUNA = Color(0xFFC2D1F2)
    val SOL = Color(0xFFFFF2D2)
    val NOCHE = Color(0xFF0C1226)
}

/** Un polígono cerrado con los puntos (x, y) dados en orden. */
internal fun poliLibretaEdo(vararg xy: Float) = Path().apply {
    moveTo(xy[0], xy[1])
    var i = 2
    while (i + 1 < xy.size) { lineTo(xy[i], xy[i + 1]); i += 2 }
    close()
}

/**
 * Dónde va cada cosa del rincón, en píxeles, para un lienzo de [w] por [h] y un cuaderno de [hojas] hojas. Todo se mide en [U]
 * (un dp, ajustado al alto: el alto de la libreta es fijo y el ancho cambia con el teléfono). La hondura va hacia arriba a la
 * derecha: lo que está [d] dp más atrás se dibuja [d]·0.55 más a la derecha y [d]·0.5 más arriba ([atras]).
 */
internal class SitioLibretaEdo(val w: Float, val h: Float, u: Float, val hojas: Int) {
    val U = u * (h / (MuebleLibretaEdo.ALTO.value * u)).coerceIn(0.5f, 2f)
    /** El ancho del lienzo, en dp del alto. */
    val anchoDp = w / U

    fun atras(p: Offset, d: Float) = Offset(p.x + 0.55f * d * U, p.y - 0.5f * d * U)

    // ---------------------------------------------------------------- la pared

    /** El nageshi (la viga que cruza arriba), el koshibari (el papel del pie del muro) y el rincón con el tatami. */
    val nageshi0 = 12f * U
    val nageshi1 = 25f * U
    val koshi = 151f * U
    val suelo = 178f * U
    /** El pilar de cedro, a la derecha (más allá, otro paño de pared). */
    val pilarIzq = w - 31f * U
    val pilarDer = w - 17f * U

    // ---------------------------------------------------------------- el cuaderno

    /** El ancho de la tapa abajo, su borde izquierdo y lo que se angosta arriba a cada lado (el escorzo: se recuesta). */
    val anchoLibro = (anchoDp * 0.3f).coerceIn(96f, 114f) * U
    val bx = anchoDp * 0.41f * U - anchoLibro / 2
    val escorzo = 4f * U
    /** La cabeza y el pie de la tapa (el pie descansa en el listón del atril, sobre la mesa). */
    val cabeza = 31f * U
    val pieLibro = 175f * U
    /**
     * Cuánto se ha llenado (0 con una hoja, 1 con 240 o más) y el grueso del bloque de hojas dobladas, en px: de 3 a 15 dp, para
     * que lleno siga siendo un cuaderno grueso y no una caja.
     */
    val lleno = sqrt((hojas.coerceIn(1, 240) - 1) / 239f)
    val grueso = (if (hojas <= 0) 2f else 3f + 12f * lleno) * U
    /** Las cuatro esquinas de la tapa (arriba a la izquierda, arriba a la derecha, abajo a la derecha, abajo a la izquierda). */
    val tl = Offset(bx + escorzo, cabeza)
    val tr = Offset(bx + anchoLibro - escorzo, cabeza)
    val br = Offset(bx + anchoLibro, pieLibro)
    val bl = Offset(bx, pieLibro)
    /** La hondura entera del cuaderno (las dos tapas y las hojas), en dp. */
    val hondo = 2 * MuebleLibretaEdo.TAPA + grueso / U
    /** Lo más a la derecha que llega el cuaderno (el lomo, atrás). */
    val derLibro = atras(br, hondo).x
    /** La tira del título (daisen) con el nombre, y la tira chica con la cuenta. */
    val titulo = Rect(bx + 6f * U, 44f * U, bx + anchoLibro - 15f * U, 85f * U)
    val tira = Rect(bx + 9f * U, 91f * U, bx + anchoLibro - 18f * U, 116f * U)
    /** Las señales de papel que asoman por la cabeza: una cada 20 hojas, hasta 6. */
    val senales = if (hojas <= 0) 0 else (hojas / 20).coerceIn(0, 6)

    // ---------------------------------------------------------------- el atril y la mesa

    /** El listón del atril de mesa donde descansa el pie del cuaderno: su cara de delante. */
    val liston = Rect(bx - 7f * U, 170f * U, bx + anchoLibro + 7f * U, 178f * U)
    /**
     * La mesa baja de escribir (fuzukue) de keyaki: el canto de delante de su tablero, su hondura (hacia atrás), su grueso y sus
     * dos patas de tabla con el travesaño del pie, que llegan al tatami.
     */
    val mesaDelante = 184f * U
    val mesaHondo = 36f
    val mesaGrueso = 5.5f * U
    val mesaIzq = maxOf(6f * U, bx - 32f * U)
    val mesaDer = minOf(derLibro + 86f * U, pilarIzq - 14f * U)
    val pataAbajo = 225f * U
    val pata = 5f * U

    // ---------------------------------------------------------------- lo de alrededor

    /** El andon de colgar, en el pilar: la caja de papel y el centro de su luz. */
    val andon = ((pilarIzq + pilarDer) / 2).let { c -> Rect(c - 13f * U, 84f * U, c + 13f * U, 132f * U) }
    val luzAndon = Offset(andon.center.x, andon.center.y + 4f * U)
    /** El sugegasa colgado en la pared, entre el cuaderno y el pilar (si cabe): su centro y su radio. */
    private val hueco = andon.left - 8f * U - (derLibro + 12f * U)
    val radioSombrero = minOf(29f * U, hueco * 0.5f)
    val sombrero = Offset(derLibro + 12f * U + hueco * 0.5f, 60f * U)
    /** La caja de escribir, abierta sobre la mesa a la derecha del cuaderno: su borde de delante, abajo a la izquierda. */
    val caja = Rect(derLibro + 7f * U, 158f * U, minOf(derLibro + 52f * U, mesaDer - 6f * U), 181f * U)
    /** El cojín donde se sienta a escribir, entero en el tatami delante de la mesa: [Rect.bottom] es el borde de delante de su cara. */
    val zabuton = (bx + anchoLibro * 0.42f).let { c -> Rect(c - 42f * U, 209f * U, c + 38f * U, 236f * U) }
    /** El fajo de hojas dobladas sin coser, en la mesa a la izquierda del cuaderno, con su pisapapeles. */
    val fajo = Rect(mesaIzq + 3f * U, 170f * U, bx - 5f * U, 181f * U)
}

/**
 * La luz del rincón. De día, la del shōji de la izquierda (fuera del cuadro), baja y rasante: la pared más clara a la izquierda,
 * lo de la derecha un poco más hondo, sombras largas hacia la derecha. De noche, el andon colgado del pilar (el charco cálido a la
 * derecha) y, del otro lado, la luna por el mismo shōji: lo que mira a la izquierda toma su color virado al frío y un paso más
 * claro; lo demás, en el índigo hondo del Ideario.
 */
internal class LuzLibretaEdo(val s: SitioLibretaEdo, val oscuro: Boolean) {
    private val U = s.U

    /**
     * La lumbre del andon que le llega a [p] (1 junto al papel); de día, nada. Cae más despacio hacia abajo. De noche manda el
     * andon: su charco alcanza la pared, el pilar, la mitad derecha de la mesa y el lado derecho del cuaderno.
     */
    fun k(p: Offset): Float {
        if (!oscuro) return 0f
        val dx = (p.x - s.luzAndon.x) / U; val dy = (p.y - s.luzAndon.y) / U
        val d = sqrt(dx * dx + dy * dy * (if (dy > 0f) 0.55f else 0.9f))
        return (1.6f * exp(-d / 120f)).coerceIn(0.05f, 1f)
    }

    /** El frío de la luna que entra por el shōji de la izquierda y le llega a [p]; de día, nada. */
    fun frio(p: Offset): Float {
        if (!oscuro) return 0f
        val dx = p.x / U + 24f; val dy = (p.y / U - 130f) * 0.55f
        return exp(-sqrt(dx * dx + dy * dy) / 150f).coerceIn(0f, 1f)
    }

    /** La luz de día del shōji: 1 junto a la izquierda, menos hacia la derecha y un poco menos abajo. */
    fun amb(p: Offset): Float {
        if (oscuro) return 0f
        val dx = p.x / (440f * U); val dy = p.y / (440f * U) * 0.45f
        return exp(-1.15f * sqrt(dx * dx + dy * dy))
    }

    /** El color propio de algo, hundido en la noche: oscuro, de su mismo tono (no gris), con el índigo del Ideario. */
    fun hondo(c: Color) = Color(c.red * 0.17f + TintaLibretaEdo.NOCHE.red * 0.8f, c.green * 0.17f + TintaLibretaEdo.NOCHE.green * 0.8f,
        c.blue * 0.17f + TintaLibretaEdo.NOCHE.blue * 0.8f, c.alpha)

    /**
     * El color [c] de lo que está en [p]. De día, el suyo, un poco más hondo lejos del shōji. De noche, de su color hondo al suyo
     * según el andon, con algo de llama cerca y algo de luna a la izquierda. [cuerpo]: lo que tiene volumen y mira hacia otro lado
     * (se hunde un poco más). [propio]: cuánto de su color guarda de noche aunque la luz no le llegue (el cuaderno no se apaga).
     */
    fun t(c: Color, p: Offset, cuerpo: Float = 0f, propio: Float = 0f): Color {
        if (!oscuro) return mezcla(c, SOMBRA_MUEBLE, 0.03f + 0.17f * (1f - amb(p)) + 0.1f * cuerpo)
        val k = k(p) * (1f - 0.35f * cuerpo)
        val v = mezcla(hondo(c), c, maxOf((1.05f * k).coerceAtMost(0.86f), propio))
        val f = frio(p) * (1f - k)
        return mezcla(mezcla(v, TintaLibretaEdo.LLAMA, 0.24f * k), mezcla(hondo(c), TintaLibretaEdo.LUNA, 0.3f), 0.4f * f)
    }

    /**
     * El color [c] donde le da de lleno la luz del shōji, en [p]: de día, el sol (más claro y tibio); de noche, la luna (más claro
     * que lo hondo y frío, del mismo material: no un velo blanco). Cerca del andon manda él.
     */
    fun alumbrado(c: Color, p: Offset): Color {
        if (!oscuro) return mezcla(mezcla(c, TintaLibretaEdo.SOL, 0.28f), Color.White, 0.04f)
        val luna = mezcla(Color(c.red * 0.4f, c.green * 0.46f, c.blue * 0.66f), TintaLibretaEdo.LUNA, 0.16f)
        return mezcla(luna, t(c, p), (1.6f * k(p)).coerceAtMost(1f))
    }

    /** La sombra con color: de día, violeta; de noche, la noche del cuarto. */
    fun sombra(a: Float): Color = if (oscuro) TintaLibretaEdo.NOCHE.copy(alpha = (a * 1.25f).coerceIn(0f, 1f)) else SOMBRA_MUEBLE.copy(alpha = a.coerceIn(0f, 1f))

    /** El filo de luz de lo que mira a la luz: de día, crema, a la izquierda y arriba; de noche, el de la llama según [p]. */
    fun filo(a: Float, p: Offset): Color =
        if (!oscuro) LUZ_MUEBLE.copy(alpha = a.coerceIn(0f, 1f)) else TintaLibretaEdo.LLAMA.copy(alpha = (a * 1.1f * k(p)).coerceIn(0f, 1f))

    /** El filo frío de la luna en lo que mira a la izquierda (de noche); de día, el filo de luz del shōji. */
    fun helado(a: Float, p: Offset): Color =
        if (!oscuro) LUZ_MUEBLE.copy(alpha = (a * 0.9f * (0.4f + 0.6f * amb(p))).coerceIn(0f, 1f))
        else TintaLibretaEdo.LUNA.copy(alpha = (a * frio(p) * (1f - 0.8f * k(p))).coerceIn(0f, 1f))

    /** Un degradado a lo ancho con el color que da [col] en cada punto. */
    fun aLoAncho(x0: Float, x1: Float, y: Float, cuerpo: Float = 0f, col: Color, propio: Float = 0f): Brush {
        if (x1 - x0 < 2f) return SolidColor(t(col, Offset((x0 + x1) / 2, y), cuerpo, propio))
        val n = if (oscuro) ((x1 - x0) / (18f * U)).toInt().coerceIn(3, 18) else 3
        return Brush.horizontalGradient(List(n) { i -> t(col, Offset(x0 + (x1 - x0) * i / (n - 1), y), cuerpo, propio) }, x0, x1)
    }

    /** Lo mismo a lo alto. */
    fun aLoAlto(y0: Float, y1: Float, x: Float, cuerpo: Float = 0f, col: Color): Brush {
        if (y1 - y0 < 2f) return SolidColor(t(col, Offset(x, (y0 + y1) / 2), cuerpo))
        val n = if (oscuro) ((y1 - y0) / (18f * U)).toInt().coerceIn(3, 12) else 3
        return Brush.verticalGradient(List(n) { i -> t(col, Offset(x, y0 + (y1 - y0) * i / (n - 1)), cuerpo) }, y0, y1)
    }

    /**
     * El charco del andon en un plano de [material], pintado como superficie: un degradado radial del color que el plano toma
     * con la luz en cada distancia (alfa que se apaga hacia fuera), más alto que ancho, para pintar encima de [aLoAncho].
     */
    fun charco(material: Color, radio: Float, alto: Float = 1.25f): Brush {
        val c = s.luzAndon
        val n = 9
        return Brush.radialGradient(List(n) { i ->
            val f = i / (n - 1f)
            val q = Offset(c.x - radio * f * 0.75f, c.y + radio * f * 0.4f)
            t(material, q).copy(alpha = 0.92f * (1f - f * f))
        }, center = c, radius = radio)
    }
}

/**
 * La libreta de momentos de Japón Edo: el cuaderno cosido de momentos, en el rincón donde se apunta el día, en el mismo cuarto
 * de atrás de la casa de té de la posta que el Ideario (la pared de barro enlucido con su paja, el nageshi de cedro ahumado, el
 * pilar y el tatami con su borde índigo) y con su luz (la del shōji de la izquierda de día; de noche, un andon). El cuaderno es
 * un fukuro-toji grueso: hojas de washi dobladas por la mitad, cosidas a cuatro agujeros por el lomo de la derecha, con el hilo
 * que da la vuelta al lomo, las esquinas de seda y la tapa de papel índigo con un gofrado de cáñamo; está recostado en un atril
 * de mesa, sobre la mesa baja de escribir (fuzukue) de keyaki con laca frotada. En la tapa, la tira del título con el nombre y la
 * tira chica con la cuenta; engorda con las hojas y le asoman señales de papel de colores. En la mesa, el fajo de hojas por coser
 * y la caja de escribir abierta; en el pilar, el andon de colgar; en la pared, el sugegasa; abajo del muro, el koshibari; en el
 * tatami, delante de la mesa, el cojín. Al tocarla, la tapa se dobla junto a las puntadas y deja ver la primera hoja.
 *
 * Lo fijo (todo, con el cuaderno cerrado) se pinta una vez por tamaño, modo y cuenta en una imagen guardada; al abrirse, la hoja y
 * la tapa se dibujan encima en cada cuadro.
 */
internal object MuebleLibretaEdo {
    val ALTO: Dp = 252.dp
    /** El grueso de cada tapa de papel del cuaderno, en dp. */
    const val TAPA = 1.3f

    private var clave = ""
    private var imagen: ImageBitmap? = null

    fun DrawScope.libreta(e: EstadoLibreta, medidor: TextMeasurer, oscuro: Boolean) {
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val s = SitioLibretaEdo(w, h, density, e.hojas)
        val l = LuzLibretaEdo(s, oscuro)
        clipRect(0f, 0f, w, h) {
            val k = "${w.toInt()}:${h.toInt()}:$oscuro:$density:$fontScale:${e.hojas}:${e.nombre}:${e.cuenta}"
            var img = imagen
            if (img == null || clave != k) {
                val nueva = ImageBitmap(ceil(w).toInt().coerceAtLeast(1), ceil(h).toInt().coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(nueva), Size(nueva.width.toFloat(), nueva.height.toFloat())) {
                    with(RinconLibretaEdo) { pared(s, l) }
                    with(RinconLibretaEdo) { tatami(s, l) }
                    with(LibroLibretaEdo) { mesa(s, l) }
                    with(RinconLibretaEdo) { fajo(s, l) }
                    with(LibroLibretaEdo) { libro(e, s, l, medidor) }
                    with(RinconLibretaEdo) { caja(s, l) }
                    with(RinconLibretaEdo) { zabuton(s, l) }
                    granoMueble(Rect(0f, 0f, w, h), oscuro, 0.7f)
                }
                imagen = nueva; clave = k; img = nueva
            }
            drawImage(img)
            val a = e.abierto.coerceIn(0f, 1f)
            if (a > 0.004f) with(LibroLibretaEdo) { abriendo(e, s, l, medidor, a) }
        }
    }
}
