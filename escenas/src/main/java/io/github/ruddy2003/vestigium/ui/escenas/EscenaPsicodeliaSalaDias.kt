package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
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
 *   plegadas y apiladas contra la barandilla; el cable, enrollado en su caja, y flores por el suelo del escenario.
 */
internal object DiasSala {
    private val ATRAS = CamaraSala.ATRAS
    private val NARANJA_FLOR = Color(0xFFF28A2E)
    private val AMARILLO_FLOR = Color(0xFFF6C244)
    private val ANIL = Color(0xFF4A63B4)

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

    /**
     * La última noche: tres sillas plegadas, una contra otra, apoyadas en la barandilla donde otras noches cuelga la chaqueta de ante. De las de
     * atrás asoman el larguero y el remate; la de delante se ve entera. En el rincón de los cojines, la caja con el cable enrollado.
     */
    fun DrawScope.recogido(v: VistaSala) = with(v) {
        val madera = if (tinta) ColorSala.EN_ULTRAMAR else ColorSala.MADERA; val z = r.borde - 0.14f; val hueco = if (tinta) ColorPsicodelia.NEGRO else VistaSala.SOMBRA
        apaga(CamaraSala.p(-2.5f, 0f, z - 0.42f), 40f, 9f, 0.7f)
        for (i in 0..2) { val x = -2.76f + 0.15f * i; val arriba = z - 0.05f * i; val pie = arriba - 0.24f; val atras = if (tinta) 0f else 0.2f * (2 - i); val w = V3(x, 0.5f, pie + 0.12f)
            fun q(dx: Float, y: Float) = CamaraSala.p(x + dx, y, pie + (arriba - pie) * (y / 0.92f))
            fun tono(n: V3, k: Float = 0f) = lerp(c(w, madera, n), VistaSala.SOMBRA, (atras + k).coerceAtMost(1f))
            val de = tono(V3(0.15f, 0.2f, -0.97f)); val lado = tono(V3(0.98f, 0.1f, -0.15f)); val u = CamaraSala.k(w)
            fun tabla(y0: Float, y1: Float, a: Float, color: Color) { drawPath(poligono(q(-a, y0), q(a, y0), q(a, y1), q(-a, y1)), color); if (!tinta) drawLine(lerp(lado, Color.White, 0.12f), q(-a, y1), q(a, y1), 0.8f) }
            // Lo de detrás no se ve por los huecos: cada silla tapa a la anterior con su sombra.
            drawPath(poligono(q(-0.19f, 0.06f), q(0.19f, 0.06f), q(0.19f, 0.9f), q(-0.19f, 0.9f)), if (tinta) hueco else lerp(hueco, ColorSala.ZOCALO, 0.3f))
            // El travesaño de las patas y el asiento, que al plegarla queda de pie, de una pieza.
            tabla(0.13f, 0.17f, 0.17f, tono(V3(0.1f, 0f, -1f), 0.2f)); tabla(0.27f, 0.57f, 0.165f, tono(V3(0.3f, 0.45f, -0.84f)))
            for (dx in listOf(-0.19f, 0.19f)) { drawLine(de, q(dx, 0f), q(dx, 0.9f), 0.042f * u, StrokeCap.Round); if (!tinta) drawLine(lado, q(dx, 0.02f) + Offset(0.014f * u, 0f), q(dx, 0.89f) + Offset(0.014f * u, 0f), 0.014f * u) }
            tabla(0.65f, 0.73f, 0.19f, de); tabla(0.79f, 0.92f, 0.2f, de) }
        // La caja, con el cable en su rollo y la punta por fuera.
        val o = V3(-3.06f, 0f, 2.62f); apaga(CamaraSala.p(o), 34f, 11f, 0.65f); caja(o, 0.42f, 0.2f, 0.3f, ColorSala.MADERA, 10f, ColorSala.APARATO)
        val y = 0.215f; val negro = if (tinta) ColorPsicodelia.NEGRO else lerp(c(o + V3(0f, y, 0f), ColorSala.APARATO, CamaraSala.ARRIBA), Color.Black, 0.25f)
        for ((i, rad) in listOf(0.15f, 0.145f, 0.14f, 0.142f).withIndex()) { drawPath(rueda(o + V3(0.004f * i, y + 0.021f * i, 0f), rad), if (tinta && i % 2 == 1) ColorPsicodelia.ULTRAMAR else negro, style = Stroke(2.5f)); if (!tinta) drawPath(rueda(o + V3(0.004f * i, y + 0.021f * i + 0.006f, 0f), rad), filoTibio.copy(alpha = 0.2f), style = Stroke(0.6f)) }
        val e = CamaraSala.p(o + V3(0.13f, y + 0.05f, -0.1f)); drawPath(curva(listOf(e, e + Offset(3.5f, 5f), e + Offset(2.5f, 11f), e + Offset(4f, 16f))), negro, style = Stroke(1.9f, cap = StrokeCap.Round)); drawLine(c(o, ColorSala.METAL, V3(0.4f, 0.4f, -0.8f)), e + Offset(4f, 16f), e + Offset(4.4f, 20f), 3f)
    }

    // ---------------------------------------------------------------- Ellen

    /**
     * El pañuelo de Ellen («una mujer con un pañuelo en el pelo y un cuentagotas»), que se quita para trabajar: añil, liso, con una cenefa ocre,
     * anudado por un pico al brazo del aparato; lo demás cae abierto, en tres picos desiguales. (Sin lunares y sin rojo: así se leía como
     * una seta.) [q], el nudo; [k], unidades por metro.
     */
    fun DrawScope.panuelo(v: VistaSala, q: Offset, k: Float) = with(v) {
        val w = VistaSala.PROY + V3(0.2f, 0.4f, 0.1f); fun p(x: Float, y: Float) = q + Offset(x * k, y * k)
        fun Path.a(x0: Float, y0: Float, x1: Float, y1: Float, x2: Float, y2: Float) { val a = p(x0, y0); val b = p(x1, y1); val d = p(x2, y2); cubicTo(a.x, a.y, b.x, b.y, d.x, d.y) }
        val claro = c(w, ANIL, V3(-0.9f, 0.1f, -0.4f)); val hondo = lerp(c(w, ANIL, V3(0.2f, 0f, -1f)), VistaSala.SOMBRA, 0.12f); val plana = ColorPsicodelia.ULTRAMAR
        fun tela(f: Path, x0: Float, x1: Float) = if (tinta) drawPath(f, plana) else drawPath(f, Brush.horizontalGradient(listOf(claro, lerp(claro, hondo, 0.55f), hondo), startX = p(x0, 0f).x, endX = p(x1, 0f).x))
        val caida = Path().apply { val o = p(-0.017f, -0.004f); moveTo(o.x, o.y); a(-0.028f, 0.05f, -0.07f, 0.08f, -0.086f, 0.138f); a(-0.052f, 0.142f, -0.03f, 0.168f, -0.014f, 0.216f); a(0.004f, 0.182f, 0.028f, 0.166f, 0.056f, 0.168f); a(0.05f, 0.11f, 0.026f, 0.06f, 0.018f, -0.004f); close() }
        tela(caida, -0.086f, 0.056f)
        clipPath(caida) {
            // Los dobleces, que salen todos del nudo, y la cenefa, que sigue el bajo.
            if (!tinta) for ((x0, y0, x1, y1) in listOf(floatArrayOf(-0.05f, 0.16f, -0.026f, 0.18f), floatArrayOf(-0.004f, 0.21f, 0.014f, 0.185f))) drawPath(poligono(p(0f, 0.01f), p(x0, y0), p(x1, y1)), VistaSala.SOMBRA.copy(alpha = 0.34f))
            val cenefa = Path().apply { val o = p(-0.092f, 0.114f); moveTo(o.x, o.y); a(-0.05f, 0.118f, -0.03f, 0.142f, -0.014f, 0.187f); a(0.004f, 0.156f, 0.026f, 0.142f, 0.06f, 0.143f) }
            drawPath(cenefa, if (tinta) ColorPsicodelia.PAPEL else lerp(c(w, ColorSala.DORADO, V3(-0.7f, 0.1f, -0.7f)), ColorSala.DORADO, 0.25f), style = Stroke(0.014f * k))
        }
        // El nudo: una vuelta apretada al brazo, y el pico corto que asoma.
        tela(poligono(p(0.016f, -0.014f), p(0.05f, -0.044f), p(0.062f, -0.012f)), 0.0f, 0.06f); tela(poligono(p(-0.027f, -0.012f), p(0.027f, -0.024f), p(0.028f, 0f), p(-0.025f, 0.012f)), -0.03f, 0.03f)
        if (!tinta) drawLine(ColorSala.PLATINA.copy(alpha = 0.5f), p(-0.026f, -0.01f), p(0.022f, -0.021f), 0.8f, StrokeCap.Round)
    }

    /** La noche en que él mueve las luces: las huellas de sus dedos, de cuatro en cuatro, cada mano de un color. */
    fun DrawScope.huellas(v: VistaSala) = with(v) {
        if (dia != "ellen_luces") return@with
        for ((x, z, i) in listOf(Triple(-0.52f, 1.84f, 0), Triple(-0.48f, 2.42f, 1), Triple(-0.4f, 1.66f, 2), Triple(-0.06f, 2.06f, 1))) for (j in 0..3) { val w = V3(x + 0.03f * j, VistaSala.MESA + 0.003f, z + listOf(0f, 0.028f, 0.03f, 0.012f)[j]); val o = CamaraSala.p(w); val k = CamaraSala.k(w)
            val color = listOf(ColorSala.ROJO, ColorSala.AZUL, ColorSala.NARANJA)[i]; drawOval(if (tinta) ColorPsicodelia.PAPEL else lerp(c(w, color, CamaraSala.ARRIBA), color, 0.25f), o + Offset(-0.01f * k, -0.009f * k), Size(0.02f * k, 0.018f * k)) }
    }
}
