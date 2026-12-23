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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.FACHADA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.calle
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.pie
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.suelo
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.trazo
import io.github.ruddy2003.vestigium.ui.escenas.DiasPsicodelia.cajasDeLaMudanza
import io.github.ruddy2003.vestigium.ui.escenas.DiasPsicodelia.luzNegra
import io.github.ruddy2003.vestigium.ui.escenas.DiasPsicodelia.radio
import io.github.ruddy2003.vestigium.ui.escenas.FormasPsicodelia.caja
import io.github.ruddy2003.vestigium.ui.escenas.FormasPsicodelia.corre
import io.github.ruddy2003.vestigium.ui.escenas.FormasPsicodelia.cuelga
import io.github.ruddy2003.vestigium.ui.escenas.FormasPsicodelia.plano
import io.github.ruddy2003.vestigium.ui.escenas.FormasPsicodelia.tabla
import io.github.ruddy2003.vestigium.ui.escenas.FormasPsicodelia.tablas
import io.github.ruddy2003.vestigium.ui.escenas.FormasPsicodelia.trozo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.corona
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.haloDeBruma
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla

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
    /** La misma casa, de otros colores. */
    fun con(muro: Color, moldura: Color, hoja: Color) = CasaPsicodelia(s0, s1, muro, moldura, cornisa, alto, remate, m0, m1, puerta, hoja, encendidas)
}

/**
 * **La fila de la otra acera**: casas de madera, sueltas y estrechas, cada una con su mirador de tres caras, su remate y su
 * escalera, y cada una un escalón más abajo que la anterior. La grande es la de la señora Petrakis ([PETRAKIS]), gris desteñida y la
 * más clara; las otras son más chicas, más frías y cada una con su silueta. Abajo, ancha, la esquina con la lavandería; cruzando la
 * bocacalle, la tienda de carteles.
 */
internal object CasasPsicodelia {
    private val C = ColorPsicodelia
    private const val PISO = 3.3f
    /** El suelo de la planta baja, sobre la acera. */
    private const val ZOCALO = 1.3f

    val PETRAKIS = CasaPsicodelia(2.3f, 9.8f, C.PERLA, C.MOLDURA, 8.3f, 12.2f, RematePsicodelia.FRONTON, 5.7f, 9.4f, 3.9f, C.PUERTA, setOf(2))
    private val OCRE = CasaPsicodelia(10.6f, 16.8f, C.OCRE, C.CREMA, 9.4f, 10.8f, RematePsicodelia.CORNISA, 13.1f, 16.3f, 11.8f, C.MADERA, setOf(1))
    private val TORRECILLA = CasaPsicodelia(17.6f, 23.4f, C.PIZARRA, C.CREMA, 7.8f, 13.4f, RematePsicodelia.TORRE, 20.2f, 23.2f, 18.8f, C.MADERA, setOf(0))
    val LAVANDERIA = CasaPsicodelia(24.2f, 34.6f, C.CREMA, C.MOLDURA, 8.4f, 9f, RematePsicodelia.LLANO, 0f, 0f, 25.6f, C.MADERA)
    /** La tienda de carteles: dónde empieza y dónde acaba, calle abajo, y su altura. */
    const val TIENDA_0 = 41.5f
    const val TIENDA_1 = 52.5f
    private const val TIENDA_ALTO = 7.6f
    private val SUELO_TIENDA = suelo(TIENDA_0 + 1.5f)

    /** De la más cercana a la más lejana. */
    val FILA: List<CasaPsicodelia> = listOf(PETRAKIS, OCRE, TORRECILLA, LAVANDERIA)

    /** El bulto de toda la fila, para recortar la sombra que le sube por delante. */
    val SILUETAS: Path = Path().apply {
        for (h in FILA) { val ps = perfil(h).map { p(it.x, FACHADA - 0.5f, it.y) }; moveTo(ps[0].x, ps[0].y); ps.drop(1).forEach { lineTo(it.x, it.y) }; close() }
    }

    /** El contorno de una casa en el plano de la fachada, en (s, altura). */
    fun perfil(h: CasaPsicodelia): List<Offset> {
        val b = h.base; val pie = listOf(Offset(h.s0, suelo(h.s0)), Offset(h.s0, b + h.cornisa))
        val fin = listOf(Offset(h.s1, b + h.cornisa), Offset(h.s1, suelo(h.s1)))
        return pie + when (h.remate) {
            RematePsicodelia.FRONTON -> listOf(Offset(h.medio, b + h.alto))
            RematePsicodelia.TORRE -> listOf(Offset(h.m0, b + h.cornisa + 1.6f), Offset(h.m0, b + h.cornisa + 2.4f), Offset((h.m0 + h.m1) / 2f, b + h.alto), Offset(h.m1, b + h.cornisa + 2.4f))
            else -> listOf(Offset(h.s0, b + h.alto), Offset(h.s1, b + h.alto))
        } + fin
    }

    // ---------------------------------------------------------------- La fila entera

    fun DrawScope.fila(v: VistaPsicodelia) {
        if (v.tinta) with(TintaPsicodelia) { aura() }
        with(LejosPsicodelia) {
            tienda(v); velo(v, 0.5f, 118f, 1)
            lavanderia(v, LAVANDERIA); velo(v, 0.42f, 150f, 2)
            casa(v, deHoy(v, TORRECILLA)); velo(v, 0.3f, 196f, 3)
            casa(v, deHoy(v, OCRE)); velo(v, 0.2f, 262f, 4)
            nieblaEnLaCalle(v)
        }
        jardin(v)
        petrakis(v)
    }

    /**
     * Calle arriba, detrás de la casa grande: un pitósporo de jardín y la valla de tablas blancas. Dejan aire entre la casa y la columna y cierran el cuadro por la
     * derecha.
     */
    private fun DrawScope.jardin(v: VistaPsicodelia) {
        val az = Azar(Semilla.de("psicodelia", "jardin")); val en = calle(-0.5f, 20f, 4f); fun t(c: Color, luz: Float) = if (v.tinta) (if (luz > 0f) C.ULTRAMAR else TintaPsicodelia.VIOLETA) else v.p.por(lerp(c, VistaPsicodelia.gris(c), 0.4f * v.noche), luz, 0.1f)
        val oscuro = t(lerp(C.ARBOL, C.TINTA, 0.2f), -0.7f); val medio = t(C.ARBOL, -0.1f); val claro = t(lerp(C.ARBOL, C.SALVIA, 0.45f), 0.9f)
        drawPath(poligono(p(-0.4f, 20f, suelo(0f) - 0.5f), p(-0.9f, 20f, suelo(0f) - 0.5f), p(-1f, 20f, 3f), p(-0.6f, 20f, 3f)), t(C.MADERA, -0.4f))
        // La copa, en tres pisos macizos con su lado de luz.
        val copas = listOf(Triple(Offset(362f, 118f), 25f, 21f), Triple(Offset(378f, 102f), 23f, 20f), Triple(Offset(352f, 138f), 20f, 16f), Triple(Offset(384f, 132f), 24f, 20f), Triple(Offset(366f, 96f), 15f, 12f))
        for ((c, rx, ry) in copas) { val f = Path(); repeat(12) { i -> val g = i * 0.5236f; val r = az.entre(0.3f, 0.42f) * ry; f.addOval(androidx.compose.ui.geometry.Rect(c + Offset(kotlin.math.cos(g) * rx * 0.74f, kotlin.math.sin(g) * ry * 0.74f), r)) }; f.addOval(androidx.compose.ui.geometry.Rect(Offset(c.x - rx * 0.8f, c.y - ry * 0.8f), Size(rx * 1.6f, ry * 1.6f))); drawPath(f, oscuro) }
        val lado = if (v.sol.s >= 0f) -1f else 1f
        for ((c, rx, ry) in copas) { val f = Path(); val l = Path(); repeat(11) { val g = az.entre(0f, 6.28f); val d = az.entre(0.1f, 0.72f); val q = c + Offset(kotlin.math.cos(g) * rx * d + lado * rx * 0.14f, kotlin.math.sin(g) * ry * d - ry * 0.12f); val r = az.entre(2.4f, 4.6f); val o = androidx.compose.ui.geometry.Rect(Offset(q.x - r * 1.3f, q.y - r * 0.8f), Size(r * 2.6f, r * 1.6f)); if (q.y < c.y - ry * 0.12f) l.addOval(o) else f.addOval(o) }; drawPath(f, medio); drawPath(l, if (v.tinta) claro else lerp(medio, claro, 0.6f)) }
        // La valla.
        val d = FACHADA - 0.2f; val tablones = Path(); for (i in 0..15) { val s = 1.5f - 0.32f * i; tablones.addPath(plano(d, listOf(Offset(s, suelo(s)), Offset(s, suelo(s) + 1.15f), Offset(s - 0.12f, suelo(s) + 1.28f), Offset(s - 0.24f, suelo(s) + 1.15f), Offset(s - 0.24f, suelo(s))))) }
        drawPath(plano(d + 0.1f, listOf(Offset(1.6f, suelo(1.6f)), Offset(1.6f, suelo(1.6f) + 0.95f), Offset(-4f, suelo(-4f) + 0.95f), Offset(-4f, suelo(-4f)))), v.cara(lerp(C.MOLDURA, C.TINTA, 0.35f), CamaraPsicodelia.N_FACHADA, en, enSombra = true)); drawPath(tablones, v.cara(C.MOLDURA, CamaraPsicodelia.N_FACHADA, calle(0f, d, 0.8f)))
    }

    /**
     * La casa de la señora Petrakis: gris hasta mayo de 1969; los tres días de la pintura, pintada de arriba abajo hasta donde diga
     * `casa`; después, turquesa con las molduras amarillas.
     */
    private fun DrawScope.petrakis(v: VistaPsicodelia) {
        val pintada = PETRAKIS.con(C.TURQUESA, C.AMARILLO, C.PUERTA)
        if (v.casa <= 0.02f) casa(v, PETRAKIS) else if (v.casa >= 0.98f) casa(v, pintada) else {
            casa(v, PETRAKIS)
            val b = PETRAKIS.base; val y = b + 12.4f - 12f * v.casa; val s0 = PETRAKIS.s0 - 1f; val s1 = PETRAKIS.s1 + 1f
            // El borde de lo pintado va a brochazos.
            val borde = (0..18).map { i -> val k = i / 18f; p(s0 + (s1 - s0) * k, FACHADA - 0.6f, y + 0.22f * kotlin.math.sin(5.1f * i) + 0.3f * kotlin.math.sin(1.7f * i)) }
            clipPath(poligono(borde + p(s1, FACHADA - 0.6f, b + 16f) + p(s0 - 1.5f, FACHADA - 0.6f, b + 16f) + borde.first().let { Offset(it.x + 26f, it.y) })) { casa(v, pintada) }
        }
        if (v.m.con("pintura")) with(DiasPsicodelia) { andamio(v, PETRAKIS) }
    }

    /** Los colores de hoy de las otras, según `calle`: ninguna pintada, una (azules y verdes) o dos (la otra, de rojo óxido). */
    private fun deHoy(v: VistaPsicodelia, h: CasaPsicodelia): CasaPsicodelia {
        val calle = v.m.arco("calle")
        return when {
            h === TORRECILLA && calle >= 0.05f -> h.con(C.AZUL, lerp(C.MOLDURA, C.SALVIA, 0.25f), C.SALVIA)
            h === OCRE && calle >= 0.2f -> h.con(C.OXIDO, C.MOLDURA, C.MADERA)
            else -> h
        }
    }

    /** El color de la pared de una casa, hoy (para su reflejo en el asfalto mojado). */
    fun muroDeHoy(v: VistaPsicodelia, h: CasaPsicodelia): Color = if (h === PETRAKIS) (if (v.casa > 0.5f) C.TURQUESA else h.muro) else deHoy(v, h).muro

    // ---------------------------------------------------------------- Una casa

    private fun DrawScope.casa(v: VistaPsicodelia, h: CasaPsicodelia) {
        val b = h.base; val alero = b + h.cornisa; val grande = h.s0 == PETRAKIS.s0
        val w = ParedPsicodelia(h.s0, FACHADA, h.s1, FACHADA); val sombrio = lerp(h.muro, C.TINTA, 0.32f); val paso = if (grande) 0.27f else 0.36f
        // El costado que mira calle arriba, que solo se le ve entero a la grande.
        val c = ParedPsicodelia(h.s0, FACHADA, h.s0, FACHADA + 11f); trozo(v, c, 0f, 1f, suelo(h.s0), alero, h.muro); trozo(v, c, 0f, 1f, suelo(h.s0), b + ZOCALO, sombrio)
        if (grande) {
            tablas(v, c, 0f, 1f, b + ZOCALO, alero, paso, h.muro); trozo(v, c, 0f, 0.022f, b + ZOCALO, alero, h.moldura)
            for (y in listOf(b + ZOCALO + 0.9f, b + ZOCALO + PISO + 0.9f)) ventana(v, c, 0.3f, 0.42f, y, y + 1.8f, h.moldura, 0f, false)
            drawPath(trazo(calle(h.s0 - 0.35f, FACHADA - 0.4f, alero - 0.2f), calle(h.s0 - 0.35f, FACHADA + 11f, alero - 0.2f), calle(h.s0 - 0.35f, FACHADA + 11f, alero + 0.2f), calle(h.s0 - 0.35f, FACHADA - 0.4f, alero + 0.2f)), v.cara(C.TEJA, CamaraPsicodelia.N_ARRIBA_DE_LA_CUESTA, c.en(0.5f, alero)))
        }
        // La fachada, con las tablas en fajas de dos tonos y el zócalo más oscuro.
        trozo(v, w, 0f, 1f, b + ZOCALO - 0.1f, alero, h.muro)
        alSuelo(v, w, b + ZOCALO, sombrio)
        // La sombra de la cornisa sobre la pared.
        trozo(v, w, 0f, 1f, alero - cuelga(v, 0.75f), alero, h.muro, enSombra = true)
        // La del mirador, del lado contrario al sol: calle abajo de mañana, calle arriba de tarde.
        if (!v.tinta && v.r.fuerza > 0.05f && kotlin.math.abs(v.sol.s) > 0.15f) {
            val x = 0.72f * corre(v, if (grande) 1.15f else 0.95f)
            if (x < 0f) trozo(v, w, u(h, h.m0 + x), u(h, h.m0), b + ZOCALO, alero - 0.3f, h.muro, enSombra = true) else trozo(v, w, u(h, h.m1), u(h, (h.m1 + x).coerceAtMost(h.s1)), b + ZOCALO, alero - 0.3f, h.muro, enSombra = true)
        }
        tablas(v, w, 0f, 1f, b + ZOCALO, alero, paso, h.muro)
        if (grande && v.casa < 0.5f) desconchones(v, w, b)
        trozo(v, w, 0f, 1f, b + ZOCALO + PISO - 0.3f, b + ZOCALO + PISO - 0.12f, h.muro, enSombra = true)
        trozo(v, w, 0f, 1f, b + ZOCALO + PISO - 0.12f, b + ZOCALO + PISO + 0.2f, h.moldura)
        // Las esquinas de la casa, de moldura.
        val esquina = 0.24f / w.largo; trozo(v, w, 0f, esquina, b + ZOCALO, alero, h.moldura); trozo(v, w, 1f - esquina, 1f, b + ZOCALO, alero, h.moldura)
        // La ventana de encima de la puerta.
        ventana(v, w, u(h, h.puerta - 0.55f), u(h, h.puerta + 0.55f), b + ZOCALO + PISO + 0.95f, b + ZOCALO + PISO + 2.75f, h.moldura, luz(v, h, 1), grande)
        entrada(v, h, grande)
        mirador(v, h, grande)
        remate(v, h, grande)
    }

    /** El bajo de una pared, de la altura [y] a la acera, que baja con la cuesta mientras la casa va a nivel. */
    private fun DrawScope.alSuelo(v: VistaPsicodelia, w: ParedPsicodelia, y: Float, c: Color) =
        drawPath(trazo(w.en(0f, suelo(w.sa)), w.en(1f, suelo(w.sb)), w.en(1f, y), w.en(0f, y)), v.cara(c, w.n, w.en(0.5f, y - 0.7f)))

    private fun u(h: CasaPsicodelia, s: Float): Float = (s - h.s0) / (h.s1 - h.s0)

    /** Lo gastado de la casa gris: la pintura saltada, que deja ver la madera, sobre todo abajo y junto a la puerta. */
    private fun DrawScope.desconchones(v: VistaPsicodelia, w: ParedPsicodelia, b: Float) {
        if (v.tinta) return
        val az = Azar(Semilla.de("psicodelia", "desconchones")); val en = w.en(0.3f, b + 3f); val c = v.cara(lerp(C.PERLA, C.GASTADO, 0.55f), w.n, en).copy(alpha = 0.75f)
        val manchas = Path()
        repeat(9) { val x = az.entre(0.03f, 0.42f); val y = b + ZOCALO + az.entre(0.05f, if (it < 6) 1.6f else 6.4f); val a = az.entre(0.018f, 0.05f)
            // Cada una sigue la tabla en la que está: ancha y baja.
            for (j in 0..1) { val q = listOf(w.en(x - a, y + 0.27f * j), w.en(x + a * az.entre(0.5f, 1f), y + 0.27f * j), w.en(x + a * az.entre(0.4f, 0.9f), y + 0.27f * j + 0.2f), w.en(x - a * az.entre(0.3f, 0.8f), y + 0.27f * j + 0.2f)).map { t -> p(t) }
                manchas.moveTo(q[0].x, q[0].y); q.drop(1).forEach { t -> manchas.lineTo(t.x, t.y) }; manchas.close() } }
        drawPath(manchas, c)
    }

    /**
     * Cuánto alumbra la ventana [cual] de la casa: las de los vecinos, hasta que se acuestan; en fiesta, todas y hasta tarde. Las de
     * David van aparte.
     */
    private fun luz(v: VistaPsicodelia, h: CasaPsicodelia, cual: Int): Float {
        val fiesta = v.m.con("fiesta"); val noche = ((v.noche - 0.05f) / 0.4f).coerceIn(0f, 1f)
        if (fiesta) return if (v.m.hora in 2.0..5.0) 0f else 0.35f + 0.5f * noche
        return if (cual in h.encendidas) noche * (if (v.m.hora >= 23.4 || v.m.hora < 5.0) 0f else 0.62f) else 0f
    }

    /**
     * Una ventana de guillotina: el guardapolvo con su sombra, el marco de moldura, el vidrio (que de día devuelve el cielo), las
     * cortinas y el travesaño. [fina], con todo eso; si no, lo justo para lo que está lejos.
     */
    private fun DrawScope.ventana(v: VistaPsicodelia, w: ParedPsicodelia, u0: Float, u1: Float, y0: Float, y1: Float, marco: Color, luz: Float, fina: Boolean) {
        val m = 0.17f / w.largo; val en = w.en((u0 + u1) / 2f, (y0 + y1) / 2f)
        trozo(v, w, u0 - m, u1 + m, y0 - 0.16f, y1 + 0.3f, marco)
        val vidrio = w.trozo(u0, u1, y0, y1)
        if (v.tinta) {
            // El vidrio, un poco corrido de su marco: el registro.
            val lit = if (en.z < 19f && v.casa < 0.5f) C.BERMELLON else C.PAPEL; translate(-0.8f, 0.5f) { drawPath(vidrio, if (luz > 0f) lit else C.NEGRO) }; if (luz > 0f && lit == C.PAPEL) trozo(v, w, u0, u1, (y0 + y1) / 2f - 0.07f, (y0 + y1) / 2f + 0.07f, C.TINTA) else trozo(v, w, u0, u1, (y0 + y1) / 2f - 0.07f, (y0 + y1) / 2f + 0.07f, marco); return
        }
        val apagado = v.cara(C.VIDRIO, w.n, en, enSombra = true)
        val cielo = lerp(apagado, lerp(v.l.bajo, v.l.medio, 0.4f), (0.4f - 0.24f * v.noche) * (1f - v.lejos(en.z)))
        val a = p(w.en(0f, y1)).y; val z = p(w.en(0f, y0)).y
        if (luz <= 0f) drawPath(vidrio, Brush.verticalGradient(0f to lerp(apagado, C.TINTA, 0.25f), 0.42f to apagado, 0.55f to cielo, 1f to apagado, startY = a, endY = z))
        else drawPath(vidrio, Brush.verticalGradient(0f to lerp(apagado, lerp(C.VENTANA, Color.White, 0.25f), luz), 0.6f to lerp(apagado, C.VENTANA, luz), 1f to lerp(apagado, C.AMBAR, 0.9f * luz), startY = a, endY = z))
        val du = u1 - u0; val medio = (y0 + y1) / 2f
        if (fina) {
            // Las cortinas, corridas a los lados, y el sol que se quiebra en el vidrio.
            val tela = (if (luz > 0f) lerp(C.VENTANA, C.MOLDURA, 0.45f) else v.cara(C.MOLDURA, w.n, en, enSombra = true)).copy(alpha = if (luz > 0f) 0.55f * luz else 0.42f)
            drawPath(trazo(w.en(u0, y1), w.en(u0 + 0.34f * du, y1), w.en(u0 + 0.2f * du, y0), w.en(u0, y0)), tela); drawPath(trazo(w.en(u1, y1), w.en(u1 - 0.34f * du, y1), w.en(u1 - 0.2f * du, y0), w.en(u1, y0)), tela)
            if (luz <= 0f && v.dia > 0.3f) drawPath(trazo(w.en(u0 + 0.52f * du, y0), w.en(u0 + 0.78f * du, y0), w.en(u0 + 0.5f * du, y1), w.en(u0 + 0.24f * du, y1)), lerp(v.l.bajo, Color.White, 0.3f).copy(alpha = 0.2f * v.dia))
        }
        // La sombra del marco de arriba sobre el vidrio, el travesaño y la repisa con la suya.
        trozo(v, w, u0, u1, y1 - 0.2f, y1, lerp(C.VIDRIO, C.TINTA, 0.5f), enSombra = true)
        trozo(v, w, u0, u1, medio - 0.05f, medio + 0.07f, marco)
        if (!fina) return
        trozo(v, w, u0 - 1.7f * m, u1 + 1.7f * m, y1 + 0.24f, y1 + 0.42f, marco); trozo(v, w, u0 - m, u1 + m, y1 + 0.13f, y1 + 0.24f, marco, enSombra = true)
        trozo(v, w, u0 - 1.5f * m, u1 + 1.5f * m, y0 - 0.22f, y0 - 0.08f, marco); trozo(v, w, u0 - m, u1 + m, y0 - 0.36f, y0 - 0.22f, lerp(marco, C.TINTA, 0.3f), enSombra = true)
    }

    /**
     * El mirador de tres caras, de la planta baja a la cornisa, con sus ventanas en cada piso. En la casa grande, las del primer
     * piso son **la ventana de David**: detrás del vidrio, la mesa de dibujo inclinada y la lámpara.
     */
    private fun DrawScope.mirador(v: VistaPsicodelia, h: CasaPsicodelia, grande: Boolean) {
        val fondo = if (grande) 1.15f else 0.95f; val bisel = if (grande) 0.85f else 0.7f; val b = h.base; val y0 = b + 0.5f; val y1 = b + h.cornisa
        val caras = listOf(ParedPsicodelia(h.m1, FACHADA, h.m1 - bisel, FACHADA - fondo), ParedPsicodelia(h.m0 + bisel, FACHADA - fondo, h.m1 - bisel, FACHADA - fondo), ParedPsicodelia(h.m0, FACHADA, h.m0 + bisel, FACHADA - fondo))
        for ((i, w) in caras.withIndex()) {
            trozo(v, w, 0f, 1f, y0, y1, h.muro)
            trozo(v, w, 0f, 1f, y0, b + ZOCALO + 0.15f, lerp(h.muro, C.TINTA, 0.2f))
            tablas(v, w, 0f, 1f, b + ZOCALO + 0.95f, y1, if (grande) 0.27f else 0.36f, h.muro, 0.4f)
            for (piso in 0..1) {
                val suelo = b + ZOCALO + piso * PISO; if (suelo + 2.9f > y1) continue
                val m = if (i == 1) 0.09f else 0.18f; val deDavid = grande && piso == 1
                // El tablero de debajo de las ventanas, con su cuarterón.
                trozo(v, w, 0f, 1f, suelo + 0.12f, suelo + 0.95f, lerp(h.muro, h.moldura, 0.4f))
                if (grande) { val n = if (i == 1) 2 else 1; for (j in 0 until n) { val a = m + (1f - 2f * m) * j / n + 0.03f; val z = m + (1f - 2f * m) * (j + 1) / n - 0.03f; trozo(v, w, a, z, suelo + 0.28f, suelo + 0.78f, h.muro, enSombra = true); trozo(v, w, a, z, suelo + 0.28f, suelo + 0.68f, h.muro) } }
                val luz = if (deDavid) (if (v.david) (0.72f + 0.28f * ((v.noche - 0.05f) / 0.4f).coerceIn(0f, 1f)) else 0f) else luz(v, h, 0) * (if (piso == 0) 1f else if (v.m.con("fiesta")) 1f else 0f)
                if (deDavid && v.negra) { luzNegra(v, w, i, m, suelo + 1.05f, suelo + 2.95f, h.moldura); continue }
                if (i == 1) { ventana(v, w, m, 0.47f, suelo + 1.05f, suelo + 2.95f, h.moldura, luz, grande && !deDavid); ventana(v, w, 0.53f, 1f - m, suelo + 1.05f, suelo + 2.95f, h.moldura, luz, grande && !deDavid) }
                else ventana(v, w, m, 1f - m, suelo + 1.05f, suelo + 2.95f, h.moldura, luz, grande && !deDavid)
                if (deDavid && i == 1) mesa(v, w, suelo + 1.05f, v.david)
            }
            // La faja entre los pisos y el friso de arriba, con su sombra y sus dentellones.
            trozo(v, w, 0f, 1f, b + ZOCALO + PISO - 0.32f, b + ZOCALO + PISO - 0.12f, h.muro, enSombra = true)
            trozo(v, w, -0.02f, 1.02f, b + ZOCALO + PISO - 0.12f, b + ZOCALO + PISO + 0.2f, h.moldura)
            trozo(v, w, -0.02f, 1.02f, y1 - 0.45f, y1, h.moldura)
            if (grande && !v.tinta) { val n = if (i == 1) 7 else 3; val d = Path(); for (j in 0 until n) d.addPath(w.trozo((j + 0.25f) / n, (j + 0.75f) / n, y1 - 0.42f, y1 - 0.24f)); drawPath(d, v.cara(lerp(h.moldura, C.TINTA, 0.35f), w.n, w.en(0.5f, y1), enSombra = true)) }
        }
        if (grande && v.m.con("radio")) radio(v, caras[1], b + ZOCALO + PISO + 1.05f)
    }

    /** La mesa de dibujo de David: el tablero inclinado, con un cartel empezado, y el brazo de la lámpara; a contraluz si está [encendida]. */
    private fun DrawScope.mesa(v: VistaPsicodelia, w: ParedPsicodelia, y: Float, encendida: Boolean) {
        val k = CamaraPsicodelia.k(w.en(0.5f, y).z); fun q(u: Float, alto: Float) = p(w.en(u, y + alto))
        val tinta = if (v.tinta) (if (encendida) C.NEGRO else C.ULTRAMAR) else if (encendida) lerp(C.TINTA, C.MADERA, 0.3f) else v.cara(lerp(C.MADERA, C.PERLA, 0.3f), w.n, w.en(0.5f, y), enSombra = true)
        if (v.tinta && encendida) clipPath(w.trozo(0.09f, 0.91f, y, y + 1.9f)) { val c = if (v.casa < 0.5f) C.PAPEL else C.BERMELLON; for ((r, t) in listOf(1.15f to C.MAGENTA, 1f to c, 0.62f to C.MAGENTA, 0.5f to c)) drawCircle(t, r * k, q(0.53f, 1.2f)) } // la luz, en anillos
        drawPath(poligono(q(0.12f, 0f), q(0.12f, 0.35f), q(0.66f, 0.85f), q(0.72f, 0.72f), q(0.72f, 0f)), tinta)
        drawLine(tinta, q(0.78f, 0f), q(0.8f, 1.05f), 0.09f * k, StrokeCap.Round); drawLine(tinta, q(0.8f, 1.05f), q(0.56f, 1.4f), 0.09f * k, StrokeCap.Round)
        if (v.tinta || !encendida) return
        drawCircle(Color(0xFFFFF3CF), 0.15f * k, q(0.53f, 1.3f))
        if (v.humo) bruma(v, w, y, k)
        haloDeBruma(q(0.6f, 1.1f), (if (v.humo) 6.6f else 5.4f) * k, (if (v.humo) 5.2f else 4.4f) * k, if (v.humo) lerp(C.VENTANA, C.AMBAR, 0.4f) else C.VENTANA, (0.25f + 1.25f * v.noche) * (if (v.humo) 0.86f else 1f))
    }

    /** Las noches de los viernes (`humo`): una bruma tibia que se queda en una capa plana debajo de la lámpara, de lado a lado de la ventana. */
    private fun DrawScope.bruma(v: VistaPsicodelia, w: ParedPsicodelia, y: Float, k: Float) {
        val c = Color(0xFFFFEFD6)
        clipPath(w.trozo(0.09f, 0.91f, y, y + 1.9f)) {
            for ((alto, r, a) in listOf(Triple(0.94f, 0.27f, 1f), Triple(0.62f, 0.13f, 0.7f), Triple(1.2f, 0.08f, 0.6f))) { val m = p(w.en(0.5f, y + alto)); mancha(m, 2.4f * k, r * k, c, a * v.noche) }
        }
    }

    // ---------------------------------------------------------------- La entrada

    /** La puerta en alto, con su porche de dos columnas, y la escalera de madera que baja a la acera. */
    private fun DrawScope.entrada(v: VistaPsicodelia, h: CasaPsicodelia, grande: Boolean) {
        val b = h.base; val y = b + ZOCALO; val s0 = h.puerta - 0.85f; val s1 = h.puerta + 0.85f; val w = ParedPsicodelia(h.s0, FACHADA, h.s1, FACHADA)
        // El hueco del porche, en sombra, con la puerta al fondo.
        trozo(v, w, u(h, s0), u(h, s1), y, y + 2.75f, lerp(h.muro, C.TINTA, 0.35f), enSombra = true)
        trozo(v, w, u(h, h.puerta - 0.55f), u(h, h.puerta + 0.55f), y, y + 2.4f, h.moldura, enSombra = true)
        trozo(v, w, u(h, h.puerta - 0.45f), u(h, h.puerta + 0.45f), y, y + 2.25f, h.hoja, enSombra = v.noche < 0.4f)
        if (grande) {
            // Los cuarterones, el vidrio de arriba y el pomo.
            trozo(v, w, u(h, h.puerta - 0.28f), u(h, h.puerta + 0.28f), y + 1.25f, y + 2.05f, if (v.tinta && v.m.con("fiesta")) C.PAPEL else C.VIDRIO, enSombra = true)
            trozo(v, w, u(h, h.puerta - 0.28f), u(h, h.puerta + 0.28f), y + 0.25f, y + 0.95f, lerp(h.hoja, C.TINTA, 0.3f), enSombra = true)
            if (v.m.con("fiesta") && !v.tinta) corona(v.l, p(w.en(u(h, h.puerta), y + 1.55f)), 4.6f, cinta = C.PUERTA)
        }
        // Los peldaños, de arriba abajo: la contrahuella, en sombra; la huella, gastada y al sol.
        val n = 7; val vuelo = 0.27f; val porche = 1f
        caja(v, s0, s1, FACHADA - porche, FACHADA, b - 1f, y, lerp(h.muro, C.TINTA, 0.25f), tapa = C.GASTADO)
        for (i in 1..n) { val alto = y - i * (ZOCALO + 0.2f) / n; val d = FACHADA - porche - i * vuelo; caja(v, s0, s1, d, d + vuelo, b - 1f, alto, lerp(C.ESCALERA, C.TINTA, 0.12f), tapa = lerp(C.GASTADO, C.CREMA, 0.2f)) }
        if (v.m.con("mudanza") && grande) cajasDeLaMudanza(v, h)
        // Los pasamanos y las dos columnas del porche con su tejadillo.
        val pie = FACHADA - porche - n * vuelo
        for (s in listOf(s1, s0)) {
            drawPath(trazo(calle(s, FACHADA - porche, y + 0.15f), calle(s, pie, b - 0.1f), calle(s, pie, b + 0.85f), calle(s, FACHADA - porche, y + 0.95f)), v.cara(lerp(h.moldura, h.muro, 0.35f), CamaraPsicodelia.N_ARRIBA_DE_LA_CUESTA, calle(s, pie + 1f, b + 1f)))
            caja(v, s - 0.11f, s + 0.11f, pie - 0.1f, pie + 0.12f, b - 0.3f, b + 1.15f, h.moldura)
            caja(v, s - 0.1f, s + 0.1f, FACHADA - porche, FACHADA - porche + 0.2f, y, y + 2.6f, h.moldura)
        }
        caja(v, s0 - 0.25f, s1 + 0.25f, FACHADA - porche - 0.25f, FACHADA, y + 2.6f, y + 3f, h.moldura, tapa = C.TEJA)
        if (grande) {
            // El frontoncillo del porche, con el medio sol de listones de estas casas.
            val d = FACHADA - porche - 0.2f; val a = y + 3f; val en = calle(h.puerta, d, a + 0.4f)
            drawPath(plano(d, listOf(Offset(s0 - 0.25f, a), Offset(h.puerta, a + 0.95f), Offset(s1 + 0.25f, a))), v.cara(lerp(h.muro, h.moldura, 0.45f), CamaraPsicodelia.N_FACHADA, en))
            if (!v.tinta) { val rayos = Path(); for (i in 0..6) { val g = 3.1416f * (i + 1) / 8f; val q = p(h.puerta, d, a + 0.06f); val r = p(h.puerta + 0.8f * kotlin.math.cos(g), d, a + 0.06f + 0.62f * kotlin.math.sin(g)); rayos.moveTo(q.x, q.y); rayos.lineTo(r.x, r.y) }
                drawPath(rayos, v.cara(C.TINTA, CamaraPsicodelia.N_FACHADA, en, enSombra = true).copy(alpha = 0.45f), style = Stroke(0.6f)) }
            tabla(v, Offset(s1 + 0.35f, a + 0.12f), Offset(h.puerta, a + 1.12f), d - 0.12f, 0.2f, h.moldura); tabla(v, Offset(h.puerta, a + 1.12f), Offset(s0 - 0.35f, a + 0.12f), d - 0.12f, 0.2f, h.moldura)
        }
    }

    // ---------------------------------------------------------------- El remate

    /** El remate de cada una: el frontón, la cornisa alta de la falsa fachada o la torrecilla con su cono. */
    private fun DrawScope.remate(v: VistaPsicodelia, h: CasaPsicodelia, grande: Boolean) {
        val b = h.base; val a = b + h.cornisa; val d = FACHADA - 0.75f
        when (h.remate) {
            RematePsicodelia.FRONTON -> {
                val s0 = h.s0 - 0.4f; val s1 = h.s1 + 0.4f; val en = calle(h.medio, FACHADA, a + 1.5f)
                caja(v, s0, s1, d, FACHADA, a - 0.28f, a + 0.22f, h.moldura)
                val tono = lerp(h.muro, C.TINTA, 0.1f); val plano = plano(FACHADA - 0.3f, listOf(Offset(s0 + 0.35f, a + 0.2f), Offset(s0 + 0.35f, a + 0.42f), Offset(h.medio, b + h.alto + 0.1f), Offset(s1 - 0.35f, a + 0.42f), Offset(s1 - 0.35f, a + 0.2f)))
                drawPath(plano, v.cara(tono, CamaraPsicodelia.N_FACHADA, en))
                if (!v.tinta) escamas(v, h, a, tono, en)
                // La ventana del desván, y la sombra del vuelo del tejado.
                val w = ParedPsicodelia(h.medio - 0.75f, FACHADA - 0.32f, h.medio + 0.75f, FACHADA - 0.32f)
                ventana(v, w, 0.1f, 0.9f, a + 0.7f, a + (h.alto - h.cornisa) * 0.58f, h.moldura, luz(v, h, 2), true)
                // El vuelo, visto por debajo.
                for (x in listOf(s0, s1)) drawPath(trazo(calle(x, d, a + 0.35f), calle(h.medio, d, b + h.alto + 0.05f), calle(h.medio, FACHADA, b + h.alto + 0.05f), calle(x, FACHADA, a + 0.35f)), v.cara(h.moldura, V3(0f, -1f, 0f), en, enSombra = true))
                val g = if (h.alto - h.cornisa > 3.5f) 0.5f else 0.42f
                tabla(v, Offset(s1, a + 0.05f - g), Offset(h.medio, b + h.alto - g), FACHADA - 0.5f, 0.42f, h.muro, enSombra = true); tabla(v, Offset(h.medio, b + h.alto - g), Offset(s0, a + 0.05f - g), FACHADA - 0.5f, 0.42f, h.muro, enSombra = true)
                tabla(v, Offset(s1, a + 0.4f), Offset(h.medio, b + h.alto + 0.1f), d, g, h.moldura); tabla(v, Offset(h.medio, b + h.alto + 0.1f), Offset(s0, a + 0.4f), d, g, h.moldura)
                tabla(v, Offset(s1, a + 0.58f), Offset(h.medio, b + h.alto + 0.32f), d - 0.1f, 0.24f, C.TEJA); tabla(v, Offset(h.medio, b + h.alto + 0.32f), Offset(s0, a + 0.58f), d - 0.1f, 0.24f, C.TEJA)
                // Las ménsulas de la cornisa.
                if (grande) mensulas(v, h.s0 + 0.3f, h.s1 - 0.3f, 8, d + 0.12f, a - 0.62f, a - 0.26f, h.moldura)
            }
            RematePsicodelia.CORNISA -> {
                val w = ParedPsicodelia(h.s0, FACHADA, h.s1, FACHADA)
                trozo(v, w, 0f, 1f, a, b + h.alto, h.muro); trozo(v, w, 0f, 1f, b + h.alto - cuelga(v, 0.75f), b + h.alto, h.muro, enSombra = true)
                caja(v, h.s0 - 0.1f, h.s1 + 0.1f, d + 0.35f, FACHADA, a - 0.2f, a + 0.1f, h.moldura)
                mensulas(v, h.s0 + 0.3f, h.s1 - 0.3f, 6, d + 0.15f, b + h.alto - 0.75f, b + h.alto, h.moldura)
                caja(v, h.s0 - 0.2f, h.s1 + 0.2f, d, FACHADA, b + h.alto, b + h.alto + 0.45f, h.moldura)
                antena(v, h.s0 + 2.2f, b + h.alto + 0.4f, 2.9f)
            }
            RematePsicodelia.TORRE -> {
                // El tejado bajo de la casa y, sobre el mirador, la torrecilla de tres caras con su cono.
                val t = h.muro; val en = calle(h.medio, FACHADA, a + 1f)
                drawPath(plano(FACHADA - 0.2f, listOf(Offset(h.s0 - 0.2f, a), Offset(h.s0 + 0.3f, a + 1.7f), Offset(h.s1 - 0.2f, a + 1.7f), Offset(h.s1 + 0.2f, a))), v.cara(C.TEJA, V3(CamaraPsicodelia.N_FACHADA.x * 0.7f, 0.7f, CamaraPsicodelia.N_FACHADA.z * 0.7f), en))
                caja(v, h.s0 - 0.25f, h.s1 + 0.25f, d + 0.2f, FACHADA, a - 0.25f, a + 0.2f, h.moldura)
                val fondo = 0.95f; val bisel = 0.7f; val alta = a + 2.4f
                val caras = listOf(ParedPsicodelia(h.m1, FACHADA, h.m1 - bisel, FACHADA - fondo), ParedPsicodelia(h.m0 + bisel, FACHADA - fondo, h.m1 - bisel, FACHADA - fondo), ParedPsicodelia(h.m0, FACHADA, h.m0 + bisel, FACHADA - fondo))
                for (w in caras) { trozo(v, w, 0f, 1f, a - 0.1f, alta, t); ventana(v, w, 0.2f, 0.8f, a + 0.65f, a + 1.95f, h.moldura, if (v.m.con("fiesta")) luz(v, h, 1) else 0f, false); trozo(v, w, -0.06f, 1.06f, alta - 0.2f, alta + 0.12f, h.moldura) }
                val punta = calle((h.m0 + h.m1) / 2f, FACHADA - 0.1f, b + h.alto)
                for (w in caras) drawPath(trazo(w.en(-0.1f, alta + 0.1f), w.en(1.1f, alta + 0.1f), punta), v.cara(C.TEJA, CamaraPsicodelia.unidad(V3(w.n.x, 0.5f, w.n.z)), w.en(0.5f, alta + 1f)))
                val q = p(punta); drawLine(v.cara(C.MADERA, CamaraPsicodelia.N_FACHADA, punta), q, q + Offset(0f, -4f), 0.8f, StrokeCap.Round)
            }
            RematePsicodelia.LLANO -> Unit
        }
    }

    /** Una hilera de [n] ménsulas, cada una con la sombra que deja a su lado. */
    private fun DrawScope.mensulas(v: VistaPsicodelia, s0: Float, s1: Float, n: Int, d: Float, y0: Float, y1: Float, c: Color) {
        for (i in 0 until n) { val s = s0 + (s1 - s0) * i / (n - 1f); caja(v, s - 0.12f, s + 0.12f, d, FACHADA, y0, y1, c) }
    }

    /** Las tejuelas de escama del frontón, en hileras. */
    private fun DrawScope.escamas(v: VistaPsicodelia, h: CasaPsicodelia, a: Float, tono: Color, en: V3) {
        val filas = Path(); val alto = h.alto - h.cornisa; val d = FACHADA - 0.31f
        for (i in 1..9) {
            val y = 0.36f * i; val medio = (h.s1 - h.s0) / 2f * (1f - y / alto) - 0.25f; if (medio < 0.5f) break
            var s = h.medio - medio; val ancho = 0.46f; var primero = true
            while (s < h.medio + medio) { val q = p(s, d, a + y); val r = p(s + ancho / 2f, d, a + y - 0.13f); val t = p(s + ancho, d, a + y)
                if (primero) filas.moveTo(q.x, q.y); primero = false; filas.lineTo(r.x, r.y); filas.lineTo(t.x, t.y); s += ancho }
        }
        drawPath(filas, v.cara(lerp(tono, C.SOMBRA, 0.5f), CamaraPsicodelia.N_FACHADA, en, enSombra = true).copy(alpha = 0.45f), style = Stroke(0.6f))
    }

    /** Una antena de televisión en el tejado. */
    private fun DrawScope.antena(v: VistaPsicodelia, s: Float, y: Float, alto: Float) {
        val d = FACHADA + 2.5f; val en = calle(s, d, y); val c = if (v.tinta) C.PAPEL else v.cara(lerp(C.TINTA, C.PIZARRA, 0.35f), CamaraPsicodelia.N_FACHADA, en, enSombra = true)
        val hierros = Path(); fun raya(a: V3, b: V3) { val q = p(a); val r = p(b); hierros.moveTo(q.x, q.y); hierros.lineTo(r.x, r.y) }
        raya(calle(s, d, y - 0.4f), calle(s, d, y + alto)); raya(calle(s - 1.1f, d, y + alto - 0.1f), calle(s + 1.1f, d, y + alto - 0.25f))
        for (i in 0..4) { val x = s - 1f + 0.5f * i; val l = 0.75f - 0.1f * i; raya(calle(x, d - l, y + alto - 0.17f), calle(x, d + l, y + alto - 0.17f)) }
        drawPath(hierros, c, style = Stroke(0.75f))
    }

    // ---------------------------------------------------------------- La esquina

    /**
     * La lavandería de la esquina: baja y ancha, de azotea llana, con el escaparate grande a la calle (ahí van las letras de `rotulo`), su fila
     * de lavadoras, el toldo y la banda del rótulo; arriba, las ventanas de una vivienda.
     */
    private fun DrawScope.lavanderia(v: VistaPsicodelia, de: CasaPsicodelia) {
        val h = if (v.tinta) de.con(C.PERLA, C.MOLDURA, de.hoja) else de; val b = h.base; val w = ParedPsicodelia(h.s0, FACHADA, h.s1, FACHADA); val az = lerp(h.muro, C.AZUL_VERDE, 0.6f)
        trozo(v, w, 0f, 1f, b, b + h.alto, h.muro); trozo(v, w, 0f, 1f, b + h.alto - 0.5f - cuelga(v, 0.5f), b + h.alto, h.muro, enSombra = true)
        tablas(v, w, 0f, 1f, b + 5.2f, b + h.alto - 0.5f, 0.42f, h.muro)
        alSuelo(v, w, b + 4.9f, az)
        val abierta = v.m.hora >= 7.0 && v.m.hora < 22.5
        val noche = ((v.noche - 0.05f) / 0.4f).coerceIn(0f, 1f); val encendido = noche * (if (abierta) 0.9f else 0.12f)
        // La puerta, al lado de arriba, y el vidrio grande.
        trozo(v, w, 0.045f, 0.185f, b + 0.6f, b + 3.7f, h.moldura); trozo(v, w, 0.07f, 0.16f, b + 0.7f, b + 3.5f, C.VIDRIO, enSombra = true)
        escaparate(v, w, 0.235f, 0.955f, b + 0.35f, b + 3.9f, h.moldura, encendido)
        // Las lavadoras, en fila, con su ojo.
        val k = CamaraPsicodelia.k(w.en(0.6f, b).z)
        if (v.rotulo != EscenaPsicodelia.Rotulo.NUEVO) for (i in 0..3) {
            val u = 0.335f + 0.17f * i; val en = w.en(u, b + 1.4f); val caja = lerp(if (v.tinta) C.PAPEL else v.cara(C.MOLDURA, w.n, en, enSombra = true), lerp(C.VENTANA, Color.White, 0.55f), 0.7f * encendido)
            drawPath(w.trozo(u - 0.068f, u + 0.068f, b + 0.5f, b + 2f), if (v.tinta) C.PAPEL else caja); drawCircle(if (v.tinta) C.NEGRO else v.cara(C.VIDRIO, w.n, en, enSombra = true), 0.4f * k, p(en))
        }
        if (v.rotulo != EscenaPsicodelia.Rotulo.NADA) letras(v, w, b)
        toldo(v, w, 0.21f, 0.975f, b + 4.15f, listOf(C.PUERTA, C.MOLDURA), 9)
        // La banda del rótulo.
        trozo(v, w, 0.02f, 0.98f, b + 4.2f, b + 5.3f, C.MOLDURA); trozo(v, w, 0.035f, 0.965f, b + 4.32f, b + 5.18f, lerp(C.AZUL, C.TINTA, 0.25f))
        if (!v.tinta) for (i in 0..8) { val u = 0.13f + 0.088f * i; trozo(v, w, u, u + 0.05f, b + 4.52f, b + 4.98f, C.MOLDURA) } // letras que no se leen: tacos
        for (i in 0..2) ventana(v, w, 0.1f + 0.3f * i, 0.3f + 0.3f * i, b + 5.95f, b + 7.7f, h.moldura, if (v.m.con("fiesta")) luz(v, h, 1) else if (i == 1) 0.62f * noche * (if (v.m.hora >= 23.4 || v.m.hora < 5.0) 0f else 1f) else 0f, false)
        caja(v, h.s0 - 0.1f, h.s1 + 0.1f, FACHADA - 0.5f, FACHADA, b + h.alto - 0.5f, b + h.alto, h.moldura)
        antena(v, h.s0 + 3f, b + h.alto, 3f)
        if (encendido > 0.2f && !v.tinta) { val q = pie(29.8f, FACHADA - 1.6f); scale(2.6f, 1f, q) { drawCircle(Brush.radialGradient(listOf(C.VENTANA.copy(alpha = 0.34f * encendido), Color.Transparent), q, 9f), 9f, q, blendMode = BlendMode.Plus) } }
    }

    /** Un vidrio de tienda: el marco, el vidrio con el cielo de través y, de noche, la luz de dentro. */
    private fun DrawScope.escaparate(v: VistaPsicodelia, w: ParedPsicodelia, u0: Float, u1: Float, y0: Float, y1: Float, marco: Color, luz: Float) {
        val m = 0.16f / w.largo; trozo(v, w, u0 - m, u1 + m, y0 - 0.3f, y1 + 0.14f, marco); val vidrio = w.trozo(u0, u1, y0, y1); val en = w.en((u0 + u1) / 2f, (y0 + y1) / 2f)
        if (v.tinta) { drawPath(vidrio, if (luz > 0.2f) C.BERMELLON else C.NEGRO); return }
        val apagado = v.cara(C.VIDRIO, w.n, en, enSombra = true); val a = p(w.en(0f, y1)).y; val z = p(w.en(0f, y0)).y
        drawPath(vidrio, Brush.verticalGradient(0f to lerp(lerp(apagado, C.TINTA, 0.2f), C.VENTANA, 0.75f * luz), 0.5f to lerp(apagado, lerp(C.VENTANA, Color.White, 0.25f), luz), 1f to lerp(apagado, C.AMBAR, 0.8f * luz), startY = a, endY = z))
        val du = u1 - u0; val claro = lerp(v.l.bajo, Color.White, 0.25f).copy(alpha = 0.26f * v.dia * (1f - luz))
        if (v.dia > 0.2f) { drawPath(trazo(w.en(u0 + 0.42f * du, y0), w.en(u0 + 0.6f * du, y0), w.en(u0 + 0.38f * du, y1), w.en(u0 + 0.2f * du, y1)), claro); drawPath(trazo(w.en(u0 + 0.66f * du, y0), w.en(u0 + 0.72f * du, y0), w.en(u0 + 0.5f * du, y1), w.en(u0 + 0.44f * du, y1)), claro) }
    }

    /** Un toldo de lona a rayas, bajado sobre el escaparate, con su faldón y la sombra que le echa al vidrio. */
    private fun DrawScope.toldo(v: VistaPsicodelia, w: ParedPsicodelia, u0: Float, u1: Float, y: Float, telas: List<Color>, n: Int) {
        val vuelo = 0.85f; val cae = 0.6f; val sa = w.sa + (w.sb - w.sa) * u0; val sb = w.sa + (w.sb - w.sa) * u1; val d = FACHADA - vuelo; val en = calle((sa + sb) / 2f, d, y)
        if (!v.tinta) trozo(v, w, u0, u1, y - cae - 0.4f * cuelga(v, vuelo), y, C.TINTA, enSombra = true)
        val normal = CamaraPsicodelia.unidad(V3(CamaraPsicodelia.N_FACHADA.x * 0.62f, 0.78f, CamaraPsicodelia.N_FACHADA.z * 0.62f))
        for (i in 0 until n) { val a = sa + (sb - sa) * i / n; val z = sa + (sb - sa) * (i + 1) / n; val c = telas[i % telas.size]
            drawPath(trazo(calle(a, FACHADA, y), calle(z, FACHADA, y), calle(z, d, y - cae), calle(a, d, y - cae)), v.cara(c, normal, en))
            drawPath(trazo(calle(a, d, y - cae), calle(z, d, y - cae), calle(z, d, y - cae - 0.3f), calle(a, d, y - cae - 0.3f)), v.cara(c, CamaraPsicodelia.N_FACHADA, en, enSombra = true)) }
    }

    /**
     * El nombre de la lavandería, pintado por David en el vidrio (`rotulo`): letras que se hinchan y se doblan y que no se leen. Recién
     * pintadas, grandes y vivas, con el caballete y los botes en la acera; después, las mismas, ya apagadas.
     */
    private fun DrawScope.letras(v: VistaPsicodelia, w: ParedPsicodelia, b: Float) {
        val nuevas = v.rotulo == EscenaPsicodelia.Rotulo.NUEVO; val en = w.en(0.6f, b + 2.2f)
        fun tono(c: Color) = if (v.tinta) C.PAPEL else lerp(v.l.tono(if (nuevas) c else lerp(c, C.MOLDURA, 0.35f)), c, if (v.noche > 0.3f && v.m.hora < 22.5) 0.55f else 0f).let { if (nuevas) it else it.copy(alpha = 0.8f) }
        val alto = if (nuevas) 2.1f else 1.05f; val y = b + (if (nuevas) 0.95f else 2.05f); val n = if (nuevas) 6 else 7
        for (i in 0 until n) {
            // Cada letra, un bulto entre dos ondas: la de arriba sube y la de abajo baja, y entre letra y letra queda una rendija.
            val a = 0.27f + 0.65f * i / n; val z = 0.27f + 0.65f * (i + 0.84f) / n; fun onda(u: Float) = 0.26f * kotlin.math.sin((u - 0.27f) * 9.4f)
            val c = if (i % 2 == 0) C.BERMELLON else C.AMARILLO; val m = (a + z) / 2f
            val q = listOf(w.en(a, y + onda(a)), w.en(a, y + alto * 0.72f + onda(a)), w.en(m, y + alto + onda(m)), w.en(z, y + alto * 0.78f + onda(z)), w.en(z, y + 0.1f + onda(z)), w.en(m, y - 0.16f + onda(m))).map { p(it) }
            drawPath(poligono(q), tono(c)); if (i % 3 != 1 && !v.tinta) drawLine(v.cara(C.VIDRIO, w.n, en, enSombra = true), (q[1] + q[3]) / 2f + Offset(0f, 1.4f), (q[0] + q[4]) / 2f + Offset(0f, -1.4f), 0.8f, StrokeCap.Round)
        }
        if (!nuevas) return
        // El caballete, la tabla y los botes, todavía en la acera.
        val s = 27.4f; val d = FACHADA - 1.7f; val yb = suelo(s); val madera = v.cara(C.PINO, CamaraPsicodelia.N_FACHADA, calle(s, d, yb + 1f)); val g = 0.13f * CamaraPsicodelia.k(calle(s, d, yb).z)
        for (x in listOf(s - 0.5f, s + 0.5f)) { drawLine(madera, p(x, d - 0.35f, yb), p(s + (x - s) * 0.5f, d, yb + 2.3f), g, StrokeCap.Round) }
        for (i in 1..4) { val u = i / 5f; drawLine(madera, p(s - 0.5f + 0.25f * u, d - 0.35f * (1f - u), yb + 2.3f * u), p(s + 0.5f - 0.25f * u, d - 0.35f * (1f - u), yb + 2.3f * u), g * 0.8f, StrokeCap.Round) }
        for ((x, c) in listOf(s + 1.1f to C.BERMELLON, s + 1.7f to C.AMARILLO)) { caja(v, x - 0.2f, x + 0.2f, d - 0.2f, d + 0.2f, suelo(x), suelo(x) + 0.5f, C.PERLA, tapa = c) }
    }

    /** La tienda de carteles, cruzando la bocacalle: la puerta, el escaparate con sus carteles y el toldo; desde que cierra (`cerrado`), con tablas. */
    private fun DrawScope.tienda(v: VistaPsicodelia) {
        val b = SUELO_TIENDA; val w = ParedPsicodelia(TIENDA_0, FACHADA, TIENDA_1, FACHADA); val c = ParedPsicodelia(TIENDA_0, FACHADA, TIENDA_0, FACHADA + 14f); val alto = b + TIENDA_ALTO; val muro = C.OCRE
        for (q in listOf(c, w)) { trozo(v, q, 0f, 1f, b, alto, muro); alSuelo(v, q, b + 3.9f, lerp(muro, C.PUERTA, 0.55f)); trozo(v, q, 0f, 1f, alto - 0.45f - cuelga(v, 0.35f), alto, muro, enSombra = true) }
        for (i in 0..2) ventana(v, w, 0.08f + 0.31f * i, 0.28f + 0.31f * i, b + 5.1f, b + 6.7f, C.MOLDURA, if (i == 0 && v.m.hora < 23.4 && v.m.hora > 5.0) 0.55f * ((v.noche - 0.05f) / 0.4f).coerceIn(0f, 1f) else 0f, false)
        for (i in 0..1) ventana(v, c, 0.05f + 0.2f * i, 0.17f + 0.2f * i, b + 5.1f, b + 6.7f, C.MOLDURA, 0f, false)
        val noche = ((v.noche - 0.05f) / 0.4f).coerceIn(0f, 1f); val cerrada = v.cerrada; val abierta = !cerrada && v.m.hora >= 9.0 && v.m.hora < 22.0
        // El escaparate, con tres carteles colgados, y la puerta a su lado.
        escaparate(v, w, 0.32f, 0.95f, b + 0.3f, b + 3.6f, C.MOLDURA, if (abierta) 0.9f * noche else 0f)
        trozo(v, w, 0.06f, 0.25f, b - 0.6f, b + 3f, C.MOLDURA); trozo(v, w, 0.09f, 0.22f, b - 0.5f, b + 2.8f, if (abierta && noche > 0.2f && !v.tinta) lerp(C.VIDRIO, C.VENTANA, 0.6f) else C.AZUL_VERDE, enSombra = noche < 0.2f)
        if (cerrada) {
            // El hueco, a oscuras, con dos tablas cruzadas de punta a punta y otra a lo largo; y arriba, el letrero de que se alquila.
            trozo(v, w, 0.3f, 0.97f, b + 0.2f, b + 3.7f, C.TINTA, enSombra = true); val en = w.en(0.6f, b + 2f)
            fun tablon(u0: Float, y0: Float, u1: Float, y1: Float, g: Float, c: Color) { drawPath(poligono(p(w.en(u0, y0)) + Offset(0f, 0.9f), p(w.en(u1, y1)) + Offset(0f, 0.9f), p(w.en(u1, y1 + g)) + Offset(0f, 0.9f), p(w.en(u0, y0 + g)) + Offset(0f, 0.9f)), if (v.tinta) C.NEGRO else v.l.tono(C.SOMBRA)); drawPath(poligono(p(w.en(u0, y0)), p(w.en(u1, y1)), p(w.en(u1, y1 + g)), p(w.en(u0, y0 + g))), v.cara(c, w.n, en)) }
            tablon(0.26f, b + 1.75f, 1f, b + 1.6f, 0.62f, lerp(C.PINO, C.GASTADO, 0.3f)); tablon(0.27f, b + 0.05f, 0.99f, b + 3.3f, 0.7f, C.PINO); tablon(0.27f, b + 3.3f, 0.99f, b + 0.05f, 0.7f, lerp(C.PINO, C.PAPEL, 0.3f)); tablon(0.02f, b + 1.5f, 0.26f, b + 1.2f, 0.55f, C.PINO)
            tablon(0.2f, b + 4.35f, 0.92f, b + 4.2f, 2.5f, C.PAPEL); tablon(0.26f, b + 5.75f, 0.86f, b + 5.63f, 0.72f, C.BERMELLON); tablon(0.32f, b + 4.8f, 0.8f, b + 4.7f, 0.5f, C.TINTA)
        } else for ((i, t) in listOf(C.MAGENTA, C.AMARILLO, C.ULTRAMAR).withIndex()) { val u = 0.37f + 0.19f * i; val en = w.en(u, b + 1.7f); drawPath(w.trozo(u, u + 0.145f, b + 0.7f, b + 2.9f), if (v.tinta) (if (i == 1) C.PAPEL else t) else lerp(v.cara(t, w.n, en), v.l.tono(lerp(t, C.PERLA, 0.25f)), 0.5f).copy(alpha = 0.92f)) }
        if (!cerrada) toldo(v, w, 0.28f, 1f, b + 4.05f, listOf(C.AZUL_VERDE, C.CREMA), 6)
        for (q in listOf(c, w)) trozo(v, q, -0.02f, 1.02f, alto - 0.45f, alto + 0.1f, C.MOLDURA)
        antena(v, TIENDA_0 + 4f, alto, 3.2f)
    }
}
