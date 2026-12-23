package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Clima
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/** Uno de los redondeles de luz de la pared: su centro (a lo largo y en alto), su radio en metros, lo que lleva dentro y cuánto alumbra. */
internal class DiscoSala(val a: Float, val h: Float, val r: Float, val vidrio: VidrioSala, val tintas: TintasVidrio, val k: Float, val agua: Float)

/**
 * La pared de las luces líquidas y la caja de la sala: las dos paredes que se juntan en el rincón del escenario, el techo y lo que la
 * proyección hace con ellos. Para que se lea como **luz** y no como papel pintado: cada proyector deja un redondel de borde blando; la
 * luz **se dobla** en el techo y en el rincón, y sigue por ellos; las pilastras y la cornisa se ven **a través** de ella, con su canto en
 * sombra; lo que hay delante (los altavoces, la barandilla, los abrigos) la corta; y por el aire va su haz.
 */
internal object ParedSala {
    /** Los redondeles de esta hora: el otro proyector, detrás; el de esta mesa, delante y dominante; y, sobre el escenario, uno tenue. */
    fun discos(v: VistaSala): List<DiscoSala> { val l = v.liquido; val f = l.fuerza
        return buildList {
            if (v.otra) { if (!l.solo) add(DiscoSala(3.4f, 3.6f, 3.3f, l.otro, LiquidosSala.FRIO, (0.85f - 0.3f * l.ralea) * f, 0.95f)); add(DiscoSala(-3.7f, 3.5f, 3.9f, l.mesa, LiquidosSala.CALIDO, f, 0.85f)) }
            else { if (!l.solo) add(DiscoSala(1.55f, 2.35f, 2.55f, l.otro, LiquidosSala.FRIO, (0.92f - 0.3f * l.ralea) * f, 0.95f)); add(DiscoSala(-2.35f, 2.75f, 2.95f, l.mesa, LiquidosSala.CALIDO, f, 0.8f)) }
        }
    }

    /** Un punto del redondel [d], en la sala: en la pared o, si se sale, doblado hacia el techo o hacia el fondo del escenario. */
    private fun donde(r: RecintoSala, d: DiscoSala, x: Float, y: Float): V3 { val a = d.a + d.r * x; val h = d.h + d.r * y
        return if (h > r.techo) V3(a, r.techo, r.pared - (h - r.techo)) else if (a < r.fondo) V3(r.fondo, h, r.pared - (r.fondo - a)) else V3(a, h, r.pared) }
    fun mapa(r: RecintoSala, d: DiscoSala): (Float, Float) -> Offset = { x, y -> CamaraSala.p(donde(r, d, x, y)) }
    fun redondel(r: RecintoSala, d: DiscoSala, k: Float = 1f): Path = poligono((0 until 72).map { val g = (2.0 * PI * it / 72).toFloat(); CamaraSala.p(donde(r, d, k * cos(g), k * sin(g))) })
    fun radio(r: RecintoSala, d: DiscoSala): Float = d.r * CamaraSala.k(V3(d.a, d.h, r.pared))

    val NOCHE = Color(0xFF140B22)

    fun DrawScope.caja(v: VistaSala) = with(v) {
        val r = v.r; val x1 = 6f; val techoY = r.techo
        drawRect(c(V3(0f, techoY, 6f), ColorSala.TECHO, CamaraSala.ABAJO), size = VistaSala.TODO)
        // El techo, con sus vigas; la pared del rincón, donde está la ventana, y la larga.
        cara(listOf(V3(r.fondo, techoY, 2f), V3(x1, techoY, 2f), V3(x1, techoY, r.pared), V3(r.fondo, techoY, r.pared)), ColorSala.TECHO, CamaraSala.ABAJO, V3(-2f, techoY, 3f), V3(-3f, techoY, r.pared))
        cara(listOf(V3(r.fondo, r.pista, 2f), V3(r.fondo, r.pista, r.pared), V3(r.fondo, techoY, r.pared), V3(r.fondo, techoY, 2f)), if (otra) ColorSala.NAVE else ColorSala.PARED, CamaraSala.DERECHA, V3(r.fondo, techoY, r.pared - 1f), V3(r.fondo, 0f, r.escZ - 1f))
        cara(listOf(V3(r.fondo, r.pista, r.pared), V3(x1, r.pista, r.pared), V3(x1, techoY, r.pared), V3(r.fondo, techoY, r.pared)), if (otra) ColorSala.NAVE else ColorSala.PARED, CamaraSala.ATRAS, V3(r.fondo, techoY, r.pared), V3(3f, 0f, r.pared))
        if (otra) cerchas(v) else for (i in 0..3) { val z = 9.4f - 1.9f * i; caja(V3(-1f, techoY - 0.22f, z), 14f, 0.22f, 0.24f, ColorSala.TECHO) }
        ventana(v)
    }

    /** La ventana alta del rincón: lo único de fuera que se ve. Con lluvia, el vidrio chorreado; con niebla, un velo claro. */
    private fun DrawScope.ventana(v: VistaSala) = with(v) {
        val x = r.fondo + 0.02f; for ((z0, z1) in if (otra) listOf(14.2f to 15.6f) else listOf(8.2f to 9.4f)) {
            val y0 = if (otra) 2.4f else 1.7f; val y1 = if (otra) 4.9f else 3.7f
            val marco = poligono(CamaraSala.p(x, y0 - 0.12f, z0 - 0.12f), CamaraSala.p(x, y0 - 0.12f, z1 + 0.12f), CamaraSala.p(x, y1 + 0.12f, z1 + 0.12f), CamaraSala.p(x, y1 + 0.12f, z0 - 0.12f))
            val hueco = poligono(CamaraSala.p(x, y0, z0), CamaraSala.p(x, y0, z1), CamaraSala.p(x, y1, z1), CamaraSala.p(x, y1, z0))
            drawPath(marco, c(V3(x, y0, z0), ColorSala.TELA, CamaraSala.DERECHA))
            val calle = if (tinta) ColorPsicodelia.ULTRAMAR else lerp(Color(0xFF22304E), ColorSala.DE_LA_CALLE, when { clima == Clima.NIEBLA -> 0.8f; lluvia -> 0.45f; else -> 0.25f })
            val a = CamaraSala.p(x, y1, z0); val b = CamaraSala.p(x, y0, z1)
            if (tinta) drawPath(hueco, calle) else drawPath(hueco, Brush.verticalGradient(listOf(lerp(calle, Color(0xFF141A34), 0.55f), calle), startY = a.y, endY = b.y))
            clipPath(hueco) { if (lluvia && !tinta) for (i in 0..5) { val q = a.x + (b.x - a.x) * (i + 0.4f) / 6f; drawLine(Color(0xFFCFE2EA).copy(alpha = 0.4f), Offset(q, a.y - 4f + 5f * (i % 3)), Offset(q + 0.6f, b.y - 6f * ((i * 2) % 3)), 0.8f) } }
            val m = (z0 + z1) / 2f; for (t in listOf(poligono(CamaraSala.p(x, y0, m - 0.04f), CamaraSala.p(x, y0, m + 0.04f), CamaraSala.p(x, y1, m + 0.04f), CamaraSala.p(x, y1, m - 0.04f)), ((y0 + y1) / 2f).let { y -> poligono(CamaraSala.p(x, y - 0.04f, z0), CamaraSala.p(x, y - 0.04f, z1), CamaraSala.p(x, y + 0.04f, z1), CamaraSala.p(x, y + 0.04f, z0)) })) drawPath(t, c(V3(x, y0, z0), ColorSala.TELA, CamaraSala.DERECHA))
        }
    }

    /** La nave de las salas que quedan: cerchas de hierro a la vista, sin cornisa ni pilastras. */
    private fun DrawScope.cerchas(v: VistaSala) = with(v) {
        for (i in 0..3) { val z = 16f - 3.4f * i; val y = r.techo - 0.3f; val color = c(V3(-2f, y, z), ColorSala.NAVE, CamaraSala.ATRAS)
            for ((a, g) in listOf(y to 0.16f, y - 0.9f to 0.13f)) drawPath(poligono(CamaraSala.p(-14f, a, z), CamaraSala.p(9f, a, z), CamaraSala.p(9f, a - g, z), CamaraSala.p(-14f, a - g, z)), color)
            var x = -13f; while (x < 8f) { val p0 = CamaraSala.p(x, y, z); val p1 = CamaraSala.p(x + 0.8f, y - 0.9f, z); val p2 = CamaraSala.p(x + 1.6f, y, z); drawLine(color, p0, p1, 0.1f * CamaraSala.k(V3(x, y, z))); drawLine(color, p1, p2, 0.1f * CamaraSala.k(V3(x, y, z))); x += 1.6f } }
    }

    /** La proyección: los redondeles, y encima el relieve de la pared, que se ve a través de la luz. */
    fun DrawScope.proyeccion(v: VistaSala) {
        if (v.tinta) { with(TintaSala) { bandas(v) }; relieve(v); return }
        // Al abrir, la luz de la sala aún lava lo que se proyecta.
        for (d in discos(v)) {
            val o = CamaraSala.p(V3(d.a, d.h, v.r.pared)); val u = radio(v.r, d); val m = mapa(v.r, d)
            // El borde blando del redondel, el resplandor que deja alrededor y su orilla de dos colores (la lente no los junta).
            v.derrame(this, o, u * 1.75f, u * 1.6f, lerp(d.tintas.cuerpo[1], d.tintas.agua, 0.45f), 0.34f * d.k)
            for ((w, a) in listOf(0.2f to 0.1f, 0.12f to 0.14f, 0.05f to 0.2f)) drawPath(redondel(v.r, d), lerp(NOCHE, d.tintas.agua, d.k).copy(alpha = a), style = Stroke(u * w))
            clipPath(redondel(v.r, d)) { with(LiquidosSala) { quieto(d.vidrio, d.tintas, redondel(v.r, d), m, u, d.k, NOCHE, d.agua) } }
            v.derrame(this, m(d.vidrio.cuerpo[0].x, d.vidrio.cuerpo[0].y), u * 0.85f, u * 0.85f, d.tintas.cuerpo[0], 0.24f * d.k)
        }
        if (v.abriendo > 0f) drawRect(ColorSala.DE_SALA.copy(alpha = 0.1f * v.abriendo), size = VistaSala.TODO)
        relieve(v)
    }

    /** Las pilastras, la cornisa y el doblez del techo: el canto de cada cosa, en sombra, y el lado que mira al proyector, un poco más claro. */
    fun DrawScope.relieve(v: VistaSala) = with(v) {
        val z = r.pared; val oscuro = if (tinta) ColorPsicodelia.NEGRO else NOCHE
        fun franja(x0: Float, x1: Float, y0: Float, y1: Float, a: Float, color: Color = oscuro) = drawPath(poligono(CamaraSala.p(x0, y0, z), CamaraSala.p(x1, y0, z), CamaraSala.p(x1, y1, z), CamaraSala.p(x0, y1, z)), color.copy(alpha = a))
        // El techo recibe la luz de refilón: se apaga conforme se dobla.
        val techo = poligono(CamaraSala.p(-14f, r.techo, z), CamaraSala.p(8f, r.techo, z), CamaraSala.p(8f, r.techo, 2f), CamaraSala.p(-14f, r.techo, 2f))
        drawPath(techo, oscuro.copy(alpha = if (tinta) 1f else 0.5f))
        if (otra) { if (!tinta) for (i in -3..2) franja(3.2f * i, 3.2f * i + 0.06f, r.pista, r.techo, 0.35f); return@with }
        if (tinta) return@with
        franja(r.fondo, 7f, r.techo - 0.16f, r.techo, 0.34f); franja(r.fondo, 7f, r.techo - 0.52f, r.techo - 0.42f, 0.4f); franja(r.fondo, 7f, r.techo - 0.42f, r.techo - 0.16f, 0.1f, Color(0xFFFFE0EE))
        for (x in PILASTRAS) { franja(x, x + 0.62f, r.pista, r.techo - 0.52f, 0.1f, Color(0xFFFFE0EE)); franja(x - 0.13f, x, r.pista, r.techo - 0.52f, 0.5f); franja(x + 0.62f, x + 0.7f, r.pista, r.techo - 0.52f, 0.2f) }
        // El rincón: donde se juntan las dos paredes.
        drawLine(oscuro.copy(alpha = 0.6f), CamaraSala.p(r.fondo, r.pista, z), CamaraSala.p(r.fondo, r.techo, z), 1.6f)
    }
    /** Lo que hay delante de la proyección, para que lo que se mueve no lo pise: la torre de altavoces, la cabeza del retroproyector y su brazo. */
    fun delante(v: VistaSala): Path = Path().apply { val r = v.r
        val t = V3(r.escX - 0.55f, r.tablado, r.pared - 0.75f); val p = CamaraSala.p(t); val k = CamaraSala.k(t); addRect(Rect(p.x - 0.48f * k, CamaraSala.p(V3(t.x, t.y + 1.95f, t.z)).y, p.x + 0.52f * k, 160f))
        addPath(MesaSala.silueta())
    }

    /** La luz de la salida, en la pared larga, justo por encima de la barandilla: una luz chica y tibia, sin letras. */
    fun DrawScope.salida(v: VistaSala) = with(v) {
        val z = r.pared - 0.05f; val x = if (otra) -4.6f else -2.75f; val y = if (otra) -0.9f else -0.12f; val q = CamaraSala.p(x + 0.3f, y + 0.1f, z); val color = if (tinta) ColorPsicodelia.BERMELLON else Color(0xFFFF9A5A)
        drawPath(poligono(CamaraSala.p(x, y, z), CamaraSala.p(x + 0.6f, y, z), CamaraSala.p(x + 0.6f, y + 0.2f, z), CamaraSala.p(x, y + 0.2f, z)), color); derrame(q, 22f, 13f, color, 0.55f)
    }
    private val PILASTRAS = listOf(-4.95f, -0.75f, 3.3f)

    /** La bola de espejos, que devuelve las luces: colgada del techo de la sala, con sus lunares en el techo, en las paredes y en el pilar. */
    fun DrawScope.bola(v: VistaSala) = with(v) {
        if (otra) return@with
        val w = V3(-3.7f, 3.35f, 6.4f); val o = CamaraSala.p(w); val u = 0.27f * CamaraSala.k(w)
        drawLine(c(w, ColorSala.APARATO, CamaraSala.ATRAS), Offset(o.x, 0f), o, 0.8f)
        if (tinta) { drawCircle(ColorPsicodelia.NEGRO, u * 1.15f, o); drawCircle(ColorPsicodelia.PAPEL, u, o); drawCircle(TintaPsicodelia.VIOLETA, u * 0.8f, o + Offset(-0.2f * u, 0.12f * u)); return@with }
        drawCircle(Brush.radialGradient(0f to Color(0xFFEBD2DE), 0.35f to Color(0xFF9A7A9E), 1f to Color(0xFF2A2246), center = o + Offset(0.42f * u, -0.1f * u), radius = 1.5f * u), u, o)
        for ((x, y, color) in listOf(Triple(0.45f, -0.1f, Color.White), Triple(-0.5f, 0.2f, ColorSala.FOCO_FRIO), Triple(0.1f, 0.5f, ColorSala.FOCO_CALIDO), Triple(0f, -0.5f, Color(0xFFFFB0DC)))) drawCircle(color.copy(alpha = 0.9f), u * 0.14f, o + Offset(x * u, y * u))
        derrame(o, u * 2.6f, u * 2.6f, Color(0xFFFFB0DC), 0.3f * fPared)
        val az = m.azar("lunares"); for (i in 0..15) { val g = 6.28f * i / 16f + az.entre(-0.15f, 0.15f); val d = az.entre(26f, 92f); val q = o + Offset(d * cos(g), 0.8f * d * sin(g)); if (q.x < 44f && q.y < 62f || q.y > 122f || q.x > 172f) continue; suma(q, 2.6f + 0.02f * d, 1.5f + 0.012f * d, if (i % 3 == 0) ColorSala.FOCO_FRIO else Color(0xFFFFC6E4), 0.5f * fPared) }
    }
    private fun DrawScope.suma(q: Offset, rx: Float, ry: Float, color: Color, a: Float) = with(PiezasSalaPsicodelia) { suma(q, rx, ry, color, a) }

    /** Los haces por el aire de la sala, con su bruma: del espejo de la cabeza a la pared, y los de los focos al escenario. */
    fun DrawScope.haces(v: VistaSala) {
        if (v.tinta) return
        val bruma = 0.62f + (if (v.humo) 0.3f else 0f) - 0.2f * v.abriendo
        for ((i, d) in discos(v).withIndex().reversed()) {
            val propio = d.vidrio === v.liquido.mesa; val de = if (propio) CamaraSala.p(VistaSala.PROY.x, VistaSala.CABEZA, VistaSala.PROY.z) else Offset(430f, 150f)
            for ((s, a) in listOf(1f to 0.3f, 0.66f to 0.2f, 0.34f to 0.22f)) haz(de, (0 until 72).map { val g = (2.0 * PI * it / 72).toFloat(); mapa(v.r, d)(s * cos(g), s * sin(g)) }, if (propio) lerp(ColorSala.PLATINA, d.tintas.cuerpo[0], 0.45f) else d.tintas.cuerpo[0], a * bruma * v.liquido.fuerza * (if (i == 0) 0.8f else 1f))
        }
        if (v.fEscena > 0.1f) for ((x, zz, color, hx) in listOf(Cuatro(v.r.fondo + 1f, v.r.escZ - 0.8f, ColorSala.FOCO_FRIO, v.r.fondo + 2.1f), Cuatro(v.r.escX + 0.9f, v.r.escZ - 1f, ColorSala.FOCO_CALIDO, v.r.fondo + 2.9f))) {
            val de = CamaraSala.p(x, v.r.techo - 0.5f, zz); val y = v.r.tablado; val z = (v.r.escZ + v.r.pared) / 2f
            val pie = (0 until 24).map { val g = (2.0 * PI * it / 24).toFloat(); CamaraSala.p(hx + 1.25f * cos(g), y, z + 1f * sin(g)) }
            for (s in listOf(1f, 0.72f, 0.46f)) haz(de, pie.map { val o = pie.reduce { a, b -> a + b } / 24f; o + (it - o) * s }, color, 0.2f * bruma * v.fEscena)
        }
    }
    private class Cuatro(val x: Float, val z: Float, val c: Color, val h: Float) { operator fun component1() = x
    operator fun component2() = z; operator fun component3() = c; operator fun component4() = h }

    /** Un haz: del punto [de] a la mancha de luz de esa [orilla], más denso junto a la luz. */
    private fun DrawScope.haz(de: Offset, orilla: List<Offset>, color: Color, alfa: Float) {
        val m = orilla.reduce { a, b -> a + b } / orilla.size.toFloat(); val rumbo = atan2(m.y - de.y, m.x - de.x); val n = orilla.size
        fun giro(q: Offset): Float { var g = atan2(q.y - de.y, q.x - de.x) - rumbo; while (g > PI) g -= (2.0 * PI).toFloat(); while (g < -PI) g += (2.0 * PI).toFloat(); return g }
        val a = orilla.indices.minBy { giro(orilla[it]) }; val b = orilla.indices.maxBy { giro(orilla[it]) }
        // De una tangente a la otra por el lado de allá de la mancha.
        val ida = ArrayList<Offset>().apply { var i = a; while (i != b) { add(orilla[i]); i = (i + 1) % n }; add(orilla[b]) }; val vuelta = ArrayList<Offset>().apply { var i = a; while (i != b) { add(orilla[i]); i = (i + n - 1) % n }; add(orilla[b]) }
        fun lejos(l: List<Offset>) = l.sumOf { (it - de).getDistance().toDouble() } / l.size
        val forma = poligono(listOf(de) + (if (lejos(ida) > lejos(vuelta)) ida else vuelta)); val largo = (m - de).getDistance() * 1.3f
        drawPath(forma, Brush.radialGradient(0f to color.copy(alpha = alfa.coerceIn(0f, 1f)), 0.3f to color.copy(alpha = (0.45f * alfa).coerceIn(0f, 1f)), 0.7f to color.copy(alpha = (0.14f * alfa).coerceIn(0f, 1f)), 1f to color.copy(alpha = 0f), center = de, radius = largo), blendMode = BlendMode.Plus)
    }
}
private fun VistaSala.derrame(d: DrawScope, q: Offset, rx: Float, ry: Float, color: Color, alfa: Float) { d.derrame(q, rx, ry, color, alfa) }
