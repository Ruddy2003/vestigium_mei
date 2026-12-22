package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.xEn
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * El barrio de ladrillo, que sube en terrazas del muelle a la montaña. Se cuentan **cuatro edificios**, cada uno con su
 * silueta y su color: **el mercado** (tres naves de hierro y cristal), con **la relojería de Odila** en su esquina, más alta y
 * clara, con el reloj grande en el hastial; **el taller de motores de Abel**, ancho y bajo, con el cuarto de Tadeo encima; y,
 * arriba y al fondo, **la Prefectura**, de mármol blanco con cúpula de bronce. El resto del barrio es una sola masa.
 */
internal object PuebloFrente {
    private val C = ColorFrente
    private val FRENTE = V3(0f, 0f, -1f)
    private val IZQUIERDA = V3(-1f, 0f, 0f)

    private const val Z = 70f

    /** Un cuerpo de caja, dado por sus columnas del lienzo en la fachada ([a] y [b]): fachada en [z], [hondo] metros de fondo. */
    private class Cuerpo(a: Float, b: Float, val z: Float, val hondo: Float, val y0: Float, val y1: Float) {
        val x0 = xEn(a, z); val x1 = xEn(b, z)
        fun f(x: Float, y: Float): Offset = p(x0 + (x1 - x0) * x, y0 + (y1 - y0) * y, z)
    }

    private fun DrawScope.caja(v: VistaFrente, c: Cuerpo, muro: Color, remate: Color? = null) {
        val en = V3((c.x0 + c.x1) / 2f, (c.y0 + c.y1) / 2f, c.z)
        if (c.x0 > 0f) drawPath(poligono(p(c.x0, c.y0, c.z), p(c.x0, c.y1, c.z), p(c.x0, c.y1, c.z + c.hondo), p(c.x0, c.y0, c.z + c.hondo)), v.cara(muro, IZQUIERDA, en))
        val color = v.cara(muro, FRENTE, en); val a = c.f(0f, 1f); val b = c.f(1f, 0f)
        drawRect(Brush.verticalGradient(listOf(color, lerp(color, v.cara(C.LADRILLO_HONDO, FRENTE, en), 0.25f)), a.y, b.y), a, Size(b.x - a.x, b.y - a.y))
        if (remate != null) drawRect(v.cara(remate, V3(0f, 0.7f, -0.7f), en), a - Offset(0.7f, 1.1f), Size(b.x - a.x + 1.4f, 1.9f))
    }

    private fun DrawScope.ventana(v: VistaFrente, c: Cuerpo, x: Float, y: Float, w: Float, h: Float, encendida: Boolean) {
        val a = c.f(x, y + h); val b = c.f(x + w, y)
        drawRect(if (encendida) lerp(C.VENTANA, Color.White, 0.1f) else v.l.tono(Color(0xFF33302F), 0.12f), a, Size(b.x - a.x, b.y - a.y))
        if (encendida) mancha((a + b) * 0.5f, 7f, 6f, C.AMBAR, 0.35f * v.noche)
    }

    // ---------------------------------------------------------------- El barrio, detrás

    private class Casa(val a: Float, val b: Float, val z: Float, val y0: Float, val y1: Float, val muro: Color, val pico: Float)

    /** El resto del barrio: dos hileras de casas de ladrillo hondo con tejado de chapa, todas de la misma familia. */
    private val BARRIO = listOf(
        Casa(232f, 247f, 92f, 5f, 11.5f, C.LADRILLO_HONDO, 1.6f), Casa(247f, 266f, 92f, 5f, 13.5f, C.LADRILLO, 0f), Casa(266f, 283f, 92f, 5f, 12f, C.LADRILLO_HONDO, 1.8f),
        Casa(300f, 316f, 92f, 5f, 12.6f, C.LADRILLO, 0f), Casa(316f, 334f, 92f, 5f, 14.6f, C.LADRILLO_HONDO, 2f), Casa(334f, 356f, 92f, 5f, 15.6f, C.LADRILLO, 0f),
    )

    private fun DrawScope.casa(v: VistaFrente, k: Casa) {
        val c = Cuerpo(k.a, k.b, k.z, 9f, k.y0, k.y1)
        caja(v, c, k.muro, if (k.pico == 0f) C.CHAPA else null)
        val en = V3(c.x0, c.y1, c.z)
        if (k.pico > 0f) {
            val techo = v.cara(C.CHAPA, V3(0f, 0.75f, -0.65f), en)
            drawPath(poligono(p(c.x0 - 0.3f, c.y1, c.z), p(c.x1 + 0.3f, c.y1, c.z), p(c.x1 - 0.5f, c.y1 + k.pico, c.z + 4f), p(c.x0 + 0.5f, c.y1 + k.pico, c.z + 4f)), techo)
        }
        val az = Azar(Semilla.de("frente", "casa", k.a.toInt()))
        val n = 3; for (i in 0 until n) for (j in 0..1) ventana(v, c, 0.14f + 0.28f * i, 0.32f + 0.32f * j, 0.13f, 0.18f, v.noche > 0.3f && az.entero(100) < 62)
    }

    // ---------------------------------------------------------------- La Prefectura

    /** La Prefectura: la escalinata, el cuerpo de mármol con columnas y la cúpula de bronce. Lo único blanco y frío del puerto. */
    private fun DrawScope.prefectura(v: VistaFrente) {
        val z = 125f; val c = Cuerpo(322f, 349f, z, 10f, 15.5f, 23f); val en = V3(c.x0, 20f, z); val lejos = 0.16f
        fun k(col: Color, n: V3) = v.cara(col, n, en, lejos)
        for ((i, y) in listOf(14.2f, 15f).withIndex()) { val a = p(c.x0 - 1.6f + 0.7f * i, y + 0.9f, z - 2f); val b = p(c.x1 + 1.6f - 0.7f * i, y, z - 2f); drawRect(k(lerp(C.MARMOL, C.HORMIGON, 0.25f * i), V3(0f, 0.8f, -0.6f)), a, Size(b.x - a.x, b.y - a.y)) }
        val a = c.f(0f, 1f); val b = c.f(1f, 0f)
        drawRect(k(lerp(C.MARMOL, C.HORMIGON, 0.75f), FRENTE), a, Size(b.x - a.x, b.y - a.y))
        for (i in 0..5) { val x = a.x + (b.x - a.x) * (0.06f + 0.176f * i); drawRect(k(C.MARMOL, V3(0.3f, 0.3f, -0.9f)), Offset(x - 1.1f, a.y), Size(2.2f, b.y - a.y)) }
        drawRect(k(C.MARMOL, V3(0f, 0.6f, -0.8f)), a - Offset(1f, 2.4f), Size(b.x - a.x + 2f, 3f))
        // El tambor y la cúpula.
        val xm = (a.x + b.x) / 2f; val y = a.y - 2.4f
        drawRect(k(lerp(C.MARMOL, C.HORMIGON, 0.2f), FRENTE), Offset(xm - 6.4f, y - 3.4f), Size(12.8f, 3.6f))
        val cupula = Path().apply { moveTo(xm - 7f, y - 3f); cubicTo(xm - 7f, y - 13f, xm - 2.4f, y - 15.4f, xm, y - 15.6f); cubicTo(xm + 2.4f, y - 15.4f, xm + 7f, y - 13f, xm + 7f, y - 3f); close() }
        val luz = k(lerp(C.BRONCE, C.AMBAR, 0.25f), V3(0.5f, 0.6f, -0.5f)); val som = k(C.BRONCE, V3(-0.8f, 0.2f, -0.3f))
        drawPath(cupula, Brush.horizontalGradient(if (v.r.lat > 0f) listOf(som, luz) else listOf(luz, som), xm - 7f, xm + 7f))
        drawLine(luz, Offset(xm, y - 15f), Offset(xm, y - 19.5f), 1f)
        if (v.noche > 0.3f) { mancha(Offset(xm, b.y - 5f), 22f, 13f, Color(0xFFE6F2EC), 0.62f * v.noche); mancha(Offset(xm, y - 7f), 11f, 11f, Color(0xFFF2E8CE), 0.42f * v.noche) }
    }

    // ---------------------------------------------------------------- El mercado y la relojería

    /** El mercado: tres naves de hierro y cristal, de testero redondo, una junto a otra. */
    private fun DrawScope.mercado(v: VistaFrente) {
        val base = 0f; val muro = 3.2f; val z = Z + 1f; val en = V3(xEn(255f, z), 3f, z)
        val a0 = 222f; val w = 18.6f
        for (i in 0..2) {
            val x0 = xEn(a0 + w * i, z); val x1 = xEn(a0 + w * (i + 1) - 0.4f, z); val xm = (x0 + x1) / 2f; val r = (x1 - x0) / 2f
            val arco = (0..12).map { k -> val t = Math.PI * (1.0 - k / 12.0); p(xm + (r * kotlin.math.cos(t)).toFloat(), muro + (r * 1.45f * kotlin.math.sin(t)).toFloat(), z) }
            val hierro = v.cara(C.HIERRO_CLARO, FRENTE, en)
            drawPath(poligono(listOf(p(x0, base, z)) + arco + p(x1, base, z)), hierro)
            // El cristal: refleja el cielo; de noche, lo que hay encendido dentro.
            val dentro = (0..12).map { k -> val t = Math.PI * (1.0 - k / 12.0); p(xm + (r * 0.84 * kotlin.math.cos(t)).toFloat(), muro + (r * 1.45f * 0.86f * kotlin.math.sin(t)).toFloat(), z) }
            val dia = lerp(v.l.tono(lerp(C.VIDRIO, C.HIERRO_CLARO, 0.25f), 0.1f), v.l.medio, 0.4f)
            drawPath(poligono(dentro), lerp(dia, lerp(C.AMBAR, v.l.tono(C.LADRILLO_HONDO), 0.3f), 0.85f * v.noche))
            for (g in listOf(45, 90, 135)) { val t = Math.toRadians(g.toDouble()); drawLine(hierro, p(xm, muro, z), p(xm + (r * kotlin.math.cos(t)).toFloat(), muro + (r * 1.45f * kotlin.math.sin(t)).toFloat(), z), 0.8f) }
            val puerta = listOf(p(xm - r * 0.62f, base, z), p(xm + r * 0.62f, base, z), p(xm + r * 0.62f, muro * 0.86f, z), p(xm - r * 0.62f, muro * 0.86f, z))
            drawPath(poligono(puerta), lerp(v.l.tono(Color(0xFF3A3130), 0.1f), C.AMBAR, 0.55f * v.noche))
        }
        if (v.noche > 0.3f) mancha(p(xEn(250f, z), 3f, z), 34f, 12f, C.AMBAR, 0.3f * v.noche)
    }

    /**
     * La relojería de Odila, en la esquina del mercado: la casa más alta de la primera fila, de ladrillo claro, con su
     * hastial escalonado y **el reloj** de esfera grande. Abierta, quemada (desde la redada) o con la puerta nueva.
     */
    private fun DrawScope.relojeria(v: VistaFrente) {
        val quemada = v.relojeria > 0.6f; val nueva = v.relojeria in 0.1f..0.6f
        val c = Cuerpo(278f, 303f, Z, 9f, 0f, 9f); val en = V3(c.x0, 5f, Z)
        val muro = if (quemada) lerp(C.LADRILLO_CLARO, C.TINTA, 0.5f) else C.LADRILLO_CLARO
        val a = c.f(0f, 1f); val b = c.f(1f, 1f); val e = (b.x - a.x) / 6f; val h = 3.1f
        val color = v.cara(muro, FRENTE, en)
        if (!quemada) drawPath(poligono(listOf(a, a + Offset(e, 0f), a + Offset(e, -h), a + Offset(2f * e, -h), a + Offset(2f * e, -2f * h), b + Offset(-2f * e, -2f * h), b + Offset(-2f * e, -h), b + Offset(-e, -h), b + Offset(-e, 0f), b)), color)
        else drawPath(poligono(listOf(a, a + Offset(0.6f * e, -2f), a + Offset(1.6f * e, -0.6f), a + Offset(2.4f * e, 4f), a + Offset(4f * e, 3f), a + Offset(5.2f * e, -1f), b)), color)
        caja(v, c, muro)
        // La tienda: el escaparate ancho, con su toldo verde petróleo.
        val s = c.f(0.1f, 0.3f); val t = c.f(0.9f, 0.03f)
        drawRect(if (quemada) v.l.tono(Color(0xFF1C1716), 0.08f) else lerp(v.l.tono(Color(0xFF3B4A46), 0.1f), C.VENTANA, 0.9f * v.noche), s, Size(t.x - s.x, t.y - s.y))
        if (!quemada) drawPath(poligono(s + Offset(-1f, 0.4f), Offset(t.x + 1f, s.y + 0.4f), Offset(t.x + 2f, s.y + 3.4f), s + Offset(-2f, 3.4f)), v.cara(if (nueva) C.OXIDO else C.HIERRO_CLARO, V3(0f, 0.7f, -0.7f), en))
        if (nueva) { val q = c.f(0.62f, 0.27f); drawRect(v.cara(C.AMBAR, FRENTE, en), q, Size(5f, t.y - q.y)) }
        for (i in 0..1) ventana(v, c, 0.13f + 0.5f * i, 0.4f, 0.22f, 0.15f, v.noche > 0.3f && !quemada && i == 0)
        // El reloj.
        val o = c.f(0.5f, 0.84f); val r = 7f
        if (v.noche > 0.3f && !quemada) mancha(o, 17f, 16f, C.VENTANA, 0.5f * v.noche)
        drawCircle(v.cara(C.HIERRO, FRENTE, en), r + 1.2f, o)
        drawCircle(if (quemada) v.l.tono(Color(0xFF4A403A), 0.1f) else lerp(v.cara(lerp(C.HUESO, Color.White, 0.4f), FRENTE, en), Color(0xFFFFE9B8), 0.9f * v.noche), r, o)
        val aguja = if (quemada) v.l.tono(C.TINTA) else lerp(C.TINTA, C.HIERRO, 0.3f)
        val hora = if (quemada) 9.7 else v.m.hora; val g1 = Math.toRadians(hora % 12 * 30.0); val g2 = Math.toRadians(hora % 1 * 360.0)
        drawLine(aguja, o, o + Offset((3.7 * kotlin.math.sin(g1)).toFloat(), (-3.7 * kotlin.math.cos(g1)).toFloat()), 1.6f); drawLine(aguja, o, o + Offset((5.6 * kotlin.math.sin(g2)).toFloat(), (-5.6 * kotlin.math.cos(g2)).toFloat()), 1.1f)
    }

    // ---------------------------------------------------------------- El taller de Abel

    /** Si la ventana de Tadeo está encendida: de 23 a 2, en su lectura; nunca mientras anda escondido o en la Cresta. */
    private fun ventanaDeTadeo(v: VistaFrente): Boolean = v.m.estado.isEmpty() && (v.m.hora >= 23.0 || v.m.hora < 2.0) && v.noche > 0.3f

    /** El taller de motores de Abel: la nave ancha y baja de portón grande y, encima, el cuarto de Tadeo, como un cajón de chapa. */
    private fun DrawScope.taller(v: VistaFrente) {
        val c = Cuerpo(306f, 356f, Z + 1f, 10f, 0f, 5.6f); val en = V3(c.x0, 4f, Z)
        caja(v, c, C.LADRILLO, C.CHAPA)
        val a = c.f(0.12f, 0.8f); val b = c.f(0.52f, 0f)
        drawRect(lerp(v.l.tono(Color(0xFF2B2726), 0.08f), C.AMBAR, 0.75f * v.noche), a, Size(b.x - a.x, b.y - a.y))
        drawRect(v.cara(C.HIERRO_CLARO, FRENTE, en), Offset(b.x, a.y), Size(8f, b.y - a.y))
        if (v.noche > 0.3f) mancha((a + b) * 0.5f, 18f, 12f, C.AMBAR, 0.4f * v.noche)
        val t = Cuerpo(318f, 344f, Z + 3f, 7f, 5.6f, 9.6f)
        caja(v, t, lerp(C.CHAPA, C.HIERRO_CLARO, 0.35f))
        drawPath(poligono(p(t.x0 - 0.7f, t.y1 - 0.1f, t.z - 0.5f), p(t.x1 + 0.7f, t.y1 - 0.1f, t.z - 0.5f), p(t.x1 + 0.2f, t.y1 + 1.5f, t.z + 4f), p(t.x0 - 0.2f, t.y1 + 1.5f, t.z + 4f)), v.cara(C.OXIDO, V3(0f, 0.8f, -0.6f), en))
        val luz = ventanaDeTadeo(v); val q = t.f(0.24f, 0.8f); val w = t.f(0.62f, 0.3f)
        drawRect(if (luz) lerp(C.VENTANA, Color.White, 0.25f) else v.l.tono(Color(0xFF2C3433), 0.1f), q, Size(w.x - q.x, w.y - q.y))
        drawLine(v.cara(C.HIERRO, FRENTE, en), Offset((q.x + w.x) / 2f, q.y), Offset((q.x + w.x) / 2f, w.y), 0.8f)
        if (luz) mancha((q + w) * 0.5f, 15f, 12f, C.VENTANA, 0.55f * v.noche)
    }

    // ---------------------------------------------------------------- Todo

    /** El barrio entero, de lo lejano a lo cercano, con el muro del muelle en que se apoya. */
    fun DrawScope.pueblo(v: VistaFrente) {
        prefectura(v)
        // La ladera de las terrazas: ladrillo hondo, para que entre las casas no se vea el cielo.
        val ladera = v.cara(lerp(C.LADRILLO_HONDO, C.ESCORIA, 0.45f), V3(0f, 0.5f, -0.85f), V3(26f, 8f, 100f))
        drawPath(poligono(listOf(Offset(224f, 142f), Offset(228f, 121f), Offset(268f, 113f), Offset(306f, 100f), Offset(320f, 92f), Offset(384f, 90f), Offset(384f, 142f))), ladera)
        for (k in BARRIO) casa(v, k)
        // El pretil de la primera terraza.
        mercado(v); taller(v); relojeria(v)
        if (v.noche > 0.2f) { mancha(Offset(300f, 137f), 70f, 12f, C.AMBAR, 0.34f * v.noche); mancha(Offset(300f, 112f), 60f, 22f, C.OXIDO, 0.2f * v.noche) }
        muro(v)
    }

    /** El borde del muelle del pueblo sobre la dársena. */
    private fun DrawScope.muro(v: VistaFrente) {
        val z = Z - 3f; val a = p(0f, 0f, z).y; val b = p(0f, CamaraFrente.AGUA, z).y
        val piedra = v.cara(lerp(C.HORMIGON, C.LADRILLO_HONDO, 0.2f), FRENTE, V3(20f, 0f, z))
        val suelo = p(0f, 0f, Z).y
        drawRect(v.cara(C.HORMIGON, V3(0f, 1f, 0f), V3(20f, 0f, z)), Offset(218f, suelo - 0.5f), Size(170f, a - suelo + 0.6f))
        drawRect(piedra, Offset(218f, a), Size(170f, b - a + 0.4f)); drawRect(lerp(piedra, C.TINTA, 0.35f), Offset(218f, b - 1.6f), Size(170f, 2f))
    }
}
