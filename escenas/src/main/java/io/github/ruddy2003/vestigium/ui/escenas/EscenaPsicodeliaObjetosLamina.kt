package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.cos
import kotlin.math.sin

/**
 * Un objeto del día, pieza a pieza, antes de pintarlo: cada una es una forma plana con su color, como en un gouache. Así el mismo
 * dibujo sale de dos maneras ([imprime]): de gouache, tal cual, y **en la noche de tinta, impreso**: primero su silueta en ultramar y
 * en magenta, corridas a los dos lados lo mismo que el resto del cuadro ([TintaPsicodelia.REGISTRO]); luego la línea negra, y encima cada
 * pieza en su plancha. Sin degradados ni capas.
 */
internal class LaminaPsicodelia(val L: LuzObjPsicodelia) {
    /** Una forma: rellena ([g] = 0) o un trazo de [g] de grueso. [silueta]: cuenta para el contorno de la tinta. */
    private class Hoja(val f: Path, val c: Color, val g: Float, val silueta: Boolean)
    private val hojas = ArrayList<Hoja>(80)
    private val sombras = ArrayList<List<V3>>(3)

    fun DrawScope.imprime() {
        sombrea()
        if (L.tinta) {
            val r = TintaPsicodelia.REGISTRO
            for ((d, tinta) in listOf(r to ColorPsicodelia.ULTRAMAR, Offset(-r.x, -r.y) to ColorPsicodelia.MAGENTA)) translate(d.x, d.y) { for (h in hojas) if (h.silueta) pinta(h, tinta, 0f) }
            for (h in hojas) if (h.silueta) pinta(h, ColorPsicodelia.NEGRO, 2f)
        }
        for (h in hojas) pinta(h, h.c, 0f)
    }

    private fun DrawScope.pinta(h: Hoja, c: Color, crece: Float) {
        if (h.g > 0f) drawPath(h.f, c, style = Stroke(h.g + crece, cap = StrokeCap.Round, join = StrokeJoin.Round))
        else { drawPath(h.f, c); if (crece > 0f) drawPath(h.f, c, style = Stroke(crece, join = StrokeJoin.Round)) }
    }

    // ---------------------------------------------------------------- La sombra en la tapa

    /** Los puntos (de mundo) de un cuerpo que da sombra en la tapa. */
    fun sombra(bulto: List<V3>) { sombras += bulto }

    /**
     * La sombra de cada cuerpo, recortada en la tapa: de día, corta y blanda, hacia el lado contrario al sol; a última hora, larga; de noche, la de la
     * lámpara del porche, que está encima y un poco a la derecha. Pegada al pie, la de contacto. En la noche de tinta, una mancha plana violeta.
     */
    private fun DrawScope.sombrea() {
        val v = L.v; val alto = ObjetosPsicodelia.ALTO; val sol = v.sol.dir; val f = VistaPsicodelia.PORCHE; val noche = L.tinta || v.noche > 0.5f
        fun cae(q: V3): V3 {
            val h = (q.y - alto).coerceAtLeast(0f)
            // La lámpara, para las sombras, un poco más baja de lo que cuelga: más arriba apenas se verían [Aproximación].
            if (noche) { val t = ((ALTO_LAMPARA - alto) / (ALTO_LAMPARA - q.y).coerceAtLeast(0.35f)).coerceAtMost(2f); return V3(f.x + (q.x - f.x) * t - 0.1f * h, alto, f.z + (q.z - f.z) * t - 0.16f * h) }
            val y = maxOf(sol.y, 0.55f); return V3(q.x - sol.x * h / y, alto, q.z - 0.4f * sol.z * h / y)
        }
        val fuerza = if (noche) 0.62f else 0.4f + 0.3f * L.directo
        clipPath(poligono(ObjetosPsicodelia.TAPA.map { CamaraPsicodelia.p(it) })) {
            for (b in sombras) {
                val pie = b.map { CamaraPsicodelia.p(V3(it.x, alto, it.z)) }; val lejos = poligono(envolvente(b.filter { it.y < alto + 0.02f }.map { CamaraPsicodelia.p(V3(it.x, alto, it.z)) } + b.map { CamaraPsicodelia.p(cae(it)) }))
                if (L.tinta) { drawPath(lejos, TintaPsicodelia.VIOLETA); continue }
                val c = lerp(ColorPsicodelia.SOMBRA, ColorPsicodelia.TINTA, 0.3f)
                drawPath(lejos, c.copy(alpha = fuerza), blendMode = BlendMode.Multiply)
                if (pie.size > 2) drawPath(poligono(envolvente(b.filter { it.y < alto + 0.02f }.ifEmpty { b }.map { CamaraPsicodelia.p(V3(it.x, alto, it.z)) })), c.copy(alpha = 0.55f), blendMode = BlendMode.Multiply, style = Stroke(3f, join = StrokeJoin.Round))
            }
        }
    }

    // ---------------------------------------------------------------- Las formas

    /** Una forma del lienzo, de un solo color ya mezclado. */
    fun forma(f: Path, c: Color, silueta: Boolean = false) { hojas += Hoja(f, c, 0f, silueta) }
    fun forma(qs: List<Offset>, c: Color, silueta: Boolean = false) = forma(poligono(qs), c, silueta)

    /** Un trazo por puntos del lienzo. */
    fun hilo(qs: List<Offset>, c: Color, g: Float, silueta: Boolean = false) { if (qs.size > 1) hojas += Hoja(PiezasObjFrente.linea(qs), c, g, silueta) }

    /** Un brillo: una forma o una raya, más tenue que el color del brillo. En tinta, papel. */
    fun brillo(qs: List<Offset>, k: Float, g: Float = 0f) { val c = L.brillo.copy(alpha = if (L.tinta) 1f else k); if (g > 0f) hilo(qs, c, g) else forma(qs, c) }

    /** De noche, el filo que deja la lámpara del porche en un canto que se perdería: un hilo cálido que crece con la noche. De día y en tinta, nada. */
    fun filo(qs: List<Offset>, g: Float, k: Float = 1f) { if (!L.tinta && L.v.noche > 0.05f) hilo(qs, lerp(ColorPsicodelia.AMBAR, Color.White, 0.3f).copy(alpha = (0.85f * k * L.v.noche).coerceIn(0f, 1f)), g) }

    /** Una cara plana del marco: sus puntos y su normal. Si no mira hacia aquí, no se pinta. */
    fun cara(m: MarcoObjPsicodelia, ps: List<V3>, n: V3, p: PigmentoPsicodelia, silueta: Boolean = true) { if (m.seVe(ps[0], n)) forma(ps.map { m.q(it) }, L.c(p, m.n(n)), silueta) }

    /** Una caja del marco, con las caras que se ven. */
    fun caja(m: MarcoObjPsicodelia, x0: Float, x1: Float, y0: Float, y1: Float, z0: Float, z1: Float, p: PigmentoPsicodelia, tapa: PigmentoPsicodelia = p, lado: PigmentoPsicodelia = p) {
        cara(m, listOf(V3(x0, y1, z0), V3(x1, y1, z0), V3(x1, y1, z1), V3(x0, y1, z1)), ARRIBA, tapa)
        cara(m, listOf(V3(x0, y0, z0), V3(x0, y1, z0), V3(x0, y1, z1), V3(x0, y0, z1)), V3(-1f, 0f, 0f), lado)
        cara(m, listOf(V3(x1, y0, z0), V3(x1, y1, z0), V3(x1, y1, z1), V3(x1, y0, z1)), V3(1f, 0f, 0f), lado)
        cara(m, listOf(V3(x0, y0, z0), V3(x1, y0, z0), V3(x1, y1, z0), V3(x0, y1, z0)), FRENTE, p)
    }

    /** Una silueta con grueso: el [contorno] (x, y) en el plano z = [z0], que se echa hacia atrás hasta [z1]. Primero los cantos que se ven y encima el frente. */
    fun conGrueso(m: MarcoObjPsicodelia, contorno: List<Offset>, z0: Float, z1: Float, p: PigmentoPsicodelia, canto: PigmentoPsicodelia = p) {
        var area = 0f; for (i in contorno.indices) { val a = contorno[i]; val b = contorno[(i + 1) % contorno.size]; area += a.x * b.y - b.x * a.y }
        val s = if (area > 0f) 1f else -1f
        for (i in contorno.indices) { val a = contorno[i]; val b = contorno[(i + 1) % contorno.size]
            cara(m, listOf(V3(a.x, a.y, z0), V3(b.x, b.y, z0), V3(b.x, b.y, z1), V3(a.x, a.y, z1)), CamaraPsicodelia.unidad(V3((b.y - a.y) * s, -(b.x - a.x) * s, 0f)), canto) }
        cara(m, contorno.map { V3(it.x, it.y, z0) }, FRENTE, p)
    }

    /** Un disco del marco: su centro, su normal (unitaria), su radio y lo que lo aplasta de alto. */
    fun disco(m: MarcoObjPsicodelia, o: V3, n: V3, r: Float, p: PigmentoPsicodelia, silueta: Boolean = true) = cara(m, aro(o, n, r, 26), n, p, silueta)

    /**
     * Un cilindro (o un cono) del marco, de [a] a [b], con radios [ra] y [rb]: el cuerpo en [tiras] planas de lado a lado, cada una con
     * su luz, y la tapa que se ve.
     */
    fun cilindro(m: MarcoObjPsicodelia, a: V3, b: V3, ra: Float, p: PigmentoPsicodelia, rb: Float = ra, tapa: PigmentoPsicodelia? = p, tiras: Int = 5) {
        val eje = CamaraPsicodelia.unidad(b - a); val g = m.n(eje); val centro = m.en((a + b) * 0.5f); val ojo = CamaraPsicodelia.unidad(V3(-centro.x, CamaraPsicodelia.OJO - centro.y, -centro.z))
        val s1 = CamaraPsicodelia.unidad(PiezasObjFrente.cruz(g, ojo)); var s2 = CamaraPsicodelia.unidad(PiezasObjFrente.cruz(s1, g)); if (CamaraPsicodelia.porPunto(s2, ojo) < 0f) s2 = s2 * -1f
        val wa = m.en(a); val wb = m.en(b)
        fun q(o: V3, r: Float, t: Float) = CamaraPsicodelia.p(o + (s1 * sin(t) + s2 * cos(t)) * (r * m.tam))
        val paso = 3.1416f / tiras
        for (i in 0 until tiras) { val t0 = -1.5708f + paso * i; val tm = t0 + paso / 2f; val t1 = t0 + paso * (if (i < tiras - 1) 1.06f else 1f)
            forma(listOf(q(wa, ra, t0), q(wa, ra, tm), q(wa, ra, t1), q(wb, rb, t1), q(wb, rb, tm), q(wb, rb, t0)), L.c(p, s1 * sin(tm) + s2 * cos(tm)), true) }
        if (tapa == null) return
        val arriba = m.seVe(b, eje); val o = if (arriba) b else a; val r = if (arriba) rb else ra; if (r > 1e-4f) disco(m, o, if (arriba) eje else eje * -1f, r, tapa)
    }

    /** Una cinta que sigue los puntos [ps] del marco, de [ancho] a cada lado: cada tramo con su luz, el [reves] de otro color. */
    fun cinta(m: MarcoObjPsicodelia, ps: List<V3>, ancho: V3, p: PigmentoPsicodelia, reves: PigmentoPsicodelia = p) {
        for (i in 0 until ps.size - 1) { val a = ps[i]; val b = ps[i + 1]; val n = CamaraPsicodelia.unidad(PiezasObjFrente.cruz(b - a, ancho)); val cara = m.seVe(a, n)
            forma(listOf(m.q(a - ancho), m.q(a + ancho), m.q(b + ancho), m.q(b - ancho)), L.c(if (cara) p else reves, m.n(if (cara) n else n * -1f)), true) }
    }

    companion object {
        val ARRIBA = V3(0f, 1f, 0f)
        val FRENTE = V3(0f, 0f, -1f)
        private const val ALTO_LAMPARA = 3.4f

        /** Los puntos de un aro: centro [o], perpendicular a [n] (unitaria), radio [r]. */
        fun aro(o: V3, n: V3, r: Float, cuantos: Int = 26): List<V3> = PiezasObjFrente.aro(o, n, r, cuantos)

        /** Las ocho esquinas de una caja del marco, en el mundo. */
        fun esquinas(m: MarcoObjPsicodelia, x0: Float, x1: Float, y0: Float, y1: Float, z0: Float, z1: Float): List<V3> =
            listOf(x0, x1).flatMap { x -> listOf(y0, y1).flatMap { y -> listOf(z0, z1).map { z -> m.en(x, y, z) } } }

        /** Un arco en el plano z = [z] del marco, de [g0] a [g1] grados. */
        fun arco(m: MarcoObjPsicodelia, x: Float, y: Float, z: Float, r: Float, g0: Float, g1: Float, n: Int = 14): List<Offset> =
            (0..n).map { val t = Math.toRadians((g0 + (g1 - g0) * it / n).toDouble()); m.q(x + r * cos(t).toFloat(), y + r * sin(t).toFloat(), z) }
    }
}
