package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.curva
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Estacion
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * El roble del marco, a la izquierda: **el tronco grueso** y torcido, cortado por el borde, con sus raíces que entran en
 * el claro, y **la copa como una cuña** que entra por la esquina de arriba a la izquierda y se adelgaza hacia la derecha a
 * lo largo del borde de arriba. Vista desde abajo: oscura, con su lado de luz hacia el sol, el canto de abajo en lóbulos
 * redondos (la hoja del roble, no picos de acebo) y huecos de cielo. **Detrás de la caja de la banderita** la copa es un
 * verde oscuro parejo, sin huecos ni luces, para que la banderita contraste. De una rama que baja un poco cuelga **la mata
 * del muérdago**, contra el cielo. En invierno el roble guarda la hoja seca, parda, con más huecos; el muérdago es la
 * única hoja verde **[Diseño propio]**.
 */
internal object RobleGalia {
    private val C = ColorGalia

    /** El borde derecho del tronco, de abajo arriba (se inclina a la izquierda al subir y entra en la copa). */
    private val TRONCO = listOf(Offset(50f, 292f), Offset(40f, 276f), Offset(36f, 258f), Offset(35f, 238f), Offset(32f, 210f), Offset(28f, 180f), Offset(26f, 150f), Offset(25f, 120f), Offset(26f, 96f), Offset(30f, 76f))

    /** El canto de abajo de la copa, de derecha a izquierda, antes de los lóbulos. */
    private val CANTO = listOf(Offset(282f, -4f), Offset(264f, 3f), Offset(242f, 9f), Offset(204f, 15f), Offset(156f, 21f), Offset(116f, 27f), Offset(86f, 35f), Offset(64f, 45f), Offset(50f, 58f), Offset(34f, 70f), Offset(16f, 84f), Offset(-10f, 98f))

    /** La caja de la banderita (x 14–40, y 14–54, con margen): detrás, la copa es pareja y oscura. */
    private val BANDERITA = Rect(8f, 8f, 48f, 62f)

    /** El muérdago: la mata redonda que cuelga de una rama baja, contra el cielo. */
    val MUERDAGO = Offset(232f, 40f)
    const val MUERDAGO_R = 8.5f
    private val RAMITA = Offset(184f, 4f)

    /** Los huecos de cielo (centro y radios), cerca del canto, donde la copa clarea; fuera de la caja de la banderita. En invierno se abren más. */
    private val HUECOS = listOf(Triple(72f, 24f, 5f), Triple(122f, 14f, 4.5f), Triple(176f, 6f, 5.5f), Triple(214f, 4f, 4f))
    private val HUECOS_INVIERNO = listOf(Triple(60f, 34f, 5f), Triple(96f, 18f, 6f), Triple(150f, 8f, 6f), Triple(196f, 9f, 4.5f), Triple(240f, 1f, 4f))

    /** Los racimos que cuelgan por debajo del canto (centro y radio). */
    private val COLGANTES = listOf(Offset(98f, 36f) to 7.5f, Offset(170f, 25f) to 6.5f, Offset(250f, 12f) to 5.5f, Offset(66f, 51f) to 6f)

    /** El canto con sus lóbulos: se recorre la línea [CANTO] en tramos y cada tramo se abomba hacia abajo y afuera. */
    private val CANTO_LOBULADO: List<Offset> = run {
        val az = Azar(Semilla.de("galia", "copa_canto"))
        val puntos = ArrayList<Offset>()
        for (i in 0 until CANTO.size - 1) {
            val a = CANTO[i]; val b = CANTO[i + 1]
            val dx = b.x - a.x; val dy = b.y - a.y; val largo = sqrt(dx * dx + dy * dy)
            val nx = dy / largo; val ny = -dx / largo                           // hacia afuera de la copa
            var s = 0f
            while (s < largo - 0.5f) {
                val paso = minOf(az.entre(8f, 14f) * (1f + (282f - a.x) / 500f), largo - s)
                val hondo = az.entre(2.4f, 5f) * (paso / 11f)
                for (k in 0 until 5) {
                    val u = k / 5f; val d = (s + paso * u) / largo
                    val bulto = hondo * sin(PI.toFloat() * u)
                    puntos += Offset(a.x + dx * d + nx * bulto, a.y + dy * d + ny * bulto)
                }
                s += paso
            }
        }
        puntos += CANTO.last()
        puntos
    }

    /** La altura del canto (sin lóbulos) en [x]. */
    fun canto(x: Float): Float {
        val p = CANTO.reversed()
        val i = p.indexOfLast { it.x <= x }.coerceIn(0, p.size - 2)
        val a = p[i]; val b = p[i + 1]
        return a.y + (b.y - a.y) * ((x - a.x) / (b.x - a.x)).coerceIn(0f, 1f)
    }

    fun DrawScope.roble(v: VistaGalia) {
        tronco(v)
        copa(v)
        muerdago(v)
    }

    // ---------------------------------------------------------------- El tronco y las raíces

    private fun DrawScope.tronco(v: VistaGalia) {
        val corteza = C.CORTEZA
        val frente = v.cara(corteza, V3(0f, 0f, -1f))
        val lado = v.cara(lerp(corteza, C.PIEDRA, 0.15f), V3(0.9f, 0.1f, -0.4f))
        val oscuro = lerp(v.cara(corteza, V3(-0.9f, 0f, -0.4f)), Color(0xFF1E1A18), 0.25f)
        val forma = poligono(listOf(Offset(-20f, 292f)) + TRONCO + listOf(Offset(-20f, 70f)))
        drawPath(forma, Brush.horizontalGradient(listOf(oscuro, frente), -20f, 26f))
        // Las raíces: una grande que entra en el claro y otra que asoma abajo.
        val raiz = Path().apply { moveTo(16f, 292f); cubicTo(30f, 274f, 34f, 266f, 34f, 258f); cubicTo(42f, 268f, 54f, 278f, 74f, 292f); close() }
        drawPath(raiz, Brush.verticalGradient(listOf(frente, v.cara(corteza, V3(0.3f, 0.8f, -0.5f))), 258f, 292f))
        drawPath(Path().apply { moveTo(34f, 258f); cubicTo(42f, 268f, 54f, 278f, 74f, 292f) }, v.cara(corteza, V3(0.4f, 0.9f, -0.3f)), style = Stroke(1.6f, cap = StrokeCap.Round))
        // La otra raíz, que se va por el suelo hacia el claro, y se hunde.
        val otra = Path().apply { moveTo(38f, 270f); cubicTo(52f, 270f, 70f, 274f, 92f, 280f); cubicTo(70f, 278f, 52f, 279f, 40f, 280f); close() }
        drawPath(otra, Brush.verticalGradient(listOf(v.cara(corteza, V3(0.2f, 0.9f, -0.4f)), frente), 270f, 280f))
        // El lado del tronco que mira a la derecha: el filo de luz por la mañana, la sombra por la tarde.
        drawPath(poligono(TRONCO + TRONCO.reversed().map { it + Offset(-6.5f, 0f) }), lado)
        // Las grietas de la corteza, siguiendo la inclinación.
        val grieta = lerp(oscuro, Color(0xFF1E1A18), 0.35f)
        for (i in 0..4) drawPath(curva(TRONCO.map { it + Offset(-9f - 6.5f * i + 1.8f * sin(it.y / 17f + i), 0f) }), grieta, style = Stroke(1.1f, cap = StrokeCap.Round))
        // El musgo del lado del norte, abajo, y en la raíz.
        drawPath(curva(listOf(Offset(-2f, 290f), Offset(4f, 262f), Offset(2f, 232f), Offset(-4f, 206f))), v.cara(C.MUSGO, V3(-0.4f, 0.3f, -0.8f)), style = Stroke(6f, cap = StrokeCap.Round))
        if (v.nieve > 0.02f) drawPath(Path().apply { moveTo(34f, 258f); cubicTo(42f, 267f, 54f, 277f, 74f, 291f) }, v.cara(C.NIEVE, V3(0f, 1f, -0.2f)).copy(alpha = v.nieve), style = Stroke(1.8f, cap = StrokeCap.Round))
    }

    // ---------------------------------------------------------------- La copa

    private fun DrawScope.copa(v: VistaGalia) {
        val invierno = v.estacion == Estacion.INVIERNO
        val hoja = RobledalGalia.hojaDe(v.estacion)
        val sol = v.sol
        val sombra = lerp(v.cara(hoja, V3(0f, -0.8f, -0.6f)), Color(0xFF141A12), if (invierno) 0.3f else 0.4f)
        val medio = lerp(sombra, v.cara(hoja, V3(sol.dir.x * 0.5f, 0.2f, -0.9f)), 0.6f)
        val luz = lerp(medio, v.cara(lerp(hoja, C.MUERDAGO, 0.2f), V3(sol.dir.x, 0.6f, sol.dir.z)), 0.7f)
        // La masa, con sus huecos de cielo (par-impar).
        val masa = poligono(listOf(Offset(-12f, -12f), Offset(292f, -12f)) + CANTO_LOBULADO + listOf(Offset(-12f, 98f)))
        val az = Azar(Semilla.de("galia", "copa_luces"))
        for ((x, y, r) in HUECOS + if (invierno) HUECOS_INVIERNO else emptyList()) masa.addPath(RobledalGalia.silueta(Offset(x, y), r * 1.4f, r * 0.8f, az, 3, 0.6f, 16))
        masa.fillType = PathFillType.EvenOdd
        drawPath(masa, sombra)
        for ((c, r) in COLGANTES) drawPath(RobledalGalia.silueta(c, r * 1.15f, r, az, 4, 0.7f), sombra)
        // El lado de luz: racimos redondos a lo largo del canto y del lado del sol, nunca detrás de la banderita.
        val lx = (sol.dir.x * 0.6f).coerceIn(-0.6f, 0.6f)
        val dentro = Rect(BANDERITA.left - 6f, BANDERITA.top - 6f, BANDERITA.right + 8f, BANDERITA.bottom + 6f)
        clipPath(masa) {
            var x = 56f
            while (x < 276f) {
                val r = az.entre(6f, 10f) * (1.2f - x / 600f)
                val c = Offset(x + lx * r, canto(x) - az.entre(3f, 9f))
                if (!dentro.contains(c)) drawPath(RobledalGalia.silueta(c, r * 1.2f, r * 0.7f, az, 4, 0.7f), medio)
                if (!dentro.contains(c) && az.real() < 0.45f) drawPath(RobledalGalia.silueta(c + Offset(lx * r * 0.4f, -r * 0.25f), r * 0.55f, r * 0.3f, az, 3, 0.5f), luz)
                x += az.entre(14f, 22f)
            }
            repeat(7) {
                val c = Offset(az.entre(70f, 240f), az.entre(-4f, 10f))
                if (c.y < canto(c.x) - 6f) drawPath(RobledalGalia.silueta(c, az.entre(7f, 12f), az.entre(4f, 6f), az, 4, 0.6f), lerp(sombra, medio, 0.6f))
            }
        }
        for ((c, r) in COLGANTES) if (!dentro.contains(c)) drawPath(RobledalGalia.silueta(c + Offset(lx * r * 0.3f, -r * 0.2f), r * 0.75f, r * 0.5f, az, 3, 0.5f), medio)
        // En invierno, las ramitas peladas que asoman del canto.
        if (invierno) {
            val ramita = v.cara(C.CORTEZA, V3(0f, -0.3f, -1f))
            repeat(16) { val x = az.entre(70f, 270f); val y = canto(x) + 1f; drawLine(ramita, Offset(x, y), Offset(x + az.entre(-6f, 6f), y + az.entre(4f, 9f)), 0.7f, StrokeCap.Round) }
        }
        if (v.nieve > 0.02f) repeat(9) { val x = az.entre(60f, 250f); drawLine(v.cara(C.NIEVE, V3(0f, 1f, -0.2f)).copy(alpha = 0.8f * v.nieve), Offset(x, canto(x) - 4f), Offset(x + az.entre(4f, 9f), canto(x) - 5f), 1.2f, StrokeCap.Round) }
    }

    // ---------------------------------------------------------------- El muérdago

    /** Si hoy la mata tiene el corte del día del muérdago (y los días siguientes, hasta que rebrota en primavera). */
    private fun cortada(v: VistaGalia): Boolean = EscenaGalia.muerdagoCortado(v.m)

    /**
     * La mata del muérdago: una bola verde amarilla de hojitas, con su lado de luz, colgada de una rama que baja de la
     * copa. Con el corte, le falta una tajada de abajo a la izquierda y se ve lo claro de dentro.
     */
    private fun DrawScope.muerdago(v: VistaGalia) {
        val q = MUERDAGO; val r = MUERDAGO_R
        // La rama que sale de la copa y baja un poco: gruesa en el arranque, fina en la punta, con dos racimos de hojas.
        val eje = listOf(Offset(184f, 6f), Offset(204f, 14f), Offset(222f, 24f), Offset(238f, 30f), Offset(254f, 31f))
        val gruesos = listOf(4.2f, 3.4f, 2.6f, 1.8f, 0.8f)
        val arriba = eje.mapIndexed { i, p -> p + Offset(0f, -gruesos[i] / 2f) }; val abajo = eje.mapIndexed { i, p -> p + Offset(0f, gruesos[i] / 2f) }
        val forma0 = poligono(arriba + abajo.reversed())
        drawPath(forma0, v.cara(C.CORTEZA, V3(0f, -0.6f, -0.8f)))
        drawPath(curva(arriba), v.cara(lerp(C.CORTEZA, C.PIEDRA, 0.3f), V3(v.sol.dir.x * 0.5f, 0.8f, -0.4f)), style = Stroke(0.8f, cap = StrokeCap.Round))
        drawLine(v.cara(C.CORTEZA, V3(0f, -0.6f, -0.8f)), Offset(q.x, 28f), Offset(q.x, q.y - r + 1.5f), 1f)
        val hoja = RobledalGalia.hojaDe(v.estacion)
        val azr = Azar(Semilla.de("galia", "rama"))
        for ((c, rr) in listOf(Offset(206f, 19f) to 5.5f, Offset(247f, 27f) to 4.5f)) {
            drawPath(RobledalGalia.silueta(c, rr * 1.3f, rr * 0.8f, azr, 4, 0.5f, 18), lerp(v.cara(hoja, V3(0f, -0.8f, -0.6f)), Color(0xFF141A12), 0.3f))
            drawPath(RobledalGalia.silueta(c + Offset(v.sol.dir.x * rr * 0.3f, -rr * 0.3f), rr * 0.8f, rr * 0.45f, azr, 3, 0.4f, 16), v.cara(hoja, V3(v.sol.dir.x * 0.5f, 0.3f, -0.9f)))
        }
        val sombra = v.cara(C.MUERDAGO, V3(0f, -0.7f, -0.7f)); val medio = v.cara(C.MUERDAGO, V3(0f, 0.2f, -1f))
        val luz = v.cara(lerp(C.MUERDAGO, Color(0xFFE6E2A0), 0.25f), V3(v.sol.dir.x, 0.7f, v.sol.dir.z))
        val az = Azar(Semilla.de("galia", "muerdago"))
        val forma = RobledalGalia.silueta(q, r * 1.1f, r, az, 5, 1.2f)
        // Cortada: se fue la mitad de abajo de la mata; queda la de arriba con el canto claro de los tallos.
        val corte = if (cortada(v)) poligono(Offset(q.x - r * 1.6f, q.y - r * 0.35f), Offset(q.x + r * 1.6f, q.y + r * 0.05f), Offset(q.x + r * 1.6f, q.y + r * 1.6f), Offset(q.x - r * 1.6f, q.y + r * 1.6f)) else null
        val dibujo = { drawPath(forma, sombra)
            clipPath(forma) {
                drawPath(RobledalGalia.silueta(q + Offset(v.sol.dir.x * r * 0.25f, -r * 0.25f), r * 0.82f, r * 0.7f, az, 4, 0.9f), medio)
                drawPath(RobledalGalia.silueta(q + Offset(v.sol.dir.x * r * 0.4f, -r * 0.5f), r * 0.42f, r * 0.26f, az, 3, 0.6f), luz)
            }
            val ramita = lerp(medio, luz, 0.4f)
            repeat(6) { val a = az.entre(0f, 6.28f); val p0 = q + Offset(cos(a) * r * 0.8f, sin(a) * r * 0.75f); drawLine(ramita, p0, p0 + Offset(cos(a) * 3f, sin(a) * 3f), 0.7f) }
        }
        if (corte == null) dibujo()
        else {
            clipPath(corte, androidx.compose.ui.graphics.ClipOp.Difference) { dibujo() }
            // Lo cortado: el canto claro de los tallos.
            drawLine(lerp(C.MUERDAGO, Color(0xFFF0EAC0), 0.6f), Offset(q.x - r * 0.95f, q.y - r * 0.3f), Offset(q.x + r * 0.95f, q.y - r * 0.06f), 1.4f, StrokeCap.Round)
        }
    }

    /** La caja de la copa que no tapa nada: el muérdago y su rama (para las pruebas). */
    val CAJA_MUERDAGO = Rect(MUERDAGO.x - MUERDAGO_R * 1.3f, RAMITA.y, MUERDAGO.x + MUERDAGO_R * 1.3f, MUERDAGO.y + MUERDAGO_R * 1.2f)
}
