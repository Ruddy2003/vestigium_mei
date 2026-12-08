package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.ACERA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.LINDE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_ARRIBA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_FRENTE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_TALLER
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.VALLA_ALTO
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.VALLA_X1
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.VALLA_Z
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.trazo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Foco
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.charcoDeLuz
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.haloDeBruma
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.reflejoMojado
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.hypot

/**
 * La valla de carteles del solar, al otro lado del cruce, casi de frente: tablones con **los carteles pegados unos encima de
 * otros**, cada uno un bloque de dos o tres tintas planas con su motivo (a la manera del cartel de 1900, sin copiar
 * ninguno: una bicicleta, una taza, un iris, una botella, una mujer de perfil sin rasgos), papel roto y tabla entre ellos;
 * delante, en su acera, **el farol de gas**, que de noche los alumbra. Es el bloque de color del cuadro.
 */
internal object VallaNouveau {
    private val C = ColorNouveau

    /** El farol de gas: (x, z) de su pie, en la acera de la valla. */
    val FAROL = Offset(14.3f, 13.55f)
    private const val FAROL_ALTO = 3.9f

    /** Un cartel: de [x0] a [x1] a lo largo de la valla, de [y0] a [y1] de alto, con su [motivo]. */
    private class Cartel(val x0: Float, val x1: Float, val y0: Float, val y1: Float, val motivo: Motivo)
    private enum class Motivo { BICICLETA, TAZA, IRIS, BOTELLA, PERFIL, TEATRO, VIEJO, LIRIOS }

    /** Los carteles, de atrás adelante (los de después se pegan encima). Con el arco `carteles` bajo, solo los primeros. */
    private val CARTELES = listOf(
        Cartel(9.1f, 10.6f, 0.9f, 3.1f, Motivo.TEATRO), Cartel(13.2f, 14.6f, 0.7f, 2.6f, Motivo.VIEJO),
        Cartel(10.4f, 11.9f, 0.5f, 2.6f, Motivo.TAZA), Cartel(15.9f, 17.5f, 0.8f, 3.3f, Motivo.PERFIL),
        Cartel(11.9f, 13.4f, 1.0f, 3.4f, Motivo.IRIS), Cartel(14.4f, 16.0f, 0.4f, 2.2f, Motivo.BICICLETA),
        Cartel(17.6f, 19.0f, 0.6f, 2.9f, Motivo.BOTELLA), Cartel(14.6f, 15.8f, 2.3f, 3.5f, Motivo.LIRIOS),
    )

    /** Cuánta luz de gas le llega al punto (x, y) de la valla, de 0 a 1. */
    private fun gasEn(v: MiradaNouveau, x: Float, y: Float): Float {
        if (v.gas <= 0.02f) return 0f
        val d = hypot(x - FAROL.x, (y - FAROL_ALTO) * 1.2f)
        return v.gas * (1f - ((d - 0.8f) / 4.2f).coerceIn(0f, 1f))
    }

    fun DrawScope.valla(v: MiradaNouveau) {
        val z = VALLA_Z; val lejos = CamaraNouveau.lejos(14f, z)
        val forma = trazo(V3(LINDE, ACERA, z), V3(VALLA_X1, ACERA, z), V3(VALLA_X1, VALLA_ALTO, z), V3(LINDE, VALLA_ALTO, z))
        // Los tablones: madera gris parda, con la luz de la hora (y el gas de noche, de cerca).
        val tabla = v.cara(C.TABLA, N_FRENTE, lejos, gasEn(v, 14f, 2f) * 0.6f)
        drawPath(forma, tabla)
        clipPath(forma) {
            var x = LINDE + 0.35f
            while (x < VALLA_X1) { drawLine(lerp(tabla, C.NOCHE, 0.3f).nv(0.5f), p(x, ACERA, z), p(x, VALLA_ALTO, z), 0.6f); x += 0.42f }
            val n = (4 + (v.carteles * 4.5f).toInt()).coerceIn(4, CARTELES.size)
            for (c in CARTELES.take(n)) cartel(v, c, z, lejos)
            // Lo de abajo de la valla, salpicado y en sombra.
            drawRect(Brush.verticalGradient(0f to Color.Transparent, 1f to lerp(tabla, C.NOCHE, 0.4f).nv(0.6f), startY = p(14f, 0.8f, z).y, endY = p(14f, ACERA, z).y), Offset(250f, p(14f, 0.8f, z).y), Size(140f, 12f))
        }
        // El canto de arriba: un listón con su filo de luz; el canto izquierdo, con la cerca vieja que sigue calle abajo.
        drawLine(v.cara(lerp(C.TABLA, Color.White, 0.2f), N_ARRIBA, lejos), p(LINDE - 0.05f, VALLA_ALTO, z), p(VALLA_X1, VALLA_ALTO, z), 1.4f)
        drawPath(trazo(V3(LINDE, ACERA, z), V3(LINDE, ACERA, z + 0.25f), V3(LINDE, VALLA_ALTO, z + 0.25f), V3(LINDE, VALLA_ALTO, z)), v.cara(C.TABLA, CamaraNouveau.N_ENFRENTE, lejos))
        if (v.nieve > 0.5f) drawLine(v.l.tono(C.NIEVE), p(LINDE, VALLA_ALTO + 0.06f, z), p(VALLA_X1, VALLA_ALTO + 0.06f, z), 1.8f, StrokeCap.Round)
    }

    /** Un cartel: el papel con su tinta de fondo, el motivo en dos o tres tintas y el renglón (manchas que no se leen). */
    private fun DrawScope.cartel(v: MiradaNouveau, c: Cartel, z: Float, lejos: Float) {
        val g = gasEn(v, (c.x0 + c.x1) / 2f, (c.y0 + c.y1) / 2f)
        fun t(col: Color) = v.cara(col, N_FRENTE, lejos, g)
        fun caja(x0: Float, x1: Float, y0: Float, y1: Float, col: Color) =
            drawPath(trazo(V3(x0, y0, z), V3(x1, y0, z), V3(x1, y1, z), V3(x0, y1, z)), t(col))
        fun dentro(fx0: Float, fx1: Float, fy0: Float, fy1: Float, col: Color) =
            caja(c.x0 + (c.x1 - c.x0) * fx0, c.x0 + (c.x1 - c.x0) * fx1, c.y0 + (c.y1 - c.y0) * fy0, c.y0 + (c.y1 - c.y0) * fy1, col)
        fun bola(fx: Float, fy: Float, r: Float, col: Color) {
            val q = p(c.x0 + (c.x1 - c.x0) * fx, c.y0 + (c.y1 - c.y0) * fy, z); val k = CamaraNouveau.k(c.x0, z)
            drawCircle(t(col), r * k, q)
        }
        fun renglon(fy: Float, col: Color) = dentro(0.12f, 0.88f, fy, fy + 0.05f, col)
        when (c.motivo) {
            Motivo.BICICLETA -> {
                dentro(0f, 1f, 0f, 1f, C.AMARILLO); dentro(0f, 1f, 0f, 0.22f, C.PRUSIA)
                bola(0.3f, 0.45f, 0.26f, C.PRUSIA); bola(0.3f, 0.45f, 0.17f, C.AMARILLO); bola(0.72f, 0.45f, 0.26f, C.PRUSIA); bola(0.72f, 0.45f, 0.17f, C.AMARILLO)
                renglon(0.86f, C.ROJO)
            }
            Motivo.TAZA -> {
                dentro(0f, 1f, 0f, 1f, C.ROJO); dentro(0.22f, 0.78f, 0.3f, 0.6f, C.PAPEL); dentro(0.3f, 0.7f, 0.26f, 0.32f, C.ORO)
                dentro(0f, 1f, 0f, 0.12f, C.ORO); renglon(0.82f, C.PAPEL)
            }
            Motivo.IRIS -> {
                dentro(0f, 1f, 0f, 1f, C.PAPEL); dentro(0.06f, 0.94f, 0.04f, 0.96f, lerp(C.PAPEL, C.ORO, 0.35f))
                dentro(0.46f, 0.54f, 0.12f, 0.62f, C.SALVIA_OSC); bola(0.5f, 0.68f, 0.22f, C.IRIS); bola(0.38f, 0.6f, 0.12f, C.MALVA); bola(0.62f, 0.6f, 0.12f, C.MALVA)
                renglon(0.86f, C.IRIS)
            }
            Motivo.BOTELLA -> {
                dentro(0f, 1f, 0f, 1f, C.SALVIA); dentro(0.36f, 0.64f, 0.12f, 0.6f, C.HIERRO_OSC); dentro(0.44f, 0.56f, 0.6f, 0.8f, C.HIERRO_OSC)
                dentro(0.36f, 0.64f, 0.3f, 0.42f, C.ROJO); renglon(0.88f, C.PAPEL)
            }
            Motivo.PERFIL -> {
                dentro(0f, 1f, 0f, 1f, C.MALVA); bola(0.5f, 0.62f, 0.42f, C.ORO_CLARO); bola(0.46f, 0.6f, 0.22f, C.PRUSIA)
                dentro(0f, 1f, 0f, 0.28f, C.IRIS); renglon(0.12f, C.ORO_CLARO)
            }
            Motivo.TEATRO -> {
                dentro(0f, 1f, 0f, 1f, C.PRUSIA); dentro(0.1f, 0.9f, 0.55f, 0.85f, C.ORO); renglon(0.3f, C.PAPEL); renglon(0.2f, C.PAPEL)
            }
            Motivo.VIEJO -> {
                dentro(0f, 1f, 0f, 1f, lerp(C.PAPEL, C.TABLA, 0.35f)); dentro(0f, 0.6f, 0.5f, 1f, lerp(C.ROJO, C.PAPEL, 0.5f)); renglon(0.3f, lerp(C.PRUSIA, C.PAPEL, 0.4f))
            }
            Motivo.LIRIOS -> {
                dentro(0f, 1f, 0f, 1f, C.ORO_CLARO); bola(0.5f, 0.5f, 0.22f, C.ROJO); dentro(0.47f, 0.53f, 0.05f, 0.4f, C.SALVIA_OSC)
            }
        }
        // El papel no está pegado del todo: un filo de sombra abajo y una esquina levantada, a veces.
        drawLine(lerp(t(C.TABLA), C.NOCHE, 0.4f).nv(0.5f), p(c.x0, c.y0, z), p(c.x1, c.y0, z), 0.8f)
    }

    // ---------------------------------------------------------------- El farol de gas

    /** El farol de gas: el pie de fundición verde, el poste fino y la linterna de vidrio; de noche, encendido. */
    fun DrawScope.farol(v: MiradaNouveau) {
        val x = FAROL.x; val z = FAROL.y; val k = CamaraNouveau.k(x, z); val lejos = CamaraNouveau.lejos(x, z)
        val hierro = v.cara(C.HIERRO_OSC, N_FRENTE, lejos, 0.6f * v.gas)
        val filo = v.cara(C.HIERRO, if (v.r.lat > 0f) N_TALLER else CamaraNouveau.N_ENFRENTE, lejos, 0.6f * v.gas)
        val pie = p(x, ACERA, z); val arriba = p(x, FAROL_ALTO - 0.55f, z)
        drawLine(hierro, pie, Offset(pie.x, pie.y - 0.9f * k), 0.32f * k)
        drawLine(hierro, pie, arriba, 0.13f * k)
        drawLine(filo.nv(0.7f), Offset(pie.x + 0.04f * k * v.r.lat, pie.y), Offset(arriba.x + 0.04f * k * v.r.lat, arriba.y), 0.05f * k)
        // La cruceta y la linterna: vidrio que de día copia el cielo y de noche da luz.
        drawLine(hierro, Offset(arriba.x - 0.28f * k, arriba.y + 0.05f * k), Offset(arriba.x + 0.28f * k, arriba.y + 0.05f * k), 0.06f * k)
        val l0 = p(x, FAROL_ALTO - 0.55f, z); val l1 = p(x, FAROL_ALTO - 0.05f, z)
        val vidrio = lerp(lerp(v.l.medio, v.l.bajo, 0.4f), C.GAS, v.gas)
        drawPath(androidx.compose.ui.graphics.Path().apply {
            moveTo(l0.x - 0.15f * k, l0.y); lineTo(l0.x + 0.15f * k, l0.y); lineTo(l1.x + 0.22f * k, l1.y); lineTo(l1.x - 0.22f * k, l1.y); close()
        }, vidrio)
        drawLine(hierro, Offset(l1.x - 0.26f * k, l1.y), Offset(l1.x + 0.26f * k, l1.y), 0.07f * k)
        drawLine(hierro, l1, Offset(l1.x, l1.y - 0.18f * k), 0.06f * k)
    }

    /**
     * La luz del farol de gas, de noche: el halo, el charco de luz en la acera y en el adoquín y **en los carteles** (que de
     * noche solo se ven a su luz), y con el suelo mojado su reflejo largo.
     */
    fun DrawScope.luzDelFarol(v: MiradaNouveau) {
        val g = v.gas; if (g <= 0.02f) return
        val x = FAROL.x; val z = FAROL.y; val k = CamaraNouveau.k(x, z)
        val cabeza = p(x, FAROL_ALTO - 0.3f, z)
        val foco = Foco(cabeza, C.GAS, 1f * g, 3.2f * k)
        charcoDeLuz(foco, p(x, ACERA, z), 3.4f * k, 1.1f * k, v.l.tono(C.LOSA), 1.2f)
        charcoDeLuz(foco, p(x - 0.5f, 0f, z - 2.5f), 4.2f * k, 1.5f * k, v.l.tono(C.ADOQUIN), 0.75f)
        charcoDeLuz(foco, p(x, 2.2f, VALLA_Z), 2.4f * k, 1.4f * k, v.l.tono(C.PAPEL), 0.45f)
        haloDeBruma(cabeza, (0.8f + 2.8f * v.niebla) * k, (0.8f + 2.8f * v.niebla) * k, C.GAS, g * (0.8f + 0.7f * v.niebla))
        drawCircle(lerp(C.GAS, Color.White, 0.5f).nv(g), 0.12f * k, cabeza)
        if (v.mojado > 0.1f) reflejoMojado(p(x, 0f, z - 0.6f), 70f, 0.5f * k, C.GAS, 0.6f * v.mojado * g, Azar(Semilla.de("nouveau", "reflejo farol")))
    }
}
