package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.LUZ_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.SOMBRA_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.granoMueble
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.sqrt

/**
 * La paleta del rincón de la libreta de la Ruta de la Seda: la del cuarto del Ideario (el adobe enlucido con barro, el ladrillo
 * cocido, el álamo, el almagre del friso, las sedas, el bronce, la llama y la noche azul honda con pardo) y, de la biblioteca,
 * la arcilla de la lámpara, el fieltro y la luna de la reja.
 */
internal object TintaLibretaSeda {
    /** El enlucido de barro del muro, su sombra, el ladrillo cocido que asoma y la paja. */
    val ADOBE = Color(0xFFC9A478)
    val ADOBE_OSC = Color(0xFF94714E)
    val LADRILLO = Color(0xFFAE6E48)
    val PAJA = Color(0xFFE2CC98)
    /** El almagre del friso (el del Ideario). */
    val ALMAGRE = mezcla(Color(0xFFA8261C), ADOBE_OSC, 0.4f)
    /** El álamo seco del arcón, del atril y de la viga: su luz y su sombra. */
    val ALAMO = Color(0xFFB39470)
    val ALAMO_LUZ = Color(0xFFDCC59C)
    val ALAMO_OSC = Color(0xFF6E5640)
    /** La seda carmesí de las tablas del libro y el oro de sus medallones; el añil del fieltro; el azafrán y el verde. */
    val CARMESI = Color(0xFFA8283A)
    val ORO = Color(0xFFD6AE52)
    val ANIL = Color(0xFF34477A)
    val AZAFRAN = Color(0xFFD99A30)
    val VERDE = Color(0xFF5C8550)
    /** El papel de los pliegues y de los rótulos, la tinta y el bermellón de los sellos. */
    val PAPEL = Color(0xFFF3EAD2)
    val TINTA = Color(0xFF1F1B3A)
    val BERMELLON = Color(0xFFB0372A)
    /** El bronce de los herrajes, la arcilla de la lámpara y de la bula, el vidriado turquesa del cuenco y el hollín. */
    val BRONCE = Color(0xFFB4863C)
    val ARCILLA = Color(0xFFB27450)
    val TURQUESA = Color(0xFF1A8C8C)
    val HOLLIN = Color(0xFF2E2622)
    /** La tierra apisonada del suelo. */
    val TIERRA = mezcla(ADOBE_OSC, ADOBE, 0.35f)
    /** Las luces: la llama de la lámpara, la luna, el sol y la noche del caravasar (azul hondo con pardo). */
    val LLAMA = Color(0xFFFFC56E)
    val LUNA = Color(0xFFBFD0F2)
    val SOL = Color(0xFFFFF0C8)
    val NOCHE = Color(0xFF17161F)
}

/**
 * Dónde va cada cosa del rincón, en píxeles, para un lienzo de [w] por [h] y un libro de [hojas] pliegues. Todo se mide en [U]
 * (un dp, ajustado al alto: el alto de la libreta es fijo y el ancho cambia con el teléfono). La hondura va hacia arriba a la
 * derecha: lo que está [d] dp más atrás se dibuja [d]·0.55 más a la derecha y [d]·0.5 más arriba ([atras]).
 */
internal class SitioLibretaSeda(val w: Float, val h: Float, u: Float, val hojas: Int) {
    val U = u * (h / (MuebleLibretaSeda.ALTO.value * u)).coerceIn(0.5f, 2f)
    /** El ancho del lienzo, en dp del alto. */
    val anchoDp = w / U

    fun atras(p: Offset, d: Float) = Offset(p.x + 0.55f * d * U, p.y - 0.5f * d * U)

    // ---------------------------------------------------------------- el muro

    /** La viga de álamo que cruza arriba y el friso de almagre debajo. */
    val viga = 12f * U
    val friso0 = 16f * U
    val friso1 = 30f * U
    /** Donde el muro se encuentra con el suelo (detrás del arcón). */
    val suelo = 231f * U

    // ---------------------------------------------------------------- el arcón

    val arconIzq = (anchoDp * 0.1f).coerceIn(24f, 44f) * U
    val arconDer = w - (anchoDp * 0.085f).coerceIn(22f, 38f) * U
    /** La tapa: su borde de atrás (contra el muro), el de delante y el canto; el frente; los pies. */
    val tapaAtras = 166f * U
    val tapaDelante = 181f * U
    val tapaCanto = 186f * U
    val frente1 = 233f * U
    val pies = 246f * U
    /** La hondura de la tapa, en dp (de delante a atrás). */
    val hondoTapa = 30f

    /** La altura de la tapa del arcón (con el fieltro encima, [sobre] dp) a [d] dp de su borde de delante. */
    fun enTapa(d: Float, sobre: Float = 0f) = tapaDelante - (0.5f * d + sobre) * U

    /** La cara de arriba de la tapa del arcón, que se va hacia atrás (con su vuelo de 2 dp a la derecha). */
    fun caraTapa(): Path {
        val dx = 0.55f * hondoTapa * U
        return poliLibretaSeda(arconIzq, tapaDelante, arconDer + 2f * U, tapaDelante, arconDer + dx + 2f * U, tapaAtras, arconIzq + dx, tapaAtras)
    }

    // ---------------------------------------------------------------- el libro y su atril

    /** El ancho de la tapa del libro abajo, su borde izquierdo y lo que se angosta arriba a cada lado (el escorzo). */
    val anchoLibro = (anchoDp * 0.3f).coerceIn(96f, 122f) * U
    val bx = ((anchoDp * 0.27f).coerceIn(72f, 120f) * U)
    val escorzo = 3.5f * U
    /** La cabeza y el pie de la tapa (el pie, escondido detrás del listón del atril). */
    val cabeza = 35f * U
    val pieLibro = 175f * U
    /** La hondura a la que está la tapa del libro (desde el borde de delante del arcón). */
    val hondoLibro = 9f
    /** Cuánto se ha llenado (0 con un pliegue, 1 con 240 o más) y el grueso del bloque de pliegues, en px. */
    val lleno = sqrt((hojas.coerceIn(1, 240) - 1) / 239f)
    val grueso = (if (hojas <= 0) 2f else 3.5f + 16.5f * lleno) * U
    /** Las cuatro esquinas de la tapa del libro (arriba a la izquierda, arriba a la derecha, abajo a la derecha, abajo a la izquierda). */
    val tl = Offset(bx + escorzo, cabeza)
    val tr = Offset(bx + anchoLibro - escorzo, cabeza)
    val br = Offset(bx + anchoLibro, pieLibro)
    val bl = Offset(bx, pieLibro)
    /** El listón del atril, delante del pie del libro: su cara de delante. */
    val liston = Rect(bx - 9f * U, 169f * U, bx + anchoLibro + 8f * U, 176.5f * U)
    /** La tabla del atril, detrás del libro: asoma a la izquierda. */
    val tablaAtril = Rect(bx - 8f * U, 74f * U, bx + 4f * U, 170f * U)
    /** El rótulo de papel con el nombre (en dos renglones) y la tira con la cuenta (también en dos). */
    val rotulo = Rect(bx + anchoLibro * 0.12f, 50f * U, bx + anchoLibro * 0.88f, 98f * U)
    val tira = Rect(bx + anchoLibro * 0.17f, 104f * U, bx + anchoLibro * 0.83f, 129f * U)
    /** El cordón que ciñe el libro, abajo, y su botón de hueso en el canto. */
    val cordon = 146f * U
    /** Cuántas cintas de registro cuelgan del pie (más con más pliegues). */
    val cintas = if (hojas <= 0) 0 else (1 + (lleno * 4.2f).toInt()).coerceIn(1, 5)

    /** El fieltro añil doblado en la tapa del arcón, bajo el atril. */
    val fieltroIzq = bx - 20f * U
    val fieltroDer = bx + anchoLibro + 34f * U

    // ---------------------------------------------------------------- lo de encima del arcón

    /** El cuenco de tinta con el cálamo, a la izquierda del atril; el sello de piedra con su cordón, a la derecha. */
    val cuenco = Offset((bx - 34f * U).coerceAtLeast(arconIzq + 18f * U), enTapa(13f))
    val sello = Offset(minOf(atras(br, grueso / U).x + 24f * U, arconDer - 30f * U), enTapa(10f))

    // ---------------------------------------------------------------- el nicho de la lámpara

    /** El nicho de arco apuntado, en el muro a la derecha, y la llama de su lámpara. */
    val nicho = Rect(w - 49f * U, 60f * U, w - 13f * U, 112f * U)
    val flecha = 16f * U
    val llama = Offset(nicho.center.x - 4f * U, nicho.bottom - 13.5f * U)

    /** La clavija de álamo de la que cuelgan las madejas de seda, a la izquierda, bajo el friso. */
    val clavija = Offset((anchoDp * 0.06f).coerceIn(14f, 26f) * U, 37f * U)
    /** El legajo de pliegos en blanco, atado, en la tapa del arcón a la derecha del sello: su borde izquierdo y su ancho. */
    val legajoIzq = sello.x + 20f * U
    val legajoAncho = (arconDer - 14f * U - legajoIzq).coerceIn(0f, 46f * U)

    /** El cojín de fieltro donde se sienta a escribir, al pie a la izquierda, cortado por el borde. */
    val cojin = Rect(-16f * U, 212f * U, (anchoDp * 0.15f).coerceIn(46f, 62f) * U, 252f * U)
}

/**
 * La luz del rincón. De día, el sol que entra por la reja de palos de la ventana de la izquierda (fuera del cuadro; la de la
 * biblioteca) deja en el muro su mancha con la sombra de los palos y del travesaño, y la mancha se corre y se quiebra en cada
 * plano que está delante del muro (el libro, el arcón, el fieltro); lo demás, con la luz de fondo, más hondo abajo a la derecha.
 * De noche, la lámpara de barro del nicho (el charco cálido a la derecha) y, del otro lado, la luna por la misma reja: en el muro
 * y en el atril, su mancha con los palos; en el arcón, sin palos, como superficie ([lunaArcon]), con dos bordes diagonales
 * blandos; lo demás, en el azul hondo con pardo del Ideario.
 */
internal class LuzLibretaSeda(val s: SitioLibretaSeda, val oscuro: Boolean) {
    private val U = s.U

    /** La lumbre de la lámpara que le llega a [p] (1 junto a la llama); de día, nada. */
    fun k(p: Offset): Float {
        if (!oscuro) return 0f
        val dx = (p.x - s.llama.x) / U; val dy = (p.y - s.llama.y) / U
        val d = sqrt(dx * dx + dy * dy * (if (dy > 0f) 0.7f else 1.2f))
        return (1.6f * exp(-d / 80f)).coerceIn(0.03f, 1f)
    }

    /** El frío de la luna que le llega a [p], más a la izquierda (la reja); de día, nada. */
    fun frio(p: Offset): Float {
        if (!oscuro) return 0f
        val dx = p.x / U + 20f; val dy = (p.y / U - 90f) * 0.6f
        return (exp(-sqrt(dx * dx + dy * dy) / 150f)).coerceIn(0f, 1f)
    }

    /** La luz de fondo de día: más clara arriba a la izquierda, más honda abajo a la derecha. */
    fun amb(p: Offset): Float {
        if (oscuro) return 0f
        val dx = p.x / (420f * U); val dy = p.y / (420f * U) * 0.8f
        return exp(-1.2f * sqrt(dx * dx + dy * dy))
    }

    /** El color propio de algo, hundido en la noche: oscuro, de su mismo tono (no gris), con el aire azul y pardo. */
    fun hondo(c: Color) = Color(c.red * 0.13f + TintaLibretaSeda.NOCHE.red * 0.8f, c.green * 0.13f + TintaLibretaSeda.NOCHE.green * 0.8f,
        c.blue * 0.13f + TintaLibretaSeda.NOCHE.blue * 0.8f, c.alpha)

    /**
     * El color [c] de lo que está en [p]. De día, el suyo, un poco más hondo lejos de la luz de fondo. De noche, de su color hondo
     * al suyo según la lámpara, con algo de llama cerca y algo de luna a la izquierda. [cuerpo]: lo que tiene volumen y mira
     * hacia otro lado (se hunde un poco más).
     */
    fun t(c: Color, p: Offset, cuerpo: Float = 0f): Color {
        if (!oscuro) return mezcla(c, SOMBRA_MUEBLE, 0.04f + 0.16f * (1f - amb(p)) + 0.1f * cuerpo)
        val k = k(p) * (1f - 0.35f * cuerpo)
        val v = mezcla(hondo(c), c, (1.05f * k).coerceAtMost(0.92f))
        val f = frio(p) * (1f - k)
        return mezcla(mezcla(v, TintaLibretaSeda.LLAMA, 0.15f * k), mezcla(hondo(c), TintaLibretaSeda.LUNA, 0.34f), 0.42f * f)
    }

    /** La sombra con color: de día, violeta; de noche, la noche del cuarto. */
    fun sombra(a: Float): Color = if (oscuro) TintaLibretaSeda.NOCHE.copy(alpha = (a * 1.25f).coerceIn(0f, 1f)) else SOMBRA_MUEBLE.copy(alpha = a.coerceIn(0f, 1f))

    /** El filo de luz de lo que mira a la luz: de día, crema arriba a la izquierda; de noche, el de la llama según [p]. */
    fun filo(a: Float, p: Offset): Color =
        if (!oscuro) LUZ_MUEBLE.copy(alpha = a.coerceIn(0f, 1f)) else TintaLibretaSeda.LLAMA.copy(alpha = (a * 1.1f * k(p)).coerceIn(0f, 1f))

    /** El filo frío de la luna en lo que mira a la izquierda (de noche). */
    fun helado(a: Float, p: Offset): Color = TintaLibretaSeda.LUNA.copy(alpha = if (oscuro) (a * frio(p)).coerceIn(0f, 1f) else 0f)

    /** Un degradado a lo ancho con el color que da [col] en cada punto. */
    fun aLoAncho(x0: Float, x1: Float, y: Float, cuerpo: Float = 0f, col: Color): Brush {
        if (x1 - x0 < 2f) return SolidColor(t(col, Offset((x0 + x1) / 2, y), cuerpo))
        val n = if (oscuro) ((x1 - x0) / (20f * U)).toInt().coerceIn(3, 16) else 3
        return Brush.horizontalGradient(List(n) { i -> t(col, Offset(x0 + (x1 - x0) * i / (n - 1), y), cuerpo) }, x0, x1)
    }

    /** Lo mismo a lo alto. */
    fun aLoAlto(y0: Float, y1: Float, x: Float, cuerpo: Float = 0f, col: Color): Brush {
        if (y1 - y0 < 2f) return SolidColor(t(col, Offset(x, (y0 + y1) / 2), cuerpo))
        val n = if (oscuro) ((y1 - y0) / (20f * U)).toInt().coerceIn(3, 12) else 3
        return Brush.verticalGradient(List(n) { i -> t(col, Offset(x, y0 + (y1 - y0) * i / (n - 1)), cuerpo) }, y0, y1)
    }

    // ---------------------------------------------------------------- la mancha de la reja

    /**
     * La mancha que deja la reja de la izquierda en un plano que está [delante] dp delante del muro: un paralelogramo de lados
     * verticales y de arriba y abajo inclinados (como en la biblioteca), cruzado por la sombra de cuatro palos desiguales y de
     * un travesaño caído. Lo que está más delante recibe la luz que en el muro caería más abajo y a la derecha: la mancha se le
     * corre arriba y a la izquierda. Cada claro, en su cuadrilátero; [crece] agranda la mancha (su penumbra).
     */
    fun reja(delante: Float, crece: Float = 0f): Path {
        val dx = -0.78f * delante * U - crece; val dy = -0.5f * delante * U - crece * 0.6f
        val xa = -6f * U + dx; val xb = 150f * U + dx + 2f * crece
        val incl = if (oscuro) 0.3f else 0.36f
        val ya = (if (oscuro) 58f else 70f) * U + dy
        val alto = (if (oscuro) 150f else 140f) * U + 1.2f * crece
        fun arriba(x: Float) = ya + (x - xa) * incl
        val ancho = xb - xa
        val donde = floatArrayOf(0.14f, 0.29f, 0.6f, 0.78f)
        val n = 4
        val xs = FloatArray(n) { j -> xa + ancho * donde[j] }
        val ladeo = floatArrayOf(-0.03f, 0.025f, -0.02f, 0.03f)
        val gruesos = floatArrayOf(0.034f, 0.05f, 0.04f, 0.058f)
        val tc = 0.42f; val caida = alto * 0.12f; val gt = ancho * 0.04f
        fun cruce(x: Float) = arriba(x) + alto * tc + caida * (x - xa) / ancho
        val p = Path()
        for (j in 0..n) {
            val g0 = if (j == 0) 0f else gruesos[j - 1] * ancho / 2
            val g1 = if (j == n) 0f else gruesos[j] * ancho / 2
            val lT = if (j == 0) xa else xs[j - 1] + g0
            val lB = if (j == 0) xa else xs[j - 1] + ladeo[j - 1] * ancho + g0
            val rT = if (j == n) xb else xs[j] - g1
            val rB = if (j == n) xb else xs[j] + ladeo[j] * ancho - g1
            val lC = lT + (lB - lT) * tc; val rC = rT + (rB - rT) * tc
            p.moveTo(lT, arriba(lT)); p.lineTo(rT, arriba(rT)); p.lineTo(rC, cruce(rC) - gt / 2); p.lineTo(lC, cruce(lC) - gt / 2); p.close()
            p.moveTo(lC, cruce(lC) + gt / 2); p.lineTo(rC, cruce(rC) + gt / 2); p.lineTo(rB, arriba(rB) + alto); p.lineTo(lB, arriba(lB) + alto); p.close()
        }
        return p
    }

    /**
     * El color del [material] (el suyo, sin alumbrar) donde le da la reja, en [p]: de día, el sol (más claro y tibio); de noche,
     * la luna (más claro que lo hondo y frío, pero del mismo material: no un velo blanco). Cerca de la lámpara, lo que ya alumbra
     * ella manda.
     */
    fun alumbrado(material: Color, p: Offset): Color {
        if (!oscuro) return mezcla(mezcla(material, TintaLibretaSeda.SOL, 0.3f), Color.White, 0.04f)
        val luna = mezcla(Color(material.red * 0.38f, material.green * 0.46f, material.blue * 0.72f), TintaLibretaSeda.LUNA, 0.17f)
        return mezcla(luna, t(material, p), (1.6f * k(p)).coerceAtMost(1f))
    }

    /**
     * La luz de la reja en un plano [forma] que está [delante] dp delante del muro y es de [material] (su color sin alumbrar),
     * pintada como superficie: el mismo material alumbrado ([alumbrado], tomado en [p]), con su penumbra blanda alrededor.
     */
    fun DrawScope.rejaEn(forma: Path, delante: Float, material: Color, p: Offset, fuerza: Float = 1f) {
        val luz = alumbrado(material, p)
        val a = (if (oscuro) 0.88f else 0.8f) * fuerza
        clipPath(forma) {
            drawPath(reja(delante, 3f * U), luz.copy(alpha = a * 0.28f))
            drawPath(reja(delante, 1.2f * U), luz.copy(alpha = a * 0.4f))
            drawPath(reja(delante), luz.copy(alpha = a))
        }
    }

    // ---------------------------------------------------------------- la luna en el arcón

    /**
     * Cuánto le da en [p] la luna de la reja en el arcón, de noche (de 0 a 1; de día, nada): lo de abajo de la mancha del muro,
     * corrido hacia delante. Llega desde arriba a la izquierda; abajo la corta la misma diagonal del muro (el borde de abajo de la
     * mancha, que baja hacia la derecha) y a la derecha se apaga en otra diagonal, más empinada. Los dos bordes, blandos.
     */
    fun lunaArcon(p: Offset): Float {
        if (!oscuro) return 0f
        val x = p.x / U; val y = p.y / U
        val lado = ((LUNA_LADO - (x - LUNA_TALUD * (y - s.tapaCanto / U))) / LUNA_BLANDO).coerceIn(0f, 1f)
        val pie = ((LUNA_PIE + LUNA_PIE_TALUD * x - y + 3f) / 7f).coerceIn(0f, 1f)
        return lado * lado * (3f - 2f * lado) * pie * pie * (3f - 2f * pie)
    }

    /** El color del [material] donde le da de lleno la luna en el arcón: el mismo material, más claro y virado al frío (no un velo gris). */
    fun lunaMadera(material: Color): Color =
        mezcla(Color(material.red * 0.52f, material.green * 0.52f, material.blue * 0.65f), TintaLibretaSeda.LUNA, 0.17f)

    /**
     * La luna del arcón como degradado: [luz] con la fuerza [a] donde le da de lleno, que se apaga hacia la derecha en la diagonal
     * empinada de [lunaArcon] (el borde de abajo va aparte, con [pieLuna]).
     */
    fun ladoLuna(luz: Color, a: Float): Brush {
        val d = LUNA_BLANDO * U / (1f + LUNA_TALUD * LUNA_TALUD)
        val p0 = Offset((LUNA_LADO - LUNA_BLANDO) * U, s.tapaCanto)
        return Brush.linearGradient(0f to luz.copy(alpha = a), 0.25f to luz.copy(alpha = a * 0.84f), 0.5f to luz.copy(alpha = a * 0.5f),
            0.75f to luz.copy(alpha = a * 0.16f), 1f to luz.copy(alpha = 0f), start = p0, end = Offset(p0.x + d, p0.y - LUNA_TALUD * d))
    }

    /** La máscara del borde de abajo de la luna en el arcón (la diagonal del muro): opaca arriba, transparente abajo, blanda. */
    fun pieLuna(): Brush {
        val d = 7f * U / (1f + LUNA_PIE_TALUD * LUNA_PIE_TALUD)
        val q0 = Offset(60f * U, (LUNA_PIE + LUNA_PIE_TALUD * 60f + 3f) * U)
        return Brush.linearGradient(0f to Color.Black.copy(alpha = 0f), 0.25f to Color.Black.copy(alpha = 0.16f), 0.5f to Color.Black.copy(alpha = 0.5f),
            0.75f to Color.Black.copy(alpha = 0.84f), 1f to Color.Black, start = q0, end = Offset(q0.x + LUNA_PIE_TALUD * d, q0.y - d))
    }
}

/**
 * La luna de la reja en el arcón, en dp: dónde se apaga del todo a la derecha (a la altura del canto de la tapa), en cuánto y lo
 * que se corre esa diagonal hacia la derecha por cada dp que baja; y su borde de abajo, el de la mancha de la reja de noche en el
 * frente del arcón (34 dp delante del muro: 58 − 17 + 150 + 0.3 · 32.5), con la inclinación de la mancha del muro.
 */
private const val LUNA_LADO = 130f
private const val LUNA_BLANDO = 36f
private const val LUNA_TALUD = 0.45f
private const val LUNA_PIE = 200.75f
private const val LUNA_PIE_TALUD = 0.3f

/**
 * La libreta de momentos de la Ruta de la Seda: el libro plegado de momentos, en el rincón donde escribe Nanai-vandak, en el
 * mismo cuarto del caravasar que el Ideario (el muro de adobe enlucido con barro, el friso de almagre con medallones de perlas,
 * la viga de álamo) y con la luz de la biblioteca (la reja de la izquierda y la lámpara de barro). El libro es un acordeón:
 * una tira de papel plegada en zigzag entre dos tablas forradas de seda carmesí con medallones de perlas en oro; está de pie en
 * su atril de álamo, sobre un fieltro añil doblado en la tapa del arcón del mercader (tablas de álamo, cantoneras y aldaba de
 * bronce, la bula de arcilla sellada). En la tapa, el rótulo de papel con el nombre y la tira con la cuenta; en la cabeza y en
 * el canto, el zigzag de los pliegues, que engorda con las hojas; del pie cuelgan las cintas de registro; un cordón de seda lo
 * ciñe con su botón de hueso. En el arcón, el cuenco de tinta vidriado con el cálamo y el sello de piedra con su cordón; en el
 * muro, el nicho de la lámpara; al pie, el cojín. Al tocarla, la tapa gira sobre su canto izquierdo y deja ver el primer pliegue.
 *
 * Lo fijo (todo, con el libro cerrado) se pinta una vez por tamaño, modo y cuenta en una imagen guardada; al abrirse, la tapa y el
 * primer pliegue se dibujan encima en cada cuadro.
 */
internal object MuebleLibretaSeda {
    val ALTO: Dp = 252.dp

    private var clave = ""
    private var imagen: ImageBitmap? = null

    fun DrawScope.libreta(e: EstadoLibreta, medidor: TextMeasurer, oscuro: Boolean) {
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val s = SitioLibretaSeda(w, h, density, e.hojas)
        val l = LuzLibretaSeda(s, oscuro)
        clipRect(0f, 0f, w, h) {
            val k = "${w.toInt()}:${h.toInt()}:$oscuro:$density:$fontScale:${e.hojas}:${e.nombre}:${e.cuenta}"
            var img = imagen
            if (img == null || clave != k) {
                val nueva = ImageBitmap(ceil(w).toInt().coerceAtLeast(1), ceil(h).toInt().coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(nueva), Size(nueva.width.toFloat(), nueva.height.toFloat())) {
                    with(RinconLibretaSeda) { fondo(s, l) }
                    with(LibroLibretaSeda) { libro(e, s, l, medidor) }
                    with(RinconLibretaSeda) { delante(s, l) }
                    granoMueble(Rect(0f, 0f, w, h), oscuro, 0.7f)
                }
                imagen = nueva; clave = k; img = nueva
            }
            drawImage(img)
            val a = e.abierto.coerceIn(0f, 1f)
            if (a > 0.004f) with(LibroLibretaSeda) { abriendo(e, s, l, medidor, a) }
        }
    }
}
