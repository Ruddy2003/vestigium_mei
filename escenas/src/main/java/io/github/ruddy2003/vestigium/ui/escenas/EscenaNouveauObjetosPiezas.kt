package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjNouveau.a
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjNouveau.cruz
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjNouveau.norma
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjNouveau.punto
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Las piezas con que se dibujan los objetos de la esquina del taller, en el marco de cada uno ([MarcoObjNouveau]) y con su
 * luz ([LuzObjNouveau]): caras planas, cajas, cilindros con su degradado de lado a lado, cuerpos torneados, hojas
 * inclinadas, la sombra de contacto, la sombra arrojada en un plano, los brillos y la nieve.
 */
internal object DibujoObjNouveau {
    /** Una cara plana del marco: sus puntos y su normal (del marco). Si no mira a quien mira, no se pinta (salvo [siempre]). */
    fun DrawScope.cara(L: LuzObjNouveau, m: MarcoObjNouveau, puntos: List<V3>, n: V3, color: Color, siempre: Boolean = false, alfa: Float = 1f) {
        if (puntos.size < 3) return
        if (!siempre) {
            var c = V3(0f, 0f, 0f); for (p in puntos) c += p
            if (!m.seVe(c * (1f / puntos.size), n)) return
        }
        drawPath(poligono(puntos.map { m.q(it) }), L.c(color, m.n(n)).a(alfa))
    }

    /** Una caja del marco, de [x0] a [x1], de [y0] a [y1] y de [z0] a [z1]: las caras que se ven, cada una con su luz. */
    fun DrawScope.caja(L: LuzObjNouveau, m: MarcoObjNouveau, x0: Float, x1: Float, y0: Float, y1: Float, z0: Float, z1: Float,
                       frente: Color, lado: Color = frente, arriba: Color = frente) {
        fun p(x: Float, y: Float, z: Float) = V3(x, y, z)
        cara(L, m, listOf(p(x0, y0, z0), p(x1, y0, z0), p(x1, y1, z0), p(x0, y1, z0)), V3(0f, 0f, -1f), frente)
        cara(L, m, listOf(p(x0, y0, z1), p(x1, y0, z1), p(x1, y1, z1), p(x0, y1, z1)), V3(0f, 0f, 1f), frente)
        cara(L, m, listOf(p(x0, y0, z0), p(x0, y0, z1), p(x0, y1, z1), p(x0, y1, z0)), V3(-1f, 0f, 0f), lado)
        cara(L, m, listOf(p(x1, y0, z0), p(x1, y0, z1), p(x1, y1, z1), p(x1, y1, z0)), V3(1f, 0f, 0f), lado)
        cara(L, m, listOf(p(x0, y1, z0), p(x1, y1, z0), p(x1, y1, z1), p(x0, y1, z1)), V3(0f, 1f, 0f), arriba)
        cara(L, m, listOf(p(x0, y0, z0), p(x1, y0, z0), p(x1, y0, z1), p(x0, y0, z1)), V3(0f, -1f, 0f), arriba)
    }

    /** Los puntos de un aro del marco: centro [c], radio [r], perpendicular a [eje] (unitario). */
    fun aro(c: V3, eje: V3, r: Float, n: Int = 16): List<V3> {
        val ref = if (abs(eje.y) < 0.9f) V3(0f, 1f, 0f) else V3(1f, 0f, 0f)
        val e1 = norma(cruz(eje, ref)); val e2 = cruz(eje, e1)
        return List(n) { i -> val t = i / n.toFloat() * 6.2832f; c + e1 * (r * cos(t)) + e2 * (r * sin(t)) }
    }

    /**
     * Un cilindro del marco de [a] a [b], de radio [r] en [a] y [rb] en [b] (un cono, si son distintos): el cuerpo con su
     * degradado de lado a lado (la luz de cada lado según su normal) y la tapa que se ve. Con [liso], el brillo en el
     * degradado y, con [raya], la raya de luz a lo largo.
     */
    fun DrawScope.cilindro(L: LuzObjNouveau, m: MarcoObjNouveau, a: V3, b: V3, r: Float, color: Color, rb: Float = r, tapa: Color = color,
                           liso: Float = 0f, dureza: Float = 26f, raya: Float = 0f, conTapa: Boolean = true) {
        val eje = norma(b - a)
        val aroA = aro(a, eje, r); val aroB = aro(b, eje, rb)
        val cuerpo = poligono(envolvente((aroA + aroB).map { m.q(it) }))
        val ejeM = m.n(eje)
        val centro = m.en((a + b) * 0.5f)
        val alOjo = norma(V3(-centro.x, CamaraNouveau.OJO - centro.y, -centro.z))
        val s1 = norma(cruz(ejeM, alOjo))
        var s2 = norma(cruz(s1, ejeM)); if (punto(s2, alOjo) < 0f) s2 = s2 * -1f
        val radio = (r + rb) / 2f * m.tam
        val pa = CamaraNouveau.p(centro - s1 * radio); val pb = CamaraNouveau.p(centro + s1 * radio)
        val angulos = listOf(-1.5708f, -1.0f, -0.45f, 0f, 0.45f, 1.0f, 1.5708f)
        val paradas = angulos.map { f ->
            val n = s1 * sin(f) + s2 * cos(f)
            (sin(f) + 1f) / 2f to (if (liso > 0f) L.liso(color, n, liso, dureza) else L.c(color, n))
        }
        drawPath(cuerpo, Brush.linearGradient(*paradas.toTypedArray(), start = pa, end = pb))
        if (raya > 0f) {
            var mejor = 0f; var fm = 0f
            for (i in 0..12) { val f = -1.4f + 2.8f * i / 12f; val br = L.brilla(s1 * sin(f) + s2 * cos(f), dureza); if (br > mejor) { mejor = br; fm = f } }
            if (mejor > 0.02f) {
                val lado = (s1 * sin(fm) + s2 * cos(fm)) * (0.85f * radio)
                val ea = m.en(a); val eb = m.en(b)
                val ancho = (0.22f * radio * CamaraNouveau.k(centro.z)).coerceIn(0.4f, 2.5f)
                drawLine(L.colorBrillo.a((mejor * raya).coerceAtMost(0.9f)), CamaraNouveau.p(ea + lado + (eb - ea) * 0.06f), CamaraNouveau.p(eb + lado - (eb - ea) * 0.06f), ancho, StrokeCap.Round)
            }
        }
        if (!conTapa) return
        val (ct, nt, rt) = if (m.seVe(b, eje)) Triple(b, eje, rb) else Triple(a, eje * -1f, r)
        if (rt > 1e-4f && m.seVe(ct, nt)) drawPath(poligono(aro(ct, eje, rt).map { m.q(it) }), L.c(tapa, m.n(nt)))
    }

    /** Un cuerpo torneado alrededor de la y del marco: su [perfil] (alto, radio), de abajo arriba; cada tramo, un cilindro. */
    fun DrawScope.torneado(L: LuzObjNouveau, m: MarcoObjNouveau, perfil: List<Pair<Float, Float>>, color: (Int) -> Color, liso: Float = 0f, dureza: Float = 18f) {
        for (i in 0 until perfil.size - 1) {
            val (y0, r0) = perfil[i]; val (y1, r1) = perfil[i + 1]
            cilindro(L, m, V3(0f, y0, 0f), V3(0f, y1, 0f), r0.coerceAtLeast(1e-4f), color(i), rb = r1.coerceAtLeast(1e-4f), liso = liso, dureza = dureza)
        }
    }

    /**
     * Una hoja plana del marco (una tarjeta, una página, un papel recostado en el rollo): sus puntos ([u], [w]) en el plano que
     * pasa por (0, 0, [z0]) y sube inclinado [inclina] hacia atrás. Su normal mira al frente y arriba.
     */
    class Hoja(val m: MarcoObjNouveau, val z0: Float, inclina: Float) {
        private val ci = cos(inclina); private val si = sin(inclina)
        fun en(u: Float, w: Float, dz: Float = 0f): V3 = V3(u, w * ci, z0 + w * si + dz)
        fun q(u: Float, w: Float, dz: Float = 0f): Offset = m.q(en(u, w, dz))
        val n: V3 = V3(0f, si, -ci)
        fun forma(puntos: List<Offset>, dz: Float = 0f): Path = poligono(puntos.map { q(it.x, it.y, dz) })
        /** Un trazo (una polilínea) en la hoja, de grueso [g] metros del objeto. */
        fun DrawScope.trazo(puntos: List<Offset>, color: Color, g: Float, dz: Float = -0.0005f) {
            if (puntos.size < 2) return
            val camino = Path().apply { puntos.forEachIndexed { i, p -> val q = q(p.x, p.y, dz); if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y) } }
            drawPath(camino, color, style = Stroke((g * m.k).coerceAtLeast(0.45f), cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
        }
    }

    /** La sombra de contacto de lo que se apoya: una mancha oscura de borde blando en [c] (del lienzo). */
    fun DrawScope.contacto(L: LuzObjNouveau, c: Offset, rx: Float, ry: Float, fuerza: Float = 0.5f) {
        if (rx <= 0.2f || ry <= 0.1f) return
        val col = lerp(L.c(ColorNouveau.INTERIOR, V3(0f, 1f, 0f)), ColorNouveau.NOCHE, 0.4f)
        drawOval(Brush.radialGradient(listOf(col.a(fuerza), col.a(fuerza * 0.55f), col.a(0f)), c, maxOf(rx, ry)), Offset(c.x - rx, c.y - ry), Size(rx * 2f, ry * 2f), blendMode = BlendMode.Multiply)
    }

    /**
     * La sombra de unos puntos del mundo ([puntos]) en el plano que pasa por [p0] con la normal [np], tirada desde [haciaLuz]
     * (hacia la luz), sin correrse más de [tope] metros: su envolvente, multiplicada.
     */
    fun DrawScope.sombraEnPlano(puntos: List<V3>, p0: V3, np: V3, haciaLuz: V3, color: Color, alfa: Float, tope: Float = 0.5f) {
        if (alfa < 0.01f || puntos.size < 3) return
        val l = norma(haciaLuz); val den = punto(l, np)
        if (abs(den) < 0.04f) return
        val caidos = puntos.map { q ->
            var t = punto(q - p0, np) / den
            if (t < 0f) t = 0f
            val horiz = sqrt(l.x * l.x + l.z * l.z) * t
            if (horiz > tope) t *= tope / horiz
            CamaraNouveau.p(q - l * t)
        }
        drawPath(poligono(envolvente(caidos)), color.a(alfa), blendMode = BlendMode.Multiply)
    }

    /** El color con que se tiñen las sombras arrojadas de los objetos: el de las sombras de la calle, más hondo. */
    fun colorSombra(L: LuzObjNouveau): Color = lerp(L.v.r.color, ColorNouveau.NOCHE, 0.25f)

    /** Un brillo: un óvalo de la luz que manda, en [c]. */
    fun DrawScope.brillo(L: LuzObjNouveau, c: Offset, rx: Float, ry: Float, fuerza: Float = 0.7f) {
        val a = fuerza * maxOf((0.3f + 0.7f * L.sol) * (1f - L.noche), 1.4f * L.gas, L.lampara, 0.5f * L.azul)
        if (a < 0.02f || rx <= 0f || ry <= 0f) return
        drawOval(L.colorBrillo.a(a.coerceAtMost(0.9f)), Offset(c.x - rx, c.y - ry), Size(rx * 2f, ry * 2f))
    }

    /** Cuando nieva, una línea de nieve encima de algo: de [a] a [b] del lienzo, de grueso [g]. */
    fun DrawScope.nieveEncima(L: LuzObjNouveau, a: Offset, b: Offset, g: Float) {
        if (L.v.nieve < 0.5f || L.cubierto) return
        val blanco = L.c(ColorNouveau.NIEVE, V3(0f, 1f, -0.2f))
        drawLine(blanco.a(0.92f), a, b, g.coerceAtLeast(0.8f), StrokeCap.Round)
    }

    /** Lo mojado de algo que está a la intemperie (de 0 a 1): con lluvia o tormenta, entero; con nieve, a medias; a cubierto, nada. */
    fun mojado(L: LuzObjNouveau): Float = if (L.cubierto) 0f else (L.v.mojado - 0.35f).coerceAtLeast(0f) / 0.65f
}
