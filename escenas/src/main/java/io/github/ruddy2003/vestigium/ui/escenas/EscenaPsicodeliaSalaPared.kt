package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Uno de los redondeles de luz de la pared: su centro (a lo largo y en alto), su radio en metros, lo que lleva dentro y cuánto alumbra. */
internal class DiscoSala(val a: Float, val h: Float, val r: Float, val vidrio: VidrioSala, val tintas: TintasVidrio, val k: Float, val agua: Float)

/**
 * La pared de las luces líquidas. Para que se lea como **luz** y no como papel pintado: cada proyector deja un **redondel**, el del
 * vidrio de reloj, con su orilla y lo de fuera oscuro; la luz **se dobla** en el techo; las pilastras y la cornisa se ven **a través**
 * de ella, con su canto en sombra; lo que hay delante (los altavoces, la barandilla) la corta; y por el aire va su haz ([HacesSala]).
 */
internal object ParedSala {
    /** Los redondeles de esta hora: el del otro proyector, detrás y cortado por el marco, y el de esta mesa, entero y dominante. */
    fun discosDe(v: VistaSala): List<DiscoSala> { val l = v.liquido; val f = l.fuerza
        return buildList {
            if (v.otra) { if (!l.solo) add(DiscoSala(6.8f, 3.2f, 5f, l.otro, LiquidosSala.FRIO, (0.85f - 0.3f * l.ralea) * f, 0.9f)); add(DiscoSala(-4.6f, 2.9f, 5.3f, l.mesa, LiquidosSala.CALIDO, f, 0.9f)) }
            else { if (!l.solo) add(DiscoSala(4.5f, 2.6f, 3.5f, l.otro, LiquidosSala.FRIO, (0.9f - 0.3f * l.ralea) * f, 0.9f)); add(DiscoSala(-3.6f, 2.4f, 3.75f, l.mesa, LiquidosSala.CALIDO, f, 0.9f)) }
        }
    }

    /** Un punto del redondel [d], en la sala: en la pared o, si se sale por arriba, doblado hacia el techo. */
    private fun donde(r: RecintoSala, d: DiscoSala, x: Float, y: Float): V3 { val a = d.a + d.r * x; val h = d.h + d.r * y
        return if (h > r.techo) V3(a, r.techo, r.pared - (h - r.techo)) else V3(a, h, r.pared) }
    fun mapa(r: RecintoSala, d: DiscoSala): (Float, Float) -> Offset = { x, y -> CamaraSala.p(donde(r, d, x, y)) }
    fun orilla(r: RecintoSala, d: DiscoSala, k: Float = 1f): List<Offset> = (0 until 80).map { val g = (2.0 * PI * it / 80).toFloat(); CamaraSala.p(donde(r, d, k * cos(g), k * sin(g))) }
    fun redondel(r: RecintoSala, d: DiscoSala, k: Float = 1f): Path = poligono(orilla(r, d, k))
    fun radio(r: RecintoSala, d: DiscoSala): Float = d.r * CamaraSala.k(V3(d.a, d.h, r.pared))

    /** Lo más oscuro de la proyección: la sombra del agua. */
    val NOCHE = Color(0xFF120A16)

    /** La proyección: los redondeles, y encima el relieve de la pared, que se ve a través de la luz. */
    fun DrawScope.proyeccion(v: VistaSala) {
        if (v.tinta) { with(TintaSala) { bandas(v) }; return }
        for (d in v.discos) {
            val o = CamaraSala.p(V3(d.a, d.h, v.r.pared)); val u = radio(v.r, d); val m = mapa(v.r, d); val forma = redondel(v.r, d); val suyo = lerp(d.tintas.cuerpo[1], d.tintas.agua, 0.4f)
            // Las noches de `humo`, el resplandor se abre más. La pared de alrededor recibe algo de lo que rebota; la orilla del redondel es limpia pero blanda, con un hilo de dos colores (la lente no los junta).
            val ancho = if (v.humo) 1.3f else 1f; with(v) { derrame(o, u * 1.5f * ancho, u * 1.45f * ancho, suyo, 0.2f * ancho * d.k) }
            for ((w, a) in listOf(0.1f to 0.16f, 0.05f to 0.22f)) drawPath(forma, lerp(NOCHE, d.tintas.agua, d.k).copy(alpha = a), style = Stroke(u * w * ancho * ancho))
            clipPath(forma) { with(LiquidosSala) { quieto(d.vidrio, d.tintas, forma, m, u, d.k, NOCHE, d.agua) } }
            drawPath(redondel(v.r, d, 0.985f), lerp(d.tintas.otra[0], Color.White, 0.2f).copy(alpha = 0.3f * d.k), style = Stroke(1.1f)); drawPath(redondel(v.r, d, 1.006f), lerp(d.tintas.ascua[0], Color.White, 0.1f).copy(alpha = 0.26f * d.k), style = Stroke(0.8f))
            with(v) { derrame(m(d.vidrio.cuerpo[0].x, d.vidrio.cuerpo[0].y), u * 0.8f * ancho, u * 0.8f * ancho, d.tintas.cuerpo[0], 0.2f * d.k) }
        }
        // Al abrir, la luz de la sala aún lava lo que se proyecta.
        if (v.abriendo > 0f) for (d in v.discos) drawPath(redondel(v.r, d), ColorSala.DE_SALA.copy(alpha = 0.16f * v.abriendo))
        relieve(v)
    }

    /** Las pilastras, la cornisa y el doblez del techo a través de la luz: el canto de cada cosa, en sombra, y el lado que mira al proyector, más claro. */
    fun DrawScope.relieve(v: VistaSala) {
        val r = v.r; val z = r.pared; val luz = Color(0xFFFFE0EE)
        fun franja(x0: Float, x1: Float, y0: Float, y1: Float, a: Float, color: Color = NOCHE) = drawPath(poligono(CamaraSala.p(x0, y0, z), CamaraSala.p(x1, y0, z), CamaraSala.p(x1, y1, z), CamaraSala.p(x0, y1, z)), color.copy(alpha = a))
        // El techo recibe la luz de refilón: se apaga conforme se dobla.
        drawPath(poligono(CamaraSala.p(-9f, r.techo, z), CamaraSala.p(9f, r.techo, z), CamaraSala.p(9f, r.techo, z - 3f), CamaraSala.p(-9f, r.techo, z - 3f)), NOCHE.copy(alpha = 0.5f))
        if (r.otra) { for (i in -3..3) franja(3.1f * i, 3.1f * i + 0.12f, r.pista, r.techo, 0.4f); return }
        val y1 = r.techo - CORNISA
        franja(-8f, 9f, r.techo - 0.2f, r.techo, 0.42f); franja(-8f, 9f, y1, y1 + 0.16f, 0.46f); franja(-8f, 9f, y1 + 0.16f, r.techo - 0.2f, 0.1f, luz)
        for (x in PILASTRAS) { franja(x, x + ANCHO_PILASTRA, r.pista, y1, 0.1f, luz); franja(x - 0.16f, x, r.pista, y1, 0.55f); franja(x + ANCHO_PILASTRA, x + ANCHO_PILASTRA + 0.08f, r.pista, y1, 0.24f)
            for (i in 1..2) franja(x + 0.26f * i - 0.03f, x + 0.26f * i + 0.03f, r.pista, y1 - 0.5f, 0.26f); franja(x - 0.08f, x + ANCHO_PILASTRA + 0.08f, y1 - 0.44f, y1 - 0.36f, 0.4f); franja(x - 0.12f, x + ANCHO_PILASTRA + 0.12f, y1 - 0.12f, y1, 0.34f) }
    }
    /** Dónde están las pilastras de la pared larga, lo que miden de ancho y lo que baja la cornisa. */
    val PILASTRAS = listOf(-10.4f, -6.35f, -2.3f, 1.75f, 5.8f)
    const val ANCHO_PILASTRA = 0.78f
    const val CORNISA = 0.85f

    /** Lo que hay delante de la proyección, para que lo que se mueve no lo pise: la torre de altavoces y el retroproyector con su cabeza y su brazo. */
    fun delante(v: VistaSala): Path = Path().apply {
        val c = EscenarioSala.torreDeLaDerecha(v.r); val p = CamaraSala.p(c); val k = CamaraSala.k(c); addRect(Rect(p.x - 0.56f * k, CamaraSala.p(c.x, c.y + EscenarioSala.ALTO_TORRE, c.z).y - 1f, p.x + 0.62f * k, p.y + 6f))
        addPath(AparatoSala.silueta())
    }
}

/** Los haces por el aire de la sala, con su bruma y su polvo: el de esta mesa, de la cabeza del aparato a la pared; el del otro proyector, desde fuera del cuadro; y los de los focos. */
internal object HacesSala {
    fun DrawScope.haces(v: VistaSala) {
        if (v.tinta) return
        val bruma = (0.8f + (if (v.humo) 0.35f else 0f) - 0.25f * v.abriendo) * (0.7f + 0.3f * v.gente)
        for (d in v.discos) {
            val propio = d.vidrio === v.liquido.mesa; val orilla = ParedSala.orilla(v.r, d, 0.97f); val m = ParedSala.mapa(v.r, d)
            val de = if (propio) AparatoSala.ESPEJO else CamaraSala.p(V3(3.4f, 1.7f, 3.1f)); val a = bruma * v.liquido.fuerza * (if (propio) 1f else 0.6f)
            haz(de, orilla, if (propio) lerp(ColorSala.PLATINA, d.tintas.cuerpo[0], 0.35f) else d.tintas.otra[0], 0.8f * a)
            // Dentro, los rayos de cada color: lo que en el vidrio es una masa, en el aire es un haz teñido.
            val masas = listOf(d.vidrio.cuerpo to d.tintas.cuerpo[0], d.vidrio.ascua to d.tintas.ascua[0]).filter { it.first.isNotEmpty() }
            for ((gotas, color) in masas) { val l = LiquidosSala.contornos(gotas).maxByOrNull { it.size } ?: continue; val g = LiquidosSala.removido(d.vidrio, m); haz(de, l.map { g(it.x, it.y) }, color, (if (gotas === d.vidrio.cuerpo) 0.36f else 0.16f) * a) }
            if (propio) polvo(v, de, orilla, a)
        }
        if (v.fEscena > 0.1f) for ((foco, color, hx) in listOf(Triple(VistaSala.focoFrio(v.r), ColorSala.FOCO_FRIO, 0.62f), Triple(VistaSala.focoCalido(v.r), ColorSala.FOCO_CALIDO, 0.36f)))
            haz(CamaraSala.p(foco), EscenarioSala.charco(v.r, hx, 1.35f), color, 0.3f * bruma * v.fEscena)
    }

    /**
     * Las noches de `humo`, una capa baja y tibia, a la altura de la barandilla, que se queda quieta sobre la pista y en la que se hunden el pie
     * del escenario y la puerta: tres bancos, cada uno con su lomo ondulado y un poco más claro, que se deshacen hacia abajo.
     */
    fun DrawScope.humareda(v: VistaSala) = with(v) {
        if (!humo || tinta) return@with
        val az = m.azar("humareda"); val tono = lerp(Color(0xFFC08A70), ColorSala.DE_LA_PISTA, 0.2f); val claro = lerp(tono, ColorSala.PLATINA, 0.35f); val f = 0.55f + 0.45f * gente
        for (y0 in floatArrayOf(136f, 147f, 158f)) {
            val fases = FloatArray(3) { az.entre(0f, 6.28f) }
            val lomera: Color = claro.copy(alpha = 0.1f * f); val medio: Color = lerp(claro, tono, 0.4f).copy(alpha = 0.22f * f)
            val tinte: Brush = Brush.verticalGradient(0f to lomera, 0.36f to medio, 1f to tono.copy(alpha = 0f), startY = y0 - 6f, endY = y0 + 34f)
            // Dos veces el mismo lomo, una más abajo: el borde queda blando sin desenfocar nada.
            for (k in -1..1 step 2) { val banco = Path(); banco.moveTo(24f, y0 + 34f); for (i in 0..32) { val x = 24f + 11.4f * i; banco.lineTo(x, y0 + 1.6f * k + lomo(x, fases)) }; banco.lineTo(390f, y0 + 34f); banco.close(); drawPath(banco, tinte) }
        }
        for (i in 0..3) { val q = Offset(70f + 84f * i + az.entre(-14f, 14f), 152f + az.entre(-8f, 10f)); derrame(q, az.entre(40f, 56f), az.entre(8f, 12f), claro, 0.24f * f) }
    }

    private fun lomo(x: Float, fases: FloatArray): Float { val a: Float = 4.2f * sin(x / 31f + fases[0]); val b: Float = 2.6f * sin(x / 13.5f + fases[1]); val c: Float = 1.2f * sin(x / 7f + fases[2]); return 0.012f * (x - 150f) + a + b + c }

    /** La misma bruma, que se cuela entre los balaustres y se arrastra por las tablas de la galería. */
    fun DrawScope.lenguas(v: VistaSala) = with(v) {
        if (!humo || tinta) return@with
        val az = m.azar("lenguas"); val tono = lerp(Color(0xFFC08A70), ColorSala.DE_LA_PISTA, 0.35f)
        for (i in 0..7) { val x = 66f + 17f * i + az.entre(-5f, 5f); val q = Offset(x, 203f + 0.19f * (x - 60f) + az.entre(0f, 12f)); val rx = az.entre(20f, 34f); val ry = az.entre(4f, 7f)
            scale(rx / ry, 1f, q) { drawCircle(Brush.radialGradient(0f to tono.copy(alpha = 0.42f), 0.55f to tono.copy(alpha = 0.2f), 1f to tono.copy(alpha = 0f), center = q, radius = ry), ry, q) } }
    }

    /** Un haz: del punto [de] a la mancha de luz de esa [orilla], más denso junto a la luz, con sus dos cantos algo más claros. */
    private fun DrawScope.haz(de: Offset, orilla: List<Offset>, color: Color, alfa: Float) {
        val todo = envolvente(orilla + de); val i = todo.indexOfFirst { (it - de).getDistance() < 0.01f }; val m = orilla.reduce { a, b -> a + b } / orilla.size.toFloat(); val largo = (m - de).getDistance() * 1.35f
        fun tinte(k: Float) = Brush.radialGradient(0f to color.copy(alpha = (k * alfa).coerceIn(0f, 1f)), 0.2f to color.copy(alpha = (0.7f * k * alfa).coerceIn(0f, 1f)), 0.5f to color.copy(alpha = (0.4f * k * alfa).coerceIn(0f, 1f)), 0.8f to color.copy(alpha = (0.16f * k * alfa).coerceIn(0f, 1f)), 1f to color.copy(alpha = 0f), center = de, radius = largo)
        drawPath(poligono(todo), tinte(1f), blendMode = BlendMode.Plus)
        if (i < 0) return
        for (q in listOf(todo[(i + 1) % todo.size], todo[(i + todo.size - 1) % todo.size])) drawLine(tinte(0.8f), de, q, 1f, blendMode = BlendMode.Plus)
    }

    /** El polvo y el humo que se ven al cruzar el haz: motas quietas, más claras cuanto más cerca del aparato. */
    private fun DrawScope.polvo(v: VistaSala, de: Offset, orilla: List<Offset>, a: Float) {
        val az = v.m.azar("polvo"); for (i in 0..54) { val q = orilla[(az.real() * orilla.size).toInt().coerceAtMost(orilla.size - 1)]; val t = 0.08f + 0.86f * az.real() * az.real(); val c = de + (q - de) * t + Offset(6f * (az.real() - 0.5f), 6f * (az.real() - 0.5f)) * t
            drawCircle(ColorSala.PLATINA.copy(alpha = (0.6f * (1f - 0.8f * t) * a).coerceIn(0f, 1f)), 0.35f + 0.45f * az.real(), c, blendMode = BlendMode.Plus) }
    }
}
