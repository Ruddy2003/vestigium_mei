package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaUrss as P
import io.github.ruddy2003.vestigium.ui.ideario.mezcla

/**
 * El vidrio del rincón de la libreta de Soviético, en la mesa: el garrafón de agua con su tapón tallado y el vaso facetado, pintados
 * como la pared de detrás vista a través del vidrio verdoso; de noche, la sombra del garrafón a la luna en la pared. Lo llama
 * [RinconLibretaUrss.rincon], que los vuelve a pintar dentro del paño de la luna.
 */
internal object VidrioLibretaUrss {
    /** El vidrio del garrafón y del vaso (verdoso) y el agua; el vidrio también es el del frasco de tinta. */
    internal val VIDRIO = Color(0xFFCADBD2)
    private val AGUA = Color(0xFF7FA59C)

    /** El color de un vidrio delante de la pared: el óleo de detrás, visto a través del vidrio verdoso (pintado, no transparente). */
    private fun vidrioSobre(t: TonoLibretaUrss, agua: Boolean): Color =
        t.c(mezcla(mezcla(P.OLEO, VIDRIO, 0.42f), AGUA, if (agua) 0.45f else 0f))

    /** La silueta del garrafón (el cuerpo redondo, el cuello y el labio), con la base en [g]. */
    private fun cuerpoGarrafon(g: Offset, U: Float): Path = Path().apply {
        moveTo(g.x - 14f * U, g.y)
        cubicTo(g.x - 25f * U, g.y - 6f * U, g.x - 26f * U, g.y - 31f * U, g.x - 10f * U, g.y - 41f * U)
        cubicTo(g.x - 6.2f * U, g.y - 43.5f * U, g.x - 5.6f * U, g.y - 46f * U, g.x - 5.6f * U, g.y - 50f * U)
        lineTo(g.x - 5f * U, g.y - 63f * U); lineTo(g.x - 7.6f * U, g.y - 64.6f * U); lineTo(g.x - 7.6f * U, g.y - 67f * U)
        lineTo(g.x + 7.6f * U, g.y - 67f * U); lineTo(g.x + 7.6f * U, g.y - 64.6f * U); lineTo(g.x + 5f * U, g.y - 63f * U)
        lineTo(g.x + 5.6f * U, g.y - 50f * U)
        cubicTo(g.x + 5.6f * U, g.y - 46f * U, g.x + 6.2f * U, g.y - 43.5f * U, g.x + 10f * U, g.y - 41f * U)
        cubicTo(g.x + 26f * U, g.y - 31f * U, g.x + 25f * U, g.y - 6f * U, g.x + 14f * U, g.y)
        close()
    }

    /**
     * De noche, la sombra del garrafón a la luna en la pared, corrida en la dirección de la luz (a la derecha y abajo; lo de más
     * abajo cae en el tablero, detrás): floja, porque el vidrio y el agua dejan pasar la luz, más clara en medio, con la del tapón.
     */
    fun DrawScope.sombraLunaGarrafon(s: SitioLibretaUrss, a: AireUrss) {
        val U = s.U
        val g = s.garrafon
        val d = Offset(SitioLibretaUrss.EN_GARRAFON * U, SitioLibretaUrss.EN_GARRAFON * SitioLibretaUrss.CAIDA_LUNA * U)
        clipPath(s.panoPared(-1.6f * U)) {
            clipRect(0f, 0f, s.w, s.mesa) {
                translate(d.x, d.y) {
                    drawPath(cuerpoGarrafon(g, U), a.sombra(0.3f))
                    drawCircle(a.sombra(0.3f), 6.4f * U, Offset(g.x, g.y - 73.5f * U))
                    drawRect(a.sombra(0.3f), Offset(g.x - 2.6f * U, g.y - 69f * U), Size(5.2f * U, 3f * U))
                    drawOval(s.tono(a, g, true, 1f).b(0.3f), Offset(g.x - 9f * U, g.y - 38f * U), Size(18f * U, 26f * U))
                }
            }
        }
    }

    /**
     * El garrafón de agua (графин) de vidrio, con su cuerpo redondo, el cuello largo, el tapón tallado y el agua hasta media panza;
     * pintado como la pared de detrás vista a través del vidrio, con el brillo largo del lado de la luz, el canto oscuro del otro y,
     * de día, la sombra en el tablero con su chispa de luz.
     */
    fun DrawScope.garrafon(s: SitioLibretaUrss, a: AireUrss, luna: Float) {
        val U = s.U; val u = density
        val g = s.garrafon
        val t = s.tono(a, g - Offset(0f, 30f * U), false, luna)
        // (en el paño de la luna, la luz le viene de la izquierda)
        val hacia = if (luna > 0.5f) -1f else s.hacia(a, g)
        val cuerpo = cuerpoGarrafon(g, U)
        // La sombra en el tablero (de día a la derecha, con su chispa; de noche, larga hacia la izquierda) y en la pared.
        if (luna < 0.5f) {
            if (!a.oscuro) {
                drawOval(t.s(0.12f), Offset(g.x - 6f * U, g.y - 52f * U), Size(34f * U, 46f * U))
                drawOval(t.s(0.3f), Offset(g.x - 8f * U, g.y - 3.6f * U), Size(48f * U, 6.4f * U))
                drawOval(Color(0xFFFFF2D2).copy(alpha = 0.45f), Offset(g.x + 16f * U, g.y - 2.2f * U), Size(12f * U, 3f * U))
            } else drawOval(t.s(0.45f), Offset(g.x - 44f * U, g.y - 3f * U), Size(54f * U, 5.6f * U))
        }
        // El vidrio con el agua dentro.
        drawPath(cuerpo, vidrioSobre(t, false))
        clipPath(cuerpo) {
            val nivel = g.y - 25f * U
            drawRect(vidrioSobre(t, true), Offset(g.x - 30f * U, nivel), Size(60f * U, 30f * U))
            drawOval(t.c(mezcla(VIDRIO, AGUA, 0.3f)), Offset(g.x - 23f * U, nivel - 2.2f * U), Size(46f * U, 4.4f * U))
            drawOval(t.c(mezcla(AGUA, P.OLEO_OSC, 0.35f)), Offset(g.x - 23f * U, nivel - 0.4f * U), Size(46f * U, 2.6f * U))
            // El lado de la sombra (el canto grueso del vidrio) y el del brillo.
            val hs = if (hacia < 0f) Offset(g.x + 11f * U, g.y - 70f * U) else Offset(g.x - 33f * U, g.y - 70f * U)
            drawRect(t.s(if (a.oscuro) 0.35f else 0.22f), hs, Size(22f * U, 74f * U))
            drawOval(t.c(mezcla(VIDRIO, Color.White, 0.3f)).copy(alpha = 0.5f), Offset(g.x - 15f * U, g.y - 5f * U), Size(30f * U, 6f * U))
        }
        drawPath(cuerpo, t.c(mezcla(P.OLEO_OSC, AGUA, 0.3f)), style = Stroke(1f * U))
        // Los brillos: largo en el cuerpo y en el cuello, del lado de la luz; de noche, el cálido del aplique al otro lado.
        val bx = if (hacia < 0f) -1f else 1f
        drawPath(Path().apply { moveTo(g.x + bx * 17f * U, g.y - 9f * U); cubicTo(g.x + bx * 21f * U, g.y - 20f * U, g.x + bx * 19f * U, g.y - 30f * U, g.x + bx * 11f * U, g.y - 37f * U) },
            if (luna > 0.5f) P.LUNA.copy(alpha = 0.8f) else t.b(0.85f), style = Stroke(2f * U, cap = StrokeCap.Round))
        drawLine(if (luna > 0.5f) P.LUNA.copy(alpha = 0.7f) else t.b(0.7f), Offset(g.x + bx * 3.4f * U, g.y - 61f * U), Offset(g.x + bx * 3.4f * U, g.y - 47f * U), 1.1f * U, StrokeCap.Round)
        if (a.oscuro && luna < 0.5f) drawPath(Path().apply { moveTo(g.x + 18f * U, g.y - 8f * U); cubicTo(g.x + 22f * U, g.y - 18f * U, g.x + 21f * U, g.y - 27f * U, g.x + 15f * U, g.y - 34f * U) },
            s.tono(a, g + Offset(20f * U, -20f * U)).filo(0.7f), style = Stroke(1.2f * U, cap = StrokeCap.Round))
        // El tapón tallado: la bola de facetas y su vástago.
        val tc = Offset(g.x, g.y - 73.5f * U)
        drawRect(vidrioSobre(t, false), Offset(g.x - 2.6f * U, g.y - 69f * U), Size(5.2f * U, 3f * U))
        drawCircle(t.s(0.25f), 6.4f * U, tc + Offset(1.2f * U, 1.2f * U))
        drawCircle(t.c(mezcla(mezcla(P.CAL, VIDRIO, 0.5f), Color.White, 0.1f)), 6.4f * U, tc)
        val facetas = Path().apply {
            moveTo(tc.x - 6.4f * U, tc.y); lineTo(tc.x + 6.4f * U, tc.y)
            moveTo(tc.x - 3.2f * U, tc.y - 5.5f * U); lineTo(tc.x - 3.2f * U, tc.y + 5.5f * U)
            moveTo(tc.x + 3.2f * U, tc.y - 5.5f * U); lineTo(tc.x + 3.2f * U, tc.y + 5.5f * U)
        }
        drawPath(facetas, t.c(mezcla(P.OLEO_OSC, VIDRIO, 0.4f)).copy(alpha = 0.7f), style = Stroke(0.6f * u))
        drawRect(t.s(0.25f), Offset(tc.x + bx * -1f * U + (if (bx < 0f) 0f else -3.2f * U), tc.y - 5f * U), Size(3.2f * U, 10f * U))
        drawCircle(if (luna > 0.5f) P.LUNA.copy(alpha = 0.85f) else t.b(0.9f), 1.4f * U, tc + Offset(bx * 3.6f * U, -3f * U))
        drawCircle(t.c(mezcla(P.OLEO_OSC, VIDRIO, 0.4f)), 6.4f * U, tc, style = Stroke(0.7f * u))
        if (luna > 0.5f) drawPath(cuerpo, P.LUNA.copy(alpha = 0.3f), style = Stroke(1f * U))
    }

    /** El vaso facetado (гранёный стакан), con su aro liso arriba, las facetas y un dedo de agua. */
    fun DrawScope.vaso(s: SitioLibretaUrss, a: AireUrss, luna: Float) {
        val U = s.U; val u = density
        val v = s.vaso
        val t = s.tono(a, v - Offset(0f, 14f * U), false, luna)
        val hacia = if (luna > 0.5f) -1f else s.hacia(a, v)
        val ab = 9f * U; val ar = 10.8f * U; val alto = 29f * U
        val top = v.y - alto
        val forma = poligonoUrss(Offset(v.x - ar, top), Offset(v.x + ar, top), Offset(v.x + ab, v.y), Offset(v.x - ab, v.y))
        if (luna < 0.5f) {
            if (!a.oscuro) drawOval(t.s(0.28f), Offset(v.x - 7f * U, v.y - 2.6f * U), Size(30f * U, 5f * U))
            else drawOval(t.s(0.42f), Offset(v.x - 34f * U, v.y - 2.4f * U), Size(38f * U, 4.6f * U))
        }
        drawPath(forma, vidrioSobre(t, false))
        clipPath(forma) {
            drawRect(vidrioSobre(t, true), Offset(v.x - ar, v.y - 9f * U), Size(ar * 2f, 9f * U))
            // Las facetas: franjas alternas más claras y más hondas, que se cierran hacia abajo.
            val n = 7
            for (k in 0 until n) {
                if (k % 2 == 1) continue
                val f0 = -1f + 2f * k / n; val f1 = -1f + 2f * (k + 1) / n
                val q = poligonoUrss(Offset(v.x + ar * f0, top + 5f * U), Offset(v.x + ar * f1, top + 5f * U), Offset(v.x + ab * f1, v.y), Offset(v.x + ab * f0, v.y))
                drawPath(q, if ((k / 2) % 2 == 0) t.b(0.18f) else t.s(0.14f))
            }
            val hs = if (hacia < 0f) Offset(v.x + ar * 0.45f, top) else Offset(v.x - ar * 1.1f, top)
            drawRect(t.s(if (a.oscuro) 0.32f else 0.2f), hs, Size(ar * 0.65f, alto))
            drawRect(t.c(mezcla(VIDRIO, Color.White, 0.25f)).copy(alpha = 0.45f), Offset(v.x - ar, top), Size(ar * 2f, 5f * U))
            drawRect(t.c(mezcla(VIDRIO, Color.White, 0.2f)).copy(alpha = 0.5f), Offset(v.x - ab, v.y - 2.4f * U), Size(ab * 2f, 2.4f * U))
        }
        drawPath(forma, t.c(mezcla(P.OLEO_OSC, AGUA, 0.3f)), style = Stroke(0.9f * U))
        drawOval(t.c(mezcla(VIDRIO, P.OLEO, 0.3f)), Offset(v.x - ar, top - 2.2f * U), Size(ar * 2f, 4.4f * U))
        drawOval(t.c(mezcla(P.OLEO_OSC, AGUA, 0.3f)), Offset(v.x - ar, top - 2.2f * U), Size(ar * 2f, 4.4f * U), style = Stroke(0.8f * U))
        drawLine(if (luna > 0.5f) P.LUNA.copy(alpha = 0.8f) else t.b(0.8f), Offset(v.x + (if (hacia < 0f) -ar * 0.7f else ar * 0.6f), top + 3f * U),
            Offset(v.x + (if (hacia < 0f) -ab * 0.7f else ab * 0.6f), v.y - 3f * U), 1.3f * U, StrokeCap.Round)
        drawLine(t.s(0.3f), Offset(v.x - ar, top + 5f * U), Offset(v.x + ar, top + 5f * U), 0.6f * u)
    }
}
