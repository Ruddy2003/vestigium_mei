package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.humo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * La cabaña de la escuela, a la derecha, cortada por el borde: un techo de paja a cuatro aguas que baja casi hasta el
 * suelo, la pared baja de zarzo y barro con la puerta en sombra, y el hueco del humo con su hilo (el que Segomaros ve
 * desde arriba; sigue toda la guerra). Está a unos 10 m, con el suelo 2 m más bajo: un metro mide unos 30 puntos. Se ve
 * de tres cuartos: la cara de la puerta mira a quien mira y a la izquierda; el lado largo se va hacia la derecha.
 */
internal object CabanaGalia {
    private val C = ColorGalia

    // Los puntos del lienzo: la punta del techo, los aleros y el pie de las paredes.
    private val PUNTA = Offset(326f, 142f)
    private val ALERO_IZQ = Offset(294f, 205f)
    private val ALERO_ESQ = Offset(350f, 212f)
    private val ALERO_FIN = Offset(396f, 204f)
    private val CUMBRE_FIN = Offset(396f, 137f)
    private val PIE_IZQ = Offset(300f, 229f)
    private val PIE_ESQ = Offset(346f, 235f)
    private val PIE_FIN = Offset(396f, 228f)
    /** La puerta, en la pared de delante. */
    private val PUERTA = listOf(Offset(314f, 209.5f), Offset(329f, 211.3f), Offset(329f, 233.2f), Offset(314f, 231.4f))
    /** El hueco del humo, junto a la punta. */
    val HUMERO = Offset(330f, 146f)

    private val N_FRENTE = V3(-0.45f, 0.6f, -0.66f)
    private val N_LADO = V3(0.55f, 0.6f, -0.58f)
    private val N_PARED = V3(-0.45f, 0f, -0.89f)
    private val N_PARED_LADO = V3(0.55f, 0f, -0.83f)

    fun DrawScope.cabana(v: VistaGalia) {
        val nevado = v.nieve > 0.02f
        // Las paredes, bajo los aleros.
        val pared = poligono(Offset(ALERO_IZQ.x + 4f, ALERO_IZQ.y), Offset(ALERO_ESQ.x - 2f, ALERO_ESQ.y), PIE_ESQ, PIE_IZQ)
        drawPath(pared, v.cara(C.ZARZO, N_PARED))
        val paredLado = poligono(Offset(ALERO_ESQ.x - 2f, ALERO_ESQ.y), ALERO_FIN, PIE_FIN, PIE_ESQ)
        drawPath(paredLado, v.cara(C.ZARZO, N_PARED_LADO))
        // La sombra del alero sobre las paredes (la paja vuela un palmo).
        val bajoAlero = lerp(v.cara(C.ZARZO, N_PARED), v.cara(C.ZARZO, V3(0f, -1f, -0.3f)), 0.7f)
        drawPath(poligono(Offset(ALERO_IZQ.x + 4f, ALERO_IZQ.y), Offset(ALERO_ESQ.x - 2f, ALERO_ESQ.y), Offset(ALERO_ESQ.x - 2f, ALERO_ESQ.y + 6f), Offset(ALERO_IZQ.x + 4f, ALERO_IZQ.y + 5f)), bajoAlero)
        drawPath(poligono(Offset(ALERO_ESQ.x - 2f, ALERO_ESQ.y), ALERO_FIN, ALERO_FIN + Offset(0f, 7f), Offset(ALERO_ESQ.x - 2f, ALERO_ESQ.y + 7f)), lerp(bajoAlero, Color(0xFF231C18), 0.25f))
        // La puerta: el vano hondo, cálido de la lumbre de dentro, con su jamba de madera.
        val jamba = v.cara(C.MADERA, N_PARED)
        val cerrada = EscenaGalia.cabanaCerrada(v.m)
        drawPath(poligono(PUERTA.map { it + Offset(-1.2f, -1f) }), jamba)
        if (cerrada) {
            // El día de luto, la puerta de tablas cerrada.
            drawPath(poligono(PUERTA), v.cara(lerp(C.MADERA, C.ROCA, 0.2f), N_PARED))
            for (k in 1..3) { val s = k / 4f; drawLine(lerp(jamba, Color(0xFF221A14), 0.45f), PUERTA[0] + (PUERTA[1] - PUERTA[0]) * s, PUERTA[3] + (PUERTA[2] - PUERTA[3]) * s, 0.5f) }
        } else {
            val hondo = v.alumbrado(lerp(v.cara(C.MADERA, V3(0f, -0.5f, -0.8f)), Color(0xFF261C16), 0.5f), C.ZARZO, 0.95f * v.lumbres)
            drawPath(poligono(PUERTA), hondo)
            if (v.lumbres > 0.02f) drawPath(poligono(PUERTA[3], PUERTA[2], PUERTA[2] + Offset(0f, -8f), PUERTA[3] + Offset(0f, -8f)),
                Brush.verticalGradient(listOf(Color.Transparent, C.LUMBRE.copy(alpha = 0.7f * v.lumbres)), PUERTA[3].y - 8f, PUERTA[3].y))
        }
        // El techo: la cara de delante y el lado largo, con las pasadas de la paja y el grueso del alero.
        val frente = poligono(PUNTA, ALERO_IZQ, ALERO_ESQ)
        val lado = poligono(PUNTA, ALERO_ESQ, ALERO_FIN, CUMBRE_FIN)
        val paja = if (nevado) lerp(C.PAJA, C.NIEVE, 0.85f * v.nieve) else C.PAJA
        drawPath(frente, Brush.verticalGradient(listOf(v.cara(lerp(paja, C.PAJA_VIEJA, 0.3f), N_FRENTE), v.cara(paja, N_FRENTE)), PUNTA.y, ALERO_ESQ.y))
        drawPath(lado, Brush.verticalGradient(listOf(v.cara(lerp(paja, C.PAJA_VIEJA, 0.3f), N_LADO), v.cara(paja, N_LADO)), PUNTA.y, ALERO_ESQ.y))
        val az = Azar(Semilla.de("galia", "paja"))
        val pasada = v.cara(C.PAJA_VIEJA, V3(0f, 0.2f, -1f)).copy(alpha = 0.5f)
        clipPath(frente) { repeat(18) { val x = az.entre(296f, 350f); drawLine(pasada, Offset(x, az.entre(150f, 200f)), Offset(x + (x - PUNTA.x) * 0.15f, 214f), 0.6f) } }
        clipPath(lado) { repeat(22) { val x = az.entre(330f, 396f); drawLine(pasada, Offset(x, az.entre(140f, 200f)), Offset(x + (x - PUNTA.x) * 0.08f, 214f), 0.6f) } }
        // El canto de la paja en los aleros (lo cortado, más oscuro).
        val canto = v.cara(C.PAJA_VIEJA, V3(0f, -0.3f, -0.95f))
        drawLine(canto, ALERO_IZQ, ALERO_ESQ, 2.6f, StrokeCap.Round)
        drawLine(lerp(canto, Color(0xFF2A2018), 0.2f), ALERO_ESQ, ALERO_FIN, 2.6f, StrokeCap.Round)
        // La arista entre las dos caras, con un filo de luz del lado del sol.
        drawLine(v.cara(C.PAJA, V3(0.05f, 0.9f, -0.4f)), PUNTA, ALERO_ESQ, 1.2f, StrokeCap.Round)
        drawLine(v.cara(C.PAJA_VIEJA, V3(0f, 1f, 0f)), PUNTA, CUMBRE_FIN, 2.4f, StrokeCap.Round)
        // El hueco del humo, oscuro y, de noche, con la brasa dentro.
        drawPath(poligono(HUMERO + Offset(-3f, 1f), HUMERO + Offset(3f, 0f), HUMERO + Offset(2.5f, 3.5f), HUMERO + Offset(-2.5f, 4f)), v.alumbrado(Color(0xFF2A201A), C.PAJA, if (cerrada) 0f else 0.6f * v.lumbres))
    }

    /** La sombra de la cabaña en el suelo del claro (va dentro de la capa del claro). */
    fun DrawScope.sombra(v: VistaGalia, c: Color) {
        if (v.sol.luna) return
        val pies = listOf(PIE_IZQ, PIE_ESQ, PIE_FIN, PIE_FIN + Offset(0f, -10f))
        val altos = listOf(PUNTA to 88f, ALERO_IZQ to 24f, ALERO_ESQ to 24f, ALERO_FIN to 24f, CUMBRE_FIN to 90f)
        val caidas = altos.map { (q, h) -> v.sombraDe(Offset(q.x, q.y + h), h) }
        drawPath(poligono(envolvente(pies + caidas)), c)
    }

    /**
     * El hilo de humo del hueco, que sube despacio (tumbado con viento); corto, para no entrar en la zona de los astros. El
     * día de luto no hay humo.
     */
    fun DrawScope.humea(v: VistaGalia, reloj: Float) {
        if (v.clima == Clima.NIEBLA && v.noche > 0.5f) return
        if (EscenaGalia.cabanaCerrada(v.m)) return
        humo(v.l, HUMERO, 28f, 8f, reloj, v.viento, 0.15f, 0.05f, semilla = 7, bocanadas = 8, fuerza = 0.9f)
    }
}
