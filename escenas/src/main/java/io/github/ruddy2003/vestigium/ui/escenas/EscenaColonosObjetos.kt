package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Cosa
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import io.github.ruddy2003.vestigium.vidas.Clima
import kotlin.math.sqrt

/**
 * Los doce objetos del día de Ruth, en la puerta de su casa (tanda S19). El día que tocan van **bien a la vista**: los
 * chicos, en el extremo derecho del escalón, junto a la puerta; los grandes, de pie en la tierra pisada, recostados en la
 * lámina entre la puerta y la esquina.
 *
 * - **Chicos** (nueve): la radio, la lata, el martillo, el farol, la mazorca, la revista, la cantimplora, la garrafa y la
 *   manta. Los dibujan [ChicosColonos], [ChicosColonos2] y [ChicosColonos3]. Van más grandes que los de verdad (cada uno
 *   dice cuánto) para que se lean a tamaño de teléfono **[Diseño propio]**. La manta va doblada sobre el tablón, con una
 *   punta colgando por su canto, y la ristra de mazorcas, tendida a lo largo del canto; la garrafa, de pie.
 * - **Grandes** ([GRANDES]): la azada (con la hoja en la tierra) y la escopeta, recostadas en la lámina, y el filtro (el barril
 *   sobre sus dos piedras, con su grifo y su jarro), un poco hacia fuera de la pared: entre el escalón, la cubeta y la
 *   pared no cabe. Los dibuja [GrandesColonos]; cada uno se entrega como [Cosa], con su silueta y su pie, y pinta él
 *   mismo su sombra en la tierra y en la lámina.
 * - **Lo que el cuadro ya tiene** ([YA_EN_EL_CUADRO]): la radio (la del pueblo, en el barril de la plaza los días de
 *   fiesta), el filtro (los barriles blancos de la orilla), la mazorca (la ristra del alero), el farol (el frasco-farol del
 *   alero), la lata (la maceta del escalón), el martillo y su frasco de clavos (en la piedra de enderezar clavos) y la
 *   manta vieja de la silla. **El cuadro quita el suyo** el día que es el objeto ([DIBUJADOS], [elCuadroPinta]): la radio
 *   del pueblo es una sola; la ristra, el farol y la lata del alero y del escalón son los de Ruth; el martillo de la casa
 *   es uno, y la manta de la silla es la de hoy **[Diseño propio]**. Los barriles de la orilla, los faroles de la guardia,
 *   las ristras de la troje, las mazorcas del muro y la canasta se quedan: son del pueblo, no de Ruth.
 * - **En el auxilio** («El Remanso sin ella») no sale ninguno, como lo demás suyo del escalón, y el cuadro pinta todo lo
 *   suyo. En el asedio, el farol no se enciende («ni una luz dentro»). En el encierro, el chico va en el piso de nieve
 *   pisada del hoyo (no hay escalón; la manta y la ristra, sobre un cajón, para que no queden en la nieve) y la azada y la
 *   escopeta se recuestan en la lámina por encima del montón de nieve que hay contra ella, con el pie delante del montón
 *   (la hoja de la azada, medio hundida en la nieve pisada, con su reborde); el filtro queda dentro del hoyo, como
 *   siempre. Ninguno queda enterrado ni flotando.
 * - **El dibujo no depende del cuadro.** [chico] y [grande] reciben su sitio, su escala y el [Pincel]: lo ven con la
 *   cámara del cuadro alrededor de su sitio (agrandada, si se pinta a otra escala) y con la luz del pincel
 *   ([VistaObjColonos]). Así salen igual en las hojas y en las pruebas.
 *
 * Sin personas, letras ni números; ninguna insignia, estrella ni cruz; nada con la forma de una obra conocida.
 */
internal object ObjetosColonos {
    /** Los doce objetos del calendario de Ruth (`AnioG8.kt`). */
    val TODOS = listOf("azada", "escopeta", "radio", "lata", "garrafa", "martillo", "farol", "mazorca", "revista", "cantimplora", "manta", "filtro")

    /** Los grandes: no caben en el escalón y van de pie en la tierra, junto a la lámina, entre la puerta y la esquina. */
    val GRANDES = setOf("azada", "escopeta", "filtro")

    /** Los objetos que el cuadro ya tiene de alguna manera (como pieza suya). */
    val YA_EN_EL_CUADRO = setOf("radio", "filtro", "mazorca", "farol", "lata", "martillo", "manta")

    /** Los que el cuadro quita el día que son el objeto, porque son el mismo (los demás son otros y se quedan). */
    val DIBUJADOS = setOf("radio", "mazorca", "farol", "lata", "martillo", "manta")

    /** Si hoy sale un objeto: lo hay, es de Ruth y ella está en casa (en el auxilio, lo suyo está guardado). */
    fun sale(m: Momento): Boolean {
        val id = m.ficha.objeto ?: return false
        return id in TODOS && !EscenaColonos.provisional(m)
    }

    /** Si hoy sale el objeto [id]. */
    fun hoyEs(m: Momento, id: String): Boolean = m.ficha.objeto == id && sale(m)

    /** Si el cuadro pinta hoy su pieza [pieza]: sí, salvo que sea el objeto de hoy, salga y este contrato la dibuje. */
    fun elCuadroPinta(m: Momento, pieza: String): Boolean = !(pieza in DIBUJADOS && hoyEs(m, pieza))

    /** Si el objeto de hoy es de los grandes. */
    fun esGrande(m: Momento): Boolean = m.ficha.objeto in GRANDES

    /** Si [id] es de los grandes. */
    fun esGrande(id: String?): Boolean = id in GRANDES

    /** Lo que los objetos leen del momento: la nieve del suelo, si nieva, si hay niebla y un número del día. */
    fun entorno(m: Momento): EntornoObjeto =
        EntornoObjeto(EscenaColonos.nieveEnElSuelo(m), m.ficha.clima == Clima.NIEVE, m.ficha.clima == Clima.NIEBLA, m.azar("objeto").entero(1000))

    /**
     * Cuánto arde el farol del día (0 a 1) con la noche [noche]: como el frasco-farol del alero, se enciende al caer la
     * noche y hasta medianoche; nunca en el asedio («ni una luz dentro») **[Diseño propio]**.
     */
    fun farolEncendido(m: Momento, noche: Float): Float {
        if (!hoyEs(m, "farol") || EscenaColonos.lugar(m) == EscenaColonos.Lugar.ASEDIO || m.hora < 18.0) return 0f
        return ((noche - 0.3f) / 0.15f).coerceIn(0f, 1f)
    }

    // ---------------------------------------------------------------- El contrato del cuadro (las firmas no cambian)

    /**
     * El objeto chico de hoy, sobre el escalón. No pinta nada si hoy no sale o es de los grandes. [sobre] es el punto del
     * tablón donde se apoya; [escala], cuántas veces 48 unidades del lienzo mide allí un metro; [p] trae la luz del sitio.
     * En el encierro no hay escalón: el objeto baja al piso de nieve del hoyo; con nieve en el escalón, va sobre ella.
     */
    fun DrawScope.sobreElSoporte(m: Momento, p: Pincel, sobre: Offset, escala: Float = 1f) {
        if (!sale(m) || esGrande(m)) return
        val e = entorno(m)
        val encierro = EscenaColonos.lugar(m) == EscenaColonos.Lugar.ENCIERRO
        val alto = if (encierro) 0f else ALTO_ESCALON
        val baja = if (encierro) CasaColonos.q(T_SOPORTE, 0f, O_SOPORTE) - CasaColonos.q(T_SOPORTE, ALTO_ESCALON, O_SOPORTE) else Offset(0f, -2f * e.nieve)
        val sobreNieve = if (encierro) 1f else e.nieve
        with(ChicosColonos) { chico(m.ficha.objeto!!, VistaObjColonos(p, sobre + baja * (escala * 48f / CasaColonos.k(T_SOPORTE, O_SOPORTE)), escala, e, T_SOPORTE, O_SOPORTE, alto, sobreNieve), farolEncendido(m, p.l.noche)) }
    }

    /** El objeto chico [id] sobre el soporte (sin el momento: para las pruebas y las hojas); [encendido], el farol. */
    fun DrawScope.chico(id: String?, p: Pincel, sobre: Offset, escala: Float = 1f, e: EntornoObjeto = EntornoObjeto(), encendido: Float = 0f) {
        if (id == null || id in GRANDES || id !in TODOS) return
        with(ChicosColonos) { chico(id, VistaObjColonos(p, sobre, escala, e, T_SOPORTE, O_SOPORTE, ALTO_ESCALON, e.nieve), encendido) }
    }

    /**
     * El objeto grande de hoy: pisa en [pie] (la tierra pisada, junto a la pared) y se recuesta en [apoyo] (la lámina, a la
     * altura de la cadera; la herramienta toca la lámina más arriba si es más larga). Devuelve null si hoy no sale o es de
     * los chicos. En el encierro, la herramienta pisa delante del montón de nieve que hay contra la pared.
     */
    fun grande(m: Momento, p: Pincel, pie: Offset, apoyo: Offset, escala: Float = 1f): Cosa? {
        if (!sale(m) || !esGrande(m)) return null
        val encierro = EscenaColonos.lugar(m) == EscenaColonos.Lugar.ENCIERRO
        return grande(m.ficha.objeto, p, pie, apoyo, escala, entorno(m), encierro)
    }

    /** El objeto grande [id] (lo mismo que el de arriba, sin el momento); [encierro]: con el montón de nieve contra la pared. */
    fun grande(id: String?, p: Pincel, pie: Offset, apoyo: Offset, escala: Float = 1f, e: EntornoObjeto = EntornoObjeto(), encierro: Boolean = false): Cosa? {
        if (id == null || id !in GRANDES) return null
        val v = VistaObjColonos(p, pie, escala, e, T_GRANDE, O_GRANDE, 0f, 0f)
        return GrandesColonos.grande(id, v, apoyo, encierro)
    }

    /** Dónde está el soporte del chico en la pared de Ruth ([CasaColonos.SOPORTE_CHICO]): a lo largo, hacia fuera y de alto. */
    const val T_SOPORTE = 0.68f
    const val O_SOPORTE = 0.24f
    const val ALTO_ESCALON = 0.24f

    /** Dónde pisa el grande ([CasaColonos.APOYO_GRANDE]). */
    const val T_GRANDE = 0.94f
    const val O_GRANDE = 0.2f
}

/**
 * Cómo se ve y con qué luz se pinta un objeto: **la cámara del cuadro alrededor de su sitio**, agrandada si se pinta a
 * otra escala, y el sol (o la luna) del [p]incel. Los puntos del objeto van en metros, en los ejes de la pared de Ruth:
 * x hacia fuera de la pared (a la derecha del lienzo), y hacia arriba desde lo que lo sostiene, z a lo largo de la pared,
 * hacia la esquina (hacia el fondo). El objeto se pinta en [sobre] a [escala] (48 unidades por metro a escala 1), visto
 * desde donde mira el cuadro a su sitio (([t0], [o0]) de la pared, a [y0] del suelo de la casa).
 *
 * La dirección de la luz sale del rayo del pincel (el cuadro lo arma con la del sol, [LuzColonos.sol]): con ella cada cara
 * tiene su lado de luz y de sombra como las del cuadro, y cada cosa tumba su sombra **[Aproximación]**. [nieve] (0 a 1)
 * es la que hay donde se apoya.
 */
internal class VistaObjColonos(
    val p: Pincel, val sobre: Offset, private val escala: Float, val e: EntornoObjeto,
    private val t0: Float, private val o0: Float, private val y0: Float, val nieve: Float, val tam: Float = 1f,
) {
    private val w0 = CasaColonos.mundo(t0, o0)
    private val s0 = SitioColonos.p(w0.x, y0, w0.y)
    private val aumento = escala * 48f / SitioColonos.k(w0.x, w0.y)

    /** La misma vista con el objeto [f] veces más grande (los chicos, para que se lean a tamaño de teléfono). */
    fun agrandada(f: Float) = VistaObjColonos(p, sobre, escala, e, t0, o0, y0, nieve, tam * f)

    /** La misma vista con otro pincel (el farol encendido calienta lo que alumbra). */
    fun con(otro: Pincel) = VistaObjColonos(otro, sobre, escala, e, t0, o0, y0, nieve, tam)

    /** Si el objeto está en el suelo y no sobre el escalón (en el encierro no hay escalón). */
    val enElSuelo: Boolean get() = y0 < 0.01f

    /** Unidades del lienzo por metro del objeto (con lo que se haya agrandado). */
    val k = escala * 48f * tam

    /** Dónde están los ojos de quien mira, en los ejes del objeto. */
    val ojo: V3 = run {
        val n = CasaColonos.NORMAL; val u = CasaColonos.U
        V3((-w0.x * n.x - w0.y * n.z) / tam, (SitioColonos.OJO - y0) / tam, (-w0.x * u.x - w0.y * u.y) / tam)
    }

    /** Cuánta noche hay (0 a 1) y cuánta luz directa (0 a 1). */
    val noche: Float get() = p.l.noche
    val fuerza: Float get() = p.r.fuerza

    /** El punto (este, alto, norte) del mundo de un punto del objeto. */
    fun mundo(x: Float, y: Float, z: Float): V3 {
        val n = CasaColonos.NORMAL; val u = CasaColonos.U
        return V3(w0.x + (n.x * x + u.x * z) * tam, y0 + y * tam, w0.y + (n.z * x + u.y * z) * tam)
    }

    /** Un punto del objeto en el lienzo. */
    fun q(x: Float, y: Float, z: Float): Offset { val w = mundo(x, y, z); return sobre + (SitioColonos.p(w.x, w.y, w.z) - s0) * aumento }
    fun q(a: V3): Offset = q(a.x, a.y, a.z)

    /** Una dirección del objeto en el mundo. */
    fun dirMundo(nx: Float, ny: Float, nz: Float): V3 {
        val n = CasaColonos.NORMAL; val u = CasaColonos.U
        return V3(n.x * nx + u.x * nz, ny, n.z * nx + u.y * nz)
    }

    /** Hacia dónde está la luz, en los ejes de quien mira (derecha, arriba, adelante), sacada del rayo del pincel. */
    private val luz: V3 = run {
        val r = p.r; val dz = r.ay / 0.3f
        val y = 1f / sqrt(1f + r.ax * r.ax + dz * dz)
        V3(-r.ax * y, y, dz * y)
    }

    /** La misma luz en los ejes del objeto. */
    val luzLocal: V3 = run {
        val cs = SitioColonos.CS; val sn = SitioColonos.SN
        val e = luz.x * cs + luz.z * sn; val nn = -luz.x * sn + luz.z * cs
        val n = CasaColonos.NORMAL; val u = CasaColonos.U
        V3(e * n.x + nn * n.z, luz.y, e * u.x + nn * u.y)
    }

    /** Cuánto le da la luz (de −1, de espaldas, a 1, de cara) a una cara con la normal ([nx], [ny], [nz]) del objeto. */
    fun t(nx: Float, ny: Float, nz: Float): Float {
        val l = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(1e-4f)
        val w = SitioColonos.normal(dirMundo(nx / l, ny / l, nz / l))
        return (((w.x * luz.x + w.y * luz.y + w.z * luz.z) - 0.08f) / 0.8f).coerceIn(-1f, 1f)
    }

    /** El color [c] de una cara con esa normal. */
    fun c(c: Color, nx: Float, ny: Float, nz: Float): Color = p.por(c, t(nx, ny, nz))

    /** Si una cara del objeto en ([x], [y], [z]) con la normal ([nx], [ny], [nz]) mira a quien mira. */
    fun seVe(x: Float, y: Float, z: Float, nx: Float, ny: Float, nz: Float): Boolean {
        val w = mundo(x, y, z); val n = dirMundo(nx, ny, nz)
        return n.x * -w.x + n.y * (SitioColonos.OJO - w.y) + n.z * -w.z > 0f
    }

    /** Dónde cae en el plano del pie (y = 0) la sombra del punto [a]. */
    fun alSuelo(a: V3): V3 { val l = luzLocal; val ly = l.y.coerceAtLeast(0.11f); return V3(a.x - l.x / ly * a.y, 0f, a.z - l.z / ly * a.y) }

    /**
     * Dónde cae la sombra del punto [a]: en el suelo o, si antes topa con ella, en la pared que está en x = [pared]; null si
     * la luz viene de detrás de la pared (entonces la pared está en sombra y no recibe ninguna).
     */
    fun sombraDe(a: V3, pared: Float): V3 {
        val l = luzLocal; val ly = l.y.coerceAtLeast(0.11f)
        val sSuelo = a.y / ly
        if (l.x > 0.02f) { val sPared = (a.x - pared) / l.x; if (sPared < sSuelo) return V3(pared, a.y - ly * sPared, a.z - l.z * sPared) }
        return alSuelo(a)
    }

    /** Si la pared de Ruth (x hacia fuera) recibe la luz: de 0 (de espaldas) a 1. */
    val paredAlSol: Float get() = (luzLocal.x / 0.25f).coerceIn(0f, 1f)
}

/** Los colores de los objetos: mezclas de la paleta del cuadro ([ColorColonos]) **[Diseño propio]**. */
internal object ColorObjColonos {
    private val C = ColorColonos
    val HIERRO = lerp(C.LAMINA_OSC, C.NEGRA, 0.35f)                              // la cabeza del martillo, los cañones, la hoja de la azada
    val FILO = lerp(C.LAMINA, C.CAL, 0.55f)                                      // lo afilado y lo gastado, que brilla
    val ALUMINIO = lerp(C.LAMINA, C.CAL, 0.42f)                                  // la cantimplora, la lata
    val GRIS_RADIO = lerp(C.LAMINA, C.AZUL, 0.12f)                               // la caja de la radio
    val FIELTRO = lerp(C.MAIZ, C.TABLA_OSC, 0.42f)                               // la funda de la cantimplora, verde gastado
    val SAUCE = lerp(C.PINO, C.CAL, 0.18f)                                       // el mango de sauce, pelado
    val CORTEZA = lerp(C.TABLA_OSC, C.HIERBA, 0.3f)                              // lo que queda de corteza en el mango
    val NOGAL = lerp(C.OXIDO, C.TABLA_OSC, 0.55f)                                // la culata, el otro mango
    val PLASTICO = lerp(C.CAL, C.AGUA, 0.32f)                                    // la garrafa y el barril del filtro, de antes
    val AGUA_DENTRO = lerp(C.AGUA, C.AZUL, 0.25f)                                // el agua vista a través del plástico
    val CRISTAL = lerp(C.AGUA, C.CAL, 0.55f)                                     // el frasco del farol y el de los clavos
    val GRASA = lerp(C.CAL, C.ESPIGA, 0.4f)                                      // la grasa del farol
    val TRAPO = lerp(C.GACETA, C.TABLA, 0.35f)                                   // el trapo de la escopeta, la mecha
    val PAPEL = lerp(C.CAL, C.ESPIGA, 0.18f)                                     // las hojas de la revista
    val HOJA_VERDE = lerp(C.MAIZ, C.HIERBA, 0.25f)                               // la mata de la lata
    val LLAMA = lerp(C.BOMBILLA, Color.White, 0.25f)                             // el corazón de la llama
}
