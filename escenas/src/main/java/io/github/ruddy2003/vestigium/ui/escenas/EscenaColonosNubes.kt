package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.SitioColonos.H
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.nubes
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * Las nubes del llano (`revision_1_colonos.md`, punto 7): **nubes largas que corren hacia el este**, con la base plana
 * y su sombra debajo, más chicas y más planas cuanto más cerca de la raya (la lejanía también está en el cielo); de
 * noche, pocas y cada una de su forma (una larga y delgada, otra corta y gruesa). Nada de borbotones redondos repetidos.
 * Los días de velos y de jirones, los de la biblioteca (`paisaje/Cielo.kt`), que ya son largos; la lluvia, la tormenta y
 * la nieve, sus estratos de siempre. (La torre de una tormenta lejana se quitó en la ronda 3: no quedaba definida.)
 */
internal object NubesColonos {

    fun DrawScope.nubesDelLlano(v: VistaColonos, semilla: Long) {
        val l = v.l
        val variante = Azar(Semilla.de(semilla, "nubes")).entero(4)
        val az = Azar(Semilla.de(semilla, "nubes largas"))
        when (v.clima) {
            Clima.DESPEJADO -> if (variante >= 2) nubes(l, H, v.clima, semilla) else largas(v, az, if (variante == 0) 4 else 2, 0f)
            Clima.VIENTO -> largas(v, az, 6, 0.05f, estiradas = 1.9f, grosor = 0.4f)
            Clima.NUBES -> largas(v, az, 8, 0.25f)
            Clima.LLUVIA, Clima.TORMENTA, Clima.NIEVE, Clima.NIEBLA, Clima.POLVO, Clima.SIN_CLIMA -> nubes(l, H, v.clima, semilla)
        }
    }

    /**
     * [cuantas] nubes largas: las altas, grandes y espesas; las bajas, junto a la raya, chicas y planas. [carga], de 0 a 1,
     * lo grises que vienen; [estiradas], más de 1 con viento, y [grosor], menos de 1 (el viento las adelgaza en jirones).
     * De noche, menos (dos; cuatro si está nublado), y cada una de su forma: larga y delgada, corta y gruesa, mediana.
     */
    private fun DrawScope.largas(v: VistaColonos, az: Azar, cuantas: Int, carga: Float, estiradas: Float = 1f, grosor: Float = 1f) {
        val noche = v.noche > 0.5f
        val tantas = if (noche) minOf(cuantas, if (v.clima == Clima.NUBES) 4 else 2) else cuantas
        val lista = (0 until tantas).map { i ->
            val (largoDe, gruesoDe) = if (!noche) 1f to 1f else when (i % 3) { 0 -> 1.7f to 0.45f; 1 -> 0.65f to 1.3f; else -> 1f to 0.8f }
            val alto = az.real()                                          // 0, junto a la raya; 1, arriba
            val y = H - 8f - 78f * alto * alto - az.entre(0f, 6f)
            val largo = (40f + 160f * alto) * az.entre(0.7f, 1.3f) * estiradas * largoDe
            Triple(Offset(az.entre(-60f, ANCHO - 20f), y), largo, (3f + 12f * alto) * az.entre(0.6f, 1.2f) * grosor * gruesoDe)
        }.sortedByDescending { it.first.y }                               // de la raya (detrás) a lo alto (delante)
        for ((pie, largo, grueso) in lista) nubeLarga(v, pie, largo, grueso, az, carga)
    }

    /** Una nube larga: la base plana (un poco tendida), el lomo con bultos bajos, la cola deshecha al este, su sombra debajo. */
    private fun DrawScope.nubeLarga(v: VistaColonos, pie: Offset, largo: Float, grueso: Float, az: Azar, carga: Float) {
        val l = v.l; val lejos = ((pie.y - 20f) / (H - 20f)).coerceIn(0f, 1f)
        val inclina = az.entre(-0.02f, 0.02f)
        val bultos = (largo / (grueso * 2.6f)).toInt().coerceIn(2, 8)
        // Los cortes entre bultos, desiguales: unos anchos y bajos, otros angostos y altos.
        val cortes = (0..bultos).map { it.toFloat() + if (it in 1 until bultos) az.entre(-0.35f, 0.35f) else 0f }.map { it / bultos }
        val forma = Path().apply {
            moveTo(pie.x, pie.y)
            // El lomo, de oeste a este: los bultos crecen hacia el oeste (de donde viene) y se deshacen al este.
            for (i in 0 until bultos) {
                val a = cortes[i]; val b = cortes[i + 1]
                val alto = grueso * az.entre(0.35f, 1f) * (1f - 0.55f * b) * (if (i == 0) 0.7f else 1f)
                val xa = pie.x + largo * a; val xb = pie.x + largo * b
                val ya = pie.y + largo * a * inclina; val yb = pie.y + largo * b * inclina
                cubicTo(xa + (xb - xa) * 0.05f, ya - alto * 1.1f, xb - (xb - xa) * 0.25f, yb - alto * 1.15f, xb, yb - alto * 0.25f)
            }
            val fin = Offset(pie.x + largo, pie.y + largo * inclina)
            // La cola: dos hilachas que se estiran hacia el este.
            cubicTo(fin.x + grueso * 0.8f, fin.y - grueso * 0.15f, fin.x + grueso * 2.2f, fin.y + grueso * 0.05f, fin.x + grueso * 2.8f, fin.y)
            lineTo(pie.x + grueso * 0.3f, pie.y + grueso * 0.08f)
            close()
        }
        val calido = l.solAltura > -0.1f && l.solAltura < 0.5f && l.nublado < 0.5f
        val blanco = lerp(Color.White, Color(0xFF8E97A6), 0.75f * carga)
        val luz = lerp(lerp(l.tono(blanco), l.solColor, if (calido) 0.38f else 0.06f), l.bajo, 0.45f * lejos)
        val sombra = lerp(lerp(l.tono(lerp(Color(0xFFA6A4C4), Color(0xFF5A606E), carga)), l.medio, 0.35f), l.bajo, 0.55f * lejos)
        val arriba = pie.y - grueso * 1.2f
        // El cuerpo, con su luz arriba y la panza en sombra.
        clipPath(forma) {
            drawRect(Brush.verticalGradient(0f to luz, 0.5f to luz, 0.85f to lerp(luz, sombra, 0.7f), 1f to sombra, startY = arriba, endY = pie.y + grueso * 0.1f),
                Offset(pie.x - grueso, arriba - 2f), Size(largo + grueso * 5f, grueso * 1.6f + 4f))
        }
        // La sombra de la base plana: una raya más oscura y blanda debajo.
        mancha(Offset(pie.x + largo * 0.45f, pie.y + grueso * 0.12f), largo * 0.45f, (grueso * 0.12f).coerceAtLeast(0.6f), sombra, 0.35f)
    }
}
