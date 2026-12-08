package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Rayo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.luna
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Clima
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Desde dónde se mira la calle del taller (tanda S22) **[Diseño propio]**: de pie en la acera del taller de monsieur
 * Ferrand, a 1,9 m de su fachada, con los ojos a 1,6 m, mirando calle abajo (al oeste) un poco en diagonal por encima del
 * cruce. La calle se va hacia x = [FUGA] y el horizonte queda en y = [H].
 *
 * Los ejes del mundo son los de la calle, en metros: x hacia la acera de enfrente (a la derecha), y hacia arriba (0 en el
 * adoquín), z calle abajo. La mirada está girada un poco a la derecha de la calle ([SG], [CG]): por eso la calle fuga a la
 * izquierda del centro y la valla del solar, al otro lado del cruce, se ve casi de frente.
 *
 * La calle, de izquierda a derecha: la fachada del taller ([FACHADA]), su acera hasta el bordillo ([BORDILLO]), la calzada
 * de adoquín hasta la acera de enfrente ([ENFRENTE]) y la cerca del solar ([LINDE]). Por la derecha entra la calle que
 * cruza, de [CRUCE_Z0] a [CRUCE_Z1], con su acera de enfrente hasta la valla de carteles ([VALLA_Z]). La calle acaba en
 * las casas de [FONDO_Z].
 */
internal object CamaraNouveau {
    const val H = 140f
    const val F = 250f
    const val CX = 190f
    const val OJO = 1.6f
    const val FUGA = 125f
    private const val TG = (CX - FUGA) / F
    val CG: Float = 1f / sqrt(1f + TG * TG)
    val SG: Float = TG * CG

    const val FACHADA = -1.9f
    const val BORDILLO = 0.9f
    const val ACERA = 0.14f
    const val ENFRENTE = 7.0f
    const val LINDE = 8.8f
    const val CRUCE_Z0 = 5.6f
    const val CRUCE_Z1 = 11.0f
    const val VALLA_Z = 14.45f
    const val VALLA_X1 = 19.5f
    const val VALLA_ALTO = 3.6f
    const val FONDO_Z = 90f

    // ---------------------------------------------------------------- La proyección

    /** El punto del mundo (x, y, z) en los ejes de quien mira (x a su derecha, z hacia donde mira). */
    fun ojo(x: Float, y: Float, z: Float): V3 = V3(x * CG - z * SG, y, z * CG + x * SG)

    /** Un vector del mundo (una normal, una dirección) en los ejes de quien mira. */
    fun giro(v: V3): V3 = V3(v.x * CG - v.z * SG, v.y, v.z * CG + v.x * SG)

    /** El punto (x, y, z) del mundo en el lienzo. */
    fun p(x: Float, y: Float, z: Float): Offset = pOjo(ojo(x, y, z))
    fun p(v: V3): Offset = p(v.x, v.y, v.z)

    /** Un punto en los ejes de quien mira, en el lienzo. */
    fun pOjo(q: V3): Offset { val zz = q.z.coerceAtLeast(0.2f); return Offset(CX + F * q.x / zz, H + F * (OJO - q.y) / zz) }

    /** La profundidad, desde quien mira, del punto (x, ·, z) del mundo. */
    fun hondo(x: Float, z: Float): Float = (z * CG + x * SG).coerceAtLeast(0.2f)

    /** Cuántas unidades del lienzo mide un metro en el punto (x, ·, z) del mundo. */
    fun k(x: Float, z: Float): Float = F / hondo(x, z)

    /** Lo lejos que está el punto, de 0 (aquí) a 1 (más allá del fondo de la calle), para la bruma. */
    fun lejos(x: Float, z: Float): Float = (hondo(x, z) / 160f).coerceIn(0f, 1f)

    /** Un polígono del mundo en el lienzo. */
    fun trazo(vararg puntos: V3): Path = poligono(puntos.map { p(it) })

    /** El punto del adoquín (y = 0) que se ve en [en] del lienzo, en el mundo. */
    fun enElSuelo(en: Offset, alto: Float = 0f): V3 {
        val zc = F * (OJO - alto) / (en.y - H).coerceAtLeast(0.5f); val xc = (en.x - CX) * zc / F
        return V3(xc * CG + zc * SG, alto, zc * CG - xc * SG)
    }

    // ---------------------------------------------------------------- El sol y la luna

    /** La luz que tumba las sombras: [dir], hacia ella, en los ejes de quien mira; [fuerza], de 0 a 1. */
    class Sol(val dir: V3, val rayo: Rayo, val luna: Boolean, val fuerza: Float) {
        /** De −1 (de espaldas a la luz) a 1 (de cara), para una cara con la normal [n] (en los ejes de quien mira). */
        fun t(n: V3): Float = (((n.x * dir.x + n.y * dir.y + n.z * dir.z) - 0.06f) / 0.8f).coerceIn(-1f, 1f)

        /** Dónde cae, en el suelo a la altura [suelo], la sombra del punto [q] (en los ejes de quien mira), sin pasar de [tope] m. */
        fun cae(q: V3, suelo: Float, tope: Float = 40f): V3 {
            val t = ((q.y - suelo) / dir.y.coerceAtLeast(0.05f))
            val horiz = sqrt(dir.x * dir.x + dir.z * dir.z) * t
            val tt = if (horiz > tope && horiz > 1e-4f) t * tope / horiz else t
            return V3(q.x - dir.x * tt, suelo, q.z - dir.z * tt)
        }
    }

    /**
     * Hacia dónde está el sol respecto de quien mira, en grados (0 delante, positivo a la derecha) **[Aproximación]**.
     * Como en el cuadro pintado del motor, sale por la derecha (por encima del solar): a las siete la luz cruza la calle de
     * derecha a izquierda y enciende la fachada del taller; pasa por la espalda a media mañana, y a mediodía viene de lo alto
     * y de la izquierda (el taller, en su sombra; la valla, a pleno sol); por la tarde baja **al final de la calle**, a
     * contraluz, donde el motor pone su disco.
     */
    fun rumbo(h: Float): Float = tramo(h, RUMBO)
    private val RUMBO = listOf(5.6f to 40f, 7f to 52f, 9f to 105f, 11f to 175f, 13f to 222f, 15f to 285f, 16.5f to 325f, 17.5f to 348f, 19.5f to 352f, 20.4f to 354f)

    private fun tramo(h: Float, t: List<Pair<Float, Float>>): Float {
        if (h <= t.first().first) return t.first().second
        for (i in 1 until t.size) if (h <= t[i].first) {
            val (h0, v0) = t[i - 1]; val (h1, v1) = t[i]
            return v0 + (v1 - v0) * (h - h0) / (h1 - h0)
        }
        return t.last().second
    }

    /** La altura del sol a la hora [h] (de 5.6 a 20.4), en grados: 62° a mediodía. */
    fun altura(h: Float): Float = maxOf(1.5f, 62f * sin(Math.PI.toFloat() * ((h - 5.6f) / 14.8f).coerceIn(0f, 1f)).pow(1.6f))

    /** La hora del sol por dónde lo pone el motor en el cielo. */
    fun horaDelSol(l: Luces): Float = 5.6f + 14.8f * ((0.86f - l.solX) / 0.52f)

    /** Cuánto alumbra la luna, de 0 (de día, sin luna o cubierto) a 1. */
    fun luna(l: Luces): Float = if (l.lunaAltura <= 0.05f) 0f else ((l.noche - 0.45f) / 0.3f).coerceIn(0f, 1f) * ((0.62f - l.nublado) / 0.3f).coerceIn(0f, 1f)

    /** El color de las sombras de la calle: azul violeta, el gris perla de París. */
    val SOMBRA = Color(0xFF7A78A8)

    fun sol(l: Luces): Sol {
        val base = Rayo(l)
        if (base.fuerza > 0.05f || l.noche < 0.55f) {
            val h = horaDelSol(l)
            val az = Math.toRadians(rumbo(h).toDouble()); val el = Math.toRadians(altura(h).toDouble())
            val dir = V3((sin(az) * cos(el)).toFloat(), sin(el).toFloat(), (cos(az) * cos(el)).toFloat())
            val color = lerp(SOMBRA, base.color, 0.3f)
            return Sol(dir, rayoDe(dir, base.fuerza, color, base.contraste, base.dia), false, (base.fuerza / 0.72f).coerceIn(0f, 1f) * ((0.62f - l.nublado) / 0.32f).coerceIn(0f, 1f))
        }
        // La luna: desde su sitio en el cielo, delante y alta; corta y azul.
        val k = luna(l); val q = l.luna(H)
        val crudo = V3((q.x - CX) / F, (H - q.y) / F + 0.25f, 1f)
        val n = sqrt(crudo.x * crudo.x + crudo.y * crudo.y + 1f); val dir = V3(crudo.x / n, crudo.y / n, crudo.z / n)
        return Sol(dir, rayoDe(dir, 0.4f * k, Color(0xFF7076A4), 0.3f + 0.4f * k, 0f), true, 0.4f * k)
    }

    private fun rayoDe(dir: V3, fuerza: Float, color: Color, contraste: Float, dia: Float): Rayo {
        val y = dir.y.coerceAtLeast(0.1f); val horiz = sqrt(dir.x * dir.x + dir.z * dir.z)
        val cruda = (dir.x * 1.8f).coerceIn(-1f, 1f); val lat = if (abs(cruda) < 0.35f) (if (cruda < 0f) -0.35f else 0.35f) else cruda
        val cot = (horiz / y).coerceIn(0.2f, 6f)
        return Rayo(dia = dia, lat = lat, cot = cot, tan = 1f / cot, ax = (-dir.x / y).coerceIn(-3f, 3f), ay = (0.3f * dir.z / y).coerceIn(-1.6f, 1.6f),
            fuerza = fuerza, color = color, contraste = contraste)
    }

    // ---------------------------------------------------------------- Las normales, en los ejes de quien mira

    /** La fachada del taller y las casas de su acera: miran a la calle. */
    val N_TALLER = giro(V3(1f, 0f, 0f))
    /** Lo que mira calle arriba, hacia quien mira: la valla, las casas del fondo, la jamba de la puerta. */
    val N_FRENTE = giro(V3(0f, 0f, -1f))
    /** Lo que mira a la calle desde la acera de enfrente (la cerca del solar). */
    val N_ENFRENTE = giro(V3(-1f, 0f, 0f))
    /** Lo que mira al cielo. */
    val N_ARRIBA = V3(0f, 1f, 0f)
}

/**
 * Lo que se calcula una vez por dibujo con la cámara de la calle: las luces, el sol, lo de la ficha y cómo se pinta una
 * cara según hacia dónde mira. [ligera] para la parte viva.
 */
internal class MiradaNouveau(val m: Momento, ligera: Boolean = false) {
    val l = EscenaNouveau.luces(m)
    val sol = CamaraNouveau.sol(l)
    val r: Rayo = sol.rayo
    val p = Pincel(l, r)
    val noche = l.noche
    val dia = (1f - noche * 1.4f).coerceIn(0f, 1f)
    val clima: Clima = m.ficha.clima
    val metro = EscenaNouveau.metro(m)
    val carteles = m.arco("carteles")
    val hojas = m.arco("hojas")
    val mojado = EscenaNouveau.mojado(m)
    val niebla = if (clima == Clima.NIEBLA) 1f else 0f
    val nieve = if (clima == Clima.NIEVE) 1f else 0f
    val gas: Float = HorasNouveau.gas(m)
    val ligera = ligera

    /** La tarde: el sol bajo, delante, al final de la calle; de 0 a 1. */
    val contraluz: Float = if (sol.luna || sol.dir.z < 0.3f) 0f else ((0.8f - sol.dir.y) / 0.4f).coerceIn(0f, 1f) * (sol.fuerza * 1.6f).coerceAtMost(1f) * ((sol.dir.z - 0.3f) / 0.4f).coerceIn(0f, 1f)

    /** La mañana: el sol bajo por la derecha; de 0 a 1. */
    val manana: Float = if (sol.luna || sol.dir.x < 0.3f) 0f else ((0.5f - sol.dir.y) / 0.3f).coerceIn(0f, 1f) * (sol.fuerza * 1.6f).coerceAtMost(1f)

    /**
     * El color de una cara con la normal [n] (en los ejes de quien mira): su lado de luz o de sombra con el sol de hoy, la
     * bruma por [lejos] y, de noche, la luz de gas que le llega ([calida]). La sombra de día lleva el rebote cálido de la
     * piedra; a contraluz, lo que mira al sol bajo se dora.
     */
    fun cara(c: Color, n: V3, lejos: Float = 0f, calida: Float = 0f, enSombra: Boolean = false): Color {
        val t = if (enSombra) -0.55f else sol.t(n)
        val propio = if (noche > 0.05f) lerp(c, gris(c), (0.5f * noche * (1f - calida)).coerceIn(0f, 1f)) else c
        val pin = if (calida > 0.01f) p.con(calida) else p
        val base = pin.por(propio, t, lejos)
        val calor = 0.22f * dia * (-t).coerceIn(0f, 1f) * (1f - 0.5f * lejos)
        val tibia = if (calor <= 0.005f) base else lerp(base, l.tono(lerp(propio, ColorNouveau.PIEDRA_CALIDA, 0.5f), lejos), calor)
        val fuego = if (calida > 0.01f && noche > 0.05f) (0.75f * calida * noche).coerceAtMost(0.8f) else 0f
        val gasl = if (fuego <= 0f) tibia else lerp(tibia, Color((propio.red * 1.25f * GAS.red).coerceAtMost(1f), (propio.green * 1.12f * GAS.green).coerceAtMost(1f), (propio.blue * 0.85f * GAS.blue).coerceAtMost(1f), propio.alpha), fuego)
        val oro = if (contraluz > 0.02f && t > 0f) 0.3f * contraluz * t.coerceAtMost(1f) * (1f - 0.5f * lejos) else 0f
        return if (oro <= 0.005f) gasl else lerp(gasl, dorado(gasl), oro)
    }

    fun caraEnSombra(c: Color, n: V3, lejos: Float = 0f, calida: Float = 0f): Color = cara(c, n, lejos, calida, enSombra = true)

    /** El color [c] llevado al oro de la tarde con el mismo valor. */
    fun dorado(c: Color): Color {
        val y = 0.3f * c.red + 0.59f * c.green + 0.11f * c.blue
        val f = minOf(y, 0.7f) * 0.97f / Y_ORO
        return Color((ORO.red * f).coerceIn(0f, 1f), (ORO.green * f).coerceIn(0f, 1f), (ORO.blue * f).coerceIn(0f, 1f), c.alpha)
    }

    private companion object {
        val ORO = Color(0xFFD29A4E)
        val Y_ORO = 0.3f * ORO.red + 0.59f * ORO.green + 0.11f * ORO.blue
        val GAS = ColorNouveau.GAS
    }

    private fun gris(c: Color): Color { val y = 0.3f * c.red + 0.59f * c.green + 0.11f * c.blue; return Color(y * 0.96f, y * 0.98f, (y * 1.08f).coerceAtMost(1f), c.alpha) }
}

/** Un color con [a] veces su opacidad. */
internal fun Color.nv(a: Float): Color = copy(alpha = (alpha * a).coerceIn(0f, 1f))
