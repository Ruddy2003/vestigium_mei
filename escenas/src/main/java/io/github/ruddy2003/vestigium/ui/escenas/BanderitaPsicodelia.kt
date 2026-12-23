package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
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
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cubicTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.lineTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Psicodelia: **una prueba de cartel de baile**, de las que David cuelga a secar de una pinza de dibujante, con **el disco del día** en el
 * centro: el emblema del tema. En reposo es sobria, como la ciudad: papel crema, el disco negro con su etiqueta naranja quemado, el marco de
 * arco apenas trazado y, abajo, las letras de bloque, que son manchas y no se leen.
 *
 * **Al mantener el dedo se va imprimiendo, tinta a tinta**, de abajo arriba, como pasa el rasero, y al final el disco se hace sol. Es la idea del
 * tema en chico: una cosa sobria que a veces se vuelve muy psicodélica. Cuatro etapas, una por cada cuarto de [Banderita.dibujar]:
 * 1. **el ultramar**: el campo, dentro del marco de arco;
 * 2. **el magenta**: las bandas que fluyen alrededor del disco;
 * 3. **el bermellón**: las letras, y el aro del disco;
 * 4. **el sol**: del disco salen los rayos, que ondulan y crecen hasta salirse del papel, el registro se corre y el negro se vuelve anillos.
 *
 * **[Diseño propio]**: el tema de pixel no tiene banderita. Sin flores, sin símbolo de la paz, sin ojos y sin letras que se lean. Se
 * distingue del pliego de Art nouveau en que cuelga de una sola pinza, en que lo manda un círculo y en que acaba rompiendo su borde. Los
 * colores son los del cuadro ([ColorPsicodelia]) y la etiqueta, la del disco del tema.
 */
internal object BanderitaPsicodelia : Banderita {
    private val C = ColorPsicodelia
    private val GRABAR = Color(0xFF1E1A3A)
    private val ETIQUETA = Color(0xFFC8662A)
    private val PAPEL_SOMBRA = Color(0xFFCDBB97)
    private val DORSO = Color(0xFFDCCDB0)
    private val ACERO = Color(0xFF8F949C)
    private val ACERO_LUZ = Color(0xFFE2E4E4)
    private val ACERO_OSC = Color(0xFF3B3E48)

    /** El papel: sus bordes; el centro y el radio del disco; de dónde a dónde pasa el rasero. */
    private const val IZQ = 2.4f
    private const val DER = 23.6f
    private const val ARRIBA = 5.6f
    private const val ABAJO = 38.4f
    private val DISCO = Offset(13f, 19.4f)
    private const val RADIO = 7.6f

    override fun DrawScope.dibujar(lleno: Float) {
        val k = size.width / Banderita.ANCHO
        scale(k, k, Offset.Zero) { cartel(lleno.coerceIn(0f, 1f)) }
    }

    private fun DrawScope.cartel(lleno: Float) {
        val hoja = hoja(); val sol = etapa(lleno, 3)
        drawPath(Path().apply { addPath(hoja, Offset(1f, 1.2f)) }, Color.Black.copy(alpha = 0.26f))
        drawPath(hoja, C.TINTA.copy(alpha = 0.6f), style = Stroke(0.8f)); drawPath(hoja, C.PAPEL)
        clipPath(hoja) {
            drawPath(arco(), GRABAR, style = Stroke(0.45f))
            pasada(lleno, 0, C.ULTRAMAR) { drawPath(arco(), C.ULTRAMAR) }
            translate(0.7f * sol, -0.35f * sol) { pasada(lleno, 1, C.MAGENTA) { bandas(lleno) } }
            letras(lleno, sol)
            caida()
        }
        if (sol > 0f) rayos(sol)
        disco(lleno, sol)
        esquina(); pinza()
    }

    /** Cuánto va de la etapa [i] (de 0 a 3): cada una se hace en su cuarto de lo lleno. */
    private fun etapa(lleno: Float, i: Int) = (lleno * 4f - i).coerceIn(0f, 1f)

    /** Una pasada del rasero: la tinta [i] sube de abajo arriba, con su canto de tinta húmeda. */
    private inline fun DrawScope.pasada(lleno: Float, i: Int, tinta: Color, dibujo: DrawScope.() -> Unit) {
        val t = etapa(lleno, i); if (t <= 0f) return
        val y = ABAJO - t * (ABAJO - ARRIBA)
        clipRect(0f, y, Banderita.ANCHO.toFloat(), Banderita.ALTO.toFloat()) { dibujo() }
        if (t < 1f) drawLine(tinta, Offset(IZQ + 1f, y), Offset(DER - 1f, y), 1.1f)
    }

    // ---------------------------------------------------------------- El papel

    /** La hoja, colgada de su pinza: los lados caen un poco hacia dentro y el borde de abajo se comba. */
    private fun hoja(): Path = Path().apply {
        moveTo(IZQ, ARRIBA + 0.7f); cubicTo(6f, ARRIBA + 0.2f, 9.5f, ARRIBA - 0.2f, 13f, ARRIBA - 0.2f); cubicTo(16.5f, ARRIBA - 0.2f, 20f, ARRIBA + 0.2f, DER, ARRIBA + 0.7f)
        cubicTo(DER - 0.5f, 16f, DER + 0.4f, 27f, DER, ABAJO - 4.4f); lineTo(DER - 4.2f, ABAJO)
        cubicTo(15f, ABAJO + 0.5f, 7f, ABAJO - 0.4f, IZQ + 0.1f, ABAJO); cubicTo(IZQ - 0.4f, 27f, IZQ + 0.5f, 16f, IZQ, ARRIBA + 0.7f); close()
    }

    /** El marco de arco del cartel. */
    private fun arco(): Path = Path().apply { moveTo(4.2f, 30f); lineTo(4.2f, 17.6f); cubicTo(4.2f, 11.6f, 8f, 8.2f, 13f, 8.2f); cubicTo(18f, 8.2f, 21.8f, 11.6f, 21.8f, 17.6f); lineTo(21.8f, 30f); close() }

    /** La luz en el papel: arriba a la izquierda, y la sombra abajo a la derecha. */
    private fun DrawScope.caida() = drawRect(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.22f), Color.Transparent, PAPEL_SOMBRA.copy(alpha = 0.4f)), Offset(3f, 6f), Offset(24f, 38f)), Offset(0f, 4f), Size(26f, 36f))

    /** La esquina de abajo, que se levanta. */
    private fun DrawScope.esquina() {
        val a = Offset(DER, ABAJO - 4.4f); val b = Offset(DER - 4.2f, ABAJO); val punta = Offset(DER - 3.9f, ABAJO - 4.1f)
        drawPath(Path().apply { moveTo(a); cubicTo(a + Offset(-1.4f, -0.3f), punta + Offset(1.2f, -0.4f), punta); cubicTo(punta + Offset(-0.5f, 1.2f), b + Offset(-0.3f, -1.4f), b); close() }, DORSO)
        drawLine(PAPEL_SOMBRA, a, b, 0.4f); drawLine(Color.White.copy(alpha = 0.7f), punta + Offset(0.2f, 0.2f), punta + Offset(1.8f, 1.8f), 0.4f, StrokeCap.Round)
    }

    // ---------------------------------------------------------------- Lo impreso

    /** Una vuelta que ondula alrededor del disco. */
    private fun vuelta(r: Float, onda: Float, fase: Float): Path = Path().apply { for (i in 0 until 60) { val g = (2.0 * PI * i / 60).toFloat(); val f = r * (1f + onda * sin(6f * g + fase)); val o = DISCO + Offset(f * cos(g), f * sin(g)); if (i == 0) moveTo(o) else lineTo(o) }; close() }

    /** Las bandas de magenta que se abren alrededor del disco, dentro del marco. */
    private fun DrawScope.bandas(lleno: Float) = clipPath(arco()) { for ((i, r) in listOf(9.7f, 12.7f, 15.7f).withIndex()) drawPath(vuelta(r, 0.05f, 1.2f * i + 5f * lleno), C.MAGENTA, style = Stroke(1.5f)) }

    /** Las letras de bloque: cinco bultos que llenan su banda y no se leen. De tinta de grabar en reposo; de bermellón, con su canto, ya impresas. */
    private fun DrawScope.letras(lleno: Float, sol: Float) {
        fun forma(sube: Float) = Path().apply {
            for (j in 0..4) { val x0 = 4.3f + 3.54f * j; val x1 = x0 + 3.1f; fun y(x: Float) = 0.7f * sin(x * 0.55f + 1.2f) - sube * 0.5f * sin(x * 0.9f)
                moveTo(x0, 32.2f + y(x0)); cubicTo(x0 + 0.8f, 31.2f + y(x0), x1 - 0.8f, 31.2f + y(x1), x1, 32.2f + y(x1)); lineTo(x1 - 0.35f, 34f + y(x1)); lineTo(x1, 36.1f)
                cubicTo(x1 - 0.8f, 36.8f, x0 + 0.8f, 36.8f, x0, 36.1f); lineTo(x0 + 0.35f, 34f + y(x0)); close() } }
        drawPath(forma(sol), GRABAR)
        pasada(lleno, 2, C.BERMELLON) { translate(-0.45f - 0.3f * sol, -0.35f) { drawPath(forma(sol), C.BERMELLON) } }
        for (j in 0..4) { val x = 5.85f + 3.54f * j; drawLine(C.PAPEL, Offset(x, 33.2f), Offset(x + if (j % 2 == 0) 0.2f else -0.3f, 34.7f), 0.55f, StrokeCap.Round) }
    }

    /** El disco: el negro con sus surcos, la etiqueta y su agujero. Con el bermellón le sale un aro; hecho sol, sus surcos son anillos de tinta. */
    private fun DrawScope.disco(lleno: Float, sol: Float) {
        val aro = etapa(lleno, 2)
        drawCircle(C.PAPEL, RADIO + 0.75f, DISCO); drawCircle(GRABAR, RADIO, DISCO)
        for (r in listOf(6.6f, 5.7f, 4.8f)) drawCircle(C.PAPEL.copy(alpha = 0.34f), r, DISCO, style = Stroke(0.22f))
        // El brillo de los surcos, en dos cuñas.
        for (g in listOf(-0.9f, 2.24f)) drawPath(Path().apply { moveTo(DISCO + Offset(cos(g - 0.2f), sin(g - 0.2f)) * 3.8f); lineTo(DISCO + Offset(cos(g - 0.2f), sin(g - 0.2f)) * 7.2f); lineTo(DISCO + Offset(cos(g + 0.2f), sin(g + 0.2f)) * 7.2f); lineTo(DISCO + Offset(cos(g + 0.2f), sin(g + 0.2f)) * 3.8f); close() }, C.PAPEL.copy(alpha = 0.3f * (1f - sol)))
        if (aro > 0f) drawArc(C.BERMELLON, 90f - 180f * aro, 360f * aro, false, DISCO - Offset(RADIO, RADIO), Size(2f * RADIO, 2f * RADIO), style = Stroke(1.3f))
        if (sol > 0f) for ((r, tinta) in listOf(6.4f to C.PAPEL, 5.4f to C.MAGENTA)) drawCircle(tinta, r * sol, DISCO)
        drawCircle(C.PAPEL, 3.7f, DISCO); drawCircle(if (aro >= 1f) C.BERMELLON else ETIQUETA, 3.1f, DISCO); drawCircle(C.PAPEL, 1.5f, DISCO); drawCircle(GRABAR, 0.6f, DISCO)
    }

    /** El sol: el disco con doce rayos anchos que ondulan y crecen con [sol]; [mas], lo que se agranda la forma; [giro], cuánto está girada. */
    private fun llamas(sol: Float, largo: Float, mas: Float, giro: Float): Path = Path().apply {
        val n = 12; val base = RADIO + 0.4f
        for (j in 0 until n) for (i in 0..11) {
            // Cada rayo sube por un lado, acaba en punta y baja por el otro; la punta se tuerce.
            val u = if (i < 6) i / 6f else 2f - i / 6f; val lado = if (i < 6) -1f else 1f; val r = base + mas + (largo + mas) * sol * u
            val a = (2.0 * PI * j / n).toFloat() + giro + lado * (0.262f + 0.03f * mas) * (1f - u) * (1f - 0.35f * u) + 0.3f * sol * sin(2.6f * u) * u
            val o = DISCO + Offset((base + mas + (r - base - mas) * 0.86f) * cos(a), r * sin(a)); if (j == 0 && i == 0) moveTo(o) else lineTo(o)
        }
        close()
    }

    /** Los rayos: detrás, los de papel; delante, los de bermellón, con el canto de la tinta de grabar. A los lados se salen de la hoja. */
    private fun DrawScope.rayos(sol: Float) {
        drawPath(llamas(sol, 4.6f, 0.55f, 0.262f), GRABAR); drawPath(llamas(sol, 4.6f, 0f, 0.262f), C.PAPEL)
        drawPath(llamas(sol, 5f, 0.6f, 0f), GRABAR); drawPath(llamas(sol, 5f, 0f, 0f), C.BERMELLON)
    }

    // ---------------------------------------------------------------- La pinza

    /** La pinza de dibujante, de acero y chica: el alambre del que cuelga, el lomo, la boca que muerde el papel y su brillo. */
    private fun DrawScope.pinza() {
        drawLine(ACERO_OSC, Offset(13f, 0f), Offset(13f, 1.4f), 0.8f); drawCircle(ACERO_OSC, 1.15f, Offset(13f, 2.1f), style = Stroke(0.95f)); drawCircle(ACERO_LUZ, 1.15f, Offset(13f, 2.1f), style = Stroke(0.35f))
        val f = Path().apply { moveTo(11.3f, 3.2f); lineTo(14.7f, 3.2f); lineTo(16f, 6.6f); lineTo(10f, 6.6f); close() }
        translate(0.4f, 0.7f) { drawPath(f, Color.Black.copy(alpha = 0.3f)) }
        drawPath(f, Brush.verticalGradient(listOf(ACERO_LUZ, ACERO, ACERO_OSC), 3f, 6.8f)); drawPath(f, ACERO_OSC, style = Stroke(0.35f))
        drawLine(ACERO_LUZ, Offset(11.7f, 3.9f), Offset(10.9f, 5.9f), 0.45f, StrokeCap.Round); drawLine(ACERO_OSC, Offset(10f, 6.6f), Offset(16f, 6.6f), 0.6f)
    }
}
