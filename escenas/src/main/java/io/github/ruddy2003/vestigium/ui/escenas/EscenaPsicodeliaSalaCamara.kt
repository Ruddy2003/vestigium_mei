package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.anios.NochesDeSala
import io.github.ruddy2003.vestigium.vidas.anios.SalaDeDavid
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * La paleta de la sala de baile, corta y escrita aquí entera. La sala es **casi negra, violeta**; el color lo ponen las luces: en
 * la pared, el **magenta** con el corazón **bermellón** y la otra célula **ultramar**, con el **amarillo verdoso del aceite** solo
 * en lo más chico (el núcleo y alguna gota); en el escenario, el **azul** de los focos; en la mesa, el **blanco tibio** de la
 * platina, que es lo más claro del cuadro. Las cosas del primer plano van en grises, crema y pocos colores de ropa.
 */
internal object ColorSala {
    // Lo que da luz
    val PLATINA = Color(0xFFFFE7BD)
    val DE_LA_PARED = Color(0xFFC24C8C)
    val FOCO_FRIO = Color(0xFF5E8CFF)
    val FOCO_CALIDO = Color(0xFFFF7A52)
    val DE_SALA = Color(0xFFFFB469)
    val DE_LA_CALLE = Color(0xFF8FB6C8)
    val PILOTO = Color(0xFFFF4A3A)
    // La sala
    val PENUMBRA = Color(0xFF443B66)
    val PARED = Color(0xFF372736)
    val TECHO = Color(0xFF2E2636)
    val PINTURA = Color(0xFFB9AC9C)
    val TABLAS = Color(0xFF66728A)
    val TARIMA = Color(0xFF6E5A54)
    val NAVE = Color(0xFF5A5C6A)
    // El escenario y la mesa
    val APARATO = Color(0xFF3A3740)
    val TELA = Color(0xFF7A7480)
    val METAL = Color(0xFFB4BAC0)
    val PLATILLO = Color(0xFFD8B25A)
    val PARCHE = Color(0xFFE6DDCC)
    val PAPEL = Color(0xFFEFE4CE)
    val PROYECTOR = Color(0xFF7E8C8E)
    val MADERA = Color(0xFFA47E58)
    val VIDRIO = Color(0xFFBFD2D0)
    // La ropa de la barandilla
    val ANTE = Color(0xFFB98348)
    val MARINO = Color(0xFF4A5E8E)
    val OLIVA = Color(0xFF7E8A52)
    val GRANATE = Color(0xFF9A3E4E)
    val BUFANDA = Color(0xFFE9C65C)
    /** El amarillo verdoso del aceite: lo único que se acerca al limón de la luz negra, y siempre en poca superficie. */
    val ACEITE = Color(0xFFD6E27A)
}

/**
 * Desde dónde se mira la sala **[Diseño propio]**: de pie en el brazo largo de la galería, detrás y a la izquierda de la mesa de
 * las luces, con los ojos a [OJO] metros de sus tablas. Los ejes son los de la sala, en metros: x hacia la derecha a lo largo de la
 * pared de enfrente, y hacia arriba desde las tablas de la galería, z hacia esa pared. Se mira **girado [RUMBO] grados a la
 * izquierda**, hacia el rincón del escenario: la pared de la proyección queda en tres cuartos y se aleja hacia la izquierda.
 *
 * Que la galería fuera una L por dos de los lados y que el escenario estuviera en alto, en un rincón, consta (ver el informe de la
 * tanda); las distancias van acortadas para que quepan las dos cosas. **[Aproximación]**
 */
internal object CamaraSala {
    const val H = 95f
    const val F = 300f
    const val CX = 190f
    const val OJO = 1.6f
    private const val RUMBO = 22.0
    private val SEN = sin(Math.toRadians(RUMBO)).toFloat()
    private val COS = cos(Math.toRadians(RUMBO)).toFloat()

    fun hondo(w: V3): Float = (w.z * COS - w.x * SEN)
    fun p(w: V3): Offset { val z = hondo(w).coerceAtLeast(0.3f); return Offset(CX + F * (w.x * COS + w.z * SEN) / z, H + F * (OJO - w.y) / z) }
    fun p(x: Float, y: Float, z: Float): Offset = p(V3(x, y, z))
    /** Cuántas unidades del lienzo mide un metro en [w]. */
    fun k(w: V3): Float = F / hondo(w).coerceAtLeast(0.3f)
    /** El punto del suelo de la galería (a la altura [y]) que cae en [q]. */
    fun suelo(q: Offset, y: Float = 0f): V3 {
        val z = F * (OJO - y) / (q.y - H).coerceAtLeast(20f); val x = (q.x - CX) * z / F
        return V3(x * COS - z * SEN, y, x * SEN + z * COS)
    }
    fun seVe(a: V3, n: V3): Boolean = n.x * -a.x + n.y * (OJO - a.y) + n.z * -a.z > 0f

    fun porPunto(a: V3, b: V3) = a.x * b.x + a.y * b.y + a.z * b.z
    fun largo(a: V3) = sqrt(porPunto(a, a))

    val ATRAS = V3(0f, 0f, -1f)
    val DERECHA = V3(1f, 0f, 0f)
    val IZQUIERDA = V3(-1f, 0f, 0f)
    val ARRIBA = V3(0f, 1f, 0f)
    val ABAJO = V3(0f, -1f, 0f)
}

/** Las medidas de la sala de alrededor, en metros: la de la calle Sutter o, desde que cierra, una de las que quedan, más grande y más pelada. */
internal class RecintoSala(val otra: Boolean) {
    /** La pared de la proyección, la del fondo del escenario, el techo y el suelo de baile. */
    val pared = if (otra) 17.5f else 10.5f
    val fondo = if (otra) -12.5f else -7.9f
    val techo = if (otra) 6.9f else 4.9f
    val pista = -2.4f
    /** El escenario: el rincón que ocupa y su altura. */
    val tablado = if (otra) -1f else -0.55f
    val escX = if (otra) -5.8f else -3.4f
    val escZ = if (otra) 13f else 6.9f
    /** La barandilla, al borde de la galería. */
    val borde = 3.4f
    val pasamanos = 0.95f
}

/** Una luz de la sala: dónde está, su color, su fuerza, a qué distancia pierde la mitad y cuánto envuelve (0, un punto; 1, llega a todas las caras). */
internal class LuzSala(val en: V3, val color: Color, val fuerza: Float, val alcance: Float, val envuelve: Float = 0.12f)

/** Lo que se calcula una vez por dibujo: qué sala es, cuánta noche lleva y cómo se pinta una cara según dónde está y hacia dónde mira. */
internal class VistaSala(val m: Momento) {
    val otra = SalaPsicodelia.sala(m) == SalaDeDavid.OTRA
    val r = RecintoSala(otra)
    val clima: Clima = m.ficha.clima
    val lluvia = clima == Clima.LLUVIA || clima == Clima.TORMENTA
    val humo = EscenaPsicodelia.deHumo(m)
    val tinta = EscenaPsicodelia.deTinta(m)
    /** Las horas de la noche, seguidas: de 20 a 26. */
    val h: Float = m.hora.toFloat().let { if (it < 12f) it + 24f else it }
    /** Cuánto queda encendida la luz de la sala (al abrir) y cuánto han raleado las luces (al final), de 0 a 1. */
    val abriendo = ((21f - h) / 1f).coerceIn(0f, 1f)
    val ralea = ((h - 25f) / 0.66f).coerceIn(0f, 1f)
    val llena = (1f - abriendo) * (1f - ralea)
    /** Cuánto alumbran la pared, el escenario y la platina. */
    val fPared = 1f - 0.1f * abriendo - 0.15f * ralea
    val fEscena = 1f - 0.8f * abriendo - 0.55f * ralea
    val fSala = 0.75f * abriendo + 0.34f * ralea
    val fPlatina = 1f - 0.12f * abriendo
    val carteles = m.arco("carteles")
    /** Si ya conoce a Ellen, que es quien hace las luces (18 jun 1966 en su historia): desde entonces, el orden de los colores está pintado en la tapa de la caja. */
    val ellen = NochesDeSala.desde(m.ficha, "conoce_ellen")
    /** Las luces de la pared esta hora: lo que hay en el vidrio de la mesa y en el del otro proyector. */
    val liquido = LiquidoSala(m.semilla("sala", h.toInt()), fPared, humo, solo = abriendo > 0.45f, ralea = ralea)

    val luces: List<LuzSala> = listOf(
        LuzSala(V3(PROY.x, PROY_ALTO + 0.03f, PROY.z), ColorSala.PLATINA, 1.1f * fPlatina, 0.48f, 0.2f),
        // El papel de la mesa devuelve la luz hacia arriba y hacia quien mira: por eso el aparato no se queda negro.
        LuzSala(V3(PROY.x - 0.25f, MESA - 0.1f, 1.1f), lerp(ColorSala.PLATINA, ColorSala.DE_LA_PARED, 0.35f), 0.5f * fPlatina, 0.9f, 0.35f),
        LuzSala(V3(PROY.x, CABEZA, PROY.z), ColorSala.PLATINA, 1.4f * fPlatina, 1.85f, 0.24f),
        LuzSala(V3(-2.4f, 2.6f, r.pared - 0.4f), ColorSala.DE_LA_PARED, 0.85f * fPared * (1f - 0.45f * abriendo), if (otra) 7f else 6f, 0.26f),
        LuzSala(V3(r.fondo + 1.2f, r.techo - 0.5f, r.escZ - 0.4f), ColorSala.FOCO_FRIO, 2.6f * fEscena, 3.4f, 0.3f),
        LuzSala(V3(r.escX + 0.7f, r.techo - 0.5f, r.escZ - 0.6f), ColorSala.FOCO_CALIDO, 1.3f * fEscena, 2.8f, 0.2f),
        LuzSala(V3(-2f, 3.6f, 5f), ColorSala.DE_SALA, 1.5f * fSala, 6f, 0.45f),
    ).filter { it.fuerza > 0.02f }

    private val fondoDeLuz = lerp(ColorSala.PENUMBRA, lerp(ColorSala.PENUMBRA, ColorSala.DE_SALA, 0.5f), abriendo)

    /** El color de una cara [propio] que está en [w] y mira hacia [n]: la penumbra violeta y lo que le llega de cada luz. */
    fun c(w: V3, propio: Color, n: V3, sombra: Float = 0f): Color {
        var rojo = propio.red * fondoDeLuz.red * AMBIENTE; var verde = propio.green * fondoDeLuz.green * AMBIENTE; var azul = propio.blue * fondoDeLuz.blue * AMBIENTE
        for (f in luces) {
            val d = f.en - w; val dist = CamaraSala.largo(d).coerceAtLeast(0.15f)
            val lam = (f.envuelve + (1f - f.envuelve) * CamaraSala.porPunto(n, d) / dist).coerceIn(0f, 1f)
            val q = f.fuerza * lam / (1f + (dist / f.alcance) * (dist / f.alcance)) * (1f - sombra)
            rojo += propio.red * f.color.red * q; verde += propio.green * f.color.green * q; azul += propio.blue * f.color.blue * q
        }
        val c = Color(tope(rojo), tope(verde), tope(azul), propio.alpha)
        return if (tinta) TintaSala.plancha(c, propio) else c
    }

    private fun tope(x: Float): Float = if (x <= 0.62f) x.coerceAtLeast(0f) else 0.62f + 0.36f * (1f - exp(-(x - 0.62f) / 0.36f))

    // ---------------------------------------------------------------- Caras y cuerpos

    /** Una cara plana, con el degradado de lo que le llega a cada extremo: de [a] a [b], dos de sus puntos. */
    fun DrawScope.cara(puntos: List<V3>, propio: Color, n: V3, a: V3 = puntos.first(), b: V3 = puntos[puntos.size / 2], sombra: Float = 0f) {
        val forma = poligono(puntos.map { CamaraSala.p(it) })
        if (tinta) { drawPath(forma, c(medio(puntos), propio, n, sombra)); return }
        val paradas = Array(4) { i -> val t = i / 3f; t to c(a + (b - a) * t, propio, n, sombra) }
        val p0 = CamaraSala.p(a); val p1 = CamaraSala.p(b)
        if ((p1 - p0).getDistance() < 1f) drawPath(forma, paradas[1].second) else drawPath(forma, Brush.linearGradient(*paradas, start = p0, end = p1))
    }

    /** Una caja de pie en [c] (su centro, abajo), de [ancho] × [alto] × [hondo] metros, girada [giro] grados: sus caras a la vista. */
    fun DrawScope.caja(c: V3, ancho: Float, alto: Float, hondo: Float, propio: Color, giro: Float = 0f, tapa: Color = propio) {
        val s = sin(Math.toRadians(giro.toDouble())).toFloat(); val co = cos(Math.toRadians(giro.toDouble())).toFloat()
        fun q(x: Float, z: Float, y: Float) = V3(c.x + x * co - z * s, c.y + y, c.z + x * s + z * co)
        val a = ancho / 2f; val b = hondo / 2f
        val lados = listOf(Triple(-a to -b, a to -b, V3(s, 0f, -co)), Triple(a to -b, a to b, V3(co, 0f, s)), Triple(a to b, -a to b, V3(-s, 0f, co)), Triple(-a to b, -a to -b, V3(-co, 0f, -s)))
        for ((p0, p1, n) in lados) if (CamaraSala.seVe(q(p0.first, p0.second, 0f), n))
            cara(listOf(q(p0.first, p0.second, 0f), q(p1.first, p1.second, 0f), q(p1.first, p1.second, alto), q(p0.first, p0.second, alto)), propio, n)
        if (c.y + alto < CamaraSala.OJO) cara(listOf(q(-a, -b, alto), q(a, -b, alto), q(a, b, alto), q(-a, b, alto)), tapa, CamaraSala.ARRIBA)
    }

    /** Un cuerpo redondo de pie en [c], de radio [radio] y [alto] metros: el lado de cada luz, y su tapa. */
    fun DrawScope.redondo(c: V3, radio: Float, alto: Float, propio: Color, tapa: Color = propio, arriba: Float = radio) {
        val p0 = CamaraSala.p(c); val k = CamaraSala.k(c); val y1 = CamaraSala.p(V3(c.x, c.y + alto, c.z)).y
        val x0 = p0.x - radio * k; val x1 = p0.x + radio * k; val w = c + V3(0f, alto / 2f, 0f)
        val forma = Path().apply { moveTo(x0, p0.y); cubicTo(x0, p0.y + radio * k * 0.34f, x1, p0.y + radio * k * 0.34f, x1, p0.y); lineTo(p0.x + arriba * k, y1); lineTo(p0.x - arriba * k, y1); close() }
        if (tinta) drawPath(forma, c(w, propio, CamaraSala.ATRAS)) else drawPath(forma, Brush.horizontalGradient(0f to c(w, propio, V3(-0.95f, 0f, -0.3f)), 0.3f to c(w, propio, V3(-0.5f, 0f, -0.87f)), 0.7f to c(w, propio, V3(0.5f, 0f, -0.87f)), 1f to c(w, propio, V3(0.95f, 0f, -0.3f)), startX = x0, endX = x1))
        drawPath(rueda(V3(c.x, c.y + alto, c.z), arriba), c(w + V3(0f, alto / 2f, 0f), tapa, CamaraSala.ARRIBA))
    }

    /** Un disco acostado, visto con la cámara. */
    fun rueda(c: V3, radio: Float, n: Int = 24): Path = poligono((0 until n).map { val g = (2.0 * PI * it / n).toFloat(); CamaraSala.p(c.x + radio * cos(g), c.y, c.z + radio * sin(g)) })

    private fun medio(l: List<V3>): V3 { var s = V3(0f, 0f, 0f); for (q in l) s = s + q; return s * (1f / l.size) }

    /** Una claridad que se suma, de borde blando: lo que derrama una luz en una superficie. En tinta no hay derrames. */
    fun DrawScope.derrame(q: Offset, rx: Float, ry: Float, color: Color, alfa: Float) { if (!tinta) with(PiezasSalaPsicodelia) { suma(q, rx, ry, color, alfa) } }

    companion object {
        /** Lo que alumbra la penumbra. */
        private const val AMBIENTE = 0.62f
        /** El retroproyector: dónde está en la mesa, la altura de la mesa, la de su platina y la de su cabeza. */
        const val MESA = 0.74f
        val PROY = V3(0.08f, MESA, 1.95f)
        const val PROY_ALTO = 0.95f
        const val CABEZA = 1.52f
        val TODO = Size(io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO, io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO)
    }
}
