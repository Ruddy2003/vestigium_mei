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
 * Los animales de la orilla, a escala y con volumen: los burros cargados, camino del pueblo (de 13 a 17 h), y las gaviotas
 * posadas en el caballete del cobertizo. Cada uno, de tres o cuatro masas con su color (el tronco, el cuello y la cabeza,
 * las patas, la carga), el lado en sombra y el vientre en sombra, las patas del lado de allá más oscuras, el filo de luz
 * en el lomo con el sol bajo; sin contorno. Su sombra va en la pasada de sombras ([sombras]).
 */
internal object AnimalesArcontes {
    /**
     * Dónde va cada burro (x, d en metros), en fila de la puerta del cobertizo hacia el pueblo: el de delante del todo es el
     * último de la fila; y cómo lleva la cabeza y las orejas cada uno.
     */
    private val BURROS = listOf(Offset(-5f, 15f), Offset(-3.9f, 17.6f), Offset(-2.6f, 19.8f))
    private val CABEZA = floatArrayOf(-0.03f, 0.07f, -0.16f)                     // a medias, alta y atenta, gacha
    private val OREJAS = floatArrayOf(-0.04f, 0.1f, -0.12f)                      // a medias, adelante, atrás

    fun DrawScope.burros(v: VistaArcontes) {
        val n = EscenaArcontes.burros(v.m)
        for (i in n - 1 downTo 0) burro(v, BURROS[i], CABEZA[i], OREJAS[i])
    }

    /**
     * Un burro de perfil hacia la derecha (hacia el pueblo), de 1 m a la cruz: el tronco (el lomo claro, el costado, el
     * vientre en sombra) con el anca; el cuello con su crin y la cabeza larga, de hocico claro, con las orejas; las cuatro
     * patas (las de allá, más oscuras) y la cola; y la carga, un serón de caña con una ánfora tumbada encima.
     */
    private fun DrawScope.burro(v: VistaArcontes, sitio: Offset, cabeza: Float, orejas: Float) {
        val pie = SitioArcontes.en(sitio.x, sitio.y); val k = SitioArcontes.porMetro(sitio.y)
        val p = v.pincel(pie.x, pie.y); val lejos = v.lejos(pie.y) * 0.8f
        fun q(u: Float, z: Float) = Offset(pie.x + u * k, pie.y - z * k)
        val pelo = ColorArcontes.BURRO
        val detras = (v.mediodia * 1.6f).coerceIn(0f, 1f)                         // a mediodía el sol va a la espalda: el costado, al sol
        val costado = lerp(p.frente(pelo, lejos), p.luz(pelo, lejos), 0.55f * detras)
        val lomo = p.arriba(lerp(pelo, ColorArcontes.LINO, 0.18f), lejos)
        val vientre = lerp(p.sombra(pelo, lejos), Color.Black, 0.12f)
        val alla = lerp(p.sombra(pelo, lejos), Color.Black, 0.3f)
        val claro = p.medio(lerp(pelo, ColorArcontes.LINO, 0.6f), lejos)
        val g = 0.08f * k
        // Las patas de allá y la cola.
        drawLine(alla, q(-0.36f, 0.64f), q(-0.41f, 0.03f), g, StrokeCap.Round)
        drawLine(alla, q(0.37f, 0.62f), q(0.32f, 0.03f), g, StrokeCap.Round)
        drawPath(suave(listOf(q(-0.6f, 0.92f), q(-0.69f, 0.72f), q(-0.67f, 0.5f))), vientre, style = Stroke(0.04f * k, cap = StrokeCap.Round))
        drawOval(alla, Offset(q(-0.67f, 0.5f).x - 0.035f * k, q(-0.67f, 0.5f).y - 0.02f * k), Size(0.07f * k, 0.12f * k))
        // El tronco, con su anca.
        val tronco = suave(listOf(q(-0.5f, 1.01f), q(-0.05f, 0.95f), q(0.36f, 1f), q(0.56f, 0.93f), q(0.65f, 0.76f), q(0.52f, 0.58f), q(0.05f, 0.52f),
            q(-0.4f, 0.57f), q(-0.63f, 0.72f), q(-0.64f, 0.91f)), cerrar = true, tension = 0.45f)
        drawPath(tronco, Brush.verticalGradient(0f to lomo, 0.3f to costado, 0.7f to lerp(costado, vientre, 0.55f), 1f to vientre, startY = q(0f, 1.01f).y, endY = q(0f, 0.52f).y))
        drawOval(lerp(costado, lomo, 0.35f).a(0.55f), Offset(q(-0.6f, 0.98f).x, q(-0.6f, 0.98f).y), Size(0.36f * k, 0.3f * k))
        // Las patas de acá, con el casco oscuro.
        for ((u0, u1) in listOf(-0.46f to -0.5f, 0.46f to 0.49f)) {
            drawLine(lerp(costado, vientre, 0.45f), q(u0, 0.66f), q(u1, 0.03f), g * 1.05f, StrokeCap.Round)
            drawLine(lerp(vientre, Color.Black, 0.3f), q(u1, 0.08f), q(u1 + 0.01f, 0.01f), g * 1.1f, StrokeCap.Round)
        }
        // El cuello y la crin.
        val c = cabeza
        val cuello = suave(listOf(q(0.28f, 1f), q(0.6f, 1.18f + c * 0.5f), q(0.84f, 1.24f + c), q(0.9f, 1.1f + c), q(0.66f, 0.86f)), cerrar = true, tension = 0.35f)
        drawPath(cuello, Brush.verticalGradient(0f to lerp(costado, lomo, 0.3f), 1f to lerp(costado, vientre, 0.5f), startY = q(0f, 1.24f + c).y, endY = q(0f, 0.86f).y))
        drawPath(suave(listOf(q(0.3f, 1.03f), q(0.6f, 1.2f + c * 0.5f), q(0.82f, 1.27f + c))), alla, style = Stroke(0.045f * k, cap = StrokeCap.Round))
        // La cabeza, larga: de la nuca al hocico, que es claro.
        val nuca = Offset(0.84f, 1.22f + c); val hocico = Offset(1.13f, 0.92f + 1.6f * c)
        val dx = hocico.x - nuca.x; val dz = hocico.y - nuca.y; val l = sqrt(dx * dx + dz * dz); val nx = -dz / l; val nz = dx / l
        fun h(t: Float, s: Float) = q(nuca.x + dx * t + nx * s, nuca.y + dz * t + nz * s)
        drawPath(suave(listOf(h(0f, 0.1f), h(0.55f, 0.085f), h(1f, 0.06f), h(1.04f, 0f), h(1f, -0.06f), h(0.5f, -0.08f), h(0f, -0.09f)), cerrar = true, tension = 0.4f),
            Brush.verticalGradient(0f to lerp(costado, lomo, 0.25f), 1f to lerp(costado, vientre, 0.4f), startY = h(0f, 0.1f).y, endY = h(1f, -0.06f).y))
        drawOval(claro, Offset(h(0.88f, 0f).x - 0.07f * k, h(0.88f, 0f).y - 0.06f * k), Size(0.14f * k, 0.12f * k))
        drawCircle(lerp(vientre, Color.Black, 0.5f), 0.018f * k, h(0.28f, 0.03f))
        // Las orejas, largas.
        for ((d, o) in listOf(-0.02f to 0f, 0.05f to 0.04f)) drawLine(if (o == 0f) alla else lerp(costado, lomo, 0.2f), q(nuca.x + d, nuca.y + 0.02f), q(nuca.x - 0.1f + d + orejas + o, nuca.y + 0.27f), 0.06f * k, StrokeCap.Round)
        // La carga: el serón de caña al costado y una ánfora tumbada encima, de través.
        val cana = ColorArcontes.CANA
        val seron = suave(listOf(q(-0.34f, 1.05f), q(0.22f, 1.05f), q(0.2f, 0.66f), q(-0.06f, 0.6f), q(-0.32f, 0.66f)), cerrar = true, tension = 0.25f)
        drawPath(seron, Brush.verticalGradient(0f to p.arriba(cana, lejos), 0.35f to lerp(p.frente(cana, lejos), p.luz(cana, lejos), 0.5f * detras), 1f to p.sombra(cana, lejos), startY = q(0f, 1.05f).y, endY = q(0f, 0.6f).y))
        for (z in listOf(0.94f, 0.82f, 0.71f)) drawLine(p.sombra(cana, lejos).a(0.45f), q(-0.32f, z), q(0.2f, z), 0.025f * k)
        val barro = ColorArcontes.BARRO_ROJO
        val anfora = suave(listOf(q(-0.52f, 1.12f), q(-0.2f, 1.2f), q(0.18f, 1.18f), q(0.34f, 1.12f), q(0.18f, 1.05f), q(-0.2f, 1.04f)), cerrar = true, tension = 0.4f)
        drawPath(anfora, Brush.verticalGradient(0f to p.luz(barro, lejos), 0.45f to p.medio(barro, lejos), 1f to p.sombra(barro, lejos), startY = q(0f, 1.2f).y, endY = q(0f, 1.04f).y))
        // Con el sol bajo, el filo de luz en el lomo.
        val bajo = (1f - v.l.solAltura / 0.55f).coerceIn(0f, 1f) * v.r.fuerza
        if (bajo > 0.03f) drawPath(suave(listOf(q(-0.62f, 0.93f), q(-0.5f, 1.01f), q(-0.36f, 1.0f))), lerp(v.l.solColor, Color.White, 0.4f).a(0.8f * bajo), style = Stroke(0.03f * k, cap = StrokeCap.Round))
    }

    /** La sombra de cada burro en la tierra: la de contacto, bajo las patas, y la del cuerpo, corrida del lado contrario al sol. */
    fun DrawScope.sombras(v: VistaArcontes, c: Color) {
        val n = EscenaArcontes.burros(v.m); val r = v.r
        for (i in 0 until n) {
            val sitio = BURROS[i]; val pie = SitioArcontes.en(sitio.x, sitio.y); val k = SitioArcontes.porMetro(sitio.y)
            val s = 1f - v.sombra.en(pie.x, pie.y); if (s < 0.05f) continue
            drawOval(c.a(s), Offset(pie.x - 0.62f * k, pie.y - 0.07f * k), Size(1.24f * k, 0.16f * k))
            val corre = Offset(r.ax * 0.75f * k, r.ay * 0.75f * k)
            drawOval(c.a(0.8f * s), Offset(pie.x + corre.x - 0.68f * k, pie.y + corre.y - 0.1f * k), Size(1.36f * k, 0.2f * k))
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
