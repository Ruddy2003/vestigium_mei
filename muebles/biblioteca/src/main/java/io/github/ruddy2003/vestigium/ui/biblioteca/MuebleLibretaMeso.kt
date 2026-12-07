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
import io.github.ruddy2003.vestigium.ui.muebles.LUZ_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.SOMBRA_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.granoMueble
import kotlin.math.ceil
import kotlin.math.sqrt

/**
 * Los colores del rincón de la libreta de Mesoamérica: los del cuarto del escriba del Ideario (el paño ocre claro del muro, la
 * banda de estuco con cinabrio y azul maya, el zócalo rojo óxido, la banqueta de almagre con su franja de cinabrio y su huella
 * de estuco, el piso estucado) y los del códice y lo que lo rodea (el estuco de las páginas, la piel de venado de la tapa, el
 * henequén, el jade, la palma del petate, el barro, el ocote, el algodón de la manta, la jícara).
 */
internal object PaletaLibretaMeso {
    val ESTUCO = Color(0xFFF2E8D2)
    val ESTUCO_HONDO = Color(0xFFD9CBAE)
    val PANO = Color(0xFFE4CB98)
    val PANO_LUZ = Color(0xFFF2DEB2)
    val CALIZA = Color(0xFFBDB3A0)
    val OCRE = Color(0xFFD69A55)
    val CINABRIO = Color(0xFFA3301E)
    val ALMAGRE = Color(0xFFC88468)
    val OXIDO = Color(0xFF8A3324)
    val FRANJA = Color(0xFF8E2A1A)
    val AZUL = Color(0xFF2C7F9C)
    val JADE = Color(0xFF2F7D57)
    val JADE_LUZ = Color(0xFF86C8A0)
    val NEGRO = Color(0xFF2A1810)
    val PISO = Color(0xFFD8CCB4)
    val PALMA = Color(0xFFCDB585)
    val PALMA_OSC = Color(0xFF9C8458)
    val PALMA_LUZ = Color(0xFFE6D2A0)
    val BARRO = Color(0xFFB36A3C)
    val BARRO_OSC = Color(0xFF7A4326)
    val AMATE = Color(0xFFB89A70)
    val AMATE_CLARO = Color(0xFFDCC7A0)
    val ALGODON = Color(0xFFEDE4D0)
    val VENADO = Color(0xFFB08250)
    val VENADO_OSC = Color(0xFF7A5230)
    val HENEQUEN = Color(0xFFD2BC88)
    val HENEQUEN_OSC = Color(0xFF8E7A4E)
    val ZAPOTE = Color(0xFF8C4A33)
    val ZAPOTE_OSC = Color(0xFF55291B)
    val OCOTE = Color(0xFFC08A4E)
    val JICARA = Color(0xFF6E4A2A)
    val AGUA = Color(0xFF5E7E84)
    /** La noche del cuarto (el azul negro del Ideario) y la llama de la tea de ocote. */
    val NOCHE = Color(0xFF0C1019)
    val LLAMA = Color(0xFFFFC46A)
    val BRASA = Color(0xFFFF8A3A)
}

/**
 * Dónde va cada cosa del rincón de la libreta de Mesoamérica, en píxeles, para un lienzo de [w] por [h] y un códice de [hojas]
 * páginas. Todo se mide en [U] (un dp del alto de diseño, 256). El códice y la tea van a la derecha; la puerta con su manta, a
 * la izquierda; lo de en medio se estira con el ancho. La huella de la banqueta se ve un poco desde arriba y desde la derecha:
 * [banco] lleva un punto de ella (x en dp, su hondura z en dp desde el canto, y su altura sobre ella) a la pantalla.
 */
internal class SitioLibretaMeso(w: Float, h: Float, u: Float, val hojas: Int) {
    val U = u * (h / (MuebleLibretaMeso.ALTO.value * u)).coerceIn(0.5f, 2f)
    /** El ancho del lienzo en dp de diseño. */
    val W = w / U

    fun p(x: Float, y: Float) = Offset(x * U, y * U)
    fun r(l: Float, t: Float, rr: Float, b: Float) = Rect(l * U, t * U, rr * U, b * U)

    /** Un punto de la huella de la banqueta: [x] dp, [z] dp de hondura desde el canto, [alto] dp sobre ella. */
    fun banco(x: Float, z: Float, alto: Float = 0f) = Offset((x + DX * z) * U, (CANTO - DY * z - alto) * U)

    // ---------------------------------------------------------------- el códice

    /** Cuánto ha crecido: de 0 a 1 (300 páginas o más), rápido al principio. */
    val lleno = sqrt(hojas.coerceIn(0, 300) / 300f)
    /** El grueso del bloque plegado, en dp de hondura: de 5 (solo las tapas) a 28. */
    val grueso = 5f + 23f * lleno
    /** Las páginas tendidas en zigzag a la izquierda del bloque: tantas como hojas, hasta dos. */
    val tendidas = hojas.coerceIn(0, 2)
    /** La puerta de la izquierda: su jamba derecha (en dp). */
    val jamba = JAMBA
    /** El borde derecho y el izquierdo de la tapa (de frente). */
    val tapaDer = W - 52f
    val tapaIzq = tapaDer - ANCHO_PAG
    /**
     * Lo que avanza a lo ancho cada página tendida (dp) y lo que va al fondo: en un teléfono angosto el zigzag se pliega más,
     * para no llegar a la puerta.
     */
    val pc = minOf(PC, (tapaIzq + DX * Z_TAPA - (JAMBA + 42f)) / 2f).coerceAtLeast(36f)
    val ps = PS
    /** Los pliegues en planta (x, z), de la tapa hacia la izquierda: el primero es la esquina de la tapa. */
    val pliegues: List<Pair<Float, Float>> = List(tendidas + 1) { i -> (tapaIzq - pc * i) to (Z_TAPA + if (i % 2 == 1) ps else 0f) }

    /** La tea de ocote, junto al canto del códice: el pie de su soporte en la huella y su llama. */
    val teaX = W - 24f
    val teaPie = banco(teaX - DX * TEA_Z, TEA_Z)
    val llama = Offset(teaPie.x - 1.5f * U, teaPie.y - 86f * U)

    // ---------------------------------------------------------------- la luz

    private fun dist(a: Offset, b: Offset): Float {
        val dx = (a.x - b.x) / U; val dy = (a.y - b.y) / U
        return sqrt(dx * dx + dy * dy)
    }

    /** Cuánto alumbra la tea un punto (de noche): un charco ancho y blando, redondo. */
    fun k(p: Offset): Float = kDist(dist(p, llama))

    /** La luna entra fría por la puerta de la izquierda: mucho a ese lado, casi nada junto a la tea. */
    fun luna(p: Offset): Float {
        val xr = ((p.x / U - jamba) / 300f).coerceIn(0f, 1f)
        return (1f - xr) * (1f - xr) * 0.85f + 0.15f
    }

    /**
     * El paño de sol (de día) o de luna (de noche) que entra por la puerta y cae en el muro del fondo: la forma del vano echada a la
     * derecha y abajo, con su penumbra. De 0 (fuera) a 1.
     */
    fun pano(p: Offset): Float {
        val x = p.x / U; val y = p.y / U
        if (y > MURO_BAJO) return 0f
        val izq = jamba + 6f + (y - 30f) * 0.22f
        val der = izq + 66f
        val a = ((x - izq) / 10f + 0.5f).coerceIn(0f, 1f) * ((der - x) / 22f + 0.5f).coerceIn(0f, 1f)
        val b = ((y - 34f) / 14f + 0.5f).coerceIn(0f, 1f)
        return a * b
    }

    companion object {
        /** Las alturas (dp) del muro y la banqueta. */
        const val VIGA = 7f
        const val FRISO = 25f
        const val ZOCALO = 166f
        const val MURO_BAJO = 180f
        const val CANTO = 196f
        const val CARA = 199f
        const val FRANJA = 231f
        const val PISO = 238f
        /** Lo que corre un dp de hondura en la pantalla: a la derecha y arriba. */
        const val DX = 0.42f
        const val DY = 0.2f
        /** La hondura de la huella hasta el muro. */
        const val HONDO = 80f
        /** La página del códice: su ancho y su alto (dp); la tapa, un poco más alta; la hondura de la tapa en la huella. */
        const val ANCHO_PAG = 100f
        const val ALTO_PAG = 140f
        const val ALTO_TAPA = 144f
        const val Z_TAPA = 8f
        /** Una página tendida en planta: lo que avanza a lo ancho y lo que va al fondo (juntos, su ancho). */
        const val PC = 78.5f
        const val PS = 62f
        const val JAMBA = 30f
        /** La hondura de la tea en la huella: a media hondura del bloque, junto a su canto. */
        const val TEA_Z = 30f

        /** El charco de la tea a [d] dp de la llama: lleno hasta [LLENO], se apaga blando y llega a nada a [ALCANCE]. */
        fun kDist(d: Float): Float {
            val x = ((ALCANCE - d) / (ALCANCE - LLENO)).coerceIn(0f, 1f)
            return x * x * (3f - 2f * x)
        }
        const val ALCANCE = 300f
        const val LLENO = 50f
    }
}

/**
 * La luz del rincón de la libreta de Mesoamérica, la del Ideario: de día, el sol que entra por la puerta de la izquierda (el muro
 * se aclara blando a ese lado y lleva su paño; las sombras, violeta pardas, caen a la derecha); de noche, la tea de ocote de la
 * banqueta, a la derecha, con su charco (lo que cae lejos se hunde en el azul negro del cuarto sin perder su color), y la luna,
 * que entra fría por la misma puerta y enfría el lado izquierdo.
 */
internal class LuzLibretaMeso(val oscuro: Boolean, val s: SitioLibretaMeso) {
    fun k(p: Offset): Float = if (oscuro) s.k(p) else 0f

    /**
     * El color de [col] en [p]: de día, apenas más hondo hacia la derecha y hacia abajo y, en el paño de la puerta, al sol; de
     * noche, con la luz que le llega (la del cuarto, la de la luna por la izquierda y la de la tea, que multiplican su color). [sol]
     * es cuánto mira la cara a la puerta (1, de cara; 0, de espaldas) y [tea], cuánto mira a la llama. Con [pano] en falso, sin el
     * paño de la puerta.
     */
    fun c(col: Color, p: Offset, sol: Float = 1f, tea: Float = 1f, pano: Boolean = false): Color {
        if (!oscuro) {
            val xr = (p.x / s.U / 380f).coerceIn(0f, 1f)
            val yr = (p.y / s.U / 256f).coerceIn(0f, 1f)
            val base = mezcla(col, SOMBRA_MUEBLE, 0.02f + 0.13f * xr + 0.06f * yr + 0.3f * (1f - sol))
            val pu = if (pano) s.pano(p) * sol else 0f
            return if (pu > 0.01f) mezcla(base, alSol(col), SOL * pu) else base
        }
        val kk = s.k(p) * tea
        val lu = (LUNA_CUARTO * s.luna(p) + (if (pano) LUNA * s.pano(p) else 0f)) * sol
        return noche(col, kk, lu, sol)
    }

    /** Lo claro que se lee (la etiqueta, la cuenta): de noche se apaga menos. */
    fun claro(col: Color, p: Offset, sol: Float = 1f, tea: Float = 1f): Color {
        if (!oscuro) return c(col, p, sol, tea)
        val kk = s.k(p) * tea
        return noche(col, 0.35f + 0.65f * kk, LUNA_CUARTO * s.luna(p) * sol, sol, kk)
    }

    /**
     * De noche, [col] con la luz que le llega: donde no alumbra la tea, la del cuarto (un azul apagado; menos en las caras de
     * espaldas a la puerta) y [lu] de luna fría; donde alumbra ([kk]), la suya, casi blanca de cerca y más roja al apagarse
     * ([tinte]). La luz multiplica el color: cada cosa guarda el suyo (el estuco, crema; la piel, parda) aunque se hunda.
     */
    fun noche(col: Color, kk: Float, lu: Float, sol: Float = 1f, tinte: Float = kk): Color {
        val a = 0.75f + 0.25f * sol
        val t = tinte.coerceIn(0f, 1f)
        val q = kk.coerceIn(0f, 1f)
        fun canal(v: Float, i: Int) =
            (v * ((CUARTO[i] * a + LUNA_LUZ[i] * lu) * (1f - q) + (LEJOS[i] + (CERCA[i] - LEJOS[i]) * t) * q)).coerceIn(0f, 1f)
        return Color(canal(col.red, 0), canal(col.green, 1), canal(col.blue, 2), col.alpha)
    }

    /** La sombra con color: de día, el violeta de los muebles; de noche, el azul violeta hondo del cuarto. */
    fun sombra(a: Float): Color =
        if (oscuro) SOMBRA_NOCHE.copy(alpha = (a * 1.15f).coerceIn(0f, 1f)) else SOMBRA_MUEBLE.copy(alpha = a.coerceIn(0f, 1f))

    /** La luz en los cantos que miran a la puerta (de día) o a la tea (de noche, según cuánto le llega). */
    fun filo(a: Float, p: Offset): Color =
        if (!oscuro) LUZ_MUEBLE.copy(alpha = a.coerceIn(0f, 1f)) else FILO_TEA.copy(alpha = (a * 1.1f * s.k(p)).coerceIn(0f, 1f))

    /** El filo frío de la luna en los cantos que miran a la puerta (de noche). */
    fun frio(a: Float, p: Offset): Color =
        if (!oscuro) Color.Transparent else LUNA_FILO.copy(alpha = (a * (0.3f + 0.7f * s.luna(p)) * (1f - s.k(p))).coerceIn(0f, 1f))

    /**
     * Un pincel horizontal para un plano ancho que mira a [sol] y [tea], de [x0] a [x1] a la altura [y]: el color de cada punto con
     * su luz (de noche, sin el charco, que [charco] pone encima).
     */
    fun plano(col: Color, x0: Float, x1: Float, y: Float, sol: Float = 1f, tea: Float = 1f, pano: Boolean = false): Brush {
        val n = 7
        val cs = List(n) { i -> val x = x0 + (x1 - x0) * i / (n - 1); c(col, Offset(x, y), sol, if (oscuro) 0f else tea, pano) }
        return Brush.horizontalGradient(cs, x0, x1)
    }

    /** El charco de la tea en un plano de [col] (de noche): en cada parada, el color a plena luz, tan opaco como alumbra. */
    fun charco(col: Color, sol: Float = 1f, tea: Float = 1f): Brush {
        val paradas = PARADAS.map { f ->
            val k = (SitioLibretaMeso.kDist(f * SitioLibretaMeso.ALCANCE) * tea).coerceIn(0f, 1f)
            f to noche(col, 1f, 0f, sol, k).copy(alpha = k)
        }
        return Brush.radialGradient(*paradas.toTypedArray(), center = s.llama, radius = SitioLibretaMeso.ALCANCE * s.U)
    }

    /** Un color al sol: más claro sin perder su color. */
    fun alSol(c: Color): Color =
        Color((c.red * 1.1f + 0.06f).coerceAtMost(1f), (c.green * 1.08f + 0.045f).coerceAtMost(1f), (c.blue * 1.0f + 0.03f).coerceAtMost(1f), c.alpha)

    companion object {
        const val SOL = 0.55f
        const val LUNA = 0.35f
        const val LUNA_CUARTO = 0.9f
        /** La luz de noche, por canal: la del cuarto, la de la luna, la de la tea de cerca y al apagarse. */
        private val CUARTO = floatArrayOf(0.2f, 0.21f, 0.27f)
        private val LUNA_LUZ = floatArrayOf(0.03f, 0.08f, 0.24f)
        private val CERCA = floatArrayOf(1.0f, 0.88f, 0.7f)
        private val LEJOS = floatArrayOf(0.98f, 0.62f, 0.38f)
        val SOMBRA_NOCHE = Color(0xFF0E0C1E)
        val LUNA_FILO = Color(0xFFAEC4E6)
        val FILO_TEA = Color(0xFFFFC56E)
        private val PARADAS = listOf(0f, 0.08f, 0.16f, 0.24f, 0.32f, 0.4f, 0.5f, 0.6f, 0.7f, 0.8f, 0.9f, 1f)
    }
}

/** Pinta un plano ancho con su luz: el pincel de [LuzLibretaMeso.plano] y, de noche, el charco de la tea encima, en [forma]. */
internal fun DrawScope.planoMeso(l: LuzLibretaMeso, forma: Path, col: Color, caja: Rect, sol: Float = 1f, tea: Float = 1f, pano: Boolean = false) {
    drawPath(forma, l.plano(col, caja.left, caja.right, caja.center.y, sol, tea, pano))
    if (l.oscuro && tea > 0.01f) drawPath(forma, l.charco(col, sol, tea))
}

/** Lo mismo para un rectángulo. */
internal fun DrawScope.planoMeso(l: LuzLibretaMeso, r: Rect, col: Color, sol: Float = 1f, tea: Float = 1f, pano: Boolean = false) {
    drawRect(l.plano(col, r.left, r.right, r.center.y, sol, tea, pano), r.topLeft, r.size)
    if (l.oscuro && tea > 0.01f) drawRect(l.charco(col, sol, tea), r.topLeft, r.size)
}

/**
 * La libreta de momentos de Mesoamérica: el «Códice en biombo», de pie sobre un petate en la banqueta estucada de otro tramo
 * del cuarto del escriba del Ideario, junto a la puerta. A la derecha, el bloque plegado con su tapa de tabla forrada de piel
 * de venado, la etiqueta de estuco con el nombre y la cuenta y el cordel de henequén con su cuenta de jade; su canto, con los
 * pliegues, engorda con las páginas. De su esquina salen en zigzag hacia la izquierda las últimas páginas (hasta dos), de
 * estuco con el marco y las guías de cinabrio y sus registros pintados (bloques, ondas, zigzag y campos, sin ningún signo); la
 * última, a medio pintar. Con uso: la media concha con el rojo y el pincel cruzado, la jícara del agua, la tea de ocote en su
 * soporte de barro y, al pie, el chiquihuite con los rollos de amate en blanco, los cacles y dos recortes. A la izquierda, la
 * jamba de la puerta con la manta recogida; arriba, la viga y la banda pintada.
 *
 * La luz: de día, el sol de la puerta deja su paño en el muro y aclara las páginas que miran a la izquierda; las sombras caen a
 * la derecha. De noche arde la tea (su charco en el muro, la tapa y su etiqueta, las páginas que le dan y la banqueta de ese
 * lado) y entra la luna por la puerta, fría; lo lejano se hunde en el azul negro del cuarto.
 *
 * Cerrada, la libreta no cambia mientras no cambien el tamaño, el modo, las páginas, el nombre o la cuenta: se pinta una vez en
 * una imagen por modo. Al abrirse, la tapa gira sobre su canto derecho, encima de esa imagen, y deja ver la primera página.
 */
internal object MuebleLibretaMeso {
    val ALTO: Dp = 256.dp

    private val claves = arrayOf("", "")
    private val imagenes = arrayOfNulls<ImageBitmap>(2)

    fun DrawScope.libreta(e: EstadoLibreta, medidor: TextMeasurer, oscuro: Boolean) {
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val i = if (oscuro) 1 else 0
        clipRect(0f, 0f, w, h) {
            val k = "${w.toInt()}:${h.toInt()}:$density:$fontScale:${e.hojas}:${e.nombre}:${e.cuenta}"
            val s = SitioLibretaMeso(w, h, density, e.hojas)
            val l = LuzLibretaMeso(oscuro, s)
            var img = imagenes[i]
            if (img == null || claves[i] != k) {
                val nueva = ImageBitmap(ceil(w).toInt().coerceAtLeast(1), ceil(h).toInt().coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(nueva), Size(nueva.width.toFloat(), nueva.height.toFloat())) {
                    with(RinconLibretaMeso) { muro(s, l); puerta(s, l); banqueta(s, l) }
                    with(CodiceLibretaMeso) { petate(s, l); sombras(s, l); paginas(s, l, e.semilla); bloque(e, s, l, medidor) }
                    with(RinconLibretaMeso) { tea(s, l); delante(s, l) }
                    granoMueble(Rect(0f, 0f, w, h), oscuro, 0.7f)
                }
                imagenes[i] = nueva; claves[i] = k; img = nueva
            }
            drawImage(img)
            val a = e.abierto.coerceIn(0f, 1f)
            if (a > 0.004f) with(CodiceLibretaMeso) { abriendo(e, s, l, a) }
        }
    }
}
