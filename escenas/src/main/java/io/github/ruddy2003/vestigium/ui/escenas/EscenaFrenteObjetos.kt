package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.vidas.Clima
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * Los doce objetos del día de Tadeo (`PiezasTadeo.kt`; tanda S23), en su banco del desguace, donde él los dejaría:
 *
 * - **Los chicos** ([ChicosFrente]): el cartucho, la llave de cifrado en su lápiz, la credencial, el auricular, el microfilm con
 *   su lata, la linterna de minero, la válvula en su probador y las fichas del Pozo. Van **agrandados** lo que hace falta para
 *   leerse a 380 px (cada uno dice cuánto, en [PUESTOS]) **[Diseño propio]**.
 * - **Los grandes** ([GrandesFrente]): la radio de maleta, abierta; la carta estelar, a medio desplegar, que cae por el canto;
 *   el soplete, con sus dos mangueras, que salen del rollo del suelo; y la chaqueta de vuelo, colgada de la esquina.
 * - **Con lluvia, tormenta o nieve**, lo que no se puede mojar ([SE_TAPA]) queda debajo de [CampanaFrente], la cúpula de
 *   vidrio de una nave desguazada que Tadeo usa de campana **[Diseño propio]**. Lo de metal y la chaqueta aguantan: se mojan.
 *
 * Sale el objeto del calendario **todos los días**, también los que Tadeo no está (el banco es el mismo; su lámpara, apagada).
 *
 * **La luz** ([LuzObjFrente]) es la del cuadro: el sol de [CamaraFrente] y, de noche, la lámpara del banco por la derecha
 * contra lo frío de la luna y del reflector. La sombra de cada uno cae en el tablero: se pinta con él y no en la pasada de
 * sombras del patio, que va antes que el banco. Sin personas, sin letras que se lean y sin capas.
 */
internal object ObjetosFrente {
    val TODOS = listOf("cartucho", "radio", "llave_cifrado", "credencial", "auricular", "microfilm", "carta_estelar", "soplete", "linterna", "chaqueta", "valvula", "ficha")
    val GRANDES = setOf("radio", "carta_estelar", "soplete", "chaqueta")

    /** Lo que no se deja a la lluvia ni a la nieve: el papel, el cartón y lo que lleva corriente o cinta. */
    val SE_TAPA = setOf("cartucho", "radio", "llave_cifrado", "credencial", "auricular", "microfilm", "carta_estelar", "valvula")

    /** Dónde se apoya un objeto, en metros: [x] y [z] del tablero, el [giro] de su frente (positivo, hacia la derecha), cuánto se agranda ([escala]) y cuánto se recuesta. */
    class Puesto(val x: Float, val z: Float, val giro: Float, val escala: Float, val recuesta: Float = 0f)

    /** El sitio y la **escala** de cada uno: 1 es su tamaño de verdad **[Diseño propio]**. La chaqueta cuelga aparte. */
    val PUESTOS = mapOf(
        "cartucho" to Puesto(1.9f, 6.36f, 0.34f, 4.4f, 0.24f),
        "radio" to Puesto(1.95f, 6.62f, 0.3f, 1.7f),
        "llave_cifrado" to Puesto(1.92f, 6.5f, 0.1f, 6.6f),
        "credencial" to Puesto(1.92f, 6.4f, 0.26f, 6.2f, 0.24f),
        "auricular" to Puesto(1.92f, 6.44f, 0.22f, 6.6f),
        "microfilm" to Puesto(1.88f, 6.55f, 0.12f, 8f),
        "carta_estelar" to Puesto(1.92f, 6f, 0f, 1.3f),
        "soplete" to Puesto(1.72f, 6.42f, 0f, 1.6f),
        "linterna" to Puesto(1.92f, 6.5f, -0.32f, 3.9f),
        "valvula" to Puesto(1.92f, 6.52f, 0.3f, 6.6f),
        "ficha" to Puesto(1.92f, 6.42f, 0.2f, 15f),
    )

    /** Cuánto se agranda la chaqueta: casi nada. */
    const val ESCALA_CHAQUETA = 1.15f

    private val ENCOGE = mapOf("radio" to 0.86f, "llave_cifrado" to 0.88f, "microfilm" to 0.94f)
    fun escala(id: String): Float = PUESTOS[id]?.escala ?: ESCALA_CHAQUETA

    /** El alto del tablero y sus cuatro esquinas, tal como las da el banco del cuadro. */
    val TABLA: List<V3> get() = CercaFrente.BULTOS[0]
    val ALTO: Float get() = TABLA[0].y

    /** Si hoy sale un objeto: lo hay, y es de Tadeo. */
    fun sale(m: Momento): Boolean = m.ficha.objeto in TODOS

    /** Si el objeto [id] va hoy debajo de la campana: es de los que no se mojan, y llueve o nieva. */
    fun tapado(clima: Clima, id: String?): Boolean = id in SE_TAPA && (clima == Clima.LLUVIA || clima == Clima.TORMENTA || clima == Clima.NIEVE)

    /** El marco del objeto [id] en el tablero; null para la chaqueta, que no va en él. Los más anchos, si van [tapa]dos, encogen lo justo para caber en la campana ([ENCOGE]). */
    fun marco(id: String, tapa: Boolean = false): MarcoObjFrente? = PUESTOS[id]?.let { MarcoObjFrente(V3(it.x, ALTO, it.z), it.giro, it.escala * (if (tapa) ENCOGE[id] ?: 1f else 1f), it.recuesta) }

    /** El enganche con el cuadro: el objeto de hoy, después del banco y de su lámpara. */
    fun DrawScope.objeto(v: VistaFrente) { if (sale(v.m)) uno(v.m.ficha.objeto!!, v) }

    /** El objeto [id], sin mirar si hoy sale (para las pruebas y las hojas). */
    fun DrawScope.uno(id: String, v: VistaFrente) {
        val tapa = tapado(v.clima, id); val m = marco(id, tapa)
        if (m == null) { with(GrandesFrente) { chaqueta(LuzObjFrente(v, V3(1.2f, 0.6f, 5.95f), false)) }; return }
        val L = LuzObjFrente(v, m.en(0f, 0.3f / m.tam, 0f), tapa)
        if (tapa) with(CampanaFrente) { detras(L) }
        if (id in GRANDES) with(GrandesFrente) { grande(id, L, m) } else with(ChicosFrente) { chico(id, L, m) }
        if (tapa) with(CampanaFrente) { delante(L) }
    }
}

/**
 * La luz con que se pinta un objeto que está en [en]: la del cuadro ([VistaFrente.cara]: el sol, la luna y el reflector) más
 * **la lámpara del banco**, puesta un poco delante del tablero para que alumbre también las caras de frente
 * **[Aproximación]**, y un filo frío de la noche por la izquierda. [tapado]: debajo de la campana; no se moja.
 */
internal class LuzObjFrente(val v: VistaFrente, val en: V3, val tapado: Boolean) {
    private val hl: V3 = CamaraFrente.unidad(LAMPARA - en)
    private val ojo: V3 = CamaraFrente.unidad(V3(-en.x, CamaraFrente.OJO - en.y, -en.z))

    /** Cuánto le da la lámpara, de 0 a 1: también los días oscuros de lluvia. */
    val lampara: Float = v.lumbre
    private val frio: Float = v.noche * 0.5f

    /** Cuánto se ve mojado, de 0 a 1. */
    val mojado: Float = if (tapado) 0f else ((v.mojado - 0.4f) / 0.6f).coerceIn(0f, 1f)
    val nieva: Boolean = !tapado && v.clima == Clima.NIEVE

    /** El color [c] de una cara con la normal [n] (de mundo, unitaria). */
    fun c(c: Color, n: V3): Color {
        val propio = if (mojado > 0.05f) lerp(c, ColorFrente.TINTA, 0.22f * mojado) else c
        var r = v.cara(propio, n, en, 0f)
        if (v.dia > 0.05f) r = lerp(r, VELO, 0.07f * v.dia).copy(alpha = c.alpha)
        // Al atardecer el patio está en sombra, pero el cielo encendido le da de lleno al banco: el objeto sube un punto y se despega.
        if (v.tarde > 0.02f) r = lerp(r, v.l.tono(lerp(c, ColorFrente.POLVO, 0.18f)), v.tarde * (0.16f + 0.3f * n.y.coerceAtLeast(0f)))
        if (frio > 0.02f) r = lerp(r, helada(propio), (frio * CamaraFrente.porPunto(n, FRIO).coerceAtLeast(0f)).coerceIn(0f, 1f))
        if (lampara > 0.02f) r = lerp(r, encendido(propio), (lampara * (0.16f + 0.84f * CamaraFrente.porPunto(n, hl).coerceAtLeast(0f)) * 0.86f).coerceIn(0f, 0.86f))
        return r.copy(alpha = c.alpha)
    }

    /** Cuánto brilla una cara lisa con la normal [n], de 0 a 1; [dureza], lo estrecho del brillo. */
    fun brilla(n: V3, dureza: Float = 22f): Float {
        val sol = v.sol.fuerza * (1f - v.noche)
        fun de(luz: V3) = CamaraFrente.porPunto(n, CamaraFrente.unidad(luz + ojo)).coerceAtLeast(0f).pow(dureza)
        return maxOf(de(v.sol.dir) * (0.25f + 0.75f * sol) * v.dia, de(hl) * lampara, de(FRIO) * 0.55f).coerceIn(0f, 1f)
    }

    val colorBrillo: Color = if (lampara > 0.5f) lerp(ColorFrente.VENTANA, Color.White, 0.55f) else v.l.tono(Color(0xFFFFF8E6))

    /** Una cara lisa (metal, baquelita, vidrio): su color con su brillo. */
    fun liso(c: Color, n: V3, brillo: Float, dureza: Float = 22f): Color = lerp(c(c, n), colorBrillo, (brilla(n, dureza) * (brillo + 0.35f * mojado)).coerceIn(0f, 0.95f)).copy(alpha = c.alpha)

    /** Algo que da su propia luz: su color, sin la hora. */
    fun propia(c: Color, k: Float = 1f): Color = lerp(c(c, ARRIBA), c, k.coerceIn(0f, 1f))

    private fun encendido(c: Color) = Color((c.red * 1.22f + 0.05f).coerceIn(0f, 1f), (c.green * 1.05f + 0.03f).coerceIn(0f, 1f), (c.blue * 0.78f + 0.01f).coerceIn(0f, 1f))
    private fun helada(c: Color) = Color((c.red * 0.42f + 0.05f).coerceIn(0f, 1f), (c.green * 0.52f + 0.07f).coerceIn(0f, 1f), (c.blue * 0.62f + 0.14f).coerceIn(0f, 1f))

    companion object {
        val ARRIBA = V3(0f, 1f, 0f)
        /** La lámpara del banco para los objetos: la del cuadro, un paso hacia quien mira. */
        val LAMPARA = V3(2.85f, 1.8f, 5.7f)
        private val FRIO = CamaraFrente.unidad(V3(-0.75f, 0.45f, -0.35f))
        private val VELO = Color(0xFF33211C)
    }
}

/**
 * Un objeto puesto en el tablero: su pie en [o] (en metros), girado [giro] (positivo, el frente hacia la derecha), agrandado
 * [tam] y recostado [recuesta] hacia atrás. Sus ejes, en metros de verdad: x a su derecha, y arriba, z hacia su espalda.
 */
internal class MarcoObjFrente(val o: V3, val giro: Float, val tam: Float, recuesta: Float = 0f) {
    private val cr = cos(giro); private val sr = sin(giro)
    private val cv = cos(recuesta); private val sv = sin(recuesta)

    fun vec(a: V3): V3 { val y = a.y * cv - a.z * sv; val z = a.y * sv + a.z * cv; return V3(a.x * cr - z * sr, y, a.x * sr + z * cr) }
    fun en(a: V3): V3 = o + vec(a) * tam
    fun en(x: Float, y: Float, z: Float): V3 = en(V3(x, y, z))
    fun q(a: V3): Offset = CamaraFrente.p(en(a))
    fun q(x: Float, y: Float, z: Float): Offset = q(V3(x, y, z))
    fun n(a: V3): V3 = CamaraFrente.unidad(vec(a))

    /** Unidades del lienzo que mide aquí un metro del objeto, ya agrandado. */
    val k: Float get() = CamaraFrente.k(o.z) * tam

    /** Si una cara que pasa por [a] con la normal [n] (las dos del marco) se ve. */
    fun seVe(a: V3, n: V3): Boolean = CamaraFrente.seVe(en(a), vec(n))

    /** Otro marco con el pie en ([x], [y], [z]) de este, girado [gira] más. */
    fun otro(x: Float, y: Float, z: Float, gira: Float, recuesta: Float = 0f, tam: Float = this.tam) = MarcoObjFrente(en(x, y, z), giro + gira, tam, recuesta)
}

/** Una cara plana de un marco para dibujar encima: pasa por [o]; [a] y [b], en metros, van por [u] y [w] (unitarios). */
internal class PlanoObjFrente(val m: MarcoObjFrente, val o: V3, val u: V3, val w: V3, val n: V3) {
    fun en(a: Float, b: Float): V3 = o + u * a + w * b
    fun q(a: Float, b: Float): Offset = m.q(en(a, b))
    fun caja(a0: Float, b0: Float, a1: Float, b1: Float): List<Offset> = listOf(q(a0, b0), q(a1, b0), q(a1, b1), q(a0, b1))
    fun disco(a: Float, b: Float, r: Float, n: Int = 22): List<Offset> = List(n) { val t = it * 6.28319f / n; q(a + r * cos(t), b + r * sin(t)) }
    fun arco(a: Float, b: Float, r: Float, g0: Float, g1: Float, n: Int = 14): List<Offset> = (0..n).map { val t = Math.toRadians((g0 + (g1 - g0) * it / n).toDouble()); q(a + r * cos(t).toFloat(), b + r * sin(t).toFloat()) }
}

/** Los colores de los objetos: los de la guía del tema y mezclas de la paleta del cuadro ([ColorFrente]). */
internal object ColorObjFrente {
    private val C = ColorFrente
    val BAQUELITA = Color(0xFF322C28)
    val CROMO = Color(0xFFB9B6AE)
    val LATON = lerp(C.BRONCE, C.AMBAR, 0.42f)
    val COBRE = lerp(C.OXIDO, C.LADRILLO_CLARO, 0.4f)
    val PAPEL = lerp(C.HUESO, Color.White, 0.18f)
    val CARTON = lerp(C.HUESO, C.HUESO_VIEJO, 0.45f)
    val PETROLEO = lerp(C.HIERRO, C.AGUA_HONDA, 0.45f)
    val PANTALLA = Color(0xFF0F1A16)
    val RADAR = Color(0xFF9FD8A8)
    val CUERO = lerp(C.OXIDO_HONDO, C.BRONCE, 0.28f)
    val BORREGO = lerp(C.HUESO, C.HUESO_VIEJO, 0.35f)
    val TRAPO = lerp(C.HUESO_VIEJO, C.CHAPA, 0.18f)
    val TRAPO_ROJO = lerp(C.PILOTO_ROJO, C.OXIDO_HONDO, 0.38f)
    val MADERA = lerp(C.LADRILLO_CLARO, C.HUESO_VIEJO, 0.35f)
}
