package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Rayo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.luna
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Estacion
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Desde dónde se mira Gergovia: desde el claro del manantial, a 1.65 m del suelo, mirando al norte **[Diseño propio]**.
 * El horizonte de la llanura va a la altura [H]; [F] es la distancia focal (un metro a [F] metros mide un punto del
 * lienzo).
 *
 * El suelo del claro baja hacia la cabaña y el robledal: lo cercano se pinta a su escala en el lienzo (un metro mide
 * unos 85 puntos en la línea del gato, a 3.5 m; unos 30 en la yegua y la cabaña, a 10 m, con el suelo 1.5–2 m más bajo;
 * unos 14 en las vacas del prado, a 20 m). La meseta y la llanura se pintan en el lienzo.
 */
internal object CamaraGalia {
    const val H = 119f
    const val F = 300f
    const val CX = 190f

    /**
     * Hacia dónde está el sol, en grados desde el frente (0, al norte, delante; 90, a la derecha; 180, a la espalda),
     * por horas **[Aproximación]**: sale por la derecha (el lado del río), pasa a la espalda a mediodía y baja por la
     * izquierda y algo por delante, detrás de la meseta. A las 7 viene de la derecha y un poco de atrás (el flanco y la
     * muralla, encendidos; el lado izquierdo, en sombra); a las 17:30, de la izquierda y por delante (la meseta, a
     * contraluz, con el canto encendido y su sombra hacia la llanura); se pone detrás de la meseta.
     */
    private val RUMBO = listOf(5.6f to 70f, 7f to 95f, 10f to 140f, 13f to 180f, 15f to 215f, 16.5f to 255f, 17.5f to 290f, 18.5f to 312f, 19.5f to 326f, 20.4f to 338f)

    fun rumbo(h: Float): Float {
        val i = RUMBO.indexOfLast { it.first <= h }
        if (i < 0) return RUMBO.first().second
        val a = RUMBO[i]; val b = RUMBO.getOrNull(i + 1) ?: return a.second
        return a.second + (b.second - a.second) * ((h - a.first) / (b.first - a.first))
    }

    /** La altura del sol a la hora [h] (de 5.6 a 20.4), en grados: baja por la mañana y por la tarde, 62° a mediodía. */
    fun alturaDelDia(h: Float): Float = maxOf(1.5f, 62f * sin(PI.toFloat() * ((h - 5.6f) / 14.8f).coerceIn(0f, 1f)).coerceAtLeast(0f).pow(1.6f))

    /**
     * La altura del sol en este cuadro, en grados **[Aproximación]**: la de siempre ([alturaDelDia]), algo más baja por
     * la tarde (hasta 8° menos a las 17:30), para que la luz de la tarde sea rasante, como el disco del motor a esa hora.
     */
    fun altura(h: Float): Float = maxOf(1.5f, alturaDelDia(h) - 8f * ((h - 13f) / 4.5f).coerceIn(0f, 1f))

    /** La hora del sol (de 5.6 a 20.4) por dónde va en el cielo. */
    fun horaDelSol(l: Luces): Float = 5.6f + 14.8f * ((0.86f - l.solX) / 0.52f)

    /** Cuánto alumbra la luna, de 0 (de día, sin luna o cubierto) a 1. */
    fun luna(l: Luces): Float = if (l.lunaAltura <= 0.05f) 0f else ((l.noche - 0.45f) / 0.3f).coerceIn(0f, 1f) * ((0.62f - l.nublado) / 0.3f).coerceIn(0f, 1f)

    /** El color de las sombras: azul violeta, el de la humedad de la Galia. */
    val SOMBRA = Color(0xFF7A7EB4)

    /**
     * El sol (o la luna) de este momento: hacia dónde está ([dir], en el mundo: x a la derecha, y arriba, z hacia el
     * fondo), el [rayo] para las capas de sombra y cuánto marca ([fuerza], de 0 a 1).
     */
    class Sol(val dir: V3, val rayo: Rayo, val luna: Boolean, val fuerza: Float) {
        /** De −1 (de espaldas a la luz) a 1 (de cara), para una cara con la normal [n]. */
        fun t(n: V3): Float {
            val m = sqrt(n.x * n.x + n.y * n.y + n.z * n.z).coerceAtLeast(1e-4f)
            return (((n.x * dir.x + n.y * dir.y + n.z * dir.z) / m - 0.08f) / 0.8f).coerceIn(-1f, 1f)
        }

        /** Lo bajo que va el sol: 1 en el horizonte, 0 desde unos 30°. De noche, 0. */
        val bajo: Float get() = if (luna) 0f else (1f - dir.y / 0.5f).coerceIn(0f, 1f)

        /** Si está por delante (y la meseta, a contraluz). */
        val delante: Float get() = if (luna) 0f else (dir.z / 0.35f).coerceIn(0f, 1f)
    }

    fun sol(l: Luces): Sol {
        val base = Rayo(l)
        if (base.fuerza > 0.05f || l.noche < 0.55f) {
            val h = horaDelSol(l)
            val az = Math.toRadians(rumbo(h).toDouble()); val el = Math.toRadians(altura(h).toDouble())
            val dir = V3((sin(az) * cos(el)).toFloat(), sin(el).toFloat(), (cos(az) * cos(el)).toFloat())
            val color = lerp(SOMBRA, base.color, 0.3f)
            return Sol(dir, rayoDe(dir, base.fuerza, color, base.contraste, base.dia), false, (base.fuerza / 0.72f).coerceIn(0f, 1f) * ((0.6f - l.nublado) / 0.3f).coerceIn(0f, 1f))
        }
        // La luna: desde su sitio en el cielo, delante y alta; corta y azul.
        val k = luna(l); val q = l.luna(H)
        val crudo = V3((q.x - CX) / F, (H - q.y) / F + 0.25f, 1f)
        val n = sqrt(crudo.x * crudo.x + crudo.y * crudo.y + 1f); val dir = V3(crudo.x / n, crudo.y / n, crudo.z / n)
        return Sol(dir, rayoDe(dir, 0.4f * k, Color(0xFF5E66AC), 0.3f + 0.4f * k, 0f), true, 0.45f * k)
    }

    private fun rayoDe(dir: V3, fuerza: Float, color: Color, contraste: Float, dia: Float): Rayo {
        val y = dir.y.coerceAtLeast(0.1f); val horiz = sqrt(dir.x * dir.x + dir.z * dir.z)
        val cruda = (dir.x * 1.8f).coerceIn(-1f, 1f); val lat = if (abs(cruda) < 0.35f) (if (cruda < 0f) -0.35f else 0.35f) else cruda
        val cot = (horiz / y).coerceIn(0.2f, 6f)
        return Rayo(dia = dia, lat = lat, cot = cot, tan = 1f / cot, ax = (-dir.x / y).coerceIn(-3f, 3f), ay = (0.3f * dir.z / y).coerceIn(-1.6f, 1.6f),
            fuerza = fuerza, color = color, contraste = contraste)
    }

    /**
     * Dónde se ve el disco del sol en el lienzo, o null si queda a la espalda. Fuera del cuadro por un lado (por la
     * mañana, a la derecha; por la tarde, a la izquierda), se pone justo pasado el borde, para que su resplandor entre.
     */
    fun solEnElCielo(l: Luces): Offset? {
        if (l.solAltura < -0.2f) return null
        val h = horaDelSol(l); val az = rumbo(h); val rel = if (az > 180f) az - 360f else az
        if (abs(rel) > 112f) return null
        val el = Math.toRadians(altura(h).toDouble())
        if (abs(rel) > 30f) {
            val x = if (rel > 0f) ANCHO + 6f + 0.5f * (rel - 30f) else -6f - 0.5f * (-rel - 30f)
            return Offset(x, H - F * tan(el).toFloat() * 0.8f)
        }
        val ra = Math.toRadians(rel.toDouble())
        return Offset(CX + F * tan(ra).toFloat(), H - F * (tan(el) / cos(ra)).toFloat())
    }

    /** La luz para pintar los astros y las nubes: la misma, con el sol en su sitio de esta cámara (o sin sol). */
    fun lucesDelCielo(l: Luces): Luces {
        val p = solEnElCielo(l)
        return Luces(alto = l.alto, medio = l.medio, bajo = l.bajo, ambiente = l.ambiente, bruma = l.bruma, brumaFuerza = l.brumaFuerza,
            solX = (p?.x ?: 0f) / ANCHO, solAltura = if (p == null || l.solAltura < 0.02f) l.solAltura else 1f - p.y / H, solColor = l.solColor,
            solFuerza = if (p == null) 0f else l.solFuerza, lunaX = l.lunaX, lunaAltura = l.lunaAltura, estrellas = l.estrellas,
            noche = l.noche, nublado = l.nublado, eclipse = l.eclipse)
    }
}

/**
 * Todo lo que un plano necesita saber del momento: la luz, el sol de esta cámara, el tiempo, la estación y las nieblas.
 * Con [ligera] (la parte viva) no hace más cuentas de las que hacen falta.
 */
internal class VistaGalia(val m: Momento, val ligera: Boolean = false) {
    val l: Luces = EscenaGalia.luces(m)
    val cielo: Luces = CamaraGalia.lucesDelCielo(l)
    val sol: CamaraGalia.Sol = CamaraGalia.sol(l)
    val r: Rayo = sol.rayo
    val p = Pincel(l, r, 0f, ColorGalia.LUMBRE)
    /**
     * Lo dorada que es la luz, de 0 a 1 **[Diseño propio]**: la del sol bajo (desde unos 34° de altura hasta el
     * horizonte), con el cielo abierto; la de la tarde entera, la de la mañana a medias (la mañana es la de la niebla).
     */
    val dorada: Float = if (sol.luna) 0f else {
        val alto = Math.toDegrees(asin(sol.dir.y.coerceIn(-1f, 1f).toDouble())).toFloat()
        (((34f - alto) / 18f).coerceIn(0f, 1f) * sol.fuerza * (if (sol.dir.x < 0f) 1f else 0.5f)).coerceIn(0f, 1f)
    }
    /** La altura del sol en este cuadro, en grados (de noche, 0). */
    val alturaDelSol: Float = if (sol.luna) 0f else Math.toDegrees(asin(sol.dir.y.coerceIn(-1f, 1f).toDouble())).toFloat()
    /**
     * Cuánto es de ocaso **[Diseño propio]**: 0 con el sol a 13° o más; 1 con el sol a 3° (el cielo ya de ocaso). Solo
     * entonces la meseta a contraluz se va al violeta con el canto encendido; antes, su cara en sombra es verde fría.
     */
    val ocaso: Float = if (sol.luna) 0f else ((13f - alturaDelSol) / 10f).coerceIn(0f, 1f) * (0.3f + 0.7f * sol.fuerza)
    /** Cuánto queda la meseta a contraluz, sin luz directa en su cara: con el sol por delante y por debajo de unos 40°. */
    val contraluz: Float = if (sol.luna) 0f else sol.delante * ((40f - alturaDelSol) / 16f).coerceIn(0f, 1f) * (0.4f + 0.6f * sol.fuerza)
    /** Cuánto se tiende por la tarde la sombra de la meseta sobre el prado y la llanura (0, nada; 1, larga). */
    val tarde: Float = if (sol.luna) 0f else (-sol.dir.x / 0.6f).coerceIn(0f, 1f) * (1f - sol.dir.y / 0.55f).coerceIn(0f, 1f)
    val clima: Clima = m.ficha.clima
    val noche: Float = l.noche
    val estacion: Estacion = m.ficha.estacion
    val hora: Float = m.hora.toFloat()
    val niebla: Float = EscenaGalia.nieblaDeLaManana(m)
    val nieve: Float = EscenaGalia.nieveEnElSuelo(m)
    val montesBlancos: Float = EscenaGalia.nieveEnLosMontes(m)
    val viento: Float = m.viento
    /** Cuánto marca la luz del sol (o de la luna) en las caras de las cosas: poco con el cielo cubierto. */
    val marca: Float = 0.3f + 0.7f * sol.fuerza
    /** Las lumbres encendidas, de 0 a 1: de noche, y algo al anochecer. */
    val lumbres: Float = ((noche - 0.25f) / 0.5f).coerceIn(0f, 1f)
    /** La luz que sale por la puerta de la escuela: la de las lumbres, salvo el día de luto, con la puerta cerrada. */
    val puerta: Float = if (EscenaGalia.cabanaCerrada(m)) 0f else lumbres

    /** El color de una cara con la normal [n] (en el mundo) y el color propio [c], a [lejos]. */
    fun cara(c: Color, n: V3, lejos: Float = 0f): Color {
        val t = sol.t(n) * marca
        val base = p.por(c, t, lejos)
        return if (t > 0f && dorada > 0.01f) dorar(base, dorada * t * (1f - 0.45f * lejos)) else base
    }

    /** La misma cara, dentro de la sombra de algo (la de la meseta por la tarde): sin sol directo, con su forma. */
    fun caraEnSombra(c: Color, n: V3, lejos: Float = 0f): Color = p.por(c, -0.3f + 0.25f * sol.t(n) * marca, lejos)

    /** El oro de la luz baja sobre una cara que mira al sol: más rojo y más claro, menos azul. */
    private fun dorar(c: Color, k: Float): Color {
        val o = Color((c.red * 1.12f + 0.08f).coerceIn(0f, 1f), (c.green * 0.97f + 0.04f).coerceIn(0f, 1f), (c.blue * 0.68f).coerceIn(0f, 1f), c.alpha)
        return lerp(c, o, k.coerceIn(0f, 1f))
    }

    /**
     * Hasta dónde llega por la tarde la sombra de la meseta a la altura [y] del lienzo: lo que queda a la izquierda de esa x
     * está en sombra. En el prado del pie (desde y = 150) se tiende hacia la derecha tanto más cuanto más baja el sol; más
     * allá, en la llanura, se angosta hacia el horizonte hasta el pie del flanco. Sin tarde, nada (−999).
     */
    fun bordeDeLaSombra(y: Float): Float {
        if (tarde <= 0.02f) return -999f
        val prado = 150f + (40f + 170f * tarde) * (1f - 0.25f * ((y - 150f) / 52f).coerceIn(0f, 1f))
        if (y >= 150f) return prado
        val pie = flancoEn(y) + 3f
        val t = ((y - CamaraGalia.H) / (150f - CamaraGalia.H)).coerceIn(0f, 1f).pow(0.8f)
        return pie + (prado - pie) * t
    }

    /** La x del flanco derecho de la meseta a la altura [y]. */
    private fun flancoEn(y: Float): Float {
        val f = MesetaGalia.FLANCO
        val i = f.indexOfLast { it.y <= y }.coerceIn(0, f.size - 2)
        val a = f[i]; val b = f[i + 1]
        return a.x + (b.x - a.x) * ((y - a.y) / (b.y - a.y)).coerceIn(0f, 1f)
    }

    /** La sombra de la meseta entre las alturas [desde] y [hasta]: de [izq] hasta su borde (los puntos del polígono). */
    fun sombraDeLaMeseta(desde: Float, hasta: Float, izq: Float): List<Offset> {
        val n = 14
        return listOf(Offset(izq, desde)) + (0..n).map { i -> val y = desde + (hasta - desde) * i / n; Offset(bordeDeLaSombra(y), y) } + Offset(izq, hasta)
    }

    /** El mismo color, alumbrado por una lumbre con fuerza [k] (de 0 a 1). */
    fun alumbrado(base: Color, propio: Color, k: Float): Color {
        if (k <= 0.005f) return base
        val calido = Color(propio.red * ColorGalia.LUMBRE.red, propio.green * ColorGalia.LUMBRE.green, propio.blue * ColorGalia.LUMBRE.blue)
        return lerp(base, lerp(calido, ColorGalia.LUMBRE, 0.25f), k.coerceIn(0f, 1f))
    }

    /**
     * Dónde cae la sombra de un punto que está [alto] puntos por encima de su [pie], en un suelo a unos 10 m (el claro):
     * de lado según el sol, y hacia el fondo o hacia quien mira según esté detrás o delante. Corta con el sol muy bajo.
     */
    fun sombraDe(pie: Offset, alto: Float, prof: Float = 0.38f): Offset {
        val y = sol.dir.y.coerceAtLeast(0.24f)
        return pie + Offset(-sol.dir.x / y * alto, prof * sol.dir.z / y * alto)
    }
}
