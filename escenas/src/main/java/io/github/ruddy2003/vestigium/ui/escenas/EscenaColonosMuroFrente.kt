package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.enMuro
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Muro
import io.github.ruddy2003.vestigium.ui.escenas.MuroColonos.Hecho
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.llama
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * El muro del este **de frente** (S21b): la banda que manda, de lado a lado del cuadro (unos 58 unidades de alto en el
 * centro), con el canto de arriba **irregular**, cada tramo a su altura, recortado contra el llano. **Cada tramo, una sola
 * cosa grande** que se reconoce a tamaño de teléfono: la caja de un camión, dos puertas de coche sobre un zócalo de
 * tablas, tablas de anchos y edades distintas, el portón con sus travesaños, la puerta azul, lámina ondulada con óxido;
 * por dentro, el andador de los guardias con su escalera.
 *
 * La mecánica por fechas es la de siempre ([EscenaColonos.muro], [EscenaColonos.piedraHecha], [MuroColonos.Hecho]): el
 * hueco hasta el 15 nov 2027, que luego se cierra con tablas nuevas de pino; el incendio del 2 ago 2029 y lo quemado, en
 * los dos tramos de la izquierda del centro; y la piedra del arroyo, que empieza por lo quemado y crece hacia los lados
 * hasta el 24 ago 2031. Cada tramo tiene su [s] (metros desde la punta izquierda del muro, [CamaraColonos.muro]).
 */
internal object MuroFrenteColonos {
    private val C = ColorColonos

    internal enum class Tipo { TABLAS, LAMINA, PUERTA_COCHE, CAJA_CAMION, PUERTA_AZUL, PORTON }

    /** Un tramo, de [s0] a [s1]; [quemable], si arde en 2029; [enHueco], si es el que cierra el hueco; [orden], su turno de piedra. */
    internal class Tramo(val s0: Float, val s1: Float, val tipo: Tipo, val alto: Float, val quemable: Boolean, val enHueco: Boolean, val orden: Int) {
        val medio: Float get() = (s0 + s1) / 2f
    }

    /**
     * Los tramos, de izquierda a derecha. A la vista entera, en el claro del centro (entre la torre y las trojes): **las dos
     * puertas de coche**, que la torre ya no tapa, el portón, la puerta azul y la lámina con óxido; a la izquierda, detrás de
     * las patas de la torre (que no existe hasta 2028), las tablas de pino que cierran el hueco, con el andador y su escalera;
     * la caja de camión, la más alta, asoma sobre los techos de las trojes.
     */
    val TRAMOS = listOf(
        Tramo(0f, 4.0f, Tipo.TABLAS, 2.45f, false, false, 9),
        Tramo(4.0f, 7.4f, Tipo.LAMINA, 2.2f, false, false, 8),
        Tramo(7.4f, 10.4f, Tipo.CAJA_CAMION, 2.95f, false, false, 6),
        Tramo(10.4f, 11.7f, Tipo.TABLAS, 2.6f, true, true, 0),
        Tramo(11.7f, 13.3f, Tipo.PUERTA_COCHE, 2.1f, true, false, 1),
        Tramo(13.3f, 14.9f, Tipo.PORTON, 2.75f, false, false, -1),
        Tramo(14.9f, 15.8f, Tipo.PUERTA_AZUL, 2.2f, false, false, 2),
        Tramo(15.8f, 17.6f, Tipo.LAMINA, 2.4f, false, false, 3),
        Tramo(17.6f, 20.7f, Tipo.CAJA_CAMION, 2.95f, false, false, 4),
        Tramo(20.7f, 24.4f, Tipo.TABLAS, 2.75f, false, false, 5),
        Tramo(24.4f, 28.1f, Tipo.LAMINA, 2.3f, false, false, 7),
    )
    private const val CON_PIEDRA = 10

    /** El portón: su sitio en [s]. */
    val PORTON: Tramo = TRAMOS.first { it.tipo == Tipo.PORTON }

    /** Lo alto de los postes del portón, que asoman sobre el muro. */
    private const val POSTES_PORTON = 3.2f

    fun hecho(m: Momento, t: Tramo): Hecho {
        val epoca = EscenaColonos.muro(m)
        if (t.enHueco && epoca == Muro.HUECO) return Hecho.NADA
        if (t.tipo == Tipo.PORTON) return Hecho.TABLAS
        return when (epoca) {
            Muro.HUECO, Muro.TABLAS -> Hecho.TABLAS
            Muro.ARDE -> if (t.quemable) Hecho.ARDIENDO else Hecho.TABLAS
            Muro.QUEMADO -> if (t.quemable) Hecho.QUEMADO else Hecho.TABLAS
            Muro.PIEDRA -> if (t.orden < (EscenaColonos.piedraHecha(m) * CON_PIEDRA).toInt()) Hecho.PIEDRA else if (t.quemable) Hecho.QUEMADO else Hecho.TABLAS
            Muro.TERMINADO -> Hecho.PIEDRA
        }
    }

    /** La altura de un tramo hoy: la piedra a medias llega «al hombro»; terminada, a un hombre con los brazos arriba. */
    fun alto(m: Momento, t: Tramo): Float = when (hecho(m, t)) {
        Hecho.TABLAS, Hecho.ARDIENDO -> t.alto
        Hecho.QUEMADO -> t.alto * 0.6f
        Hecho.PIEDRA -> if (EscenaColonos.muro(m) == Muro.TERMINADO) 2.25f else 1.5f
        Hecho.NADA -> 0f
    }

    /** El perfil de hoy, para su sombra: (s0, s1, alto), con alto 0 donde no hay muro. */
    fun perfil(m: Momento): List<Triple<Float, Float, Float>> = TRAMOS.map { Triple(it.s0, it.s1, alto(m, it)) }

    // ---------------------------------------------------------------- El dibujo

    fun DrawScope.muro(v: MiradaColonos) {
        for (t in TRAMOS) tramo(v, t)
        porton(v)
        andador(v)
        lumbreEnElMuro(v)
    }

    /** Dónde le da de frente la fogata al muro (la [s] más cercana al fuego). */
    private const val S_DE_LA_FOGATA = 13.3f

    /** De noche, el charco de luz de la fogata en el muro, enfrente del fuego, que se apaga hacia los lados. */
    private fun DrawScope.lumbreEnElMuro(v: MiradaColonos) {
        if (v.lumbre <= 0.05f || v.encierro) return
        val forma = Path().apply { for (t in TRAMOS) { val a = alto(v.m, t); if (a > 0.05f) addPath(cuadro(t.s0, t.s1, 0f, a - 0.08f)) } }
        val c = enMuro(S_DE_LA_FOGATA, 0.5f); val r = 6f * CamaraColonos.k(CamaraColonos.muro(S_DE_LA_FOGATA).y)
        clipPath(forma) {
            drawCircle(Brush.radialGradient(listOf(C.LUMBRE.copy(alpha = (0.62f * v.lumbre).coerceIn(0f, 1f)), C.LUMBRE.copy(alpha = (0.24f * v.lumbre).coerceIn(0f, 1f)), Color.Transparent), c, r), r, c, blendMode = BlendMode.Plus)
        }
    }

    /** El cuadro de [s0] a [s1] y de [h0] a [h1] metros, en la cara de dentro, [adentro] metros hacia el pueblo. */
    private fun cuadro(s0: Float, s1: Float, h0: Float, h1: Float, adentro: Float = 0f): Path =
        poligono(enMuro(s0, h1, adentro), enMuro(s1, h1, adentro), enMuro(s1, h0, adentro), enMuro(s0, h0, adentro))

    /** El color del material [c] en la cara de dentro del muro, en [s] (con la lumbre de la fogata que le llegue). */
    private fun pinta(v: MiradaColonos, c: Color, s: Float, lumbre: Float = 0f): Color {
        val base = v.cara(c, CamaraColonos.MURO_DENTRO, CamaraColonos.lejos(CamaraColonos.muro(s).y), lumbre)
        // A la hora dorada, el muro de frente al sol bajo se calienta: dorado medio (no crema), más cálido que el llano
        // verdoso de detrás, sin pasar de su valor.
        return if (v.ocaso <= 0.02f) base else lerp(base, v.dorado(base), 0.4f * v.ocaso)
    }

    /**
     * La lumbre de la fogata en el muro: un charco de luz cálida en los tramos de enfrente del fuego, que se apaga hacia los
     * lados (de noche el muro queda entre la plaza encendida, más clara, y el llano negro, más oscuro).
     */
    private fun lumbreEn(v: MiradaColonos, s: Float): Float { val q = CamaraColonos.muro(s); return v.lumbreEn(q.x, q.y) * 0.6f }

    /** El color propio de cada tramo (el de su materia, antes de la luz). */
    private fun propio(t: Tramo, hecho: Hecho): Color = when (hecho) {
        Hecho.PIEDRA -> C.PIEDRA
        Hecho.QUEMADO, Hecho.ARDIENDO -> C.QUEMADO
        Hecho.TABLAS, Hecho.NADA -> when (t.tipo) {
            Tipo.TABLAS -> if (t.enHueco) lerp(C.PINO, C.TABLA, 0.3f) else lerp(C.TABLA, C.NEGRA, 0.22f)
            Tipo.LAMINA -> lerp(lerp(C.LAMINA, C.OXIDO, 0.5f), C.NEGRA, 0.15f)
            Tipo.PUERTA_COCHE -> lerp(C.TABLA_OSC, C.TABLA, 0.3f)
            Tipo.CAJA_CAMION -> lerp(C.LAMINA, C.CAL, 0.45f)
            Tipo.PUERTA_AZUL -> lerp(C.TABLA, C.NEGRA, 0.18f)
            Tipo.PORTON -> lerp(C.TABLA, C.PINO, 0.25f)
        }
    }

    private fun DrawScope.tramo(v: MiradaColonos, t: Tramo) {
        val hecho = hecho(v.m, t); if (hecho == Hecho.NADA) { hueco(v, t); return }
        val alto = alto(v.m, t)
        val az = Azar(Semilla.de("colonos", "frente", (t.s0 * 10f).toInt()))
        val lumbre = lumbreEn(v, t.medio)
        val luz = pinta(v, propio(t, hecho), t.medio, lumbre)
        val forma = silueta(t, hecho, alto, Azar(Semilla.de("colonos", "canto", (t.s0 * 10f).toInt())))
        // La cara, más honda al pie (la tierra le sube) y con el canto un poco más claro.
        drawPath(forma, Brush.verticalGradient(0f to lerp(luz, Color.White, 0.05f), 0.65f to luz, 1f to lerp(luz, C.NEGRA, 0.25f), startY = enMuro(t.medio, alto + 0.3f).y, endY = enMuro(t.medio, 0f).y))
        clipPath(forma) {
            materia(v, t, hecho, alto, luz, lumbre, az)
            sombraDeLaCasa(v, t, alto, propio(t, hecho))
            pie(v, t, alto)
        }
        canto(v, t, hecho, alto)
        if (hecho == Hecho.ARDIENDO) fuego(v, t, alto, az)
    }

    /** La silueta del tramo: el canto de cada cosa (las tablas desparejas, la lámina ondulada, la caja recta, lo quemado roto). */
    private fun silueta(t: Tramo, hecho: Hecho, alto: Float, az: Azar): Path {
        val arriba = ArrayList<Offset>()
        when {
            hecho == Hecho.QUEMADO -> { var s = t.s0; while (s < t.s1) { val f = (s + az.entre(0.2f, 0.45f)).coerceAtMost(t.s1); val h = alto * az.entre(0.55f, 1.25f); arriba += enMuro(s, h); arriba += enMuro(f, h * az.entre(0.7f, 1f)); s = f } }
            hecho == Hecho.PIEDRA -> { var s = t.s0; while (s < t.s1) { val f = (s + 0.5f).coerceAtMost(t.s1); arriba += enMuro(s, alto + az.entre(-0.04f, 0.05f)); s = f }; arriba += enMuro(t.s1, alto) }
            t.tipo == Tipo.TABLAS || t.tipo == Tipo.PORTON || t.tipo == Tipo.PUERTA_AZUL -> {
                // Cada tabla a su altura, con la punta cortada a escuadra o en bisel.
                var s = t.s0
                while (s < t.s1) {
                    val f = (s + az.entre(0.18f, 0.42f)).coerceAtMost(t.s1); val h = alto + az.entre(-0.22f, 0.16f)
                    if (az.real() < 0.3f) { arriba += enMuro(s, h); arriba += enMuro(f, h - 0.1f) } else { arriba += enMuro(s, h); arriba += enMuro(f, h) }
                    s = f
                }
            }
            t.tipo == Tipo.LAMINA -> {
                // La onda de la lámina en el canto y las hojas encimadas, una más alta que otra.
                var s = t.s0; var i = 0
                while (s < t.s1) { val hoja = if ((s - t.s0).toInt() % 2 == 0) 0f else 0.12f; arriba += enMuro(s, alto + hoja + (if (i % 2 == 0) 0.03f else -0.03f)); s += 0.12f; i++ }
                arriba += enMuro(t.s1, alto)
            }
            t.tipo == Tipo.CAJA_CAMION -> { arriba += enMuro(t.s0, alto - 0.05f); arriba += enMuro(t.s0 + 0.05f, alto + 0.04f); arriba += enMuro(t.s1 - 0.05f, alto + 0.04f); arriba += enMuro(t.s1, alto - 0.05f) }
            t.tipo == Tipo.PUERTA_COCHE -> {
                // El zócalo de tablas con sus dos postes, y encima las dos puertas: el marco de la ventana, inclinado delante.
                val w = (t.s1 - t.s0 - 0.2f) / 2f
                arriba += enMuro(t.s0, alto + 0.05f); arriba += enMuro(t.s0 + 0.1f, alto + 0.05f)
                for (i in 0 until 2) {
                    val a = t.s0 + 0.1f + i * w; val b = a + w
                    arriba += enMuro(a, alto - 0.32f); arriba += enMuro(a + 0.28f * w, alto - 0.04f); arriba += enMuro(b - 0.06f, alto - 0.04f); arriba += enMuro(b, alto - 0.12f)
                }
                arriba += enMuro(t.s1 - 0.1f, alto + 0.05f); arriba += enMuro(t.s1, alto + 0.05f)
            }
        }
        return Path().apply {
            moveTo(enMuro(t.s0, 0f)); arriba.forEach { lineTo(it) }; lineTo(enMuro(t.s1, 0f)); close()
        }
    }

    private fun Path.moveTo(p: Offset) = moveTo(p.x, p.y)
    private fun Path.lineTo(p: Offset) = lineTo(p.x, p.y)

    /** Lo que hace que el tramo se lea de lo que es, con pocas divisiones grandes. */
    private fun DrawScope.materia(v: MiradaColonos, t: Tramo, hecho: Hecho, alto: Float, luz: Color, lumbre: Float, az: Azar) {
        val raya = lerp(luz, C.NEGRA, 0.45f).copy(alpha = 0.75f); val claro = lerp(luz, Color.White, 0.14f)
        val k = CamaraColonos.k(CamaraColonos.muro(t.medio).y)
        when (hecho) {
            Hecho.PIEDRA -> {
                // Piedra redonda y gris pegada con barro y cal: hileras de cantos con su lado de luz arriba.
                val filas = (alto / 0.3f).toInt()
                for (f in 0 until filas) { var s = t.s0 + az.entre(0f, 0.2f); while (s < t.s1) { val w = az.entre(0.25f, 0.4f); val c = enMuro(s + w / 2f, (f + 0.5f) * alto / filas); mancha(c + Offset(0f, -0.06f * k), w * k * 0.42f, 0.1f * k, claro, 0.55f); mancha(c + Offset(0f, 0.07f * k), w * k * 0.4f, 0.06f * k, raya, 0.4f); s += w } }
            }
            Hecho.QUEMADO, Hecho.ARDIENDO -> { var s = t.s0; while (s < t.s1) { drawLine(lerp(luz, C.NEGRA, 0.6f), enMuro(s, 0f), enMuro(s, alto * 1.3f), 0.8f); s += az.entre(0.2f, 0.4f) } }
            Hecho.TABLAS, Hecho.NADA -> when (t.tipo) {
                Tipo.TABLAS -> tablas(v, t, alto, luz, lumbre, az, t.s0, t.s1)
                Tipo.PORTON -> {
                    // Dos hojas de tablas anchas, cada una con sus dos travesaños y su tornapunta en zeta.
                    tablas(v, t, alto, luz, lumbre, az, t.s0, t.s1)
                    val m = t.medio; val oscuro = lerp(luz, C.NEGRA, 0.5f)
                    drawPath(cuadro(m - 0.04f, m + 0.04f, 0f, alto + 0.2f), oscuro)
                    for (h in listOf(0.35f, alto - 0.45f)) {
                        drawPath(cuadro(t.s0 + 0.08f, t.s1 - 0.08f, h, h + 0.17f, -0.02f), lerp(luz, C.NEGRA, 0.18f))
                        drawLine(claro, enMuro(t.s0 + 0.08f, h + 0.17f, -0.02f), enMuro(t.s1 - 0.08f, h + 0.17f, -0.02f), 0.7f)
                    }
                    for ((a, b) in listOf(t.s0 + 0.12f to m - 0.1f, t.s1 - 0.12f to m + 0.1f)) {
                        val forma = poligono(enMuro(a, 0.52f, -0.02f), enMuro(a + (if (a < m) 0.14f else -0.14f), 0.52f, -0.02f), enMuro(b, alto - 0.45f, -0.02f), enMuro(b - (if (a < m) 0.14f else -0.14f), alto - 0.45f, -0.02f))
                        drawPath(forma, lerp(luz, C.NEGRA, 0.22f))
                    }
                    // El cerrojo y su sombra.
                    drawPath(cuadro(m - 0.3f, m + 0.3f, 1.05f, 1.13f, -0.04f), lerp(lerp(luz, C.OXIDO, 0.5f), C.NEGRA, 0.4f))
                }
                Tipo.LAMINA -> {
                    // Las costillas de la onda: una franja de luz y una de sombra cada 12 cm; las hojas encimadas, los clavos.
                    var s = t.s0; var i = 0
                    while (s < t.s1) { drawPath(cuadro(s, s + 0.06f, 0f, alto + 0.2f), if (i % 2 == 0) lerp(luz, Color.White, 0.1f).copy(alpha = 0.7f) else lerp(luz, C.NEGRA, 0.25f).copy(alpha = 0.7f)); s += 0.12f; i++ }
                    var h = t.s0 + 1f
                    while (h < t.s1 - 0.2f) { drawPath(cuadro(h - 0.03f, h + 0.03f, 0f, alto + 0.2f), lerp(luz, C.NEGRA, 0.5f)); h += 1f }
                    drawPath(cuadro(t.s0, t.s1, alto * 0.48f, alto * 0.52f), lerp(luz, C.NEGRA, 0.3f).copy(alpha = 0.6f))
                    // El óxido: manchas grandes que bajan de los clavos y de la junta.
                    repeat(4) {
                        val q = az.entre(t.s0 + 0.1f, t.s1 - 0.5f); val w = az.entre(0.25f, 0.6f); val h0 = alto * az.entre(0.05f, 0.4f)
                        drawPath(cuadro(q, q + w, h0, alto * az.entre(0.6f, 0.98f)), lerp(luz, lerp(C.OXIDO, C.LADRILLO, 0.2f), 0.55f).copy(alpha = 0.8f))
                    }
                }
                Tipo.CAJA_CAMION -> {
                    // La caja: el riel de arriba y el de abajo, los postes cada 0.9 m, las barras de cierre de la puerta de atrás
                    // y la franja de su letrero borrado.
                    val sombra = lerp(luz, C.NEGRA, 0.32f)
                    drawPath(cuadro(t.s0, t.s1, alto - 0.16f, alto + 0.1f), lerp(luz, Color.White, 0.12f))
                    drawPath(cuadro(t.s0, t.s1, alto - 0.22f, alto - 0.16f), sombra)
                    drawPath(cuadro(t.s0, t.s1, 0f, 0.22f), sombra)
                    var s = t.s0 + 0.9f
                    while (s < t.s1 - 0.3f) { drawPath(cuadro(s, s + 0.07f, 0.22f, alto - 0.22f, -0.02f), claro); drawPath(cuadro(s + 0.07f, s + 0.12f, 0.22f, alto - 0.22f), sombra); s += 0.9f }
                    drawPath(cuadro(t.s0 + 0.25f, t.s1 - 0.35f, alto * 0.5f, alto * 0.66f), lerp(luz, lerp(C.LADRILLO, C.AZUL, 0.4f), 0.22f))
                    for (q in listOf(t.s1 - 0.55f, t.s1 - 0.3f)) drawPath(cuadro(q, q + 0.05f, 0.3f, alto - 0.3f, -0.04f), lerp(lerp(luz, C.OXIDO, 0.4f), C.NEGRA, 0.35f))
                }
                Tipo.PUERTA_COCHE -> {
                    // El zócalo de tablas, y encima dos puertas de coche, cada una de su color, con el hueco de la ventana.
                    tablas(v, t, 0.95f, luz, lumbre, az, t.s0, t.s1)
                    val w = (t.s1 - t.s0 - 0.2f) / 2f
                    for (i in 0 until 2) {
                        val a = t.s0 + 0.1f + i * w; val b = a + w
                        val tinte = pinta(v, if (i == 0) lerp(C.AZUL, C.LAMINA, 0.45f) else lerp(C.LADRILLO, C.OXIDO, 0.45f), t.medio, lumbre)
                        drawPath(poligono(listOf(enMuro(a, 0.9f), enMuro(b, 0.9f), enMuro(b, alto - 0.12f), enMuro(b - 0.06f, alto - 0.04f), enMuro(a + 0.28f * w, alto - 0.04f), enMuro(a, alto - 0.32f))), tinte)
                        drawPath(poligono(enMuro(a + 0.32f * w, alto - 0.12f), enMuro(b - 0.1f, alto - 0.12f), enMuro(b - 0.1f, alto - 0.5f), enMuro(a + 0.08f, alto - 0.5f)), lerp(tinte, Color(0xFF1A1618), 0.72f))
                        drawLine(lerp(tinte, Color.White, 0.25f), enMuro(a + 0.05f, alto - 0.55f), enMuro(b - 0.05f, alto - 0.55f), 0.8f)
                        drawPath(cuadro(b - 0.24f, b - 0.12f, alto - 0.68f, alto - 0.63f), lerp(tinte, C.NEGRA, 0.5f))
                        drawLine(lerp(tinte, C.NEGRA, 0.45f), enMuro(b, 0.9f), enMuro(b, alto - 0.12f), 0.8f)
                        mancha(enMuro(a + w * 0.4f, 1.2f), w * k * 0.22f, 0.08f * k, lerp(tinte, C.OXIDO, 0.5f), 0.5f)
                    }
                }
                Tipo.PUERTA_AZUL -> {
                    // La puerta azul, el acento del cuadro, en su marco de tablas.
                    tablas(v, t, alto, luz, lumbre, az, t.s0, t.s1)
                    val a = t.s0 + 0.14f; val b = t.s1 - 0.14f
                    val azul = pinta(v, C.AZUL, t.medio, lumbre)
                    drawPath(cuadro(a - 0.05f, b + 0.05f, 0f, alto - 0.1f), lerp(luz, C.NEGRA, 0.35f))
                    drawPath(cuadro(a, b, 0f, alto - 0.16f), azul)
                    drawPath(cuadro(a + 0.1f, b - 0.1f, 0.25f, alto * 0.45f), lerp(azul, C.NEGRA, 0.16f))
                    drawPath(cuadro(a + 0.1f, b - 0.1f, alto * 0.52f, alto - 0.32f), lerp(azul, C.NEGRA, 0.16f))
                    drawLine(lerp(azul, Color.White, 0.3f), enMuro(a, alto - 0.16f), enMuro(b, alto - 0.16f), 0.8f)
                }
            }
        }
    }

    /** Tablas de anchos y edades distintas: cada una de su tono (gris plata, parda, nueva de pino), con su raya. */
    private fun DrawScope.tablas(v: MiradaColonos, t: Tramo, alto: Float, luz: Color, lumbre: Float, az: Azar, s0: Float, s1: Float) {
        val raya = lerp(luz, C.NEGRA, 0.5f).copy(alpha = 0.8f)
        val tonos = if (t.enHueco) listOf(lerp(C.PINO, C.TABLA, 0.2f), lerp(C.PINO, C.TABLA, 0.4f), C.PINO)
        else listOf(lerp(C.TABLA, C.LAMINA, 0.45f), lerp(C.TABLA, C.NEGRA, 0.3f), C.TABLA, lerp(C.TABLA, C.CAL, 0.25f), lerp(C.TABLA, C.OXIDO, 0.3f))
        var s = s0; var i = 0
        while (s < s1) {
            val f = (s + az.entre(0.16f, 0.42f)).coerceAtMost(s1)
            val tono = pinta(v, tonos[(i * 7 + (s * 13f).toInt()) % tonos.size], t.medio, lumbre)
            drawPath(cuadro(s, f, 0f, alto + 0.3f), lerp(tono, luz, 0.35f))
            drawLine(raya, enMuro(f, 0f), enMuro(f, alto + 0.3f), 0.7f)
            if (az.real() < 0.4f) drawLine(lerp(tono, Color.White, 0.12f).copy(alpha = 0.6f), enMuro(s + 0.03f, 0.1f), enMuro(s + 0.03f, alto), 0.5f)
            s = f; i++
        }
        // Los dos travesaños que las sujetan por dentro.
        for (h in listOf(0.45f, alto - 0.5f)) if (h > 0.3f) drawPath(cuadro(s0, s1, h, h + 0.1f, -0.03f), lerp(luz, C.NEGRA, 0.28f))
    }

    /** El canto de arriba: la luz que lo roza (a contraluz por la mañana, un filo encendido) y, con nieve, su copete. */
    private fun DrawScope.canto(v: MiradaColonos, t: Tramo, hecho: Hecho, alto: Float) {
        if (hecho == Hecho.QUEMADO) return
        val filo = if (v.sol.luna) 0f else v.sol.fuerza * (if (v.sol.dir.z > 0.1f) 0.9f else 0.35f + 0.45f * v.ocaso)
        if (filo > 0.05f) drawLine(lerp(v.l.tono(Color(0xFFFFE6B8)), v.l.solColor, 0.3f).copy(alpha = (0.8f * filo).coerceIn(0f, 1f)), enMuro(t.s0, alto + 0.02f), enMuro(t.s1, alto + 0.02f), 1.1f)
        if (v.nieve > 0.2f) drawPath(cuadro(t.s0, t.s1, alto, alto + 0.12f * v.nieve), v.l.tono(C.NIEVE))
    }

    /**
     * El pie del muro, en sombra: la tierra que le sube y lo que tiene delante le quitan la luz del medio metro de abajo
     * (azul pizarra, fría, sobre todo con el sol bajo de la tarde, cuando el resto del muro se dora); así el muro se
     * asienta en la plaza y se separa del llano por su base.
     */
    private fun DrawScope.pie(v: MiradaColonos, t: Tramo, alto: Float) {
        val cuanto = (0.3f + 0.4f * v.ocaso) * v.dia * (1f - 0.5f * v.nieve)
        if (cuanto < 0.02f) return
        val frio = lerp(CamaraColonos.SOMBRA, C.NEGRA, 0.35f)
        val h = (0.75f + 0.3f * v.ocaso).coerceAtMost(alto)
        val a = enMuro(t.medio, h).y; val b = enMuro(t.medio, 0f).y
        drawPath(cuadro(t.s0, t.s1, 0f, h), Brush.verticalGradient(0f to frio.copy(alpha = 0f), 0.55f to frio.copy(alpha = 0.32f * cuanto), 1f to frio.copy(alpha = 0.62f * cuanto), startY = a, endY = b))
    }

    /** La sombra de la casa de Ruth en la cara del muro, por la tarde: sube del pie hasta lo que le toque. */
    private fun DrawScope.sombraDeLaCasa(v: MiradaColonos, t: Tramo, alto: Float, propio: Color) {
        if (!v.tarde) return
        val pie0 = CamaraColonos.muro(t.s0); val pie1 = CamaraColonos.muro(t.s1)
        val g0 = CamaraColonos.plaza(pie0.y); val g1 = CamaraColonos.plaza(pie1.y)
        val h0 = (CamaraColonos.sombraDeLaCasa(pie0.x, pie0.y, v.sol) - g0).coerceIn(0f, alto + 0.3f)
        val h1 = (CamaraColonos.sombraDeLaCasa(pie1.x, pie1.y, v.sol) - g1).coerceIn(0f, alto + 0.3f)
        if (h0 <= 0.01f && h1 <= 0.01f) return
        val sombra = v.caraEnSombra(propio, CamaraColonos.MURO_DENTRO, CamaraColonos.lejos(pie0.y))
        drawPath(poligono(enMuro(t.s0, 0f), enMuro(t.s1, 0f), enMuro(t.s1, h1), enMuro(t.s0, h0)), sombra.copy(alpha = 0.82f))
    }

    /** El hueco del este, hasta que se cierra: por él se ve el llano al sol; el carro volcado y el alambre lo tapan a medias. */
    private fun DrawScope.hueco(v: MiradaColonos, t: Tramo) {
        val k = CamaraColonos.k(CamaraColonos.muro(t.medio).y)
        // Los dos postes que quedan, el alambre entre ellos y el carro volcado, de lado, con las ruedas al aire.
        val poste = pinta(v, C.TABLA_OSC, t.medio)
        for (s in listOf(t.s0 + 0.05f, t.s1 - 0.05f)) drawPath(cuadro(s - 0.08f, s + 0.08f, 0f, 2.3f), poste)
        val alambre = lerp(poste, C.LAMINA, 0.4f).copy(alpha = 0.7f)
        for (h in listOf(0.5f, 1.0f, 1.5f)) drawLine(alambre, enMuro(t.s0, h), enMuro(t.s1, h + 0.05f), 0.5f)
        if (!EscenaColonos.carroVolcado(v.m)) return
        val a = t.s0 + 0.2f; val b = t.s1 - 0.2f
        val caja = pinta(v, lerp(C.TABLA, C.OXIDO, 0.3f), t.medio)
        drawPath(poligono(enMuro(a, 0f, -0.8f), enMuro(b, 0f, -0.8f), enMuro(b, 0.95f, -0.8f), enMuro(a, 0.95f, -0.8f)), caja)
        drawPath(poligono(enMuro(a, 0.95f, -0.8f), enMuro(b, 0.95f, -0.8f), enMuro(b, 1.05f, -0.3f), enMuro(a, 1.05f, -0.3f)), lerp(caja, Color.White, 0.12f))
        // La rueda de rayos que queda al aire (la otra, del lado del muro, no se ve).
        val rueda = pinta(v, lerp(C.TABLA_OSC, C.NEGRA, 0.3f), t.medio)
        val c = enMuro(a + 0.45f, 1.35f, -0.6f); val rx = 0.36f * k; val ry = 0.22f * k
        drawOval(rueda, Offset(c.x - rx, c.y - ry), Size(2f * rx, 2f * ry), style = Stroke(0.08f * k))
        drawLine(rueda, c + Offset(-rx, 0f), c + Offset(rx, 0f), 0.05f * k); drawLine(rueda, c + Offset(0f, -ry), c + Offset(0f, ry), 0.05f * k)
    }

    /**
     * El andador de los guardias, por dentro: **un tramo solo**, el de las tablas que cierran el hueco junto al portón (se
     * hizo con ellas), con su tabla a 1.25 m, su sombra en el muro, sus postes y la escalera de mano que sube a él.
     */
    private fun DrawScope.andador(v: MiradaColonos) {
        if (v.encierro) return
        val alto = 1.25f; val dentro = 0.85f
        val madera = C.TABLA_OSC
        val lumbre = lumbreEn(v, PORTON.medio)
        val arriba = v.cara(madera, V3(0f, 1f, 0f), 0.06f, lumbre); val frente = v.cara(madera, CamaraColonos.MURO_DENTRO, 0.06f, lumbre)
        val sol = v.sol.t(CamaraColonos.MURO_DENTRO) > 0f && !v.sol.luna
        val delHueco = TRAMOS.first { it.enHueco }
        if (hecho(v.m, delHueco) == Hecho.NADA) return
        for (t in TRAMOS.filter { it.quemable }) {
            val muroAlto = alto(v.m, t); if (muroAlto < 1.6f) continue
            // Su sombra en el muro, debajo (cuando el sol da en la cara de dentro): más honda con el sol bajo de la tarde.
            if (sol) drawPath(cuadro(t.s0, t.s1, alto - 0.55f, alto), Brush.verticalGradient(listOf(Color(0xFF1C1820).copy(alpha = (0.3f + 0.25f * v.ocaso) * v.sol.fuerza), Color(0xFF1C1820).copy(alpha = 0f)), enMuro(t.medio, alto).y, enMuro(t.medio, alto - 0.55f).y))
            drawPath(cuadro(t.s0, t.s1, alto, alto + 0.06f, dentro), lerp(arriba, Color.White, 0.08f))
            drawPath(cuadro(t.s0, t.s1, alto - 0.14f, alto, dentro), frente)
            var s = t.s0 + 0.4f
            while (s < t.s1) { drawPath(cuadro(s, s + 0.1f, 0f, alto - 0.14f, dentro), lerp(frente, C.NEGRA, 0.25f)); s += 2.1f }
        }
        // La escalera, a la izquierda del hueco cerrado: dos largueros apoyados en el andador y cinco peldaños.
        val e = delHueco.s0 + 0.35f
        val pie0 = enMuro(e, 0f, 1.9f); val pie1 = enMuro(e + 0.45f, 0f, 1.9f)
        val tope0 = enMuro(e, alto + 0.7f, 0.95f); val tope1 = enMuro(e + 0.45f, alto + 0.7f, 0.95f)
        val larguero = v.cara(lerp(C.TABLA, C.PINO, 0.3f), V3(0f, 0.2f, -1f), 0.05f, lumbre)
        val g = 0.07f * CamaraColonos.k(CamaraColonos.muro(e, 1.4f).y)
        drawLine(larguero, pie0, tope0, g); drawLine(larguero, pie1, tope1, g)
        for (i in 1..5) { val f = i / 6f; drawLine(lerp(larguero, C.NEGRA, 0.15f), pie0 + (tope0 - pie0) * f, pie1 + (tope1 - pie1) * f, g * 0.8f) }
    }

    /** Los postes altos del portón y su viga, que asoman sobre el muro (el portón se reconoce de lejos), y su bombilla. */
    private fun DrawScope.porton(v: MiradaColonos) {
        val t = PORTON; val k = CamaraColonos.k(CamaraColonos.muro(t.medio).y)
        val lumbre = lumbreEn(v, t.medio)
        val poste = v.cara(C.TABLA_OSC, CamaraColonos.MURO_DENTRO, 0.06f, lumbre)
        for (s in listOf(t.s0 - 0.08f, t.s1 - 0.08f)) drawPath(cuadro(s, s + 0.16f, 0f, POSTES_PORTON, 0.05f), poste)
        drawPath(cuadro(t.s0 - 0.25f, t.s1 + 0.25f, POSTES_PORTON - 0.18f, POSTES_PORTON, 0.05f), poste)
        val filo = if (v.sol.luna) 0f else v.sol.fuerza
        if (filo > 0.05f) drawLine(lerp(v.l.tono(Color(0xFFFFE6B8)), v.l.solColor, 0.3f).copy(alpha = (0.6f * filo).coerceIn(0f, 1f)), enMuro(t.s0 - 0.25f, POSTES_PORTON, 0.05f), enMuro(t.s1 + 0.25f, POSTES_PORTON, 0.05f), 0.9f)
        if (HorasColonos.Bombilla.PORTON !in v.bombillas) return
        val foco = enMuro(t.medio, POSTES_PORTON - 0.35f, 0.15f)
        resplandor(foco + Offset(0f, 0.5f * k), 1.5f * k, 0.75f * v.noche, C.BOMBILLA)
        drawCircle(C.BOMBILLA, 0.09f * k, foco)
    }

    /** El fuego del 2 de agosto de 2029: lenguas separadas e inclinadas por el viento, el humo alumbrado y el resplandor. */
    private fun DrawScope.fuego(v: MiradaColonos, t: Tramo, alto: Float, az: Azar) {
        val k = CamaraColonos.k(CamaraColonos.muro(t.medio).y)
        var s = t.s0 + 0.3f; var i = 0
        while (s < t.s1) {
            val pie = enMuro(s, alto * az.entre(0.6f, 0.95f))
            llama(pie, az.entre(1.2f, 2.4f) * k, 0f, i + t.orden * 7)
            s += az.entre(0.5f, 0.9f); i++
        }
        resplandor(enMuro(t.medio, alto), 3.5f * k, 0.5f + 0.5f * v.noche, C.LUMBRE)
    }
}
