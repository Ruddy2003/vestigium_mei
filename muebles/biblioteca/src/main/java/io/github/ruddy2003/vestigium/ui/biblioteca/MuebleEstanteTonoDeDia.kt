package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import io.github.ruddy2003.vestigium.ui.TemaId
import io.github.ruddy2003.vestigium.ui.juegoTonos

// =====================================================================
//  El color del ánimo de día, de noche, en los estantes rehechos antes del 22 nov 2026
// =====================================================================

/**
 * Las escalas del ánimo de un tema en Oklab: los tres puntos de la de noche (bajo, medio, alto) y los tres de la de día, tal
 * como los da `juegoTonos`. `Tonos.divergente` mezcla esos puntos con `lerp`, que interpola en Oklab: cada tramo de la escala
 * es una recta en Oklab, y ahí se puede ubicar un color sin aproximar.
 */
private class EscalasAnimo(tema: TemaId) {
    val dia: List<Color> = juegoTonos(tema, false).take(3)
    val noche: List<FloatArray> = juegoTonos(tema, true).take(3).map { c -> c.convert(ColorSpaces.Oklab).let { floatArrayOf(it.red, it.green, it.blue) } }
}

/** Las escalas de los temas que ya se pidieron (son pocos y no cambian). */
private val escalasAnimo = java.util.concurrent.ConcurrentHashMap<TemaId, EscalasAnimo>()

/**
 * El color del ánimo tal como es de día, para los volúmenes del estante de noche: Helénico, Laboratorio, Gótico, Espacio,
 * Al-Ándalus, Scriptorium, Ruta de la Seda y Roma contemporánea (las bibliotecas rehechas antes del 22 nov 2026; las de
 * después tienen cada una su `tonoDeDia<Tema>`).
 *
 * En el modo oscuro, `Tonos.valencia` da el color de la escala de noche del tema, pensada para la interfaz: el ánimo de en
 * medio pasa de un claro (papiro, crema, papel) a un casi negro y los extremos se aclaran, así que el orden de claro a oscuro
 * se invierte y un volumen claro de día salía negro de noche. En el estante el volumen es un objeto del cuarto: conserva su
 * color de día y es la luz dibujada del mueble la que lo apaga según la distancia. Aquí se ubica [t] en la escala de noche
 * (el tramo y la fracción que más se le acercan, en Oklab) y se toma el mismo punto en la de día, con la misma mezcla que usa
 * `Tonos.divergente`: sale el color que ese ánimo tiene en el estante de día. De día ([oscuro] falso) o sin ánimo, [t] tal
 * cual; si [t] no está en la escala de noche, también.
 */
internal fun tonoDeDiaEstante(t: Color?, tema: TemaId, oscuro: Boolean): Color? {
    if (t == null || !oscuro) return t
    val e = escalasAnimo.getOrPut(tema) { EscalasAnimo(tema) }
    if (e.dia.size < 3 || e.noche.size < 3) return t
    val c = t.convert(ColorSpaces.Oklab)
    val x = floatArrayOf(c.red, c.green, c.blue)
    var mejor = -1; var fraccion = 0f
    // Lo que se acepta de distancia a la escala (en Oklab, al cuadrado): el redondeo a 8 bits de cada canal y algo más.
    var error = 4e-4f
    for (seg in 0 until 2) {
        val a0 = e.noche[seg]; val a1 = e.noche[seg + 1]
        val d0 = a1[0] - a0[0]; val d1 = a1[1] - a0[1]; val d2 = a1[2] - a0[2]
        val largo = d0 * d0 + d1 * d1 + d2 * d2
        if (largo < 1e-8f) continue
        val f = (((x[0] - a0[0]) * d0 + (x[1] - a0[1]) * d1 + (x[2] - a0[2]) * d2) / largo).coerceIn(0f, 1f)
        val r0 = x[0] - a0[0] - d0 * f; val r1 = x[1] - a0[1] - d1 * f; val r2 = x[2] - a0[2] - d2 * f
        val er = r0 * r0 + r1 * r1 + r2 * r2
        if (er < error) { error = er; mejor = seg; fraccion = f }
    }
    if (mejor < 0) return t
    return lerp(e.dia[mejor], e.dia[mejor + 1], fraccion)
}

/** El extremo más claro de la escala de día del tema (el bajo o el alto): el ánimo con color más claro que no es el de en medio. */
internal fun extremoClaroDia(tema: TemaId): Color {
    val e = escalasAnimo.getOrPut(tema) { EscalasAnimo(tema) }
    return if (claridadOklab(e.dia[0]) >= claridadOklab(e.dia[2])) e.dia[0] else e.dia[2]
}

/** La claridad de un color: la L de Oklab, de 0 (negro) a 1 (blanco). */
internal fun claridadOklab(c: Color): Float = c.convert(ColorSpaces.Oklab).red

/**
 * Que un ánimo claro no queme de noche lejos de la luz. Con su color de día, un volumen del ánimo de en medio (papiro, crema,
 * papel) sale, lejos de la lámpara, más claro que lo que lo rodea: la ley del ánimo de cada estante lo apaga menos que lo
 * demás, para que el color se siga viendo. Aquí se recoge lo que [c] (el ánimo ya apagado por esa ley) pasa de [techo] (la
 * claridad que esa misma ley le da, en el mismo lugar, al extremo más claro de la escala): queda [s] de lo que sobra (1, nada se
 * recoge). Solo baja la claridad (la L de Oklab) y conserva el color; como la cuenta es la misma para todos los ánimos, el orden
 * de claro a oscuro no cambia y los extremos quedan como estaban.
 */
internal fun recogerClaroNoche(c: Color, techo: Float, s: Float): Color {
    if (s >= 1f) return c
    val o = c.convert(ColorSpaces.Oklab)
    if (o.red <= techo) return c
    return Color(techo + (o.red - techo) * s.coerceIn(0f, 1f), o.green, o.blue, o.alpha, ColorSpaces.Oklab).convert(ColorSpaces.Srgb)
}

/**
 * De dos tintas, la que más se lee sobre [fondo]: el contraste de luminancia (el de las pautas WCAG), con cada tinta ya puesta
 * sobre el fondo con su alfa. De noche el volumen ya no es claro u oscuro según la escala de noche, sino según su color de día y
 * la luz; un umbral fijo de luminancia deja a los colores de en medio con la tinta que menos se lee.
 */
internal fun tintaQueSeLee(fondo: Color, a: Color, b: Color): Color =
    if (contrasteSobre(fondo, a) >= contrasteSobre(fondo, b)) a else b

/** El contraste de luminancia (el de las pautas WCAG, de 1 a 21) de la tinta [t], con su alfa, puesta sobre [fondo]. */
internal fun contrasteSobre(fondo: Color, t: Color): Float {
    val f = fondo.copy(alpha = 1f)
    val l1 = t.compositeOver(f).luminance(); val l2 = f.luminance()
    return (maxOf(l1, l2) + 0.05f) / (minOf(l1, l2) + 0.05f)
}
