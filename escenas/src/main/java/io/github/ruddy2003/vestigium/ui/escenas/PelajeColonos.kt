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
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cubicTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.lineTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// =====================================================================
//  Colonos: arena atigrado, con las rayas achuradas como en un grabado y el pañuelo ladrillo de lunares al cuello
// =====================================================================
//
// Sale del gato de pixel del tema (`assets/gato/colonos_*`, `herramientas/gato/gato12.py`, el grabado de la gaceta): color
// arena (#D6B48A), atigrado, con las rayas rellenas de achurado diagonal de tinta azul-negra (#1F2A3A), el pecho y el
// vientre claros (#F4ECDA) y un pañuelo ladrillo (#C0604E, su sombra #8A3A2E) con lunares crudos anudado al cuello. Las
// rayas van con el tono de las del de pixel (#9A6A3E); el achurado se pinta encima, suave, como la tinta del grabado.
//
// **[Diseño propio]**: el de pixel lleva un tricornio azul marino; aquí no lleva sombrero: el cuento no tiene tricornios
// (es un pueblo de gente de ahora que vuelve a empezar) y el calendario pide no pintar nada de la América colonial. Los
// ojos del de pixel son de tinta, todo negros, por el grabado; aquí son color de maíz seco (#C8973A), para que se le vean
// de noche a la lumbre.
//
// Sus dos acciones están en `PelajeColonosAcciones.kt`: «clava una tabla» y «toca la bombona».
//
// Lo que no se puede con el `Pelaje` de hoy: el motor pinta las rayas del atigrado solo en el lomo, la cola y la frente
// (en el de pixel le cruzan todo el cuerpo y las patas), y no las rellena; el achurado se pinta aquí, con lo puesto, sobre
// las rayas del lomo, y no llega a las patas.

internal val CO_MANTO = Color(0xFFD6B48A)
private val CO_CLARO = Color(0xFFF4ECDA)
internal val CO_RAYA = Color(0xFF9A6A3E)
internal val CO_TINTA = Color(0xFF1F2A3A)
private val CO_OJOS = Color(0xFFC8973A)
private val CO_NARIZ = Color(0xFFD98A84)
private val CO_PANUELO = Color(0xFFC0604E)
private val CO_PANUELO_LUZ = Color(0xFFDC8670)
private val CO_PANUELO_OSC = Color(0xFF8A3A2E)
private val CO_LUNAR = Color(0xFFF6EEDC)

private fun unidadCo(v: Offset, siNo: Offset = Offset(1f, 0f)) = sqrt(v.x * v.x + v.y * v.y).let { if (it < 0.001f) siNo else v / it }

/** Una forma cerrada y sin esquinas que pasa cerca de los [puntos] (como `redonda` en `Pelajes.kt`). */
internal fun redondaCo(puntos: List<Offset>): Path = Path().apply {
    val n = puntos.size
    fun medio(i: Int) = (puntos[Math.floorMod(i, n)] + puntos[Math.floorMod(i + 1, n)]) / 2f
    moveTo(medio(-1))
    for (i in 0 until n) { val a = medio(i - 1); val c = puntos[i]; val b = medio(i); cubicTo(a + (c - a) * 0.67f, b + (c - b) * 0.67f, b) }
    close()
}

/**
 * El tronco del gato en una postura (como `Tronco` en `Pelajes.kt`): [en] da el punto a [t] del camino de la cadera (0)
 * al hombro (1) y a [h] del lomo (1 el lomo, 0 el medio, −1 el vientre); [s] y [co], desde dónde se le ve.
 */
private class TroncoCo(val p: PuntosGato) {
    private val angulo = (PI / 2 * (1f - p.giro.coerceIn(-1f, 1f))).toFloat()
    val s = sin(angulo).coerceIn(0f, 1f); val co = cos(angulo).coerceIn(-1f, 1f)
    val deEspaldas = p.giro < -0.75f; val deFrente = p.giro > 0.75f
    private val medio = p.lomo + Offset(0f, 3.9f)
    val dir = unidadCo(p.hombro - p.cadera)
    val arriba = Offset(dir.y, -dir.x)
    /** Del hombro a la cabeza, y hacia la nuca (de lado, atrás y arriba). */
    val cuello = unidadCo(p.cabeza - p.hombro, Offset(0f, -1f))
    val nuca = Offset(cuello.y, -cuello.x)
    fun centro(t: Float): Offset = if (t < 0.5f) p.cadera + (medio - p.cadera) * (t * 2f) else medio + (p.hombro - medio) * ((t - 0.5f) * 2f)
    fun radio(t: Float) = if (t < 0.5f) Gatuno.R_GRUPA + (3.9f - Gatuno.R_GRUPA) * t * 2f else 3.9f + (Gatuno.R_PECHO - 3.9f) * (t - 0.5f) * 2f
    fun en(t: Float, h: Float): Offset = centro(t) + arriba * (h * radio(t))
    /** El tronco por dentro, un poco más chico que el del motor: donde se puede pintar sin salirse del gato. */
    fun dentro(): Path = Path().apply { for (i in 0..10) { val t = i / 10f; val r = radio(t) - 0.35f; val c = centro(t); addOval(Rect(c, r)) } }
}

/** Pinta [bloque] sin tapar la cabeza (salvo de espaldas) ni, de espaldas, la cola en alto (como en `Pelajes.kt`). */
private inline fun DrawScope.sinTaparCabezaCo(p: PuntosGato, crossinline bloque: DrawScope.() -> Unit) {
    if (p.giro >= -0.25f) {
        clipPath(Path().apply { addOval(Rect(p.cabeza, Gatuno.R_CABEZA + 0.2f)) }, ClipOp.Difference) { bloque() }
        return
    }
    val angulo = (PI / 2 * (1f - p.giro.coerceIn(-1f, 1f))).toFloat()
    val raiz = p.cadera + Offset(-4f * sin(angulo).coerceIn(0f, 1f), -1.4f - 2.2f * abs(cos(angulo)))
    val v = p.puntaCola - raiz
    if (sqrt(v.x * v.x + v.y * v.y) < 2f) { bloque(); return }
    val n = unidadCo(v).let { Offset(-it.y, it.x) } * 2.6f
    clipPath(Path().apply { moveTo(raiz + n); lineTo(p.puntaCola + n); lineTo(p.puntaCola - n); lineTo(raiz - n); close() }, ClipOp.Difference) { bloque() }
}

/** Lo puesto: el achurado de las rayas, el pecho claro y el pañuelo ladrillo de lunares. */
private val puestoColonos: DrawScope.(PuntosGato, LuzGato) -> Unit = { p, luz ->
    val k = TroncoCo(p)
    // Echado, el pañuelo llega al suelo: se apoya en él y no baja de los pies.
    clipRect(-60f, -80f, 60f, 0.2f) {
        sinTaparCabezaCo(p) {
            if (!k.deFrente) achurado(k, luz)
            when {
                k.deEspaldas -> panueloDeEspaldas(k, luz)
                k.deFrente -> panueloDeFrente(k, luz)
                else -> { if (k.s > 0.45f) pecho(k, luz); panueloDeLado(k, luz) }
            }
        }
    }
}

/**
 * El achurado del grabado: dentro de cada raya del lomo (justo donde las pinta el motor, con su misma curva), una fila de
 * pasadas cortas de tinta en diagonal, apretadas, como el relleno de las rayas del de pixel. Suave: es la textura de la
 * raya, no un dibujo encima. De frente no se ve el lomo; de espaldas, menos.
 */
private fun DrawScope.achurado(k: TroncoCo, luz: LuzGato) {
    val tinta = luz.tono(CO_TINTA).copy(alpha = 0.42f * k.s)
    if (k.s < 0.05f) return
    clipPath(k.dentro()) {
        for (i in 0..3) {
            val t = 0.14f + i * 0.24f; val e = k.centro(t); val rr = k.radio(t)
            val p0 = Offset(e.x + 0.4f, e.y - rr); val p1 = Offset(e.x - 0.8f, e.y - rr * 0.6f)
            val p2 = Offset(e.x - 0.9f, e.y - rr * 0.25f); val p3 = Offset(e.x - 0.1f, e.y + rr * (if (i % 2 == 0) 0.05f else -0.2f))
            for (j in 0..5) {
                val f = 0.08f + j * 0.165f; val q = 1f - f
                val c = p0 * (q * q * q) + p1 * (3f * q * q * f) + p2 * (3f * q * f * f) + p3 * (f * f * f)
                drawLine(tinta, c + Offset(-0.42f, 0.4f), c + Offset(0.42f, -0.4f), 0.2f, StrokeCap.Round)
            }
        }
    }
}

/** El pecho claro del de pixel, de perfil: una mancha del claro del pelaje por delante del pecho, dentro de él. */
private fun DrawScope.pecho(k: TroncoCo, luz: LuzGato) {
    val c = k.en(1f, -0.55f) + k.dir * 1.9f
    clipPath(Path().apply { addOval(Rect(k.p.hombro, Gatuno.R_PECHO - 0.2f)) }) {
        drawOval(luz.tono(CO_CLARO).copy(alpha = 0.7f), Offset(c.x - 2.2f, c.y - 3f), Size(4.4f, 6.2f))
    }
}

/** La tela del pañuelo con la luz de la escena. */
private class TelaCo(luz: LuzGato) {
    val tela = luz.tono(CO_PANUELO); val clara = luz.tono(CO_PANUELO_LUZ); val honda = luz.tono(CO_PANUELO_OSC); val lunar = luz.tono(CO_LUNAR)
}

/** Dónde se anuda: en la base del cuello, justo sobre los hombros. */
private fun baseDelCuello(k: TroncoCo): Offset {
    val p = k.p
    val a = p.hombro + Offset(0.8f * k.s, -1f); val b = p.cabeza + Offset(-1.8f * k.s, 2f)
    return a + (b - a) * 0.22f
}

/**
 * De perfil o de tres cuartos: la vuelta al cuello (de la nuca a la garganta), el pico que cuelga por delante del pecho
 * (cae a plomo, como cae la tela) con sus lunares, y el nudo con sus dos puntas en la nuca.
 */
private fun DrawScope.panueloDeLado(k: TroncoCo, luz: LuzGato) {
    val c = TelaCo(luz)
    val b = baseDelCuello(k)
    val nuca = b + k.nuca * (3.3f * k.s); val gorja = b - k.nuca * 3.2f
    // La vuelta: una banda que rodea el cuello, más ancha por delante.
    val vuelta = redondaCo(listOf(nuca + k.cuello * 0.8f, gorja + k.cuello * 1.0f, gorja - k.cuello * 1.0f, nuca - k.cuello * 0.7f))
    // El pico: de la garganta y del lado del cuello cae a plomo por delante del pecho.
    val pico = gorja + Offset(-0.5f, 5.2f)
    val forma = redondaCo(listOf(gorja + k.cuello * 0.6f + k.nuca * 0.4f, b + k.nuca * 0.4f - k.cuello * 0.6f, pico + Offset(-0.6f, -1.4f), pico, pico + Offset(0.5f, -1.2f), gorja - k.nuca * 0.7f))
    drawPath(vuelta, c.honda)
    drawPath(forma, c.tela)
    clipPath(forma) {
        drawPath(redondaCo(listOf(gorja + k.cuello * 0.8f, gorja - k.nuca * 0.9f, pico + Offset(0.6f, -1.6f))), c.clara.copy(alpha = 0.6f))
        drawLine(c.honda.copy(alpha = 0.6f), b - k.nuca * 1.2f, pico + Offset(-0.1f, -0.8f), 0.4f, StrokeCap.Round)
        lunares(listOf(gorja + Offset(-0.2f, 1.4f), gorja + Offset(-1.6f, 2.2f), gorja + Offset(-0.5f, 3.6f), gorja + Offset(0.3f, 2.6f) - k.nuca * 0.5f), c)
    }
    drawPath(trazoBajo(gorja - k.nuca * 0.7f, pico, gorja + k.cuello * 0.6f + k.nuca * 0.4f), c.honda.copy(alpha = 0.55f), style = Stroke(0.3f, cap = StrokeCap.Round))
    nudo(nuca, k.nuca, c, k.s)
}

/** El canto del pico, para que se despegue del pecho. */
private fun trazoBajo(a: Offset, pico: Offset, b: Offset): Path = Path().apply {
    moveTo(a); cubicTo(a + (pico - a) * 0.4f, pico + Offset(0.3f, -1f), pico); cubicTo(pico + Offset(-0.5f, -1f), b + (pico - b) * 0.4f, b)
}

private fun DrawScope.lunares(sitios: List<Offset>, c: TelaCo) {
    for (o in sitios) drawCircle(c.lunar.copy(alpha = 0.9f), 0.34f, o)
}

/** El nudo de la nuca y sus dos puntas, que caen hacia atrás. */
private fun DrawScope.nudo(en: Offset, atras: Offset, c: TelaCo, s: Float) {
    if (s < 0.3f) return
    for ((d, w) in listOf(Offset(2f, 2.4f) to 0.9f, Offset(0.8f, 3.1f) to 0.8f)) {
        val fin = en + atras * d.x + Offset(0f, d.y)
        drawPath(Path().apply { moveTo(en); cubicTo(en + (fin - en) * 0.35f + Offset(0f, -0.4f), en + (fin - en) * 0.75f, fin) }, c.honda, style = Stroke(w, cap = StrokeCap.Round))
    }
    drawCircle(c.honda, 0.9f, en + Offset(0.1f, 0.15f))
    drawCircle(c.tela, 0.72f, en)
}

/** De frente: la vuelta en la base del cuello y el pico entero en medio del pecho, con sus lunares. */
private fun DrawScope.panueloDeFrente(k: TroncoCo, luz: LuzGato) {
    val c = TelaCo(luz)
    val b = baseDelCuello(k) + Offset(0f, 0.6f)
    val luzDe = if (luz.rayo.lat >= 0f) 1f else -1f
    drawPath(redondaCo(listOf(b + Offset(-3.6f, -0.6f), b + Offset(3.6f, -0.6f), b + Offset(3.4f, 1.2f), b + Offset(-3.4f, 1.2f))), c.honda)
    val forma = redondaCo(listOf(b + Offset(-3.2f, 0.1f), b + Offset(3.2f, 0.1f), b + Offset(0.6f, 5f), b + Offset(0f, 5.6f), b + Offset(-0.6f, 5f)))
    drawPath(forma, c.tela)
    clipPath(forma) {
        drawRect(c.clara.copy(alpha = 0.55f), Offset(if (luzDe > 0f) b.x else b.x - 4f, b.y - 1f), Size(4f, 7f))
        lunares(listOf(b + Offset(-1.6f, 1.2f), b + Offset(1.4f, 1.3f), b + Offset(0f, 2.6f), b + Offset(-0.4f, 4.2f)), c)
    }
}

/** De espaldas: la vuelta sobre la cruz, el nudo en medio y sus dos puntas. */
private fun DrawScope.panueloDeEspaldas(k: TroncoCo, luz: LuzGato) {
    val c = TelaCo(luz)
    val b = baseDelCuello(k)
    drawPath(redondaCo(listOf(b + Offset(-3.8f, 0.2f), b + Offset(0f, -0.9f), b + Offset(3.8f, 0.2f), b + Offset(3.6f, 1.6f), b + Offset(0f, 0.7f), b + Offset(-3.6f, 1.6f))), c.tela)
    for ((d, w) in listOf(Offset(-1.1f, 3.4f) to 1.1f, Offset(1f, 3f) to 0.95f)) drawLine(c.honda, b + Offset(0f, 0.4f), b + d, w, StrokeCap.Round)
    drawCircle(c.honda, 1.05f, b + Offset(0.1f, 0.5f))
    drawCircle(c.tela, 0.85f, b + Offset(0f, 0.35f))
}

/** Una puntita de la mano (del color del manto) encima de lo que agarra, con su sombra abajo y los dedos marcados delante. */
internal fun DrawScope.dedosCo(luz: LuzGato, en: Offset, r: Float = 1.25f) {
    val manto = luz.tono(CO_MANTO); val raya = luz.tono(CO_RAYA)
    drawOval(raya.copy(alpha = 0.55f), Offset(en.x - r - 0.15f, en.y - r * 0.85f + 0.2f), Size(r * 2f + 0.3f, r * 1.7f))
    drawOval(manto, Offset(en.x - r, en.y - r * 0.85f), Size(r * 2f, r * 1.7f))
    drawOval(luz.tono(CO_CLARO).copy(alpha = 0.45f), Offset(en.x - r * 0.6f, en.y - r * 0.7f), Size(r * 1.1f, r * 0.6f))
    for (dx in listOf(0.15f, 0.6f)) drawLine(raya.copy(alpha = 0.7f), en + Offset(r * dx, r * 0.15f), en + Offset(r * dx + 0.05f, r * 0.8f), 0.16f, StrokeCap.Round)
}

/** Un degradado de tres tonos, con el claro del lado de donde viene la luz. */
internal fun ladoDeLuzCo(luz: LuzGato, osc: Color, med: Color, cla: Color, x0: Float, x1: Float): Brush =
    Brush.horizontalGradient(if (luz.rayo.lat >= 0f) listOf(osc, med, cla) else listOf(cla, med, osc), x0, x1)

/** El gato de Colonos. Sus dos acciones están en `PelajeColonosAcciones.kt`. */
internal val PELAJE_COLONOS = Pelaje(
    manto = CO_MANTO, claro = CO_CLARO, marca = CO_RAYA, dibujo = DibujoPelaje.ATIGRADO, ojos = CO_OJOS,
    nariz = CO_NARIZ, accesorio = puestoColonos, especiales = ACCIONES_COLONOS,
)
