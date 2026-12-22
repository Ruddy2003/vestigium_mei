package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.CornerRadius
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.eje
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.xEn
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.agua
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.capaSombra
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.reflejoRoto
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombra
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * El patio del desguace de Brun: el suelo de tierra roja y aceite, el borde de la **dársena** a la derecha y el **primer
 * plano**, oscuro y cálido: a un lado, la plancha de casco cortada, apoyada en su borriqueta, con la bombona del soplete y
 * la cadena; al otro, el banco de trabajo (ahí va el objeto del día); y la grúa que enmarca, con el brazo que cruza la
 * esquina y su gancho.
 */
internal object PatioFrente {
    private val C = ColorFrente
    private val CIELO = V3(0f, 1f, 0f)

    /** El borde de la dársena: paralelo a la grada, a [BORDE] metros de su eje, y de frente a [CERCA] metros de quien mira. */
    private const val BORDE = 9.4f
    private const val CERCA = 13f
    private const val FIN = 27.5f

    private val ESQUINA: V3 get() { val t = (CERCA - CamaraFrente.PROA.y + CamaraFrente.GRADA_X * BORDE) / CamaraFrente.GRADA_Z; return eje(t, BORDE, 0f) }

    /** El hueco de la dársena en el lienzo, de borde a borde. */
    private fun hueco(): List<Offset> { val a = ESQUINA; val b = eje(FIN, BORDE, 0f); return listOf(p(a), p(b), Offset(p(b).x, 141f), Offset(ANCHO + 4f, 141f), Offset(ANCHO + 4f, p(a).y)) }

    // ---------------------------------------------------------------- El suelo y la dársena

    fun DrawScope.suelo(v: VistaFrente) {
        val lejos = v.piso(lerp(C.POLVO, C.HORMIGON, 0.4f), 50f); val medio = v.piso(lerp(C.POLVO, C.TIERRA, 0.35f), 16f); val cerca = v.piso(lerp(C.TIERRA, C.OXIDO_HONDO, 0.25f), 7f)
        val hastaElMar = p(0f, 0f, 58f).y
        drawPath(poligono(listOf(Offset(-4f, hastaElMar + 0.8f), Offset(120f, hastaElMar - 0.6f), Offset(ANCHO + 4f, hastaElMar - 0.4f), Offset(ANCHO + 4f, ALTO + 4f), Offset(-4f, ALTO + 4f))),
            Brush.verticalGradient(0f to lejos, 0.28f to medio, 0.62f to lerp(medio, cerca, 0.7f), 1f to lerp(cerca, v.l.tono(C.TINTA), 0.22f), startY = hastaElMar, endY = ALTO))
        // Rodadas y aceite: bandas tendidas hacia la grada, para que el suelo no sea un vacío.
        val az = Azar(Semilla.de("frente", "suelo"))
        val aceite = lerp(v.l.tono(C.OXIDO_HONDO), v.l.tono(C.TINTA), 0.35f)
        for (u in listOf(4.2f, 6.2f)) { val f = poligono(p(eje(-14.5f, u - 0.35f, 0f)), p(eje(-14.5f, u + 0.35f, 0f)), p(eje(16f, u + 0.3f, 0f)), p(eje(16f, u - 0.3f, 0f))); drawPath(f, aceite.copy(alpha = 0.2f)) }
        // El charco de aceite y agua: un trozo de cielo en el suelo.
        val charco = Path().apply { moveTo(136f, 226f); cubicTo(148f, 221.6f, 170f, 223.6f, 186f, 222.4f); cubicTo(206f, 221f, 214f, 224f, 226f, 224.6f); cubicTo(238f, 225.4f, 232f, 229.6f, 220f, 229.4f); cubicTo(206f, 229.2f, 204f, 233.4f, 186f, 233f); cubicTo(172f, 232.6f, 170f, 230.6f, 158f, 231.4f); cubicTo(142f, 232f, 128f, 229.6f, 136f, 226f); close() }
        drawPath(charco, lerp(aceite, C.TINTA, 0.5f).copy(alpha = 0.22f), style = Stroke(4f)); drawPath(charco, lerp(lerp(aceite, v.l.tono(C.TINTA), 0.4f), v.l.medio, 0.6f))
        clipPath(charco) { if (v.noche > 0.3f) mancha(Offset(196f, 229f), 26f, 5f, VistaFrente.REFLECTOR.color, 0.6f * v.noche)
            drawOval(lerp(v.l.bajo, v.l.medio, 0.3f).copy(alpha = 0.5f), Offset(182f, 222f), Size(46f, 5f)) }
        repeat(7) { val q = Offset(az.entero(360) + 10f, 200f + az.entero(74)); val k = (q.y - 150f) / 110f; mancha(q, (16f + az.entero(26)) * k, 3.4f * k, aceite, 0.24f) }
    }

    fun DrawScope.darsena(v: VistaFrente) {
        val h = hueco(); val contorno = poligono(h)
        clipPath(contorno) {
            agua(v.l, Rect(80f, 140f, ANCHO + 4f, h[0].y + 1f), Azar(Semilla.de("frente", "darsena")), propio = C.AGUA, viento = v.m.viento * 0.5f, hondo = C.AGUA_HONDA, orilla = C.AGUA_ORILLA)
            // El reflejo del barrio, roto: ladrillo, hueco claro del reloj y las luces de la noche.
            val az = Azar(Semilla.de("frente", "reflejos")); val y = 147f
            val ladrillo = v.l.tono(C.LADRILLO_HONDO, 0.05f)
            reflejoRoto(226f, 278f, y, 26f, v.l.tono(C.HIERRO), 0.45f, az); mancha(Offset(318f, 152f), 60f, 13f, ladrillo, 0.5f); reflejoRoto(279f, 303f, y, 36f, v.l.tono(C.LADRILLO), 0.6f, az, 1.5f); reflejoRoto(306f, 384f, y, 34f, ladrillo, 0.55f, az)
            if (v.noche > 0.2f) {
                reflejoRoto(286f, 296f, y + 6f, 38f, C.VENTANA, 0.85f * v.noche, az); reflejoRoto(312f, 332f, y, 30f, C.AMBAR, 0.6f * v.noche, az)
                for (x in listOf(230f, 249f, 268f)) reflejoRoto(x - 3f, x + 3f, y, 24f, C.AMBAR, 0.5f * v.noche, az)
            }
            // El muro del patio, que baja al agua por este lado.
            val a = ESQUINA; val b = eje(FIN, BORDE, 0f); val bajo = CamaraFrente.AGUA
            val crudo = lerp(C.HORMIGON, C.HIERRO, 0.35f); val pared = lerp(v.cara(crudo, CamaraFrente.DERECHA, a), v.l.tono(crudo), 0.72f * v.noche)
            drawPath(poligono(p(a), p(b), p(b.x, bajo, b.z), p(a.x, bajo, a.z)), Brush.horizontalGradient(listOf(pared, lerp(pared, v.l.bajo, 0.12f)), p(a).x, p(b).x))
            drawPath(poligono(p(a.x, bajo + 0.35f, a.z), p(b.x, bajo + 0.35f, b.z), p(b.x, bajo, b.z), p(a.x, bajo, a.z)), lerp(pared, C.TINTA, 0.45f))
        }
        // El canto de hormigón del borde.
        val canto = v.piso(lerp(C.HORMIGON, C.HUESO, 0.3f), CERCA); val a = ESQUINA; val b = eje(FIN, BORDE, 0f); val c = eje(FIN, BORDE - 0.55f, 0f)
        val aa = eje((CERCA - 0.6f - CamaraFrente.PROA.y + CamaraFrente.GRADA_X * (BORDE - 0.55f)) / CamaraFrente.GRADA_Z, BORDE - 0.55f, 0f)
        drawPath(poligono(listOf(p(a), p(b), p(c), p(aa), Offset(ANCHO + 4f, p(aa).y), Offset(ANCHO + 4f, p(a).y))), canto)
        remolcador(v)
    }

    /** El remolcador que trajo el casco, amarrado en la dársena. */
    private fun DrawScope.remolcador(v: VistaFrente) {
        val o = Offset(262f, 178f); val en = V3(8f, 0f, 27f)
        fun q(x: Float, y: Float) = o + Offset(x, -y)
        val negro = v.cara(C.HIERRO, V3(0.2f, 0.2f, -1f), en); val oxido = v.cara(C.OXIDO, V3(0.2f, 0f, -1f), en); val hueso = v.cara(C.HUESO_VIEJO, V3(0.3f, 0.2f, -1f), en)
        val az = Azar(Semilla.de("frente", "remolcador")); reflejoRoto(o.x - 25f, o.x + 25f, o.y, 9f, v.l.tono(C.TINTA), 0.6f, az)
        drawPath(poligono(listOf(q(-28f, 9.5f), q(-23f, 0f), q(24f, 0f), q(27f, 7f), q(6f, 6.4f), q(-12f, 7f))), negro)
        drawPath(poligono(q(-24.2f, 2.4f), q(-23f, 0f), q(24f, 0f), q(24.9f, 2.2f)), oxido)
        drawPath(poligono(q(-10f, 6.8f), q(-9f, 16f), q(4f, 16f), q(6f, 6.4f)), hueso)
        drawPath(poligono(q(-8.4f, 11f), q(-8f, 14.4f), q(2.6f, 14.4f), q(3.2f, 11f)), if (v.noche > 0.3f) lerp(C.VENTANA, C.AMBAR, 0.4f) else v.l.tono(Color(0xFF2F3A3A)))
        drawPath(poligono(q(8f, 6.6f), q(8.6f, 15f), q(13f, 15f), q(13.4f, 6.8f)), oxido); drawRect(negro, q(8.4f, 16.6f), Size(4.8f, 2.6f))
        if (v.noche > 0.3f) { mancha(q(-3f, 12f), 14f, 9f, C.AMBAR, 0.4f * v.noche); reflejoRoto(o.x - 8f, o.x + 3f, o.y + 1f, 13f, C.AMBAR, 0.55f * v.noche, az) }
    }

    // ---------------------------------------------------------------- Las sombras

    /** Las sombras arrojadas en el patio: la del casco, la de la grúa y las de lo de cerca, en una sola capa. */
    fun DrawScope.sombras(v: VistaFrente) {
        val s = v.sol
        fun tumba(puntos: List<V3>, c: Color) = sombra(poligono(envolvente(puntos.map { p(V3(it.x, 0f, it.z)) } + puntos.map { p(s.cae(it)) })), c)
        capaSombra(v.r, 0.95f) { c ->
            if (v.casco.chapa > 0.3f) tumba(listOf(eje(0f, -1.9f, 4.9f), eje(0f, 1.9f, 4.9f), eje(2.6f, 3.2f, 6.1f), eje(2.6f, -3.2f, 6.1f), eje(CascoFrente.LARGO, 3.8f, 6.6f), eje(CascoFrente.LARGO, -3.8f, 6.6f)), c)
            tumba(BANCO.flatMap { (x, z) -> listOf(V3(x, 0.86f, z)) }, c)
            tumba(PLANCHA, c)
            // El alero del cobertizo que queda a la espalda, y el mástil de la grúa y su brazo, que cruzan el patio como una escalera.
            val a = GRUA; val ancho = 0.34f
            tumba(listOf(V3(a.x - ancho, 9f, a.z), V3(a.x + ancho, 9f, a.z)), c)
            if (s.dir.z < 0.2f) sombra(poligono(Offset(-6f, 222f), Offset(388f, 254f), Offset(388f, 292f), Offset(-6f, 292f)), c)
        }
    }

    // ---------------------------------------------------------------- El primer plano

    private val BANCO = listOf(xEn(272f, 6.3f) to 6.3f, xEn(352f, 6.3f) to 6.3f, xEn(352f, 6.3f) to 7.1f, xEn(272f, 6.3f) to 7.1f)

    /** El banco de trabajo de Tadeo: tablero grueso de madera con canto de hierro, patas y un estante con una caja. Encima va el objeto. */
    fun DrawScope.banco(v: VistaFrente) {
        val x0 = BANCO[0].first; val x1 = BANCO[1].first; val z0 = 6.3f; val z1 = 7.1f; val alto = 0.86f; val g = 0.1f
        val madera = lerp(Color(0xFF8A6442), C.OXIDO_HONDO, 0.25f); val en = V3((x0 + x1) / 2f, alto, z0)
        fun caja(a: Float, b: Float, za: Float, zb: Float, ya: Float, yb: Float, c: Color) {
            if (yb < CamaraFrente.OJO) drawPath(poligono(p(a, yb, za), p(b, yb, za), p(b, yb, zb), p(a, yb, zb)), v.cara(c, CIELO, V3((a + b) / 2f, yb, za)))
            if (a > 0f) drawPath(poligono(p(a, ya, za), p(a, yb, za), p(a, yb, zb), p(a, ya, zb)), v.cara(c, V3(-1f, 0f, 0f), V3(a, (ya + yb) / 2f, za)))
            drawPath(poligono(p(a, ya, za), p(b, ya, za), p(b, yb, za), p(a, yb, za)), v.cara(c, V3(0f, 0.1f, -1f), V3((a + b) / 2f, (ya + yb) / 2f, za)))
        }
        val dentro = lerp(v.l.tono(C.OXIDO_HONDO), C.TINTA, 0.6f)
        drawPath(poligono(p(x0 + 0.1f, 0f, z1), p(x1 - 0.1f, 0f, z1), p(x1 - 0.1f, alto - g, z1), p(x0 + 0.1f, alto - g, z1)), dentro.copy(alpha = 0.75f))
        caja(x0 + 0.95f, x0 + 1.4f, z0 + 0.12f, z1, 0.0f, 0.42f, lerp(C.HIERRO_CLARO, C.HIERRO, 0.4f))
        for (x in listOf(x0 + 0.06f, x1 - 0.2f)) { caja(x, x + 0.14f, z1 - 0.14f, z1, 0f, alto - g, lerp(madera, C.TINTA, 0.4f)); caja(x, x + 0.14f, z0 + 0.04f, z0 + 0.2f, 0f, alto - g, madera) }
        caja(x0, x1, z0, z1, alto - g, alto, lerp(madera, C.HUESO_VIEJO, 0.28f))
        drawLine(v.cara(C.HIERRO_CLARO, V3(0f, 0.7f, -0.7f), en), p(x0, alto, z0), p(x1, alto, z0), 1.4f)
    }

    /**
     * La plancha: un trozo del costado de otro casco, cortado con soplete y apoyado de canto. Es la misma chapa que se ve en
     * la grada, en la sombra: hueso arriba, la panza de óxido abajo, las juntas y una tronera por la que se ve el patio.
     */
    private val PLANCHA = listOf(V3(xEn(-14f, 6.6f), 0f, 6.6f), V3(xEn(56f, 6.5f), 0f, 6.5f), V3(xEn(78f, 7.2f), 1.2f, 7.2f), V3(xEn(60f, 7.4f), 1.6f, 7.4f), V3(xEn(30f, 7.5f), 2.1f, 7.5f), V3(xEn(-14f, 7.6f), 2.2f, 7.6f))

    fun DrawScope.plancha(v: VistaFrente) {
        val n = V3(0.1f, 0.25f, -0.96f); val en = V3(-2.6f, 1f, 6.9f)
        // El corte del soplete: por arriba y por la derecha, a tirones; abajo, el canto recto sobre el suelo.
        val borde = listOf(Offset(-8f, 260f), Offset(48f, 255f), Offset(52f, 240f), Offset(57f, 241f), Offset(62f, 220f), Offset(68f, 219f), Offset(73f, 193f), Offset(64f, 189f), Offset(58f, 191f), Offset(52f, 176f), Offset(43f, 179f), Offset(37f, 162f), Offset(25f, 166f), Offset(16f, 149f), Offset(3f, 153f), Offset(-8f, 143f))
        val forma = poligono(borde)
        val hueso = v.cara(C.HUESO_VIEJO, n, en, enSombra = true); val oxido = v.cara(C.OXIDO_HONDO, n, en, enSombra = true); val tinta = v.l.tono(C.TINTA)
        val canto = v.cara(lerp(C.HUESO, C.OXIDO, 0.35f), V3(0.8f, 0.5f, -0.2f), en)
        translate(2.8f, -1.4f) { drawPath(forma, lerp(canto, hueso, 0.6f * v.noche)) }
        drawPath(forma, Brush.linearGradient(listOf(lerp(hueso, canto, 0.18f), hueso, lerp(hueso, tinta, 0.25f)), Offset(66f, 150f), Offset(10f, 262f)))
        clipPath(forma) {
            // La panza, bajo la línea de flotación, y el óxido que baja del corte.
            drawPath(poligono(Offset(-8f, 226f), Offset(84f, 206f), Offset(84f, 270f), Offset(-8f, 270f)), Brush.verticalGradient(listOf(lerp(oxido, C.OXIDO, 0.12f), lerp(oxido, tinta, 0.4f)), 206f, 262f))
            drawPath(poligono(Offset(-8f, 226f), Offset(84f, 206f), Offset(84f, 209f), Offset(-8f, 229f)), lerp(hueso, tinta, 0.5f))
            for ((x, w) in listOf(6f to 9f, 46f to 7f, 62f to 6f)) drawPath(poligono(Offset(x, 146f), Offset(x + w, 146f), Offset(x + w * 0.8f, 214f), Offset(x + w * 0.3f, 210f)), Brush.verticalGradient(listOf(oxido.copy(alpha = 0.75f), Color.Transparent), 152f, 212f))
            val junta = lerp(hueso, tinta, 0.6f)
            drawLine(junta, Offset(40f, 140f), Offset(50f, 262f), 1.3f); drawLine(junta, Offset(-8f, 186f), Offset(84f, 171f), 1.3f)
            // La tronera: un hueco de esquinas redondas por el que se ve el patio.
            val o = Offset(8f, 190f)
            rotate(-6f, o) {
                drawRoundRect(junta, o + Offset(-2.4f, -2.4f), Size(28.8f, 21.8f), CornerRadius(6f)); drawRoundRect(v.piso(lerp(C.POLVO, C.HORMIGON, 0.4f), 20f), o, Size(24f, 17f), CornerRadius(4.4f))
                drawRoundRect(lerp(canto, hueso, 0.3f), o + Offset(-1f, -1f), Size(26f, 19f), CornerRadius(5f), style = Stroke(1.4f))
            }
        }
    }

    /** La bombona del soplete, de pie junto a la plancha, y la cadena en el suelo. */
    fun DrawScope.bombona(v: VistaFrente) {
        val x = 100f; val z = 6.0f; val k = CamaraFrente.k(z); val pie = p(xEn(x, z), 0f, z); val w = 0.13f * k; val h = 0.98f * k; val en = V3(xEn(x, z), 0.6f, z)
        val c = C.OXIDO; val luz = v.cara(c, V3(0.75f, 0.3f, -0.6f), en); val som = v.cara(c, V3(-0.85f, 0f, -0.4f), en); val lado = if (v.sol.dir.x >= 0f) listOf(som, luz, lerp(luz, som, 0.4f)) else listOf(lerp(luz, som, 0.4f), luz, som)
        drawOval(lerp(v.l.tono(C.OXIDO_HONDO), C.TINTA, 0.6f).copy(alpha = 0.6f), pie + Offset(-w * 1.5f, -2f), Size(w * 3f, 5f))
        val f = Path().apply { moveTo(pie.x - w, pie.y); lineTo(pie.x - w, pie.y - h + 5f); cubicTo(pie.x - w, pie.y - h - 2f, pie.x - w * 0.4f, pie.y - h - 4f, pie.x, pie.y - h - 4f); cubicTo(pie.x + w * 0.4f, pie.y - h - 4f, pie.x + w, pie.y - h - 2f, pie.x + w, pie.y - h + 5f); lineTo(pie.x + w, pie.y); cubicTo(pie.x + w * 0.5f, pie.y + 2f, pie.x - w * 0.5f, pie.y + 2f, pie.x - w, pie.y); close() }
        drawPath(f, Brush.horizontalGradient(lado, pie.x - w, pie.x + w))
        drawRect(v.cara(C.HUESO_VIEJO, V3(0.4f, 0f, -0.9f), en), Offset(pie.x - w, pie.y - h + 10f), Size(2f * w, 6f))
        drawRect(v.cara(C.HIERRO, V3(0.3f, 0.5f, -0.8f), en), Offset(pie.x - 2.6f, pie.y - h - 9f), Size(5.2f, 6f)); drawLine(v.cara(C.BRONCE, CIELO, en), Offset(pie.x - 5f, pie.y - h - 8.4f), Offset(pie.x + 5f, pie.y - h - 8.4f), 2f, StrokeCap.Round)
        // La cadena: eslabones gordos en ese, por el suelo.
        val hierro = v.cara(C.HIERRO, V3(0f, 0.8f, -0.5f), en); val brillo = v.cara(C.HIERRO_CLARO, CIELO, en)
        val pasos = 17; var antes: Offset? = null
        for (i in 0..pasos) {
            val t = i / pasos.toFloat(); val q = Offset(84f + 92f * t, 268f + 5f * kotlin.math.sin(t * 7.4f) - 7f * t); val d = antes?.let { q - it } ?: Offset(5f, 1f); antes = q
            rotate(Math.toDegrees(kotlin.math.atan2(d.y, d.x).toDouble()).toFloat(), q) {
                if (i % 2 == 0) { drawOval(hierro, q + Offset(-4.6f, -2.5f), Size(9.2f, 5f), style = Stroke(2f)); drawArc(brillo, 200f, 140f, false, q + Offset(-4.6f, -2.9f), Size(9.2f, 5f), style = Stroke(0.8f)) }
                else drawLine(hierro, q + Offset(-3.6f, 0f), q + Offset(3.6f, 0f), 2.4f, StrokeCap.Round)
            }
        }
    }

    // ---------------------------------------------------------------- La grúa que enmarca

    private val GRUA = V3(xEn(374f, 8.4f), 0f, 8.4f)

    /** Una viga de celosía entre [a] y [b], de [ancho] unidades: dos largueros con su luz y las diagonales. */
    private fun DrawScope.celosia(a: Offset, b: Offset, ancho: Float, tramos: Int, luz: Color, som: Color, grueso: Float) {
        val d = b - a; val n = Offset(-d.y, d.x) / d.getDistance() * (ancho / 2f)
        for (i in 0 until tramos) {
            val u = a + d * (i / tramos.toFloat()); val w = a + d * ((i + 1) / tramos.toFloat())
            drawLine(som, if (i % 2 == 0) u + n else u - n, if (i % 2 == 0) w - n else w + n, grueso * 0.7f)
        }
        drawLine(som, a + n, b + n, grueso, StrokeCap.Butt); drawLine(luz, a - n, b - n, grueso, StrokeCap.Butt)
    }

    /** La grúa del desguace: el mástil en el borde derecho y el brazo que cruza la esquina de arriba, con el gancho. */
    fun DrawScope.grua(v: VistaFrente) {
        val en = V3(GRUA.x, 3f, GRUA.z)
        val luz = v.cara(lerp(C.HIERRO, C.HIERRO_CLARO, 0.5f), V3(-0.4f, 0.2f, -0.9f), en); val som = v.cara(C.HIERRO, V3(-0.6f, 0f, -0.7f), en)
        val pie = p(GRUA)
        drawPath(poligono(pie + Offset(-22f, 4f), pie + Offset(24f, 4f), pie + Offset(20f, -9f), pie + Offset(-17f, -9f)), v.cara(lerp(C.HORMIGON, C.TIERRA, 0.4f), V3(0f, 0.3f, -0.9f), en))
        celosia(pie + Offset(0f, -8f), Offset(372f, -6f), 21f, 11, luz, som, 4.6f)
        celosia(Offset(376f, 26f), Offset(246f, -16f), 15f, 8, luz, som, 3.8f)
        val x = 283f; drawLine(som, Offset(x, -4f), Offset(x, 34f), 1.3f)
        drawRect(som, Offset(x - 4f, 32f), Size(8f, 7f)); drawRect(luz, Offset(x - 4f, 32f), Size(8f, 1.6f))
        drawPath(Path().apply { moveTo(x, 39f); lineTo(x, 42f); cubicTo(x + 6f, 43f, x + 5f, 51f, x - 0.5f, 50.6f); cubicTo(x - 4f, 50.4f, x - 4.6f, 47.6f, x - 4.4f, 46f) }, som, style = Stroke(2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        if (v.noche > 0.2f) {
            // El reflector, colgado del mástil hacia el casco: la luz fría de la noche.
            val f = Offset(360f, 44f); val frio = VistaFrente.REFLECTOR.color
            drawPath(poligono(f, Offset(96f, 62f), Offset(120f, 166f)), Brush.linearGradient(listOf(frio.copy(alpha = 0.16f * v.noche), frio.copy(alpha = 0.02f)), f, Offset(110f, 110f)))
            drawPath(poligono(f + Offset(-5f, -5f), f + Offset(4f, -4f), f + Offset(4f, 5f), f + Offset(-3f, 6f)), som)
            mancha(Offset(150f, 184f), 96f, 15f, frio, 0.2f * v.noche)
            mancha(f + Offset(-4f, 1f), 16f, 16f, frio, 0.75f * v.noche); drawCircle(Color.White, 3.4f, f + Offset(-4f, 1f), alpha = v.noche)
        }
    }

    /** La lámpara del banco: el ámbar de cerca. */
    fun DrawScope.lampara(v: VistaFrente) {
        val b = p(xEn(346f, 6.9f), 0.86f, 6.9f); val hierro = v.cara(C.HIERRO, V3(-0.5f, 0.4f, -0.7f), V3(2.4f, 1.2f, 6.9f))
        drawLine(hierro, b, b + Offset(1f, -30f), 1.8f); drawLine(hierro, b + Offset(1f, -30f), b + Offset(-15f, -42f), 1.8f)
        val c = b + Offset(-17f, -40f)
        drawPath(poligono(c + Offset(-8f, 6f), c + Offset(-1f, -4f), c + Offset(4f, -2f), c + Offset(6f, 7f)), v.cara(C.HIERRO_CLARO, V3(-0.4f, 0.6f, -0.6f), V3(2.4f, 1.8f, 6.8f)))
        if (v.noche > 0.2f) {
            mancha(c + Offset(-1f, 10f), 40f, 32f, C.AMBAR, 0.5f * v.noche)
            drawPath(poligono(c + Offset(-7f, 6f), c + Offset(6f, 7f), c + Offset(24f, 40f), c + Offset(-40f, 40f)), Brush.verticalGradient(listOf(C.VENTANA.copy(alpha = 0.34f * v.noche), Color.Transparent), c.y + 6f, c.y + 42f))
            drawLine(lerp(C.VENTANA, Color.White, 0.6f), c + Offset(-6.6f, 6.6f), c + Offset(5.4f, 7.4f), 2.6f, StrokeCap.Round)
            mancha(Offset(278f, 260f), 92f, 20f, C.AMBAR, 0.42f * v.noche); mancha(Offset(290f, 262f), 40f, 9f, C.VENTANA, 0.3f * v.noche)
        }
    }

    /** La parte de abajo del patio, en la sombra del cobertizo que queda a la espalda: el primer plano, oscuro. */
    fun DrawScope.penumbra(v: VistaFrente) {
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, lerp(C.OXIDO_HONDO, C.TINTA, 0.62f).copy(alpha = 0.44f * v.dia + 0.08f)), 212f, ALTO), Offset(0f, 212f), Size(ANCHO, ALTO - 212f))
    }
}
