package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import io.github.ruddy2003.vestigium.ui.LetraExtra
import io.github.ruddy2003.vestigium.ui.PiezasPsicodelia
import io.github.ruddy2003.vestigium.ui.TrazosCiudad
import io.github.ruddy2003.vestigium.ui.TrazosTinta
import io.github.ruddy2003.vestigium.ui.TrazosTinta.conRegistro
import io.github.ruddy2003.vestigium.ui.biblioteca.MatLibretaPsi as M
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaPsicodelia as P
import io.github.ruddy2003.vestigium.ui.biblioteca.RinconLibretaPsicodelia.columnas
import io.github.ruddy2003.vestigium.ui.biblioteca.RinconLibretaPsicodelia.pieza
import io.github.ruddy2003.vestigium.ui.biblioteca.RinconLibretaPsicodelia.poligono
import io.github.ruddy2003.vestigium.ui.biblioteca.RinconLibretaPsicodelia.rayado
import io.github.ruddy2003.vestigium.ui.biblioteca.RinconLibretaPsicodelia.redondeado
import io.github.ruddy2003.vestigium.ui.ideario.azar
import kotlin.math.PI
import kotlin.math.cos

/**
 * El periódico del barrio de la libreta de Psicodelia: el fajo de ediciones (su sombra, su canto con las hojas de antes y la
 * edición de atrás, la que se ve cuando la de delante se inclina), la plana de la edición de delante (la cabecera con el nombre
 * en tinta de tintero partido, la línea de la fecha con la cuenta, el grabado del disco hecho sol y las columnas) y la pinza
 * de presión con sus alambres colgados del clavo.
 */
internal object PeriodicoLibretaPsicodelia {

    /** Cuánta luz le llega a un punto de la plana de noche: la lámpara la mira de frente (ciudad); las manchas, de lado (tinta). */
    private fun luzPlana(p: PintorLibretaPsicodelia, q: Offset): Float = if (!p.o) -1f else maxOf(p.k(q), if (p.tinta) 0.86f else 0.6f)

    /** El papel de la plana en [q]: la prensa de la ciudad, el papel del cartel o el crema que alumbran las manchas. */
    private fun papel(p: PintorLibretaPsicodelia, q: Offset, viejo: Float = 0f): Color =
        mezclaPsi(p.c(M.PRENSA, q, luzPlana(p, q)), p.c(M.VIEJA, q, luzPlana(p, q)), viejo)

    // ---------------------------------------------------------------- el fajo (en la imagen del rincón)

    fun DrawScope.fajo(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia, e: EstadoLibreta) {
        val u = s.U
        val pl = s.plana
        val g = s.atras
        // La sombra del fajo en la pared, angosta (se apoya en ella), y la de contacto en la tabla.
        // La silueta del fajo (la plana y su canto): su sombra cae a la derecha y abajo, blanda, y solo asoma por esos lados.
        val silueta = poligono(pl.left, pl.top, pl.right - s.d(11f), pl.top, pl.right + g.x - s.d(6f), pl.top + g.y, pl.right + g.x, pl.top + g.y + s.d(6f),
            pl.right + g.x, pl.bottom + g.y, pl.right, pl.bottom, pl.left, pl.bottom)
        when {
            p.tinta && !p.o -> translate(s.d(5f), s.d(4f)) { clipPath(silueta) { rayado(silueta.getBounds(), 2.2f * u, 0.8f * u, p.GRABAR, -45f) } }
            p.tinta -> translate(s.d(6f), s.d(4f)) { drawPath(silueta, p.NEGRO.copy(alpha = 0.55f)) }
            else -> {
                val dx = if (p.luzIzq(pl.center)) 1f else -1f
                val col = p.s(if (p.o) 0.26f else 0.14f, p.frio(pl.centerRight))
                for (f in floatArrayOf(0.35f, 0.65f, 1f)) translate(dx * s.d(9f) * f, s.d(6f) * f) { drawPath(silueta, col) }
            }
        }
        drawRect(Brush.verticalGradient(listOf(p.s(0.45f, 0.3f), Color.Transparent), pl.bottom - s.d(1f), pl.bottom + s.d(4f)),
            Offset(pl.left - s.d(2f), pl.bottom - s.d(1f)), Size(pl.width + g.x + s.d(8f), s.d(5f)))
        // Las hojas de antes que asoman, desparejas, por arriba y por la derecha (más amarillas cuanto más atrás).
        val n = e.hojas.coerceIn(1, 60)
        val asoman = minOf(6, n)
        for (j in 0 until asoman) {
            val t = (j + 1f) / (asoman + 1f)
            val o = g * t
            val a0 = pl.left + pl.width * (0.05f + 0.5f * azar(e.semilla, j))
            val a1 = minOf(pl.right, a0 + pl.width * (0.25f + 0.4f * azar(e.semilla, j + 9)))
            val alto = s.d(1.2f + 2.6f * azar(e.semilla, j + 17))
            val hoja = poligono(a0 + o.x, pl.top + o.y - alto, a1 + o.x + s.d(1f), pl.top + o.y - alto * 0.7f, a1 + o.x, pl.top + o.y + s.d(1f), a0 + o.x, pl.top + o.y + s.d(1f))
            drawPath(hoja, papel(p, pl.center, 0.4f + 0.5f * t))
            drawPath(hoja, p.s(0.22f, 0.3f), style = Stroke(0.5f * u))
        }
        // El canto derecho del fajo: el grosor se lee por las hojas, no por un plano. Cada edición deja ver su borde de papel (de
        // la prensa nueva, delante, al amarillo de las viejas, atrás), desparejo arriba y abajo, con la rendija honda entre una y
        // otra; en el borde ancho, una línea fina más (dos hojas juntas). Las ediciones se juntan de a varias para que cada
        // borde se vea (uno cada 1.7 dp por lo menos).
        val canto = poligono(pl.right, pl.top, pl.right + g.x, pl.top + g.y, pl.right + g.x, pl.bottom + g.y, pl.right, pl.bottom)
        val claroT = p.tinta && !p.o
        val rendija = when {
            claroT -> p.GRABAR
            p.tinta -> p.NEGRO
            else -> mezclaPsi(papel(p, pl.centerRight, 0.8f), p.s(1f, p.frio(pl.centerRight)), 0.62f)
        }
        drawPath(canto, rendija)
        val bordes = minOf(maxOf(n, 2), maxOf(2, (g.x / s.d(1.7f)).toInt()))
        val pesos = FloatArray(bordes) { j -> 0.6f + 0.9f * azar(e.semilla, j + 300) }
        val total = pesos.sum()
        val pend = g.y / g.x
        val finas = Path()
        var t0 = 0f
        for (j in 0 until bordes) {
            val paso = pesos[j] / total
            val x0 = pl.right + g.x * t0
            val an = g.x * paso * (if (claroT) 0.6f else 0.7f)
            val yt = pl.top + g.y * t0 + s.d(1.4f) * azar(e.semilla, j + 320)
            val yb = pl.bottom + g.y * t0 - s.d(0.6f) * azar(e.semilla, j + 340)
            val col = papel(p, Offset(x0, pl.center.y), (0.15f + 0.75f * t0 + 0.12f * azar(e.semilla, j + 360)).coerceAtMost(1f))
            drawPath(poligono(x0, yt, x0 + an, yt + pend * an, x0 + an, yb + pend * an, x0, yb), col)
            if (an >= 1.5f * u) { val xm = x0 + an * 0.55f; finas.moveTo(xm, yt + pend * an * 0.55f + s.d(1.5f)); finas.lineTo(xm, yb + pend * an * 0.55f) }
            t0 += paso
        }
        drawPath(finas, rendija.copy(alpha = 0.45f), style = Stroke(0.5f * u))
        if (!p.tinta) drawPath(canto, p.s(0.16f, p.frio(pl.centerRight)))
        // Un pliego que se sale por atrás: una hoja de adentro más ancha, corrida a la derecha, con la esquina doblada y su
        // sombra en la pared.
        if (n >= 8) pliego(s, p, e, pend)
        // El canto de arriba (lo de arriba del fajo), con su luz.
        val tope = poligono(pl.left, pl.top, pl.left + g.x, pl.top + g.y, pl.right + g.x, pl.top + g.y, pl.right, pl.top)
        drawPath(tope, papel(p, pl.topCenter, 0.3f))
        if (!p.tinta && !p.o) drawPath(tope, p.b(0.3f, pl.topCenter))
        if (p.tinta) {
            drawPath(canto, p.linea(pl.centerRight), style = Stroke(0.9f * u, join = StrokeJoin.Round))
            drawPath(tope, p.linea(pl.topCenter), style = Stroke(0.9f * u, join = StrokeJoin.Round))
        } else if (p.o) {
            drawLine(p.filoFrio(pl.centerRight, 0.9f), Offset(pl.right + g.x, pl.top + g.y), Offset(pl.right + g.x, pl.bottom + g.y), 1.2f * u)
        }
        if (p.tinta && p.o) {
            drawLine(p.canto(pl.centerRight).copy(alpha = 0.85f), Offset(pl.right + g.x, pl.top + g.y), Offset(pl.right + g.x, pl.bottom + g.y), 1.5f * u)
        }
        // La edición de atrás (la que se ve cuando la de delante se inclina): las columnas de adentro. No pasa del borde de la
        // plana: a la derecha, su borde es uno más del canto.
        clipRect(right = pl.right) { atras(s, p, e) }
    }

    /**
     * El pliego que se sale por atrás del fajo: una hoja de adentro, más ancha, que asoma de canto a la derecha del fajo (su cara
     * mira de frente, como la plana), con la esquina de arriba doblada, el filo hondo por donde sale de entre las otras y su
     * sombra en la pared.
     */
    private fun DrawScope.pliego(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia, e: EstadoLibreta, pend: Float) {
        val u = s.U
        val pl = s.plana
        val g = s.atras
        val tp = 0.55f + 0.2f * azar(e.semilla, 380)
        val x0 = pl.right + g.x * tp
        val x1 = pl.right + g.x + s.d(3.2f)
        val yt = pl.top + g.y * tp + pl.height * (0.3f + 0.14f * azar(e.semilla, 381))
        val yb = pl.bottom + g.y * tp - pl.height * 0.07f
        val oreja = s.d(3.2f)
        val forma = poligono(x0, yt, x1 - oreja, yt, x1, yt + oreja, x1, yb, x0, yb)
        val claroT = p.tinta && !p.o
        if (!p.tinta) translate(s.d(1.8f), s.d(1.4f)) { drawPath(forma, p.s(0.2f, p.frio(Offset(x1, yt)))) }
        else if (p.o) translate(s.d(1.8f), s.d(1.4f)) { drawPath(forma, p.NEGRO.copy(alpha = 0.5f)) }
        drawPath(forma, papel(p, Offset(x1, (yt + yb) / 2f), 0.45f))
        if (!p.tinta && !p.o) drawPath(forma, p.b(0.12f, Offset(x1, yt)))
        // El filo hondo por donde sale y la esquina doblada (el revés del papel, más hondo).
        drawLine(if (p.tinta) p.linea(Offset(x0, yt)) else p.s(0.4f, p.frio(Offset(x0, yt))), Offset(x0 + 0.4f * u, yt), Offset(x0 + 0.4f * u, yb), 0.9f * u)
        val pico = poligono(x1 - oreja, yt, x1, yt + oreja, x1 - oreja * 0.9f, yt + oreja * 0.95f)
        drawPath(pico, mezclaPsi(papel(p, Offset(x1, yt), 0.6f), p.s(1f, 0.3f), if (claroT) 0f else 0.18f))
        if (p.tinta) {
            drawPath(forma, p.linea(Offset(x1, yt)), style = Stroke(0.8f * u, join = StrokeJoin.Round))
            drawPath(pico, p.linea(Offset(x1, yt)), style = Stroke(0.6f * u, join = StrokeJoin.Round))
        } else if (p.o) {
            drawLine(p.filoFrio(Offset(x1, yt), 0.9f), Offset(x1, yt + oreja), Offset(x1, yb), 1f * u)
        }
    }

    /** La plana de la edición de atrás, un poco corrida hacia el fondo: un titular, cuatro columnas a pulso y un recuadro. */
    private fun DrawScope.atras(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia, e: EstadoLibreta) {
        val u = s.U
        val pl = s.plana.translate(s.atras * 0.18f)
        drawRect(papel(p, pl.center, 0.25f), pl.topLeft, pl.size)
        drawRect(p.s(0.12f, 0.3f), pl.topLeft, pl.size)
        val tn = tintaDePlana(p, pl.center)
        val m = pl.deflate(s.d(8f))
        drawRect(tn.copy(alpha = 0.8f), m.topLeft, Size(m.width * 0.8f, s.d(4f)))
        drawRect(tn.copy(alpha = 0.8f), Offset(m.left, m.top + s.d(6.5f)), Size(m.width * 0.5f, s.d(4f)))
        val cuerpo = Rect(m.left, m.top + s.d(15f), m.right, m.bottom)
        columnas(cuerpo, tn, 4, e.semilla + 5, u)
        val rec = Rect(cuerpo.right - cuerpo.width * 0.24f, cuerpo.top + cuerpo.height * 0.2f, cuerpo.right, cuerpo.top + cuerpo.height * 0.62f)
        drawRect(papel(p, rec.center, 0.25f), rec.topLeft, rec.size)
        drawRect(tn.copy(alpha = 0.7f), rec.topLeft, rec.size, style = Stroke(0.8f * u))
        drawCircle(tn.copy(alpha = 0.6f), rec.width * 0.22f, rec.center)
    }

    // ---------------------------------------------------------------- la plana de delante (en su imagen)

    /** La tinta negra del periódico en [q] (en el cartel, la de grabar; su contraste con el papel se cuida en cada texto). */
    private fun tintaDePlana(p: PintorLibretaPsicodelia, q: Offset): Color =
        if (p.tinta) p.GRABAR else mezclaPsi(P.TINTA, p.hondo(P.TINTA), if (p.o) (1f - luzPlana(p, q)) * 0.5f else 0f)

    /** [c] oscurecida hacia [hacia] hasta que contraste al menos [minimo] a 1 con [fondo]. */
    private fun conContraste(c: Color, fondo: Color, hacia: Color, minimo: Float = 4.6f): Color {
        var x = c
        var k = 0
        while (contrastePsi(x, fondo) < minimo && k < 12) { x = mezclaPsi(x, hacia, 0.15f); k++ }
        return x
    }

    private fun medir(medidor: TextMeasurer, texto: String, letra: FontFamily, tam: Float, espaciado: Float = 0f): TextLayoutResult =
        medidor.measure(texto, TextStyle(fontFamily = letra, fontSize = tam.sp, lineHeight = (tam * 1.02f).sp, letterSpacing = espaciado.sp), maxLines = 1, softWrap = false)

    /** El nombre partido en dos renglones por el espacio más cercano a la mitad (o null si no tiene espacios). */
    private fun partir(t: String): Pair<String, String>? {
        val mitad = t.length / 2
        var mejor = -1
        for (i in t.indices) if (t[i] == ' ' && (mejor < 0 || kotlin.math.abs(i - mitad) < kotlin.math.abs(mejor - mitad))) mejor = i
        return if (mejor <= 0) null else t.substring(0, mejor).trim() to t.substring(mejor + 1).trim()
    }

    fun DrawScope.plana(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia, e: EstadoLibreta, medidor: TextMeasurer) {
        val u = s.U
        val pl = s.plana
        // La esquina de arriba a la derecha, doblada hacia delante (el papel de periódico no es tieso).
        val oreja = s.d(11f)
        val forma = Path().apply {
            moveTo(pl.left, pl.top); lineTo(pl.right - oreja, pl.top); lineTo(pl.right, pl.top + oreja); lineTo(pl.right, pl.bottom); lineTo(pl.left, pl.bottom); close()
        }
        // El papel: de día, la prensa con la tarde por la izquierda y las orillas amarillas; de noche, el charco de la lámpara.
        val fondo = papel(p, pl.center)
        drawPath(forma, fondo)
        clipPath(forma) {
            if (p.o && !p.tinta) {
                val t = listOf(0f, 0.35f, 0.7f, 1f)
                drawRect(Brush.radialGradient(*t.zip(t.map { f -> papel(p, s.foco + Offset(pl.width * f, pl.height * f * 0.3f)) }).toTypedArray(), center = s.foco, radius = pl.width * 1.05f))
            } else if (!p.tinta) {
                drawRect(Brush.horizontalGradient(listOf(TrazosCiudad.AL_SOL.copy(alpha = 0.22f), Color.Transparent), pl.left, pl.left + pl.width * 0.6f), pl.topLeft, pl.size)
            }
            if (!p.tinta) drawRect(Brush.radialGradient(0f to Color.Transparent, 0.62f to Color.Transparent, 1f to P.VIEJA.copy(alpha = if (p.o) 0.12f else 0.4f),
                center = pl.center, radius = pl.width * 0.72f), pl.topLeft, pl.size)
            // Las fibras del papel barato.
            val fibra = tintaDePlana(p, pl.center).copy(alpha = 0.05f)
            for (j in 0 until 34) {
                val a = Offset(pl.left + pl.width * azar(e.semilla, j), pl.top + pl.height * azar(e.semilla, j + 40))
                drawLine(fibra, a, a + Offset(s.d(3f), s.d(0.8f)), 0.5f * u)
            }
            val m = pl.deflate(s.d(7f))
            val yFecha = cabecera(s, p, e, medidor, m)
            val yCuerpo = lineaFecha(s, p, e, medidor, m, yFecha)
            cuerpo(s, p, e, Rect(m.left, yCuerpo, m.right, m.bottom - s.d(3f)))
            // El doblez de abajo: el papel se curva y se oscurece; encima, el filo de luz.
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, p.s(0.22f, 0.3f)), pl.bottom - s.d(6f), pl.bottom), Offset(pl.left, pl.bottom - s.d(6f)), Size(pl.width, s.d(6f)))
            if (!p.tinta) with(PiezasPsicodelia) { granoPelicula(forma, if (p.o) TrazosCiudad.GRANO_NOCHE else TrazosCiudad.GRANO_DIA) }
        }
        // La oreja doblada: el revés del papel, un poco más hondo, con su sombra en la plana.
        val pico = poligono(pl.right - oreja, pl.top, pl.right, pl.top + oreja, pl.right - oreja * 0.92f, pl.top + oreja * 0.9f)
        translate(s.d(1f), s.d(1.6f)) { drawPath(pico, p.s(0.22f, 0.3f)) }
        drawPath(pico, mezclaPsi(papel(p, pl.topRight, 0.35f), p.s(1f, 0.3f), if (p.tinta && !p.o) 0f else 0.1f))
        if (p.tinta && !p.o) clipPath(pico) { rayado(pico.getBounds(), 2.2f * u, 0.6f * u, p.GRABAR, -45f) }
        drawPath(pico, if (p.tinta) p.linea(pl.topRight) else p.s(0.3f, 0.3f), style = Stroke(0.6f * u, join = StrokeJoin.Round))
        // El borde: la línea del cartel o la sombra de la ciudad; de noche en la tinta, los cantos de las manchas.
        if (p.tinta) {
            drawPath(forma, if (p.o) p.CREMA.copy(alpha = 0.5f) else p.GRABAR, style = Stroke(1.1f * u))
            if (p.o) {
                clipRect(pl.left - s.d(2f), pl.top - s.d(2f), pl.center.x, pl.bottom + s.d(2f)) { drawPath(forma, p.MAG.copy(alpha = 0.8f), style = Stroke(1.6f * u)) }
                clipRect(pl.center.x, pl.top - s.d(2f), pl.right + s.d(2f), pl.bottom + s.d(2f)) { drawPath(forma, p.ULT.copy(alpha = 0.8f), style = Stroke(1.6f * u)) }
            }
        } else {
            drawPath(forma, p.s(0.3f, 0.3f), style = Stroke(0.7f * u))
            if (p.o) clipRect(pl.left - s.d(2f), pl.top - s.d(2f), pl.center.x, pl.center.y) { drawPath(forma, P.LAMPARA.copy(alpha = 0.5f), style = Stroke(1f * u)) }
        }
    }

    /**
     * La cabecera: el nombre de la libreta en tinta de tintero partido (el color corre de un lado al otro de la plana, igual en
     * los dos renglones si va partido), con un filete doble encima. Devuelve dónde acaba.
     */
    private fun DrawScope.cabecera(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia, e: EstadoLibreta, medidor: TextMeasurer, m: Rect): Float {
        val u = s.U
        val tn = tintaDePlana(p, m.topCenter)
        drawLine(tn, Offset(m.left, m.top), Offset(m.right, m.top), 1.4f * u)
        drawLine(tn, Offset(m.left, m.top + s.d(2.6f)), Offset(m.right, m.top + s.d(2.6f)), 0.6f * u)
        val letra = if (p.tinta) LetraExtra.bloque else LetraExtra.franklinTitular
        val nombre = e.nombre.trim().ifEmpty { "·" }
        val ancho = m.width - s.d(12f)
        val base = 20f
        val uno = medir(medidor, nombre, letra, base)
        var tam = base * ancho / uno.size.width.coerceAtLeast(1)
        var renglones = listOf(nombre)
        val partido = partir(nombre)
        if (tam < 15f * s.f && partido != null) {
            val a = medir(medidor, partido.first, letra, base).size.width
            val b = medir(medidor, partido.second, letra, base).size.width
            tam = base * ancho / maxOf(a, b).coerceAtLeast(1)
            renglones = listOf(partido.first, partido.second)
        }
        tam = (tam * 0.97f).coerceIn(8f, 23f * s.f)
        // Las tintas del tintero: magenta y ultramar (con la intensidad, el bermellón entre las dos), cada una legible en el papel.
        val fondo = papel(p, m.center)
        val crudas = if (p.tinta) {
            if (p.med.bermellon > 0f) listOf(p.MAG_P, mezclaPsi(p.MAG_P, p.BER_P, p.med.bermellon), p.ULT_P) else listOf(p.MAG_P, p.ULT_P)
        } else listOf(TrazosCiudad.pelicula(TrazosTinta.tinta(TrazosTinta.Tinta.MAGENTA, false, 0f)), TrazosCiudad.pelicula(TrazosTinta.tinta(TrazosTinta.Tinta.ULTRAMAR, false, 0f)))
        val tintas = crudas.map { conContraste(it, fondo, P.TINTA) }
        var y = m.top + s.d(4.5f)
        for (r in renglones) {
            val capa = medir(medidor, r, letra, tam)
            val o = Offset(m.center.x - capa.size.width / 2f, y - capa.size.height * 0.04f)
            if (p.tinta && p.med.registro > 0f) {
                val d = TrazosTinta.corrimiento(TrazosTinta.Tinta.MAGENTA, p.med.registro) * density
                val tope = 0.12f * capa.size.height
                val dd = if (d.x > tope) d * (tope / d.x) else d
                drawText(capa, color = p.MAG_P.copy(alpha = 0.45f), topLeft = o + dd)
            }
            drawText(capa, brush = Brush.horizontalGradient(tintas, m.left - o.x, m.right - o.x), topLeft = o)
            y += capa.size.height * 0.9f
        }
        return y + s.d(1.5f)
    }

    /** La línea de la fecha entre dos rayas, con la cuenta (en un renglón o, si no cabe, partida en dos por el «·»). Devuelve dónde acaba. */
    private fun DrawScope.lineaFecha(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia, e: EstadoLibreta, medidor: TextMeasurer, m: Rect, y0: Float): Float {
        val u = s.U
        val tn = tintaDePlana(p, m.center)
        drawLine(tn, Offset(m.left, y0), Offset(m.right, y0), 0.9f * u)
        val letra = LetraExtra.franklinRotulo
        val tinta = conContraste(tn, papel(p, Offset(m.right, y0)), P.TINTA, 6f)
        val texto = e.cuenta.trim()
        val base = 9.2f * s.f
        val uno = medir(medidor, texto, letra, base, 0.1f)
        val disponible = m.width - s.d(16f)
        val partes = texto.split(" · ")
        val renglones: List<String>
        var tam: Float
        if (uno.size.width <= disponible || partes.size < 2) {
            renglones = listOf(texto)
            tam = base * minOf(1f, disponible / uno.size.width.coerceAtLeast(1))
            if (tam < 7.6f && partes.size >= 2) {
                tam = base
                return dosRenglones(s, medidor, partes, letra, tam, tinta, tn, m, y0, disponible)
            }
        } else return dosRenglones(s, medidor, partes, letra, base, tinta, tn, m, y0, disponible)
        tam = tam.coerceAtLeast(6.5f)
        val capa = medir(medidor, renglones[0], letra, tam, 0.1f)
        val alto = capa.size.height.toFloat()
        drawText(capa, color = tinta, topLeft = Offset(m.center.x - capa.size.width / 2f, y0 + s.d(2f)))
        val y1 = y0 + alto + s.d(3.5f)
        adornoFecha(s, p, m, (y0 + y1) / 2f, tn)
        drawLine(tn, Offset(m.left, y1), Offset(m.right, y1), 0.5f * u)
        drawLine(tn, Offset(m.left, y1 + s.d(1.8f)), Offset(m.right, y1 + s.d(1.8f)), 0.5f * u)
        return y1 + s.d(5f)
    }

    private fun DrawScope.dosRenglones(s: SitioLibretaPsicodelia, medidor: TextMeasurer, partes: List<String>, letra: FontFamily, tam0: Float, tinta: Color, tn: Color,
                                       m: Rect, y0: Float, disponible: Float): Float {
        val u = s.U
        val a = partes[0]
        val b = partes.drop(1).joinToString(" · ")
        val wa = medir(medidor, a, letra, tam0, 0.1f).size.width
        val wb = medir(medidor, b, letra, tam0, 0.1f).size.width
        val tam = (tam0 * minOf(1f, disponible / maxOf(wa, wb).coerceAtLeast(1))).coerceAtLeast(6.5f)
        var y = y0 + s.d(1.6f)
        for (r in listOf(a, b)) {
            val capa = medir(medidor, r, letra, tam, 0.1f)
            drawText(capa, color = tinta, topLeft = Offset(m.center.x - capa.size.width / 2f, y))
            y += capa.size.height * 0.92f
        }
        val y1 = y + s.d(2f)
        drawLine(tn, Offset(m.left, y1), Offset(m.right, y1), 0.5f * u)
        drawLine(tn, Offset(m.left, y1 + s.d(1.8f)), Offset(m.right, y1 + s.d(1.8f)), 0.5f * u)
        return y1 + s.d(5f)
    }

    /** A cada lado de la línea de la fecha, el disco chico del periódico (el de las orejas de la cabecera de antes). */
    private fun DrawScope.adornoFecha(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia, m: Rect, y: Float, tn: Color) {
        val r = s.d(3.2f)
        val seg = if (p.tinta) p.MAG_P else TrazosCiudad.pelicula(TrazosTinta.tinta(TrazosTinta.Tinta.MAGENTA, false, 0f))
        for (x in listOf(m.left + s.d(4f), m.right - s.d(4f))) {
            drawCircle(tn, r, Offset(x, y))
            drawCircle(seg, r * 0.45f, Offset(x, y))
        }
    }

    /** El cuerpo: el grabado del disco hecho sol (a la tinta de grabar, con el disco en la segunda tinta) y las columnas con su titular. */
    private fun DrawScope.cuerpo(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia, e: EstadoLibreta, r: Rect) {
        val u = s.U
        if (r.height < s.d(10f)) return
        val tn = tintaDePlana(p, r.center)
        val seg = if (p.tinta) (if (p.med.bermellon > 0.5f) p.BER_P else p.MAG_P) else TrazosCiudad.pelicula(TrazosTinta.tinta(TrazosTinta.Tinta.MAGENTA, false, 0f))
        val g = Rect(r.left, r.top, r.left + r.width * 0.5f, r.bottom)
        val mc = Offset(g.center.x, g.top + g.height * 0.58f)
        val mr = minOf(g.width * 0.5f, g.height * 0.7f)
        clipRect(g.left, g.top, g.right, g.bottom) {
            drawPath(TrazosTinta.rayos(mc, mr * 0.42f, mr * 1.6f, 32, mr * 0.08f, 1.4f, e.semilla * 0.3f, 0.8f), tn.copy(alpha = 0.6f))
            conRegistro(TrazosTinta.Tinta.MAGENTA, if (p.tinta) p.med.registro * 0.6f else 0.5f) { drawCircle(seg.copy(alpha = 0.9f), mr * 0.4f, mc) }
            drawCircle(papel(p, mc), mr * 0.14f, mc)
            drawCircle(tn, mr * 0.4f, mc, style = Stroke(0.8f * u))
            for (q in 1..2) drawCircle(tn.copy(alpha = 0.5f), mr * (0.4f - 0.08f * q), mc, style = Stroke(0.4f * u))
        }
        drawRect(tn.copy(alpha = 0.7f), g.topLeft, g.size, style = Stroke(0.6f * u))
        val cols = Rect(g.right + s.d(5f), r.top, r.right, r.bottom)
        drawLine(tn.copy(alpha = 0.45f), Offset(g.right + s.d(2.5f), r.top), Offset(g.right + s.d(2.5f), r.bottom), 0.5f * u)
        drawRect(tn.copy(alpha = 0.85f), cols.topLeft, Size(cols.width * 0.95f, s.d(3.4f)))
        drawRect(tn.copy(alpha = 0.85f), Offset(cols.left, cols.top + s.d(5.4f)), Size(cols.width * 0.62f, s.d(3.4f)))
        columnas(Rect(cols.left, cols.top + s.d(12f), cols.right, cols.bottom), tn, 2, e.semilla, u)
    }

    // ---------------------------------------------------------------- la pinza (en su imagen) y la plana al abrirse

    /** La pinza negra de presión que sujeta el fajo por arriba, con sus dos alambres colgados del clavo y su sombra en la plana. */
    fun DrawScope.pinza(s: SitioLibretaPsicodelia, p: PintorLibretaPsicodelia) {
        val u = s.U
        val r = s.pinza
        val cl = s.clavo
        // La sombra de la pinza sobre la plana y sobre la pared.
        drawRect(p.s(0.25f, 0.2f), Offset(r.left + s.d(2f), r.bottom - s.d(0.5f)), Size(r.width, s.d(2.6f)))
        // Los alambres: de cada oreja de la pinza al clavo.
        val alambre = Path().apply {
            moveTo(r.left + s.d(5f), r.top + s.d(2f)); cubicTo(r.left + s.d(5f), r.top - s.d(10f), cl.x - s.d(6f), cl.y + s.d(4f), cl.x - s.d(1.2f), cl.y - s.d(1.5f))
            moveTo(r.right - s.d(5f), r.top + s.d(2f)); cubicTo(r.right - s.d(5f), r.top - s.d(10f), cl.x + s.d(6f), cl.y + s.d(4f), cl.x + s.d(1.2f), cl.y - s.d(1.5f))
        }
        if (!p.o) translate(s.d(3f), s.d(2f)) { drawPath(alambre, p.s(0.18f), style = Stroke(s.d(1.3f))) }
        drawPath(alambre, p.c(M.CROMO, cl), style = Stroke(s.d(1.4f), cap = StrokeCap.Round))
        drawPath(alambre, p.b(0.5f, cl), style = Stroke(s.d(0.5f), cap = StrokeCap.Round))
        if (p.tinta) drawPath(alambre, p.linea(cl).copy(alpha = 0.6f), style = Stroke(0.5f * u))
        // El cuerpo: la chapa negra doblada, con el lomo redondo arriba y la mordida abajo.
        val cuerpo = Path().apply {
            moveTo(r.left + s.d(2f), r.bottom); lineTo(r.left, r.top + s.d(4f)); quadraticTo(r.left + s.d(1f), r.top, r.left + s.d(6f), r.top)
            lineTo(r.right - s.d(6f), r.top); quadraticTo(r.right - s.d(1f), r.top, r.right, r.top + s.d(4f)); lineTo(r.right - s.d(2f), r.bottom); close()
        }
        pieza(p, cuerpo, M.PINZA, r, RinconLibretaPsicodelia.PLANO)
        drawLine(p.b(0.45f, r.center), Offset(r.left + s.d(6f), r.top + s.d(1.2f)), Offset(r.right - s.d(8f), r.top + s.d(1.2f)), s.d(1.3f), StrokeCap.Round)
        drawLine(p.c(M.CROMO, r.center).copy(alpha = 0.5f), Offset(r.left + s.d(2.5f), r.bottom - s.d(1f)), Offset(r.right - s.d(2.5f), r.bottom - s.d(1f)), 0.7f * u)
        for (x in listOf(r.left + s.d(5f), r.right - s.d(5f))) {
            drawCircle(p.c(M.CROMO, Offset(x, r.top)), s.d(1.8f), Offset(x, r.top + s.d(2f)))
            drawCircle(p.s(0.5f), s.d(0.8f), Offset(x, r.top + s.d(2f)))
        }
    }

    /**
     * La edición de delante en cada dibujo: cerrada, su imagen tal cual; al abrirse, se inclina hacia quien mira girando sobre su
     * doblez de abajo (se acorta hacia él y se oscurece un poco al apartarse de la luz).
     */
    fun DrawScope.delantera(img: ImageBitmap, o: IntOffset, s: SitioLibretaPsicodelia, a: Float, oscuro: Boolean) {
        val esq = Offset(o.x.toFloat(), o.y.toFloat())
        if (a <= 0.001f) { drawImage(img, topLeft = esq); return }
        val ang = a * 72f * PI.toFloat() / 180f
        val co = cos(ang)
        val pivote = Offset(s.plana.center.x, s.plana.bottom)
        withTransform({ scale(1f + 0.06f * a, co, pivote) }) {
            drawImage(img, topLeft = esq)
            drawRect(Color.Black.copy(alpha = (if (oscuro) 0.45f else 0.3f) * (1f - co)), s.plana.topLeft, s.plana.size)
        }
    }

}
