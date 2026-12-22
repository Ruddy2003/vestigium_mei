package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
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

    /**
     * Dónde está el crucero: alto y a más de un kilómetro, sobre el mar y el barrio, con la proa hacia la izquierda y hacia quien
     * mira. Coge la mitad del cielo y baja hacia el fondo, al revés que la viga del pórtico, que le queda delante.
     */
    private val CRUCERO = Marco(V3(312f, 298f, 1150f), 235f)
    private const val LARGO_CRUCERO = 900f
    private val ARO_CRUCERO = Aro(10f, -2f, 104f, 84f, 74f)

    /**
     * El crucero, visto desde abajo y de tres cuartos: el bloque largo con el anillo ceñido por la mitad y el puente escalonado.
     * De día es puro aire: el color del cielo de ese día, con el lomo aclarado y la panza en sombra, sin un solo borde duro; con
     * el cielo cerrado, una silueta algo más oscura que las nubes. De noche, una masa negra que tapa las estrellas, con sus luces.
     */
    fun DrawScope.crucero(v: VistaFrente, m: Marco = CRUCERO, aire: Float = 0.62f) {
        val l = LARGO_CRUCERO / 2f; val de_noche = v.noche > 0.3f
        val cielo = lerp(v.l.medio, v.l.alto, 0.4f); val cerrado = ((v.l.nublado - 0.25f) / 0.4f).coerceIn(0f, 1f)
        val honda = v.l.tono(lerp(C.SOMBRA, C.HIERRO_CLARO, 0.55f)); val clara = v.l.tono(lerp(C.HUESO, Color.White, 0.3f)); val k = 1f - 0.5f * (aire - 0.62f).coerceIn(0f, 1f)
        val lomo = lerp(lerp(cielo, clara, 0.5f * k), lerp(cielo, honda, 0.16f), cerrado); val costado = lerp(cielo, honda, (0.3f + 0.06f * cerrado) * k); val panza = lerp(cielo, honda, (0.62f - 0.02f * cerrado) * k)
        val chapa = lerp(C.CHAPA, C.HIERRO, 0.55f)
        fun tono(c: Color, n: V3, en: V3): Color {
            val dia = if (n.y >= 0f) lerp(costado, lomo, (n.y / 0.6f).coerceIn(0f, 1f)) else lerp(costado, panza, (-n.y / 0.6f).coerceIn(0f, 1f))
            return if (v.noche < 0.02f) dia else lerp(dia, v.cara(c, n, en, aire * 0.28f), v.noche)
        }
        fun bloque(a: Corte, b: Corte) = prisma(v, m, a, b, aire, cara = ::tono) { if (it in 3..5) lerp(chapa, C.HIERRO_CLARO, 0.5f) else chapa }
        medioAro(v, m, ARO_CRUCERO, false, lerp(chapa, C.HIERRO_CLARO, 0.35f), aire, ::tono)
        // De la popa, lejos, a la proa, cerca: los motores, el cuerpo, la cabeza; y el puente en dos escalones, encima.
        bloque(Corte(-l, 40f, -30f, 28f), Corte(-l + 36f, 58f, -46f, 42f)); bloque(Corte(-l + 36f, 58f, -46f, 42f), Corte(-l + 170f, 58f, -46f, 42f)); bloque(Corte(-l + 170f, 48f, -38f, 34f), Corte(l - 190f, 50f, -40f, 34f))
        bloque(Corte(-236f, 26f, 32f, 60f), Corte(-64f, 26f, 32f, 58f)); bloque(Corte(-206f, 16f, 58f, 80f), Corte(-122f, 16f, 58f, 78f)); bloque(Corte(80f, 22f, 33f, 48f), Corte(210f, 22f, 33f, 46f))
        medioAro(v, m, ARO_CRUCERO, true, lerp(chapa, C.HIERRO_CLARO, 0.35f), aire, ::tono)
        bloque(Corte(l - 190f, 60f, -50f, 38f), Corte(l - 60f, 57f, -48f, 34f)); bloque(Corte(l - 60f, 57f, -48f, 34f), Corte(l, 34f, -30f, 10f))
        // La panza: los hangares, en hondo; y las filas de luces del costado, que de día son apenas unas rayas.
        val lado = if (CamaraFrente.seVe(m.q(0f, 50f, 0f), m.lado)) 1f else -1f; val hondo = lerp(panza, honda, 0.4f)
        for (h in listOf(-250f, -170f, 90f, 170f)) drawPath(poligono(p(m.q(h, -20f, -40.6f)), p(m.q(h + 54f, -20f, -40.6f)), p(m.q(h + 54f, 20f, -40.6f)), p(m.q(h, 20f, -40.6f))), hondo.copy(alpha = 0.8f * (1f - 0.5f * v.noche)))
        val az = Azar(Semilla.de("frente", "crucero")); val luz = if (de_noche) C.VENTANA.copy(alpha = 0.9f * v.noche) else hondo.copy(alpha = 0.55f)
        for (y in listOf(0.64f, 0.46f)) for (i in 0 until 36) if (az.entero(10) > 3) {
            val t = -l + 176f + 14.8f * i; if (t > ARO_CRUCERO.t - 44f && t < ARO_CRUCERO.t + 40f) continue
            drawLine(luz, costado(m, t, 49f, -39f, 34f, y, lado), costado(m, t + 7f, 49f, -39f, 34f, y, lado), 0.9f)
        }
        if (de_noche) {
            for (i in 0..4) if (az.entero(4) > 0) drawLine(luz, costado(m, -200f + 26f * i, 26f, 32f, 59f, 0.55f, lado), costado(m, -188f + 26f * i, 26f, 32f, 59f, 0.55f, lado), 0.9f)
            for (g in 0 until 12) { val a = Math.PI * 2 * g / 12; val q = p(m.q(ARO_CRUCERO.t + ARO_CRUCERO.ancho / 2f, (ARO_CRUCERO.fuera * kotlin.math.cos(a)).toFloat(), ARO_CRUCERO.h + (ARO_CRUCERO.fuera * kotlin.math.sin(a)).toFloat())); mancha(q, 3f, 3f, C.AMBAR, 0.5f * v.noche); drawCircle(C.VENTANA, 0.6f, q) }
            val proa = p(m.q(l, 0f, -10f)); mancha(proa, 7f, 7f, C.PILOTO_ROJO, 0.6f * v.noche); drawCircle(C.PILOTO_ROJO, 1.3f, proa)
            val bajo = p(m.q(-20f, 0f, -44f)); mancha(bajo, 60f * m.e, 7f, C.VIDRIO, 0.3f * v.noche)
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

    private val ARO_CARGUERO = Aro(-3.6f, 3f, 5.7f, 4.7f, 2f)

    /**
     * Un carguero de mineral, el primo pobre de las patrulleras: el mismo bloque de ocho caras, romo, con el morro caído, un aro
     * flaco que lo ciñe detrás de las tolvas, el puente alto en la popa y las toberas.
     */
    fun DrawScope.carguero(v: VistaFrente, m: Marco, lejos: Float) {
        val roja = lerp(lerp(C.LADRILLO_HONDO, C.CHAPA, 0.42f), C.HUESO_VIEJO, 0.12f); val aro = lerp(C.CHAPA, C.HIERRO, 0.35f); val puente = lerp(C.HUESO_VIEJO, C.CHAPA, 0.2f)
        fun casco(i: Int) = if (i in 3..5) lerp(roja, C.HIERRO, 0.5f) else roja
        medioAro(v, m, ARO_CARGUERO, false, aro, lejos)
        prisma(v, m, Corte(-16.6f, 1.8f, 1.2f, 4.2f), Corte(-14.6f, 2.2f, 1f, 4.6f), lejos) { lerp(C.HIERRO, C.OXIDO_HONDO, 0.3f) }
        prisma(v, m, Corte(-14.6f, 3.3f, 0f, 5.6f), Corte(10.6f, 3.2f, 0f, 5.2f), lejos) { casco(it) }
        prisma(v, m, Corte(-14f, 2.4f, 5.4f, 9.2f), Corte(-8.2f, 2.4f, 5.4f, 8.8f), lejos) { puente }
        prisma(v, m, Corte(-13f, 1.5f, 9f, 11f), Corte(-10.2f, 1.5f, 9f, 10.8f), lejos) { puente }
        for (k in 0..1) prisma(v, m, Corte(-0.8f + 5.4f * k, 2.5f, 5f, 7f), Corte(3.6f + 5.4f * k, 2.5f, 5f, 6.8f), lejos) { lerp(C.ESCORIA, C.HIERRO, 0.35f) }
        prisma(v, m, Corte(10.6f, 3.2f, 0f, 5.2f), Corte(15.4f, 1.9f, 0.4f, 3f), lejos) { casco(it) }
        medioAro(v, m, ARO_CARGUERO, true, aro, lejos)
        val lado = if (CamaraFrente.seVe(m.q(0f, 3f, 0f), m.lado)) 1f else -1f; val de_noche = v.noche > 0.3f
        drawLine(if (de_noche) C.VENTANA else v.l.tono(C.TINTA, lejos), costado(m, -13.2f, 2.4f, 5.4f, 9.2f, 0.62f, lado), costado(m, -8.8f, 2.4f, 5.4f, 9f, 0.62f, lado), 1.1f)
        if (de_noche) mancha(p(m.q(-11f, 0f, 8f)), 6f, 5f, C.AMBAR, 0.5f * v.noche)
    }

    fun DrawScope.estelaDeMotor(v: VistaFrente, desde: Offset, hasta: Offset, color: Color) {
        for (i in 0..6) { val t = i / 6f; mancha(desde + (hasta - desde) * t, 2f + 5f * t, 1.4f + 3.6f * t, color, 0.55f * (1f - t)) }
        if (v.noche > 0.3f) drawCircle(C.VENTANA, 1.2f, desde)
    }
}
