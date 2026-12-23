package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Lo que hay abajo, al otro lado del vacío: **el escenario**, en su rincón, visto desde arriba (su piso, las tapas de los altavoces, los
 * parches de la batería), con sus dos focos y nadie tocando (entre una pieza y la siguiente), y **la pista**, de la que solo se ve la luz
 * que sube: la de la pared en el suelo encerado y la del aire tibio de tanta gente. Personas, ninguna.
 */
internal object EscenarioSala {
    private val ATRAS = CamaraSala.ATRAS
    const val ALTO_TORRE = 1.95f
    fun torreDeLaDerecha(r: RecintoSala): V3 = V3(r.escX - 0.6f, r.tablado, r.pared - 0.8f)

    /** El charco de luz de un foco en el piso: a la fracción [t] del ancho del escenario, de [radio] metros. */
    fun centro(r: RecintoSala, t: Float) = V3(r.escX + (r.fondo - r.escX) * t, r.tablado + 0.01f, r.escZ + 0.52f * (r.pared - r.escZ))
    fun charco(r: RecintoSala, t: Float, radio: Float): List<Offset> { val o = centro(r, t); val k = if (r.otra) 1.25f else 1f
        return (0 until 28).map { val g = (2.0 * PI * it / 28).toFloat(); CamaraSala.p(o.x + k * radio * cos(g), o.y, o.z + k * radio * 0.95f * sin(g)) } }

    fun DrawScope.escenario(v: VistaSala) = with(v) {
        val y = r.tablado; val m = r.pared - 0.02f; val piso = poligono(listOf(V3(r.fondo, y, r.escZ), V3(r.escX, y, r.escZ), V3(r.escX, y, m), V3(r.fondo, y, m)).map { CamaraSala.p(it) })
        cara(listOf(V3(r.escX, r.pista, r.escZ), V3(r.escX, r.pista, m), V3(r.escX, y, m), V3(r.escX, y, r.escZ)), ColorSala.ZOCALO, CamaraSala.DERECHA)
        cara(listOf(V3(r.fondo, r.pista, r.escZ), V3(r.escX, r.pista, r.escZ), V3(r.escX, y, r.escZ), V3(r.fondo, y, r.escZ)), ColorSala.ZOCALO, ATRAS)
        cara(listOf(V3(r.fondo, y, r.escZ), V3(r.escX, y, r.escZ), V3(r.escX, y, m), V3(r.fondo, y, m)), ColorSala.BARNIZ, CamaraSala.ARRIBA, V3(r.fondo + 0.5f, y, r.escZ + 2f), V3(r.escX, y, r.escZ + 2f))
        clipPath(piso) {
            var z = r.escZ + 0.35f; while (z < m) { drawLine(VistaSala.SOMBRA.copy(alpha = if (tinta) 0f else 0.35f), CamaraSala.p(r.fondo, y, z), CamaraSala.p(r.escX, y, z), 0.5f); z += 0.42f }
            // La alfombra de la batería y los dos charcos de luz.
            val ax = (r.fondo + r.escX) / 2f; val az = r.pared - 2f; fun a(x: Float, z: Float, k: Float = 1f) = CamaraSala.p(ax + x * k, y, az + z * k)
            drawPath(poligono(a(-1.5f, -1.2f), a(1.5f, -1.2f), a(1.5f, 1f), a(-1.5f, 1f)), c(V3(ax, y, az), ColorSala.GRANATE, CamaraSala.ARRIBA)); drawPath(poligono(a(-1.5f, -1.2f, 0.84f), a(1.5f, -1.2f, 0.84f), a(1.5f, 1f, 0.84f), a(-1.5f, 1f, 0.84f)), c(V3(ax, y, az), ColorSala.BUFANDA, CamaraSala.ARRIBA), style = Stroke(0.7f))
            if (!tinta) for ((t, color) in listOf(0.62f to ColorSala.FOCO_FRIO, 0.36f to ColorSala.FOCO_CALIDO)) for ((k, alfa) in listOf(1.5f to 0.1f, 1.25f to 0.16f, 1f to 0.24f)) drawPath(poligono(charco(r, t, 1.25f * k)), color.copy(alpha = (if (otra) 1.5f else 1f) * alfa * fEscena), blendMode = BlendMode.Plus)
        }
        // El canto del escenario, que pesca la luz de la pista.
        drawLine(c(V3(r.escX - 2f, y, r.escZ), ColorSala.DORADO, CamaraSala.ARRIBA), CamaraSala.p(r.fondo, y, r.escZ), CamaraSala.p(r.escX, y, r.escZ), 1f); drawLine(c(V3(r.escX, y, m - 1f), ColorSala.DORADO, CamaraSala.DERECHA), CamaraSala.p(r.escX, y, r.escZ), CamaraSala.p(r.escX, y, m), 0.9f)
        val x0 = r.fondo; val zf = r.pared
        focos(v)
        torre(v, V3(x0 + 0.85f, y, zf - 1.5f), 20f, 3); amplificador(v, V3(x0 + 2f, y, zf - 0.75f), 12f); amplificador(v, V3(r.escX - 1.75f, y, zf - 0.7f), -4f)
        torre(v, torreDeLaDerecha(r), -6f, 3)
        bateria(v, V3((x0 + r.escX) / 2f, y, zf - 1.7f))
        organo(v, V3(x0 + 1.25f, y, r.escZ + 1.5f))
        for ((x, z) in listOf(x0 + 2.6f to r.escZ + 1.1f, r.escX - 1.3f to r.escZ + 1.3f)) micro(v, V3(x, y, z))
        guitarra(v, V3(r.escX - 1.55f, y, zf - 1.5f))
        with(DiasSala) { enElEscenario(v) }
        for ((x, z, dz) in listOf(Triple(x0 + 3.1f, r.escZ + 0.3f, 0.3f), Triple(r.escX - 1.1f, r.escZ + 0.35f, 0.3f))) caja(V3(x, y, z), 0.62f, 0.3f, dz, ColorSala.APARATO, 0f, ColorSala.TELA)
    }

    /** Los dos focos, colgados del techo con su visera. */
    private fun DrawScope.focos(v: VistaSala) = with(v) {
        for ((w, color, hacia) in listOf(Triple(VistaSala.focoFrio(r), ColorSala.FOCO_FRIO, 1f), Triple(VistaSala.focoCalido(r), ColorSala.FOCO_CALIDO, -1f))) { val o = CamaraSala.p(w); val k = CamaraSala.k(w); val metal = c(w, ColorSala.APARATO, ATRAS)
            drawLine(metal, Offset(o.x - 0.1f * hacia * k, CamaraSala.p(w.x, r.techo, w.z).y), o, 1f); val u = 0.2f * k
            drawPath(poligono(o + Offset(-0.9f * u - hacia * u, -1.5f * u), o + Offset(0.9f * u - hacia * u, -1.5f * u), o + Offset(1.1f * u, 0.5f * u), o + Offset(-1.1f * u, 0.5f * u)), metal)
            if (tinta) drawOval(ColorPsicodelia.PAPEL, o + Offset(-u, 0f), Size(2f * u, 0.9f * u)) else { drawOval(lerp(metal, lerp(color, Color.White, 0.6f), fEscena), o + Offset(-u, 0f), Size(2f * u, 0.9f * u)); derrame(o + Offset(0f, 0.5f * u), (if (humo) 5.6f else 4.2f) * u, (if (humo) 4.6f else 3.4f) * u, color, 0.75f * fEscena) } }
    }

    private fun DrawScope.torre(v: VistaSala, c: V3, giro: Float, cuantas: Int) = with(v) {
        for (i in 0 until cuantas) { val q = c + V3(0f, 0.65f * i, 0f); caja(q, 0.86f, 0.63f, 0.5f, ColorSala.APARATO, giro, lerp(ColorSala.APARATO, ColorSala.TELA, 0.5f))
            val g = Math.toRadians(giro.toDouble()); val s = sin(g).toFloat(); val co = cos(g).toFloat(); val f = q + V3(0.26f * s, 0f, -0.26f * co); fun e(a: Float, b: Float) = V3(f.x + a * co, f.y + b, f.z + a * s)
            cara(listOf(e(-0.37f, 0.06f), e(0.37f, 0.06f), e(0.37f, 0.57f), e(-0.37f, 0.57f)), ColorSala.TELA, V3(s, 0f, -co)) }
    }

    private fun DrawScope.amplificador(v: VistaSala, c: V3, giro: Float) = with(v) {
        torre(v, c, giro, 1); caja(c + V3(0f, 0.65f, 0f), 0.8f, 0.28f, 0.34f, ColorSala.TELA, giro)
        val q = CamaraSala.p(c + V3(0.24f, 0.8f, -0.2f)); val lejos = if (otra) 1.35f else 1f; drawCircle(if (tinta) ColorPsicodelia.BERMELLON else lerp(ColorSala.PILOTO, Color.White, if (otra) 0.25f else 0f), 0.8f * lejos, q); derrame(q, 3.6f * lejos * lejos, 3.6f * lejos * lejos, ColorSala.PILOTO, 0.6f * lejos)
    }

    /** La batería, en su tarima, desde arriba: de cada tambor se ve el parche. */
    private fun DrawScope.bateria(v: VistaSala, c: V3) = with(v) {
        caja(c, 2.1f, 0.32f, 1.7f, ColorSala.ZOCALO, 4f, ColorSala.BARNIZ)
        val y = c.y + 0.32f; val k = CamaraSala.k(V3(c.x, y, c.z - 0.4f))
        redondo(V3(c.x + 0.62f, y, c.z + 0.1f), 0.24f, 0.42f, ColorSala.GRANATE, ColorSala.PARCHE); redondo(V3(c.x - 0.62f, y + 0.3f, c.z + 0.05f), 0.2f, 0.18f, ColorSala.METAL, ColorSala.PARCHE)
        val bombo = CamaraSala.p(c.x, y + 0.31f, c.z - 0.5f); redondo(V3(c.x, y, c.z - 0.2f), 0.3f, 0.52f, ColorSala.GRANATE); drawOval(c(V3(c.x, y + 0.3f, c.z), ColorSala.METAL, ATRAS), bombo + Offset(-0.34f * k, -0.34f * k), Size(0.68f * k, 0.68f * k)); drawOval(c(V3(c.x, y + 0.3f, c.z - 0.5f), ColorSala.PARCHE, ATRAS), bombo + Offset(-0.28f * k, -0.28f * k), Size(0.56f * k, 0.56f * k))
        for (dx in listOf(-0.24f, 0.24f)) redondo(V3(c.x + dx, y + 0.62f, c.z - 0.12f), 0.19f, 0.2f, ColorSala.GRANATE, ColorSala.PARCHE)
        for ((dx, h, dz) in listOf(Triple(-0.95f, 1.15f, 0.25f), Triple(0.85f, 1.25f, 0.3f))) { val q = V3(c.x + dx, y + h, c.z + dz); val p = CamaraSala.p(q)
            drawLine(c(q, ColorSala.METAL, ATRAS), p, CamaraSala.p(q.x, y, q.z), 0.6f); drawPath(rueda(q, 0.3f, 16), c(q, ColorSala.PLATILLO, CamaraSala.ARRIBA)) }
    }

    /** El órgano de transistores, con su teclado, sobre las patas cruzadas. */
    private fun DrawScope.organo(v: VistaSala, c: V3) = with(v) {
        val m = c(c + V3(0f, 0.4f, 0f), ColorSala.METAL, ATRAS); fun q(x: Float, y: Float) = CamaraSala.p(c + V3(x, y, 0f))
        for ((a, b) in listOf(-0.42f to 0.15f, -0.15f to 0.42f)) { drawLine(m, q(a, 0f), q(b, 0.74f), 0.9f); drawLine(m, q(b, 0f), q(a, 0.74f), 0.9f) }
        caja(c + V3(0f, 0.74f, 0f), 1.15f, 0.16f, 0.55f, ColorSala.GRANATE, 26f, ColorSala.GRANATE); caja(c + V3(0.05f, 0.9f, -0.12f), 1f, 0.02f, 0.2f, ColorSala.PARCHE, 26f)
    }

    private fun DrawScope.micro(v: VistaSala, c: V3) = with(v) {
        val m = c(c + V3(0f, 1f, 0f), ColorSala.METAL, V3(-0.5f, 0.6f, -0.6f)); val a = CamaraSala.p(c + V3(0f, 1.3f, 0f)); val b = CamaraSala.p(c + V3(0.32f, 1.52f, -0.15f))
        drawPath(rueda(c + V3(0f, 0.02f, 0f), 0.18f, 12), c(c, ColorSala.METAL, CamaraSala.ARRIBA)); drawLine(m, CamaraSala.p(c), a, 0.7f); drawLine(m, CamaraSala.p(c + V3(-0.12f, 1.22f, 0.05f)), b, 0.7f); drawCircle(m, 1.1f, b)
    }

    /** Una guitarra en su pie, apoyada entre pieza y pieza. */
    private fun DrawScope.guitarra(v: VistaSala, c: V3) = with(v) {
        val k = CamaraSala.k(c); val o = CamaraSala.p(c + V3(0f, 0.34f, 0f)); val color = c(c + V3(0f, 0.4f, 0f), ColorSala.NARANJA, V3(0f, 0.5f, -0.8f))
        drawLine(c(c + V3(0f, 0.8f, 0f), ColorSala.MADERA, ATRAS), o, o + Offset(0.12f * k, -0.72f * k), 1.1f, StrokeCap.Round)
        drawOval(color, o + Offset(-0.2f * k, -0.1f * k), Size(0.4f * k, 0.4f * k)); drawOval(color, o + Offset(-0.13f * k, -0.28f * k), Size(0.3f * k, 0.3f * k))
    }

    // ---------------------------------------------------------------- La pista

    /** El suelo de baile, encerado: la pared se mira en él. */
    fun DrawScope.pista(v: VistaSala) = with(v) {
        val y = r.pista; val suelo = listOf(V3(r.fondo, y, r.borde), V3(9f, y, r.borde), V3(9f, y, r.pared), V3(r.escX, y, r.pared), V3(r.escX, y, r.escZ), V3(r.fondo, y, r.escZ))
        // Solo hasta donde se ve: lo de más abajo lo tapan la galería y la mesa.
        clipRect(0f, 0f, VistaSala.TODO.width, 256f) { cara(suelo, ColorSala.BARNIZ, CamaraSala.ARRIBA, V3(-3f, y, r.pared), V3(-3f, y, r.borde + 1f)) }
        if (tinta) return@with
        // Cada redondel se mira en la cera: su reflejo, estirado hacia nosotros, con las masas de color que lleva.
        clipPath(poligono(suelo.map { CamaraSala.p(it) })) { for (d in discos) { val mapa = ParedSala.mapa(r, d)
            for ((gotas, color) in listOf(d.vidrio.cuerpo to d.tintas.cuerpo[0], d.vidrio.otra to d.tintas.otra[0], d.vidrio.ascua to d.tintas.ascua[0])) for (g in gotas.sortedByDescending { it.r }.take(2)) { val o = mapa(g.x, g.y); val pie = CamaraSala.p(d.a + d.r * g.x, y, r.pared).y; val rx = 1.5f * g.r * ParedSala.radio(r, d); derrame(Offset(o.x, pie + 26f), rx, 38f, color, 0.32f * d.k * (0.3f + 0.7f * gente)) }
            val q = CamaraSala.p(d.a, y, r.pared - 1.5f); derrame(q, 0.9f * d.r * CamaraSala.k(V3(d.a, y, r.pared)), 24f, d.tintas.cuerpo[1], 0.4f * d.k * (0.3f + 0.7f * gente)); if (!humo) derrame(q + Offset(0f, 30f), 90f, 40f, d.tintas.cuerpo[1], 0.2f * d.k * gente) } }
    }

    /**
     * El aire de la sala, con el calor de la gente: una bruma tibia y magenta que sube de la pista, por delante de la pared y del pie
     * del escenario; más espesa cuanto más abajo. De 22 a 24 h, la mayor; a las ocho, apenas.
     */
    fun DrawScope.aire(v: VistaSala) = with(v) {
        if (tinta) return@with
        val f = (0.12f + 0.88f * gente) * fPared; val color = ColorSala.DE_LA_PISTA; val y0 = if (otra) 118f else 112f
        val az = m.azar("aire"); val hueco = poligono(listOf(Offset(CamaraSala.p(r.fondo, 0f, r.escZ).x, y0), Offset(384f, y0), Offset(384f, 218f), Offset(228f, 206f), Offset(206f, 254f), Offset(20f, 218f), Offset(20f, 150f)))
        drawPath(hueco, Brush.verticalGradient(0f to color.copy(alpha = 0f), 0.42f to color.copy(alpha = 0.15f * f), 0.7f to color.copy(alpha = 0.22f * f), 1f to lerp(color, ColorSala.PLATINA, 0.12f).copy(alpha = 0.36f * f), startY = y0, endY = 200f), blendMode = BlendMode.Plus)
        clipPath(hueco) {
            // Las noches de `humo` la bruma hace ese papel ([HacesSala.humareda]): bastan tres.
            val n = if (humo) 2 else 6; for (j in 0..n) { val i = 8f * j / n; derrame(Offset(44f + 40f * i + az.entre(-12f, 12f), 200f + (if (i > 3f) -3f * i else 3f * i) - az.entre(0f, 14f)), az.entre(34f, 54f), az.entre(14f, 24f), lerp(color, ColorSala.PLATINA, az.entre(0.05f, 0.4f)), 0.28f * f) }
        }
    }
}
