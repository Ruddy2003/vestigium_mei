package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.ALMAGRA
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.ANIL
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.BRONCE
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.CAL
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.CARMESI
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.CEDRO
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.CEDRO_LUZ
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.CEDRO_OSC
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.SEDA_ANIL
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.SEDA_VERDE
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaAndalus.TINTA
import io.github.ruddy2003.vestigium.ui.biblioteca.SitioLibretaAndalus.Companion.EN_MADEJA
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.contornoIrregular
import io.github.ruddy2003.vestigium.ui.ideario.vetas
import io.github.ruddy2003.vestigium.ui.muebles.LUZ_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.SOMBRA_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas
import kotlin.math.ceil

/** Los colores propios del rincón de la libreta de Al-Ándalus (los demás, de [PaletaAndalus]). */
internal object ColorLibretaAndalus {
    /** El cordobán verde hondo del manuscrito, su sombra y la piel clara de las cartelas. */
    val PIEL = Color(0xFF245A44)
    val PIEL_HONDA = Color(0xFF143429)
    val PIEL_CLARA = Color(0xFFE4D2A6)
    /** El papel de los folios, el enlucido de barro bajo la cal, el ladrillo del suelo y la seda de azafrán. */
    val PAPEL = Color(0xFFF3E7CC)
    val ENLUCIDO = Color(0xFFB99878)
    val LADRILLO = Color(0xFFC48A66)
    val AZAFRAN = Color(0xFFD69A2E)
    /** El hueso y el ébano de la taracea. */
    val HUESO = Color(0xFFE6D8B4)
    val EBANO = Color(0xFF2B1D17)
}

/** El mismo color con su transparencia multiplicada por [a]. */
internal fun Color.porAndalus(a: Float): Color = copy(alpha = (alpha * a).coerceIn(0f, 1f))

private val PASOS_CHARCO = floatArrayOf(0f, 0.04f, 0.09f, 0.16f, 0.25f, 0.36f, 0.5f, 0.7f, 1f)

/**
 * La brocha de [col] para un plano grande [r]: de día, el paso de la luz de la celosía a la sombra de la derecha; de noche, el
 * charco del candil (redondo, centrado en la llama), con lo que queda lejos hundido en el azul del cuarto. [sol] y [vela]: cuánto
 * mira esa cara a cada luz; [claro], para lo pálido que se apaga menos.
 */
internal fun brochaAndalus(p: PincelAndalus, col: Color, r: Rect, sol: Float = 1f, vela: Float = 1f, claro: Boolean = false): Brush {
    fun f(q: Offset) = if (claro) p.claro(col, q, sol, vela) else p.c(col, q, sol, vela)
    if (!p.oscuro) return Brush.linearGradient(listOf(f(r.topLeft), f(r.bottomRight)), r.topLeft, r.bottomRight)
    val s = p.s
    val radio = 300f * s.U / 0.95f
    return Brush.radialGradient(*Array(PASOS_CHARCO.size) { i -> PASOS_CHARCO[i] to f(s.llama + Offset(PASOS_CHARCO[i] * radio, 0f)) }, center = s.llama, radius = radio)
}

/** Hacia dónde está la luz de lo que se pinta en [x]: -1 a la izquierda (la celosía, de día, o la luna en el paño), 1 a la derecha. */
internal fun PincelAndalus.hacia(x: Float): Float = if (!oscuro || alSol) -1f else if (s.llama.x >= x) 1f else -1f

/**
 * El rincón de la libreta de Al-Ándalus, menos el códice y su atril: el muro encalado con el zócalo de almagra y su lazo blanco,
 * la vara con las madejas de seda a secar, la mesa baja de cedro (el tablero, el canto, el faldón con su taracea de hueso y
 * ébano, las patas) con las sedas tejidas dobladas debajo, y lo que hay sobre la mesa: la lanzadera, el candil de loza melada y
 * el tintero de verde y manganeso con sus cálamos.
 */
internal object RinconLibretaAndalus {

    // ---------------------------------------------------------------- el muro

    fun DrawScope.muro(s: SitioLibretaAndalus, l: LuzLibretaAndalus) {
        conPanoAndalus(l, { s.pano(it) }) { p -> paredes(s, p) }
        texturaMuro(s, l)
        suelo(s, l)
        hollin(s, l)
        sombraCodice(s, l)
        vara(s, l)
        for (i in s.madejas.indices) madeja(s, l, i)
    }

    /** La cal, los desconchones, el zócalo de almagra con la banda del lazo: el plano del muro, con la luz de [p]. */
    private fun DrawScope.paredes(s: SitioLibretaAndalus, p: PincelAndalus) {
        val U = s.U; val w = s.w
        val cal = Rect(0f, 0f, w, s.zocalo)
        drawRect(brochaAndalus(p, CAL, cal, sol = 0.9f), cal.topLeft, cal.size)
        // Tres desconchones: la cal saltada deja ver el enlucido de barro, con la sombra del labio arriba y su luz abajo.
        val chips = arrayOf(Offset(s.cx + 168f * U, 64f * U), Offset(s.cx - 186f * U, 92f * U), Offset(s.cx + 122f * U, 110f * U))
        for (j in chips.indices) {
            val c = chips[j]
            // Anchos y redondeados (no de canto): uno estrecho y oscuro se leería como un pájaro en vuelo.
            val an = (if (j == 2) 5f else 6.5f) * U
            if (!p.toca(Rect(c.x - 2f * an, c.y - 2f * an, c.x + 2f * an, c.y + 2f * an))) continue
            val forma = contornoIrregular(Rect(c.x - an, c.y - an * 0.68f, c.x + an, c.y + an * 0.72f), 610 + j, 12, 0.22f)
            drawPath(forma, p.c(ColorLibretaAndalus.ENLUCIDO, c))
            drawPath(TrazoAndalus.borde(forma, 0.5f * U, 0.9f * U), p.sombra(0.26f))
            drawPath(TrazoAndalus.borde(forma, -0.4f * U, -0.9f * U), p.c(CAL, c).porAndalus(0.9f))
        }
        val zo = Rect(0f, s.zocalo, w, s.suelo)
        val almagra = brochaAndalus(p, ALMAGRA, zo, sol = 0.9f)
        if (!p.alSol) drawRect(almagra, zo.topLeft, zo.size)
        else {
            // Debajo del tablero no entra la luz de la celosía: el paño solo pinta el zócalo de encima y el de los lados.
            drawRect(almagra, zo.topLeft, Size(w, s.mesa - zo.top))
            drawRect(almagra, Offset(0f, s.mesa), Size(maxOf(0f, s.mesaIzq), s.suelo - s.mesa))
            drawRect(almagra, Offset(s.mesaDer, s.mesa), Size(maxOf(0f, w - s.mesaDer), s.suelo - s.mesa))
        }
        lazo(s, p)
    }

    /**
     * La banda del lazo del zócalo, la del Ideario: dos filetes blancos y, entre ellos, dos cintas que se cruzan en ondas
     * contrarias, con un punto en cada ojo. Va a compás del medio, así queda igual a cualquier ancho.
     */
    private fun DrawScope.lazo(s: SitioLibretaAndalus, p: PincelAndalus) {
        val U = s.U; val w = s.w
        val y0 = s.zocalo + 3.4f * U; val y1 = s.banda - 2.4f * U
        val blanco = brochaAndalus(p, CAL, Rect(0f, y0, w, y1), sol = 0.9f)
        drawRect(blanco, Offset(0f, y0 - 1.2f * U), Size(w, 1.1f * U))
        drawRect(blanco, Offset(0f, y1 + 0.1f * U), Size(w, 1.1f * U))
        val ym = (y0 + y1) / 2f; val amp = (y1 - y0) * 0.36f; val per = 26f * U
        val x0 = s.cx - per * ceil(s.cx / per + 1f)
        val ondas = Path()
        for (sig in floatArrayOf(1f, -1f)) {
            var x = x0
            ondas.moveTo(x, ym)
            while (x < w + per) {
                ondas.quadraticTo(x + per / 4f, ym + sig * amp * 2f, x + per / 2f, ym)
                ondas.quadraticTo(x + per * 0.75f, ym - sig * amp * 2f, x + per, ym)
                x += per
            }
        }
        drawPath(ondas, blanco, style = Stroke(1.1f * U))
        val puntos = Path()
        var x = x0 + per / 4f
        while (x < w + per) { puntos.addOval(Rect(x - 1.1f * U, ym - 1.1f * U, x + 1.1f * U, ym + 1.1f * U)); x += per / 2f }
        drawPath(puntos, blanco)
    }

    /** Las pinceladas de la cal y de la almagra, encima de todo el muro (al sol y a la sombra): el plano no queda liso. */
    private fun DrawScope.texturaMuro(s: SitioLibretaAndalus, l: LuzLibretaAndalus) {
        val U = s.U
        val luz = if (l.oscuro) Color(0xFF8E9CB8) else LUZ_MUEBLE
        val som = if (l.oscuro) LuzLibretaAndalus.SOMBRA_NOCHE else SOMBRA_MUEBLE
        val cal = Rect(0f, 0f, s.w, s.zocalo - 1f * U)
        pinceladas(cal, luz, 4101, 26, U, if (l.oscuro) 0.05f else 0.12f)
        pinceladas(cal, som, 4102, 14, U, 0.03f)
        val zo = Rect(0f, s.banda + 1f * U, s.w, s.mesa)
        pinceladas(zo, luz, 4103, 12, U, 0.06f)
        pinceladas(zo, som, 4104, 10, U, 0.07f)
        // El borde del zócalo: la almagra pintada a mano sobre la cal, con su filo de sombra.
        drawRect(l.sombra(0.16f), Offset(0f, s.zocalo), Size(s.w, 0.8f * U))
    }

    /** El suelo de ladrillo, a los lados de la mesa (debajo de ella lo tapa su sombra), con sus juntas y el rodapié de almagra. */
    private fun DrawScope.suelo(s: SitioLibretaAndalus, l: LuzLibretaAndalus) {
        val U = s.U
        val p = PincelAndalus(l)
        val su = Rect(0f, s.suelo, s.w, s.h)
        drawRect(brochaAndalus(p, ColorLibretaAndalus.LADRILLO, su, sol = 0.95f, vela = 0.6f), su.topLeft, su.size)
        val juntas = Path()
        val filas = floatArrayOf(s.suelo + 0.4f * U, s.suelo + 4.6f * U)
        for (y in filas) { juntas.moveTo(0f, y); juntas.lineTo(s.w, y) }
        for (f in 0..1) {
            var x = s.cx - 200f * U + f * 9f * U
            val ya = filas[f]; val yb = if (f == 0) filas[1] else s.h
            while (x < s.w) { juntas.moveTo(x, ya); juntas.lineTo(x + (x - s.cx) * 0.03f, yb); x += 18f * U }
        }
        drawPath(juntas, p.sombra(0.3f), style = Stroke(0.7f * U))
        drawRect(p.sombra(0.3f), Offset(0f, s.suelo - 1.4f * U), Size(s.w, 1.4f * U))
    }

    /** El hollín del candil en la cal, encima de la llama: una mancha larga y blanda. */
    private fun DrawScope.hollin(s: SitioLibretaAndalus, l: LuzLibretaAndalus) {
        val U = s.U
        val c = Offset(s.llama.x + 1.5f * U, s.llama.y - 44f * U)
        val r = 48f * U
        withTransform({ scale(0.3f, 1f, c) }) {
            drawCircle(Brush.radialGradient(listOf(TINTA.copy(alpha = if (l.oscuro) 0.2f else 0.16f), TINTA.copy(alpha = 0.05f), Color.Transparent), c, r), r, c)
        }
    }

    /**
     * La sombra del códice y del atril en el muro: de día, blanda y violeta, abajo a la derecha (la luz de la celosía es difusa
     * fuera del paño); de noche, la del candil, más grande, arriba a la izquierda (la llama está abajo a la derecha).
     */
    private fun DrawScope.sombraCodice(s: SitioLibretaAndalus, l: LuzLibretaAndalus) {
        val U = s.U
        val sil = s.silueta()
        sil.addRect(Rect(s.tabla.left, s.tabla.top, s.tabla.right + 9f * U, s.tabla.bottom))
        if (!l.oscuro) {
            translate(9f * U, 5f * U) { drawPath(sil, l.sombra(0.07f)) }
            translate(5f * U, 3f * U) { drawPath(sil, l.sombra(0.09f)) }
        } else {
            // Blanda: tres pasos crecidos desde la llama (el candil está cerca del códice y su sombra se abre).
            val solo = s.silueta()
            for (k in 1..3) withTransform({ scale(1f + 0.035f * k, 1f + 0.035f * k, s.llama) }) { drawPath(solo, l.sombra(0.06f)) }
        }
    }

    // ---------------------------------------------------------------- la vara y las madejas

    /** La vara de cedro de lado a lado, sobre dos ménsulas de rollos (las de la biblioteca), con su sombra en la cal. */
    private fun DrawScope.vara(s: SitioLibretaAndalus, l: LuzLibretaAndalus) {
        val U = s.U; val w = s.w; val y = s.vara; val g = 4.8f * U
        val p = PincelAndalus(l)
        for (x in floatArrayOf(s.cx - 192f * U, s.cx + 192f * U)) if (x > -10f * U && x < w + 10f * U) mensula(s, p, x)
        val dy = if (l.oscuro) -3.4f * U else 4.4f * U
        drawRect(p.sombra(if (l.oscuro) 0.22f else 0.16f), Offset(0f, y - g / 2f + dy), Size(w, g))
        drawRect(p.sombra(0.08f), Offset(0f, y - g / 2f + dy * 1.7f), Size(w, g))
        val r = Rect(0f, y - g / 2f, w, y + g / 2f)
        drawRect(brochaAndalus(p, CEDRO, r, sol = 0.8f, vela = 0.5f), r.topLeft, r.size)
        vetas(r, p.c(CEDRO_OSC, r.center).porAndalus(0.45f), 5120, densidad = 0.7f, grosor = 0.7f, ondulacion = 0.4f)
        if (!l.oscuro) {
            drawRect(LUZ_MUEBLE.copy(alpha = 0.5f), Offset(0f, r.top + 0.5f * U), Size(w, 1.1f * U))
            drawRect(p.sombra(0.32f), Offset(0f, r.bottom - 1.5f * U), Size(w, 1.5f * U))
        } else {
            drawRect(p.sombra(0.4f), Offset(0f, r.top), Size(w, 1.6f * U))
            val filo = Brush.horizontalGradient(List(7) { i -> p.filo(0.8f, Offset(w * i / 6f, r.bottom)) }, 0f, w)
            drawRect(filo, Offset(0f, r.bottom - 1.3f * U), Size(w, 1.1f * U))
        }
    }

    /** Una ménsula de cedro con tres rollos, bajo la punta de la vara, y su sombra. */
    private fun DrawScope.mensula(s: SitioLibretaAndalus, p: PincelAndalus, x: Float) {
        val U = s.U; val y = s.vara + 2.4f * U
        val cuerpo = Path().apply {
            addRect(Rect(x - 5f * U, y - 4.5f * U, x + 5f * U, y + 1f * U))
            for (k in 0..2) { val r = (3.4f - 0.5f * k) * U; addOval(Rect(x - r, y + 1f * U + k * 4.6f * U, x + r, y + 1f * U + k * 4.6f * U + 2f * r)) }
        }
        translate(if (p.oscuro) -1.5f * U else 2.6f * U, if (p.oscuro) -1.5f * U else 2.4f * U) { drawPath(cuerpo, p.sombra(0.2f)) }
        drawPath(cuerpo, p.c(CEDRO, Offset(x, y), sol = 0.8f, vela = 0.6f))
        drawPath(TrazoAndalus.borde(cuerpo, 0.9f * U, 0.9f * U), if (p.oscuro) p.frio(0.25f) else LUZ_MUEBLE.copy(alpha = 0.4f))
        drawPath(TrazoAndalus.borde(cuerpo, -0.9f * U, -0.7f * U), p.sombra(0.35f))
    }

    /**
     * Una madeja de seda colgada a secar por la mitad sobre la vara: dos cabos gruesos de seda torcida que bajan juntos, se abren
     * un poco y se juntan abajo en la vuelta (el lazo de la madeja), por donde se ve el muro.
     */
    private fun formaMadeja(arriba: Offset, largo: Float, U: Float): Path = Path().apply {
        val x = arriba.x; val y = arriba.y - 1f * U
        val ab = 3.4f * U
        moveTo(x - 2.4f * U, y)
        cubicTo(x - ab - 1.6f * U, y + largo * 0.45f, x - ab - 1.2f * U, y + largo * 0.85f, x, y + largo)
        cubicTo(x + ab + 1.2f * U, y + largo * 0.85f, x + ab + 1.6f * U, y + largo * 0.45f, x + 2.4f * U, y)
    }

    private fun DrawScope.madeja(s: SitioLibretaAndalus, l: LuzLibretaAndalus, i: Int) {
        val U = s.U
        val arriba = s.madejas[i]
        if (arriba.x < -8f * U || arriba.x > s.w + 8f * U) return
        val largo = floatArrayOf(70f, 61f, 64f, 57f)[i] * U
        val col = arrayOf(CARMESI, ColorLibretaAndalus.AZAFRAN, ANIL, SEDA_VERDE)[i]
        val atadura = arrayOf(ColorLibretaAndalus.AZAFRAN, CARMESI, ColorLibretaAndalus.AZAFRAN, CARMESI)[i]
        val forma = formaMadeja(arriba, largo, U)
        val grueso = Stroke(4.8f * U)
        // La sombra en la cal: de día abajo a la derecha; de noche, del candil, arriba (es blanda: la madeja cuelga cerca).
        if (!l.oscuro) {
            translate(6f * U, 3.4f * U) { drawPath(forma, l.sombra(0.12f), style = grueso) }
            translate(3.6f * U, 2f * U) { drawPath(forma, l.sombra(0.12f), style = grueso) }
        } else {
            val d = if (s.llama.x > arriba.x) -1f else 1f
            translate(d * 2.6f * U, -2.4f * U) { drawPath(forma, l.sombra(0.22f), style = grueso) }
        }
        val zona = Rect(arriba.x - 13f * U, arriba.y - 6f * U, arriba.x + 13f * U, arriba.y + largo + 8f * U)
        conPanoAndalus(l, { s.enPlano(it, EN_MADEJA) }, zona) { p -> pintaMadeja(s, p, forma, arriba, largo, col, atadura) }
    }

    private fun DrawScope.pintaMadeja(s: SitioLibretaAndalus, p: PincelAndalus, forma: Path, arriba: Offset, largo: Float, col: Color, atadura: Color) {
        val U = s.U
        // De noche, a las de la izquierda (lejos del candil) las alumbra la luna de la celosía: algo de su color y el filo frío.
        val luna = p.oscuro && !p.alSol && arriba.x < s.cx
        val lado = if (luna) -1f else p.hacia(arriba.x)
        val b = Rect(arriba.x - 8f * U, arriba.y - 3f * U, arriba.x + 8f * U, arriba.y + largo + 3f * U)
        // Los dos cabos: la seda, la torsión (vueltas de sombra y de brillo a lo largo) y el brillo largo del lado de la luz.
        drawPath(forma, brochaAndalus(p, col, b, sol = 0.85f, vela = 0.9f), style = Stroke(4.8f * U))
        if (luna) drawPath(forma, lunaAndalus(col).copy(alpha = 0.55f), style = Stroke(4.8f * U))
        drawPath(forma, p.sombra(0.3f), style = Stroke(4.8f * U, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(1f * U, 1.5f * U))))
        translate(lado * 1.1f * U, 0f) { drawPath(forma, if (luna) p.frio(0.6f) else p.filo(0.45f, Offset(arriba.x, arriba.y + largo * 0.6f)), style = Stroke(0.8f * U)) }
        translate(-lado * 1.5f * U, 0f) { drawPath(forma, p.sombra(0.22f), style = Stroke(1.6f * U)) }
        // El pliegue sobre la vara, redondo.
        drawOval(p.c(col, arriba, sol = 1f, vela = 0.6f), Offset(arriba.x - 4.6f * U, arriba.y - 3.6f * U), Size(9.2f * U, 4.6f * U))
        if (luna) drawOval(lunaAndalus(col).copy(alpha = 0.55f), Offset(arriba.x - 4.6f * U, arriba.y - 3.6f * U), Size(9.2f * U, 4.6f * U))
        drawOval(if (luna) p.frio(0.5f) else p.filo(0.4f, arriba), Offset(arriba.x - 3f * U, arriba.y - 3.2f * U), Size(4f * U, 1.4f * U))
        // La atadura de otra seda, a un tercio, con su cabo suelto; abajo, unas hebras sueltas.
        val ya = arriba.y + largo * 0.3f
        val an = 5.4f * U
        drawRect(p.c(atadura, Offset(arriba.x, ya), sol = 0.85f), Offset(arriba.x - an, ya - 1.1f * U), Size(2f * an, 2.2f * U))
        drawRect(p.sombra(0.25f), Offset(arriba.x - an, ya + 0.6f * U), Size(2f * an, 0.5f * U))
        val hebras = Path().apply {
            moveTo(arriba.x + an - 1f * U, ya + 1f * U); quadraticTo(arriba.x + an + 2f * U, ya + 5f * U, arriba.x + an, ya + 9f * U)
            val yb = arriba.y + largo + 1f * U
            moveTo(arriba.x - 1.2f * U, yb); quadraticTo(arriba.x - 2.4f * U, yb + 2.4f * U, arriba.x - 1f * U, yb + 4.4f * U)
            moveTo(arriba.x + 1f * U, yb); quadraticTo(arriba.x + 2f * U, yb + 2f * U, arriba.x + 0.6f * U, yb + 3.4f * U)
        }
        drawPath(hebras, p.c(col, Offset(arriba.x, arriba.y + largo), sol = 0.85f), style = Stroke(0.6f * U))
    }

    // ---------------------------------------------------------------- la mesa baja de cedro

    fun DrawScope.mesa(s: SitioLibretaAndalus, l: LuzLibretaAndalus) {
        bajoMesa(s, l)
        val p = PincelAndalus(l)
        tablero(s, p)
        frente(s, p)
        // La luz de la celosía en el frente, por encima de todo y sin trama: el bocel, que mira un poco arriba, la coge más; el
        // faldón, de cara, menos, y la taracea se sigue leyendo debajo.
        drawRect(luzMesa(s, p, CEDRO_LUZ, 0.5f), Offset(s.mesaIzq, s.frente), Size(s.mesaDer - s.mesaIzq, s.canto - s.frente))
        drawRect(luzMesa(s, p, CEDRO, 0.24f), Offset(s.mesaIzq + 3f * s.U, s.canto), Size(s.mesaDer - s.mesaIzq - 6f * s.U, s.faldon - s.canto))
    }

    /**
     * La luz de la celosía en la mesa, por planos: un resplandor blando, a lo ancho, donde cae su paño (más fuerte en el medio de
     * su tramo y sin bordes), con el color de [col] al sol o a la luna y la fuerza [f].
     */
    private fun luzMesa(s: SitioLibretaAndalus, p: PincelAndalus, col: Color, f: Float): Brush {
        val c = p.l.pano(col, Offset(s.cx - 92f * s.U, s.frente), sol = 1f)
        return Brush.horizontalGradient(listOf(c.copy(alpha = 0f), c.copy(alpha = f * 0.62f), c.copy(alpha = f), c.copy(alpha = f * 0.62f), c.copy(alpha = 0f)), s.cx - 182f * s.U, s.cx - 6f * s.U)
    }

    /** Debajo de la mesa: su sombra en el zócalo y el suelo, y las sedas tejidas dobladas, en pila. */
    private fun DrawScope.bajoMesa(s: SitioLibretaAndalus, l: LuzLibretaAndalus) {
        val U = s.U
        val p = PincelAndalus(l)
        val r = Rect(s.mesaIzq + 4f * U, s.faldon, s.mesaDer - 4f * U, s.h)
        drawRect(Brush.verticalGradient(listOf(p.sombra(0.62f), p.sombra(0.38f)), r.top, r.bottom), r.topLeft, r.size)
        drawRect(p.sombra(0.18f), Offset(r.left - 6f * U, r.top), Size(6f * U, r.height))
        // Las sedas dobladas: cuatro paños, el más grande abajo, cada uno con su pliegue redondo de delante y su brillo.
        val cols = arrayOf(SEDA_ANIL, CARMESI, SEDA_VERDE, ColorLibretaAndalus.AZAFRAN)
        val x0 = s.cx + 18f * U
        var y = s.h - 2.6f * U
        for (k in cols.indices) {
            val an = (66f - 5f * k) * U; val al = 5.2f * U
            val izq = x0 + k * 1.6f * U + azar(77, k) * 2f * U
            val q = Rect(izq, y - al, izq + an, y)
            val c = p.c(cols[k], q.center, sol = 0.5f, vela = 0.15f)
            drawRoundRect(c, q.topLeft, q.size, androidx.compose.ui.geometry.CornerRadius(al * 0.5f))
            drawRect(p.c(Color.White, q.center, sol = 0.5f, vela = 0.15f).porAndalus(if (l.oscuro) 0.06f else 0.16f), Offset(q.left + 2f * U, q.top + 1f * U), Size(q.width - 4f * U, 0.9f * U))
            drawRect(p.sombra(0.3f), Offset(q.left + 1f * U, q.bottom - 1.4f * U), Size(q.width - 2f * U, 1.4f * U))
            drawLine(p.sombra(0.25f), Offset(q.left + q.width * 0.55f, q.top + 0.6f * U), Offset(q.left + q.width * 0.55f, q.bottom - 0.6f * U), 0.6f * U)
            y -= al - 0.4f * U
        }
        // La pila hace sombra hacia la derecha en el suelo.
        drawRect(p.sombra(0.25f), Offset(x0 + 66f * U, s.h - 5f * U), Size(10f * U, 5f * U))
    }

    /** El tablero, visto desde arriba (se ve poco: está casi de canto), con la veta a lo largo y la arista contra el muro. */
    private fun DrawScope.tablero(s: SitioLibretaAndalus, p: PincelAndalus) {
        val U = s.U
        val r = Rect(s.mesaIzq, s.mesa, s.mesaDer, s.frente)
        drawRect(brochaAndalus(p, CEDRO_LUZ, r, sol = 1f, vela = 0.75f), r.topLeft, r.size)
        // La luz de la celosía en el tablero, que mira arriba: la más fuerte de la mesa, bajo la veta.
        drawRect(luzMesa(s, p, CEDRO_LUZ, 0.85f), r.topLeft, r.size)
        vetas(r, p.c(CEDRO_OSC, r.center).porAndalus(0.3f), 7310, densidad = 1.1f, grosor = 0.7f, ondulacion = 0.35f)
        drawRect(Brush.verticalGradient(listOf(p.sombra(0.4f), p.sombra(0f)), r.top, r.top + 3.4f * U), r.topLeft, Size(r.width, 3.4f * U))
    }

    /** El canto del tablero con su moldura, el faldón con la banda de taracea y las cantoneras, y las patas. */
    private fun DrawScope.frente(s: SitioLibretaAndalus, p: PincelAndalus) {
        val U = s.U
        patas(s, p)
        val fa = Rect(s.mesaIzq + 3f * U, s.canto, s.mesaDer - 3f * U, s.faldon)
        drawRect(brochaAndalus(p, CEDRO, fa, sol = 0.72f, vela = 0.85f), fa.topLeft, fa.size)
        vetas(fa, p.c(CEDRO_OSC, fa.center).porAndalus(0.35f), 7311, densidad = 0.8f, grosor = 0.8f, ondulacion = 0.5f)
        taracea(s, p, fa)
        cantoneras(s, p, fa)
        drawRect(p.sombra(0.4f), Offset(fa.left, fa.bottom - 1.6f * U), Size(fa.width, 1.6f * U))
        // El canto: el bocel de arriba con su filo de luz, la media caña y la sombra que echa sobre el faldón.
        val ca = Rect(s.mesaIzq, s.frente, s.mesaDer, s.canto)
        drawRect(p.sombra(0.42f), Offset(fa.left, ca.bottom), Size(fa.width, 2.6f * U))
        drawRect(brochaAndalus(p, CEDRO, ca, sol = 0.82f, vela = 0.95f), ca.topLeft, ca.size)
        drawRect(brochaAndalus(p, CEDRO_LUZ, ca, sol = 1f, vela = 1f), ca.topLeft, Size(ca.width, 2.4f * U))
        if (!p.oscuro || p.alSol) drawRect(p.filo(0.55f, ca.center), ca.topLeft, Size(ca.width, 0.9f * U))
        else drawRect(Brush.horizontalGradient(List(7) { i -> p.filo(0.85f, Offset(ca.left + ca.width * i / 6f, ca.top)) }, ca.left, ca.right), ca.topLeft, Size(ca.width, 1f * U))
        drawRect(p.sombra(0.34f), Offset(ca.left, ca.top + 4.4f * U), Size(ca.width, 0.8f * U))
        drawRect(p.sombra(0.22f), Offset(ca.left, ca.bottom - 1.2f * U), Size(ca.width, 1.2f * U))
    }

    /**
     * La banda de taracea del faldón, geométrica e inventada: dos filetes de hueso y, entre ellos, dientes de sierra de hueso y
     * ébano encontrados, con un rombito de hueso en cada hueco.
     */
    private fun DrawScope.taracea(s: SitioLibretaAndalus, p: PincelAndalus, fa: Rect) {
        val U = s.U
        val y0 = fa.top + 8f * U; val y1 = fa.bottom - 8.5f * U
        val ym = (y0 + y1) / 2f
        val r = Rect(fa.left + 12f * U, y0, fa.right - 12f * U, y1)
        val hueso = brochaAndalus(p, ColorLibretaAndalus.HUESO, r, sol = 0.72f, vela = 0.85f, claro = true)
        drawRect(p.c(ColorLibretaAndalus.EBANO, r.center), r.topLeft, r.size)
        val dientes = Path(); val rombos = Path()
        val paso = 5f * U
        var x = s.cx - paso * ceil((s.cx - r.left) / paso)
        while (x < r.right) {
            dientes.moveTo(x, r.top); dientes.lineTo(x + paso, r.top); dientes.lineTo(x + paso / 2f, ym - 0.6f * U); dientes.close()
            dientes.moveTo(x + paso / 2f, r.bottom); dientes.lineTo(x + paso * 1.5f, r.bottom); dientes.lineTo(x + paso, ym + 0.6f * U); dientes.close()
            val c = Offset(x + paso, ym - 0.4f * U)
            rombos.moveTo(c.x, c.y - 0.9f * U); rombos.lineTo(c.x + 0.8f * U, c.y); rombos.lineTo(c.x, c.y + 0.9f * U); rombos.lineTo(c.x - 0.8f * U, c.y); rombos.close()
            x += paso
        }
        clipPath(Path().apply { addRect(r) }) {
            drawPath(dientes, hueso)
            drawPath(rombos, hueso)
        }
        drawRect(hueso, Offset(r.left, r.top - 1.6f * U), Size(r.width, 1.1f * U))
        drawRect(hueso, Offset(r.left, r.bottom + 0.5f * U), Size(r.width, 1.1f * U))
        drawRect(p.sombra(0.3f), Offset(r.left, r.bottom + 1.6f * U), Size(r.width, 0.6f * U))
    }

    /** Las cantoneras de bronce de las esquinas del faldón, en escuadra, con sus clavos. */
    private fun DrawScope.cantoneras(s: SitioLibretaAndalus, p: PincelAndalus, fa: Rect) {
        val U = s.U
        for (lado in 0..1) {
            val x = if (lado == 0) fa.left else fa.right
            val sg = if (lado == 0) 1f else -1f
            val pieza = Path().apply {
                moveTo(x, fa.top); lineTo(x + sg * 9f * U, fa.top); lineTo(x + sg * 9f * U, fa.top + 2.6f * U)
                lineTo(x + sg * 3f * U, fa.top + 2.6f * U); lineTo(x + sg * 3f * U, fa.bottom - 2.6f * U)
                lineTo(x + sg * 9f * U, fa.bottom - 2.6f * U); lineTo(x + sg * 9f * U, fa.bottom); lineTo(x, fa.bottom); close()
            }
            val q = Offset(x + sg * 4f * U, fa.center.y)
            translate(1f * U * p.hacia(q.x) * -1f, 1f * U) { drawPath(pieza, p.sombra(0.3f)) }
            drawPath(pieza, p.c(BRONCE, q, sol = 0.75f, vela = 0.9f))
            drawPath(TrazoAndalus.borde(pieza, 0.7f * U * -p.hacia(q.x), 0.7f * U), p.filo(0.6f, q))
            val clavos = Path()
            for (cy in floatArrayOf(fa.top + 1.3f * U, fa.center.y, fa.bottom - 1.3f * U)) {
                val cx = x + sg * (if (cy == fa.center.y) 1.5f else 6f) * U
                clavos.addOval(Rect(cx - 0.7f * U, cy - 0.7f * U, cx + 0.7f * U, cy + 0.7f * U))
            }
            drawPath(clavos, p.c(CEDRO_OSC, q))
        }
    }

    /** Las patas, cuadradas, con un pie que se abre; se ve también su cara de dentro, más honda. */
    private fun DrawScope.patas(s: SitioLibretaAndalus, p: PincelAndalus) {
        val U = s.U
        for (lado in 0..1) {
            val x0 = if (lado == 0) s.mesaIzq + 2f * U else s.mesaDer - 2f * U - s.pata
            if (x0 > s.w || x0 + s.pata < 0f) continue
            val r = Rect(x0, s.faldon - 2f * U, x0 + s.pata, s.h - 3f * U)
            translate(if (p.oscuro && !p.alSol) -2f * U else 3f * U, 0f) { drawRect(p.sombra(0.25f), r.topLeft, r.size) }
            drawRect(brochaAndalus(p, CEDRO, r, sol = 0.72f, vela = 0.85f), r.topLeft, r.size)
            // La cara de dentro (la que mira al medio), en sombra, y el pie que se abre.
            val dentro = if (lado == 0) Rect(r.right - 3f * U, r.top, r.right, r.bottom) else Rect(r.left, r.top, r.left + 3f * U, r.bottom)
            drawRect(p.sombra(0.32f), dentro.topLeft, dentro.size)
            val pie = Rect(r.left - 1.4f * U, r.bottom - 3.4f * U, r.right + 1.4f * U, r.bottom + 1.6f * U)
            drawRect(brochaAndalus(p, CEDRO, pie, sol = 0.72f, vela = 0.85f), pie.topLeft, pie.size)
            drawRect(p.filo(0.45f, pie.center), pie.topLeft, Size(pie.width, 0.8f * U))
            drawRect(p.sombra(0.35f), Offset(pie.left - 2f * U, pie.bottom), Size(pie.width + 6f * U, 1.2f * U))
            if (!p.oscuro) drawRect(LUZ_MUEBLE.copy(alpha = 0.3f), r.topLeft, Size(1.2f * U, r.height))
        }
    }

    // ---------------------------------------------------------------- lo que hay sobre la mesa

    fun DrawScope.encima(s: SitioLibretaAndalus, l: LuzLibretaAndalus) {
        val c = s.lanzadera
        conPanoAndalus(l, { s.enPlano(it, 12f) }, Rect(c.x - 21f * s.U, c.y - 10f * s.U, c.x + 21f * s.U, c.y + 10f * s.U)) { p -> lanzadera(s, p) }
        hilo(s, l)
        candil(s, l)
        if (s.hayTintero) tintero(s, l)
    }

    /** La lanzadera de boj, en barca, con la canilla de seda carmesí en su hueco y las puntas de bronce. */
    private fun DrawScope.lanzadera(s: SitioLibretaAndalus, p: PincelAndalus) {
        val U = s.U
        val c = s.lanzadera
        val boj = Color(0xFFD3A867)
        withTransform({ rotate(-7f, c) }) {
            if (!p.alSol) drawOval(p.sombra(0.34f), Offset(c.x - 16f * U, c.y + 1.2f * U), Size(36f * U, 4.2f * U))
            val costado = Path().apply {
                moveTo(c.x - 18f * U, c.y - 0.6f * U)
                quadraticTo(c.x, c.y + 5.2f * U, c.x + 18f * U, c.y - 0.6f * U)
                quadraticTo(c.x, c.y + 1.6f * U, c.x - 18f * U, c.y - 0.6f * U); close()
            }
            val cubierta = Path().apply {
                moveTo(c.x - 18f * U, c.y - 0.6f * U)
                quadraticTo(c.x, c.y - 5f * U, c.x + 18f * U, c.y - 0.6f * U)
                quadraticTo(c.x, c.y + 1.6f * U, c.x - 18f * U, c.y - 0.6f * U); close()
            }
            drawPath(costado, p.c(boj, c, sol = 0.7f, vela = 0.9f))
            drawPath(TrazoAndalus.borde(costado, 0f, -0.8f * U), p.sombra(0.3f))
            drawPath(cubierta, p.c(boj, c, sol = 1f, vela = 0.6f))
            drawPath(TrazoAndalus.borde(cubierta, 0f, 0.8f * U), p.filo(0.5f, c))
            // El hueco con la canilla devanada de seda.
            val hueco = Rect(c.x - 7.5f * U, c.y - 2.4f * U, c.x + 7.5f * U, c.y + 0.6f * U)
            drawRoundRect(p.c(CEDRO_OSC, c), hueco.topLeft, hueco.size, androidx.compose.ui.geometry.CornerRadius(1.4f * U))
            val canilla = Rect(c.x - 6f * U, c.y - 2.1f * U, c.x + 6f * U, c.y + 0.2f * U)
            drawRoundRect(p.c(CARMESI, c, sol = 0.9f), canilla.topLeft, canilla.size, androidx.compose.ui.geometry.CornerRadius(1.1f * U))
            val vueltas = Path()
            var x = canilla.left + 1f * U
            while (x < canilla.right - 0.5f * U) { vueltas.moveTo(x, canilla.top + 0.2f * U); vueltas.lineTo(x + 0.6f * U, canilla.bottom - 0.2f * U); x += 1.3f * U }
            drawPath(vueltas, p.sombra(0.3f), style = Stroke(0.4f * U))
            drawRect(p.filo(0.45f, c), Offset(canilla.left + 1f * U, canilla.top + 0.4f * U), Size(canilla.width - 2f * U, 0.5f * U))
            // Las puntas de bronce.
            for (sg in floatArrayOf(-1f, 1f)) drawCircle(p.c(BRONCE, c, sol = 0.9f), 1.2f * U, Offset(c.x + sg * 17.6f * U, c.y - 0.6f * U))
        }
    }

    /** El cabo de seda que sale de la lanzadera, cruza el tablero y cae por el canto y el faldón. */
    private fun DrawScope.hilo(s: SitioLibretaAndalus, l: LuzLibretaAndalus) {
        val U = s.U
        val c = s.lanzadera
        val p = PincelAndalus(l)
        val h = Path().apply {
            moveTo(c.x + 1.5f * U, c.y + 1.6f * U)
            quadraticTo(c.x + 5f * U, s.frente - 2f * U, c.x + 7f * U, s.frente + 0.6f * U)
            cubicTo(c.x + 8.2f * U, s.canto + 4f * U, c.x + 5f * U, s.faldon - 14f * U, c.x + 7.5f * U, s.faldon - 5f * U)
            quadraticTo(c.x + 9.5f * U, s.faldon - 2f * U, c.x + 6.4f * U, s.faldon - 3.2f * U)
        }
        translate(if (l.oscuro) -0.8f * U else 1f * U, 1f * U) { drawPath(h, p.sombra(0.3f), style = Stroke(0.8f * U)) }
        drawPath(h, p.c(CARMESI, Offset(c.x, s.canto), sol = 0.8f), style = Stroke(0.75f * U))
    }

    /**
     * El candil de piquera de barro vidriado en melado, el de la Córdoba del califato, en su platillo de barro (para el aceite que
     * gotea): la cazoleta baja, el gollete alto con su boca abierta, el asa de cinta del gollete a la espalda y la piquera larga que
     * mira al códice, con chorreones de manganeso. De día, la mecha apagada y tiznada; de noche arde (la llama, con su color).
     */
    private fun DrawScope.candil(s: SitioLibretaAndalus, l: LuzLibretaAndalus) {
        val U = s.U
        val V = 1.2f * U
        val p = PincelAndalus(l)
        val x = s.candil.x; val y = s.candil.y
        val melado = MELADO_CANDIL
        val yb = y - 6.4f * V
        val punta = Offset(s.llama.x, s.llama.y + 2.6f * U)
        val lado = p.hacia(x)
        // El platillo, con su sombra en el tablero (de día a la derecha; de noche la llama está encima y casi no la echa).
        drawOval(p.sombra(0.3f), Offset(x - (if (l.oscuro) 13f else 10f) * U, y - 1.6f * V), Size(25f * V, 4f * V))
        val plato = Rect(x - 12f * V, y - 3.2f * V, x + 12f * V, y + 1f * V)
        drawOval(p.c(BARRO_PLATO, plato.center, 0.8f, 0.9f), plato.topLeft, plato.size)
        drawOval(p.c(BARRO_PLATO, plato.center, 1f, 0.5f), Offset(plato.left + 1.2f * V, plato.top + 0.2f * V), Size(plato.width - 2.4f * V, 2.4f * V))
        drawOval(p.sombra(0.2f), Offset(plato.left + 2.6f * V, plato.top + 0.8f * V), Size(plato.width - 5.2f * V, 1.6f * V))
        val cuerpo = Path().apply {
            moveTo(x - 9.6f * V, yb)
            cubicTo(x - 6f * V, yb - 5.4f * V, x + 6f * V, yb - 5.4f * V, x + 9.6f * V, yb)
            cubicTo(x + 6.6f * V, yb + 4.6f * V, x - 6.6f * V, yb + 4.6f * V, x - 9.6f * V, yb)
            close()
        }
        val gollete = Path().apply {
            moveTo(x - 2.4f * V, yb - 3.6f * V); lineTo(x - 2f * V, yb - 9f * V); lineTo(x - 3.6f * V, yb - 11f * V)
            lineTo(x + 3.6f * V, yb - 11f * V); lineTo(x + 2f * V, yb - 9f * V); lineTo(x + 2.4f * V, yb - 3.6f * V); close()
        }
        val piquera = Path().apply {
            moveTo(x - 6.4f * V, yb - 2.6f * V); lineTo(punta.x + 1.2f * V, punta.y - 1.2f * V)
            quadraticTo(punta.x - 1.4f * V, punta.y, punta.x + 1.2f * V, punta.y + 1.3f * V)
            lineTo(x - 8.4f * V, yb + 0.8f * V); close()
        }
        val sol = 0.85f
        // El asa de cinta, detrás: del labio del gollete a la espalda de la cazoleta.
        val asa = Path().apply { moveTo(x + 2.6f * V, yb - 9.6f * V); cubicTo(x + 9f * V, yb - 11f * V, x + 11.4f * V, yb - 5f * V, x + 7.6f * V, yb - 1.6f * V) }
        drawPath(asa, p.c(melado, Offset(x + 9f * V, yb - 6f * V), 0.6f, 0.7f), style = Stroke(2f * V))
        drawPath(piquera, p.c(melado, Offset(x - 16f * V, yb - 3f * V), sol, 1f))
        drawPath(cuerpo, p.c(melado, Offset(x, yb), sol, 0.9f))
        drawPath(gollete, p.c(melado, Offset(x, yb - 7f * V), sol, 0.8f))
        drawOval(p.c(TINTA, Offset(x, yb - 11f * V)), Offset(x - 2.8f * V, yb - 11.7f * V), Size(5.6f * V, 1.5f * V))
        // Los chorreones de manganeso del vidriado, del gollete a la panza, y la panza más honda abajo.
        val chorros = Path().apply {
            moveTo(x - 1f * V, yb - 8f * V); quadraticTo(x - 1.6f * V, yb - 3f * V, x - 2.6f * V, yb + 1.6f * V)
            moveTo(x + 1.4f * V, yb - 8f * V); quadraticTo(x + 2.2f * V, yb - 2f * V, x + 4.4f * V, yb + 1f * V)
            moveTo(x - 5f * V, yb - 2.6f * V); quadraticTo(x - 5.6f * V, yb, x - 5f * V, yb + 2f * V)
        }
        drawPath(chorros, p.c(PaletaAndalus.MANGANESO, Offset(x, yb)).porAndalus(0.65f), style = Stroke(0.9f * V))
        drawPath(TrazoAndalus.borde(cuerpo, 0f, -1.6f * V), p.sombra(0.3f))
        // El volumen del vidriado: la media luna de sombra del lado contrario a la luz y un brillo chico, de loza.
        drawPath(TrazoAndalus.borde(cuerpo, -lado * 3f * V, 0f), p.sombra(0.26f))
        drawPath(TrazoAndalus.borde(gollete, -lado * 1.4f * V, 0f), p.sombra(0.26f))
        if (!l.oscuro) {
            drawOval(Color.White.copy(alpha = 0.6f), Offset(x - 5.6f * V, yb - 3.6f * V), Size(2.8f * V, 1f * V))
            drawLine(Color.White.copy(alpha = 0.4f), Offset(x - 1.4f * V, yb - 9.6f * V), Offset(x - 1.2f * V, yb - 5f * V), 0.5f * V)
            drawLine(Color.White.copy(alpha = 0.35f), Offset(x - 9f * V, yb - 2.8f * V), Offset(punta.x + 3f * V, punta.y - 1f * V), 0.5f * V)
            drawCircle(p.c(TINTA, punta), 0.9f * V, Offset(punta.x + 0.3f * V, punta.y - 0.4f * V))
        } else {
            // De noche, la llama alumbra la piquera y el lado izquierdo de la cazoleta desde muy cerca.
            drawPath(TrazoAndalus.borde(piquera, 0f, 1.1f * V), LuzLibretaAndalus.LLAMA_VIVA.copy(alpha = 0.6f))
            drawPath(TrazoAndalus.borde(cuerpo, 2.6f * V, 0.8f * V), LuzLibretaAndalus.LLAMA_VIVA.copy(alpha = 0.45f))
            drawPath(TrazoAndalus.borde(gollete, 1.2f * V, 0f), LuzLibretaAndalus.LLAMA_VIVA.copy(alpha = 0.35f))
            llamaCandilAndalus(Offset(punta.x + 0.3f * U, punta.y - 0.8f * U), 7f * U)
        }
    }

    /** El vidriado melado del candil (más hondo que el del Ideario: es barro, no bronce) y el barro de su platillo. */
    private val MELADO_CANDIL = Color(0xFFA86C28)
    private val BARRO_PLATO = Color(0xFFBF8F66)

    /**
     * El tintero de loza blanca pintada en verde y manganeso (la loza de la Córdoba del califato): el cuerpo bajo, la banda del
     * hombro y la boca con la tinta; dos cálamos de caña, uno más alto, apoyados en el borde.
     */
    private fun DrawScope.tintero(s: SitioLibretaAndalus, l: LuzLibretaAndalus) {
        val U = s.U
        val p = PincelAndalus(l)
        val x = s.tintero.x; val y = s.tintero.y
        val caña = PaletaAndalus.PINO
        drawOval(p.sombra(0.32f), Offset(x - 7f * U, y - 1.6f * U), Size(19f * U, 3.4f * U))
        // Los cálamos, detrás: la caña con sus nudos y el corte en bisel arriba.
        for ((k, a) in floatArrayOf(-26f, -14f).withIndex()) {
            val largo = (if (k == 0) 30f else 25f) * U
            val r = Math.toRadians((a - 90).toDouble())
            val pie = Offset(x + (k * 2f - 1f) * 1.6f * U, y - 12f * U)
            val fin = Offset(pie.x + largo * kotlin.math.cos(r).toFloat(), pie.y + largo * kotlin.math.sin(r).toFloat())
            drawLine(p.c(caña, fin, sol = 0.9f), pie, fin, 1.5f * U)
            drawLine(p.filo(0.4f, fin), pie + Offset(-0.5f * U, 0f), fin + Offset(-0.5f * U, 0f), 0.4f * U)
            val nudo = pie + (fin - pie) * 0.55f
            drawLine(p.sombra(0.4f), nudo - Offset(1f * U, 0.2f * U), nudo + Offset(1f * U, 0.2f * U), 0.5f * U)
        }
        val cuerpo = TrazoAndalus.perfil(x, y - 14.5f * U, U, floatArrayOf(3.6f, 0f, 4.2f, 1.4f, 7.4f, 5.2f, 7.8f, 10f, 6.2f, 14.5f))
        drawPath(cuerpo, p.claro(PaletaAndalus.LOZA, Offset(x, y - 8f * U), 0.85f, 0.9f))
        // La banda del hombro: el contorno de manganeso con el relleno verde, y unas hojitas abajo (geométricas, inventadas).
        val banda = Rect(x - 7.6f * U, y - 10.6f * U, x + 7.6f * U, y - 7.4f * U)
        clipPath(cuerpo) {
            drawRect(p.c(PaletaAndalus.VERDE, banda.center), banda.topLeft, banda.size)
            drawRect(p.c(PaletaAndalus.MANGANESO, banda.center), Offset(banda.left, banda.top), Size(banda.width, 0.6f * U))
            drawRect(p.c(PaletaAndalus.MANGANESO, banda.center), Offset(banda.left, banda.bottom - 0.6f * U), Size(banda.width, 0.6f * U))
            for (j in -2..2) {
                val cx = x + j * 3f * U
                drawCircle(p.c(PaletaAndalus.MANGANESO, banda.center), 0.6f * U, Offset(cx, y - 4.8f * U))
            }
            val lado = p.hacia(x)
            drawPath(TrazoAndalus.borde(cuerpo, -lado * 3f * U, 0f), p.sombra(0.3f))
            if (!l.oscuro) drawRect(Color.White.copy(alpha = 0.45f), Offset(x - 5.4f * U, y - 13f * U), Size(1.4f * U, 7f * U))
            else drawPath(TrazoAndalus.borde(cuerpo, 2f * U, 0f), p.filo(0.7f, Offset(x - 6f * U, y - 8f * U)))
        }
        drawOval(p.c(PaletaAndalus.LOZA, Offset(x, y - 14f * U), 0.95f, 0.5f), Offset(x - 3.8f * U, y - 15.4f * U), Size(7.6f * U, 2.4f * U))
        drawOval(p.c(TINTA, Offset(x, y - 14f * U)), Offset(x - 2.6f * U, y - 15f * U), Size(5.2f * U, 1.5f * U))
    }
}
