package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import io.github.ruddy2003.vestigium.ui.PiezasPsicodelia
import io.github.ruddy2003.vestigium.ui.TrazosCiudad
import io.github.ruddy2003.vestigium.ui.TrazosTinta
import io.github.ruddy2003.vestigium.ui.TrazosTinta.conRegistro
import io.github.ruddy2003.vestigium.ui.biblioteca.MatLibretaPsi as M
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaPsicodelia as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.contornoIrregular
import io.github.ruddy2003.vestigium.ui.ideario.mancha
import io.github.ruddy2003.vestigium.ui.ideario.vetas
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * El rincón de la libreta de Psicodelia: la pared del cuarto de David (con la mancha de sol de la tarde, el charco de la lámpara
 * o las luces líquidas), la tabla de pino sobre sus pilas de ladrillo, las ediciones viejas atadas debajo, el recorte clavado,
 * la radio y, delante del fajo, la lámpara de brazo, la lata con los pinceles y las tijeras, y el frasco de cola. Todo se pinta
 * una vez en la imagen del rincón (ver [MuebleLibretaPsicodelia]).
 */
internal object RinconLibretaPsicodelia {
    /** Las formas de un volumen: de frente (sombra a un lado), redondo de pie (bandas) o tumbado (luz arriba). */
    const val PLANO = 0
    const val REDONDO = 1
    const val TUMBADO = 2

    fun caja(r: Rect): Path = Path().apply { addRect(r) }
    fun redondeado(r: Rect, radio: Float): Path = Path().apply { addRoundRect(RoundRect(r, CornerRadius(radio))) }
    fun poligono(vararg xy: Float): Path = Path().apply {
        moveTo(xy[0], xy[1])
        var i = 2
        while (i + 1 < xy.size) { lineTo(xy[i], xy[i + 1]); i += 2 }
        close()
    }

    /**
     * Rayas paralelas sobre [r] (dentro del recorte que ya haya), giradas [angulo] grados: la trama de grabado del cartel; con
     * la intensidad, ondulan. Todas en un solo camino si no se tocan.
     */
    fun DrawScope.rayado(r: Rect, paso: Float, grosor: Float, color: Color, angulo: Float = -45f, onda: Float = 0f) {
        if (r.width <= 0f || r.height <= 0f || !r.width.isFinite() || !r.height.isFinite()) return
        val u = density
        val pp = maxOf(paso, 1f)
        val rad = sqrt(r.width * r.width + r.height * r.height) / 2f + pp
        val cc = r.center
        val amp = onda * u
        val ondula = amp >= 0.3f
        val todas = Path()
        clipRect(r.left, r.top, r.right, r.bottom) {
            rotate(angulo, cc) {
                var y = cc.y - rad
                var k = 0
                while (y <= cc.y + rad) {
                    if (!ondula) { todas.moveTo(cc.x - rad, y); todas.lineTo(cc.x + rad, y) }
                    else {
                        val pasoX = maxOf(6f * u, 1f)
                        var x = cc.x - rad
                        todas.moveTo(x, y)
                        while (x < cc.x + rad) { x += pasoX; todas.lineTo(x, y + amp * sin(x / (11f * u) + k * 0.7f)) }
                    }
                    y += pp; k++
                }
                drawPath(todas, color, style = Stroke(grosor))
            }
        }
    }

    /**
     * Una pieza con volumen: [forma] del material [m], con su caja [r]. En la ciudad, el lado de la luz más claro y el otro en
     * sombra café; de noche, el filo de la lámpara del lado que la mira y el frío de la niebla del otro. En el cartel claro, la
     * trama de grabado en el lado de sombra y la línea de tinta; en el oscuro, el canto que mira a la mancha, de su color.
     */
    fun DrawScope.pieza(p: PintorLibretaPsicodelia, forma: Path, m: M, r: Rect, tipo: Int = PLANO, fuerza: Float = 1f, color: Color? = null) {
        val u = density
        val cc = r.center
        drawPath(forma, color ?: p.c(m, cc))
        val izq = p.luzIzq(cc)
        clipPath(forma) {
            if (p.tinta && !p.o) {
                val sombra = when (tipo) {
                    TUMBADO -> Rect(r.left, r.top + r.height * 0.62f, r.right, r.bottom)
                    REDONDO -> if (izq) Rect(r.left + r.width * 0.62f, r.top, r.right, r.bottom) else Rect(r.left, r.top, r.left + r.width * 0.38f, r.bottom)
                    else -> if (izq) Rect(r.left + r.width * 0.8f, r.top, r.right, r.bottom) else Rect(r.left, r.top, r.left + r.width * 0.2f, r.bottom)
                }
                rayado(sombra, 2.6f * u, 0.85f * u, if (p.tintaDe(m) == 1) p.PAPEL_T.copy(alpha = 0.5f) else p.GRABAR, -45f, p.ii * 1.2f)
                if (tipo == REDONDO) drawRect(p.PAPEL_T, Offset(if (izq) r.left + r.width * 0.16f else r.right - r.width * 0.23f, r.top), Size(r.width * 0.07f, r.height))
            } else {
                fun x(f: Float, a: Float) = if (izq) r.left + r.width * f else r.right - r.width * (f + a)
                when (tipo) {
                    REDONDO -> {
                        drawRect(p.b(0.2f * fuerza, cc), Offset(x(0f, 0.3f), r.top), Size(r.width * 0.3f, r.height))
                        drawRect(p.b(0.32f * fuerza, cc), Offset(x(0.14f, 0.08f), r.top), Size(r.width * 0.08f, r.height))
                        drawRect(p.s(0.16f * fuerza, p.frio(cc)), Offset(x(0.58f, 0.42f), r.top), Size(r.width * 0.42f, r.height))
                        drawRect(p.s(0.2f * fuerza, p.frio(cc)), Offset(x(0.8f, 0.2f), r.top), Size(r.width * 0.2f, r.height))
                    }
                    TUMBADO -> {
                        drawRect(p.b(0.2f * fuerza, cc), r.topLeft, Size(r.width, r.height * 0.3f))
                        drawRect(p.s(0.15f * fuerza, p.frio(cc)), Offset(r.left, r.top + r.height * 0.6f), Size(r.width, r.height * 0.4f))
                    }
                    else -> {
                        drawRect(p.b(0.12f * fuerza, cc), Offset(x(0f, 0.25f), r.top), Size(r.width * 0.25f, r.height))
                        drawRect(p.s(0.18f * fuerza, p.frio(cc)), Offset(x(0.8f, 0.2f), r.top), Size(r.width * 0.2f, r.height))
                        drawRect(p.b(0.3f * fuerza, cc), r.topLeft, Size(r.width, maxOf(1f * u, r.height * 0.04f)))
                    }
                }
            }
        }
        if (p.o) {
            val kk = p.k(cc)
            if (kk > 0.08f) {
                val col = if (p.tinta) p.canto(cc) else P.LAMPARA
                val lx = if (izq) r.left else r.right - r.width * 0.5f
                clipRect(lx, r.top, lx + r.width * 0.5f, r.bottom) {
                    drawPath(forma, col.copy(alpha = (0.85f * kk).coerceAtMost(if (p.tinta) 0.9f else 0.55f)), style = Stroke((if (p.tinta) 1.6f else 1.1f) * u))
                }
            }
            if (!p.tinta && p.frio(cc) > 0.05f) {
                val lx = if (izq) r.right - r.width * 0.35f else r.left
                clipRect(lx, r.top, lx + r.width * 0.35f, r.bottom) { drawPath(forma, p.filoFrio(cc, 0.55f), style = Stroke(1f * u)) }
            }
        }
        if (p.tinta) drawPath(forma, p.linea(cc), style = Stroke((if (p.o) 0.8f else 1.05f) * u, join = StrokeJoin.Round))
    }

    /** Un rectángulo del material [m] pintado como superficie: a lo ancho, con el color de cada punto (la luz y el frío de noche). */
    fun DrawScope.franja(p: PintorLibretaPsicodelia, r: Rect, m: M, luz: Float = -1f) {
        if (r.width <= 0f || r.height <= 0f) return
        if (!p.o) { drawRect(p.c(m, r.center, luz), r.topLeft, r.size); return }
        val n = 7
        val cols = List(n) { j -> p.c(m, Offset(r.left + r.width * j / (n - 1), r.center.y), luz) }
        drawRect(Brush.horizontalGradient(cols, r.left, r.right), r.topLeft, r.size)
    }

    /** La sombra de contacto de lo que pisa la tabla, corrida al lado contrario de la luz. */
    fun DrawScope.contacto(p: PintorLibretaPsicodelia, centro: Offset, ancho: Float, alto: Float, a: Float = 0.3f) {
        val dx = if (p.luzIzq(centro)) -ancho * 0.38f else -ancho * 0.62f
        drawOval(p.s(a, p.frio(centro)), Offset(centro.x + dx, centro.y - alto / 2), Size(ancho, alto))
    }

    /**
     * La sombra de [forma] en la pared: de día, a la derecha y abajo; de noche, lejos de la luz. En la ciudad, donde la lámpara
     * no llega, la echa a la izquierda el frío de la ventana (a la derecha, fuera del cuadro); en el cartel, nada.
     */
    fun DrawScope.sombraEnPared(p: PintorLibretaPsicodelia, forma: Path, desde: Offset, a: Float = 0.16f, lejos: Float = 1f) {
        val s = p.s
        var dx = (if (p.luzIzq(desde)) 1f else -1f) * s.d(5f) * lejos
        var aa = a
        if (p.o && p.k(desde) < 0.12f) {
            val f = p.frio(desde)
            if (p.tinta || f < 0.2f) return
            dx = -s.d(4f) * lejos; aa = a * (0.4f + 0.6f * f)
        }
        // Una sola sombra blanda: tres copias corridas hacia donde cae, cada vez más lejos y más tenues.
        val col = p.s(aa * 0.45f, p.frio(desde))
        for (f in floatArrayOf(0.45f, 0.75f, 1.1f)) translate(dx * f, s.d(3.5f) * lejos * f) { drawPath(forma, col) }
    }

    /** Una chincheta de cabeza redonda, del material [m]. */
    fun DrawScope.chincheta(p: PintorLibretaPsicodelia, c: Offset, r: Float, m: M) {
        drawCircle(p.s(0.35f, p.frio(c)), r, c + Offset(r * 0.6f, r * 0.7f))
        pieza(p, Path().apply { addOval(Rect(c, r)) }, m, Rect(c, r), REDONDO)
        drawCircle(p.b(0.7f, c), r * 0.35f, c - Offset(r * 0.3f, r * 0.3f))
    }

    // ---------------------------------------------------------------- el rincón, de atrás adelante

    fun DrawScope.rincon(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia) {
        pared(s, p)
        friso(s, p)
        bajoTabla(s, p)
        sombraLampara(s, p)
        recorte(s, p)
        clavo(s, p)
        tabla(s, p)
        radio(s, p)
    }

    fun DrawScope.delante(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia) {
        lata(s, p)
        frasco(s, p)
        lampara(s, p)
    }

    /**
     * El grano de película de la ciudad sobre todo el rincón. De noche, al nivel del de día a la vista: sobre lo oscuro los puntos
     * claros se leen más, así que va más bajo, y todavía más debajo de la tabla (allí se leía como ruido).
     */
    fun DrawScope.acabado(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia) {
        if (p.tinta) return
        with(PiezasPsicodelia) {
            if (!p.o) granoPelicula(null, TrazosCiudad.GRANO_DIA)
            else {
                clipRect(0f, 0f, s.w, s.tablaPie) { granoPelicula(null, TrazosCiudad.GRANO_DIA * 0.7f) }
                clipRect(0f, s.tablaPie, s.w, s.h) { granoPelicula(null, TrazosCiudad.GRANO_DIA * 0.4f) }
            }
        }
    }

    /** La mancha de sol de la tarde en la pared: la luz de la ventana (fuera del cuadro, a la izquierda), sesgada. */
    private fun manchaSol(s: SitioLibretaPsicodelia): Path {
        val x1 = minOf(s.w * 0.21f, s.plana.left - s.d(30f))
        return poligono(-s.d(10f), s.d(30f), x1, s.d(42f), x1 + s.d(18f), s.d(168f), -s.d(10f), s.d(156f))
    }

    /** Los parteluces de la ventana dentro de la mancha: el de en medio y el travesaño, también sesgados. */
    private fun parteluces(s: SitioLibretaPsicodelia): Path {
        val x1 = minOf(s.w * 0.21f, s.plana.left - s.d(30f))
        val xm = x1 * 0.48f
        val g = s.d(5.5f)
        val v = poligono(xm, s.d(36f), xm + g, s.d(36.5f), xm + g + s.d(16f), s.d(165f), xm + s.d(16f), s.d(164f))
        val yt = s.d(88f)
        val t = poligono(-s.d(10f), yt, x1 + s.d(10f), yt + s.d(12f), x1 + s.d(10f), yt + s.d(16f), -s.d(10f), yt + s.d(4f))
        return Path.combine(PathOperation.Union, v, t)
    }

    private fun DrawScope.pared(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia) {
        val w = s.w; val h = s.h; val u = s.U
        if (p.tinta) {
            if (!p.o) {
                // La pared a trama pareja de grabado: en el cartel, la luz la dicen las sombras a trama del lado derecho.
                drawRect(p.PAPEL_T)
                rayado(Rect(0f, s.molduraY, w, h), 4.6f * u, 0.75f * u, p.GRABAR, -45f, p.ii * 1.7f)
            } else {
                drawRect(mezclaPsi(p.NEGRO, p.ULT, 0.07f))
                luces(s, p)
            }
            return
        }
        if (!p.o) {
            drawRect(Brush.linearGradient(listOf(mezclaPsi(P.PARED, TrazosCiudad.AL_SOL, 0.08f), P.PARED, mezclaPsi(P.PARED, TrazosCiudad.SOMBRA, 0.08f)),
                Offset.Zero, Offset(w, h)))
            val sol = manchaSol(s)
            translate(s.d(1.5f), s.d(1.5f)) { drawPath(sol, mezclaPsi(P.PARED, TrazosCiudad.AL_SOL, 0.14f)) }
            drawPath(sol, mezclaPsi(P.PARED, TrazosCiudad.AL_SOL, 0.32f))
            clipPath(sol) { drawPath(parteluces(s), mezclaPsi(P.PARED, TrazosCiudad.AL_SOL, 0.06f)) }
        } else {
            drawRect(Brush.horizontalGradient(listOf(p.hondo(P.PARED, 0f), p.hondo(P.PARED, 0.3f), p.hondo(P.PARED, 1f)), 0f, w))
            // El charco de la lámpara, pintado con el color de la pared encendida (sin conos ni paneles encima).
            val cen = s.boca + (s.foco - s.boca) * 0.3f
            val rr = h * 0.85f
            val t = listOf(0f, 0.12f, 0.28f, 0.45f, 0.65f, 1f)
            val cols = t.map { f ->
                val q = cen + Offset(rr * f * 0.75f, rr * f * 0.66f)
                p.c(M.PARED, q).copy(alpha = if (f < 0.55f) 1f else (1f - (f - 0.55f) / 0.45f))
            }
            drawRect(Brush.radialGradient(*t.zip(cols).toTypedArray(), center = cen, radius = rr))
            // El frío de la ventana: una luz pálida de niebla que lame la pared del lado derecho.
            drawRect(Brush.horizontalGradient(listOf(Color.Transparent, P.NIEBLA.copy(alpha = 0.07f)), w * 0.7f, w), Offset(w * 0.7f, 0f), Size(w * 0.3f, h))
        }
        // Las pinceladas de la pintura vieja: trazos cortos, un poco más claros y más hondos que la pared (solo de día: de
        // noche la lámpara no las levanta y se leerían como rayas de luz).
        if (!p.o) pinceladas(s)
        desgaste(s, p)
    }

    private fun DrawScope.pinceladas(s: SitioLibretaPsicodelia) {
        val w = s.w
        val pinc = Path(); val pinc2 = Path()
        for (j in 0 until 70) {
            val a = Offset(w * azar(41, j), s.molduraY + (s.tablaY - s.molduraY) * azar(42, j))
            val l = s.d(8f + 14f * azar(43, j))
            val q = if (j % 2 == 0) pinc else pinc2
            q.moveTo(a.x, a.y); q.quadraticTo(a.x + l * 0.5f, a.y - s.d(1.5f) * azar(44, j), a.x + l, a.y + s.d(1f) * (azar(45, j) - 0.5f))
        }
        drawPath(pinc, TrazosCiudad.AL_SOL.copy(alpha = 0.09f), style = Stroke(s.d(2.2f), cap = StrokeCap.Round))
        drawPath(pinc2, TrazosCiudad.SOMBRA.copy(alpha = 0.05f), style = Stroke(s.d(2f), cap = StrokeCap.Round))
    }

    private fun DrawScope.desgaste(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia) {
        val w = s.w; val h = s.h; val u = s.U
        // El desgaste: desconchones que dejan ver el crema de debajo, una grieta y agujeros de clavo.
        listOf(Triple(0.03f, 0.56f, 1.0f), Triple(0.965f, 0.27f, 0.8f), Triple(0.71f, 0.11f, 0.55f), Triple(0.9f, 0.68f, 0.6f)).forEachIndexed { i, (fx, fy, e) ->
            val r = Rect(w * fx - s.d(10f) * e, h * fy - s.d(6.5f) * e, w * fx + s.d(10f) * e, h * fy + s.d(6.5f) * e)
            val forma = contornoIrregular(r, 70 + i, 14, 0.22f)
            drawPath(forma, p.c(M.FRISO, r.center).copy(alpha = 0.85f))
            translate(0.8f * u, 0.8f * u) { drawPath(forma, p.s(0.18f, p.frio(r.center)), style = Stroke(0.8f * u)) }
        }
        val grieta = Path().apply {
            moveTo(w * 0.995f, h * 0.08f); lineTo(w * 0.978f, h * 0.13f); lineTo(w * 0.984f, h * 0.17f); lineTo(w * 0.966f, h * 0.23f); lineTo(w * 0.971f, h * 0.27f)
        }
        drawPath(grieta, p.s(0.3f, p.frio(Offset(w, 0f))), style = Stroke(0.8f * u))
        for ((fx, fy) in listOf(0.27f to 0.13f, 0.62f to 0.15f, 0.05f to 0.4f)) {
            val c = Offset(w * fx, h * fy)
            drawCircle(p.s(0.45f, p.frio(c)), 1.1f * u, c)
            drawCircle(p.b(0.5f, c), 0.6f * u, Offset(c.x - 0.6f * u, c.y - 0.6f * u))
        }
    }

    /**
     * Las luces líquidas en la pared (cartel oscuro): tres manchas planas de tinta, de borde blando y vivo, con gotas sueltas;
     * crecen y suben de croma con la intensidad; la de bermellón aparece desde i = 0.25. Solo en la pared: el periódico va
     * delante y nunca les queda debajo la cabecera ni la cuenta.
     */
    private fun DrawScope.luces(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia) {
        val crece = 1f + 0.4f * p.ii
        val lista = listOf(Triple(p.manchaM, p.MAG, 0.28f), Triple(p.manchaU, p.ULT, 0.26f), Triple(p.manchaB, p.BER, 0.16f))
        lista.forEachIndexed { j, (cen, col, r0) ->
            val a = if (j == 2) p.med.bermellon else 1f
            if (a <= 0f) return@forEachIndexed
            val rr = s.h * r0 * crece
            val forma = gota(cen, rr, 300 + j * 17, 0.22f + 0.2f * p.ii)
            conRegistro(if (j == 0) TrazosTinta.Tinta.MAGENTA else if (j == 1) TrazosTinta.Tinta.ULTRAMAR else TrazosTinta.Tinta.BERMELLON, p.med.registro) {
                drawPath(forma, col.copy(alpha = 0.72f * a))
                drawPath(gota(cen + Offset(rr * 0.1f, -rr * 0.08f), rr * 0.55f, 330 + j, 0.3f), mezclaPsi(col, p.CREMA, 0.25f).copy(alpha = 0.6f * a))
                for (q in 0 until (if (j == 2) 0 else 4)) {
                    val ang = azar(360 + j, q) * 6.28f
                    val rq = rr * (0.035f + 0.06f * azar(370 + j, q))
                    val d = 1.05f + 0.25f * azar(380 + j, q)
                    drawCircle(col.copy(alpha = 0.7f * a), rq, cen + Offset(cos(ang) * rr * d, sin(ang) * rr * d))
                }
                drawPath(forma, p.CREMA.copy(alpha = 0.3f * a), style = Stroke(1.2f * density))
            }
        }
    }

    /** Una gota de aceite: un contorno blando de 9 puntos alrededor de [c], con su azar fijo. */
    private fun gota(c: Offset, r: Float, semilla: Int, irregular: Float): Path {
        val n = 9
        val pts = List(n) { k ->
            val a = 2f * PI.toFloat() * k / n + azar(semilla, k + 20) * 0.3f
            val rr = r * (1f - irregular + 2f * irregular * azar(semilla, k))
            Offset(c.x + cos(a) * rr, c.y + sin(a) * rr * 0.85f)
        }
        return Path().apply {
            moveTo((pts[0].x + pts[1].x) / 2, (pts[0].y + pts[1].y) / 2)
            for (k in 1..n) {
                val p1 = pts[k % n]; val p2 = pts[(k + 1) % n]
                val m = Offset((p1.x + p2.x) / 2, (p1.y + p2.y) / 2)
                val a0 = Offset((pts[k - 1].x + p1.x) / 2, (pts[k - 1].y + p1.y) / 2)
                cubicTo(a0.x + (p1.x - a0.x) * 0.66f, a0.y + (p1.y - a0.y) * 0.66f, m.x + (p1.x - m.x) * 0.66f, m.y + (p1.y - m.y) * 0.66f, m.x, m.y)
            }
            close()
        }
    }

    /** El friso crema de arriba y la moldura de colgar cuadros, con su luz arriba y su sombra debajo. */
    private fun DrawScope.friso(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia) {
        val w = s.w; val u = s.U
        val fr = Rect(0f, 0f, w, s.frisoY)
        if (p.tinta) drawRect(if (p.o) mezclaPsi(p.NEGRO, p.ULT, 0.11f) else p.PAPEL_T, fr.topLeft, fr.size)
        else franja(p, fr, M.FRISO)
        val mr = Rect(0f, s.frisoY, w, s.molduraY)
        franja(p, mr, M.MOLDURA)
        drawRect(p.b(0.5f, mr.center), mr.topLeft, Size(w, 1.1f * u))
        drawRect(p.s(0.25f, 0.5f), Offset(0f, mr.bottom - 1.3f * u), Size(w, 1.3f * u))
        drawRect(p.s(0.12f, 0.5f), Offset(0f, mr.bottom), Size(w, 3f * u))
        if (p.tinta) {
            val l = if (p.o) p.CREMA.copy(alpha = 0.3f) else p.GRABAR
            drawLine(l, Offset(0f, mr.top), Offset(w, mr.top), 1f * u)
            drawLine(l, Offset(0f, mr.bottom), Offset(w, mr.bottom), 1f * u)
        }
    }

    /** Debajo de la tabla: la pared en su sombra, las ediciones viejas atadas y las dos pilas de ladrillo. */
    private fun DrawScope.bajoTabla(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia) {
        val r = Rect(0f, s.tablaPie, s.w, s.h)
        when {
            p.tinta && !p.o -> rayado(r, 3.2f * s.U, 0.7f * s.U, p.GRABAR, 45f, p.ii * 1.2f)
            p.tinta -> drawRect(p.NEGRO.copy(alpha = 0.55f), r.topLeft, r.size)
            // De noche, más hondo: lo que hay debajo (ladrillo, madera, papel) se lee por su color contra la penumbra.
            p.o -> drawRect(Brush.verticalGradient(listOf(p.s(0.62f, 0.4f), p.s(0.4f, 0.5f)), r.top, r.bottom), r.topLeft, r.size)
            else -> drawRect(Brush.verticalGradient(listOf(p.s(0.5f, 0.4f), p.s(0.22f, 0.4f)), r.top, r.bottom), r.topLeft, r.size)
        }
        pilas(s, p)
        cajon(s, p)
        pilar(s, p, s.pilarIzq, 11)
        pilar(s, p, s.pilarDer, 23)
    }

    /**
     * Las ediciones viejas, dobladas y apiladas en el suelo entre los ladrillos, atadas con bramante: más pilas cuantas más hojas
     * (con menos de una semana de ediciones, todas caben en el fajo y el suelo queda libre).
     */
    private fun DrawScope.pilas(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia) {
        val hojas = s.hojas
        if (hojas < 7) return
        val n = 1 + (if (hojas > 45) 1 else 0) + (if (hojas > 120) 1 else 0)
        val x0 = s.pilarIzq.right + s.d(10f); val x1 = s.cajon.left - s.d(8f)
        val espacio = x1 - x0
        val ancho = min(espacio / n - s.d(10f), s.d(92f))
        val tope = s.h - s.tablaPie - s.d(6f)
        for (j in 0 until n) {
            val cuenta = when (j) { 0 -> min(hojas, 45); 1 -> min(hojas - 45, 75); else -> min(hojas - 120, 80) }
            val alto = minOf(s.d(10f + cuenta * (if (j == 0) 0.9f else 0.55f)), tope)
            val cx = x0 + espacio * (j + 0.5f) / n + s.d(6f) * (azar(41, j) - 0.5f)
            pila(s, p, Rect(cx - ancho / 2f, s.h - alto, cx + ancho / 2f, s.h + s.d(2f)), 50 + j * 7)
        }
    }

    private fun DrawScope.pila(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia, r: Rect, semilla: Int) {
        val u = s.U
        val capa = s.d(1.9f)
        // La cara de arriba (vista un poco desde arriba): el papel de la última edición, con su raya de cabecera.
        val arriba = poligono(r.left + s.d(3f), r.top - s.d(4.5f), r.right + s.d(1f), r.top - s.d(4.5f), r.right, r.top, r.left, r.top)
        drawPath(arriba, mezclaPsi(p.c(M.VIEJA, r.center), if (p.tinta) p.PAPEL_T else TrazosCiudad.AL_SOL, if (p.o) 0f else 0.18f))
        drawLine(p.c(M.TINTA, r.center).copy(alpha = 0.5f), Offset(r.left + s.d(10f), r.top - s.d(2.6f)), Offset(r.right - s.d(14f), r.top - s.d(2.6f)), 0.9f * u)
        // Las capas: el doblez de cada edición, de su amarillo, sin alinear del todo.
        var y = r.top
        var k = 0
        val sep = p.s(0.3f, p.frio(r.center))
        while (y < r.bottom) {
            val izq = r.left + s.d(2.5f) * (azar(semilla, k) - 0.5f)
            val der = r.right + s.d(3f) * (azar(semilla, k + 40) - 0.5f)
            val col = mezclaPsi(p.c(M.VIEJA, Offset((izq + der) / 2f, y)), p.c(M.PRENSA, Offset((izq + der) / 2f, y)), azar(semilla, k + 80))
            drawRect(col, Offset(izq, y), Size(der - izq, capa))
            drawLine(sep, Offset(izq, y + capa), Offset(der, y + capa), 0.5f * u)
            y += capa; k++
        }
        if (p.tinta && !p.o) {
            drawRect(p.GRABAR, r.topLeft, r.size, style = Stroke(0.9f * u))
            rayado(Rect(r.right - r.width * 0.25f, r.top, r.right, r.bottom), 2.6f * u, 0.8f * u, p.GRABAR, -45f)
        } else {
            drawRect(p.s(0.2f, p.frio(r.center)), Offset(r.right - r.width * 0.25f, r.top), Size(r.width * 0.25f, r.height))
            drawRect(p.b(0.2f, r.center), r.topLeft, Size(r.width * 0.2f, r.height))
        }
        // El bramante: dos vueltas por delante y el nudo arriba.
        val br = p.c(M.BRAMANTE, r.center)
        for (fx in listOf(0.3f, 0.68f)) {
            val x = r.left + r.width * fx
            drawLine(br, Offset(x, r.top - s.d(3f)), Offset(x + s.d(1f), r.bottom), 1.3f * u)
            drawLine(p.s(0.3f), Offset(x + 1.2f * u, r.top), Offset(x + s.d(1f) + 1.2f * u, r.bottom), 0.6f * u)
        }
        drawLine(br, Offset(r.left + r.width * 0.3f, r.top - s.d(3f)), Offset(r.left + r.width * 0.68f, r.top - s.d(3f)), 1.2f * u)
        val nudo = Offset(r.left + r.width * 0.5f, r.top - s.d(3f))
        drawOval(br, Offset(nudo.x - s.d(4f), nudo.y - s.d(3.5f)), Size(s.d(4f), s.d(3f)), style = Stroke(1.1f * u))
        drawOval(br, Offset(nudo.x, nudo.y - s.d(3f)), Size(s.d(4.5f), s.d(3f)), style = Stroke(1.1f * u))
        drawLine(br, nudo, nudo + Offset(s.d(3f), s.d(5f)), 1.1f * u)
    }

    /**
     * El cajón de fruta de la biblioteca, con los discos de pie: el frente de listones con sus rendijas, los testeros, las marcas
     * de tinta roja del almacén (cuadritos, sin letras) y, asomando por arriba, los cantos de las fundas de colores.
     */
    private fun DrawScope.cajon(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia) {
        val u = s.U
        val r = s.cajon
        if (r.width < s.d(30f)) return
        // Las fundas que asoman: cantos de cartón de colores, de pie y un poco ladeadas.
        val fundas = listOf(M.ROJO, M.MARFIL, M.AZUL, M.NARANJA, M.MARFIL, M.ESMALTE, M.TINTA, M.MARFIL, M.ROJO, M.AZUL, M.MARFIL, M.NARANJA)
        val ancho = s.d(5.2f)
        var x = r.left + s.d(7f)
        var j = 0
        while (x < r.right - s.d(10f)) {
            val alto = s.d(7f + 4f * azar(97, j))
            val f = Rect(x, r.top - alto, x + ancho * (0.8f + 0.4f * azar(98, j)), r.top + s.d(4f))
            drawRect(p.c(fundas[j % fundas.size], f.center), f.topLeft, f.size)
            drawLine(p.s(0.35f, p.frio(f.center)), Offset(f.right, f.top), Offset(f.right, f.bottom), 0.8f * u)
            if (p.tinta && !p.o) drawRect(p.GRABAR, f.topLeft, f.size, style = Stroke(0.6f * u))
            x = f.right + s.d(0.6f); j++
        }
        drawRect(p.s(0.3f, p.frio(r.center)), Offset(r.left, r.top - s.d(12f)), Size(r.width, s.d(12f)))
        // El frente: dos listones con su rendija y los testeros a los lados.
        val alto = s.d(15f)
        val gap = s.d(4.5f)
        var y = r.top
        var k = 0
        while (y < r.bottom) {
            val l = Rect(r.left, y, r.right, y + alto)
            pieza(p, caja(l), M.PINO, l, TUMBADO, 0.8f, mezclaPsi(p.c(M.PINO, l.center), p.c(M.BRAMANTE, l.center), 0.35f))
            if (!p.tinta) vetas(l, p.s(0.18f), 600 + k, 0.7f, ondulacion = 0.4f)
            y += alto
            if (y < r.bottom) drawRect(p.c(M.HUECO, l.center).copy(alpha = 0.9f), Offset(r.left, y), Size(r.width, gap))
            y += gap; k++
        }
        // Las marcas del almacén: cuatro cuadritos de tinta roja, estampados.
        val tinta = p.c(M.ROJO, r.center).copy(alpha = 0.75f)
        for (q in 0 until 4) drawRect(tinta, Offset(r.left + r.width * 0.36f + q * s.d(6.5f), r.top + s.d(5f)), Size(s.d(4.5f), s.d(4.5f)))
        for (xx in listOf(r.left, r.right - s.d(6f))) {
            val t = Rect(xx, r.top - s.d(2f), xx + s.d(6f), r.bottom)
            pieza(p, caja(t), M.PINO, t, PLANO, 1f, mezclaPsi(p.c(M.PINO, t.center), p.s(1f, p.frio(t.center)), 0.12f))
        }
        drawRect(Brush.verticalGradient(listOf(p.s(0.35f, p.frio(r.center)), Color.Transparent), r.top - s.d(12f), r.top + s.d(10f)), Offset(r.left, r.top - s.d(12f)), Size(r.width, s.d(22f)))
    }

    /** Una pila de ladrillos de la biblioteca: hiladas de ladrillo de canto con su junta, sus desportilladuras y su moteado. */
    private fun DrawScope.pilar(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia, r: Rect, semilla: Int) {
        val u = s.U
        franja(p, r, M.JUNTA)
        val hilada = s.d(26f)
        val junta = s.d(2.6f)
        var y = r.top
        var k = 0
        while (y < r.bottom) {
            val b = Rect(r.left + junta * 0.5f, y + (if (k == 0) 0f else junta * 0.5f), r.right - junta * 0.5f, y + hilada - junta * 0.5f)
            val base = p.c(M.LADRILLO, b.center)
            val col = if (p.tinta) base else mezclaPsi(base, if (azar(semilla, k) > 0.5f) TrazosCiudad.SOMBRA else Color(0xFFB0573B), 0.12f + 0.12f * azar(semilla, k + 9))
            val forma = caja(b)
            pieza(p, forma, M.LADRILLO, b, PLANO, 1f, col)
            // El moteado y una esquina desportillada.
            if (!p.tinta || !p.o) for (q in 0 until 5) {
                val c = Offset(b.left + b.width * azar(semilla, k * 10 + q), b.top + b.height * azar(semilla + 3, k * 10 + q))
                drawCircle(p.s(0.25f, p.frio(c)), (0.5f + 0.6f * azar(semilla + 5, q)) * u, c)
            }
            val ch = s.d(4f) * (0.6f + azar(semilla + 7, k))
            if (k % 2 == 0) drawPath(poligono(b.right - ch, b.top, b.right, b.top, b.right, b.top + ch * 0.8f), p.c(M.JUNTA, b.center))
            else drawPath(poligono(b.left, b.bottom - ch, b.left + ch, b.bottom, b.left, b.bottom), p.c(M.JUNTA, b.center))
            y += hilada; k++
        }
        // La sombra de la tabla en lo alto de la pila.
        drawRect(Brush.verticalGradient(listOf(p.s(0.4f, p.frio(r.center)), Color.Transparent), r.top, r.top + s.d(12f)), r.topLeft, Size(r.width, s.d(12f)))
    }

    /** La sombra de los brazos de la lámpara en la pared (de día): nítida dentro de la mancha de sol, apenas fuera. */
    private fun DrawScope.sombraLampara(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia) {
        if (p.o || p.tinta) return
        val brazos = Path().apply {
            moveTo(s.prensa.x, s.tablaY - s.d(10f)); lineTo(s.codo.x, s.codo.y); lineTo(s.cabeza.x, s.cabeza.y); lineTo(s.boca.x, s.boca.y)
        }
        val g = Stroke(s.d(3.4f), cap = StrokeCap.Round, join = StrokeJoin.Round)
        translate(s.d(12f), s.d(9f)) {
            drawPath(brazos, p.s(0.07f), style = g)
            clipPath(manchaSol(s)) { drawPath(brazos, p.s(0.2f), style = g) }
        }
    }

    /** El recorte de periódico clavado en la pared, sobre la radio: titular, un grabado chico y dos columnas; la esquina se levanta. */
    private fun DrawScope.recorte(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia) {
        val u = s.U
        val r = s.recorte
        if (r.width < s.d(20f)) return
        rotate(3f, Offset(r.center.x, r.top)) {
            sombraEnPared(p, caja(r), r.center, 0.18f, 0.7f)
            pieza(p, caja(r), M.VIEJA, r, PLANO, 0.6f)
            val tn = if (p.tinta && p.o) mezclaPsi(p.NEGRO, p.ULT, 0.3f) else p.c(M.TINTA, r.center)
            val m = r.deflate(r.width * 0.09f)
            drawRect(tn.copy(alpha = 0.85f), m.topLeft, Size(m.width * 0.92f, s.d(3.2f)))
            drawRect(tn.copy(alpha = 0.85f), Offset(m.left, m.top + s.d(5f)), Size(m.width * 0.6f, s.d(3.2f)))
            // El grabado chico: la cuesta con tres frontones de victoriana.
            val g = Rect(m.left, m.top + s.d(11f), m.left + m.width * 0.5f, m.top + s.d(11f) + m.width * 0.42f)
            drawRect(tn.copy(alpha = 0.18f), g.topLeft, g.size)
            val techos = Path().apply {
                moveTo(g.left, g.bottom - g.height * 0.3f)
                for (q in 0 until 3) {
                    val x = g.left + g.width * q / 3f
                    lineTo(x + g.width / 6f, g.top + g.height * (0.25f + 0.08f * q)); lineTo(x + g.width / 3f, g.bottom - g.height * (0.3f + 0.06f * q))
                }
            }
            drawPath(techos, tn.copy(alpha = 0.8f), style = Stroke(0.9f * u, join = StrokeJoin.Round))
            drawRect(tn.copy(alpha = 0.6f), g.topLeft, g.size, style = Stroke(0.6f * u))
            columnas(Rect(g.right + s.d(4f), g.top, m.right, m.bottom), tn, 2, 73, u)
            columnas(Rect(m.left, g.bottom + s.d(4f), g.right, m.bottom), tn, 1, 79, u)
            // La esquina de abajo a la derecha, que se levanta del yeso.
            val e = r.width * 0.13f
            drawPath(poligono(r.right - e, r.bottom, r.right, r.bottom - e, r.right, r.bottom), p.c(M.PARED, r.bottomRight).let { if (p.tinta && !p.o) p.PAPEL_T else it })
            pieza(p, poligono(r.right - e, r.bottom, r.right, r.bottom - e, r.right - e * 0.3f, r.bottom - e * 0.2f), M.MARFIL, Rect(r.right - e, r.bottom - e, r.right, r.bottom), TUMBADO)
            chincheta(p, Offset(r.left + r.width * 0.1f, r.top + r.width * 0.08f), 2.4f * u, M.ROJO)
            chincheta(p, Offset(r.right - r.width * 0.1f, r.top + r.width * 0.08f), 2.4f * u, M.AZUL)
        }
    }

    /**
     * Columnas de texto a pulso, sin letras: [n] columnas de renglones de largo desigual partidos en palabras (huecos de largo
     * distinto), con el margen de la izquierda un poco desparejo, algún fin de párrafo y dos grosores de trazo.
     */
    fun DrawScope.columnas(r: Rect, tinta: Color, n: Int, semilla: Int, u: Float, paso: Float = 2.9f, grosor: Float = 1f) {
        if (r.width <= 2f || r.height <= 2f) return
        val sep = 3f * u
        val ancho = (r.width - sep * (n - 1)) / n
        val fino = Path(); val grueso = Path()
        for (j in 0 until n) {
            var y = r.top + 1f * u
            var q = 0
            val x0 = r.left + j * (ancho + sep)
            while (y < r.bottom - 0.5f * u) {
                val fin = azar(semilla + j, q) > 0.84f
                val largo = ancho * (if (fin) 0.3f + 0.35f * azar(semilla + j, q + 50) else 0.84f + 0.16f * azar(semilla + j, q + 90))
                val trazo = if (azar(semilla + j, q + 170) > 0.5f) grueso else fino
                var x = x0 + 0.6f * u * azar(semilla + j, q + 210)
                var w = 0
                while (x < x0 + largo - 1f * u) {
                    val pal = minOf(ancho * (0.12f + 0.22f * azar(semilla * 3 + j, q * 7 + w)), x0 + largo - x)
                    val dy = (azar(semilla + j, q * 5 + w + 130) - 0.5f) * 0.45f * u
                    trazo.moveTo(x, y + dy); trazo.lineTo(x + pal, y - dy * 0.5f)
                    x += pal + (1f + 0.9f * azar(semilla + 11, q * 3 + w)) * u
                    w++
                }
                y += paso * u * (if (fin) 1.6f else 1f); q++
            }
        }
        drawPath(fino, tinta.copy(alpha = tinta.alpha * 0.4f), style = Stroke(grosor * 0.85f * u, cap = StrokeCap.Round))
        drawPath(grueso, tinta.copy(alpha = tinta.alpha * 0.48f), style = Stroke(grosor * 1.15f * u, cap = StrokeCap.Round))
    }

    /** El clavo de la pinza, en la pared. */
    private fun DrawScope.clavo(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia) {
        val c = s.clavo
        sombraEnPared(p, Path().apply { addOval(Rect(c, s.d(2.4f))) }, c, 0.3f, 0.4f)
        drawCircle(p.c(M.PINZA, c), s.d(2.4f), c)
        drawCircle(p.c(M.CROMO, c).copy(alpha = 0.7f), s.d(1f), c - Offset(s.d(0.7f), s.d(0.7f)))
    }

    /** La tabla de pino de la biblioteca: la cara de arriba (vista un poco desde arriba), su canto y las vetas. */
    private fun DrawScope.tabla(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia) {
        val u = s.U
        val arriba = Rect(s.tablaX0, s.tablaY, s.tablaX1, s.tablaFrente)
        val canto = Rect(s.tablaX0, s.tablaFrente, s.tablaX1, s.tablaPie)
        // De noche en la ciudad, el charco de la lámpara en el tablero: bajo la pantalla, de la lata al pie del periódico, y se
        // apaga hacia los lados; en el canto, que la mira de canto, más tenue.
        val nocheCiudad = p.o && !p.tinta
        val cen = Offset(s.plana.left + s.d(6f), arriba.center.y + s.d(1f))
        franja(p, arriba, M.PINO)
        if (nocheCiudad) charco(cen, s.d(84f), s.d(13f), p.c(M.PINO, cen, 0.85f), arriba)
        if (!p.tinta) {
            vetas(arriba, p.s(0.22f), 501, 0.8f, ondulacion = 0.4f)
            drawRect(p.b(0.18f, arriba.center), arriba.topLeft, arriba.size)
        }
        franja(p, canto, M.PINO)
        if (nocheCiudad) charco(cen, s.d(66f), s.d(16f), p.c(M.PINO, cen, 0.5f), canto)
        if (!p.tinta) {
            vetas(canto, p.s(0.25f), 503, 0.9f, ondulacion = 0.3f)
            drawRect(p.s(0.16f), canto.topLeft, canto.size)
            drawLine(p.b(0.5f, canto.center), Offset(canto.left, canto.top + 0.5f * u), Offset(canto.right, canto.top + 0.5f * u), 1f * u)
        } else if (!p.o) {
            rayado(canto, 2.6f * u, 0.8f * u, p.GRABAR, -45f, p.ii)
        }
        // Donde la tabla toca la pared, la raya honda; los extremos de la tabla, con su testa.
        drawLine(p.s(0.35f, 0.5f), Offset(arriba.left, arriba.top + 0.6f * u), Offset(arriba.right, arriba.top + 0.6f * u), 1.2f * u)
        for (x in listOf(s.tablaX0, s.tablaX1 - s.d(3f))) drawRect(p.s(0.22f, p.frio(Offset(x, canto.top))), Offset(x, arriba.top), Size(s.d(3f), canto.bottom - arriba.top))
        if (p.tinta) {
            val l = p.linea(arriba.center)
            drawRect(l, arriba.topLeft, Size(arriba.width, canto.bottom - arriba.top), style = Stroke((if (p.o) 0.8f else 1.05f) * u))
            drawLine(l, Offset(canto.left, canto.top), Offset(canto.right, canto.top), 0.9f * u)
        }
        if (p.o && !p.tinta) drawLine(P.LAMPARA.copy(alpha = 0.35f), Offset(arriba.left, canto.top), Offset(s.w * 0.55f, canto.top), 1f * u)
    }

    /** Un charco de luz de color [col] en [dentro]: una mancha ovalada de [rx] × [ry] alrededor de [cen], llena al centro y que se apaga. */
    private fun DrawScope.charco(cen: Offset, rx: Float, ry: Float, col: Color, dentro: Rect) {
        clipRect(dentro.left, dentro.top, dentro.right, dentro.bottom) {
            scale(1f, ry / rx, cen) {
                drawCircle(Brush.radialGradient(0f to col, 0.3f to col.copy(alpha = 0.8f), 0.65f to col.copy(alpha = 0.3f), 1f to col.copy(alpha = 0f),
                    center = cen, radius = rx), rx, cen)
            }
        }
    }

    /**
     * La radio portátil de dos tonos (la del dial del buscador), apagada, contra la pared a la derecha: el estuche de plástico
     * verde agua (de noche, azul hondo con el canto frío de la ventana) con su asa de cromo, la rejilla crema del altavoz y el dial
     * redondo con sus rayitas (sin cifras) y la aguja.
     */
    private fun DrawScope.radio(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia) {
        val u = s.U
        val r = s.radio
        if (r.width < s.d(26f)) return
        val rh = r.height; val rw = r.width
        val cuerpo = redondeado(r, rh * 0.16f)
        // El asa de cromo, detrás del borde de arriba.
        val asa = Path().apply {
            moveTo(r.left + rw * 0.14f, r.top + rh * 0.05f)
            cubicTo(r.left + rw * 0.18f, r.top - rh * 0.36f, r.right - rw * 0.18f, r.top - rh * 0.36f, r.right - rw * 0.14f, r.top + rh * 0.05f)
        }
        sombraEnPared(p, cuerpo, r.center, 0.16f, 0.8f)
        translate(s.d(4f), s.d(2.5f)) { if (!p.o) drawPath(asa, p.s(0.12f), style = Stroke(s.d(2.4f))) }
        drawPath(asa, p.c(M.CROMO, Offset(r.center.x, r.top)), style = Stroke(s.d(2.4f), cap = StrokeCap.Round))
        drawPath(asa, p.b(0.5f, r.center), style = Stroke(s.d(0.8f), cap = StrokeCap.Round))
        if (p.tinta) drawPath(asa, p.linea(r.center), style = Stroke(0.7f * u))
        contacto(p, Offset(r.center.x, r.bottom), rw * 1.08f, s.d(5f), 0.35f)
        pieza(p, cuerpo, M.RADIO, r, PLANO, 1.2f)
        if (p.o && !p.tinta) {
            // El canto frío: la niebla de la ventana lame el lado derecho del estuche y lo de arriba.
            clipPath(cuerpo) {
                drawRect(Brush.horizontalGradient(listOf(Color.Transparent, P.NIEBLA.copy(alpha = 0.24f)), r.left + rw * 0.55f, r.right), r.topLeft, r.size)
            }
            clipRect(r.left + rw * 0.45f, r.top - s.d(2f), r.right + s.d(2f), r.bottom - rh * 0.18f) {
                drawPath(cuerpo, P.NIEBLA.copy(alpha = 0.62f), style = Stroke(s.d(1.2f)))
            }
        }
        // La rejilla del altavoz: la placa crema con sus agujeros.
        val rej = Rect(r.left + rw * 0.07f, r.top + rh * 0.17f, r.left + rw * 0.6f, r.bottom - rh * 0.15f)
        pieza(p, redondeado(rej, rh * 0.08f), M.MARFIL, rej, PLANO, 0.6f)
        val paso = maxOf(s.d(3.6f), 2f)
        val hueco = p.c(M.HUECO, rej.center).copy(alpha = 0.6f)
        var yy = rej.top + paso * 0.8f
        while (yy < rej.bottom - paso * 0.4f) {
            var xx = rej.left + paso * 0.8f
            while (xx < rej.right - paso * 0.4f) { drawCircle(hueco, 0.75f * u, Offset(xx, yy)); xx += paso }
            yy += paso
        }
        // El dial redondo: la esfera crema con su aro de cromo, las rayitas, la aguja roja y el botón.
        val dc = Offset(r.left + rw * 0.8f, r.top + rh * 0.5f)
        val dr = minOf(rh * 0.3f, rw * 0.15f)
        drawCircle(p.c(M.MARFIL, dc), dr, dc)
        val tn = p.c(M.TINTA, dc).copy(alpha = 0.7f)
        for (q in 0 until 18) {
            val a = (200f + 140f * q / 17f) * PI.toFloat() / 180f
            val l = if (q % 3 == 0) 0.3f else 0.17f
            drawLine(tn, dc + Offset(cos(a), sin(a)) * (dr * 0.88f), dc + Offset(cos(a), sin(a)) * (dr * (0.88f - l)), 0.6f * u)
        }
        val ag = 255f * PI.toFloat() / 180f
        drawLine(p.c(M.ROJO, dc), dc, dc + Offset(cos(ag), sin(ag)) * (dr * 0.82f), 1f * u)
        drawCircle(p.c(M.CROMO, dc), dr, dc, style = Stroke(s.d(1.6f)))
        drawCircle(p.c(M.HUECO, dc), dr * 0.22f, dc)
        drawCircle(p.b(0.6f, dc), dr * 0.08f, dc - Offset(dr * 0.06f, dr * 0.06f))
        if (p.tinta) drawCircle(p.linea(dc), dr, dc, style = Stroke(0.8f * u))
        // La ruedita del volumen, que asoma por arriba.
        val rv = Rect(r.right - rw * 0.3f, r.top - s.d(2f), r.right - rw * 0.2f, r.top + s.d(2f))
        pieza(p, redondeado(rv, s.d(1f)), M.CROMO, rv, REDONDO)
    }

    // ---------------------------------------------------------------- lo de delante del fajo

    /**
     * La lámpara de brazo verde del Ideario, prensada al canto de la tabla: la prensa con su tornillo, los dos brazos de varillas
     * con sus resortes, el codo, la pantalla de cono y la boca (con la bombilla encendida de noche en la ciudad).
     */
    private fun DrawScope.lampara(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia) {
        val u = s.U
        // La prensa: el pie sobre la tabla y la mordaza que abraza el canto, con su tornillo y su mariposa.
        val pie = Rect(s.prensa.x - s.d(8f), s.tablaY - s.d(9f), s.prensa.x + s.d(8f), s.tablaFrente - s.d(3f))
        contacto(p, Offset(pie.center.x, pie.bottom), pie.width * 1.5f, s.d(4f), 0.35f)
        pieza(p, redondeado(pie, s.d(2f)), M.ESMALTE, pie, PLANO)
        val mordaza = Rect(s.prensa.x - s.d(3.5f), s.tablaFrente - s.d(3f), s.prensa.x + s.d(3.5f), s.tablaPie + s.d(4f))
        pieza(p, caja(mordaza), M.ESMALTE, mordaza, PLANO)
        drawLine(p.c(M.CROMO, mordaza.center), Offset(mordaza.center.x, mordaza.bottom), Offset(mordaza.center.x, mordaza.bottom + s.d(9f)), s.d(1.8f))
        drawLine(p.c(M.CROMO, mordaza.center), Offset(mordaza.center.x - s.d(5f), mordaza.bottom + s.d(9f)), Offset(mordaza.center.x + s.d(5f), mordaza.bottom + s.d(9f)), s.d(2.2f), StrokeCap.Round)
        val base = Offset(s.prensa.x, pie.top)
        brazo(s, p, base, s.codo)
        brazo(s, p, s.codo, s.cabeza)
        drawCircle(p.c(M.CROMO, s.codo), s.d(3f), s.codo)
        drawCircle(p.s(0.4f), s.d(1.2f), s.codo)
        // La pantalla: un cono de la cabeza a la boca.
        val nrm = Offset(-s.eje.y, s.eje.x)
        val r0 = s.d(5f); val r1 = s.d(15f)
        val cab = s.cabeza; val boca = s.boca
        val pant = Path().apply {
            moveTo(cab.x + nrm.x * r0, cab.y + nrm.y * r0); lineTo(boca.x + nrm.x * r1, boca.y + nrm.y * r1)
            lineTo(boca.x - nrm.x * r1, boca.y - nrm.y * r1); lineTo(cab.x - nrm.x * r0, cab.y - nrm.y * r0); close()
        }
        val rp = Rect(minOf(boca.x - r1, cab.x - r0), cab.y - r0, maxOf(boca.x + r1, cab.x + r0), boca.y + r1 * 0.3f)
        if (!p.o) translate(s.d(12f), s.d(9f)) { drawPath(pant, p.s(0.14f)) }
        pieza(p, pant, M.ESMALTE, rp, REDONDO)
        drawCircle(p.c(M.ESMALTE, cab), r0 * 1.2f, cab)
        drawCircle(p.c(M.CROMO, cab), r0 * 0.45f, cab - nrm * (r0 * 1.4f))
        // La boca: el borde enrollado y, dentro, la bombilla (encendida de noche en la ciudad).
        val ang = (kotlin.math.atan2(s.eje.y, s.eje.x) * 180f / PI.toFloat()) - 90f
        val bocaR = Rect(boca.x - r1, boca.y - r1 * 0.32f, boca.x + r1, boca.y + r1 * 0.32f)
        val encendida = p.o && !p.tinta
        rotate(ang, boca) {
            drawOval(if (encendida) P.LAMPARA else p.c(M.HUECO, boca), bocaR.topLeft, bocaR.size)
            if (encendida) drawOval(Color(0xFFFFF4DC), Offset(boca.x - r1 * 0.45f, boca.y - r1 * 0.16f), Size(r1 * 0.9f, r1 * 0.32f))
            else drawOval(p.c(M.CROMO, boca).copy(alpha = 0.55f), Offset(boca.x - r1 * 0.35f, boca.y - r1 * 0.12f), Size(r1 * 0.7f, r1 * 0.24f))
            drawOval(p.c(M.CROMO, boca), bocaR.topLeft, bocaR.size, style = Stroke(1.5f * u))
            if (p.tinta) drawOval(p.linea(boca), bocaR.topLeft, bocaR.size, style = Stroke(0.9f * u))
        }
        if (encendida) mancha(boca + s.eje * s.d(4f), s.d(22f), Color(0xFFFFF0D0).copy(alpha = 0.5f))
    }

    /** Un brazo de la lámpara de [a] a [z]: dos varillas paralelas, su filo de luz y el resorte en el tercio del medio. */
    private fun DrawScope.brazo(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia, a: Offset, z: Offset) {
        val u = s.U
        val dx = z.x - a.x; val dy = z.y - a.y
        val l = maxOf(sqrt(dx * dx + dy * dy), 1f)
        val n = Offset(-dy / l, dx / l) * s.d(1.5f)
        val col = p.c(M.ESMALTE, (a + z) / 2f)
        for (sg in listOf(-1f, 1f)) drawLine(col, a + n * sg, z + n * sg, s.d(1.5f), StrokeCap.Round)
        drawLine(p.b(0.5f, (a + z) / 2f), a - n, z - n, 0.7f * u)
        val desde = a + Offset(dx, dy) * 0.32f
        val m = 9
        for (k in 0..m) {
            val q = desde + Offset(dx, dy) * (0.3f * k / m)
            drawLine(p.c(M.CROMO, q), q + n * 2.2f, q - n * 2.2f, 0.9f * u)
        }
        if (p.tinta) for (sg in listOf(-1f, 1f)) drawLine(p.linea((a + z) / 2f), a + n * sg * 1.9f, z + n * sg * 1.9f, 0.7f * u)
    }

    /** La lata de café sin marca, con los pinceles y las tijeras metidas de punta. */
    private fun DrawScope.lata(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia) {
        val u = s.U
        val r = s.lata
        val lw = r.width; val lh = r.height
        sombraEnPared(p, caja(Rect(r.left, r.top - s.d(22f), r.right, r.bottom)), r.center, 0.13f, 0.8f)
        contacto(p, Offset(r.center.x, r.bottom), lw * 1.4f, s.d(5f), 0.35f)
        // Los pinceles, detrás del borde.
        val mangos = listOf(Triple(-0.28f, -13f, M.ROJO), Triple(-0.06f, -4f, M.PINO), Triple(0.26f, 10f, M.AZUL))
        mangos.forEachIndexed { k, (fx, g, m) ->
            val b = Offset(r.center.x + lw * fx, r.top + s.d(2f))
            val largo = s.d(30f + 10f * azar(150, k))
            rotate(g, b) {
                val mango = Rect(b.x - s.d(1.7f), b.y - largo, b.x + s.d(1.7f), b.y)
                pieza(p, redondeado(mango, s.d(1.5f)), m, mango, REDONDO)
                val vir = Rect(mango.left - s.d(0.2f), mango.top - s.d(4.5f), mango.right + s.d(0.2f), mango.top)
                pieza(p, caja(vir), M.CROMO, vir, REDONDO)
                drawPath(poligono(vir.left, vir.top, vir.right, vir.top, b.x + s.d(0.6f), vir.top - s.d(6f), b.x - s.d(0.6f), vir.top - s.d(6f)),
                    if (k == 0) p.c(M.TINTA, b) else p.c(M.BRAMANTE, b))
            }
        }
        // Las tijeras, de punta: los dos ojos arriba y el tornillo.
        val tj = Offset(r.center.x + lw * 0.05f, r.top - s.d(10f))
        val ojo = p.c(M.NARANJA, tj)
        rotate(8f, tj) {
            drawLine(p.c(M.CROMO, tj), tj, Offset(tj.x - s.d(2f), r.top + s.d(2f)), s.d(1.8f))
            drawLine(p.c(M.CROMO, tj), tj, Offset(tj.x + s.d(2f), r.top + s.d(2f)), s.d(1.8f))
            drawOval(ojo, Offset(tj.x - s.d(9f), tj.y - s.d(10f)), Size(s.d(8f), s.d(10f)), style = Stroke(s.d(2.2f)))
            drawOval(ojo, Offset(tj.x + s.d(1f), tj.y - s.d(11f)), Size(s.d(8f), s.d(10f)), style = Stroke(s.d(2.2f)))
            drawCircle(p.c(M.CROMO, tj), s.d(1.3f), tj)
            if (p.tinta) {
                drawOval(p.linea(tj), Offset(tj.x - s.d(9f), tj.y - s.d(10f)), Size(s.d(8f), s.d(10f)), style = Stroke(0.6f * u))
                drawOval(p.linea(tj), Offset(tj.x + s.d(1f), tj.y - s.d(11f)), Size(s.d(8f), s.d(10f)), style = Stroke(0.6f * u))
            }
        }
        // El cilindro y la etiqueta sin marca: dos franjas y un disco.
        val cuerpo = redondeado(r, s.d(2f))
        pieza(p, cuerpo, M.CROMO, r, REDONDO, 1.2f)
        val et = Rect(r.left, r.top + lh * 0.2f, r.right, r.top + lh * 0.8f)
        pieza(p, caja(et), M.ROJO, et, REDONDO)
        val fr = Rect(et.left, et.top + et.height * 0.64f, et.right, et.top + et.height * 0.8f)
        drawRect(p.c(M.MARFIL, fr.center), fr.topLeft, fr.size)
        drawCircle(p.c(M.MARFIL, et.center), et.height * 0.19f, Offset(et.center.x - lw * 0.08f, et.top + et.height * 0.33f))
        drawCircle(p.c(M.ROJO, et.center), et.height * 0.09f, Offset(et.center.x - lw * 0.08f, et.top + et.height * 0.33f))
        for (fy in listOf(0.08f, 0.92f)) {
            drawLine(p.s(0.3f, p.frio(r.center)), Offset(r.left, r.top + lh * fy), Offset(r.right, r.top + lh * fy), 1f * u)
            drawLine(p.b(0.4f, r.center), Offset(r.left, r.top + lh * fy + 1f * u), Offset(r.right, r.top + lh * fy + 1f * u), 0.7f * u)
        }
        if (p.o && !p.tinta) {
            // De noche, la lámpara la tiene encima, un poco a la derecha: el flanco que se ve (el periódico tapa el resto) se
            // enciende hacia ese lado y más arriba que abajo; el lado de la izquierda queda en su sombra.
            val x1 = minOf(r.right, s.plana.left)
            val luz = listOf(Color.Transparent, P.LAMPARA.copy(alpha = 0.32f), P.LAMPARA_LUZ.copy(alpha = 0.5f))
            clipPath(cuerpo) {
                drawRect(Brush.horizontalGradient(luz, r.left + lw * 0.12f, x1), r.topLeft, r.size)
                drawRect(Brush.verticalGradient(listOf(P.LAMPARA.copy(alpha = 0.28f), Color.Transparent), r.top, r.bottom), r.topLeft, r.size)
            }
        }
        drawOval(p.c(M.HUECO, r.center), Offset(r.left + 1f * u, r.top - s.d(1.5f)), Size(lw - 2f * u, s.d(3f)))
        drawOval(p.c(M.CROMO, r.center), Offset(r.left, r.top - s.d(1.8f)), Size(lw, s.d(3.6f)), style = Stroke(1.2f * u))
        // El borde de arriba, debajo de la bombilla, brilla con ella.
        if (p.o && !p.tinta) drawOval(P.LAMPARA.copy(alpha = 0.7f), Offset(r.left, r.top - s.d(1.8f)), Size(lw, s.d(3.6f)), style = Stroke(0.9f * u))
    }

    /** El frasco de cola, con la cola ámbar adentro y el pincel apoyado en el borde. */
    private fun DrawScope.frasco(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia) {
        val u = s.U
        val r = s.frasco
        contacto(p, Offset(r.center.x, r.bottom), r.width * 1.5f, s.d(4f), 0.35f)
        // El pincel, detrás del borde, ladeado hacia la izquierda.
        val pb = Offset(r.center.x + s.d(2f), r.top + s.d(4f))
        rotate(-24f, pb) {
            val mango = Rect(pb.x - s.d(1.4f), pb.y - s.d(24f), pb.x + s.d(1.4f), pb.y)
            pieza(p, redondeado(mango, s.d(1.2f)), M.PINO, mango, REDONDO)
        }
        val vidrio = redondeado(r, s.d(3f))
        drawPath(vidrio, mezclaPsi(p.c(M.PARED, r.center), p.c(M.CROMO, r.center), 0.45f))
        val cola = Rect(r.left, r.top + r.height * 0.3f, r.right, r.bottom)
        clipPath(vidrio) {
            pieza(p, caja(cola), M.COLA, cola, REDONDO)
            drawLine(p.b(0.6f, r.center), Offset(cola.left, cola.top + 0.5f * u), Offset(cola.right, cola.top + 0.5f * u), 0.8f * u)
        }
        drawLine(Color.White.copy(alpha = if (p.o && !p.tinta) 0.18f else 0.45f), Offset(r.left + s.d(3f), r.top + s.d(3f)), Offset(r.left + s.d(3f), r.bottom - s.d(3f)), s.d(1.4f), StrokeCap.Round)
        val boca = Rect(r.left - s.d(0.8f), r.top - s.d(1.6f), r.right + s.d(0.8f), r.top + s.d(2f))
        pieza(p, redondeado(boca, s.d(1f)), M.CROMO, boca, PLANO)
        drawPath(vidrio, (if (p.tinta) p.linea(r.center) else p.s(0.3f, p.frio(r.center))), style = Stroke(0.8f * u))
    }
}
