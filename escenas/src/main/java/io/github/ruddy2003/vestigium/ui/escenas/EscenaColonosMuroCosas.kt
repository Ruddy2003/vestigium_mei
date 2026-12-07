package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Senal
import io.github.ruddy2003.vestigium.ui.escenas.MuroColonos.Tramo
import io.github.ruddy2003.vestigium.ui.escenas.PiezasColonos.alambre
import io.github.ruddy2003.vestigium.ui.escenas.PiezasColonos.farol
import io.github.ruddy2003.vestigium.ui.escenas.SitioColonos.MURO_E
import io.github.ruddy2003.vestigium.ui.escenas.SitioColonos.PORTON_ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.SitioColonos.PORTON_N
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.humo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor

/**
 * Lo que va en el muro además de su materia: el portón con su bombilla (y, según los días, sus cadenas, el carro
 * atravesado, el banco y el sombrero, la lista de guardias), el hueco del este con el carro volcado y el alambre, la tabla
 * de la flecha, el fuego del 2 de agosto de 2029, la carretilla de la piedra y los faroles de la guardia.
 */
internal object MuroCosasColonos {
    private val C = ColorColonos
    /** La normal de la cara de dentro del muro del este, en el mundo. */
    private val CARA = SitioColonos.mundo(V3(-1f, 0f, 0f))

    /** Dónde está en el muro del este el punto del norte [n] a [alto] metros, [adentro] hacia el pueblo. */
    private fun e(n: Float, alto: Float, adentro: Float = 0f) = MuroColonos.enEste(n, alto, adentro)

    /** El portón: dos hojas de tablas con su travesaño en zeta, entre dos postes más altos; abierto cuando sale la cuadrilla. */
    fun DrawScope.porton(v: VistaColonos, t: Tramo, pinta: (Color) -> Color, k: Float) {
        val n0 = PORTON_N - PORTON_ANCHO / 2f; val n1 = PORTON_N + PORTON_ANCHO / 2f
        val abierto = Senal.PORTON_ABIERTO in v.senales || Senal.CARROS_EN_EL_PORTON in v.senales || Senal.CAMINO_AL_ARROYO in v.senales
        for (n in listOf(n0, n1)) PiezasColonos.run { poste(e(n, 2.75f), e(n, 0f), (0.16f * k).coerceIn(1f, 3f), pinta(C.PINO), pinta(C.TABLA_OSC)) }
        if (abierto) {
            // Las hojas, abiertas hacia dentro; por el hueco se ve el llano.
            for ((n, dir) in listOf(n0 to 1f, n1 to -1f)) drawPath(poligono(e(n, 2.3f), e(n + 0.3f * dir, 2.3f, 0.95f), e(n + 0.3f * dir, 0.1f, 0.95f), e(n, 0.1f)), pinta(lerp(C.TABLA, C.PINO, 0.2f)))
            return
        }
        for ((a, b) in listOf(n0 to PORTON_N, PORTON_N to n1)) {
            drawPath(poligono(e(a, 2.3f), e(b, 2.3f), e(b, 0.08f), e(a, 0.08f)), pinta(lerp(C.TABLA, C.PINO, 0.25f)))
            for (i in 1 until 5) { val n = a + (b - a) * i / 5f; drawLine(pinta(C.TABLA_OSC), e(n, 2.3f), e(n, 0.08f), 0.4f) }
            drawLine(pinta(C.TABLA_OSC), e(a, 0.4f), e(b, 1.9f), (0.1f * k).coerceIn(0.6f, 2f))
            for (h in listOf(0.4f, 1.9f)) drawLine(pinta(C.TABLA_OSC), e(a, h), e(b, h), (0.1f * k).coerceIn(0.6f, 2f))
        }
        if (Senal.CADENAS in v.senales) {
            // Las cadenas del asedio, de poste a poste, en dos vueltas.
            for (h in listOf(1.0f, 1.4f)) drawPath(alambre(e(n0, h, 0.05f), e(n1, h, 0.05f), 2.5f), pinta(C.LAMINA_OSC), style = Stroke((0.05f * k).coerceIn(0.6f, 1.4f)))
        }
    }

    /** La tabla gris de la flecha («que señala hacia algún sitio que ya no existe»), en el tramo que cerró el hueco. */
    fun DrawScope.tablaDeLaFlecha(v: VistaColonos, t: Tramo, pinta: (Color) -> Color, k: Float) {
        val s0 = t.s0 + (t.s1 - t.s0) * 0.25f; val s1 = s0 + 1.6f
        val p = { s: Float, h: Float -> MuroColonos.p(s, h, 0.02f) }
        val recien = Senal.TABLA_RECIEN_CLAVADA in v.senales
        drawPath(poligono(p(s0, 1.35f), p(s1, 1.38f), p(s1, 1.05f), p(s0, 1.02f)), pinta(if (recien) lerp(C.TABLA, C.CAL, 0.35f) else lerp(C.TABLA, C.CAL, 0.2f)))
        // La flecha: un trazo con su punta, de pintura blanca vieja.
        val a = p(s0 + 0.25f, 1.2f); val b = p(s1 - 0.25f, 1.21f)
        drawLine(pinta(C.CAL), a, b, (0.06f * k).coerceIn(0.5f, 1.4f))
        val dir = (b - a).let { it / it.getDistance().coerceAtLeast(0.1f) }; val nrm = Offset(-dir.y, dir.x) * (0.1f * k)
        drawPath(poligono(b + dir * (0.12f * k), b + nrm, b - nrm), pinta(C.CAL))
    }

    /** El muro que arde: llamas a lo largo de lo quemable, su resplandor y el humo negro que se tumba con el viento. */
    fun DrawScope.fuego(v: VistaColonos, t: Tramo, alto: Float) {
        val az = SitioColonos.fijo("fuego", t.semilla)
        val cuantas = ((t.s1 - t.s0) / 0.5f).toInt().coerceAtLeast(2)
        for (i in 0 until cuantas) {
            val s = t.s0 + (t.s1 - t.s0) * (i + 0.5f) / cuantas
            val pie = MuroColonos.p(s, alto * az.entre(0.6f, 1f)); val (e, n) = MuroColonos.punto(s); val k = SitioColonos.k(e, n)
            val h = k * az.entre(0.6f, 1.5f)
            drawPath(poligono(pie + Offset(-0.18f * k, 0f), pie + Offset(az.entre(-0.1f, 0.1f) * k, -h), pie + Offset(0.18f * k, 0f)), Color(0xFFFF8A2A).copy(alpha = 0.9f))
            drawPath(poligono(pie + Offset(-0.08f * k, 0f), pie + Offset(0f, -h * 0.6f), pie + Offset(0.08f * k, 0f)), Color(0xFFFFD27A))
            resplandor(pie, 2.2f * k, 0.45f, Color(0xFFFF8A2A))
        }
        val medio = MuroColonos.p((t.s0 + t.s1) / 2f, alto)
        humo(v.l, medio, 80f, 34f, 0f, viento = 0.6f, oscuro = 0.85f, lejos = 0.2f, semilla = t.semilla, bocanadas = 8, fuerza = 0.9f)
    }

    /** Todo lo de los días y las épocas, en el muro y a su pie. */
    fun DrawScope.cosas(v: VistaColonos) {
        if (EscenaColonos.carroVolcado(v.m)) hueco(v)
        portonDeNoche(v)
        if (EscenaColonos.listaDeGuardias(v.m)) listaDeGuardias(v)
        if (EscenaColonos.bancoYSombrero(v.m)) bancoYSombrero(v)
        if (Senal.CADENAS in v.senales) asedio(v)
        if (EscenaColonos.carretilla(v.m) || Senal.ULTIMA_PIEDRA in v.senales) carretilla(v)
        if (Senal.FARDOS_EN_EL_PORTON in v.senales || Senal.CARROS_EN_EL_PORTON in v.senales || Senal.CARROS_DE_LOS_NUEVOS in v.senales) llegados(v)
        faroles(v)
    }

    /** El hueco del este: un carro volcado, con las ruedas al aire, y alambre de púas tendido; con la jauría, estacas afiladas. */
    private fun DrawScope.hueco(v: VistaColonos) {
        val n0 = SitioColonos.HUECO_DESDE; val n1 = SitioColonos.HUECO_HASTA; val k = SitioColonos.kp(MURO_E, (n0 + n1) / 2f)
        val pinta = { c: Color -> v.cara(c, CARA, e((n0 + n1) / 2f, 0.6f), 0.1f) }
        // El carro volcado: la caja de tablas de lado y una rueda arriba.
        drawPath(poligono(e(n0 + 0.6f, 1.1f, -0.2f), e(n1 - 0.9f, 1.0f, -0.2f), e(n1 - 0.9f, 0f, -0.1f), e(n0 + 0.6f, 0f, -0.1f)), pinta(C.TABLA_OSC))
        val rueda = e(n1 - 1.4f, 1.35f, -0.1f)
        drawCircle(pinta(C.TABLA_OSC), 0.42f * k, rueda, style = Stroke((0.06f * k).coerceIn(0.5f, 1.4f)))
        for (i in 0 until 4) { val a = i * 0.785f; drawLine(pinta(C.TABLA_OSC), rueda, rueda + Offset(kotlin.math.cos(a), kotlin.math.sin(a)) * (0.4f * k), 0.5f) }
        // El alambre de púas, en tres hilos de poste a poste; con la jauría, más alambre y estacas afiladas en la nieve.
        val jauria = Senal.HUELLAS_Y_ESTACAS in v.senales
        for (j in 0 until if (jauria) 5 else 3) drawPath(alambre(e(n0, 0.35f + 0.32f * j), e(n1, 0.35f + 0.32f * j), 1.2f), pinta(C.LAMINA_OSC).copy(alpha = 0.8f), style = Stroke(0.45f))
        if (jauria) {
            val az = SitioColonos.fijo("estacas")
            repeat(9) { val n = az.entre(n0, n1); val pie = e(n, 0f, -az.entre(0.2f, 1.2f)); drawLine(pinta(C.PINO), pie, pie + Offset(-0.2f * k, -0.9f * k), (0.06f * k).coerceIn(0.5f, 1.3f)) }
        }
    }

    /** La bombilla del portón ya la pinta la luz; aquí, su casquillo y su cable en el poste. */
    private fun DrawScope.portonDeNoche(v: VistaColonos) {
        val q = LuzColonos.dondeCuelga(HorasColonos.Bombilla.PORTON)
        val foco = SitioColonos.p(q.x, SitioColonos.suelo(q.x, q.z) + q.y, q.z)
        drawLine(v.cara(C.NEGRA, CARA, foco, 0.1f), foco, e(PORTON_N + PORTON_ANCHO / 2f, 2.75f), 0.4f)
        drawCircle(v.cara(C.LAMINA_OSC, CARA, foco, 0.1f), 0.8f, foco)
    }

    /** La tabla de la lista de guardias: rayas de carbón en filas (sin letras), junto al portón. */
    private fun DrawScope.listaDeGuardias(v: VistaColonos) {
        val n = PORTON_N + PORTON_ANCHO / 2f + 0.7f; val pinta = { c: Color -> v.cara(c, CARA, e(n, 1.4f), 0.1f) }
        drawPath(poligono(e(n, 1.7f, 0.03f), e(n + 0.7f, 1.7f, 0.03f), e(n + 0.7f, 1.15f, 0.03f), e(n, 1.15f, 0.03f)), pinta(if (Senal.LISTA_NUEVA in v.senales) lerp(C.PINO, C.CAL, 0.3f) else C.PINO))
        for (f in 0 until 4) drawLine(pinta(C.NEGRA), e(n + 0.08f, 1.6f - 0.12f * f, 0.04f), e(n + 0.5f - 0.08f * (f % 2), 1.6f - 0.12f * f, 0.04f), 0.4f)
    }

    /** El banco vacío y el sombrero de paja colgado de un clavo, junto al portón, «que nadie quita». */
    private fun DrawScope.bancoYSombrero(v: VistaColonos) {
        val n = PORTON_N - PORTON_ANCHO / 2f - 1.2f; val k = SitioColonos.kp(MURO_E, n)
        val pinta = { c: Color -> v.cara(c, CARA, e(n, 0.5f), 0.1f) }
        drawPath(poligono(e(n - 0.7f, 0.45f, 0.5f), e(n + 0.6f, 0.45f, 0.5f), e(n + 0.6f, 0.45f, 0.15f), e(n - 0.7f, 0.45f, 0.15f)), pinta(C.PINO))
        for (s in listOf(n - 0.6f, n + 0.5f)) drawLine(pinta(C.TABLA_OSC), e(s, 0.45f, 0.45f), e(s, 0f, 0.45f), (0.06f * k).coerceIn(0.5f, 1.2f))
        val clavo = e(n + 0.1f, 1.55f, 0.02f)
        drawOval(pinta(C.ESPIGA), Offset(clavo.x - 0.28f * k, clavo.y - 0.06f * k), Size(0.56f * k, 0.18f * k))
        drawOval(pinta(lerp(C.ESPIGA, C.PINO, 0.3f)), Offset(clavo.x - 0.14f * k, clavo.y - 0.16f * k), Size(0.28f * k, 0.16f * k))
    }

    /** El asedio: el carro atravesado delante del portón, cubetas junto al muro y la lámina con el agujero a la altura de los ojos. */
    private fun DrawScope.asedio(v: VistaColonos) {
        val k = SitioColonos.kp(MURO_E, PORTON_N)
        val pinta = { c: Color -> v.cara(c, CARA, e(PORTON_N, 0.6f), 0.1f) }
        drawPath(poligono(e(PORTON_N - 1.6f, 1.0f, 1.4f), e(PORTON_N + 1.6f, 1.0f, 1.4f), e(PORTON_N + 1.6f, 0.45f, 1.4f), e(PORTON_N - 1.6f, 0.45f, 1.4f)), pinta(C.TABLA_OSC))
        for (n in listOf(PORTON_N - 1.1f, PORTON_N + 1.1f)) drawCircle(pinta(C.NEGRA), 0.4f * k, e(n, 0.4f, 1.5f), style = Stroke((0.07f * k).coerceIn(0.6f, 1.5f)))
        for (n in listOf(-3f, 1f, 5f, 15f)) { val q = e(n, 0f, 0.6f); drawRect(pinta(C.LAMINA), Offset(q.x - 0.15f * k, q.y - 0.35f * k), Size(0.3f * k, 0.35f * k)) }
        val agujero = e(PORTON_N + 3.2f, 1.55f, 0.02f); drawCircle(pinta(C.NEGRA), (0.05f * k).coerceAtLeast(0.6f), agujero)
    }

    /** La carretilla de una rueda y el montón de piedra redonda del arroyo, al pie del tramo donde se trabaja. */
    private fun DrawScope.carretilla(v: VistaColonos) {
        val siguiente = MuroColonos.TRAMOS.filter { MuroColonos.hecho(v.m, it) != MuroColonos.Hecho.PIEDRA && it.tipo != MuroColonos.Tipo.PORTON }.minByOrNull { it.orden }
        val s = siguiente?.let { (it.s0 + it.s1) / 2f } ?: 6f
        val (e0, n0) = MuroColonos.punto(s); val k = SitioColonos.k(e0, n0)
        val pinta = { c: Color -> v.cara(c, V3(-0.5f, 0.6f, -0.3f), MuroColonos.p(s, 0.4f, 1.5f), 0.1f) }
        val az = SitioColonos.fijo("piedras")
        repeat(12) { val q = MuroColonos.p(s + az.entre(-0.9f, 0.9f), az.entre(0f, 0.35f), az.entre(0.8f, 1.8f)); val r = 0.16f * k; drawOval(pinta(lerp(C.PIEDRA, C.CAL, az.entre(0f, 0.3f))), Offset(q.x - r, q.y - r * 0.75f), Size(2f * r, 1.5f * r)) }
        val rueda = MuroColonos.p(s - 1.8f, 0.18f, 2.2f)
        drawPath(poligono(MuroColonos.p(s - 1.7f, 0.55f, 2.0f), MuroColonos.p(s - 0.7f, 0.6f, 2.0f), MuroColonos.p(s - 0.8f, 0.3f, 2.1f), MuroColonos.p(s - 1.6f, 0.3f, 2.1f)), pinta(lerp(C.LAMINA, C.OXIDO, 0.4f)))
        drawCircle(pinta(C.NEGRA), 0.18f * k, rueda)
        if (Senal.ULTIMA_PIEDRA in v.senales) {
            val q = MuroColonos.p(s, 2.3f, 0.1f); drawCircle(pinta(C.LADRILLO), 0.15f * k, q)
        }
    }

    /** Los que llegan: fardos y, los días de los carros, un carro con su toldo junto al portón, por dentro. */
    private fun DrawScope.llegados(v: VistaColonos) {
        val k = SitioColonos.kp(MURO_E - 3f, PORTON_N)
        val pinta = { c: Color -> v.cara(c, V3(-0.6f, 0.5f, -0.4f), e(PORTON_N, 0.5f, 3f), 0.1f) }
        for ((i, n) in listOf(PORTON_N - 1.5f, PORTON_N - 0.8f, PORTON_N + 1.4f).withIndex()) {
            val q = e(n, 0f, 2.2f + 0.3f * i); drawOval(pinta(if (i == 1) C.LADRILLO else C.GACETA), Offset(q.x - 0.3f * k, q.y - 0.4f * k), Size(0.6f * k, 0.45f * k))
        }
        if (Senal.CARROS_EN_EL_PORTON in v.senales || Senal.CARROS_DE_LOS_NUEVOS in v.senales) {
            drawPath(poligono(e(PORTON_N - 2.5f, 1.8f, 4f), e(PORTON_N + 0.8f, 1.8f, 4f), e(PORTON_N + 0.8f, 0.5f, 4f), e(PORTON_N - 2.5f, 0.5f, 4f)), pinta(C.GACETA))
            for (n in listOf(PORTON_N - 2f, PORTON_N + 0.3f)) drawCircle(pinta(C.NEGRA), 0.45f * k, e(n, 0.45f, 4.1f), style = Stroke(0.8f))
        }
    }

    /**
     * Los frascos-farol de la guardia en el andador: dos de noche, uno por nombre a lo largo del muro el día de los
     * nombres («una corona de luces pequeñas»), el de Nora, y ninguno en el asedio.
     */
    private fun DrawScope.faroles(v: VistaColonos) {
        val cuantos = HorasColonos.faroles(v.m); if (cuantos == 0 || v.encierro) return
        val sitios = if (cuantos >= 10) (0 until cuantos).map { 2.5f + it * 3.6f } else listOf(9f, 20f, 27f).take(cuantos)
        for (s in sitios) {
            val (e0, n0) = MuroColonos.punto(s); val k = SitioColonos.k(e0, n0)
            val q = MuroColonos.p(s, 1.2f, 0.3f)
            farol(q, (0.3f * k).coerceIn(1.6f, 5f), 1f, v.noche)
            resplandor(q, 1.8f * k, 0.3f * v.noche, C.BOMBILLA)
        }
    }
}
