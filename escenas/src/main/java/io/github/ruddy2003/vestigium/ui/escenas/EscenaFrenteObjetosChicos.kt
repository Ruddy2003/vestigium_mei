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
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.p
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.aro
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.brillo
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.caja
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.cara
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.cilindro
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.cinta
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.conGrueso
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.curva
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.disco
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.esquinas
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.gotas
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.nieve
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.sombra
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.trazo
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjFrente.trenzado
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono

/**
 * Los objetos chicos del banco, agrandados ([ObjetosFrente.PUESTOS] dice cuánto) y contados con lo que los explica: el
 * cartucho con su muesca, encima de otro; la tira de la llave de cifrado enrollada en su lápiz, junto a las cerillas («arde en
 * dos segundos»); la credencial con su sello de bronce; el auricular con su cable de tela; el microfilm que sale de su lata;
 * la linterna de minero con su trapo rojo; la válvula encendida en el probador; y las fichas del Pozo, la de la raya delante.
 */
internal object ChicosFrente {
    private val C = ColorFrente
    private val K = ColorObjFrente
    private val X = V3(1f, 0f, 0f)
    private val Y = V3(0f, 1f, 0f)
    private val FRENTE = V3(0f, 0f, -1f)

    fun DrawScope.chico(id: String, L: LuzObjFrente, m: MarcoObjFrente) = when (id) {
        "cartucho" -> cartucho(L, m)
        "llave_cifrado" -> llave(L, m)
        "credencial" -> credencial(L, m)
        "auricular" -> auricular(L, m)
        "microfilm" -> microfilm(L, m)
        "linterna" -> linterna(L, m)
        "valvula" -> valvula(L, m)
        "ficha" -> fichas(L, m)
        else -> Unit
    }

    /** Un punto del tablero. */
    private fun p2(x: Float, z: Float) = V3(x, ObjetosFrente.ALTO, z)
    private fun plano(m: MarcoObjFrente, z: Float) = PlanoObjFrente(m, V3(0f, 0f, z), X, Y, FRENTE)

    // ---------------------------------------------------------------- El cartucho

    /** El cartucho de datos: un bloque de baquelita verde petróleo, casi negra, con su etiqueta clara, su muesca y los contactos abajo, recostado en otro. */
    private fun DrawScope.cartucho(L: LuzObjFrente, m: MarcoObjFrente) {
        val c = lerp(K.PETROLEO, K.BAQUELITA, 0.35f); val otro = m.otro(0.03f, 0f, 0.05f, -0.7f); val g = 0.034f; val rojizo = lerp(C.OXIDO, K.BAQUELITA, 0.35f)
        sombra(L, esquinas(m, -0.085f, 0.085f, 0f, 0.12f, 0f, g) + esquinas(otro, -0.085f, 0.085f, 0f, 0.036f, 0f, 0.12f))
        // El de debajo, tendido: uno rojizo, con su franja.
        caja(L, otro, -0.085f, 0.085f, 0f, 0.036f, 0f, 0.12f, rojizo, lerp(rojizo, C.HUESO_VIEJO, 0.2f))
        drawPath(poligono(plano(otro, -0.0004f).caja(-0.062f, 0.009f, 0.066f, 0.026f)), L.c(C.AMBAR, otro.n(FRENTE)))
        val f = listOf(Offset(-0.079f, 0f), Offset(0.079f, 0f), Offset(0.085f, 0.006f), Offset(0.085f, 0.114f), Offset(0.079f, 0.12f), Offset(0.068f, 0.12f), Offset(0.068f, 0.088f), Offset(0.036f, 0.088f), Offset(0.036f, 0.12f), Offset(-0.079f, 0.12f), Offset(-0.085f, 0.114f), Offset(-0.085f, 0.006f))
        conGrueso(L, m, f, 0f, g, c, lerp(c, C.HUESO_VIEJO, 0.22f), brillo = 0.4f)
        val n = m.n(FRENTE); val a = plano(m, -0.0004f); val tinta = L.c(K.PETROLEO, n); val hondo = L.c(lerp(c, C.TINTA, 0.5f), n); val resalte = L.c(lerp(c, C.HUESO_VIEJO, 0.4f), n)
        // La etiqueta, metida en su rebajo, con su franja y sus renglones.
        drawPath(poligono(a.caja(-0.074f, 0.034f, 0.03f, 0.112f)), hondo); drawPath(poligono(a.caja(-0.071f, 0.034f, 0.03f, 0.1095f)), L.c(K.PAPEL, n))
        drawPath(poligono(a.caja(-0.071f, 0.088f, 0.03f, 0.1095f)), L.c(C.OXIDO, n))
        for ((y, x) in listOf(0.075f to 0.018f, 0.062f to -0.004f, 0.049f to 0.012f)) drawLine(tinta, a.q(-0.063f, y), a.q(x, y), 1.2f, StrokeCap.Butt)
        // El agarre, a la derecha, y la ventana de la cinta, abajo, con sus contactos.
        for (i in 0..3) drawLine(resalte, a.q(0.042f, 0.036f + 0.0125f * i), a.q(0.076f, 0.036f + 0.0125f * i), 1f)
        drawPath(poligono(a.caja(-0.062f, 0f, 0.056f, 0.0235f)), L.c(C.TINTA, n)); for (i in 0..6) drawPath(poligono(a.caja(-0.056f + 0.0162f * i, 0f, -0.0475f + 0.0162f * i, 0.0155f)), L.liso(K.LATON, n, 0.9f))
        trazo(listOf(a.q(-0.084f, 0.113f), a.q(-0.078f, 0.1195f), a.q(0.0355f, 0.1195f)), PiezasObjFrente.filo(L, m, c, 0.8f), 0.8f); trazo(listOf(a.q(0.0685f, 0.1195f), a.q(0.079f, 0.1195f), a.q(0.0845f, 0.113f)), PiezasObjFrente.filo(L, m, c, 0.8f), 0.8f)
    }

    // ---------------------------------------------------------------- La llave de cifrado

    /** La llave de cifrado: la tira de papel fino con sus columnas de signos, enrollada en un lápiz; la punta suelta cae por el canto del banco (bajo la campana, el lápiz se recuesta en la caja de cerillas, para que la tira cuelgue delante). */
    private fun DrawScope.llave(L: LuzObjFrente, m: MarcoObjFrente) {
        val tapado = L.tapado; val punta = if (tapado) V3(-0.068f, 0.006f, -0.012f) else V3(-0.078f, 0.006f, -0.012f); val cola = if (tapado) V3(0.048f, 0.102f, 0.01f) else V3(0.074f, 0.0275f, 0.012f); val eje = CamaraFrente.unidad(cola - punta)
        fun s(t: Float) = punta + (cola - punta) * t
        val r = 0.0066f; val rollo = 0.0152f
        sombra(L, (if (tapado) esquinas(m, 0.002f, 0.056f, 0f, 0.042f, -0.006f, 0.013f) else esquinas(m, 0.028f, 0.086f, 0f, 0.02f, -0.01f, 0.032f)) + listOf(m.en(punta), m.en(cola), m.en(V3(-0.02f, 0f, -0.01f)), m.en(V3(0.03f, 0f, 0f))))
        // La caja de cerillas donde descansa el lápiz, y un fósforo.
        if (tapado) { caja(L, m, 0.002f, 0.056f, 0f, 0.042f, -0.006f, 0.013f, C.OXIDO, lerp(C.OXIDO_HONDO, C.TINTA, 0.35f), lerp(C.HUESO_VIEJO, C.OXIDO_HONDO, 0.3f)); cara(L, m, listOf(V3(0.036f, 0.007f, -0.0062f), V3(0.051f, 0.007f, -0.0062f), V3(0.051f, 0.035f, -0.0062f), V3(0.036f, 0.035f, -0.0062f)), FRENTE, K.PAPEL) }
        else caja(L, m, 0.03f, 0.084f, 0f, 0.019f, -0.012f, 0.03f, lerp(C.OXIDO_HONDO, C.TINTA, 0.35f), C.OXIDO, lerp(C.HUESO_VIEJO, C.OXIDO_HONDO, 0.3f))
        if (!tapado) cara(L, m, listOf(V3(0.04f, 0.0193f, -0.008f), V3(0.074f, 0.0193f, -0.008f), V3(0.074f, 0.0193f, 0.026f), V3(0.04f, 0.0193f, 0.026f)), Y, K.PAPEL)
        if (!tapado) { val z = m.q(0.062f, 0.002f, -0.04f); val w = m.q(0.1f, 0.002f, -0.028f); drawLine(L.c(K.MADERA, Y), z, w, 1.1f); drawCircle(L.c(K.TRAPO_ROJO, Y), 1.3f, z) }
        // El lápiz: la mina, la madera afilada, el esmalte y su casquillo.
        cilindro(L, m, s(0.13f), s(0.9f), r, C.AMBAR, brillo = 0.7f); cilindro(L, m, s(0.9f), s(0.94f), r * 1.06f, K.CROMO, brillo = 0.9f); cilindro(L, m, s(0.94f), s(1f), r, K.TRAPO_ROJO, brillo = 0.3f)
        cilindro(L, m, s(0.045f), s(0.135f), r * 0.32f, K.MADERA, rb = r, conTapa = false); cilindro(L, m, s(0f), s(0.05f), r * 0.05f, C.TINTA, rb = r * 0.36f, conTapa = false)
        // La punta suelta de la tira: baja del rollo, cruza el tablero y cuelga por el canto.
        val medio = if (tapado) 0.66f else 0.46f; val o = s(medio - 0.02f); val ancho = if (tapado) V3(0.0165f, 0f, 0.003f) else eje * 0.0225f; val borde = (ObjetosFrente.TABLA[0].z - m.o.z) / m.tam - 0.0016f
        // Debajo de la campana baja por delante de la caja y se enrosca en la bandeja.
        val ps = if (tapado) curva(listOf(o + V3(0f, -0.004f, -rollo), V3(o.x - 0.002f, 0.046f, -0.021f), V3(o.x - 0.005f, 0.026f, -0.022f), V3(o.x - 0.008f, 0.009f, -0.028f), V3(o.x - 0.009f, 0.003f, -0.042f), V3(o.x - 0.009f, 0.009f, -0.054f), V3(o.x - 0.008f, 0.017f, -0.05f)), 6)
        else curva(listOf(o + V3(0f, -0.004f, -rollo), V3(o.x - 0.003f, 0.004f, -0.032f), V3(o.x - 0.005f, 0.0018f, -0.055f), V3(o.x - 0.006f, 0.0016f, borde + 0.006f), V3(o.x - 0.006f, -0.006f, borde - 0.002f), V3(o.x - 0.004f, -0.03f, borde - 0.006f), V3(o.x - 0.002f, -0.055f, borde - 0.002f), V3(o.x - 0.001f, -0.068f, borde - 0.012f), V3(o.x, -0.062f, borde - 0.02f)), 6)
        val en = cinta(L, m, ps, V3(ancho.x, 0f, ancho.z), K.PAPEL, lerp(K.PAPEL, C.HUESO_VIEJO, 0.4f)); val tinta = L.v.l.tono(K.PETROLEO).copy(alpha = 0.85f)
        // Los signos: rayas largas y cortas, para que se lea cinta de telégrafo.
        fun signos(t: Float, cuantos: List<Pair<Float, Float>>) { for ((q, w) in cuantos) drawLine(tinta, en(t, q - w), en(t, q + w), 1.1f, StrokeCap.Butt) }
        for (i in 0..(if (tapado) 5 else 7)) signos((if (tapado) 0.14f else 0.44f) + (if (tapado) 0.09f else 0.057f) * i, when (i % 3) { 0 -> listOf(-0.62f to 0.12f, -0.02f to 0.28f, 0.62f to 0.12f); 1 -> listOf(-0.5f to 0.26f, 0.16f to 0.1f, 0.6f to 0.14f); else -> listOf(-0.64f to 0.1f, -0.24f to 0.1f, 0.4f to 0.32f) })
        // Las vueltas en el lápiz.
        cilindro(L, m, s(medio - 0.2f), s(medio + 0.2f), rollo, K.PAPEL, brillo = 0.1f)
        val radio = rollo * m.k; val u = (m.q(cola) - m.q(punta)).let { it / it.getDistance() }; val w = Offset(-u.y, u.x); val junta = L.c(lerp(K.PAPEL, C.TINTA, 0.42f), V3(0f, 0.3f, -0.95f)); val sig = L.c(K.PETROLEO, V3(0f, 0.3f, -0.95f))
        for (i in 0..4) { val a = m.q(s(medio - 0.16f + 0.08f * i)); val b = m.q(s(medio - 0.194f + 0.08f * i)); drawLine(junta, a - w * (radio * 0.92f), b + w * (radio * 0.92f), 0.8f)
            if (i < 4) for (d in listOf(-0.42f, 0.02f, 0.46f)) { val q = m.q(s(medio - 0.148f + 0.08f * i)) + w * (radio * d); drawLine(sig, q, q + u * 1.8f, 1.1f, StrokeCap.Butt) } }
    }

    // ---------------------------------------------------------------- La credencial

    /** La credencial del Directorio: un cartón encerado con su cabecera, sus renglones, los agujeros de los controles y el sello de bronce; de pie contra un taco. */
    private fun DrawScope.credencial(L: LuzObjFrente, m: MarcoObjFrente) {
        val taco = m.otro(0.012f, 0f, 0f, 0.35f); val h = 0.086f; val w = 0.0625f; val carton = lerp(K.CARTON, C.AMBAR, 0.1f)
        sombra(L, esquinas(m, -w, w, 0f, h, 0f, 0.004f) + esquinas(taco, -0.034f, 0.04f, 0f, 0.05f, 0.016f, 0.055f))
        caja(L, taco, -0.034f, 0.04f, 0f, 0.05f, 0.016f, 0.055f, K.MADERA)
        // La esquina cortada, como en las tarjetas perforadas; una punta, vencida del uso.
        conGrueso(L, m, listOf(Offset(-w, 0f), Offset(w, 0f), Offset(w, h - 0.003f), Offset(w - 0.004f, h), Offset(-w + 0.016f, h), Offset(-w, h - 0.016f)), 0f, 0.0042f, carton, C.HUESO_VIEJO, brillo = 0.4f)
        val n = m.n(FRENTE); val a = plano(m, -0.0004f); val tinta = L.c(K.PETROLEO, n); val clara = L.c(lerp(carton, K.PETROLEO, 0.4f), n)
        // El cartón va encerado: un reflejo ancho en diagonal.
        drawPath(poligono(a.q(-0.03f, h), a.q(-0.006f, h), a.q(-0.03f, 0f), a.q(-0.054f, 0f)), L.colorBrillo.copy(alpha = 0.16f))
        drawPath(poligono(a.caja(-0.043f, 0.066f, w - 0.004f, 0.0815f)), tinta); drawLine(L.c(K.LATON, n), a.q(-0.037f, 0.0738f), a.q(0.02f, 0.0738f), 1.3f, StrokeCap.Butt)
        for ((y, x) in listOf(0.0575f to 0.006f, 0.0495f to -0.006f, 0.0415f to 0.002f)) drawLine(tinta, a.q(-0.056f, y), a.q(x, y), 1.1f, StrokeCap.Butt)
        drawLine(clara, a.q(-0.058f, 0.0335f), a.q(0.012f, 0.0335f), 0.7f)
        // Las perforaciones de los controles, en tres filas.
        val hueco = L.c(C.TINTA, n); for ((i, fila) in listOf("110101101", "011010110", "101100101").withIndex()) for ((j, c) in fila.withIndex()) if (c == '1') drawPath(poligono(a.caja(-0.0565f + 0.0075f * j, 0.0215f - 0.0085f * i, -0.053f + 0.0075f * j, 0.0275f - 0.0085f * i)), hueco)
        // El sello de la Prefectura: el aro entre dos barras de lado a lado, como en los estandartes, en bronce, con las puntas de su cinta.
        val o = Offset(0.0345f, 0.0325f); for ((x, y) in listOf(-0.013f to -0.004f, 0.002f to -0.002f)) drawPath(poligono(a.q(o.x + x, o.y), a.q(o.x + x + 0.011f, o.y), a.q(o.x + x + 0.0125f, y), a.q(o.x + x + 0.006f, y + 0.006f), a.q(o.x + x - 0.0005f, y)), L.c(lerp(K.TRAPO_ROJO, C.TINTA, if (x < 0f) 0.2f else 0f), n))
        fun sello(r: Float, c: Color, z: Float) = drawPath(poligono(PlanoObjFrente(m, V3(0f, 0f, z), X, Y, FRENTE).disco(o.x, o.y, r)), c)
        sello(0.0232f, L.c(lerp(C.BRONCE, C.TINTA, 0.6f), n), -0.0006f); sello(0.0222f, L.liso(K.LATON, m.n(V3(0.3f, 0.5f, -0.8f)), 0.8f), -0.0025f)
        val b = PlanoObjFrente(m, V3(o.x, o.y, -0.0027f), X, Y, FRENTE); val g = L.c(lerp(C.BRONCE, C.TINTA, 0.55f), n)
        trazo(b.disco(0f, 0f, 0.0074f).let { it + it[0] }, g, 1.2f); for (y in listOf(-0.0125f, 0.0125f)) drawLine(g, b.q(-0.0183f, y), b.q(0.0183f, y), 1.1f, StrokeCap.Butt); trazo(b.arco(0f, 0f, 0.0214f, 20f, 125f), L.colorBrillo.copy(alpha = 0.7f), 0.9f)
        trazo(listOf(a.q(-w, h - 0.016f), a.q(-w + 0.016f, h), a.q(w - 0.004f, h)), PiezasObjFrente.filo(L, m, carton, 0.7f), 0.7f)
        drawPath(poligono(a.q(w, h - 0.014f), a.q(w - 0.012f, h), a.q(w - 0.0125f, h - 0.0135f)), L.c(lerp(carton, C.OXIDO_HONDO, 0.22f), n))
    }

    // ---------------------------------------------------------------- El auricular

    /** El auricular: la concha de baquelita con su almohadilla roja y su rejilla, encima de un trapo; el cable de tela, en su rollo, cuelga por el canto con la clavija. */
    private fun DrawScope.auricular(L: LuzObjFrente, m: MarcoObjFrente) {
        val alto = ObjetosFrente.ALTO; val z0 = ObjetosFrente.TABLA[0].z
        // El trapo, tendido y con un pico que cae; debajo de la campana, doblado en la bandeja.
        fun t(x: Float, z: Float) = p(x, alto + 0.012f, z)
        val trapo = L.c(K.TRAPO, LuzObjFrente.ARRIBA); val caido = L.c(K.TRAPO, CamaraFrente.unidad(V3(0.1f, 0.15f, -1f)))
        if (L.tapado) drawPath(poligono(listOf(t(1.46f, 6.6f), t(1.6f, 6.24f), t(2.22f, 6.18f), t(2.4f, 6.62f), t(2.1f, 6.94f), t(1.7f, 6.92f))), trapo) else {
            sombra(L, listOf(V3(1.42f, alto, 6.4f), V3(1.62f, alto, 6f), V3(2.42f, alto, 6.05f), V3(2.5f, alto, 6.5f), V3(1.7f, alto, 6.86f)))
        drawPath(poligono(listOf(t(1.44f, 6.42f), t(1.63f, z0), t(2.36f, z0), t(2.5f, 6.44f), t(2.2f, 6.9f), t(1.72f, 6.82f))), trapo)
        drawPath(poligono(listOf(t(1.63f, z0), t(2.36f, z0), p(2.2f, alto - 0.13f, z0 - 0.02f), p(2.06f, alto - 0.3f, z0 - 0.03f), p(1.84f, alto - 0.14f, z0 - 0.02f))), caido)
        val pliegue = lerp(caido, L.v.l.tono(C.TINTA), 0.35f); drawLine(pliegue, t(1.95f, z0), p(2.05f, alto - 0.26f, z0 - 0.03f), 0.9f); drawLine(lerp(trapo, L.colorBrillo, 0.3f), t(1.64f, z0), t(2.35f, z0), 0.8f); drawLine(pliegue.copy(alpha = 0.6f), t(1.72f, 6.8f), t(1.95f, z0), 0.8f)
        }
        // La banda de acero, que va de la concha a su apoyo de cuero, por detrás de todo.
        val eje = CamaraFrente.unidad(V3(-0.1f, 0.34f, -0.93f)); val s = V3(-0.02f, 0.038f, 0f); val lomo = m.q(s + V3(-0.004f, 0.038f, 0.008f)); val fin = p(2.3f, alto + 0.12f, 6.5f)
        val banda = Path().apply { moveTo(lomo.x, lomo.y); cubicTo(lomo.x + 3f, lomo.y - 17f, fin.x - 9f, lomo.y - 18f, fin.x - 2f, lomo.y + 2f); cubicTo(fin.x + 2.4f, lomo.y + 12f, fin.x + 1.6f, fin.y - 5f, fin.x, fin.y) }
        sombra(L, listOf(p2(2.2f, 6.44f), p2(2.4f, 6.44f), p2(2.4f, 6.56f), p2(2.2f, 6.56f)))
        drawPath(banda, L.c(C.TINTA, FRENTE), style = Stroke(4.2f, cap = StrokeCap.Round)); drawPath(banda, L.liso(K.CROMO, V3(0.2f, 0.65f, -0.75f), 0.7f), style = Stroke(2.8f, cap = StrokeCap.Round)); drawPath(banda, L.c(lerp(K.CROMO, C.TINTA, 0.6f), FRENTE), style = Stroke(0.7f))
        drawOval(L.c(C.TINTA, FRENTE), fin + Offset(-5.6f, -3.6f), Size(11.2f, 9f)); drawOval(L.c(lerp(K.CUERO, C.OXIDO, 0.2f), CamaraFrente.unidad(V3(0.3f, 0.4f, -0.9f))), fin + Offset(-4.8f, -3f), Size(9.4f, 7.4f)); drawOval(L.c(lerp(K.CUERO, C.HUESO, 0.35f), CamaraFrente.unidad(V3(0.4f, 0.7f, -0.6f))), fin + Offset(-2f, -2.2f), Size(5f, 2f))
        // El cable: tres vueltas a la derecha y la punta con la clavija.
        val alma = L.c(C.TINTA, Y); val tela = L.c(K.PETROLEO, V3(0f, 0.7f, -0.7f)); val hebra = L.c(C.HUESO_VIEJO, V3(0f, 0.7f, -0.7f)); val o = p(if (L.tapado) 2.13f else 2.2f, alto + 0.02f, if (L.tapado) 6.3f else 6.24f)
        for (i in 0..2) trenzado((0..28).map { val g = it * 6.28319f / 28; o + Offset((11.5f - i * 0.8f) * kotlin.math.cos(g) + (i % 2) * 1.2f, 3f * kotlin.math.sin(g) - 2f * i) }, alma, tela, hebra, 1.5f)
        if (!L.tapado) {
            val qs = (0..12).map { val k = it / 12f; val u = 1f - k; Offset(o.x + 8f * u * u * u + 3f * 12f * u * u * k + 3f * 9f * u * k * k + 9.4f * k * k * k, o.y + 1f * u * u * u + 3f * 5f * u * u * k + 3f * 11f * u * k * k + 20f * k * k * k) }
            trenzado(qs, alma, tela, hebra, 1.5f)
            val c = qs.last(); drawRect(L.c(K.BAQUELITA, FRENTE), c + Offset(-1.8f, -1f), Size(3.6f, 6f)); drawRect(L.liso(K.LATON, V3(0.3f, 0.3f, -0.9f), 0.9f), c + Offset(-1.1f, 5f), Size(2.2f, 6.4f)); drawCircle(L.c(K.LATON, FRENTE), 1.3f, c + Offset(0f, 11.6f))
        }
        // La concha: la copa por detrás, el canto, la almohadilla y la rejilla.
        val negro = lerp(K.BAQUELITA, C.OXIDO_HONDO, 0.12f)
        sombra(L, esquinas(m, -0.058f, 0.018f, 0.002f, 0.076f, -0.012f, 0.026f))
        cilindro(L, m, s - eje * 0.034f, s - eje * 0.006f, 0.018f, negro, rb = 0.04f, brillo = 0.9f, conTapa = false)
        cilindro(L, m, s - eje * 0.007f, s, 0.0415f, negro, brillo = 1f)
        val d = V3(1f, 0f, 0f).let { CamaraFrente.unidad(it - eje * CamaraFrente.porPunto(it, eje)) }; val h = PiezasObjFrente.cruz(d, eje).let { if (it.y < 0f) it * -1f else it }; val a = PlanoObjFrente(m, s, d, h, eje); val n = m.n(eje)
        drawPath(poligono(a.disco(0f, 0f, 0.038f)), L.c(K.TRAPO_ROJO, m.n(V3(0.1f, 0.6f, -0.8f)))); trazo(a.arco(0f, 0f, 0.0355f, 20f, 150f), L.c(lerp(K.TRAPO_ROJO, C.HUESO, 0.35f), m.n(V3(0.2f, 0.7f, -0.7f))), 1.2f)
        drawPath(poligono(a.disco(0f, 0f, 0.0285f)), L.c(lerp(K.TRAPO_ROJO, C.TINTA, 0.6f), n)); drawPath(poligono(a.disco(0f, -0.0006f, 0.0262f)), L.liso(K.CROMO, n, 0.5f))
        val hueco = L.c(C.TINTA, n); drawPath(poligono(a.disco(0f, 0f, 0.0032f, 10)), hueco)
        for ((r, cuantos) in listOf(0.0095f to 6, 0.0185f to 11)) for (i in 0 until cuantos) { val g = i * 6.28319f / cuantos + r * 40f; drawCircle(hueco, 0.95f, a.q(r * kotlin.math.cos(g), r * kotlin.math.sin(g))) }
        trazo(a.arco(0f, 0f, 0.0412f, 28f, 118f), L.colorBrillo.copy(alpha = 0.75f), 1f)
    }

    // ---------------------------------------------------------------- El microfilm

    /** El microfilm: la tira de película, con sus páginas y su perforado, que sale en ese de su lata redonda; la tapa, apoyada detrás. */
    private fun DrawScope.microfilm(L: LuzObjFrente, m: MarcoObjFrente) {
        val lata = lerp(K.CROMO, C.HIERRO_CLARO, 0.25f); val o = V3(-0.034f, 0f, 0.004f); val r = 0.027f; val h = 0.0225f
        val eje = CamaraFrente.unidad(V3(0.12f, 0.3f, -1f)); val tapa = V3(0.012f, 0.028f, 0.03f)
        sombra(L, esquinas(m, -0.062f, -0.006f, 0f, h, -0.02f, 0.03f) + esquinas(m, -0.014f, 0.038f, 0f, 0.052f, 0.024f, 0.036f)); sombra(L, esquinas(m, -0.005f, 0.07f, 0f, 0.02f, -0.02f, 0.004f))
        cilindro(L, m, tapa - eje * 0.006f, tapa, 0.029f, lata, brillo = 0.9f); val a = m.n(eje)
        val d = CamaraFrente.unidad(X - eje * eje.x); val s = PiezasObjFrente.cruz(d, eje).let { if (it.y < 0f) it * -1f else it }; val t = PlanoObjFrente(m, tapa + eje * 0.0002f, d, s, eje)
        for ((k, c) in listOf(0.0255f to lerp(lata, C.TINTA, 0.35f), 0.0245f to lerp(lata, C.HUESO, 0.25f), 0.0135f to C.OXIDO, 0.0115f to lerp(lata, C.HUESO, 0.35f))) drawPath(poligono(t.disco(0f, 0f, k)), L.liso(c, a, 0.5f))
        trazo(t.arco(0f, 0f, 0.0275f, 40f, 130f), L.colorBrillo.copy(alpha = 0.8f), 1f)
        cilindro(L, m, o, o + Y * h, r, lata, tapa = lerp(lata, C.TINTA, 0.62f), brillo = 0.9f)
        for (k in listOf(0.024f, 0.0165f, 0.009f)) trazo(aro(o + Y * (h - 0.001f), Y, k).map { m.q(it) }.let { it + it[0] }, L.c(lerp(C.TINTA, C.OXIDO_HONDO, 0.7f), Y), 1f)
        trazo(aro(o + Y * h, Y, r).map { m.q(it) }.let { it + it[0] }, L.liso(lerp(lata, C.HUESO, 0.4f), m.n(Y), 0.6f), 0.9f)
        // La ranura de la lata y la tira, de canto en el tablero.
        drawLine(L.c(C.TINTA, FRENTE), m.q(-0.0135f, 0.001f, -0.0115f), m.q(-0.0135f, h - 0.002f, -0.0115f), 1.3f)
        val w = 0.0112f; val ps = curva(listOf(V3(-0.0125f, w, -0.011f), V3(-0.002f, w, -0.02f), V3(0.014f, w, -0.021f), V3(0.029f, w, -0.009f), V3(0.042f, w, 0.005f), V3(0.057f, w, 0.006f), V3(0.069f, w, -0.006f), V3(0.067f, w, -0.021f), V3(0.054f, w, -0.025f)), 7)
        val base = lerp(C.TINTA, C.OXIDO_HONDO, 0.45f); val en = cinta(L, m, ps, V3(0f, w, 0f), base, lerp(base, C.HIERRO_CLARO, 0.2f))
        val luz = lerp(L.c(lerp(C.HUESO, C.AMBAR, 0.3f), m.n(FRENTE)), lerp(C.HUESO, C.AMBAR, 0.3f), 0.45f); val raya = L.c(C.OXIDO_HONDO, FRENTE)
        for (i in 0..5) { val u = 0.05f + 0.122f * i; val v = u + 0.094f; val f = poligono(listOf(en(u, -0.56f), en((u + v) / 2f, -0.56f), en(v, -0.56f), en(v, 0.56f), en((u + v) / 2f, 0.56f), en(u, 0.56f))); drawPath(f, luz); for (y in listOf(-0.2f, 0.2f)) drawLine(raya, en(u + 0.014f, y), en(v - 0.014f, y), 0.7f) }
        for (i in 0..21) { val u = 0.02f + 0.045f * i; for (y in listOf(-0.8f, 0.8f)) drawCircle(luz.copy(alpha = 0.9f), 0.55f, en(u.coerceAtMost(0.98f), y)) }
    }

    // ---------------------------------------------------------------- La linterna

    /** La linterna de minero: el bote de latón de la batería, la cabeza con su lente gruesa, el asa y el trapo rojo atado; de noche, su luz amarilla y corta. */
    private fun DrawScope.linterna(L: LuzObjFrente, m: MarcoObjFrente) {
        val laton = K.LATON; val oscuro = lerp(laton, C.OXIDO_HONDO, 0.5f); val prende = L.v.noche > 0.2f || L.lampara > 0.3f
        sombra(L, esquinas(m, -0.044f, 0.044f, 0f, 0.12f, -0.03f, 0.03f) + esquinas(m, -0.05f, 0.05f, 0.11f, 0.2f, -0.04f, 0.03f))
        val foco = m.q(0f, 0.152f, -0.052f)
        if (prende) { val z = ObjetosFrente.TABLA[0].z; val a = p(m.en(-0.05f, 0f, -0.06f)); mancha(a + Offset(-12f, 3f), 30f, 6f, C.VENTANA, 0.55f)
            clipPath(poligono(ObjetosFrente.TABLA.map { p(it) })) { drawPath(poligono(p(1.78f, ObjetosFrente.ALTO, 6.42f), p(1.96f, ObjetosFrente.ALTO, 6.3f), p(1.82f, ObjetosFrente.ALTO, z), p(1.2f, ObjetosFrente.ALTO, z)), C.VENTANA.copy(alpha = 0.4f)) } }
        // El bote, con sus aros y su placa.
        cilindro(L, m, V3(0f, 0f, 0f), V3(0f, 0.1f, 0f), 0.045f, laton, brillo = 0.8f, dureza = 10f)
        for ((y, g) in listOf(0f to 0.012f, 0.088f to 0.012f)) cilindro(L, m, V3(0f, y, 0f), V3(0f, y + g, 0f), 0.0475f, oscuro, brillo = 0.6f)
        cilindro(L, m, V3(0f, 0.1f, 0f), V3(0f, 0.116f, 0f), 0.044f, laton, rb = 0.026f, brillo = 0.8f, dureza = 10f)
        val f = plano(m, -0.0455f); drawPath(poligono(f.caja(-0.018f, 0.03f, 0.018f, 0.066f)), L.c(K.PETROLEO, m.n(FRENTE))); for (y in listOf(0.041f, 0.049f, 0.057f)) drawLine(L.c(C.HUESO_VIEJO, m.n(FRENTE)), f.q(-0.012f, y), f.q(0.01f - (y - 0.041f) * 0.5f, y), 0.8f)
        // El asa, por detrás de la cabeza.
        val asa = listOf(m.q(-0.04f, 0.152f, 0f), m.q(-0.042f, 0.2f, 0f), m.q(-0.024f, 0.226f, 0f), m.q(0.024f, 0.226f, 0f), m.q(0.042f, 0.2f, 0f), m.q(0.04f, 0.152f, 0f)); val arco = Path().apply { moveTo(asa[0].x, asa[0].y); cubicTo(asa[1].x, asa[1].y - 5f, asa[2].x - 1f, asa[2].y, (asa[2].x + asa[3].x) / 2f, asa[2].y); cubicTo(asa[3].x + 1f, asa[3].y, asa[4].x, asa[4].y - 5f, asa[5].x, asa[5].y) }; drawPath(arco, L.c(C.TINTA, Y), style = Stroke(3f)); drawPath(arco, L.liso(K.CROMO, V3(0.2f, 0.7f, -0.7f), 0.8f), style = Stroke(1.8f))
        // La cabeza: el tambor, el bisel y la lente.
        cilindro(L, m, V3(0f, 0.152f, 0.036f), V3(0f, 0.152f, -0.03f), 0.036f, laton, rb = 0.043f, brillo = 0.9f, dureza = 10f)
        cilindro(L, m, V3(0f, 0.152f, -0.03f), V3(0f, 0.152f, -0.05f), 0.0515f, oscuro, brillo = 0.8f)
        val a = PlanoObjFrente(m, V3(0f, 0.152f, -0.0505f), X, Y, FRENTE); val n = m.n(FRENTE); val r = 0.0435f * m.k
        drawPath(poligono(a.disco(0f, 0f, 0.0505f)), L.liso(laton, m.n(V3(0.2f, 0.4f, -0.9f)), 0.8f)); drawPath(poligono(a.disco(0f, 0f, 0.0445f)), L.c(C.TINTA, n))
        val vidrio = if (prende) listOf(Color.White, lerp(C.VENTANA, Color.White, 0.5f), C.VENTANA, C.AMBAR) else listOf(L.c(lerp(C.HUESO, C.VENTANA, 0.35f), n), L.c(lerp(C.HUESO, C.VIDRIO, 0.3f), n), L.c(lerp(K.CROMO, C.VIDRIO, 0.35f), n), L.c(lerp(C.HIERRO_CLARO, C.VIDRIO, 0.1f), n))
        drawPath(poligono(a.disco(0f, 0f, 0.0425f)), Brush.radialGradient(vidrio, foco, r * 1.05f))
        val anillo = if (prende) lerp(C.VENTANA, C.OXIDO, 0.35f).copy(alpha = 0.6f) else L.c(C.HIERRO, n).copy(alpha = 0.55f); for (k in if (prende) listOf(0.014f, 0.025f, 0.0345f) else listOf(0.024f, 0.0345f)) trazo(a.disco(0f, 0f, k).let { it + it[0] }, anillo, 0.7f)
        if (!prende) { brillo(L, foco + Offset(-2.6f, -3.2f), 2.6f, 1.5f, 0.95f); trazo(a.arco(0f, 0f, 0.036f, -70f, -10f), L.colorBrillo.copy(alpha = 0.6f), 1f) } else { mancha(foco, 22f, 20f, C.VENTANA, 0.6f); mancha(foco, 9f, 9f, Color.White, 0.6f) }
        // El trapo rojo, atado al asa.
        val q = m.q(0.036f, 0.214f, 0f); val rojo = L.c(K.TRAPO_ROJO, m.n(V3(0.3f, 0.2f, -0.9f))); val sombra = L.c(lerp(K.TRAPO_ROJO, C.TINTA, 0.4f), m.n(FRENTE)); val claro = L.c(lerp(K.TRAPO_ROJO, C.HUESO, 0.22f), m.n(V3(0.5f, 0.6f, -0.6f)))
        drawPath(Path().apply { moveTo(q.x - 1f, q.y); cubicTo(q.x + 5f, q.y + 3f, q.x + 7f, q.y + 9f, q.x + 5.6f, q.y + 17f); cubicTo(q.x + 7.4f, q.y + 18f, q.x + 9.6f, q.y + 15f, q.x + 10.6f, q.y + 16.4f); cubicTo(q.x + 11.4f, q.y + 10f, q.x + 8f, q.y + 2f, q.x + 2f, q.y - 1.6f); close() }, sombra)
        drawPath(Path().apply { moveTo(q.x - 1.4f, q.y); cubicTo(q.x + 1f, q.y + 5f, q.x - 0.6f, q.y + 12f, q.x - 1f, q.y + 20f); cubicTo(q.x + 1.6f, q.y + 21.6f, q.x + 4f, q.y + 18.6f, q.x + 7f, q.y + 20.4f); cubicTo(q.x + 7f, q.y + 13f, q.x + 6f, q.y + 5f, q.x + 2f, q.y - 1f); close() }, rojo)
        drawPath(Path().apply { moveTo(q.x + 1f, q.y + 3f); cubicTo(q.x + 3f, q.y + 8f, q.x + 2.6f, q.y + 13f, q.x + 2.2f, q.y + 18.6f) }, sombra, style = Stroke(0.9f)); drawPath(Path().apply { moveTo(q.x + 3f, q.y + 3f); cubicTo(q.x + 5f, q.y + 8f, q.x + 5.4f, q.y + 13f, q.x + 5.2f, q.y + 18f) }, claro, style = Stroke(1.1f))
        drawOval(rojo, q + Offset(-3f, -2.6f), Size(6.4f, 5f)); drawOval(claro, q + Offset(-1f, -2.2f), Size(3.4f, 2.2f))
        nieve(L, listOf(m.q(-0.026f, 0.227f, 0f), m.q(0.02f, 0.227f, 0f)), 1.8f); nieve(L, listOf(m.q(-0.024f, 0.196f, -0.02f), m.q(0f, 0.202f, -0.02f), m.q(0.02f, 0.198f, -0.02f)), 2f)
        gotas(L, listOf(f.q(-0.03f, 0.085f), f.q(0.028f, 0.05f), a.q(0f, -0.052f), a.q(0.02f, -0.047f)))
    }

    // ---------------------------------------------------------------- La válvula

    /** La válvula de cobre y cristal, puesta en el probador de baquelita: el hilo naranja encendido dentro del vidrio. */
    private fun DrawScope.valvula(L: LuzObjFrente, m: MarcoObjFrente) {
        val n = m.n(FRENTE); val negro = K.BAQUELITA; val arde = 0.55f + 0.45f * maxOf(L.v.noche, L.lampara)
        sombra(L, esquinas(m, -0.045f, 0.045f, 0f, 0.026f, -0.03f, 0.034f) + esquinas(m, -0.024f, 0.024f, 0f, 0.125f, -0.02f, 0.02f))
        // Los dos hilos que van a la batería, por detrás.
        for ((i, c) in listOf(C.OXIDO, lerp(C.HIERRO_CLARO, C.VIDRIO, 0.2f)).withIndex()) { val a = m.q(0.04f, 0.012f, 0.02f); drawPath(Path().apply { moveTo(a.x, a.y - i); cubicTo(a.x + 8f, a.y - 1f - i, a.x + 9f, a.y + 3f - 3f * i, a.x + 17f, a.y + 1f - 3f * i); cubicTo(a.x + 23f, a.y - 1f - 2f * i, a.x + 25f, a.y - 4f, a.x + 31f, a.y - 7f) }, L.c(c, V3(0f, 0.8f, -0.6f)), style = Stroke(1.4f, cap = StrokeCap.Round)) }
        caja(L, m, -0.045f, 0.045f, 0f, 0.026f, -0.03f, 0.034f, negro, lerp(negro, C.CHAPA, 0.22f), brillo = 0.6f)
        val a = plano(m, -0.0304f); drawPath(poligono(a.disco(-0.026f, 0.013f, 0.0075f, 14)), L.liso(K.CROMO, n, 0.8f)); drawLine(L.c(C.TINTA, n), a.q(-0.026f, 0.013f), a.q(-0.021f, 0.018f), 1f)
        for ((x, c) in listOf(0.004f to C.AMBAR, 0.018f to C.AMBAR, 0.032f to C.PILOTO_ROJO)) { val q = a.q(x, 0.013f); drawCircle(L.c(C.TINTA, n), 1.9f, q); drawCircle(if (x < 0.03f) L.propia(c, 0.85f) else L.c(lerp(c, C.TINTA, 0.35f), n), 1.3f, q); if (x < 0.03f) mancha(q, 4f, 4f, C.AMBAR, 0.45f) }
        cilindro(L, m, V3(0f, 0.026f, 0f), V3(0f, 0.034f, 0f), 0.0225f, C.HUESO_VIEJO, brillo = 0.4f); cilindro(L, m, V3(0f, 0.034f, 0f), V3(0f, 0.052f, 0f), 0.019f, K.COBRE, brillo = 1f, dureza = 9f)
        for (y in listOf(0.039f, 0.046f)) trazo(aro(V3(0f, y, 0f), Y, 0.0191f, 24).filter { it.z <= 0.001f }.sortedBy { it.x }.map { m.q(it) }, L.c(lerp(K.COBRE, C.TINTA, 0.5f), n), 0.7f)
        // El vidrio: un bulbo ancho que se cierra en su pezón.
        val k = m.k; fun q(x: Float, y: Float) = m.q(0f, y, 0f) + Offset(x * k, 0f)
        fun bulbo(e: Float) = Path().apply { val i = q(-0.0175f * e, 0.052f); moveTo(i.x, i.y); var u = q(-0.0275f * e, 0.066f); var w = q(-0.0285f * e, 0.082f); var z = q(-0.0265f * e, 0.096f); cubicTo(u.x, u.y, w.x, w.y, z.x, z.y)
            u = q(-0.0245f * e, 0.112f); w = q(-0.01f * e, 0.119f); z = q(-0.0036f * e, 0.12f); cubicTo(u.x, u.y, w.x, w.y, z.x, z.y); u = q(-0.003f * e, 0.127f); w = q(0.003f * e, 0.127f); z = q(0.0036f * e, 0.12f); cubicTo(u.x, u.y, w.x, w.y, z.x, z.y)
            u = q(0.01f * e, 0.119f); w = q(0.0245f * e, 0.112f); z = q(0.0265f * e, 0.096f); cubicTo(u.x, u.y, w.x, w.y, z.x, z.y); u = q(0.0285f * e, 0.082f); w = q(0.0275f * e, 0.066f); z = q(0.0175f * e, 0.052f); cubicTo(u.x, u.y, w.x, w.y, z.x, z.y); close() }
        val vidrio = L.c(lerp(C.VIDRIO, C.HUESO, 0.3f), n); val medio = q(0f, 0.084f); val iz = q(-0.028f, 0.084f); val de = q(0.028f, 0.084f)
        mancha(medio, 24f, 24f, C.AMBAR, 0.5f * arde * arde)
        drawPath(bulbo(1f), lerp(L.v.l.tono(C.HIERRO), C.OXIDO_HONDO, 0.35f).copy(alpha = 0.62f))
        clipPath(bulbo(0.98f)) {
            mancha(medio + Offset(0f, 2f), 15f, 16f, C.OXIDO, 0.85f * arde)
            // Dentro: las micas, la placa con su ventana y el hilo.
            val placa = L.c(lerp(C.HIERRO, C.CHAPA, 0.25f), n); for (x in listOf(-0.011f, 0.011f)) drawLine(L.c(K.CROMO, n), q(x, 0.052f), q(x, 0.106f), 0.8f)
            for (y in listOf(0.063f, 0.103f)) drawOval(L.c(C.HUESO, Y), q(-0.0165f, y) + Offset(0f, -1.2f), Size(0.033f * k, 2.4f))
            drawRect(placa, q(-0.0125f, 0.101f), Size(0.025f * k, 0.036f * k)); drawRect(C.TINTA, q(-0.0085f, 0.097f), Size(0.017f * k, 0.028f * k)); mancha(q(0f, 0.083f), 0.0125f * k, 0.018f * k, C.AMBAR, 0.95f)
            val hilo = Path().apply { val i = q(-0.0052f, 0.07f); moveTo(i.x, i.y); for ((x, y) in listOf(-0.0048f to 0.095f, -0.0012f to 0.095f, 0f to 0.071f, 0.0012f to 0.095f, 0.0048f to 0.095f, 0.0052f to 0.07f)) { val z = q(x, y); lineTo(z.x, z.y) } }
            drawPath(hilo, C.OXIDO.copy(alpha = 0.8f), style = Stroke(2f, join = StrokeJoin.Round)); drawPath(hilo, lerp(C.VENTANA, Color.White, 0.35f), style = Stroke(1f, join = StrokeJoin.Round))
            // El espejo de lo alto.
            drawPath(poligono(listOf(q(-0.03f, 0.13f), q(0.03f, 0.13f), q(0.03f, 0.108f), q(0.012f, 0.1055f), q(-0.012f, 0.1055f), q(-0.03f, 0.108f))), Brush.verticalGradient(listOf(L.liso(K.CROMO, m.n(V3(0f, 0.7f, -0.7f)), 0.7f), L.c(lerp(C.HIERRO, C.CHAPA, 0.3f), n).copy(alpha = 0.7f)), q(0f, 0.125f).y, q(0f, 0.105f).y))
        }
        drawPath(bulbo(0.97f), Brush.horizontalGradient(0f to vidrio.copy(alpha = 0.7f), 0.2f to vidrio.copy(alpha = 0.12f), 0.8f to vidrio.copy(alpha = 0.06f), 1f to vidrio.copy(alpha = 0.6f), startX = iz.x, endX = de.x)); drawPath(bulbo(1f), lerp(vidrio, Color.White, 0.3f).copy(alpha = 0.75f), style = Stroke(0.8f))
        drawPath(Path().apply { val i = q(-0.0205f, 0.068f); val u = q(-0.0245f, 0.082f); val z = q(-0.019f, 0.106f); moveTo(i.x, i.y); cubicTo(u.x, u.y, u.x, u.y - 3f, z.x, z.y) }, lerp(L.colorBrillo, Color.White, 0.4f).copy(alpha = 0.85f), style = Stroke(1.7f, cap = StrokeCap.Round)); drawPath(Path().apply { val i = q(0.022f, 0.074f); val z = q(0.0215f, 0.094f); moveTo(i.x, i.y); cubicTo(i.x + 1f, i.y - 3f, z.x + 0.8f, z.y + 2f, z.x, z.y) }, L.colorBrillo.copy(alpha = 0.6f), style = Stroke(1f, cap = StrokeCap.Round))
    }

    // ---------------------------------------------------------------- Las fichas del Pozo

    /** Las fichas del Pozo: tres tendidas y, recostada en ellas, la de la raya en el borde, de cara, con su agujero. */
    private fun DrawScope.fichas(L: LuzObjFrente, m: MarcoObjFrente) {
        val c = lerp(K.LATON, C.VENTANA, 0.3f); val canto = lerp(K.LATON, C.OXIDO_HONDO, 0.5f); val r = 0.019f; val g = 0.0028f; val negro = L.c(lerp(C.OXIDO_HONDO, C.TINTA, 0.75f), Y)
        fun tendida(o: V3) {
            cilindro(L, m, o, o + Y * g, r, canto, tapa = lerp(c, C.HUESO, 0.12f), brillo = 0.8f, dureza = 10f)
            trazo(aro(o + Y * g, Y, r * 0.8f, 26).map { m.q(it) }.let { it + it[0] }, L.c(canto, Y), 0.7f); drawPath(poligono(aro(o + Y * g, Y, 0.0056f).map { m.q(it) }), negro)
        }
        val pila = V3(0.012f, 0f, 0.012f); sombra(L, esquinas(m, -0.008f, 0.032f, 0f, 0.0085f, -0.008f, 0.03f) + esquinas(m, -0.03f, 0.008f, 0f, 0.037f, -0.004f, 0.006f)); sombra(L, esquinas(m, 0.016f, 0.05f, 0f, g, -0.03f, -0.002f))
        tendida(pila); tendida(pila + V3(-0.003f, g, 0.002f)); tendida(pila + V3(0.002f, 2f * g, -0.001f)); tendida(V3(0.0345f, 0f, -0.013f))
        val eje = CamaraFrente.unidad(V3(0.08f, 0.3f, -1f)); val o = V3(-0.0125f, r * 0.965f, -0.008f)
        cilindro(L, m, o - eje * g, o, r, canto, brillo = 0.9f, dureza = 8f); val n = m.n(eje)
        val d = CamaraFrente.unidad(X - eje * eje.x); val s = PiezasObjFrente.cruz(d, eje).let { if (it.y < 0f) it * -1f else it }; val a = PlanoObjFrente(m, o + eje * 0.0001f, d, s, eje)
        val q = a.q(0f, 0f); val radio = r * m.k; val luz = L.liso(lerp(c, C.HUESO, 0.25f), m.n(V3(0.3f, 0.6f, -0.7f)), 0.8f, 8f); val som = L.c(lerp(c, C.OXIDO_HONDO, 0.4f), n)
        drawPath(poligono(a.disco(0f, 0f, r)), Brush.linearGradient(listOf(som, L.c(c, n), luz), q + Offset(-radio * 0.8f, radio * 0.7f), q + Offset(radio * 0.7f, -radio * 0.8f)))
        // El reborde, el aro de puntos y el del agujero, en relieve.
        trazo(a.disco(0f, 0f, 0.0158f).let { it + it[0] }, som, 1.1f); trazo(a.arco(0f, 0f, 0.0163f, 185f, 300f), luz, 0.8f)
        for (i in 0 until 12) drawCircle(som, 0.8f, a.disco(0f, 0f, 0.0122f, 12)[i])
        drawPath(poligono(a.disco(0f, 0f, 0.0082f)), som); drawPath(poligono(a.disco(0f, 0f, 0.0076f)), luz); drawPath(poligono(a.disco(0f, 0f, 0.0056f)), negro); trazo(a.arco(0f, 0f, 0.0056f, 200f, 340f), luz, 0.7f)
        trazo(a.arco(0f, 0f, 0.0187f, 20f, 130f), L.colorBrillo.copy(alpha = 0.75f), 0.9f)
        // La raya: «hay algo debajo del vaso».
        for (h in listOf(152f)) { val i = a.arco(0f, 0f, 0.0192f, h, h, 1)[0]; val j = a.arco(0f, 0f, 0.0128f, h, h, 1)[0]; drawLine(negro, i, j, 1.9f, StrokeCap.Butt) }
        nieve(L, a.arco(0f, 0f, 0.0192f, 55f, 125f), 1.8f); gotas(L, listOf(a.q(0f, -0.0166f), a.q(0.011f, -0.0135f)), 1.6f)
    }
}
