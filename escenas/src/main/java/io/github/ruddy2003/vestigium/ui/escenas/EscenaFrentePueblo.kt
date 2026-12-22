package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.xEn
import io.github.ruddy2003.vestigium.ui.escenas.FormasFrente.FRENTE
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.cos
import kotlin.math.sin

/**
 * El barrio de ladrillo, que sube en terrazas del muelle a la montaña. Se cuentan **cuatro edificios**, cada uno con su
 * silueta y su color: **el mercado**, tres naves de hierro y cristal; **la relojería de Odila** en su esquina, alta, de
 * ladrillo claro, con el reloj grande en el hastial escalonado; **el taller de motores de Abel**, ancho y bajo, de ladrillo
 * oscuro, con su portón y, encima, el cuarto encalado de Tadeo, con una sola ventana; y, arriba y al fondo, **la
 * Prefectura**, de mármol blanco con cúpula de bronce. El resto del barrio va detrás, en dos hileras.
 */
internal object PuebloFrente {
    private val C = ColorFrente
    private val IZQUIERDA = V3(-1f, 0f, 0f)

    private const val Z = 70f

    /** Un cuerpo de caja, dado por sus columnas del lienzo en la fachada ([a] y [b]): fachada en [z], [hondo] metros de fondo. */
    private class Cuerpo(a: Float, b: Float, val z: Float, val hondo: Float, val y0: Float, val y1: Float) {
        val x0 = xEn(a, z); val x1 = xEn(b, z)
        fun f(x: Float, y: Float): Offset = p(x0 + (x1 - x0) * x, y0 + (y1 - y0) * y, z)
        val en = V3((x0 + x1) / 2f, (y0 + y1) / 2f, z)
    }

    private fun DrawScope.muros(v: VistaFrente, c: Cuerpo, muro: Color, remate: Color? = null) {
        if (c.x0 > 0f) drawPath(poligono(p(c.x0, c.y0, c.z), p(c.x0, c.y1, c.z), p(c.x0, c.y1, c.z + c.hondo), p(c.x0, c.y0, c.z + c.hondo)), v.cara(muro, IZQUIERDA, c.en))
        val color = v.cara(muro, FRENTE, c.en); val a = c.f(0f, 1f); val b = c.f(1f, 0f)
        drawRect(Brush.verticalGradient(listOf(color, lerp(color, v.cara(C.LADRILLO_HONDO, FRENTE, c.en), 0.25f)), a.y, b.y), a, Size(b.x - a.x, b.y - a.y))
        if (remate != null) drawRect(v.cara(v.nevado(remate), V3(0f, 0.7f, -0.7f), c.en), a - Offset(0.7f, 1.1f), Size(b.x - a.x + 1.4f, 1.9f))
    }

    /** Un tejado a dos aguas de chapa ondulada, visto por su faldón: sube [alto] metros. */
    private fun DrawScope.tejado(v: VistaFrente, c: Cuerpo, alto: Float, propio: Color, vuelo: Float = 0.4f) {
        val a = p(c.x0 - vuelo, c.y1 - 0.1f, c.z - 0.4f); val b = p(c.x1 + vuelo, c.y1 - 0.1f, c.z - 0.4f); val d = p(c.x1 + vuelo * 0.5f, c.y1 + alto, c.z + 4f); val e = p(c.x0 - vuelo * 0.5f, c.y1 + alto, c.z + 4f)
        val color = v.cara(v.nevado(propio), V3(0f, 0.75f, -0.65f), c.en); drawPath(poligono(a, b, d, e), color)
        val onda = lerp(color, v.cara(v.nevado(propio, v.nieve * 0.6f), FRENTE, c.en, enSombra = true), 0.4f); val n = ((b.x - a.x) / 3.4f).toInt()
        for (i in 1 until n) { val t = i / n.toFloat(); drawLine(onda, a + (b - a) * t, e + (d - e) * t, 0.6f) }
        drawLine(lerp(color, C.TINTA, 0.35f), a, b, 0.8f)
    }

    private fun DrawScope.ventana(v: VistaFrente, c: Cuerpo, x: Float, y: Float, w: Float, h: Float, encendida: Boolean, color: Color = C.VENTANA) {
        val a = c.f(x, y + h); val b = c.f(x + w, y)
        drawRect(if (encendida) lerp(color, Color.White, 0.1f) else v.l.tono(lerp(C.HIERRO, C.OXIDO_HONDO, 0.3f), 0.12f), a, Size(b.x - a.x, b.y - a.y))
        if (encendida) mancha((a + b) * 0.5f, 7f, 6f, C.AMBAR, 0.35f * v.noche) else drawLine(lerp(v.l.tono(C.HIERRO, 0.1f), v.l.medio, 0.4f), a, Offset(b.x, a.y), 0.6f)
    }

    // ---------------------------------------------------------------- El barrio, detrás

    private class Casa(val a: Float, val b: Float, val z: Float, val alto: Float, val muro: Color, val pico: Float, val chimenea: Float = -1f)

    /** El resto del barrio, en dos hileras que suben: ladrillo hondo, ladrillo, revoco ocre de polvo y alguna cal vieja, todas con tejado de chapa. */
    private val BARRIO = listOf(
        Casa(262f, 279f, 112f, 13.4f, C.LADRILLO, 1.4f, 0.7f), Casa(279f, 294f, 112f, 14.6f, C.LADRILLO_HONDO, 0f), Casa(294f, 312f, 112f, 13.6f, C.POLVO, 1.6f, 0.25f), Casa(346f, 366f, 112f, 14.4f, C.LADRILLO, 1.5f, 0.3f),
        Casa(222f, 239f, 92f, 9.2f, C.LADRILLO_HONDO, 1.5f, 0.3f), Casa(239f, 257f, 92f, 10f, lerp(C.POLVO, C.HUESO_VIEJO, 0.35f), 0f), Casa(257f, 279f, 92f, 9f, C.LADRILLO, 1.8f, 0.75f),
        Casa(298f, 319f, 92f, 10.2f, C.LADRILLO_HONDO, 0f), Casa(326f, 344f, 92f, 9.6f, lerp(C.POLVO, C.HUESO_VIEJO, 0.2f), 1.4f), Casa(344f, 368f, 92f, 11f, C.LADRILLO, 0f, 0.5f),
    )

    private fun DrawScope.casa(v: VistaFrente, k: Casa) {
        val c = Cuerpo(k.a, k.b, k.z, 9f, 3f, k.alto)
        if (k.chimenea >= 0f) { val x = c.x0 + (c.x1 - c.x0) * k.chimenea; drawRect(v.cara(C.LADRILLO_HONDO, FRENTE, c.en), p(x, c.y1 + k.pico + 1.5f, c.z + 3f), Size(3f, 8f)) }
        muros(v, c, k.muro, if (k.pico == 0f) C.CHAPA else null)
        if (k.pico > 0f) tejado(v, c, k.pico, C.CHAPA)
        val az = Azar(Semilla.de("frente", "casa", k.a.toInt()))
        for (i in 0..2) ventana(v, c, 0.14f + 0.28f * i, 0.66f, 0.13f, 0.17f, az.entero(100) < 100f * v.ventanas)
    }

    // ---------------------------------------------------------------- La Prefectura

    /** La Prefectura: la escalinata, el cuerpo de mármol con columnas y la cúpula de bronce. Lo único blanco y frío del puerto. */
    private fun DrawScope.prefectura(v: VistaFrente) {
        val z = 125f; val c = Cuerpo(319f, 347f, z, 10f, 12.6f, 18.4f); val en = c.en; val lejos = 0.16f
        fun k(col: Color, n: V3) = v.cara(col, n, en, lejos)
        for ((i, y) in listOf(11.6f, 12.4f).withIndex()) { val a = p(c.x0 - 1.6f + 0.7f * i, y + 0.9f, z - 2f); val b = p(c.x1 + 1.6f - 0.7f * i, y, z - 2f); drawRect(k(lerp(C.MARMOL, C.HORMIGON, 0.25f * i), V3(0f, 0.8f, -0.6f)), a, Size(b.x - a.x, b.y - a.y)) }
        val a = c.f(0f, 1f); val b = c.f(1f, 0f)
        drawRect(k(lerp(C.MARMOL, C.HIERRO_CLARO, 0.6f), FRENTE), a, Size(b.x - a.x, b.y - a.y))
        for (i in 0..5) { val x = a.x + (b.x - a.x) * (0.06f + 0.176f * i); drawRect(k(C.MARMOL, V3(0.3f, 0.3f, -0.9f)), Offset(x - 1.1f, a.y), Size(2.2f, b.y - a.y)) }
        drawRect(k(C.MARMOL, V3(0f, 0.6f, -0.8f)), a - Offset(1f, 2.4f), Size(b.x - a.x + 2f, 3f)); drawRect(k(C.BRONCE, FRENTE), a + Offset(-1f, 0.2f), Size(b.x - a.x + 2f, 0.7f))
        val xm = (a.x + b.x) / 2f; val y = a.y - 2.4f
        drawRect(k(lerp(C.MARMOL, C.HORMIGON, 0.2f), FRENTE), Offset(xm - 6.4f, y - 3.4f), Size(12.8f, 3.6f))
        val cupula = Path().apply { moveTo(xm - 7f, y - 3f); cubicTo(xm - 7f, y - 11f, xm - 2.4f, y - 13f, xm, y - 13.2f); cubicTo(xm + 2.4f, y - 13f, xm + 7f, y - 11f, xm + 7f, y - 3f); close() }
        val luz = k(lerp(C.BRONCE, C.AMBAR, 0.3f), V3(0.5f, 0.6f, -0.5f)); val som = k(C.BRONCE, V3(-0.8f, 0.2f, -0.3f))
        drawPath(cupula, Brush.horizontalGradient(if (v.r.lat > 0f) listOf(som, luz) else listOf(luz, som), xm - 7f, xm + 7f)); drawLine(luz, Offset(xm, y - 13f), Offset(xm, y - 17f), 1f)
        if (v.noche > 0.3f && !v.apagado) { mancha(Offset(xm, b.y - 5f), 22f, 13f, Color(0xFFE6F2EC), 0.6f * v.noche); mancha(Offset(xm, y - 6f), 11f, 10f, Color(0xFFF2E8CE), 0.42f * v.noche) }
    }

    // ---------------------------------------------------------------- El mercado y la relojería

    /** El mercado: tres naves de hierro y cristal, de testero redondo, una junto a otra. */
    private fun DrawScope.mercado(v: VistaFrente) {
        val muro = 3.2f; val z = Z + 1f; val en = V3(xEn(250f, z), 3f, z); val a0 = 223f; val w = 17.8f
        val hierro = v.cara(lerp(C.HIERRO_CLARO, C.HIERRO, 0.25f), FRENTE, en); val abierto = v.ventanas > 0.3f && !v.apagado
        for (i in 0..2) {
            val x0 = xEn(a0 + w * i, z); val x1 = xEn(a0 + w * (i + 1) - 0.4f, z); val xm = (x0 + x1) / 2f; val r = (x1 - x0) / 2f
            fun arco(q: Float, alza: Float = 0f) = (0..12).map { k -> val t = Math.PI * (1.0 - k / 12.0); p(xm + (r * q * cos(t)).toFloat(), muro + alza + (r * 1.45f * (if (q < 1f) q + 0.02f else q) * sin(t)).toFloat(), z) }
            drawPath(poligono(listOf(p(x0, 0f, z)) + arco(1f) + p(x1, 0f, z)), hierro)
            val dia = lerp(v.l.tono(lerp(C.VIDRIO, C.HIERRO_CLARO, 0.25f), 0.1f), v.l.medio, 0.4f)
            val cristal = lerp(dia, if (abierto) lerp(C.AMBAR, v.l.tono(C.LADRILLO_HONDO), 0.3f) else v.l.tono(C.HIERRO), 0.85f * v.noche)
            drawPath(poligono(arco(0.84f)), Brush.verticalGradient(listOf(lerp(cristal, v.l.medio, 0.25f), cristal), p(0f, muro + r * 1.3f, z).y, p(0f, muro, z).y))
            for (g in listOf(45, 90, 135)) { val t = Math.toRadians(g.toDouble()); drawLine(hierro, p(xm, muro, z), p(xm + (r * cos(t)).toFloat(), muro + (r * 1.45f * sin(t)).toFloat(), z), 0.8f) }
            if (v.nieve > 0.2f) { val s = arco(1f); drawPath(poligono(s.subList(2, 11) + s.subList(2, 11).reversed().map { it + Offset(0f, 2.2f * v.nieve) }), v.l.tono(C.NIEVE, 0.1f)) }
            val puerta = listOf(p(xm - r * 0.62f, 0f, z), p(xm + r * 0.62f, 0f, z), p(xm + r * 0.62f, muro * 0.86f, z), p(xm - r * 0.62f, muro * 0.86f, z))
            drawPath(poligono(puerta), lerp(v.l.tono(Color(0xFF3A3130), 0.1f), C.AMBAR, if (abierto) 0.55f * v.noche else 0f))
            // El toldo del primer puesto y sus cajas.
            val t0 = p(xm - r * 0.66f, muro * 0.72f, z - 1f); val t1 = p(xm + r * 0.66f, muro * 0.5f, z - 2.4f); drawRect(v.cara(v.nevado(listOf(C.OXIDO, C.HUESO_VIEJO, C.LADRILLO)[i], v.nieve * 0.6f), V3(0f, 0.7f, -0.7f), en), t0, Size(t1.x - t0.x, t1.y - t0.y))
        }
        if (v.noche > 0.3f && abierto) mancha(p(xEn(250f, z), 3f, z), 34f, 12f, C.AMBAR, 0.3f * v.noche)
    }

    /** Dónde queda el hastial de la relojería, para el fuego y el humo de la noche de la redada. */
    val RELOJERIA = Offset(288.5f, 118f)

    /**
     * La relojería de Odila, en la esquina del mercado **[Diseño propio]** (el cuento la pone al fondo; se saca a la esquina
     * para que se vea): la casa más alta de la primera fila, de ladrillo claro, con su hastial escalonado y **el reloj** de
     * esfera grande. Desde la redada, un hueco negro; desde que abre Lis, tablas nuevas sobre las vigas negras y una bombilla.
     */
    private fun DrawScope.relojeria(v: VistaFrente) {
        val quemada = v.relojeria == EscenaFrente.Relojeria.QUEMADA; val radios = v.relojeria == EscenaFrente.Relojeria.RADIOS; val entera = !quemada && !radios
        val c = Cuerpo(277f, 300f, Z, 9f, 0f, 8.6f); val en = c.en; val muro = if (entera) C.LADRILLO_CLARO else lerp(C.LADRILLO_CLARO, C.TINTA, if (quemada) 0.55f else 0.24f)
        val a = c.f(0f, 1f); val b = c.f(1f, 1f); val e = (b.x - a.x) / 6f; val h = 3f; val color = v.cara(muro, FRENTE, en)
        if (entera) {
            drawPath(poligono(listOf(a, a + Offset(e, 0f), a + Offset(e, -h), a + Offset(2f * e, -h), a + Offset(2f * e, -2f * h), b + Offset(-2f * e, -2f * h), b + Offset(-2f * e, -h), b + Offset(-e, -h), b + Offset(-e, 0f), b)), color)
            val canto = v.cara(v.nevado(C.HUESO_VIEJO), FormasFrente.ARRIBA, en); for ((x, y) in listOf(1f to h, 2f to 2f * h, 4f to h)) drawRect(canto, a + Offset(x * e - 0.4f, -y - 0.7f), Size(if (x == 2f) 2f * e + 0.8f else e + 0.8f, 1.3f))
        } else {
            drawPath(poligono(listOf(a, a + Offset(0.5f * e, -4f), a + Offset(1.4f * e, -3f), a + Offset(2.1f * e, 5f), a + Offset(3.9f * e, 7f), a + Offset(4.8f * e, 1f), a + Offset(5.4f * e, -2f), b)), color)
        }
        if (entera) muros(v, c, muro) else {
            muros(v, Cuerpo(277f, 300f, Z, 9f, 0f, 6.2f), muro)
            val hueco = c.f(0f, 1f); drawPath(poligono(listOf(hueco + Offset(0f, 0f), hueco + Offset(0f, 14f), Offset(b.x, hueco.y + 14f), Offset(b.x, hueco.y), hueco + Offset(4.8f * e, 1f), hueco + Offset(3.9f * e, 7f), hueco + Offset(2.1f * e, 5f))), color)
            // Las vigas quemadas, a la vista contra el cielo; con Lis, dos tablas claras clavadas encima.
            val viga = v.l.tono(lerp(C.TINTA, C.OXIDO_HONDO, 0.25f), 0.06f); for ((x, d) in listOf(1.6f to 1.5f, 3f to -1f, 4.4f to 0.6f)) drawLine(viga, a + Offset(x * e, 8f), a + Offset(x * e + d, -5f), 1.5f)
            if (radios) {
                for (k in 0..2) drawLine(v.cara(lerp(C.HUESO_VIEJO, C.POLVO, 0.4f), FRENTE, en), a + Offset(0.2f * e, 3.2f + 3.4f * k), a + Offset(5.8f * e, 2f + 3.4f * k), 2f)
                // La antena del taller de radios: dos palos y tres hilos, por encima de los tejados.
                val palo = v.cara(C.HIERRO, CamaraFrente.dir(-0.6f, 0.3f, 0.3f), en); val p0 = a + Offset(0.5f * e, -13f); val p1 = b + Offset(-0.5f * e, -15f)
                drawLine(palo, a + Offset(0.5f * e, 4f), p0, 1.3f); drawLine(palo, b + Offset(-0.5f * e, 4f), p1, 1.3f)
                for (k in 0..2) { val o0 = p0 + Offset(0f, 0.6f + 2.4f * k); val o1 = p1 + Offset(0f, 0.6f + 2.4f * k); drawPath(Path().apply { moveTo(o0.x, o0.y); cubicTo(o0.x + 6f, o0.y + 1.6f, o1.x - 6f, o1.y + 1.6f, o1.x, o1.y) }, palo, style = Stroke(0.7f)) }
                drawLine(palo, (p0 + p1) / 2f + Offset(0f, 6f), a + Offset(3f * e, 9f), 0.7f)
            }
        }
        // La tienda: el escaparate ancho, con su toldo verde petróleo; quemada, el hueco negro con el tizne que sube.
        val s = c.f(0.1f, 0.32f); val t = c.f(0.9f, 0.02f); val abierta = v.ventanas > 0.3f && !v.apagado
        if (quemada) for (x in listOf(0.12f, 0.5f, 0.78f)) mancha(c.f(x, 0.5f), 5f, 11f, C.TINTA, 0.5f)
        drawRect(if (quemada) v.l.tono(Color(0xFF14100F), 0.08f) else lerp(v.l.tono(lerp(C.HIERRO, C.HIERRO_CLARO, 0.4f), 0.1f), if (abierta) C.VENTANA else C.HIERRO, 0.9f * v.noche), s, Size(t.x - s.x, t.y - s.y))
        if (entera) drawPath(poligono(s + Offset(-1f, 0f), Offset(t.x + 1f, s.y), Offset(t.x + 2f, s.y + 3.4f), s + Offset(-2f, 3.4f)), v.cara(v.nevado(C.HIERRO_CLARO, v.nieve * 0.7f), V3(0f, 0.7f, -0.7f), en))
        if (quemada) { val sello = c.f(0.36f, 0.24f); drawRect(v.cara(C.MARMOL, FRENTE, en), sello, Size(5f, 5.4f)); drawCircle(v.cara(C.PILOTO_ROJO, FRENTE, en), 1.2f, sello + Offset(2.5f, 3f)); drawLine(v.l.tono(C.HUESO_VIEJO), s + Offset(-1f, 2f), Offset(t.x, t.y - 3f), 1.1f); drawLine(v.l.tono(C.HUESO_VIEJO), Offset(t.x + 0.5f, s.y + 2f), Offset(s.x, t.y - 3f), 1.1f) }
        if (radios) {
            // El puesto de Lis: las tablas nuevas, el rótulo pintado a mano (sin letras: una radio) y la bombilla.
            val tabla = v.cara(lerp(C.HUESO_VIEJO, C.POLVO, 0.3f), FRENTE, en); drawRect(tabla, s + Offset(-1f, -6.4f), Size(t.x - s.x + 2f, 7.4f)); val m = Offset((s.x + t.x) / 2f, s.y - 2.8f); val caja = v.cara(C.OXIDO, FRENTE, en)
            drawRect(caja, m + Offset(-5f, -2.4f), Size(10f, 5f)); drawCircle(tabla, 1.5f, m + Offset(-2.4f, 0.1f)); for (k in 0..2) drawLine(tabla, m + Offset(1f, -1.2f + 1.2f * k), m + Offset(3.8f, -1.2f + 1.2f * k), 0.6f); drawLine(caja, m + Offset(4f, -2f), m + Offset(6.6f, -5.4f), 0.8f); drawRect(tabla, Offset(s.x, t.y - 4f), Size(t.x - s.x, 1.6f))
            if (v.noche > 0.2f && abierta) { val q = Offset((s.x + t.x) / 2f + 3f, s.y + 3f); mancha(q, 13f, 11f, C.VENTANA, 0.7f * v.noche); drawCircle(Color(0xFFFFF0C8), 1.2f, q) }
        }
        if (!radios) for (i in 0..1) ventana(v, c, 0.13f + 0.5f * i, 0.42f, 0.22f, 0.15f, entera && i == 0 && v.ventanas > 0.3f)
        // El reloj da la hora; el quemado se quedó parado en la de la redada.
        val o = c.f(0.5f, if (entera) 0.86f else 0.76f); val r = 7f
        if (radios) return
        if (v.noche > 0.3f && entera && !v.apagado) mancha(o, 17f, 16f, C.VENTANA, 0.5f * v.noche)
        drawCircle(v.cara(C.HIERRO, FRENTE, en), r + 1.2f, o)
        drawCircle(if (quemada) v.l.tono(Color(0xFF3A322E), 0.1f) else lerp(v.cara(lerp(C.HUESO, Color.White, 0.4f), FRENTE, en), Color(0xFFFFE9B8), if (v.apagado) 0f else 0.9f * v.noche), r, o)
        val aguja = if (quemada) v.l.tono(C.HUESO_VIEJO) else lerp(C.TINTA, C.HIERRO, 0.3f)
        if (entera) for (k in 0 until 12) { val g = Math.PI * k / 6; drawCircle(aguja, if (k % 3 == 0) 0.7f else 0.4f, o + Offset((5.7 * sin(g)).toFloat(), (5.7 * cos(g)).toFloat())) }
        val hora = if (quemada) 4.6 else v.m.hora; val g1 = Math.toRadians(hora % 12 * 30.0); val g2 = Math.toRadians(hora % 1 * 360.0)
        drawLine(aguja, o, o + Offset((3.7 * sin(g1)).toFloat(), (-3.7 * cos(g1)).toFloat()), 1.6f); if (entera) drawLine(aguja, o, o + Offset((5.6 * sin(g2)).toFloat(), (-5.6 * cos(g2)).toFloat()), 1.1f)
    }

    // ---------------------------------------------------------------- El taller de Abel

    /** El centro de la ventana de Tadeo en el lienzo. */
    val VENTANA_DE_TADEO = Offset(316.5f, 107f)

    /** El taller de motores de Abel: la nave de ladrillo oscuro con su portón y, encima, el cuarto de Tadeo, encalado, con una sola ventana. */
    private fun DrawScope.taller(v: VistaFrente) {
        val c = Cuerpo(302f, 363f, Z + 1f, 10f, 0f, 4.9f); val en = c.en
        // El depósito del agua, en su castillete.
        val d = c.f(0.84f, 1f); val hierro = v.cara(C.HIERRO, FRENTE, en); for (x in listOf(-4f, 4f)) drawLine(hierro, d + Offset(x, 0f), d + Offset(x * 0.8f, -7f), 1f); drawLine(hierro, d + Offset(-4f, 0f), d + Offset(3.4f, -6f), 0.6f)
        drawRect(Brush.horizontalGradient(FormasFrente.redondo(v, C.CHAPA, en), d.x - 5f, d.x + 5f), d + Offset(-5f, -14f), Size(10f, 7.4f)); drawPath(poligono(d + Offset(-5.6f, -14f), d + Offset(5.6f, -14f), d + Offset(0f, -17f)), v.cara(v.nevado(C.CHAPA), V3(0f, 0.8f, -0.5f), en))
        val t = Cuerpo(304f, 329f, Z + 3f, 7f, 4.9f, 8.3f)
        muros(v, t, lerp(C.HUESO, C.POLVO, 0.14f)); tejado(v, t, 1.5f, C.OXIDO, 0.7f)
        // El cuarto de Tadeo: una sola ventana, ancha, con su alféizar; la tubería de la estufa.
        val luz = v.ventanaDeTadeo; val q = VENTANA_DE_TADEO + Offset(-4.6f, -4.4f); val w = Size(9.2f, 8f)
        drawRect(v.cara(C.HIERRO, FRENTE, en), q - Offset(1.1f, 1.1f), Size(w.width + 2.2f, w.height + 2.2f)); drawRect(if (luz) lerp(C.VENTANA, Color.White, 0.3f) else v.l.tono(lerp(C.HIERRO, C.TINTA, 0.35f), 0.06f), q, w)
        if (!luz) drawPath(poligono(q + Offset(0.6f, 5f), q + Offset(5f, 0.4f), q + Offset(7f, 0.4f), q + Offset(0.6f, 7f)), v.l.medio.copy(alpha = 0.25f))
        val palo = v.cara(C.HIERRO, FRENTE, en); drawLine(palo, q + Offset(w.width / 2f, 0f), q + Offset(w.width / 2f, w.height), 0.9f); drawLine(palo, q + Offset(0f, w.height * 0.42f), q + Offset(w.width, w.height * 0.42f), 0.8f)
        drawRect(v.cara(v.nevado(C.HUESO_VIEJO), FormasFrente.ARRIBA, en), q + Offset(-1.8f, w.height + 0.6f), Size(w.width + 3.6f, 1.2f))
        if (luz) { mancha(VENTANA_DE_TADEO, 20f, 16f, C.VENTANA, 0.7f * v.noche); mancha(VENTANA_DE_TADEO + Offset(0f, 1f), 7f, 6f, Color.White, 0.3f * v.noche) }
        muros(v, c, C.LADRILLO_HONDO, C.CHAPA)
        // El portón, abierto a medias: dentro, el motor colgado; la hoja verde corrida a un lado, y encima la rueda del oficio.
        val a = c.f(0.36f, 0.84f); val b = c.f(0.8f, 0f); val dentro = v.ventanas > 0.3f && !v.apagado && !v.sellado
        drawRect(v.cara(C.HIERRO, FRENTE, en), a - Offset(1f, 1.4f), Size(b.x - a.x + 14f, 1.8f)); drawRect(lerp(v.l.tono(Color(0xFF241F1F), 0.08f), C.AMBAR, if (dentro) 0.8f * v.noche else 0f), a, Size(b.x - a.x, b.y - a.y))
        val motor = v.l.tono(if (v.noche > 0.3f && dentro) lerp(C.OXIDO_HONDO, C.TINTA, 0.4f) else lerp(C.HIERRO_CLARO, C.TINTA, 0.35f)); drawLine(motor, Offset(a.x + 9f, a.y), Offset(a.x + 9f, a.y + 6f), 0.8f); drawRoundRect(motor, Offset(a.x + 4f, a.y + 6f), Size(11f, 6.4f), CornerRadius(1.6f)); drawRect(motor, Offset(a.x + 6f, a.y + 4.8f), Size(6f, 1.6f))
        val x0 = if (v.sellado) a.x - 0.4f else b.x - 5f; val ancho = if (v.sellado) b.x - a.x + 0.8f else 15f; val hoja = v.cara(C.HIERRO_CLARO, FRENTE, en)
        drawRect(hoja, Offset(x0, a.y), Size(ancho, b.y - a.y)); var x = x0 + 3f; while (x < x0 + ancho) { drawLine(lerp(hoja, C.TINTA, 0.35f), Offset(x, a.y), Offset(x, b.y), 0.6f); x += 3f }
        if (v.sellado) { val o = Offset(x0 + ancho / 2f, a.y + 8f); drawRect(v.cara(C.MARMOL, FRENTE, en), o - Offset(4.4f, 5f), Size(8.8f, 10f)); drawCircle(v.cara(C.PILOTO_ROJO, FRENTE, en), 2f, o + Offset(0f, 1.4f)); drawRect(v.cara(C.BRONCE, FRENTE, en), o - Offset(3f, 3.4f), Size(6f, 1.2f)) }
        if (v.noche > 0.3f && dentro) mancha((a + b) * 0.5f, 18f, 12f, C.AMBAR, 0.4f * v.noche)
        val rueda = c.f(0.16f, 0.52f); val bronce = v.cara(lerp(C.HUESO_VIEJO, C.OXIDO, 0.2f), FRENTE, en); for (k in 0 until 8) { val g = Math.PI * k / 4; drawLine(bronce, rueda, rueda + Offset((4.6 * cos(g)).toFloat(), (4.6 * sin(g)).toFloat()), 1.6f) }; drawCircle(bronce, 3.5f, rueda); drawCircle(v.cara(C.LADRILLO_HONDO, FRENTE, en), 1.5f, rueda)
    }

    // ---------------------------------------------------------------- Todo

    /** El barrio entero, de lo lejano a lo cercano, con el muro del muelle en que se apoya. */
    fun DrawScope.pueblo(v: VistaFrente) {
        for (k in BARRIO.take(4)) casa(v, k)
        prefectura(v)
        // La ladera de las terrazas: tierra y ladrillo hondo, para que entre las casas no se vea el cielo.
        val ladera = v.cara(v.nevado(lerp(C.LADRILLO_HONDO, C.ESCORIA, 0.45f), v.nieve * 0.8f), V3(0f, 0.5f, -0.85f), V3(26f, 8f, 100f))
        drawPath(poligono(listOf(Offset(216f, 142f), Offset(222f, 122f), Offset(258f, 112f), Offset(300f, 106f), Offset(320f, 100f), Offset(384f, 98f), Offset(384f, 142f))), ladera)
        for (k in BARRIO.drop(4)) casa(v, k)
        mercado(v); taller(v); relojeria(v)
        if (v.noche > 0.2f && !v.apagado) { mancha(Offset(300f, 137f), 70f, 12f, C.AMBAR, 0.3f * v.noche * v.ventanas); mancha(Offset(300f, 112f), 60f, 22f, C.OXIDO, 0.18f * v.noche) }
        muro(v)
    }

    /** El borde del muelle del pueblo sobre la dársena, con sus norays y sus defensas. */
    private fun DrawScope.muro(v: VistaFrente) {
        val z = Z - 3f; val a = p(0f, 0f, z).y; val b = p(0f, CamaraFrente.AGUA, z).y; val x0 = 214f
        val piedra = v.cara(lerp(C.HORMIGON, C.LADRILLO_HONDO, 0.2f), FRENTE, V3(20f, 0f, z)); val suelo = p(0f, 0f, Z).y
        drawRect(v.cara(v.nevado(C.HORMIGON), V3(0f, 1f, 0f), V3(20f, 0f, z)), Offset(x0, suelo - 0.5f), Size(384f - x0, a - suelo + 0.6f))
        drawRect(piedra, Offset(x0, a), Size(384f - x0, b - a + 0.4f)); drawRect(lerp(piedra, C.TINTA, 0.35f), Offset(x0, b - 1.6f), Size(384f - x0, 2f))
        for (k in 0..7) drawRect(lerp(piedra, C.TINTA, 0.55f), Offset(x0 + 8f + 21f * k, a + 0.6f), Size(2.6f, 4f))
    }
}
