package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.plaza
import io.github.ruddy2003.vestigium.vidas.Clima

/**
 * Los animales de la plaza (S21), **pocos y con volumen**: la mula, dos gallinas y, de noche junto a la fogata (o antes de
 * que llegue la mula), el perro echado. Cada uno en tres o cuatro volúmenes (tronco, anca, cuello y cabeza, patas) con su
 * color, el lomo con luz y el vientre en sombra, las patas del lado lejano un tono más oscuras, un filo de luz en el lomo
 * con el sol bajo y su sombra en el suelo (en la capa de la plaza). **A escala**: su alto en metros por lo que mide un
 * metro donde pisan (una gallina, 0.4 m; la mula, 1.45 m a la cruz).
 */
internal object BestiasColonos {
    private val C = ColorColonos
    private val GALLINAS = listOf(Color(0xFF8E5A34), Color(0xFFE6DFD0))
    private val PERRO = lerp(C.ESPIGA, C.OXIDO, 0.45f)

    /** Un animal: dónde pisa (x, z), hacia dónde mira (1, a la derecha) y qué es. */
    private class Bestia(val x: Float, val z: Float, val mira: Float, val cual: Int, val largo: Float, val alto: Float)

    private const val MULA = 0
    private const val GALLINA = 1
    private const val PERRO_ECHADO = 2

    private fun hoy(v: MiradaColonos): List<Bestia> {
        if (v.encierro) return emptyList()
        val lista = ArrayList<Bestia>()
        val mula = EscenaColonos.mula(v.m)
        if (mula) lista += Bestia(1.3f, 9.6f, 1f, MULA, 2.1f, 1.45f)
        if (AnimalesColonos.gallinasFuera(v.m) && !v.asedio) {
            lista += Bestia(-1.7f, 9.0f, 1f, GALLINA, 0.42f, 0.4f)
            lista += Bestia(-0.7f, 9.5f, -1f, GALLINA + 10, 0.42f, 0.4f)
        }
        val lluvia = v.clima == Clima.LLUVIA || v.clima == Clima.TORMENTA
        if (!lluvia && !(v.asedio && v.noche > 0.5f) && (v.lumbre > 0.05f || !mula)) {
            lista += if (v.lumbre > 0.05f) Bestia(-2.1f, 11.8f, 1f, PERRO_ECHADO, 0.9f, 0.42f) else Bestia(-3.0f, 10.2f, 1f, PERRO_ECHADO, 0.9f, 0.42f)
        }
        return lista.sortedByDescending { it.z }
    }

    /** Las sombras de los animales en la plaza: la de contacto bajo cada uno y la que tiende el sol. */
    fun DrawScope.sombras(v: MiradaColonos, c: Color) {
        for (b in hoy(v)) {
            val g = plaza(b.z); val k = CamaraColonos.k(b.z)
            val pie = p(b.x, g, b.z)
            drawOval(c, Offset(pie.x - b.largo * 0.55f * k, pie.y - 0.09f * k), Size(b.largo * 1.1f * k, 0.18f * k))
            if (v.sol.luna) continue
            val q = v.sol.cae(V3(b.x, g + b.alto * 0.7f, b.z), g); val cae = p(q.x, plaza(q.z), q.z)
            val w = b.largo * 0.5f * k
            drawOval(c, Rect(Offset(minOf(pie.x, cae.x) - w, minOf(pie.y, cae.y) - 0.08f * k), Offset(maxOf(pie.x, cae.x) + w, maxOf(pie.y, cae.y) + 0.08f * k)))
        }
    }

    fun DrawScope.bestias(v: MiradaColonos) {
        for (b in hoy(v)) when (b.cual % 10) {
            MULA -> mula(v, b)
            GALLINA -> gallina(v, b, GALLINAS[b.cual / 10])
            PERRO_ECHADO -> perro(v, b)
        }
    }

    // ---------------------------------------------------------------- La receta

    /** El marco de un animal: (x hacia donde mira, y hacia arriba) en metros, en el lienzo. */
    private class Marco(val pie: Offset, val k: Float, val mira: Float) {
        fun q(x: Float, y: Float) = Offset(pie.x + x * k * mira, pie.y - y * k)
    }

    /** Los tonos de un pelo [c]: el lomo (arriba, con luz), el costado, el vientre en sombra, el lado lejano y el filo. */
    private class Tonos(val lomo: Color, val costado: Color, val vientre: Color, val lejos: Color, val filo: Color?)

    private fun tonos(v: MiradaColonos, b: Bestia, c: Color): Tonos {
        val lumbre = v.lumbreEn(b.x, b.z)
        val lejos = CamaraColonos.lejos(b.z)
        val enSombra = v.tarde && plaza(b.z) + b.alto * 0.6f < CamaraColonos.sombraDeLaCasa(b.x, b.z, v.sol)
        fun cara(n: V3) = if (enSombra) v.caraEnSombra(c, n, lejos, lumbre) else v.cara(c, n, lejos, lumbre)
        val lomo = cara(V3(0f, 1f, -0.3f)); val costado = cara(V3(0.25f * b.mira, 0.1f, -1f)); val vientre = cara(V3(0f, -1f, -0.4f))
        val bajo = !v.sol.luna && !enSombra && v.sol.dir.y < 0.4f && v.sol.fuerza > 0.2f
        return Tonos(lomo, costado, lerp(vientre, C.NEGRA, 0.15f), lerp(costado, C.NEGRA, 0.3f), if (bajo) lerp(v.l.solColor, Color.White, 0.45f) else null)
    }

    /** Un volumen redondo: el lomo arriba, el costado y el vientre en sombra abajo. */
    private fun DrawScope.bulto(forma: Path, arriba: Float, abajo: Float, t: Tonos) {
        drawPath(forma, Brush.verticalGradient(0f to t.lomo, 0.4f to t.costado, 0.78f to lerp(t.costado, t.vientre, 0.6f), 1f to t.vientre, startY = arriba, endY = abajo))
    }

    private fun ovalo(m: Marco, cx: Float, cy: Float, rx: Float, ry: Float): Path {
        val c = m.q(cx, cy)
        return Path().apply { addOval(Rect(c.x - rx * m.k, c.y - ry * m.k, c.x + rx * m.k, c.y + ry * m.k)) }
    }

    /** Una pata: un trazo que se adelgaza, de [arriba] a [abajo] (en metros del marco). */
    private fun DrawScope.pata(m: Marco, x0: Float, y0: Float, x1: Float, y1: Float, grueso: Float, c: Color) {
        val a = m.q(x0, y0); val b = m.q(x1, y1); val g0 = grueso * m.k; val g1 = grueso * 0.55f * m.k
        drawPath(Path().apply { moveTo(a.x - g0 / 2f, a.y); lineTo(a.x + g0 / 2f, a.y); lineTo(b.x + g1 / 2f, b.y); lineTo(b.x - g1 / 2f, b.y); close() }, c)
        drawLine(lerp(c, C.NEGRA, 0.5f), Offset(b.x - g1 * 0.7f, b.y), Offset(b.x + g1 * 0.7f, b.y), g1 * 0.5f)
    }

    // ---------------------------------------------------------------- La mula

    /** La mula de Joaquín y Lidia, parda oscura con el hocico claro: quieta, con la cabeza baja hacia la fogata. */
    private fun DrawScope.mula(v: MiradaColonos, b: Bestia) {
        val m = Marco(p(b.x, plaza(b.z), b.z), CamaraColonos.k(b.z), b.mira)
        val t = tonos(v, b, C.MULA)
        // Las patas del lado lejano, más oscuras.
        pata(m, 0.55f, 0.85f, 0.62f, 0f, 0.13f, t.lejos); pata(m, -0.55f, 0.85f, -0.62f, 0f, 0.15f, t.lejos)
        // La cola.
        drawLine(lerp(t.costado, C.NEGRA, 0.4f), m.q(-0.78f, 1.25f), m.q(-0.86f, 0.55f), 0.07f * m.k)
        // El tronco, el anca y la cruz, juntos en un volumen.
        val tronco = Path().apply {
            val a = m.q(-0.8f, 1.05f); moveTo(a.x, a.y)
            cubicTo(m.q(-0.84f, 1.25f).x, m.q(-0.84f, 1.25f).y, m.q(-0.7f, 1.46f).x, m.q(-0.7f, 1.46f).y, m.q(-0.42f, 1.45f).x, m.q(-0.42f, 1.45f).y)
            cubicTo(m.q(-0.15f, 1.44f).x, m.q(-0.15f, 1.44f).y, m.q(0.15f, 1.36f).x, m.q(0.15f, 1.36f).y, m.q(0.45f, 1.44f).x, m.q(0.45f, 1.44f).y)
            cubicTo(m.q(0.62f, 1.38f).x, m.q(0.62f, 1.38f).y, m.q(0.66f, 1.0f).x, m.q(0.66f, 1.0f).y, m.q(0.52f, 0.84f).x, m.q(0.52f, 0.84f).y)
            cubicTo(m.q(0.3f, 0.7f).x, m.q(0.3f, 0.7f).y, m.q(-0.3f, 0.72f).x, m.q(-0.3f, 0.72f).y, m.q(-0.6f, 0.8f).x, m.q(-0.6f, 0.8f).y)
            close()
        }
        bulto(tronco, m.q(0f, 1.46f).y, m.q(0f, 0.72f).y, t)
        // El anca, un poco más clara de su lado redondo.
        drawPath(ovalo(m, -0.52f, 1.15f, 0.3f, 0.28f), Brush.radialGradient(listOf(lerp(t.costado, t.lomo, 0.4f).copy(alpha = 0.55f), Color.Transparent), m.q(-0.5f, 1.22f), 0.32f * m.k))
        // El cuello y la cabeza, bajando hacia delante, con las orejas largas.
        val cuello = Path().apply {
            val a = m.q(0.38f, 1.42f); moveTo(a.x, a.y)
            val c1 = m.q(0.7f, 1.5f); val c2 = m.q(0.85f, 1.3f); val d = m.q(0.98f, 1.08f)
            cubicTo(c1.x, c1.y, c2.x, c2.y, d.x, d.y)
            val e = m.q(1.12f, 0.88f); val f = m.q(1.02f, 0.78f); lineTo(e.x, e.y); lineTo(f.x, f.y)
            val g = m.q(0.78f, 0.98f); val h = m.q(0.55f, 1.05f); lineTo(g.x, g.y); lineTo(h.x, h.y); close()
        }
        bulto(cuello, m.q(0f, 1.5f).y, m.q(0f, 0.78f).y, t)
        drawPath(ovalo(m, 1.06f, 0.83f, 0.08f, 0.06f), lerp(t.costado, C.CAL, 0.45f))                  // el hocico claro
        for (dx in listOf(0f, 0.07f)) drawLine(lerp(t.lomo, C.NEGRA, 0.2f), m.q(0.9f + dx, 1.16f), m.q(0.84f + dx * 1.6f, 1.46f), 0.05f * m.k)
        // Las patas del lado cercano.
        pata(m, 0.45f, 0.85f, 0.5f, 0f, 0.14f, lerp(t.costado, t.vientre, 0.4f)); pata(m, -0.45f, 0.9f, -0.5f, 0f, 0.16f, lerp(t.costado, t.vientre, 0.4f))
        t.filo?.let { drawPath(Path().apply { moveTo(m.q(-0.72f, 1.4f).x, m.q(-0.72f, 1.4f).y); cubicTo(m.q(-0.4f, 1.47f).x, m.q(-0.4f, 1.47f).y, m.q(0.1f, 1.38f).x, m.q(0.1f, 1.38f).y, m.q(0.42f, 1.45f).x, m.q(0.42f, 1.45f).y) }, it.copy(alpha = 0.7f), style = androidx.compose.ui.graphics.drawscope.Stroke(0.05f * m.k)) }
    }

    // ---------------------------------------------------------------- Las gallinas

    /** Una gallina picoteando: el cuerpo de gota, la cola alzada, la cabeza baja con su cresta roja y las patas amarillas. */
    private fun DrawScope.gallina(v: MiradaColonos, b: Bestia, pluma: Color) {
        val m = Marco(p(b.x, plaza(b.z), b.z), CamaraColonos.k(b.z), b.mira)
        val t = tonos(v, b, pluma)
        val pata = v.cara(C.ESPIGA, V3(0f, 0f, -1f), CamaraColonos.lejos(b.z))
        drawLine(pata, m.q(0.0f, 0.12f), m.q(-0.02f, 0f), 0.025f * m.k); drawLine(lerp(pata, C.NEGRA, 0.3f), m.q(0.07f, 0.12f), m.q(0.09f, 0f), 0.025f * m.k)
        val cuerpo = Path().apply {
            val a = m.q(-0.2f, 0.36f); moveTo(a.x, a.y)
            val c1 = m.q(-0.1f, 0.3f); val d = m.q(0.12f, 0.26f); cubicTo(c1.x, c1.y, c1.x, c1.y, d.x, d.y)
            val e = m.q(0.24f, 0.18f); val f = m.q(0.18f, 0.1f); cubicTo(e.x, e.y, e.x, e.y, f.x, f.y)
            val g = m.q(0.0f, 0.06f); val h = m.q(-0.18f, 0.14f); cubicTo(g.x, g.y, g.x, g.y, h.x, h.y)
            val i = m.q(-0.26f, 0.26f); cubicTo(i.x, i.y, i.x, i.y, a.x, a.y)
            close()
        }
        bulto(cuerpo, m.q(0f, 0.4f).y, m.q(0f, 0.06f).y, t)
        // La cabeza, baja (picotea), con su cresta.
        val cabeza = m.q(0.26f, 0.13f)
        drawCircle(lerp(t.lomo, t.costado, 0.4f), 0.055f * m.k, cabeza)
        drawCircle(v.cara(C.LADRILLO, V3(0f, 0.5f, -1f), 0.04f), 0.03f * m.k, cabeza + Offset(0f, -0.05f * m.k))
        drawLine(v.cara(C.ESPIGA, V3(0f, 0f, -1f), 0.04f), cabeza + Offset(0.04f * m.k * b.mira, 0.01f * m.k), cabeza + Offset(0.085f * m.k * b.mira, 0.035f * m.k), 0.02f * m.k)
        t.filo?.let { drawLine(it.copy(alpha = 0.7f), m.q(-0.18f, 0.36f), m.q(0.1f, 0.27f), 0.025f * m.k) }
    }

    // ---------------------------------------------------------------- El perro

    /** El perro del pueblo, echado con la cabeza alta: pardo, con el lomo más oscuro y las orejas medio caídas. */
    private fun DrawScope.perro(v: MiradaColonos, b: Bestia) {
        val m = Marco(p(b.x, plaza(b.z), b.z), CamaraColonos.k(b.z), b.mira)
        val t = tonos(v, b, PERRO)
        val cuerpo = Path().apply {
            val a = m.q(-0.45f, 0.02f); moveTo(a.x, a.y)
            val c = m.q(-0.5f, 0.32f); val d = m.q(-0.1f, 0.3f); cubicTo(c.x, c.y, c.x, c.y, d.x, d.y)
            val e = m.q(0.2f, 0.28f); val f = m.q(0.3f, 0.05f); cubicTo(e.x, e.y, e.x, e.y, f.x, f.y)
            lineTo(m.q(0.45f, 0.02f).x, m.q(0.45f, 0.02f).y); lineTo(m.q(0.48f, 0f).x, m.q(0.48f, 0f).y); lineTo(a.x, m.q(0f, 0f).y); close()
        }
        bulto(cuerpo, m.q(0f, 0.32f).y, m.q(0f, 0f).y, t)
        // La cabeza alta, con el hocico y la oreja.
        val cabeza = Path().apply {
            val a = m.q(0.18f, 0.26f); moveTo(a.x, a.y)
            val b1 = m.q(0.24f, 0.46f); val c1 = m.q(0.34f, 0.47f); cubicTo(b1.x, b1.y, b1.x, b1.y, c1.x, c1.y)
            val d = m.q(0.46f, 0.38f); val e = m.q(0.44f, 0.34f); lineTo(d.x, d.y); lineTo(e.x, e.y)
            val f = m.q(0.32f, 0.3f); lineTo(f.x, f.y); close()
        }
        bulto(cabeza, m.q(0f, 0.47f).y, m.q(0f, 0.26f).y, t)
        drawPath(Path().apply { moveTo(m.q(0.25f, 0.45f).x, m.q(0.25f, 0.45f).y); lineTo(m.q(0.2f, 0.36f).x, m.q(0.2f, 0.36f).y); lineTo(m.q(0.29f, 0.42f).x, m.q(0.29f, 0.42f).y); close() }, lerp(t.costado, C.NEGRA, 0.35f))
        pata(m, 0.3f, 0.08f, 0.5f, 0.01f, 0.07f, lerp(t.costado, t.vientre, 0.3f))
        t.filo?.let { drawLine(it.copy(alpha = 0.6f), m.q(-0.4f, 0.28f), m.q(0.1f, 0.3f), 0.03f * m.k) }
    }
}
