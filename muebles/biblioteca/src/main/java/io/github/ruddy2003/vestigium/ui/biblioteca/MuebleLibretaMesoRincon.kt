package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.ALGODON
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.ALMAGRE
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.AMATE
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.AMATE_CLARO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.AGUA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.AZUL
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.BARRO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.BARRO_OSC
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.BRASA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.CALIZA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.CINABRIO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.ESTUCO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.ESTUCO_HONDO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.FRANJA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.HENEQUEN
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.HENEQUEN_OSC
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.JICARA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.LLAMA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.NEGRO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.OCOTE
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.OXIDO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.PALMA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.PALMA_OSC
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.PANO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.PANO_LUZ
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.PISO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.ZAPOTE
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.ZAPOTE_OSC
import io.github.ruddy2003.vestigium.ui.biblioteca.SitioLibretaMeso.Companion.CANTO
import io.github.ruddy2003.vestigium.ui.biblioteca.SitioLibretaMeso.Companion.CARA
import io.github.ruddy2003.vestigium.ui.biblioteca.SitioLibretaMeso.Companion.DX
import io.github.ruddy2003.vestigium.ui.biblioteca.SitioLibretaMeso.Companion.DY
import io.github.ruddy2003.vestigium.ui.biblioteca.SitioLibretaMeso.Companion.FRANJA as Y_FRANJA
import io.github.ruddy2003.vestigium.ui.biblioteca.SitioLibretaMeso.Companion.FRISO
import io.github.ruddy2003.vestigium.ui.biblioteca.SitioLibretaMeso.Companion.HONDO
import io.github.ruddy2003.vestigium.ui.biblioteca.SitioLibretaMeso.Companion.MURO_BAJO
import io.github.ruddy2003.vestigium.ui.biblioteca.SitioLibretaMeso.Companion.PISO as Y_PISO
import io.github.ruddy2003.vestigium.ui.biblioteca.SitioLibretaMeso.Companion.VIGA
import io.github.ruddy2003.vestigium.ui.biblioteca.SitioLibretaMeso.Companion.ZOCALO
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import kotlin.math.ceil

/**
 * El rincón de la libreta de Mesoamérica, sin el códice: el muro del cuarto del escriba (la viga, la banda pintada, el paño ocre
 * con su paño de luz, su grieta, su repaso y el hollín de la tea, el zócalo con su desconchón), la puerta de la izquierda con la
 * manta recogida, la banqueta estucada con su huella, su canto y su cara de almagre gastada, el piso, la tea de ocote en su
 * soporte de barro y lo de delante (la media concha con el pincel, la jícara del agua, el chiquihuite con los rollos de amate,
 * los cacles y dos recortes de amate en el piso).
 */
internal object RinconLibretaMeso {

    // ---------------------------------------------------------------- el muro

    fun DrawScope.muro(s: SitioLibretaMeso, l: LuzLibretaMeso) {
        val U = s.U
        val w = size.width
        // El paño ocre claro, con su luz; encima, el paño de la puerta (sol o luna) y las pinceladas del estuco.
        val pano = Rect(0f, VIGA * U, w, MURO_BAJO * U)
        planoMeso(l, pano, PANO, sol = 1f, tea = 1f)
        panoPuerta(s, l)
        for (k in 0 until 22) {
            val x = w * azar(711, k); val y = (FRISO + 6f + (ZOCALO - FRISO - 12f) * azar(712, k)) * U
            val largo = (14f + 22f * azar(713, k)) * U
            val c = l.c(if (k % 3 == 0) Color(0xFFEFD8A8) else Color(0xFFD6BA84), Offset(x, y)).copy(alpha = 0.18f + 0.12f * azar(714, k))
            drawOval(c, Offset(x - largo / 2f, y - largo * 0.12f), Size(largo, largo * 0.26f))
        }
        // El repaso: un parche de estuco más nuevo, un poco más claro, con su borde.
        val rp = Path().apply {
            val c = s.p(s.W * 0.47f, 70f)
            moveTo(c.x - 22f * U, c.y - 6f * U); quadraticTo(c.x - 8f * U, c.y - 14f * U, c.x + 14f * U, c.y - 10f * U)
            quadraticTo(c.x + 26f * U, c.y - 2f * U, c.x + 18f * U, c.y + 9f * U); quadraticTo(c.x - 2f * U, c.y + 15f * U, c.x - 18f * U, c.y + 8f * U)
            close()
        }
        drawPath(rp, l.c(Color(0xFFEAD4A6), s.p(s.W * 0.47f, 70f)).copy(alpha = 0.45f))
        drawPath(rp, l.c(Color(0xFFB89A68), s.p(s.W * 0.47f, 70f)).copy(alpha = 0.14f), style = Stroke(0.6f * U))
        // La grieta, de la banda hacia abajo.
        val gx = s.W * 0.6f
        val grieta = Path().apply {
            moveTo(gx * U, (FRISO + 1f) * U); lineTo((gx + 3f) * U, (FRISO + 9f) * U); lineTo((gx + 1f) * U, (FRISO + 16f) * U)
            lineTo((gx + 5f) * U, (FRISO + 27f) * U); lineTo((gx + 3.5f) * U, (FRISO + 34f) * U)
            moveTo((gx + 1f) * U, (FRISO + 16f) * U); lineTo((gx - 3f) * U, (FRISO + 22f) * U)
        }
        drawPath(grieta, l.c(Color(0xFF7A6040), s.p(gx, 40f)).copy(alpha = 0.6f), style = Stroke(0.8f * U, cap = StrokeCap.Round))
        drawPath(grieta, l.c(Color(0xFFF6E6C0), s.p(gx, 40f)).copy(alpha = 0.4f), style = Stroke(0.5f * U, cap = StrokeCap.Round).let { it })
        // El hollín que la tea deja encima, en el muro, hasta la banda: una mancha blanda, más honda en su eje.
        val hc = Offset(s.teaX * U, (FRISO + 32f) * U)
        val hr = 22f * U
        scale(1f, 2f, hc) {
            drawCircle(Brush.radialGradient(listOf(Color(0xFF2A1E18).copy(alpha = 0.2f), Color(0xFF2A1E18).copy(alpha = 0.08f), Color.Transparent), hc, hr), hr, hc)
        }
        zocalo(s, l)
        friso(s, l)
    }

    /**
     * El paño de la puerta en el muro: una imagen chica (un píxel cada 8 dp) con lo que alumbra en cada punto, estirada con
     * suavizado: así su borde es blando y tiene la forma del vano, sin recuadros.
     */
    private fun DrawScope.panoPuerta(s: SitioLibretaMeso, l: LuzLibretaMeso) {
        val U = s.U
        val paso = 8f
        val ancho = 140f
        val iw = ceil(ancho / paso).toInt() + 1
        val ih = ceil((MURO_BAJO - FRISO) / paso).toInt() + 1
        val img = ImageBitmap(iw, ih)
        val muestra = l.c(PANO, s.p(70f, 100f), pano = false)
        val color = if (l.oscuro) l.noche(PANO, 0f, LuzLibretaMeso.LUNA_CUARTO * s.luna(s.p(60f, 100f)) + LuzLibretaMeso.LUNA * 1.6f) else mezcla(muestra, l.alSol(PANO_LUZ), 0.9f)
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(img), Size(iw.toFloat(), ih.toFloat())) {
            for (j in 0 until ih) for (i in 0 until iw) {
                val a = s.pano(s.p(i * paso, FRISO + j * paso))
                if (a > 0.01f) drawRect(color.copy(alpha = a * (if (l.oscuro) 0.75f else 0.8f)), Offset(i.toFloat(), j.toFloat()), Size(1f, 1f))
            }
        }
        clipRect(0f, FRISO * U, size.width, MURO_BAJO * U) {
            drawImage(img, IntOffset.Zero, IntSize(iw, ih), IntOffset((-paso * 0.5f * U).toInt(), ((FRISO - paso * 0.5f) * U).toInt()),
                IntSize((iw * paso * U).toInt(), (ih * paso * U).toInt()), filterQuality = FilterQuality.Low)
        }
    }

    /** El zócalo rojo óxido detrás de la banqueta, con su filo de arriba y un desconchón que deja ver la caliza. */
    private fun DrawScope.zocalo(s: SitioLibretaMeso, l: LuzLibretaMeso) {
        val U = s.U
        val r = Rect(0f, ZOCALO * U, size.width, MURO_BAJO * U)
        planoMeso(l, r, OXIDO, sol = 0.95f)
        drawRect(l.c(Color(0xFFC0705A), s.p(s.W / 2f, ZOCALO)), Offset(0f, ZOCALO * U), Size(size.width, 1.1f * U))
        val d = s.p(s.W * 0.36f, ZOCALO + 6f)
        val hueco = Path().apply {
            moveTo(d.x - 9f * U, d.y - 3f * U); lineTo(d.x - 2f * U, d.y - 5.5f * U); lineTo(d.x + 8f * U, d.y - 3.5f * U)
            lineTo(d.x + 11f * U, d.y + 1.5f * U); lineTo(d.x + 3f * U, d.y + 5f * U); lineTo(d.x - 7f * U, d.y + 3f * U); close()
        }
        drawPath(hueco, l.c(CALIZA, d, sol = 0.8f))
        drawPath(hueco, l.c(Color(0xFF5E2216), d).copy(alpha = 0.7f), style = Stroke(0.7f * U))
    }

    /**
     * Arriba, de lado a lado: la viga de chicozapote y, debajo, la banda pintada del cuarto (la del Ideario, citada): estuco crema
     * entre filetes de negro de humo, con su hilera de grecas escalonadas (el escalón que sube y el gancho que se enrosca), una en
     * cinabrio y otra en azul maya, y la raya azul de debajo.
     */
    private fun DrawScope.friso(s: SitioLibretaMeso, l: LuzLibretaMeso) {
        val U = s.U
        val w = size.width
        val g0 = VIGA + 2.4f; val g1 = FRISO - 3f
        val banda = Rect(0f, VIGA * U, w, (g1 + 1.2f) * U)
        planoMeso(l, banda, ESTUCO, sol = 1f)
        val rojo = Path(); val azul = Path()
        val gh = (g1 - g0) * 0.78f * U
        var gx = -gh * 0.4f; var gk = 0
        while (gx < w) {
            val o = Offset(gx, g0 * U + (g1 - g0) * 0.11f * U)
            (if (gk % 2 == 0) rojo else azul).apply {
                moveTo(o.x, o.y + gh); lineTo(o.x, o.y + gh * 0.66f); lineTo(o.x + gh * 0.22f, o.y + gh * 0.66f); lineTo(o.x + gh * 0.22f, o.y + gh * 0.33f)
                lineTo(o.x + gh * 0.44f, o.y + gh * 0.33f); lineTo(o.x + gh * 0.44f, o.y); lineTo(o.x + gh * 1.12f, o.y); lineTo(o.x + gh * 1.12f, o.y + gh * 0.62f)
                lineTo(o.x + gh * 0.78f, o.y + gh * 0.62f); lineTo(o.x + gh * 0.78f, o.y + gh * 0.32f)
            }
            gx += gh * 1.25f; gk++
        }
        val trazo = Stroke(gh * 0.17f)
        drawPath(rojo, l.plano(CINABRIO, 0f, w, banda.center.y), style = trazo)
        drawPath(azul, l.plano(AZUL, 0f, w, banda.center.y), style = trazo)
        if (l.oscuro) { drawPath(rojo, l.charco(CINABRIO), style = trazo); drawPath(azul, l.charco(AZUL), style = trazo) }
        val humo = l.plano(NEGRO, 0f, w, g0 * U)
        drawRect(humo, Offset(0f, VIGA * U), Size(w, (g0 - VIGA + 0.6f) * U))
        drawRect(humo, Offset(0f, (g1 - 0.6f) * U), Size(w, 1.8f * U))
        drawRect(l.plano(AZUL, 0f, w, (g1 + 3f) * U), Offset(0f, (g1 + 2.4f) * U), Size(w, 1.6f * U))
        // La viga, con su canto de luz y su sombra blanda en la banda.
        drawRect(l.sombra(0.16f), Offset(0f, VIGA * U), Size(w, 2.6f * U))
        drawRect(l.sombra(0.08f), Offset(0f, VIGA * U), Size(w, 4.6f * U))
        val viga = Rect(0f, 0f, w, VIGA * U)
        planoMeso(l, viga, ZAPOTE, sol = 0.8f)
        for (k in 0 until 7) {
            val yy = (0.8f + 5.4f * azar(721, k)) * U
            val xa = w * azar(722, k); val la = (40f + 70f * azar(723, k)) * U
            drawLine(l.c(ZAPOTE_OSC, Offset(xa, yy)).copy(alpha = 0.45f), Offset(xa, yy), Offset(xa + la, yy + 0.4f * U), 0.6f * U)
        }
        drawRect(l.c(Color(0xFF3A1C12), Offset(w / 2f, VIGA * U)).copy(alpha = 0.7f), Offset(0f, (VIGA - 1f) * U), Size(w, 1f * U))
        drawRect(l.filo(0.25f, s.p(s.W - 40f, 0f)), Offset(0f, 0f), Size(w, 1f * U))
    }

    // ---------------------------------------------------------------- la puerta y la manta

    /**
     * La puerta de la izquierda: el vano con lo de fuera (de día, la plaza al sol; de noche, el azul hondo con la luna), su
     * dintel, la jamba con su grueso y la manta de algodón recogida a un lado, con sus listas azules y rojas y su atadura.
     */
    fun DrawScope.puerta(s: SitioLibretaMeso, l: LuzLibretaMeso) {
        val U = s.U
        val j = s.jamba
        val umbral = 222f
        val vano = Rect(-10f * U, 30f * U, j * U, umbral * U)
        // Lo de fuera: de día, cielo pálido, el muro lejano y la plaza al sol; de noche, el azul hondo y la luna en el muro lejano.
        if (l.oscuro) {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF16213C), Color(0xFF1C2A48), Color(0xFF141C30)), vano.top, vano.bottom), vano.topLeft, vano.size)
            drawRect(Color(0xFF34436A), Offset(vano.left, 120f * U), Size(vano.width, 3f * U))
            drawRect(Color(0xFF263252), Offset(vano.left, 123f * U), Size(vano.width, 46f * U))
            drawRect(Color(0xFF1E2944), Offset(vano.left, 169f * U), Size(vano.width, vano.bottom - 169f * U))
        } else {
            drawRect(Brush.verticalGradient(listOf(Color(0xFFDCE6E2), Color(0xFFEEEBDC)), vano.top, 120f * U), vano.topLeft, Size(vano.width, 120f * U - vano.top))
            drawRect(Color(0xFFF4E6C6), Offset(vano.left, 120f * U), Size(vano.width, 49f * U))
            drawRect(Color(0xFFE0CDA4), Offset(vano.left, 120f * U), Size(vano.width, 1.6f * U))
            drawRect(Color(0xFFF6E8C8), Offset(vano.left, 169f * U), Size(vano.width, vano.bottom - 169f * U))
        }
        // La jamba: el grueso del muro, de cara a la puerta (a la sombra de día; de noche, con el frío de la luna).
        val jamba = Path().apply {
            moveTo(j * U, 30f * U); lineTo((j + 6f) * U, 33f * U); lineTo((j + 6f) * U, (umbral - 2f) * U); lineTo(j * U, umbral * U); close()
        }
        drawPath(jamba, l.c(Color(0xFFCDB284), s.p(j + 3f, 120f), sol = 0.55f, tea = 0.2f))
        drawLine(l.frio(0.55f, s.p(j, 100f)), Offset(j * U, 32f * U), Offset(j * U, (umbral - 1f) * U), 1.1f * U)
        drawLine(l.filo(0.35f, s.p(j, 100f)), Offset(j * U, 32f * U), Offset(j * U, (umbral - 1f) * U), 0.8f * U)
        // El dintel de chicozapote.
        val dintel = Rect(-10f * U, 25f * U, (j + 10f) * U, 32f * U)
        planoMeso(l, dintel, ZAPOTE, sol = 0.7f)
        drawRect(l.c(Color(0xFF3A1C12), dintel.center).copy(alpha = 0.6f), Offset(dintel.left, dintel.bottom - 1f * U), Size(dintel.width, 1f * U))
        manta(s, l)
    }

    /** La manta de algodón colgada de su vara, recogida a la izquierda con una atadura roja: pliegues de pie y sus listas. */
    private fun DrawScope.manta(s: SitioLibretaMeso, l: LuzLibretaMeso) {
        val U = s.U
        val vara = 33f
        val nudo = 124f
        val pie = 221f
        val forma = Path().apply {
            moveTo(-4f * U, vara * U); lineTo(24f * U, vara * U)
            cubicTo(20f * U, 70f * U, 14f * U, 104f * U, 12f * U, nudo * U)
            cubicTo(13f * U, 150f * U, 20f * U, 190f * U, 21f * U, pie * U)
            lineTo(-4f * U, pie * U); close()
        }
        val c0 = s.p(8f, 120f)
        drawPath(forma, l.c(ALGODON, c0, sol = if (l.oscuro) 1f else 0.85f, tea = 0f))
        clipPath(forma) {
            // Los pliegues: bandas de pie, cada una con su lado en sombra; de noche, la luna en los filos.
            for (k in 0 until 6) {
                val x = (-2f + k * 4.6f) * U
                drawRect(l.sombra(0.12f + 0.04f * (k % 2)), Offset(x + 2.2f * U, vara * U), Size(1.8f * U, (pie - vara) * U))
                drawRect(if (l.oscuro) l.frio(0.35f, c0) else l.filo(0.28f, c0), Offset(x, vara * U), Size(0.9f * U, (pie - vara) * U))
            }
            // Las listas tejidas, abajo: azul, crema, rojo.
            val y0 = 196f
            drawRect(l.c(AZUL, s.p(8f, y0)), Offset(-4f * U, y0 * U), Size(30f * U, 3f * U))
            drawRect(l.c(CINABRIO, s.p(8f, y0 + 5f)), Offset(-4f * U, (y0 + 5f) * U), Size(30f * U, 2f * U))
            drawRect(l.c(AZUL, s.p(8f, y0 + 9f)), Offset(-4f * U, (y0 + 9f) * U), Size(30f * U, 1.2f * U))
            drawRect(l.sombra(0.18f), Offset(-4f * U, (nudo - 6f) * U), Size(30f * U, 12f * U))
        }
        drawPath(forma, l.sombra(0.35f), style = Stroke(0.7f * U))
        // La atadura roja.
        val at = s.p(12f, nudo)
        drawRoundRect(l.c(CINABRIO, at), Offset(-4f * U, at.y - 2.4f * U), Size(18f * U, 4.8f * U), CornerRadius(2f * U))
        drawLine(l.c(CINABRIO, at), Offset(at.x + 1f * U, at.y), Offset(at.x + 4f * U, at.y + 12f * U), 1.4f * U, StrokeCap.Round)
        drawLine(l.c(FRANJA, at), Offset(at.x, at.y + 1f * U), Offset(at.x + 1.5f * U, at.y + 13f * U), 1.2f * U, StrokeCap.Round)
        // La vara.
        drawLine(l.c(ZAPOTE, s.p(10f, vara)), Offset(-6f * U, vara * U), Offset(28f * U, vara * U), 2.2f * U, StrokeCap.Round)
    }

    // ---------------------------------------------------------------- la banqueta y el piso

    /**
     * La banqueta de mampostería estucada que corre por el muro: su huella de estuco crema (vista un poco desde arriba) con el canto
     * comido, su cara de almagre gastado (asoma el estuco en los cantos y donde rozan los pies) y la franja de cinabrio al pie; el
     * piso de estuco delante y, a la izquierda, en el umbral de la puerta.
     */
    fun DrawScope.banqueta(s: SitioLibretaMeso, l: LuzLibretaMeso) {
        val U = s.U
        val w = size.width
        val x0 = s.jamba + 6f
        // El piso: del umbral (al fondo, junto a la puerta) hasta abajo.
        val piso = Rect(0f, 222f * U, w, size.height)
        planoMeso(l, piso, PISO, sol = 0.9f)
        for (k in 0 until 9) {
            val x = w * azar(731, k); val y = (224f + 30f * azar(732, k)) * U
            drawLine(l.c(Color(0xFFB0A288), Offset(x, y)).copy(alpha = 0.4f), Offset(x, y), Offset(x + (12f + 20f * azar(733, k)) * U, y + 1f * U), 0.6f * U)
        }
        // La huella, de la esquina de la puerta al borde derecho.
        val a = s.banco(x0, 0f); val b = s.banco(s.W + 40f, 0f); val c = s.banco(s.W + 40f, HONDO); val d = s.banco(x0, HONDO)
        val huella = Path().apply { moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close() }
        planoMeso(l, huella, ESTUCO, Rect(a.x, d.y, w, a.y), sol = 1f)
        // La sombra del muro y de la viga al fondo de la huella.
        drawRect(l.sombra(0.1f), Offset(0f, MURO_BAJO * U), Size(w, 2.5f * U))
        // La cara de almagre.
        val cara = Rect(x0 * U, CARA * U, w, Y_PISO * U)
        planoMeso(l, cara, ALMAGRE, sol = 0.8f)
        // El estuco que asoma: en la esquina, junto al canto y donde rozan los pies.
        for (k in 0 until 7) {
            val x = (x0 + 14f + (s.W - x0 - 20f) * azar(741, k)) * U
            val y = (if (k % 3 == 0) CARA + 1.5f else Y_FRANJA - 3.5f - 5f * azar(742, k)) * U
            val an = (10f + 18f * azar(743, k)) * U
            drawOval(l.c(ESTUCO_HONDO, Offset(x + an / 2f, y), sol = 0.8f).copy(alpha = 0.3f), Offset(x, y), Size(an, an * 0.2f))
        }
        drawRect(l.c(ESTUCO_HONDO, s.p(x0, 215f), sol = 0.8f).copy(alpha = 0.45f), Offset(x0 * U, CARA * U), Size(2.2f * U, (Y_PISO - CARA) * U))
        // La franja de cinabrio al pie.
        planoMeso(l, Rect(x0 * U, Y_FRANJA * U, w, Y_PISO * U), FRANJA, sol = 0.8f)
        drawRect(l.sombra(0.25f), Offset(x0 * U, (Y_PISO - 0.8f) * U), Size(w, 0.8f * U))
        // El canto: el filo redondeado de la huella, más claro, comido en dos sitios.
        val canto = Rect(x0 * U, CANTO * U, w, CARA * U)
        planoMeso(l, canto, ESTUCO, sol = 0.9f)
        drawRect(l.filo(0.4f, s.p(s.W * 0.7f, CANTO)), Offset(x0 * U, CANTO * U), Size(w, 0.9f * U))
        drawRect(l.sombra(0.22f), Offset(x0 * U, (CARA - 0.7f) * U), Size(w, 1f * U))
        for (k in 0 until 3) {
            val x = (x0 + 30f + (s.W - x0 - 60f) * azar(751, k)) * U
            drawOval(l.c(Color(0xFFB59C7E), Offset(x, CANTO * U)), Offset(x, (CANTO + 0.6f) * U), Size((7f + 6f * azar(752, k)) * U, 2.6f * U))
        }
        // La esquina de la banqueta junto a la puerta: su arista, con el frío de la luna de noche.
        drawLine(l.frio(0.6f, s.p(x0, 215f)), Offset(x0 * U, CANTO * U), Offset(x0 * U, Y_PISO * U), 1f * U)
        drawLine(l.frio(0.5f, s.p(x0, 190f)), a, d, 0.9f * U)
        // La sombra de la banqueta en el piso.
        drawRect(l.sombra(0.2f), Offset(x0 * U, Y_PISO * U), Size(w, 2.4f * U))
        drawRect(l.sombra(0.1f), Offset(x0 * U, Y_PISO * U), Size(w, 5f * U))
    }

    // ---------------------------------------------------------------- la tea de ocote

    /**
     * La tea de ocote en su soporte de barro, a la derecha de la banqueta (la del Ideario): el soporte, un vaso de barro con su
     * banda de cinabrio, y el haz de astillas de ocote atado con henequén. De día, apagada, con la punta tiznada; de noche, ardiendo,
     * con su resplandor y su hilo de humo negro.
     */
    fun DrawScope.tea(s: SitioLibretaMeso, l: LuzLibretaMeso) {
        val U = s.U
        val pie = s.teaPie
        val an = 21f * U; val al = 23f * U
        // La sombra: de día, a la derecha en la huella; de noche, la llama está encima: un charco de sombra al pie.
        drawOval(l.sombra(if (l.oscuro) 0.4f else 0.26f), Offset(pie.x - an * 0.5f + (if (l.oscuro) 0f else 4f * U), pie.y - 3f * U), Size(an * 1.25f, 6f * U))
        // El haz de astillas de ocote, apretado, un poco más ancho arriba, con su luz de cilindro y sus astillas a lo largo.
        val boca = Offset(pie.x, pie.y - al)
        val tope = s.llama.y + 8f * U
        val ab = 4.4f * U; val at = 5.8f * U
        val haz = Path().apply {
            moveTo(boca.x - ab, boca.y + 2f * U); lineTo(boca.x - at, tope + 1.6f * U)
            lineTo(boca.x - at * 0.45f, tope - 1.2f * U); lineTo(boca.x + at * 0.1f, tope + 0.8f * U); lineTo(boca.x + at * 0.6f, tope - 1.6f * U)
            lineTo(boca.x + at, tope + 1.2f * U); lineTo(boca.x + ab, boca.y + 2f * U); close()
        }
        val medio = Offset(boca.x, (boca.y + tope) / 2f)
        drawPath(haz, Brush.horizontalGradient(listOf(l.c(OCOTE, medio, sol = 1f, tea = 0.5f), l.c(OCOTE, medio, sol = 0.7f, tea = 0.8f),
            l.c(Color(0xFF8A5A2C), medio, sol = 0.35f, tea = 1f)), boca.x - at, boca.x + at))
        val veta = l.c(Color(0xFF6E4422), medio, sol = 0.6f).copy(alpha = 0.6f)
        for (k in 0 until 4) {
            val f = (k + 1) / 5f - 0.5f
            drawLine(veta, Offset(boca.x + ab * 2f * f, boca.y + 1f * U), Offset(boca.x + at * 2f * f, tope + 3f * U), 0.6f * U)
        }
        drawLine(l.filo(0.4f, medio), Offset(boca.x - ab + 0.8f * U, boca.y), Offset(boca.x - at + 0.8f * U, tope + 3f * U), 0.8f * U)
        // La punta: tiznada de día; de noche, la brasa bajo la llama.
        val punta = Path().apply {
            moveTo(boca.x - at, tope + 1.6f * U); lineTo(boca.x - at * 0.45f, tope - 1.2f * U); lineTo(boca.x + at * 0.1f, tope + 0.8f * U)
            lineTo(boca.x + at * 0.6f, tope - 1.6f * U); lineTo(boca.x + at, tope + 1.2f * U); lineTo(boca.x + at * 0.98f, tope + 7f * U)
            lineTo(boca.x + at * 0.3f, tope + 5.4f * U); lineTo(boca.x - at * 0.4f, tope + 7.6f * U); lineTo(boca.x - at * 0.99f, tope + 6f * U); close()
        }
        drawPath(punta, if (l.oscuro) Color(0xFF3A1408) else Color(0xFF2A1A12))
        if (l.oscuro) drawLine(BRASA, Offset(boca.x - at, tope + 1.6f * U), Offset(boca.x + at, tope + 1.2f * U), 1.6f * U, StrokeCap.Round)
        // Las dos ataduras de henequén.
        for (y in floatArrayOf(boca.y - 14f * U, tope + 16f * U)) {
            val ancho = ab + (at - ab) * ((boca.y - y) / (boca.y - tope))
            drawLine(l.c(HENEQUEN_OSC, Offset(boca.x, y), sol = 0.6f, tea = 0.7f), Offset(boca.x - ancho, y + 1.2f * U), Offset(boca.x + ancho, y + 0.6f * U), 2.4f * U)
            drawLine(l.c(HENEQUEN, Offset(boca.x, y), sol = 0.9f, tea = 0.7f), Offset(boca.x - ancho, y + 0.6f * U), Offset(boca.x + ancho, y), 1.6f * U)
        }
        // El vaso de barro: cuerpo con su luz de cilindro, banda de cinabrio, la boca y el filo.
        val cuerpo = Path().apply {
            moveTo(pie.x - an * 0.42f, pie.y); lineTo(pie.x - an * 0.5f, boca.y + 3f * U)
            quadraticTo(pie.x, boca.y + 6f * U, pie.x + an * 0.5f, boca.y + 3f * U); lineTo(pie.x + an * 0.42f, pie.y)
            quadraticTo(pie.x, pie.y + 3f * U, pie.x - an * 0.42f, pie.y); close()
        }
        val cilindro = Brush.horizontalGradient(listOf(
            l.c(BARRO, Offset(pie.x - an * 0.5f, pie.y - al / 2f), sol = 1f, tea = 0.7f),
            l.c(BARRO, Offset(pie.x, pie.y - al / 2f), sol = 0.75f, tea = 0.9f),
            l.c(BARRO_OSC, Offset(pie.x + an * 0.5f, pie.y - al / 2f), sol = 0.3f, tea = 1f)), pie.x - an * 0.5f, pie.x + an * 0.5f)
        drawPath(cuerpo, cilindro)
        drawRect(l.c(CINABRIO, Offset(pie.x, pie.y - al * 0.45f), sol = 0.7f), Offset(pie.x - an * 0.47f, pie.y - al * 0.55f), Size(an * 0.94f, 3.2f * U))
        drawRect(l.c(Color(0xFF2A1810), Offset(pie.x, pie.y - al * 0.45f)).copy(alpha = 0.55f), Offset(pie.x - an * 0.47f, pie.y - al * 0.55f + 3.2f * U), Size(an * 0.94f, 0.7f * U))
        drawOval(l.c(BARRO_OSC, boca, sol = 0.4f, tea = 1f), Offset(pie.x - an * 0.5f, boca.y + 0.6f * U), Size(an, 5f * U))
        drawOval(l.c(Color(0xFF3A2014), boca), Offset(pie.x - an * 0.4f, boca.y + 1.6f * U), Size(an * 0.8f, 3f * U))
        drawLine(l.filo(0.45f, boca), Offset(pie.x - an * 0.46f, boca.y + 4f * U), Offset(pie.x - an * 0.4f, pie.y - 2f * U), 0.9f * U)
        drawLine(l.frio(0.45f, boca), Offset(pie.x - an * 0.46f, boca.y + 4f * U), Offset(pie.x - an * 0.4f, pie.y - 2f * U), 0.9f * U)
        if (l.oscuro) llama(s)
    }

    /** La llama de la tea: su resplandor (un degradado chico), tres lenguas de fuego y el hilo de humo negro que sube. */
    private fun DrawScope.llama(s: SitioLibretaMeso) {
        val U = s.U
        val c = s.llama
        drawCircle(Brush.radialGradient(listOf(LLAMA.copy(alpha = 0.55f), BRASA.copy(alpha = 0.22f), Color.Transparent), c, 34f * U), 34f * U, c)
        val humo = Path().apply {
            moveTo(c.x, c.y - 16f * U)
            cubicTo(c.x - 6f * U, c.y - 30f * U, c.x + 7f * U, c.y - 42f * U, c.x - 2f * U, c.y - 58f * U)
            cubicTo(c.x - 8f * U, c.y - 68f * U, c.x + 3f * U, c.y - 76f * U, c.x - 1f * U, c.y - 88f * U)
        }
        drawPath(humo, Color(0xFF120C0A).copy(alpha = 0.5f), style = Stroke(1.6f * U, cap = StrokeCap.Round))
        fun lengua(alto: Float, ancho: Float, inclina: Float, col: Color) {
            val p = Path().apply {
                moveTo(c.x - ancho, c.y + 6f * U)
                cubicTo(c.x - ancho * 1.1f, c.y - alto * 0.3f, c.x + inclina - ancho * 0.3f, c.y - alto * 0.7f, c.x + inclina, c.y - alto)
                cubicTo(c.x + inclina + ancho * 0.2f, c.y - alto * 0.6f, c.x + ancho * 1.1f, c.y - alto * 0.3f, c.x + ancho, c.y + 6f * U)
                close()
            }
            drawPath(p, col)
        }
        lengua(22f * U, 6.5f * U, -2f * U, Color(0xFFE8622A))
        lengua(16f * U, 4.6f * U, 1f * U, Color(0xFFFFA23C))
        lengua(10f * U, 2.6f * U, 0f, Color(0xFFFFE6A0))
    }

    // ---------------------------------------------------------------- lo de delante

    /**
     * Lo de delante, a la izquierda: en la huella, la media concha con el rojo de cinabrio y el pincel cruzado encima, y la jícara
     * con el agua de lavar los pinceles; al pie de la banqueta, el chiquihuite de palma con las tiras de amate en blanco enrolladas.
     */
    fun DrawScope.delante(s: SitioLibretaMeso, l: LuzLibretaMeso) {
        concha(s, l, s.banco(s.jamba + 28f, 9f))
        // La jícara, en el canto, al pie del pliegue del fondo (o junto a la tapa, si no hay páginas tendidas).
        jicara(s, l, s.banco(if (s.tendidas == 0) s.tapaIzq - 26f else s.tapaIzq - s.pc + 8f, 4f))
        chiquihuite(s, l, s.p(s.jamba + 52f, 251f))
        cacles(s, l, s.p(s.W * 0.6f, 248f))
        // Dos recortes de amate caídos en el piso, junto al cesto.
        val U = s.U
        for (k in 0 until 2) {
            val c = s.p(s.jamba + 80f + k * 13f, 246.5f + k * 4.5f)
            val f = Path().apply {
                moveTo(c.x - 5f * U, c.y - 1.2f * U); lineTo(c.x + 1f * U, c.y - 2.2f * U - k * 0.6f * U); lineTo(c.x + 5.5f * U, c.y - 0.6f * U)
                lineTo(c.x + 4f * U, c.y + 1.8f * U); lineTo(c.x - 4.4f * U, c.y + 1.4f * U); close()
            }
            translate((if (l.oscuro) -0.8f else 1f) * U, 1.2f * U) { drawPath(f, l.sombra(0.25f)) }
            drawPath(f, l.c(if (k == 0) AMATE_CLARO else AMATE, c, sol = 0.95f))
        }
    }

    /** Los cacles del escriba, dejados al pie de la banqueta: dos suelas de cuero con sus correas de henequén, una un poco atrás. */
    private fun DrawScope.cacles(s: SitioLibretaMeso, l: LuzLibretaMeso, c: Offset) {
        val U = s.U
        for (k in 0..1) {
            val o = Offset(c.x + k * 11f * U, c.y - k * 3.2f * U)
            val giro = if (k == 0) -6f else 9f
            rotate(giro, o) {
                val suela = Rect(o.x - 8f * U, o.y - 2.6f * U, o.x + 8f * U, o.y + 2.6f * U)
                drawOval(l.sombra(0.3f), Offset(suela.left + (if (l.oscuro) -1f else 1.4f) * U, suela.top + 1.4f * U), suela.size)
                drawOval(l.c(Color(0xFF5E3C22), o, sol = 0.6f), Offset(suela.left, suela.top + 1f * U), suela.size)
                drawOval(l.c(PaletaLibretaMeso.VENADO, o, sol = 0.95f), suela.topLeft, suela.size)
                drawOval(l.c(PaletaLibretaMeso.VENADO_OSC, o).copy(alpha = 0.5f), suela.deflate(1.4f * U).topLeft, suela.deflate(1.4f * U).size)
                // Las correas: el arco del talón y la tira que va al dedo.
                val hen = l.c(HENEQUEN, o, sol = 0.95f)
                drawArc(l.c(HENEQUEN_OSC, o), 180f, 180f, false, Offset(o.x - 6f * U, o.y - 4.6f * U), Size(7f * U, 7f * U), style = Stroke(1.6f * U))
                drawArc(hen, 180f, 180f, false, Offset(o.x - 6f * U, o.y - 4.8f * U), Size(7f * U, 7f * U), style = Stroke(1f * U))
                drawLine(hen, Offset(o.x - 1f * U, o.y - 1.6f * U), Offset(o.x + 5.5f * U, o.y), 1f * U, StrokeCap.Round)
            }
        }
    }

    private fun DrawScope.concha(s: SitioLibretaMeso, l: LuzLibretaMeso, c: Offset) {
        val U = s.U
        drawOval(l.sombra(0.28f), Offset(c.x - 11f * U + (if (l.oscuro) -3f else 3f) * U, c.y - 2.5f * U), Size(24f * U, 5f * U))
        // La media concha: el borde de nácar, abierta hacia arriba, con sus estrías y el rojo dentro.
        val cuerpo = Path().apply {
            moveTo(c.x - 12f * U, c.y - 3f * U)
            quadraticTo(c.x - 10f * U, c.y + 2.5f * U, c.x, c.y + 2.5f * U)
            quadraticTo(c.x + 10f * U, c.y + 2.5f * U, c.x + 13f * U, c.y - 4f * U)
            quadraticTo(c.x, c.y - 7f * U, c.x - 12f * U, c.y - 3f * U); close()
        }
        drawPath(cuerpo, l.c(Color(0xFFE8D8C4), c, sol = 0.85f, tea = 0.4f))
        for (k in 0 until 4) drawLine(l.c(Color(0xFFC4A890), c).copy(alpha = 0.6f), Offset(c.x - 8f * U + k * 5f * U, c.y + 1.8f * U), Offset(c.x - 7f * U + k * 5f * U, c.y - 1f * U), 0.6f * U)
        drawOval(l.c(CINABRIO, c, sol = 0.9f, tea = 0.5f), Offset(c.x - 8f * U, c.y - 5.6f * U), Size(17f * U, 4.4f * U))
        drawOval(l.c(Color(0xFFC84A30), c), Offset(c.x - 5f * U, c.y - 5.2f * U), Size(8f * U, 2f * U))
        drawPath(cuerpo, l.c(Color(0xFF8C6C58), c).copy(alpha = 0.5f), style = Stroke(0.6f * U))
        drawLine(l.frio(0.6f, c), Offset(c.x - 12f * U, c.y - 3f * U), Offset(c.x - 4f * U, c.y + 2f * U), 0.8f * U)
        // El pincel de pelo, cruzado sobre la concha: el mango de carrizo y la punta mojada de rojo.
        val a = Offset(c.x - 14f * U, c.y - 9f * U); val b = Offset(c.x + 17f * U, c.y - 3f * U)
        drawLine(l.c(Color(0xFFC9AE74), a, sol = 0.9f), a, b, 1.6f * U, StrokeCap.Round)
        drawLine(l.filo(0.4f, a), a + Offset(0f, -0.6f * U), b + Offset(0f, -0.6f * U), 0.5f * U)
        drawLine(l.c(NEGRO, b), b, b + Offset(6f * U, 1.2f * U), 2.2f * U, StrokeCap.Round)
        drawLine(l.c(CINABRIO, b), b + Offset(4f * U, 0.8f * U), b + Offset(7.5f * U, 1.5f * U), 1.8f * U, StrokeCap.Round)
    }

    private fun DrawScope.jicara(s: SitioLibretaMeso, l: LuzLibretaMeso, c: Offset) {
        val U = s.U
        val r = 12f * U
        drawOval(l.sombra(0.3f), Offset(c.x - r + (if (l.oscuro) -4f else 4f) * U, c.y - 2.5f * U), Size(r * 2.3f, 5.5f * U))
        // El cuenco de jícara: media esfera oscura con su lustre, la boca y el agua.
        val cuenco = Path().apply {
            moveTo(c.x - r, c.y - 9f * U)
            cubicTo(c.x - r, c.y + 1f * U, c.x - r * 0.4f, c.y + 1.6f * U, c.x, c.y + 1.6f * U)
            cubicTo(c.x + r * 0.4f, c.y + 1.6f * U, c.x + r, c.y + 1f * U, c.x + r, c.y - 9f * U); close()
        }
        drawPath(cuenco, Brush.horizontalGradient(listOf(l.c(Color(0xFF8E6234), c, sol = 1f, tea = 0.3f), l.c(JICARA, c, sol = 0.6f, tea = 0.6f),
            l.c(Color(0xFF3E2814), c, sol = 0.2f, tea = 1f)), c.x - r, c.x + r))
        drawLine(l.filo(0.45f, c), Offset(c.x - r * 0.7f, c.y - 6f * U), Offset(c.x - r * 0.5f, c.y - 1f * U), 1f * U, StrokeCap.Round)
        drawLine(l.frio(0.6f, c), Offset(c.x - r * 0.95f, c.y - 8f * U), Offset(c.x - r * 0.7f, c.y - 1f * U), 0.9f * U, StrokeCap.Round)
        val boca = Rect(c.x - r, c.y - 12f * U, c.x + r, c.y - 6f * U)
        drawOval(l.c(Color(0xFF4A3018), c), boca.topLeft, boca.size)
        drawOval(l.c(AGUA, c, sol = 0.8f), Offset(boca.left + 1.6f * U, boca.top + 1.2f * U), Size(boca.width - 3.2f * U, boca.height - 2f * U))
        drawOval(l.c(Color(0xFFB8CACC), c).copy(alpha = 0.5f), Offset(boca.left + 4f * U, boca.top + 2f * U), Size(7f * U, 1.4f * U))
        drawOval(l.c(Color(0xFFA07444), c), boca.topLeft, boca.size, style = Stroke(0.9f * U))
    }

    private fun DrawScope.chiquihuite(s: SitioLibretaMeso, l: LuzLibretaMeso, pie: Offset) {
        val U = s.U
        val an = 34f * U; val al = 22f * U
        drawOval(l.sombra(0.3f), Offset(pie.x - an * 0.5f + (if (l.oscuro) -4f else 4f) * U, pie.y - 3f * U), Size(an * 1.15f, 6f * U))
        val boca = pie.y - al
        // Las tiras de amate enrolladas que asoman, inclinadas: la cabeza de cada rollo enseña su espiral; una, con su cabo suelto;
        // otra, atada con un hilo rojo.
        for (k in 0 until 3) {
            val base = Offset(pie.x + (k - 1f) * 7.5f * U, boca + 4f * U)
            val largo = (17f + 5f * (k % 2)) * U
            rotate((k - 1f) * 13f, base) {
                val r = Rect(base.x - 3.4f * U, base.y - largo, base.x + 3.4f * U, base.y)
                drawRect(Brush.horizontalGradient(listOf(l.c(AMATE_CLARO, r.center, sol = 1f), l.c(AMATE_CLARO, r.center, sol = 0.7f), l.c(AMATE, r.center, sol = 0.35f)), r.left, r.right), r.topLeft, r.size)
                drawLine(l.c(AMATE, r.center).copy(alpha = 0.5f), Offset(r.left + 2.2f * U, r.top + 2f * U), Offset(r.left + 2.6f * U, r.bottom), 0.4f * U)
                val cabeza = Rect(r.left, r.top - 1.7f * U, r.right, r.top + 1.7f * U)
                drawOval(l.c(Color(0xFFE8D8B4), r.center, sol = 1f), cabeza.topLeft, cabeza.size)
                drawOval(l.c(Color(0xFF9A7E58), r.center), cabeza.deflate(0.9f * U).topLeft, cabeza.deflate(0.9f * U).size, style = Stroke(0.45f * U))
                drawOval(l.c(Color(0xFF9A7E58), r.center), cabeza.deflate(1.6f * U).topLeft, cabeza.deflate(1.6f * U).size, style = Stroke(0.45f * U))
                if (k == 0) drawPath(Path().apply { moveTo(r.right, r.top + 3f * U); lineTo(r.right + 2.6f * U, r.top + 5f * U); lineTo(r.right + 1.6f * U, r.top + 9f * U); lineTo(r.right, r.top + 8f * U); close() },
                    l.c(AMATE_CLARO, r.center, sol = 0.6f))
                if (k == 1) drawRect(l.c(CINABRIO, r.center), Offset(r.left, r.top + 6f * U), Size(r.width, 1.2f * U))
            }
        }
        // El cesto: palma tejida en diagonal, más ancho de boca, con su aro.
        val cesto = Path().apply {
            moveTo(pie.x - an * 0.5f, boca); lineTo(pie.x + an * 0.5f, boca); lineTo(pie.x + an * 0.4f, pie.y); lineTo(pie.x - an * 0.4f, pie.y); close()
        }
        drawPath(cesto, Brush.horizontalGradient(listOf(l.c(PALMA, pie, sol = 1f), l.c(PALMA_OSC, pie, sol = 0.4f)), pie.x - an * 0.5f, pie.x + an * 0.5f))
        clipPath(cesto) {
            val fibra = l.c(Color(0xFF7E6A42), pie).copy(alpha = 0.55f)
            var x = pie.x - an * 0.7f
            while (x < pie.x + an * 0.6f) {
                drawLine(fibra, Offset(x, boca), Offset(x + al * 0.6f, pie.y), 0.7f * U)
                drawLine(fibra, Offset(x + al * 0.6f, boca), Offset(x, pie.y), 0.7f * U)
                x += 4.2f * U
            }
        }
        drawRoundRect(l.c(Color(0xFFB09868), Offset(pie.x, boca), sol = 0.9f), Offset(pie.x - an * 0.52f, boca - 1.6f * U), Size(an * 1.04f, 3.4f * U), CornerRadius(1.6f * U))
        drawLine(l.filo(0.4f, Offset(pie.x, boca)), Offset(pie.x - an * 0.5f, boca - 1.4f * U), Offset(pie.x + an * 0.2f, boca - 1.4f * U), 0.7f * U)
        drawLine(l.frio(0.5f, Offset(pie.x, boca)), Offset(pie.x - an * 0.5f, boca), Offset(pie.x - an * 0.4f, pie.y), 0.9f * U)
    }
}
