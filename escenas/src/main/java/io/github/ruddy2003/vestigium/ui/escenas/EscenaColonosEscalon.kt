package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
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
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Senal
import io.github.ruddy2003.vestigium.ui.escenas.PiezasColonos.lerpO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.capaSombra
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cubicTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.lineTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Clima

/**
 * El escalón de alguien que trabaja (`revision_1_colonos.md`, punto 2): **las sombras de lo cercano con la forma de lo
 * que las da** (el tablón, la leña, la silla con sus patas y su respaldo, la cubeta, el costal, la escoba) y el borde
 * blando; **el martillo** en la piedra de los clavos; **la canasta de sauce** con mazorcas, cortada por el borde de abajo;
 * y **la ropa tendida** de la esquina de Ruth al poste de la campana, que cruza la plaza.
 */
internal object EscalonColonos {
    private val C = ColorColonos

    /** Una sombra dentro de la capa: el relleno y dos orillas más claras, para que el borde sea blando y no de regla. */
    private fun DrawScope.blanda(forma: Path, c: Color) {
        drawPath(forma, c.copy(alpha = 0.14f), style = Stroke(3.4f, join = StrokeJoin.Round))
        drawPath(forma, c.copy(alpha = 0.3f), style = Stroke(1.8f, join = StrokeJoin.Round))
        drawPath(forma, c)
    }

    /** La sombra de unos puntos del mundo (este, norte, alto), empujados por el sol hasta el suelo [g]: su envolvente. */
    private fun sombraDe(puntos: List<Triple<Float, Float, Float>>, sol: LuzColonos.Sol, g: Float): Path {
        val c = sol.corre
        val suelo = puntos.map { (e, n, y) -> Offset(e + c.x * y, n + c.y * y) }
        return poligono(envolvente(suelo).map { SitioColonos.p(it.x, g, it.y) })
    }

    /** Las sombras de lo cercano, en una capa. */
    fun DrawScope.sombras(v: VistaColonos) {
        if (v.encierro || v.sol.luna && v.r.fuerza < 0.1f) return
        val sol = v.sol
        capaSombra(v.r, (1f - v.sombraEn(Offset(200f, 255f))).coerceIn(0f, 1f) * 0.85f) { c ->
            clipPath(Path().apply { addRect(Rect(0f, 195f, 400f, ALTO + 5f)) }) {
                blanda(LuzColonos.sombraDeCaja(CasaColonos.caja(0.4f, 0.24f, 0.95f, 0.48f, 0.24f), sol, 0.02f), c)     // el tablón del escalón
                blanda(LuzColonos.sombraDeCaja(CasaColonos.caja(1.95f, 0.3f, 0.7f, 0.42f, 0.42f), sol, 0.02f), c)      // la leña
                if (!CasaColonos.fuera(v)) {
                    blanda(LuzColonos.sombraDeCaja(CasaColonos.caja(1.45f, 0.38f, 0.28f, 0.28f, 0.32f), sol, 0f), c)   // la cubeta
                    silla(sol, c)
                    val costal = CasaColonos.alSuelo(304f, 263f)
                    blanda(LuzColonos.sombraDeCaja(Caja(costal.x, costal.y, 0.3f, 0.26f, 0.3f, 20f, 0f), sol, 0f), c)
                }
                val esc = CasaColonos.mundo(0.9f, 0.3f); blanda(LuzColonos.sombraDePalo(esc.x, esc.y, 1.3f, 0.025f, sol), c)
                if (Senal.SACO_DE_SAL in v.senales || Senal.CAJA_EN_EL_ESCALON in v.senales) {
                    val b = CasaColonos.alSuelo(CasaColonos.BULTO_DEL_DIA.x, CasaColonos.BULTO_DEL_DIA.y)
                    blanda(LuzColonos.sombraDeCaja(Caja(b.x, b.y, 0.4f, 0.3f, 0.35f, 20f, 0f), sol, 0f), c)
                }
            }
        }
    }

    /** La sombra de la silla coja: cuatro patas, el asiento y el respaldo con la manta, cada uno con su forma. */
    private fun DrawScope.silla(sol: LuzColonos.Sol, c: Color) {
        val w = CasaColonos.mundo(2.0f, 0.9f); val g = SitioColonos.suelo(w.x, w.y)
        val u = CasaColonos.U; val o = Offset(u.y, -u.x)
        fun en(a: Float, b: Float) = w + u * a + o * b
        for ((a, b) in listOf(-0.2f to -0.17f, 0.2f to -0.17f, -0.2f to 0.17f, 0.2f to 0.17f)) { val q = en(a, b); blanda(LuzColonos.sombraDePalo(q.x, q.y, 0.45f, 0.02f, sol), c) }
        val asiento = listOf(-0.22f to -0.19f, 0.22f to -0.19f, 0.22f to 0.19f, -0.22f to 0.19f).map { (a, b) -> val q = en(a, b); Triple(q.x, q.y, 0.45f) }
        blanda(sombraDe(asiento, sol, g), c)
        val respaldo = listOf(-0.2f to 0.62f, 0.2f to 0.62f, 0.2f to 0.95f, -0.2f to 0.95f).map { (a, y) -> val q = en(a, -0.18f); Triple(q.x, q.y, y) }
        blanda(sombraDe(respaldo, sol, g), c)
        for (a in listOf(-0.19f, 0.19f)) { val q = en(a, -0.18f); blanda(LuzColonos.sombraDePalo(q.x, q.y, 0.95f, 0.022f, sol), c) }
    }

    /** El martillo de enderezar clavos, echado en la piedra: el mango de madera y la cabeza de hierro. */
    fun DrawScope.martillo(v: VistaColonos) {
        val c = Offset(120f, 262f); val w = CasaColonos.alSuelo(c.x, c.y); val kk = SitioColonos.k(w.x, w.y); val p = v.pincelEn(c)
        val a = c + Offset(-0.2f * kk, -0.115f * kk); val b = c + Offset(0.1f * kk, -0.145f * kk)
        drawLine(Color.Black.copy(alpha = 0.3f), a + Offset(0.6f, 1.2f), b + Offset(0.6f, 1.2f), 0.035f * kk, StrokeCap.Round)
        drawLine(p.por(lerp(C.TABLA, C.PINO, 0.4f), 0.4f, 0f), a, b, 0.032f * kk, StrokeCap.Round)
        drawLine(p.por(lerp(C.PINO, C.CAL, 0.3f), 0.8f, 0f), a + Offset(0f, -0.008f * kk), b + Offset(0f, -0.008f * kk), 0.01f * kk)
        val cabeza = listOf(b + Offset(-0.02f * kk, -0.06f * kk), b + Offset(0.04f * kk, -0.065f * kk), b + Offset(0.05f * kk, 0.045f * kk), b + Offset(-0.015f * kk, 0.05f * kk))
        drawPath(poligono(cabeza), p.por(C.LAMINA_OSC, 0f, 0f))
        drawLine(p.por(lerp(C.LAMINA, Color.White, 0.3f), 0.8f, 0f), cabeza[0], cabeza[1], 0.8f)
    }

    /**
     * La canasta de sauce con mazorcas, al pie del escalón, cortada por el borde de abajo: el borde de mimbre trenzado, las
     * varas del tejido y las mazorcas amontonadas (en otoño, más; en invierno, la canasta vacía).
     */
    fun DrawScope.canasta(v: VistaColonos) {
        if (v.nieve > 0.5f) return
        val c = Offset(80f, 298f); val w = CasaColonos.alSuelo(c.x, 292f); val kk = SitioColonos.k(w.x, w.y); val p = v.pincelEn(Offset(c.x, 270f))
        val r = 0.22f * kk; val boca = c + Offset(0f, -0.3f * kk)
        val mimbre = lerp(C.TABLA, C.ESPIGA, 0.3f)
        val cuerpo = Path().apply {
            moveTo(boca.x - r, boca.y); cubicTo(boca.x - r * 1.02f, boca.y + 0.2f * kk, c.x - r * 0.85f, c.y, c.x - r * 0.8f, c.y + 10f)
            lineTo(c.x + r * 0.8f, c.y + 10f); cubicTo(c.x + r * 0.85f, c.y, boca.x + r * 1.02f, boca.y + 0.2f * kk, boca.x + r, boca.y); close()
        }
        drawPath(cuerpo, Brush.horizontalGradient(listOf(p.por(mimbre, -0.5f, 0f), p.por(mimbre, 0.5f, 0f), p.por(mimbre, -0.1f, 0f)), boca.x - r, boca.x + r))
        clipPath(cuerpo) {
            for (i in 0 until 7) drawLine(p.por(lerp(mimbre, C.NEGRA, 0.3f), -0.3f, 0f).copy(alpha = 0.5f), boca + Offset(-r, (0.05f + 0.06f * i) * kk), boca + Offset(r, (0.06f + 0.06f * i) * kk), 0.9f)
            for (i in 0 until 9) { val x = boca.x - r + 2f * r * i / 8f; drawLine(p.por(lerp(mimbre, C.PINO, 0.3f), 0.3f, 0f).copy(alpha = 0.45f), Offset(x, boca.y), Offset(x + (x - boca.x) * 0.1f, c.y + 10f), 0.6f) }
        }
        // Las mazorcas, de la boca para arriba; el borde de mimbre trenzado encima.
        val mes = v.m.ficha.dia.substring(5, 7).toInt()
        val cuantas = when (mes) { 8, 9, 10, 11 -> 9; 12, 1, 2 -> 0; else -> 5 }
        val az = SitioColonos.fijo("canasta")
        drawOval(p.por(lerp(mimbre, C.NEGRA, 0.55f), -0.6f, 0f), Offset(boca.x - r, boca.y - 0.07f * kk), Size(2f * r, 0.14f * kk))
        repeat(cuantas) {
            val q = boca + Offset(az.entre(-0.8f, 0.8f) * r, -az.entre(0f, 0.08f) * kk); val l = 0.11f * kk; val giro = az.entre(-0.5f, 0.5f)
            val d = Offset(kotlin.math.cos(giro), kotlin.math.sin(giro)) * l
            val n = Offset(-d.y, d.x) / l
            // La hoja (totomoxtle) abierta en el pie, pálida, en dos gajos.
            val totomoxtle = p.por(lerp(C.ESPIGA, Color(0xFFC8C29A), 0.6f), 0f, 0f)
            for (lado in listOf(-1f, 1f)) drawPath(poligono(q - d * 0.7f, q - d * 0.7f + n * (0.04f * kk * lado), q - d * 1.35f + n * (0.075f * kk * lado), q - d * 1.15f + n * (0.02f * kk * lado)), totomoxtle)
            drawLine(p.por(lerp(C.ESPIGA, C.OXIDO, az.entre(0f, 0.5f)), 0.3f, 0f), q - d, q + d * 0.9f, 0.075f * kk, StrokeCap.Round)
            // Los granos: hileras de puntos más oscuros a lo largo, y el brillo arriba.
            val grano = p.por(lerp(C.ESPIGA, C.OXIDO, 0.65f), -0.2f, 0f).copy(alpha = 0.55f)
            for (j in 0 until 7) for (f in listOf(-0.018f, 0.012f)) drawCircle(grano, (0.011f * kk).coerceAtLeast(0.35f), q - d * 0.85f + d * (1.6f * j / 6f) + n * (f * kk))
            drawLine(p.por(lerp(C.ESPIGA, Color.White, 0.25f), 0.9f, 0f), q - d * 0.8f + Offset(0f, -0.02f * kk), q + d * 0.6f + Offset(0f, -0.02f * kk), 0.015f * kk, StrokeCap.Round)
        }
        drawOval(p.por(mimbre, 0.6f, 0f), Offset(boca.x - r, boca.y - 0.07f * kk), Size(2f * r, 0.14f * kk), style = Stroke(0.045f * kk))
        for (i in 0 until 12) { val a = i / 12f * 6.2832f; val q = boca + Offset(kotlin.math.cos(a) * r, kotlin.math.sin(a) * 0.07f * kk); drawLine(p.por(lerp(mimbre, C.NEGRA, 0.4f), 0f, 0f).copy(alpha = 0.5f), q + Offset(-1f, -1f), q + Offset(1f, 1f), 0.5f) }
    }

    /** Si hoy hay ropa tendida: de día, sin agua ni nieve en el aire y fuera del encierro. */
    private fun hayRopa(v: VistaColonos): Boolean {
        val h = v.m.hora
        return !v.encierro && h >= 7.5 && h < 18.5 && v.clima != Clima.LLUVIA && v.clima != Clima.TORMENTA && v.clima != Clima.NIEVE && v.nieve < 0.3f && !v.asedio && !CasaColonos.fuera(v)
    }

    /**
     * La ropa tendida: un alambre de la esquina de Ruth al poste de la campana, con su comba, y en su mitad lejana unos
     * paños (una sábana, una manta, trapos y un costal lavado), sin forma de prenda; se mecen poco.
     */
    fun DrawScope.ropaTendida(v: VistaColonos) {
        if (!hayRopa(v)) return
        val a = CasaColonos.mundo(CasaColonos.ESQUINA + 0.05f, CasaColonos.VUELO - 0.05f); val ha = CasaColonos.ALERO - 0.12f
        val b = Offset(SitioColonos.POSTE.x, SitioColonos.POSTE.z); val hb = SitioColonos.suelo(b.x, b.y) + 2.25f
        fun punto(t: Float, baja: Float = 0f): Offset {
            val w = lerpO(a, b, t); val y = ha + (hb - ha) * t - 0.35f * 4f * t * (1f - t) - baja
            return SitioColonos.p(w.x, y, w.y)
        }
        val pinta = v.pintaCerca(V3(-0.5f, 0.2f, -0.85f), punto(0.7f))
        drawPath(Path().apply { val q0 = punto(0f); moveTo(q0.x, q0.y); for (i in 1..20) { val q = punto(i / 20f); lineTo(q.x, q.y) } }, pinta(C.NEGRA).copy(alpha = 0.7f), style = Stroke(0.5f))
        val az = v.m.azar("ropa")
        val panos = listOf(0.5f to C.CAL, 0.62f to lerp(C.LADRILLO, C.TABLA, 0.25f), 0.73f to lerp(C.AZUL, C.CAL, 0.3f), 0.82f to C.GACETA, 0.9f to lerp(C.CAL, C.ESPIGA, 0.3f))
        for ((t, color) in panos) {
            if (az.real() < 0.25f) continue
            val ancho = az.entre(0.035f, 0.06f); val cae = az.entre(0.45f, 0.85f) * (if (color == C.CAL) 1.3f else 1f)
            val i0 = punto(t - ancho); val i1 = punto(t + ancho); val b0 = punto(t - ancho, cae); val b1 = punto(t + ancho, cae * az.entre(0.85f, 1.05f))
            val forma = Path().apply {
                moveTo(i0.x, i0.y); lineTo(i1.x, i1.y); lineTo(b1.x, b1.y)
                cubicTo(lerpO(b1, b0, 0.35f).x, lerpO(b1, b0, 0.35f).y + 1.2f, lerpO(b1, b0, 0.65f).x, lerpO(b1, b0, 0.65f).y - 1f, b0.x, b0.y); close()
            }
            val p = v.pincelLejos(lerpO(i0, b1, 0.5f))
            drawPath(forma, Brush.verticalGradient(listOf(p.por(color, 0.6f, 0.04f), p.por(color, 0.1f, 0.04f)), i0.y, b0.y))
            drawLine(p.por(lerp(color, C.NEGRA, 0.3f), -0.3f, 0.04f).copy(alpha = 0.5f), lerpO(i0, i1, 0.55f), lerpO(b0, b1, 0.5f), 0.6f)   // el pliegue
            for (q in listOf(i0, i1)) drawLine(p.por(C.TABLA, 0.2f, 0.04f), q + Offset(0f, -0.8f), q + Offset(0f, 1.2f), 0.9f)                     // las pinzas
        }
    }
}
