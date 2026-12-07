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
 * y su sombra debajo, más chicas y más planas cuanto más cerca de la raya (la lejanía también está en el cielo); y en
 * las tardes de verano, **la torre de una tormenta** lejos, con su yunque. Nada de borbotones redondos repetidos. Los
 * días de velos y de jirones, los de la biblioteca (`paisaje/Cielo.kt`), que ya son largos; la lluvia, la tormenta y la
 * nieve, sus estratos de siempre.
 */
internal object NubesColonos {

    fun DrawScope.nubesDelLlano(v: VistaColonos, semilla: Long) {
        val l = v.l
        val variante = Azar(Semilla.de(semilla, "nubes")).entero(4)
        val az = Azar(Semilla.de(semilla, "nubes largas"))
        when (v.clima) {
            Clima.DESPEJADO -> if (variante >= 2) nubes(l, H, v.clima, semilla) else largas(v, az, if (variante == 0) 4 else 2, 0f)
            Clima.VIENTO -> largas(v, az, 5, 0.05f, estiradas = 1.6f)
            Clima.NUBES -> largas(v, az, 8, 0.25f)
            Clima.LLUVIA, Clima.TORMENTA, Clima.NIEVE, Clima.NIEBLA, Clima.POLVO, Clima.SIN_CLIMA -> nubes(l, H, v.clima, semilla)
        }
        if (torre(v, az)) torreDeTormenta(v, az)
    }

    /** Hay torre de tormenta en las tardes de verano: los días nublados y algunos despejados, de las 14 a las 20. */
    private fun torre(v: VistaColonos, az: Azar): Boolean {
        val mes = v.m.ficha.dia.substring(5, 7).toInt(); val h = v.m.hora
        if (mes !in 6..9 || h < 14.0 || h > 20.0 || v.encierro) return false
        return v.clima == Clima.NUBES || v.clima == Clima.TORMENTA || (v.clima == Clima.DESPEJADO && az.real() < 0.4f)
    }

    /**
     * [cuantas] nubes largas: las altas, grandes y espesas; las bajas, junto a la raya, chicas y planas. [carga], de 0 a 1,
     * lo grises que vienen; [estiradas], más de 1 con viento.
     */
    private fun DrawScope.largas(v: VistaColonos, az: Azar, cuantas: Int, carga: Float, estiradas: Float = 1f) {
        val lista = (0 until cuantas).map {
            val alto = az.real()                                          // 0, junto a la raya; 1, arriba
            val y = H - 8f - 78f * alto * alto - az.entre(0f, 6f)
            val largo = (40f + 160f * alto) * az.entre(0.7f, 1.3f) * estiradas
            Triple(Offset(az.entre(-60f, ANCHO - 20f), y), largo, (3f + 12f * alto) * az.entre(0.75f, 1.2f))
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

    /**
     * La torre de una tormenta de verano, lejos sobre el llano: la columna que sube blanca por el lado del sol y gris por
     * el otro, el yunque estirado arriba, la base plana y oscura, y una cortina de lluvia que cuelga hasta la raya.
     */
    private fun DrawScope.torreDeTormenta(v: VistaColonos, az: Azar) {
        val l = v.l
        val x = if (az.real() < 0.5f) az.entre(40f, 130f) else az.entre(250f, 340f); val base = H - az.entre(3f, 7f)
        val ancho = az.entre(34f, 52f); val tope = az.entre(18f, 34f)
        val calido = l.solAltura > -0.1f && l.solAltura < 0.5f
        val luz = lerp(lerp(l.tono(Color.White), l.solColor, if (calido) 0.45f else 0.1f), l.bajo, 0.3f)
        val sombra = lerp(l.tono(Color(0xFF6E7084)), l.medio, 0.3f)
        val columna = Path().apply {
            moveTo(x - ancho * 0.5f, base)
            cubicTo(x - ancho * 0.6f, base - 20f, x - ancho * 0.42f, tope + 30f, x - ancho * 0.3f, tope + 10f)
            // El yunque: plano arriba y estirado hacia el este.
            cubicTo(x - ancho * 0.9f, tope + 6f, x - ancho * 0.8f, tope - 2f, x - ancho * 0.1f, tope - 3f)
            cubicTo(x + ancho * 0.7f, tope - 4f, x + ancho * 1.6f, tope + 1f, x + ancho * 1.9f, tope + 5f)
            cubicTo(x + ancho * 1.2f, tope + 8f, x + ancho * 0.5f, tope + 9f, x + ancho * 0.32f, tope + 14f)
            cubicTo(x + ancho * 0.48f, tope + 34f, x + ancho * 0.62f, base - 22f, x + ancho * 0.5f, base)
            close()
        }
        val solALaDerecha = LuzColonos.horaDelSol(l) < 13f
        clipPath(columna) {
            drawRect(Brush.horizontalGradient(if (solALaDerecha) listOf(sombra, lerp(sombra, luz, 0.5f), luz) else listOf(luz, lerp(sombra, luz, 0.5f), sombra), x - ancho * 0.6f, x + ancho * 0.6f), Offset(x - ancho * 1.2f, tope - 8f), Size(ancho * 3.4f, base - tope + 10f))
            // Los borbotones de la columna, en franjas tendidas, y la panza oscura.
            for (i in 0 until 6) {
                val y = tope + 14f + (base - tope - 18f) * i / 6f
                mancha(Offset(x + az.entre(-0.2f, 0.2f) * ancho, y), ancho * 0.45f, 3f, if (i % 2 == 0) luz else sombra, 0.25f)
            }
            drawRect(Brush.verticalGradient(0f to Color.Transparent, 1f to lerp(sombra, Color(0xFF3A3C4C), 0.4f), startY = base - 16f, endY = base), Offset(x - ancho, base - 16f), Size(ancho * 3f, 16f))
        }
        // La cortina de lluvia, de la base a la raya, sin bordes.
        val lluvia = lerp(sombra, l.bajo, 0.3f)
        for (i in 0 until 14) {
            val u = az.real(); val cx = x - ancho * 0.4f + ancho * 0.8f * u; val borde = 1f - kotlin.math.abs(u - 0.5f) * 2f
            drawLine(Brush.verticalGradient(listOf(lluvia.copy(alpha = 0.22f * borde), lluvia.copy(alpha = 0.05f)), base, H + 1f), Offset(cx, base), Offset(cx - 2f, H + 1f), az.entre(1.2f, 2.4f))
        }
    }
}
