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
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.FILO_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.LUZ_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.SOMBRA_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.granoMueble
import kotlin.math.ceil
import kotlin.math.sqrt

/**
 * Los colores del rincón de la libreta de Egipto: los del Ideario (la cal, el zócalo ocre con su filete azul y rojo, la tierra y
 * la estera) y los de la mesa del escriba (la acacia, el papiro, el lino, el barro y el yeso de la tablilla).
 */
internal object PaletaLibretaEgipto {
    val CAL = Color(0xFFE9DCC0)
    val CAL_LUZ = Color(0xFFF6EDD8)
    val CAL_HONDA = Color(0xFFCDBB98)
    val ADOBE = Color(0xFF8E6A48)
    val OCRE = Color(0xFFC08D4A)
    val AZUL = Color(0xFF366F98)
    val ROJO = Color(0xFFA6452B)
    val NEGRO = Color(0xFF1E160C)
    val TIERRA = Color(0xFF9C7A4E)
    val JUNCO = Color(0xFFBCA25C)
    val ACACIA = Color(0xFFAE8556)
    val ACACIA_LUZ = Color(0xFFC9A270)
    val ACACIA_HONDA = Color(0xFF7A5A36)
    val PAPIRO = Color(0xFFE4D09C)
    val PAPIRO_LUZ = Color(0xFFF0E2B8)
    val PAPIRO_HONDO = Color(0xFFB79C62)
    val LINO = Color(0xFFE6DABA)
    val BARRO = Color(0xFF9C5A36)
    val YESO = Color(0xFFF5EAD0)
    val TINTA = Color(0xFF1C140C)
    val TINTA_ROJA = Color(0xFF9E2E18)
    /**
     * El violeta azulado de la noche del Ideario, que se mezcla en el papel y la pintura del índice y en el yeso de la tablilla (la
     * luz del cuarto de noche es `CUARTO`, en [LuzLibretaEgipto]); y la llama de la lámpara.
     */
    val NOCHE = Color(0xFF1B1730)
    val LLAMA = Color(0xFFFFC46A)
}

/**
 * Dónde va cada cosa del rincón de la libreta de Egipto, en píxeles, para un lienzo de [w] por [h] y un papiro de [hojas]
 * columnas. Todo se mide en [U] (un dp del alto de diseño): la mesa y el papiro van al medio y lo de los lados se corta por el
 * borde. La mesa baja se ve un poco desde arriba: [mesa] lleva un punto del tablero (en dp desde el medio, la hondura de 0
 * delante a 1 atrás y la altura sobre el tablero) a la pantalla.
 */
internal class SitioLibretaEgipto(val w: Float, val h: Float, u: Float, hojas: Int) {
    val U = u * (h / (MuebleLibretaEgipto.ALTO.value * u)).coerceIn(0.5f, 2f)
    val cx = w * 0.5f

    // ---------------------------------------------------------------- el muro

    /** La repisa corrida de acacia: su tabla de arriba (donde descansa lo de encima), su frente y su canto de abajo. */
    val repisa = 20f * U
    val repisaFrente = 23f * U
    val repisaBajo = 31f * U
    /** La banda de colores del zócalo (su borde de arriba), el zócalo ocre y la raya del suelo junto al muro (a los lados). */
    val banda = 78.5f * U
    val sueloMuro = 149f * U
    /** La altura del tablero sobre el suelo, en dp (el suelo es el tablero bajado tanto). */
    val bajo = -67f

    // ---------------------------------------------------------------- la mesa baja de acacia

    /** El tablero: su borde de atrás (contra el muro) y el de delante, y los anchos (en dp desde el medio, delante). */
    val atras = 98f
    val delante = 186f
    val medio = 156f
    /** El canto del tablero, el faldón (con su banda) y el pie de las patas de delante. */
    val canto = 193f * U
    val faldon = 209f * U
    val pies = 243f * U

    /**
     * Cuánto se estrecha lo de la mesa en un teléfono angosto, para que quepan sus patas: 1 desde unos 312 dp de lienzo; a 288 dp
     * (los 320 de la pantalla), un 8 % menos.
     */
    val angosto = ((w / 2f / U - 6f) / 150f).coerceIn(0.8f, 1f)

    /** Un punto del tablero: [xp] dp desde el medio (medidos delante), [t] de 0 (delante) a 1 (atrás), [z] dp sobre él. */
    fun mesa(xp: Float, t: Float, z: Float = 0f): Offset {
        val f = 1f - 0.1f * t
        return Offset(cx + xp * angosto * f * U, (delante - (delante - atras) * t - z * 0.85f * f) * U)
    }

    /** El contorno de un trozo del tablero, de [x0] a [x1] y de [t0] a [t1], a una altura [z]. */
    fun trozo(x0: Float, x1: Float, t0: Float, t1: Float, z: Float = 0f): Path = Path().apply {
        val a = mesa(x0, t0, z); val b = mesa(x1, t0, z); val c = mesa(x1, t1, z); val d = mesa(x0, t1, z)
        moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
    }

    // ---------------------------------------------------------------- el papiro

    /** Cuánto ha crecido: de 0 (ninguna columna) a 1 (300 o más); rápido al principio y cada vez más despacio. */
    val lleno = sqrt(hojas.coerceIn(0, 300) / 300f)
    /** El rollo de lo escrito (a la derecha, engorda) y el rollo en blanco (a la izquierda, adelgaza): su grueso y su borde de dentro. */
    val dR = 16f + 32f * lleno
    val dL = 30f - 8f * lleno
    val xR = 56f
    val xL = -112f
    /** Lo hondo de la hoja tendida: de delante a atrás (los rollos son igual de largos). */
    val tN = 0.17f
    val tF = 0.97f
    /** Las columnas escritas que se ven tendidas (las demás están en el rollo). */
    val columnas = hojas.coerceIn(0, 9)

    // ---------------------------------------------------------------- la lámpara y la tablilla

    /** La lámpara de barro en su pie, al fondo a la derecha del tablero: el pie, el cuenco y la llama. */
    val lampara = mesa(124f, 0.9f)
    /** El dp de la lámpara (es un poco más grande que el de lo demás: se ve mejor de día y su llama, de noche). */
    val uLampara = 1.25f * U
    val llama = Offset(lampara.x - 11.5f * uLampara, lampara.y - 29f * uLampara)
    /** La tablilla estucada con el nombre y la cuenta, colgada del rollo escrito por el canto de la mesa. */
    val tablilla = Rect(cx + 12f * U, 191f * U, cx + 132f * U, 239f * U)

    // ---------------------------------------------------------------- la luz

    private fun dist(a: Offset, b: Offset): Float {
        val dx = (a.x - b.x) / U; val dy = (a.y - b.y) / U
        return sqrt(dx * dx + dy * dy)
    }

    /** Cuánto alumbra la lámpara un punto (de noche): un charco ancho y blando, redondo. */
    fun k(p: Offset): Float = kDist(dist(p, llama))

    /** La luna (de noche) entra fría por la puerta de la izquierda: mucho a ese lado, casi nada al de la lámpara. */
    fun luna(p: Offset): Float {
        val xr = ((p.x - (cx - 190f * U)) / (380f * U)).coerceIn(0f, 1f)
        return ((1f - xr) * (1f - xr) * 0.9f + 0.1f) * (0.8f + 0.2f * (1f - (p.y / (250f * U)).coerceIn(0f, 1f)))
    }

    /**
     * El paño de luz de la puerta (fuera del cuadro, arriba a la izquierda) en el muro del fondo: sus lados derechos son las
     * jambas (de pie), arriba el dintel, caído hacia la derecha. De 0 (fuera) a 1 (dentro), con su penumbra.
     */
    fun puerta(p: Offset): Float {
        val x = (p.x - cx) / U; val y = p.y / U
        if (y > atras) return ((PUERTA_DER - 12f - (y - atras) * 0.3f - x) / 40f + 0.5f).coerceIn(0f, 1f)
        val arriba = PUERTA_ARRIBA + (x - PUERTA_IZQ) * PUERTA_CAIDA
        val a = ((PUERTA_DER - x) / 12f + 0.5f).coerceIn(0f, 1f)
        val b = ((y - arriba) / 12f + 0.5f).coerceIn(0f, 1f)
        return a * b
    }

    /** El contorno del paño de la puerta en el muro (crecido [e] dp: la penumbra), hasta [abajo]. */
    fun pano(e: Float, abajo: Float): Path = Path().apply {
        val x0 = PUERTA_IZQ - 80f
        val xd = PUERTA_DER + e
        fun arriba(x: Float) = (PUERTA_ARRIBA - e + (x - PUERTA_IZQ) * PUERTA_CAIDA) * U
        moveTo(cx + x0 * U, arriba(x0)); lineTo(cx + xd * U, arriba(xd)); lineTo(cx + xd * U, abajo); lineTo(cx + x0 * U, abajo); close()
    }

    companion object {
        /** La jamba derecha del paño (en dp desde el medio), su dintel y cuánto cae hacia la derecha. */
        const val PUERTA_IZQ = -200f
        const val PUERTA_DER = -78f
        const val PUERTA_ARRIBA = 8f
        const val PUERTA_CAIDA = 0.34f

        /** El charco de la lámpara a [d] dp de la llama: lleno hasta [LLENO] dp, se apaga blando y llega a nada a [ALCANCE]. */
        fun kDist(d: Float): Float {
            val x = ((ALCANCE - d) / (ALCANCE - LLENO)).coerceIn(0f, 1f)
            return x * x * (3f - 2f * x)
        }
        const val ALCANCE = 280f
        const val LLENO = 50f
    }
}

/**
 * La luz del rincón de la libreta de Egipto, la del Ideario: de día, el sol que entra por la puerta de fuera del cuadro, arriba a
 * la izquierda (la cal se aclara blanda a ese lado; las sombras, violeta pardas, caen a la derecha); de noche, la lámpara de barro
 * del fondo de la mesa, con su charco (lo que cae lejos se hunde en el violeta azulado del cuarto), y la luna, que entra fría por
 * la misma puerta y enfría el lado izquierdo.
 */
internal class LuzLibretaEgipto(val oscuro: Boolean, val s: SitioLibretaEgipto) {
    /** Cuánto le llega de la lámpara a [p] (solo de noche). */
    fun k(p: Offset): Float = if (oscuro) s.k(p) else 0f

    /**
     * El color de [col] en [p]: de día, apenas más hondo hacia la derecha y hacia abajo (lejos de la puerta) y, en el paño de la
     * puerta, al sol; de noche, con la luz que le llega ([noche]: la del cuarto, la de la luna por la izquierda y la de la lámpara,
     * que multiplican su color). [sol] es cuánto mira la cara a la puerta (1, de cara, arriba a la izquierda; 0, de espaldas) y [vela], cuánto
     * mira a la lámpara: así cada cara de un bulto tiene su valor. Con [pano] en falso, sin el paño (los planos grandes lo
     * reciben aparte, con su borde).
     */
    fun c(col: Color, p: Offset, sol: Float = 1f, vela: Float = 1f, pano: Boolean = true): Color {
        if (!oscuro) {
            val xr = ((p.x - (s.cx - 190f * s.U)) / (380f * s.U)).coerceIn(0f, 1f)
            val yr = (p.y / (250f * s.U)).coerceIn(0f, 1f)
            val base = mezcla(col, SOMBRA_MUEBLE, 0.02f + 0.11f * xr + 0.06f * yr + 0.3f * (1f - sol))
            val pu = if (pano) s.puerta(p) * sol else 0f
            return if (pu > 0.01f) mezcla(base, alSol(col), SOL * pu) else base
        }
        val kk = s.k(p) * vela
        val lu = (LUNA_CUARTO * s.luna(p) + (if (pano) LUNA * s.puerta(p) else 0f)) * sol
        return noche(col, kk, lu, sol)
    }

    /** Lo pálido que se lee (el canto de la hoja): de noche se apaga menos. */
    fun claro(col: Color, p: Offset, sol: Float = 1f, vela: Float = 1f): Color {
        if (!oscuro) return c(col, p, sol, vela)
        val kk = s.k(p) * vela
        return noche(col, 0.3f + 0.7f * kk, LUNA_CUARTO * s.luna(p) * sol, sol, kk)
    }

    /**
     * De noche, [col] con la luz que le llega: donde no alumbra la lámpara, la del cuarto (violeta; algo menos en las caras de
     * espaldas a la puerta, según [sol]) y [lu] de luna fría; donde alumbra ([kk]), la suya, casi blanca de cerca y más roja al
     * apagarse ([tinte]: cuánto alumbra donde se toma su color). La luz multiplica el color, así cada cosa guarda el suyo (el
     * papiro, crema; la acacia, madera) aunque se hunda en la noche.
     */
    fun noche(col: Color, kk: Float, lu: Float, sol: Float = 1f, tinte: Float = kk): Color {
        val a = 0.75f + 0.25f * sol
        val t = tinte.coerceIn(0f, 1f)
        val q = kk.coerceIn(0f, 1f)
        fun canal(v: Float, i: Int) =
            (v * ((CUARTO[i] * a + LUNA_LUZ[i] * lu) * (1f - q) + (LEJOS[i] + (CERCA[i] - LEJOS[i]) * t) * q)).coerceIn(0f, 1f)
        return Color(canal(col.red, 0), canal(col.green, 1), canal(col.blue, 2), col.alpha)
    }

    /** La sombra con color: de día, el violeta de los muebles; de noche, el azul hondo del cuarto. */
    fun sombra(a: Float): Color =
        if (oscuro) SOMBRA_NOCHE.copy(alpha = (a * 1.15f).coerceIn(0f, 1f)) else SOMBRA_MUEBLE.copy(alpha = a.coerceIn(0f, 1f))

    /** La luz en los cantos que miran a la puerta (de día) o a la lámpara (de noche, según cuánto le llega). */
    fun filo(a: Float, p: Offset): Color =
        if (!oscuro) LUZ_MUEBLE.copy(alpha = a.coerceIn(0f, 1f)) else FILO_MUEBLE.copy(alpha = (a * 1.1f * s.k(p)).coerceIn(0f, 1f))

    /** El filo frío de la luna en los cantos que miran a la puerta (de noche). */
    fun frio(a: Float, p: Offset): Color =
        if (!oscuro) Color.Transparent else LUNA_FILO.copy(alpha = (a * (0.35f + 0.65f * s.luna(p)) * (1f - s.k(p))).coerceIn(0f, 1f))

    /**
     * Un pincel horizontal para un plano ancho que mira a [sol] y [vela], de [x0] a [x1] a la altura [y]: el color de cada punto
     * con su luz, sin el charco de la lámpara (que [charco] pone encima) ni el paño (que va aparte).
     */
    fun plano(col: Color, x0: Float, x1: Float, y: Float, sol: Float = 1f, vela: Float = 1f, pano: Boolean = false): Brush {
        val n = 7
        val cs = List(n) { i -> val x = x0 + (x1 - x0) * i / (n - 1); c(col, Offset(x, y), sol, if (oscuro) 0f else vela, pano) }
        return Brush.horizontalGradient(cs, x0, x1)
    }

    /**
     * El charco de la lámpara en un plano de [col] (de noche), encima del plano sin ella: en cada parada, el color a plena luz
     * con el tinte de esa distancia, tan opaco como alumbra; así queda igual que [c] punto por punto.
     */
    fun charco(col: Color, sol: Float = 1f, vela: Float = 1f): Brush {
        val paradas = PARADAS.map { f ->
            val k = (SitioLibretaEgipto.kDist(f * SitioLibretaEgipto.ALCANCE) * vela).coerceIn(0f, 1f)
            f to noche(col, 1f, 0f, sol, k).copy(alpha = k)
        }
        return Brush.radialGradient(*paradas.toTypedArray(), center = s.llama, radius = SitioLibretaEgipto.ALCANCE * s.U)
    }

    /** Un color al sol: más claro sin perder su color (el ocre se enciende, no se vuelve rosa). */
    fun alSol(c: Color): Color =
        Color((c.red * 1.1f + 0.06f).coerceAtMost(1f), (c.green * 1.08f + 0.045f).coerceAtMost(1f), (c.blue * 1.0f + 0.025f).coerceAtMost(1f), c.alpha)

    companion object {
        /** Cuánto pinta el paño de la puerta: el sol de día y la luna de noche. */
        const val SOL = 0.6f
        const val LUNA = 0.32f
        /** La luna que llena el cuarto por la izquierda, sin el paño. */
        const val LUNA_CUARTO = 0.9f
        val NOCHE = PaletaLibretaEgipto.NOCHE
        val LLAMA = PaletaLibretaEgipto.LLAMA
        /** La luz de noche, por canal (rojo, verde, azul): la del cuarto, la de la luna, la de la lámpara de cerca y al apagarse. */
        private val CUARTO = floatArrayOf(0.20f, 0.19f, 0.30f)
        private val LUNA_LUZ = floatArrayOf(0.02f, 0.06f, 0.24f)
        private val CERCA = floatArrayOf(0.96f, 0.89f, 0.78f)
        private val LEJOS = floatArrayOf(0.96f, 0.72f, 0.50f)
        val SOMBRA_NOCHE = Color(0xFF140E30)
        val LUNA_FILO = Color(0xFFB4C2E8)
        private val PARADAS = listOf(0f, 0.1f, 0.18f, 0.26f, 0.34f, 0.42f, 0.5f, 0.58f, 0.66f, 0.74f, 0.82f, 0.9f, 1f)
    }
}

/**
 * Pinta un plano ancho con su luz: el pincel de [LuzLibretaEgipto.plano] y, de noche, el charco de la lámpara encima, recortado a
 * [forma].
 */
internal fun DrawScope.planoEgipto(l: LuzLibretaEgipto, forma: Path, col: Color, caja: Rect, sol: Float = 1f, vela: Float = 1f, pano: Boolean = false) {
    drawPath(forma, l.plano(col, caja.left, caja.right, caja.center.y, sol, vela, pano))
    if (l.oscuro && vela > 0.01f) drawPath(forma, l.charco(col, sol, vela))
}

/** Lo mismo para un rectángulo. */
internal fun DrawScope.planoEgipto(l: LuzLibretaEgipto, r: Rect, col: Color, sol: Float = 1f, vela: Float = 1f) {
    drawRect(l.plano(col, r.left, r.right, r.center.y, sol, vela), r.topLeft, r.size)
    if (l.oscuro && vela > 0.01f) drawRect(l.charco(col, sol, vela), r.topLeft, r.size)
}

/**
 * Un color bajo la luna: el mismo, virado a frío y un paso más claro que la noche. Guarda la distancia entre los colores (la cal
 * queda gris azulada clara, el ocre malva pardo, el papiro gris verdoso) para que la luna pinte cada cosa con su color.
 * Sin uso desde la primera vuelta de la libreta: solo lo llama la rama de noche de `RinconLibretaEgipto.enPano`, y de noche el
 * paño de la puerta ya no se pinta (la luna va en [LuzLibretaEgipto.noche]).
 */
internal fun lunaLibretaEgipto(c: Color): Color =
    Color((c.red * 0.32f + 0.05f).coerceAtMost(1f), (c.green * 0.38f + 0.08f).coerceAtMost(1f), (c.blue * 0.5f + 0.2f).coerceAtMost(1f), c.alpha)

/**
 * La libreta de momentos de Egipto: el «Papiro del escriba», abierto en la mesa baja de acacia de otro rincón de la Casa de la
 * Vida del Ideario: a la derecha, el rollo de lo escrito, que engorda con las columnas (su canto en espiral mira a quien lo ve);
 * en medio, la hoja tendida con las últimas columnas a tinta negra y sus rúbricas rojas (pautas y trazos sin forma de signo); a
 * la izquierda, el rollo en blanco, que adelgaza. El nombre y la cuenta van en la tablilla estucada de escriba atada con un
 * cordel al rollo escrito, que cuelga por el canto de la mesa. En la mesa, la paleta con sus dos pastillas y sus cálamos y, al
 * fondo, la lámpara de barro en su pie; bajo la mesa, la caja de juncos con papiros en blanco; arriba, la repisa corrida con dos
 * rollos en sus fundas de lino, una tinaja pintada y un cesto; el muro de cal con su zócalo ocre y su filete azul y rojo.
 *
 * La luz: de día, el sol de la puerta (fuera del cuadro, arriba a la izquierda) deja su paño en la cal y aclara la mitad
 * izquierda; las sombras caen a la derecha. De noche arde la lámpara (su charco en la cal, el rollo escrito, la hoja, la tablilla
 * y el canto de ese lado) y entra la luna fría por la misma puerta, a la izquierda; lo lejano se hunde en el violeta del cuarto.
 *
 * Cerrada, la libreta no cambia mientras no cambien el tamaño, el modo, las columnas, el nombre o la cuenta: todo, salvo el rollo
 * en blanco, se pinta una vez en una imagen por modo; cada dibujo es esa imagen y el rollo en blanco encima (al abrirse rueda a
 * la izquierda y tiende más hoja).
 */
internal object MuebleLibretaEgipto {
    val ALTO: Dp = 250.dp

    /** La imagen de cada modo (0 claro, 1 oscuro) y de qué es. */
    private val claves = arrayOf("", "")
    private val imagenes = arrayOfNulls<ImageBitmap>(2)

    fun DrawScope.libreta(e: EstadoLibreta, medidor: TextMeasurer, oscuro: Boolean) {
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val i = if (oscuro) 1 else 0
        clipRect(0f, 0f, w, h) {
            val k = "${w.toInt()}:${h.toInt()}:$density:$fontScale:${e.hojas}:${e.nombre}:${e.cuenta}"
            val s = SitioLibretaEgipto(w, h, density, e.hojas)
            val l = LuzLibretaEgipto(oscuro, s)
            var img = imagenes[i]
            if (img == null || claves[i] != k) {
                val nueva = ImageBitmap(ceil(w).toInt().coerceAtLeast(1), ceil(h).toInt().coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(nueva), Size(nueva.width.toFloat(), nueva.height.toFloat())) {
                    with(RinconLibretaEgipto) { muro(s, l); repisa(s, l); mesa(s, l) }
                    with(PapiroLibretaEgipto) { hoja(s, l, s.xL - s.dL / 2f); rolloEscrito(s, l); paleta(s, l) }
                    with(RinconLibretaEgipto) { lampara(s, l) }
                    with(PapiroLibretaEgipto) { tablilla(e, s, l, medidor) }
                    granoMueble(Rect(0f, 0f, w, h), oscuro, 0.7f)
                }
                imagenes[i] = nueva; claves[i] = k; img = nueva
            }
            drawImage(img)
            with(PapiroLibretaEgipto) { rolloBlanco(s, l, e.abierto.coerceIn(0f, 1f)) }
        }
    }
}
