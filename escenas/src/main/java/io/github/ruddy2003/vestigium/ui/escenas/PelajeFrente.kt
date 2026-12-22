package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cubicTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.lineTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// =====================================================================
//  Frente exterior: gris como la pizarra, de ojos ámbar, con su chaqueta de vuelo de cuero y cuello de borrego
// =====================================================================
//
// Sale del gato de pixel del tema (`assets/gato/frente_*`, `herramientas/gato/gato21.py`), que es el gato del taller de
// Tadeo: liso, gris pizarra (#6E7780) con el claro gris perla (#A7AEB3), los ojos ámbar y la nariz de un rosa apagado
// (#B98A86). Lleva una chaqueta de vuelo de cuero (#8F5229, su sombra #5E3318) con el cuello de borrego (#E8DFC9), la
// cintura y los puños de punto (#33302D), un parche ámbar en la manga, un auricular de baquelita con su piloto rojo y,
// al cuello, la cápsula de cromo donde se esconde el microfilm (en la historia, el microfilm viaja «a veces, en el
// collar de un gato»).
//
// - **La chaqueta**: cubre el lomo y los costados, de los hombros a media espalda (la grupa queda al aire: el gato se lee
//   gris), con su cinturilla de punto, la costura del hombro, la manga con su puño en la mano de este lado y los brillos
//   del cuero gastado por el canto del lomo.
// - **El cuello de borrego**: un rodete de lana clara alrededor del cuello, a bultos; es lo que separa la cabeza gris del
//   cuero, también de noche.
// - **La cápsula de cromo**, que cuelga en la garganta: la que abre en «esconde un microfilm en el collar».
//
// Lo que cambia respecto al de pixel (se anota para el autor): **el auricular no va en la oreja sino colgado del cuello de
// borrego**, con su cordón, porque el motor no le dice al accesorio hacia dónde está vuelta la cabeza y en la oreja se le
// iría a media cara cada vez que mira a quien lo ve; y **la manga** va solo en la mano que se ve (el motor no da la otra).
//
// Sus dos acciones están en `PelajeFrenteAcciones.kt`.

internal val FRENTE_MANTO = Color(0xFF6E7780)
private val FRENTE_CLARO = Color(0xFFA7AEB3)
private val FRENTE_MARCA = Color(0xFF4C535B)
private val FRENTE_OJOS = Color(0xFFF2B24A)
private val FRENTE_NARIZ = Color(0xFFB98A86)
private val FRENTE_CUERO = Color(0xFF8F5229)
private val FRENTE_CUERO_LUZ = Color(0xFFBE7B45)
private val FRENTE_CUERO_SOMBRA = Color(0xFF5E3318)
private val FRENTE_BORREGO = Color(0xFFE8DFC9)
private val FRENTE_BORREGO_SOMBRA = Color(0xFFA6977C)
private val FRENTE_PUNTO = Color(0xFF33302D)
private val FRENTE_PUNTO_LUZ = Color(0xFF5A544E)
internal val FRENTE_CROMO = Color(0xFFB9B6AE)
internal val FRENTE_CROMO_LUZ = Color(0xFFF7F4EA)
internal val FRENTE_CROMO_OSC = Color(0xFF5C5A56)
internal val FRENTE_AMBAR = Color(0xFFE29A34)
private val FRENTE_BAQUELITA = Color(0xFF2A2622)
private val FRENTE_PILOTO = Color(0xFFF0402E)

internal fun unidadFrente(v: Offset, siNo: Offset = Offset(1f, 0f)) = sqrt(v.x * v.x + v.y * v.y).let { if (it < 0.001f) siNo else v / it }

/** Una forma cerrada y sin esquinas que pasa cerca de los [puntos]. */
private fun redondaFrente(puntos: List<Offset>): Path = Path().apply {
    val n = puntos.size
    fun medio(i: Int) = (puntos[Math.floorMod(i, n)] + puntos[Math.floorMod(i + 1, n)]) / 2f
    moveTo(medio(-1))
    for (i in 0 until n) { val a = medio(i - 1); val c = puntos[i]; val b = medio(i); cubicTo(a + (c - a) * 0.67f, b + (c - b) * 0.67f, b) }
    close()
}

/**
 * El tronco del gato en una postura (como `Tronco` de `Pelajes.kt`): [en] da el punto a [t] del camino de la cadera (0) al
 * hombro (1) y a [h] del lomo (1 el lomo, 0 el medio, −1 el vientre); [s] y [co], desde dónde se le ve.
 */
internal class TroncoFrente(val p: PuntosGato) {
    private val angulo = (PI / 2 * (1f - p.giro.coerceIn(-1f, 1f))).toFloat()
    val s = sin(angulo).coerceIn(0f, 1f); val co = cos(angulo).coerceIn(-1f, 1f)
    val deEspaldas = p.giro < -0.75f; val deFrente = p.giro > 0.75f
    private val medio = p.lomo + Offset(0f, 3.9f)
    val dir = unidadFrente(p.hombro - p.cadera)
    val arriba = Offset(dir.y, -dir.x)
    /** Del hombro a la cabeza, y hacia la nuca (de lado, atrás y arriba). */
    val cuello = unidadFrente(p.cabeza - p.hombro, Offset(0f, -1f))
    val nuca = Offset(cuello.y, -cuello.x)
    fun centro(t: Float): Offset = if (t < 0.5f) p.cadera + (medio - p.cadera) * (t * 2f) else medio + (p.hombro - medio) * ((t - 0.5f) * 2f)
    fun radio(t: Float) = if (t < 0.5f) Gatuno.R_GRUPA + (3.9f - Gatuno.R_GRUPA) * t * 2f else 3.9f + (Gatuno.R_PECHO - 3.9f) * (t - 0.5f) * 2f
    fun en(t: Float, h: Float): Offset = centro(t) + arriba * (h * radio(t))
    /** De dónde nace la mano de este lado, y su codo (los del motor). */
    val raizMano = p.hombro + Offset(1.2f * s - 2.1f * co, 0.6f)
    private val doblada = Gatuno.articulacion(raizMano, p.manoC, Gatuno.BRAZO, Gatuno.ANTEBRAZO, false)
    val codo = ((raizMano + p.manoC) / 2f).let { it + (doblada - it) * s }
    /** El punto [t] del brazo, con la comba del motor. */
    fun brazo(t: Float): Offset { val c = codo + (codo - (raizMano + p.manoC) / 2f) * 0.45f; val q = 1f - t; return raizMano * (q * q) + c * (2f * q * t) + p.manoC * (t * t) }
    /** El rodete del cuello: su centro, y [enCuello], el punto a [fi] de su vuelta (0, la garganta; ±π/2, los costados; π, la nuca). */
    private val a = p.hombro + Offset(0.8f * s, -1f); private val b = p.cabeza + Offset(-1.8f * s, 2f)
    val rodete = a + (b - a) * 0.27f
    fun hondo(fi: Float) = cos(fi) * -nuca.x * co - sin(fi) * s
    fun enCuello(fi: Float, r: Float) = rodete + Offset(-nuca.x * s, -nuca.y) * (r * cos(fi)) + Offset(co * r * sin(fi), 0.32f * r * hondo(fi))
    /** Dónde cuelga la cápsula: en la garganta. */
    val capsula = enCuello(-0.25f, 4.1f) + Offset(0.5f * s, 1.5f)
}

/** Pinta [bloque] sin tapar la cabeza (salvo de espaldas, que la cabeza queda detrás del cuerpo). */
private inline fun DrawScope.sinTaparCabezaFrente(p: PuntosGato, crossinline bloque: DrawScope.() -> Unit) {
    if (p.giro < -0.25f) { bloque(); return }
    clipPath(Path().apply { addOval(Rect(p.cabeza, Gatuno.R_CABEZA + 0.15f)) }, ClipOp.Difference) { bloque() }
}

/**
 * Pinta [bloque] sin tapar la cola cuando está de espaldas y la lleva en alto, por encima de la cabeza (pasa derecha por
 * delante de la ropa). Más baja, se enrosca a un lado del cuerpo y la ropa no le estorba.
 */
private inline fun DrawScope.sinTaparColaFrente(k: TroncoFrente, crossinline bloque: DrawScope.() -> Unit) {
    val p = k.p; val raiz = p.cadera + Offset(-4f * k.s, -1.4f - 2.2f * abs(k.co))
    val v = p.puntaCola - raiz
    if (p.giro >= -0.25f || p.puntaCola.y > p.cabeza.y) { bloque(); return }
    val n = unidadFrente(v).let { Offset(-it.y, it.x) } * 1.9f
    clipPath(Path().apply { moveTo(raiz + n); lineTo(p.puntaCola + n); lineTo(p.puntaCola - n); lineTo(raiz - n); close() }, ClipOp.Difference) { bloque() }
}

/** Los colores de lo puesto, ya con la luz del sitio. */
private class TonosFrente(luz: LuzGato) {
    /** De noche el cuero guarda algo de su color: le da la lámpara del banco, que es del mismo ámbar. */
    private val propio = 0.12f + 0.14f * luz.noche
    val cuero = lerp(luz.tono(FRENTE_CUERO), FRENTE_CUERO, propio)
    val cueroLuz = lerp(lerp(luz.tono(FRENTE_CUERO_LUZ), FRENTE_CUERO_LUZ, propio), luz.brillo, 0.18f)
    val cueroSombra = lerp(luz.tono(FRENTE_CUERO_SOMBRA), FRENTE_CUERO_SOMBRA, propio)
    val lana = lerp(luz.tono(FRENTE_BORREGO), FRENTE_BORREGO, 0.12f)
    val lanaLuz = lerp(lana, luz.brillo, 0.45f)
    val lanaSombra = luz.tono(FRENTE_BORREGO_SOMBRA)
    val punto = luz.tono(FRENTE_PUNTO); val puntoLuz = luz.tono(FRENTE_PUNTO_LUZ)
    val costura = luz.tono(lerp(FRENTE_CUERO_SOMBRA, Color.Black, 0.35f))
    val ambar = lerp(luz.tono(FRENTE_AMBAR), FRENTE_AMBAR, 0.4f)
}

/** Lo puesto: la chaqueta, el cuello de borrego, la cápsula y el auricular. */
private val puestoFrente: DrawScope.(PuntosGato, LuzGato) -> Unit = { p, luz ->
    val k = TroncoFrente(p); val t = TonosFrente(luz)
    clipRect(-60f, -80f, 60f, 0.2f) {
        sinTaparCabezaFrente(p) { sinTaparColaFrente(k) {
            when { k.deEspaldas -> espaldaFrente(k, luz, t); k.deFrente -> pecheraFrente(k, luz, t); else -> costadoFrente(k, luz, t) }
            filoFrente(k, luz)
            cuelloDeBorregoFrente(k, t)
            if (k.hondo(-0.25f) > -0.3f || k.s > 0.5f) capsulaFrente(k.capsula, luz)
            if (!k.deEspaldas) auricularFrente(k, luz)
        } }
    }
}

/**
 * De noche, un filo de luz por el canto de arriba de la grupa, que es lo gris que queda sobre el suelo oscuro del patio: del
 * color de la luz que le da (el ámbar de la lámpara del banco o el frío del reflector). Solo con el lomo tendido: sentado,
 * esa luz le da en la cabeza y en los hombros, y ahí la pone el motor.
 */
private fun DrawScope.filoFrente(k: TroncoFrente, luz: LuzGato) {
    if (luz.noche < 0.05f || k.deEspaldas || k.deFrente) return
    val cara = ((-k.arriba.y - 0.65f) / 0.35f).coerceIn(0f, 1f)
    if (cara <= 0f) return
    for (i in 0 until 8) {
        val a = k.en(-0.02f + i * 0.04f, 0.95f); val b = k.en(0.02f + i * 0.04f, 0.95f); val f = sin(PI.toFloat() * (i + 0.6f) / 8.4f) * luz.noche * k.s * cara
        drawLine(luz.brillo.copy(alpha = 0.22f * f), a, b, 1.5f, StrokeCap.Round); drawLine(luz.brillo.copy(alpha = 0.5f * f), a, b, 0.5f, StrokeCap.Round)
    }
}

// ---------------------------------------------------------------- La chaqueta

/** De perfil o de tres cuartos: del cuello a media espalda, con la cinturilla, la costura, los brillos del cuero y la manga. */
private fun DrawScope.costadoFrente(k: TroncoFrente, luz: LuzGato, t: TonosFrente) {
    val p = k.p; val lat = if (luz.rayo.lat >= 0f) 1f else -1f
    val nuca = p.cuello + k.nuca * 3.2f; val gorja = p.cuello - k.nuca * 3.4f
    val fin = 0.3f
    val bajo = listOf(k.en(1f, -0.25f) + k.dir * 4.5f, k.en(0.98f, -1.04f) + k.dir * 1.9f, k.en(0.72f, -1.04f), k.en(0.48f, -1.06f), k.en(fin, -1.06f))
    val forma = redondaFrente(listOf(k.en(fin, 1.1f), k.en(fin + 0.02f, 1.14f), k.en(0.62f, 1.16f), k.en(1f, 1.14f), nuca, gorja) + bajo)
    // El canto oscuro, que la despega del gato y del suelo.
    drawPath(Path().apply { addPath(forma, Offset(-0.2f * lat, 0.4f)) }, t.costura.copy(alpha = 0.8f))
    drawPath(forma, t.cuero)
    clipPath(forma) {
        // La luz arriba, en el lomo, y la sombra en la panza: el cuero tiene bulto.
        drawPath(redondaFrente(listOf(k.en(0.1f, 1.4f), k.en(0.6f, 1.5f), k.en(1.04f, 1.4f), nuca + k.nuca * 1.4f, k.en(1f, 0.5f), k.en(0.66f, 0.3f), k.en(0.12f, 0.5f))), t.cueroLuz.copy(alpha = 0.8f))
        drawPath(redondaFrente(listOf(k.en(0.1f, -0.3f), k.en(0.6f, -0.34f), k.en(1.02f, -0.36f), k.en(1.04f, -0.5f) + k.dir * 6f, k.en(1f, -1.7f) + k.dir * 5f, k.en(0.5f, -1.8f), k.en(0.1f, -1.7f))), t.cueroSombra.copy(alpha = 0.72f))
        // Los pliegues, y los brillos del cuero gastado.
        for ((a, b, c) in listOf(Triple(0.62f, 0.75f, -0.1f), Triple(0.5f, 0.5f, -0.5f))) drawLine(t.cueroSombra, k.en(a, b), k.en(a - 0.06f, c), 0.5f, StrokeCap.Round)
        for ((a, b) in listOf(0.46f to 0.62f, 0.68f to 0.78f)) drawLine(luz.brillo.copy(alpha = 0.55f), k.en(a, 0.86f), k.en(b, 0.86f), 0.5f, StrokeCap.Round)
        // La costura del hombro.
        drawLine(t.costura, k.en(0.82f, 1.1f), k.en(0.76f, -0.4f), 0.35f, StrokeCap.Round)
        // La cinturilla de punto, con su canalé.
        val ancho = 0.13f
        drawPath(Path().apply { moveTo(k.en(fin - 0.12f, 1.4f)); lineTo(k.en(fin + ancho, 1.4f)); lineTo(k.en(fin + ancho, -1.4f)); lineTo(k.en(fin - 0.12f, -1.4f)); close() }, t.punto)
        for (i in 0..5) { val h = 0.9f - i * 0.36f; drawLine(t.puntoLuz.copy(alpha = 0.7f), k.en(fin + 0.01f, h), k.en(fin + ancho - 0.02f, h), 0.25f) }
    }
    mangaFrente(k, luz, t)
}

/** La manga de la mano que se ve: del hombro a la muñeca, con su puño de punto y el parche ámbar. */
private fun DrawScope.mangaFrente(k: TroncoFrente, luz: LuzGato, t: TonosFrente) {
    val hasta = 0.66f; val n = 14
    fun radio(u: Float) = 2.65f - 0.75f * (u / hasta)
    for (i in 0..n) { val u = hasta * i / n; drawCircle(t.costura.copy(alpha = 1f), radio(u) + 0.32f, k.brazo(u) + Offset(-0.15f, 0.2f)) }
    for (i in 0..n) { val u = hasta * i / n; drawCircle(lerp(t.cuero, t.cueroSombra, 0.25f * u / hasta), radio(u), k.brazo(u)) }
    val lado = if (luz.rayo.lat >= 0f) 0.55f else -0.55f
    for (i in 1 until n) { val u = hasta * i / n; drawCircle(t.cueroLuz.copy(alpha = 0.55f), radio(u) * 0.42f, k.brazo(u) + Offset(lado * radio(u) * 0.8f, -0.25f)) }
    // El puño.
    val a = k.brazo(hasta - 0.05f); val b = k.brazo(hasta + 0.1f); val v = unidadFrente(b - a, Offset(0f, 1f)); val w = Offset(-v.y, v.x)
    drawLine(t.punto, a, b, 4f, StrokeCap.Butt)
    for (i in -1..1) drawLine(t.puntoLuz.copy(alpha = 0.8f), a + w * (i * 1.2f), b + w * (i * 1.2f), 0.25f)
    // El parche, cosido en la manga.
    val c = k.brazo(0.3f) + Offset(0.1f, 0f)
    val parche = Path().apply { moveTo(c + Offset(-1.3f, -0.9f)); lineTo(c + Offset(1.3f, -0.9f)); lineTo(c + Offset(1.15f, 0.7f)); lineTo(c + Offset(0f, 1.5f)); lineTo(c + Offset(-1.15f, 0.7f)); close() }
    drawPath(parche, t.ambar); drawPath(parche, t.costura, style = Stroke(0.28f))
    drawLine(t.costura, c + Offset(-0.7f, 0f), c + Offset(0.7f, 0f), 0.4f, StrokeCap.Round)
}

/** De frente: las dos hojas de la chaqueta, el cierre de cromo a medio subir y la cinturilla. */
private fun DrawScope.pecheraFrente(k: TroncoFrente, luz: LuzGato, t: TonosFrente) {
    val c = k.p.hombro; val bajo = c.y + 5.4f
    val forma = redondaFrente(listOf(Offset(c.x - 4.9f, c.y - 3.4f), Offset(c.x + 4.9f, c.y - 3.4f), Offset(c.x + 5.3f, bajo), Offset(c.x + 2f, bajo + 0.8f), Offset(c.x - 2f, bajo + 0.8f), Offset(c.x - 5.3f, bajo)))
    drawPath(Path().apply { addPath(forma, Offset(0f, 0.4f)) }, t.costura.copy(alpha = 0.8f)); drawPath(forma, t.cuero)
    val claro = if (luz.rayo.lat >= 0f) c.x + 5f else c.x - 5f
    clipPath(forma) {
        drawRect(Brush.horizontalGradient(0f to t.cueroLuz.copy(alpha = 0.8f), 0.5f to Color.Transparent, 1f to t.cueroSombra.copy(alpha = 0.7f), startX = claro, endX = 2f * c.x - claro), Offset(c.x - 7f, c.y - 6f), Size(14f, 14f))
        drawRect(t.punto, Offset(c.x - 7f, bajo - 1.1f), Size(14f, 3f))
        for (i in -4..4) drawLine(t.puntoLuz.copy(alpha = 0.7f), Offset(c.x + i * 1.1f, bajo - 0.9f), Offset(c.x + i * 1.1f, bajo + 0.7f), 0.25f)
    }
    drawLine(luz.tono(FRENTE_CROMO_OSC), Offset(c.x, c.y - 2f), Offset(c.x, bajo - 1.1f), 0.9f); drawLine(luz.tono(FRENTE_CROMO), Offset(c.x, c.y - 2f), Offset(c.x, bajo - 1.1f), 0.4f)
}

/** De espaldas: la espalda de cuero con su canesú y la cinturilla. */
private fun DrawScope.espaldaFrente(k: TroncoFrente, luz: LuzGato, t: TonosFrente) {
    val p = k.p; val x = (p.hombro.x + p.cadera.x) / 2f
    val y0 = p.hombro.y - Gatuno.R_PECHO - 0.2f; val y1 = p.hombro.y + maxOf(2.4f, (p.cadera.y - p.hombro.y) * 0.62f)
    val forma = redondaFrente(listOf(Offset(x - 4.8f, y0), Offset(x + 4.8f, y0), Offset(x + 5.4f, (y0 + y1) / 2f), Offset(x + 5.5f, y1), Offset(x, y1 + 0.9f), Offset(x - 5.5f, y1), Offset(x - 5.4f, (y0 + y1) / 2f)))
    drawPath(Path().apply { addPath(forma, Offset(0f, 0.4f)) }, t.costura.copy(alpha = 0.8f)); drawPath(forma, t.cuero)
    val claro = if (luz.rayo.lat >= 0f) x + 5f else x - 5f
    clipPath(forma) {
        drawRect(Brush.verticalGradient(listOf(t.cueroLuz.copy(alpha = 0.75f), Color.Transparent), y0, y0 + (y1 - y0) * 0.6f), Offset(x - 7f, y0 - 1f), Size(14f, y1 - y0 + 3f))
        drawRect(Brush.horizontalGradient(0f to luz.brillo.copy(alpha = 0.2f), 0.45f to Color.Transparent, 1f to t.cueroSombra.copy(alpha = 0.7f), startX = claro, endX = 2f * x - claro), Offset(x - 7f, y0 - 1f), Size(14f, y1 - y0 + 3f))
        drawPath(Path().apply { moveTo(x - 6f, y0 + (y1 - y0) * 0.34f); cubicTo(Offset(x - 2f, y0 + (y1 - y0) * 0.46f), Offset(x + 2f, y0 + (y1 - y0) * 0.46f), Offset(x + 6f, y0 + (y1 - y0) * 0.34f)) }, t.costura, style = Stroke(0.35f))
        drawLine(t.costura.copy(alpha = 0.7f), Offset(x, y0 + (y1 - y0) * 0.43f), Offset(x, y1), 0.3f)
        drawRect(t.punto, Offset(x - 7f, y1 - 1f), Size(14f, 3f))
        for (i in -4..4) drawLine(t.puntoLuz.copy(alpha = 0.7f), Offset(x + i * 1.15f, y1 - 0.9f), Offset(x + i * 1.15f, y1 + 0.8f), 0.25f)
    }
}

/**
 * El cuello de borrego: un rodete de bultos de lana alrededor del cuello. La vuelta se piensa en el espacio (como el lazo
 * de Art nouveau): solo se ve lo que queda hacia quien mira; de espaldas, la de la nuca.
 */
private fun DrawScope.cuelloDeBorregoFrente(k: TroncoFrente, t: TonosFrente) {
    val n = 15
    val bultos = (0 until n).map { (2.0 * PI).toFloat() * it / n }.filter { k.hondo(it) > -0.45f }.sortedBy { k.hondo(it) }
    fun r(i: Int) = 1.5f + 0.22f * sin(i * 2.4f)
    for ((i, f) in bultos.withIndex()) drawCircle(t.lanaSombra, r(i) + 0.42f, k.enCuello(f, 3.7f) + Offset(0f, 0.4f))
    for ((i, f) in bultos.withIndex()) drawCircle(t.lana, r(i), k.enCuello(f, 3.7f))
    for ((i, f) in bultos.withIndex()) { val c = k.enCuello(f, 3.7f); drawCircle(t.lanaLuz, r(i) * 0.5f, c + Offset(-0.1f, -0.5f)); drawCircle(t.lanaSombra.copy(alpha = 0.55f), 0.26f, c + Offset(0.55f, 0.6f)) }
}

/** La cápsula de cromo que cuelga del cuello, cerrada: un cilindro chico con su anilla. */
internal fun DrawScope.capsulaFrente(c: Offset, luz: LuzGato, abierta: Float = 0f) {
    val osc = luz.tono(FRENTE_CROMO_OSC); val cromo = lerp(luz.tono(FRENTE_CROMO), FRENTE_CROMO, 0.25f); val claro = lerp(luz.tono(FRENTE_CROMO_LUZ), FRENTE_CROMO_LUZ, 0.4f)
    drawCircle(osc, 0.75f, c + Offset(0f, -1.7f), style = Stroke(0.4f))
    drawLine(osc, c + Offset(0f, -0.9f), c + Offset(0f, 1.9f), 2.5f, StrokeCap.Round)
    drawLine(cromo, c + Offset(0f, -0.9f), c + Offset(0f, 1.8f), 1.9f, StrokeCap.Round)
    drawLine(claro, c + Offset(-0.35f, -0.8f), c + Offset(-0.35f, 1.6f), 0.55f, StrokeCap.Round)
    if (abierta <= 0f) drawLine(osc, c + Offset(-0.95f, 0.1f), c + Offset(0.95f, 0.1f), 0.3f)
    else {
        // La tapa, girada hacia fuera, y la boca oscura.
        val tapa = c + Offset(1.7f * abierta, -1.7f - 0.3f * abierta)
        drawOval(luz.tono(FRENTE_BAQUELITA), Offset(c.x - 0.8f, c.y - 1.7f), Size(1.6f, 0.9f))
        drawLine(osc, tapa + Offset(-0.7f, 0.3f), tapa + Offset(0.7f, -0.5f), 1.5f, StrokeCap.Round); drawLine(claro, tapa + Offset(-0.6f, 0.1f), tapa + Offset(0.6f, -0.6f), 0.7f, StrokeCap.Round)
    }
}

/** El auricular de baquelita, colgado del cuello de borrego por su cordón, con el piloto rojo encendido. */
private fun DrawScope.auricularFrente(k: TroncoFrente, luz: LuzGato) {
    val c = k.enCuello(-1.75f, 3.7f) + Offset(-0.6f * k.s, 2.3f)
    val baquelita = luz.tono(FRENTE_BAQUELITA)
    drawLine(baquelita, k.enCuello(-1.75f, 3.7f) + Offset(0f, 0.6f), c, 0.5f, StrokeCap.Round)
    drawCircle(luz.tono(FRENTE_PUNTO_LUZ), 1.75f, c); drawCircle(baquelita, 1.45f, c)
    drawCircle(luz.tono(FRENTE_CROMO), 0.75f, c, style = Stroke(0.25f))
    if (luz.noche > 0.05f) drawCircle(Brush.radialGradient(listOf(FRENTE_PILOTO.copy(alpha = 0.32f * luz.noche), Color.Transparent), c, 3f), 3f, c)
    drawCircle(FRENTE_PILOTO, 0.48f, c)
}

/** El gato de Frente exterior. Sus dos acciones están en `PelajeFrenteAcciones.kt`. */
internal val PELAJE_FRENTE = Pelaje(
    manto = FRENTE_MANTO, claro = FRENTE_CLARO, marca = FRENTE_MARCA, dibujo = DibujoPelaje.LISO, ojos = FRENTE_OJOS,
    nariz = FRENTE_NARIZ, accesorio = puestoFrente,
    especiales = listOf(
        EspecialGato("esconde un microfilm en el collar", true, 8, ::poseMicrofilmFrente, microfilmDelGatoFrente),
        EspecialGato("persigue una chispa del soplete", false, 8, ::poseChispaFrente, chispaDelGatoFrente),
    ),
)
