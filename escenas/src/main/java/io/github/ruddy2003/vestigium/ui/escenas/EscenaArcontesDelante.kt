package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.SitioArcontes.en
import io.github.ruddy2003.vestigium.ui.escenas.SitioArcontes.porMetro
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.cerrado
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.suave
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Cosa
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombraArrojada
import io.github.ruddy2003.vestigium.vidas.Azar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Lo de delante, visto a la altura de los ojos ([SitioArcontes.en]): las tres tinas de salmuera (de piedra revocada, con
 * su brocal grueso, la costra de sal y la salmuera que copia el cielo y el palo que tiene detrás; la del rincón, cortada
 * por los bordes), un saco de arpillera de pie y atado, otro abierto con su montón de sal gris clara derramada y la
 * piedra de moler; la piedra de abrir, una laja de basalto con su canto sobre un poyo, mojada, con escamas en racimos, el
 * cuchillo, dos peces de plata y el cesto de junco; y una estera enrollada. Todo en metros: x a la derecha del eje, d de frente, z de alto.
 */
internal object DelanteArcontes {
    // La piedra de abrir: la laja (de x0 a x1, de d0 a d1, la cara de arriba a z) y su poyo.
    private const val PX0 = -0.95f; private const val PX1 = 0.12f; private const val PD0 = 3.5f; private const val PD1 = 4.25f
    private const val PZ = 0.58f; private const val GROSOR = 0.13f

    /**
     * Las tinas, medio hundidas: x, d (el centro) y el radio de fuera, en metros. La primera, la del rincón, cortada por los
     * bordes; la segunda, bajo el cañizo de cerca (se ve por debajo de la estera).
     */
    val TINAS = listOf(floatArrayOf(-2.1f, 3.35f, 0.6f), floatArrayOf(-3.2f, 6.6f, 0.75f))
    private const val BROCAL = 0.28f; private const val MURO = 0.17f; private const val SALMUERA = 0.17f

    /** El saco de pie (x, d, radio, alto), el abierto y la piedra de moler (x, d). Uno solo de pie: el suelo, libre. */
    private val SACOS = listOf(floatArrayOf(-1.85f, 4.55f, 0.21f, 0.62f))
    private val ABIERTO = floatArrayOf(-0.95f, 3.6f, 0.23f, 0.4f)
    private val MOLER = floatArrayOf(-0.45f, 3.25f)

    private val PLASTE = Color(0xFF8C7E66)                                       // el revoque de cal, sucio y tibio: la sal es lo blanco
    private val ARPILLERA = Color(0xFF9A845E)                                    // la arpillera de cáñamo, parda clara

    // ---------------------------------------------------------------- El orden

    /** Las tinas que quedan detrás del cañizo de cerca (se ven por debajo de él). */
    fun DrawScope.tinasDelFondo(v: VistaArcontes) {
        tina(v, TINAS[1], tapada = EscenaArcontes.provisional(v.m))
    }

    /** Lo de delante del cañizo de cerca, de atrás adelante. */
    fun DrawScope.cosas(v: VistaArcontes) {
        for (s in SACOS) saco(v, s)
        estera(v)
        piedra(v)
        val sal = ObjetosArcontes.elCuadroPinta(v.m, "sal")                       // el día de la sal, el saco abierto y la muela son los del objeto
        if (sal) abierto(v)
        objetos(v)
        if (sal) moler(v)
        tina(v, TINAS[0], tapada = false)
    }

    // ---------------------------------------------------------------- Las tinas

    /** Un anillo de [n] puntos a la altura [z]: de [a0] a [a1] (radianes; 0 a la derecha, −π/2 delante). */
    private fun arco(x: Float, d: Float, r: Float, z: Float, a0: Float, a1: Float, n: Int): List<Offset> =
        (0..n).map { i -> val a = a0 + (a1 - a0) * i / n; en(x + r * cos(a), d + r * sin(a), z) }

    private fun elipse(x: Float, d: Float, r: Float, z: Float): Path = cerrado(arco(x, d, r, z, 0f, 2f * PI.toFloat(), 40).dropLast(1))

    /**
     * Una tina de salmuera: el muro de fuera (revoque de cal gris, con la sal que sube y un desconchón que enseña el
     * basalto), el brocal grueso con su costra blanca, la pared de dentro en sombra y la salmuera turbia, que copia el cielo
     * y el palo que tenga detrás. Tapada con una estera en el cuadro provisional.
     */
    private fun DrawScope.tina(v: VistaArcontes, t: FloatArray, tapada: Boolean) {
        val (x, d, r) = Triple(t[0], t[1], t[2])
        val pie = en(x, d - r); val p = v.pincel(pie.x, pie.y); val k = porMetro(d)
        val az = Azar((x * 100f).toLong() * 31L + d.toLong())
        val pi = PI.toFloat()
        // El muro de fuera: la mitad de delante del brocal y la del suelo.
        val arriba = arco(x, d, r, BROCAL, 0f, -pi, 22); val abajo = arco(x, d, r, 0f, -pi, 0f, 22)
        val muro = cerrado(arriba + abajo)
        val izq = arriba.last().x; val der = arriba.first().x
        val claro = if (p.solALaDerecha) listOf(p.sombra(PLASTE), p.medio(PLASTE), p.luz(PLASTE), p.medio(PLASTE)) else listOf(p.medio(PLASTE), p.luz(PLASTE), p.medio(PLASTE), p.sombra(PLASTE))
        drawPath(muro, Brush.horizontalGradient(claro, izq, der))
        clipPath(muro) {
            // La humedad del pie, la sal que sube y blanquea, el desconchón con el basalto y unas grietas.
            drawPath(cerrado(abajo + arco(x, d, r, 0.12f, 0f, -pi, 22)), p.sombra(lerp(PLASTE, ColorArcontes.TIERRA, 0.5f)).a(0.55f))
            repeat(9) {
                val a = az.entre(-pi * 0.95f, -pi * 0.05f); val q = en(x + r * cos(a), d + r * sin(a), az.entre(0.22f, 0.4f))
                mancha(q, k * az.entre(0.05f, 0.12f), k * az.entre(0.03f, 0.07f), p.medio(ColorArcontes.SAL), 0.3f)
            }
            val a0 = az.entre(-2.2f, -1.2f); val q0 = en(x + r * cos(a0), d + r * sin(a0), 0.2f)
            val hueco = suave(listOf(q0 + Offset(-0.12f * k, -0.04f * k), q0 + Offset(0.02f * k, -0.09f * k), q0 + Offset(0.13f * k, -0.02f * k),
                q0 + Offset(0.08f * k, 0.07f * k), q0 + Offset(-0.07f * k, 0.06f * k)), cerrar = true)
            drawPath(hueco, p.frente(ColorArcontes.BASALTO))
            drawPath(hueco, p.sombra(ColorArcontes.BREA).a(0.6f), style = Stroke(0.6f))
            for (j in 0 until 3) {
                val a = az.entre(-2.8f, -0.4f); val q = en(x + r * cos(a), d + r * sin(a), BROCAL - 0.02f)
                drawLine(p.sombra(PLASTE).a(0.55f), q, q + Offset(az.entre(-2f, 2f), 0.18f * k), 0.5f)
            }
        }
        // El brocal: la corona entera, del color del revoque al sol, con la sal pegada en costras.
        drawPath(elipse(x, d, r, BROCAL), lerp(p.arriba(PLASTE), p.medio(PLASTE), 0.7f))
        drawPath(cerrado(arriba), p.medio(PLASTE).a(0.5f), style = Stroke(0.7f))
        repeat(7) {
            val a = az.entre(0f, 2f * pi); val largo = az.entre(0.3f, 0.8f)
            val trozo = arco(x, d, r - MURO * az.entre(0.25f, 0.7f), BROCAL, a, a + largo, 6)
            drawPath(suave(trozo), lerp(lerp(p.medio(ColorArcontes.SAL), PLASTE, 0.3f), ColorArcontes.LUNA, 0.1f * v.noche).a(0.6f - 0.3f * v.noche), style = Stroke(k * 0.04f, cap = StrokeCap.Round))
        }
        // La boca: la pared de dentro, en sombra, y la salmuera.
        val boca = elipse(x, d, r - MURO, BROCAL)
        drawPath(boca, p.sombra(lerp(PLASTE, ColorArcontes.BARRO, 0.25f)))
        if (tapada) {
            drawPath(boca, p.arriba(lerp(ColorArcontes.CANA, ColorArcontes.TIERRA, 0.4f)))
            clipPath(boca) { for (i in -8..8) { val q = en(x + i * r / 8f, d, BROCAL); drawLine(p.sombra(ColorArcontes.CANA).a(0.5f), q + Offset(0f, -k * 0.3f), q + Offset(1.5f, k * 0.3f), 0.5f) } }
            return
        }
        clipPath(boca) {
            val l = v.l
            val agua = elipse(x, d, r - MURO, SALMUERA)
            val lejos = en(x, d + r, SALMUERA).y; val cerca = en(x, d - r, SALMUERA).y
            // Lo de lejos copia el cielo bajo; lo de cerca, el alto. Turbia: la mitad es su color propio.
            val turbia = lerp(ColorArcontes.LAGO_HONDO, ColorArcontes.BARRO, 0.3f)
            drawPath(agua, Brush.verticalGradient(0f to lerp(l.tono(turbia), l.bajo, 0.38f), 0.5f to lerp(l.tono(turbia), l.medio, 0.26f), 1f to lerp(l.tono(turbia), l.alto, 0.2f), startY = lejos, endY = cerca))
            // El palo que tiene detrás, del revés y temblando.
            if (d < 4f) {
                val palo = en(-2.5f, 4.4f).x
                for (j in 0 until 6) { val y = lejos + j * (cerca - lejos) * 0.12f; drawLine(lerp(ColorArcontes.BREA, l.tono(turbia), 0.3f).a(0.7f - j * 0.09f), Offset(palo + sin(j * 1.9f) * 0.8f, y), Offset(palo + sin(j * 1.9f + 1f) * 0.8f, y + (cerca - lejos) * 0.1f), 1.6f) }
            }
            // La línea de la salmuera en la pared del fondo, la costra que flota pegada al borde y un brillo.
            drawPath(suave(arco(x, d, r - MURO, SALMUERA, 0.15f, pi - 0.15f, 12)), p.medio(ColorArcontes.SAL).a(0.6f), style = Stroke(k * 0.025f))
            repeat(8) {
                val a = az.entre(0.2f, pi - 0.2f) + if (az.real() > 0.5f) pi else 0f; val q = en(x + (r - MURO * 1.6f) * cos(a), d + (r - MURO * 1.6f) * sin(a), SALMUERA)
                mancha(q, k * az.entre(0.05f, 0.11f), k * 0.012f + 0.3f, p.luz(ColorArcontes.SAL), 0.7f)
            }
            val brillo = if (v.noche > 0.4f) ColorArcontes.LUNA.a(0.12f * v.frio) else lerp(l.bajo, Color.White, 0.4f).a(0.3f)
            mancha(en(x + r * 0.15f, d + r * 0.35f, SALMUERA), k * r * 0.35f, k * 0.02f + 0.4f, brillo, 1f)
        }
        // El filo de dentro del brocal de delante, al sol; y de noche, la luna en el filo.
        drawPath(suave(arco(x, d, r - MURO, BROCAL, -0.2f, -pi + 0.2f, 14)), p.medio(lerp(PLASTE, ColorArcontes.SAL, 0.25f)).a(0.55f), style = Stroke(0.6f))
        if (v.noche > 0.3f) drawPath(suave(arco(x, d, r, BROCAL, -0.3f, -pi + 0.3f, 14)), ColorArcontes.LUNA.a(0.28f * v.frio * v.noche), style = Stroke(0.8f))
    }

    // ---------------------------------------------------------------- La sal

    /**
     * Un saco de arpillera parda, de pie y atado: panzudo, con la boca fruncida, la cuerda y las orejas de la tela; el tejido
     * se ve de cerca y por abajo lo blanquea la sal.
     */
    private fun DrawScope.saco(v: VistaArcontes, s: FloatArray) {
        val pie = en(s[0], s[1]); val k = porMetro(s[1]); val w = s[2] * k; val h = s[3] * k
        val p = v.pincel(pie.x, pie.y)
        val o = Offset(pie.x, pie.y)
        fun q(u: Float, t: Float) = o + Offset(u * w, -t * h)
        val luzA = if (p.solALaDerecha) listOf(p.sombra(ARPILLERA), p.medio(ARPILLERA), p.luz(ARPILLERA), p.medio(ARPILLERA)) else listOf(p.medio(ARPILLERA), p.luz(ARPILLERA), p.medio(ARPILLERA), p.sombra(ARPILLERA))
        // El cuerpo: ancho de abajo (se asienta), los hombros redondos y el cuello fruncido.
        val forma = suave(listOf(q(-1.02f, 0.02f), q(-1.08f, 0.3f), q(-0.98f, 0.6f), q(-0.7f, 0.78f), q(-0.26f, 0.84f), q(-0.18f, 0.9f), q(0.18f, 0.91f), q(0.27f, 0.85f),
            q(0.72f, 0.77f), q(1f, 0.58f), q(1.07f, 0.28f), q(1f, 0.02f), q(0f, -0.1f)), cerrar = true, tension = 0.45f)
        // La boca atada: la tela que sobra por encima de la cuerda, en pliegues.
        val oreja = suave(listOf(q(-0.17f, 0.9f), q(-0.34f, 1.02f), q(-0.2f, 1.1f), q(0.02f, 1.06f), q(0.2f, 1.12f), q(0.32f, 1.0f), q(0.17f, 0.91f)), cerrar = true, tension = 0.4f)
        drawPath(oreja, p.medio(ARPILLERA))
        drawLine(p.sombra(ARPILLERA).a(0.6f), q(0f, 0.92f), q(0.02f, 1.05f), 0.5f)
        drawPath(forma, Brush.horizontalGradient(luzA, o.x - w, o.x + w))
        clipPath(forma) {
            var u = -1.1f
            while (u < 1.1f) { drawLine(p.sombra(ARPILLERA).a(0.08f), q(u, -0.1f), q(u * 0.3f, 0.9f), 0.35f); u += 0.09f }
            // Los pliegues que bajan del cuello, la sombra de abajo y la sal pegada en el culo.
            for (u0 in listOf(-0.75f, -0.35f, 0.15f, 0.6f)) drawLine(p.sombra(ARPILLERA).a(0.45f), q(u0 * 0.25f, 0.86f), q(u0, 0.5f), 0.8f, StrokeCap.Round)
            drawLine(p.sombra(ARPILLERA).a(0.4f), q(0.05f, 0f), q(0.12f, 0.6f), 0.5f)                                                // la costura
            mancha(q(0f, 0.04f), w * 1.2f, h * 0.1f, p.luz(ColorArcontes.SAL), 0.4f)
            mancha(q(0f, -0.06f), w * 1.2f, h * 0.08f, p.sombra(ColorArcontes.BREA), 0.5f)
        }
        // La cuerda de la boca, con su nudo que cuelga.
        drawLine(lerp(p.sombra(ColorArcontes.CANA), ColorArcontes.BREA, 0.3f), q(-0.24f, 0.88f), q(0.26f, 0.9f), 1.3f, StrokeCap.Round)
        drawLine(p.medio(ColorArcontes.CANA), q(0.2f, 0.9f), q(0.3f, 0.72f), 0.7f, StrokeCap.Round)
        if (v.noche > 0.4f) { drawPath(forma, ColorArcontes.LUNA.a(0.1f * v.frio)); drawPath(oreja, ColorArcontes.LUNA.a(0.12f * v.frio)) }
    }

    /** El saco abierto: la boca vuelta hacia fuera, la sal gris clara dentro en montón y la que se ha derramado por delante. */
    private fun DrawScope.abierto(v: VistaArcontes) {
        val s = ABIERTO; val pie = en(s[0], s[1]); val k = porMetro(s[1]); val w = s[2] * k; val h = s[3] * k
        val p = v.pincel(pie.x, pie.y); val az = Azar(667L)
        val sal = lerp(lerp(ColorArcontes.SAL, ColorArcontes.PLOMO, 0.3f), ARPILLERA, 0.15f)                  // gris tibio: la sal no compite con el pueblo
        // Lo derramado, en abanico por el suelo hacia delante y a la derecha.
        val derrame = suave(listOf(pie + Offset(-w * 0.8f, 0f), pie + Offset(-w * 0.2f, w * 0.18f), pie + Offset(w * 0.6f, w * 0.34f), pie + Offset(w * 1.5f, w * 0.3f),
            pie + Offset(w * 1.9f, w * 0.12f), pie + Offset(w * 1.2f, -w * 0.05f), pie + Offset(w * 0.4f, -w * 0.08f)), cerrar = true)
        drawPath(derrame, p.medio(sal).a(0.85f))
        clipPath(derrame) { repeat(40) { drawCircle(p.medio(ColorArcontes.SAL).a(0.55f), az.entre(0.25f, 0.6f), pie + Offset(az.entre(-w, w * 2f), az.entre(-w * 0.1f, w * 0.35f))) } }
        repeat(14) { drawCircle(p.medio(sal), az.entre(0.25f, 0.5f), pie + Offset(az.entre(w * 1.6f, w * 2.6f), az.entre(-w * 0.05f, w * 0.3f))) }
        // El cuerpo, vencido: ancho de abajo, panzudo, con la tela que se hunde bajo la boca vuelta.
        val cuerpo = suave(listOf(pie + Offset(-w * 1.04f, 0f), pie + Offset(-w * 1.12f, -h * 0.4f), pie + Offset(-w * 0.96f, -h * 0.74f), pie + Offset(-w * 0.92f, -h * 0.9f),
            pie + Offset(0f, -h * 0.84f), pie + Offset(w * 0.94f, -h * 0.92f), pie + Offset(w * 1f, -h * 0.7f), pie + Offset(w * 1.12f, -h * 0.36f), pie + Offset(w * 1.02f, 0f), pie + Offset(0f, w * 0.12f)), cerrar = true, tension = 0.4f)
        drawPath(cuerpo, Brush.horizontalGradient(if (p.solALaDerecha) listOf(p.sombra(ARPILLERA), p.medio(ARPILLERA), p.luz(ARPILLERA), p.medio(ARPILLERA)) else listOf(p.medio(ARPILLERA), p.luz(ARPILLERA), p.medio(ARPILLERA), p.sombra(ARPILLERA)), pie.x - w, pie.x + w))
        clipPath(cuerpo) {
            var u = -1.1f; while (u < 1.1f) { drawLine(p.sombra(ARPILLERA).a(0.09f), pie + Offset(u * w, 2f), pie + Offset(u * w * 0.9f + 0.6f, -h), 0.35f); u += 0.08f }
            for ((u0, u1) in listOf(-0.8f to -0.45f, -0.2f to 0.05f, 0.5f to 0.25f, 0.85f to 0.6f)) drawLine(p.sombra(ARPILLERA).a(0.45f), pie + Offset(u0 * w, -h * 0.82f), pie + Offset(u1 * w, -h * 0.3f), 0.8f, StrokeCap.Round)
            mancha(pie + Offset(0f, -h * 0.05f), w * 1.2f, h * 0.12f, p.luz(ColorArcontes.SAL), 0.35f)
        }
        // La boca vuelta: un rollo de tela, y dentro el montón de sal.
        val boca = en(s[0], s[1], s[3]); val rx = w * 1.02f; val ry = rx * (SitioArcontes.OJO - s[3]) / s[1] * 0.92f
        drawOval(p.medio(lerp(ARPILLERA, ColorArcontes.TIERRA, 0.2f)), Offset(boca.x - rx, boca.y - ry), Size(2f * rx, 2f * ry))
        drawOval(p.sombra(ColorArcontes.BREA).a(0.6f), Offset(boca.x - rx * 0.86f, boca.y - ry * 0.8f), Size(2f * rx * 0.86f, 2f * ry * 0.8f))
        val monton = suave(listOf(boca + Offset(-rx * 0.84f, ry * 0.2f), boca + Offset(-rx * 0.5f, -ry * 1.4f), boca + Offset(rx * 0.05f, -ry * 2f), boca + Offset(rx * 0.55f, -ry * 1.3f),
            boca + Offset(rx * 0.84f, ry * 0.2f)), cerrar = true)
        drawPath(monton, Brush.horizontalGradient(if (p.solALaDerecha) listOf(p.sombra(sal), p.medio(sal)) else listOf(p.medio(sal), p.sombra(sal)), boca.x - rx, boca.x + rx))
        clipPath(monton) { repeat(24) { drawCircle(p.medio(ColorArcontes.SAL).a(0.5f), az.entre(0.3f, 0.6f), boca + Offset(az.entre(-rx, rx), az.entre(-ry * 2f, ry * 0.3f))) } }
        drawLine(p.luz(lerp(ARPILLERA, ColorArcontes.LINO, 0.4f)).a(0.7f), boca + Offset(-rx, 0f), boca + Offset(-rx * 0.4f, ry * 0.95f), 0.8f)
        if (v.noche > 0.4f) { drawPath(monton, ColorArcontes.LUNA.a(0.2f * v.frio)); drawPath(derrame, ColorArcontes.LUNA.a(0.18f * v.frio)) }
    }

    /** La piedra de moler, dos ruedas de basalto con el palo de la de arriba; empolvada de sal. */
    private fun DrawScope.moler(v: VistaArcontes) {
        val x = MOLER[0]; val d = MOLER[1]; val k = porMetro(d)
        val pie = en(x, d); val p = v.pincel(pie.x, pie.y)
        fun rueda(r: Float, z0: Float, z1: Float, color: Color) {
            val de = en(x, d, z0); val a = en(x, d, z1); val rx = r * k; val ry0 = rx * (SitioArcontes.OJO - z0) / d; val ry1 = rx * (SitioArcontes.OJO - z1) / d
            drawPath(cerrado(listOf(Offset(de.x - rx, de.y), Offset(a.x - rx, a.y), Offset(a.x + rx, a.y), Offset(de.x + rx, de.y))), p.frente(color))
            drawOval(p.frente(color), Offset(de.x - rx, de.y - ry0), Size(2f * rx, 2f * ry0))
            drawOval(p.arriba(lerp(color, ColorArcontes.PLOMO, 0.3f)), Offset(a.x - rx, a.y - ry1), Size(2f * rx, 2f * ry1))
        }
        rueda(0.21f, 0f, 0.09f, ColorArcontes.BASALTO)
        rueda(0.17f, 0.09f, 0.17f, lerp(ColorArcontes.BASALTO, ColorArcontes.PLOMO, 0.1f))
        val ojo = en(x, d, 0.17f)
        drawOval(p.sombra(ColorArcontes.BREA), Offset(ojo.x - 0.035f * k, ojo.y - 0.012f * k), Size(0.07f * k, 0.024f * k))
        val mango = en(x + 0.12f, d - 0.02f, 0.17f)
        drawLine(p.lado(ColorArcontes.CEDRO, alReves = true), mango, mango + Offset(0.6f, -0.2f * k), 0.035f * k, StrokeCap.Round)
        mancha(en(x, d, 0.17f), 0.16f * k, 0.03f * k, p.luz(ColorArcontes.SAL), 0.4f)
    }

    /** Una estera enrollada, tumbada junto a la piedra, con sus dos ataduras. */
    private fun DrawScope.estera(v: VistaArcontes) {
        val a = en(0.2f, 4.3f, 0.06f); val b = en(0.5f, 3.8f, 0.06f); val k = porMetro(4f)
        val p = v.pincel(b.x, b.y + 5f)
        drawLine(p.lado(ColorArcontes.CANA, alReves = true), a, b, 0.12f * k, StrokeCap.Round)
        drawLine(p.luz(ColorArcontes.CANA).a(0.7f), a + Offset(0f, -0.035f * k), b + Offset(0f, -0.035f * k), 0.03f * k, StrokeCap.Round)
        for (t in listOf(0.25f, 0.75f)) { val q = Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t); drawLine(p.sombra(ColorArcontes.BARRO), q + Offset(-0.5f, -0.06f * k), q + Offset(0.5f, 0.06f * k), 1f) }
        drawOval(p.sombra(lerp(ColorArcontes.CANA, ColorArcontes.TIERRA, 0.3f)), Offset(b.x - 0.04f * k, b.y - 0.06f * k), Size(0.08f * k, 0.12f * k))
        drawOval(p.medio(ColorArcontes.CANA), Offset(b.x - 0.025f * k, b.y - 0.04f * k), Size(0.05f * k, 0.08f * k), style = Stroke(0.5f))
    }

    // ---------------------------------------------------------------- La piedra de abrir

    /**
     * La piedra de abrir: una laja de basalto de 13 cm de canto sobre su poyo de piedras, la cara de arriba mojada (copia el
     * cielo hacia el fondo y brilla), las escamas en racimos donde se trabaja; el cuchillo, dos peces de plata y el cesto; o
     * de luto, el paño de saco echado encima.
     */
    private fun DrawScope.piedra(v: VistaArcontes) {
        val pie = en((PX0 + PX1) / 2f, PD0); val k = porMetro(PD0)
        val p = v.pincel(pie.x, pie.y, 0.75f * (lumbreDelObjeto(v)?.second ?: 0f))      // la lámpara del objeto, encima, la calienta
        val l = v.l; val az = Azar(665L)
        // El poyo: piedras de basalto puestas a hueso, metidas bajo la laja (que vuela un poco y le da sombra).
        val p0 = en(-0.8f, 3.62f, PZ - GROSOR); val p1 = en(-0.02f, 3.62f, 0f)
        drawRect(p.frente(ColorArcontes.BASALTO), Offset(p0.x, p0.y), Size(p1.x - p0.x, p1.y - p0.y))
        val filas = 4; val alto = (p1.y - p0.y) / filas
        for (f in 0 until filas) {
            var x = p0.x - az.entre(0f, 8f)
            while (x < p1.x) {
                val w = az.entre(9f, 17f); val y = p0.y + f * alto
                val piedra = suave(listOf(Offset(x + 1f, y + 1.2f), Offset(x + w - 1f, y + 0.8f), Offset(x + w - 0.4f, y + alto - 1f), Offset(x + 0.8f, y + alto - 0.6f)), cerrar = true, tension = 0.3f)
                clipPath(cerrado(listOf(p0, Offset(p1.x, p0.y), p1, Offset(p0.x, p1.y)))) {
                    drawPath(piedra, lerp(p.frente(ColorArcontes.BASALTO), p.arriba(ColorArcontes.PLOMO), az.entre(0.05f, 0.3f)))
                    drawLine(p.luz(ColorArcontes.BASALTO).a(0.5f), Offset(x + 1.5f, y + 1.4f), Offset(x + w - 1.5f, y + 1f), 0.6f)
                }
                x += w
            }
        }
        drawRect(Brush.verticalGradient(listOf(ColorArcontes.BREA.a(0.75f), Color.Transparent), p0.y, p0.y + 9f), Offset(p0.x, p0.y), Size(p1.x - p0.x, 9f))
        // La laja: el canto (de frente, desportillado) y la cara de arriba.
        val a = en(PX0, PD1, PZ); val b = en(PX1, PD1, PZ); val c = en(PX1, PD0, PZ); val d = en(PX0, PD0, PZ)
        val cb = en(PX1, PD0, PZ - GROSOR); val db = en(PX0, PD0, PZ - GROSOR)
        val canto = cerrado(listOf(d, c, cb + Offset(-1f, 0.5f), Offset((cb.x + db.x) / 2f, cb.y + 1.2f), db + Offset(1.5f, 0f)))
        drawPath(canto, Brush.verticalGradient(listOf(p.frente(ColorArcontes.BASALTO), p.sombra(ColorArcontes.BASALTO)), d.y, db.y))
        repeat(7) { val x = az.entre(d.x + 4f, c.x - 4f); drawLine(p.sombra(ColorArcontes.BREA).a(0.6f), Offset(x, d.y + 1f), Offset(x + az.entre(-2f, 2f), d.y + az.entre(3f, 9f)), 0.5f) }
        val cara = cerrado(listOf(a, b, c, d))
        val mojada = lerp(ColorArcontes.BASALTO_MOJADO, ColorArcontes.BASALTO, 0.3f)
        drawPath(cara, Brush.verticalGradient(0f to lerp(p.arriba(mojada), l.bajo, 0.55f * (1f - 0.6f * v.noche)), 0.5f to lerp(p.arriba(mojada), l.medio, 0.18f * (1f - 0.6f * v.noche)), 1f to p.arriba(lerp(mojada, ColorArcontes.PLOMO, 0.15f)), startY = a.y, endY = d.y))
        clipPath(cara) {
            // El agua encima: charcos que copian el cielo, con su brillo.
            for ((u, w) in listOf(0.3f to 0.12f, 0.62f to 0.09f, 0.82f to 0.05f)) mancha(en(PX0 + (PX1 - PX0) * u, (PD0 + PD1) / 2f, PZ), w * k * 1.6f, 1.6f, lerp(l.bajo, Color.White, 0.3f), 0.32f * (1f - 0.7f * v.noche))
            // Las escamas, en racimos donde se trabaja.
            val plata = lerp(p.luz(ColorArcontes.PEZ), ColorArcontes.LUNA, 0.6f * v.noche * v.frio)
            for (centro in listOf(0.42f to 0.35f, 0.66f to 0.6f, 0.25f to 0.7f)) {
                val c0 = en(PX0 + (PX1 - PX0) * centro.first, PD0 + (PD1 - PD0) * centro.second, PZ)
                repeat(22) { val q = c0 + Offset(az.entre(-9f, 9f) * az.real(), az.entre(-2.2f, 2.2f) * az.real()); drawOval(plata.a(0.5f + 0.4f * az.real()), Offset(q.x - 0.55f, q.y - 0.25f), Size(1.1f, 0.5f)) }
            }
        }
        drawLine(p.luz(ColorArcontes.BASALTO).a(0.8f), d + Offset(1f, 0.2f), c + Offset(-1f, 0.2f), 0.7f, StrokeCap.Round)           // la arista, gastada
        if (v.noche > 0.3f) drawLine(ColorArcontes.LUNA.a(0.55f * v.frio * v.noche), d, c, 0.8f)
        lumbreDelObjeto(v)?.let { (f, fuerza) ->
            // La lámpara del objeto: la arista que coge su luz, más fuerte cerca de ella.
            drawLine(Brush.horizontalGradient(listOf(Color.Transparent, ColorArcontes.LLAMA.a(0.5f * fuerza), Color.Transparent), f.x - 30f, f.x + 30f), d, c, 0.9f)
        }
        if (EscenaArcontes.panoDeLuto(v.m)) { luto(v, p, a, b, c, d, k); return }
        if (!EscenaArcontes.cuchilloEnLaPiedra(v.m)) return
        peces(v, p, k)
        cuchillo(v, p, k)
        cesto(v, en(-0.74f, 3.95f, PZ), 0.14f, 0.2f)
    }

    /** De luto, el paño de saco pardo echado sobre la piedra y caído por delante en pliegues. */
    private fun DrawScope.luto(v: VistaArcontes, p: Pincel, a: Offset, b: Offset, c: Offset, d: Offset, k: Float) {
        val pano = lerp(ColorArcontes.LINO, ColorArcontes.BREA, 0.62f)
        val caida = 0.3f * k
        val forma = suave(listOf(a + Offset(6f, 1f), b + Offset(-10f, 0.5f), c + Offset(-6f, 0f), c + Offset(-5f, caida), Offset((c.x + d.x) / 2f + 10f, d.y + caida * 0.85f),
            Offset((c.x + d.x) / 2f - 14f, d.y + caida * 1.05f), d + Offset(8f, caida * 0.8f), d + Offset(7f, 0f)), cerrar = true, tension = 0.3f)
        drawPath(forma, Brush.verticalGradient(0f to p.arriba(pano), 0.35f to p.arriba(pano), 0.45f to p.frente(pano), 1f to p.sombra(pano), startY = a.y, endY = d.y + caida))
        for (x in listOf(0.25f, 0.45f, 0.7f)) { val q = Offset(d.x + (c.x - d.x) * x, d.y + 2f); drawLine(p.sombra(pano).a(0.8f), q, q + Offset(1f, caida * 0.75f), 0.9f, StrokeCap.Round) }
        drawLine(p.luz(pano).a(0.5f), d + Offset(7f, 0f), c + Offset(-6f, 0f), 0.7f)
    }

    /**
     * Los peces de la piedra: dos enteros tumbados de lado, que a la altura de los ojos se leen de perfil: el lomo azul, el
     * costado de plata con su raya clara, el vientre blanco, el ojo y un brillo blanco.
     */
    private fun DrawScope.peces(v: VistaArcontes, p: Pincel, k: Float) {
        val luna = 0.6f * v.noche * v.frio
        val plata = lerp(p.luz(ColorArcontes.PEZ), ColorArcontes.LUNA, luna)
        val lomo = lerp(p.medio(ColorArcontes.PEZ_LOMO), ColorArcontes.LUNA, luna * 0.3f)
        val vientre = lerp(p.medio(ColorArcontes.PEZ), ColorArcontes.LUNA, luna * 0.6f)
        for ((x, d, giro) in listOf(Triple(-0.04f, 4.02f, -0.05f), Triple(-0.14f, 3.8f, 0.07f))) {
            val c = en(x, d, PZ); val kk = porMetro(d); val largo = 0.15f * kk; val alto = 0.03f * kk
            fun q(u: Float, t: Float) = c + Offset(u * largo, t * alto - giro * u * largo)
            val cuerpo = suave(listOf(q(-1f, -0.1f), q(-0.72f, -0.95f), q(0f, -1.15f), q(0.62f, -0.62f), q(0.84f, -0.05f), q(0.62f, 0.42f), q(0f, 0.62f), q(-0.72f, 0.45f)), cerrar = true, tension = 0.4f)
            drawPath(cerrado(listOf(q(0.78f, -0.05f), q(1.16f, -1f), q(1.04f, -0.05f), q(1.16f, 0.75f))), lomo)                     // la cola
            drawPath(cuerpo, Brush.verticalGradient(0f to lomo, 0.36f to lerp(lomo, plata, 0.55f), 0.5f to plata, 0.66f to lerp(plata, Color.White, 0.35f), 1f to vientre, startY = c.y - alto * 1.15f, endY = c.y + alto * 0.62f))
            drawLine(p.sombra(ColorArcontes.PEZ_LOMO).a(0.6f), q(-0.58f, -0.8f), q(-0.52f, 0.4f), 0.4f)                              // la agalla
            drawCircle(ColorArcontes.BREA, maxOf(0.45f, alto * 0.2f), q(-0.78f, -0.25f))
            drawLine(lerp(plata, Color.White, 0.7f).a(0.85f * (1f - 0.4f * v.noche)), q(-0.35f, -0.3f), q(0.45f, -0.38f), 0.6f, StrokeCap.Round)
            drawCircle(Color.White.a(0.9f * (1f - 0.5f * v.noche)), 0.45f, q(-0.1f, -0.55f))                                       // el brillo
        }
    }

    /** El cuchillo de media luna, tumbado en la laja junto al borde, con su mango de madera oscura y el remache. */
    private fun DrawScope.cuchillo(v: VistaArcontes, p: Pincel, k: Float) {
        if (!ObjetosArcontes.elCuadroPinta(v.m, "cuchillo")) return
        val c = en(-0.24f, 3.58f, PZ + 0.01f); val w = 0.07f * k
        val hoja = Path().apply { moveTo(c.x - w, c.y); cubicTo(c.x - w * 0.8f, c.y - w * 0.5f, c.x + w * 0.8f, c.y - w * 0.5f, c.x + w, c.y); cubicTo(c.x + w * 0.4f, c.y - w * 0.16f, c.x - w * 0.4f, c.y - w * 0.16f, c.x - w, c.y); close() }
        drawPath(hoja, p.sombra(ColorArcontes.BREA).a(0.5f), style = Stroke(0.6f))
        drawPath(hoja, p.luz(ColorArcontes.PLOMO))
        drawLine(lerp(p.luz(ColorArcontes.PLOMO), Color.White, 0.6f).a(0.85f * (1f - 0.5f * v.noche)), Offset(c.x - w * 0.6f, c.y - w * 0.34f), Offset(c.x + w * 0.5f, c.y - w * 0.36f), 0.5f)
        val mango0 = Offset(c.x + w * 0.9f, c.y - w * 0.1f); val mango1 = Offset(c.x + w * 2.2f, c.y - w * 0.3f)
        drawLine(lerp(p.medio(ColorArcontes.CEDRO), ColorArcontes.BREA, 0.45f), mango0, mango1, 0.035f * k, StrokeCap.Round)
        drawLine(p.luz(ColorArcontes.CEDRO).a(0.45f), mango0 + Offset(0f, -0.01f * k), mango1 + Offset(0f, -0.01f * k), 0.01f * k, StrokeCap.Round)
        drawCircle(p.luz(ColorArcontes.PLOMO), 0.5f, Offset((mango0.x + mango1.x) / 2f, (mango0.y + mango1.y) / 2f))
    }

    /** Un cesto de junco de pie en [c] (la base): la boca, el tejido y, dentro, el brillo del pescado. */
    private fun DrawScope.cesto(v: VistaArcontes, c: Offset, r: Float, h: Float) {
        if (!ObjetosArcontes.elCuadroPinta(v.m, "cesto")) return
        val p = v.pincel(c.x, c.y); val k = porMetro(3.88f); val w = r * k; val alto = h * k; val ry = w * 0.24f
        val cuerpo = cerrado(listOf(c + Offset(-w * 0.82f, 0f), c + Offset(-w, -alto), c + Offset(w, -alto), c + Offset(w * 0.82f, 0f)))
        drawPath(cuerpo, Brush.horizontalGradient(if (p.solALaDerecha) listOf(p.sombra(ColorArcontes.JUNCO), p.luz(ColorArcontes.JUNCO)) else listOf(p.luz(ColorArcontes.JUNCO), p.sombra(ColorArcontes.JUNCO)), c.x - w, c.x + w))
        clipPath(cuerpo) { for (i in 0..6) drawLine(p.sombra(ColorArcontes.JUNCO).a(0.55f), c + Offset(-w, -alto * i / 6f), c + Offset(w, -alto * i / 6f + 0.6f), 0.5f); for (i in -4..4) drawLine(p.sombra(ColorArcontes.JUNCO).a(0.3f), c + Offset(i * w / 4.5f, 0f), c + Offset(i * w / 4f, -alto), 0.4f) }
        drawOval(p.sombra(lerp(ColorArcontes.JUNCO, ColorArcontes.BREA, 0.45f)), Offset(c.x - w, c.y - alto - ry), Size(2f * w, 2f * ry))
        drawOval(p.luz(ColorArcontes.JUNCO), Offset(c.x - w, c.y - alto - ry), Size(2f * w, 2f * ry), style = Stroke(0.8f))
        val plata = lerp(p.luz(ColorArcontes.PEZ), ColorArcontes.LUNA, 0.6f * v.noche * v.frio)
        for (i in 0..3) drawOval(lerp(p.medio(ColorArcontes.PEZ_LOMO), plata, if (i % 2 == 0) 0.75f else 0.4f).a(0.95f), Offset(c.x - w * 0.7f + i * w * 0.34f, c.y - alto - ry * 0.5f - (i % 2) * 0.8f), Size(w * 0.4f, ry * 0.7f))
    }

    // ---------------------------------------------------------------- Los objetos del día

    /** El soporte del objeto del día (la cara de arriba de la piedra) y el sitio del grande, a la derecha de la piedra. */
    private fun DrawScope.objetos(v: VistaArcontes) {
        if (EscenaArcontes.provisional(v.m)) return
        val s = SitioArcontes.SOPORTE
        with(ObjetosArcontes) { sobreElSoporte(v.m, v.pincel(s.x, s.y + 60f), s, escala(s)) }
        grande(v)?.let { it.pintar(this) }
    }

    /**
     * Dónde arde la lámpara del objeto y cuánto (0 a 1), o null si hoy no arde: calienta la piedra que la sostiene (y lo que
     * hay encima), le enciende la arista y deja un halo en el aire **[Aproximación]**: su charco de luz lo pinta ella.
     */
    fun lumbreDelObjeto(v: VistaArcontes): Pair<Offset, Float>? {
        if (EscenaArcontes.provisional(v.m)) return null
        val f = ObjetosArcontes.lamparaEncendida(v.m, v.noche)
        if (f < 0.02f) return null
        val s = SitioArcontes.SOPORTE
        return ObjetosArcontes.llama(s, escala(s)) to f
    }

    /** La escala de los objetos (1 son 30 unidades por metro): la de la piedra, unas 2,6. */
    private fun escala(q: Offset): Float = (q.y - SitioArcontes.HORIZONTE) / (SitioArcontes.OJO - if (q.y < 230f) PZ else 0f) / 30f

    private fun grande(v: VistaArcontes): Cosa? {
        if (EscenaArcontes.provisional(v.m)) return null
        val pie = SitioArcontes.PIE_GRANDE
        return ObjetosArcontes.grande(v.m, v.pincel(pie.x, pie.y), pie, SitioArcontes.APOYO_GRANDE, escala(pie))
    }

    // ---------------------------------------------------------------- Sombras

    /** Las sombras de la piedra con su poyo, de los sacos, de la piedra de moler, de las tinas y del objeto grande. */
    fun DrawScope.sombras(v: VistaArcontes, c: Color) {
        val r = v.r
        fun f(q: Offset) = 1f - v.sombra.en(q.x, q.y)
        val pie = en((PX0 + PX1) / 2f, 3.62f)
        val silueta = cerrado(listOf(en(-0.8f, 3.62f), en(-0.02f, 3.62f), en(-0.02f, 3.62f, PZ - GROSOR), en(PX1, 3.62f, PZ - GROSOR), en(PX1, 3.62f, PZ), en(PX0, 3.62f, PZ), en(PX0, 3.62f, PZ - GROSOR), en(-0.8f, 3.62f, PZ - GROSOR)))
        sombraArrojada(r, silueta, pie, c.a(f(pie)), pie.y - 40f, pie.y - 40f)
        val sal = ObjetosArcontes.elCuadroPinta(v.m, "sal")
        val sacos = if (sal) SACOS + listOf(ABIERTO) else SACOS
        for (s in sacos) {
            val q = en(s[0], s[1]); val w = s[2] * porMetro(s[1]); val h = s[3] * porMetro(s[1])
            sombraArrojada(r, cerrado(listOf(q + Offset(-w, 0f), q + Offset(-w * 0.9f, -h * 0.8f), q + Offset(0f, -h * 1.05f), q + Offset(w * 0.9f, -h * 0.8f), q + Offset(w, 0f))), q, c.a(f(q)), q.y - 30f, q.y - 30f)
        }
        val m = en(MOLER[0], MOLER[1]); val wm = 0.21f * porMetro(MOLER[1]); val hm = 0.17f * porMetro(MOLER[1])
        if (sal) sombraArrojada(r, cerrado(listOf(m + Offset(-wm, 0f), m + Offset(-wm, -hm), m + Offset(wm, -hm), m + Offset(wm, 0f))), m, c.a(f(m)), m.y - 20f, m.y - 20f)
        for (t in TINAS) {
            val q = en(t[0], t[1]); val w = t[2] * porMetro(t[1]); val h = BROCAL * porMetro(t[1])
            sombraArrojada(r, cerrado(listOf(q + Offset(-w, 0f), q + Offset(-w, -h), q + Offset(w, -h), q + Offset(w, 0f))), q, c.a(f(q)), q.y - 24f, q.y - 24f)
        }
        grande(v)?.let { g -> sombraArrojada(r, g.forma, g.pie, c.a(f(g.pie)), g.pie.y - 20f, g.pie.y - 20f) }
        // A mediodía la sombra tumbada queda debajo de las cosas: la corta, pegada al pie, es la que se ve.
        if (v.mediodia > 0.05f) {
            fun pegada(q: Offset, w: Float) = drawOval(c.a(0.75f * f(q) * v.mediodia), Offset(q.x - w * 1.1f, q.y - w * 0.14f), Size(w * 2.2f, w * 0.4f))
            for (s in sacos) pegada(en(s[0], s[1]), s[2] * porMetro(s[1]))
            if (sal) pegada(m, wm)
        }
    }
}
