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
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cubicTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.lineTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo
import kotlin.math.cos
import kotlin.math.sin

/**
 * Galia: un paño del manto. Lana a cuadros rojos, verdes y amarillos (los del manto que «dice de qué casa es cada uno»),
 * echado sobre una vara de roble: la parte de arriba cae doblada por delante de la vara y la sujeta **la fíbula de bronce**
 * del manto, la de muelle, con su botón de coral; abajo, el fleco de hebras torcidas. Al mantener el dedo el paño se va
 * llenando de **muérdago**, el del rito del sexto día de la luna, que al cortarlo «abajo lo recogen en un manto blanco»
 * (`PiezasSegomaros.kt`; aquí, en el paño a cuadros de la banderita: **[Diseño propio]**): entre las dos orillas sube
 * desde el fleco una mata de ramitas ahorquilladas, con sus hojas verdes amarillas de dos en dos y sus bayas blancas, hasta
 * quedar metida bajo la doblez.
 *
 * **[Diseño propio]**: el tema de pixel no tiene banderita. El motivo sale del cuento (el manto a cuadros y su fíbula, el
 * muérdago de la escuela); nada del jabalí, ni trisqueles, ni nudos, ni letras. La banderita cuelga delante de la copa
 * oscura del roble del marco (verde hondo; cobre en otoño; parda en invierno): la recortan las listas amarillas que corren
 * por las dos orillas (el canto claro), la vara con su luz y el bronce de la fíbula. Los colores son los de la guía
 * (`docs/diseno/temas/galia.md`: la lana #8E3B2A, #3F5E2A y #C9A24A; el bronce #9A6A3A; el muérdago #9DB560 con sus
 * bayas #F2EEDC; la corteza del roble del cuadro, #6A6058).
 */
internal object BanderitaGalia : Banderita {
    private val ROJO = Color(0xFF8E3B2A)
    private val ROJO_LUZ = Color(0xFFB0553C)
    private val VERDE = Color(0xFF3F5E2A)
    private val CRUCE = Color(0xFF2C3A1E)
    private val AMARILLO = Color(0xFFC9A24A)
    private val AMARILLO_LUZ = Color(0xFFE8CC7C)
    private val HONDO = Color(0xFF3A1A14)
    private val CORTEZA = Color(0xFF6A6058)
    private val CORTEZA_LUZ = Color(0xFFA89C8C)
    private val CORTEZA_OSC = Color(0xFF3A332E)
    private val MADERA = Color(0xFFD2BC90)
    private val BRONCE = Color(0xFF9A6A3A)
    private val BRONCE_LUZ = Color(0xFFE2B66A)
    private val BRONCE_OSC = Color(0xFF55381C)
    private val VERDIN = Color(0xFF5F8C76)
    private val CORAL = Color(0xFFC0442E)
    private val CORAL_LUZ = Color(0xFFF09878)
    private val CORAL_OSC = Color(0xFF6E2418)
    private val MUERDAGO = Color(0xFF9DB560)
    private val MUERDAGO_LUZ = Color(0xFFCADB8A)
    private val MUERDAGO_OSC = Color(0xFF5E7834)
    private val MUERDAGO_HONDO = Color(0xFF3E5226)
    private val BAYA = Color(0xFFF2EEDC)
    private val BAYA_OSC = Color(0xFFC4BEA2)

    /** La vara: su eje y su radio. El paño, de [IZQ] a [DER]; la doblez de arriba baja hasta [DOBLEZ]. */
    private const val EJE = 2.5f
    private const val RADIO = 1.2f
    private const val IZQ = 3.4f
    private const val DER = 22.6f
    private const val DOBLEZ = 8.4f

    /** El paño: de la vara abajo, la orilla derecha que se mece un poco y el bajo con las ondas de los pliegues. */
    private fun pano(): Path = Path().apply {
        moveTo(IZQ, 2.2f)
        lineTo(DER, 2.2f)
        cubicTo(Offset(22.9f, 14f), Offset(22.4f, 25f), Offset(23.1f, 35.8f))
        cubicTo(Offset(21.4f, 36.5f), Offset(19.6f, 36.6f), Offset(17.6f, 36.2f))
        cubicTo(Offset(15.6f, 35.8f), Offset(13.8f, 36.3f), Offset(11.8f, 36.6f))
        cubicTo(Offset(9.6f, 36.9f), Offset(7.4f, 36.2f), Offset(5.6f, 36.4f))
        cubicTo(Offset(4.6f, 36.5f), Offset(3.8f, 36.6f), Offset(3.1f, 36.5f))
        cubicTo(Offset(3.6f, 26f), Offset(3.7f, 14f), Offset(IZQ, 2.2f))
        close()
    }

    /** La doblez de arriba: el paño que pasa por encima de la vara y cae por delante, con su borde en ondas. */
    private fun doblez(): Path = Path().apply {
        moveTo(IZQ - 0.2f, EJE)
        cubicTo(Offset(IZQ - 0.2f, 0.7f), Offset(4.6f, 0.9f), Offset(6f, 0.9f))
        lineTo(20f, 0.9f)
        cubicTo(Offset(21.4f, 0.9f), Offset(DER + 0.2f, 0.7f), Offset(DER + 0.2f, EJE))
        lineTo(DER + 0.3f, 7.6f)
        cubicTo(Offset(20.6f, 8.2f), Offset(18.6f, 8.6f), Offset(16.4f, 8.2f))
        cubicTo(Offset(14.6f, 7.9f), Offset(13.2f, DOBLEZ), Offset(11.2f, DOBLEZ + 0.2f))
        cubicTo(Offset(9.0f, 8.8f), Offset(6.6f, 8.0f), Offset(IZQ - 0.3f, 7.9f))
        close()
    }

    override fun DrawScope.dibujar(lleno: Float) {
        val k = size.width / Banderita.ANCHO
        scale(k, k, Offset.Zero) {
            val l = lleno.coerceIn(0f, 1f)
            // El muérdago sube del fleco hasta quedar justo bajo la doblez, que lo tapa por arriba.
            val nivel = LLENO_DESDE - (LLENO_DESDE - LLENO_HASTA) * l
            val pano = pano(); val doblez = doblez()
            drawPath(Path().apply { addPath(pano, Offset(0.9f, 1.1f)) }, Color.Black.copy(alpha = 0.3f))
            fleco()
            vara()
            lana(pano, 0f, l > 0f, nivel)
            drawPath(pano, HONDO.copy(alpha = 0.5f), style = Stroke(0.36f))
            sombraDeLaDoblez()
            lana(doblez, 3.1f, false, nivel)
            caidaDeLaDoblez(doblez)
            fibula()
        }
    }

    /** Hasta dónde llega el muérdago, vacía y llena (lo alto de sus ramitas; las hojas asoman un poco más). */
    private const val LLENO_DESDE = 37.4f
    private const val LLENO_HASTA = 10.4f

    // ---------------------------------------------------------------- La lana a cuadros

    /**
     * La lana dentro de [forma]: el rojo con su luz arriba a la izquierda, los cuadros (corridos [corre] hacia abajo en la
     * doblez, que es la misma tela dada la vuelta), el sarga, los pliegues, las listas amarillas de las orillas y, si se
     * está llenando, el muérdago hasta [nivel].
     */
    private fun DrawScope.lana(forma: Path, corre: Float, llenando: Boolean, nivel: Float) {
        clipPath(forma) {
            drawRect(Brush.linearGradient(listOf(ROJO_LUZ, ROJO, lerpC(ROJO, HONDO, 0.35f)), Offset(4f, 3f), Offset(22f, 36f)), Offset.Zero, Size(26f, 40f))
            cuadros(corre)
            sarga()
            pliegues()
            orillas()
            if (llenando) muerdago(nivel)
        }
    }

    private fun lerpC(a: Color, b: Color, t: Float) = androidx.compose.ui.graphics.lerp(a, b, t)

    /**
     * Los cuadros del manto: dos bandas verdes anchas a lo largo y dos a lo ancho (más oscuras donde se cruzan) y, entre
     * ellas, hilos amarillos finos. Las de a lo largo se mecen un poco con la orilla derecha.
     */
    private fun DrawScope.cuadros(corre: Float) {
        for (x in listOf(8.3f, 17.7f)) drawRect(VERDE.copy(alpha = 0.78f), Offset(x - 1.6f, 0f), Size(3.2f, 40f))
        for (y in listOf(15.2f, 27.4f)) drawRect(VERDE.copy(alpha = 0.72f), Offset(0f, y - 1.6f + corre), Size(26f, 3.2f))
        for (x in listOf(8.3f, 17.7f)) for (y in listOf(15.2f, 27.4f)) drawRect(CRUCE.copy(alpha = 0.55f), Offset(x - 1.6f, y - 1.6f + corre), Size(3.2f, 3.2f))
        // Los hilos amarillos: uno en medio de cada calle roja.
        for (x in listOf(13.0f)) drawRect(AMARILLO.copy(alpha = 0.92f), Offset(x - 0.45f, 0f), Size(0.9f, 40f))
        for (y in listOf(9.6f, 21.3f, 33.0f)) drawRect(AMARILLO.copy(alpha = 0.88f), Offset(0f, y - 0.45f + corre), Size(26f, 0.9f))
        // Donde el hilo amarillo cruza una banda verde, se mezcla.
        for (x in listOf(8.3f, 17.7f)) for (y in listOf(9.6f, 21.3f, 33.0f)) drawRect(lerpC(AMARILLO, VERDE, 0.5f), Offset(x - 1.6f, y - 0.45f + corre), Size(3.2f, 0.9f))
    }

    /** La sarga de la lana, apenas: pasadas cortas en diagonal, claras y oscuras, sin orden. */
    private fun DrawScope.sarga() {
        for (i in 0 until 70) {
            val x = 3.2f + ((i * 37) % 59) * 0.33f; val y = 1.5f + ((i * 23) % 71) * 0.5f
            val color = if (i % 3 == 0) Color.White.copy(alpha = 0.16f) else HONDO.copy(alpha = 0.16f)
            drawLine(color, Offset(x, y), Offset(x + 0.7f, y - 0.7f), 0.22f, StrokeCap.Round)
        }
    }

    /** Los pliegues que bajan de la vara: lomos de luz y hondonadas, más marcados abajo, donde la lana cuelga suelta. */
    private fun DrawScope.pliegues() {
        for ((x, f) in listOf(6.0f to 0.26f, 12.0f to 0.2f, 20.4f to 0.24f)) banda(x, 1.0f, Color.White, f)
        for ((x, f) in listOf(9.6f to 0.4f, 15.6f to 0.46f, 21.9f to 0.3f)) banda(x, 1.3f, HONDO, f)
    }

    /** Una banda vertical de [color] en [x], de [media] de medio ancho: nada arriba, más fuerte hacia el bajo. */
    private fun DrawScope.banda(x: Float, media: Float, color: Color, fuerza: Float) {
        for (j in 0 until 7) {
            val y = 6f + j * 4.6f; val f = fuerza * (0.35f + j * 0.11f)
            val dx = j * 0.06f
            drawRect(Brush.horizontalGradient(listOf(Color.Transparent, color.copy(alpha = f), Color.Transparent), x - media + dx, x + media + dx), Offset(x - media + dx, y), Size(media * 2f, 4.65f))
        }
    }

    /** Las orillas del paño, tejidas en amarillo: el canto claro que lo despega de la copa oscura del roble. */
    private fun DrawScope.orillas() {
        drawPath(Path().apply { moveTo(IZQ + 0.75f, 0f); cubicTo(Offset(IZQ + 0.95f, 14f), Offset(IZQ + 0.85f, 26f), Offset(3.7f, 40f)) }, AMARILLO, style = Stroke(1.05f))
        drawPath(Path().apply { moveTo(DER - 0.75f, 0f); cubicTo(Offset(22.15f, 14f), Offset(21.65f, 25f), Offset(22.35f, 40f)) }, AMARILLO, style = Stroke(1.05f))
        // La luz viene de arriba a la izquierda: la orilla de ese lado brilla más.
        drawPath(Path().apply { moveTo(IZQ + 0.55f, 0f); cubicTo(Offset(IZQ + 0.75f, 14f), Offset(IZQ + 0.65f, 26f), Offset(3.5f, 40f)) }, AMARILLO_LUZ.copy(alpha = 0.85f), style = Stroke(0.4f))
    }

    // ---------------------------------------------------------------- La doblez, la vara y el fleco

    /** La sombra que la doblez echa sobre el paño, justo debajo de su borde. */
    private fun DrawScope.sombraDeLaDoblez() {
        clipPath(pano()) {
            drawPath(Path().apply { addPath(doblez(), Offset(0.3f, 1.1f)) }, HONDO.copy(alpha = 0.45f))
        }
    }

    /** Lo alto de la doblez, redondo sobre la vara (con su luz), y el canto de su borde. */
    private fun DrawScope.caidaDeLaDoblez(doblez: Path) {
        clipPath(doblez) {
            drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.32f), Color.Transparent, HONDO.copy(alpha = 0.22f)), 0.9f, 4.6f), Offset(0f, 0.9f), Size(26f, 3.7f))
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, HONDO.copy(alpha = 0.3f)), 6.2f, 8.8f), Offset(0f, 6.2f), Size(26f, 2.6f))
        }
        drawPath(doblez, HONDO.copy(alpha = 0.55f), style = Stroke(0.32f))
    }

    /** La vara de roble: su corteza gris con la luz arriba, un nudo, los cortes claros de las puntas y una ramita. */
    private fun DrawScope.vara() {
        val y0 = EJE - RADIO
        drawRoundRect(Color.Black.copy(alpha = 0.28f), Offset(0.8f, y0 + 0.9f), Size(25f, RADIO * 2f), androidx.compose.ui.geometry.CornerRadius(RADIO))
        drawRoundRect(Brush.verticalGradient(listOf(CORTEZA_LUZ, CORTEZA, CORTEZA_OSC), y0, y0 + RADIO * 2f), Offset(0.4f, y0), Size(25.2f, RADIO * 2f), androidx.compose.ui.geometry.CornerRadius(RADIO, 0.8f))
        // Las grietas de la corteza, a lo largo.
        for ((a, b) in listOf(0.8f to 2.9f, 23.2f to 25.2f)) drawLine(CORTEZA_OSC.copy(alpha = 0.7f), Offset(a, EJE + 0.25f), Offset(b, EJE + 0.15f), 0.2f)
        drawLine(Color.White.copy(alpha = 0.35f), Offset(1.0f, y0 + 0.45f), Offset(25f, y0 + 0.45f), 0.3f, StrokeCap.Round)
        // Los cortes de las dos puntas: la madera clara con su corazón.
        for (x in listOf(0.55f, 25.45f)) {
            drawOval(MADERA, Offset(x - 0.42f, y0 + 0.05f), Size(0.84f, RADIO * 2f - 0.1f))
            drawOval(CORTEZA.copy(alpha = 0.6f), Offset(x - 0.14f, EJE - 0.3f), Size(0.28f, 0.6f))
        }
        // Una ramita cortada que sale de la punta derecha.
        drawLine(CORTEZA_OSC, Offset(24.0f, y0 + 0.2f), Offset(25.2f, -0.2f), 0.7f, StrokeCap.Round)
        drawLine(CORTEZA_LUZ, Offset(23.9f, y0 + 0.1f), Offset(25.0f, -0.25f), 0.25f, StrokeCap.Round)
    }

    /**
     * El fleco: hebras torcidas del color de la calle de la que salen (rojo, verde o amarillo), algo abiertas.
     */
    private fun DrawScope.fleco() {
        var x = 4.0f; var i = 0
        while (x < 22.4f) {
            val color = when {
                kotlin.math.abs(x - 8.3f) < 1.6f || kotlin.math.abs(x - 17.7f) < 1.6f -> VERDE
                kotlin.math.abs(x - 13.0f) < 0.8f || x < 4.6f || x > 21.6f -> AMARILLO
                else -> ROJO
            }
            val y = 35.9f + 0.35f * sin(x * 0.9f)
            val largo = 2.6f + 0.6f * ((i * 7) % 3) / 2f
            val abre = ((i * 5) % 3 - 1) * 0.3f
            drawLine(color, Offset(x, y), Offset(x + abre, y + largo), 0.5f, StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.22f), Offset(x - 0.1f, y + 0.4f), Offset(x - 0.1f + abre * 0.6f, y + largo * 0.6f), 0.14f)
            x += 1.5f; i++
        }
    }

    // ---------------------------------------------------------------- La fíbula

    /**
     * La fíbula del manto, de bronce, de las de muelle: el muelle enrollado a la izquierda, el arco que sube y baja, el pie
     * vuelto hacia arriba con el botón de coral, y la aguja, que entra en la lana y asoma por los dos lados. Con su sombra.
     */
    private fun DrawScope.fibula() {
        val sombra = Offset(0.35f, 0.55f)
        val arco = Path().apply { moveTo(9.9f, 5.7f); cubicTo(Offset(10.6f, 3.0f), Offset(14.0f, 2.6f), Offset(15.9f, 5.6f)) }
        val pie = Path().apply { moveTo(15.9f, 5.6f); cubicTo(Offset(16.6f, 6.4f), Offset(17.4f, 5.6f), Offset(16.6f, 4.4f)) }
        // La sombra en la lana.
        drawPath(Path().apply { addPath(arco, sombra); addPath(pie, sombra) }, HONDO.copy(alpha = 0.45f), style = Stroke(1.2f, cap = StrokeCap.Round))
        drawOval(HONDO.copy(alpha = 0.4f), Offset(8.4f + sombra.x, 4.9f + sombra.y), Size(2.2f, 1.7f))
        // La aguja: asoma a la izquierda del muelle y a la derecha, donde la recoge el pie.
        drawLine(BRONCE_OSC, Offset(9.6f, 6.05f), Offset(11.4f, 6.2f), 0.32f, StrokeCap.Round)
        drawLine(BRONCE_OSC, Offset(14.6f, 6.25f), Offset(16.6f, 6.15f), 0.32f, StrokeCap.Round)
        // El arco y el pie.
        drawPath(arco, BRONCE_OSC, style = Stroke(1.25f, cap = StrokeCap.Round))
        drawPath(arco, BRONCE, style = Stroke(0.8f, cap = StrokeCap.Round))
        drawPath(Path().apply { addPath(arco, Offset(-0.1f, -0.25f)) }, BRONCE_LUZ, style = Stroke(0.3f, cap = StrokeCap.Round))
        drawPath(pie, BRONCE_OSC, style = Stroke(0.85f, cap = StrokeCap.Round))
        drawPath(pie, BRONCE, style = Stroke(0.45f, cap = StrokeCap.Round))
        // El muelle: unas vueltas de alambre.
        drawOval(BRONCE_OSC, Offset(8.4f, 4.9f), Size(2.2f, 1.7f))
        for (j in 0..3) drawOval(if (j % 2 == 0) BRONCE else lerpC(BRONCE, BRONCE_LUZ, 0.4f), Offset(8.55f + j * 0.48f, 5.0f), Size(0.5f, 1.5f))
        drawLine(VERDIN.copy(alpha = 0.6f), Offset(8.7f, 6.35f), Offset(10.2f, 6.4f), 0.22f)
        // El botón de coral, en el pie vuelto.
        val boton = Offset(16.45f, 4.15f)
        drawCircle(CORAL_OSC, 1.08f, boton + Offset(0.08f, 0.12f))
        drawCircle(Brush.radialGradient(listOf(CORAL_LUZ, CORAL, CORAL_OSC), boton + Offset(-0.35f, -0.35f), 1.3f), 0.9f, boton)
        drawCircle(Color.White.copy(alpha = 0.8f), 0.22f, boton + Offset(-0.35f, -0.35f))
    }

    // ---------------------------------------------------------------- El muérdago que llena el paño

    /**
     * Un nudo de la mata, fijo: dónde está, de dónde le viene el tallo (el nudo de abajo, a un lado: el muérdago se
     * ahorquilla), el tono de su par de hojas (0 el hondo, 2 el de la luz), si lleva bayas y cuánto abre las hojas.
     */
    private class Nudo(val en: Offset, val padre: Offset, val tono: Int, val baya: Boolean, val abre: Float)

    private val NUDOS: List<Nudo> = buildList {
        var j = 0
        var y = 36.4f
        while (y > LLENO_HASTA - 0.5f) {
            var x = 6.5f + (j % 2) * 2.1f
            var i = 0
            while (x < 20.6f) {
                val h = (i * 31 + j * 17) % 11
                val en = Offset(x + (h % 3 - 1) * 0.45f, y + (h % 2) * 0.4f)
                add(Nudo(en, Offset(en.x + (if ((i + j) % 2 == 0) -1.5f else 1.5f), en.y + 3.1f), (i + j * 2) % 3, h % 3 == 0, 0.42f + (h % 4) * 0.07f))
                x += 4.2f; i++
            }
            y -= 2.9f; j++
        }
    }

    /** Una hoja de muérdago: alargada, gruesa y de punta roma, que nace en [pie] y apunta a [ang]. */
    private fun hoja(pie: Offset, ang: Float, largo: Float): Path {
        val d = Offset(cos(ang), sin(ang)); val n = Offset(-d.y, d.x) * (largo * 0.24f)
        val punta = pie + d * largo
        return Path().apply {
            moveTo(pie)
            cubicTo(pie + d * (largo * 0.3f) + n, punta - d * (largo * 0.14f) + n * 1.1f, punta)
            cubicTo(punta - d * (largo * 0.14f) - n * 1.1f, pie + d * (largo * 0.3f) - n, pie)
            close()
        }
    }

    /**
     * La mata que sube hasta [nivel], entre las dos orillas amarillas (el paño la recoge): el fondo hondo, los tallos que
     * se ahorquillan, un par de hojas en cada nudo (las de arriba asoman sobre el nivel) y, en algunos nudos, dos bayas
     * blancas, que aparecen al pasar el nivel. Lo de arriba va detrás: cada nudo tapa el tallo del de encima.
     */
    private fun DrawScope.muerdago(nivel: Float) {
        clipRect(IZQ + 1.35f, 0f, DER - 1.35f, 40f) {
            drawRect(Brush.verticalGradient(listOf(MUERDAGO_HONDO.copy(alpha = 0f), MUERDAGO_HONDO), nivel + 0.6f, nivel + 3.2f), Offset(0f, nivel + 0.6f), Size(26f, 40f))
            val tonos = listOf(MUERDAGO_OSC, MUERDAGO, MUERDAGO_LUZ)
            for (n in NUDOS.asReversed()) {
                if (n.en.y < nivel - 0.2f) continue
                drawLine(MUERDAGO_OSC, n.padre, n.en, 0.55f, StrokeCap.Round)
                drawPath(hoja(n.en, -1.5708f - n.abre, 3.4f), tonos[n.tono])
                drawPath(hoja(n.en, -1.5708f + n.abre, 3.2f), tonos[(n.tono + 1) % 3])
                // La vena clara de la hoja de la luz.
                drawLine(MUERDAGO_LUZ.copy(alpha = 0.5f), n.en, n.en + Offset(sin(n.abre), -cos(n.abre)) * 2.2f, 0.16f)
            }
            for (n in NUDOS) {
                if (!n.baya || n.en.y < nivel + 0.4f) continue
                for (b in listOf(n.en + Offset(-0.5f, 0.45f), n.en + Offset(0.55f, 0.6f))) {
                    drawCircle(BAYA_OSC, 0.66f, b + Offset(0.08f, 0.12f))
                    drawCircle(BAYA, 0.56f, b)
                    drawCircle(Color.White, 0.17f, b + Offset(-0.18f, -0.18f))
                }
            }
        }
    }
}

