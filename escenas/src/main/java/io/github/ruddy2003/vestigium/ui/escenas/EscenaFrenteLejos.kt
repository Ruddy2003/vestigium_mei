package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.p
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.agua
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.astros
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cielo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mult
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.nube
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.nubes
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * Lo lejano del puerto de Halde, en tres capas: **la Cresta** al norte, con la estación de radar en lo alto; las **lomas de
 * escoria** de la mina, con sus chimeneas; y el **mar** con el muelle de los cargueros, que solo se abre del todo cuando ya
 * casi no queda casco en la grada. Encima, el cielo, con sitio para el **crucero de anillo**.
 */
internal object LejosFrente {
    private val C = ColorFrente
    private const val H = CamaraFrente.H

    fun DrawScope.cielo(v: VistaFrente) {
        cielo(v.l, H, Semilla.de("frente", "cielo"))
        astros(v.l, H, v.m.semilla("astros"))
        if (v.clima == Clima.DESPEJADO || v.clima == Clima.NUBES) cumulos(v) else nubes(v.l, H, v.clima, v.m.semilla("nubes"))
    }

    /**
     * Los cúmulos, puestos donde no tapan el sol, la luna ni la banderita: torres sobre el mar y sobre las lomas, y dos
     * grandes en lo alto. Cada día se corren un poco. Con el crucero encima, solo quedan los de abajo.
     */
    private fun DrawScope.cumulos(v: VistaFrente) {
        val az = v.m.azar("nubes"); val mas = v.clima == Clima.NUBES; val carga = if (mas) 0.25f else 0f; val corre = az.entre(-14f, 14f)
        nube(v.l, -14f + corre * 0.4f, 112f, 62f, az, carga, 0.7f, 1.3f); nube(v.l, 240f + corre * 0.3f, 90f, 42f, az, carga, 0.8f, 1.1f); nube(v.l, 318f + corre * 0.3f, 76f, 58f, az, carga, 0.7f, 1.2f)
        if (v.crucero) return
        nube(v.l, 50f + corre * 0.6f, 24f, 72f, az, carga, 0.25f); nube(v.l, 168f + corre, 25f, 96f, az, carga, 0.22f)
        if (mas) { nube(v.l, 286f + corre, 40f, 84f, az, carga, 0.3f); nube(v.l, 100f - corre, 62f, 60f, az, carga, 0.5f) }
    }

    // ---------------------------------------------------------------- El crucero

    /**
     * El crucero del Directorio, posado sobre el puerto: un bloque larguísimo, oscuro por abajo, ceñido cerca de la proa por
     * un anillo entero y ancho, con una fila de luces. Es tan grande que no cabe: la popa se sale del cuadro.
     */
    fun DrawScope.crucero(v: VistaFrente) {
        if (!v.crucero) return
        val l = v.l; val lejos = 0.5f
        val chapa = lerp(C.HUESO_VIEJO, C.HIERRO_CLARO, 0.5f)
        val clara = v.p.luz(lerp(chapa, C.HUESO, 0.4f), lejos); val media = v.p.medio(chapa, lejos); val panza = lerp(v.p.sombra(chapa, 0.35f), l.tono(C.HIERRO, 0.3f), 0.4f)
        rotate(-2.5f, Offset(80f, 24f)) {
            drawArc(lerp(media, panza, 0.6f), 90f, 180f, false, Offset(69f, -9.5f), Size(22f, 67f), style = Stroke(5f))
            // El casco: proa roma a la izquierda; por la derecha se sale del cuadro.
            drawPath(poligono(listOf(Offset(43f, 26f), Offset(54f, 17f), Offset(112f, 13f), Offset(400f, 9f), Offset(400f, 47f), Offset(130f, 40f), Offset(56f, 35f))), media)
            drawPath(poligono(listOf(Offset(54f, 17f), Offset(112f, 13f), Offset(400f, 9f), Offset(400f, 16f), Offset(112f, 20f), Offset(48f, 22f))), clara)
            drawPath(poligono(listOf(Offset(43f, 26f), Offset(112f, 29f), Offset(400f, 31f), Offset(400f, 47f), Offset(130f, 40f), Offset(56f, 35f))), panza)
            // El anillo, una banda ancha: el canto de delante, que mira a la proa, y la cara de fuera, que se ve por la derecha.
            fun arco(rx: Float, ry: Float, x: Float) = (0..18).map { val a = Math.toRadians(-90.0 + 10.0 * it); Offset(x + rx * kotlin.math.cos(a).toFloat(), 24f + ry * kotlin.math.sin(a).toFloat()) }
            drawPath(poligono(arco(13f, 36f, 80f) + arco(13f, 36f, 95f).reversed()), Brush.verticalGradient(listOf(clara, media, panza), -12f, 60f))
            drawArc(lerp(media, panza, 0.6f), -90f, 180f, false, Offset(69f, -9.5f), Size(22f, 67f), style = Stroke(5f))
            val az = Azar(Semilla.de("frente", "crucero"))
            val luz = if (v.noche > 0.3f) C.VENTANA else lerp(media, Color.White, 0.4f)
            for (x in 0 until 42) if (az.entero(4) > 0) drawRect(luz.copy(alpha = 0.55f + 0.4f * v.noche), Offset(102f + x * 6.6f, 24.4f), Size(3f, 1.3f))
            if (v.noche > 0.3f) { mancha(Offset(170f, 42f), 90f, 8f, C.VENTANA, 0.16f * v.noche); val q = Offset(43f, 26f); mancha(q, 6f, 6f, C.PILOTO_ROJO, 0.6f); drawCircle(C.PILOTO_ROJO, 1.2f, q) }
        }
    }

    // ---------------------------------------------------------------- La Cresta y las lomas

    /** El perfil de la Cresta: una mesa rota, más alta entre las patas del pórtico, donde está el radar. */
    private val CRESTA = listOf(-4f to 118f, 26f to 113f, 52f to 104f, 78f to 106f, 104f to 96f, 128f to 88f, 146f to 90f, 166f to 79f, 186f to 72f, 200f to 65f, 234f to 65f, 243f to 71f, 256f to 76f, 270f to 86f, 292f to 89f, 318f to 98f, 350f to 104f, 384f to 108f)
        .map { Offset(it.first, it.second) }

    fun DrawScope.cresta(v: VistaFrente) {
        val lejos = 0.5f; val forma = poligono(CRESTA + listOf(Offset(384f, H + 4f), Offset(-4f, H + 4f)))
        val base = v.l.tono(C.CRESTA, lejos)
        drawPath(forma, Brush.verticalGradient(listOf(base, lerp(base, v.l.bruma, 0.45f)), 69f, H))
        // Las quebradas: cada hombro tiene su lado de luz y su lado de sombra, según por dónde viene el sol.
        val derecha = v.r.lat > 0f
        val som = lerp(base, v.l.tono(mult(C.CRESTA, C.SOMBRA), lejos * 0.7f), 0.75f).copy(alpha = 0.75f); val luz = lerp(base, v.l.tono(lerp(C.CRESTA, C.POLVO, 0.6f), lejos * 0.8f), 0.7f).copy(alpha = 0.45f + 0.3f * v.dia)
        clipPath(forma) {
            for ((a, b, c) in listOf(Triple(Offset(52f, 103f), 34f, -30f), Triple(Offset(128f, 87f), 44f, -40f), Triple(Offset(196f, 68f), 58f, -46f), Triple(Offset(252f, 76f), 40f, -26f), Triple(Offset(292f, 88f), 34f, -22f))) {
                drawPath(poligono(a, a + Offset(c, b), a + Offset(-2f, b), a + Offset(c * 0.2f, b * 0.45f)), if (derecha) som else luz)
                drawPath(poligono(a, a + Offset(-2f, b), a + Offset(-c * 0.8f, b), a + Offset(-c * 0.35f, b * 0.4f)), if (derecha) luz else som)
            }
        }
        radar(v)
    }

    /** La estación de radar: los barracones, la torre y la antena grande; ciega y torcida desde la noche del golpe. */
    private fun DrawScope.radar(v: VistaFrente) {
        if (v.radar <= 0f) return
        val ciega = v.radar < 0.75f; val l = v.l; val lejos = 0.2f
        val gris = l.tono(lerp(C.CHAPA, C.HIERRO, 0.4f), lejos); val claro = l.tono(C.HUESO, 0.08f); val hondo = l.tono(C.HIERRO, 0.12f)
        drawRect(gris, Offset(203f, 61f), Size(12f, 4.6f)); drawRect(claro, Offset(203f, 60.2f), Size(12f, 1.2f))
        val o = Offset(223.5f, 55f)
        drawPath(poligono(Offset(219f, 65.4f), Offset(222f, 54f), Offset(225f, 54f), Offset(228.4f, 65.4f)), hondo)
        // La antena, vista de tres cuartos: el plato claro, su canto oscuro y la bocina delante.
        rotate(if (ciega) 52f else -28f, o) {
            drawOval(hondo, o + Offset(-11.4f, -13f), Size(22.8f, 14f)); drawOval(claro, o + Offset(-10.4f, -13f), Size(20.8f, 10.8f)); drawOval(lerp(claro, gris, 0.55f), o + Offset(-7f, -10.6f), Size(14f, 6.8f))
            drawLine(hondo, o + Offset(-3f, -7f), o + Offset(0f, -16f), 0.9f); drawLine(hondo, o + Offset(3f, -7f), o + Offset(0f, -16f), 0.9f); drawCircle(hondo, 1.4f, o + Offset(0f, -16f))
        }
        if (!ciega && v.noche > 0.15f) {
            val q = o + Offset(-3f, -7f)
            mancha(q, 17f, 16f, C.VIDRIO, 0.6f * v.noche)
            drawPath(poligono(q, Offset(40f, 6f), Offset(28f, 34f)), Brush.linearGradient(listOf(C.VIDRIO.copy(alpha = 0.4f * v.noche), Color.Transparent), q, Offset(52f, 22f)))
            drawCircle(lerp(C.AMBAR, Color.White, 0.4f), 1.4f, o + Offset(-7f, -14.5f))
        }
    }

    /** Las lomas de escoria de la mina, a la derecha, detrás del barrio: lomos de corte recto, con dos chimeneas. */
    fun DrawScope.lomas(v: VistaFrente) {
        val lejos = 0.3f; val c = v.l.tono(C.ESCORIA, lejos)
        val loma = listOf(Offset(222f, 122f), Offset(244f, 109f), Offset(262f, 101f), Offset(284f, 100f), Offset(300f, 92f), Offset(322f, 84f), Offset(352f, 82f), Offset(384f, 88f), Offset(384f, 134f), Offset(222f, 134f))
        chimeneas(v)
        drawPath(poligono(loma), Brush.verticalGradient(listOf(c, lerp(c, v.l.bruma, 0.35f)), 82f, 130f))
        val som = v.l.tono(mult(C.ESCORIA, C.SOMBRA), lejos).copy(alpha = 0.6f)
        clipPath(poligono(loma)) { for (x in listOf(262f, 300f, 352f)) drawPath(poligono(Offset(x, 80f), Offset(x + 34f, 134f), Offset(x + 4f, 134f)), som) }
        if (v.noche > 0.3f) for (i in 0..7) { val q = Offset(236f + i * 9f, 113f - i * 1.8f); mancha(q, 2.6f, 2.6f, C.AMBAR, 0.6f * v.noche); drawCircle(C.VENTANA, 0.6f, q) }
    }

    private fun DrawScope.chimeneas(v: VistaFrente) {
        val c = v.l.tono(C.LADRILLO_HONDO, 0.3f)
        for ((x, y) in listOf(268f to 66f, 279f to 74f)) {
            drawPath(poligono(Offset(x - 1.5f, y), Offset(x + 1.5f, y), Offset(x + 2.4f, 104f), Offset(x - 2.4f, 104f)), c)
            drawRect(lerp(c, C.TINTA, 0.3f), Offset(x - 2.1f, y), Size(4.2f, 1.8f))
            for (i in 0..5) { val t = i / 5f; mancha(Offset(x - 4f - 34f * t, y - 3f - 7f * t), 4f + 10f * t, 2.4f + 3.6f * t, lerp(v.l.tono(C.ESCORIA, 0.4f), v.l.medio, 0.35f), 0.5f * (1f - 0.75f * t)) }
        }
    }

    // ---------------------------------------------------------------- El mar y el muelle

    fun DrawScope.mar(v: VistaFrente) {
        agua(v.l, Rect(0f, H, ANCHO, 152f), Azar(Semilla.de("frente", "mar")), propio = C.AGUA, viento = v.m.viento, hondo = C.AGUA_HONDA, orilla = C.AGUA_ORILLA)
    }

    /** El muelle de los cargueros, a la izquierda y al fondo: dos grúas negras y una nave de carga posada. */
    fun DrawScope.muelle(v: VistaFrente) {
        val z = 100f; val lejos = 0.2f
        val piedra = v.cara(lerp(C.HORMIGON, C.LADRILLO_HONDO, 0.3f), V3(0f, 0f, -1f), V3(-20f, 0f, z), lejos)
        val y0 = p(0f, 0.4f, z).y; val y1 = p(0f, CamaraFrente.AGUA, z).y
        drawRect(piedra, Offset(34f, y0), Size(320f, y1 - y0)); drawRect(lerp(piedra, Color.White, 0.15f), Offset(34f, y0), Size(320f, 0.9f))
        val hierro = v.l.tono(C.HIERRO, lejos)
        if (!v.m.con("convoy")) {
            val casco = v.cara(lerp(C.LADRILLO_HONDO, C.HIERRO, 0.35f), V3(0.3f, 0f, -1f), V3(-20f, 4f, z), lejos)
            val nave = poligono(listOf(Offset(58f, 121f), Offset(66f, 118f), Offset(128f, 118f), Offset(134f, 122f), Offset(132f, y0), Offset(64f, y0)))
            drawPath(nave, casco); drawRect(v.l.tono(C.HUESO_VIEJO, lejos), Offset(110f, 110f), Size(16f, 8f)); drawRect(v.l.tono(C.HUESO_VIEJO, lejos), Offset(114f, 106f), Size(8f, 4f))
            drawRect(lerp(casco, C.TINTA, 0.3f), Offset(64f, y0 - 4f), Size(68f, 4f))
        }
        for ((x, alto) in listOf(84f to 60f, 148f to 66f)) {
            drawLine(hierro, Offset(x - 6f, y0), Offset(x - 2f, 100f), 1.6f); drawLine(hierro, Offset(x + 6f, y0), Offset(x + 2f, 100f), 1.6f)
            drawRect(hierro, Offset(x - 3.6f, 93f), Size(8f, 7f))
            drawLine(hierro, Offset(x, 95f), Offset(x - 26f, alto), 2f); drawLine(hierro, Offset(x + 2f, 93f), Offset(x + 3f, 80f), 1.5f); drawLine(hierro, Offset(x + 3f, 80f), Offset(x - 26f, alto), 0.7f)
            drawLine(hierro, Offset(x - 26f, alto), Offset(x - 26f, alto + 24f), 0.6f)
            if (v.noche > 0.2f) { mancha(Offset(x - 26f, alto), 5f, 5f, C.PILOTO_ROJO, 0.6f * v.noche); drawCircle(C.PILOTO_ROJO, 1f, Offset(x - 26f, alto), alpha = v.noche) }
        }
        if (v.noche > 0.2f) for (x in listOf(48f, 98f, 160f, 190f)) { val q = Offset(x, y0 - 5f); mancha(q, 6f, 5f, C.AMBAR, 0.6f * v.noche); drawCircle(C.VENTANA, 0.9f, q); drawLine(C.AMBAR.copy(alpha = 0.4f * v.noche), Offset(x, y1 + 1f), Offset(x, y1 + 7f), 1.6f, StrokeCap.Round) }
    }
}
