package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CajonNouveau.sombraEnElPliego
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.Hoja
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.aro
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.brillo
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.caja
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.cilindro
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.contacto
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.nieveEncima
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjNouveau.a
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjNouveau.cruz
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjNouveau.norma
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjNouveau.punto
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Los chicos que no son de papel, encima del cajón ([CajonNouveau]): las herramientas del taller (el rodillo con su rastro
 * de tinta, la moleta en su losa, el lápiz con su navaja) y las cosas suyas (el peine de su madre y el lazo de los domingos
 * en su papel de seda). Cada uno en su marco ([ObjetosNouveau.marcoDe]): en tres cuartos, con su lado de luz y de sombra,
 * su sombra de contacto y, con sol, su sombra tendida en el pliego.
 */
internal object ChicosNouveau {
    private val K = ColorObjNouveau
    private val C = ColorNouveau

    /** La tinta de color del rodillo: violeta, la de los iris de los carteles. */
    private val TINTA_VIOLETA = lerp(C.IRIS, K.TINTA, 0.3f)

    fun DrawScope.chico(id: String, L: LuzObjNouveau) {
        val e = ObjetosNouveau.ENCIMA_DE[id] ?: return
        val m = CajonNouveau.marco(e)
        when (id) {
            "rodillo" -> rodillo(L, m)
            "moleta" -> moleta(L, m, e)
            "lapiz" -> lapiz(L, m)
            "peine" -> peine(L, m)
            "lazo" -> lazo(L, m)
        }
    }

    /** La sombra en el pliego de lo que va de [x0] a [x1] (del marco) y sube [alto], con el sol. */
    private fun DrawScope.sombra(L: LuzObjNouveau, m: MarcoObjNouveau, x0: Float, x1: Float, alto: Float, z: Float = 0f) {
        val pts = listOf(V3(x0, 0f, z), V3(x1, 0f, z), V3(x1, alto, z), V3(x0, alto, z), V3((x0 + x1) / 2f, alto, z)).map { m.en(it) }
        sombraEnElPliego(L, pts)
    }

    // ---------------------------------------------------------------- El rodillo

    /**
     * El rodillo de entintar, «un cilindro forrado de cuero, con dos mangos», tendido en el pliego: 24 cm de cuero de 9 de
     * grueso, con su costura a lo largo y las puntas del forro recogidas; media vuelta de **tinta violeta** (la de los iris
     * de los carteles) con su brillo, y los dos mangos cortos y torneados (la virola, el cuello y la bola). Detrás, el
     * rastro de tinta que dejó al rodar por el pliego. Agrandado 1,35 veces.
     */
    private fun DrawScope.rodillo(L: LuzObjNouveau, m: MarcoObjNouveau) {
        val r = 0.045f; val z = 0f
        fun pt(x: Float) = V3(x, r, z)
        // El rastro: una banda de tinta en el pliego, delante, de lo ancho del cuero (rodó hacia atrás), que se aclara
        // hacia donde empezó, con las vueltas.
        val rastro = listOf(V3(-0.115f, 0.0005f, -0.01f), V3(0.115f, 0.0005f, -0.01f), V3(0.135f, 0.0005f, -0.125f), V3(-0.095f, 0.0005f, -0.125f))
        val tinta = L.liso(TINTA_VIOLETA, m.n(0f, 1f, 0f), 0.8f, 10f)
        drawPath(poligono(rastro.map { m.q(it) }), Brush.linearGradient(listOf(tinta.a(0.95f), tinta.a(0.7f), tinta.a(0.2f)), m.q(0f, 0f, -0.01f), m.q(0.02f, 0f, -0.125f)))
        for (t in listOf(-0.05f, -0.095f)) drawLine(lerp(tinta, K.TINTA, 0.4f).a(0.5f), m.q(-0.115f - 0.17f * t, 0.0006f, t), m.q(0.115f - 0.17f * t, 0.0006f, t), (0.006f * m.k).coerceAtLeast(0.5f))
        contacto(L, m.q(0f, 0f, z), 0.24f * m.k, 0.03f * m.k, 0.6f)
        sombra(L, m, -0.2f, 0.2f, 2f * r, z)
        val derLejos = m.en(pt(0.2f)).z > m.en(pt(-0.2f)).z
        val lejos = if (derLejos) 1f else -1f
        // Los mangos torneados: la virola, el cuello, la bola y el botón.
        fun mango(sg: Float) {
            cilindro(L, m, pt(sg * 0.128f), pt(sg * 0.137f), 0.021f, K.MADERA_OSC)
            cilindro(L, m, pt(sg * 0.137f), pt(sg * 0.153f), 0.011f, K.MADERA)
            cilindro(L, m, pt(sg * 0.153f), pt(sg * 0.174f), 0.013f, K.MADERA, rb = 0.019f, raya = 0.5f)
            cilindro(L, m, pt(sg * 0.174f), pt(sg * 0.195f), 0.019f, K.MADERA, rb = 0.012f, raya = 0.5f)
            cilindro(L, m, pt(sg * 0.195f), pt(sg * 0.203f), 0.009f, K.MADERA_OSC)
        }
        mango(lejos)
        // El cuero: las puntas recogidas, el cuerpo y, encima, la media vuelta de tinta.
        cilindro(L, m, pt(lejos * 0.128f), pt(lejos * 0.118f), 0.036f, lerp(K.CUERO, C.INTERIOR, 0.3f), rb = r, conTapa = false)
        cilindro(L, m, pt(lejos * 0.118f), pt(-lejos * 0.118f), r, K.CUERO, conTapa = false)
        // La media vuelta de tinta: la mitad de arriba del cuero, hasta un poco más acá de lo más alto.
        val eje = m.n(1f, 0f, 0f); val centro = m.en(pt(0f))
        val alOjo = norma(V3(-centro.x, CamaraNouveau.OJO - centro.y, -centro.z))
        val s1 = norma(cruz(eje, alOjo)); var s2 = norma(cruz(s1, eje)); if (punto(s2, alOjo) < 0f) s2 = s2 * -1f
        val sube = if (s1.y >= 0f) 1f else -1f
        val angulos = List(8) { i -> sube * (-0.45f + (1.5708f + 0.45f) * i / 7f) }
        val radio = r * m.tam
        fun borde(x: Float, f: Float) = CamaraNouveau.p(m.en(pt(x)) + (s1 * sin(f) + s2 * cos(f)) * (radio * 1.012f))
        val mancha = angulos.map { borde(-0.112f, it) } + angulos.reversed().map { borde(0.112f, it) }
        val c0 = L.liso(TINTA_VIOLETA, s1 * sin(angulos.first()) + s2 * cos(angulos.first()), 1.3f, 12f)
        val c1 = L.liso(TINTA_VIOLETA, s1 * sin(angulos[3]) + s2 * cos(angulos[3]), 1.3f, 12f)
        val c2 = L.c(TINTA_VIOLETA, s1 * sin(angulos.last()) + s2 * cos(angulos.last()))
        drawPath(poligono(mancha), Brush.linearGradient(listOf(c0, c1, c2), borde(0f, angulos.first()), borde(0f, angulos.last())))
        // El brillo de la tinta a lo largo y la costura del cuero, de pespunte, en la mitad sin tinta.
        drawLine(L.colorBrillo.a((0.35f + 2f * L.brilla(s1 * (0.5f * sube) + s2, 10f)).coerceAtMost(0.85f)), borde(-0.1f, sube * 0.35f), borde(0.1f, sube * 0.35f), (0.006f * m.k).coerceAtLeast(0.5f), StrokeCap.Round)
        val costura = lerp(L.c(K.CUERO, s2), Color.White, 0.3f).a(0.75f)
        for (i in 0 until 7) { val x0 = -0.105f + i * 0.031f; drawLine(costura, borde(x0, -sube * 0.8f), borde(x0 + 0.017f, -sube * 0.8f), (0.004f * m.k).coerceAtLeast(0.45f)) }
        cilindro(L, m, pt(-lejos * 0.118f), pt(-lejos * 0.128f), r, lerp(K.CUERO, C.INTERIOR, 0.3f), rb = 0.036f, tapa = lerp(K.CUERO, C.INTERIOR, 0.4f))
        mango(-lejos)
        nieveEncima(L, m.q(-0.1f, 2f * r + 0.004f, z), m.q(0.1f, 2f * r + 0.004f, z), 0.012f * m.k)
    }

    // ---------------------------------------------------------------- La moleta

    /**
     * La moleta, «una piedra de mano, lisa por abajo», junto a la losita de mármol en que muele la tinta: una campana baja y
     * ancha de piedra gris, recostada en el rollo, que **enseña la cara de abajo, plana y negra de tinta, con su brillo**; en
     * la losa, el charco de tinta molida, negro y brillante, con su borde corrido. Agrandada 2,6 veces.
     */
    private fun DrawScope.moleta(L: LuzObjNouveau, m: MarcoObjNouveau, e: CajonNouveau.Encima) {
        // La losa, con sus vetas y el charco de tinta.
        val lx = 0.078f; val lz = 0.056f; val lh = 0.012f; val lc = -0.035f
        contacto(L, m.q(0f, 0f, lc), 0.09f * m.k, 0.02f * m.k, 0.55f)
        sombra(L, m, -lx, lx, 0.06f, 0.01f)
        val marmol = lerp(K.MARMOL, Color.White, 0.15f)
        caja(L, m, -lx, lx, 0f, lh, lc - lz, lc + lz, marmol)
        val arriba = L.c(marmol, m.n(0f, 1f, 0f))
        drawLine(lerp(arriba, C.PIZARRA, 0.3f).a(0.5f), m.q(-lx, lh + 0.0005f, lc - 0.02f), m.q(lx * 0.4f, lh + 0.0005f, lc + lz), 0.5f)
        drawLine(lerp(arriba, C.PIZARRA, 0.3f).a(0.35f), m.q(-lx * 0.2f, lh + 0.0005f, lc - lz), m.q(lx, lh + 0.0005f, lc + 0.01f), 0.45f)
        val tinta = L.liso(K.TINTA, m.n(0f, 1f, 0f), 1.4f - 0.6f * L.noche, 8f)
        val charco = List(20) { i ->
            val t = i / 20f * 6.2832f; val f = 1f + 0.17f * sin(3f * t + 0.7f) + 0.1f * sin(5f * t + 2.1f)
            m.q(-0.012f + 0.05f * f * cos(t), lh + 0.0006f, lc - 0.006f + 0.036f * f * sin(t))
        }
        drawPath(poligono(charco), tinta)
        drawCircle(tinta, 0.006f * m.k, m.q(0.05f, lh + 0.0006f, lc - 0.04f))
        brillo(L, m.q(-0.02f, lh + 0.001f, lc - 0.025f), 0.022f * m.k, 0.004f * m.k, 0.8f - 0.3f * L.noche)
        // La piedra de mano: su marco, recostado hacia atrás contra el rollo (enseña la cara de abajo).
        val mm = MarcoObjNouveau(m.en(0.035f, 0.03f, 0.035f), CajonNouveau.RUMBO - e.giro - 0.2f, e.tam, -0.45f)
        // Una campana baja con su pomo para la mano (no un cono: así no se lee como un sombrero).
        val perfil = listOf(0f to 0.062f, 0.005f to 0.063f, 0.011f to 0.061f, 0.019f to 0.055f, 0.027f to 0.046f, 0.035f to 0.036f,
            0.042f to 0.027f, 0.048f to 0.022f, 0.053f to 0.023f, 0.059f to 0.026f, 0.065f to 0.024f, 0.07f to 0.017f,
            0.073f to 0.009f, 0.074f to 0f)
        val piedra = lerp(lerp(K.MARMOL, C.PIZARRA, 0.25f), C.PIEDRA_CALIDA, 0.1f)
        contacto(L, m.q(0.035f, 0f, 0.06f), 0.06f * m.k, 0.014f * m.k, 0.55f)
        // De la cabeza (atrás) al canto de abajo (delante), y al final la cara.
        for (i in perfil.size - 2 downTo 0) {
            val (y0, r0) = perfil[i]; val (y1, r1) = perfil[i + 1]
            val col = when (i) { 0 -> lerp(K.TINTA, piedra, 0.2f); 1 -> lerp(K.TINTA, piedra, 0.6f); else -> piedra }
            cilindro(L, mm, V3(0f, y0, 0f), V3(0f, y1, 0f), r0.coerceAtLeast(1e-4f), col, rb = r1.coerceAtLeast(1e-4f), liso = 0.35f, dureza = 10f, conTapa = false)
        }
        for ((y, f) in listOf(0.02f to -0.5f, 0.035f to 0.3f, 0.05f to -0.1f, 0.062f to 0.45f, 0.028f to 0.75f)) {
            val rr = perfil.firstOrNull { it.first >= y }?.second ?: 0.03f
            drawCircle(lerp(L.c(piedra, mm.n(sin(f), 0f, -cos(f))), C.NOCHE, 0.35f).a(0.6f), 0.0035f * mm.k, mm.q(rr * sin(f), y, -rr * cos(f)))
        }
        val cara = aro(V3(0f, 0f, 0f), V3(0f, 1f, 0f), 0.061f, 20)
        if (mm.seVe(V3(0f, 0f, 0f), V3(0f, -1f, 0f))) {
            val nCara = mm.n(0f, -1f, 0f)
            drawPath(poligono(cara.map { mm.q(it) }), L.liso(K.TINTA, nCara, 1.5f - 0.5f * L.noche, 7f))
            val luz = L.colorBrillo.a((0.25f + 1.5f * L.brilla(nCara, 6f)).coerceAtMost(0.7f) * (1f - 0.4f * L.noche) + 0.4f * L.gas)
            drawLine(luz, mm.q(-0.035f, 0f, -0.02f), mm.q(0.02f, 0f, -0.04f), (0.008f * mm.k).coerceAtLeast(0.6f), StrokeCap.Round)
            drawPath(poligono(cara.map { mm.q(it) }), lerp(piedra, K.TINTA, 0.5f).a(0.7f), style = Stroke((0.003f * mm.k).coerceAtLeast(0.5f)))
        }
        nieveEncima(L, mm.q(-0.02f, 0.07f, 0f), mm.q(0.02f, 0.07f, 0f), 0.01f * mm.k)
    }

    // ---------------------------------------------------------------- El lápiz y la navaja

    /**
     * El lápiz litográfico, «negro y graso», en su portalápiz de latón con su anillo, tendido con la punta recién afilada
     * apoyada en el rollo; delante, la navaja abierta (el mango de asta, la virola de latón y la hoja con su brillo) y las
     * dos virutas negras del afilado, rizadas, con el polvo. Agrandados 3,2 veces. De noche se perdía contra el pliego (S22,
     * cierre): lleva su sombra a todo lo largo, un brillo en el latón y un filo de luz en la mina.
     */
    private fun DrawScope.lapiz(L: LuzObjNouveau, m: MarcoObjNouveau) {
        val dir = norma(V3(0.86f, 0.13f, 0.5f))
        val pie = V3(-0.075f, 0.0085f, -0.02f)
        fun a(t: Float) = pie + dir * t
        contacto(L, m.q(a(0.06f)), 0.07f * m.k, 0.008f * m.k, 0.55f)
        val pts = listOf(a(0f), a(0.162f), a(0.162f) - V3(0f, a(0.162f).y, 0f), a(0f) - V3(0f, a(0f).y, 0f)).map { m.en(it) }
        sombraEnElPliego(L, pts)
        // Su sombra en el pliego, a todo lo largo y del lado de quien mira: sin sol, la que lo despega del papel.
        val hondo = lerp(L.c(C.INTERIOR, m.n(0f, 1f, 0f)), C.NOCHE, 0.35f).a(0.25f + 0.35f * L.noche)
        drawLine(hondo, m.q(a(0.004f).x, 0.001f, a(0.004f).z - 0.012f), m.q(a(0.155f).x, 0.001f, a(0.155f).z - 0.012f), (0.014f * m.k).coerceAtLeast(1f), StrokeCap.Round, blendMode = BlendMode.Multiply)
        // Las dos virutas negras, rizadas, y el polvo del afilado, delante de la punta.
        val viruta = L.c(K.GRASO, m.n(0f, 1f, -0.3f))
        for ((x, z) in listOf(0.05f to -0.045f, 0.085f to -0.03f)) {
            val q = m.q(x, 0.004f, z); val rx = 0.014f * m.k; val ry = 0.009f * m.k
            drawArc(viruta, 20f, 300f, false, Offset(q.x - rx, q.y - ry), androidx.compose.ui.geometry.Size(2f * rx, 2f * ry), style = Stroke((0.004f * m.k).coerceAtLeast(0.8f), cap = StrokeCap.Round))
            drawArc(viruta, 60f, 240f, false, Offset(q.x - 0.5f * rx, q.y - 0.5f * ry), androidx.compose.ui.geometry.Size(rx, ry), style = Stroke((0.003f * m.k).coerceAtLeast(0.6f), cap = StrokeCap.Round))
        }
        drawCircle(viruta.a(0.45f), 0.009f * m.k, m.q(0.07f, 0.001f, -0.04f))
        // El portalápiz, el anillo y el lápiz con su punta.
        cilindro(L, m, a(0f), a(0.006f), 0.0072f, K.LATON, rb = 0.0085f, liso = 0.8f)
        cilindro(L, m, a(0.006f), a(0.104f), 0.0085f, K.LATON, liso = 1f, raya = 0.9f)
        cilindro(L, m, a(0.072f), a(0.082f), 0.0105f, lerp(K.LATON, C.TRONCO, 0.2f), liso = 1f)
        cilindro(L, m, a(0.104f), a(0.138f), 0.0068f, K.GRASO, liso = 0.7f, dureza = 10f)
        cilindro(L, m, a(0.138f), a(0.162f), 0.0068f, lerp(K.GRASO, C.PIZARRA, 0.3f), rb = 0.0014f, liso = 0.5f, dureza = 10f)
        if (L.noche > 0.05f) {
            // De noche: el brillo del latón a lo largo, del lado de arriba, y el filo de la mina, con la luz que llega.
            val luz = L.colorBrillo
            val arriba = V3(0f, 0.0072f, -0.003f)
            drawLine(luz.a(0.62f * L.noche), m.q(a(0.012f) + arriba), m.q(a(0.098f) + arriba), (0.003f * m.k).coerceAtLeast(0.7f), StrokeCap.Round)
            drawCircle(luz.a(0.75f * L.noche), (0.004f * m.k).coerceAtLeast(0.6f), m.q(a(0.077f) + V3(0f, 0.0095f, -0.003f)))
            drawLine(lerp(luz, C.PIZARRA, 0.35f).a(0.5f * L.noche), m.q(a(0.106f) + V3(0f, 0.0058f, -0.002f)), m.q(a(0.15f) + V3(0f, 0.004f, -0.002f)), (0.002f * m.k).coerceAtLeast(0.5f), StrokeCap.Round)
        }
        // La navaja: el mango de asta con su virola, y la hoja de acero, de canto hacia quien mira.
        caja(L, m, -0.06f, 0.012f, 0f, 0.014f, -0.07f, -0.06f, K.MADERA_OSC, lerp(K.MADERA_OSC, C.INTERIOR, 0.2f))
        caja(L, m, 0.012f, 0.021f, 0f, 0.014f, -0.07f, -0.06f, K.LATON)
        val h = Hoja(m, -0.0655f, 0f)
        val hoja = h.forma(listOf(Offset(0.021f, 0.002f), Offset(0.08f, 0.003f), Offset(0.092f, 0.01f), Offset(0.072f, 0.013f), Offset(0.021f, 0.013f)), -0.005f)
        drawPath(hoja, L.liso(K.ACERO, m.n(0f, 0.2f, -1f), 1.4f, 16f))
        drawLine(lerp(L.c(K.ACERO, m.n(0f, -0.5f, -1f)), C.NOCHE, 0.2f), h.q(0.023f, 0.0025f, -0.005f), h.q(0.078f, 0.0035f, -0.005f), 0.5f)
        brillo(L, h.q(0.055f, 0.01f, -0.006f), 0.012f * m.k, 0.002f * m.k, 0.9f)
        nieveEncima(L, m.q(a(0.02f) + V3(0f, 0.009f, 0f)), m.q(a(0.1f) + V3(0f, 0.009f, 0f)), 0.004f * m.k)
    }

    // ---------------------------------------------------------------- El peine

    /**
     * El peine de carey de su madre, «de color de miel con manchas oscuras»: una peineta de lomo en arco con tres ondas y
     * nueve púas, de pie contra el rollo; las manchas, nubes pardas de través que se funden; el lomo con su brillo y la luz
     * que lo atraviesa. Agrandado 4,4 veces.
     */
    private fun DrawScope.peine(L: LuzObjNouveau, m: MarcoObjNouveau) {
        val h = Hoja(m, -0.006f, 0.17f)
        val nf = m.n(h.n)
        contacto(L, m.q(0f, 0f, -0.006f), 0.055f * m.k, 0.006f * m.k, 0.55f)
        sombra(L, m, -0.05f, 0.05f, 0.07f, -0.006f)
        // La silueta: el lomo, en arco con tres ondas (la del medio, más alta), y nueve púas.
        fun borde(u: Float): Float { val e = u / 0.05f; return 0.06f + 0.008f * (1f - e * e) + 0.0032f * cos(3f * PI.toFloat() * e) }
        val lomo = ArrayList<Offset>()
        for (i in 0..24) { val u = -0.05f + 0.1f * i / 24f; lomo += Offset(u, borde(u)) }
        lomo += Offset(0.05f, 0.043f); lomo += Offset(-0.05f, 0.043f)
        val formaLomo = h.forma(lomo)
        val puas = Path()
        for (i in 0 until 9) {
            val u0 = -0.0465f + i * 0.0104f; val u1 = u0 + 0.0062f
            puas.addPath(h.forma(listOf(Offset(u0, 0.045f), Offset(u1, 0.045f), Offset(u1 - 0.001f, 0.004f), Offset((u0 + u1) / 2f, 0f), Offset(u0 + 0.001f, 0.004f))))
        }
        val miel = L.liso(K.CAREY, nf, 0.6f, 14f)
        val oscuro = L.c(K.CAREY_OSC, nf)
        val claro = lerp(miel, lerp(K.CAREY, Color.White, 0.3f), 0.35f)
        val yArriba = h.q(0f, 0.07f).y; val yAbajo = h.q(0f, 0f).y
        val degradado = Brush.verticalGradient(0f to claro, 0.4f to miel, 1f to lerp(miel, oscuro, 0.3f), startY = yArriba, endY = yAbajo)
        // El canto (el grueso), un poco a la derecha y más oscuro.
        drawPath(h.forma(lomo, 0.005f), lerp(oscuro, C.NOCHE, 0.15f))
        drawPath(puas, degradado)
        drawPath(formaLomo, degradado)
        // Las manchas del carey: nubes pardas de borde blando, alargadas y todas de través (como corre la veta), que se
        // tocan y se funden; entre ellas, la miel clara. Siguen por las púas.
        fun veta(u: Float, w: Float, ru: Float, rw: Float, giro: Float, alfa: Float) {
            val pts = List(14) { i ->
                val t = i / 14f * 6.2832f; val e = 1f + 0.22f * sin(3f * t + 40f * u) + 0.1f * sin(5f * t + 90f * w)
                val x = ru * e * cos(t); val y = rw * e * sin(t)
                Offset(u + x * cos(giro) - y * sin(giro), w + x * sin(giro) + y * cos(giro))
            }
            drawPath(h.forma(pts, -0.0004f), Brush.radialGradient(listOf(oscuro.a(alfa), oscuro.a(0.7f * alfa), oscuro.a(0.15f * alfa)), h.q(u, w), ru * m.k * 1.15f))
        }
        val nubes = listOf(Triple(-0.04f, 0.054f, 0.013f), Triple(-0.021f, 0.064f, 0.011f), Triple(-0.006f, 0.05f, 0.014f), Triple(0.014f, 0.062f, 0.012f),
            Triple(0.031f, 0.051f, 0.013f), Triple(0.043f, 0.06f, 0.008f), Triple(0.002f, 0.07f, 0.006f))
        clipPath(formaLomo) { for ((i, n) in nubes.withIndex()) veta(n.first, n.second, n.third, 0.45f * n.third, 0.55f + 0.08f * (i % 3), 0.62f) }
        clipPath(puas) {
            for ((u, w) in listOf(-0.038f to 0.03f, -0.017f to 0.022f, 0.006f to 0.034f, 0.026f to 0.026f, 0.042f to 0.016f)) veta(u, w, 0.012f, 0.005f, 0.55f, 0.5f)
        }
        // La luz que lo atraviesa (el sol de lado o la lámpara) y el brillo del lomo.
        val trasluz = (1.2f * L.lampara + 0.5f * L.sol * (1f - L.noche)).coerceAtMost(0.6f)
        if (trasluz > 0.02f) drawPath(formaLomo, Brush.radialGradient(listOf(lerp(K.CAREY, C.LAMPARA, 0.5f).a(trasluz), Color.Transparent), h.q(0f, 0.058f), 0.05f * m.k))
        val arco = Path().apply { for (i in 0..14) { val u = -0.03f + 0.06f * i / 14f; val q = h.q(u, borde(u) - 0.003f, -0.001f); if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y) } }
        drawPath(arco, L.colorBrillo.a((0.15f + 2f * L.brilla(nf, 8f)).coerceAtMost(0.5f) * (0.4f + 0.6f * (1f - L.noche) + L.gas + L.azul)), style = Stroke((0.0014f * m.k).coerceAtLeast(0.4f), cap = StrokeCap.Round))
        nieveEncima(L, h.q(-0.035f, borde(-0.035f)), h.q(0.035f, borde(0.035f)), 0.004f * m.k)
    }

    // ---------------------------------------------------------------- El lazo

    /**
     * El lazo de seda de los domingos, «violeta, como un iris», recostado en el rollo sobre el papel de seda en que lo
     * guarda (apenas asoma por detrás): dos lazadas con su hueco, el nudo y las dos caídas cortadas en uve, tendidas en el
     * pliego. La seda con su brillo en el lomo de las lazadas. Agrandado 3,3 veces.
     */
    private fun DrawScope.lazo(L: LuzObjNouveau, m: MarcoObjNouveau) {
        // El papel de seda: arrugado, en dos facetas, apenas más grande que el lazo.
        val p = Hoja(m, 0.012f, 0.3f)
        contacto(L, m.q(0f, 0f, 0f), 0.07f * m.k, 0.008f * m.k, 0.45f)
        sombra(L, m, -0.075f, 0.075f, 0.09f)
        val facetas = listOf(
            listOf(Offset(-0.05f, 0.004f), Offset(-0.008f, 0.004f), Offset(0.0f, 0.078f), Offset(-0.04f, 0.074f), Offset(-0.056f, 0.04f)) to V3(-0.25f, 0.3f, -1f),
            listOf(Offset(-0.008f, 0.004f), Offset(0.05f, 0.004f), Offset(0.058f, 0.056f), Offset(0.036f, 0.076f), Offset(0.0f, 0.078f)) to V3(0.2f, 0.28f, -1f),
        )
        for ((pts, n) in facetas) drawPath(p.forma(pts), L.c(lerp(K.PAPEL_SEDA, C.PIEDRA, 0.25f), m.n(n)).a(0.6f))
        val pliegue = lerp(L.c(K.PAPEL_SEDA, m.n(0f, 0.3f, -1f)), C.PIZARRA, 0.3f).a(0.35f)
        with(p) { trazo(listOf(Offset(-0.008f, 0.004f), Offset(-0.003f, 0.05f), Offset(0.0f, 0.078f)), pliegue, 0.0012f) }
        // La seda: delante del papel, un poco inclinada.
        val s = Hoja(m, -0.03f, 0.16f)
        val luz = L.liso(lerp(K.SEDA, Color.White, 0.22f), m.n(s.n), 1.2f, 9f)
        val medio = L.c(K.SEDA, m.n(s.n))
        val hondo = lerp(L.c(K.SEDA, m.n(0f, -0.4f, -1f)), C.NOCHE, 0.35f)
        fun cinta(pts: List<Offset>, desde: Offset, hasta: Offset, c0: Color, c1: Color) =
            drawPath(s.forma(pts), Brush.linearGradient(listOf(c0, c1), s.q(desde.x, desde.y), s.q(hasta.x, hasta.y)))
        // Las caídas: bajan del nudo hasta el pliego y se abren; las puntas, en uve.
        cinta(listOf(Offset(-0.008f, 0.046f), Offset(0.002f, 0.044f), Offset(-0.03f, 0.012f), Offset(-0.05f, 0.004f), Offset(-0.054f, 0.014f), Offset(-0.064f, 0.006f), Offset(-0.046f, 0.024f)),
            Offset(0f, 0.045f), Offset(-0.055f, 0.006f), medio, hondo)
        cinta(listOf(Offset(0.004f, 0.046f), Offset(0.014f, 0.044f), Offset(0.042f, 0.018f), Offset(0.064f, 0.005f), Offset(0.058f, 0.014f), Offset(0.066f, 0.02f), Offset(0.03f, 0.03f)),
            Offset(0.008f, 0.045f), Offset(0.06f, 0.008f), luz, medio)
        // Las lazadas: el lomo, con su brillo, y el hueco por dentro.
        val izq = listOf(Offset(-0.008f, 0.062f), Offset(-0.03f, 0.08f), Offset(-0.058f, 0.088f), Offset(-0.076f, 0.077f), Offset(-0.077f, 0.058f), Offset(-0.062f, 0.042f), Offset(-0.034f, 0.042f), Offset(-0.008f, 0.048f))
        val der = listOf(Offset(0.01f, 0.062f), Offset(0.034f, 0.084f), Offset(0.058f, 0.092f), Offset(0.072f, 0.082f), Offset(0.073f, 0.06f), Offset(0.058f, 0.044f), Offset(0.03f, 0.043f), Offset(0.01f, 0.048f))
        cinta(izq, Offset(-0.005f, 0.05f), Offset(-0.07f, 0.08f), hondo, luz)
        cinta(der, Offset(0.006f, 0.05f), Offset(0.066f, 0.085f), medio, luz)
        drawPath(s.forma(listOf(Offset(-0.016f, 0.056f), Offset(-0.044f, 0.07f), Offset(-0.062f, 0.064f), Offset(-0.05f, 0.054f), Offset(-0.026f, 0.051f))), hondo.a(0.85f))
        drawPath(s.forma(listOf(Offset(0.018f, 0.056f), Offset(0.044f, 0.072f), Offset(0.058f, 0.068f), Offset(0.05f, 0.056f), Offset(0.026f, 0.052f))), hondo.a(0.75f))
        with(s) {
            trazo(listOf(Offset(-0.022f, 0.076f), Offset(-0.05f, 0.086f), Offset(-0.07f, 0.079f)), L.colorBrillo.a(0.1f + 0.6f * (1f - L.noche) + 0.6f * L.gas), 0.0028f, -0.001f)
            trazo(listOf(Offset(0.028f, 0.08f), Offset(0.054f, 0.09f), Offset(0.068f, 0.082f)), L.colorBrillo.a(0.12f + 0.68f * (1f - L.noche) + 0.6f * L.gas), 0.003f, -0.001f)
        }
        // El nudo: más hondo, con su pliegue.
        drawPath(s.forma(listOf(Offset(-0.012f, 0.044f), Offset(0.013f, 0.044f), Offset(0.015f, 0.064f), Offset(-0.011f, 0.066f)), -0.004f), Brush.linearGradient(listOf(medio, hondo), s.q(0f, 0.066f), s.q(0f, 0.044f)))
        with(s) { trazo(listOf(Offset(-0.004f, 0.045f), Offset(-0.002f, 0.064f)), hondo.a(0.8f), 0.0016f, -0.005f) }
        nieveEncima(L, s.q(-0.06f, 0.088f), s.q(0.06f, 0.092f), 0.004f * m.k)
    }
}
