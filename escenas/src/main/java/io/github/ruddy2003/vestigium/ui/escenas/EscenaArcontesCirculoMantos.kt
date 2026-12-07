package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.DE_LA_VENTANA
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.manchaEnPlano
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Azar
import kotlin.math.sin

/**
 * Los mantos de la pared de la puerta **[Diseño propio]**: doblados por la mitad sobre un palo que descansa en dos clavijas,
 * cada uno un paño que cae recto con el doblez arriba (el palo y las clavijas a la vista a los dos lados) y los flecos abajo;
 * la hoja de atrás, más larga, asoma por debajo de la de delante, y los dos mantos acaban a distinta altura. Nada estrecho
 * arriba ni con hombros: de lejos, telas en un palo. Mojados, más oscuros, con los flecos apelmazados, gotas y su charco.
 * La calabaza del agua cuelga aparte, de su cordel, en la pared de la ventana junto al rincón.
 */
internal object MantosCirculo {
    const val PALO_Y = 1.6f
    const val PALO_X = 0.07f
    const val PALO_DESDE = 0.6f
    const val PALO_HASTA = 1.32f
    val CLAVIJAS = listOf(0.63f, 1.28f)

    /** Un manto doblado sobre el palo: de [z0] a [z1]; la hoja de delante llega a [delante] y la de atrás, más larga, a [detras]. */
    class Doblado(val z0: Float, val z1: Float, val delante: Float, val detras: Float, val color: Color, val semilla: Long)

    val MANTOS = listOf(
        Doblado(0.66f, 0.96f, 1.08f, 0.94f, ColorCirculo.MANTO_PARDO, 31L),
        Doblado(0.93f, 1.24f, 1.2f, 1.07f, ColorCirculo.MANTO_ROJO, 37L),
    )

    /** La calabaza: su clavija en la pared de la ventana, junto al rincón, y dónde pisa su fondo (cuelga del cordel). */
    val CALABAZA_CLAVIJA = V3(0.26f, 1.68f, 0.005f)
    val CALABAZA = V3(0.26f, 1.3f, 0.09f)
    val PERFIL_CALABAZA = listOf(0f to 0.03f, 0.05f to 0.07f, 0.1f to 0.075f, 0.15f to 0.045f, 0.19f to 0.05f, 0.24f to 0.025f, 0.26f to 0.02f)

    /** Lo que la lámpara tumba en la pared: cada manto entero (de lo alto del doblez al bajo de atrás), el palo y la calabaza. */
    fun contornos(l: V3): List<List<V3>> = buildList {
        for (m in MANTOS) add(listOf(V3(0.1f, PALO_Y + 0.03f, m.z0), V3(0.1f, PALO_Y + 0.03f, m.z1), V3(0.1f, m.detras, m.z1), V3(0.1f, m.detras, m.z0)))
        add(listOf(V3(PALO_X, PALO_Y - 0.015f, PALO_DESDE), V3(PALO_X, PALO_Y + 0.015f, PALO_DESDE), V3(PALO_X, PALO_Y + 0.015f, PALO_HASTA), V3(PALO_X, PALO_Y - 0.015f, PALO_HASTA)))
        add(PiezasCirculo.perfil(l, CALABAZA, PERFIL_CALABAZA))
    }

    fun DrawScope.mantos(v: VistaCirculo) {
        val mojados = CirculoArcontes.mantosMojados(v.m)
        for (z in CLAVIJAS) clavija(v, z)
        for (m in MANTOS) hoja(v, m, m.detras, PALO_X - 0.03f, atras = true, mojado = mojados)
        palo(v)
        for (m in MANTOS) { hoja(v, m, m.delante, PALO_X + 0.025f, atras = false, mojado = mojados); doblez(v, m, mojados) }
        if (mojados) for (m in MANTOS) charco(v, m)
        calabaza(v)
    }

    private fun tela(m: Doblado, mojado: Boolean): Color = if (mojado) lerp(m.color, ColorCirculo.HOLLIN, 0.32f) else m.color

    /** Una clavija de madera metida en el adobe, con la punta que asoma por delante del palo. */
    private fun DrawScope.clavija(v: VistaCirculo, z: Float) {
        val a = CamCirculo.p(0f, PALO_Y - 0.03f, z); val b = CamCirculo.p(0.12f, PALO_Y - 0.02f, z)
        val kk = CamCirculo.k(V3(0.06f, PALO_Y, z))
        drawLine(v.c(V3(0.06f, PALO_Y - 0.03f, z), lerp(ColorCirculo.VIGA, ColorCirculo.HOLLIN, 0.2f), V3(0.3f, -0.8f, 0.5f)), a, b, 0.024f * kk, StrokeCap.Round)
        drawLine(v.c(V3(0.06f, PALO_Y - 0.03f, z), lerp(ColorCirculo.VIGA, ColorCirculo.CEBOLLA, 0.35f), V3(0.5f, -0.6f, 0.6f)).copy(alpha = 0.7f), a + Offset(0f, 0.008f * kk), b + Offset(0f, 0.008f * kk), 0.007f * kk, StrokeCap.Round)
    }

    /** El palo, una vara de olivo descortezada: su lomo en sombra (la lámpara está abajo) y la luz por debajo. */
    private fun DrawScope.palo(v: VistaCirculo) {
        val a = CamCirculo.p(PALO_X, PALO_Y, PALO_DESDE); val b = CamCirculo.p(PALO_X, PALO_Y, PALO_HASTA)
        val medio = V3(PALO_X, PALO_Y, (PALO_DESDE + PALO_HASTA) / 2f); val kk = CamCirculo.k(medio)
        drawLine(v.c(medio, lerp(ColorCirculo.VIGA, ColorCirculo.CANIZO, 0.3f), V3(1f, -0.3f, 0.3f)), a, b, 0.032f * kk, StrokeCap.Round)
        drawLine(v.c(medio, lerp(ColorCirculo.CANIZO, ColorCirculo.CAL, 0.2f), V3(0.6f, -0.8f, 0.4f)).copy(alpha = 0.6f), a + Offset(0f, 0.009f * kk), b + Offset(0f, 0.009f * kk), 0.008f * kk, StrokeCap.Round)
        drawLine(lerp(ColorCirculo.VIGA, ColorCirculo.HOLLIN, 0.5f).copy(alpha = 0.5f), a - Offset(0f, 0.011f * kk), b - Offset(0f, 0.011f * kk), 0.006f * kk, StrokeCap.Round)
    }

    /** Lo alto de una hoja (en el palo) y su bajo, que ondea con los pliegues: [n] + 1 puntos de z0 a z1. */
    private fun bajo(m: Doblado, abajo: Float, x: Float, fase: Float, n: Int = 10): List<V3> = (0..n).map { i ->
        val s = i / n.toFloat()
        V3(x, abajo + 0.013f * sin(s * 25.1f + fase) + 0.006f * sin(s * 47f + fase * 2f), m.z0 + (m.z1 - m.z0) * s)
    }

    /**
     * Una hoja del manto (la de atrás o la de delante): el paño que cae recto del palo a [abajo], con los pliegues hechos de
     * luz y sombra de lado a lado (sin rayas), oscuro bajo el doblez; la de atrás, a la sombra de la de delante. Y sus flecos.
     */
    private fun DrawScope.hoja(v: VistaCirculo, m: Doblado, abajo: Float, x: Float, atras: Boolean, mojado: Boolean) {
        val tela = tela(m, mojado).let { if (atras) lerp(it, ColorCirculo.HOLLIN, 0.28f) else it }
        val arriba = if (atras) PALO_Y else PALO_Y + 0.02f
        val borde = bajo(m, abajo, x, m.semilla.toFloat() + (if (atras) 1.7f else 0f))
        val contorno = listOf(V3(x, arriba, m.z0)) + borde + listOf(V3(x, arriba, m.z1))
        val forma = poligono(contorno.map { CamCirculo.p(it) })
        val medio = (arriba + abajo) / 2f
        // De lado a lado: cada pliegue con su cara a la lámpara y su cara de espaldas.
        val caras = listOf(-0.7f, 0f, 0.7f, 0.15f, -0.6f, 0.1f, 0.65f, 0f)
        val stops = caras.mapIndexed { i, g ->
            val s = i / (caras.size - 1f)
            s to v.c(V3(x, medio, m.z0 + (m.z1 - m.z0) * s), tela, V3(1f, 0f, g))
        }.toTypedArray()
        drawPath(forma, Brush.linearGradient(*stops, start = CamCirculo.p(x, medio, m.z0), end = CamCirculo.p(x, medio, m.z1)))
        clipPath(forma) {
            // Bajo el doblez, la sombra del rollo de tela; abajo, si está mojado, lo empapado.
            val y0 = CamCirculo.p(x, arriba, m.z0).y; val y1 = CamCirculo.p(x, abajo, m.z0).y
            drawRect(Brush.verticalGradient(0f to Color(0x661C1420), 0.22f to Color(0x001C1420), startY = y0, endY = y1), Offset(0f, y0 - 4f), androidx.compose.ui.geometry.Size(400f, y1 - y0 + 8f))
            if (mojado) drawRect(Brush.verticalGradient(0.55f to Color(0x001C1620), 1f to Color(0x881C1620), startY = y0, endY = y1), Offset(0f, y0 - 4f), androidx.compose.ui.geometry.Size(400f, y1 - y0 + 8f))
        }
        flecos(v, m, borde, tela, mojado)
    }

    /** Los flecos del bajo: hebras cortas que cuelgan del borde (mojados, en mechones con su gota). */
    private fun DrawScope.flecos(v: VistaCirculo, m: Doblado, borde: List<V3>, tela: Color, mojado: Boolean) {
        val az = Azar(m.semilla * 31L + borde.first().x.times(1000f).toLong())
        val kk = CamCirculo.k(borde[borde.size / 2])
        val hebra = v.c(borde[borde.size / 2], lerp(tela, ColorCirculo.HOLLIN, 0.15f), V3(1f, -0.4f, 0.3f))
        val cuantos = if (mojado) 9 else 20
        for (i in 0 until cuantos) {
            val s = (i + 0.5f) / cuantos
            val q = enElBorde(borde, s)
            val largo = az.entre(0.028f, 0.045f) * (if (mojado) 1.25f else 1f)
            val a = CamCirculo.p(q); val b = CamCirculo.p(q + V3(0f, -largo, az.entre(-0.004f, 0.004f)))
            drawLine(hebra, a, b, (if (mojado) 0.009f else 0.0045f) * kk, StrokeCap.Round)
            if (mojado && i % 2 == 0) drawCircle(lerp(v.colorFuera, Color.White, 0.5f).copy(alpha = 0.7f), 0.006f * kk, b + Offset(0f, 0.004f * kk))
        }
    }

    private fun enElBorde(borde: List<V3>, s: Float): V3 {
        val f = s * (borde.size - 1); val i = f.toInt().coerceAtMost(borde.size - 2)
        return borde[i] + (borde[i + 1] - borde[i]) * (f - i)
    }

    /** El doblez sobre el palo: el rollo de tela, en sombra por arriba y con la luz de la lámpara por debajo; de punta recta. */
    private fun DrawScope.doblez(v: VistaCirculo, m: Doblado, mojado: Boolean) {
        val tela = tela(m, mojado)
        val y = PALO_Y + 0.012f; val x = PALO_X + 0.01f
        val a = CamCirculo.p(x, y, m.z0); val b = CamCirculo.p(x, y, m.z1)
        val medio = V3(x, y, (m.z0 + m.z1) / 2f); val kk = CamCirculo.k(medio)
        drawLine(v.c(medio, tela, V3(0.6f, 0.6f, 0.2f)), a, b, 0.05f * kk, StrokeCap.Butt)
        drawLine(lerp(tela, ColorCirculo.HOLLIN, 0.45f).copy(alpha = 0.55f), a - Offset(0f, 0.02f * kk), b - Offset(0f, 0.02f * kk), 0.01f * kk, StrokeCap.Butt)
        drawLine(v.c(medio, lerp(tela, Color.White, 0.22f), V3(0.6f, -0.7f, 0.3f)).copy(alpha = 0.6f), a + Offset(0f, 0.019f * kk), b + Offset(0f, 0.019f * kk), 0.008f * kk, StrokeCap.Butt)
    }

    /** El agua del manto mojado en el suelo, al pie de la pared: la mancha oscura y el brillo de la lámpara en ella. */
    private fun DrawScope.charco(v: VistaCirculo, m: Doblado) {
        val z = (m.z0 + m.z1) / 2f
        clipPath(CuartoCirculo.formaDe(PiezasCirculo.Plano.SUELO)) {
            manchaEnPlano(V3(0.2f, 0f, z), V3(0.22f, 0f, 0f), V3(0f, 0f, 0.2f), Color(0xFF1C1A26), 0.55f, 0.6f, suma = false)
            manchaEnPlano(V3(0.24f, 0f, z + 0.04f), V3(0.1f, 0f, 0f), V3(0f, 0f, 0.11f), ColorCirculo.LUZ, 0.2f * v.fuerza, 0.4f)
        }
    }

    /** La calabaza del agua, colgada de su cordel de una clavija, aparte. */
    private fun DrawScope.calabaza(v: VistaCirculo) {
        val boca = CALABAZA + V3(0f, PERFIL_CALABAZA.last().first, 0f)
        val clavo = CamCirculo.p(CALABAZA_CLAVIJA)
        drawLine(v.c(CALABAZA_CLAVIJA, ColorCirculo.VIGA, DE_LA_VENTANA), clavo, CamCirculo.p(CALABAZA_CLAVIJA + V3(0f, 0.005f, 0.08f)), 1.3f, StrokeCap.Round)
        val cordel = v.c(boca, ColorCirculo.CANIZO, DE_LA_VENTANA)
        drawLine(cordel, CamCirculo.p(CALABAZA_CLAVIJA + V3(0f, 0f, 0.07f)), CamCirculo.p(boca + V3(-0.02f, 0f, 0f)), 0.5f)
        drawLine(cordel, CamCirculo.p(CALABAZA_CLAVIJA + V3(0f, 0f, 0.07f)), CamCirculo.p(boca + V3(0.02f, 0f, 0f)), 0.5f)
        with(CosasCirculo) { vasija(v, CALABAZA, PERFIL_CALABAZA, Color(0xFFC0A060)) }
        // El cordel atado al cuello.
        val cuello = CamCirculo.p(CALABAZA + V3(0f, 0.2f, 0f)); val kk = CamCirculo.k(CALABAZA)
        drawLine(cordel, cuello - Offset(0.05f * kk, 0f), cuello + Offset(0.05f * kk, 0f), 0.6f, StrokeCap.Round)
    }
}
