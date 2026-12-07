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
 * las tardes de verano, **la torre de una tormenta** lejos, ancha y de tope plano. Nada de borbotones redondos repetidos. Los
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
            Clima.VIENTO -> largas(v, az, 6, 0.05f, estiradas = 1.9f, grosor = 0.4f)
            Clima.NUBES -> largas(v, az, 8, 0.25f)
            Clima.LLUVIA, Clima.TORMENTA, Clima.NIEVE, Clima.NIEBLA, Clima.POLVO, Clima.SIN_CLIMA -> nubes(l, H, v.clima, semilla)
        }
        if (torre(v, az)) torreDeTormenta(v, az)
    }

    /**
     * Hay torre de tormenta en las tardes de verano: los días nublados y algunos despejados, de las 14 a las 18:30
     * (después, la última luz es del tanque y la antena). Los de tormenta, no: la tormenta ya está encima.
     */
    private fun torre(v: VistaColonos, az: Azar): Boolean {
        val mes = v.m.ficha.dia.substring(5, 7).toInt(); val h = v.m.hora
        if (mes !in 6..9 || h < 14.0 || h > 18.5 || v.encierro) return false
        return v.clima == Clima.NUBES || (v.clima == Clima.DESPEJADO && az.real() < 0.4f)
    }

    /**
     * [cuantas] nubes largas: las altas, grandes y espesas; las bajas, junto a la raya, chicas y planas. [carga], de 0 a 1,
     * lo grises que vienen; [estiradas], más de 1 con viento, y [grosor], menos de 1 (el viento las adelgaza en jirones).
     */
    private fun DrawScope.largas(v: VistaColonos, az: Azar, cuantas: Int, carga: Float, estiradas: Float = 1f, grosor: Float = 1f) {
        val lista = (0 until cuantas).map {
            val alto = az.real()                                          // 0, junto a la raya; 1, arriba
            val y = H - 8f - 78f * alto * alto - az.entre(0f, 6f)
            val largo = (40f + 160f * alto) * az.entre(0.7f, 1.3f) * estiradas
            Triple(Offset(az.entre(-60f, ANCHO - 20f), y), largo, (3f + 12f * alto) * az.entre(0.6f, 1.2f) * grosor)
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
     * La torre de una tormenta de verano, lejos sobre el llano: un montón ancho y bajo de bultos redondos (la coliflor),
     * que sube desde una base plana y oscura, se corre un poco al este con la altura y **se corta plano arriba**; blanco
     * por el lado del sol y gris por el otro, con la panza oscura y una cortina de lluvia hasta la raya. Es más ancho
     * que alto y no tiene tallo ni sombrero.
     */
    private fun DrawScope.torreDeTormenta(v: VistaColonos, az: Azar) {
        val l = v.l
        val w = az.entre(72f, 96f); val x0 = if (az.real() < 0.5f) az.entre(10f, 70f) else az.entre(200f, 260f)
        val base = H - az.entre(3f, 5f); val alto = az.entre(28f, 38f); val tope = base - alto
        val calido = l.solAltura > -0.1f && l.solAltura < 0.5f
        val luz = lerp(lerp(lerp(l.tono(Color.White), l.solColor, if (calido) 0.4f else 0.08f), l.bajo, 0.35f), l.medio, 0.15f)
        val sombra = lerp(lerp(l.tono(Color(0xFF7A7C92)), l.medio, 0.4f), l.bajo, 0.2f)
        val (macizo, lomos) = silueta(az, x0, w, base, alto)
        val solALaDerecha = LuzColonos.horaDelSol(l) < 13f
        clipPath(macizo) {
            drawRect(Brush.horizontalGradient(if (solALaDerecha) listOf(sombra, lerp(sombra, luz, 0.5f), luz) else listOf(luz, lerp(sombra, luz, 0.5f), sombra), x0, x0 + w),
                Offset(x0 - w * 0.3f, tope - 4f), Size(w * 1.7f, alto + 6f))
            // Cada bulto del borde con su luz del lado del sol y su sombra del otro: así se lee la coliflor.
            val hacia = if (solALaDerecha) 1f else -1f
            for (p in lomos) {
                mancha(Offset(p.x + hacia * 2.5f, p.y - 1.5f), w * 0.07f, alto * 0.06f, luz, 0.45f)
                mancha(Offset(p.x - hacia * 4f, p.y + 3f), w * 0.06f, alto * 0.05f, sombra, 0.35f)
            }
            drawRect(Brush.verticalGradient(0f to Color.Transparent, 1f to lerp(sombra, Color(0xFF3A3C4C), 0.45f), startY = base - alto * 0.4f, endY = base),
                Offset(x0 - w * 0.3f, base - alto * 0.4f), Size(w * 1.7f, alto * 0.4f))
        }
        // La cortina de lluvia, de la base a la raya, sin bordes.
        val lluvia = lerp(sombra, l.bajo, 0.3f)
        for (i in 0 until 16) {
            val u = az.real(); val cx = x0 + w * (0.15f + 0.6f * u); val borde = 1f - kotlin.math.abs(u - 0.5f) * 2f
            drawLine(Brush.verticalGradient(listOf(lluvia.copy(alpha = 0.22f * borde), lluvia.copy(alpha = 0.05f)), base, H + 1f), Offset(cx, base), Offset(cx - 2f, H + 1f), az.entre(1.2f, 2.4f))
        }
    }

    /**
     * El contorno de la torre: un trapecio blando (ancho abajo, tope plano que se tiende un poco al este) cuyo borde va
     * en bultos que salen hacia fuera, grandes en los costados y casi nada en el tope. Devuelve la forma y el centro de
     * cada bulto del costado.
     */
    private fun silueta(az: Azar, x0: Float, w: Float, base: Float, alto: Float): Pair<Path, List<Offset>> {
        fun q(x: Float, y: Float) = Offset(x0 + w * (x + az.entre(-0.015f, 0.015f)), base - alto * y)
        val borde = listOf(q(0f, 0f), q(-0.03f, 0.24f), q(0.04f, 0.46f), q(0.1f, 0.66f), q(0.2f, 0.84f), q(0.3f, 0.97f),
            q(0.55f, 1f), q(0.82f, 0.99f), q(1.06f, 0.95f), q(0.94f, 0.84f), q(0.99f, 0.64f), q(0.93f, 0.44f), q(1.02f, 0.22f), q(1f, 0f))
        val lomos = ArrayList<Offset>()
        val forma = Path().apply {
            moveTo(borde[0].x, borde[0].y)
            for (i in 1 until borde.size) {
                val a = borde[i - 1]; val b = borde[i]; val dx = b.x - a.x; val dy = b.y - a.y
                val largo = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(0.01f)
                val nx = dy / largo; val ny = -dx / largo                       // hacia fuera (el borde va contra reloj)
                val tope = i in 6..8
                val sale = if (tope) 0.18f else if (i == borde.size - 1) 0.2f else az.entre(0.42f, 0.6f)
                val h = largo * sale * 1.33f
                cubicTo(a.x + dx * 0.1f + nx * h, a.y + dy * 0.1f + ny * h, b.x - dx * 0.1f + nx * h, b.y - dy * 0.1f + ny * h, b.x, b.y)
                if (!tope) lomos += Offset((a.x + b.x) / 2f + nx * largo * sale * 0.5f, (a.y + b.y) / 2f + ny * largo * sale * 0.5f)
            }
            close()
        }
        return forma to lomos
    }
}
