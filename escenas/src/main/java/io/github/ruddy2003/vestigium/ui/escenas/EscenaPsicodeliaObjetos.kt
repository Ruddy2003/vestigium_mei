package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.vidas.Clima
import kotlin.math.cos
import kotlin.math.sin

/**
 * Los doce objetos del día de David (`PiezasDavid.kt`; tanda S24), encima del cajón de discos del rellano, donde los dejaría
 * alguien que baja un rato a la escalera con lo que está haciendo:
 *
 * - **Los del oficio** ([OficioPsicodelia]): el pincel de rotulista, cruzado en su lata de esmalte; el frasco de tinta china con la
 *   plumilla; la regla T con la escuadra, contra la columna del porche; la carpeta de dibujos, también contra la columna, y el
 *   cuaderno, abierto contra el tarro de los lápices.
 * - **Los de la casa** ([CuartoPsicodelia]): las gafas en su gamuza, el tocadiscos de maleta abierto, la radio de válvulas, el disco a medio
 *   sacar de su funda, el botón de solapa, la cinta para la frente y la flor en su vaso.
 *
 * **Las escalas** son las de [PUESTOS]: los grandes, casi a su tamaño; los chicos, agrandados lo que hace falta para leerse a 380 px
 * **[Diseño propio]**.
 *
 * **La luz** ([LuzObjPsicodelia]) es la del rellano: de día, la claridad de la calle bajo el alero, que entra por el lado del sol; a última
 * hora, el sol de calle abajo; de noche, la lámpara del porche. En la noche de tinta cada objeto **se imprime** como el resto del cuadro
 * ([LaminaPsicodelia]): tintas planas, el papel, el negro y el registro corrido.
 *
 * **La lluvia:** el cajón está debajo del alero, así que nada se moja; solo el canto izquierdo de la tapa, que asoma del vuelo, recibe
 * las salpicaduras ([salpica]). Sin personas, sin letras, sin marcas, sin emblemas y sin capas.
 */
internal object ObjetosPsicodelia {
    val TODOS = listOf("pincel", "tinta", "regla", "carpeta", "cuaderno", "gafas", "tocadiscos", "radio", "disco", "boton", "cinta", "flor")
    val GRANDES = setOf("regla", "carpeta", "tocadiscos", "radio", "disco")
    val DEL_OFICIO = setOf("pincel", "tinta", "regla", "carpeta", "cuaderno")

    /** Dónde se apoya un objeto, en metros: [x] y [z] de la tapa, el [giro] de su frente (negativo, hacia la izquierda), cuánto se agranda ([escala]) y cuánto se recuesta. */
    class Puesto(val x: Float, val z: Float, val giro: Float, val escala: Float, val recuesta: Float = 0f)

    /** El sitio y la **escala** de cada uno: 1 es su tamaño de verdad **[Diseño propio]**. */
    val PUESTOS = mapOf(
        "pincel" to Puesto(1.0f, 2.42f, -0.2f, 2.7f),
        "tinta" to Puesto(1.03f, 2.42f, -0.24f, 6.6f),
        "regla" to Puesto(1.13f, 2.44f, -0.12f, 1.1f, 0.17f),
        "carpeta" to Puesto(1.12f, 2.46f, -0.16f, 1.12f, 0.17f),
        "cuaderno" to Puesto(1.0f, 2.37f, -0.2f, 2.5f, 0.42f),
        "gafas" to Puesto(1.0f, 2.36f, -0.3f, 3.7f),
        "tocadiscos" to Puesto(1.02f, 2.42f, -0.16f, 1.34f),
        "radio" to Puesto(1.02f, 2.43f, -0.12f, 1.55f),
        "disco" to Puesto(1.14f, 2.46f, -0.18f, 1.24f, 0.2f),
        "boton" to Puesto(1.02f, 2.42f, -0.24f, 11.5f, 0.24f),
        "cinta" to Puesto(1.0f, 2.45f, -0.14f, 2.7f),
        "flor" to Puesto(0.95f, 2.42f, -0.2f, 2.3f),
    )
    fun escala(id: String): Float = PUESTOS.getValue(id).escala

    /**
     * La tapa del cajón, en los ejes de quien mira: su alto y sus cuatro esquinas (delante a la izquierda y a la derecha, detrás a la derecha y
     * a la izquierda). Son las medidas de `CercaPsicodelia.cajon`, que las tiene privadas; `EscenaPsicodeliaObjetosPrueba` comprueba en
     * el dibujo que siguen siendo las mismas.
     */
    const val ALTO = CamaraPsicodelia.RELLANO + 1.03f * 0.68f
    val TAPA: List<V3> = listOf(-1.03f to -1.06f, 1.03f to -1.06f, 1.03f to 1.04f, -1.03f to 1.04f).map { (x, z) ->
        val g = Math.toRadians(-7.0); val c = cos(g).toFloat(); val s = sin(g).toFloat()
        V3(1.02f + x * 0.4f * c - z * 0.22f * s, ALTO, 2.42f + x * 0.4f * s + z * 0.22f * c)
    }

    /** Si hoy sale un objeto: lo hay, y es de David. También los días de Monterey: el cajón se queda en el rellano. */
    fun sale(m: Momento): Boolean = m.ficha.objeto in TODOS

    fun marco(id: String): MarcoObjPsicodelia = PUESTOS.getValue(id).let { MarcoObjPsicodelia(V3(it.x, ALTO, it.z), it.giro, it.escala, it.recuesta) }

    /** El enganche con el cuadro: el objeto de hoy, después del rellano y su cajón. */
    fun DrawScope.objeto(v: VistaPsicodelia) { if (sale(v.m)) uno(v.m.ficha.objeto!!, v) }

    /** El objeto [id], sin mirar si hoy sale (para las pruebas). */
    fun DrawScope.uno(id: String, v: VistaPsicodelia) {
        val m = marco(id); val lamina = LaminaPsicodelia(LuzObjPsicodelia(v, m.en(0f, 0.1f / m.tam, 0f)))
        salpica(v)
        if (id in DEL_OFICIO) with(OficioPsicodelia) { lamina.pieza(id, m) } else with(CuartoPsicodelia) { lamina.pieza(id, m) }
        with(lamina) { imprime() }
    }

    /** Los días de lluvia, las gotas que salpican el canto izquierdo de la tapa, lo único que asoma del alero. */
    private fun DrawScope.salpica(v: VistaPsicodelia) {
        if (v.clima != Clima.LLUVIA && v.clima != Clima.TORMENTA) return
        val c = if (v.tinta) ColorPsicodelia.ULTRAMAR else lerp(v.l.tono(ColorPsicodelia.PINO), ColorPsicodelia.TINTA, 0.55f).copy(alpha = 0.6f)
        for ((x, z, r) in GOTAS) { val q = CamaraPsicodelia.p(V3(x, ALTO, z)); drawOval(c, Offset(q.x - r, q.y - 0.45f * r), androidx.compose.ui.geometry.Size(2f * r, 0.9f * r)) }
    }
    private val GOTAS = listOf(Triple(0.63f, 2.32f, 1.5f), Triple(0.66f, 2.45f, 1.1f), Triple(0.7f, 2.38f, 0.9f), Triple(0.62f, 2.58f, 1f), Triple(0.68f, 2.27f, 1.2f), Triple(0.75f, 2.3f, 0.7f), Triple(0.65f, 2.52f, 0.8f), Triple(0.72f, 2.5f, 0.6f))
}

/**
 * Un color de los objetos: el suyo ([c]) y las dos planchas con que se imprime en la noche de tinta, la de lo que alumbra la lámpara ([claro]) y
 * la de lo que queda en sombra ([oscuro]).
 */
internal class PigmentoPsicodelia(val c: Color, val claro: Color, val oscuro: Color)

/** Los pigmentos de los objetos: mezclas de la paleta del cuadro ([ColorPsicodelia]). */
internal object ColorObjPsicodelia {
    private val C = ColorPsicodelia
    private val VIOLETA = TintaPsicodelia.VIOLETA
    private fun p(c: Color, claro: Color, oscuro: Color) = PigmentoPsicodelia(c, claro, oscuro)

    val NEGRO = p(lerp(C.TINTA, C.PIZARRA, 0.1f), C.NEGRO, C.NEGRO)
    val HONDO = p(lerp(C.TINTA, C.MADERA, 0.35f), C.NEGRO, C.NEGRO)
    val PAPEL = p(lerp(C.MOLDURA, Color.White, 0.25f), C.PAPEL, C.PAPEL)
    val PAPEL_VIEJO = p(lerp(C.MOLDURA, C.CREMA, 0.6f), C.PAPEL, C.PAPEL)
    val CROMO = p(lerp(C.PERLA, Color.White, 0.32f), C.PAPEL, C.ULTRAMAR)
    val LATON = p(lerp(C.AMARILLO, C.GASTADO, 0.42f), C.PAPEL, C.BERMELLON)
    val LADRILLO = p(lerp(C.PUERTA, C.OXIDO, 0.25f), C.BERMELLON, VIOLETA)
    val ROSA = p(Color(0xFFE2A198), C.MAGENTA, VIOLETA)
    val AZUL = p(lerp(C.AZUL, C.TINTA, 0.12f), C.ULTRAMAR, VIOLETA)
    val VERDE = p(Color(0xFF3F5A47), C.ULTRAMAR, VIOLETA)
    val TALLO = p(lerp(Color(0xFF5B6E45), C.SALVIA, 0.25f), C.ULTRAMAR, C.ULTRAMAR)
    val NOGAL = p(lerp(C.MADERA, C.PUERTA, 0.42f), C.MAGENTA, VIOLETA)
    val PERAL = p(lerp(C.AMARILLO, C.CREMA, 0.55f), C.BERMELLON, C.MAGENTA)
    val AMBAR = p(lerp(C.AMBAR, C.PUERTA, 0.16f), C.MAGENTA, VIOLETA)
    val TELA = p(lerp(C.OCRE, C.GASTADO, 0.35f), C.PAPEL, C.PAPEL)
    val VIDRIO = p(Color(0xFFC4D2CE), C.PAPEL, C.ULTRAMAR)
}

/**
 * La luz con que se pinta un objeto que está en [en]. De día el rellano queda a la sombra de la casa ([directo] = 0): la claridad entra
 * por debajo del alero desde el lado en que está el sol **[Aproximación]**, así que a las 7:00 aclara lo que mira a la derecha y a las
 * 18:40, con el sol de calle abajo, lo que mira a la izquierda. De noche manda la lámpara del porche, puesta un paso hacia quien mira para que
 * alumbre también las caras de frente **[Aproximación]**, con un filo frío de la calle por la izquierda.
 */
internal class LuzObjPsicodelia(val v: VistaPsicodelia, val en: V3) {
    val tinta: Boolean = v.tinta
    val directo: Float = if (v.sol.luna || v.sol.d < -0.45f) 0f else v.sol.fuerza
    private val claridad: V3 = CamaraPsicodelia.unidad(if (v.sol.luna) V3(-0.4f, 0.8f, -0.4f) else V3(0.95f * v.sol.dir.x, 0.62f, 0.8f * v.sol.dir.z.coerceAtMost(-0.3f)))
    private val haciaLampara: V3 = CamaraPsicodelia.unidad(LAMPARA - en)

    /** El color de una cara del pigmento [p] con la normal [n] (de mundo, unitaria). */
    fun c(p: PigmentoPsicodelia, n: V3): Color {
        val lam = CamaraPsicodelia.porPunto(n, haciaLampara)
        if (tinta) return if (lam > 0.12f) p.claro else p.oscuro
        val c = p.c; val t = CamaraPsicodelia.porPunto(n, claridad)
        var r = lerp(v.cara(c, n, en, enSombra = true), v.l.tono(c), (v.dia * (0.3f + 0.7f * t).coerceIn(0f, 1f)).coerceIn(0f, 1f))
        if (t > 0.6f && v.dia > 0f) r = lerp(r, v.l.tono(lerp(c, Color.White, 0.3f)), v.dia * 0.5f * (t - 0.6f))
        if (directo > 0.02f) r = lerp(r, v.cara(c, n, en), 0.85f * directo)
        if (v.noche > 0.05f) {
            r = lerp(r, encendido(c), (v.noche * (0.2f + 0.8f * lam.coerceAtLeast(0f))).coerceIn(0f, 0.9f))
            r = lerp(r, helado(c), (0.5f * v.noche * CamaraPsicodelia.porPunto(n, FRIO).coerceAtLeast(0f)).coerceIn(0f, 1f))
        }
        return r.copy(alpha = p.c.alpha)
    }

    /** Un color del objeto que no depende de hacia dónde mira: el de la cara de delante. */
    fun c(p: PigmentoPsicodelia): Color = c(p, DELANTE)

    /** El brillo de lo que es liso (vidrio, esmalte, baquelita). */
    val brillo: Color = if (tinta) ColorPsicodelia.PAPEL else lerp(v.l.tono(Color(0xFFFFF6E2)), ColorPsicodelia.VENTANA, 0.35f * v.noche)

    /** Algo que da su propia luz, tenue de día y viva de noche. */
    fun propia(c: Color, enTinta: Color): Color = if (tinta) enTinta else lerp(v.l.tono(c), c, 0.35f + 0.65f * v.noche)

    private fun encendido(c: Color) = Color((c.red * 1.05f + 0.03f).coerceIn(0f, 1f), (c.green * 0.84f + 0.01f).coerceIn(0f, 1f), (c.blue * 0.62f).coerceIn(0f, 1f))
    private fun helado(c: Color) = Color((c.red * 0.3f + 0.05f).coerceIn(0f, 1f), (c.green * 0.34f + 0.06f).coerceIn(0f, 1f), (c.blue * 0.46f + 0.15f).coerceIn(0f, 1f))

    companion object {
        /** La lámpara del porche para las caras de los objetos: la del cuadro, un paso hacia quien mira. */
        val LAMPARA = V3(1.4f, 3.5f, 1.55f)
        val DELANTE = CamaraPsicodelia.unidad(V3(-0.15f, 0f, -1f))
        private val FRIO = CamaraPsicodelia.unidad(V3(-0.9f, 0.1f, 0.2f))
    }
}

/**
 * Un objeto puesto en la tapa: su pie en [o] (en metros, en los ejes de quien mira), girado [giro] (positivo, el frente hacia la derecha),
 * agrandado [tam] y recostado [recuesta] hacia atrás. Sus ejes, en metros de verdad: x a su derecha, y arriba, z hacia su espalda.
 */
internal class MarcoObjPsicodelia(val o: V3, val giro: Float, val tam: Float, recuesta: Float = 0f) {
    private val cr = cos(giro); private val sr = sin(giro)
    private val cv = cos(recuesta); private val sv = sin(recuesta)

    fun vec(a: V3): V3 { val y = a.y * cv - a.z * sv; val z = a.y * sv + a.z * cv; return V3(a.x * cr - z * sr, y, a.x * sr + z * cr) }
    fun en(a: V3): V3 = o + vec(a) * tam
    fun en(x: Float, y: Float, z: Float): V3 = en(V3(x, y, z))
    fun q(a: V3): Offset = CamaraPsicodelia.p(en(a))
    fun q(x: Float, y: Float, z: Float): Offset = q(V3(x, y, z))
    fun n(a: V3): V3 = CamaraPsicodelia.unidad(vec(a))

    /** Unidades del lienzo que mide aquí un metro del objeto, ya agrandado. */
    val k: Float get() = CamaraPsicodelia.k(o.z) * tam

    /** Si una cara que pasa por [a] con la normal [n] (las dos del marco) se ve. */
    fun seVe(a: V3, n: V3): Boolean = CamaraPsicodelia.seVe(en(a), vec(n))

    /** Otro marco con el pie en ([x], [y], [z]) de este, girado [gira] más. */
    fun otro(x: Float, y: Float, z: Float, gira: Float = 0f, recuesta: Float = 0f, tam: Float = this.tam) = MarcoObjPsicodelia(en(x, y, z), giro + gira, tam, recuesta)
}
