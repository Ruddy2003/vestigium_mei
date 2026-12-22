package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.p
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.cos
import kotlin.math.sin

/**
 * Las piezas con que se arman los objetos del banco, en el marco de cada uno ([MarcoObjFrente]) y con su luz
 * ([LuzObjFrente]): caras planas, cajas, siluetas con grueso, cilindros, cintas (de papel o de película), cables, y la sombra
 * que cada uno deja en el tablero.
 */
internal object PiezasObjFrente {
    private val C = ColorFrente
    private val AL_FRENTE = V3(0f, 0f, -1f)
    private val ARRIBA = V3(0f, 1f, 0f)

    fun cruz(a: V3, b: V3) = V3(a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x)

    /** Un trazo por varios puntos del lienzo. */
    fun linea(puntos: List<Offset>): Path = Path().apply { puntos.forEachIndexed { i, q -> if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y) } }

    fun DrawScope.trazo(puntos: List<Offset>, c: Color, g: Float) { if (puntos.size > 1) drawPath(linea(puntos), c, style = Stroke(g, cap = StrokeCap.Round, join = StrokeJoin.Round)) }

    /** Una curva suave que pasa por los puntos del mundo [ps] (de Catmull-Rom), con [n] pasos por tramo. */
    fun curva(ps: List<V3>, n: Int = 8): List<V3> = buildList {
        for (i in 0 until ps.size - 1) {
            val a = ps[maxOf(0, i - 1)]; val b = ps[i]; val c = ps[i + 1]; val d = ps[minOf(ps.size - 1, i + 2)]
            for (k in 0 until n) { val t = k / n.toFloat(); val t2 = t * t; val t3 = t2 * t
                add((b * 2f + (c - a) * t + (a * 2f - b * 5f + c * 4f - d) * t2 + (b * 3f - a - c * 3f + d) * t3) * 0.5f) }
        }
        add(ps.last())
    }

    // ---------------------------------------------------------------- Las caras

    /** Una cara plana del marco: sus puntos y su normal. Si no mira hacia aquí, no se pinta. */
    fun DrawScope.cara(L: LuzObjFrente, m: MarcoObjFrente, puntos: List<V3>, n: V3, c: Color, brillo: Float = 0f) {
        if (!m.seVe(puntos[0], n)) return
        drawPath(poligono(puntos.map { m.q(it) }), if (brillo > 0f) L.liso(c, m.n(n), brillo) else L.c(c, m.n(n)))
    }

    /** Una caja del marco, con las caras que se ven y, arriba y delante, el canto con su filo de luz. */
    fun DrawScope.caja(L: LuzObjFrente, m: MarcoObjFrente, x0: Float, x1: Float, y0: Float, y1: Float, z0: Float, z1: Float, c: Color, tapa: Color = c, lado: Color = c, filo: Float = 0.5f, brillo: Float = 0f) {
        fun a(x: Float, y: Float, z: Float) = V3(x, y, z)
        cara(L, m, listOf(a(x0, y1, z0), a(x1, y1, z0), a(x1, y1, z1), a(x0, y1, z1)), ARRIBA, tapa, brillo)
        cara(L, m, listOf(a(x0, y0, z0), a(x0, y1, z0), a(x0, y1, z1), a(x0, y0, z1)), V3(-1f, 0f, 0f), lado, brillo)
        cara(L, m, listOf(a(x1, y0, z0), a(x1, y1, z0), a(x1, y1, z1), a(x1, y0, z1)), V3(1f, 0f, 0f), lado, brillo)
        cara(L, m, listOf(a(x0, y0, z0), a(x1, y0, z0), a(x1, y1, z0), a(x0, y1, z0)), AL_FRENTE, c, brillo)
        if (filo > 0f) drawLine(filo(L, m, tapa, filo), m.q(x0, y1, z0), m.q(x1, y1, z0), 0.7f, StrokeCap.Round)
    }

    /** El color del filo de una arista de arriba: el de la tapa, más claro. */
    fun filo(L: LuzObjFrente, m: MarcoObjFrente, c: Color, k: Float = 0.5f): Color = lerp(L.c(lerp(c, Color.White, 0.35f), m.n(V3(0.1f, 0.8f, -0.5f))), L.colorBrillo, 0.35f * k).copy(alpha = k.coerceIn(0f, 1f))

    /** Una silueta con grueso: el [contorno] (x, y; en redondo) en el plano z = [z0], que se echa hacia atrás hasta [z1]. Primero los cantos que se ven y encima el frente. */
    fun DrawScope.conGrueso(L: LuzObjFrente, m: MarcoObjFrente, contorno: List<Offset>, z0: Float, z1: Float, c: Color, canto: Color = c, brillo: Float = 0f) {
        var area = 0f; for (i in contorno.indices) { val a = contorno[i]; val b = contorno[(i + 1) % contorno.size]; area += a.x * b.y - b.x * a.y }
        val s = if (area > 0f) 1f else -1f
        for (i in contorno.indices) {
            val a = contorno[i]; val b = contorno[(i + 1) % contorno.size]; val n = CamaraFrente.unidad(V3((b.y - a.y) * s, -(b.x - a.x) * s, 0f))
            cara(L, m, listOf(V3(a.x, a.y, z0), V3(b.x, b.y, z0), V3(b.x, b.y, z1), V3(a.x, a.y, z1)), n, canto, brillo)
        }
        cara(L, m, contorno.map { V3(it.x, it.y, z0) }, AL_FRENTE, c, brillo)
    }

    /** Los puntos de un aro del marco: centro [o], radio [r], perpendicular a [eje] (unitario). */
    fun aro(o: V3, eje: V3, r: Float, n: Int = 20): List<V3> {
        val ref = if (kotlin.math.abs(eje.y) < 0.9f) ARRIBA else V3(1f, 0f, 0f); val e1 = CamaraFrente.unidad(cruz(eje, ref)); val e2 = cruz(eje, e1)
        return List(n) { val t = it * 6.28319f / n; o + e1 * (r * cos(t)) + e2 * (r * sin(t)) }
    }

    /** Un cilindro (o un cono) del marco, de [a] a [b], con radios [ra] y [rb]: el cuerpo, con su degradado de lado a lado según la luz, y la tapa que se ve. */
    fun DrawScope.cilindro(L: LuzObjFrente, m: MarcoObjFrente, a: V3, b: V3, ra: Float, c: Color, rb: Float = ra, tapa: Color = c, brillo: Float = 0f, dureza: Float = 22f, conTapa: Boolean = true) {
        val eje = CamaraFrente.unidad(b - a); val g = m.n(eje); val centro = m.en((a + b) * 0.5f); val ojo = CamaraFrente.unidad(V3(-centro.x, CamaraFrente.OJO - centro.y, -centro.z))
        val s1 = CamaraFrente.unidad(cruz(g, ojo)); var s2 = CamaraFrente.unidad(cruz(s1, g)); if (CamaraFrente.porPunto(s2, ojo) < 0f) s2 = s2 * -1f
        val r = maxOf(ra, rb) * m.tam
        val paradas = listOf(-1.5f, -1f, -0.5f, 0f, 0.5f, 1f, 1.5f).map { f -> val n = s1 * sin(f) + s2 * cos(f); (sin(f) + 1f) / 2f to (if (brillo > 0f) L.liso(c, n, brillo, dureza) else L.c(c, n)) }
        drawPath(poligono(envolvente((aro(a, eje, ra) + aro(b, eje, rb)).map { m.q(it) })), Brush.linearGradient(*paradas.toTypedArray(), start = p(centro - s1 * r), end = p(centro + s1 * r)))
        if (!conTapa) return
        val arriba = m.seVe(b, eje); val o = if (arriba) b else a; val rt = if (arriba) rb else ra; val n = if (arriba) eje else eje * -1f
        if (rt > 1e-4f && m.seVe(o, n)) drawPath(poligono(aro(o, eje, rt).map { m.q(it) }), if (brillo > 0f) L.liso(tapa, m.n(n), brillo) else L.c(tapa, m.n(n)))
    }

    /** Un disco del marco: centro, normal, radio. */
    fun DrawScope.disco(L: LuzObjFrente, m: MarcoObjFrente, o: V3, n: V3, r: Float, c: Color, brillo: Float = 0f) = cara(L, m, aro(o, CamaraFrente.unidad(n), r, 26), n, c, brillo)

    // ---------------------------------------------------------------- Las cintas y los cables

    /**
     * Una cinta (de papel, de película) que sigue los puntos [ps] del marco, de [ancho] hacia los dos lados de cada punto: cada
     * tramo con su luz, el [revés] de otro color. Devuelve cómo pintar en ella: (de 0 a 1 a lo largo, de −1 a 1 a lo ancho).
     */
    fun DrawScope.cinta(L: LuzObjFrente, m: MarcoObjFrente, ps: List<V3>, ancho: V3, c: Color, reves: Color = c): (Float, Float) -> Offset {
        for (i in 0 until ps.size - 1) {
            val a = ps[i]; val b = ps[i + 1]; val n = CamaraFrente.unidad(cruz(b - a, ancho)); val cara = m.seVe(a, n); val nn = if (cara) n else n * -1f
            val f = poligono(m.q(a - ancho), m.q(a + ancho), m.q(b + ancho), m.q(b - ancho)); val k = L.c(if (cara) c else reves, m.n(nn))
            drawPath(f, k); drawPath(f, k, style = Stroke(0.4f))
        }
        return { t, w -> val g = (t.coerceIn(0f, 1f)) * (ps.size - 1); val i = g.toInt().coerceAtMost(ps.size - 2); m.q(ps[i] + (ps[i + 1] - ps[i]) * (g - i) + ancho * w) }
    }

    /** Un cable de tela trenzada por los puntos [qs] del lienzo: el alma oscura, el color y las hebras claras que lo cruzan. */
    fun DrawScope.trenzado(qs: List<Offset>, alma: Color, color: Color, hebra: Color, g: Float) {
        val f = linea(qs); drawPath(f, alma, style = Stroke(g + 1.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)); drawPath(f, color, style = Stroke(g, cap = StrokeCap.Round, join = StrokeJoin.Round))
        var falta = 0f
        for (i in 0 until qs.size - 1) { val d = qs[i + 1] - qs[i]; val l = d.getDistance(); if (l < 0.01f) continue; val u = d / l; val n = Offset(-u.y, u.x)
            var s = falta; while (s < l) { val o = qs[i] + u * s; drawLine(hebra, o - n * (g * 0.42f) - u * 0.5f, o + n * (g * 0.42f) + u * 0.5f, 0.7f); s += 2.1f }; falta = s - l }
    }

    // ---------------------------------------------------------------- Las sombras en el tablero

    /** El tablero, para que ninguna sombra se salga. */
    private fun tabla(): Path = poligono(ObjetosFrente.TABLA.map { p(it) })

    /**
     * La sombra en el tablero de un cuerpo, por sus puntos [bulto] (del mundo): la del sol o de la luna, hacia donde caiga; y, si
     * está encendida, la de la lámpara, que se abre desde ella. Y pegada al pie, la de contacto.
     */
    fun DrawScope.sombra(L: LuzObjFrente, bulto: List<V3>, contacto: Boolean = true) {
        val v = L.v; val alto = ObjetosFrente.ALTO; val hondo = lerp(C.SOMBRA, C.TINTA, 0.35f)
        fun tumba(k: Float, cae: (V3) -> V3) { if (k > 0.03f) drawPath(poligono(envolvente((bulto + bulto.map(cae)).map { val q = if (it.y > alto + 0.001f) V3(it.x, alto, it.z) else it; p(q) })), hondo.copy(alpha = k.coerceIn(0f, 0.8f)), blendMode = BlendMode.Multiply) }
        clipPath(tabla()) {
            // A última hora el banco está en la sombra del cobertizo: la del sol casi se deshace y queda la de contacto.
            tumba((if (v.sol.luna) 0.5f else 0.72f) * v.sol.fuerza * (1f - 0.65f * v.tarde)) { v.sol.cae(it, alto, 1.5f) }
            val o = LuzObjFrente.LAMPARA
            tumba(0.78f * L.lampara) { q -> val t = ((o.y - alto) / (o.y - q.y).coerceAtLeast(0.2f)).coerceAtMost(2.1f); V3(o.x + (q.x - o.x) * t, alto, o.z + (q.z - o.z) * t) }
        }
        if (contacto) {
            val pie = bulto.filter { it.y < alto + 0.04f }.map { p(V3(it.x, alto, it.z)) }; if (pie.size < 2) return
            val x0 = pie.minOf { it.x }; val x1 = pie.maxOf { it.x }; val y0 = pie.minOf { it.y }; val y1 = pie.maxOf { it.y }
            mancha(Offset((x0 + x1) / 2f - 0.6f, (y0 + y1) / 2f + 0.5f), (x1 - x0) / 2f + 3.4f, (y1 - y0) / 2f + 2.2f, C.TINTA, 0.62f + 0.2f * L.lampara)
        }
    }

    /** Las ocho esquinas de una caja del marco, en el mundo. */
    fun esquinas(m: MarcoObjFrente, x0: Float, x1: Float, y0: Float, y1: Float, z0: Float, z1: Float): List<V3> =
        listOf(x0, x1).flatMap { x -> listOf(y0, y1).flatMap { y -> listOf(z0, z1).map { z -> m.en(x, y, z) } } }

    // ---------------------------------------------------------------- El tiempo

    /** La nieve que se posa en un canto de algo que está a la intemperie. */
    fun DrawScope.nieve(L: LuzObjFrente, puntos: List<Offset>, g: Float) {
        if (!L.nieva) return
        val c = L.c(C.NIEVE, ARRIBA); trazo(puntos.map { it + Offset(0f, 0.4f) }, lerp(c, C.SOMBRA, 0.4f), g * 1.2f); trazo(puntos.map { it - Offset(0f, g * 0.3f) }, c, g)
    }

    /** Las gotas que escurren de lo que se moja: brillos cortos hacia abajo. */
    fun DrawScope.gotas(L: LuzObjFrente, puntos: List<Offset>, largo: Float = 2.4f) {
        if (L.mojado < 0.5f) return
        val c = lerp(L.colorBrillo, L.v.l.bajo, 0.4f).copy(alpha = 0.75f); for (q in puntos) { drawLine(c, q, q + Offset(0f, largo), 0.7f, StrokeCap.Round); drawCircle(c, 0.6f, q + Offset(0f, largo)) }
    }

    /** Un brillo redondo o alargado. */
    fun DrawScope.brillo(L: LuzObjFrente, o: Offset, rx: Float, ry: Float, k: Float) { if (k > 0.03f) drawOval(L.colorBrillo.copy(alpha = k.coerceIn(0f, 0.95f)), o - Offset(rx, ry), Size(2f * rx, 2f * ry)) }
}
