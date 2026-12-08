package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.suave
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import kotlin.math.sqrt

/**
 * Los animales de la orilla, a escala y con volumen: los burros de la caravana (de 13 a 17 h) y las gaviotas posadas en el
 * caballete del cobertizo. Cada uno, de tres o cuatro masas con su color (el tronco con el anca, el cuello y la cabeza, las
 * patas, la carga), el lado en sombra y el vientre en sombra, las patas del lado de allá más oscuras, el filo de luz en el
 * lomo con el sol bajo; sin contorno. Su sombra va en la pasada de sombras ([sombras]).
 */
internal object AnimalesArcontes {
    /**
     * Los dos sitios (x, d en metros): el de cerca, en la arena entre las ánforas y la barca, y el de lejos, en el camino del
     * pueblo, delante de la casa rosa.
     */
    private val CERCA = Offset(-2.42f, 15.5f)
    private val LEJOS = Offset(-1.0f, 21f)

    /**
     * Uno o dos burros. Con dos: el de cerca ya descargado (sus ánforas son las que esperan al sol), con la albarda y la cabeza
     * baja, hocicando la arena; el de lejos, aún cargado con sus serones, camino del pueblo. Con uno: el de cerca, cargado y
     * parado, con la cabeza baja.
     */
    fun DrawScope.burros(v: VistaArcontes) {
        val n = EscenaArcontes.burros(v.m)
        if (n >= 2) burro(v, LEJOS, gacha = false, carga = true, paso = true)
        if (n >= 1) burro(v, CERCA, gacha = true, carga = n == 1, paso = false)
    }

    /** Una pata, de [de] (en el cuerpo) por la articulación [codo] hasta el casco en [pie]: gruesa arriba, fina abajo, el casco oscuro. */
    private fun DrawScope.pata(de: Offset, codo: Offset, pie: Offset, k: Float, color: Color, casco: Color, grueso: Float) {
        drawLine(color, de, codo, grueso * k, StrokeCap.Round)
        drawLine(color, codo, pie, grueso * 0.55f * k, StrokeCap.Round)
        drawLine(lerp(color, casco, 0.35f), Offset(pie.x, pie.y - 0.09f * k), pie, grueso * 0.62f * k, StrokeCap.Round)          // el menudillo
        drawLine(casco, Offset(pie.x, pie.y - 0.04f * k), pie, grueso * 0.7f * k, StrokeCap.Butt)
    }

    /**
     * Un burro de perfil hacia la derecha (hacia el pueblo), de 1 m a la cruz: el tronco con el anca redonda (el lomo claro,
     * el costado, el vientre en sombra); el cuello con su crin y la cabeza larga, de hocico claro, con las orejas; las cuatro
     * patas con su rodilla o su corvejón (las de allá, más oscuras); la cola; y la carga (los serones de caña con las bocas de
     * las ánforas) o, descargado, la albarda.
     */
    private fun DrawScope.burro(v: VistaArcontes, sitio: Offset, gacha: Boolean, carga: Boolean, paso: Boolean) {
        val pie = SitioArcontes.en(sitio.x, sitio.y); val k = SitioArcontes.porMetro(sitio.y)
        val p = v.pincel(pie.x, pie.y); val lejos = v.lejos(pie.y) * 0.8f
        fun q(u: Float, z: Float) = Offset(pie.x + u * k, pie.y - z * k)
        val pelo = ColorArcontes.BURRO
        val detras = (v.mediodia * 1.6f).coerceIn(0f, 1f)                         // a mediodía el sol va a la espalda: el costado, al sol
        val costado = lerp(p.frente(pelo, lejos), p.luz(pelo, lejos), 0.3f * detras)
        val lomo = p.arriba(lerp(pelo, ColorArcontes.LINO, 0.22f), lejos)
        val vientre = lerp(p.sombra(pelo, lejos), Color.Black, 0.12f)
        val alla = lerp(p.sombra(pelo, lejos), Color.Black, 0.28f)
        val claro = p.medio(lerp(pelo, ColorArcontes.LINO, 0.6f), lejos)
        val casco = lerp(vientre, Color.Black, 0.45f)
        // Las patas de allá (más oscuras): al paso, la de delante atrás y la de detrás adelante.
        val adelante = if (paso) 0.1f else 0f
        pata(q(0.3f, 0.62f), q(0.3f - adelante, 0.32f), q(0.28f - 1.6f * adelante, 0f), k, alla, casco, 0.13f)
        pata(q(-0.32f, 0.66f), q(-0.4f + adelante, 0.34f), q(-0.34f + 1.4f * adelante, 0f), k, alla, casco, 0.14f)
        // La cola, colgando del anca.
        drawPath(suave(listOf(q(-0.58f, 0.95f), q(-0.66f, 0.76f), q(-0.65f, 0.5f))), vientre, style = Stroke(0.045f * k, cap = StrokeCap.Round))
        drawOval(alla, Offset(q(-0.65f, 0.5f).x - 0.04f * k, q(-0.65f, 0.5f).y - 0.02f * k), Size(0.08f * k, 0.14f * k))
        // El tronco, con el anca redonda detrás y la cruz delante; la luz arriba, el vientre en sombra.
        val tronco = suave(listOf(q(-0.52f, 0.99f), q(-0.2f, 0.93f), q(0.2f, 0.94f), q(0.42f, 1.0f), q(0.58f, 0.9f), q(0.62f, 0.72f), q(0.48f, 0.55f), q(0.05f, 0.5f),
            q(-0.38f, 0.55f), q(-0.6f, 0.7f), q(-0.62f, 0.9f)), cerrar = true, tension = 0.45f)
        drawPath(tronco, Brush.verticalGradient(0f to lomo, 0.3f to costado, 0.72f to lerp(costado, vientre, 0.6f), 1f to vientre, startY = q(0f, 1.0f).y, endY = q(0f, 0.5f).y))
        drawOval(lerp(costado, lomo, 0.45f).a(0.6f), Offset(q(-0.6f, 0.99f).x, q(-0.6f, 0.99f).y), Size(0.38f * k, 0.3f * k))              // la grupa, al sol
        drawOval(lerp(costado, lomo, 0.3f).a(0.45f), Offset(q(0.3f, 0.98f).x, q(0.3f, 0.98f).y), Size(0.28f * k, 0.3f * k))                // la paletilla
        // El cuello con la crin y la cabeza: alta al paso; gacha, hocicando la arena.
        val nuca = if (gacha) Offset(0.84f, 0.42f) else Offset(0.84f, 1.22f)
        val hocico = if (gacha) Offset(0.93f, 0.1f) else Offset(1.12f, 0.94f)
        val cuello = if (gacha) suave(listOf(q(0.3f, 0.98f), q(0.6f, 0.86f), q(0.82f, 0.56f), q(0.9f, 0.4f), q(0.76f, 0.36f), q(0.6f, 0.58f), q(0.5f, 0.66f)), cerrar = true, tension = 0.4f)
            else suave(listOf(q(0.3f, 0.98f), q(0.6f, 1.16f), q(0.84f, 1.24f), q(0.92f, 1.1f), q(0.66f, 0.84f)), cerrar = true, tension = 0.35f)
        drawPath(cuello, Brush.verticalGradient(0f to lerp(costado, lomo, 0.3f), 1f to lerp(costado, vientre, 0.5f), startY = q(0f, 1.24f).y, endY = q(0f, 0.36f).y))
        val crin = if (gacha) listOf(q(0.32f, 1.01f), q(0.62f, 0.89f), q(0.84f, 0.58f)) else listOf(q(0.3f, 1.02f), q(0.6f, 1.19f), q(0.82f, 1.27f))
        drawPath(suave(crin), alla, style = Stroke(0.05f * k, cap = StrokeCap.Round))
        // La cabeza, larga, de la nuca al hocico, que es claro; el ojo.
        val dx = hocico.x - nuca.x; val dz = hocico.y - nuca.y; val l = sqrt(dx * dx + dz * dz); val nx = -dz / l; val nz = dx / l
        fun h(t: Float, s: Float) = q(nuca.x + dx * t + nx * s, nuca.y + dz * t + nz * s)
        drawPath(suave(listOf(h(0f, 0.1f), h(0.55f, 0.085f), h(1f, 0.06f), h(1.04f, 0f), h(1f, -0.06f), h(0.5f, -0.08f), h(0f, -0.09f)), cerrar = true, tension = 0.4f),
            Brush.linearGradient(listOf(lerp(costado, lomo, 0.25f), lerp(costado, vientre, 0.35f)), h(0f, 0.1f), h(0f, -0.09f)))
        drawOval(claro, Offset(h(0.88f, 0f).x - 0.07f * k, h(0.88f, 0f).y - 0.06f * k), Size(0.14f * k, 0.12f * k))
        drawCircle(lerp(vientre, Color.Black, 0.5f), 0.02f * k, h(0.28f, 0.03f))
        // Las orejas, largas: al paso, adelante; gacha, caídas a los lados.
        val oreja = if (gacha) Offset(0.16f, 0.12f) else Offset(-0.06f, 0.27f)
        for ((d, o) in listOf(-0.03f to 0f, 0.04f to 0.05f)) drawLine(if (o == 0f) alla else lerp(costado, lomo, 0.2f), q(nuca.x + d, nuca.y + 0.02f), q(nuca.x + d + oreja.x + o, nuca.y + oreja.y), 0.065f * k, StrokeCap.Round)
        // Las patas de acá, con su rodilla y su corvejón: al paso, la de delante adelante y la de detrás atrás.
        pata(q(0.42f, 0.64f), q(0.44f + adelante, 0.33f), q(0.44f + 1.8f * adelante, 0f), k, lerp(costado, vientre, 0.4f), casco, 0.14f)
        pata(q(-0.42f, 0.7f), q(-0.5f - adelante, 0.34f), q(-0.46f - 1.2f * adelante, 0f), k, lerp(costado, vientre, 0.4f), casco, 0.15f)
        // El muslo de acá, que tapa el arranque de la pata.
        drawOval(lerp(costado, vientre, 0.25f), Offset(q(-0.58f, 0.88f).x, q(-0.58f, 0.88f).y), Size(0.3f * k, 0.3f * k))
        if (carga) seron(p, lejos, ::q, detras) else albarda(p, lejos, ::q)
        // Con el sol bajo, el filo de luz en el lomo.
        val bajo = (1f - v.l.solAltura / 0.55f).coerceIn(0f, 1f) * v.r.fuerza
        if (bajo > 0.03f) drawPath(suave(listOf(q(-0.6f, 0.92f), q(-0.5f, 0.99f), q(-0.3f, 0.95f))), lerp(v.l.solColor, Color.White, 0.4f).a(0.8f * bajo), style = Stroke(0.035f * k, cap = StrokeCap.Round))
    }

    /** La albarda del descargado: una manta parda doblada sobre el lomo, con su raya granate y la cincha. */
    private fun DrawScope.albarda(p: Pincel, lejos: Float, q: (Float, Float) -> Offset) {
        val manta = lerp(ColorArcontes.TIERRA, ColorArcontes.BREA, 0.25f)
        drawPath(suave(listOf(q(-0.3f, 1.0f), q(0.24f, 1.02f), q(0.26f, 0.78f), q(-0.28f, 0.76f)), cerrar = true, tension = 0.25f),
            Brush.verticalGradient(listOf(p.arriba(manta, lejos), p.frente(manta, lejos), p.sombra(manta, lejos)), q(0f, 1.02f).y, q(0f, 0.76f).y))
        drawLine(p.medio(ColorArcontes.GRANATE, lejos), q(-0.29f, 0.84f), q(0.25f, 0.85f), 0.04f * (q(0f, 0f).y - q(0f, 1f).y), StrokeCap.Butt)
        drawLine(p.sombra(ColorArcontes.CEDRO, lejos), q(0.1f, 0.77f), q(0.12f, 0.53f), 0.03f * (q(0f, 0f).y - q(0f, 1f).y))
    }

    /** Los serones de caña: el de acá, colgando hasta medio costado; del de allá, solo el borde por encima del lomo; dos bocas de ánfora. */
    private fun DrawScope.seron(p: Pincel, lejos: Float, q: (Float, Float) -> Offset, detras: Float) {
        val cana = ColorArcontes.CANA; val k = q(0f, 0f).y - q(0f, 1f).y
        drawPath(suave(listOf(q(-0.3f, 1.12f), q(0.22f, 1.12f), q(0.2f, 1.0f), q(-0.28f, 1.0f)), cerrar = true, tension = 0.2f), p.sombra(cana, lejos))
        val barro = ColorArcontes.BARRO_ROJO
        for (u in listOf(-0.16f, 0.08f)) {
            drawLine(p.medio(barro, lejos), q(u, 1.06f), q(u + 0.02f, 1.24f), 0.09f * k, StrokeCap.Round)
            drawLine(p.luz(barro, lejos).a(0.7f), q(u - 0.025f, 1.08f), q(u - 0.01f, 1.22f), 0.03f * k, StrokeCap.Round)
        }
        val cercano = suave(listOf(q(-0.36f, 1.06f), q(0.28f, 1.06f), q(0.25f, 0.62f), q(0.0f, 0.55f), q(-0.33f, 0.62f)), cerrar = true, tension = 0.25f)
        drawPath(cercano, Brush.verticalGradient(0f to p.arriba(cana, lejos), 0.35f to lerp(p.frente(cana, lejos), p.luz(cana, lejos), 0.5f * detras), 1f to p.sombra(cana, lejos), startY = q(0f, 1.06f).y, endY = q(0f, 0.55f).y))
        for (z in listOf(0.95f, 0.84f, 0.73f)) drawLine(p.sombra(cana, lejos).a(0.45f), q(-0.34f, z), q(0.26f, z), 0.022f * k)
        drawLine(p.luz(cana, lejos).a(0.6f), q(-0.36f, 1.06f), q(0.28f, 1.06f), 0.03f * k)
    }

    /** La sombra de cada burro en la tierra: la de contacto bajo los cascos y la del cuerpo, corrida del lado contrario al sol. */
    fun DrawScope.sombras(v: VistaArcontes, c: Color) {
        val n = EscenaArcontes.burros(v.m); val r = v.r
        val sitios = if (n >= 2) listOf(CERCA, LEJOS) else if (n == 1) listOf(CERCA) else emptyList()
        for (sitio in sitios) {
            val pie = SitioArcontes.en(sitio.x, sitio.y); val k = SitioArcontes.porMetro(sitio.y)
            val s = 1f - v.sombra.en(pie.x, pie.y); if (s < 0.05f) continue
            drawOval(c.a(s), Offset(pie.x - 0.62f * k, pie.y - 0.06f * k), Size(1.24f * k, 0.13f * k))
            for (u in listOf(-0.46f, -0.34f, 0.3f, 0.44f)) drawOval(c.a(s), Offset(pie.x + (u - 0.09f) * k, pie.y - 0.03f * k), Size(0.18f * k, 0.07f * k))
            val corre = Offset(r.ax * 0.75f * k, r.ay * 0.75f * k)
            drawOval(c.a(0.75f * s), Offset(pie.x + corre.x - 0.7f * k, pie.y + corre.y - 0.1f * k), Size(1.4f * k, 0.2f * k))
        }
    }

    /**
     * Una gaviota posada, de perfil hacia [m] (1, la derecha; −1, la izquierda), con los pies en [pie] y [largo] de pico a
     * cola: el cuerpo blanco (más claro arriba, el vientre en sombra), el manto gris de las alas con la punta negra, la
     * cabeza redonda y el pico amarillo.
     */
    fun DrawScope.gaviota(p: Pincel, lejos: Float, pie: Offset, largo: Float, m: Float, gacha: Boolean) {
        val L = largo
        fun q(x: Float, y: Float) = Offset(pie.x + x * L * m, pie.y - y * L)
        val blanco = p.luz(ColorArcontes.SAL, lejos); val sombra = p.sombra(ColorArcontes.SAL, lejos)
        val manto = p.medio(lerp(ColorArcontes.PLOMO, ColorArcontes.SAL, 0.45f), lejos)
        drawLine(p.medio(ColorArcontes.BARRO_ROJO, lejos), q(0.02f, 0.1f), q(0.03f, 0f), 0.06f * L, StrokeCap.Round)
        val cuerpo = suave(listOf(q(0.3f, 0.3f), q(0.05f, 0.38f), q(-0.3f, 0.34f), q(-0.56f, 0.3f), q(-0.4f, 0.18f), q(0f, 0.1f), q(0.26f, 0.16f)), cerrar = true, tension = 0.45f)
        drawPath(cuerpo, Brush.verticalGradient(0f to blanco, 0.55f to blanco, 1f to sombra, startY = q(0f, 0.38f).y, endY = q(0f, 0.1f).y))
        val ala = suave(listOf(q(0.2f, 0.33f), q(-0.1f, 0.37f), q(-0.58f, 0.31f), q(-0.36f, 0.22f), q(0.08f, 0.24f)), cerrar = true, tension = 0.4f)
        drawPath(ala, manto)
        drawPath(suave(listOf(q(-0.58f, 0.31f), q(-0.42f, 0.27f), q(-0.4f, 0.22f)), cerrar = true), lerp(ColorArcontes.BREA, manto, 0.2f))
        val cabeza = if (gacha) q(0.3f, 0.36f) else q(0.34f, 0.44f)
        drawCircle(blanco, 0.12f * L, cabeza)
        drawLine(ColorArcontes.LLAMA, cabeza + Offset(0.1f * L * m, 0.01f * L), cabeza + Offset(0.24f * L * m, 0.03f * L), 0.045f * L, StrokeCap.Round)
        drawCircle(ColorArcontes.BREA.a(0.8f), 0.025f * L, cabeza + Offset(0.04f * L * m, -0.02f * L))
    }
}
