package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.p
import io.github.ruddy2003.vestigium.ui.escenas.FormasFrente.Marco
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.agua
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.astros
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cielo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.estela
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mult
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.nube
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.nubes
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.reflejoRoto
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * Lo lejano del puerto de Halde, en tres capas que se aclaran y se enfrían: las **lomas de escoria** de la mina, al este, con
 * sus chimeneas; **la Cresta**, la sierra dentada que cierra el norte, en dos filos, con la estación de radar en la cima del
 * de delante; y, a la izquierda, el **mar** con el muelle de los cargueros, que se abre cuando ya casi no queda casco.
 */
internal object LejosFrente {
    private val C = ColorFrente
    private const val H = CamaraFrente.H

    // ---------------------------------------------------------------- El cielo

    /**
     * Las luces del cielo sin el disco del sol, por la tarde: la luz viene de la espalda ([CamaraFrente.rumbo]) y un sol pintado
     * delante la contradiría. A última hora queda solo su resplandor, tendido en el horizonte.
     */
    private fun sinDisco(v: VistaFrente): Luces {
        val l = v.l; if (v.sol.luna || v.sol.dir.z > -0.2f || l.solAltura > 1.05f || l.solAltura < -0.06f) return l
        return Luces(l.alto, l.medio, l.bajo, l.ambiente, l.bruma, l.brumaFuerza, l.solX, -0.07f, l.solColor, l.solFuerza * v.tarde, l.lunaX, l.lunaAltura, l.estrellas, l.noche, l.nublado, l.eclipse)
    }

    fun DrawScope.cielo(v: VistaFrente) {
        cielo(v.l, H, Semilla.de("frente", "cielo"))
        astros(sinDisco(v), H, v.m.semilla("astros"))
        if (v.clima == Clima.DESPEJADO || v.clima == Clima.NUBES) cumulos(v) else nubes(v.l, H, v.clima, v.m.semilla("nubes"))
    }

    /**
     * Los cúmulos: cada día trae una de tres formaciones (torres sobre la sierra, un banco alto o borregos que se alejan), con
     * su sitio corrido. Ninguna tapa la cima del radar. Con el crucero encima, las que quedan son las bajas; las suyas, que lo
     * cruzan por delante, van aparte ([nubesDelCrucero]).
     */
    private fun DrawScope.cumulos(v: VistaFrente) {
        val az = v.m.azar("nubes"); val mas = v.clima == Clima.NUBES; val carga = if (mas) 0.25f else 0f
        fun una(x: Float, y: Float, w: Float, lejos: Float, alza: Float = 1f) = nube(v.l, x + az.entre(-12f, 12f), y + az.entre(-3f, 3f), w * az.entre(0.85f, 1.15f), az, carga, lejos, alza)
        una(-30f, 104f, 60f, 0.7f, 1.4f); una(296f, 82f, 62f, 0.72f, 1.35f)
        if (v.crucero) { una(-26f, 34f, 74f, 0.3f); return }
        when (az.entero(3)) {
            0 -> { una(112f, 74f, 64f, 0.62f, 1.4f); una(30f, 28f, 84f, 0.25f); una(196f, 36f, 58f, 0.42f) }
            1 -> { una(66f, 34f, 104f, 0.2f, 0.9f); una(208f, 24f, 74f, 0.28f); una(180f, 66f, 40f, 0.66f) }
            else -> { una(-18f, 30f, 60f, 0.3f); una(92f, 40f, 46f, 0.42f); una(160f, 30f, 66f, 0.3f); una(234f, 46f, 44f, 0.5f) }
        }
        if (mas) { una(270f, 34f, 92f, 0.28f); una(120f, 20f, 100f, 0.22f); una(20f, 58f, 70f, 0.45f) }
    }

    /** Las nubes que pasan por delante del crucero y le tapan un trozo de la panza y de la popa. */
    fun DrawScope.nubesDelCrucero(v: VistaFrente) {
        if (v.clima != Clima.DESPEJADO && v.clima != Clima.NUBES && v.clima != Clima.VIENTO) return
        val az = v.m.azar("nubes del crucero")
        val carga = if (v.clima == Clima.NUBES) 0.25f else 0.05f
        nube(v.l, 196f + az.entre(-6f, 6f), 41f, 52f, az, carga, 0.42f, 0.8f); nube(v.l, 306f + az.entre(-6f, 4f), 70f, 50f, az, carga, 0.5f, 0.9f)
    }

    // ---------------------------------------------------------------- La Cresta

    private fun puntos(vararg q: Pair<Int, Float>) = q.map { Offset(it.first.toFloat(), it.second) }

    /** El filo de atrás: más claro y frío, de lado a lado del norte. */
    private val FILO = puntos(-4 to 99f, 8 to 93f, 17 to 96f, 30 to 86f, 41 to 90f, 52 to 82f, 60 to 85f, 73 to 77f, 82 to 82f, 94 to 73f, 101 to 76f, 113 to 69f, 121 to 74f, 133 to 68f, 142 to 73f, 156 to 70f, 168 to 77f, 183 to 74f, 197 to 81f, 212 to 80f, 226 to 86f, 244 to 88f,
        262 to 87f, 276 to 83f, 286 to 85f, 297 to 78f, 307 to 82f, 318 to 76f, 327 to 79f, 338 to 75f, 349 to 82f, 362 to 80f, 384 to 88f)

    /** El filo de delante: la Cresta de los del puerto, con la mesa de la estación en lo alto ([CIMA]). */
    private val CRESTA = puntos(-4 to 113f, 12 to 107f, 26 to 110f, 44 to 101f, 58 to 105f, 76 to 96f, 88 to 100f, 104 to 92f, 116 to 96f, 132 to 88f, 146 to 92f, 164 to 86f, 178 to 89f, 194 to 82f, 206 to 84f, 219 to 77f, 229 to 78f, 238 to 72.5f, 262 to 72.5f, 269 to 77f, 279 to 78f, 288 to 86f,
        301 to 88f, 312 to 95f, 330 to 97f, 350 to 104f, 384 to 109f)
    private val CIMA = Offset(250f, 72.5f)

    fun DrawScope.cresta(v: VistaFrente) {
        filo(v, FILO, lerp(C.CRESTA, C.HUESO, 0.12f), 0.74f, listOf(30, 73, 113, 133, 156, 297, 318, 338), 26f)
        filo(v, CRESTA, lerp(C.CRESTA, C.ESCORIA, 0.22f), 0.44f, listOf(44, 76, 104, 132, 164, 194, 219, 250, 279, 312), 34f)
        radar(v)
    }

    /** Un filo de la sierra: cada cumbre de [cumbres] baja en espolones con su cara de luz y su cara de sombra; abajo, la calima. */
    private fun DrawScope.filo(v: VistaFrente, borde: List<Offset>, propio: Color, lejos: Float, cumbres: List<Int>, hondo: Float) {
        val forma = poligono(borde + listOf(Offset(384f, H + 6f), Offset(-4f, H + 6f)))
        val base = v.l.tono(propio, lejos); val alto = borde.minOf { it.y }
        drawPath(forma, Brush.verticalGradient(listOf(base, lerp(base, v.l.bruma, 0.55f)), alto, H))
        val som = lerp(base, v.l.tono(mult(propio, C.SOMBRA, 0.8f), lejos * 0.8f), 0.8f); val luz = lerp(base, v.l.tono(lerp(propio, C.HUESO, 0.45f), lejos * 0.85f), 0.35f + 0.4f * v.sol.fuerza)
        val derecha = v.sol.dir.x > 0f; val sombras = Path(); val claros = Path()
        val az = Azar(Semilla.de("frente", "filo", borde.size))
        for (x in cumbres) {
            val i = borde.indexOfLast { it.x <= x }; val a = borde[i].let { q -> if (q.x == x.toFloat() || i == borde.lastIndex) q else { val r = borde[i + 1]; q + (r - q) * ((x - q.x) / (r.x - q.x)) } }
            val w = 12f + az.entero(9); val b = hondo * (0.75f + az.entero(50) / 100f); val quiebra = (az.entero(60) - 30) / 10f
            val (izq, der) = if (derecha) sombras to claros else claros to sombras
            izq.addPath(poligono(a, a + Offset(quiebra, b * 0.45f), a + Offset(-2f, b), a + Offset(-w, b * 0.8f), a + Offset(-w * 0.45f, b * 0.35f)))
            der.addPath(poligono(a, a + Offset(quiebra, b * 0.45f), a + Offset(1f, b * 0.8f), a + Offset(w * 0.8f, b * 0.7f), a + Offset(w * 0.4f, b * 0.3f)))
        }
        clipPath(forma) {
            drawPath(sombras, som.copy(alpha = 0.55f)); drawPath(claros, luz.copy(alpha = 0.55f))
            if (v.nieve > 0.05f) { val n = v.l.tono(C.NIEVE, lejos * 0.7f); drawPath(poligono(borde.map { it - Offset(0f, 2f) } + borde.reversed().mapIndexed { k, q -> q + Offset(0f, (if (k % 2 == 0) 5f else 13f) * v.nieve) }), n.copy(alpha = 0.8f)) }
        }
    }

    /**
     * La estación de radar, chica y lejos, en la mesa de la Cresta: tres barracones, la torre y el plato, recortados contra el
     * cielo. Encendida, su luz ámbar en la punta y el haz que gira (la parte viva); ciega desde el golpe: el plato torcido
     * hacia el mar y ninguna luz.
     */
    private fun DrawScope.radar(v: VistaFrente) {
        if (v.radar == EscenaFrente.Radar.NADA) return
        val ciega = v.radar == EscenaFrente.Radar.CIEGA; val lejos = 0.3f; val o = CIMA + Offset(3f, -8.4f)
        val gris = v.l.tono(lerp(C.CHAPA, C.HIERRO, 0.3f), lejos); val hondo = v.l.tono(C.HIERRO, lejos); val claro = v.l.tono(C.HUESO, lejos * 0.6f)
        for ((x, w) in listOf(-9.6f to 4.2f, -4.8f to 3.4f, 8.2f to 4.4f)) { drawRect(gris, CIMA + Offset(x, -2.7f), Size(w, 3.2f)); drawRect(claro, CIMA + Offset(x, -3.2f), Size(w, 0.8f)) }
        drawPath(poligono(CIMA + Offset(1f, 0.4f), o + Offset(-0.5f, 0f), o + Offset(0.5f, 0f), CIMA + Offset(5f, 0.4f)), hondo)
        rotate(if (ciega) -58f else 24f, o) {
            drawOval(hondo, o + Offset(-4.6f, -4.8f), Size(9.2f, 5.4f)); drawOval(claro, o + Offset(-4f, -4.8f), Size(8f, 4f))
            drawLine(hondo, o + Offset(0f, -2.6f), o + Offset(0f, -6f), 0.7f)
        }
        if (v.estacionEncendida && v.noche > 0.15f) {
            // Los focos de la valla dejan la roca «blanca como hueso»; la luz ámbar, en la punta.
            mancha(CIMA + Offset(-1f, 0.5f), 15f, 4f, C.VIDRIO, 0.55f * v.noche); for (x in listOf(-9f, -3f, 10f)) drawCircle(Color(0xFFE8FFF6), 0.7f, CIMA + Offset(x, -1f), alpha = v.noche)
            mancha(PUNTA, 6f, 6f, C.AMBAR, 0.8f * v.noche); drawCircle(lerp(C.AMBAR, Color.White, 0.5f), 1.2f, PUNTA, alpha = v.noche)
        }
    }

    /** La punta de la antena: de ahí sale el haz. */
    val PUNTA = CIMA + Offset(3f, -14.6f)

    // ---------------------------------------------------------------- La mina

    /** Las lomas de escoria de la mina, al este, detrás del barrio: lomos de corte recto, el camino con su fila de luces y las chimeneas. */
    fun DrawScope.lomas(v: VistaFrente) {
        val lejos = 0.3f; val c = v.l.tono(v.nevado(C.ESCORIA, v.nieve * 0.7f), lejos)
        val loma = listOf(Offset(214f, 124f), Offset(232f, 113f), Offset(250f, 106f), Offset(268f, 104.5f), Offset(286f, 101f), Offset(302f, 95f), Offset(322f, 92f), Offset(340f, 85f), Offset(352f, 83f), Offset(384f, 86f), Offset(384f, 134f), Offset(214f, 134f))
        chimeneas(v)
        drawPath(poligono(loma), Brush.verticalGradient(listOf(c, lerp(c, v.l.bruma, 0.35f)), 84f, 130f))
        val som = v.l.tono(mult(C.ESCORIA, C.SOMBRA), lejos).copy(alpha = 0.55f); val s = if (v.sol.dir.x > 0f) -1f else 1f
        clipPath(poligono(loma)) { for (x in listOf(250f, 302f, 340f)) drawPath(poligono(Offset(x, 80f), Offset(x + 30f * s, 134f), Offset(x + 4f * s, 134f)), som) }
        if (v.noche > 0.3f && !v.apagado) for (i in 0..7) { val q = Offset(238f + i * 13f, 111f - i * 2.6f + (i % 2)); mancha(q, 2.4f, 2.4f, C.AMBAR, 0.55f * v.noche); drawCircle(C.VENTANA, 0.6f, q) }
    }

    /** Las bocas de las chimeneas de la mina: el humo sale de ahí (la parte viva). */
    val CHIMENEAS = listOf(Offset(349f, 62f), Offset(357f, 69f))

    private fun DrawScope.chimeneas(v: VistaFrente) {
        for (q in CHIMENEAS) {
            val luz = v.l.tono(C.LADRILLO, 0.32f); val som = v.l.tono(mult(C.LADRILLO_HONDO, C.SOMBRA, 0.6f), 0.3f)
            drawPath(poligono(q + Offset(-1.5f, 0f), q + Offset(1.5f, 0f), Offset(q.x + 2.4f, 90f), Offset(q.x - 2.4f, 90f)), Brush.horizontalGradient(if (v.sol.dir.x > 0f) listOf(som, luz) else listOf(luz, som), q.x - 2f, q.x + 2f))
            drawRect(v.l.tono(C.HIERRO, 0.3f), q + Offset(-2f, 0f), Size(4f, 1.6f))
            if (v.noche > 0.3f && !v.apagado) mancha(q, 6f, 4f, C.OXIDO, 0.6f * v.noche)
        }
    }

    // ---------------------------------------------------------------- El mar y el muelle

    fun DrawScope.mar(v: VistaFrente) {
        agua(v.l, Rect(0f, H, 250f, 152f), Azar(Semilla.de("frente", "mar")), propio = C.AGUA, viento = v.m.viento, hondo = C.AGUA_HONDA, orilla = C.AGUA_ORILLA)
        estela(v.l, Rect(0f, H, 250f, 150f), Azar(Semilla.de("frente", "estela")))
    }

    /** El muelle de los cargueros, al fondo: la escollera, dos grúas negras y los cargueros posados (ninguno el día del convoy). */
    fun DrawScope.muelle(v: VistaFrente) {
        val z = 100f; val lejos = 0.2f
        val piedra = v.cara(lerp(C.HORMIGON, C.LADRILLO_HONDO, 0.3f), V3(0f, 0f, -1f), V3(-20f, 0f, z), lejos)
        val y0 = p(0f, 0.4f, z).y; val y1 = p(0f, CamaraFrente.AGUA, z).y
        reflejoRoto(20f, 240f, y1, 6f, v.l.tono(C.HIERRO), 0.4f, Azar(Semilla.de("frente", "muelle")))
        drawRect(piedra, Offset(16f, y0), Size(230f, y1 - y0)); drawRect(v.cara(v.nevado(C.HORMIGON), V3(0f, 1f, 0f), V3(-20f, 0.4f, z), lejos), Offset(16f, y0 - 0.4f), Size(230f, 1.2f))
        with(NavesFrente) { if (!v.m.con("convoy")) { carguero(v, Marco(V3(-26f, 0.4f, z + 8f), 82f), lejos); carguero(v, Marco(V3(17f, 0.4f, z + 14f), 97f), lejos + 0.04f) } }
        val hierro = v.l.tono(C.HIERRO, lejos)
        for ((x, alto) in listOf(74f to 88f, 150f to 92f)) {
            drawLine(hierro, Offset(x - 6f, y0), Offset(x - 2f, 108f), 1.5f); drawLine(hierro, Offset(x + 6f, y0), Offset(x + 2f, 108f), 1.5f)
            drawRect(hierro, Offset(x - 3.6f, 103f), Size(8f, 6f))
            drawLine(hierro, Offset(x, 104f), Offset(x - 24f, alto), 1.8f); drawLine(hierro, Offset(x + 2f, 103f), Offset(x + 3f, 94f), 1.3f); drawLine(hierro, Offset(x + 3f, 94f), Offset(x - 24f, alto), 0.6f)
            drawLine(hierro, Offset(x - 24f, alto), Offset(x - 24f, alto + 18f), 0.6f)
            if (v.noche > 0.2f && !v.apagado) { mancha(Offset(x - 24f, alto), 5f, 5f, C.PILOTO_ROJO, 0.6f * v.noche); drawCircle(C.PILOTO_ROJO, 1f, Offset(x - 24f, alto), alpha = v.noche) }
        }
        if (v.noche > 0.2f && !v.apagado) for (x in listOf(38f, 98f, 128f, 176f, 206f)) { val q = Offset(x, y0 - 5f); mancha(q, 6f, 5f, C.AMBAR, 0.6f * v.noche); drawCircle(C.VENTANA, 0.9f, q); drawLine(C.AMBAR.copy(alpha = 0.4f * v.noche), Offset(x, y1 + 1f), Offset(x, y1 + 6f), 1.6f, StrokeCap.Round) }
    }
}
