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
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cubicTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo

/**
 * Arcontes: el trapo de la ventana. Un paño de lino crudo, el de la casa del salador, colgado de una caña del secadero que
 * le pasa por el dobladillo de arriba; con dos listas añil tejidas junto a la orilla, que corren alrededor como en los
 * lienzos que envolvían los rollos (el «borde azul de los rollos» de las piezas comunes del tema), y, bordada en medio, **la
 * lámpara de barro del círculo**, la de pico de las casas de Galilea, con su llama pequeña en el blanco violeta de la
 * grieta: lo que se esconde y alumbra («un trapo en la ventana para que no se vea la lámpara desde la calle»). Sin letras
 * ni cifras, sin flecos en las esquinas. Al mantener el dedo sube desde el bajo la luz de la grieta, blanca violeta, y la
 * llama, ya bajo esa luz, pasa al violeta hondo del tema para que se siga viendo.
 *
 * **[Diseño propio]**: el tema de pixel no tiene banderita. El motivo sale del cuento (la lámpara de cada noche, de 2026 a
 * 2032; el trapo de la ventana del cuarto de Ismael; el lino que teje Judit), no del emblema del tema (el amuleto en el
 * ouroboros, que es de los muebles). Nada de cruces, estrellas, peces, aureolas ni signos. El lino claro se despega del
 * cielo de noche y del monte; de día lo recortan su sombra, su canto, las listas y la lámpara de barro; y sobre la pared en
 * media luz del cuarto del círculo, el claro del lino. Los colores son los de la guía (`docs/diseno/temas/arcontes.md`: el
 * lino #EFE6D0, el barro #8A4E2B y #B9774A, la grieta #F4F1FF con su halo #9C7BFF, el violeta #5A3B8F) y los del cuadro
 * (`ColorArcontes`: la caña, el añil).
 */
internal object BanderitaArcontes : Banderita {
    private val LINO = Color(0xFFEFE6D0)
    private val LINO_LUZ = Color(0xFFFBF7EC)
    private val LINO_OSC = Color(0xFFCDBF9E)
    private val ORILLA = Color(0xFF7E6E50)
    private val ANIL = Color(0xFF2E447E)
    private val ANIL_LUZ = Color(0xFF5A74B4)
    private val CANA = Color(0xFFC2A766)
    private val CANA_LUZ = Color(0xFFE6D49C)
    private val CANA_OSC = Color(0xFF86703E)
    private val HUECO = Color(0xFF3A2E1E)
    private val BARRO = Color(0xFF8A4E2B)
    private val BARRO_CLARO = Color(0xFFB9774A)
    private val BARRO_LUZ = Color(0xFFDDA272)
    private val BARRO_OSC = Color(0xFF55301A)
    private val TIZNE = Color(0xFF2A2024)
    private val GRIETA = Color(0xFFF4F1FF)
    private val GRIETA_HALO = Color(0xFF9C7BFF)
    private val LLAMA_FUERA = Color(0xFF7457CF)
    private val VIOLETA = Color(0xFF5A3B8F)
    private val LLENO_ALTO = Color(0xFFEDE7FF)
    private val LLENO_BAJO = Color(0xFFBBA6F6)

    /** La caña: su eje y su radio; dónde acaba el lino a cada lado. */
    private const val EJE = 2.3f
    private const val RADIO = 1.1f
    private const val IZQ = 3.6f
    private const val DER = 22.4f
    /** Hasta dónde baja lo más bajo del paño (con sus hebras sueltas). */
    private const val FONDO = 38.6f

    /** El paño: el dobladillo redondeado sobre la caña, la orilla derecha que se mece un poco, el bajo y la izquierda. */
    private fun pano(): Path = Path().apply {
        moveTo(IZQ, 1.7f)
        cubicTo(Offset(IZQ, 0.6f), Offset(4.5f, 0.3f), Offset(5.4f, 0.3f))
        lineTo(20.6f, 0.3f)
        cubicTo(Offset(21.5f, 0.3f), Offset(DER, 0.6f), Offset(DER, 1.7f))
        cubicTo(Offset(22.6f, 14f), Offset(22.1f, 26f), Offset(22.8f, 36.2f))
        cubicTo(Offset(20.6f, 36.5f), Offset(18.6f, 36.7f), Offset(16.4f, 36.6f))
        cubicTo(Offset(13.8f, 36.4f), Offset(11.8f, 36.2f), Offset(9.6f, 36.4f))
        cubicTo(Offset(7.4f, 36.6f), Offset(5.2f, 36.9f), Offset(3.3f, 36.8f))
        cubicTo(Offset(3.7f, 26f), Offset(3.9f, 14f), Offset(IZQ, 1.7f))
        close()
    }

    override fun DrawScope.dibujar(lleno: Float) {
        val k = size.width / Banderita.ANCHO
        scale(k, k, Offset.Zero) {
            val l = lleno.coerceIn(0f, 1f)
            val nivel = FONDO - (FONDO - 0.3f + 0.4f) * l
            val pano = pano()
            drawPath(Path().apply { addPath(pano, Offset(0.9f, 1.2f)) }, Color.Black.copy(alpha = 0.28f))
            cana()
            tela(pano, nivel, l)
            hebras(nivel, l)
            drawPath(pano, ORILLA.copy(alpha = 0.55f), style = Stroke(0.42f))
        }
    }

    // ---------------------------------------------------------------- El lino

    /** El lino con su luz y sus pliegues, la luz que sube, el tejido, la doblez de guardarlo, las listas y la lámpara. */
    private fun DrawScope.tela(pano: Path, nivel: Float, l: Float) {
        clipPath(pano) {
            drawRect(Brush.linearGradient(listOf(LINO_LUZ, LINO, LINO_OSC), Offset(4f, 4f), Offset(24f, 34f)), Offset.Zero, Size(26f, 40f))
            if (l > 0f) {
                drawRect(Brush.verticalGradient(listOf(LLENO_ALTO, LLENO_BAJO), nivel, FONDO), Offset(0f, nivel), Size(26f, 40f - nivel))
                drawLine(Color.White.copy(alpha = 0.85f), Offset(0f, nivel), Offset(26f, nivel), 0.4f)
            }
            pliegues()
            tejido()
            dobladillo()
            listas()
            enSuSitio { lampara() }
            if (nivel > 0f) clipRect(0f, 0f, 26f, nivel) { enSuSitio { llama(LLAMA_FUERA, GRIETA_HALO, GRIETA, true) } }
            if (nivel < 40f) clipRect(0f, nivel.coerceAtLeast(0f), 26f, 40f) { enSuSitio { llama(VIOLETA, VIOLETA, LLENO_BAJO, false) } }
        }
    }

    /** La lámpara y su llama, en medio de lo que encierran las listas: un poco más chica y más abajo que como se dibujan. */
    private inline fun DrawScope.enSuSitio(crossinline bloque: DrawScope.() -> Unit) {
        withTransform({ translate(0f, 1.0f); scale(0.95f, 0.95f, Offset(13.1f, 22.7f)) }) { bloque() }
    }

    /** Los pliegues del lino, más secos y más finos que los de la lana: lomos de luz y hondonadas que bajan del dobladillo. */
    private fun DrawScope.pliegues() {
        for ((x, f) in listOf(5.9f to 0.34f, 15.6f to 0.26f, 20.8f to 0.3f)) banda(x, 0.95f, Color.White, f)
        for ((x, f) in listOf(8.4f to 0.2f, 18.3f to 0.24f, 12.2f to 0.1f)) banda(x, 1.1f, ORILLA, f)
    }

    /** Una banda vertical de [color], de [media] de medio ancho, en [x]: más fuerte en medio y arriba, nada en las orillas. */
    private fun DrawScope.banda(x: Float, media: Float, color: Color, fuerza: Float) {
        for (j in 0 until 6) {
            val y = 5f + j * 5.4f; val f = fuerza * (1f - j * 0.11f)
            drawRect(Brush.horizontalGradient(listOf(Color.Transparent, color.copy(alpha = f), Color.Transparent), x - media + j * 0.05f, x + media + j * 0.05f), Offset(x - media + j * 0.05f, y), Size(media * 2f, 5.45f))
        }
    }

    /**
     * La trama, apenas: las motas del lino (tramos cortos de hilo más grueso, claros u oscuros, sin orden), y la doblez de
     * haberlo guardado doblado: una raya de luz sobre una de sombra, de través.
     */
    private fun DrawScope.tejido() {
        for (i in 0 until 46) {
            val x = 3.8f + ((i * 37) % 47) * 0.4f; val y = 5.8f + ((i * 29) % 61) * 0.5f
            val largo = 0.8f + (i % 4) * 0.55f
            val color = if (i % 3 == 0) Color.White.copy(alpha = 0.35f) else ORILLA.copy(alpha = 0.16f)
            drawLine(color, Offset(x, y), Offset(x + largo, y + 0.04f), 0.2f, StrokeCap.Round)
        }
        drawLine(ORILLA.copy(alpha = 0.16f), Offset(3.6f, 28.9f), Offset(22.6f, 28.6f), 0.32f)
        drawLine(Color.White.copy(alpha = 0.5f), Offset(3.6f, 28.45f), Offset(22.6f, 28.15f), 0.3f)
    }

    /** El dobladillo de arriba, con la caña dentro: el bulto con su luz, la sombra donde el lino deja la caña y la costura. */
    private fun DrawScope.dobladillo() {
        drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.45f), Color.Transparent, ORILLA.copy(alpha = 0.28f), Color.Transparent), 0.4f, 4.9f), Offset(0f, 0.4f), Size(26f, 4.5f))
        var x = 4.4f
        while (x < 21.8f) { drawLine(ORILLA.copy(alpha = 0.55f), Offset(x, 5f), Offset(x + 0.55f, 5.05f), 0.24f, StrokeCap.Round); x += 1.05f }
    }

    /**
     * Las dos listas añil, una ancha y una fina por dentro, que corren alrededor junto a la orilla. Están tejidas: unas
     * pasadas más claras a lo largo de la ancha.
     */
    private fun DrawScope.listas() {
        rectangulo(5.2f, 6.9f, 20.8f, 34.0f, 0.95f, ANIL)
        rectangulo(6.4f, 8.1f, 19.6f, 32.8f, 0.4f, ANIL)
        for ((a, b) in listOf(Offset(5.2f, 6.9f) to Offset(20.8f, 6.9f), Offset(5.2f, 34.0f) to Offset(20.8f, 34.0f))) {
            var x = a.x + 0.3f
            while (x < b.x - 0.3f) { drawLine(ANIL_LUZ.copy(alpha = 0.45f), Offset(x, a.y - 0.15f), Offset(x + 0.45f, a.y - 0.15f), 0.22f); x += 1.1f }
        }
        for (x in listOf(5.2f, 20.8f)) {
            var y = 7.4f
            while (y < 33.6f) { drawLine(ANIL_LUZ.copy(alpha = 0.4f), Offset(x - 0.15f, y), Offset(x - 0.15f, y + 0.45f), 0.22f); y += 1.1f }
        }
    }

    private fun DrawScope.rectangulo(x0: Float, y0: Float, x1: Float, y1: Float, g: Float, color: Color) {
        drawRect(color, Offset(x0 - g / 2f, y0 - g / 2f), Size(x1 - x0 + g, g))
        drawRect(color, Offset(x0 - g / 2f, y1 - g / 2f), Size(x1 - x0 + g, g))
        drawRect(color, Offset(x0 - g / 2f, y0), Size(g, y1 - y0))
        drawRect(color, Offset(x1 - g / 2f, y0), Size(g, y1 - y0))
    }

    // ---------------------------------------------------------------- La lámpara bordada

    /**
     * La lámpara de barro de las casas de Galilea, de perfil: el cuerpo alto y redondo, como una lenteja gruesa, con el disco
     * de arriba hundido, y el pico corto y ancho (un tercio del largo del cuerpo), que sale de él sin estrecharse y acaba
     * redondo, donde va la mecha.
     */
    private fun silueta(): Path = Path().apply {
        moveTo(6.6f, 22.9f)
        cubicTo(Offset(6.7f, 21.0f), Offset(8.3f, 19.9f), Offset(10.0f, 19.7f))
        cubicTo(Offset(10.9f, 19.55f), Offset(11.8f, 19.55f), Offset(12.6f, 19.7f))
        cubicTo(Offset(14.2f, 19.9f), Offset(15.4f, 20.6f), Offset(16.0f, 21.3f))
        cubicTo(Offset(16.8f, 21.2f), Offset(17.9f, 21.1f), Offset(18.5f, 21.4f))
        cubicTo(Offset(19.1f, 21.7f), Offset(19.1f, 23.3f), Offset(18.5f, 23.6f))
        cubicTo(Offset(17.8f, 23.9f), Offset(16.8f, 23.9f), Offset(16.0f, 23.8f))
        cubicTo(Offset(15.4f, 25.0f), Offset(13.6f, 25.9f), Offset(11.2f, 25.9f))
        cubicTo(Offset(8.6f, 25.9f), Offset(6.6f, 24.8f), Offset(6.6f, 22.9f))
        close()
    }

    /**
     * La lámpara: su barro con la luz arriba a la izquierda, la carena, el pie, el disco hundido de arriba con el agujero de
     * echar el aceite (oscuro, con su reborde claro), el de la mecha en el pico y el tizne de la punta.
     */
    private fun DrawScope.lampara() {
        val forma = silueta()
        drawPath(Path().apply { addPath(forma, Offset(0.35f, 0.45f)) }, ORILLA.copy(alpha = 0.35f))
        drawRoundRect(BARRO_OSC, Offset(9.6f, 25.5f), Size(3.2f, 0.8f), CornerRadius(0.35f))
        drawPath(forma, Brush.linearGradient(listOf(BARRO_LUZ, BARRO_CLARO, BARRO, BARRO_OSC), Offset(8f, 19.5f), Offset(15f, 26.5f)))
        clipPath(forma) {
            drawLine(BARRO_OSC.copy(alpha = 0.45f), Offset(6.6f, 23.0f), Offset(16.0f, 23.1f), 0.32f)
            drawRadialTizne(Offset(18.4f, 22.4f), 1.4f)
        }
        drawPath(Path().apply { moveTo(7.3f, 22.0f); cubicTo(Offset(7.7f, 21.0f), Offset(8.6f, 20.4f), Offset(9.6f, 20.15f)) }, BARRO_LUZ.copy(alpha = 0.85f), style = Stroke(0.42f, cap = StrokeCap.Round))
        // El disco hundido: su reborde claro, el hondo en sombra y, en medio, el agujero de echar el aceite.
        drawOval(BARRO_LUZ, Offset(8.9f, 19.65f), Size(4.8f, 1.3f))
        drawOval(BARRO, Offset(9.35f, 19.85f), Size(3.9f, 0.95f))
        drawOval(BARRO_LUZ, Offset(10.2f, 20.0f), Size(2.1f, 0.72f))
        drawOval(TIZNE, Offset(10.45f, 20.12f), Size(1.6f, 0.5f))
        // El agujero de la mecha, en la punta del pico.
        drawOval(TIZNE, Offset(17.2f, 21.25f), Size(1.15f, 0.42f))
        drawPath(forma, BARRO_OSC.copy(alpha = 0.8f), style = Stroke(0.32f))
    }

    private fun DrawScope.drawRadialTizne(c: Offset, r: Float) {
        drawCircle(Brush.radialGradient(listOf(TIZNE.copy(alpha = 0.75f), TIZNE.copy(alpha = 0.25f), Color.Transparent), c, r), r, c)
    }

    /** Una llama en forma de gota, con lo redondo en [c] (de medio ancho [w]) y la punta en [punta]. */
    private fun gota(c: Offset, w: Float, punta: Offset): Path = Path().apply {
        val h = c.y - punta.y
        moveTo(punta)
        cubicTo(punta + Offset(-w * 0.3f, h * 0.35f), c + Offset(-w, -w * 0.9f), c + Offset(-w, 0f))
        cubicTo(c + Offset(-w, w * 0.6f), c + Offset(-w * 0.55f, w), c + Offset(0f, w))
        cubicTo(c + Offset(w * 0.55f, w), c + Offset(w, w * 0.6f), c + Offset(w, 0f))
        cubicTo(c + Offset(w, -w * 0.9f), punta + Offset(w * 0.3f, h * 0.35f), punta)
        close()
    }

    /**
     * La llama, pequeña, sobre la mecha: el halo violeta que tiñe el lino alrededor, la gota de fuera, la de en medio y el
     * corazón blanco. [halo]: si lleva el halo (sobre la luz que sube, no).
     */
    private fun DrawScope.llama(fuera: Color, medio: Color, dentro: Color, halo: Boolean) {
        val base = Offset(17.75f, 20.9f)
        val centro = Offset(18.0f, 17.3f)
        if (halo) drawCircle(Brush.radialGradient(listOf(GRIETA_HALO.copy(alpha = 0.6f), GRIETA_HALO.copy(alpha = 0.2f), Color.Transparent), centro, 6.6f), 6.6f, centro)
        drawLine(TIZNE, base + Offset(0f, 0.8f), base + Offset(0.05f, -0.1f), 0.45f, StrokeCap.Round)
        drawPath(gota(base + Offset(0f, -1.2f), 1.5f, Offset(18.7f, 13.2f)), fuera)
        drawPath(gota(base + Offset(0f, -1.0f), 1.05f, Offset(18.45f, 14.8f)), medio)
        drawPath(gota(base + Offset(0f, -0.85f), 0.58f, Offset(18.15f, 16.8f)), dentro)
    }

    // ---------------------------------------------------------------- La caña y las hebras

    /** La caña del secadero, tendida: su luz arriba, sus nudos, la punta de la izquierda cerrada y la de la derecha, hueca. */
    private fun DrawScope.cana() {
        val y0 = EJE - RADIO
        drawRoundRect(Color.Black.copy(alpha = 0.25f), Offset(1.2f, y0 + 0.8f), Size(24.4f, RADIO * 2f), CornerRadius(RADIO))
        drawRoundRect(Brush.verticalGradient(listOf(CANA_LUZ, CANA, CANA_OSC), y0, y0 + RADIO * 2f), Offset(0.5f, y0), Size(25f, RADIO * 2f), CornerRadius(RADIO, 0.6f))
        drawLine(Color.White.copy(alpha = 0.45f), Offset(1.2f, y0 + 0.5f), Offset(25f, y0 + 0.5f), 0.35f, StrokeCap.Round)
        for (x in listOf(1.9f, 24.0f)) {
            drawLine(CANA_OSC, Offset(x, y0 - 0.1f), Offset(x, y0 + RADIO * 2f + 0.1f), 0.45f)
            drawLine(CANA_LUZ, Offset(x + 0.35f, y0 + 0.1f), Offset(x + 0.35f, y0 + RADIO * 2f - 0.1f), 0.22f)
        }
        // La boca hueca de la caña, cortada.
        drawOval(CANA_LUZ, Offset(24.85f, y0 - 0.05f), Size(0.85f, RADIO * 2f + 0.1f))
        drawOval(HUECO, Offset(25.05f, y0 + 0.35f), Size(0.5f, RADIO * 2f - 0.7f))
    }

    /** Unas hebras sueltas del bajo, de lino; las que ya cubrió la luz, de su color. */
    private fun DrawScope.hebras(nivel: Float, l: Float) {
        for ((x, largo) in listOf(6.4f to 1.4f, 7.0f to 0.9f, 14.6f to 1.2f, 19.9f to 1.6f, 20.5f to 0.8f)) {
            val y = 36.5f + (x - 13f) * -0.01f
            val luz = l > 0f && y + largo > nivel
            drawLine(if (luz) LLENO_BAJO else LINO_OSC, Offset(x, y), Offset(x + 0.15f, y + largo), 0.22f, StrokeCap.Round)
        }
    }
}
