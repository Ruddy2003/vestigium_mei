package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.curva
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * El primer plano: **la mesa de las luces**. Un papel de estraza manchado, el retroproyector con su platina encendida (lo más claro del
 * cuadro), su brazo y su cabeza de espejo, el vidrio de reloj con el mismo aceite que se ve en la pared, otros dos vidrios, los frascos
 * de tinta, la rueda de color y un trapo. La luz sale de la platina: cada cosa tiene claro el lado que la mira y tira su sombra hacia fuera.
 */
internal object MesaSala {
    private const val Y = VistaSala.MESA
    private val PROY = VistaSala.PROY
    private const val X0 = -0.52f
    private const val Z1 = 2.72f
    /** Dónde va el objeto del día: en la mesa, a la izquierda del retroproyector, a un palmo de la luz. */
    val OBJETO = V3(-0.27f, Y, 2.12f)

    fun DrawScope.mesa(v: VistaSala) = with(v) {
        // La sombra de la mesa en el suelo, las patas y el tablero.
        val s = poligono(CamaraSala.p(X0 - 0.42f, 0f, 1.2f), CamaraSala.p(X0 - 0.3f, 0f, Z1 + 0.2f), CamaraSala.p(1.2f, 0f, Z1 + 0.35f), CamaraSala.p(1.2f, 0f, 1.2f))
        if (tinta) drawPath(s, ColorPsicodelia.NEGRO) else { drawPath(s, ParedSala.NOCHE.copy(alpha = 0.35f), style = Stroke(9f)); drawPath(s, ParedSala.NOCHE.copy(alpha = 0.62f)) }
        for ((x, z) in listOf(X0 + 0.05f to Z1 - 0.06f, X0 + 0.05f to 1.55f)) caja(V3(x, 0f, z), 0.055f, Y, 0.055f, ColorSala.MADERA)
        cara(listOf(V3(X0, Y - 0.05f, 1.2f), V3(X0, Y - 0.05f, Z1), V3(X0, Y, Z1), V3(X0, Y, 1.2f)), ColorSala.MADERA, V3(-0.7f, 0.2f, -0.7f))
        cara(listOf(V3(X0, Y, 1.2f), V3(1.7f, Y, 1.2f), V3(1.7f, Y, Z1), V3(X0, Y, Z1)), ColorSala.MADERA, CamaraSala.ARRIBA, V3(X0, Y, 2f), V3(PROY.x, Y, 2f))
        papel(v)
        sombras(v)
        frasco(v, V3(-0.3f, Y, 2.55f), 0.055f, 0.17f, Color(0xFFE2408E)); frasco(v, V3(-0.12f, Y, 2.6f), 0.045f, 0.13f, Color(0xFF5E6CF0)); frasco(v, V3(0.44f, Y, 2.42f), 0.06f, 0.19f, Color(0xFFF26B3C)); frasco(v, V3(0.72f, Y, 2.2f), 0.05f, 0.14f, Color(0xFFC9CC54))
        rueda(v)
        bulto(v)
        retroproyector(v)
        vidrioSuelto(v, V3(-0.3f, Y + 0.012f, 1.74f), 0.115f, listOf(Color(0xFF9FB0FF), Color(0xFF4F5CE6), Color(0xFF2A2296)))
        trapo(v)
    }

    private val FRENTE = Color(0xFF8A6A94)

    /** El papel que cubre la mesa, crema, con los redondeles que dejan los vidrios y las gotas de tinta. */
    private fun DrawScope.papel(v: VistaSala) = with(v) {
        val y = Y + 0.004f; val hoja = listOf(V3(X0 + 0.05f, y, 1.3f), V3(1.6f, y, 1.25f), V3(1.6f, y, Z1 - 0.07f), V3(X0 + 0.07f, y, Z1 - 0.05f)); cara(hoja, ColorSala.PAPEL, CamaraSala.ARRIBA, V3(X0, y, 1.9f), V3(PROY.x - 0.1f, y, 1.95f))
        clipPath(poligono(hoja.map { CamaraSala.p(it) })) {
            val o = CamaraSala.p(PROY.x, y, PROY.z); derrame(o, 70f, 28f, ColorSala.PLATINA, 0.34f * fPlatina)
            for ((x, z, color) in listOf(Triple(-0.36f, 1.98f, Color(0xFFD23A86)), Triple(-0.06f, 2.42f, Color(0xFF4C58D8)), Triple(-0.42f, 2.4f, Color(0xFFE0663C)))) drawPath(rueda(V3(x, y, z), 0.09f), c(V3(x, y, z), lerp(ColorSala.PAPEL, color, 0.6f), CamaraSala.ARRIBA), style = Stroke(1.8f))
            // Hacia nosotros y hacia la esquina, la mesa se va apagando.
            if (!tinta) { drawRect(Brush.verticalGradient(listOf(FRENTE.copy(alpha = 0f), FRENTE.copy(alpha = 0.42f)), startY = 252f, endY = 288f), size = VistaSala.TODO); drawRect(Brush.horizontalGradient(listOf(FRENTE.copy(alpha = 0f), FRENTE.copy(alpha = 0.3f)), startX = 330f, endX = 384f), size = VistaSala.TODO) }
        }
    }

    /** Las sombras de lo que hay en la mesa: desde la platina, hacia fuera. */
    private fun DrawScope.sombras(v: VistaSala) = with(v) {
        if (tinta) return@with
        val y = Y + 0.006f
        for ((q, ancho, largo) in listOf(Triple(V3(-0.3f, y, 2.55f), 0.055f, 0.36f), Triple(V3(-0.12f, y, 2.6f), 0.045f, 0.3f), Triple(V3(0.44f, y, 2.42f), 0.06f, 0.4f), Triple(V3(0.72f, y, 2.2f), 0.05f, 0.4f), Triple(OBJETO + V3(0f, 0.006f, 0f), 0.13f, 0.42f))) {
            val d = V3(q.x - PROY.x, 0f, q.z - PROY.z); val l = CamaraSala.largo(d); val u = d * (1f / l); val t = V3(-u.z, 0f, u.x)
            val forma = poligono(listOf(q + t * ancho, q - t * ancho, q + u * largo - t * (ancho * 1.5f), q + u * largo + t * (ancho * 1.5f)).map { CamaraSala.p(it) })
            val a = CamaraSala.p(q); val b = CamaraSala.p(q + u * largo); drawPath(forma, Brush.linearGradient(listOf(Color(0xFF3A2350).copy(alpha = 0.7f), Color(0xFF3A2350).copy(alpha = 0f)), a, b))
        }
        // La del propio aparato: el charco oscuro de su base.
        drawPath(poligono(CamaraSala.p(PROY.x - 0.25f, y, PROY.z - 0.24f), CamaraSala.p(PROY.x + 0.7f, y, PROY.z - 0.36f), CamaraSala.p(PROY.x + 0.7f, y, PROY.z + 0.3f), CamaraSala.p(PROY.x - 0.2f, y, PROY.z + 0.24f)), Color(0xFF3A2350).copy(alpha = 0.45f))
    }

    private fun DrawScope.frasco(v: VistaSala, c: V3, radio: Float, alto: Float, tinte: Color) = with(v) {
        redondo(c, radio, alto * 0.72f, tinte, arriba = radio * 0.9f); redondo(c + V3(0f, alto * 0.7f, 0f), radio * 0.5f, alto * 0.3f, ColorSala.APARATO, ColorSala.TELA)
        // La luz lo atraviesa: la tinta se enciende por el lado de la platina.
        if (!tinta) { val p = CamaraSala.p(c + V3(0f, alto * 0.34f, 0f)); val k = CamaraSala.k(c); val lado = if (c.x < PROY.x) 1f else -1f; derrame(p + Offset(lado * radio * k * 0.35f, 0f), radio * k * 0.75f, alto * k * 0.42f, lerp(tinte, ColorSala.PLATINA, 0.3f), 0.75f) }
    }

    /** La rueda de color, de pie detrás: gajos de gelatina en un aro. */
    private fun DrawScope.rueda(v: VistaSala) = with(v) {
        val c = V3(0.52f, Y + 0.22f, 2.6f); val k = CamaraSala.k(c); val o = CamaraSala.p(c); val gajos = listOf(Color(0xFFE2408E), Color(0xFFF26B3C), Color(0xFF6A78F6), Color(0xFF9A4FE0))
        drawLine(c(c, ColorSala.METAL, CamaraSala.ATRAS), o, CamaraSala.p(c.x, Y, c.z), 2f); fun q(g: Double, r: Float) = o + Offset((0.86f * r * k * cos(g)).toFloat(), (r * k * sin(g)).toFloat())
        for (i in 0..3) drawPath(poligono(listOf(o) + (0..8).map { q(i * PI / 2 + 0.4 + it * PI / 16, 0.2f) }), c(c, gajos[i], CamaraSala.ATRAS)); drawPath(poligono((0 until 32).map { q(it * PI / 16, 0.205f) }), c(c, ColorSala.METAL, CamaraSala.ATRAS), style = Stroke(1.6f))
    }

    /** El sitio del objeto del día: en esta fase, un bulto del tamaño de uno de ellos. */
    private fun DrawScope.bulto(v: VistaSala) = with(v) { redondo(OBJETO, 0.125f, 0.15f, ColorSala.PAPEL, arriba = 0.1f) }

    private fun DrawScope.vidrioSuelto(v: VistaSala, c: V3, radio: Float, tonos: List<Color>) = with(v) {
        val o = CamaraSala.p(c); val u = radio * CamaraSala.k(c); val borde = rueda(c, radio)
        drawPath(borde, c(c, lerp(ColorSala.VIDRIO, tonos[1], 0.55f), CamaraSala.ARRIBA)); drawPath(rueda(c + V3(0.02f, 0f, 0.01f), radio * 0.6f), c(c, tonos[0], CamaraSala.ARRIBA)); drawPath(rueda(c + V3(-0.03f, 0f, -0.02f), radio * 0.24f), c(c, tonos[2], CamaraSala.ARRIBA))
        drawPath(borde, (if (tinta) ColorPsicodelia.PAPEL else lerp(ColorSala.VIDRIO, Color.White, 0.5f)).copy(alpha = 0.8f), style = Stroke(1.1f)); derrame(o + Offset(0.4f * u, -0.1f * u), 0.3f * u, 0.1f * u, Color.White, 0.6f)
    }

    private fun DrawScope.trapo(v: VistaSala) = with(v) {
        val y = Y + 0.02f; val c = V3(-0.02f, y, 1.6f); val g = listOf(0.13f, 0.1f, 0.14f, 0.1f, 0.13f, 0.09f, 0.12f, 0.11f); val forma = curvaCerrada(g.mapIndexed { i, r -> val a = 2.0 * PI * i / g.size; CamaraSala.p(c.x + (r * cos(a)).toFloat(), y, c.z + (0.8 * r * sin(a)).toFloat()) })
        drawPath(forma, c(c, ColorSala.PARCHE, V3(-0.4f, 0.8f, 0.2f))); val o = CamaraSala.p(c); clipPath(forma) { for ((dx, color) in listOf(-16f to Color(0xFFD23A86), 8f to Color(0xFF4C58D8), 22f to Color(0xFFE0663C))) drawPath(rueda(CamaraSala.suelo(o + Offset(dx, 1f), y), 0.045f), c(c, lerp(ColorSala.PARCHE, color, 0.7f), CamaraSala.ARRIBA)) }
    }
    private fun curvaCerrada(p: List<Offset>): Path = curva(p + p[0])

    // ---------------------------------------------------------------- El retroproyector

    const val PLATINA = VistaSala.PROY_ALTO
    /** El vidrio de reloj sobre la platina: su centro y su radio, en metros. */
    val VIDRIO = V3(PROY.x, PLATINA + 0.025f, PROY.z)
    const val RADIO = 0.15f
    private const val GIRO = 18f

    /** Un punto del vidrio de la mesa: el mismo dibujo de la pared, acostado. */
    val mapa: (Float, Float) -> Offset = { x, y -> CamaraSala.p(VIDRIO.x + RADIO * x, VIDRIO.y, VIDRIO.z + RADIO * y) }
    val radio: Float get() = RADIO * CamaraSala.k(VIDRIO)

    private fun DrawScope.retroproyector(v: VistaSala) = with(v) {
        val alto = PLATINA - Y; val a = ColorSala.PROYECTOR
        caja(PROY, 0.42f, alto, 0.4f, a, GIRO, lerp(a, ColorSala.METAL, 0.4f))
        // Las rejillas del costado, por donde se escapa la luz de la lámpara.
        val s = sin(Math.toRadians(GIRO.toDouble())).toFloat(); val co = cos(Math.toRadians(GIRO.toDouble())).toFloat(); fun q(x: Float, z: Float, y: Float) = CamaraSala.p(PROY.x + x * co - z * s, Y + y, PROY.z + x * s + z * co)
        for (i in 0..3) { val x = -0.14f + 0.06f * i; val r = poligono(q(x, -0.203f, 0.05f), q(x + 0.03f, -0.203f, 0.05f), q(x + 0.03f, -0.203f, 0.13f), q(x, -0.203f, 0.13f)); drawPath(r, if (tinta) ColorPsicodelia.PAPEL else lerp(ColorSala.DE_SALA, ColorSala.PLATINA, 0.5f)); }
        derrame(q(-0.05f, -0.2f, 0.09f), 26f, 13f, ColorSala.DE_SALA, 0.35f)
        // La platina: el cristal encendido; encima, el vidrio de reloj con el aceite.
        val y = alto + 0.004f; val cristal = poligono(q(-0.175f, -0.165f, y), q(0.175f, -0.165f, y), q(0.175f, 0.165f, y), q(-0.175f, 0.165f, y))
        drawPath(cristal, if (tinta) ColorPsicodelia.PAPEL else lerp(ColorSala.PLATINA, Color.White, 0.55f)); derrame(CamaraSala.p(VIDRIO), 46f, 20f, ColorSala.PLATINA, 0.55f * fPlatina)
        val redondo = rueda(VIDRIO, RADIO, 40); if (tinta) with(TintaSala) { vidrio(v, redondo) } else clipPath(redondo) { with(LiquidosSala) { quieto(liquido.mesa, EN_LA_MESA, redondo, mapa, radio, 1f, Color(0xFF7A2A5C), lejos = false) } }
        brazo(v)
    }

    /** El contorno de la cabeza, el espejo y el brazo, para no pintar encima lo que se mueve detrás. */
    fun silueta(): Path = Path().apply {
        val h = VistaSala.CABEZA; val k = CamaraSala.k(PROY); val q = CamaraSala.p(PROY.x, h, PROY.z); val pie = CamaraSala.p(PROY.x + 0.24f, h, PROY.z + 0.12f)
        addPath(poligono(esquinas().map { CamaraSala.p(it) })); addRect(Rect(q.x - 0.085f * k, q.y - 0.02f * k, q.x + 0.085f * k, q.y + 0.13f * k)); addRect(Rect(q.x, q.y - 0.02f * k, pie.x + 0.04f * k, q.y + 0.07f * k)); addRect(Rect(pie.x - 0.04f * k, pie.y - 0.02f * k, pie.x + 0.04f * k, 220f))
    }
    private fun esquinas(): List<V3> { val g = Math.toRadians(GIRO.toDouble()); val s = sin(g).toFloat(); val co = cos(g).toFloat()
        return listOf(-0.088f to -0.085f, 0.088f to -0.085f, 0.088f to 0.085f, -0.088f to 0.085f).map { (x, l) -> V3(PROY.x + x * co - 0.72f * l * s, VistaSala.CABEZA + 0.065f + 0.7f * l, PROY.z + x * s + 0.72f * l * co) } }

    /** La columna de luz que sube de la platina a la cabeza, el brazo y la cabeza con su espejo. */
    private fun DrawScope.brazo(v: VistaSala) = with(v) {
        val h = VistaSala.CABEZA; val cabeza = CamaraSala.p(PROY.x, h - 0.05f, PROY.z); val k = CamaraSala.k(PROY); val o = CamaraSala.p(VIDRIO)
        if (!tinta) { // La base es la orilla de acá del vidrio: así la luz lo cubre entero, tenue, y se sigue viendo lo que hay dentro.
            val orilla = (0..16).map { mapa(1.06f * cos(PI.toFloat() * (1f + it / 16f)), 1.06f * sin(PI.toFloat() * (1f + it / 16f))) }
            val cono = poligono(orilla + listOf(Offset(cabeza.x + 0.05f * k, cabeza.y), Offset(cabeza.x - 0.05f * k, cabeza.y)))
            drawPath(cono, Brush.verticalGradient(0f to ColorSala.PLATINA.copy(alpha = 0.42f), 0.5f to ColorSala.PLATINA.copy(alpha = 0.2f), 0.86f to ColorSala.PLATINA.copy(alpha = 0.26f), 1f to ColorSala.PLATINA.copy(alpha = 0.06f), startY = cabeza.y, endY = o.y + 0.06f * k), blendMode = BlendMode.Plus) }
        // El brazo sale de la esquina de atrás, a la derecha.
        val pie = V3(PROY.x + 0.24f, Y, PROY.z + 0.12f); val claro = c(pie + V3(-0.1f, 0.5f, 0f), ColorSala.METAL, V3(-0.95f, -0.2f, -0.2f)); val oscuro = c(pie + V3(0f, 0.5f, 0f), ColorSala.APARATO, V3(0.5f, 0f, -0.8f))
        val p0 = CamaraSala.p(pie + V3(0f, 0.12f, 0f)); val p1 = CamaraSala.p(pie + V3(0f, h - Y - 0.02f, 0f)); drawLine(oscuro, p0, p1, 0.045f * k, StrokeCap.Square); drawLine(claro, p0 + Offset(-0.016f * k, 0f), p1 + Offset(-0.016f * k, 0f), 0.01f * k)
        val q = CamaraSala.p(PROY.x, h - 0.02f, PROY.z); drawLine(oscuro, p1, q, 0.045f * k, StrokeCap.Round); drawLine(claro, p1 + Offset(0f, 0.016f * k), q + Offset(0f, 0.016f * k), 0.01f * k)
        // La cabeza: la lente abajo, encendida por dentro, y encima el espejo inclinado, que se ve por detrás: manda la luz a la pared.
        redondo(V3(PROY.x, h - 0.09f, PROY.z), 0.075f, 0.1f, ColorSala.PROYECTOR, ColorSala.PLATINA); if (!tinta) derrame(cabeza + Offset(0f, 0.045f * k), 0.1f * k, 0.035f * k, Color.White, 0.85f)
        val espejo = esquinas(); val forma = poligono(espejo.map { CamaraSala.p(it) }); derrame(forma.getBounds().center + Offset(-3f, -5f), 26f, 20f, ColorSala.PLATINA, 0.85f * fPlatina)
        cara(espejo, ColorSala.PROYECTOR, V3(0f, 0.7f, -0.7f)); drawPath(forma, if (tinta) ColorPsicodelia.PAPEL else lerp(ColorSala.PLATINA, Color.White, 0.5f), style = Stroke(1.2f))
    }

    /** El aceite visto al trasluz, encima de la platina: los mismos colores, aclarados por el blanco de abajo. */
    val EN_LA_MESA = TintasVidrio(Color(0xFFB9A6F4), Color(0xFF7A62D0), listOf(Color(0xFFFFB3D4), Color(0xFFFF5CA6), Color(0xFFC42C84)), listOf(Color(0xFFC6D0FF), Color(0xFF7C8AFF), Color(0xFF4A48CC)),
        listOf(Color(0xFFFFD9A8), Color(0xFFFF8A55), Color(0xFFD8483E)), listOf(Color(0xFFFFFFE8), Color(0xFFF1F5A0), Color(0xFFD8DC70)), listOf(Color(0xFFFFB08A), Color(0xFFF46A54), Color(0xFFB03450)))
}
