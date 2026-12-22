package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.eje
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.p
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.lineTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mult
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * **El casco del año** en su grada: una patrullera jubilada del Directorio, un bloque largo de planchas color hueso con sus
 * juntas, sus parches y su óxido, la proa roma de cristales rotos, el puente escalonado, el bloque de motores con su tobera
 * y **el anillo** que la ceñía, un aro delgado, ya partido por arriba. Llega entera cada 10 de marzo y el desguace se la va
 * comiendo plancha a plancha: primero la popa y lo alto, luego las costillas; en febrero queda la quilla en los picaderos.
 */
internal object CascoFrente {
    private val C = ColorFrente

    /** Por dónde va el desguace, según el arco `casco`. */
    enum class Fase { ENTERO, PELADO, COSTILLAS, QUILLA }

    /** Lo que queda del casco: la fase, cuánta chapa sigue puesta ([chapa], de 0 a 1) y hasta dónde llegan las costillas ([costillas], parte del alto). */
    class Estado(val fase: Fase, val chapa: Float, val costillas: Float)

    fun estado(arco: Float): Estado {
        val chapa = ((arco - 0.22f) / 0.72f).coerceIn(0f, 1f)
        val costillas = when { arco >= 0.3f -> 0.9f; arco >= 0.12f -> 0.42f + 0.48f * (arco - 0.12f) / 0.18f; else -> 0.32f + 0.1f * arco / 0.12f }
        return Estado(when { chapa >= 0.95f -> Fase.ENTERO; chapa > 0.3f -> Fase.PELADO; arco > 0.12f -> Fase.COSTILLAS; else -> Fase.QUILLA }, chapa, costillas)
    }

    const val LARGO = 20f

    // ---------------------------------------------------------------- La forma

    /** Una cuaderna: a [t] metros de la proa, media manga [w], de [bajo] a [alto] metros del suelo. */
    private class Cuaderna(val t: Float, val w: Float, val bajo: Float, val alto: Float)

    private fun recta(t: Float) = Cuaderna(t, 2.9f, 2f, 6.2f)
    private val CUERPO = listOf(Cuaderna(0f, 2.1f, 3f, 5.3f), Cuaderna(1.5f, 2.7f, 2.2f, 6f), Cuaderna(3f, 2.9f, 2f, 6.2f), recta(4.7f), recta(6.4f), recta(8.1f), recta(9.8f), recta(11.5f), recta(13.1f), recta(14.4f))
    private val MOTOR = listOf(Cuaderna(14.4f, 3.35f, 1.8f, 6.7f), Cuaderna(16.4f, 3.35f, 1.8f, 6.7f), Cuaderna(18.4f, 3.35f, 1.8f, 6.7f), Cuaderna(LARGO, 3.1f, 2f, 6.4f))

    /** La sección, de lo alto a lo bajo por un lado: (parte de la media manga, parte del alto). Un bloque de cantos matados. */
    private val SECCION = listOf(Offset(0f, 1f), Offset(0.74f, 1f), Offset(1f, 0.85f), Offset(1f, 0.52f), Offset(1f, 0.2f), Offset(0.76f, 0f), Offset(0f, 0f))

    private fun punto(c: Cuaderna, i: Int, lado: Float = 1f): V3 { val s = SECCION[i]; return eje(c.t, s.x * c.w * lado, c.bajo + (c.alto - c.bajo) * s.y) }

    /** El punto del costado a [t] metros de la proa y a [y] (parte del alto), un dedo por fuera de la chapa. */
    private fun en(t: Float, y: Float, fuera: Float = 0.02f): V3 {
        val cs = if (t > 14.4f) MOTOR else CUERPO; val i = cs.indexOfLast { it.t <= t }.coerceIn(0, cs.size - 2); val a = cs[i]; val b = cs[i + 1]; val f = ((t - a.t) / (b.t - a.t)).coerceIn(0f, 1f)
        val bajo = a.bajo + (b.bajo - a.bajo) * f; val alto = a.alto + (b.alto - a.alto) * f
        return eje(t, a.w + (b.w - a.w) * f + fuera, bajo + (alto - bajo) * y)
    }

    // ---------------------------------------------------------------- Las planchas

    /** Una plancha del costado de acá: entre las cuadernas [a] y [b], en la fila [i], con su turno en el desguace y su color. */
    private class Plancha(val a: Cuaderna, val b: Cuaderna, val i: Int, val lado: Float, val turno: Float, val tinte: Int) {
        val q = listOf(punto(a, i, lado), punto(b, i, lado), punto(b, i + 1, lado), punto(a, i + 1, lado))
        val centro = (q[0] + q[2]) * 0.5f
        val n = CamaraFrente.normalDe(q[0], q[1], q[2], centro - eje((a.t + b.t) / 2f, 0f, (a.bajo + a.alto) / 2f))
        val seVe = CamaraFrente.seVe(centro, n)
        fun forma() = poligono(p(q[0]), p(q[1]), p(q[2]), p(q[3]))
    }

    private fun planchas(cs: List<Cuaderna>, lado: Float): List<Plancha> = buildList {
        for (j in cs.size - 2 downTo 0) for (i in 0..5) {
            val az = Azar(Semilla.de("frente", "plancha", cs[j].t.toInt(), i, lado.toInt()))
            add(Plancha(cs[j], cs[j + 1], i, lado, 0.55f * cs[j].t / LARGO + 0.36f * (1f - i / 5f) + 0.09f * az.entero(100) / 100f, az.entero(12)))
        }
    }
    private val DE_ACA = (planchas(MOTOR, 1f) + planchas(CUERPO, 1f)).filter { it.seVe }
    private val DE_ALLA = (planchas(MOTOR, -1f) + planchas(CUERPO, -1f)).filter { !it.seVe && it.i in 1..4 }

    private fun puesta(k: Plancha, chapa: Float): Boolean = chapa >= 0.999f || chapa > 0f && k.turno < 0.1f + 0.9f * chapa
    private fun puesta(t: Float, i: Int, chapa: Float): Boolean = DE_ACA.lastOrNull { it.i == i && it.a.t <= t && it.b.t >= t }?.let { puesta(it, chapa) } ?: false

    /** Dónde corta hoy Tadeo: el canto de la próxima plancha que toca quitar que no tape el anillo; sin planchas, una costilla o la quilla. */
    fun corte(e: Estado): V3 {
        val k = if (e.chapa <= 0.02f) null else DE_ACA.filter { it.i in 1..3 && it.a.t < 13f && (it.b.t < 6.9f || it.a.t > 9f) && puesta(it, e.chapa) }.maxByOrNull { it.turno }
        return k?.let { (it.q[1] + it.q[2]) * 0.5f } ?: eje(6.4f, 2f, 2.7f)
    }

    /** El color de una plancha: hueso arriba, hueso viejo a media altura y la panza de óxido; ninguna igual a la de al lado. */
    private fun propio(k: Plancha): Color {
        val fila = when (k.i) { 0, 1 -> lerp(C.HUESO, C.HUESO_VIEJO, 0.12f); 2 -> C.HUESO; 3 -> lerp(C.HUESO, C.HUESO_VIEJO, 0.55f); else -> lerp(C.HUESO_VIEJO, C.OXIDO_HONDO, 0.78f) }
        val c = if (k.a.t >= 14.4f) lerp(fila, C.CHAPA, 0.32f) else fila
        return when (k.tinte) { 0 -> lerp(c, C.CHAPA, 0.42f); 1 -> lerp(c, C.OXIDO, 0.24f); 2, 3 -> lerp(c, C.HUESO_VIEJO, 0.5f); 4 -> lerp(c, C.CHAPA, 0.2f); 5, 6 -> lerp(c, C.OXIDO_HONDO, 0.1f); 7 -> lerp(c, Color.White, 0.2f); else -> c }
    }

    /** Las planchas que quedan por este lado, de la popa a la proa, con sus juntas y el óxido que baja de cada una. */
    private fun DrawScope.costado(v: VistaFrente, e: Estado, motor: Boolean) {
        val juntas = Path(); val chorros = Path(); val cortos = Path()
        for (k in DE_ACA) {
            if (k.a.t >= 14.4f != motor || !puesta(k, e.chapa)) continue
            val color = v.cara(propio(k), k.n, k.centro); val f = k.forma()
            drawPath(f, if (k.i <= 1) v.cara(v.nevado(propio(k), v.nieve * (if (k.i == 0) 1f else 0.45f)), k.n, k.centro) else color); drawPath(f, color, style = Stroke(0.4f))
            juntas.moveTo(p(k.q[0])); juntas.lineTo(p(k.q[1])); juntas.lineTo(p(k.q[2]))
            if (k.i in 2..4 && k.a.t > 0f) chorrea(k, chorros, cortos)
        }
        val oxido = v.cara(C.OXIDO, CamaraFrente.DERECHA, eje(9f, 3f, 4f))
        drawPath(chorros, oxido.copy(alpha = 0.34f)); drawPath(cortos, oxido.copy(alpha = 0.5f))
        drawPath(juntas, lerp(v.cara(C.HUESO_VIEJO, CamaraFrente.DERECHA, eje(9f, 3f, 4f)), v.l.tono(C.OXIDO_HONDO), 0.7f).copy(alpha = 0.75f), style = Stroke(0.7f, join = StrokeJoin.Miter))
    }

    /** Los chorreones de óxido de una plancha: salen de su junta de arriba y bajan, desiguales. */
    private fun chorrea(k: Plancha, largos: Path, cortos: Path) {
        val az = Azar(Semilla.de("frente", "chorro", k.a.t.toInt(), k.i)); val cuantos = 1 + az.entero(4)
        fun q(s: Float, y: Float): Offset { val a = k.q[0] + (k.q[1] - k.q[0]) * s; val b = k.q[3] + (k.q[2] - k.q[3]) * s; return p(a + (b - a) * y) }
        repeat(cuantos) {
            val s = 0.06f + 0.8f * az.entero(100) / 100f; val w = 0.03f + 0.07f * az.entero(100) / 100f; val largo = 0.3f + 0.65f * az.entero(100) / 100f
            largos.addPath(poligono(q(s, 0f), q(s + w, 0f), q(s + w * 0.7f, largo), q(s + w * 0.3f, largo)))
            cortos.addPath(poligono(q(s + w * 0.15f, 0f), q(s + w * 0.85f, 0f), q(s + w * 0.6f, largo * 0.55f), q(s + w * 0.4f, largo * 0.55f)))
        }
    }

    /**
     * La cara roma de la proa: la cabina, a un lado, con tres cristales chicos en su hueco (uno roto y otro tapado con chapa);
     * al otro, la escotilla de atraque, oxidada; abajo, la argolla por donde la arrastraron.
     */
    private fun DrawScope.proa(v: VistaFrente) {
        val c = CUERPO[0]; val n = CamaraFrente.dir(-1f, 0f, 0f); val o = eje(0f, 0f, 4.1f)
        fun q(u: Float, h: Float) = p(eje(-0.03f, u, h))
        fun pano(u0: Float, u1: Float, h0: Float, h1: Float) = poligono(q(u0, h1), q(u1, h1), q(u1, h0), q(u0, h0))
        drawPath(poligono((0 until SECCION.size).map { p(punto(c, it, -1f)) } + (SECCION.size - 1 downTo 0).map { p(punto(c, it, 1f)) }), v.cara(C.HUESO, n, o))
        val panza = v.cara(lerp(C.HUESO_VIEJO, C.OXIDO_HONDO, 0.78f), n, o); drawPath(poligono(q(-2.1f, 3.46f), q(2.1f, 3.46f), q(1.6f, 3f), q(-1.6f, 3f)), panza)
        drawPath(pano(0.55f, 2.06f, 3.46f, 4.25f), v.cara(lerp(C.HUESO_VIEJO, C.CHAPA, 0.3f), n, o))
        val junta = lerp(v.cara(C.HUESO_VIEJO, n, o), v.l.tono(C.OXIDO_HONDO), 0.7f).copy(alpha = 0.75f)
        for ((x, y) in listOf(q(-2.1f, 4.25f) to q(2.1f, 4.25f), q(0.55f, 5.25f) to q(0.55f, 3.46f), q(-0.9f, 4.25f) to q(-0.9f, 3.46f))) drawLine(junta, x, y, 0.7f)
        val hueco = v.cara(lerp(C.HIERRO, C.OXIDO_HONDO, 0.3f), n, o, enSombra = true); val vidrio = lerp(v.encendida(v.l.tono(Color(0xFF2B3A3B), 0.04f), C.HIERRO, n, o), v.l.medio, 0.12f)
        drawPath(pano(-1.72f, 0.36f, 4.42f, 5.02f), hueco)
        drawPath(pano(-1.62f, -1.08f, 4.52f, 4.93f), vidrio); drawPath(pano(-0.96f, -0.36f, 4.52f, 4.93f), lerp(hueco, C.TINTA, 0.55f)); drawLine(vidrio, q(-0.96f, 4.55f), q(-0.7f, 4.74f), 1.1f)
        drawPath(pano(-0.28f, 0.36f, 4.42f, 5.02f), v.cara(C.OXIDO, n, o)); drawLine(lerp(vidrio, v.l.medio, 0.4f), q(-1.54f, 4.86f), q(-1.3f, 4.86f), 0.7f)
        // La escotilla redonda de atraque, con su volante y el óxido que le baja; y la argolla.
        fun ronda(r: Float) = poligono((0 until 18).map { val g = 2 * PI * it / 18; q(1.3f + (r * cos(g)).toFloat(), 4.34f + (r * sin(g)).toFloat()) })
        drawPath(ronda(0.56f), v.cara(C.HIERRO_CLARO, n, o)); drawPath(ronda(0.44f), v.cara(lerp(C.HUESO_VIEJO, C.OXIDO, 0.45f), n, o)); drawPath(ronda(0.24f), hueco, style = Stroke(1f)); drawLine(hueco, q(1.06f, 4.34f), q(1.54f, 4.34f), 0.9f); drawLine(hueco, q(1.3f, 4.1f), q(1.3f, 4.58f), 0.9f)
        for ((u, h0, h1) in listOf(Triple(-1.5f, 4.42f, 3.62f), Triple(-0.55f, 4.42f, 3.9f), Triple(0.2f, 4.42f, 3.5f), Triple(1.24f, 3.8f, 3.15f))) drawPath(poligono(q(u, h0), q(u + 0.13f, h0), q(u + 0.08f, h1), q(u + 0.03f, h1)), v.cara(C.OXIDO, n, o).copy(alpha = 0.5f))
        drawCircle(hueco, 0.17f * CamaraFrente.k(21f), q(-0.2f, 3.2f), style = Stroke(1.3f))
        fun d(t: Float, y: Float) = p(en(t, y))
        drawPath(poligono(d(0.3f, 0.83f), d(1.05f, 0.82f), d(1.05f, 0.68f), d(0.3f, 0.66f)), hueco); drawPath(poligono(d(0.4f, 0.8f), d(0.96f, 0.79f), d(0.96f, 0.71f), d(0.4f, 0.69f)), vidrio)
    }

    // ---------------------------------------------------------------- El puente y los motores

    private val EJES = FormasFrente.Marco(V3(CamaraFrente.PROA.x, 0f, CamaraFrente.PROA.y), 30f)

    private fun DrawScope.puente(v: VistaFrente) = with(FormasFrente) {
        val lejos = CamaraFrente.lejos(32f)
        prisma(v, EJES, FormasFrente.Corte(15.2f, 1.9f, 6.1f, 7.6f), FormasFrente.Corte(9.6f, 1.9f, 6.1f, 7.6f), lejos) { lerp(C.HUESO, C.HUESO_VIEJO, 0.35f) }
        prisma(v, EJES, FormasFrente.Corte(14.2f, 1.4f, 7.6f, 8.8f), FormasFrente.Corte(11.4f, 1.4f, 7.6f, 8.7f), lejos) { C.HUESO }
        val hueco = v.l.tono(lerp(C.HIERRO, C.TINTA, 0.3f), 0.05f)
        for (k in 0..2) { val t = 10.3f + 1.55f * k; drawPath(poligono(p(eje(t, 1.92f, 7.3f)), p(eje(t + 0.9f, 1.92f, 7.3f)), p(eje(t + 0.9f, 1.92f, 6.8f)), p(eje(t, 1.92f, 6.8f))), hueco) }
        drawPath(poligono(p(eje(11.38f, -1f, 8.5f)), p(eje(11.38f, 1f, 8.5f)), p(eje(11.38f, 1f, 8f)), p(eje(11.38f, -1f, 8f))), hueco)
        val palo = v.cara(C.HIERRO, CamaraFrente.dir(-0.7f, 0.3f, 0.2f), eje(13.4f, 0f, 9f)); drawLine(palo, p(eje(13.4f, 0f, 8.7f)), p(eje(13.1f, 0f, 10.1f)), 1f); drawLine(palo, p(eje(13.1f, 0f, 10.1f)), p(eje(14.2f, 0.3f, 10.4f)), 0.8f)
    }

    /** El bloque de motores: el escalón de su frente, la rejilla y, por fuera, el cilindro con su tobera, que asoma por la popa. */
    private fun DrawScope.motores(v: VistaFrente, e: Estado) {
        val n = CamaraFrente.dir(-1f, 0f, 0f)
        if (puesta(15f, 2, e.chapa)) drawPath(poligono((1..5).map { p(punto(MOTOR[0], it)) } + (5 downTo 1).map { p(punto(recta(14.4f), it)) }), v.cara(lerp(C.HUESO_VIEJO, C.CHAPA, 0.4f), n, eje(14.4f, 3f, 4f)))
        if (e.chapa < 0.55f) return
        val rej = lerp(v.l.tono(C.HIERRO), C.TINTA, 0.2f); for (k in 0..3) { val y = 0.76f - 0.055f * k; drawLine(rej, p(en(14.9f, y)), p(en(16f, y)), 1f) }
        tubo(v, 16f, 19.6f, 1f, 1f, C.HUESO_VIEJO); tubo(v, 19.4f, 21.2f, 0.85f, 1.35f, lerp(C.HIERRO_CLARO, C.OXIDO_HONDO, 0.4f)); tubo(v, 17.4f, 18f, 1.12f, 1.12f, C.HIERRO_CLARO)
    }

    /** Un tubo tendido a lo largo del costado de popa, de radio [r0] a [r1]. */
    private fun DrawScope.tubo(v: VistaFrente, t0: Float, t1: Float, r0: Float, r1: Float, c: Color) {
        val u = 3.9f; val h = 3.9f; val o = eje(t0, u, h)
        fun aro(t: Float, r: Float) = (0 until 16).map { val a = 2 * PI * it / 16; p(eje(t, u + (r * cos(a)).toFloat(), h + (r * sin(a)).toFloat())) }
        val a = aro(t0, r0); val b = aro(t1, r1)
        val luz = v.cara(c, CamaraFrente.dir(0f, 0.5f, 0.86f), o); val medio = v.cara(c, CamaraFrente.dir(0f, 1f, 0.1f), o); val som = v.cara(lerp(c, C.OXIDO_HONDO, 0.35f), CamaraFrente.dir(0f, 0.4f, -0.9f), o)
        drawPath(poligono(envolvente(a + b)), Brush.verticalGradient(0f to luz, 0.42f to medio, 1f to som, startY = (a + b).minOf { it.y }, endY = (a + b).maxOf { it.y }))
        drawPath(poligono(a), v.cara(lerp(c, C.HUESO_VIEJO, 0.2f), CamaraFrente.dir(-1f, 0f, 0f), o))
    }

    // ---------------------------------------------------------------- El anillo

    private const val ARO_T = 7.4f
    private const val ARO_ANCHO = 1.3f
    private const val ARO_ALTO = 4.42f
    private const val FUERA = 4.4f
    private const val DENTRO = 3.86f

    /** Dónde está partido: arriba, pasado el centro, por el lado de allá. */
    private const val ROTO_DESDE = 98f
    private const val ROTO_HASTA = 116f

    private fun anillo(g: Float, radio: Float, t: Float, cae: Float = 0f): V3 { val a = g * PI.toFloat() / 180f; return eje(ARO_T + t, cos(a) * radio, (ARO_ALTO + sin(a) * radio - cae).coerceAtLeast(0.02f)) }

    /**
     * Un tramo del anillo, de [desde] a [hasta] grados (0, hacia la dársena; 90, arriba): la cara de fuera o la de dentro, la que
     * se vea, y el canto de delante, por gajos, cada uno con su junta. El tramo que [cae] cuelga un poco, vencido.
     */
    private fun DrawScope.tramo(v: VistaFrente, desde: Float, hasta: Float, cae: Float = 0f) {
        val pasos = (abs(hasta - desde) / 7.5f).toInt().coerceAtLeast(1); val color = lerp(C.HUESO_VIEJO, C.CHAPA, 0.4f)
        fun g(i: Int) = desde + (hasta - desde) * i / pasos
        fun baja(i: Int) = cae * i / pasos
        fun cara(q: List<V3>, n: V3, propio: Color) { val c = (q[0] + q[2]) * 0.5f; if (!CamaraFrente.seVe(c, n)) return; val f = poligono(p(q[0]), p(q[1]), p(q[2]), p(q[3])); val k = v.cara(propio, n, c); drawPath(f, k); drawPath(f, k, style = Stroke(0.4f)) }
        for (i in 0 until pasos) {
            val a = (g(i) + g(i + 1)) / 2f * PI.toFloat() / 180f; val w = ARO_ANCHO; val b0 = baja(i); val b1 = baja(i + 1); val otro = if ((g(i) / 30f).toInt() % 3 == 1) lerp(color, C.OXIDO, 0.18f) else color
            cara(listOf(anillo(g(i), DENTRO, 0f, b0), anillo(g(i + 1), DENTRO, 0f, b1), anillo(g(i + 1), DENTRO, w, b1), anillo(g(i), DENTRO, w, b0)), CamaraFrente.dir(0f, -cos(a), -sin(a)), lerp(color, C.OXIDO_HONDO, 0.45f))
            cara(listOf(anillo(g(i), FUERA, 0f, b0), anillo(g(i + 1), FUERA, 0f, b1), anillo(g(i + 1), FUERA, w, b1), anillo(g(i), FUERA, w, b0)), CamaraFrente.dir(0f, cos(a), sin(a)), otro)
        }
        val canto = (0..pasos).map { p(anillo(g(it), FUERA, 0f, baja(it))) } + (pasos downTo 0).map { p(anillo(g(it), DENTRO, 0f, baja(it))) }
        val o = anillo((desde + hasta) / 2f, FUERA, 0f); drawPath(poligono(canto), v.cara(lerp(C.HUESO, C.HUESO_VIEJO, 0.5f), CamaraFrente.dir(-1f, 0f, 0f), o))
        if (v.nieve > 0.12f && hasta > 40f && desde < 150f) with(CercaFrente) { val g0 = maxOf(desde, 44f); val g1 = minOf(hasta, 136f); if (g1 > g0 + 6f) cornisa(v, (0..6).map { val g = g0 + (g1 - g0) * it / 6f; p(anillo(g, FUERA, 0.4f, cae * (g - desde) / (hasta - desde))) }, 3f) }
        val junta = lerp(v.cara(color, CamaraFrente.DERECHA, o), v.l.tono(C.OXIDO_HONDO), 0.65f)
        var j = (desde / 30f).toInt() * 30f; while (j <= hasta) { if (j > desde + 2f && j < hasta - 2f) { drawLine(junta, p(anillo(j, DENTRO, 0f)), p(anillo(j, FUERA, 0f)), 0.8f); if (cos(j * PI / 180) > -0.2) drawLine(junta, p(anillo(j, FUERA, 0f)), p(anillo(j, FUERA, ARO_ANCHO)), 0.7f) }; j += 30f }
        // El corte del soplete: el metal, negro de óxido, y su filo vivo.
        for ((k, x) in listOf(desde, hasta).withIndex()) if (x in 20f..150f) {
            val b = if (k == 1) cae else 0f; val f = listOf(p(anillo(x, DENTRO, 0f, b)), p(anillo(x, FUERA, 0f, b)), p(anillo(x, FUERA, ARO_ANCHO, b)), p(anillo(x, DENTRO, ARO_ANCHO, b)))
            drawPath(poligono(f), v.cara(lerp(C.OXIDO_HONDO, C.HIERRO, 0.35f), CamaraFrente.dir(0f, 0.7f, 0.5f), anillo(x, FUERA, 0f))); drawLine(v.cara(C.OXIDO, FormasFrente.ARRIBA, anillo(x, FUERA, 0f)), f[0], f[1], 1.1f)
        }
    }

    /** Los brazos que unen el casco con el anillo, a [g] grados. */
    private fun DrawScope.brazo(v: VistaFrente, g: Float, r0: Float) {
        for (t in listOf(1f, 0.3f)) drawLine(v.cara(C.HIERRO_CLARO, CamaraFrente.dir(-0.7f, 0.5f, 0.3f), anillo(g, 4f, t)), p(anillo(g, r0, t)), p(anillo(g, DENTRO + 0.1f, t)), 0.34f * CamaraFrente.k(27f), StrokeCap.Butt)
    }

    /** La mitad de allá del anillo: sale por detrás de la cubierta, y por debajo de la panza. */
    private fun DrawScope.anilloDetras(v: VistaFrente, e: Estado) {
        if (e.chapa < 0.12f) return
        if (e.chapa > 0.55f) { brazo(v, 135f, 3.3f); tramo(v, ROTO_HASTA, 232f) }
        tramo(v, 232f, 292f)
    }

    /** La de acá: pasa por delante del costado, entera de la grada a lo alto. */
    private fun DrawScope.anilloDelante(v: VistaFrente, e: Estado) {
        if (e.chapa < 0.12f) return
        if (e.chapa > 0.3f) sombraDelAnillo(v)
        brazo(v, 4f, 2.85f); if (e.chapa > 0.55f) brazo(v, 58f, 3.1f)
        tramo(v, -68f, if (e.chapa > 0.4f) ROTO_DESDE else 34f, cae = if (e.chapa > 0.4f) 0.3f else 0f)
    }

    /** La sombra del anillo sobre la chapa, donde de verdad cae con el sol (o la luna) de esta hora. */
    private fun DrawScope.sombraDelAnillo(v: VistaFrente) {
        val s = v.sol; val du = CamaraFrente.porPunto(s.dir, CamaraFrente.DERECHA); if (s.fuerza < 0.05f || du < 0.15f) return
        val dt = CamaraFrente.porPunto(s.dir, CamaraFrente.EJE)
        fun cae(g: Float, t: Float): Offset { val a = g * PI.toFloat() / 180f; val u = cos(a) * FUERA; val k = (u - 2.92f) / du; return p(eje(ARO_T + t - dt * k, 2.92f, ARO_ALTO + sin(a) * FUERA - s.dir.y * k)) }
        val gs = (0..8).map { -46f + 11.5f * it }
        val costado = poligono(p(en(3f, 1f)), p(en(14.4f, 1f)), p(en(14.4f, 0f)), p(en(3f, 0f)))
        clipPath(costado) { drawPath(poligono(gs.map { cae(it, 0f) } + gs.reversed().map { cae(it, ARO_ANCHO) }), lerp(s.rayo.color, C.TINTA, 0.12f).copy(alpha = 0.5f * s.fuerza)) }
    }

    // ---------------------------------------------------------------- Las costillas y la quilla

    private val COSTILLAS = listOf(1.5f, 3f, 4.7f, 6.4f, 8.1f, 9.8f, 11.5f, 13.1f, 14.4f, 16.4f, 18.4f)

    /**
     * El esqueleto: la quilla sobre los picaderos, los largueros del fondo y las costillas, delgadas y desiguales, que nunca se
     * cierran por arriba. Las de la popa se cortan antes; en febrero son muñones que no pasan de un tercio del casco.
     */
    private fun DrawScope.esqueleto(v: VistaFrente, e: Estado) {
        val hierro = lerp(C.CHAPA, C.OXIDO, 0.5f)
        fun viga(u: Float, w: Float, h0: Float, h1: Float, propio: Color) {
            drawPath(poligono(p(eje(0.8f, u + w, h0)), p(eje(LARGO - 0.4f, u + w, h0)), p(eje(LARGO - 0.4f, u + w, h1)), p(eje(0.8f, u + w, h1))), v.cara(propio, CamaraFrente.DERECHA, eje(10f, u, h0)))
            drawPath(poligono(p(eje(0.8f, u - w, h0)), p(eje(0.8f, u + w, h0)), p(eje(0.8f, u + w, h1)), p(eje(0.8f, u - w, h1))), v.cara(propio, CamaraFrente.dir(-1f, 0f, 0f), eje(0.8f, u, h0)))
        }
        viga(-2.1f, 0.12f, 1.95f, 2.3f, lerp(hierro, C.OXIDO_HONDO, 0.4f))
        for (lado in listOf(-1f, 1f)) for (i in COSTILLAS.indices.reversed()) {
            val t = COSTILLAS[i]; val az = Azar(Semilla.de("frente", "costilla", i, lado.toInt())).entero(100) / 100f
            val alto = e.costillas * (1.14f - 0.42f * t / LARGO) - 0.3f * az * e.costillas - (if (i % 4 == 2) 0.34f * e.costillas else 0f)
            if (alto < 0.05f) continue
            val c = (if (t >= 14.4f) MOTOR else CUERPO).last { it.t <= t }; val puntos = costilla(c, alto.coerceAtMost(0.93f), lado)
            val k = CamaraFrente.k(puntos[0].z); val q = puntos.last()
            val luz = v.cara(hierro, CamaraFrente.dir(-0.5f, 0.6f, 0.4f), q); val som = v.cara(lerp(hierro, C.OXIDO_HONDO, 0.5f), CamaraFrente.dir(1f, -0.3f, 0f), q)
            for ((dt, color) in listOf(0.2f to som, 0f to luz)) drawPath(FormasFrente.trazo(puntos.map { it + CamaraFrente.EJE * dt }), color, style = Stroke(0.15f * k, cap = StrokeCap.Butt, join = StrokeJoin.Round))
            if (e.chapa < 0.9f) drawLine(v.cara(lerp(C.HUESO, C.OXIDO, 0.4f), FormasFrente.ARRIBA, q), p(q) - Offset(0.08f * k, 0f), p(q + CamaraFrente.EJE * 0.3f), 1f)
        }
        viga(0f, 0.24f, 1.95f, 2.5f, hierro); viga(2.1f, 0.12f, 1.95f, 2.35f, hierro)
        if (e.chapa < 0.5f) for (i in COSTILLAS.indices) { val t = COSTILLAS[i]; drawLine(v.cara(hierro, FormasFrente.ARRIBA, eje(t, 0f, 2.1f)), p(eje(t, -2.1f, 2.15f)), p(eje(t, 2.1f, 2.15f)), 0.16f * CamaraFrente.k(eje(t, 0f, 0f).z)) }
    }

    /** El arco de una costilla de la sección [c], del fondo hasta [alto] (parte del alto), por un [lado]. */
    private fun costilla(c: Cuaderna, alto: Float, lado: Float): List<V3> {
        val fin = ArrayList<V3>(); val ys = SECCION.subList(1, SECCION.size - 1).reversed()
        for (i in ys.indices) {
            val a = ys[i]; val b = ys.getOrNull(i + 1)
            fin += eje(c.t, a.x * c.w * 0.97f * lado, c.bajo + (c.alto - c.bajo) * a.y)
            if (b == null) break
            if (b.y > alto) { val f = ((alto - a.y) / (b.y - a.y)).coerceIn(0f, 1f); fin += eje(c.t, (a.x + (b.x - a.x) * f) * c.w * 0.97f * lado, c.bajo + (c.alto - c.bajo) * alto.coerceAtLeast(a.y)); break }
        }
        return fin
    }

    // ---------------------------------------------------------------- Las señas del costado

    /** La numeración del Directorio, borrada a medias; la compuerta por donde entran a cortar, con su rampa; y los parches. */
    private fun DrawScope.senas(v: VistaFrente, e: Estado) {
        val n = CamaraFrente.DERECHA
        fun forma(t0: Float, t1: Float, y0: Float, y1: Float) = poligono(p(en(t0, y1)), p(en(t1, y1)), p(en(t1, y0)), p(en(t0, y0)))
        for ((k, q) in listOf(floatArrayOf(9.95f, 11.1f, 0.6f, 0.8f), floatArrayOf(5.2f, 6.1f, 0.24f, 0.44f), floatArrayOf(12f, 13f, 0.27f, 0.47f), floatArrayOf(17.2f, 18.2f, 0.64f, 0.84f)).withIndex()) {
            if (!puesta((q[0] + q[1]) / 2f, if (q[2] > 0.5f) 2 else 3, e.chapa)) continue
            val f = forma(q[0], q[1], q[2], q[3]); drawPath(f, v.cara(if (k % 2 == 0) lerp(C.CHAPA, C.HUESO, 0.35f) else lerp(C.OXIDO, C.HUESO_VIEJO, 0.45f), n, en(q[0], 0.5f))); drawPath(f, lerp(v.l.tono(C.OXIDO_HONDO), C.TINTA, 0.2f).copy(alpha = 0.55f), style = Stroke(0.6f))
        }
        if (puesta(4f, 2, e.chapa) && puesta(5.5f, 2, e.chapa)) {
            // Tres cifras de plantilla, comidas: solo quedan trozos.
            val tinta = lerp(v.cara(C.HUESO, n, en(4.5f, 0.7f)), v.l.tono(C.HIERRO), 0.55f)
            for ((t0, trozos) in listOf(3.3f to listOf(0, 1, 3), 4.45f to listOf(0, 2), 5.6f to listOf(2, 3, 4))) for (s in trozos) drawPath(when (s) {
                0 -> forma(t0, t0 + 0.8f, 0.77f, 0.81f); 1 -> forma(t0, t0 + 0.24f, 0.68f, 0.81f); 2 -> forma(t0 + 0.56f, t0 + 0.8f, 0.58f, 0.76f); 3 -> forma(t0 + 0.1f, t0 + 0.8f, 0.67f, 0.71f); else -> forma(t0, t0 + 0.6f, 0.57f, 0.61f) }, tinta.copy(alpha = if (s % 2 == 0) 0.55f else 0.38f))
        }
        if (puesta(12f, 3, e.chapa)) {
            val hueco = lerp(v.l.tono(C.OXIDO_HONDO), C.TINTA, 0.62f)
            drawPath(forma(10.1f, 11.6f, 0f, 0.47f), v.cara(C.HIERRO_CLARO, n, en(10f, 0.3f))); drawPath(forma(10.25f, 11.45f, 0f, 0.44f), hueco)
            if (v.noche > 0.2f && !v.apagado) drawPath(forma(10.25f, 11.45f, 0f, 0.44f), Brush.verticalGradient(listOf(C.AMBAR.copy(alpha = 0.75f * v.noche), C.OXIDO.copy(alpha = 0.3f * v.noche)), p(en(11f, 0.44f)).y, p(en(11f, 0f)).y))
        }
    }

    // ---------------------------------------------------------------- Todo

    /** El casco del año en su grada, de atrás adelante. */
    fun DrawScope.casco(v: VistaFrente) {
        val e = v.casco
        anilloDetras(v, e)
        if (e.chapa < 0.97f) {
            for (k in DE_ALLA) if (puesta(k, e.chapa)) { val c = v.cara(lerp(C.HIERRO_CLARO, C.OXIDO_HONDO, if (k.i == 4) 0.7f else 0.35f), k.n * -1f, k.centro, enSombra = true); val f = k.forma(); drawPath(f, c); drawPath(f, c, style = Stroke(0.4f)) }
            esqueleto(v, e)
        }
        if (e.chapa > 0f) {
            costado(v, e, motor = true); motores(v, e)
            if (e.chapa > 0.72f) puente(v)
            costado(v, e, motor = false); proa(v); senas(v, e)
        }
        anilloDelante(v, e)
    }
}
