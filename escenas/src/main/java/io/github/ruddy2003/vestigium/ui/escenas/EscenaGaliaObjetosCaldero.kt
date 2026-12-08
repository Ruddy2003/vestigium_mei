package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.a
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.nieveEncima
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.norma
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.sombraDeTrazo
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.sombraPlana
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.tubo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Cosa
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.curva
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * El caldero de bronce, liso y remachado (no el de Gundestrup), colgado de su cadena en un trípode de tres palos atados
 * arriba, delante de la pared larga de la cabaña, sobre su fogón de piedras: de día, frío, con la ceniza y unos tizones;
 * de noche, con brasas, que alumbran desde abajo la panza del caldero y el lado de dentro de los palos (salvo el día del
 * luto, sin lumbre). La chapa, en dos piezas: la de arriba, más clara, y el fondo, remachados en una costura alrededor y
 * otras de arriba abajo; el borde, con su aro de hierro, y las dos asas de donde cuelga el asa grande del gancho
 * **[Aproximación]** (los calderos de chapa remachada de la Galia de La Tène final). Unos 64 cm de boca y 1,55 m de trípode.
 */
internal object CalderoGalia {
    private val K = ColorObjGalia
    private val C = ColorGalia
    private val PI_F = PI.toFloat()

    /** El marco del trípode: unos 52 puntos por metro a esta distancia. */
    private val M = MarcoObjGalia(ObjetosGalia.TRIPODE, 52f, 0.3f)

    /** Los tres pies del trípode y la cima, donde se atan los palos (en metros). */
    private val PIES = listOf(V3(-0.46f, 0f, -0.28f), V3(0.31f, 0f, -0.3f), V3(0.04f, 0f, 0.5f))
    private val CIMA = V3(0f, 1.55f, 0.04f)

    /** El perfil del caldero: (altura, radio), de la boca al fondo; cuelga bajo la cima. */
    private val PERFIL = listOf(0.74f to 0.286f, 0.72f to 0.3f, 0.64f to 0.318f, 0.53f to 0.31f, 0.43f to 0.27f, 0.36f to 0.19f, 0.325f to 0.1f, 0.315f to 0f)
    private const val BOCA = 0.74f
    private const val COSTURA = 0.53f
    private const val GANCHO = 0.98f
    private val PALO = lerp(C.MADERA, C.PAJA_VIEJA, 0.25f)

    private fun q(x: Float, y: Float, z: Float = CIMA.z): Offset = M.q(x, y, z)

    /** Un punto del caldero: a la altura [h], en el ángulo [ang] (0, de frente; positivo, a la derecha) y a [f] de su radio. */
    private fun enLaPanza(h: Float, ang: Float, f: Float = 1f): Offset = q(radio(h) * f * sin(ang), h, CIMA.z - radio(h) * f * cos(ang))

    private fun radio(h: Float): Float {
        val i = PERFIL.indexOfFirst { it.first <= h }.let { if (it <= 0) 1 else it }
        val (h0, r0) = PERFIL[i - 1]; val (h1, r1) = PERFIL[i]
        return r0 + (r1 - r0) * ((h0 - h) / (h0 - h1)).coerceIn(0f, 1f)
    }

    fun caldero(L: LuzObjGalia): Cosa {
        val panza = envolvente(PERFIL.flatMap { (h, r) -> (0 until 16).map { i -> val ang = 2f * PI_F * i / 16; q(r * sin(ang), h, CIMA.z - r * cos(ang)) } })
        val arriba = CIMA + (CIMA - V3(0f, 0f, 0f)) * 0.1f
        val forma = poligono(envolvente(PIES.map { M.q(it) } + panza + M.q(arriba)))
        return Cosa(forma, M.q(0f, 0f, 0f)) { pintar(L, panza) }
    }

    private fun DrawScope.pintar(L: LuzObjGalia, panza: List<Offset>) {
        val k = M.k
        val brasa = L.v.puerta                                                    // de noche, salvo el día del luto
        // Las sombras: los palos, la cadena y el caldero.
        for (p in PIES) sombraDeTrazo(L, M, listOf(p, CIMA), 0.05f, 0.5f)
        sombraDeTrazo(L, M, listOf(CIMA, V3(0f, GANCHO, CIMA.z)), 0.02f, 0.4f)
        sombraPlana(L, M, PERFIL.flatMap { (h, r) -> listOf(V3(-r, h, CIMA.z), V3(r, h, CIMA.z), V3(0f, h, CIMA.z - r), V3(0f, h, CIMA.z + r)) }, 0.5f)
        fogon(L, brasa)
        // El palo de atrás, la cadena y el gancho.
        palo(L, PIES[2], brasa, 0f)
        cadena(L)
        // El caldero.
        panza(L, panza, brasa)
        // El asa grande, del gancho a las dos asitas del borde.
        val asa = listOf(q(-0.3f, BOCA), q(-0.275f, 0.84f), q(-0.17f, 0.93f), q(0f, GANCHO), q(0.17f, 0.93f), q(0.275f, 0.84f), q(0.3f, BOCA))
        drawPath(curva(asa), L.metal(K.HIERRO, V3(0f, 0.6f, -0.8f), 0.4f), style = Stroke(0.022f * k, cap = StrokeCap.Round))
        for (x in listOf(-0.3f, 0.3f)) drawCircle(L.metal(K.HIERRO, V3(x, 0.3f, -0.9f)), 0.022f * k, q(x, BOCA - 0.01f), style = Stroke(0.55f))
        // Los dos palos de delante.
        palo(L, PIES[0], brasa, 1f)
        palo(L, PIES[1], brasa, -1f)
        // La atadura de la cima.
        val atadura = L.c(lerp(K.CUERO, C.PAJA_VIEJA, 0.3f), V3(0f, 0.5f, -0.9f))
        for (i in 0 until 4) drawLine(atadura, M.q(CIMA + V3(-0.05f, -0.03f + 0.025f * i, -0.02f)), M.q(CIMA + V3(0.05f, -0.015f + 0.025f * i, -0.02f)), 0.6f, StrokeCap.Round)
        // De noche, la luz de las brasas en lo de alrededor.
        if (brasa > 0.01f) resplandor(M.q(0f, 0.12f, 0f), 0.85f * k, 0.75f * brasa, C.LUMBRE)
        nieveEncima(L, q(-0.12f, BOCA + 0.01f), 0.12f * k, 0.03f * k)
    }

    /** El fogón: el corro de piedras, la ceniza y los tizones; de noche, las brasas. */
    private fun DrawScope.fogon(L: LuzObjGalia, brasa: Float) {
        val k = M.k
        val c = M.q(0f, 0f, 0f)
        val ceniza = L.c(K.CENIZA, V3(0f, 1f, -0.2f))
        drawOval(Brush.radialGradient(listOf(lerp(ceniza, K.NEGRO, 0.35f), ceniza, ceniza.a(0f)), c, 0.36f * k), Offset(c.x - 0.36f * k, c.y - 0.36f * k * M.ap), Size(0.72f * k, 0.72f * k * M.ap))
        // Los tizones, cruzados.
        val tizon = L.c(lerp(C.MADERA, K.NEGRO, 0.6f), V3(0f, 0.8f, -0.5f))
        drawLine(tizon, M.q(-0.17f, 0.02f, 0.04f), M.q(0.12f, 0.03f, -0.06f), 0.05f * k, StrokeCap.Round)
        drawLine(tizon, M.q(0.15f, 0.02f, 0.06f), M.q(-0.08f, 0.035f, -0.08f), 0.045f * k, StrokeCap.Round)
        if (brasa > 0.01f) {
            for ((x, z) in listOf(-0.08f to 0f, 0.02f to -0.03f, 0.1f to 0.02f, -0.02f to 0.05f, 0.06f to -0.07f, -0.13f to -0.04f)) {
                val p = M.q(x, 0.035f, z)
                drawCircle(C.BRASA.a(0.4f * brasa), 0.04f * k, p)
                drawCircle(lerp(C.BRASA, C.LUMBRE, 0.6f).a(0.9f * brasa), 0.017f * k, p)
            }
        } else {
            for ((x, z) in listOf(-0.06f to 0f, 0.05f to -0.02f, 0.0f to 0.05f)) drawCircle(K.NEGRO.a(0.6f), 0.022f * k, M.q(x, 0.03f, z))
        }
        // Las piedras del corro, de atrás adelante.
        val piedras = (0 until 9).map { i -> val ang = 2f * PI_F * (i + 0.3f) / 9; V3(0.37f * sin(ang), 0f, -0.37f * cos(ang)) }.sortedByDescending { it.z }
        for (p in piedras) {
            val centro = M.q(p.x, 0.035f, p.z); val rx = 0.075f * k; val ry = 0.05f * k
            val piedra = if ((p.x * 10f).toInt() % 2 == 0) lerp(C.PIEDRA, C.ROCA, 0.3f) else lerp(C.PIEDRA, C.ROCA, 0.6f)
            drawOval(Brush.verticalGradient(listOf(L.c(piedra, V3(0f, 1f, -0.3f)), L.c(piedra, V3(0f, 0.1f, -1f)), L.c(piedra, V3(0f, -0.5f, -0.8f))), centro.y - ry, centro.y + ry), Offset(centro.x - rx, centro.y - ry), Size(rx * 2f, ry * 2f))
            if (brasa > 0.01f && p.z > -0.1f) drawOval(C.LUMBRE.a(0.35f * brasa), Offset(centro.x - rx * 0.8f, centro.y), Size(rx * 1.6f, ry * 0.8f))
        }
        nieveEncima(L, c, 0.4f * k, 0.12f * k)
    }

    /** Un palo del trípode, del [pie] a un poco más arriba de la cima; [dentro] dice de qué lado le dan las brasas. */
    private fun DrawScope.palo(L: LuzObjGalia, pie: V3, brasa: Float, dentro: Float) {
        val k = M.k
        val punta = CIMA + (CIMA - pie) * 0.11f
        val a = M.q(pie); val b = M.q(punta)
        tubo(L, listOf(a, (a + b) / 2f, b), listOf(0.03f * k, 0.026f * k, 0.022f * k), hondo = 0.2f) { PALO }
        // El nudo de la corteza y la punta cortada.
        drawCircle(L.c(lerp(PALO, K.NEGRO, 0.3f), V3(0f, 0.2f, -1f)), 0.012f * k, a + (b - a) * 0.38f)
        drawCircle(L.c(lerp(PALO, C.PAJA, 0.4f), V3(0f, 1f, -0.3f)), 0.02f * k, b)
        if (brasa > 0.01f && dentro != 0f) {
            val d = b - a; val l = d.getDistance().coerceAtLeast(0.01f); val p = Offset(-d.y / l, d.x / l) * (0.012f * k * dentro)
            drawLine(lerp(C.BRASA, C.LUMBRE, 0.5f).a(0.4f * brasa), a + p, a + d * 0.4f + p, 0.7f, StrokeCap.Round)
        }
    }

    /** La cadena, de la cima al gancho en S, en eslabones de frente y de canto. */
    private fun DrawScope.cadena(L: LuzObjGalia) {
        val k = M.k
        val de = q(0f, CIMA.y - 0.03f); val hasta = q(0f, GANCHO + 0.06f)
        val n = 14
        for (i in 0 until n) {
            val c = de + (hasta - de) * ((i + 0.5f) / n); val alto = (hasta.y - de.y) / n
            if (i % 2 == 0) drawOval(L.metal(K.HIERRO, V3(0.3f, 0.4f, -0.9f), 1.2f), Offset(c.x - 0.012f * k, c.y - alto * 0.62f), Size(0.024f * k, alto * 1.24f), style = Stroke(0.5f))
            else drawLine(L.metal(K.HIERRO_CLARO, V3(0.5f, 0.3f, -0.8f), 1.2f), c - Offset(0f, alto * 0.55f), c + Offset(0f, alto * 0.55f), 0.6f, StrokeCap.Round)
        }
        val s = listOf(q(0f, GANCHO + 0.065f), q(0.02f, GANCHO + 0.05f), q(0.005f, GANCHO + 0.025f), q(-0.015f, GANCHO + 0.012f), q(0f, GANCHO))
        drawPath(curva(s), L.metal(K.HIERRO, V3(0.3f, 0.5f, -0.8f), 1.2f), style = Stroke(0.7f, cap = StrokeCap.Round))
    }

    /** La panza del caldero: la chapa con su luz, el fondo tiznado, las costuras remachadas, la pátina, el aro y lo de dentro. */
    private fun DrawScope.panza(L: LuzObjGalia, panza: List<Offset>, brasa: Float) {
        val k = M.k
        val forma = poligono(panza)
        val angulos = listOf(-1.35f, -0.7f, 0f, 0.7f, 1.35f)
        val izq = q(-0.318f, 0.6f); val der = q(0.318f, 0.6f)
        drawPath(forma, Brush.linearGradient(angulos.map { ang -> L.metal(K.BRONCE, V3(sin(ang), 0.12f, -cos(ang)), 0.9f) }, izq, der))
        clipPath(forma) {
            // El fondo, más oscuro y tiznado, y lo de abajo, sin luz.
            val fondo = enLaPanza(0.43f, 0f).y; val bajo = q(0f, 0.3f).y
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, L.c(lerp(K.BRONCE, K.NEGRO, 0.5f), V3(0f, -0.8f, -0.6f)).a(0.75f), K.NEGRO.a(0.8f)), enLaPanza(COSTURA, 0f).y, bajo + 1f),
                Offset(izq.x - 2f, enLaPanza(COSTURA, 0f).y), Size(der.x - izq.x + 4f, bajo - enLaPanza(COSTURA, 0f).y + 2f))
            // La pátina verde, en manchas, cerca de las costuras.
            for ((h, ang) in listOf(0.6f to -0.9f, 0.48f to 0.5f, 0.66f to 0.95f)) {
                val p = enLaPanza(h, ang)
                drawOval(L.c(K.BRONCE_VERDE, V3(sin(ang), 0f, -cos(ang))).a(0.45f), Offset(p.x - 0.05f * k, p.y - 0.022f * k), Size(0.1f * k, 0.044f * k))
            }
            // De noche, la luz de las brasas en la panza, desde abajo.
            if (brasa > 0.01f) drawRect(Brush.verticalGradient(listOf(Color.Transparent, C.LUMBRE.a(0.55f * brasa)), fondo - 4f, bajo + 1f), Offset(izq.x - 2f, fondo - 4f), Size(der.x - izq.x + 4f, bajo - fondo + 6f))
        }
        // La costura de alrededor y las de arriba abajo, con sus remaches (un punto de luz y su sombra).
        val costura = (0..12).map { i -> enLaPanza(COSTURA, -1.45f + 2.9f * i / 12f) }
        val linea = L.c(lerp(K.BRONCE, K.NEGRO, 0.45f), V3(0f, 0.2f, -1f))
        drawPath(curva(costura), linea, style = Stroke(0.55f))
        val luz = L.metal(lerp(K.BRONCE, K.ORO, 0.5f), V3(0f, 0.7f, -0.7f), 1.4f)
        for (i in 0..12) { val p = costura[i]; drawCircle(linea, 0.0075f * k, p + Offset(0.2f, 0.35f)); drawCircle(luz, 0.0055f * k, p + Offset(-0.1f, -0.15f)) }
        for (ang in listOf(-0.95f, 0.1f, 1.05f)) {
            val baja = (0..5).map { j -> enLaPanza(BOCA - 0.03f - (BOCA - 0.03f - COSTURA) * j / 5f, ang) }
            drawPath(curva(baja), linea, style = Stroke(0.45f))
            for (p in baja.drop(1).dropLast(1)) { drawCircle(linea, 0.0065f * k, p + Offset(0.2f, 0.3f)); drawCircle(luz, 0.0048f * k, p + Offset(-0.1f, -0.12f)) }
        }
        // La boca: lo de dentro (la pared de atrás, con algo de luz; la de delante, oscura) y el aro de hierro.
        val boca = (0 until 24).map { i -> val ang = 2f * PI_F * i / 24; q(0.274f * sin(ang), BOCA, CIMA.z - 0.274f * cos(ang)) }
        val atras = q(0f, BOCA, CIMA.z + 0.274f); val delante = q(0f, BOCA, CIMA.z - 0.274f)
        drawPath(poligono(boca), Brush.verticalGradient(listOf(L.c(lerp(K.BRONCE, K.NEGRO, 0.3f), V3(0f, 0.3f, -1f)), lerp(L.c(K.BRONCE_VERDE, V3(0f, 0f, 1f)), K.NEGRO, 0.6f)), atras.y, delante.y))
        val aro = (0..24).map { i -> val ang = 2f * PI_F * i / 24; q(0.29f * sin(ang), BOCA, CIMA.z - 0.29f * cos(ang)) }
        drawPath(curva(aro), L.metal(K.HIERRO, V3(0f, 0.8f, -0.6f), 1.2f), style = Stroke(0.03f * k))
        drawPath(curva((aro.subList(19, 25) + aro.subList(1, 6)).map { it + Offset(0f, 0.4f) }), L.metal(K.HIERRO_CLARO, V3(0f, 0.5f, -0.9f), 1.5f).a(0.7f), style = Stroke(0.45f))
    }
}
