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
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.curva
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Lo que hay en la sala de baile, de lejos a cerca: el escenario del rincón, con los instrumentos puestos y nadie tocando; el
 * resplandor de la pista, que la barandilla tapa; la barandilla con los abrigos; el pilar de la izquierda, con los carteles de luz negra, y
 * el suelo de tablas de la galería.
 */
internal object PiezasSalaPsicodelia {
    /** Una claridad de borde blando que se suma a lo que hay debajo. */
    fun DrawScope.suma(q: Offset, rx: Float, ry: Float, color: Color, alfa: Float) {
        if (alfa <= 0.004f || rx <= 0f || ry <= 0f) return; val a = alfa.coerceIn(0f, 1f)
        scale(rx / ry, 1f, q) { drawCircle(Brush.radialGradient(listOf(color.copy(alpha = a), color.copy(alpha = 0.42f * a), color.copy(alpha = 0f)), q, ry), ry, q, blendMode = BlendMode.Plus) }
    }

    private val ATRAS = CamaraSala.ATRAS

    // ---------------------------------------------------------------- El escenario

    fun DrawScope.escenario(v: VistaSala) = with(v) {
        val r = v.r; val y = r.tablado; val m = r.pared - 0.02f
        cara(listOf(V3(r.fondo, y, r.escZ), V3(r.escX, y, r.escZ), V3(r.escX, y, m), V3(r.fondo, y, m)), ColorSala.TARIMA, CamaraSala.ARRIBA, V3(r.fondo + 1f, y, r.escZ + 1f), V3(r.escX, y, r.escZ + 1f))
        cara(listOf(V3(r.escX, r.pista, r.escZ), V3(r.escX, r.pista, m), V3(r.escX, y, m), V3(r.escX, y, r.escZ)), ColorSala.TARIMA, CamaraSala.DERECHA)
        cara(listOf(V3(r.fondo, r.pista, r.escZ), V3(r.escX, r.pista, r.escZ), V3(r.escX, y, r.escZ), V3(r.fondo, y, r.escZ)), ColorSala.TARIMA, ATRAS)
        val x0 = r.fondo; val zf = r.pared
        // Las torres de altavoces, una a cada lado, y los amplificadores entre las dos, con su piloto encendido.
        torre(v, V3(x0 + 0.75f, y, zf - 2.2f), 24f, 3); torre(v, V3(r.escX - 0.55f, y, zf - 0.75f), 10f, 3)
        amplificador(v, V3(x0 + 1.75f, y, zf - 1.3f), 16f); amplificador(v, V3(r.escX - 1.6f, y, zf - 0.65f), 10f)
        bateria(v, V3((x0 + r.escX) / 2f - 0.1f, y, zf - 1.5f))
        organo(v, V3(x0 + 1.55f, y, r.escZ + 0.75f))
        for ((x, z) in listOf(x0 + 2.75f to r.escZ + 0.7f, r.escX - 0.85f to r.escZ + 0.8f)) micro(v, V3(x, y, z))
    }

    private fun DrawScope.torre(v: VistaSala, c: V3, giro: Float, cuantas: Int) = with(v) {
        for (i in 0 until cuantas) { val q = c + V3(0f, 0.66f * i, 0f); caja(q, 0.8f, 0.64f, 0.45f, ColorSala.APARATO, giro)
            val g = Math.toRadians(giro.toDouble()); val s = sin(g).toFloat(); val co = cos(g).toFloat(); val f = q + V3(0.225f * s, 0f, -0.225f * co)
            fun e(a: Float, b: Float) = V3(f.x + a * co, f.y + b, f.z + a * s)
            cara(listOf(e(-0.34f, 0.06f), e(0.34f, 0.06f), e(0.34f, 0.58f), e(-0.34f, 0.58f)), ColorSala.TELA, V3(s, 0f, -co)) }
    }

    private fun DrawScope.amplificador(v: VistaSala, c: V3, giro: Float) = with(v) {
        torre(v, c, giro, 1); caja(c + V3(0f, 0.66f, 0f), 0.76f, 0.26f, 0.3f, ColorSala.TELA, giro)
        val q = CamaraSala.p(c + V3(0.2f, 0.8f, -0.2f)); drawCircle(if (tinta) ColorPsicodelia.BERMELLON else ColorSala.PILOTO, 1f, q); derrame(q, 4.5f, 4.5f, ColorSala.PILOTO, 0.5f)
    }

    private fun DrawScope.bateria(v: VistaSala, c: V3) = with(v) {
        caja(c, 1.9f, 0.3f, 1.4f, ColorSala.TARIMA, 8f)
        val y = c.y + 0.3f; val bombo = CamaraSala.p(c.x, y + 0.3f, c.z - 0.45f); val k = CamaraSala.k(V3(c.x, y, c.z - 0.45f))
        for ((dx, dy) in listOf(-0.27f to 0.62f, 0.27f to 0.62f)) redondo(V3(c.x + dx, y + dy, c.z - 0.2f), 0.17f, 0.22f, ColorSala.GRANATE, ColorSala.PARCHE)
        redondo(V3(c.x + 0.72f, y, c.z - 0.25f), 0.22f, 0.4f, ColorSala.GRANATE, ColorSala.PARCHE)
        drawOval(c(V3(c.x, y + 0.3f, c.z), ColorSala.GRANATE, ATRAS), bombo + Offset(-0.32f * k, -0.32f * k), Size(0.64f * k, 0.64f * k)); drawOval(c(V3(c.x, y + 0.3f, c.z - 0.45f), ColorSala.PARCHE, ATRAS), bombo + Offset(-0.27f * k, -0.27f * k), Size(0.54f * k, 0.54f * k))
        for ((dx, h, dz) in listOf(Triple(-0.82f, 1.2f, 0f), Triple(0.62f, 1.28f, 0.1f))) { val q = V3(c.x + dx, y + h, c.z + dz); val p = CamaraSala.p(q)
            drawLine(c(q, ColorSala.METAL, ATRAS), p, CamaraSala.p(q.x, y, q.z), 0.8f); drawOval(c(q, ColorSala.PLATILLO, CamaraSala.ABAJO), p + Offset(-0.28f * k, -0.05f * k), Size(0.56f * k, 0.1f * k)) }
    }

    private fun DrawScope.organo(v: VistaSala, c: V3) = with(v) {
        val m = c(c + V3(0f, 0.4f, 0f), ColorSala.METAL, ATRAS); fun q(x: Float, y: Float) = CamaraSala.p(c + V3(x, y, 0f))
        for ((a, b) in listOf(-0.4f to 0.15f, -0.15f to 0.4f)) { drawLine(m, q(a, 0f), q(b, 0.72f), 1.1f); drawLine(m, q(b, 0f), q(a, 0.72f), 1.1f) }
        caja(c + V3(0f, 0.72f, 0f), 1.05f, 0.14f, 0.45f, ColorSala.GRANATE, 14f, ColorSala.PARCHE)
    }

    private fun DrawScope.micro(v: VistaSala, c: V3) = with(v) {
        val m = c(c + V3(0f, 1f, 0f), ColorSala.METAL, V3(-0.6f, 0.4f, -0.7f)); val a = CamaraSala.p(c + V3(0f, 1.32f, 0f)); val b = CamaraSala.p(c + V3(0.34f, 1.5f, -0.1f))
        drawLine(m, CamaraSala.p(c), a, 0.9f); drawLine(m, CamaraSala.p(c + V3(-0.12f, 1.24f, 0f)), b, 0.8f); drawCircle(m, 1.5f, b)
    }

    // ---------------------------------------------------------------- La pista, por detrás de la barandilla

    /** De la pista no se ve nada más que su resplandor: la luz de la pared en el suelo encerado, que sube por entre los balaustres. */
    fun DrawScope.resplandor(v: VistaSala) = with(v) {
        val y = r.pista
        cara(listOf(V3(-14f, y, r.borde), V3(7f, y, r.borde), V3(7f, y, r.pared), V3(r.escX, y, r.pared), V3(r.escX, y, r.escZ), V3(-14f, y, r.escZ)), ColorSala.TARIMA, CamaraSala.ARRIBA, V3(-3f, y, r.pared), V3(-3f, y, r.borde + 0.5f))
        if (tinta) return@with
        for (d in ParedSala.discos(v)) { val q = CamaraSala.p(d.a * 0.8f, y, r.pared - 2.6f); derrame(q, 96f, 26f, d.tintas.cuerpo[1], 0.5f * d.k); derrame(q + Offset(-6f, 26f), 80f, 30f, d.tintas.cuerpo[0], 0.3f * d.k) }
    }

    fun DrawScope.aire(v: VistaSala) = with(v) {
        if (tinta) return@with
        // El aire de la sala, con el calor de la gente: una bruma que sube de la pista por delante de la pared.
        for ((x, a) in listOf(150f to 0.2f, 240f to 0.26f, 330f to 0.2f)) derrame(Offset(x, 168f), 84f, 30f, lerp(ColorSala.DE_LA_PARED, ColorSala.PLATINA, 0.25f), a * (0.35f + 0.65f * llena) * (if (humo) 1.35f else 1f))
    }

    // ---------------------------------------------------------------- El suelo de la galería y la barandilla

    fun DrawScope.tablas(v: VistaSala) = with(v) {
        val b = r.borde + 0.12f
        cara(listOf(V3(-7f, -0.22f, b), V3(2f, -0.22f, b), V3(2f, 0f, b), V3(-7f, 0f, b)), ColorSala.MADERA, ATRAS)
        // Las tablas corren a lo largo de la galería; cada una un poco distinta.
        var z = 1.2f; var i = 0
        while (z < b) { val z1 = (z + 0.23f).coerceAtMost(b); val t = lerp(ColorSala.TABLAS, if (i % 3 == 0) ColorSala.TARIMA else ColorSala.PINTURA, 0.12f + 0.1f * ((i * 7) % 4) / 4f)
            cara(listOf(V3(-4.6f, 0f, z), V3(1.6f, 0f, z), V3(1.6f, 0f, z1), V3(-4.6f, 0f, z1)), t, CamaraSala.ARRIBA, V3(-3f, 0f, z), V3(0.4f, 0f, z), sombra = 0.42f)
            drawLine(c(V3(-1f, 0f, z), ColorSala.APARATO, CamaraSala.ARRIBA).copy(alpha = 0.7f), CamaraSala.p(-4.6f, 0f, z), CamaraSala.p(1.6f, 0f, z), 0.7f); z = z1; i++ }
        luzEnElSuelo(v)
    }

    /**
     * Lo que alumbra el suelo: la luz de la pared, que pasa entre los balaustres y deja sus rayas de color sobre las tablas, y la blanca
     * de la cabeza del retroproyector, que cae más allá de la sombra de la mesa.
     */
    private fun DrawScope.luzEnElSuelo(v: VistaSala) = with(v) {
        val planta = poligono(CamaraSala.p(-4.6f, 0f, 1.2f), CamaraSala.p(1.6f, 0f, 1.2f), CamaraSala.p(1.6f, 0f, r.borde), CamaraSala.p(-4.6f, 0f, r.borde))
        clipPath(planta) {
            val foco = V3(-2.4f, 2.6f, r.pared); val rayas = Path(); var x = -4.4f
            fun cae(x: Float, y: Float): Offset { val t = foco.y / (foco.y - y); return CamaraSala.p(V3(foco.x + (x - foco.x) * t, 0f, foco.z + (r.borde - foco.z) * t).let { if (it.z < 1.2f) V3(it.x, 0f, 1.2f) else it }) }
            if (!otra) while (x < 1.4f) { rayas.addPath(poligono(cae(x + 0.05f, 0.05f), cae(x + PASO - 0.05f, 0.05f), cae(x + PASO - 0.05f, r.pasamanos - 0.1f), cae(x + 0.05f, r.pasamanos - 0.1f))); x += PASO }
            if (tinta) { drawPath(rayas, TintaPsicodelia.VIOLETA); return@clipPath }
            drawPath(rayas, Brush.verticalGradient(listOf(RAYAS.copy(alpha = 0.3f * fPared), RAYAS.copy(alpha = 0.12f * fPared)), startY = 205f, endY = 285f), blendMode = BlendMode.Plus)
            derrame(Offset(196f, 268f), 74f, 24f, ColorSala.PLATINA, 0.2f * fPlatina)
        }
    }

    const val PASO = 0.24f
    /** La luz de la pared cuando llega al suelo: todos los colores del vidrio, ya mezclados. */
    private val RAYAS = Color(0xFFC75C8C)

    fun DrawScope.barandilla(v: VistaSala) = with(v) {
        val z = r.borde; val color = if (otra) ColorSala.METAL else ColorSala.PINTURA
        fun barra(y0: Float, y1: Float, n: V3 = ATRAS) = cara(listOf(V3(-7f, y0, z), V3(2f, y0, z), V3(2f, y1, z), V3(-7f, y1, z)), color, n, V3(-4f, y1, z), V3(0.6f, y1, z))
        if (otra) { barra(0.3f, 0.35f); barra(0.6f, 0.65f); for (i in -4..1) redondo(V3(i * 1.25f, 0f, z), 0.035f, r.pasamanos, color) }
        else { var x = -6.8f; while (x < 1.6f) { val w = V3(x, 0.5f, z); val p0 = CamaraSala.p(x, 0.1f, z); val p1 = CamaraSala.p(x, r.pasamanos - 0.05f, z); val k = CamaraSala.k(w)
            val panza = p0 + (p1 - p0) * 0.36f; drawLine(c(w, color, V3(0.5f, 0f, -0.85f)), p0, p1, 0.045f * k); drawOval(c(w, color, V3(0.5f, 0f, -0.85f)), panza + Offset(-0.04f * k, -0.15f * k), Size(0.08f * k, 0.3f * k)); x += PASO }
            barra(0.04f, 0.12f) }
        barra(r.pasamanos - 0.07f, r.pasamanos)
        cara(listOf(V3(-7f, r.pasamanos, z - 0.06f), V3(2f, r.pasamanos, z - 0.06f), V3(2f, r.pasamanos, z + 0.07f), V3(-7f, r.pasamanos, z + 0.07f)), color, CamaraSala.ARRIBA, V3(-4f, r.pasamanos, z), V3(0.6f, r.pasamanos, z))
        // El filo de la pared encendida en el canto de fuera.
        if (!tinta) drawLine(ColorSala.DE_LA_PARED.copy(alpha = 0.8f * fPared), CamaraSala.p(-7f, r.pasamanos, z + 0.07f), CamaraSala.p(2f, r.pasamanos, z + 0.07f), 0.9f)
    }

    // ---------------------------------------------------------------- Lo que dejó la gente

    /** Cuántos abrigos hay en la barandilla: al abrir, uno; con la sala llena, tres; pasada la medianoche, cuatro; al final, dos. */
    fun abrigos(v: VistaSala): Int = when { v.h < 20.6f -> 1; v.h < 21f -> 2; v.h < 24f -> 3; v.h < 25.3f -> 4; else -> 2 }

    fun DrawScope.ropa(v: VistaSala) = with(v) {
        val n = abrigos(v); val colores = listOf(ColorSala.ANTE, ColorSala.MARINO, ColorSala.OLIVA, ColorSala.GRANATE)
        for ((i, x) in listOf(-1.95f, -1.12f, -3.0f, -0.42f).withIndex()) if (i < n) abrigo(v, x, colores[i], 0.5f - 0.05f * (i % 2), if (i % 2 == 0) 0.74f else 0.6f)
        if (n >= 3) bufanda(v, -2.45f)
        if (lluvia) paraguas(v, -0.72f)
    }

    /** Un abrigo doblado sobre el pasamanos, visto por dentro de la galería: el cuerpo que cuelga, los hombros y una manga suelta. */
    private fun DrawScope.abrigo(v: VistaSala, x: Float, color: Color, ancho: Float, cae: Float) = with(v) {
        val z = r.borde - 0.1f; val y = r.pasamanos + 0.05f; fun q(a: Float, b: Float) = CamaraSala.p(x + a * ancho, y - b * cae, z)
        val w = V3(x, y - cae / 2f, z); val izq = c(w, color, V3(-0.9f, 0.1f, -0.42f)); val der = c(V3(x + ancho / 2f, w.y, z), color, V3(0.75f, 0.2f, -0.62f)); val medio = c(w, color, V3(0.1f, 0f, -1f))
        val manga = Path().apply { val a = q(0.42f, 0f); moveTo(a.x, a.y); val b = q(0.74f, 0.2f); val c = q(0.72f, 0.72f); val d = q(0.52f, 0.76f); val e = q(0.5f, 0.3f); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); lineTo(e.x, e.y); close() }
        drawPath(manga, if (tinta) medio else lerp(medio, der, 0.5f))
        val cuerpo = Path().apply { val a = q(-0.5f, 0.02f); moveTo(a.x, a.y); val b = q(-0.2f, -0.06f); val c = q(0.25f, -0.06f); val d = q(0.5f, 0.03f); cubicTo(b.x, b.y, c.x, c.y, d.x, d.y)
            val e = q(0.44f, 0.5f); val f = q(0.56f, 0.96f); cubicTo(e.x, e.y, e.x, e.y, f.x, f.y); val g = q(0.2f, 1.06f); val h = q(-0.2f, 0.96f); val i = q(-0.55f, 1.02f); cubicTo(g.x, g.y, h.x, h.y, i.x, i.y); val j = q(-0.42f, 0.5f); cubicTo(j.x, j.y, j.x, j.y, a.x, a.y); close() }
        if (tinta) drawPath(cuerpo, medio) else drawPath(cuerpo, Brush.horizontalGradient(0f to izq, 0.45f to medio, 1f to der, startX = q(-0.5f, 0f).x, endX = q(0.5f, 0f).x))
        for (a in listOf(-0.16f, 0.2f)) { val p0 = q(a, 0.1f); val p1 = q(a * 1.4f, 0.96f); drawLine(lerp(izq, Color.Black, 0.35f).copy(alpha = 0.5f), p0, p1, 1.2f) }
        // El filo de la pared, por arriba; y, si llueve, lo mojado, que brilla.
        if (!tinta) drawPath(curva(listOf(q(-0.5f, 0.02f), q(-0.2f, -0.05f), q(0.25f, -0.05f), q(0.5f, 0.03f))), ColorSala.DE_LA_PARED.copy(alpha = 0.9f * fPared), style = Stroke(1.1f, cap = StrokeCap.Round))
        if (lluvia && !tinta) { drawPath(curva(listOf(q(-0.4f, 0.1f), q(-0.12f, 0.05f), q(0.2f, 0.06f), q(0.38f, 0.12f))), Color(0xFFFFE4F2).copy(alpha = 0.55f), style = Stroke(1.8f, cap = StrokeCap.Round))
            // Lo que escurre deja su charco en las tablas, y la pared se mira en él.
            val o = CamaraSala.p(x + 0.05f, 0f, z - 0.12f); val u = ancho * CamaraSala.k(V3(x, 0f, z)); drawOval(ParedSala.NOCHE.copy(alpha = 0.5f), o + Offset(-0.6f * u, -0.1f * u), Size(1.2f * u, 0.22f * u)); derrame(o + Offset(0.1f * u, 0f), 0.44f * u, 0.07f * u, Color(0xFFFF8CC8), 0.6f) }
    }

    private fun DrawScope.bufanda(v: VistaSala, x: Float) = with(v) {
        val z = r.borde - 0.12f; val y = r.pasamanos + 0.03f; for ((dx, largo) in listOf(0f to 0.8f, 0.16f to 0.55f)) { fun q(a: Float, b: Float) = CamaraSala.p(x + dx + a, y - b, z)
            val w = V3(x, 0.6f, z)
            drawPath(poligono(q(-0.08f, 0f), q(0.08f, 0f), q(0.1f, largo), q(-0.07f, largo)), c(w, ColorSala.BUFANDA, V3(0.6f, 0f, -0.8f))); var b = 0.12f; while (b < largo - 0.06f) { drawPath(poligono(q(-0.08f, b), q(0.085f, b), q(0.09f, b + 0.07f), q(-0.075f, b + 0.07f)), c(w, ColorSala.GRANATE, V3(0.6f, 0f, -0.8f))); b += 0.19f } }
    }

    private fun DrawScope.paraguas(v: VistaSala, x: Float) = with(v) {
        val z = r.borde - 0.16f; val y = r.pasamanos; val w = V3(x, 0.5f, z); fun q(a: Float, b: Float) = CamaraSala.p(x + a, y - b, z)
        val oscuro = c(w, ColorSala.MARINO, V3(0.7f, 0.2f, -0.7f))
        drawPath(poligono(listOf(q(-0.05f, 0.1f), q(0.05f, 0.1f), q(0.08f, 0.35f), q(0.015f, 0.86f), q(-0.015f, 0.86f), q(-0.08f, 0.35f))), oscuro); drawLine(lerp(oscuro, ColorSala.PLATINA, 0.4f), q(0.02f, 0.14f), q(0.03f, 0.7f), 0.8f)
        drawPath(curva(listOf(q(0f, 0.1f), q(0f, -0.03f), q(0.05f, -0.08f), q(0.1f, -0.03f))), c(w, ColorSala.MADERA, ATRAS), style = Stroke(2f, cap = StrokeCap.Round))
    }

    /** La silla plegable junto al pilar, con lo que alguien dejó: un cojín y una pandereta. */
    fun DrawScope.silla(v: VistaSala) = with(v) {
        val c = V3(-2.3f, 0f, 2.55f); val madera = ColorSala.MADERA; fun q(x: Float, y: Float, z: Float) = c + V3(x * 0.94f - z * 0.34f, y, x * 0.34f + z * 0.94f)
        fun palo(a: V3, b: V3, g: Float) = drawLine(c((a + b) * 0.5f, madera, V3(0.75f, 0.2f, -0.6f)), CamaraSala.p(a), CamaraSala.p(b), g * CamaraSala.k(a), StrokeCap.Round)
        for (x in listOf(-0.2f, 0.2f)) { palo(q(x, 0f, 0.24f), q(x, 0.44f, -0.16f), 0.035f); palo(q(x, 0f, -0.22f), q(x, 0.88f, 0.26f), 0.035f) }
        val n = V3(0.33f, 0f, -0.94f); cara(listOf(q(-0.2f, 0.66f, 0.18f), q(0.2f, 0.66f, 0.18f), q(0.2f, 0.88f, 0.26f), q(-0.2f, 0.88f, 0.26f)), madera, n)
        cara(listOf(q(-0.22f, 0.44f, -0.2f), q(0.22f, 0.44f, -0.2f), q(0.22f, 0.44f, 0.16f), q(-0.22f, 0.44f, 0.16f)), madera, CamaraSala.ARRIBA); cara(listOf(q(-0.22f, 0.4f, -0.2f), q(0.22f, 0.4f, -0.2f), q(0.22f, 0.44f, -0.2f), q(-0.22f, 0.44f, -0.2f)), madera, n)
        val p = CamaraSala.p(q(0f, 0.47f, 0f)); val k = CamaraSala.k(c); drawOval(c(c + V3(0f, 0.5f, 0f), ColorSala.BUFANDA, V3(0.5f, 0.7f, -0.4f)), p + Offset(-0.17f * k, -0.08f * k), Size(0.34f * k, 0.13f * k)); drawOval(c(c + V3(0f, 0.5f, 0f), ColorSala.PARCHE, CamaraSala.ARRIBA), p + Offset(-0.135f * k, -0.075f * k), Size(0.27f * k, 0.085f * k))
    }

    /** Dónde se sienta David: la caja de madera de los frascos, entre la barandilla y la mesa. Ahí se sube también el gato. */
    val CAJA = V3(-0.8f, 0f, 2.92f)
    const val ALTO_CAJA = 0.38f
    fun DrawScope.cajaDeMadera(v: VistaSala) = with(v) {
        caja(CAJA, 0.44f, ALTO_CAJA, 0.34f, ColorSala.MADERA, -10f); val n = V3(-0.17f, 0f, -0.98f)
        fun q(x: Float, y: Float, d: Float = -0.171f) = CAJA + V3(x * 0.985f + d * 0.174f, y, -x * 0.174f + d * 0.985f)
        for (y in listOf(0.13f, 0.25f)) drawLine(c(CAJA, ColorSala.APARATO, n), CamaraSala.p(q(-0.22f, y)), CamaraSala.p(q(0.22f, y)), 0.9f)
        // El orden de los colores, a pinceladas, en la tapa.
        if (ellen) for ((i, color) in listOf(Color(0xFFE2408E), Color(0xFFF26B3C), Color(0xFFC9CC54), Color(0xFF5E6CF0)).withIndex()) { val x = -0.15f + 0.09f * i; val y = ALTO_CAJA + 0.004f
            drawPath(poligono(CamaraSala.p(q(x, y, -0.1f)), CamaraSala.p(q(x + 0.055f, y, -0.1f)), CamaraSala.p(q(x + 0.055f, y, 0.06f)), CamaraSala.p(q(x, y, 0.06f))), c(CAJA + V3(0f, y, 0f), color, CamaraSala.ARRIBA)) }
    }

    /** Al pie del pilar, dos cojines y un bolso de flecos: alguien baila y vuelve por ellos. */
    fun DrawScope.bolso(v: VistaSala) = with(v) {
        if (h < 20.6f) return@with
        redondo(V3(-3f, 0f, 2.36f), 0.2f, 0.1f, ColorSala.GRANATE, arriba = 0.17f); redondo(V3(-2.98f, 0.1f, 2.37f), 0.19f, 0.09f, ColorSala.OLIVA, arriba = 0.15f)
        val c = V3(-2.72f, 0f, 2.42f); val n = V3(0.4f, 0.1f, -0.9f)
        fun q(x: Float, y: Float) = CamaraSala.p(c + V3(x, y, 0f))
        drawPath(curva(listOf(q(-0.1f, 0.2f), q(-0.07f, 0.36f), q(0.02f, 0.38f), q(0.09f, 0.2f))), c(c, ColorSala.ANTE, n), style = Stroke(1.3f))
        drawPath(poligono(listOf(q(-0.13f, 0.07f), q(0.14f, 0.07f), q(0.12f, 0.24f), q(-0.11f, 0.24f))), c(c, ColorSala.ANTE, n)); for (i in 0..5) { val x = -0.11f + 0.045f * i; drawLine(c(c, ColorSala.ANTE, n), q(x, 0.08f), q(x + 0.005f, 0.005f), 1.5f) }
    }

    // ---------------------------------------------------------------- El pilar

    /** El pilar de la izquierda, que enmarca: oscuro y tranquilo arriba, donde va la banderita, con el filo de la pared en el canto; y los carteles de luz negra. */
    fun DrawScope.pilar(v: VistaSala) = with(v) {
        val c = V3(-3.26f, 0f, 2.72f); val color = if (otra) ColorSala.NAVE else ColorSala.PARED
        caja(c, 0.46f, 5.2f, 0.36f, color); if (!otra) { caja(c, 0.56f, 0.24f, 0.46f, color); caja(c + V3(0f, 0.95f, 0f), 0.52f, 0.07f, 0.42f, color) }
        val x = c.x + 0.23f; if (!tinta) { val a = CamaraSala.p(x, 5f, c.z + 0.18f); val b = CamaraSala.p(x, 0.24f, c.z + 0.18f); drawLine(Brush.verticalGradient(listOf(ColorSala.DE_LA_PARED.copy(alpha = 0.25f * fPared), ColorSala.DE_LA_PARED.copy(alpha = 0.85f * fPared), ColorSala.DE_LA_PARED.copy(alpha = 0.3f * fPared)), startY = 0f, endY = b.y), a, b, 1.6f) }
        // Los carteles: dos o tres, según lo que lleve pintado la ciudad. Manchas de color que brillan solas.
        val n = (1 + carteles * 1.5f).toInt().coerceIn(1, 2); val z = c.z - 0.19f
        val pinturas = if (tinta) listOf(ColorPsicodelia.MAGENTA, ColorPsicodelia.ULTRAMAR, ColorPsicodelia.BERMELLON) else listOf(Color(0xFFFF5FA8), Color(0xFF8E86FF), Color(0xFFFF8A4E))
        for (i in 0 until n) { val y1 = 1.98f - 0.56f * i; val y0 = y1 - 0.5f; val dx = 0.012f * (i % 2 * 2 - 1); fun q(a: Float, b: Float) = CamaraSala.p(c.x + dx + a, y0 + (y1 - y0) * b, z)
            val brillo = if (tinta) 1f else 0.42f + 0.3f * fPared; val base = lerp(ParedSala.NOCHE, pinturas[i], brillo)
            derrame(q(0f, 0.5f), 26f, 26f, pinturas[i], 0.2f); drawPath(poligono(q(-0.18f, 0f), q(0.18f, 0f), q(0.18f, 1f), q(-0.18f, 1f)), base)
            val centro = q(0f, 0.56f); val k = CamaraSala.k(c); for ((j, t) in listOf(0.135f to ParedSala.NOCHE, 0.1f to pinturas[(i + 1) % 3], 0.06f to ColorPsicodelia.PAPEL).withIndex()) drawPath(poligono((0 until 28).map { g -> val a = 2.0 * PI * g / 28; val w = t.first * k * (1f + 0.12f * sin(3.0 * a + i + j).toFloat()); centro + Offset((w * cos(a)).toFloat(), (w * 1.1f * sin(a)).toFloat()) }), if (j == 0) t.second else lerp(ParedSala.NOCHE, t.second, brillo))
            drawPath(poligono(q(-0.14f, 0.07f), q(0.14f, 0.07f), q(0.14f, 0.17f), q(-0.14f, 0.17f)), ParedSala.NOCHE.copy(alpha = 0.75f)) }
    }
}
