package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cubicTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.lineTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo
import kotlin.math.abs
import kotlin.math.sin

// =====================================================================
//  El gato de Psicodelia las noches de tinta: impreso, como el resto del cartel (ver `PelajePsicodelia.kt`)
// =====================================================================
//
// El mismo gato, en las tintas de `TintaPsicodelia`: el cuerpo de bermellón plano, el pecho y el hocico de papel, y el negro que graba
// las rayas **en trama de líneas**. Sin degradados ni luz: lo que hace de luz es el papel, que asoma por arriba, y de sombra, la plancha
// de ultramar, que asoma por abajo (el registro corrido de las casas, en chico). Un aura negra lo despega de las tablas, que
// también van en bermellón, y del antepecho.
//
// Se imprime encima del gato del motor, que a esas horas es una silueta negra ([TintaDelGatoPsicodelia]): lo que de ella asome es más aura.

/**
 * El color de la luz las noches de tinta: todo, negro. Con ella el gato del motor sale en silueta, sin luces ni sombras de gouache, y lo que
 * el gato lleva o tiene delante sabe que tiene que imprimirse en vez de pintarse.
 */
internal object TintaDelGatoPsicodelia : (Color) -> Color {
    override fun invoke(c: Color): Color = ColorPsicodelia.NEGRO.copy(alpha = c.alpha)
}

/** El gato impreso, plancha a plancha: el aura, las dos que asoman y, encima, cada parte del cuerpo, de atrás adelante. */
internal object GatoImpresoPsicodelia {
    private val I = ColorPsicodelia

    /** Lo que asoma de las otras dos planchas: la de papel, arriba; la de ultramar, abajo. */
    private val PLANCHA_PAPEL = Offset(0.35f, -0.85f)
    private val PLANCHA_ULTRAMAR = Offset(-0.7f, 0.6f)

    /** El gato entero. */
    fun DrawScope.imprime(k: CuerpoPsicodelia) {
        // La sombra: una mancha negra a ras del suelo y dos rayas de la trama, que se van afinando. En el aire se queda la del motor, en el suelo.
        if (listOf(k.manoC, k.manoL, k.pieC, k.pieL).any { it.pie.y > -0.8f }) {
            val x0 = minOf(k.p.cadera.x, k.p.hombro.x) - 5f; val x1 = maxOf(k.p.cadera.x, k.p.hombro.x) + 6f
            drawOval(I.NEGRO, Offset(x0 - 2f, -1.9f), Size(x1 - x0 + 4f, 3.9f))
            for ((i, y) in listOf(2.1f, 3.3f).withIndex()) drawLine(I.NEGRO, Offset(x0 + 1.5f + 3f * i, y), Offset(x1 - 1f - 3.5f * i, y), 0.62f - 0.2f * i, StrokeCap.Round)
        }
        bulto(k, I.NEGRO, 1.7f)
        translate(PLANCHA_ULTRAMAR.x, PLANCHA_ULTRAMAR.y) { bulto(k, I.ULTRAMAR, 0.35f) }
        translate(PLANCHA_PAPEL.x, PLANCHA_PAPEL.y) { bulto(k, I.PAPEL, 0.2f) }
        if (k.deEspaldas) { cabeza(k); pata(k, k.manoL, false); pata(k, k.manoC, false); tronco(k); pata(k, k.pieL, k.s <= 0.3f); pata(k, k.pieC, true); cola(k); return }
        if (!k.p.colaDelante) cola(k)
        pata(k, k.pieL, false); pata(k, if (k.deFrente) k.pieC else k.manoL, false)
        tronco(k)
        pata(k, if (k.deFrente) k.manoL else k.pieC, true); pata(k, k.manoC, true)
        cabeza(k)
        if (k.p.colaDelante) cola(k)
    }

    /** Todo el gato de un solo color, [mas] unidades más gordo: el aura y las planchas que asoman. */
    private fun DrawScope.bulto(k: CuerpoPsicodelia, c: Color, mas: Float) {
        for ((q, cerca) in listOf(k.manoC to true, k.manoL to false, k.pieC to true, k.pieL to false)) { palo(k, q, cerca, c, mas) }
        tubo(k, c, mas); puas(k, c, mas); for (i in 0..22) drawCircle(c, k.radioCola(i / 22f) + mas, k.puntoCola(i / 22f))
        drawCircle(c, Gatuno.R_CABEZA + mas, k.p.cabeza)
        for (lado in listOf(-1f, 1f)) { drawCircle(c, 0.4f * Gatuno.R_CABEZA + mas, k.cara(0.62f * lado, 0.38f, 0.28f)); drawPath(k.oreja(lado, mas).first, c) }
        if (k.seVeLaCara) drawCircle(c, 0.36f * Gatuno.R_CABEZA + mas, k.cara(0f, 0.38f, 0.66f))
    }
    private fun DrawScope.palo(k: CuerpoPsicodelia, q: CuerpoPsicodelia.Pata, cerca: Boolean, c: Color, mas: Float, desde: Float = 0f) {
        for (i in 0..14) { val t = i / 14f; if (t >= desde) drawCircle(c, k.gruesoPata(q, t, cerca) + mas, k.enPata(q, t)) }
        val z = k.zarpa(q.pie, mas); drawOval(c, z.topLeft, z.size)
    }
    /** El pelo de punta, cuando se eriza. */
    private fun DrawScope.puas(k: CuerpoPsicodelia, c: Color, mas: Float) { if (k.p.erizo > 0.05f) for (i in 0..8) { val e = k.en(i / 8f, 0.9f); drawPath(Path().apply { moveTo(e + Offset(-1.3f - mas, 0.6f)); lineTo(e + Offset(1.3f + mas, 0.6f)); lineTo(e + Offset(-0.5f, -3.2f * k.p.erizo - 1.8f * mas)); close() }, c) } }
    private fun DrawScope.tubo(k: CuerpoPsicodelia, c: Color, mas: Float) { for (i in 0..12) { val t = i / 12f; drawCircle(c, k.radioEn(t) + mas, k.espinazo(t)); drawCircle(c, 3.2f + mas, k.cuelloA + (k.cuelloB - k.cuelloA) * t) } }

    /** Una pata: la de este lado, en bermellón, con su corte negro que la separa del cuerpo; la del otro, en magenta. Los dedos, manchados. */
    private fun DrawScope.pata(k: CuerpoPsicodelia, q: CuerpoPsicodelia.Pata, cerca: Boolean) {
        palo(k, q, cerca, I.NEGRO, 0.5f, if (q.trasera) 0.3f else 0.42f)
        palo(k, q, cerca, if (cerca) I.BERMELLON else I.MAGENTA, 0f)
        // Las barras del atigrado, y la tinta de los dedos.
        if (cerca && !k.deEspaldas) for (t in if (q.trasera) listOf(0.52f, 0.7f) else listOf(0.5f, 0.68f)) {
            val c = k.enPata(q, t); val n = unidadPsicodelia(k.enPata(q, t + 0.05f) - k.enPata(q, t - 0.05f)).let { Offset(-it.y, it.x) } * k.gruesoPata(q, t, true)
            drawLine(I.NEGRO, c - n, c + n * 0.5f, 0.8f, StrokeCap.Butt)
        }
        val z = k.zarpa(q.pie); clipPath(Path().apply { addOval(z); addOval(Rect(k.enPata(q, 0.92f), k.gruesoPata(q, 0.92f, cerca))) }) {
            drawRect(if (q.trasera) I.ULTRAMAR else I.PAPEL, Offset(z.left - 1f, z.bottom - 1.9f), Size(z.width + 2f, 3f)); drawLine(I.NEGRO, Offset(z.left - 1f, z.bottom - 2f), Offset(z.right + 1f, z.bottom - 1.8f), 0.45f)
        }
    }

    /** El tronco: el bermellón, el vientre de papel y las rayas, en trama. */
    private fun DrawScope.tronco(k: CuerpoPsicodelia) {
        tubo(k, I.BERMELLON, 0f); puas(k, I.BERMELLON, 0f)
        clipPath(k.tronco(0f)) {
            if (!k.deEspaldas) { if (k.co > 0.3f) drawOval(I.PAPEL, Offset(k.p.hombro.x - 2.6f, k.p.hombro.y - 1f), Size(5.2f, 7f)) else for (i in 0..6) { val t = 0.2f + 0.13f * i; drawCircle(I.PAPEL, k.radioEn(t) * 0.5f, k.en(t, -0.86f) + k.dir * if (k.tendido) 0f else 0.6f) } }
            pecheraPsicodelia(k)?.let { drawPath(it, I.PAPEL) }
            val manchas = Path()
            if (k.tendido) for ((i, t) in listOf(0.14f, 0.36f, 0.58f, 0.8f).withIndex()) manchas.addPath(formaDeCunaPsicodelia(k, t, if (i % 2 == 0) -0.3f else -0.5f, 2.7f))
            else if (!k.deFrente && !k.deEspaldas) for (t in listOf(0.34f, 0.58f, 0.82f)) manchas.addPath(formaDeCunaPsicodelia(k, t, 0f, 2.6f))
            else if (k.deEspaldas) for (t in listOf(0.26f, 0.48f, 0.7f, 0.9f)) {
                val c = k.espinazo(t); val w = k.radioEn(t)
                manchas.moveTo(c + Offset(-w, 1.5f)); manchas.cubicTo(c + Offset(-w * 0.4f, 0f), c + Offset(w * 0.4f, 0f), c + Offset(w, 1.5f)); manchas.lineTo(c + Offset(w, 0.3f))
                manchas.cubicTo(c + Offset(w * 0.4f, -1.5f), c + Offset(-w * 0.4f, -1.5f), c + Offset(-w, 0.3f)); manchas.close()
            }
            trama(manchas, k)
        }
    }

    /** Lo que cae dentro de [forma], en líneas de tinta negra que ondulan un poco. */
    private fun DrawScope.trama(forma: Path, k: CuerpoPsicodelia) = clipPath(forma) {
        val lineas = Path(); val alto = minOf(k.p.cadera.y, k.p.hombro.y) - 7f; var y = alto
        while (y < 0f) { for (i in 0..12) { val x = -18f + 3f * i; val o = Offset(x, y + 0.28f * sin(x * 0.9f + y)); if (i == 0) lineas.moveTo(o) else lineas.lineTo(o) }; y += 0.95f }
        drawPath(lineas, I.NEGRO, style = Stroke(0.6f))
    }

    /** La cola, con sus anillos y la punta negra. */
    private fun DrawScope.cola(k: CuerpoPsicodelia) {
        if (k.p.colaDelante || k.deEspaldas) for (i in 0..22) drawCircle(I.NEGRO, k.radioCola(i / 22f) + 0.55f, k.puntoCola(i / 22f))
        for (i in 0..22) { val t = i / 22f; drawCircle(if (t > 0.84f) I.NEGRO else I.BERMELLON, k.radioCola(t), k.puntoCola(t)) }
        for (t in listOf(0.28f, 0.48f, 0.68f)) { val a = k.puntoCola(t); val n = unidadPsicodelia(k.puntoCola(t + 0.04f) - k.puntoCola(t - 0.04f)).let { Offset(-it.y, it.x) } * k.radioCola(t); drawLine(I.NEGRO, a + n, a - n, 1.2f) }
    }

    /** La cabeza: las orejas con su rosa de magenta, la bola, el hocico de papel, las rayas de la frente y los ojos de papel, muy abiertos. */
    private fun DrawScope.cabeza(k: CuerpoPsicodelia) {
        val r = Gatuno.R_CABEZA; val p = k.p
        fun oreja(lado: Float) {
            val (hoja, rosa) = k.oreja(lado); val detras = k.hondo(0.56f * lado, -0.08f) < -0.2f
            drawPath(k.oreja(lado, 0.45f).first, I.NEGRO); drawPath(hoja, if (detras) I.MAGENTA else I.BERMELLON); if (k.cc > -0.3f) drawPath(rosa, if (detras) I.NEGRO else I.MAGENTA)
        }
        for (lado in listOf(1f, -1f)) if (lado !in k.orejasCerca) oreja(lado)
        if (!k.deEspaldas) drawCircle(I.NEGRO, r + 0.5f, p.cabeza)
        drawCircle(I.BERMELLON, r, p.cabeza); for (lado in listOf(-1f, 1f)) drawCircle(I.BERMELLON, 0.4f * r, k.cara(0.62f * lado, 0.38f, 0.28f))
        for (lado in k.orejasCerca) oreja(lado)
        if (!k.seVeLaCara) { for (dx in listOf(-0.36f, 0f, 0.36f)) drawLine(I.NEGRO, p.cabeza + Offset(dx * r, -0.86f * r), p.cabeza + Offset(dx * r * 0.7f, -0.2f * r), 0.75f, StrokeCap.Round); return }
        val h = k.cara(0f, 0.4f, 0.66f); val rx = r * (0.42f * abs(k.cc) + 0.37f * k.cs); drawOval(I.PAPEL, Offset(h.x - rx, h.y - 0.25f * r), Size(rx * 2f, 0.56f * r))
        for (dx in listOf(-0.26f, 0f, 0.26f)) drawLine(I.NEGRO, k.cara(dx, -0.98f, 0.24f), k.cara(dx * 1.1f, -0.56f, 0.58f), 0.72f, StrokeCap.Round)
        for (lado in listOf(1f, -1f)) {
            val f = k.hondo(0.47f * lado, 0.5f) / 0.69f; if (f < 0.05f) continue
            // Los bigotes de la mejilla: dos rayas del atigrado.
            for (y in listOf(0.2f, 0.42f)) drawLine(I.NEGRO, k.cara(0.94f * lado, y, 0.05f), k.cara(0.72f * lado, y + 0.02f, 0.42f), 0.6f, StrokeCap.Round)
            val c = k.cara(0.47f * lado, 0.02f, 0.5f); val ox = r * 0.34f * (0.78f + 0.3f * f).coerceIn(0.5f, 1f); val oy = r * 0.39f
            if (p.ojos < 0.25f) {
                drawPath(Path().apply { moveTo(c.x - ox, c.y); cubicTo(c.x - ox * 0.5f, c.y + oy * 0.55f, c.x + ox * 0.5f, c.y + oy * 0.55f, c.x + ox, c.y) }, I.NEGRO, style = Stroke(0.7f, cap = StrokeCap.Round))
                continue
            }
            val alto = oy * (0.3f + 0.7f * p.ojos)
            drawOval(I.NEGRO, Offset(c.x - ox - 0.4f, c.y - alto - 0.4f), Size(2f * ox + 0.8f, 2f * alto + 0.8f)); drawOval(I.PAPEL, Offset(c.x - ox, c.y - alto), Size(2f * ox, 2f * alto)); drawOval(I.NEGRO, Offset(c.x - ox * 0.6f, c.y - alto * 0.76f), Size(1.2f * ox, 1.52f * alto))
        }
        val n = k.cara(0f, 0.3f, 0.98f); drawPath(Path().apply { moveTo(n.x - 0.7f, n.y - 0.35f); lineTo(n.x + 0.7f, n.y - 0.35f); lineTo(n.x, n.y + 0.6f); close() }, I.MAGENTA)
        if (p.boca > 0.3f) { val b = k.cara(0f, 0.56f, 0.8f); drawOval(I.NEGRO, Offset(b.x - 1.1f, b.y - 0.4f), Size(2.2f, 0.8f + 1.5f * p.boca)) }
        if (p.lengua) { val b = k.cara(0f, 0.58f, 0.86f); drawOval(I.MAGENTA, Offset(b.x - 0.75f, b.y - 0.5f), Size(1.5f, 2f)) }
        for (lado in listOf(-1f, 1f)) if (k.hondo(0.3f * lado, 0.8f) > 0f) { val nace = k.cara(0.3f * lado, 0.44f, 0.8f); for (j in -1..1) drawLine(I.PAPEL, nace, k.cara(1.5f * lado, 0.4f + 0.2f * j, 1.42f), 0.34f) }
    }
}
