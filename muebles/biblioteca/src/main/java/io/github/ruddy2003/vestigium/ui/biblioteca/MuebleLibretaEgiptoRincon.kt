package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.CornerRadius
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
import androidx.compose.ui.graphics.drawscope.translate
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.ACACIA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.ACACIA_HONDA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.ACACIA_LUZ
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.ADOBE
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.AZUL
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.BARRO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.CAL
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.CAL_HONDA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.CAL_LUZ
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.JUNCO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.LINO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.LLAMA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.NEGRO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.OCRE
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.PAPIRO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.ROJO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaEgipto.TIERRA
import io.github.ruddy2003.vestigium.ui.ideario.contornoIrregular
import io.github.ruddy2003.vestigium.ui.ideario.mancha
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.ideario.vetas
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas

/**
 * El rincón de la libreta de Egipto, salvo el papiro: el muro de cal con su paño de luz, la banda y el zócalo ocre del Ideario,
 * la repisa corrida con lo que guarda, el suelo de tierra con la estera de junco, la mesa baja de acacia (tablero, canto, faldón
 * con su banda de colores y patas), la caja de juncos con papiros en blanco y la lámpara de barro en su pie.
 */
internal object RinconLibretaEgipto {

    /**
     * El color de [col] en el paño de la puerta ([f]: 1 en el paño, menos en la penumbra): al sol. El paño solo se pinta de día;
     * la rama de noche (con `lunaLibretaEgipto`) quedó sin uso desde la primera vuelta.
     */
    fun LuzLibretaEgipto.enPano(col: Color, p: Offset, f: Float, sol: Float = 1f): Color =
        if (oscuro) mezcla(c(col, p, sol, pano = false), lunaLibretaEgipto(col), 1.1f * LuzLibretaEgipto.LUNA * f * sol)
        else mezcla(c(col, p, sol, pano = false), alSol(col), LuzLibretaEgipto.SOL * f * sol)

    /**
     * Lo que lleva un solo color de lado a lado (pinceladas, vetas, festones): de día, con el color de [p]; de noche, por tiras,
     * cada una con la luz de su sitio (si no, la veta tomada junto a la lámpara se vería clara en el lado de la luna).
     */
    fun DrawScope.porTiras(l: LuzLibretaEgipto, p: Offset, pintar: DrawScope.(Offset) -> Unit) {
        if (!l.oscuro) { pintar(p); return }
        val n = 10
        for (i in 0 until n) {
            val a = l.s.w * i / n; val b = l.s.w * (i + 1) / n
            clipRect(a, 0f, b, l.s.h) { pintar(Offset((a + b) / 2f, p.y)) }
        }
    }

    /** Una sombra blanda: [forma] corrida ([dx], [dy]) en dos capas, la de fuera más corrida y más tenue. */
    fun DrawScope.sombraBlanda(forma: Path, dx: Float, dy: Float, color: Color) {
        translate(dx * 1.5f, dy * 1.5f) { drawPath(forma, color.copy(alpha = color.alpha * 0.45f)) }
        translate(dx, dy) { drawPath(forma, color.copy(alpha = color.alpha * 0.65f)) }
    }

    // ---------------------------------------------------------------- el muro y el suelo

    fun DrawScope.muro(s: SitioLibretaEgipto, l: LuzLibretaEgipto) {
        paredes(s, l, 0f)
        // El paño de sol de la puerta, con su penumbra (de noche la luna no deja paño: enfría el lado izquierdo, blanda).
        if (!l.oscuro) {
            clipPath(s.pano(12f, s.sueloMuro)) { paredes(s, l, 0.3f) }
            clipPath(s.pano(5f, s.sueloMuro)) { paredes(s, l, 0.65f) }
            clipPath(s.pano(0f, s.sueloMuro)) { paredes(s, l, 1f) }
        }
        // El hollín de la lámpara en la cal: un penacho blando que sube de la llama y se abre bajo la repisa.
        val U = s.U; val x = s.llama.x; val y0 = s.llama.y - 6f * U
        for (k in 0 until 5) mancha(Offset(x - 0.8f * k * U, y0 - 9f * k * U), (4.5f + 3.2f * k) * U, NEGRO.copy(alpha = 0.13f - 0.012f * k))
        mancha(Offset(x - 3f * U, s.repisaBajo + 2f * U), 16f * U, NEGRO.copy(alpha = 0.1f))
        colgado(s, l)
        suelo(s, l)
    }

    /**
     * La cal, la banda y el zócalo, con sus grietas y el desconchón: con [f] en 0, con su luz; con [f] mayor, en el paño de la
     * puerta (el sol; solo de día), que se pinta encima recortado a él.
     */
    private fun DrawScope.paredes(s: SitioLibretaEgipto, l: LuzLibretaEgipto, f: Float) {
        val U = s.U; val w = s.w; val cx = s.cx
        val xp = cx - 150f * U
        fun capa(r: Rect, col: Color, vela: Float = 1f) {
            if (f == 0f) planoEgipto(l, r, col, vela = vela) else drawRect(l.enPano(col, Offset(xp, r.center.y), f), r.topLeft, r.size)
        }
        fun tono(col: Color, p: Offset, vela: Float = 1f) = if (f == 0f) l.c(col, p, vela = vela, pano = false) else l.enPano(col, p, f)
        // La cal, con sus pinceladas (de noche, la lámpara la alumbra algo menos que al tablero: queda su charco, no un día).
        val cal = Rect(0f, 0f, w, s.banda)
        capa(cal, CAL, VELA_CAL)
        porTiras(l, Offset(cx, 40f * U)) { pinceladas(cal, tono(CAL_HONDA, it, VELA_CAL), 7101, 30, U, 0.12f) }
        // La banda: ocre, azul, negro, rojo y negro, como la del Ideario.
        var y = s.banda
        for (i in 0 until 5) {
            val alto = BANDA_ALTO[i] * U
            capa(Rect(0f, y, w, y + alto), BANDA[i]); y += alto
        }
        // El zócalo ocre con sus festones pintados y su pie, más hondo.
        val zoc = Rect(0f, y, w, s.sueloMuro)
        capa(zoc, OCRE)
        porTiras(l, Offset(cx, zoc.center.y)) { pinceladas(zoc, tono(mezcla(OCRE, ACACIA_HONDA, 0.4f), it), 7202, 16, U, 0.1f) }
        val festones = Path()
        var x = cx - 12f * U - 24f * U * 9
        while (x < w + 12f * U) { festones.moveTo(x - 10f * U, y + 13f * U); festones.arcTo(Rect(x - 10f * U, y + 2.5f * U, x + 10f * U, y + 23.5f * U), 180f, 180f, false); x += 24f * U }
        porTiras(l, Offset(cx, y + 8f * U)) { drawPath(festones, tono(mezcla(OCRE, ROJO, 0.45f), it).copy(alpha = 0.6f), style = Stroke(0.9f * U)) }
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, l.sombra(0.3f)), s.sueloMuro - 9f * U, s.sueloMuro), Offset(0f, s.sueloMuro - 9f * U), Size(w, 9f * U))
        // Las grietas de la cal, con su labio de luz.
        val g = Path().apply {
            moveTo(cx - 128f * U, 0f); lineTo(cx - 124f * U, 9f * U); lineTo(cx - 127f * U, 15f * U); lineTo(cx - 121f * U, 24f * U); lineTo(cx - 122f * U, 31f * U)
            moveTo(cx - 124f * U, 9f * U); lineTo(cx - 115f * U, 12.5f * U)
            moveTo(cx + 58f * U, 55f * U); lineTo(cx + 63f * U, 57.5f * U); lineTo(cx + 66f * U, 56f * U); lineTo(cx + 71f * U, 59f * U)
        }
        porTiras(l, Offset(cx, 40f * U)) {
            translate(0.7f * U, 0.7f * U) { drawPath(g, tono(CAL_LUZ, it, VELA_CAL).copy(alpha = 0.7f), style = Stroke(0.7f * U)) }
            drawPath(g, mezcla(tono(CAL_HONDA, it, VELA_CAL), NEGRO, 0.5f).copy(alpha = 0.6f), style = Stroke(0.75f * U))
        }
        if (f == 0f) desconchon(s, l)
    }

    /**
     * Lo que cuelga de un taco de la pared, entre la repisa y el zócalo: el estuche de los cálamos (un canuto de junco con su
     * tapa) y la bolsita de lino del pigmento, atados al mismo cordel.
     */
    private fun DrawScope.colgado(s: SitioLibretaEgipto, l: LuzLibretaEgipto) {
        val U = s.U
        val taco = Offset(s.cx - 40f * U, 40f * U)
        val dx = if (l.oscuro) 2f * U else 4.5f * U
        // El estuche: un canuto ladeado que cuelga del cordel.
        val a = Offset(taco.x - 3f * U, taco.y + 7f * U); val b = Offset(taco.x - 7f * U, taco.y + 33f * U)
        drawLine(l.sombra(0.22f), Offset(a.x + dx, a.y + 1.5f * U), Offset(b.x + dx, b.y + 1.5f * U), 4.6f * U, StrokeCap.Round)
        drawLine(l.c(LINO, taco, 0.8f), taco, a, 0.9f * U)
        drawLine(l.c(LINO, taco, 0.8f), taco, Offset(taco.x + 4f * U, taco.y + 9f * U), 0.9f * U)
        drawLine(l.c(JUNCO, a, 0.85f), a, b, 4.2f * U, StrokeCap.Round)
        drawLine(l.c(mezcla(JUNCO, ACACIA_HONDA, 0.4f), a, 0.4f), Offset(a.x + 1.2f * U, a.y + 0.6f * U), Offset(b.x + 1.2f * U, b.y), 1.4f * U, StrokeCap.Round)
        drawLine(l.filo(0.5f, a), Offset(a.x - 1.2f * U, a.y + 1f * U), Offset(b.x - 1.2f * U, b.y - 1f * U), 0.7f * U)
        val m = Offset(a.x - 0.6f * U, a.y + 4f * U)
        drawLine(l.c(ROJO, a, 0.8f), Offset(m.x - 2.2f * U, m.y - 0.35f * U), Offset(m.x + 2.2f * U, m.y + 0.35f * U), 1.2f * U)
        drawLine(l.c(ACACIA_HONDA, a, 0.7f), Offset(a.x - 2f * U, a.y + 0.5f * U), Offset(a.x + 2f * U, a.y + 0.5f * U), 1.6f * U, StrokeCap.Round)
        drawLine(l.c(ACACIA_HONDA, a, 0.7f), Offset(a.x - 2.1f * U, a.y + 0.6f * U), Offset(a.x + 2.1f * U, a.y + 0.6f * U), 1.4f * U)
        // La bolsita del pigmento, de lino teñido de azul, atada al otro cabo: el cuello fruncido y el cuerpo, panzudo y arrugado.
        val c = Offset(taco.x + 4.5f * U, taco.y + 17f * U)
        val bolsa = Path().apply {
            moveTo(c.x - 1.4f * U, c.y - 6f * U); lineTo(c.x + 1.4f * U, c.y - 6f * U)
            cubicTo(c.x + 2f * U, c.y - 4f * U, c.x + 6.6f * U, c.y - 2f * U, c.x + 6f * U, c.y + 3.4f * U)
            cubicTo(c.x + 5.4f * U, c.y + 6.4f * U, c.x - 5.4f * U, c.y + 6.6f * U, c.x - 6f * U, c.y + 3f * U)
            cubicTo(c.x - 6.6f * U, c.y - 2f * U, c.x - 2f * U, c.y - 4f * U, c.x - 1.4f * U, c.y - 6f * U); close()
        }
        val tela = mezcla(LINO, AZUL, 0.55f)
        sombraBlanda(bolsa, dx, 1.2f * U, l.sombra(0.25f))
        drawPath(bolsa, Brush.horizontalGradient(listOf(l.c(tela, c, 0.95f), l.c(tela, c, 0.7f), l.c(tela, c, 0.3f)), c.x - 6.6f * U, c.x + 6.6f * U))
        val arrugas = Path().apply {
            moveTo(c.x - 1f * U, c.y - 3.6f * U); quadraticTo(c.x - 3.4f * U, c.y, c.x - 2.4f * U, c.y + 4.4f * U)
            moveTo(c.x + 1.2f * U, c.y - 3.4f * U); quadraticTo(c.x + 2.6f * U, c.y + 0.6f * U, c.x + 1.6f * U, c.y + 3.6f * U)
        }
        drawPath(arrugas, l.c(mezcla(tela, NEGRO, 0.35f), c, 0.5f).copy(alpha = 0.6f), style = Stroke(0.6f * U))
        drawLine(l.c(LINO, c, 0.8f), Offset(c.x - 2.2f * U, c.y - 4.6f * U), Offset(c.x + 2.2f * U, c.y - 4.6f * U), 1f * U, StrokeCap.Round)
        drawLine(l.filo(0.45f, c), Offset(c.x - 4.6f * U, c.y - 1f * U), Offset(c.x - 4.8f * U, c.y + 2.4f * U), 0.8f * U, StrokeCap.Round)
        // El taco de madera.
        drawCircle(l.sombra(0.3f), 1.9f * U, Offset(taco.x + 0.8f * U, taco.y + 0.8f * U))
        drawCircle(l.c(ACACIA_HONDA, taco, 0.8f), 1.7f * U, taco)
    }

    /** Donde se cayó la cal y asoma el adobe: los ladrillos con su mortero, la sombra del borde de la cal y su canto. */
    private fun DrawScope.desconchon(s: SitioLibretaEgipto, l: LuzLibretaEgipto) {
        val U = s.U
        val r = Rect(s.cx + 24f * U, 44f * U, s.cx + 58f * U, 62f * U)
        val hueco = contornoIrregular(r, 4417, 18, 0.24f)
        drawPath(hueco, l.c(ADOBE, r.center, vela = 0f, pano = false))
        if (l.oscuro) drawPath(hueco, l.charco(ADOBE, vela = VELA_CAL))
        clipPath(hueco) {
            val p = Path()
            var y = r.top + 1.5f * U; var fila = 0
            while (y < r.bottom) {
                p.moveTo(r.left, y); p.lineTo(r.right, y)
                var x = r.left + (if (fila % 2 == 0) 3f else 9f) * U
                while (x < r.right) { p.moveTo(x, y); p.lineTo(x, y + 4.2f * U); x += 12f * U }
                y += 4.2f * U; fila++
            }
            drawPath(p, l.c(CAL_HONDA, r.center, pano = false).copy(alpha = 0.6f), style = Stroke(0.7f * U))
            translate(1.6f * U, 1.4f * U) { drawPath(hueco, l.sombra(0.45f), style = Stroke(2.6f * U)) }
        }
        drawPath(hueco, l.c(CAL_LUZ, r.center, pano = false).copy(alpha = 0.85f), style = Stroke(1f * U))
    }

    /** El suelo de tierra apisonada a los lados de la mesa y la estera de junco con sus juncos rojos, como la del Ideario. */
    private fun DrawScope.suelo(s: SitioLibretaEgipto, l: LuzLibretaEgipto) {
        val U = s.U; val w = s.w
        val r = Rect(0f, s.sueloMuro, w, s.h)
        planoEgipto(l, r, TIERRA, vela = 0.55f)
        porTiras(l, r.center) { pinceladas(r, l.c(mezcla(TIERRA, ACACIA_HONDA, 0.5f), it), 7303, 14, U, 0.12f) }
        drawRect(Brush.verticalGradient(listOf(l.sombra(0.4f), Color.Transparent), r.top, r.top + 7f * U), r.topLeft, Size(w, 7f * U))
        val t0 = -0.16f; val t1 = 0.8f; val x0 = -182f; val x1 = 182f
        val forma = s.trozo(x0, x1, t0, t1, s.bajo)
        val caja = forma.getBounds()
        planoEgipto(l, forma, JUNCO, caja, vela = 0.45f)
        val juncos = Path(); val rojos = Path(); val trama = Path()
        var x = x0 + 2.2f; var k = 0
        while (x < x1) {
            val a = s.mesa(x, t0, s.bajo); val b = s.mesa(x, t1, s.bajo)
            val p = if (k % 9 == 4) rojos else juncos
            p.moveTo(a.x, a.y); p.lineTo(b.x, b.y)
            x += 4.4f; k++
        }
        var t = t0 + 0.05f
        while (t < t1) { val a = s.mesa(x0, t, s.bajo); val b = s.mesa(x1, t, s.bajo); trama.moveTo(a.x, a.y); trama.lineTo(b.x, b.y); t += 0.09f }
        porTiras(l, caja.center) {
            val hondo = l.c(mezcla(JUNCO, ACACIA_HONDA, 0.5f), it)
            drawPath(juncos, hondo.copy(alpha = 0.4f), style = Stroke(0.6f * U))
            drawPath(trama, hondo.copy(alpha = 0.22f), style = Stroke(0.5f * U))
            drawPath(rojos, l.c(ROJO, it, vela = 0.45f).copy(alpha = 0.8f), style = Stroke(1.1f * U))
            drawPath(forma, hondo, style = Stroke(1.8f * U))
        }
    }

    // ---------------------------------------------------------------- la repisa

    /** La repisa corrida de acacia, de lado a lado, con sus tacos, su sombra en la cal y lo que guarda. */
    fun DrawScope.repisa(s: SitioLibretaEgipto, l: LuzLibretaEgipto) {
        val U = s.U; val w = s.w; val cx = s.cx
        // La sombra en la cal: blanda bajo la tabla y, en el paño, la que corta el sol (allí la cal queda sin sol).
        drawRect(Brush.verticalGradient(listOf(l.sombra(0.32f), Color.Transparent), s.repisaBajo, s.repisaBajo + 9f * U), Offset(0f, s.repisaBajo), Size(w, 9f * U))
        if (!l.oscuro) clipPath(s.pano(0f, s.banda)) {
            val y = s.repisaBajo
            drawRect(l.c(CAL, Offset(cx - 150f * U, y), pano = false), Offset(0f, y), Size(w, 8f * U))
            drawRect(l.c(CAL, Offset(cx - 150f * U, y), pano = false).copy(alpha = 0.5f), Offset(0f, y + 8f * U), Size(w, 3f * U))
            drawRect(l.sombra(0.16f), Offset(0f, y), Size(w, 8f * U))
        }
        for (xt in floatArrayOf(-132f, 100f)) {
            val r = Rect(cx + (xt - 2.6f) * U, s.repisaBajo, cx + (xt + 2.6f) * U, s.repisaBajo + 7f * U)
            drawRect(l.sombra(0.3f), Offset(r.left + 1.5f * U, r.top + 1f * U), r.size)
            drawRect(l.c(ACACIA_HONDA, r.center, 0.6f), r.topLeft, r.size)
        }
        val arriba = Rect(0f, s.repisa, w, s.repisaFrente)
        planoEgipto(l, arriba, ACACIA_LUZ, vela = 0.4f)
        val frente = Rect(0f, s.repisaFrente, w, s.repisaBajo)
        planoEgipto(l, frente, ACACIA, sol = 0.7f, vela = 0.7f)
        if (!l.oscuro) clipPath(s.pano(0f, s.h)) { drawRect(l.enPano(ACACIA, Offset(cx - 150f * U, frente.center.y), 0.9f, 0.8f), frente.topLeft, frente.size) }
        porTiras(l, frente.center) { vetas(frente, l.c(ACACIA_HONDA, it).copy(alpha = 0.4f), 5521, densidad = 0.7f) }
        drawRect(l.filo(0.4f, Offset(cx + 90f * U, s.repisaFrente)), Offset(0f, s.repisaFrente), Size(w, 0.8f * U))
        drawRect(l.frio(0.35f, Offset(cx - 150f * U, s.repisaFrente)), Offset(0f, s.repisaFrente), Size(cx - 60f * U, 0.8f * U))
        drawRect(l.sombra(0.4f), Offset(0f, s.repisaBajo - 1f * U), Size(w, 1f * U))
        // Lo de encima: dos rollos en sus fundas de lino, la tinaja pintada, el lino doblado y el cesto con su tapa.
        val base = s.repisa + 1.6f * U
        rolloAcostado(s, l, cx - 178f * U, cx - 114f * U, base, 12f * U)
        rolloAcostado(s, l, cx - 170f * U, cx - 122f * U, base - 10.4f * U, 10.5f * U)
        tinaja(s, l, Offset(cx - 86f * U, base))
        lino(s, l, Offset(cx + 30f * U, base))
        cesto(s, l, Offset(cx + 72f * U, base))
    }

    /** Un rollo en su funda de lino, acostado a lo largo de la repisa: el cuerpo redondo, sus dos ataduras y el canto que asoma. */
    private fun DrawScope.rolloAcostado(s: SitioLibretaEgipto, l: LuzLibretaEgipto, x0: Float, x1: Float, base: Float, d: Float) {
        val U = s.U
        val r = Rect(x0, base - d, x1, base)
        val p = r.center
        val forma = Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(r, CornerRadius(d * 0.22f))) }
        sombraBlanda(forma, (if (l.oscuro) 3f else 5f) * U, 1.4f * U, l.sombra(0.3f))
        drawPath(forma, Brush.verticalGradient(listOf(l.c(LINO, p, 0.8f, 0.3f), l.c(LINO, p, 1f, 0.4f), l.c(LINO, p, 0.55f, 0.3f), l.c(LINO, p, 0.25f, 0.2f)), r.top, r.bottom))
        for (fx in floatArrayOf(0.22f, 0.78f)) {
            val x = r.left + r.width * fx
            drawLine(l.c(ROJO, p, 0.7f), Offset(x, r.top + 0.5f * U), Offset(x, r.bottom - 0.5f * U), 1.3f * U)
        }
        val canto = Rect(r.right - 2.4f * U, r.top + 0.4f * U, r.right + 2.4f * U, r.bottom - 0.4f * U)
        drawOval(l.c(PAPIRO, canto.center, 0.5f), canto.topLeft, canto.size)
        drawOval(l.c(ACACIA_HONDA, canto.center, 0.5f).copy(alpha = 0.6f), canto.topLeft, canto.size, style = Stroke(0.5f * U))
        drawLine(l.filo(0.45f, r.topCenter), Offset(r.left + d * 0.2f, r.top + d * 0.18f), Offset(r.right - d * 0.2f, r.top + d * 0.18f), 0.9f * U)
        drawLine(l.frio(0.5f, r.topCenter), Offset(r.left + d * 0.2f, r.top + d * 0.12f), Offset(r.right - d * 0.2f, r.top + d * 0.12f), 0.8f * U)
    }

    /** La tinaja de barro pintada (como las de la biblioteca): la banda azul con su fila de pétalos y la tapa de barro. */
    private fun DrawScope.tinaja(s: SitioLibretaEgipto, l: LuzLibretaEgipto, b: Offset) {
        val U = s.U
        val cuerpo = Path().apply {
            moveTo(b.x - 5f * U, b.y)
            cubicTo(b.x - 12f * U, b.y - 5f * U, b.x - 11f * U, b.y - 15f * U, b.x - 5.5f * U, b.y - 18f * U)
            lineTo(b.x - 4f * U, b.y - 20.5f * U); lineTo(b.x + 4f * U, b.y - 20.5f * U); lineTo(b.x + 5.5f * U, b.y - 18f * U)
            cubicTo(b.x + 11f * U, b.y - 15f * U, b.x + 12f * U, b.y - 5f * U, b.x + 5f * U, b.y)
            close()
        }
        val c = Offset(b.x, b.y - 10f * U)
        sombraBlanda(cuerpo, (if (l.oscuro) 3f else 5.5f) * U, 1.2f * U, l.sombra(0.3f))
        drawPath(cuerpo, Brush.horizontalGradient(listOf(l.c(BARRO, c, 0.75f), l.c(BARRO, c, 1f), l.c(BARRO, c, 0.5f), l.c(BARRO, c, 0.2f, 0.9f)), b.x - 11f * U, b.x + 11f * U))
        clipPath(cuerpo) {
            drawRect(l.c(AZUL, c, 0.8f), Offset(b.x - 12f * U, b.y - 16.5f * U), Size(24f * U, 2.2f * U))
            val petalos = Path()
            var x = b.x - 10f * U
            while (x < b.x + 11f * U) {
                petalos.moveTo(x - 1.4f * U, b.y - 14.3f * U); petalos.quadraticTo(x, b.y - 9.5f * U, x + 1.4f * U, b.y - 14.3f * U); petalos.close()
                x += 3.2f * U
            }
            drawPath(petalos, l.c(mezcla(AZUL, Color(0xFF3E7A4A), 0.5f), c, 0.8f))
            drawRect(l.c(CAL_LUZ, c, 0.8f), Offset(b.x - 12f * U, b.y - 7f * U), Size(24f * U, 0.9f * U))
            drawRect(l.sombra(0.25f), Offset(b.x + 4f * U, b.y - 21f * U), Size(8f * U, 22f * U))
        }
        val tapa = Rect(b.x - 4.6f * U, b.y - 23.5f * U, b.x + 4.6f * U, b.y - 19.5f * U)
        drawOval(l.c(mezcla(BARRO, NEGRO, 0.3f), tapa.center, 0.8f), tapa.topLeft, tapa.size)
        drawLine(l.filo(0.5f, c), Offset(b.x - 7f * U, b.y - 13f * U), Offset(b.x - 8f * U, b.y - 6f * U), 1f * U, StrokeCap.Round)
    }

    /** El lino doblado, tres paños unos sobre otros, con sus pliegues. */
    private fun DrawScope.lino(s: SitioLibretaEgipto, l: LuzLibretaEgipto, b: Offset) {
        val U = s.U
        for (k in 0 until 3) {
            val r = Rect(b.x - (15f - k * 1.5f) * U, b.y - (k + 1) * 4.4f * U, b.x + (15f - k * 1.2f) * U, b.y - k * 4.4f * U)
            val f = Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(r, CornerRadius(1.4f * U))) }
            if (k == 0) sombraBlanda(f, (if (l.oscuro) 3f else 5f) * U, 1f * U, l.sombra(0.3f))
            drawPath(f, Brush.verticalGradient(listOf(l.c(LINO, r.center, 1f, 0.75f), l.c(LINO, r.center, 0.55f, 0.75f)), r.top, r.bottom))
            drawLine(l.sombra(0.2f), Offset(r.left + 3f * U, r.center.y + 0.6f * U), Offset(r.right - 4f * U, r.center.y + 0.6f * U), 0.5f * U)
        }
    }

    /** El cesto de palma con su tapa, tejido en espiga. */
    private fun DrawScope.cesto(s: SitioLibretaEgipto, l: LuzLibretaEgipto, b: Offset) {
        val U = s.U
        val cuerpo = Path().apply {
            moveTo(b.x - 11f * U, b.y); lineTo(b.x - 13f * U, b.y - 13f * U); lineTo(b.x + 13f * U, b.y - 13f * U); lineTo(b.x + 11f * U, b.y); close()
        }
        val c = Offset(b.x, b.y - 8f * U)
        sombraBlanda(cuerpo, (if (l.oscuro) -3f else 5f) * U, (if (l.oscuro) -1f else 1.2f) * U, l.sombra(0.3f))
        drawPath(cuerpo, Brush.horizontalGradient(listOf(l.c(JUNCO, c, 0.85f), l.c(JUNCO, c, 1f), l.c(JUNCO, c, 0.45f, 1f)), b.x - 13f * U, b.x + 13f * U))
        clipPath(cuerpo) {
            val p = Path()
            var y = b.y - 13f * U; var fila = 0
            while (y < b.y) {
                var x = b.x - 14f * U
                while (x < b.x + 14f * U) { val d = if (fila % 2 == 0) 1.6f else -1.6f; p.moveTo(x, y); p.lineTo(x + d * U, y + 2.6f * U); x += 2.6f * U }
                y += 2.6f * U; fila++
            }
            drawPath(p, l.c(ACACIA_HONDA, c).copy(alpha = 0.45f), style = Stroke(0.6f * U))
            drawRect(l.c(ROJO, c, 0.8f), Offset(b.x - 14f * U, b.y - 7.5f * U), Size(28f * U, 1.2f * U))
        }
        val tapa = Path().apply {
            moveTo(b.x - 14f * U, b.y - 12.5f * U); quadraticTo(b.x, b.y - 21f * U, b.x + 14f * U, b.y - 12.5f * U); close()
        }
        drawPath(tapa, Brush.horizontalGradient(listOf(l.c(JUNCO, c, 1f, 0.6f), l.c(JUNCO, c, 0.55f, 1f)), b.x - 14f * U, b.x + 14f * U))
        drawLine(l.filo(0.4f, c), Offset(b.x - 12f * U, b.y - 13f * U), Offset(b.x - 3f * U, b.y - 16.4f * U), 0.8f * U)
        drawCircle(l.c(ACACIA_HONDA, c, 0.7f), 1.4f * U, Offset(b.x, b.y - 17.4f * U))
    }

    // ---------------------------------------------------------------- la mesa

    /** La mesa baja de acacia: su sombra en el suelo, la caja de juncos de debajo, el faldón, las patas, el canto y el tablero. */
    fun DrawScope.mesa(s: SitioLibretaEgipto, l: LuzLibretaEgipto) {
        val U = s.U; val cx = s.cx
        // La sombra de la mesa en el suelo: de día corrida a la derecha (el sol de la puerta); de noche, debajo y hacia delante.
        val dx = if (l.oscuro) -4f else 18f
        for (k in 0..2) {
            val e = 5f * k
            drawPath(s.trozo(-158f - e + dx, 158f + e + dx, -0.05f - 0.035f * k, 0.98f, s.bajo), l.sombra(if (l.oscuro) 0.24f else 0.18f))
        }
        cajaJuncos(s, l)
        val iz = s.mesa(-s.medio, 0f).x; val de = s.mesa(s.medio, 0f).x
        // El faldón, a la sombra del tablero, con la banda de las pinturas (rectángulos de colores entre filetes negros).
        val fal = Rect(iz + 8f * U, s.canto, de - 8f * U, s.faldon)
        planoEgipto(l, fal, ACACIA, sol = 0.45f, vela = 0.12f)
        porTiras(l, fal.center) { vetas(fal, l.c(ACACIA_HONDA, it, 0.45f).copy(alpha = 0.35f), 3307, densidad = 0.5f) }
        val bt = s.canto + 4.5f * U; val bb = s.canto + 10.5f * U
        var x = fal.left + 2f * U; var k = 0
        while (x < fal.right - 2f * U) {
            val col = BANDA_MESA[k % 4]
            drawRect(l.c(col, Offset(x, bt), 0.45f, 0.12f), Offset(x, bt), Size(minOf(5.4f * U, fal.right - 2f * U - x), bb - bt))
            x += 7f * U; k++
        }
        drawRect(l.c(NEGRO, fal.center), Offset(fal.left, bt - 0.9f * U), Size(fal.width, 0.9f * U))
        drawRect(l.c(NEGRO, fal.center), Offset(fal.left, bb), Size(fal.width, 0.9f * U))
        drawRect(Brush.verticalGradient(listOf(l.sombra(0.4f), Color.Transparent), fal.top, fal.top + 5f * U), fal.topLeft, Size(fal.width, 5f * U))
        drawRect(l.sombra(0.3f), Offset(fal.left, fal.bottom - 1f * U), Size(fal.width, 1f * U))
        // Las patas de delante, con su tambor al pie.
        for (lado in floatArrayOf(-1f, 1f)) {
            val x0 = if (lado < 0) iz else de - 10f * U
            val r = Rect(x0, s.canto, x0 + 10f * U, s.pies - 4f * U)
            val p = r.center
            drawRect(Brush.horizontalGradient(listOf(l.c(ACACIA, p, 0.8f, 0.1f), l.c(ACACIA, p, 0.55f, 0.1f), l.c(ACACIA, p, 0.3f, 0.1f)), r.left, r.right), r.topLeft, r.size)
            vetas(r, l.c(ACACIA_HONDA, p).copy(alpha = 0.35f), 3400 + lado.toInt(), densidad = 0.6f, vertical = true)
            drawRect(l.filo(0.35f, p), r.topLeft, Size(0.9f * U, r.height))
            drawRect(l.frio(0.4f, p), r.topLeft, Size(0.9f * U, r.height))
            drawRect(Brush.verticalGradient(listOf(l.sombra(0.45f), Color.Transparent), r.top, r.top + 6f * U), r.topLeft, Size(r.width, 6f * U))
            val pie = Rect(r.left - 1.2f * U, r.bottom, r.right + 1.2f * U, s.pies)
            drawRect(Brush.horizontalGradient(listOf(l.c(ACACIA_HONDA, p, 0.8f), l.c(ACACIA_HONDA, p, 0.35f)), pie.left, pie.right), pie.topLeft, pie.size)
            drawRect(l.sombra(0.4f), Offset(pie.left, pie.bottom - 0.8f * U), Size(pie.width, 0.8f * U))
        }
        // El canto del tablero, de cara (le llega la luz rasante) y el tablero, con el paño de la puerta y su veta.
        val c0 = s.mesa(-s.medio, 0f)
        val canto = Rect(c0.x, c0.y, s.mesa(s.medio, 0f).x, s.canto)
        planoEgipto(l, Path().apply { addRect(canto) }, ACACIA, canto, sol = 0.62f, vela = 0.3f, pano = true)
        porTiras(l, canto.center) { vetas(canto, l.c(ACACIA_HONDA, it).copy(alpha = 0.3f), 3509, densidad = 0.4f) }
        val tab = s.trozo(-s.medio, s.medio, 0f, 1f)
        val caja = tab.getBounds()
        planoEgipto(l, tab, ACACIA_LUZ, caja, pano = true)
        clipPath(tab) { porTiras(l, caja.center) { vetas(caja, l.c(ACACIA_HONDA, it).copy(alpha = 0.22f), 9931, densidad = 0.55f, ondulacion = 0.6f) } }
        drawRect(l.filo(0.55f, canto.topCenter), canto.topLeft, Size(canto.width, 0.9f * U))
        drawRect(l.frio(0.5f, canto.topLeft), canto.topLeft, Size(canto.width * 0.45f, 0.9f * U))
        val a = s.mesa(-s.medio, 1f); val b = s.mesa(s.medio, 1f)
        drawLine(l.sombra(0.45f), a, b, 1.4f * U)
        drawLine(l.filo(0.3f, a), a, c0, 0.8f * U)
        drawLine(l.frio(0.4f, a), a, c0, 0.8f * U)
    }

    /** La caja de juncos con papiros en blanco, en el suelo bajo la mesa (asoma un poco por delante). */
    private fun DrawScope.cajaJuncos(s: SitioLibretaEgipto, l: LuzLibretaEgipto) {
        val U = s.U
        val x0 = -128f; val x1 = -50f; val t0 = -0.05f; val t1 = 0.24f; val alto = s.bajo + 22f
        val a = s.mesa(x0, t0, s.bajo); val b = s.mesa(x1, t0, s.bajo); val c = s.mesa(x1, t0, alto); val d = s.mesa(x0, t0, alto)
        val frente = Path().apply { moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close() }
        val boca = s.trozo(x0, x1, t0, t1, alto)
        val p = Offset((a.x + b.x) / 2f, (a.y + d.y) / 2f)
        sombraBlanda(frente, (if (l.oscuro) -2f else 6f) * U, 1.5f * U, l.sombra(0.3f))
        drawPath(boca, l.c(mezcla(JUNCO, NEGRO, 0.55f), p, 0.3f, 0.1f))
        // Los papiros en blanco, acostados dentro; asoman sus lomos por la boca (a la sombra de la mesa).
        for (i in 0 until 3) {
            val xa = x0 + 6f + i * 23f
            val r0 = s.mesa(xa, 0.02f + 0.05f * i, alto + 2f); val r1 = s.mesa(xa + 20f, 0.02f + 0.05f * i, alto - 6f)
            val r = Rect(r0.x, r0.y - 2f * U, r1.x, r1.y + 2.5f * U)
            drawRoundRect(Brush.verticalGradient(listOf(l.c(PAPIRO, p, 0.3f, 0.1f), l.c(PAPIRO, p, 0f, 0.05f)), r.top, r.bottom), r.topLeft, r.size, CornerRadius(3f * U))
            drawOval(l.c(mezcla(PAPIRO, ACACIA_HONDA, 0.3f), p, 0.2f, 0.05f), Offset(r.right - 2.4f * U, r.top), Size(4.8f * U, r.height))
        }
        drawPath(frente, Brush.horizontalGradient(listOf(l.c(JUNCO, p, 0.42f, 0.1f), l.c(JUNCO, p, 0.15f, 0.1f)), a.x, b.x))
        clipPath(frente) {
            val j = Path()
            var x = x0 + 1.5f
            while (x < x1) { val e = s.mesa(x, t0, s.bajo); val f = s.mesa(x, t0, alto); j.moveTo(e.x, e.y); j.lineTo(f.x, f.y); x += 2.6f }
            drawPath(j, l.c(ACACIA_HONDA, p).copy(alpha = 0.35f), style = Stroke(0.6f * U))
            for (fz in floatArrayOf(0.3f, 0.72f)) {
                val e = s.mesa(x0, t0, s.bajo + 22f * fz); val f = s.mesa(x1, t0, s.bajo + 22f * fz)
                drawLine(l.c(ROJO, p, 0.6f, 0.1f), e, f, 1.4f * U)
            }
        }
        drawLine(l.filo(0.4f, d), d, c, 0.9f * U)
        drawLine(l.frio(0.45f, d), d, c, 0.9f * U)
    }

    // ---------------------------------------------------------------- la lámpara

    /**
     * La lámpara de barro: el cuenco de aceite con su piquera pellizcada hacia el papiro, en su pie de madera con el capitel de
     * papiro abierto. De día, apagada (la mecha quemada); de noche arde, con su halo.
     */
    fun DrawScope.lampara(s: SitioLibretaEgipto, l: LuzLibretaEgipto) {
        val U = s.uLampara; val b = s.lampara; val fl = s.llama
        val p = Offset(b.x, b.y - 14f * U)
        drawOval(l.sombra(0.35f), Offset(b.x - 6.5f * U + (if (l.oscuro) 0f else 3f * U), b.y - 1.6f * U), Size(13f * U, 3.4f * U))
        if (!l.oscuro) drawLine(l.sombra(0.18f), Offset(b.x + 4f * U, b.y), Offset(b.x + 26f * U, b.y - 2f * U), 3f * U, StrokeCap.Round)
        val pie = Path().apply {
            moveTo(b.x - 6f * U, b.y); quadraticTo(b.x - 2.4f * U, b.y - 1.4f * U, b.x - 2f * U, b.y - 4f * U)
            lineTo(b.x - 1.8f * U, b.y - 17f * U)
            quadraticTo(b.x - 2.4f * U, b.y - 19f * U, b.x - 6.6f * U, b.y - 21.4f * U); lineTo(b.x + 6.6f * U, b.y - 21.4f * U)
            quadraticTo(b.x + 2.4f * U, b.y - 19f * U, b.x + 1.8f * U, b.y - 17f * U)
            lineTo(b.x + 2f * U, b.y - 4f * U); quadraticTo(b.x + 2.4f * U, b.y - 1.4f * U, b.x + 6f * U, b.y); close()
        }
        drawPath(pie, Brush.horizontalGradient(listOf(l.c(ACACIA, p, 0.9f, 0.3f), l.c(ACACIA, p, 0.6f, 0.2f), l.c(ACACIA_HONDA, p, 0.3f, 0.1f)), b.x - 6.6f * U, b.x + 6.6f * U))
        for (fx in floatArrayOf(-3.6f, 0f, 3.6f)) drawLine(l.c(ACACIA_HONDA, p).copy(alpha = 0.6f), Offset(b.x + fx * 0.45f * U, b.y - 17.5f * U), Offset(b.x + fx * U, b.y - 21f * U), 0.5f * U)
        drawLine(l.c(AZUL, p, 0.7f, 0.3f), Offset(b.x - 1.9f * U, b.y - 16.6f * U), Offset(b.x + 1.9f * U, b.y - 16.6f * U), 1f * U)
        // El cuenco con la piquera, el aceite y la mecha.
        val cuenco = Path().apply {
            moveTo(b.x - 8.6f * U, b.y - 24.8f * U); lineTo(b.x - 12.4f * U, b.y - 25.6f * U); lineTo(b.x - 8f * U, b.y - 23f * U)
            quadraticTo(b.x - 3f * U, b.y - 20.4f * U, b.x, b.y - 20.6f * U); quadraticTo(b.x + 6f * U, b.y - 20.6f * U, b.x + 8.6f * U, b.y - 24.8f * U); close()
        }
        val pc = Offset(b.x - 3f * U, b.y - 23f * U)
        drawPath(cuenco, Brush.horizontalGradient(listOf(l.c(BARRO, pc, 0.9f, 0.8f), l.c(BARRO, pc, 0.6f, 1f), l.c(BARRO, pc, 0.3f, 0.6f)), b.x - 12f * U, b.x + 9f * U))
        val boca = Rect(b.x - 8.6f * U, b.y - 26.4f * U, b.x + 8.6f * U, b.y - 23.2f * U)
        drawOval(l.c(mezcla(BARRO, Color.White, 0.15f), pc, 1f, 1f), boca.topLeft, boca.size)
        drawOval(l.c(mezcla(ACACIA_HONDA, NEGRO, 0.4f), pc, 1f, 1f), Offset(boca.left + 1.6f * U, boca.top + 0.7f * U), Size(boca.width - 3.2f * U, boca.height - 1.4f * U))
        drawLine(l.c(NEGRO, pc), Offset(b.x - 9f * U, b.y - 25f * U), Offset(fl.x, fl.y + 3.4f * U), 1f * U, StrokeCap.Round)
        if (!l.oscuro) {
            drawLine(l.filo(0.5f, pc), Offset(b.x - 8f * U, b.y - 24f * U), Offset(b.x - 2f * U, b.y - 21.4f * U), 0.8f * U)
            return
        }
        // De noche: el halo y la llama; el borde del cuenco, encendido.
        mancha(fl, 40f * U, LLAMA.copy(alpha = 0.36f))
        mancha(fl, 11f * U, Color(0xFFFFE6B0).copy(alpha = 0.7f))
        drawArc(LLAMA.copy(alpha = 0.85f), 180f, 180f, false, boca.topLeft, boca.size, style = Stroke(0.9f * U))
        val v = 1.12f * U
        val llama = Path().apply {
            moveTo(fl.x + 0.6f * v, fl.y - 6.4f * v)
            cubicTo(fl.x + 3.2f * v, fl.y - 2f * v, fl.x + 2.8f * v, fl.y + 3f * v, fl.x, fl.y + 3.6f * v)
            cubicTo(fl.x - 2.8f * v, fl.y + 3f * v, fl.x - 2.8f * v, fl.y - 1.6f * v, fl.x + 0.6f * v, fl.y - 6.4f * v)
        }
        drawPath(llama, Brush.radialGradient(listOf(Color(0xFFFFFBEA), Color(0xFFFFD98A), Color(0xFFF08A2C)), Offset(fl.x, fl.y + 1.6f * v), 5.6f * v))
    }

    private val BANDA = listOf(OCRE, AZUL, NEGRO, ROJO, NEGRO)
    private val BANDA_ALTO = floatArrayOf(2.1f, 1.6f, 0.8f, 2.4f, 0.8f)
    private val BANDA_MESA = listOf(AZUL, ROJO, Color(0xFF3E7A4A), ROJO)
    /** Cuánto alumbra la lámpara la cal (de noche): algo menos que al tablero, para que quede su charco y no un día. */
    private const val VELA_CAL = 0.82f
}
