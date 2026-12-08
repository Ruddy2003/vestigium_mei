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
 * Los doce objetos del día de Ruth, en la puerta de su casa (tanda S19; su sitio, de la ronda de exteriores). El día que tocan van **bien a
 * la vista**, abajo a la izquierda, en el tablón del escalón, entre el poste del alero y el bidón: los chicos, sobre el
 * tablón; los grandes, de pie en él, recostados en el poste ([CasaColonos]).
 *
 * - **Chicos** (nueve): la radio, la lata, el martillo, el farol, la mazorca, la revista, la cantimplora, la garrafa y la
 *   manta. Los dibujan [ChicosColonos], [ChicosColonos2] y [ChicosColonos3]. Van más grandes que los de verdad (cada uno
 *   dice cuánto) para que se lean a tamaño de teléfono **[Diseño propio]**. La manta va doblada sobre el tablón, con una
 *   punta colgando por su canto, y la ristra de mazorcas, tendida a lo largo del canto; la garrafa, de pie.
 * - **Grandes** ([GRANDES]): la azada (con la hoja en la tabla) y la escopeta, recostadas en el poste, y el filtro (el
 *   barril sobre sus dos piedras, con su grifo y su jarro), junto al poste. Los dibuja [GrandesColonos]; cada uno se
 *   entrega como [Cosa], con su silueta y su pie, y pinta él mismo su sombra en la tabla y en el poste.
 * - **Lo que el cuadro ya tiene** ([YA_EN_EL_CUADRO]): la radio (la del pueblo, en su barril de la plaza los días de
 *   fiesta) y la mazorca (las de las trojes abiertas). **El cuadro quita la radio** el día que es el objeto ([DIBUJADOS],
 *   [elCuadroPinta]): la radio del pueblo es una sola **[Diseño propio]**. Las mazorcas de las trojes se quedan: son del
 *   pueblo, no de Ruth. Lo demás que tenía el cuadro viejo (la ristra y el frasco-farol del alero, la maceta y el martillo
 *   del escalón, la manta de la silla, los barriles de la orilla) ya no está en el cuadro de la ronda de exteriores.
 * - **En el auxilio** («El Remanso sin ella») no sale ninguno, como lo demás suyo del escalón. En el asedio, el farol no
 *   se enciende («ni una luz dentro»). En el encierro el escalón está barrido (el patio es el pasillo abierto a pala): el
 *   objeto va en la tabla, como siempre. Ninguno queda enterrado ni flotando.
 * - **El dibujo no depende del cuadro.** [chico] y [grande] reciben su sitio, su escala y el [Pincel]: lo ven con la
 *   cámara del cuadro alrededor de su sitio (agrandada, si se pinta a otra escala) y con la luz del pincel
 *   ([VistaObjColonos]). Así salen igual en las hojas y en las pruebas.
 *
 * Sin personas, letras ni números; ninguna insignia, estrella ni cruz; nada con la forma de una obra conocida.
 */
internal object ObjetosColonos {
    /** Los doce objetos del calendario de Ruth (`AnioG8.kt`). */
    val TODOS = listOf("azada", "escopeta", "radio", "lata", "garrafa", "martillo", "farol", "mazorca", "revista", "cantimplora", "manta", "filtro")

    /** Los grandes: van de pie en el tablón del escalón, recostados en el poste del alero (el filtro, junto a él). */
    val GRANDES = setOf("azada", "escopeta", "filtro")

    /** Los objetos que el cuadro ya tiene de alguna manera (como pieza suya): la radio del pueblo y las mazorcas de las trojes. */
    val YA_EN_EL_CUADRO = setOf("radio", "mazorca")

    /** Los que el cuadro quita el día que son el objeto, porque son el mismo (los demás son otros y se quedan): la radio. */
    val DIBUJADOS = setOf("radio")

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
     * En el encierro el escalón está barrido (el patio es el pasillo abierto a pala): el objeto va en la tabla, como
     * siempre; con nieve en el escalón, va sobre ella.
     */
    fun DrawScope.sobreElSoporte(m: Momento, p: Pincel, sobre: Offset, escala: Float = 1f) {
        if (!sale(m) || esGrande(m)) return
        val e0 = entorno(m)
        val nieve = if (EscenaColonos.lugar(m) == EscenaColonos.Lugar.ENCIERRO) 0f else e0.nieve
        val e = EntornoObjeto(nieve, e0.nevando, e0.niebla, e0.dia)
        with(ChicosColonos) { chico(m.ficha.objeto!!, VistaObjColonos(p, sobre + Offset(0f, -2f * nieve), escala, e, CasaColonos.SITIO_CHICO, nieve), farolEncendido(m, p.l.noche)) }
    }

    /** El objeto chico [id] sobre el soporte (sin el momento: para las pruebas y las hojas); [encendido], el farol. */
    fun DrawScope.chico(id: String?, p: Pincel, sobre: Offset, escala: Float = 1f, e: EntornoObjeto = EntornoObjeto(), encendido: Float = 0f) {
        if (id == null || id in GRANDES || id !in TODOS) return
        with(ChicosColonos) { chico(id, VistaObjColonos(p, sobre, escala, e, CasaColonos.SITIO_CHICO, e.nieve), encendido) }
    }

    /**
     * El objeto grande de hoy: pisa en [pie] (el tablón del escalón, junto al poste del alero) y se recuesta en [apoyo]
     * (la cara del poste; la herramienta la toca más arriba si es más larga). Devuelve null si hoy no sale o es de los
     * chicos. En el encierro, igual: el escalón está barrido.
     */
    fun grande(m: Momento, p: Pincel, pie: Offset, apoyo: Offset, escala: Float = 1f): Cosa? {
        if (!sale(m) || !esGrande(m)) return null
        val e0 = entorno(m)
        val e = if (EscenaColonos.lugar(m) == EscenaColonos.Lugar.ENCIERRO) EntornoObjeto(0f, e0.nevando, e0.niebla, e0.dia) else e0
        return grande(m.ficha.objeto, p, pie, apoyo, escala, e, false)
    }

    /** El objeto grande [id] (lo mismo que el de arriba, sin el momento); [encierro]: con el montón de nieve contra la pared. */
    fun grande(id: String?, p: Pincel, pie: Offset, apoyo: Offset, escala: Float = 1f, e: EntornoObjeto = EntornoObjeto(), encierro: Boolean = false): Cosa? {
        if (id == null || id !in GRANDES) return null
        val v = VistaObjColonos(p, pie, escala, e, CasaColonos.SITIO_GRANDE, e.nieve)
        return GrandesColonos.grande(id, v, apoyo, encierro)
    }

    /** A qué escala se pintan (48 unidades del lienzo por metro, por ella): un poco más grandes que de verdad, para leerse. */
    const val ESCALA_CHICO = 1.75f
    const val ESCALA_GRANDE = 1.7f
    const val ALTO_ESCALON = 0.24f
}

/**
 * Dónde van las cosas de la puerta de Ruth en el lienzo (ronda de exteriores): las anclas del gato y de los objetos, con los nombres de
 * siempre. Todas en el escalón (el tablón largo de abajo a la izquierda) o al pie de él **[Diseño propio]**:
 * - [SOPORTE_CHICO]: el objeto chico, en el tablón, entre el poste del alero y el bidón;
 * - [APOYO_GRANDE] y [APOYO_ARRIBA]: el grande pisa el tablón en el mismo hueco y se recuesta en la cara del poste;
 * - [ESCALON_ALTO]: el mirador del gato, en la punta derecha del tablón;
 * - [ABRIGO]: al pie del tablón, bajo el tejadillo, cuando llueve;
 * - [BULTO_DEL_DIA]: el saco de sal o la caja del cereal, en la tierra pisada del gato.
 */
internal object CasaColonos {
    val SOPORTE_CHICO = Offset(60f, 247f)
    val APOYO_GRANDE = Offset(47f, 247.5f)
    val APOYO_ARRIBA = Offset(34f, 150f)
    val ESCALON_ALTO = Offset(150f, 250f)
    val ABRIGO = Offset(152f, 266f)
    val BULTO_DEL_DIA = Offset(236f, EscenaColonos.PISO_GATO)

    /**
     * El punto del mundo desde donde se ven los objetos ([VistaObjColonos]): el de su sitio en el tablón, mirado un poco
     * más de lejos (2.8 m), con el ángulo con que se dibujaron los objetos en S19.
     */
    private const val VISTA = 2.8f
    val SITIO_CHICO = V3((SOPORTE_CHICO.x - CamaraColonos.CX) * VISTA / CamaraColonos.F, ObjetosColonos.ALTO_ESCALON, VISTA)
    val SITIO_GRANDE = V3((APOYO_GRANDE.x - CamaraColonos.CX) * VISTA / CamaraColonos.F, ObjetosColonos.ALTO_ESCALON, VISTA)

    /** El punto de verdad del tablón bajo el lienzo (x, y) (a la altura del escalón), para su luz y su lumbre. */
    fun enElTablon(en: Offset): V3 {
        val z = CamaraColonos.F * (CamaraColonos.OJO - ObjetosColonos.ALTO_ESCALON) / (en.y - CamaraColonos.H).coerceAtLeast(1f)
        return V3(CamaraColonos.xEn(en.x, z), ObjetosColonos.ALTO_ESCALON, z)
    }
}

/**
 * Cómo se ve y con qué luz se pinta un objeto: **la cámara del cuadro alrededor de su sitio** ([CamaraColonos]),
 * agrandada si se pinta a otra escala, y el sol (o la luna) del [p]incel. Los puntos del objeto van en metros, en los
 * ejes de quien mira: x a la derecha, y hacia arriba desde lo que lo sostiene, z hacia el fondo. El objeto se pinta en
 * [sobre] a [escala] (48 unidades por metro a escala 1), visto desde donde mira el cuadro al punto [w0] del mundo.
 *
 * La dirección de la luz sale del rayo del pincel (el cuadro lo arma con la del sol, [CamaraColonos.sol]): con ella cada
 * cara tiene su lado de luz y de sombra como las del cuadro, y cada cosa tumba su sombra **[Aproximación]**. [nieve] (0 a
 * 1) es la que hay donde se apoya.
 */
internal class VistaObjColonos(
    val p: Pincel, val sobre: Offset, private val escala: Float, val e: EntornoObjeto,
    private val w0: V3, val nieve: Float, val tam: Float = 1f,
) {
    private val s0 = CamaraColonos.p(w0)
    private val aumento = escala * 48f / CamaraColonos.k(w0.z)

    /** La misma vista con el objeto [f] veces más grande (los chicos, para que se lean a tamaño de teléfono). */
    fun agrandada(f: Float) = VistaObjColonos(p, sobre, escala, e, w0, nieve, tam * f)

    /** La misma vista con otro pincel (el farol encendido calienta lo que alumbra). */
    fun con(otro: Pincel) = VistaObjColonos(otro, sobre, escala, e, w0, nieve, tam)

    /** Si el objeto está en el suelo y no sobre el escalón (hoy, siempre en el escalón). */
    val enElSuelo: Boolean get() = w0.y < 0.01f

    /** Unidades del lienzo por metro del objeto (con lo que se haya agrandado). */
    val k = escala * 48f * tam

    /** Dónde están los ojos de quien mira, en los ejes del objeto. */
    val ojo: V3 = V3(-w0.x / tam, (CamaraColonos.OJO - w0.y) / tam, -w0.z / tam)

    /** Cuánta noche hay (0 a 1) y cuánta luz directa (0 a 1). */
    val noche: Float get() = p.l.noche
    val fuerza: Float get() = p.r.fuerza

    /** El punto del mundo de un punto del objeto. */
    fun mundo(x: Float, y: Float, z: Float): V3 = V3(w0.x + x * tam, w0.y + y * tam, w0.z + z * tam)

    /** Un punto del objeto en el lienzo. */
    fun q(x: Float, y: Float, z: Float): Offset { val w = mundo(x, y, z); return sobre + (CamaraColonos.p(w.x, w.y, w.z) - s0) * aumento }
    fun q(a: V3): Offset = q(a.x, a.y, a.z)

    /** Hacia dónde está la luz, en los ejes de quien mira (y del objeto), sacada del rayo del pincel. */
    val luzLocal: V3 = run {
        val r = p.r; val dz = r.ay / 0.3f
        val y = 1f / sqrt(1f + r.ax * r.ax + dz * dz)
        V3(-r.ax * y, y, dz * y)
    }

    /** Cuánto le da la luz (de −1, de espaldas, a 1, de cara) a una cara con la normal ([nx], [ny], [nz]) del objeto. */
    fun t(nx: Float, ny: Float, nz: Float): Float {
        val l = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(1e-4f); val w = luzLocal
        return ((((nx * w.x + ny * w.y + nz * w.z) / l) - 0.08f) / 0.8f).coerceIn(-1f, 1f)
    }

    /** El color [c] de una cara con esa normal. */
    fun c(c: Color, nx: Float, ny: Float, nz: Float): Color = p.por(c, t(nx, ny, nz))

    /** Si una cara del objeto en ([x], [y], [z]) con la normal ([nx], [ny], [nz]) mira a quien mira. */
    fun seVe(x: Float, y: Float, z: Float, nx: Float, ny: Float, nz: Float): Boolean {
        val w = mundo(x, y, z)
        return nx * -w.x + ny * (CamaraColonos.OJO - w.y) + nz * -w.z > 0f
    }

    /**
     * Cuánto se corre en el suelo la sombra por cada metro de alto, en x y en z: no más de [CORRE_MAX] veces (con la luna o
     * el sol bajos, la sombra de un objeto del tablón no cruza el patio) **[Diseño propio]**.
     */
    private val corre: Pair<Float, Float> = run {
        val l = luzLocal; val ly = l.y.coerceAtLeast(0.11f)
        val cx = l.x / ly; val cz = l.z / ly; val n = sqrt(cx * cx + cz * cz)
        if (n > CORRE_MAX) (cx * CORRE_MAX / n) to (cz * CORRE_MAX / n) else cx to cz
    }

    /** Dónde cae en el plano del pie (y = 0) la sombra del punto [a]. */
    fun alSuelo(a: V3): V3 = V3(a.x - corre.first * a.y, 0f, a.z - corre.second * a.y)

    /**
     * Dónde cae la sombra del punto [a]: en el suelo o, si antes topa con ella, en la pared (el poste) que está en x =
     * [pared]; si la luz viene de detrás de la pared, en el suelo.
     */
    fun sombraDe(a: V3, pared: Float): V3 {
        // La pared corta la sombra antes que el suelo si, corriéndose hacia ella, la alcanza antes de bajar a y = 0.
        if (corre.first > 0.02f) { val t = (a.x - pared) / corre.first; if (t < a.y) return V3(pared, a.y - t, a.z - corre.second * t) }
        return alSuelo(a)
    }

    private companion object { const val CORRE_MAX = 1.4f }

    /** Si la pared (x hacia fuera) recibe la luz: de 0 (de espaldas) a 1. */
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
