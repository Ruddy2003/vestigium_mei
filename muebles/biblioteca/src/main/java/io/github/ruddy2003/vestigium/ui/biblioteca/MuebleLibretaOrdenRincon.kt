package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.CornerRadius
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
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaOrden as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas

/**
 * Lo fijo del rincón de la libreta de Orden, pintado una vez por tamaño y modo: el muro de placas de acero (las costuras, los
 * remaches de cabeza grande, el óxido que chorrea) con tres arcos de la arquería ciega, el del medio entero alrededor del atril;
 * la luz del momento en el muro (la mancha de la luminaria con su reja de día; de noche, el halo de la vela y el frío de la
 * lámpara de guardia); el tubo que cruza el muro y la lámpara enjaulada; la chapa estriada del suelo; el atril sin el códice (el
 * tablero, el frente con el paño carmesí, el capitel, el fuste de viga y la basa); el aplique de vela del muro; la ampolleta en
 * su ménsula; el escabel y los códices viejos.
 */
internal object RinconLibretaOrden {
    /** El acero claro de la rosca de los arcos y el de las costuras. */
    private val ROSCA = mezcla(P.ACERO_MEDIO, P.ACERO_CLARO, 0.45f)
    /** El vidrio de la bombilla de guardia apagada. */
    private val BOMBILLA = Color(0xFFB9C4CC)

    fun DrawScope.rincon(s: SitioLibretaOrden, a: AireOrden) {
        muro(s, a)
        arqueria(s, a)
        tuboYLampara(s, a)
        suelo(s, a)
        with(PiezasLibretaOrden) {
            atril(s, a)
            ampolleta(s, a)
            escabel(s, a)
            viejos(s, a)
        }
    }

    // ---------------------------------------------------------------- el muro

    /** Las juntas a lo ancho de cada hilera de placas, en dp desde el eje del atril (alternas, como en el Ideario). */
    private val JUNTAS = arrayOf(floatArrayOf(-150f, 64f, 262f), floatArrayOf(-236f, -42f, 172f), floatArrayOf(-146f, 96f))

    private fun DrawScope.muro(s: SitioLibretaOrden, a: AireOrden) {
        val u = density
        val U = s.U
        val w = s.w
        val r = Rect(0f, 0f, w, s.suelo)
        // El fondo: de día, la luz de la luminaria de arriba a la izquierda, que se apaga hacia abajo y a la derecha, en un solo
        // degradado; de noche, el hondo azul con el halo de la vela y, del otro lado, el frío de la guardia.
        if (!a.oscuro) {
            val c = Offset(s.cx - 250f * U, -70f * U)
            val radio = 560f * U
            val paradas = Array(6) { i ->
                val f = i / 5f
                f to s.en(a, P.PARED, Offset(c.x + radio * f * 0.8f, c.y + radio * f * 0.6f), 0f, 0.6f)
            }
            drawRect(Brush.radialGradient(*paradas, center = c, radius = radio), r.topLeft, r.size)
        } else {
            drawRect(a.luz(P.PARED, 0f, 0f), r.topLeft, r.size)
            val radio = 260f * U
            val paradas = Array(6) { i ->
                val f = i / 5f
                f to a.luz(P.PARED, s.kVela(Offset(s.llama.x + radio * f, s.llama.y)) * 0.8f, 0f).copy(alpha = 1f - f * f)
            }
            drawCircle(Brush.radialGradient(*paradas, center = s.llama, radius = radio), radio, s.llama)
            val rf = 230f * U
            val frias = Array(5) { i ->
                val f = i / 4f
                f to a.luz(P.PARED, 0f, s.kFrio(Offset(s.lampara.x - rf * f * 0.7f, s.lampara.y + rf * f * 0.7f))).copy(alpha = 0.95f * (1f - f) * (1f - f))
            }
            drawCircle(Brush.radialGradient(*frias, center = s.lampara, radius = rf), rf, s.lampara)
        }
        clipRect(r.left, r.top, r.right, r.bottom) {
            placas(s, a)
            if (!a.oscuro) reja(s, a)
            pinceladas(r, if (a.oscuro) P.NOCHE else P.SOMBRA_FRIA, 911, 44, u, if (a.oscuro) 0.06f else 0.05f)
            pinceladas(r, if (a.oscuro) P.DESTELLO else P.LUZ_FRIA, 912, 22, u, if (a.oscuro) 0.025f else 0.05f)
        }
        // El rodapié de chapa, al pie del muro.
        val rp = Rect(0f, s.suelo - 7f * U, w, s.suelo)
        franja(s, a, rp, P.PAVON, -0.1f)
        drawRect(a.destello(0.35f, 0.3f, 0.3f), rp.topLeft, Size(w, 1f * u))
    }

    /** Una franja a lo ancho, con la luz cambiando de un lado a otro (un degradado de siete paradas). */
    private fun DrawScope.franja(s: SitioLibretaOrden, a: AireOrden, r: Rect, c: Color, f: Float) {
        val paradas = Array(7) { i -> (i / 6f) to s.en(a, c, Offset(r.left + r.width * i / 6f, r.center.y), f) }
        drawRect(Brush.horizontalGradient(*paradas, startX = r.left, endX = r.right), r.topLeft, r.size)
    }

    /** Las placas: cada una con su tono, las costuras con su canto de luz y su sombra, los remaches y el óxido que chorrea. */
    private fun DrawScope.placas(s: SitioLibretaOrden, a: AireOrden) {
        val u = density
        val U = s.U
        val ys = floatArrayOf(0f, s.costuras[0], s.costuras[1], s.suelo)
        for (i in 0 until 3) {
            val y0 = ys[i]; val y1 = ys[i + 1]
            val xs = ArrayList<Float>()
            xs.add(-10f); JUNTAS[i].forEach { xs.add(s.cx + it * U) }; xs.add(s.w + 10f)
            for (j in 0 until xs.size - 1) {
                val pr = Rect(xs[j], y0, xs[j + 1], y1)
                if (pr.right < 0f || pr.left > s.w) continue
                val k = if (a.oscuro) s.kVela(pr.center) else 0f
                val fr = if (a.oscuro) s.kFrio(pr.center) else 0f
                val tono = azar(700 + i, j)
                drawRect(if (tono > 0.5f) a.brillo(0.07f * (tono - 0.5f) * 2f, 0.1f + k) else a.sombra(0.09f * (0.5f - tono) * 2f), pr.topLeft, pr.size)
                drawRect(a.sombra(0.5f), Offset(pr.right - 1.8f * u, pr.top), Size(1.8f * u, pr.height))
                drawRect(a.destello(0.22f, k, fr), pr.topLeft, Size(pr.width, 1f * u))
                drawRect(a.destello(0.15f, k, fr), pr.topLeft, Size(1f * u, pr.height))
                // Los remaches de las juntas verticales, a lo alto.
                var y = y0 + 12f * U
                while (y < y1 - 8f * U) {
                    val p = Offset(pr.right + 5f * U, y)
                    if (p.x > 0f && p.x < s.w) roblonOrden(p, 2.1f * U, a, if (a.oscuro) s.kVela(p) else 0f, mezcla(P.ACERO_MEDIO, P.ACERO_CLARO, 0.3f), if (a.oscuro) s.kFrio(p) else 0f)
                    y += 17f * U
                }
            }
            if (i == 2) continue
            // La costura de abajo, con su fila de remaches y alguna chorrera de óxido.
            drawRect(a.sombra(0.55f), Offset(0f, y1 - 2f * u), Size(s.w, 2f * u))
            var x = (s.cx % (16f * U)) - 16f * U
            var q = 0
            while (x < s.w + 8f * U) {
                val p = Offset(x, y1 - 5.5f * U)
                val kq = if (a.oscuro) s.kVela(p) else 0f
                val fq = if (a.oscuro) s.kFrio(p) else 0f
                if (azar(730 + i, q) < 0.22f) {
                    val largo = (8f + 26f * azar(740 + i, q)) * U
                    val ox = s.en(a, P.OXIDO, p)
                    drawLine(ox.copy(alpha = 0.3f), Offset(p.x + 0.5f * u, p.y + 2f * u), Offset(p.x + 1f * u, p.y + 2f * u + largo), 1.8f * u, StrokeCap.Round)
                    drawCircle(ox.copy(alpha = 0.38f), 3.2f * U, p + Offset(0.6f * u, 1f * u))
                }
                roblonOrden(p, 2.5f * U, a, kq, mezcla(P.ACERO_MEDIO, P.ACERO_CLARO, 0.3f), fq)
                x += 16f * U; q++
            }
        }
    }

    /** Las rayas de la reja de la luminaria en su mancha (de día): sombras en diagonal dentro de un óvalo arriba a la izquierda. */
    private fun DrawScope.reja(s: SitioLibretaOrden, a: AireOrden) {
        val U = s.U
        val o = Offset(s.cx - 250f * U, -40f * U)
        val zona = Path().apply { addOval(Rect(o.x - 60f * U, o.y - 60f * U, o.x + 330f * U, o.y + 250f * U)) }
        val sm = a.sombra(0.07f)
        clipPath(zona) {
            for (q in 0 until 5) {
                val x = o.x + (q * 62f - 20f) * U
                drawPath(poligonoOrden(x, 0f, x + 12f * U, 0f, x + 100f * U, 240f * U, x + 88f * U, 240f * U), sm)
            }
            drawPath(poligonoOrden(o.x, 70f * U, o.x + 340f * U, 130f * U, o.x + 340f * U, 140f * U, o.x, 80f * U), sm)
        }
    }

    // ---------------------------------------------------------------- la arquería

    /** Un arco apuntado abierto (sin la línea del pie), para la rosca. */
    private fun rosca(r: Rect, flecha: Float): Path = Path().apply {
        val cx = r.center.x
        moveTo(r.left, r.bottom); lineTo(r.left, r.top + flecha)
        cubicTo(r.left, r.top + flecha * 0.45f, cx - r.width * 0.22f, r.top + flecha * 0.1f, cx, r.top)
        cubicTo(cx + r.width * 0.22f, r.top + flecha * 0.1f, r.right, r.top + flecha * 0.45f, r.right, r.top + flecha)
        lineTo(r.right, r.bottom)
    }

    /** El arco del atril y los dos vecinos (cortados por los bordes), en relieve bajo, con los remaches de su rosca. */
    private fun DrawScope.arqueria(s: SitioLibretaOrden, a: AireOrden) {
        val u = density
        val U = s.U
        val b = s.banda
        for (q in -1..1) {
            val r = s.arco.translate(q * s.arco.width, 0f)
            if (r.right < -b || r.left > s.w + b) continue
            val c = Offset(r.center.x, r.top + s.flecha * 0.5f)
            val k = if (a.oscuro) s.kVela(c) else 0f
            val fr = if (a.oscuro) s.kFrio(c) else 0f
            val tim = io.github.ruddy2003.vestigium.ui.ideario.arcoApuntado(r, s.flecha)
            // El tímpano y el vano, un punto hundidos; la sombra del arco por dentro, a la derecha.
            clipPath(tim) {
                drawRect(a.sombra(0.08f), r.topLeft, r.size)
                translate(-b * 0.9f, b * 0.5f) { drawPath(rosca(r, s.flecha), a.sombra(0.12f), style = Stroke(b * 1.6f)) }
            }
            val camino = rosca(r, s.flecha)
            translate(b * 0.22f, b * 0.26f) { drawPath(camino, a.sombra(0.45f), style = Stroke(b)) }
            val pincel = Brush.linearGradient(
                listOf(s.en(a, ROSCA, Offset(r.left, r.top), 0.15f, 0.7f), s.en(a, ROSCA, c, 0f, 0.5f), s.en(a, ROSCA, Offset(r.right, r.bottom), -0.1f, 0.3f)),
                start = Offset(r.left, r.top), end = Offset(r.right, r.bottom))
            drawPath(camino, pincel, style = Stroke(b))
            translate(-b * 0.3f, -b * 0.3f) { drawPath(camino, a.destello(0.32f, k, fr), style = Stroke(1f * u)) }
            translate(b * 0.32f, b * 0.32f) { drawPath(camino, a.sombra(0.3f), style = Stroke(1f * u)) }
            // Una moldura fina por dentro de la rosca.
            val dentro = rosca(Rect(r.left + b * 1.9f, r.top + b * 2.1f, r.right - b * 1.9f, r.bottom), s.flecha - b * 1.2f)
            drawPath(dentro, a.sombra(0.22f), style = Stroke(1.2f * u))
            translate(-0.8f * u, -0.8f * u) { drawPath(dentro, a.destello(0.16f, k, fr), style = Stroke(0.8f * u)) }
            // Los remaches de la rosca: por la curva y por las jambas.
            for (j in 0 until 7) {
                val t = (j + 0.5f) / 7f
                val p = puntoArco(r, s.flecha, t)
                roblonOrden(p, 2.2f * U, a, if (a.oscuro) s.kVela(p) else 0f, P.ACERO_CLARO, if (a.oscuro) s.kFrio(p) else 0f)
            }
            var y = r.top + s.flecha + 22f * U
            while (y < r.bottom - 10f * U) {
                listOf(r.left, r.right).forEach { x ->
                    val p = Offset(x, y)
                    if (p.x > -4f * U && p.x < s.w + 4f * U) roblonOrden(p, 2.2f * U, a, if (a.oscuro) s.kVela(p) else 0f, P.ACERO_CLARO, if (a.oscuro) s.kFrio(p) else 0f)
                }
                y += 26f * U
            }
        }
    }

    /** Un punto de la curva del arco (de [t] 0, el arranque izquierdo, a 1, el derecho), sobre la rosca. */
    private fun puntoArco(r: Rect, flecha: Float, t: Float): Offset {
        val cx = r.center.x
        fun bez(p0: Offset, p1: Offset, p2: Offset, p3: Offset, x: Float): Offset {
            val m = 1f - x
            return p0 * (m * m * m) + p1 * (3f * m * m * x) + p2 * (3f * m * x * x) + p3 * (x * x * x)
        }
        return if (t < 0.5f) bez(Offset(r.left, r.top + flecha), Offset(r.left, r.top + flecha * 0.45f), Offset(cx - r.width * 0.22f, r.top + flecha * 0.1f), Offset(cx, r.top), t * 2f)
        else bez(Offset(cx, r.top), Offset(cx + r.width * 0.22f, r.top + flecha * 0.1f), Offset(r.right, r.top + flecha * 0.45f), Offset(r.right, r.top + flecha), t * 2f - 1f)
    }

    // ---------------------------------------------------------------- el tubo y la lámpara de guardia

    /**
     * El tubo de la lámpara de guardia, que cruza el muro arriba de lado a lado con sus abrazaderas, baja por el pilar de la
     * derecha a la caja y a la lámpara enjaulada: el casquillo de latón, la bombilla y la jaula de alambre con su aro. De día, la
     * bombilla está apagada; de noche, arde azul y baja.
     */
    private fun DrawScope.tuboYLampara(s: SitioLibretaOrden, a: AireOrden) {
        val u = density
        val U = s.U
        val l = s.lampara
        val gr = 4.6f * U
        val baja = l.x + 14f * U
        // La sombra del tubo en el muro y el tubo, con su luz arriba.
        drawLine(a.sombra(0.35f), Offset(-2f, s.tubo + 3f * U), Offset(baja + 3f * U, s.tubo + 3f * U), gr, StrokeCap.Butt)
        drawLine(a.sombra(0.35f), Offset(baja + 3f * U, s.tubo + 3f * U), Offset(baja + 3f * U, l.y - 22f * U), gr, StrokeCap.Butt)
        val tubo = Rect(-2f, s.tubo - gr / 2, baja + gr / 2, s.tubo + gr / 2)
        val paradas = Array(5) { i -> (i / 4f) to s.en(a, P.ACERO_MEDIO, Offset(tubo.left + tubo.width * i / 4f, s.tubo), 0.1f, 0.6f) }
        drawRect(Brush.horizontalGradient(*paradas, startX = tubo.left, endX = tubo.right), tubo.topLeft, tubo.size)
        drawRect(a.destello(0.5f, 0.2f, 0.6f), Offset(tubo.left, tubo.top + 0.6f * u), Size(tubo.width, 1f * u))
        drawRect(a.sombra(0.35f), Offset(tubo.left, tubo.bottom - 1.2f * u), Size(tubo.width, 1.2f * u))
        val bajada = Rect(baja - gr / 2, s.tubo - gr / 2, baja + gr / 2, l.y - 20f * U)
        drawRect(s.en(a, P.ACERO_MEDIO, bajada.center, -0.05f), bajada.topLeft, bajada.size)
        drawRect(a.destello(0.45f, 0.1f, 0.8f), bajada.topLeft, Size(1f * u, bajada.height))
        drawRect(a.sombra(0.3f), Offset(bajada.right - 1.2f * u, bajada.top), Size(1.2f * u, bajada.height))
        // Las abrazaderas, cada tanto.
        var x = baja - 40f * U
        while (x > -10f * U) {
            val r = Rect(x - 3f * U, tubo.top - 1.5f * U, x + 3f * U, tubo.bottom + 1.5f * U)
            drawRect(s.en(a, P.PAVON, r.center, 0f), r.topLeft, r.size)
            drawRect(a.destello(0.4f, 0f, s.kFrio(r.center)), r.topLeft, Size(r.width, 0.8f * u))
            roblonOrden(Offset(x, tubo.bottom + 3.5f * U), 1.3f * U, a, if (a.oscuro) s.kVela(r.center) else 0f, P.ACERO_MEDIO, if (a.oscuro) s.kFrio(r.center) else 0f)
            x -= 72f * U
        }
        // La caja de la lámpara en el muro, el brazo y el casquillo.
        val caja = Rect(baja - 8f * U, l.y - 24f * U, baja + 8f * U, l.y - 12f * U)
        drawRect(a.sombra(0.4f), caja.topLeft + Offset(1.5f * u, 2f * u), caja.size)
        drawRect(s.en(a, P.PAVON, caja.center, 0.05f), caja.topLeft, caja.size)
        drawRect(a.destello(0.4f, 0f, 0.9f), caja.topLeft, Size(caja.width, 1f * u))
        listOf(caja.left + 2.5f * U, caja.right - 2.5f * U).forEach { cx0 -> drawCircle(a.sombra(0.6f), 0.9f * U, Offset(cx0, caja.center.y)) }
        drawRect(s.en(a, P.PAVON, caja.center, -0.1f), Offset(l.x - 2f * U, caja.center.y - 2f * U), Size(baja - l.x - 6f * U + 2f * U, 4f * U))
        val casq = Rect(l.x - 4.5f * U, caja.center.y - 3f * U, l.x + 4.5f * U, l.y - 6f * U)
        drawRect(s.en(a, P.LATON_HONDO, casq.center, 0.1f), casq.topLeft, casq.size)
        drawRect(s.en(a, P.LATON, casq.center, 0.2f), casq.topLeft, Size(2f * U, casq.height))
        // La bombilla: de día, vidrio apagado; de noche, encendida en azul.
        val bomb = Rect(l.x - 6f * U, l.y - 7f * U, l.x + 6f * U, l.y + 8f * U)
        if (a.oscuro) {
            drawCircle(Brush.radialGradient(listOf(P.GUARDIA.copy(alpha = 0.45f), P.GUARDIA.copy(alpha = 0f)), l, 40f * U), 40f * U, l)
            drawOval(mezcla(P.GUARDIA, Color.White, 0.35f), bomb.topLeft, bomb.size)
            drawOval(Color.White.copy(alpha = 0.85f), Offset(l.x - 2.5f * U, l.y - 3f * U), Size(5f * U, 6f * U))
        } else {
            drawOval(s.en(a, BOMBILLA, l, 0.05f), bomb.topLeft, bomb.size)
            drawOval(a.sombra(0.25f), Offset(bomb.center.x, bomb.top + 2f * U), Size(bomb.width * 0.45f, bomb.height * 0.75f))
            drawOval(P.LUZ_FRIA.copy(alpha = 0.7f), Offset(bomb.left + 2f * U, bomb.top + 2.5f * U), Size(2.6f * U, 5f * U))
        }
        // La jaula: cuatro alambres curvos y el aro, con el remate de abajo.
        val jaula = Rect(l.x - 9f * U, l.y - 9f * U, l.x + 9f * U, l.y + 13f * U)
        val alambre = if (a.oscuro) mezcla(a.luz(P.ACERO_MEDIO, 0f, 0.8f), P.GUARDIA, 0.35f) else s.en(a, P.ACERO_HONDO, l, 0f)
        listOf(-1f, -0.36f, 0.36f, 1f).forEach { f ->
            val p = Path().apply {
                moveTo(l.x + f * 4f * U, jaula.top)
                cubicTo(l.x + f * 11f * U, jaula.top + 4f * U, l.x + f * 11f * U, jaula.bottom - 6f * U, l.x + f * 2f * U, jaula.bottom)
            }
            drawPath(p, alambre, style = Stroke(1.1f * u))
        }
        drawLine(alambre, Offset(jaula.left + 0.5f * U, l.y + 2f * U), Offset(jaula.right - 0.5f * U, l.y + 2f * U), 1.3f * u)
        drawCircle(alambre, 2f * U, Offset(l.x, jaula.bottom))
    }

    // ---------------------------------------------------------------- el suelo

    /** La chapa estriada del suelo: las lágrimas en relieve en dos caminos (luz y sombra), más juntas al fondo, con su mugre. */
    private fun DrawScope.suelo(s: SitioLibretaOrden, a: AireOrden) {
        val u = density
        val U = s.U
        val r = Rect(0f, s.suelo, s.w, s.h)
        val paradas = Array(7) { i -> (i / 6f) to s.en(a, P.ACERO_HONDO, Offset(r.width * i / 6f, r.top + r.height * 0.5f), 0.1f, 0.3f) }
        drawRect(Brush.horizontalGradient(*paradas, startX = 0f, endX = s.w), r.topLeft, r.size)
        // Lo de más al fondo, más hondo; hacia delante, la chapa recibe la luz.
        drawRect(Brush.verticalGradient(listOf(a.sombra(0.35f), a.sombra(0f)), r.top, r.top + 12f * U), r.topLeft, Size(r.width, 12f * U))
        val luz = Path(); val sombra = Path()
        var y = r.top + 4f * U; var fila = 0
        while (y < r.bottom + 4f * U && fila < 30) {
            val paso = (11f + fila * 2.2f) * U
            val largo = (3.2f + fila * 0.5f) * U
            var x = -paso + (if (fila % 2 == 0) 0f else paso / 2)
            var k = 0
            while (x < s.w + paso) {
                val dx = if (k % 2 == 0) largo else -largo
                luz.moveTo(x - dx / 2, y - largo * 0.18f); luz.lineTo(x + dx / 2, y + largo * 0.18f)
                sombra.moveTo(x - dx / 2 + 0.7f * u, y - largo * 0.18f + 0.9f * u); sombra.lineTo(x + dx / 2 + 0.7f * u, y + largo * 0.18f + 0.9f * u)
                x += paso / 2; k++
            }
            y += (4.6f + fila * 1.1f) * U; fila++
        }
        drawPath(sombra, a.sombra(0.45f), style = Stroke(1.5f * u, cap = StrokeCap.Round))
        drawPath(luz, if (a.oscuro) mezcla(P.DESTELLO, P.GUARDIA, 0.4f).copy(alpha = 0.2f) else P.LUZ_FRIA.copy(alpha = 0.22f), style = Stroke(1.2f * u, cap = StrokeCap.Round))
        if (a.oscuro) {
            // El charco de la vela en la chapa, a la izquierda; el frío de la guardia, a la derecha.
            val c = Offset(s.llama.x + 10f * U, s.h)
            drawOval(Brush.radialGradient(listOf(P.LLAMA.copy(alpha = 0.2f), P.LLAMA.copy(alpha = 0f)), c, 120f * U), Offset(c.x - 120f * U, r.top), Size(240f * U, r.height + 20f * U))
            val f = Offset(s.lampara.x - 20f * U, s.h)
            drawOval(Brush.radialGradient(listOf(P.GUARDIA.copy(alpha = 0.12f), P.GUARDIA.copy(alpha = 0f)), f, 110f * U), Offset(f.x - 110f * U, r.top), Size(220f * U, r.height + 20f * U))
        }
        // Las manchas de aceite y de cera.
        for (q in 0 until 4) {
            val c = Offset(s.w * azar(951, q), r.top + r.height * (0.3f + 0.6f * azar(952, q)))
            drawOval(a.sombra(0.12f), Offset(c.x - 14f * U, c.y - 3f * U), Size(28f * U * (0.6f + azar(953, q)), 6f * U))
        }
    }
}
