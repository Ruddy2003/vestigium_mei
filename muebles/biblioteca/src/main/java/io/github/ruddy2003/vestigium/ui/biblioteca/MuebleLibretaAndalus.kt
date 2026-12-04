package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.LLAMA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.NOCHE
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.FILO_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.LUZ_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.SOMBRA_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.granoMueble
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.sqrt

/**
 * Dónde va cada cosa del rincón de la libreta de Al-Ándalus, en píxeles, para un lienzo de [w] por [h] y un manuscrito de
 * [hojas] folios. Todo se mide en [U] (un dp del alto de diseño), así el rincón no se deforma si cambia el ancho: la mesa y el
 * códice van al medio y lo de los lados se corta por el borde (lo que no cabe se arrima o no sale).
 */
internal class SitioLibretaAndalus(val w: Float, val h: Float, u: Float, hojas: Int) {
    val U = u * (h / (MuebleLibretaAndalus.ALTO.value * u)).coerceIn(0.5f, 2f)
    val cx = w * 0.5f

    // ---------------------------------------------------------------- el muro y la mesa

    /** La vara de las madejas, de lado a lado, arriba; las madejas cuelgan de ella. */
    val vara = 19f * U
    /** El zócalo de almagra: su borde de arriba y el pie de la banda del lazo blanco. */
    val zocalo = 120f * U
    val banda = 137f * U
    /** La mesa baja de cedro: donde el tablero toca el muro, su borde de delante, el pie del canto y el del faldón. */
    val mesa = 192f * U
    val frente = 207f * U
    val canto = 215f * U
    val faldon = 241f * U
    /** El suelo de ladrillo, bajo la mesa, y los extremos de la mesa (con anchos de teléfono quedan fuera del cuadro). */
    val suelo = 256f * U
    val mesaIzq = cx - 178f * U
    val mesaDer = cx + 178f * U
    val pata = 15f * U

    // ---------------------------------------------------------------- el códice

    /** Cuánto engorda: de 0 (ningún folio) a 1 (240 o más); rápido al principio y cada vez más despacio. */
    val lleno = sqrt(hojas.coerceIn(0, 240) / 240f)
    /**
     * El grueso del manuscrito (de 6 a 26 dp) y adónde corre de la tapa de delante a la de atrás: arriba y a la derecha (se mira
     * un poco desde la derecha y desde arriba: se ven la cabeza con las hojas y el canto, tapado por la solapa).
     */
    val g = (6f + 20f * lleno) * U
    val v = Offset(0.62f * g, -0.36f * g)
    /** La tapa de delante, de pie en el listón del atril y recostada: arriba se estrecha [escorzo] por cada lado. */
    val bw = 118f * U
    val bh = 150f * U
    val tapa = Rect(cx - 62f * U, 196f * U - bh, cx - 62f * U + bw, 196f * U)
    val escorzo = 2.4f * U

    /** Un punto de la tapa en fracciones de su ancho y su alto (la tapa es un trapecio: arriba, más angosta). */
    fun enTapa(fx: Float, fy: Float): Offset {
        val e = escorzo * (1f - fy)
        return Offset(tapa.left + e + (tapa.width - 2f * e) * fx, tapa.top + tapa.height * fy)
    }

    // ---------------------------------------------------------------- el atril de cedro

    /** La tabla inclinada del atril, detrás del códice (más baja que él), y el listón de delante donde descansa. */
    val tabla = Rect(tapa.left - 13f * U, tapa.top + 58f * U, tapa.right + v.x + 11f * U, 199f * U)
    val liston = Rect(tabla.left - 5f * U, 190f * U, tabla.right + 5f * U, 201f * U)

    // ---------------------------------------------------------------- el candil y lo de la mesa

    /** El candil de loza melada, a la derecha: el medio de su base en el tablero; la piquera mira al códice. */
    val candil = Offset(minOf(cx + 118f * U, w - 24f * U), 204f * U)
    val llama = Offset(candil.x - 31f * U, 183f * U)
    /** El tintero de verde y manganeso con sus cálamos, a la derecha del candil (solo si cabe). */
    val tintero = Offset(cx + 156f * U, 203.5f * U)
    val hayTintero = tintero.x + 16f * U < w
    /** La lanzadera con su canilla de seda, a la izquierda, con el cabo que cuelga por el canto. */
    val lanzadera = Offset(maxOf(cx - 116f * U, 34f * U), 200.5f * U)
    /** Las madejas: dos a la izquierda (en la luz de la celosía) y dos a la derecha (hacia el candil, si caben). */
    val madejas = listOf(
        Offset(maxOf(cx - 158f * U, 15f * U), vara), Offset(maxOf(cx - 128f * U, 45f * U), vara),
        Offset(cx + 150f * U, vara), Offset(cx + 176f * U, vara),
    )

    // ---------------------------------------------------------------- la luz del candil

    private fun dist(a: Offset, b: Offset, fx: Float = 1f, fy: Float = 1f): Float {
        val dx = (a.x - b.x) / U * fx; val dy = (a.y - b.y) / U * fy
        return sqrt(dx * dx + dy * dy)
    }

    /** Cuánto alumbra el candil un punto (de noche): un charco ancho y blando, redondo (así el muro y las cosas casan). */
    fun k(p: Offset): Float = (1.55f * exp(-dist(p, llama, 0.95f, 0.95f) / 74f)).coerceAtMost(1f)

    /** Las esquinas de la tapa de delante (arriba a la izquierda, arriba a la derecha, abajo a la derecha, abajo a la izquierda). */
    val esqTI get() = Offset(tapa.left + escorzo, tapa.top)
    val esqTD get() = Offset(tapa.right - escorzo, tapa.top)
    val esqBD get() = Offset(tapa.right, tapa.bottom)
    val esqBI get() = Offset(tapa.left, tapa.bottom)

    /** El contorno de todo el códice (la tapa, la cabeza y el canto con la solapa), para su sombra. */
    fun silueta(): Path = Path().apply {
        val a = esqTI; val b = esqTD; val c = esqBD; val d = esqBI
        moveTo(d.x, d.y); lineTo(a.x, a.y); lineTo(a.x + v.x, a.y + v.y); lineTo(b.x + v.x, b.y + v.y)
        lineTo(c.x + v.x, c.y + v.y); lineTo(c.x, c.y); close()
    }

    // ---------------------------------------------------------------- el paño de la celosía

    /**
     * La celosía está en el muro de la izquierda, fuera del cuadro y alta. Su luz (el sol de día, la luna de noche) deja en el muro
     * del fondo un paño con la forma del vano (las jambas, derechas; el arco de herradura y el alféizar, caídos hacia la derecha con
     * la pendiente de la luz) partido por la trama de rombos. Aquí está en coordenadas del muro; en lo que está más cerca de la
     * celosía que el muro se corre hacia ella ([enPlano]).
     */
    private val pX0 = cx - 205f * U
    private val pX1 = cx - 12f * U
    private val pArriba = 32f * U
    private val pAbajo = 178f * U

    private fun caida(x: Float) = (x - pX0) * CAIDA

    /** El vano encogido [e] por cada lado (con [e] negativo, crecido: la penumbra). */
    private fun vano(e: Float): Path {
        val x0 = pX0 + e; val x1 = pX1 - e
        val an = x1 - x0
        val r = an / 2f / 0.906f
        val cy = pArriba + e + r
        val p = Path()
        // El arco de herradura, recto, y después cizallado: cada punto baja con la pendiente de la luz.
        val pasos = 26
        p.moveTo(x0, pAbajo - e + caida(x0))
        p.lineTo(x0, cy + r * 0.423f + caida(x0))
        for (s in 0..pasos) {
            val a = Math.toRadians(155.0 + 230.0 * s / pasos)
            val x = (pX0 + pX1) / 2f + r * kotlin.math.cos(a).toFloat()
            val y = cy + r * kotlin.math.sin(a).toFloat()
            p.lineTo(x, y + caida(x))
        }
        p.lineTo(x1, pAbajo - e + caida(x1))
        p.close()
        return p
    }

    /** La trama de la celosía: dos haces de barrotes en rombo, de [grueso], cizallados con el vano. */
    private fun barrotes(grueso: Float): Path {
        val p = Path()
        val paso = 11.5f * U
        val alto = pAbajo + 80f * U
        val inc = 1.25f
        var x = pX0 - alto / inc
        while (x < pX1 + 10f * U) {
            for (sig in listOf(1f, -1f)) {
                val xa = x; val xb = x + alto / inc
                val ya = if (sig > 0) 0f else alto; val yb = if (sig > 0) alto else 0f
                val q = listOf(Offset(xa - grueso, ya), Offset(xa + grueso, ya), Offset(xb + grueso, yb), Offset(xb - grueso, yb))
                p.moveTo(q[0].x, q[0].y + caida(q[0].x)); for (j in 1..3) p.lineTo(q[j].x, q[j].y + caida(q[j].x)); p.close()
            }
            x += paso
        }
        return p
    }

    /**
     * Los huecos de la celosía en el muro: el vano menos los barrotes; con [e] y [grueso], la penumbra o el paño entero. Restar
     * los barrotes cuesta: se guardan por tamaño (no cambian con el modo ni con los folios).
     */
    fun pano(paso: Int): Path = HUECOS.getOrPut("$w:$h:$U:$paso") {
        if (HUECOS.size >= 8) HUECOS.clear()
        val (e, gr) = PASOS[paso]
        Path.combine(PathOperation.Difference, vano(e * U), barrotes(gr * U))
    }

    /** El paño en un plano [cerca] dp más cerca de la celosía que el muro (de pie y de cara a quien mira), con su regla de relleno. */
    fun enPlano(paso: Int, cerca: Float): Path = pano(paso).let { o -> Path().apply { fillType = o.fillType; addPath(o, Offset(-cerca * U, -cerca * CAIDA * U)) } }

    companion object {
        private val HUECOS = HashMap<String, Path>()
        /** La pendiente de la luz de la celosía: el arco, el alféizar y los barrotes caen así hacia la derecha. */
        const val CAIDA = 0.36f
        /** La penumbra (la celosía está lejos): un paso a medias, crecido y de barrotes finos, y el paño entero. */
        val PASOS = listOf(-1.6f to 0.55f, 1.1f to 1.55f)
        val FUERZA_PASOS = floatArrayOf(0.45f, 1f)
        /**
         * Cuánto más cerca de la celosía que el muro está cada cosa, en dp: la madeja y la tabla del atril. (En el códice y en la
         * mesa la luz no lleva trama: es un resplandor blando, por planos.)
         */
        const val EN_MADEJA = 9f
        const val EN_TABLA = 7f
    }
}

/**
 * La luz del rincón de la libreta de Al-Ándalus, la del Ideario y la biblioteca: de día, la de la celosía de arriba a la
 * izquierda (fuera del cuadro), que alumbra parejo y deja su paño de sol; de noche, el candil de piquera de la mesa, con su charco
 * (lo que cae lejos se hunde en el azul hondo del cuarto), y la luna, que entra por la misma celosía y pinta su paño.
 */
internal class LuzLibretaAndalus(val oscuro: Boolean, val s: SitioLibretaAndalus) {
    /** Cuánto le llega del candil a [p] (solo de noche). */
    fun k(p: Offset): Float = if (oscuro) s.k(p) else 0f

    /**
     * El color de [col] en [p], fuera del paño: de día, apenas más hondo hacia la derecha y hacia abajo (lejos de la celosía); de
     * noche, según el candil: cerca, su mismo color calentado; lejos, hundido en el azul de la noche. [sol] es cuánto mira la cara
     * a la luz de la celosía (1, de cara, arriba a la izquierda; 0, de espaldas) y [vela], cuánto mira al candil: así cada cara
     * de un bulto tiene su valor.
     */
    fun c(col: Color, p: Offset, sol: Float = 1f, vela: Float = 1f): Color {
        if (!oscuro) {
            val xr = ((p.x - (s.cx - 190f * s.U)) / (380f * s.U)).coerceIn(0f, 1f)
            val yr = (p.y / (266f * s.U)).coerceIn(0f, 1f)
            return mezcla(col, SOMBRA_MUEBLE, 0.03f + 0.1f * xr + 0.06f * yr + 0.26f * (1f - sol))
        }
        val kk = s.k(p) * vela
        return mezcla(mezcla(col, NOCHE, 0.86f - 0.76f * kk + 0.06f * (1f - sol)), LLAMA, 0.26f * kk)
    }

    /** Lo pálido (el pergamino de la cartela, el papel): de noche se apaga menos, para que se siga leyendo. */
    fun claro(col: Color, p: Offset, sol: Float = 1f, vela: Float = 1f): Color {
        if (!oscuro) return c(col, p, sol, vela)
        val kk = s.k(p) * vela
        return mezcla(mezcla(col, NOCHE, 0.5f - 0.42f * kk), LLAMA, 0.2f * kk)
    }

    /**
     * El color de [col] dentro del paño de la celosía: de día, al sol (más claro y cálido); de noche, a la luna (claro y frío).
     * Con [sol] menor que 1 (una cara que mira poco a la celosía), menos.
     */
    fun pano(col: Color, p: Offset, sol: Float = 1f, vela: Float = 1f): Color =
        if (!oscuro) mezcla(c(col, p, sol, vela), alSol(col), sol)
        else mezcla(c(col, p, sol, vela), lunaAndalus(col), 0.66f * sol)

    /** La sombra con color: de día, el violeta de los muebles; de noche, el azul del cuarto. */
    fun sombra(a: Float): Color = if (oscuro) SOMBRA_NOCHE.copy(alpha = (a * 1.2f).coerceIn(0f, 1f)) else SOMBRA_MUEBLE.copy(alpha = a.coerceIn(0f, 1f))

    /** La luz en lo que mira arriba y a la izquierda (de día) o al candil (de noche, según cuánto le llega). */
    fun filo(a: Float, p: Offset): Color =
        if (!oscuro) LUZ_MUEBLE.copy(alpha = a.coerceIn(0f, 1f)) else FILO_MUEBLE.copy(alpha = (a * 1.1f * s.k(p)).coerceIn(0f, 1f))

    /** El filo frío de la luna en los cantos que miran a la celosía (de noche). */
    fun frio(a: Float): Color = if (!oscuro) Color.Transparent else LUNA_FILO.copy(alpha = a.coerceIn(0f, 1f))

    /** Un color al sol: más claro sin perder su color (la almagra se enciende, no se vuelve rosa). */
    private fun alSol(c: Color): Color =
        Color((c.red * 1.28f + 0.07f).coerceAtMost(1f), (c.green * 1.25f + 0.05f).coerceAtMost(1f), (c.blue * 1.14f + 0.02f).coerceAtMost(1f), c.alpha)

    companion object {
        val SOL_PANO = Color(0xFFFFE3A6)
        val SOMBRA_NOCHE = Color(0xFF090C1C)
        val LUNA_FILO = Color(0xFFB8CCF0)
        /** La luz de la llama en lo que está pegado a ella (la piquera del candil). */
        val LLAMA_VIVA = Color(0xFFFFD27A)
    }
}

/**
 * El pincel de una pasada: el dibujo de cada cosa del rincón pide sus colores aquí. La pasada normal pinta con la luz de [l];
 * las del paño de la celosía ([alSol]), con el color de cada cosa al sol o a la luna, con [fuerza] (la penumbra va a medias), y
 * se dibujan recortadas al paño en el plano de esa cosa.
 */
internal class PincelAndalus(val l: LuzLibretaAndalus, val alSol: Boolean = false, val fuerza: Float = 1f, val zona: Rect? = null) {
    val oscuro: Boolean get() = l.oscuro
    val s: SitioLibretaAndalus get() = l.s
    /** Si lo que cabe en [r] se llega a ver en esta pasada (en las del paño, solo lo que toca su recorte). */
    fun toca(r: Rect): Boolean = zona == null || zona.overlaps(r)
    fun c(col: Color, p: Offset, sol: Float = 1f, vela: Float = 1f): Color =
        if (alSol) mezcla(l.c(col, p, sol, vela), l.pano(col, p, sol, vela), fuerza) else l.c(col, p, sol, vela)
    fun claro(col: Color, p: Offset, sol: Float = 1f, vela: Float = 1f): Color =
        if (alSol) mezcla(l.claro(col, p, sol, vela), l.pano(col, p, sol, vela), fuerza) else l.claro(col, p, sol, vela)
    fun sombra(x: Float): Color = l.sombra(x * (if (alSol && !l.oscuro) 1f + 0.15f * fuerza else 1f))
    fun filo(x: Float, p: Offset): Color = when {
        !alSol -> l.filo(x, p)
        l.oscuro -> LuzLibretaAndalus.LUNA_FILO.copy(alpha = (x * fuerza).coerceIn(0f, 1f))
        else -> LUZ_MUEBLE.copy(alpha = (x * (1f + 0.3f * fuerza)).coerceIn(0f, 1f))
    }
    fun frio(x: Float): Color = if (alSol) LuzLibretaAndalus.LUNA_FILO.copy(alpha = (x * fuerza * (if (l.oscuro) 1.6f else 0f)).coerceIn(0f, 1f)) else l.frio(x)
    /** De noche, cuánto le llega del candil a [p] (en el paño, menos: allí manda la luna). */
    fun k(p: Offset): Float = if (alSol) l.k(p) * (1f - fuerza) else l.k(p)
}

/**
 * Pinta [dibujo] con la luz de [l] y, encima, recortado al paño de la celosía en su plano ([recorte]), otra vez con el pincel
 * del sol o de la luna: primero la penumbra (el vano crecido, a medias) y después el paño entero. Cada pasada es opaca: el color
 * de cada cosa se mezcla con su color al sol, así lo que se pinta encima no se transparenta.
 *
 * Con [zona] (todo lo que pinta [dibujo] cabe en ella), el recorte del paño se hace solo ahí, que es mucho más barato que en todo
 * el paño, y la pasada se salta si la cosa queda fuera del paño: se ve igual (algún píxel suelto de la trama cambia, a lo sumo,
 * unos 10 de 255, por el redondeo del recorte; medido: 10 a 320 dp y 9 a 420 dp). Las pasadas del paño le dan al pincel la caja que se llega a ver ([PincelAndalus.zona]),
 * para que [dibujo] se salte lo que cae fuera.
 */
internal inline fun DrawScope.conPanoAndalus(l: LuzLibretaAndalus, recorte: (Int) -> Path, zona: Rect? = null, dibujo: DrawScope.(PincelAndalus) -> Unit) {
    dibujo(PincelAndalus(l))
    for (i in 0..1) {
        val r = recorte(i)
        val f = SitioLibretaAndalus.FUERZA_PASOS[i]
        if (zona == null) clipPath(r) { dibujo(PincelAndalus(l, true, f, r.getBounds())) }
        else {
            val z = zona.intersect(r.getBounds())
            if (z.width > 0f && z.height > 0f) clipRect(z.left, z.top, z.right, z.bottom) { clipPath(r) { dibujo(PincelAndalus(l, true, f, z)) } }
        }
    }
}

/**
 * Un color bajo la luna: el mismo, virado a frío y un paso más claro que la noche. Guarda la distancia entre los colores (la cal
 * queda gris azulada clara, la almagra malva, el cuero verde azul hondo) para que la luna pinte cada cosa con su color.
 */
internal fun lunaAndalus(c: Color): Color =
    Color((c.red * 0.4f + 0.07f).coerceAtMost(1f), (c.green * 0.46f + 0.1f).coerceAtMost(1f), (c.blue * 0.5f + 0.18f).coerceAtMost(1f), c.alpha)

/**
 * La libreta de momentos de Al-Ándalus: el «Manuscrito de momentos», el códice grueso de cordobán verde hondo encuadernado a la
 * manera andalusí, con la solapa que tapa el canto y dobla su lengüeta sobre la tapa, recostado en el atril de cedro de la mesa
 * baja de escribir, en otra pared del cuarto de trabajo de la tejedora del Ideario (la Córdoba califal, hacia el 970): el muro
 * encalado con el zócalo de almagra y su lazo blanco, la vara con las madejas de seda puestas a secar, el candil de loza melada,
 * el tintero de verde y manganeso con sus cálamos y la lanzadera con su canilla; bajo la mesa, las sedas tejidas, dobladas. El
 * códice lleva el marco gofrado, la almendra con sus colgantes y la cartela de piel clara con el nombre y la cuenta; engorda con
 * los folios (la cabeza, los registros de seda y, con muchos, unos folios sueltos que asoman).
 *
 * La luz: de día, la de la celosía de fuera del cuadro, arriba a la izquierda, que deja en el muro, en las madejas y en el atril
 * su paño con la trama de rombos (en cada plano, su color más claro, quebrado al pasar de uno a otro); en el cuero del códice y en
 * la mesa es un resplandor blando, sin trama (en la mesa, por planos: más en el tablero, menos en el frente). De noche arde el
 * candil (su charco calienta la mitad derecha del códice, la cartela, el tablero y el faldón) y entra la luna por la misma
 * celosía, fría, con su filo en las madejas de la izquierda, el atril y el códice; lo demás se hunde en el azul del cuarto.
 *
 * Cerrada, la libreta no cambia mientras no cambien el tamaño, el modo, los folios, el nombre o la cuenta: todo se pinta una vez
 * en una imagen por modo, y cada dibujo es esa imagen. Solo mientras se abre (un instante, al tocarla) se dibujan encima el folio
 * de dentro y la tapa que gira.
 */
internal object MuebleLibretaAndalus {
    val ALTO: Dp = 266.dp

    /** La imagen de cada modo (0 claro, 1 oscuro) y de qué es. */
    private val claves = arrayOf("", "")
    private val imagenes = arrayOfNulls<ImageBitmap>(2)

    fun DrawScope.libreta(e: EstadoLibreta, medidor: TextMeasurer, oscuro: Boolean) {
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val i = if (oscuro) 1 else 0
        clipRect(0f, 0f, w, h) {
            val k = "${w.toInt()}:${h.toInt()}:$density:$fontScale:${e.hojas}:${e.nombre}:${e.cuenta}"
            var img = imagenes[i]
            if (img == null || claves[i] != k) {
                val s = SitioLibretaAndalus(w, h, density, e.hojas)
                val l = LuzLibretaAndalus(oscuro, s)
                val nueva = ImageBitmap(ceil(w).toInt().coerceAtLeast(1), ceil(h).toInt().coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(nueva), Size(nueva.width.toFloat(), nueva.height.toFloat())) {
                    with(RinconLibretaAndalus) { muro(s, l); mesa(s, l) }
                    with(CodiceLibretaAndalus) { atril(s, l); codice(e, s, l, medidor); liston(s, l) }
                    with(RinconLibretaAndalus) { encima(s, l) }
                    granoMueble(Rect(0f, 0f, w, h), oscuro, 0.7f)
                }
                imagenes[i] = nueva; claves[i] = k; img = nueva
            }
            drawImage(img)
            val ab = e.abierto.coerceIn(0f, 1f)
            if (ab > 0.01f) {
                val s = SitioLibretaAndalus(w, h, density, e.hojas)
                with(CodiceLibretaAndalus) { abriendo(e, s, LuzLibretaAndalus(oscuro, s), medidor, ab) }
            }
        }
    }
}
