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
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaUrss as P
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.granoMueble
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.sqrt

/**
 * Dónde va cada cosa del rincón de la libreta de Soviético, en píxeles, para un lienzo de [w] por [h] y un cuaderno de [hojas]
 * hojas. Todo se mide en [U] (un dp del alto de diseño), así el rincón no se deforma si cambia el ancho: la mesa y el cuaderno van
 * al medio y lo de los lados se corta por el borde.
 */
internal class SitioLibretaUrss(val w: Float, val h: Float, u: Float, hojas: Int) {
    val U = u * (h / (MuebleLibretaUrss.ALTO.value * u)).coerceIn(0.5f, 2f)
    val cx = w * 0.5f

    // ---------------------------------------------------------------- la pared y la mesa

    /** El cable de la instalación vista, arriba; la raya de remate (a 0.14 anchos del Ideario sobre el tablero, unos 58 dp). */
    val cable = 15f * U
    val raya = 132f * U
    /** El tablero de la mesa de lectura: su borde de atrás (contra la pared) y el de delante; el pie del canto y el del faldón. */
    val mesa = 190f * U
    val frente = 207f * U
    val canto = 214f * U
    val faldon = 241f * U
    /** Donde la pared toca el parquet, bajo la mesa. */
    val suelo = 248f * U
    /** Los extremos del tablero (con anchos de teléfono quedan fuera del cuadro) y las patas. */
    val mesaIzq = cx - 192f * U
    val mesaDer = cx + 192f * U
    val pata = 15f * U

    // ---------------------------------------------------------------- el cuaderno

    /** Cuánto engorda: de 0 (ninguna hoja) a 1 (240 o más); rápido al principio y cada vez más despacio. */
    val lleno = sqrt(hojas.coerceIn(0, 240) / 240f)
    /**
     * El grueso de las hojas (de 5 a 28 dp) y adónde corre de la tapa de delante a la de atrás: arriba y a la izquierda (el atril
     * está un poco a la derecha y girado: se ven el canto de arriba y el lomo).
     */
    val g = (5f + 23f * lleno) * U
    val v = Offset(-0.5f * g, -0.32f * g)
    /** La tapa de delante, de pie en el listón del atril; con el lomo, el cuaderno queda un poco a la derecha del medio. */
    val bw = 124f * U
    val bh = 158f * U
    val tapa = Rect(cx + 8f * U - (bw + v.x) / 2f, 195f * U - bh, cx + 8f * U - (bw + v.x) / 2f + bw, 195f * U)
    /** El lomo de tela, a la izquierda, y la etiqueta pegada con el nombre y la cuenta. */
    val lomo = 13f * U
    val etiqueta = Rect(tapa.left + lomo + 8f * U, tapa.top + 14f * U, tapa.right - 8f * U, tapa.top + 94f * U)
    /** Las hojas, un poco adentro de las tapas (las tapas sobresalen), y el grueso de cada tapa, corrido como el bloque. */
    val hojas = Rect(tapa.left + 1.5f * U, tapa.top + 2.2f * U, tapa.right - 2.2f * U, tapa.bottom - 2.2f * U)
    val cantoTapa = v * (1.6f * U / maxOf(1f, v.getDistance()))

    // ---------------------------------------------------------------- el atril de contrachapado

    /** La tabla del atril, detrás del cuaderno (más baja que él), y el listón de delante donde descansa. */
    val tabla = Rect(tapa.left + v.x - 15f * U, tapa.top + 56f * U + v.y, tapa.right + 15f * U, 197f * U)
    val liston = Rect(tabla.left - 3f * U, 191f * U, tabla.right + 3f * U, 202f * U)

    // ---------------------------------------------------------------- el aplique y lo de la mesa

    /** El aplique de pared: la roseta, la bombilla bajo la campana de vidrio verde, junto a la esquina de arriba del cuaderno. */
    val roseta = Offset(minOf(cx + 140f * U, w - 18f * U), 30f * U)
    val bombilla = Offset(roseta.x - 40f * U, 70f * U)
    /** El garrafón de agua y su vaso (el medio de la base), a la izquierda. */
    val garrafon = Offset(cx - 114f * U, 205f * U)
    val vaso = Offset(cx - 150f * U, 207.5f * U)
    /** El frasco de tinta violeta (el medio de su base) y la estilográfica, a la derecha, bajo el aplique. */
    val tintero = Offset(maxOf(tapa.right + 30f * U, cx + 106f * U), 204.5f * U)
    /** El interruptor de baquelita, a la izquierda (no se va fuera del cuadro; en un teléfono angosto sube, sobre el garrafón). */
    val interruptor = if (cx - 176f * U >= 17f * U) Offset(cx - 176f * U, 114f * U) else Offset(17f * U, 86f * U)

    // ---------------------------------------------------------------- la luz

    private fun dist(a: Offset, b: Offset, fx: Float = 1f, fy: Float = 1f): Float {
        val dx = (a.x - b.x) / U * fx; val dy = (a.y - b.y) / U * fy
        return sqrt(dx * dx + dy * dy)
    }

    /** Cuánto alumbra la bombilla un punto (de noche): el cono cálido por debajo de la campana, ancho hacia abajo. */
    fun kLampara(p: Offset): Float {
        val abajo = ((p.y - (bombilla.y - 7f * U)) / (14f * U)).coerceIn(0f, 1f)
        return (1.9f * exp(-dist(p, bombilla, 0.92f, 0.58f) / 95f)).coerceAtMost(1f) * (0.12f + 0.88f * abajo)
    }

    /**
     * Lo mismo en la pared: un charco sin borde, más claro junto al vidrio, que cae suave hacia el tablero y a los lados (la pared
     * queda detrás, lejos de la boca); por encima de la boca de la campana, poco (la tapa el vidrio).
     */
    private fun kPared(p: Offset): Float {
        val abajo = ((p.y - (bombilla.y - 9f * U)) / (24f * U)).coerceIn(0f, 1f)
        val d = dist(p, bombilla + Offset(0f, 10f * U), 0.8f, 0.55f)
        return (1.15f * exp(-d / 58f)).coerceAtMost(1f) * (0.14f + 0.86f * abajo * abajo * (3f - 2f * abajo))
    }

    /** El resplandor verde del vidrio, por encima de la boca de la campana. */
    fun verdeLampara(p: Offset): Float {
        val arriba = ((bombilla.y - 10f * U - p.y) / (12f * U)).coerceIn(0f, 1f)
        return (0.7f * exp(-dist(p, bombilla - Offset(0f, 18f * U), 0.9f, 1.15f) / 40f)).coerceAtMost(0.62f) * arriba
    }

    /**
     * La luz de un punto: de día, la luz fría y alta de arriba a la izquierda (fuera del cuadro); de noche, la del aplique (su
     * cono cálido, el resplandor verde y, en la pared, el rebote ancho y sin color). La luna va aparte ([TonoLibretaUrss]).
     */
    fun luz(a: AireUrss, p: Offset, pared: Boolean = false): LuzUrss {
        val xr = (p.x - (cx - 190f * U)) / (380f * U)
        val yr = p.y / (380f * U)
        val amb = (1.02f - 0.55f * xr - 0.2f * yr).coerceIn(0.2f, 1f)
        if (!a.oscuro) return a.en(0f, P.LLAMA, 0f, amb)
        val k = if (pared) kPared(p) else kLampara(p)
        val lav = if (pared) (0.3f * exp(-dist(p, bombilla, 0.85f, 0.8f) / 110f)).coerceAtMost(0.3f) else 0f
        return a.en(k, P.LLAMA, 0f, amb, lav, verdeLampara(p))
    }

    fun tono(a: AireUrss, p: Offset, pared: Boolean = false, luna: Float = 0f) = TonoLibretaUrss(luz(a, p, pared), if (a.oscuro) luna else 0f)

    /** El lado de donde viene la luz a [p]: -1 si de la izquierda (de día; de noche, lo que está a la derecha de la bombilla). */
    fun hacia(a: AireUrss, p: Offset): Float = if (!a.oscuro) -1f else if (p.x > bombilla.x) -1f else 1f

    // ---------------------------------------------------------------- la luna

    /**
     * El paño de la luna (de noche): la luz de la ventana de los Sueños de la biblioteca, que está en la pared de la izquierda, fuera
     * del cuadro, y deja en la pared de atrás un paño de cantos verticales (los de la ventana) con el de arriba y el de abajo caídos
     * hacia la derecha, partido por la sombra de la cruceta: el travesaño del montante, a un cuarto largo de arriba, y el parteluz
     * entre la hoja ancha y la angosta, que cae en la tabla del atril, junto al lomo. El canto derecho queda detrás del cuaderno y,
     * en la tapa (más cerca de la ventana), cae en la costura de la percalina con el hule.
     */
    private val lunaX0 = cx - 140f * U
    private val lunaMainel = tabla.left + 14.5f * U
    private val lunaX1 = tapa.left + lomo + EN_CUADERNO * U
    private val lunaArriba = 24f * U
    private val lunaAlto = 184f * U

    /** El canto de arriba del paño en la pared, a la altura de [x]: cae hacia la derecha, con la pendiente de la luz. */
    private fun lunaY(x: Float) = lunaArriba + (x - lunaX0) * CAIDA_LUNA

    /**
     * El paño en un plano corrido [dx], [dy] respecto de la pared y encogido [e] por cada canto (con [e] negativo, crecido: la
     * penumbra): las cuatro lunas de la ventana, separadas por la sombra de la cruceta.
     */
    fun ventanaLuna(dx: Float = 0f, dy: Float = 0f, e: Float = 0f): Path {
        val p = Path()
        val b = 3f * U
        val xm = lunaMainel
        val yt = lunaAlto * 0.28f
        for (col in 0..1) for (fila in 0..1) {
            val xa = (if (col == 0) lunaX0 else xm + b) + e
            val xb = (if (col == 0) xm - b else lunaX1) - e
            val ya = (if (fila == 0) 0f else yt + b) + e
            val yb = (if (fila == 0) yt - b else lunaAlto) - e
            if (xb <= xa || yb <= ya) continue
            p.moveTo(xa + dx, lunaY(xa) + ya + dy); p.lineTo(xb + dx, lunaY(xb) + ya + dy)
            p.lineTo(xb + dx, lunaY(xb) + yb + dy); p.lineTo(xa + dx, lunaY(xa) + yb + dy); p.close()
        }
        return p
    }

    /**
     * El paño en la pared, con el escalón en la raya de remate: la moldura sobresale un poco y el paño se corre en ella hacia la
     * ventana, así los cantos verticales se quiebran entre los dos tonos.
     */
    fun panoPared(e: Float): Path {
        val banda = Path().apply { addRect(Rect(-10f * U, raya - 2.2f * U, w + 10f * U, raya + 3f * U)) }
        val plano = Path.combine(PathOperation.Difference, ventanaLuna(0f, 0f, e), banda)
        val moldura = Path.combine(PathOperation.Intersect, lunaEn(EN_MOLDURA, e), banda)
        return Path.combine(PathOperation.Union, plano, moldura)
    }

    /**
     * El paño en el tablero: lo que bajaría por la pared más abajo del tablero cae en él, aplastado (el tablero se ve casi de canto)
     * y corrido hacia la ventana, con los cantos verticales vueltos líneas que bajan hacia la izquierda. Solo hasta el listón del
     * atril: el atril y el cuaderno tapan lo de más allá.
     */
    fun panoMesa(e: Float): Path {
        val p = Path()
        val b = 3f * U
        val xm = lunaMainel
        val yt = lunaAlto * 0.28f
        fun enMesa(x: Float, y: Float) = Offset(x - 0.6f * (y - mesa), mesa + 0.2f * (y - mesa))
        for (col in 0..1) {
            val xa = (if (col == 0) lunaX0 else xm + b) + e
            val xb = minOf((if (col == 0) xm - b else lunaX1) - e, liston.left)
            val yb = lunaAlto - e
            if (xb <= xa || lunaY(xa) + yt + b + e >= mesa) continue
            val q0 = enMesa(xa, mesa); val q1 = enMesa(xb, mesa); val q2 = enMesa(xb, lunaY(xb) + yb); val q3 = enMesa(xa, lunaY(xa) + yb)
            p.moveTo(q0.x, q0.y); p.lineTo(q1.x, q1.y); p.lineTo(q2.x, q2.y); p.lineTo(q3.x, q3.y); p.close()
        }
        return p
    }

    companion object {
        /** La pendiente de la luz de la luna en la pared: el canto de arriba del paño y el travesaño caen así hacia la derecha. */
        const val CAIDA_LUNA = 0.36f
        /** La penumbra del paño en la pared (la ventana está lejos): un paso a medias, crecido, y el paño entero, encogido. */
        val PASOS_LUNA = listOf(-1.6f to 0.42f, 1.6f to 1f)
        /**
         * Cuánto más cerca de la ventana que la pared está cada cosa (en dp de diseño): la moldura de la raya, el interruptor, la
         * tabla del atril, el cuaderno y el garrafón. El paño se les corre hacia la ventana en la dirección de la luz: los cantos
         * caídos (paralelos a ella) siguen derechos y los verticales se quiebran.
         */
        const val EN_MOLDURA = 3.5f
        const val EN_INTERRUPTOR = 4f
        const val EN_ATRIL = 7f
        const val EN_CUADERNO = 12f
        const val EN_GARRAFON = 22f
    }

    /** El paño en lo que está [cerca] más cerca de la ventana que la pared (de [EN_ATRIL] y compañía), encogido [e]. */
    fun lunaEn(cerca: Float, e: Float = 0f): Path = ventanaLuna(-cerca * U, -cerca * CAIDA_LUNA * U, e)
}

/**
 * La luz de algo del rincón de la libreta: la de la biblioteca ([LuzUrss]: el día de arriba a la izquierda, el aplique de noche)
 * y, de noche, la luna en sus paños ([luna], de 0 a 1), que vira el material a frío y un paso más claro.
 */
internal class TonoLibretaUrss(val l: LuzUrss, val luna: Float) {
    val a: AireUrss get() = l.a
    val k: Float get() = l.k

    fun c(col: Color): Color = if (luna > 0.01f) mezcla(l.c(col), lunaUrss(col), 0.74f * luna) else l.c(col)
    fun s(al: Float): Color = l.s(al * (1f + 0.35f * luna))
    fun b(al: Float): Color = if (luna > 0.01f && luna * 0.8f > l.k) P.LUNA.copy(alpha = (al * 0.85f * luna).coerceIn(0f, 1f)) else l.b(al)
    fun filo(al: Float): Color = l.filo(al)
    /** El filo frío de la luna en los cantos que miran a la izquierda (de noche; algo también fuera de los paños). */
    fun frio(al: Float): Color = if (!l.a.oscuro) Color.Transparent else P.LUNA.copy(alpha = (al * (0.32f + 0.6f * luna)).coerceIn(0f, 0.85f))
    fun animo(col: Color): Color = if (luna > 0.01f) mezcla(l.animo(col), lunaUrss(col), 0.5f * luna) else l.animo(col)
}

/**
 * Un color bajo la luna: el mismo, virado a frío y un paso más claro que la noche. Conserva la distancia entre los colores (la cal
 * queda gris clara y el óleo, azul más hondo) para que la luna pinte cada cosa con su color y no la cubra de un velo.
 */
internal fun lunaUrss(c: Color): Color =
    Color((c.red * 0.42f + 0.07f).coerceAtMost(1f), (c.green * 0.46f + 0.1f).coerceAtMost(1f), (c.blue * 0.5f + 0.14f).coerceAtMost(1f), c.alpha)

/**
 * La libreta de momentos de Soviético: el «Cuaderno escolar», la общая тетрадь gruesa de tapas de hule verde botella, de pie en el
 * atril de contrachapado de la mesa de lectura, en otro rincón del mismo cuarto que el fichero del Ideario y la estantería (la
 * biblioteca del club de la fábrica, hacia 1970): la pared a dos tonos con su raya, el roble barnizado, el latón, el vidrio verde y,
 * de noche, el azul verdoso hondo. El cuaderno, con el lomo redondo de tela, las esquinas redondeadas, el marco gofrado, la etiqueta
 * pegada («ТЕТРАДЬ», el nombre y la cuenta en tinta violeta) y la estrella roja (las dos cosas, del cuaderno de antes), enseña el
 * canto de las hojas y le asoman el secante rosa y, con más hojas, una ficha de préstamo y un recorte. Arriba cruza el cable
 * trenzado de la instalación vista sobre sus aisladores, que baja al interruptor y al aplique de vidrio verde; en la mesa, el
 * garrafón de agua con su vaso facetado, el frasco de tinta violeta y la estilográfica.
 *
 * La luz: de día, fría y alta de arriba a la izquierda, fuera del cuadro; el aplique, apagado. De noche arde el aplique (el vidrio
 * verde y la bombilla de la lámpara del Ideario): su cono cálido enciende la mitad derecha del cuaderno y la etiqueta, el frasco y
 * el tablero, con un charco blando en la pared; del otro lado entra la luna por la ventana de fuera del cuadro y deja su paño, con
 * la sombra de la cruceta, en la pared, la tabla del atril, el lomo y la orilla de la tapa, el garrafón y el tablero: en cada uno,
 * su propio color más claro y frío, con el canto quebrado al pasar de un plano a otro.
 *
 * Cerrada, la libreta no cambia mientras no cambien el tamaño, el modo, las hojas, el nombre o la cuenta: todo (el rincón, el
 * cuaderno con su etiqueta escrita y el listón) se pinta una vez en una imagen por modo, y cada dibujo es esa imagen. Solo
 * mientras se abre (un instante, al tocarla) se dibujan encima la primera hoja y la tapa que gira.
 */
internal object MuebleLibretaUrss {
    val ALTO: Dp = 256.dp

    /** La imagen de cada modo (0 claro, 1 oscuro) y de qué es. */
    private val claves = arrayOf("", "")
    private val imagenes = arrayOfNulls<ImageBitmap>(2)

    fun DrawScope.libreta(e: EstadoLibreta, medidor: TextMeasurer, oscuro: Boolean) {
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val s = SitioLibretaUrss(w, h, density, e.hojas)
        val a = AireUrss(oscuro, false)
        val i = if (oscuro) 1 else 0
        clipRect(0f, 0f, w, h) {
            val k = "${w.toInt()}:${h.toInt()}:$density:$fontScale:${e.hojas}:${e.nombre}:${e.cuenta}"
            var img = imagenes[i]
            if (img == null || claves[i] != k) {
                val nueva = ImageBitmap(ceil(w).toInt().coerceAtLeast(1), ceil(h).toInt().coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(nueva), Size(nueva.width.toFloat(), nueva.height.toFloat())) {
                    with(RinconLibretaUrss) { rincon(s, a) }
                    with(CuadernoLibretaUrss) { fondo(s, a); tapa(e, s, a, medidor); liston(s, a) }
                    granoMueble(Rect(0f, 0f, w, h), oscuro, 0.7f)
                }
                imagenes[i] = nueva; claves[i] = k; img = nueva
            }
            drawImage(img)
            val ab = e.abierto.coerceIn(0f, 1f)
            if (ab > 0.01f) with(CuadernoLibretaUrss) { abriendo(e, s, a, medidor, ab) }
        }
    }
}
