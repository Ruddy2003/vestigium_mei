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
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CuartoCirculo.MURO
import io.github.ruddy2003.vestigium.ui.escenas.CuartoCirculo.VENTANA_ALTO
import io.github.ruddy2003.vestigium.ui.escenas.CuartoCirculo.VENTANA_DESDE
import io.github.ruddy2003.vestigium.ui.escenas.CuartoCirculo.VENTANA_HASTA
import io.github.ruddy2003.vestigium.ui.escenas.CuartoCirculo.VENTANA_PIE
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.ABAJO
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.DE_LA_VENTANA
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.cara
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

    /** El hueco en el plano [z] (de 0, dentro, a −[MURO], fuera): el derrame lo estrecha hacia fuera. */
    private fun huecoEn(z: Float): FloatArray {
        val k = (-z / MURO).coerceIn(0f, 1f)
        return floatArrayOf(VENTANA_DESDE + 0.12f * k, VENTANA_HASTA - 0.12f * k, VENTANA_PIE + 0.06f * k, VENTANA_ALTO - 0.06f * k)
    }

    /**
     * El borde del trapo: arriba de la clavija a la derecha; abajo, de las piedras; por la izquierda deja la rendija. Con
     * viento o tormenta, el aire empuja la punta suelta y la rendija se [abre] (metros).
     */
    private fun bordeDelTrapo(corto: Boolean, abre: Float = 0f): List<V3> {
        val h = huecoEn(TRAPO_Z); val z = TRAPO_Z
        val pie = if (corto) h[2] + 0.17f else h[2] + 0.005f
        return listOf(V3(h[0] + 0.04f, h[3], z), V3(h[1], h[3], z), V3(h[1], pie, z), V3(h[1] - 0.12f, pie - 0.008f, z), V3(h[1] - 0.26f, pie + 0.012f, z),
            V3(h[1] - 0.4f, pie - 0.004f, z), V3(h[0] + 0.14f + abre, pie + 0.01f + abre * 0.6f, z), V3(h[0] + 0.11f + abre * 1.3f, pie + 0.12f + abre * 0.4f, z),
            V3(h[0] + 0.07f + abre * 0.6f, h[3] - 0.2f, z))
    }

    /** Cuánto abre el aire la rendija: con tormenta, más; con viento, algo; si no, nada. */
    private fun abre(v: VistaCirculo): Float = when (v.m.ficha.clima) {
        io.github.ruddy2003.vestigium.vidas.Clima.TORMENTA -> 0.1f
        io.github.ruddy2003.vestigium.vidas.Clima.VIENTO -> 0.07f
        else -> 0f
    }

    /** La rendija: entre el borde izquierdo del trapo y el derrame (de un dedo arriba a un palmo abajo). Y lo de debajo, si el trapo es corto. */
    private fun huecosAbiertos(corto: Boolean, abre: Float = 0f): List<List<V3>> {
        val h = huecoEn(TRAPO_Z); val z = TRAPO_Z
        val b = bordeDelTrapo(corto, abre)
        val rendija = listOf(V3(h[0], h[3], z), b[0], b[8], b[7], b[6], V3(h[0], b[6].y, z))
        return if (!corto) listOf(rendija) else listOf(rendija, listOf(V3(h[0], h[2], z), V3(h[1], h[2], z), V3(h[1], b[2].y, z), b[6], V3(h[0], b[6].y, z)))
    }

    fun DrawScope.ventana(v: VistaCirculo) {
        val corto = CirculoArcontes.trapoCorto(v.m)
        val (colorFuera, kFuera) = v.colorFuera to v.fuerzaFuera
        // El resplandor frío del trapo en la pared, alrededor del hueco.
        clipPath(CuartoCirculo.formaDe(PiezasCirculo.Plano.VENTANA)) {
            manchaEnPlano(V3(3.22f, 1.55f, 0.002f), V3(0.85f, 0f, 0f), V3(0f, 0.7f, 0f), colorFuera, 0.3f * kFuera, 0.35f)
        }
        dintel(v)
        // Lo de fuera, por la rendija (y por debajo si el trapo es corto): se pinta primero el fondo del hueco.
        val fondo = huecoEn(-MURO)
        drawPath(CamCirculo.forma(listOf(V3(fondo[0] - 0.1f, fondo[2] - 0.1f, -MURO), V3(fondo[1] + 0.1f, fondo[2] - 0.1f, -MURO), V3(fondo[1] + 0.1f, fondo[3] + 0.1f, -MURO), V3(fondo[0] - 0.1f, fondo[3] + 0.1f, -MURO))),
            v.c(V3(3.2f, 1.5f, -MURO), lerp(ColorCirculo.ADOBE, ColorCirculo.HOLLIN, 0.4f), DE_LA_VENTANA))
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
        clipPath(CuartoCirculo.formaDe(PiezasCirculo.Plano.VENTANA)) {
            manchaEnPlano(V3(3.1f, VENTANA_PIE - 0.12f, 0.002f), V3(0.42f, 0f, 0f), V3(0f, 0.2f, 0f), oscuro, 0.35f, 0.5f, suma = false)
            val az = Azar(5252L)
            for (i in 0 until 5) {
                val x = VENTANA_DESDE + 0.08f + 0.14f * i + az.entre(-0.03f, 0.03f); val largo = az.entre(0.2f, 0.55f)
                val a = CamCirculo.p(x, VENTANA_PIE - 0.02f, 0.002f); val b = CamCirculo.p(x + az.entre(-0.02f, 0.02f), VENTANA_PIE - largo, 0.002f)
                drawLine(Brush.verticalGradient(0f to oscuro.copy(alpha = 0.4f), 1f to oscuro.copy(alpha = 0f), startY = a.y, endY = b.y), a, b, 1.4f, StrokeCap.Round)
            }
        }
    }

    /** El dintel de madera encima del hueco, metido en la pared. */
    private fun DrawScope.dintel(v: VistaCirculo) {
        val d = listOf(V3(VENTANA_DESDE - 0.16f, VENTANA_ALTO, 0.004f), V3(VENTANA_HASTA + 0.18f, VENTANA_ALTO, 0.004f), V3(VENTANA_HASTA + 0.18f, VENTANA_ALTO + 0.13f, 0.004f), V3(VENTANA_DESDE - 0.16f, VENTANA_ALTO + 0.12f, 0.004f))
        cara(v, d, ColorCirculo.VIGA, DE_LA_VENTANA)
        drawLine(v.c(V3(3.2f, VENTANA_ALTO + 0.06f, 0f), ColorCirculo.HOLLIN, DE_LA_VENTANA).copy(alpha = 0.5f), CamCirculo.p(VENTANA_DESDE - 0.1f, VENTANA_ALTO + 0.07f, 0.004f), CamCirculo.p(VENTANA_HASTA + 0.1f, VENTANA_ALTO + 0.06f, 0.004f), 0.5f)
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
        drawLine(v.c(V3(3.2f, VENTANA_PIE, 0.03f), ColorCirculo.CAL, V3(0f, -0.3f, 1f)), a, b, 1.6f, StrokeCap.Round)
        drawLine(v.c(V3(3.2f, VENTANA_PIE, 0.03f), ColorCirculo.HOLLIN, V3(0f, -1f, 0.3f)).copy(alpha = 0.6f), a + Offset(0f, 1f), b + Offset(0f, 1f), 0.7f)
    }

    /** El color y la fuerza de lo que entra por la rendija: lo de fuera o, la noche del sello, el blanco violeta de la grieta. */
    fun colorDeLaRendija(v: VistaCirculo): Pair<Color, Float> =
        if (CirculoArcontes.grieta(v.m)) ColorArcontes.FIGURA to 1.1f else lerp(v.colorFuera, Color.White, 0.15f) to v.fuerzaFuera

    // ---------------------------------------------------------------- Lo de fuera

    /** El huerto por la rendija: el cielo de esta hora, la raya del lago, la tapia, la higuera y, si toca, Janucá, la cabaña y la lluvia. */
    private fun DrawScope.deFuera(v: VistaCirculo) {
        val l = v.fuera
        val arriba = CamCirculo.p(3.2f, VENTANA_ALTO + 0.2f, -MURO).y; val abajo = CamCirculo.p(3.2f, VENTANA_PIE - 0.1f, -MURO).y
        val x0 = CamCirculo.p(VENTANA_DESDE - 0.2f, 1.5f, -MURO).x; val x1 = CamCirculo.p(VENTANA_HASTA + 0.2f, 1.5f, -MURO).x
        drawRect(Brush.verticalGradient(0f to l.alto, 0.55f to l.medio, 1f to l.bajo, startY = arriba, endY = abajo), Offset(x0, arriba), Size(x1 - x0, abajo - arriba))
        if (CirculoArcontes.grieta(v.m)) { grietaEnLaRendija(v); return }
        // La luna, si está alta, alumbra el lago: una raya de plata; si no, el lago con el color del cielo bajo.
        val yLago = CamCirculo.p(3.0f, VENTANA_PIE + 0.13f, -MURO).y
        val lago = lerp(lerp(ColorArcontes.LAGO_HONDO, l.bajo, 0.45f), ColorArcontes.LUNA, 0.5f * CirculoArcontes.luna(v.m))
        drawRect(lago, Offset(x0, yLago), Size(x1 - x0, 1.6f))
        val yTapia = CamCirculo.p(3.0f, VENTANA_PIE + 0.08f, -MURO).y
        drawRect(lerp(ColorArcontes.BASALTO, l.bajo, 0.15f), Offset(x0, yTapia), Size(x1 - x0, abajo - yTapia))
        drawLine(lerp(ColorArcontes.ADOBE, v.colorFuera, 0.5f).copy(alpha = 0.6f), Offset(x0, yTapia), Offset(x1, yTapia), 0.5f)
        // Lo que solo se ve por la rendija va dentro de ella (en el lienzo, entre su borde y el del trapo).
        val h = huecoEn(TRAPO_Z)
        val r0 = CamCirculo.p(h[0], 1.5f, TRAPO_Z).x; val r1 = CamCirculo.p(h[0] + 0.12f, 1.5f, TRAPO_Z).x
        val noches = CirculoArcontes.januca(v.m)
        // Las lucecitas de Janucá en las puertas de enfrente, al otro lado del huerto: tantas como noches, las que caben.
        if (noches > 0) for (i in 0 until minOf(noches, 3)) {
            val p = Offset(r0 + 1.2f + (r1 - r0 - 2.4f) * (i + 0.5f) / 3f, yTapia - 1.2f - 0.5f * (i % 2))
            drawCircle(ColorArcontes.HALO.copy(alpha = 0.45f), 2.6f, p, blendMode = BlendMode.Plus)
            drawCircle(ColorArcontes.LLAMA, 0.75f, p)
        }
        if (CirculoArcontes.cabana(v.m)) cabana(v, Offset((r0 + r1) / 2f - 4f, yTapia + 1f))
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

    /** La rama de la higuera que cruza la rendija: oscura contra el cielo, con hojas, higos o pelada según el mes. */
    private fun DrawScope.higuera(v: VistaCirculo) {
        val tono = lerp(Color(0xFF1E2024), v.fuera.medio, 0.12f)
        val rama = listOf(CamCirculo.p(2.7f, 1.42f, -MURO - 0.2f), CamCirculo.p(2.95f, 1.6f, -MURO - 0.2f), CamCirculo.p(3.2f, 1.72f, -MURO - 0.2f), CamCirculo.p(3.5f, 1.82f, -MURO - 0.2f))
        drawPath(TrazoArcontes.suave(rama), tono, style = Stroke(1.3f, cap = StrokeCap.Round))
        val az = Azar(8080L)
        val h = CirculoArcontes.higuera(v.m)
        for (i in 0 until 7) {
            val t = i / 6f; val p = rama[0] + (rama[3] - rama[0]) * t + Offset(az.entre(-2f, 2f), az.entre(-3f, 1f))
            when (h) {
                CirculoArcontes.Higuera.PELADA -> drawLine(tono, p, p + Offset(az.entre(-3f, 3f), az.entre(-4f, -1.5f)), 0.6f, StrokeCap.Round)
                CirculoArcontes.Higuera.BROTES -> drawCircle(lerp(tono, Color(0xFF5E7A3E), 0.35f), 1.1f, p)
                else -> hoja(p, 2.6f + az.entre(0f, 1.2f), az.entre(-0.6f, 0.6f), if (h == CirculoArcontes.Higuera.AMARILLA) lerp(tono, Color(0xFF8A7030), 0.35f) else tono)
            }
            if (h == CirculoArcontes.Higuera.HIGOS && i % 2 == 1) drawCircle(lerp(tono, Color(0xFF5A3A4A), 0.4f), 0.9f, p + Offset(0.5f, 2.2f))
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
        val ancho = 8f; val alto = 5f
        drawRect(lerp(Color(0xFF2A2A1E), v.fuera.medio, 0.1f), pie - Offset(0f, alto), Size(ancho, alto))
        drawCircle(ColorArcontes.HALO.copy(alpha = 0.5f), 3.2f, pie + Offset(ancho / 2f, -alto * 0.45f), blendMode = BlendMode.Plus)
        drawCircle(ColorArcontes.LLAMA, 0.8f, pie + Offset(ancho / 2f, -alto * 0.45f))
        for (i in 0 until 5) drawLine(Color(0xFF3A4A28), pie + Offset(i * 2f - 0.5f, -alto), pie + Offset(i * 2f + 1f, -alto - 1.8f), 0.8f, StrokeCap.Round)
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
    private fun DrawScope.trapo(v: VistaCirculo, corto: Boolean) {
        val borde = bordeDelTrapo(corto, abre(v))
        val forma = TrazoArcontes.suave(borde.map { CamCirculo.p(it) }, cerrar = true, tension = 0.3f)
        val (fuera, k) = v.colorFuera to v.fuerzaFuera
        val centro = V3(3.24f, 1.56f, TRAPO_Z)
        val delante = v.c(centro, ColorCirculo.TRAPO, DE_LA_VENTANA)
        fun detras(cuanto: Float) = Color((delante.red + ColorCirculo.TRAPO.red * fuera.red * cuanto).coerceIn(0f, 1f), (delante.green + ColorCirculo.TRAPO.green * fuera.green * cuanto).coerceIn(0f, 1f),
            (delante.blue + ColorCirculo.TRAPO.blue * fuera.blue * cuanto).coerceIn(0f, 1f))
        val arriba = CamCirculo.p(centro.copy(y = VENTANA_ALTO)).y; val abajo = CamCirculo.p(centro.copy(y = VENTANA_PIE)).y
        // Tela basta encendida por detrás: deja pasar la luz de fuera a medias (no es un papel blanco).
        drawPath(forma, Brush.verticalGradient(0f to detras(0.22f * k), 0.3f to detras(0.37f * k), 0.75f to detras(0.31f * k), 1f to detras(0.15f * k), startY = arriba, endY = abajo))
        clipPath(forma) {
            // Mojado, la tela pesa y oscurece de abajo arriba (el agua sube por el tejido).
            if (v.llueve) drawRect(Brush.verticalGradient(0f to Color(0xFF241C22).copy(alpha = 0.1f), 0.5f to Color(0xFF241C22).copy(alpha = 0.25f), 1f to Color(0xFF241C22).copy(alpha = 0.5f),
                startY = arriba, endY = abajo), Offset(0f, arriba), Size(ANCHO, abajo - arriba))
            sombraDeHiguera(v, k)
            pliegues(k)
            remiendo(k)
        }
        // El dobladillo de arriba, doble (pasa menos luz), la clavija de la punta izquierda y una piedra en la punta de abajo.
        drawPath(TrazoArcontes.suave(listOf(CamCirculo.p(borde[0]), CamCirculo.p((borde[0] + borde[1]) * 0.5f + V3(0f, -0.025f, 0f)), CamCirculo.p(borde[1]))),
            lerp(delante, ColorCirculo.HOLLIN, 0.25f).copy(alpha = 0.75f), style = Stroke(1.5f))
        val clavija = CamCirculo.p(borde[0] + V3(0.01f, -0.01f, 0.02f))
        drawLine(v.c(V3(2.95f, 1.78f, -0.1f), ColorCirculo.VIGA, V3(0.3f, -0.6f, 1f)), clavija, clavija + Offset(2.4f, 1.3f), 1.5f, StrokeCap.Round)
        val s = 3.47f; val p = CamCirculo.p(s, borde[2].y + 0.015f, TRAPO_Z + 0.03f)
        drawOval(v.c(V3(s, borde[2].y + 0.03f, TRAPO_Z + 0.05f), lerp(ColorCirculo.PIEDRA, ColorCirculo.BARRO, 0.3f), V3(0f, -0.4f, 1f)), p - Offset(3.6f, 1.6f), Size(7.2f, 2.6f))
        drawArc(v.c(V3(s, borde[2].y + 0.05f, TRAPO_Z), lerp(ColorCirculo.PIEDRA, ColorCirculo.CAL, 0.3f), ABAJO), 190f, 150f, false, p - Offset(3.4f, 1.5f), Size(6.8f, 2.4f), style = Stroke(0.5f))
        // Un hilo suelto, colgando del borde de abajo.
        val hilo = CamCirculo.p(3.22f, borde[4].y, TRAPO_Z)
        drawLine(lerp(delante, ColorCirculo.TRAPO, 0.3f).copy(alpha = 0.7f), hilo, hilo + Offset(0.6f, 3.2f), 0.4f)
    }

    /** La sombra de la higuera en el trapo: hojas de cinco lóbulos y la rama, borrosas; pelada en invierno, solo ramitas. */
    private fun DrawScope.sombraDeHiguera(v: VistaCirculo, k: Float) {
        if (k < 0.15f) return
        val c = Color(0xFF2E2A3A).copy(alpha = ((0.2f + 0.2f * (if (CirculoArcontes.fuera(v.m) == CirculoArcontes.Fuera.PLATA) 1f else 0f)) * k.coerceAtMost(1f)).coerceIn(0f, 1f))
        val az = Azar(8181L)
        val rama = listOf(V3(3.0f, 1.4f, TRAPO_Z), V3(3.18f, 1.55f, TRAPO_Z), V3(3.4f, 1.62f, TRAPO_Z), V3(3.6f, 1.76f, TRAPO_Z))
        drawPath(TrazoArcontes.suave(rama.map { CamCirculo.p(it) }), c, style = Stroke(1.2f, cap = StrokeCap.Round))
        val h = CirculoArcontes.higuera(v.m)
        for (i in 0 until 4) {
            val w = rama[0] + (rama[3] - rama[0]) * ((i + 0.5f) / 4f) + V3(az.entre(-0.03f, 0.03f), az.entre(-0.07f, 0.08f), 0f)
            val p = CamCirculo.p(w)
            if (h == CirculoArcontes.Higuera.PELADA) drawLine(c, p, p + Offset(az.entre(-3f, 3f), az.entre(-4f, -2f)), 0.7f, StrokeCap.Round)
            else hoja(p, if (h == CirculoArcontes.Higuera.BROTES) 1.5f else 2.7f, az.entre(-0.8f, 0.8f), c)
        }
    }

    /**
     * Los pliegues: la tela cuelga de sus dos puntas de arriba y se vence en medio, así que hace guirnaldas: curvas en «U»
     * de punta a punta, una dentro de otra, cada una más honda (más oscuras, donde hay más tela que atravesar) con su lomo
     * claro encima. **Nunca se cruzan** (de una punta a otra, en aspa, se leería una cruz). Abajo, el vientre.
     */
    private fun DrawScope.pliegues(k: Float) {
        val h = huecoEn(TRAPO_Z)
        val oscuro = Color(0xFF2E2634).copy(alpha = (0.16f + 0.14f * k).coerceIn(0f, 1f))
        val claro = Color.White.copy(alpha = (0.04f + 0.06f * k).coerceIn(0f, 1f))
        val ancho = h[1] - h[0]; val alto = h[3] - h[2]
        for (i in 0 until 3) {
            val dentro = 0.05f + 0.05f * i
            val hondo = alto * (0.22f + 0.17f * i)
            val puntos = (0..4).map { j ->
                val s = j / 4f
                V3(h[0] + dentro + (ancho - 2f * dentro) * s, h[3] - 0.02f - hondo * (1f - (2f * s - 1f) * (2f * s - 1f)), TRAPO_Z)
            }
            val trazo = TrazoArcontes.suave(puntos.map { CamCirculo.p(it) })
            drawPath(trazo, oscuro, style = Stroke(2.2f - 0.4f * i, cap = StrokeCap.Round))
            val lomo = TrazoArcontes.suave(puntos.map { CamCirculo.p(it + V3(0f, 0.025f, 0f)) })
            drawPath(lomo, claro, style = Stroke(0.6f, cap = StrokeCap.Round), blendMode = BlendMode.Plus)
        }
        val vientre = CamCirculo.p((h[0] + h[1]) / 2f + 0.04f, h[2] + 0.06f, TRAPO_Z)
        mancha(vientre, 14f, 3.2f, Color(0xFF2E2634), (0.22f * k).coerceIn(0f, 1f))
    }

    /** El remiendo: un trozo de otra tela, más gruesa (pasa menos luz), con el borde cosido. */
    private fun DrawScope.remiendo(k: Float) {
        val r = listOf(V3(3.3f, 1.42f, TRAPO_Z), V3(3.44f, 1.44f, TRAPO_Z), V3(3.45f, 1.56f, TRAPO_Z), V3(3.31f, 1.55f, TRAPO_Z))
        val forma = CamCirculo.forma(r)
        drawPath(forma, Color(0xFF3A2E30).copy(alpha = (0.18f + 0.14f * k).coerceIn(0f, 1f)))
        drawPath(forma, Color(0xFF2A2026).copy(alpha = 0.35f), style = Stroke(0.45f))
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
        val (color, k) = colorDeLaRendija(v)
        val (cae, dondeCae) = CirculoArcontes.franja(v.m)
        return Franja(CirculoArcontes.direccionFria(v.m), color, k, huecosAbiertos(false)[0].map { it.copy(z = -0.01f) }, CirculoArcontes.grieta(v.m),
            CirculoArcontes.fuera(v.m) == CirculoArcontes.Fuera.PLATA, cae, dondeCae, directa(v) >= 0.6f)
    }

    /** La franja en un [plano] (sin recortar): la mancha blanda donde cae, la raya con su filo y, con luna, la sombra de la rama. */
    private fun DrawScope.franjaEn(f: Franja, plano: PiezasCirculo.Plano) {
        val d = f.d; val k = f.k; val color = f.color
        val enLaPuerta = plano == PiezasCirculo.Plano.PUERTA
        val caida = f.rendija.map { q -> q + d * (if (enLaPuerta) -q.x / d.x else -q.y / d.y) }
        val forma = poligono(caida.map { CamCirculo.p(it) })
        val aqui = enLaPuerta == (f.cae == CirculoArcontes.Cae.PARED)
        // La mancha blanda alrededor (la luz del cielo entra ancha) y, dentro, la franja con su filo. Sin luz directa (el
        // cielo azul después de ponerse el sol) la rendija no dibuja raya: el cielo es ancho y da solo una mancha blanda.
        val ancha = if (f.nitida) 1f else 1.5f
        if (aqui) {
            val (e1, e2) = if (enLaPuerta) V3(0f, 0f, 0.5f) to V3(0f, 0.4f, 0f) else V3(d.x, 0f, d.z).unidad() * 0.7f to V3(-d.z, 0f, d.x).unidad() * 0.32f
            manchaEnPlano(f.dondeCae, e1 * ancha, e2 * ancha, color, ((if (f.nitida) 0.28f else 0.5f) * k).coerceIn(0f, 1f), 0.35f)
        }
        if (f.nitida) {
            drawPath(forma, color.copy(alpha = (0.14f * k).coerceIn(0f, 1f)), style = Stroke(5f), blendMode = BlendMode.Plus)
            drawPath(forma, color.copy(alpha = (0.5f * k).coerceIn(0f, 1f)), blendMode = BlendMode.Plus)
        }
        if (f.grieta) drawPath(forma, ColorArcontes.FIGURA_BORDE.copy(alpha = 0.7f), style = Stroke(1.2f))
        if (f.plata && !f.grieta) clipPath(forma) {
            // La sombra de la rama en la franja: unas rayas oscuras de través.
            val c = CamCirculo.p(PiezasCirculo.centro(caida))
            for (i in -2..2) drawLine(Color(0xFF2A2440).copy(alpha = 0.55f), c + Offset(-8f + 3f * i, 4f * i - 3f), c + Offset(8f + 3f * i, 4f * i + 1f), 1.1f, blendMode = BlendMode.Multiply)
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
            val h = huecoEn(TRAPO_Z)
            val racha = 0.5f + 0.5f * sin(reloj * (if (tormenta) 5.1f else 2.6f)) * sin(reloj * 1.3f + 0.7f)
            val a = CamCirculo.p(h[0] + 0.11f, h[2] + 0.12f, TRAPO_Z); val b = CamCirculo.p(h[0] + 0.14f, h[2] + 0.01f, TRAPO_Z)
            val punta = b + Offset(-3.5f * racha, -2.5f * racha)
            val trapo = poligono(listOf(a, punta, b + Offset(1.5f, 0f)))
            drawPath(trapo, lerp(ColorCirculo.TRAPO, v.colorFuera, 0.4f).copy(alpha = 0.9f))
        }
        if (v.llueve) clipPath(CamCirculo.forma(huecosAbiertos(false, abre(v))[0])) {
            val h = huecoEn(TRAPO_Z)
            val x0 = CamCirculo.p(h[0], 1.5f, TRAPO_Z).x; val x1 = CamCirculo.p(h[0] + 0.14f, 1.5f, TRAPO_Z).x
            val y0 = CamCirculo.p(3f, VENTANA_ALTO, TRAPO_Z).y; val y1 = CamCirculo.p(3f, VENTANA_PIE, TRAPO_Z).y
            for (i in 0 until 7) {
                val t = ((reloj * 2.3f + i * 0.37f) % 1f)
                val x = x0 + (x1 - x0) * ((i * 0.31f) % 1f); val y = y0 + (y1 - y0) * t
                if (abs(x1 - x0) > 0.5f) drawLine(Color(0xFFB4BED8).copy(alpha = 0.55f), Offset(x, y), Offset(x - 0.4f, y + 2.6f), 0.45f)
            }
        }
    }
}
