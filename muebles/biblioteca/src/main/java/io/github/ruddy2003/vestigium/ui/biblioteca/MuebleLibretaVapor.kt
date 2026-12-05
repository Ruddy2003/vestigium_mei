package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.ruddy2003.vestigium.ui.muebles.LUZ_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.SOMBRA_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.granoMueble
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sqrt

// =====================================================================
//  Vapor victoriano: la libreta de momentos (el cuaderno de patentes en el pupitre de la caseta)
// =====================================================================

/**
 * La paleta de la libreta de Vapor: la de la caseta de los maquinistas del Ideario (el ladrillo tiznado y su mortero, el verde
 * ferrocarril de la tabla, la caoba barnizada, el latón, el cobre, el hierro, el yeso del calorifugado, las losas) y lo del
 * cuaderno: la tela verde y el becerro castaño de la media pasta, el papel y su canto salpicado, la cianotipia, el calco, el lápiz,
 * la cinta y la correa.
 */
internal object PaletaLibretaVapor {
    /** El ladrillo, el mortero y el hollín de la caseta. */
    val LADRILLO = Color(0xFF94503A)
    val MORTERO = Color(0xFFB4A587)
    val HOLLIN = Color(0xFF2E2B30)
    /** El verde ferrocarril de la tabla machihembrada. */
    val VERDE = Color(0xFF2F6046)
    /** La caoba barnizada del pupitre, su luz y su sombra. */
    val CAOBA = Color(0xFF6A3422)
    val CAOBA_LUZ = Color(0xFF9A5A34)
    val CAOBA_OSC = Color(0xFF3A1A10)
    /** El cuero de escribir del tablero: granate oscuro, y su luz. */
    val CUERO_PUPITRE = Color(0xFF4A2220)
    val CUERO_LUZ = Color(0xFF7A3E34)
    /** El latón, su luz y su sombra; el cobre del sifón. */
    val LATON = Color(0xFFC9A04A)
    val LATON_LUZ = Color(0xFFE8CC7E)
    val LATON_OSC = Color(0xFF8A6A24)
    val COBRE = Color(0xFFB0663A)
    /** El hierro, la hojalata, el yeso del calorifugado y la piedra de las losas. */
    val HIERRO = Color(0xFF3E3D44)
    val HOJALATA = Color(0xFFA2A49E)
    val YESO = Color(0xFFD6CCB4)
    val PIEDRA = Color(0xFFA49F8B)
    /** La chapa verde ennegrecida del farol. */
    val PINTURA = Color(0xFF2E3F38)
    /** El hueso de la esfera, la cartulina de la etiqueta y la tinta. */
    val HUESO = Color(0xFFE9E0C8)
    val CARTULINA = Color(0xFFE8DCB8)
    val TINTA = Color(0xFF231B14)
    /** El rojo de la señal y de la placa, la mostaza y el azul pizarra. */
    val ROJO = Color(0xFF9C3D24)
    val MOSTAZA = Color(0xFFB08A34)
    val PIZARRA = Color(0xFF3E4A5C)

    /** La tela verde de las tapas del cuaderno, su sombra y su luz. */
    val TELA = Color(0xFF2B5A43)
    val TELA_OSC = Color(0xFF1C3D2D)
    val TELA_LUZ = Color(0xFF4F8064)
    /** El becerro castaño del lomo y las puntas, su sombra y su luz. */
    val BECERRO = Color(0xFF9C6236)
    val BECERRO_OSC = Color(0xFF5C3318)
    val BECERRO_LUZ = Color(0xFFC48A55)
    /** El papel de las hojas, su canto y el rojo del salpicado. */
    val PAPEL = Color(0xFFEFE6CF)
    val CANTO = Color(0xFFDCCBA4)
    val SALPICADO = Color(0xFFA8362A)
    /** La cianotipia (azul de Prusia) y su trazo blanco; el papel de calco; el grafito del lápiz. */
    val CIANOTIPIA = Color(0xFF1F4C7A)
    val TRAZO = Color(0xFFDCE8F0)
    val CALCO = Color(0xFFE6E0CB)
    val LAPIZ = Color(0xFF55524F)
    /** La cinta de registro, el cuero de la correa, el vidrio prensado del tintero y la tinta dentro. */
    val CINTA = Color(0xFF8E2A22)
    val CORREA = Color(0xFF5E3519)
    val VIDRIO = Color(0xFF9DB4AE)
    val TINTA_FRASCO = Color(0xFF1A1D2A)

    /** Las luces: la llama del farol, su lente roja, el frío de la puerta del patio y la noche de la caseta (azul de hollín). */
    val LLAMA = Color(0xFFFFC56E)
    val ROJO_SENAL = Color(0xFFFF5A3E)
    val FRIO = Color(0xFFB9C8DE)
    val NOCHE = Color(0xFF14121B)
    val SOMBRA = SOMBRA_MUEBLE
    val LUZ = LUZ_MUEBLE
}

/**
 * Dónde va cada cosa del rincón de la libreta de Vapor, en píxeles, para un lienzo de [w] por [h] y un cuaderno de [hojas]
 * patentes. Todo se mide en [U] (un dp del alto de diseño), así el rincón no se deforma si cambia el ancho: el pupitre va al
 * medio y se angosta en un teléfono angosto; la tubería cruza arriba y baja por el borde derecho; el farol, en la tira de
 * arriba a la izquierda; el tintero, a la derecha; el manómetro cuelga de la tubería sobre el tintero.
 */
internal class SitioLibretaVapor(val w: Float, val h: Float, u: Float, hojas: Int) {
    val U = u * (h / (MuebleLibretaVapor.ALTO.value * u)).coerceIn(0.5f, 2f)
    val cx = w * 0.5f

    // ---------------------------------------------------------------- la pared

    /** La tubería de vapor: el medio del tramo de arriba, su radio y el medio de la bajada por el borde derecho. */
    val tuboY = 15f * U
    val tuboR = 6.8f * U
    val bajada = w - 12f * U
    /** La moldura entre el ladrillo y la tabla verde, y el rincón de la pared con el suelo. */
    val moldura = 120f * U
    val rodapie = 238f * U

    // ---------------------------------------------------------------- el pupitre

    /** El medio ancho del tablero por delante y cuánto se angosta al fondo (el escorzo); sus bordes. */
    val medio = minOf(158f * U, w / 2f - 26f * U)
    val estrecho = 12f * U
    val izq = cx - medio
    val der = cx + medio
    val izqAtras = izq + estrecho
    val derAtras = der - estrecho
    /** La galería de atrás, la tira plana (su fondo y su frente) y lo alto del tablero inclinado. */
    val galeria = 53f * U
    val tira = 58f * U
    val tiraFrente = 63f * U
    val atras = 66f * U
    /** El listón de delante (con su riel de latón arriba), el canto del tablero, el faldón con el cajón, el zócalo y el suelo. */
    val liston = 185f * U
    val frente = 196f * U
    val faldon = 200f * U
    val zocalo = 238f * U
    val suelo = 246f * U

    /** El borde izquierdo y el derecho del tablero a la altura [y] (se abre hacia delante). */
    fun xIzq(y: Float): Float = izqAtras + (izq - izqAtras) * ((y - atras) / (liston - atras)).coerceIn(0f, 1f)
    fun xDer(y: Float): Float = derAtras + (der - derAtras) * ((y - atras) / (liston - atras)).coerceIn(0f, 1f)

    // ---------------------------------------------------------------- el cuaderno

    /** Cuánto engorda: de 0 (ninguna patente) a 1 (240 o más); rápido al principio y cada vez más despacio. */
    val lleno = sqrt(hojas.coerceIn(0, 240) / 240f)
    val hojas = hojas
    /** El grueso que se ve por el pie (de 3 a 16 dp): el canto de las hojas entre las dos tapas. */
    val g = (3f + 13f * lleno) * U
    /** El pie del cuaderno (apoyado en el listón), el borde de abajo de la tapa, su alto y su borde de arriba. */
    val pie = 187f * U
    val bajo = pie - g
    val bh = 100f * U
    val arriba = bajo - bh
    /** El ancho de la tapa abajo; arriba es un poco más angosta (está tumbada en el tablero, en escorzo). */
    val bw = minOf(238f * U, 2f * medio - 40f * U)
    val nx = cx - 4f * U
    private val angosta = bw * 0.03f
    val bl = Offset(nx - bw / 2f, bajo)
    val br = Offset(nx + bw / 2f, bajo)
    val tl = Offset(bl.x + angosta, arriba)
    val tr = Offset(br.x - angosta, arriba)
    /** El ancho del lomo de becerro sobre la tapa y el cateto de las puntas. */
    val lomo = bw * 0.105f
    val punta = 28f * U

    /** Un punto de la tapa, de 0 a 1 a lo ancho ([fx]) y a lo alto ([fy], 0 arriba). */
    fun enTapa(fx: Float, fy: Float): Offset {
        val l = tl.x + (bl.x - tl.x) * fy
        val r = tr.x + (br.x - tr.x) * fy
        return Offset(l + (r - l) * fx, arriba + bh * fy)
    }

    /** La silueta de la tapa (el trapecio). */
    val siluetaTapa: Path = poligonoLibretaVapor(tl.x, tl.y, tr.x, tr.y, br.x, br.y, bl.x, bl.y)

    /** El portaetiquetas de latón (con la cartulina del nombre y la cuenta). */
    val etiqueta: Rect = enTapa(0.45f, 0.5f).let { c -> Rect(c.x - 60f * U, c.y - 30f * U, c.x + 60f * U, c.y + 30f * U) }

    /** La correa: su medio a lo alto, su alto y la hebilla. */
    val correaY = arriba + bh * 0.5f
    val correaAlto = 9f * U
    val hebilla: Offset = enTapa(0.835f, 0.5f)
    /** El borde derecho de la tapa a la altura de la correa (por ahí da la vuelta). */
    val cantoCorrea = enTapa(1f, 0.5f).x

    /** Hasta dónde llega la imagen de la tapa (con el grueso del cartón abajo y las cantoneras). */
    val origenTapa = IntOffset(floor(bl.x - 2f * U).toInt(), floor(arriba - 2f * U).toInt())
    val tamTapa = IntSize(ceil(bw + 5f * U).toInt().coerceAtLeast(1), ceil(bh + 5f * U).toInt().coerceAtLeast(1))
    /** El eje de giro al abrirse: el lomo, a media altura. */
    val bisagra = Offset((tl.x + bl.x) / 2f, arriba + bh / 2f)

    // ---------------------------------------------------------------- lo que acompaña

    /** El pie del farol en la tira, el ojo de buey (que mira al cuaderno) y la lente roja del costado. */
    val farol = Offset(izqAtras + 32f * U, tira + 3f * U)
    /** El farol es un poco más grande que lo demás de la tira: [F] es su unidad. */
    val F = 1.2f * U
    val lente = Offset(farol.x + 5f * F, farol.y - 14f * F)
    val lenteRoja = Offset(farol.x - 6.5f * F, farol.y - 14f * F)
    /** El pie del tintero, a la derecha de la tira. */
    val tintero = Offset(derAtras - 56f * U, tira + 3.5f * U)
    /** El medio del manómetro, colgado de la tubería por su sifón. */
    val manometro = Offset(minOf(derAtras - 6f * U, bajada - 30f * U), 45f * U)
    /** La cianotipia clavada en la pared de la izquierda (solo si cabe junto al pupitre). */
    val cianotipia: Rect? = (izq - 4f * U).let { d -> if (d < 26f * U) null else Rect(5f * U, 74f * U, 5f * U + minOf(38f * U, d - 4f * U), 114f * U) }

    // ---------------------------------------------------------------- la luz

    /** De día: cuánta luz llega de arriba a la izquierda (de 0 a 1), sucia de humo. */
    fun dia(p: Offset): Float = (1.15f - 0.5f * p.x / w - 0.75f * p.y / h).coerceIn(0f, 1f)

    /**
     * De noche: cuánto alumbra el ojo de buey del farol a [p], de 0 a 1. Mira a la derecha (al cuaderno): detrás de él, su propia
     * chapa tapa la mitad. En la pared ([pared]), el charco es corto y redondo; sobre el tablero y lo que está delante llega más
     * lejos.
     */
    fun calido(p: Offset, pared: Boolean = false): Float {
        val dx = (p.x - lente.x) / U; val dy = (p.y - lente.y) / U
        val lado = if (dx < 0f) (0.55f + 0.45f * exp(dx / 14f)) else 1f
        return if (pared) (1.3f * lado * exp(-sqrt(dx * dx * 0.8f + dy * dy) / 62f)).coerceAtMost(1f)
        else (1.25f * lado * exp(-sqrt(dx * dx + dy * dy * 0.8f) / 82f)).coerceAtMost(1f)
    }

    /** De noche: cuánto rojo de la lente del costado le llega a un punto de la pared, a la izquierda del farol. */
    fun rojo(p: Offset): Float {
        val dx = (lenteRoja.x - p.x) / U
        if (dx <= 0f) return 0f
        val dy = abs(p.y - lenteRoja.y) / U
        val cono = 10f + 0.75f * dx
        val v = 1f - dy / cono
        if (v <= 0f) return 0f
        return (v.pow(0.8f) * 0.95f * exp(-dx / 48f)).coerceIn(0f, 1f)
    }

    /**
     * De noche: cuánto llega del frío de la puerta del patio, fuera del cuadro a la derecha. Un plano que mira a la derecha
     * ([mira]) lo recibe de lleno y desde más lejos; los demás, apenas.
     */
    fun frio(p: Offset, mira: Boolean = false): Float {
        val e = ((w - p.x) / U).coerceAtLeast(0f)
        return if (mira) 0.62f * exp(-e / 120f) else 0.28f * exp(-e / 80f)
    }
}

/**
 * El color de una cosa de la caseta según la luz que le llega. De día: más clara y cálida arriba a la izquierda, virada a la
 * sombra con color abajo a la derecha. De noche: hundida en el azul de hollín lejos de todo, encendida en su propio color virado
 * a cálido junto al farol, teñida de rojo a la izquierda de la lente roja y virada a frío del lado de la puerta del patio. Así la
 * luz pinta cada plano con su color, sin velos encima.
 */
internal class LuzLibretaVapor(val s: SitioLibretaVapor, val oscuro: Boolean) {
    private val P = PaletaLibretaVapor

    /**
     * [pared]: está en el muro (el charco del farol, más corto, y la lente roja). [mira]: mira a la derecha (a la puerta del
     * patio). [piso]: cuánto de su color guarda en lo hondo. [mas]: un poco más de luz (lo que mira arriba).
     */
    fun c(base: Color, p: Offset, pared: Boolean = false, mira: Boolean = false, piso: Float = 0f, mas: Float = 0f): Color {
        if (!oscuro) {
            val k = (s.dia(p) + mas).coerceIn(0f, 1f)
            return mezclaLibretaVapor(mezclaLibretaVapor(base, P.SOMBRA, 0.3f * (1f - k)), P.LUZ, 0.12f * k)
        }
        val kc = (s.calido(p, pared) * (1f + mas)).coerceIn(0f, 1f)
        return noche(base, kc, if (pared) s.rojo(p) else 0f, s.frio(p, mira), piso)
    }

    /** El color de noche con [kc] de farol, [kr] de lente roja y [kf] de frío. */
    fun noche(base: Color, kc: Float, kr: Float, kf: Float, piso: Float = 0f): Color {
        var r = mezclaLibretaVapor(mezclaLibretaVapor(hondoLibretaVapor(base), base, piso), calidoLibretaVapor(base), kc.coerceIn(0f, 1f))
        if (kr > 0.01f) r = mezclaLibretaVapor(r, mezclaLibretaVapor(P.ROJO_SENAL, base, 0.35f), (0.5f * kr * (1f - 0.5f * kc)).coerceIn(0f, 1f))
        if (kf > 0.004f) r = mezclaLibretaVapor(r, frioLibretaVapor(base), (kf * (1f - 0.7f * kc)).coerceIn(0f, 1f))
        return r
    }

    /** La sombra que algo echa en lo de detrás o debajo: de día, violeta hondo; de noche, el azul de hollín. */
    fun sombra(a: Float): Color = if (oscuro) P.NOCHE.copy(alpha = (a * 1.3f).coerceIn(0f, 1f)) else P.SOMBRA.copy(alpha = a.coerceIn(0f, 1f))

    /** El brillo de lo que mira a la luz en [p]: de día, crema; de noche, el filo del farol (rojizo donde llega la lente roja). */
    fun brillo(p: Offset, a: Float, pared: Boolean = false): Color {
        if (!oscuro) return P.LUZ.copy(alpha = (a * (0.45f + 0.55f * s.dia(p))).coerceIn(0f, 1f))
        val kc = s.calido(p, pared)
        val kr = if (pared) s.rojo(p) else 0f
        return (if (kr > kc) P.ROJO_SENAL else P.LLAMA).copy(alpha = (a * maxOf(kc, kr)).coerceIn(0f, 1f))
    }

    /** El filo frío de un canto que mira a la derecha (de noche, hacia la puerta del patio); de día, nada. */
    fun filoFrio(p: Offset, a: Float): Color =
        if (!oscuro) Color.Transparent else P.FRIO.copy(alpha = (a * s.frio(p, true)).coerceIn(0f, 1f))

    /**
     * Hacia dónde cae la sombra de algo que está en [p], de [largo] (en píxeles): de día, abajo a la derecha; de noche, lejos del
     * ojo de buey (a la izquierda del farol, hacia la izquierda), un poco hacia abajo.
     */
    fun caida(p: Offset, largo: Float): Offset {
        if (!oscuro) return Offset(largo, largo * 0.55f)
        val dx = p.x - s.lente.x; val dy = p.y - s.lente.y
        val d = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
        return Offset(largo * dx / d, largo * (0.25f + 0.5f * (dy / d).coerceAtLeast(0f)))
    }
}

/** La mezcla de dos colores en RGB (sin pasar por Oklab, que es lento): la libreta calcula cientos de colores al pintarse. */
internal fun mezclaLibretaVapor(a: Color, b: Color, f: Float): Color {
    val k = f.coerceIn(0f, 1f)
    return Color(a.red + (b.red - a.red) * k, a.green + (b.green - a.green) * k, a.blue + (b.blue - a.blue) * k, a.alpha + (b.alpha - a.alpha) * k)
}

/** Un color hundido en el azul de hollín de la caseta (lejos de toda luz): oscuro, pero de su mismo tono. */
internal fun hondoLibretaVapor(c: Color): Color {
    val n = PaletaLibretaVapor.NOCHE
    return Color(c.red * 0.15f + n.red * 0.8f, c.green * 0.15f + n.green * 0.8f, c.blue * 0.15f + n.blue * 0.8f, c.alpha)
}

/** Un color bajo el farol: el mismo, un paso más claro y virado a cálido, sin matar el local. */
internal fun calidoLibretaVapor(c: Color): Color {
    val r = (c.red + (1f - c.red) * 0.12f + 0.05f).coerceAtMost(1f)
    val g = (c.green + (1f - c.green) * 0.06f).coerceAtMost(1f)
    val b = c.blue * 0.82f
    return mezclaLibretaVapor(Color(r, g, b, c.alpha), PaletaLibretaVapor.LLAMA.copy(alpha = c.alpha), 0.1f)
}

/** Un color bajo el frío de la puerta del patio: el mismo, virado a frío y un paso más claro que la noche. */
internal fun frioLibretaVapor(c: Color): Color =
    Color((c.red * 0.4f + 0.07f).coerceAtMost(1f), (c.green * 0.46f + 0.11f).coerceAtMost(1f), (c.blue * 0.55f + 0.19f).coerceAtMost(1f), c.alpha)

/** Un polígono cerrado de pares x, y. */
internal fun poligonoLibretaVapor(vararg xy: Float): Path = Path().apply {
    moveTo(xy[0], xy[1])
    var i = 2
    while (i < xy.size) { lineTo(xy[i], xy[i + 1]); i += 2 }
    close()
}

/** Rayas sueltas (cada par de [puntos], una raya) en un solo camino, para trazarlas en una sola operación. */
internal fun rayasLibretaVapor(puntos: List<Offset>): Path = Path().apply {
    var i = 0
    while (i + 1 < puntos.size) { moveTo(puntos[i].x, puntos[i].y); lineTo(puntos[i + 1].x, puntos[i + 1].y); i += 2 }
}

/** Puntos redondos de radio [r] en un solo camino (una sola operación al pintarlos). */
internal fun puntosLibretaVapor(puntos: List<Offset>, r: Float): Path = Path().apply {
    puntos.forEach { addOval(Rect(it.x - r, it.y - r, it.x + r, it.y + r)) }
}

/**
 * Una sombra arrojada blanda y con color: [forma] corrida de a poco hasta [hasta], en [capas] pasos muy tenues que se suman junto
 * a lo que la echa (hasta la opacidad de [color]) y se apagan hacia fuera, solo del lado donde cae. Va en la imagen guardada del
 * rincón (se pinta una vez).
 */
internal fun DrawScope.sombraBlandaLibretaVapor(forma: Path, hasta: Offset, color: Color, capas: Int) {
    val paso = color.copy(alpha = 1f - (1f - color.alpha).pow(1f / capas))
    for (k in 1..capas) {
        val f = k.toFloat() / capas
        translate(hasta.x * f, hasta.y * f) { drawPath(forma, paso) }
    }
}

/**
 * La libreta de momentos de Vapor victoriano: el «Cuaderno de patentes» del fogonero inventor, apaisado y en media pasta (el lomo
 * y las puntas de becerro castaño, las tapas de tela verde ferrocarril con su filete en seco, cantoneras de latón), con el
 * portaetiquetas de latón atornillado y su cartulina (el nombre y la cuenta) y la correa de cuero con hebilla que abraza el
 * canto. Está tumbado en el tablero inclinado del pupitre alto de caoba de la misma caseta de los maquinistas del Ideario (el
 * ladrillo tiznado, la tabla verde, la tubería con su calorifugado), apoyado en el listón con su riel de latón: se ve su grueso
 * por el pie (el canto salpicado de rojo entre las dos tapas y la curva del lomo) y, por el canto, asoman las cianotipias
 * guardadas, más cuantas más patentes; por el pie cuelga la cinta roja. Lo acompañan el farol de mano y el tintero en la tira de
 * arriba, el manómetro colgado de la tubería y una cianotipia clavada en la pared.
 *
 * La luz: de día, la del Ideario, sucia de humo, de arriba a la izquierda, con la sombra con color abajo a la derecha. De noche
 * manda el farol: su ojo de buey mira al cuaderno y enciende el ladrillo de alrededor, la tira, la mitad izquierda del cuaderno y
 * su cartulina; la lente roja tiñe el ladrillo de la izquierda; del otro lado, el frío de la puerta del patio en los planos de la
 * derecha; lo demás, en el azul de hollín del Ideario.
 *
 * Cerrado, el cuaderno no cambia mientras no cambien el tamaño, el modo, las patentes, el nombre o la cuenta: el rincón con el
 * cuaderno sin su tapa (y la primera hoja debajo) se pinta una vez en una imagen por modo, y la tapa con su etiqueta escrita en
 * otra imagen; cada dibujo pega las dos y pone encima la correa. Al abrirse, la correa se suelta y la tapa gira sobre el lomo:
 * dentro, la primera hoja con un dibujo de patente a lápiz.
 */
internal object MuebleLibretaVapor {
    val ALTO: Dp = 256.dp

    /** Las imágenes de cada modo (0 claro, 1 oscuro): el rincón y la tapa, de qué son, y el sitio y la luz con que se pintaron. */
    private val claves = arrayOf("", "")
    private val rincones = arrayOfNulls<ImageBitmap>(2)
    private val tapas = arrayOfNulls<ImageBitmap>(2)
    private val sitios = arrayOfNulls<SitioLibretaVapor>(2)
    private val luces = arrayOfNulls<LuzLibretaVapor>(2)

    fun DrawScope.libreta(e: EstadoLibreta, medidor: TextMeasurer, oscuro: Boolean) {
        val w = size.width; val h = size.height
        if (w < 2f || h < 2f) return
        val i = if (oscuro) 1 else 0
        clipRect(0f, 0f, w, h) {
            val k = "${w.toInt()}:${h.toInt()}:$density:$fontScale:${e.hojas}:${e.nombre}:${e.cuenta}"
            if (rincones[i] == null || tapas[i] == null || claves[i] != k) {
                val s = SitioLibretaVapor(w, h, density, e.hojas)
                val l = LuzLibretaVapor(s, oscuro)
                val fondo = ImageBitmap(ceil(w).toInt().coerceAtLeast(1), ceil(h).toInt().coerceAtLeast(1))
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(fondo), Size(fondo.width.toFloat(), fondo.height.toFloat())) {
                    with(RinconLibretaVapor) { detras(s, l) }
                    with(CuadernoLibretaVapor) { detras(s, l) }
                    with(RinconLibretaVapor) { delante(s, l) }
                    with(CuadernoLibretaVapor) { cinta(s, l) }
                    granoMueble(Rect(0f, 0f, w, h), oscuro, 0.7f)
                }
                val o = s.origenTapa
                val tapa = ImageBitmap(s.tamTapa.width, s.tamTapa.height)
                CanvasDrawScope().draw(Density(density, fontScale), layoutDirection, Canvas(tapa), Size(s.tamTapa.width.toFloat(), s.tamTapa.height.toFloat())) {
                    translate(-o.x.toFloat(), -o.y.toFloat()) { with(CuadernoLibretaVapor) { tapa(e, s, l, medidor) } }
                }
                rincones[i] = fondo; tapas[i] = tapa; claves[i] = k; sitios[i] = s; luces[i] = l
            }
            drawImage(rincones[i]!!)
            val s = sitios[i]!!
            val abre = e.abierto.coerceIn(0f, 1f)
            val queda = 1f - abre
            if (queda > 0.02f) {
                scale(queda, 1f, s.bisagra) {
                    drawImage(tapas[i]!!, Offset(s.origenTapa.x.toFloat(), s.origenTapa.y.toFloat()))
                    if (abre > 0f) drawPath(s.siluetaTapa, PaletaLibretaVapor.NOCHE.copy(alpha = 0.45f * abre))
                }
            }
            with(CuadernoLibretaVapor) { correa(s, luces[i]!!, abre) }
        }
    }
}
