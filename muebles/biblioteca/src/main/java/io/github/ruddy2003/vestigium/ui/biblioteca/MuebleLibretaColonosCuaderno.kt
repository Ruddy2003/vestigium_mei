package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.IntOffset
import io.github.ruddy2003.vestigium.ui.LetraExtra
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaColonos as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas
import kotlin.math.exp
import kotlin.math.sin

/**
 * El cuaderno del pueblo de Colonos: echado en el tablero del pupitre, con el pie de las hojas (las franjas de los papeles) y el lomo
 * de cuero a la vista. [detras] va en la imagen del rincón (la sombra, la tapa de atrás, las hojas, los recortes que asoman y la
 * última hoja escrita, que la tapa tapa); [tapa], en su imagen chica; [cerrar] pega la tapa en cada dibujo y, al abrirse, la estrecha
 * hacia el lomo.
 */
internal object CuadernoLibretaColonos {

    /** Los papeles de las hojas, en el orden en que se juntaron: gaceta, estraza, manila, papel azul y gaceta más vieja. */
    private val PAPELES = listOf(P.GACETA, P.ESTRAZA, P.MANILA, P.PAPEL_AZUL, mezcla(P.GACETA, P.MANILA, 0.45f))

    fun DrawScope.detras(e: EstadoLibreta, s: SitioLibretaColonos, l: LuzLibretaColonos) {
        sombra(s, l)
        recortes(e, s, l)
        hojas(e, s, l)
        lomo(s, l)
        ultimaHoja(e, s, l)
    }

    private fun suave(t: Float): Float { val c = t.coerceIn(0f, 1f); return c * c * (3f - 2f * c) }

    /**
     * La sombra del cuaderno en el tablero: de día, la luz de la ventana la echa a la derecha y un poco abajo; de noche, el quinqué
     * (arriba a la derecha) la echa a la izquierda y hacia delante. Blanda, con el color de la sombra, honda junto al cuaderno y
     * fundida al alejarse; se pinta con su alfa en cada punto (una imagen chica estirada): sin lados.
     */
    private fun DrawScope.sombra(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U
        val d = if (!l.oscuro) Offset(5f * U + 0.45f * s.g, 2f * U + 0.15f * s.g) else Offset(-4f * U - 0.5f * s.g, 2.5f * U + 0.3f * s.g)
        val caja = Rect(s.apoyoBI.x, s.apoyoAI.y + s.gv.y, s.apoyoBD.x + s.gv.x, s.apoyoBD.y)
        val r = Rect(caja.left + d.x, caja.top + d.y, caja.right + d.x, caja.bottom + d.y)
        val pen = (4f + 0.25f * s.g / U) * U
        val zona = Rect(minOf(caja.left, r.left) - pen * 2f, caja.top, maxOf(caja.right, r.right) + pen * 2f, s.topeFrente)
        // De noche, un azul hondo con color (no casi negro), y más leve: la madera del tablero se sigue leyendo.
        val color = if (l.oscuro) SOMBRA_NOCHE_TABLERO else P.SOMBRA
        val fuerza = 0.42f
        mapaLuzColonos(zona, 3f * U) { p ->
            val dx = maxOf(r.left - p.x, p.x - r.right, 0f); val dy = maxOf(r.top - p.y, p.y - r.bottom, 0f)
            val fuera = kotlin.math.sqrt(dx * dx + dy * dy)
            color.copy(alpha = fuerza * (1f - suave(fuera / (pen * 1.6f))))
        }
        // El contacto con el tablero y con el listón de tope, bajo el pie.
        drawLine(l.sombra(0.55f), s.apoyoBI + Offset(-1f * U, 0.6f * U), s.apoyoBD + Offset(1f * U, 0.6f * U), 1.6f * U)
    }

    /** Un punto del bloque: [a] de izquierda a derecha, [v] de arriba abajo y [t] de la tapa de atrás (0) a la de delante (1). */
    private fun bloque(s: SitioLibretaColonos, a: Float, v: Float, t: Float): Offset {
        val izq = s.apoyoAI + (s.apoyoBI - s.apoyoAI) * v
        val der = s.apoyoAD + (s.apoyoBD - s.apoyoAD) * v
        return izq + (der - izq) * a + s.gv * t
    }

    /**
     * Los recortes de gaceta metidos entre las hojas, que asoman por la cabeza (arriba de la tapa) y por el canto (a la derecha):
     * más cuantas más hojas. Papel de gaceta con sus rayas de imprenta; uno de manila.
     */
    private fun DrawScope.recortes(e: EstadoLibreta, s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U
        val n = (e.hojas / 30).coerceIn(0, 5)
        for (k in 0 until n) {
            val arriba = k % 2 == 0
            val t = 0.25f + 0.5f * azar(5780, k)
            val pos = if (arriba) 0.32f + 0.55f * azar(5781, k) else 0.2f + 0.6f * azar(5782, k)
            val ancho = (9f + 8f * azar(5783, k)) * U
            val sale = (4f + 5f * azar(5784, k)) * U
            val color = l.c(if (k == 3) P.MANILA else mezcla(P.GACETA, P.MANILA, 0.25f * azar(5785, k)), bloque(s, pos, 0.5f, t), 1.1f)
            if (arriba) {
                val b = bloque(s, pos, 0f, t)
                rotate(-6f + 12f * azar(5786, k), b) {
                    drawRect(l.sombra(if (l.oscuro) 0.4f else 0.22f), Offset(b.x + 1f * U, b.y - sale + 1f * U), Size(ancho, sale + 2f * U))
                    drawRect(color, Offset(b.x, b.y - sale), Size(ancho, sale + 2f * U))
                    for (q in 0..2) drawLine(mezcla(color, P.TINTA, 0.35f), Offset(b.x + 1.5f * U, b.y - sale + (1.6f + q * 1.5f) * U), Offset(b.x + ancho * (0.55f + 0.3f * azar(5787, q + k)), b.y - sale + (1.6f + q * 1.5f) * U), 0.4f * U)
                    drawLine(l.filo(b, 0.5f), Offset(b.x, b.y - sale + 0.3f * U), Offset(b.x + ancho, b.y - sale + 0.3f * U), 0.5f * U)
                }
            } else {
                val b = bloque(s, 1f, pos, t)
                rotate(-5f + 10f * azar(5788, k), b) {
                    val alto = ancho * 0.7f
                    drawRect(l.sombra(if (l.oscuro) 0.4f else 0.22f), Offset(b.x - 2f * U, b.y + 1f * U), Size(sale + 2f * U + s.gv.x, alto))
                    drawRect(color, Offset(b.x - 2f * U, b.y), Size(sale + 2f * U + s.gv.x, alto))
                    drawLine(mezcla(color, P.TINTA, 0.35f), Offset(b.x + s.gv.x, b.y + 2f * U), Offset(b.x + s.gv.x + sale - 1f * U, b.y + 2f * U), 0.4f * U)
                }
            }
        }
    }

    /**
     * El pie de las hojas: la tapa de atrás abajo (su canto de lona) y encima las hojas, en franjas de los papeles que hubo a mano,
     * cada pliego un poco corrido; mira hacia abajo, así que de día está en su sombra y de noche apenas le llega el quinqué.
     */
    private fun DrawScope.hojas(e: EstadoLibreta, s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U
        val tb = (1.6f * U / s.g).coerceAtMost(0.3f)
        fun cara(t0: Float, t1: Float, sal0: Float = 0f, sal1: Float = 0f) = Path().apply {
            val a = bloque(s, 0f, 1f, t0) + Offset(-sal0, 0f); val b = bloque(s, 1f, 1f, t0) + Offset(sal1, 0f)
            val c = bloque(s, 1f, 1f, t1) + Offset(sal1, 0f); val d = bloque(s, 0f, 1f, t1) + Offset(-sal0, 0f)
            moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
        }
        val medio = bloque(s, 0.5f, 1f, 0.5f)
        // La tapa de atrás: su canto de lona.
        drawPath(cara(0f, tb, 0.6f * U, 0.6f * U), l.c(mezcla(P.LONA, P.SOMBRA, 0.25f), medio, 0.75f, 0.45f, 0.4f))
        // Las franjas de las hojas.
        val n = ((s.g / U - 3.2f) / 1.5f).toInt().coerceIn(1, 16)
        for (k in 0 until n) {
            val t0 = tb + (1f - 2f * tb) * k / n; val t1 = tb + (1f - 2f * tb) * (k + 1) / n
            val papel = PAPELES[(azar(5790, k + e.hojas / 60) * PAPELES.size).toInt().coerceIn(0, PAPELES.size - 1)]
            val sal = (azar(5791, k) - 0.35f) * 2.4f * U
            val col = mezcla(l.c(papel, medio, 0.72f, 0.42f, 0.35f), P.SOMBRA, if (l.oscuro) 0f else 0.06f * (k % 2))
            drawPath(cara(t0, t1, sal.coerceAtLeast(0f), (-sal).coerceAtLeast(0f)), col)
            val y = bloque(s, 0f, 1f, t1)
            drawLine(mezcla(col, P.TINTA, 0.3f).copy(alpha = 0.45f), y, bloque(s, 1f, 1f, t1), 0.35f * U)
        }
        // Las orillas de las hojas, desparejas, donde sale la luz: un filo arriba de cada franja (más de día, por la ventana).
        drawLine(l.filo(bloque(s, 0f, 1f, 1f - tb), 0.4f), bloque(s, 0f, 1f, 1f - tb), bloque(s, 1f, 1f, 1f - tb), 0.5f * U)
        if (l.oscuro) {
            // De noche, la mitad derecha del pie recibe algo del quinqué por el lado.
            val a = bloque(s, 0.55f, 1f, tb); val b = bloque(s, 1f, 1f, 1f - tb)
            drawRect(Brush.horizontalGradient(listOf(Color.Transparent, P.QUINQUE.copy(alpha = 0.16f)), a.x, b.x), Offset(a.x, b.y), Size(b.x - a.x, a.y - b.y))
        }
    }

    /**
     * El lomo: la cara de cuero ladrillo que se ve a la izquierda entre las dos tapas, con las vueltas del cordel que cose el cuaderno
     * de costado; de día mira a la ventana (encendido); de noche, el filo frío de la luna.
     */
    private fun DrawScope.lomo(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U
        val a = bloque(s, 0f, 0f, 0f); val b = bloque(s, 0f, 1f, 0f); val c = bloque(s, 0f, 1f, 1f); val d = bloque(s, 0f, 0f, 1f)
        val cara = Path().apply { moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close() }
        val medio = bloque(s, 0f, 0.5f, 0.5f)
        drawPath(cara, Brush.verticalGradient(listOf(l.c(P.CUERO, a, 1.25f, 0.25f, 1f), l.c(P.CUERO, b, 1.15f, 0.2f, 1f)), d.y, b.y))
        drawLine(mezcla(l.c(P.CUERO, medio, 1.2f, 0.2f, 1f), P.SOL, if (l.oscuro) 0f else 0.25f), a + (d - a) * 0.5f, b + (c - b) * 0.5f, 0.6f * U)
        // Las vueltas del cordel por el lomo.
        val cord = l.c(P.CUERDA, medio, 1.2f, 0.2f, 1f)
        for (k in 0 until 5) {
            val v = 0.1f + 0.8f * k / 4f
            drawLine(cord, bloque(s, 0f, v + 0.01f, 0f), bloque(s, 0f, v, 1f), 1f * U, cap = StrokeCap.Round)
        }
        if (l.oscuro) drawLine(l.filoFrio(medio, 0.9f), a, b, 0.8f * U)
    }

    /**
     * La última hoja escrita, debajo de la tapa (se ve al abrirse): del papel que tocó, con la fecha arriba, los renglones a pulso
     * (de largo y margen desparejos, sin letras) en tinta azul negra y los agujeros del cosido a la izquierda.
     */
    private fun DrawScope.ultimaHoja(e: EstadoLibreta, s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U
        val t = 1f - (1.6f * U / s.g).coerceAtMost(0.3f)
        val ai = bloque(s, 0f, 0f, t); val ad = bloque(s, 1f, 0f, t); val bd = bloque(s, 1f, 1f, t); val bi = bloque(s, 0f, 1f, t)
        val forma = Path().apply { moveTo(ai.x, ai.y); lineTo(ad.x, ad.y); lineTo(bd.x, bd.y); lineTo(bi.x, bi.y); close() }
        val papel = PAPELES[(e.hojas.coerceAtLeast(0)) % 4]
        val caja = Rect(bi.x, ai.y, bd.x, bd.y)
        clipPath(forma) {
            mapaLuzColonos(caja, 4f * U) { p -> l.c(papel, p, 1.1f) }
            val tinta = mezcla(l.c(P.TINTA_PLUMA, caja.center, 1.1f), l.c(papel, caja.center, 1.1f), 0.12f)
            val x0 = caja.left + s.cuero + 6f * U
            // La fecha: un trazo corto y su raya.
            linea(Offset(x0 + 2f * U, caja.top + 9f * U), 26f * U, tinta, U, 0)
            drawLine(tinta.copy(alpha = 0.6f), Offset(x0, caja.top + 12.5f * U), Offset(x0 + 34f * U, caja.top + 12.8f * U), 0.5f * U)
            var y = caja.top + 21f * U; var k = 1
            while (y < caja.bottom - 6f * U) {
                val margen = (azar(5800, k) * 3f) * U
                val corta = k % 4 == 0
                val largo = (caja.right - 7f * U - x0 - margen) * (if (corta) 0.35f + 0.3f * azar(5801, k) else 0.86f + 0.14f * azar(5802, k))
                linea(Offset(x0 + margen, y), largo, tinta, U, k)
                y += (8.2f + 1.2f * azar(5803, k)) * U; k++
            }
        }
        // Los agujeros del cosido y el cordel por encima, a la izquierda.
        val cord = l.c(P.CUERDA, caja.centerLeft, 1.1f)
        for (q in 0 until 5) {
            val p = bloque(s, 0f, 0.1f + 0.8f * q / 4f, t) + Offset(s.cuero * 0.36f, 0f)
            drawCircle(l.sombra(0.6f), 0.9f * U, p)
            if (q < 4) drawLine(cord, p, bloque(s, 0f, 0.1f + 0.8f * (q + 1) / 4f, t) + Offset(s.cuero * 0.36f, 0f), 0.9f * U)
        }
    }

    /** Un renglón a pulso: palabras de trazo ondulado, de largo desparejo, que suben y bajan apenas (no son letras). */
    private fun DrawScope.linea(o: Offset, largo: Float, tinta: Color, U: Float, k: Int) {
        var x = o.x
        var q = 0
        val fin = o.x + largo
        while (x < fin - 3f * U) {
            val palabra = ((5f + 13f * azar(5810 + k, q)) * U).coerceAtMost(fin - x)
            val p = Path().apply {
                moveTo(x, o.y)
                var xx = x
                var i = 0
                while (xx < x + palabra) {
                    val paso = (1.4f + 0.8f * azar(5820 + k, q * 17 + i)) * U
                    val alto = (if (azar(5830 + k, q * 13 + i) > 0.82f) 3.2f else 1.6f) * U
                    quadraticTo(xx + paso * 0.5f, o.y - alto, xx + paso, o.y + 0.3f * U * sin(i.toFloat()))
                    xx += paso; i++
                }
            }
            drawPath(p, tinta, style = Stroke(0.55f * U, cap = StrokeCap.Round))
            x += palabra + (2.2f + 1.8f * azar(5840 + k, q)) * U
            q++
        }
    }

    // ---------------------------------------------------------------- la tapa de delante (en su imagen)

    /**
     * La tapa de delante, desplazada por [d] (el origen de su imagen): la lona azul marino con su trama y su gastado, el canto de la
     * tapa en el pie, el cuero ladrillo del lomo con el cosido de cordel, las cantoneras de lata y la etiqueta de gaceta. De día, la
     * luz de la ventana por la izquierda; de noche, la mitad derecha encendida por el quinqué y el filo frío de la luna a la izquierda.
     */
    fun DrawScope.tapa(e: EstadoLibreta, s: SitioLibretaColonos, l: LuzLibretaColonos, medidor: TextMeasurer, d: Offset) = translate(d.x, d.y) {
        lona(s, l)
        cueroLomo(s, l)
        cantoneras(s, l)
        etiqueta(e, s, l, medidor)
    }

    private fun formaTapa(s: SitioLibretaColonos): Path = Path().apply {
        moveTo(s.tapaAI.x, s.tapaAI.y); lineTo(s.tapaAD.x, s.tapaAD.y); lineTo(s.tapaBD.x, s.tapaBD.y); lineTo(s.tapaBI.x, s.tapaBI.y); close()
    }

    /** La lona de la tapa con la luz de cada punto, la trama, el gastado de las orillas y un cerco; el canto de la tapa en el pie. */
    private fun DrawScope.lona(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U; val T = s.tapa
        // El canto de la tapa (el cartón forrado), abajo: mira hacia delante.
        val g1 = s.tapaBI - s.gv * (1.6f * U / s.g).coerceAtMost(0.3f)
        val g2 = s.tapaBD - s.gv * (1.6f * U / s.g).coerceAtMost(0.3f)
        drawPath(Path().apply { moveTo(s.tapaBI.x, s.tapaBI.y); lineTo(s.tapaBD.x, s.tapaBD.y); lineTo(g2.x, g2.y); lineTo(g1.x, g1.y); close() },
            l.c(mezcla(P.LONA, P.SOMBRA, 0.15f), T.bottomCenter, 0.8f, 0.5f, 0.4f))
        val forma = formaTapa(s)
        clipPath(forma) {
            mapaLuzColonos(T, 3f * U) { p -> colorLona(s, l, p) }
            // La trama de la lona: hilos finos de un lado y del otro.
            val hilo = (if (l.oscuro) P.AIRE else P.SOMBRA).copy(alpha = if (l.oscuro) 0.08f else 0.06f)
            val luzHilo = (if (l.oscuro) P.QUINQUE else P.SOL).copy(alpha = if (l.oscuro) 0.03f else 0.045f)
            var x = T.left; while (x < T.right) { drawLine(hilo, Offset(x, T.top), Offset(x, T.bottom), 0.3f * U); x += 1.6f * U }
            var y = T.top + 0.8f * U; while (y < T.bottom) { drawLine(luzHilo, Offset(T.left, y), Offset(T.right, y), 0.3f * U); y += 1.6f * U }
            // El gastado: la lona rozada en las orillas de abajo y de la derecha (asoma el hilo claro) y un cerco viejo.
            val roce = mezcla(colorLona(s, l, T.bottomCenter), P.CAL, if (l.oscuro) 0.12f else 0.28f)
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, roce), T.bottom - 6f * U, T.bottom), Offset(T.left, T.bottom - 6f * U), Size(T.width, 6f * U))
            drawRect(Brush.horizontalGradient(listOf(Color.Transparent, roce.copy(alpha = 0.7f)), T.right - 5f * U, T.right), Offset(T.right - 5f * U, T.top), Size(5f * U, T.height))
            val cerco = Offset(T.left + T.width * 0.78f, T.bottom - T.height * 0.2f)
            drawCircle(mezcla(colorLona(s, l, cerco), P.TINTA, 0.35f).copy(alpha = 0.35f), 9f * U, cerco, style = Stroke(0.8f * U))
        }
        // El filo de arriba (mira atrás y arriba) y el de la izquierda.
        drawLine(l.filo(s.tapaAI, 0.5f), s.tapaAI, s.tapaAD, 0.7f * U)
        drawLine(mezcla(colorLona(s, l, T.bottomCenter), P.SOMBRA, 0.4f), s.tapaBI, s.tapaBD, 0.6f * U)
    }

    /** El color de la lona en [p]: de día con la luz de la ventana; de noche, el quinqué por la derecha (la tapa mira arriba). */
    private fun colorLona(s: SitioLibretaColonos, l: LuzLibretaColonos, p: Offset): Color {
        if (!l.oscuro) return l.c(P.LONA, p, 1.15f)
        // De noche la lona sigue azul: bajo el quinqué se aclara hacia un azul tibio, sin volverse parda; el flanco derecho, el más
        // cercano a la llama, recibe además su calor, que se pierde hacia el lomo.
        val kc = s.calido(p) * 1.05f
        var r = mezcla(hondoColonos(P.LONA), LONA_QUINQUE, kc.coerceIn(0f, 1f))
        val flanco = ((p.x - s.tapa.left) / s.tapa.width).coerceIn(0f, 1f)
        r = mezcla(r, LONA_LLAMA, (0.85f * flanco * kotlin.math.sqrt(flanco) * kc).coerceIn(0f, 0.62f))
        return mezcla(r, frioColonos(P.LONA), (s.luna(p, 0.25f) * (1f - 0.7f * kc)).coerceIn(0f, 1f))
    }

    /** La lona bajo el quinqué: un azul más claro, tibio; y donde la llama le da de cerca, el azul encendido hacia el ocre. */
    private val LONA_QUINQUE = mezcla(Color(0xFF55678C), P.QUINQUE, 0.16f)
    private val LONA_LLAMA = mezcla(Color(0xFF6B7088), P.QUINQUE, 0.5f)
    /** La sombra del cuaderno en el tablero, de noche: azul hondo con color. */
    private val SOMBRA_NOCHE_TABLERO = Color(0xFF1A1C36)

    /**
     * El cuero ladrillo del lomo, que dobla sobre la tapa: su orilla cortada (un poco levantada, con su sombra en la lona) y el cosido
     * de costado: cinco agujeros con el cordel que va de uno a otro y da la vuelta por el lomo.
     */
    private fun DrawScope.cueroLomo(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U; val T = s.tapa
        val c = s.cuero
        val forma = Path().apply {
            moveTo(s.tapaAI.x - 0.5f * U, s.tapaAI.y - 0.5f * U); lineTo(s.tapaAI.x + c, s.tapaAI.y - 0.5f * U)
            lineTo(s.tapaBI.x + c, s.tapaBI.y + 0.5f * U); lineTo(s.tapaBI.x - 0.5f * U, s.tapaBI.y + 0.5f * U); close()
        }
        // La sombra de la orilla del cuero en la lona (de día a la derecha).
        drawLine(l.sombra(if (l.oscuro) 0.5f else 0.35f), Offset(s.tapaAI.x + c + 1f * U, s.tapaAI.y), Offset(s.tapaBI.x + c + 1f * U, s.tapaBI.y), 1.6f * U)
        val arriba = Offset(s.tapaAI.x + c / 2f, s.tapaAI.y); val abajo = Offset(s.tapaBI.x + c / 2f, s.tapaBI.y)
        drawPath(forma, Brush.verticalGradient(listOf(l.c(P.CUERO, arriba, 1.2f, 0.8f, 0.6f), l.c(P.CUERO, abajo, 1.1f, 0.8f, 0.6f)), T.top, T.bottom))
        clipPath(forma) { pinceladas(T, if (l.oscuro) P.AIRE else mezcla(P.CUERO, Color.Black, 0.3f), 5860, 10, U * 0.8f, 0.22f) }
        // La orilla cortada: un filo claro.
        drawLine(mezcla(l.c(P.CUERO, arriba, 1.3f, 1f), P.SOL, if (l.oscuro) 0.05f else 0.3f), Offset(s.tapaAI.x + c - 0.4f * U, s.tapaAI.y), Offset(s.tapaBI.x + c - 0.4f * U, s.tapaBI.y), 0.6f * U)
        if (l.oscuro) drawLine(l.filoFrio(s.tapaAI, 0.8f), s.tapaAI + Offset(0.2f * U, 0f), s.tapaBI + Offset(0.2f * U, 0f), 0.7f * U)
        // El cosido.
        val cord = l.c(mezcla(P.CUERDA, P.TABLON, 0.15f), Offset(s.tapaAI.x + c / 2f, T.center.y), 1.05f, 0.9f)
        val sombraCord = l.sombra(if (l.oscuro) 0.5f else 0.35f)
        var antes: Offset? = null
        for (q in 0 until 5) {
            val v = 0.1f + 0.8f * q / 4f
            val y = s.tapaAI.y + (s.tapaBI.y - s.tapaAI.y) * v
            val p = Offset(s.tapaIzq(y) + c * 0.36f, y)
            val borde = Offset(s.tapaIzq(y) - 0.5f * U, y + 0.6f * U)
            drawLine(sombraCord, p + Offset(0.5f * U, 0.8f * U), borde + Offset(0.5f * U, 0.8f * U), 1.1f * U)
            drawLine(cord, p, borde, 0.85f * U, cap = StrokeCap.Round)
            antes?.let {
                drawLine(sombraCord, it + Offset(0.6f * U, 0.6f * U), p + Offset(0.6f * U, 0.6f * U), 1.1f * U)
                drawLine(cord, it, p, 0.85f * U, cap = StrokeCap.Round)
            }
            drawCircle(mezcla(cord, P.TINTA, 0.5f), 0.7f * U, p)
            antes = p
        }
    }

    /** Las cantoneras de lata cortada de una conserva, en las esquinas de la derecha: dobladas sobre la tapa, con sus clavitos. */
    private fun DrawScope.cantoneras(s: SitioLibretaColonos, l: LuzLibretaColonos) {
        val U = s.U
        val lado = 12f * U
        for ((k, e) in listOf(s.tapaAD, s.tapaBD).withIndex()) {
            val sy = if (k == 0) 1f else -1f
            val p = Path().apply { moveTo(e.x + 0.6f * U, e.y - sy * 0.6f * U); lineTo(e.x - lado, e.y - sy * 0.6f * U); lineTo(e.x + 0.6f * U, e.y + sy * lado); close() }
            drawPath(Path().apply { addPath(p, if (l.oscuro) Offset(-0.8f * U, 1f * U) else Offset(0.8f * U, 1f * U)) }, l.sombra(if (l.oscuro) 0.5f else 0.35f))
            val lata = l.c(P.LATA, e, 1.15f, 1.1f, 0.2f)
            drawPath(p, Brush.linearGradient(listOf(mezcla(lata, P.LATA_LUZ, 0.4f), lata, mezcla(lata, P.OXIDO, 0.3f)), Offset(e.x - lado, e.y), Offset(e.x, e.y + sy * lado)))
            drawLine(mezcla(lata, P.SOMBRA, 0.4f), Offset(e.x - lado + 1f * U, e.y - sy * 0.6f * U), Offset(e.x + 0.6f * U, e.y + sy * (lado - 1f * U)), 0.5f * U)
            for (q in 0..1) {
                val c = Offset(e.x - lado * (0.35f + 0.3f * q) + 1f * U, e.y + sy * lado * (0.1f + 0.3f * (1 - q)) + sy * 1f * U)
                drawCircle(l.c(P.HIERRO, c, 1f), 0.65f * U, c)
            }
            drawLine((if (l.oscuro) P.QUINQUE else P.SOL).copy(alpha = if (l.oscuro) 0.6f * s.calido(e) else 0.6f), Offset(e.x - lado + 2f * U, e.y - sy * 0.2f * U), Offset(e.x, e.y - sy * 0.2f * U), 0.5f * U)
        }
    }

    /**
     * La etiqueta de papel de gaceta pegada en la tapa (la de la tapa del libro del día), con su doble filete: el nombre y, bajo una
     * raya, la cuenta. De noche, el papel recibe el quinqué de lleno: es lo más claro del cuadro después de la llama.
     */
    private fun DrawScope.etiqueta(e: EstadoLibreta, s: SitioLibretaColonos, l: LuzLibretaColonos, medidor: TextMeasurer) {
        val U = s.U; val E = s.etiqueta
        val base = mezcla(P.GACETA, P.MANILA, 0.12f)
        fun papel(p: Offset): Color = if (!l.oscuro) mezcla(l.c(base, p, 1.2f), P.SOL, 0.12f) else l.noche(base, maxOf(s.calido(p) * 1.4f, 0.82f), 0.05f)
        val tinta = if (!l.oscuro) P.TINTA else l.noche(P.TINTA, 0.9f, 0f)
        drawRect(l.sombra(if (l.oscuro) 0.5f else 0.32f), E.topLeft + if (l.oscuro) Offset(-1.2f * U, 1.4f * U) else Offset(1.4f * U, 1.4f * U), E.size)
        drawRect(Brush.horizontalGradient(listOf(papel(E.centerLeft), papel(E.center), papel(E.centerRight)), E.left, E.right), E.topLeft, E.size)
        pinceladas(E, P.ESTRAZA, 5870, 6, U * 0.8f, 0.12f)
        // Una esquina despegada (abajo a la izquierda) y el filo de arriba.
        drawPath(Path().apply { moveTo(E.left, E.bottom - 6f * U); lineTo(E.left + 6f * U, E.bottom); lineTo(E.left, E.bottom); close() }, colorLona(s, l, E.bottomLeft))
        drawPath(Path().apply { moveTo(E.left, E.bottom - 6f * U); lineTo(E.left + 6f * U, E.bottom); lineTo(E.left + 4.2f * U, E.bottom - 4.2f * U); close() }, mezcla(papel(E.bottomLeft), P.ESTRAZA, 0.35f))
        drawLine(l.filo(E.topLeft, 0.6f), Offset(E.left, E.top + 0.3f * U), Offset(E.right, E.top + 0.3f * U), 0.6f * U)
        // El doble filete.
        drawRect(tinta.copy(alpha = 0.62f), E.deflate(3f * U).topLeft, E.deflate(3f * U).size, style = Stroke(0.9f * U))
        drawRect(tinta.copy(alpha = 0.42f), E.deflate(4.8f * U).topLeft, E.deflate(4.8f * U).size, style = Stroke(0.45f * U))
        // El nombre, la raya y la cuenta.
        val x0 = E.left + 7f * U; val x1 = E.right - 7f * U
        val alto = E.height
        texto(medidor, e.nombre, Rect(x0, E.top + 6f * U, x1, E.top + alto * 0.5f), tinta, 16f)
        val ry = E.top + alto * 0.54f
        drawLine(tinta.copy(alpha = 0.5f), Offset(E.center.x - E.width * 0.22f, ry), Offset(E.center.x + E.width * 0.22f, ry), 0.6f * U)
        val i = e.cuenta.indexOf(" · ")
        if (i > 0) {
            texto(medidor, e.cuenta.substring(0, i), Rect(x0, ry + 1f * U, x1, ry + alto * 0.2f), tinta, 11f)
            texto(medidor, e.cuenta.substring(i + 3), Rect(x0, ry + alto * 0.18f, x1, E.bottom - 5.5f * U), tinta.copy(alpha = 0.88f), 10f)
        } else texto(medidor, e.cuenta, Rect(x0, ry + 1f * U, x1, E.bottom - 5.5f * U), tinta, 11f)
    }

    /** Un texto de la etiqueta en la letra de las etiquetas del almacén, achicado si no cabe y centrado en [r]. */
    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, r: Rect, color: Color, tam: Float) {
        val capa = capaEn(medidor, texto, r, LetraExtra.fell, color, tam, minimo = 7f) ?: return
        drawText(capa, topLeft = Offset(r.center.x - capa.size.width / 2f, r.center.y - capa.size.height / 2f))
    }

    // ---------------------------------------------------------------- en cada dibujo: la tapa pegada y al abrir

    /**
     * Pega la imagen de la tapa en su píxel. Al abrirse, la tapa gira sobre el lomo: se estrecha hacia él, cada vez más en sombra, y
     * deja ver la última hoja escrita (ya pintada debajo, en la imagen del rincón), con la sombra blanda de la tapa que se levanta.
     */
    fun DrawScope.cerrar(img: ImageBitmap, origen: IntOffset, e: EstadoLibreta, s: SitioLibretaColonos, l: LuzLibretaColonos, ab: Float) {
        val U = s.U; val T = s.tapa
        val o = Offset(origen.x.toFloat(), origen.y.toFloat())
        if (ab <= 0.01f) { drawImage(img, o); return }
        val sx = 1f - ab
        val borde = T.left + T.width * sx
        val ancho = (22f * U * (1f - 0.5f * ab)).coerceAtLeast(4f * U)
        drawRect(Brush.horizontalGradient(listOf(l.sombra(0.42f * (1f - exp(-3f * ab))), Color.Transparent), borde, borde + ancho), Offset(borde, T.top), Size(ancho, T.height))
        if (sx > 0.02f) {
            scale(sx, 1f, Offset(T.left, T.center.y)) {
                drawImage(img, o)
                drawPath(formaTapa(s), l.sombra(0.5f * ab))
            }
        }
    }
}
