package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Rayo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Clima
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * La paleta de la calle Page, corta y escrita aquí entera: la ciudad sobria, cálida y gastada, como una foto vieja. Mandan
 * los **grises cálidos** de la madera desteñida, con el **ocre**, la **crema** y el **salvia** apagados de las casas; el
 * **café** del poste y de la escalera, que es lo oscuro; y el **gris azulado** de la niebla. Lo vivo es chico: la puerta, los
 * papeles del poste y la casa pintada. Las tres tintas del cartel ([MAGENTA], [BERMELLON], [ULTRAMAR]) solo salen en los
 * papeles y en la noche de tinta. Las sombras, azul violeta.
 */
internal object ColorPsicodelia {
    val PERLA = Color(0xFFC3BDB2)
    val MOLDURA = Color(0xFFE9E1CF)
    val OCRE = Color(0xFFB59B72)
    /** El rojo óxido de la segunda casa pintada (`calle`): madera, no tinta. */
    val OXIDO = Color(0xFF9B5F4E)
    val SALVIA = Color(0xFF8F9C80)
    val CREMA = Color(0xFFDCCBA4)
    val PIZARRA = Color(0xFF7F8488)
    val AZUL_VERDE = Color(0xFF5F9298)
    /** La casa de «azules y verdes», la primera que se pinta: más honda y más apagada que la de la señora Petrakis. */
    val AZUL = Color(0xFF56758C)
    val TURQUESA = Color(0xFF6FC4B8)
    val AMARILLO = Color(0xFFEFCB6E)
    val PUERTA = Color(0xFF9A4530)
    val MADERA = Color(0xFF5B4333)
    val ESCALERA = Color(0xFF75503F)
    val GASTADO = Color(0xFFAF8C6C)
    /** La madera clara del cajón. */
    val PINO = Color(0xFFDDC08F)
    val TEJA = Color(0xFF524A48)
    val ASFALTO = Color(0xFF605D61)
    val ACERA = Color(0xFFC6BBA8)
    val ARBOL = Color(0xFF465646)
    /** La loma con las lluvias del invierno y la loma seca del verano. */
    val LOMA = Color(0xFF82966F)
    val LOMA_SECA = Color(0xFFBDA87A)
    val NIEBLA = Color(0xFFE6E9E8)
    val VIDRIO = Color(0xFF424B58)
    val VENTANA = Color(0xFFFFC36A)
    val AMBAR = Color(0xFFF3A447)
    val FAROL = Color(0xFFC6F5BC)
    val TINTA = Color(0xFF241C1C)
    /** Las sombras de la calle. */
    val SOMBRA = Color(0xFF8583AC)

    // Las tintas del cartel (las del tema, copiadas aquí: el cuadro no lee nada de la app).
    val MAGENTA = Color(0xFFFB5BA2)
    val BERMELLON = Color(0xFFFD7C5A)
    val ULTRAMAR = Color(0xFF7C8CFC)
    val NEGRO = Color(0xFF0F0C17)
    val PAPEL = Color(0xFFF3E9D6)
}

/**
 * Desde dónde se mira la calle Page **[Diseño propio]**: de pie en el rellano de la escalera de entrada de una casa, con los
 * ojos a [OJO] metros sobre la acera, mirando en tres cuartos hacia abajo de la cuesta, con las casas de la otra acera
 * enfrente. Los ejes son los de quien mira, en metros: x a la derecha, y hacia arriba, z hacia delante; el horizonte queda en
 * y = [H].
 *
 * Todo lo de la calle se da en **medidas de la calle** ([calle]): `s`, los metros calle abajo (hacia la izquierda y el fondo)
 * desde el punto que queda justo enfrente; `d`, los metros hacia la otra acera, y la altura, desde la acera de aquí en s = 0. El
 * suelo baja [PENDIENTE] metros por metro ([suelo]); las casas van a nivel, cada una un escalón más abajo que la anterior.
 */
internal object CamaraPsicodelia {
    const val H = 126f
    const val F = 230f
    const val CX = 215f
    const val OJO = 3.1f
    /** El rellano donde se está de pie, sobre la acera. */
    const val RELLANO = 1.2f
    const val PENDIENTE = 0.2f

    private const val RUMBO = 32.0
    private val SEN = sin(Math.toRadians(RUMBO)).toFloat()
    private val COS = cos(Math.toRadians(RUMBO)).toFloat()
    /** Hacia la otra acera, y calle abajo. */
    val CRUZA = V3(SEN, 0f, COS)
    val BAJA = V3(-COS, 0f, SEN)

    /** De aquí a allá: el bordillo de esta acera, el de la otra y la línea de las fachadas. */
    const val BORDILLO = 4.7f
    const val BORDILLO_LEJOS = 12.6f
    const val FACHADA = 16.5f
    /** Dónde acaba la cuesta. */
    const val FIN = 46f

    fun suelo(s: Float): Float = -PENDIENTE * s.coerceAtMost(FIN)
    fun calle(s: Float, d: Float, y: Float): V3 = V3(CRUZA.x * d + BAJA.x * s, y, CRUZA.z * d + BAJA.z * s)
    /** Una dirección de la calle ([s] calle abajo, [d] hacia la otra acera, [y] hacia arriba) en los ejes de quien mira. */
    fun rumboDe(s: Float, d: Float, y: Float): V3 = unidad(calle(s, d, y))

    fun p(v: V3): Offset { val z = v.z.coerceAtLeast(0.35f); return Offset(CX + F * v.x / z, H + F * (OJO - v.y) / z) }
    fun p(s: Float, d: Float, y: Float): Offset = p(calle(s, d, y))
    /** Un punto del suelo de la calle, [alza] metros por encima. */
    fun pie(s: Float, d: Float, alza: Float = 0f): Offset = p(s, d, suelo(s) + alza)
    fun trazo(vararg v: V3): Path = poligono(v.map { p(it) })
    /** Cuántas unidades del lienzo mide un metro a la profundidad [z]. */
    fun k(z: Float): Float = F / z.coerceAtLeast(0.35f)

    fun porPunto(a: V3, b: V3): Float = a.x * b.x + a.y * b.y + a.z * b.z
    fun unidad(a: V3): V3 { val n = sqrt(porPunto(a, a)).coerceAtLeast(1e-5f); return a * (1f / n) }
    /** Si una cara que pasa por [a] con la normal [n] mira hacia los ojos. */
    fun seVe(a: V3, n: V3): Boolean = n.x * -a.x + n.y * (OJO - a.y) + n.z * -a.z > 0f

    // ---------------------------------------------------------------- Las normales

    /** Las fachadas de enfrente: miran a esta acera. */
    val N_FACHADA = V3(-SEN, 0f, -COS)
    /** El costado de las casas que mira calle arriba (a la derecha). */
    val N_ARRIBA_DE_LA_CUESTA = V3(COS, 0f, -SEN)
    val N_CIELO = V3(0f, 1f, 0f)

    // ---------------------------------------------------------------- El sol y la luna

    /** La luz que tumba las sombras: [dir], hacia ella; [rayo], para las piezas del paisaje; [fuerza], cuánto marca. */
    class Sol(val dir: V3, val rayo: Rayo, val luna: Boolean, val fuerza: Float) {
        /** De −1 (de espaldas a la luz) a 1 (de cara), para una cara con la normal [n]. */
        fun t(n: V3): Float = ((porPunto(n, dir) - 0.05f) / 0.7f).coerceIn(-1f, 1f)
        /** El sol en medidas de la calle: cuánto viene de calle abajo, de la otra acera y de arriba. */
        val s = porPunto(dir, BAJA); val d = porPunto(dir, CRUZA)

        /** Dónde cae en la cuesta la sombra de un punto dado en medidas de la calle (s, d, altura). */
        fun cae(ps: Float, pd: Float, py: Float): Offset {
            val t = ((py + PENDIENTE * ps) / (dir.y + PENDIENTE * s).coerceAtLeast(0.06f)).coerceIn(0f, 60f)
            return Offset(ps - s * t, pd - d * t)
        }
        /** A qué altura (y en qué `s`) da en la línea de las fachadas la sombra de un punto de esta acera; null si no llega. */
        fun enFachada(ps: Float, pd: Float, py: Float): Offset? {
            if (d > -0.05f) return null
            val t = (FACHADA - pd) / -d; return Offset(ps - s * t, py - dir.y * t)
        }
    }

    private val RUMBOS = listOf(5f to 136f, 7f to 150f, 10f to 172f, 13f to 202f, 16f to 246f, 18.7f to 284f, 20.4f to 292f)

    /**
     * De dónde viene el sol, en grados desde el fondo (positivo, a la derecha) **[Aproximación]**: por la mañana, por encima
     * del hombro derecho, y pega en las fachadas de enfrente; a mediodía, alto y de la espalda; por la tarde, de calle abajo, y
     * las peina de lado. El disco solo se pinta a última hora, a la izquierda, sobre la loma ([EscenaPsicodelia.luces]).
     */
    fun rumbo(h: Float): Float {
        val i = RUMBOS.indexOfLast { it.first <= h }.coerceIn(0, RUMBOS.size - 2)
        val a = RUMBOS[i]; val b = RUMBOS[i + 1]
        return a.second + (b.second - a.second) * ((h - a.first) / (b.first - a.first)).coerceIn(0f, 1f)
    }

    /** La altura del sol a la hora [h], en grados: 56° a mediodía. */
    fun altura(h: Float): Float = maxOf(6f, 56f * sin(Math.PI.toFloat() * ((h - 5.6f) / 14.8f).coerceIn(0f, 1f)).pow(if (h < 13f) 1f else 1.7f))

    /** Cuánto alumbra la luna, de 0 (de día, sin luna o cubierto) a 1. */
    fun luna(l: Luces): Float = if (l.lunaAltura <= 0.05f) 0f else ((l.noche - 0.45f) / 0.3f).coerceIn(0f, 1f) * ((0.62f - l.nublado) / 0.3f).coerceIn(0f, 1f)

    /** El sol (o la luna) de las luces [l] a la hora [h]. */
    fun sol(l: Luces, h: Float): Sol {
        val base = Rayo(l)
        if (base.fuerza > 0.05f || l.noche < 0.55f) {
            val az = Math.toRadians(rumbo(h).toDouble()); val el = Math.toRadians(altura(h).toDouble())
            val dir = V3((sin(az) * cos(el)).toFloat(), sin(el).toFloat(), (cos(az) * cos(el)).toFloat())
            return Sol(dir, rayoDe(dir, base.fuerza, lerp(ColorPsicodelia.SOMBRA, base.color, 0.3f), base.contraste, base.dia), false,
                (base.fuerza / 0.72f).coerceIn(0f, 1f) * ((0.62f - l.nublado) / 0.3f).coerceIn(0f, 1f))
        }
        // La luna: alta y a la izquierda, sobre la loma; platea los tejados y las caras que miran calle abajo.
        val k = luna(l); val dir = unidad(V3(-0.62f, 0.62f, -0.18f))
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

/** Una luz encendida de noche: dónde está ([en], en los ejes de quien mira), su [color], su [fuerza] y a qué distancia pierde la mitad. */
internal class FocoPsicodelia(val en: V3, val color: Color, val fuerza: Float, val alcance: Float)

/** Lo que se calcula una vez por dibujo: las luces, el sol, la niebla, los focos y cómo se pinta una cara según hacia dónde mira. */
internal class VistaPsicodelia(val m: Momento) {
    val l: Luces = EscenaPsicodelia.luces(m)
    val sol = CamaraPsicodelia.sol(l, m.hora.toFloat())
    val r: Rayo = sol.rayo
    val p = Pincel(l, r)
    val noche = l.noche
    val dia = (1f - noche * 1.4f).coerceIn(0f, 1f)
    val clima: Clima = m.ficha.clima
    /** La niebla que ha entrado, de 0 a 1 ([EscenaPsicodelia.niebla]). */
    val niebla = EscenaPsicodelia.niebla(m)
    val mojado = EscenaPsicodelia.mojado(m)
    val casa = m.arco("casa")
    val carteles = m.arco("carteles")
    val david = EscenaPsicodelia.ventanaDeDavid(m)
    /** La luz negra de su cuarto, el nombre pintado de la lavandería, la tienda cerrada con tablas y la noche de los viernes. */
    val negra = m.con("luz_negra")
    val rotulo = EscenaPsicodelia.rotulo(m)
    val cerrada = EscenaPsicodelia.tiendaCerrada(m)
    val humo = EscenaPsicodelia.deHumo(m)
    /** La noche de tinta: el cuadro entero, en tres tintas planas ([TintaPsicodelia]). */
    val tinta = EscenaPsicodelia.deTinta(m)
    val focos: List<FocoPsicodelia> = if (noche < 0.05f && !tinta) emptyList() else FOCOS + (if (!david) emptyList() else listOf(if (negra) LAMPARA_NEGRA else LAMPARA))

    /** El color de la niebla ahora: arriba le da la luz del cielo; abajo se queda en sombra. */
    val nieblaLuz: Color = lerp(lerp(l.tono(ColorPsicodelia.NIEBLA), l.solColor, 0.34f * rasante() * (1f - noche)), l.bajo, 0.18f)
    val nieblaSombra: Color = lerp(lerp(l.tono(lerp(ColorPsicodelia.NIEBLA, ColorPsicodelia.SOMBRA, 0.85f)), l.bruma, 0.18f), l.medio, 0.22f)

    /** Cuánto dora la luz tendida de las primeras y las últimas horas, de 0 a 1. */
    fun rasante(): Float = if (sol.luna) 0f else (1f - sol.dir.y / 0.45f).coerceIn(0f, 1f) * (sol.fuerza * 2f).coerceIn(0f, 1f)
    private val oro = rasante()

    /** Lo lejos que está algo a la profundidad [z], de 0 (aquí) a 1, con la niebla que haya entrado calle abajo. */
    fun lejos(z: Float): Float = ((z - 16f).coerceAtLeast(0f) / 62f + niebla * niebla * ((z - 20f).coerceAtLeast(0f) / 44f).coerceAtMost(0.62f)).coerceIn(0f, 1f)

    /**
     * El color de una cara [c] con la normal [n] que está en [en]: su luz o su sombra con el sol de hoy, la bruma de lo lejano
     * y, de noche, lo que le llega de cada foco. [enSombra], bajo un alero o en un hueco; [mate], cuánto se aclara al sol (el
     * asfalto, menos que la madera pintada).
     */
    fun cara(c: Color, n: V3, en: V3, lejos: Float = lejos(en.z), enSombra: Boolean = false, mate: Float = 1f): Color {
        if (tinta) return TintaPsicodelia.cara(this, c, n, en, enSombra)
        val propio = if (noche > 0.05f) lerp(c, gris(c), 0.35f * noche) else c
        val t = if (enSombra) -0.75f else sol.t(n).let { if (it > 0f) it * mate else it }
        val base = p.por(propio, t, lejos)
        // La sombra de día recoge el rebote cálido de la calle; con el sol tendido se queda violeta, que es lo que hace brillar el oro.
        val tibia = if (dia > 0f && t < 0f) lerp(lerp(base, l.tono(lerp(c, ColorPsicodelia.OCRE, 0.45f), lejos), 0.16f * dia * -t * (1f - oro)), VIOLETA.let { Color(c.red * it.red, c.green * it.green, c.blue * it.blue) }, 0.5f * oro * -t * (1f - lejos)) else base
        return encendida(if (oro > 0f && t > 0f) dorada(tibia, c, t, lejos) else tibia, c, n, en)
    }

    private fun dorada(base: Color, c: Color, t: Float, lejos: Float): Color {
        val s = l.solColor; val o = Color((c.red * s.red * 1.12f).coerceAtMost(1f), (c.green * s.green * 1.12f).coerceAtMost(1f), (c.blue * s.blue * 1.12f).coerceAtMost(1f))
        return lerp(base, lerp(o, l.bruma, 0.7f * lejos), (0.62f + 0.2f * oro) * oro * t.coerceAtMost(1f).pow(0.7f)).copy(alpha = base.alpha)
    }

    private fun encendida(base: Color, c: Color, n: V3, en: V3): Color {
        if (focos.isEmpty()) return base
        var rojo = base.red; var verde = base.green; var azul = base.blue
        for (f in focos) {
            val d = f.en - en; val dist = sqrt(CamaraPsicodelia.porPunto(d, d)).coerceAtLeast(0.2f)
            val lam = (0.12f + 0.88f * (CamaraPsicodelia.porPunto(n, d) / dist)).coerceIn(0f, 1f)
            val q = noche * f.fuerza * lam / (1f + (dist / f.alcance) * (dist / f.alcance))
            rojo += c.red * f.color.red * q; verde += c.green * f.color.green * q; azul += c.blue * f.color.blue * q
        }
        return Color(tope(rojo), tope(verde), tope(azul), base.alpha)
    }

    private fun tope(x: Float): Float = if (x <= 0.6f) x.coerceAtLeast(0f) else 0.6f + 0.36f * (1f - exp(-(x - 0.6f) / 0.36f))

    companion object {
        /** La sombra de las horas de sol tendido. */
        private val VIOLETA = Color(0xFF8A78A8)
        /** El farol de la otra acera, en el hueco que hay pasada la casa ocre, y el de más abajo. */
        const val FAROL_S = 17.2f
        const val FAROL_LEJOS_S = 35.6f
        const val FAROL_ALTO = 6.1f
        /** La lámpara de este porche, colgada del alero encima del cajón, en los ejes de quien mira. */
        val PORCHE = V3(1.2f, 3.9f, 2.5f)
        private fun farol(s: Float) = CamaraPsicodelia.calle(s, CamaraPsicodelia.BORDILLO_LEJOS + 0.1f, CamaraPsicodelia.suelo(s) + FAROL_ALTO - 0.2f)
        private val FOCOS = listOf(
            FocoPsicodelia(farol(FAROL_S), ColorPsicodelia.FAROL, 0.8f, 5.5f), FocoPsicodelia(farol(FAROL_LEJOS_S), ColorPsicodelia.FAROL, 0.7f, 6f),
            FocoPsicodelia(PORCHE, ColorPsicodelia.AMBAR, 1.05f, 2.3f),
        )
        /** La lámpara de la mesa de dibujo de David, que se derrama por la ventana. */
        private val LAMPARA = FocoPsicodelia(CamaraPsicodelia.calle(6.6f, 13.6f, 5.6f), ColorPsicodelia.VENTANA, 0.5f, 2.6f)

        private val LAMPARA_NEGRA = FocoPsicodelia(LAMPARA.en, DiasPsicodelia.LUZ_NEGRA, 0.6f, 2.6f)

        fun gris(c: Color): Color { val g = 0.3f * c.red + 0.59f * c.green + 0.11f * c.blue; return Color(g, g, g, c.alpha) }
    }
}
