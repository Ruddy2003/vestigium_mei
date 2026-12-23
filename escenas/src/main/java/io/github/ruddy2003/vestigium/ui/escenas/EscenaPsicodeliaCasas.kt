package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.FACHADA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.calle
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.suelo
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.trazo
import io.github.ruddy2003.vestigium.ui.escenas.FormasPsicodelia.caja
import io.github.ruddy2003.vestigium.ui.escenas.FormasPsicodelia.plano
import io.github.ruddy2003.vestigium.ui.escenas.FormasPsicodelia.tabla
import io.github.ruddy2003.vestigium.ui.escenas.FormasPsicodelia.trozo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.haloDeBruma

/** Cómo acaba una casa por arriba. */
internal enum class RematePsicodelia { FRONTON, CORNISA, TORRE, LLANO }

/**
 * Una casa de la otra acera: de [s0] a [s1] calle abajo, con su [muro] y su [moldura], la [cornisa] a tantos metros de su suelo y
 * el [remate], que sube hasta [alto]. El mirador va de [m0] a [m1]; la escalera y la puerta, en [puerta].
 */
internal class CasaPsicodelia(val s0: Float, val s1: Float, val muro: Color, val moldura: Color, val cornisa: Float, val alto: Float, val remate: RematePsicodelia,
    val m0: Float, val m1: Float, val puerta: Float, val hoja: Color, val encendidas: Set<Int> = emptySet()) {
    /** El nivel de la casa: el de su acera a media fachada. Va a nivel, así que cada una queda un escalón más abajo. */
    val base: Float = suelo((s0 + s1) / 2f)
    val medio: Float get() = (s0 + s1) / 2f
}

/**
 * **La fila de la otra acera**: casas de madera, sueltas y estrechas, cada una con su mirador de tres caras, su remate y su
 * escalera, y cada una un escalón más abajo que la anterior. La grande es la de la señora Petrakis ([PETRAKIS]), gris desteñida y la
 * más clara; las otras son más chicas, más frías y cada una con su silueta. Abajo, la esquina con la lavandería; pasado el cruce, la tienda.
 */
internal object CasasPsicodelia {
    private val C = ColorPsicodelia
    private const val PISO = 3.3f
    /** El suelo de la planta baja, sobre la acera. */
    private const val ZOCALO = 1.3f

    private val PETRAKIS = CasaPsicodelia(3.5f, 11f, C.PERLA, C.MOLDURA, 8.3f, 12.2f, RematePsicodelia.FRONTON, 6.9f, 10.6f, 5.1f, C.PUERTA)
    private val VECINA = CasaPsicodelia(-6f, 2.8f, C.PIZARRA, C.CREMA, 10.4f, 11.6f, RematePsicodelia.CORNISA, -5f, -1.4f, 1.2f, C.MADERA)
    private val OCRE = CasaPsicodelia(11.8f, 18f, C.OCRE, C.CREMA, 9.4f, 10.8f, RematePsicodelia.CORNISA, 14.3f, 17.5f, 13f, C.MADERA, setOf(1))
    private val PINTADA = CasaPsicodelia(18.8f, 24.6f, C.PIZARRA, C.CREMA, 7.8f, 13.4f, RematePsicodelia.TORRE, 21.4f, 24.4f, 20f, C.MADERA, setOf(0))
    private val SALVIA = CasaPsicodelia(25.4f, 31.2f, C.SALVIA, C.MOLDURA, 7.4f, 10.6f, RematePsicodelia.FRONTON, 28f, 30.8f, 26.6f, C.MADERA, setOf(2))
    private val ESQUINA = CasaPsicodelia(32.4f, 40f, C.CREMA, C.MOLDURA, 7.4f, 8.1f, RematePsicodelia.LLANO, 0f, 0f, 38.6f, C.MADERA)

    /** De la más cercana a la más lejana. */
    val FILA: List<CasaPsicodelia> = listOf(VECINA, PETRAKIS, OCRE, PINTADA, SALVIA, ESQUINA)

    /** El bulto de toda la fila, para recortar la sombra que le sube por delante. */
    val SILUETAS: Path = Path().apply {
        for (h in FILA) { val ps = perfil(h).map { p(it.x, FACHADA - 0.5f, it.y) }; moveTo(ps[0].x, ps[0].y); ps.drop(1).forEach { lineTo(it.x, it.y) }; close() }
    }

    /** El contorno de una casa en el plano de la fachada, en (s, altura). */
    private fun perfil(h: CasaPsicodelia): List<Offset> {
        val b = h.base; val pie = listOf(Offset(h.s0, b - 1f), Offset(h.s0, b + h.cornisa))
        val fin = listOf(Offset(h.s1, b + h.cornisa), Offset(h.s1, b - 1f))
        return pie + when (h.remate) {
            RematePsicodelia.FRONTON -> listOf(Offset(h.medio, b + h.alto))
            RematePsicodelia.TORRE -> listOf(Offset(h.m0, b + h.cornisa), Offset((h.m0 + h.m1) / 2f, b + h.alto))
            else -> listOf(Offset(h.s0, b + h.alto), Offset(h.s1, b + h.alto))
        } + fin
    }

    // ---------------------------------------------------------------- La fila entera

    fun DrawScope.fila(v: VistaPsicodelia) {
        tienda(v)
        for (h in FILA.reversed()) if (h === ESQUINA) lavanderia(v, h) else casa(v, deHoy(v, h))
        with(LejosPsicodelia) { nieblaEnLaCalle(v) }
    }

    /** Los colores de hoy: la casa de la señora Petrakis se pinta en mayo de 1969 (`casa`) y las otras, según `calle`. */
    private fun deHoy(v: VistaPsicodelia, h: CasaPsicodelia): CasaPsicodelia {
        val calle = v.m.arco("calle")
        fun con(muro: Color, moldura: Color, hoja: Color) = CasaPsicodelia(h.s0, h.s1, muro, moldura, h.cornisa, h.alto, h.remate, h.m0, h.m1, h.puerta, hoja, h.encendidas)
        return when {
            h === PETRAKIS && v.casa > 0f -> con(lerp(C.PERLA, C.TURQUESA, v.casa), lerp(C.MOLDURA, C.AMARILLO, v.casa), h.hoja)
            h === PINTADA && calle >= 0.05f -> con(C.AZUL_VERDE, C.MOLDURA, C.PUERTA)
            h === SALVIA && calle >= 0.2f -> con(lerp(C.AMARILLO, C.CREMA, 0.3f), C.AZUL_VERDE, C.PUERTA)
            else -> h
        }
    }

    // ---------------------------------------------------------------- Una casa

    private fun DrawScope.casa(v: VistaPsicodelia, h: CasaPsicodelia) {
        val b = h.base; val alero = b + h.cornisa; val grande = h.s1 < 12f && h.s0 > 0f
        val w = ParedPsicodelia(h.s0, FACHADA, h.s1, FACHADA); val sombrio = lerp(h.muro, C.TINTA, 0.32f)
        // El costado que mira calle arriba, que solo se le ve a la grande.
        if (h.s0 > 0f) { val c = ParedPsicodelia(h.s0, FACHADA, h.s0, FACHADA + 11f); trozo(v, c, 0f, 1f, b - 1f, alero, h.muro)
            if (h.remate == RematePsicodelia.FRONTON) drawPath(trazo(calle(h.s0 - 0.35f, FACHADA - 0.4f, alero - 0.2f), calle(h.s0 - 0.35f, FACHADA + 11f, alero - 0.2f), calle(h.s0 - 0.35f, FACHADA + 11f, alero + 0.2f), calle(h.s0 - 0.35f, FACHADA - 0.4f, alero + 0.2f)), v.cara(C.TEJA, CamaraPsicodelia.N_ARRIBA_DE_LA_CUESTA, c.en(0.5f, alero))) }
        // La fachada, con las tablas en fajas de dos tonos y el zócalo más oscuro.
        trozo(v, w, 0f, 1f, b - 1f, alero, h.muro)
        trozo(v, w, 0f, 1f, b - 1f, b + ZOCALO, sombrio)
        trozo(v, w, 0f, 1f, b + ZOCALO + PISO - 0.12f, b + ZOCALO + PISO + 0.2f, h.moldura)
        // Las esquinas de la casa, de moldura.
        val esquina = 0.24f / w.largo; trozo(v, w, 0f, esquina, b + ZOCALO, alero, h.moldura); trozo(v, w, 1f - esquina, 1f, b + ZOCALO, alero, h.moldura)
        // La sombra de la cornisa sobre la pared.
        trozo(v, w, 0f, 1f, alero - 0.75f, alero, h.muro, enSombra = true)
        // La ventana de encima de la puerta.
        ventana(v, w, u(h, h.puerta - 0.55f), u(h, h.puerta + 0.55f), b + ZOCALO + PISO + 0.95f, b + ZOCALO + PISO + 2.75f, h.moldura, luz(v, h, 1))
        entrada(v, h)
        mirador(v, h, grande)
        remate(v, h)
    }

    private fun u(h: CasaPsicodelia, s: Float): Float = (s - h.s0) / (h.s1 - h.s0)

    /** Cuánto alumbra la ventana [cual] de la casa: las de la señora Petrakis son las de David. */
    private fun luz(v: VistaPsicodelia, h: CasaPsicodelia, cual: Int): Float = if (cual in h.encendidas) ((v.noche - 0.05f) / 0.4f).coerceIn(0f, 1f) * (if (v.m.hora >= 23.4 || v.m.hora < 5.0) 0f else 0.62f) else 0f

    /** Una ventana de guillotina: el marco de moldura, el vidrio (que de día devuelve el cielo) y el travesaño. */
    private fun DrawScope.ventana(v: VistaPsicodelia, w: ParedPsicodelia, u0: Float, u1: Float, y0: Float, y1: Float, marco: Color, luz: Float) {
        val m = 0.17f / w.largo
        trozo(v, w, u0 - m, u1 + m, y0 - 0.16f, y1 + 0.3f, marco)
        val vidrio = w.trozo(u0, u1, y0, y1); val en = w.en((u0 + u1) / 2f, (y0 + y1) / 2f)
        val apagado = v.cara(C.VIDRIO, w.n, en, enSombra = true)
        if (v.tinta) { drawPath(vidrio, if (luz > 0f) C.PAPEL else C.NEGRO); return }
        val cielo = lerp(apagado, lerp(v.l.bajo, v.l.medio, 0.4f), (0.34f - 0.2f * v.noche) * (1f - v.lejos(en.z)))
        val a = p(w.en(0f, y1)).y; val z = p(w.en(0f, y0)).y
        if (luz <= 0f) drawPath(vidrio, Brush.verticalGradient(0f to lerp(apagado, C.TINTA, 0.2f), 0.45f to apagado, 0.55f to cielo, 1f to apagado, startY = a, endY = z))
        else drawPath(vidrio, Brush.verticalGradient(0f to lerp(apagado, lerp(C.VENTANA, Color.White, 0.25f), luz), 0.6f to lerp(apagado, C.VENTANA, luz), 1f to lerp(apagado, C.AMBAR, 0.9f * luz), startY = a, endY = z))
        trozo(v, w, u0, u1, (y0 + y1) / 2f - 0.05f, (y0 + y1) / 2f + 0.07f, marco)
    }

    /**
     * El mirador de tres caras, de la planta baja a la cornisa, con sus ventanas en cada piso. En la casa grande, las del primer
     * piso son **la ventana de David**: detrás del vidrio, la mesa de dibujo inclinada y la lámpara.
     */
    private fun DrawScope.mirador(v: VistaPsicodelia, h: CasaPsicodelia, grande: Boolean) {
        val fondo = if (grande) 1.15f else 0.95f; val bisel = if (grande) 0.85f else 0.7f; val b = h.base; val y0 = b + 0.5f; val y1 = b + h.cornisa
        val caras = listOf(ParedPsicodelia(h.m1, FACHADA, h.m1 - bisel, FACHADA - fondo), ParedPsicodelia(h.m0 + bisel, FACHADA - fondo, h.m1 - bisel, FACHADA - fondo), ParedPsicodelia(h.m0, FACHADA, h.m0 + bisel, FACHADA - fondo))
        // La panza del mirador y su sombra en la pared, del lado contrario al sol.
        if (!v.tinta && v.sol.s > 0.15f && v.r.fuerza > 0.05f) {
            val corre = (fondo * v.sol.s / (-v.sol.d).coerceAtLeast(0.35f)).coerceAtMost(1.5f); val w = ParedPsicodelia(h.s0, FACHADA, h.s1, FACHADA)
            trozo(v, w, u(h, (h.m0 - corre).coerceAtLeast(h.s0)), u(h, h.m0), y0, y1, h.muro, enSombra = true)
        }
        for ((i, w) in caras.withIndex()) {
            trozo(v, w, 0f, 1f, y0, y1, h.muro)
            trozo(v, w, 0f, 1f, y0, b + ZOCALO + 0.15f, lerp(h.muro, C.TINTA, 0.2f))
            for (piso in 0..1) {
                val suelo = b + ZOCALO + piso * PISO; if (suelo + 2.9f > y1) continue
                trozo(v, w, 0f, 1f, suelo + 0.12f, suelo + 0.95f, lerp(h.muro, h.moldura, 0.4f))
                val m = if (i == 1) 0.09f else 0.18f; val deDavid = grande && piso == 1
                val luz = if (deDavid) (if (v.david) (0.72f + 0.28f * ((v.noche - 0.05f) / 0.4f).coerceIn(0f, 1f)) else 0f) else luz(v, h, 0) * (if (piso == 0) 1f else 0f)
                if (i == 1) { ventana(v, w, m, 0.47f, suelo + 1.05f, suelo + 2.95f, h.moldura, luz); ventana(v, w, 0.53f, 1f - m, suelo + 1.05f, suelo + 2.95f, h.moldura, luz) } else ventana(v, w, m, 1f - m, suelo + 1.05f, suelo + 2.95f, h.moldura, luz)
                if (deDavid && i == 1 && v.david) mesa(v, w, suelo + 1.05f)
            }
            // La faja entre los pisos y el friso de arriba.
            trozo(v, w, -0.02f, 1.02f, b + ZOCALO + PISO - 0.12f, b + ZOCALO + PISO + 0.2f, h.moldura)
            trozo(v, w, -0.02f, 1.02f, y1 - 0.45f, y1, h.moldura)
        }
    }

    /** La mesa de dibujo de David, a contraluz: el tablero inclinado, con un cartel empezado, y el brazo de la lámpara. */
    private fun DrawScope.mesa(v: VistaPsicodelia, w: ParedPsicodelia, y: Float) {
        val tinta = if (v.tinta) C.NEGRO else lerp(C.TINTA, C.MADERA, 0.3f)
        fun q(u: Float, alto: Float) = p(w.en(u, y + alto))
        drawPath(io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono(q(0.12f, 0f), q(0.12f, 0.35f), q(0.66f, 0.85f), q(0.72f, 0.72f), q(0.72f, 0f)), tinta)
        val k = CamaraPsicodelia.k(w.en(0.5f, y).z)
        drawLine(tinta, q(0.78f, 0f), q(0.8f, 1.05f), 0.09f * k, StrokeCap.Round); drawLine(tinta, q(0.8f, 1.05f), q(0.56f, 1.4f), 0.09f * k, StrokeCap.Round)
        if (v.tinta) return
        drawCircle(Color(0xFFFFF3CF), 0.15f * k, q(0.53f, 1.3f))
        haloDeBruma(q(0.6f, 1.1f), 5.4f * k, 4.4f * k, C.VENTANA, 0.25f + 1.25f * v.noche)
    }

    /** La puerta en alto, con su porche de dos columnas, y la escalera de madera que baja a la acera. */
    private fun DrawScope.entrada(v: VistaPsicodelia, h: CasaPsicodelia) {
        val b = h.base; val y = b + ZOCALO; val s0 = h.puerta - 0.85f; val s1 = h.puerta + 0.85f; val w = ParedPsicodelia(h.s0, FACHADA, h.s1, FACHADA)
        // El hueco del porche, en sombra, con la puerta al fondo.
        trozo(v, w, u(h, s0), u(h, s1), y, y + 2.75f, lerp(h.muro, C.TINTA, 0.35f), enSombra = true)
        trozo(v, w, u(h, h.puerta - 0.45f), u(h, h.puerta + 0.45f), y, y + 2.25f, h.hoja, enSombra = v.noche < 0.4f)
        // Los peldaños, de arriba abajo.
        val n = 7; val vuelo = 0.27f; val porche = 1f
        caja(v, s0, s1, FACHADA - porche, FACHADA, b - 1f, y, lerp(h.muro, C.TINTA, 0.25f), tapa = C.GASTADO)
        for (i in 1..n) { val alto = y - i * (ZOCALO + 0.2f) / n; val d = FACHADA - porche - i * vuelo; caja(v, s0, s1, d, d + vuelo, b - 1f, alto, C.ESCALERA, tapa = C.GASTADO) }
        // Los pasamanos y las dos columnas del porche con su tejadillo.
        val pie = FACHADA - porche - n * vuelo
        for (s in listOf(s1, s0)) {
            drawPath(trazo(calle(s, FACHADA - porche, y + 0.15f), calle(s, pie, b - 0.1f), calle(s, pie, b + 0.85f), calle(s, FACHADA - porche, y + 0.95f)), v.cara(lerp(h.moldura, h.muro, 0.35f), CamaraPsicodelia.N_ARRIBA_DE_LA_CUESTA, calle(s, pie + 1f, b + 1f)))
            caja(v, s - 0.11f, s + 0.11f, pie - 0.1f, pie + 0.12f, b - 0.3f, b + 1.15f, h.moldura)
            caja(v, s - 0.1f, s + 0.1f, FACHADA - porche, FACHADA - porche + 0.2f, y, y + 2.6f, h.moldura)
        }
        caja(v, s0 - 0.25f, s1 + 0.25f, FACHADA - porche - 0.25f, FACHADA, y + 2.6f, y + 3f, h.moldura, tapa = C.TEJA)
    }

    /** El remate de cada una: el frontón, la cornisa alta de la falsa fachada o la torrecilla con su cono. */
    private fun DrawScope.remate(v: VistaPsicodelia, h: CasaPsicodelia) {
        val b = h.base; val a = b + h.cornisa; val d = FACHADA - 0.75f
        when (h.remate) {
            RematePsicodelia.FRONTON -> {
                val s0 = h.s0 - 0.4f; val s1 = h.s1 + 0.4f; val en = calle(h.medio, FACHADA, a + 1.5f)
                caja(v, s0, s1, d, FACHADA, a - 0.28f, a + 0.22f, h.moldura)
                drawPath(plano(FACHADA - 0.3f, listOf(Offset(s0 + 0.35f, a + 0.2f), Offset(s0 + 0.35f, a + 0.42f), Offset(h.medio, b + h.alto + 0.1f), Offset(s1 - 0.35f, a + 0.42f), Offset(s1 - 0.35f, a + 0.2f))), v.cara(lerp(h.muro, C.TINTA, 0.1f), CamaraPsicodelia.N_FACHADA, en))
                // La ventana del desván, y la sombra del vuelo del tejado.
                val w = ParedPsicodelia(h.medio - 0.75f, FACHADA - 0.32f, h.medio + 0.75f, FACHADA - 0.32f)
                ventana(v, w, 0.1f, 0.9f, a + 0.7f, a + (h.alto - h.cornisa) * 0.58f, h.moldura, luz(v, h, 2))
                // El vuelo, visto por debajo.
                for (x in listOf(s0, s1)) drawPath(trazo(calle(x, d, a + 0.35f), calle(h.medio, d, b + h.alto + 0.05f), calle(h.medio, FACHADA, b + h.alto + 0.05f), calle(x, FACHADA, a + 0.35f)), v.cara(h.moldura, V3(0f, -1f, 0f), en, enSombra = true))
                val g = if (h.alto - h.cornisa > 3.5f) 0.5f else 0.42f
                tabla(v, Offset(s1, a + 0.05f - g), Offset(h.medio, b + h.alto - g), FACHADA - 0.5f, 0.42f, h.muro, enSombra = true); tabla(v, Offset(h.medio, b + h.alto - g), Offset(s0, a + 0.05f - g), FACHADA - 0.5f, 0.42f, h.muro, enSombra = true)
                tabla(v, Offset(s1, a + 0.4f), Offset(h.medio, b + h.alto + 0.1f), d, g, h.moldura); tabla(v, Offset(h.medio, b + h.alto + 0.1f), Offset(s0, a + 0.4f), d, g, h.moldura)
                tabla(v, Offset(s1, a + 0.58f), Offset(h.medio, b + h.alto + 0.32f), d - 0.1f, 0.24f, C.TEJA); tabla(v, Offset(h.medio, b + h.alto + 0.32f), Offset(s0, a + 0.58f), d - 0.1f, 0.24f, C.TEJA)
            }
            RematePsicodelia.CORNISA -> {
                val w = ParedPsicodelia(h.s0, FACHADA, h.s1, FACHADA)
                trozo(v, w, 0f, 1f, a, b + h.alto, h.muro); trozo(v, w, 0f, 1f, b + h.alto - 0.8f, b + h.alto, h.muro, enSombra = true)
                caja(v, h.s0 - 0.1f, h.s1 + 0.1f, d + 0.35f, FACHADA, a - 0.2f, a + 0.1f, h.moldura)
                for (i in 0..5) { val s = h.s0 + 0.3f + (h.s1 - h.s0 - 0.6f) * i / 5f; caja(v, s - 0.13f, s + 0.13f, d + 0.15f, FACHADA, b + h.alto - 0.75f, b + h.alto, h.moldura) }
                caja(v, h.s0 - 0.2f, h.s1 + 0.2f, d, FACHADA, b + h.alto, b + h.alto + 0.45f, h.moldura)
            }
            RematePsicodelia.TORRE -> {
                // El tejado bajo de la casa y, sobre el mirador, la torrecilla de tres caras con su cono.
                val t = h.muro; val en = calle(h.medio, FACHADA, a + 1f)
                drawPath(plano(FACHADA - 0.2f, listOf(Offset(h.s0 - 0.2f, a), Offset(h.s0 + 0.3f, a + 1.7f), Offset(h.s1 - 0.2f, a + 1.7f), Offset(h.s1 + 0.2f, a))), v.cara(C.TEJA, V3(CamaraPsicodelia.N_FACHADA.x * 0.7f, 0.7f, CamaraPsicodelia.N_FACHADA.z * 0.7f), en))
                caja(v, h.s0 - 0.25f, h.s1 + 0.25f, d + 0.2f, FACHADA, a - 0.25f, a + 0.2f, h.moldura)
                val fondo = 0.95f; val bisel = 0.7f; val alta = a + 2.4f
                val caras = listOf(ParedPsicodelia(h.m1, FACHADA, h.m1 - bisel, FACHADA - fondo), ParedPsicodelia(h.m0 + bisel, FACHADA - fondo, h.m1 - bisel, FACHADA - fondo), ParedPsicodelia(h.m0, FACHADA, h.m0 + bisel, FACHADA - fondo))
                for (w in caras) { trozo(v, w, 0f, 1f, a - 0.1f, alta, t); ventana(v, w, 0.2f, 0.8f, a + 0.65f, a + 1.95f, h.moldura, 0f); trozo(v, w, -0.06f, 1.06f, alta - 0.2f, alta + 0.12f, h.moldura) }
                val punta = calle((h.m0 + h.m1) / 2f, FACHADA - 0.1f, b + h.alto)
                for (w in caras) drawPath(trazo(w.en(-0.1f, alta + 0.1f), w.en(1.1f, alta + 0.1f), punta), v.cara(C.TEJA, CamaraPsicodelia.unidad(V3(w.n.x, 0.5f, w.n.z)), w.en(0.5f, alta + 1f)))
            }
            RematePsicodelia.LLANO -> Unit
        }
    }

    // ---------------------------------------------------------------- La esquina

    /** La lavandería de la esquina: baja, de azotea llana, con el escaparate a la calle (ahí van las letras de `rotulo`) y dos ventanas arriba. */
    private fun DrawScope.lavanderia(v: VistaPsicodelia, h: CasaPsicodelia) {
        val b = h.base; val w = ParedPsicodelia(h.s0, FACHADA, h.s1, FACHADA)
        trozo(v, w, 0f, 1f, b - 1f, b + h.alto, h.muro)
        trozo(v, w, 0f, 1f, b - 1f, b + 3.7f, lerp(h.muro, C.AZUL_VERDE, 0.45f))
        val encendido = ((v.noche - 0.05f) / 0.4f).coerceIn(0f, 1f) * (if (v.m.hora >= 22.5 || v.m.hora < 6.0) 0.15f else 0.75f)
        ventana(v, w, 0.12f, 0.66f, b + 0.5f, b + 2.8f, h.moldura, encendido)
        trozo(v, w, 0.76f, 0.9f, b - 0.6f, b + 2.6f, h.hoja, enSombra = true)
        // La faja del rótulo.
        trozo(v, w, 0.04f, 0.96f, b + 3.1f, b + 3.8f, C.PUERTA)
        for (i in 0..2) ventana(v, w, 0.12f + 0.29f * i, 0.29f + 0.29f * i, b + 4.6f, b + 6.4f, h.moldura, if (i == 1) 0.6f * encendido else 0f)
        caja(v, h.s0 - 0.1f, h.s1 + 0.1f, FACHADA - 0.5f, FACHADA, b + h.alto - 0.5f, b + h.alto, h.moldura)
    }

    /** La tienda de carteles, pasado el cruce: la persiana y el toldo, chicos y medio perdidos en el fondo. */
    private fun DrawScope.tienda(v: VistaPsicodelia) {
        val s0 = 50f; val s1 = 60f; val b = suelo(s0); val w = ParedPsicodelia(s0, FACHADA, s1, FACHADA); val c = ParedPsicodelia(s0, FACHADA, s0, FACHADA + 14f)
        trozo(v, c, 0f, 1f, b, b + 6.4f, C.OCRE); trozo(v, w, 0f, 1f, b, b + 6.4f, C.OCRE)
        trozo(v, c, 0.06f, 0.5f, b + 0.5f, b + 2.6f, C.VIDRIO, enSombra = true); trozo(v, c, 0.02f, 0.56f, b + 2.7f, b + 3.5f, C.PUERTA)
        for (i in 0..2) trozo(v, c, 0.1f + 0.28f * i, 0.24f + 0.28f * i, b + 4.2f, b + 5.6f, C.VIDRIO, enSombra = true)
        trozo(v, c, -0.02f, 1.02f, b + 6f, b + 6.6f, C.MOLDURA); trozo(v, w, -0.02f, 1.02f, b + 6f, b + 6.6f, C.MOLDURA)
    }

}
