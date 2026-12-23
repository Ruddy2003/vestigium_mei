package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Clima

/**
 * La caja de la sala. La de la calle Sutter es **un salón viejo con adorno**: pilastras acanaladas con su capitel, una cornisa con
 * dentellones y su filo dorado, casetones en el techo, un zócalo de madera **[Diseño propio]**. Las que quedan después son naves: chapa, cerchas y nada más.
 * Todo ello, casi a oscuras: se ve por lo que le llega de las luces.
 */
internal object RecintoSalaDibujo {
    fun DrawScope.caja(v: VistaSala) = with(v) {
        val x1 = 9f; val techoY = r.techo; val z = r.pared; val muro = if (otra) ColorSala.NAVE else ColorSala.PARED
        drawRect(c(V3(0f, techoY, 6f), ColorSala.TECHO, CamaraSala.ABAJO), size = VistaSala.TODO)
        cara(listOf(V3(r.fondo, techoY, 1.5f), V3(x1, techoY, 1.5f), V3(x1, techoY, z), V3(r.fondo, techoY, z)), if (otra) ColorSala.NAVE else ColorSala.TECHO, CamaraSala.ABAJO, V3(-2f, techoY, 4f), V3(-2f, techoY, z))
        cara(listOf(V3(r.fondo, r.pista, 2f), V3(r.fondo, r.pista, z), V3(r.fondo, techoY, z), V3(r.fondo, techoY, 2f)), muro, CamaraSala.DERECHA, V3(r.fondo, techoY, r.escZ), V3(r.fondo, r.tablado, r.escZ))
        cara(listOf(V3(r.fondo, r.pista, z), V3(x1, r.pista, z), V3(x1, techoY, z), V3(r.fondo, techoY, z)), muro, CamaraSala.ATRAS, V3(-3f, techoY, z), V3(-3f, r.pista, z))
        if (otra) nave(v) else salon(v)
        ventana(v); puerta(v)
    }

    // ---------------------------------------------------------------- El salón de la calle Sutter

    private fun DrawScope.salon(v: VistaSala) = with(v) {
        val techoY = r.techo; val z = r.pared - 0.01f; val y1 = techoY - ParedSala.CORNISA
        // Los casetones del techo: vigas a lo largo y a lo ancho.
        for (i in 0..5) caja(V3(-1f, techoY - 0.24f, z - 0.9f - 2.1f * i), 20f, 0.24f, 0.26f, ColorSala.TECHO)
        for (i in -2..1) { val x = 4f * i - 1f; cara(listOf(V3(x, techoY - 0.24f, 3f), V3(x + 0.26f, techoY - 0.24f, 3f), V3(x + 0.26f, techoY - 0.24f, z), V3(x, techoY - 0.24f, z)), ColorSala.TECHO, CamaraSala.ABAJO) }
        fun franja(x0: Float, x1: Float, y0: Float, y1: Float, color: Color, n: V3 = CamaraSala.ATRAS) = cara(listOf(V3(x0, y0, z), V3(x1, y0, z), V3(x1, y1, z), V3(x0, y1, z)), color, n, V3(x0, y0, z), V3(x1, y0, z))
        // El zócalo de madera, los paños entre pilastras, las pilastras y la cornisa.
        franja(r.fondo, 9f, r.pista, r.pista + 1.25f, ColorSala.ZOCALO); franja(r.fondo, 9f, r.pista + 1.2f, r.pista + 1.3f, ColorSala.DORADO)
        for ((i, x) in ParedSala.PILASTRAS.withIndex()) {
            val w = ParedSala.ANCHO_PILASTRA; if (i > 0) { val a = ParedSala.PILASTRAS[i - 1] + w + 0.4f; val b = x - 0.4f; val p = poligono(CamaraSala.p(a, r.pista + 1.6f, z), CamaraSala.p(b, r.pista + 1.6f, z), CamaraSala.p(b, y1 - 0.4f, z), CamaraSala.p(a, y1 - 0.4f, z)); drawPath(p, lerp(c(V3(a, 0f, z), ColorSala.PARED, CamaraSala.ATRAS), Color.Black, 0.35f), style = Stroke(0.9f)) }
            franja(x, x + w, r.pista, y1, lerp(ColorSala.PARED, ColorSala.DORADO, 0.18f)); franja(x - 0.14f, x, r.pista, y1, lerp(ColorSala.PARED, Color.Black, 0.6f))
            for (j in 1..2) franja(x + 0.26f * j - 0.03f, x + 0.26f * j + 0.03f, r.pista + 1.3f, y1 - 0.5f, lerp(ColorSala.PARED, Color.Black, 0.5f))
            franja(x - 0.08f, x + w + 0.08f, y1 - 0.44f, y1 - 0.36f, ColorSala.DORADO); franja(x - 0.12f, x + w + 0.12f, y1 - 0.14f, y1, ColorSala.DORADO)
        }
        franja(r.fondo, 9f, y1, techoY - 0.2f, lerp(ColorSala.PARED, ColorSala.DORADO, 0.12f)); franja(r.fondo, 9f, y1, y1 + 0.13f, lerp(ColorSala.PARED, Color.Black, 0.5f)); franja(r.fondo, 9f, techoY - 0.24f, techoY - 0.14f, ColorSala.DORADO)
        var x = r.fondo + 0.2f; while (x < 8f) { franja(x, x + 0.2f, y1 + 0.2f, y1 + 0.38f, lerp(ColorSala.PARED, ColorSala.DORADO, 0.4f)); x += 0.42f }
        // La cornisa sigue por la pared del escenario.
        val xf = r.fondo + 0.01f; fun lado(z0: Float, z1: Float, a: Float, b: Float, color: Color) = cara(listOf(V3(xf, a, z0), V3(xf, a, z1), V3(xf, b, z1), V3(xf, b, z0)), color, CamaraSala.DERECHA)
        lado(4f, z, y1, y1 + 0.13f, lerp(ColorSala.PARED, Color.Black, 0.5f)); lado(4f, z, y1 + 0.13f, techoY - 0.24f, lerp(ColorSala.PARED, ColorSala.DORADO, 0.12f)); lado(4f, z, techoY - 0.24f, techoY - 0.14f, ColorSala.DORADO)
        drawLine(lerp(c(V3(r.fondo, 1f, z), ColorSala.PARED, CamaraSala.ATRAS), Color.Black, 0.55f), CamaraSala.p(r.fondo, r.pista, z), CamaraSala.p(r.fondo, techoY, z), 1.4f)
    }

    // ---------------------------------------------------------------- Las salas que quedan

    /** Cerchas de hierro a la vista, chapa en las paredes, un par de tubos. */
    private fun DrawScope.nave(v: VistaSala) = with(v) {
        val z = r.pared - 0.01f
        var x = r.fondo + 1.6f; while (x < 9f) { val q = c(V3(x, 1f, z), ColorSala.NAVE, CamaraSala.ATRAS); drawPath(poligono(CamaraSala.p(x, r.pista, z), CamaraSala.p(x + 0.1f, r.pista, z), CamaraSala.p(x + 0.1f, r.techo, z), CamaraSala.p(x, r.techo, z)), lerp(q, Color.Black, 0.45f)); x += 1.55f }
        for (i in 0..5) { val zz = r.pared - 1f - 3.6f * i; val y = r.techo - 0.2f; val w = V3(-3f, y, zz); val color = lerp(c(w, ColorSala.NAVE, CamaraSala.ATRAS), c(w, ColorSala.NAVE, CamaraSala.ABAJO), 0.5f)
            for ((a, g) in listOf(y to 0.18f, y - 1.05f to 0.15f)) drawPath(poligono(CamaraSala.p(-16f, a, zz), CamaraSala.p(10f, a, zz), CamaraSala.p(10f, a - g, zz), CamaraSala.p(-16f, a - g, zz)), color)
            var q = -16f; while (q < 9f) { val p0 = CamaraSala.p(q, y, zz); val p1 = CamaraSala.p(q + 0.9f, y - 1.05f, zz); val p2 = CamaraSala.p(q + 1.8f, y, zz); val g = 0.09f * CamaraSala.k(V3(q, y, zz)); drawLine(color, p0, p1, g); drawLine(color, p1, p2, g); q += 1.8f } }
        drawLine(lerp(c(V3(r.fondo, 1f, z), ColorSala.NAVE, CamaraSala.ATRAS), Color.Black, 0.5f), CamaraSala.p(r.fondo, r.pista, z), CamaraSala.p(r.fondo, r.techo, z), 1.4f)
    }

    // ---------------------------------------------------------------- La ventana y la salida

    /**
     * La ventana alta del rincón: lo único de fuera que se ve. De noche está **oscura**, con el resplandor de un farol abajo; las tardes largas,
     * a las ocho, aún le queda azul; con niebla, el farol se le abre por todo el vidrio; con lluvia, chorrea.
     */
    private fun DrawScope.ventana(v: VistaSala) = with(v) {
        val x = r.fondo + 0.03f; val z0 = if (otra) 18.6f else 11.7f; val z1 = if (otra) 20.8f else 13.5f; val y0 = if (otra) 1.6f else 0.9f; val y1 = if (otra) 4.6f else 3.3f; val g = 0.14f
        fun q(z: Float, y: Float) = CamaraSala.p(x, y, z)
        fun rect(a: Float, b: Float, c: Float, d: Float) = poligono(q(a, c), q(b, c), q(b, d), q(a, d))
        val madera = lerp(ColorSala.BARNIZ, ColorSala.NAVE, if (otra) 0.8f else 0.2f); val marco = if (tinta) TintaPsicodelia.VIOLETA else c(V3(x, y0, z0), madera, CamaraSala.DERECHA)
        drawPath(rect(z0 - g, z1 + g, y0 - g, y1 + g), marco)
        val hueco = rect(z0, z1, y0, y1); val dia = (1f - m.luces().noche).coerceIn(0f, 1f); val a = q(z0, y1); val b = q(z1, y0)
        val farol = Color(0xFF8FA98C); val noche = Color(0xFF0D1018); val niebla = clima == Clima.NIEBLA
        if (tinta) { drawPath(hueco, ColorPsicodelia.NEGRO); clipPath(hueco) { drawCircle(ColorPsicodelia.ULTRAMAR, 10f, q(z1, y0)) } }
        else { val alto = lerp(noche, Color(0xFF3C4F78), dia); val bajo = lerp(lerp(noche, farol, if (niebla) 0.42f else if (lluvia) 0.26f else 0.16f), Color(0xFF6E6A84), dia)
            drawPath(hueco, Brush.verticalGradient(listOf(if (niebla) lerp(alto, farol, 0.26f) else alto, bajo), startY = a.y, endY = b.y))
            clipPath(hueco) { derrame(Offset(b.x - 3f, b.y - 4f), if (niebla) 26f else 12f, if (niebla) 22f else 10f, Color(0xFFB6D0A8), if (niebla) 0.42f else 0.4f)
                if (lluvia) for (i in 0..6) { val px = a.x + (b.x - a.x) * (i + 0.4f) / 7f; drawLine(Color(0xFFC8D8D4).copy(alpha = 0.3f), Offset(px, a.y - 4f + 5f * (i % 3)), Offset(px + 0.5f, b.y - 6f * ((i * 2) % 3)), 0.7f) } } }
        val mz = (z0 + z1) / 2f; for (t in listOf(rect(mz - 0.05f, mz + 0.05f, y0, y1), rect(z0, z1, (y0 + y1) / 2f - 0.05f, (y0 + y1) / 2f + 0.05f))) drawPath(t, lerp(marco, Color.Black, 0.2f))
    }

    /** La salida: una puerta de dos hojas, pequeña y abajo, con su lámpara encima. Es lo que da la medida de la pared. */
    private fun DrawScope.puerta(v: VistaSala) = with(v) {
        val z = r.pared - 0.03f; val x = r.puerta; val y = r.pista; val alto = 2.15f; val color = if (otra) ColorSala.NAVE else ColorSala.BARNIZ
        fun q(a: Float, b: Float) = CamaraSala.p(x + a, y + b, z)
        drawPath(poligono(q(-0.13f, 0f), q(1.23f, 0f), q(1.23f, alto + 0.14f), q(-0.13f, alto + 0.14f)), c(V3(x, y + 1f, z), if (otra) ColorSala.NAVE else ColorSala.DORADO, CamaraSala.ATRAS))
        drawPath(poligono(q(0f, 0f), q(1.1f, 0f), q(1.1f, alto), q(0f, alto)), if (tinta) ColorPsicodelia.NEGRO else lerp(c(V3(x, y + 1f, z), color, CamaraSala.ATRAS), Color.Black, 0.3f)); drawLine(if (tinta) TintaPsicodelia.VIOLETA else VistaSala.SOMBRA, q(0.55f, 0f), q(0.55f, alto), 0.7f)
        val luz = if (tinta) ColorPsicodelia.BERMELLON else Color(0xFFFFB06A); val o = q(0.55f, alto + 0.34f); drawLine(luz, o - Offset(2.6f, 0f), o + Offset(2.6f, 0.2f), 2.6f, StrokeCap.Round)
        derrame(o + Offset(0f, 3f), 15f, 17f, Color(0xFFFF9A5A), 0.6f)
    }
}
