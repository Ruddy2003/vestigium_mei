package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.ABAJO
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.ARRIBA
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.DE_LA_PUERTA
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.DE_LA_VENTANA
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.cara
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.caraDegradada
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.manchaEnPlano
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import kotlin.math.cos
import kotlin.math.sin

/**
 * El cuarto: el techo de vigas con su cañizo, las dos paredes que se ven (zócalo de piedra negra y adobe encalado que se
 * cae a trozos), el nicho, la puerta atrancada y el suelo de tierra apisonada. Las medidas, en metros del cuarto
 * ([CamCirculo]); la ventana, en [VentanaCirculo].
 */
internal object CuartoCirculo {
    const val LARGO = 4.8f
    const val FONDO = 4.2f
    const val ALTO = 2.15f
    const val ZOCALO = 0.55f

    /** Las vigas: troncos sin labrar de pared a pared a lo largo de la pared de la puerta, que descansan en la de la ventana. */
    val VIGAS = listOf(0.3f, 0.92f, 1.54f, 2.16f, 2.78f, 3.4f, 4.02f, 4.64f)
    const val GRUESO_VIGA = 0.21f

    /** La puerta, en la pared de la puerta: de [PUERTA_DESDE] a [PUERTA_HASTA], de 1,65 m de alto (a la izquierda, entera). */
    const val PUERTA_DESDE = 1.5f
    const val PUERTA_HASTA = 2.2f
    const val PUERTA_ALTO = 1.65f

    /** El nicho de arco rebajado, en la pared de la puerta, junto al rincón. */
    const val NICHO_DESDE = 0.26f
    const val NICHO_HASTA = 0.6f
    const val NICHO_PIE = 1.0f
    const val NICHO_ALTO = 1.4f

    /**
     * La ventana, en la pared de la ventana: el hueco de dentro, de [VENTANA_DESDE] a [VENTANA_HASTA], y de [VENTANA_PIE] a
     * [VENTANA_ALTO]; un metro de ancho y ochenta de alto, detrás del sitio de Ismael (el trapo es el otro protagonista).
     */
    const val VENTANA_DESDE = 2.0f
    const val VENTANA_HASTA = 3.0f
    const val VENTANA_PIE = 0.98f
    const val VENTANA_ALTO = 1.78f
    const val MURO = 0.45f

    /** El centro del trapo, del lado de dentro: de ahí viene la luz fría que tiñe el cuarto. */
    val TRAPO_CENTRO = V3((VENTANA_DESDE + VENTANA_HASTA) / 2f, (VENTANA_PIE + VENTANA_ALTO) / 2f, -0.05f)

    /** El centro de la rendija que deja el trapo, del lado de dentro: de ahí sale la franja fría. */
    val RENDIJA_CENTRO = V3(VENTANA_DESDE + 0.15f, (VENTANA_PIE + VENTANA_ALTO) / 2f, -0.02f)

    // ---------------------------------------------------------------- Las formas de los planos

    /** Lo que se ve de un polígono: recortado delante de quien mira (lo que queda detrás no se proyecta). */
    fun visible(puntos: List<V3>, cerca: Float = 0.3f): List<Offset> {
        val dentro = ArrayList<V3>()
        for (i in puntos.indices) {
            val a = puntos[i]; val b = puntos[(i + 1) % puntos.size]
            val fa = CamCirculo.hondo(a) - cerca; val fb = CamCirculo.hondo(b) - cerca
            if (fa >= 0f) dentro += a
            if ((fa >= 0f) != (fb >= 0f)) dentro += a + (b - a) * (fa / (fa - fb))
        }
        return dentro.map { CamCirculo.p(it) }
    }

    val SUELO: List<V3> = listOf(V3(0f, 0f, 0f), V3(LARGO, 0f, 0f), V3(LARGO, 0f, FONDO), V3(0f, 0f, FONDO))
    val TECHO: List<V3> = listOf(V3(0f, ALTO, 0f), V3(LARGO, ALTO, 0f), V3(LARGO, ALTO, FONDO), V3(0f, ALTO, FONDO))
    val PARED_VENTANA: List<V3> = listOf(V3(0f, 0f, 0f), V3(LARGO, 0f, 0f), V3(LARGO, ALTO, 0f), V3(0f, ALTO, 0f))
    val PARED_PUERTA: List<V3> = listOf(V3(0f, 0f, 0f), V3(0f, 0f, FONDO), V3(0f, ALTO, FONDO), V3(0f, ALTO, 0f))
    val HUECO_VENTANA: List<V3> = listOf(V3(VENTANA_DESDE, VENTANA_PIE, 0f), V3(VENTANA_HASTA, VENTANA_PIE, 0f), V3(VENTANA_HASTA, VENTANA_ALTO, 0f), V3(VENTANA_DESDE, VENTANA_ALTO, 0f))

    private val formaSuelo = poligono(visible(SUELO))
    private val formaTecho = poligono(visible(TECHO))
    private val formaPuerta = poligono(visible(PARED_PUERTA))
    private val formaVentana = Path().apply {
        addPath(poligono(visible(PARED_VENTANA))); addPath(poligono(visible(HUECO_VENTANA))); fillType = PathFillType.EvenOdd
    }

    /** La forma de cada plano en el lienzo (la pared de la ventana, sin su hueco), para recortar luces y sombras. */
    fun formaDe(p: PiezasCirculo.Plano): Path = when (p) {
        PiezasCirculo.Plano.SUELO -> formaSuelo
        PiezasCirculo.Plano.TECHO -> formaTecho
        PiezasCirculo.Plano.VENTANA -> formaVentana
        PiezasCirculo.Plano.PUERTA -> formaPuerta
    }

    // ---------------------------------------------------------------- El techo

    fun DrawScope.techo(v: VistaCirculo) {
        // El cañizo con su barro, del rincón (lejos, en penumbra) a lo de encima de la lámpara.
        val sobre = V3(v.llama.x, ALTO, v.llama.z)
        drawPath(formaTecho, Brush.linearGradient(0f to v.c(V3(0.2f, ALTO, 0.2f), ColorCirculo.CANIZO, ABAJO), 0.5f to v.c(V3(1.4f, ALTO, 1.1f), ColorCirculo.CANIZO, ABAJO),
            1f to v.c(V3(3.6f, ALTO, 2.2f), ColorCirculo.CANIZO, ABAJO), start = CamCirculo.p(0f, ALTO, 0f), end = CamCirculo.p(3.6f, ALTO, 2.2f)))
        canas(v)
        // El óvalo de la lámpara y el tizne de años: encima de ella y en las juntas con las paredes.
        val luz = Color(ColorCirculo.CANIZO.red * ColorCirculo.LUZ.red, ColorCirculo.CANIZO.green * ColorCirculo.LUZ.green, ColorCirculo.CANIZO.blue * ColorCirculo.LUZ.blue)
        clipPath(formaTecho) {
            manchaEnPlano(sobre, V3(1.9f, 0f, 0f), V3(0f, 0f, 1.9f), luz, 0.3f * v.fuerza)
            manchaEnPlano(sobre, V3(0.8f, 0f, 0f), V3(0f, 0f, 0.8f), lerp(luz, Color(0xFFFFE0A8), 0.3f), 0.4f * v.fuerza)
            manchaEnPlano(sobre + V3(0.05f, 0f, -0.05f), V3(0.42f, 0f, 0f), V3(0f, 0f, 0.36f), Color(0xFF3A2C2A), 0.85f, 0.5f, modo = BlendMode.Multiply)
            for (w in listOf(V3(1.2f, ALTO, 0f), V3(0f, ALTO, 1.2f), V3(0f, ALTO, 0f)))
                manchaEnPlano(w, V3(1.3f, 0f, 0f), V3(0f, 0f, 0.5f), Color(0xFF5A4644), 0.55f, 0.4f, modo = BlendMode.Multiply)
        }
        for (u in VIGAS) viga(v, u)
    }

    /** Las cañas del cañizo, de través a las vigas: rayas finas, unas más claras que otras. */
    private fun DrawScope.canas(v: VistaCirculo) {
        val az = Azar(2071L)
        clipPath(formaTecho) {
            var z = 0.03f
            while (z < FONDO) {
                val propio = lerp(ColorCirculo.CANIZO, if (az.real() < 0.5f) ColorCirculo.CAL else ColorCirculo.HOLLIN, az.entre(0.05f, 0.3f))
                val a = CamCirculo.p(0f, ALTO, z); val b = CamCirculo.p(LARGO, ALTO, z)
                val paradas = arrayOf(0f, 0.3f, v.llama.x / LARGO, 0.8f, 1f).map { t -> t to v.c(V3(LARGO * t, ALTO, z), propio, ABAJO).copy(alpha = 0.6f) }.toTypedArray()
                drawLine(Brush.linearGradient(*paradas, start = a, end = b), a, b, az.entre(0.5f, 1.3f))
                z += az.entre(0.035f, 0.07f)
            }
        }
    }

    /** Por dónde va una viga: su eje torcido (un tronco no es recto) y su grueso, que engorda y adelgaza y va a menos. */
    private class Tronco(val u: Float) {
        val az = Azar(3100L + (u * 100f).toLong())
        val r0 = GRUESO_VIGA / 2f * az.entre(0.85f, 1.15f)
        val fase = az.entre(0f, 6f)
        fun eje(z: Float) = u + 0.04f * sin(z * 1.3f + fase) + 0.014f * sin(z * 4.1f + fase * 2f)
        fun radio(z: Float) = r0 * (1.08f - 0.14f * z / FONDO) * (1f + 0.1f * sin(z * 2.3f + fase) + 0.05f * sin(z * 6.1f + u * 3f))
        /** Un punto de la piel del tronco a la altura [z], dado vuelta [a] (0 abajo, ±1,57 a los lados). */
        fun piel(z: Float, a: Float): V3 { val r = radio(z); return V3(eje(z) + r * sin(a), ALTO - r - r * kotlin.math.cos(a), z) }
    }

    /**
     * Una viga: un tronco sin labrar, torcido, que engorda y adelgaza, con su corteza rajada a lo largo, algún nudo y el
     * tizne de años; la panza alumbrada por la lámpara desde abajo, el costado de la luz más claro; la cabeza, metida en la pared.
     */
    private fun DrawScope.viga(v: VistaCirculo, u: Float) {
        val t = Tronco(u)
        val zs = (0..28).map { FONDO * it / 28f }.filter { CamCirculo.hondo(V3(u, ALTO, it)) > 0.45f }
        if (zs.size < 2) return
        val lado = if (v.llama.x > u) 1f else -1f
        // Tres franjas de la piel, del costado lejos de la luz al de la luz: cada una con su color a lo largo.
        val bandas = listOf(-1.5f to -0.5f, -0.5f to 0.5f, 0.5f to 1.5f)
        for ((a0, a1) in bandas) {
            val forma = poligono(zs.map { CamCirculo.p(t.piel(it, a0 * lado)) } + zs.reversed().map { CamCirculo.p(t.piel(it, a1 * lado)) })
            val am = (a0 + a1) / 2f * lado
            val n = V3(sin(am), -kotlin.math.cos(am), 0f)
            val paradas = arrayOf(0f, 0.35f, 0.7f, 1f).map { f -> val z = zs.first() + (zs.last() - zs.first()) * f; f to v.c(t.piel(z, am), ColorCirculo.VIGA, n) }.toTypedArray()
            drawPath(forma, Brush.linearGradient(*paradas, start = CamCirculo.p(t.piel(zs.first(), am)), end = CamCirculo.p(t.piel(zs.last(), am))))
        }
        corteza(v, t, zs)
        // La cabeza metida en la pared de la ventana: el agujero de barro alrededor.
        val r = t.radio(0f)
        val cab = CamCirculo.p(t.eje(0f), ALTO - r, 0.01f); val kk = CamCirculo.k(V3(u, ALTO, 0f))
        drawOval(v.c(V3(u, ALTO - r, 0.02f), ColorCirculo.BARRO, DE_LA_VENTANA), cab - Offset(r * kk * 1.25f, r * kk * 1.1f), androidx.compose.ui.geometry.Size(r * kk * 2.5f, r * kk * 2.2f))
        drawOval(v.c(V3(u, ALTO - r, 0.02f), lerp(ColorCirculo.VIGA, ColorCirculo.HOLLIN, 0.3f), DE_LA_VENTANA), cab - Offset(r * kk * 0.9f, r * kk * 0.85f), androidx.compose.ui.geometry.Size(r * kk * 1.8f, r * kk * 1.7f))
    }

    /** La corteza: rajas largas y quebradas a lo largo (oscuras, con su filo claro del lado de la luz), dos nudos y el tizne. */
    private fun DrawScope.corteza(v: VistaCirculo, t: Tronco, zs: List<Float>) {
        val az = t.az
        val oscuro = v.c(t.piel(1.5f, 0f), ColorCirculo.HOLLIN, ABAJO)
        for (k in 0 until 6) {
            val a = az.entre(-1.3f, 1.3f); val z0 = az.entre(zs.first(), zs.last()); val largo = az.entre(0.4f, 1.4f)
            val tramo = zs.filter { it >= z0 && it <= z0 + largo }
            if (tramo.size < 2) continue
            val linea = tramo.mapIndexed { i, z -> CamCirculo.p(t.piel(z, a + 0.06f * (if (i % 2 == 0) 1f else -1f))) }
            val grueso = (0.012f * CamCirculo.k(t.piel(z0, a))).coerceIn(0.5f, 2.2f)
            drawPath(TrazoArcontes.suave(linea), oscuro.copy(alpha = 0.6f), style = Stroke(grueso, cap = StrokeCap.Round))
            drawPath(TrazoArcontes.suave(linea.map { it + Offset(0f, grueso * 0.7f) }), v.c(t.piel(z0, a), lerp(ColorCirculo.VIGA, ColorCirculo.CANIZO, 0.5f), V3(0f, -1f, 0f)).copy(alpha = 0.45f), style = Stroke(grueso * 0.5f))
        }
        repeat(2) {
            val z = az.entre(zs.first(), zs.last()); val a = az.entre(-0.8f, 0.8f)
            val c = CamCirculo.p(t.piel(z, a)); val r = (0.03f * CamCirculo.k(t.piel(z, a))).coerceIn(1f, 5f)
            drawOval(oscuro.copy(alpha = 0.7f), c - Offset(r, r * 0.6f), androidx.compose.ui.geometry.Size(r * 2f, r * 1.2f))
            drawArc(v.c(t.piel(z, a), lerp(ColorCirculo.VIGA, ColorCirculo.CANIZO, 0.4f), ABAJO).copy(alpha = 0.6f), 20f, 160f, false, c - Offset(r * 1.3f, r * 0.8f), androidx.compose.ui.geometry.Size(r * 2.6f, r * 1.6f), style = Stroke(r * 0.35f))
        }
    }

    // ---------------------------------------------------------------- Las paredes

    fun DrawScope.paredes(v: VistaCirculo) {
        pared(v, formaVentana, DE_LA_VENTANA, V3(0f, 1.1f, 0f), V3(LARGO, 1.1f, 0f), V3(v.llama.x, 0.4f, 0f), V3(2.3f, 0f, 0f), V3(0f, 1.6f, 0f))
        pared(v, formaPuerta, DE_LA_PUERTA, V3(0f, 1.1f, 0f), V3(0f, 1.1f, FONDO), V3(0f, 0.4f, v.llama.z), V3(0f, 0f, 2.3f), V3(0f, 1.6f, 0f))
        zocalo(v, ventana = true); zocalo(v, ventana = false)
        desconchones(v)
        nicho(v)
        rincon(v)
    }

    /**
     * Una pared encalada: el fondo en penumbra (de un extremo a otro) y, encima, el resplandor de la lámpara, que sube ancho
     * por la cal vieja y la enciende en ocre (dos manchas: la ancha, que llega a los rincones, y la de cerca, más viva).
     */
    private fun DrawScope.pared(v: VistaCirculo, forma: Path, n: V3, a: V3, b: V3, cerca: V3, e1: V3, e2: V3) {
        val cal = lerp(ColorCirculo.CAL, ColorCirculo.ADOBE, 0.22f)
        val paradas = Array(9) { i -> val t = i / 8f; t to v.c(a + (b - a) * t, cal, n) }
        drawPath(forma, Brush.linearGradient(*paradas, start = CamCirculo.p(a), end = CamCirculo.p(b)))
        // Lo alto, algo más oscuro (la lámpara está en el suelo); lo bajo, cerca del suelo, con su luz.
        drawPath(forma, Brush.verticalGradient(0f to Color(0xFF8A7A94), 0.5f to Color(0xFFDCD2D6), 1f to Color.White,
            startY = CamCirculo.p(a + V3(0f, ALTO - a.y, 0f)).y, endY = CamCirculo.p(a + V3(0f, -a.y, 0f)).y), blendMode = BlendMode.Multiply)
        val ocre = Color(cal.red * ColorCirculo.LUZ.red, cal.green * ColorCirculo.LUZ.green * 0.92f, cal.blue * ColorCirculo.LUZ.blue * 0.8f)
        val k = v.cuanto(cerca, n)
        clipPath(forma) {
            manchaEnPlano(cerca, e1, e2, ocre, (0.75f * k).coerceAtMost(0.6f), 0.45f)
            manchaEnPlano(cerca, e1 * 0.5f, e2 * 0.6f, lerp(ocre, Color(0xFFFFD8A0), 0.3f), (0.5f * k).coerceAtMost(0.4f), 0.4f)
        }
    }

    /** El zócalo de piedra negra: piedras sin labrar con su llaga de barro, más alto o más bajo a trechos. */
    private fun DrawScope.zocalo(v: VistaCirculo, ventana: Boolean) {
        val az = Azar(if (ventana) 4401L else 4402L)
        val largo = if (ventana) LARGO else FONDO
        val n = if (ventana) DE_LA_VENTANA else DE_LA_PUERTA
        fun w(s: Float, y: Float) = if (ventana) V3(s, y, 0.004f) else V3(0.004f, y, s)
        // La franja de barro donde asientan las piedras.
        val tope = ArrayList<V3>()
        var s = 0f
        while (s <= largo + 0.01f) { tope += w(s, ZOCALO + 0.05f * sin(s * 4.1f + (if (ventana) 0f else 2f)) + 0.03f * sin(s * 9.3f)); s += 0.2f }
        val banda = listOf(w(0f, 0f)) + tope + listOf(w(largo, 0f))
        drawPath(poligono(visible(banda)), v.c(w(largo / 2f, 0.3f), lerp(ColorCirculo.BARRO, ColorCirculo.PIEDRA, 0.45f), n))
        // Las piedras, en hiladas irregulares.
        var y = 0f
        while (y < ZOCALO - 0.06f) {
            val alto = az.entre(0.13f, 0.21f)
            var x = az.entre(-0.1f, 0.05f)
            while (x < largo) {
                val ancho = az.entre(0.22f, 0.42f)
                if (!(!ventana && x + ancho > PUERTA_DESDE - 0.08f && x < PUERTA_HASTA + 0.05f)) {
                    val y1 = minOf(y + alto, ZOCALO + 0.04f * sin(x * 4.1f))
                    val pie = listOf(w(x + 0.015f, y + 0.012f + az.entre(0f, 0.02f)), w(x + ancho * 0.5f, y + 0.008f), w(x + ancho - 0.015f, y + 0.015f + az.entre(0f, 0.02f)),
                        w(x + ancho - 0.01f, y1 - 0.02f - az.entre(0f, 0.025f)), w(x + ancho * az.entre(0.4f, 0.6f), y1 - 0.008f), w(x + 0.01f, y1 - 0.015f - az.entre(0f, 0.02f)))
                    val tono = lerp(ColorCirculo.PIEDRA, lerp(Color(0xFF4A4650), ColorCirculo.BARRO, 0.2f), az.entre(0f, 0.6f))
                    val c = w(x + ancho / 2f, (y + y1) / 2f)
                    drawPath(TrazoArcontes.suave(pie.map { CamCirculo.p(it) }, cerrar = true, tension = 0.35f), v.c(c, tono, n))
                    // El canto de arriba, que mira a la lámpara de lado: un filo de luz.
                    val f = v.cuanto(c, V3(n.x, 0.6f, n.z))
                    if (f > 0.05f) drawLine(ColorCirculo.LUZ.copy(alpha = (0.5f * f).coerceIn(0f, 0.6f)), CamCirculo.p(pie[5]), CamCirculo.p(pie[4]), 0.7f, StrokeCap.Round, blendMode = BlendMode.Plus)
                }
                x += ancho + az.entre(0.01f, 0.03f)
            }
            y += alto + 0.015f
        }
    }

    /** Donde la cal se ha caído: el adobe con su paja, a trozos; y alguna grieta del revoco. */
    private fun DrawScope.desconchones(v: VistaCirculo) {
        val az = Azar(5150L)
        val ventana = listOf(floatArrayOf(0.32f, 1.78f, 0.2f, 0.12f), floatArrayOf(1.7f, 0.78f, 0.17f, 0.09f), floatArrayOf(3.2f, 1.25f, 0.16f, 0.1f), floatArrayOf(1.0f, 2.0f, 0.14f, 0.07f))
        val puerta = listOf(floatArrayOf(0.95f, 1.9f, 0.16f, 0.1f), floatArrayOf(1.32f, 0.74f, 0.15f, 0.08f), floatArrayOf(2.45f, 0.78f, 0.15f, 0.08f))
        for ((lista, enVentana) in listOf(ventana to true, puerta to false)) for (d in lista) {
            val n = if (enVentana) DE_LA_VENTANA else DE_LA_PUERTA
            val mundo = (0 until 11).map { i ->
                val a = (i / 11f) * 6.2832f; val r = az.entre(0.55f, 1.2f)
                val s = d[0] + d[2] * r * kotlin.math.cos(a); val y = d[1] + d[3] * r * sin(a)
                if (enVentana) V3(s, y, 0.003f) else V3(0.003f, y, s)
            }
            val puntos = mundo.map { CamCirculo.p(it) }
            val c = if (enVentana) V3(d[0], d[1], 0f) else V3(0f, d[1], d[0])
            val forma = TrazoArcontes.suave(puntos, cerrar = true, tension = 0.3f)
            // El adobe de debajo, naranja apagado con la luz, y el canto de la cal que queda, claro del lado de la lámpara.
            drawPath(forma, v.c(c, lerp(ColorCirculo.ADOBE, ColorCirculo.BARRO, 0.25f), n).copy(alpha = 0.85f))
            val kk = CamCirculo.k(c)
            drawPath(forma, v.c(c, ColorCirculo.CAL, V3(n.x + 0.3f, 0.4f, n.z + 0.3f)).copy(alpha = 0.55f), style = Stroke((0.008f * kk).coerceIn(0.4f, 1.6f)))
            // La paja del adobe, en briznas.
            repeat(7) {
                val q = puntos[az.entero(puntos.size)]; val cc = CamCirculo.p(c)
                val en = cc + (q - cc) * az.entre(0.05f, 0.7f)
                val largo = az.entre(0.02f, 0.05f) * kk
                drawLine(v.c(c, lerp(ColorCirculo.CANIZO, ColorCirculo.CAL, 0.3f), n).copy(alpha = 0.75f), en, en + Offset(largo * az.entre(-1f, 1f), largo * az.entre(-0.4f, 0.4f)), (0.004f * kk).coerceIn(0.35f, 1f))
            }
        }
        // Grietas finas del revoco: quebradas (no curvas, que se leen como hilos), la de la ventana desde su esquina.
        val grietas = listOf(listOf(V3(1.45f, 2.1f, 0f), V3(1.49f, 1.98f, 0f), V3(1.47f, 1.86f, 0f), V3(1.51f, 1.74f, 0f), V3(1.48f, 1.62f, 0f), V3(1.53f, 1.5f, 0f)),
            listOf(V3(VENTANA_HASTA, VENTANA_PIE - 0.01f, 0f), V3(VENTANA_HASTA + 0.03f, VENTANA_PIE - 0.08f, 0f), V3(VENTANA_HASTA + 0.02f, VENTANA_PIE - 0.14f, 0f), V3(VENTANA_HASTA + 0.06f, VENTANA_PIE - 0.21f, 0f), V3(VENTANA_HASTA + 0.05f, VENTANA_PIE - 0.28f, 0f)),
            listOf(V3(0f, 2.05f, 1.3f), V3(0f, 1.95f, 1.27f), V3(0f, 1.85f, 1.29f), V3(0f, 1.75f, 1.26f)))
        for (g in grietas) {
            val raya = Path().apply { g.forEachIndexed { i, w -> val q = CamCirculo.p(w); if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y) } }
            drawPath(raya, v.c(g[1], ColorCirculo.HOLLIN, DE_LA_VENTANA).copy(alpha = 0.45f), style = Stroke(0.45f))
        }
    }

    /** El rincón entre las dos paredes: la arista, más oscura, y la sombra de las paredes que se juntan. */
    private fun DrawScope.rincon(v: VistaCirculo) {
        val a = CamCirculo.p(0f, 0f, 0f); val b = CamCirculo.p(0f, ALTO, 0f)
        drawLine(v.c(V3(0.05f, 1.2f, 0.05f), ColorCirculo.HOLLIN, DE_LA_VENTANA).copy(alpha = 0.6f), a, b, 1.4f)
        drawLine(Brush.horizontalGradient(0f to Color(0x00000000), 1f to Color(0x30140E1C), startX = a.x - 8f, endX = a.x), Offset(a.x - 4f, b.y), Offset(a.x - 4f, a.y), 8f)
    }

    /** El nicho de arco rebajado de la pared de la puerta, con su fondo hondo y, dentro, la lámpara de repuesto apagada y un cuenco. */
    private fun DrawScope.nicho(v: VistaCirculo) {
        val hondo = 0.24f
        fun arco(x: Float, s: Float): List<V3> = (0..8).map { i ->
            val t = i / 8f; val z = NICHO_DESDE + (NICHO_HASTA - NICHO_DESDE) * t
            V3(x, NICHO_ALTO - 0.06f + 0.06f * sin(t * Math.PI.toFloat()) * s, z)
        }
        val boca = listOf(V3(0f, NICHO_PIE, NICHO_DESDE), V3(0f, NICHO_PIE, NICHO_HASTA)) + arco(0f, 1f).reversed()
        val fondo = listOf(V3(-hondo, NICHO_PIE, NICHO_DESDE + 0.03f), V3(-hondo, NICHO_PIE, NICHO_HASTA - 0.03f)) + arco(-hondo, 0.8f).map { it.copy(z = NICHO_DESDE + 0.03f + (it.z - NICHO_DESDE) * 0.87f) }.reversed()
        drawPath(CamCirculo.forma(boca), v.c(V3(-0.1f, 1.1f, 0.7f), lerp(ColorCirculo.ADOBE, ColorCirculo.HOLLIN, 0.35f), DE_LA_PUERTA))
        drawPath(CamCirculo.forma(fondo), v.c(V3(-hondo, 1.1f, 0.7f), lerp(ColorCirculo.ADOBE, ColorCirculo.HOLLIN, 0.5f), DE_LA_PUERTA))
        // El suelo del nicho (se ve un poco, está por encima de los ojos: no; se ve su canto) y el costado que da a la luz.
        val costado = listOf(V3(0f, NICHO_PIE, NICHO_HASTA), V3(-hondo, NICHO_PIE, NICHO_HASTA - 0.03f), V3(-hondo, NICHO_ALTO - 0.06f, NICHO_HASTA - 0.03f), V3(0f, NICHO_ALTO - 0.06f, NICHO_HASTA))
        cara(v, costado, ColorCirculo.ADOBE, V3(0f, 0f, -1f))
        drawPath(CamCirculo.forma(boca), v.c(V3(0f, 1.1f, 0.7f), ColorCirculo.CAL, DE_LA_PUERTA).copy(alpha = 0.7f), style = Stroke(0.9f))
        // La lámpara de repuesto y el cuenco, en el fondo.
        val z1 = NICHO_DESDE + (NICHO_HASTA - NICHO_DESDE) * 0.32f; val z2 = NICHO_DESDE + (NICHO_HASTA - NICHO_DESDE) * 0.72f
        val pie = CamCirculo.p(-0.12f, NICHO_PIE, z1); val kk = CamCirculo.k(V3(-0.1f, 1f, z1))
        drawOval(v.c(V3(-0.1f, 1f, z1), ColorCirculo.BARRO_COCIDO, DE_LA_PUERTA), pie - Offset(0.06f * kk, 0.035f * kk), androidx.compose.ui.geometry.Size(0.12f * kk, 0.035f * kk))
        drawLine(v.c(V3(-0.1f, 1f, z1), ColorCirculo.HOLLIN, DE_LA_PUERTA), pie + Offset(0.05f * kk, -0.03f * kk), pie + Offset(0.075f * kk, -0.04f * kk), 1f, StrokeCap.Round)
        val cu = CamCirculo.p(-0.12f, NICHO_PIE, z2)
        drawArc(v.c(V3(-0.1f, 1f, z2), ColorCirculo.BARRO, DE_LA_PUERTA), 0f, 180f, true, cu - Offset(0.07f * kk, 0.06f * kk), androidx.compose.ui.geometry.Size(0.14f * kk, 0.08f * kk))
    }

    // ---------------------------------------------------------------- La puerta

    fun DrawScope.puerta(v: VistaCirculo) {
        val d0 = PUERTA_DESDE; val d1 = PUERTA_HASTA; val al = PUERTA_ALTO
        // El hueco, hondo (el grueso del muro), y las tablas metidas un poco.
        val tablas = listOf(V3(-0.06f, 0f, d0), V3(-0.06f, 0f, d1), V3(-0.06f, al, d1), V3(-0.06f, al, d0))
        caraDegradada(v, tablas, ColorCirculo.TABLA, DE_LA_PUERTA, V3(-0.06f, 0.9f, d0), V3(-0.06f, 0.9f, d1))
        val az = Azar(6060L)
        var z = d0
        while (z < d1 - 0.05f) {
            val ancho = az.entre(0.17f, 0.24f)
            val zz = minOf(z + ancho, d1)
            drawLine(v.c(V3(-0.06f, 0.9f, zz), ColorCirculo.HOLLIN, DE_LA_PUERTA), CamCirculo.p(-0.06f, 0.02f, zz), CamCirculo.p(-0.06f, al - 0.02f, zz + 0.01f), 0.9f)
            // La veta de cada tabla, curva.
            repeat(2) {
                val s = z + ancho * az.entre(0.2f, 0.8f)
                val linea = (0..6).map { i -> val y = al * i / 6f; CamCirculo.p(-0.06f, y, s + 0.015f * sin(y * 5f + s * 9f)) }
                drawPath(TrazoArcontes.suave(linea), v.c(V3(-0.06f, 0.9f, s), lerp(ColorCirculo.TABLA, Color(0xFFB08A60), 0.35f), DE_LA_PUERTA).copy(alpha = 0.45f), style = Stroke(0.5f))
            }
            z = zz
        }
        // Los dos travesaños de atrás no se ven (la puerta se abre hacia fuera): solo las cabezas de los clavos de madera.
        for (y in listOf(0.35f, 1.35f)) for (s in listOf(d0 + 0.12f, (d0 + d1) / 2f, d1 - 0.12f)) {
            val p = CamCirculo.p(-0.06f, y, s); drawCircle(v.c(V3(-0.06f, y, s), ColorCirculo.HOLLIN, DE_LA_PUERTA), 0.9f, p)
        }
        // La rendija de debajo de la puerta: la noche de fuera, una raya.
        drawLine(lerp(v.colorFuera, Color.Black, 0.55f).copy(alpha = 0.9f), CamCirculo.p(-0.05f, 0.012f, d0 + 0.04f), CamCirculo.p(-0.05f, 0.012f, d1 - 0.02f), 1.1f)
        // El quicio de piedra negra y el dintel de madera, con su grueso.
        val quicio = listOf(V3(0f, 0f, d0 - 0.13f), V3(0f, 0f, d0), V3(-0.06f, 0f, d0), V3(-0.06f, al, d0), V3(0f, al, d0), V3(0f, al + 0.02f, d0 - 0.13f))
        cara(v, quicio, ColorCirculo.PIEDRA, DE_LA_PUERTA)
        val jamba = listOf(V3(0f, 0f, d0), V3(-0.06f, 0f, d0), V3(-0.06f, al, d0), V3(0f, al, d0))
        cara(v, jamba, lerp(ColorCirculo.PIEDRA, ColorCirculo.ADOBE, 0.3f), V3(0f, 0f, 1f))
        // Del lado de la pared de enfrente el dintel apenas sobresale: ahí, arriba a la izquierda, queda la pared en penumbra.
        val dintel = listOf(V3(0.01f, al, d0 - 0.2f), V3(0.01f, al, d1 + 0.05f), V3(0.01f, al + 0.15f, d1 + 0.06f), V3(0.01f, al + 0.14f, d0 - 0.2f))
        cara(v, dintel, ColorCirculo.VIGA, DE_LA_PUERTA)
        val bajoDintel = listOf(V3(0.01f, al, d0), V3(-0.06f, al, d0), V3(-0.06f, al, d1), V3(0.01f, al, d1))
        cara(v, bajoDintel, lerp(ColorCirculo.VIGA, ColorCirculo.HOLLIN, 0.3f), ABAJO)
        tranca(v)
    }

    /**
     * La tranca, **apuntalada en diagonal** (nunca atravesada en horizontal sobre las tablas: no se lee como cruz): un palo
     * grueso que pisa en el suelo, en un hoyo, y se mete contra la puerta a media altura.
     */
    val TRANCA_PIE = V3(0.72f, 0f, 2.02f)
    val TRANCA_ARRIBA = V3(-0.04f, 0.98f, 1.8f)

    private fun DrawScope.tranca(v: VistaCirculo) {
        val a = CamCirculo.p(TRANCA_PIE); val b = CamCirculo.p(TRANCA_ARRIBA)
        val grosor = 0.055f
        val ka = CamCirculo.k(TRANCA_PIE) * grosor; val kb = CamCirculo.k(TRANCA_ARRIBA) * grosor
        val dir = (b - a); val l = dir.getDistance().coerceAtLeast(0.01f); val nrm = Offset(-dir.y / l, dir.x / l)
        val forma = poligono(listOf(a + nrm * ka, b + nrm * kb, b - nrm * kb, a - nrm * ka))
        val medio = TRANCA_PIE + (TRANCA_ARRIBA - TRANCA_PIE) * 0.5f
        drawPath(forma, Brush.linearGradient(0f to v.c(medio, ColorCirculo.VIGA, V3(0.6f, 0.2f, -0.8f)), 0.5f to v.c(medio, lerp(ColorCirculo.VIGA, ColorCirculo.CEBOLLA, 0.25f), V3(0.8f, 0.3f, 0.5f)),
            1f to v.c(medio, ColorCirculo.HOLLIN, V3(0.2f, -0.2f, 1f)), start = a + nrm * ka, end = a - nrm * ka))
        // El hoyo donde pisa y la cuña contra la puerta.
        drawOval(v.c(TRANCA_PIE, ColorCirculo.HOLLIN, ARRIBA), a - Offset(ka * 1.6f, ka * 0.5f), androidx.compose.ui.geometry.Size(ka * 3.2f, ka))
    }

    // ---------------------------------------------------------------- El suelo

    fun DrawScope.suelo(v: VistaCirculo) {
        val l = V3(v.llama.x, 0f, v.llama.z)
        // El fondo: la tierra en su penumbra, del rincón hasta delante de quien mira (la luz de la lámpara va encima, en
        // redondo: [LuzCirculo.charco]). Las paradas, donde cae cada punto en el lienzo (la perspectiva las aprieta al fondo).
        val s = V3(0.3f, 0f, 0.3f); val e = V3(3.0f, 0f, 2.45f)
        val ps = CamCirculo.p(s); val pe = CamCirculo.p(e); val largoEnLienzo = (pe - ps).getDistance()
        val ambiente = Array(7) { i ->
            val w = s + (e - s) * (i / 6f); val pen = v.penumbra(w); val t = ColorCirculo.TIERRA
            ((CamCirculo.p(w) - ps).getDistance() / largoEnLienzo).coerceIn(0f, 1f) to Color(t.red * pen.red * 1.15f, t.green * pen.green * 1.15f, t.blue * pen.blue * 1.15f)
        }
        drawPath(formaSuelo, Brush.linearGradient(*ambiente, start = ps, end = pe))
        clipPath(formaSuelo) {
            // Lo gastado alrededor del sitio de la lámpara: la tierra más lisa y más clara, pisada años.
            manchaEnPlano(V3(CirculoArcontes.LAMPARA.x, 0f, CirculoArcontes.LAMPARA.z), V3(1.1f, 0f, 0f), V3(0f, 0f, 1.0f), v.c(l + V3(0.8f, 0f, 0.3f), ColorCirculo.TIERRA_GASTADA, ARRIBA), 0.25f, 0.6f, suma = false)
            manchasDeTierra(v)
            // El brillo de lo apisonado: entre la lámpara y quien mira, la tierra lisa devuelve la llama, alargada hacia acá.
            if (v.fuerza > 0.5f) {
                val hacia = (V3(CamCirculo.CU, 0f, CamCirculo.CV) - l).let { V3(it.x, 0f, it.z) }.unidad()
                manchaEnPlano(l + hacia * 0.45f, hacia * 0.5f, V3(-hacia.z, 0f, hacia.x) * 0.11f, Color(0xFFFFE0B8), 0.2f * v.fuerza, 0.35f)
            }
        }
    }

    /** La tierra apisonada: manchas más oscuras y más claras, piedrecillas y alguna grieta. */
    private fun DrawScope.manchasDeTierra(v: VistaCirculo) {
        val az = Azar(7272L)
        repeat(60) {
            val w = V3(az.entre(0.1f, LARGO), 0f, az.entre(0.1f, FONDO))
            if (CamCirculo.hondo(w) < 0.6f) return@repeat
            val kk = CamCirculo.k(w); val p = CamCirculo.p(w)
            val r = az.entre(0.08f, 0.3f) * kk
            val tono = if (az.real() < 0.5f) lerp(ColorCirculo.TIERRA, ColorCirculo.HOLLIN, 0.35f) else lerp(ColorCirculo.TIERRA, ColorCirculo.CAL, 0.25f)
            mancha(p, r, r * CamCirculo.OJO / CamCirculo.hondo(w) * 0.9f, v.c(w, tono, ARRIBA), 0.22f)
        }
        repeat(140) {
            val w = V3(az.entre(0.1f, LARGO), 0f, az.entre(0.1f, FONDO))
            if (CamCirculo.hondo(w) < 0.6f) return@repeat
            val kk = CamCirculo.k(w); val p = CamCirculo.p(w)
            val r = az.entre(0.006f, 0.016f) * kk
            drawOval(v.c(w, lerp(ColorCirculo.PIEDRA, ColorCirculo.CAL, az.entre(0f, 0.6f)), ARRIBA), p - Offset(r, r * 0.45f), androidx.compose.ui.geometry.Size(r * 2f, r * 0.9f))
        }
        grietasYPajas(v, az)
        manchasDeAceite(v)
    }

    /**
     * Lo de cerca en la tierra apisonada (se ve grande, a un metro): grietas finas de lo seco, con su filo claro del lado de
     * la lámpara, y briznas de paja de las esteras.
     */
    private fun DrawScope.grietasYPajas(v: VistaCirculo, az: Azar) {
        val l = CirculoArcontes.LAMPARA
        repeat(16) {
            var w = l + V3(az.entre(-1.3f, 1.0f), 0f, az.entre(-1.0f, 1.1f))
            if (CamCirculo.hondo(w) < 0.95f) return@repeat
            val oscuro = v.c(w, lerp(ColorCirculo.TIERRA, ColorCirculo.HOLLIN, 0.55f), ARRIBA).copy(alpha = 0.6f)
            val claro = v.c(w, lerp(ColorCirculo.TIERRA_GASTADA, ColorCirculo.CAL, 0.3f), ARRIBA).copy(alpha = 0.5f)
            var dir = az.entre(0f, 6.28f)
            repeat(5) {
                val sig = w + V3(cos(dir) * 0.07f, 0f, sin(dir) * 0.07f)
                val kk = CamCirculo.k(w)
                drawLine(oscuro, CamCirculo.p(w), CamCirculo.p(sig), 0.006f * kk, StrokeCap.Round)
                drawLine(claro, CamCirculo.p(w) + Offset(0f, 0.004f * kk), CamCirculo.p(sig) + Offset(0f, 0.004f * kk), 0.003f * kk)
                w = sig; dir += az.entre(-0.7f, 0.7f)
            }
        }
        repeat(36) {
            val w = l + V3(az.entre(-1.4f, 1.1f), 0.002f, az.entre(-1.2f, 1.1f))
            if (CamCirculo.hondo(w) < 0.95f) return@repeat
            val g = az.entre(0f, 3.14f); val largo = az.entre(0.03f, 0.07f)
            val kk = CamCirculo.k(w)
            drawLine(v.c(w, lerp(ColorCirculo.JUNCO, Color(0xFFE8D08A), az.real()), ARRIBA).copy(alpha = 0.8f), CamCirculo.p(w), CamCirculo.p(w + V3(cos(g) * largo, 0f, sin(g) * largo)), 0.004f * kk, StrokeCap.Round)
        }
    }

    /** Alrededor de la piedra de la lámpara, el aceite de años: manchas oscuras y lisas que devuelven la llama. */
    private fun DrawScope.manchasDeAceite(v: VistaCirculo) {
        val az = Azar(3838L)
        val l = CirculoArcontes.LAMPARA
        repeat(7) {
            val a = az.entre(0f, 6.28f); val r = az.entre(0.14f, 0.32f)
            val c = l + V3(cos(a) * r, 0.001f, sin(a) * r)
            val t = az.entre(0.03f, 0.07f)
            manchaEnPlano(c, V3(t, 0f, 0f), V3(0f, 0f, t * 0.8f), Color(0xFF2A1C16), 0.45f, 0.7f, suma = false)
            if (v.fuerza > 0.5f) manchaEnPlano(c + V3(0.01f, 0f, 0.01f), V3(t * 0.4f, 0f, 0f), V3(0f, 0f, t * 0.25f), ColorCirculo.LUZ, 0.35f, 0.4f)
        }
    }
}
