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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import kotlin.math.PI
import kotlin.math.sin

/**
 * El libro de inmersiones de la libreta de Abismo ([MuebleLibretaAbismo]), que se pinta en cada dibujo porque engorda con las hojas
 * y se abre. De pie en el tablero del pupitre, apoyado en la pared: el lomo de cuero a la izquierda con sus nervios, el canto de
 * las hojas arriba (con las hojas de inmersión sueltas que asoman, más cuantas más hay) y la tapa de delante en media pasta: la
 * tela azul petróleo, el cuero del lomo y de las puntas, las cantoneras de latón, el cerco de la sal y la etiqueta de papel con
 * el nombre y la cuenta; la correa con su hebilla, la cinta de registro tendida en el tablero y, delante, la varilla de latón de
 * la barandilla de mar. Al abrirse, la correa se suelta y la tapa gira sobre el lomo: dentro, la hoja rayada del registro con
 * sus columnas y lo apuntado a pluma (trazos que no se leen).
 */
internal object LibroLibretaAbismo {
    private val P = PaletaAbismo
    /** La tela de las tapas: un azul petróleo hondo (el de la libreta de antes), su luz y su sombra. */
    private val TELA = Color(0xFF1F4A59)
    private val TELA_LUZ = Color(0xFF3D7385)
    private val TELA_OSC = Color(0xFF0F2A34)
    /** La cinta de registro, de seda granate desteñida. */
    private val CINTA = Color(0xFF7A2E2A)
    /** El papel de la etiqueta, algo tostado. */
    private val PAPEL_ETIQUETA = mezcla(PaletaAbismo.PAPEL, PaletaAbismo.ETIQUETA, 0.3f)

    private fun tiempos(a: Float): Pair<Float, Float> {
        val x = a.coerceIn(0f, 1f)
        return (x / 0.3f).coerceIn(0f, 1f) to ((x - 0.3f) / 0.7f).coerceIn(0f, 1f)
    }

    fun DrawScope.libro(e: EstadoLibreta, s: SitioLibretaAbismo, l: LuzLibretaAbismo, medidor: TextMeasurer) {
        val U = s.U
        val f = s.tapa; val d = s.d
        val (suelta, abre) = tiempos(e.abierto)
        // La sombra en la pared (de día, abajo a la derecha; de noche, lejos del farol, a la izquierda) y la del pie en el tablero.
        val silueta = poligonoAbismo(f.left + d.x, f.top + d.y, f.right + d.x, f.top + d.y, f.right, f.top, f.right, f.bottom, f.left, f.bottom, f.left + d.x, f.bottom + d.y)
        clipRect(0f, 0f, size.width, s.mesa) {
            if (!l.oscuro) translate(12f * U, 6f * U) { drawPath(silueta, l.a.sombra(0.26f)) }
            else translate(-15f * U, 4f * U) { drawPath(silueta, P.NOCHE.copy(alpha = 0.45f)) }
        }
        contactoAbismo(Offset(f.center.x + d.x * 0.5f + (if (l.oscuro) -8f else 8f) * U, f.bottom - 1f * U), f.width + s.g + 14f * U, 6f * U, l.a, 0.34f)
        // La tapa de atrás, que asoma por arriba.
        val tras = Rect(f.left + d.x, f.top + d.y, f.right + d.x, f.bottom + d.y)
        drawRect(l.t(Offset(tras.center.x, tras.top)).c(TELA_OSC, 0.06f), tras.topLeft, Size(tras.width, f.height * 0.3f))
        cantos(s, l)
        asoman(e, s, l)
        lomo(s, l)
        if (abre > 0.01f) hojaDeDentro(s, l)
        // La tapa de delante, que gira sobre el lomo al abrirse.
        val sx = 1f - abre * 0.94f
        scale(sx, 1f, Offset(f.left, f.center.y)) {
            tapa(e, s, l, medidor)
            if (abre > 0f) drawRect(l.a.sombra(0.4f * abre), f.topLeft, f.size)
        }
        if (abre > 0.01f) {
            val borde = f.left + f.width * sx
            drawRect(l.a.sombra(0.25f), Offset(borde, f.top), Size(12f * U * sin(PI.toFloat() * abre).coerceAtLeast(0.2f), f.height))
        }
        if (abre < 0.02f) correa(s, l, suelta)
        cinta(s, l)
        varilla(s, l)
    }

    /** El canto de las hojas arriba, entre las dos tapas: una raya por cada pocas hojas, algo desparejas, y su luz. */
    private fun DrawScope.cantos(s: SitioLibretaAbismo, l: LuzLibretaAbismo) {
        val U = s.U; val u = density
        val f = s.tapa; val d = s.d
        val m = 1.8f * U
        val y = f.top + m
        val x0 = f.left + 1f * U; val x1 = f.right - m
        val arriba = poligonoAbismo(x0, y, x1, y, x1 + d.x, y + d.y, x0 + d.x, y + d.y)
        val tI = l.t(Offset(x0, y), -4f * U); val tD = l.t(Offset(x1, y), -4f * U)
        drawPath(arriba, Brush.horizontalGradient(listOf(tI.c(P.PAPEL, 0.04f), tD.c(P.PAPEL, -0.08f)), x0 + d.x, x1))
        val n = (s.g / (1.9f * U)).toInt().coerceIn(2, 16)
        val rayas = Path()
        for (i in 1 until n) {
            val k = i / n.toFloat()
            val desp = (azar(7311, i) - 0.5f) * 3f * U
            rayas.moveTo(x0 + d.x * k, y + d.y * k); rayas.lineTo(x1 + d.x * k + desp, y + d.y * k)
        }
        drawPath(rayas, tD.s(0.22f), style = Stroke(0.5f * u))
        // De día, el borde de atrás mira a la escotilla; de noche, el farol enciende el de la derecha.
        if (!l.oscuro) drawLine(tI.b(0.5f), Offset(x0 + d.x, y + d.y), Offset(x1 + d.x, y + d.y), 0.8f * u)
        else drawLine(tD.calido(0.55f), Offset(x1, y), Offset(x1 + d.x, y + d.y), 1f * u)
    }

    /** Las hojas de inmersión sueltas, metidas entre las del libro, que asoman por arriba (más cuantas más inmersiones). */
    private fun DrawScope.asoman(e: EstadoLibreta, s: SitioLibretaAbismo, l: LuzLibretaAbismo) {
        val U = s.U; val u = density
        val f = s.tapa; val d = s.d
        val cuantas = (e.hojas / 24).coerceIn(0, 6)
        if (cuantas == 0) return
        val papeles = arrayOf(P.PAPEL, Color(0xFFCBD6CF), mezcla(P.MANILA, P.PAPEL, 0.45f))
        for (i in 0 until cuantas) {
            val kd = 0.2f + 0.6f * azar(7320, i)
            val x0 = f.left + (14f + 62f * azar(7321, i)) * U + d.x * kd
            val an = (16f + 16f * azar(7322, i)) * U
            val alto = (4f + 6f * azar(7323, i)) * U
            val y = f.top + 1.8f * U + d.y * kd
            val ladeo = (azar(7324, i) - 0.5f) * 3f * U
            val t = l.t(Offset(x0, y), -4f * U)
            val hoja = poligonoAbismo(x0, y, x0 + ladeo, y - alto, x0 + an + ladeo, y - alto + 0.6f * U, x0 + an, y)
            drawPath(hoja, t.c(papeles[i % 3], -0.04f))
            drawLine(if (l.oscuro) t.calido(0.45f) else t.b(0.5f), Offset(x0 + ladeo, y - alto), Offset(x0 + an + ladeo, y - alto + 0.6f * U), 0.7f * u)
            drawLine(t.s(0.3f), Offset(x0, y), Offset(x0 + an, y), 0.8f * u)
        }
    }

    /**
     * El lomo de cuero, redondo, entre las dos tapas: más claro donde mira a la escotilla, con los cinco nervios que abultan y,
     * arriba, la cofia; de día la mancha de la escotilla le toca de lleno abajo.
     */
    private fun DrawScope.lomo(s: SitioLibretaAbismo, l: LuzLibretaAbismo) {
        val U = s.U; val u = density
        val f = s.tapa; val d = s.d
        val g = s.g
        val forma = Path().apply {
            moveTo(f.left, f.top - 0.4f * U)
            quadraticTo(f.left + d.x * 0.5f - 0.1f * g, f.top + d.y * 0.5f - 0.22f * g, f.left + d.x, f.top + d.y - 0.4f * U)
            lineTo(f.left + d.x, f.bottom + d.y)
            quadraticTo(f.left + d.x * 0.5f - 0.1f * g, f.bottom + d.y * 0.5f + 0.1f * g, f.left, f.bottom)
            close()
        }
        val xa = f.left + d.x; val xb = f.left
        val tA = l.t(Offset(xa, f.center.y), -4f * U); val tB = l.t(Offset(xb, f.center.y), -4f * U)
        fun cuero(t: TonoLibretaAbismo, lit: Boolean, fa: Float) = if (lit) t.c(P.CUERO, fa) else t.cs(P.CUERO, fa)
        fun pintar(lit: Boolean) = drawPath(forma, Brush.horizontalGradient(
            0f to cuero(tA, lit, -0.22f), 0.12f to cuero(tA, lit, -0.04f), 0.38f to cuero(tA, lit, if (l.oscuro) 0.02f else 0.24f),
            0.7f to cuero(tB, lit, if (l.oscuro) 0f else 0.06f), 1f to cuero(tB, lit, -0.2f), startX = xa, endX = xb))
        pintar(false)
        if (!l.oscuro) clipPath(s.pano(false, -6f * U)) { pintar(true) }
        // Los nervios: cinco bultos a lo ancho del lomo, con su sombra abajo y su luz arriba.
        val nervios = Path()
        for (i in 0 until 5) {
            val y = f.top + f.height * (0.1f + 0.2f * i)
            nervios.moveTo(f.left, y)
            nervios.quadraticTo(f.left + d.x * 0.5f - 0.08f * g, y + d.y * 0.5f - 0.1f * g, f.left + d.x, y + d.y)
        }
        translate(0f, 1.6f * U) { drawPath(nervios, tA.s(0.3f), style = Stroke(1.8f * U)) }
        drawPath(nervios, tA.cs(P.CUERO, if (l.oscuro) 0.04f else 0.16f), style = Stroke(1.8f * U))
        translate(0f, -0.7f * U) { drawPath(nervios, if (l.oscuro) tA.frio(0.3f) else tA.b(0.3f), style = Stroke(0.6f * u)) }
        // El canto de atrás, con el roce de la luz (de noche, el frío de la luna).
        drawLine(if (l.oscuro) tA.frio(0.4f) else tA.b(0.35f), Offset(xa + 0.6f * u, f.top + d.y), Offset(xa + 0.6f * u, f.bottom + d.y), 0.9f * u)
        drawLine(tB.s(0.4f), Offset(xb, f.top), Offset(xb, f.bottom), 1.2f * u)
    }

    /** Dentro, al abrirse: la hoja rayada del registro, con sus columnas y lo apuntado a pluma en renglones que no se leen. */
    private fun DrawScope.hojaDeDentro(s: SitioLibretaAbismo, l: LuzLibretaAbismo) {
        val U = s.U; val u = density
        val f = s.tapa
        val r = Rect(f.left + 1f * U, f.top + 1.8f * U, f.right - 1.8f * U, f.bottom - 1.8f * U)
        val t = l.t(r.center, -4f * U)
        drawRect(Brush.horizontalGradient(listOf(t.c(P.PAPEL, -0.08f), t.c(P.PAPEL, 0.02f)), r.left, r.right), r.topLeft, r.size)
        val renglones = Path(); val columnas = Path(); val pluma = Path()
        var y = r.top + 22f * U
        var i = 0
        while (y < r.bottom - 6f * U) {
            renglones.moveTo(r.left + 4f * U, y); renglones.lineTo(r.right - 4f * U, y)
            if (i in 1..11) {
                var x = r.left + 12f * U
                pluma.moveTo(x, y - 2.5f * U)
                val fin = r.left + (36f + 50f * azar(7330, i)) * U
                var j = 0
                while (x < fin) { x += 3.2f * U; pluma.lineTo(x, y - (if (j % 2 == 0) 4.6f else 1.4f) * U - azar(7331, i * 40 + j) * 1.4f * U); j++ }
                pluma.moveTo(r.right - 26f * U, y - 2.5f * U); pluma.lineTo(r.right - 12f * U, y - 3.5f * U)
            }
            y += 10f * U; i++
        }
        listOf(r.left + 9f * U, r.right - 30f * U, r.right - 8f * U).forEach { x -> columnas.moveTo(x, r.top + 14f * U); columnas.lineTo(x, r.bottom - 4f * U) }
        drawPath(renglones, t.c(P.AZUL_CARTA).copy(alpha = 0.45f), style = Stroke(0.5f * u))
        drawPath(columnas, t.c(P.ROJO_TRAPO).copy(alpha = 0.55f), style = Stroke(0.6f * u))
        drawPath(pluma, t.c(Color(0xFF2A2C3A)).copy(alpha = 0.8f), style = Stroke(0.7f * u, cap = StrokeCap.Round))
        drawRect(t.s(0.25f), r.topLeft, Size(5f * U, r.height))
    }

    /** La tapa de delante: el canto del cartón, la tela, la sal, el cuero del lomo y de las puntas, las cantoneras y la etiqueta. */
    private fun DrawScope.tapa(e: EstadoLibreta, s: SitioLibretaAbismo, l: LuzLibretaAbismo, medidor: TextMeasurer) {
        val U = s.U; val u = density
        val f = s.tapa
        // El canto del cartón forrado (su grueso, arriba).
        drawRect(l.t(Offset(f.center.x, f.top)).c(TELA_OSC, 0.08f), Offset(f.left - 1.6f * U, f.top - 1f * U), Size(f.width, 2f * U))
        // La tela: de día, más clara hacia la escotilla; de noche, hundida a la izquierda y encendida hacia el farol.
        val paradas = Array(5) { i -> (i / 4f) to l.t(Offset(f.left + f.width * i / 4f, f.top + f.height * 0.45f), -4f * U).cs(TELA, if (l.oscuro) 0.04f else 0.1f - 0.05f * i) }
        drawRect(Brush.horizontalGradient(*paradas, startX = f.left, endX = f.right), f.topLeft, f.size)
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, l.a.sombra(if (l.oscuro) 0.24f else 0.16f)), f.top + f.height * 0.5f, f.bottom), Offset(f.left, f.top + f.height * 0.5f), Size(f.width, f.height * 0.5f))
        // La trama de la tela y el roce de los bordes (más claro, gastado).
        val tT = l.t(Offset(f.center.x, f.top), -4f * U)
        val trama = Path()
        var x = f.left + 3f * U
        while (x < f.right + 18f * U) { trama.moveTo(x, f.top); trama.lineTo(x - 18f * U, f.bottom); x += 7f * U }
        clipRect(f.left, f.top, f.right, f.bottom) { drawPath(trama, tT.c(TELA_LUZ).copy(alpha = 0.1f), style = Stroke(0.5f * u)) }
        drawRect(tT.c(TELA_LUZ, 0.08f), f.topLeft, Size(f.width, 1.4f * U))
        // El roce de la mano donde se coge para abrir, en el canto de la derecha.
        val tM = l.t(Offset(f.right, f.center.y), -4f * U)
        drawOval(tM.c(TELA_LUZ, 0.04f).copy(alpha = 0.18f), Offset(f.right - 14f * U, f.top + 46f * U), Size(20f * U, 40f * U))
        // El cerco de la sal: el borde blanco, desparejo, de donde llegó el agua, y lo de debajo, más pálido.
        val y0 = f.bottom - 30f * U
        fun cerco(p: Path) {
            p.moveTo(f.left, y0 + 2f * U)
            var xs = f.left
            var k = 0
            while (xs < f.right) {
                val paso = (4f + 6f * azar(7340, k)) * U
                val yb = y0 + (azar(7341, k) - 0.5f) * 4f * U + (xs - f.left) * 0.05f
                p.lineTo(xs + paso, yb)
                xs += paso; k++
            }
        }
        val borde = Path().apply { cerco(this) }
        val debajo = Path().apply { cerco(this); lineTo(f.right + 14f * U, f.bottom); lineTo(f.left, f.bottom); close() }
        val tS = l.t(Offset(f.center.x, y0), -4f * U)
        clipRect(f.left, f.top, f.right, f.bottom) {
            drawPath(debajo, tS.c(Color(0xFFDCE4E0)).copy(alpha = if (l.oscuro) 0.05f else 0.08f))
            drawPath(borde, tS.c(Color(0xFFE8ECE4)).copy(alpha = if (l.oscuro) 0.07f else 0.1f), style = Stroke(3f * U))
            drawPath(borde, tS.c(Color(0xFFF2F4EE)).copy(alpha = if (l.oscuro) 0.14f else 0.22f),
                style = Stroke(0.6f * u, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(14f * U, 3f * U, 6f * U, 5f * U))))
        }
        // De noche, el filo del farol en el canto de la derecha; de día, la mancha de la escotilla en la esquina de abajo.
        if (l.oscuro) {
            val tR = l.t(Offset(f.right, f.center.y), -4f * U)
            drawRect(tR.calido(0.75f), Offset(f.right - 1f * u, f.top), Size(1f * u, f.height))
        } else clipPath(s.pano(false, -6f * U)) { drawRect(l.t(Offset(f.left, f.bottom), -6f * U).c(TELA, 0.08f), f.topLeft, f.size) }
        cuero(s, l)
        etiqueta(e, s, l, medidor)
    }

    /** El cuero de la media pasta en la tapa: la franja del lomo, con su filete gofrado, y las puntas de la derecha con su cantonera. */
    private fun DrawScope.cuero(s: SitioLibretaAbismo, l: LuzLibretaAbismo) {
        val U = s.U; val u = density
        val f = s.tapa
        // La franja del lomo.
        val r = Rect(f.left, f.top, f.left + s.lomo, f.bottom)
        val tl = l.t(Offset(r.left, r.center.y), -6f * U); val tr = l.t(Offset(r.right, r.center.y), -6f * U)
        drawRect(Brush.horizontalGradient(listOf(tl.c(P.CUERO, 0.04f), tr.c(P.CUERO, -0.04f)), r.left, r.right), r.topLeft, r.size)
        if (!l.oscuro) clipPath(s.pano(false, -6f * U)) { drawRect(tl.c(P.CUERO, 0.12f), r.topLeft, r.size) }
        drawLine(tr.s(0.5f), Offset(r.right, r.top), Offset(r.right, r.bottom), 1.2f * u)
        drawLine(if (l.oscuro) tr.calido(0.3f) else tr.b(0.3f), Offset(r.right - 3.2f * U, r.top + 2f * U), Offset(r.right - 3.2f * U, r.bottom - 2f * U), 0.6f * u)
        drawLine(tr.s(0.35f), Offset(r.right - 4f * U, r.top + 2f * U), Offset(r.right - 4f * U, r.bottom - 2f * U), 0.6f * u)
        drawLine(if (l.oscuro) tl.frio(0.3f) else tl.b(0.4f), Offset(r.left + 0.5f * u, r.top), Offset(r.left + 0.5f * u, r.bottom), 0.9f * u)
        // El cajo: la canal donde la tapa dobla, junto al cuero, con su borde de luz.
        drawLine(tr.s(0.3f), Offset(r.right + 3f * U, r.top + 1f * U), Offset(r.right + 3f * U, r.bottom - 1f * U), 1.6f * U)
        drawLine(if (l.oscuro) tr.calido(0.3f) else tr.b(0.22f), Offset(r.right + 4.6f * U, r.top + 1f * U), Offset(r.right + 4.6f * U, r.bottom - 1f * U), 0.7f * u)
        // Las puntas de la derecha, arriba y abajo.
        val p = 24f * U; val c = 7f * U
        listOf(true, false).forEach { arriba ->
            val y = if (arriba) f.top else f.bottom
            val sg = if (arriba) 1f else -1f
            val t = l.t(Offset(f.right - p * 0.4f, y + sg * p * 0.4f), -4f * U)
            drawPath(poligonoAbismo(f.right - p, y, f.right, y, f.right, y + sg * p), t.c(P.CUERO, 0.02f))
            drawLine(t.s(0.45f), Offset(f.right - p, y), Offset(f.right, y + sg * p), 1f * u)
            drawLine(if (l.oscuro) t.calido(0.35f) else t.b(0.2f), Offset(f.right - p + 1.4f * U, y), Offset(f.right, y + sg * (p - 1.4f * U)), 0.6f * u)
            drawPath(poligonoAbismo(f.right - c, y, f.right, y, f.right, y + sg * c), t.c(P.LATON))
            drawLine(if (l.oscuro) t.calido(0.8f) else t.b(0.7f), Offset(f.right - c, y + sg * 0.4f * U), Offset(f.right - 0.4f * U, y + sg * 0.4f * U), 0.8f * u)
        }
    }

    /** La etiqueta de papel pegada en la tapa, con su filete impreso: el nombre arriba y la cuenta abajo (en dos renglones). */
    private fun DrawScope.etiqueta(e: EstadoLibreta, s: SitioLibretaAbismo, l: LuzLibretaAbismo, medidor: TextMeasurer) {
        val U = s.U; val u = density
        val f = s.tapa
        val cx = f.left + s.lomo + (f.width - s.lomo) * 0.47f
        val r = Rect(cx - 43f * U, f.top + 20f * U, cx + 43f * U, f.top + 78f * U)
        val t = l.t(r.center, -4f * U)
        // De noche, el papel se enciende hacia el farol (a la derecha) y, lejos, no baja de lo que deja leer la tinta (4.5 a 1).
        val papel = if (l.oscuro) l.a.etiqueta(PAPEL_ETIQUETA, maxOf(0.5f, l.k(Offset(r.left, r.center.y)))) else PAPEL_ETIQUETA
        val papelLejos = if (l.oscuro) l.a.etiqueta(PAPEL_ETIQUETA, maxOf(0.5f, l.k(Offset(r.right, r.center.y)))) else mezcla(papel, P.ETIQUETA_OSC, 0.18f)
        drawRect(l.a.sombra(0.35f), Offset(r.left + 1.2f * U, r.top + 1.6f * U), r.size)
        drawRect(Brush.horizontalGradient(listOf(papel, papelLejos), r.left, r.right), r.topLeft, r.size)
        val tinta = if (l.oscuro) Color(0xFF15181B) else P.TINTA
        drawRect(tinta.copy(alpha = 0.55f), Offset(r.left + 3f * U, r.top + 3f * U), Size(r.width - 6f * U, r.height - 6f * U), style = Stroke(0.6f * u))
        drawRect(tinta.copy(alpha = 0.35f), Offset(r.left + 4.6f * U, r.top + 4.6f * U), Size(r.width - 9.2f * U, r.height - 9.2f * U), style = Stroke(0.4f * u))
        // Lo gastado: una esquina levantada y el borde de arriba que mira a la luz.
        drawLine(if (l.oscuro) t.calido(0.5f) else t.b(0.6f), r.topLeft, Offset(r.right, r.top), 0.8f * u)
        drawPath(poligonoAbismo(r.right - 7f * U, r.bottom, r.right, r.bottom - 6f * U, r.right, r.bottom), mezcla(papel, Color.White, 0.25f))
        val escala = U / u
        textoEn(medidor, e.nombre, Rect(r.left + 7f * U, r.top + 7f * U, r.right - 7f * U, r.top + 25f * U), P.LETRA, tinta, 12f * escala, peso = FontWeight.SemiBold, minimo = 7f)
        drawLine(tinta.copy(alpha = 0.6f), Offset(r.center.x - 16f * U, r.top + 28f * U), Offset(r.center.x + 16f * U, r.top + 28f * U), 0.7f * u)
        val partes = e.cuenta.split(" · ", limit = 2)
        if (partes.size == 2) {
            textoEn(medidor, partes[0], Rect(r.left + 7f * U, r.top + 30f * U, r.right - 7f * U, r.top + 42f * U), P.LETRA, tinta, 10.5f * escala, peso = FontWeight.Medium, minimo = 6.5f)
            textoEn(medidor, partes[1], Rect(r.left + 7f * U, r.top + 42f * U, r.right - 7f * U, r.top + 53f * U), P.LETRA, tinta, 9.5f * escala, minimo = 6.5f)
        } else {
            textoEn(medidor, e.cuenta, Rect(r.left + 7f * U, r.top + 32f * U, r.right - 7f * U, r.top + 51f * U), P.LETRA, tinta, 10.5f * escala, minimo = 6.5f)
        }
    }

    /**
     * La correa de cuero que abraza el libro por el canto (sale de detrás, por la derecha) y cierra con la hebilla de latón en la
     * tapa. Con [suelta] el cabo sale de la hebilla y cae por fuera.
     */
    private fun DrawScope.correa(s: SitioLibretaAbismo, l: LuzLibretaAbismo, suelta: Float) {
        val U = s.U; val u = density
        val f = s.tapa
        val y = f.top + 100f * U
        val an = 8.5f * U
        val hb = f.right - 40f * U
        val t = l.t(Offset(f.right - 20f * U, y), -4f * U)
        // El tirante corto con la hebilla, cosido a la tapa.
        drawRect(t.s(0.35f), Offset(hb - 10f * U, y + 1.4f * U), Size(20f * U, an))
        drawRect(t.c(P.CUERO, 0.02f), Offset(hb - 10f * U, y), Size(20f * U, an))
        clavoAbismo(Offset(hb - 6f * U, y + an * 0.5f), 1.2f * u, l.a, t.k, P.LATON)
        // El cabo largo: sale por el canto de la derecha y entra en la hebilla; al soltarse, gira hacia fuera y cae.
        rotate(suelta * 100f, Offset(f.right, y + an * 0.5f)) {
            translate(suelta * 6f * U, 0f) {
                drawRect(t.s(0.3f), Offset(hb + 2f * U, y + 1.4f * U), Size(f.right - hb - 2f * U, an))
                drawRect(t.c(P.CUERO, 0.04f), Offset(hb, y + 0.6f * U), Size(f.right - hb + 1.4f * U, an - 1.2f * U))
                drawLine(if (l.oscuro) t.calido(0.45f) else t.b(0.3f), Offset(hb, y + 1f * U), Offset(f.right + 1.4f * U, y + 1f * U), 0.6f * u)
                drawCircle(t.c(P.TINTA).copy(alpha = 0.6f), 1f * U, Offset(hb + 14f * U, y + an * 0.5f))
                drawCircle(t.c(P.TINTA).copy(alpha = 0.6f), 1f * U, Offset(hb + 22f * U, y + an * 0.5f))
            }
        }
        // La hebilla de latón: el marco y el clavillo.
        val h = Rect(hb - 2f * U, y - 2.4f * U, hb + 7f * U, y + an + 2.4f * U)
        drawRect(t.s(0.4f), Offset(h.left + 1.2f * U, h.top + 1.4f * U), h.size, style = Stroke(2f * U))
        drawRect(t.c(P.LATON), h.topLeft, h.size, style = Stroke(2f * U))
        drawLine(if (l.oscuro) t.calido(0.8f) else t.b(0.7f), Offset(h.left - 1f * U, h.top - 0.6f * U), Offset(h.right + 1f * U, h.top - 0.6f * U), 0.8f * u)
        if (suelta < 0.5f) drawLine(t.c(P.LATON_OSC), Offset(h.left, y + an * 0.5f), Offset(h.right + 3f * U, y + an * 0.5f), 1.1f * u)
    }

    /** La cinta de registro, que sale por el pie de las hojas y queda tendida en el tablero, hacia delante. */
    private fun DrawScope.cinta(s: SitioLibretaAbismo, l: LuzLibretaAbismo) {
        val U = s.U; val u = density
        val f = s.tapa
        val x = f.right - 26f * U
        val y = s.pie - 0.5f * U
        val t = l.t(Offset(x, y), -10f * U)
        val camino = Path().apply { moveTo(x, y - 2f * U); cubicTo(x + 3f * U, y + 2f * U, x + 14f * U, y + 1f * U, x + 22f * U, s.frente - 2f * U) }
        translate(if (l.oscuro) -1.5f * U else 1.5f * U, 1.2f * U) { drawPath(camino, t.s(0.35f), style = Stroke(3.4f * U)) }
        drawPath(camino, t.c(CINTA), style = Stroke(3.2f * U))
        drawPath(camino, if (l.oscuro) t.calido(0.4f) else t.b(0.3f), style = Stroke(0.6f * u))
    }

    /** La varilla de latón de la barandilla de mar, que pasa por delante del pie del libro de un candelero a otro. */
    private fun DrawScope.varilla(s: SitioLibretaAbismo, l: LuzLibretaAbismo) {
        val U = s.U; val u = density
        val y = s.frente - 7f * U
        val xa = s.mesaIzq + 4f * U; val xb = s.mesaDer - 4f * U
        val ta = l.t(Offset(s.cx - 90f * U, y), -12f * U); val tb = l.t(Offset(s.cx + 120f * U, y), -12f * U)
        drawLine(l.a.sombra(0.3f), Offset(xa, y + 2.6f * U), Offset(xb, y + 2.6f * U), 1.6f * u)
        drawLine(Brush.horizontalGradient(listOf(ta.c(P.LATON), tb.c(P.LATON)), xa, xb), Offset(xa, y), Offset(xb, y), 2.4f * U, StrokeCap.Round)
        drawLine(Brush.horizontalGradient(listOf(if (l.oscuro) ta.frio(0.5f) else ta.b(0.6f), if (l.oscuro) tb.calido(0.7f) else tb.b(0.5f)), xa, xb), Offset(xa, y - 0.7f * U), Offset(xb, y - 0.7f * U), 0.8f * u)
    }
}
