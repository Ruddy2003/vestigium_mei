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
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Cosa
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Los doce objetos del día de Segomaros (`AnioG9.kt`; tanda S21), en el claro del manantial. El día que tocan van **bien a
 * la vista**, cada uno donde lo dejaría alguien:
 *
 * - **Los chicos** (el torques, la moneda, la hoz con su paño, la tablilla, la fíbula y el cuerno) van sobre la losa del
 *   manantial ([EscenaGalia.SOPORTE_CHICO]). Van más grandes que los de verdad (cada uno dice cuánto) para que se lean a
 *   tamaño de teléfono **[Diseño propio]**. Los dibuja [ChicosGalia].
 * - **El manto**, doblado sobre la roca grande de detrás de la poza (la ancha, no la del gato), con su fíbula; nunca con
 *   forma de cuerpo ([ChicosGalia.manto]).
 * - **Los grandes** ([GRANDES]): la espada, el escudo y el carnyx, apoyados en el tronco del roble
 *   ([EscenaGalia.APOYO_GRANDE]); la lanza, contra la pared de la cabaña, a la izquierda de la puerta
 *   ([EscenaGalia.APOYO_CABANA]); el caldero, colgado de su cadena en un trípode de tres palos delante de la pared larga de
 *   la cabaña, sobre su fogón (frío de día; de noche, brasas). Los dibuja [GrandesGalia]; cada uno se entrega como [Cosa],
 *   con su silueta y su pie, y pinta él mismo su sombra.
 * - **El día del muérdago** el manto blanco está al pie del roble: lo que se apoya en el roble pasa a la cabaña, para que no
 *   se pisen; y si el objeto es la hoz, no sale en la losa: es la del manto blanco.
 * - **En los estados provisionales** (la campaña, Alesia y el cautiverio: «Gergovia sin él») no sale ninguno.
 *
 * **La luz** es la del cuadro ([VistaGalia]: el sol de [CamaraGalia] o, de noche, la luna), con la sombra del roble y la de
 * la cabaña donde caen; de noche, además, la lumbre de la puerta de la cabaña por un lado y el azul de la noche por el otro
 * ([LuzObjGalia]). Sin personas, letras ni números; nada de tebeo.
 */
internal object ObjetosGalia {
    /** Los doce objetos del calendario de Segomaros. */
    val TODOS = listOf("torques", "moneda", "hoz", "tablilla", "espada", "lanza", "escudo", "manto", "fibula", "caldero", "cuerno", "carnyx")

    /** Los grandes: no caben en la losa y van de pie, apoyados (o colgado, el caldero). */
    val GRANDES = setOf("espada", "lanza", "escudo", "carnyx", "caldero")

    /** Dónde va un objeto. */
    enum class Sitio { LOSA, ROCA, ROBLE, CABANA, TRIPODE }

    /** Dónde va el objeto [id]; con [muerdago] (el manto blanco al pie del roble), lo del roble pasa a la cabaña. */
    fun sitio(id: String, muerdago: Boolean): Sitio = when {
        id == "manto" -> Sitio.ROCA
        id == "caldero" -> Sitio.TRIPODE
        id == "lanza" -> Sitio.CABANA
        id in GRANDES -> if (muerdago) Sitio.CABANA else Sitio.ROBLE
        else -> Sitio.LOSA
    }

    /** Si hoy está el manto blanco del muérdago al pie del roble. */
    fun muerdago(m: Momento): Boolean = EscenaGalia.Senal.MANTO_Y_HOZ in EscenaGalia.senales(m)

    /**
     * Si hoy sale un objeto: lo hay, es de Segomaros y el cuadro no es provisional. El día del muérdago la hoz ya está sobre
     * el manto blanco, al pie del roble: no sale otra en la losa.
     */
    fun sale(m: Momento): Boolean {
        val id = m.ficha.objeto ?: return false
        if (id !in TODOS || EscenaGalia.provisional(m)) return false
        return !(id == "hoz" && muerdago(m))
    }

    /** Si hoy sale el objeto [id]. */
    fun hoyEs(m: Momento, id: String): Boolean = m.ficha.objeto == id && sale(m)

    fun esGrande(m: Momento): Boolean = m.ficha.objeto in GRANDES
    fun esGrande(id: String?): Boolean = id in GRANDES

    /** Dónde va hoy el objeto, o null si no sale. */
    fun sitio(m: Momento): Sitio? = if (!sale(m)) null else sitio(m.ficha.objeto!!, muerdago(m))

    /** El sitio de la roca del manto (su lomo) y el pie del trípode del caldero. */
    val ROCA = Offset(236f, 229f)
    val TRIPODE = Offset(362f, 247f)

    /**
     * Dónde está hoy el objeto (para el ancla OBJETO del gato): en la losa, la roca, el roble, la cabaña o el trípode. El día
     * del muérdago con la hoz, en el manto blanco; sin objeto, la losa.
     */
    fun donde(m: Momento): Offset = when (sitio(m)) {
        null -> if (m.ficha.objeto == "hoz" && muerdago(m) && !EscenaGalia.provisional(m)) EscenaGalia.MANTO else EscenaGalia.SOPORTE_CHICO
        Sitio.LOSA -> EscenaGalia.SOPORTE_CHICO
        Sitio.ROCA -> ROCA
        Sitio.ROBLE -> EscenaGalia.APOYO_GRANDE
        Sitio.CABANA -> EscenaGalia.APOYO_CABANA
        Sitio.TRIPODE -> TRIPODE
    }

    // ---------------------------------------------------------------- El enganche con el cuadro

    /** Lo del claro, después de la cabaña y su lumbre: el caldero, lo de la cabaña, el chico de la losa y el manto. */
    fun DrawScope.delClaro(v: VistaGalia) {
        val s = sitio(v.m) ?: return
        val id = v.m.ficha.objeto!!
        when (s) {
            Sitio.LOSA -> with(ChicosGalia) { chico(id, luzEn(v, Sitio.LOSA), EscenaGalia.SOPORTE_CHICO) }
            Sitio.ROCA -> with(ChicosGalia) { manto(luzEn(v, Sitio.ROCA), ROCA) }
            Sitio.CABANA, Sitio.TRIPODE -> grande(id, v, s)?.pintar?.invoke(this)
            Sitio.ROBLE -> Unit
        }
    }

    /** Lo que se apoya en el roble: después del tronco, delante de él. */
    fun DrawScope.alRoble(v: VistaGalia) {
        if (sitio(v.m) != Sitio.ROBLE) return
        grande(v.m.ficha.objeto, v, Sitio.ROBLE)?.pintar?.invoke(this)
    }

    /** El grande de hoy, o null si no sale o es de los chicos. */
    fun grande(m: Momento, v: VistaGalia): Cosa? {
        val s = sitio(m) ?: return null
        return if (esGrande(m)) grande(m.ficha.objeto, v, s) else null
    }

    /** El grande [id] en el sitio [s] (sin mirar si hoy sale: para las pruebas y las hojas); null si no es de los grandes. */
    fun grande(id: String?, v: VistaGalia, s: Sitio): Cosa? {
        if (id == null || id !in GRANDES) return null
        val donde = when {
            id == "caldero" -> Sitio.TRIPODE
            id == "lanza" || s == Sitio.CABANA -> Sitio.CABANA
            else -> Sitio.ROBLE
        }
        return GrandesGalia.grande(id, luzEn(v, donde), donde)
    }

    /** El chico [id] en [sobre] (sin mirar si hoy sale: para las pruebas y las hojas). */
    fun DrawScope.chico(id: String?, v: VistaGalia, sobre: Offset = EscenaGalia.SOPORTE_CHICO) {
        if (id == null || id !in TODOS || id in GRANDES) return
        if (id == "manto") with(ChicosGalia) { manto(luzEn(v, Sitio.ROCA), sobre) }
        else with(ChicosGalia) { chico(id, luzEn(v, Sitio.LOSA), sobre) }
    }

    // ---------------------------------------------------------------- La luz de cada sitio

    /**
     * La luz de un sitio: la del cuadro, con la sombra del roble o de la cabaña si le cae, y de noche la lumbre de la puerta
     * de la cabaña (más cerca, más fuerte; la losa la recibe por la derecha y del fondo; la roca, de la derecha; lo del roble,
     * apenas; lo de la cabaña, de lleno; el caldero, por la izquierda) y el azul de la noche por el otro lado **[Aproximación]**.
     * Lo arrimado al roble está bajo la copa, pero de pie junto al tronco, que el cuadro pinta con la luz del sol: lleva media
     * sombra, para que no desentone ni con el tronco ni con el suelo en sombra **[Diseño propio]**.
     */
    fun luzEn(v: VistaGalia, s: Sitio): LuzObjGalia {
        val azul = v.noche * (0.45f + 0.4f * CamaraGalia.luna(v.l))
        return when (s) {
            Sitio.LOSA -> LuzObjGalia(v, sombraDelRoble(v, 177f, 256f), 0.62f * v.puerta, V3(1f, 0.3f, 0.45f), azul)
            Sitio.ROCA -> LuzObjGalia(v, sombraDelRoble(v, 236f, 228f), 0.5f * v.puerta, V3(1f, 0.3f, 0.15f), azul)
            Sitio.ROBLE -> LuzObjGalia(v, 0.45f * sombraDelRoble(v, 40f, 272f), 0.16f * v.puerta, V3(1f, 0.25f, 0.5f), azul)
            Sitio.CABANA -> LuzObjGalia(v, sombraDeLaCabana(v, EscenaGalia.APOYO_CABANA), 0.9f * v.puerta, V3(1f, 0.2f, -0.1f), azul)
            Sitio.TRIPODE -> LuzObjGalia(v, sombraDeLaCabana(v, TRIPODE + Offset(0f, -6f)), 0.3f * v.puerta, V3(-1f, 0.2f, 0.05f), azul)
        }
    }

    /**
     * Cuánto cae la sombra del roble en ([x], [y]) del claro, de 0 a 1: la misma cuenta que dibuja `ClaroGalia` (por la
     * mañana, el claro entero; luego, hasta el borde de los lóbulos, que se corre con el sol), sin las manchas de sol
     * **[Aproximación]**.
     */
    fun sombraDelRoble(v: VistaGalia, x: Float, y: Float): Float {
        val sol = v.sol
        if (sol.fuerza < 0.04f) return 0f
        if (!sol.luna && sol.dir.x > 0.5f && sol.bajo > 0.4f) return 1f
        val corre = (-sol.dir.x * 30f).coerceIn(-26f, 34f)
        val w = 22f + 22f * ((y - 200f) / 89f).coerceIn(0f, 1f)
        val borde = 150f + corre - (y - 232f) * (y - 232f) / 160f + 0.45f * w
        return ((borde - x) / 8f + 0.5f).coerceIn(0f, 1f)
    }

    /**
     * Cuánto cae la sombra de la cabaña en [p]: la misma envolvente que pinta `CabanaGalia` (los pies de sus paredes y la
     * caída de la punta, los aleros y la cumbre) **[Aproximación]**. Con la luna, nada.
     */
    fun sombraDeLaCabana(v: VistaGalia, p: Offset): Float {
        if (v.sol.luna || v.sol.fuerza < 0.04f) return 0f
        val pies = listOf(Offset(300f, 229f), Offset(346f, 235f), Offset(396f, 228f), Offset(396f, 218f))
        val altos = listOf(Offset(326f, 142f) to 88f, Offset(294f, 205f) to 24f, Offset(350f, 212f) to 24f, Offset(396f, 204f) to 24f, Offset(396f, 137f) to 90f)
        val forma = envolvente(pies + altos.map { (q, h) -> v.sombraDe(Offset(q.x, q.y + h), h) })
        return if (dentro(forma, p)) 1f else 0f
    }

    /** Si [p] está dentro del polígono convexo [forma] (en cualquier sentido). */
    private fun dentro(forma: List<Offset>, p: Offset): Boolean {
        if (forma.size < 3) return false
        var pos = false; var neg = false
        for (i in forma.indices) {
            val a = forma[i]; val b = forma[(i + 1) % forma.size]
            val cr = (b.x - a.x) * (p.y - a.y) - (b.y - a.y) * (p.x - a.x)
            if (cr > 0f) pos = true else if (cr < 0f) neg = true
        }
        return !(pos && neg)
    }
}

/**
 * La luz con que se pinta un objeto en un sitio del claro: la del cuadro ([v]: el sol o la luna de [CamaraGalia], con su
 * oro por la tarde), apagada por [sombra] (la del roble o la de la cabaña: sin sol directo, con su forma); de noche, la
 * lumbre de la puerta de la cabaña ([lumbre], de 0 a 1, que llega de [haciaLumbre]) por un lado y el [azul] de la noche
 * por el otro, de arriba **[Aproximación]**. Las normales van en los ejes del cuadro: x a la derecha, y arriba, z al fondo.
 */
internal class LuzObjGalia(val v: VistaGalia, val sombra: Float, val lumbre: Float, haciaLumbre: V3, val azul: Float) {
    val hl: V3 = PiezasObjGalia.norma(haciaLumbre)
    val ha: V3 = PiezasObjGalia.norma(V3(if (hl.x >= 0f) -0.85f else 0.85f, 0.6f, -0.35f))
    val noche: Float get() = v.noche

    /** Lo que marca aquí el sol (o la luna), de 0 a 1: nada en la sombra. */
    val sol: Float = v.sol.fuerza * (1f - sombra)

    /** Hacia dónde está la luz que manda: la lumbre de noche, si llega; si no, el sol, el azul o el cielo. */
    val principal: V3 = when {
        lumbre > 0.2f -> hl
        sol > 0.08f -> v.sol.dir
        azul > 0.15f -> ha
        else -> PiezasObjGalia.norma(V3(0.35f, 0.85f, -0.4f))
    }

    /** El color [color] de una cara con la normal [n]. */
    fun c(color: Color, n: V3): Color {
        val base = if (sombra < 0.01f) v.cara(color, n) else lerp(v.cara(color, n), v.caraEnSombra(color, n), sombra.coerceIn(0f, 1f))
        val u = PiezasObjGalia.norma(n)
        var r = base
        if (lumbre > 0.01f) r = v.alumbrado(r, color, lumbre * (0.18f + 0.82f * PiezasObjGalia.punto(u, hl).coerceAtLeast(0f)))
        if (azul > 0.01f) {
            val k = azul * PiezasObjGalia.punto(u, ha).coerceAtLeast(0f)
            if (k > 0.01f) r = lerp(r, frio(color), (0.55f * k).coerceIn(0f, 1f))
        }
        return r
    }

    /** El color de la luna sobre algo de color [c]: frío y apagado. */
    private fun frio(c: Color): Color {
        val l = ColorGalia.LUNA
        val f = lerp(Color(c.red * l.red, c.green * l.green, c.blue * l.blue), l, 0.12f)
        return Color(f.red * 0.6f, f.green * 0.64f, f.blue * 0.76f)
    }

    /** Cuánto brilla un metal con la normal [n] (de 0 a 1): donde la cara refleja la luz que manda hacia quien mira. */
    fun brilla(n: V3): Float {
        val u = PiezasObjGalia.norma(n); val p = principal
        val mitad = PiezasObjGalia.norma(V3(p.x, p.y, p.z - 1f))
        val fuerza = maxOf((0.3f + 0.7f * sol) * (1f - noche), lumbre, 0.55f * azul)
        return PiezasObjGalia.punto(u, mitad).coerceAtLeast(0f).pow(26f) * 0.7f * fuerza.coerceIn(0f, 1f)
    }

    /** El color del brillo: blanco cálido de día, de la lumbre o de la luna de noche. */
    val colorBrillo: Color get() = when {
        lumbre > 0.2f -> lerp(ColorGalia.LUMBRE, Color.White, 0.45f)
        noche > 0.5f -> lerp(ColorGalia.LUNA, Color.White, 0.3f)
        else -> Color(0xFFFFF6DC)
    }

    /** Un metal: su color de cara con su brillo encima. */
    fun metal(color: Color, n: V3, brillo: Float = 1f): Color = lerp(c(color, n), colorBrillo, (brilla(n) * brillo).coerceIn(0f, 1f))
}

/** Un sitio donde se pinta un objeto, en metros: [o] es el origen en el lienzo, [k] las unidades por metro y [ap] cuánto se ve de lo hondo. */
internal class MarcoObjGalia(val o: Offset, val k: Float, val ap: Float) {
    fun q(p: V3): Offset = Offset(o.x + p.x * k, o.y - (p.y + p.z * ap) * k)
    fun q(x: Float, y: Float, z: Float): Offset = q(V3(x, y, z))
}

/** Los colores de los objetos: mezclas de la paleta del cuadro ([ColorGalia]) **[Diseño propio]**. */
internal object ColorObjGalia {
    private val C = ColorGalia
    val ORO = Color(0xFFD6AE4E)                                                  // el de la hoz del muérdago (CosasGalia)
    val ORO_HONDO = lerp(ORO, C.MADERA, 0.45f)
    val BRONCE = lerp(ORO, C.MADERA, 0.3f)
    val BRONCE_VERDE = lerp(lerp(ORO, C.MADERA, 0.4f), C.MUSGO, 0.45f)          // la pátina en lo hondo
    val HIERRO = lerp(C.ROCA, Color(0xFF26282C), 0.5f)
    val HIERRO_CLARO = lerp(C.ROCA, C.PIEDRA, 0.45f)
    val PIEDRA_CLARA = lerp(C.PIEDRA, Color.White, 0.3f)
    val LINO = Color(0xFFE6E0CE)                                                 // el del manto blanco (CosasGalia)
    val CUERO = lerp(C.MADERA, C.BARRO, 0.35f)
    val FRESNO = lerp(lerp(C.PAJA, C.PIEDRA, 0.4f), C.MADERA, 0.25f)
    val RUBIA = lerp(Color(0xFF9E4430), C.BARRO, 0.1f)                          // el rojo de rubia del manto, más naranja que el de Roma
    val VERDE = lerp(C.ROBLE, C.MUERDAGO, 0.32f)
    val GUALDA = lerp(C.PAJA, Color(0xFFDDAA36), 0.55f)                          // el amarillo de la gualda
    val CORAL = lerp(RUBIA, Color(0xFFF2B8A0), 0.3f)
    val CERA = lerp(C.TIERRA_OSC, Color(0xFF1C1814), 0.45f)
    val CUERNO_CLARO = lerp(C.PIEDRA, C.PAJA, 0.62f)
    val CUERNO_OSCURO = lerp(C.MADERA, Color(0xFF1C1814), 0.55f)
    val CENIZA = lerp(C.PIEDRA, C.ROCA, 0.45f)
    val NEGRO = Color(0xFF1C1814)
}

/** Las piezas de dibujo que comparten los chicos y los grandes. */
internal object PiezasObjGalia {
    fun norma(a: V3): V3 { val l = sqrt(a.x * a.x + a.y * a.y + a.z * a.z).coerceAtLeast(1e-5f); return V3(a.x / l, a.y / l, a.z / l) }
    fun punto(a: V3, b: V3): Float = a.x * b.x + a.y * b.y + a.z * b.z
    fun cruz(a: V3, b: V3): V3 = V3(a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x)
    fun Color.a(alfa: Float): Color = copy(alpha = alfa.coerceIn(0f, 1f))

    /**
     * Un tubo a lo largo de [eje] (puntos del lienzo) con sus [radios]: cada tramo, con su degradado de lado a lado (la luz
     * de cada lado según su normal), del color que da [color] a lo largo (0, el principio; 1, el final). Con [metal], su
     * brillo. [hondo] inclina la normal hacia quien mira (0) o hacia arriba (1).
     */
    fun DrawScope.tubo(L: LuzObjGalia, eje: List<Offset>, radios: List<Float>, metal: Float = 0f, hondo: Float = 0.15f, color: (Float) -> Color) {
        val n = eje.size
        if (n < 2) return
        for (i in 0 until n - 1) {
            val a = eje[i]; val b = eje[i + 1]
            val d = b - a; val l = d.getDistance()
            if (l < 0.01f) continue
            val u = Offset(d.x / l, d.y / l); val p = Offset(-u.y, u.x)
            val ra = radios[i]; val rb = radios[i + 1]; val r = (ra + rb) / 2f
            val base = color((i + 0.5f) / (n - 1))
            val frente = norma(V3(0f, hondo, -1f))
            val colores = listOf(-1f, -0.55f, 0f, 0.55f, 1f).map { s ->
                val c = sqrt((1f - s * s).coerceAtLeast(0f))
                val nn = V3(p.x * s + frente.x * c, -p.y * s + frente.y * c, frente.z * c)
                if (metal > 0f) L.metal(base, nn, metal) else L.c(base, nn)
            }
            val e = u * 0.35f
            val forma = poligono(a - e + p * ra, b + e + p * rb, b + e - p * rb, a - e - p * ra)
            val m = (a + b) / 2f
            drawPath(forma, Brush.linearGradient(colores, m - p * r, m + p * r))
        }
    }

    /** Una bola de radio [r] en [c], con su lado de luz hacia la luz que manda y, si es de [metal], su brillo. */
    fun DrawScope.bola(L: LuzObjGalia, c: Offset, r: Float, color: Color, metal: Float = 0f) {
        val p = L.principal
        val luz = if (metal > 0f) L.metal(color, p, metal) else L.c(color, p)
        val medio = L.c(color, V3(0f, 0.3f, -1f)); val sombra = L.c(color, V3(-p.x, -p.y * 0.5f, -0.6f))
        val centro = c + Offset(p.x * r * 0.42f, -p.y * r * 0.42f)
        drawCircle(Brush.radialGradient(listOf(luz, medio, sombra), centro, r * 1.55f), r, c)
        if (metal > 0f) drawCircle(L.colorBrillo.a(0.85f * L.brilla(norma(V3(p.x, p.y, p.z - 1f))) + 0.15f * metal * (1f - L.noche)), r * 0.28f, centro)
    }

    /** Un brillo: un óvalo de la luz que manda. */
    fun DrawScope.brillo(L: LuzObjGalia, c: Offset, rx: Float, ry: Float, fuerza: Float = 0.8f) {
        val a = fuerza * maxOf((0.3f + 0.7f * L.sol) * (1f - L.noche), L.lumbre, 0.5f * L.azul)
        if (a < 0.02f) return
        drawOval(L.colorBrillo.a(a), Offset(c.x - rx, c.y - ry), Size(rx * 2f, ry * 2f))
    }

    /** La sombra de contacto de lo que se apoya: una mancha oscura justo debajo, que está también sin sol. */
    fun DrawScope.contacto(L: LuzObjGalia, c: Offset, rx: Float, ry: Float, fuerza: Float = 0.5f) {
        val col = lerp(L.c(ColorGalia.TIERRA_OSC, V3(0f, 1f, -0.2f)), ColorObjGalia.NEGRO, 0.5f)
        drawOval(Brush.radialGradient(listOf(col.a(fuerza), col.a(fuerza * 0.6f), col.a(0f)), c, maxOf(rx, ry)), Offset(c.x - rx, c.y - ry), Size(rx * 2f, ry * 2f))
    }

    /**
     * La sombra arrojada de unos puntos ([puntos], en metros) sobre el plano de su pie, en [m]: la del sol (o la luna) y, de
     * noche, la de la lumbre hacia el otro lado. La envolvente de las sombras de los puntos, multiplicada.
     */
    fun DrawScope.sombraPlana(L: LuzObjGalia, m: MarcoObjGalia, puntos: List<V3>, fuerza: Float = 0.55f) {
        if (puntos.size < 3) return
        if (L.sol > 0.03f) {
            val d = L.v.sol.dir; val dy = d.y.coerceAtLeast(0.32f)
            val s = puntos.map { m.q(it.x - d.x / dy * it.y, 0f, it.z - d.z / dy * it.y) }
            drawPath(poligono(envolvente(s)), L.v.r.color.a(fuerza * (L.sol / 0.72f).coerceAtMost(1f)), blendMode = BlendMode.Multiply)
        }
        if (L.lumbre > 0.05f) {
            val d = L.hl; val dy = d.y.coerceAtLeast(0.42f)
            val s = puntos.map { m.q(it.x - d.x / dy * it.y, 0f, it.z - d.z / dy * it.y) }
            drawPath(poligono(envolvente(s)), Color(0xFF2A2430).a(0.5f * L.lumbre), blendMode = BlendMode.Multiply)
        }
    }

    /** La sombra arrojada de una línea ([eje], en metros) de grueso [ancho] (en metros), sobre el plano de su pie. */
    fun DrawScope.sombraDeTrazo(L: LuzObjGalia, m: MarcoObjGalia, eje: List<V3>, ancho: Float, fuerza: Float = 0.55f) {
        fun trazo(d: V3, dyMin: Float, color: Color) {
            val dy = d.y.coerceAtLeast(dyMin)
            val s = eje.map { m.q(it.x - d.x / dy * it.y, 0f, it.z - d.z / dy * it.y) }
            drawPath(Path().apply { moveTo(s[0].x, s[0].y); for (q in s.drop(1)) lineTo(q.x, q.y) }, color, style = Stroke((ancho * m.k).coerceAtLeast(0.7f), cap = StrokeCap.Round), blendMode = BlendMode.Multiply)
        }
        if (eje.size < 2) return
        if (L.sol > 0.03f) trazo(L.v.sol.dir, 0.32f, L.v.r.color.a(fuerza * (L.sol / 0.72f).coerceAtMost(1f)))
        if (L.lumbre > 0.05f) trazo(L.hl, 0.42f, Color(0xFF2A2430).a(0.5f * L.lumbre))
    }

    /** Cuando nieva, un poco de nieve encima de algo: un velo blanco de borde blando y unos copos. */
    fun DrawScope.nieveEncima(L: LuzObjGalia, c: Offset, rx: Float, ry: Float) {
        val n = L.v.nieve
        if (n < 0.02f) return
        val blanco = L.c(ColorGalia.NIEVE, V3(0f, 1f, -0.2f))
        drawOval(Brush.radialGradient(listOf(blanco.a(0.85f * n), blanco.a(0.5f * n), blanco.a(0f)), c, maxOf(rx, ry)), Offset(c.x - rx, c.y - ry), Size(rx * 2f, ry * 2f))
        for (i in 0 until 4) drawCircle(blanco.a(0.9f * n), 0.5f, c + Offset(rx * (-0.6f + 0.4f * i), ry * (if (i % 2 == 0) -0.3f else 0.25f)))
    }

    /** Los puntos de un borde cerrado de [n] lados de un óvalo en el plano de [e1] y [e2] (en metros), de centro [c] y radios [ra] y [rb]. */
    fun ovalo(c: V3, e1: V3, e2: V3, ra: Float, rb: Float, n: Int = 28, potencia: Float = 1f): List<V3> = (0 until n).map { i ->
        val a = 6.2832f * i / n
        val cs = kotlin.math.cos(a); val sn = kotlin.math.sin(a)
        val x = Math.copySign(Math.abs(cs).toDouble().pow(potencia.toDouble()), cs.toDouble()).toFloat()
        val y = Math.copySign(Math.abs(sn).toDouble().pow(potencia.toDouble()), sn.toDouble()).toFloat()
        c + e1 * (x * ra) + e2 * (y * rb)
    }
}
