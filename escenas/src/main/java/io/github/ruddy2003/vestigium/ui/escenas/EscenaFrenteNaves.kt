package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.p
import io.github.ruddy2003.vestigium.ui.escenas.FormasFrente.Aro
import io.github.ruddy2003.vestigium.ui.escenas.FormasFrente.Corte
import io.github.ruddy2003.vestigium.ui.escenas.FormasFrente.Marco
import io.github.ruddy2003.vestigium.ui.escenas.FormasFrente.costado
import io.github.ruddy2003.vestigium.ui.escenas.FormasFrente.medioAro
import io.github.ruddy2003.vestigium.ui.escenas.FormasFrente.prisma
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * Las naves del Directorio, de forma propia: **un bloque largo ceñido por un anillo**, con el puente escalonado y las toberas
 * detrás. Las **patrulleras** cruzan el cielo según lo ocupado que esté el puerto; **el crucero de anillo** es la misma
 * familia, veinte veces más grande, y se queda colgado sobre el barrio de la fuga al golpe.
 */
internal object NavesFrente {
    private val C = ColorFrente

    // ---------------------------------------------------------------- El crucero

    /** Dónde está el crucero: alto y lejos, sobre el mar y el barrio, con la proa hacia la derecha y hacia quien mira. */
    private val CRUCERO = Marco(V3(140f, 272f, 1130f), 134f)
    private const val LARGO_CRUCERO = 600f
    private val ARO_CRUCERO = Aro(150f, 0f, 92f, 81f, 30f)

    /** El crucero, visto desde abajo: la panza en sombra con sus hangares, el costado aclarado por el aire y el anillo entero. */
    fun DrawScope.crucero(v: VistaFrente, m: Marco = CRUCERO, aire: Float = 0.62f) {
        val lejos = aire * (1f - 0.72f * v.noche)                                       // de noche es una silueta negra que tapa las estrellas
        val l = LARGO_CRUCERO / 2f
        val chapa = lerp(lerp(C.HUESO_VIEJO, C.CHAPA, 0.55f), C.HIERRO, 0.55f * v.noche)
        fun color(i: Int) = when (i) { 3, 4 -> lerp(chapa, C.HIERRO_CLARO, 0.6f); 5 -> lerp(chapa, C.HIERRO_CLARO, 0.45f); else -> chapa }
        medioAro(v, m, ARO_CRUCERO, false, lerp(chapa, C.HIERRO_CLARO, 0.35f), lejos)
        // De la popa a la proa: el bloque de motores, el cuerpo, la cabeza; y el puente escalonado encima.
        val piezas = listOf(Corte(-l, 40f, -30f, 26f) to Corte(-l + 120f, 40f, -30f, 28f), Corte(-l + 120f, 32f, -24f, 22f) to Corte(l - 110f, 32f, -24f, 22f), Corte(l - 110f, 38f, -30f, 20f) to Corte(l - 34f, 36f, -28f, 18f), Corte(l - 34f, 36f, -28f, 18f) to Corte(l, 22f, -16f, 8f))
        for ((a, b) in piezas.take(2)) prisma(v, m, a, b, lejos) { color(it) }
        prisma(v, m, Corte(-70f, 16f, 20f, 40f), Corte(40f, 16f, 20f, 36f), lejos) { lerp(color(it), C.HUESO, 0.2f) }
        for ((a, b) in piezas.drop(2)) prisma(v, m, a, b, lejos) { color(it) }
        // La panza: los hangares, en hondo, y la fila de luces del costado.
        val hondo = v.l.tono(C.HIERRO, lejos * 0.8f)
        for (k in 0..2) { val t = -120f + 74f * k; drawPath(poligono(p(m.q(t, -13f, -24.4f)), p(m.q(t + 48f, -13f, -24.4f)), p(m.q(t + 48f, 13f, -24.4f)), p(m.q(t, 13f, -24.4f))), hondo.copy(alpha = 0.7f)) }
        val az = Azar(Semilla.de("frente", "crucero")); val de_noche = v.noche > 0.3f
        val luz = if (de_noche) C.VENTANA else lerp(v.l.tono(C.HIERRO, lejos), hondo, 0.4f)
        for (y in listOf(0.62f, 0.42f)) for (k in 0 until 26) if (az.entero(10) > 3) {
            val t = -l + 132f + 13.4f * k; val a = costado(m, t, 32f, -24f, 22f, y, 1f); val b = costado(m, t + 6f, 32f, -24f, 22f, y, 1f)
            drawLine(luz.copy(alpha = if (de_noche) 0.9f * v.noche else 0.55f), a, b, 0.9f)
        }
        medioAro(v, m, ARO_CRUCERO, true, lerp(chapa, C.HIERRO_CLARO, 0.35f), lejos)
        if (de_noche) {
            for (g in 0 until 10) { val a = Math.PI * 2 * g / 10; val q = p(m.q(ARO_CRUCERO.t + 15f, (ARO_CRUCERO.fuera * kotlin.math.cos(a)).toFloat(), (ARO_CRUCERO.fuera * kotlin.math.sin(a)).toFloat())); mancha(q, 3f, 3f, C.AMBAR, 0.5f * v.noche); drawCircle(C.VENTANA, 0.6f, q) }
            val proa = p(m.q(l, 0f, -4f)); mancha(proa, 7f, 7f, C.PILOTO_ROJO, 0.6f * v.noche); drawCircle(C.PILOTO_ROJO, 1.3f, proa)
            val panza = p(m.q(-20f, 0f, -26f)); mancha(panza, 60f * m.e, 7f, C.VIDRIO, 0.3f * v.noche)
        }
    }

    // ---------------------------------------------------------------- Las patrulleras

    private val ARO = Aro(3.4f, 0f, 5f, 4.1f, 2f)

    /** Una patrullera en el aire: [m] dice dónde y con qué rumbo. Con [detalle], las que están cerca enseñan ventanas y juntas. */
    fun DrawScope.patrullera(v: VistaFrente, m: Marco, lejos: Float, detalle: Boolean = false) {
        val chapa = lerp(C.CHAPA, C.HIERRO_CLARO, 0.35f)
        fun color(i: Int) = if (i in 3..5) lerp(chapa, C.HIERRO, 0.45f) else chapa
        medioAro(v, m, ARO, false, lerp(chapa, C.HIERRO, 0.4f), lejos)
        prisma(v, m, Corte(-13f, 1.6f, -1.3f, 1.1f), Corte(-11.6f, 1.6f, -1.3f, 1.1f), lejos) { lerp(C.HIERRO, C.OXIDO_HONDO, 0.3f) }
        prisma(v, m, Corte(-11.6f, 2.7f, -2.1f, 2f), Corte(9.4f, 2.5f, -1.9f, 1.7f), lejos) { color(it) }
        prisma(v, m, Corte(-7f, 1.7f, 1.9f, 3.6f), Corte(0.4f, 1.7f, 1.8f, 3.4f), lejos) { lerp(chapa, C.HUESO, 0.25f) }
        prisma(v, m, Corte(9.4f, 2.5f, -1.9f, 1.7f), Corte(12.6f, 1.5f, -1.3f, 0.5f), lejos) { color(it) }
        if (detalle) {
            val lado = if (CamaraFrente.seVe(m.q(0f, 2.6f, 0f), m.lado)) 1f else -1f
            val luz = if (v.noche > 0.3f) C.VENTANA else v.l.tono(C.TINTA, lejos)
            for (k in 0..6) { val t = -9f + 2.4f * k; drawLine(luz, costado(m, t, 2.6f, -2f, 1.9f, 0.62f, lado), costado(m, t + 1.2f, 2.6f, -2f, 1.9f, 0.62f, lado), 0.9f) }
            for (k in 0..2) { val t = -5.6f + 2f * k; drawLine(if (v.noche > 0.3f) C.AMBAR else luz, costado(m, t, 1.7f, 1.9f, 3.6f, 0.55f, lado), costado(m, t + 1f, 1.7f, 1.9f, 3.6f, 0.55f, lado), 1.1f) }
        }
        medioAro(v, m, ARO, true, lerp(chapa, C.HIERRO, 0.4f), lejos)
        if (v.noche > 0.2f) {
            val k = CamaraFrente.k(m.q(0f, 0f, 0f).z) * m.e; val o = p(m.q(ARO.t, 0f, 0f))
            // «La luz de su anillo cruza el techo»: el anillo encendido, ámbar.
            mancha(o, 7f * k + 2f, 7f * k + 2f, C.AMBAR, 0.3f * v.noche)
            for (g in 0 until 6) { val a = Math.PI * 2 * g / 6; val q = p(m.q(ARO.t + 1f, (ARO.fuera * kotlin.math.cos(a)).toFloat(), (ARO.fuera * kotlin.math.sin(a)).toFloat())); drawCircle(C.AMBAR, maxOf(0.45f, 0.3f * k), q, alpha = 0.85f * v.noche) }
            drawCircle(C.PILOTO_ROJO, maxOf(0.7f, 0.4f * k), p(m.q(12.6f, 0f, -0.4f)), alpha = v.noche)
        }
    }

    /** Las patrulleras de hoy: cuántas, según lo ocupado que está el puerto, siempre lejos y arriba. Con el crucero, a sus lados. */
    fun DrawScope.patrulleras(v: VistaFrente) {
        if (EscenaFrente.Senal.FORMACION in v.senales) return                          // hoy van en formación
        val az = v.m.azar("patrulleras"); val puestos = if (v.crucero) listOf(RONDA[0], RONDA[3]) else RONDA
        for ((i, s) in puestos.take(v.patrulleras).withIndex()) { val corre = (az.entero(200) - 100) / 100f; patrullera(v, Marco(s.first + V3(14f * corre, 5f * corre, 0f), s.second), 0.42f, detalle = i == 0) }
    }

    /** Los puestos de la ronda (el sitio y el rumbo): el primero, el de siempre, sobre el mar; los demás se suman con la ocupación. */
    private val RONDA = listOf(V3(-80f, 116f, 400f) to 112f, V3(116f, 118f, 420f) to -64f, V3(16f, 172f, 520f) to 118f, V3(224f, 122f, 520f) to -112f)

    // ---------------------------------------------------------------- Los cargueros

    /** Un carguero de mineral: una barcaza de chapa roja con tres tolvas y la cabina atrás. */
    fun DrawScope.carguero(v: VistaFrente, m: Marco, lejos: Float) {
        val roja = lerp(C.LADRILLO_HONDO, C.HIERRO, 0.3f)
        prisma(v, m, Corte(-15f, 4.4f, 0f, 5.4f), Corte(13f, 4.4f, 0f, 5f), lejos) { if (it in 3..5) lerp(roja, C.HIERRO, 0.4f) else roja }
        prisma(v, m, Corte(-14f, 3.4f, 5.2f, 10f), Corte(-8.6f, 3.4f, 5.2f, 9.6f), lejos) { C.HUESO_VIEJO }
        for (k in 0..2) prisma(v, m, Corte(-6.4f + 6.4f * k, 3.4f, 4.6f, 6.9f), Corte(-1f + 6.4f * k, 3.4f, 4.6f, 6.7f), lejos) { lerp(C.ESCORIA, C.OXIDO_HONDO, 0.3f) }
        if (v.noche > 0.3f) { val a = p(m.q(-11f, 3.5f, 8.2f)); mancha(a, 6f, 5f, C.AMBAR, 0.5f * v.noche); drawLine(C.VENTANA, p(m.q(-13f, 3.5f, 8f)), p(m.q(-9.4f, 3.5f, 8f)), 1.2f, StrokeCap.Butt) }
    }

    fun DrawScope.estelaDeMotor(v: VistaFrente, desde: Offset, hasta: Offset, color: Color) {
        for (i in 0..6) { val t = i / 6f; mancha(desde + (hasta - desde) * t, 2f + 5f * t, 1.4f + 3.6f * t, color, 0.55f * (1f - t)) }
        if (v.noche > 0.3f) drawCircle(C.VENTANA, 1.2f, desde)
    }
}
