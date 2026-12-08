package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cubicTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.lineTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo

/**
 * Art nouveau: **un pliego de cartel colgado a secar** de dos pinzas de madera, en el brazo de hierro que el cuadro tiene
 * arriba a la izquierda, contra la piedra de la casa del taller («los cuelga a secar», el oficio de Marguerite). Papel
 * crema, con su caída (se tensa en las pinzas y se comba entre ellas) y la esquina de abajo que se levanta y enseña el
 * dorso. Lo impreso es un dibujo propio, a la manera del cartel de 1900: **un iris con su tallo en línea de látigo**, su
 * capullo y sus hojas de espada, sobre un fondo de oro pálido en arco, dentro de **un marco de tallos** que suben por los
 * lados y se cruzan arriba en dos rizos. Sin figura humana, sin halo, sin letras, nada de Mucha.
 *
 * **Al mantener el dedo recibe sus tintas una a una, como en la prensa**, cada una de abajo arriba, como pasa el rodillo:
 * vacío es el papel con el dibujo a lápiz apenas; luego el amarillo (el oro pálido del fondo y las barbas del iris), el
 * salvia (los tallos, las hojas, la tierra), el violeta (los pétalos y el capullo) y, al final, **el trazo oscuro** de la
 * tinta de la prensa, que lo cierra. Lleno, que es como sale en Hoy los días especiales, es el cartel terminado.
 *
 * **[Diseño propio]**: el tema de pixel no tiene banderita. Los colores son los de la guía (`docs/diseno/temas/nouveau.md`:
 * el papel crema, el oro pálido #D9BE7A y la lengua amarilla #E2B84A, el salvia #8FA67E y su sombra #5F7A55, el iris
 * #7E5FA6, la tinta de la prensa #2A2530). Sin rojo (es color de cartel, pero no hace falta) ni marcas de registro: a este
 * tamaño las crucecitas se leían como signos. Contra la piedra de día lo despegan su sombra en la piedra y el canto; de
 * noche, el claro del papel.
 *
 * El brazo de hierro del cuadro cruza el recuadro de la banderita a y ≈ 12,6 (`TallerNouveau.brazo`): el pliego cuelga de
 * ahí, con el borde de arriba sobre la barra y las pinzas montadas en ella; lo de encima del recuadro queda vacío.
 */
internal object BanderitaNouveau : Banderita {
    private val PAPEL = Color(0xFFF4ECD8)
    private val PAPEL_LUZ = Color(0xFFFCF8EE)
    private val PAPEL_SOMBRA = Color(0xFFC9BB9C)
    private val CANTO = Color(0xFF8C7A5C)
    private val DORSO = Color(0xFFE7DEC9)
    private val DORSO_LUZ = Color(0xFFF6F0E2)
    private val DORSO_OSC = Color(0xFFBCAF93)
    private val LAPIZ = Color(0xFF8A8690)
    private val ORO = Color(0xFFE3C982)
    private val AMARILLO = Color(0xFFE2B84A)
    private val SALVIA = Color(0xFF8FA67E)
    private val SALVIA_OSC = Color(0xFF5F7A55)
    private val IRIS = Color(0xFF7E5FA6)
    private val IRIS_OSC = Color(0xFF5E4488)
    private val IRIS_CLARO = Color(0xFFA48BCB)
    private val TINTA = Color(0xFF2A2530)
    private val MADERA = Color(0xFFC9A56E)
    private val MADERA_LUZ = Color(0xFFEAD3A4)
    private val MADERA_OSC = Color(0xFF8C6A3E)
    private val MUELLE = Color(0xFF6E7276)
    private val MUELLE_LUZ = Color(0xFFC6CACE)

    /** El pliego: sus bordes (el de arriba, sobre la barra del brazo), y dónde lo sujetan las pinzas. */
    private const val IZQ = 1.7f
    private const val DER = 24.3f
    private const val ARRIBA = 11.2f
    private const val ABAJO = 38.6f
    private val PINZAS = listOf(4.5f, 21.5f)

    /** La esquina que se levanta: el doblez va de [DOBLA_ABAJO] (en el borde de abajo) a [DOBLA_LADO] (en el de la derecha). */
    private val DOBLA_ABAJO = Offset(18.4f, 38.7f)
    private val DOBLA_LADO = Offset(24.35f, 32.8f)
    private val PUNTA = Offset(19.3f, 33.6f)

    /** Hasta dónde llega lo impreso, de abajo arriba: lo que va subiendo cada pasada de tinta. */
    private const val IMPRESO_ABAJO = 36.6f
    private const val IMPRESO_ARRIBA = 12.0f

    override fun DrawScope.dibujar(lleno: Float) {
        val k = size.width / Banderita.ANCHO
        scale(k, k, Offset.Zero) { pliego(lleno.coerceIn(0f, 1f)) }
    }

    private fun DrawScope.pliego(lleno: Float) {
        val frente = frente(); val dobla = esquina()
        // La sombra en la piedra: la que despega el papel de la fachada, de día clara y de noche azul.
        val silueta = Path().apply { addPath(frente); addPath(dobla) }
        drawPath(Path().apply { addPath(silueta, Offset(1.0f, 1.25f)) }, Color.Black.copy(alpha = 0.22f))
        drawPath(Path().apply { addPath(silueta, Offset(0.45f, 0.6f)) }, Color.Black.copy(alpha = 0.2f))
        drawPath(frente, PAPEL)
        clipPath(frente) {
            lapiz()
            pasada(lleno, 0) { amarillo() }
            pasada(lleno, 1) { salvia() }
            pasada(lleno, 2) { violeta() }
            pasada(lleno, 3) { clave() }
            caida()
        }
        doblez(dobla)
        for (x in PINZAS) pinza(x)
    }

    /** Una pasada de la prensa: la tinta [i] (de 0 a 3) sube de abajo arriba mientras [lleno] va de i/4 a (i + 1)/4. */
    private inline fun DrawScope.pasada(lleno: Float, i: Int, tinta: DrawScope.() -> Unit) {
        val c = (lleno * 4f - i).coerceIn(0f, 1f)
        if (c <= 0f) return
        val y = IMPRESO_ABAJO - c * (IMPRESO_ABAJO - IMPRESO_ARRIBA)
        clipRect(0f, y, Banderita.ANCHO.toFloat(), Banderita.ALTO.toFloat()) { tinta() }
    }

    // ---------------------------------------------------------------- El papel

    /** La cara del pliego, sin la esquina que se levanta: tenso en las pinzas, combado entre ellas, los lados con su caída. */
    private fun frente(): Path = Path().apply {
        moveTo(IZQ + 0.1f, ARRIBA + 0.3f)
        cubicTo(2.6f, ARRIBA + 0.05f, 3.6f, ARRIBA - 0.2f, PINZAS[0], ARRIBA - 0.2f)
        cubicTo(9.5f, ARRIBA + 0.35f, 16.5f, ARRIBA + 0.35f, PINZAS[1], ARRIBA - 0.2f)
        cubicTo(22.6f, ARRIBA - 0.2f, 23.6f, ARRIBA + 0.05f, DER, ARRIBA + 0.35f)
        cubicTo(24.0f, 19.5f, 24.6f, 26.5f, DOBLA_LADO.x, DOBLA_LADO.y)
        lineTo(DOBLA_ABAJO)
        cubicTo(12.6f, 38.95f, 6.4f, 38.3f, IZQ + 0.2f, ABAJO - 0.1f)
        cubicTo(2.2f, 30.5f, 1.4f, 20.5f, IZQ + 0.1f, ARRIBA + 0.3f)
        close()
    }

    /** La esquina que se levanta: el dorso del papel, enrollado, entre el doblez y su punta. */
    private fun esquina(): Path = Path().apply {
        moveTo(DOBLA_ABAJO)
        cubicTo(DOBLA_ABAJO + Offset(-0.7f, -1.7f), PUNTA + Offset(-0.9f, 1.5f), PUNTA)
        cubicTo(PUNTA + Offset(1.7f, -0.8f), DOBLA_LADO + Offset(-1.6f, -0.1f), DOBLA_LADO)
        close()
    }

    /**
     * La caída del papel: la luz arriba a la izquierda y la sombra abajo a la derecha (se comba hacia fuera), el bulto de la
     * barra bajo el borde de arriba, los dos pliegues de tensión que bajan de las pinzas y el canto de la derecha y de abajo.
     */
    private fun DrawScope.caida() {
        drawRect(Brush.linearGradient(listOf(PAPEL_LUZ.copy(alpha = 0.28f), Color.Transparent, PAPEL_SOMBRA.copy(alpha = 0.42f)), Offset(2f, 12f), Offset(25f, 38f)))
        drawLine(PAPEL_LUZ.copy(alpha = 0.55f), Offset(IZQ, ARRIBA + 0.75f), Offset(DER, ARRIBA + 0.75f), 0.45f)
        drawRect(Brush.verticalGradient(listOf(PAPEL_SOMBRA.copy(alpha = 0.35f), Color.Transparent), ARRIBA + 1.5f, ARRIBA + 3.4f), Offset(0f, ARRIBA + 1.5f), androidx.compose.ui.geometry.Size(26f, 1.9f))
        for ((x, hacia) in listOf(PINZAS[0] to 1f, PINZAS[1] to -1f)) {
            val a = Offset(x + 0.6f * hacia, ARRIBA + 1.2f); val b = Offset(x + 3.6f * hacia, ARRIBA + 6.2f)
            val pliegue = Path().apply { moveTo(a); cubicTo(a + Offset(1f * hacia, 1.8f), b + Offset(-0.8f * hacia, -1.6f), b) }
            drawPath(pliegue, PAPEL_SOMBRA.copy(alpha = 0.3f), style = Stroke(0.8f, cap = StrokeCap.Round))
            drawPath(Path().apply { addPath(pliegue, Offset(-0.4f * hacia, 0.1f)) }, PAPEL_LUZ.copy(alpha = 0.3f), style = Stroke(0.26f, cap = StrokeCap.Round))
        }
        val canto = Path().apply {
            moveTo(DER, ARRIBA + 0.35f); cubicTo(24.0f, 19.5f, 24.6f, 26.5f, DOBLA_LADO.x, DOBLA_LADO.y)
            moveTo(DOBLA_ABAJO); cubicTo(12.6f, 38.95f, 6.4f, 38.3f, IZQ + 0.2f, ABAJO - 0.1f)
        }
        drawPath(canto, CANTO.copy(alpha = 0.55f), style = Stroke(0.5f))
    }

    /** El dorso de la esquina levantada, con la sombra que deja en la cara y la luz en el lomo del doblez. */
    private fun DrawScope.doblez(dobla: Path) {
        clipPath(frente()) { drawPath(dobla, Color.Black.copy(alpha = 0.16f), style = Stroke(1.2f)) }
        val pie = (DOBLA_ABAJO + DOBLA_LADO) / 2f
        drawPath(dobla, Brush.linearGradient(listOf(DORSO_LUZ, DORSO, DORSO_OSC), pie, PUNTA))
        drawLine(DORSO_LUZ, DOBLA_ABAJO + Offset(0.3f, -0.3f), DOBLA_LADO + Offset(-0.3f, 0.3f), 0.35f, StrokeCap.Round)
        drawPath(dobla, CANTO.copy(alpha = 0.5f), style = Stroke(0.25f))
    }

    // ---------------------------------------------------------------- Lo impreso

    /** El fondo en arco, de oro pálido. */
    private fun arco(): Path = Path().apply {
        moveTo(4f, 35.8f); lineTo(4f, 18.8f)
        cubicTo(4f, 15.9f, 8.4f, 14.6f, 13f, 14.6f)
        cubicTo(17.6f, 14.6f, 22f, 15.9f, 22f, 18.8f)
        lineTo(22f, 35.8f); close()
    }

    /** Lo mismo del lado derecho: el dibujo es simétrico en el marco ([x] → 26 − x). */
    private fun espejo(x: Float) = 26f - x

    /** Un tallo del marco: sube por un lado, sigue el arco, cruza al otro lado y acaba en un rizo de látigo. */
    private fun talloDelMarco(derecho: Boolean): Path = Path().apply {
        fun x(v: Float) = if (derecho) espejo(v) else v
        moveTo(x(4.2f), 35.6f)
        cubicTo(x(3.5f), 31f, x(4.6f), 24f, x(4f), 18.8f)
        cubicTo(x(4f), 15.9f, x(8.4f), 14.6f, x(13f), 14.6f)
        cubicTo(x(15.6f), 14.6f, x(16.7f), 13.3f, x(15.7f), 12.6f)
        cubicTo(x(14.9f), 12.1f, x(14f), 12.9f, x(14.6f), 13.6f)
    }

    /** La hoja chica que echa cada tallo del marco, hacia dentro. */
    private fun hojaDelMarco(derecho: Boolean): Path = Path().apply {
        fun x(v: Float) = if (derecho) espejo(v) else v
        moveTo(x(4.1f), 30.6f)
        cubicTo(x(4.9f), 29.0f, x(6.2f), 28.4f, x(7.1f), 28.0f)
        cubicTo(x(6.7f), 29.4f, x(5.6f), 30.6f, x(4.1f), 30.6f)
        close()
    }

    /** La tierra de abajo, con su borde de matas. */
    private fun tierra(): Path = Path().apply {
        moveTo(4f, 35.8f); lineTo(4f, 34.2f)
        cubicTo(7f, 33.3f, 10f, 34.3f, 13f, 33.6f)
        cubicTo(16f, 32.9f, 19f, 34.1f, 22f, 33.5f)
        lineTo(22f, 35.8f); close()
    }

    /** El tallo del iris, en línea de látigo, y el del capullo. */
    private fun tallo(): Path = Path().apply {
        moveTo(13f, 34f); cubicTo(15.6f, 30.6f, 10.2f, 27.8f, 12.6f, 22.6f)
        moveTo(13.5f, 28.8f); cubicTo(14.6f, 27f, 15.8f, 24.8f, 16.5f, 22.2f)
    }

    /** Las dos hojas de espada, que se tuercen hacia fuera. */
    private fun hojas(): List<Path> = listOf(
        Path().apply { moveTo(11.6f, 34f); cubicTo(9.4f, 30.6f, 6.2f, 27.4f, 6.5f, 22.4f); cubicTo(7.6f, 25.6f, 10.8f, 29.4f, 12.9f, 33.8f); close() },
        Path().apply { moveTo(13.3f, 34f); cubicTo(15.4f, 31f, 19.7f, 29.6f, 19.9f, 24.9f); cubicTo(18.8f, 28.1f, 15.8f, 30.8f, 14.5f, 34f); close() },
    )

    /** El capullo, cerrado y en punta, con su vaina verde. */
    private fun capullo(): Path = Path().apply { moveTo(16.1f, 22.6f); cubicTo(15.8f, 20.9f, 16.5f, 19.3f, 17.5f, 18.3f); cubicTo(17.9f, 19.8f, 17.6f, 21.3f, 16.9f, 22.6f); close() }
    private fun vaina(): Path = Path().apply { moveTo(15.8f, 23.3f); cubicTo(15.9f, 22.1f, 16.5f, 21.6f, 17.3f, 21.3f); lineTo(17.1f, 22.9f); close() }

    /** Los pétalos de arriba (los estandartes), de tres cuartos: el grande, que se riza en la punta, y el de detrás. */
    private fun estandartes(): List<Path> = listOf(
        Path().apply { moveTo(13f, 22f); cubicTo(13.7f, 19.8f, 15.2f, 17.6f, 16.6f, 17.8f); cubicTo(17.2f, 19.1f, 15.6f, 21f, 13.6f, 22.3f); close() },
        Path().apply { moveTo(12.3f, 22.1f); cubicTo(10.1f, 20.7f, 9.6f, 17.7f, 11.5f, 16.1f); cubicTo(12.3f, 15.4f, 13.7f, 15.8f, 13.6f, 16.9f); cubicTo(13.8f, 18.7f, 13.4f, 20.7f, 13f, 22.1f); close() },
    )

    /** Los pétalos que caen: el grande a la izquierda, el de la derecha y el corto de delante. */
    private fun caidas(): List<Path> = listOf(
        Path().apply { moveTo(12.8f, 22.7f); cubicTo(14.8f, 21.7f, 17.5f, 22.5f, 17.5f, 24.3f); cubicTo(17.5f, 25.5f, 16.7f, 26.5f, 15.9f, 26.5f); cubicTo(15.7f, 25.1f, 14.7f, 23.9f, 12.6f, 23.6f); close() },
        Path().apply { moveTo(12.6f, 22.5f); cubicTo(10.6f, 21.2f, 7.5f, 21.6f, 7.1f, 23.7f); cubicTo(6.9f, 25.3f, 7.9f, 26.9f, 9.0f, 27.1f); cubicTo(9.6f, 25.7f, 10.6f, 24.1f, 12.8f, 23.5f); close() },
        Path().apply { moveTo(12.1f, 23.1f); cubicTo(11.5f, 24.7f, 12.1f, 26.4f, 12.9f, 27.1f); cubicTo(13.7f, 26.4f, 14.1f, 24.8f, 13.5f, 23.1f); close() },
    )

    /** Las barbas de los pétalos que caen: la lengua amarilla del iris. */
    private fun barbas(): Path = Path().apply {
        moveTo(12.3f, 22.8f); cubicTo(11.2f, 22.6f, 10.2f, 22.9f, 9.5f, 23.6f)
        moveTo(13.3f, 23.0f); cubicTo(14.2f, 22.9f, 15.1f, 23.1f, 15.7f, 23.6f)
        moveTo(12.8f, 23.6f); lineTo(12.85f, 25.0f)
    }

    /** Vacío: el dibujo a lápiz, apenas, que luego tapan las tintas. */
    private fun DrawScope.lapiz() {
        val gris = LAPIZ.copy(alpha = 0.5f); val fino = Stroke(0.22f, cap = StrokeCap.Round)
        drawPath(arco(), gris, style = fino)
        for (d in listOf(false, true)) { drawPath(talloDelMarco(d), gris, style = fino); drawPath(hojaDelMarco(d), gris, style = fino) }
        drawPath(tierra(), gris, style = fino)
        drawPath(tallo(), gris, style = fino)
        for (f in hojas() + estandartes() + caidas() + capullo()) drawPath(f, gris, style = fino)
    }

    /** La primera tinta: el oro pálido del fondo en arco (las barbas del iris quedan de este color). */
    private fun DrawScope.amarillo() {
        drawPath(arco(), ORO)
    }

    /** La segunda: el salvia de los tallos del marco con sus hojas, la tierra, el tallo del iris, sus hojas y la vaina. */
    private fun DrawScope.salvia() {
        drawPath(tierra(), SALVIA_OSC)
        for (d in listOf(false, true)) { drawPath(talloDelMarco(d), SALVIA, style = Stroke(0.95f, cap = StrokeCap.Round)); drawPath(hojaDelMarco(d), SALVIA) }
        drawPath(tallo(), SALVIA_OSC, style = Stroke(0.75f, cap = StrokeCap.Round))
        val (izq, der) = hojas()
        drawPath(izq, SALVIA); drawPath(der, SALVIA)
        // El revés de cada hoja, más oscuro: se tuercen.
        clipPath(izq) { drawPath(Path().apply { moveTo(12.9f, 33.8f); cubicTo(10.8f, 29.4f, 8.2f, 26.6f, 6.5f, 22.4f); cubicTo(8.6f, 26.4f, 11.2f, 29.2f, 12.4f, 34f); close() }, SALVIA_OSC) }
        clipPath(der) { drawPath(Path().apply { moveTo(14.5f, 34f); cubicTo(16.4f, 30.4f, 18.9f, 28.6f, 19.9f, 24.9f); cubicTo(17.9f, 28.2f, 15.6f, 30.6f, 14f, 34f); close() }, SALVIA_OSC) }
        drawPath(vaina(), SALVIA)
    }

    /** La tercera: el violeta de los pétalos y el capullo, con su claro; las barbas quedan amarillas. */
    private fun DrawScope.violeta() {
        drawPath(capullo(), IRIS)
        val (detras, grande) = estandartes()
        drawPath(detras, IRIS_OSC); drawPath(grande, IRIS_CLARO)
        clipPath(grande) { drawPath(Path().apply { moveTo(13.4f, 22f); cubicTo(13.9f, 19.6f, 13.7f, 17.6f, 12.8f, 16f); lineTo(14.2f, 16f); lineTo(14.2f, 22f); close() }, IRIS) }
        for (c in caidas()) drawPath(c, IRIS)
        val (der, izq, delante) = caidas()
        clipPath(izq) { drawOval(IRIS_CLARO.copy(alpha = 0.8f), Offset(7.6f, 21.9f), androidx.compose.ui.geometry.Size(4.6f, 1.6f)) }
        clipPath(der) { drawOval(IRIS_CLARO.copy(alpha = 0.7f), Offset(13.8f, 22.2f), androidx.compose.ui.geometry.Size(3.4f, 1.3f)) }
        drawPath(delante, IRIS_OSC)
        drawPath(barbas(), AMARILLO, style = Stroke(0.65f, cap = StrokeCap.Round))
    }

    /** La última: el trazo oscuro de la tinta de la prensa, que cierra el dibujo; los nervios de los pétalos. */
    private fun DrawScope.clave() {
        val trazo = Stroke(0.36f, cap = StrokeCap.Round)
        for (d in listOf(false, true)) {
            drawPath(talloDelMarco(d), TINTA, style = Stroke(1.4f, cap = StrokeCap.Round))
            drawPath(talloDelMarco(d), SALVIA, style = Stroke(0.8f, cap = StrokeCap.Round))
            drawPath(hojaDelMarco(d), TINTA, style = trazo)
        }
        drawLine(TINTA, Offset(4.3f, 35.8f), Offset(21.7f, 35.8f), 0.5f)
        drawPath(tierra(), TINTA, style = Stroke(0.3f))
        for (h in hojas()) drawPath(h, TINTA, style = trazo)
        drawPath(tallo(), TINTA, style = Stroke(1.2f, cap = StrokeCap.Round))
        drawPath(tallo(), SALVIA_OSC, style = Stroke(0.55f, cap = StrokeCap.Round))
        drawPath(vaina(), TINTA, style = Stroke(0.28f))
        for (f in estandartes() + caidas() + capullo()) drawPath(f, TINTA, style = trazo)
        // Los nervios de los pétalos que caen.
        val nervio = Stroke(0.18f, cap = StrokeCap.Round)
        drawPath(Path().apply { moveTo(10.4f, 23.4f); cubicTo(9.6f, 24.1f, 9.1f, 25f, 9.0f, 26.2f); moveTo(11.4f, 23.4f); cubicTo(10.9f, 24.0f, 10.5f, 24.6f, 10.2f, 25.2f) }, TINTA.copy(alpha = 0.8f), style = nervio)
        drawPath(Path().apply { moveTo(14.9f, 23.5f); cubicTo(15.6f, 24.2f, 16f, 25f, 16.1f, 25.9f) }, TINTA.copy(alpha = 0.8f), style = nervio)
        drawPath(Path().apply { moveTo(12.4f, 21.8f); cubicTo(11.8f, 20f, 11.8f, 18f, 12.4f, 16.6f) }, TINTA.copy(alpha = 0.6f), style = nervio)
    }

    // ---------------------------------------------------------------- Las pinzas

    /**
     * Una pinza de madera, de cara, montada en la barra: el palo claro con su luz a la izquierda, el talle donde aprieta el
     * muelle de alambre (con la vuelta del resorte a un lado), la boca que muerde el papel y la barra, y su sombra.
     */
    private fun DrawScope.pinza(x: Float) {
        val arriba = 7.5f; val talle = 10.7f; val abajo = 15.3f
        val forma = Path().apply {
            moveTo(x - 1.05f, arriba + 0.7f)
            cubicTo(x - 1.05f, arriba - 0.15f, x + 1.05f, arriba - 0.15f, x + 1.05f, arriba + 0.7f)
            cubicTo(x + 1.05f, talle - 1.2f, x + 0.78f, talle - 0.4f, x + 0.8f, talle)
            cubicTo(x + 0.82f, talle + 0.6f, x + 1.0f, talle + 1.4f, x + 0.95f, abajo - 1.6f)
            lineTo(x + 0.72f, abajo - 0.35f)
            cubicTo(x + 0.7f, abajo + 0.1f, x - 0.7f, abajo + 0.1f, x - 0.72f, abajo - 0.35f)
            lineTo(x - 0.95f, abajo - 1.6f)
            cubicTo(x - 1.0f, talle + 1.4f, x - 0.82f, talle + 0.6f, x - 0.8f, talle)
            cubicTo(x - 0.78f, talle - 0.4f, x - 1.05f, talle - 1.2f, x - 1.05f, arriba + 0.7f)
            close()
        }
        drawPath(Path().apply { addPath(forma, Offset(0.55f, 0.75f)) }, Color.Black.copy(alpha = 0.3f))
        drawPath(forma, Brush.horizontalGradient(listOf(MADERA_LUZ, MADERA, MADERA_OSC), x - 1.05f, x + 1.05f))
        clipPath(forma) {
            // La veta, y la raja entre las dos patas (se ve un poco, de cara).
            drawLine(MADERA_OSC.copy(alpha = 0.45f), Offset(x - 0.25f, arriba + 0.6f), Offset(x - 0.15f, abajo - 0.6f), 0.14f)
            // La boca: la muesca redonda donde muerde.
            drawOval(MADERA_OSC.copy(alpha = 0.8f), Offset(x - 1.3f, 12.2f), androidx.compose.ui.geometry.Size(0.75f, 0.95f))
            drawOval(MADERA_OSC.copy(alpha = 0.8f), Offset(x + 0.55f, 12.2f), androidx.compose.ui.geometry.Size(0.75f, 0.95f))
            drawRect(MADERA_OSC.copy(alpha = 0.35f), Offset(x - 1.1f, abajo - 1.3f), androidx.compose.ui.geometry.Size(2.2f, 1.6f))
        }
        // El muelle: el alambre que da la vuelta al talle y la vuelta del resorte, del lado de la sombra.
        drawLine(MUELLE, Offset(x - 0.95f, talle - 0.3f), Offset(x + 0.95f, talle - 0.3f), 0.42f)
        drawLine(MUELLE, Offset(x - 0.95f, talle + 0.35f), Offset(x + 0.95f, talle + 0.35f), 0.42f)
        drawLine(MUELLE_LUZ, Offset(x - 0.8f, talle - 0.42f), Offset(x + 0.2f, talle - 0.42f), 0.14f)
        drawCircle(MUELLE, 0.55f, Offset(x + 1.0f, talle), style = Stroke(0.3f))
        drawCircle(MUELLE_LUZ.copy(alpha = 0.7f), 0.2f, Offset(x + 0.85f, talle - 0.3f))
    }
}
