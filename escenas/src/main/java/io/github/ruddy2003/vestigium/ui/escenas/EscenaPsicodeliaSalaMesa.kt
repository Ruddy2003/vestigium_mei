package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.curva
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * El primer plano: **la mesa de las luces**, en su tarima. Un tablero con un hule gastado y manchado de tinta (en tono medio: lo claro es la
 * platina, no la mesa); a la derecha, el retroproyector ([AparatoSala]); detrás de él, los frascos de tinta con su cuentagotas en el tapón;
 * delante, dos vidrios de reloj con lo que queda de la mezcla anterior, un cuentagotas suelto y el trapo. A la izquierda del aparato queda
 * libre el sitio del objeto del día. La luz sale de la platina: cada cosa tiene claro el lado que la mira y tira su sombra hacia fuera.
 */
internal object MesaSala {
    private const val Y = VistaSala.MESA
    private val PROY = VistaSala.PROY
    const val X0 = -0.6f
    const val Z1 = 2.72f
    /** Dónde va el objeto del día: en la mesa, a la izquierda del retroproyector, a un palmo de la luz. */
    val OBJETO = V3(-0.3f, Y, 2.26f)

    fun DrawScope.mesa(v: VistaSala) = with(v) {
        val t = CamaraSala.TARIMA
        // La sombra de la mesa en la tarima, las patas, el canto y el tablero.
        val s = poligono(CamaraSala.p(X0 - 0.3f, t, 1.2f), CamaraSala.p(X0 - 0.16f, t, Z1 + 0.16f), CamaraSala.p(1.4f, t, Z1 + 0.3f), CamaraSala.p(1.4f, t, 1.2f))
        if (tinta) drawPath(s, ColorPsicodelia.NEGRO) else { drawPath(s, VistaSala.SOMBRA.copy(alpha = 0.3f), style = Stroke(12f)); drawPath(s, VistaSala.SOMBRA.copy(alpha = 0.72f)) }
        for ((x, z) in listOf(X0 + 0.05f to Z1 - 0.06f, X0 + 0.05f to 1.5f)) caja(V3(x, t, z), 0.06f, Y - t, 0.06f, ColorSala.MADERA)
        cara(listOf(V3(X0 + 0.02f, Y - 0.12f, 1.1f), V3(X0 + 0.02f, Y - 0.12f, Z1), V3(X0 + 0.02f, Y - 0.03f, Z1), V3(X0 + 0.02f, Y - 0.03f, 1.1f)), ColorSala.MADERA, V3(-0.8f, 0.1f, -0.6f), sombra = 0.3f)
        tablero(v); with(DiasSala) { huellas(v) }; sombras(v)
        if (ayudante) for (f in LOS_DE_DAVID) frasco(v, f)
        with(AparatoSala) { retroproyector(v) }
        vidrioSuelto(v, V3(-0.4f, Y + 0.012f, 1.76f), 0.095f, ColorSala.AZUL, RESTO); vidrioSuelto(v, V3(-0.2f, Y + 0.012f, 1.645f), 0.085f, ColorSala.ROJO, RESTO_2)
        with(ObjetosSala) { objeto(v) }
        trapo(v); cuentagotas(v); frascos(v)
    }

    /** El tablero: el hule, con el borde vuelto, los redondeles que dejan los vidrios, las gotas y los churretes de tinta. */
    private fun DrawScope.tablero(v: VistaSala) = with(v) {
        val hoja = listOf(V3(X0, Y, 1.1f), V3(1.9f, Y, 1.1f), V3(1.9f, Y, Z1), V3(X0, Y, Z1)); cara(hoja, ColorSala.HULE, CamaraSala.ARRIBA, V3(X0, Y, 2.1f), V3(PROY.x, Y, 2.1f), sombra = 0.14f)
        cara(listOf(V3(X0, Y - 0.035f, 1.1f), V3(X0, Y - 0.035f, Z1), V3(X0, Y, Z1), V3(X0, Y, 1.1f)), lerp(ColorSala.HULE, ColorSala.MADERA, 0.5f), V3(-0.75f, 0.35f, -0.55f))
        val az = Azar(Semilla.de("psicodelia", "sala", "manchas")); fun mancha(w: V3, color: Color, a: Float) = c(w, lerp(ColorSala.HULE, color, a), CamaraSala.ARRIBA)
        clipPath(poligono(hoja.map { CamaraSala.p(it) })) {
            // La luz de la platina, que se derrama alrededor del aparato.
            derrame(CamaraSala.p(PROY.x - 0.05f, Y, PROY.z), 92f, 36f, ColorSala.PLATINA, 0.3f * fPlatina)
            for ((x, z, color) in listOf(Triple(-0.17f, 1.92f, ColorSala.NARANJA), Triple(-0.47f, 2.02f, ColorSala.ROJO), Triple(-0.4f, 2.5f, ColorSala.AZUL), Triple(-0.52f, 1.72f, ColorSala.VERDE)).take(if (ellen) 4 else 1)) drawPath(rueda(V3(x, Y + 0.002f, z), 0.085f), mancha(V3(x, Y, z), color, 0.6f), style = Stroke(1.4f))
            for (i in 0..(if (ellen) 16 else 5)) { val w = V3(az.entre(X0 + 0.04f, 0.1f), Y + 0.002f, az.entre(1.6f, 2.66f)); drawPath(rueda(w, az.entre(0.004f, 0.016f), 10), mancha(w, listOf(ColorSala.ROJO, ColorSala.AZUL, ColorSala.NARANJA, ColorSala.VERDE)[i % 4], 0.75f)) }
            // Un churrete que nadie limpió, y los dobleces del hule.
            if (ellen) drawPath(curva(listOf(-0.56f to 2.3f, -0.5f to 2.22f, -0.52f to 2.1f, -0.44f to 1.98f).map { (x, z) -> CamaraSala.p(x, Y + 0.002f, z) }), mancha(V3(-0.5f, Y, 2.1f), ColorSala.ROJO, 0.55f), style = Stroke(2f, cap = StrokeCap.Round))
            if (!tinta) for (x in listOf(-0.24f, 0.42f)) drawLine(VistaSala.SOMBRA.copy(alpha = 0.2f), CamaraSala.p(x, Y, 1.2f), CamaraSala.p(x, Y, Z1), 0.9f)
        }
        drawLine(if (tinta) ColorPsicodelia.PAPEL else c(V3(X0, Y, 2.1f), Color.White, V3(0.35f, 0.9f, 0f)).copy(alpha = 0.7f), CamaraSala.p(X0, Y, 1.3f), CamaraSala.p(X0, Y, Z1), 0.8f); drawLine(if (tinta) ColorPsicodelia.PAPEL else filo.copy(alpha = 0.6f * filo.alpha), CamaraSala.p(X0, Y, Z1), CamaraSala.p(1.9f, Y, Z1), 0.8f)
    }

    /** La sombra de algo que está en la mesa: desde la platina, hacia fuera, más ancha y más tenue cuanto más lejos. */
    fun DrawScope.sombraDe(v: VistaSala, o: V3, ancho: Float, largo: Float) = with(v) {
        if (tinta) return@with
        val q = V3(o.x, Y + 0.004f, o.z); val d = V3(q.x - PROY.x, 0f, q.z - PROY.z); val u = d * (1f / CamaraSala.largo(d)); val t = V3(-u.z, 0f, u.x); val a = CamaraSala.p(q); val b = CamaraSala.p(q + u * largo)
        for ((k, alfa) in listOf(1.25f to 0.3f, 0.95f to 0.45f)) drawPath(poligono(listOf(q + t * (ancho * k), q - t * (ancho * k), q + u * largo - t * (ancho * 1.5f * k), q + u * largo + t * (ancho * 1.5f * k)).map { CamaraSala.p(it) }), Brush.linearGradient(listOf(VistaSala.SOMBRA.copy(alpha = alfa), VistaSala.SOMBRA.copy(alpha = 0f)), a, b))
    }
    private fun DrawScope.sombras(v: VistaSala) = with(v) {
        if (tinta) return@with
        val forma = poligono(CamaraSala.p(X0, Y, 1.1f), CamaraSala.p(1.9f, Y, 1.1f), CamaraSala.p(1.9f, Y, Z1), CamaraSala.p(X0, Y, Z1))
        clipPath(forma) {
            for (f in if (ayudante) LOS_DE_DAVID else emptyList()) sombraDe(v, f.en, f.radio, 0.34f)
            // La del propio aparato: el charco oscuro de su base.
            with(AparatoSala) { charcoOscuro() }
        }
    }

    /** Un frasco de tinta, con su tapón de goma y su cuentagotas. */
    private class Frasco(val en: V3, val radio: Float, val alto: Float, val tinte: Color)
    private val FRASCOS = listOf(Frasco(V3(0.26f, Y, 1.87f), 0.043f, 0.17f, ColorSala.ACEITE), Frasco(V3(0.37f, Y, 1.88f), 0.045f, 0.18f, ColorSala.AZUL), Frasco(V3(0.21f, Y, 1.75f), 0.043f, 0.155f, ColorSala.ROJO), Frasco(V3(0.32f, Y, 1.76f), 0.043f, 0.16f, ColorSala.VERDE))
    /** Los que le toca pasar a David desde que la ayuda: una fila por el canto de la mesa, en su orden. */
    private val LOS_DE_DAVID = listOf(ColorSala.ROJO, ColorSala.VERDE, ColorSala.ACEITE, ColorSala.NARANJA).mapIndexed { i, color -> Frasco(V3(-0.535f, Y, 2.2f - 0.1f * i), 0.032f, 0.1f, color) }

    private fun DrawScope.frasco(v: VistaSala, f: Frasco) = with(v) {
        val c = f.en; val k = CamaraSala.k(c); val o = CamaraSala.p(c); val alto = f.alto * k; val u = f.radio * k; val lado = if (c.x < PROY.x) 1f else -1f
        // El vidrio, con los hombros redondos; dentro, la tinta hasta dos tercios.
        fun forma(y0: Float, y1: Float, g: Float) = Path().apply { moveTo(o.x - u * g, o.y - y0); cubicTo(o.x - u * g, o.y - y0 + 0.5f * u, o.x + u * g, o.y - y0 + 0.5f * u, o.x + u * g, o.y - y0); lineTo(o.x + u * g, o.y - y1); cubicTo(o.x + u * g, o.y - y1 - 0.5f * u, o.x + 0.42f * u, o.y - y1 - 0.5f * u, o.x + 0.42f * u, o.y - y1 - 0.9f * u); lineTo(o.x - 0.42f * u, o.y - y1 - 0.9f * u); cubicTo(o.x - 0.42f * u, o.y - y1 - 0.5f * u, o.x - u * g, o.y - y1 - 0.5f * u, o.x - u * g, o.y - y1); close() }
        val hombro = 0.56f * alto; val tono = c(c + V3(0f, 0.05f, 0f), f.tinte, V3(0.4f * lado, 0.1f, -0.9f))
        if (tinta) { val f0 = forma(0f, hombro, 1f); drawPath(f0, ColorPsicodelia.NEGRO, style = Stroke(2.4f)); drawPath(f0, when (f.tinte) { ColorSala.ROJO -> ColorPsicodelia.MAGENTA; ColorSala.ACEITE -> ColorPsicodelia.PAPEL; ColorSala.NARANJA -> ColorPsicodelia.BERMELLON; else -> ColorPsicodelia.ULTRAMAR }) } else {
            val lejos = lerp(tono, VistaSala.SOMBRA, 0.45f); val cerca = lerp(tono, lerp(f.tinte, ColorSala.PLATINA, 0.4f), 0.55f * fPlatina)
            drawPath(forma(0f, hombro, 1f), Brush.horizontalGradient(if (lado > 0f) listOf(lejos, tono, cerca) else listOf(cerca, tono, lejos), startX = o.x - u, endX = o.x + u))
            drawLine(Color.White.copy(alpha = 0.55f), Offset(o.x + 0.55f * u * lado, o.y - 0.1f * alto), Offset(o.x + 0.55f * u * lado, o.y - 0.48f * alto), 0.8f, StrokeCap.Round); derrame(Offset(o.x + 0.3f * u * lado, o.y - 0.24f * alto), u * 0.8f, alto * 0.3f, lerp(f.tinte, ColorSala.PLATINA, 0.3f), 0.5f) }
        // El tapón y la pera de goma del cuentagotas.
        val goma = c(c + V3(0f, f.alto, 0f), ColorSala.APARATO, V3(0.6f * lado, 0.2f, -0.7f)); drawRect(goma, Offset(o.x - 0.55f * u, o.y - hombro - 1.5f * u), Size(1.1f * u, 0.75f * u)); drawOval(if (tinta) ColorPsicodelia.BERMELLON else lerp(goma, ColorSala.GRANATE, 0.5f), Offset(o.x - 0.34f * u, o.y - alto - 0.1f * u), Size(0.68f * u, alto - hombro - 1.1f * u))
    }

    /** Los frascos de tinta, delante del aparato, a mano: sueltos en el hule o, desde que son los de Ellen, en su cajita de madera. */
    private fun DrawScope.frascos(v: VistaSala) = with(v) {
        val a = V3(0.29f, Y, 1.815f); val largo = 0.3f; val hondo = 0.27f; apaga(CamaraSala.p(a) + Offset(-6f, 6f), 38f, 13f, 0.75f)
        fun tabla(z: Float) { cara(listOf(V3(a.x - largo / 2f, Y, z), V3(a.x + largo / 2f, Y, z), V3(a.x + largo / 2f, Y + 0.055f, z), V3(a.x - largo / 2f, Y + 0.055f, z)), ColorSala.MADERA, CamaraSala.ATRAS); if (!tinta) drawLine(filoTibio.copy(alpha = 0.5f), CamaraSala.p(a.x - largo / 2f, Y + 0.055f, z), CamaraSala.p(a.x + largo / 2f, Y + 0.055f, z), 0.8f) }
        if (ellen) tabla(a.z + hondo / 2f)
        for (f in FRASCOS.take(2)) frasco(v, f)
        for (f in FRASCOS.drop(2)) frasco(v, f)
        if (ellen) tabla(a.z - hondo / 2f)
    }

    // Lo que queda en un vidrio de reloj después de usarlo: un rastro corrido hacia un lado, no una gota en medio.
    private val RESTO = listOf(GotaSala(-0.62f, 0.2f, 0.2f), GotaSala(-0.44f, 0.5f, 0.2f), GotaSala(-0.1f, 0.68f, 0.17f), GotaSala(0.28f, 0.66f, 0.1f), GotaSala(-0.7f, -0.14f, 0.1f))
    private val RESTO_2 = listOf(GotaSala(0.6f, -0.3f, 0.2f), GotaSala(0.34f, -0.56f, 0.2f), GotaSala(-0.04f, -0.66f, 0.15f), GotaSala(-0.36f, -0.6f, 0.09f), GotaSala(0.7f, 0.04f, 0.11f))
    private fun DrawScope.vidrioSuelto(v: VistaSala, c: V3, radio: Float, tinte: Color, resto: List<GotaSala>) = with(v) {
        val o = CamaraSala.p(c); val u = radio * CamaraSala.k(c); val borde = rueda(c, radio, 32); if (!tinta) { sombraDe(v, V3(c.x - 0.02f, Y, c.z), radio, 0.16f) }
        val mapa: (Float, Float) -> Offset = { x, y -> CamaraSala.p(c.x + radio * x, c.y, c.z + radio * y) }; val claro = c(c, ColorSala.VIDRIO, CamaraSala.ARRIBA)
        drawPath(borde, if (tinta) ColorPsicodelia.ULTRAMAR else claro.copy(alpha = 0.26f))
        for ((nivel, k) in listOf(0.8f to 0.4f, 1f to 0.85f, 1.7f to 0.7f)) drawPath(LiquidosSala.trazo(LiquidosSala.contornos(resto, nivel, 36), mapa), if (tinta) c(c, tinte, CamaraSala.ARRIBA) else (if (nivel > 1.5f) lerp(c(c, tinte, CamaraSala.ARRIBA), Color.White, 0.25f) else c(c, tinte, CamaraSala.ARRIBA)).copy(alpha = k))
        // El canto del vidrio: claro del lado de la luz.
        if (tinta) drawPath(borde, ColorPsicodelia.PAPEL, style = Stroke(1f)) else { drawPath(borde, Brush.horizontalGradient(listOf(ColorSala.VIDRIO.copy(alpha = 0.16f), Color.White.copy(alpha = 0.9f * fPlatina)), startX = o.x - u, endX = o.x + u), style = Stroke(1.1f)); drawPath(curva(listOf(mapa(0.72f, 0.3f), mapa(0.56f, 0.56f), mapa(0.3f, 0.74f))), Color.White.copy(alpha = 0.55f), style = Stroke(1.2f, cap = StrokeCap.Round)) }
    }

    /** El cuentagotas, dejado sobre el trapo, con un resto de tinta dentro. */
    private fun DrawScope.cuentagotas(v: VistaSala) = with(v) {
        val a = V3(-0.03f, Y + 0.03f, 1.63f); val b = V3(0.09f, Y + 0.03f, 1.83f); val p = CamaraSala.p(a); val q = CamaraSala.p(b); val d = q - p
        if (!tinta) drawLine(VistaSala.SOMBRA.copy(alpha = 0.4f), p + Offset(-1.4f, 1.4f), q + Offset(-1.4f, 1.2f), 2.4f, StrokeCap.Round)
        drawLine(c(b, ColorSala.VIDRIO, CamaraSala.ARRIBA), p + d * 0.3f, q, 2f, StrokeCap.Round); drawLine(c(b, ColorSala.AZUL, CamaraSala.ARRIBA), p + d * 0.55f, p + d * 0.95f, 1.1f, StrokeCap.Round); drawLine(c(a, ColorSala.GRANATE, V3(0.5f, 0.8f, 0f)), p, p + d * 0.26f, 3.6f, StrokeCap.Round)
        if (!tinta) drawLine(Color.White.copy(alpha = 0.5f), p + d * 0.04f + Offset(0.5f, -0.6f), p + d * 0.2f + Offset(0.5f, -0.6f), 0.7f, StrokeCap.Round)
    }

    /** El trapo, hecho un rebujo en la esquina de acá, con todos los colores de la noche. */
    private fun DrawScope.trapo(v: VistaSala) = with(v) {
        val o = CamaraSala.p(0.02f, Y, 1.68f)
        fun q(x: Float, y: Float) = o + Offset(0.82f * x, 0.95f * y)
        val w = V3(0.14f, Y + 0.05f, 1.75f)
        val forma = curva(listOf(q(-34f, 4f), q(-26f, -7f), q(-14f, -6f), q(-6f, -15f), q(8f, -12f), q(20f, -16f), q(31f, -5f), q(42f, 0f), q(36f, 9f), q(18f, 7f), q(4f, 12f), q(-14f, 7f), q(-26f, 10f), q(-34f, 4f)))
        if (!tinta) { apaga(o + Offset(-3f, 6f), 44f, 11f, 0.5f) }
        val tela = lerp(ColorSala.PARCHE, ColorSala.HULE, 0.25f); if (tinta) drawPath(forma, ColorPsicodelia.PAPEL) else drawPath(forma, Brush.verticalGradient(listOf(c(w, tela, V3(0f, 0.7f, 0.7f)), c(w, tela, V3(0f, 0.3f, -0.95f))), startY = o.y - 15f, endY = o.y + 11f))
        clipPath(forma) {
            for ((x, y, color) in listOf(Triple(-20f, 0f, ColorSala.ROJO), Triple(4f, -7f, ColorSala.AZUL), Triple(25f, -4f, ColorSala.NARANJA), Triple(-4f, 7f, ColorSala.VERDE), Triple(34f, 5f, ColorSala.ROJO)).take(if (ellen) 5 else 1)) for ((k, a) in if (tinta) listOf(0.8f to 1f) else listOf(1f to 0.4f, 0.6f to 0.5f)) drawOval(c(w, color, CamaraSala.ARRIBA).copy(alpha = a), q(x - 8f * k, y - 4.5f * k), Size(16f * k, 9f * k))
            val doblez = if (tinta) ColorPsicodelia.NEGRO else VistaSala.SOMBRA.copy(alpha = 0.4f); for (l in listOf(listOf(q(-24f, 8f), q(-12f, 1f), q(-6f, -13f)), listOf(q(2f, 11f), q(8f, 0f), q(22f, -14f)), listOf(q(20f, 7f), q(26f, 0f), q(38f, 0f)))) drawPath(curva(l), doblez, style = Stroke(1.2f, cap = StrokeCap.Round)) }
        if (!tinta) drawPath(curva(listOf(q(-26f, -7f), q(-14f, -6f), q(-6f, -15f), q(8f, -12f), q(20f, -16f), q(31f, -5f))), ColorSala.PLATINA.copy(alpha = 0.7f * fPlatina), style = Stroke(0.9f, cap = StrokeCap.Round))
    }
}

/**
 * El retroproyector: la caja de chapa esmaltada con sus rejillas, su interruptor y su cable; la **platina** encendida, lo más claro del
 * cuadro; encima, el vidrio de reloj con el mismo aceite que se ve en la pared; y el brazo con la cabeza: la lente abajo y el espejo
 * inclinado, que recoge la luz y la **tira a la pared**.
 */
internal object AparatoSala {
    private const val Y = VistaSala.MESA
    private val PROY = VistaSala.PROY
    const val PLATINA = VistaSala.PROY_ALTO
    /** El vidrio de reloj sobre la platina: su centro y su radio, en metros. */
    val VIDRIO = V3(PROY.x, PLATINA + 0.022f, PROY.z)
    const val RADIO = 0.148f
    private const val GIRO = 14f
    private val S = sin(Math.toRadians(GIRO.toDouble())).toFloat()
    private val C = cos(Math.toRadians(GIRO.toDouble())).toFloat()

    /** Un punto del vidrio de la mesa: el mismo dibujo de la pared, acostado. */
    val mapa: (Float, Float) -> Offset = { x, y -> CamaraSala.p(VIDRIO.x + RADIO * x, VIDRIO.y, VIDRIO.z + RADIO * y) }
    val radio: Float get() = RADIO * CamaraSala.k(VIDRIO)
    /** Un punto del aparato: a su derecha, hacia el fondo y hacia arriba desde la mesa. */
    private fun w(x: Float, z: Float, y: Float) = V3(PROY.x + x * C - z * S, Y + y, PROY.z + x * S + z * C)
    private fun q(x: Float, z: Float, y: Float) = CamaraSala.p(w(x, z, y))
    private const val LADO = 0.2f
    /** De dónde sale el haz: el espejo de la cabeza. */
    val ESPEJO: Offset get() = CamaraSala.p(PROY.x, VistaSala.CABEZA + 0.055f, PROY.z)

    fun DrawScope.retroproyector(v: VistaSala) = with(v) {
        val alto = PLATINA - Y; val a = ColorSala.PROYECTOR; val oscuro = if (tinta) ColorPsicodelia.NEGRO else VistaSala.SOMBRA
        cable(v)
        caja(PROY, 2 * LADO, alto, 2 * LADO, a, GIRO, lerp(a, ColorSala.METAL, 0.4f))
        // Las cantoneras, los tornillos y el filo de la tapa, que se come la luz de arriba.
        for (x in listOf(-LADO + 0.012f, LADO - 0.012f)) drawLine(c(w(x, -LADO, 0.1f), ColorSala.METAL, V3(0f, 0f, -1f)), q(x, -LADO, 0.01f), q(x, -LADO, alto - 0.02f), 1.1f)
        for (x in listOf(-LADO + 0.035f, LADO - 0.035f)) for (y in listOf(0.03f, alto - 0.04f)) { drawCircle(oscuro.copy(alpha = 0.8f), 1f, q(x, -LADO - 0.002f, y)); if (!tinta) drawCircle(ColorSala.METAL.copy(alpha = 0.7f), 0.5f, q(x, -LADO - 0.002f, y) + Offset(0.3f, -0.3f)) }
        drawPath(poligono(q(-LADO, -LADO, alto - 0.022f), q(LADO, -LADO, alto - 0.022f), q(LADO, -LADO, alto), q(-LADO, -LADO, alto)), if (tinta) ColorPsicodelia.PAPEL else lerp(c(w(0f, -LADO, alto), ColorSala.METAL, V3(0f, 0.5f, -0.85f)), ColorSala.PLATINA, 0.35f * fPlatina))
        // Las rejillas, por donde se escapa la luz de la lámpara; el interruptor y su piloto.
        for (i in 0..4) { val x = -0.155f + 0.036f * i; drawPath(poligono(q(x, -LADO - 0.003f, 0.055f), q(x + 0.018f, -LADO - 0.003f, 0.055f), q(x + 0.018f, -LADO - 0.003f, 0.14f), q(x, -LADO - 0.003f, 0.14f)), if (tinta) ColorPsicodelia.PAPEL else lerp(ColorSala.DE_SALA, ColorSala.PLATINA, 0.35f)) }
        derrame(q(-0.075f, -LADO, 0.09f), 26f, 13f, ColorSala.DE_SALA, 0.4f); drawPath(poligono(q(0.12f, -LADO - 0.003f, 0.07f), q(0.15f, -LADO - 0.003f, 0.07f), q(0.15f, -LADO - 0.003f, 0.12f), q(0.12f, -LADO - 0.003f, 0.12f)), oscuro); drawCircle(if (tinta) ColorPsicodelia.BERMELLON else ColorSala.PILOTO, 0.9f, q(0.135f, -LADO - 0.003f, 0.145f))
        for (i in 0..2) { val z = -0.1f + 0.08f * i; if (CamaraSala.seVe(w(-LADO, z, 0.1f), V3(-C, 0f, -S))) drawLine(oscuro.copy(alpha = 0.7f), q(-LADO - 0.002f, z, 0.06f), q(-LADO - 0.002f, z, 0.14f), 1.2f, StrokeCap.Round) }
        // La platina: el cristal encendido; encima, el vidrio de reloj con el aceite.
        val y = alto + 0.004f; val cristal = poligono(q(-0.172f, -0.168f, y), q(0.172f, -0.168f, y), q(0.172f, 0.168f, y), q(-0.172f, 0.168f, y))
        drawPath(cristal, if (tinta) ColorPsicodelia.PAPEL else lerp(ColorSala.PLATINA, Color.White, 0.65f)); derrame(CamaraSala.p(VIDRIO), 54f, 25f, ColorSala.PLATINA, 0.5f * fPlatina)
        val redondo = rueda(VIDRIO, RADIO, 40); if (tinta) with(TintaSala) { vidrio(v, redondo) } else { drawPath(redondo, Color(0xFF6A4A5C).copy(alpha = 0.5f), style = Stroke(1.6f)); clipPath(redondo) { with(LiquidosSala) { quieto(liquido.mesa, EN_LA_MESA, redondo, mapa, radio, 1f, Color(0xFF7A2A5C), lejos = false) } }; drawPath(redondo, Color.White.copy(alpha = 0.7f), style = Stroke(0.7f)) }
        brazo(v)
    }

    /** La sombra de la caja en el hule: la platina alumbra de la tapa para arriba y la mesa, al pie, queda a oscuras. */
    fun DrawScope.charcoOscuro() {
        val a = LADO + 0.02f
        for ((p0, p1, fuera) in listOf(Triple(w(-a, -a, 0.002f), w(-a, a, 0.002f), V3(-C, 0f, -S)), Triple(w(-a, -a, 0.002f), w(a, -a, 0.002f), V3(S, 0f, -C)))) { val q0 = p0 + fuera * 0.2f; val q1 = p1 + fuera * 0.2f; val m = (p0 + p1) * 0.5f
            drawPath(poligono(CamaraSala.p(p0 - fuera * 0.03f), CamaraSala.p(p1 - fuera * 0.03f), CamaraSala.p(q1), CamaraSala.p(q0)), Brush.linearGradient(0f to VistaSala.SOMBRA.copy(alpha = 0.8f), 0.35f to VistaSala.SOMBRA.copy(alpha = 0.42f), 1f to VistaSala.SOMBRA.copy(alpha = 0f), start = CamaraSala.p(m), end = CamaraSala.p(m + fuera * 0.2f))) }
    }

    /** El cable, que cruza la mesa y cae por el borde de acá. */
    private fun DrawScope.cable(v: VistaSala) = with(v) {
        drawPath(curva(listOf(CamaraSala.p(PROY.x + 0.1f, Y + 0.05f, PROY.z - 0.21f), CamaraSala.p(0.36f, Y + 0.01f, 1.86f), CamaraSala.p(0.34f, Y + 0.01f, 1.76f), CamaraSala.p(0.5f, Y + 0.01f, 1.64f))), if (tinta) ColorPsicodelia.NEGRO else VistaSala.SOMBRA, style = Stroke(2f, cap = StrokeCap.Round))
    }

    private fun esquinas(): List<V3> = listOf(-0.098f to -0.095f, 0.098f to -0.095f, 0.098f to 0.095f, -0.098f to 0.095f).map { (x, l) -> V3(PROY.x + x * C - 0.7f * l * S, VistaSala.CABEZA + 0.07f + 0.72f * l, PROY.z + x * S + 0.7f * l * C) }
    private val PIE = V3(PROY.x + 0.21f * C - 0.12f * S, Y, PROY.z + 0.21f * S + 0.12f * C)

    /** El contorno de la cabeza, el espejo y el brazo, para no pintar encima lo que se mueve detrás. */
    fun silueta(): Path = Path().apply {
        val h = VistaSala.CABEZA; val k = CamaraSala.k(PROY); val o = CamaraSala.p(PROY.x, h, PROY.z); val pie = CamaraSala.p(PIE.x, h, PIE.z)
        addPath(poligono(esquinas().map { CamaraSala.p(it) })); addRect(androidx.compose.ui.geometry.Rect(o.x - 0.082f * k, o.y - 0.02f * k, o.x + 0.082f * k, o.y + 0.15f * k)); addPath(poligono(o + Offset(0f, -0.01f * k), pie + Offset(0.025f * k, -0.01f * k), pie + Offset(0.025f * k, 0.045f * k), o + Offset(0f, 0.045f * k))); addRect(androidx.compose.ui.geometry.Rect(pie.x - 0.025f * k, pie.y - 0.02f * k, pie.x + 0.03f * k, 230f))
    }

    /** La columna de luz que sube de la platina a la cabeza, el brazo y la cabeza con su espejo. */
    private fun DrawScope.brazo(v: VistaSala) = with(v) {
        val h = VistaSala.CABEZA; val cabeza = CamaraSala.p(PROY.x, h - 0.07f, PROY.z); val k = CamaraSala.k(PROY); val o = CamaraSala.p(VIDRIO)
        // El brazo sale de la esquina de atrás, a la derecha, con su cremallera y su perilla.
        val claro = c(PIE + V3(-0.05f, 0.5f, 0f), ColorSala.METAL, V3(-0.95f, -0.2f, -0.2f)); val oscuro = c(PIE + V3(0f, 0.5f, 0f), ColorSala.APARATO, V3(0.3f, 0f, -0.9f)); val kp = CamaraSala.k(PIE)
        val p0 = CamaraSala.p(PIE + V3(0f, 0.1f, 0f)); val p1 = CamaraSala.p(PIE + V3(0f, h - Y - 0.015f, 0f)); drawLine(oscuro, p0, p1, 0.044f * kp, StrokeCap.Square); drawLine(claro, p0 + Offset(-0.015f * kp, 0f), p1 + Offset(-0.015f * kp, 0f), 0.009f * kp)
        if (!tinta) for (i in 0..13) { val y = p0.y + (p1.y - p0.y) * (0.2f + 0.05f * i); drawLine(VistaSala.SOMBRA, Offset(p0.x, y), Offset(p0.x + 0.012f * kp, y), 0.6f) }
        val perilla = CamaraSala.p(PIE + V3(0.02f, 0.34f, -0.04f)); drawCircle(if (tinta) ColorPsicodelia.MAGENTA else c(PIE + V3(0f, 0.34f, 0f), ColorSala.APARATO, V3(-0.4f, 0.4f, -0.8f)), 0.026f * kp, perilla); if (!tinta) drawCircle(claro.copy(alpha = 0.8f), 0.026f * kp, perilla, style = Stroke(0.7f))
        if (!tinta) { // La base es la orilla de acá del vidrio: así la luz lo cubre entero, tenue, y se sigue viendo lo que hay dentro.
            val orilla = (0..16).map { mapa(1.06f * cos(PI.toFloat() * (1f + it / 16f)), 1.06f * sin(PI.toFloat() * (1f + it / 16f))) }
            val cono = poligono(orilla + listOf(Offset(cabeza.x + 0.055f * k, cabeza.y), Offset(cabeza.x - 0.055f * k, cabeza.y)))
            drawPath(cono, Brush.verticalGradient(0f to ColorSala.PLATINA.copy(alpha = 0.5f), 0.5f to ColorSala.PLATINA.copy(alpha = 0.22f), 0.86f to ColorSala.PLATINA.copy(alpha = 0.26f), 1f to ColorSala.PLATINA.copy(alpha = 0.05f), startY = cabeza.y, endY = o.y + 0.06f * k), blendMode = androidx.compose.ui.graphics.BlendMode.Plus) }
        if (ellen) with(DiasSala) { panuelo(v, CamaraSala.p(PIE + V3(-0.01f, 0.5f, 0f)), kp) }
        val q = CamaraSala.p(PROY.x, h - 0.015f, PROY.z); drawLine(oscuro, p1, q, 0.044f * k, StrokeCap.Round); drawLine(claro, p1 + Offset(0f, 0.016f * k), q + Offset(0f, 0.016f * k), 0.009f * k)
        // La cabeza: la lente abajo, encendida por dentro, y encima el espejo inclinado, que se ve por detrás: manda la luz a la pared.
        redondo(V3(PROY.x, h - 0.1f, PROY.z), 0.072f, 0.105f, ColorSala.PROYECTOR, ColorSala.PLATINA); drawLine(c(V3(PROY.x, h - 0.05f, PROY.z), ColorSala.METAL, V3(0f, 0f, -1f)), q + Offset(-0.072f * k, 0.03f * k), q + Offset(0.072f * k, 0.03f * k), 1f)
        val lente = CamaraSala.p(PROY.x, h - 0.1f, PROY.z); if (tinta) drawOval(ColorPsicodelia.PAPEL, lente + Offset(-0.06f * k, -0.006f * k), Size(0.12f * k, 0.035f * k)) else { drawOval(lerp(ColorSala.PLATINA, Color.White, 0.6f), lente + Offset(-0.06f * k, -0.004f * k), Size(0.12f * k, 0.034f * k)); derrame(lente + Offset(0f, 0.012f * k), 0.14f * k, 0.055f * k, ColorSala.PLATINA, 0.8f) }
        val espejo = esquinas(); val forma = poligono(espejo.map { CamaraSala.p(it) }); derrame(forma.getBounds().center + Offset(-4f, -4f), 30f, 25f, ColorSala.PLATINA, 0.95f * fPlatina)
        cara(espejo, ColorSala.PROYECTOR, V3(0f, 0.7f, -0.7f)); val e = espejo.map { CamaraSala.p(it) }; drawPath(forma, if (tinta) ColorPsicodelia.PAPEL else ColorSala.METAL.copy(alpha = 0.5f), style = Stroke(1f)); if (!tinta) { drawLine(lerp(ColorSala.PLATINA, Color.White, 0.6f), e[3], e[2], 1.5f, StrokeCap.Round); drawLine(lerp(ColorSala.PLATINA, Color.White, 0.4f).copy(alpha = 0.8f), e[0], e[3], 1.1f, StrokeCap.Round) }
    }

    /** El aceite visto al trasluz, encima de la platina: los mismos colores, aclarados por el blanco de abajo. */
    val EN_LA_MESA = TintasVidrio(Color(0xFFB9A6F4), Color(0xFF7A62D0), listOf(Color(0xFFFFB3D4), Color(0xFFFF5CA6), Color(0xFFC42C84)), listOf(Color(0xFFC6D0FF), Color(0xFF7C8AFF), Color(0xFF4A48CC)),
        listOf(Color(0xFFFFD9A8), Color(0xFFFF8A55), Color(0xFFD8483E)), listOf(Color(0xFFFFFFE8), Color(0xFFF1F5A0), Color(0xFFD8DC70)), listOf(Color(0xFFFFB08A), Color(0xFFF46A54), Color(0xFFB03450)))
}
