package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.curva
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Estacion
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.cos
import kotlin.math.sin

/**
 * El robledal: la banda oscura al pie de la meseta que separa la meseta del claro. **Copas grandes en masa**, cada una
 * con su lado de luz y su lado de sombra (no brócoli ni confeti), con troncos solo en el borde cercano; a la derecha
 * bajan y dejan ver la llanura por encima. En el centro se abre **el prado de la ladera**, donde pastan las vacas.
 * Bajo las copas de delante se ve **el bosque por dentro**: una banda de sombra con los troncos claros contra ella (así
 * se lee como el borde de un bosque y no como un seto). Su color es el de la estación: verde casi amarillo en primavera,
 * verde hondo en verano, cobre en otoño y, en invierno, el pardo de la hoja seca que el roble joven no suelta.
 */
internal object RobledalGalia {
    private val C = ColorGalia
    private const val LEJOS = 0.12f

    /** El color de la hoja del roble en la estación (en invierno, el de la hoja seca que se queda en la rama). */
    fun hojaDe(e: Estacion): Color = when (e) {
        Estacion.PRIMAVERA -> lerp(C.ROBLE, C.MUERDAGO, 0.55f)
        Estacion.VERANO -> C.ROBLE
        Estacion.OTONO -> Color(0xFF9A6230)
        Estacion.INVIERNO -> Color(0xFF9C8672)
        Estacion.SECAS, Estacion.LLUVIAS, Estacion.INUNDACION, Estacion.SIEMBRA, Estacion.COSECHA, Estacion.NINGUNA -> C.ROBLE
    }

    /** El prado de la ladera, abierto entre las copas: de la meseta al borde del claro. */
    val PRADO = listOf(Offset(156f, 150f), Offset(204f, 150f), Offset(252f, 153f), Offset(262f, 176f), Offset(256f, 202f), Offset(150f, 202f), Offset(158f, 176f))

    /** Una copa: su centro, sus radios y si se le ve el tronco (las del borde del bosque). */
    private class Copa(val c: Offset, val rx: Float, val ry: Float, val tronco: Boolean = false)

    /** Las copas, de atrás adelante: las de atrás (a la izquierda, más altas), las de la derecha y las de delante. */
    private val COPAS: List<Copa> = run {
        val az = Azar(Semilla.de("galia", "robledal"))
        val lista = ArrayList<Copa>()
        var x = -14f
        while (x < 168f) { lista += Copa(Offset(x, 160f + az.entre(-2.5f, 2f)), az.entre(17f, 23f), az.entre(13f, 17f)); x += az.entre(22f, 30f) }
        x = 246f
        while (x < 338f) { lista += Copa(Offset(x, 174f + (x - 246f) * 0.05f + az.entre(-2f, 2f)), az.entre(14f, 19f), az.entre(11f, 14f), true); x += az.entre(20f, 26f) }
        x = -8f
        while (x < 160f) { lista += Copa(Offset(x, 175f + az.entre(-2f, 2.5f)), az.entre(19f, 25f), az.entre(13f, 16f), true); x += az.entre(26f, 34f) }
        lista += Copa(Offset(262f, 186f), 18f, 12f, true)
        lista
    }

    fun DrawScope.robledal(v: VistaGalia) {
        prado(v)
        val hoja = hojaDe(v.estacion)
        val az = Azar(Semilla.de("galia", "copas"))
        // El bosque por dentro, bajo las copas del borde, y los troncos claros contra esa sombra.
        val dentro = lerp(v.cara(hoja, V3(0f, 0f, -1f), LEJOS), Color(0xFF141A12), 0.6f)
        drawPath(poligono(listOf(Offset(-10f, 170f), Offset(162f, 170f), Offset(158f, 206f), Offset(-10f, 206f))), dentro)
        drawPath(poligono(listOf(Offset(240f, 176f), Offset(346f, 178f), Offset(346f, 214f), Offset(244f, 210f))), dentro)
        val tronco = v.cara(lerp(C.CORTEZA, C.PIEDRA, 0.45f), V3(v.sol.dir.x * 0.6f, 0f, -0.8f), LEJOS)
        for (c in COPAS.filter { it.tronco }) repeat(2) {
            val x = c.c.x + az.entre(-0.55f, 0.55f) * c.rx
            drawLine(tronco, Offset(x, c.c.y + c.ry * 0.4f), Offset(x + az.entre(-1.2f, 1.2f), 212f), az.entre(1.3f, 2.4f))
        }
        for (c in COPAS) copa(v, c, hoja, az)
    }

    /** El prado de la ladera, al sol, con unas matas. */
    private fun DrawScope.prado(v: VistaGalia) {
        val pasto = LejosGalia.pastoDe(v)
        val forma = curva(PRADO + PRADO.first())
        drawPath(forma, Brush.verticalGradient(listOf(v.cara(pasto, V3(0f, 0.7f, -0.7f), 0.2f), v.cara(lerp(pasto, C.MUERDAGO, 0.12f), V3(0f, 0.85f, -0.5f), LEJOS)), 150f, 202f))
        if (v.nieve > 0.02f) drawPath(forma, v.cara(C.NIEVE, V3(0f, 0.85f, -0.5f), LEJOS).copy(alpha = 0.85f * v.nieve))
    }

    /**
     * Una copa en masa: **una sola silueta** de lóbulos anchos y borde de hojas (puntas cortas), en el tono de sombra; la
     * luz, otra silueta más chica corrida hacia el sol, dentro de la primera (una gran forma de luz); dos o tres toques de
     * luz arriba y algún hueco oscuro. Con el sol delante, la luz queda en un filo.
     */
    private fun DrawScope.copa(v: VistaGalia, c: Copa, hoja: Color, az: Azar) {
        val sol = v.sol
        val sombra = lerp(v.cara(hoja, V3(-sol.dir.x, -0.3f, -sol.dir.z), LEJOS), Color(0xFF1A2216), 0.3f)
        val medio = lerp(sombra, v.cara(hoja, V3(0f, 0.45f, -0.9f), LEJOS), 0.62f)
        val luz = v.cara(lerp(hoja, C.MUERDAGO, 0.15f), V3(sol.dir.x, sol.dir.y + 0.3f, sol.dir.z * 0.5f - 0.4f), LEJOS)
        val lx = (sol.dir.x * 0.9f).coerceIn(-0.9f, 0.9f)
        val corre = 0.18f + 0.4f * sol.dir.z.coerceAtLeast(0f) + (if (sol.luna) 0.25f else 0f)
        val forma = silueta(c.c, c.rx, c.ry, az, 4 + az.entero(3), 1.8f)
        drawPath(forma, sombra)
        clipPath(forma) {
            drawPath(silueta(c.c + Offset(lx * c.rx * corre, -c.ry * (corre + 0.12f)), c.rx * 0.8f, c.ry * 0.74f, az, 3 + az.entero(3), 1.4f), medio)
            repeat(1 + az.entero(2)) {
                val u = az.entre(-0.4f, 0.4f) + lx * 0.3f
                drawPath(silueta(Offset(c.c.x + u * c.rx, c.c.y - c.ry * az.entre(0.35f, 0.6f)), c.rx * 0.3f, c.ry * 0.2f, az, 3, 0.8f), lerp(medio, luz, 0.55f))
            }
            repeat(2) { drawPath(silueta(Offset(c.c.x + az.entre(-0.5f, 0.5f) * c.rx, c.c.y + az.entre(-0.1f, 0.4f) * c.ry), c.rx * 0.16f, c.ry * 0.12f, az, 3, 0.6f), sombra) }
        }
    }

    /**
     * La silueta de una copa o de un racimo de hojas: un óvalo de centro [c] y radios [rx], [ry] con [lobulos] anchos y
     * un borde de puntas cortas ([dientes] de largo), un poco más plano por abajo.
     */
    internal fun silueta(c: Offset, rx: Float, ry: Float, az: Azar, lobulos: Int, dientes: Float, n: Int = 36): Path {
        val f1 = az.entre(0f, 6.28f); val f2 = az.entre(0f, 6.28f)
        val puntos = (0 until n).map { i ->
            val a = 6.2832f * i / n
            val lob = 1f + 0.14f * sin(a * lobulos + f1) + 0.07f * sin(a * (2 * lobulos + 1) + f2)
            val d = if (i % 2 == 0) dientes * az.entre(0.4f, 1f) else -dientes * az.entre(0f, 0.4f)
            val alto = if (sin(a) > 0f) ry * 0.86f else ry
            Offset(c.x + cos(a) * (rx * lob + d), c.y + sin(a) * (alto * lob + d))
        }
        return poligono(puntos)
    }
}
