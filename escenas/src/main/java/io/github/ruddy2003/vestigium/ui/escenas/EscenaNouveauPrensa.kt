package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_ARRIBA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.recortado
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.trazo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombra
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * El día de la prensa (21 ago 2028) **[Diseño propio]**: llega la prensa de vapor, metida en **una caja grande de tablas
 * nuevas** sobre un carro bajo de cuatro ruedas, con la cola arrimada a la esquina de la acera, delante de la puerta del
 * taller; y, entre las varas, **su caballo**, el único animal del cuadro: un percherón tordo, gris perla con las crines
 * y las cañas más oscuras, la collera con sus horcates de latón, y **la cabeza baja metida en el morral**, esperando. Ese día no está el
 * carro de mano ([CarroNouveau]).
 *
 * El caballo sigue la receta de los animales ([BestiasColonos]): el cuerpo en volúmenes (el tronco, el anca, el cuello y
 * la cabeza, las patas), cada uno con su lado de luz según el sol y el vientre en sombra, las patas del lado de lejos más
 * oscuras, un filo de luz en el lomo con el sol bajo y su sombra de contacto (en la capa de sombras de la calle). Está a
 * escala: 1,6 m a la cruz, a 6 m de quien mira. Se le ve de tres cuartos por detrás, porque el carro se aleja calle arriba.
 */
internal object PrensaNouveau {
    private val C = ColorNouveau

    /** La cola del carro (x, z) y hacia dónde va ([U], unitario); [A], hacia el lado de lejos. */
    private val COLA = Offset(-1.0f, 4.2f)
    private val U = run { val x = 2.7f; val z = 1.4f; val l = hypot(x, z); Offset(x / l, z / l) }
    private val A = Offset(-U.y, U.x)
    private const val LARGO = 2.4f
    private const val ANCHO = 0.7f
    private const val PISO = 0.85f
    private const val GRUESO = 0.14f
    private const val RADIO = 0.36f
    private val EJES = listOf(0.45f, 1.95f)
    /** La caja de la prensa, sobre el carro: de [CAJA_S0] a [CAJA_S1] a lo largo, ±[CAJA_D] de lado, [CAJA_ALTO] de alto. */
    private const val CAJA_S0 = 0.5f
    private const val CAJA_S1 = 1.9f
    private const val CAJA_D = 0.65f
    private const val CAJA_ALTO = 1.4f
    /** Dónde está el centro del caballo, a lo largo del carro. */
    private const val CABALLO_S = 3.92f

    private val MADERA_CARRO = lerp(C.TABLA, C.INTERIOR, 0.55f)
    /** El pino nuevo de la caja: claro y amarillento, que se ve de lejos. */
    private val PINO = lerp(C.TABLA, C.TIERRA, 0.5f)
    /** El tordo, gris perla, y sus cabos (crin, cola y cañas) más oscuros. */
    private val TORDO = lerp(C.CINC, C.PIEDRA, 0.5f)
    private val CABOS = lerp(TORDO, C.PIZARRA, 0.6f)
    private val CUERO = lerp(C.INTERIOR, C.NOCHE, 0.1f)
    private val LONA = lerp(C.PAPEL, C.TABLA, 0.45f)

    private val N_CERCA = V3(U.y, 0f, -U.x)
    private val N_LEJOS = V3(-U.y, 0f, U.x)
    private val N_COLA = V3(-U.x, 0f, -U.y)

    /** Un punto del carro: [s] a lo largo desde la cola, [d] hacia el lado de lejos y [y] de alto. */
    private fun w(s: Float, d: Float, y: Float) = V3(COLA.x + U.x * s + A.x * d, y, COLA.y + U.y * s + A.y * d)

    /** Dónde se apoya un objeto grande el día de la prensa: en la cola del carro, delante de la caja. */
    val APOYO: Offset get() = p(w(0.22f, -0.35f, PISO))

    // ---------------------------------------------------------------- El dibujo

    fun DrawScope.prensa(v: MiradaNouveau) {
        if (!v.prensa) return
        val m = Marco(w(CABALLO_S, 0f, 0f))
        val t = tonos(v, m, TORDO); val cabos = tonos(v, m, CABOS)
        contacto(v)
        // De lejos a cerca: la rueda y la vara de lejos, las patas de lejos, el caballo, la vara de cerca y el carro con su caja.
        for (s in EJES) rueda(v, s, ANCHO - 0.08f, lejos = true)
        vara(v, ANCHO - 0.25f, lejos = true)
        caballo(v, m, t, cabos)
        vara(v, -(ANCHO - 0.25f), lejos = false)
        for (s in EJES) rueda(v, s, -(ANCHO - 0.08f), lejos = false)
        carro(v)
        caja(v)
    }

    /** Una rueda baja del carro, de radios, en [s] y del lado [d]. */
    private fun DrawScope.rueda(v: MiradaNouveau, s: Float, d: Float, lejos: Boolean) {
        val k = CamaraNouveau.k(w(s, d, 0f).z)
        val madera = v.cara(MADERA_CARRO, if (lejos) N_LEJOS else N_CERCA).let { if (lejos) lerp(it, C.NOCHE, 0.3f) else it }
        val hierro = lerp(v.cara(C.HIERRO_OSC, N_CERCA), C.NOCHE, 0.2f)
        fun en(r: Float, a: Float) = p(w(s + r * cos(a), d, RADIO + r * sin(a)))
        val cubo = en(0f, 0f)
        for (i in 0 until 10) drawLine(madera, cubo, en(RADIO - 0.04f, i / 10f * 6.2832f + 0.2f), (0.04f * k).coerceAtLeast(0.8f), StrokeCap.Round)
        drawPath(poligono(List(36) { i -> en(RADIO - 0.03f, i / 36f * 6.2832f) }), madera, style = Stroke(0.07f * k))
        drawPath(poligono(List(36) { i -> en(RADIO, i / 36f * 6.2832f) }), hierro, style = Stroke(0.028f * k))
        if (!lejos) {
            val luz = v.cara(lerp(MADERA_CARRO, C.PIEDRA_CALIDA, 0.5f), N_ARRIBA)
            val arco = Path().apply { for (i in 0..8) { val q = en(RADIO - 0.03f, 1.3f + 0.9f * i / 8f); if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y) } }
            drawPath(arco, luz.nv(0.6f), style = Stroke(0.018f * k, cap = StrokeCap.Round))
        }
        drawCircle(hierro, 0.07f * k, cubo)
    }

    /** Una vara, del frente del carro a la collera, a la altura del pecho del caballo. */
    private fun DrawScope.vara(v: MiradaNouveau, d: Float, lejos: Boolean) {
        val a = w(LARGO - 0.1f, d, PISO - 0.1f); val b = w(CABALLO_S + 0.78f, d * 0.82f, 1.12f)
        val madera = v.cara(MADERA_CARRO, N_ARRIBA).let { if (lejos) lerp(it, C.NOCHE, 0.35f) else it }
        drawLine(madera, p(a), p(b), 0.07f * CamaraNouveau.k(a.z), StrokeCap.Round)
        if (!lejos) drawLine(lerp(madera, Color.White, 0.2f).nv(0.6f), p(V3(a.x, a.y + 0.03f, a.z)), p(V3(b.x, b.y + 0.03f, b.z)), 0.02f * CamaraNouveau.k(a.z))
    }

    /** El carro: el piso de tablas gruesas, su canto de cerca y la testa de la cola, con el larguero de hierro. */
    private fun DrawScope.carro(v: MiradaNouveau) {
        val arriba = PISO; val abajo = PISO - GRUESO
        drawPath(trazo(w(0f, -ANCHO, arriba), w(LARGO, -ANCHO, arriba), w(LARGO, ANCHO, arriba), w(0f, ANCHO, arriba)), v.cara(lerp(MADERA_CARRO, C.TABLA, 0.3f), N_ARRIBA))
        drawPath(trazo(w(0f, -ANCHO, abajo), w(LARGO, -ANCHO, abajo), w(LARGO, -ANCHO, arriba), w(0f, -ANCHO, arriba)), v.cara(MADERA_CARRO, N_CERCA))
        drawPath(trazo(w(0f, -ANCHO, abajo), w(0f, ANCHO, abajo), w(0f, ANCHO, arriba), w(0f, -ANCHO, arriba)), v.cara(MADERA_CARRO, N_COLA))
        val k = CamaraNouveau.k(w(1f, -ANCHO, 0f).z)
        drawLine(lerp(v.cara(C.HIERRO_OSC, N_CERCA), C.NOCHE, 0.2f), p(w(0f, -ANCHO, abajo + 0.03f)), p(w(LARGO, -ANCHO, abajo + 0.03f)), 0.03f * k)
        drawLine(lerp(v.cara(MADERA_CARRO, N_ARRIBA), Color.White, 0.2f).nv(0.7f), p(w(0f, -ANCHO, arriba)), p(w(LARGO, -ANCHO, arriba)), 0.02f * k)
    }

    /**
     * La caja de la prensa: tablas de pino nuevo a lo largo, tres listones de canto y una cruz en la testa, y las dos sogas
     * que la atan al carro. Más alta que quien mira: no se le ve la tapa.
     */
    private fun DrawScope.caja(v: MiradaNouveau) {
        val y0 = PISO; val y1 = PISO + CAJA_ALTO
        val lado = v.cara(PINO, N_CERCA); val testa = v.cara(PINO, N_COLA)
        val k = CamaraNouveau.k(w(1.2f, -CAJA_D, 0f).z)
        // La testa (de cara a la esquina) y el costado de cerca.
        drawPath(trazo(w(CAJA_S0, -CAJA_D, y0), w(CAJA_S0, CAJA_D, y0), w(CAJA_S0, CAJA_D, y1), w(CAJA_S0, -CAJA_D, y1)), testa)
        drawPath(trazo(w(CAJA_S0, -CAJA_D, y0), w(CAJA_S1, -CAJA_D, y0), w(CAJA_S1, -CAJA_D, y1), w(CAJA_S0, -CAJA_D, y1)), lado)
        // Las juntas de las tablas, a lo largo, con el sol que las roza.
        val junta = lerp(lado, C.NOCHE, 0.35f).nv(0.55f); val juntaT = lerp(testa, C.NOCHE, 0.35f).nv(0.55f)
        for (i in 1 until 6) {
            val y = y0 + CAJA_ALTO * i / 6f
            drawLine(junta, p(w(CAJA_S0, -CAJA_D, y)), p(w(CAJA_S1, -CAJA_D, y)), 0.6f)
            drawLine(juntaT, p(w(CAJA_S0, -CAJA_D, y)), p(w(CAJA_S0, CAJA_D, y)), 0.6f)
        }
        // Los listones de canto: en las esquinas y en medio del costado; la cruz en la testa.
        val liston = lerp(lado, PINO, 0.25f); val sombraListon = lerp(lado, C.NOCHE, 0.25f)
        for (s in listOf(CAJA_S0 + 0.06f, (CAJA_S0 + CAJA_S1) / 2f, CAJA_S1 - 0.06f)) {
            drawLine(sombraListon.nv(0.7f), p(w(s + 0.05f, -CAJA_D - 0.01f, y0)), p(w(s + 0.05f, -CAJA_D - 0.01f, y1)), 0.035f * k)
            drawLine(liston, p(w(s, -CAJA_D - 0.03f, y0)), p(w(s, -CAJA_D - 0.03f, y1)), 0.09f * k)
        }
        drawLine(lerp(testa, PINO, 0.2f), p(w(CAJA_S0 - 0.02f, -CAJA_D + 0.08f, y0 + 0.08f)), p(w(CAJA_S0 - 0.02f, CAJA_D - 0.08f, y1 - 0.08f)), 0.07f * k)
        drawLine(lerp(testa, PINO, 0.2f), p(w(CAJA_S0 - 0.02f, CAJA_D - 0.08f, y0 + 0.08f)), p(w(CAJA_S0 - 0.02f, -CAJA_D + 0.08f, y1 - 0.08f)), 0.07f * k)
        // El canto de arriba, con su filo de cielo.
        drawLine(lerp(v.l.alto, Color.White, 0.2f).nv(0.45f), p(w(CAJA_S0, -CAJA_D, y1)), p(w(CAJA_S1, -CAJA_D, y1)), 0.9f)
        // Las sogas: del gancho del carro al canto de arriba, en el costado de cerca, y una vuelta por la testa.
        val soga = lerp(v.cara(LONA, N_CERCA), C.TABLA, 0.3f)
        for (s in listOf(0.82f, 1.58f)) drawLine(soga, p(w(s, -CAJA_D - 0.04f, y0 - 0.06f)), p(w(s + 0.03f, -CAJA_D - 0.04f, y1)), 0.025f * k, StrokeCap.Round)
        drawLine(soga, p(w(CAJA_S0 - 0.04f, -CAJA_D, y0 + 0.9f)), p(w(CAJA_S0 - 0.04f, CAJA_D, y0 + 0.9f)), 0.025f * k)
        if (v.mojado > 0.3f) drawRect(Brush.verticalGradient(0f to Color.Transparent, 1f to C.MOJADO.nv(0.25f * v.mojado), startY = p(w(1f, -CAJA_D, y1)).y, endY = p(w(1f, -CAJA_D, y0)).y),
            Offset(p(w(CAJA_S0, -CAJA_D, y0)).x, p(w(CAJA_S0, -CAJA_D, y1)).y), Size(p(w(CAJA_S1, -CAJA_D, y0)).x - p(w(CAJA_S0, -CAJA_D, y0)).x, p(w(CAJA_S0, -CAJA_D, y0)).y - p(w(CAJA_S0, -CAJA_D, y1)).y))
    }

    // ---------------------------------------------------------------- El caballo (la receta de los animales)

    /** El marco del caballo: [x] hacia donde mira (a lo largo del carro), [y] arriba y [d] hacia su lado de lejos, en metros. */
    private class Marco(val pie: V3) {
        val k = CamaraNouveau.k(pie.z)
        fun w(x: Float, y: Float, d: Float = 0f) = V3(pie.x + U.x * x + A.x * d, y, pie.z + U.y * x + A.y * d)
        fun q(x: Float, y: Float, d: Float = 0f): Offset = p(w(x, y, d))
    }

    /** Los tonos de un pelo: la luz de arriba, el costado de cerca, el vientre, lo de lejos y el filo del sol bajo. */
    private class Tonos(val luz: Color, val costado: Color, val vientre: Color, val lejos: Color, val anca: Color, val filo: Color?)

    private fun tonos(v: MiradaNouveau, m: Marco, c: Color): Tonos {
        val lejos = CamaraNouveau.lejos(m.pie.z)
        val calida = 0.45f * v.gas
        val luz = v.cara(c, V3(0.35f * N_CERCA.x, 0.85f, 0.35f * N_CERCA.z), lejos, calida)
        val costado = v.cara(c, N_CERCA, lejos, calida)
        val vientre = lerp(v.cara(c, V3(0.2f * N_CERCA.x, -1f, 0.2f * N_CERCA.z), lejos, calida * 0.3f), C.NOCHE, 0.25f)
        val anca = v.cara(c, V3(0.5f * N_COLA.x + 0.3f * N_CERCA.x, 0.4f, 0.5f * N_COLA.z + 0.3f * N_CERCA.z), lejos, calida)
        val bajo = !v.sol.luna && v.sol.dir.y < 0.45f && v.sol.fuerza > 0.2f
        val filo = if (bajo) lerp(v.l.solColor, Color.White, 0.45f) else null
        return Tonos(lerp(luz, costado, 0.15f), costado, vientre, lerp(costado, C.NOCHE, 0.35f), anca, filo)
    }

    /** Una pata: un trazo que se adelgaza, de arriba abajo, con la cerneja sobre el casco (es de tiro). */
    private fun DrawScope.pata(m: Marco, x0: Float, y0: Float, x1: Float, y1: Float, d: Float, grueso: Float, c: Color, cabo: Color, rodilla: Float = 0f) {
        val a = m.q(x0, y0, d); val b = m.q(x1, y1, d); val r = m.q((x0 + x1) / 2f + rodilla, (y0 + y1) / 2f + 0.05f, d)
        val g0 = grueso * m.k; val g1 = grueso * 0.55f * m.k; val gr = grueso * 0.6f * m.k
        drawPath(poligono(listOf(Offset(a.x - g0 / 2f, a.y), Offset(a.x + g0 / 2f, a.y), Offset(r.x + gr / 2f, r.y), Offset(b.x + g1 / 2f, b.y), Offset(b.x - g1 / 2f, b.y), Offset(r.x - gr / 2f, r.y))), c)
        // La caña oscura (los cabos del tordo) y la cerneja que se abre sobre el casco.
        drawPath(poligono(listOf(Offset(r.x - gr / 2f, r.y), Offset(r.x + gr / 2f, r.y), Offset(b.x + g1 * 0.8f, b.y), Offset(b.x - g1 * 0.8f, b.y))), cabo)
        drawOval(lerp(cabo, C.NOCHE, 0.3f), Offset(b.x - g1 * 0.85f, b.y - g1 * 0.5f), Size(g1 * 1.7f, g1 * 0.6f))
    }

    /**
     * El caballo de tiro, tordo, quieto entre las varas con **la cabeza baja en el morral**: el tronco con la cruz y el
     * anca (que se ve redonda, de tres cuartos), el cuello grueso con la crin, la cabeza larga y las orejas; la collera
     * con los horcates de latón, el sillín y la retranca del anca. Una pata de atrás descansa, con el casco de punta.
     */
    private fun DrawScope.caballo(v: MiradaNouveau, m: Marco, t: Tonos, cabos: Tonos) {
        // Las patas del lado de lejos, más oscuras.
        // (Las de atrás, con el corvejón hacia la cola; las de delante, casi a plomo.)
        pata(m, -0.62f, 1.0f, -0.6f, 0f, 0.22f, 0.24f, t.lejos, cabos.lejos, rodilla = -0.1f)
        pata(m, 0.5f, 0.95f, 0.55f, 0f, 0.22f, 0.2f, t.lejos, cabos.lejos, rodilla = 0.02f)
        // La cola, por detrás del anca.
        drawPath(poligono(listOf(m.q(-1.0f, 1.42f), m.q(-0.92f, 1.44f), m.q(-0.99f, 1.02f), m.q(-0.96f, 0.62f), m.q(-1.1f, 0.66f), m.q(-1.1f, 1.04f))), cabos.costado)
        // El tronco: una sola silueta con la cruz, el lomo, la grupa, el pecho y la panza; la luz arriba, el vientre en sombra.
        fun Path.c(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) { val a = m.q(x1, y1, -0.12f); val b = m.q(x2, y2, -0.12f); val e = m.q(x3, y3, -0.12f); cubicTo(a.x, a.y, b.x, b.y, e.x, e.y) }
        fun Path.lomo() { val o = m.q(-1.02f, 1.42f, -0.12f); moveTo(o.x, o.y); c(-0.88f, 1.63f, -0.58f, 1.64f, -0.36f, 1.55f); c(-0.1f, 1.47f, 0.18f, 1.48f, 0.46f, 1.6f) }
        val cuerpo = Path().apply {
            lomo()
            val e = m.q(0.72f, 1.5f, -0.12f); lineTo(e.x, e.y)
            c(0.95f, 1.32f, 0.93f, 1.0f, 0.74f, 0.9f)
            c(0.4f, 0.74f, -0.25f, 0.74f, -0.58f, 0.86f)
            c(-0.9f, 0.94f, -1.1f, 1.2f, -1.02f, 1.42f)
            close()
        }
        val arriba = m.q(0f, 1.64f).y; val abajo = m.q(0f, 0.74f).y
        drawPath(cuerpo, Brush.verticalGradient(0f to t.luz, 0.4f to t.costado, 0.8f to lerp(t.costado, t.vientre, 0.6f), 1f to t.vientre, startY = arriba, endY = abajo))
        // El anca, de tres cuartos: el volumen redondo de la grupa que mira a quien mira, con la cola entre las nalgas.
        val anca = Path().apply { val pts = List(24) { i -> val a = i / 24f * 6.2832f; m.q(-0.86f, 1.2f + 0.36f * sin(a), 0.3f * cos(a)) }; addPath(poligono(pts)) }
        val centroAnca = m.q(-0.9f, 1.32f, -0.1f)
        drawPath(anca, Brush.radialGradient(0f to t.anca, 0.55f to lerp(t.anca, t.costado, 0.6f), 1f to lerp(t.costado, t.vientre, 0.5f), center = centroAnca, radius = 0.5f * m.k))
        // El pliegue de la babilla, bajo el anca: una sombra blanda que la separa de la panza y le da su redondo.
        val babilla = m.q(-0.5f, 0.92f, -0.22f)
        clipPath(cuerpo) { drawCircle(Brush.radialGradient(listOf(t.vientre.copy(alpha = 0.55f), t.vientre.copy(alpha = 0f)), babilla, 0.3f * m.k), 0.3f * m.k, babilla) }
        // La paletilla y la grupa, apenas más claras.
        for ((cx, cy, r) in listOf(Triple(-0.5f, 1.3f, 0.3f), Triple(0.5f, 1.25f, 0.26f))) {
            val c = m.q(cx, cy + 0.05f, -0.2f)
            drawCircle(Brush.radialGradient(listOf(t.luz.copy(alpha = 0.5f), t.luz.copy(alpha = 0f)), c, r * m.k), r * m.k, c)
        }
        drawPath(poligono(m.q(-0.98f, 1.44f, 0f), m.q(-0.9f, 1.46f, 0f), m.q(-0.94f, 0.92f, 0f), m.q(-1.04f, 0.95f, 0f)), cabos.costado)
        // El cuello, grueso, bajando hacia el morral, con la crin encima.
        val cuello = poligono(listOf(m.q(0.36f, 1.58f, -0.1f), m.q(0.66f, 1.62f, -0.1f), m.q(1.14f, 1.16f, -0.1f), m.q(1.24f, 0.96f, -0.1f), m.q(1.02f, 0.88f, -0.1f), m.q(0.74f, 1.08f, -0.1f)))
        drawPath(cuello, Brush.verticalGradient(0f to t.luz, 0.55f to t.costado, 1f to lerp(t.costado, t.vientre, 0.5f), startY = m.q(0f, 1.62f).y, endY = m.q(0f, 0.88f).y))
        drawPath(poligono(m.q(0.34f, 1.62f, -0.05f), m.q(0.66f, 1.66f, -0.05f), m.q(1.12f, 1.2f, -0.05f), m.q(1.06f, 1.14f, -0.05f), m.q(0.62f, 1.56f, -0.05f)), cabos.luz)
        // La cabeza, larga, hacia abajo; el morral de lona en el hocico, con su correa por detrás de las orejas.
        val cabeza = poligono(listOf(m.q(1.02f, 0.98f, -0.1f), m.q(1.24f, 1.06f, -0.1f), m.q(1.5f, 0.72f, -0.1f), m.q(1.53f, 0.56f, -0.1f), m.q(1.36f, 0.52f, -0.1f), m.q(1.08f, 0.82f, -0.1f)))
        drawPath(cabeza, Brush.linearGradient(listOf(t.luz, t.costado, lerp(t.costado, t.vientre, 0.4f)), m.q(1.2f, 1.05f), m.q(1.3f, 0.55f)))
        drawCircle(lerp(t.vientre, C.NOCHE, 0.4f), 0.028f * m.k, m.q(1.15f, 0.9f, -0.14f))
        val lona = v.cara(LONA, N_CERCA, 0f, 0.4f * v.gas)
        drawPath(poligono(listOf(m.q(1.33f, 0.74f, -0.12f), m.q(1.56f, 0.66f, -0.12f), m.q(1.6f, 0.46f, -0.12f), m.q(1.44f, 0.4f, -0.12f), m.q(1.3f, 0.52f, -0.12f))), lona)
        drawLine(lerp(lona, C.NOCHE, 0.25f), m.q(1.32f, 0.6f, -0.13f), m.q(1.56f, 0.56f, -0.13f), 0.02f * m.k)
        drawLine(v.cara(CUERO, N_CERCA), m.q(1.36f, 0.72f, -0.13f), m.q(1.06f, 1.02f, -0.13f), 0.025f * m.k)
        // Las orejas: una adelante y otra hacia atrás (escucha la calle).
        drawPath(poligono(m.q(1.03f, 1.0f, -0.05f), m.q(1.1f, 1.02f, -0.05f), m.q(1.08f, 1.22f, -0.05f)), cabos.costado)
        drawPath(poligono(m.q(0.99f, 1.0f, 0.06f), m.q(1.05f, 0.98f, 0.06f), m.q(0.9f, 1.16f, 0.06f)), cabos.lejos)
        // Las patas de cerca: la de atrás descansa, el corvejón doblado y el casco de punta, adelantado bajo la panza.
        pata(m, -0.68f, 1.0f, -0.5f, 0.07f, -0.24f, 0.26f, lerp(t.costado, t.vientre, 0.3f), cabos.costado, rodilla = -0.2f)
        pata(m, 0.45f, 0.92f, 0.5f, 0f, -0.24f, 0.22f, lerp(t.costado, t.vientre, 0.3f), cabos.costado, rodilla = 0.03f)
        arreos(v, m)
        // El sol bajo, en la grupa y en la cruz: una mancha de luz por dentro de la silueta, no un filo que la rodee.
        t.filo?.let { f ->
            clipPath(cuerpo) {
                for ((cx, cy, r) in listOf(Triple(-0.72f, 1.6f, 0.4f), Triple(0.3f, 1.56f, 0.3f))) {
                    val c = m.q(cx, cy, -0.12f)
                    drawCircle(Brush.radialGradient(listOf(f.nv(0.5f), f.nv(0f)), c, r * m.k), r * m.k, c)
                }
            }
        }
    }

    /** Los arreos: la collera con sus horcates de latón, el sillín con su sufra y la retranca que abraza el anca. */
    private fun DrawScope.arreos(v: MiradaNouveau, m: Marco) {
        val cuero = v.cara(CUERO, N_CERCA, 0f, 0.4f * v.gas); val laton = v.cara(C.ORO, N_CERCA, 0f, 0.6f * v.gas)
        // La collera: un rodete grueso alrededor del arranque del cuello.
        val collera = Path().apply { val a = m.q(0.64f, 1.7f, -0.18f); moveTo(a.x, a.y); val b = m.q(0.8f, 1.5f, -0.2f); val b2 = m.q(0.92f, 1.24f, -0.2f); val c = m.q(0.98f, 1.06f, -0.2f); cubicTo(b.x, b.y, b2.x, b2.y, c.x, c.y) }
        drawPath(collera, cuero, style = Stroke(0.16f * m.k, cap = StrokeCap.Round))
        drawPath(collera, lerp(cuero, Color.White, 0.18f).nv(0.5f), style = Stroke(0.04f * m.k, cap = StrokeCap.Round))
        // Los horcates de latón, con sus puntas por encima de la collera.
        drawLine(laton, m.q(0.6f, 1.86f, -0.2f), m.q(0.68f, 1.62f, -0.22f), 0.035f * m.k, StrokeCap.Round)
        drawCircle(lerp(laton, Color.White, 0.3f), 0.035f * m.k, m.q(0.6f, 1.88f, -0.2f))
        // El sillín, en la cruz, y la sufra que baja por el costado hasta la panza.
        drawPath(poligono(m.q(0.04f, 1.5f, -0.2f), m.q(0.34f, 1.53f, -0.2f), m.q(0.32f, 1.66f, -0.2f), m.q(0.06f, 1.63f, -0.2f)), cuero)
        drawLine(cuero, m.q(0.2f, 1.52f, -0.24f), m.q(0.24f, 0.8f, -0.24f), 0.05f * m.k)
        drawCircle(laton, 0.025f * m.k, m.q(0.19f, 1.66f, -0.2f))
        // La retranca: la correa que abraza el anca, hasta las varas.
        drawLine(cuero, m.q(-0.86f, 1.12f, -0.3f), m.q(-0.2f, 1.04f, -0.28f), 0.05f * m.k, StrokeCap.Round)
    }

    // ---------------------------------------------------------------- Las sombras (en la capa de la calle)

    private fun cuerpoDelCarro(): List<V3> {
        val l = ArrayList<V3>()
        for (s in listOf(0f, LARGO)) for (d in listOf(-ANCHO, ANCHO)) l += w(s, d, PISO)
        for (s in listOf(CAJA_S0, CAJA_S1)) for (d in listOf(-CAJA_D, CAJA_D)) l += w(s, d, PISO + CAJA_ALTO)
        return l
    }

    private fun cuerpoDelCaballo(): List<V3> {
        val m = Marco(w(CABALLO_S, 0f, 0f)); val l = ArrayList<V3>()
        for (x in listOf(-1.0f, 0.8f)) for (d in listOf(-0.3f, 0.3f)) { l += m.w(x, 1.55f, d); l += m.w(x, 0.85f, d) }
        l += m.w(1.5f, 0.6f); l += m.w(1.15f, 1.1f)
        return l
    }

    /** La sombra tendida, como forma del lienzo: la envolvente de lo que tumba el sol de [puntos], recortada delante de quien mira. */
    private fun tendida(v: MiradaNouveau, puntos: List<V3>, pies: List<V3>): Path? {
        val suelo = recortado((pies + puntos.map { v.sol.cae(it, 0f, 7f) }).let { l -> envolvente(l.map { Offset(it.x, it.z) }).map { V3(it.x, 0f, it.y) } })
        return if (suelo.size >= 3) poligono(suelo.map { p(it) }) else null
    }

    private fun pies(): List<V3> = listOf(w(0f, -ANCHO, 0f), w(LARGO, -ANCHO, 0f), w(LARGO, ANCHO, 0f), w(0f, ANCHO, 0f))

    /** La forma de la sombra del carro con su caja, para que el empedrado no brille debajo. */
    fun formaDeSombra(v: MiradaNouveau): Path? = if (!v.prensa || v.sol.fuerza <= 0.02f) null else tendida(v, cuerpoDelCarro(), pies())

    /** La sombra del carro, la caja y el caballo (dentro de la capa de sombras de la calle), y la de contacto bajo cada uno. */
    fun DrawScope.sombraDeLaPrensa(v: MiradaNouveau, c: Color) {
        if (!v.prensa) return
        // La de contacto: el suelo oscuro debajo del carro y entre los cascos.
        drawPath(trazo(*pies().toTypedArray()), c)
        val m = Marco(w(CABALLO_S, 0f, 0f))
        val cascos = listOf(m.w(-1.0f, 0f, -0.3f), m.w(0.7f, 0f, -0.3f), m.w(0.7f, 0f, 0.3f), m.w(-1.0f, 0f, 0.3f))
        drawPath(trazo(*cascos.toTypedArray()), c)
        if (v.sol.luna || v.sol.fuerza <= 0.02f) return
        tendida(v, cuerpoDelCarro(), pies())?.let { sombra(it, c) }
        tendida(v, cuerpoDelCaballo(), cascos)?.let { sombra(it, c) }
    }

    /** El oscuro de contacto, que no depende del sol: bajo el carro y bajo el caballo. */
    private fun DrawScope.contacto(v: MiradaNouveau) {
        val bajo = lerp(v.cara(C.ADOQUIN, N_ARRIBA), C.NOCHE, 0.55f)
        val c = p(w(LARGO / 2f, 0f, 0f)); val k = CamaraNouveau.k(w(LARGO / 2f, 0f, 0f).z)
        mancha(c, 1.5f * k, 0.3f * k, bajo, 0.5f)
        val h = p(w(CABALLO_S, 0f, 0f)); val kh = CamaraNouveau.k(w(CABALLO_S, 0f, 0f).z)
        mancha(h, 1.0f * kh, 0.16f * kh, bajo, 0.45f)
    }
}
