package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.ruddy2003.vestigium.ui.LetraExtra
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaUrss as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.estrella
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import kotlin.math.roundToInt

/**
 * Las baldosas del cuaderno de Soviético, pintadas una vez por densidad: el grano gofrado del hule (la piel de naranja de la
 * tapa) y la cuadrícula de la hoja.
 */
internal object TexturasLibretaUrss {
    private var densidad = 0f
    private var hule: ShaderBrush? = null
    private val cuadriculas = HashMap<Int, ShaderBrush>()

    private fun revisar(u: Float) {
        if (densidad == u) return
        densidad = u; hule = null; cuadriculas.clear()
    }

    private fun pintar(an: Int, al: Int, dibujo: DrawScope.() -> Unit): ShaderBrush {
        val img = ImageBitmap(an.coerceAtLeast(2), al.coerceAtLeast(2))
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(img), Size(an.toFloat(), al.toFloat())) { dibujo() }
        return ShaderBrush(ImageShader(img, TileMode.Repeated, TileMode.Repeated))
    }

    /** El grano del hule: puntitos claros y hondos, apretados y parejos, periódicos para que el mosaico no deje costura. */
    fun hule(u: Float): ShaderBrush {
        revisar(u)
        hule?.let { return it }
        val n = (36f * u).roundToInt().coerceAtLeast(16)
        val nf = n.toFloat()
        return pintar(n, n) {
            for (k in 0 until 230) {
                val p = Offset(nf * azar(7950, k), nf * azar(7951, k))
                val r = (0.32f + 0.42f * azar(7952, k)) * u
                val claro = k % 2 == 0
                val col = (if (claro) Color.White else Color.Black).copy(alpha = if (claro) 0.05f else 0.1f)
                for (dx in listOf(-nf, 0f, nf)) for (dy in listOf(-nf, 0f, nf)) {
                    val q = p + Offset(dx, dy)
                    if (q.x > -2f * r && q.x < nf + 2f * r && q.y > -2f * r && q.y < nf + 2f * r) drawCircle(col, r, q)
                }
            }
        }.also { hule = it }
    }

    /** La cuadrícula de la hoja escolar, de [paso] dp: una raya azul a lo alto y otra a lo ancho por baldosa. */
    fun cuadricula(u: Float, paso: Float): ShaderBrush {
        revisar(u)
        val n = (paso * u).roundToInt().coerceAtLeast(3)
        cuadriculas[n]?.let { return it }
        val g = maxOf(1f, 0.5f * u)
        return pintar(n, n) {
            val col = Color(0xFF6E8FC0).copy(alpha = 0.42f)
            drawRect(col, Offset(0f, 0f), Size(n.toFloat(), g))
            drawRect(col, Offset(0f, 0f), Size(g, n.toFloat()))
        }.also { cuadriculas[n] = it }
    }
}

/**
 * El «Cuaderno escolar» de la libreta de Soviético: la общая тетрадь gruesa de tapas de hule verde botella (el grano gofrado, el
 * marco gofrado, las esquinas redondeadas y gastadas), con el lomo de percalina oscura, de pie en el listón del atril. Engorda
 * con las hojas: se ven el canto de arriba y el lomo redondo a la izquierda, entre las dos tapas, y le asoman el secante rosa
 * (промокашка) y, con más hojas, una ficha de préstamo con su raya roja (la de las fichas del Ideario) y un recorte de periódico. En
 * la tapa, la etiqueta
 * de cartulina pegada con su marco impreso, «ТЕТРАДЬ» (el texto que ya llevaba el cuaderno de la libreta de antes) y, a mano en
 * tinta violeta, el nombre y la cuenta; debajo, la estrella roja que ya llevaba ese cuaderno. Al abrirse, la tapa gira sobre el
 * lomo y deja ver la hoja de cuadritos con su margen rojo, la letra violeta y el secante.
 *
 * La luz: de día, de arriba a la izquierda (el brillo apagado del hule arriba, el marco gofrado con su sombra y su filo, la sombra
 * propia abajo a la derecha, la sombra arrojada a la derecha en la tabla del atril y en la pared, el lomo claro en medio); de
 * noche, el aplique de la derecha enciende la mitad derecha de la tapa y la etiqueta, y del otro lado el paño de la luna pinta el
 * lomo y la orilla de la tapa, partidos por la sombra del travesaño.
 */
internal object CuadernoLibretaUrss {
    /** El hule de las tapas (verde botella, como el del cuaderno de antes, más hondo) y la percalina del lomo. */
    private val HULE = Color(0xFF2E5845)
    private val HULE_CANTO = Color(0xFF173126)
    private val PERCALINA = Color(0xFF232A26)
    /** El papel de la hoja, el canto del bloque, el secante rosa, el margen rojo. */
    private val HOJA = Color(0xFFF2EDDF)
    private val CANTO = Color(0xFFE6DDC6)
    private val SECANTE = Color(0xFFE4AAB0)
    private val MARGEN = Color(0xFFC8443A)
    /** La cartulina de la etiqueta, la tinta de imprenta del marco y de «ТЕТРАДЬ», la tinta violeta de lo escrito a mano. */
    private val ETIQUETA = Color(0xFFEDE3C8)
    private val IMPRESO = Color(0xFF2A2522)
    private val VIOLETA_TINTA = Color(0xFF47338C)

    // ---------------------------------------------------------------- los textos, medidos una vez

    private val medidas = arrayOf(HashMap<String, TextLayoutResult>(), HashMap<String, TextLayoutResult>())
    private val claveMedidas = FloatArray(3)

    private fun DrawScope.texto(medidor: TextMeasurer, texto: String, caja: Rect, letra: FontFamily, tinta: Color, tam: Float,
                                peso: FontWeight, espaciado: Float, oscuro: Boolean) {
        val k = claveMedidas
        if (k[0] != density || k[1] != fontScale || k[2] != caja.width) { medidas.forEach { it.clear() }; k[0] = density; k[1] = fontScale; k[2] = caja.width }
        val mapa = medidas[if (oscuro) 1 else 0]
        if (mapa.size > 24) mapa.clear()
        val clave = "$tam:${tinta.value}:${caja.height}:$texto"
        val capa = mapa[clave] ?: (capaEn(medidor, texto, caja, letra, tinta, tam, peso = peso, espaciado = espaciado, minimo = tam * 0.55f) ?: return).also { mapa[clave] = it }
        drawText(capa, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
    }

    private fun contraste(a: Color, b: Color): Float {
        val la = luminanciaUrss(a); val lb = luminanciaUrss(b)
        return (maxOf(la, lb) + 0.05f) / (minOf(la, lb) + 0.05f)
    }

    /** La tinta [t], oscurecida (o aclarada) lo justo para que se lea a 4.6 a 1 o más sobre [fondo]. */
    private fun queSeLea(t: Color, fondo: Color): Color {
        var c = t
        val hacia = if (luminanciaUrss(fondo) > 0.16f) Color.Black else Color.White
        var k = 0
        while (contraste(c, fondo) < 4.6f && k < 14) { c = mezcla(c, hacia, 0.16f); k++ }
        return c
    }

    // ---------------------------------------------------------------- las formas

    /** La silueta de una tapa: la esquina del lomo apenas redondeada, las de fuera más. */
    private fun forma(r: Rect, U: Float): Path = Path().apply {
        addRoundRect(RoundRect(r, CornerRadius(2.5f * U), CornerRadius(6f * U), CornerRadius(6f * U), CornerRadius(2.5f * U)))
    }

    // ---------------------------------------------------------------- lo de detrás (en la imagen)

    /**
     * Lo de detrás de la tapa de delante: la sombra en la tabla del atril y en la pared, la tapa de atrás, el bloque de las hojas (el
     * canto de arriba y el de la derecha, con sus rayas) y lo que asoma entre ellas, y el grueso de la tapa de delante.
     */
    fun DrawScope.fondo(s: SitioLibretaUrss, a: AireUrss) {
        val U = s.U; val u = density
        val T = s.tapa; val v = s.v; val H = s.hojas
        val f = forma(T, U)
        val bulto = Path().apply { addPath(f); addPath(f, v) }
        val t = s.tono(a, T.center)
        // La sombra arrojada, del lado contrario a la luz: corta en la tabla del atril, más larga y blanda en la pared de encima; con
        // el color del aire. De noche es la del aplique, que cae a la izquierda, lejos de él: floja, y en el paño de la luna, apenas.
        val (cerca, lejos) = if (a.oscuro) Offset(-7f * U, 2.5f * U) to Offset(-15f * U, 5f * U) else Offset(7f * U, 4f * U) to Offset(14f * U, 8f * U)
        fun enPared(k: Float) = clipRect(0f, 0f, s.w, s.tabla.top) {
            translate(lejos.x * 1.35f, lejos.y * 1.35f) { drawPath(bulto, t.s(k * if (a.oscuro) 0.12f else 0.1f)) }
            translate(lejos.x, lejos.y) { drawPath(bulto, t.s(k * if (a.oscuro) 0.2f else 0.2f)) }
        }
        fun enAtril(k: Float) = clipRect(0f, s.tabla.top, s.w, s.liston.top + 1f) {
            translate(cerca.x * 1.6f, cerca.y * 1.6f) { drawPath(bulto, t.s(k * if (a.oscuro) 0.22f else 0.16f)) }
            translate(cerca.x, cerca.y) { drawPath(bulto, t.s(k * if (a.oscuro) 0.42f else 0.36f)) }
        }
        if (a.oscuro) {
            val pp = s.panoPared(0f); val pa = s.lunaEn(SitioLibretaUrss.EN_ATRIL)
            clipPath(pp, ClipOp.Difference) { enPared(0.5f) }
            clipPath(pp) { enPared(0.15f) }
            clipPath(pa, ClipOp.Difference) { enAtril(0.85f) }
            clipPath(pa) { enAtril(0.3f) }
        } else { enPared(1f); enAtril(1f) }
        // La tapa de atrás, que asoma arriba (y a la izquierda, detrás del lomo), con su grueso.
        val tt = s.tono(a, T.center + v)
        translate(v.x + s.cantoTapa.x, v.y + s.cantoTapa.y) { drawPath(f, tt.c(HULE_CANTO)) }
        translate(v.x, v.y) { drawPath(f, tt.c(mezcla(HULE, HULE_CANTO, 0.45f))) }
        // El bloque de las hojas: el canto de arriba, que mira al techo, con las rayas de las hojas.
        val d0 = s.cantoTapa; val d1 = v - s.cantoTapa
        val arriba = poligonoUrss(Offset(H.left, H.top) + d0, Offset(H.right, H.top) + d0, Offset(H.right, H.top) + d1, Offset(H.left, H.top) + d1)
        val ta = s.tono(a, Offset(H.center.x, H.top))
        drawPath(arriba, Brush.horizontalGradient(listOf(s.tono(a, Offset(H.left, H.top)).c(mezcla(CANTO, Color.White, if (a.oscuro) 0f else 0.25f)),
            s.tono(a, Offset(H.right, H.top)).c(mezcla(CANTO, Color.White, if (a.oscuro) 0f else 0.1f))), H.left, H.right))
        val n = (v.getDistance() / (1.3f * U)).toInt().coerceIn(2, 22)
        for (j in 1 until n) {
            val q = d0 + (d1 - d0) * (j / n.toFloat())
            drawLine(ta.s(if (j % 3 == 0) 0.2f else 0.11f), Offset(H.left, H.top) + q, Offset(H.right - 2f * U, H.top) + q, 0.5f * u)
        }
        // Lo que asoma de entre las hojas, de lo más hondo a lo más cerca.
        if (s.lleno > 0.35f) ficha(s, a, 0.72f)
        secante(s, a, 0.45f)
        if (s.lleno > 0.61f) recorte(s, a, 0.24f)
        lomo(s, a, if (a.oscuro) 0.45f else 0f)
        if (a.oscuro) clipPath(s.lunaEn(SitioLibretaUrss.EN_CUADERNO)) { lomo(s, a, 1f) }
        // El grueso de la tapa de delante.
        translate(s.cantoTapa.x, s.cantoTapa.y) { drawPath(f, t.c(HULE_CANTO)) }
    }

    /**
     * El lomo de percalina, entre las dos tapas, que mira a la izquierda: redondo (claro en medio de día, de cara a la ventana; de
     * noche, el plano frío: algo de luna en todo él y, en el paño, [luna] entera), con la cabeza curva arriba y las dos rayas del
     * doblez.
     */
    private fun DrawScope.lomo(s: SitioLibretaUrss, a: AireUrss, luna: Float) {
        val U = s.U; val u = density
        val T = s.tapa; val v = s.v
        if (v.x > -1.5f * U) return
        val y0 = T.top + 2.5f * U; val y1 = T.bottom
        val cara = Path().apply {
            moveTo(T.left, y0)
            quadraticTo(T.left + v.x * 0.5f - 0.8f * U, y0 + v.y * 0.5f - 2.2f * U, T.left + v.x, y0 + v.y)
            lineTo(T.left + v.x, y1 + v.y); lineTo(T.left, y1); close()
        }
        val c = Offset(T.left + v.x * 0.5f, T.center.y)
        val tl = s.tono(a, c, luna = luna)
        val base = mezcla(PERCALINA, HULE, 0.25f)
        val atras = tl.c(mezcla(base, Color.Black, 0.2f)); val medio = tl.c(mezcla(base, P.DIA, if (a.oscuro) 0.3f else 0.34f)); val delante = tl.c(mezcla(base, P.DIA, 0.1f))
        drawPath(cara, Brush.horizontalGradient(listOf(atras, medio, delante), T.left + v.x, T.left))
        drawPath(cara, TexturasLibretaUrss.hule(u), alpha = 0.5f)
        // El plano de luz en el medio del lomo, y las rayas del doblez junto a cada tapa.
        val xm = T.left + v.x * 0.45f
        drawLine(if (a.oscuro) tl.frio(0.55f) else tl.b(0.4f), Offset(xm, y0 + v.y * 0.45f), Offset(xm, y1 + v.y * 0.45f), maxOf(1f * u, -v.x * 0.18f))
        drawLine(tl.s(0.35f), Offset(T.left + v.x * 0.88f, y0 + v.y * 0.88f + 1f * U), Offset(T.left + v.x * 0.88f, y1 + v.y * 0.88f), 0.7f * u)
        drawLine(tl.s(0.25f), Offset(T.left + v.x * 0.1f, y0 + v.y * 0.1f), Offset(T.left + v.x * 0.1f, y1), 0.6f * u)
    }

    /** Dónde sale, a la altura [prof] (de 0, delante, a 1, atrás) del canto de arriba, algo que asoma de [x0] a [x1]. */
    private fun base(s: SitioLibretaUrss, prof: Float, x0: Float, x1: Float): Pair<Offset, Offset> {
        val q = s.v * prof
        return Offset(s.hojas.left + x0 * s.U, s.hojas.top) + q to Offset(s.hojas.left + x1 * s.U, s.hojas.top) + q
    }

    /** La ficha de préstamo de cartulina (la de las fichas del Ideario), con su raya roja impresa y dos renglones en blanco. */
    private fun DrawScope.ficha(s: SitioLibretaUrss, a: AireUrss, prof: Float) {
        val U = s.U; val u = density
        val (b0, b1) = base(s, prof, 16f, 50f)
        val alto = 15f * U
        val t = s.tono(a, b0 + Offset(17f * U, -8f * U))
        rotate(-3f, Offset((b0.x + b1.x) / 2f, b0.y)) {
            val r = Rect(b0.x, b0.y - alto, b1.x, b0.y)
            drawRect(t.s(0.25f), r.topLeft + Offset(if (a.oscuro) -1.4f * U else 1.4f * U, 1f * U), r.size)
            drawRect(t.c(P.CARTULINA), r.topLeft, r.size)
            drawRect(t.c(P.ROJO), Offset(r.left, r.top + 3f * U), Size(r.width, 1.8f * U))
            drawLine(t.c(mezcla(P.CARTULINA, P.OLEO_OSC, 0.4f)), Offset(r.left + 2f * U, r.top + 9f * U), Offset(r.right - 2f * U, r.top + 9f * U), 0.5f * u)
            drawLine(t.c(mezcla(P.CARTULINA, P.OLEO_OSC, 0.4f)), Offset(r.left + 2f * U, r.top + 13f * U), Offset(r.right - 2f * U, r.top + 13f * U), 0.5f * u)
            drawLine(t.b(0.6f), r.topLeft, Offset(r.right, r.top), 0.8f * u)
            if (a.oscuro) drawLine(t.frio(0.6f), r.topLeft, Offset(r.left, r.bottom), 0.8f * u)
        }
    }

    /** El secante rosa, de borde blando, con las manchitas de la tinta violeta que se le quedaron. */
    private fun DrawScope.secante(s: SitioLibretaUrss, a: AireUrss, prof: Float) {
        val U = s.U; val u = density
        val (b0, b1) = base(s, prof, 56f, 102f)
        val alto = 8.5f * U
        val t = s.tono(a, b0 + Offset(23f * U, -4f * U))
        val p = Path().apply {
            moveTo(b0.x, b0.y); lineTo(b0.x + 0.4f * U, b0.y - alto + 1f * U)
            for (j in 1..8) lineTo(b0.x + (b1.x - b0.x) * j / 8f, b0.y - alto + (azar(7960, j) * 1.2f - 0.3f) * U - (j / 8f) * 1f * U)
            lineTo(b1.x, b0.y); close()
        }
        drawPath(p, t.c(SECANTE))
        drawPath(p, t.s(0.12f), style = Stroke(0.5f * u))
        drawLine(t.b(0.5f), Offset(b0.x + 1f * U, b0.y - alto + 1.2f * U), Offset(b1.x - 1f * U, b0.y - alto + 0.2f * U), 0.7f * u)
        // Tres trazos cortos de tinta corrida (al revés, ilegibles), de largos distintos.
        listOf(Triple(8f, 4.2f, 9f), Triple(21f, 3.4f, 5f), Triple(30f, 5f, 12f)).forEach { (x, y, l) ->
            drawLine(t.c(VIOLETA_TINTA).copy(alpha = 0.45f), Offset(b0.x + x * U, b0.y - y * U), Offset(b0.x + (x + l) * U, b0.y - (y + 0.6f) * U), 0.9f * U, StrokeCap.Round)
        }
    }

    /** El recorte de periódico, ladeado, con el borde de arriba rasgado y los renglones que no se leen. */
    private fun DrawScope.recorte(s: SitioLibretaUrss, a: AireUrss, prof: Float) {
        val U = s.U
        val (b0, b1) = base(s, prof, 82f, 112f)
        val alto = 12f * U
        val t = s.tono(a, b0 + Offset(15f * U, -6f * U))
        rotate(5f, Offset((b0.x + b1.x) / 2f, b0.y)) {
            val p = Path().apply {
                moveTo(b0.x, b0.y); lineTo(b0.x, b0.y - alto)
                for (j in 1..10) lineTo(b0.x + (b1.x - b0.x) * j / 10f, b0.y - alto + (if (j % 2 == 0) 0f else 1.2f * U) * (0.5f + azar(7965, j)))
                lineTo(b1.x, b0.y); close()
            }
            drawPath(p, t.s(0.22f), alpha = 1f)
            translate(if (a.oscuro) 1.2f * U else -1.2f * U, -0.8f * U) { drawPath(p, t.c(P.PERIODICO)) }
            drawPath(bloquesUrss(Offset(b0.x + 1.2f * U, b0.y - alto + 3.6f * U), (b1.x - b0.x) * 0.42f, 1.1f * U, 7966, 4, 1.9f), t.c(mezcla(P.PERIODICO, P.NEGRO, 0.55f)).copy(alpha = 0.7f))
            drawPath(bloquesUrss(Offset(b0.x + (b1.x - b0.x) * 0.52f, b0.y - alto + 3.6f * U), (b1.x - b0.x) * 0.42f, 1.1f * U, 7967, 4, 1.9f), t.c(mezcla(P.PERIODICO, P.NEGRO, 0.55f)).copy(alpha = 0.7f))
        }
    }

    // ---------------------------------------------------------------- la tapa de delante

    /**
     * La tapa de delante con el lomo de percalina, el marco gofrado, la etiqueta escrita y la estrella. Va en la imagen cuando la
     * libreta está cerrada, y en cada dibujo mientras gira.
     */
    fun DrawScope.tapa(e: EstadoLibreta, s: SitioLibretaUrss, a: AireUrss, medidor: TextMeasurer) {
        val U = s.U; val u = density
        val T = s.tapa
        val f = forma(T, U)
        hule(s, a, f)
        // De noche, el reflejo de la bombilla en el hule, a la derecha.
        if (a.oscuro) {
            val bc = Offset(T.right - 12f * U, T.top + 108f * U)
            clipPath(f) { drawOval(Brush.radialGradient(listOf(P.LLAMA.copy(alpha = 0.22f), Color.Transparent), bc, 34f * U), bc - Offset(34f * U, 34f * U), Size(68f * U, 68f * U)) }
        }
        marco(s, a)
        // Las esquinas de fuera, gastadas: el hule se abrió y asoma el cartón claro.
        val gastado = Path().apply {
            addArc(Rect(T.right - 12f * U, T.top, T.right, T.top + 12f * U), -90f, 90f)
            addArc(Rect(T.right - 12f * U, T.bottom - 12f * U, T.right, T.bottom), 0f, 90f)
        }
        drawPath(gastado, s.tono(a, Offset(T.right, T.top)).c(mezcla(HULE, P.CARTON, 0.45f)), style = Stroke(1.4f * U))
        lomoTapa(s, a, f, if (a.oscuro) 0.3f else 0f)
        // De noche, el paño de la luna en la percalina del lomo de la tapa, hasta su costura con el hule: la misma tela, más clara y
        // fría, partida por la sombra del travesaño.
        if (a.oscuro) clipPath(s.lunaEn(SitioLibretaUrss.EN_CUADERNO)) { lomoTapa(s, a, f, 1f) }
        // La etiqueta pegada.
        etiqueta(e, s, a, medidor)
        // La estrella roja impresa (la del cuaderno de antes), un poco gastada.
        val ce = Offset(T.left + s.lomo + (T.width - s.lomo) / 2f, T.top + 126f * U)
        val te = s.tono(a, ce)
        val es = estrella(ce, 10f * U, 5, 0.42f)
        drawPath(es, te.c(P.ROJO))
        drawPath(es, te.c(mezcla(P.ROJO, P.NEGRO, 0.35f)), style = Stroke(0.7f * u))
        drawPath(es, TexturasLibretaUrss.hule(u))
        // Los filos: de día, arriba y a la izquierda con luz; de noche, el caliente del aplique a la derecha y el frío a la izquierda.
        if (!a.oscuro) {
            val tl = s.tono(a, T.topLeft + Offset(30f * U, 30f * U))
            drawLine(tl.b(0.55f), Offset(T.left + 3f * U, T.top + 0.5f * u), Offset(T.right - 6f * U, T.top + 0.5f * u), 1f * u)
            drawLine(tl.b(0.4f), Offset(T.left + 0.5f * u, T.top + 4f * U), Offset(T.left + 0.5f * u, T.bottom - 4f * U), 0.9f * u)
            drawLine(tl.s(0.4f), Offset(T.right - 0.5f * u, T.top + 6f * U), Offset(T.right - 0.5f * u, T.bottom - 6f * U), 1.3f * u)
            drawLine(tl.s(0.3f), Offset(T.left + 6f * U, T.bottom - 0.5f * u), Offset(T.right - 6f * U, T.bottom - 0.5f * u), 1.1f * u)
        } else {
            val td = s.tono(a, Offset(T.right, T.top + 110f * U))
            drawLine(td.filo(0.9f), Offset(T.right - 0.6f * u, T.top + 40f * U), Offset(T.right - 0.6f * u, T.bottom - 6f * U), 1.3f * u)
            drawLine(s.tono(a, Offset(T.left, T.center.y), luna = 0.6f).frio(0.7f), Offset(T.left + 0.6f * u, T.top + 3f * U), Offset(T.left + 0.6f * u, T.bottom - 3f * U), 1f * u)
        }
    }

    /**
     * El hule de la tapa con su luz: de día, de arriba a la izquierda a abajo a la derecha, con el brillo apagado del lado de la luz
     * (la ventana reflejada en el hule, ancha y sin borde: el grano la rompe); de noche, hondo en medio y caliente a la derecha bajo
     * el aplique (más abajo que arriba) y algo frío a la izquierda, del lado de la ventana.
     */
    private fun DrawScope.hule(s: SitioLibretaUrss, a: AireUrss, f: Path) {
        val U = s.U; val u = density
        val T = s.tapa
        if (!a.oscuro) {
            val cols = List(5) { j -> s.tono(a, Offset(T.left + T.width * j / 4f, T.top + T.height * j / 4f)).c(HULE) }
            drawPath(f, Brush.linearGradient(cols, T.topLeft, T.bottomRight))
            drawPath(f, Brush.linearGradient(listOf(Color(0xFFFFF6E0).copy(alpha = 0.14f), Color.Transparent, a.sombra(0.34f)), T.topLeft, Offset(T.right, T.bottom)))
            // (una franja ancha y blanda que baja por el tercio de la izquierda, bajo la etiqueta y junto al lomo, donde se ve el hule)
            val cb = Offset(T.left + T.width * 0.3f, T.top + T.height * 0.68f)
            val brillo = Color(0xFFF1F4EE)
            clipPath(f) {
                rotate(-64f, cb) {
                    scale(1.9f, 1f, cb) {
                        drawCircle(Brush.radialGradient(listOf(brillo.copy(alpha = 0.24f), brillo.copy(alpha = 0.1f), brillo.copy(alpha = 0f)), cb, 40f * U), 40f * U, cb)
                    }
                }
            }
        } else {
            val y = T.top + T.height * 0.62f
            val cols = List(7) { j -> s.tono(a, Offset(T.left + T.width * j / 6f, y), luna = 0.26f * (1f - j / 2f)).c(HULE) }
            drawPath(f, Brush.horizontalGradient(cols, T.left, T.right))
            drawPath(f, Brush.verticalGradient(listOf(a.sombra(0.4f), a.sombra(0f)), T.top, s.bombilla.y + 6f * U))
        }
        drawPath(f, TexturasLibretaUrss.hule(u), alpha = if (a.oscuro) 0.45f else 0.85f)
    }

    /**
     * El marco gofrado, hundido en el hule: la canal, con la sombra en la pared que da a la luz (arriba y a la izquierda de día; de
     * noche, del lado del aplique) y el filo claro en la de enfrente, que la recibe.
     */
    private fun DrawScope.marco(s: SitioLibretaUrss, a: AireUrss) {
        val U = s.U; val u = density
        val T = s.tapa
        val mr = Rect(T.left + s.lomo + 4f * U, T.top + 5f * U, T.right - 5f * U, T.bottom - 5f * U)
        val tl = s.tono(a, T.topLeft + Offset(30f * U, 30f * U))
        val radio = CornerRadius(3.5f * U)
        val dia = !a.oscuro
        val luzDe = if (dia) Offset(0.85f * u, 0.85f * u) else Offset(-0.7f * u, -0.6f * u)
        drawRoundRect(tl.c(mezcla(HULE, HULE_CANTO, 0.55f)), mr.topLeft, mr.size, radio, style = Stroke(1f * u))
        translate(-luzDe.x, -luzDe.y) { drawRoundRect(tl.s(if (dia) 0.6f else 0.5f), mr.topLeft, mr.size, radio, style = Stroke(if (dia) 1.3f * u else 1.1f * u)) }
        val filo = if (dia) tl.b(0.6f) else s.tono(a, Offset(T.right, T.top + 120f * U)).b(0.3f)
        translate(luzDe.x, luzDe.y) { drawRoundRect(filo, mr.topLeft, mr.size, radio, style = Stroke(if (dia) 1f * u else 0.8f * u)) }
    }

    /** La percalina del lomo en la tapa: más oscura, con su trama y el doblez redondo con luz; con [luna], de noche, a la luna. */
    private fun DrawScope.lomoTapa(s: SitioLibretaUrss, a: AireUrss, f: Path, luna: Float) {
        val U = s.U; val u = density
        val T = s.tapa
        val lomo = Rect(T.left, T.top, T.left + s.lomo, T.bottom)
        val tlo = s.tono(a, lomo.center, luna = luna)
        clipPath(f) {
            drawRect(Brush.horizontalGradient(listOf(tlo.c(mezcla(PERCALINA, Color.White, 0.14f)), tlo.c(PERCALINA), s.tono(a, lomo.center, luna = luna * 0.6f).c(mezcla(PERCALINA, Color.Black, 0.3f))), lomo.left, lomo.right), lomo.topLeft, lomo.size)
            drawRect(TexturasLibretaUrss.hule(u), lomo.topLeft, lomo.size, alpha = 0.6f)
        }
        drawLine(tlo.s(0.55f), Offset(lomo.right + 0.6f * u, T.top + 1f * U), Offset(lomo.right + 0.6f * u, T.bottom - 1f * U), 1.2f * u)
        drawLine(if (a.oscuro) tlo.frio(0.45f) else tlo.b(0.45f), Offset(lomo.left + 2.6f * U, T.top + 2f * U), Offset(lomo.left + 2.6f * U, T.bottom - 2f * U), 1.1f * u)
    }

    /**
     * La etiqueta de cartulina: el marco impreso doble, «ТЕТРАДЬ» arriba y, en los renglones impresos, a mano en tinta violeta el
     * nombre y la cuenta (en dos renglones si trae « · »). Las tintas se ajustan para leerse a 4.6 a 1 o más con la luz que tenga.
     */
    private fun DrawScope.etiqueta(e: EstadoLibreta, s: SitioLibretaUrss, a: AireUrss, medidor: TextMeasurer) {
        val U = s.U; val u = density
        val r = s.etiqueta
        val t = s.tono(a, r.center)
        val papel = if (a.oscuro) mezcla(t.c(ETIQUETA), t.l.etiqueta(ETIQUETA), 0.5f) else t.c(ETIQUETA)
        val papelLejos = if (a.oscuro) s.tono(a, Offset(r.left, r.top)).l.etiqueta(ETIQUETA) else s.tono(a, r.bottomRight).c(ETIQUETA)
        drawRect(t.s(0.3f), r.topLeft + Offset(if (a.oscuro) -0.8f * u else 0.8f * u, 1f * u), r.size)
        drawRect(Brush.linearGradient(listOf(if (a.oscuro) papelLejos else papel, if (a.oscuro) papel else papelLejos), r.topLeft, r.bottomRight), r.topLeft, r.size)
        drawRect(t.s(0.1f), Offset(r.left, r.bottom - 2f * U), Size(r.width, 2f * U))
        val fondo = mezcla(papel, papelLejos, 0.5f)
        val impreso = queSeLea(t.c(IMPRESO), fondo)
        val violeta = queSeLea(if (a.oscuro) mezcla(VIOLETA_TINTA, Color.Black, 0.25f) else VIOLETA_TINTA, fondo)
        // El marco doble impreso y los renglones.
        val m1 = r.deflate(2.6f * U); val m2 = r.deflate(4.4f * U)
        drawRect(impreso.copy(alpha = 0.8f), m1.topLeft, m1.size, style = Stroke(1f * u))
        drawRect(impreso.copy(alpha = 0.55f), m2.topLeft, m2.size, style = Stroke(0.5f * u))
        val renglones = Path().apply {
            listOf(21f, 21.9f).forEach { y -> moveTo(m2.left + 5f * U, r.top + y * U); lineTo(m2.right - 5f * U, r.top + y * U) }
            listOf(43.5f, 60.5f, 75f).forEach { y -> moveTo(m2.left + 4f * U, r.top + y * U); lineTo(m2.right - 4f * U, r.top + y * U) }
        }
        drawPath(renglones, impreso.copy(alpha = 0.5f), style = Stroke(0.5f * u))
        val o = a.oscuro
        texto(medidor, "ТЕТРАДЬ", Rect(m2.left + 4f * U, r.top + 6.5f * U, m2.right - 4f * U, r.top + 19.5f * U), P.LETRA, impreso, 11f, FontWeight.Normal, 2.5f, o)
        texto(medidor, e.nombre, Rect(m2.left + 3f * U, r.top + 23f * U, m2.right - 3f * U, r.top + 43f * U), LetraExtra.trazo, violeta, 19f, FontWeight.Bold, 0.3f, o)
        val partes = e.cuenta.split(" · ", limit = 2)
        if (partes.size == 2) {
            texto(medidor, partes[0], Rect(m2.left + 3f * U, r.top + 45f * U, m2.right - 3f * U, r.top + 60f * U), LetraExtra.trazo, violeta, 15f, FontWeight.Bold, 0.3f, o)
            texto(medidor, partes[1], Rect(m2.left + 3f * U, r.top + 61.5f * U, m2.right - 3f * U, r.top + 74.5f * U), LetraExtra.trazo, violeta, 14f, FontWeight.Bold, 0.3f, o)
        } else {
            texto(medidor, e.cuenta, Rect(m2.left + 3f * U, r.top + 45f * U, m2.right - 3f * U, r.top + 60f * U), LetraExtra.trazo, violeta, 15f, FontWeight.Bold, 0.3f, o)
        }
        if (o) drawLine(s.tono(a, Offset(r.right, r.center.y + 10f * U)).filo(0.7f), Offset(r.right, r.top + 1f * U), Offset(r.right, r.bottom - 1f * U), 0.9f * u)
    }

    // ---------------------------------------------------------------- el listón del atril

    /** El listón de contrachapado del atril, delante del pie del cuaderno: la cara, el canto de arriba y las capas en las puntas. */
    fun DrawScope.liston(s: SitioLibretaUrss, a: AireUrss) {
        val U = s.U; val u = density
        val L = s.liston
        val arriba = Rect(L.left, L.top, L.right, L.top + 3f * U)
        val cara = Rect(L.left, arriba.bottom, L.right, L.bottom)
        val cols = List(7) { j ->
            val x = L.left + L.width * j / 6f
            s.tono(a, Offset(x, cara.center.y), luna = if (a.oscuro) (0.4f * (1f - j / 2f)).coerceAtLeast(0f) else 0f).c(RinconLibretaUrss.CONTRA)
        }
        drawRect(Brush.horizontalGradient(cols, L.left, L.right), cara.topLeft, cara.size)
        drawRect(TexturasUrss.vetaH(u), cara.topLeft, cara.size, alpha = 0.22f)
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, a.sombra(if (a.oscuro) 0.3f else 0.18f)), cara.top, cara.bottom), cara.topLeft, cara.size)
        val ta = s.tono(a, arriba.center)
        drawRect(Brush.horizontalGradient(cols.map { mezcla(it, Color.White, if (a.oscuro) 0.06f else 0.22f) }, L.left, L.right), arriba.topLeft, arriba.size)
        // La sombra del cuaderno en el canto de arriba, y el filo de luz donde el canto se vuelve cara.
        drawRect(ta.s(if (a.oscuro) 0.5f else 0.3f), Offset(s.tapa.left - 1f * U, arriba.top), Size(s.tapa.width + s.v.x + 2f * U, 1.6f * U))
        drawLine(ta.b(0.6f), Offset(L.left, arriba.bottom), Offset(L.right, arriba.bottom), 0.8f * u)
        // Las capas en las dos puntas.
        listOf(L.left, L.right - 2.4f * U).forEach { x ->
            val tc = s.tono(a, Offset(x, cara.center.y))
            drawRect(tc.c(mezcla(RinconLibretaUrss.CONTRA, RinconLibretaUrss.CONTRA_CAPA, 0.3f)), Offset(x, L.top), Size(2.4f * U, L.height))
            for (k in 1..3) drawLine(tc.c(RinconLibretaUrss.CONTRA_CAPA).copy(alpha = 0.8f), Offset(x, L.top + L.height * k / 4f), Offset(x + 2.4f * U, L.top + L.height * k / 4f), 0.5f * u)
        }
        if (a.oscuro) {
            drawLine(s.tono(a, Offset(L.right, cara.center.y)).filo(0.9f), Offset(L.right, L.top), Offset(L.right, L.bottom), 1f * u)
            drawLine(s.tono(a, Offset(L.left, L.center.y), luna = 0.6f).frio(0.9f), Offset(L.left, L.top), Offset(L.left, L.bottom), 1f * u)
        }
    }

    // ---------------------------------------------------------------- al abrirse

    /**
     * Mientras se abre: encima de la imagen, la primera hoja (la cuadrícula, el margen rojo a la derecha, la letra violeta que no se
     * lee y el secante suelto) y la tapa que gira sobre el lomo, cada vez más en sombra, con su sombra en la hoja; delante, el listón.
     */
    fun DrawScope.abriendo(e: EstadoLibreta, s: SitioLibretaUrss, a: AireUrss, medidor: TextMeasurer, ab: Float) {
        val U = s.U; val u = density
        val T = s.tapa; val H = s.hojas
        val t = s.tono(a, T.center)
        val f = forma(T, U)
        drawPath(f, t.c(CANTO))
        drawRect(t.c(HOJA), H.topLeft, H.size)
        drawRect(TexturasLibretaUrss.cuadricula(u, 5f), H.topLeft, H.size)
        drawLine(t.c(MARGEN), Offset(H.right - 16f * U, H.top), Offset(H.right - 16f * U, H.bottom), 0.9f * u)
        val letra = Path().apply {
            for (j in 0 until 8) {
                val y = H.top + 16f * U + j * 15f * U
                if (y > H.bottom - 30f * U) break
                val fin = H.right - (if (j % 3 == 2) 62f else 22f) * U
                var x = H.left + 18f * U; var k = 0
                moveTo(x, y)
                while (x < fin) { x += (2.6f + 1.2f * azar(7970 + j, k)) * U; lineTo(x, y + (if (k % 2 == 0) -2.4f else 0.4f) * U); k++ }
            }
        }
        drawPath(letra, t.c(VIOLETA_TINTA).copy(alpha = 0.75f), style = Stroke(0.8f * u))
        rotate(-6f, Offset(H.left + 40f * U, H.bottom - 22f * U)) {
            drawRect(t.c(SECANTE), Offset(H.left + 12f * U, H.bottom - 34f * U), Size(60f * U, 26f * U))
        }
        val sx = 1f - ab
        if (sx > 0.02f) {
            drawRect(Brush.horizontalGradient(listOf(a.sombra(0.4f * ab), Color.Transparent), T.left + T.width * sx, T.left + T.width * sx + 18f * U),
                Offset(T.left + T.width * sx, H.top), Size(18f * U, H.height))
            scale(sx, 1f, Offset(T.left, T.center.y)) {
                tapa(e, s, a, medidor)
                drawPath(f, Color.Black.copy(alpha = 0.45f * ab))
            }
        }
        liston(s, a)
    }
}
