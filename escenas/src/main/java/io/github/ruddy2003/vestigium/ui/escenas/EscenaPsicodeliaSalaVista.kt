package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.anios.NochesDeSala
import io.github.ruddy2003.vestigium.vidas.anios.SalaDeDavid
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

/**
 * Una luz de la sala: dónde está, su color, su fuerza, a qué distancia pierde la mitad y cuánto envuelve (0, un punto; 1, llega a todas las
 * caras). Un foco apunta [hacia] un sitio y fuera de su cono apenas alumbra.
 */
internal class LuzSala(val en: V3, val color: Color, val fuerza: Float, val alcance: Float, val envuelve: Float = 0.12f, val hacia: V3? = null) {
    /** Lo que llega en la dirección [d], de [dist] metros, que va de lo alumbrado a la luz. */
    fun cono(d: V3, dist: Float): Float { val h = hacia ?: return 1f; val c = -CamaraSala.porPunto(d, h) / dist; val t = ((c - 0.78f) / 0.16f).coerceIn(0f, 1f); return 0.05f + 0.95f * t * t * (3f - 2f * t) }
}

/**
 * Lo que se calcula una vez por dibujo: qué sala es, cuánta noche lleva y cómo se pinta una cara según dónde está y hacia dónde mira.
 *
 * **La lógica de la luz** del primer plano es una sola: la platina de la mesa da el lado claro y tira la sombra; la pared, lejos y
 * detrás, pone un filo de color a contraluz ([filo]). El escenario tiene la suya: dos focos. Lo demás es penumbra cálida.
 */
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
    /** Cuánta gente hay abajo, de 0 a 1: poca al abrir; de 22 a 24, llena; al final, la mitad. */
    val gente = (0.22f + 0.78f * ((h - 20.2f) / 1.6f).coerceIn(0f, 1f)) * (1f - 0.55f * ((h - 24.5f) / 1.4f).coerceIn(0f, 1f))
    /** Cuánto alumbran la pared, el escenario y la platina. */
    val fPared = 1f - 0.22f * abriendo - 0.2f * ralea
    val fEscena = 1f - 0.72f * abriendo - 0.5f * ralea
    val fSala = 0.95f * abriendo + 0.4f * ralea
    val fPlatina = 1f - 0.1f * abriendo
    val carteles = m.arco("carteles")
    /** Si ya conoce a Ellen, que es quien hace las luces (18 jun 1966 en su historia), y si ya le ha ayudado con los frascos (23 sep 1967). */
    val ellen = NochesDeSala.desde(m.ficha, "conoce_ellen")
    val ayudante = NochesDeSala.desde(m.ficha, "sutter_ellen")
    /** Lo que pasa hoy en la sala, según el cuento: uno de los días de [NochesDeSala.EN_LA_SALA], o nada. */
    val dia: String? = m.ficha.especiales.map { it.dia.id }.firstOrNull { it in NochesDeSala.EN_LA_SALA }
    /** Las luces de la pared esta hora: lo que hay en el vidrio de la mesa y en el del otro proyector. */
    val liquido = LiquidoSala(m.semilla("sala", h.toInt()), fPared, humo, solo = abriendo > 0.45f, ralea = ralea, traga = dia == "luces_ellen")
    val discos: List<DiscoSala> = ParedSala.discosDe(this)
    /** Lo que hay delante de la proyección, para que lo que se mueve no lo pise. */
    val delante: Path by lazy { ParedSala.delante(this) }

    val luces: List<LuzSala> = listOf(
        // La platina, desde dentro del aparato, y la luz que la cabeza deja caer alrededor.
        LuzSala(V3(PROY.x, PROY_ALTO + 0.04f, PROY.z), ColorSala.PLATINA, 1.1f * fPlatina, 0.42f, 0.16f),
        LuzSala(V3(PROY.x, CABEZA - 0.04f, PROY.z), ColorSala.PLATINA, 1.55f * fPlatina, 2.4f, 0.12f),
        // Lo que devuelve la mesa hacia quien mira: por eso el aparato no se queda negro.
        LuzSala(V3(PROY.x - 0.2f, MESA - 0.05f, 1.15f), ColorSala.PLATINA, 0.32f * fPlatina, 0.7f, 0.3f),
        LuzSala(V3(-2f, 2.4f, r.pared - 1.4f), ColorSala.DE_LA_PARED, 0.42f * fPared, if (otra) 6f else 4.6f, 0.2f),
        LuzSala(focoFrio(r), ColorSala.FOCO_FRIO, (if (otra) 6.4f else 3.6f) * fEscena, 3.4f, 0.12f, CamaraSala.unidad(EscenarioSala.centro(r, 0.62f) - focoFrio(r))),
        LuzSala(focoCalido(r), ColorSala.FOCO_CALIDO, (if (otra) 5.8f else 3.2f) * fEscena, 3.2f, 0.12f, CamaraSala.unidad(EscenarioSala.centro(r, 0.36f) - focoCalido(r))),
        // La gente: una claridad que sube de la pista y da en lo que mira hacia abajo o hacia la sala.
        LuzSala(V3(-3f, r.pista - 0.6f, 8f), ColorSala.DE_LA_PISTA, 0.9f * gente * fPared, 2.6f, 0.2f),
        LuzSala(V3(-4f, r.techo - 1f, 8f), ColorSala.DE_SALA, 1.15f * fSala, 9f, 0.5f),
    ).filter { it.fuerza > 0.02f }

    private val fondoDeLuz = lerp(ColorSala.PENUMBRA, lerp(ColorSala.PENUMBRA, ColorSala.DE_SALA, 0.6f), abriendo)

    /** El color de una cara [propio] que está en [w] y mira hacia [n]: la penumbra y lo que le llega de cada luz. */
    fun c(w: V3, propio: Color, n: V3, sombra: Float = 0f): Color {
        var rojo = propio.red * fondoDeLuz.red * AMBIENTE; var verde = propio.green * fondoDeLuz.green * AMBIENTE; var azul = propio.blue * fondoDeLuz.blue * AMBIENTE
        for (f in luces) {
            val d = f.en - w; val dist = CamaraSala.largo(d).coerceAtLeast(0.15f)
            val lam = (f.envuelve + (1f - f.envuelve) * CamaraSala.porPunto(n, d) / dist).coerceIn(0f, 1f) * f.cono(d, dist)
            val q = f.fuerza * lam / (1f + (dist / f.alcance) * (dist / f.alcance)) * (1f - sombra)
            rojo += propio.red * f.color.red * q; verde += propio.green * f.color.green * q; azul += propio.blue * f.color.blue * q
        }
        val c = Color(tope(rojo), tope(verde), tope(azul), propio.alpha)
        return if (tinta) TintaSala.plancha(c, propio) else c
    }
    private fun tope(x: Float): Float = if (x <= 0.62f) x.coerceAtLeast(0f) else 0.62f + 0.36f * (1f - exp(-(x - 0.62f) / 0.36f))

    /** El filo de color que la pared deja a contraluz en lo que está de este lado, y el tibio de la platina. */
    val filo: Color = ColorSala.DE_LA_PARED.copy(alpha = (0.75f * fPared).coerceIn(0f, 1f))
    val filoTibio: Color = ColorSala.PLATINA.copy(alpha = 0.6f * fPlatina)

    // ---------------------------------------------------------------- Caras y cuerpos

    /** Una cara plana, con el degradado de lo que le llega a cada extremo: de [a] a [b], dos de sus puntos. */
    fun DrawScope.cara(puntos: List<V3>, propio: Color, n: V3, a: V3 = puntos.first(), b: V3 = puntos[puntos.size / 2], sombra: Float = 0f) {
        val forma = poligono(puntos.map { CamaraSala.p(it) })
        if (tinta) { drawPath(forma, c(medio(puntos), propio, n, sombra)); return }
        val paradas = Array(5) { i -> val t = i / 4f; t to c(a + (b - a) * t, propio, n, sombra) }
        val p0 = CamaraSala.p(a); val p1 = CamaraSala.p(b)
        if ((p1 - p0).getDistance() < 1f) drawPath(forma, paradas[2].second) else drawPath(forma, Brush.linearGradient(*paradas, start = p0, end = p1))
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
        else if (c.y > CamaraSala.OJO) cara(listOf(q(-a, -b, 0f), q(a, -b, 0f), q(a, b, 0f), q(-a, b, 0f)), propio, CamaraSala.ABAJO)
    }

    /** Un cuerpo redondo de pie en [c], de radio [radio] y [alto] metros: el lado de cada luz, y su tapa. */
    fun DrawScope.redondo(c: V3, radio: Float, alto: Float, propio: Color, tapa: Color = propio, arriba: Float = radio) {
        val p0 = CamaraSala.p(c); val k = CamaraSala.k(c); val p1 = CamaraSala.p(V3(c.x, c.y + alto, c.z)); val y1 = p1.y; val panza = ((CamaraSala.OJO - c.y) / CamaraSala.hondo(c)).coerceIn(0f, 0.8f)
        val x0 = p0.x - radio * k; val x1 = p0.x + radio * k; val w = c + V3(0f, alto / 2f, 0f)
        val forma = Path().apply { moveTo(x0, p0.y); cubicTo(x0, p0.y + 1.3f * radio * k * panza, x1, p0.y + 1.3f * radio * k * panza, x1, p0.y); lineTo(p0.x + arriba * k, y1); lineTo(p0.x - arriba * k, y1); close() }
        if (tinta) drawPath(forma, c(w, propio, CamaraSala.ATRAS)) else drawPath(forma, Brush.horizontalGradient(0f to c(w, propio, V3(-0.95f, 0f, -0.3f)), 0.3f to c(w, propio, V3(-0.5f, 0f, -0.87f)), 0.7f to c(w, propio, V3(0.5f, 0f, -0.87f)), 1f to c(w, propio, V3(0.95f, 0f, -0.3f)), startX = x0, endX = x1))
        if (c.y + alto < CamaraSala.OJO) drawPath(rueda(V3(c.x, c.y + alto, c.z), arriba), c(w + V3(0f, alto / 2f, 0f), tapa, CamaraSala.ARRIBA))
    }

    /** Un disco acostado, visto con la cámara. */
    fun rueda(c: V3, radio: Float, n: Int = 24): Path = poligono((0 until n).map { val g = (2.0 * PI * it / n).toFloat(); CamaraSala.p(c.x + radio * cos(g), c.y, c.z + radio * sin(g)) })

    private fun medio(l: List<V3>): V3 { var s = V3(0f, 0f, 0f); for (q in l) s = s + q; return s * (1f / l.size) }

    /** Una claridad que se suma, de borde blando: lo que derrama una luz en una superficie. En tinta no hay derrames. */
    fun DrawScope.derrame(q: Offset, rx: Float, ry: Float, color: Color, alfa: Float) {
        if (tinta || alfa <= 0.004f || rx <= 0f || ry <= 0f) return; val a = alfa.coerceIn(0f, 1f)
        scale(rx / ry, 1f, q) { drawCircle(Brush.radialGradient(0f to color.copy(alpha = a), 0.45f to color.copy(alpha = 0.46f * a), 0.75f to color.copy(alpha = 0.12f * a), 1f to color.copy(alpha = 0f), center = q, radius = ry), ry, q, blendMode = BlendMode.Plus) }
    }

    /** Una sombra de borde blando, acostada en una superficie. En tinta no hay. */
    fun DrawScope.apaga(q: Offset, rx: Float, ry: Float, alfa: Float) {
        if (tinta) return
        scale(rx / ry, 1f, q) { drawCircle(Brush.radialGradient(0f to SOMBRA.copy(alpha = alfa), 0.55f to SOMBRA.copy(alpha = 0.7f * alfa), 1f to SOMBRA.copy(alpha = 0f), center = q, radius = ry), ry, q) }
    }

    companion object {
        /** Lo que alumbra la penumbra. */
        private const val AMBIENTE = 0.42f
        val SOMBRA = Color(0xFF120A0C)
        /** La mesa, sobre la tarima, y el retroproyector: dónde está, y la altura de su platina y de su cabeza. */
        const val MESA = CamaraSala.TARIMA + 0.74f
        val PROY = V3(0.18f, MESA, 2.16f)
        const val PROY_ALTO = MESA + 0.21f
        const val CABEZA = MESA + 0.69f
        val TODO = Size(ANCHO, ALTO)
        /** Los dos focos del escenario, colgados del techo. */
        fun focoFrio(r: RecintoSala) = if (r.otra) V3(-13f, 5.6f, 18.4f) else V3(-9.6f, 4.5f, 12.4f)
        fun focoCalido(r: RecintoSala) = if (r.otra) V3(-8.6f, 5.6f, 18.4f) else V3(-6.2f, 4.5f, 12.6f)
    }
}
