package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.Hoja
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.brillo
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.caja
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.cilindro
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.colorSombra
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.contacto
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.nieveEncima
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.sombraEnPlano
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.torneado
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjNouveau.a
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjNouveau.norma
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Los chicos del alféizar que no son de papel: las herramientas del taller (el rodillo, la moleta, el lápiz con su navaja)
 * y las cosas suyas (el peine de su madre y el lazo de los domingos en su papel de seda). Cada uno en su marco
 * ([ObjetosNouveau.marcoDelAlfeizar]): en tres cuartos, con su lado de luz y de sombra, su sombra de contacto en el
 * listón y, con el sol de la mañana en la fachada, su sombra tendida en el listón hacia la izquierda.
 */
internal object ChicosNouveau {
    private val K = ColorObjNouveau
    private val C = ColorNouveau

    fun DrawScope.chico(id: String, L: LuzObjNouveau) {
        val a = ObjetosNouveau.ALFEIZAR_DE[id] ?: return
        val m = ObjetosNouveau.marcoDelAlfeizar(a)
        when (id) {
            "rodillo" -> rodillo(L, m)
            "moleta" -> moleta(L, m, a.s)
            "lapiz" -> lapiz(L, m)
            "peine" -> peine(L, m)
            "lazo" -> lazo(L, m)
        }
    }

    /**
     * La sombra en el listón del alféizar de lo que va de [x0] a [x1] (del marco) y sube [alto]: con el sol en la fachada,
     * tendida en el listón; si no, nada (la de contacto la pinta cada uno).
     */
    private fun DrawScope.sombraEnElListon(L: LuzObjNouveau, m: MarcoObjNouveau, x0: Float, x1: Float, alto: Float, z: Float = 0f) {
        if (L.sol < 0.05f) return
        val pts = listOf(V3(x0, 0f, z), V3(x1, 0f, z), V3(x1, alto, z), V3(x0, alto, z), V3((x0 + x1) / 2f, alto, z)).map { m.en(it) }
        sombraEnPlano(pts, m.o, V3(0f, 1f, 0f), L.v.sol.dir, colorSombra(L), 0.55f * L.sol, tope = 0.35f)
        // En el vidrio de detrás, apenas: el vidrio es oscuro.
        sombraEnPlano(pts, CamaraNouveau.ESCAPARATE.en(0f, 0f, 0.25f), CamaraNouveau.N_TALLER, L.v.sol.dir, colorSombra(L), 0.25f * L.sol, tope = 0.3f)
    }

    // ---------------------------------------------------------------- El rodillo

    /**
     * El rodillo de entintar, «un cilindro forrado de cuero, con dos mangos»: 30 cm de cuero de 10 de grueso, negro de la
     * tinta grasa en el medio (con su brillo a lo largo) y pardo en los bordes, y los dos mangos de madera gastada con su
     * anillo, tendido a lo largo del listón. Agrandado 1,9 veces.
     */
    private fun DrawScope.rodillo(L: LuzObjNouveau, m: MarcoObjNouveau) {
        val r = 0.05f; val z = -0.03f
        fun pt(x: Float) = V3(x, r, z)
        contacto(L, m.q(0f, 0f, z), 0.3f * m.k, 0.03f * m.k, 0.55f)
        sombraEnElListon(L, m, -0.27f, 0.27f, 2f * r, z)
        val derLejos = m.en(pt(0.27f)).z > m.en(pt(-0.27f)).z
        val lejos = if (derLejos) 1f else -1f
        fun mango(sg: Float) {
            cilindro(L, m, pt(sg * 0.15f), pt(sg * 0.168f), 0.024f, K.MADERA_OSC)
            cilindro(L, m, pt(sg * 0.168f), pt(sg * 0.248f), 0.0155f, K.MADERA, raya = 0.5f)
            cilindro(L, m, pt(sg * 0.248f), pt(sg * 0.272f), 0.02f, K.MADERA)
        }
        mango(lejos)
        // El cuero de la punta de lejos, la tinta del medio y el cuero de la de cerca, con su costura.
        cilindro(L, m, pt(lejos * 0.15f), pt(lejos * 0.122f), r, K.CUERO, conTapa = false)
        cilindro(L, m, pt(lejos * 0.122f), pt(-lejos * 0.122f), r * 1.01f, K.TINTA, liso = 1.3f, dureza = 12f, raya = 1.1f, conTapa = false)
        cilindro(L, m, pt(-lejos * 0.122f), pt(-lejos * 0.15f), r, K.CUERO, tapa = lerp(K.CUERO, C.INTERIOR, 0.25f))
        val costura = lerp(L.c(K.CUERO, m.n(0f, 1f, -1f)), Color.White, 0.25f).a(0.6f)
        drawLine(costura, m.q(-lejos * 0.136f, 1.9f * r, z - 0.2f * r), m.q(-lejos * 0.136f, 0.3f * r, z - 0.95f * r), 0.5f)
        // Una mancha de tinta que se corrió al cuero de la punta.
        drawCircle(L.liso(K.TINTA, m.n(0f, 0.6f, -1f), 1f, 12f).a(0.85f), 0.012f * m.k, m.q(-lejos * 0.135f, 1.45f * r, z - 0.9f * r))
        mango(-lejos)
        nieveEncima(L, m.q(-0.12f, 2f * r + 0.004f, z), m.q(0.12f, 2f * r + 0.004f, z), 0.012f * m.k)
    }

    // ---------------------------------------------------------------- La moleta

    /**
     * La moleta, «una piedra de mano, lisa por abajo»: un mármol gris torneado en cono bajo de cabeza redonda, de pie en
     * la mancha de tinta que deja al moler (negra y brillante, corrida por el canto del listón); el filo de abajo, negro de
     * la tinta. Agrandada 3,4 veces y volcada un poco hacia quien mira, para que se vea la mancha.
     */
    private fun DrawScope.moleta(L: LuzObjNouveau, m: MarcoObjNouveau, s: Float) {
        // La mancha: un borrón de lóbulos desiguales en el listón, y la gota que se corrió por el canto.
        val n = 22
        val mancha = List(n) { i ->
            val t = i / n.toFloat() * 6.2832f
            val f = 1f + 0.16f * sin(3f * t + 0.7f) + 0.1f * sin(5f * t + 2.1f)
            m.q(0.03f + 0.082f * f * cos(t), 0.0008f, -0.03f + 0.05f * f * sin(t))
        }
        val tinta = L.liso(K.TINTA, m.n(0f, 1f, 0f), 1.2f - 0.6f * L.noche, 10f)
        drawPath(poligono(mancha), tinta)
        for ((x, z, r) in listOf(Triple(0.13f, -0.06f, 0.007f), Triple(-0.075f, -0.05f, 0.005f))) drawCircle(tinta, r * m.k, m.q(x, 0.0008f, z))
        val E = CamaraNouveau.ESCAPARATE
        val gota = E.p(s + 0.09f, ObjetosNouveau.ALFEIZAR_Y, 0.322f); val abajo = E.p(s + 0.088f, ObjetosNouveau.ALFEIZAR_Y - 0.05f, 0.322f)
        drawLine(lerp(tinta, K.TINTA, 0.4f), gota, abajo, 1.2f, StrokeCap.Round)
        drawCircle(lerp(tinta, K.TINTA, 0.3f), 1f, abajo)
        brillo(L, m.q(0.075f, 0.001f, -0.06f), 0.02f * m.k, 0.004f * m.k, 0.55f - 0.3f * L.noche)
        contacto(L, m.q(0f, 0f, 0f), 0.055f * m.k, 0.014f * m.k, 0.6f)
        sombraEnElListon(L, m, -0.054f, 0.054f, 0.103f)
        // La piedra de mano: ancha y lisa abajo (el filo, negro de tinta), se estrecha en cono y acaba en una cabeza redonda
        // para la palma; sin cuello ni pomo, para que no se lea como un frasco.
        val perfil = listOf(0f to 0.054f, 0.006f to 0.055f, 0.014f to 0.052f, 0.03f to 0.043f, 0.048f to 0.034f, 0.066f to 0.027f,
            0.08f to 0.024f, 0.091f to 0.021f, 0.099f to 0.014f, 0.103f to 0.004f)
        val piedra = lerp(lerp(K.MARMOL, C.PIZARRA, 0.22f), C.PIEDRA_CALIDA, 0.1f)
        torneado(L, m, perfil, { i -> when (i) { 0 -> lerp(K.TINTA, piedra, 0.15f); 1 -> lerp(K.TINTA, piedra, 0.55f); else -> piedra } }, liso = 0.35f, dureza = 10f)
        // Las motas de la piedra, del lado que se ve (el frente del marco mira a quien mira).
        for ((y, f) in listOf(0.016f to -0.5f, 0.03f to 0.3f, 0.05f to -0.1f, 0.08f to 0.45f, 0.094f to -0.35f, 0.026f to 0.75f)) {
            val rr = perfil.firstOrNull { it.first >= y }?.second ?: 0.03f
            val q = m.q(rr * sin(f), y, -rr * cos(f))
            drawCircle(lerp(L.c(piedra, m.n(sin(f), 0f, -cos(f))), C.NOCHE, 0.35f).a(0.6f), 0.003f * m.k, q)
        }
        nieveEncima(L, m.q(-0.014f, 0.104f, 0f), m.q(0.014f, 0.104f, 0f), 0.008f * m.k)
    }

    // ---------------------------------------------------------------- El lápiz y la navaja

    /**
     * El lápiz litográfico, «negro y graso», en su portalápiz de latón con su anillo, apoyado en el vidrio con la punta
     * arriba (recién afilada: las caras de la navaja, más claras); delante, tumbada de canto, la navaja abierta (el mango
     * de asta, la virola de latón y la hoja con su brillo) y las virutas negras. Agrandados 3,6 veces.
     */
    private fun DrawScope.lapiz(L: LuzObjNouveau, m: MarcoObjNouveau) {
        val dir = norma(V3(0.36f, 0.88f, 0.31f))
        val pie = V3(-0.04f, 0.007f, -0.04f)
        fun a(t: Float) = pie + dir * t
        contacto(L, m.q(pie), 0.012f * m.k, 0.004f * m.k, 0.6f)
        sombraEnElListon(L, m, -0.045f, 0.03f, 0.14f)
        // Las virutas y el polvo negro del afilado.
        val viruta = L.c(K.GRASO, m.n(0f, 1f, -0.3f))
        for ((x, z) in listOf(0.012f to -0.05f, 0.03f to -0.046f, -0.012f to -0.062f, 0.045f to -0.058f)) {
            val q = m.q(x, 0.002f, z)
            drawArc(viruta, 20f, 230f, false, Offset(q.x - 0.004f * m.k, q.y - 0.003f * m.k), androidx.compose.ui.geometry.Size(0.008f * m.k, 0.006f * m.k), style = Stroke(0.6f))
        }
        drawCircle(viruta.a(0.5f), 0.006f * m.k, m.q(0.02f, 0.001f, -0.052f))
        // El portalápiz, el anillo y el lápiz con su punta.
        cilindro(L, m, a(0f), a(0.006f), 0.0072f, K.LATON, rb = 0.0085f, liso = 0.8f)
        cilindro(L, m, a(0.006f), a(0.104f), 0.0085f, K.LATON, liso = 1f, raya = 0.8f)
        cilindro(L, m, a(0.072f), a(0.082f), 0.0105f, lerp(K.LATON, C.TRONCO, 0.2f), liso = 1f)
        cilindro(L, m, a(0.104f), a(0.138f), 0.0068f, K.GRASO, liso = 0.7f, dureza = 10f)
        cilindro(L, m, a(0.138f), a(0.162f), 0.0068f, lerp(K.GRASO, C.PIZARRA, 0.3f), rb = 0.0014f, liso = 0.5f, dureza = 10f)
        // La navaja: el mango de asta con su virola, y la hoja de acero, de canto hacia quien mira.
        caja(L, m, -0.012f, 0.066f, 0f, 0.016f, -0.086f, -0.075f, K.MADERA_OSC, lerp(K.MADERA_OSC, C.INTERIOR, 0.2f))
        caja(L, m, 0.066f, 0.076f, 0f, 0.016f, -0.086f, -0.075f, K.LATON)
        val h = Hoja(m, -0.0805f, 0f)
        val hoja = h.forma(listOf(Offset(0.076f, 0.002f), Offset(0.14f, 0.003f), Offset(0.152f, 0.01f), Offset(0.132f, 0.015f), Offset(0.076f, 0.015f)), -0.005f)
        drawPath(hoja, L.liso(K.ACERO, m.n(0f, 0.2f, -1f), 1.4f, 16f))
        drawLine(lerp(L.c(K.ACERO, m.n(0f, -0.5f, -1f)), C.NOCHE, 0.2f), h.q(0.078f, 0.0025f, -0.005f), h.q(0.138f, 0.0035f, -0.005f), 0.5f)
        brillo(L, h.q(0.112f, 0.011f, -0.006f), 0.014f * m.k, 0.002f * m.k, 0.9f)
    }

    // ---------------------------------------------------------------- El peine

    /**
     * El peine de carey de su madre, «de color de miel con manchas oscuras»: una peineta de lomo en arco con tres ondas y
     * nueve púas, de pie contra el vidrio; las manchas, nubes pardas de través que se funden; el lomo con su brillo y,
     * cuando la lámpara del taller está encendida detrás, la luz que lo atraviesa. Agrandado 4,4 veces.
     */
    private fun DrawScope.peine(L: LuzObjNouveau, m: MarcoObjNouveau) {
        val h = Hoja(m, -0.006f, 0.17f)
        val nf = m.n(h.n)
        contacto(L, m.q(0f, 0f, -0.006f), 0.055f * m.k, 0.006f * m.k, 0.55f)
        sombraEnElListon(L, m, -0.05f, 0.05f, 0.07f, -0.006f)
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
        // La luz que lo atraviesa (la lámpara de detrás, o el sol de la mañana de lado) y el brillo del lomo.
        val trasluz = (1.4f * L.lampara + 0.5f * L.sol * (1f - L.noche)).coerceAtMost(0.6f)
        if (trasluz > 0.02f) drawPath(formaLomo, Brush.radialGradient(listOf(lerp(K.CAREY, C.LAMPARA, 0.5f).a(trasluz), Color.Transparent), h.q(0f, 0.058f), 0.05f * m.k))
        val arco = Path().apply { for (i in 0..14) { val u = -0.03f + 0.06f * i / 14f; val q = h.q(u, borde(u) - 0.003f, -0.001f); if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y) } }
        drawPath(arco, L.colorBrillo.a((0.15f + 2f * L.brilla(nf, 8f)).coerceAtMost(0.5f) * (0.4f + 0.6f * (1f - L.noche) + L.gas)), style = Stroke((0.0014f * m.k).coerceAtLeast(0.4f), cap = StrokeCap.Round))
        nieveEncima(L, h.q(-0.035f, borde(-0.035f)), h.q(0.035f, borde(0.035f)), 0.004f * m.k)
    }

    // ---------------------------------------------------------------- El lazo

    /**
     * El lazo de seda de los domingos, «violeta, como un iris», sobre el papel de seda en que lo guarda, medio desdoblado
     * contra el vidrio: dos lazadas con su hueco, el nudo y las dos caídas cortadas en uve, que caen por el canto del
     * listón. La seda con su brillo en el lomo de las lazadas. Agrandado 3,4 veces.
     */
    private fun DrawScope.lazo(L: LuzObjNouveau, m: MarcoObjNouveau) {
        // El papel de seda: arrugado, en tres facetas, con sus pliegues.
        val p = Hoja(m, 0.012f, 0.3f)
        contacto(L, m.q(0f, 0f, 0f), 0.08f * m.k, 0.008f * m.k, 0.45f)
        sombraEnElListon(L, m, -0.085f, 0.085f, 0.1f)
        val facetas = listOf(
            listOf(Offset(-0.088f, 0f), Offset(-0.018f, 0f), Offset(0.0f, 0.1f), Offset(-0.068f, 0.094f), Offset(-0.094f, 0.05f)) to V3(-0.25f, 0.3f, -1f),
            listOf(Offset(-0.018f, 0f), Offset(0.042f, 0f), Offset(0.062f, 0.092f), Offset(0.0f, 0.1f)) to V3(0.05f, 0.28f, -1f),
            listOf(Offset(0.042f, 0f), Offset(0.086f, 0f), Offset(0.09f, 0.074f), Offset(0.062f, 0.092f)) to V3(0.35f, 0.3f, -1f),
        )
        for ((pts, n) in facetas) drawPath(p.forma(pts), L.c(K.PAPEL_SEDA, m.n(n)).a(0.9f))
        val pliegue = lerp(L.c(K.PAPEL_SEDA, m.n(0f, 0.3f, -1f)), C.PIZARRA, 0.3f).a(0.45f)
        with(p) {
            trazo(listOf(Offset(-0.018f, 0f), Offset(-0.006f, 0.06f), Offset(0.0f, 0.1f)), pliegue, 0.0012f)
            trazo(listOf(Offset(0.042f, 0f), Offset(0.05f, 0.05f), Offset(0.062f, 0.092f)), pliegue, 0.0012f)
            trazo(listOf(Offset(-0.07f, 0.03f), Offset(-0.04f, 0.045f)), pliegue.a(0.3f), 0.001f)
        }
        // La seda: delante del papel, un poco inclinada.
        val s = Hoja(m, -0.03f, 0.16f)
        val luz = L.liso(lerp(K.SEDA, Color.White, 0.22f), m.n(s.n), 1.2f, 9f)
        val medio = L.c(K.SEDA, m.n(s.n))
        val hondo = lerp(L.c(K.SEDA, m.n(0f, -0.4f, -1f)), C.NOCHE, 0.35f)
        fun cinta(pts: List<Offset>, desde: Offset, hasta: Offset, c0: Color, c1: Color) =
            drawPath(s.forma(pts), Brush.linearGradient(listOf(c0, c1), s.q(desde.x, desde.y), s.q(hasta.x, hasta.y)))
        // Las caídas: bajan del nudo y pasan por el canto del listón; las puntas, en uve.
        cinta(listOf(Offset(-0.008f, 0.046f), Offset(0.002f, 0.044f), Offset(-0.022f, -0.012f), Offset(-0.03f, -0.04f), Offset(-0.036f, -0.031f), Offset(-0.044f, -0.042f), Offset(-0.036f, -0.008f)),
            Offset(0f, 0.045f), Offset(-0.035f, -0.04f), medio, hondo)
        cinta(listOf(Offset(0.004f, 0.046f), Offset(0.014f, 0.044f), Offset(0.034f, 0.004f), Offset(0.047f, -0.024f), Offset(0.04f, -0.018f), Offset(0.036f, -0.03f), Offset(0.022f, 0.0f)),
            Offset(0.008f, 0.045f), Offset(0.04f, -0.026f), luz, medio)
        // Las lazadas: el lomo, con su brillo, y el hueco por dentro.
        val izq = listOf(Offset(-0.008f, 0.062f), Offset(-0.03f, 0.08f), Offset(-0.058f, 0.088f), Offset(-0.076f, 0.077f), Offset(-0.077f, 0.058f), Offset(-0.062f, 0.042f), Offset(-0.034f, 0.042f), Offset(-0.008f, 0.048f))
        val der = listOf(Offset(0.01f, 0.062f), Offset(0.034f, 0.084f), Offset(0.058f, 0.092f), Offset(0.072f, 0.082f), Offset(0.073f, 0.06f), Offset(0.058f, 0.044f), Offset(0.03f, 0.043f), Offset(0.01f, 0.048f))
        cinta(izq, Offset(-0.005f, 0.05f), Offset(-0.07f, 0.08f), hondo, luz)
        cinta(der, Offset(0.006f, 0.05f), Offset(0.066f, 0.085f), medio, luz)
        drawPath(s.forma(listOf(Offset(-0.016f, 0.056f), Offset(-0.044f, 0.07f), Offset(-0.062f, 0.064f), Offset(-0.05f, 0.054f), Offset(-0.026f, 0.051f))), hondo.a(0.85f))
        drawPath(s.forma(listOf(Offset(0.018f, 0.056f), Offset(0.044f, 0.072f), Offset(0.058f, 0.068f), Offset(0.05f, 0.056f), Offset(0.026f, 0.052f))), hondo.a(0.75f))
        with(s) {
            trazo(listOf(Offset(-0.022f, 0.076f), Offset(-0.05f, 0.086f), Offset(-0.07f, 0.079f)), L.colorBrillo.a(0.2f + 0.5f * (1f - L.noche) + L.gas), 0.0028f, -0.001f)
            trazo(listOf(Offset(0.028f, 0.08f), Offset(0.054f, 0.09f), Offset(0.068f, 0.082f)), L.colorBrillo.a(0.25f + 0.55f * (1f - L.noche) + L.gas), 0.003f, -0.001f)
        }
        // El nudo: más hondo, con su pliegue.
        drawPath(s.forma(listOf(Offset(-0.012f, 0.044f), Offset(0.013f, 0.044f), Offset(0.015f, 0.064f), Offset(-0.011f, 0.066f)), -0.004f), Brush.linearGradient(listOf(medio, hondo), s.q(0f, 0.066f), s.q(0f, 0.044f)))
        with(s) { trazo(listOf(Offset(-0.004f, 0.045f), Offset(-0.002f, 0.064f)), hondo.a(0.8f), 0.0016f, -0.005f) }
        nieveEncima(L, p.q(-0.06f, 0.096f), p.q(0.0f, 0.101f), 0.004f * m.k)
    }
}
