package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.eje
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.xEn
import io.github.ruddy2003.vestigium.ui.escenas.EscenaFrente.Senal
import io.github.ruddy2003.vestigium.ui.escenas.FormasFrente.Marco
import io.github.ruddy2003.vestigium.ui.escenas.FormasFrente.caja
import io.github.ruddy2003.vestigium.ui.escenas.FormasFrente.cilindro
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cable
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cuerda
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.reflejoRoto
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.cos
import kotlin.math.sin

/**
 * Lo que un día del calendario pone en el puerto ([EscenaFrente.senales] dice qué toca): sin personas, contado con sus
 * cosas. Cada función pinta en su capa: el cielo, el barrio, la dársena, la grada y el primer plano.
 */
internal object DiasFrente {
    private val C = ColorFrente
    private val FRENTE = FormasFrente.FRENTE

    // ---------------------------------------------------------------- El cielo

    /** Un sitio del cielo: en la columna [x] y la fila [y] del lienzo, a [z] metros. */
    private fun alla(x: Float, y: Float, z: Float) = V3(xEn(x, z), CamaraFrente.altoEn(y, z), z)

    fun DrawScope.enElCielo(v: VistaFrente) = with(NavesFrente) {
        if (Senal.FORMACION in v.senales) for ((i, q) in listOf(Offset(124f, 17f), Offset(92f, 24f), Offset(62f, 33f)).withIndex()) patrullera(v, Marco(alla(q.x, q.y, 300f - 24f * i), 108f), 0.3f, detalle = true)
        if (Senal.PATRULLERA in v.senales) {
            val m = Marco(alla(98f, 27f, 126f), 106f, 1.18f)
            if (v.noche > 0.3f && !v.apagado) { val a = p(m.q(-2f, 0f, -2f)); drawPath(poligono(a + Offset(-3f, 0f), a + Offset(3f, 0f), Offset(66f, 118f), Offset(14f, 118f)), Brush.verticalGradient(listOf(VistaFrente.REFLECTOR.color.copy(alpha = 0.34f * v.noche), Color.Transparent), a.y, 118f)) }
            patrullera(v, m, 0.14f, detalle = true)
        }
        if (Senal.CONVOY in v.senales) for ((i, q) in listOf(Offset(134f, 13f), Offset(114f, 23f), Offset(90f, 34f), Offset(62f, 48f), Offset(28f, 66f)).withIndex()) {
            val m = Marco(alla(q.x, q.y, 470f - 60f * i), 104f); val cola = p(m.q(-17f, 0f, 2.6f))
            estelaDeMotor(v, cola, cola + Offset(-9f - 2.4f * i, 5f + 1.3f * i), if (v.noche > 0.3f) C.AMBAR else lerp(v.l.medio, C.HUESO, 0.5f)); carguero(v, m, 0.62f - 0.06f * i)
        }
        if (Senal.DESPEDIDA in v.senales) {
            val m = Marco(alla(292f, 25f, 1500f), 118f, 0.5f)
            for ((d, k) in listOf(-14f to 1f, 14f to 0.8f)) { val a = p(m.q(-300f, d, 0f)); for (i in 0..8) { val t = i / 8f; mancha(a + Offset(-46f * t, 17f * t), 3f + 7f * t, 2f + 4f * t, if (v.noche > 0.3f) C.AMBAR else lerp(C.HUESO, v.l.medio, 0.3f), 0.6f * k * (1f - t)) } }
            crucero(v, m, 0.6f)
        }
    }

    /** Las lámparas de los mineros, que bajan de la mina al puerto en fila: por la loma y por la calle. También el día de los caídos. */
    fun DrawScope.enLaLoma(v: VistaFrente) {
        if (Senal.FILA_DE_LAMPARAS !in v.senales || v.noche < 0.2f) return
        val az = Azar(Semilla.de("frente", "fila"))
        for (i in 0..30) {
            val t = i / 30f; val q = Offset(358f - 142f * t + 9f * sin(t * 9f), 86f + 26f * t + 3f * sin(t * 14f)) + Offset(az.entre(-1f, 1f), az.entre(-0.8f, 0.8f))
            mancha(q, 3.4f, 3f, C.AMBAR, 0.6f * v.noche); drawCircle(C.VENTANA, 0.85f, q, alpha = v.noche)
        }
    }

    // ---------------------------------------------------------------- El barrio

    /** Los pies del muelle del pueblo, delante de las casas. */
    private const val CALLE = 68f
    private val COLORES = listOf(C.OXIDO, C.HUESO, C.HIERRO_CLARO, C.AMBAR)

    fun DrawScope.enElBarrio(v: VistaFrente) {
        val s = v.senales
        if (Senal.FAROLILLOS in s || Senal.LAMPARAS in s) {
            val uno = Senal.LAMPARAS in s
            for ((a, b) in listOf(Offset(224f, 117f) to Offset(277f, 119f), Offset(301f, 121f) to Offset(363f, 121f), Offset(224f, 131f) to Offset(300f, 129f))) hilera(v, a, b, 5f, 6.2f, 1.7f, if (uno) listOf(C.AMBAR) else COLORES, 0.1f)
        }
        if (Senal.ESTANDARTES in s) for (i in 0..7) {
            val x = 230f + 18.6f * i; val pie = p(xEn(x, CALLE), 0f, CALLE); val palo = v.cara(C.BRONCE, FRENTE, V3(12f, 2f, CALLE)); val a = pie + Offset(0f, -21f)
            drawLine(palo, pie, a, 1.1f); drawPath(poligono(a + Offset(0.6f, 0.6f), a + Offset(8.6f, 0.6f), a + Offset(8.6f, 12.6f), a + Offset(4.6f, 10.4f), a + Offset(0.6f, 12.6f)), v.cara(C.MARMOL, FRENTE, V3(12f, 2f, CALLE))); drawCircle(v.cara(C.BRONCE, FRENTE, V3(12f, 2f, CALLE)), 2.3f, a + Offset(4.6f, 5.4f), style = Stroke(1.2f))
        }
        if (Senal.CRESPONES in s) {
            val negro = v.l.tono(C.TINTA, 0.06f)
            for (x in listOf(231.6f, 249.4f, 267.2f)) drawPath(poligono(listOf(Offset(x - 7f, 121f), Offset(x + 7f, 121f), Offset(x + 5.6f, 125f), Offset(x + 1f, 123f), Offset(x + 1.4f, 131f), Offset(x - 1.4f, 131f), Offset(x - 1f, 123f), Offset(x - 5.6f, 125f))), negro)
            drawPath(poligono(listOf(Offset(324f, 119f), Offset(351f, 119f), Offset(351f, 123f), Offset(338.4f, 121f), Offset(339f, 131f), Offset(336f, 131f), Offset(336.6f, 121f), Offset(324f, 123f))), negro)
        }
        if (Senal.CARTELES in s) for ((x, y) in listOf(306f to 123f, 313.4f to 124f, 320.4f to 123.4f, 279.4f to 121.4f, 226f to 123f)) hoja(v, Offset(x, y), 5.4f, 7.4f, 0f)
        if (Senal.VALLAS in s) for (x in listOf(236f, 330f)) valla(v, x)
        if (Senal.CAMIONES in s) for ((x, k) in listOf(228f to 1, 268f to 1, 318f to -1)) camion(v, x, k)
        if (Senal.HOGUERAS in s) for (q in FUEGOS_LEJOS) { drawPath(poligono(q + Offset(-4f, 0f), q + Offset(4f, 0f), q + Offset(2.6f, -4f), q + Offset(-2.6f, -4f)), v.l.tono(C.HIERRO, 0.05f)); mancha(q + Offset(0f, 2f), 22f, 4f, C.AMBAR, 0.5f * v.noche) }
        if (Senal.FILA_DE_LAMPARAS in s && v.noche > 0.2f) for (i in 0..17) { val q = Offset(221f + 8.1f * i + sin(i * 2.3f) * 1.6f, 138.4f + sin(i * 1.7f) * 0.9f); mancha(q, 5f, 4.4f, C.AMBAR, 0.6f * v.noche); drawCircle(lerp(C.VENTANA, Color.White, 0.3f), 1.1f, q, alpha = v.noche) }
        for (k in listOf(PINTADAS[2], PINTADAS[4])) if (k.turno < v.pintadas) with(FormasFrente) {
            // Con el taller de radios abierto, la chispa sube al muro y deja ver el rótulo.
            val o = if (k.turno == 4 && v.relojeria == EscenaFrente.Relojeria.RADIOS) k.en + Offset(-5.6f, -15f) else k.en
            chispa({ a, b -> o + Offset(a * k.r * 0.72f, -b * k.r * 0.72f) }, pintura(v, FRENTE, V3(20f, 2f, 70f), 0.75f, alumbrada = k.turno == 4 && v.ventanas > 0.3f), 0.8f)
        }
    }

    /** Una cuerda con faroles: apagados de día; de noche, cada uno con su halo. */
    private fun DrawScope.hilera(v: VistaFrente, a: Offset, b: Offset, caida: Float, paso: Float, r: Float, colores: List<Color>, lejos: Float) {
        val puntos = cuerda(a, b, caida, maxOf(3, ((b - a).getDistance() / paso).toInt())); cable(a, b, caida, v.l.tono(C.HIERRO, lejos), 0.6f)
        for ((i, q) in puntos.withIndex()) { if (i == 0 || i == puntos.lastIndex) continue; farol(v, q, r, colores[i % colores.size], lejos) }
    }

    private fun DrawScope.farol(v: VistaFrente, q: Offset, r: Float, c: Color, lejos: Float = 0.02f) {
        val o = q + Offset(0f, r * 1.1f); val luz = v.noche > 0.25f && !v.apagado
        if (luz) mancha(o, r * 3.6f, r * 3.4f, lerp(c, C.AMBAR, 0.5f), 0.55f * v.noche)
        drawOval(if (luz) lerp(c, C.VENTANA, 0.62f) else v.cara(c, FRENTE, V3(0f, 3f, 12f), lejos), o - Offset(r, r * 1.15f), Size(2f * r, 2.3f * r))
        if (r > 2f) { val t = v.l.tono(C.HIERRO, lejos); drawRect(t, o + Offset(-r * 0.5f, -r * 1.3f), Size(r, r * 0.35f)); drawRect(t, o + Offset(-r * 0.4f, r), Size(r * 0.8f, r * 0.3f)); if (!luz) drawOval(lerp(v.cara(c, FRENTE, V3(0f, 3f, 12f), lejos), v.l.tono(C.HUESO), 0.4f), o + Offset(-r * 0.55f, -r * 0.8f), Size(r * 0.4f, r * 1.2f)) }
    }

    /** Un cartel de «se busca» de la Oficina: la hoja, la banda y una cabeza en sombra. */
    private fun DrawScope.hoja(v: VistaFrente, o: Offset, w: Float, h: Float, giro: Float) = rotate(giro, o) {
        val en = V3(0f, 1.5f, 12f); drawRect(v.l.tono(C.TINTA).copy(alpha = 0.35f), o + Offset(w * 0.08f, h * 0.06f), Size(w, h)); drawRect(v.cara(C.MARMOL, FRENTE, en), o, Size(w, h))
        drawRect(v.cara(C.PILOTO_ROJO, FRENTE, en), o, Size(w, h * 0.17f)); val s = v.cara(C.HIERRO, FRENTE, en)
        drawOval(s, o + Offset(w * 0.33f, h * 0.27f), Size(w * 0.34f, h * 0.27f)); drawPath(poligono(o + Offset(w * 0.18f, h * 0.76f), o + Offset(w * 0.32f, h * 0.56f), o + Offset(w * 0.68f, h * 0.56f), o + Offset(w * 0.82f, h * 0.76f)), s)
        if (w > 9f) for (k in 0..1) drawLine(s, o + Offset(w * 0.18f, h * (0.84f + 0.07f * k)), o + Offset(w * (0.82f - 0.2f * k), h * (0.84f + 0.07f * k)), h * 0.03f)
    }

    /** Un control de la Guardia: la garita, la barrera a rayas y su farol. */
    private fun DrawScope.valla(v: VistaFrente, x: Float) {
        val pie = p(xEn(x, CALLE - 1f), 0f, CALLE - 1f); val en = V3(12f, 1f, CALLE); val blanco = v.cara(C.MARMOL, FRENTE, en); val rojo = v.cara(C.PILOTO_ROJO, FRENTE, en); val negro = v.cara(C.HIERRO, FRENTE, en)
        drawRect(blanco, pie + Offset(-11f, -15f), Size(9f, 15f)); drawRect(negro, pie + Offset(-9.4f, -12f), Size(5.6f, 5f)); drawRect(rojo, pie + Offset(-12f, -16.6f), Size(11f, 2.4f))
        drawRect(negro, pie + Offset(-0.6f, -7f), Size(2.2f, 7f)); for (i in 0..5) drawRect(if (i % 2 == 0) rojo else blanco, pie + Offset(1f + 4.4f * i, -6.6f), Size(4.4f, 2.6f))
        if (v.noche > 0.3f && !v.apagado) { mancha(pie + Offset(-6f, -10f), 11f, 9f, VistaFrente.REFLECTOR.color, 0.7f * v.noche); drawCircle(Color.White, 1.2f, pie + Offset(-6f, -10f)) }
    }

    /** Un camión de la Guardia, negro, con su banda blanca: mira a la derecha con [k] = 1 y a la izquierda con −1. */
    private fun DrawScope.camion(v: VistaFrente, x: Float, k: Int) {
        val pie = p(xEn(x, CALLE - 1f), 0f, CALLE - 1f); val en = V3(12f, 1.5f, CALLE)
        fun q(a: Float, b: Float) = pie + Offset(a * k, -b)
        val caja = v.cara(C.HIERRO, FRENTE, en); val banda = v.cara(C.MARMOL, FRENTE, en)
        drawPath(poligono(q(-13f, 3f), q(-13f, 15.4f), q(6f, 15.4f), q(6f, 3f)), caja); drawPath(poligono(q(-13f, 8f), q(-13f, 10.4f), q(6f, 10.4f), q(6f, 8f)), banda); drawPath(poligono(q(6.6f, 3f), q(6.6f, 12.6f), q(11f, 12.6f), q(13.6f, 8f), q(13.6f, 3f)), v.cara(lerp(C.HIERRO, C.CHAPA, 0.25f), FRENTE, en))
        drawPath(poligono(q(8f, 8f), q(8f, 11.4f), q(10.6f, 11.4f), q(12.4f, 8f)), if (v.noche > 0.3f) C.VENTANA else v.l.tono(lerp(C.VIDRIO, C.HIERRO, 0.55f), 0.1f))
        for (r in listOf(-9f, 0f, 9.6f)) { drawCircle(v.l.tono(C.TINTA, 0.04f), 3f, q(r, 2.6f)); drawCircle(v.cara(C.CHAPA, FRENTE, en), 1.1f, q(r, 2.6f)) }
        val piloto = q(9f, 13.6f); drawCircle(C.PILOTO_ROJO, 1.4f, piloto)
        if (v.noche > 0.3f) { mancha(piloto, 7f, 6f, C.PILOTO_ROJO, 0.7f * v.noche); val f = q(13.6f, 5f); drawPath(poligono(f, f + Offset(24f * k, -3f), f + Offset(26f * k, 5f)), Brush.horizontalGradient(if (k > 0) listOf(C.VENTANA.copy(alpha = 0.7f * v.noche), Color.Transparent) else listOf(Color.Transparent, C.VENTANA.copy(alpha = 0.7f * v.noche)), minOf(f.x, f.x + 26f * k), maxOf(f.x, f.x + 26f * k))) }
    }

    // ---------------------------------------------------------------- Las pintadas

    /** Una pintada de la red: se ve si hay más de [turno] ([EscenaFrente.pintadas]). */
    /** La pintura de las chispas: hueso sucio de brocha seca, que deja ver lo de debajo. De noche casi no se ve, salvo si le da una luz ([alumbrada]). */
    private fun pintura(v: VistaFrente, n: V3, en: V3, cuanta: Float = 0.7f, alumbrada: Boolean = false): Color =
        v.cara(lerp(C.HUESO_VIEJO, C.POLVO, 0.22f), n, en).copy(alpha = cuanta * (1f - (if (alumbrada) 0.15f else 0.6f) * v.noche))

    private class Pintada(val turno: Int, val en: Offset, val r: Float)
    private val PINTADAS = listOf(Pintada(0, Offset.Zero, 0.5f), Pintada(1, Offset(55.6f, 206f), 4.8f), Pintada(2, Offset(357.4f, 111f), 3.4f), Pintada(3, Offset(99f, 224f), 3.6f), Pintada(4, Offset(288.6f, 125.4f), 4f))

    /** La grande, «de lado a lado» en el muro del muelle, blanca, y la primera chorrea el día que amanece. */
    fun DrawScope.enElMuro(v: VistaFrente) = with(FormasFrente) {
        if (Senal.FILA_DE_LAMPARAS in v.senales && v.noche > 0.2f) { val az = Azar(Semilla.de("frente", "fila en el agua")); for (i in 0..8) reflejoRoto(236f + 14f * i, 238.4f + 14f * i, 150f, 15f, C.AMBAR, 0.6f * v.noche, az, 0.8f) }
        if (v.pintadas > 0) {
            // En la cara del cantil, en su perspectiva: a media altura entre el canto y el agua. La de anoche es más grande y chorrea.
            val fresca = Senal.PINTADA_NUEVA in v.senales; val r = if (fresca) 1.5f else 1f
            fun q(a: Float, b: Float) = p(eje(4.4f + 0.74f * r * a, PatioFrente.BORDE + 0.02f, -0.58f + 0.27f * r * b))
            chispa(::q, pintura(v, CamaraFrente.DERECHA, eje(4.4f, PatioFrente.BORDE, 0f), if (fresca) 0.92f else 0.8f), if (fresca) 1.5f else 1.15f, if (fresca) 3 else 1)
        }
    }

    // ---------------------------------------------------------------- La dársena y la grada

    /** El día que llega el casco: el remolcador, con el cable todavía tenso hasta la popa, y el suelo mojado del arrastre. */
    fun DrawScope.enLaDarsena(v: VistaFrente) {
        if (Senal.REMOLQUE !in v.senales) return
        val a = Offset(231f, 168f); val b = p(eje(19f, 3.3f, 2.6f)); val c = v.cara(C.HIERRO, FormasFrente.ARRIBA, eje(19f, 5f, 2f))
        cable(a, b, 1.6f, v.l.tono(C.TINTA), 2.2f); cable(a, b + Offset(0f, -0.4f), 1.6f, v.cara(C.HUESO_VIEJO, FormasFrente.ARRIBA, eje(19f, 5f, 2f)), 0.8f); drawCircle(c, 1.8f, a); drawCircle(v.cara(C.AMBAR, FRENTE, V3(4f, 1f, 30f)), 2.4f, a + (b - a) * 0.5f + Offset(0f, 2f))
    }

    /** Lo que cuelga del pórtico: los estandartes del Directorio, los crespones negros, los faroles o la sábana con el emblema de la noche del golpe. */
    fun DrawScope.enElPortico(v: VistaFrente) {
        val s = v.senales
        fun q(u: Float, h: Float) = GradaFrente.enLaViga(u, h)
        fun tela(u0: Float, u1: Float, largo: Float, c: Color, dibujo: DrawScope.((Float, Float) -> Offset) -> Unit = {}) {
            val color = lerp(v.cara(c, CamaraFrente.dir(-0.95f, 0.1f, 0.3f), eje(17f, u0, 8f)), c, if (v.apagado) 0.26f * v.noche else 0f); val a = q(u0, 0f); val b = q(u1, 0f); val d = q(u1, -largo); val e = q(u0, -largo)
            drawPath(Path().apply { moveTo(a.x, a.y); lineTo(b.x, b.y); cubicTo(b.x + 1f, (b.y + d.y) / 2f, d.x - 1.4f, d.y - 6f, d.x, d.y); lineTo((d.x + e.x) / 2f, (d.y + e.y) / 2f - 2.4f); lineTo(e.x, e.y); cubicTo(e.x - 1.4f, e.y - 8f, a.x + 1f, (a.y + e.y) / 2f, a.x, a.y); close() }, color)
            for (k in 1..2) drawLine(lerp(color, v.l.tono(C.TINTA), 0.22f), q(u0 + (u1 - u0) * k / 3f, -0.2f), q(u0 + (u1 - u0) * (k / 3f + 0.03f), -largo * 0.9f), 0.9f)
            dibujo { x, y -> q(u0 + (u1 - u0) * (0.5f + 0.5f * x), -largo * (0.45f - 0.45f * y)) }
        }
        if (Senal.ESTANDARTES in s) for (u in listOf(-1.7f, 2.1f)) tela(u, u + 1.7f, 4.4f, C.MARMOL) { f -> val c = v.cara(C.BRONCE, CamaraFrente.dir(-1f, 0f, 0f), eje(17f, u, 8f)); val o = f(0f, 0.2f); drawCircle(c, 4f, o, style = Stroke(1.8f)); drawLine(c, f(-1f, -0.66f), f(1f, -0.66f), 1.8f); drawLine(c, f(-1f, 0.86f), f(1f, 0.86f), 1.8f); drawLine(c, f(-1f, 1f), f(-1f, -1f), 0.8f); drawLine(c, f(1f, 1f), f(1f, -1f), 0.8f) }
        if (Senal.CRESPONES in s) {
            // El crespón: tela negra en tres ondas por toda la viga, con una caída en cada nudo.
            val negro = v.cara(lerp(C.TINTA, C.HIERRO, 0.3f), CamaraFrente.dir(-0.95f, 0.1f, 0.3f), eje(17f, 0f, 8f)); val pliegue = lerp(negro, v.l.tono(C.HIERRO_CLARO), 0.4f); val nudos = listOf(-4.5f, -1.45f, 1.6f, 4.65f)
            for (i in 0..2) { val u0 = nudos[i]; val u1 = nudos[i + 1]; val w = u1 - u0
                fun onda(baja: Float) = Path().apply { val o = q(u0, 0.1f); val z = q(u1, 0.1f); val c0 = q(u0 + w * 0.22f, -baja); val c1 = q(u1 - w * 0.22f, -baja); moveTo(o.x, o.y); cubicTo(c0.x, c0.y, c1.x, c1.y, z.x, z.y) }
                drawPath(onda(3.1f).apply { close() }, negro); for (h in listOf(1f, 1.9f)) drawPath(onda(h), pliegue, style = Stroke(0.8f)) }
            for (u in nudos) { val d = if (u < -4f || u > 4f) 3.6f else 2.4f; drawPath(poligono(listOf(q(u - 0.18f, 0.2f), q(u + 0.18f, 0.2f), q(u + 0.52f, -d), q(u + 0.05f, -d + 0.5f), q(u - 0.52f, -d + 0.15f))), negro); drawLine(pliegue, q(u, -0.3f), q(u - 0.1f, -d + 0.7f), 0.8f) }
        }
        if (Senal.SABANA in s) tela(-1.6f, 3.6f, 4.6f, C.HUESO) { f -> with(FormasFrente) { emblema({ a, b -> f(0.52f * a, 0.05f + 0.7f * b) }, lerp(v.cara(C.OXIDO, CamaraFrente.dir(-1f, 0f, 0f), eje(17f, 0f, 8f)), C.OXIDO, 0.3f * v.noche), 2.6f) } }
        if (Senal.FAROLILLOS in s || Senal.LAMPARAS in s) for ((i, u) in listOf(-0.9f, 0.7f, 2.3f, 3.9f).withIndex()) { drawLine(v.l.tono(C.HIERRO), q(u, 0f), q(u, -0.7f), 0.7f); farol(v, q(u, -0.7f), 2.9f, if (Senal.LAMPARAS in s) C.AMBAR else COLORES[i % 4]) }
    }

    /** La feria de la chatarra: tres puestos con su toldo, entre el casco y la dársena. */
    fun DrawScope.enLaGrada(v: VistaFrente) {
        if (Senal.PUESTOS !in v.senales) return
        for ((i, t) in listOf(17f, 11f, 5f).withIndex()) {
            val u0 = 6.4f; val u1 = 8.7f; val t1 = t + 3.1f; val c = listOf(C.HIERRO_CLARO, C.AMBAR, C.OXIDO)[i]; val en = eje(t, u1, 1.6f)
            val palo = v.cara(C.TIERRA, CamaraFrente.DERECHA, en); for ((a, b) in listOf(t to u0, t1 to u0, t to u1, t1 to u1)) drawLine(palo, p(eje(a, b, 0f)), p(eje(a, b, 2.4f)), 1.3f)
            val tabla = v.cara(lerp(C.TIERRA, C.HUESO_VIEJO, 0.4f), CamaraFrente.DERECHA, en)
            drawPath(poligono(p(eje(t, u1, 0f)), p(eje(t1, u1, 0f)), p(eje(t1, u1, 0.95f)), p(eje(t, u1, 0.95f))), tabla); drawPath(poligono(p(eje(t, u0, 0f)), p(eje(t, u1, 0f)), p(eje(t, u1, 0.95f)), p(eje(t, u0, 0.95f))), lerp(tabla, v.l.tono(C.TINTA), 0.35f)); drawPath(poligono(p(eje(t, u0, 0.95f)), p(eje(t, u1, 0.95f)), p(eje(t1, u1, 0.95f)), p(eje(t1, u0, 0.95f))), lerp(tabla, v.l.tono(C.HUESO), 0.3f))
            for (k in 0..3) { val q = p(eje(t + 0.4f + 0.7f * k, u1 - 0.4f, 0.95f)); val s = 0.42f * CamaraFrente.k(en.z); val h = v.cara(listOf(C.BRONCE, C.HUESO, C.CHAPA, C.OXIDO)[(k + i) % 4], CamaraFrente.DERECHA, en); if (k % 2 == 0) drawCircle(h, s * 0.55f, q - Offset(0f, s * 0.5f)) else drawRect(h, q - Offset(s * 0.5f, s), Size(s, s)) }
            // El toldo a rayas: queda a la altura de los ojos, así que lo que se ve es su faldón, que cae por delante y por el lado.
            val n = 5; val lona0 = t - 0.3f; val paso = (t1 - t + 0.6f) / n; val sombra = v.l.tono(C.TINTA)
            for (k in 0 until n) { val x0 = lona0 + paso * k; val x1 = x0 + paso; val raya = v.cara(if (k % 2 == 0) c else C.HUESO, CamaraFrente.dir(0f, 0.5f, 0.8f), en)
                drawPath(poligono(p(eje(x0, u0 + 0.6f, 3.7f)), p(eje(x1, u0 + 0.6f, 3.7f)), p(eje(x1, u1 + 0.4f, 2.75f)), p(eje(x0, u1 + 0.4f, 2.75f))), raya)
                drawPath(poligono(listOf(p(eje(x0, u1 + 0.4f, 2.75f)), p(eje(x1, u1 + 0.4f, 2.75f)), p(eje(x1, u1 + 0.4f, 2.1f)), p(eje((x0 + x1) / 2f, u1 + 0.4f, 1.85f)), p(eje(x0, u1 + 0.4f, 2.1f)))), lerp(raya, sombra, 0.12f)) }
            drawPath(poligono(p(eje(lona0, u0 + 0.6f, 3.7f)), p(eje(lona0, u1 + 0.4f, 2.75f)), p(eje(lona0, u1 + 0.4f, 2.1f)), p(eje(lona0, u0 - 0.2f, 2.1f))), lerp(v.cara(c, CamaraFrente.dir(-1f, 0.2f, 0f), en), sombra, 0.12f))
            if (v.noche > 0.3f) { val f = p(eje(t + 1.5f, u1, 1.9f)); mancha(f, 22f, 15f, C.AMBAR, 0.6f * v.noche); drawCircle(C.VENTANA, 2f, f) }
        }
    }

    // ---------------------------------------------------------------- El primer plano

    /** El bidón abierto donde arde la leña la Noche Larga: al borde del charco. Y los dos fuegos del barrio. */
    val FUEGO = Offset(170f, 226f)
    private val FUEGO_Z = 850f / (244f - CamaraFrente.H)
    val FUEGOS_LEJOS = listOf(Offset(243f, 141f), Offset(346f, 141f))

    fun DrawScope.deCerca(v: VistaFrente) {
        val s = v.senales
        if (v.pintadas > 1) with(FormasFrente) { val k = PINTADAS[1]; chispa({ a, b -> k.en + Offset(a * k.r * 0.92f, -b * k.r + 0.24f * a * k.r) }, pintura(v, V3(0.35f, 0.4f, -0.8f), V3(-2.6f, 1f, 7f), 0.82f), 1.25f, 2) }
        if (v.pintadas > 3) with(FormasFrente) { val k = PINTADAS[3]; chispa({ a, b -> k.en + Offset(sin(a * 0.9f) * k.r, -b * k.r + 0.12f * a * a * k.r) }, pintura(v, FRENTE, V3(-1.8f, 0.6f, 6.6f), 0.75f), 1.1f) }
        if (Senal.CARTELES in s) { hoja(v, Offset(47f, 192f), 21f, 28f, 3f) }
        if (Senal.LAMPARAS in s || Senal.CRESPONES in s) farolDeMina(v, p(xEn(103f, 6.9f), 0.88f, 6.9f))
        if (Senal.HOGUERAS in s) {
            val x = xEn(FUEGO.x, FUEGO_Z); mancha(p(x, 0f, FUEGO_Z), 20f, 5f, C.TINTA, 0.6f)
            cilindro(v, x, FUEGO_Z, 0.29f, 0f, 0.42f, lerp(C.OXIDO_HONDO, C.HIERRO, 0.4f), C.TINTA)
            for (d in listOf(-7f, 0f, 7f)) drawRect(lerp(C.AMBAR, C.OXIDO, 0.3f), FUEGO + Offset(d - 1.4f, 8f), Size(2.8f, 4f)); drawLine(v.l.tono(C.OXIDO_HONDO), FUEGO + Offset(-11f, -5f), FUEGO + Offset(6f, 2f), 3f, StrokeCap.Round); drawLine(v.l.tono(C.TIERRA), FUEGO + Offset(10f, -7f), FUEGO + Offset(-4f, 2f), 3f, StrokeCap.Round)
            if (v.noche > 0.2f) mancha(p(x, 0f, FUEGO_Z), 74f, 17f, C.AMBAR, 0.5f * v.noche)
        }
        if (Senal.FAROLILLOS in s) for ((i, x) in listOf(286f, 304f, 322f).withIndex()) { val y = 26f - (376f - x) * 0.323f + 8.4f; drawLine(v.l.tono(C.HIERRO), Offset(x, y), Offset(x, y + 6f), 0.8f); farol(v, Offset(x, y + 6f), 4.4f, COLORES[(i + 1) % 4]) }
    }

    /** Una lámpara de minero, de latón, posada en [pie]: encendida de noche. */
    private fun DrawScope.farolDeMina(v: VistaFrente, pie: Offset) {
        val laton = v.cara(C.BRONCE, FRENTE, V3(-1.7f, 1f, 6.9f)); val luz = v.noche > 0.2f
        if (luz) mancha(pie + Offset(0f, -8f), 26f, 22f, C.AMBAR, 0.65f * v.noche)
        drawRect(laton, pie + Offset(-5f, -4f), Size(10f, 4f)); drawRect(if (luz) C.VENTANA else v.l.tono(lerp(C.VIDRIO, C.HIERRO, 0.45f)), pie + Offset(-3.6f, -12f), Size(7.2f, 8f)); for (x in listOf(-3.8f, 3f)) drawRect(laton, pie + Offset(x, -12f), Size(0.9f, 8f))
        drawPath(poligono(pie + Offset(-5f, -12f), pie + Offset(5f, -12f), pie + Offset(2.6f, -16f), pie + Offset(-2.6f, -16f)), laton); drawArc(laton, 180f, 180f, false, pie + Offset(-4f, -22f), Size(8f, 10f), style = Stroke(1.1f))
    }
}
