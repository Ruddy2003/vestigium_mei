package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaRenacimiento as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.contornoIrregular
import io.github.ruddy2003.vestigium.ui.ideario.mancha
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import kotlin.math.sqrt

/**
 * Los caminos del cuaderno de taller, armados una vez por tamaño y grueso: la tapa de vitela de delante (con sus bordes blandos
 * de vitela floja), el canto de la de atrás, la cabeza del bloque con las rayas de las hojas (de papel y de carta tinta azul,
 * ocre y rosa), las hojas sueltas que asoman, la vuelta de la vitela que envuelve el canto de delante, el lomo con los nervios
 * de piel, la solapa en punta, la correa, el botón de hueso y la silueta del cuaderno entero (para su sombra). [g] es el grueso
 * del bloque; [n], cuántas rayas de hojas lleva; [sueltas], cuántas hojas asoman de la cabeza.
 */
private class FormasCuadernoRenacimiento(s: SitioLibretaRenacimiento, val g: Float, val n: Int, val sueltas: Int) {
    val t = s.tapa
    val U = s.U
    private val sesgo = s.sesgo
    private val dir = s.dir
    /** El grueso de la vitela, lo hondo del cuaderno entero y lo que las tapas vuelan sobre el bloque. */
    val tabla = 1.1f * U
    val d0 = tabla + g
    val hondo = d0 + tabla
    val ceja = 1.8f * U
    val cy = ceja / t.height
    val fr = 1f - ceja / t.width
    /** Lo que la vuelta de la vitela sobresale del canto de la tapa de delante. */
    val vuelo = 1.2f * U

    /** Un punto de la tapa de delante ([fx], [fy] de 0 a 1) llevado [d] hacia atrás. */
    fun p(fx: Float, fy: Float, d: Float = 0f): Offset {
        val ins = sesgo * (1f - fy)
        return Offset(t.left + ins + (t.width - 2f * ins) * fx + dir.x * d, t.top + t.height * fy + dir.y * d)
    }

    val cara: Path
    val atrasArriba: Path
    val cabeza: Path
    val rayasPapel = Path(); val rayasAzul = Path(); val rayasOcre = Path(); val rayasRosa = Path()
    val vuelta: Path
    val lomoLado: Path
    val lomoIzq: Offset; val lomoIzqAbajo: Offset
    val nerviosLomo = Path(); val nerviosCara = Path(); val ranuras = Path()
    val silueta: Path
    /** La solapa: su punta (el vértice) y su forma sobre la tapa; la bisagra es el canto de delante. */
    val punta: Offset
    val solapa: Path
    val bisagra: Float
    /** El botón de hueso y la correa: la que va de la punta al botón, las vueltas cruzadas y la punta que cuelga. */
    val boton: Offset
    val correaIda: Path
    val correaVueltas: Path
    val correaCuelga: Path
    val correaSuelta: Path
    /** El cartellino pegado en la tapa. */
    val cartellino: Rect
    val cartellinoForma: Path
    /** Las hojas sueltas que asoman de la cabeza, cada una con su color. */
    val asoman = ArrayList<Path>(3)
    val asomanColor = ArrayList<Color>(3)
    /** La primera hoja (se ve al abrir). */
    val hoja: Rect

    init {
        cara = borde(listOf(p(0f, 0f), p(1f, 0f), p(1f, 1f), p(0f, 1f)), 6601, 0.45f * U)
        atrasArriba = poligonoLibretaRenacimiento(p(0f, 0f, d0).x, p(0f, 0f, d0).y, p(1f, 0f, d0).x, p(1f, 0f, d0).y,
            p(1f, 0f, hondo).x, p(1f, 0f, hondo).y, p(0f, 0f, hondo).x, p(0f, 0f, hondo).y)
        val h0 = p(0.02f, cy, tabla); val h1 = p(fr, cy, tabla); val h2 = p(fr, cy, d0); val h3 = p(0.02f, cy, d0)
        cabeza = poligonoLibretaRenacimiento(h0.x, h0.y, h1.x, h1.y, h2.x, h2.y, h3.x, h3.y)
        for (j in 1..n) {
            val d = tabla + g * j / (n + 1f)
            val a0 = p(0.03f + 0.02f * azar(6602, j), cy, d); val a1 = p(fr - 0.01f * azar(6603, j), cy, d)
            val r = azar(6604, j)
            val destino = when { r < 0.2f -> rayasAzul; r < 0.3f -> rayasOcre; r < 0.36f -> rayasRosa; else -> rayasPapel }
            destino.moveTo(a0.x, a0.y); destino.lineTo(a1.x, a1.y)
        }
        // La vuelta de la vitela de atrás, que envuelve el canto de delante (de ella sale la solapa).
        val v0 = p(1f, 0f) + Offset(vuelo, 0f); val v1 = p(1f, 1f) + Offset(vuelo, 0f)
        vuelta = poligonoLibretaRenacimiento(v0.x, v0.y, v1.x, v1.y, p(1f, 1f, hondo).x + vuelo, p(1f, 1f, hondo).y, p(1f, 0f, hondo).x + vuelo, p(1f, 0f, hondo).y)
        bisagra = v0.x
        // El lomo de vitela: la curva blanda que asoma a la izquierda, entre la tapa de delante y la de atrás.
        val tl0 = p(0f, 0f); val tlh = p(0f, 0f, hondo); val bl0 = p(0f, 1f)
        val c = Offset((tl0.x + tlh.x) / 2f - 0.9f * hondo, (tl0.y + tlh.y) / 2f - 0.15f * hondo)
        lomoIzq = tl0 * 0.4f + c * 0.46f + tlh * 0.14f
        lomoIzqAbajo = lomoIzq + (bl0 - tl0)
        lomoLado = Path().apply {
            moveTo(tl0.x, tl0.y); quadraticTo(c.x, c.y, tlh.x, tlh.y); lineTo(lomoIzq.x, lomoIzq.y)
            lineTo(lomoIzqAbajo.x, lomoIzqAbajo.y); lineTo(bl0.x, bl0.y); close()
        }
        // Los nervios de piel blanca: pasan por el lomo y entran en la tapa por dos ranuras, junto al cajo.
        val sale = lomoIzq - tl0
        NERVIOS.forEach { fy ->
            val a = p(0f, fy)
            nerviosLomo.moveTo(a.x + sale.x * 1.2f, a.y + sale.y * 1.2f); nerviosLomo.lineTo(a.x, a.y)
            val a1 = p(0.03f, fy); val b = p(0.085f, fy)
            nerviosCara.moveTo(a1.x, a1.y); nerviosCara.lineTo(b.x, b.y)
            ranuras.moveTo(a1.x, a1.y - 1.3f * U); ranuras.lineTo(a1.x, a1.y + 1.3f * U)
            ranuras.moveTo(b.x, b.y - 1.3f * U); ranuras.lineTo(b.x, b.y + 1.3f * U)
        }
        silueta = poligonoLibretaRenacimiento(lomoIzq.x, lomoIzq.y, tlh.x, tlh.y, p(1f, 0f, hondo).x + vuelo, p(1f, 0f, hondo).y,
            p(1f, 1f, hondo).x + vuelo, p(1f, 1f, hondo).y, v1.x, v1.y, bl0.x, bl0.y, lomoIzqAbajo.x, lomoIzqAbajo.y)
        // La solapa en punta: sale de la vuelta (a lo alto del canto) y dobla sobre la tapa; sus lados, un poco curvos.
        // Una lengüeta: ancha en la bisagra, que se angosta con lados curvos hasta la punta roma.
        punta = p(0.665f, 0.56f)
        val s0 = Offset(bisagra, p(1f, 0.15f).y); val s1 = Offset(bisagra, p(1f, 0.87f).y)
        val q0 = p(0.93f, 0.17f); val q1 = p(0.78f, 0.4f); val q2 = p(0.78f, 0.72f); val q3 = p(0.93f, 0.85f)
        solapa = Path().apply {
            moveTo(s0.x, s0.y)
            cubicTo(q0.x, q0.y, q1.x, q1.y, punta.x + 3f * U, punta.y - 3f * U)
            quadraticTo(punta.x - 1.2f * U, punta.y, punta.x + 3f * U, punta.y + 3f * U)
            cubicTo(q2.x, q2.y, q3.x, q3.y, s1.x, s1.y)
            close()
        }
        // El botón y la correa: de la punta al botón, dos vueltas en cruz, y la punta suelta que cuelga sobre la regla.
        boton = p(0.37f, 0.565f)
        correaIda = Path().apply { moveTo(punta.x + 0.5f * U, punta.y); quadraticTo((punta.x + boton.x) / 2f, punta.y + 1.4f * U, boton.x + 2.6f * U, boton.y + 0.3f * U) }
        correaVueltas = Path().apply {
            moveTo(boton.x - 3f * U, boton.y - 3.4f * U); lineTo(boton.x + 2.8f * U, boton.y + 2.2f * U)
            moveTo(boton.x - 3f * U, boton.y + 2.6f * U); lineTo(boton.x + 2.8f * U, boton.y - 2.8f * U)
        }
        // La punta de la correa: cuelga corta del botón, con el corte en sesgo.
        correaCuelga = Path().apply {
            moveTo(boton.x - 2.4f * U, boton.y + 2.4f * U)
            cubicTo(boton.x - 5.5f * U, boton.y + 8f * U, boton.x - 3f * U, boton.y + 14f * U, boton.x - 6f * U, boton.y + 21f * U)
        }
        // La correa suelta (al abrir): cuelga de la punta de la solapa.
        correaSuelta = Path().apply {
            moveTo(punta.x + 0.5f * U, punta.y)
            cubicTo(punta.x - 2f * U, punta.y + 10f * U, punta.x + 4f * U, punta.y + 22f * U, punta.x + 1f * U, punta.y + 34f * U)
        }
        // El cartellino: arriba, a la izquierda de la solapa.
        val c0 = p(0.075f, 0.075f); val c1 = p(0.69f, 0.43f)
        cartellino = Rect(c0.x, c0.y, c1.x, c1.y)
        cartellinoForma = contornoIrregular(cartellino, 6610, 34, 0.012f)
        // Las hojas sueltas que asoman de la cabeza.
        val colores = listOf(P.PAPEL, P.AZZURRA, P.OCRA)
        for (k in 0 until sueltas) {
            val fx0 = 0.14f + 0.27f * k + 0.06f * azar(6611, k)
            val fx1 = fx0 + 0.2f + 0.12f * azar(6612, k)
            val d = tabla + g * (0.25f + 0.5f * azar(6613, k))
            val alto = (5f + 6f * azar(6614, k)) * U
            val giro = (azar(6615, k) - 0.5f) * 3f * U
            val b0 = p(fx0, cy, d); val b1 = p(minOf(fx1, fr - 0.04f), cy, d)
            asoman.add(poligonoLibretaRenacimiento(b0.x, b0.y + 1f * U, b0.x + giro, b0.y - alto, b1.x + giro, b1.y - alto + 1.2f * U, b1.x, b1.y + 1f * U))
            asomanColor.add(colores[k % colores.size])
        }
        val r0 = p(0.015f, cy, tabla); val r1 = p(fr, 1f - cy, tabla)
        hoja = Rect(r0.x, r0.y, r1.x, r1.y)
    }

    /** El borde blando de la vitela floja: cada lado, en pasos, con un poco de ondulación, y las esquinas romas. */
    private fun borde(e: List<Offset>, semilla: Int, onda: Float): Path = Path().apply {
        val pasos = 7
        for (i in 0 until 4) {
            val a = e[i]; val b = e[(i + 1) % 4]
            val dx = b.x - a.x; val dy = b.y - a.y
            val largo = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
            val nx = -dy / largo; val ny = dx / largo
            val rom = 1.6f * U / largo
            for (k in 0..pasos) {
                val f = rom + (1f - 2f * rom) * k / pasos
                val o = if (k == 0 || k == pasos) 0f else (azar(semilla + i, k) - 0.5f) * 2f * onda
                val q = Offset(a.x + dx * f + nx * o, a.y + dy * f + ny * o)
                if (i == 0 && k == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y)
            }
            val c = b
            val sig = e[(i + 2) % 4]
            val f2 = 1.6f * U / sqrt((sig.x - c.x) * (sig.x - c.x) + (sig.y - c.y) * (sig.y - c.y)).coerceAtLeast(1f)
            quadraticTo(c.x, c.y, c.x + (sig.x - c.x) * f2, c.y + (sig.y - c.y) * f2)
        }
        close()
    }

    companion object {
        val NERVIOS = floatArrayOf(0.17f, 0.39f, 0.61f, 0.83f)
    }
}

/**
 * El «Cuaderno de taller» de Renacimiento, de pie en la regla del tablero y recostado en él, visto un poco desde la derecha y
 * desde arriba (ver [MuebleLibretaRenacimiento]). Al abrirse ([EstadoLibreta.abierto]): primero se levanta la solapa, que suelta
 * la correa; luego gira la tapa sobre el lomo y aparece la primera hoja, con su estudio de perspectiva.
 */
internal object CuadernoLibretaRenacimiento {
    private var formas: FormasCuadernoRenacimiento? = null

    /** Las paradas del degradado de la tapa y el plano de cada una, de día y de noche. */
    private val PARADAS = floatArrayOf(0f, 0.3f, 0.55f, 0.8f, 1f)
    private val FD = floatArrayOf(0.35f, 0.2f, 0f, -0.15f, -0.3f)
    private val FN = floatArrayOf(-0.6f, -0.38f, 0f, 0.35f, 0.55f)

    private fun formas(s: SitioLibretaRenacimiento, hojas: Int): FormasCuadernoRenacimiento {
        val g = (5f + 17f * sqrt(hojas.coerceIn(0, 240) / 240f)) * s.U
        val n = (3 + hojas / 10).coerceAtMost(20)
        val sueltas = when { hojas <= 0 -> 0; hojas < 20 -> 1; hojas < 80 -> 2; else -> 3 }
        return formas?.takeIf { it.t == s.tapa && it.U == s.U && it.g == g && it.n == n && it.sueltas == sueltas }
            ?: FormasCuadernoRenacimiento(s, g, n, sueltas).also { formas = it }
    }

    fun DrawScope.cuaderno(e: EstadoLibreta, s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento, medidor: TextMeasurer) {
        val f = formas(s, e.hojas)
        val ab = e.abierto.coerceIn(0f, 1f)
        // Primero se levanta la solapa (hasta 0.3); después gira la tapa.
        val fl = (ab / 0.3f).coerceIn(0f, 1f)
        val fc = ((ab - 0.3f) / 0.7f).coerceIn(0f, 1f)
        sombra(s, a, f)
        atras(s, a, f)
        cabeza(s, a, f)
        vuelta(s, a, f)
        lomo(s, a, f)
        if (fc > 0.01f) with(HojaLibretaRenacimiento) { primeraHoja(s, a, f.hoja) }
        val sx = 1f - 0.94f * fc
        val eje = f.p(0f, 0.5f)
        scale(sx, 1f, eje) {
            tapa(s, a, f)
            marcas(s, a, f)
            etiqueta(e, s, a, f, medidor)
            boton(s, a, f)
            if (fl < 0.02f) correaCerrada(s, a, f)
        }
        if (fc > 0.01f) {
            val x = eje.x + (f.p(1f, 0.5f).x - eje.x) * sx
            drawRect(Brush.horizontalGradient(listOf(a.sombra(0.45f * fc), Color.Transparent), x, x + 14f * s.U), Offset(x, f.t.top), Size(14f * s.U, f.t.height))
        }
        val sf = 1f - 0.9f * fl
        scale(sf, 1f, Offset(f.bisagra, f.punta.y)) {
            solapa(s, a, f, fl)
        }
    }

    /**
     * La sombra del cuaderno: de día, abajo a la derecha, cerca y honda en el tablero; de noche, la vela (a la derecha y a media
     * altura) la tira a la izquierda, grande y blanda, sobre el tablero y la regla.
     */
    private fun DrawScope.sombra(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento, f: FormasCuadernoRenacimiento) {
        val U = s.U
        clipRect(0f, 0f, s.w, s.reglaArriba + 2f * U) {
            if (a.oscuro) {
                // La vela, a la derecha y a media altura, la tira a la izquierda: honda junto al lomo y blanda lejos.
                val l = f.lomoIzq.x
                drawRect(Brush.horizontalGradient(listOf(Color.Transparent, P.FRIA.copy(alpha = 0.3f), P.FRIA.copy(alpha = 0.55f)), l - 34f * U, l + 2f * U),
                    Offset(l - 34f * U, f.t.top - 6f * U), Size(36f * U, f.t.height + 8f * U))
                translate(-2.5f * U, 0f) { drawPath(f.silueta, P.FRIA.copy(alpha = 0.35f)) }
            } else {
                translate(6f * U, 4.5f * U) { drawPath(f.silueta, a.sombra(0.3f)) }
                translate(3f * U, 2.2f * U) { drawPath(f.silueta, a.sombra(0.16f)) }
            }
        }
        // El contacto con la regla.
        drawRect(a.sombra(0.5f), Offset(f.p(0f, 1f).x - 2f * U, f.t.bottom - 0.6f * U), Size(f.t.width + 6f * U, 1.6f * U))
    }

    /** El canto de arriba de la tapa de atrás, que asoma detrás de la cabeza. */
    private fun DrawScope.atras(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento, f: FormasCuadernoRenacimiento) {
        val ar = f.p(0.5f, 0f, f.hondo)
        drawPath(f.atrasArriba, s.en2(a, P.VITELA, ar, 0.5f, 0.2f, 0.6f, 1.1f))
        drawPath(f.atrasArriba, a.sombra(0.3f), style = Stroke(0.5f * s.U))
    }

    /**
     * La cabeza del bloque: el canto de las hojas (mira arriba: de día a la luz; de noche, la luna a la izquierda y la vela a la
     * derecha), las rayas de las hojas de papel y las de carta tinta, la sombra de la ceja de la tapa, y las hojas sueltas que
     * asoman, cada una con su sombra.
     */
    private fun DrawScope.cabeza(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento, f: FormasCuadernoRenacimiento) {
        val U = s.U
        val i0 = f.p(0.05f, f.cy, f.tabla); val i1 = f.p(f.fr, f.cy, f.d0)
        drawPath(f.cabeza, Brush.linearGradient(listOf(s.en2(a, P.PAPEL, i0, 0.5f, 0.2f, 0.4f, 1.2f), s.en2(a, P.PAPEL, i1, 0.15f, 0.35f, 1f, 0.4f)), i0, i1))
        val c = f.p(0.5f, f.cy, f.tabla + f.g / 2f)
        drawPath(f.rayasPapel, s.en(a, P.CAL_OSC, c, 0f).copy(alpha = 0.55f), style = Stroke(0.45f * U))
        drawPath(f.rayasAzul, s.en2(a, P.AZZURRA, c, 0f, 0.1f, 1f, 0.8f), style = Stroke(1.1f * U))
        drawPath(f.rayasOcre, s.en2(a, P.OCRA, c, 0f, 0.1f, 1f, 0.8f), style = Stroke(1f * U))
        drawPath(f.rayasRosa, s.en2(a, P.ROSA, c, 0f, 0.1f, 1f, 0.8f), style = Stroke(1f * U))
        drawPath(f.cabeza, a.sombra(0.25f), style = Stroke(0.5f * U))
        drawLine(a.sombra(0.4f), f.p(0.02f, f.cy, f.tabla), f.p(f.fr, f.cy, f.tabla), 1.2f * U)
        f.asoman.forEachIndexed { k, h ->
            translate(if (a.oscuro) -1.6f * U else 1.2f * U, 0.8f * U) { drawPath(h, a.sombra(0.3f)) }
            val col = f.asomanColor[k]
            drawPath(h, s.en2(a, col, c, 0.25f, 0.15f, 0.9f, 0.9f))
            if (col == P.PAPEL) {
                // Una hoja de estudio: asoman sus trazos de sanguina.
                val b = h.getBounds()
                drawLine(s.en(a, P.SANGUINA, b.center).copy(alpha = 0.6f), Offset(b.left + b.width * 0.2f, b.top + b.height * 0.45f), Offset(b.left + b.width * 0.75f, b.top + b.height * 0.3f), 0.5f * U)
                drawArc(s.en(a, P.SANGUINA, b.center).copy(alpha = 0.5f), 200f, 100f, false, Offset(b.left + b.width * 0.3f, b.top + b.height * 0.25f), Size(b.width * 0.4f, b.height * 1.2f), style = Stroke(0.5f * U))
            }
            drawPath(h, a.sombra(0.3f), style = Stroke(0.45f * U))
        }
    }

    /**
     * La vuelta de la vitela de atrás sobre el canto de delante: de día, en la sombra (mira a la derecha); de noche, de cara a
     * la vela, que la enciende; con el pliegue redondo de delante, que agarra la luz.
     */
    private fun DrawScope.vuelta(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento, f: FormasCuadernoRenacimiento) {
        val U = s.U
        val c0 = f.p(1f, 0.08f); val c1 = f.p(1f, 0.92f)
        drawPath(f.vuelta, Brush.verticalGradient(listOf(s.en2(a, P.VITELA, c0, -0.35f, 0.55f, 1.3f, 0f), s.en2(a, P.VITELA, Offset(c0.x, (c0.y + c1.y) / 2f), -0.4f, 0.6f, 1.35f, 0f),
            s.en2(a, P.VITELA, c1, -0.5f, 0.45f, 1.25f, 0f)), c0.y, c1.y))
        // Lo sobado de la vuelta: más pardo junto a la cabeza y al pie, donde se agarra.
        drawPath(f.vuelta, Brush.verticalGradient(listOf(a.sombra(0.2f), Color.Transparent, Color.Transparent, a.sombra(0.25f)), f.p(1f, 0f, f.hondo).y, f.p(1f, 1f).y))
        val b0 = f.p(1f, 0.02f) + Offset(f.vuelo, 0f); val b1 = f.p(1f, 0.98f) + Offset(f.vuelo, 0f)
        drawLine(a.brillo(if (a.oscuro) 0.75f else 0.35f, s.kVela(b0) + 0.2f, 0f), b0 + Offset(0.6f * U, 0f), b1 + Offset(0.6f * U, 0f), 1.1f * U)
        drawPath(f.vuelta, a.sombra(0.3f), style = Stroke(0.5f * U))
    }

    /** El lomo de vitela, con los nervios de piel blanca que pasan por él: de día, de cara a la luz; de noche, el filo frío de la luna. */
    private fun DrawScope.lomo(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento, f: FormasCuadernoRenacimiento) {
        val U = s.U
        val pm = f.p(0f, 0.4f)
        val c = s.en2(a, P.VITELA, pm, 0.1f, -0.2f, 0.3f, 1f)
        val claro = if (a.oscuro) mezcla(c, P.LUNA, 0.25f * s.kLuna(pm) + 0.1f) else s.en(a, P.VITELA, pm, 0.75f)
        drawPath(f.lomoLado, Brush.horizontalGradient(listOf(claro, c, mezcla(c, if (a.oscuro) P.NOCHE else P.VITELA_OSC, 0.35f)), f.lomoIzq.x, pm.x))
        clipPath(f.lomoLado) {
            drawPath(f.nerviosLomo, a.sombra(0.3f), style = Stroke(3f * U))
            drawPath(f.nerviosLomo, s.en2(a, mezcla(P.ALUMBRE, P.VITELA, 0.35f), pm, 0.5f, 0f, 0.3f, 1.2f), style = Stroke(2.2f * U))
        }
        drawLine(if (a.oscuro) P.LUNA.copy(alpha = 0.25f + 0.4f * s.kLuna(pm)) else P.SOL.copy(alpha = 0.45f),
            f.lomoIzq + Offset(0.5f * U, 1.5f * U), f.lomoIzqAbajo + Offset(0.5f * U, -3f * U), 1f * U)
        drawPath(f.lomoLado, a.sombra(0.25f), style = Stroke(0.5f * U))
    }

    /**
     * La tapa de vitela: el color tostado con la luz del momento (de día, más clara arriba a la izquierda; de noche, del lomo
     * hundido en el azul de la luna a la derecha encendida por la vela), las ondas de la vitela floja, lo sobado de los bordes,
     * el cajo junto al lomo y los nervios que entran por sus ranuras.
     */
    private fun DrawScope.tapa(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento, f: FormasCuadernoRenacimiento) {
        val U = s.U
        val ini = if (a.oscuro) f.p(-0.05f, 0.45f) else f.p(0f, 0f)
        val fin = if (a.oscuro) f.p(1.05f, 0.4f) else f.p(1f, 1f)
        drawPath(f.cara, Brush.linearGradient(*Array(5) { i ->
            val k = PARADAS[i]
            val q = Offset(ini.x + (fin.x - ini.x) * k, ini.y + (fin.y - ini.y) * k)
            k to s.en2(a, P.VITELA, q, FD[i], FN[i], 1.35f, 0.8f)
        }, start = ini, end = fin))
        // Lo de abajo, más lejos de la luz de día y de la llama, se apaga un poco.
        drawPath(f.cara, Brush.verticalGradient(listOf(Color.Transparent, a.sombra(if (a.oscuro) 0.22f else 0.12f)), f.t.center.y, f.t.bottom))
        clipPath(f.cara) {
            // Las ondas de la vitela floja: lomas claras y valles en sombra, largos y de arriba abajo.
            for (k in 0 until 6) {
                val fx = 0.12f + 0.15f * k + 0.05f * azar(6620, k)
                val q = f.p(fx, 0.1f + 0.3f * azar(6621, k))
                val alto = f.t.height * (0.45f + 0.4f * azar(6622, k))
                val ancho = (5f + 6f * azar(6623, k)) * U
                drawOval(if (k % 2 == 0) a.brillo(if (a.oscuro) 0.06f else 0.09f, s.kVela(q), s.kLuna(q)) else a.sombra(0.06f), Offset(q.x - ancho / 2f, q.y), Size(ancho, alto))
            }
            // Lo sobado: los bordes más pardos (de las manos), sobre todo abajo y en el canto de delante.
            drawPath(f.cara, mezcla(P.VITELA_OSC, P.SEPIA, 0.25f).copy(alpha = if (a.oscuro) 0.2f else 0.3f), style = Stroke(5f * U))
            drawPath(f.cara, mezcla(P.VITELA_OSC, P.SEPIA, 0.4f).copy(alpha = if (a.oscuro) 0.2f else 0.28f), style = Stroke(2f * U))
            mancha(f.p(0.85f, 1f), 26f * U, mezcla(P.VITELA_OSC, P.SEPIA, 0.3f).copy(alpha = 0.28f))
            // Una aureola de agua vieja arriba a la izquierda y unas pecas de óxido.
            val ag = f.p(0.2f, 0.5f)
            drawArc(mezcla(P.VITELA_OSC, P.SEPIA, 0.35f).copy(alpha = 0.22f), 120f, 150f, false, ag - Offset(15f * U, 11f * U), Size(30f * U, 22f * U), style = Stroke(0.8f * U))
            mancha(ag, 15f * U, P.VITELA_OSC.copy(alpha = 0.16f))
            for (k in 0 until 7) drawCircle(mezcla(P.VITELA_OSC, P.SEPIA, 0.5f).copy(alpha = 0.3f), (0.4f + 0.5f * azar(6625, k)) * U, f.p(0.1f + 0.8f * azar(6626, k), 0.45f + 0.5f * azar(6627, k)))
            mancha(f.p(0.15f, 0.98f), 18f * U, mezcla(P.VITELA_OSC, P.SEPIA, 0.3f).copy(alpha = 0.2f))
        }
        // El doble filete en seco a lo largo de los bordes (la solapa y el cartellino lo tapan donde caen).
        val fil = if (a.oscuro) a.sombra(0.3f) else mezcla(P.VITELA_OSC, P.SEPIA, 0.3f).copy(alpha = 0.4f)
        listOf(0.05f to 0.045f, 0.068f to 0.06f).forEach { (mx, my) ->
            drawPath(poligonoLibretaRenacimiento(f.p(mx, my).x, f.p(mx, my).y, f.p(1f - mx, my).x, f.p(1f - mx, my).y,
                f.p(1f - mx, 1f - my).x, f.p(1f - mx, 1f - my).y, f.p(mx, 1f - my).x, f.p(mx, 1f - my).y), fil, style = Stroke(0.5f * U))
        }
        // El cajo junto al lomo, donde la vitela dobla.
        val j0 = f.p(0.025f, 0.01f); val j1 = f.p(0.025f, 0.99f)
        drawLine(a.sombra(0.35f), j0, j1, 1.2f * U)
        drawLine(s.en2(a, P.VITELA, j0, 0.8f, 0.3f, 0.3f, 1f), j0 + Offset(1.1f * U, 0f), j1 + Offset(1.1f * U, 0f), 0.7f * U)
        // Los nervios: la piel blanca que entra por la ranura del cajo y vuelve a salir por la de adentro.
        val pm = f.p(0.06f, 0.5f)
        translate(0.4f * U, 0.6f * U) { drawPath(f.nerviosCara, a.sombra(0.25f), style = Stroke(2.2f * U)) }
        drawPath(f.nerviosCara, s.en2(a, mezcla(P.ALUMBRE, P.VITELA, 0.55f), pm, 0.3f, 0f, 0.4f, 1f), style = Stroke(2f * U))
        drawPath(f.ranuras, a.sombra(0.5f), style = Stroke(0.6f * U))
        // El filo de los bordes: de día, el de arriba y el de la izquierda; de noche, el de la derecha, de cara a la vela.
        if (a.oscuro) {
            val de = f.p(1f, 0.5f)
            drawLine(P.FUEGO.copy(alpha = 0.45f * s.kVela(de)), f.p(1f, 0.03f) - Offset(0.7f * U, 0f), f.p(1f, 0.97f) - Offset(0.7f * U, 0f), 1f * U)
            drawLine(P.LUNA.copy(alpha = 0.35f * s.kLuna(f.p(0f, 0f))), f.p(0.03f, 0f) + Offset(0f, 0.6f * U), f.p(0.5f, 0f) + Offset(0f, 0.6f * U), 0.8f * U)
        } else {
            drawLine(P.SOL.copy(alpha = 0.6f), f.p(0.02f, 0f) + Offset(0f, 0.6f * U), f.p(0.98f, 0f) + Offset(0f, 0.6f * U), 1f * U)
        }
        drawPath(f.cara, a.sombra(0.35f), style = Stroke(0.55f * U))
    }

    /**
     * Las marcas de uso, abajo a la izquierda: un toque de azul de ultramar, un roce de sanguina corrido, unas gotas de tinta y
     * los arcos de compás de prueba con su agujerito en el centro.
     */
    private fun DrawScope.marcas(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento, f: FormasCuadernoRenacimiento) {
        val U = s.U
        clipPath(f.cara) {
            val az = f.p(0.17f, 0.8f)
            val toque = contornoIrregular(Rect(az.x - 4.5f * U, az.y - 3f * U, az.x + 4.5f * U, az.y + 3f * U), 6630, 14, 0.18f)
            drawPath(toque, s.en(a, P.ULTRAMAR, az, 0f).copy(alpha = 0.75f))
            drawCircle(s.en(a, P.ULTRAMAR, az, 0f).copy(alpha = 0.6f), 0.9f * U, az + Offset(6f * U, 2.4f * U))
            val sa = f.p(0.47f, 0.86f)
            for (k in 0 until 4) {
                val o = sa + Offset((k - 1.5f) * 2.4f * U, (k % 2) * 0.8f * U)
                drawLine(s.en(a, P.SANGUINA, sa, 0f).copy(alpha = 0.22f + 0.06f * k), o + Offset(-3f * U, 2.4f * U), o + Offset(4f * U, -2.6f * U), 2.2f * U, StrokeCap.Round)
            }
            val tinta = s.en(a, P.SEPIA, sa, 0f)
            drawCircle(tinta.copy(alpha = 0.7f), 0.8f * U, f.p(0.62f, 0.76f))
            drawCircle(tinta.copy(alpha = 0.6f), 0.5f * U, f.p(0.645f, 0.79f))
            // Los arcos de compás: el centro abajo a la izquierda, cerca del pie.
            val cc = f.p(0.1f, 0.97f)
            listOf(14f, 20f, 27f).forEachIndexed { i, rr ->
                drawArc(tinta.copy(alpha = 0.45f), 282f + 6f * i, 56f - 8f * i, false, cc - Offset(rr * U, rr * U), Size(2f * rr * U, 2f * rr * U), style = Stroke(0.45f * U))
            }
            drawCircle(tinta.copy(alpha = 0.6f), 0.45f * U, cc)
        }
    }

    /**
     * El cartellino pegado en la tapa: el papel con su borde cortado a mano, el doble filete de sanguina, el nombre arriba (en
     * dos renglones si es largo) y la cuenta abajo (corta por « · »). De noche, el papel queda claro de más (la vela lo alcanza y
     * es lo más claro después de la llama), para que la tinta dé más de 4.5 a 1.
     */
    private fun DrawScope.etiqueta(e: EstadoLibreta, s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento, f: FormasCuadernoRenacimiento, medidor: TextMeasurer) {
        val U = s.U
        val r = f.cartellino
        translate(if (a.oscuro) -1f * U else 1f * U, 1.2f * U) { drawPath(f.cartellinoForma, a.sombra(0.3f)) }
        val k = s.kVela(r.center)
        // De noche, el papel del cartellino es lo más claro después de la llama.
        val fondo = if (a.oscuro) Brush.horizontalGradient(listOf(mezcla(a.luz(P.CARTELLINO, 0.3f, 0f, maxOf(0.85f, k), 0.05f), P.CARTELLINO, 0.32f),
            mezcla(a.luz(P.CARTELLINO, 0.3f, 0f, maxOf(0.97f, k), 0f), P.CARTELLINO, 0.4f)), r.left, r.right)
        else Brush.linearGradient(listOf(mezcla(P.CARTELLINO, P.SOL, 0.3f), P.CARTELLINO, mezcla(P.CARTELLINO, P.VITELA_OSC, 0.12f)), r.topLeft, r.bottomRight)
        drawPath(f.cartellinoForma, fondo)
        // La cola que oscureció los bordes del papel.
        drawPath(f.cartellinoForma, mezcla(P.CARTELLINO, P.OCRA, 0.6f).copy(alpha = 0.35f), style = Stroke(1.6f * U))
        val tintaNombre = if (a.oscuro) mezcla(P.SEPIA, P.NOCHE, 0.1f) else P.SEPIA
        val tinta = tintaNombre
        val roja = if (a.oscuro) mezcla(P.SANGUINA, P.NOCHE, 0.15f) else P.SANGUINA
        val m = r.deflate(2.6f * U)
        drawRect(roja.copy(alpha = 0.55f), m.topLeft, m.size, style = Stroke(0.5f * U))
        val m2 = m.deflate(1.2f * U)
        drawRect(roja.copy(alpha = 0.4f), m2.topLeft, m2.size, style = Stroke(0.35f * U))
        val linea = m2.top + m2.height * 0.6f
        drawLine(roja.copy(alpha = 0.55f), Offset(m2.left + 8f * U, linea), Offset(m2.right - 8f * U, linea), 0.5f * U)
        val (n1, n2) = partir(e.nombre)
        val cajaN = Rect(m2.left + 2f * U, m2.top + 1f * U, m2.right - 2f * U, linea - 0.5f * U)
        if (n2.isEmpty()) textoEn(medidor, n1, cajaN, P.LETRA, tintaNombre, 15f, peso = FontWeight.Bold, minimo = 9f)
        else {
            val mitad = cajaN.top + cajaN.height * 0.5f
            textoEn(medidor, n1, Rect(cajaN.left, cajaN.top, cajaN.right, mitad + 0.6f * U), P.LETRA, tintaNombre, 14.5f, peso = FontWeight.Bold, minimo = 9f)
            textoEn(medidor, n2, Rect(cajaN.left, mitad - 0.6f * U, cajaN.right, cajaN.bottom), P.LETRA, tintaNombre, 14.5f, peso = FontWeight.Bold, minimo = 9f)
        }
        val partes = e.cuenta.split(" · ", limit = 2)
        val abajo = Rect(m2.left + 2f * U, linea + 0.6f * U, m2.right - 2f * U, m2.bottom - 0.4f * U)
        if (partes.size == 2) {
            val mitad = abajo.top + abajo.height * 0.5f
            textoEn(medidor, partes[0], Rect(abajo.left, abajo.top, abajo.right, mitad + 0.4f * U), P.LETRA, tinta, 9.5f, peso = FontWeight.SemiBold, minimo = 6.5f)
            textoEn(medidor, partes[1], Rect(abajo.left, mitad - 0.4f * U, abajo.right, abajo.bottom), P.LETRA, tinta, 9.5f, peso = FontWeight.SemiBold, minimo = 6.5f)
        } else textoEn(medidor, e.cuenta, abajo, P.LETRA, tinta, 9.5f, peso = FontWeight.SemiBold, minimo = 6.5f)
    }

    /** El nombre en dos renglones, cortado en el espacio más cercano a la mitad (o entero, si es una sola palabra). */
    private fun partir(t: String): Pair<String, String> {
        val medio = t.length / 2
        var mejor = -1
        for (i in t.indices) if (t[i] == ' ' && (mejor < 0 || kotlin.math.abs(i - medio) < kotlin.math.abs(mejor - medio))) mejor = i
        return if (mejor <= 0) t to "" else t.substring(0, mejor) to t.substring(mejor + 1)
    }

    /** El botón de hueso cosido a la tapa: el cilindro corto con su luz, su sombra y las puntadas de hilo. */
    private fun DrawScope.boton(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento, f: FormasCuadernoRenacimiento) {
        val U = s.U
        val o = f.boton
        val r = Rect(o.x - 2.2f * U, o.y - 5.2f * U, o.x + 2.2f * U, o.y + 5.2f * U)
        drawRoundRect(a.sombra(0.4f), r.topLeft + Offset((if (a.oscuro) -1.2f else 1f) * U, 1.2f * U), r.size, androidx.compose.ui.geometry.CornerRadius(1.8f * U))
        drawRoundRect(Brush.horizontalGradient(listOf(s.en2(a, P.HUESO, o, 0.6f, -0.1f, 0.4f, 1f), s.en2(a, P.HUESO, o, 0f, 0.2f, 1f, 0.4f), s.en2(a, P.HUESO, o, -0.4f, 0.5f, 1.2f, 0f)), r.left, r.right),
            r.topLeft, r.size, androidx.compose.ui.geometry.CornerRadius(1.8f * U))
        drawLine(s.en(a, P.SEPIA, o, 0f).copy(alpha = 0.6f), Offset(r.left - 1f * U, o.y), Offset(r.right + 1f * U, o.y), 0.5f * U)
    }

    /** La correa cerrada: de la punta de la solapa al botón, dos vueltas en cruz y la punta suelta que cuelga sobre la regla. */
    private fun DrawScope.correaCerrada(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento, f: FormasCuadernoRenacimiento) {
        val U = s.U
        val o = f.boton
        val sd = if (a.oscuro) Offset(-1.2f * U, 1f * U) else Offset(1f * U, 1.4f * U)
        val piel = s.en2(a, mezcla(P.ALUMBRE, P.VITELA, 0.2f), o, 0.25f, 0.1f, 1f, 0.6f)
        val hondo = s.en2(a, mezcla(P.ALUMBRE, P.VITELA_OSC, 0.5f), o, -0.2f, -0.1f, 0.8f, 0.4f)
        val ancho = 2.3f * U
        translate(sd.x, sd.y) {
            drawPath(f.correaIda, a.sombra(0.35f), style = Stroke(ancho))
            drawPath(f.correaCuelga, a.sombra(0.35f), style = Stroke(ancho))
            drawPath(f.correaVueltas, a.sombra(0.35f), style = Stroke(ancho))
        }
        drawPath(f.correaIda, hondo, style = Stroke(ancho + 0.7f * U))
        drawPath(f.correaIda, piel, style = Stroke(ancho - 0.5f * U))
        drawPath(f.correaCuelga, hondo, style = Stroke(ancho + 0.6f * U, join = StrokeJoin.Round))
        drawPath(f.correaCuelga, Brush.verticalGradient(listOf(piel, hondo), o.y, o.y + 22f * U), style = Stroke(ancho - 0.5f * U, join = StrokeJoin.Round))
        drawPath(f.correaVueltas, hondo, style = Stroke(ancho))
        drawLine(piel, f.correaVueltasA(), f.correaVueltasB(), ancho)
        drawPath(f.correaIda, a.brillo(if (a.oscuro) 0.5f else 0.4f, s.kVela(o) + 0.2f, s.kLuna(o)), style = Stroke(0.5f * U))
    }

    /** La solapa en punta, sobre la tapa: su sombra, la vitela, el borde con su grueso, el pliegue de la bisagra y la correa. */
    private fun DrawScope.solapa(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento, f: FormasCuadernoRenacimiento, fl: Float) {
        val U = s.U
        val p = f.punta
        val sd = if (a.oscuro) Offset(-2.2f * U, 0.6f * U) else Offset(1.4f * U, 1.8f * U)
        translate(sd.x, sd.y) { drawPath(f.solapa, a.sombra(if (a.oscuro) 0.4f else 0.3f)) }
        val de = Offset(f.bisagra, p.y)
        // La vitela de la solapa, más sobada que la tapa (es lo que se agarra para abrir).
        val vs = mezcla(P.VITELA, P.VITELA_OSC, 0.14f)
        drawPath(f.solapa, Brush.horizontalGradient(listOf(
            s.en2(a, vs, p, 0.1f, 0.15f, 1.35f, 0.4f), s.en2(a, vs, Offset((p.x + de.x) / 2f, p.y), 0.05f, 0.4f, 1.4f, 0.2f),
            s.en2(a, vs, de, -0.15f, 0.55f, 1.45f, 0f)), p.x, de.x))
        clipPath(f.solapa) {
            drawPath(f.solapa, mezcla(P.VITELA_OSC, P.SEPIA, 0.3f).copy(alpha = if (a.oscuro) 0.22f else 0.3f), style = Stroke(3.6f * U))
            mancha(p + Offset(4f * U, 0f), 12f * U, mezcla(P.VITELA_OSC, P.SEPIA, 0.3f).copy(alpha = 0.3f))
        }
        // El pliegue de la bisagra, redondo: agarra la luz.
        drawLine(a.brillo(if (a.oscuro) 0.6f else 0.4f, s.kVela(de) + 0.2f, 0f), Offset(f.bisagra - 1.2f * U, f.p(1f, 0.08f).y), Offset(f.bisagra - 1.2f * U, f.p(1f, 0.92f).y), 1.2f * U)
        drawPath(f.solapa, a.sombra(if (a.oscuro) 0.26f else 0.38f), style = Stroke(0.6f * U))
        // El canto de la vitela cortada, un hilo claro por dentro del borde.
        drawPath(f.solapa, a.brillo(if (a.oscuro) 0.25f else 0.35f, s.kVela(p), 0f), style = Stroke(0.4f * U))
        // La correa que sale de la punta: cerrada, la tensa la ida al botón (ya dibujada); al levantar, cuelga suelta.
        if (fl >= 0.02f) {
            val piel = s.en2(a, P.ALUMBRE, p, 0.2f, 0.1f, 1f, 0.6f)
            drawPath(f.correaSuelta, a.sombra(0.3f), style = Stroke(2.5f * U))
            drawPath(f.correaSuelta, piel, style = Stroke(2.5f * U, cap = StrokeCap.Butt))
        }
        // La puntada que sujeta la correa a la punta.
        drawLine(s.en(a, P.SEPIA, p, 0f).copy(alpha = 0.7f), p + Offset(1.2f * U, -1.2f * U), p + Offset(1.2f * U, 1.2f * U), 0.5f * U)
    }

    private fun FormasCuadernoRenacimiento.correaVueltasA() = Offset(boton.x - 3.2f * U, boton.y + 2.8f * U)
    private fun FormasCuadernoRenacimiento.correaVueltasB() = Offset(boton.x + 3.2f * U, boton.y - 2.4f * U)
}

/**
 * La primera hoja del cuaderno, que se ve al girar la tapa: el papel con la sombra del lomo, y un estudio de perspectiva a la
 * sanguina y a la tinta (la línea del horizonte, un suelo de cuadros que huye a su punto, un cubo de pie en él, unos arcos de
 * compás) y, arriba, trazos de apuntes sin forma de letra.
 */
internal object HojaLibretaRenacimiento {
    fun DrawScope.primeraHoja(s: SitioLibretaRenacimiento, a: AireLibretaRenacimiento, r: Rect) {
        val U = s.U
        drawRect(s.pincel(a, P.PAPEL, r, 0.3f), r.topLeft, r.size)
        drawRect(Brush.horizontalGradient(listOf(a.sombra(0.35f), Color.Transparent), r.left, r.left + 12f * U), r.topLeft, Size(12f * U, r.height))
        val c = r.center
        val tinta = s.en(a, P.SEPIA, c, 0f).copy(alpha = 0.6f)
        val roja = s.en(a, P.SANGUINA, c, 0f).copy(alpha = 0.7f)
        // El horizonte y el punto de fuga.
        val hz = r.top + r.height * 0.5f
        val fuga = Offset(r.left + r.width * 0.56f, hz)
        drawLine(roja, Offset(r.left + 8f * U, hz), Offset(r.right - 6f * U, hz), 0.5f * U)
        drawCircle(roja, 0.8f * U, fuga)
        // El suelo de cuadros: las líneas que huyen al punto y las de través, más juntas cuanto más lejos.
        val y0 = r.top + r.height * 0.64f; val y1 = r.bottom - 8f * U
        val suelo = Path()
        for (i in -4..4) {
            val xb = fuga.x + i * r.width * 0.16f
            val f = (y0 - hz) / (y1 - hz)
            suelo.moveTo(xb, y1); suelo.lineTo(fuga.x + (xb - fuga.x) * f, y0)
        }
        var k = 0f
        while (k <= 1.001f) {
            val y = y0 + (y1 - y0) * k * k
            val f = (y - hz) / (y1 - hz)
            suelo.moveTo(fuga.x - 4f * r.width * 0.16f * f, y); suelo.lineTo(fuga.x + 4f * r.width * 0.16f * f, y)
            k += 0.25f
        }
        clipRect(r.left + 6f * U, r.top, r.right - 4f * U, r.bottom) { drawPath(suelo, tinta, style = Stroke(0.45f * U)) }
        // El cubo, de pie en el suelo: la cara de delante y las aristas que huyen.
        val cb = Rect(r.left + r.width * 0.2f, y0 - 14f * U, r.left + r.width * 0.2f + 13f * U, y0 + 2f * U)
        val q = 0.22f
        val tl = cb.topLeft + (fuga - cb.topLeft) * q
        val tr = Offset(cb.right, cb.top) + (fuga - Offset(cb.right, cb.top)) * q
        val br = Offset(cb.right, cb.bottom) + (fuga - Offset(cb.right, cb.bottom)) * q
        val cubo = Path().apply {
            addRect(cb)
            moveTo(cb.left, cb.top); lineTo(tl.x, tl.y); lineTo(tr.x, tr.y); lineTo(br.x, br.y); lineTo(cb.right, cb.bottom)
            moveTo(cb.right, cb.top); lineTo(tr.x, tr.y)
        }
        drawRect(tinta.copy(alpha = 0.12f), cb.topLeft, cb.size)
        drawPath(cubo, tinta, style = Stroke(0.55f * U))
        // Los arcos de compás, arriba a la derecha.
        val cc = Offset(r.right - 22f * U, r.top + 22f * U)
        drawArc(tinta, 0f, 360f, false, cc - Offset(11f * U, 11f * U), Size(22f * U, 22f * U), style = Stroke(0.45f * U))
        drawArc(roja, 200f, 120f, false, cc - Offset(16f * U, 16f * U), Size(32f * U, 32f * U), style = Stroke(0.4f * U))
        drawLine(tinta, cc - Offset(11f * U, 0f), cc + Offset(11f * U, 0f), 0.4f * U)
        drawCircle(tinta, 0.6f * U, cc)
        // Los apuntes: renglones de trazos ondulados, sin letra.
        var y = r.top + 10f * U; var n = 0
        while (y < hz - 6f * U && n < 6) {
            val x0 = r.left + 10f * U
            val x1 = minOf(cc.x - 18f * U, x0 + (28f + 18f * azar(6640, n)) * U)
            val t = Path().apply {
                moveTo(x0, y)
                var x = x0; var j = 0
                while (x < x1) { quadraticTo(x + 1.2f * U, y + (if (j % 2 == 0) -1.1f else 0.9f) * U, x + 2.4f * U, y); x += 2.4f * U; j++ }
            }
            drawPath(t, tinta, style = Stroke(0.5f * U))
            y += 5f * U; n++
        }
    }
}
