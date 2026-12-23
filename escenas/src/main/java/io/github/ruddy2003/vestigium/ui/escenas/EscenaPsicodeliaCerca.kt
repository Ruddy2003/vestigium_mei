package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.RELLANO
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.calle
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.suelo
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.trazo
import io.github.ruddy2003.vestigium.ui.escenas.FormasPsicodelia.caja
import io.github.ruddy2003.vestigium.ui.escenas.FormasPsicodelia.palo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cable
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.capaSombra
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.haloDeBruma
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.rayoFijo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombra
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * El primer plano, oscuro y cálido: el rellano de madera donde se está de pie, con el antepecho de tablas y el pilar de la bola;
 * los peldaños gastados que bajan a la izquierda; y, a la derecha, el **cajón de madera clara** con sus discos y la tapa despejada (ahí va el
 * objeto del día), con el tramo de suelo libre del gato a su izquierda. Lo alumbra de noche **la lámpara del porche**, colgada del
 * alero. Enmarcan el **poste de los carteles**, entero, por dentro del borde izquierdo, con sus cables hacia la derecha y el
 * fondo, y la columna del porche con su alero.
 */
internal object CercaPsicodelia {
    private val C = ColorPsicodelia
    private val FRENTE = CamaraPsicodelia.N_FACHADA
    private val CIELO = CamaraPsicodelia.N_CIELO

    /** El borde del rellano hacia la calle, y la cabeza de la escalera. */
    private const val BORDE = 3.1f
    private const val CABEZA = 2.2f
    /** Cinco peldaños anchos y bajos, y el descanso donde la escalera dobla hacia la calle. */
    private const val PELDANOS = 5
    private const val HUELLA = 0.36f
    private const val CAIDA = 0.15f
    private const val DESCANSO = RELLANO - CAIDA * (PELDANOS + 1)
    private const val VUELTA = CABEZA + HUELLA * PELDANOS
    private const val ESQUINA = VUELTA + 1.25f
    private const val ANTEPECHO = 0.42f

    /** El poste del tendido: su sitio en la acera, lo alto del travesaño y su punta. Cae en x = 61, por dentro de la banderita. */
    private const val POSTE_S = 6.8f
    private const val POSTE_D = 3.06f
    private const val TRAVESANO = 6.02f
    private const val PUNTA = 6.4f
    /** La pintura de porche del suelo: un gris verdoso apagado, que deja ver al gato y separa el suelo de la baranda. */
    private val PINTURA = Color(0xFF9FAD9A)

    /** Con el sol a la espalda, todo esto queda a la sombra de la casa; solo a última hora le entra la luz de calle abajo. */
    private fun aLaSombra(v: VistaPsicodelia) = v.sol.luna || v.sol.d < -0.45f || v.sol.fuerza < 0.05f

    // ---------------------------------------------------------------- Los cables

    /**
     * El tendido: del brazo de la derecha del poste, una bajada a cada casa y las dos líneas que siguen calle arriba. Todo va hacia la derecha y hacia
     * el fondo: a la izquierda del poste, donde cuelga la banderita, el cielo queda limpio.
     */
    fun DrawScope.cables(v: VistaPsicodelia) {
        val c = if (v.tinta) C.PAPEL else lerp(v.l.tono(C.TINTA), v.l.bruma, 0.1f)
        val brazo = { t: Float -> p(POSTE_S, POSTE_D + t, TRAVESANO + 0.14f) }
        cable(brazo(1.1f), Offset(300f, -16f), 9f, c, 0.9f); cable(brazo(0.7f), Offset(258f, -14f), 7f, c, 0.8f)
        for ((i, h) in CasasPsicodelia.FILA.withIndex()) {
            val (s, y) = when (h.remate) { RematePsicodelia.FRONTON -> h.s1 + 0.2f to h.cornisa + 0.1f; RematePsicodelia.CORNISA -> h.s1 - 0.6f to h.alto + 0.4f; RematePsicodelia.TORRE -> h.m1 to h.cornisa + 2.2f; RematePsicodelia.LLANO -> h.s0 + 1f to h.alto }
            cable(brazo(1.1f - 0.25f * i), p(s, CamaraPsicodelia.FACHADA - 0.6f, h.base + y), listOf(12f, 8f, 6f, 4f)[i], c.copy(alpha = 0.9f), 0.7f)
        }
    }

    // ---------------------------------------------------------------- El rellano

    fun DrawScope.rellano(v: VistaPsicodelia) {
        val umbra = aLaSombra(v)
        peldanos(v, umbra)
        // El suelo del rellano, de tablas pintadas de gris verdoso; el paso de la gente lo ha dejado en la madera.
        val planta = trazo(calle(CABEZA, 0.4f, RELLANO), calle(CABEZA, BORDE, RELLANO), calle(-1.6f, BORDE, RELLANO), calle(-1.6f, 0.4f, RELLANO))
        drawPath(planta, v.cara(lerp(C.ESCALERA, C.TINTA, 0.25f), CIELO, calle(0.8f, 2.6f, RELLANO), enSombra = true))
        val az = Azar(Semilla.de("psicodelia", "tablas"))
        for (i in 0..11) {
            val s = CABEZA - 0.32f * i; val gasto = (1f - kotlin.math.abs(s - 1.3f) / 1.4f).coerceIn(0f, 1f); val c = if (v.tinta) lerp(C.ESCALERA, C.GASTADO, 0.12f + 0.6f * gasto * (if (i % 2 == 0) 1f else 0.7f)) else lerp(PINTURA, if (i % 2 == 0) C.PIZARRA else C.CREMA, 0.05f + 0.05f * (i % 3))
            // Cada tabla, en dos trozos de luz: el de cerca de la calle y el de los pies.
            for ((d0, d1) in listOf(0.4f to 2.15f, 2.15f to BORDE)) drawPath(trazo(calle(s, d0, RELLANO), calle(s, d1, RELLANO), calle(s - 0.295f, d1, RELLANO), calle(s - 0.295f, d0, RELLANO)), v.cara(c, CIELO, calle(s - 0.15f, (d0 + d1) / 2f, RELLANO), enSombra = umbra))
            if (!v.tinta) pisado(v, i, s, umbra)
            // La pintura saltada: donde pisa la gente queda la madera en hilachas a lo largo de la tabla.
            if (!v.tinta) repeat(3) { val d = az.entre(1.5f, 2.9f); val l = az.entre(0.12f, 0.4f); val x = s - az.entre(0.05f, 0.24f); drawLine(v.cara(if (az.real() < 0.6f) lerp(C.GASTADO, C.CREMA, 0.2f) else lerp(PINTURA, C.TINTA, 0.5f), CIELO, calle(x, d, RELLANO), enSombra = umbra).copy(alpha = 0.55f), p(calle(x, d, RELLANO)), p(calle(x, d + l, RELLANO)), az.entre(0.7f, 1.8f), StrokeCap.Round) }
        }
        antepecho(v, umbra)
        sombrasDelRellano(v)
        if (v.tinta) with(TintaPsicodelia) { charco(planta) } else if (v.noche > 0.05f) charco(v, planta)
        botellas(v, umbra); maceta(v, umbra); pasamanos(v, umbra); columna(v, umbra); cajon(v, umbra)
        if (v.m.con("parque")) with(DiasPsicodelia) { ramo(v, p(calle(CABEZA, BORDE, RELLANO + 0.98f)) + Offset(0f, 6f), 12f) }
    }

    /**
     * El paso gastado: de la cabeza de la escalera hacia la puerta de esta casa, que queda a la espalda, la pintura se ha ido y se ve la madera. En cada
     * tabla, un trozo con las puntas rotas, y en su borde la capa de pintura vieja, más clara.
     */
    private fun DrawScope.pisado(v: VistaPsicodelia, i: Int, s: Float, umbra: Boolean) {
        val k = (CABEZA - s) / 0.95f; if (k > 1f) return
        val az = Azar(Semilla.de(Semilla.de("psicodelia", "pisado"), "$i")); val medio = 1.72f - 0.3f * k; val ancho = 0.66f - 0.26f * k + az.entre(-0.08f, 0.08f)
        val punta = List(8) { az.entre(-0.1f, 0.1f) }
        fun trozo(crece: Float) = poligono((0..3).map { p(calle(s - 0.012f - 0.09f * it, medio - ancho - crece + punta[it], RELLANO)) } + (3 downTo 0).map { p(calle(s - 0.012f - 0.09f * it, medio + ancho + crece + punta[4 + it], RELLANO)) })
        val en = calle(s - 0.15f, medio, RELLANO); drawPath(trozo(0.05f), v.cara(lerp(PINTURA, C.CREMA, 0.4f), CIELO, en, enSombra = umbra)); drawPath(trozo(0f), v.cara(lerp(C.GASTADO, C.PERLA, 0.12f + 0.1f * (i % 2)), CIELO, en, enSombra = umbra))
        // La veta de la madera vista.
        repeat(3) { val x = s - 0.05f - 0.09f * it; val d = medio + az.entre(-0.8f, 0.2f) * ancho; drawLine(v.cara(C.ESCALERA, CIELO, en, enSombra = umbra).copy(alpha = 0.5f), p(calle(x, d, RELLANO)), p(calle(x, d + ancho * az.entre(0.3f, 0.7f), RELLANO)), 0.7f, StrokeCap.Round) }
    }

    /**
     * Los peldaños que bajan a la izquierda hasta el descanso, donde la escalera dobla hacia la calle. Se leen por la línea quebrada del
     * borde y por las huellas: el canto gastado, claro, y detrás la sombra del peldaño de arriba.
     */
    private fun DrawScope.peldanos(v: VistaPsicodelia, umbra: Boolean) {
        val huella = if (v.tinta) lerp(C.ESCALERA, C.GASTADO, 0.35f) else lerp(PINTURA, C.PIZARRA, 0.12f); val pisada = lerp(C.GASTADO, C.PERLA, 0.15f)
        // El descanso, sin antepecho: por encima de él se ve bajar la calle.
        drawPath(trazo(calle(VUELTA, 0.4f, DESCANSO), calle(VUELTA, BORDE + 0.1f, DESCANSO), calle(ESQUINA, BORDE + 0.1f, DESCANSO), calle(ESQUINA, 0.4f, DESCANSO)), v.cara(huella, CIELO, calle(VUELTA + 0.6f, 2.4f, DESCANSO), enSombra = umbra))
        for (i in 0..3) { val s = VUELTA + 0.31f * i + 0.28f; drawPath(trazo(calle(s, 0.4f, DESCANSO), calle(s, BORDE + 0.1f, DESCANSO), calle(s + 0.03f, BORDE + 0.1f, DESCANSO), calle(s + 0.03f, 0.4f, DESCANSO)), v.cara(C.ESCALERA, CIELO, calle(s, 2.4f, DESCANSO), enSombra = true)) }
        for ((s0, s1, d0, d1) in listOf(listOf(VUELTA, ESQUINA, BORDE - 0.02f, BORDE + 0.1f), listOf(ESQUINA - 0.12f, ESQUINA, 0.4f, BORDE + 0.1f)))
            drawPath(trazo(calle(s0, d0, DESCANSO), calle(s1, d0, DESCANSO), calle(s1, d1, DESCANSO), calle(s0, d1, DESCANSO)), v.cara(lerp(C.GASTADO, C.CREMA, 0.25f), CIELO, calle(s0, d1, DESCANSO), enSombra = umbra))
        for (i in PELDANOS downTo 1) {
            val s = CABEZA + HUELLA * (i - 1); val y = RELLANO - CAIDA * i; val en = calle(s, 2.4f, y)
            fun faja(a: Float, b: Float, c: Color, sombra: Boolean) = drawPath(trazo(calle(s + a, 0.4f, y), calle(s + a, BORDE + 0.1f, y), calle(s + b, BORDE + 0.1f, y), calle(s + b, 0.4f, y)), v.cara(c, CIELO, en, enSombra = sombra))
            // La huella, con la sombra del peldaño de arriba, y el canto gastado.
            faja(0f, HUELLA, huella, umbra)
            // Por el medio, la pintura se la llevaron los zapatos.
            if (!v.tinta) { val g = 0.62f + 0.1f * (i % 2); drawPath(trazo(calle(s + 0.02f, 1.8f - g, y), calle(s + 0.02f, 1.8f + g, y), calle(s + HUELLA, 1.92f + g, y), calle(s + HUELLA, 1.68f - g, y)), v.cara(pisada, CIELO, en, enSombra = umbra)) }
            faja(0f, 0.12f, lerp(C.ESCALERA, C.TINTA, 0.35f), true); faja(HUELLA - 0.09f, HUELLA, lerp(C.GASTADO, C.CREMA, 0.25f), umbra)
        }
        // El canto del rellano, también gastado.
        drawPath(trazo(calle(CABEZA - 0.02f, 0.4f, RELLANO), calle(CABEZA - 0.02f, BORDE, RELLANO), calle(CABEZA + 0.05f, BORDE, RELLANO), calle(CABEZA + 0.05f, 0.4f, RELLANO)), v.cara(lerp(C.GASTADO, C.CREMA, 0.25f), CIELO, calle(CABEZA, 2.4f, RELLANO), enSombra = umbra))
        // El periódico de la mañana, enrollado, donde lo tiró el repartidor.
        val a = p(calle(CABEZA + 0.62f, 2.5f, RELLANO - CAIDA * 2 + 0.04f)); val b = p(calle(CABEZA + 0.56f, 2.02f, RELLANO - CAIDA * 2 + 0.04f)); val en = calle(CABEZA + 0.6f, 2.2f, 1f)
        val papel = v.cara(C.MOLDURA, CIELO, en, enSombra = umbra).let { if (v.tinta) C.PAPEL else lerp(it, v.l.tono(C.MOLDURA), 0.45f * v.dia) }
        drawLine(v.cara(lerp(C.MOLDURA, C.SOMBRA, 0.3f), FRENTE, en, enSombra = true), a + Offset(0.5f, 1.2f), b + Offset(0.5f, 1.2f), 6f, StrokeCap.Round); drawLine(papel, a, b, 4.6f, StrokeCap.Round); drawLine(v.cara(C.PUERTA, CIELO, en, enSombra = umbra), (a + b) / 2f + Offset(-2.2f, -1.6f), (a + b) / 2f + Offset(2f, 2f), 1.1f)
    }

    /** El antepecho de tablas del borde, con su remate ancho. */
    private fun DrawScope.antepecho(v: VistaPsicodelia, umbra: Boolean) {
        val a = 0f - 1.6f; val y = RELLANO + ANTEPECHO; val en = calle(1f, BORDE, y)
        drawPath(trazo(calle(CABEZA, BORDE, RELLANO), calle(a, BORDE, RELLANO), calle(a, BORDE, y), calle(CABEZA, BORDE, y)), v.cara(lerp(C.ESCALERA, C.TINTA, 0.2f), FRENTE, en, enSombra = true))
        for (i in 0..9) { val s = CABEZA - 0.1f - 0.4f * i; drawPath(trazo(calle(s, BORDE, RELLANO + 0.06f), calle(s - 0.37f, BORDE, RELLANO + 0.06f), calle(s - 0.37f, BORDE, y - 0.05f), calle(s, BORDE, y - 0.05f)), v.cara(C.ESCALERA, FRENTE, calle(s - 0.18f, BORDE, y - 0.2f), enSombra = umbra)) }
        caja(v, a, CABEZA + 0.05f, BORDE - 0.1f, BORDE + 0.22f, y, y + 0.07f, C.ESCALERA, tapa = lerp(C.GASTADO, C.ESCALERA, 0.2f), enSombra = umbra)
    }

    /** El pilar de la bola, el pasamanos que baja con los peldaños y el pilar de la vuelta. */
    private fun DrawScope.pasamanos(v: VistaPsicodelia, umbra: Boolean) {
        val alto = 0.84f; val fin = VUELTA + 0.05f
        fun paso(s: Float) = RELLANO - CAIDA * (s - CABEZA) / HUELLA
        val c = v.cara(C.MADERA, FRENTE, calle(3.2f, BORDE, 1.4f), enSombra = umbra)
        for (i in 1..PELDANOS) { val s = CABEZA + HUELLA * (i - 0.5f); val q = calle(s, BORDE, paso(s)); val k = CamaraPsicodelia.k(q.z)
            // Cada balaústre, torneado: el palo y su nudo.
            val x = p(calle(s, BORDE, RELLANO - CAIDA * i)); val z = p(calle(s, BORDE, paso(s) + alto)); drawLine(c, x, z, 0.06f * k, StrokeCap.Butt); drawLine(c, x + (z - x) * 0.42f, x + (z - x) * 0.6f, 0.095f * k, StrokeCap.Round) }
        val a = calle(CABEZA, BORDE, RELLANO + alto + 0.05f); val b = calle(fin, BORDE, paso(fin) + alto + 0.05f)
        drawPath(trazo(a, b, calle(fin, BORDE, paso(fin) + alto - 0.1f), calle(CABEZA, BORDE, RELLANO + alto - 0.1f)), c)
        drawPath(trazo(a, b, calle(fin, BORDE - 0.12f, paso(fin) + alto + 0.05f), calle(CABEZA, BORDE - 0.12f, RELLANO + alto + 0.05f)), v.cara(C.GASTADO, CIELO, a, enSombra = umbra))
        for ((s, y) in listOf(fin to DESCANSO, CABEZA to RELLANO)) {
            val h = if (s > CABEZA) 1.1f else 1.02f
            val en = calle(s, BORDE, y + 0.6f); val k = CamaraPsicodelia.k(en.z); val arriba = p(calle(s, BORDE, y + h)); val abajo = p(calle(s, BORDE, y - 0.1f))
            palo(v, abajo, arriba, 0.2f * k, 0.18f * k, C.ESCALERA, en, enSombra = umbra)
            // Las molduras del pilar y su capitel.
            for ((t, w) in listOf(0.34f to 0.23f, 0.8f to 0.22f)) { val q = abajo + (arriba - abajo) * t; drawRect(v.cara(C.GASTADO, FRENTE, en, enSombra = umbra), Offset(q.x - w / 2f * k, q.y), Size(w * k, 0.04f * k)); drawRect(v.cara(C.TINTA, FRENTE, en, enSombra = true), Offset(q.x - 0.1f * k, q.y + 0.04f * k), Size(0.2f * k, 0.02f * k)) }
            drawRect(v.cara(C.GASTADO, FRENTE, en, enSombra = umbra), Offset(arriba.x - 0.14f * k, arriba.y - 0.02f * k), Size(0.28f * k, 0.07f * k))
            bola(v, arriba + Offset(0f, -0.13f * k), 0.13f * k, en, umbra)
        }
    }

    private fun DrawScope.bola(v: VistaPsicodelia, c: Offset, r: Float, en: V3, umbra: Boolean) {
        val n = CamaraPsicodelia.unidad(V3(-0.3f, 0.5f, -0.6f)); val luz = v.cara(C.GASTADO, n, en, enSombra = umbra); val fondo = v.cara(lerp(C.ESCALERA, C.TINTA, 0.15f), FRENTE, en, enSombra = true)
        drawCircle(fondo, r, c); drawCircle(v.cara(C.ESCALERA, FRENTE, en, enSombra = umbra), r * 0.78f, c + Offset(-r * 0.14f, -r * 0.16f)); drawCircle(luz, r * 0.4f, c + Offset(-r * 0.26f, -r * 0.34f))
        if (v.noche > 0.2f && !v.tinta) drawCircle(v.cara(C.GASTADO, CamaraPsicodelia.unidad(V3(0.7f, 0.5f, -0.4f)), en), r * 0.36f, c + Offset(r * 0.42f, -r * 0.3f))
    }

    /** Las botellas de leche vacías, en la repisa del antepecho, junto al pilar, para el repartidor. */
    private val BOTELLAS = listOf(1.86f to 3.18f, 1.7f to 3.1f)
    private fun DrawScope.botellas(v: VistaPsicodelia, umbra: Boolean) {
        for ((s, d) in BOTELLAS) {
            val en = calle(s, d, RELLANO + ANTEPECHO + 0.07f); val q = p(en); val k = CamaraPsicodelia.k(en.z); val w = 0.062f * k; val h = 0.27f * k
            val forma = Path().apply { moveTo(q.x - w, q.y); lineTo(q.x - w, q.y - h * 0.55f); cubicTo(q.x - w, q.y - h * 0.74f, q.x - w * 0.5f, q.y - h * 0.74f, q.x - w * 0.5f, q.y - h * 0.9f); lineTo(q.x - w * 0.62f, q.y - h); lineTo(q.x + w * 0.62f, q.y - h); lineTo(q.x + w * 0.5f, q.y - h * 0.9f); cubicTo(q.x + w * 0.5f, q.y - h * 0.74f, q.x + w, q.y - h * 0.74f, q.x + w, q.y - h * 0.55f); lineTo(q.x + w, q.y); close() }
            drawPath(forma, v.cara(Color(0xFFC9D3CE), FRENTE, en, enSombra = umbra).copy(alpha = if (v.tinta) 1f else 0.85f)); if (v.tinta) continue
            drawLine(v.cara(Color.White, CIELO, en, enSombra = umbra), q + Offset(-w * 0.45f, -h * 0.1f), q + Offset(-w * 0.45f, -h * 0.55f), w * 0.4f, StrokeCap.Round); drawLine(v.cara(C.PIZARRA, FRENTE, en, enSombra = true), q + Offset(w * 0.7f, -h * 0.05f), q + Offset(w * 0.7f, -h * 0.55f), w * 0.4f)
        }
    }

    /** El geranio en su lata, en la repisa del antepecho, contra la columna. */
    private fun DrawScope.maceta(v: VistaPsicodelia, umbra: Boolean) {
        val en = calle(0.27f, BORDE + 0.05f, RELLANO + ANTEPECHO + 0.07f); val q = p(en); val k = CamaraPsicodelia.k(en.z); val barro = Color(0xFFA0603F); val h = 0.25f * k; val w = 0.115f * k
        drawPath(poligono(Offset(q.x - w * 0.8f, q.y), Offset(q.x + w * 0.8f, q.y), Offset(q.x + w, q.y - h), Offset(q.x - w, q.y - h)), v.cara(barro, FRENTE, en, enSombra = true))
        drawPath(poligono(Offset(q.x - w * 0.8f, q.y), Offset(q.x + w * 0.1f, q.y), Offset(q.x + w * 0.2f, q.y - h), Offset(q.x - w, q.y - h)), v.cara(barro, V3(-0.5f, 0.2f, -0.8f), en, enSombra = umbra))
        drawRect(v.cara(lerp(barro, C.GASTADO, 0.4f), FRENTE, en, enSombra = umbra), Offset(q.x - w * 1.12f, q.y - h * 1.12f), Size(w * 2.24f, h * 0.22f))
        val az = Azar(Semilla.de("psicodelia", "mata")); val hoja = Color(0xFF5B6E45); val centro = Offset(q.x, q.y - h * 1.75f)
        for (tono in 0..2) repeat(15) {
            val r = az.entre(0.04f, 0.075f) * k; val c = centro + Offset(az.entre(-1f, 1f) * w * 1.75f, az.entre(-0.8f, 0.8f) * h * 0.72f - tono * h * 0.12f)
            drawOval(v.cara(lerp(hoja, if (tono == 0) C.TINTA else C.SALVIA, listOf(0.4f, 0f, 0.4f)[tono]), if (tono == 2) CIELO else FRENTE, en, enSombra = umbra || tono == 0), Offset(c.x - r, c.y - r * 0.7f), Size(r * 2f, r * 1.4f))
        }
        for (i in 0..3) { val c = centro + Offset(w * listOf(-1.1f, 0.1f, 1.2f, -0.35f)[i], -h * listOf(0.5f, 0.95f, 0.45f, 0.1f)[i]); for (j in 0..3) drawCircle(v.cara(lerp(C.PUERTA, Color(0xFFD96F58), 0.4f + 0.2f * (j % 2)), if (j > 1) CIELO else FRENTE, en, enSombra = umbra), 0.026f * k, c + Offset(0.03f * k * (j % 2), 0.02f * k * (j / 2))) }
    }

    // ---------------------------------------------------------------- El cajón

    /** El cajón, en los ejes de quien mira y un poco ladeado: su centro, su medio ancho, su medio fondo y su alto. */
    private const val CAJON_X = 1.02f
    private const val CAJON_Z = 2.42f
    private const val CAJON_A = 0.4f
    private const val CAJON_B = 0.22f
    private const val CAJON_ALTO = 0.68f
    private val NEGRURA = lerp(ColorPsicodelia.MADERA, ColorPsicodelia.TINTA, 0.6f)
    private val GIRO = Math.toRadians(-7.0)
    /** La tapa: lo que vuela a cada lado, de dónde a dónde va de fondo y su altura, en medidas del cajón. */
    private const val TAPA_VUELO = 1.03f
    private const val TAPA_DELANTE = -1.06f
    private const val TAPA_DETRAS = 1.04f
    private const val TAPA_Y = 1.03f
    private fun enCajon(x: Float, z: Float, y: Float): V3 { val c = kotlin.math.cos(GIRO).toFloat(); val s = kotlin.math.sin(GIRO).toFloat(); return V3(CAJON_X + x * CAJON_A * c - z * CAJON_B * s, RELLANO + y * CAJON_ALTO, CAJON_Z + x * CAJON_A * s + z * CAJON_B * c) }

    /**
     * El alto de la tapa del cajón y sus cuatro esquinas (delante a la izquierda y a la derecha, detrás a la derecha y a la izquierda), en los ejes de
     * quien mira: ahí se posan los objetos del día ([ObjetosPsicodelia]).
     */
    internal const val TAPA_ALTO = RELLANO + TAPA_Y * CAJON_ALTO
    internal val TAPA: List<V3> = listOf(-TAPA_VUELO to TAPA_DELANTE, TAPA_VUELO to TAPA_DELANTE, TAPA_VUELO to TAPA_DETRAS, -TAPA_VUELO to TAPA_DETRAS).map { (x, z) -> enCajon(x, z, TAPA_Y) }

    /**
     * El cajón de fruta, de madera clara, de lado y con la boca hacia acá: dentro, la fila de discos; encima, la tapa despejada, que es el sitio de los
     * objetos del día.
     */
    private fun DrawScope.cajon(v: VistaPsicodelia, umbra: Boolean) {
        val n = CamaraPsicodelia.unidad(V3(kotlin.math.sin(GIRO).toFloat(), 0f, -kotlin.math.cos(GIRO).toFloat())); val lado = CamaraPsicodelia.unidad(V3(-kotlin.math.cos(GIRO).toFloat(), 0f, -kotlin.math.sin(GIRO).toFloat())); val en = enCajon(0f, -1f, 0.6f)
        fun cara(a: V3, b: V3, c: V3, d: V3, color: Color, normal: V3, sombra: Boolean = umbra) = V3((a.x + c.x) / 2f, (a.y + c.y) / 2f, (a.z + c.z) / 2f).let { q -> v.cara(color, normal, q, enSombra = sombra).let { drawPath(trazo(a, b, c, d), if (v.tinta || !sombra || color == NEGRURA) it else lerp(it, v.l.tono(color), 0.5f * v.dia)) } }
        fun frente(x0: Float, x1: Float, y0: Float, y1: Float, color: Color, z: Float = -1f, sombra: Boolean = umbra) = cara(enCajon(x0, z, y0), enCajon(x1, z, y0), enCajon(x1, z, y1), enCajon(x0, z, y1), color, n, sombra)
        // El costado, con sus listones, y el hueco.
        for (i in 0..2) { val y0 = 0.02f + 0.33f * i; cara(enCajon(-1f, -1f, y0), enCajon(-1f, 1f, y0), enCajon(-1f, 1f, y0 + 0.28f), enCajon(-1f, -1f, y0 + 0.28f), lerp(C.PINO, C.GASTADO, 0.2f), lado) }
        frente(-1f, 1f, 0f, 1f, NEGRURA, sombra = true)
        // Los discos: los lomos, de canto, unos más salidos que otros, y uno ladeado de cara.
        val lomos = listOf(C.OCRE, C.PUERTA, C.CREMA, C.AZUL_VERDE, C.TINTA, C.OCRE, C.MOLDURA, C.OXIDO, C.AZUL, C.CREMA, C.PUERTA, C.SALVIA, C.TINTA, C.AMARILLO); val az = Azar(Semilla.de("psicodelia", "discos")); var x = -0.82f
        for (c in lomos) { val w = az.entre(0.05f, 0.09f); frente(x, x + w, 0.08f, az.entre(0.68f, 0.78f), c, -0.98f, sombra = umbra); x += w + 0.012f }
        cara(enCajon(x + 0.02f, -0.96f, 0.08f), enCajon(x + 0.5f, -0.96f, 0.1f), enCajon(x + 0.44f, -0.7f, 0.78f), enCajon(x + 0.1f, -0.7f, 0.76f), C.AZUL_VERDE, n)
        val q = p(enCajon(x + 0.27f, -0.9f, 0.44f)); drawOval(v.cara(C.AMARILLO, n, en, enSombra = umbra), Offset(q.x - 4.6f, q.y - 5.4f), Size(9.2f, 10.8f)); drawOval(v.cara(C.PUERTA, n, en, enSombra = umbra), Offset(q.x - 2.4f, q.y - 2.9f), Size(4.8f, 5.8f))
        // El bastidor de la boca: los dos cantos, el listón de abajo y el de arriba, con la sombra que da adentro.
        frente(-0.9f, 0.9f, 0.76f, 0.86f, NEGRURA, -0.99f, sombra = true)
        frente(-1f, -0.86f, 0f, 1f, C.PINO); frente(0.86f, 1f, 0f, 1f, C.PINO); frente(-1f, 1f, 0f, 0.1f, lerp(C.PINO, C.GASTADO, 0.25f)); frente(-1f, 1f, 0.84f, 1f, lerp(C.PINO, C.MOLDURA, 0.12f))
        if (!v.tinta) for (i in 0..2) { val a = p(enCajon(-0.55f + 0.42f * i, -1.01f, 0.965f)); val b = p(enCajon(-0.25f + 0.42f * i, -1.01f, 0.9f)); drawLine(v.cara(C.PUERTA, n, en, enSombra = umbra).copy(alpha = 0.6f), a, b.copy(y = a.y), 2.2f, StrokeCap.Butt) } // el sello de la fruta, gastado
        // La tapa: tres tablas claras, despejadas.
        for (i in 0..2) { val z0 = TAPA_DELANTE + 0.71f * i; val z1 = z0 + 0.68f; cara(enCajon(-TAPA_VUELO, z0, TAPA_Y), enCajon(TAPA_VUELO, z0, TAPA_Y), enCajon(TAPA_VUELO, z1, TAPA_Y), enCajon(-TAPA_VUELO, z1, TAPA_Y), lerp(C.PINO, C.MOLDURA, 0.25f + 0.12f * (i % 2)), CIELO) }
        cara(enCajon(-TAPA_VUELO, TAPA_DELANTE, 0.99f), enCajon(TAPA_VUELO, TAPA_DELANTE, 0.99f), enCajon(TAPA_VUELO, TAPA_DELANTE, TAPA_Y), enCajon(-TAPA_VUELO, TAPA_DELANTE, TAPA_Y), lerp(C.PINO, C.MOLDURA, 0.4f), n)
    }

    /** El charco de la lámpara del porche en las tablas del rellano. */
    private fun DrawScope.charco(v: VistaPsicodelia, planta: Path) {
        val q = Offset(262f, 276f)
        clipPath(planta) { scale(2f, 0.62f, q) { drawCircle(Brush.radialGradient(0f to C.AMBAR.copy(alpha = 0.34f * v.noche), 0.55f to C.AMBAR.copy(alpha = 0.16f * v.noche), 1f to Color.Transparent, center = q, radius = 66f), 66f, q, blendMode = BlendMode.Plus) } }
    }

    private fun DrawScope.sombrasDelRellano(v: VistaPsicodelia) {
        if (v.tinta) return
        val sol = v.sol; val base = listOf(-1f to -1f, 1f to -1f, 1f to 1f, -1f to 1f)
        // A última hora entra el sol de calle abajo: el cajón y los balaústres se tumban sobre las tablas.
        if (!aLaSombra(v)) clipRect(60f, 170f, 380f, 286f) { capaSombra(v.r) { c ->
            fun cae(q: V3): Offset { val t = (q.y - RELLANO) / sol.dir.y.coerceAtLeast(0.2f); return p(V3(q.x - sol.dir.x * t, RELLANO, q.z - sol.dir.z * t)) }
            sombra(poligono(envolvente(base.flatMap { (a, b) -> listOf(p(enCajon(a, b, 0f)), cae(enCajon(a, b, 1f))) })), c)
            for (i in 0..PELDANOS) { val s = CABEZA + HUELLA * (i - 0.5f).coerceAtLeast(0f); val w = if (i == 0) 0.1f else 0.035f; val a = calle(s - w, BORDE, RELLANO); val b = calle(s + w, BORDE, RELLANO); val h = V3(0f, 0.95f, 0f); sombra(poligono(p(a), cae(a + h), cae(b + h), p(b)), c) }
        } }
        val deNoche = v.noche > 0.3f; val quieta = if (deNoche) rayoFijo(0.3f, 50f, 0.75f * v.noche, C.SOMBRA) else rayoFijo(0.3f, 50f, 0.62f, C.SOMBRA)
        clipRect(60f, 170f, 380f, 286f) { capaSombra(quieta) { c ->
            if (deNoche) {
                // La lámpara está encima del cajón: su sombra se abre hacia la izquierda, y la del pilar, hacia la escalera.
                val f = VistaPsicodelia.PORCHE
                fun cae(q: V3): Offset { val t = (f.y - RELLANO) / (f.y - q.y).coerceAtLeast(0.3f); return p(V3(f.x + (q.x - f.x) * t, RELLANO, f.z + (q.z - f.z) * t)) }
                sombra(poligono(envolvente(base.flatMap { (a, b) -> listOf(p(enCajon(a, b, 0f)), cae(enCajon(a, b, 1f))) })), c)
            } else {
                sombra(poligono(envolvente(base.flatMap { (a, b) -> listOf(p(enCajon(a * 1.02f, b, 0f)), p(enCajon(a * 1.02f - 0.24f, b + 0.35f, 0f))) })), c)
            }
            // Bajo el antepecho, la franja que nunca ve la luz.
            sombra(trazo(calle(CABEZA, BORDE - 0.16f, RELLANO), calle(-1.6f, BORDE - 0.16f, RELLANO), calle(-1.6f, BORDE, RELLANO), calle(CABEZA, BORDE, RELLANO)), c.copy(alpha = 0.55f))
        } }
    }

    // ---------------------------------------------------------------- La columna, el alero y su lámpara

    private fun DrawScope.columna(v: VistaPsicodelia, umbra: Boolean) {
        val en = calle(0.02f, 3.02f, 3f); val k = CamaraPsicodelia.k(en.z); val abajo = p(calle(0.02f, 3.02f, RELLANO)); val arriba = p(calle(0.02f, 3.02f, 4.3f))
        // El fuste, en tres alturas, para que la lámpara lo alumbre a su altura y no por igual.
        for (i in 0..2) { val a = abajo + (arriba - abajo) * (i / 3f); val b = abajo + (arriba - abajo) * ((i + 1) / 3f); palo(v, a, b, (0.19f - 0.013f * i) * k, (0.177f - 0.013f * i) * k, C.ESCALERA, calle(0.02f, 3.02f, 1.7f + 1.03f * i), enSombra = umbra) }
        for ((y, w, h) in listOf(Triple(RELLANO + 0.55f, 0.26f, 0.09f), Triple(RELLANO + 0.95f, 0.23f, 0.06f), Triple(3.85f, 0.24f, 0.08f))) {
            val q = p(calle(0.02f, 3.02f, y)); drawRect(v.cara(C.GASTADO, FRENTE, calle(0.02f, 3.02f, y), enSombra = umbra), Offset(abajo.x - w / 2f * k, q.y), Size(w * k, h * k)); drawRect(v.cara(C.TINTA, FRENTE, en, enSombra = true), Offset(abajo.x - 0.09f * k, q.y + h * k), Size(0.18f * k, 0.025f * k))
        }
        drawRect(v.cara(C.ESCALERA, FRENTE, en, enSombra = umbra), Offset(abajo.x - 0.14f * k, abajo.y - 0.34f * k), Size(0.28f * k, 0.36f * k))
    }

    /** El alero del porche, en la esquina de arriba a la derecha, con su ménsula, y la lámpara de esmalte que cuelga de él. */
    fun DrawScope.alero(v: VistaPsicodelia) {
        val umbra = aLaSombra(v); val en = calle(0f, 3.02f, 4.6f); val oscuro = v.cara(lerp(C.ESCALERA, C.TINTA, 0.3f), FRENTE, en, enSombra = true)
        val fin = 0.56f; val y = 4.36f
        // La ménsula, de la columna al vuelo.
        val a = p(calle(0.08f, 3.02f, 3.62f)); val b = p(calle(0.36f, 3.02f, y))
        drawPath(Path().apply { moveTo(a.x, a.y); cubicTo(a.x - 2f, b.y + 14f, b.x + 6f, b.y + 9f, b.x, b.y); lineTo(a.x + 3f, b.y - 4f); close() }, v.cara(C.ESCALERA, FRENTE, en, enSombra = umbra))
        // El techo del porche, por debajo, con sus tablas, y la viga del borde.
        drawPath(trazo(calle(fin, 3.17f, y), calle(-2.2f, 3.17f, y), calle(-2.2f, 1.6f, y), calle(fin, 1.6f, y)), oscuro)
        if (!v.tinta) { val raya = v.cara(C.TINTA, FRENTE, en, enSombra = true); for (i in 0..5) drawLine(raya, p(calle(fin - 0.25f * i, 3.1f, y)), p(calle(fin - 0.25f * i, 1.6f, y)), 0.7f) }
        caja(v, -2.2f, fin, 2.9f, 3.2f, y - 0.02f, y + 0.24f, C.ESCALERA, enSombra = umbra)
        drawPath(trazo(calle(fin, 3.3f, y + 0.2f), calle(-2.2f, 3.3f, y + 0.2f), calle(-2.2f, 2.8f, y + 0.4f), calle(fin, 2.8f, y + 0.4f)), oscuro)
        lampara(v, umbra)
    }

    private fun DrawScope.lampara(v: VistaPsicodelia, umbra: Boolean) {
        val f = VistaPsicodelia.PORCHE; val q = p(f); val k = CamaraPsicodelia.k(f.z); val techo = p(V3(f.x, 4.36f, f.z)); val hierro = v.cara(C.TINTA, FRENTE, f, enSombra = true); val enciende = v.noche
        if (enciende > 0.05f && !v.tinta) { haloDeBruma(q, (0.62f + 0.3f * v.niebla) * k, (0.55f + 0.3f * v.niebla) * k, C.AMBAR, 0.85f * enciende) }
        drawLine(hierro, techo + Offset(0f, -4f), q + Offset(0f, -0.16f * k), 1.2f)
        // La campana de esmalte verde, blanca por dentro, y la bombilla.
        val esmalte = lerp(C.AZUL_VERDE, C.TINTA, 0.35f); val w = 0.17f * k; val h = 0.15f * k
        val dentro = if (v.tinta) C.PAPEL else lerp(v.cara(C.MOLDURA, CIELO, f, enSombra = true), lerp(C.VENTANA, Color.White, 0.45f), enciende)
        drawOval(dentro, Offset(q.x - w, q.y - 0.035f * k), Size(2f * w, 0.085f * k))
        drawPath(Path().apply { moveTo(q.x - w, q.y); cubicTo(q.x - w * 0.8f, q.y - h * 0.75f, q.x - w * 0.35f, q.y - h * 0.8f, q.x - w * 0.24f, q.y - h * 1.25f); lineTo(q.x + w * 0.24f, q.y - h * 1.25f); cubicTo(q.x + w * 0.35f, q.y - h * 0.8f, q.x + w * 0.8f, q.y - h * 0.75f, q.x + w, q.y); close() }, if (v.tinta) C.ULTRAMAR else v.cara(esmalte, V3(-0.4f, 0.3f, -0.8f), en = f + V3(0f, 0.6f, 0f), enSombra = umbra))
        drawCircle(if (v.tinta) C.PAPEL else lerp(v.cara(C.MOLDURA, FRENTE, f, enSombra = umbra), Color(0xFFFFF4D2), enciende), 0.05f * k, q + Offset(0f, 0.02f * k))
    }

    // ---------------------------------------------------------------- El poste

    /** De dónde salen los banderines de los días de `parque`. */
    fun atadura(): Offset = p(calle(POSTE_S, POSTE_D, 4.9f))

    /** El poste del tendido, de madera, con el travesaño en lo alto y los carteles a la altura de la vista, unos encima de otros. */
    fun DrawScope.poste(v: VistaPsicodelia) {
        if (v.m.con("parque")) with(DiasPsicodelia) { camino(v, atadura()) }
        val b = suelo(POSTE_S); val en = calle(POSTE_S, POSTE_D, 1f); val k = CamaraPsicodelia.k(en.z)
        // La sombra de la casa le llega hasta media altura; de ahí para arriba le da el sol.
        val corte = if (v.sol.d < -0.05f && !v.sol.luna) (6.4f - v.sol.dir.y * (POSTE_D + 0.5f) / -v.sol.d).coerceIn(b, PUNTA) else b
        val abajo = p(calle(POSTE_S, POSTE_D, b)); val arriba = p(calle(POSTE_S, POSTE_D, PUNTA)); val q = p(calle(POSTE_S, POSTE_D, corte)); val t = (q.y - abajo.y) / (arriba.y - abajo.y)
        val w0 = 0.44f * k; val w1 = 0.36f * k; val wm = w0 + (w1 - w0) * t
        // El travesaño, por detrás del palo, con sus tirantes y los aisladores de la derecha. Por la izquierda acaba en x = 44, a unos puntos del canto de la banderita.
        val z0 = p(calle(POSTE_S, POSTE_D - 0.4f, TRAVESANO)); val z1 = p(calle(POSTE_S, POSTE_D + 1.25f, TRAVESANO)); val madera = v.cara(lerp(C.MADERA, C.TINTA, 0.2f), FRENTE, calle(POSTE_S, POSTE_D, TRAVESANO))
        drawPath(poligono(Offset(z0.x, z0.y - 2.4f), Offset(z1.x, z1.y - 1.9f), Offset(z1.x, z1.y + 1.9f), Offset(z0.x, z0.y + 2.6f)), madera)
        drawLine(madera, p(calle(POSTE_S, POSTE_D + 0.75f, TRAVESANO)), p(calle(POSTE_S, POSTE_D, TRAVESANO - 0.7f)), 1.3f)
        for (i in listOf(0.45f, 0.7f, 0.9f, 1.12f)) { val a = p(calle(POSTE_S, POSTE_D + i, TRAVESANO)); drawLine(v.cara(C.MOLDURA, CIELO, en), a + Offset(0f, -2f), a + Offset(0f, -5f), 1.8f, StrokeCap.Round) }
        cartelesDeLado(v, k)
        if (t < 0.98f) palo(v, q, arriba, wm, w1, C.MADERA, calle(POSTE_S, POSTE_D, 5f)); if (t > 0.02f) palo(v, abajo, q + Offset(0f, -0.6f), w0, wm, C.MADERA, en, enSombra = true)
        // La veta y las grietas del palo, y la chapa con su número.
        if (!v.tinta) { val az = Azar(Semilla.de("psicodelia", "poste")); val vetas = Path(); repeat(9) { val x = abajo.x + az.entre(-0.42f, 0.42f) * w1; val y = az.entre(4f, 210f); vetas.moveTo(x, y); vetas.lineTo(x + az.entre(-0.5f, 0.5f), y + az.entre(14f, 38f)) }
            drawPath(vetas, v.cara(C.TINTA, FRENTE, en, enSombra = true).copy(alpha = 0.45f), style = Stroke(0.7f)) }
        val c = p(calle(POSTE_S, POSTE_D, 4.2f)); drawRect(v.cara(C.PERLA, FRENTE, en, enSombra = corte > 4.2f), Offset(c.x - 2.6f, c.y - 1.8f), Size(5.2f, 3.6f))
        carteles(v, k)
    }

    /**
     * Los papeles del poste: grapas y restos cuando no hay carteles; de uno a cinco, según el arco `carteles` (tres delante, con madera entre ellos,
     * y dos en las otras caras, [cartelesDeLado]); y encima, el nuevo de hoy (la clave
     * `carteles`), más grande y recién puesto.
     */
    private fun DrawScope.carteles(v: VistaPsicodelia, k: Float) {
        val n = EscenaPsicodelia.cartelesDelPoste(v.m); val x = p(calle(POSTE_S, POSTE_D, 1f)).x
        restos(v, x, k)
        val sitios = listOf(Offset(0.3f, 169f), Offset(-0.6f, 215f), Offset(0.8f, 122f)); val giros = listOf(-3f, 4f, 5f)
        for (i in 0 until minOf(n, 3)) cartel(v, Offset(x + sitios[i].x, sitios[i].y), 0.58f * k, 0.8f * k, giros[i], i, false)
        if (v.m.con("carteles")) cartel(v, Offset(x + 1f, 162f), 0.72f * k, 1.02f * k, 2.5f, 5 + v.m.ficha.temporada % 2, false)
    }

    /** El cuarto y el quinto, grapados en las otras caras del palo: asoman por detrás, en los huecos que dejan los de delante, medio arrancados. */
    private fun DrawScope.cartelesDeLado(v: VistaPsicodelia, k: Float) {
        val n = EscenaPsicodelia.cartelesDelPoste(v.m); val x = p(calle(POSTE_S, POSTE_D, 1f)).x
        if (n > 3) cartel(v, Offset(x + 9.5f, 192f), 0.42f * k, 0.8f * k, 5f, 3, true)
        if (n > 4) cartel(v, Offset(x - 9.5f, 146f), 0.42f * k, 0.8f * k, -5f, 4, true)
    }

    /** Lo que queda de los carteles viejos: las grapas y las esquinas de papel que nadie arranca. */
    private fun DrawScope.restos(v: VistaPsicodelia, x: Float, k: Float) {
        val az = Azar(Semilla.de("psicodelia", "grapas")); val en = calle(POSTE_S, POSTE_D, 1f)
        repeat(8) { val q = Offset(x + az.entre(-0.15f, 0.15f) * k, az.entre(118f, 236f)); val a = az.entre(1.6f, 3.4f)
            drawPath(poligono(q, q + Offset(a, az.entre(-0.8f, 0.6f)), q + Offset(a * 0.8f, a * az.entre(0.7f, 1.3f)), q + Offset(a * 0.2f, a * az.entre(0.5f, 1f))), v.cara(if (it % 3 == 0) C.CREMA else C.MOLDURA, FRENTE, en, enSombra = true)) }
        repeat(14) { val q = Offset(x + az.entre(-0.17f, 0.17f) * k, az.entre(112f, 240f)); drawLine(v.cara(C.PERLA, CIELO, en), q, q + Offset(1.7f, az.entre(-0.7f, 0.7f)), 0.7f) }
    }

    /**
     * Un cartel de baile grapado al palo: el papel con su margen, una forma en el centro (anillos, un sol de rayos, dos gotas, una llama dentro de
     * otra, unas ondas) y la banda de letras que se hinchan y no se leen. [arrancado], le falta un pedazo de abajo.
     */
    private fun DrawScope.cartel(v: VistaPsicodelia, c: Offset, w: Float, h: Float, giro: Float, i: Int, arrancado: Boolean) {
        val (fondo, forma, letra) = PLANCHAS[i % PLANCHAS.size]; val en = calle(POSTE_S, POSTE_D, 1.4f); val nuevo = i >= 5
        // La luz del farol y la de la lámpara del porche le llegan de noche; los viejos están comidos de sol.
        fun t(q: Color) = if (v.tinta) (when (q) { C.AMARILLO -> C.BERMELLON; C.TINTA -> C.NEGRO; else -> q }) else { val viejo = if (nuevo) q else lerp(q, C.CREMA, 0.16f); lerp(v.cara(viejo, FRENTE, en, enSombra = true), lerp(v.l.tono(viejo), viejo, 0.3f * v.noche), if (nuevo) 0.6f else 0.42f) }
        val a = Math.toRadians(giro.toDouble()); val co = kotlin.math.cos(a).toFloat(); val se = kotlin.math.sin(a).toFloat()
        fun q(x: Float, y: Float) = Offset(c.x + x * w * co - y * h * se, c.y + x * w * se + y * h * co)
        // La sombra de la hoja, y la hoja con una esquina levantada.
        val hoja = if (arrancado) listOf(q(-0.5f, -0.5f), q(0.5f, -0.5f), q(0.5f, 0.12f), q(0.3f, 0.2f), q(0.16f, 0.1f), q(-0.04f, 0.3f), q(-0.2f, 0.24f), q(-0.34f, 0.44f), q(-0.5f, 0.38f)) else listOf(q(-0.5f, -0.5f), q(0.5f, -0.5f), q(0.5f, 0.38f), q(0.38f, 0.5f), q(-0.5f, 0.5f))
        if (!v.tinta) drawPath(poligono(hoja.map { it + Offset(1.1f, 1.3f) }), v.cara(C.TINTA, FRENTE, en, enSombra = true).copy(alpha = 0.45f))
        drawPath(poligono(hoja), t(C.PAPEL)); val campo = poligono(q(-0.43f, -0.45f), q(0.43f, -0.45f), q(0.43f, 0.45f), q(-0.43f, 0.45f))
        clipPath(poligono(hoja)) {
            drawPath(campo, t(fondo))
            val m = q(0f, -0.14f); val r = 0.36f * w
            when (i % 5) {
                0 -> { for ((j, q) in listOf(1f, 0.72f, 0.44f).withIndex()) drawCircle(t(if (j == 1) letra else forma), r * q, m) }
                1 -> { val rayos = Path(); for (j in 0..11) { val g = j * 0.5236f; for ((e, u) in listOf(0f to 0f, 1.12f to -0.12f, 1.12f to 0.14f)) { val o = m + Offset(kotlin.math.cos(g + u), kotlin.math.sin(g + u)) * (r * e); if (e == 0f) rayos.moveTo(o.x, o.y) else rayos.lineTo(o.x, o.y) }; rayos.close() }; drawPath(rayos, t(forma)); drawCircle(t(letra), r * 0.46f, m); drawCircle(t(fondo), r * 0.2f, m) }
                2 -> { for (s in listOf(-1f, 1f)) drawPath(Path().apply { val e = m + Offset(0f, r * 0.9f); moveTo(e.x, e.y); cubicTo(e.x + s * r * 1.5f, e.y - r * 0.3f, e.x + s * r * 1.2f, e.y - r * 2.2f, e.x + s * r * 0.1f, e.y - r * 1.3f); close() }, t(if (s < 0f) forma else letra)) }
                3 -> for ((g, c) in listOf(1f to forma, 0.72f to letra, 0.46f to forma, 0.22f to letra)) drawPath(Path().apply { val y = m.y + r * 0.85f; moveTo(m.x - r * g, y); cubicTo(m.x - r * 1.25f * g, y - r * 1.5f * g, m.x - r * 0.1f, y - r * 1.2f * g, m.x + r * 0.15f * g, y - r * 2.05f * g); cubicTo(m.x + r * 0.5f * g, y - r * 1.3f * g, m.x + r * 1.2f * g, y - r * 1.2f * g, m.x + r * g, y); close() }, t(c))
                else -> { for (j in 0..3) { val y = m.y + r * (0.9f - 0.62f * j); val s = r * (1.05f - 0.2f * j); drawPath(Path().apply { moveTo(m.x - s, y); cubicTo(m.x - s * 0.7f, y - r * 1.1f, m.x + s * 0.2f, y - r * 0.2f, m.x + s, y - r * 0.9f); cubicTo(m.x + s * 0.8f, y + r * 0.1f, m.x + s * 0.2f, y + r * 0.2f, m.x - s, y); close() }, t(if (j % 2 == 0) forma else letra)) } }
            }
            // La banda de las letras: cuatro bultos entre dos ondas.
            for (j in 0..3) { val x0 = -0.38f + 0.196f * j; val x1 = x0 + 0.165f
                fun o(x: Float) = 0.035f * kotlin.math.sin(x * 13f + i)
                drawPath(poligono(listOf(q(x0, 0.2f + o(x0)), q((x0 + x1) / 2f, 0.165f + o(x0)), q(x1, 0.2f + o(x1)), q(x1, 0.39f + o(x1)), q((x0 + x1) / 2f, 0.425f + o(x1)), q(x0, 0.39f + o(x0)))), t(letra)) }
        }
        if (!arrancado) drawPath(poligono(q(0.5f, 0.38f), q(0.38f, 0.5f), q(0.36f, 0.37f)), t(lerp(C.PAPEL, C.SOMBRA, 0.25f)))
        for (s in listOf(-0.4f, 0.4f)) drawLine(v.cara(C.PIZARRA, FRENTE, en), q(s - 0.04f, -0.47f), q(s + 0.04f, -0.47f), 0.7f)
    }

    /** El fondo, la forma y las letras de cada cartel. Los dos últimos son los del día en que se pega uno nuevo. */
    private val PLANCHAS = listOf(
        Triple(ColorPsicodelia.BERMELLON, ColorPsicodelia.PAPEL, ColorPsicodelia.ULTRAMAR),
        Triple(ColorPsicodelia.ULTRAMAR, ColorPsicodelia.MAGENTA, ColorPsicodelia.PAPEL),
        Triple(ColorPsicodelia.AMARILLO, ColorPsicodelia.MAGENTA, ColorPsicodelia.TINTA),
        Triple(ColorPsicodelia.MAGENTA, ColorPsicodelia.PAPEL, ColorPsicodelia.TINTA),
        Triple(ColorPsicodelia.PAPEL, ColorPsicodelia.MAGENTA, ColorPsicodelia.ULTRAMAR),
        Triple(ColorPsicodelia.MAGENTA, ColorPsicodelia.AMARILLO, ColorPsicodelia.PAPEL),
        Triple(ColorPsicodelia.BERMELLON, ColorPsicodelia.AMARILLO, ColorPsicodelia.PAPEL),
    )
}
