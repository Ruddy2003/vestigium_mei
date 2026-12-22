package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.p
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.trazo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Clima
import kotlin.math.cos
import kotlin.math.sin

/**
 * **La campana de vidrio** de los días de lluvia, tormenta o nieve: la cúpula de observación de una nave desguazada, con su
 * aro de hierro y sus pernos, que Tadeo pone encima de lo que no se puede mojar **[Diseño propio]**. Tapa el agua, no la
 * vista: el vidrio es claro, con su brillo, las gotas que escurren o la nieve posada en lo alto.
 */
internal object CampanaFrente {
    private val C = ColorFrente
    private val CENTRO = V3(1.92f, 0f, 6.6f)
    private const val RADIO = 0.58f
    private const val ALTURA = 0.94f
    private const val ARO = 0.06f

    /** El aro del pie, del ángulo [g0] al [g1] (0, a la derecha; 90, hacia aquí), a [y] metros del tablero. */
    private fun aro(y: Float, r: Float, g0: Float, g1: Float): List<Offset> = (0..24).map { val t = Math.toRadians((g0 + (g1 - g0) * it / 24f).toDouble()); p(CENTRO.x + r * cos(t).toFloat(), ObjetosFrente.ALTO + y, CENTRO.z - r * sin(t).toFloat()) }

    /** La cúpula: un tambor corto y media esfera. */
    private fun vidrio(): Path {
        val iz = p(CENTRO.x - RADIO, ObjetosFrente.ALTO + ARO, CENTRO.z); val de = p(CENTRO.x + RADIO, ObjetosFrente.ALTO + ARO, CENTRO.z); val y = p(CENTRO.x, ObjetosFrente.ALTO + ALTURA, CENTRO.z).y
        val abajo = aro(ARO, RADIO, 180f, 0f)
        return Path().apply { moveTo(iz.x, iz.y); val alto = iz.y - y
            cubicTo(iz.x - 0.4f, iz.y - alto * 0.72f, iz.x + (de.x - iz.x) * 0.2f, y, (iz.x + de.x) / 2f, y); cubicTo(de.x - (de.x - iz.x) * 0.2f, y, de.x + 0.4f, de.y - alto * 0.72f, de.x, de.y); for (q in abajo.reversed()) lineTo(q.x, q.y); close() }
    }

    /** Lo que queda detrás del objeto: la sombra del aro, su mitad de allá y el tinte del vidrio. */
    fun DrawScope.detras(L: LuzObjFrente) {
        val hierro = L.v.cara(lerp(C.HIERRO, C.CHAPA, 0.25f), FormasFrente.FRENTE, L.en, 0f)
        drawPath(poligono(aro(0f, RADIO + 0.07f, 0f, 360f)), C.TINTA.copy(alpha = 0.4f))
        drawPath(poligono(aro(0.01f, RADIO, 0f, 360f)), L.c(lerp(C.HIERRO, C.OXIDO_HONDO, 0.4f), LuzObjFrente.ARRIBA))
        trazo(aro(ARO, RADIO, 180f, 360f), hierro, 1.8f)
        val tinte = lerp(L.v.l.tono(C.VIDRIO), L.v.l.bajo, 0.4f); val a = p(CENTRO.x - RADIO, ObjetosFrente.ALTO, CENTRO.z); val b = p(CENTRO.x + RADIO, ObjetosFrente.ALTO, CENTRO.z)
        drawPath(vidrio(), Brush.horizontalGradient(0f to tinte.copy(alpha = 0.36f), 0.3f to tinte.copy(alpha = 0.12f), 0.75f to tinte.copy(alpha = 0.1f), 1f to tinte.copy(alpha = 0.32f), startX = a.x, endX = b.x))
    }

    /** Lo que queda delante: el filo y los brillos del vidrio, la mitad de acá del aro con sus pernos, y el agua o la nieve. */
    fun DrawScope.delante(L: LuzObjFrente) {
        val f = vidrio(); val luz = lerp(L.v.l.bajo, Color.White, 0.5f); val o = p(CENTRO.x, ObjetosFrente.ALTO + ALTURA, CENTRO.z); val iz = p(CENTRO.x - RADIO, ObjetosFrente.ALTO + ARO, CENTRO.z); val de = p(CENTRO.x + RADIO, ObjetosFrente.ALTO + ARO, CENTRO.z)
        drawPath(f, luz.copy(alpha = 0.62f), style = Stroke(0.9f))
        // Un brillo largo por la izquierda y otro corto por la derecha, que de noche toma el ámbar de la lámpara.
        val alto = iz.y - o.y
        drawPath(Path().apply { moveTo(iz.x + 4f, iz.y - alto * 0.2f); cubicTo(iz.x + 3f, iz.y - alto * 0.62f, iz.x + 8f, iz.y - alto * 0.84f, iz.x + 15f, iz.y - alto * 0.92f); cubicTo(iz.x + 10f, iz.y - alto * 0.8f, iz.x + 6.6f, iz.y - alto * 0.6f, iz.x + 6.6f, iz.y - alto * 0.2f); close() }, luz.copy(alpha = 0.5f))
        val calida = lerp(luz, C.VENTANA, 0.7f * L.lampara); drawPath(Path().apply { moveTo(de.x - 3.4f, de.y - alto * 0.3f); cubicTo(de.x - 3.2f, de.y - alto * 0.56f, de.x - 5.6f, de.y - alto * 0.74f, de.x - 9f, de.y - alto * 0.84f) }, calida.copy(alpha = 0.7f), style = Stroke(1.4f, cap = StrokeCap.Round))
        val c = lerp(C.HIERRO_CLARO, C.CHAPA, 0.4f)
        val banda = aro(ARO, RADIO, 0f, 180f) + aro(0f, RADIO + 0.02f, 180f, 0f)
        drawPath(poligono(banda), Brush.horizontalGradient(listOf(V3(-0.8f, 0.1f, -0.6f), V3(-0.3f, 0.1f, -0.95f), V3(0.3f, 0.1f, -0.95f), V3(0.85f, 0.1f, -0.5f)).map { L.liso(c, CamaraFrente.unidad(it), 0.5f) }, iz.x, de.x))
        trazo(aro(ARO, RADIO, 0f, 180f), L.liso(C.CHAPA, LuzObjFrente.ARRIBA, 0.7f), 0.8f)
        for (g in listOf(24f, 57f, 90f, 123f, 156f)) { val q = aro(ARO * 0.5f, RADIO + 0.01f, g, g)[0]; drawCircle(L.c(C.BRONCE, V3(0.3f, 0.6f, -0.74f)), 1.1f, q) }
        if (L.v.clima == Clima.NIEVE) {
            val n = L.c(C.NIEVE, LuzObjFrente.ARRIBA); val s = lerp(n, C.SOMBRA, 0.42f); val w = (de.x - iz.x) * 0.3f
            fun gorro(d: Float) = Path().apply { moveTo(o.x - w, o.y + 5.6f + d); cubicTo(o.x - w * 0.9f, o.y - 1f, o.x - w * 0.4f, o.y - 3.4f, o.x - 1f, o.y - 3.6f); cubicTo(o.x + w * 0.5f, o.y - 3.6f, o.x + w * 0.94f, o.y - 1f, o.x + w * 1.04f, o.y + 6f + d)
                cubicTo(o.x + w * 0.8f, o.y + 3.4f + d, o.x + w * 0.5f, o.y + 6.4f + d, o.x + w * 0.24f, o.y + 4f + d); cubicTo(o.x - w * 0.05f, o.y + 2f + d, o.x - w * 0.3f, o.y + 6.6f + d, o.x - w * 0.5f, o.y + 4.2f + d); cubicTo(o.x - w * 0.7f, o.y + 3f + d, o.x - w * 0.8f, o.y + 5f + d, o.x - w, o.y + 5.6f + d); close() }
            drawPath(gorro(1.3f), s); drawPath(gorro(0f), n)
            trazo(aro(ARO, RADIO, 20f, 160f).filterIndexed { i, _ -> i in 3..9 }, n, 1.8f); trazo(aro(ARO, RADIO, 20f, 160f).filterIndexed { i, _ -> i in 14..21 }, n, 2.2f)
        } else {
            // Las gotas que escurren por el vidrio y el agua que salta en lo alto.
            val g = lerp(luz, Color.White, 0.3f).copy(alpha = 0.7f); val w = de.x - iz.x
            for ((x, y, l) in listOf(Triple(0.24f, 0.3f, 7f), Triple(0.37f, 0.14f, 5f), Triple(0.5f, 0.42f, 4f), Triple(0.63f, 0.18f, 8f), Triple(0.78f, 0.36f, 6f), Triple(0.88f, 0.6f, 5f), Triple(0.15f, 0.58f, 6f))) { val q = Offset(iz.x + w * x, o.y + alto * y); drawLine(g.copy(alpha = 0.4f), q, q + Offset(0f, l), 0.7f, StrokeCap.Round); drawOval(g, q + Offset(-0.7f, l - 0.6f), Size(1.4f, 2f)) }
            for ((dx, dy) in listOf(-7f to -2.4f, -3f to -4f, 2f to -4.4f, 6f to -2.8f)) drawLine(g, o + Offset(dx * 0.7f, 0.4f), o + Offset(dx, dy), 0.6f, StrokeCap.Round)
        }
    }
}
