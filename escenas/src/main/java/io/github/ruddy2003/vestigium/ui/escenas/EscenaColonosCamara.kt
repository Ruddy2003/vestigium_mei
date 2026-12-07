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
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Desde dónde se mira El Remanso (S21, la recomposición) **[Diseño propio]**: de pie en el escalón de la casa de Ruth, en lo
 * alto del pueblo, con los ojos a 1.65 m de su suelo, **de frente** al muro del este, con el horizonte en y = [H] y una focal
 * de [F]. Los ejes son los de quien mira, en metros: x a la derecha, y hacia arriba (0 en el suelo de su casa), z hacia
 * delante. Su patio llega hasta [BORDE]; ahí el altillo baja a la plaza, que sigue bajando hasta el pie del muro ([suelo]).
 * El muro cruza casi de frente, con una fuga leve (más lejos a la izquierda), y fuera queda el llano, un poco más bajo.
 */
internal object CamaraColonos {
    const val H = 100f
    const val F = 250f
    const val CX = 190f
    const val OJO = 1.65f
    /** Donde se acaba el patio de Ruth (z) y baja el altillo. */
    const val BORDE = 3.3f
    /** La plaza junto al altillo y junto al muro, y el llano de fuera. */
    const val PLAZA_ALTA = -2.2f
    const val PLAZA_BAJA = -3.0f
    const val LLANO = -3.4f

    // ---------------------------------------------------------------- La proyección

    /** El punto (x, y, z) en el lienzo. */
    fun p(x: Float, y: Float, z: Float): Offset { val zz = z.coerceAtLeast(0.2f); return Offset(CX + F * x / zz, H + F * (OJO - y) / zz) }
    fun p(v: V3): Offset = p(v.x, v.y, v.z)

    /** Cuántas unidades del lienzo mide un metro a la profundidad [z]. */
    fun k(z: Float): Float = F / z.coerceAtLeast(0.2f)

    /** La altura del suelo a la profundidad [z]: el patio, a nivel; la plaza, más abajo y bajando hacia el muro. */
    fun suelo(z: Float): Float = if (z <= BORDE) 0f else plaza(z)

    /** La plaza a la profundidad [z] (también bajo el altillo, donde no se ve). */
    fun plaza(z: Float): Float = PLAZA_ALTA + (PLAZA_BAJA - PLAZA_ALTA) * ((z - 5f) / 12f).coerceIn(0f, 1f)

    /** El punto del suelo en (x, z), a [alto] metros. */
    fun s(x: Float, z: Float, alto: Float = 0f): Offset = p(x, suelo(z) + alto, z)

    /** Lo lejos que está [z], de 0 (aquí) a 1 (el horizonte), para la bruma. */
    fun lejos(z: Float): Float = (z / 260f).coerceIn(0f, 1f)

    /** La profundidad del suelo de la plaza que se ve en la fila [y] del lienzo. */
    fun zDeLaPlaza(y: Float): Float {
        var z = F * (OJO - PLAZA_BAJA) / (y - H).coerceAtLeast(1f)
        repeat(3) { z = F * (OJO - plaza(z)) / (y - H).coerceAtLeast(1f) }
        return z
    }

    /** La x del mundo que cae en la columna [x] del lienzo a la profundidad [z]. */
    fun xEn(x: Float, z: Float): Float = (x - CX) * z / F

    // ---------------------------------------------------------------- El muro

    const val MURO_X0 = -16f
    const val MURO_Z0 = 18.6f
    const val MURO_X1 = 16f
    const val MURO_Z1 = 15.4f
    val MURO_LARGO = hypot(MURO_X1 - MURO_X0, MURO_Z1 - MURO_Z0)
    private val UX = (MURO_X1 - MURO_X0) / MURO_LARGO
    private val UZ = (MURO_Z1 - MURO_Z0) / MURO_LARGO
    /** La normal de la cara de dentro del muro: hacia quien mira, un poco a la izquierda. */
    val MURO_DENTRO = V3(UZ, 0f, -UX)

    /** El punto del muro a [s] metros de su punta izquierda, [adentro] metros hacia el pueblo: (x, z). */
    fun muro(s: Float, adentro: Float = 0f): Offset = Offset(MURO_X0 + UX * s + MURO_DENTRO.x * adentro, MURO_Z0 + UZ * s + MURO_DENTRO.z * adentro)

    /** El punto del muro en el lienzo, a [alto] metros sobre su pie. */
    fun enMuro(s: Float, alto: Float, adentro: Float = 0f): Offset { val q = muro(s, adentro); return p(q.x, plaza(q.y) + alto, q.y) }

    /** El [s] del muro que se ve en la columna [x] del lienzo. */
    fun sEnX(x: Float): Float = (F * MURO_X0 - (x - CX) * MURO_Z0) / ((x - CX) * UZ - F * UX)

    // ---------------------------------------------------------------- El sol y la luna

    /**
     * La luz que tumba las sombras: [dir], hacia ella, en los ejes de quien mira; [rayo], para las piezas del paisaje;
     * [fuerza], de 0 a 1, cuánto marca.
     */
    class Sol(val dir: V3, val rayo: Rayo, val luna: Boolean, val fuerza: Float) {
        /** De −1 (de espaldas a la luz) a 1 (de cara), para una cara con la normal [n]. */
        fun t(n: V3): Float = (((n.x * dir.x + n.y * dir.y + n.z * dir.z) - 0.08f) / 0.8f).coerceIn(-1f, 1f)

        /** Dónde cae en un suelo de altura [suelo] la sombra del punto [q] (sin pasar de 60 m). */
        fun cae(q: V3, suelo: Float): V3 {
            val t = ((q.y - suelo) / dir.y.coerceAtLeast(0.05f)).coerceAtMost(60f)
            return V3(q.x - dir.x * t, suelo, q.z - dir.z * t)
        }
    }

    /**
     * Hacia dónde está el sol respecto de quien mira, en grados (positivo, a la derecha) **[Aproximación]**: sale casi
     * enfrente, un poco a la derecha, se va a la derecha del cuadro hacia las ocho, pasa a la espalda a mediodía (a la
     * derecha y detrás) y se pone detrás, algo a la izquierda. La altura es la de siempre ([LuzColonos.altura]).
     */
    fun rumbo(h: Float): Float = 26f + 16f * (h - 7f)

    /** El color de las sombras de El Remanso: azul pizarra, no lila (la tierra roja rebota en ellas). */
    val SOMBRA = Color(0xFF7D88AA)

    fun sol(l: Luces): Sol {
        val base = Rayo(l)
        if (base.fuerza > 0.05f || l.noche < 0.55f) {
            val h = LuzColonos.horaDelSol(l)
            val az = Math.toRadians(rumbo(h).toDouble()); val el = Math.toRadians(LuzColonos.altura(h).toDouble())
            val dir = V3((sin(az) * cos(el)).toFloat(), sin(el).toFloat(), (cos(az) * cos(el)).toFloat())
            val color = lerp(SOMBRA, base.color, 0.25f)
            return Sol(dir, rayoDe(dir, base.fuerza, color, base.contraste, base.dia), false, (base.fuerza / 0.72f).coerceIn(0f, 1f) * ((0.6f - l.nublado) / 0.3f).coerceIn(0f, 1f))
        }
        // La luna: desde su sitio en el cielo, delante y alta; corta y azul.
        val k = LuzColonos.luna(l); val q = l.luna(H)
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

    /** Dónde se ve el disco del sol en el lienzo, o null si queda a un lado o a la espalda. */
    fun solEnElCielo(l: Luces): Offset? {
        if (l.solAltura < -0.2f) return null
        val h = LuzColonos.horaDelSol(l); val az = rumbo(h)
        if (az < -58f || az > 58f) return null
        val ra = Math.toRadians(az.toDouble()); val el = Math.toRadians(LuzColonos.altura(h).toDouble())
        return Offset(CX + F * tan(ra).toFloat(), H - F * (tan(el) / cos(ra)).toFloat())
    }

    /** La luz para pintar los astros: la misma, con el sol en su sitio de esta cámara (o sin sol, si no se ve). */
    fun lucesDelCielo(l: Luces): Luces {
        val p = solEnElCielo(l)
        return Luces(alto = l.alto, medio = l.medio, bajo = l.bajo, ambiente = l.ambiente, bruma = l.bruma, brumaFuerza = l.brumaFuerza,
            solX = (p?.x ?: 0f) / 380f, solAltura = if (p == null) l.solAltura else 1f - p.y / H, solColor = l.solColor,
            solFuerza = if (p == null) 0f else l.solFuerza, lunaX = l.lunaX, lunaAltura = l.lunaAltura, estrellas = l.estrellas,
            noche = l.noche, nublado = l.nublado, eclipse = l.eclipse)
    }

    // ---------------------------------------------------------------- La sombra de la casa de Ruth

    /**
     * La casa de Ruth queda a la espalda: su alero (a 3.2 m, en z = 0.8) y su cumbrera (a 4.8 m, en z = −3), de x = −14 a
     * 3.4. Por la tarde, con el sol detrás, su sombra baja por el patio, cruza la plaza y sube por el muro hasta dejar
     * encendidos solo el tanque de la torre y la punta de la antena **[Aproximación]**. Devuelve la altura por debajo de la
     * cual el punto (x, ·, z) queda en esa sombra (−99 si no hay).
     */
    fun sombraDeLaCasa(x: Float, z: Float, sol: Sol): Float {
        val d = sol.dir
        if (sol.luna || d.z > -0.05f || sol.fuerza <= 0.01f) return -99f
        var h = -99f
        for ((zc, yc) in BORDES_DE_LA_CASA) {
            val t = (z - zc) / -d.z
            val hx = x + d.x * t
            if (hx > -14f && hx < 3.4f) h = maxOf(h, yc - d.y * t)
        }
        return h
    }

    private val BORDES_DE_LA_CASA = listOf(0.8f to 3.2f, -3f to 4.8f)

    /**
     * La línea del suelo donde acaba la sombra de la casa, de izquierda a derecha, con el suelo [alSuelo]: la profundidad
     * en cada x del mundo de −16 a 4.5 (o null si no hay sombra).
     */
    fun lineaDeLaSombra(sol: Sol, alSuelo: (Float) -> Float): List<Offset>? {
        if (sol.luna || sol.dir.z > -0.05f || sol.fuerza <= 0.01f) return null
        val puntos = ArrayList<Offset>()
        var x = -16f
        while (x <= 5f) {
            fun dentro(z: Float) = alSuelo(z) < sombraDeLaCasa(x, z, sol)
            var a = 0.9f; var b = 80f
            if (!dentro(a)) { puntos += Offset(x, a); x += 0.75f; continue }
            if (dentro(b)) { puntos += Offset(x, b); x += 0.75f; continue }
            repeat(18) { val c = (a + b) / 2f; if (dentro(c)) a = c else b = c }
            puntos += Offset(x, a)
            x += 0.75f
        }
        return puntos
    }
}

/**
 * Lo que se calcula una vez por dibujo con la cámara nueva: las luces, el sol, lo de la ficha, y cómo se pinta una cara
 * según hacia dónde mira. [ligera] para la parte viva.
 */
internal class MiradaColonos(val m: Momento, ligera: Boolean = false) {
    val l = EscenaColonos.luces(m)
    val cielo = CamaraColonos.lucesDelCielo(l)
    val sol = CamaraColonos.sol(l)
    val r: Rayo = sol.rayo
    val p = Pincel(l, r)
    val noche = l.noche
    val dia = (1f - noche * 1.4f).coerceIn(0f, 1f)
    val clima: Clima = m.ficha.clima
    val lugar = EscenaColonos.lugar(m)
    val encierro = lugar == EscenaColonos.Lugar.ENCIERRO
    val asedio = lugar == EscenaColonos.Lugar.ASEDIO
    val muro = EscenaColonos.muro(m)
    val maiz = EscenaColonos.maiz(m)
    val torre = EscenaColonos.torre(m)
    val nieve = EscenaColonos.nieveEnElSuelo(m)
    val bombillas = HorasColonos.bombillas(m)
    val fogata = HorasColonos.fogata(m)
    val senales: Set<EscenaColonos.Senal> = if (ligera) emptySet() else EscenaColonos.senales(m)

    /** Cuánto alumbra la fogata, de 0 a 1 (de noche). */
    val lumbre: Float = when (fogata) {
        HorasColonos.Fogata.GRANDE -> 1f
        HorasColonos.Fogata.LLAMAS -> 0.8f
        HorasColonos.Fogata.BRASAS -> 0.5f
        HorasColonos.Fogata.HUMEA, HorasColonos.Fogata.APAGADA -> 0f
    } * noche

    /** Lo que sube la nieve sobre la plaza: en el encierro, 1.7 m (del muro solo asoma el borde; las casas, lomas). */
    val nieveAlta: Float = if (encierro) 1.7f else 0f

    /** El piso que se pisa hoy en la plaza a la distancia [z]: la tierra o, en el encierro, la nieve. */
    fun piso(z: Float): Float = CamaraColonos.plaza(z) + nieveAlta

    /** Si es la hora de la sombra de la casa (con el sol detrás). */
    val tarde: Boolean = !sol.luna && sol.dir.z < -0.05f && sol.fuerza > 0.01f

    /** Cuánto le llega la fogata al punto (x, z) del mundo, de 0 a 1: se apaga de los 2 a los 9 m. */
    fun lumbreEn(x: Float, z: Float): Float {
        if (lumbre <= 0.01f) return 0f
        val d = hypot(x - ClaroColonos.FOGATA.x, z - ClaroColonos.FOGATA.y)
        return lumbre * (1f - ((d - 2f) / 7f).coerceIn(0f, 1f))
    }

    /** El rebote cálido de la tierra roja en lo que da la espalda al sol: así las sombras no se van a lila. */
    private val rebote = lerp(ColorColonos.TIERRA, ColorColonos.LADRILLO, 0.35f)

    /**
     * El color de una cara con la normal [n] (en los ejes de quien mira): su lado de luz o de sombra con el sol de hoy, la
     * bruma por [lejos], el rebote de la tierra en la sombra de día y, de noche, la lumbre que le llega ([calida]).
     */
    fun cara(c: Color, n: V3, lejos: Float = 0f, calida: Float = 0f, enSombra: Boolean = false): Color {
        val t = if (enSombra) -0.55f else sol.t(n)
        // De noche los colores se apagan hacia el azul de la luna (la lumbre, no): sin verdes ni azules chillones.
        val propio = if (noche > 0.05f) lerp(c, gris(c), (0.55f * noche * (1f - calida)).coerceIn(0f, 1f)) else c
        val pin = if (calida > 0.01f) p.con(calida) else p
        val base = pin.por(propio, t, lejos)
        val calor = 0.2f * dia * (-t).coerceIn(0f, 1f) * (1f - 0.5f * lejos)
        return if (calor <= 0.005f) base else lerp(base, l.tono(lerp(propio, rebote, 0.55f), lejos), calor)
    }

    private fun gris(c: Color): Color { val y = 0.3f * c.red + 0.59f * c.green + 0.11f * c.blue; return Color(y, y, y, c.alpha) }

    /** La cara en la sombra de la casa (o de una nube): sin sol. */
    fun caraEnSombra(c: Color, n: V3, lejos: Float = 0f, calida: Float = 0f): Color = cara(c, n, lejos, calida, enSombra = true)
}

/** Si una cara plana con la normal [n] que pasa por [q] mira a quien mira. */
internal fun seVeColonos(q: V3, n: V3): Boolean = n.x * (0f - q.x) + n.y * (CamaraColonos.OJO - q.y) + n.z * (0f - q.z) > 0f

/** Un polígono del mundo en el lienzo. */
internal fun trazoColonos(puntos: List<V3>): Path = poligono(puntos.map { CamaraColonos.p(it) })
