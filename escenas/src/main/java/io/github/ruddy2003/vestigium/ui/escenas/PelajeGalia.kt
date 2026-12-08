package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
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
//  Galia: gato montés europeo, con su torques de oro fino y un brillo frío de plata en el lomo
// =====================================================================
//
// Sale del gato de pixel del tema (`assets/gato/galia_*`, `herramientas/gato/gato21.py`): el pardo atigrado del gato montés
// (#857057, con sus rayas del #2E2720 y del #473C2F), los ojos de un verde amarillo (#BFC24E), la nariz rojiza (#B0704E) y,
// al cuello, el torques de oro, rígido y torcido como una cuerda, abierto en la garganta con sus dos remates.
//
// - **El montés** **[Diseño propio]**, de lo que lo distingue del atigrado de casa: la raya oscura del espinazo, las rayas
//   finas y quebradas de los flancos (entre las anchas que pinta el motor), las barras de la pata de delante y la punta de
//   la cola negra y roma. Las rayas van por dentro del cuerpo: la del espinazo no llega al canto, para que no se lea
//   como un contorno.
// - **La plata del de pixel, solo en toques:** el de pixel va repujado en plata; aquí queda en unos toques cortos de brillo
//   frío a lo largo del lomo (gris plata de día, azulado de noche), sin contorno negro. Solo de perfil y de tres cuartos.
// - **El torques:** de oro fino, con sus vueltas de cuerda; se ve la mitad de delante (la de detrás la tapa el cuello), y
//   los dos remates en la garganta, el de este lado más grande. Visto desde arriba un poco, como el resto del cuadro: lo de
//   delante queda más bajo. De espaldas se ve solo la vuelta de la nuca. Es metal: guarda su color más que el pelo.
//
// Sus dos acciones están en `PelajeGaliaAcciones.kt`.
//
// Lo que no se puede con el `Pelaje` de hoy (se anota para el autor): la cola del montés es gruesa de punta a punta, y
// el grueso de la cola lo da el motor (el accesorio no sabe por dónde va); aquí solo se le pone la punta negra y roma. Las
// barras van en la pata de delante de este lado, la única que el accesorio sabe dónde está.

internal val GA_MANTO = Color(0xFF857057)
private val GA_CLARO = Color(0xFFCFC6AE)
internal val GA_MARCA = Color(0xFF2E2720)
internal val GA_OJOS = Color(0xFFBFC24E)
private val GA_NARIZ = Color(0xFFB0704E)
/** Las rayas finas: el pardo oscuro del de pixel. */
private val GA_RAYA = Color(0xFF473C2F)
private val GA_PLATA = Color(0xFFDADBD8)
private val GA_PLATA_NOCHE = Color(0xFFB2BED8)
internal val GA_ORO = Color(0xFFC9962B)
internal val GA_ORO_OSC = Color(0xFF4A3410)
internal val GA_ORO_LUZ = Color(0xFFF0D27A)
private val GA_ORO_BRILLO = Color(0xFFFFF0BE)

private fun unidadGa(v: Offset, siNo: Offset = Offset(1f, 0f)) = sqrt(v.x * v.x + v.y * v.y).let { if (it < 0.001f) siNo else v / it }

/**
 * El tronco del gato en una postura (como `Tronco` en `Pelajes.kt`): [en] da el punto a [t] del camino de la cadera (0)
 * al hombro (1) y a [h] del lomo (1 el lomo, 0 el medio, −1 el vientre); [s] y [co], desde dónde se le ve.
 */
private class TroncoGa(val p: PuntosGato) {
    private val angulo = (PI / 2 * (1f - p.giro.coerceIn(-1f, 1f))).toFloat()
    val s = sin(angulo).coerceIn(0f, 1f); val co = cos(angulo).coerceIn(-1f, 1f)
    val deEspaldas = p.giro < -0.75f; val deFrente = p.giro > 0.75f
    private val medio = p.lomo + Offset(0f, 3.9f)
    val dir = unidadGa(p.hombro - p.cadera)
    val arriba = Offset(dir.y, -dir.x)
    /** Del hombro a la cabeza, y hacia la nuca (de lado, atrás y arriba). */
    val cuello = unidadGa(p.cabeza - p.hombro, Offset(0f, -1f))
    val nuca = Offset(cuello.y, -cuello.x)
    fun centro(t: Float): Offset = if (t < 0.5f) p.cadera + (medio - p.cadera) * (t * 2f) else medio + (p.hombro - medio) * ((t - 0.5f) * 2f)
    fun radio(t: Float) = if (t < 0.5f) Gatuno.R_GRUPA + (3.9f - Gatuno.R_GRUPA) * t * 2f else 3.9f + (Gatuno.R_PECHO - 3.9f) * (t - 0.5f) * 2f
    fun en(t: Float, h: Float): Offset = centro(t) + arriba * (h * radio(t))
    /** El tronco por dentro, [menos] más chico que el del motor: donde se puede pintar sin salirse del gato. */
    fun dentro(menos: Float = 0.35f): Path = Path().apply { for (i in 0..10) { val t = i / 10f; addOval(Rect(centro(t), radio(t) - menos)) } }
}

/**
 * La pata de delante de este lado, como la pinta el motor (`GatoDibujo.kt`: de dónde nace, dónde dobla y cómo se afina),
 * para ponerle encima sus barras, o para que lo que el gato tiene delante no la tape.
 */
internal class PataGa(p: PuntosGato) {
    private val angulo = (PI / 2 * (1f - p.giro.coerceIn(-1f, 1f))).toFloat()
    val s = sin(angulo).coerceIn(0f, 1f); private val co = cos(angulo).coerceIn(-1f, 1f)
    val raiz = p.hombro + Offset(1.2f * s - 2.1f * co, 0.6f)
    val pie = p.manoC
    private val comba: Offset

    init {
        val a = Gatuno.BRAZO; val b = Gatuno.ANTEBRAZO
        val v = pie - raiz
        val codo = if (sqrt(v.x * v.x + v.y * v.y) >= a + b - 0.05f) raiz + v * (a / (a + b)) else {
            val recta = (raiz + pie) / 2f
            val j = recta + (Gatuno.articulacion(raiz, pie, a, b, false) - recta) * s
            Offset(j.x, minOf(j.y, -1f))
        }
        comba = codo + (codo - (raiz + pie) / 2f) * 0.45f
    }

    fun en(t: Float): Offset { val q = 1f - t; return raiz * (q * q) + comba * (2f * q * t) + pie * (t * t) }
    fun radio(t: Float) = (3.4f + (2f - 3.4f) * sqrt(t)) / 2f
    /** La pata entera, con la zarpa, [mas] más gruesa que la del motor. */
    fun forma(mas: Float = 0f): Path = Path().apply {
        for (i in 0..14) { val t = i / 14f; addOval(Rect(en(t), radio(t) + mas)) }
        addOval(Rect(pie.x - 1.2f * s - 1.6f * abs(co) - mas, pie.y - 2.1f - mas, pie.x + 2.8f * s + 1.6f * abs(co) + mas, pie.y + 0.2f + mas))
    }
}

/** Pinta [bloque] sin tapar la cabeza (salvo de espaldas) ni, de espaldas, la cola en alto (como en `Pelajes.kt`). */
private inline fun DrawScope.sinTaparCabezaGa(p: PuntosGato, crossinline bloque: DrawScope.() -> Unit) {
    if (p.giro >= -0.25f) {
        clipPath(Path().apply { addOval(Rect(p.cabeza, Gatuno.R_CABEZA + 0.2f)) }, ClipOp.Difference) { bloque() }
        return
    }
    val angulo = (PI / 2 * (1f - p.giro.coerceIn(-1f, 1f))).toFloat()
    val raiz = p.cadera + Offset(-4f * sin(angulo).coerceIn(0f, 1f), -1.4f - 2.2f * abs(cos(angulo)))
    val v = p.puntaCola - raiz
    if (sqrt(v.x * v.x + v.y * v.y) < 2f) { bloque(); return }
    val n = unidadGa(v).let { Offset(-it.y, it.x) } * 2.6f
    clipPath(Path().apply { moveTo(raiz + n); lineTo(p.puntaCola + n); lineTo(p.puntaCola - n); lineTo(raiz - n); close() }, ClipOp.Difference) { bloque() }
}

/** Lo puesto: las rayas del montés, la plata, las barras de la pata, el torques y la punta negra de la cola. */
private val puestoGalia: DrawScope.(PuntosGato, LuzGato) -> Unit = { p, luz ->
    val k = TroncoGa(p)
    clipRect(-60f, -80f, 60f, 0.2f) {
        puntaNegra(k, luz)
        sinTaparCabezaGa(p) {
            // Sentado el tronco queda casi de pie y lo tapa el anca: ahí las rayas del lomo se leerían como arañazos.
            if (!k.deEspaldas && !k.deFrente && k.s > 0.3f && abs(k.dir.y) < 0.6f) { rayas(k, luz); plata(k, luz) }
            if (p.giro >= -0.25f) barras(PataGa(p), luz)
            torques(k, luz)
        }
    }
}

// ---------------------------------------------------------------- El pelo del montés

/** Dónde caen las rayas finas de los flancos (a qué altura del camino de la cadera al hombro) y si van quebradas. */
private val RAYAS = listOf(0.24f to true, 0.47f to false, 0.7f to true, 0.9f to false)

/**
 * La raya del espinazo (una banda oscura y blanda a lo largo del lomo, por dentro del canto) y las rayas finas de los
 * flancos: van por la mitad de abajo, bajo las anchas del motor, y no entre ellas (si no, el lomo se lee como un peine),
 * con una curva; las quebradas, en dos trazos.
 */
private fun DrawScope.rayas(k: TroncoGa, luz: LuzGato) {
    val raya = luz.tono(GA_RAYA)
    clipPath(k.dentro()) {
        val lomo = Path().apply { moveTo(k.en(0.04f, 0.78f)); for (i in 1..9) lineTo(k.en(0.04f + i * 0.1f, 0.8f)) }
        drawPath(lomo, raya.copy(alpha = 0.22f * k.s), style = Stroke(1.7f, cap = StrokeCap.Round))
        drawPath(lomo, raya.copy(alpha = 0.3f * k.s), style = Stroke(0.7f, cap = StrokeCap.Round))
        for ((t, quebrada) in RAYAS) {
            val a = k.en(t + 0.02f, 0.3f); val b = k.en(t - 0.02f, 0.0f); val c = k.en(t - 0.01f, -0.3f); val d = k.en(t + 0.03f, -0.68f)
            val tinta = raya.copy(alpha = 0.4f * k.s)
            if (quebrada) {
                drawPath(Path().apply { moveTo(a); cubicTo(a + (b - a) * 0.5f + k.dir * -0.3f, b, (b + c) / 2f) }, tinta, style = Stroke(0.48f, cap = StrokeCap.Round))
                drawPath(Path().apply { moveTo(c + (d - c) * 0.15f); cubicTo(c + (d - c) * 0.45f, d + k.dir * -0.2f, d) }, tinta, style = Stroke(0.42f, cap = StrokeCap.Round))
            } else {
                drawPath(Path().apply { moveTo(a); cubicTo(b + k.dir * -0.3f, c, d) }, tinta, style = Stroke(0.46f, cap = StrokeCap.Round))
            }
        }
    }
}

/** Dónde caen los toques de plata: (a qué altura del camino de la cadera al hombro; a qué altura del lomo). */
private val TOQUES_PLATA = listOf(
    0.1f to 0.7f, 0.19f to 0.88f, 0.3f to 0.66f, 0.4f to 0.9f, 0.5f to 0.72f, 0.6f to 0.9f, 0.69f to 0.68f, 0.79f to 0.86f, 0.88f to 0.7f,
)

/**
 * El brillo frío de la plata del de pixel: toques cortos a lo largo del lomo, a los dos lados de la raya del espinazo, más
 * claros cuanto más arriba; gris plata de día y azulado de noche. Sin contorno.
 */
private fun DrawScope.plata(k: TroncoGa, luz: LuzGato) {
    val tinte = lerp(GA_PLATA, GA_PLATA_NOCHE, luz.noche)
    val color = lerp(luz.tono(tinte), tinte, 0.3f)
    clipPath(k.dentro(0.15f)) {
        for ((i, th) in TOQUES_PLATA.withIndex()) {
            val (t, h) = th
            val c = k.en(t, h)
            val u = unidadGa(k.dir + k.arriba * (((i * 37) % 7 - 3) * 0.06f))
            val largo = 0.8f + (i % 3) * 0.25f
            drawLine(color.copy(alpha = (0.1f + 0.24f * h) * (0.8f + 0.2f * (i % 2))), c - u * largo, c + u * largo, 0.42f, StrokeCap.Round)
        }
    }
}

/**
 * Las barras de la pata de delante del montés: tres, de través, en lo alto del antebrazo. Solo si la pata baja (no si
 * está echado con las manos delante ni si se lame la mano).
 */
private fun DrawScope.barras(pata: PataGa, luz: LuzGato) {
    if (pata.pie.y - pata.raiz.y < 7f || pata.s < 0.2f) return
    val marca = luz.tono(GA_MARCA)
    clipPath(pata.forma(-0.15f)) {
        for ((i, t) in listOf(0.46f, 0.6f, 0.74f).withIndex()) {
            val c = pata.en(t)
            val v = unidadGa(pata.en(t + 0.03f) - pata.en(t - 0.03f), Offset(0f, 1f))
            val n = Offset(-v.y, v.x) * (pata.radio(t) + 0.4f)
            drawLine(marca.copy(alpha = 0.62f - 0.08f * i), c + n - v * 0.25f, c - n + v * 0.25f, 0.62f - 0.06f * i, StrokeCap.Round)
        }
    }
}

/**
 * La punta de la cola, negra y roma: una bola oscura un poco más gruesa que la cola en su punta, con su luz. Si la punta
 * queda detrás del cuerpo o de la cabeza, no se pinta encima de ellos.
 */
private fun DrawScope.puntaNegra(k: TroncoGa, luz: LuzGato) {
    val punta = k.p.puntaCola
    val marca = luz.tono(GA_MARCA)
    fun bola() {
        drawCircle(marca.copy(alpha = 0.9f), 1.12f, punta)
        drawCircle(lerp(marca, luz.brillo, 0.3f).copy(alpha = 0.35f), 0.45f, punta + Offset(-0.3f, -0.45f))
    }
    if (k.deEspaldas) { bola(); return }
    clipPath(k.dentro(0f), ClipOp.Difference) {
        clipPath(Path().apply { addOval(Rect(k.p.cabeza, Gatuno.R_CABEZA)) }, ClipOp.Difference) { bola() }
    }
}

// ---------------------------------------------------------------- El torques

/** Dónde se abre el torques: el hueco de la garganta entre los dos remates, en radianes de la vuelta. */
private const val HUECO = 0.36f

/**
 * El torques: un aro de oro fino en la base del cuello, torcido como una cuerda, abierto en la garganta con un remate a
 * cada lado. Se piensa en el espacio: la vuelta rodea el cuello y se ve la parte que queda hacia quien mira; la de
 * detrás la tapa el cuello. Lo de delante queda un poco más bajo (se ve desde arriba).
 */
private fun DrawScope.torques(k: TroncoGa, luz: LuzGato) {
    val p = k.p
    val a = p.hombro + Offset(0.8f * k.s, -1f); val b = p.cabeza + Offset(-1.8f * k.s, 2f)
    val centro = a + (b - a) * 0.3f
    val r = 3.3f
    // Hacia la garganta: lo que de perfil va hacia delante, de frente viene hacia quien mira.
    val gorja = Offset(-k.nuca.x, -k.nuca.y)
    val adelante = Offset(gorja.x * k.s, gorja.y)
    fun hondo(fi: Float) = cos(fi) * gorja.x * k.co - sin(fi) * k.s
    fun en(fi: Float) = centro + adelante * (r * cos(fi)) + Offset(k.co * r * sin(fi), 0.3f * r * hondo(fi))
    val oro = lerp(luz.tono(GA_ORO), GA_ORO, 0.4f)
    val osc = lerp(luz.tono(GA_ORO_OSC), GA_ORO_OSC, 0.3f)
    val claro = lerp(luz.tono(GA_ORO_LUZ), GA_ORO_LUZ, 0.45f)
    val brillo = lerp(luz.tono(GA_ORO_BRILLO), luz.brillo, 0.4f)
    // El remate de detrás, si asoma, antes que la vuelta; el de este lado, después.
    val r1 = HUECO; val r2 = (2.0 * PI).toFloat() - HUECO
    val (lejos, cerca) = if (hondo(r1) < hondo(r2)) r1 to r2 else r2 to r1
    if (hondo(lejos) > -0.55f) remate(en(lejos), 0.46f, oro, osc, claro, brillo, true)
    // La vuelta, en tramos: solo los que quedan hacia quien mira. Debajo, el canto oscuro; encima, el oro y su luz.
    val n = 40
    for (pasada in 0..3) for (i in 0 until n) {
        val f0 = r1 + (r2 - r1) * i / n; val f1 = r1 + (r2 - r1) * (i + 1) / n
        if (hondo((f0 + f1) / 2f) < -0.06f) continue
        val p0 = en(f0); val p1 = en(f1)
        when (pasada) {
            0 -> drawLine(osc.copy(alpha = 0.85f), p0 + Offset(0f, 0.1f), p1 + Offset(0f, 0.1f), 0.8f, StrokeCap.Round)
            1 -> drawLine(oro, p0, p1, 0.52f, StrokeCap.Round)
            2 -> drawLine(claro.copy(alpha = 0.8f), p0 + Offset(0f, -0.14f), p1 + Offset(0f, -0.14f), 0.17f, StrokeCap.Round)
            // Las vueltas de la cuerda: una raya fina de través, en diagonal, cada tres tramos.
            3 -> if (i % 3 == 0) {
                val v = unidadGa(p1 - p0); val nn = Offset(-v.y, v.x)
                drawLine(osc.copy(alpha = 0.5f), p0 + nn * 0.24f - v * 0.12f, p0 - nn * 0.24f + v * 0.2f, 0.12f)
            }
        }
    }
    if (hondo(cerca) > -0.55f) remate(en(cerca), 0.62f, oro, osc, claro, brillo, false)
}

/** Un remate del torques: una bola de oro con su canto oscuro y su brillo; el de detrás, más chico y más apagado. */
private fun DrawScope.remate(c: Offset, radio: Float, oro: Color, osc: Color, claro: Color, brillo: Color, detras: Boolean) {
    drawCircle(osc.copy(alpha = 0.85f), radio + 0.14f, c + Offset(0.05f, 0.1f))
    drawCircle(Brush.radialGradient(listOf(claro, oro, osc), c + Offset(-radio * 0.35f, -radio * 0.4f), radio * 1.5f), radio, c)
    if (!detras) drawCircle(brillo.copy(alpha = 0.9f), radio * 0.3f, c + Offset(-radio * 0.35f, -radio * 0.4f))
}

/** El gato de Galia. Sus dos acciones están en `PelajeGaliaAcciones.kt`. */
internal val PELAJE_GALIA = Pelaje(
    manto = GA_MANTO, claro = GA_CLARO, marca = GA_MARCA, dibujo = DibujoPelaje.ATIGRADO, ojos = GA_OJOS,
    nariz = GA_NARIZ, accesorio = puestoGalia,
    especiales = listOf(
        EspecialGato("se esconde entre el muérdago", false, 8, ::poseMuerdago, muerdagoDelGato),
        EspecialGato("toca con la pata su reflejo en el agua del manantial", true, 8, ::poseReflejo, aguaDelGato),
    ),
)
