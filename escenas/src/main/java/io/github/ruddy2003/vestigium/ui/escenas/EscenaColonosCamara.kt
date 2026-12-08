package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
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
import kotlin.math.tan

/**
 * Desde dónde se mira El Remanso (ronda de exteriores, la recomposición) **[Diseño propio]**: de pie en el escalón de la casa de Ruth, en lo
 * alto del pueblo, con los ojos a 1.65 m de su suelo, **de frente** al muro del este, con el horizonte en y = [H] y una focal
 * de [F]. Los ejes son los de quien mira, en metros: x a la derecha, y hacia arriba (0 en el suelo de su casa), z hacia
 * delante. Su patio llega hasta [BORDE]; ahí el altillo baja a la plaza, que sigue bajando hasta el pie del muro ([suelo]).
 * El muro cruza casi de frente, con una fuga leve (más lejos a la izquierda), y fuera queda el llano, un poco más bajo.
 */
internal object CamaraColonos {
    const val H = 92f
    const val F = 250f
    const val CX = 190f
    const val OJO = 1.65f
    /** Donde se acaba el patio de Ruth (z) y baja el altillo (en el lienzo, y ≈ 238). */
    const val BORDE = 2.83f
    /** La plaza junto al altillo y junto al muro (ronda de exteriores: el muro, más cerca, manda), y el llano de fuera. */
    const val PLAZA_ALTA = -2.4f
    const val PLAZA_BAJA = -2.7f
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

    /** El punto del patio de Ruth (y = 0) que se ve en [en] del lienzo. */
    fun enElPatio(en: Offset): V3 { val z = F * OJO / (en.y - H).coerceAtLeast(1f); return V3(xEn(en.x, z), 0f, z) }

    // ---------------------------------------------------------------- El muro

    const val MURO_X0 = -14f
    const val MURO_Z0 = 11.5f
    const val MURO_X1 = 14f
    const val MURO_Z1 = 10.1f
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

        /**
         * Como [cae], pero la sombra no pasa de [veces] la altura del punto **[Diseño propio]**: la de los edificios, la
         * torre y los animales con el sol bajo, para que no apaguen la plaza (el claro del cuadro). La del muro, no.
         */
        fun caeCorta(q: V3, suelo: Float, veces: Float = 1.2f): V3 {
            val alto = q.y - suelo
            val t = (alto / dir.y.coerceAtLeast(0.05f)).coerceAtMost(60f)
            val horiz = sqrt(dir.x * dir.x + dir.z * dir.z) * t
            val tt = if (horiz > veces * alto && horiz > 1e-4f) t * veces * alto / horiz else t
            return V3(q.x - dir.x * tt, suelo, q.z - dir.z * tt)
        }
    }

    /**
     * Hacia dónde está el sol respecto de quien mira, en grados (positivo, a la derecha) **[Aproximación]**: quien mira da
     * la cara al nordeste; por la mañana el sol viene de la derecha y un poco de enfrente, casi rasante al muro (el muro, a
     * contraluz, tiende su sombra larga hacia la izquierda y entra un metro largo en la plaza, sin llegar a la fogata);
     * pasa a la espalda a mediodía (detrás y un poco a la derecha) y por la tarde baja detrás y a la izquierda.
     */
    fun rumbo(h: Float): Float = 84f + 13.3f * (h - 7f)

    /**
     * La altura del sol aquí, en grados **[Aproximación]**: la de siempre ([alturaDelDia]), algo más alta por la mañana
     * (hasta 7° a las 7), para que la sombra del muro entre en la plaza sin taparla entera.
     */
    fun altura(h: Float): Float = alturaDelDia(h) + 7f * ((12f - h) / 5f).coerceIn(0f, 1f)

    /** La altura del sol a la hora [h] (de 5.6 a 20.4), en grados: baja por la mañana y por la tarde, 62° a mediodía. */
    fun alturaDelDia(h: Float): Float = maxOf(1.5f, 62f * sin(Math.PI.toFloat() * ((h - 5.6f) / 14.8f).coerceIn(0f, 1f)).pow(1.6f))

    /** La hora del sol (de 5.6 a 20.4) por dónde va en el cielo. */
    fun horaDelSol(l: Luces): Float = 5.6f + 14.8f * ((0.86f - l.solX) / 0.52f)

    /** Cuánto alumbra la luna, de 0 (de día, sin luna o cubierto) a 1. */
    fun luna(l: Luces): Float = if (l.lunaAltura <= 0.05f) 0f else ((l.noche - 0.45f) / 0.3f).coerceIn(0f, 1f) * ((0.62f - l.nublado) / 0.3f).coerceIn(0f, 1f)

    /** El color de las sombras de El Remanso: azul pizarra, no lila (la tierra roja rebota en ellas). */
    val SOMBRA = Color(0xFF7D88AA)

    fun sol(l: Luces): Sol {
        val base = Rayo(l)
        if (base.fuerza > 0.05f || l.noche < 0.55f) {
            val h = horaDelSol(l)
            val az = Math.toRadians(rumbo(h).toDouble()); val el = Math.toRadians(altura(h).toDouble())
            val dir = V3((sin(az) * cos(el)).toFloat(), sin(el).toFloat(), (cos(az) * cos(el)).toFloat())
            val color = lerp(SOMBRA, base.color, 0.25f)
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
     * Dónde se ve el disco del sol en el lienzo, o null si queda a la espalda. Por la mañana, cuando está a la derecha y
     * fuera del cuadro, se pone justo pasado el borde, para que su resplandor entre por la derecha (el contraluz).
     */
    fun solEnElCielo(l: Luces): Offset? {
        if (l.solAltura < -0.2f) return null
        val h = horaDelSol(l); val az = rumbo(h)
        if (az < -58f || az > 95f) return null
        val el = Math.toRadians(altura(h).toDouble())
        if (az > 52f) return Offset(ANCHO + 24f + 2.2f * (az - 52f), H - F * tan(el).toFloat() * 0.8f)
        val ra = Math.toRadians(az.toDouble())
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
     * Un canto de la casa de Ruth que tumba sombra: en el plano z = [fijo] (de x = [desde] a [hasta]) o, con [enX], en el
     * plano x = [fijo] (de z = [desde] a [hasta]), a [alto] metros sobre su suelo.
     */
    private class Canto(val enX: Boolean, val fijo: Float, val desde: Float, val hasta: Float, val alto: Float)

    /**
     * La casa de Ruth (ronda de exteriores) **[Diseño propio]**: el cuerpo, a la izquierda de quien mira y un poco por delante (de x = −12
     * a −1.7, con el frente en z = 1.2, el alero a 2.6 m y la cumbrera a 3.6 m en z = −2.4), y el tejadillo del escalón
     * sobre quien mira (de x = −1.7 a 3.2, hasta z = 1.3, a 2.35 m). Al mediodía el tejadillo deja en sombra la franja de
     * abajo del patio; por la tarde, con el sol detrás y a la izquierda, la casa tapa el patio entero y entra en la
     * plaza (hacia las seis pasa de la mitad y cruza la fogata); con el sol ya rasante, a la izquierda, se retira hacia la
     * derecha y la plaza se dora. La punta de la antena se queda con la última luz.
     */
    private val CANTOS = listOf(
        Canto(false, 1.2f, -12f, -1.7f, 2.6f), Canto(true, -1.7f, -6f, 1.2f, 2.6f),
        Canto(false, -2.4f, -12f, -1.7f, 3.6f), Canto(true, -1.7f, -3.4f, -1.4f, 3.6f),
        Canto(false, 1.3f, -1.7f, 3.2f, 2.35f), Canto(true, 3.2f, -0.5f, 1.3f, 2.35f),
    )

    /** La altura por debajo de la cual el punto (x, ·, z) queda en la sombra de la casa de Ruth (−99 si no hay). */
    fun sombraDeLaCasa(x: Float, z: Float, sol: Sol): Float {
        val d = sol.dir
        if (sol.luna || sol.fuerza <= 0.01f || d.y <= 0.02f) return -99f
        var h = -99f
        for (c in CANTOS) {
            // Lo que hay que andar hacia el sol, desde el punto, para llegar al plano del canto.
            val s = if (c.enX) (if (abs(d.x) < 1e-4f) -1f else (c.fijo - x) / d.x) else (if (abs(d.z) < 1e-4f) -1f else (c.fijo - z) / d.z)
            if (s <= 0f) continue
            val otro = if (c.enX) z + d.z * s else x + d.x * s
            if (otro > c.desde && otro < c.hasta) h = maxOf(h, c.alto - d.y * s)
        }
        return h
    }

    /**
     * La línea del suelo donde acaba la sombra de la casa, de izquierda a derecha, con el suelo [alSuelo]: la profundidad
     * más lejana en sombra en cada x del mundo de −16 a 12 (0.9 si no hay sombra en esa x), o null si no hay sombra.
     */
    fun lineaDeLaSombra(sol: Sol, alSuelo: (Float) -> Float): List<Offset>? {
        if (sol.luna || sol.fuerza <= 0.01f || sol.dir.z > -0.05f) return null
        val puntos = ArrayList<Offset>()
        var x = -16f
        while (x <= 12f) {
            fun dentro(z: Float) = alSuelo(z) < sombraDeLaCasa(x, z, sol)
            var lejos = 0.9f; var z = 0.9f
            while (z < 30f) { if (dentro(z)) lejos = z; z += 0.3f }
            if (lejos > 0.9f) { var a = lejos; var b = lejos + 0.3f; repeat(10) { val c = (a + b) / 2f; if (dentro(c)) a = c else b = c }; lejos = a }
            puntos += Offset(x, lejos)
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

    /** Cuánto es «la hora dorada», de 0 a 1: el sol bajo a la espalda, que dora el muro mientras el llano se apaga. */
    val ocaso: Float = if (!tarde || sol.dir.z > -0.1f) 0f else ((0.85f - sol.dir.y) / 0.3f).coerceIn(0f, 1f) * (sol.fuerza * 1.6f).coerceAtMost(1f)

    /** El incendio del muro (el 2 ago 2029) como luz, de 0 a 1: alumbra algo de día y mucho de noche ([FuegoColonos]). */
    val incendio: Float = if (muro == EscenaColonos.Muro.ARDE) 0.3f + 0.7f * noche else 0f

    /**
     * Cuánta lumbre le llega al punto (x, z) del mundo, de 0 a 1: la de la fogata, que se apaga de los 2 a los 9 m, o la
     * del incendio, que llega más lejos (de los 4 a los 18 m), la que más.
     */
    fun lumbreEn(x: Float, z: Float): Float {
        val f = if (lumbre <= 0.01f) 0f else lumbre * (1f - ((hypot(x - ClaroColonos.FOGATA.x, z - ClaroColonos.FOGATA.y) - 2f) / 7f).coerceIn(0f, 1f))
        val i = if (incendio <= 0.01f) 0f else incendio * (1f - ((hypot(x - FuegoColonos.EN.x, z - FuegoColonos.EN.y) - 4f) / 14f).coerceIn(0f, 1f))
        return maxOf(f, i)
    }

    /** De dónde le llega la lumbre al punto (x, z): de la fogata o del incendio, el que más le dé. */
    fun fuenteDeLumbre(x: Float, z: Float): Offset {
        if (incendio <= 0.01f) return ClaroColonos.FOGATA
        val f = if (lumbre <= 0.01f) 0f else lumbre * (1f - ((hypot(x - ClaroColonos.FOGATA.x, z - ClaroColonos.FOGATA.y) - 2f) / 7f).coerceIn(0f, 1f))
        val i = incendio * (1f - ((hypot(x - FuegoColonos.EN.x, z - FuegoColonos.EN.y) - 4f) / 14f).coerceIn(0f, 1f))
        return if (i > f) FuegoColonos.EN else ClaroColonos.FOGATA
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
        val tibia0 = if (calor <= 0.005f) base else lerp(base, l.tono(lerp(propio, rebote, 0.55f), lejos), calor)
        // De noche, la lumbre de la fogata **toca** lo que alumbra (la cara de las casas, el muro, la panza del tanque, los
        // animales): su color propio bajo la luz naranja, más cuanto más le llega.
        val fuego = if (calida > 0.01f && noche > 0.05f) (0.8f * calida * noche).coerceAtMost(0.82f) else 0f
        val tibia = if (fuego <= 0f) tibia0 else lerp(tibia0, Color((propio.red * 1.3f * LUMBRE.red).coerceAtMost(1f), (propio.green * 1.08f * LUMBRE.green).coerceAtMost(1f), (propio.blue * 0.8f * LUMBRE.blue).coerceAtMost(1f), propio.alpha), fuego)
        // A la hora dorada, lo que mira al sol bajo se dora (con su mismo valor, sin irse a crema).
        val oro = if (ocaso > 0.02f && t > 0f) 0.25f * ocaso * t.coerceAtMost(1f) * (1f - 0.6f * lejos) else 0f
        return if (oro <= 0.005f) tibia else lerp(tibia, dorado(tibia), oro)
    }

    /** El color [c] llevado al oro de la tarde con el mismo valor (y nunca más claro que un dorado medio). */
    fun dorado(c: Color): Color {
        val y = 0.3f * c.red + 0.59f * c.green + 0.11f * c.blue
        val f = minOf(y, 0.62f) * 0.97f / Y_ORO
        return Color((ORO.red * f).coerceIn(0f, 1f), (ORO.green * f).coerceIn(0f, 1f), (ORO.blue * f).coerceIn(0f, 1f), c.alpha)
    }

    private companion object {
        /** El oro de la tarde: un dorado medio, tostado. */
        val ORO = Color(0xFFC88A44)
        val Y_ORO = 0.3f * ORO.red + 0.59f * ORO.green + 0.11f * ORO.blue
        val LUMBRE = ColorColonos.LUMBRE
    }

    private fun gris(c: Color): Color { val y = 0.3f * c.red + 0.59f * c.green + 0.11f * c.blue; return Color(y, y, y, c.alpha) }

    /** La cara en la sombra de la casa (o de una nube): sin sol. */
    fun caraEnSombra(c: Color, n: V3, lejos: Float = 0f, calida: Float = 0f): Color = cara(c, n, lejos, calida, enSombra = true)
}

/** Si una cara plana con la normal [n] que pasa por [q] mira a quien mira. */
internal fun seVeColonos(q: V3, n: V3): Boolean = n.x * (0f - q.x) + n.y * (CamaraColonos.OJO - q.y) + n.z * (0f - q.z) > 0f

/** Un polígono del mundo en el lienzo. */
internal fun trazoColonos(puntos: List<V3>): Path = poligono(puntos.map { CamaraColonos.p(it) })
