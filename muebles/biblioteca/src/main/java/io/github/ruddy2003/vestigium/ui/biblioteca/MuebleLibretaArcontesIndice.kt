package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import io.github.ruddy2003.vestigium.ui.muebles.sombraMueble

/**
 * Los caminos y los degradados de una pestaña, armados una vez por tamaño: el rollo vestido (el papiro arriba, donde va el día, y
 * la camisa de lino teñida del ánimo abajo, con el cordel) y el rollo desnudo, más delgado, de los días sin ánimo.
 */
private class FormasPestanaArcontes(val w: Float, val h: Float, u: Float) {
    /** El rollo vestido: sus lados, el medio de su punta de arriba (y el alto de ese óvalo), su pie y donde empieza la camisa. */
    private val x0 = 5.5f * u; private val x1 = w - 5.5f * u
    private val arriba = 4.8f * u; private val capa = 4.4f * u
    private val abajo = h - 3.6f * u
    private val camisaY = 31f * u
    /** El papiro del rollo vestido: un rectángulo (la camisa le tapa el pie). */
    val papiro = Rect(x0, arriba, x1, camisaY + 2f * u)
    val tapa = Rect(x0, arriba - capa / 2, x1, arriba + capa / 2)
    val espiral = espiral(tapa)
    /** Las fibras del papiro, de lado a lado, poco marcadas. */
    val fibras = Path().apply { for (y in listOf(16f, 22f, 27.5f)) { moveTo(x0 + 2f * u, y * u); lineTo(x1 - 3f * u, y * u + 0.4f * u) } }
    /** La camisa de lino: más ancha que el rollo, con el doblez de arriba ondulado y el pie redondo. */
    val camisa = Path().apply {
        val a = x0 - 2f * u; val b = x1 + 2f * u
        moveTo(a, camisaY + 0.6f * u)
        quadraticTo(a + (b - a) * 0.3f, camisaY - 1.6f * u, (a + b) / 2, camisaY + 0.3f * u)
        quadraticTo(a + (b - a) * 0.75f, camisaY + 1.8f * u, b, camisaY - 0.4f * u)
        lineTo(b, abajo - 0.5f * u)
        quadraticTo((a + b) / 2, abajo + 3.6f * u, a, abajo - 0.5f * u)
        close()
    }
    val doblez = Path().apply {
        val a = x0 - 2f * u; val b = x1 + 2f * u
        moveTo(a, camisaY + 0.6f * u)
        quadraticTo(a + (b - a) * 0.3f, camisaY - 1.6f * u, (a + b) / 2, camisaY + 0.3f * u)
        quadraticTo(a + (b - a) * 0.75f, camisaY + 1.8f * u, b, camisaY - 0.4f * u)
    }
    val pliegues = Path().apply {
        listOf(0.3f, 0.62f).forEach { f -> val x = x0 + (x1 - x0) * f; moveTo(x, camisaY + 2f * u); quadraticTo(x - 1.2f * u, camisaY + 12f * u, x + 0.6f * u, abajo) }
    }
    /** El cordel: dos vueltas paralelas en lo alto de la camisa (nunca en aspa), el nudo a la derecha y su cabo. */
    val cordel = Path().apply {
        for (i in 0 until 2) {
            val y = camisaY + (4.6f + 2.8f * i) * u
            moveTo(x0 - 2.6f * u, y - 0.6f * u); quadraticTo((x0 + x1) / 2, y + 2.2f * u, x1 + 2.6f * u, y - 0.6f * u)
        }
        moveTo(x1 - 3f * u, camisaY + 6.6f * u); quadraticTo(x1 + 1f * u, camisaY + 11f * u, x1 - 1f * u, camisaY + 15f * u)
    }
    val nudo = Offset(x1 - 3.2f * u, camisaY + 6.4f * u)
    val sombraVestido = Path().apply { addRect(papiro); addPath(camisa) }
    /** La vuelta de la camisa en dos franjas lisas (el claro a la izquierda, la sombra a la derecha), con su pie redondo. */
    val camisaLuz = banda(x0 - 2f * u, x1 + 2f * u, 0.04f, 0.26f, camisaY + 1.8f * u, abajo, u)
    val camisaSombra = banda(x0 - 2f * u, x1 + 2f * u, 0.66f, 1f, camisaY + 1.2f * u, abajo, u)

    /** El rollo desnudo (sin ánimo): más delgado, sin camisa, con un cordel solo. */
    private val d0 = 10f * u; private val d1 = w - 10f * u
    val desnudo = cilindro(d0, d1, arriba, abajo, u)
    val desnudoTapa = Rect(d0, arriba - capa / 2, d1, arriba + capa / 2)
    val desnudoEspiral = espiral(desnudoTapa)
    val desnudoFibras = Path().apply { for (y in listOf(16f, 22f, 27.5f, 35f, 46f)) { moveTo(d0 + 2f * u, y * u); lineTo(d1 - 2.5f * u, y * u + 0.4f * u) } }
    val desnudoCordel = Path().apply {
        val y = 39f * u
        moveTo(d0 - 0.8f * u, y - 0.4f * u); quadraticTo((d0 + d1) / 2, y + 2f * u, d1 + 0.8f * u, y - 0.4f * u)
        moveTo(d1 - 2f * u, y + 0.6f * u); quadraticTo(d1 + 3f * u, y + 5f * u, d1 + 1f * u, y + 10f * u)
        moveTo(d1 - 2f * u, y + 0.6f * u); quadraticTo(d1 + 5f * u, y + 3f * u, d1 + 5.5f * u, y + 7.5f * u)
    }
    val desnudoNudo = Offset(d1 - 2f * u, 39.4f * u)
    val desnudoLuz = banda(d0, d1, 0.06f, 0.28f, arriba + capa * 0.4f, abajo, u)
    val desnudoSombra = banda(d0, d1, 0.66f, 1f, arriba + capa * 0.4f, abajo, u)

    /** Dónde van la letra de la semana y el número del día, en el papiro. */
    val cajaSemana = Rect(x0, 6.4f * u, x1, 15f * u)
    val cajaDia = Rect(x0 - 1f * u, 13.6f * u, x1 + 1f * u, 31.4f * u)

    /** La vuelta del papiro de arriba, de día y de noche (una vez por tamaño; sobre un rectángulo, que pesa poco). */
    val vuelta = arrayOf(vuelta(x0, x1, false), vuelta(x0, x1, true))

    private fun vuelta(a: Float, b: Float, oscuro: Boolean): Brush = Brush.horizontalGradient(
        0f to (if (oscuro) PaletaArcontes.LLAMA.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.26f)),
        0.18f to (if (oscuro) PaletaArcontes.LLAMA.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.18f)),
        0.45f to Color.Transparent,
        0.78f to (if (oscuro) PaletaArcontes.NOCHE.copy(alpha = 0.32f) else Color(0xFF2A2436).copy(alpha = 0.18f)),
        1f to (if (oscuro) PaletaArcontes.NOCHE.copy(alpha = 0.5f) else Color(0xFF2A2436).copy(alpha = 0.32f)),
        startX = a, endX = b)

    private fun cilindro(a: Float, b: Float, arriba: Float, abajo: Float, u: Float) = Path().apply {
        moveTo(a, arriba); lineTo(b, arriba); lineTo(b, abajo)
        quadraticTo((a + b) / 2, abajo + 3.4f * u, a, abajo); close()
    }

    /**
     * Una franja de [f0] a [f1] (partes del ancho de [a] a [b]) de un cilindro, de [arriba] hasta su pie redondo (el mismo arco de
     * [cilindro] y de la camisa: un trozo de la misma curva, por de Casteljau).
     */
    private fun banda(a: Float, b: Float, f0: Float, f1: Float, arriba: Float, abajo: Float, u: Float) = Path().apply {
        val xa = a + (b - a) * f0; val xb = a + (b - a) * f1
        fun y(x: Float): Float { val t = (x - a) / (b - a); return abajo - 0.5f * u + 2f * t * (1f - t) * 4.1f * u }
        moveTo(xa, arriba); lineTo(xb, arriba); lineTo(xb, y(xb))
        // De xb a xa por la curva del pie: el trozo de una cuadrática es otra cuadrática.
        val ta = (xa - a) / (b - a); val tb = (xb - a) / (b - a)
        val cy = (abajo - 0.5f * u) + (tb + ta - 2f * ta * tb) * 4.1f * u
        quadraticTo((xa + xb) / 2, cy, xa, y(xa))
        close()
    }

    private fun espiral(r: Rect) = Path().apply {
        for (i in 0 until 3) {
            val f = 0.76f - 0.24f * i
            val dx = r.width * 0.05f * i
            addOval(Rect(r.center.x - r.width / 2 * f + dx, r.center.y - r.height / 2 * f, r.center.x + r.width / 2 * f + dx, r.center.y + r.height / 2 * f))
        }
    }
}

/**
 * El índice de la libreta de Arcontes: cada día, una hoja de papiro enrollada y de pie, como las de la jarra. Arriba, el papiro
 * con la letra de la semana y el número del día a tinta, en la letra de la casa; abajo, la camisa de lino teñida del ánimo (los
 * mismos tintes de la biblioteca: el añil, la caliza tostada y el ocre), atada con dos vueltas de cordel, que llena más de un
 * tercio de la pestaña. Sin ánimo, el rollo desnudo: más delgado, sin camisa y con su cordel solo (la forma lo dice, no solo el
 * color). De noche, el papiro más apagado y la camisa alumbrada por la lámpara, con su filo claro arriba.
 */
internal object IndiceLibretaArcontes {
    private val P = PaletaArcontes
    private var formas: FormasPestanaArcontes? = null

    private fun formas(w: Float, h: Float, u: Float): FormasPestanaArcontes =
        formas?.takeIf { it.w == w && it.h == h } ?: FormasPestanaArcontes(w, h, u).also { formas = it }

    /**
     * El tono de una pestaña, uno por modo: de día, la luz de en medio; de noche, la de la lámpara. De noche el papiro de arriba
     * queda más apagado (lejos de la llama) para que mande la camisa del ánimo, que sí está alumbrada ([camisaNoche]).
     */
    private val tonos = arrayOf(TonoArcontes(AireArcontes(false, false), 0f, 0f, 0.45f, 0f, false),
        TonoArcontes(AireArcontes(true, false), 0.78f, 0f, 0f, 0f, false))
    private val papiroNoche = TonoArcontes(AireArcontes(true, false), 0.6f, 0f, 0f, 0f, false)
    private val papeles = arrayOf(tonos[0].c(P.PAPIRO), papiroNoche.etiqueta(P.PAPIRO))
    private val tapas = arrayOf(tonos[0].c(P.PAPIRO, 0.3f), papiroNoche.etiqueta(mezclaRapida(P.PAPIRO, Color.White, 0.3f)))
    private val tintas = arrayOf(P.TINTA, tonos[1].tintaSobre(papeles[1]))
    private val fibras = arrayOf(P.FIBRA.copy(alpha = 0.32f), papiroNoche.c(P.FIBRA).copy(alpha = 0.4f))
    private val espirales = arrayOf(P.FIBRA.copy(alpha = 0.75f), papiroNoche.c(P.FIBRA, -0.2f).copy(alpha = 0.8f))
    private val cordeles = arrayOf(tonos[0].c(P.CORDEL, -0.22f), tonos[1].c(P.CORDEL, -0.1f))
    private val sombras = arrayOf(sombraMueble(0.3f), Color.Black.copy(alpha = 0.5f))
    private val hondos = arrayOf(Color(0xFF2A2436).copy(alpha = 0.32f), Color.Black.copy(alpha = 0.3f))
    private val luces = arrayOf(Color.White.copy(alpha = 0.32f), P.LLAMA.copy(alpha = 0.26f))
    /** El filo de arriba de la camisa: de día, la luz; de noche, el de la lámpara, claro, que la despega del fondo. */
    private val filos = arrayOf(Color.White.copy(alpha = 0.32f), P.LLAMA_HALO.copy(alpha = 0.8f))

    /**
     * La camisa de noche: el mismo tinte del día alumbrado por la lámpara (un poco más cálido y un paso más claro), no hundido,
     * para que los cinco ánimos se distingan también en la reja oscura.
     */
    private fun camisaNoche(t: Color): Color {
        val r = (t.red * 1.04f).coerceAtMost(1f); val g = t.green; val b = t.blue * 0.92f
        return Color(r + (1f - r) * 0.1f, g + (1f - g) * 0.1f, b + (1f - b) * 0.1f, t.alpha)
    }

    /** Los textos ya medidos (el color se pone al pintar); se vacían si cambian la escala o el tamaño de la pestaña. */
    private val medidas = HashMap<String, TextLayoutResult>()
    private val claveMedidas = FloatArray(3)

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, tinta: Color, tam: Float, peso: FontWeight) {
        val k = claveMedidas
        val ancho = formas?.w ?: 0f
        if (k[0] != density || k[1] != fontScale || k[2] != ancho) { medidas.clear(); k[0] = density; k[1] = fontScale; k[2] = ancho }
        val clave = "$tam:$texto"
        val capa = medidas[clave] ?: (capaEn(medidor, texto, caja, P.LETRA, tinta, tam, peso = peso, minimo = tam * 0.55f) ?: return).also { medidas[clave] = it }
        drawText(capa, color = tinta, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    fun DrawScope.pestana(e: EstadoPestana, medidor: TextMeasurer, oscuro: Boolean) {
        val u = density
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val f = formas(w, h, u)
        val m = if (oscuro) 1 else 0
        val tono = tonos[m]
        val tinte = tonoDeDiaArcontes(e.tono, oscuro)
        val ancho = 0.6f * u
        if (tinte != null) {
            // El rollo vestido: la sombra, el papiro con sus fibras y su vuelta, la punta enrollada.
            translate(0.9f * u, 1.3f * u) { drawPath(f.sombraVestido, sombras[m]) }
            drawRect(papeles[m], f.papiro.topLeft, f.papiro.size)
            drawPath(f.fibras, fibras[m], style = Stroke(ancho))
            drawRect(f.vuelta[m], f.papiro.topLeft, f.papiro.size)
            drawOval(tapas[m], f.tapa.topLeft, f.tapa.size)
            drawPath(f.espiral, espirales[m], style = Stroke(0.5f * u))
            // La camisa del color del ánimo, con su vuelta, sus pliegues y el doblez de arriba en luz.
            drawPath(f.camisa, if (oscuro) camisaNoche(tinte) else tono.animo(tinte))
            drawPath(f.camisaLuz, luces[m])
            drawPath(f.camisaSombra, hondos[m])
            drawPath(f.pliegues, hondos[m], style = Stroke(0.8f * u))
            drawPath(f.doblez, filos[m], style = Stroke((if (oscuro) 1.1f else 0.9f) * u))
            // El cordel, con su nudo.
            drawPath(f.cordel, cordeles[m], style = Stroke(1.2f * u, cap = StrokeCap.Round))
            drawCircle(cordeles[m], 1.5f * u, f.nudo)
        } else {
            // Sin ánimo: el rollo desnudo, más delgado, atado con un cordel solo.
            translate(0.9f * u, 1.3f * u) { drawPath(f.desnudo, sombras[m]) }
            drawPath(f.desnudo, papeles[m])
            drawPath(f.desnudoFibras, fibras[m], style = Stroke(ancho))
            drawPath(f.desnudoLuz, luces[m])
            drawPath(f.desnudoSombra, hondos[m])
            drawOval(tapas[m], f.desnudoTapa.topLeft, f.desnudoTapa.size)
            drawPath(f.desnudoEspiral, espirales[m], style = Stroke(0.5f * u))
            drawPath(f.desnudoCordel, cordeles[m], style = Stroke(1.1f * u, cap = StrokeCap.Round))
            drawCircle(cordeles[m], 1.4f * u, f.desnudoNudo)
        }
        texto(medidor, e.semana, f.cajaSemana, tintas[m], 8f, FontWeight.Bold)
        texto(medidor, e.dia, f.cajaDia, tintas[m], 17f, FontWeight.Bold)
    }
}
