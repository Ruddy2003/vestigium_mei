package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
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
 * El muro del este **de frente** (S21): la banda que manda, de lado a lado del cuadro, más oscura que el llano y con su
 * canto recortado contra él. **Ocho tramos grandes, cada uno de una sola cosa** (la caja de un camión, tablas de todos
 * los anchos, lámina con óxido, el hueco, la puerta azul, el portón, puertas de coche), con el andador por dentro.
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

    /** Los tramos, de izquierda a derecha. Lo de fecha (el hueco, lo quemado, la primera piedra) queda en el centro, a la vista. */
    val TRAMOS = listOf(
        Tramo(0f, 5f, Tipo.CAJA_CAMION, 2.55f, false, false, 8),
        Tramo(5f, 9f, Tipo.TABLAS, 2.3f, false, false, 5),
        Tramo(9f, 12f, Tipo.LAMINA, 2.2f, false, false, 3),
        Tramo(12f, 14.4f, Tipo.TABLAS, 2.4f, true, false, 0),
        Tramo(14.4f, 17.6f, Tipo.TABLAS, 2.3f, true, true, 1),
        Tramo(17.6f, 20f, Tipo.PUERTA_AZUL, 2.25f, false, false, 2),
        Tramo(20f, 22.4f, Tipo.PORTON, 2.5f, false, false, -1),
        Tramo(22.4f, 25.4f, Tipo.PUERTA_COCHE, 2.05f, false, false, 4),
        Tramo(25.4f, 29f, Tipo.CAJA_CAMION, 2.55f, false, false, 6),
        Tramo(29f, 33f, Tipo.LAMINA, 2.2f, false, false, 7),
    )
    private const val CON_PIEDRA = 9

    /** El portón: su sitio en [s]. */
    val PORTON: Tramo = TRAMOS.first { it.tipo == Tipo.PORTON }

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
        andador(v)
        portonDeNoche(v)
    }

    /** El cuadro de [s0] a [s1] y de [h0] a [h1] metros, en la cara de dentro, [adentro] metros hacia el pueblo. */
    private fun cuadro(s0: Float, s1: Float, h0: Float, h1: Float, adentro: Float = 0f): Path =
        poligono(enMuro(s0, h1, adentro), enMuro(s1, h1, adentro), enMuro(s1, h0, adentro), enMuro(s0, h0, adentro))

    /** El color del material [c] en la cara de dentro del muro, en [s] a la altura [h] (con la sombra de la casa, si le llega). */
    private fun pinta(v: MiradaColonos, c: Color, s: Float, lumbre: Float = 0f): Color = v.cara(c, CamaraColonos.MURO_DENTRO, CamaraColonos.lejos(CamaraColonos.muro(s).y), lumbre)

    private fun DrawScope.tramo(v: MiradaColonos, t: Tramo) {
        val hecho = hecho(v.m, t); if (hecho == Hecho.NADA) { hueco(v, t); return }
        val alto = alto(v.m, t)
        val az = Azar(Semilla.de("colonos", "frente", t.s0.toInt()))
        val propio = when (hecho) {
            Hecho.PIEDRA -> C.PIEDRA
            Hecho.QUEMADO, Hecho.ARDIENDO -> C.QUEMADO
            Hecho.TABLAS, Hecho.NADA -> when (t.tipo) {
                Tipo.TABLAS -> if (t.enHueco) lerp(C.PINO, C.TABLA, 0.3f) else lerp(C.TABLA, C.NEGRA, 0.32f)
                Tipo.LAMINA -> lerp(lerp(C.LAMINA, C.OXIDO, 0.55f), C.NEGRA, 0.25f)
                Tipo.PUERTA_COCHE -> lerp(lerp(C.OXIDO, C.LAMINA, 0.35f), C.NEGRA, 0.2f)
                Tipo.CAJA_CAMION -> lerp(C.LAMINA, C.CAL, 0.1f)
                Tipo.PUERTA_AZUL -> lerp(C.TABLA, C.NEGRA, 0.3f)
                Tipo.PORTON -> lerp(C.TABLA, C.NEGRA, 0.22f)
            }
        }
        val lumbre = v.lumbreEn(CamaraColonos.muro(t.medio).x, CamaraColonos.muro(t.medio).y) * 0.7f
        val luz = pinta(v, propio, t.medio, lumbre)
        val forma = silueta(t, hecho, alto, az)
        // La cara, más honda al pie (la tierra le sube) y con el canto más claro.
        drawPath(forma, Brush.verticalGradient(0f to lerp(luz, Color.White, 0.04f), 0.7f to luz, 1f to lerp(luz, C.NEGRA, 0.22f), startY = enMuro(t.medio, alto).y, endY = enMuro(t.medio, 0f).y))
        clipPath(forma) {
            materia(v, t, hecho, alto, luz, az)
            sombraDeLaCasa(v, t, alto, propio)
        }
        canto(v, t, hecho, alto, az)
        if (hecho == Hecho.ARDIENDO) fuego(v, t, alto, az)
    }

    /** La silueta del tramo: el canto de cada cosa (las tablas desparejas, la lámina ondulada, la caja recta, lo quemado roto). */
    private fun silueta(t: Tramo, hecho: Hecho, alto: Float, az: Azar): Path {
        val arriba = ArrayList<Offset>()
        when {
            hecho == Hecho.QUEMADO -> { var s = t.s0; while (s < t.s1) { val f = (s + az.entre(0.2f, 0.45f)).coerceAtMost(t.s1); val h = alto * az.entre(0.55f, 1.25f); arriba += enMuro(s, h); arriba += enMuro(f, h * az.entre(0.7f, 1f)); s = f } }
            hecho == Hecho.PIEDRA -> { var s = t.s0; while (s < t.s1) { val f = (s + 0.5f).coerceAtMost(t.s1); arriba += enMuro(s, alto + az.entre(-0.04f, 0.05f)); s = f }; arriba += enMuro(t.s1, alto) }
            t.tipo == Tipo.TABLAS || t.tipo == Tipo.PORTON -> { var s = t.s0; while (s < t.s1) { val f = (s + az.entre(0.22f, 0.4f)).coerceAtMost(t.s1); val h = alto + az.entre(-0.14f, 0.12f); arriba += enMuro(s, h); arriba += enMuro(f, h); s = f } }
            t.tipo == Tipo.LAMINA -> { arriba += enMuro(t.s0, alto); arriba += enMuro(t.s0 + (t.s1 - t.s0) * 0.5f, alto + 0.06f); arriba += enMuro(t.s1, alto - 0.04f) }
            t.tipo == Tipo.CAJA_CAMION || t.tipo == Tipo.PUERTA_COCHE || t.tipo == Tipo.PUERTA_AZUL -> { arriba += enMuro(t.s0, alto); arriba += enMuro(t.s1, alto) }
        }
        return Path().apply {
            moveTo(enMuro(t.s0, 0f)); arriba.forEach { lineTo(it) }; lineTo(enMuro(t.s1, 0f)); close()
        }
    }

    private fun Path.moveTo(p: Offset) = moveTo(p.x, p.y)
    private fun Path.lineTo(p: Offset) = lineTo(p.x, p.y)

    /** Lo que hace que el tramo se lea de lo que es, con pocas divisiones grandes. */
    private fun DrawScope.materia(v: MiradaColonos, t: Tramo, hecho: Hecho, alto: Float, luz: Color, az: Azar) {
        val raya = lerp(luz, C.NEGRA, 0.42f).copy(alpha = 0.7f); val claro = lerp(luz, Color.White, 0.12f)
        val k = CamaraColonos.k(CamaraColonos.muro(t.medio).y)
        when (hecho) {
            Hecho.PIEDRA -> {
                // Piedra redonda y gris pegada con barro y cal: hileras de cantos con su lado de luz arriba.
                val filas = (alto / 0.3f).toInt()
                for (f in 0 until filas) { var s = t.s0 + az.entre(0f, 0.2f); while (s < t.s1) { val w = az.entre(0.25f, 0.4f); val c = enMuro(s + w / 2f, (f + 0.5f) * alto / filas); mancha(c + Offset(0f, -0.06f * k), w * k * 0.42f, 0.1f * k, claro, 0.55f); mancha(c + Offset(0f, 0.07f * k), w * k * 0.4f, 0.06f * k, raya, 0.4f); s += w } }
            }
            Hecho.QUEMADO, Hecho.ARDIENDO -> { var s = t.s0; while (s < t.s1) { drawLine(lerp(luz, C.NEGRA, 0.6f), enMuro(s, 0f), enMuro(s, alto * 1.2f), 0.7f); s += az.entre(0.2f, 0.4f) } }
            Hecho.TABLAS, Hecho.NADA -> when (t.tipo) {
                Tipo.TABLAS, Tipo.PORTON -> {
                    var s = t.s0; var i = 0
                    while (s < t.s1) {
                        val f = (s + az.entre(0.22f, 0.4f)).coerceAtMost(t.s1)
                        if (i % 3 == 1) drawPath(cuadro(s, f, 0f, alto + 0.2f), lerp(luz, if (az.real() > 0.5f) C.PINO else C.NEGRA, 0.12f))
                        drawLine(raya, enMuro(f, 0f), enMuro(f, alto + 0.2f), 0.6f)
                        s = f; i++
                    }
                    if (t.tipo == Tipo.PORTON) {
                        // Dos hojas con su travesaño y su cruz.
                        val m = t.medio
                        drawLine(lerp(luz, C.NEGRA, 0.55f), enMuro(m, 0f), enMuro(m, alto), 1.1f)
                        for (h in listOf(0.35f, alto - 0.4f)) drawPath(cuadro(t.s0, t.s1, h, h + 0.16f, -0.03f), lerp(luz, C.NEGRA, 0.2f))
                        drawLine(lerp(luz, C.NEGRA, 0.3f), enMuro(t.s0, 0.45f), enMuro(m, alto - 0.45f), 1.2f)
                        drawLine(lerp(luz, C.NEGRA, 0.3f), enMuro(t.s1, 0.45f), enMuro(m, alto - 0.45f), 1.2f)
                    }
                }
                Tipo.LAMINA -> {
                    var s = t.s0
                    while (s < t.s1) { drawLine(raya.copy(alpha = 0.35f), enMuro(s, 0f), enMuro(s, alto), 0.5f); s += 0.16f }
                    // El óxido: chorreones desde los clavos de arriba.
                    repeat(4) { val q = az.entre(t.s0 + 0.2f, t.s1 - 0.2f); drawPath(cuadro(q, q + az.entre(0.2f, 0.5f), alto * az.entre(0.1f, 0.5f), alto * 0.96f), lerp(luz, C.OXIDO, 0.4f).copy(alpha = 0.6f)) }
                }
                Tipo.CAJA_CAMION -> {
                    // La caja: paneles con costillas, y la franja de su letrero borrado.
                    var s = t.s0 + 0.9f
                    while (s < t.s1) { drawPath(cuadro(s, s + 0.08f, 0.05f, alto - 0.05f, -0.02f), claro); drawLine(raya, enMuro(s + 0.08f, 0.05f), enMuro(s + 0.08f, alto - 0.05f), 0.6f); s += 0.9f }
                    drawPath(cuadro(t.s0 + 0.2f, t.s1 - 0.3f, alto * 0.55f, alto * 0.72f), lerp(luz, C.LADRILLO, 0.18f))
                }
                Tipo.PUERTA_COCHE -> {
                    // Tres puertas de coche, una sobre otra donde hace falta, cada una con su hueco de ventana.
                    val n = 3; val w = (t.s1 - t.s0) / n
                    for (i in 0 until n) {
                        val a = t.s0 + i * w + 0.05f; val b = a + w - 0.1f
                        val tinte = listOf(lerp(luz, C.AZUL, 0.25f), luz, lerp(luz, C.CAL, 0.2f))[i]
                        drawPath(cuadro(a, b, 0.1f, alto - 0.05f), tinte)
                        drawPath(cuadro(a + 0.12f, b - 0.12f, alto * 0.58f, alto - 0.18f), lerp(tinte, C.NEGRA, 0.55f))
                        drawLine(raya, enMuro(b, 0.1f), enMuro(b, alto - 0.05f), 0.7f)
                    }
                }
                Tipo.PUERTA_AZUL -> {
                    // La puerta azul, el acento del cuadro, en su marco de tablas.
                    val a = t.s0 + 0.55f; val b = t.s1 - 0.7f
                    val azul = pinta(v, C.AZUL, t.medio)
                    drawPath(cuadro(a, b, 0f, alto - 0.12f), azul)
                    drawPath(cuadro(a + 0.12f, b - 0.12f, 0.25f, alto * 0.45f), lerp(azul, C.NEGRA, 0.18f))
                    drawPath(cuadro(a + 0.12f, b - 0.12f, alto * 0.52f, alto - 0.3f), lerp(azul, C.NEGRA, 0.18f))
                    drawLine(lerp(azul, Color.White, 0.25f), enMuro(a, alto - 0.12f), enMuro(b, alto - 0.12f), 0.8f)
                    drawLine(raya, enMuro(t.s0 + 0.3f, 0f), enMuro(t.s0 + 0.3f, alto), 0.6f)
                }
            }
        }
    }

    /** El canto de arriba: la luz que lo roza (a contraluz por la mañana, un filo encendido) y, con nieve, su copete. */
    private fun DrawScope.canto(v: MiradaColonos, t: Tramo, hecho: Hecho, alto: Float, az: Azar) {
        if (hecho == Hecho.QUEMADO) return
        val filo = if (v.sol.luna) 0f else v.sol.fuerza * (if (v.sol.dir.z > 0.2f) 0.9f else 0.35f)
        if (filo > 0.05f) drawLine(lerp(v.l.tono(Color(0xFFFFE6B8)), v.l.solColor, 0.3f).copy(alpha = (0.75f * filo).coerceIn(0f, 1f)), enMuro(t.s0, alto + 0.02f), enMuro(t.s1, alto + 0.02f), 1.1f)
        if (v.nieve > 0.2f) drawPath(cuadro(t.s0, t.s1, alto, alto + 0.12f * v.nieve), v.l.tono(C.NIEVE))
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
        // Los dos postes que quedan, el alambre entre ellos y el carro volcado, de lado, con las ruedas al aire.
        val poste = pinta(v, C.TABLA_OSC, t.medio)
        for (s in listOf(t.s0 + 0.05f, t.s1 - 0.05f)) drawPath(cuadro(s - 0.08f, s + 0.08f, 0f, 2.2f), poste)
        val alambre = lerp(poste, C.LAMINA, 0.4f).copy(alpha = 0.7f)
        for (h in listOf(0.5f, 1.0f, 1.5f)) drawLine(alambre, enMuro(t.s0, h), enMuro(t.s1, h + 0.05f), 0.5f)
        if (!EscenaColonos.carroVolcado(v.m)) return
        val a = t.s0 + 0.5f; val b = t.s0 + 2.3f
        val caja = pinta(v, lerp(C.TABLA, C.OXIDO, 0.3f), t.medio)
        drawPath(poligono(enMuro(a, 0f, -1.2f), enMuro(b, 0f, -1.2f), enMuro(b, 0.95f, -1.2f), enMuro(a, 0.95f, -1.2f)), caja)
        drawPath(poligono(enMuro(a, 0.95f, -1.2f), enMuro(b, 0.95f, -1.2f), enMuro(b, 1.05f, -0.6f), enMuro(a, 1.05f, -0.6f)), lerp(caja, Color.White, 0.12f))
        // La rueda de rayos que queda al aire (la otra, del lado del muro, no se ve): dos ruedas juntas se leían como ojos.
        val rueda = pinta(v, lerp(C.TABLA_OSC, C.NEGRA, 0.3f), t.medio); val k = CamaraColonos.k(16.5f)
        val c = enMuro(a + 0.5f, 1.3f, -0.9f); val rx = 0.34f * k; val ry = 0.2f * k
        drawOval(rueda, Offset(c.x - rx, c.y - ry), androidx.compose.ui.geometry.Size(2f * rx, 2f * ry), style = androidx.compose.ui.graphics.drawscope.Stroke(0.08f * k))
        drawLine(rueda, c + Offset(-rx, 0f), c + Offset(rx, 0f), 0.05f * k); drawLine(rueda, c + Offset(0f, -ry), c + Offset(0f, ry), 0.05f * k)
    }

    /** El andador de los guardias, por dentro: la tabla corrida a 1.25 m, con su sombra en el muro y sus postes. */
    private fun DrawScope.andador(v: MiradaColonos) {
        if (v.encierro) return
        val alto = 1.25f; val dentro = 0.85f
        val madera = C.TABLA_OSC
        val arriba = v.cara(madera, V3(0f, 1f, 0f), 0.06f); val frente = v.cara(madera, CamaraColonos.MURO_DENTRO, 0.06f)
        for (t in TRAMOS) {
            if (hecho(v.m, t) == Hecho.NADA || t.tipo == Tipo.PORTON) continue
            val muroAlto = alto(v.m, t); if (muroAlto < 1.6f) continue
            // Su sombra en el muro, debajo (cuando el sol da en la cara de dentro).
            if (v.sol.t(CamaraColonos.MURO_DENTRO) > 0f && !v.sol.luna) drawPath(cuadro(t.s0, t.s1, alto - 0.35f, alto), Color(0xFF1C1820).copy(alpha = 0.22f * v.sol.fuerza))
            drawPath(cuadro(t.s0, t.s1, alto, alto + 0.05f, dentro), arriba)
            drawPath(cuadro(t.s0, t.s1, alto - 0.12f, alto, dentro), frente)
            var s = t.s0 + 0.4f
            while (s < t.s1) { drawPath(cuadro(s, s + 0.1f, 0f, alto - 0.12f, dentro), lerp(frente, C.NEGRA, 0.2f)); s += 2.1f }
        }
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

    /** La bombilla del portón, colgada de su viga: de noche, su luz en las dos hojas. */
    private fun DrawScope.portonDeNoche(v: MiradaColonos) {
        val t = PORTON; val k = CamaraColonos.k(CamaraColonos.muro(t.medio).y)
        // Los dos postes altos y la viga, que asoman sobre el muro: el portón se reconoce de lejos.
        val poste = v.cara(C.TABLA_OSC, CamaraColonos.MURO_DENTRO, 0.06f)
        for (s in listOf(t.s0, t.s1 - 0.14f)) drawPath(cuadro(s, s + 0.14f, 0f, 3.05f, 0.05f), poste)
        drawPath(cuadro(t.s0 - 0.1f, t.s1 + 0.1f, 2.9f, 3.05f, 0.05f), poste)
        if (HorasColonos.Bombilla.PORTON !in v.bombillas) return
        val foco = enMuro(t.medio, 2.75f, 0.1f)
        resplandor(foco + Offset(0f, 0.8f * k), 2.6f * k, 0.9f * v.noche, C.BOMBILLA)
        drawCircle(C.BOMBILLA, 0.09f * k, foco)
    }
}
