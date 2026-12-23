package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.curva
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Lo que el cuento cambia en la sala, contado con cosas (`PiezasDavid.kt`; los días, en `NochesDeSala.EN_LA_SALA`):
 *
 * - `sutter` (22 abr 1966), la primera noche: un rollo de carteles por pegar en la silla y uno solo, recién puesto, en la columna.
 * - `conoce_ellen` (18 jun 1966) y desde entonces: su pañuelo atado al brazo del aparato, su cajita de frascos, los colores en la tapa
 *   de la caja y el hule con todas sus manchas. Antes, la mesa es de otro: nada de eso.
 * - `luces_ellen` (25 ago 1966): «en la pared una mancha azul se traga a una roja».
 * - `ellen_luces` (3 dic 1966): él mueve las luces: las huellas de sus dedos, de colores, por el hule.
 * - `baile_krishna` (29 ene 1967): caléndulas en la barandilla y en el escenario, cojines, y en la silla unos platillos con su cordón y
 *   una sarta de campanillas. Sin imágenes.
 * - `sutter_ellen` (23 sep 1967) y desde entonces: la fila de frascos del lado de David ([MesaSala]).
 * - `cierra_sutter` (25 ene 1969), la última noche: los carteles, despegados, menos uno (el primero que hizo), con una flor; las sillas,
 *   plegadas contra la barandilla; el cable, enrollado en su caja, y flores por el suelo del escenario.
 */
internal object DiasSala {
    private val ATRAS = CamaraSala.ATRAS
    private val NARANJA_FLOR = Color(0xFFF28A2E)
    private val AMARILLO_FLOR = Color(0xFFF6C244)

    // ---------------------------------------------------------------- Los cantos (29 ene 1967)

    /** Una guirnalda de caléndulas entre dos puntos, colgando [cae] metros. */
    private fun DrawScope.guirnalda(v: VistaSala, a: V3, b: V3, cae: Float, n: Int, radio: Float) = with(v) {
        for (i in 0..n) { val t = i / n.toFloat(); val w = a + (b - a) * t + V3(0f, -cae * 4f * t * (1f - t), 0f); val o = CamaraSala.p(w); val u = radio * CamaraSala.k(w); val color = if (i % 3 == 1) AMARILLO_FLOR else NARANJA_FLOR
            drawCircle(if (tinta) ColorPsicodelia.BERMELLON else lerp(c(w, color, ATRAS), VistaSala.SOMBRA, 0.25f), u, o); drawCircle(if (tinta) ColorPsicodelia.PAPEL else c(w, color, V3(0.7f, 0.5f, -0.5f)), 0.6f * u, o + Offset(0.22f * u, -0.24f * u)) }
    }

    /** En la barandilla, por delante del pasamanos y por detrás de las prendas. */
    fun DrawScope.enLaBarandilla(v: VistaSala) = with(v) {
        if (dia != "baile_krishna") return@with
        val z = r.borde - 0.1f; val y = r.pasamanos - 0.02f; val xs = listOf(-3.05f, -2.36f, -1.67f, GaleriaSala.X_POSTE)
        for (i in 0 until xs.size - 1) guirnalda(v, V3(xs[i], y, z), V3(xs[i + 1], y, z), 0.17f, 17, 0.032f)
        guirnalda(v, V3(GaleriaSala.X_POSTE, y, z), V3(-0.1f, y, z), 0.17f, 21, 0.032f)
    }

    /** En el escenario: los cojines donde se sientan los que cantan, y las guirnaldas de su canto; la última noche, las flores que quedaron por el suelo. */
    fun DrawScope.enElEscenario(v: VistaSala) = with(v) {
        val y = r.tablado
        if (dia == "baile_krishna") {
            for ((i, t) in listOf(0.16f, 0.32f, 0.48f, 0.64f).withIndex()) { val w = V3(r.fondo + (r.escX - r.fondo) * t + 1.2f, y + 0.01f, r.escZ + 0.95f + 0.2f * (i % 2)); drawPath(rueda(w, 0.34f), c(w, ColorSala.GRANATE, V3(0f, 0.3f, -0.9f))); drawPath(rueda(w + V3(0f, 0.09f, 0f), 0.32f), c(w, if (i % 2 == 0) NARANJA_FLOR else AMARILLO_FLOR, CamaraSala.ARRIBA)) }
            val n = 4; for (i in 0 until n) { val x0 = r.fondo + 1f + (r.escX - r.fondo - 1f) * i / n; val x1 = r.fondo + 1f + (r.escX - r.fondo - 1f) * (i + 1) / n; guirnalda(v, V3(x0, y - 0.04f, r.escZ - 0.02f), V3(x1, y - 0.04f, r.escZ - 0.02f), 0.24f, 11, 0.085f) }
        }
        if (dia == "cierra_sutter") { val az = m.azar("flores"); for (i in 0..13) { val w = V3(az.entre(r.fondo + 1.4f, r.escX - 0.3f), y + 0.03f, az.entre(r.escZ + 0.2f, r.escZ + 1.7f)); val o = CamaraSala.p(w)
            drawLine(c(w, ColorSala.OLIVA, CamaraSala.ARRIBA), o, o + Offset(az.entre(-3f, 3f), az.entre(-0.6f, 1.2f)), 0.6f); drawCircle(c(w, listOf(ColorSala.PARCHE, ColorSala.ROJO, AMARILLO_FLOR)[i % 3], CamaraSala.ARRIBA), 1.1f, o) } }
    }

    /** En el asiento de la silla, en vez de la pandereta: dos platillos chicos unidos por un cordón y una sarta de campanillas. [w], el medio del asiento. */
    fun DrawScope.platillos(v: VistaSala, w: V3) = with(v) {
        val a = w + V3(-0.07f, 0.02f, 0.03f); val b = w + V3(0.09f, 0.02f, -0.05f); val cordon = c(w, ColorSala.GRANATE, CamaraSala.ARRIBA); val k = CamaraSala.k(w)
        drawPath(curva(listOf(CamaraSala.p(a), CamaraSala.p(w + V3(-0.03f, 0f, -0.16f)), CamaraSala.p(w + V3(0.05f, 0f, -0.17f)), CamaraSala.p(b))), cordon, style = Stroke(1.3f, cap = StrokeCap.Round))
        for (q in listOf(a, b)) { val o = CamaraSala.p(q); drawPath(rueda(q + V3(0f, -0.012f, 0f), 0.068f), if (tinta) ColorPsicodelia.NEGRO else c(q, ColorSala.PLATILLO, V3(-0.5f, 0.2f, -0.8f))); drawPath(rueda(q, 0.064f), c(q, ColorSala.PLATILLO, V3(0.3f, 0.95f, 0f))); drawOval(c(q, ColorSala.PLATILLO, V3(0.7f, 0.6f, -0.3f)), o + Offset(-0.026f * k, -0.03f * k), Size(0.052f * k, 0.036f * k)); if (!tinta) drawCircle(Color.White.copy(alpha = 0.7f), 0.7f, o + Offset(0.008f * k, -0.02f * k)) }
        // La sarta de campanillas, que cuelga del borde del asiento.
        for (i in 0..5) { val q = w + V3(-0.2f + 0.045f * i, -0.05f - 0.1f * sin(PI.toFloat() * i / 5f), -0.2f); val o = CamaraSala.p(q); val u = 0.021f * k; if (i > 0) { val q0 = CamaraSala.p(w + V3(-0.2f + 0.045f * (i - 1), -0.05f - 0.1f * sin(PI.toFloat() * (i - 1) / 5f), -0.2f)); drawLine(cordon, q0 + Offset(0f, -u), o + Offset(0f, -u), 0.8f) }
            drawPath(poligono(o + Offset(-0.45f * u, -u), o + Offset(0.45f * u, -u), o + Offset(1.1f * u, 0.9f * u), o + Offset(-1.1f * u, 0.9f * u)), c(q, ColorSala.PLATILLO, V3(0.5f, 0.2f, -0.8f))); drawCircle(c(q, ColorSala.PLATILLO, V3(0.9f, 0f, -0.3f)), 0.32f * u, o + Offset(0f, 1.1f * u)) }
    }

    /** Los cojines de esa noche, por las tablas de la galería, para quien no baila. */
    fun DrawScope.cojinesDeLosCantos(v: VistaSala) = with(GaleriaSala) {
        if (v.dia != "baile_krishna") return@with
        for ((w, color) in listOf(V3(-1.86f, 0f, 3.2f) to NARANJA_FLOR, V3(-2.3f, 0f, 3.16f) to ColorSala.GRANATE)) cojin(v, w, color, 0.2f)
    }

    // ---------------------------------------------------------------- La primera noche y la última

    /** La primera noche: los carteles de la semana, enrollados en la silla, por pegar. */
    fun DrawScope.rollos(v: VistaSala, w: V3) = with(v) {
        for ((dz, dy, g) in listOf(Triple(0.07f, 0.035f, 0.035f), Triple(-0.05f, 0.035f, 0.035f), Triple(0.01f, 0.09f, 0.032f))) { val a = w + V3(-0.24f, dy, dz - 0.05f); val b = w + V3(0.25f, dy, dz + 0.06f); val p0 = CamaraSala.p(a); val p1 = CamaraSala.p(b); val u = g * CamaraSala.k(w)
            drawLine(if (tinta) ColorPsicodelia.NEGRO else VistaSala.SOMBRA.copy(alpha = 0.5f), p0 + Offset(0f, 0.7f), p1 + Offset(0f, 0.7f), 2.2f * u); drawLine(c(w, ColorSala.PARCHE, V3(0.2f, 0.5f, -0.85f)), p0, p1, 2f * u); drawLine(c(w, ColorSala.PARCHE, V3(0.3f, 0.95f, 0f)), p0 + Offset(0f, -0.45f * u), p1 + Offset(0f, -0.45f * u), 0.7f * u)
            drawOval(c(w, ColorSala.PARCHE, V3(1f, 0f, 0f)), p1 + Offset(-0.5f * u, -u), Size(u, 2f * u)); drawOval(if (tinta) ColorPsicodelia.MAGENTA else c(w, ColorSala.ROJO, V3(0.6f, 0f, -0.7f)), p1 + Offset(-0.28f * u, -0.6f * u), Size(0.56f * u, 1.2f * u)); drawLine(c(w, ColorSala.GRANATE, V3(0.2f, 0.3f, -0.9f)), (p0 + p1) / 2f + Offset(0f, -u), (p0 + p1) / 2f + Offset(0.4f, u), 1f) }
    }

    /** La última noche: el hueco que dejó un cartel despegado, más claro que la columna, con las esquinas de cinta. */
    fun DrawScope.huecoDeCartel(v: VistaSala, hoja: Path, o: Offset, w: Float, a: Float) = with(v) {
        val columna = GaleriaSala.COLUMNA + V3(0f, 1.8f, 0f)
        drawPath(hoja, if (tinta) TintaPsicodelia.VIOLETA else lerp(c(columna, ColorSala.PARED, V3(0.3f, 0f, -0.95f)), ColorSala.DORADO, 0.16f))
        for ((sx, sy) in listOf(-1f to -1f, 1f to -1f, -1f to 1f, 1f to 1f)) { val q = o + Offset(sx * w * 0.86f, sy * a * 0.92f); drawLine(if (tinta) ColorPsicodelia.PAPEL else c(columna, ColorSala.PARCHE, V3(0.5f, 0f, -0.85f)).copy(alpha = 0.85f), q + Offset(-2.2f, 1.2f * sx * sy), q + Offset(2.2f, -1.2f * sx * sy), 1.9f) }
    }

    /** Una flor con su tallo, puesta en la cinta del cartel que queda. */
    fun DrawScope.florDelCartel(v: VistaSala, o: Offset) = with(v) {
        val w = GaleriaSala.COLUMNA + V3(0.2f, 1.6f, -0.2f); val petalo = if (tinta) ColorPsicodelia.PAPEL else lerp(c(w, ColorSala.PARCHE, V3(0.6f, 0.2f, -0.7f)), ColorSala.PARCHE, 0.35f)
        drawPath(curva(listOf(o, o + Offset(1.4f, 7f), o + Offset(-0.6f, 15f))), c(w, ColorSala.OLIVA, V3(0.6f, 0.2f, -0.7f)), style = Stroke(1.2f, cap = StrokeCap.Round))
        for (i in 0..8) { val g = (2.0 * PI * i / 9).toFloat(); drawLine(petalo, o + Offset(1.2f * cos(g), 1.2f * sin(g)), o + Offset(4f * cos(g), 3.6f * sin(g)), 1.7f, StrokeCap.Round) }; drawCircle(if (tinta) ColorPsicodelia.BERMELLON else AMARILLO_FLOR, 1.4f, o)
    }

    /** La última noche: tres sillas plegadas contra la barandilla y, delante, una caja con el cable enrollado. */
    fun DrawScope.recogido(v: VistaSala) = with(v) {
        val madera = ColorSala.MADERA; val z = r.borde - 0.16f; apaga(CamaraSala.p(-2.72f, 0f, z - 0.2f), 34f, 8f, 0.6f)
        for (i in 0..2) { val x = -2.95f + 0.17f * i; val pie = z - 0.26f - 0.07f * i; val atras = if (tinta) 0f else 0.3f * (2 - i); fun q(dx: Float, y: Float) = CamaraSala.p(x + dx, y, pie + (z - pie) * (y / 0.95f))
            val w = V3(x, 0.5f, pie + 0.15f)
            val de = lerp(c(w, madera, V3(0.15f, 0.2f, -0.97f)), VistaSala.SOMBRA, atras); val lado = lerp(c(w, madera, V3(0.98f, 0.1f, -0.15f)), VistaSala.SOMBRA, atras); val g = 0.036f * CamaraSala.k(w)
            for (dx in listOf(-0.19f, 0.19f)) { drawLine(de, q(dx, 0f), q(dx, 0.95f), g, StrokeCap.Round); if (!tinta) drawLine(lado, q(dx, 0.02f) + Offset(0.34f * g, 0f), q(dx, 0.94f) + Offset(0.34f * g, 0f), 0.34f * g) }
            for ((a, b) in listOf(0.7f to 0.79f, 0.84f to 0.95f, 0.2f to 0.5f)) { drawPath(poligono(q(-0.2f, a), q(0.2f, a), q(0.2f, b), q(-0.2f, b)), de); drawLine(if (tinta) ColorPsicodelia.NEGRO else filoTibio.copy(alpha = 0.35f), q(-0.2f, b), q(0.2f, b), 0.7f) } }
        val o = V3(-2.18f, 0f, 3.02f); apaga(CamaraSala.p(o), 28f, 9f, 0.6f); caja(o, 0.44f, 0.24f, 0.3f, ColorSala.MADERA, -6f, ColorSala.APARATO)
        val y = 0.26f; for ((i, rad) in listOf(0.15f, 0.12f, 0.145f, 0.1f).withIndex()) drawPath(rueda(o + V3(0.01f * i, y + 0.022f * i, 0f), rad), if (tinta) (if (i % 2 == 0) ColorPsicodelia.NEGRO else ColorPsicodelia.ULTRAMAR) else lerp(c(o + V3(0f, y, 0f), ColorSala.APARATO, CamaraSala.ARRIBA), Color.Black, 0.3f), style = Stroke(2.4f))
        if (!tinta) drawPath(rueda(o + V3(0.03f, y + 0.07f, 0f), 0.103f), filoTibio.copy(alpha = 0.3f), style = Stroke(0.7f)); val e = CamaraSala.p(o + V3(0.12f, y + 0.02f, -0.12f)); drawPath(curva(listOf(e, e + Offset(5f, 6f), e + Offset(3f, 13f), e + Offset(8f, 17f))), if (tinta) ColorPsicodelia.NEGRO else VistaSala.SOMBRA, style = Stroke(1.8f, cap = StrokeCap.Round))
        caja(V3(o.x + 0.12f + 0.06f, y - 0.02f, o.z - 0.02f), 0.05f, 0.09f, 0.04f, ColorSala.METAL, 12f)
    }

    // ---------------------------------------------------------------- Ellen

    /** El pañuelo de Ellen («una mujer con un pañuelo en el pelo y un cuentagotas»), atado al brazo del aparato mientras trabaja. [q], el nudo; [k], unidades por metro. */
    fun DrawScope.panuelo(v: VistaSala, q: Offset, k: Float) = with(v) {
        val w = VistaSala.PROY + V3(0.2f, 0.4f, 0.1f); fun p(x: Float, y: Float) = q + Offset(x * k, y * k)
        val tela = ColorSala.GRANATE; val claro = c(w, tela, V3(-0.9f, 0.1f, -0.4f)); val hondo = c(w, tela, V3(0.2f, 0f, -1f))
        for ((x0, x1, y1) in listOf(Triple(-0.012f, -0.075f, 0.17f), Triple(0.008f, 0.02f, 0.2f))) { val f = Path().apply { val a = p(x0, 0f); val b = p(x1 - 0.028f, y1); val d = p(x1 + 0.03f, y1 + 0.02f); val e = p(x0 + 0.014f, 0.01f); moveTo(a.x, a.y); cubicTo(a.x - 0.02f * k, a.y + 0.06f * k, b.x - 0.01f * k, b.y - 0.07f * k, b.x, b.y); lineTo(d.x, d.y); cubicTo(d.x + 0.01f * k, d.y - 0.08f * k, e.x + 0.02f * k, e.y + 0.05f * k, e.x, e.y); close() }
            if (tinta) drawPath(f, ColorPsicodelia.MAGENTA) else drawPath(f, Brush.horizontalGradient(listOf(claro, hondo), startX = p(x1 - 0.03f, 0f).x, endX = p(x1 + 0.035f, 0f).x)) ; for ((t, s) in listOf(0.45f to -0.3f, 0.68f to 0.35f, 0.88f to -0.2f)) drawCircle(if (tinta) ColorPsicodelia.PAPEL else c(w, ColorSala.PARCHE, V3(-0.8f, 0f, -0.5f)), 0.0065f * k, p(x0 + (x1 - x0) * t + 0.02f * s, y1 * t)) }
        drawOval(if (tinta) ColorPsicodelia.MAGENTA else lerp(claro, hondo, 0.35f), p(-0.04f, -0.026f), Size(0.076f * k, 0.05f * k)); if (!tinta) drawPath(curva(listOf(p(-0.03f, -0.012f), p(0f, -0.022f), p(0.028f, -0.012f))), ColorSala.PLATINA.copy(alpha = 0.55f), style = Stroke(0.8f, cap = StrokeCap.Round))
    }

    /** La noche en que él mueve las luces: las huellas de sus dedos, de cuatro en cuatro, cada mano de un color. */
    fun DrawScope.huellas(v: VistaSala) = with(v) {
        if (dia != "ellen_luces") return@with
        for ((x, z, i) in listOf(Triple(-0.52f, 1.84f, 0), Triple(-0.48f, 2.42f, 1), Triple(-0.4f, 1.66f, 2), Triple(-0.06f, 2.06f, 1))) for (j in 0..3) { val w = V3(x + 0.03f * j, VistaSala.MESA + 0.003f, z + listOf(0f, 0.028f, 0.03f, 0.012f)[j]); val o = CamaraSala.p(w); val k = CamaraSala.k(w)
            val color = listOf(ColorSala.ROJO, ColorSala.AZUL, ColorSala.NARANJA)[i]; drawOval(if (tinta) ColorPsicodelia.PAPEL else lerp(c(w, color, CamaraSala.ARRIBA), color, 0.25f), o + Offset(-0.01f * k, -0.009f * k), Size(0.02f * k, 0.018f * k)) }
    }
}
