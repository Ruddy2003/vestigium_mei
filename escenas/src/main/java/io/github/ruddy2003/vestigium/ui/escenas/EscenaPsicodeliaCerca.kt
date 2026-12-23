package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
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
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.rayoFijo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombra
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * El primer plano, oscuro y cálido: el rellano de madera donde se está de pie, con el antepecho de tablas y el pilar de la bola;
 * los peldaños gastados que bajan a la izquierda; la maceta, la caja con la tapa despejada (ahí va el objeto del día) y la caja de
 * los discos. Enmarcan **el poste de los carteles**, a la izquierda, con sus cables, y **la columna del porche con su
 * alero**, a la derecha.
 */
internal object CercaPsicodelia {
    private val C = ColorPsicodelia

    /** El borde del rellano hacia la calle, y la cabeza de la escalera. */
    private const val BORDE = 3.1f
    private const val CABEZA = 2.2f
    /** Cinco peldaños anchos y bajos, y el descanso donde la escalera dobla hacia la calle. */
    private const val PELDANOS = 5
    private const val HUELLA = 0.36f
    private const val CAIDA = 0.14f
    private const val DESCANSO = RELLANO - CAIDA * (PELDANOS + 1)
    private const val VUELTA = CABEZA + HUELLA * PELDANOS
    private const val ESQUINA = VUELTA + 1.35f
    private const val ANTEPECHO = 0.42f

    /** El poste del tendido: su sitio en la acera y lo alto del travesaño. */
    private const val POSTE_S = 9.16f
    private const val POSTE_D = 2.75f
    private const val TRAVESANO = 6.9f

    /** Con el sol a la espalda, todo esto queda a la sombra de la casa; solo a última hora le entra la luz de calle abajo. */
    private fun aLaSombra(v: VistaPsicodelia) = v.sol.luna || v.sol.d < -0.45f || v.sol.fuerza < 0.05f

    // ---------------------------------------------------------------- Los cables

    /** El tendido: de lo alto del poste, en abanico, a cada casa; y las dos líneas que siguen calle arriba, de lado a lado del cielo. */
    fun DrawScope.cables(v: VistaPsicodelia) {
        val c = if (v.tinta) C.PAPEL else lerp(v.l.tono(C.TINTA), v.l.bruma, 0.1f)
        val brazo = { t: Float -> p(POSTE_S, POSTE_D + t, TRAVESANO + 0.15f) }
        cable(brazo(1.1f), Offset(382f, -14f), 7f, c, 0.95f); cable(brazo(0.5f), Offset(382f, -26f), 9f, c, 0.8f)
        for ((i, h) in CasasPsicodelia.FILA.drop(1).dropLast(1).withIndex()) {
            val s = if (h.remate == RematePsicodelia.FRONTON) h.s1 + 0.2f else h.medio - 1f; val hasta = p(s, CamaraPsicodelia.FACHADA - 0.6f, h.base + h.cornisa + (if (i == 1) 1.2f else 0.1f))
            cable(brazo(0.9f - 0.45f * i), hasta, 9f - 1.5f * i, c.copy(alpha = 0.9f), 0.75f)
        }
    }

    // ---------------------------------------------------------------- El rellano

    fun DrawScope.rellano(v: VistaPsicodelia) {
        val umbra = aLaSombra(v)
        peldanos(v, umbra)
        // El suelo del rellano, de tablas pintadas; el paso de la gente lo ha dejado en la madera.
        val suelo = calle(0.8f, 2.6f, RELLANO)
        drawPath(trazo(calle(CABEZA, 0.4f, RELLANO), calle(CABEZA, BORDE, RELLANO), calle(-1.6f, BORDE, RELLANO), calle(-1.6f, 0.4f, RELLANO)), v.cara(C.ESCALERA, CamaraPsicodelia.N_CIELO, suelo, enSombra = umbra))
        for (i in 0..11) {
            val s = CABEZA - 0.32f * i; val gasto = (1f - kotlin.math.abs(s - 1.3f) / 1.4f).coerceIn(0f, 1f)
            drawPath(trazo(calle(s, 0.4f, RELLANO), calle(s, BORDE, RELLANO), calle(s - 0.29f, BORDE, RELLANO), calle(s - 0.29f, 0.4f, RELLANO)),
                v.cara(lerp(C.ESCALERA, C.GASTADO, 0.12f + 0.6f * gasto * (if (i % 2 == 0) 1f else 0.7f)), CamaraPsicodelia.N_CIELO, calle(s, 2.6f, RELLANO), enSombra = umbra))
        }
        antepecho(v, umbra)
        sombrasDelRellano(v)
        maceta(v, umbra); cajas(v, umbra); pasamanos(v, umbra); columna(v, umbra)
    }

    /**
     * Los peldaños que bajan a la izquierda hasta el descanso, donde la escalera dobla hacia la calle. Se leen por la línea quebrada del
     * borde y por las huellas: el canto gastado, claro, y detrás la sombra del peldaño de arriba.
     */
    private fun DrawScope.peldanos(v: VistaPsicodelia, umbra: Boolean) {
        val cielo = CamaraPsicodelia.N_CIELO
        // El descanso, con su antepecho del lado de abajo.
        drawPath(trazo(calle(VUELTA, 0.4f, DESCANSO), calle(VUELTA, BORDE + 0.1f, DESCANSO), calle(ESQUINA, BORDE + 0.1f, DESCANSO), calle(ESQUINA, 0.4f, DESCANSO)), v.cara(lerp(C.ESCALERA, C.GASTADO, 0.3f), cielo, calle(VUELTA + 0.6f, 2.4f, DESCANSO), enSombra = umbra))
        for (i in 0..3) { val s = VUELTA + 0.34f * i + 0.3f; drawPath(trazo(calle(s, 0.4f, DESCANSO), calle(s, BORDE + 0.1f, DESCANSO), calle(s + 0.03f, BORDE + 0.1f, DESCANSO), calle(s + 0.03f, 0.4f, DESCANSO)), v.cara(C.ESCALERA, cielo, calle(s, 2.4f, DESCANSO), enSombra = true)) }
        drawPath(trazo(calle(VUELTA, BORDE - 0.02f, DESCANSO), calle(ESQUINA, BORDE - 0.02f, DESCANSO), calle(ESQUINA, BORDE + 0.1f, DESCANSO), calle(VUELTA, BORDE + 0.1f, DESCANSO)), v.cara(lerp(C.GASTADO, C.CREMA, 0.25f), cielo, calle(VUELTA, BORDE, DESCANSO), enSombra = umbra))
        caja(v, ESQUINA, ESQUINA + 0.12f, 0.4f, BORDE, DESCANSO, DESCANSO + ANTEPECHO, lerp(C.ESCALERA, C.TINTA, 0.1f), tapa = C.GASTADO, enSombra = umbra)
        for (i in PELDANOS downTo 1) {
            val s = CABEZA + HUELLA * (i - 1); val y = RELLANO - CAIDA * i; val en = calle(s, 2.4f, y)
            fun faja(a: Float, b: Float, c: Color, sombra: Boolean) = drawPath(trazo(calle(s + a, 0.4f, y), calle(s + a, BORDE + 0.1f, y), calle(s + b, BORDE + 0.1f, y), calle(s + b, 0.4f, y)), v.cara(c, cielo, en, enSombra = sombra))
            // La huella, con la sombra del peldaño de arriba, y el canto gastado.
            faja(0f, HUELLA, lerp(C.ESCALERA, C.GASTADO, 0.35f), umbra); faja(0f, 0.12f, lerp(C.ESCALERA, C.TINTA, 0.35f), true); faja(HUELLA - 0.09f, HUELLA, lerp(C.GASTADO, C.CREMA, 0.25f), umbra)
        }
        // El canto del rellano, también gastado.
        drawPath(trazo(calle(CABEZA - 0.02f, 0.4f, RELLANO), calle(CABEZA - 0.02f, BORDE, RELLANO), calle(CABEZA + 0.05f, BORDE, RELLANO), calle(CABEZA + 0.05f, 0.4f, RELLANO)), v.cara(lerp(C.GASTADO, C.CREMA, 0.25f), cielo, calle(CABEZA, 2.4f, RELLANO), enSombra = umbra))
    }

    /** El antepecho de tablas del borde, con su remate ancho. */
    private fun DrawScope.antepecho(v: VistaPsicodelia, umbra: Boolean) {
        val a = 0f - 1.6f; val y = RELLANO + ANTEPECHO; val en = calle(1f, BORDE, y)
        drawPath(trazo(calle(CABEZA, BORDE, RELLANO), calle(a, BORDE, RELLANO), calle(a, BORDE, y), calle(CABEZA, BORDE, y)), v.cara(lerp(C.ESCALERA, C.TINTA, 0.2f), CamaraPsicodelia.N_FACHADA, en, enSombra = true))
        for (i in 0..9) { val s = CABEZA - 0.1f - 0.4f * i; drawPath(trazo(calle(s, BORDE, RELLANO + 0.06f), calle(s - 0.3f, BORDE, RELLANO + 0.06f), calle(s - 0.3f, BORDE, y - 0.05f), calle(s, BORDE, y - 0.05f)), v.cara(C.ESCALERA, CamaraPsicodelia.N_FACHADA, calle(s, BORDE, y), enSombra = umbra)) }
        caja(v, a, CABEZA + 0.05f, BORDE - 0.1f, BORDE + 0.22f, y, y + 0.07f, C.ESCALERA, tapa = lerp(C.GASTADO, C.ESCALERA, 0.2f), enSombra = umbra)
    }

    /** El pilar de la bola, el pasamanos que baja con los peldaños y el pilar de la vuelta. */
    private fun DrawScope.pasamanos(v: VistaPsicodelia, umbra: Boolean) {
        val alto = 0.84f; val fin = VUELTA + 0.05f
        fun paso(s: Float) = RELLANO - CAIDA * (s - CABEZA) / HUELLA
        val c = v.cara(C.MADERA, CamaraPsicodelia.N_FACHADA, calle(3.2f, BORDE, 1.4f), enSombra = umbra)
        for (i in 1..PELDANOS) { val s = CABEZA + HUELLA * (i - 0.5f); val q = calle(s, BORDE, paso(s)); drawLine(c, p(calle(s, BORDE, RELLANO - CAIDA * i)), p(calle(s, BORDE, paso(s) + alto)), 0.06f * CamaraPsicodelia.k(q.z), StrokeCap.Butt) }
        val a = calle(CABEZA, BORDE, RELLANO + alto + 0.05f); val b = calle(fin, BORDE, paso(fin) + alto + 0.05f)
        drawPath(trazo(a, b, calle(fin, BORDE, paso(fin) + alto - 0.1f), calle(CABEZA, BORDE, RELLANO + alto - 0.1f)), c)
        drawPath(trazo(a, b, calle(fin, BORDE - 0.12f, paso(fin) + alto + 0.05f), calle(CABEZA, BORDE - 0.12f, RELLANO + alto + 0.05f)), v.cara(C.GASTADO, CamaraPsicodelia.N_CIELO, a, enSombra = umbra))
        for ((s, y) in listOf(ESQUINA + 0.06f to DESCANSO, fin to DESCANSO, CABEZA to RELLANO)) {
            val h = if (s > fin) 0.72f else if (s > CABEZA) 1.08f else 1.02f
            val en = calle(s, BORDE, y + 0.6f); val k = CamaraPsicodelia.k(en.z); val arriba = p(calle(s, BORDE, y + h))
            palo(v, p(calle(s, BORDE, y - 0.1f)), arriba, 0.2f * k, 0.18f * k, C.ESCALERA, en, enSombra = umbra)
            drawRect(v.cara(C.GASTADO, CamaraPsicodelia.N_FACHADA, en, enSombra = umbra), Offset(arriba.x - 0.14f * k, arriba.y - 0.02f * k), Size(0.28f * k, 0.07f * k))
            if (s <= fin) bola(v, arriba + Offset(0f, -0.13f * k), 0.13f * k, en, umbra)
        }
    }

    private fun DrawScope.bola(v: VistaPsicodelia, c: Offset, r: Float, en: V3, umbra: Boolean) {
        val n = CamaraPsicodelia.unidad(V3(-0.3f, 0.5f, -0.6f)); val luz = v.cara(C.GASTADO, n, en, enSombra = umbra); val fondo = v.cara(lerp(C.ESCALERA, C.TINTA, 0.15f), CamaraPsicodelia.N_FACHADA, en, enSombra = true)
        drawCircle(fondo, r, c); drawCircle(v.cara(C.ESCALERA, CamaraPsicodelia.N_FACHADA, en, enSombra = umbra), r * 0.78f, c + Offset(-r * 0.14f, -r * 0.16f)); drawCircle(luz, r * 0.4f, c + Offset(-r * 0.26f, -r * 0.34f))
    }

    /** La maceta de barro sobre el rellano, junto al antepecho, con una mata que asoma por encima. */
    private fun DrawScope.maceta(v: VistaPsicodelia, umbra: Boolean) {
        val en = calle(1.76f, 2.84f, RELLANO); val q = p(en); val k = CamaraPsicodelia.k(en.z); val barro = Color(0xFFA0603F); val h = 0.34f * k; val w = 0.17f * k
        drawPath(poligono(Offset(q.x - w * 0.72f, q.y), Offset(q.x + w * 0.72f, q.y), Offset(q.x + w, q.y - h), Offset(q.x - w, q.y - h)), v.cara(barro, CamaraPsicodelia.N_FACHADA, en, enSombra = true))
        drawPath(poligono(Offset(q.x - w * 0.72f, q.y), Offset(q.x + w * 0.1f, q.y), Offset(q.x + w * 0.2f, q.y - h), Offset(q.x - w, q.y - h)), v.cara(barro, V3(-0.5f, 0.2f, -0.8f), en, enSombra = umbra))
        drawRect(v.cara(lerp(barro, C.GASTADO, 0.4f), CamaraPsicodelia.N_FACHADA, en, enSombra = umbra), Offset(q.x - w * 1.14f, q.y - h * 1.18f), Size(w * 2.28f, h * 0.24f))
        val az = Azar(Semilla.de("psicodelia", "mata"))
        val hoja = Color(0xFF5B6E45); val centro = Offset(q.x, q.y - h * 1.75f)
        for (tono in 0..2) repeat(16) {
            val r = az.entre(0.05f, 0.09f) * k; val c = centro + Offset(az.entre(-1f, 1f) * w * 1.5f, az.entre(-0.8f, 0.8f) * h * 0.72f - tono * h * 0.12f)
            drawOval(v.cara(lerp(hoja, if (tono == 0) C.TINTA else C.SALVIA, listOf(0.4f, 0f, 0.4f)[tono]), if (tono == 2) CamaraPsicodelia.N_CIELO else CamaraPsicodelia.N_FACHADA, en, enSombra = umbra || tono == 0), Offset(c.x - r, c.y - r * 0.7f), Size(r * 2f, r * 1.4f))
        }
    }

    /** La caja vuelta, con la tapa despejada (el sitio de los objetos), y la caja de los discos, a su derecha. */
    private fun DrawScope.cajas(v: VistaPsicodelia, umbra: Boolean) {
        // Los discos: los lomos de canto, en tres colores apagados, y uno que sobresale.
        val lomos = listOf(C.OCRE, C.PUERTA, C.CREMA, C.AZUL_VERDE, C.TINTA, C.OCRE, C.MOLDURA)
        val s0 = -0.62f; val s1 = -0.06f; val d0 = 2.42f; val d1 = 2.86f
        for ((i, c) in lomos.withIndex()) { val d = d1 - 0.05f - 0.055f * i; caja(v, s0 + 0.05f, s1 - 0.05f, d - 0.03f, d, RELLANO + 0.1f, RELLANO + 0.44f + (if (i == 2) 0.07f else 0f), c, enSombra = umbra) }
        caja(v, s0, s1, d0, d1, RELLANO, RELLANO + 0.27f, C.MADERA, tapa = lerp(C.MADERA, C.TINTA, 0.5f), enSombra = umbra)
        caja(v, s0, s1, d0 - 0.02f, d0, RELLANO + 0.02f, RELLANO + 0.27f, lerp(C.MADERA, C.GASTADO, 0.3f), enSombra = umbra)
        // La caja vuelta: dos tablas al frente y la tapa lisa.
        val a = 0.36f; val b = 0.96f
        caja(v, a, b, 2.5f, 3f, RELLANO, RELLANO + 0.42f, lerp(C.MADERA, C.GASTADO, 0.35f), tapa = lerp(C.GASTADO, C.CREMA, 0.2f), enSombra = umbra)
        for (y in listOf(0.03f, 0.23f)) caja(v, a, b, 2.48f, 2.5f, RELLANO + y, RELLANO + y + 0.16f, lerp(C.MADERA, C.GASTADO, 0.6f), enSombra = umbra)
    }

    private fun DrawScope.sombrasDelRellano(v: VistaPsicodelia) {
        if (v.tinta) return
        val pie = 0.05f
        val bultos = listOf(Triple(0.36f to 0.96f, 2.5f to 3f, 0.42f), Triple(-0.62f to -0.06f, 2.42f to 2.86f, 0.4f), Triple(1.62f to 1.9f, 2.7f to 2.98f, 0.6f))
        // De día, a la sombra de la casa, solo el contacto; a última hora, largas hacia quien mira; de noche, las de la bombilla del porche.
        val sol = v.sol
        if (!aLaSombra(v)) capaSombra(v.r) { c ->
            for ((s, d, y) in bultos) {
                val dx = -sol.s / sol.dir.y.coerceAtLeast(0.2f) * y; val dd = -sol.d / sol.dir.y.coerceAtLeast(0.2f) * y
                sombra(poligono(envolvente(listOf(s.first to d.first, s.second to d.first, s.second to d.second, s.first to d.second).flatMap { (a, b) -> listOf(p(calle(a, b, RELLANO)), p(calle(a + dx, (b + dd).coerceAtMost(BORDE), RELLANO))) })), c)
            }
        }
        val quieta = if (v.noche > 0.3f) rayoFijo(0.3f, 50f, 0.75f * v.noche, C.SOMBRA) else rayoFijo(0.3f, 50f, 0.6f, C.SOMBRA)
        capaSombra(quieta) { c ->
            val corre = if (v.noche > 0.3f) 0.35f else 0.1f
            for ((s, d, _) in bultos) sombra(poligono(envolvente(listOf(s.first to d.first, s.second to d.first, s.second to d.second, s.first to d.second).flatMap { (a, b) -> listOf(p(calle(a + pie, b - pie, RELLANO)), p(calle(a + corre, (b + corre).coerceAtMost(BORDE), RELLANO))) })), c)
        }
    }

    // ---------------------------------------------------------------- La columna y el alero

    private fun DrawScope.columna(v: VistaPsicodelia, umbra: Boolean) {
        val en = calle(0.02f, 3.02f, 3f); val k = CamaraPsicodelia.k(en.z); val abajo = p(calle(0.02f, 3.02f, RELLANO)); val arriba = p(calle(0.02f, 3.02f, 4.3f))
        palo(v, abajo, arriba, 0.19f * k, 0.15f * k, C.ESCALERA, en, enSombra = umbra)
        for ((y, w, h) in listOf(Triple(RELLANO + 0.55f, 0.26f, 0.09f), Triple(RELLANO + 0.95f, 0.23f, 0.06f), Triple(3.85f, 0.24f, 0.08f)))
            drawRect(v.cara(C.GASTADO, CamaraPsicodelia.N_FACHADA, en, enSombra = umbra), Offset(abajo.x - w / 2f * k, p(calle(0.02f, 3.02f, y)).y), Size(w * k, h * k))
        drawRect(v.cara(C.ESCALERA, CamaraPsicodelia.N_FACHADA, en, enSombra = umbra), Offset(abajo.x - 0.14f * k, abajo.y - 0.34f * k), Size(0.28f * k, 0.36f * k))
    }

    /** El alero del porche, en la esquina de arriba a la derecha, con su ménsula. */
    fun DrawScope.alero(v: VistaPsicodelia) {
        val umbra = aLaSombra(v); val en = calle(0f, 3.02f, 4.6f); val oscuro = v.cara(lerp(C.ESCALERA, C.TINTA, 0.3f), CamaraPsicodelia.N_FACHADA, en, enSombra = true)
        val fin = 0.5f; val y = 4.36f
        // La ménsula, de la columna al vuelo.
        val a = p(calle(0.08f, 3.02f, 3.55f)); val b = p(calle(fin - 0.06f, 3.02f, y))
        drawPath(Path().apply { moveTo(a.x, a.y); cubicTo(a.x - 2f, b.y + 14f, b.x + 6f, b.y + 9f, b.x, b.y); lineTo(a.x + 3f, b.y - 4f); close() }, v.cara(C.ESCALERA, CamaraPsicodelia.N_FACHADA, en, enSombra = umbra))
        // El techo del porche, por debajo, y la viga del borde.
        drawPath(trazo(calle(fin, 3.17f, y), calle(-2.2f, 3.17f, y), calle(-2.2f, 1.6f, y), calle(fin, 1.6f, y)), oscuro)
        caja(v, -2.2f, fin, 2.9f, 3.2f, y - 0.02f, y + 0.24f, C.ESCALERA, enSombra = umbra)
        drawPath(trazo(calle(fin, 3.3f, y + 0.2f), calle(-2.2f, 3.3f, y + 0.2f), calle(-2.2f, 2.8f, y + 0.4f), calle(fin, 2.8f, y + 0.4f)), oscuro)
        if (v.noche > 0.2f && !v.tinta) { val q = Offset(384f, 14f); drawCircle(Brush.radialGradient(listOf(C.AMBAR.copy(alpha = 0.42f * v.noche), Color.Transparent), q, 40f), 40f, q, blendMode = androidx.compose.ui.graphics.BlendMode.Plus) }
    }

    // ---------------------------------------------------------------- El poste

    /** El poste del tendido, de madera, con el travesaño (de él cuelga la banderita) y los carteles a la altura de la vista, unos encima de otros. */
    fun DrawScope.poste(v: VistaPsicodelia) {
        val b = suelo(POSTE_S); val en = calle(POSTE_S, POSTE_D, 1f); val k = CamaraPsicodelia.k(en.z)
        // La sombra de la casa le llega hasta media altura; de ahí para arriba le da el sol.
        val corte = if (v.sol.d < -0.05f && !v.sol.luna) (6.4f - v.sol.dir.y * (POSTE_D + 0.5f) / -v.sol.d).coerceIn(b, 9f) else b
        val abajo = p(calle(POSTE_S, POSTE_D, b)); val arriba = p(calle(POSTE_S, POSTE_D, 9f)); val q = p(calle(POSTE_S, POSTE_D, corte)); val t = (q.y - abajo.y) / (arriba.y - abajo.y)
        val w0 = 0.42f * k; val w1 = 0.36f * k; val wm = w0 + (w1 - w0) * t
        palo(v, q, arriba, wm, w1, C.MADERA, calle(POSTE_S, POSTE_D, 6f)); if (t > 0.02f) palo(v, abajo, q, w0, wm, C.MADERA, en, enSombra = true)
        // El travesaño y los aisladores.
        val z0 = p(calle(POSTE_S, POSTE_D - 1.2f, TRAVESANO)); val z1 = p(calle(POSTE_S, POSTE_D + 1.25f, TRAVESANO)); val madera = v.cara(lerp(C.MADERA, C.TINTA, 0.2f), CamaraPsicodelia.N_FACHADA, calle(POSTE_S, POSTE_D, TRAVESANO))
        drawPath(poligono(Offset(z0.x, z0.y - 2.2f), Offset(z1.x, z1.y - 1.8f), Offset(z1.x, z1.y + 1.8f), Offset(z0.x, z0.y + 2.4f)), madera)
        for (i in listOf(0.5f, 0.9f, 1.15f)) { val a = p(calle(POSTE_S, POSTE_D + i, TRAVESANO)); drawLine(v.cara(C.MOLDURA, CamaraPsicodelia.N_CIELO, en), a + Offset(0f, -2f), a + Offset(0f, -5f), 1.7f, StrokeCap.Round) }
        carteles(v, k, b)
    }

    /** Los papeles del poste: cuantos diga el arco `carteles`; el de arriba, el nuevo, si la ficha trae la clave. */
    private fun DrawScope.carteles(v: VistaPsicodelia, k: Float, b: Float) {
        val n = (v.carteles * 6f).let { if (it > 0f) kotlin.math.ceil(it).toInt() else 0 }.coerceAtMost(6) + if (v.m.con("carteles") && v.carteles < 0.9f) 1 else 0
        if (n == 0) return
        val colores = listOf(C.MAGENTA to C.ULTRAMAR, C.BERMELLON to C.PAPEL, C.PAPEL to C.MAGENTA, C.ULTRAMAR to C.BERMELLON, C.AMARILLO to C.MAGENTA, C.MAGENTA to C.PAPEL)
        val sitios = listOf(Offset(0.02f, 3.0f), Offset(0.05f, 1.72f), Offset(-0.06f, 2.32f), Offset(0.1f, 1.1f), Offset(0.12f, 2.68f), Offset(0.02f, 0.72f))
        for (i in (n - 1).coerceAtMost(5) downTo 0) {
            val (x, y) = sitios[i]; val en = calle(POSTE_S, POSTE_D, b + y); val c = p(en) + Offset(x * k, 0f); val (fondo, letra) = colores[i]; val w = 0.6f * k; val h = 0.82f * k
            val papel = v.cara(fondo, CamaraPsicodelia.N_FACHADA, en, enSombra = true).let { if (v.tinta) fondo else lerp(it, v.l.tono(fondo), 0.3f) }; val tinta = v.cara(letra, CamaraPsicodelia.N_FACHADA, en, enSombra = true).let { if (v.tinta) letra else lerp(it, v.l.tono(letra), 0.3f) }
            rotate(listOf(-3f, 4f, -6f, 2f, 7f, -4f)[i], c) {
                drawRect(papel, Offset(c.x - w / 2f, c.y - h / 2f), Size(w, h))
                // Las letras no se leen: bandas que ondulan y se doblan, como en los carteles de las salas.
                for (j in 0..2) {
                    val y0 = c.y - h * 0.4f + h * 0.27f * j; val g = h * (if (j == 1) 0.2f else 0.13f)
                    drawPath(Path().apply {
                        moveTo(c.x - w * 0.42f, y0 + g * 0.6f); cubicTo(c.x - w * 0.2f, y0 - g * 0.7f, c.x + w * 0.12f, y0 + g * 0.9f, c.x + w * 0.42f, y0 - g * 0.2f)
                        lineTo(c.x + w * 0.42f, y0 + g); cubicTo(c.x + w * 0.1f, y0 + g * 2f, c.x - w * 0.16f, y0 + g * 0.5f, c.x - w * 0.42f, y0 + g * 1.6f); close()
                    }, tinta)
                }
            }
        }
    }
}
