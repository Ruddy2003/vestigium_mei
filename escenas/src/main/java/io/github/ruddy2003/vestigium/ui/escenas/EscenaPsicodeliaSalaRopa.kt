package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.curva
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono

/**
 * Lo que la gente dejó en la barandilla mientras baila, cada prenda distinta: una **chaqueta de ante** con flecos, un **chaquetón** marino
 * cruzado, y en el poste un **sombrero** de fieltro y una **bufanda larga** a rayas. Entre la chaqueta y el chaquetón queda el hueco por el
 * que se ve el escenario. Cada una con su filo tibio del lado de la mesa y su filo de color del lado de la pared.
 */
internal object RopaSala {
    private val ATRAS = CamaraSala.ATRAS

    /** Qué hay esta hora: al abrir, solo la chaqueta; a las nueve, todo; al final, se han llevado la chaqueta y el sombrero. La última noche, en el sitio de la chaqueta están las sillas. */
    fun chaqueta(v: VistaSala) = v.h < 25.3f && v.dia != "cierra_sutter"
    fun chaqueton(v: VistaSala) = v.h >= 20.5f
    fun sombrero(v: VistaSala) = v.h >= 20.8f && v.h < 25.3f
    fun bufanda(v: VistaSala) = v.h >= 20.8f

    fun DrawScope.ropa(v: VistaSala) {
        if (chaqueta(v)) deAnte(v, -2.5f)
        if (v.lluvia) paraguas(v, -1.93f)
        if (chaqueton(v)) marinero(v, -1.45f)
        if (bufanda(v)) bufanda(v, GaleriaSala.X_POSTE)
        if (sombrero(v)) sombrero(v, GaleriaSala.X_POSTE)
    }

    /** Una prenda doblada sobre el pasamanos en [x]: sus puntos, a lo ancho (en fracciones de [ancho]) y hacia abajo (en metros). */
    private class Tela(val v: VistaSala, val x: Float, val ancho: Float) {
        private val z = v.r.borde - 0.11f; private val y = v.r.pasamanos + 0.045f
        fun q(a: Float, b: Float): Offset = CamaraSala.p(x + a * ancho, y - b, z)
        val w = V3(x, y - 0.35f, z)
        /** El color a lo ancho: a la izquierda, en sombra; a la derecha, el lado de la mesa. */
        fun pincel(color: Color): Brush = Brush.horizontalGradient(0f to v.c(w, color, V3(-0.85f, 0.1f, -0.5f)), 0.4f to v.c(w, color, V3(0f, 0f, -1f)), 0.8f to v.c(w, color, V3(0.62f, 0.15f, -0.75f)), 1f to v.c(w, color, V3(0.95f, 0.2f, -0.2f)), startX = q(-0.5f, 0f).x, endX = q(0.55f, 0f).x)
        fun plano(color: Color): Color = v.c(w, color, V3(0.25f, 0f, -0.97f))
        fun DrawScope.pinta(p: Path, color: Color) = if (v.tinta) drawPath(p, plano(color)) else drawPath(p, pincel(color))
        fun DrawScope.pliegue(l: List<Offset>, k: Float = 1f) { if (!v.tinta) { drawPath(curva(l), VistaSala.SOMBRA.copy(alpha = 0.42f * k), style = Stroke(1.5f, cap = StrokeCap.Round)); drawPath(curva(l.map { it + Offset(1.1f, 0f) }), v.filoTibio.copy(alpha = 0.16f * k), style = Stroke(0.8f, cap = StrokeCap.Round)) } else drawPath(curva(l), ColorPsicodelia.NEGRO.copy(alpha = 0.6f), style = Stroke(0.8f)) }
        /** Los dos filos: el de la pared, por arriba y por la izquierda; el de la mesa, por la derecha. */
        fun DrawScope.filos(arriba: List<Offset>, derecha: List<Offset>) { if (v.tinta) return
            drawPath(curva(arriba), v.filo, style = Stroke(1.1f, cap = StrokeCap.Round)); drawPath(curva(derecha), v.filoTibio.copy(alpha = 0.55f), style = Stroke(0.9f, cap = StrokeCap.Round)) }
        /** Las noches de lluvia: el charco que deja en las tablas. */
        fun DrawScope.gotea() { if (!v.lluvia || v.tinta) return
            val o = CamaraSala.p(x, 0f, z - 0.1f); val u = ancho * CamaraSala.k(V3(x, 0f, z)); drawOval(VistaSala.SOMBRA.copy(alpha = 0.55f), o + Offset(-0.62f * u, -0.09f * u), Size(1.24f * u, 0.2f * u)); with(v) { derrame(o + Offset(0.08f * u, 0f), 0.42f * u, 0.06f * u, ColorSala.DE_LA_PARED, 0.5f * fPared) } }
        /** Y la tela, empapada: de media prenda hasta [bajo], cada vez más oscura; y dos brillos largos, uno por hombro, que caen con ella. */
        fun DrawScope.mojada(cuerpo: Path, bajo: Float) { if (!v.lluvia || v.tinta) return
            clipPath(cuerpo) { drawRect(Brush.verticalGradient(0f to VistaSala.SOMBRA.copy(alpha = 0f), 0.55f to VistaSala.SOMBRA.copy(alpha = 0.34f), 1f to VistaSala.SOMBRA.copy(alpha = 0.68f), startY = q(0f, 0.3f * bajo).y, endY = q(0f, bajo).y), size = VistaSala.TODO)
                for ((a, b0, b1) in listOf(Triple(-0.26f, 0.3f * bajo, 0.8f * bajo), Triple(0.33f, 0.12f * bajo, 0.86f * bajo))) { val l = curva(listOf(q(a, b0), q(1.1f * a, 0.5f * (b0 + b1)), q(1.18f * a, b1))); drawPath(l, ColorSala.DE_LA_PARED.copy(alpha = 0.2f), style = Stroke(3f, cap = StrokeCap.Round)); drawPath(l, Color(0xFFFFDCE4).copy(alpha = 0.42f), style = Stroke(1f, cap = StrokeCap.Round)) } } }
    }

    /** La chaqueta de ante: el canesú con sus flecos, los del bajo y la manga que cuelga, con los suyos. */
    private fun DrawScope.deAnte(v: VistaSala, x: Float) = with(Tela(v, x, 0.5f)) {
        val ante = if (v.tinta) ColorSala.EN_MAGENTA else ColorSala.ANTE; val oscuro = if (v.tinta) ante else lerp(ColorSala.ANTE, ColorSala.FIELTRO, 0.35f)
        gotea()
        // Las dos mangas, caídas a los lados, con su hilera de flecos.
        for (s in listOf(-1f, 1f)) { val b = if (s > 0f) 0.62f else 0.5f; pinta(Path().apply { moveTo(q(0.34f * s, 0f)); curva(q(0.6f * s, 0.03f), q(0.68f * s, 0.12f), q(0.7f * s, 0.24f)); lineTo(q(0.76f * s, b)); lineTo(q(0.56f * s, b + 0.02f)); lineTo(q(0.44f * s, 0.2f)); close() }, oscuro)
            for (i in 0..7) { val t = i / 7f; val a = q((0.69f + 0.06f * t) * s, 0.16f + (b - 0.2f) * t); drawLine(plano(ante), a, a + Offset(1.8f * s, 6f), 0.9f) } }
        val cuerpo = Path().apply { moveTo(q(-0.5f, 0.01f)); curva(q(-0.24f, -0.05f), q(0.2f, -0.05f), q(0.48f, 0.01f)); curva(q(0.46f, 0.2f), q(0.44f, 0.36f), q(0.5f, 0.56f)); curva(q(0.2f, 0.6f), q(-0.2f, 0.56f), q(-0.52f, 0.59f)); curva(q(-0.46f, 0.36f), q(-0.48f, 0.2f), q(-0.5f, 0.01f)); close() }
        for (i in 0..15) { val a = -0.5f + i / 15f; drawLine(plano(if (i % 2 == 0) ante else oscuro), q(a, 0.55f), q(a + 0.012f * (i % 3 - 1), 0.68f + 0.012f * (i * 5 % 4)), 1.5f) }
        pinta(cuerpo, ante)
        pliegue(listOf(q(-0.22f, 0.26f), q(-0.26f, 0.42f), q(-0.24f, 0.56f))); pliegue(listOf(q(0.12f, 0.26f), q(0.18f, 0.42f), q(0.14f, 0.56f))); pliegue(listOf(q(-0.38f, 0.3f), q(-0.4f, 0.5f)), k = 0.7f)
        // El cuello, y el canesú con sus flecos.
        pinta(Path().apply { moveTo(q(-0.49f, 0.01f)); curva(q(-0.24f, -0.05f), q(0.2f, -0.05f), q(0.47f, 0.01f)); lineTo(q(0.46f, 0.16f)); curva(q(0.2f, 0.21f), q(-0.2f, 0.21f), q(-0.48f, 0.16f)); close() }, oscuro)
        for (i in 0..13) { val a = -0.46f + 0.92f * i / 13f; val b = 0.165f + 0.03f * (1f - 4.4f * a * a); drawLine(if (v.tinta) ColorPsicodelia.NEGRO else plano(lerp(ColorSala.ANTE, Color.White, 0.12f)), q(a, b), q(a + 0.01f, b + 0.09f + 0.012f * (i % 3)), 0.9f) }
        pinta(Path().apply { moveTo(q(-0.2f, -0.035f)); curva(q(-0.12f, -0.1f), q(0.12f, -0.1f), q(0.2f, -0.035f)); lineTo(q(0.16f, 0.05f)); curva(q(0.08f, 0.02f), q(-0.08f, 0.02f), q(-0.16f, 0.05f)); close() }, if (v.tinta) ante else lerp(ColorSala.ANTE, Color.White, 0.1f))
        mojada(cuerpo, 0.6f)
        filos(listOf(q(-0.5f, 0.015f), q(-0.24f, -0.035f), q(0.2f, -0.035f), q(0.48f, 0.015f)), listOf(q(0.47f, 0.05f), q(0.45f, 0.3f), q(0.49f, 0.55f)))
    }

    /** El chaquetón marino: pesado, cruzado, con su cuello ancho vuelto y sus dos filas de botones. */
    private fun DrawScope.marinero(v: VistaSala, x: Float) = with(Tela(v, x, 0.52f)) {
        val oscuro = lerp(ColorSala.MARINO, Color.Black, 0.25f); gotea()
        pinta(Path().apply { moveTo(q(-0.4f, 0.02f)); lineTo(q(-0.66f, 0.16f)); lineTo(q(-0.7f, 0.58f)); lineTo(q(-0.5f, 0.6f)); lineTo(q(-0.44f, 0.24f)); close() }, oscuro)
        val cuerpo = Path().apply { moveTo(q(-0.5f, 0.02f)); curva(q(-0.2f, -0.07f), q(0.22f, -0.07f), q(0.5f, 0.02f)); curva(q(0.52f, 0.3f), q(0.5f, 0.5f), q(0.55f, 0.74f)); curva(q(0.2f, 0.79f), q(-0.2f, 0.74f), q(-0.54f, 0.78f)); curva(q(-0.5f, 0.5f), q(-0.5f, 0.3f), q(-0.5f, 0.02f)); close() }; pinta(cuerpo, ColorSala.MARINO)
        pliegue(listOf(q(-0.3f, 0.3f), q(-0.34f, 0.55f), q(-0.3f, 0.75f))); pliegue(listOf(q(0.32f, 0.34f), q(0.38f, 0.55f), q(0.34f, 0.74f))); pliegue(listOf(q(0.02f, 0.22f), q(0.04f, 0.5f), q(0.02f, 0.76f)), k = 0.8f)
        // El cuello vuelto, de solapas anchas, y los botones.
        for ((s, k) in listOf(-1f to 0.1f, 1f to 0.24f)) pinta(poligono(listOf(q(0f, -0.03f), q(0.4f * s, -0.02f), q(0.42f * s, 0.12f), q(0.2f * s, 0.13f), q(0.24f * s, 0.2f), q(0.02f, 0.27f))), lerp(ColorSala.MARINO, Color.White, k * 0.5f))
        for (b in listOf(0.34f, 0.46f, 0.58f)) for (a in listOf(-0.13f, 0.2f)) { drawCircle(if (v.tinta) ColorPsicodelia.PAPEL else plano(ColorSala.APARATO), 1.5f, q(a, b)); if (!v.tinta) drawCircle(plano(ColorSala.METAL), 0.6f, q(a, b) + Offset(0.4f, -0.4f)) }
        drawPath(poligono(q(0.24f, 0.5f), q(0.44f, 0.485f), q(0.445f, 0.52f), q(0.245f, 0.535f)), if (v.tinta) ColorPsicodelia.NEGRO else plano(oscuro))
        mojada(cuerpo, 0.76f)
        filos(listOf(q(-0.5f, 0.025f), q(-0.2f, -0.05f), q(0.22f, -0.05f), q(0.5f, 0.025f)), listOf(q(0.5f, 0.06f), q(0.51f, 0.4f), q(0.54f, 0.72f)))
    }

    /** La bufanda, larga, echada por el poste: dos caídas desiguales, a rayas, con sus flecos. */
    private fun DrawScope.bufanda(v: VistaSala, x: Float) = with(Tela(v, x, 1f)) {
        fun caida(a0: Float, a1: Float, desde: Float, largo: Float, tuerce: Float) { fun e(t: Float, b: Float) = q(a0 + (a1 - a0) * t + tuerce * b * b, b)
            for (i in 0..4) drawLine(plano(ColorSala.BUFANDA), e(0.08f + 0.21f * i, largo - 0.02f), e(0.06f + 0.22f * i, largo + 0.055f), 1f)
            val ns = 8; pinta(poligono((0..ns).map { e(0f, desde + (largo - desde) * it / ns) } + (ns downTo 0).map { e(1f, desde + (largo - desde) * it / ns) }), ColorSala.BUFANDA)
            var b = desde + 0.07f; var i = 0; while (b < largo - 0.05f) { drawPath(poligono(e(0f, b), e(1f, b), e(1f, b + 0.05f), e(0f, b + 0.05f)), if (v.tinta) ColorPsicodelia.MAGENTA else plano(if (i % 2 == 0) ColorSala.GRANATE else ColorSala.NARANJA)); b += 0.12f; i++ }
            if (!v.tinta) { drawLine(v.filoTibio.copy(alpha = 0.6f), e(1f, desde), e(1f, largo), 0.8f); drawLine(VistaSala.SOMBRA.copy(alpha = 0.35f), e(0.4f, desde), e(0.45f, largo), 1f) } }
        caida(-0.12f, 0.0f, 0f, 0.74f, -0.05f); caida(-0.01f, 0.12f, -0.02f, 0.52f, 0.06f)
        pinta(Path().apply { moveTo(q(-0.13f, 0.03f)); curva(q(-0.12f, -0.09f), q(0.12f, -0.09f), q(0.135f, 0.02f)); curva(q(0.08f, 0.07f), q(-0.06f, 0.08f), q(-0.13f, 0.03f)); close() }, ColorSala.BUFANDA)
        if (!v.tinta) drawPath(curva(listOf(q(-0.12f, 0f), q(0f, -0.055f), q(0.12f, -0.005f))), v.filo, style = Stroke(1f, cap = StrokeCap.Round))
    }

    /** El sombrero de fieltro, de ala ancha, en la bola del poste: el ala vista desde arriba, la copa hundida y su cinta. */
    private fun DrawScope.sombrero(v: VistaSala, x: Float) = with(v) {
        val y = r.pasamanos + 0.17f; val z = r.borde - 0.01f; val w = V3(x, y, z); val k = CamaraSala.k(w); val o = CamaraSala.p(w); val color = ColorSala.FIELTRO; fun q(a: Float, b: Float) = o + Offset(a * k, -b * k)
        val claro = c(w, color, V3(0.75f, 0.6f, -0.2f)); val medio = c(w, color, V3(0f, 0.5f, -0.86f)); val oscuro = c(w, color, V3(-0.9f, 0.1f, -0.3f))
        fun pinta(p: Path, k0: Float = 0f) = if (tinta) drawPath(p, ColorPsicodelia.BERMELLON) else drawPath(p, Brush.horizontalGradient(listOf(oscuro, medio, lerp(claro, medio, k0)), startX = q(-0.2f, 0f).x, endX = q(0.21f, 0f).x))
        val ala = Path().apply { moveTo(q(-0.22f, 0.0f)); curva(q(-0.18f, -0.09f), q(0.16f, -0.1f), q(0.22f, -0.01f)); curva(q(0.17f, 0.06f), q(-0.15f, 0.07f), q(-0.22f, 0.0f)); close() }; pinta(ala)
        if (!tinta) drawPath(curva(listOf(q(-0.21f, 0.01f), q(-0.1f, 0.05f), q(0.1f, 0.047f), q(0.21f, 0f))), filo, style = Stroke(1f, cap = StrokeCap.Round))
        pinta(Path().apply { moveTo(q(-0.115f, 0f)); curva(q(-0.11f, 0.1f), q(-0.1f, 0.17f), q(-0.06f, 0.165f)); curva(q(-0.02f, 0.13f), q(0.02f, 0.13f), q(0.06f, 0.165f)); curva(q(0.1f, 0.17f), q(0.11f, 0.1f), q(0.115f, 0f)); curva(q(0.06f, -0.04f), q(-0.06f, -0.04f), q(-0.115f, 0f)); close() }, 0.2f)
        drawPath(Path().apply { moveTo(q(-0.115f, 0f)); curva(q(-0.06f, -0.04f), q(0.06f, -0.04f), q(0.115f, 0f)); lineTo(q(0.112f, 0.04f)); curva(q(0.06f, 0f), q(-0.06f, 0f), q(-0.112f, 0.04f)); close() }, if (tinta) ColorPsicodelia.NEGRO else c(w, ColorSala.GRANATE, V3(0.4f, 0.2f, -0.9f)))
        if (!tinta) { drawPath(curva(listOf(q(-0.1f, 0.12f), q(-0.06f, 0.167f), q(0f, 0.135f), q(0.06f, 0.167f), q(0.1f, 0.12f))), filo, style = Stroke(1f, cap = StrokeCap.Round)); drawPath(curva(listOf(q(0.1f, 0.13f), q(0.115f, 0.05f), q(0.116f, 0.01f))), filoTibio, style = Stroke(0.9f, cap = StrokeCap.Round)); drawPath(curva(listOf(q(0.06f, -0.075f), q(0.17f, -0.06f), q(0.22f, -0.01f))), filoTibio, style = Stroke(0.9f, cap = StrokeCap.Round)) }
        else drawPath(ala, ColorPsicodelia.NEGRO, style = Stroke(0.8f, join = StrokeJoin.Round))
    }

    /** El paraguas de las noches de lluvia, negro y con mango de madera, apoyado en el hueco: gotea en su propio charco. */
    private fun DrawScope.paraguas(v: VistaSala, x: Float) = with(v) {
        val z = r.borde - 0.2f; val pie = V3(x - 0.06f, 0f, z - 0.12f); val alto = V3(x + 0.02f, 0.86f, z + 0.08f); val a = CamaraSala.p(pie); val b = CamaraSala.p(alto); val k = CamaraSala.k(pie); val u = (b - a) / (b - a).getDistance(); val n = Offset(-u.y, u.x); val l = (b - a).getDistance()
        fun q(t: Float, d: Float) = a + u * (l * t) + n * (d * k)
        val negro = Color(0xFF2E2A2C); val w = V3(x, 0.45f, z)
        apaga(a, 20f, 5f, 0.7f); derrame(a + Offset(1f, 1f), 13f, 2.6f, ColorSala.DE_LA_PARED, 0.55f * fPared)
        val tela = poligono(listOf(q(0.06f, 0f), q(0.16f, -0.03f), q(0.5f, -0.07f), q(0.74f, -0.055f), q(0.78f, 0f), q(0.74f, 0.055f), q(0.5f, 0.07f), q(0.16f, 0.03f)))
        if (tinta) drawPath(tela, ColorPsicodelia.MAGENTA) else drawPath(tela, Brush.linearGradient(listOf(c(w, negro, V3(-0.9f, 0f, -0.3f)), c(w, negro, V3(0.2f, 0f, -1f)), c(w, lerp(negro, ColorSala.METAL, 0.45f), V3(0.95f, 0.1f, -0.2f))), q(0.5f, 0.08f), q(0.5f, -0.08f)))
        for (d in listOf(-0.025f, 0.02f)) drawLine(if (tinta) ColorPsicodelia.NEGRO else filoTibio.copy(alpha = 0.35f), q(0.14f, 0.4f * d), q(0.74f, d), 0.7f)
        drawLine(c(w, ColorSala.METAL, ATRAS), a, q(0.08f, 0f), 1.3f); drawPath(curva(listOf(q(0.77f, 0f), q(0.95f, 0f), q(1.03f, -0.035f), q(1.02f, -0.095f), q(0.95f, -0.11f))), c(alto, lerp(ColorSala.MADERA, ColorSala.NARANJA, 0.25f), V3(0.6f, 0.4f, -0.7f)), style = Stroke(2.6f, cap = StrokeCap.Round))
    }

    /** El chal granate que alguien echa en el respaldo de la silla cuando ya hace calor; [q], los puntos de la silla. */
    fun DrawScope.chal(v: VistaSala, q: (Float, Float, Float) -> V3) = with(v) {
        fun p(x: Float, y: Float, d: Float = 0f) = CamaraSala.p(q(x, y, 0.2f * (y / 0.9f) + 0.06f - d))
        val w = q(0f, 0.7f, 0.1f)
        val forma = Path().apply { moveTo(p(-0.23f, 0.92f)); curva(p(-0.1f, 0.96f), p(0.1f, 0.96f), p(0.23f, 0.92f)); lineTo(p(0.21f, 0.6f)); lineTo(p(0.02f, 0.46f)); lineTo(p(-0.2f, 0.62f)); close() }
        if (tinta) drawPath(forma, ColorPsicodelia.MAGENTA) else drawPath(forma, Brush.horizontalGradient(listOf(c(w, ColorSala.GRANATE, V3(-0.6f, 0f, -0.8f)), c(w, ColorSala.GRANATE, V3(0.8f, 0.2f, -0.6f))), startX = p(-0.23f, 0.8f).x, endX = p(0.23f, 0.8f).x))
        // Los dobleces, que caen hacia el pico, y los flecos.
        for ((x0, x1) in listOf(-0.13f to -0.05f, 0f to 0.02f, 0.13f to 0.08f)) drawPath(curva(listOf(p(x0, 0.93f), p((x0 + x1) / 2f, 0.75f), p(x1, 0.55f))), if (tinta) ColorPsicodelia.NEGRO else VistaSala.SOMBRA.copy(alpha = 0.4f), style = Stroke(1.4f, cap = StrokeCap.Round))
        for (i in 0..11) { val t = i / 11f; val a = if (t < 0.5f) p(-0.2f + 0.44f * t, 0.62f - 0.32f * t) else p(0.02f + 0.38f * (t - 0.5f), 0.46f + 0.28f * (t - 0.5f)); drawLine(c(w, ColorSala.GRANATE, V3(0.4f, 0f, -0.9f)), a, a + Offset(0.4f, 5f), 0.9f) }
        if (!tinta) drawPath(curva(listOf(p(-0.22f, 0.925f), p(0f, 0.955f), p(0.22f, 0.925f))), filo, style = Stroke(1f, cap = StrokeCap.Round))
    }

    private fun Path.moveTo(q: Offset) = moveTo(q.x, q.y)
    private fun Path.lineTo(q: Offset) = lineTo(q.x, q.y)
    private fun Path.curva(a: Offset, b: Offset, c: Offset) = cubicTo(a.x, a.y, b.x, b.y, c.x, c.y)
}
