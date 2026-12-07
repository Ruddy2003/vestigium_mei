package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Muro
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Senal
import io.github.ruddy2003.vestigium.ui.escenas.MuroColonos.Tipo
import io.github.ruddy2003.vestigium.ui.escenas.MuroColonos.Tramo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar

/**
 * La materia de cada tramo del muro, pintada de verdad ahora que el tramo cercano sale grande: las tablas de distintos
 * anchos y edades (con su veta, sus nudos, sus travesaños y sus clavos), la lámina ondulada de colores (azul viejo, óxido,
 * verde lavado), las puertas de coche, la caja de un camión, la puerta azul, el letrero sin letras, el somier, el costado
 * de un armario; los parches de lámina clavados sobre las rendijas y el trapo rojo donde algo está flojo. De lejos, menos:
 * el detalle sale solo donde un metro mide más de ocho unidades.
 */
internal object MuroTramosColonos {
    private val C = ColorColonos
    /** El negro del carbón de lo quemado, más negro que el hollín. */
    private val CARBON = Color(0xFF1A1716)

    /** El verde lavado de una lámina y de la caja del camión. */
    private val VERDE = Color(0xFF718A6C)

    private fun q(s: Float, h: Float, o: Float = 0f) = MuroColonos.p(s, h, o)
    private fun cuadro(s0: Float, s1: Float, h0: Float, h1: Float, o: Float = 0f): Path = poligono(q(s0, h1, o), q(s1, h1, o), q(s1, h0, o), q(s0, h0, o))
    private fun g(k: Float, m: Float, lo: Float = 0.3f, hi: Float = 2.2f) = (m * k).coerceIn(lo, hi)

    /** Los clavos de una fila, cada [paso] metros: la cabeza clara con su sombra (solo de cerca). */
    private fun DrawScope.clavos(s0: Float, s1: Float, h: Float, paso: Float, pinta: (Color) -> Color, k: Float) {
        if (k < 9f) return
        val r = g(k, 0.016f, 0.35f, 1f); val cabeza = pinta(lerp(C.LAMINA, C.CAL, 0.35f)); val sombra = pinta(C.NEGRA).copy(alpha = 0.55f)
        var s = s0 + paso * 0.5f
        while (s < s1) { val c = q(s, h, 0.035f); drawCircle(sombra, r, c + Offset(r * 0.35f, r * 0.45f)); drawCircle(cabeza, r * 0.8f, c); s += paso }
    }

    /** Un parche de lámina ondulada clavado encima, con sus cuatro clavos y el chorro de óxido que baja. */
    private fun DrawScope.parche(s: Float, h: Float, ancho: Float, alto: Float, pinta: (Color) -> Color, k: Float, az: Azar) {
        val c = if (az.real() < 0.55f) lerp(C.LAMINA, C.OXIDO, 0.6f) else lerp(C.AZUL, C.LAMINA, 0.45f)
        val forma = poligono(q(s, h + alto, 0.03f), q(s + ancho, h + alto + az.entre(-0.05f, 0.05f), 0.03f), q(s + ancho, h, 0.03f), q(s, h, 0.03f))
        drawPath(forma, pinta(c))
        for (j in 1 until 5) { val u = s + ancho * j / 5f; drawLine(pinta(lerp(c, C.NEGRA, 0.35f)).copy(alpha = 0.6f), q(u, h + alto, 0.03f), q(u, h, 0.03f), g(k, 0.012f, 0.3f, 0.9f)) }
        drawLine(pinta(lerp(c, C.CAL, 0.3f)), q(s, h + alto, 0.03f), q(s + ancho, h + alto, 0.03f), g(k, 0.012f, 0.3f, 0.9f))
        drawLine(pinta(C.OXIDO).copy(alpha = 0.5f), q(s + ancho * 0.3f, h + 0.02f, 0.03f), q(s + ancho * 0.33f, (h - 0.4f).coerceAtLeast(0.05f), 0.03f), g(k, 0.035f, 0.4f, 1.8f))
        clavos(s, s + ancho, h + alto - 0.05f, ancho / 2f, pinta, k); clavos(s, s + ancho, h + 0.05f, ancho / 2f, pinta, k)
    }

    /** El trapo rojo, colgado de un clavo donde algo está flojo: un paño que cae con su pliegue. */
    fun DrawScope.trapo(s: Float, h: Float, pinta: (Color) -> Color, k: Float) {
        val a = q(s, h, 0.05f); val b = q(s + 0.22f, h - 0.03f, 0.05f); val pie = q(s + 0.08f, h - 0.55f, 0.06f)
        drawPath(poligono(a, b, pie + Offset(0.06f * k, 0f), pie - Offset(0.05f * k, 0f)), pinta(C.LADRILLO))
        drawLine(pinta(lerp(C.LADRILLO, C.NEGRA, 0.35f)), lerpO(a, b, 0.55f), pie + Offset(0.02f * k, 0f), g(k, 0.02f, 0.3f, 1.2f))
        drawLine(pinta(lerp(C.LADRILLO, C.CAL, 0.25f)), a, lerpO(a, pie, 0.85f), g(k, 0.015f, 0.3f, 0.9f))
    }

    private fun lerpO(a: Offset, b: Offset, t: Float) = PiezasColonos.lerpO(a, b, t)

    // ---------------------------------------------------------------- Las tablas

    /**
     * Tablas de pino rescatado de distintos anchos y edades: las nuevas, claras; las viejas, grises de sol; alguna con la
     * pintura roja o azul que traía; los topes desiguales (alguna cortada al sesgo), las rendijas, la veta, los nudos, los
     * dos travesaños con sus clavos y, en los tramos cercanos, un parche de lámina sobre una rendija.
     */
    fun DrawScope.tablas(v: VistaColonos, t: Tramo, alto: Float, pinta: (Color) -> Color, az: Azar, k: Float) {
        val cerca = k > 8f
        // Las que cerraron el hueco (de noviembre de 2027 al fuego): pino sin curar, claras, distintas de todo lo demás.
        val recien = t.enHueco && EscenaColonos.muro(v.m) == Muro.TABLAS
        val nuevas = when {
            t.enHueco && EscenaColonos.muro(v.m) == Muro.TABLAS -> 0.85f           // las que cerraron el hueco, aún claras
            Senal.TABLAS_NUEVAS in v.senales -> 0.25f
            else -> 0.08f
        }
        var a = t.s0
        while (a < t.s1 - 0.04f) {
            val b = (a + if (cerca) az.entre(0.13f, 0.34f) else az.entre(0.35f, 0.6f)).coerceAtMost(t.s1)
            val tono = when {
                recien -> lerp(Color(0xFFEABF6C), Color(0xFFF5DA98), az.entre(0f, 0.7f))   // pino crudo, amarillo pálido
                // Las nuevas, de pino recién cortado: amarillas, que se ven aun en la sombra.
                az.real() < nuevas -> lerp(lerp(C.PINO, C.ESPIGA, 0.4f), C.CAL, az.entre(0.05f, 0.25f))
                az.real() < 0.16f -> lerp(C.TABLA, C.LADRILLO, 0.38f)                // la que traía pintura roja
                az.real() < 0.12f -> lerp(C.TABLA, C.AZUL, 0.32f)                    // y la de azul
                az.real() < 0.28f -> C.TABLA_OSC
                else -> lerp(C.TABLA, C.PINO, az.entre(0f, 0.35f))
            }
            val tope = alto + az.entre(-0.15f, 0.1f); val sesgo = if (az.real() < 0.22f) az.entre(-0.12f, 0.12f) else 0f
            drawPath(poligono(q(a, tope + sesgo), q(b, tope - sesgo), q(b, 0f), q(a, 0f)), pinta(tono))
            if (cerca) {
                val oscuro = pinta(lerp(tono, C.NEGRA, 0.4f)).copy(alpha = 0.45f)
                val m = a + (b - a) * az.entre(0.3f, 0.7f)
                drawLine(oscuro, q(m, tope * az.entre(0.6f, 0.95f)), q(m + az.entre(-0.02f, 0.02f), tope * az.entre(0.05f, 0.4f)), g(k, 0.008f, 0.3f, 0.8f))
                drawLine(pinta(lerp(tono, C.CAL, 0.22f)).copy(alpha = 0.55f), q(a + 0.022f, tope - 0.04f), q(a + 0.022f, 0.04f), g(k, 0.012f, 0.3f, 1f))
                if (az.real() < 0.3f) { val n = q((a + b) / 2f, alto * az.entre(0.25f, 0.8f)); val r = 0.022f * k; drawOval(oscuro, Offset(n.x - r, n.y - r * 1.5f), Size(r * 2f, r * 3f)) }
            }
            drawLine(pinta(C.NEGRA).copy(alpha = if (recien) 0.35f else 0.6f), q(b, tope), q(b, 0f), g(k, 0.018f, 0.3f, 1.1f))
            a = b
        }
        // Los travesaños por dentro, con su canto de luz y sus clavos.
        for (h in listOf(0.35f, alto - 0.42f)) {
            drawPath(cuadro(t.s0, t.s1, h - 0.06f, h + 0.06f, 0.03f), pinta(if (recien) Color(0xFFD8B078) else lerp(C.TABLA, C.TABLA_OSC, 0.6f)))
            drawLine(pinta(lerp(C.TABLA, C.CAL, 0.2f)).copy(alpha = 0.6f), q(t.s0, h + 0.06f, 0.03f), q(t.s1, h + 0.06f, 0.03f), g(k, 0.01f, 0.3f, 0.8f))
            clavos(t.s0, t.s1, h, 0.24f, pinta, k)
        }
        if (cerca && !t.enHueco && t.s1 - t.s0 > 1.2f) parche(t.s0 + (t.s1 - t.s0) * az.entre(0.25f, 0.55f), alto * az.entre(0.42f, 0.55f), 0.55f, 0.38f, pinta, k, az)
        if (t.enHueco && EscenaColonos.tablaDeLaFlecha(v.m)) with(MuroCosasColonos) { tablaDeLaFlecha(v, t, pinta, k) }
        if (Senal.RENDIJAS_TAPADAS in v.senales) {
            val cuantas = ((t.s1 - t.s0) / 0.45f).toInt()
            for (i in 1 until cuantas step 2) { val b = t.s0 + (t.s1 - t.s0) * i / cuantas; drawLine(pinta(lerp(C.BARRO, C.ESPIGA, 0.3f)), q(b, 0.2f), q(b, alto - 0.2f), g(k, 0.06f, 0.5f, 1.5f)) }
        }
    }

    // ---------------------------------------------------------------- Lo grande clavado

    /** Un tramo hecho de una sola cosa grande. */
    fun DrawScope.panel(t: Tramo, alto: Float, pinta: (Color) -> Color, az: Azar, k: Float) {
        when (t.tipo) {
            Tipo.LAMINA -> lamina(t, alto, pinta, az, k)
            Tipo.PUERTA_COCHE -> puertasDeCoche(t, alto, pinta, az, k)
            Tipo.LETRERO -> letrero(t, alto, pinta, az, k)
            Tipo.CAJA_CAMION -> cajaDeCamion(t, alto, pinta, az, k)
            Tipo.PUERTA_AZUL -> puertaAzul(t, alto, pinta, az, k)
            Tipo.ARMARIO -> armario(t, alto, pinta, k)
            Tipo.SOMIER -> somier(t, alto, pinta, k)
            Tipo.TABLAS, Tipo.PORTON -> Unit
        }
        // Donde algo está flojo, el trapo rojo.
        if (t.semilla % 5 == 2) trapo(t.s0 + 0.12f, alto - 0.08f, pinta, k)
    }

    /** Lámina ondulada en dos paños, de un color por tramo (azul viejo, óxido naranja, verde lavado), con su óxido que chorrea. */
    private fun DrawScope.lamina(t: Tramo, alto: Float, pinta: (Color) -> Color, az: Azar, k: Float) {
        val base = when (t.semilla % 3) { 0 -> lerp(C.AZUL, C.LAMINA, 0.3f); 1 -> lerp(C.OXIDO, C.LAMINA, 0.18f); else -> lerp(VERDE, C.LAMINA, 0.2f) }
        val forma = cuadro(t.s0, t.s1, 0f, alto)
        drawPath(forma, pinta(base))
        val cerca = k > 8f
        clipPath(forma) {
            // Las ondas: una raya de sombra y otra de luz por cada onda (de lejos, una de cada dos).
            val paso = if (cerca) 0.13f else 0.26f; var s = t.s0 + paso * 0.5f
            while (s < t.s1) { drawLine(pinta(lerp(base, C.NEGRA, 0.32f)).copy(alpha = 0.55f), q(s, alto), q(s, 0f), g(k, 0.03f, 0.3f, 1.6f)); drawLine(pinta(lerp(base, C.CAL, 0.22f)).copy(alpha = 0.45f), q(s + paso * 0.4f, alto), q(s + paso * 0.4f, 0f), g(k, 0.018f, 0.3f, 1f)); s += paso }
            // La costura de los dos paños, con su sombra; el paño de abajo, más gastado.
            val costura = alto * az.entre(0.42f, 0.55f)
            drawPath(cuadro(t.s0, t.s1, 0f, costura), pinta(lerp(base, C.OXIDO, 0.35f)).copy(alpha = 0.55f))
            drawLine(pinta(C.NEGRA).copy(alpha = 0.5f), q(t.s0, costura - 0.02f), q(t.s1, costura - 0.02f), g(k, 0.025f, 0.4f, 1.4f))
            // El óxido que chorrea de los clavos de arriba y el que sube del suelo.
            if (cerca) repeat(4) { val x = az.entre(t.s0 + 0.1f, t.s1 - 0.1f); drawLine(pinta(C.OXIDO).copy(alpha = 0.4f), q(x, alto - 0.05f), q(x + 0.01f, alto - az.entre(0.3f, 0.8f)), g(k, 0.03f, 0.4f, 1.6f)) }
            drawPath(cuadro(t.s0, t.s1, 0f, 0.25f), pinta(lerp(C.OXIDO, C.NEGRA, 0.3f)).copy(alpha = 0.5f))
        }
        clavos(t.s0, t.s1, alto - 0.08f, 0.26f, pinta, k); clavos(t.s0, t.s1, 0.3f, 0.26f, pinta, k)
    }

    /**
     * Dos puertas de coche oxidadas, una sobre otra, sin forma de marca: la esquina de atrás redonda, el pliegue de la
     * chapa, el hueco de la ventanilla tapado con una tabla, la ranura de la manija y los restos de pintura.
     */
    private fun DrawScope.puertasDeCoche(t: Tramo, alto: Float, pinta: (Color) -> Color, az: Azar, k: Float) {
        drawPath(cuadro(t.s0, t.s1, 0f, alto), pinta(C.TABLA_OSC))
        for (j in 0..1) {
            val y0 = alto * (0.04f + 0.49f * j); val y1 = y0 + alto * 0.45f; val a = t.s0 + 0.05f; val b = t.s1 - 0.05f; val h = y1 - y0
            val chapa = if (j == 0) lerp(lerp(C.AZUL, C.CAL, 0.12f), C.OXIDO, 0.3f) else lerp(lerp(VERDE, C.CAL, 0.15f), C.OXIDO, 0.22f)
            val forma = poligono(listOf(q(a, y0), q(a, y1 - 0.14f), q(a + 0.05f, y1 - 0.04f), q(a + 0.16f, y1), q(b, y1), q(b, y0 + 0.05f), q(b - 0.05f, y0)))
            drawPath(forma, pinta(chapa))
            clipPath(forma) {
                repeat(4) { val c = q(az.entre(a, b), az.entre(y0, y1)); val r = az.entre(0.05f, 0.14f) * k; drawOval(pinta(lerp(C.OXIDO, C.NEGRA, 0.25f)).copy(alpha = 0.5f), Offset(c.x - r, c.y - r * 0.6f), Size(r * 2f, r * 1.2f)) }
            }
            drawLine(pinta(lerp(chapa, C.NEGRA, 0.4f)), q(a + 0.04f, y0 + h * 0.46f), q(b - 0.04f, y0 + h * 0.43f), g(k, 0.016f))
            drawLine(pinta(lerp(chapa, C.CAL, 0.3f)), q(a + 0.04f, y0 + h * 0.49f), q(b - 0.04f, y0 + h * 0.46f), g(k, 0.011f))
            drawPath(cuadro(a + 0.14f, b - 0.22f, y1 - 0.2f, y1 - 0.06f, 0.01f), pinta(lerp(C.TABLA, C.PINO, 0.2f)))
            drawPath(cuadro(b - 0.24f, b - 0.1f, y0 + h * 0.56f, y0 + h * 0.63f, 0.01f), pinta(C.NEGRA))
            drawPath(forma, pinta(lerp(chapa, C.NEGRA, 0.45f)), style = Stroke(g(k, 0.014f, 0.3f, 1f)))
        }
    }

    /** El letrero de una tienda de muebles: tablas largas pintadas con franjas de color gastadas (sin letras), con su marco. */
    private fun DrawScope.letrero(t: Tramo, alto: Float, pinta: (Color) -> Color, az: Azar, k: Float) {
        drawPath(cuadro(t.s0, t.s1, 0f, alto), pinta(lerp(C.CAL, C.TABLA, 0.4f)))
        for ((j, c) in listOf(C.LADRILLO, C.AZUL, C.ESPIGA).withIndex()) {
            val y = alto * (0.3f + 0.2f * j)
            drawPath(cuadro(t.s0 + 0.15f, t.s1 - 0.15f, y - 0.07f, y + 0.07f, 0.01f), pinta(lerp(c, C.CAL, 0.3f)))
            repeat(3) { val x = az.entre(t.s0 + 0.2f, t.s1 - 0.5f); drawPath(cuadro(x, x + az.entre(0.1f, 0.3f), y - 0.07f, y + 0.07f, 0.012f), pinta(lerp(C.CAL, C.TABLA, 0.4f))) }
        }
        for (h in listOf(0.18f, alto - 0.15f)) drawLine(pinta(lerp(C.TABLA, C.NEGRA, 0.3f)), q(t.s0, h), q(t.s1, h), g(k, 0.05f, 0.5f, 1.8f))
        for (i in 1 until 4) { val h = alto * i / 4f; drawLine(pinta(C.NEGRA).copy(alpha = 0.35f), q(t.s0, h), q(t.s1, h), g(k, 0.01f, 0.3f, 0.7f)) }
    }

    /** La caja de un camión: las costillas de chapa, el larguero de arriba, el de abajo oxidado, el pestillo y las abolladuras. */
    private fun DrawScope.cajaDeCamion(t: Tramo, alto: Float, pinta: (Color) -> Color, az: Azar, k: Float) {
        val chapa = lerp(VERDE, C.LAMINA, 0.35f)
        drawPath(cuadro(t.s0, t.s1, 0f, alto), pinta(chapa))
        val cuantas = ((t.s1 - t.s0) / 0.34f).toInt().coerceAtLeast(2)
        for (i in 1 until cuantas) {
            val s = t.s0 + (t.s1 - t.s0) * i / cuantas
            drawLine(pinta(lerp(chapa, C.NEGRA, 0.35f)), q(s, alto - 0.14f), q(s, 0.17f), g(k, 0.035f, 0.4f, 1.6f))
            drawLine(pinta(lerp(chapa, C.CAL, 0.25f)), q(s + 0.045f, alto - 0.14f), q(s + 0.045f, 0.17f), g(k, 0.014f, 0.3f, 0.9f))
        }
        drawPath(cuadro(t.s0, t.s1, alto - 0.14f, alto, 0.02f), pinta(lerp(chapa, C.NEGRA, 0.25f)))
        drawPath(cuadro(t.s0, t.s1, 0f, 0.17f, 0.02f), pinta(lerp(C.OXIDO, C.NEGRA, 0.2f)))
        drawPath(cuadro(t.s0, t.s1, 0.17f, alto * 0.32f), pinta(C.OXIDO).copy(alpha = 0.45f))
        val y = alto * 0.6f
        drawLine(pinta(C.LAMINA_OSC), q(t.s0 + 0.25f, y, 0.04f), q(t.s0 + 0.9f, y, 0.04f), g(k, 0.035f, 0.4f, 1.6f))
        drawLine(pinta(C.LAMINA_OSC), q(t.s0 + 0.9f, y, 0.04f), q(t.s0 + 0.9f, y - 0.2f, 0.04f), g(k, 0.03f, 0.4f, 1.4f))
        if (k > 8f) repeat(3) { val c = q(az.entre(t.s0 + 0.3f, t.s1 - 0.3f), az.entre(0.5f, alto - 0.4f)); val r = az.entre(0.1f, 0.2f) * k; drawOval(pinta(lerp(chapa, C.NEGRA, 0.3f)).copy(alpha = 0.35f), Offset(c.x - r, c.y - r * 0.5f), Size(r * 2f, r)) }
    }

    /** La puerta azul: sus dos cuarterones, la pintura levantada que enseña la madera, la perilla y las bisagras. */
    private fun DrawScope.puertaAzul(t: Tramo, alto: Float, pinta: (Color) -> Color, az: Azar, k: Float) {
        val forma = cuadro(t.s0, t.s1, 0f, alto)
        drawPath(forma, pinta(lerp(C.AZUL, C.CAL, 0.1f)))
        clipPath(forma) { repeat(6) { val c = q(az.entre(t.s0, t.s1), az.entre(0.1f, alto - 0.1f)); val r = az.entre(0.04f, 0.1f) * k; drawOval(pinta(lerp(C.TABLA, C.PINO, 0.3f)), Offset(c.x - r, c.y - r * 0.5f), Size(r * 2f, r)) } }
        for (j in 0..1) {
            val c = cuadro(t.s0 + 0.14f, t.s1 - 0.14f, alto * (0.1f + 0.47f * j), alto * (0.45f + 0.47f * j), 0.01f)
            drawPath(c, pinta(lerp(C.AZUL, C.NEGRA, 0.18f)))
            drawPath(c, pinta(lerp(C.AZUL, C.NEGRA, 0.4f)), style = Stroke(g(k, 0.02f, 0.4f, 1.2f)))
        }
        drawCircle(pinta(C.ESPIGA), g(k, 0.045f, 0.5f, 1.6f), q(t.s1 - 0.12f, alto * 0.5f, 0.03f))
        for (h in listOf(0.3f, alto - 0.3f)) drawLine(pinta(C.LAMINA_OSC), q(t.s0, h, 0.02f), q(t.s0 + 0.18f, h, 0.02f), g(k, 0.035f, 0.4f, 1.5f))
    }

    /** El costado de un armario: la chapa de madera barnizada que se pela, el cuarterón y la moldura de arriba. */
    private fun DrawScope.armario(t: Tramo, alto: Float, pinta: (Color) -> Color, k: Float) {
        drawPath(cuadro(t.s0, t.s1, 0f, alto), pinta(lerp(C.OXIDO, C.TABLA, 0.5f)))
        drawPath(cuadro(t.s0 + 0.12f, t.s1 - 0.12f, 0.2f, alto - 0.2f, 0.01f), pinta(lerp(C.OXIDO, C.NEGRA, 0.35f)), style = Stroke(g(k, 0.025f, 0.4f, 1.2f)))
        drawPath(cuadro(t.s0, t.s1, alto - 0.08f, alto + 0.04f, 0.04f), pinta(lerp(C.OXIDO, C.PINO, 0.4f)))
    }

    /** Un somier de cama clavado de canto sobre las tablas: el marco de hierro y su red en rombos, con los muelles del borde. */
    private fun DrawScope.somier(t: Tramo, alto: Float, pinta: (Color) -> Color, k: Float) {
        drawPath(cuadro(t.s0, t.s1, 0f, alto), pinta(C.TABLA_OSC))
        for (i in 1 until ((t.s1 - t.s0) / 0.25f).toInt()) { val s = t.s0 + i * 0.25f; drawLine(pinta(C.NEGRA).copy(alpha = 0.5f), q(s, alto), q(s, 0f), g(k, 0.015f, 0.3f, 0.9f)) }
        val s0 = t.s0 + 0.06f; val s1 = (s0 + 1.85f).coerceAtMost(t.s1 - 0.04f); val h0 = alto - 1.0f; val h1 = alto - 0.08f
        val hierro = pinta(lerp(C.LAMINA_OSC, C.OXIDO, 0.4f)); val alambre = pinta(lerp(C.LAMINA, C.OXIDO, 0.3f)).copy(alpha = 0.85f)
        val paso = if (k > 8f) 0.12f else 0.24f; val w = g(k, 0.008f, 0.3f, 0.7f)
        var u = -(h1 - h0)
        while (u < s1 - s0) {
            val a0 = (u).coerceAtLeast(0f); val a1 = (u + (h1 - h0)).coerceAtMost(s1 - s0)
            if (a1 > a0) {
                drawLine(alambre, q(s0 + a0, h0 + (a0 - u), 0.04f), q(s0 + a1, h0 + (a1 - u), 0.04f), w)
                drawLine(alambre, q(s0 + a0, h1 - (a0 - u), 0.04f), q(s0 + a1, h1 - (a1 - u), 0.04f), w)
            }
            u += paso
        }
        if (k > 8f) for (h in listOf(h0 + 0.06f, h1 - 0.06f)) { var s = s0 + 0.08f; while (s < s1 - 0.05f) { drawCircle(alambre, g(k, 0.03f, 0.4f, 1.4f), q(s, h, 0.045f), style = Stroke(w)); s += 0.16f } }
        drawPath(cuadro(s0, s1, h0, h1, 0.05f), hierro, style = Stroke(g(k, 0.035f, 0.5f, 1.8f)))
    }

    // ---------------------------------------------------------------- Lo quemado y la piedra

    /** Lo quemado: tablas negras, rotas a distintas alturas, láminas torcidas por el fuego; por los huecos se ve el llano. */
    fun DrawScope.quemado(v: VistaColonos, t: Tramo, alto: Float, pinta: (Color) -> Color, az: Azar, k: Float) {
        val huecos = EscenaColonos.huecosEnLoQuemado(v.m)
        val cuantas = ((t.s1 - t.s0) / 0.3f).toInt().coerceAtLeast(2)
        for (i in 0 until cuantas) {
            val a = t.s0 + (t.s1 - t.s0) * i / cuantas; val b = t.s0 + (t.s1 - t.s0) * (i + 1) / cuantas
            if (huecos && ((((a + b) / 2f) * 1.7f).toInt() % 3 == 0)) continue                    // el hueco, el mismo que deja pasar el sol
            val tope = alto * az.entre(0.45f, 1.15f)
            drawPath(poligono(q(a, tope * az.entre(0.85f, 1f)), q(b, tope), q(b, 0f), q(a, 0f)), pinta(lerp(CARBON, C.QUEMADO, az.entre(0f, 0.5f))))
            // La piel de lagarto del carbón: rayas cortas de través, gris de ceniza, y la punta comida por el fuego.
            if (k > 8f) for (j in 1..4) { val h = tope * j / 5f; drawLine(pinta(lerp(C.QUEMADO, C.CAL, 0.22f)).copy(alpha = 0.4f), q(a + 0.03f, h), q(b - 0.03f, h + 0.02f), g(k, 0.01f, 0.3f, 0.7f)) }
            drawLine(pinta(lerp(C.QUEMADO, C.CAL, 0.35f)).copy(alpha = 0.6f), q(a, tope * 0.97f), q(b, tope), g(k, 0.02f, 0.4f, 1.2f))
            drawLine(pinta(lerp(C.OXIDO, C.NEGRA, 0.5f)).copy(alpha = 0.5f), q(a, tope * 0.9f), q(a, tope * 0.4f), 0.5f)
        }
        // Una lámina torcida por el fuego, doblada hacia dentro.
        val s = t.s0 + (t.s1 - t.s0) * 0.3f
        drawPath(poligono(q(s, alto * 0.9f), q(s + 0.9f, alto * 1.1f, 0.4f), q(s + 1f, 0.2f, 0.1f), q(s, 0.1f)), pinta(lerp(C.OXIDO, C.QUEMADO, 0.5f)))
        // De noche, los huecos se tapan con carros y alambre.
        if (huecos && v.noche > 0.5f) for (j in 0..2) drawLine(pinta(C.LAMINA_OSC).copy(alpha = 0.8f), q(t.s0, 0.5f + 0.4f * j), q(t.s1, 0.55f + 0.4f * j), 0.4f)
    }

    /** Piedra del arroyo, redonda y gris, pegada con barro y cal; en cada tramo, una mazorca seca metida en la mezcla. */
    fun DrawScope.piedra(t: Tramo, alto: Float, pinta: (Color) -> Color, az: Azar, k: Float) {
        val forma = cuadro(t.s0, t.s1, 0f, alto)
        drawPath(forma, pinta(lerp(C.CAL, C.TIERRA, 0.45f)))                    // la mezcla
        clipPath(forma) {
            val filas = (alto / 0.3f).toInt().coerceAtLeast(3); val porFila = ((t.s1 - t.s0) / 0.34f).toInt().coerceAtLeast(2)
            for (f in 0 until filas) for (i in 0 until porFila) {
                val s = t.s0 + (t.s1 - t.s0) * (i + 0.5f + (if (f % 2 == 0) 0.25f else -0.25f)) / porFila
                val y = alto * (f + 0.5f) / filas
                val c = q(s, y); val r = (0.15f * k).coerceAtLeast(0.7f)
                val tono = lerp(C.PIEDRA, if (az.real() < 0.5f) C.CAL else C.TIERRA, az.entre(0f, 0.35f))
                drawOval(pinta(lerp(tono, C.NEGRA, 0.3f)), Offset(c.x - r * 1.15f, c.y - r * 0.7f), Size(r * 2.3f, r * 1.6f))
                drawOval(pinta(tono), Offset(c.x - r * az.entre(0.9f, 1.15f), c.y - r * 0.8f), Size(r * 2.1f, r * 1.4f))
            }
        }
        val mazorca = q(t.s0 + (t.s1 - t.s0) * 0.5f, alto * 0.62f)
        drawOval(pinta(C.ESPIGA), Offset(mazorca.x - 0.12f * k, mazorca.y - 0.05f * k), Size(0.24f * k, 0.1f * k))
    }
}
