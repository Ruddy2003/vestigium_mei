package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.a
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.bola
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.brillo
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.contacto
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.cruz
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.nieveEncima
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.norma
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.sombraDeTrazo
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.sombraPlana
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.tubo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.curva
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/**
 * Los objetos chicos de Segomaros, sobre la losa del manantial (en metros: x a la derecha, y arriba, z al fondo; el
 * origen, el centro de la cara de arriba de la losa). Van más grandes que los de verdad para que se lean a tamaño de
 * teléfono **[Diseño propio]**, y lo plano se ve algo más desde arriba de lo que daría la perspectiva, como en un cuadro.
 *
 * - **El torques** (×1,9): de oro, abierto por delante, el cuerpo torcido en soga y dos remates gruesos de bola.
 * - **La moneda** (×9): de oro, ladeada sobre otras dos, con el caballo esquemático en relieve y su gráfila de puntos;
 *   sin cabeza ni letras.
 * - **La hoz** (×1,5): pequeña, de media luna, dorada, sobre su paño blanco de lino, que cae por el canto de la losa.
 * - **La tablilla** (×1,8): un díptico de cera abierto y tumbado como un libro, con sus dos hojas de marco de madera; las
 *   cuentas son rayas en grupos, sin letras; el punzón de bronce, al lado.
 * - **La fíbula** (×6): de bronce, de pie, con su muelle, el arco, el pie vuelto y el botón de coral.
 * - **El cuerno** (×1,1): de buey, echado de lado sobre su curva, con la boca rematada en bronce y la punta con su botón.
 * - **El manto** (en la roca grande de la poza, ×1): de lana a cuadros rojos, verdes y amarillos, doblado, con una punta
 *   que cae por la roca con sus flecos y su fíbula prendida; nunca con forma de cuerpo.
 */
internal object ChicosGalia {
    private val C = ColorGalia
    private val K = ColorObjGalia
    private val PI_F = PI.toFloat()

    /** Unidades del lienzo por metro en la losa, y cuánto se ve de lo hondo. */
    const val U = 70f
    const val AP = 0.5f

    fun DrawScope.chico(id: String, L: LuzObjGalia, sobre: Offset) {
        val o = sobre + Offset(0f, 1.5f)                                         // el centro de la cara de la losa
        if (id == "torques") torques(L, MarcoObjGalia(o, U * 1.9f, AP))
        if (id == "moneda") moneda(L, MarcoObjGalia(o + Offset(1f, 0f), U, 0.62f))
        if (id == "hoz") hoz(L, MarcoObjGalia(o, U * 1.5f, 0.6f))
        if (id == "tablilla") tablilla(L, MarcoObjGalia(o + Offset(-1.5f, 0.5f), U * 1.8f, 0.68f))
        if (id == "fibula") fibula(L, MarcoObjGalia(o + Offset(1f, 0.5f), U * 6f, AP))
        if (id == "cuerno") cuerno(L, MarcoObjGalia(o + Offset(-1f, 0f), U * 1.1f, AP))
    }

    // ---------------------------------------------------------------- El torques

    /** El torques echado en la losa: el cuerpo en soga, abierto por delante a la derecha, con los dos remates de bola. */
    private fun DrawScope.torques(L: LuzObjGalia, m: MarcoObjGalia) {
        val r = 0.07f; val rt = 0.011f; val rb = 0.018f
        val centro = -PI_F / 2f + 0.5f; val hueco = 0.4f
        val n = 44
        val puntos = (0..n).map { i -> val ang = centro + hueco + (2f * PI_F - 2f * hueco) * i / n; V3(r * cos(ang), rt, r * sin(ang)) }
        val ini = puntos.first(); val fin = puntos.last()
        val bolaIni = V3(ini.x * 1.04f, rb, ini.z * 1.04f); val bolaFin = V3(fin.x * 1.04f, rb, fin.z * 1.04f)
        sombraDeTrazo(L, m, puntos, rt * 2.2f, 0.6f)
        sombraPlana(L, m, listOf(bolaIni, bolaIni.copy(y = 0f), bolaFin, bolaFin.copy(y = 0f), bolaIni + V3(rb, 0f, 0f), bolaFin + V3(rb, 0f, 0f)), 0.5f)
        // El contacto: el aro toca la losa.
        drawPath(curva(puntos.map { m.q(it.copy(y = 0f)) + Offset(0f, 0.4f) }), ColorObjGalia.NEGRO.a(0.35f), style = Stroke(rt * m.k * 1.2f, cap = StrokeCap.Round))
        // El cuerpo, por tramos, de atrás adelante.
        val tramos = (0 until n).sortedByDescending { puntos[it].z + puntos[it + 1].z }
        for (i in tramos) {
            val a = m.q(puntos[i]); val b = m.q(puntos[i + 1])
            tubo(L, listOf(a, b), listOf(rt * m.k, rt * m.k), metal = 1f, hondo = 0.7f) { K.ORO }
            // La soga: una raya oscura y una clara, sesgadas.
            if (i % 2 == 0) {
                val d = b - a; val l = d.getDistance().coerceAtLeast(0.01f); val u = d / l; val p = Offset(-u.y, u.x) * (rt * m.k)
                val c = (a + b) / 2f
                drawLine(K.ORO_HONDO.a(0.55f), c - p * 0.9f - u * 0.5f, c + p * 0.9f + u * 0.5f, 0.35f)
                drawLine(L.metal(K.ORO, L.principal).a(0.5f), c - p * 0.6f + u * 0.15f, c + p * 0.4f + u * 0.9f, 0.3f)
            }
        }
        // Los remates: un collarín y la bola.
        for ((p, q) in listOf(ini to bolaIni, fin to bolaFin)) {
            drawLine(L.c(K.ORO_HONDO, V3(0f, 0.6f, -0.8f)), m.q(p), m.q(q), rt * m.k * 2.6f, StrokeCap.Round)
            bola(L, m.q(q), rb * m.k, K.ORO, metal = 1f)
        }
        nieveEncima(L, m.q(0f, rt * 2f, r * 0.9f), r * m.k * 0.4f, 1.2f)
    }

    // ---------------------------------------------------------------- La moneda

    /**
     * La moneda: una estátera de oro arverna, agrandada, ladeada hacia quien mira sobre otras dos que asoman detrás: la
     * gráfila de puntos y el caballo esquemático al galope (cuerpo, cuello, cabeza, cuatro patas y la cola), con una
     * bolita debajo. Sin cabeza ni letras.
     */
    private fun DrawScope.moneda(L: LuzObjGalia, m: MarcoObjGalia) {
        val r = 0.09f; val grueso = 0.009f
        // Las dos de detrás, echadas una sobre otra.
        val pila = V3(-0.075f, 0f, 0.06f); val rp = 0.072f
        val arriba = V3(0f, 1f, 0f); val e1 = V3(1f, 0f, 0f); val e2 = V3(0f, 0f, 1f)
        sombraPlana(L, m, PiezasObjGalia.ovalo(pila + V3(0f, 2f * grueso, 0f), e1, e2, rp, rp, 12) + PiezasObjGalia.ovalo(V3(0.03f, 0.05f, -0.01f), e1, e2, r, r, 12), 0.55f)
        contacto(L, m.q(pila), rp * m.k * 1.05f, rp * m.k * m.ap, 0.45f)
        for (k in 0 until 2) {
            val c = pila + V3(0.012f * k, grueso * k, -0.006f * k)
            val canto = PiezasObjGalia.ovalo(c, e1, e2, rp, rp, 24)
            val abajo = canto.map { m.q(it) }; val encima = canto.map { m.q(it + V3(0f, grueso, 0f)) }
            drawPath(poligono(abajo.subList(0, 13) + encima.subList(0, 13).reversed()), L.metal(K.ORO_HONDO, V3(0f, 0.1f, -1f), 0.6f))
            drawPath(poligono(encima), L.metal(K.ORO, arriba, 0.7f))
            drawPath(poligono(PiezasObjGalia.ovalo(c + V3(0f, grueso, 0f), e1, e2, rp * 0.82f, rp * 0.82f, 20).map { m.q(it) }), L.c(K.ORO_HONDO, arriba).a(0.35f), style = Stroke(0.4f))
        }
        // La de delante, ladeada hacia quien mira: apoyada en la losa por delante y en la pila por detrás.
        val n = norma(V3(0.12f, 0.78f, -0.62f))
        val u1 = norma(cruz(n, V3(0f, 1f, 0f))).let { if (it.x < 0f) it * -1f else it }
        val u2 = norma(cruz(u1, n)).let { if (it.y < 0f) it * -1f else it }
        val c = V3(0.03f, r * 0.62f, -0.01f)
        fun p(a: Float, b: Float): Offset = m.q(c + u1 * (a * r) + u2 * (b * r))
        val borde = (0 until 30).map { i -> val ang = 2f * PI_F * i / 30; p(cos(ang), sin(ang)) }
        // El canto, por debajo, y la cara.
        drawPath(poligono(borde.map { it + Offset(0f, grueso * m.k * 0.8f) }), L.metal(K.ORO_HONDO, V3(0f, -0.2f, -1f), 0.5f))
        val luz = L.metal(K.ORO, n, 0.8f); val honda = L.c(lerp(K.ORO, K.ORO_HONDO, 0.4f), V3(n.x - 0.4f, n.y, n.z))
        drawPath(poligono(borde), Brush.linearGradient(listOf(luz, lerp(luz, honda, 0.5f), honda), p(-0.8f, 0.8f), p(0.9f, -0.9f)))
        // La gráfila: un anillo de puntos.
        val punto = L.metal(lerp(K.ORO, Color.White, 0.25f), n, 1f)
        for (i in 0 until 22) { val ang = 2f * PI_F * i / 22; drawCircle(punto, 0.03f * r * m.k + 0.18f, p(0.86f * cos(ang), 0.86f * sin(ang))) }
        // El caballo en relieve: primero su sombra, corrida al otro lado de la luz; luego el relieve, claro.
        val corre = Offset(-L.principal.x, L.principal.y).let { val l = it.getDistance().coerceAtLeast(0.1f); it / l * 0.35f }
        for ((col, d) in listOf(L.c(K.ORO_HONDO, V3(-n.x, n.y, n.z)).a(0.85f) to corre, L.metal(lerp(K.ORO, Color.White, 0.2f), n, 1.2f) to Offset.Zero)) caballo(r * m.k, d, col) { a, b -> p(a, b) }
        brillo(L, p(-0.35f, 0.5f), 0.9f, 0.4f, 0.6f)
        nieveEncima(L, p(0f, 0.75f), 2f, 0.8f)
    }

    /** El caballo de la moneda, en las coordenadas de su cara ([p]: de −1 a 1), del color [col], corrido [d]. */
    private fun DrawScope.caballo(radio: Float, d: Offset, col: Color, p: (Float, Float) -> Offset) {
        fun raya(w: Float, vararg q: Float) {
            val pts = (q.indices step 2).map { p(q[it], q[it + 1]) + d }
            drawPath(curva(pts), col, style = Stroke(w * radio, cap = StrokeCap.Round))
        }
        val cuerpo = (0 until 16).map { i -> val ang = 2f * PI_F * i / 16; p(0.05f + 0.36f * cos(ang), 0.08f + 0.17f * sin(ang)) + d }
        drawPath(poligono(cuerpo), col)
        raya(0.16f, -0.22f, 0.12f, -0.34f, 0.27f, -0.42f, 0.38f)                       // el cuello
        raya(0.12f, -0.42f, 0.4f, -0.52f, 0.33f, -0.6f, 0.26f)                          // la cabeza
        raya(0.05f, -0.43f, 0.42f, -0.41f, 0.5f)                                        // la oreja
        raya(0.06f, -0.2f, -0.02f, -0.28f, -0.22f, -0.36f, -0.42f)                      // las patas de delante
        raya(0.06f, -0.1f, -0.05f, -0.07f, -0.25f, -0.12f, -0.44f)
        raya(0.06f, 0.24f, -0.02f, 0.31f, -0.22f, 0.23f, -0.42f)                        // las de atrás
        raya(0.06f, 0.35f, 0f, 0.47f, -0.18f, 0.51f, -0.38f)
        raya(0.05f, 0.4f, 0.14f, 0.57f, 0.12f, 0.63f, -0.06f)                           // la cola
        for (q in listOf(-0.36f to -0.44f, -0.12f to -0.46f, 0.23f to -0.44f, 0.51f to -0.4f)) drawCircle(col, 0.05f * radio, p(q.first, q.second) + d)
        drawCircle(col, 0.07f * radio, p(0.06f, -0.62f) + d)                            // la bolita de debajo
    }

    // ---------------------------------------------------------------- La hoz

    /** La hoz pequeña de media luna, dorada, sobre su paño blanco: el paño extendido, con una punta doblada, cae por el canto. */
    private fun DrawScope.hoz(L: LuzObjGalia, m: MarcoObjGalia) {
        val alto = 0.003f
        // El paño: un cuadro de lino algo torcido, con la punta de atrás doblada; cae un poco por el canto de delante.
        val borde = listOf(V3(-0.13f, alto, -0.074f), V3(-0.04f, alto, -0.079f), V3(0.05f, alto, -0.076f), V3(0.126f, alto, -0.071f),
            V3(0.132f, alto, 0.0f), V3(0.112f, alto, 0.062f), V3(0.02f, alto, 0.068f), V3(-0.08f, alto, 0.07f), V3(-0.136f, alto, 0.02f))
        val cara = borde.map { m.q(it) }
        sombraPlana(L, m, borde.map { it.copy(y = 0.006f) }, 0.3f)
        val cae = borde.subList(0, 4)
        val abajo = cae.mapIndexed { i, q -> m.q(q) + Offset(0f, 1.6f + 0.6f * sin(i * 2.1f)) }
        drawPath(poligono(cae.map { m.q(it) } + abajo.reversed()), Brush.verticalGradient(listOf(L.c(K.LINO, V3(0f, 0.1f, -1f)), L.c(K.LINO, V3(0f, -0.5f, -0.85f))), m.q(cae[0]).y, abajo[0].y + 1f))
        drawPath(curva(cara + cara.first()), L.c(K.LINO, V3(0f, 1f, -0.1f)))
        clipPath(curva(cara + cara.first())) {
            // Un doblez largo, de luz y de sombra, y la punta de atrás doblada sobre el paño.
            drawLine(L.c(K.LINO, V3(-0.3f, 0.6f, 0.7f)), m.q(-0.11f, alto, -0.06f), m.q(0.07f, alto, 0.07f), 0.7f)
            drawLine(L.c(lerp(K.LINO, Color.White, 0.3f), V3(0.3f, 0.9f, -0.4f)).a(0.8f), m.q(-0.11f, alto, -0.06f) + Offset(-0.5f, -0.2f), m.q(0.07f, alto, 0.07f) + Offset(-0.5f, -0.2f), 0.5f)
            drawPath(poligono(m.q(0.02f, alto, 0.068f), m.q(0.112f, alto, 0.062f), m.q(0.07f, alto, 0.015f)), L.c(lerp(K.LINO, C.PIEDRA, 0.3f), V3(-0.2f, 0.8f, -0.5f)))
        }
        // La hoz: el mango y la hoja en media luna, que se adelgaza hasta la punta.
        val h = 0.008f; val centro = V3(-0.012f, h, 0.004f); val rad = 0.064f
        val a0 = -0.42f; val a1 = 3.3f; val n = 22
        fun media(i: Int): Float { val f = i / n.toFloat(); return 0.016f * (1f - f * f) + 0.0015f }
        val fuera = (0..n).map { i -> val ang = a0 + (a1 - a0) * i / n; centro + V3(cos(ang) * (rad + media(i)), 0f, sin(ang) * (rad + media(i))) }
        val dentro = (0..n).map { i -> val ang = a0 + (a1 - a0) * i / n; centro + V3(cos(ang) * (rad - media(i)), 0f, sin(ang) * (rad - media(i))) }
        val eje = (0..n).map { i -> val ang = a0 + (a1 - a0) * i / n; centro + V3(cos(ang) * rad, 0f, sin(ang) * rad) }
        sombraDeTrazo(L, m, eje, 0.02f, 0.45f)
        val talon = eje.first(); val mango = listOf(talon + V3(0.01f, 0f, -0.005f), talon + V3(0.075f, 0f, -0.032f))
        sombraDeTrazo(L, m, mango.map { it + V3(0f, 0.008f, 0f) }, 0.018f, 0.45f)
        drawLine(L.c(K.CUERO, V3(0.2f, 1f, -0.3f)), m.q(mango[0]), m.q(mango[1]), 0.019f * m.k, StrokeCap.Round)
        drawLine(L.c(lerp(K.CUERO, Color.White, 0.2f), V3(0.6f, 0.8f, -0.4f)), m.q(mango[0]) + Offset(0f, -0.45f), m.q(mango[1]) + Offset(0f, -0.45f), 0.5f, StrokeCap.Round)
        drawLine(L.metal(K.ORO_HONDO, V3(0.2f, 0.9f, -0.4f)), m.q(mango[0]), m.q(mango[0] + V3(0.014f, 0f, -0.007f)), 0.023f * m.k)  // la virola
        // La hoja: el contorno oscuro, para que se lea sobre el lino; luego cada tramo, del lomo con luz al filo hondo.
        val hoja = fuera.map { m.q(it) } + dentro.reversed().map { m.q(it) }
        drawPath(poligono(hoja), L.c(K.ORO_HONDO, V3(0f, 0.6f, -0.8f)), style = Stroke(0.9f))
        for (i in 0 until n) {
            val forma = poligono(m.q(fuera[i]), m.q(fuera[i + 1]), m.q(dentro[i + 1]), m.q(dentro[i]))
            val ang = a0 + (a1 - a0) * (i + 0.5f) / n
            drawPath(forma, Brush.linearGradient(listOf(L.metal(K.ORO, V3(cos(ang) * 0.5f, 0.85f, sin(ang) * 0.5f), 1f), L.c(lerp(K.ORO, K.ORO_HONDO, 0.55f), V3(-cos(ang) * 0.4f, 0.8f, -sin(ang) * 0.4f))),
                m.q(fuera[i]), m.q(dentro[i])))
        }
        drawPath(curva(fuera.map { m.q(it) }.subList(0, n - 4)), L.metal(lerp(K.ORO, Color.White, 0.35f), V3(0f, 1f, -0.3f), 1.2f), style = Stroke(0.45f, cap = StrokeCap.Round))
        nieveEncima(L, m.q(-0.09f, alto, 0.04f), 2.4f, 0.8f)
    }

    // ---------------------------------------------------------------- La tablilla

    /**
     * La tablilla de cuentas: un díptico de madera con la cera negra, **abierto y tumbado en la losa como un libro**, con
     * las dos hojas una al lado de la otra (nada levantado). Cada hoja, con su marco de madera, su canto y la cera hundida;
     * las cuentas son filas de rayas cortas en grupos de cinco (cuatro y la que las cruza), la madera clara donde se rayó la
     * cera, sin letras. En el lomo, las dos ataduras de cuero; al lado, en la losa, el punzón de bronce con su paleta.
     */
    private fun DrawScope.tablilla(L: LuzObjGalia, m: MarcoObjGalia) {
        val giro = -0.1f; val cg = cos(giro); val sg = sin(giro)
        fun w(x: Float, y: Float, z: Float) = V3(x * cg - z * sg, y, x * sg + z * cg)
        val ancho = 0.1f; val fondo = 0.076f; val grueso = 0.007f; val lomo = 0.0025f
        val f2 = fondo / 2f
        // Las dos hojas: la de la izquierda y la de la derecha del lomo (x de su canto de dentro al de fuera).
        val hojas = listOf(-lomo to -lomo - ancho, lomo to lomo + ancho)
        val esquinas = hojas.flatMap { (x0, x1) -> listOf(w(x0, grueso, -f2), w(x1, grueso, -f2), w(x1, grueso, f2), w(x0, grueso, f2)) }
        sombraPlana(L, m, esquinas + esquinas.map { it.copy(y = 0f) }, 0.55f)
        contacto(L, m.q(w(0f, 0f, -0.006f)), (ancho + lomo) * m.k * 1.08f, f2 * m.k * m.ap * 1.5f, 0.55f)
        val madera = lerp(K.FRESNO, C.MADERA, 0.3f)
        for ((x0, x1) in hojas) {
            val izq = minOf(x0, x1); val der = maxOf(x0, x1); val fuera = if (x1 < 0f) izq else der
            // El canto de delante y el de fuera: el grueso de la madera, un tono más hondo.
            drawPath(poligono(m.q(w(izq, grueso, -f2)), m.q(w(der, grueso, -f2)), m.q(w(der, 0f, -f2)), m.q(w(izq, 0f, -f2))), L.c(lerp(madera, K.NEGRO, 0.25f), V3(0f, -0.1f, -1f)))
            val ladoFuera = V3(if (x1 < 0f) -1f else 1f, 0f, -0.2f)
            drawPath(poligono(m.q(w(fuera, grueso, -f2)), m.q(w(fuera, grueso, f2)), m.q(w(fuera, 0f, f2)), m.q(w(fuera, 0f, -f2))), L.c(lerp(madera, K.NEGRO, 0.2f), ladoFuera))
            hoja(L, m) { x, z -> w(izq + (der - izq) * x, grueso, -f2 + fondo * z) }
        }
        // El lomo: una raya honda entre las dos hojas y las dos ataduras de cuero que las cosen.
        drawLine(K.NEGRO.a(0.55f), m.q(w(0f, grueso, -f2)), m.q(w(0f, grueso, f2)), 0.0035f * m.k)
        for (z in listOf(-0.022f, 0.022f)) {
            drawLine(L.c(K.CUERO, V3(0f, 1f, -0.2f)), m.q(w(-0.009f, grueso + 0.001f, z)), m.q(w(0.009f, grueso + 0.001f, z)), 0.006f * m.k, StrokeCap.Round)
            drawLine(L.c(lerp(K.CUERO, Color.White, 0.25f), V3(0.2f, 1f, -0.3f)).a(0.7f), m.q(w(-0.007f, grueso + 0.002f, z + 0.002f)), m.q(w(0.007f, grueso + 0.002f, z + 0.002f)), 0.3f, StrokeCap.Round)
        }
        // El punzón de bronce, tumbado en la losa a la derecha, con su paleta de borrar arriba.
        val p0 = w(lomo + ancho + 0.008f, 0.004f, -0.032f); val p1 = w(lomo + ancho + 0.05f, 0.004f, 0.014f)
        sombraDeTrazo(L, m, listOf(p0, p1), 0.006f, 0.55f)
        drawLine(L.metal(K.BRONCE, V3(0f, 1f, -0.3f)), m.q(p0), m.q(p1), maxOf(0.006f * m.k, 0.8f), StrokeCap.Round)
        drawLine(L.metal(lerp(K.BRONCE, Color.White, 0.3f), V3(0.3f, 1f, -0.2f), 1.5f), m.q(p0) + Offset(-0.25f, -0.2f), m.q(p1) + Offset(-0.25f, -0.2f), 0.3f, StrokeCap.Round)
        val d = (m.q(p1) - m.q(p0)).let { it / it.getDistance().coerceAtLeast(0.01f) }; val nn = Offset(-d.y, d.x)
        drawPath(poligono(m.q(p1), m.q(p1) + d * 1.4f + nn * 1f, m.q(p1) + d * 2f, m.q(p1) + d * 1.4f - nn * 1f), L.metal(K.BRONCE, V3(0f, 1f, -0.3f)))
        nieveEncima(L, m.q(w(0f, grueso, 0f)), ancho * m.k * 0.9f, 1.4f)
    }

    /**
     * Una hoja de la tablilla, tumbada: el marco de madera con su luz, la cera negra hundida (su canto de arriba y de la
     * izquierda en sombra) y tres filas de cuentas: grupos de cuatro rayas cortas y la que los cruza, y alguna fila sin
     * acabar. [p] da sus puntos: (0, 0) la esquina de delante a la izquierda; (1, 1), la de atrás a la derecha.
     */
    private fun DrawScope.hoja(L: LuzObjGalia, m: MarcoObjGalia, p: (Float, Float) -> V3) {
        val arriba = V3(0f, 1f, -0.15f)
        drawPath(poligono(m.q(p(0f, 0f)), m.q(p(1f, 0f)), m.q(p(1f, 1f)), m.q(p(0f, 1f))), L.c(K.FRESNO, arriba))
        val mx = 0.12f; val mz = 0.16f
        val cera = poligono(m.q(p(mx, mz)), m.q(p(1f - mx, mz)), m.q(p(1f - mx, 1f - mz)), m.q(p(mx, 1f - mz)))
        drawPath(cera, L.c(K.CERA, arriba))
        drawLine(L.c(lerp(K.FRESNO, K.NEGRO, 0.5f), arriba), m.q(p(mx, 1f - mz)), m.q(p(1f - mx, 1f - mz)), 0.6f)
        drawLine(L.c(lerp(K.FRESNO, K.NEGRO, 0.4f), arriba), m.q(p(mx, mz)), m.q(p(mx, 1f - mz)), 0.45f)
        drawLine(L.c(lerp(K.FRESNO, Color.White, 0.35f), V3(0f, 1f, -0.6f)).a(0.8f), m.q(p(0.02f, 0.02f)), m.q(p(0.98f, 0.02f)), 0.4f)
        clipPath(cera) {
            val raya = L.c(lerp(K.FRESNO, K.CERA, 0.15f), arriba)
            val paso = (1f - 2f * mx) / 22f
            listOf(4, 3, 2).forEachIndexed { f, grupos ->
                val z1 = 1f - mz - 0.1f - f * 0.22f; val z0 = z1 - 0.12f
                var x = mx + 0.035f
                for (g in 0 until grupos) {
                    val cuantas = if (g == grupos - 1 && f == 1) 2 else 4
                    val x0 = x
                    for (k in 0 until cuantas) { drawLine(raya, m.q(p(x, z0)), m.q(p(x + 0.004f, z1)), 0.4f); x += paso }
                    if (cuantas == 4) drawLine(raya, m.q(p(x0 - paso * 0.4f, z0 + 0.01f)), m.q(p(x - paso * 0.5f, z1 - 0.01f)), 0.35f)
                    x += paso * 1.4f
                }
            }
        }
    }

    // ---------------------------------------------------------------- La fíbula

    /**
     * La fíbula de bronce, de pie sobre su muelle y su pie, vista de tres cuartos: el muelle de vueltas a los dos lados, el
     * arco, el pie vuelto hacia el arco con el botón de coral, la placa que recoge la aguja y la aguja.
     */
    private fun DrawScope.fibula(L: LuzObjGalia, m: MarcoObjGalia) {
        val es = norma(V3(0.9f, 0f, 0.36f)); val ep = norma(V3(-0.36f, 0f, 0.9f))
        fun w(s: Float, h: Float, e: Float = 0f): V3 = V3(es.x * (s - 0.028f) + ep.x * e, h, es.z * (s - 0.028f) + ep.z * e)
        val arco = listOf(0.001f to 0.0092f, 0.008f to 0.016f, 0.016f to 0.0215f, 0.026f to 0.0238f, 0.036f to 0.0215f, 0.045f to 0.015f, 0.052f to 0.008f, 0.056f to 0.0035f)
        val pie = listOf(0.056f to 0.0035f, 0.0605f to 0.0075f, 0.0592f to 0.0128f, 0.0535f to 0.016f)
        val boton = w(0.0485f, 0.0172f)
        val sombraEje = arco.map { (s, h) -> w(s, h) } + pie.map { (s, h) -> w(s, h) }
        sombraDeTrazo(L, m, sombraEje, 0.006f, 0.55f)
        sombraDeTrazo(L, m, listOf(w(0f, 0.002f), w(0.05f, 0.002f)), 0.002f, 0.4f)
        sombraPlana(L, m, listOf(w(0f, 0f, -0.01f), w(0f, 0.01f, -0.01f), w(0f, 0f, 0.01f), w(0f, 0.01f, 0.01f)), 0.45f)
        contacto(L, m.q(w(0.028f, 0f)), 0.035f * m.k, 0.011f * m.k, 0.65f)
        // La aguja y la placa que la recoge.
        drawLine(L.metal(K.BRONCE, V3(0f, 0.4f, -1f)), m.q(w(0f, 0.0025f)), m.q(w(0.051f, 0.0022f)), 0.0016f * m.k, StrokeCap.Round)
        drawPath(poligono(m.q(w(0.043f, 0.0005f)), m.q(w(0.057f, 0.0005f)), m.q(w(0.056f, 0.0045f)), m.q(w(0.047f, 0.0042f))), L.metal(K.BRONCE, V3(es.z * -1f, 0.2f, -0.9f)))
        // El muelle: las vueltas de los dos lados, de atrás adelante.
        val vueltas = (-4..4).filter { it != 0 }.sortedByDescending { it }
        val rm = 0.0045f
        for (k in vueltas) {
            val e = k * 0.0022f
            val anillo = (0..12).map { i -> val ang = 2f * PI_F * i / 12; m.q(w(rm * cos(ang), 0.0055f + rm * sin(ang), e)) }
            drawPath(curva(anillo), L.metal(K.BRONCE, V3(ep.x * k, 0.4f, -0.8f)), style = Stroke(0.0018f * m.k))
        }
        drawLine(L.metal(K.BRONCE, V3(0f, 0.8f, -0.6f)), m.q(w(0f, 0.01f, -0.009f)), m.q(w(0f, 0.01f, 0.009f)), 0.0013f * m.k, StrokeCap.Round)   // la cuerda del muelle
        // El arco y el pie, gruesos, con su luz de lado a lado y un borde oscuro que los despega de la piedra.
        val borde = lerp(L.c(K.BRONCE, V3(0f, -0.3f, -0.8f)), K.NEGRO, 0.55f)
        drawPath(curva(arco.map { (s, h) -> m.q(w(s, h)) }), borde, style = Stroke(0.0088f * m.k + 0.9f, cap = StrokeCap.Round))
        drawPath(curva(pie.map { (s, h) -> m.q(w(s, h)) }), borde, style = Stroke(0.0044f * m.k + 0.9f, cap = StrokeCap.Round))
        tubo(L, arco.map { (s, h) -> m.q(w(s, h)) }, arco.mapIndexed { i, _ -> m.k * (0.003f + 0.0014f * sin(PI_F * i / (arco.size - 1))) }, metal = 1f) { K.BRONCE }
        tubo(L, pie.map { (s, h) -> m.q(w(s, h)) }, pie.map { 0.0022f * m.k }, metal = 1f) { K.BRONCE }
        // El botón de coral, en su copita.
        drawCircle(L.metal(K.ORO_HONDO, V3(0f, 0.5f, -0.8f)), 0.0034f * m.k, m.q(boton) + Offset(0f, 0.6f))
        bola(L, m.q(boton), 0.0042f * m.k, K.CORAL, metal = 0.5f)
        brillo(L, m.q(w(0.022f, 0.0262f)), 1.7f, 0.55f, 1f)
        nieveEncima(L, m.q(w(0.026f, 0.025f)), 2f, 0.7f)
    }

    // ---------------------------------------------------------------- El cuerno

    /**
     * El cuerno de beber, de buey, echado de lado sobre su curva: la punta oscura con su botón de bronce, el cuerpo claro con
     * sus anillos de crecer y la boca rematada con una banda de bronce, vuelta hacia quien mira, con lo oscuro de dentro.
     */
    private fun DrawScope.cuerno(L: LuzObjGalia, m: MarcoObjGalia) {
        val es = norma(V3(0.95f, 0f, -0.3f))
        fun w(s: Float, h: Float) = V3(es.x * s, h, es.z * s)
        val perfil = listOf(-0.2f to 0.118f, -0.18f to 0.097f, -0.14f to 0.073f, -0.08f to 0.049f, 0.0f to 0.033f, 0.075f to 0.04f, 0.135f to 0.06f, 0.175f to 0.08f)
        val radios = listOf(0.0065f, 0.009f, 0.013f, 0.019f, 0.026f, 0.033f, 0.038f, 0.042f)
        val eje = perfil.map { (s, h) -> w(s, h) }
        sombraDeTrazo(L, m, eje, 0.05f, 0.5f)
        contacto(L, m.q(w(0.0f, 0f)), 0.1f * m.k, 0.026f * m.k, 0.65f)
        // Más puntos a lo largo, para que la curva sea suave.
        val fino = (0 until eje.size - 1).flatMap { i -> (0 until 3).map { j -> val f = j / 3f; eje[i] * (1f - f) + eje[i + 1] * f } } + eje.last()
        val rf = (0 until radios.size - 1).flatMap { i -> (0 until 3).map { j -> val f = j / 3f; radios[i] * (1f - f) + radios[i + 1] * f } } + radios.last()
        val pts = fino.map { m.q(it) }
        val bronce = 0.87f
        // Un borde oscuro, que lo despega de la piedra clara.
        val borde = lerp(L.c(K.CUERNO_OSCURO, V3(0f, -0.3f, -0.8f)), K.NEGRO, 0.45f)
        for (i in 0 until pts.size - 1) drawLine(borde, pts[i], pts[i + 1], (rf[i] + rf[i + 1]) * m.k + 0.9f, StrokeCap.Round)
        tubo(L, pts, rf.map { it * m.k }, metal = 0.5f, hondo = 0.25f) { f -> if (f > bronce) K.BRONCE else lerp(K.CUERNO_OSCURO, K.CUERNO_CLARO, ((f - 0.05f) / 0.7f).coerceIn(0f, 1f) * 0.88f) }
        // Los anillos de crecer, de lado a lado.
        for (f in listOf(0.38f, 0.5f, 0.6f, 0.69f, 0.77f)) {
            val i = (f * (pts.size - 1)).toInt().coerceIn(0, pts.size - 2)
            val d = pts[i + 1] - pts[i]; val l = d.getDistance().coerceAtLeast(0.01f); val p = Offset(-d.y / l, d.x / l) * (rf[i] * m.k * 0.92f)
            drawLine(L.c(lerp(K.CUERNO_CLARO, K.CUERO, 0.6f), V3(0f, 0.3f, -1f)).a(0.55f), pts[i] - p, pts[i] + p, 0.4f)
        }
        // El borde de bronce de la banda.
        val ib = (bronce * (pts.size - 1)).toInt().coerceIn(0, pts.size - 2)
        run { val d = pts[ib + 1] - pts[ib]; val l = d.getDistance().coerceAtLeast(0.01f); val p = Offset(-d.y / l, d.x / l) * (rf[ib] * m.k); drawLine(L.metal(lerp(K.BRONCE, Color.White, 0.2f), V3(0f, 0.6f, -0.8f)), pts[ib] - p, pts[ib] + p, 0.6f) }
        // La boca: una elipse vuelta hacia quien mira, con el labio de bronce y lo oscuro de dentro.
        val t0 = norma(eje.last() - eje[eje.size - 2])
        val e1 = norma(cruz(t0, V3(0f, 1f, 0f))); val e2 = norma(cruz(e1, t0))
        val rb = radios.last()
        val labio = (0 until 20).map { i -> val ang = 2f * PI_F * i / 20; m.q(eje.last() + e1 * (rb * cos(ang)) + e2 * (rb * sin(ang))) }
        val hueco = (0 until 20).map { i -> val ang = 2f * PI_F * i / 20; m.q(eje.last() + e1 * (rb * 0.8f * cos(ang)) + e2 * (rb * 0.8f * sin(ang))) }
        drawPath(poligono(labio), L.metal(K.BRONCE, t0))
        drawPath(poligono(hueco), lerp(L.c(K.CUERNO_OSCURO, V3(0f, 0f, -1f)), K.NEGRO, 0.5f))
        // El botón de la punta.
        bola(L, m.q(eje.first() + V3(-0.004f, 0.006f, 0f)), 0.009f * m.k, K.BRONCE, metal = 1f)
        brillo(L, m.q(w(0.02f, 0.05f)), 2.4f, 0.55f, 0.9f)
        brillo(L, m.q(w(0.12f, 0.078f)), 1.6f, 0.45f, 0.7f)
        nieveEncima(L, m.q(w(-0.02f, 0.06f)), 4f, 1f)
    }

    // ---------------------------------------------------------------- El manto

    /** Unidades por metro en la roca de la poza. */
    private const val U_ROCA = 54f

    /**
     * El manto doblado sobre la roca ancha de detrás de la poza: un bulto blando de lana, combado sobre la roca, con los
     * dobleces en el canto de delante y los cuadros (bandas verdes anchas y amarillas finas sobre el rojo de rubia, en las
     * dos direcciones, como sale del telar) encima y en el canto; una punta cae por el lado izquierdo de la roca, con sus
     * flecos; la fíbula, prendida encima. [sobre] es el lomo de la roca. Nunca con forma de cuerpo.
     */
    fun DrawScope.manto(L: LuzObjGalia, sobre: Offset) {
        val m = MarcoObjGalia(sobre, U_ROCA, 0.45f)
        val hx = 0.23f; val hz = 0.12f; val alto = 0.1f
        fun cae(x: Float) = -0.042f * (x / hx) * (x / hx)                       // la lana se vence a los lados de la roca
        val n = 32
        val tapa = (0 until n).map { i ->
            val ang = 2f * PI_F * i / n; val cs = cos(ang); val sn = sin(ang)
            val x = hx * sign(cs) * abs(cs).pow(0.45f); val z = hz * sign(sn) * abs(sn).pow(0.45f)
            V3(x, alto + cae(x), z)
        }
        val frente = (n / 2..n).map { tapa[it % n] }                              // el canto de delante, de izquierda a derecha
        val pie = frente.map { V3(it.x * 1.02f, cae(it.x) * 1.35f - 0.004f, it.z - 0.012f) }
        sombraPlana(L, m, tapa + pie, 0.4f)
        contacto(L, m.q(0f, 0f, -0.06f), hx * m.k * 1.05f, 0.035f * m.k, 0.5f)
        val arriba = V3(0f, 1f, -0.15f); val delante = V3(0f, 0.2f, -1f); val izquierda = V3(-0.85f, 0.15f, -0.5f)
        // La punta que cae por el lado izquierdo de la roca, con sus flecos.
        val punta = listOf(V3(-hx + 0.02f, alto + cae(-hx), 0.07f), V3(-hx + 0.02f, alto + cae(-hx), -0.08f), V3(-hx - 0.035f, -0.065f, -0.07f), V3(-hx - 0.045f, -0.05f, 0.03f))
        val puntaL = punta.map { m.q(it) }
        drawPath(poligono(puntaL), Brush.verticalGradient(listOf(L.c(K.RUBIA, izquierda), L.c(lerp(K.RUBIA, K.NEGRO, 0.25f), izquierda)), puntaL[0].y, puntaL[2].y))
        clipPath(poligono(puntaL)) {
            for (k in 0 until 3) drawLine(L.c(K.VERDE, izquierda).a(0.6f), m.q(-hx - 0.05f, -0.07f, -0.07f + 0.05f * k), m.q(-hx + 0.02f, alto, -0.07f + 0.05f * k), 0.025f * m.k)
        }
        for (k in 0..5) { val q = puntaL[2] + (puntaL[3] - puntaL[2]) * (k / 5f); drawLine(L.c(lerp(K.RUBIA, K.GUALDA, 0.4f), delante), q, q + Offset(-0.3f, 1.3f), 0.45f, StrokeCap.Round) }
        // El canto de delante: las capas dobladas, del rojo con luz arriba a la sombra de abajo, con sus bandas.
        val canto = poligono(frente.map { m.q(it) } + pie.reversed().map { m.q(it) })
        val yArriba = m.q(0f, alto, -hz).y; val yAbajo = m.q(0f, -0.004f, -hz - 0.012f).y
        drawPath(canto, Brush.verticalGradient(listOf(L.c(K.RUBIA, V3(0f, 0.6f, -0.8f)), L.c(K.RUBIA, delante), L.c(lerp(K.RUBIA, K.NEGRO, 0.3f), V3(0f, -0.4f, -0.9f))), yArriba, yAbajo))
        clipPath(canto) {
            var x = -hx - 0.02f
            while (x < hx + 0.02f) {
                drawLine(L.c(K.VERDE, delante).a(0.6f), m.q(x, alto, -hz - 0.01f), m.q(x, -0.06f, -hz - 0.01f), 0.028f * m.k)
                drawLine(L.c(K.GUALDA, delante).a(0.7f), m.q(x + 0.045f, alto, -hz - 0.01f), m.q(x + 0.045f, -0.06f, -hz - 0.01f), 0.45f)
                x += 0.09f
            }
            // Los dobleces: cada capa abomba un poco por abajo, con su sombra y su filo de luz.
            for (f in listOf(0.36f, 0.7f)) {
                val linea = frente.mapIndexed { i, p -> m.q(p.x, p.y * (1f - f) + pie[i].y * f, p.z - 0.012f * f) + Offset(0f, 0.35f * sin(i * 0.9f + f * 5f)) }
                drawPath(curva(linea), L.c(lerp(K.RUBIA, K.NEGRO, 0.5f), V3(0f, -0.6f, -0.8f)).a(0.55f), style = Stroke(0.8f))
                drawPath(curva(linea.map { it + Offset(0f, -0.7f) }), L.c(lerp(K.RUBIA, Color.White, 0.2f), V3(0f, 0.8f, -0.6f)).a(0.4f), style = Stroke(0.45f))
            }
        }
        // La cara de arriba, con sus cuadros.
        val cara = poligono(tapa.map { m.q(it) })
        drawPath(cara, Brush.verticalGradient(listOf(L.c(lerp(K.RUBIA, K.NEGRO, 0.12f), V3(0f, 0.9f, 0.4f)), L.c(K.RUBIA, arriba)), m.q(0f, alto, hz).y, m.q(0f, alto, -hz).y))
        clipPath(cara) {
            var x = -hx - 0.02f
            while (x < hx + 0.02f) {
                drawLine(L.c(K.VERDE, arriba).a(0.6f), m.q(x, alto + cae(x), -hz), m.q(x, alto + cae(x), hz), 0.028f * m.k)
                drawLine(L.c(K.GUALDA, arriba).a(0.7f), m.q(x + 0.045f, alto + cae(x + 0.045f), -hz), m.q(x + 0.045f, alto + cae(x + 0.045f), hz), 0.45f)
                x += 0.09f
            }
            var z = -hz + 0.02f
            val xs = (0..12).map { -hx + 2f * hx * it / 12f }
            while (z < hz) {
                drawPath(curva(xs.map { m.q(it, alto + cae(it), z) }), L.c(K.VERDE, arriba).a(0.55f), style = Stroke(0.028f * m.ap * m.k + 0.2f))
                drawPath(curva(xs.map { m.q(it, alto + cae(it), z + 0.045f) }), L.c(K.GUALDA, arriba).a(0.65f), style = Stroke(0.35f))
                z += 0.09f
            }
        }
        // El filo redondo de delante, con luz.
        drawPath(curva(frente.map { m.q(it) + Offset(0f, 0.3f) }), L.c(lerp(K.RUBIA, Color.White, 0.25f), V3(0f, 0.7f, -0.7f)).a(0.7f), style = Stroke(0.55f))
        // La fíbula prendida encima, a la derecha, con su botón de coral.
        val f0 = m.q(0.06f, alto + cae(0.06f) + 0.006f, -0.03f); val f1 = m.q(0.14f, alto + cae(0.14f) + 0.006f, 0f)
        drawLine(L.metal(K.BRONCE, V3(0f, 1f, -0.2f)), f0, f1, 0.6f, StrokeCap.Round)
        drawPath(curva(listOf(f0, (f0 + f1) / 2f + Offset(0f, -1.8f), f1)), L.metal(K.BRONCE, V3(0.2f, 0.8f, -0.5f)), style = Stroke(1f, cap = StrokeCap.Round))
        bola(L, f1 + Offset(-0.7f, -0.9f), 0.85f, K.CORAL, metal = 0.5f)
        nieveEncima(L, m.q(0f, alto, 0.02f), 0.17f * m.k, 2.2f)
    }
}
