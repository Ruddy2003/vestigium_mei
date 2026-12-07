package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.a
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Cosa
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Los doce objetos del día de Eleazar (`AnioG9.kt`, tanda S20). El día que tocan van bien a la vista: en la orilla, sobre
 * la piedra de abrir o de pie junto a ella; en el cuarto del círculo, donde diga su cuadro.
 *
 * - Los **chicos** (siete: la lámpara, el cuchillo, las pesas, la aguja, el cesto, las hojas y el amuleto) van sobre el
 *   soporte: en la orilla, el centro de la cara de arriba de la piedra de abrir ([SitioArcontes.SOPORTE]), entre el cesto
 *   y el cuchillo del cuadro. Los dibuja [ChicosArcontes]. Van más grandes que los de verdad (de 1,25 a 4 veces; cada uno
 *   lo dice) para que se lean a tamaño de teléfono.
 * - Los **grandes** ([GRANDES]: el ánfora, la sal, la red, la jarra y la barca) van de pie: en la orilla, a la derecha de
 *   la piedra; pisan en [SitioArcontes.PIE_GRANDE] y se arriman a [SitioArcontes.APOYO_GRANDE] (la punta de la piedra).
 *   Devuelven una [Cosa] con su silueta (el cuadro le tumba la sombra con la del sol o la luna) y su pintura. Los dibuja
 *   [GrandesArcontes].
 * - La escala 1 son [METRO] unidades por metro (la orilla pasa la suya: unas 2,6 en la piedra y 2,9 en el pie del grande).
 * - **Lo que el cuadro ya tiene** ([YA_EN_EL_CUADRO]). El cuchillo y el cesto de la piedra y el saco abierto con la piedra
 *   de moler: el día que son el objeto, el cuadro **quita el suyo** ([QUITA_DEL_CUADRO], [elCuadroPinta]) y el objeto va en
 *   su sitio. Las ánforas al sol, la red de arrastre, las barcas, los plomos de esa red y la lámpara del nicho son otros y
 *   se quedan; el día del ánfora, el grupo de ánforas al sol tiene una menos (la de hoy, que está junto a la piedra).
 * - En el cuadro provisional («el secadero sin él»: Jerusalén y la huida) no sale ninguno.
 * - **El dibujo no depende de la cámara ni de la luz de ningún cuadro.** [chico] y [grande] (los que reciben el `id`)
 *   toman su sitio, su escala, cuánto se ve de lo hondo y una [LuzObjetoArcontes]. La orilla los llama con la suya
 *   ([sobreElSoporte] y el otro [grande]); el cuarto del círculo puede llamarlos con la luz de su lámpara.
 *
 * Sin personas, letras ni cifras; ninguna cruz, estrella ni pez como emblema (el pescado del cesto es pescado: varios y
 * revueltos). El grabado del amuleto apenas se insinúa, sin figura.
 */
internal object ObjetosArcontes {
    /** Los doce objetos del calendario de Eleazar. */
    val TODOS = listOf("lampara", "anfora", "sal", "cuchillo", "red", "pesa", "aguja", "cesto", "jarra", "hojas", "barca", "amuleto")

    /** Los que no caben en la piedra de abrir: van de pie, junto a ella. */
    val GRANDES = setOf("anfora", "sal", "red", "jarra", "barca")

    /** Los que el cuadro ya tiene de alguna manera (el cuchillo, el cesto, la sal, las ánforas, la red, las barcas, los plomos, la lámpara del nicho). */
    val YA_EN_EL_CUADRO = setOf("cuchillo", "anfora", "red", "barca", "sal", "cesto", "pesa", "lampara")

    /** Los que el cuadro quita el día que son el objeto: el cuchillo y el cesto de la piedra, el saco abierto y la piedra de moler. */
    val QUITA_DEL_CUADRO = setOf("cuchillo", "cesto", "sal")

    /** Los que se dibujan aparte el día que son el objeto: todos. */
    val DIBUJADOS: Set<String> = TODOS.toSet()

    /** Unidades del lienzo por metro, a escala 1. */
    const val METRO = 30f

    /** Cuánto se ve de lo hondo en la piedra de abrir (algo más que la perspectiva de los ojos, 0,26, para que se lea lo de encima). */
    const val APLASTA = 0.36f

    /** Si el cuadro pinta hoy su [pieza] («cuchillo», «cesto», «sal»): no, el día que esa pieza es el objeto y sale. */
    fun elCuadroPinta(m: Momento, pieza: String): Boolean = !(pieza in QUITA_DEL_CUADRO && hoyEs(m, pieza))

    /** Si hoy sale el objeto [id]. */
    fun hoyEs(m: Momento, id: String): Boolean = m.ficha.objeto == id && sale(m)

    fun esGrande(m: Momento): Boolean = m.ficha.objeto in GRANDES
    fun esGrande(id: String?): Boolean = id in GRANDES

    /** Si hoy sale un objeto: lo hay, es de Eleazar y no es el cuadro provisional. */
    fun sale(m: Momento): Boolean {
        val id = m.ficha.objeto ?: return false
        return id in TODOS && !EscenaArcontes.provisional(m)
    }

    /**
     * Cuánto arde la lámpara del objeto (0 a 1) con la noche [noche] del momento: encendida en cuanto oscurece y hasta que
     * se acaba el aceite, de madrugada (de 1:00 a 4:00, apagada) **[Diseño propio]**.
     */
    fun lamparaEncendida(m: Momento, noche: Float): Float {
        if (!hoyEs(m, "lampara")) return 0f
        val h = m.hora.toFloat()
        if (h >= 1f && h < 4f) return 0f
        return ((noche - 0.2f) / 0.3f).coerceIn(0f, 1f)
    }

    /** Dónde arde la llama de la lámpara dibujada sobre [sobre] a [escala], vista con [aplasta]: para el charco de luz del cuadro. */
    fun llama(sobre: Offset, escala: Float, aplasta: Float = APLASTA): Offset = ChicosArcontes.llama(sobre, METRO * escala, aplasta)

    // =================================================================
    //  El contrato de la orilla (las firmas no cambian)
    // =================================================================

    /** El objeto chico de hoy sobre el soporte, [sobre] (el centro de la cara de arriba de la piedra). */
    fun DrawScope.sobreElSoporte(m: Momento, p: Pincel, sobre: Offset, escala: Float = 1f) {
        if (!sale(m) || esGrande(m)) return
        chico(m.ficha.objeto, luzDeLaOrilla(m, p), sobre, escala, APLASTA, lamparaEncendida(m, p.l.noche))
    }

    /** El objeto grande de hoy, que pisa en [pie] y se arrima a [apoyo]; null si no hay o es de los chicos. */
    fun grande(m: Momento, p: Pincel, pie: Offset, apoyo: Offset, escala: Float = 1f): Cosa? {
        if (!sale(m) || !esGrande(m)) return null
        val aplasta = SitioArcontes.OJO * METRO * escala / SitioArcontes.FOCO             // la perspectiva de la orilla en el pie: los ojos a 1,6 m
        return grande(m.ficha.objeto, luzDeLaOrilla(m, p), pie, apoyo, escala, aplasta)
    }

    /** La luz de la orilla para un objeto: el pincel del cuadro, la luna (o la luz fría de las estrellas) y la lámpara a la izquierda. */
    private fun luzDeLaOrilla(m: Momento, p: Pincel): LuzObjetoArcontes {
        val luna = LuzArcontes.frio(p.l, LuzArcontes.luna(p.l, EscenaArcontes.faseLunar(m)))
        return LuzObjetoArcontes(p, luna * p.l.noche, lumbreDesde = -1f)
    }

    // =================================================================
    //  La entrada sin cuadro (la orilla y el cuarto del círculo)
    // =================================================================

    /**
     * El chico [id] sobre [sobre] (el centro de lo que lo sostiene), a [escala] (1 = [METRO] unidades por metro), visto con
     * [aplasta] y con la luz [luz]; [encendida] (0 a 1), la llama de la lámpara. Sin cámara ni luz de ningún cuadro.
     */
    fun DrawScope.chico(id: String?, luz: LuzObjetoArcontes, sobre: Offset, escala: Float = 1f, aplasta: Float = APLASTA, encendida: Float = 0f) {
        if (id == null || id !in TODOS || id in GRANDES) return
        with(ChicosArcontes) { chico(id, luz, sobre, METRO * escala, aplasta, encendida) }
    }

    /**
     * El grande [id], de pie en [pie] y arrimado a [apoyo], a [escala], con la luz [luz]: una [Cosa] con su silueta (la
     * sombra la tumba quien lo pone) y su pintura; null si no es de los grandes. Sin cámara ni luz de ningún cuadro.
     */
    fun grande(id: String?, luz: LuzObjetoArcontes, pie: Offset, apoyo: Offset, escala: Float = 1f, aplasta: Float = APLASTA): Cosa? {
        if (id == null || id !in GRANDES) return null
        return GrandesArcontes.grande(id, luz, pie, apoyo, METRO * escala, aplasta)
    }
}

/**
 * La luz con que se pinta un objeto, venga del cuadro que venga. [p] da el lado de luz (`p.luz`), el de sombra
 * (`p.sombra`), la sombra arrojada (`p.r.color`, `p.r.fuerza`) y de dónde viene (`p.r.lat`, `p.r.ax`, `p.r.ay`), y con
 * `p.calida` y `p.lumbre`, una lumbre cerca; [lumbreDesde] es su lado (−1, la izquierda; 1, la derecha). [luna] (0 a 1)
 * es cuánto platea la luna (o el cielo de noche) lo que brilla.
 */
internal class LuzObjetoArcontes(val p: Pincel, val luna: Float = 0f, val lumbreDesde: Float = if (p.r.lat >= 0f) 1f else -1f) {
    /** Cuánta noche hay (0 a 1). */
    val noche: Float get() = p.l.noche

    /** El lado de donde viene la luz que manda (1, la derecha): el sol o la luna; de noche, con lumbre cerca, la lumbre. */
    val lado: Float get() = if (p.calida > 0.2f && p.l.noche > 0.35f) lumbreDesde else if (p.r.lat >= 0f) 1f else -1f
}

/** Los colores de los objetos: mezclas de la paleta del tema **[Diseño propio]**. */
internal object ColorObjetoArcontes {
    private val C = ColorArcontes
    val BARRO_LAMPARA = lerp(C.BARRO_ROJO, C.ADOBE, 0.45f)                     // la lámpara, cocida y clara
    val HOLLIN = lerp(C.BREA, C.PLOMO, 0.12f)
    val HIERRO = lerp(C.PLOMO, C.BREA, 0.35f)
    val FILO = lerp(C.PLOMO, C.SAL, 0.62f)                                     // lo gastado de la hoja, que brilla
    val OXIDO = lerp(C.BARRO, C.COBRE, 0.35f)
    val OLIVO_MADERA = lerp(C.CEDRO, C.OLIVO, 0.28f)                           // el mango, de madera de olivo
    val CUERDA = lerp(C.CANA, C.LINO_CURTIDO, 0.45f)
    val PLOMO_METAL = lerp(lerp(C.PLOMO, C.ARENA, 0.4f), C.LUNA, 0.08f)          // el plomo de las pesas, mate y gris
    val ALBAYALDE = lerp(C.SAL, C.PLOMO, 0.22f)                                // el blanco que le sale al plomo
    val HUESO = lerp(C.LINO, C.CALIZA, 0.45f)
    val PAPIRO = lerp(C.CALIZA, C.CEBADA_MADURA, 0.3f)
    val TABLA = lerp(C.CEDRO, C.TIERRA, 0.45f)
    val GEMA = lerp(C.CANA_VERDE, C.LAGO_HONDO, 0.32f)                         // el jaspe verde del amuleto
    val GEMA_LUZ = lerp(C.CANA_VERDE, C.SAL, 0.5f)
    val BARRO_JARRA = lerp(C.ADOBE, C.CALIZA, 0.35f)                          // la jarra, de barro claro
    val SELLO = lerp(C.BARRO, C.TIERRA, 0.55f)                                // el barro con que se tapa el ánfora
    val REMO = lerp(C.CEDRO, C.CANA, 0.35f)
}

/** Lo que comparten los chicos y los grandes para pintarse con una [LuzObjetoArcontes]. */
internal object PintaObjetoArcontes {
    /** Un cuerpo de [forma] con su volumen de lado a lado (de [x0] a [x1]): el lado de la sombra, el propio, la luz. */
    fun DrawScope.volumen(lo: LuzObjetoArcontes, forma: Path, x0: Float, x1: Float, color: Color, luz: Float = 1f) {
        val p = lo.p
        val sombra = p.sombra(color); val medio = p.medio(color); val claro = lerp(medio, p.luz(color), luz)
        val reb = lerp(sombra, medio, 0.35f)
        drawPath(forma, Brush.horizontalGradient(
            if (lo.lado > 0f) listOf(reb, sombra, medio, claro, lerp(claro, medio, 0.4f)) else listOf(lerp(claro, medio, 0.4f), claro, medio, sombra, reb), x0, x1))
    }

    /** La sombra corta de un chico sobre lo que lo sostiene: tendida hacia el lado contrario a la luz, baja. */
    fun DrawScope.sombrita(lo: LuzObjetoArcontes, pie: Offset, ancho: Float, alto: Float) {
        val r = lo.p.r
        if (r.fuerza >= 0.05f) {
            val d = (r.ax.coerceIn(-1.6f, 1.6f) * alto * 0.7f).coerceIn(-ancho, ancho)
            val dy = (r.ay * alto * 0.25f).coerceIn(-alto * 0.35f, 0f)
            drawOval(r.color, Offset(minOf(pie.x - ancho / 2f, pie.x - ancho / 2f + d), pie.y - ancho * 0.12f + dy), Size(ancho + abs(d), ancho * 0.26f),
                alpha = (r.fuerza * 0.45f).coerceIn(0f, 1f), blendMode = BlendMode.Multiply)
        }
        // La de la lumbre: hacia el otro lado.
        val cal = lo.p.calida * lo.noche
        if (cal >= 0.05f) {
            val d = -lo.lumbreDesde * ancho * 0.6f
            drawOval(ColorArcontes.BREA, Offset(minOf(pie.x - ancho / 2f, pie.x - ancho / 2f + d), pie.y - ancho * 0.1f), Size(ancho + abs(d), ancho * 0.22f), alpha = (0.45f * cal).coerceIn(0f, 1f))
        }
    }

    /** La sombra de contacto de lo que se apoya: una mancha oscura justo debajo, que hay también sin sol. */
    fun DrawScope.contacto(lo: LuzObjetoArcontes, c: Offset, ancho: Float, alto: Float, fuerza: Float = 0.5f) =
        drawOval(lo.p.sombra(ColorArcontes.BREA).a(fuerza), Offset(c.x - ancho / 2f, c.y - alto / 2f), Size(ancho, alto))

    /** Un brillo: un óvalo de luz (de día, del sol; de noche, de la lumbre o de la luna). */
    fun DrawScope.brillo(lo: LuzObjetoArcontes, c: Offset, rx: Float, ry: Float, fuerza: Float = 0.7f) {
        val p = lo.p
        val dia = 1f - lo.noche
        val cal = p.calida * lo.noche
        val a = (fuerza * maxOf((0.35f + 0.65f * p.r.contraste) * dia, cal, 0.8f * lo.luna)).coerceIn(0f, 1f)
        if (a < 0.02f) return
        val col = if (cal > lo.luna && cal > dia) lerp(Color.White, p.lumbre, 0.45f) else if (lo.luna > dia) lerp(Color.White, ColorArcontes.LUNA, 0.6f) else lerp(Color.White, ColorArcontes.HALO, 0.25f)
        drawOval(col.a(a), Offset(c.x - rx, c.y - ry), Size(rx * 2f, ry * 2f))
    }

    /**
     * Las dos luces de la noche sobre un cuerpo de [forma], entre [x0] y [x1]: la lumbre, cálida, por su lado, y la luna, de
     * plata, por el otro (o por el suyo, si no hay lumbre). [metal]: lo que brilla (el hierro, el plomo, lo mojado) las
     * recoge más.
     */
    fun DrawScope.deNoche(lo: LuzObjetoArcontes, forma: Path, x0: Float, x1: Float, fuerza: Float = 0.45f, metal: Float = 0f) {
        val cal = lo.p.calida * lo.noche; val lu = lo.luna
        if (cal < 0.03f && lu < 0.05f) return
        val w = (x1 - x0).coerceAtLeast(1f); val t = Color.Transparent
        clipPath(forma) {
            if (cal >= 0.03f) {
                val c = lo.p.lumbre.a(fuerza * cal * (1f + 0.7f * metal))
                drawRect(Brush.horizontalGradient(if (lo.lumbreDesde > 0f) listOf(t, t, c) else listOf(c, t, t), x0, x1), Offset(x0, -300f), Size(w, 1000f), blendMode = BlendMode.Plus)
            }
            if (lu >= 0.05f) {
                val enLado = if (cal >= 0.03f) -lo.lumbreDesde else (if (lo.p.r.lat >= 0f) 1f else -1f)
                val c = lerp(ColorArcontes.LUNA, Color.White, 0.2f).a(0.3f * fuerza * lu * (1f + metal))
                drawRect(Brush.horizontalGradient(if (enLado > 0f) listOf(t, t, c) else listOf(c, t, t), x0, x1), Offset(x0, -300f), Size(w, 1000f), blendMode = BlendMode.Plus)
            }
        }
    }

    /** Una luz que se suma a lo que hay debajo: un óvalo de [rx] por [ry] que se desvanece hacia fuera. */
    fun DrawScope.luzEn(c: Offset, rx: Float, ry: Float, color: Color, alfa: Float) {
        if (alfa <= 0.01f || rx <= 0f || ry <= 0f) return
        val a = alfa.coerceIn(0f, 1f)
        scale(rx / ry, 1f, c) {
            drawCircle(Brush.radialGradient(listOf(color.a(a), color.a(a * 0.45f), color.a(0f)), c, ry), ry, c, blendMode = BlendMode.Plus)
        }
    }

    /** Los puntos de una elipse de centro [c], radios [rx] y [ry], de [a0] a [a1] radianes (0 a la derecha, π/2 abajo); [n] tramos. */
    fun arco(c: Offset, rx: Float, ry: Float, a0: Float, a1: Float, n: Int = 16): List<Offset> =
        (0..n).map { i -> val t = a0 + (a1 - a0) * i / n; Offset(c.x + rx * cos(t), c.y + ry * sin(t)) }
}
