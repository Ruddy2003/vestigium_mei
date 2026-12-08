package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.plaza
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Clima

/**
 * Los animales de la plaza (ronda de exteriores), **pocos y con volumen**: la mula con la cabeza metida en el abrevadero, dos gallinas
 * junto a la casa común y, de noche junto a la fogata (o antes de que llegue la mula), el perro echado. Cada uno en
 * volúmenes separados (el anca, el tronco, la cruz y el pecho, el cuello, la cabeza, las patas), cada volumen con su lado
 * de luz hacia donde está la luz del cuadro (el sol o, de noche, la fogata) y su vientre en sombra, las patas del lado
 * lejano un tono más oscuras, un filo de luz en el lomo con el sol bajo y su sombra en el suelo (en la capa de la plaza).
 * **A escala**: su alto en metros por lo que mide un metro donde pisan (una gallina, 0.4 m; la mula, 1.45 m a la cruz).
 */
internal object BestiasColonos {
    /** Si las gallinas están fuera: de día, sin lluvia ni nieve, y no en el encierro. */
    internal fun gallinasFuera(m: Momento): Boolean {
        val h = m.hora; val clima = m.ficha.clima
        return h >= 6.5 && h < 19.5 && EscenaColonos.lugar(m) != EscenaColonos.Lugar.ENCIERRO &&
            clima != Clima.LLUVIA && clima != Clima.TORMENTA && clima != Clima.NIEVE
    }

    private val C = ColorColonos
    private val GALLINAS = listOf(Color(0xFF8E5A34), Color(0xFFE6DFD0))
    private val PERRO = lerp(C.ESPIGA, C.OXIDO, 0.45f)
    /** La mula: parda gris, con el hocico, el vientre y la cara de dentro de las patas más claros, y la crin oscura. */
    private val MULA = lerp(lerp(C.TABLA, C.LAMINA, 0.35f), C.OXIDO, 0.12f)
    private val HARINA = lerp(MULA, C.CAL, 0.45f)
    private val CRIN = lerp(MULA, C.NEGRA, 0.55f)

    /** El abrevadero: un cajón de tablas a lo largo de z, delante de la cabeza de la mula (x, z0..z1). */
    private const val PILA_X = 2.0f
    private const val PILA_Z0 = 7.75f
    private const val PILA_Z1 = 8.75f
    private const val PILA_ANCHO = 0.45f
    private const val PILA_ALTO = 0.45f

    /** Un animal: dónde pisa (x, z), hacia dónde mira (1, a la derecha) y qué es. */
    private class Bestia(val x: Float, val z: Float, val mira: Float, val cual: Int, val largo: Float, val alto: Float)

    private const val MULA_ = 0
    private const val GALLINA = 1
    private const val PERRO_ECHADO = 2

    private fun hoy(v: MiradaColonos): List<Bestia> {
        if (v.encierro) return emptyList()
        val lista = ArrayList<Bestia>()
        val mula = EscenaColonos.mula(v.m)
        if (mula) lista += Bestia(1.0f, 8.3f, 1f, MULA_, 2.0f, 1.45f)
        if (gallinasFuera(v.m) && !v.asedio) {
            lista += Bestia(-2.35f, 7.9f, 1f, GALLINA, 0.42f, 0.4f)
            lista += Bestia(-1.75f, 8.25f, -1f, GALLINA + 10, 0.42f, 0.4f)
        }
        val lluvia = v.clima == Clima.LLUVIA || v.clima == Clima.TORMENTA
        if (!lluvia && !(v.asedio && v.noche > 0.5f) && (v.lumbre > 0.05f || !mula)) {
            lista += if (v.lumbre > 0.05f) Bestia(-2.0f, 8.6f, 1f, PERRO_ECHADO, 0.9f, 0.42f) else Bestia(-2.7f, 8.5f, 1f, PERRO_ECHADO, 0.9f, 0.42f)
        }
        return lista.sortedByDescending { it.z }
    }

    private fun conMula(v: MiradaColonos): Boolean = !v.encierro && EscenaColonos.mula(v.m)

    /** Las sombras de los animales en la plaza: la de contacto bajo cada uno y la que tiende el sol. */
    fun DrawScope.sombras(v: MiradaColonos, c: Color) {
        for (b in hoy(v)) {
            val g = plaza(b.z); val k = CamaraColonos.k(b.z)
            val pie = p(b.x, g, b.z)
            drawOval(c, Offset(pie.x - b.largo * 0.5f * k, pie.y - 0.1f * k), Size(b.largo * 1.0f * k, 0.2f * k))
            if (v.sol.luna) continue
            val q = v.sol.caeCorta(V3(b.x, g + b.alto * 0.7f, b.z), g); val cae = p(q.x, plaza(q.z), q.z)
            val w = b.largo * 0.45f * k
            drawOval(c, Rect(Offset(minOf(pie.x, cae.x) - w, minOf(pie.y, cae.y) - 0.08f * k), Offset(maxOf(pie.x, cae.x) + w, maxOf(pie.y, cae.y) + 0.08f * k)))
        }
        if (conMula(v)) {
            // La del abrevadero: su caja tumbada con el sol.
            val g = plaza((PILA_Z0 + PILA_Z1) / 2f)
            val base = listOf(V3(PILA_X, g, PILA_Z0), V3(PILA_X + PILA_ANCHO, g, PILA_Z0), V3(PILA_X + PILA_ANCHO, g, PILA_Z1), V3(PILA_X, g, PILA_Z1))
            val puntos = base.map { p(it) } + if (v.sol.luna) emptyList() else base.map { val q = v.sol.caeCorta(V3(it.x, g + PILA_ALTO, it.z), g); p(q.x, plaza(q.z), q.z) }
            drawPath(poligono(envolvente(puntos)), c)
        }
    }

    /** Las sombras que tiende la fogata de noche (van en su capa, [ClaroColonos.lumbre]). */
    fun DrawScope.sombrasDelFuego(v: MiradaColonos, c: Color) {
        for (b in hoy(v)) with(ClaroColonos) { sombraDelFuego(b.x, b.z, b.largo * 0.45f, b.alto, c) }
        if (conMula(v)) with(ClaroColonos) { sombraDelFuego(PILA_X + PILA_ANCHO / 2f, (PILA_Z0 + PILA_Z1) / 2f, 1f, PILA_ALTO, c) }
    }

    fun DrawScope.bestias(v: MiradaColonos) {
        for (b in hoy(v)) {
            when (b.cual % 10) {
                MULA_ -> mula(v, b)
                GALLINA -> gallina(v, b, GALLINAS[b.cual / 10])
                PERRO_ECHADO -> perro(v, b)
            }
        }
        if (conMula(v)) abrevadero(v)
    }

    // ---------------------------------------------------------------- La receta

    /** El marco de un animal: (x hacia donde mira, y hacia arriba) en metros, en el lienzo. */
    private class Marco(val pie: Offset, val k: Float, val mira: Float) {
        fun q(x: Float, y: Float) = Offset(pie.x + x * k * mira, pie.y - y * k)
    }

    /**
     * Los tonos de un pelo [c]: el lado de la luz, el costado, el vientre en sombra, el lado lejano y el filo; y de qué
     * lado del lienzo le llega la luz ([luzX], −1 a 1), el sol o, de noche, la fogata.
     */
    private class Tonos(val luz: Color, val costado: Color, val vientre: Color, val lejos: Color, val filo: Color?, val luzX: Float)

    private fun tonos(v: MiradaColonos, b: Bestia, c: Color): Tonos {
        val lumbre = v.lumbreEn(b.x, b.z)
        val lejos = CamaraColonos.lejos(b.z)
        val enSombra = v.tarde && plaza(b.z) + b.alto * 0.6f < CamaraColonos.sombraDeLaCasa(b.x, b.z, v.sol)
        val lomoAlSol = !v.tarde || plaza(b.z) + b.alto >= CamaraColonos.sombraDeLaCasa(b.x, b.z, v.sol)
        val luzX = if (lumbre > 0.15f) (if (v.fuenteDeLumbre(b.x, b.z).x < b.x) -1f else 1f) else (v.sol.dir.x * 2f).coerceIn(-1f, 1f)
        // La lumbre, del lado del fuego: toda en el lado de la luz, menos en el costado y casi nada en el vientre. En la
        // sombra de la casa no se va a negro: la luz del cielo y el rebote de la plaza le dejan su valor.
        fun cara(n: V3, f: Float) = if (enSombra) lerp(v.caraEnSombra(c, n, lejos, lumbre * f), v.p.medio(c, lejos), 0.42f) else v.cara(c, n, lejos, lumbre * f)
        val luz = cara(V3(0.6f * luzX, 0.8f, -0.4f), 1.1f); val costado = cara(V3(0.2f * luzX, 0.1f, -1f), 0.7f); val vientre = cara(V3(-0.3f * luzX, -1f, -0.4f), 0.25f)
        // El filo de luz del lomo con el sol bajo: el del sol, si el lomo queda por encima de la sombra; si no, el del cielo.
        val bajo = !v.sol.luna && v.sol.dir.y < 0.45f && v.sol.fuerza > 0.2f
        val filo = if (bajo && lomoAlSol) lerp(v.l.solColor, Color.White, 0.45f) else if (bajo) lerp(lerp(v.l.solColor, v.l.alto, 0.5f), Color.White, 0.4f)
            else if (lumbre > 0.25f) lerp(C.LUMBRE, Color.White, 0.3f) else null
        return Tonos(lerp(luz, costado, 0.15f), costado, lerp(vientre, C.NEGRA, 0.2f), lerp(costado, C.NEGRA, 0.32f), filo, luzX)
    }

    /**
     * Un volumen redondo de centro ([cx], [cy]) y radios [rx], [ry] (en metros del marco): el claro del lado de la luz y
     * arriba, el costado y el vientre en sombra abajo y del otro lado.
     */
    private fun DrawScope.volumen(m: Marco, forma: Path, cx: Float, cy: Float, rx: Float, ry: Float, t: Tonos) {
        val c = m.q(cx, cy); val r = maxOf(rx, ry) * m.k
        val luz = c + Offset(t.luzX * rx * m.k * 0.45f, -ry * m.k * 0.55f)
        drawPath(forma, Brush.radialGradient(0f to t.luz, 0.45f to t.costado, 0.85f to lerp(t.costado, t.vientre, 0.7f), 1f to t.vientre, center = luz, radius = r * 1.55f))
    }

    private fun ovalo(m: Marco, cx: Float, cy: Float, rx: Float, ry: Float): Path {
        val c = m.q(cx, cy)
        return Path().apply { addOval(Rect(c.x - rx * m.k, c.y - ry * m.k, c.x + rx * m.k, c.y + ry * m.k)) }
    }

    /** Una pata: un trazo que se adelgaza, de [arriba] a [abajo] (en metros del marco), con su casco oscuro. */
    private fun DrawScope.pata(m: Marco, x0: Float, y0: Float, x1: Float, y1: Float, grueso: Float, c: Color, rodilla: Float = 0f) {
        val a = m.q(x0, y0); val b = m.q(x1, y1); val r = m.q((x0 + x1) / 2f + rodilla, (y0 + y1) / 2f)
        val g0 = grueso * m.k; val g1 = grueso * 0.5f * m.k; val gr = grueso * 0.62f * m.k
        drawPath(poligono(listOf(Offset(a.x - g0 / 2f, a.y), Offset(a.x + g0 / 2f, a.y), Offset(r.x + gr / 2f, r.y), Offset(b.x + g1 / 2f, b.y), Offset(b.x - g1 / 2f, b.y), Offset(r.x - gr / 2f, r.y))), c)
        drawLine(lerp(c, C.NEGRA, 0.55f), Offset(b.x - g1 * 0.7f, b.y - g1 * 0.3f), Offset(b.x + g1 * 0.8f, b.y - g1 * 0.3f), g1 * 0.7f)
    }

    // ---------------------------------------------------------------- La mula

    /**
     * La mula de Joaquín y Lidia, parda gris con el hocico harinoso: de lado, mirando a la derecha, **con la cabeza metida
     * en el abrevadero** y una pata de atrás descansando (el casco de punta). El anca, el tronco y el pecho son tres
     * volúmenes; el cuello baja largo, la cabeza es larga y las orejas, enormes.
     */
    private fun DrawScope.mula(v: MiradaColonos, b: Bestia) {
        val m = Marco(p(b.x, plaza(b.z), b.z), CamaraColonos.k(b.z), b.mira)
        // A la hora dorada, la mula se recorta **más oscura que la plaza** al sol que tiene detrás.
        val oscura = 0.45f * v.ocaso
        val t = tonos(v, b, lerp(MULA, C.NEGRA, oscura))
        val crin = tonos(v, b, lerp(CRIN, C.NEGRA, oscura)); val harina = tonos(v, b, lerp(HARINA, C.NEGRA, oscura))
        // Las patas del lado lejano, más oscuras (la de atrás, un poco adelantada; la de delante, recta): patas de mula,
        // gruesas arriba (el muslo y el antebrazo) y delgadas en la caña.
        pata(m, -0.5f, 0.95f, -0.42f, 0f, 0.25f, t.lejos, rodilla = 0.06f); pata(m, 0.48f, 0.92f, 0.56f, 0f, 0.22f, t.lejos)
        // La cola, colgando del anca, con su mechón.
        drawPath(poligono(m.q(-0.88f, 1.3f), m.q(-0.8f, 1.32f), m.q(-0.92f, 0.6f), m.q(-1.02f, 0.62f)), crin.costado)
        // El cuerpo, **una sola silueta** (el anca redonda, el lomo que se hunde, la cruz, el pecho y la panza), con la luz
        // arriba y hacia donde está, la panza en sombra; encima, el anca y la paletilla apenas más claras (el volumen).
        fun Path.c(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) { val p1 = m.q(x1, y1); val p2 = m.q(x2, y2); val p3 = m.q(x3, y3); cubicTo(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y) }
        fun Path.lomo() { val o = m.q(-0.86f, 1.28f); moveTo(o.x, o.y); c(-0.72f, 1.44f, -0.48f, 1.44f, -0.32f, 1.37f); c(-0.12f, 1.3f, 0.16f, 1.31f, 0.4f, 1.4f) }
        val cuerpo = Path().apply {
            fun a(x: Float, y: Float) = m.q(x, y)
            lomo()
            val w = a(0.62f, 1.3f); lineTo(w.x, w.y)
            c(0.8f, 1.16f, 0.76f, 0.9f, 0.6f, 0.8f)
            c(0.3f, 0.66f, -0.2f, 0.64f, -0.46f, 0.78f)
            c(-0.76f, 0.84f, -0.98f, 1.08f, -0.86f, 1.28f)
            close()
        }
        val arriba = m.q(0f, 1.44f).y; val abajo = m.q(0f, 0.64f).y
        drawPath(cuerpo, Brush.verticalGradient(0f to t.luz, 0.38f to t.costado, 0.78f to lerp(t.costado, t.vientre, 0.6f), 1f to t.vientre, startY = arriba, endY = abajo))
        val izq = m.q(-0.98f, 1f).x; val der = m.q(0.8f, 1f).x
        val luzIzq = t.luzX < 0f
        drawPath(cuerpo, Brush.horizontalGradient(0f to (if (luzIzq) Color.Transparent else t.vientre.copy(alpha = 0.45f)), 0.35f to Color.Transparent, 0.65f to Color.Transparent, 1f to (if (luzIzq) t.vientre.copy(alpha = 0.45f) else Color.Transparent), startX = minOf(izq, der), endX = maxOf(izq, der)))
        for ((cx, cy, r) in listOf(Triple(-0.55f, 1.16f, 0.3f), Triple(0.44f, 1.12f, 0.24f))) {
            val c = m.q(cx + 0.08f * t.luzX * b.mira, cy + 0.06f)
            drawCircle(Brush.radialGradient(listOf(t.luz.copy(alpha = 0.55f), t.luz.copy(alpha = 0f)), c, r * m.k), r * m.k, c)
        }
        // El cuello, que baja hacia el abrevadero, con la crin corta encima.
        val cuello = poligono(listOf(m.q(0.34f, 1.38f), m.q(0.62f, 1.4f), m.q(0.98f, 0.86f), m.q(1.04f, 0.66f), m.q(0.86f, 0.6f), m.q(0.6f, 0.9f)))
        drawPath(cuello, Brush.verticalGradient(0f to t.luz, 0.5f to t.costado, 1f to lerp(t.costado, t.vientre, 0.5f), startY = m.q(0f, 1.4f).y, endY = m.q(0f, 0.6f).y))
        drawPath(poligono(m.q(0.34f, 1.41f), m.q(0.62f, 1.43f), m.q(1.0f, 0.88f), m.q(0.96f, 0.85f), m.q(0.6f, 1.36f)), crin.luz)
        // La cabeza, larga, hacia abajo y adelante, con el hocico harinoso dentro de la pila.
        val cabeza = poligono(listOf(m.q(0.86f, 0.66f), m.q(1.06f, 0.72f), m.q(1.3f, 0.42f), m.q(1.32f, 0.3f), m.q(1.18f, 0.26f), m.q(0.9f, 0.52f)))
        volumen(m, cabeza, 1.08f, 0.5f, 0.2f, 0.22f, t)
        drawPath(poligono(m.q(1.18f, 0.27f), m.q(1.32f, 0.3f), m.q(1.31f, 0.4f), m.q(1.2f, 0.36f)), harina.costado)
        drawCircle(lerp(t.vientre, C.NEGRA, 0.4f), 0.03f * m.k, m.q(1.05f, 0.6f))                     // el ojo
        // Las orejas, largas, una hacia delante y otra de lado.
        drawPath(poligono(m.q(0.9f, 0.74f), m.q(0.98f, 0.76f), m.q(0.84f, 1.08f), m.q(0.8f, 1.05f)), crin.costado)
        drawPath(poligono(m.q(0.96f, 0.72f), m.q(1.04f, 0.72f), m.q(1.0f, 1.04f), m.q(0.95f, 1.02f)), lerp(t.costado, CRIN, 0.3f))
        // El vientre y la cara de dentro de las patas, harinosos, en sombra.
        drawPath(ovalo(m, 0.05f, 0.76f, 0.38f, 0.07f), harina.vientre)
        // Las patas del lado cercano: la de atrás descansa, con el casco de punta.
        pata(m, -0.55f, 0.96f, -0.66f, 0.04f, 0.28f, lerp(t.costado, t.vientre, 0.35f), rodilla = -0.08f)
        pata(m, 0.45f, 0.9f, 0.48f, 0f, 0.24f, lerp(t.costado, t.vientre, 0.35f))
        // El filo de luz en el lomo (sol bajo o la lumbre): por el canto del anca, el lomo y la cruz, por dentro de la
        // silueta, más vivo del lado de donde viene la luz.
        t.filo?.let {
            val izq = m.q(-0.86f, 1f).x; val der = m.q(0.4f, 1f).x; val haciaIzq = (t.luzX * b.mira < 0f) == (izq < der)
            val brillo = Brush.horizontalGradient(0f to it.copy(alpha = if (haciaIzq) 0.7f else 0.3f), 1f to it.copy(alpha = if (haciaIzq) 0.3f else 0.7f), startX = minOf(izq, der), endX = maxOf(izq, der))
            clipPath(cuerpo) { drawPath(Path().apply { lomo() }, brillo, style = Stroke(0.075f * m.k)) }
        }
    }

    /** El abrevadero: un cajón de tablas con su cara de luz, la de sombra y el agua oscura con el cielo. */
    private fun DrawScope.abrevadero(v: MiradaColonos) {
        val g = plaza((PILA_Z0 + PILA_Z1) / 2f); val lejos = CamaraColonos.lejos(PILA_Z0)
        val lumbre = v.lumbreEn(PILA_X, PILA_Z0)
        val madera = lerp(C.TABLA_OSC, C.TABLA, 0.4f)
        val x0 = PILA_X; val x1 = PILA_X + PILA_ANCHO; val y1 = g + PILA_ALTO
        // El costado que mira al centro (−x) y la testa de delante (−z), y por encima el agua.
        drawPath(trazoColonos(listOf(V3(x0, g, PILA_Z1), V3(x0, g, PILA_Z0), V3(x0, y1, PILA_Z0), V3(x0, y1, PILA_Z1))), v.cara(madera, V3(-1f, 0f, 0f), lejos, lumbre))
        drawPath(trazoColonos(listOf(V3(x0, g, PILA_Z0), V3(x1, g, PILA_Z0), V3(x1, y1, PILA_Z0), V3(x0, y1, PILA_Z0))), v.cara(madera, V3(0f, 0f, -1f), lejos, lumbre))
        drawPath(trazoColonos(listOf(V3(x0, y1, PILA_Z0), V3(x1, y1, PILA_Z0), V3(x1, y1, PILA_Z1), V3(x0, y1, PILA_Z1))), lerp(v.cara(madera, V3(0f, 1f, 0f), lejos, lumbre), C.NEGRA, 0.1f))
        val agua = lerp(v.l.tono(Color(0xFF243038)), v.l.alto, 0.3f)
        drawPath(trazoColonos(listOf(V3(x0 + 0.06f, y1, PILA_Z0 + 0.06f), V3(x1 - 0.06f, y1, PILA_Z0 + 0.06f), V3(x1 - 0.06f, y1, PILA_Z1 - 0.06f), V3(x0 + 0.06f, y1, PILA_Z1 - 0.06f))), agua)
        drawLine(lerp(v.cara(madera, V3(0f, 1f, 0f), lejos, lumbre), Color.White, 0.15f), p(x0, y1, PILA_Z0), p(x1, y1, PILA_Z0), 0.8f)
    }

    // ---------------------------------------------------------------- Las gallinas

    /** Una gallina picoteando: el cuerpo de gota, la cola alzada, la cabeza baja con su cresta roja y las patas amarillas. */
    private fun DrawScope.gallina(v: MiradaColonos, b: Bestia, pluma: Color) {
        val m = Marco(p(b.x, plaza(b.z), b.z), CamaraColonos.k(b.z), b.mira)
        val t = tonos(v, b, pluma)
        val pata = v.cara(C.ESPIGA, V3(0f, 0f, -1f), CamaraColonos.lejos(b.z))
        drawLine(pata, m.q(0.0f, 0.12f), m.q(-0.02f, 0f), 0.03f * m.k); drawLine(lerp(pata, C.NEGRA, 0.3f), m.q(0.07f, 0.12f), m.q(0.09f, 0f), 0.03f * m.k)
        val cuerpo = Path().apply {
            val a = m.q(-0.22f, 0.38f); moveTo(a.x, a.y)
            val c1 = m.q(-0.1f, 0.3f); val d = m.q(0.12f, 0.26f); cubicTo(c1.x, c1.y, c1.x, c1.y, d.x, d.y)
            val e = m.q(0.24f, 0.18f); val f = m.q(0.18f, 0.1f); cubicTo(e.x, e.y, e.x, e.y, f.x, f.y)
            val g = m.q(0.0f, 0.06f); val h = m.q(-0.18f, 0.14f); cubicTo(g.x, g.y, g.x, g.y, h.x, h.y)
            val i = m.q(-0.26f, 0.28f); cubicTo(i.x, i.y, i.x, i.y, a.x, a.y)
            close()
        }
        volumen(m, cuerpo, 0f, 0.2f, 0.22f, 0.15f, t)
        // La cabeza, baja (picotea), con su cresta.
        val cabeza = m.q(0.26f, 0.13f)
        drawCircle(lerp(t.luz, t.costado, 0.4f), 0.06f * m.k, cabeza)
        drawCircle(v.cara(C.LADRILLO, V3(0f, 0.5f, -1f), 0.04f), 0.035f * m.k, cabeza + Offset(0f, -0.055f * m.k))
        drawLine(v.cara(C.ESPIGA, V3(0f, 0f, -1f), 0.04f), cabeza + Offset(0.04f * m.k * b.mira, 0.01f * m.k), cabeza + Offset(0.09f * m.k * b.mira, 0.04f * m.k), 0.025f * m.k)
        t.filo?.let { drawLine(it.copy(alpha = 0.7f), m.q(-0.2f, 0.37f), m.q(0.1f, 0.28f), 0.03f * m.k) }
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
        volumen(m, cuerpo, -0.05f, 0.15f, 0.48f, 0.17f, t)
        // El anca, redonda, y la cabeza alta, con el hocico y la oreja.
        volumen(m, ovalo(m, -0.3f, 0.16f, 0.18f, 0.15f), -0.3f, 0.16f, 0.18f, 0.15f, t)
        val cabeza = Path().apply {
            val a = m.q(0.18f, 0.26f); moveTo(a.x, a.y)
            val b1 = m.q(0.24f, 0.46f); val c1 = m.q(0.34f, 0.47f); cubicTo(b1.x, b1.y, b1.x, b1.y, c1.x, c1.y)
            val d = m.q(0.46f, 0.38f); val e = m.q(0.44f, 0.34f); lineTo(d.x, d.y); lineTo(e.x, e.y)
            val f = m.q(0.32f, 0.3f); lineTo(f.x, f.y); close()
        }
        volumen(m, cabeza, 0.32f, 0.37f, 0.12f, 0.1f, t)
        drawPath(Path().apply { moveTo(m.q(0.25f, 0.45f).x, m.q(0.25f, 0.45f).y); lineTo(m.q(0.2f, 0.36f).x, m.q(0.2f, 0.36f).y); lineTo(m.q(0.29f, 0.42f).x, m.q(0.29f, 0.42f).y); close() }, lerp(t.costado, C.NEGRA, 0.35f))
        pata(m, 0.3f, 0.08f, 0.5f, 0.01f, 0.07f, lerp(t.costado, t.vientre, 0.3f))
        t.filo?.let { drawLine(it.copy(alpha = 0.6f), m.q(-0.4f, 0.28f), m.q(0.1f, 0.3f), 0.03f * m.k) }
    }
}
