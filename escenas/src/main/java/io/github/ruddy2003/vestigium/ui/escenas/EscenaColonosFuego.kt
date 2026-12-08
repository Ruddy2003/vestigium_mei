package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.enMuro
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * El incendio del muro, el 2 de agosto de 2029 (ronda de exteriores) **[Diseño propio]**: arden las tablas que cerraban el hueco y las dos
 * puertas de coche (los tramos `quemable` de [MuroFrenteColonos], detrás de la torre). **Lenguas** separadas, de alturas
 * distintas, **inclinadas por el viento** hacia la izquierda, cada una en tres capas (el rojo de fuera, el naranja y el
 * corazón amarillo); encima, **la columna de humo**, que el viento tumba hacia la izquierda y que el fuego **alumbra desde
 * abajo** (naranja en la panza, pardo y gris arriba). La luz del incendio alumbra al pueblo con la de la fogata
 * ([MiradaColonos.lumbreEn]): la cara de las casas, la torre, la mula y la plaza, más de noche.
 */
internal object FuegoColonos {
    private val C = ColorColonos

    /** De dónde a dónde arde el muro (en [s]) y su centro en el mundo, un poco hacia dentro. */
    val DESDE: Float = MuroFrenteColonos.TRAMOS.filter { it.quemable }.minOf { it.s0 }
    val HASTA: Float = MuroFrenteColonos.TRAMOS.filter { it.quemable }.maxOf { it.s1 }
    val EN: Offset = CamaraColonos.muro((DESDE + HASTA) / 2f, 0.4f)

    /** Hacia dónde tumba el viento las llamas y el humo: a la izquierda, un poco (en metros por metro de alto). */
    private const val VIENTO = -0.42f

    private val ROJO = Color(0xFFC8401E)
    private val NARANJA = Color(0xFFFF8A2A)
    private val AMARILLO = Color(0xFFFFD25C)
    private val CORAZON = Color(0xFFFFF2B8)

    /** El incendio: el resplandor en el muro y en el aire, las lenguas y el humo. [alto], lo alto del muro que arde. */
    fun DrawScope.incendio(v: MiradaColonos, alto: Float) {
        val z = EN.y; val k = CamaraColonos.k(z)
        val az = Azar(Semilla.de("colonos", "incendio"))
        val noche = v.noche
        // El resplandor: en el aire, detrás del humo, y en el muro, alrededor del fuego.
        val centro = enMuro((DESDE + HASTA) / 2f, alto + 0.6f)
        drawOval(Brush.radialGradient(listOf(NARANJA.copy(alpha = 0.32f + 0.3f * noche), NARANJA.copy(alpha = 0.1f + 0.12f * noche), Color.Transparent), centro, 9f * k),
            Offset(centro.x - 9f * k, centro.y - 7f * k), Size(18f * k, 12f * k), blendMode = BlendMode.Plus)
        humo(v, alto, k, az)
        // Las lenguas: de atrás (bajas, rojas) a delante (altas, con su corazón).
        var s = DESDE + 0.15f; var i = 0
        val lenguas = ArrayList<Triple<Float, Float, Float>>()
        while (s < HASTA - 0.1f) { lenguas += Triple(s, alto * az.entre(0.55f, 1.0f), az.entre(1.0f, 2.6f)); s += az.entre(0.32f, 0.62f); i++ }
        for ((ss, h0, largo) in lenguas.sortedBy { it.third }) {
            val pie = enMuro(ss, h0)
            val ancho = (0.28f + 0.14f * (largo - 1f)) * k
            lengua(pie, largo * k, ancho, VIENTO * (0.8f + 0.3f * az.real()), az.entre(-0.25f, 0.25f), noche)
        }
        // El pie del fuego: las tablas que ya son brasa, una franja encendida a lo largo del canto.
        val a = enMuro(DESDE, alto * 0.55f); val b = enMuro(HASTA, alto * 0.55f)
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, NARANJA.copy(alpha = 0.55f), AMARILLO.copy(alpha = 0.45f)), a.y - 0.3f * k, a.y + 0.25f * k), Offset(a.x, a.y - 0.3f * k), Size(b.x - a.x, 0.55f * k), blendMode = BlendMode.Plus)
    }

    /**
     * Una lengua de fuego de [alto] (en el lienzo) que nace en [pie], de [ancho] en su base, tumbada [lado] por cada unidad
     * de alto y con una onda [onda]: el rojo de fuera, el naranja y el corazón.
     */
    private fun DrawScope.lengua(pie: Offset, alto: Float, ancho: Float, lado: Float, onda: Float, noche: Float) {
        for ((f, c) in listOf(1f to ROJO.copy(alpha = 0.85f), 0.72f to NARANJA.copy(alpha = 0.95f), 0.42f to AMARILLO, 0.2f to CORAZON)) {
            val h = alto * (0.35f + 0.65f * f); val w = ancho * f
            val punta = pie + Offset(lado * h, -h)
            val forma = Path().apply {
                moveTo(pie.x - w, pie.y)
                cubicTo(pie.x - w * 1.1f, pie.y - h * 0.35f, pie.x + lado * h * 0.4f - w * (0.6f - onda), pie.y - h * 0.55f, pie.x + lado * h * 0.7f - w * 0.25f, pie.y - h * 0.78f)
                cubicTo(pie.x + lado * h * 0.85f - w * 0.1f, pie.y - h * 0.88f, punta.x, punta.y + h * 0.05f, punta.x, punta.y)
                cubicTo(punta.x + w * 0.2f, punta.y + h * 0.2f, pie.x + lado * h * 0.45f + w * (0.7f + onda), pie.y - h * 0.5f, pie.x + w * 0.9f, pie.y - h * 0.22f)
                cubicTo(pie.x + w * 1.05f, pie.y - h * 0.1f, pie.x + w, pie.y, pie.x + w, pie.y)
                close()
            }
            drawPath(forma, c)
        }
        // El calor que se suma alrededor de la lengua (más de noche).
        drawCircle(Brush.radialGradient(listOf(NARANJA.copy(alpha = 0.18f + 0.2f * noche), Color.Transparent), pie + Offset(lado * alto * 0.4f, -alto * 0.4f), alto * 0.7f), alto * 0.7f, pie + Offset(lado * alto * 0.4f, -alto * 0.4f), blendMode = BlendMode.Plus)
    }

    /**
     * La columna de humo: bocanadas que suben del fuego y el viento tumba a la izquierda, cada vez más anchas y más
     * apagadas; la panza de cada una, naranja (el fuego la alumbra desde abajo); arriba, pardo y gris contra el cielo.
     */
    private fun DrawScope.humo(v: MiradaColonos, alto: Float, k: Float, az: Azar) {
        val base = enMuro((DESDE + HASTA) / 2f, alto + 1.2f)
        val oscuro = lerp(Color(0xFF3A302C), v.l.tono(Color(0xFF6A625C)), 0.5f * v.dia)
        val pardo = lerp(Color(0xFF5C4A40), v.l.tono(Color(0xFF8A7E72)), 0.5f * v.dia)
        val n = 11
        for (i in n - 1 downTo 0) {
            val t = i / (n - 1f)
            val subida = (1.2f + 13f * t) * k
            val c = base + Offset(VIENTO * subida * (0.7f + 1.4f * t) + az.entre(-0.4f, 0.4f) * k, -subida)
            val r = (1.0f + 3.2f * t) * k * az.entre(0.85f, 1.15f)
            // De noche el humo de abajo es pardo rojizo: lo alumbra el fuego (no se pierde en el cielo negro).
            val propio = lerp(lerp(pardo, oscuro, t), lerp(Color(0xFF6A3A26), Color(0xFF3A2C2C), t), 0.75f * v.noche)
            val color = propio.copy(alpha = (0.9f - 0.5f * t).coerceIn(0f, 1f))
            // La bocanada: un halo blando alrededor (el borde del humo no es una raya) y el cuerpo, con la panza encendida
            // por el fuego (más cerca del fuego, más naranja).
            drawOval(Brush.radialGradient(listOf(color.copy(alpha = color.alpha * 0.45f), Color.Transparent), c, r * 1.35f), Offset(c.x - r * 1.35f, c.y - r * 1.05f), Size(2.7f * r, 2.1f * r))
            val panza = lerp(lerp(color, NARANJA, (0.7f - 0.55f * t) * (0.7f + 0.5f * v.noche)), color, 0.1f).copy(alpha = color.alpha)
            drawOval(Brush.verticalGradient(0f to lerp(color, Color.White, 0.06f * v.dia), 0.5f to color, 1f to panza, startY = c.y - r * 0.75f, endY = c.y + r * 0.7f),
                Offset(c.x - r, c.y - r * 0.75f), Size(2f * r, 1.45f * r))
            if (az.real() < 0.6f) { val r2 = r * 0.6f; val c2 = c + Offset(az.entre(-0.8f, 0.8f) * r, -r * 0.45f); drawOval(color.copy(alpha = color.alpha * 0.85f), Offset(c2.x - r2, c2.y - r2 * 0.7f), Size(2f * r2, 1.4f * r2)) }
        }
    }
}
