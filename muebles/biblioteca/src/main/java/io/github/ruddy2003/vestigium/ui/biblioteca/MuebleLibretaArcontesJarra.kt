package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.ruddy2003.vestigium.ui.TrazosArcontes
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.contornoIrregular
import kotlin.math.abs

/**
 * La jarra de los destellos, en la libreta de Arcontes ([MuebleLibretaArcontes]): la jarra de guardar escritos de barro cocido,
 * con su letrero de engobe y los rollos de papiro que asoman de la boca; la tapa en el suelo; y, en vivo, el rollo de delante
 * (que sube al tocarla) y el brillo de entre los rollos.
 */
internal object JarraLibretaArcontes {
    private val P = PaletaArcontes

    /** El barro de la jarra: el ante rojizo de la cocción, más oscuro y cálido que la caliza para que se recorte contra ella. */
    private val BARRO = Color(0xFFB07A52)
    /** El engobe crema del letrero, donde se escribe a tinta. */
    private val ENGOBE = Color(0xFFEBDFC2)
    /** El lino de las camisas sin teñir y los tintes de dos de ellas (el añil y el ocre de la biblioteca). */
    private val LINO = TrazosArcontes.LINO
    private val ANIL = Color(0xFF3C4C7A)
    private val OCRE = Color(0xFFAC8446)

    /**
     * Un rollo de los que asoman de la boca: dónde (en dp, desde el eje), cuánto asoma con la jarra llena, su grueso, su ladeo,
     * la camisa de lino (o ninguna: el papiro desnudo) y su hondura (los de más hondura se pintan después, delante).
     */
    class Rollo(val dx: Float, val alto: Float, val d: Float, val giro: Float, val camisa: Color?, val hondo: Int)

    /** Los rollos en el orden en que van llegando: el primero es el de delante, el que sube al tocar. */
    private val ROLLOS = listOf(
        Rollo(-3f, 34f, 17f, -2f, null, 9),
        Rollo(15f, 44f, 15f, 6f, LINO, 5),
        Rollo(-18f, 40f, 15f, -7f, ANIL, 6),
        Rollo(4f, 50f, 14f, 1.5f, null, 2),
        Rollo(24f, 30f, 13f, 11f, null, 7),
        Rollo(-10f, 49f, 13f, -4f, OCRE, 1),
        Rollo(-26f, 27f, 12f, -13f, LINO, 8),
        Rollo(16f, 52f, 12f, 5f, null, 0),
    )

    /** Lo que se pinta en cada dibujo: el recorte de la boca, el rollo de delante ya armado y dónde brillan los destellos. */
    class Vivo(s: SitioLibretaArcontes, l: LuzLibretaArcontes) {
        val boca: Path = recorteBoca(s)
        val delante: RolloPintado? = if (s.rollos > 0) RolloPintado(s, l, ROLLOS[0]) else null
        val brillo = Offset(s.jx + 2f * s.U, s.labio - (10f + 12f * s.lleno) * s.U)
        val radio = (26f + 14f * s.lleno) * s.U
        val fuerza = when { s.rollos == 0 -> 0f; l.oscuro -> 0.75f; else -> 0.4f }
        val corazon = Offset(s.jx + 4f * s.U, s.labio - 3f * s.U)
        private val colores = listOf(P.GRIETA.copy(alpha = 0.5f), P.GRIETA_HALO.copy(alpha = 0.26f), P.GRIETA_HALO.copy(alpha = 0f))
        /** El halo alrededor (con su centro y su radio: un degradado sin ellos tomaría el tamaño del lienzo) y el corazón. */
        val halo: Brush = Brush.radialGradient(colores, brillo, radio * 1.5f)
        val nucleo: Brush = Brush.radialGradient(colores, corazon, radio * 0.6f)
    }

    /** Lo que se ve por encima del labio de delante (los rollos están dentro de la boca): arriba de todo, hasta el arco del hueco. */
    private fun recorteBoca(s: SitioLibretaArcontes): Path = Path().apply {
        val x0 = s.jx - s.bocaA - 60f * s.U; val x1 = s.jx + s.bocaA + 60f * s.U
        moveTo(x0, -10f); lineTo(x1, -10f); lineTo(x1, s.labio); lineTo(s.jx + s.bocaA, s.labio)
        arcTo(Rect(s.jx - s.bocaA, s.labio - s.bocaB, s.jx + s.bocaA, s.labio + s.bocaB), 0f, 180f, false)
        lineTo(x0, s.labio); close()
    }

    /** La silueta de la jarra: el labio, el cuello corto, el hombro redondo, el cuerpo casi recto y el pie plano. */
    fun silueta(s: SitioLibretaArcontes): Path = Path().apply {
        val U = s.U; val x = s.jx; val hw = s.hw
        moveTo(x - s.bordeA, s.labio)
        arcTo(Rect(x - s.bordeA, s.labio - s.bordeB, x + s.bordeA, s.labio + s.bordeB), 180f, 180f, false)
        lineTo(x + s.bordeA - 0.5f * U, s.labio + 6f * U)
        quadraticTo(x + s.bordeA - 2f * U, s.labio + 9f * U, x + s.cuelloA - 1f * U, s.labio + 9.5f * U)
        lineTo(x + s.cuelloA, s.cuello)
        cubicTo(x + s.cuelloA + 12f * U, s.cuello + 3f * U, x + hw, s.hombro - 17f * U, x + hw, s.hombro)
        cubicTo(x + hw + 1.6f * U, s.hombro + 46f * U, x + hw + 1f * U, s.pie - 42f * U, x + hw - 3f * U, s.pie - 12f * U)
        quadraticTo(x + hw - 6f * U, s.pie - 2f * U, x + hw - 10f * U, s.pie)
        quadraticTo(x, s.pie + 6f * U, x - hw + 10f * U, s.pie)
        quadraticTo(x - hw + 6f * U, s.pie - 2f * U, x - hw + 3f * U, s.pie - 12f * U)
        cubicTo(x - hw - 1f * U, s.pie - 42f * U, x - hw - 1.6f * U, s.hombro + 46f * U, x - hw, s.hombro)
        cubicTo(x - hw, s.hombro - 17f * U, x - s.cuelloA - 12f * U, s.cuello + 3f * U, x - s.cuelloA, s.cuello)
        lineTo(x - s.cuelloA + 1f * U, s.labio + 9.5f * U)
        quadraticTo(x - s.bordeA + 2f * U, s.labio + 9f * U, x - s.bordeA + 0.5f * U, s.labio + 6f * U)
        close()
    }

    /** Un rollo de papiro armado una vez: sus caminos, sus tonos y su degradado, para pintarlo cuantas veces haga falta. */
    class RolloPintado(s: SitioLibretaArcontes, l: LuzLibretaArcontes, private val ro: Rollo) {
        private val U = s.U
        val cx = s.jx + ro.dx * U
        private val d = ro.d * U
        private val alto = ro.alto * (0.7f + 0.3f * s.lleno) * U
        val arriba = s.labio - alto
        private val abajo = s.labio + 34f * U
        private val pivote = Offset(cx, s.labio + 2f * U)
        private val tapaAlto = d * 0.36f
        private val x0 = cx - d / 2; private val x1 = cx + d / 2
        private val t = l.t(Offset(cx, arriba + 12f * U), adelante = 30f)
        private val papel = mezclaRapida(P.PAPIRO, P.PAPIRO_OSC, 0.38f)
        private val cuerpo = Brush.horizontalGradient(0f to t.c(papel, 0.02f), 0.2f to t.c(papel, 0.12f), 0.5f to t.c(papel, -0.04f),
            0.8f to t.c(papel, -0.26f), 1f to t.c(papel, -0.36f), startX = x0, endX = x1)
        private val tapa = t.c(P.PAPIRO, 0.16f)
        private val fibra = t.c(P.FIBRA).copy(alpha = 0.75f)
        private val espiral = Path().apply {
            for (i in 0 until 3) {
                val f = 0.78f - 0.24f * i
                val dx = d * 0.05f * i
                addOval(Rect(cx - d / 2 * f + dx, arriba - tapaAlto / 2 * f, cx + d / 2 * f + dx, arriba + tapaAlto / 2 * f))
            }
        }
        private val camisaY = arriba + d * 0.62f
        private val camisa: Path? = ro.camisa?.let {
            Path().apply {
                moveTo(x0 - 1.2f * U, abajo); lineTo(x0 - 1.2f * U, camisaY + 1f * U)
                quadraticTo(cx - d * 0.2f, camisaY - 1.6f * U, cx, camisaY + 0.4f * U)
                quadraticTo(cx + d * 0.25f, camisaY + 1.8f * U, x1 + 1.2f * U, camisaY - 0.4f * U)
                lineTo(x1 + 1.2f * U, abajo); close()
            }
        }
        private val camisaCol = ro.camisa?.let { c ->
            Brush.horizontalGradient(listOf(t.c(c, 0.14f), t.c(c, 0f), t.c(c, -0.2f), t.c(c, -0.36f)), x0 - 1.2f * U, x1 + 1.2f * U)
        }
        private val pliegues = ro.camisa?.let { Path().apply {
            for (i in 0 until 2) { val x = x0 + d * (0.3f + 0.36f * i); moveTo(x, camisaY + 2f * U); quadraticTo(x - 1f * U, camisaY + 10f * U, x + 0.5f * U, abajo) }
        } }
        private val cordelY = if (ro.camisa != null) camisaY + 5f * U else arriba + alto * 0.42f
        private val cordel = Path().apply {
            for (i in 0 until (if (ro.camisa != null) 2 else 1)) {
                val y = cordelY + i * 2.6f * U
                moveTo(x0 - 1.4f * U, y - 0.6f * U); quadraticTo(cx, y + d * 0.16f, x1 + 1.4f * U, y - 0.6f * U)
            }
        }
        private val cordelCol = t.c(P.CORDEL, -0.05f)
        private val cordelSombra = t.s(0.35f)
        private val filoFrio = if (l.oscuro && t.frio > 0.05f) P.GRIETA_HALO.copy(alpha = 0.5f * t.frio) else null
        private val filoCalido = if (l.oscuro) t.filo(0.7f) else t.b(0.4f)
        private val sombra = t.s(0.3f)

        fun DrawScope.pintar() {
            rotate(ro.giro, pivote) {
                // La sombra que echa en lo de atrás, el cuerpo de papiro y, si la lleva, la camisa de lino con sus pliegues.
                drawRect(sombra, Offset(x1 - 0.5f * U, arriba + 3f * U), Size(2.6f * U, abajo - arriba))
                drawRect(cuerpo, Offset(x0, arriba), Size(d, abajo - arriba))
                val cam = camisa
                if (cam != null) {
                    drawPath(cam, camisaCol!!)
                    drawPath(pliegues!!, sombra, style = Stroke(0.7f * U))
                } else {
                    drawLine(fibra.copy(alpha = 0.3f), Offset(x0 + d * 0.3f, arriba + 3f * U), Offset(x0 + d * 0.3f, abajo), 0.5f * U)
                }
                // El cordel que lo ata, y su cabo.
                drawPath(cordel, cordelSombra, style = Stroke(1.5f * U, cap = StrokeCap.Round))
                drawPath(cordel, cordelCol, style = Stroke(1f * U, cap = StrokeCap.Round))
                // La punta enrollada, de cara arriba, con las vueltas del papiro.
                drawOval(tapa, Offset(x0, arriba - tapaAlto / 2), Size(d, tapaAlto))
                drawPath(espiral, fibra, style = Stroke(0.55f * U))
                drawLine(filoCalido, Offset(x0 + 0.7f * U, arriba + tapaAlto * 0.4f), Offset(x0 + 0.7f * U, abajo), 0.9f * U)
                filoFrio?.let { drawLine(it, Offset(x1 - 0.6f * U, arriba), Offset(x1 - 0.6f * U, abajo), 1.1f * U) }
            }
        }
    }

    /** La jarra entera con su tapa en el suelo, para la imagen fija (todo menos el rollo de delante y los destellos). */
    fun DrawScope.jarra(e: EstadoLibreta, s: SitioLibretaArcontes, l: LuzLibretaArcontes, medidor: TextMeasurer) {
        val U = s.U
        val forma = silueta(s)
        sombras(s, l, forma)
        rodete(s, l)
        cuerpo(e, s, l, forma, medidor)
        boca(s, l)
        // Los rollos de dentro (el de delante va en vivo), de atrás hacia delante.
        val dentro = ROLLOS.take(s.rollos).drop(1).sortedBy { it.hondo }
        if (dentro.isNotEmpty()) clipPath(recorteBoca(s)) { dentro.forEach { r -> with(RolloPintado(s, l, r)) { pintar() } } }
        fuera(s, l)
        tapa(s, l)
        if (s.rollos == 0) {
            // Sin hojas: la boca vacía, apenas con el polvo del fondo.
            drawOval(l.t(Offset(s.jx, s.labio)).s(0.2f), Offset(s.jx - s.bocaA * 0.6f, s.labio - 1f * U), Size(s.bocaA * 1.2f, s.bocaB * 1.2f))
        }
    }

    /** La sombra de la jarra en la pared (de día, dentro de la mancha del sol; de noche, la de la lámpara) y en el suelo. */
    private fun DrawScope.sombras(s: SitioLibretaArcontes, l: LuzLibretaArcontes, forma: Path) {
        val U = s.U
        val t = l.t(Offset(s.jx + 40f * U, 160f * U), conSol = false)
        if (!l.oscuro) {
            clipPath(l.camino(l.manchaPared)) {
                // El poyo sale de la pared casi tanto como la jarra: la sombra no le llega (cae en la pared, detrás).
                clipRect(s.poyoIzq, s.poyoAtras, s.w, s.h, ClipOp.Difference) {
                    translate(20f * U, 11f * U) { drawPath(forma, t.s(0.26f)) }
                    translate(23f * U, 13f * U) { drawPath(forma, t.s(0.12f)) }
                }
            }
            // En el suelo: hacia la derecha y un poco atrás, desde el pie.
            val sombra = Path().apply {
                moveTo(s.jx - s.hw * 0.6f, s.pie + 2f * U); lineTo(s.jx + s.hw * 0.9f, s.pie - 5f * U)
                lineTo(s.jx + s.hw * 2.1f, s.suelo + 2f * U); lineTo(s.jx + s.hw * 1.4f, s.pie + 7f * U); close()
            }
            drawPath(sombra, t.s(0.22f))
        } else {
            // La lámpara está a la izquierda y más baja que el hombro: la sombra sube y se agranda en la pared de la derecha.
            translate(30f * U, -6f * U) { drawPath(forma, t.s(0.22f)) }
        }
    }

    /** El rodete de caliza en que se encaja el pie: la cara de arriba, gastada, y el canto picado. */
    private fun DrawScope.rodete(s: SitioLibretaArcontes, l: LuzLibretaArcontes) {
        val U = s.U; val r = s.rodete
        val t = l.t(Offset(s.jx - 20f * U, s.pie), adelante = 40f)
        contactoArcontes(Offset(s.jx + 6f * U, r.bottom + s.rodeteCanto - 1f * U), r.width * 1.08f, 9f * U, t, 0.42f, -1f)
        val canto = Path().apply {
            moveTo(r.left, r.center.y)
            arcTo(Rect(r.left, r.top, r.right, r.bottom), 180f, -180f, false)
            lineTo(r.right, r.center.y + s.rodeteCanto)
            arcTo(Rect(r.left, r.top + s.rodeteCanto, r.right, r.bottom + s.rodeteCanto), 0f, 180f, false)
            close()
        }
        drawPath(canto, Brush.horizontalGradient(listOf(t.c(P.CALIZA, -0.02f), t.c(mezclaRapida(P.CALIZA, P.CALIZA_SOMBRA, 0.5f), -0.12f),
            t.c(P.CALIZA_SOMBRA, -0.3f)), r.left, r.right))
        clipPath(canto) {
            with(RocaEstanteArcontes) { textura(Rect(r.left, r.top, r.right, r.bottom + s.rodeteCanto), if (l.oscuro) 0.6f else 1f, 61f) }
            drawRect(Brush.verticalGradient(listOf(t.s(0f), t.s(0.25f)), r.bottom, r.bottom + s.rodeteCanto), Offset(r.left, r.top), Size(r.width, r.height + s.rodeteCanto))
        }
        drawOval(l.aLoAncho(r.left, r.right, r.center.y, conSol = true) { it.c(mezclaRapida(P.CALIZA, P.CALIZA_SOMBRA, 0.2f), -0.02f) }, r.topLeft, r.size)
        drawArc(t.b(0.5f), 160f, 70f, false, r.topLeft, r.size, style = Stroke(1f * U))
        // La junta donde la jarra se encaja: un anillo hondo junto al pie.
        drawOval(t.s(0.3f), Offset(s.jx - s.hw - 3f * U, r.top + 1.5f * U), Size(2f * s.hw + 6f * U, r.height - 2f * U))
        drawPath(canto, t.s(0.25f), style = Stroke(0.6f * U))
    }

    /** El cuerpo de barro: su modelado de cilindro, el hombro en luz, el letrero de engobe con lo escrito, las estrías y las asas. */
    private fun DrawScope.cuerpo(e: EstadoLibreta, s: SitioLibretaArcontes, l: LuzLibretaArcontes, forma: Path, medidor: TextMeasurer) {
        val U = s.U; val x = s.jx; val hw = s.hw
        val x0 = x - hw - 2f * U; val x1 = x + hw + 2f * U
        val yc = 165f * U
        val ti = l.t(Offset(x - hw * 0.55f, yc), adelante = 25f)
        val tm = l.t(Offset(x, yc), adelante = 25f)
        val td = l.t(Offset(x + hw * 0.6f, yc), adelante = 25f)
        // Las asas, detrás del cuerpo (lo que se ve de ellas sale por los costados).
        listOf(-1f, 1f).forEach { lado ->
            val t = if (lado < 0f) ti else td
            val asa = Path().apply {
                moveTo(x + lado * (hw - 8f * U), 99f * U)
                cubicTo(x + lado * (hw + 4f * U), 98f * U, x + lado * (hw + 6f * U), 111f * U, x + lado * (hw - 4f * U), 113f * U)
            }
            drawPath(asa, t.s(0.4f), style = Stroke(4.6f * U, cap = StrokeCap.Round))
            drawPath(asa, t.c(BARRO, if (lado < 0f) 0.05f else -0.2f), style = Stroke(3.4f * U, cap = StrokeCap.Round))
            drawPath(asa, if (lado < 0f) t.b(0.45f) else t.s(0.3f), style = Stroke(1f * U, cap = StrokeCap.Round))
        }
        // El cuerpo: el claro a la izquierda (la boca de la cueva, o la lámpara), la sombra a la derecha y el rebote en el filo.
        drawPath(forma, Brush.horizontalGradient(
            0f to ti.c(BARRO, 0.04f), 0.1f to ti.c(BARRO, 0.2f), 0.22f to ti.c(BARRO, 0.24f), 0.4f to tm.c(BARRO, 0.06f),
            0.6f to tm.c(BARRO, -0.14f), 0.78f to td.c(BARRO, -0.32f), 0.92f to td.c(BARRO, -0.34f), 1f to td.c(BARRO, -0.2f), startX = x0, endX = x1))
        val letrero = letrero(s)
        clipPath(forma) {
            // El grano del barro (la baldosa de la caliza, suave) y el hombro, que mira arriba y toma más luz; el pie, más hondo.
            with(RocaEstanteArcontes) { textura(Rect(x0, s.labio, x1, s.pie + 6f * U), if (l.oscuro) 0.3f else 0.5f, 17f) }
            drawRect(Brush.verticalGradient(listOf(tm.b(0.34f), tm.b(0f)), s.cuello - 2f * U, s.hombro + 8f * U), Offset(x0, s.cuello - 2f * U), Size(x1 - x0, s.hombro - s.cuello + 10f * U))
            drawRect(Brush.verticalGradient(listOf(tm.s(0f), tm.s(0.3f)), s.pie - 46f * U, s.pie + 4f * U), Offset(x0, s.pie - 46f * U), Size(x1 - x0, 50f * U))
            // Las estrías del torno: surcos muy suaves que dan la vuelta, con su canto claro.
            val estrias = Path()
            var y = s.hombro + 4f * U; var k = 0
            while (y < s.pie - 6f * U) {
                estrias.moveTo(x0, y); estrias.quadraticTo(x, y + 4.5f * U, x1, y)
                y += (7f + 5f * azar(4310, k)) * U; k++
            }
            drawPath(estrias, tm.s(0.12f), style = Stroke(0.8f * U))
            translate(0f, 0.9f * U) { drawPath(estrias, tm.b(0.14f), style = Stroke(0.5f * U)) }
            // El letrero: el engobe crema dado a pincel sobre el barro, en nueve pasadas cortas que siguen la vuelta de la panza y
            // acaban cada una donde se levantó el pincel, con un filo donde la capa es más delgada y unas pinceladas secas a los
            // lados (sin borde ni sombra de etiqueta). Las estrías pasan por debajo: se adivinan a través del engobe.
            val engobe = if (l.oscuro) Brush.horizontalGradient(listOf(ti.etiqueta(ENGOBE), tm.etiqueta(ENGOBE), td.etiqueta(ENGOBE)), letrero.left, letrero.right)
                else Brush.horizontalGradient(listOf(ti.c(ENGOBE, 0.06f), tm.c(ENGOBE), td.c(ENGOBE, -0.1f)), letrero.left, letrero.right)
            val grueso = letrero.height * 0.15f
            val pasadas = Path(); val secas = Path()
            for (i in 0 until 9) {
                val yi = letrero.top + letrero.height * (0.06f + 0.11f * i)
                val xa = letrero.left + 3.6f * U + (azar(4334, i) - 0.5f) * 5f * U
                val xb = letrero.right - 3.6f * U + (azar(4335, i) - 0.5f) * 5f * U
                pasadas.moveTo(xa, yi); pasadas.quadraticTo(x, yi + 6.8f * U, xb, yi)
                // Donde el pincel se levanta, las cerdas secas dejan una raya fina que se sale del cabo.
                for (j in 0 until 2) {
                    val lado = if (j == 0) -1f else 1f
                    val cabo = (if (lado < 0f) xa else xb) + lado * grueso * 0.4f
                    val yb = yi + (azar(4336 + j, i) - 0.5f) * grueso * 0.8f
                    secas.moveTo(cabo - lado * 2f * U, yb); secas.lineTo(cabo + lado * (1.5f + 4.5f * azar(4338 + j, i)) * U, yb + lado * 0.3f * U)
                }
            }
            drawPath(pasadas, engobe, alpha = 0.3f, style = Stroke(grueso + 2.4f * U, cap = StrokeCap.Round))
            drawPath(pasadas, engobe, alpha = 0.93f, style = Stroke(grueso, cap = StrokeCap.Round))
            drawPath(secas, engobe, alpha = 0.45f, style = Stroke(0.7f * U, cap = StrokeCap.Round))
            drawPath(estrias, tm.s(0.05f), style = Stroke(0.8f * U))
            escrito(e, s, l, letrero, medidor, tm)
            // La vuelta, encima de todo (el letrero también se curva): un velo suave de luz a la izquierda y de sombra a la
            // derecha, y el brillo del barro bruñido, angosto.
            drawRect(Brush.horizontalGradient(0f to tm.b(0f), 0.12f to tm.b(0.12f), 0.4f to tm.b(0f), 0.62f to tm.s(0f), 0.86f to tm.s(0.2f), 1f to tm.s(0.1f),
                startX = x0, endX = x1), Offset(x0, s.labio), Size(x1 - x0, s.pie - s.labio + 6f * U))
            drawRect(Brush.horizontalGradient(listOf(ti.b(0f), ti.b(if (l.oscuro) 0.22f else 0.3f), ti.b(0f)), x0 + (x1 - x0) * 0.1f, x0 + (x1 - x0) * 0.24f),
                Offset(x0 + (x1 - x0) * 0.1f, s.cuello + 6f * U), Size((x1 - x0) * 0.14f, s.pie - s.cuello - 20f * U))
            // Dos desconchones y una mancha de los años, abajo.
            for (j in 0 until 2) {
                val o = Offset(x + hw * (if (j == 0) -0.62f else 0.38f), s.pie - (24f + 30f * j) * U)
                drawPath(contornoIrregular(Rect(o.x, o.y, o.x + 6f * U, o.y + 3.4f * U), 4320 + j, 8, 0.25f), tm.c(BARRO, 0.3f).copy(alpha = 0.7f))
            }
            // De noche, el lado de la grieta: un plano frío en el costado derecho (no solo un filo).
            if (l.oscuro) {
                val f = td.frio
                drawRect(Brush.horizontalGradient(listOf(P.GRIETA_HALO.copy(alpha = 0f), P.GRIETA_HALO.copy(alpha = 0.16f * f + 0.04f), mezclaRapida(P.GRIETA_HALO, P.GRIETA, 0.3f).copy(alpha = 0.3f * f + 0.06f)),
                    x + hw * 0.35f, x1), Offset(x + hw * 0.35f, s.labio), Size(x1 - x - hw * 0.35f, s.pie - s.labio + 6f * U))
            }
        }
        // El filo: claro del lado de la luz, hondo del otro.
        drawPath(forma, ti.s(0.32f), style = Stroke(0.8f * U))
    }

    /** Dónde va el letrero en la panza. */
    private fun letrero(s: SitioLibretaArcontes) = s.letrero

    /** Lo escrito a tinta en el letrero: el nombre (en dos renglones si no cabe), una raya doble y la cuenta. */
    private fun DrawScope.escrito(e: EstadoLibreta, s: SitioLibretaArcontes, l: LuzLibretaArcontes, r: Rect, medidor: TextMeasurer, t: TonoArcontes) {
        val U = s.U
        val fondo = if (l.oscuro) t.etiqueta(ENGOBE) else t.c(ENGOBE)
        val tinta = if (l.oscuro) t.tintaSobre(fondo) else P.TINTA
        val ancho = r.width - 8f * U
        val (n1, n2) = partir(medidor, e.nombre, ancho, 14.5f)
        val baja = 2.4f * U
        fun linea(texto: String, y0: Float, y1: Float, tam: Float, peso: FontWeight) {
            val capa = capaEn(medidor, texto, Rect(r.left + 4f * U, y0, r.right - 4f * U, y1), P.LETRA, tinta, tam, peso = peso, minimo = tam * 0.6f) ?: return
            drawText(capa, topLeft = Offset(r.center.x - capa.size.width / 2f, (y0 + y1) / 2f - capa.size.height / 2f))
        }
        if (n2 == null) linea(n1, r.top + 6f * U + baja, r.top + 27f * U + baja, 15f, FontWeight.Bold)
        else {
            linea(n1, r.top + 3f * U + baja, r.top + 19f * U + baja, 14.5f, FontWeight.Bold)
            linea(n2, r.top + 18f * U + baja, r.top + 34f * U + baja, 14.5f, FontWeight.Bold)
        }
        val yr = r.top + 39f * U + baja
        drawLine(tinta.copy(alpha = 0.55f), Offset(r.left + 14f * U, yr), Offset(r.right - 14f * U, yr), 0.7f * U)
        drawLine(tinta.copy(alpha = 0.4f), Offset(r.left + 18f * U, yr + 2f * U), Offset(r.right - 18f * U, yr + 2f * U), 0.5f * U)
        val i = e.cuenta.indexOf(" · ")
        if (i > 0) {
            linea(e.cuenta.substring(0, i), r.top + 43f * U + baja, r.top + 56f * U + baja, 10.5f, FontWeight.Normal)
            linea(e.cuenta.substring(i + 3), r.top + 55f * U + baja, r.top + 68f * U + baja, 10f, FontWeight.Normal)
        } else linea(e.cuenta, r.top + 46f * U + baja, r.top + 64f * U + baja, 10.5f, FontWeight.Normal)
    }

    /** El nombre en un renglón si cabe a [tam]; si no, partido en el espacio más cercano a su mitad. */
    private fun partir(medidor: TextMeasurer, texto: String, ancho: Float, tam: Float): Pair<String, String?> {
        val una = medidor.measure(texto, TextStyle(fontFamily = P.LETRA, fontSize = tam.sp, fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false).size.width
        if (una <= ancho) return texto to null
        val medio = texto.length / 2
        var mejor = -1
        for (i in texto.indices) if (texto[i] == ' ' && (mejor < 0 || abs(i - medio) < abs(mejor - medio))) mejor = i
        return if (mejor <= 0) texto to null else texto.substring(0, mejor) to texto.substring(mejor + 1)
    }

    /** La boca: el canto del labio, en luz por arriba, y el hueco oscuro, con la pared de dentro apenas alumbrada al fondo. */
    private fun DrawScope.boca(s: SitioLibretaArcontes, l: LuzLibretaArcontes) {
        val U = s.U; val x = s.jx
        val t = l.t(Offset(x - 10f * U, s.labio), adelante = 28f)
        val borde = Rect(x - s.bordeA, s.labio - s.bordeB, x + s.bordeA, s.labio + s.bordeB)
        val hueco = Rect(x - s.bocaA, s.labio - s.bocaB, x + s.bocaA, s.labio + s.bocaB)
        drawOval(Brush.horizontalGradient(listOf(t.c(BARRO, 0.32f), t.c(BARRO, 0.14f), t.c(BARRO, -0.12f)), borde.left, borde.right), borde.topLeft, borde.size)
        drawOval(Brush.verticalGradient(listOf(t.c(P.HUECO_HONDO, -0.55f), t.c(BARRO, -0.45f)), hueco.top, hueco.bottom), hueco.topLeft, hueco.size)
        drawArc(t.b(0.6f), 165f, 80f, false, borde.topLeft, borde.size, style = Stroke(0.9f * U))
        drawArc(t.s(0.35f), 15f, 150f, false, hueco.topLeft, hueco.size, style = Stroke(0.8f * U))
    }

    /** Con muchas hojas, los rollos de más que ya no caben: uno tendido junto al pie y, con más, otro recostado en la panza. */
    private fun DrawScope.fuera(s: SitioLibretaArcontes, l: LuzLibretaArcontes) {
        val U = s.U
        if (s.lleno > 0.5f) {
            val a = Offset(s.jx - s.hw - 34f * U, 256f * U); val b = Offset(s.jx - s.hw + 10f * U, 259f * U)
            tendido(a, b, 12f * U, l, P.PAPIRO, LINO)
        }
        if (s.lleno > 0.8f) {
            val pie = Offset(s.jx - s.hw - 20f * U, 257f * U)
            val t = l.t(Offset(pie.x, 210f * U), adelante = 40f)
            rotate(14f, pie) {
                val r = Rect(pie.x - 7f * U, 168f * U, pie.x + 7f * U, pie.y)
                drawRect(t.s(0.3f), Offset(r.right, r.top + 4f * U), Size(3f * U, r.height - 4f * U))
                drawRect(Brush.horizontalGradient(listOf(t.c(ANIL, 0.16f), t.c(ANIL), t.c(ANIL, -0.3f)), r.left, r.right), r.topLeft, r.size)
                drawRect(Brush.horizontalGradient(listOf(t.c(P.PAPIRO, 0.1f), t.c(P.PAPIRO, -0.25f)), r.left, r.right), Offset(r.left + 1f * U, r.top - 6f * U), Size(r.width - 2f * U, 7f * U))
                drawOval(t.c(P.PAPIRO, 0.25f), Offset(r.left + 1f * U, r.top - 8.5f * U), Size(r.width - 2f * U, 5f * U))
                drawOval(t.c(P.FIBRA).copy(alpha = 0.7f), Offset(r.center.x - 2f * U, r.top - 7.2f * U), Size(4f * U, 2.2f * U), style = Stroke(0.5f * U))
                listOf(18f, 21f).forEach { dy -> drawLine(t.c(P.CORDEL, -0.05f), Offset(r.left - 1f * U, r.top + dy * U), Offset(r.right + 1f * U, r.top + dy * U + 1f * U), 1f * U) }
            }
        }
    }

    /** Un rollo tendido en el suelo de [a] a [b] (el extremo de [a], de cara), de grueso [d]. */
    private fun DrawScope.tendido(a: Offset, b: Offset, d: Float, l: LuzLibretaArcontes, papel: Color, camisa: Color) {
        val U = l.s.U
        val t = l.t(Offset((a.x + b.x) / 2, a.y), adelante = 50f)
        drawOval(t.s(0.3f), Offset(a.x - 2f * U, a.y + d * 0.28f), Size(b.x - a.x + 6f * U, d * 0.5f))
        val cuerpo = Path().apply {
            moveTo(a.x, a.y - d / 2); lineTo(b.x, b.y - d / 2); lineTo(b.x, b.y + d / 2); lineTo(a.x, a.y + d / 2); close()
        }
        drawPath(cuerpo, Brush.verticalGradient(listOf(t.c(camisa, 0.2f), t.c(camisa), t.c(camisa, -0.35f)), a.y - d / 2, a.y + d / 2))
        drawLine(t.c(P.CORDEL, -0.05f), Offset(a.x + (b.x - a.x) * 0.55f, a.y - d / 2 - 0.5f * U), Offset(a.x + (b.x - a.x) * 0.55f + 1.5f * U, a.y + d / 2 + 0.5f * U), 1f * U)
        drawOval(t.c(papel, 0.08f), Offset(a.x - d * 0.22f, a.y - d / 2), Size(d * 0.44f, d))
        drawOval(t.c(P.FIBRA).copy(alpha = 0.7f), Offset(a.x - d * 0.12f, a.y - d * 0.3f), Size(d * 0.24f, d * 0.6f), style = Stroke(0.5f * U))
        drawOval(t.c(P.FIBRA).copy(alpha = 0.6f), Offset(a.x - d * 0.05f, a.y - d * 0.12f), Size(d * 0.1f, d * 0.26f), style = Stroke(0.5f * U))
    }

    /** La tapa: el cuenco de barro boca abajo en el suelo, con su pie de anillo arriba, el cordel suelto y el barro del sello partido. */
    private fun DrawScope.tapa(s: SitioLibretaArcontes, l: LuzLibretaArcontes) {
        val U = s.U; val c = s.tapa
        val r = 25f * U; val alto = 15f * U
        val t = l.t(Offset(c.x, c.y - 8f * U), adelante = 60f)
        contactoArcontes(Offset(c.x + 3f * U, c.y + 1f * U), r * 2.4f, 6f * U, t, 0.42f, -1f)
        val cuenco = Path().apply {
            moveTo(c.x - r, c.y)
            cubicTo(c.x - r, c.y - alto * 0.9f, c.x - r * 0.5f, c.y - alto, c.x, c.y - alto)
            cubicTo(c.x + r * 0.5f, c.y - alto, c.x + r, c.y - alto * 0.9f, c.x + r, c.y)
            quadraticTo(c.x, c.y + 4f * U, c.x - r, c.y)
            close()
        }
        drawPath(cuenco, Brush.horizontalGradient(listOf(t.c(BARRO, 0.12f), t.c(BARRO, 0.2f), t.c(BARRO, -0.06f), t.c(BARRO, -0.32f)), c.x - r, c.x + r))
        drawArc(t.b(0.45f), 200f, 55f, false, Offset(c.x - r * 0.85f, c.y - alto * 0.95f), Size(r * 1.4f, alto * 1.6f), style = Stroke(1.1f * U))
        // El pie de anillo del cuenco, arriba.
        drawOval(t.c(BARRO, -0.1f), Offset(c.x - 8f * U, c.y - alto - 3.4f * U), Size(16f * U, 5f * U))
        drawOval(t.c(BARRO, 0.25f), Offset(c.x - 6f * U, c.y - alto - 3f * U), Size(12f * U, 3.4f * U))
        drawOval(t.c(BARRO, -0.25f), Offset(c.x - 4f * U, c.y - alto - 2.4f * U), Size(8f * U, 2f * U))
        drawPath(cuenco, t.s(0.3f), style = Stroke(0.6f * U))
        // El cordel que la ataba, suelto: una vuelta floja alrededor y el cabo en el suelo; y el barro del sello, partido.
        val cuerda = Path().apply {
            moveTo(c.x - r * 0.96f, c.y - 4f * U); quadraticTo(c.x, c.y + 1.6f * U, c.x + r * 0.97f, c.y - 4.5f * U)
            moveTo(c.x + r * 0.9f, c.y - 2f * U); cubicTo(c.x + r * 1.3f, c.y + 3f * U, c.x + r * 1.1f, c.y + 7f * U, c.x + r * 1.7f, c.y + 6f * U)
        }
        drawPath(cuerda, t.s(0.35f), style = Stroke(1.6f * U, cap = StrokeCap.Round))
        drawPath(cuerda, t.c(P.CORDEL, -0.05f), style = Stroke(1.1f * U, cap = StrokeCap.Round))
        val sello = t.c(mezclaRapida(P.BARRO, P.CALIZA_SOMBRA, 0.25f))
        listOf(Offset(c.x + r * 1.78f, c.y + 5.5f * U) to 4330, Offset(c.x + r * 2.05f, c.y + 7.5f * U) to 4331).forEach { (o, sem) ->
            val q = contornoIrregular(Rect(o.x - 3f * U, o.y - 2.2f * U, o.x + 3f * U, o.y + 2.2f * U), sem, 9, 0.22f)
            translate(0.6f * U, 0.8f * U) { drawPath(q, t.s(0.35f)) }
            drawPath(q, sello)
        }
    }

    /** Lo que se pinta en cada dibujo: el rollo de delante (sube al tocar) y los destellos de entre los rollos (crecen). */
    fun DrawScope.enVivo(s: SitioLibretaArcontes, l: LuzLibretaArcontes, v: Vivo, a: Float) {
        val U = s.U
        val r = v.delante
        if (r != null) clipPath(v.boca) { translate(0f, -26f * U * a) { with(r) { pintar() } } }
        val f = v.fuerza * (1f + 0.8f * a) + 0.35f * a
        if (f <= 0.01f) return
        // El halo, que crece al tocar, y el corazón del brillo, entre los rollos junto a la boca: luz que sale de dentro, sin forma.
        drawCircle(v.halo, v.radio * 1.5f, v.brillo, alpha = (0.5f * f).coerceAtMost(1f))
        drawCircle(v.nucleo, v.radio * 0.6f, v.corazon, alpha = (0.7f * f).coerceAtMost(1f))
    }
}
