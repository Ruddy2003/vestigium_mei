package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono

/**
 * Los animales, pocos y con volumen (fase 1: los volúmenes; el detalle va después): **la yegua torda**, pequeña y fuerte,
 * de crin corta, paciendo con la cabeza baja en el borde del claro, contra el robledal oscuro (o el potro bayo, desde
 * 2030); y **dos vacas chicas de cuernos cortos** en el prado de la ladera, una pálida y otra roja. Cada una en
 * volúmenes (el anca, el tronco, el pecho, el cuello y la cabeza, las patas), con el lado de la luz hacia el sol, el
 * vientre en sombra, las patas del lado lejano más oscuras y su sombra de contacto en la capa del claro. **A escala:**
 * la yegua mide 1.3 m a la cruz a unos 10 m (29 puntos por metro); las vacas, 1.1 m a unos 20 m (14–15 puntos por metro).
 */
internal object BestiasGalia {
    private val C = ColorGalia

    /** Un animal: dónde pisa (el centro, entre las patas), cuántos puntos mide un metro, y hacia dónde mira (1, a la derecha). */
    private class Marco(val pie: Offset, val k: Float, val mira: Float) {
        fun q(x: Float, y: Float) = Offset(pie.x + x * k * mira, pie.y - y * k)
    }

    private val YEGUA = Marco(Offset(103f, 210f), 29f, -1f)
    private val VACAS = listOf(Marco(Offset(190f, 183f), 14f, 1f) to C.VACA_PALIDA, Marco(Offset(226f, 187f), 15f, -1f) to C.VACA)

    /** Los tonos de un pelo [c] con la luz del momento: la luz, el costado, el vientre, el lado lejano y el filo. */
    private class Tonos(val luz: Color, val costado: Color, val vientre: Color, val lejos: Color, val filo: Color?, val luzX: Float)

    private fun tonos(v: VistaGalia, c: Color, m: Marco, lumbre: Float = 0f): Tonos {
        val luzX = (v.sol.dir.x * 2f).coerceIn(-1f, 1f)
        fun cara(n: V3, f: Float) = v.alumbrado(v.cara(c, n), c, lumbre * f)
        val luz = cara(V3(0.6f * luzX, 0.8f, -0.4f), 0.4f); val costado = cara(V3(0.2f * luzX, 0.1f, -1f), 0.6f); val vientre = cara(V3(-0.3f * luzX, -1f, -0.4f), 0.2f)
        val bajo = !v.sol.luna && v.sol.bajo > 0.35f && v.sol.fuerza > 0.2f
        val filo = if (bajo) lerp(v.l.solColor, Color.White, 0.45f) else if (lumbre > 0.25f) lerp(C.LUMBRE, Color.White, 0.3f) else null
        val oscuro = Color(0xFF2A2420)
        return Tonos(lerp(luz, costado, 0.15f), costado, lerp(vientre, oscuro, 0.2f), lerp(costado, oscuro, 0.3f), filo, luzX * m.mira)
    }

    /** Las sombras de contacto y las que tiende el sol (van en la capa del claro). */
    fun DrawScope.sombras(v: VistaGalia, c: Color) {
        val hay = ArrayList<Pair<Marco, Float>>()
        if (EscenaGalia.montura(v.m) != EscenaGalia.Montura.NINGUNA) hay += YEGUA to 1.9f
        if (EscenaGalia.vacasFuera(v.m)) for ((m, _) in VACAS) hay += m to 1.7f
        for ((m, largo) in hay) {
            val w = largo * m.k
            drawOval(c, Offset(m.pie.x - w * 0.55f, m.pie.y - 0.12f * m.k), Size(w * 1.1f, 0.26f * m.k))
            if (v.sol.luna) continue
            val cae = v.sombraDe(m.pie, 0.9f * m.k, 0.3f)
            drawOval(c, Rect(Offset(minOf(m.pie.x, cae.x) - w * 0.4f, minOf(m.pie.y, cae.y) - 0.1f * m.k), Offset(maxOf(m.pie.x, cae.x) + w * 0.4f, maxOf(m.pie.y, cae.y) + 0.12f * m.k)))
        }
    }

    // ---------------------------------------------------------------- Las piezas

    private fun ovalo(m: Marco, cx: Float, cy: Float, rx: Float, ry: Float): Path {
        val c = m.q(cx, cy)
        return Path().apply { addOval(Rect(c.x - rx * m.k, c.y - ry * m.k, c.x + rx * m.k, c.y + ry * m.k)) }
    }

    /** Un volumen redondo: el claro hacia la luz y arriba, el costado y el vientre en sombra. */
    private fun DrawScope.bulto(m: Marco, forma: Path, cx: Float, cy: Float, rx: Float, ry: Float, t: Tonos) {
        val c = m.q(cx, cy); val r = maxOf(rx, ry) * m.k
        val luz = c + Offset(t.luzX * m.mira * rx * m.k * 0.45f, -ry * m.k * 0.55f)
        drawPath(forma, Brush.radialGradient(0f to t.luz, 0.45f to t.costado, 0.85f to lerp(t.costado, t.vientre, 0.7f), 1f to t.vientre, center = luz, radius = r * 1.55f))
    }

    /** Una pata: un trazo que se adelgaza, con su casco (o su pezuña) oscuro. */
    private fun DrawScope.pata(m: Marco, x0: Float, y0: Float, x1: Float, y1: Float, grueso: Float, c: Color, rodilla: Float = 0f) {
        val a = m.q(x0, y0); val b = m.q(x1, y1); val r = m.q((x0 + x1) / 2f + rodilla, (y0 + y1) / 2f)
        val g0 = grueso * m.k; val g1 = grueso * 0.5f * m.k; val gr = grueso * 0.62f * m.k
        drawPath(poligono(listOf(Offset(a.x - g0 / 2f, a.y), Offset(a.x + g0 / 2f, a.y), Offset(r.x + gr / 2f, r.y), Offset(b.x + g1 / 2f, b.y), Offset(b.x - g1 / 2f, b.y), Offset(r.x - gr / 2f, r.y))), c)
        drawLine(lerp(c, Color(0xFF221C18), 0.6f), Offset(b.x - g1 * 0.7f, b.y - g1 * 0.3f), Offset(b.x + g1 * 0.8f, b.y - g1 * 0.3f), g1 * 0.8f)
    }

    // ---------------------------------------------------------------- La yegua (o el potro)

    fun DrawScope.montura(v: VistaGalia) {
        when (EscenaGalia.montura(v.m)) {
            EscenaGalia.Montura.NINGUNA -> Unit
            EscenaGalia.Montura.YEGUA -> caballo(v, YEGUA, C.YEGUA, lerp(C.YEGUA, Color(0xFF3A3634), 0.62f), 1f)
            EscenaGalia.Montura.POTRO -> caballo(v, Marco(YEGUA.pie, YEGUA.k * 0.9f, YEGUA.mira), Color(0xFF9A6A3E), Color(0xFF2E2420), 1.08f)
        }
    }

    /**
     * Un caballo chico paciendo, de lado y mirando a la izquierda: el anca, el tronco y el pecho en una sola silueta,
     * el cuello que baja largo hasta la hierba y la cabeza; las patas cortas y fuertes. [patas] las alarga (el potro).
     */
    private fun DrawScope.caballo(v: VistaGalia, m: Marco, pelo: Color, crin: Color, patas: Float) {
        val lumbre = 0.55f * v.lumbres                                           // la lumbre de la escuela le llega de lado
        val t = tonos(v, pelo, m, lumbre); val tc = tonos(v, crin, m, lumbre)
        val oscuras = tonos(v, lerp(pelo, Color(0xFF3A3634), 0.4f), m, lumbre)
        val alto = 0.72f * patas
        // Las patas del lado lejano.
        pata(m, -0.5f, alto + 0.12f, -0.46f, 0f, 0.24f, oscuras.lejos, rodilla = 0.05f)
        pata(m, 0.42f, alto + 0.1f, 0.5f, 0f, 0.22f, oscuras.lejos)
        // La cola.
        drawPath(poligono(m.q(-0.86f, 1.12f), m.q(-0.78f, 1.16f), m.q(-0.9f, 0.42f), m.q(-1.0f, 0.46f)), tc.costado)
        // El cuerpo: una sola silueta, con la luz arriba y del lado del sol, la panza en sombra.
        fun Path.c(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) { val p1 = m.q(x1, y1); val p2 = m.q(x2, y2); val p3 = m.q(x3, y3); cubicTo(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y) }
        val cuerpo = Path().apply {
            val o = m.q(-0.86f, 1.12f); moveTo(o.x, o.y)
            c(-0.72f, 1.3f, -0.48f, 1.3f, -0.3f, 1.24f)
            c(-0.1f, 1.19f, 0.16f, 1.22f, 0.36f, 1.3f)
            c(0.56f, 1.22f, 0.72f, 1.0f, 0.66f, 0.84f)
            c(0.5f, 0.64f, 0.1f, 0.56f, -0.4f, 0.64f)
            c(-0.72f, 0.74f, -0.92f, 0.92f, -0.86f, 1.12f)
            close()
        }
        val arriba = m.q(0f, 1.3f).y; val abajo = m.q(0f, 0.62f).y
        drawPath(cuerpo, Brush.verticalGradient(0f to t.luz, 0.4f to t.costado, 0.8f to lerp(t.costado, t.vientre, 0.6f), 1f to t.vientre, startY = arriba, endY = abajo))
        // El anca y la paletilla, dos volúmenes apenas más claros.
        bulto(m, ovalo(m, -0.56f, 1.02f, 0.3f, 0.26f), -0.56f, 1.02f, 0.3f, 0.26f, t)
        bulto(m, ovalo(m, 0.4f, 0.98f, 0.24f, 0.26f), 0.4f, 0.98f, 0.24f, 0.26f, t)
        // Las motas de la capa torda, unas pocas más oscuras.
        if (pelo == C.YEGUA) for ((x, y) in listOf(-0.6f to 1.05f, -0.4f to 0.92f, -0.15f to 1.0f, 0.1f to 0.9f, 0.3f to 1.06f)) drawCircle(lerp(t.costado, crin, 0.25f).copy(alpha = 0.6f), 0.05f * m.k, m.q(x, y))
        // El cuello, que baja hasta la hierba, y la cabeza.
        val cuello = poligono(listOf(m.q(0.24f, 1.26f), m.q(0.5f, 1.2f), m.q(0.86f, 0.82f), m.q(1.02f, 0.5f), m.q(0.86f, 0.42f), m.q(0.68f, 0.68f), m.q(0.56f, 0.9f)))
        drawPath(cuello, Brush.linearGradient(listOf(t.luz, t.costado, lerp(t.costado, t.vientre, 0.5f)), m.q(0.5f, 1.2f), m.q(0.7f, 0.7f)))
        drawPath(poligono(listOf(m.q(0.3f, 1.3f), m.q(0.52f, 1.24f), m.q(0.9f, 0.84f), m.q(0.84f, 0.8f), m.q(0.48f, 1.18f))), tc.costado)
        val cabeza = poligono(listOf(m.q(0.88f, 0.56f), m.q(1.04f, 0.52f), m.q(1.2f, 0.14f), m.q(1.16f, 0.04f), m.q(1.04f, 0.06f), m.q(0.84f, 0.42f)))
        drawPath(cabeza, Brush.linearGradient(listOf(t.costado, lerp(t.costado, crin, 0.55f)), m.q(0.9f, 0.5f), m.q(1.16f, 0.06f)))
        drawPath(poligono(m.q(0.92f, 0.56f), m.q(0.98f, 0.66f), m.q(1.0f, 0.55f)), tc.costado)                // la oreja
        // Las patas de este lado.
        val pierna = lerp(t.costado, oscuras.costado, 0.55f)
        pata(m, -0.58f, alto + 0.14f, -0.6f, 0f, 0.26f, pierna, rodilla = -0.04f)
        pata(m, 0.46f, alto + 0.12f, 0.4f, 0f, 0.23f, pierna)
        // El filo de luz del lomo con el sol bajo, o de la lumbre.
        t.filo?.let { filo -> drawPath(Path().apply { val o = m.q(-0.84f, 1.14f); moveTo(o.x, o.y); c(-0.72f, 1.3f, -0.48f, 1.3f, -0.3f, 1.24f); c(-0.1f, 1.19f, 0.16f, 1.22f, 0.36f, 1.3f) }, filo.copy(alpha = 0.75f), style = androidx.compose.ui.graphics.drawscope.Stroke(0.9f, cap = StrokeCap.Round)) }
    }

    // ---------------------------------------------------------------- Las vacas

    fun DrawScope.vacas(v: VistaGalia) {
        if (!EscenaGalia.vacasFuera(v.m)) return
        for ((m, pelo) in VACAS) vaca(v, m, pelo)
    }

    /** Una vaca chica de cuernos cortos, de lado, paciendo: un tronco largo y hondo, la cabeza baja, las patas cortas. */
    private fun DrawScope.vaca(v: VistaGalia, m: Marco, pelo: Color) {
        val t = tonos(v, pelo, m)
        val oscura = Color(0xFF2E2622)
        pata(m, -0.5f, 0.6f, -0.48f, 0f, 0.2f, t.lejos); pata(m, 0.44f, 0.6f, 0.46f, 0f, 0.18f, t.lejos)
        drawLine(t.costado, m.q(-0.78f, 0.98f), m.q(-0.84f, 0.36f), 0.07f * m.k)                                  // la cola
        val cuerpo = poligono(listOf(m.q(-0.8f, 1.02f), m.q(-0.6f, 1.1f), m.q(0.4f, 1.08f), m.q(0.6f, 1.02f), m.q(0.66f, 0.72f), m.q(0.4f, 0.56f), m.q(-0.5f, 0.56f), m.q(-0.8f, 0.7f)))
        drawPath(cuerpo, Brush.verticalGradient(0f to t.luz, 0.45f to t.costado, 1f to t.vientre, startY = m.q(0f, 1.1f).y, endY = m.q(0f, 0.56f).y))
        bulto(m, ovalo(m, -0.58f, 0.9f, 0.24f, 0.2f), -0.58f, 0.9f, 0.24f, 0.2f, t)
        // El cuello y la cabeza, bajos, hacia la hierba.
        drawPath(poligono(listOf(m.q(0.5f, 1.02f), m.q(0.78f, 0.82f), m.q(0.98f, 0.42f), m.q(0.84f, 0.36f), m.q(0.58f, 0.66f))), Brush.verticalGradient(listOf(t.costado, t.vientre), m.q(0f, 1.02f).y, m.q(0f, 0.36f).y))
        drawPath(poligono(listOf(m.q(0.84f, 0.5f), m.q(1.04f, 0.46f), m.q(1.08f, 0.22f), m.q(0.94f, 0.18f))), lerp(t.costado, oscura, 0.25f))
        drawLine(lerp(v.cara(C.PIEDRA, V3(0f, 1f, -0.3f)), Color.White, 0.1f), m.q(0.9f, 0.5f), m.q(0.84f, 0.6f), 0.06f * m.k, StrokeCap.Round)   // el cuerno corto
        pata(m, -0.56f, 0.62f, -0.58f, 0f, 0.21f, t.costado); pata(m, 0.4f, 0.62f, 0.36f, 0f, 0.19f, t.costado)
    }
}
