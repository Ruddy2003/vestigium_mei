package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.ACERA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.CALLE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.H
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.SOLAR_Z
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.derecha
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.izquierda
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.p
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Foco
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.charcoDeLuz
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.haloDeBruma
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.reflejoMojado
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * Las luces y el tiempo de la esquina: el camino de oro de la tarde en el empedrado; de noche, los faroles de la calle
 * («uno a uno»), el verde del café en la calle, el farol de la valla y los del metro; la lluvia, la nieve en las aceras y,
 * con niebla, **los velos por capas** (el fondo se borra, los árboles quedan fantasmas, la valla a medias, el taller nítido).
 */
internal object LucesNouveau {
    private val C = ColorNouveau

    /**
     * La tarde: el sol bajo al final de la calle vuelve el empedrado **un camino de luz**, un abanico de brillos bajo el
     * sol que se abre hacia quien mira; más si está mojado.
     */
    fun DrawScope.caminoDeOro(v: MiradaNouveau) {
        val k = v.contraluz * (0.75f + 0.25f * v.mojado) * (1f - v.l.nublado)
        if (k <= 0.02f) return
        val x = (v.l.solX * ANCHO).coerceIn(140f, 200f)
        val oro = lerp(v.l.solColor, Color(0xFFFFE2A0), 0.4f)
        // Solo donde da el sol: en el adoquín en sombra, ningún brillo.
        with(CalleNouveau) {
            alSol(v) {
                mancha(Offset(x, H + 8f), 40f, 7f, oro, 0.5f * k)
                mancha(Offset(x + 14f, H + 38f), 60f, 24f, oro, 0.16f * k)
                val az = Azar(Semilla.de("nouveau", "brillos"))
                repeat(160) {
                    val f = az.real() * az.real(); val y = H + 6f + (ALTO - H - 6f) * f
                    val abre = 4f + 80f * f
                    val dx = (az.real() + az.real() + az.real() - 1.5f) * abre + 50f * f
                    val cerca = 1f - kotlin.math.abs(dx - 50f * f) / (abre * 1.6f)
                    val ancho = 0.8f + 6f * f
                    drawLine(oro.nv(0.45f * k * cerca * (1f - 0.75f * f)), Offset(x + dx - ancho / 2f, y), Offset(x + dx + ancho / 2f, y), 0.6f + 0.8f * f, StrokeCap.Round, blendMode = BlendMode.Screen)
                }
            }
        }
    }

    // ---------------------------------------------------------------- La noche

    /** Los faroles de la calle, calle abajo: (x, z). Se encienden «uno a uno» al oscurecer. */
    private val FAROLES = listOf(22f to true, 31f to false, 44f to true, 58f to false, 76f to true).map { (z, der) ->
        Offset(if (der) derecha(z) - 0.45f / CALLE.y else izquierda(z) + 0.45f / CALLE.y, z)
    }
    /** El café de la esquina de más allá del solar: su escaparate verde, y la mancha verde en la calle delante. */
    private val CAFE = Offset(derecha(SOLAR_Z) + 1.6f, SOLAR_Z - 0.2f)

    /**
     * De noche: los charcos de luz de los faroles de la calle y del café (el único verde de luz), el farol de la valla y
     * los del metro, y, con el suelo mojado, sus reflejos largos. Con niebla, cada luz es una flor borrosa, y las de más
     * de veinte pasos apenas un resplandor.
     */
    fun DrawScope.luces(v: MiradaNouveau) {
        // Los faroles del metro, el día del dibujo, lucen también de día: van aparte del gas.
        with(MetroNouveau) { lucesDelMetro(v) }
        val g = v.gas; if (g <= 0.02f) return
        with(MetroNouveau) { trasLaCerca(v) { lucesDeLaCalle(v, g) } }
    }

    private fun DrawScope.lucesDeLaCalle(v: MiradaNouveau, g: Float) {
        val az = Azar(Semilla.de("nouveau", "reflejos"))
        val niebla = v.niebla
        for ((i, f) in FAROLES.withIndex()) {
            val enciende = (g * 5f - i * 0.6f).coerceIn(0f, 1f) * (1f - 0.85f * niebla * ((f.y - 20f) / 15f).coerceIn(0f, 1f))
            if (enciende <= 0.02f) continue
            val cabeza = p(f.x, 3.6f, f.y); val pie = p(f.x, 0f, f.y); val k = CamaraNouveau.k(f.y)
            // El de cerca, con su charco de luz y su halo entero; los de lejos, un punto con su flor chica.
            val cerca = i == 0
            if (cerca) charcoDeLuz(Foco(cabeza, C.GAS, 0.9f * enciende, 6f * k), pie, 3.4f * k, 1.1f * k, v.l.tono(C.ADOQUIN), 0.8f)
            else mancha(pie, 2.2f * k, 0.5f * k, C.GAS, 0.3f * enciende)
            drawCircle(C.GAS.nv(enciende), (0.22f * k).coerceAtLeast(0.7f), cabeza)
            val flor = (if (cerca) 1f else 0.45f) * (1f + 1.6f * niebla) * k
            haloDeBruma(cabeza, flor, flor, C.GAS, enciende * (if (cerca) 0.6f else 0.45f) * (1f + 0.5f * niebla))
            if (v.mojado > 0.1f) reflejoMojado(pie, (H + 30f - pie.y).coerceAtLeast(6f), (if (cerca) 1.4f else 0.9f) * k, C.GAS, 0.5f * v.mojado * enciende, az)
        }
        // El café: la luz verde que sale a la acera y tiñe un trozo de calle.
        val kc = CamaraNouveau.k(CAFE.y); val cafe = (1f - 0.6f * niebla) * g
        mancha(p(CAFE.x, 1.6f, CAFE.y), 1.8f * kc, 1.1f * kc, C.CAFE, 0.35f * cafe)
        mancha(p(CAFE.x - 1.2f, 0f, CAFE.y - 3f), 3.6f * kc, 0.9f * kc, C.CAFE, 0.55f * cafe * (0.7f + 0.5f * v.mojado))
        if (v.mojado > 0.1f) reflejoMojado(p(CAFE.x - 1f, 0f, CAFE.y - 2f), 22f, 2.2f * kc, C.CAFE, 0.55f * v.mojado * cafe, az)
        with(VallaNouveau) { luzDelFarol(v) }
    }

    // ---------------------------------------------------------------- El tiempo

    /**
     * La niebla por capas, «que se traga los faroles a veinte pasos»: [capa] 0 tapa el fondo (casi borrado, sin final de
     * calle), 1 deja los árboles en fantasmas, 2 pone la valla y la entrada del metro a medias. El taller y el carro, que se
     * pintan después, quedan nítidos. Cada capa baja hacia quien mira (el suelo de cerca, limpio) y lleva sus bancos.
     */
    fun DrawScope.velo(v: MiradaNouveau, capa: Int) {
        if (v.niebla <= 0f) return
        val b = v.l.bruma; val claro = lerp(b, Color.White, 0.18f)
        val fuerza = if (capa == 0) 0.82f else if (capa == 1) 0.5f else 0.28f
        val baja = if (capa == 0) 190f else if (capa == 1) 205f else 225f
        drawRect(Brush.verticalGradient(0f to b.nv(fuerza * 0.85f), 0.55f to b.nv(fuerza), 0.8f to b.nv(fuerza * 0.6f), 1f to Color.Transparent, startY = 0f, endY = baja), Offset(0f, 0f), Size(ANCHO, baja))
        val az = Azar(Semilla.de(v.m.semilla("bancos"), capa))
        repeat(4) {
            val y = az.entre(H - 30f, baja - 30f)
            mancha(Offset(az.entre(60f, ANCHO), y), az.entre(60f, 130f), az.entre(6f, 14f), claro, 0.3f + 0.1f * capa)
        }
    }

    /**
     * El tiempo en grande: la lluvia pone un velo sobre el fondo y la valla; la nieve se queda en las aceras, en los
     * bordillos y en el carro, y en el adoquín es barro con las roderas que dejó el carro al entrar.
     */
    fun DrawScope.tiempo(v: MiradaNouveau) {
        val l = v.l
        when (v.clima) {
            Clima.LLUVIA, Clima.TORMENTA -> {
                val velo = lerp(l.bruma, l.medio, 0.4f)
                drawRect(Brush.verticalGradient(0f to velo.nv(0.06f), 0.55f to velo.nv(0.36f), 0.72f to velo.nv(0.16f), 1f to Color.Transparent, startY = 0f, endY = H + 60f), Offset(130f, 0f), Size(ANCHO - 130f, H + 60f))
            }
            Clima.NIEVE -> {
                val nieve = l.tono(C.NIEVE)
                drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.7f to nieve.nv(0.2f), 1f to Color.Transparent, startY = 0f, endY = H + 40f), Offset(130f, 0f), Size(ANCHO - 130f, H + 40f))
            }
            Clima.DESPEJADO, Clima.NUBES, Clima.VIENTO, Clima.POLVO, Clima.NIEBLA, Clima.SIN_CLIMA -> Unit
        }
    }

    /**
     * La nieve en el suelo (se pinta con el suelo, debajo de todo lo demás): el adoquín de nieve pisada, con las roderas
     * de barro que dejó el carro al entrar desde la calle; y encima las aceras, blancas.
     */
    fun DrawScope.nieveEnElSuelo(v: MiradaNouveau) {
        val l = v.l; val nieve = l.tono(C.NIEVE)
        drawRect(Brush.verticalGradient(0f to nieve.nv(0.8f), 1f to nieve.nv(0.62f), startY = H, endY = ALTO), Offset(0f, H), Size(ANCHO, ALTO - H))
        val barro = l.tono(C.BARRO).nv(0.5f)
        if (!v.prensa) for ((rueda, boca) in CarroNouveau.RUEDAS.zip(listOf(-2.6f, -1.6f))) {
            val atras = Offset(rueda.x - 0.55f * 3f, rueda.y + 0.835f * 3f); val fin = Offset(boca, 22f)
            var a = rueda
            for (i in 1..14) {
                val t = i / 14f; val u = 1f - t
                val b = Offset(u * u * rueda.x + 2f * u * t * atras.x + t * t * fin.x, u * u * rueda.y + 2f * u * t * atras.y + t * t * fin.y)
                if (a.y > 1.4f) drawLine(barro, p(a.x, 0f, a.y), p(b.x, 0f, b.y), (0.12f * CamaraNouveau.k(b.y)).coerceAtLeast(0.8f), StrokeCap.Round)
                a = b
            }
        }
        with(CalleNouveau) {
            drawPath(planta(CASAS_TALLER + BORDILLO_TALLER, ACERA + 0.01f), nieve.nv(0.8f))
            drawPath(planta(CASAS_VALLA + BORDILLO_VALLA, ACERA + 0.01f), nieve.nv(0.85f))
        }
    }
}
