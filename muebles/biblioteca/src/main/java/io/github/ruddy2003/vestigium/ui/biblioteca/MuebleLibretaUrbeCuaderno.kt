package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import io.github.ruddy2003.vestigium.ui.LetraExtra
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaUrbe as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas
import kotlin.math.abs

/**
 * El cuaderno de boletos de Urbe: de pie en la repisa, con la cabeza y el canto de las hojas a la vista (la cámara está arriba a
 * la derecha), los boletos metidos entre las hojas, la tapa de cartulina azul de Prusia con su lomo de tela, la etiqueta de colegio
 * escrita a mano y el elástico rojo. [detras] va en la imagen del rincón; [tapa], en su imagen chica; [cerrar] pega la tapa y pone
 * el elástico en cada dibujo (y, al abrirse, la hoja de dentro).
 */
internal object CuadernoLibretaUrbe {

    // ---------------------------------------------------------------- lo de detrás de la tapa

    fun DrawScope.detras(e: EstadoLibreta, s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        sombras(s, l)
        trasera(s, l)
        canto(e, s, l)
        cabeza(e, s, l)
        asomados(e, s, l)
    }

    /** El contorno del cuaderno entero (la tapa de delante, la cabeza y el canto), para su sombra de día. */
    private fun silueta(s: SitioLibretaUrbe, d: Offset): Path {
        val T = s.tapa; val v = s.v
        return Path().apply {
            moveTo(T.left + d.x, T.top + d.y); lineTo(T.left + v.x + d.x, T.top + v.y + d.y); lineTo(T.right + v.x + d.x, T.top + v.y + d.y)
            lineTo(T.right + v.x + d.x, T.bottom + v.y + d.y); lineTo(T.right + d.x, T.bottom + d.y); lineTo(T.left + d.x, T.bottom + d.y); close()
        }
    }

    /**
     * Las sombras del cuaderno. De día, el sol de arriba a la izquierda la echa en el muro a la derecha y abajo (violeta parda, con
     * su penumbra) y en la cara de la repisa. De noche, el farol la echa más larga a la derecha en el muro; la luz del bar, corta, a
     * la izquierda en la repisa. Y siempre el contacto con el mármol.
     */
    private fun DrawScope.sombras(s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        val U = s.U; val T = s.tapa; val v = s.v
        val muro = Rect(0f, 0f, s.w, s.repisaFondo)
        val cara = Rect(0f, s.repisaFondo, s.w, s.repisaFrente)
        if (!l.oscuro) {
            val d = Offset(7f * U + 0.25f * s.g, 5f * U)
            clipRect(muro.left, muro.top, muro.right, muro.bottom) {
                drawPath(silueta(s, d + Offset(2.2f * U, 1.6f * U)), l.sombra(0.14f))
                drawPath(silueta(s, d), l.sombra(0.32f))
            }
            clipRect(cara.left, cara.top, cara.right, cara.bottom) {
                drawPath(Path().apply {
                    moveTo(T.left + 4f * U, T.bottom); lineTo(T.right + 14f * U, T.bottom); lineTo(T.right + v.x + 22f * U, s.repisaFondo)
                    lineTo(T.left + v.x + 8f * U, s.repisaFondo); close()
                }, l.sombra(0.3f))
            }
        } else {
            // La del farol: llega rasante y la bombilla no es un punto, así que la sombra es blanda, vino violeta, más honda junto
            // al cuaderno y fundida al alejarse, con la penumbra que se abre a lo lejos; dobla del muro a la cara de la repisa. La del
            // bar, a la izquierda en la repisa: corta y tenue. Se pinta con su alfa en cada punto (una imagen chica estirada): sin
            // lados.
            val xr = T.right + v.x
            val largo = 24f * U + 0.9f * s.g
            val tope = T.top + v.y + 3f * U
            val zona = Rect(T.left - 16f * U, tope - 18f * U, minOf(xr + 2.3f * largo, s.w), cara.bottom)
            mapaLuzUrbe(zona, 4f * U) { p -> SOMBRA_VINO.copy(alpha = sombraNoche(s, p, xr, largo, tope)) }
        }
        // El contacto con el mármol, bajo la tapa y bajo el canto.
        drawRect(l.sombra(0.5f), Offset(T.left - 1f * U, T.bottom - 0.6f * U), Size(T.width + 2f * U, 1.8f * U))
        drawLine(l.sombra(0.45f), Offset(T.right, T.bottom + 0.4f * U), Offset(T.right + v.x, T.bottom + v.y + 0.4f * U), 1.6f * U)
    }

    /** El vino violeta de la sombra del cuaderno de noche: la del muro de la calle sin la luz del farol. */
    private val SOMBRA_VINO = Color(0xFF2C1428)

    /**
     * Cuánta sombra del cuaderno hay de noche en [p] (de 0 a 1, el alfa de [SOMBRA_VINO]). En el muro: a la derecha del canto de la
     * tapa de atrás ([xr]), honda al principio y fundida en campana a lo largo de [largo]; su borde de arriba sale de la cabeza
     * ([tope]), sube apenas y se ablanda al alejarse. En la cara de la repisa sigue igual desde el pie del canto (que se va hacia
     * atrás), y no pasa delante del cuaderno. A la izquierda, en la repisa, la del bar: corta y tenue.
     */
    private fun sombraNoche(s: SitioLibretaUrbe, p: Offset, xr: Float, largo: Float, tope: Float): Float {
        val U = s.U; val T = s.tapa; val v = s.v
        fun suave(t: Float): Float { val c = t.coerceIn(0f, 1f); return c * c * (3f - 2f * c) }
        if (p.y < s.repisaFondo) {
            if (p.x < T.left + v.x) return 0f
            val dx = ((p.x - xr) / largo).coerceAtLeast(0f)
            val borde = tope - 3f * U * dx
            val penumbra = (4f + 14f * dx) * U
            return 0.68f * kotlin.math.exp(-dx * dx) * suave((p.y - borde) / penumbra + 0.5f)
        }
        // En la repisa: el pie del canto va de la esquina de delante (T.right, T.bottom) a la de atrás, arriba a la derecha.
        val atras = ((T.bottom - p.y) / (-v.y).coerceAtLeast(0.5f * U)).coerceIn(0f, 1f)
        val borde = T.right + v.x * atras
        val delante = suave((T.bottom + 1.5f * U - p.y) / (3f * U))
        val dx = ((p.x - borde) / (0.85f * largo)).coerceAtLeast(0f)
        val farol = if (p.x >= T.left) 0.62f * kotlin.math.exp(-dx * dx) else 0f
        val bar = 0.2f * kotlin.math.exp(-((T.left - p.x) / (7f * U)).let { if (it < 0f) 0f else it * it })
        return maxOf(farol, if (p.x < T.left) bar else 0f) * delante
    }

    /** La tapa de atrás: se ve su canto arriba (detrás de la cabeza) y a la derecha (detrás del canto de las hojas). */
    private fun DrawScope.trasera(s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        val U = s.U; val T = s.tapa; val v = s.v
        val r = Rect(T.left + v.x, T.top + v.y, T.right + v.x, T.bottom + v.y)
        val base = mezcla(P.PRUSIA, P.TELA, 0.45f)
        fun color(p: Offset): Color = if (!l.oscuro) l.c(base, p, 8f) else azulNoche(base, luzTapa(s, p) * 0.7f)
        drawRect(Brush.verticalGradient(listOf(color(Offset(r.right, r.top)), color(Offset(r.right, r.bottom))), r.top, r.bottom), r.topLeft, r.size)
        // El canto de la cartulina de atrás, que mira a la derecha (de noche, a la luz del bar).
        val canto = if (l.oscuro) l.noche(base, 0f, s.frio(Offset(r.right, r.center.y), 12f, true)) else mezcla(base, P.SOMBRA, 0.2f)
        drawRect(canto, Offset(r.right - 1.2f * U, r.top), Size(1.2f * U, r.height))
        drawLine(l.filo(Offset(r.left, r.top), 0.5f, 6f), Offset(r.left + s.lomo, r.top + 0.3f * U), Offset(r.right, r.top + 0.3f * U), 0.6f * U)
    }

    /** El color del canto de las hojas (mira a la derecha): de día, en su sombra; de noche, con la luz blanca del bar de lleno. */
    private fun colorCanto(s: SitioLibretaUrbe, l: LuzLibretaUrbe, base: Color, p: Offset): Color =
        if (!l.oscuro) mezcla(l.c(base, p, 10f), P.SOMBRA, 0.18f)
        else l.noche(base, s.calido(p) * 0.3f, s.frio(p, 16f, true))

    /**
     * El canto de las hojas, a la derecha de la tapa: las hojas, en rayas que se van hacia atrás, y los boletos metidos entre ellas,
     * que lo rayan de color (más cuantas más hojas).
     */
    private fun DrawScope.canto(e: EstadoLibreta, s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        val U = s.U; val T = s.tapa; val v = s.v
        val x0 = T.right - 1.6f * U; val y0 = T.top + 1.6f * U; val y1 = T.bottom - 1.4f * U
        val cara = Path().apply { moveTo(x0, y0); lineTo(x0 + v.x, y0 + v.y); lineTo(x0 + v.x, y1 + v.y); lineTo(x0, y1); close() }
        val medio = Offset(x0 + v.x / 2f, (y0 + y1) / 2f)
        drawPath(cara, Brush.verticalGradient(listOf(colorCanto(s, l, P.PAPEL, Offset(medio.x, y0)), colorCanto(s, l, P.PAPEL_CANTO, medio),
            colorCanto(s, l, mezcla(P.PAPEL_CANTO, P.TRAVERTINO_OSC, 0.4f), Offset(medio.x, y1))), y0 + v.y, y1))
        clipPath(cara) {
            // Las hojas: rayas finas, cada vez más juntas hacia atrás.
            val raya = colorCanto(s, l, P.TRAVERTINO_OSC, medio).copy(alpha = 0.45f)
            val n = (s.g / (1.3f * U)).toInt().coerceAtLeast(2)
            for (k in 1 until n) {
                val t = k / n.toFloat()
                val x = x0 + v.x * t; val y = v.y * t
                drawLine(raya, Offset(x, y0 + y), Offset(x, y1 + y), 0.45f * U)
            }
            // Los boletos entre las hojas: su canto de color, de distinto largo y altura.
            val boletos = (e.hojas / 12).coerceAtMost(11)
            for (j in 0 until boletos) {
                val t = 0.08f + 0.86f * ((j * 0.618f + 0.21f) % 1f)
                val alto = (26f + 18f * azar(4210, j)) * U
                val ya = y0 + 6f * U + (y1 - y0 - alto - 12f * U) * azar(4211, j)
                val c = colorCanto(s, l, P.BOLETOS[(j + 2) % P.BOLETOS.size], medio)
                drawLine(c, Offset(x0 + v.x * t, ya + v.y * t), Offset(x0 + v.x * t, ya + alto + v.y * t), 1.1f * U)
            }
        }
        // El borde de delante del canto, contra la tapa, más hondo.
        drawLine(colorCanto(s, l, P.TRAVERTINO_OSC, medio).copy(alpha = 0.7f), Offset(x0 + 0.3f * U, y0), Offset(x0 + 0.3f * U, y1), 0.7f * U)
    }

    /** La cabeza de las hojas (arriba, entre las dos tapas), con su luz, y el lomo de tela que la cierra a la izquierda. */
    private fun DrawScope.cabeza(e: EstadoLibreta, s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        val U = s.U; val T = s.tapa; val v = s.v
        val y = T.top + 1.6f * U
        val a = T.left + s.lomo * 0.4f; val b = T.right - 1.6f * U
        val cara = Path().apply { moveTo(a, y); lineTo(b, y); lineTo(b + v.x, y + v.y); lineTo(a + v.x, y + v.y); close() }
        val colores = List(5) { k ->
            val p = Offset(a + (b - a) * k / 4f, y + v.y / 2f)
            if (!l.oscuro) l.c(mezcla(P.PAPEL, P.SOL, 0.12f), p, 9f) else l.noche(P.PAPEL, s.calido(p) * 0.95f, s.frio(p, 12f) * 0.6f)
        }
        drawPath(cara, Brush.horizontalGradient(colores, a, b + v.x))
        clipPath(cara) {
            val raya = (if (l.oscuro) l.noche(P.TRAVERTINO_OSC, s.calido(T.topLeft) * 0.8f, 0f) else l.c(P.TRAVERTINO_OSC, T.topLeft, 9f)).copy(alpha = 0.35f)
            val n = (s.g / (1.5f * U)).toInt().coerceAtLeast(2)
            for (k in 1 until n) {
                val t = k / n.toFloat()
                drawLine(raya, Offset(a + v.x * t, y + v.y * t), Offset(b + v.x * t, y + v.y * t), 0.4f * U)
            }
        }
        // El lomo de tela, redondo, que une las dos tapas por la izquierda.
        val lomo = Path().apply {
            moveTo(T.left, T.top); cubicTo(T.left - 0.2f * s.g, T.top + v.y * 0.1f, T.left - 0.18f * s.g + v.x * 0.6f, T.top + v.y, T.left + v.x, T.top + v.y)
            lineTo(T.left + v.x + s.lomo * 0.5f, T.top + v.y); lineTo(T.left + s.lomo * 0.5f, T.top); close()
        }
        drawPath(lomo, if (l.oscuro) azulNoche(mezcla(P.TELA, P.PRUSIA_LUZ, 0.3f), luzTapa(s, T.topLeft + Offset(0f, 10f * s.U)) * 1.1f) else l.c(mezcla(P.TELA, P.PRUSIA_LUZ, 0.45f), T.topLeft, 10f))
        drawPath(lomo, l.filo(T.topLeft, 0.5f, 10f), style = Stroke(0.6f * U))
    }

    /**
     * Los boletos que asoman por la cabeza (ninguno sin hojas; uno más cada 12 hojas, hasta 8) y los que salen por el canto (uno
     * cada 40 hojas, hasta 3), de atrás adelante.
     */
    private fun DrawScope.asomados(e: EstadoLibreta, s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        val U = s.U; val T = s.tapa; val v = s.v
        val n = if (e.hojas <= 0) 0 else (1 + e.hojas / 12).coerceAtMost(8)
        val orden = (0 until n).sortedByDescending { profundo(it) }
        for (j in orden) {
            val t = profundo(j)
            val ancho = (12f + 4f * azar(4221, j)) * U
            val alto = (7f + 8f * azar(4222, j)) * U
            val x = T.left + s.lomo + 4f * U + (T.width - s.lomo - ancho - 22f * U) * ((j * 0.382f + 0.17f) % 1f) + v.x * t
            val yb = T.top + 1.6f * U + v.y * t
            val giro = (-1f + 2f * azar(4223, j)) * 1.6f * U
            boletoDePie(s, l, Offset(x, yb), ancho, alto, giro, P.BOLETOS[j % P.BOLETOS.size], 9f - 6f * t)
        }
        val m = (e.hojas / 40).coerceAtMost(3)
        for (j in (0 until m).reversed()) {
            val t = 0.25f + 0.22f * j
            val x = T.right - 1.6f * U + v.x * t
            val y = T.top + (40f + 34f * j + 8f * azar(4230, j)) * U + v.y * t
            val sale = (5f + 4f * azar(4231, j)) * U
            val alto = (12f + 4f * azar(4232, j)) * U
            val c = colorCanto(s, l, P.BOLETOS[(j + 3) % P.BOLETOS.size], Offset(x, y))
            val cara = if (l.oscuro) l.noche(P.BOLETOS[(j + 3) % P.BOLETOS.size], s.calido(Offset(x, y)) * 0.5f, s.frio(Offset(x, y), 14f, true) * 0.8f)
                else l.c(P.BOLETOS[(j + 3) % P.BOLETOS.size], Offset(x, y), 14f)
            drawRect(l.sombra(0.3f), Offset(x, y + 1.2f * U), Size(sale, alto))
            drawRect(cara, Offset(x, y), Size(sale, alto))
            drawRect(mezcla(cara, P.BANDA, 0.75f), Offset(x, y + alto * 0.28f), Size(sale, 1.6f * U))
            drawLine(c, Offset(x + sale, y), Offset(x + sale, y + alto), 0.8f * U)
        }
    }

    /** Qué tan atrás va el boleto [j] de la cabeza (0 delante, 1 atrás). */
    private fun profundo(j: Int): Float = 0.12f + 0.76f * ((j * 0.618f + 0.33f) % 1f)

    /**
     * Un boleto de pie que asoma [alto] por encima de [base] (la esquina de abajo a la izquierda, en la cabeza): la cartulina de
     * color, su banda oscura, el filo de arriba y su sombra de canto. [giro] lo inclina un poco (lo que corre arriba).
     */
    private fun DrawScope.boletoDePie(s: SitioLibretaUrbe, l: LuzLibretaUrbe, base: Offset, ancho: Float, alto: Float, giro: Float, color: Color, delante: Float) {
        val U = s.U
        val c = Offset(base.x + ancho / 2f, base.y - alto / 2f)
        val cara = if (!l.oscuro) l.c(color, c, delante) else l.noche(color, s.calido(c) * 0.9f, s.frio(c, delante) * 0.5f)
        val forma = Path().apply {
            moveTo(base.x, base.y); lineTo(base.x + giro, base.y - alto); lineTo(base.x + ancho + giro, base.y - alto); lineTo(base.x + ancho, base.y); close()
        }
        // Su sombra en lo de detrás, a la derecha (la luz viene de la izquierda en los dos modos).
        drawPath(Path().apply { addPath(forma, Offset(1.6f * U, 0.6f * U)) }, l.sombra(if (l.oscuro) 0.3f else 0.18f))
        drawPath(forma, cara)
        clipPath(forma) {
            drawRect(mezcla(cara, P.BANDA, 0.78f), Offset(base.x - 2f * U, base.y - alto + 2.4f * U), Size(ancho + 4f * U, 1.8f * U))
            drawRect(mezcla(cara, P.BANDA, 0.2f), Offset(base.x + ancho - 1.2f * U + giro, base.y - alto), Size(2f * U, alto))
        }
        drawLine(if (l.oscuro) P.BOMBILLA.copy(alpha = 0.55f * s.calido(c)) else P.SOL.copy(alpha = 0.6f), Offset(base.x + giro, base.y - alto + 0.3f * U),
            Offset(base.x + ancho + giro, base.y - alto + 0.3f * U), 0.6f * U)
    }

    // ---------------------------------------------------------------- la tapa de delante (en su imagen)

    /**
     * La tapa de delante con todo lo suyo, corrida [d] (para pintarla en su imagen chica): la cartulina con su luz (de día, la cuña
     * de sombra de la casa de enfrente la cruza; de noche, el farol la enciende por la izquierda), el lomo de tela, las esquinas
     * gastadas, el cerco de una taza, la etiqueta escrita a mano y el boleto metido bajo el elástico.
     */
    fun DrawScope.tapa(e: EstadoLibreta, s: SitioLibretaUrbe, l: LuzLibretaUrbe, medidor: TextMeasurer, d: Offset) = translate(d.x, d.y) {
        carton(s, l)
        lomoDeTela(s, l)
        etiqueta(e, s, l, medidor)
        boletoBajoElastico(s, l)
    }

    /**
     * De noche, el azul de Prusia del cuaderno: hondo (no gris) donde no llega nada y, donde llega el farol, un paso más claro y
     * apenas verdoso (el amarillo de la bombilla sobre el azul), sin virarlo a pardo. El bar no lo toca: su frío solo da en el canto
     * de las hojas y en el elástico, que miran a la puerta.
     */
    private val PRUSIA_NOCHE = Color(0xFF0C1830)
    private val PRUSIA_FAROL = Color(0xFF4A7499)

    private fun azulNoche(base: Color, k: Float): Color =
        mezcla(mezcla(base, PRUSIA_NOCHE, 0.66f), mezcla(base, PRUSIA_FAROL, 0.55f), k.coerceIn(0f, 1f))

    /** Cuánto farol le llega a la tapa en [p]: entra por la izquierda (el lomo y lo alto de ese lado) y cae hacia la derecha. */
    private fun luzTapa(s: SitioLibretaUrbe, p: Offset): Float = ((s.calido(p) - 0.28f) / 0.45f).coerceIn(0f, 1f)

    private fun DrawScope.carton(s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        val U = s.U; val T = s.tapa
        val forma = Path().apply { addRoundRect(RoundRect(T, CornerRadius(1.6f * U))) }
        // Lo que no es azul (el cartón de las esquinas, el café): de noche, con el farol que le llega y sin el bar.
        fun luz(c: Color, p: Offset): Color = if (!l.oscuro) l.c(c, p, 12f) else l.noche(c, s.calido(p), 0f)
        clipPath(forma) {
            // La cartulina, un poco más clara arriba (se inclina hacia la luz) y más honda al pie, contra el mármol.
            mapaLuzUrbe(T, 3f * U) { p ->
                val fy = ((p.y - T.top) / T.height).coerceIn(0f, 1f)
                val fx = ((p.x - T.left) / T.width).coerceIn(0f, 1f)
                val base = mezcla(mezcla(P.PRUSIA_LUZ, P.PRUSIA, 0.35f + 0.65f * fy), P.TELA, 0.25f * fy * fy + 0.12f * fx)
                if (!l.oscuro) l.c(base, p, 12f) else azulNoche(base, luzTapa(s, p))
            }
            pinceladas(T, if (l.oscuro) PRUSIA_NOCHE else P.TELA, 4240, 22, U * 1.2f, 0.06f)
            pinceladas(T, if (l.oscuro) PRUSIA_FAROL else P.PRUSIA_LUZ, 4241, 16, U * 1.2f, 0.06f)
            if (l.oscuro) {
                // El tibio de la bombilla que entra rasante por la izquierda y se apaga a media tapa.
                val f = s.farol + Offset(0f, 8f * U)
                val r0 = (T.left - f.x).coerceAtLeast(1f * U)
                val radio = r0 + 70f * U
                drawRect(Brush.radialGradient(0f to P.BOMBILLA.copy(alpha = 0.3f), r0 / radio to P.BOMBILLA.copy(alpha = 0.2f), 1f to Color.Transparent,
                    center = f, radius = radio), T.topLeft, T.size)
            }
            // Las esquinas gastadas: asoma el cartón gris de dentro.
            val gris = luz(mezcla(P.PRUSIA, Color(0xFFB9BDC4), 0.55f), Offset(T.right, T.top))
            drawPath(manchaUrbe(Offset(T.right - 1f * U, T.top + 1f * U), 4f * U, 3.4f * U, 4242, 9), gris)
            drawPath(manchaUrbe(Offset(T.right - 1f * U, T.bottom - 1f * U), 5f * U, 3.8f * U, 4243, 9), luz(mezcla(P.PRUSIA, Color(0xFFB9BDC4), 0.45f), Offset(T.right, T.bottom)))
            drawPath(manchaUrbe(Offset(T.left + s.lomo, T.bottom - 0.5f * U), 3f * U, 2f * U, 4244, 9), gris.copy(alpha = 0.6f))
            // El cerco de una taza, abajo a la derecha, y una raya de uso.
            val cerco = Offset(T.right - 34f * U, T.bottom - 22f * U)
            drawCircle(luz(P.CAFE, cerco).copy(alpha = 0.07f), 9.4f * U, cerco)
            drawArc(luz(P.CAFE, cerco).copy(alpha = 0.22f), 150f, 300f, false, Offset(cerco.x - 10f * U, cerco.y - 10f * U), Size(20f * U, 20f * U), style = Stroke(1.1f * U))
            drawLine((if (l.oscuro) PRUSIA_NOCHE else l.c(P.TELA, T.center, 12f)).copy(alpha = 0.4f), Offset(T.left + 30f * U, T.bottom - 9f * U), Offset(T.left + 58f * U, T.bottom - 12f * U), 0.6f * U)
            // La sombra propia: el pie, más hondo junto al mármol; de día, con el rebote cálido del mármol abajo del todo.
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, l.sombra(if (l.oscuro) 0.35f else 0.2f)), T.bottom - 16f * U, T.bottom - 1.6f * U),
                Offset(T.left, T.bottom - 16f * U), Size(T.width, 14.4f * U))
            if (!l.oscuro) drawRect(P.MARMOL.copy(alpha = 0.16f), Offset(T.left, T.bottom - 1.6f * U), Size(T.width, 1.6f * U))
        }
        // Los cantos de la cartulina: arriba (mira al cielo: el filo de luz; de noche, el del farol, que se apaga hacia la derecha)
        // y a la derecha (de noche, el filo de la cartulina junto al canto de las hojas, al bar).
        if (!l.oscuro) drawLine(l.filo(Offset(T.left + 20f * U, T.top), 0.85f, 12f), Offset(T.left + 1.5f * U, T.top + 0.4f * U), Offset(T.right - 1.5f * U, T.top + 0.4f * U), 0.9f * U)
        else drawLine(Brush.horizontalGradient(List(4) { k -> l.filo(Offset(T.left + 8f * U + (T.width - 16f * U) * k / 3f, T.top + 12f * U), 0.9f, 12f) }, T.left, T.right),
            Offset(T.left + 1.5f * U, T.top + 0.4f * U), Offset(T.right - 1.5f * U, T.top + 0.4f * U), 0.9f * U)
        if (l.oscuro) {
            val p = Offset(T.right, T.center.y)
            drawLine(P.FRIO.copy(alpha = (0.6f * s.frio(p, 14f, true)).coerceIn(0f, 1f)), Offset(T.right - 0.4f * U, T.top + 1.5f * U), Offset(T.right - 0.4f * U, T.bottom - 1.5f * U), 0.9f * U)
        } else drawLine(P.SOMBRA.copy(alpha = 0.35f), Offset(T.right - 0.4f * U, T.top + 1.5f * U), Offset(T.right - 0.4f * U, T.bottom - 1.5f * U), 0.8f * U)
    }

    /** El lomo de tela sobre la tapa: el tejido, su orilla y el surco donde dobla la tapa. */
    private fun DrawScope.lomoDeTela(s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        val U = s.U; val T = s.tapa
        val r = Rect(T.left, T.top, T.left + s.lomo, T.bottom)
        val forma = Path().apply { addRoundRect(RoundRect(r, CornerRadius(1.6f * U, 1.6f * U))) }
        clipPath(forma) {
            if (!l.oscuro) {
                val cols = List(3) { k -> l.c(mezcla(P.TELA, P.PRUSIA, 0.2f * k), Offset(r.left + r.width * k / 2f, r.center.y), 13f) }
                drawRect(Brush.horizontalGradient(cols, r.left, r.right), r.topLeft, r.size)
            } else {
                // De noche, la tela es lo que más farol recibe de la tapa: más encendida arriba, donde da de lleno, que al pie.
                val cols = List(3) { k -> azulNoche(mezcla(P.TELA, P.PRUSIA, 0.35f), luzTapa(s, Offset(r.center.x, r.top + r.height * (0.15f + 0.4f * k))) * 1.1f) }
                drawRect(Brush.verticalGradient(cols, r.top, r.bottom), r.topLeft, r.size)
            }
            // El tejido: la trama, fina, y alguna hebra más clara.
            val hilo = (if (l.oscuro) PRUSIA_FAROL else P.PRUSIA_LUZ).copy(alpha = 0.22f)
            var y = r.top + 0.7f * U
            while (y < r.bottom) { drawLine(hilo, Offset(r.left, y), Offset(r.right, y), 0.35f * U); y += 1.3f * U }
            var x = r.left + 0.6f * U
            while (x < r.right) { drawLine(Color.Black.copy(alpha = 0.12f), Offset(x, r.top), Offset(x, r.bottom), 0.3f * U); x += 1.3f * U }
            // Lo redondo del lomo: el filo de luz a la izquierda (de noche, el farol, que da de lado en la tela).
            drawRect(Brush.horizontalGradient(listOf(l.filo(Offset(r.left, r.top + 30f * U), if (l.oscuro) 0.8f else 0.55f, 14f), Color.Transparent), r.left, r.left + 4f * U),
                r.topLeft, Size(4f * U, r.height))
        }
        // La orilla de la tela, levantada, y el surco donde dobla la tapa.
        drawLine(l.sombra(0.4f), Offset(r.right + 0.4f * U, r.top + 1f * U), Offset(r.right + 0.4f * U, r.bottom - 1f * U), 0.8f * U)
        val surco = r.right + 3.2f * U
        drawLine(l.sombra(0.35f), Offset(surco, r.top + 1f * U), Offset(surco, r.bottom - 1f * U), 1f * U)
        drawLine(l.filo(Offset(surco, r.top + 30f * U), 0.45f, 12f), Offset(surco + 1f * U, r.top + 1f * U), Offset(surco + 1f * U, r.bottom - 1f * U), 0.6f * U)
    }

    /**
     * La etiqueta de colegio, blanca con su marco rojo, pegada en la tapa (un poco levantada en una esquina): el nombre escrito a
     * mano en tinta azul, en uno o dos renglones, la raya roja y la cuenta debajo. De noche, el papel tiene casi toda la luz del
     * farol: es lo más claro del cuadro después de él.
     */
    private fun DrawScope.etiqueta(e: EstadoLibreta, s: SitioLibretaUrbe, l: LuzLibretaUrbe, medidor: TextMeasurer) {
        val U = s.U; val E = s.etiqueta
        fun papel(p: Offset): Color = if (!l.oscuro) l.c(P.PAPEL, p, 13f) else l.noche(P.PAPEL, maxOf(s.calido(p) * 1.3f, 0.94f), 0f)
        fun tinta(c: Color): Color = if (!l.oscuro) l.c(c, E.center, 13f) else l.noche(c, maxOf(s.calido(E.center) * 1.3f, 0.94f), 0f)
        val forma = RoundRect(E, CornerRadius(2.6f * U))
        drawRoundRect(l.sombra(if (l.oscuro) 0.45f else 0.3f), E.topLeft + Offset(1f * U, 1.4f * U), E.size, CornerRadius(2.6f * U))
        drawRoundRect(Brush.horizontalGradient(listOf(papel(Offset(E.left, E.center.y)), papel(E.center), papel(Offset(E.right, E.center.y))), E.left, E.right),
            E.topLeft, E.size, CornerRadius(2.6f * U))
        clipPath(Path().apply { addRoundRect(forma) }) {
            pinceladas(E, P.TRAVERTINO_OSC, 4250, 6, U * 0.8f, 0.1f)
            // La esquina de abajo a la derecha, despegada: su sombra debajo y el papel que se levanta.
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, l.sombra(0.12f)), E.bottom - 10f * U, E.bottom), Offset(E.left, E.bottom - 10f * U), Size(E.width, 10f * U))
        }
        drawLine(l.filo(E.topLeft, 0.7f, 13f), Offset(E.left + 2f * U, E.top + 0.3f * U), Offset(E.right - 2f * U, E.top + 0.3f * U), 0.6f * U)
        // El marco rojo impreso: la raya gruesa y la fina por dentro.
        val rojo = tinta(P.ROJO)
        drawRoundRect(rojo, E.topLeft + Offset(2.4f * U, 2.4f * U), Size(E.width - 4.8f * U, E.height - 4.8f * U), CornerRadius(1.8f * U), style = Stroke(1.1f * U))
        drawRoundRect(rojo.copy(alpha = 0.7f), E.topLeft + Offset(4f * U, 4f * U), Size(E.width - 8f * U, E.height - 8f * U), CornerRadius(1.2f * U), style = Stroke(0.45f * U))
        // El nombre, a mano, en uno o dos renglones; la raya roja; la cuenta.
        val azul = tinta(P.TINTA_AZUL)
        val x0 = E.left + 6f * U; val x1 = E.right - 6f * U
        val renglones = partir(medidor, e.nombre, x1 - x0, 18f)
        // (Todo dentro del marco fino, que va de E.top + 4 a E.bottom - 4: 60 de alto; la etiqueta mide 68.)
        if (renglones.size == 1) linea(medidor, renglones[0], Rect(x0, E.top + 9f * U, x1, E.top + 33f * U), azul, 18f)
        else {
            linea(medidor, renglones[0], Rect(x0, E.top + 5.5f * U, x1, E.top + 22.5f * U), azul, 18f)
            linea(medidor, renglones[1], Rect(x0, E.top + 19.5f * U, x1, E.top + 36.5f * U), azul, 18f)
        }
        drawLine(rojo.copy(alpha = 0.85f), Offset(x0 + 2f * U, E.top + 40f * U), Offset(x1 - 2f * U, E.top + 40f * U), 0.7f * U)
        val i = e.cuenta.indexOf(" · ")
        if (i > 0) {
            linea(medidor, e.cuenta.substring(0, i), Rect(x0, E.top + 41.5f * U, x1, E.top + 52.5f * U), azul, 13f)
            linea(medidor, e.cuenta.substring(i + 3), Rect(x0, E.top + 51.5f * U, x1, E.top + 62f * U), azul, 12f)
        } else linea(medidor, e.cuenta, Rect(x0, E.top + 45f * U, x1, E.top + 61f * U), azul, 13.5f)
    }

    /** Un renglón escrito a mano (la letra de trazo, en negrita), achicado si no cabe y centrado en [r]. */
    private fun DrawScope.linea(medidor: TextMeasurer, texto: String, r: Rect, color: Color, tam: Float) {
        val capa = capaEn(medidor, texto, r, LetraExtra.trazo, color, tam, peso = FontWeight.Bold, minimo = 8f) ?: return
        drawText(capa, topLeft = Offset(r.center.x - capa.size.width / 2f, r.center.y - capa.size.height / 2f))
    }

    /** El nombre en un renglón si cabe a [tam]; si no, en dos, cortado en el espacio más cerca del medio. */
    private fun partir(medidor: TextMeasurer, texto: String, ancho: Float, tam: Float): List<String> {
        val estilo = TextStyle(fontFamily = LetraExtra.trazo, fontSize = tam.sp, fontWeight = FontWeight.Bold)
        if (medidor.measure(texto, estilo, maxLines = 1, softWrap = false).size.width <= ancho) return listOf(texto)
        val espacios = texto.indices.filter { texto[it] == ' ' }
        if (espacios.isEmpty()) return listOf(texto)
        val corte = espacios.minByOrNull { abs(it - texto.length / 2) } ?: return listOf(texto)
        return listOf(texto.substring(0, corte), texto.substring(corte + 1))
    }

    /**
     * El boleto metido bajo el elástico, abajo a la derecha de la tapa, un poco torcido y asomando por el canto: el papel amarillo
     * con el resguardo arrancado a la izquierda (el borde rasgado), el filete impreso, la franja de color del otro extremo y el
     * timbre violeta de la validadora (dos hileras de puntos, sin cifras).
     */
    private fun DrawScope.boletoBajoElastico(s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        val U = s.U
        val c = Offset(s.elastico + 2f * U, s.etiqueta.bottom + 26f * U)
        val r = Rect(c.x - 21f * U, c.y - 7.5f * U, c.x + 17f * U, c.y + 7.5f * U)
        val color = P.BOLETOS[0]
        val forma = Path().apply {
            moveTo(r.left + 1f * U, r.top); lineTo(r.right, r.top); lineTo(r.right, r.bottom); lineTo(r.left + 1f * U, r.bottom)
            for (k in 1 until 8) lineTo(r.left + (if (k % 2 == 0) 1f else 0f) * U + 0.6f * U * azar(4260, k), r.bottom - r.height * k / 8f)
            close()
        }
        rotate(-7f, c) {
            drawPath(Path().apply { addPath(forma, Offset(1.2f * U, 1.6f * U)) }, l.sombra(if (l.oscuro) 0.42f else 0.3f))
            drawPath(forma, Brush.horizontalGradient(listOf(l.c(color, Offset(r.left, c.y), 14f), l.c(color, c, 14f), l.c(color, Offset(r.right, c.y), 14f)), r.left, r.right))
            val cara = l.c(color, c, 14f)
            drawRect(l.c(P.BOLETOS[1], Offset(r.right, c.y), 14f), Offset(r.right - 8f * U, r.top), Size(8f * U, r.height))
            drawRect(mezcla(cara, P.BANDA, 0.4f), Offset(r.left + 3f * U, r.top + 2f * U), Size(r.width - 13f * U, r.height - 4f * U), style = Stroke(0.4f * U))
            val timbre = l.c(P.TIMBRE, c, 14f).copy(alpha = 0.85f)
            for (k in 0 until 2) for (q in 0 until 8) drawCircle(timbre, 0.45f * U, Offset(r.left + 7f * U + q * 2.2f * U + k * 1f * U, c.y - 1.6f * U + k * 3f * U))
            drawLine(l.filo(r.topLeft, 0.6f, 14f), Offset(r.left + 1f * U, r.top + 0.3f * U), Offset(r.right, r.top + 0.3f * U), 0.5f * U)
        }
    }

    // ---------------------------------------------------------------- en cada dibujo: la tapa pegada, el elástico y al abrir

    /** El elástico (lo único que cambia al tocar la libreta sin abrirla): se reusa su camino. */
    private val banda = Path()

    /**
     * Pega la imagen de la tapa en su píxel y pone el elástico encima. Al abrirse, primero el elástico se suelta hacia el canto
     * (la primera parte) y luego la tapa gira sobre el lomo: se estrecha hacia él, cada vez más en sombra, y deja ver la primera
     * hoja (la cuadrícula, el margen rojo y un boleto pegado con cinta).
     */
    fun DrawScope.cerrar(img: ImageBitmap, origen: IntOffset, e: EstadoLibreta, s: SitioLibretaUrbe, l: LuzLibretaUrbe, ab: Float) {
        val U = s.U; val T = s.tapa
        val suelta = (ab / 0.3f).coerceIn(0f, 1f)
        val abre = ((ab - 0.15f) / 0.85f).coerceIn(0f, 1f)
        val o = Offset(origen.x.toFloat(), origen.y.toFloat())
        if (abre <= 0.01f) drawImage(img, o)
        else {
            hoja(s, l)
            val sx = 1f - abre
            if (sx > 0.02f) {
                val borde = T.left + T.width * sx
                drawRect(Brush.horizontalGradient(listOf(l.sombra(0.4f * abre), Color.Transparent), borde, borde + 16f * U), Offset(borde, T.top), Size(16f * U, T.height))
                scale(sx, 1f, Offset(T.left, T.center.y)) {
                    drawImage(img, o)
                    drawRect(l.sombra(0.5f * abre), T.topLeft, T.size)
                }
            }
        }
        if (suelta < 1f) elastico(s, l, suelta)
    }

    /** El elástico rojo: baja por la tapa, cruza la cabeza hacia atrás; al soltarse, se corre hacia el canto y se va. */
    private fun DrawScope.elastico(s: SitioLibretaUrbe, l: LuzLibretaUrbe, suelta: Float) {
        val U = s.U; val T = s.tapa; val v = s.v
        val a = 1f - suelta
        val x = s.elastico + suelta * (T.right + v.x + 8f * U - s.elastico)
        val an = 3.6f * U
        val medio = Offset(x, T.center.y)
        val color = l.c(P.ELASTICO, medio, 14f)
        // Su sombra en la tapa, a la derecha; por la cabeza, hacia atrás (la cara de arriba, más clara).
        drawRect(l.sombra(0.32f * a), Offset(x + 1.1f * U, T.top + 0.8f * U), Size(an, T.height - 0.8f * U))
        banda.rewind()
        banda.moveTo(x, T.top); banda.lineTo(x + an, T.top); banda.lineTo(x + an + v.x, T.top + v.y); banda.lineTo(x + v.x, T.top + v.y); banda.close()
        val arriba = if (l.oscuro) l.noche(P.ELASTICO, s.calido(T.topLeft) * 0.4f, s.frio(medio, 12f) * 0.5f) else l.c(mezcla(P.ELASTICO, P.SOL, 0.22f), Offset(x, T.top), 10f)
        drawPath(banda, arriba.copy(alpha = a))
        drawRect(color.copy(alpha = a), Offset(x, T.top - 0.2f * U), Size(an, T.height + 0.2f * U))
        // El punto del elástico: las dos orillas y la costura del medio.
        drawLine(l.filo(medio, 0.6f * a, 14f), Offset(x + 0.4f * U, T.top), Offset(x + 0.4f * U, T.bottom), 0.6f * U)
        drawLine(mezcla(color, Color.Black, 0.35f).copy(alpha = a), Offset(x + an - 0.4f * U, T.top), Offset(x + an - 0.4f * U, T.bottom), 0.6f * U)
        drawLine(mezcla(color, Color.Black, 0.2f).copy(alpha = 0.6f * a), Offset(x + an / 2f, T.top), Offset(x + an / 2f, T.bottom), 0.35f * U)
        // De noche, su orilla de la derecha mira a la puerta: el frío del bar.
        if (l.oscuro) drawLine(P.FRIO.copy(alpha = (0.75f * a * s.frio(medio, 14f, true)).coerceIn(0f, 1f)), Offset(x + an - 0.45f * U, T.top), Offset(x + an - 0.45f * U, T.bottom), 0.9f * U)
    }

    /** La primera hoja, que se ve al abrir: papel de cuadritos, el margen rojo y un boleto pegado con cinta. */
    private fun DrawScope.hoja(s: SitioLibretaUrbe, l: LuzLibretaUrbe) {
        val U = s.U; val T = s.tapa
        val H = Rect(T.left + s.lomo * 0.5f, T.top + 1.6f * U, T.right - 1.6f * U, T.bottom - 1.2f * U)
        drawRect(Brush.horizontalGradient(listOf(l.c(P.PAPEL, Offset(H.left, H.center.y), 11f), l.c(P.PAPEL, Offset(H.right, H.center.y), 11f)), H.left, H.right), H.topLeft, H.size)
        val rej = l.c(Color(0xFF8FA9C4), H.center, 11f).copy(alpha = 0.5f)
        var x = H.left + 5f * U
        while (x < H.right) { drawLine(rej, Offset(x, H.top), Offset(x, H.bottom), 0.4f * U); x += 5f * U }
        var y = H.top + 5f * U
        while (y < H.bottom) { drawLine(rej, Offset(H.left, y), Offset(H.right, y), 0.4f * U); y += 5f * U }
        drawLine(l.c(P.ROJO, H.center, 11f).copy(alpha = 0.75f), Offset(H.left + 16f * U, H.top), Offset(H.left + 16f * U, H.bottom), 0.8f * U)
        val b = Rect(H.left + 34f * U, H.top + 26f * U, H.left + 76f * U, H.top + 46f * U)
        val cara = l.c(P.BOLETOS[0], b.center, 11f)
        drawRect(l.sombra(0.2f), b.topLeft + Offset(0.8f * U, 1f * U), b.size)
        drawRect(cara, b.topLeft, b.size)
        drawRect(mezcla(cara, P.BANDA, 0.8f), Offset(b.left, b.top + 3f * U), Size(b.width, 2.6f * U))
        val cinta = l.c(Color(0xFFEDE6C8), b.center, 11f).copy(alpha = 0.7f)
        drawRect(cinta, Offset(b.left - 3f * U, b.top - 2f * U), Size(9f * U, 5f * U))
        drawRect(cinta, Offset(b.right - 6f * U, b.bottom - 3f * U), Size(9f * U, 5f * U))
    }
}
