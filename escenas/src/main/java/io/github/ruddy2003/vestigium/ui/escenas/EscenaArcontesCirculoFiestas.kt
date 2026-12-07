package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.manchaEnPlano
import io.github.ruddy2003.vestigium.ui.escenas.VentanaCirculo.en
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.vidas.Azar

/**
 * Las fiestas vistas en el trapo de la ventana del cuarto del círculo **[Diseño propio]**: Janucá (las luces de las puertas
 * de enfrente, a través de la trama) y Sucot (la sombra del techo de palma de la cabaña del huerto). Las pinta
 * [VentanaCirculo] dentro de la forma del trapo, ya recortada; [en] es el punto del hueco por fracciones.
 */
internal object FiestasCirculo {

    /**
     * Janucá: las lucecitas de las puertas de enfrente, **a través de la trama del trapo**, como brasas cálidas detrás de la
     * tela (borrosas, en hilera abajo, tantas como noches, hasta ocho); y un calor tenue en lo bajo de la tela.
     */
    fun DrawScope.brasasDeJanuca(v: VistaCirculo) {
        val noches = minOf(CirculoArcontes.januca(v.m), 8)
        manchaEnPlano(en(0.62f, 0.2f), V3(0.48f, 0f, 0f), V3(0f, 0.22f, 0f), Color(0xFFFF8A3A), 0.32f, 0.45f)
        val az = Azar(2525L)
        // Cada luz, borrosa por la tela: un óvalo cálido, más alto que ancho, sin corazón blanco (brasas, no perlas).
        for (i in 0 until noches) {
            val w = en(0.36f + 0.6f * (i + 0.5f) / 8f, 0.16f + 0.06f * (i % 3) + az.entre(-0.02f, 0.02f))
            val p = CamCirculo.p(w); val k = CamCirculo.k(w)
            val r = 0.055f * k
            withTransform({ scale(1f, 1.5f, p) }) {
                drawCircle(Brush.radialGradient(0f to Color(0xFFFFB050).copy(alpha = 0.55f), 0.45f to Color(0xFFFF7A2A).copy(alpha = 0.28f), 1f to Color(0xFFFF5A1A).copy(alpha = 0f), center = p, radius = r), r, p, blendMode = BlendMode.Plus)
            }
        }
    }

    /**
     * Sucot: la cabaña de ramas del huerto, pegada a la ventana, con su luz cálida dentro, **echa la sombra de sus ramas en
     * el trapo**: el techo de la cabaña es de hojas de palma tendidas, así que en la tela se ven sus sombras como **cintas
     * largas y blandas que cuelgan casi paralelas**, unas más cerca (más negras y nítidas) y otras más lejos (anchas y
     * borrosas), con la luz cálida colándose entre ellas. Sin hojitas de lado (se leían como flechas) y sin cruzarse nunca.
     */
    fun DrawScope.ramasDeSucot(v: VistaCirculo) {
        manchaEnPlano(en(0.6f, 0.36f), V3(0.56f, 0f, 0f), V3(0f, 0.46f, 0f), Color(0xFFFFA048), 0.55f, 0.45f)
        val sombra = Color(0xFF2A1E1C)
        val az = Azar(3434L)
        val kk = CamCirculo.k(en(0.5f, 0.5f))
        // Cada cinta: de arriba (donde se apoya en el techo de la cabaña) baja y se vence un poco hacia la derecha.
        for (i in 0 until 7) {
            val f0 = 0.1f + 0.13f * i + az.entre(-0.03f, 0.03f)
            val lejos = i % 2 == 1
            val largo = az.entre(0.55f, 0.85f)
            val linea = (0..4).map { j ->
                val s = j / 4f
                CamCirculo.p(en(f0 + 0.1f * s * s + az.entre(-0.01f, 0.01f), 1.02f - largo * s))
            }
            val trazo = TrazoArcontes.suave(linea)
            val capas = if (lejos) listOf(0.09f to 0.07f, 0.06f to 0.08f) else listOf(0.07f to 0.08f, 0.045f to 0.12f, 0.025f to 0.18f)
            for ((ancho, a) in capas) drawPath(trazo, sombra.copy(alpha = a), style = Stroke(ancho * kk, cap = StrokeCap.Round))
        }
    }
}
