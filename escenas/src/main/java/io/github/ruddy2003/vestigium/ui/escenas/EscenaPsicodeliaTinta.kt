package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * **La noche de tinta** (`noche_tinta`, de 20 a 4 h): el cuadro entero impreso como un cartel de luz negra. Tres tintas planas sobre el negro
 * (magenta, bermellón y ultramar), el crema del papel y la única mezcla que sale de encimarlas (el violeta: magenta sobre ultramar).
 * Sin degradados, sin grano y sin sombras de gouache:
 *
 * - cada cara se queda con una plancha, según su color, su claridad y si le da la lámpara del porche ([cara]);
 * - el cielo son **bandas que fluyen desde la casa**, donde está la ventana de David ([cielo]); la niebla, borbotones de anillos ([borbotones]);
 * - **el registro está corrido**: detrás de cada casa, del poste y de los pilares asoma otra tinta desplazada un par de píxeles, y el
 *   contorno ondula ([aura], [REGISTRO]);
 * - los halos de las luces crecen en anillos ([bandas]) y, si el cuadro se mueve, uno por luz se abre muy despacio ([fluye]).
 *
 * Las tres tintas tienen casi la misma claridad, así que los planos se separan con el negro, el violeta y el crema.
 */
internal object TintaPsicodelia {
    private val C = ColorPsicodelia
    /** La sobreimpresión del magenta y el ultramar. */
    val VIOLETA = Color(C.MAGENTA.red * C.ULTRAMAR.red, C.MAGENTA.green * C.ULTRAMAR.green, C.MAGENTA.blue * C.ULTRAMAR.blue)
    /** Lo que se corre una tinta de otra. */
    val REGISTRO = Offset(-2.2f, 1.2f)

    private fun claridad(c: Color) = 0.3f * c.red + 0.59f * c.green + 0.11f * c.blue

    /** La plancha de lo lejano, según su claridad: el negro, el violeta o el ultramar. */
    fun plancha(k: Float): Color = if (k < 0.2f) C.NEGRO else if (k < 0.3f) VIOLETA else C.ULTRAMAR

    /**
     * La plancha de una cara. En la calle manda el color de cada casa (lo cálido, bermellón; lo frío, ultramar; lo gris, magenta; las molduras,
     * crema) y lo que da la espalda a la luna va en violeta. En el primer plano manda la lámpara del porche: lo que alumbra, en
     * bermellón y crema; lo que no, en violeta y negro.
     */
    fun cara(v: VistaPsicodelia, c: Color, n: V3, en: V3, enSombra: Boolean): Color {
        val propia = claridad(c)
        if (en.z < 6.5f) {
            var calida = 0f
            for (f in v.focos) if (f.color == C.AMBAR) { val d = f.en - en; val dist = sqrt(CamaraPsicodelia.porPunto(d, d)).coerceAtLeast(0.2f)
                calida += f.fuerza * (0.12f + 0.88f * CamaraPsicodelia.porPunto(n, d) / dist).coerceIn(0f, 1f) / (1f + (dist / f.alcance) * (dist / f.alcance)) }
            return when {
                propia < 0.3f -> C.NEGRO
                n.y > 0.7f && propia > 0.6f && calida < 0.24f -> C.ULTRAMAR // los cantos gastados, fuera de la luz
                propia > 0.66f -> if (calida > 0.24f || propia > 0.86f) C.PAPEL else if (calida > 0.04f) C.BERMELLON else VIOLETA
                calida > 0.36f -> C.BERMELLON
                calida > 0.17f -> C.MAGENTA
                n.y > 0.7f || calida > 0.09f && propia > 0.4f -> VIOLETA
                else -> C.NEGRO
            }
        }
        val calido = c.red - c.blue
        return when {
            propia < 0.2f || enSombra && propia < 0.45f -> C.NEGRO
            enSombra -> VIOLETA
            propia > 0.79f && calido < 0.26f -> C.PAPEL
            n.y > 0.7f -> if (propia < 0.55f) VIOLETA else C.ULTRAMAR
            v.sol.t(n) < -0.15f -> if (propia < 0.4f) C.NEGRO else VIOLETA
            propia < 0.34f -> if (c == C.TEJA) VIOLETA else C.NEGRO
            c.blue >= c.red -> C.ULTRAMAR
            calido > 0.16f -> C.BERMELLON
            else -> C.MAGENTA
        }
    }

    // ---------------------------------------------------------------- Las bandas

    /** Un anillo que ondula alrededor de [c]: [r], su radio; [alto], lo aplastado que está; [onda], cuánto se mueve su orilla; [fase], dónde va la onda. */
    private fun anillo(c: Offset, r: Float, alto: Float, onda: Float, fase: Float, n: Int = 72): Path = Path().apply {
        for (i in 0 until n) { val g = (2.0 * PI * i / n).toFloat(); val f = r * (1f + onda * sin(6f * g + fase) + 0.55f * onda * sin(11f * g - 1.7f * fase))
            val x = c.x + f * cos(g); val y = c.y + f * alto * sin(g); if (i == 0) moveTo(x, y) else lineTo(x, y) }
        close()
    }

    private val FOCO_DEL_CIELO = Offset(258f, 104f)

    /**
     * El cielo: el negro y las bandas que salen de detrás de la casa, cada vez más finas y separadas, hasta deshacerse antes del poste, que
     * deja en negro el sitio de la banderita. La luna, recortada; unas pocas estrellas de papel.
     */
    fun DrawScope.cielo(v: VistaPsicodelia) {
        drawRect(C.NEGRO, Offset.Zero, Size(ANCHO, ALTO))
        val tintas = listOf(C.MAGENTA, C.ULTRAMAR, C.BERMELLON)
        for (i in 7 downTo 0) {
            val r = 64f + 17.5f * i; val g = 10.5f - 0.95f * i; val onda = 0.026f + 0.004f * i; val fase = 0.8f + 0.42f * i
            drawPath(anillo(FOCO_DEL_CIELO, r, 0.86f, onda, fase, 96), tintas[i % 3]); drawPath(anillo(FOCO_DEL_CIELO, r - g, 0.86f, onda, fase, 96), C.NEGRO)
        }
        val l = v.l; val luna = Offset(l.lunaX * ANCHO, 40f)
        if (v.clima == Clima.DESPEJADO || v.clima == Clima.VIENTO || v.clima == Clima.NUBES) { drawCircle(C.NEGRO, 14f, luna); drawCircle(C.PAPEL, 9f, luna); drawCircle(C.NEGRO, 7.6f, luna + Offset(4.4f, -2.6f)) }
        val az = Azar(Semilla.de("psicodelia", "estrellas de tinta"))
        repeat(12) { val q = Offset(az.entre(4f, 112f), az.entre(4f, 56f)); if (q.x > 36f && q.x < 45f && q.y < 40f) return@repeat /* pegada al canto de la banderita */; drawPath(poligono(q + Offset(0f, -1.7f), q + Offset(0.6f, 0f), q + Offset(0f, 1.7f), q + Offset(-0.6f, 0f)), C.PAPEL) }
    }

    /** La niebla de tinta: una fila de borbotones de anillos, crema y ultramar, encimados como escamas, de [x0] a [x1] con el lomo a la altura que diga [y]. */
    fun DrawScope.borbotones(x0: Float, x1: Float, r: Float, semilla: String, y: (Float) -> Float) {
        val az = Azar(Semilla.de("psicodelia", semilla)); var x = x0; val bolas = ArrayList<Pair<Offset, Float>>()
        while (x < x1) { val g = r * az.entre(0.75f, 1.2f); bolas += Offset(x, y(x) + g * 0.7f) to g; x += g * 1.25f }
        for ((c, g) in bolas) for ((k, tinta) in listOf(1f to C.NEGRO, 0.9f to C.PAPEL, 0.66f to C.ULTRAMAR, 0.46f to C.PAPEL, 0.24f to C.ULTRAMAR)) drawOval(tinta, Offset(c.x - g * 1.35f * k, c.y - g * k), Size(2.7f * g * k, 2f * g * k))
    }

    // ---------------------------------------------------------------- El registro corrido y las orillas que ondulan

    /** El contorno de la torrecilla, recto y con lo que tiene: el cuerpo, su tejado bajo y, encima, la torre con el alero del cono. Una orilla que ondula no se lee en algo tan estrecho. */
    private val TORRE: Path = CasasPsicodelia.FILA.first { it.remate == RematePsicodelia.TORRE }.let { h ->
        val f = CamaraPsicodelia.FACHADA; val a = h.base + h.cornisa; val alta = a + 2.45f; fun q(s: Float, d: Float, y: Float) = CamaraPsicodelia.p(s, d, y)
        poligono(listOf(q(h.s0, f, CamaraPsicodelia.suelo(h.s0)), q(h.s0, f, a), q(h.s0 + 0.3f, f, a + 1.7f), q(h.m0, f, a + 1.7f), q(h.m0, f, alta), q(h.m0 - 0.12f, f, alta), q((h.m0 + h.m1) / 2f, f - 0.1f, h.base + h.alto),
            q(h.m1 - 0.6f, f - 1f, alta), q(h.m1 - 0.7f, f - 0.95f, alta), q(h.m1 - 0.7f, f - 0.95f, a), q(h.s1, f, a), q(h.s1, f, CamaraPsicodelia.suelo(h.s1))))
    }

    /** El contorno de las demás casas, a pasos cortos, con la orilla ondulada. */
    private val ONDULADO: Path = Path().apply {
        for (h in CasasPsicodelia.FILA) if (h.remate != RematePsicodelia.TORRE) {
            val ps = CasasPsicodelia.perfil(h).map { CamaraPsicodelia.p(it.x, CamaraPsicodelia.FACHADA - 0.5f, it.y) }; var i = 0f; var primero = true
            for (j in ps.indices) { val a = ps[j]; val b = ps[(j + 1) % ps.size]; val d = b - a; val largo = d.getDistance(); if (largo < 0.01f || j == ps.size - 1) continue
                val lado = Offset(-d.y / largo, d.x / largo); val n = (largo / 3.4f).toInt().coerceAtLeast(1)
                for (k in 0 until n) { val q = a + d * (k / n.toFloat()) + lado * (1.5f * sin(i * 0.62f)); if (primero) moveTo(q.x, q.y) else lineTo(q.x, q.y); primero = false; i += 1f } }
            close()
        }
    }

    /** Detrás de las casas: el aura, en bandas que siguen su contorno, y las dos planchas corridas, una a cada lado. */
    fun DrawScope.aura() {
        for ((ancho, tinta) in listOf(17f to C.NEGRO, 10.5f to C.BERMELLON, 7f to C.NEGRO)) { drawPath(TORRE, tinta, style = Stroke(ancho * 0.42f, join = StrokeJoin.Miter)); drawPath(ONDULADO, tinta, style = Stroke(ancho, join = StrokeJoin.Round)) }
        for (contorno in listOf(TORRE, ONDULADO)) { translate(REGISTRO.x, REGISTRO.y) { drawPath(contorno, C.ULTRAMAR) }; translate(-REGISTRO.x, -REGISTRO.y) { drawPath(contorno, C.PAPEL) } }
    }

    /** Lo mojado y la luz en la calzada: rayas planas de tinta debajo de cada luz. */
    fun DrawScope.reflejos(v: VistaPsicodelia) {
        for ((s, d, c) in listOf(Triple(VistaPsicodelia.FAROL_S, 11.4f, C.PAPEL), Triple(VistaPsicodelia.FAROL_LEJOS_S, 11.4f, C.PAPEL), Triple(29f, 10.6f, C.BERMELLON), Triple(7.4f, 11.6f, C.PAPEL))) {
            if (d == 11.6f && !v.david) continue
            val q = CamaraPsicodelia.pie(s, d); val k = CamaraPsicodelia.k(CamaraPsicodelia.calle(s, d, 0f).z)
            for (i in 0..5) { val y = q.y + i * 0.42f * k; val w = k * (1.5f - 0.2f * i) * (if (i % 2 == 0) 1f else 0.6f); val x = q.x + k * 0.35f * sin(1.9f * i); drawPath(onda(x - w, x + w, y, 0.13f * k), if (i % 3 == 2) C.ULTRAMAR else c) }
        }
    }
    private fun onda(x0: Float, x1: Float, y: Float, g: Float): Path = Path().apply { val m = (x0 + x1) / 2f; moveTo(x0, y); cubicTo(m - (m - x0) * 0.4f, y - 1.6f * g, m + (x1 - m) * 0.3f, y + 0.5f * g, x1, y - 0.3f * g); cubicTo(m + (x1 - m) * 0.4f, y + 1.7f * g, m - (m - x0) * 0.4f, y + 0.4f * g, x0, y); close() }

    /** El charco de la lámpara en el rellano: dos anillos de papel que ondulan sobre el bermellón de las tablas. */
    fun DrawScope.charco(planta: Path) = clipPath(planta) {
        val c = Offset(284f, 292f); for ((r, g) in listOf(58f to 2.6f, 92f to 2f, 128f to 1.4f)) drawPath(anillo(c, r, 0.42f, 0.035f, r), C.PAPEL, style = Stroke(g))
    }

    // ---------------------------------------------------------------- Los halos

    /** Lo que va encima de todo: los halos de las luces, crecidos, en anillos planos; y, si llueve, la lluvia, a rayas de papel. */
    fun DrawScope.bandas(v: VistaPsicodelia) {
        for ((q, k, tintas) in luces()) for ((i, tinta) in tintas.withIndex()) drawPath(anillo(q, k * (0.62f + 0.4f * i), 1f, 0.03f, 1.3f * i, 48), tinta, style = Stroke(k * (0.22f - 0.03f * i)))
        for ((q, k, _) in luces().take(2)) drawCircle(C.PAPEL, k * 0.4f, q)
        if (v.clima == Clima.LLUVIA || v.clima == Clima.TORMENTA) { val az = Azar(Semilla.de("psicodelia", "lluvia de tinta")); val rayas = Path(); repeat(46) { val x = az.entre(-10f, 384f); val y = az.entre(-6f, 250f); val l = az.entre(7f, 15f); rayas.moveTo(x, y); rayas.lineTo(x - l * 0.3f, y + l) }; drawPath(rayas, C.PAPEL, style = Stroke(0.8f, cap = StrokeCap.Round)) }
    }

    /** Las luces que hacen anillos: los dos faroles y la lámpara del porche. */
    private fun luces(): List<Triple<Offset, Float, List<Color>>> = listOf(VistaPsicodelia.FAROL_S, VistaPsicodelia.FAROL_LEJOS_S).map { s ->
        val en = CamaraPsicodelia.calle(s, CamaraPsicodelia.BORDILLO_LEJOS - 0.95f, CamaraPsicodelia.suelo(s) + VistaPsicodelia.FAROL_ALTO + 0.1f)
        Triple(CamaraPsicodelia.p(en), 1.15f * CamaraPsicodelia.k(en.z), listOf(C.NEGRO, C.PAPEL, C.NEGRO, C.BERMELLON))
    } + Triple(CamaraPsicodelia.p(VistaPsicodelia.PORCHE) + Offset(0f, 3f), 17f, listOf(C.PAPEL, C.BERMELLON, C.MAGENTA))

    /** Lo único que se mueve: de cada luz sale un anillo que se abre muy despacio, afinándose, y se deshace. Una vuelta cada 16 segundos. */
    fun DrawScope.fluye(reloj: Float) {
        for ((i, luz) in luces().withIndex()) { val (q, k, _) = luz; val t = ((reloj / 16f + 0.33f * i) % 1f + 1f) % 1f
            drawPath(anillo(q, k * (1.9f + 1.3f * t), 1f, 0.03f + 0.015f * t, reloj * 0.2f + i, 48), if (i == 2) C.BERMELLON else C.ULTRAMAR, style = Stroke((k * 0.15f * (1f - t)).coerceAtLeast(0.2f))) }
    }
}
