package io.github.ruddy2003.vestigium.ui.biblioteca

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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaPirata as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.contornoIrregular
import io.github.ruddy2003.vestigium.ui.ideario.mancha
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Los caminos de la bitácora, armados una vez por tamaño y grueso: la tapa de lona de delante, el canto de arriba de las dos
 * tapas, la cabeza del bloque con las rayas de las hojas, los papeles y la carta doblada que asoman, el lomo redondo de badana
 * con sus nervios, la badana que vuelve sobre la tapa y las puntas, la costura de velero, la etiqueta cosida, las dos vueltas del
 * cabo con su nudo y sus chicotes, y la silueta entera (para su sombra). [g] es el grueso del bloque; [n], cuántas rayas de hojas
 * lleva; [sueltas], cuántos papeles asoman.
 */
private class FormasBitacoraPirata(s: SitioLibretaPirata, val g: Float, val n: Int, val sueltas: Int) {
    val t = s.tapa
    val U = s.U
    private val sesgo = s.sesgo
    private val dir = s.dir
    /** El grueso de cada tapa (cartón forrado de lona), lo hondo del libro entero y lo que las tapas vuelan sobre el bloque. */
    val tabla = 1.8f * U
    val d0 = tabla + g
    val hondo = d0 + tabla
    val ceja = 1.8f * U
    val cy = ceja / t.height
    val fr = 1f - ceja / t.width

    /** Un punto de la tapa de delante ([fx], [fy] de 0 a 1) llevado [d] hacia atrás. */
    fun p(fx: Float, fy: Float, d: Float = 0f): Offset {
        val ins = sesgo * (1f - fy)
        return Offset(t.left + ins + (t.width - 2f * ins) * fx + dir.x * d, t.top + t.height * fy + dir.y * d)
    }

    /** Lo que el lomo redondo sale hacia la izquierda en su parte más honda. */
    private val bombeo = 0.3f * hondo + 1.5f * U

    /** Un punto del lomo: a la altura [fy] y a [k] de su redondez (0, el canto de la tapa de delante; 1, el de la de atrás). */
    fun lomo(fy: Float, k: Float): Offset {
        val a = p(0f, fy); val b = p(0f, fy, hondo)
        val m = (a + b) / 2f - Offset(bombeo, 0f)
        val u = 1f - k
        return a * (u * u) + m * (2f * u * k) + b * (k * k)
    }

    val cara: Path
    val cantoDelante: Path
    val cantoAtras: Path
    val cabeza: Path
    val rayas = Path()
    val lomoForma: Path
    val nervios = Path(); val nerviosLuz = Path()
    val badana: Path
    val puntas = Path()
    val costura = Path()
    val trama = Path()
    val silueta: Path
    val etiqueta: Rect
    val etiquetaForma: Path
    val puntadas = Path()
    /** Las dos vueltas del cabo: por la tapa y por el lomo; el nudo, los chicotes y el cabo suelto (al abrir). */
    val vueltas = Path()
    val vueltasLomo = Path()
    val nudo: Offset
    val chicotes = Path()
    val suelto = Path()
    /** Los papeles que asoman de la cabeza, cada uno con su color; la carta doblada es el primero si hay. */
    val asoman = ArrayList<Path>(3)
    val asomanColor = ArrayList<Color>(3)
    val pliegue = Path()
    /** La primera hoja (se ve al abrir). */
    val hoja: Rect
    /** Los granos de sal, abajo a la izquierda, más juntos en el centro de la mancha. */
    val granosSal = Path()

    init {
        cara = borde(listOf(p(0f, 0f), p(1f, 0f), p(1f, 1f), p(0f, 1f)))
        cantoDelante = poligonoLibretaPirata(p(0f, 0f), p(1f, 0f), p(1f, 0f, tabla), p(0f, 0f, tabla))
        cantoAtras = poligonoLibretaPirata(p(0f, 0f, d0), p(1f, 0f, d0), p(1f, 0f, hondo), p(0f, 0f, hondo))
        cabeza = poligonoLibretaPirata(p(0.01f, cy, tabla), p(fr, cy, tabla), p(fr, cy, d0), p(0.01f, cy, d0))
        for (j in 1..n) {
            val d = tabla + g * j / (n + 1f)
            val a0 = p(0.02f + 0.02f * azar(7201, j), cy, d); val a1 = p(fr - 0.012f * azar(7202, j), cy, d)
            rayas.moveTo(a0.x, a0.y); rayas.lineTo(a1.x, a1.y)
        }
        // El lomo redondo: entre el canto de la tapa de delante y el de la de atrás, abombado hacia la izquierda.
        lomoForma = Path().apply {
            val a = p(0f, 0f); moveTo(a.x, a.y)
            for (i in 1..8) { val q = lomo(0f, i / 8f); lineTo(q.x, q.y) }
            for (i in 8 downTo 0) { val q = lomo(1f, i / 8f); lineTo(q.x, q.y) }
            close()
        }
        NERVIOS.forEach { fy ->
            for (i in 0..8) {
                val q = lomo(fy, i / 8f); val ql = lomo(fy - 0.012f, i / 8f)
                if (i == 0) { nervios.moveTo(q.x, q.y); nerviosLuz.moveTo(ql.x, ql.y) } else { nervios.lineTo(q.x, q.y); nerviosLuz.lineTo(ql.x, ql.y) }
            }
        }
        // La badana que vuelve del lomo sobre la tapa (un dedo de ancho) y las dos puntas del lado de las hojas.
        badana = poligonoLibretaPirata(p(0f, 0f), p(0.1f, 0f), p(0.1f, 1f), p(0f, 1f))
        puntas.addPath(poligonoLibretaPirata(p(0.83f, 0f), p(1f, 0f), p(1f, 0.135f)))
        puntas.addPath(poligonoLibretaPirata(p(0.83f, 1f), p(1f, 1f), p(1f, 0.865f)))
        // La costura de velero: puntadas al sesgo a lo largo de los bordes de arriba, de las hojas y de abajo.
        val m = 3.6f * U
        val esquinas = listOf(p(0.1f, 0f) + Offset(m, m), p(1f, 0f) + Offset(-m, m), p(1f, 1f) + Offset(-m, -m), p(0.1f, 1f) + Offset(m, -m))
        for (i in 0 until 3) {
            val a = esquinas[i]; val b = esquinas[i + 1]
            val largo = (b - a).getDistance()
            val k = (largo / (3.1f * U)).toInt()
            val u = (b - a) / largo
            val nrm = Offset(-u.y, u.x)
            for (j in 0..k) {
                val c = a + u * (largo * j / k)
                val q0 = c - u * (0.7f * U) - nrm * (0.8f * U); val q1 = c + u * (0.7f * U) + nrm * (0.8f * U)
                costura.moveTo(q0.x, q0.y); costura.lineTo(q1.x, q1.y)
            }
        }
        // La trama de la lona, fina.
        var y = t.top + 1f * U
        while (y < t.bottom) { trama.moveTo(t.left, y); trama.lineTo(t.right, y); y += 1.7f * U }
        var x = t.left + 0.8f * U
        while (x < t.right) { trama.moveTo(x, t.top); trama.lineTo(x, t.bottom); x += 1.7f * U }
        silueta = Path().apply {
            val a = lomo(0f, 0.5f); moveTo(a.x, a.y)
            listOf(p(0f, 0f, hondo), p(1f, 0f, hondo), p(1f, 0f), p(1f, 1f), p(0f, 1f), lomo(1f, 0.5f)).forEach { lineTo(it.x, it.y) }
            close()
        }
        // La etiqueta de pergamino, cosida con puntadas derechas en sus cuatro lados.
        val e0 = p(0.2f, 0.1f); val e1 = p(0.9f, 0.46f)
        etiqueta = Rect(e0.x, e0.y, e1.x, e1.y)
        etiquetaForma = contornoIrregular(etiqueta, 7203, 36, 0.01f)
        val r = etiqueta.deflate(1.6f * U)
        var px = r.left + 3f * U
        while (px < r.right - 2f * U) {
            puntadas.moveTo(px, r.top - 0.9f * U); puntadas.lineTo(px, r.top + 0.9f * U)
            puntadas.moveTo(px, r.bottom - 0.9f * U); puntadas.lineTo(px, r.bottom + 0.9f * U)
            px += 4.2f * U
        }
        var py = r.top + 3f * U
        while (py < r.bottom - 2f * U) {
            puntadas.moveTo(r.left - 0.9f * U, py); puntadas.lineTo(r.left + 0.9f * U, py)
            puntadas.moveTo(r.right - 0.9f * U, py); puntadas.lineTo(r.right + 0.9f * U, py)
            py += 4.2f * U
        }
        // Las dos vueltas del cabo, paralelas: por la tapa (hasta pasar el canto de las hojas) y por el lomo.
        VUELTAS.forEach { fy ->
            val a = p(0f, fy); val b = p(1f, fy) + Offset(1.6f * U, 0f)
            vueltas.moveTo(a.x, a.y); vueltas.lineTo(b.x, b.y)
            for (i in 0..8) { val q = lomo(fy, i / 8f); if (i == 0) vueltasLomo.moveTo(q.x, q.y) else vueltasLomo.lineTo(q.x, q.y) }
        }
        nudo = p(0.85f, (VUELTAS[0] + VUELTAS[1]) / 2f)
        chicotes.moveTo(nudo.x - 1f * U, nudo.y + 2f * U)
        chicotes.cubicTo(nudo.x - 4f * U, nudo.y + 10f * U, nudo.x + 1f * U, nudo.y + 16f * U, nudo.x - 3f * U, nudo.y + 26f * U)
        chicotes.moveTo(nudo.x + 2f * U, nudo.y + 2f * U)
        chicotes.cubicTo(nudo.x + 5f * U, nudo.y + 9f * U, nudo.x + 3f * U, nudo.y + 15f * U, nudo.x + 7f * U, nudo.y + 21f * U)
        // El cabo desatado: cae por delante, sobre la tapa del cofre, y cuelga por su canto.
        val pie = s.tapaFrente
        suelto.moveTo(t.left + 6f * U, pie - 1.5f * U)
        suelto.cubicTo(t.left + 30f * U, pie + 1f * U, t.center.x, pie - 1f * U, t.right - 8f * U, pie - 0.5f * U)
        suelto.cubicTo(t.right + 2f * U, pie, t.right + 4f * U, pie + 6f * U, t.right - 2f * U, pie + 16f * U)
        // Los papeles que asoman: la carta doblada (verde gris) y hojas de papel.
        for (k in 0 until sueltas) {
            val fx0 = 0.16f + 0.27f * k + 0.05f * azar(7204, k)
            val fx1 = fx0 + 0.15f + 0.08f * azar(7205, k)
            val d = tabla + g * (0.35f + 0.4f * azar(7206, k))
            val alto = (4f + 4.5f * azar(7207, k)) * U
            val giro = (azar(7208, k) - 0.5f) * 3f * U
            val b0 = p(fx0, cy, d); val b1 = p(minOf(fx1, fr - 0.04f), cy, d)
            asoman.add(poligonoLibretaPirata(b0 + Offset(0f, 1f * U), b0 + Offset(giro, -alto), b1 + Offset(giro, -alto + 1.2f * U), b1 + Offset(0f, 1f * U)))
            asomanColor.add(if (k == 0) P.CARTA else P.HOJA)
            if (k == 0) {
                val mx = (b0.x + b1.x) / 2f + giro * 0.5f
                pliegue.moveTo(mx, b0.y - alto + 0.6f * U); pliegue.lineTo(mx - giro * 0.5f, b0.y + 0.6f * U)
            }
        }
        val r0 = p(0.015f, cy, tabla); val r1 = p(fr, 1f - cy, tabla)
        hoja = Rect(r0.x, r0.y, r1.x, r1.y)
        val sal = p(0.33f, 0.88f)
        for (k in 0 until 26) {
            val r = 22f * U * azar(7215, k) * azar(7216, k)
            val ang = 6.283f * azar(7217, k)
            val q = sal + Offset(kotlin.math.cos(ang) * r * 1.3f, kotlin.math.sin(ang) * r * 0.7f)
            granosSal.moveTo(q.x, q.y); granosSal.lineTo(q.x + 0.3f * U, q.y + 0.2f * U)
        }
    }

    /** El borde de la tapa: la lona sobre el cartón, con las esquinas romas y un poco de ondulación de lo cosido a mano. */
    private fun borde(e: List<Offset>): Path = Path().apply {
        val pasos = 6
        for (i in 0 until 4) {
            val a = e[i]; val b = e[(i + 1) % 4]
            val dx = b.x - a.x; val dy = b.y - a.y
            val largo = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
            val nx = -dy / largo; val ny = dx / largo
            val rom = 1.4f * U / largo
            for (k in 0..pasos) {
                val f = rom + (1f - 2f * rom) * k / pasos
                val o = if (k == 0 || k == pasos) 0f else (azar(7210 + i, k) - 0.5f) * 0.5f * U
                val q = Offset(a.x + dx * f + nx * o, a.y + dy * f + ny * o)
                if (i == 0 && k == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y)
            }
            val sig = e[(i + 2) % 4]
            val f2 = 1.4f * U / sqrt((sig.x - b.x) * (sig.x - b.x) + (sig.y - b.y) * (sig.y - b.y)).coerceAtLeast(1f)
            quadraticTo(b.x, b.y, b.x + (sig.x - b.x) * f2, b.y + (sig.y - b.y) * f2)
        }
        close()
    }

    companion object {
        val NERVIOS = floatArrayOf(0.16f, 0.36f, 0.56f, 0.86f)
        val VUELTAS = floatArrayOf(0.665f, 0.725f)
    }
}

/**
 * La «Bitácora de a bordo» de Pirata, de pie en la tapa del cofre y recostada en el forro (ver [MuebleLibretaPirata]). Al abrirse
 * ([EstadoLibreta.abierto]): primero se desata el cabo, que cae por delante del cofre; luego gira la tapa sobre el lomo y aparece
 * la primera hoja, con la tabla de la singladura trazada a pulso.
 */
internal object BitacoraLibretaPirata {
    private var formas: FormasBitacoraPirata? = null

    /** Las paradas del degradado de la tapa y el plano de cada una, de día y de noche. */
    private val PARADAS = floatArrayOf(0f, 0.3f, 0.55f, 0.8f, 1f)
    private val FD = floatArrayOf(0.35f, 0.2f, 0f, -0.15f, -0.3f)
    private val FN = floatArrayOf(-0.6f, -0.35f, 0f, 0.35f, 0.6f)

    private fun formas(s: SitioLibretaPirata, hojas: Int): FormasBitacoraPirata {
        val g = (5f + 14f * sqrt(hojas.coerceIn(0, 300) / 300f)) * s.U
        val n = (3 + hojas / 12).coerceAtMost(18)
        val sueltas = when { hojas <= 0 -> 0; hojas < 20 -> 1; hojas < 90 -> 2; else -> 3 }
        return formas?.takeIf { it.t == s.tapa && it.U == s.U && it.g == g && it.n == n && it.sueltas == sueltas }
            ?: FormasBitacoraPirata(s, g, n, sueltas).also { formas = it }
    }

    fun DrawScope.bitacora(e: EstadoLibreta, s: SitioLibretaPirata, a: AireLibretaPirata, medidor: TextMeasurer) {
        val f = formas(s, e.hojas)
        val ab = e.abierto.coerceIn(0f, 1f)
        // Primero se desata el cabo (hasta 0.3); después gira la tapa.
        val fl = (ab / 0.3f).coerceIn(0f, 1f)
        val fc = ((ab - 0.3f) / 0.7f).coerceIn(0f, 1f)
        sombra(s, a, f)
        atras(s, a, f)
        cabeza(s, a, f)
        lomo(s, a, f, fl < 0.02f)
        if (fc > 0.01f) with(HojaLibretaPirata) { primeraHoja(s, a, f.hoja) }
        val sx = 1f - 0.94f * fc
        val eje = f.p(0f, 0.5f)
        scale(sx, 1f, eje) {
            tapa(s, a, f)
            etiqueta(e, s, a, f, medidor)
            if (fl < 0.02f) caboAtado(s, a, f)
        }
        if (fc > 0.01f) {
            val x = eje.x + (f.p(1f, 0.5f).x - eje.x) * sx
            drawRect(Brush.horizontalGradient(listOf(a.sombra(0.45f * fc), Color.Transparent), x, x + 14f * s.U), Offset(x, f.t.top), Size(14f * s.U, f.t.height))
        }
        if (fl >= 0.02f) with(PiezasLibretaPirata) { cabo(s, a, f.suelto, f.p(0.5f, 1f), 2.8f, Offset(0.6f, 1.2f) * s.U) }
    }

    /**
     * La sombra de la bitácora: de día cae a la derecha y abajo, cerca, en el forro y en la tapa del cofre; de noche el farol (a la
     * derecha, más abajo que la cabeza) la tira grande y blanda a la izquierda, del azul negro de la bodega.
     */
    private fun DrawScope.sombra(s: SitioLibretaPirata, a: AireLibretaPirata, f: FormasBitacoraPirata) {
        val U = s.U
        clipRect(0f, 0f, s.w, s.tapaFrente) {
            if (a.oscuro) {
                // La sombra crece desde la llama: más grande y más blanda cuanto más lejos cae en el forro.
                for (k in 6 downTo 1) scale(1f + 0.045f * k, 1f + 0.045f * k, s.llama) { drawPath(f.silueta, P.NOCHE.copy(alpha = 0.085f)) }
            } else {
                for (k in 6 downTo 1) translate(1.9f * U * k, 1.05f * U * k) { drawPath(f.silueta, a.sombra(0.065f)) }
            }
        }
        // El contacto con la tapa del cofre.
        drawLine(a.sombra(0.6f), f.p(0f, 1f) + Offset(-1f * U, 0.4f * U), f.p(1f, 1f) + Offset(1f * U, 0.4f * U), 1.6f * U)
        drawLine(a.sombra(0.5f), f.lomo(1f, 0f), f.lomo(1f, 1f), 1.4f * U)
    }

    /** El canto de arriba de las tapas: el de atrás asoma detrás de la cabeza; el de delante, delgado, con su filo de luz. */
    private fun DrawScope.atras(s: SitioLibretaPirata, a: AireLibretaPirata, f: FormasBitacoraPirata) {
        val ar = f.p(0.5f, 0f, f.hondo)
        drawPath(f.cantoAtras, s.en2(a, P.VELA, ar, 0.6f, 0.2f, 0.9f, 1.1f))
        drawPath(f.cantoAtras, a.sombra(0.35f), style = Stroke(0.5f * s.U))
    }

    /**
     * La cabeza del bloque: el canto de las hojas (mira arriba: de día a la luz; de noche, la luna a la izquierda y el farol a la
     * derecha), las rayas de las hojas, la sombra de la ceja de la tapa, y los papeles que asoman, cada uno con su sombra.
     */
    private fun DrawScope.cabeza(s: SitioLibretaPirata, a: AireLibretaPirata, f: FormasBitacoraPirata) {
        val U = s.U
        val i0 = f.p(0.05f, f.cy, f.tabla); val i1 = f.p(f.fr, f.cy, f.d0)
        drawPath(f.cabeza, Brush.linearGradient(listOf(s.en2(a, P.HOJA, i0, 0.5f, 0.1f, 0.5f, 1.2f), s.en2(a, P.HOJA, i1, 0.2f, 0.4f, 1.1f, 0.4f)), i0, i1))
        val c = f.p(0.5f, f.cy, f.tabla + f.g / 2f)
        drawPath(f.rayas, s.en(a, P.HOJA_OSC, c, -0.2f).copy(alpha = 0.85f), style = Stroke(0.5f * U))
        drawPath(f.cabeza, a.sombra(0.25f), style = Stroke(0.5f * U))
        drawLine(a.sombra(0.4f), f.p(0.01f, f.cy, f.tabla), f.p(f.fr, f.cy, f.tabla), 1.2f * U)
        f.asoman.forEachIndexed { k, h ->
            translate(if (a.oscuro) -1.8f * U else 1.2f * U, 0.8f * U) { drawPath(h, a.sombra(0.3f)) }
            val col = f.asomanColor[k]
            drawPath(h, s.en2(a, col, c, 0.3f, 0.15f, 1f, 0.9f))
            if (k == 0) {
                drawPath(f.pliegue, a.sombra(0.35f), style = Stroke(0.5f * U))
                // Un trozo de costa inventada y un rumbo, a la tinta.
                val b = h.getBounds()
                val costa = Path().apply {
                    moveTo(b.left + b.width * 0.08f, b.bottom - b.height * 0.2f)
                    quadraticTo(b.left + b.width * 0.25f, b.top + b.height * 0.25f, b.left + b.width * 0.42f, b.top + b.height * 0.45f)
                    quadraticTo(b.left + b.width * 0.55f, b.top + b.height * 0.7f, b.left + b.width * 0.68f, b.top + b.height * 0.35f)
                }
                drawPath(costa, s.en(a, P.TINTA, b.center, 0f).copy(alpha = 0.45f), style = Stroke(0.5f * U))
                drawLine(s.en(a, P.LACRE, b.center, 0f).copy(alpha = 0.4f), Offset(b.left + b.width * 0.55f, b.bottom - 1f * U), Offset(b.right - b.width * 0.08f, b.top + b.height * 0.3f), 0.4f * U)
            }
            drawPath(h, a.sombra(0.3f), style = Stroke(0.45f * U))
        }
    }

    /**
     * El lomo redondo de badana con sus nervios: de día, de cara a la escotilla; de noche, el filo frío de la luna. Las dos vueltas
     * del cabo pasan por él mientras está atado.
     */
    private fun DrawScope.lomo(s: SitioLibretaPirata, a: AireLibretaPirata, f: FormasBitacoraPirata, atado: Boolean) {
        val U = s.U
        val pm = f.p(0f, 0.45f)
        val izq = f.lomo(0.45f, 0.5f)
        val c = s.en2(a, P.BADANA, pm, 0.15f, -0.15f, 0.35f, 1f)
        val claro = if (a.oscuro) mezcla(c, P.LUNA, 0.2f * s.kLuna(pm) + 0.08f) else s.en(a, P.BADANA, pm, 0.8f)
        drawPath(f.lomoForma, Brush.horizontalGradient(listOf(claro, c, mezcla(c, if (a.oscuro) P.NOCHE else P.BADANA_OSC, 0.4f)), izq.x, pm.x))
        drawPath(f.lomoForma, Brush.verticalGradient(listOf(Color.Transparent, a.sombra(if (a.oscuro) 0.25f else 0.15f)), f.t.center.y, f.t.bottom))
        translate(0f, 1f * U) { drawPath(f.nervios, a.sombra(0.45f), style = Stroke(2.6f * U)) }
        drawPath(f.nervios, s.en2(a, P.BADANA, pm, 0.25f, 0f, 0.4f, 1f), style = Stroke(2.2f * U))
        drawPath(f.nerviosLuz, if (a.oscuro) P.LUNA.copy(alpha = 0.15f + 0.3f * s.kLuna(pm)) else P.SOL.copy(alpha = 0.45f), style = Stroke(0.6f * U))
        // El filo de la redondez, donde más luz agarra.
        val arriba = f.lomo(0f, 0.5f); val abajo = f.lomo(1f, 0.5f)
        drawLine(if (a.oscuro) P.LUNA.copy(alpha = 0.2f + 0.4f * s.kLuna(pm)) else P.SOL.copy(alpha = 0.4f), arriba + Offset(1f * U, 2f * U), abajo + Offset(1f * U, -3f * U), 1f * U)
        if (atado) with(PiezasLibretaPirata) { cabo(s, a, f.vueltasLomo, pm, 2.8f, Offset(0f, 1.2f) * U, 0.5f) }
        drawPath(f.lomoForma, a.sombra(0.35f), style = Stroke(0.5f * U))
    }

    /**
     * La tapa de lona curtida: el color con la luz del momento (de día, más clara arriba a la izquierda; de noche, del lomo hundido
     * a la derecha encendida por el farol), la trama, la pintura gastada en los bordes, la mancha de sal, la badana del lomo y de
     * las puntas, y la costura de velero.
     */
    private fun DrawScope.tapa(s: SitioLibretaPirata, a: AireLibretaPirata, f: FormasBitacoraPirata) {
        val U = s.U
        val ini = if (a.oscuro) f.p(-0.05f, 0.45f) else f.p(0f, 0f)
        val fin = if (a.oscuro) f.p(1.05f, 0.4f) else f.p(1f, 1f)
        drawPath(f.cara, Brush.linearGradient(*Array(5) { i ->
            val k = PARADAS[i]
            val q = Offset(ini.x + (fin.x - ini.x) * k, ini.y + (fin.y - ini.y) * k)
            k to s.en2(a, P.VELA, q, FD[i], FN[i], 1.3f, 0.8f)
        }, start = ini, end = fin))
        // De día lo de abajo queda más lejos de la escotilla; de noche, lo de arriba más lejos del farol (y bajo su sombrerete).
        if (a.oscuro) drawPath(f.cara, Brush.verticalGradient(listOf(a.sombra(0.3f), Color.Transparent), f.t.top, f.t.center.y))
        else drawPath(f.cara, Brush.verticalGradient(listOf(Color.Transparent, a.sombra(0.14f)), f.t.center.y, f.t.bottom))
        clipPath(f.cara) {
            drawPath(f.trama, (if (a.oscuro) P.NOCHE else P.VELA_OSC).copy(alpha = if (a.oscuro) 0.1f else 0.12f), style = Stroke(0.4f * U))
            // La pintura gastada: los bordes y las esquinas, donde asoma la lona más clara; y lo sobado de abajo.
            drawPath(f.cara, s.en(a, mezcla(P.VELA_LUZ, P.LONA_OSC, 0.35f), f.t.center, 0f).copy(alpha = if (a.oscuro) 0.25f else 0.35f), style = Stroke(4f * U))
            drawPath(f.cara, s.en(a, mezcla(P.VELA_LUZ, P.LONA_OSC, 0.5f), f.t.center, 0f).copy(alpha = if (a.oscuro) 0.2f else 0.3f), style = Stroke(1.4f * U))
            for (k in 0 until 6) {
                val q = f.p(0.15f + 0.75f * azar(7220, k), 0.08f + 0.85f * azar(7221, k))
                mancha(q, (5f + 8f * azar(7222, k)) * U, s.en(a, if (k % 2 == 0) P.VELA_LUZ else P.VELA_OSC, q, 0f).copy(alpha = 0.25f))
            }
            // La mancha de sal: cercos blanquecinos de agua de mar que se secó, abajo a la izquierda.
            val sal = f.p(0.33f, 0.88f)
            mancha(sal, 18f * U, (if (a.oscuro) mezcla(P.LONA, P.NOCHE, 0.5f) else P.LONA).copy(alpha = 0.22f))
            val salitre = if (a.oscuro) mezcla(P.LONA, P.NOCHE, 0.4f) else P.LONA
            mancha(sal + Offset(-12f * U, 4f * U), 12f * U, salitre.copy(alpha = 0.2f))
            mancha(sal + Offset(10f * U, -3f * U), 9f * U, salitre.copy(alpha = 0.16f))
            drawPath(f.granosSal, salitre.copy(alpha = 0.5f), style = Stroke(0.7f * U, cap = StrokeCap.Round))
        }
        // La badana del lomo sobre la tapa y las puntas: la piel parda con su filo.
        val pb = f.p(0.05f, 0.5f)
        drawPath(f.badana, Brush.horizontalGradient(listOf(s.en2(a, P.BADANA, pb, 0.3f, -0.3f, 0.5f, 0.9f), s.en2(a, P.BADANA, pb, 0.1f, -0.1f, 0.7f, 0.5f)), f.p(0f, 0.5f).x, f.p(0.1f, 0.5f).x))
        drawLine(a.sombra(0.5f), f.p(0.1f, 0f), f.p(0.1f, 1f), 0.9f * U)
        drawLine(a.brillo(0.3f, s.kFarol(pb), 0f), f.p(0.1f, 0f) + Offset(0.9f * U, 0f), f.p(0.1f, 1f) + Offset(0.9f * U, 0f), 0.5f * U)
        val pp = f.p(0.92f, 0.5f)
        drawPath(f.puntas, s.en2(a, P.BADANA, pp, 0f, 0.3f, 1.2f, 0.4f))
        drawPath(f.puntas, a.sombra(0.45f), style = Stroke(0.6f * U))
        // La costura de velero, con hilo encerado.
        drawPath(f.costura, s.en2(a, mezcla(P.CABO, P.LONA, 0.4f), f.t.center, 0.3f, 0.2f, 1.2f, 0.8f).copy(alpha = 0.85f), style = Stroke(0.6f * U, cap = StrokeCap.Round))
        // El filo de los bordes: de día, el de arriba; de noche, el de la derecha, de cara al farol.
        if (a.oscuro) {
            val de = f.p(1f, 0.5f)
            drawLine(P.FUEGO.copy(alpha = 0.5f * s.kFarol(de)), f.p(1f, 0.03f) - Offset(0.7f * U, 0f), f.p(1f, 0.97f) - Offset(0.7f * U, 0f), 1f * U)
        } else {
            drawLine(P.SOL.copy(alpha = 0.55f), f.p(0.02f, 0f) + Offset(0f, 0.6f * U), f.p(0.98f, 0f) + Offset(0f, 0.6f * U), 1f * U)
        }
        drawPath(f.cantoDelante, s.en2(a, P.VELA_LUZ, f.p(0.5f, 0f), 0.6f, 0.2f, 1f, 1f))
        drawPath(f.cara, a.sombra(0.4f), style = Stroke(0.55f * U))
    }

    /**
     * La etiqueta de pergamino cosida a la tapa: su sombra, el pergamino con sus bordes oscurecidos, el doble filete, el nombre
     * arriba (en dos renglones si es largo) y la cuenta abajo (cortada por « · »). De noche, el pergamino es lo más claro después
     * de la llama, para que la tinta dé más de 4.5 a 1.
     */
    private fun DrawScope.etiqueta(e: EstadoLibreta, s: SitioLibretaPirata, a: AireLibretaPirata, f: FormasBitacoraPirata, medidor: TextMeasurer) {
        val U = s.U
        val r = f.etiqueta
        translate(if (a.oscuro) -1.4f * U else 1.2f * U, 1.4f * U) { drawPath(f.etiquetaForma, a.sombra(0.35f)) }
        val k = s.kFarol(r.center)
        val fondo = if (a.oscuro) Brush.horizontalGradient(listOf(mezcla(a.luz(P.PERGAMINO, 0.3f, 0f, maxOf(0.85f, k), 0.05f), P.PERGAMINO, 0.3f),
            mezcla(a.luz(P.PERGAMINO, 0.3f, 0f, maxOf(0.97f, k), 0f), P.PERGAMINO, 0.4f)), r.left, r.right)
        else Brush.linearGradient(listOf(mezcla(P.PERGAMINO, P.SOL, 0.3f), P.PERGAMINO, mezcla(P.PERGAMINO, P.HOJA_OSC, 0.18f)), r.topLeft, r.bottomRight)
        drawPath(f.etiquetaForma, fondo)
        drawPath(f.etiquetaForma, mezcla(P.PERGAMINO, P.CUERNO_OSC, 0.5f).copy(alpha = 0.4f), style = Stroke(1.8f * U))
        drawPath(f.puntadas, mezcla(P.CABO_OSC, P.TINTA, 0.3f).copy(alpha = 0.75f), style = Stroke(0.6f * U, cap = StrokeCap.Round))
        val tinta = if (a.oscuro) mezcla(P.TINTA, P.NOCHE, 0.1f) else P.TINTA
        val roja = if (a.oscuro) mezcla(P.LACRE, P.NOCHE, 0.15f) else P.LACRE
        val m2 = r.deflate(4.2f * U)
        drawRect(roja.copy(alpha = 0.45f), m2.topLeft, m2.size, style = Stroke(0.45f * U))
        val linea = m2.top + m2.height * 0.6f
        drawLine(roja.copy(alpha = 0.5f), Offset(m2.left + 8f * U, linea), Offset(m2.right - 8f * U, linea), 0.5f * U)
        val (n1, n2) = partir(e.nombre)
        val cajaN = Rect(m2.left + 2f * U, m2.top + 1f * U, m2.right - 2f * U, linea - 0.5f * U)
        if (n2.isEmpty()) textoEn(medidor, n1, cajaN, P.LETRA, tinta, 15f, peso = FontWeight.Bold, minimo = 9f)
        else {
            val mitad = cajaN.top + cajaN.height * 0.5f
            textoEn(medidor, n1, Rect(cajaN.left, cajaN.top, cajaN.right, mitad + 0.6f * U), P.LETRA, tinta, 14f, peso = FontWeight.Bold, minimo = 9f)
            textoEn(medidor, n2, Rect(cajaN.left, mitad - 0.6f * U, cajaN.right, cajaN.bottom), P.LETRA, tinta, 14f, peso = FontWeight.Bold, minimo = 9f)
        }
        val partes = e.cuenta.split(" · ", limit = 2)
        val abajo = Rect(m2.left + 2f * U, linea + 0.6f * U, m2.right - 2f * U, m2.bottom - 0.4f * U)
        if (partes.size == 2) {
            val mitad = abajo.top + abajo.height * 0.5f
            textoEn(medidor, partes[0], Rect(abajo.left, abajo.top, abajo.right, mitad + 0.4f * U), P.LETRA, tinta, 9.5f, peso = FontWeight.SemiBold, minimo = 6.5f)
            textoEn(medidor, partes[1], Rect(abajo.left, mitad - 0.4f * U, abajo.right, abajo.bottom), P.LETRA, tinta, 9.5f, peso = FontWeight.SemiBold, minimo = 6.5f)
        } else textoEn(medidor, e.cuenta, abajo, P.LETRA, tinta, 9.5f, peso = FontWeight.SemiBold, minimo = 6.5f)
    }

    /** El nombre en dos renglones, cortado en el espacio más cercano a la mitad (o entero, si es una sola palabra o cabe corto). */
    private fun partir(t: String): Pair<String, String> {
        if (t.length <= 16) return t to ""
        val medio = t.length / 2
        var mejor = -1
        for (i in t.indices) if (t[i] == ' ' && (mejor < 0 || abs(i - medio) < abs(mejor - medio))) mejor = i
        return if (mejor <= 0) t to "" else t.substring(0, mejor) to t.substring(mejor + 1)
    }

    /** Las dos vueltas del cabo por la tapa, el nudo con su lacre y los chicotes que cuelgan. */
    private fun DrawScope.caboAtado(s: SitioLibretaPirata, a: AireLibretaPirata, f: FormasBitacoraPirata) {
        val U = s.U
        val o = f.nudo
        val sd = if (a.oscuro) Offset(-1.6f * U, 1f * U) else Offset(1f * U, 1.6f * U)
        with(PiezasLibretaPirata) {
            cabo(s, a, f.vueltas, o, 2.8f, sd)
            cabo(s, a, f.chicotes, o, 2.2f, sd)
        }
        // Las colas de los chicotes, deshilachadas.
        val c1 = Offset(o.x - 3f * U, o.y + 26f * U); val c2 = Offset(o.x + 7f * U, o.y + 21f * U)
        listOf(c1, c2).forEach { q ->
            for (j in 0 until 3) drawLine(s.en(a, P.CABO, q, 0.2f).copy(alpha = 0.8f), q, q + Offset((j - 1) * 1.2f * U, 3f * U), 0.5f * U)
        }
        // El nudo: un puño apretado de cabo, y encima el lacre liso, sin marca.
        drawOval(a.sombra(0.4f), Offset(o.x - 5f * U + sd.x, o.y - 4.2f * U + sd.y), Size(10f * U, 8.4f * U))
        drawOval(Brush.linearGradient(listOf(s.en2(a, P.CABO, o, 0.4f, 0.5f, 1.2f, 0.4f), s.en2(a, P.CABO_OSC, o, -0.2f, -0.1f, 1f, 0.4f)), o - Offset(5f * U, 4f * U), o + Offset(5f * U, 4f * U)),
            Offset(o.x - 5f * U, o.y - 4.2f * U), Size(10f * U, 8.4f * U))
        drawArc(s.en(a, P.CABO_OSC, o, -0.3f), 200f, 140f, false, Offset(o.x - 3.6f * U, o.y - 3f * U), Size(7.2f * U, 6f * U), style = Stroke(0.7f * U))
        drawArc(s.en(a, P.CABO_OSC, o, -0.3f), 20f, 140f, false, Offset(o.x - 3.6f * U, o.y - 3f * U), Size(7.2f * U, 6f * U), style = Stroke(0.7f * U))
        val l = o + Offset(0.6f * U, 0.4f * U)
        val lacre = contornoIrregular(Rect(l.x - 4.2f * U, l.y - 3.6f * U, l.x + 4.2f * U, l.y + 3.6f * U), 7230, 14, 0.12f)
        drawPath(lacre, Brush.radialGradient(listOf(s.en2(a, P.LACRE, l, 0.5f, 0.5f, 1.3f, 0.3f), s.en2(a, P.LACRE, l, -0.2f, -0.1f, 1f, 0.3f)), l - Offset(1f * U, 1.2f * U), 5f * U))
        drawCircle(a.brillo(if (a.oscuro) 0.6f else 0.55f, s.kFarol(l) + 0.2f, 0f), 0.9f * U, l + (if (a.oscuro) Offset(1.4f, -1f) else Offset(-1.4f, -1.2f)) * U)
        drawPath(lacre, a.sombra(0.35f), style = Stroke(0.4f * U))
    }
}

/**
 * La primera hoja de la bitácora, que se ve al girar la tapa: el papel con la sombra del lomo y la tabla de la singladura trazada
 * a pulso (el renglón de las cabezas de columna, las columnas y los renglones de cada hora), con trazos cortos donde irían las
 * cifras, sin letra.
 */
internal object HojaLibretaPirata {
    fun DrawScope.primeraHoja(s: SitioLibretaPirata, a: AireLibretaPirata, r: Rect) {
        val U = s.U
        drawRect(s.pincel(a, P.HOJA, r, 0.3f), r.topLeft, r.size)
        drawRect(Brush.horizontalGradient(listOf(a.sombra(0.35f), Color.Transparent), r.left, r.left + 12f * U), r.topLeft, Size(12f * U, r.height))
        val c = r.center
        val tinta = s.en(a, P.TINTA, c, 0f).copy(alpha = 0.55f)
        val roja = s.en(a, P.LACRE, c, 0f).copy(alpha = 0.6f)
        val m = Rect(r.left + 9f * U, r.top + 8f * U, r.right - 6f * U, r.bottom - 8f * U)
        val cabeza = m.top + 9f * U
        drawLine(roja, Offset(m.left, cabeza), Offset(m.right, cabeza), 0.7f * U)
        drawLine(roja, Offset(m.left, cabeza + 1.4f * U), Offset(m.right, cabeza + 1.4f * U), 0.4f * U)
        val cols = floatArrayOf(0.12f, 0.22f, 0.4f, 0.55f)
        val tabla = Path()
        cols.forEachIndexed { i, fx ->
            val x = m.left + m.width * fx
            tabla.moveTo(x + 0.3f * U * (i % 2), m.top + 2f * U); tabla.lineTo(x - 0.3f * U * (i % 2), m.bottom)
        }
        var y = cabeza + 6f * U; var j = 0
        while (y < m.bottom) {
            tabla.moveTo(m.left, y); tabla.lineTo(m.right, y + 0.3f * U * (j % 2))
            y += 5.5f * U; j++
        }
        drawPath(tabla, tinta, style = Stroke(0.45f * U))
        // Los trazos cortos de las cifras y de las novedades, a pulso.
        val trazos = Path()
        var fila = 0
        y = cabeza + 4.2f * U
        while (y < m.bottom - 2f * U && fila < 22) {
            for (i in 0 until cols.size) {
                val x0 = m.left + m.width * (if (i == 0) 0.02f else cols[i - 1]) + 1.6f * U
                if (azar(7240 + i, fila) < 0.75f) { trazos.moveTo(x0, y); trazos.lineTo(x0 + (2f + 3f * azar(7245, fila * 5 + i)) * U, y - 0.6f * U) }
            }
            if (azar(7250, fila) < 0.55f) {
                val x0 = m.left + m.width * cols[cols.size - 1] + 2f * U
                trazos.moveTo(x0, y); trazos.lineTo(x0 + (10f + 26f * azar(7251, fila)) * U, y - 0.4f * U)
            }
            y += 5.5f * U; fila++
        }
        drawPath(trazos, tinta, style = Stroke(0.6f * U, cap = StrokeCap.Round))
        for (i in 0..cols.size) {
            val x0 = m.left + m.width * (if (i == 0) 0.02f else cols[i - 1]) + 1.6f * U
            drawLine(tinta, Offset(x0, m.top + 4.5f * U), Offset(x0 + 5f * U, m.top + 4.2f * U), 0.7f * U, StrokeCap.Round)
        }
    }
}
