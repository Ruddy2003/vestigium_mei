package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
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
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.sqrt

/**
 * Los animales, pocos y con volumen: **la yegua torda**, pequeña y fuerte, de crin corta, paciendo con la cabeza baja en
 * el borde del claro, contra el robledal oscuro (o el potro bayo, desde 2030, más chico y de patas largas); y **dos vacas
 * chicas de cuernos cortos** en el prado del pie: la pálida paciendo, la roja echada, con la cabeza alta. Cada una en
 * volúmenes (el anca, el tronco, la cruz y el pecho, el cuello con su tabla, la cabeza, las patas con sus corvejones y
 * sus cuartillas), con el lado de la luz hacia el sol, el vientre en sombra, las patas del lado lejano más oscuras, el
 * filo de luz en el lomo con el sol bajo y su sombra de contacto en la capa del claro. **A escala:** la yegua mide 1.3 m
 * a la cruz a unos 10 m (29 puntos por metro); las vacas, 1.1 m a unos 17–19 m (16–18 puntos por metro).
 */
internal object BestiasGalia {
    private val C = ColorGalia
    private val OSCURO = Color(0xFF2A2420)

    /**
     * Un animal: dónde pisa (el centro, entre las patas), cuántos puntos mide un metro, hacia dónde mira (1, a la derecha)
     * y cuánto más largas tiene las patas ([sube], en metros: el cuerpo sube y las patas se estiran).
     */
    private class Marco(val pie: Offset, val k: Float, val mira: Float, val sube: Float = 0f) {
        private fun alto(y: Float) = if (y >= 0.6f) y + sube else y + sube * (y / 0.6f)
        fun q(x: Float, y: Float) = Offset(pie.x + x * k * mira, pie.y - alto(y) * k)
    }

    private val YEGUA = Marco(Offset(103f, 210f), 29f, -1f)
    private val PACE = Marco(Offset(186f, 182f), 16f, 1f)
    private val ECHADA = Marco(Offset(222f, 191f), 18f, -1f)

    /** Los tonos de un pelo [c] con la luz del momento: la luz, el costado, el vientre, el lado lejano y el filo. */
    private class Tonos(val luz: Color, val costado: Color, val vientre: Color, val lejos: Color, val filo: Color?, val luzX: Float)

    private fun tonos(v: VistaGalia, c: Color, m: Marco, lumbre: Float = 0f): Tonos {
        val luzX = (v.sol.dir.x * 2f).coerceIn(-1f, 1f)
        // En el prado, por la tarde, la sombra de la meseta los alcanza: sin sol directo, con su forma.
        val enSombra = m.pie.x < v.bordeDeLaSombra(m.pie.y)
        fun cara(n: V3, f: Float) = v.alumbrado(if (enSombra) v.caraEnSombra(c, n) else v.cara(c, n), c, lumbre * f)
        val luz = cara(V3(0.6f * luzX, 0.8f, -0.4f), 0.4f); val costado = cara(V3(0.2f * luzX, 0.1f, -1f), 0.6f); val vientre = cara(V3(-0.3f * luzX, -1f, -0.4f), 0.2f)
        val bajo = !enSombra && !v.sol.luna && v.sol.bajo > 0.35f && v.sol.fuerza > 0.2f
        val filo = if (bajo) lerp(lerp(v.l.solColor, Color(0xFFFFC070), v.dorada), Color.White, 0.4f) else if (lumbre > 0.25f) lerp(C.LUMBRE, Color.White, 0.3f) else null
        return Tonos(lerp(luz, costado, 0.15f), costado, lerp(vientre, OSCURO, 0.22f), lerp(costado, OSCURO, 0.3f), filo, luzX * m.mira)
    }

    /** Las sombras de contacto y las que tiende el sol (van en la capa del claro). */
    fun DrawScope.sombras(v: VistaGalia, c: Color) {
        val hay = ArrayList<Triple<Marco, Float, Float>>()
        if (EscenaGalia.montura(v.m) != EscenaGalia.Montura.NINGUNA) hay += Triple(YEGUA, 1.9f, 0.9f)
        if (EscenaGalia.vacasFuera(v.m)) { hay += Triple(PACE, 1.9f, 0.85f); hay += Triple(ECHADA, 1.7f, 0.5f) }
        for ((m, largo, alto) in hay) {
            val w = largo * m.k
            drawOval(c, Offset(m.pie.x - w * 0.55f, m.pie.y - 0.12f * m.k), Size(w * 1.1f, 0.26f * m.k))
            if (v.sol.luna) continue
            val cae = v.sombraDe(m.pie, alto * m.k, 0.3f)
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

    /**
     * Una pata por sus articulaciones: puntos (x, y, ancho) en metros del marco, de arriba abajo (el muslo o el antebrazo,
     * el corvejón o la rodilla, la caña, el menudillo, la cuartilla), y al final el casco (o la pezuña), más oscuro.
     */
    private fun DrawScope.pata(m: Marco, puntos: List<Triple<Float, Float, Float>>, c: Color, casco: Color = lerp(c, Color(0xFF1E1A16), 0.6f)) {
        val q = puntos.map { m.q(it.first, it.second) }
        val izq = ArrayList<Offset>(); val der = ArrayList<Offset>()
        for (i in q.indices) {
            val d = q[minOf(i + 1, q.size - 1)] - q[maxOf(i - 1, 0)]
            val n = sqrt(d.x * d.x + d.y * d.y).coerceAtLeast(1e-3f)
            val nor = Offset(-d.y / n, d.x / n) * (puntos[i].third * m.k / 2f)
            izq += q[i] + nor; der += q[i] - nor
        }
        drawPath(poligono(izq + der.reversed()), c)
        val pie = q.last(); val w = puntos.last().third * m.k * 0.75f
        drawPath(poligono(pie + Offset(-w, -w * 0.9f), pie + Offset(w, -w * 0.9f), pie + Offset(w * 1.15f, 0f), pie + Offset(-w * 1.05f, 0f)), casco)
    }

    // ---------------------------------------------------------------- La yegua (o el potro)

    fun DrawScope.montura(v: VistaGalia) {
        when (EscenaGalia.montura(v.m)) {
            EscenaGalia.Montura.NINGUNA -> Unit
            EscenaGalia.Montura.YEGUA -> caballo(v, YEGUA, C.YEGUA, lerp(C.YEGUA, Color(0xFF3A3634), 0.62f))
            EscenaGalia.Montura.POTRO -> caballo(v, Marco(YEGUA.pie, YEGUA.k * 0.86f, YEGUA.mira, 0.16f), Color(0xFF9A6A3E), Color(0xFF2E2420))
        }
    }

    /** La pata de atrás: el muslo, el corvejón que sale hacia atrás, la caña recta, el menudillo y la cuartilla hacia delante. */
    private fun atras(x: Float, descansa: Boolean): List<Triple<Float, Float, Float>> =
        if (descansa) listOf(Triple(x, 1.0f, 0.34f), Triple(x - 0.06f, 0.72f, 0.22f), Triple(x - 0.13f, 0.48f, 0.14f), Triple(x - 0.08f, 0.42f, 0.1f),
            Triple(x - 0.02f, 0.16f, 0.08f), Triple(x, 0.13f, 0.1f), Triple(x + 0.06f, 0.04f, 0.075f))
        else listOf(Triple(x, 1.0f, 0.34f), Triple(x - 0.06f, 0.72f, 0.22f), Triple(x - 0.14f, 0.48f, 0.14f), Triple(x - 0.1f, 0.42f, 0.1f),
            Triple(x - 0.08f, 0.15f, 0.08f), Triple(x - 0.07f, 0.12f, 0.1f), Triple(x - 0.03f, 0.04f, 0.075f))

    /** La pata de delante: el antebrazo, la rodilla, la caña recta, el menudillo y la cuartilla hacia delante. */
    private fun delante(x: Float): List<Triple<Float, Float, Float>> =
        listOf(Triple(x, 0.98f, 0.26f), Triple(x + 0.01f, 0.68f, 0.16f), Triple(x + 0.02f, 0.45f, 0.12f), Triple(x + 0.02f, 0.39f, 0.09f),
            Triple(x + 0.02f, 0.15f, 0.08f), Triple(x + 0.03f, 0.12f, 0.1f), Triple(x + 0.07f, 0.04f, 0.075f))

    /**
     * Un caballo chico paciendo, de lado: el anca, el tronco con el vientre en sombra y el pecho en una sola silueta; la cruz
     * que sale por encima de la paletilla; el cuello largo que baja a la hierba, con su tabla de luz y la crin corta; la
     * cabeza con la quijada; la cola; las patas con sus corvejones y cuartillas (una de atrás descansa en la punta del casco).
     */
    private fun DrawScope.caballo(v: VistaGalia, m: Marco, pelo: Color, crin: Color) {
        val lumbre = 0.45f * v.puerta                                           // la lumbre de la escuela le llega de lado, apenas
        val t = tonos(v, pelo, m, lumbre); val tc = tonos(v, crin, m, lumbre)
        val oscuras = tonos(v, lerp(pelo, Color(0xFF3A3634), 0.4f), m, lumbre)
        // Las patas del lado lejano, un tono más oscuras.
        pata(m, atras(-0.48f, false), oscuras.lejos)
        pata(m, delante(0.56f), oscuras.lejos)
        // La cola, que cuelga del nacimiento con su caída y se abre en mechón.
        drawPath(poligono(listOf(m.q(-0.84f, 1.2f), m.q(-0.92f, 1.16f), m.q(-1.0f, 0.92f), m.q(-1.04f, 0.6f), m.q(-1.0f, 0.4f), m.q(-0.92f, 0.46f), m.q(-0.92f, 0.74f), m.q(-0.88f, 1.0f))), Brush.verticalGradient(listOf(tc.costado, tc.lejos), m.q(0f, 1.2f).y, m.q(0f, 0.4f).y))
        // El cuerpo: una sola silueta, con la luz arriba y del lado del sol, la panza en sombra.
        fun Path.c(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) { val p1 = m.q(x1, y1); val p2 = m.q(x2, y2); val p3 = m.q(x3, y3); cubicTo(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y) }
        fun Path.lomo() { val o = m.q(-0.86f, 1.12f); moveTo(o.x, o.y); c(-0.72f, 1.3f, -0.48f, 1.3f, -0.3f, 1.24f); c(-0.1f, 1.19f, 0.12f, 1.22f, 0.3f, 1.34f) }
        val cuerpo = Path().apply {
            lomo()
            c(0.4f, 1.38f, 0.6f, 1.22f, 0.66f, 0.98f)
            c(0.64f, 0.78f, 0.5f, 0.66f, 0.32f, 0.64f)
            c(0.0f, 0.6f, -0.3f, 0.6f, -0.5f, 0.7f)
            c(-0.72f, 0.74f, -0.92f, 0.92f, -0.86f, 1.12f)
            close()
        }
        val arriba = m.q(0f, 1.34f).y; val abajo = m.q(0f, 0.6f).y
        drawPath(cuerpo, Brush.verticalGradient(0f to t.luz, 0.38f to t.costado, 0.75f to lerp(t.costado, t.vientre, 0.6f), 1f to t.vientre, startY = arriba, endY = abajo))
        clipPath(cuerpo) {
            // El vientre, en sombra, y la cincha (el hueco detrás del codo).
            drawPath(ovalo(m, -0.04f, 0.63f, 0.5f, 0.1f), t.vientre)
            drawPath(ovalo(m, 0.36f, 0.72f, 0.09f, 0.12f), lerp(t.costado, t.vientre, 0.7f))
        }
        // El anca y la paletilla, dos volúmenes apenas más claros; la cruz, que asoma por encima.
        bulto(m, ovalo(m, -0.56f, 1.02f, 0.3f, 0.26f), -0.56f, 1.02f, 0.3f, 0.26f, t)
        bulto(m, ovalo(m, 0.42f, 0.98f, 0.22f, 0.27f), 0.42f, 0.98f, 0.22f, 0.27f, t)
        // Las motas de la capa torda, unas pocas más oscuras.
        if (pelo == C.YEGUA) for ((x, y) in listOf(-0.6f to 1.05f, -0.4f to 0.92f, -0.15f to 1.0f, 0.1f to 0.9f, 0.3f to 1.06f)) drawCircle(lerp(t.costado, crin, 0.25f).copy(alpha = 0.6f), 0.05f * m.k, m.q(x, y))
        // El cuello, que baja hasta la hierba: la silueta, la tabla de luz en su costado y la crin corta en la cresta.
        val cuello = poligono(listOf(m.q(0.24f, 1.3f), m.q(0.34f, 1.4f), m.q(0.56f, 1.3f), m.q(0.8f, 1.02f), m.q(0.96f, 0.7f), m.q(1.04f, 0.52f), m.q(0.9f, 0.42f), m.q(0.78f, 0.62f), m.q(0.66f, 0.84f), m.q(0.62f, 0.98f)))
        drawPath(cuello, Brush.linearGradient(listOf(t.costado, lerp(t.costado, t.vientre, 0.55f)), m.q(0.6f, 1.2f), m.q(0.72f, 0.7f)))
        drawPath(poligono(listOf(m.q(0.4f, 1.28f), m.q(0.62f, 1.2f), m.q(0.84f, 0.92f), m.q(0.94f, 0.68f), m.q(0.86f, 0.64f), m.q(0.74f, 0.86f), m.q(0.56f, 1.08f), m.q(0.42f, 1.16f))), lerp(t.luz, t.costado, 0.25f))
        drawPath(poligono(listOf(m.q(0.3f, 1.38f), m.q(0.36f, 1.43f), m.q(0.58f, 1.33f), m.q(0.83f, 1.04f), m.q(1.0f, 0.7f), m.q(0.95f, 0.68f), m.q(0.78f, 1.0f), m.q(0.54f, 1.26f))), tc.costado)
        // La cabeza, larga, con la quijada redonda, el hocico en la hierba, la oreja y el ojo.
        // La cabeza: la frente recta que baja al hocico, la quijada ancha y redonda detrás, el morro más angosto y oscuro.
        val cabeza = poligono(listOf(m.q(0.97f, 0.66f), m.q(1.08f, 0.52f), m.q(1.17f, 0.22f), m.q(1.21f, 0.09f), m.q(1.17f, 0.02f), m.q(1.1f, 0.03f),
            m.q(1.04f, 0.14f), m.q(0.99f, 0.26f), m.q(0.9f, 0.34f), m.q(0.87f, 0.46f)))
        drawPath(cabeza, Brush.linearGradient(listOf(lerp(t.luz, t.costado, 0.4f), t.costado, lerp(t.costado, crin, 0.55f)), m.q(1.0f, 0.62f), m.q(1.16f, 0.04f)))
        bulto(m, ovalo(m, 0.95f, 0.38f, 0.1f, 0.12f), 0.95f, 0.38f, 0.1f, 0.12f, t)                               // la quijada
        drawPath(ovalo(m, 1.16f, 0.07f, 0.055f, 0.05f), lerp(t.costado, crin, 0.6f))                             // el morro
        drawCircle(lerp(crin, OSCURO, 0.4f), 0.018f * m.k, m.q(1.17f, 0.1f))                                     // el ollar
        drawPath(poligono(m.q(0.95f, 0.64f), m.q(0.9f, 0.77f), m.q(1.0f, 0.65f)), tc.costado)                    // las orejas
        drawPath(poligono(m.q(0.99f, 0.66f), m.q(0.98f, 0.79f), m.q(1.04f, 0.65f)), lerp(tc.costado, t.costado, 0.4f))
        drawPath(poligono(m.q(0.98f, 0.66f), m.q(1.1f, 0.58f), m.q(1.0f, 0.6f)), tc.costado)                     // el copete
        drawCircle(lerp(t.vientre, OSCURO, 0.5f), 0.028f * m.k, m.q(1.04f, 0.48f))                              // el ojo
        // Las patas de este lado: la de atrás descansa, en la punta del casco.
        val pierna = lerp(t.costado, oscuras.costado, 0.4f)
        pata(m, atras(-0.6f, true), pierna)
        pata(m, delante(0.4f), pierna)
        // El filo de luz del lomo con el sol bajo (dorado por la tarde), o el de la lumbre.
        t.filo?.let { filo -> clipPath(cuerpo) { drawPath(Path().apply { lomo() }, filo.copy(alpha = 0.8f), style = Stroke(0.07f * m.k, cap = StrokeCap.Round)) } }
    }

    // ---------------------------------------------------------------- Las vacas

    fun DrawScope.vacas(v: VistaGalia) {
        if (!EscenaGalia.vacasFuera(v.m)) return
        vacaPaciendo(v, PACE, C.VACA_PALIDA)
        vacaEchada(v, ECHADA, C.VACA)
    }

    private fun T(x: Float, y: Float, w: Float) = Triple(x, y, w)

    /** El cuerno corto, claro y con la punta oscura, que sale de la nuca, se abre y sube. */
    private fun DrawScope.cuerno(v: VistaGalia, m: Marco, x: Float, y: Float, dx: Float, dy: Float) {
        val hueso = lerp(v.cara(C.PIEDRA, V3(0f, 1f, -0.3f)), Color.White, 0.25f)
        val medio = m.q(x + dx * 0.55f, y + dy * 0.75f)
        drawLine(hueso, m.q(x, y), medio, 0.075f * m.k, StrokeCap.Round)
        drawLine(lerp(hueso, OSCURO, 0.45f), medio, m.q(x + dx, y + dy), 0.055f * m.k, StrokeCap.Round)
    }

    /** La cola de vaca: un rabo fino que cuelga y su borla oscura. */
    private fun DrawScope.cola(m: Marco, t: Tonos, de: Offset, a: Offset) {
        drawLine(t.costado, m.q(de.x, de.y), m.q(a.x, a.y), 0.045f * m.k, StrokeCap.Round)
        drawPath(ovalo(m, a.x, a.y - 0.04f, 0.04f, 0.09f), lerp(t.lejos, OSCURO, 0.4f))
    }

    /**
     * Una vaca chica de cuernos cortos, de lado, paciendo: el tronco hondo y largo con el lomo recto, la punta de la cadera
     * y el anca cuadrada, la ubre, la papada colgando del cuello, la cabeza ancha con el morro oscuro en la hierba, los
     * cuernos abiertos y la oreja de lado; las patas cortas y gruesas con sus corvejones.
     */
    private fun DrawScope.vacaPaciendo(v: VistaGalia, m: Marco, pelo: Color) {
        val t = tonos(v, pelo, m)
        val morro = lerp(t.costado, OSCURO, 0.62f)
        // Las patas del lado lejano y la cola.
        pata(m, listOf(T(-0.6f, 0.74f, 0.26f), T(-0.66f, 0.42f, 0.14f), T(-0.66f, 0.36f, 0.11f), T(-0.62f, 0.1f, 0.09f), T(-0.6f, 0.03f, 0.1f)), t.lejos)
        pata(m, listOf(T(0.5f, 0.66f, 0.2f), T(0.52f, 0.32f, 0.12f), T(0.52f, 0.1f, 0.095f), T(0.54f, 0.03f, 0.1f)), t.lejos)
        cola(m, t, Offset(-0.84f, 1.04f), Offset(-0.92f, 0.36f))
        // El tronco: una sola silueta, el lomo recto, el vientre hondo.
        fun Path.c(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) { val p1 = m.q(x1, y1); val p2 = m.q(x2, y2); val p3 = m.q(x3, y3); cubicTo(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y) }
        val cuerpo = Path().apply {
            val o = m.q(-0.84f, 1.05f); moveTo(o.x, o.y)
            c(-0.5f, 1.1f, 0.1f, 1.06f, 0.4f, 1.13f)
            c(0.58f, 1.15f, 0.72f, 1.0f, 0.72f, 0.82f)
            c(0.72f, 0.66f, 0.62f, 0.53f, 0.46f, 0.52f)
            c(0.1f, 0.47f, -0.3f, 0.47f, -0.56f, 0.56f)
            c(-0.74f, 0.6f, -0.92f, 0.72f, -0.9f, 0.9f)
            c(-0.89f, 0.98f, -0.88f, 1.03f, -0.84f, 1.05f)
            close()
        }
        drawPath(cuerpo, Brush.verticalGradient(0f to t.luz, 0.4f to t.costado, 0.8f to lerp(t.costado, t.vientre, 0.6f), 1f to t.vientre, startY = m.q(0f, 1.14f).y, endY = m.q(0f, 0.48f).y))
        clipPath(cuerpo) { drawPath(ovalo(m, -0.1f, 0.5f, 0.56f, 0.09f), t.vientre) }
        bulto(m, ovalo(m, -0.62f, 0.86f, 0.26f, 0.22f), -0.62f, 0.86f, 0.26f, 0.22f, t)                    // el anca
        bulto(m, ovalo(m, 0.46f, 0.88f, 0.22f, 0.24f), 0.46f, 0.88f, 0.22f, 0.24f, t)                      // la paletilla
        drawCircle(lerp(t.luz, Color.White, 0.12f), 0.055f * m.k, m.q(-0.6f, 1.07f))                        // la punta de la cadera
        drawPath(ovalo(m, -0.42f, 0.5f, 0.1f, 0.06f), lerp(t.vientre, Color(0xFFD8A090), 0.35f))           // la ubre
        // El cuello que baja a la hierba, la papada que cuelga y la cabeza ancha.
        drawPath(poligono(listOf(m.q(0.3f, 1.12f), m.q(0.52f, 1.13f), m.q(0.74f, 0.98f), m.q(0.92f, 0.72f), m.q(1.0f, 0.58f), m.q(0.88f, 0.44f), m.q(0.74f, 0.56f), m.q(0.64f, 0.68f))),
            Brush.linearGradient(listOf(t.luz, t.costado, lerp(t.costado, t.vientre, 0.5f)), m.q(0.6f, 1.14f), m.q(0.8f, 0.5f)))
        drawPath(poligono(listOf(m.q(0.88f, 0.44f), m.q(0.78f, 0.36f), m.q(0.68f, 0.46f), m.q(0.62f, 0.6f), m.q(0.7f, 0.56f))), t.vientre)  // la papada
        val cabeza = poligono(listOf(m.q(0.9f, 0.66f), m.q(1.08f, 0.62f), m.q(1.18f, 0.3f), m.q(1.2f, 0.12f), m.q(1.06f, 0.04f), m.q(0.94f, 0.12f), m.q(0.84f, 0.4f)))
        drawPath(cabeza, Brush.linearGradient(listOf(t.costado, lerp(t.costado, morro, 0.3f)), m.q(0.96f, 0.64f), m.q(1.12f, 0.1f)))
        drawPath(ovalo(m, 1.12f, 0.1f, 0.09f, 0.075f), morro)                                               // el morro
        cuerno(v, m, 1.05f, 0.62f, -0.03f, 0.16f)                                                         // el cuerno de allá
        drawPath(poligono(m.q(0.9f, 0.6f), m.q(0.78f, 0.6f), m.q(0.84f, 0.55f)), lerp(t.costado, t.vientre, 0.4f))    // la oreja, de lado
        cuerno(v, m, 0.96f, 0.64f, 0.1f, 0.15f)
        drawCircle(lerp(t.vientre, OSCURO, 0.5f), 0.028f * m.k, m.q(1.02f, 0.44f))                          // el ojo
        // Las patas de este lado.
        val pierna = lerp(t.costado, OSCURO, 0.18f)                                                       // las patas, un poco más oscuras
        pata(m, listOf(T(-0.7f, 0.78f, 0.3f), T(-0.68f, 0.56f, 0.2f), T(-0.76f, 0.38f, 0.13f), T(-0.74f, 0.32f, 0.11f), T(-0.7f, 0.1f, 0.095f), T(-0.68f, 0.03f, 0.105f)), pierna)
        pata(m, listOf(T(0.42f, 0.7f, 0.24f), T(0.44f, 0.5f, 0.17f), T(0.45f, 0.32f, 0.12f), T(0.45f, 0.1f, 0.095f), T(0.47f, 0.03f, 0.105f)), pierna)
        t.filo?.let { filo -> clipPath(cuerpo) { drawLine(filo.copy(alpha = 0.75f), m.q(-0.84f, 1.07f), m.q(0.42f, 1.14f), 0.07f * m.k, StrokeCap.Round) } }
    }

    /**
     * Una vaca chica echada, de lado, rumiando con la cabeza alta: el tronco como un montículo con la cadera arriba, la
     * pata de atrás doblada con el casco asomando bajo la panza, la de delante recogida con la rodilla adelante; el cuello
     * grueso, la papada, la cabeza de perfil con el morro claro, el cuerno y la oreja de lado; la cola echada junto al anca.
     */
    private fun DrawScope.vacaEchada(v: VistaGalia, m: Marco, pelo: Color) {
        val t = tonos(v, pelo, m)
        val morro = lerp(t.costado, Color(0xFFD8B8A0), 0.45f)
        fun Path.c(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) { val p1 = m.q(x1, y1); val p2 = m.q(x2, y2); val p3 = m.q(x3, y3); cubicTo(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y) }
        val cuerpo = Path().apply {
            val o = m.q(-0.86f, 0.06f); moveTo(o.x, o.y)
            c(-0.96f, 0.3f, -0.9f, 0.62f, -0.6f, 0.72f)
            c(-0.3f, 0.74f, 0.1f, 0.68f, 0.3f, 0.76f)
            c(0.48f, 0.78f, 0.6f, 0.6f, 0.6f, 0.36f)
            c(0.6f, 0.18f, 0.56f, 0.06f, 0.48f, 0.02f)
            lineTo(m.q(-0.7f, 0.0f).x, m.q(-0.7f, 0.0f).y)
            close()
        }
        drawPath(cuerpo, Brush.verticalGradient(0f to t.luz, 0.45f to t.costado, 1f to t.vientre, startY = m.q(0f, 0.78f).y, endY = m.q(0f, 0f).y))
        cola(m, t, Offset(-0.84f, 0.6f), Offset(-0.98f, 0.12f))
        // El anca con la pata de atrás doblada, el casco asomando hacia delante bajo la panza; la punta de la cadera.
        drawPath(curva(listOf(m.q(-0.22f, 0.12f), m.q(-0.3f, 0.36f), m.q(-0.44f, 0.56f), m.q(-0.64f, 0.66f))), lerp(t.costado, t.vientre, 0.55f), style = Stroke(0.045f * m.k, cap = StrokeCap.Round))
        pata(m, listOf(T(-0.32f, 0.12f, 0.16f), T(-0.04f, 0.1f, 0.1f), T(0.1f, 0.08f, 0.09f)), t.vientre)
        drawCircle(lerp(t.luz, Color.White, 0.12f), 0.055f * m.k, m.q(-0.58f, 0.73f))
        // La pata de delante recogida, la rodilla adelante.
        pata(m, listOf(T(0.42f, 0.18f, 0.18f), T(0.66f, 0.1f, 0.11f), T(0.78f, 0.06f, 0.09f)), t.lejos)
        // El cuello grueso que sube, la papada y la cabeza vuelta hacia quien mira: la cara ancha arriba y el morro claro, los
        // dos cuernos que se abren y suben, las orejas de lado bajo los cuernos.
        drawPath(poligono(listOf(m.q(0.2f, 0.74f), m.q(0.48f, 0.9f), m.q(0.66f, 0.98f), m.q(0.9f, 0.92f), m.q(0.74f, 0.6f), m.q(0.56f, 0.36f))),
            Brush.linearGradient(listOf(t.luz, t.costado), m.q(0.5f, 1.0f), m.q(0.62f, 0.4f)))
        drawPath(poligono(listOf(m.q(0.86f, 0.7f), m.q(0.74f, 0.52f), m.q(0.6f, 0.42f), m.q(0.62f, 0.64f))), t.vientre)  // la papada
        val orejas = lerp(t.costado, t.vientre, 0.35f)
        drawPath(poligono(m.q(0.66f, 1.0f), m.q(0.5f, 0.99f), m.q(0.54f, 0.94f), m.q(0.66f, 0.95f)), orejas)
        drawPath(poligono(m.q(0.92f, 1.0f), m.q(1.08f, 0.99f), m.q(1.04f, 0.94f), m.q(0.92f, 0.95f)), orejas)
        val cara = poligono(listOf(m.q(0.65f, 1.05f), m.q(0.93f, 1.05f), m.q(0.92f, 0.86f), m.q(0.87f, 0.68f), m.q(0.79f, 0.62f), m.q(0.71f, 0.68f), m.q(0.66f, 0.86f)))
        drawPath(cara, Brush.verticalGradient(listOf(lerp(t.luz, t.costado, 0.3f), lerp(t.costado, OSCURO, 0.12f)), m.q(0f, 1.05f).y, m.q(0f, 0.66f).y))
        drawPath(ovalo(m, 0.79f, 0.68f, 0.09f, 0.06f), morro)                                                // el morro
        for (x in listOf(0.75f, 0.83f)) drawCircle(lerp(morro, OSCURO, 0.55f), 0.016f * m.k, m.q(x, 0.67f))   // los ollares
        for (x in listOf(0.69f, 0.89f)) drawCircle(lerp(t.vientre, OSCURO, 0.55f), 0.024f * m.k, m.q(x, 0.92f))  // los ojos
        cuerno(v, m, 0.67f, 1.04f, -0.1f, 0.15f); cuerno(v, m, 0.91f, 1.04f, 0.1f, 0.15f)
        t.filo?.let { filo -> clipPath(cuerpo) { drawLine(filo.copy(alpha = 0.75f), m.q(-0.62f, 0.74f), m.q(0.3f, 0.78f), 0.07f * m.k, StrokeCap.Round) } }
    }
}
