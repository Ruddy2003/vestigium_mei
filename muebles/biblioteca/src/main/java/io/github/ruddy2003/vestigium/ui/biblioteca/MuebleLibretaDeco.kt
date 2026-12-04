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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.LUZ_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.SOMBRA_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.granoMueble
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sqrt

// =====================================================================
//  Art déco: la libreta de momentos (la libreta de laca en el salón de escribir del hotel)
// =====================================================================

/**
 * La paleta de la libreta de Art déco: la del vestíbulo del hotel del Ideario (la madera de raíz de la pared, la laca negra, el
 * oro y el latón, el bronce de la lámpara, el verde del mármol, el marfil y el granate de la alfombra) y lo de la libreta: el
 * galuchat celadón del lomo, la cáscara de huevo incrustada, el níquel del atril, el papel de las páginas y lo que se guarda
 * entre ellas.
 */
internal object PaletaLibretaDeco {
    /** La laca negra (un negro cálido), su plano con luz y el canto de los tableros. */
    val LACA = Color(0xFF161310)
    val LACA_LUZ = Color(0xFF2E2820)
    val LACA_CANTO = Color(0xFF3A3128)
    /** El oro de los filetes y el latón, su luz y su sombra; el bronce del aplique. */
    val ORO = Color(0xFFC9A24C)
    val ORO_LUZ = Color(0xFFE8CF8A)
    val ORO_OSC = Color(0xFF8A6A12)
    val BRONCE = Color(0xFF7C5A2C)
    /** La madera de raíz de la pared (la del Ideario), su luz y su sombra; la chapa de raíz de los cajones, más hecha. */
    val RAIZ = Color(0xFFA06E3C)
    val RAIZ_LUZ = Color(0xFFC79657)
    val RAIZ_OSC = Color(0xFF6B4222)
    val RAIZ_CAJON = Color(0xFF8A5A2E)
    /** El níquel del atril, del tintero y de los tiradores. */
    val NIQUEL = Color(0xFFC3C8CA)
    val NIQUEL_LUZ = Color(0xFFF2F4F4)
    val NIQUEL_OSC = Color(0xFF666E72)
    /** El galuchat del lomo: verde celadón con su grano. */
    val GALUCHAT = Color(0xFF86B29B)
    val GALUCHAT_LUZ = Color(0xFFC4DDCD)
    val GALUCHAT_OSC = Color(0xFF557F69)
    /** El cuero verde de la escribanía del escritorio y el ónix verde del tintero (el verde del mármol del mostrador). */
    val CUERO = Color(0xFF2B5848)
    val CUERO_OSC = Color(0xFF1B3B30)
    val ONIX = Color(0xFF3E7A64)
    val ONIX_VETA = Color(0xFFA6D0BC)
    /** El marfil de la cartela, la cáscara de huevo y su grieta, el papel de las páginas y su canto. */
    val MARFIL = Color(0xFFEFE6CF)
    val CASCARA = Color(0xFFEAE2CE)
    val GRIETA = Color(0xFF6F6655)
    val PAPEL = Color(0xFFF4ECD8)
    val CANTO = Color(0xFFDCCDAA)
    val RAYA = Color(0xFFB9A57E)
    /** Lo que se guarda entre las páginas: el telegrama, la tarjeta, el sobre de correo aéreo, el talón y el programa. */
    val TELEGRAMA = Color(0xFFF0DE9A)
    val TARJETA = Color(0xFFF8F4EA)
    val SOBRE = Color(0xFFEDEBE3)
    val AZUL = Color(0xFF3F6A9C)
    val ROJO = Color(0xFFB2362C)
    val TALON = Color(0xFFE4A79C)
    /** El jade y el granate de las cintas, la chapa de la llave y la alfombra; la tinta. */
    val JADE = Color(0xFF1F6B57)
    val GRANATE = Color(0xFF7A1E2A)
    val ALFOMBRA = Color(0xFF6A1A25)
    val TINTA = Color(0xFF16130E)
    /** El vidrio esmerilado del aplique (apagado) y el vidrio tallado del tintero. */
    val VIDRIO = Color(0xFFE5E3D2)
    val CRISTAL = Color(0xFFBFD2CF)

    /** Las luces: la pantalla encendida, su llama, el frío de la calle que entra por las puertas del vestíbulo y la noche. */
    val LLAMA = Color(0xFFFFC56E)
    val PANTALLA = Color(0xFFFFE6AE)
    val FRIO = Color(0xFFC4D6EE)
    /** La noche del vestíbulo: el negro azulado hondo del Ideario. */
    val NOCHE = Color(0xFF0A0D16)
    val SOMBRA = SOMBRA_MUEBLE
    val LUZ = LUZ_MUEBLE
}

/**
 * Dónde va cada cosa del rincón de la libreta de Art déco, en píxeles, para un lienzo de [w] por [h] y una libreta de [hojas]
 * páginas. Todo se mide en [U] (un dp del alto de diseño), así el rincón no se deforma si cambia el ancho: la libreta va al medio,
 * un poco a la izquierda; el aplique a su derecha, en la pared; el tintero a su izquierda (en un teléfono angosto se arriman).
 */
internal class SitioLibretaDeco(val w: Float, val h: Float, u: Float, hojas: Int) {
    val U = u * (h / (MuebleLibretaDeco.ALTO.value * u)).coerceIn(0.5f, 2f)
    val cx = w * 0.5f

    // ---------------------------------------------------------------- la pared y el escritorio

    /** La cornisa de laca de arriba (su alto) y el doble filete de oro debajo. */
    val cornisa = 12f * U
    /** La cubierta del escritorio: el borde de atrás (contra la pared), el de delante y el canto de latón. */
    val mesaFondo = 190f * U
    val mesaFrente = 203f * U
    val canto = 207f * U
    /** El frente del escritorio: los cajones, el zócalo escalonado y la alfombra. */
    val cajones = 233f * U
    val alfombra = 246f * U

    // ---------------------------------------------------------------- la libreta

    /** Cuánto engorda: de 0 (ninguna página) a 1 (240 o más); rápido al principio y cada vez más despacio. */
    val lleno = sqrt(hojas.coerceIn(0, 240) / 240f)
    /** El grueso de las páginas (de 5 a 28 dp) y adónde corre de la tapa de delante a la de atrás: arriba y a la derecha. */
    val g = (5f + 23f * lleno) * U
    val v = Offset(0.5f * g, -0.36f * g)
    /** La tapa de delante: un trapecio apenas más angosto arriba (está recostada en el atril). */
    val bw = 124f * U
    val bh = 150f * U
    val pie = 188f * U
    val nx = cx - 10f * U
    val izq = nx - (bw + v.x) / 2f
    val der = izq + bw
    val estrecho = 2.5f * U
    val bl = Offset(izq, pie)
    val br = Offset(der, pie)
    val tr = Offset(der - estrecho, pie - bh)
    val tl = Offset(izq + estrecho, pie - bh)
    /** La franja de galuchat de la izquierda (el lomo y la media encuadernación). */
    val galuchat = 15f * U

    /** Un punto de la tapa de delante, de 0 a 1 a lo ancho ([fx]) y a lo alto ([fy], 0 arriba). */
    fun enTapa(fx: Float, fy: Float): Offset {
        val l = tl.x + (bl.x - tl.x) * fy
        val r = tr.x + (br.x - tr.x) * fy
        return Offset(l + (r - l) * fx, tl.y + (bl.y - tl.y) * fy)
    }

    /** La caja de la tapa (sin el trapecio): para recortar y para la imagen guardada. */
    val cajaTapa = Rect(izq, pie - bh, der, pie)

    // ---------------------------------------------------------------- el atril

    /** Las alas escalonadas del respaldo (detrás, un poco más atrás que la tapa de atrás) y la peana de dos gradas. */
    val atras = Offset(v.x * 1.15f, v.y * 1.15f)
    val ala = 24f * U
    val peana = Rect(izq - 12f * U, pie - 1f * U, der + v.x + 12f * U, pie + 4f * U)
    val peanaBaja = Rect(izq - 20f * U, pie + 4f * U, der + v.x + 20f * U, pie + 9.5f * U)
    /** El listón de níquel donde apoya el pie de la libreta, por delante. */
    val liston = Rect(izq - 5f * U, pie - 7f * U, der + 5f * U, pie - 1.2f * U)

    // ---------------------------------------------------------------- lo que acompaña

    /** El aplique de la pared: el medio de la pantalla. */
    val aplique = Offset(minOf(der + v.x + 60f * U, w - 26f * U), 76f * U)
    /** La escribanía de ónix con el tintero y la estilográfica, a la izquierda (el medio de su peana, en la cubierta). */
    val tintero = Offset(maxOf(izq - 46f * U, 30f * U), 198f * U)
    /** El secante de balancín, a la derecha; la llave, delante, entre la libreta y el secante. */
    val secante = Offset(minOf(der + v.x + 42f * U, w - 24f * U), 198.5f * U)
    val llave = Offset(der + v.x * 0.5f + 8f * U, 201f * U)

    // ---------------------------------------------------------------- la luz

    /** De día: cuánta luz llega de arriba a la izquierda (de 0 a 1). */
    fun dia(p: Offset): Float = (1.15f - 0.5f * p.x / w - 0.75f * p.y / h).coerceIn(0f, 1f)

    /**
     * De noche: cuánto alumbra el aplique a [p], de 0 a 1. En la pared ([pared]), la media pantalla echa la luz hacia arriba y
     * hacia abajo más que a los lados: la mancha es más alta que ancha y se apaga antes; en lo que está delante, llega más lejos.
     */
    fun calido(p: Offset, pared: Boolean = false): Float {
        val dx = (p.x - aplique.x) / U; val dy = (p.y - aplique.y) / U
        return if (pared) (1.25f * exp(-sqrt(dx * dx + dy * dy * 0.38f) / 48f)).coerceAtMost(1f)
        else (1.3f * exp(-sqrt(dx * dx + dy * dy * 0.7f) / 78f)).coerceAtMost(1f)
    }

    /** El radio, en [U], de la mancha del aplique en la pared (más allá no llega nada). */
    val radioPared = 160f

    /**
     * De noche: cuánto llega del frío de la calle, que entra por las puertas de vidrio del vestíbulo, fuera del cuadro a la
     * izquierda. Un plano que mira a la izquierda ([mira]) lo recibe de lleno y desde más lejos; los demás, apenas.
     */
    fun frio(p: Offset, mira: Boolean = false): Float {
        val x = (p.x / U).coerceAtLeast(0f)
        return if (mira) 0.72f * exp(-x / 150f) else 0.3f * exp(-x / 95f)
    }
}

/**
 * El color de una cosa del rincón según la luz que le llega. De día: más clara y cálida arriba a la izquierda, virada a la sombra
 * con color abajo a la derecha. De noche: hundida en el negro azulado del Ideario lejos de todo, encendida en su propio color
 * virado a cálido junto al aplique, y virada a frío y un paso más clara del lado de la calle. Así la luz pinta cada plano con su
 * color, sin velos encima.
 */
internal class LuzLibretaDeco(val s: SitioLibretaDeco, val oscuro: Boolean) {
    private val P = PaletaLibretaDeco

    /** [piso]: cuánto de su color guarda en lo hondo (lo que no puede perderse de noche: la cartela, el oro cercano). */
    fun c(base: Color, p: Offset, pared: Boolean = false, mira: Boolean = false, piso: Float = 0f): Color {
        if (!oscuro) {
            val k = s.dia(p)
            return mezcla(mezcla(base, P.SOMBRA, 0.2f * (1f - k)), P.LUZ, 0.07f * k)
        }
        return noche(base, s.calido(p, pared), s.frio(p, mira), piso)
    }

    /** El color de noche con [kc] de aplique y [kf] de calle. */
    fun noche(base: Color, kc: Float, kf: Float, piso: Float = 0f): Color {
        var r = mezcla(mezcla(hondoLibretaDeco(base), base, piso), calidoLibretaDeco(base), kc.coerceIn(0f, 1f))
        if (kf > 0.004f) r = mezcla(r, frioLibretaDeco(base), (kf * (1f - 0.7f * kc)).coerceIn(0f, 1f))
        return r
    }

    /** La sombra que algo echa en lo de detrás o debajo: de día, violeta hondo; de noche, la noche del vestíbulo. */
    fun sombra(a: Float): Color = if (oscuro) P.NOCHE.copy(alpha = (a * 1.3f).coerceIn(0f, 1f)) else P.SOMBRA.copy(alpha = a.coerceIn(0f, 1f))

    /** El brillo de lo que mira a la luz en [p]: de día, crema; de noche, el reflejo de la pantalla, según lo que le llega. */
    fun brillo(p: Offset, a: Float): Color =
        if (!oscuro) P.LUZ.copy(alpha = (a * (0.45f + 0.55f * s.dia(p))).coerceIn(0f, 1f))
        else P.LLAMA.copy(alpha = (a * s.calido(p)).coerceIn(0f, 1f))

    /** El filo frío de un canto que mira a la izquierda (de noche, hacia la calle); de día, nada. */
    fun filoFrio(p: Offset, a: Float): Color =
        if (!oscuro) Color.Transparent else P.FRIO.copy(alpha = (a * s.frio(p, true)).coerceIn(0f, 1f))
}

/** Un color hundido en la noche del vestíbulo (lejos de toda luz), oscuro pero de su mismo tono. */
internal fun hondoLibretaDeco(c: Color): Color {
    val n = PaletaLibretaDeco.NOCHE
    return Color(c.red * 0.16f + n.red * 0.8f, c.green * 0.16f + n.green * 0.8f, c.blue * 0.16f + n.blue * 0.8f, c.alpha)
}

/** Un color bajo la pantalla del aplique: el mismo, un paso más claro y virado a cálido, sin matar el local. */
internal fun calidoLibretaDeco(c: Color): Color {
    val r = c.red + (1f - c.red) * 0.12f + 0.05f
    val g = c.green + (1f - c.green) * 0.07f
    val b = c.blue * 0.84f
    return mezcla(Color(r.coerceAtMost(1f), g.coerceAtMost(1f), b, c.alpha), PaletaLibretaDeco.LLAMA.copy(alpha = c.alpha), 0.08f)
}

/** Un color bajo el frío de la calle: el mismo, virado a frío y un paso más claro que la noche. */
internal fun frioLibretaDeco(c: Color): Color =
    Color((c.red * 0.4f + 0.08f).coerceAtMost(1f), (c.green * 0.48f + 0.12f).coerceAtMost(1f), (c.blue * 0.55f + 0.2f).coerceAtMost(1f), c.alpha)

/**
 * Rayas sueltas (cada par de [puntos], una raya) en un solo camino, para trazarlas en una sola operación: `drawPoints` de Compose
 * dibuja cada raya por separado.
 */
internal fun rayasLibretaDeco(puntos: List<Offset>): Path = Path().apply {
    var i = 0
    while (i + 1 < puntos.size) { moveTo(puntos[i].x, puntos[i].y); lineTo(puntos[i + 1].x, puntos[i + 1].y); i += 2 }
}

/** Puntos redondos de radio [r] en un solo camino (una sola operación al pintarlos). */
internal fun granoLibretaDeco(puntos: List<Offset>, r: Float): Path = Path().apply {
    puntos.forEach { addOval(Rect(it.x - r, it.y - r, it.x + r, it.y + r)) }
}

/**
 * Una sombra arrojada blanda y con color: [forma] corrida de a poco hasta [hasta], en [capas] pasos muy tenues que se suman junto a
 * lo que la echa (hasta la opacidad de [color]) y se apagan hacia fuera. Sin desenfoque en el Compose común, así el borde se
 * deshace en lugar de quedar duro o a bloques. Solo va en la imagen guardada del rincón (se pinta una vez).
 */
internal fun DrawScope.sombraBlandaLibretaDeco(forma: Path, hasta: Offset, color: Color, capas: Int) {
    val paso = color.copy(alpha = 1f - (1f - color.alpha).pow(1f / capas))
    for (k in 1..capas) {
        val f = k.toFloat() / capas
        translate(hasta.x * f, hasta.y * f) { drawPath(forma, paso) }
    }
}

/** Un polígono cerrado de pares x, y. */
internal fun poligonoLibretaDeco(vararg xy: Float): Path = Path().apply {
    moveTo(xy[0], xy[1])
    var i = 2
    while (i < xy.size) { lineTo(xy[i], xy[i + 1]); i += 2 }
    close()
}

/**
 * La libreta de momentos de Art déco: la «Libreta de laca», un carnet grueso de tapas de laca negra con el lomo de galuchat, el
 * sol de cáscara de huevo incrustada y la cartela de marfil con el nombre y la cuenta, de pie en su atril de laca y níquel, en el
 * escritorio del salón de escribir del mismo vestíbulo de hotel del Ideario (la pared de paneles de raíz con sus juntas de latón
 * y la cornisa de laca, la alfombra granate). Entre las páginas asoma lo que se guarda del día (telegramas, tarjetas, el sobre de
 * correo aéreo, talones), más cuantas más páginas; la cinta de seda cuelga por delante del listón. La acompañan la escribanía de
 * ónix con el tintero y la estilográfica, el secante de balancín, la llave de la habitación y el aplique de vidrio esmerilado.
 *
 * La luz: de día, de arriba a la izquierda, fuera del cuadro (la del Ideario), con la sombra con color abajo a la derecha. De
 * noche, el aplique de la derecha enciende la pared, la mitad derecha de la libreta y su cartela, el secante y la llave; del otro
 * lado, el frío de la calle por las puertas del vestíbulo pinta los planos que miran a la izquierda; lo demás, en el negro azulado
 * del Ideario.
 *
 * Cerrada, la libreta no cambia mientras no cambien el tamaño, el modo, las páginas, el nombre o la cuenta: el rincón con la
 * libreta sin su tapa (y la primera página debajo) se pinta una vez en una imagen por modo, y la tapa con su cartela escrita en
 * otra imagen chica; cada dibujo pega las dos y pone encima el listón y la cinta. Al abrirse, la tapa se estrecha hacia el lomo
 * y deja ver la primera página.
 */
internal object MuebleLibretaDeco {
    val ALTO: Dp = 256.dp

    /** Las imágenes de cada modo (0 claro, 1 oscuro): el rincón y la tapa, de qué son y dónde va la tapa. */
    private val claves = arrayOf("", "")
    private val rincones = arrayOfNulls<ImageBitmap>(2)
    private val tapas = arrayOfNulls<ImageBitmap>(2)
    private val origenes = arrayOfNulls<IntOffset>(2)
    private val sitios = arrayOfNulls<SitioLibretaDeco>(2)

    fun DrawScope.libreta(e: EstadoLibreta, medidor: TextMeasurer, oscuro: Boolean) {
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val i = if (oscuro) 1 else 0
        clipRect(0f, 0f, w, h) {
            val k = "${w.toInt()}:${h.toInt()}:$density:$fontScale:${e.hojas}:${e.nombre}:${e.cuenta}"
            if (rincones[i] == null || tapas[i] == null || claves[i] != k) {
                val s = SitioLibretaDeco(w, h, density, e.hojas)
                val l = LuzLibretaDeco(s, oscuro)
                val fondo = ImageBitmap(ceil(w).toInt().coerceAtLeast(1), ceil(h).toInt().coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(fondo), Size(fondo.width.toFloat(), fondo.height.toFloat())) {
                    with(RinconLibretaDeco) { detras(s, l) }
                    with(CarnetLibretaDeco) { detras(e, s, l) }
                    with(RinconLibretaDeco) { delante(s, l) }
                    granoMueble(Rect(0f, 0f, w, h), oscuro, 0.7f)
                }
                // La tapa de delante, en su imagen (con el canto del tablero, que sale arriba y a la derecha): desde el píxel entero
                // de su esquina (así se pega sin correrse).
                val o = IntOffset(floor(s.izq - 1f * s.U).toInt(), floor(s.pie - s.bh - 2.5f * s.U).toInt())
                val tam = IntSize(ceil(s.bw + 4.5f * s.U).toInt(), ceil(s.bh + 4f * s.U).toInt())
                val tapa = ImageBitmap(tam.width.coerceAtLeast(1), tam.height.coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(tapa), Size(tam.width.toFloat(), tam.height.toFloat())) {
                    with(CarnetLibretaDeco) { tapa(e, s, l, medidor, Offset(-o.x.toFloat(), -o.y.toFloat())) }
                }
                rincones[i] = fondo; tapas[i] = tapa; origenes[i] = o; claves[i] = k; sitios[i] = s
            }
            drawImage(rincones[i]!!)
            val s = sitios[i]!!
            val abre = e.abierto.coerceIn(0f, 1f)
            val queda = 1f - abre
            val o = origenes[i]!!
            if (queda > 0.02f) {
                scale(queda, 1f, Offset(s.izq, s.pie - s.bh / 2f)) {
                    drawImage(tapas[i]!!, Offset(o.x.toFloat(), o.y.toFloat()))
                    if (abre > 0f) drawPath(CarnetLibretaDeco.siluetaTapa(s), PaletaLibretaDeco.NOCHE.copy(alpha = 0.45f * abre))
                }
            }
            with(CarnetLibretaDeco) { delante(s, oscuro, e.hojas) }
        }
    }
}
