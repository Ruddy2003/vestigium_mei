package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaPirata as P
import io.github.ruddy2003.vestigium.ui.ideario.mezcla

/**
 * Los pinceles de la luz de la tapa de Pirata, armados una vez por tamaño y momento ([modo]: 0 de día, 1 en oscuro, 2 y 3 el
 * sueño en claro y en oscuro). Cada degradado se pinta solo donde llega.
 */
private class PincelesTapaPirata(val w: Float, val h: Float, val modo: Int, libro: Rect, derecha: Float, u: Float) {
    val oscuro = modo == 1 || modo == 3
    val sueno = modo >= 2
    /** La arista de la tapa del cofre: arriba, la cara donde descansa la bitácora; abajo, el canto. */
    val filo = libro.bottom + 5f * u
    val cara: Brush
    val canto: Brush
    val luzFilo: Brush
    /** La sombra arrojada (de día y en el sueño cae a la derecha; en oscuro, lejos de la vela, a la izquierda) y la del pie. */
    val lado: Rect
    val sombraLado: Brush
    val pie: Rect
    val sombraPie: Brush
    /** En oscuro: la vela al pie, a la derecha, su charco tibio y el lado frío; en el sueño, la luna de arriba a la izquierda en los cantos. */
    val vela: Offset
    val conVela: Boolean
    val llama = Path()
    val charco: Brush?
    val radioCharco = 0.62f * h
    val halo: Brush?
    val frio: Brush?
    val anchoFrio = 0.3f * w
    val filoLuna: Brush?

    init {
        fun tono(c: Color): Color {
            var r = c
            if (oscuro) r = mezcla(r, NEGRO, 0.34f)
            if (sueno) r = mezcla(r, NOCHE, 0.3f)
            return r
        }
        val roble = tono(P.ROBLE); val luz = tono(P.ROBLE_LUZ); val osc = tono(P.ROBLE_OSC)
        val s = if (modo == 0) P.SOMBRA else P.NOCHE
        when {
            sueno -> {
                cara = Brush.horizontalGradient(0f to mezcla(luz, P.LUNA, 0.3f), 0.5f to roble, 1f to osc, startX = 0f, endX = w)
                canto = Brush.horizontalGradient(0f to mezcla(roble, P.LUNA, 0.22f), 0.5f to osc, 1f to mezcla(osc, NOCHE, 0.3f), startX = 0f, endX = w)
                luzFilo = Brush.horizontalGradient(0f to P.LUNA.copy(alpha = 0.65f), 1f to P.LUNA.copy(alpha = 0.12f), startX = 0f, endX = w)
            }
            oscuro -> {
                cara = Brush.horizontalGradient(0f to mezcla(roble, P.AZUL_LUNA, 0.35f), 0.55f to roble, 1f to mezcla(luz, P.AMBAR, 0.5f), startX = 0f, endX = w)
                canto = Brush.horizontalGradient(0f to mezcla(osc, P.AZUL_LUNA, 0.3f), 0.55f to osc, 1f to mezcla(roble, P.AMBAR, 0.45f), startX = 0f, endX = w)
                luzFilo = Brush.horizontalGradient(0f to P.LUNA.copy(alpha = 0.25f), 0.45f to P.LUNA.copy(alpha = 0.04f), 0.65f to P.LLAMA.copy(alpha = 0.1f),
                    1f to P.LLAMA.copy(alpha = 0.6f), startX = 0f, endX = w)
            }
            else -> {
                cara = Brush.horizontalGradient(0f to mezcla(luz, P.SOL, 0.18f), 0.6f to luz, 1f to roble, startX = 0f, endX = w)
                canto = Brush.horizontalGradient(0f to roble, 1f to osc, startX = 0f, endX = w)
                luzFilo = Brush.horizontalGradient(0f to P.SOL.copy(alpha = 0.6f), 1f to P.SOL.copy(alpha = 0.15f), startX = 0f, endX = w)
            }
        }
        if (modo == 1) {
            lado = Rect(libro.left - 8f * u, libro.top - 3f * u, libro.left + 4f * u, filo)
            sombraLado = Brush.horizontalGradient(0f to s.copy(alpha = 0f), 1f to s.copy(alpha = 0.42f), startX = lado.left, endX = libro.left)
            pie = Rect(libro.left - 6f * u, libro.bottom - 1f * u, derecha + 1f * u, filo + 0.5f * u)
        } else {
            lado = Rect(derecha - 4f * u, libro.top + 9f * u, derecha + 8f * u, filo)
            sombraLado = Brush.horizontalGradient(0f to s.copy(alpha = if (sueno) 0.4f else 0.28f), 1f to s.copy(alpha = 0f), startX = derecha, endX = lado.right)
            pie = Rect(libro.left + 1f * u, libro.bottom - 1f * u, derecha + 6f * u, filo + 0.5f * u)
        }
        sombraPie = Brush.verticalGradient(0f to s.copy(alpha = if (modo == 0) 0.4f else 0.55f), 1f to s.copy(alpha = 0.12f), startY = libro.bottom + 3f * u, endY = filo + 0.5f * u)
        // La vela, en su palmatoria de peltre sobre la tapa del cofre, en el hueco a la derecha del libro (si cabe).
        vela = Offset((derecha + w) / 2f, filo - 1.2f * u)
        conVela = modo == 1 && w - derecha > 9f * u
        val f = Offset(vela.x, vela.y - 10.6f * u)
        llama.moveTo(f.x, f.y)
        llama.cubicTo(f.x - 1.9f * u, f.y - 1.2f * u, f.x - 0.9f * u, f.y - 3.8f * u, f.x + 0.2f * u, f.y - 5.6f * u)
        llama.cubicTo(f.x + 0.9f * u, f.y - 3.6f * u, f.x + 1.8f * u, f.y - 1.2f * u, f.x, f.y)
        llama.close()
        val centro = Offset(f.x, f.y - 2.4f * u)
        charco = if (modo == 1) Brush.radialGradient(0f to P.LLAMA.copy(alpha = 0.3f), 0.45f to P.LLAMA.copy(alpha = 0.12f), 1f to P.LLAMA.copy(alpha = 0f),
            center = centro, radius = radioCharco) else null
        halo = if (conVela) Brush.radialGradient(listOf(P.FUEGO.copy(alpha = 0.55f), P.LLAMA.copy(alpha = 0f)), centro, 9f * u) else null
        frio = if (modo == 1) Brush.horizontalGradient(0f to P.AZUL_LUNA.copy(alpha = 0.32f), 1f to P.AZUL_LUNA.copy(alpha = 0f), startX = 0f, endX = anchoFrio) else null
        filoLuna = if (sueno) Brush.horizontalGradient(0f to P.LUNA.copy(alpha = 0.75f), 1f to P.LUNA.copy(alpha = 0.1f), startX = libro.left, endX = derecha) else null
    }

    companion object {
        val NEGRO = Color(0xFF0C0A08)
        val NOCHE = Color(0xFF101828)
    }
}

/**
 * La luz de la tapa del libro del día de Pirata (`EstantePirata.tapa`): la tapa de roble del cofre donde descansa la bitácora (el
 * mismo cofre de la libreta), con su canto y su sombra con color, y la luz de cada momento. De día, poca: entra por arriba a la
 * izquierda. En oscuro, una vela chica en su palmatoria al pie, a la derecha, con su charco tibio, y el lado frío a la izquierda.
 * En el sueño manda la luna, que entra por arriba a la izquierda y tiñe solo los cantos que le dan y el plano del rótulo: el cuero
 * sigue negro y el latón, apagado, sigue siendo oro.
 */
internal object LuzTapaPirata {
    private val pinceles = arrayOfNulls<PincelesTapaPirata>(4)

    private fun DrawScope.pinceles(libro: Rect, derecha: Float, oscuro: Boolean, noche: Boolean): PincelesTapaPirata {
        val m = (if (noche) 2 else 0) + (if (oscuro) 1 else 0)
        val w = size.width; val h = size.height
        return pinceles[m]?.takeIf { it.w == w && it.h == h } ?: PincelesTapaPirata(w, h, m, libro, derecha, density).also { pinceles[m] = it }
    }

    /** Antes del libro: la tapa del cofre (la cara de arriba y el canto, con su filo de luz y una veta) y la sombra del libro. */
    fun DrawScope.apoyo(libro: Rect, derecha: Float, oscuro: Boolean, noche: Boolean) {
        val u = density; val w = size.width; val h = size.height
        val p = pinceles(libro, derecha, oscuro, noche)
        val x0 = 0.008f * w; val x1 = 0.992f * w
        val abajo = h - 1.2f * u
        drawRoundRect(p.cara, Offset(x0, libro.bottom - 10f * u), Size(x1 - x0, p.filo - libro.bottom + 10f * u), CornerRadius(1.5f * u))
        drawRoundRect(p.canto, Offset(x0, p.filo), Size(x1 - x0, abajo - p.filo), CornerRadius(1.5f * u))
        val veta = PincelesTapaPirata.NEGRO.copy(alpha = if (oscuro) 0.22f else 0.16f)
        drawLine(veta, Offset(x0 + 0.06f * w, p.filo + 0.42f * (abajo - p.filo)), Offset(x0 + 0.47f * w, p.filo + 0.36f * (abajo - p.filo)), 0.7f * u)
        drawLine(veta, Offset(x0 + 0.38f * w, p.filo + 0.7f * (abajo - p.filo)), Offset(x1 - 0.05f * w, p.filo + 0.64f * (abajo - p.filo)), 0.6f * u)
        drawLine(PincelesTapaPirata.NEGRO.copy(alpha = 0.35f), Offset(x0 + 1.5f * u, abajo - 0.4f * u), Offset(x1 - 1.5f * u, abajo - 0.4f * u), 0.8f * u)
        drawLine(p.luzFilo, Offset(x0 + 1f * u, p.filo + 0.5f * u), Offset(x1 - 1f * u, p.filo + 0.5f * u), 1f * u)
        drawRoundRect(p.sombraLado, p.lado.topLeft, p.lado.size, CornerRadius(4f * u))
        drawRoundRect(p.sombraPie, p.pie.topLeft, p.pie.size, CornerRadius(3f * u))
    }

    /**
     * Después del libro: en oscuro, el lado frío a la izquierda (y el filo frío del lomo), el charco tibio de la vela y la vela; en
     * el sueño, la luna en los cantos que le dan (la tapa, el lomo, el rótulo, la cantonera y el cabo, si sigue atado: [yc] es su
     * altura y [suelto] cuánto queda de él).
     */
    fun DrawScope.luces(libro: Rect, lomo: Rect, tapa: Rect, sx: Float, yc: Float, suelto: Float, oscuro: Boolean, noche: Boolean) {
        if (!oscuro && !noche) return
        val u = density
        val p = pinceles(libro, tapa.right + 3f * u, oscuro, noche)
        // Las luces tiñen el libro (con el canto de las hojas), no el fondo: cada degradado, solo en lo que toca de él.
        val r = Rect(libro.left, libro.top, tapa.right + 3f * u, libro.bottom + 3f * u)
        fun DrawScope.en(b: Brush, c: Offset, radio: Float) {
            val q = r.intersect(Rect(c, radio))
            if (q.width > 0f && q.height > 0f) drawRect(b, q.topLeft, q.size)
        }
        if (!noche) {
            p.frio?.let { drawRect(it, r.topLeft, Size(p.anchoFrio - r.left, r.height)) }
            drawLine(P.LUNA.copy(alpha = 0.32f), Offset(lomo.left + 0.8f * u, lomo.top + 3f * u), Offset(lomo.left + 0.8f * u, lomo.bottom - 3f * u), 0.9f * u)
            p.charco?.let { en(it, Offset(p.vela.x, p.vela.y - 13f * u), p.radioCharco) }
            if (p.conVela) vela(p)
            return
        }
        // En el sueño la luna no tiñe el cuero: solo los cantos que le dan y el plano del rótulo (su pergamino, en la tapa).
        val luna = p.filoLuna ?: return
        val w = size.width; val h = size.height
        fun x(f: Float) = tapa.left + (f - tapa.left) * sx
        drawLine(luna, Offset(tapa.left + 2f * u, tapa.top + 0.7f * u), Offset(tapa.left + tapa.width * sx - 3f * u, tapa.top + 0.7f * u), 1.1f * u)
        drawLine(P.LUNA.copy(alpha = 0.5f), Offset(lomo.left + 0.8f * u, lomo.top + 3f * u), Offset(lomo.left + 0.8f * u, lomo.bottom - 3f * u), 1f * u)
        // El filo de arriba del rótulo de pergamino y la diagonal de la cantonera de arriba a la izquierda, que miran a la luna.
        drawLine(luna, Offset(x(w * 0.13f), h * 0.19f + 0.6f * u), Offset(x(w * 0.8f), h * 0.19f + 0.6f * u), 0.9f * u, alpha = 0.8f)
        val e0 = minOf(tapa.height * 0.17f, 30f * u)
        drawLine(P.LUNA.copy(alpha = 0.7f), Offset(x(tapa.left + e0 * 0.8f), tapa.top + 1.5f * u), Offset(x(tapa.left + 1.5f * u), tapa.top + e0 * 0.8f), 0.9f * u)
        if (suelto > 0f && yc > 0f) drawLine(luna, Offset(0f, yc - 1.3f * u), Offset(size.width * 0.9f, yc - 1.3f * u), 0.8f * u, alpha = 0.6f * suelto)
    }

    /** La vela de sebo en su palmatoria de peltre, con la llama y su halo. */
    private fun DrawScope.vela(p: PincelesTapaPirata) {
        val u = density
        val v = p.vela
        drawOval(mezcla(P.PELTRE, PincelesTapaPirata.NEGRO, 0.45f), Offset(v.x - 4.5f * u, v.y - 1.3f * u), Size(9f * u, 2.6f * u))
        drawOval(mezcla(P.PELTRE, P.LLAMA, 0.35f), Offset(v.x - 4f * u, v.y - 1.5f * u), Size(8f * u, 1.6f * u))
        val cera = mezcla(P.CUERNO, P.FUEGO, 0.35f)
        drawRect(cera, Offset(v.x - 1.7f * u, v.y - 10f * u), Size(3.4f * u, 9.4f * u))
        drawRect(mezcla(cera, P.CUERNO_OSC, 0.55f), Offset(v.x + 0.7f * u, v.y - 10f * u), Size(1f * u, 9.4f * u))
        drawLine(P.TINTA, Offset(v.x, v.y - 10f * u), Offset(v.x + 0.2f * u, v.y - 11.2f * u), 0.5f * u)
        p.halo?.let { drawCircle(it, 9f * u, Offset(v.x, v.y - 13f * u)) }
        drawPath(p.llama, P.LLAMA)
        drawCircle(P.FUEGO, 0.9f * u, Offset(v.x, v.y - 11.6f * u))
    }
}
