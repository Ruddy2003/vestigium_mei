package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.capaSombra
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.curva
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Estacion
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.cos
import kotlin.math.sin

/**
 * El robledal: la banda oscura al pie de la meseta que separa la meseta del claro. **Tres masas de copas redondas y
 * grandes** (la de atrás, más pálida; la de delante a la izquierda; la de la derecha, más baja, que deja ver la llanura
 * por encima), cada copa con su lado de luz (el del sol del momento) y su lado de sombra, el borde de lóbulos redondos; y
 * **solo cinco troncos**, en el borde cercano, claros contra el bosque por dentro. En el centro se abre **el prado del pie**,
 * donde pastan las vacas y paran los carros; por la tarde le entra la sombra larga de la meseta (la última capa de sombra
 * de lo lejano). Su color es el de la estación: verde casi amarillo en primavera, verde hondo en verano, cobre en otoño
 * y, en invierno, el pardo de la hoja seca que el roble joven no suelta **[Diseño propio]**.
 */
internal object RobledalGalia {
    private val C = ColorGalia

    /** El color de la hoja del roble en la estación (en invierno, el de la hoja seca que se queda en la rama). */
    fun hojaDe(e: Estacion): Color = when (e) {
        Estacion.PRIMAVERA -> lerp(C.ROBLE, C.MUERDAGO, 0.55f)
        Estacion.VERANO -> C.ROBLE
        Estacion.OTONO -> Color(0xFF9A6230)
        Estacion.INVIERNO -> Color(0xFF6E5A48)
        Estacion.SECAS, Estacion.LLUVIAS, Estacion.INUNDACION, Estacion.SIEMBRA, Estacion.COSECHA, Estacion.NINGUNA -> C.ROBLE
    }

    /** El prado del pie, abierto entre las copas: de la meseta al borde del claro. */
    val PRADO = listOf(Offset(156f, 150f), Offset(204f, 150f), Offset(252f, 153f), Offset(262f, 176f), Offset(256f, 202f), Offset(150f, 202f), Offset(158f, 176f))

    /** Una masa de copas: sus copas (centro y radio) y lo lejos que está (más pálida y azul cuanto más lejos). */
    private class Masa(val copas: List<Triple<Float, Float, Float>>, val lejos: Float, val bosque: Float)

    private val ATRAS = Masa(listOf(Triple(-6f, 158f, 24f), Triple(38f, 152f, 27f), Triple(84f, 155f, 26f), Triple(128f, 158f, 24f), Triple(156f, 164f, 16f)), 0.24f, 176f)
    private val DELANTE = Masa(listOf(Triple(4f, 182f, 26f), Triple(54f, 178f, 29f), Triple(104f, 180f, 28f), Triple(146f, 186f, 19f)), 0.1f, 206f)
    private val DERECHA = Masa(listOf(Triple(254f, 172f, 17f), Triple(286f, 168f, 22f), Triple(322f, 174f, 20f), Triple(270f, 188f, 18f), Triple(306f, 190f, 17f)), 0.14f, 210f)
    /** Los cinco troncos del borde cercano: x, de dónde salen, grueso. */
    private val TRONCOS = listOf(Triple(28f, 194f, 3.2f), Triple(92f, 192f, 2.8f), Triple(132f, 196f, 2.4f), Triple(268f, 196f, 2.6f), Triple(300f, 198f, 2.2f))

    fun DrawScope.robledal(v: VistaGalia) {
        prado(v)
        with(CosasGalia) { carros(v) }
        sombraDeLaTarde(v)
        with(NieblaGalia) { velo(v, NieblaGalia.Plano.MESETA) }               // las lenguas de niebla del pie, sobre el prado
        val hoja = hojaDe(v.estacion)
        masa(v, ATRAS, hoja, "atras")
        bosquePorDentro(v, hoja)
        masa(v, DELANTE, hoja, "delante")
        masa(v, DERECHA, hoja, "derecha")
        if (EscenaGalia.Senal.MANTO_LEJOS in EscenaGalia.senales(v.m)) with(CosasGalia) { mantoLejos(v) }
    }

    /** El prado del pie, al sol, con su pasto de la estación. */
    private fun DrawScope.prado(v: VistaGalia) {
        val pasto = LejosGalia.pastoDe(v)
        val forma = curva(PRADO + PRADO.first())
        drawPath(forma, Brush.verticalGradient(listOf(v.cara(pasto, V3(0f, 0.7f, -0.7f), 0.12f), v.cara(lerp(pasto, C.MUERDAGO, 0.16f), V3(0f, 0.85f, -0.5f), 0.05f)), 150f, 202f))
        if (v.nieve > 0.02f) drawPath(forma, v.cara(C.NIEVE, V3(0f, 0.85f, -0.5f), 0.12f).copy(alpha = 0.85f * v.nieve))
    }

    /** La sombra larga de la meseta, que por la tarde entra en el prado (una capa de sombra). */
    private fun DrawScope.sombraDeLaTarde(v: VistaGalia) {
        if (v.tarde <= 0.02f) return
        capaSombra(v.r) { c -> drawPath(poligono(v.sombraDeLaMeseta(146f, 206f, 140f)), c) }
    }

    /** El bosque por dentro, bajo las copas del borde: una banda de sombra con los cinco troncos claros contra ella. */
    private fun DrawScope.bosquePorDentro(v: VistaGalia, hoja: Color) {
        val dentro = lerp(v.cara(hoja, V3(0f, 0f, -1f), 0.1f), Color(0xFF141A12), 0.62f)
        drawPath(poligono(Offset(-10f, 176f), Offset(160f, 178f), Offset(156f, 204f), Offset(-10f, 204f)), dentro)
        drawPath(poligono(Offset(240f, 182f), Offset(346f, 184f), Offset(346f, 214f), Offset(244f, 210f)), dentro)
        val izq = v.sol.dir.x < 0f
        val corteza = lerp(C.CORTEZA, C.PIEDRA, 0.4f)
        val luz = v.cara(corteza, V3(if (izq) -0.9f else 0.9f, 0f, -0.4f), 0.1f); val sombra = v.cara(corteza, V3(if (izq) 0.9f else -0.9f, 0f, -0.4f), 0.1f)
        for ((x, y0, g) in TRONCOS) {
            val pie = if (x > 200f) 211f else 204f
            drawPath(poligono(Offset(x - g / 2f, y0), Offset(x + g / 2f, y0), Offset(x + g * 0.7f, pie), Offset(x - g * 0.7f, pie)), sombra)
            drawLine(luz, Offset(if (izq) x - g * 0.3f else x + g * 0.3f, y0), Offset(if (izq) x - g * 0.45f else x + g * 0.45f, pie), g * 0.4f)
            drawLine(lerp(sombra, Color(0xFF1A1612), 0.4f), Offset(x - g, pie), Offset(x + g * 1.2f, pie), 1.2f, StrokeCap.Round)
        }
    }

    /**
     * Una masa de copas: **una sola silueta** (la unión de sus copas, de lóbulos redondos) en el tono de sombra; en cada copa,
     * su lado de luz corrido hacia el sol (una forma grande de tono medio y un toque de luz arriba), recortado por la masa.
     * Con el sol delante o de lado y bajo, la luz se queda en un filo; de noche, la luna le pone un medio tono frío arriba.
     */
    private fun DrawScope.masa(v: VistaGalia, m: Masa, hoja: Color, nombre: String) {
        val sol = v.sol
        val az = Azar(Semilla.de("galia", "copas", nombre))
        val formas = m.copas.map { (x, y, r) -> silueta(Offset(x, y), r * 1.12f, r * 0.86f, az, 5 + az.entero(2), 0.7f, 28) }
        val toda = union(formas)
        val sombra = lerp(v.cara(hoja, V3(-sol.dir.x, -0.3f, -sol.dir.z), m.lejos), Color(0xFF1A2216), 0.32f - 0.2f * m.lejos)
        val medio = lerp(sombra, v.cara(hoja, V3(sol.dir.x * 0.6f, 0.5f, -0.8f), m.lejos), 0.65f)
        val luz = v.cara(lerp(hoja, C.MUERDAGO, 0.18f * (1f - v.dorada)), V3(sol.dir.x, sol.dir.y + 0.3f, sol.dir.z * 0.5f - 0.4f), m.lejos)
        val lx = (sol.dir.x * 1.1f).coerceIn(-0.9f, 0.9f)
        val corre = 0.2f + 0.35f * sol.dir.z.coerceAtLeast(0f) + 0.25f * sol.bajo
        drawPath(toda, sombra)
        clipPath(toda) {
            for ((x, y, r) in m.copas) {
                val c = Offset(x, y)
                // El lado de la luz, fundido en dos tonos: el medio tono en tres lóbulos que se encogen hacia el sol (el
                // borde queda blando, más ancho del lado de la sombra) y, encima, el toque claro en dos pasos.
                val centro = c + Offset(lx * r * corre, -r * (0.18f + 0.3f * corre))
                val hacia = Offset(lx * r * 0.08f, -r * 0.06f)
                drawPath(silueta(centro, r * 0.96f, r * 0.7f, az, 4, 0.6f, 24), medio.copy(alpha = 0.38f))
                drawPath(silueta(centro + hacia, r * 0.78f, r * 0.56f, az, 4, 0.5f, 22), medio.copy(alpha = 0.5f))
                drawPath(silueta(centro + hacia * 2f, r * 0.6f, r * 0.43f, az, 4, 0.45f, 20), medio.copy(alpha = 0.55f))
                val toque = c + Offset(lx * r * (corre + 0.25f), -r * 0.5f)
                val claro = lerp(medio, luz, 0.6f)
                drawPath(silueta(toque, r * 0.46f, r * 0.31f, az, 3, 0.45f, 18), claro.copy(alpha = 0.45f))
                drawPath(silueta(toque + hacia, r * 0.3f, r * 0.2f, az, 3, 0.4f, 16), claro.copy(alpha = 0.6f))
            }
        }
        if (v.nieve > 0.02f) clipPath(toda) {
            for ((x, y, r) in m.copas) drawPath(silueta(Offset(x, y - r * 0.7f), r * 0.6f, r * 0.12f, az, 4, 0.5f, 18), v.cara(C.NIEVE, V3(0f, 1f, -0.3f), m.lejos).copy(alpha = 0.8f * v.nieve))
        }
    }

    /**
     * La silueta de una copa o de un racimo de hojas: un óvalo de centro [c] y radios [rx], [ry] con [lobulos] redondos y
     * un borde menudo ([dientes] de largo, redondeado), un poco más plano por abajo.
     */
    internal fun silueta(c: Offset, rx: Float, ry: Float, az: Azar, lobulos: Int, dientes: Float, n: Int = 36): Path {
        val f1 = az.entre(0f, 6.28f); val f2 = az.entre(0f, 6.28f)
        val puntos = (0 until n).map { i ->
            val a = 6.2832f * i / n
            val lob = 1f + 0.12f * sin(a * lobulos + f1) + 0.05f * sin(a * (2 * lobulos + 1) + f2)
            val d = if (i % 2 == 0) dientes * az.entre(0.5f, 1f) else 0f
            val alto = if (sin(a) > 0f) ry * 0.86f else ry
            Offset(c.x + cos(a) * (rx * lob + d), c.y + sin(a) * (alto * lob + d))
        }
        return curva(puntos + puntos.first()).apply { close() }
    }
}
