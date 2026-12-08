package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * Las nieblas, **por capas entre los planos** (nunca un velo encima de todo):
 * - **la de la mañana** ([EscenaGalia.nieblaDeLaManana]): llena la llanura, sube por el pie de la meseta y se queda en
 *   el pie del robledal, blanca y rosada, con el sol dentro por la derecha; la meseta y las cumbres de los montes salen
 *   por encima, como islas;
 * - **la del clima de niebla**: «el mundo se acaba a treinta pasos»: la llanura y los montes desaparecen, la meseta es
 *   apenas una sombra, el robledal un fantasma, y el roble y el manantial quedan nítidos.
 */
internal object NieblaGalia {
    private const val H = CamaraGalia.H

    /** Detrás de qué plano va cada capa. */
    internal enum class Plano { LLANURA, MESETA, ROBLEDAL }

    fun DrawScope.velo(v: VistaGalia, plano: Plano) {
        if (v.clima == Clima.NIEBLA) delClima(v, plano)
        else if (v.niebla > 0.01f) deLaManana(v, plano)
    }

    /** El color de la niebla: la bruma aclarada; por la mañana, rosada del lado del sol. */
    private fun color(v: VistaGalia): Color = lerp(v.l.bruma, v.l.tono(Color.White), 0.45f * (1f - v.noche))

    private fun DrawScope.banco(v: VistaGalia, arriba: Float, lleno: Float, abajo: Float, fuerza: Float, color: Color, semilla: String, bultos: Int) {
        val k = fuerza.coerceIn(0f, 1f)
        drawRect(Brush.verticalGradient(0f to color.copy(alpha = 0f), 0.35f to color.copy(alpha = 0.7f * k), 1f to color.copy(alpha = 0.9f * k), startY = arriba, endY = lleno),
            Offset(0f, arriba), Size(ANCHO, lleno - arriba))
        drawRect(Brush.verticalGradient(0f to color.copy(alpha = 0.9f * k), 1f to color.copy(alpha = 0.55f * k), startY = lleno, endY = abajo), Offset(0f, lleno), Size(ANCHO, abajo - lleno))
        // El borde de arriba, blando y con bultos: la niebla se enrosca, no corta recto.
        val az = Azar(Semilla.de("galia", "niebla", semilla))
        repeat(bultos) {
            val x = az.entre(-30f, ANCHO + 30f); val w = az.entre(30f, 80f)
            mancha(Offset(x, arriba + (lleno - arriba) * az.entre(0.25f, 0.6f)), w, (lleno - arriba) * az.entre(0.3f, 0.55f), color, 0.55f * k)
        }
    }

    private fun DrawScope.deLaManana(v: VistaGalia, plano: Plano) {
        // Cuanto más honda, más sube su borde de arriba; dentro es casi opaca (no un velo encima de todo).
        val k = v.niebla; val c = color(v); val opaca = (0.55f + 0.6f * k).coerceAtMost(1f)
        val rosa = lerp(c, lerp(v.l.solColor, Color.White, 0.3f), 0.45f * (1f - v.noche))
        when (plano) {
            Plano.LLANURA -> {
                val arriba = H + 12f - 20f * k
                banco(v, arriba, arriba + 12f, H + 80f, opaca, c, "llanura", 9)
                // El sol, dentro de la niebla, por la derecha.
                if (!v.sol.luna && v.sol.dir.x > 0.3f) mancha(Offset(ANCHO - 10f, arriba + 10f), 120f, 20f, rosa, 0.9f * opaca)
            }
            Plano.MESETA -> lenguas(v, k, opaca, lerp(c, rosa, 0.3f))
            Plano.ROBLEDAL -> {
                // Unos jirones bajos entre los troncos del borde, apenas.
                val az = Azar(Semilla.de("galia", "niebla", "jirones"))
                repeat(4) { mancha(Offset(az.entre(10f, 300f), az.entre(198f, 206f)), az.entre(24f, 40f), az.entre(2.5f, 4f), c, 0.3f * k) }
            }
        }
    }

    /**
     * Las lenguas de niebla del pie de la meseta: entre el robledal y la ladera, con el borde blando; tapan el pie y el
     * prado y dejan la ladera de arriba y el flanco fuera (la meseta sale como una isla).
     */
    private fun DrawScope.lenguas(v: VistaGalia, k: Float, opaca: Float, color: Color) {
        val arriba = 150f - 18f * k
        drawRect(Brush.verticalGradient(0f to color.copy(alpha = 0f), 0.4f to color.copy(alpha = 0.55f * opaca), 1f to color.copy(alpha = 0.8f * opaca), startY = arriba, endY = 206f),
            Offset(-10f, arriba), Size(290f, 206f - arriba))
        val az = Azar(Semilla.de("galia", "niebla", "lenguas"))
        val lenguas = listOf(Offset(10f, 136f), Offset(60f, 130f), Offset(112f, 134f), Offset(176f, 150f), Offset(224f, 160f), Offset(200f, 176f), Offset(252f, 148f))
        for ((i, q) in lenguas.withIndex()) {
            val sube = 10f * k * az.entre(0.4f, 1f)
            mancha(Offset(q.x + az.entre(-6f, 6f), q.y - sube + 6f * (1f - k)), az.entre(36f, 58f) - 4f * (i / 6f), az.entre(5f, 8f), color, (0.75f * opaca).coerceAtMost(0.9f))
        }
    }

    private fun DrawScope.delClima(v: VistaGalia, plano: Plano) {
        val c = color(v)
        when (plano) {
            Plano.LLANURA -> drawRect(c.copy(alpha = 0.9f), Offset(0f, 0f), Size(ANCHO, H + 90f))
            Plano.MESETA -> {
                drawRect(Brush.verticalGradient(0f to c.copy(alpha = 0.72f), 0.6f to c.copy(alpha = 0.82f), 1f to c.copy(alpha = 0.9f), startY = 40f, endY = 175f), Offset(0f, 0f), Size(ANCHO, 175f))
            }
            Plano.ROBLEDAL -> banco(v, 140f, 165f, 208f, 0.7f, c, "robledal_clima", 9)
        }
    }
}
