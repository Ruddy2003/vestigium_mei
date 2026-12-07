package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cubicTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.lineTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo

/**
 * Colonos: la manta de retazos. Una manta tejida con las hebras de los abrigos viejos, «y por eso son de todos los
 * colores» (el `dato` de la manta en el cuento): franjas y cuadros desiguales en la paleta corta del pueblo (crudo, azul
 * marino gastado, ladrillo, maíz y salvia), cada pieza tejida aparte y cosida a la de al lado con hilo crudo, con su fleco
 * de hebras sueltas. Cuelga de una vara de sauce del arroyo, torcida y con su ramita, atada con cordel en tres sitios; del
 * cabo de la derecha cuelga una mazorca con las hojas vueltas hacia arriba y trenzadas, como las que se cuelgan de las
 * vigas de la casa común («de sus granos sale la milpa del año siguiente»). Sin letras ni números, sin estrellas ni
 * rayas rojas y blancas: nada de banderas.
 *
 * Al mantener el dedo la manta se llena de grano: desde el fleco suben hileras de granos de maíz, y la hilera de arriba se
 * llena grano a grano, de izquierda a derecha; la mazorca se dora con ella. Llena del todo, la manta es una mazorca.
 *
 * **[Diseño propio]**: el cuento no tiene bandera ni el tema de pixel banderita; se hace desde el cuento. Los colores son
 * los del cuadro (`ColorColonos`: el azul de las láminas, el ladrillo del trapo, la espiga, el sauce, la cal) y los del
 * tema (`Disenios.kt`: marino #1F3A5F, ladrillo #A23B2A, madera #7A5A2E; el Ideario: salvia #7F9068, maíz #D9A93E). El
 * crudo y el maíz despegan la manta del cielo de noche; de día la recortan su sombra, la vara y el azul y el ladrillo.
 */
internal object BanderitaColonos : Banderita {
    private val CRUDO = Color(0xFFE3D8BC)
    private val CRUDO_LUZ = Color(0xFFF3ECD8)
    private val MARINO = Color(0xFF34506F)
    private val LADRILLO = Color(0xFFA8452F)
    private val MAIZ = Color(0xFFD4A23E)
    private val SALVIA = Color(0xFF7F9068)
    private val ORILLA = Color(0xFF4E3E2E)
    private val SAUCE = Color(0xFF8C8466)
    private val SAUCE_LUZ = Color(0xFFC4BC9A)
    private val SAUCE_OSC = Color(0xFF4F4A38)
    private val CORDEL = Color(0xFFCDB98E)
    private val CORDEL_OSC = Color(0xFF7E6A48)
    private val GRANO = Color(0xFFE0AE48)
    private val GRANO_LUZ = Color(0xFFF6D886)
    private val GRANO_OSC = Color(0xFF9A6424)
    private val TOTOMOXTLE = Color(0xFFE4D4A2)
    private val TOTOMOXTLE_OSC = Color(0xFFAE9868)

    /** Las orillas de la manta, de dónde cuelga y su bajo (que cae más bajo cada atadura). */
    private const val IZQ = 3.4f
    private const val DER = 20.8f
    private const val ARRIBA = 5.2f
    private const val FONDO = 38.6f
    private val ATADURAS = listOf(5.6f, 12.2f, 18.8f)
    private val BAJO = listOf(Offset(3.6f, 34.4f), Offset(5.6f, 35.3f), Offset(8.9f, 34.6f), Offset(12.2f, 35.4f), Offset(15.5f, 34.6f), Offset(18.8f, 35.2f), Offset(20.6f, 34.5f))
    /** Dónde cuelga la mazorca, del cabo derecho de la vara. */
    private const val MAZORCA_X = 23.4f

    /**
     * Una franja de la manta: su borde de arriba a la izquierda y a la derecha (que no es recto: cada pieza se tejió aparte)
     * y sus piezas, cada una hasta qué x llega arriba y abajo (las costuras van algo torcidas) y de qué color. Las de
     * [cuadros] son dos hileras de cuadritos de dos colores.
     */
    private class Franja(val izq: Float, val der: Float, val piezas: List<Triple<Float, Float, Color>>, val cuadros: Boolean = false)

    private val FRANJAS = listOf(
        Franja(4f, 4f, listOf(Triple(30f, 30f, CRUDO))),
        Franja(9f, 9.4f, listOf(Triple(30f, 30f, MARINO))),
        Franja(12.6f, 12.2f, listOf(Triple(11.1f, 11.6f, MAIZ), Triple(30f, 30f, LADRILLO))),
        Franja(17.5f, 17.2f, listOf(Triple(30f, 30f, CRUDO)), cuadros = true),
        Franja(19.9f, 19.6f, listOf(Triple(8.2f, 8.7f, SALVIA), Triple(15.4f, 14.9f, MARINO), Triple(30f, 30f, CRUDO))),
        Franja(24.4f, 24.8f, listOf(Triple(30f, 30f, LADRILLO))),
        Franja(28.6f, 28.9f, listOf(Triple(30f, 30f, MAIZ))),
        Franja(30.4f, 30.1f, listOf(Triple(10.4f, 10.9f, MARINO), Triple(30f, 30f, SALVIA))),
    )

    /** La altura del borde de arriba de la franja [i] en [x] (la de después de la última, el fondo). */
    private fun bordeEn(i: Int, x: Float): Float = if (i >= FRANJAS.size) 40f else FRANJAS[i].let { it.izq + (it.der - it.izq) * x / 26f }

    override fun DrawScope.dibujar(lleno: Float) {
        val k = size.width / Banderita.ANCHO
        scale(k, k, Offset.Zero) {
            val l = lleno.coerceIn(0f, 1f)
            val manta = manta()
            drawPath(Path().apply { addPath(manta, Offset(0.9f, 1.2f)) }, Color.Black.copy(alpha = 0.28f))
            mazorcaSombra()
            clipPath(manta) {
                franjas()
                tejido()
                costuras()
                uso()
                if (l > 0f) grano(l)
                pliegues()
            }
            fleco(l)
            drawPath(manta, ORILLA.copy(alpha = 0.5f), style = Stroke(0.4f))
            vara()
            ataduras()
            mazorca(l)
        }
    }

    // ---------------------------------------------------------------- La manta

    private fun bajoEn(x: Float): Float {
        val i = BAJO.indexOfLast { it.x <= x }.coerceIn(0, BAJO.size - 2)
        val a = BAJO[i]; val b = BAJO[i + 1]
        return a.y + (b.y - a.y) * ((x - a.x) / (b.x - a.x)).coerceIn(0f, 1f)
    }

    /** La forma: el borde de arriba se comba entre atadura y atadura, las orillas ondulan un poco y el bajo cae en ondas. */
    private fun manta(): Path = Path().apply {
        moveTo(IZQ, ARRIBA)
        var x0 = IZQ
        for (x in ATADURAS + DER) {
            val medio = (x0 + x) / 2f
            cubicTo(Offset(x0 + (medio - x0) * 0.5f, ARRIBA + 0.55f), Offset(medio, ARRIBA + 0.65f), Offset(x, ARRIBA - 0.1f))
            x0 = x
        }
        cubicTo(Offset(21.2f, 14f), Offset(20.4f, 26f), BAJO.last())
        for (i in BAJO.size - 2 downTo 0) {
            val a = BAJO[i + 1]; val b = BAJO[i]
            cubicTo(Offset(a.x - (a.x - b.x) * 0.4f, a.y + 0.15f), Offset(b.x + (a.x - b.x) * 0.4f, b.y + 0.15f), b)
        }
        cubicTo(Offset(3.0f, 25f), Offset(3.8f, 14f), Offset(IZQ, ARRIBA))
        close()
    }

    /** Las franjas y los cuadros, cada pieza de su color, con la luz que le entra de arriba a la izquierda. */
    private fun DrawScope.franjas() {
        for ((i, f) in FRANJAS.withIndex()) {
            var a = 0f; var b = 0f
            for ((x1, x2, c) in f.piezas) {
                drawPath(Path().apply { moveTo(a, bordeEn(i, a)); lineTo(x1, bordeEn(i, x1)); lineTo(x2, bordeEn(i + 1, x2) + 0.05f); lineTo(b, bordeEn(i + 1, b) + 0.05f); close() }, c)
                a = x1; b = x2
            }
            if (f.cuadros) cuadritos(i)
        }
        drawRect(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.22f), Color.Transparent, Color.Black.copy(alpha = 0.16f)), Offset(3f, 5f), Offset(22f, 36f)), Offset.Zero, Size(26f, 40f))
    }

    /** Dos hileras de cuadritos marino sobre el crudo, de punto, como los de un puño de jersey. */
    private fun DrawScope.cuadritos(i: Int) {
        var x = 2.2f; var n = 0
        while (x < 22f) {
            val y0 = bordeEn(i, x); val alto = (bordeEn(i + 1, x) - y0) / 2f
            drawRect(MARINO, Offset(x, y0 + (n % 2) * alto), Size(1.2f, alto + 0.03f))
            x += 1.2f; n++
        }
    }

    /** El tejido: las pasadas de la hebra, de través, más oscuras; y alguna hebra de otro color metida en la trama. */
    private fun DrawScope.tejido() {
        var y = ARRIBA + 0.45f
        while (y < 36f) { drawLine(ORILLA.copy(alpha = 0.13f), Offset(2.6f, y), Offset(21.6f, y + 0.15f), 0.22f); y += 0.72f }
        for ((x, yy, c) in listOf(Triple(6.2f, 7.1f, LADRILLO), Triple(15.4f, 10.6f, CRUDO), Triple(5.1f, 26.2f, MAIZ), Triple(13.9f, 33.2f, CRUDO), Triple(17.2f, 21.8f, LADRILLO))) {
            drawLine(c.copy(alpha = 0.75f), Offset(x, yy), Offset(x + 2.4f, yy + 0.1f), 0.32f, StrokeCap.Round)
        }
    }

    /** Las costuras: donde se juntan dos piezas, una fila de puntadas de hilo crudo; entre franja y franja, la juntura. */
    private fun DrawScope.costuras() {
        for ((i, f) in FRANJAS.withIndex()) {
            for ((x1, x2, _) in f.piezas.dropLast(1)) {
                val a = Offset(x1, bordeEn(i, x1)); val b = Offset(x2, bordeEn(i + 1, x2))
                for (j in 1 until 6) { val o = a + (b - a) * (j / 6f); drawLine(CRUDO_LUZ.copy(alpha = 0.85f), o + Offset(-0.45f, -0.1f), o + Offset(0.45f, 0.18f), 0.26f, StrokeCap.Round) }
            }
            if (i > 0) drawLine(ORILLA.copy(alpha = 0.24f), Offset(0f, bordeEn(i, 0f)), Offset(26f, bordeEn(i, 26f)), 0.3f)
        }
    }

    /** Los pliegues que bajan de cada atadura (con luz) y las hondonadas entre ellas (en sombra). */
    private fun DrawScope.pliegues() {
        val tramos = 9; val alto = (36f - ARRIBA) / tramos
        for (j in 0 until tramos) {
            val y = ARRIBA + j * alto; val baja = j / (tramos - 1f)
            for ((i, x) in ATADURAS.withIndex()) banda(x - 0.3f + (i - 1) * 0.6f * baja, 1.6f + 0.8f * baja, y, alto, Color.White, 0.26f - 0.16f * baja)
            for (x in listOf(8.9f, 15.5f, 20.6f)) banda(x + (x - 12.2f) * 0.05f * baja, 1.8f + 0.7f * baja, y, alto, ORILLA, 0.34f - 0.16f * baja)
        }
    }

    private fun DrawScope.banda(x: Float, media: Float, y: Float, alto: Float, color: Color, fuerza: Float) {
        drawRect(Brush.horizontalGradient(listOf(Color.Transparent, color.copy(alpha = fuerza), Color.Transparent), x - media, x + media), Offset(x - media, y), Size(media * 2f, alto + 0.05f))
    }

    /** El uso: el bajo más oscuro de arrastrar y un zurcido de otro color. */
    private fun DrawScope.uso() {
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, ORILLA.copy(alpha = 0.28f)), 31f, 36f), Offset(0f, 31f), Size(26f, 5f))
        for (j in 0..3) drawLine(MAIZ.copy(alpha = 0.9f), Offset(16.6f + j * 0.5f, 25.6f), Offset(16.8f + j * 0.5f, 27.3f), 0.28f)
    }

    /**
     * El grano que sube al mantener el dedo: hileras de granos de maíz, apretados como en la mazorca, casi todos dorados y
     * alguno rojo, crudo o azul, como el maíz de colores; la hilera de arriba se llena grano a grano, de izquierda a derecha.
     */
    private fun DrawScope.grano(l: Float) {
        val paso = 1.05f
        val filas = ((36.2f - ARRIBA) / paso).toInt() + 1
        val llenas = l * filas
        for (j in 0 until filas) {
            val parte = (llenas - j).coerceIn(0f, 1f)
            if (parte <= 0f) break
            val yc = 35.7f - j * paso
            val hasta = 2.4f + (21.8f - 2.4f) * parte
            drawRect(GRANO_OSC, Offset(2.4f, yc - paso / 2f), Size(hasta - 2.4f, paso + 0.05f))
            var x = 2.7f + (j % 2) * 0.55f; var i = 0
            while (x < hasta - 0.35f) {
                drawRoundRect(colorDelGrano(i * 7 + j * 5), Offset(x - 0.5f, yc - 0.42f), Size(1f, 0.84f), CornerRadius(0.32f))
                drawRoundRect(GRANO_LUZ.copy(alpha = 0.6f), Offset(x - 0.36f, yc - 0.34f), Size(0.5f, 0.3f), CornerRadius(0.15f))
                x += 1.1f; i++
            }
        }
    }

    private fun colorDelGrano(n: Int): Color {
        val r = n % 13
        return if (r == 0) lerp(GRANO, LADRILLO, 0.55f) else if (r == 5) lerp(CRUDO_LUZ, GRANO, 0.3f) else if (r == 9) lerp(GRANO, MARINO, 0.55f) else GRANO
    }

    /** El fleco: hebras de todos los colores que cuelgan del bajo; las que ya cubrió el grano, de grano. */
    private fun DrawScope.fleco(l: Float) {
        val colores = listOf(CRUDO, MARINO, LADRILLO, MAIZ, SALVIA, CRUDO)
        var i = 0; var x = 3.9f
        while (x < 20.6f) {
            val y = bajoEn(x) - 0.3f
            val fin = Offset(x + ((i % 3) - 1) * 0.3f, minOf(FONDO, y + 2.8f + (i % 2) * 0.7f))
            val dorado = l > 0f
            drawLine(if (dorado) GRANO else colores[(i * 5) % colores.size], Offset(x, y), fin, 0.5f, StrokeCap.Round)
            x += 0.85f; i++
        }
    }

    // ---------------------------------------------------------------- La vara y las ataduras

    /** Un punto de la vara de sauce, de la punta gruesa de la izquierda ([t] = 0) a la fina de la derecha ([t] = 1). */
    private fun enVara(t: Float): Offset {
        val a = Offset(0.7f, 3.4f); val b = Offset(7.4f, 1.4f); val c = Offset(15.4f, 4.4f); val d = Offset(25.5f, 2.1f)
        val q = 1f - t
        return a * (q * q * q) + b * (3f * q * q * t) + c * (3f * q * t * t) + d * (t * t * t)
    }

    private fun radioVara(t: Float) = 0.95f - 0.4f * t

    /** La altura de la vara en [x]. */
    private fun varaEn(x: Float): Float {
        var mejor = enVara(0f)
        for (i in 1..40) { val p = enVara(i / 40f); if (kotlin.math.abs(p.x - x) < kotlin.math.abs(mejor.x - x)) mejor = p }
        return mejor.y
    }

    /** La vara: su sombra, la corteza con su lado de luz, dos nudos y una ramita con dos hojas de sauce. */
    private fun DrawScope.vara() {
        val n = 32
        for (i in 0..n) { val t = i / n.toFloat(); drawCircle(Color.Black.copy(alpha = 0.04f), radioVara(t), enVara(t) + Offset(0.5f, 0.8f)) }
        for (i in 0..n) { val t = i / n.toFloat(); drawCircle(SAUCE_OSC, radioVara(t), enVara(t)) }
        for (i in 0..n) { val t = i / n.toFloat(); drawCircle(SAUCE, radioVara(t) * 0.75f, enVara(t) + Offset(-0.1f, -0.22f)) }
        for (i in 1 until n) { val t = i / n.toFloat(); drawCircle(SAUCE_LUZ.copy(alpha = 0.7f), radioVara(t) * 0.26f, enVara(t) + Offset(-0.1f, -radioVara(t) * 0.5f)) }
        for (t in listOf(0.27f, 0.64f)) { val c = enVara(t); drawCircle(SAUCE_OSC, radioVara(t) * 0.55f, c + Offset(0.2f, 0.1f)); drawCircle(SAUCE_LUZ.copy(alpha = 0.6f), 0.22f, c + Offset(-0.05f, -0.25f)) }
        // La ramita del cabo, con dos hojas largas y estrechas.
        val r0 = enVara(0.8f); val r1 = r0 + Offset(2.6f, -2.2f)
        drawLine(SAUCE_OSC, r0, r1, 0.45f, StrokeCap.Round)
        hoja(r1, r1 + Offset(1.4f, 2.4f), 0.45f, SALVIA)
        hoja(r0 + Offset(1.4f, -1.2f), r0 + Offset(0.6f, -2.2f) + Offset(-1.4f, 0.4f), 0.4f, lerp(SALVIA, SAUCE_LUZ, 0.25f))
    }

    private fun DrawScope.hoja(base: Offset, punta: Offset, ancho: Float, color: Color) {
        val d = punta - base; val n = Offset(-d.y, d.x) * (ancho / kotlin.math.sqrt(d.x * d.x + d.y * d.y).coerceAtLeast(0.01f))
        drawPath(Path().apply { moveTo(base); cubicTo(base + d * 0.3f + n, base + d * 0.7f + n, punta); cubicTo(base + d * 0.7f - n, base + d * 0.3f - n, base); close() }, color)
    }

    /** Las ataduras: el cordel da una vuelta a la vara y baja a la manta, donde hace un nudo. */
    private fun DrawScope.ataduras() {
        for (x in ATADURAS) {
            val y = varaEn(x)
            drawLine(CORDEL_OSC, Offset(x - 0.5f, y - 0.9f), Offset(x + 0.4f, y + 0.95f), 0.5f, StrokeCap.Round)
            drawLine(CORDEL, Offset(x - 0.55f, y - 1f), Offset(x + 0.35f, y + 0.85f), 0.3f, StrokeCap.Round)
            drawLine(CORDEL_OSC, Offset(x - 0.2f, y + 0.6f), Offset(x - 0.1f, ARRIBA + 0.3f), 0.42f, StrokeCap.Round)
            drawLine(CORDEL_OSC, Offset(x + 0.3f, y + 0.6f), Offset(x + 0.35f, ARRIBA + 0.3f), 0.42f, StrokeCap.Round)
            drawCircle(CORDEL_OSC, 0.62f, Offset(x + 0.1f, ARRIBA + 0.45f))
            drawCircle(CORDEL, 0.4f, Offset(x - 0.02f, ARRIBA + 0.3f))
        }
    }

    // ---------------------------------------------------------------- La mazorca

    /** El ancho de la mazorca a la altura [y]: redonda arriba, donde nacen las hojas, y se afina hacia la punta. */
    private fun anchoMazorca(y: Float): Float {
        val t = ((y - 8.4f) / (19.6f - 8.4f)).coerceIn(0f, 1f)
        return if (t < 0.18f) 3.4f * kotlin.math.sqrt(t / 0.18f).coerceAtLeast(0.35f) else 3.4f - 1.9f * ((t - 0.18f) / 0.82f) * ((t - 0.18f) / 0.82f)
    }

    private fun mazorcaForma(dx: Float = 0f, dy: Float = 0f): Path = Path().apply {
        val izq = (0..14).map { i -> val y = 8.4f + i * 0.8f; Offset(MAZORCA_X - anchoMazorca(y) / 2f + dx, y + dy) }
        moveTo(izq.first())
        for (q in izq.drop(1)) lineTo(q)
        cubicTo(Offset(MAZORCA_X - 0.6f + dx, 20.2f + dy), Offset(MAZORCA_X + 0.6f + dx, 20.2f + dy), Offset(MAZORCA_X + anchoMazorca(19.6f) / 2f + dx, 19.6f + dy))
        for (i in 14 downTo 0) { val y = 8.4f + i * 0.8f; lineTo(MAZORCA_X + anchoMazorca(y) / 2f + dx, y + dy) }
        close()
    }

    private fun DrawScope.mazorcaSombra() {
        drawPath(mazorcaForma(0.8f, 1.1f), Color.Black.copy(alpha = 0.25f))
    }

    /**
     * La mazorca colgada: las hojas vueltas hacia arriba y trenzadas hasta la vara, y la mazorca con sus hileras de granos,
     * su lado de luz y su lado de sombra. Al mantener el dedo se dora.
     */
    private fun DrawScope.mazorca(l: Float) {
        val y0 = varaEn(MAZORCA_X)
        // Las hojas trenzadas: dos tiras que se cruzan de la mazorca a la vara, y su atadura.
        val trenza = listOf(Offset(MAZORCA_X - 1.2f, 8.8f), Offset(MAZORCA_X + 0.8f, 6.8f), Offset(MAZORCA_X - 0.6f, 4.8f), Offset(MAZORCA_X + 0.3f, y0 + 0.3f))
        val otra = listOf(Offset(MAZORCA_X + 1.2f, 8.8f), Offset(MAZORCA_X - 0.8f, 6.9f), Offset(MAZORCA_X + 0.7f, 4.9f), Offset(MAZORCA_X - 0.2f, y0 + 0.3f))
        for ((pts, c) in listOf(otra to TOTOMOXTLE_OSC, trenza to TOTOMOXTLE)) {
            drawPath(Path().apply { moveTo(pts[0]); cubicTo(pts[1], pts[2], pts[3]) }, TOTOMOXTLE_OSC, style = Stroke(1.25f, cap = StrokeCap.Round))
            drawPath(Path().apply { moveTo(pts[0]); cubicTo(pts[1], pts[2], pts[3]) }, c, style = Stroke(0.8f, cap = StrokeCap.Round))
        }
        drawLine(CORDEL_OSC, Offset(MAZORCA_X - 0.7f, y0 - 0.6f), Offset(MAZORCA_X + 0.8f, y0 + 0.8f), 0.4f, StrokeCap.Round)
        // La mazorca: el fondo oscuro entre los granos, los granos en hileras y la luz de la izquierda.
        val forma = mazorcaForma()
        drawPath(forma, GRANO_OSC)
        val claro = lerp(GRANO, GRANO_LUZ, 0.5f * l)
        clipPath(forma) {
            var j = 0; var y = 8.9f
            while (y < 20f) {
                val w = anchoMazorca(y)
                for (c in -2..2) {
                    val f = (c + (j % 2) * 0.5f - 0.25f) / 2.2f
                    if (kotlin.math.abs(f) > 1f) continue
                    val x = MAZORCA_X + f * w / 2f
                    val gw = 0.78f * (1f - 0.45f * f * f)
                    val tono = lerp(claro, GRANO_OSC, (0.15f + 0.4f * f).coerceIn(0f, 0.6f))
                    drawOval(if ((j * 5 + c) % 9 == 0) lerp(tono, LADRILLO, 0.4f) else tono, Offset(x - gw / 2f, y - 0.32f), Size(gw, 0.64f))
                }
                y += 0.72f; j++
            }
            drawRect(Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.25f + 0.2f * l), Color.Transparent, Color.Black.copy(alpha = 0.22f)), MAZORCA_X - 1.8f, MAZORCA_X + 1.8f), Offset(MAZORCA_X - 2f, 8f), Size(4f, 13f))
        }
        // Las puntas de las hojas que asoman por arriba de la mazorca.
        for (dx in listOf(-1.3f, 1.2f)) hoja(Offset(MAZORCA_X + dx * 0.6f, 9.4f), Offset(MAZORCA_X + dx * 1.15f, 7.4f), 0.45f, TOTOMOXTLE)
    }
}
