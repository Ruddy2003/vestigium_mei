package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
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
 * La paleta del rincón de la libreta de Mongol: la de la ger del Ideario y de la biblioteca (el fieltro crema de la pared, los
 * listones del khana, las varas pintadas del techo, el fieltro gris del suelo y la alfombra roja acolchada, la pintura de los
 * muebles en naranja, bermellón, añil y oro, el fieltro de añil, el hierro, la corteza de abedul y el cuero) y sus luces (el sol
 * del toono, la llama de la lámpara de sebo, la luna y la noche parda rojiza del Ideario). Lo nuevo: el papel del rollo.
 */
internal object TintaLibretaMongol {
    /** El fieltro crema de la pared, su sombra y la cubierta del techo. */
    val FIELTRO = Color(0xFFE6DCC4)
    val FIELTRO_OSC = Color(0xFFBFB196)
    val TECHO = Color(0xFFCDBFA2)
    /** Los listones del khana y de las varas (los del Ideario) y las ataduras de cuero crudo. */
    val KHANA = Color(0xFFB45A2E)
    val KHANA_LUZ = Color(0xFFDE8A5C)
    val CRUDO = Color(0xFFD2B48A)
    val CRIN = Color(0xFF3A2C24)
    val CRIN_LUZ = Color(0xFF7E6652)
    /** La pintura de la mesa (la de los arcones del Ideario): naranja, bermellón, añil, oro, y el alerce donde se gastó. */
    val NARANJA = Color(0xFFD27532)
    val NARANJA_LUZ = Color(0xFFE99A55)
    val BERMELLON = Color(0xFFA63A2C)
    val BERMELLON_OSC = Color(0xFF6C2015)
    val ANIL = Color(0xFF2F5C8A)
    val ANIL_HONDO = Color(0xFF203F66)
    val ORO = Color(0xFFD6A64A)
    val ALERCE = Color(0xFF94603A)
    val ALERCE_OSC = Color(0xFF4E2D19)
    /** El fieltro de añil de la funda del rollo, su luz y su hondo. */
    val FUNDA = Color(0xFF2C4374)
    val FUNDA_LUZ = Color(0xFF4D6A9E)
    val FUNDA_OSC = Color(0xFF172443)
    /** El papel del rollo (de la cancillería, crema ocre), su sombra, el del rótulo (más blanco) y la tinta de hollín. */
    val PAPEL = Color(0xFFEBDDBC)
    val PAPEL_OSC = Color(0xFFB9A47C)
    val PAPEL_CANTO = Color(0xFFD4C29C)
    val ROTULO = Color(0xFFF5EEDC)
    val TINTA = Color(0xFF22160F)
    val SELLO = Color(0xFFB43A26)
    /** El fieltro gris del suelo, la alfombra roja acolchada y su pespunte. */
    val SUELO = Color(0xFFAE9F84)
    val ALFOMBRA = Color(0xFF9A2E24)
    val ALFOMBRA_OSC = Color(0xFF5E1912)
    val PESPUNTE = Color(0xFFEBDDBF)
    /** El hierro del trípode, el sebo, la corteza de abedul, el cuero del látigo y el barro vidriado del tarro de tinta. */
    val HIERRO = Color(0xFF38323A)
    val HIERRO_LUZ = Color(0xFF9A949C)
    val SEBO = Color(0xFFEFE2BE)
    val ABEDUL = Color(0xFFE2D6BC)
    val ABEDUL_OSC = Color(0xFFB59C76)
    val LENTICELA = Color(0xFF4A3A30)
    val CUERO = Color(0xFF79472A)
    val CUERO_LUZ = Color(0xFFB07A4E)
    val VIDRIADO = Color(0xFF5A3A22)
    val VIDRIADO_LUZ = Color(0xFFA77A4E)
    /** Las luces: el sol del toono, la llama del sebo, la luna y la noche parda rojiza del Ideario. */
    val SOL = Color(0xFFFFF0CF)
    val LLAMA = Color(0xFFFFB24C)
    val LUNA = Color(0xFFC6D4F2)
    val NOCHE = Color(0xFF1E0F0C)
}

/**
 * Dónde va cada cosa del rincón, en píxeles, para un lienzo de [w] por [h] y un rollo de [hojas] mandatos. Todo se mide en [U]
 * (un dp, ajustado al alto: el alto de la libreta es fijo y el ancho cambia con el teléfono). La hondura va hacia arriba a la
 * izquierda (se ve el costado izquierdo de la mesa y el canto izquierdo del rollo): lo que está [d] dp más atrás se dibuja
 * [d]·0.42 más a la izquierda y [d]·0.5 más arriba ([atras]).
 */
internal class SitioLibretaMongol(val w: Float, val h: Float, u: Float, val hojas: Int) {
    val U = u * (h / (MuebleLibretaMongol.ALTO.value * u)).coerceIn(0.5f, 2f)
    /** El ancho del lienzo, en dp del alto, y su centro. */
    val anchoDp = w / U
    val cx = w / 2

    fun atras(p: Offset, d: Float) = Offset(p.x - 0.42f * d * U, p.y - 0.5f * d * U)

    // ---------------------------------------------------------------- la pared
    /** El techo de fieltro con las varas, hasta la cuerda de crin que ciñe el khana; el pie de la pared, detrás de la mesa. */
    val techo = 30f * U
    val cuerda0 = 29f * U
    val cuerda1 = 34f * U
    val pieMuro = 198f * U
    /** El paso del enrejado (entre dos listones paralelos) y el ancho de un listón. */
    val paso = 52f * U
    val liston = 4.2f * U
    /** De dónde viene la luz del toono (fuera del cuadro, arriba a la izquierda) y el centro de su mancha en la pared. */
    val toono = Offset(w * 0.2f, -40f * U)
    val mancha = Offset(minOf(w * 0.2f, 78f * U), 86f * U)

    // ---------------------------------------------------------------- la mesa
    /** El canto de delante del tablero (arriba y abajo de su grueso), el pie del faldón y el suelo donde pisan las patas. */
    val mesaArriba = 167f * U
    val mesaGrueso = 5.5f * U
    val faldon = 196f * U
    val pisa = 228f * U
    /** Lo que se ve de hondo del tablero, en dp. */
    val mesaHondo = 40f
    /** Las esquinas de delante de la mesa. */
    val mesaMedio = (anchoDp / 2 - 12f).coerceIn(120f, 156f) * U
    val mesaIzq = cx + 10f * U - mesaMedio
    val mesaDer = cx + 10f * U + mesaMedio

    // ---------------------------------------------------------------- el rollo
    /** Cuánto se ha llenado (0 con un mandato, 1 con 240 o más) y el radio del rollo: de 17 a 38 dp. */
    val lleno = sqrt((hojas.coerceIn(1, 240) - 1) / 239f)
    val radio = (if (hojas <= 0) 13f else 17f + 21f * lleno) * U
    /** El largo del rollo (el ancho del papel) y su eje: descansa en la funda, a media hondura del tablero. */
    val largo = (anchoDp * 0.44f).coerceIn(128f, 168f) * U
    val hondoRollo = 24f
    private val apoyo = atras(Offset(cx, mesaArriba), hondoRollo)
    val rolloIzq = apoyo.x - largo / 2 + 4f * U
    val rolloDer = rolloIzq + largo
    val rolloAbajo = apoyo.y - 1.5f * U
    val yc = rolloAbajo - radio

    // ---------------------------------------------------------------- la tira desenrollada
    /** La tira sale de debajo del rollo, cruza el tablero, dobla por el canto y cae por delante de la mesa hasta enroscarse. */
    val tiraIzq = rolloIzq + (cx - apoyo.x) - 2f * U
    val tiraDer = tiraIzq + largo
    /** Donde la tira toca el suelo, delante de las patas: ahí dobla y se tiende hacia quien mira hasta su rizo. */
    val sueloTira = pisa + 1f * U
    /** El rótulo pegado en la tira, con el nombre y la cuenta. */
    val rotulo = ((tiraIzq + tiraDer) / 2).let { c -> val m = minOf(62f * U, largo / 2 - 12f * U); Rect(c - m, 175f * U, c + m, 216f * U) }
    /** La funda de fieltro abierta bajo el rollo (en x del canto de delante): asoma a los dos lados de la tira. */
    val fundaIzq = tiraIzq - 22f * U
    val fundaDer = tiraDer + 12f * U

    // ---------------------------------------------------------------- lo de alrededor
    /** La lámpara de sebo en su trípode, en la mesa a la derecha del rollo, un poco más atrás: el pie y la llama. */
    val lampara = Offset(minOf(rolloDer + 42f * U, mesaDer - 24f * U), mesaArriba - 14f * U)
    val llama = Offset(lampara.x, lampara.y - 42f * U)
    /** El tarro de tinta con el pincel, en la mesa a la izquierda de la funda, cerca del canto. */
    val tarro = Offset(maxOf(mesaIzq + 18f * U, fundaIzq - 16f * U), mesaArriba - 4f * U)
    /** El atado de tablillas de abedul en blanco, detrás, entre el rollo y la lámpara. */
    val atado = atras(Offset(rolloDer + 24f * U, mesaArriba - 2f * U), 34f)
    /** El látigo colgado del khana a la izquierda (su clavo) y el rollo de cuerda de crin a la derecha. */
    val clavoLatigo = Offset(minOf(30f * U, w * 0.08f), 58f * U)
    val cuerdaColgada = Offset(w - 30f * U, 66f * U)
}

/**
 * La luz del rincón. De día, la del toono, arriba a la izquierda (fuera del cuadro): la pared más clara de ese lado, lo de la
 * derecha y lo de abajo un paso más hondo, sombras con color a la derecha y abajo. De noche, la lámpara de sebo de la mesa (el
 * charco cálido a la derecha) y, del otro lado, la luna por el mismo toono: lo que mira arriba y a la izquierda toma su color
 * virado al frío y un paso más claro; lo demás, en el pardo rojizo hondo del Ideario.
 */
internal class LuzLibretaMongol(val s: SitioLibretaMongol, val oscuro: Boolean) {
    private val U = s.U
    private val T = TintaLibretaMongol

    /** La lumbre de la lámpara que le llega a [p] (1 junto a la llama); de día, nada. Cae más despacio hacia abajo. */
    fun k(p: Offset): Float {
        if (!oscuro) return 0f
        val dx = (p.x - s.llama.x) / U; val dy = (p.y - s.llama.y) / U
        val d = sqrt(dx * dx + dy * dy * (if (dy > 0f) 0.5f else 0.85f))
        return (1.45f * exp(-d / 62f)).coerceIn(0.03f, 1f)
    }

    /** El frío de la luna que baja del toono y le llega a [p]; de día, nada. */
    fun frio(p: Offset): Float {
        if (!oscuro) return 0f
        val dx = (p.x - s.mancha.x) / U; val dy = (p.y - s.mancha.y) / U * 0.6f
        return exp(-sqrt(dx * dx + dy * dy) / 95f).coerceIn(0f, 1f)
    }

    /** La luz de día del toono: 1 arriba a la izquierda, menos hacia la derecha y hacia abajo. */
    fun amb(p: Offset): Float {
        if (oscuro) return 0f
        val dx = (p.x - s.toono.x) / (430f * U); val dy = (p.y - s.toono.y) / (430f * U) * 0.7f
        return exp(-1.2f * sqrt(dx * dx + dy * dy))
    }

    /** El color propio de algo, hundido en la noche: oscuro, de su mismo tono (no gris), con el pardo rojizo del Ideario. */
    fun hondo(c: Color) = Color(c.red * 0.22f + T.NOCHE.red * 0.76f, c.green * 0.22f + T.NOCHE.green * 0.76f,
        c.blue * 0.22f + T.NOCHE.blue * 0.76f, c.alpha)

    /**
     * El color [c] de lo que está en [p]. De día, el suyo, un poco más hondo lejos del toono. De noche, de su color hondo al suyo
     * según la lámpara, con algo de llama cerca y algo de luna arriba a la izquierda. [cuerpo]: lo que tiene volumen y mira hacia
     * otro lado (se hunde un poco más). [propio]: cuánto de su color guarda de noche aunque la luz no le llegue.
     */
    fun t(c: Color, p: Offset, cuerpo: Float = 0f, propio: Float = 0f): Color {
        if (!oscuro) return mezcla(c, SOMBRA_MUEBLE, 0.03f + 0.26f * (1f - amb(p)) + 0.12f * cuerpo)
        val k = k(p) * (1f - 0.35f * cuerpo)
        val v = mezcla(hondo(c), c, maxOf((1.05f * k).coerceAtMost(0.88f), propio))
        val f = frio(p) * (1f - k)
        return mezcla(mezcla(v, T.LLAMA, 0.22f * k), mezcla(hondo(c), T.LUNA, 0.26f), 0.36f * f)
    }

    /**
     * El color [c] donde le da de lleno la luz del toono, en [p]: de día, el sol (más claro y tibio); de noche, la luna (más claro
     * que lo hondo y frío, del mismo material: no un velo blanco). Cerca de la lámpara manda ella.
     */
    fun alumbrado(c: Color, p: Offset): Color {
        if (!oscuro) return mezcla(mezcla(c, T.SOL, 0.45f), Color.White, 0.08f)
        val luna = mezcla(Color(c.red * 0.32f, c.green * 0.36f, c.blue * 0.5f), T.LUNA, 0.15f)
        return mezcla(luna, t(c, p), (1.6f * k(p)).coerceAtMost(1f))
    }

    /** La sombra con color: de día, violeta pardo; de noche, la noche de la ger. */
    fun sombra(a: Float): Color = if (oscuro) T.NOCHE.copy(alpha = (a * 1.25f).coerceIn(0f, 1f)) else SOMBRA_MUEBLE.copy(alpha = a.coerceIn(0f, 1f))

    /** El filo de luz de lo que mira a la luz: de día, crema, arriba y a la izquierda; de noche, el de la llama según [p]. */
    fun filo(a: Float, p: Offset): Color =
        if (!oscuro) LUZ_MUEBLE.copy(alpha = (a * (0.45f + 0.55f * amb(p))).coerceIn(0f, 1f))
        else T.LLAMA.copy(alpha = (a * 1.1f * k(p)).coerceIn(0f, 1f))

    /** El filo frío de la luna en lo que mira arriba y a la izquierda (de noche); de día, el filo de luz del toono. */
    fun helado(a: Float, p: Offset): Color =
        if (!oscuro) LUZ_MUEBLE.copy(alpha = (a * 0.9f * (0.4f + 0.6f * amb(p))).coerceIn(0f, 1f))
        else T.LUNA.copy(alpha = (a * (0.25f + 0.75f * frio(p)) * (1f - 0.85f * k(p))).coerceIn(0f, 1f))

    /** Un degradado a lo ancho con el color que da [col] en cada punto. */
    fun aLoAncho(x0: Float, x1: Float, y: Float, col: Color, cuerpo: Float = 0f, propio: Float = 0f): Brush {
        if (x1 - x0 < 2f) return SolidColor(t(col, Offset((x0 + x1) / 2, y), cuerpo, propio))
        val n = if (oscuro) ((x1 - x0) / (18f * U)).toInt().coerceIn(3, 18) else 3
        return Brush.horizontalGradient(List(n) { i -> t(col, Offset(x0 + (x1 - x0) * i / (n - 1), y), cuerpo, propio) }, x0, x1)
    }

    /** Lo mismo a lo alto. */
    fun aLoAlto(y0: Float, y1: Float, x: Float, col: Color, cuerpo: Float = 0f, propio: Float = 0f): Brush {
        if (y1 - y0 < 2f) return SolidColor(t(col, Offset(x, (y0 + y1) / 2), cuerpo, propio))
        val n = if (oscuro) ((y1 - y0) / (18f * U)).toInt().coerceIn(3, 12) else 3
        return Brush.verticalGradient(List(n) { i -> t(col, Offset(x, y0 + (y1 - y0) * i / (n - 1)), cuerpo, propio) }, y0, y1)
    }

    /**
     * El charco de la lámpara en un plano de [material], pintado como superficie: un degradado radial del color que el plano toma
     * con la luz en cada distancia (alfa que se apaga hacia fuera), para pintar encima de [aLoAncho]. De día, nada.
     */
    fun charco(material: Color, radio: Float): Brush {
        val c = s.llama
        val n = 9
        return Brush.radialGradient(List(n) { i ->
            val f = i / (n - 1f)
            val q = Offset(c.x - radio * f * 0.8f, c.y + radio * f * 0.35f)
            t(material, q).copy(alpha = 0.92f * (1f - f * f))
        }, center = c, radius = radio)
    }

    /**
     * La mancha del toono en un plano de [material] (de día el sol, de noche la luna), pintada como superficie: un degradado
     * radial de [alumbrado] que se apaga hacia fuera, centrado en [c] con radio [r].
     */
    fun manchaToono(material: Color, c: Offset, r: Float, fuerza: Float = 1f): Brush {
        val n = 8
        return Brush.radialGradient(List(n) { i ->
            val f = i / (n - 1f)
            // Plana en el centro y con el borde blando pero claro: una mancha de luz, no un resplandor.
            val g = ((f - 0.4f) / 0.6f).coerceIn(0f, 1f)
            val q = Offset(c.x + r * f * 0.7f, c.y + r * f * 0.3f)
            alumbrado(material, q).copy(alpha = (fuerza * (if (oscuro) 0.85f else 0.75f) * (1f - g * g * (3f - 2f * g))).coerceIn(0f, 1f))
        }, center = c, radius = r)
    }
}

/**
 * La libreta de momentos de Mongol: el rollo de órdenes, en la mesa baja pintada donde se escribe, en la misma ger de un pastor
 * de la estepa hacia 1220 que el Ideario y la biblioteca (el fieltro crema de la pared con el khana, las varas pintadas del techo,
 * el suelo de fieltro con la alfombra roja acolchada) y con su luz (de día, la del toono, arriba a la izquierda; de noche, la
 * lámpara de sebo del Ideario, ahora en la mesa, y la luna por el toono). El rollo es de papel de la cancillería, enrollado en
 * una vara de alerce con perillas pintadas, y descansa en su funda de fieltro de añil abierta; engorda con los mandatos (se ve la
 * espiral en su canto). Lo último escrito está desenrollado: la tira cruza el tablero, dobla por el canto y cae por delante de la
 * mesa hasta enroscarse, con sus columnas de trazos y el rótulo pegado con el nombre y la cuenta. En la mesa, el tarro de tinta
 * con el pincel, el atado de tablillas de abedul y la lámpara; en la pared, el látigo de montar y un rollo de cuerda de crin.
 * Al tocarla, el rollo suelta más tira, que baja hasta el borde.
 *
 * Lo fijo (todo, con el rollo cerrado) se pinta una vez por tamaño, modo y cuenta en una imagen guardada; al abrirse, la tira se
 * dibuja encima en cada cuadro.
 */
internal object MuebleLibretaMongol {
    val ALTO: Dp = 254.dp

    private var clave = ""
    private var imagen: ImageBitmap? = null

    fun DrawScope.libreta(e: EstadoLibreta, medidor: TextMeasurer, oscuro: Boolean) {
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val s = SitioLibretaMongol(w, h, density, e.hojas)
        val l = LuzLibretaMongol(s, oscuro)
        clipRect(0f, 0f, w, h) {
            val k = "${w.toInt()}:${h.toInt()}:$oscuro:$density:$fontScale:${e.hojas}:${e.nombre}:${e.cuenta}"
            var img = imagen
            if (img == null || clave != k) {
                val nueva = ImageBitmap(ceil(w).toInt().coerceAtLeast(1), ceil(h).toInt().coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(nueva), Size(nueva.width.toFloat(), nueva.height.toFloat())) {
                    with(RinconLibretaMongol) { pared(s, l) }
                    with(RinconLibretaMongol) { colgado(s, l) }
                    with(RinconLibretaMongol) { suelo(s, l) }
                    with(RinconLibretaMongol) { mesa(s, l) }
                    with(RolloLibretaMongol) { funda(s, l) }
                    with(RolloLibretaMongol) { atado(s, l) }
                    with(RolloLibretaMongol) { tira(e, s, l, medidor, 0f) }
                    with(RolloLibretaMongol) { rollo(s, l) }
                    with(RolloLibretaMongol) { lampara(s, l) }
                    with(RolloLibretaMongol) { tarro(s, l) }
                    granoMueble(Rect(0f, 0f, w, h), oscuro, 0.7f)
                }
                imagen = nueva; clave = k; img = nueva
            }
            drawImage(img)
            val a = e.abierto.coerceIn(0f, 1f)
            if (a > 0.004f) with(RolloLibretaMongol) { tira(e, s, l, medidor, a) }
        }
    }
}
