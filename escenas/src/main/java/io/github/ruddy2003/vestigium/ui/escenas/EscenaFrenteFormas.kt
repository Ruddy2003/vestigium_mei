package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.p
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.cos
import kotlin.math.sin

/**
 * Las formas con que se arma el puerto de Halde: cajas, cilindros de pie y prismas de ocho caras (los cascos), en metros y
 * con la cámara de [CamaraFrente]. Cada cara pide su color a [VistaFrente.cara], con su lado de luz y su lado de sombra.
 */
internal object FormasFrente {
    val ARRIBA = V3(0f, 1f, 0f)
    val FRENTE = V3(0f, 0f, -1f)
    val IZQUIERDA = V3(-1f, 0f, 0f)
    val DERECHA = V3(1f, 0f, 0f)

    /** Una caja de lados rectos, de [x0] a [x1], de [z0] (cerca) a [z1] y de [y0] a [y1]: la tapa, el lado que se ve y el frente. */
    fun DrawScope.caja(v: VistaFrente, x0: Float, x1: Float, z0: Float, z1: Float, y0: Float, y1: Float, c: Color, tapa: Color = c, lejos: Float = CamaraFrente.lejos(z0), nieve: Float = v.nieve) {
        val en = V3((x0 + x1) / 2f, (y0 + y1) / 2f, z0)
        if (y1 < CamaraFrente.OJO) drawPath(poligono(p(x0, y1, z0), p(x1, y1, z0), p(x1, y1, z1), p(x0, y1, z1)), v.cara(v.nevado(tapa, nieve), ARRIBA, V3(en.x, y1, z0), lejos))
        if (x0 > 0f) drawPath(poligono(p(x0, y0, z0), p(x0, y1, z0), p(x0, y1, z1), p(x0, y0, z1)), v.cara(c, IZQUIERDA, V3(x0, en.y, z0), lejos))
        if (x1 < 0f) drawPath(poligono(p(x1, y0, z0), p(x1, y1, z0), p(x1, y1, z1), p(x1, y0, z1)), v.cara(c, DERECHA, V3(x1, en.y, z0), lejos))
        drawPath(poligono(p(x0, y0, z0), p(x1, y0, z0), p(x1, y1, z0), p(x0, y1, z0)), v.cara(c, V3(0f, 0.1f, -1f), en, lejos))
    }

    /** Los colores de un cuerpo redondo que está en [en], de su lado izquierdo al derecho: luz, propio y sombra según el sol. */
    fun redondo(v: VistaFrente, c: Color, en: V3): List<Color> {
        val iz = v.cara(c, V3(-0.9f, 0.1f, -0.42f), en); val med = v.cara(c, V3(0f, 0.15f, -0.98f), en); val der = v.cara(c, V3(0.9f, 0.1f, -0.42f), en)
        return listOf(lerp(iz, med, 0.15f), lerp(iz, med, 0.7f), lerp(med, der, 0.55f), der)
    }

    /** Un cilindro de pie: centro en ([x], [z]), radio [r], de [y0] a [y1], con su tapa si se ve desde arriba. */
    fun DrawScope.cilindro(v: VistaFrente, x: Float, z: Float, r: Float, y0: Float, y1: Float, c: Color, tapa: Color = c, nieve: Float = v.nieve) {
        fun aro(y: Float) = (0..16).map { val a = Math.PI * 2.0 * it / 16.0; p(x + r * cos(a).toFloat(), y, z + r * sin(a).toFloat()) }
        val abajo = aro(y0); val arriba = aro(y1); val en = V3(x, (y0 + y1) / 2f, z)
        val izq = p(x - r, y0, z).x; val der = p(x + r, y0, z).x
        drawPath(poligono(envolvente(abajo + arriba)), Brush.horizontalGradient(redondo(v, c, en), izq, der))
        if (y1 < CamaraFrente.OJO) drawPath(poligono(arriba), v.cara(v.nevado(tapa, nieve), ARRIBA, V3(x, y1, z)))
    }

    /** Una faja pintada alrededor de un cilindro: solo la cara de acá, sin tapa. */
    fun DrawScope.faja(v: VistaFrente, x: Float, z: Float, r: Float, y0: Float, y1: Float, c: Color) {
        fun aro(y: Float) = (0..10).map { val a = Math.PI + Math.PI * it / 10.0; p(x + r * cos(a).toFloat(), y, z + r * sin(a).toFloat()) }
        drawPath(poligono(aro(y0) + aro(y1).reversed()), Brush.horizontalGradient(redondo(v, c, V3(x, (y0 + y1) / 2f, z)), p(x - r, y0, z).x, p(x + r, y0, z).x))
    }

    /** El lugar y el rumbo de una nave: su [centro], hacia dónde apunta la proa ([rumbo], en grados desde el fondo) y cuántos metros mide cada unidad ([e]). */
    class Marco(private val centro: V3, rumbo: Float, val e: Float = 1f) {
        private val s = sin(Math.toRadians(rumbo.toDouble())).toFloat()
        private val c = cos(Math.toRadians(rumbo.toDouble())).toFloat()
        val eje = V3(s, 0f, c)
        val lado = V3(c, 0f, -s)
        fun q(t: Float, u: Float, h: Float): V3 = V3(centro.x + (s * t + c * u) * e, centro.y + h * e, centro.z + (c * t - s * u) * e)
        fun d(t: Float, u: Float, h: Float): V3 = V3(s * t + c * u, h, c * t - s * u)
    }

    /** Un corte de un casco: a [t] del centro (hacia la proa), media manga [w], de [bajo] a [alto]. */
    class Corte(val t: Float, val w: Float, val bajo: Float, val alto: Float)

    /** La sección de ocho lados de las naves del Directorio: (parte de la media manga, parte del alto), en redondo. */
    val OCHO = listOf(Offset(-0.7f, 1f), Offset(0.7f, 1f), Offset(1f, 0.74f), Offset(1f, 0.26f), Offset(0.7f, 0f), Offset(-0.7f, 0f), Offset(-1f, 0.26f), Offset(-1f, 0.74f))

    private fun esquina(m: Marco, c: Corte, i: Int): V3 { val s = OCHO[i % 8]; return m.q(c.t, s.x * c.w, c.bajo + (c.alto - c.bajo) * s.y) }

    /** Un prisma de ocho caras entre los cortes [a] y [b], con la tapa de cada punta si se ve. [color] da el propio de cada cara. */
    fun DrawScope.prisma(v: VistaFrente, m: Marco, a: Corte, b: Corte, lejos: Float, tapas: Boolean = true, cara: ((Color, V3, V3) -> Color)? = null, color: (Int) -> Color) {
        val medio = (esquina(m, a, 0) + esquina(m, b, 4) + esquina(m, a, 4) + esquina(m, b, 0)) * 0.25f
        for (i in 0 until 8) {
            val q = listOf(esquina(m, a, i), esquina(m, b, i), esquina(m, b, i + 1), esquina(m, a, i + 1)); val en = (q[0] + q[2]) * 0.5f
            val n = CamaraFrente.normalDe(q[0], q[1], q[2], en - medio)
            if (!CamaraFrente.seVe(en, n)) continue
            val k = cara?.invoke(color(i), n, en) ?: v.cara(color(i), n, en, lejos); val f = poligono(p(q[0]), p(q[1]), p(q[2]), p(q[3]))
            drawPath(f, k); drawPath(f, k, style = Stroke(0.35f))
        }
        if (tapas) for ((c, s) in listOf(a to (if (a.t < b.t) -1f else 1f), b to (if (b.t < a.t) -1f else 1f))) {
            val n = m.d(s, 0f, 0f); val en = m.q(c.t, 0f, (c.bajo + c.alto) / 2f)
            if (CamaraFrente.seVe(en, n)) drawPath(poligono((0 until 8).map { p(esquina(m, c, it)) }), cara?.invoke(color(2), n, en) ?: v.cara(color(2), n, en, lejos))
        }
    }

    /** El trazo de una cara del prisma, para pintar ventanas o franjas en su costado: el punto a [t] y [y] (parte del alto) por el [lado]. */
    fun costado(m: Marco, t: Float, w: Float, bajo: Float, alto: Float, y: Float, lado: Float): Offset = p(m.q(t, w * lado * 1.01f, bajo + (alto - bajo) * y))

    /** Un aro alrededor del eje de una nave: a [t] del centro, a la altura [h] de su eje, con sus radios y su [ancho]. */
    class Aro(val t: Float, val h: Float, val fuera: Float, val dentro: Float, val ancho: Float)

    /**
     * Medio [aro]: la mitad de allá ([cerca] falso), que se pinta antes que el casco y enseña su cara de dentro, o la de acá,
     * que pasa por delante y enseña la de fuera. Así el casco queda dentro del aro.
     */
    fun DrawScope.medioAro(v: VistaFrente, m: Marco, aro: Aro, cerca: Boolean, color: Color, lejos: Float, cara: ((Color, V3, V3) -> Color)? = null) {
        fun tono(c: Color, n: V3, en: V3) = cara?.invoke(c, n, en) ?: v.cara(c, n, en, lejos)
        val o = m.q(aro.t, 0f, aro.h); val ojo = V3(0f, CamaraFrente.OJO, 0f) - o
        val hacia = kotlin.math.atan2(CamaraFrente.porPunto(ojo, V3(0f, 1f, 0f)), CamaraFrente.porPunto(ojo, m.lado))
        val g0 = hacia + if (cerca) 0f else Math.PI.toFloat()
        val s = if (CamaraFrente.porPunto(ojo, m.eje) > 0f) 1f else -1f                // la punta del aro que mira hacia aquí
        val pasos = 14
        fun q(k: Int, r: Float, t: Float): Offset { val g = g0 - Math.PI.toFloat() / 2f * 1.02f + Math.PI.toFloat() * 1.02f * k / pasos; return p(m.q(aro.t + t, cos(g) * r, aro.h + sin(g) * r)) }
        fun normal(k: Int, signo: Float): V3 { val g = g0 - Math.PI.toFloat() / 2f + Math.PI.toFloat() * k / pasos; return m.d(0f, cos(g) * signo, sin(g) * signo) }
        val media = aro.ancho / 2f; val r = if (cerca) aro.fuera else aro.dentro; val signo = if (cerca) 1f else -1f
        val banda = (0..pasos).map { q(it, r, media * s) } + (pasos downTo 0).map { q(it, r, -media * s) }
        val a = q(0, r, 0f); val b = q(pasos, r, 0f)
        drawPath(poligono(banda), Brush.linearGradient(listOf(1, pasos / 2, pasos - 1).map { tono(if (cerca) color else lerp(color, ColorFrente.HIERRO, 0.35f), normal(it, signo), o) }, a, b))
        val canto = (0..pasos).map { q(it, aro.fuera, media * s) } + (pasos downTo 0).map { q(it, aro.dentro, media * s) }
        drawPath(poligono(canto), tono(lerp(color, ColorFrente.HUESO, 0.18f), m.d(s, 0f, 0f), o))
    }

    /**
     * El emblema de la red (el de todo el tema, `TrazosFrente.emblemaRed`), pintado en cualquier plano: [en] lleva un punto del
     * círculo de radio 1 al lienzo. El aro, roto arriba a la derecha; la célula, en el centro; y la chispa de tres trazos.
     */
    fun DrawScope.emblema(en: (Float, Float) -> Offset, color: Color, grueso: Float) {
        fun q(g: Double, r: Float): Offset { val a = Math.toRadians(g); return en((r * cos(a)).toFloat(), (r * sin(a)).toFloat()) }
        drawPath(Path().apply { for (i in 0..30) { val o = q(80.0 + 300.0 * i / 30, 1f); if (i == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y) } }, color, style = Stroke(grueso, cap = StrokeCap.Round))
        drawCircle(color, grueso * 1.05f, en(0f, 0f))
        for ((g, r) in listOf(68.0 to 1.16f, 50.0 to 1.42f, 32.0 to 1.16f)) drawLine(color, q(g, 0.44f), q(g, r), grueso, StrokeCap.Round)
    }

    /**
     * La chispa pintada de noche y de prisa: el mismo dibujo que [emblema], pero de brocha seca: el aro tiembla, engorda y se
     * queda sin pintura, y [chorros] gotas se escurren hacia abajo. Se tiene que encontrar al mirar, no saltar a la vista.
     */
    fun DrawScope.chispa(en: (Float, Float) -> Offset, color: Color, grueso: Float, chorros: Int = 1) {
        val az = Azar(Semilla.de("frente", "chispa pintada")); val pasos = 18; val e = 0.5f * (en(1f, 0f) - en(-1f, 0f)).getDistance()
        fun q(g: Double, r: Float): Offset { val a = Math.toRadians(g); return en((r * cos(a)).toFloat(), (r * sin(a)).toFloat()) }
        // El aro, de una pasada: una cinta de ancho desigual; al final, la brocha ya va seca y se parte en dos pelos.
        val radios = (0..pasos).map { 1f + az.entre(-0.06f, 0.06f) }; val anchos = (0..pasos).map { grueso / e * az.entre(0.38f, 0.68f) * (1f - 0.35f * it / pasos) }
        fun g(i: Int) = 88.0 + 292.0 * i / pasos
        fun cinta(de: Int, a: Int, d0: Float, d1: Float) = drawPath(Path().apply { for (i in de..a) { val o = q(g(i), radios[i] + anchos[i] * d1); if (i == de) moveTo(o.x, o.y) else lineTo(o.x, o.y) }; for (i in a downTo de) { val o = q(g(i), radios[i] + anchos[i] * d0); lineTo(o.x, o.y) }; close() }, color)
        cinta(0, 13, -1f, 1f); cinta(13, pasos, 0.35f, 1f); cinta(13, pasos - 1, -0.9f, -0.2f)
        drawCircle(color, grueso * 0.8f, en(0.05f, -0.04f))
        for ((g, r, w) in listOf(Triple(70.0, 1.1f, 0.8f), Triple(49.0, 1.4f, 1.1f), Triple(30.0, 1.12f, 0.7f))) drawLine(color, q(g, 0.46f), q(g, r), grueso * w, StrokeCap.Round)
        for ((a, l) in listOf(-0.42f to 0.8f, 0.3f to 0.5f, -0.05f to 1.1f).take(chorros)) drawLine(color.copy(alpha = color.alpha * 0.75f), en(a, -0.9f), en(a, -0.9f - l), grueso * 0.5f, StrokeCap.Round)
    }

    /** Un trazo por varios puntos del mundo. */
    fun trazo(puntos: List<V3>): Path = Path().apply { puntos.forEachIndexed { i, q -> val o = p(q); if (i == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y) } }
}
