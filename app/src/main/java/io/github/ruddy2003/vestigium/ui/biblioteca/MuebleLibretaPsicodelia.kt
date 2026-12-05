package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import io.github.ruddy2003.vestigium.ui.Cara
import io.github.ruddy2003.vestigium.ui.EstadoTema
import io.github.ruddy2003.vestigium.ui.TrazosCiudad
import io.github.ruddy2003.vestigium.ui.TrazosTinta
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

// =====================================================================
//  Psicodelia: la libreta de momentos (las ediciones del periódico del barrio, de pie contra la pared del cuarto de David)
// =====================================================================

/**
 * La paleta de la libreta de Psicodelia: la del cuarto de David del Ideario (el yeso verde salvia con su friso crema y la
 * moldura, el verde esmalte de la lámpara de brazo, el cromo), la de la biblioteca (la tabla de pino y el ladrillo), el papel de
 * periódico (más amarillo cuanto más viejo) con su tinta, la radio de dos tonos y el bramante. Son los colores de la ciudad (la
 * cara de foto); la tinta los imprime con sus tintas planas ([PintorLibretaPsicodelia.tintaDe]).
 */
internal object PaletaLibretaPsicodelia {
    val PARED = Color(0xFFA2A68C)
    val FRISO = Color(0xFFD9CDB6)
    val MOLDURA = Color(0xFFE3D7BE)
    val PINO = Color(0xFFB58C5E)
    val LADRILLO = TrazosCiudad.COCHE
    val JUNTA = Color(0xFFB4A88F)
    val PRENSA = Color(0xFFE8DEC8)
    val VIEJA = Color(0xFFD3BF95)
    val TINTA = Color(0xFF2A2119)
    val ESMALTE = Color(0xFF3D5838)
    val CROMO = Color(0xFFC4BFB2)
    val RADIO = Color(0xFF7E958E)
    val MARFIL = Color(0xFFDDD0B4)
    val HUECO = Color(0xFF3A2A20)
    val BRAMANTE = Color(0xFFB59A6A)
    val PINZA = Color(0xFF2E2A27)
    val ROJO = TrazosCiudad.COCHE
    val AZUL = Color(0xFF4C5A86)
    val COLA = Color(0xFFC38E45)
    val NARANJA = TrazosCiudad.ETIQUETA

    /** La penumbra del cuarto de noche: café del lado de la lámpara y azul frío del lado de la ventana (la niebla). */
    val NOCHE = TrazosCiudad.PARED_NOCHE
    val NOCHE_FRIA = Color(0xFF181E38)
    /** El plástico de la radio de noche, con el frío de la ventana encima: azul (de día, verde agua). */
    val RADIO_NOCHE = Color(0xFF5A7DB0)
    /** El filo frío de la niebla que entra por la ventana de la derecha (fuera del cuadro). */
    val NIEBLA = Color(0xFF8C9AB8)
    val LAMPARA = TrazosCiudad.LAMPARA
    val LAMPARA_LUZ = TrazosCiudad.LAMPARA_LUZ
}

/** Los materiales del rincón: cada uno tiene su color de la ciudad y su tinta en el cartel. */
internal enum class MatLibretaPsi { PARED, FRISO, MOLDURA, PINO, LADRILLO, JUNTA, PRENSA, VIEJA, TINTA, ESMALTE, CROMO, RADIO, MARFIL, HUECO, BRAMANTE, PINZA, ROJO, AZUL, COLA, NARANJA }

/** Una mezcla lineal rápida (en sRGB), para los bucles: `lerp` de Compose pasa por Oklab y es lenta. */
internal fun mezclaPsi(a: Color, b: Color, t: Float): Color {
    val x = t.coerceIn(0f, 1f)
    return Color(a.red + (b.red - a.red) * x, a.green + (b.green - a.green) * x, a.blue + (b.blue - a.blue) * x, a.alpha + (b.alpha - a.alpha) * x)
}

/** La luminancia relativa (WCAG) de [c]. */
internal fun luminanciaPsi(c: Color): Float {
    fun ch(v: Float) = if (v <= 0.04045f) v / 12.92f else ((v + 0.055f) / 1.055f).toDouble().pow(2.4).toFloat()
    return 0.2126f * ch(c.red) + 0.7152f * ch(c.green) + 0.0722f * ch(c.blue)
}

/** El contraste (WCAG) entre [a] y [b]. */
internal fun contrastePsi(a: Color, b: Color): Float {
    val la = luminanciaPsi(a); val lb = luminanciaPsi(b)
    return (maxOf(la, lb) + 0.05f) / (minOf(la, lb) + 0.05f)
}

/**
 * Dónde está cada cosa, en píxeles, para un lienzo de [w] × [h] (el alto de siempre son 270 dp: [d] escala los dp con él). La
 * pared con su friso y su moldura; la tabla de pino (su fondo contra la pared, su borde y su canto); las pilas de ladrillo
 * debajo; el periódico (la cara de la edición de delante, dónde pisa la tabla y el grueso del fajo, que crece con [hojas]); el
 * clavo y la pinza; la lámpara de brazo (prensa, codo, cabeza, boca y adónde alumbra); la lata, el frasco, la radio y el
 * recorte; la mancha de sol de la tarde.
 */
internal class SitioLibretaPsicodelia(val w: Float, val h: Float, val U: Float, val hojas: Int) {
    val f = h / (270f * U)
    fun d(v: Float) = v * U * f

    val frisoY = d(14f)
    val molduraY = d(18.5f)
    val tablaY = d(193f)
    val tablaFrente = d(205f)
    val tablaPie = d(213f)
    val tablaX0 = w * 0.022f
    val tablaX1 = w * 0.978f
    val pilarIzq = Rect(w * 0.045f, tablaPie, w * 0.045f + d(40f), h + d(6f))
    val pilarDer = Rect(w * 0.955f - d(40f), tablaPie, w * 0.955f, h + d(6f))

    /** El grueso del fajo de ediciones, por el canto derecho (y arriba): de 3 a 14 dp. */
    val grueso = d(3f + min(hojas, 150) * 0.072f)
    val pw = min(w * 0.47f, d(182f))
    val ph = pw * 0.75f
    val pisa = d(200f)
    val plana = Rect(w * 0.5f - pw / 2f - grueso * 0.35f, pisa - ph, w * 0.5f + pw / 2f - grueso * 0.35f, pisa)
    /** Hacia dónde se corre el fondo del fajo (atrás y a la derecha, como se ve un poco desde la derecha y desde arriba). */
    val atras = Offset(grueso, -grueso * 0.32f)

    val clavo = Offset(plana.center.x + d(3f), plana.top - d(25f))
    val pinza = Rect(plana.center.x - d(19f), plana.top - d(5f), plana.center.x + d(19f), plana.top + d(9f))

    val prensa = Offset(maxOf(w * 0.1f, d(30f)), tablaY + d(1f))
    val codo = Offset(maxOf(w * 0.055f, d(18f)), d(64f))
    val cabeza = Offset(plana.left - d(8f), d(33f))
    val eje: Offset = run { val x = 0.56f; val y = 0.83f; val l = sqrt(x * x + y * y); Offset(x / l, y / l) }
    val boca = cabeza + eje * d(24f)
    val foco = Offset(plana.left + pw * 0.3f, plana.top + ph * 0.3f)

    val lata = Rect(plana.left - d(19f), pisa + d(2f) - d(36f), plana.left + d(8f), pisa + d(2f))
    val radio: Rect = run {
        val x0 = plana.right + grueso + d(16f)
        val x1 = minOf(w * 0.968f, x0 + d(80f))
        val alto = (x1 - x0) * 0.6f
        Rect(x0, tablaY + d(4f) - alto, x1, tablaY + d(4f))
    }
    /** El cajón de fruta con discos, debajo de la tabla a la derecha (el de la biblioteca). */
    val cajon = Rect(w * 0.6f, tablaPie + d(13f), pilarDer.left - d(5f), h + d(10f))
    val frasco = Rect(plana.right + d(1f), tablaFrente - d(21f), plana.right + d(17f), tablaFrente - d(2f))
    val recorte: Rect = run {
        val x0 = radio.left + d(6f)
        val x1 = radio.right - d(4f)
        Rect(x0, d(50f), x1, d(50f) + (x1 - x0) * 1.12f)
    }
}

/**
 * El pintor de la libreta: sabe la cara (la ciudad o la tinta), si es de noche, la intensidad (en su escalón) y de dónde viene
 * la luz. De día, la tarde por la izquierda (la ventana queda fuera del cuadro). De noche en la ciudad, la lámpara de brazo:
 * cuánto le llega a cada punto ([k]); del lado derecho, el frío de la niebla ([frio]). De noche en la tinta, las tres luces
 * líquidas en la pared, que encienden los cantos de su color ([canto]).
 */
internal class PintorLibretaPsicodelia(val s: SitioLibretaPsicodelia, val o: Boolean, cara: Cara, intensidad: Float) {
    val tinta = cara == Cara.INTENSA
    val ii = if (tinta) intensidad else 0f
    val med: TrazosTinta.Medidas = TrazosTinta.medidas(ii)

    val MAG = TrazosTinta.tinta(TrazosTinta.Tinta.MAGENTA, o, ii)
    val ULT = TrazosTinta.tinta(TrazosTinta.Tinta.ULTRAMAR, o, ii)
    val BER = TrazosTinta.tinta(TrazosTinta.Tinta.BERMELLON, o, ii)
    /** Las tintas sobre papel (las del periódico, que siempre es de papel crema). */
    val MAG_P = TrazosTinta.tinta(TrazosTinta.Tinta.MAGENTA, false, ii)
    val ULT_P = TrazosTinta.tinta(TrazosTinta.Tinta.ULTRAMAR, false, ii)
    val BER_P = TrazosTinta.tinta(TrazosTinta.Tinta.BERMELLON, false, ii)
    val CALIDA = mezclaPsi(MAG, BER, med.bermellon)
    val GRABAR = TrazosTinta.GRABAR
    val PAPEL_T = TrazosTinta.PAPEL
    val CREMA = TrazosTinta.CREMA
    val NEGRO = TrazosTinta.NEGRO

    // ---------------------------------------------------------------- los materiales

    fun ciudad(m: MatLibretaPsi): Color = with(PaletaLibretaPsicodelia) {
        when (m) {
            MatLibretaPsi.PARED -> PARED
            MatLibretaPsi.FRISO -> FRISO
            MatLibretaPsi.MOLDURA -> MOLDURA
            MatLibretaPsi.PINO -> PINO
            MatLibretaPsi.LADRILLO -> LADRILLO
            MatLibretaPsi.JUNTA -> JUNTA
            MatLibretaPsi.PRENSA -> PRENSA
            MatLibretaPsi.VIEJA -> VIEJA
            MatLibretaPsi.TINTA -> TINTA
            MatLibretaPsi.ESMALTE -> ESMALTE
            MatLibretaPsi.CROMO -> CROMO
            MatLibretaPsi.RADIO -> RADIO
            MatLibretaPsi.MARFIL -> MARFIL
            MatLibretaPsi.HUECO -> HUECO
            MatLibretaPsi.BRAMANTE -> BRAMANTE
            MatLibretaPsi.PINZA -> PINZA
            MatLibretaPsi.ROJO -> ROJO
            MatLibretaPsi.AZUL -> AZUL
            MatLibretaPsi.COLA -> COLA
            MatLibretaPsi.NARANJA -> NARANJA
        }
    }

    /** Qué tinta imprime cada material en el cartel: 0 papel, 1 grabado, 2 ultramar, 3 magenta, 4 cálida, 5 violeta. */
    fun tintaDe(m: MatLibretaPsi): Int = when (m) {
        MatLibretaPsi.LADRILLO -> 3
        MatLibretaPsi.TINTA, MatLibretaPsi.ESMALTE, MatLibretaPsi.HUECO, MatLibretaPsi.PINZA -> 1
        MatLibretaPsi.RADIO, MatLibretaPsi.AZUL -> 2
        MatLibretaPsi.BRAMANTE, MatLibretaPsi.ROJO, MatLibretaPsi.COLA, MatLibretaPsi.NARANJA -> 4
        else -> 0
    }

    private fun tintaColor(m: MatLibretaPsi): Color = when (tintaDe(m)) {
        0 -> if (o) CREMA else PAPEL_T
        1 -> if (o) mezclaPsi(NEGRO, ULT, 0.3f) else GRABAR
        2 -> ULT
        3 -> MAG
        4 -> CALIDA
        else -> TrazosTinta.sobreimpresion(MAG, ULT, o)
    }

    // ---------------------------------------------------------------- la luz de noche

    /** Las tres manchas de luz líquida (tinta oscura): centro en fracción del ancho y del alto, y su radio en fracción del alto. */
    val manchaM = Offset(s.w * 0.13f, s.h * 0.25f)
    val manchaU = Offset(s.w * 0.9f, s.h * 0.3f)
    val manchaB = Offset(s.w * 0.56f, s.h * 0.05f)

    private fun dist(a: Offset, b: Offset): Float { val dx = a.x - b.x; val dy = a.y - b.y; return sqrt(dx * dx + dy * dy) }

    private fun manchas(p: Offset): FloatArray {
        val e = 2.5f / ((1f + 0.35f * ii) * s.h)
        return floatArrayOf(1.15f * exp(-e * dist(p, manchaM)), 1.15f * exp(-e * dist(p, manchaU)), 1.15f * med.bermellon * exp(-e * 1.3f * dist(p, manchaB)))
    }

    /** Cuánta luz le llega a [p] de noche (0 de día): la lámpara en la ciudad, las manchas en la tinta. Debajo de la tabla, poca. */
    fun k(p: Offset): Float {
        if (!o) return 0f
        val bajo = p.y > s.tablaPie
        return if (!tinta) {
            val a = 1.15f * exp(-3.6f * dist(p, s.foco) / s.h)
            val b = 1.05f * exp(-4.6f * dist(p, s.boca) / s.h)
            (maxOf(a, b) * (if (bajo) 0.5f else 1f)).coerceIn(if (bajo) 0.07f else 0.04f, 1f)
        } else {
            val m = manchas(p)
            (maxOf(m[0], m[1], m[2]) * (if (bajo) 0.45f else 1f)).coerceIn(if (bajo) 0.16f else 0.03f, 1f)
        }
    }

    /** El frío de la niebla (ciudad de noche): crece hacia la derecha del cuadro. */
    fun frio(p: Offset): Float = if (!o || tinta) 0f else ((p.x / s.w - 0.55f) / 0.45f).coerceIn(0f, 1f)

    /** En la tinta oscura, el color de la mancha que más alumbra [p]: el que enciende sus cantos. */
    fun canto(p: Offset): Color {
        val m = manchas(p)
        val j = if (m[2] > m[0] && m[2] > m[1]) 2 else if (m[1] > m[0]) 1 else 0
        return when (j) { 0 -> MAG; 1 -> ULT; else -> BER }
    }

    /** ¿La luz le llega a [p] por la izquierda? De día, siempre; de noche, según dónde esté la lámpara o la mancha. */
    fun luzIzq(p: Offset): Boolean {
        if (!o) return true
        if (!tinta) return p.x > s.boca.x
        val m = manchas(p)
        val cx = if (m[2] > m[0] && m[2] > m[1]) manchaB.x else if (m[1] > m[0]) manchaU.x else manchaM.x
        return p.x > cx
    }

    /** El color propio de algo hundido en la noche del cuarto: café del lado de la lámpara, violeta frío del de la ventana. */
    fun hondo(c: Color, frio: Float = 0f): Color {
        val n = mezclaPsi(PaletaLibretaPsicodelia.NOCHE, PaletaLibretaPsicodelia.NOCHE_FRIA, frio)
        return Color(c.red * 0.14f + n.red * 0.8f, c.green * 0.14f + n.green * 0.8f, c.blue * 0.14f + n.blue * 0.8f, c.alpha)
    }

    /**
     * El color propio de una cosa en la penumbra (ciudad de noche): más honda pero con su color (el papel sigue crema, el
     * ladrillo rojo, la madera madera), y del lado de la ventana, más fría sin volverse gris. Debajo de la tabla, más honda.
     */
    fun hondoCosa(c: Color, frio: Float, bajo: Boolean): Color {
        val l = 0.3f * c.red + 0.59f * c.green + 0.11f * c.blue
        val m = if (bajo) 0.32f else 0.38f
        // El croma sube un poco para que lo oscuro no se apague en gris.
        val r = (l + (c.red - l) * 1.35f) * m * (1f - 0.08f * frio)
        val g = (l + (c.green - l) * 1.35f) * m * (1f - 0.02f * frio)
        val b = (l + (c.blue - l) * 1.35f) * m * (1f + 0.06f * frio) + 0.012f * frio
        return Color(r.coerceIn(0f, 1f), g.coerceIn(0f, 1f), b.coerceIn(0f, 1f), c.alpha)
    }

    /**
     * El color del material [m] en [p]. Ciudad clara: el suyo, un poco más claro arriba. Ciudad oscura: de su color hondo al suyo
     * según la lámpara, teñido de ella (la pared se hunde en la noche del cuarto; las cosas conservan su color). Cartel claro: su
     * tinta plana. Cartel oscuro: su tinta sobre el negro, más encendida cerca de las manchas. [luz], si no es negativa, manda en
     * vez de [k] (el periódico, que la lámpara mira de frente).
     */
    fun c(m: MatLibretaPsi, p: Offset, luz: Float = -1f): Color {
        val kk = if (luz >= 0f) luz else k(p)
        if (!tinta) {
            val base = if (o && m == MatLibretaPsi.RADIO) PaletaLibretaPsicodelia.RADIO_NOCHE else ciudad(m)
            if (!o) return mezclaPsi(base, TrazosCiudad.AL_SOL, (0.08f * (1f - p.y / s.h)).coerceIn(0f, 0.08f))
            // El periódico de delante ([luz] dada) se queda como estaba: la lámpara lo mira de frente.
            val fondo = when {
                luz >= 0f || m == MatLibretaPsi.PARED || m == MatLibretaPsi.FRISO || m == MatLibretaPsi.MOLDURA -> hondo(base, frio(p))
                else -> hondoCosa(base, frio(p), p.y > s.tablaPie)
            }
            return mezclaPsi(mezclaPsi(fondo, base, (1.05f * kk).coerceAtMost(0.93f)), PaletaLibretaPsicodelia.LAMPARA_LUZ, 0.18f * kk)
        }
        val t = tintaColor(m)
        if (!o) return t
        val q = kk.pow(1.3f)
        // El papel y lo claro se quedan un paso por debajo de la plana del periódico (lo más claro, con la cabecera).
        return if (tintaDe(m) == 0) mezclaPsi(mezclaPsi(NEGRO, CREMA, 0.16f), CREMA, (0.1f + 0.9f * q).coerceAtMost(if (luz >= 0f) 1f else 0.7f))
        else mezclaPsi(mezclaPsi(NEGRO, t, 0.12f), t, (0.05f + 0.9f * q).coerceAtMost(0.95f))
    }

    /** La sombra con color: café de día en la ciudad, la noche del cuarto, la tinta de grabar o el negro de terciopelo. */
    fun s(a: Float, frio: Float = 0f): Color {
        val x = a.coerceIn(0f, 1f)
        return when {
            !tinta && !o -> TrazosCiudad.SOMBRA.copy(alpha = x)
            !tinta -> mezclaPsi(PaletaLibretaPsicodelia.NOCHE, PaletaLibretaPsicodelia.NOCHE_FRIA, frio).copy(alpha = (x * 1.3f).coerceAtMost(1f))
            !o -> GRABAR.copy(alpha = (x * 0.85f).coerceAtMost(1f))
            else -> NEGRO.copy(alpha = (x * 1.4f).coerceAtMost(1f))
        }
    }

    /** La luz en lo que la mira: crema de la tarde, la de la lámpara o la de la mancha más cercana de noche, el papel en el cartel. */
    fun b(a: Float, p: Offset): Color {
        val x = a.coerceIn(0f, 1f)
        return when {
            !tinta && !o -> TrazosCiudad.AL_SOL.copy(alpha = x)
            !tinta -> PaletaLibretaPsicodelia.LAMPARA.copy(alpha = (x * 1.1f * k(p)).coerceAtMost(1f))
            !o -> PAPEL_T.copy(alpha = (x * 1.6f).coerceAtMost(1f))
            else -> canto(p).copy(alpha = (x * 1.6f * k(p)).coerceAtMost(1f))
        }
    }

    /** El filo frío de la niebla en lo que mira a la derecha (ciudad de noche). */
    fun filoFrio(p: Offset, a: Float): Color = PaletaLibretaPsicodelia.NIEBLA.copy(alpha = (a * frio(p) * (1f - 0.7f * k(p))).coerceIn(0f, 1f))

    /** La línea de dibujo del cartel: la tinta de grabar sobre papel; sobre negro, el crema apagado (más cerca de las manchas). */
    fun linea(p: Offset): Color = if (!o) GRABAR else CREMA.copy(alpha = (0.18f + 0.42f * k(p)).coerceAtMost(0.62f))
}

/**
 * La libreta de momentos de Psicodelia: **las ediciones del periódico del barrio**, dobladas a la mitad como se venden, de pie
 * sobre la tabla de pino y apoyadas en la pared del cuarto de David (el yeso verde salvia del Ideario, con su friso crema y la
 * moldura de colgar cuadros), sujetas arriba por una pinza negra de presión colgada de un clavo. La cabecera es el nombre de la
 * libreta en tinta de tintero partido; la línea de la fecha, entre dos rayas, lleva la cuenta. El fajo engorda con las ediciones
 * (su canto, a la derecha, hecho de los bordes de las hojas de antes, más amarillas y desparejas, con un pliego que se sale por
 * atrás), y debajo de la tabla, entre las pilas de
 * ladrillo de la biblioteca, las ediciones viejas apiladas y atadas con bramante (más pilas cuantas más hojas). En la tabla, la
 * lámpara de brazo verde del Ideario prensada al canto, que cruza por arriba; la lata con pinceles y las tijeras; el frasco de
 * cola; la radio portátil (la del dial del buscador). En la pared, un recorte clavado.
 *
 * La luz: de día, la tarde por la izquierda, con la mancha de sol de la ventana en la pared; de noche en la ciudad, la lámpara
 * encendida (su charco en la pared, el tablero, el periódico y el flanco de la lata; a la derecha, el frío de la niebla, que
 * echa las sombras a la izquierda; cada cosa conserva su color, más honda); en el cartel, las tintas
 * planas sobre papel, y de noche el terciopelo negro con las luces líquidas en la pared.
 *
 * Cerrada, no cambia mientras no cambien el tamaño, el modo, la cara, el escalón de la intensidad, las hojas, el nombre o la
 * cuenta: el rincón con el fajo (sin la edición de delante) se pinta una vez en una imagen por modo; la edición de delante, en
 * otra chica; la pinza, en otra. Cada dibujo pega las tres. Al abrirse, la edición de delante se inclina hacia quien mira,
 * girando sobre su doblez.
 */
internal object MuebleLibretaPsicodelia {
    private val claves = arrayOf("", "")
    private val rincones = arrayOfNulls<ImageBitmap>(2)
    private val planas = arrayOfNulls<ImageBitmap>(2)
    private val pinzas = arrayOfNulls<ImageBitmap>(2)
    private val origenPlana = arrayOfNulls<IntOffset>(2)
    private val origenPinza = arrayOfNulls<IntOffset>(2)

    private fun DrawScope.imagen(o: IntOffset, tam: IntSize, bloque: DrawScope.() -> Unit): ImageBitmap {
        val img = ImageBitmap(tam.width.coerceAtLeast(1), tam.height.coerceAtLeast(1))
        CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(img), Size(img.width.toFloat(), img.height.toFloat())) {
            translate(-o.x.toFloat(), -o.y.toFloat()) { bloque() }
        }
        return img
    }

    fun DrawScope.libreta(e: EstadoLibreta, medidor: TextMeasurer, oscuro: Boolean) {
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val cara = EstadoTema.cara
        val esc = if (cara == Cara.INTENSA) EstadoTema.escalon(EstadoTema.intensidad) else 0f
        val i = if (oscuro) 1 else 0
        val s = SitioLibretaPsicodelia(w, h, density, e.hojas)
        clipRect(0f, 0f, w, h) {
            val clave = "${w.toInt()}:${h.toInt()}:$density:$fontScale:${e.hojas}:${e.nombre}:${e.cuenta}:$cara:$esc"
            if (rincones[i] == null || claves[i] != clave) {
                val p = PintorLibretaPsicodelia(s, oscuro, cara, esc)
                rincones[i] = imagen(IntOffset.Zero, IntSize(ceil(w).toInt(), ceil(h).toInt())) {
                    with(RinconLibretaPsicodelia) { rincon(s, p) }
                    with(PeriodicoLibretaPsicodelia) { fajo(s, p, e) }
                    with(RinconLibretaPsicodelia) { delante(s, p) }
                    with(RinconLibretaPsicodelia) { acabado(s, p) }
                }
                val op = IntOffset(floor(s.plana.left - s.d(2f)).toInt(), floor(s.plana.top - s.d(2f)).toInt())
                val tp = IntSize(ceil(s.plana.width + s.d(4f)).toInt(), ceil(s.plana.height + s.d(4f)).toInt())
                planas[i] = imagen(op, tp) { with(PeriodicoLibretaPsicodelia) { plana(s, p, e, medidor) } }
                val oz = IntOffset(floor(s.pinza.left - s.d(6f)).toInt(), floor(s.clavo.y - s.d(6f)).toInt())
                val tz = IntSize(ceil(s.pinza.width + s.d(14f)).toInt(), ceil(s.pinza.bottom - s.clavo.y + s.d(12f)).toInt())
                pinzas[i] = imagen(oz, tz) { with(PeriodicoLibretaPsicodelia) { pinza(s, p) } }
                origenPlana[i] = op; origenPinza[i] = oz; claves[i] = clave
            }
            drawImage(rincones[i]!!)
            val a = e.abierto.coerceIn(0f, 1f)
            with(PeriodicoLibretaPsicodelia) { delantera(planas[i]!!, origenPlana[i]!!, s, a, oscuro) }
            drawImage(pinzas[i]!!, topLeft = Offset(origenPinza[i]!!.x.toFloat(), origenPinza[i]!!.y.toFloat()))
        }
    }
}
