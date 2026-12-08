package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_ARRIBA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.trazo

/**
 * Lo alto de París, que es el hito del cuadro **[Diseño propio]**: **la mansarda** (la brisis de pizarra, casi vertical y
 * oscura, con sus buhardillas de piedra; encima, el cinc claro con su filo de luz) y **las chimeneas** (el macizo de la
 * medianera con su fila de cañones de barro). Lo usan las casas de la calle y las de más allá del solar.
 */
internal object TejadosNouveau {
    private val C = ColorNouveau

    /**
     * Una mansarda sobre la cornisa que va de [a0] a [a1] (a la altura de la cornisa), de [techo] m de alto, que se mete
     * hacia [dentro] (en la planta, unitario) con su cara mirando por [n]: la brisis hasta tres cuartos del alto, con
     * [buhardillas] buhardillas repartidas; el cinc hasta arriba, y el filo de luz donde se doblan.
     */
    fun DrawScope.mansarda(v: MiradaNouveau, a0: V3, a1: V3, dentro: Offset, techo: Float, n: V3, lejos: Float, muro: Color, buhardillas: Int) {
        val quiebre = 0.72f * techo
        fun mete(a: V3, d: Float, y: Float) = V3(a.x + dentro.x * d, a.y + y, a.z + dentro.y * d)
        // La pizarra y el cinc se aclaran con la lejanía, pero menos que las fachadas: el remate se tiene que leer.
        val brisis = lerp(v.cara(C.PIZARRA, V3(n.x * 0.95f, 0.3f, n.z * 0.95f), 0.5f * lejos), C.NOCHE, 0.18f)
        // El día de la helada, la escarcha blanquea el cinc.
        val cinc = lerp(v.cara(C.CINC, V3(n.x * 0.25f, 0.97f, n.z * 0.25f), 0.6f * lejos), v.l.tono(C.ESCARCHA, lejos), 0.55f * v.escarcha)
        drawPath(trazo(a0, a1, mete(a1, 0.35f, quiebre), mete(a0, 0.35f, quiebre)), brisis)
        drawPath(trazo(mete(a0, 0.35f, quiebre), mete(a1, 0.35f, quiebre), mete(a1, 1.6f, techo), mete(a0, 1.6f, techo)), cinc)
        drawLine(lerp(cinc, v.l.tono(Color.White, lejos), 0.45f).nv(0.9f), p(mete(a0, 0.35f, quiebre)), p(mete(a1, 0.35f, quiebre)), 0.9f)
        drawLine(lerp(cinc, v.l.tono(Color.White, lejos), 0.3f).nv(0.7f), p(mete(a0, 1.6f, techo)), p(mete(a1, 1.6f, techo)), 0.7f)
        // Las buhardillas: el frente de piedra con su ventana oscura y su frontoncillo.
        if (buhardillas <= 0) return
        val piedra = lerp(muro, Color.White, 0.08f); val hueco = lerp(brisis, C.NOCHE, 0.35f)
        val luz = if (v.noche > 0.4f) C.LAMPARA else hueco
        for (i in 0 until buhardillas) {
            val f = (i + 0.5f) / buhardillas
            val b = V3(a0.x + (a1.x - a0.x) * f, a0.y, a0.z + (a1.z - a0.z) * f)
            val ux = (a1.x - a0.x); val uz = (a1.z - a0.z); val l = kotlin.math.hypot(ux, uz)
            fun en(s: Float, y: Float) = V3(b.x + ux / l * s + dentro.x * 0.1f, b.y + y, b.z + uz / l * s + dentro.y * 0.1f)
            drawPath(trazo(en(-0.5f, 0.15f), en(0.5f, 0.15f), en(0.5f, 1.45f), en(0f, 1.85f), en(-0.5f, 1.45f)), piedra)
            val enciende = v.noche > 0.4f && (i * 7 + buhardillas) % 5 == 2
            drawPath(trazo(en(-0.3f, 0.3f), en(0.3f, 0.3f), en(0.3f, 1.3f), en(-0.3f, 1.3f)), if (enciende) luz.nv(0.8f * v.noche) else hueco)
        }
    }

    /**
     * Un macizo de chimeneas de pie en [base] (su arista de abajo, la de cerca), de [ancho] m a lo largo de [eje] (en la
     * planta, unitario) y [grueso] m de fondo, que sube [alto] m; encima, [canones] cañones de barro. Se ve su cara de
     * delante (la que mira a quien mira), su costado si da a la calle, y el filo de luz de arriba.
     */
    fun DrawScope.chimenea(v: MiradaNouveau, base: V3, eje: Offset, ancho: Float, grueso: Float, alto: Float, canones: Int, lejos: Float) {
        val cuerpo = lerp(C.PIEDRA_CALIDA, C.TABLA, 0.3f)
        val frente = v.cara(cuerpo, CamaraNouveau.N_FRENTE, 0.6f * lejos)
        val costado = v.cara(cuerpo, V3(-eje.x, 0f, -eje.y), 0.6f * lejos)
        fun en(s: Float, d: Float, y: Float) = V3(base.x + eje.x * s, base.y + y, base.z + eje.y * s + d)
        drawPath(trazo(en(0f, 0f, 0f), en(ancho, 0f, 0f), en(ancho, 0f, alto), en(0f, 0f, alto)), frente)
        drawPath(trazo(en(0f, 0f, 0f), en(0f, grueso, 0f), en(0f, grueso, alto), en(0f, 0f, alto)), costado)
        drawLine(v.cara(lerp(cuerpo, Color.White, 0.3f), N_ARRIBA, lejos), p(en(0f, 0f, alto)), p(en(ancho, 0f, alto)), 0.8f)
        // La faja de arriba (el remate) y los cañones de barro, de alturas un poco distintas.
        drawLine(lerp(frente, C.NOCHE, 0.25f).nv(0.7f), p(en(0f, 0f, alto - 0.25f)), p(en(ancho, 0f, alto - 0.25f)), 0.6f)
        val barro = v.cara(lerp(C.ROJO, C.PIEDRA_CALIDA, 0.35f), CamaraNouveau.N_FRENTE, 0.6f * lejos)
        for (i in 0 until canones) {
            val s = ancho * (i + 0.5f) / canones; val h = 0.45f + 0.12f * ((i * 5) % 3)
            drawPath(trazo(en(s - 0.09f, 0.1f, alto), en(s + 0.09f, 0.1f, alto), en(s + 0.08f, 0.1f, alto + h), en(s - 0.08f, 0.1f, alto + h)), barro)
        }
    }
}
