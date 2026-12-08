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
//  Art nouveau: atigrado crema y caramelo, como en un cartel litografiado, con su lazo de seda malva
// =====================================================================
//
// Sale del gato de pixel del tema (`assets/gato/nouveau_*`, `herramientas/gato/gato21.py`): el crema (#EBD3A3) con las
// rayas de caramelo (#CF9A5E), el claro de marfil (#F6ECD4), los ojos de un verde de oliva claro (#B2C064), la nariz de
// rosa viejo (#C98E99) y, al cuello, un lazo de seda malva (#B48AB0) con su lazada en la garganta y las puntas cortadas
// en V. El de pixel tiene la sombra violeta (#7E6F9A).
//
// - **Las tintas planas** **[Diseño propio]**: el motor pinta las rayas anchas y blandas del atigrado; encima, las mismas
//   rayas en tinta plana, de canto limpio y que se afinan hacia el vientre, como las recorta la piedra del litógrafo. Solo
//   de perfil y de tres cuartos, con el cuerpo tendido; sentado, el muslo lleva sus dos rayas en arco.
// - **El crachis**: el salpicado fino de la tinta (la sombra del cartel de 1900, que se hacía cepillando la tinta sobre
//   una rejilla): puntos menudos de la sombra violeta en la mitad de abajo del cuerpo, más espesos cuanto más abajo. A
//   tamaño de teléfono se lee como una sombra con grano; de cerca, como puntos.
// - **El lazo**: una cinta ancha de seda que rodea el cuello (se ve la vuelta que queda hacia quien mira, como el torques
//   de Galia), la lazada en la garganta (dos lazos, el nudo) y las dos puntas, que caen y acaban en V. Es seda: guarda su
//   color algo más que el pelo y tiene su brillo arriba.
// - **De noche**: un filo de luz por el canto del lomo, dorado si le da el gas y azul si le da la luna (lo dice el color
//   de la luz que le pone el cuadro, `EscenaNouveau.luzDelGato`), con el cuerpo tendido; sentado, la luz de arriba la
//   pone el motor.
// - **De espaldas**: las rayas de través por el lomo, en uve abierta (el motor no pinta rayas de espaldas).
//
// Lo que no se lleva al cuadro (se anota para el autor): **el contorno de pluma** del de pixel (la tinta negra alrededor,
// como en el cartel). Ningún gato del cuadro lleva contorno negro (la guía de las escenas lo prohíbe), y el motor ya le
// pone su borde oscuro y blando.
//
// Sus dos acciones están en `PelajeNouveauAcciones.kt`.

internal val NV_MANTO = Color(0xFFEBD3A3)
private val NV_CLARO = Color(0xFFF6ECD4)
internal val NV_MARCA = Color(0xFFCF9A5E)
internal val NV_OJOS = Color(0xFFB2C064)
private val NV_NARIZ = Color(0xFFC98E99)
/** La sombra violeta del de pixel: la tinta del crachis. */
private val NV_SOMBRA = Color(0xFF7E6F9A)
internal val NV_MALVA = Color(0xFFB48AB0)
internal val NV_MALVA_OSC = Color(0xFF8E6AA8)
internal val NV_MALVA_HONDO = Color(0xFF6A4E80)
internal val NV_MALVA_LUZ = Color(0xFFE2C8DC)
internal val NV_GAS = Color(0xFFF6D58C)
internal val NV_LUNA = Color(0xFFC4D0EE)

internal fun unidadNv(v: Offset, siNo: Offset = Offset(1f, 0f)) = sqrt(v.x * v.x + v.y * v.y).let { if (it < 0.001f) siNo else v / it }

/** Un número fijo entre 0 y 1 para la semilla [i] (el crachis cae siempre igual). */
internal fun azarNv(i: Int): Float {
    var h = i * 374761393 + 668265263
    h = (h xor (h ushr 13)) * 1274126177
    h = h xor (h ushr 16)
    return (h and 0xFFFFFF) / 16777216f
}

/**
 * El tronco del gato en una postura (como `TroncoGa` de Galia): [en] da el punto a [t] del camino de la cadera (0) al
 * hombro (1) y a [h] del lomo (1 el lomo, 0 el medio, −1 el vientre); [s] y [co], desde dónde se le ve.
 */
internal class TroncoNv(val p: PuntosGato) {
    private val angulo = (PI / 2 * (1f - p.giro.coerceIn(-1f, 1f))).toFloat()
    val s = sin(angulo).coerceIn(0f, 1f); val co = cos(angulo).coerceIn(-1f, 1f)
    val deEspaldas = p.giro < -0.75f; val deFrente = p.giro > 0.75f
    private val medio = p.lomo + Offset(0f, 3.9f)
    val dir = unidadNv(p.hombro - p.cadera)
    val arriba = Offset(dir.y, -dir.x)
    /** Del hombro a la cabeza, y hacia la nuca (de lado, atrás y arriba). */
    val cuello = unidadNv(p.cabeza - p.hombro, Offset(0f, -1f))
    val nuca = Offset(cuello.y, -cuello.x)
    /** Tendido: de perfil o de tres cuartos y con el cuerpo más echado que de pie (no sentado). */
    val tendido = !deEspaldas && !deFrente && s > 0.3f && abs(dir.y) < 0.6f
    fun centro(t: Float): Offset = if (t < 0.5f) p.cadera + (medio - p.cadera) * (t * 2f) else medio + (p.hombro - medio) * ((t - 0.5f) * 2f)
    fun radio(t: Float) = if (t < 0.5f) Gatuno.R_GRUPA + (3.9f - Gatuno.R_GRUPA) * t * 2f else 3.9f + (Gatuno.R_PECHO - 3.9f) * (t - 0.5f) * 2f
    fun en(t: Float, h: Float): Offset = centro(t) + arriba * (h * radio(t))
    /** El tronco por dentro, [menos] más chico que el del motor: donde se puede pintar sin salirse del gato. */
    fun dentro(menos: Float = 0.35f): Path = Path().apply { for (i in 0..10) { val t = i / 10f; addOval(Rect(centro(t), radio(t) - menos)) } }
}

/** Pinta [bloque] sin tapar la cabeza (salvo de espaldas, que la cabeza queda detrás). */
private inline fun DrawScope.sinTaparCabezaNv(p: PuntosGato, crossinline bloque: DrawScope.() -> Unit) {
    if (p.giro < -0.25f) { bloque(); return }
    clipPath(Path().apply { addOval(Rect(p.cabeza, Gatuno.R_CABEZA + 0.2f)) }, ClipOp.Difference) { bloque() }
}

/** Lo puesto: las rayas en tinta plana, el crachis, el filo de la noche y el lazo. */
private val puestoNouveau: DrawScope.(PuntosGato, LuzGato) -> Unit = { p, luz ->
    val k = TroncoNv(p)
    clipRect(-60f, -80f, 60f, 0.2f) {
        sinTaparCabezaNv(p) {
            crachis(k, luz)
            if (k.tendido) rayasPlanas(k, luz) else if (k.deEspaldas) rayasDeEspaldas(k, luz) else if (!k.deFrente && k.s > 0.3f) muslo(k, luz)
            filoDeNoche(k, luz)
        }
        lazo(k, luz)
    }
}

// ---------------------------------------------------------------- El pelo del cartel

/** Dónde caen las rayas del motor (a qué altura del camino de la cadera al hombro): las planas van encima de ellas. */
private val RAYAS = listOf(0.14f, 0.38f, 0.62f, 0.86f)

/**
 * Las rayas en tinta plana: cuñas de canto limpio que bajan del lomo y se afinan hacia el vientre, un poco echadas hacia
 * atrás, encima de las blandas del motor; entre ellas, una corta. No pasan del canto del cuerpo.
 */
private fun DrawScope.rayasPlanas(k: TroncoNv, luz: LuzGato) {
    val tinta = luz.tono(NV_MARCA).copy(alpha = 0.78f * k.s)
    clipPath(k.dentro(0.25f)) {
        for ((i, t) in RAYAS.withIndex()) cuna(k, t, if (i % 2 == 0) -0.12f else -0.32f, 1.35f, tinta)
        for (t in listOf(0.26f, 0.5f, 0.74f)) cuna(k, t, 0.42f, 0.8f, tinta)
    }
}

/** Una raya: nace en el lomo con [ancho] y acaba en punta a la altura [hasta] (de 1 el lomo a −1 el vientre). */
private fun DrawScope.cuna(k: TroncoNv, t: Float, hasta: Float, ancho: Float, tinta: Color) {
    val v = k.dir * (ancho / 2f)
    val a = k.en(t, 1.1f); val b = k.en(t - 0.035f, hasta); val m = k.en(t - 0.01f, (1.1f + hasta) / 2f)
    drawPath(Path().apply {
        moveTo(a + v); cubicTo(a + v * 0.9f + k.arriba * -1f, m + v * 0.55f, b)
        cubicTo(m - v * 0.45f, a - v * 0.9f + k.arriba * -1f, a - v); close()
    }, tinta)
}

/** Sentado: el muslo, con dos rayas en arco que siguen su curva. */
private fun DrawScope.muslo(k: TroncoNv, luz: LuzGato) {
    val c = k.p.cadera + Offset(0.3f, 0.4f)
    val tinta = luz.tono(NV_MARCA).copy(alpha = 0.7f * k.s)
    clipPath(k.dentro(0.4f)) {
        for ((j, r) in listOf(2.3f, 3.6f).withIndex()) {
            val desde = -150f + 18f * j; val hasta = -48f
            val n = 10
            val fuera = Path(); val dentro = Path()
            for (i in 0..n) {
                val a = ((desde + (hasta - desde) * i / n) * PI / 180f).toFloat()
                val ancho = 0.75f * sin(PI.toFloat() * i / n).coerceAtLeast(0.15f)
                val pf = c + Offset(cos(a), sin(a)) * (r + ancho / 2f); val pd = c + Offset(cos(a), sin(a)) * (r - ancho / 2f)
                if (i == 0) { fuera.moveTo(pf); dentro.moveTo(pd) } else { fuera.lineTo(pf); dentro.lineTo(pd) }
            }
            val forma = Path().apply {
                addPath(fuera)
                for (i in n downTo 0) {
                    val a = ((desde + (hasta - desde) * i / n) * PI / 180f).toFloat()
                    val ancho = 0.75f * sin(PI.toFloat() * i / n).coerceAtLeast(0.15f)
                    lineTo(c + Offset(cos(a), sin(a)) * (r - ancho / 2f))
                }
                close()
            }
            drawPath(forma, tinta)
        }
    }
}

/**
 * El crachis: puntos menudos de la sombra violeta en la mitad de abajo del cuerpo (la de abajo en la pantalla, sea cual
 * sea la postura: el vientre de pie, el anca y el pecho bajo sentado), más espesos y más oscuros cuanto más abajo.
 * Siempre los mismos.
 */
private fun DrawScope.crachis(k: TroncoNv, luz: LuzGato) {
    val tinta = luz.tono(NV_SOMBRA)
    var arriba = 0f; var abajo = -80f
    for (i in 0..10) { val c = k.centro(i / 10f); val r = k.radio(i / 10f); arriba = minOf(arriba, c.y - r); abajo = maxOf(abajo, c.y + r) }
    val medio = (arriba + abajo) / 2f
    if (abajo - medio < 0.5f) return
    clipPath(k.dentro(0.3f)) {
        for (i in 0 until 340) {
            val t = azarNv(i * 5)
            val ang = (azarNv(i * 5 + 1) * 2.0 * PI).toFloat()
            val rr = sqrt(azarNv(i * 5 + 2)) * (k.radio(t) - 0.3f)
            val c = k.centro(t) + Offset(cos(ang), sin(ang)) * rr
            val bajo = ((c.y - medio) / (abajo - medio)).coerceIn(0f, 1f)
            if (bajo <= 0f || azarNv(i * 5 + 3) > 0.3f + 0.7f * bajo) continue
            drawCircle(tinta.copy(alpha = 0.2f + 0.4f * bajo), 0.08f + 0.1f * azarNv(i * 5 + 4), c)
        }
    }
}

/** De espaldas: las rayas de través por el lomo, en uve abierta, que se afinan hacia los lados. */
private fun DrawScope.rayasDeEspaldas(k: TroncoNv, luz: LuzGato) {
    val tinta = luz.tono(NV_MARCA).copy(alpha = 0.72f)
    clipPath(k.dentro(0.35f)) {
        for (t in listOf(0.28f, 0.48f, 0.68f, 0.86f)) {
            val c = k.centro(t); val w = k.radio(t) * 0.9f
            val raya = Path().apply { moveTo(c + Offset(-w, 0.9f)); cubicTo(c + Offset(-w * 0.5f, 0.1f), c + Offset(-0.3f, -0.4f), c + Offset(0f, -0.4f)); cubicTo(c + Offset(0.3f, -0.4f), c + Offset(w * 0.5f, 0.1f), c + Offset(w, 0.9f)) }
            drawPath(raya, tinta, style = Stroke(0.8f, cap = StrokeCap.Round))
        }
    }
}

/**
 * De noche, el filo de luz por el canto del lomo: dorado del gas o azul de la luna, según de qué color es la luz que le da
 * (la del cuadro): una luz fina justo en el canto, que se apaga hacia la grupa y hacia el cuello. Solo con el cuerpo
 * tendido (sentado, el canto de arriba es el hombro, y ahí ya le da la luz del motor).
 */
private fun DrawScope.filoDeNoche(k: TroncoNv, luz: LuzGato) {
    if (luz.noche < 0.05f || !k.tendido) return
    val calido = ((luz.brillo.red - luz.brillo.blue) / 0.25f).coerceIn(0f, 1f)
    val filo = lerp(NV_LUNA, NV_GAS, calido)
    val nucleo = lerp(filo, Color.White, 0.25f)
    clipPath(k.dentro(0f)) {
        for (i in 0 until 12) {
            val t0 = 0.04f + i * 0.076f; val t1 = t0 + 0.076f
            val a = k.en(t0, 0.97f); val b = k.en(t1, 0.97f)
            val fuerza = sin(PI.toFloat() * (i + 0.5f) / 12f) * luz.noche * k.s
            drawLine(filo.copy(alpha = 0.3f * fuerza), a, b, 1.3f, StrokeCap.Round)
            drawLine(nucleo.copy(alpha = 0.6f * fuerza), a, b, 0.5f, StrokeCap.Round)
        }
    }
}

// ---------------------------------------------------------------- El lazo

/**
 * El lazo: una cinta ancha de seda malva en la base del cuello, la lazada en la garganta y las dos puntas, que caen y
 * acaban en V. La vuelta se piensa en el espacio (como el torques de Galia): se ve la parte que queda hacia quien mira; lo
 * de delante, un poco más bajo. De espaldas se ve la vuelta de la nuca y asoman las puntas de los lazos.
 */
private fun DrawScope.lazo(k: TroncoNv, luz: LuzGato) {
    val p = k.p
    val a = p.hombro + Offset(0.8f * k.s, -1f); val b = p.cabeza + Offset(-1.8f * k.s, 2f)
    val centro = a + (b - a) * 0.3f
    val r = 3.35f
    val gorja = Offset(-k.nuca.x, -k.nuca.y)
    val adelante = Offset(gorja.x * k.s, gorja.y)
    fun hondo(fi: Float) = cos(fi) * gorja.x * k.co - sin(fi) * k.s
    fun en(fi: Float) = centro + adelante * (r * cos(fi)) + Offset(k.co * r * sin(fi), 0.3f * r * hondo(fi))
    val seda = lerp(luz.tono(NV_MALVA), NV_MALVA, 0.25f)
    val osc = lerp(luz.tono(NV_MALVA_HONDO), NV_MALVA_HONDO, 0.15f)
    val medio = lerp(luz.tono(NV_MALVA_OSC), NV_MALVA_OSC, 0.2f)
    val brillo = lerp(lerp(luz.tono(NV_MALVA_LUZ), NV_MALVA_LUZ, 0.3f), luz.brillo, 0.25f)
    // La vuelta, en tramos: solo los que quedan hacia quien mira. Debajo, el canto en sombra; encima, la seda y su brillo.
    val n = 44
    for (pasada in 0..2) for (i in 0 until n) {
        val f0 = (2.0 * PI).toFloat() * i / n; val f1 = (2.0 * PI).toFloat() * (i + 1) / n
        if (hondo((f0 + f1) / 2f) < -0.06f) continue
        val p0 = en(f0); val p1 = en(f1)
        when (pasada) {
            0 -> drawLine(osc.copy(alpha = 0.8f), p0 + Offset(0f, 0.2f), p1 + Offset(0f, 0.2f), 1.75f, StrokeCap.Round)
            1 -> drawLine(seda, p0, p1, 1.3f, StrokeCap.Round)
            else -> drawLine(brillo.copy(alpha = 0.7f), p0 + Offset(0f, -0.38f), p1 + Offset(0f, -0.38f), 0.34f, StrokeCap.Round)
        }
    }
    val nudo = en(0f)
    if (hondo(0f) < -0.3f) {
        // De espaldas: asoman las puntas de los dos lazos a los lados del cuello.
        for (lado in listOf(-1f, 1f)) {
            val c = en((PI / 2).toFloat() * lado) + Offset(0.9f * lado, 0.5f)
            drawOval(seda, Offset(c.x - 0.9f, c.y - 0.6f), androidx.compose.ui.geometry.Size(1.8f, 1.2f))
        }
        return
    }
    sinTaparCabezaNv(p) { lazada(nudo, k, seda, medio, osc, brillo) }
}

/**
 * La lazada en [nudo]: los dos lazos (redondos, abiertos, uno hacia delante y otro hacia atrás), las dos puntas que caen
 * con su curva y su corte en V, y el nudo encima. De perfil el lazo de delante asoma por delante del pecho.
 */
private fun DrawScope.lazada(nudo: Offset, k: TroncoNv, seda: Color, medio: Color, osc: Color, brillo: Color) {
    val ancho = 0.9f + 0.6f * abs(k.co)
    // Las puntas, primero (quedan detrás de los lazos): una cae hacia delante y otra hacia atrás, con su vuelo.
    punta(nudo, nudo + Offset(1.4f * ancho, 4.4f), Offset(1.6f, 1.2f), 1.05f, seda, medio, osc)
    punta(nudo, nudo + Offset(-0.9f * ancho, 4.0f), Offset(-1.2f, 1.6f), 0.95f, medio, osc, osc)
    for ((lado, color) in listOf(-1f to medio, 1f to seda)) {
        val dx = lado * (1.9f * ancho)
        val tip = nudo + Offset(dx * 1.25f, -0.9f + 0.2f * lado)
        val lazo = Path().apply {
            moveTo(nudo + Offset(0f, -0.35f))
            cubicTo(nudo + Offset(dx * 0.3f, -1.6f), tip + Offset(0f, -1.5f), tip + Offset(dx * 0.15f, -0.2f))
            cubicTo(tip + Offset(dx * 0.1f, 1.3f), nudo + Offset(dx * 0.45f, 1.2f), nudo + Offset(0f, 0.35f))
            close()
        }
        drawPath(Path().apply { addPath(lazo, Offset(0.25f, 0.35f)) }, osc.copy(alpha = 0.65f))
        drawPath(lazo, color)
        // El hueco del lazo (se ve su forro, en sombra) y el brillo de la seda arriba.
        drawOval(osc.copy(alpha = 0.7f), Offset(tip.x - dx * 0.38f - 0.55f, tip.y - 0.25f), androidx.compose.ui.geometry.Size(1.1f, 0.7f))
        drawLine(brillo.copy(alpha = 0.8f), nudo + Offset(dx * 0.35f, -0.95f), tip + Offset(-dx * 0.2f, -0.95f), 0.3f, StrokeCap.Round)
    }
    // El nudo, con su pliegue.
    drawOval(osc, Offset(nudo.x - 0.75f, nudo.y - 0.62f), androidx.compose.ui.geometry.Size(1.5f, 1.3f))
    drawOval(Brush.radialGradient(listOf(brillo, seda, medio), nudo + Offset(-0.25f, -0.3f), 0.9f), Offset(nudo.x - 0.62f, nudo.y - 0.55f), androidx.compose.ui.geometry.Size(1.24f, 1.08f))
}

/** Una punta del lazo: una cinta que cae de [desde] a [hasta] con su [vuelo] y acaba en un corte en V. */
private fun DrawScope.punta(desde: Offset, hasta: Offset, vuelo: Offset, ancho: Float, color: Color, sombra: Color, canto: Color) {
    val v = unidadNv(hasta - desde, Offset(0f, 1f)); val n = Offset(-v.y, v.x) * (ancho / 2f)
    val c1 = desde + (hasta - desde) * 0.35f + vuelo; val c2 = desde + (hasta - desde) * 0.7f - vuelo * 0.4f
    val cinta = Path().apply {
        moveTo(desde + n * 0.6f)
        cubicTo(c1 + n * 0.8f, c2 + n, hasta + n)
        // El corte en V: las dos esquinas, y el pico hacia dentro.
        lineTo(hasta - v * (ancho * 0.75f))
        lineTo(hasta - n)
        cubicTo(c2 - n, c1 - n * 0.8f, desde - n * 0.6f)
        close()
    }
    drawPath(Path().apply { addPath(cinta, Offset(0.2f, 0.3f)) }, canto.copy(alpha = 0.5f))
    drawPath(cinta, color)
    // Donde la cinta se tuerce, más oscura.
    clipPath(cinta) { drawCircle(sombra.copy(alpha = 0.55f), ancho * 0.9f, (c1 + c2) / 2f + n * 0.6f) }
}

/** El gato de Art nouveau. Sus dos acciones están en `PelajeNouveauAcciones.kt`. */
internal val PELAJE_NOUVEAU = Pelaje(
    manto = NV_MANTO, claro = NV_CLARO, marca = NV_MARCA, dibujo = DibujoPelaje.ATIGRADO, ojos = NV_OJOS,
    nariz = NV_NARIZ, accesorio = puestoNouveau,
    especiales = listOf(
        EspecialGato("persigue una libélula", false, 8, ::poseLibelula, libelulaDelGato),
        EspecialGato("se enrosca mientras una línea de oro dibuja la línea de látigo", true, 8, ::poseLatigo, latigoDelGato),
    ),
)
