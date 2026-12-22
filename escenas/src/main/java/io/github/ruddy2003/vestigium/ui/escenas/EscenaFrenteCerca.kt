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
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.xEn
import io.github.ruddy2003.vestigium.ui.escenas.FormasFrente.caja
import io.github.ruddy2003.vestigium.ui.escenas.FormasFrente.cilindro
import io.github.ruddy2003.vestigium.ui.escenas.FormasFrente.faja
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono

/**
 * El primer plano del desguace, oscuro y cálido, con pocas cosas grandes y encimadas: a la izquierda, **un trozo de casco**
 * de pie, con sus costillas por detrás, el bidón, las dos bombonas del soplete y, delante, **la chapa cortada** en su pila; a
 * la derecha, **el banco de trabajo** (ahí va el objeto del día) con su lámpara; la **manguera** que cruza el suelo; y
 * **la grúa** que enmarca, con el brazo en la esquina.
 */
internal object CercaFrente {
    private val C = ColorFrente
    private val CIELO = FormasFrente.ARRIBA

    /** El pie de la grúa: algo lejos, para que su sombra cruce las losas del borde, que es donde se ve. */
    val GRUA = V3(xEn(374f, 10.5f), 0f, 10.5f)

    private const val BANCO_Z0 = 6f
    private const val BANCO_Z1 = 7.2f
    private const val BANCO_ALTO = 0.92f
    private val BANCO_X0 = xEn(236f, BANCO_Z0)
    private val BANCO_X1 = xEn(384f, BANCO_Z0)

    /** El sitio del objeto del día: el centro del tablero, despejado. */
    val TABLERO: Offset get() = p((BANCO_X0 + BANCO_X1) / 2f - 0.28f, BANCO_ALTO, 6.5f)

    /** Lo alto del bidón, donde se sienta el gato a mirar. */
    val ALTO_DEL_BIDON: Offset get() = p(xEn(98f, 6.9f), 0.88f, 6.9f)

    /** Lo de cerca que echa sombra, por sus puntos de arriba. */
    val BULTOS: List<List<V3>> = listOf(
        listOf(V3(BANCO_X0, BANCO_ALTO, BANCO_Z0), V3(BANCO_X1, BANCO_ALTO, BANCO_Z0), V3(BANCO_X1, BANCO_ALTO, BANCO_Z1), V3(BANCO_X0, BANCO_ALTO, BANCO_Z1)),
        listOf(V3(xEn(84f, 6.9f), 0.88f, 6.7f), V3(xEn(112f, 6.9f), 0.88f, 6.7f), V3(xEn(112f, 6.9f), 0.88f, 7.2f), V3(xEn(84f, 6.9f), 0.88f, 7.2f)),
        listOf(V3(xEn(112f, 7.4f), 1.25f, 7.3f), V3(xEn(134f, 7.4f), 1.25f, 7.3f), V3(xEn(134f, 7.4f), 1.25f, 7.6f), V3(xEn(112f, 7.4f), 1.25f, 7.6f)),
        listOf(V3(xEn(-20f, 7.6f), 1.8f, 7.6f), V3(xEn(20f, 7.6f), 1.7f, 7.6f), V3(xEn(48f, 7.6f), 1.2f, 7.6f), V3(xEn(72f, 7.6f), 0.7f, 7.6f)),
    )

    /** La parte de abajo del patio, en la sombra del cobertizo que queda a la espalda: el primer plano, oscuro y cálido. */
    fun DrawScope.penumbra(v: VistaFrente) {
        if (v.dia < 0.06f) return                                                        // de noche ya la lleva el suelo en su color
        val c = lerp(lerp(C.OXIDO_HONDO, C.TINTA, 0.6f), C.SOMBRA, 0.4f * v.nieve); val k = 1f - 0.45f * v.nieve
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, c.copy(alpha = 0.3f * v.dia * k + 0.05f), c.copy(alpha = 0.52f * v.dia * k + 0.1f)), 206f, ALTO), Offset(0f, 206f), Size(ANCHO, ALTO - 206f))
    }

    fun DrawScope.cosas(v: VistaFrente) { mastil(v); trozo(v); bombonas(v); bidon(v); manguera(v); pila(v); banco(v); lampara(v); velo(v) }

    /** Lo de aquí vale menos que el patio: un velo cálido, por igual, de los pies hasta el borde de la dársena. */
    private fun DrawScope.velo(v: VistaFrente) {
        if (v.dia < 0.06f) return
        val c = lerp(lerp(C.OXIDO_HONDO, C.TINTA, 0.75f), Color(0xFF2B2440), 0.6f * v.tarde); val k = v.dia * (1f - 0.6f * v.nieve)
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, c.copy(alpha = (0.2f + 0.12f * v.tarde) * k), c.copy(alpha = (0.24f + 0.12f * v.tarde) * k)), 176f, 226f), Offset(0f, 176f), Size(ANCHO, ALTO - 176f))
    }

    /** La nieve posada en un canto: una cinta blanca, más gorda en medio, por los puntos dados. */
    fun DrawScope.cornisa(v: VistaFrente, puntos: List<Offset>, grueso: Float) {
        if (v.nieve < 0.12f) return
        val g = grueso * v.nieve; val f = Path().apply { puntos.forEachIndexed { i, q -> if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y) } }; val c = v.piso(v.blanca, 8f)
        drawPath(f, lerp(c, C.SOMBRA, 0.45f), style = Stroke(g * 1.3f, cap = StrokeCap.Round, join = StrokeJoin.Round)); translate(0f, -g * 0.4f) { drawPath(f, c, style = Stroke(g, cap = StrokeCap.Round, join = StrokeJoin.Round)) }
    }

    private fun contacto(v: VistaFrente) = lerp(v.l.tono(C.OXIDO_HONDO), C.TINTA, 0.7f)

    // ---------------------------------------------------------------- El trozo de casco

    /**
     * Un trozo del costado de otro casco, de pie y apoyado en sus propias costillas: la misma chapa de la grada, vista de cerca
     * y en la sombra, con su cifra de plantilla y su panza de óxido. El soplete la cortó por arriba en una sola curva; por
     * encima y por detrás asoman las costillas de hierro, que se vencen hacia dentro.
     */
    private fun DrawScope.trozo(v: VistaFrente) {
        val n = V3(0.35f, 0.2f, -0.9f); val en = V3(-3.6f, 0.9f, 7.3f); val tinta = v.l.tono(C.TINTA)
        val hueso = lerp(v.cara(lerp(C.HUESO, C.HUESO_VIEJO, 0.6f), n, en, enSombra = true), v.l.tono(C.HUESO_VIEJO), 0.35f); val oxido = v.cara(C.OXIDO_HONDO, n, en, enSombra = true); val canto = v.cara(lerp(C.HUESO, C.OXIDO, 0.22f), V3(0.6f, 0.75f, -0.2f), en)
        drawPath(poligono(Offset(-8f, 256f), Offset(76f, 251f), Offset(90f, 246f), Offset(60f, 240f), Offset(-8f, 242f)), contacto(v).copy(alpha = 0.7f))
        // Las costillas, por detrás: suben más que la chapa, se vencen hacia la derecha y las cruza un larguero; una, cortada.
        val luz = v.cara(lerp(C.HIERRO_CLARO, C.HUESO_VIEJO, 0.3f), V3(0.8f, 0.4f, -0.4f), en); val som = v.cara(lerp(C.HIERRO, C.OXIDO_HONDO, 0.35f), n, en, enSombra = true)
        for ((x, y, dx) in listOf(Triple(6f, 136f, 15f), Triple(30f, 147f, 14f), Triple(53f, 186f, 3.6f), Triple(73f, 178f, 11f))) {
            fun arco(d: Float) = Path().apply { moveTo(x + d, 250f); cubicTo(x + d, 218f, x + d, (y + 214f) / 2f, x + dx + d, y) }
            drawPath(arco(2.4f), som, style = Stroke(5f, cap = StrokeCap.Butt)); drawPath(arco(0f), luz, style = Stroke(2f, cap = StrokeCap.Butt))
        }
        drawPath(Path().apply { moveTo(8f, 159f); cubicTo(34f, 166f, 58f, 178f, 82f, 196f) }, som, style = Stroke(3.6f)); drawPath(Path().apply { moveTo(8f, 157.4f); cubicTo(34f, 164.4f, 58f, 176.4f, 82f, 194.4f) }, luz, style = Stroke(1.2f))
        // La chapa: el corte baja en una curva, con dos mordiscos del soplete.
        fun corte(d: Offset) = Path().apply { val o = d; moveTo(-8f + o.x, 256f + o.y); lineTo(76f + o.x, 250f + o.y); lineTo(78f + o.x, 222f + o.y); cubicTo(74f + o.x, 217f + o.y, 70f + o.x, 215f + o.y, 66f + o.x, 211f + o.y); lineTo(63f + o.x, 212.6f + o.y); cubicTo(56f + o.x, 200f + o.y, 44f + o.x, 190f + o.y, 32f + o.x, 183f + o.y)
            lineTo(30f + o.x, 185f + o.y); cubicTo(18f + o.x, 175f + o.y, 4f + o.x, 170f + o.y, -8f + o.x, 168f + o.y); close() }
        val forma = corte(Offset.Zero)
        drawPath(corte(Offset(2f, -2f)), lerp(canto, hueso, 0.5f * v.noche))
        drawPath(forma, Brush.linearGradient(listOf(lerp(hueso, canto, 0.3f), hueso, lerp(hueso, tinta, 0.2f)), Offset(70f, 180f), Offset(10f, 258f)))
        clipPath(forma) {
            drawRect(lerp(hueso, v.cara(C.CHAPA, n, en, enSombra = true), 0.4f), Offset(39.6f, 160f), Size(40f, 54f))
            drawPath(poligono(Offset(-8f, 230f), Offset(82f, 226f), Offset(82f, 262f), Offset(-8f, 262f)), Brush.verticalGradient(listOf(lerp(oxido, C.OXIDO, 0.1f), lerp(oxido, tinta, 0.35f)), 226f, 256f))
            // Media cifra de la numeración.
            val cifra = lerp(hueso, v.l.tono(C.HIERRO), 0.55f).copy(alpha = 0.75f); for (r in listOf(listOf(4f, 188f, 5f, 36f), listOf(4f, 203f, 20f, 5f), listOf(19f, 203f, 5f, 21f), listOf(4f, 219f, 20f, 5f))) drawRect(cifra, Offset(r[0], r[1]), Size(r[2], r[3]))
            val junta = lerp(hueso, tinta, 0.6f)
            drawLine(junta, Offset(39f, 160f), Offset(40f, 258f), 1.3f); drawLine(lerp(hueso, canto, 0.5f), Offset(40.4f, 160f), Offset(41.4f, 258f), 0.8f); drawLine(junta, Offset(39f, 214f), Offset(82f, 212.4f), 1.2f); drawLine(junta, Offset(-8f, 230f), Offset(82f, 226f), 1.6f)
            for ((x, y, l) in listOf(Triple(28f, 184f, 34f), Triple(44f, 196f, 16f), Triple(52f, 214f, 26f), Triple(66f, 213f, 18f), Triple(12f, 231f, 20f), Triple(33f, 231f, 16f))) drawPath(poligono(Offset(x, y), Offset(x + 4.6f, y), Offset(x + 3f, y + l), Offset(x + 1.6f, y + l)), Brush.verticalGradient(listOf(lerp(oxido, C.OXIDO, 0.45f).copy(alpha = 0.85f), oxido.copy(alpha = 0.1f)), y, y + l))
            for (i in 0..7) drawCircle(junta, 0.8f, Offset(36f, 176f + 8f * i)); for (i in 0..5) drawCircle(junta, 0.8f, Offset(43.6f, 200f + 8f * i))
        }
        cornisa(v, listOf(Offset(-6f, 167f), Offset(12f, 171f), Offset(28f, 179.4f)), 4.6f); cornisa(v, listOf(Offset(34f, 183f), Offset(48f, 192f), Offset(60f, 206f)), 4.2f); cornisa(v, listOf(Offset(67f, 211f), Offset(76f, 219f)), 3.4f)
        for ((x, y) in listOf(21f to 135.4f, 44f to 146.4f, 84.6f to 177.4f)) cornisa(v, listOf(Offset(x - 1.4f, y), Offset(x + 3.4f, y + 0.4f)), 3f)
    }

    // ---------------------------------------------------------------- La chapa cortada, el bidón y el soplete

    /** La pila de chapa cortada, delante de todo: crece mientras el casco mengua. */
    private fun DrawScope.pila(v: VistaFrente) {
        val cuantas = 3 + (3.4f * (1f - v.casco.chapa)).toInt(); val z = 5.5f
        drawPath(poligono(Offset(-6f, 292f), Offset(104f, 292f), Offset(112f, 280f), Offset(-6f, 276f)), contacto(v).copy(alpha = 0.7f))
        val colores = listOf(C.OXIDO_HONDO, C.HUESO_VIEJO, C.HIERRO_CLARO, C.HUESO_VIEJO, C.OXIDO, C.HUESO)
        for (i in 0 until cuantas) {
            val d = listOf(92f, 82f, 98f, 76f, 88f, 70f)[i]; val g = 0.07f; val y = 0.02f + 0.1f * i; val zz = z + listOf(0f, 0.06f, 0.02f, 0.1f, 0.05f, 0.12f)[i]
            val c = lerp(lerp(colores[i], C.OXIDO_HONDO, 0.25f), C.TINTA, 0.16f); caja(v, xEn(-40f, z), xEn(d, z), zz, zz + 0.85f, y, y + g, c, nieve = if (i == cuantas - 1) v.nieve else 0f)
            drawLine(v.cara(lerp(c, C.HUESO, 0.35f), CIELO, V3(-1.6f, y, z)), p(xEn(-40f, z), y + g, zz), p(xEn(d, z), y + g, zz), 0.9f)
            if (i == cuantas - 1) for ((x, r) in listOf(-1.9f to 0.07f, -2.55f to 0.09f)) { val o = p(x, y + g, zz + 0.45f); val k = CamaraFrente.k(zz + 0.45f); drawOval(contacto(v), o - Offset(r * k, r * k * 0.42f), Size(2f * r * k, 0.84f * r * k)) }
        }
    }

    /** El bidón del aceite, de pie, abollado y con su franja. */
    private fun DrawScope.bidon(v: VistaFrente) {
        val z = 6.9f; val x = xEn(98f, z); val r = 0.29f; val c = lerp(C.HIERRO_CLARO, C.HIERRO, 0.25f); val en = V3(x, 0.5f, z); val pie = p(x, 0f, z)
        drawOval(contacto(v).copy(alpha = 0.75f), pie + Offset(-18f, -4f), Size(36f, 9f))
        cilindro(v, x, z, r, 0f, 0.88f, c, lerp(c, C.OXIDO_HONDO, 0.5f))
        faja(v, x, z, r * 1.01f, 0.5f, 0.74f, C.OXIDO)
        val aro = v.cara(C.CHAPA, V3(0.3f, 0.4f, -0.8f), en); val w = r * CamaraFrente.k(z)
        for (y in listOf(0.02f, 0.3f, 0.86f)) { val o = p(x, y, z); drawPath(Path().apply { moveTo(o.x - w - 0.6f, o.y); val c = o.y + 3.2f * (CamaraFrente.OJO - y) / 2f; cubicTo(o.x - w * 0.6f, c, o.x + w * 0.6f, c, o.x + w + 0.6f, o.y) }, aro, style = Stroke(1.5f)) }
        val t = p(x, 0.88f, z); drawOval(v.l.tono(C.TINTA), t + Offset(-7f, -1.8f), Size(6f, 2.6f))
    }

    /** Las dos bombonas del soplete, oxígeno y gas, atadas a su carro, con sus llaves. */
    private fun DrawScope.bombonas(v: VistaFrente) {
        val z = 7.4f; val k = CamaraFrente.k(z)
        drawOval(contacto(v).copy(alpha = 0.7f), p(xEn(122f, z), 0f, z) + Offset(-18f, -3f), Size(36f, 7f))
        for ((x, h, c) in listOf(Triple(117f, 1.2f, C.OXIDO), Triple(128f, 1.3f, C.HIERRO_CLARO))) {
            val o = p(xEn(x, z), 0f, z); val w = 0.115f * k; val alto = h * k; val en = V3(xEn(x, z), 0.7f, z)
            val f = Path().apply { moveTo(o.x - w, o.y); lineTo(o.x - w, o.y - alto + 6f); cubicTo(o.x - w, o.y - alto - 1f, o.x - w * 0.5f, o.y - alto - 3f, o.x, o.y - alto - 3f); cubicTo(o.x + w * 0.5f, o.y - alto - 3f, o.x + w, o.y - alto - 1f, o.x + w, o.y - alto + 6f); lineTo(o.x + w, o.y); close() }
            drawPath(f, Brush.horizontalGradient(FormasFrente.redondo(v, c, en), o.x - w, o.x + w)); drawRect(v.cara(C.HUESO_VIEJO, V3(0.3f, 0f, -0.9f), en), Offset(o.x - w, o.y - alto + 9f), Size(2f * w, 4f))
            drawRect(v.cara(C.HIERRO, V3(0.3f, 0.5f, -0.8f), en), Offset(o.x - 2f, o.y - alto - 8f), Size(4f, 5.4f)); drawLine(v.cara(C.BRONCE, CIELO, en), Offset(o.x - 4f, o.y - alto - 7.6f), Offset(o.x + 4f, o.y - alto - 7.6f), 1.8f, StrokeCap.Round)
        }
        for ((x, h) in listOf(117f to 1.2f, 128f to 1.3f)) { val q = p(xEn(x, z), h, z); cornisa(v, listOf(q + Offset(-4f, -0.4f), q + Offset(0f, -3f), q + Offset(4f, -0.4f)), 2.6f) }
        val banda = v.cara(C.HIERRO, V3(0.3f, 0.5f, -0.8f), V3(-1.4f, 0.6f, z)); val y = p(0f, 0.55f, z).y; drawLine(banda, Offset(110f, y), Offset(135f, y), 2.2f)
    }

    /** La manguera del soplete: baja de las bombonas, cruza el suelo en ese y acaba en su rollo, al pie del banco. */
    private fun DrawScope.manguera(v: VistaFrente) {
        val roja = v.cara(C.OXIDO, V3(0f, 0.8f, -0.5f), V3(-0.6f, 0.05f, 7f)); val negra = lerp(v.l.tono(C.HIERRO), C.TINTA, 0.35f); val som = contacto(v).copy(alpha = 0.5f)
        val f = Path().apply { moveTo(128f, 184f); cubicTo(140f, 180f, 141f, 214f, 142f, 236f); cubicTo(143f, 250f, 166f, 252f, 180f, 243f); cubicTo(192f, 236f, 186f, 230f, 200f, 229f); cubicTo(212f, 228f, 206f, 240f, 214f, 246f) }
        drawPath(Path().apply { moveTo(143f, 242f); cubicTo(146f, 254f, 168f, 255f, 182f, 246f); cubicTo(194f, 239f, 188f, 233f, 202f, 232f) }, som, style = Stroke(4f, cap = StrokeCap.Round))
        drawPath(f, negra, style = Stroke(3.6f, cap = StrokeCap.Round)); drawPath(f, roja, style = Stroke(1.7f, cap = StrokeCap.Round))
        val o = Offset(221f, 248f); drawOval(som, o + Offset(-24f, -5f), Size(48f, 15f))
        for ((i, r) in listOf(21f, 18.6f, 16f, 19.4f, 17f).withIndex()) { val q = o + Offset(-r + (i % 2), -r * 0.33f - 1.9f * i); val s = Size(2f * r, r * 0.66f); drawOval(negra, q, s, style = Stroke(3.4f)); drawOval(if (i % 2 == 0) roja else lerp(roja, negra, 0.45f), q - Offset(0f, 0.5f), s, style = Stroke(1.6f)) }
    }

    // ---------------------------------------------------------------- El banco

    /** El banco de Tadeo: tablones gruesos con canto de hierro, patas de viga y, debajo, el cajón de las herramientas y una balda con chatarra fina. Encima, nada. */
    private fun DrawScope.banco(v: VistaFrente) {
        val x0 = BANCO_X0; val x1 = BANCO_X1; val z0 = BANCO_Z0; val z1 = BANCO_Z1; val alto = BANCO_ALTO; val g = 0.13f
        val madera = lerp(Color(0xFF80563A), C.OXIDO_HONDO, 0.35f); val dentro = contacto(v)
        drawPath(poligono(p(x0 - 0.05f, 0f, z0 - 0.1f), p(x1, 0f, z0 - 0.1f), p(x1, 0f, z1), p(x0, 0f, z1)), dentro.copy(alpha = 0.8f))
        drawPath(poligono(p(x0 + 0.1f, 0f, z1), p(x1, 0f, z1), p(x1, alto - g, z1), p(x0 + 0.1f, alto - g, z1)), dentro.copy(alpha = 0.9f))
        for (x in listOf(x0 + 0.1f, x1 - 0.5f)) caja(v, x, x + 0.18f, z1 - 0.2f, z1, 0f, alto - g, lerp(madera, C.TINTA, 0.5f), nieve = 0f)
        caja(v, x0 + 0.2f, x1, z0 + 0.3f, z1 - 0.1f, 0.2f, 0.27f, lerp(madera, C.TINTA, 0.25f), nieve = 0f)
        caja(v, x0 + 0.52f, x0 + 1.14f, z0 + 0.36f, z0 + 0.8f, 0.27f, 0.6f, lerp(C.HIERRO_CLARO, C.HIERRO, 0.45f), nieve = 0f)
        val asa = v.cara(C.BRONCE, V3(0f, 0.3f, -0.9f), V3(1.4f, 0.5f, 6.4f)); val q = p(x0 + 0.83f, 0.46f, z0 + 0.36f); drawLine(asa, q + Offset(-6f, 0f), q + Offset(6f, 0f), 1.6f, StrokeCap.Round)
        for ((x, r) in listOf(1.42f to 0.13f, 1.7f to 0.1f, 1.92f to 0.14f)) cilindro(v, x0 + x, z0 + 0.55f, r, 0.27f, 0.27f + r * 2.1f, if (r > 0.12f) C.OXIDO else C.HUESO_VIEJO, C.TINTA, 0f)
        for (x in listOf(x0 + 0.06f, x1 - 0.62f)) caja(v, x, x + 0.2f, z0 + 0.04f, z0 + 0.24f, 0f, alto - g, madera, nieve = 0f)
        drawLine(v.cara(lerp(madera, C.TINTA, 0.3f), FormasFrente.FRENTE, V3(1f, 0.3f, z0)), p(x0 + 0.2f, 0.12f, z0 + 0.1f), p(x1 - 0.5f, 0.12f, z0 + 0.1f), 4f)
        caja(v, x0, x1, z0, z1, alto - g, alto, madera, lerp(madera, C.HUESO_VIEJO, 0.32f), nieve = v.nieve * 0.55f)
        // Las juntas de los tablones, los cortes viejos y el canto de hierro.
        val junta = v.cara(lerp(madera, C.TINTA, 0.55f), CIELO, V3(1.8f, alto, 6.5f)).copy(alpha = 0.7f)
        for (z in listOf(6.3f, 6.6f, 6.9f)) drawLine(junta, p(x0, alto, z), p(x1, alto, z), 0.9f)
        for ((a, b) in listOf(0.18f to 6.2f, 0.34f to 6.5f, 2f to 6.75f)) drawLine(junta, p(x0 + a, alto, b), p(x0 + a + 0.14f, alto, b + 0.1f), 0.8f)
        drawLine(v.cara(C.CHAPA, V3(0f, 0.7f, -0.7f), V3(1.8f, alto, z0)), p(x0, alto, z0), p(x1, alto, z0), 1.7f)
        for (i in 0..5) drawCircle(v.cara(C.HIERRO, FormasFrente.FRENTE, V3(1.8f, alto, z0)), 1.1f, p(x0 + 0.12f + 0.46f * i, alto - g * 0.5f, z0))
    }

    /** La lámpara del banco: una campana de esmalte que cuelga de un brazo del mástil; el ámbar de cerca. */
    private fun DrawScope.lampara(v: VistaFrente) {
        val en = V3(3f, 1.9f, 7f); val hierro = v.cara(C.HIERRO, V3(-0.5f, 0.4f, -0.7f), en); val o = Offset(338f, 158f)
        drawLine(hierro, Offset(368f, 146f), Offset(334f, 143f), 2.4f, StrokeCap.Round); drawLine(hierro, Offset(367f, 158f), Offset(350f, 144.4f), 1.6f); drawLine(hierro, Offset(o.x, 143f), o, 1.2f)
        val f = Path().apply { moveTo(o.x - 2.6f, o.y - 2f); lineTo(o.x + 2.6f, o.y - 2f); lineTo(o.x + 3f, o.y + 1f); cubicTo(o.x + 9f, o.y + 3f, o.x + 12f, o.y + 7f, o.x + 12.6f, o.y + 11f); lineTo(o.x - 12.6f, o.y + 11f); cubicTo(o.x - 12f, o.y + 7f, o.x - 9f, o.y + 3f, o.x - 3f, o.y + 1f); close() }
        drawPath(f, Brush.horizontalGradient(FormasFrente.redondo(v, lerp(C.HIERRO_CLARO, C.HIERRO, 0.2f), en), o.x - 12f, o.x + 12f)); val boca = Offset(o.x - 12.6f, o.y + 9f)
        val luz = v.lumbre > 0.2f
        drawOval(if (luz) lerp(C.VENTANA, Color.White, 0.45f) else lerp(v.l.tono(C.HUESO_VIEJO), C.TINTA, 0.45f), boca, Size(25.2f, 4.6f))
        if (luz) {
            mancha(o + Offset(0f, 18f), 44f, 34f, C.AMBAR, 0.5f * v.lumbre)
            drawPath(poligono(o + Offset(-12f, 12f), o + Offset(12f, 12f), o + Offset(46f, 58f), o + Offset(-56f, 58f)), Brush.verticalGradient(listOf(C.VENTANA.copy(alpha = 0.34f * v.lumbre), Color.Transparent), o.y + 12f, o.y + 60f))
            mancha(Offset(318f, 210f), 66f, 8f, C.VENTANA, 0.45f * v.lumbre); mancha(Offset(248f, 266f), 70f, 14f, C.AMBAR, 0.3f * v.lumbre)
        }
    }

    // ---------------------------------------------------------------- La grúa que enmarca

    /** Una viga de celosía entre [a] y [b], de [ancho] unidades: dos largueros con su luz y las diagonales. */
    private fun DrawScope.celosia(a: Offset, b: Offset, ancho: Float, tramos: Int, luz: Color, som: Color, grueso: Float) {
        val d = b - a; val n = Offset(-d.y, d.x) / d.getDistance() * (ancho / 2f)
        for (i in 0 until tramos) {
            val u = a + d * (i / tramos.toFloat()); val w = a + d * ((i + 1) / tramos.toFloat())
            drawLine(som, if (i % 2 == 0) u + n else u - n, if (i % 2 == 0) w - n else w + n, grueso * 0.7f)
        }
        drawLine(som, a + n, b + n, grueso, StrokeCap.Butt); drawLine(luz, a - n, b - n, grueso, StrokeCap.Butt)
    }

    /** El mástil de la grúa, en el borde derecho, con su zapata de hormigón: el banco le tapa el pie. */
    private fun DrawScope.mastil(v: VistaFrente) {
        val en = V3(GRUA.x, 3f, GRUA.z); val pie = p(GRUA)
        val luz = lerp(v.cara(lerp(C.HIERRO, C.HIERRO_CLARO, 0.5f), V3(-0.4f, 0.2f, -0.9f), en), v.l.tono(C.HIERRO), 0.45f); val som = v.cara(C.HIERRO, V3(-0.6f, 0f, -0.7f), en)
        caja(v, GRUA.x - 0.55f, GRUA.x + 0.6f, GRUA.z - 0.45f, GRUA.z + 0.4f, 0f, 0.32f, lerp(lerp(C.HORMIGON, C.TIERRA, 0.4f), C.TINTA, 0.85f * v.noche), nieve = v.nieve * (1f - 0.75f * v.noche))   // el reflector le cae encima: sin apagarla, sería lo más claro
        celosia(pie + Offset(0f, -10f), Offset(372f, -6f), 21f, 11, luz, som, 4.6f)
    }

    /** El brazo que cruza la esquina de arriba, con su gancho y el reflector. */
    fun DrawScope.grua(v: VistaFrente) {
        val en = V3(GRUA.x, 3f, GRUA.z)
        val luz = lerp(v.cara(lerp(C.HIERRO, C.HIERRO_CLARO, 0.5f), V3(-0.4f, 0.2f, -0.9f), en), v.l.tono(C.HIERRO), 0.45f); val som = v.cara(C.HIERRO, V3(-0.6f, 0f, -0.7f), en)
        celosia(Offset(376f, 26f), Offset(246f, -16f), 15f, 8, luz, som, 3.8f)
        if (v.nieve > 0.25f) drawLine(v.l.tono(v.blanca), Offset(376f, 17f), Offset(300f, -7.6f), 2.4f * v.nieve)
        val x = 346f; drawLine(som, Offset(x, 14f), Offset(x, 34f), 1.3f)
        drawRect(som, Offset(x - 4f, 32f), Size(8f, 6f)); drawRect(luz, Offset(x - 4f, 32f), Size(8f, 1.6f))
        drawPath(Path().apply { moveTo(x, 38f); lineTo(x, 41f); cubicTo(x + 6f, 42f, x + 5f, 50f, x - 0.5f, 49.6f); cubicTo(x - 4f, 49.4f, x - 4.6f, 46.6f, x - 4.4f, 45f) }, som, style = Stroke(2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        if (v.noche > 0.2f && !v.apagado) {
            // El reflector, colgado del mástil hacia el casco: la luz fría de la noche.
            val f = Offset(360f, 44f); val frio = VistaFrente.REFLECTOR.color
            drawPath(poligono(f, Offset(96f, 62f), Offset(120f, 166f)), Brush.linearGradient(listOf(frio.copy(alpha = 0.14f * v.noche), frio.copy(alpha = 0.02f)), f, Offset(110f, 110f)))
            drawPath(poligono(f + Offset(-5f, -5f), f + Offset(4f, -4f), f + Offset(4f, 5f), f + Offset(-3f, 6f)), som)
            mancha(Offset(150f, 184f), 96f, 15f, frio, 0.2f * v.noche)
            mancha(f + Offset(-4f, 1f), 16f, 16f, frio, 0.75f * v.noche); drawCircle(Color.White, 3.4f, f + Offset(-4f, 1f), alpha = v.noche)
        }
    }
}
