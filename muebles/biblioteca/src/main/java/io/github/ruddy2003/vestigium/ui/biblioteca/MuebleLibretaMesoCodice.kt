package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import io.github.ruddy2003.vestigium.ui.LetraExtra
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.ALMAGRE
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.AZUL
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.CINABRIO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.ESTUCO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.ESTUCO_HONDO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.HENEQUEN
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.HENEQUEN_OSC
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.JADE
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.JADE_LUZ
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.NEGRO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.OCRE
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.PALMA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.PALMA_LUZ
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.PALMA_OSC
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.VENADO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaMeso.VENADO_OSC
import io.github.ruddy2003.vestigium.ui.biblioteca.SitioLibretaMeso.Companion.ALTO_PAG
import io.github.ruddy2003.vestigium.ui.biblioteca.SitioLibretaMeso.Companion.ALTO_TAPA
import io.github.ruddy2003.vestigium.ui.biblioteca.SitioLibretaMeso.Companion.ANCHO_PAG
import io.github.ruddy2003.vestigium.ui.biblioteca.SitioLibretaMeso.Companion.CANTO
import io.github.ruddy2003.vestigium.ui.biblioteca.SitioLibretaMeso.Companion.FRISO
import io.github.ruddy2003.vestigium.ui.biblioteca.SitioLibretaMeso.Companion.MURO_BAJO
import io.github.ruddy2003.vestigium.ui.biblioteca.SitioLibretaMeso.Companion.Z_TAPA
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import kotlin.math.cos
import kotlin.math.sin

/**
 * La tapa del códice ya medida y con su luz, una por modo: sirve para la libreta cerrada y para la tapa que gira al abrirla
 * (así sus textos se miden una vez y no en cada cuadro de la animación).
 */
internal class TapaCodiceMeso(
    val pielIzq: Color, val pielDer: Color, val pielHonda: Color, val pelo: Color, val sombra: Color,
    val estuco: Color, val estucoHondo: Color, val roja: Color,
    val textos: List<Pair<TextLayoutResult, Rect>>,
)

/** Los colores de una página del códice con la luz que le llega: el estuco de cada orilla, el marco, el negro y los pigmentos. */
internal class TintasPaginaMeso(val izq: Color, val der: Color, val rojo: Color, val negro: Color, val pig: Array<Color>, val claro: Color)

/**
 * El «Códice en biombo» de la libreta de Mesoamérica: el petate, la sombra que echa, las páginas tendidas en zigzag (de estuco,
 * con el marco y las guías de cinabrio y sus registros pintados: bloques, ondas, zigzag y campos, sin ningún signo), el bloque
 * plegado con su cabeza, su canto con los pliegues, la tapa de tabla forrada de piel de venado con la etiqueta de estuco y el
 * cordel de henequén con su cuenta de jade; y, al abrirse, la tapa que gira sobre su canto derecho y deja ver la primera página.
 */
internal object CodiceLibretaMeso {
    private val LETRA = LetraExtra.codice
    private val tapas = arrayOfNulls<TapaCodiceMeso>(2)
    /** La piel de la tapa no cambia con las páginas: su semilla es fija. */
    private const val SEMILLA_PIEL = 5

    private fun quad(a: Offset, b: Offset, c: Offset, d: Offset) = Path().apply { moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close() }

    /** La cara de la tapa en la pantalla, cerrada (de frente: un rectángulo). */
    private fun frente(s: SitioLibretaMeso): Rect {
        val a = s.banco(s.tapaIzq, Z_TAPA, ALTO_TAPA); val b = s.banco(s.tapaDer, Z_TAPA)
        return Rect(a.x, a.y, b.x, b.y)
    }

    /**
     * Lleva una página (o la tapa) dibujada de frente, de [ANCHO_PAG] dp de ancho y [alto] px de alto, a su lugar: de pie en la
     * huella entre el pie izquierdo [a] y el derecho [b] (en la pantalla).
     */
    private fun matriz(a: Offset, b: Offset, alto: Float, s: SitioLibretaMeso): Matrix {
        val p = ANCHO_PAG * s.U
        val m = Matrix()
        m.values[Matrix.ScaleX] = (b.x - a.x) / p
        m.values[Matrix.SkewY] = (b.y - a.y) / p
        m.values[Matrix.TranslateX] = a.x
        m.values[Matrix.TranslateY] = a.y - alto
        return m
    }

    // ---------------------------------------------------------------- el petate

    /** El petate de palma bajo el códice: tejido de petatillo, visto un poco desde arriba, con su orilla que cae por el canto. */
    fun DrawScope.petate(s: SitioLibretaMeso, l: LuzLibretaMeso) {
        val U = s.U
        val x0 = (if (s.tendidas > 0) s.pliegues.last().first else s.tapaIzq) - 16f
        val x1 = s.tapaDer + 10f
        val z0 = 1f; val z1 = 74f
        val a = s.banco(x0, z0); val b = s.banco(x1, z0); val c = s.banco(x1, z1); val d = s.banco(x0, z1)
        val forma = quad(a, b, c, d)
        val caja = Rect(a.x, d.y, c.x, a.y)
        planoMeso(l, forma, PALMA, caja, sol = 1f)
        clipPath(forma) {
            val oscura = l.c(PALMA_OSC, caja.center).copy(alpha = 0.5f)
            val clara = l.c(PALMA_LUZ, caja.center).copy(alpha = 0.45f)
            // Las tiras a lo hondo (se ven sesgadas), una clara y una oscura, y las de lo ancho: el tejido.
            var x = x0 - 32f; var k = 0
            while (x < x1) {
                drawLine(if (k % 2 == 0) oscura else clara, s.banco(x, z0), s.banco(x, z1), 0.8f * U)
                x += 4.5f; k++
            }
            var z = z0 + 3f
            while (z < z1) { drawLine(oscura, s.banco(x0, z), s.banco(x1, z), 0.6f * U); z += 5f }
        }
        // La orilla de delante, rematada, que cae un poco por el canto.
        val caida = quad(a, b, Offset(b.x - 1f * U, b.y + 3.2f * U), Offset(a.x + 1f * U, a.y + 3.2f * U))
        drawPath(caida, l.plano(PALMA_OSC, a.x, b.x, a.y + 1.5f * U, sol = 0.8f))
        if (l.oscuro) drawPath(caida, l.charco(PALMA_OSC, 0.8f))
        drawLine(l.filo(0.45f, Offset((a.x + b.x) / 2f, a.y)), a, b, 0.8f * U)
        drawLine(l.frio(0.4f, a), a, Offset(a.x + 40f * U, a.y), 0.8f * U)
        drawLine(l.sombra(0.3f), Offset(a.x + 1f * U, a.y + 3.4f * U), Offset(b.x - 1f * U, b.y + 3.4f * U), 1f * U)
    }

    // ---------------------------------------------------------------- las sombras

    /** La silueta del códice (las páginas tendidas y el bloque), toda en el mismo sentido para que se una sin huecos. */
    private fun silueta(s: SitioLibretaMeso): Path {
        val p = Path()
        val h = ALTO_PAG * s.U
        for (i in 0 until s.tendidas) {
            val (xa, za) = s.pliegues[i + 1]; val (xb, zb) = s.pliegues[i]
            val a = s.banco(xa, za); val b = s.banco(xb, zb)
            p.moveTo(a.x, a.y - h); p.lineTo(b.x, b.y - h); p.lineTo(b.x, b.y); p.lineTo(a.x, a.y); p.close()
        }
        val z1 = Z_TAPA + s.grueso
        val fbl = s.banco(s.tapaIzq, Z_TAPA); val fbr = s.banco(s.tapaDer, Z_TAPA)
        val bbr = s.banco(s.tapaDer, z1); val btl = s.banco(s.tapaIzq, z1, ALTO_TAPA); val btr = s.banco(s.tapaDer, z1, ALTO_TAPA)
        p.moveTo(fbl.x, fbl.y - ALTO_TAPA * s.U); p.lineTo(btl.x, btl.y); p.lineTo(btr.x, btr.y); p.lineTo(bbr.x, bbr.y)
        p.lineTo(fbr.x, fbr.y); p.lineTo(fbl.x, fbl.y); p.close()
        return p
    }

    /**
     * Las sombras del códice: en el muro, su silueta corrida y blanda (de día, a la derecha, lejos de la puerta; de noche, a la
     * izquierda de la tea); en el petate, la que echa cada página y el bloque hacia el mismo lado.
     */
    fun DrawScope.sombras(s: SitioLibretaMeso, l: LuzLibretaMeso) {
        val U = s.U
        val sil = silueta(s)
        val dx = (if (l.oscuro) -18f else 15f) * U
        val dy = (if (l.oscuro) -1.5f else 3f) * U
        clipRect(0f, FRISO * U, size.width, MURO_BAJO * U) {
            for (j in 1..4) translate(dx * j / 4f, dy * j / 4f) { drawPath(sil, l.sombra(if (l.oscuro) 0.09f else 0.065f)) }
        }
        val ox = if (l.oscuro) -15f else 13f
        val oz = if (l.oscuro) 9f else 12f
        val z1 = Z_TAPA + s.grueso
        clipRect(0f, MURO_BAJO * U, size.width, CANTO * U) {
            fun echada(xa: Float, za: Float, xb: Float, zb: Float) {
                val f = quad(s.banco(xa, za), s.banco(xb, zb), s.banco(xb + ox, zb + oz), s.banco(xa + ox, za + oz))
                drawPath(f, l.sombra(0.17f))
            }
            for (i in 0 until s.tendidas) { val (xa, za) = s.pliegues[i + 1]; val (xb, zb) = s.pliegues[i]; echada(xa, za, xb, zb) }
            echada(s.tapaIzq, z1, s.tapaDer, z1)
            if (l.oscuro) echada(s.tapaIzq, Z_TAPA, s.tapaIzq, z1) else echada(s.tapaDer, Z_TAPA, s.tapaDer, z1)
        }
    }

    // ---------------------------------------------------------------- las páginas tendidas

    /**
     * Los colores de una página de pie entre [a] y [b] (sus pies en la pantalla), que mira a la puerta [sol] y a la tea [tea]; de
     * día, con [brillo], la luz de la puerta la aclara más.
     */
    private fun tintas(l: LuzLibretaMeso, a: Offset, b: Offset, h: Float, sol: Float, tea: Float, brillo: Float = 0f): TintasPaginaMeso {
        val m = Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f - h * 0.5f)
        fun c(col: Color, p: Offset = m): Color { val x = l.c(col, p, sol, tea); return if (l.oscuro || brillo <= 0f) x else mezcla(x, l.alSol(x), brillo) }
        return TintasPaginaMeso(
            c(ESTUCO, Offset(a.x, a.y - h * 0.5f)), c(ESTUCO, Offset(b.x, b.y - h * 0.5f)), c(CINABRIO), c(NEGRO),
            arrayOf(c(CINABRIO), c(AZUL), c(OCRE), c(JADE), c(ALMAGRE)), c(Color(0xFF8CC2CE)),
        )
    }

    /**
     * Las páginas tendidas en zigzag: cada una se pinta de frente y se lleva a su lugar. Las que miran a la izquierda (a la
     * puerta) van claras de día y frías de luna de noche; la que mira a la derecha, en su sombra de día y encendida por la tea de
     * noche. La última, a medio pintar: su registro de abajo tiene solo el contorno negro, sin color.
     */
    fun DrawScope.paginas(s: SitioLibretaMeso, l: LuzLibretaMeso, semilla: Int) {
        val U = s.U
        val h = ALTO_PAG * U
        for (i in 0 until s.tendidas) {
            val (xa, za) = s.pliegues[i + 1]; val (xb, zb) = s.pliegues[i]
            val a = s.banco(xa, za); val b = s.banco(xb, zb)
            val izquierda = i % 2 == 0
            val t = tintas(l, a, b, h, if (izquierda) 1f else (if (l.oscuro) 0.42f else 0.15f), if (izquierda) 0.12f else 1f, if (izquierda) 0.55f else 0f)
            withTransform({ transform(matriz(a, b, h, s)) }) { pagina(t, U, semilla * 7 + i * 13, mitad = i == s.tendidas - 1) }
            // El pie en el petate, el canto de arriba (le da la luz de arriba) y, de noche, la luna en la orilla de la puerta.
            drawLine(l.sombra(0.5f), a, b, 1.3f * U)
            drawLine(l.filo(if (izquierda) 0.55f else 0.4f, if (izquierda) a else b), Offset(a.x, a.y - h), Offset(b.x, b.y - h), 0.8f * U)
            if (izquierda) drawLine(l.frio(0.8f, a), Offset(a.x, a.y - h), a, 1.2f * U)
        }
        // Los pliegues: el del fondo, una arruga honda; la orilla suelta de la última, un filo.
        for (i in 1..s.tendidas) {
            val (x, z) = s.pliegues[i]
            val pie = s.banco(x, z); val tope = Offset(pie.x, pie.y - h)
            if (i % 2 == 1 && i < s.tendidas) drawLine(l.sombra(0.4f), tope, pie, 1.4f * U)
            else drawLine(if (l.oscuro) l.frio(0.7f, pie) else l.filo(0.5f, pie), tope, pie, 0.9f * U)
        }
    }

    /**
     * Una página de frente, en su sistema: el estuco, el marco y las dos guías rojas, y en cada registro su pintura. Con [mitad],
     * el registro de abajo está a medio pintar: todo su contorno negro y el color, solo en su primer tercio, que acaba a pincel.
     */
    private fun DrawScope.pagina(t: TintasPaginaMeso, U: Float, sem: Int, mitad: Boolean) {
        val pw = ANCHO_PAG * U; val ph = ALTO_PAG * U
        drawRect(Brush.horizontalGradient(listOf(t.izq, t.der), 0f, pw), Offset.Zero, Size(pw, ph))
        // El estuco, dado a mano: un repaso un poco más claro y otro más hondo.
        drawOval(mezcla(t.izq, Color.White, 0.3f).copy(alpha = 0.25f), Offset(pw * 0.1f, ph * 0.08f), Size(pw * 0.7f, ph * 0.3f))
        drawOval(mezcla(t.der, NEGRO, 0.2f).copy(alpha = 0.08f), Offset(pw * 0.35f, ph * 0.6f), Size(pw * 0.6f, ph * 0.35f))
        val m = 5f * U
        val marco = Rect(m, m, pw - m, ph - m)
        drawPath(mano(marco, U, sem + 900), t.rojo, style = Stroke(1.4f * U))
        val y1 = marco.top + marco.height * 0.34f; val y2 = marco.top + marco.height * 0.67f
        drawLine(t.rojo, Offset(marco.left, y1), Offset(marco.right, y1 + 0.5f * U), 1.1f * U)
        drawLine(t.rojo, Offset(marco.left, y2 + 0.4f * U), Offset(marco.right, y2), 1.1f * U)
        val cortes = floatArrayOf(marco.top, y1, y2, marco.bottom)
        val base = (azar(sem, 0) * 4f).toInt()
        for (j in 0 until 3) {
            val r = Rect(marco.left + 4f * U, cortes[j] + 4f * U, marco.right - 4f * U, cortes[j + 1] - 4f * U)
            val tipo = (base + j) % 4
            val sj = sem + j * 3
            if (mitad && j == 2) {
                pieza(tipo, r, t, sj, false, U)
                clipRect(r.left - 2f * U, r.top - 2f * U, r.left + r.width * 0.38f, r.bottom + 2f * U) { pieza(tipo, r, t, sj, true, U) }
            } else pieza(tipo, r, t, sj, true, U)
        }
    }

    private fun DrawScope.pieza(tipo: Int, r: Rect, t: TintasPaginaMeso, sem: Int, lleno: Boolean, U: Float) = when (tipo) {
        0 -> bloques(r, t, sem, lleno, U)
        1 -> ondas(r, t, sem, lleno, U)
        2 -> zigzag(r, t, sem, lleno, U)
        else -> campo(r, t, sem, lleno, U)
    }

    /** Un rectángulo hecho a pincel: sus esquinas y sus lados se tuercen un poco. */
    private fun mano(r: Rect, U: Float, sem: Int): Path = Path().apply {
        fun j(k: Int) = (azar(sem, 200 + k) - 0.5f) * 1.3f * U
        moveTo(r.left + j(0), r.top + j(1))
        quadraticTo(r.center.x + j(2), r.top + j(3), r.right + j(4), r.top + j(5))
        quadraticTo(r.right + j(6), r.center.y + j(7), r.right + j(8), r.bottom + j(9))
        quadraticTo(r.center.x + j(10), r.bottom + j(11), r.left + j(12), r.bottom + j(13))
        quadraticTo(r.left + j(14), r.center.y + j(15), r.left + j(0), r.top + j(1))
        close()
    }

    /** El contorno negro: firme si la pieza está pintada; si no, el trazo de antes de pintar, más suelto y gris. */
    private fun contorno(t: TintasPaginaMeso, lleno: Boolean) = if (lleno) t.negro else t.negro.copy(alpha = 0.5f)

    /** Una mano de gouache: el color con una pasada más clara arriba, como queda el pigmento al secar. */
    private fun DrawScope.color(forma: Path, r: Rect, c: Color) {
        drawPath(forma, c)
        drawRect(mezcla(c, Color.White, 0.35f).copy(alpha = 0.22f), Offset(r.left + r.width * 0.06f, r.top + r.height * 0.08f), Size(r.width * 0.7f, r.height * 0.22f))
    }

    /** Dos o tres bloques de color con su contorno negro; en uno de cada dos, una banda de otro pigmento. */
    private fun DrawScope.bloques(r: Rect, t: TintasPaginaMeso, sem: Int, lleno: Boolean, U: Float) {
        val n = if (azar(sem, 5) < 0.5f) 2 else 3
        val hueco = 3f * U
        var suma = 0f
        val pesos = FloatArray(n) { val p = 0.7f + 0.6f * azar(sem, 10 + it); suma += p; p }
        var x = r.left
        for (k in 0 until n) {
            val bw = (r.width - hueco * (n - 1)) * pesos[k] / suma
            val alto = r.height * (0.72f + 0.28f * azar(sem, 20 + k))
            val b = Rect(x, r.bottom - alto, x + bw, r.bottom)
            val forma = mano(b, U, sem + k * 17)
            if (lleno) {
                color(forma, b, t.pig[(azar(sem, 30 + k) * 5f).toInt() % 5])
                if (k % 2 == 0) drawRect(t.pig[(k + 2 + (azar(sem, 35) * 3f).toInt()) % 5], Offset(b.left + 0.6f * U, b.top + b.height * 0.6f), Size(b.width - 1.2f * U, b.height * 0.17f))
            }
            drawPath(forma, contorno(t, lleno), style = Stroke(1.1f * U))
            x += bw + hueco
        }
    }

    /** Una banda de azul maya con dos ondas claras: agua. */
    private fun DrawScope.ondas(r: Rect, t: TintasPaginaMeso, sem: Int, lleno: Boolean, U: Float) {
        val b = Rect(r.left, r.top + r.height * 0.14f, r.right, r.bottom - r.height * 0.14f)
        val forma = mano(b, U, sem)
        if (lleno) color(forma, b, t.pig[1])
        val onda = Path()
        val paso = 10f * U
        for (f in 0 until 2) {
            val y = b.top + b.height * (0.34f + 0.32f * f)
            var x = b.left - paso * 0.5f * f
            onda.moveTo(x, y)
            while (x < b.right) {
                onda.quadraticTo(x + paso * 0.25f, y - 2.2f * U, x + paso * 0.5f, y)
                onda.quadraticTo(x + paso * 0.75f, y + 2.2f * U, x + paso, y)
                x += paso
            }
        }
        clipRect(b.left, b.top, b.right, b.bottom) { drawPath(onda, if (lleno) t.claro else contorno(t, false), style = Stroke(1.1f * U)) }
        drawPath(forma, contorno(t, lleno), style = Stroke(1.1f * U))
    }

    /** Una banda de un pigmento con un zigzag de otro a lo largo, como la orla de un tejido. */
    private fun DrawScope.zigzag(r: Rect, t: TintasPaginaMeso, sem: Int, lleno: Boolean, U: Float) {
        val b = Rect(r.left, r.top + r.height * 0.12f, r.right, r.bottom - r.height * 0.12f)
        val forma = mano(b, U, sem)
        val i = intArrayOf(2, 4, 3, 0)[(azar(sem, 60) * 4f).toInt() % 4]
        if (lleno) color(forma, b, t.pig[i])
        val n = (b.width / (15f * U)).toInt().coerceAtLeast(2)
        val paso = b.width / n
        val z = Path()
        z.moveTo(b.left, b.bottom - b.height * 0.26f)
        for (k in 0 until n) { z.lineTo(b.left + paso * (k + 0.5f), b.top + b.height * 0.26f); z.lineTo(b.left + paso * (k + 1), b.bottom - b.height * 0.26f) }
        val trazo = if (lleno) t.pig[if (i == 0) 1 else 0] else contorno(t, false)
        if (lleno) drawPath(z, t.negro, style = Stroke(3.6f * U))
        drawPath(z, trazo, style = Stroke(2.4f * U))
        drawPath(forma, contorno(t, lleno), style = Stroke(1.1f * U))
    }

    /** Un campo de color con su orla de otro pigmento, a un lado; al otro, un bloque angosto. */
    private fun DrawScope.campo(r: Rect, t: TintasPaginaMeso, sem: Int, lleno: Boolean, U: Float) {
        val ancho = r.width * (0.56f + 0.2f * azar(sem, 50))
        val izq = azar(sem, 51) < 0.5f
        val b = if (izq) Rect(r.left, r.top, r.left + ancho, r.bottom) else Rect(r.right - ancho, r.top, r.right, r.bottom)
        val o = if (izq) Rect(b.right + 3f * U, r.top + r.height * 0.3f, r.right, r.bottom) else Rect(r.left, r.top + r.height * 0.3f, b.left - 3f * U, r.bottom)
        val fb = mano(b, U, sem); val fo = mano(o, U, sem + 7)
        if (lleno) {
            val i = (azar(sem, 52) * 5f).toInt() % 5
            color(fb, b, t.pig[i])
            val bb = b.deflate(3.4f * U)
            drawPath(mano(bb, U, sem + 3), t.pig[(i + 1) % 5], style = Stroke(2.2f * U))
            color(fo, o, t.pig[(i + 3) % 5])
        }
        drawPath(fb, contorno(t, lleno), style = Stroke(1.1f * U))
        drawPath(fo, contorno(t, lleno), style = Stroke(1.1f * U))
    }

    // ---------------------------------------------------------------- el bloque plegado

    /**
     * El bloque plegado, a la derecha: su cabeza (los cantos de las páginas entre las dos tablas), su canto con los pliegues (más
     * cuantas más páginas), la tapa de piel de venado con la etiqueta y el cordel de henequén con su cuenta de jade.
     */
    fun DrawScope.bloque(e: EstadoLibreta, s: SitioLibretaMeso, l: LuzLibretaMeso, medidor: TextMeasurer) {
        val t = construirTapa(e, s, l, medidor)
        tapas[if (l.oscuro) 1 else 0] = t
        cabeza(s, l)
        canto(s, l, cordel = true)
        val f = frente(s)
        drawRect(l.sombra(0.3f), Offset(f.left - 0.8f * s.U, f.top + 1f * s.U), Size(0.8f * s.U, f.height - 1f * s.U))
        translate(f.left, f.top) { tapaPiel(t, s.U) }
        cordel(s, l)
    }

    /** La cabeza del bloque: los cantos de las páginas, a lo ancho, entre la tabla de delante y la del fondo. */
    private fun DrawScope.cabeza(s: SitioLibretaMeso, l: LuzLibretaMeso) {
        val U = s.U
        val z1 = Z_TAPA + s.grueso
        val a = s.banco(s.tapaIzq, Z_TAPA, ALTO_TAPA); val b = s.banco(s.tapaDer, Z_TAPA, ALTO_TAPA)
        val c = s.banco(s.tapaDer, z1, ALTO_TAPA); val d = s.banco(s.tapaIzq, z1, ALTO_TAPA)
        val forma = quad(a, b, c, d)
        drawPath(forma, l.plano(ESTUCO_HONDO, a.x, c.x, a.y, sol = 0.95f, tea = 0.6f))
        if (l.oscuro) drawPath(forma, l.charco(ESTUCO_HONDO, 0.95f, 0.6f))
        val n = (s.grueso / 2.4f).toInt()
        val raya = l.c(PALMA_OSC, a, 0.8f, 0.6f).copy(alpha = 0.35f)
        for (k in 1 until n) {
            val z = Z_TAPA + 2f + (s.grueso - 4f) * k / n
            drawLine(raya, s.banco(s.tapaIzq + 1f, z, ALTO_TAPA), s.banco(s.tapaDer - 1f, z, ALTO_TAPA), 0.5f * U)
        }
        drawPath(quad(a, b, s.banco(s.tapaDer, Z_TAPA + 2f, ALTO_TAPA), s.banco(s.tapaIzq, Z_TAPA + 2f, ALTO_TAPA)), l.c(VENADO, a, 1f, 0.6f))
        drawPath(quad(s.banco(s.tapaIzq, z1 - 2f, ALTO_TAPA), s.banco(s.tapaDer, z1 - 2f, ALTO_TAPA), c, d), l.c(VENADO_OSC, d, 0.9f, 0.6f))
        drawLine(l.filo(0.55f, a), a, b, 0.7f * U)
    }

    /**
     * El canto derecho del bloque: los pliegues de las páginas, de pie (uno claro y uno en sombra, tantos como su grueso), entre
     * los cantos de las dos tablas; de día, a la sombra; de noche, de cara a la tea. Con [cordel], las dos vueltas del cordel.
     */
    private fun DrawScope.canto(s: SitioLibretaMeso, l: LuzLibretaMeso, cordel: Boolean) {
        val U = s.U
        val z1 = Z_TAPA + s.grueso
        val a = s.banco(s.tapaDer, Z_TAPA, ALTO_TAPA); val b = s.banco(s.tapaDer, z1, ALTO_TAPA)
        val c = s.banco(s.tapaDer, z1); val d = s.banco(s.tapaDer, Z_TAPA)
        val m = Offset((a.x + b.x) / 2f, (a.y + d.y) / 2f)
        drawPath(quad(a, b, c, d), Brush.verticalGradient(listOf(l.c(ESTUCO, Offset(m.x, a.y), 0.42f, 1f), l.c(ESTUCO_HONDO, Offset(m.x, d.y), 0.35f, 1f)), a.y, d.y))
        val n = (s.grueso / 1.6f).toInt().coerceAtLeast(2)
        val oscura = l.sombra(0.32f); val clara = l.filo(0.4f, m)
        for (k in 1 until n) {
            val z = Z_TAPA + 2f + (s.grueso - 4f) * k / n
            drawLine(if (k % 2 == 0) oscura else clara, s.banco(s.tapaDer, z, ALTO_TAPA - 2.5f), s.banco(s.tapaDer, z, 2.5f), 0.5f * U)
        }
        val tabla = l.c(VENADO_OSC, m, 0.45f, 1f)
        drawPath(quad(a, s.banco(s.tapaDer, Z_TAPA + 2f, ALTO_TAPA), s.banco(s.tapaDer, Z_TAPA + 2f), d), tabla)
        drawPath(quad(s.banco(s.tapaDer, z1 - 2f, ALTO_TAPA), b, c, s.banco(s.tapaDer, z1 - 2f)), tabla)
        drawLine(l.filo(0.5f, m), a, d, 0.7f * U)
        if (cordel) {
            val hen = l.c(HENEQUEN, m, 0.5f, 1f)
            for (alto in floatArrayOf(36f, 32f)) drawLine(hen, s.banco(s.tapaDer, Z_TAPA, alto), s.banco(s.tapaDer, z1 + 0.5f, alto), 1.5f * U)
        }
    }

    /** El cordel de henequén ceñido a la tapa: dos vueltas, el nudo y el cabo con la cuenta de jade colgando. */
    private fun DrawScope.cordel(s: SitioLibretaMeso, l: LuzLibretaMeso) {
        val U = s.U
        val c = s.banco(s.tapaIzq + ANCHO_PAG * 0.5f, Z_TAPA, 34f)
        val hen = l.c(HENEQUEN, c, 0.9f, 0.8f)
        val hondo = l.c(HENEQUEN_OSC, c, 0.6f, 0.8f)
        for (alto in floatArrayOf(36f, 32f)) {
            val a = s.banco(s.tapaIzq - 0.6f, Z_TAPA - 0.5f, alto); val b = s.banco(s.tapaDer + 0.2f, Z_TAPA - 0.5f, alto)
            drawLine(l.sombra(0.35f), Offset(a.x, a.y + 1.2f * U), Offset(b.x, b.y + 1.2f * U), 1.3f * U)
            drawLine(hen, a, b, 1.6f * U)
            drawLine(hondo, Offset(a.x, a.y + 0.5f * U), Offset(b.x, b.y + 0.5f * U), 0.5f * U)
        }
        drawOval(l.sombra(0.3f), Offset(c.x - 3f * U, c.y - 1.6f * U), Size(7.6f * U, 6.4f * U))
        drawOval(hen, Offset(c.x - 3.6f * U, c.y - 3.2f * U), Size(7.2f * U, 6.2f * U))
        drawOval(hondo, Offset(c.x - 3.6f * U, c.y - 3.2f * U), Size(7.2f * U, 6.2f * U), style = Stroke(0.6f * U))
        drawLine(hen, c, c + Offset(-4.5f * U, 10f * U), 1.3f * U, StrokeCap.Round)
        val cuenta = c + Offset(3f * U, 17f * U)
        drawLine(hen, c, cuenta - Offset(0f, 4.4f * U), 1.3f * U, StrokeCap.Round)
        jade(cuenta, 5f * U, l, U)
    }

    /** La cuenta de jade: redonda, con su brillo (de día, el de la puerta; de noche, el de la tea, del otro lado). */
    private fun DrawScope.jade(c: Offset, r: Float, l: LuzLibretaMeso, U: Float) {
        drawCircle(l.sombra(0.35f), r, c + Offset((if (l.oscuro) -1.4f else 1.4f) * U, 1.6f * U))
        val luz = if (l.oscuro) c + Offset(r * 0.4f, -r * 0.35f) else c - Offset(r * 0.4f, r * 0.4f)
        drawCircle(Brush.radialGradient(listOf(l.c(JADE_LUZ, c, 1f, 1f), l.c(JADE, c, 0.8f, 1f), l.c(Color(0xFF1C4A34), c, 0.4f, 1f)), luz, r * 1.5f), r, c)
        drawCircle(if (l.oscuro) l.filo(0.7f, c) else Color.White.copy(alpha = 0.55f), r * 0.24f, luz)
    }

    // ---------------------------------------------------------------- la tapa y su etiqueta

    /** Mide los textos de la etiqueta y toma los colores de la tapa con su luz, cerrada. */
    private fun construirTapa(e: EstadoLibreta, s: SitioLibretaMeso, l: LuzLibretaMeso, medidor: TextMeasurer): TapaCodiceMeso {
        val U = s.U
        val f = frente(s)
        val et = Offset(f.center.x, f.top + 59f * U)
        val estuco = l.claro(ESTUCO, et, 0.95f, 0.85f)
        val estucoHondo = l.claro(ESTUCO_HONDO, Offset(f.right - 6f * U, f.top + 99f * U), 0.85f, 0.85f)
        val tinta = legibleMeso(estucoHondo, l.c(NEGRO, et))
        val roja = legibleMeso(estucoHondo, if (l.oscuro) l.claro(CINABRIO, et) else CINABRIO)
        val pw = ANCHO_PAG * U
        val textos = ArrayList<Pair<TextLayoutResult, Rect>>()
        fun poner(t: String, r: Rect, color: Color, tam: Float, peso: FontWeight, minimo: Float) {
            capaEn(medidor, t, r, LETRA, color, tam, peso = peso, minimo = minimo)?.let { textos += it to r }
        }
        val nombre = partirNombreMeso(e.nombre)
        val altoN = 30f / nombre.size
        nombre.forEachIndexed { k, t -> poner(t, Rect(10f * U, (22.5f + altoN * k) * U, pw - 10f * U, (22.5f + altoN * (k + 1)) * U), tinta, 13.5f, FontWeight.Bold, 8f) }
        val cuenta = partirCuentaMeso(e.cuenta)
        val numero = cuenta.size == 3 || (cuenta.size == 2 && cuenta[0].all { it.isDigit() })
        var y = 59f
        cuenta.forEachIndexed { k, t ->
            val grande = numero && k == 0
            val alto = if (grande) 13f else 11f
            poner(t, Rect(9f * U, y * U, pw - 9f * U, (y + alto) * U), roja, if (grande) 12f else 9.5f, if (grande) FontWeight.Bold else FontWeight.Normal, 6.5f)
            y += alto
        }
        return TapaCodiceMeso(
            pielIzq = l.c(VENADO, Offset(f.left, f.center.y), 0.95f, 0.75f), pielDer = l.c(VENADO, Offset(f.right, f.center.y), 0.8f, 0.75f),
            pielHonda = l.c(VENADO_OSC, f.center, 0.8f, 0.75f), pelo = l.c(Color(0xFFD2A878), f.center, 0.9f, 0.75f),
            sombra = l.sombra(0.4f), estuco = estuco, estucoHondo = estucoHondo, roja = roja, textos = textos,
        )
    }

    /**
     * La tapa de tabla forrada de piel de venado, de frente y en su sistema: la piel con sus manchas y su pelo, la orilla que da
     * la vuelta a la tabla, sus dos cicatrices y la etiqueta de estuco con su filete rojo, el nombre, una raya y la cuenta.
     */
    private fun DrawScope.tapaPiel(t: TapaCodiceMeso, U: Float) {
        val pw = ANCHO_PAG * U; val ph = ALTO_TAPA * U
        drawRoundRect(Brush.horizontalGradient(listOf(t.pielIzq, t.pielDer), 0f, pw), Offset.Zero, Size(pw, ph), CornerRadius(3f * U))
        // La piel: la del lomo, más honda, baja por el medio; las manchas claras y hondas del curtido; el pelo, corto y peinado.
        drawRect(Brush.horizontalGradient(listOf(Color.Transparent, t.pielHonda.copy(alpha = 0.22f), Color.Transparent), pw * 0.25f, pw * 0.75f), Offset(pw * 0.25f, 0f), Size(pw * 0.5f, ph))
        for (k in 0 until 12) {
            val x = pw * azar(SEMILLA_PIEL, 60 + k); val y = ph * azar(SEMILLA_PIEL, 70 + k); val r = (6f + 13f * azar(SEMILLA_PIEL, 80 + k)) * U
            drawOval((if (k % 3 == 0) t.pelo else t.pielHonda).copy(alpha = if (k % 3 == 0) 0.3f else 0.2f), Offset(x - r, y - r * 0.6f), Size(2f * r, 1.2f * r))
        }
        val pelo = t.pielHonda.copy(alpha = 0.4f); val peloClaro = t.pelo.copy(alpha = 0.45f)
        for (k in 0 until 44) {
            val x = pw * azar(SEMILLA_PIEL, 100 + k); val y = ph * azar(SEMILLA_PIEL, 150 + k)
            drawLine(if (k % 3 == 0) peloClaro else pelo, Offset(x, y), Offset(x + 1.2f * U, y + 3.2f * U), 0.5f * U)
        }
        // Dos cicatrices de la piel, y la orilla que da la vuelta a la tabla: más honda, con su filo gastado más claro.
        drawLine(t.pielHonda.copy(alpha = 0.5f), Offset(pw * 0.2f, ph * 0.83f), Offset(pw * 0.31f, ph * 0.8f), 0.7f * U, StrokeCap.Round)
        drawLine(t.pielHonda.copy(alpha = 0.45f), Offset(pw * 0.7f, ph * 0.9f), Offset(pw * 0.76f, ph * 0.93f), 0.7f * U, StrokeCap.Round)
        drawRoundRect(t.pielHonda, Offset(1f * U, 1f * U), Size(pw - 2f * U, ph - 2f * U), CornerRadius(2.6f * U), style = Stroke(2f * U))
        drawRoundRect(t.pelo.copy(alpha = 0.35f), Offset(2.4f * U, 2.4f * U), Size(pw - 4.8f * U, ph - 4.8f * U), CornerRadius(2f * U), style = Stroke(0.6f * U))
        // La etiqueta.
        val et = Rect(7f * U, 19f * U, pw - 6f * U, 99f * U)
        drawRect(t.sombra, Offset(et.left + 1.2f * U, et.top + 1.8f * U), et.size)
        drawRect(Brush.linearGradient(listOf(t.estuco, t.estucoHondo), et.topLeft, et.bottomRight), et.topLeft, et.size)
        drawOval(t.pielHonda.copy(alpha = 0.22f), Offset(et.right - 10f * U, et.bottom - 4f * U), Size(8f * U, 3f * U))
        drawOval(t.pielHonda.copy(alpha = 0.16f), Offset(et.left + 1f * U, et.top + 1.2f * U), Size(5f * U, 2.4f * U))
        val fi = et.deflate(2.6f * U)
        drawRect(t.roja, fi.topLeft, fi.size, style = Stroke(1.1f * U))
        drawLine(t.roja, Offset(et.left + 18f * U, 56.5f * U), Offset(et.right - 18f * U, 56.5f * U), 0.9f * U, StrokeCap.Round)
        drawRect(t.pielHonda.copy(alpha = 0.5f), et.topLeft, et.size, style = Stroke(0.5f * U))
        for ((capa, r) in t.textos) drawText(capa, topLeft = Offset(r.center.x - capa.size.width / 2f, r.center.y - capa.size.height / 2f))
    }

    // ---------------------------------------------------------------- al abrirse

    /**
     * Al abrirse: el cordel se suelta y cae al petate con su cuenta; la tapa gira sobre su canto derecho hacia delante (encima de
     * la imagen de la libreta cerrada) y deja ver la primera página pintada.
     */
    fun DrawScope.abriendo(e: EstadoLibreta, s: SitioLibretaMeso, l: LuzLibretaMeso, a: Float) {
        val U = s.U
        val t = tapas[if (l.oscuro) 1 else 0] ?: return
        val f = frente(s)
        drawRect(l.c(ESTUCO_HONDO, f.center, 0.6f, 0.7f), f.topLeft, f.size)
        val pa = s.banco(s.tapaIzq + 0.6f, Z_TAPA + 1.5f); val pb = s.banco(s.tapaDer - 0.6f, Z_TAPA + 1.5f)
        val h = ALTO_PAG * U
        val tt = tintas(l, pa, pb, h, 0.85f, 0.75f)
        withTransform({ transform(matriz(pa, pb, h, s)) }) { pagina(tt, U, e.semilla * 7 + 91, mitad = false) }
        canto(s, l, cordel = false)
        // El cordel suelto, que cae al petate delante del bloque.
        val ini = s.banco(s.tapaDer + 0.4f, Z_TAPA, 34f)
        val fin = s.banco(s.tapaDer - 6f - 26f * a, 2.5f)
        val ctrl = s.banco(s.tapaDer + 8f, 2f, 12f * (1f - a))
        drawPath(Path().apply { moveTo(ini.x, ini.y); quadraticTo(ctrl.x, ctrl.y, fin.x, fin.y) }, l.c(HENEQUEN, ini, 0.9f, 0.8f), style = Stroke(1.5f * U, cap = StrokeCap.Round))
        jade(Offset(fin.x - 4f * U, fin.y - 4f * U), 4.6f * U, l, U)
        // La tapa, que gira hacia delante sobre su canto derecho.
        val th = Math.toRadians(86.0 * a).toFloat()
        val pie = s.banco(s.tapaDer - ANCHO_PAG * cos(th), Z_TAPA - ANCHO_PAG * sin(th))
        val bisagra = s.banco(s.tapaDer, Z_TAPA)
        val ht = ALTO_TAPA * U
        drawPath(quad(Offset(pie.x, pie.y - ht), Offset(bisagra.x, bisagra.y - ht), bisagra, pie), l.sombra(0.25f))
        withTransform({ transform(matriz(pie, bisagra, ht, s)) }) {
            tapaPiel(t, U)
            drawRect(l.sombra(0.22f * a), Offset.Zero, Size(ANCHO_PAG * U, ht))
        }
        drawLine(l.c(VENADO_OSC, pie, 0.5f, 0.5f), pie, Offset(pie.x, pie.y - ht), 2f * U)
    }
}

/** El nombre en dos renglones si es largo: por el espacio que deja los renglones más parejos, sin dejar «en» o «de» al final. */
internal fun partirNombreMeso(t: String): List<String> {
    if (t.length <= 11) return listOf(t)
    val espacios = t.indices.filter { t[it] == ' ' }
    if (espacios.isEmpty()) return listOf(t)
    val k = espacios.minBy { i ->
        val a = t.substring(0, i)
        maxOf(i, t.length - i - 1) + (if (a.substringAfterLast(' ').length <= 2) 4 else 0)
    }
    return listOf(t.substring(0, k), t.substring(k + 1))
}

/** La cuenta en renglones: el número solo, lo que cuenta y, si la hay, la fecha («desde el…»). */
internal fun partirCuentaMeso(t: String): List<String> {
    val partes = t.split(" · ", limit = 2)
    val primera = partes[0]
    val i = primera.indexOf(' ')
    val r = ArrayList<String>()
    if (i > 0 && primera.substring(0, i).all { it.isDigit() }) { r += primera.substring(0, i); r += primera.substring(i + 1) } else r += primera
    if (partes.size == 2) r += partes[1]
    return r
}

/** La tinta sobre [fondo] con al menos 4.6:1 de contraste: si no llega, se oscurece (o se aclara, en un fondo oscuro). */
internal fun legibleMeso(fondo: Color, tinta: Color): Color {
    val lf = fondo.luminance()
    val hacia = if (lf > 0.18f) Color(0xFF140A06) else Color(0xFFFFF4DC)
    var c = tinta
    for (i in 0 until 12) {
        val lc = c.luminance()
        if ((maxOf(lf, lc) + 0.05f) / (minOf(lf, lc) + 0.05f) >= 4.6f) return c
        c = mezcla(c, hacia, 0.2f)
    }
    return c
}
