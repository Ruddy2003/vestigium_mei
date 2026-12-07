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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Lo que comparten los doce objetos de Ruth para pintarse con la luz y la cámara de su sitio ([VistaObjColonos]): cuerpos
 * de torno (latas, frascos, barriles, la garrafa), cajas, tubos (mangos, cañones, alambres), caras sueltas, la sombra que
 * tumban en el suelo, la de contacto, los brillos y las luces que se suman (la del farol).
 */
internal object TrazoColonosObj {
    private val C = ColorColonos
    private val DOS_PI = (2.0 * PI).toFloat()

    /** Un punto de ([a]) más ([b]) por [k]. */
    fun V3.mas(b: V3, k: Float = 1f) = V3(x + b.x * k, y + b.y * k, z + b.z * k)

    fun unidad(a: V3): V3 { val l = sqrt(a.x * a.x + a.y * a.y + a.z * a.z).coerceAtLeast(1e-5f); return V3(a.x / l, a.y / l, a.z / l) }
    fun cruz(a: V3, b: V3) = V3(a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x)
    fun lerp3(a: V3, b: V3, t: Float) = V3(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t, a.z + (b.z - a.z) * t)

    /** Un color con [a] de alfa (acotado). */
    fun Color.a(a: Float): Color = copy(alpha = (alpha * a).coerceIn(0f, 1f))

    // ---------------------------------------------------------------- Cuerpos

    /**
     * Un cuerpo de torno de pie, con su eje en ([cx], [cz]) y su [perfil] de abajo arriba (alto y radio, en metros); la
     * sección va por los ejes [ex] y [ez] (unitarios y en ángulo recto, redondo; más cortos, aplastado): cada gajo que mira a
     * quien mira, con la luz de su cara; arriba, la tapa si se ve. Devuelve su silueta.
     */
    fun DrawScope.torno(
        v: VistaObjColonos, cx: Float, cz: Float, perfil: List<Pair<Float, Float>>, color: Color,
        tapa: Color? = color, ex: V3 = EX, ez: V3 = EZ, n: Int = 18,
    ): Path {
        val ex2 = (ex.x * ex.x + ex.z * ex.z).coerceAtLeast(1e-4f); val ez2 = (ez.x * ez.x + ez.z * ez.z).coerceAtLeast(1e-4f)
        fun en(y: Float, r: Float, a: Float) = V3(cx + r * (ex.x * cos(a) + ez.x * sin(a)), y, cz + r * (ex.z * cos(a) + ez.z * sin(a)))
        val anillos = perfil.map { (y, r) -> (0 until n).map { j -> en(y, r, DOS_PI * j / n) } }
        val silueta = poligono(envolvente(anillos.flatten().map { v.q(it) }))
        drawPath(silueta, v.c(color, 0.54f, 0f, -0.84f))
        for (i in 0 until perfil.size - 1) {
            val (y0, r0) = perfil[i]; val (y1, r1) = perfil[i + 1]
            val pend = (r0 - r1) / (y1 - y0).coerceAtLeast(1e-4f)
            for (j in 0 until n) {
                val am = DOS_PI * (j + 0.5f) / n
                val nx = ex.x / ex2 * cos(am) + ez.x / ez2 * sin(am); val nz = ex.z / ex2 * cos(am) + ez.z / ez2 * sin(am)
                val m = en((y0 + y1) * 0.5f, (r0 + r1) * 0.5f, am)
                if (!v.seVe(m.x, m.y, m.z, nx, pend, nz)) continue
                val j1 = (j + 1) % n
                drawPath(poligono(v.q(anillos[i][j]), v.q(anillos[i][j1]), v.q(anillos[i + 1][j1]), v.q(anillos[i + 1][j])), v.c(color, nx, pend, nz))
            }
        }
        val (yt, rt) = perfil.last()
        if (tapa != null && rt > 0.001f && v.seVe(cx, yt, cz, 0f, 1f, 0f)) drawPath(poligono(anillos.last().map { v.q(it) }), v.c(tapa, 0f, 1f, 0f))
        return silueta
    }

    private val EX = V3(1f, 0f, 0f)
    private val EZ = V3(0f, 0f, 1f)

    /** Un cilindro de pie (el caso más común de [torno]). */
    fun DrawScope.cilindro(v: VistaObjColonos, cx: Float, cz: Float, r: Float, y0: Float, y1: Float, color: Color, tapa: Color? = color, n: Int = 18): Path =
        torno(v, cx, cz, listOf(y0 to r, y1 to r), color, tapa, n = n)

    /** Una caja con sus caras a lo largo de los ejes del objeto: pinta las que se ven, cada una con su luz. Devuelve su silueta. */
    fun DrawScope.caja(v: VistaObjColonos, x0: Float, x1: Float, y0: Float, y1: Float, z0: Float, z1: Float, color: Color, arriba: Color = color): Path {
        val esquinas = listOf(V3(x0, y0, z0), V3(x1, y0, z0), V3(x1, y0, z1), V3(x0, y0, z1), V3(x0, y1, z0), V3(x1, y1, z0), V3(x1, y1, z1), V3(x0, y1, z1))
        val xm = (x0 + x1) / 2f; val ym = (y0 + y1) / 2f; val zm = (z0 + z1) / 2f
        if (v.seVe(xm, y1, zm, 0f, 1f, 0f)) cara(v, listOf(esquinas[4], esquinas[5], esquinas[6], esquinas[7]), arriba, V3(0f, 1f, 0f))
        if (v.seVe(x1, ym, zm, 1f, 0f, 0f)) cara(v, listOf(esquinas[1], esquinas[2], esquinas[6], esquinas[5]), color, V3(1f, 0f, 0f))
        if (v.seVe(x0, ym, zm, -1f, 0f, 0f)) cara(v, listOf(esquinas[0], esquinas[3], esquinas[7], esquinas[4]), color, V3(-1f, 0f, 0f))
        if (v.seVe(xm, ym, z0, 0f, 0f, -1f)) cara(v, listOf(esquinas[0], esquinas[1], esquinas[5], esquinas[4]), color, V3(0f, 0f, -1f))
        if (v.seVe(xm, ym, z1, 0f, 0f, 1f)) cara(v, listOf(esquinas[3], esquinas[2], esquinas[6], esquinas[7]), color, V3(0f, 0f, 1f))
        return poligono(envolvente(esquinas.map { v.q(it) }))
    }

    /**
     * Una caja girada: la esquina [o] y sus tres aristas [ea] (el ancho), [ey] (el alto) y [eb] (el fondo), en metros.
     * Pinta las caras que se ven, cada una con su luz ([arriba], la que mira al cielo). Devuelve su silueta.
     */
    fun DrawScope.bloque(v: VistaObjColonos, o: V3, ea: V3, ey: V3, eb: V3, color: Color, arriba: Color = color): Path {
        val caras = listOf(
            Triple(o, ea, eb) to unidad(V3(0f, 0f, 0f) - ey), Triple(o + ey, ea, eb) to unidad(ey),
            Triple(o, ea, ey) to unidad(V3(0f, 0f, 0f) - eb), Triple(o + eb, ea, ey) to unidad(eb),
            Triple(o, eb, ey) to unidad(V3(0f, 0f, 0f) - ea), Triple(o + ea, eb, ey) to unidad(ea),
        )
        for ((c, n) in caras) {
            val (a, e1, e2) = c
            val m = a.mas(e1, 0.5f).mas(e2, 0.5f)
            if (!v.seVe(m.x, m.y, m.z, n.x, n.y, n.z)) continue
            cara(v, listOf(a, a + e1, a + e1 + e2, a + e2), if (n.y > 0.7f) arriba else color, n)
        }
        val esquinas = listOf(o, o + ea, o + eb, o + ea + eb, o + ey, o + ea + ey, o + eb + ey, o + ea + eb + ey)
        return poligono(envolvente(esquinas.map { v.q(it) }))
    }

    /** Una cara plana del objeto (sus [puntos], en orden) con la normal [n]. */
    fun DrawScope.cara(v: VistaObjColonos, puntos: List<V3>, color: Color, n: V3) = drawPath(poligono(puntos.map { v.q(it) }), v.c(color, n.x, n.y, n.z))

    /** La normal de una cara de tres de sus puntos, vuelta hacia quien mira. */
    fun normalDe(v: VistaObjColonos, a: V3, b: V3, c: V3): V3 {
        val n = unidad(cruz(b - a, c - a))
        return if (v.seVe(a.x, a.y, a.z, n.x, n.y, n.z)) n else V3(-n.x, -n.y, -n.z)
    }

    /**
     * Un tubo de [r] metros de radio por el [eje] (mangos, cañones, alambres): el lado de la sombra, el de la luz y un
     * brillo ([brillo], de 0 a 1, para el metal). Devuelve su forma.
     */
    fun DrawScope.tubo(v: VistaObjColonos, eje: List<V3>, r: Float, color: Color, brillo: Float = 0f, cap: StrokeCap = StrokeCap.Round): Path {
        val pts = eje.map { v.q(it) }
        val w = (2f * r * v.k).coerceAtLeast(0.5f)
        val forma = Path().apply { moveTo(pts[0].x, pts[0].y); for (q in pts.drop(1)) lineTo(q.x, q.y) }
        val a = eje.first(); val b = eje.last(); val m = lerp3(a, b, 0.5f)
        val lado = unidad(cruz(b - a, v.ojo - m))
        val tl = v.t(lado.x, lado.y, lado.z); val tr = v.t(-lado.x, -lado.y, -lado.z)
        val haciaLuz = if (tl >= tr) lado else V3(-lado.x, -lado.y, -lado.z)
        val frente = unidad(v.ojo - m)
        val oscuro = v.c(color, -haciaLuz.x, -haciaLuz.y, -haciaLuz.z)
        val claro = v.c(color, haciaLuz.x + frente.x * 0.5f, haciaLuz.y + frente.y * 0.5f, haciaLuz.z + frente.z * 0.5f)
        drawPath(forma, oscuro, style = Stroke(w, cap = cap, join = androidx.compose.ui.graphics.StrokeJoin.Round))
        val corre = (v.q(m.mas(haciaLuz, r)) - v.q(m)) * 0.45f
        if (w > 0.9f) drawPath(Path().apply { moveTo(pts[0].x + corre.x, pts[0].y + corre.y); for (q in pts.drop(1)) lineTo(q.x + corre.x, q.y + corre.y) }, claro, style = Stroke(w * 0.5f, cap = cap, join = androidx.compose.ui.graphics.StrokeJoin.Round))
        if (brillo > 0f && w > 1.2f) {
            val c = lerp(claro, Color.White, 0.5f).a(brillo * (0.3f + 0.7f * v.p.r.contraste) * (1f - 0.6f * v.noche))
            drawPath(Path().apply { moveTo(pts[0].x + corre.x * 1.4f, pts[0].y + corre.y * 1.4f); for (q in pts.drop(1)) lineTo(q.x + corre.x * 1.4f, q.y + corre.y * 1.4f) }, c, style = Stroke(w * 0.16f, cap = cap))
        }
        return forma
    }

    /** Un trazo fino (rayas, costuras, alambres finos) de [ancho] en unidades del lienzo. */
    fun DrawScope.trazo(v: VistaObjColonos, puntos: List<V3>, c: Color, ancho: Float) {
        val q = puntos.map { v.q(it) }
        drawPath(Path().apply { moveTo(q[0].x, q[0].y); for (p in q.drop(1)) lineTo(p.x, p.y) }, c, style = Stroke(ancho, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
    }

    /** Un óvalo puesto en el plano del objeto que pasa por [c] con los ejes [u] y [w] (en metros). */
    fun ovalo(v: VistaObjColonos, c: V3, u: V3, w: V3, n: Int = 16): Path =
        poligono((0 until n).map { j -> val a = DOS_PI * j / n; v.q(c.mas(u, cos(a)).mas(w, sin(a))) })

    // ---------------------------------------------------------------- Sombras y luces

    /** La sombra que tumban unos [puntos] del objeto en el plano donde se apoya (y = 0): su envolvente, que multiplica. */
    fun DrawScope.sombraEnElSuelo(v: VistaObjColonos, puntos: List<V3>, fuerza: Float = 1f) {
        val f = v.fuerza * fuerza
        if (f < 0.03f) return
        drawPath(poligono(envolvente(puntos.map { v.q(v.alSuelo(it)) })), v.p.r.color.a(0.85f * f / 0.72f), blendMode = BlendMode.Multiply)
    }

    /** La sombra de contacto: oscura y blanda justo debajo de lo que se apoya, también sin sol. */
    fun DrawScope.contacto(v: VistaObjColonos, cx: Float, cz: Float, rx: Float, rz: Float, fuerza: Float = 0.45f) {
        val c = v.q(cx, 0f, cz)
        val ax = (v.q(cx + rx, 0f, cz) - v.q(cx - rx, 0f, cz)).getDistance() / 2f + 0.3f
        val az = abs(v.q(cx, 0f, cz + rz).y - v.q(cx, 0f, cz - rz).y) / 2f + 0.3f
        val tono = lerp(C.NEGRA, C.SOMBRA, 0.35f)
        scale(ax / az, 1f, c) {
            drawCircle(Brush.radialGradient(listOf(tono.a(fuerza), tono.a(fuerza * 0.55f), Color.Transparent), c, az * 1.2f), az * 1.2f, c)
        }
    }

    /** Un brillo: de día, del sol; de noche, de la luna (o de la lumbre, si la hay). */
    fun DrawScope.brillo(v: VistaObjColonos, c: Offset, rx: Float, ry: Float, fuerza: Float = 0.6f) {
        val dia = 1f - v.noche; val cal = v.p.calida * v.noche
        val luna = (v.fuerza / 0.4f).coerceIn(0f, 1f) * v.noche
        val a = (fuerza * maxOf((0.3f + 0.7f * v.p.r.contraste) * dia, cal, 0.7f * luna)).coerceIn(0f, 1f)
        if (a < 0.02f || rx <= 0f || ry <= 0f) return
        val col = if (cal > luna && cal > dia) lerp(Color.White, v.p.lumbre, 0.5f) else if (luna > dia) lerp(Color.White, C.LUNA, 0.6f) else lerp(Color.White, C.BOMBILLA, 0.15f)
        drawOval(col.a(a), Offset(c.x - rx, c.y - ry), Size(rx * 2f, ry * 2f))
    }

    /** Una luz que se suma a lo que hay debajo: un óvalo de [rx] por [ry] que se desvanece hacia fuera (el farol encendido). */
    fun DrawScope.luzEn(c: Offset, rx: Float, ry: Float, color: Color, alfa: Float) {
        if (alfa <= 0.01f || rx <= 0.1f || ry <= 0.1f) return
        val a = alfa.coerceIn(0f, 1f)
        scale(rx / ry, 1f, c) {
            drawCircle(Brush.radialGradient(listOf(color.a(a), color.a(a * 0.42f), color.a(a * 0.12f), Color.Transparent), c, ry), ry, c, blendMode = BlendMode.Plus)
        }
    }

    /**
     * Un poco de nieve sobre lo que mira arriba (cuando nieva), en ([c]), hasta [rx] por [rz] metros: un velo blanco que se
     * desvanece hacia el borde y copos sueltos encima, para que no parezca un plato.
     */
    fun DrawScope.nevado(v: VistaObjColonos, c: V3, rx: Float, rz: Float) {
        if (!v.e.nevando) return
        val color = v.c(C.NIEVE, 0f, 1f, 0f)
        val o = v.q(c)
        val ax = (v.q(c.x + rx, c.y, c.z) - v.q(c.x - rx, c.y, c.z)).getDistance() / 2f + 0.3f
        val az = abs(v.q(c.x, c.y, c.z + rz).y - v.q(c.x, c.y, c.z - rz).y) / 2f + 0.3f
        scale(ax / az, 1f, o) { drawCircle(Brush.radialGradient(listOf(color.a(0.5f), color.a(0.25f), Color.Transparent), o, az), az, o) }
        for (i in 0 until 14) {
            val r = sqrt((i + 0.5f) / 14f); val t = i * 2.4f
            val copo = v.q(c.x + rx * r * cos(t), c.y + 0.002f, c.z + rz * r * sin(t))
            drawCircle(color.a(0.85f), ((0.004f + 0.0025f * (i % 3)) * v.k).coerceAtLeast(0.4f), copo)
        }
    }

    /**
     * La nieve donde se apoya, alrededor del pie (en el escalón con nieve y en el piso del hoyo del encierro): un reborde
     * claro, para que el objeto se asiente en ella y no flote.
     */
    fun DrawScope.nieveAlPie(v: VistaObjColonos, cx: Float, cz: Float, rx: Float, rz: Float) {
        if (v.nieve < 0.15f) return
        val a = ((v.nieve - 0.15f) / 0.4f).coerceIn(0f, 1f)
        val c = V3(cx, 0.004f, cz)
        drawPath(ovalo(v, c, V3(rx * 1.25f, 0f, 0f), V3(0f, 0f, rz * 1.25f)), v.c(C.NIEVE, 0f, 1f, 0f).a(0.55f * a))
        drawPath(ovalo(v, c.mas(V3(0f, 0f, -rz * 0.4f)), V3(rx * 0.9f, 0.012f, 0f), V3(0f, 0f, rz * 0.5f)), lerp(v.c(C.NIEVE, 0f, 1f, -0.3f), Color.White, 0.15f).a(0.8f * a))
    }
}

/**
 * Unos ejes en el suelo vueltos hacia quien mira: [a], a la derecha del lienzo; [b], hacia el fondo (su contrario, el
 * frente, mira a quien mira), girados [grados] (con menos, se ve más el costado derecho). [en] da un punto a partir de [o].
 */
internal class Marco(val o: V3, grados: Float = 0f) {
    private val r = Math.toRadians(32.0 + grados)
    val a = V3(cos(r).toFloat(), 0f, sin(r).toFloat())
    val b = V3(-sin(r).toFloat(), 0f, cos(r).toFloat())
    val frente = V3(-b.x, 0f, -b.z)

    /** El punto [x] a la derecha, [y] arriba y [z] hacia el fondo. */
    fun en(x: Float, y: Float, z: Float) = V3(o.x + a.x * x + b.x * z, o.y + y, o.z + a.z * x + b.z * z)

    /** Una dirección: [x] a la derecha, [y] arriba, [z] hacia el fondo. */
    fun dir(x: Float, y: Float, z: Float) = V3(a.x * x + b.x * z, y, a.z * x + b.z * z)
}
