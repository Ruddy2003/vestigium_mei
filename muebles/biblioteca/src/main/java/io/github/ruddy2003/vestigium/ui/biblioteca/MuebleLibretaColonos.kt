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
//  Colonos: la libreta de momentos (el cuaderno del pueblo en el pupitre del registro)
// =====================================================================

/**
 * La paleta de la libreta de Colonos: la del almacén del Ideario (la cal de las tablas, el pino rescatado, las pinturas que les
 * quedan, la gaceta, la lata, el latón y el cordel), la lona azul marino y el cuero ladrillo del cuaderno, los papeles de sus
 * hojas, el campo de fuera y las luces.
 */
internal object PaletaLibretaColonos {
    /** La cal de las tablas de la pared, su sombra y la junta entre tabla y tabla. */
    val CAL = Color(0xFFE6DDC6)
    val CAL_OSC = Color(0xFFBDB096)
    val JUNTA = Color(0xFF7E6E54)
    /** El pino rescatado, su luz y su sombra; la madera vieja del listón y del piso; la rendija. */
    val PINO = Color(0xFFB08A5A)
    val PINO_LUZ = Color(0xFFCBA676)
    val PINO_OSC = Color(0xFF7A5A36)
    val TABLON = Color(0xFF574230)
    val RENDIJA = Color(0xFF2E2418)
    /** Las pinturas que les quedan a las tablas: ladrillo, azul marino, verde salvia y amarillo maíz. */
    val LADRILLO = Color(0xFF9E2B25)
    val MARINO = Color(0xFF3E4B60)
    val SALVIA = Color(0xFF7F9068)
    val MAIZ = Color(0xFFD9A93E)
    /** Los papeles: la gaceta, la estraza, el manila y el papel azul; la tinta de imprenta y la de escribir. */
    val GACETA = Color(0xFFEDE4CC)
    val ESTRAZA = Color(0xFFB99A6B)
    val MANILA = Color(0xFFDCC28C)
    val PAPEL_AZUL = Color(0xFFAFC0CC)
    val TINTA = Color(0xFF1E1A16)
    val TINTA_PLUMA = Color(0xFF22304A)
    /** El cuaderno: la lona azul marino de las tapas y el cuero ladrillo del lomo. */
    val LONA = Color(0xFF33425E)
    val CUERO = Color(0xFF8E3B27)
    /** La lata, su luz y su óxido; el latón; el hierro de los clavos; el cordel; el vidrio; el esmalte del quinqué. */
    val LATA = Color(0xFFA0A4A0)
    val LATA_LUZ = Color(0xFFD6DAD6)
    val OXIDO = Color(0xFF99562F)
    val LATON = Color(0xFFB89A50)
    val HIERRO = Color(0xFF45464A)
    val CUERDA = Color(0xFFC9A86A)
    val VIDRIO = Color(0xFFD8E6DF)
    val ESMALTE = Color(0xFF4A5868)
    /** Fuera: el cielo, el campo lejos y cerca, el camino, la hoja del árbol y la madera nueva del armazón. */
    val CIELO = Color(0xFFC9DBE4)
    val CIELO_BAJO = Color(0xFFEDE6CC)
    val CAMPO_LEJOS = Color(0xFF9DAE86)
    val CAMPO = Color(0xFFC0B56E)
    val CAMINO = Color(0xFFDCC59A)
    val HOJA = Color(0xFF6A8A4C)
    val MADERA_NUEVA = Color(0xFFE2C28E)
    /** Fuera, de noche: el cielo, el campo en plata y lo que se recorta. */
    val CIELO_NOCHE = Color(0xFF1C2A46)
    val CAMPO_NOCHE = Color(0xFF4E5E78)
    val RECORTE_NOCHE = Color(0xFF141C2C)

    /** Las luces: el sol, la sombra con color del día, la llama y su luz, la luna, el aire de la noche y su sombra. */
    val SOL = Color(0xFFFFF1D2)
    val SOMBRA = Color(0xFF4A3B5C)
    val LLAMA = Color(0xFFFFE7AE)
    val QUINQUE = Color(0xFFF2C46B)
    val LUNA = Color(0xFFC2D2F2)
    val AIRE = Color(0xFF111B2E)
    val SOMBRA_NOCHE = Color(0xFF060A14)
}

/**
 * Dónde va cada cosa del rincón de la libreta de Colonos, en píxeles, para un lienzo de [w] por [h] y un cuaderno de [hojas] hojas.
 * Todo se mide en [U] (un dp del alto de diseño). El pupitre se arrima a la derecha (deja sitio al quinqué y a la chapa) y el rincón
 * con la ventana queda a la izquierda; en un teléfono angosto la pared de la ventana se corta por el borde.
 */
internal class SitioLibretaColonos(val w: Float, val h: Float, u: Float, hojas: Int) {
    val U = u * (h / (MuebleLibretaColonos.ALTO.value * u)).coerceIn(0.5f, 2f)
    private val anchoU = w / U

    // ---------------------------------------------------------------- el pupitre y el rincón

    /** El pupitre: su ancho y sus bordes de delante. */
    val dw = (anchoU * 0.6f).coerceIn(176f, 240f) * U
    val xR = w - 40f * U
    val xL = xR - dw
    /** El rincón (donde la pared de la ventana se junta con la del fondo) y el pie de la pared del fondo. */
    val xc = minOf(anchoU * 0.17f, xL / U - 42f).coerceIn(20f, 70f) * U
    val suelo = 236f * U
    /** Adonde corre todo lo que se aleja (el ojo, un poco por encima del pupitre). */
    val vx = xL + dw * 0.4f
    val vy = 40f * U

    /** La altura, en [x], de una línea de la pared de la ventana que llega al rincón a la altura [y0]. */
    fun lateral(y0: Float, x: Float) = vy + (y0 - vy) * (x - vx) / (xc - vx)

    /** La ventana: su borde del lado del rincón y el de delante (puede quedar fuera del lienzo); arriba y el alféizar, en el rincón. */
    val ventanaFondo = xc - 6f * U
    val ventanaFrente = xc - 60f * U
    val ventanaArriba = 20f * U
    val ventanaAbajo = 120f * U

    /** El listón de madera vieja que cruza arriba. */
    val listonArriba = 6f * U
    val listonAbajo = 14f * U
    /** La chapa ondulada, a la derecha. */
    val chapa = xR - 8f * U

    /** La repisa de arriba del pupitre (su cara de arriba, su frente) y el tablero inclinado con su listón de tope. */
    val repisaArriba = 54f * U
    val repisaFrente = 59f * U
    val tableroAtras = 65f * U
    val topeArriba = 175f * U
    val topeFrente = 179f * U
    val canto = 186f * U
    val faldon = 190f * U
    val faldonPie = 220f * U
    val pataPie = 257f * U
    /** Cuánto se angosta lo de atrás del pupitre (contra la pared). */
    private val fuga = 0.93f

    /** El [x] de un punto del pupitre que está a [v] de fondo (0 atrás, contra la pared; 1 delante). */
    fun xEn(x: Float, v: Float) = vx + (x - vx) * (fuga + (1f - fuga) * v)

    /** Un punto del tablero inclinado: [a] de izquierda a derecha y [v] de atrás (0) al listón de tope (1). */
    fun tab(a: Float, v: Float): Offset = Offset(xEn(xL + dw * a, v), tableroAtras + (topeArriba - tableroAtras) * v)

    /** La repisa de arriba, de lado a lado (lo de atrás del tablero). */
    val repisaIzq = xEn(xL, 0f)
    val repisaDer = xEn(xR, 0f)

    // ---------------------------------------------------------------- el cuaderno

    /** Cuánto engorda: de 0 (ninguna hoja) a 1 (240 o más); rápido al principio y cada vez más despacio. */
    val lleno = sqrt(hojas.coerceIn(0, 240) / 240f)
    /** El grueso (de 4 a 26 dp) y adónde corre la tapa de delante respecto de la de atrás: arriba y un poco a la derecha. */
    val g = (4f + 22f * lleno) * U
    val gv = Offset(0.27f * g, -0.5f * g)
    /** Las cuatro esquinas del cuaderno apoyado (la tapa de atrás) y de la tapa de delante. */
    val apoyoAI = tab(0.08f, 0.06f)
    val apoyoAD = tab(0.84f, 0.06f)
    val apoyoBI = tab(0.08f, 1f)
    val apoyoBD = tab(0.84f, 1f)
    val tapaAI = apoyoAI + gv
    val tapaAD = apoyoAD + gv
    val tapaBI = apoyoBI + gv
    val tapaBD = apoyoBD + gv
    /** La caja de la tapa de delante (para su imagen) y su medio. */
    val tapa = Rect(minOf(tapaAI.x, tapaBI.x), tapaAI.y, maxOf(tapaAD.x, tapaBD.x), tapaBI.y)
    /** El ancho del cuero del lomo que se ve en la tapa y la etiqueta de gaceta con el nombre y la cuenta. */
    val cuero = (tapa.width * 0.13f).coerceIn(16f * U, 24f * U)
    val etiqueta: Rect = run {
        val ancho = (tapa.width * 0.56f).coerceIn(92f * U, 128f * U)
        val alto = (tapa.height * 0.5f).coerceIn(46f * U, 58f * U)
        val cx = (tapa.left + cuero + tapa.right) / 2f + 2f * U
        val cy = tapa.center.y - 3f * U
        Rect(cx - ancho / 2f, cy - alto / 2f, cx + ancho / 2f, cy + alto / 2f)
    }

    /** El borde izquierdo de la tapa de delante a la altura [y] (va un poco inclinado, como el pupitre). */
    fun tapaIzq(y: Float) = tapaAI.x + (tapaBI.x - tapaAI.x) * ((y - tapaAI.y) / (tapaBI.y - tapaAI.y))
    fun tapaDer(y: Float) = tapaAD.x + (tapaBD.x - tapaAD.x) * ((y - tapaAD.y) / (tapaBD.y - tapaAD.y))

    // ---------------------------------------------------------------- los objetos

    /** El quinqué, en la punta derecha de la repisa: dónde pisa y dónde arde la llama. */
    val quinque = Offset(repisaDer - 17f * U, 57f * U)
    val llama = Offset(quinque.x, 33f * U)
    /** El frasco de los lápices, en la punta izquierda de la repisa. */
    val frasco = Offset(repisaIzq + 16f * U, 57f * U)
    /** La gaceta clavada en la pared del fondo, entre el rincón y el pupitre (si cabe). */
    val gaceta: Rect? = run {
        val l = xc + 5f * U; val r = minOf(xL - 5f * U, l + 36f * U)
        if (r - l >= 26f * U) Rect(l, 84f * U, r, 84f * U + (r - l) * 1.32f) else null
    }
    /** La ristra de mazorcas, colgada del listón junto al rincón (si cabe). */
    val mazorcas: Offset? = if (xL - xc >= 30f * U) Offset(xc + 14f * U, listonAbajo) else null
    /** El fardo de gacetas viejas, entre las patas; la alcuza del petróleo, al pie, a la derecha. */
    val fardo = Rect(vx - 40f * U, 222f * U, vx + 36f * U, 247f * U)
    val alcuza = Offset(xR + 20f * U, 256f * U)

    // ---------------------------------------------------------------- la luz

    /** De día: cuánta luz de la ventana le llega a un punto (1 junto al rincón, menos hacia la derecha). */
    fun dia(p: Offset): Float = (1f - 0.75f * ((p.x - xc) / (w - xc).coerceAtLeast(1f))).coerceIn(0.2f, 1f)

    private fun suave(t: Float): Float { val c = t.coerceIn(0f, 1f); return c * c * (3f - 2f * c) }

    /**
     * La mancha que el sol (de día) o la luna (de noche) deja en la pared del fondo junto al rincón, con la forma de la ventana: un
     * paralelogramo que baja hacia la derecha, con la sombra blanda de los palillos. De 0 a 1.
     */
    fun mancha(p: Offset, noche: Boolean): Float {
        val x0 = xc + 2f * U
        val ancho = (if (noche) 58f else 74f) * U
        val f = (p.x - x0) / ancho
        if (f < -0.1f || f > 1.1f) return 0f
        val baja = (if (noche) 14f else 20f) * U
        val arriba = (if (noche) 118f else 92f) * U + baja * f
        val abajo = (if (noche) 214f else 206f) * U + baja * f
        val pen = (if (noche) 6f else 3.5f) * U
        val lados = suave(f * ancho / pen + 0.5f) * suave((1f - f) * ancho / pen + 0.5f)
        val vert = suave((p.y - arriba) / pen + 0.5f) * suave((abajo - p.y) / pen + 0.5f)
        // Los palillos: uno de arriba abajo y dos de lado a lado (su sombra blanda).
        val t = (p.y - arriba) / (abajo - arriba)
        val palo = 1f - 0.75f * (1f - suave(kotlin.math.abs(f - 0.48f) * ancho / (2.4f * U)))
        val trav = 1f - 0.7f * (1f - suave(minOf(kotlin.math.abs(t - 0.34f), kotlin.math.abs(t - 0.67f)) * (abajo - arriba) / (2.4f * U)))
        return lados * vert * palo * trav
    }

    /**
     * De día: el resplandor del sol de la ventana en lo de delante de la pared (la punta izquierda de la repisa y del tablero, el
     * lomo y la mitad izquierda del cuaderno): de 0 a 1, blando, sin borde.
     */
    fun resplandor(p: Offset): Float {
        val dx = (p.x - (xL + 8f * U)) / (70f * U)
        val dy = (p.y - 120f * U) / (90f * U)
        return exp(-(dx * dx + dy * dy)).coerceIn(0f, 1f)
    }

    /** De día: la sombra que el pupitre echa en la pared y en la chapa, a su derecha (la luz viene de la ventana). De 0 a 1. */
    fun sombraPupitre(p: Offset): Float {
        if (p.x < repisaDer - 2f * U || p.y < repisaArriba - 4f * U) return 0f
        val lejos = (p.x - repisaDer) / (26f * U)
        return (1f - suave(lejos)) * suave((p.y - repisaArriba + 4f * U) / (8f * U))
    }

    /**
     * Cuánto alumbra el quinqué un punto (de noche): cae con la distancia a la llama, sin borde; en la pared del fondo, más corto
     * (lo lejano se hunde en la noche); un poco menos hacia abajo, que la repisa y el tablero tapan.
     */
    fun calido(p: Offset, pared: Boolean = false): Float {
        val dx = (p.x - llama.x) / U
        val dy = (p.y - llama.y) / U * (if (p.y > llama.y) 0.8f else 1.1f)
        val d0 = if (pared) 78f else 104f
        val k = 1f / (1f + (dx * dx + dy * dy) / (d0 * d0))
        val bajo = if (pared && p.y > repisaArriba && p.x in repisaIzq..repisaDer) 0.55f else 1f
        return (k * bajo).coerceIn(0f, 1f)
    }

    /** Cuánta luna le llega a un punto (de noche): casi nada en todo el cuarto, algo cerca de la ventana; [mira] 1 si mira a la ventana. */
    fun luna(p: Offset, mira: Float = 0f): Float {
        val cerca = (1f - (p.x - xc) / (w * 0.6f)).coerceIn(0f, 1f)
        return (0.03f + 0.09f * cerca * cerca + 0.38f * mira * cerca).coerceIn(0f, 1f)
    }
}

/**
 * El color de una cosa del rincón según la luz que le llega. De día: la luz de la ventana, más clara junto al rincón y virada a
 * violeta hondo hacia la derecha; [ks] dice cuánto mira el plano a la ventana (1 de frente, más si mira arriba o a la izquierda,
 * menos si mira abajo). De noche: hundida en el azul marino del almacén lejos de todo, encendida en su propio color virado a cálido
 * junto al quinqué ([kl], cuánto mira el plano al quinqué) y virada a frío por la luna ([km], cuánto mira a la ventana). Así la luz
 * pinta cada plano con su color, sin velos encima.
 */
internal class LuzLibretaColonos(val s: SitioLibretaColonos, val oscuro: Boolean) {
    private val P = PaletaLibretaColonos

    fun c(base: Color, p: Offset, ks: Float = 1f, kl: Float = 1f, km: Float = 0f, pared: Boolean = false): Color {
        if (!oscuro) {
            val luz = (s.dia(p) * ks).coerceIn(0f, 1.3f)
            var r = mezcla(base, P.SOMBRA, (0.4f * (1f - luz)).coerceIn(0f, 0.5f))
            if (luz > 1f) r = mezcla(r, P.SOL, (luz - 1f) * 0.9f)
            if (pared) r = mezcla(r, P.SOMBRA, 0.26f * s.sombraPupitre(p))
            else if (ks > 0.95f) r = mezcla(r, P.SOL, (0.3f * s.resplandor(p) * (ks - 0.6f)).coerceIn(0f, 0.3f))
            return r
        }
        return noche(base, s.calido(p, pared) * kl, s.luna(p, km))
    }

    /** El color de noche con [kc] de quinqué y [kf] de luna. */
    fun noche(base: Color, kc: Float, kf: Float): Color {
        var r = mezcla(hondoColonos(base), calidoColonos(base), kc.coerceIn(0f, 1f))
        if (kf > 0.004f) r = mezcla(r, frioColonos(base), (kf * (1f - 0.7f * kc)).coerceIn(0f, 1f))
        return r
    }

    /** La sombra que algo echa en lo de detrás (de día, violeta hondo; de noche, el aire hondo). */
    fun sombra(a: Float): Color = (if (oscuro) P.SOMBRA_NOCHE else P.SOMBRA).copy(alpha = a.coerceIn(0f, 1f))

    /** El filo de luz de un canto en [p] que mira arriba: de día, el sol; de noche, el del quinqué si llega. */
    fun filo(p: Offset, a: Float): Color {
        if (!oscuro) return P.SOL.copy(alpha = (a * (0.45f + 0.55f * s.dia(p))).coerceIn(0f, 1f))
        return P.QUINQUE.copy(alpha = (a * s.calido(p)).coerceIn(0f, 1f))
    }

    /** El filo frío de un canto que mira a la ventana (de noche, la luna). */
    fun filoFrio(p: Offset, a: Float): Color =
        if (!oscuro) Color.Transparent else P.LUNA.copy(alpha = (a * (0.25f + 0.75f * s.luna(p, 1f))).coerceIn(0f, 1f))
}

/**
 * [r] con [k] del color propio de [c] (lo que lo hace rojo, amarillo o azul, sin su claridad): así la noche oscurece y enfría cada
 * cosa sin volverla gris.
 */
private fun conColorColonos(r: Color, c: Color, k: Float): Color {
    val y = 0.299f * c.red + 0.587f * c.green + 0.114f * c.blue
    return Color((r.red + k * (c.red - y)).coerceIn(0f, 1f), (r.green + k * (c.green - y)).coerceIn(0f, 1f), (r.blue + k * (c.blue - y)).coerceIn(0f, 1f), r.alpha)
}

/** Un color hundido en la noche del almacén (lejos de toda luz): azul marino hondo, con el suyo todavía a la vista. */
internal fun hondoColonos(c: Color): Color {
    val a = PaletaLibretaColonos.AIRE
    return conColorColonos(Color(c.red * 0.17f + a.red * 0.85f, c.green * 0.17f + a.green * 0.85f, c.blue * 0.17f + a.blue * 0.85f, c.alpha), c, 0.3f)
}

/** Un color bajo la llama del quinqué: el mismo, un paso más claro y virado a cálido, sin matar el suyo. */
internal fun calidoColonos(c: Color): Color {
    val r = c.red + (1f - c.red) * 0.1f; val g = c.green + (1f - c.green) * 0.1f; val b = c.blue + (1f - c.blue) * 0.1f
    return Color((r + 0.07f).coerceAtMost(1f), (g * 0.92f + 0.02f).coerceAtMost(1f), (b * 0.76f).coerceAtMost(1f), c.alpha)
}

/** Un color bajo la luna: el mismo, virado a frío y un paso más claro que la noche, sin perder el suyo. */
internal fun frioColonos(c: Color): Color =
    conColorColonos(Color((c.red * 0.4f + 0.08f).coerceAtMost(1f), (c.green * 0.48f + 0.12f).coerceAtMost(1f), (c.blue * 0.55f + 0.24f).coerceAtMost(1f), c.alpha), c, 0.35f)

/**
 * La libreta de momentos de Colonos: el «Cuaderno del pueblo», echado en el tablero inclinado del pupitre del registro, en la
 * tienda del mismo almacén general de El Remanso del Ideario (la otra punta: el rincón de la ventana de la calle). Las mismas
 * tablas encaladas con sus juntas y sus clavos, la misma chapa ondulada a la derecha, el mismo listón de madera vieja arriba, el
 * mismo piso de tablones. El cuaderno: tapas de lona azul marino, lomo de cuero ladrillo cosido de costado con cordel, cantoneras
 * de lata y hojas de todos los papeles que hubo a mano (gaceta, estraza, manila, un papel azul), que se ven en franjas por el pie;
 * entre ellas asoman recortes de gaceta. La etiqueta de gaceta con doble filete lleva el nombre y la cuenta. Del lomo sale el cordel
 * del lápiz de carpintero, que descansa en el listón de tope. En la repisa del pupitre, el frasco de los lápices con una pluma y el
 * quinqué de hojalata esmaltada; en la pared, la gaceta clavada y la ristra de mazorcas; al pie, el fardo de gacetas viejas y la
 * alcuza del petróleo. A la izquierda, la pared de la ventana en escorzo, con el campo, el camino, un árbol joven y el armazón de
 * una casa que se levanta.
 *
 * La luz: de día, el sol entra por la ventana y deja su mancha con la forma de los vidrios en la pared del fondo; lo demás se
 * apaga suave hacia la derecha, con las sombras violeta. De noche manda el quinqué, a la derecha: su luz en la pared, la chapa, la
 * mitad derecha del cuaderno y la etiqueta; la luna entra por la ventana con su mancha fría junto al rincón y deja un filo frío en
 * lo que mira hacia ella; lo demás, en el azul marino del Ideario, cada cosa en su color.
 *
 * Cerrada, la libreta no cambia mientras no cambien el tamaño, el modo, las hojas, el nombre o la cuenta: el rincón con el pupitre
 * y el cuaderno (sin la tapa de delante) se pinta una vez en una imagen por modo, y la tapa con su etiqueta escrita en otra imagen
 * chica; cada dibujo pega las dos. Al abrirse, la tapa se estrecha hacia el lomo y deja ver la última hoja escrita a pulso.
 */
internal object MuebleLibretaColonos {
    val ALTO: Dp = 264.dp

    /** Las imágenes de cada modo (0 claro, 1 oscuro): el rincón y la tapa, y de qué son. */
    private val claves = arrayOf("", "")
    private val rincones = arrayOfNulls<ImageBitmap>(2)
    private val tapas = arrayOfNulls<ImageBitmap>(2)
    private val origenes = arrayOfNulls<IntOffset>(2)

    fun DrawScope.libreta(e: EstadoLibreta, medidor: TextMeasurer, oscuro: Boolean) {
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val s = SitioLibretaColonos(w, h, density, e.hojas)
        val l = LuzLibretaColonos(s, oscuro)
        val i = if (oscuro) 1 else 0
        clipRect(0f, 0f, w, h) {
            val k = "${w.toInt()}:${h.toInt()}:$density:$fontScale:${e.hojas}:${e.nombre}:${e.cuenta}"
            if (rincones[i] == null || tapas[i] == null || claves[i] != k) {
                val fondo = ImageBitmap(ceil(w).toInt().coerceAtLeast(1), ceil(h).toInt().coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(fondo), Size(fondo.width.toFloat(), fondo.height.toFloat())) {
                    with(RinconLibretaColonos) { rincon(s, l) }
                    with(PupitreLibretaColonos) { pupitre(s, l) }
                    with(CuadernoLibretaColonos) { detras(e, s, l) }
                    with(PupitreLibretaColonos) { delante(s, l) }
                    granoMueble(Rect(0f, 0f, w, h), oscuro, 0.7f)
                }
                // La tapa de delante, en su imagen: desde el píxel entero de su esquina (así se pega sin correrse).
                val o = IntOffset(floor(s.tapa.left - 3f * s.U).toInt(), floor(s.tapa.top - 3f * s.U).toInt())
                val tam = IntSize(ceil(s.tapa.width + 8f * s.U).toInt(), ceil(s.tapa.height + 7f * s.U).toInt())
                val tapa = ImageBitmap(tam.width.coerceAtLeast(1), tam.height.coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(tapa), Size(tam.width.toFloat(), tam.height.toFloat())) {
                    with(CuadernoLibretaColonos) { tapa(e, s, l, medidor, Offset(-o.x.toFloat(), -o.y.toFloat())) }
                }
                rincones[i] = fondo; tapas[i] = tapa; origenes[i] = o; claves[i] = k
            }
            drawImage(rincones[i]!!)
            with(CuadernoLibretaColonos) { cerrar(tapas[i]!!, origenes[i]!!, e, s, l, e.abierto.coerceIn(0f, 1f)) }
        }
    }
}
