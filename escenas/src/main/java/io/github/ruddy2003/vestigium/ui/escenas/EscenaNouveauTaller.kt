package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.ACERA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.FACHADA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_ARRIBA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_FRENTE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_TALLER
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.trazo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.sin

/**
 * La casa del taller de monsieur Ferrand, a la izquierda, cerca y en tres cuartos: **el primer plano grande, oscuro y
 * cálido**. El bajo, de piedra almohadillada con su zócalo: **la puerta** remetida con su umbral de piedra (un escalón) y,
 * después, **el escaparate** de madera pintada de verde que sale un palmo de la fachada, con su rótulo de letras de oro
 * que no se leen, su vidrio (el reflejo del cielo, el taller por dentro con la lámpara de trabajo y **el cartel a medio
 * secar colgado de su cuerda**) y su alféizar; más allá, el portal de los coches. Encima, el balcón corrido de hierro del
 * primer piso y las ventanas de los pisos altos, cortados por el borde del cuadro.
 *
 * Los apoyos para la fase 2 ([UMBRAL], [ALFEIZAR], [JAMBA], [ABRIGO]) están en el lienzo.
 */
internal object TallerNouveau {
    private val C = ColorNouveau
    private const val X = FACHADA

    // La puerta, remetida 0,3 m, con su montante de vidrio y el umbral que sale a la acera.
    private const val PUERTA_Z0 = 4.6f
    private const val PUERTA_Z1 = 6.0f
    private const val PUERTA_X = -2.2f
    private const val PUERTA_ALTO = 3.25f
    private const val UMBRAL_Y = 0.3f
    private const val UMBRAL_X = -1.62f

    // El escaparate: sale 0,35 m de la fachada.
    private const val ESC_Z0 = 6.7f
    private const val ESC_Z1 = 12.2f
    private const val ESC_X = -1.55f
    private const val VID_Z0 = 7.05f
    private const val VID_Z1 = 11.85f
    private const val ALFEIZAR_Y = 0.8f
    private const val VIDRIO_ALTO = 3.0f
    private const val ROTULO_Y0 = 3.3f
    private const val ROTULO_Y1 = 4.1f

    // El balcón corrido del primer piso.
    private const val BALCON_Y = 4.9f
    private const val BALCON_X = -1.3f
    private const val BALCON_Z0 = 3.5f
    private const val BALCON_Z1 = 12.5f
    private const val BARANDA_Y = 5.9f

    /** Lo alto del bajo (la imposta); dónde acaba la casa, calle abajo (de ahí siguen las de [FondoNouveau.acera]). */
    private const val PISO = 4.4f
    private const val FIN = 24f

    /** El umbral de piedra de la puerta: el sitio del objeto chico. */
    val UMBRAL: Offset = p(-1.9f, UMBRAL_Y, 5.3f)
    /** El alféizar del escaparate: el otro sitio del objeto chico. */
    val ALFEIZAR: Offset = p(ESC_X + 0.04f, ALFEIZAR_Y + 0.05f, 8.2f)
    /** El pie del machón entre la puerta y el escaparate, en la acera: donde se apoya el objeto grande. */
    val JAMBA: Offset = p(-1.85f, ACERA, 6.35f)
    /** El hueco de la puerta, a cubierto. */
    val ABRIGO: Offset = p(-2.05f, UMBRAL_Y, 5.5f)

    fun DrawScope.taller(v: MiradaNouveau) {
        fachada(v)
        ventanas(v)
        portal(v)
        puerta(v)
        escaparate(v)
        balcon(v)
    }

    /** La piedra de la casa del taller: la de París, más tibia y más honda que la del fondo (es el primer plano). */
    private fun piedra(): Color = lerp(lerp(C.PIEDRA, C.PIEDRA_CALIDA, 0.7f), C.TRONCO, 0.22f)

    // ---------------------------------------------------------------- La fachada

    /** La piedra de la fachada, de cerca (más honda y cálida) a lejos; el bajo almohadillado, la imposta y el zócalo. */
    private fun DrawScope.fachada(v: MiradaNouveau) {
        val pd = piedra()
        val cerca = lerp(v.cara(pd, N_TALLER, 0.03f), v.l.tono(C.INTERIOR), 0.3f)
        val lejos = v.cara(pd, N_TALLER, CamaraNouveau.lejos(X, FIN))
        val forma = trazo(V3(X, 0f, 3.8f), V3(X, 0f, FIN), V3(X, 20f, FIN), V3(X, 20f, 3.8f))
        drawPath(forma, Brush.horizontalGradient(0f to cerca, 0.55f to lerp(cerca, lejos, 0.6f), 1f to lejos, startX = 0f, endX = p(X, 0f, FIN).x))
        // Lo alto del cuadro, un poco más claro: la piedra recibe el cielo.
        clipPath(forma) {
            drawRect(Brush.verticalGradient(0f to v.l.tono(lerp(pd, Color.White, 0.2f)).nv(0.06f * v.dia), 1f to Color.Transparent, startY = 0f, endY = 70f), Offset.Zero, Size(130f, 70f))
        }
        // Las juntas del almohadillado del bajo.
        val junta = lerp(cerca, C.NOCHE, 0.35f).nv(0.45f)
        var y = 0.55f
        while (y < PISO) { drawLine(junta, p(X, y, 3.8f), p(X, y, FIN), 0.7f); y += 0.55f }
        // La imposta sobre el bajo: una faja que sale, con el filo de abajo en sombra.
        val faja = trazo(V3(X, PISO, 3.8f), V3(X, PISO, FIN), V3(X, PISO + 0.25f, FIN), V3(X, PISO + 0.25f, 3.8f))
        drawPath(faja, v.cara(lerp(pd, Color.White, 0.12f), N_TALLER, 0.1f))
        drawLine(lerp(cerca, C.NOCHE, 0.45f).nv(0.7f), p(X, PISO, 3.8f), p(X, PISO, FIN), 1.1f)
        // El zócalo: la piedra más oscura de abajo, con su filo.
        val zocalo = trazo(V3(X, 0f, 3.8f), V3(X, 0f, FIN), V3(X, 0.45f, FIN), V3(X, 0.45f, 3.8f))
        drawPath(zocalo, lerp(v.cara(lerp(pd, C.TABLA_VIEJA, 0.4f), N_TALLER), C.NOCHE, 0.12f))
        drawLine(v.cara(lerp(pd, Color.White, 0.15f), N_ARRIBA, 0.1f).nv(0.7f), p(X, 0.45f, 3.8f), p(X, 0.45f, FIN), 0.8f)
        // El pie de la fachada, sucio de la calle.
        drawPath(zocalo, Brush.verticalGradient(0f to Color.Transparent, 1f to v.l.tono(C.BARRO).nv(0.35f), startY = p(X, 0.45f, 12f).y, endY = p(X, 0f, 6f).y))
    }

    /** Un hueco de ventana en la fachada: su mocheta del fondo (de cara a quien mira), el vidrio, el parteluz y el alféizar. */
    private fun DrawScope.ventana(v: MiradaNouveau, z0: Float, z1: Float, y0: Float, y1: Float, luz: Float) {
        val lejos = CamaraNouveau.lejos(X, z1)
        val hueco = trazo(V3(X, y0, z0), V3(X, y0, z1), V3(X, y1, z1), V3(X, y1, z0))
        drawPath(hueco, v.cara(piedra(), N_FRENTE, lejos))
        clipPath(hueco) {
            val d = X - 0.28f
            val cielo = lerp(lerp(v.l.medio, v.l.alto, 0.5f), v.l.tono(C.INTERIOR, lejos), 0.55f + 0.3f * v.noche)
            val vidrio = if (luz > 0.01f) lerp(cielo, C.LAMPARA, 0.75f * luz) else cielo
            drawPath(trazo(V3(d, y0, z0), V3(d, y0, z1), V3(d, y1, z1), V3(d, y1, z0)), vidrio)
            val marco = lerp(v.cara(piedra(), N_TALLER, lejos), C.NOCHE, 0.25f)
            drawLine(marco, p(d, y0, (z0 + z1) / 2f), p(d, y1, (z0 + z1) / 2f), 0.08f * CamaraNouveau.k(X, z0))
            drawLine(marco, p(d, y0 + (y1 - y0) * 0.62f, z0), p(d, y0 + (y1 - y0) * 0.62f, z1), 0.06f * CamaraNouveau.k(X, z0))
            // El dintel, visto desde abajo: su sombra arriba del hueco.
            drawPath(trazo(V3(X, y1, z0), V3(X, y1, z1), V3(d, y1, z1), V3(d, y1, z0)), lerp(v.cara(piedra(), N_FRENTE, lejos), C.NOCHE, 0.4f))
        }
        drawLine(v.cara(lerp(piedra(), Color.White, 0.2f), N_TALLER, lejos), p(X + 0.05f, y0, z0 - 0.12f), p(X + 0.05f, y0, z1 + 0.12f), 1.1f)
    }

    /**
     * Las ventanas de los pisos altos, las que deja ver el borde del cuadro (detrás del balcón, las del primero; luego,
     * las del segundo y el tercero, más lejos). De noche, una encendida.
     */
    private fun DrawScope.ventanas(v: MiradaNouveau) {
        val columnas = listOf(5.3f, 8.2f, 11.1f, 14.6f, 17.8f, 21.0f)
        val pisos = listOf(5.15f to 7.6f, 8.4f to 10.6f, 11.6f to 13.6f)
        for ((i, z) in columnas.withIndex()) for ((j, y) in pisos.withIndex()) {
            val alto = CamaraNouveau.OJO + 140f * (CamaraNouveau.hondo(X, z + 1.2f)) / CamaraNouveau.F
            if (y.first > alto) continue
            val luz = if (i == 4 && j == 1) v.gas * 0.9f else if (i == 2 && j == 0) v.gas * 0.5f else 0f
            ventana(v, z, z + 1.2f, y.first, y.second, luz)
        }
    }

    /** El portal de los coches, calle abajo: el arco y las dos hojas de madera oscura, remetidas; y la ventana de la portería. */
    private fun DrawScope.portal(v: MiradaNouveau) {
        val z0 = 14.0f; val z1 = 17.0f; val alto = 3.6f; val arco = 4.1f; val d = X - 0.35f
        val lejos = CamaraNouveau.lejos(X, z1)
        fun borde(x: Float): List<Offset> = buildList {
            add(p(x, ACERA, z0)); add(p(x, ACERA, z1))
            for (i in 0..10) { val t = i / 10f; add(p(x, alto + (arco - alto) * sin(t * Math.PI.toFloat()), z1 + (z0 - z1) * t)) }
        }
        val hueco = poligono(borde(X))
        drawPath(hueco, v.cara(piedra(), N_FRENTE, lejos))
        clipPath(hueco) {
            val madera = lerp(C.HIERRO_OSC, C.TRONCO, 0.45f)
            drawPath(poligono(borde(d)), v.cara(madera, N_TALLER, lejos))
            val filo = lerp(v.cara(madera, N_TALLER, lejos), Color.White, 0.12f)
            val zm = (z0 + z1) / 2f
            drawLine(lerp(filo, C.NOCHE, 0.5f), p(d, ACERA, zm), p(d, arco, zm), 0.9f)
            for (zz in listOf(z0 + 0.35f, zm - 0.35f, zm + 0.35f, z1 - 0.35f)) drawLine(filo.nv(0.5f), p(d, 0.6f, zz), p(d, 3.0f, zz), 0.6f)
            for (yy in listOf(0.6f, 1.9f, 3.0f)) drawLine(filo.nv(0.5f), p(d, yy, z0 + 0.35f), p(d, yy, z1 - 0.35f), 0.6f)
        }
        // La clave del arco.
        val k = p(X, arco + 0.1f, (z0 + z1) / 2f)
        drawCircle(v.cara(lerp(piedra(), Color.White, 0.15f), N_TALLER, lejos), 0.18f * CamaraNouveau.k(X, z0), k)
        // La ventanita de la portería.
        ventana(v, 19.2f, 20.4f, 1.3f, 3.3f, 0f)
    }

    // ---------------------------------------------------------------- La puerta

    /** La puerta remetida: la mocheta del fondo, la hoja verde con su vidrio, el montante y el umbral de piedra. */
    private fun DrawScope.puerta(v: MiradaNouveau) {
        val hueco = trazo(V3(X, UMBRAL_Y, PUERTA_Z0), V3(X, UMBRAL_Y, PUERTA_Z1), V3(X, PUERTA_ALTO, PUERTA_Z1), V3(X, PUERTA_ALTO, PUERTA_Z0))
        drawPath(hueco, v.cara(piedra(), N_FRENTE))
        clipPath(hueco) {
            val d = PUERTA_X
            val hoja = trazo(V3(d, UMBRAL_Y, PUERTA_Z0), V3(d, UMBRAL_Y, PUERTA_Z1), V3(d, 2.75f, PUERTA_Z1), V3(d, 2.75f, PUERTA_Z0))
            val verde = v.cara(C.HIERRO, N_TALLER)
            drawPath(hoja, lerp(verde, C.NOCHE, 0.12f))
            // El vidrio de la hoja y el del montante: el cielo y lo oscuro de dentro.
            vidrioChico(v, d, 1.35f, 2.55f, PUERTA_Z0 + 0.18f, PUERTA_Z1 - 0.18f)
            vidrioChico(v, d, 2.85f, PUERTA_ALTO, PUERTA_Z0, PUERTA_Z1)
            drawLine(lerp(verde, Color.White, 0.15f).nv(0.6f), p(d, 0.85f, PUERTA_Z0 + 0.15f), p(d, 0.85f, PUERTA_Z1 - 0.15f), 0.8f)
            drawLine(lerp(verde, C.NOCHE, 0.4f), p(d, 2.75f, PUERTA_Z0), p(d, 2.85f, PUERTA_Z1), 1.4f)
            // El dintel por debajo.
            drawPath(trazo(V3(X, PUERTA_ALTO, PUERTA_Z0), V3(X, PUERTA_ALTO, PUERTA_Z1), V3(d, PUERTA_ALTO, PUERTA_Z1), V3(d, PUERTA_ALTO, PUERTA_Z0)), lerp(v.cara(piedra(), N_FRENTE), C.NOCHE, 0.4f))
        }
        // El umbral: la piedra gastada, que sale a la acera.
        val gastada = lerp(C.LOSA, Color.White, 0.12f)
        drawPath(trazo(V3(UMBRAL_X, ACERA, PUERTA_Z0), V3(UMBRAL_X, ACERA, PUERTA_Z1), V3(UMBRAL_X, UMBRAL_Y, PUERTA_Z1), V3(UMBRAL_X, UMBRAL_Y, PUERTA_Z0)), v.cara(gastada, N_TALLER))
        drawPath(trazo(V3(PUERTA_X, UMBRAL_Y, PUERTA_Z0), V3(UMBRAL_X, UMBRAL_Y, PUERTA_Z0), V3(UMBRAL_X, UMBRAL_Y, PUERTA_Z1), V3(PUERTA_X, UMBRAL_Y, PUERTA_Z1)), v.cara(gastada, N_ARRIBA))
        drawLine(v.cara(lerp(gastada, Color.White, 0.3f), N_ARRIBA), p(UMBRAL_X, UMBRAL_Y, PUERTA_Z0), p(UMBRAL_X, UMBRAL_Y, PUERTA_Z1), 0.9f)
        if (v.nieve > 0.5f) drawPath(trazo(V3(PUERTA_X + 0.3f, UMBRAL_Y, PUERTA_Z0), V3(UMBRAL_X, UMBRAL_Y, PUERTA_Z0), V3(UMBRAL_X, UMBRAL_Y, PUERTA_Z1), V3(PUERTA_X + 0.3f, UMBRAL_Y, PUERTA_Z1)), v.l.tono(C.NIEVE).nv(0.85f))
    }

    /** Un vidrio pequeño en el plano x = [d]: el cielo arriba, lo oscuro de dentro abajo; de noche, oscuro. */
    private fun DrawScope.vidrioChico(v: MiradaNouveau, d: Float, y0: Float, y1: Float, z0: Float, z1: Float) {
        val forma = trazo(V3(d, y0, z0), V3(d, y0, z1), V3(d, y1, z1), V3(d, y1, z0))
        val dentro = lerp(v.l.tono(C.INTERIOR), C.LAMPARA, 0.25f * HorasNouveau.lampara(v.m))
        drawPath(forma, Brush.verticalGradient(0f to lerp(dentro, v.l.medio, 0.45f * v.dia), 1f to dentro, startY = p(d, y1, z0).y, endY = p(d, y0, z0).y))
    }

    // ---------------------------------------------------------------- El escaparate

    /**
     * El escaparate, de madera pintada del verde de las fundiciones: el costado que mira a quien mira, el frente con su
     * zócalo de tablero, los dos pilares, el vidrio, el rótulo de letras de oro y la cornisa.
     */
    private fun DrawScope.escaparate(v: MiradaNouveau) {
        val madera = C.HIERRO
        val lado = v.cara(madera, N_FRENTE)
        val frenteCerca = v.cara(madera, N_TALLER, 0.04f); val frenteLejos = v.cara(madera, N_TALLER, CamaraNouveau.lejos(ESC_X, ESC_Z1))
        val xs = p(ESC_X, 0f, ESC_Z0).x; val xe = p(ESC_X, 0f, ESC_Z1).x
        fun aLoLargo(a: Color, b: Color) = Brush.horizontalGradient(0f to a, 1f to b, startX = xs, endX = xe)
        // El costado de cerca y el frente.
        drawPath(trazo(V3(X, ACERA, ESC_Z0), V3(ESC_X, ACERA, ESC_Z0), V3(ESC_X, ROTULO_Y1, ESC_Z0), V3(X, ROTULO_Y1, ESC_Z0)), lado)
        drawPath(trazo(V3(ESC_X, ACERA, ESC_Z0), V3(ESC_X, ACERA, ESC_Z1), V3(ESC_X, ROTULO_Y1, ESC_Z1), V3(ESC_X, ROTULO_Y1, ESC_Z0)), aLoLargo(frenteCerca, frenteLejos))
        // El tablero de abajo, con su moldura.
        val moldura = lerp(frenteCerca, Color.White, 0.14f).nv(0.7f)
        drawPath(trazo(V3(ESC_X, 0.3f, VID_Z0), V3(ESC_X, 0.3f, VID_Z1), V3(ESC_X, 0.62f, VID_Z1), V3(ESC_X, 0.62f, VID_Z0)), moldura, style = Stroke(0.7f))
        vidrio(v)
        // El alféizar: un listón que sale, con su filo de luz.
        drawPath(trazo(V3(ESC_X + 0.08f, ALFEIZAR_Y - 0.06f, ESC_Z0 + 0.25f), V3(ESC_X + 0.08f, ALFEIZAR_Y - 0.06f, ESC_Z1 - 0.25f), V3(ESC_X + 0.08f, ALFEIZAR_Y, ESC_Z1 - 0.25f), V3(ESC_X + 0.08f, ALFEIZAR_Y, ESC_Z0 + 0.25f)), lerp(frenteCerca, Color.White, 0.1f))
        drawLine(v.cara(lerp(madera, Color.White, 0.4f), N_ARRIBA).nv(0.8f), p(ESC_X + 0.08f, ALFEIZAR_Y, ESC_Z0 + 0.25f), p(ESC_X + 0.08f, ALFEIZAR_Y, ESC_Z1 - 0.25f), 0.8f)
        if (v.nieve > 0.5f) drawLine(v.l.tono(C.NIEVE), p(ESC_X + 0.08f, ALFEIZAR_Y + 0.04f, ESC_Z0 + 0.25f), p(ESC_X + 0.08f, ALFEIZAR_Y + 0.04f, ESC_Z1 - 0.25f), 1.4f, StrokeCap.Round)
        // El rótulo: más oscuro, con las letras de oro (un ritmo que no se lee).
        val rotulo = trazo(V3(ESC_X, ROTULO_Y0, ESC_Z0), V3(ESC_X, ROTULO_Y0, ESC_Z1), V3(ESC_X, ROTULO_Y1, ESC_Z1), V3(ESC_X, ROTULO_Y1, ESC_Z0))
        drawPath(rotulo, aLoLargo(lerp(frenteCerca, C.HIERRO_OSC, 0.55f), lerp(frenteLejos, C.HIERRO_OSC, 0.45f)))
        drawPath(trazo(V3(X, ROTULO_Y0, ESC_Z0), V3(ESC_X, ROTULO_Y0, ESC_Z0), V3(ESC_X, ROTULO_Y1, ESC_Z0), V3(X, ROTULO_Y1, ESC_Z0)), lerp(lado, C.HIERRO_OSC, 0.45f))
        letras(v)
        // La cornisa: sale un poco más; su panza, en sombra; su canto, claro.
        val cx = ESC_X + 0.12f
        drawPath(trazo(V3(X, ROTULO_Y1, ESC_Z0 - 0.1f), V3(cx, ROTULO_Y1, ESC_Z0 - 0.1f), V3(cx, ROTULO_Y1, ESC_Z1 + 0.1f), V3(X, ROTULO_Y1, ESC_Z1 + 0.1f)), lerp(lado, C.NOCHE, 0.35f))
        drawPath(trazo(V3(cx, ROTULO_Y1, ESC_Z0 - 0.1f), V3(cx, ROTULO_Y1, ESC_Z1 + 0.1f), V3(cx, ROTULO_Y1 + 0.18f, ESC_Z1 + 0.1f), V3(cx, ROTULO_Y1 + 0.18f, ESC_Z0 - 0.1f)), v.cara(lerp(madera, Color.White, 0.25f), N_TALLER, 0.05f))
        drawPath(trazo(V3(X, ROTULO_Y1, ESC_Z0 - 0.1f), V3(cx, ROTULO_Y1, ESC_Z0 - 0.1f), V3(cx, ROTULO_Y1 + 0.18f, ESC_Z0 - 0.1f), V3(X, ROTULO_Y1 + 0.18f, ESC_Z0 - 0.1f)), v.cara(lerp(madera, Color.White, 0.2f), N_FRENTE))
        // Los pilares del escaparate: dos fajas verticales con su filo.
        for (z in listOf(ESC_Z0 + 0.17f, ESC_Z1 - 0.17f)) drawLine(lerp(frenteCerca, Color.White, 0.12f).nv(0.7f), p(ESC_X + 0.01f, ACERA + 0.1f, z), p(ESC_X + 0.01f, ROTULO_Y0 - 0.05f, z), 0.7f)
        // El canto del costado, de luz.
        drawLine(lerp(lado, Color.White, 0.18f), p(ESC_X, ACERA, ESC_Z0), p(ESC_X, ROTULO_Y1, ESC_Z0), 0.8f)
    }

    /** Las letras de oro del rótulo: trazos verticales de alturas desiguales, en tres palabras, que no se leen. */
    private fun DrawScope.letras(v: MiradaNouveau) {
        val oro = lerp(v.cara(C.ORO, N_TALLER, 0.05f, 0.4f * v.gas), C.ORO, 0.25f)
        val k = CamaraNouveau.k(ESC_X, 9f)
        val alturas = floatArrayOf(1f, 0.7f, 0.7f, 1f, 0.7f, 0f, 1f, 0.7f, 0.85f, 0.7f, 0.7f, 1f, 0.7f, 0f, 0.7f, 1f, 0.7f, 0.7f, 0.85f, 0.7f)
        val z0 = VID_Z0 + 0.45f; val z1 = VID_Z1 - 0.45f
        for ((i, a) in alturas.withIndex()) {
            if (a <= 0f) continue
            val z = z0 + (z1 - z0) * i / (alturas.size - 1)
            val y0 = ROTULO_Y0 + 0.24f; val y1 = y0 + 0.34f * a
            drawLine(oro.nv(0.85f), p(ESC_X + 0.02f, y0, z), p(ESC_X + 0.02f, y1, z), (0.05f * k).coerceAtLeast(0.6f), StrokeCap.Round)
        }
        drawLine(oro.nv(0.5f), p(ESC_X + 0.02f, ROTULO_Y0 + 0.12f, VID_Z0), p(ESC_X + 0.02f, ROTULO_Y0 + 0.12f, VID_Z1), 0.5f)
        drawLine(oro.nv(0.5f), p(ESC_X + 0.02f, ROTULO_Y1 - 0.1f, VID_Z0), p(ESC_X + 0.02f, ROTULO_Y1 - 0.1f, VID_Z1), 0.5f)
    }

    /**
     * El vidrio del escaparate: el taller por dentro (oscuro y tibio; con la lámpara de trabajo de 7:30 a 19:00, ámbar; de
     * noche, a oscuras), la prensa como una mancha, **el cartel a medio secar colgado de su cuerda** y, encima, el reflejo:
     * el cielo arriba (mucho, porque se ve muy de lado), la luz rasante de la mañana y, de noche, los faroles.
     */
    private fun DrawScope.vidrio(v: MiradaNouveau) {
        val l = v.l; val lam = HorasNouveau.lampara(v.m)
        val forma = trazo(V3(ESC_X, ALFEIZAR_Y, VID_Z0), V3(ESC_X, ALFEIZAR_Y, VID_Z1), V3(ESC_X, VIDRIO_ALTO, VID_Z1), V3(ESC_X, VIDRIO_ALTO, VID_Z0))
        val dentro = lerp(lerp(l.tono(C.INTERIOR), C.NOCHE, 0.35f * v.noche), lerp(C.INTERIOR, C.LAMPARA, 0.5f), 0.45f * lam)
        drawPath(forma, dentro)
        val yA = p(ESC_X, VIDRIO_ALTO, VID_Z0).y; val yB = p(ESC_X, ALFEIZAR_Y, VID_Z0).y
        clipPath(forma) {
            if (lam > 0.02f) mancha(p(-4.6f, 2.3f, 10f), 16f, 30f, C.LAMPARA, 0.8f * lam)
            // La prensa y la mesa, al fondo: manchas oscuras.
            val sombra = lerp(dentro, C.NOCHE, 0.4f)
            drawPath(trazo(V3(-3.4f, 0f, 8.0f), V3(-3.4f, 0f, 9.6f), V3(-3.4f, 1.55f, 9.6f), V3(-3.4f, 1.55f, 8.0f)), sombra)
            drawPath(trazo(V3(-3.0f, 0.9f, 10.6f), V3(-3.0f, 0.9f, 12.5f), V3(-3.0f, 1.0f, 12.5f), V3(-3.0f, 1.0f, 10.6f)), lerp(sombra, C.LAMPARA, 0.3f * lam))
            cartelQueSeSeca(v, lam)
            // El reflejo: el cielo arriba, la calle abajo; una faja más clara en diagonal.
            val cielo = lerp(l.medio, l.bajo, 0.4f)
            drawRect(Brush.verticalGradient(0f to cielo.nv(0.55f * v.dia + 0.1f), 0.55f to cielo.nv(0.18f * v.dia), 1f to lerp(l.bajo, C.MOJADO, 0.5f).nv(0.25f), startY = yA, endY = yB), Offset(0f, yA - 30f), Size(140f, yB - yA + 60f))
            val faja = trazo(V3(ESC_X, VIDRIO_ALTO, 7.7f), V3(ESC_X, VIDRIO_ALTO, 8.6f), V3(ESC_X, ALFEIZAR_Y, 10.9f), V3(ESC_X, ALFEIZAR_Y, 10.0f))
            drawPath(faja, lerp(l.bajo, Color.White, 0.3f).nv(0.22f * v.dia))
            if (v.manana > 0.02f) drawPath(faja, lerp(l.solColor, Color.White, 0.3f).nv(0.5f * v.manana))
            // De noche: los faroles de enfrente en el vidrio.
            if (v.gas > 0.02f) for (z in listOf(9.2f, 11.1f)) {
                drawLine(C.GAS.nv(0.55f * v.gas), p(ESC_X, 1.7f, z), p(ESC_X, 2.6f, z), 1.1f, StrokeCap.Round)
                mancha(p(ESC_X, 2.3f, z), 3f, 5f, C.GAS, 0.3f * v.gas)
            }
        }
        // El marco del vidrio y el travesaño de arriba.
        val marco = lerp(v.cara(C.HIERRO, N_TALLER), C.NOCHE, 0.3f)
        drawPath(forma, marco, style = Stroke(1f))
        drawLine(marco, p(ESC_X, 2.55f, VID_Z0), p(ESC_X, 2.55f, VID_Z1), 1f)
    }

    /**
     * El cartel recién tirado, colgado de su cuerda con dos pinzas, de cara a quien mira (de través al vidrio): papel
     * crema con su tinta de fondo, una flor de iris y una faja de oro. Le da la luz de la ventana de día y la lámpara.
     */
    private fun DrawScope.cartelQueSeSeca(v: MiradaNouveau, lam: Float) {
        val z = 10.35f; val x0 = -1.72f; val x1 = -2.7f; val y0 = 1.25f; val y1 = 2.75f
        fun tinta(c: Color): Color {
            val dia = lerp(v.caraEnSombra(c, N_FRENTE), v.l.tono(c), 0.45f * v.dia)
            val tibio = lerp(dia, Color((c.red * 1.1f).coerceAtMost(1f), c.green, (c.blue * 0.8f), 1f), 0.5f * lam)
            return lerp(tibio, C.NOCHE, 0.55f * v.noche * (1f - lam))
        }
        fun caja(fx0: Float, fx1: Float, fy0: Float, fy1: Float, c: Color) {
            val a = x0 + (x1 - x0) * fx0; val b = x0 + (x1 - x0) * fx1; val c0 = y0 + (y1 - y0) * fy0; val c1 = y0 + (y1 - y0) * fy1
            drawPath(trazo(V3(a, c0, z), V3(b, c0, z), V3(b, c1, z), V3(a, c1, z)), tinta(c))
        }
        // La cuerda, de lado a lado.
        drawLine(lerp(v.l.tono(C.PAPEL), C.NOCHE, 0.5f).nv(0.6f), p(-1.6f, y1 + 0.08f, z), p(-3.4f, y1 + 0.12f, z), 0.5f)
        caja(0f, 1f, 0f, 1f, C.PAPEL)
        caja(0.08f, 0.92f, 0.06f, 0.94f, C.MALVA)
        caja(0.08f, 0.92f, 0.7f, 0.86f, C.ORO)
        val q = p(x0 + (x1 - x0) * 0.5f, y0 + (y1 - y0) * 0.38f, z); val k = CamaraNouveau.k(-2.2f, z)
        drawOval(tinta(C.IRIS), Offset(q.x - 0.22f * k, q.y - 0.3f * k), Size(0.44f * k, 0.5f * k))
        caja(0.47f, 0.53f, 0.06f, 0.3f, C.SALVIA_OSC)
        // Las pinzas.
        for (f in listOf(0.15f, 0.85f)) { val pz = p(x0 + (x1 - x0) * f, y1 + 0.02f, z); drawLine(tinta(C.TABLA), pz, Offset(pz.x, pz.y - 0.18f * k), 0.9f) }
    }

    // ---------------------------------------------------------------- El balcón

    /**
     * El balcón corrido del primer piso, visto desde abajo: la panza de la losa (en sombra), su canto, las ménsulas y la
     * barandilla de hierro con sus tallos que se curvan, por la que se ve la fachada.
     */
    private fun DrawScope.balcon(v: MiradaNouveau) {
        val pd = piedra()
        val panza = lerp(v.cara(pd, N_FRENTE), C.NOCHE, 0.3f)
        drawPath(trazo(V3(X, BALCON_Y, BALCON_Z0), V3(BALCON_X, BALCON_Y, BALCON_Z0), V3(BALCON_X, BALCON_Y, BALCON_Z1), V3(X, BALCON_Y, BALCON_Z1)), panza)
        // Las ménsulas que la sostienen.
        for (z in listOf(5.4f, 8.25f, 11.15f)) {
            drawPath(trazo(V3(X, BALCON_Y, z - 0.15f), V3(BALCON_X + 0.12f, BALCON_Y, z - 0.15f), V3(X, BALCON_Y - 0.7f, z - 0.15f)), lerp(v.cara(pd, N_FRENTE), C.NOCHE, 0.15f))
            drawPath(trazo(V3(X, BALCON_Y, z), V3(BALCON_X + 0.12f, BALCON_Y, z), V3(X, BALCON_Y - 0.7f, z)), lerp(panza, C.NOCHE, 0.2f))
        }
        // El canto de la losa.
        val canto = trazo(V3(BALCON_X, BALCON_Y, BALCON_Z0), V3(BALCON_X, BALCON_Y, BALCON_Z1), V3(BALCON_X, BALCON_Y + 0.17f, BALCON_Z1), V3(BALCON_X, BALCON_Y + 0.17f, BALCON_Z0))
        drawPath(canto, v.cara(lerp(pd, Color.White, 0.1f), N_TALLER, 0.08f))
        // La barandilla: los barrotes, el pasamanos y los tallos que se curvan entre ellos.
        val hierro = v.cara(C.HIERRO_OSC, N_TALLER, 0.05f)
        val xb = BALCON_X - 0.05f; val y0 = BALCON_Y + 0.17f
        var z = BALCON_Z0
        while (z <= BALCON_Z1) { drawLine(hierro.nv(0.75f), p(xb, y0, z), p(xb, BARANDA_Y, z), 0.6f); z += 0.32f }
        val k = CamaraNouveau.k(BALCON_X, 9f)
        z = BALCON_Z0 + 0.4f
        while (z < BALCON_Z1 - 0.6f) {
            val tallo = Path(); val ancho = 0.9f
            for (i in 0..10) {
                val t = i / 10f
                val q = p(xb, y0 + 0.08f + (BARANDA_Y - y0 - 0.2f) * t, z + ancho * 0.5f + 0.35f * sin(t * 6.28f))
                if (i == 0) tallo.moveTo(q.x, q.y) else tallo.lineTo(q.x, q.y)
            }
            drawPath(tallo, hierro, style = Stroke((0.035f * k).coerceAtLeast(0.6f), cap = StrokeCap.Round))
            z += ancho + 0.1f
        }
        drawLine(hierro, p(xb, BARANDA_Y, BALCON_Z0), p(xb, BARANDA_Y, BALCON_Z1), (0.07f * k).coerceAtLeast(1f), StrokeCap.Round)
        drawLine(lerp(hierro, C.SALVIA, 0.35f).nv(0.7f), p(xb, BARANDA_Y + 0.03f, BALCON_Z0), p(xb, BARANDA_Y + 0.03f, BALCON_Z1), 0.6f)
        drawLine(hierro, p(xb, y0 + 0.05f, BALCON_Z0), p(xb, y0 + 0.05f, BALCON_Z1), 0.8f)
        if (v.nieve > 0.5f) drawLine(v.l.tono(C.NIEVE), p(xb, BARANDA_Y + 0.05f, BALCON_Z0), p(xb, BARANDA_Y + 0.05f, BALCON_Z1), 1.3f, StrokeCap.Round)
    }
}
