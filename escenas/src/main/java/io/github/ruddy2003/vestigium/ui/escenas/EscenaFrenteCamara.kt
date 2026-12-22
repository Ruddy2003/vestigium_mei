package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Rayo
import io.github.ruddy2003.vestigium.vidas.Clima
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * La paleta del puerto de Halde, corta y escrita aquí entera: **ladrillo y óxido** cálidos, el **hueso** de la chapa del
 * Directorio, el **verde petróleo** casi negro del hierro, el **ámbar** de pilotos y ventanas, y el **turquesa** suave de
 * los vidrios y del radar, que de noche es el frío. El mármol y el bronce son solo del Directorio. Ni azul puro ni
 * magenta: las sombras son azul violeta apagado.
 */
internal object ColorFrente {
    val HUESO = Color(0xFFEFE6D2)
    val HUESO_VIEJO = Color(0xFFCFC0A2)
    val OXIDO = Color(0xFFB5561C)
    val OXIDO_HONDO = Color(0xFF743A22)
    val HIERRO = Color(0xFF22332F)
    val HIERRO_CLARO = Color(0xFF54706A)
    val LADRILLO = Color(0xFFB0573A)
    val LADRILLO_HONDO = Color(0xFF86412F)
    val LADRILLO_CLARO = Color(0xFFCB8259)
    val CHAPA = Color(0xFF75837E)
    val TIERRA = Color(0xFF754A38)
    val POLVO = Color(0xFFA26C4D)
    val HORMIGON = Color(0xFFA9A08E)
    val AGUA = Color(0xFF39776F)
    val AGUA_HONDA = Color(0xFF24565A)
    val AGUA_ORILLA = Color(0xFF9CC3AC)
    val ESCORIA = Color(0xFF7C5B52)
    val CRESTA = Color(0xFF7488A0)
    val AMBAR = Color(0xFFF2A33A)
    val VENTANA = Color(0xFFFFC56A)
    val VIDRIO = Color(0xFF8FF0D2)
    val PILOTO_ROJO = Color(0xFFD9372B)
    val MARMOL = Color(0xFFF6F3EB)
    val BRONCE = Color(0xFFA9814A)
    val TINTA = Color(0xFF12181A)
    /** La nieve de Halde, que «se pone gris antes de llegar al suelo». */
    val NIEVE = Color(0xFFDDE0E3)
    val NIEVE_EN_SOMBRA = Color(0xFF7686AE)
    /** Las sombras: azul violeta apagado; el rebote del polvo rojo las entibia. */
    val SOMBRA = Color(0xFF8583A8)
}

/**
 * Desde dónde se mira el puerto de Halde **[Diseño propio]**: de pie en el patio del desguace de Brun, con los ojos a [OJO]
 * metros del suelo, el horizonte en y = [H] y una focal de [F]. Los ejes son los de quien mira, en metros: x a la derecha,
 * y hacia arriba (0 en el suelo del patio), z hacia delante (el norte, donde está la Cresta). La grada va en diagonal: de la
 * proa del casco, cerca y a la izquierda, a la popa, lejos y a la derecha ([eje]). A la derecha de la grada, tras el borde del
 * patio, la dársena; al otro lado, el muelle y el pueblo, que sube.
 */
internal object CamaraFrente {
    const val H = 128f
    const val F = 340f
    const val CX = 190f
    const val OJO = 2.5f

    /** El agua de la dársena y del mar, por debajo del suelo del patio. */
    const val AGUA = -1.1f

    /** El punto (x, y, z) en el lienzo. */
    fun p(x: Float, y: Float, z: Float): Offset { val zz = z.coerceAtLeast(0.6f); return Offset(CX + F * x / zz, H + F * (OJO - y) / zz) }
    fun p(v: V3): Offset = p(v.x, v.y, v.z)

    /** Cuántas unidades del lienzo mide un metro a la profundidad [z]. */
    fun k(z: Float): Float = F / z.coerceAtLeast(0.6f)

    /** La x del mundo que cae en la columna [x] del lienzo a la profundidad [z]; y la altura que cae en la fila [y]. */
    fun xEn(x: Float, z: Float): Float = (x - CX) * z / F
    fun altoEn(y: Float, z: Float): Float = OJO - (y - H) * z / F

    /** La profundidad del suelo de altura [suelo] que se ve en la fila [y]. */
    fun zEn(y: Float, suelo: Float = 0f): Float = F * (OJO - suelo) / (y - H).coerceAtLeast(1f)

    /** Un punto del suelo del patio que se ve en ([x], [y]) del lienzo. */
    fun enElSuelo(x: Float, y: Float): V3 { val z = zEn(y); return V3(xEn(x, z), 0f, z) }

    /** Lo lejos que está [z], de 0 (aquí) a 1 (el horizonte), para la bruma. */
    fun lejos(z: Float): Float = (z / 520f).coerceIn(0f, 1f)

    // ---------------------------------------------------------------- La grada

    /** Hacia dónde va la grada (el rumbo del casco, de la proa a la popa): [GRADA_X] a la derecha y [GRADA_Z] al fondo. */
    private const val RUMBO = 30.0
    val GRADA_X = sin(Math.toRadians(RUMBO)).toFloat()
    val GRADA_Z = cos(Math.toRadians(RUMBO)).toFloat()
    /** El pie de la proa: donde empieza el eje de la grada. */
    val PROA = Offset(-10.2f, 21.5f)

    /** El eje de la grada, hacia la popa, y su derecha (el lado que da a la dársena y a quien mira). */
    val EJE = V3(GRADA_X, 0f, GRADA_Z)
    val DERECHA = V3(GRADA_Z, 0f, -GRADA_X)

    /** El punto de la grada a [t] metros de la proa, [u] a su derecha y a [alto] metros del suelo. */
    fun eje(t: Float, u: Float, alto: Float): V3 = V3(PROA.x + GRADA_X * t + GRADA_Z * u, alto, PROA.y + GRADA_Z * t - GRADA_X * u)

    /** Una dirección de la grada ([t] hacia la popa, [u] a la derecha, [v] hacia arriba) en los ejes de quien mira. */
    fun dir(t: Float, u: Float, v: Float): V3 = V3(GRADA_X * t + GRADA_Z * u, v, GRADA_Z * t - GRADA_X * u)

    fun porPunto(a: V3, b: V3): Float = a.x * b.x + a.y * b.y + a.z * b.z
    fun unidad(a: V3): V3 { val n = sqrt(porPunto(a, a)).coerceAtLeast(1e-5f); return a * (1f / n) }

    /** La normal de la cara que pasa por [a], [b] y [c], hacia el lado de [fuera] (una dirección). */
    fun normalDe(a: V3, b: V3, c: V3, fuera: V3): V3 {
        val u = b - a; val w = c - a
        val n = unidad(V3(u.y * w.z - u.z * w.y, u.z * w.x - u.x * w.z, u.x * w.y - u.y * w.x))
        return if (porPunto(n, fuera) < 0f) n * -1f else n
    }

    /** Si una cara que pasa por [a] con la normal [n] mira hacia los ojos. */
    fun seVe(a: V3, n: V3): Boolean = n.x * -a.x + n.y * (OJO - a.y) + n.z * -a.z > 0f

    // ---------------------------------------------------------------- El sol y la luna

    /** La luz que tumba las sombras: [dir], hacia ella; [rayo], para las piezas del paisaje; [fuerza], cuánto marca. */
    class Sol(val dir: V3, val rayo: Rayo, val luna: Boolean, val fuerza: Float) {
        /** De −1 (de espaldas a la luz) a 1 (de cara), para una cara con la normal [n]. */
        fun t(n: V3): Float = (((n.x * dir.x + n.y * dir.y + n.z * dir.z) - 0.08f) / 0.8f).coerceIn(-1f, 1f)

        /** Dónde cae en un suelo de altura [suelo] la sombra del punto [q], sin pasar de [veces] su altura. */
        fun cae(q: V3, suelo: Float = 0f, veces: Float = 2.2f): V3 {
            val alto = (q.y - suelo).coerceAtLeast(0f); val t = alto / dir.y.coerceAtLeast(0.05f)
            val horiz = sqrt(dir.x * dir.x + dir.z * dir.z) * t
            val tt = if (horiz > veces * alto && horiz > 1e-4f) t * veces * alto / horiz else t
            return V3(q.x - dir.x * tt, suelo, q.z - dir.z * tt)
        }
    }

    private val RUMBOS = listOf(5f to 80f, 7f to 88f, 13f to 122f, 16f to 164f, 18.7f to 188f, 21f to 206f)

    /**
     * De dónde viene la luz del sol, en grados desde el fondo (positivo, a la derecha) **[Aproximación]**: por la mañana,
     * de la derecha; a mediodía, de la derecha y de la espalda, de lleno en el costado del casco; por la tarde, de la
     * espalda y algo de la izquierda, para que el último sol se quede en el casco y el patio caiga en sombra. El disco va por donde lo ponen las [Luces], como en todas las escenas.
     */
    fun rumbo(h: Float): Float {
        val i = RUMBOS.indexOfLast { it.first <= h }.coerceIn(0, RUMBOS.size - 2)
        val a = RUMBOS[i]; val b = RUMBOS[i + 1]
        return a.second + (b.second - a.second) * ((h - a.first) / (b.first - a.first)).coerceIn(0f, 1f)
    }

    /** La altura del sol a la hora [h], en grados: 54° a mediodía. */
    fun altura(h: Float): Float = maxOf(5f, 54f * sin(Math.PI.toFloat() * ((h - 5.6f) / 14.8f).coerceIn(0f, 1f)).pow(1.2f))

    fun horaDelSol(l: Luces): Float = 5.6f + 14.8f * ((0.86f - l.solX) / 0.52f)

    /** Cuánto alumbra la luna, de 0 (de día, sin luna o cubierto) a 1. */
    fun luna(l: Luces): Float = if (l.lunaAltura <= 0.05f) 0f else ((l.noche - 0.45f) / 0.3f).coerceIn(0f, 1f) * ((0.62f - l.nublado) / 0.3f).coerceIn(0f, 1f)

    fun sol(l: Luces): Sol {
        val base = Rayo(l)
        if (base.fuerza > 0.05f || l.noche < 0.55f) {
            val h = horaDelSol(l)
            val az = Math.toRadians(rumbo(h).toDouble()); val el = Math.toRadians(altura(h).toDouble())
            val dir = V3((sin(az) * cos(el)).toFloat(), sin(el).toFloat(), (cos(az) * cos(el)).toFloat())
            return Sol(dir, rayoDe(dir, base.fuerza, lerp(ColorFrente.SOMBRA, base.color, 0.3f), base.contraste, base.dia), false,
                (base.fuerza / 0.72f).coerceIn(0f, 1f) * ((0.6f - l.nublado) / 0.3f).coerceIn(0f, 1f))
        }
        // La luna: alta, a la derecha y delante; corta y fría.
        val k = luna(l); val dir = V3(0.42f, 0.72f, 0.55f)
        return Sol(dir, rayoDe(dir, 0.35f * k, Color(0xFF5E66AC), 0.3f + 0.3f * k, 0f), true, 0.4f * k)
    }

    private fun rayoDe(dir: V3, fuerza: Float, color: Color, contraste: Float, dia: Float): Rayo {
        val y = dir.y.coerceAtLeast(0.1f); val horiz = sqrt(dir.x * dir.x + dir.z * dir.z)
        val cruda = (dir.x * 1.8f).coerceIn(-1f, 1f); val lat = if (abs(cruda) < 0.35f) (if (cruda < 0f) -0.35f else 0.35f) else cruda
        val cot = (horiz / y).coerceIn(0.2f, 6f)
        return Rayo(dia = dia, lat = lat, cot = cot, tan = 1f / cot, ax = (-dir.x / y).coerceIn(-3f, 3f), ay = (0.3f * dir.z / y).coerceIn(-1.6f, 1.6f),
            fuerza = fuerza, color = color, contraste = contraste)
    }
}

/** Una luz encendida de noche: dónde está ([en], en metros), su [color], su [fuerza] y a qué distancia pierde la mitad. */
internal class FocoFrente(val en: V3, val color: Color, val fuerza: Float, val alcance: Float)

/** Lo que se calcula una vez por dibujo: las luces, el sol, los focos y cómo se pinta una cara según hacia dónde mira. */
internal class VistaFrente(val m: Momento) {
    val l: Luces = m.luces()
    val sol = CamaraFrente.sol(l)
    val r: Rayo = sol.rayo
    val noche = l.noche
    val dia = (1f - noche * 1.4f).coerceIn(0f, 1f)
    val clima: Clima = m.ficha.clima
    val casco = CascoFrente.estado(m.arco("casco"))
    val radar = EscenaFrente.radar(m)
    val relojeria = EscenaFrente.relojeria(m)
    val crucero = EscenaFrente.crucero(m)
    val patrulleras = EscenaFrente.patrulleras(m)
    val estacionEncendida = radar == EscenaFrente.Radar.ENCENDIDA

    /** El puerto parado: la noche del golpe no se enciende nada, ni en las grúas ni en el barrio. */
    val apagado = m.con("golpe")
    val nieve: Float by lazy(LazyThreadSafetyMode.NONE) { EscenaFrente.nieveEnElSuelo(m) }

    /** Lo que pone el calendario hoy, y cuántas chispas de la red hay pintadas. */
    val senales: Set<EscenaFrente.Senal> = EscenaFrente.senales(m)
    val pintadas: Int = EscenaFrente.pintadas(m)
    val ventanaDeTadeo = EscenaFrente.ventanaDeTadeo(m) && noche > 0.3f

    /** Qué parte de las ventanas del barrio está encendida. */
    val ventanas: Float = if (noche > 0.3f) EscenaFrente.ventanasDelBarrio(m) else 0f

    /** La Oficina selló la puerta del taller: mientras Tadeo está escondido. */
    val sellado = m.estado == "escondido"
    val taller = noche > 0.3f && EscenaFrente.tallerEncendido(m)
    val mojado: Float = when (clima) { Clima.LLUVIA, Clima.TORMENTA -> 1f; Clima.NIEBLA -> 0.5f; Clima.NIEVE -> 0.3f; else -> 0f }
    val p = Pincel(l, r)

    /** La lámpara del banco: apagada mientras él no está (escondido, o arriba en la Cresta). La noche del golpe es la única luz del puerto. */
    val lampara: Boolean = EscenaFrente.lampara(m)

    /** Cuánto alumbra la lámpara del banco: de noche, toda; y con el día cerrado de lluvia, tormenta o niebla, también se enciende. */
    val lumbre: Float = if (!lampara) 0f else maxOf(noche, when (clima) { Clima.TORMENTA -> 0.6f; Clima.LLUVIA, Clima.NIEBLA -> 0.42f; else -> 0f })

    /** Las dos luces de la noche: el reflector frío del desguace, en lo alto de la grúa, contra el casco; y el ámbar del banco. */
    val focos: List<FocoFrente> = when { noche < 0.05f -> emptyList(); else -> listOfNotNull(REFLECTOR.takeUnless { apagado }, LAMPARA.takeIf { lampara }, ANDAMIO.takeUnless { apagado }) }

    /** El color de la nieve: de noche, el azul claro de la nieve en sombra, que no compite con las luces. */
    val blanca: Color = lerp(ColorFrente.NIEVE, ColorFrente.NIEVE_EN_SOMBRA, noche)

    /** El color [c] de algo que mira al cielo, con la nieve que tenga encima ([cuanta], de 0 a 1). */
    fun nevado(c: Color, cuanta: Float = nieve): Color = if (cuanta <= 0.02f) c else lerp(c, blanca, 0.9f * cuanta)

    /**
     * El color de una cara [c] con la normal [n] que está en [en]: su luz o su sombra con el sol de hoy, la bruma de lo
     * lejano y, de noche, lo que le llega de cada foco.
     */
    fun cara(c: Color, n: V3, en: V3, lejos: Float = CamaraFrente.lejos(en.z), enSombra: Boolean = false): Color {
        val propio = if (noche > 0.05f) lerp(c, gris(c), 0.35f * noche) else c
        // El hierro y lo negro no se doran como la chapa clara: con el sol bajo siguen oscuros.
        val toma = if (rasante > 0f) 1f - (rasante * 2.6f).coerceIn(0f, 1f) * (1f - ((gris(c).red - 0.12f) / 0.34f).coerceIn(0f, 1f)) else 1f
        val t = if (enSombra) -0.7f else (sol.t(n).let { if (it > 0f) it * toma else it }).let { if (tarde > 0f && en.z < 9.6f && en.y < 4f) it + (-0.45f - it) * 0.85f * tarde else it }
        val base = p.por(propio, t, lejos)
        val tibia = if (dia > 0f) lerp(base, l.tono(lerp(c, ColorFrente.POLVO, 0.6f), lejos), 0.12f * dia * (if (enSombra) 1f else (-t).coerceIn(0f, 1f))) else base
        return encendida(if (rasante > 0f) dorada(tibia, c, t * toma, lejos) else tibia, c, n, en)
    }

    /** Cuánto dora la luz tendida de las primeras y las últimas horas, de 0 a 1. */
    val rasante: Float = if (sol.luna) 0f else (1f - sol.dir.y / 0.42f).coerceIn(0f, 1f) * (sol.fuerza * 2.4f).coerceIn(0f, 1f)

    /** Cuánto ha subido por el patio la sombra del cobertizo de la espalda, a última hora: 1, hasta el borde de la dársena. */
    val tarde: Float = if (sol.luna) 0f else (rasante * 2.6f).coerceIn(0f, 1f) * (-sol.dir.z / 0.24f).coerceIn(0f, 1f)

    /** Lo que mira al sol bajo toma su color: así, al amanecer y al atardecer, lo que manda sigue siendo lo más claro. */
    private fun dorada(base: Color, c: Color, t: Float, lejos: Float): Color {
        if (t <= 0f) return base
        val s = l.solColor; val oro = Color((c.red * s.red * 1.12f).coerceAtMost(1f), (c.green * s.green * 1.12f).coerceAtMost(1f), (c.blue * s.blue * 1.12f).coerceAtMost(1f))
        return lerp(base, lerp(oro, l.bruma, 0.7f * lejos), 0.6f * rasante * t).copy(alpha = base.alpha)
    }

    /** El color de un suelo: el del cielo, sin los focos (sus charcos de luz se pintan aparte). */
    fun piso(c: Color, z: Float): Color {
        val propio = if (noche > 0.05f) lerp(c, gris(c), 0.25f * noche) else c
        return p.por(propio, sol.t(V3(0f, 1f, 0f)) * (1f - noche), CamaraFrente.lejos(z))
    }

    /** Lo que suman los focos de la noche a una cara de color propio [c] que ya vale [base]. */
    fun encendida(base: Color, c: Color, n: V3, en: V3): Color {
        if (focos.isEmpty()) return base
        var rojo = base.red; var verde = base.green; var azul = base.blue
        for (f in focos) {
            val d = f.en - en; val dist = sqrt(d.x * d.x + d.y * d.y + d.z * d.z).coerceAtLeast(0.2f)
            val lam = ((n.x * d.x + n.y * d.y + n.z * d.z) / dist).coerceIn(0f, 1f)
            val q = noche * f.fuerza * lam / (1f + (dist / f.alcance) * (dist / f.alcance))
            rojo += c.red * f.color.red * q; verde += c.green * f.color.green * q; azul += c.blue * f.color.blue * q
        }
        return Color(tope(rojo), tope(verde), tope(azul), base.alpha)
    }

    /** Lo muy alumbrado no llega al blanco: por encima de 0,6 se frena poco a poco, para que la chapa conserve su color. */
    private fun tope(x: Float): Float = if (x <= 0.6f) x.coerceAtLeast(0f) else 0.6f + 0.36f * (1f - exp(-(x - 0.6f) / 0.36f))

    companion object {
        val REFLECTOR = FocoFrente(V3(4.4f, 7.5f, 12f), Color(0xFFCDF3E4), 1.45f, 24f)
        val LAMPARA = FocoFrente(V3(2.9f, 1.8f, 6.7f), Color(0xFFFFC060), 0.62f, 2.1f)
        val ANDAMIO = FocoFrente(V3(1.5f, 4.5f, 34f), Color(0xFFFFB25A), 0.6f, 6f)

        fun gris(c: Color): Color { val g = 0.3f * c.red + 0.59f * c.green + 0.11f * c.blue; return Color(g, g, g, c.alpha) }
    }
}
