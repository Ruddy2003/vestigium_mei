package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CuartoCirculo.MURO
import io.github.ruddy2003.vestigium.ui.escenas.CuartoCirculo.VENTANA_ALTO
import io.github.ruddy2003.vestigium.ui.escenas.CuartoCirculo.VENTANA_DESDE
import io.github.ruddy2003.vestigium.ui.escenas.CuartoCirculo.VENTANA_HASTA
import io.github.ruddy2003.vestigium.ui.escenas.CuartoCirculo.VENTANA_PIE
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.ABAJO
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.DE_LA_VENTANA
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.cara
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.caraDegradada
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.manchaEnPlano
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar
import kotlin.math.abs
import kotlin.math.sin

/**
 * La ventana: chica y alta, hundida en el grueso del muro (se ven el derrame de la izquierda y el intradós, alumbrados de
 * abajo por la lámpara), sin reja ni travesaños; tapada con **el trapo**, lino crudo remendado, sujeto arriba con una
 * clavija y abajo con dos piedras, **encendido por detrás** con la luz de fuera y con la sombra de la higuera. Por la
 * izquierda no cierra: la rendija deja ver un trozo del huerto (la higuera, la tapia y, lejos, una raya de lago) y por ella
 * entra **la franja fría**, que cae en diagonal en la pared de la puerta y luego en el suelo.
 */
internal object VentanaCirculo {
    /** El plano del trapo, metido en el hueco. */
    const val TRAPO_Z = -0.15f

    /** Un punto del hueco por fracciones: [f] de izquierda a derecha, [g] de abajo arriba, en el plano [z]. */
    private fun en(f: Float, g: Float, z: Float = TRAPO_Z): V3 {
        val h = huecoEn(z)
        return V3(h[0] + (h[1] - h[0]) * f, h[2] + (h[3] - h[2]) * g, z)
    }

    /** El hueco en el plano [z] (de 0, dentro, a −[MURO], fuera): el derrame lo estrecha hacia fuera. */
    private fun huecoEn(z: Float): FloatArray {
        val k = (-z / MURO).coerceIn(0f, 1f)
        return floatArrayOf(VENTANA_DESDE + 0.12f * k, VENTANA_HASTA - 0.12f * k, VENTANA_PIE + 0.06f * k, VENTANA_ALTO - 0.06f * k)
    }

    /**
     * El borde del trapo: arriba de la clavija a la derecha; abajo, de las piedras; por la izquierda deja la rendija (de un
     * dedo arriba a un palmo largo abajo). Con viento o tormenta el aire **lo hincha hacia dentro**: la punta suelta se
     * levanta y entra en el cuarto, y la rendija se [abre] (metros).
     */
    private fun bordeDelTrapo(corto: Boolean, abre: Float = 0f): List<V3> {
        val h = huecoEn(TRAPO_Z); val z = TRAPO_Z; val w = h[1] - h[0]; val alto = h[3] - h[2]
        val pie = if (corto) h[2] + 0.22f * alto else h[2] + 0.005f
        val dentro = z + abre * 1.6f
        return listOf(V3(h[0] + 0.07f, h[3], z), V3(h[1], h[3], z), V3(h[1], pie, z), V3(h[1] - 0.16f * w, pie - 0.008f + abre * 0.3f, z + abre * 0.6f),
            V3(h[1] - 0.36f * w, pie + 0.012f + abre * 0.8f, dentro), V3(h[1] - 0.55f * w, pie - 0.004f + abre * 1.1f, dentro),
            V3(h[0] + 0.3f * w + abre, pie + 0.01f + abre * 1.6f, z + abre), V3(h[0] + 0.24f * w + abre * 1.3f, pie + 0.18f * alto + abre * 0.8f, z + abre * 0.6f),
            V3(h[0] + 0.15f * w + abre * 0.6f, h[3] - 0.26f * alto, z))
    }

    /** Cuánto abre el aire la rendija: con tormenta, más; con viento, algo; si no, nada. */
    private fun abre(v: VistaCirculo): Float = when (v.m.ficha.clima) {
        io.github.ruddy2003.vestigium.vidas.Clima.TORMENTA -> 0.13f
        io.github.ruddy2003.vestigium.vidas.Clima.VIENTO -> 0.09f
        else -> 0f
    }

    /** La rendija: entre el borde izquierdo del trapo y el derrame (de un dedo arriba a un palmo abajo). Y lo de debajo, si el trapo es corto. */
    private fun huecosAbiertos(corto: Boolean, abre: Float = 0f): List<List<V3>> {
        val h = huecoEn(TRAPO_Z); val z = TRAPO_Z
        val b = bordeDelTrapo(corto, abre)
        val rendija = listOf(V3(h[0], h[3], z), b[0], b[8], b[7], b[6], V3(h[0], b[6].y, z))
        return if (!corto) listOf(rendija) else listOf(rendija, listOf(V3(h[0], h[2], z), V3(h[1], h[2], z), V3(h[1], b[2].y, z), b[6], V3(h[0], b[6].y, z)))
    }

    /** Cuánto se enciende el trapo por detrás: la luz de fuera por lo que pesa a esta hora ([VistaCirculo.pesoFuera]). */
    fun brillo(v: VistaCirculo): Float = v.fuerzaFuera * v.pesoFuera

    fun DrawScope.ventana(v: VistaCirculo) {
        val corto = CirculoArcontes.trapoCorto(v.m)
        val colorFuera = v.colorFuera; val g = brillo(v)
        // El resplandor del trapo en la pared, alrededor del hueco: a las 19:00 tiñe de cobre media pared.
        clipPath(CuartoCirculo.formaDe(PiezasCirculo.Plano.VENTANA)) {
            val c = CuartoCirculo.TRAPO_CENTRO.copy(z = 0.002f)
            val tinte = tinte(v)
            manchaEnPlano(c, V3(2.1f, 0f, 0f), V3(0f, 1.4f, 0f), tinte, 0.36f * g, 0.4f)
            manchaEnPlano(c, V3(0.95f, 0f, 0f), V3(0f, 0.7f, 0f), lerp(tinte, colorFuera, 0.4f), 0.26f * g, 0.4f)
        }
        dintel(v)
        // Lo de fuera, por la rendija (y por debajo si el trapo es corto): se pinta primero el fondo del hueco.
        val fondo = huecoEn(-MURO)
        drawPath(CamCirculo.forma(listOf(V3(fondo[0] - 0.1f, fondo[2] - 0.1f, -MURO), V3(fondo[1] + 0.1f, fondo[2] - 0.1f, -MURO), V3(fondo[1] + 0.1f, fondo[3] + 0.1f, -MURO), V3(fondo[0] - 0.1f, fondo[3] + 0.1f, -MURO))),
            v.c(en(0.5f, 0.5f, -MURO), lerp(ColorCirculo.ADOBE, ColorCirculo.HOLLIN, 0.4f), DE_LA_VENTANA))
        for (h in huecosAbiertos(corto, abre(v))) {
            val forma = CamCirculo.forma(h)
            clipPath(forma) { deFuera(v) }
        }
        trapo(v, corto)
        derrame(v)
        if (v.llueve) humedad(v)
    }

    /**
     * Con lluvia, el agua que se cuela por el alféizar: una mancha de humedad que baja por la pared desde el canto, más
     * oscura arriba, con unos chorreones que se apagan.
     */
    private fun DrawScope.humedad(v: VistaCirculo) {
        val oscuro = Color(0xFF241C22)
        val medio = (VENTANA_DESDE + VENTANA_HASTA) / 2f
        clipPath(CuartoCirculo.formaDe(PiezasCirculo.Plano.VENTANA)) {
            manchaEnPlano(V3(medio, VENTANA_PIE - 0.2f, 0.002f), V3(0.68f, 0f, 0f), V3(0f, 0.36f, 0f), oscuro, 0.55f, 0.5f, suma = false)
            val az = Azar(5252L)
            for (i in 0 until 5) {
                val x = VENTANA_DESDE + 0.12f + 0.19f * i + az.entre(-0.04f, 0.04f); val largo = az.entre(0.12f, 0.32f)
                val a = CamCirculo.p(x, VENTANA_PIE - 0.02f, 0.002f); val b = CamCirculo.p(x + az.entre(-0.02f, 0.02f), VENTANA_PIE - largo, 0.002f)
                drawLine(Brush.verticalGradient(0f to oscuro.copy(alpha = 0.55f), 1f to oscuro.copy(alpha = 0f), startY = a.y, endY = b.y), a, b, 2f, StrokeCap.Round)
                // El filo mojado de cada chorreón, que devuelve la lámpara.
                drawLine(Brush.verticalGradient(0f to ColorCirculo.LUZ.copy(alpha = 0.3f * v.fuerza), 1f to ColorCirculo.LUZ.copy(alpha = 0f), startY = a.y, endY = b.y), a + Offset(0.8f, 0f), b + Offset(0.8f, 0f), 0.5f, blendMode = BlendMode.Plus)
            }
        }
    }

    /** El dintel de madera encima del hueco, metido en la pared. */
    private fun DrawScope.dintel(v: VistaCirculo) {
        val d = listOf(V3(VENTANA_DESDE - 0.16f, VENTANA_ALTO, 0.004f), V3(VENTANA_HASTA + 0.18f, VENTANA_ALTO, 0.004f), V3(VENTANA_HASTA + 0.18f, VENTANA_ALTO + 0.13f, 0.004f), V3(VENTANA_DESDE - 0.16f, VENTANA_ALTO + 0.12f, 0.004f))
        caraDegradada(v, d, ColorCirculo.VIGA, DE_LA_VENTANA, V3(VENTANA_DESDE - 0.16f, VENTANA_ALTO + 0.06f, 0f), V3(VENTANA_HASTA + 0.18f, VENTANA_ALTO + 0.06f, 0f))
        val medio = (VENTANA_DESDE + VENTANA_HASTA) / 2f
        drawLine(v.c(V3(medio, VENTANA_ALTO + 0.06f, 0f), ColorCirculo.HOLLIN, DE_LA_VENTANA).copy(alpha = 0.5f), CamCirculo.p(VENTANA_DESDE - 0.1f, VENTANA_ALTO + 0.07f, 0.004f), CamCirculo.p(VENTANA_HASTA + 0.1f, VENTANA_ALTO + 0.06f, 0.004f), 0.7f)
    }

    /**
     * El derrame de la izquierda y el intradós, del canto de dentro al trapo: se ven de abajo, con la lámpara de un lado y el
     * trapo del otro. El alféizar queda por encima de los ojos: se ve solo su canto.
     */
    private fun DrawScope.derrame(v: VistaCirculo) {
        val h = huecoEn(TRAPO_Z)
        val intrados = listOf(V3(VENTANA_DESDE, VENTANA_ALTO, 0f), V3(VENTANA_HASTA, VENTANA_ALTO, 0f), V3(h[1], h[3], TRAPO_Z), V3(h[0], h[3], TRAPO_Z))
        cara(v, intrados, lerp(ColorCirculo.CAL, ColorCirculo.ADOBE, 0.35f), ABAJO)
        val izq = listOf(V3(VENTANA_DESDE, VENTANA_PIE, 0f), V3(VENTANA_DESDE, VENTANA_ALTO, 0f), V3(h[0], h[3], TRAPO_Z), V3(h[0], h[2], TRAPO_Z))
        val n = V3(0.95f, 0f, 0.3f)
        drawPath(CamCirculo.forma(izq), Brush.verticalGradient(0f to v.c(V3(VENTANA_DESDE, VENTANA_ALTO, -0.05f), ColorCirculo.ADOBE, n), 1f to v.c(V3(VENTANA_DESDE, VENTANA_PIE, -0.05f), ColorCirculo.ADOBE, n),
            startY = CamCirculo.p(VENTANA_DESDE, VENTANA_ALTO, 0f).y, endY = CamCirculo.p(VENTANA_DESDE, VENTANA_PIE, 0f).y))
        // La luz de fuera roza el derrame junto a la rendija.
        val (c, k) = colorDeLaRendija(v)
        drawPath(CamCirculo.forma(listOf(V3(VENTANA_DESDE + 0.02f, VENTANA_PIE + 0.04f, -0.005f), V3(h[0], h[2] + 0.02f, TRAPO_Z), V3(h[0], h[2] + 0.2f, TRAPO_Z), V3(VENTANA_DESDE + 0.01f, VENTANA_PIE + 0.3f, -0.005f))),
            c.copy(alpha = (0.35f * k).coerceIn(0f, 1f)), blendMode = BlendMode.Plus)
        // El canto del alféizar, un poco salido.
        val a = CamCirculo.p(VENTANA_DESDE - 0.04f, VENTANA_PIE, 0.02f); val b = CamCirculo.p(VENTANA_HASTA + 0.04f, VENTANA_PIE, 0.02f)
        val medio = V3((VENTANA_DESDE + VENTANA_HASTA) / 2f, VENTANA_PIE, 0.03f)
        drawLine(v.c(medio, ColorCirculo.CAL, V3(0f, -0.3f, 1f)), a, b, 2.2f, StrokeCap.Round)
        drawLine(v.c(medio, ColorCirculo.HOLLIN, V3(0f, -1f, 0.3f)).copy(alpha = 0.6f), a + Offset(0f, 1.4f), b + Offset(0f, 1.4f), 0.9f)
    }

    /** El color y la fuerza de lo que entra por la rendija: lo de fuera o, la noche del sello, el blanco violeta de la grieta. */
    fun colorDeLaRendija(v: VistaCirculo): Pair<Color, Float> =
        if (CirculoArcontes.grieta(v.m)) ColorArcontes.FIGURA to 1.1f else lerp(v.colorFuera, Color.White, 0.15f) to v.fuerzaFuera

    // ---------------------------------------------------------------- Lo de fuera

    /** El huerto por la rendija: el cielo de esta hora, la raya del lago, la tapia, la higuera y, si toca, Janucá, la cabaña y la lluvia. */
    private fun DrawScope.deFuera(v: VistaCirculo) {
        val l = v.fuera
        val arriba = CamCirculo.p(en(0.5f, 0f, -MURO).copy(y = VENTANA_ALTO + 0.2f)).y; val abajo = CamCirculo.p(en(0.5f, 0f, -MURO).copy(y = VENTANA_PIE - 0.1f)).y
        val x0 = CamCirculo.p(VENTANA_DESDE - 0.2f, 1.4f, -MURO).x; val x1 = CamCirculo.p(VENTANA_HASTA + 0.2f, 1.4f, -MURO).x
        drawRect(Brush.verticalGradient(0f to l.alto, 0.55f to l.medio, 1f to l.bajo, startY = arriba, endY = abajo), Offset(x0, arriba), Size(x1 - x0, abajo - arriba))
        if (CirculoArcontes.grieta(v.m)) { grietaEnLaRendija(v); return }
        estrellas(v, arriba, abajo)
        // La luna, si está alta, alumbra el lago: una raya de plata; si no, el lago con el color del cielo bajo.
        val yLago = CamCirculo.p(en(0.5f, 0.22f, -MURO)).y
        val lago = lerp(lerp(ColorArcontes.LAGO_HONDO, l.bajo, 0.45f), ColorArcontes.LUNA, 0.5f * CirculoArcontes.luna(v.m))
        drawRect(lago, Offset(x0, yLago), Size(x1 - x0, 2f))
        val yTapia = CamCirculo.p(en(0.5f, 0.15f, -MURO)).y
        drawRect(lerp(ColorArcontes.BASALTO, l.bajo, 0.15f), Offset(x0, yTapia), Size(x1 - x0, abajo - yTapia))
        drawLine(lerp(ColorArcontes.ADOBE, v.colorFuera, 0.5f).copy(alpha = 0.6f), Offset(x0, yTapia), Offset(x1, yTapia), 0.6f)
        // Lo que solo se ve por la rendija va dentro de ella (en el lienzo, entre su borde y el del trapo).
        val r0 = CamCirculo.p(en(0f, 0.3f)).x; val r1 = CamCirculo.p(en(0.26f, 0.3f)).x
        val noches = CirculoArcontes.januca(v.m)
        // Las lucecitas de Janucá en las puertas de enfrente, al otro lado del huerto: tantas como noches, las que caben.
        if (noches > 0) for (i in 0 until minOf(noches, 3)) {
            val p = Offset(r0 + 1.5f + (r1 - r0 - 3f) * (i + 0.5f) / 3f, yTapia - 1.6f - 0.7f * (i % 2))
            drawCircle(ColorArcontes.HALO.copy(alpha = 0.5f), 3.4f, p, blendMode = BlendMode.Plus)
            drawCircle(ColorArcontes.LLAMA, 1f, p)
        }
        if (CirculoArcontes.cabana(v.m)) cabana(v, Offset((r0 + r1) / 2f - 5f, yTapia + 1.5f))
        higuera(v)
        if (v.llueve) {
            // La lluvia, de través, contra lo oscuro del huerto (lo vivo añade las gotas que caen).
            val az = Azar(5151L)
            repeat(16) {
                val p = Offset(az.entre(x0, x1), az.entre(arriba, abajo))
                drawLine(lerp(l.medio, Color.White, 0.35f).copy(alpha = 0.4f), p, p + Offset(-1.2f, 4.5f), 0.4f)
            }
        }
    }

    /** Por la rendija, un punto de estrellas (sin luna, más; con luna, alguna): puntos finos con su halo, nunca de puntas. */
    private fun DrawScope.estrellas(v: VistaCirculo, arriba: Float, abajo: Float) {
        val f = CirculoArcontes.fuera(v.m)
        if (f != CirculoArcontes.Fuera.ESTRELLAS && f != CirculoArcontes.Fuera.PLATA) return
        val r0 = CamCirculo.p(en(0f, 0.6f)).x; val r1 = CamCirculo.p(en(0.19f, 0.6f)).x
        val az = Azar(6363L)
        repeat(if (f == CirculoArcontes.Fuera.ESTRELLAS) 6 else 2) {
            val p = Offset(az.entre(r0, r1), az.entre(arriba + 2f, arriba + (abajo - arriba) * 0.6f))
            val r = az.entre(0.35f, 0.7f)
            drawCircle(Color(0xFFB8C4FF).copy(alpha = 0.3f), r * 3f, p, blendMode = BlendMode.Plus)
            drawCircle(Color(0xFFEFF2FF).copy(alpha = az.entre(0.7f, 1f)), r, p)
        }
    }

    /** La rama de la higuera fuera, en el plano de [z]: de abajo a la izquierda (lo que se ve por la rendija) a arriba a la derecha. */
    private fun ramaDeHiguera(z: Float): List<V3> = listOf(en(-0.25f, 0.18f, z), en(0.15f, 0.4f, z), en(0.55f, 0.62f, z), en(1.05f, 0.86f, z))

    /** La rama de la higuera que cruza la rendija: oscura contra el cielo, con hojas, higos o pelada según el mes. */
    private fun DrawScope.higuera(v: VistaCirculo) {
        val tono = lerp(Color(0xFF1E2024), v.fuera.medio, 0.12f)
        val mundo = ramaDeHiguera(-MURO - 0.2f)
        val rama = mundo.map { CamCirculo.p(it) }
        val kk = CamCirculo.k(mundo[1])
        drawPath(TrazoArcontes.suave(rama), tono, style = Stroke(0.03f * kk, cap = StrokeCap.Round))
        val az = Azar(8080L)
        val h = CirculoArcontes.higuera(v.m)
        for (i in 0 until 8) {
            val t = i / 7f; val p = rama[0] + (rama[3] - rama[0]) * t + Offset(az.entre(-2.5f, 2.5f), az.entre(-4f, 1.5f))
            when (h) {
                CirculoArcontes.Higuera.PELADA -> drawLine(tono, p, p + Offset(az.entre(-4f, 4f), az.entre(-5f, -2f)), 0.8f, StrokeCap.Round)
                CirculoArcontes.Higuera.BROTES -> drawCircle(lerp(tono, Color(0xFF5E7A3E), 0.35f), 1.4f, p)
                else -> hoja(p, (0.06f + az.entre(0f, 0.025f)) * kk, az.entre(-0.6f, 0.6f), if (h == CirculoArcontes.Higuera.AMARILLA) lerp(tono, Color(0xFF8A7030), 0.35f) else tono)
            }
            if (h == CirculoArcontes.Higuera.HIGOS && i % 2 == 1) drawCircle(lerp(tono, Color(0xFF5A3A4A), 0.4f), 1.2f, p + Offset(0.6f, 2.8f))
        }
    }

    /**
     * Una hoja de higuera, de tres lóbulos romos (la silueta, contra el cielo o en sombra sobre el trapo). Tres y romos, no
     * cinco puntas: de cinco, a tamaño de teléfono se leía una estrella, y recortada por la rendija, un aspa.
     */
    fun DrawScope.hoja(c: Offset, r: Float, giro: Float, color: Color) {
        // Una sola silueta (no círculos encimados): el radio sube y baja tres veces alrededor, con la muesca del rabo abajo.
        val puntos = (0 until 20).map { i ->
            val a = i / 20f * 6.2832f
            val lobulo = 0.7f + 0.3f * kotlin.math.cos(3f * a)
            val muesca = if (kotlin.math.abs(a - 3.1416f) < 0.35f) 0.55f else 1f
            val ang = a + giro - 1.5708f
            c + Offset(kotlin.math.cos(ang), sin(ang)) * (r * lobulo * muesca)
        }
        drawPath(TrazoArcontes.suave(puntos, cerrar = true, tension = 0.45f), color)
    }

    /** La cabaña de ramas de Sucot en el huerto, con su lucecita dentro (que se cuela entre las ramas del techo). */
    private fun DrawScope.cabana(v: VistaCirculo, pie: Offset) {
        val ancho = 12f; val alto = 7f
        drawRect(lerp(Color(0xFF2A2A1E), v.fuera.medio, 0.1f), pie - Offset(0f, alto), Size(ancho, alto))
        // La entrada, abierta: la luz de dentro sale por ella (un hueco cálido, no un punto).
        val puerta = pie + Offset(ancho * 0.55f, -alto * 0.78f)
        drawCircle(ColorArcontes.HALO.copy(alpha = 0.35f), 6f, puerta + Offset(1.3f, 3f), blendMode = BlendMode.Plus)
        drawRect(lerp(ColorArcontes.LLAMA, Color(0xFFFFE0A0), 0.3f), puerta, Size(ancho * 0.22f, alto * 0.78f))
        // El techo de ramas, todas inclinadas del mismo lado (ninguna se cruza).
        for (i in 0 until 7) drawLine(Color(0xFF3A4A28), pie + Offset(i * 1.9f - 0.5f, -alto), pie + Offset(i * 1.9f + 1.4f, -alto - 2.6f), 1f, StrokeCap.Round)
    }

    /** La noche del sello: la rendija es un hilo de luz blanca con borde violeta. Siempre pequeña, nunca un estallido. */
    private fun DrawScope.grietaEnLaRendija(v: VistaCirculo) {
        val h = huecoEn(TRAPO_Z)
        val a = CamCirculo.p(h[0] + 0.03f, h[3] - 0.02f, TRAPO_Z); val b = CamCirculo.p(h[0] + 0.07f, h[2] + 0.03f, TRAPO_Z)
        drawLine(ColorArcontes.FIGURA_BORDE.copy(alpha = 0.8f), a, b, 4f, StrokeCap.Round)
        drawLine(ColorArcontes.FIGURA, a, b, 1.6f, StrokeCap.Round)
    }

    // ---------------------------------------------------------------- El trapo

    /**
     * El trapo: tela basta con luz detrás. Por delante le da la lámpara, desde abajo; por detrás, la luz de fuera, que pasa
     * más donde la tela es sencilla y menos en el dobladillo, en el remiendo y donde cae la sombra de la higuera.
     */
    /** El color que pasa el trapo: el de fuera, más cobre a las 19:00, más hondo en la hora azul, más plata con luna. */
    fun tinte(v: VistaCirculo): Color = when (CirculoArcontes.fuera(v.m)) {
        CirculoArcontes.Fuera.COBRE -> lerp(v.colorFuera, Color(0xFFFF5A1E), 0.55f)
        CirculoArcontes.Fuera.AZUL -> lerp(v.colorFuera, Color(0xFF1630C8), 0.8f)
        CirculoArcontes.Fuera.PLATA -> lerp(v.colorFuera, Color(0xFFDCE4FF), 0.3f)
        else -> v.colorFuera
    }

    private fun DrawScope.trapo(v: VistaCirculo, corto: Boolean) {
        val borde = bordeDelTrapo(corto, abre(v))
        val forma = TrazoArcontes.suave(borde.map { CamCirculo.p(it) }, cerrar = true, tension = 0.3f)
        val fuera = tinte(v); val g = brillo(v)
        val centro = en(0.5f, 0.5f)
        // Por delante le da la lámpara, poco (la tela es fina: casi toda la luz la atraviesa y se va).
        val lampara = v.c(centro, ColorCirculo.TRAPO, DE_LA_VENTANA)
        val delante = Color(lampara.red * 0.3f, lampara.green * 0.3f, lampara.blue * 0.32f)
        // Lo que pasa, sin quemarse a blanco: si un canal se sale, se baja todo junto (el cobre sigue cobre). La tela cruda
        // apenas tiñe lo que la atraviesa: el azul de la hora azul pasa azul.
        val pasa = lerp(ColorCirculo.TRAPO, Color.White, 0.55f)
        fun detras(cuanto: Float): Color {
            val r = delante.red + pasa.red * fuera.red * cuanto; val gg = delante.green + pasa.green * fuera.green * cuanto
            val b = delante.blue + pasa.blue * fuera.blue * cuanto
            val tope = maxOf(r, gg, b, 0.96f) / 0.96f
            return Color(r / tope, gg / tope, b / tope)
        }
        val arriba = CamCirculo.p(en(0.5f, 1f)).y; val abajo = CamCirculo.p(en(0.5f, 0f)).y
        // Tela basta encendida por detrás: deja pasar la luz de fuera a medias (no es un papel blanco).
        drawPath(forma, Brush.verticalGradient(0f to detras(0.5f * g), 0.3f to detras(0.82f * g), 0.75f to detras(0.72f * g), 1f to detras(0.4f * g), startY = arriba, endY = abajo))
        clipPath(forma) {
            if (CirculoArcontes.januca(v.m) > 0) brasasDeJanuca(v)
            if (CirculoArcontes.cabana(v.m)) ramasDeSucot(v)
            trama(v, g)
            if (abre(v) > 0f) hinchado(v, fuera, g)
            // Mojado, la tela pesa y oscurece de abajo arriba (el agua sube por el tejido) y chorrea.
            if (v.llueve) empapado(arriba, abajo)
            sombraDeHiguera(v, g)
            pliegues(g)
            remiendo(g)
        }
        // El dobladillo de arriba, doble (pasa menos luz), la clavija de la punta izquierda y una piedra en la punta de abajo.
        drawPath(TrazoArcontes.suave(listOf(CamCirculo.p(borde[0]), CamCirculo.p((borde[0] + borde[1]) * 0.5f + V3(0f, -0.025f, 0f)), CamCirculo.p(borde[1]))),
            lerp(delante, ColorCirculo.HOLLIN, 0.25f).copy(alpha = 0.75f), style = Stroke(2.2f))
        val clavija = CamCirculo.p(borde[0] + V3(0.01f, -0.01f, 0.02f))
        drawLine(v.c(en(0.05f, 1f, -0.1f), ColorCirculo.VIGA, V3(0.3f, -0.6f, 1f)), clavija, clavija + Offset(3.2f, 1.7f), 2f, StrokeCap.Round)
        val piedra = en(0.86f, 0f).copy(y = borde[2].y + 0.015f, z = TRAPO_Z + 0.03f); val p = CamCirculo.p(piedra)
        drawOval(v.c(piedra + V3(0f, 0.015f, 0.02f), lerp(ColorCirculo.PIEDRA, ColorCirculo.BARRO, 0.3f), V3(0f, -0.4f, 1f)), p - Offset(4.6f, 2f), Size(9.2f, 3.3f))
        drawArc(v.c(piedra + V3(0f, 0.035f, -0.03f), lerp(ColorCirculo.PIEDRA, ColorCirculo.CAL, 0.3f), ABAJO), 190f, 150f, false, p - Offset(4.3f, 1.9f), Size(8.6f, 3f), style = Stroke(0.6f))
        // Un hilo suelto, colgando del borde de abajo.
        val hilo = CamCirculo.p(en(0.48f, 0f).copy(y = borde[4].y, z = borde[4].z))
        drawLine(lerp(delante, ColorCirculo.TRAPO, 0.3f).copy(alpha = 0.7f), hilo, hilo + Offset(0.8f, 4.2f), 0.5f)
    }

    /** La trama de la tela basta, que se ve con la luz detrás: hilos de través, más o menos gruesos (solo de través: sin cuadrícula). */
    private fun DrawScope.trama(v: VistaCirculo, g: Float) {
        val az = Azar(7171L)
        val c = Color(0xFF2E2634).copy(alpha = (0.02f + 0.03f * g).coerceIn(0f, 0.06f))
        var s = 0.01f
        while (s < 1f) {
            val a = CamCirculo.p(en(-0.05f, s)); val b = CamCirculo.p(en(1.05f, s + az.entre(-0.006f, 0.006f)))
            drawLine(c.copy(alpha = c.alpha * az.entre(0.5f, 1.3f)), a, b, az.entre(0.25f, 0.45f))
            s += az.entre(0.012f, 0.026f)
        }
    }

    /** Con viento, la tela hinchada hacia dentro: el vientre más claro (estirada, pasa más luz) y los pliegues que tira el aire, todos hacia el mismo lado. */
    private fun DrawScope.hinchado(v: VistaCirculo, fuera: Color, g: Float) {
        manchaEnPlano(en(0.55f, 0.4f), V3(0.36f, 0f, 0f), V3(0f, 0.3f, 0f), lerp(fuera, Color.White, 0.3f), 0.35f * g.coerceAtLeast(0.4f), 0.45f)
        val oscuro = Color(0xFF2E2634).copy(alpha = 0.3f)
        for (i in 0 until 4) {
            val d = 0.15f + 0.2f * i
            val linea = listOf(en(d - 0.12f, 0.98f), en(d, 0.7f), en(d + 0.1f, 0.42f), en(d + 0.24f, 0.16f)).map { CamCirculo.p(it) }
            drawPath(TrazoArcontes.suave(linea), oscuro, style = Stroke(1.6f, cap = StrokeCap.Round))
        }
    }

    /** Empapada: oscura de abajo arriba, con los regueros del agua que baja por la tela. */
    private fun DrawScope.empapado(arriba: Float, abajo: Float) {
        val agua = Color(0xFF1E1820)
        drawRect(Brush.verticalGradient(0f to agua.copy(alpha = 0.25f), 0.45f to agua.copy(alpha = 0.45f), 1f to agua.copy(alpha = 0.72f), startY = arriba, endY = abajo), Offset(0f, arriba), Size(ANCHO, abajo - arriba))
        val az = Azar(7373L)
        for (i in 0 until 6) {
            val f = 0.12f + 0.15f * i + az.entre(-0.03f, 0.03f)
            val a = CamCirculo.p(en(f, az.entre(0.55f, 0.95f))); val b = CamCirculo.p(en(f + az.entre(-0.02f, 0.02f), 0f))
            drawLine(agua.copy(alpha = 0.35f), a, b, az.entre(1.2f, 2.2f), StrokeCap.Round)
        }
    }

    /**
     * Janucá: las lucecitas de las puertas de enfrente, **a través de la trama del trapo**, como brasas cálidas detrás de la
     * tela (borrosas, en hilera abajo, tantas como noches, hasta ocho); y un calor tenue en lo bajo de la tela.
     */
    private fun DrawScope.brasasDeJanuca(v: VistaCirculo) {
        val noches = minOf(CirculoArcontes.januca(v.m), 8)
        manchaEnPlano(en(0.62f, 0.2f), V3(0.48f, 0f, 0f), V3(0f, 0.22f, 0f), Color(0xFFFF8A3A), 0.32f, 0.45f)
        val az = Azar(2525L)
        // Cada luz, borrosa por la tela: un óvalo cálido, más alto que ancho, sin corazón blanco (brasas, no perlas).
        for (i in 0 until noches) {
            val w = en(0.36f + 0.6f * (i + 0.5f) / 8f, 0.16f + 0.06f * (i % 3) + az.entre(-0.02f, 0.02f))
            val p = CamCirculo.p(w); val k = CamCirculo.k(w)
            val r = 0.055f * k
            withTransform({ scale(1f, 1.5f, p) }) {
                drawCircle(Brush.radialGradient(0f to Color(0xFFFFB050).copy(alpha = 0.55f), 0.45f to Color(0xFFFF7A2A).copy(alpha = 0.28f), 1f to Color(0xFFFF5A1A).copy(alpha = 0f), center = p, radius = r), r, p, blendMode = BlendMode.Plus)
            }
        }
    }

    /**
     * Sucot: la cabaña de ramas del huerto, pegada a la ventana, con su luz cálida dentro, **echa la sombra de sus ramas en
     * el trapo**: el techo de la cabaña es de hojas de palma tendidas, así que en la tela se ven sus sombras como **cintas
     * largas y blandas que cuelgan casi paralelas**, unas más cerca (más negras y nítidas) y otras más lejos (anchas y
     * borrosas), con la luz cálida colándose entre ellas. Sin hojitas de lado (se leían como flechas) y sin cruzarse nunca.
     */
    private fun DrawScope.ramasDeSucot(v: VistaCirculo) {
        manchaEnPlano(en(0.6f, 0.36f), V3(0.56f, 0f, 0f), V3(0f, 0.46f, 0f), Color(0xFFFFA048), 0.55f, 0.45f)
        val sombra = Color(0xFF2A1E1C)
        val az = Azar(3434L)
        val kk = CamCirculo.k(en(0.5f, 0.5f))
        // Cada cinta: de arriba (donde se apoya en el techo de la cabaña) baja y se vence un poco hacia la derecha.
        for (i in 0 until 7) {
            val f0 = 0.1f + 0.13f * i + az.entre(-0.03f, 0.03f)
            val lejos = i % 2 == 1
            val largo = az.entre(0.55f, 0.85f)
            val linea = (0..4).map { j ->
                val s = j / 4f
                CamCirculo.p(en(f0 + 0.1f * s * s + az.entre(-0.01f, 0.01f), 1.02f - largo * s))
            }
            val trazo = TrazoArcontes.suave(linea)
            val capas = if (lejos) listOf(0.09f to 0.07f, 0.06f to 0.08f) else listOf(0.07f to 0.08f, 0.045f to 0.12f, 0.025f to 0.18f)
            for ((ancho, a) in capas) drawPath(trazo, sombra.copy(alpha = a), style = Stroke(ancho * kk, cap = StrokeCap.Round))
        }
    }

    /** La sombra de la higuera en el trapo: hojas de tres lóbulos y la rama, borrosas; pelada en invierno, solo ramitas. */
    private fun DrawScope.sombraDeHiguera(v: VistaCirculo, g: Float) {
        if (g < 0.15f) return
        val c = Color(0xFF2E2A3A).copy(alpha = ((0.22f + 0.22f * (if (CirculoArcontes.fuera(v.m) == CirculoArcontes.Fuera.PLATA) 1f else 0f)) * g.coerceAtMost(1f)).coerceIn(0f, 1f))
        val az = Azar(8181L)
        val rama = listOf(en(0.22f, 0.3f), en(0.45f, 0.5f), en(0.72f, 0.62f), en(1f, 0.9f))
        val kk = CamCirculo.k(rama[1])
        drawPath(TrazoArcontes.suave(rama.map { CamCirculo.p(it) }), c, style = Stroke(0.025f * kk, cap = StrokeCap.Round))
        val h = CirculoArcontes.higuera(v.m)
        for (i in 0 until 5) {
            val w = rama[0] + (rama[3] - rama[0]) * ((i + 0.5f) / 5f) + V3(az.entre(-0.04f, 0.04f), az.entre(-0.09f, 0.1f), 0f)
            val p = CamCirculo.p(w)
            if (h == CirculoArcontes.Higuera.PELADA) drawLine(c, p, p + Offset(az.entre(-4f, 4f), az.entre(-5f, -2.5f)), 0.9f, StrokeCap.Round)
            else hoja(p, (if (h == CirculoArcontes.Higuera.BROTES) 0.03f else 0.065f) * kk, az.entre(-0.8f, 0.8f), c)
        }
    }

    /**
     * Los pliegues: la tela cuelga de sus dos puntas de arriba y se vence en medio, así que hace guirnaldas: curvas en «U»
     * de punta a punta, una dentro de otra, cada una más honda (más oscuras, donde hay más tela que atravesar) con su lomo
     * claro encima. **Nunca se cruzan** (de una punta a otra, en aspa, se leería una cruz). Abajo, el vientre.
     */
    private fun DrawScope.pliegues(k: Float) {
        val h = huecoEn(TRAPO_Z)
        val a = (0.06f + 0.06f * k).coerceIn(0f, 0.18f)
        val ancho = h[1] - h[0]; val alto = h[3] - h[2]
        val kk = CamCirculo.k(en(0.5f, 0.5f))
        // Cada guirnalda es una banda ancha y blanda (la tela que se dobla), no una raya: tres trazos encimados, de ancho a
        // fino, que hacen el borde difuso; y encima, el lomo claro, también blando.
        for (i in 0 until 3) {
            val dentro = 0.06f + 0.07f * i
            val hondo = alto * (0.22f + 0.17f * i)
            val puntos = (0..6).map { j ->
                val s = j / 6f
                V3(h[0] + dentro + (ancho - 2f * dentro) * s, h[3] - 0.02f - hondo * (1f - (2f * s - 1f) * (2f * s - 1f)), TRAPO_Z)
            }
            val trazo = TrazoArcontes.suave(puntos.map { CamCirculo.p(it) })
            val lomo = TrazoArcontes.suave(puntos.map { CamCirculo.p(it + V3(0f, 0.045f, 0f)) })
            for ((w, f) in listOf(0.1f to 0.3f, 0.06f to 0.45f, 0.03f to 0.7f)) {
                drawPath(trazo, Color(0xFF2E2634).copy(alpha = a * f), style = Stroke(w * kk * (1f - 0.15f * i), cap = StrokeCap.Round))
                drawPath(lomo, Color.White.copy(alpha = a * f * 0.2f), style = Stroke(w * kk * 0.6f, cap = StrokeCap.Round), blendMode = BlendMode.Plus)
            }
        }
        val vientre = CamCirculo.p(en(0.54f, 0.08f))
        mancha(vientre, 0.3f * kk, 0.07f * kk, Color(0xFF2E2634), (0.2f * k).coerceIn(0f, 1f))
    }

    /** El remiendo: un trozo de otra tela, más gruesa (pasa menos luz), con el borde cosido. */
    private fun DrawScope.remiendo(k: Float) {
        val r = listOf(en(0.62f, 0.2f), en(0.8f, 0.22f), en(0.81f, 0.44f), en(0.63f, 0.42f))
        val forma = CamCirculo.forma(r)
        drawPath(forma, Color(0xFF3A2E30).copy(alpha = (0.18f + 0.14f * k).coerceIn(0f, 1f)))
        drawPath(forma, Color(0xFF2A2026).copy(alpha = 0.35f), style = Stroke(0.6f))
    }

    // ---------------------------------------------------------------- La franja fría

    /**
     * La franja fría **[Diseño propio]**: la rendija proyectada por la luz de fuera ([CirculoArcontes.direccionFria]) sobre la
     * pared de la puerta y el suelo, cada trozo recortado a su plano; en el aire, el haz tenue con su polvo. Con luna, la
     * sombra de la rama la corta. La noche del sello, blanca con borde violeta.
     */
    fun DrawScope.franjaFria(v: VistaCirculo) {
        val f = franja(v) ?: return
        for (plano in listOf(PiezasCirculo.Plano.PUERTA, PiezasCirculo.Plano.SUELO)) clipPath(CuartoCirculo.formaDe(plano)) { franjaEn(f, plano) }
        haz(v, f.d, f.rendija, f.color, f.k)
    }

    /**
     * La franja sobre lo que está tendido en el suelo (las esteras, los pellejos), que se pintan después que ella: quien
     * llama ya recortó a su forma. Así la luz de la rendija cae también encima del ruedo.
     */
    fun DrawScope.franjaSobreLoTendido(v: VistaCirculo) {
        val f = franja(v) ?: return
        if (f.cae == CirculoArcontes.Cae.SUELO) franjaEn(f, PiezasCirculo.Plano.SUELO)
    }

    /** Lo que hace falta para pintar la franja de esta noche (o null si no hay). */
    private class Franja(val d: V3, val color: Color, val k: Float, val rendija: List<V3>, val grieta: Boolean, val plata: Boolean,
        val cae: CirculoArcontes.Cae, val dondeCae: V3, val nitida: Boolean)

    private fun franja(v: VistaCirculo): Franja? {
        if (!CirculoArcontes.hayFranja(v.m) && !CirculoArcontes.grieta(v.m)) return null
        val (color0, k) = colorDeLaRendija(v)
        val fuera = CirculoArcontes.fuera(v.m)
        // A las 19:00 la franja es rosada (el cobre del ocaso, aclarado); en la hora azul, de un azul hondo.
        val color = when {
            CirculoArcontes.grieta(v.m) -> color0
            fuera == CirculoArcontes.Fuera.COBRE -> lerp(color0, Color(0xFFFF7A86), 0.65f)
            fuera == CirculoArcontes.Fuera.AZUL -> lerp(color0, Color(0xFF4A64D0), 0.35f)
            else -> color0
        }
        val (cae, dondeCae) = CirculoArcontes.franja(v.m)
        return Franja(CirculoArcontes.direccionFria(v.m), color, k, huecosAbiertos(false)[0].map { it.copy(z = -0.01f) }, CirculoArcontes.grieta(v.m),
            fuera == CirculoArcontes.Fuera.PLATA, cae, dondeCae, directa(v) >= 0.6f)
    }

    /**
     * La franja en un [plano] (sin recortar): la mancha blanda donde cae, la raya con su filo y, con luna, en el suelo, **la
     * mancha de plata** (la luna atraviesa el trapo entero: la ventana tendida en el suelo, blanda, que cruza el ruedo) con
     * la sombra de la rama de la higuera dentro.
     */
    private fun DrawScope.franjaEn(f: Franja, plano: PiezasCirculo.Plano) {
        val d = f.d; val k = f.k; val color = f.color
        val enLaPuerta = plano == PiezasCirculo.Plano.PUERTA
        fun alPlano(q: V3) = q + d * (if (enLaPuerta) -q.x / d.x else -q.y / d.y)
        val caida = f.rendija.map { alPlano(it) }
        val forma = poligono(caida.map { CamCirculo.p(it) })
        val aqui = enLaPuerta == (f.cae == CirculoArcontes.Cae.PARED)
        if (f.plata && !f.grieta && !enLaPuerta && d.y < -0.05f) lunaEnElSuelo(f, listOf(en(0f, 0f), en(1f, 0f), en(1f, 1f), en(0f, 1f)).map { alPlano(it) },
            ramaDeHiguera(-MURO - 0.2f).map { alPlano(it) })
        // La mancha blanda alrededor (la luz del cielo entra ancha) y, dentro, la franja con su filo. Sin luz directa (el
        // cielo azul después de ponerse el sol) la rendija dibuja una raya blanda, ancha y sin filo.
        val ancha = if (f.nitida) 1f else 1.5f
        if (aqui) {
            val (e1, e2) = if (enLaPuerta) V3(0f, 0f, 0.42f) to V3(0f, 0.95f, 0f) else V3(d.x, 0f, d.z).unidad() * 0.8f to V3(-d.z, 0f, d.x).unidad() * 0.38f
            manchaEnPlano(f.dondeCae, e1 * ancha, e2 * ancha, color, ((if (f.nitida) 0.62f else 0.55f) * k).coerceIn(0f, 1f), 0.5f)
        }
        if (f.nitida) {
            // Con luna, la raya de la rendija es solo lo más vivo de la mancha de plata (no un blanco que deslumbra).
            val viva = if (f.plata) 0.36f else if (f.grieta) 0.72f else 0.5f
            // El ocaso en la pared: la raya es ancha y rosada (la rendija más la tela de su orilla, que también deja pasar),
            // pintada encima y no sumada (sumada se quemaba a blanco); dentro, lo más vivo.
            if (!f.plata && !f.grieta && enLaPuerta) {
                val cz = caida.map { it.z }.average().toFloat()
                for ((abre, a) in listOf(0.1f to 0.22f, 0.05f to 0.32f)) {
                    val ancha = poligono(caida.map { q -> CamCirculo.p(q + V3(0f, 0f, if (q.z > cz) abre else -abre)) })
                    drawPath(ancha, lerp(color, Color(0xFFFF8890), 0.4f).copy(alpha = (a * k).coerceIn(0f, 1f)))
                }
            }
            drawPath(forma, color.copy(alpha = (0.2f * k).coerceIn(0f, 1f)), style = Stroke(7f), blendMode = BlendMode.Plus)
            drawPath(forma, color.copy(alpha = (viva * k).coerceIn(0f, 1f)), blendMode = BlendMode.Plus)
        } else {
            drawPath(forma, color.copy(alpha = (0.14f * k).coerceIn(0f, 1f)), style = Stroke(6f), blendMode = BlendMode.Plus)
            drawPath(forma, color.copy(alpha = (0.32f * k).coerceIn(0f, 1f)), blendMode = BlendMode.Plus)
        }
        if (f.grieta) drawPath(forma, ColorArcontes.FIGURA_BORDE.copy(alpha = 0.7f), style = Stroke(1.2f))
    }

    /** La luna por el trapo, en el suelo: la ventana tendida, plata blanda de borde ancho, y dentro la sombra de la rama con sus hojas. */
    private fun DrawScope.lunaEnElSuelo(f: Franja, ventana: List<V3>, rama: List<V3>) {
        val forma = poligono(ventana.map { CamCirculo.p(it) })
        val plata = lerp(f.color, Color(0xFF9CB0F0), 0.5f)
        // El borde, muy ancho y blando (la luna atraviesa la tela: no hay filo); dentro, un velo de plata, no un blanco.
        for ((ancho, alfa) in listOf(22f to 0.04f, 14f to 0.05f, 7f to 0.06f)) drawPath(forma, plata.copy(alpha = (alfa * f.k).coerceIn(0f, 1f)), style = Stroke(ancho, join = androidx.compose.ui.graphics.StrokeJoin.Round), blendMode = BlendMode.Plus)
        drawPath(forma, plata.copy(alpha = (0.26f * f.k).coerceIn(0f, 1f)), blendMode = BlendMode.Plus)
        clipPath(forma) {
            val sombra = Color(0xFF242036).copy(alpha = 0.5f)
            val trazo = rama.map { CamCirculo.p(it) }
            val kk = CamCirculo.k(rama[1])
            drawPath(TrazoArcontes.suave(trazo), sombra, style = Stroke(0.035f * kk, cap = StrokeCap.Round))
            val az = Azar(8282L)
            for (i in 0 until 6) {
                val q = trazo[0] + (trazo[3] - trazo[0]) * ((i + 0.5f) / 6f) + Offset(az.entre(-3f, 3f), az.entre(-3f, 3f))
                hoja(q, 0.08f * kk, az.entre(-0.8f, 0.8f), sombra)
            }
        }
    }

    /** Cuánto de directa es la luz de fuera: el sol bajo, la luna, la grieta; el cielo azul, apenas. */
    private fun directa(v: VistaCirculo): Float = when (CirculoArcontes.fuera(v.m)) {
        CirculoArcontes.Fuera.COBRE -> 1f
        CirculoArcontes.Fuera.PLATA -> 0.6f
        else -> if (CirculoArcontes.grieta(v.m)) 0.8f else 0.25f
    }

    /** El haz en el aire: de la rendija a donde cae, muy tenue, con motas de polvo que brillan. */
    private fun DrawScope.haz(v: VistaCirculo, d: V3, rendija: List<V3>, color: Color, k: Float) {
        val (cae, dondeCae) = CirculoArcontes.franja(v.m)
        val o = CuartoCirculo.RENDIJA_CENTRO
        val a = CamCirculo.p(o); val b = CamCirculo.p(dondeCae)
        val directa = directa(v)
        val ancho = 3f; val dir = b - a; val l = dir.getDistance().coerceAtLeast(1f); val n = Offset(-dir.y / l, dir.x / l)
        val forma = poligono(listOf(a + n * ancho * 0.5f, b + n * ancho * 2.6f, b - n * ancho * 2.6f, a - n * ancho * 0.5f))
        drawPath(forma, Brush.linearGradient(0f to color.copy(alpha = (0.14f * k * directa).coerceIn(0f, 1f)), 1f to color.copy(alpha = (0.02f * k * directa).coerceIn(0f, 1f)), start = a, end = b), blendMode = BlendMode.Plus)
        val az = Azar(9191L)
        repeat(16) {
            val t = az.real(); val q = a + dir * t + n * az.entre(-2f, 2f) * (1f + t)
            drawCircle(color.copy(alpha = (0.45f * k * directa * (1f - 0.6f * t)).coerceIn(0f, 1f)), az.entre(0.3f, 0.6f), q, blendMode = BlendMode.Plus)
        }
        if (cae == CirculoArcontes.Cae.SUELO) mancha(b, 10f, 3f, color, (0.08f * k).coerceIn(0f, 1f))
    }

    // ---------------------------------------------------------------- Lo que se mueve

    /**
     * La parte viva de la ventana: con tormenta, el relámpago que enciende el trapo de golpe y el trapo que se sacude; con
     * lluvia, las gotas que se ven por la rendija.
     */
    fun DrawScope.viva(v: VistaCirculo, reloj: Float) {
        val tormenta = v.m.ficha.clima == io.github.ruddy2003.vestigium.vidas.Clima.TORMENTA
        if (tormenta) {
            val ciclo = (reloj % 7.3f) / 7.3f
            val destello = if (ciclo < 0.035f) 1f - ciclo / 0.035f else if (ciclo in 0.06f..0.08f) 0.6f else 0f
            if (destello > 0f) {
                val forma = TrazoArcontes.suave(bordeDelTrapo(false, abre(v)).map { CamCirculo.p(it) }, cerrar = true, tension = 0.3f)
                drawPath(forma, Color(0xFFE8ECFF).copy(alpha = 0.75f * destello), blendMode = BlendMode.Plus)
                drawRect(Color(0xFF8C96C8).copy(alpha = 0.1f * destello), Offset.Zero, Size(ANCHO, ALTO), blendMode = BlendMode.Plus)
            }
        }
        if (tormenta || v.m.ficha.clima == io.github.ruddy2003.vestigium.vidas.Clima.VIENTO) {
            // La punta suelta del trapo, que se levanta y cae con las rachas.
            val racha = 0.5f + 0.5f * sin(reloj * (if (tormenta) 5.1f else 2.6f)) * sin(reloj * 1.3f + 0.7f)
            val ab = abre(v)
            val a = CamCirculo.p(en(0.24f, 0.2f).let { it + V3(ab, ab * 0.8f, ab * 0.6f) }); val b = CamCirculo.p(en(0.3f, 0.02f).let { it + V3(ab, ab * 1.6f, ab) })
            val punta = b + Offset(-5f * racha, -3.5f * racha)
            val trapo = poligono(listOf(a, punta, b + Offset(2f, 0f)))
            drawPath(trapo, lerp(ColorCirculo.TRAPO, tinte(v), 0.4f).copy(alpha = 0.9f))
        }
        if (v.llueve) clipPath(CamCirculo.forma(huecosAbiertos(false, abre(v))[0])) {
            val x0 = CamCirculo.p(en(0f, 0.5f)).x; val x1 = CamCirculo.p(en(0.28f, 0.5f)).x
            val y0 = CamCirculo.p(en(0f, 1f)).y; val y1 = CamCirculo.p(en(0f, 0f)).y
            for (i in 0 until 9) {
                val t = ((reloj * 2.3f + i * 0.37f) % 1f)
                val x = x0 + (x1 - x0) * ((i * 0.31f) % 1f); val y = y0 + (y1 - y0) * t
                if (abs(x1 - x0) > 0.5f) drawLine(Color(0xFFB4BED8).copy(alpha = 0.55f), Offset(x, y), Offset(x - 0.5f, y + 3.4f), 0.55f)
            }
        }
    }
}
