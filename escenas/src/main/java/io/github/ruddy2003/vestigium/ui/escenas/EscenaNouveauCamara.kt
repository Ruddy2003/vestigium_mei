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
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Desde dónde se mira la esquina del taller (tanda S22, fase 1b) **[Diseño propio]**: de pie en el adoquín de una plaza
 * pequeña y torcida, a unos cinco metros de la casa del taller, con los ojos a 1,6 m. Los ejes son los de quien mira, en
 * metros: x a su derecha, y hacia arriba (0 en el adoquín), z hacia donde mira. El horizonte queda en y = [H].
 *
 * La plaza, de izquierda a derecha: la casa del taller, que hace esquina **en chaflán** ([CHAFLAN], de cara a quien
 * mira, con la puerta) y sigue con **la fachada del escaparate** ([ESCAPARATE], de [B] a [C], en tres cuartos) hasta su
 * esquina; por detrás de ella sale **la calle** hacia el oeste ([CALLE], que fuga en x ≈ [FUGA]), estrecha y honda como un
 * cañón: a su izquierda, las casas que siguen a la del taller (retranqueadas, se ven desde lejos); a su derecha, la cerca
 * vieja del solar y, desde [SOLAR_Z], las casas de más allá del solar. A la derecha de la plaza, **la valla de carteles**
 * del solar, de cara ([VALLA_Z]). Delante, el empedrado de la plaza, con el charco de la esquina.
 */
internal object CamaraNouveau {
    const val H = 140f
    const val F = 250f
    const val CX = 190f
    const val OJO = 1.6f
    /** Dónde fuga la calle de abajo. */
    const val FUGA = 160f
    const val ACERA = 0.14f

    // ---------------------------------------------------------------- La planta (x, z) de la esquina

    /** El canto entre el chaflán y la fachada del escaparate. */
    val B = Offset(-3.42f, 5.5f)
    /** La esquina de la casa del taller, donde la fachada del escaparate dobla hacia la calle (y deja de verse). */
    val C = Offset(-2.12f, 9.0f)
    /** La fachada del escaparate, de [B] a [C]: mira a la plaza, en tres cuartos. */
    val ESCAPARATE = PlanoNouveau(B, unidad(C.x - B.x, C.y - B.y))
    /** El largo de la fachada del escaparate. */
    val LARGO = hypot(C.x - B.x, C.y - B.y)
    /** El chaflán: 2 m, 45° más a la izquierda que la fachada, casi de cara; acaba en [B]. */
    val CHAFLAN: PlanoNouveau = run {
        val a = kotlin.math.atan2(ESCAPARATE.u.y, ESCAPARATE.u.x) - Math.PI.toFloat() / 4f
        val u = Offset(cos(a), sin(a))
        PlanoNouveau(Offset(B.x - 2f * u.x, B.y - 2f * u.y), u)
    }
    const val CHAFLAN_LARGO = 2f

    /** La dirección de la calle, calle abajo. */
    val CALLE = unidad((FUGA - CX) / F, 1f)
    /** Un punto de la línea de las casas de la izquierda de la calle (las que siguen a la del taller). */
    val IZQ = Offset(-5.0f, 11f)
    /** Dónde acaba el solar, calle abajo, y empiezan las casas de la derecha. */
    const val SOLAR_Z = 35f

    /** La valla, de cara, de [VALLA_X0] (su esquina con la calle) a [VALLA_X1]; su alto, desde el adoquín. */
    const val VALLA_Z = 9.8f
    const val VALLA_X0 = 2.95f
    const val VALLA_X1 = 9.8f
    const val VALLA_ALTO = 2.75f
    /** El bordillo de la acera de la valla. */
    const val VALLA_BORDILLO = 7.9f
    /** El ancho de la acera de la derecha de la calle (la de los árboles) y la del taller. */
    const val ACERA_DER = 2.2f
    const val ACERA_TALLER = 2.6f
    const val ACERA_IZQ = 1.4f

    /** La x de la línea de la derecha de la calle (la cerca del solar, las casas) a la profundidad [z]. */
    fun derecha(z: Float): Float = VALLA_X0 + (z - VALLA_Z) * CALLE.x / CALLE.y
    /** La x de la línea de las casas de la izquierda de la calle a la profundidad [z]. */
    fun izquierda(z: Float): Float = IZQ.x + (z - IZQ.y) * CALLE.x / CALLE.y

    // ---------------------------------------------------------------- La proyección

    fun p(x: Float, y: Float, z: Float): Offset { val zz = z.coerceAtLeast(0.2f); return Offset(CX + F * x / zz, H + F * (OJO - y) / zz) }
    fun p(v: V3): Offset = p(v.x, v.y, v.z)

    /** Cuántas unidades del lienzo mide un metro a la profundidad [z]. */
    fun k(z: Float): Float = F / z.coerceAtLeast(0.2f)

    /** Lo lejos que está algo a la profundidad [z], de 0 (aquí) a 1 (el final de la calle), para la bruma. */
    fun lejos(z: Float): Float = (z / 160f).coerceIn(0f, 1f)

    /** Un polígono del mundo en el lienzo. */
    fun trazo(vararg puntos: V3): Path = poligono(puntos.map { p(it) })

    /** El punto del suelo a la altura [alto] que se ve en [en] del lienzo. */
    fun enElSuelo(en: Offset, alto: Float = 0f): V3 {
        val z = F * (OJO - alto) / (en.y - H).coerceAtLeast(0.5f)
        return V3((en.x - CX) * z / F, alto, z)
    }

    /** Un polígono del suelo (o de algo plano a una altura) recortado a z ≥ [corte], para que no pase por detrás de quien mira. */
    fun recortado(puntos: List<V3>, corte: Float = 1.2f): List<V3> {
        if (puntos.isEmpty()) return puntos
        val fuera = ArrayList<V3>()
        for (i in puntos.indices) {
            val a = puntos[i]; val b = puntos[(i + 1) % puntos.size]
            val aDentro = a.z >= corte; val bDentro = b.z >= corte
            if (aDentro) fuera += a
            if (aDentro != bDentro) { val t = (corte - a.z) / (b.z - a.z); fuera += V3(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t, corte) }
        }
        return fuera
    }

    private fun unidad(x: Float, z: Float): Offset { val l = hypot(x, z); return Offset(x / l, z / l) }

    // ---------------------------------------------------------------- El sol y la luna

    /** La luz que tumba las sombras: [dir], hacia ella; [fuerza], de 0 a 1. */
    class Sol(val dir: V3, val rayo: Rayo, val luna: Boolean, val fuerza: Float) {
        /** De −1 (de espaldas a la luz) a 1 (de cara), para una cara con la normal [n]. */
        fun t(n: V3): Float = (((n.x * dir.x + n.y * dir.y + n.z * dir.z) - 0.06f) / 0.8f).coerceIn(-1f, 1f)

        /** Dónde cae, en el suelo a la altura [suelo], la sombra del punto [q], sin pasar de [tope] m. */
        fun cae(q: V3, suelo: Float, tope: Float = 40f): V3 {
            val t = ((q.y - suelo) / dir.y.coerceAtLeast(0.05f))
            val horiz = sqrt(dir.x * dir.x + dir.z * dir.z) * t
            val tt = if (horiz > tope && horiz > 1e-4f) t * tope / horiz else t
            return V3(q.x - dir.x * tt, suelo, q.z - dir.z * tt)
        }
    }

    /**
     * Hacia dónde está el sol respecto de quien mira, en grados (0 delante, positivo a la derecha) **[Aproximación]**. Sale
     * por la derecha, por encima del solar: a las siete la luz rasante enciende la fachada del escaparate; pasa por la
     * espalda a media mañana; a mediodía viene de lo alto y de la izquierda (la valla, a pleno sol; el taller, en su
     * sombra); a media tarde, de la izquierda, y la sombra de la casa cruza la plaza; y baja **al final de la calle**, donde
     * el motor pone su disco.
     */
    fun rumbo(h: Float): Float = tramo(h, RUMBO)
    private val RUMBO = listOf(5.6f to 60f, 7f to 72f, 9f to 115f, 11f to 175f, 13f to 222f, 15f to 280f, 16f to 305f, 17f to 320f,
        17.5f to 327f, 18.5f to 340f, 19.5f to 347f, 20.4f to 346f)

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

    // ---------------------------------------------------------------- Las normales

    /** La fachada del escaparate. */
    val N_TALLER: V3 get() = ESCAPARATE.n
    /** El chaflán, de cara. */
    val N_CHAFLAN: V3 get() = CHAFLAN.n
    /** Lo que mira a quien mira: la valla, las casas de más allá del solar, el final de la calle. */
    val N_FRENTE = V3(0f, 0f, -1f)
    /** Las casas de la izquierda de la calle: miran a la calle (a la derecha). */
    val N_IZQ = V3(CALLE.y, 0f, -CALLE.x)
    /** Las casas y la cerca de la derecha de la calle: miran a la calle (a la izquierda). */
    val N_DER = V3(-CALLE.y, 0f, CALLE.x)
    /** Lo que mira al cielo. */
    val N_ARRIBA = V3(0f, 1f, 0f)
}

/**
 * Una pared vertical en la planta: empieza en [o] (x, z) y sigue por [u] (unitario). Sus puntos se dan como [s] a lo largo,
 * y de alto y [d] hacia fuera (por la normal [n], hacia la calle).
 */
internal class PlanoNouveau(val o: Offset, val u: Offset) {
    val n = V3(u.y, 0f, -u.x)
    fun en(s: Float, y: Float, d: Float = 0f): V3 = V3(o.x + u.x * s + n.x * d, y, o.y + u.y * s + n.z * d)
    fun p(s: Float, y: Float, d: Float = 0f): Offset = CamaraNouveau.p(en(s, y, d))
    /** Un rectángulo de la pared, de [s0] a [s1] y de [y0] a [y1], a [d] de ella. */
    fun caja(s0: Float, s1: Float, y0: Float, y1: Float, d: Float = 0f): Path = CamaraNouveau.trazo(en(s0, y0, d), en(s1, y0, d), en(s1, y1, d), en(s0, y1, d))
    /** Un rectángulo que sale de la pared (en el plano de [s]): de [d0] a [d1] hacia fuera, de [y0] a [y1]. */
    fun canto(s: Float, d0: Float, d1: Float, y0: Float, y1: Float): Path = CamaraNouveau.trazo(en(s, y0, d0), en(s, y0, d1), en(s, y1, d1), en(s, y1, d0))
    /** Un rectángulo horizontal a la altura [y], de [s0] a [s1] y de [d0] a [d1]. */
    fun losa(s0: Float, s1: Float, d0: Float, d1: Float, y: Float): Path = CamaraNouveau.trazo(en(s0, y, d0), en(s1, y, d0), en(s1, y, d1), en(s0, y, d1))
    /** La profundidad del punto [s] de la pared. */
    fun z(s: Float, d: Float = 0f): Float = o.y + u.y * s + n.z * d
}

/**
 * Lo que se calcula una vez por dibujo con la cámara de la esquina: las luces, el sol, lo de la ficha y cómo se pinta una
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
    /** Lo que dejan hoy los días del cuento ([EscenaNouveau.senales]). */
    val senales: Set<EscenaNouveau.Senal> = EscenaNouveau.senales(m)
    fun hay(s: EscenaNouveau.Senal): Boolean = s in senales
    /** La calle de la Exposición (banderas, la valla llena, la torre lejos y el resplandor). */
    val feria: Boolean = EscenaNouveau.deFeria(m)
    /** El resplandor de la Exposición, de 0 a 1,4 ([HorasNouveau.feria]). */
    val resplandor: Float = HorasNouveau.feria(m)
    /** El día de la prensa: el carro con su caballo en lugar del carro de mano. */
    val prensa: Boolean = EscenaNouveau.Senal.PRENSA in senales
    /** Los faroles del metro, de 0 a 1 ([HorasNouveau.farolesDelMetro]). */
    val farolMetro: Float = HorasNouveau.farolesDelMetro(m, metro, gas)
    /** La escarcha del día de la helada, de 0 a 1: entera de noche y por la mañana; a mediodía queda la de la sombra. */
    val escarcha: Float = if (EscenaNouveau.Senal.ESCARCHA in senales) (if (m.hora >= 10.5 && m.hora < 16.0) 0.6f else 1f) else 0f
    /** La luna, de 0 a 1 (para su reflejo en el charco). */
    val luna: Float = CamaraNouveau.luna(l)

    /** La tarde: el sol bajo, delante, al final de la calle; de 0 a 1. */
    val contraluz: Float = if (sol.luna || sol.dir.z < 0.3f) 0f else ((0.8f - sol.dir.y) / 0.4f).coerceIn(0f, 1f) * (sol.fuerza * 1.6f).coerceAtMost(1f) * ((sol.dir.z - 0.3f) / 0.4f).coerceIn(0f, 1f)

    /** La mañana: el sol bajo por la derecha; de 0 a 1. */
    val manana: Float = if (sol.luna || sol.dir.x < 0.3f) 0f else ((0.5f - sol.dir.y) / 0.3f).coerceIn(0f, 1f) * (sol.fuerza * 1.6f).coerceAtMost(1f)

    /**
     * El color de una cara con la normal [n]: su lado de luz o de sombra con el sol de hoy, la bruma por [lejos] y, de
     * noche, la luz de gas que le llega ([calida]). La sombra de día lleva el rebote cálido de la piedra; a contraluz, lo
     * que mira al sol bajo se dora.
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
