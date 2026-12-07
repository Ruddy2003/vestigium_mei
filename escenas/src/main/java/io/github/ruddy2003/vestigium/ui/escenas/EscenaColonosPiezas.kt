package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Rayo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Lo que se calcula una vez por dibujo (las luces, el sol, la sombra de la tarde, lo de la ficha) y lo comparten todos los
 * planos. [ligera] para la parte viva, que no necesita las señales.
 */
internal class VistaColonos(val m: Momento, ligera: Boolean = false) {
    val l = EscenaColonos.luces(m)
    val sol: LuzColonos.Sol = LuzColonos.sol(m, l)
    val r: Rayo = sol.rayo
    val p = Pincel(l, r)
    val tarde: LuzColonos.Sombra = LuzColonos.tarde(m, l)
    val manana: LuzColonos.SombraDelMuro? = if (ligera) null else LuzColonos.sombraDelMuro(m, sol)
    val luna = LuzColonos.luna(l)
    val noche = l.noche
    val clima: Clima = m.ficha.clima
    val lugar = EscenaColonos.lugar(m)
    val muro = EscenaColonos.muro(m)
    val maiz = EscenaColonos.maiz(m)
    val torre = EscenaColonos.torre(m)
    val nieve = EscenaColonos.nieveEnElSuelo(m)
    val encierro = lugar == EscenaColonos.Lugar.ENCIERRO
    val asedio = lugar == EscenaColonos.Lugar.ASEDIO
    val bombillas = HorasColonos.bombillas(m)
    val senales: Set<EscenaColonos.Senal> = if (ligera) emptySet() else EscenaColonos.senales(m)

    /** La niebla, de 0 (nada) a 3 (cerrada, la que sube del arroyo): con nieve o lluvia, algo entre los planos. */
    val niebla: Int = when (clima) {
        Clima.NIEBLA -> 3
        Clima.NIEVE -> 2
        Clima.LLUVIA, Clima.TORMENTA, Clima.POLVO -> 1
        Clima.DESPEJADO, Clima.NUBES, Clima.VIENTO, Clima.SIN_CLIMA -> 0
    }

    /** Las sombras de las nubes de hoy a esta hora. */
    val nubes: List<LuzColonos.Mancha> = if (ligera) emptyList() else LuzColonos.nubes(m, l)
    /**
     * Cuánto es mediodía claro, de 0 a 1 (el sol por encima de 40° y sin nubes que lo tapen): con él, las sombras se
     * acortan y se ahondan, la tierra al sol se pone más roja y el cielo de arriba, más azul (`revision_3_colonos.md`, punto 3).
     */
    val mediodia: Float = if (sol.luna) 0f else ((LuzColonos.altura(LuzColonos.horaDelSol(l)) - 40f) / 15f).coerceIn(0f, 1f) * LuzColonos.cuantaDeSol(l)
    /** El incendio del muro como luz, o nada si no arde ([IncendioColonos.Foco]). */
    val incendio: IncendioColonos.Foco? = if (ligera) null else IncendioColonos.foco(m, noche)

    /** Cuánta sombra grande hay en [punto] (0 al sol, 1 en la sombra): la de la tarde que sube, la larga del muro por la mañana y la de las nubes. */
    fun sombraEn(punto: Offset): Float = maxOf(LuzColonos.sombraEn(tarde, punto), manana?.en(punto) ?: 0f, LuzColonos.enNube(nubes, punto) * 0.8f)

    /** El pincel de lo que está en [punto]: sin sol si la sombra grande lo cubre; de noche, con la bombilla o la lumbre si le llega. */
    fun pincelEn(punto: Offset, lumbre: Float = 0f): Pincel {
        val k = sombraEn(punto)
        val base = if (k <= 0.02f) p else Pincel(l, Rayo(r.dia, r.lat, r.cot, r.tan, r.ax, r.ay, r.fuerza * (1f - k), r.color, r.contraste * (1f - 0.55f * k)), 0f, p.lumbre)
        return if (lumbre > 0.01f) base.con(lumbre) else base
    }

    /** El sol que tumba las sombras arrojadas en [punto]: el de la vista, sin fuerza en la sombra grande. */
    fun rayoEn(punto: Offset): Rayo { val k = sombraEn(punto); return if (k <= 0.02f) r else Rayo(r.dia, r.lat, r.cot, r.tan, r.ax, r.ay, r.fuerza * (1f - k), r.color, r.contraste) }

    /**
     * El pincel de lo que está lejos (el muro, las casas, la plaza): solo con la sombra larga del muro de la mañana, porque
     * la de la tarde y las de las nubes las pone su capa por encima ([SombrasColonos.sombraQueSube], [LuzColonos.nubesQuePasan]).
     */
    fun pincelLejos(punto: Offset, lumbre: Float = 0f): Pincel {
        val k = manana?.en(punto) ?: 0f
        val base = if (k <= 0.02f) p else Pincel(l, Rayo(r.dia, r.lat, r.cot, r.tan, r.ax, r.ay, r.fuerza * (1f - k), r.color, r.contraste * (1f - 0.55f * k)), 0f, p.lumbre)
        // El incendio alumbra todo lo que tiene cerca, con su luz naranja (más que la lumbre de la fogata).
        val fuego = incendio?.cerca(punto) ?: 0f
        if (fuego > lumbre && fuego > 0.01f) return Pincel(base.l, base.r, fuego, FUEGO)
        return if (lumbre > 0.01f) base.con(lumbre) else base
    }

    /** El color de la luz del incendio en lo que alumbra. */
    private val FUEGO = Color(0xFFFF9448)

    /** Lo que pone el incendio en una cara con la normal [n] en [punto]: más si lo mira. */
    private fun conFuego(n: V3, punto: Offset, lumbre: Float): Float = maxOf(lumbre, incendio?.alumbra(n, punto) ?: 0f)

    /** Cuánto le da el sol (o la luna) a una cara con la normal [n] del mundo, de −1 a 1. */
    fun luzDe(n: V3): Float = sol.t(SitioColonos.normal(n))

    /** El color de una cara lejana con la normal [n] (en el mundo: este, arriba, norte) que está en [punto]. */
    fun cara(c: Color, n: V3, punto: Offset, lejos: Float = 0f, lumbre: Float = 0f): Color = pincelLejos(punto, conFuego(n, punto, lumbre)).por(c, luzDe(n), lejos)

    /** Lo mismo que [cara], para pintar muchas cosas de la misma cara. */
    fun pintaLejos(n: V3, punto: Offset, lejos: Float = 0f, lumbre: Float = 0f): (Color) -> Color {
        val pin = pincelLejos(punto, conFuego(n, punto, lumbre)); val luz = luzDe(n)
        return { c -> pin.por(c, luz, lejos) }
    }

    /** El color de una cara cercana (la milpa, la esquina, el escalón), que recibe con su pincel todas las sombras grandes. */
    fun caraCerca(c: Color, n: V3, punto: Offset, lejos: Float = 0f, lumbre: Float = 0f): Color = pincelEn(punto, lumbre).por(c, luzDe(n), lejos)

    /** Lo mismo que [caraCerca], para pintar muchas cosas de la misma cara. */
    fun pintaCerca(n: V3, punto: Offset, lejos: Float = 0f, lumbre: Float = 0f): (Color) -> Color {
        val pin = pincelEn(punto, lumbre); val luz = luzDe(n)
        return { c -> pin.por(c, luz, lejos) }
    }
}

/**
 * Desde dónde se mira y dónde está cada cosa. El cuadro es una cámara de agujero **[Diseño propio]**: de pie delante del
 * escalón de Ruth, con los ojos a 1.65 m del suelo de su casa, mirando al este-nordeste (62° desde el norte), con el
 * horizonte en y = 108 y una focal de 230 (un gran angular, como el de los demás cuadros al aire libre). El mundo va en
 * metros: E hacia el este, N hacia el norte, Y hacia arriba desde el suelo de su casa. **El pueblo está en un altillo**:
 * el suelo baja unos tres metros hacia el muro del este y el del norte ([suelo]); así el llano se ve por encima del muro.
 * La milpa va en un bajo, un palmo por debajo de la plaza ([enElBajo]), tras su bordo de piedra, en la esquina de abajo a
 * la derecha: su cerca cruza el cuadro en diagonal hacia el pie del muro.
 */
internal object SitioColonos {
    const val H = 108f
    const val F = 230f
    const val CX = 190f
    const val OJO = 1.65f
    const val CAIDA = 3.3f
    /** Lo que baja la milpa, tras su bordo de piedra, respecto de la plaza. */
    const val BANCAL = 0.35f
    /** Lo que baja de más el barrio de las casas, hacia el muro del norte: desde el escalón se ven sus techos. */
    const val BARRIO = 2.6f
    private val RUMBO = Math.toRadians(62.0)
    val SN = sin(RUMBO).toFloat()
    val CS = cos(RUMBO).toFloat()

    /**
     * **El pueblo va con sus ejes** (el este y el norte de verdad: los del muro, las casas y el sol), girados [GIRO] grados
     * hacia el este respecto de los del mundo (los de la cámara y la casa de Ruth): mirado con los ejes del pueblo, quien
     * mira lo hace hacia el nordeste (42°), y así el muro del este cruza el cuadro en diagonal, grande a la derecha.
     */
    const val GIRO = 20f
    private val GC = cos(Math.toRadians(GIRO.toDouble())).toFloat()
    private val GS = sin(Math.toRadians(GIRO.toDouble())).toFloat()

    /** El punto (este, norte) del pueblo en el mundo. */
    fun mundo(e: Float, n: Float): Offset = Offset(e * GC + n * GS, -e * GS + n * GC)

    /** El punto (este, norte) del mundo en el pueblo. */
    fun pueblo(e: Float, n: Float): Offset = Offset(e * GC - n * GS, e * GS + n * GC)

    /** Una dirección (este, arriba, norte) del pueblo en el mundo. */
    fun mundo(d: V3): V3 = V3(d.x * GC + d.z * GS, d.y, -d.x * GS + d.z * GC)

    /** Una dirección (este, arriba, norte) del mundo en el pueblo. */
    fun pueblo(d: V3): V3 = V3(d.x * GC - d.z * GS, d.y, d.x * GS + d.z * GC)

    /** El punto (este, norte) del pueblo a [alto] metros sobre el suelo, en el lienzo. */
    fun sp(e: Float, n: Float, alto: Float = 0f): Offset { val w = mundo(e, n); return s(w.x, w.y, alto) }

    /** Cuántas unidades mide un metro en el punto (este, norte) del pueblo. */
    fun kp(e: Float, n: Float): Float { val w = mundo(e, n); return k(w.x, w.y) }

    /** Un punto del pueblo en el mundo, con su altura (para las cosas que van como [V3]). */
    fun v3(e: Float, n: Float): V3 { val w = mundo(e, n); return V3(w.x, 0f, w.y) }

    /** La profundidad (metros hacia donde se mira) y lo que se aparta a la derecha de un punto del suelo. */
    fun hondo(e: Float, n: Float): Float = (e * SN + n * CS).coerceAtLeast(0.3f)
    fun lado(e: Float, n: Float): Float = e * CS - n * SN

    /** El punto del mundo (este, altura, norte) en el lienzo. */
    fun p(e: Float, y: Float, n: Float): Offset { val z = hondo(e, n); return Offset(CX + F * lado(e, n) / z, H + F * (OJO - y) / z) }

    /** El punto a [alto] metros sobre el suelo en (e, n). */
    fun s(e: Float, n: Float, alto: Float = 0f): Offset = p(e, suelo(e, n) + alto, n)

    /** Cuántas unidades del lienzo mide un metro en (e, n). */
    fun k(e: Float, n: Float): Float = F / hondo(e, n)

    /** Lo lejos que está (e, n), de 0 (aquí) a 1 (el horizonte), para la bruma. */
    fun lejos(e: Float, n: Float): Float = (hondo(e, n) / 220f).coerceIn(0f, 1f)

    /**
     * La altura del suelo en (e, n): el altillo de la casa de Ruth, que baja parejo hacia el muro **[Diseño propio]**, 3.3 m
     * en 30 m: el muro del este sale alto por la derecha (cerca, casi a nivel) y baja en fuga hasta la esquina del nordeste,
     * y ningún lomo tapa nada (la pendiente nunca pasa del ángulo con que se mira el suelo). **El barrio** de las casas
     * baja [BARRIO] metros más hacia el muro del norte (lejos del del este): así sus filas se escalonan y se ven sus techos
     * desde arriba, con las piedras (y se acaba antes del muro). La milpa, en su bajo. **Al pie del tramo en diagonal** del
     * muro del este el suelo baja [FOSO] metros más, en 2.5 m (la vereda de los guardias, bajo el andador): así el muro sale
     * grande por la derecha, con el llano por encima.
     */
    fun suelo(e: Float, n: Float): Float {
        val r = hypot(e - 1f, n - 3f)
        val t = ((r - 3.5f) / 30f).coerceIn(0f, 1f)
        val q = pueblo(e, n)
        val alMuro = esteEn(q.y) - q.x
        val barrio = ((q.y - 2f) / 8f).coerceIn(0f, 1f) * ((13f - q.x) / 4f).coerceIn(0f, 1f) * ((r - 3.5f) / 3f).coerceIn(0f, 1f) * (alMuro / 2.5f).coerceIn(0f, 1f)
        val foso = FOSO * (1f - alMuro / 2.5f).coerceIn(0f, 1f) * ((QUIEBRE_N - q.y) / 8f).coerceIn(0f, 1f)
        return -CAIDA * t - BARRIO * barrio - maxOf(BANCAL * enElBajo(e, n), foso)
    }

    /**
     * La cerca de la milpa, en el filo del bordo: empieza en [CERCA0] (abajo, hacia x = 262 del lienzo) y corre hacia
     * [CERCA_DIR] hasta el pie del tramo en diagonal del muro (hacia x = 356); el bajo queda hacia [CERCA_HACIA], la esquina
     * de abajo a la derecha. Así cruza el cuadro en diagonal y no corre hacia el ojo.
     */
    val CERCA0 = Offset(2.406f, 0.451f)
    val CERCA_DIR = Offset(0.9604f, -0.2786f)
    val CERCA_HACIA = Offset(-0.2786f, -0.9604f)

    /** Cuánto se mete (e, n) hacia la milpa desde el filo de la cerca, en metros (negativo: del lado de la plaza). */
    fun alaCerca(e: Float, n: Float): Float = (e - CERCA0.x) * CERCA_HACIA.x + (n - CERCA0.y) * CERCA_HACIA.y

    /**
     * Cuánto está (e, n) dentro del bajo de la milpa: 0 en la plaza, 1 abajo. El bordo, de 0.3 m, va del filo de la cerca
     * hacia dentro; junto al muro del este queda la vereda de los guardias, de metro y medio, a medio bajo (la del andador),
     * y otra alta junto al del sur.
     */
    fun enElBajo(e: Float, n: Float): Float {
        val d = alaCerca(e, n)
        if (d <= 0.05f) return 0f
        val q = pueblo(e, n)
        val junto = maxOf(0.3f, esteEn(q.y) - 1.6f - q.x)
        val k = minOf(d - 0.05f, junto, q.y - (MURO_SUR + 1.2f)) / 0.3f
        return k.coerceIn(0f, 1f)
    }

    /** Una normal del mundo (este, arriba, norte) en los ejes de quien mira (derecha, arriba, adelante). */
    fun normal(n: V3): V3 = V3(n.x * CS - n.z * SN, n.y, n.x * SN + n.z * CS)

    /** Si la cara vertical que pasa por (e, n) con la normal horizontal (ne, nn) mira a quien mira. */
    fun seVe(e: Float, n: Float, ne: Float, nn: Float): Boolean = ne * -e + nn * -n > 0f

    /** Un azar fijo (lo que no cambia con el día: las tablas del muro, las láminas de cada casa). */
    fun fijo(vararg partes: Any): Azar = Azar(Semilla.de("colonos", *partes))

    // ---------------------------------------------------------------- El muro

    /**
     * La cara de dentro del muro del este y del norte (N constante), y sus puntas, **en los ejes del pueblo**: el pueblo es
     * chico (del escalón al portón hay unos 19 m; a la esquina del nordeste, 33). **El muro del este se quiebra en el
     * portón** [Diseño propio]: del norte al portón corre recto (E = [MURO_E]); del portón al sur se mete hacia quien mira,
     * en diagonal, hasta la esquina del sureste (E = [MURO_E_SUR]). Así sale el doble de cerca por el borde derecho (de
     * y ≈ 141 a y ≈ 233, a 5.6 m) y baja en fuga hasta la esquina del nordeste, hacia x = 120, siempre bajo el horizonte.
     */
    const val MURO_E = 14.5f
    const val MURO_N = 31f
    const val MURO_SUR = -3f
    const val MURO_OESTE = -2f
    /** El portón, en el muro del este (de N = 11.65 a 13.75, hacia x = 215) y el hueco del este (a su derecha, más cerca) hasta `muro_este`. */
    const val PORTON_N = 12.7f
    const val PORTON_ANCHO = 2.1f
    const val HUECO_DESDE = 6.6f
    const val HUECO_HASTA = 10.2f
    const val MURO_E_SUR = 4.36f
    /** Donde se quiebra el muro del este: el poste del sur del portón. */
    const val QUIEBRE_N = PORTON_N - PORTON_ANCHO / 2f
    /** Lo que baja de más el suelo al pie del tramo en diagonal (la vereda de los guardias). */
    const val FOSO = 0.9f

    /** El este de la cara de dentro del muro del este en el norte [n] (en los ejes del pueblo). */
    fun esteEn(n: Float): Float = if (n >= QUIEBRE_N) MURO_E else MURO_E_SUR + (MURO_E - MURO_E_SUR) * (n - MURO_SUR) / (QUIEBRE_N - MURO_SUR)

    /** La línea del pie del muro en el lienzo, de la izquierda (el muro del norte, detrás de las casas) a la derecha. */
    val PIE_DEL_MURO: List<Offset> by lazy {
        val norte = (0..10).map { i -> val e = MURO_OESTE + (MURO_E - MURO_OESTE) * i / 10f; sp(e, MURO_N) }
        val este = (1..34).map { i -> val n = MURO_N + (MURO_SUR - MURO_N) * i / 34f; sp(esteEn(n), n) }
        norte + este
    }

    /** La altura del pie del muro en la columna [x] del lienzo. */
    fun pieDelMuro(x: Float): Float = TrazosValle.alturaEn(PIE_DEL_MURO, x)

    /** La línea de la mitad del muro del este (a 1.1 m), de la esquina del nordeste al borde derecho: el maíz no la pasa. */
    private val MEDIO_DEL_MURO: List<Offset> by lazy { (0..34).map { i -> val n = MURO_N + (MURO_SUR - MURO_N) * i / 34f; sp(esteEn(n), n, 1.1f) } }
    fun medioDelMuro(x: Float): Float = TrazosValle.alturaEn(MEDIO_DEL_MURO, x)

    /** Si el punto (este, norte) del mundo está dentro del muro, con [margen] metros. */
    fun dentro(e: Float, n: Float, margen: Float = 0f): Boolean {
        val q = pueblo(e, n); return q.x < esteEn(q.y) - margen && q.y < MURO_N - margen && q.y > MURO_SUR + margen
    }

    // ---------------------------------------------------------------- La plaza y lo alto (en el mundo)

    /** La fogata, en medio de la plaza, a unos 7.5 m: grande, con sus piedras, sus sillas y el barril de la radio. */
    val FOGATA = v3(6.0f, 4.7f)
    val FOGATA_EN: Offset get() = s(FOGATA.x, FOGATA.z)
    /** El poste de la campana, entre la plaza y la casa nueva, junto al camino del portón: cruza el horizonte. */
    val POSTE = v3(6.8f, 8.0f)
    const val POSTE_ALTO = 4.6f
    val BARRIL = v3(5.0f, 6.2f)

    /** La casa de la radio: su esquina de la antena y la antena (12.4 m, lo más alto del pueblo). */
    val ANTENA = v3(10.9f, 12.5f)
    const val ANTENA_ALTO = 9.6f
    /** La torre del agua, fuera del muro del este, junto al tubo que baja a los filtros. */
    val TORRE = v3(19.5f, 12.0f)
    const val TORRE_ALTO = 10.8f

    /** Lo alto que la sombra de la tarde deja para el final, en el lienzo. */
    val PUNTA_ANTENA: Offset get() = s(ANTENA.x, ANTENA.z, ANTENA_ALTO)
    val TECHO_TANQUE: Offset get() = s(TORRE.x, TORRE.z, TORRE_ALTO + 0.4f)
    val PUNTA_POSTE: Offset get() = s(POSTE.x, POSTE.z, POSTE_ALTO)
    val CUMBRE_MURO: Offset get() = sp(MURO_E, PORTON_N, 2.2f)
}

/**
 * Una caja puesta en el suelo (una casa de lámina, las trojes, el cuarto del generador): su centro ([e], [n]), su
 * [ancho] (a lo largo de su eje x), su [fondo], la altura de su alero delantero ([alto]) y cuánto sube el techo de un agua
 * hacia atrás ([caida]); [giro] en grados, desde el este hacia el norte. Sus puntos van en sus ejes (x a lo ancho, z a
 * lo hondo, y hacia arriba desde su suelo).
 */
internal class Caja(val e: Float, val n: Float, val ancho: Float, val fondo: Float, val alto: Float, giro: Float = 0f, val caida: Float = 0.4f, val pie: Float = 0f) {
    private val g = Math.toRadians(giro.toDouble()); private val cg = cos(g).toFloat(); private val sg = sin(g).toFloat()
    val base = SitioColonos.suelo(e, n) + pie
    fun en(x: Float, z: Float): Pair<Float, Float> = (e + x * cg - z * sg) to (n + x * sg + z * cg)
    fun p(x: Float, y: Float, z: Float): Offset { val (we, wn) = en(x, z); return SitioColonos.p(we, base + y, wn) }
    /** Una normal de sus ejes en el mundo (este, arriba, norte). */
    fun normal(nx: Float, ny: Float, nz: Float): V3 = V3(nx * cg - nz * sg, ny, nx * sg + nz * cg)
    /** Si su cara con la normal (nx, nz) se ve. */
    fun seVe(nx: Float, nz: Float): Boolean {
        val w = normal(nx, 0f, nz); val (ce, cn) = en(nx * ancho / 2f, nz * fondo / 2f)
        return SitioColonos.seVe(ce, cn, w.x, w.z)
    }
    /** La altura del techo en la profundidad [z] (de un agua: sube hacia atrás). */
    fun techo(z: Float): Float = alto + caida * (z / fondo + 0.5f)
    val hondo: Float get() = SitioColonos.hondo(e, n)
    /** Lo hondo de su punto (x, z). */
    fun hondoDe(x: Float, z: Float): Float { val (we, wn) = en(x, z); return SitioColonos.hondo(we, wn) }
    val k: Float get() = SitioColonos.k(e, n)
    val centro: Offset get() = p(0f, alto * 0.5f, 0f)
    val lejos: Float get() = SitioColonos.lejos(e, n)

    companion object {
        /** Una caja puesta con los ejes del pueblo: su centro y su [giro] (del este del pueblo hacia su norte). */
        fun enElPueblo(e: Float, n: Float, ancho: Float, fondo: Float, alto: Float, giro: Float = 0f, caida: Float = 0.4f, pie: Float = 0f): Caja {
            val w = SitioColonos.mundo(e, n); return Caja(w.x, w.y, ancho, fondo, alto, giro - SitioColonos.GIRO, caida, pie)
        }
    }

    /** Las cuatro caras de pared que se pueden ver, de la de atrás a la de delante: (nx, nz, cuatro esquinas a, b, c, d). */
    fun paredes(): List<Pair<V3, List<Offset>>> = buildList {
        val w = ancho / 2f; val f = fondo / 2f
        val caras = listOf(Triple(0f, -1f, listOf(-w to -f, w to -f)), Triple(1f, 0f, listOf(w to -f, w to f)), Triple(0f, 1f, listOf(w to f, -w to f)), Triple(-1f, 0f, listOf(-w to f, -w to -f)))
        for ((nx, nz, lados) in caras) if (seVe(nx, nz)) {
            val (a, b) = lados
            add(normal(nx, 0f, nz) to listOf(p(a.first, techo(a.second), a.second), p(b.first, techo(b.second), b.second), p(b.first, 0f, b.second), p(a.first, 0f, a.second)))
        }
    }

    /** El techo con su alero ([vuela] metros fuera de las paredes), como cuatro puntos del lienzo. */
    fun cubierta(vuela: Float = 0.25f): List<Offset> {
        val w = ancho / 2f + vuela; val f = fondo / 2f + vuela
        return listOf(p(-w, techo(-f), -f), p(w, techo(-f), -f), p(w, techo(f), f), p(-w, techo(f), f))
    }
}

/** Las piezas sueltas que usan varios planos: la lámina, las tablas, el humo quieto. */
internal object PiezasColonos {
    private val C = ColorColonos

    /**
     * Una pared de lámina en el cuadrilátero [q] (arriba izquierda, arriba derecha, abajo derecha, abajo izquierda): en
     * [paneles] paños de distintos orígenes (el gris galvanizado, el oxidado, el azul viejo, uno con pintura), con las
     * ondas verticales (si se ven: [k] unidades por metro), manchas de óxido y el filo de arriba más claro.
     */
    fun DrawScope.lamina(q: List<Offset>, color: (Color) -> Color, k: Float, az: Azar, paneles: Int = 3, propio: Color = C.LAMINA, ondas: Boolean = true) {
        val (a, b, c, d) = q
        val forma = poligono(q)
        drawPath(forma, color(propio))
        clipPath(forma) {
            // Los paños: cada uno de un color.
            var t0 = 0f
            for (i in 0 until paneles) {
                val t1 = if (i == paneles - 1) 1f else t0 + (1f - t0) / (paneles - i) * az.entre(0.7f, 1.3f)
                val tono = when (az.entero(5)) { 0 -> lerp(propio, C.OXIDO, az.entre(0.25f, 0.55f)); 1 -> lerp(propio, C.CAL, 0.18f); 2 -> lerp(propio, C.LAMINA_OSC, 0.3f); else -> propio }
                if (tono != propio) drawPath(poligono(lerpO(a, b, t0), lerpO(a, b, t1), lerpO(d, c, t1), lerpO(d, c, t0)), color(tono))
                // La costura del paño, oscura.
                if (i > 0) drawLine(color(C.LAMINA_OSC), lerpO(a, b, t0), lerpO(d, c, t0), 0.5f)
                t0 = t1
            }
            // Las ondas.
            val largo = (b - a).getDistance()
            if (ondas && k > 6f) {
                val paso = (0.16f * k).coerceAtLeast(1.4f); val n = (largo / paso).toInt().coerceAtMost(90)
                val oscura = color(lerp(propio, C.NEGRA, 0.3f)).copy(alpha = 0.35f); val clara = color(lerp(propio, Color.White, 0.25f)).copy(alpha = 0.3f)
                for (i in 1 until n) { val t = i / n.toFloat(); drawLine(if (i % 2 == 0) oscura else clara, lerpO(a, b, t), lerpO(d, c, t), (paso * 0.35f).coerceIn(0.35f, 1.4f)) }
            }
            // El óxido: chorreones desde los clavos de arriba y una mancha abajo.
            repeat(2 + az.entero(3)) {
                val t = az.real(); val top = lerpO(a, b, t); val bot = lerpO(d, c, t); val largoV = az.entre(0.15f, 0.6f)
                drawLine(color(C.OXIDO).copy(alpha = 0.5f), top, lerpO(top, bot, largoV), az.entre(0.6f, 1.6f) * (k / 20f).coerceIn(0.5f, 2.5f))
            }
            drawPath(poligono(lerpO(a, d, 0.82f), lerpO(b, c, 0.82f), c, d), color(lerp(C.OXIDO, C.TIERRA, 0.5f)).copy(alpha = 0.35f))
        }
        drawLine(color(lerp(propio, Color.White, 0.3f)).copy(alpha = 0.6f), a, b, (k * 0.03f).coerceIn(0.4f, 1.2f))
    }

    /** Un punto entre [a] y [b]. */
    fun lerpO(a: Offset, b: Offset, t: Float): Offset = Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)

    /** Un poste de madera de [a] a [b], con su lado de luz. */
    fun DrawScope.poste(a: Offset, b: Offset, grueso: Float, luz: Color, sombra: Color) {
        drawLine(sombra, a, b, grueso)
        drawLine(luz, a + Offset(-grueso * 0.2f, 0f), b + Offset(-grueso * 0.2f, 0f), grueso * 0.45f)
    }

    /** Un alambre que cuelga de [a] a [b] con su [caida]. */
    fun alambre(a: Offset, b: Offset, caida: Float): Path = Path().apply {
        moveTo(a.x, a.y)
        val m = Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f + caida)
        cubicTo(a.x + (m.x - a.x) * 0.6f, a.y + (m.y - a.y) * 1.2f, b.x + (m.x - b.x) * 0.6f, b.y + (m.y - b.y) * 1.2f, b.x, b.y)
    }

    /** Un trazo de [puntos] como línea. */
    fun linea(puntos: List<Offset>): Path = Path().apply { moveTo(puntos[0].x, puntos[0].y); for (q in puntos.drop(1)) lineTo(q.x, q.y) }

    /** La forma de un palo de [a] a [b], con [medio] de cada lado: justo lo pintado, no el cielo de al lado. */
    fun palo(a: Offset, b: Offset, medio: Float): Path {
        val d = b - a; val n = Offset(-d.y, d.x) / d.getDistance().coerceAtLeast(0.01f) * medio
        return poligono(a + n, b + n, b - n, a - n)
    }

    /** Un frasco-farol: el cristal con su mecha encendida (la luz amarilla «que no llega lejos»). */
    fun DrawScope.farol(q: Offset, alto: Float, encendido: Float, noche: Float) {
        drawRect(Color(0xFF6E6A5A).copy(alpha = 0.9f), Offset(q.x - alto * 0.3f, q.y - alto), androidx.compose.ui.geometry.Size(alto * 0.6f, alto))
        if (encendido > 0.01f) {
            drawCircle(ColorColonos.BOMBILLA.copy(alpha = (0.9f * encendido).coerceIn(0f, 1f)), alto * 0.28f, q + Offset(0f, -alto * 0.45f))
            resplandor(q + Offset(0f, -alto * 0.45f), alto * 4f, 0.5f * encendido * noche, ColorColonos.BOMBILLA)
        }
    }

    /** Una tira de tablas sobre un trazo (las tablas de la cerca, de una puerta). */
    fun DrawScope.tablaEntre(a: Offset, b: Offset, grueso: Float, c: Color) { drawLine(c, a, b, grueso); drawLine(Color.Black.copy(alpha = 0.18f), a + Offset(0f, grueso * 0.4f), b + Offset(0f, grueso * 0.4f), grueso * 0.25f) }

    /** Una raya de borde, para dar canto a una forma. */
    fun DrawScope.canto(forma: Path, c: Color, w: Float = 0.6f) = drawPath(forma, c, style = Stroke(w))
}
