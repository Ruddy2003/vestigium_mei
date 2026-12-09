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
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.CHAFLAN
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.ESCAPARATE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.LARGO
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_ARRIBA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_CHAFLAN
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_TALLER
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.trazo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.sin

/**
 * La casa del taller de monsieur Ferrand, a la izquierda, cerca: **el primer plano grande, oscuro y cálido**. Hace esquina
 * en chaflán: en el chaflán, de cara y cortada por el borde, **la puerta del taller** con su escalón de piedra; a
 * continuación, **el escaparate** en tres cuartos, de madera pintada del verde de las fundiciones, con su vidrio grande
 * (el taller por dentro, **el cartel a medio secar colgado de su cuerda** y el reflejo del cielo cruzándolo), su tablero,
 * su rótulo (una banda con un adorno de oro de línea de látigo, sin letras) y su cornisa; encima, el arranque del balcón corrido de hierro que dobla la
 * esquina, y las ventanas del primer piso. La casa sigue por arriba y por la izquierda, fuera del cuadro.
 *
 * Los apoyos de los objetos ([UMBRAL], [ALFEIZAR], [JAMBA], [JAMBA_ARRIBA]) están en el lienzo; los reparte [SitioNouveau].
 */
internal object TallerNouveau {
    private val C = ColorNouveau
    private val E = ESCAPARATE
    private val Q = CHAFLAN
    private const val L_CH = CamaraNouveau.CHAFLAN_LARGO

    // La puerta, en el chaflán, remetida 0,3 m; el escalón sale a la acera.
    private const val PUERTA_S0 = 0.85f
    private const val PUERTA_S1 = 1.85f
    private const val PUERTA_ALTO = 3.2f
    private const val UMBRAL_Y = 0.3f

    // El escaparate: sale 0,25 m de la fachada.
    private const val SALE = 0.25f
    private const val ESC_S0 = 0.05f
    private val ESC_S1 = LARGO - 0.05f
    private const val VID_S0 = 0.2f
    private val VID_S1 = LARGO - 0.22f
    private const val ALFEIZAR_Y = 0.65f
    private const val VIDRIO_ALTO = 3.2f
    private const val ROTULO_Y0 = 3.32f
    private const val ROTULO_Y1 = 3.95f
    private const val CORNISA = 4.15f

    // El balcón corrido del primer piso, que dobla la esquina.
    private const val PISO = 4.5f
    private const val BALCON_Y = 4.85f
    private const val BALCON_SALE = 0.75f
    private const val BARANDA_Y = 5.85f

    /** El escalón de la puerta: el sitio del objeto chico. */
    val UMBRAL: Offset = Q.p(PUERTA_S1 - 0.2f, UMBRAL_Y, 0.18f)
    /** El alféizar del escaparate: el otro sitio del objeto chico. */
    val ALFEIZAR: Offset = E.p(1.2f, ALFEIZAR_Y + 0.04f, SALE + 0.06f)
    /** El pie del machón entre la puerta y el escaparate, en la acera: donde pisa el objeto grande. */
    val JAMBA: Offset = E.p(0.05f, ACERA, SALE + 0.25f)
    /** La jamba del escaparate, a la altura del alféizar: donde se recuesta el objeto grande. */
    val JAMBA_ARRIBA: Offset = E.p(0.05f, ALFEIZAR_Y, SALE + 0.02f)

    fun DrawScope.taller(v: MiradaNouveau) {
        fachada(v)
        ventanas(v)
        puerta(v)
        escaparate(v)
        balcon(v)
        brazo(v)
    }

    /**
     * La piedra de la casa del taller: la de París, crema clara y tibia, un punto más tibia que la del fondo (es el primer
     * plano); así no se confunde con la acera gris ni con el adoquín, más frío.
     */
    private fun piedra(): Color = lerp(C.PIEDRA, C.PIEDRA_CALIDA, 0.32f)

    // ---------------------------------------------------------------- La fachada

    /** La piedra de las dos caras (el chaflán, de cara; la del escaparate, que fuga), el almohadillado del bajo, la imposta y el zócalo. */
    private fun DrawScope.fachada(v: MiradaNouveau) {
        val pd = piedra()
        val alto = 24f
        val enChaflan = v.cara(pd, N_CHAFLAN, 0.02f)
        val cerca = v.cara(pd, N_TALLER, 0.03f); val lejos = v.cara(pd, N_TALLER, CamaraNouveau.lejos(E.z(LARGO)))
        drawPath(Q.caja(-1f, L_CH, 0f, alto), enChaflan)
        val cara = E.caja(0f, LARGO, 0f, alto)
        drawPath(cara, Brush.horizontalGradient(0f to cerca, 1f to lejos, startX = E.p(0f, 0f).x, endX = E.p(LARGO, 0f).x))
        // Lo alto, un poco más claro: la piedra recibe el cielo. Y el canto de la esquina del chaflán, con su luz.
        drawPath(cara, Brush.verticalGradient(0f to v.l.tono(lerp(pd, Color.White, 0.25f)).nv(0.12f * v.dia), 1f to Color.Transparent, startY = 0f, endY = 60f))
        drawLine(lerp(if (v.sol.t(N_TALLER) > v.sol.t(N_CHAFLAN)) cerca else enChaflan, Color.White, 0.12f).nv(0.8f), E.p(0f, 0f), E.p(0f, alto), 1.2f)
        // Las juntas del almohadillado del bajo, en las dos caras.
        for (plano in listOf(Q, E)) {
            val c = if (plano === Q) enChaflan else cerca
            val (s0, s1) = if (plano === Q) -1f to L_CH else 0f to LARGO
            val junta = lerp(c, C.NOCHE, 0.35f).nv(0.4f)
            var y = 0.55f
            while (y < PISO) { drawLine(junta, plano.p(s0, y), plano.p(s1, y), 0.8f); y += 0.55f }
            // La imposta sobre el bajo: una faja que sale, con su panza en sombra.
            drawPath(plano.caja(s0, s1, PISO, PISO + 0.28f, 0.06f), v.cara(lerp(pd, Color.White, 0.14f), plano.n, 0.05f))
            drawLine(lerp(c, C.NOCHE, 0.5f).nv(0.7f), plano.p(s0, PISO, 0.06f), plano.p(s1, PISO, 0.06f), 1.2f)
            // El zócalo: la piedra más oscura de abajo, sucia de la calle.
            val zocalo = plano.caja(s0, s1, 0f, 0.5f, 0.02f)
            drawPath(zocalo, lerp(v.cara(lerp(pd, C.TABLA_VIEJA, 0.6f), plano.n), C.NOCHE, 0.2f))
            drawLine(v.cara(lerp(pd, Color.White, 0.15f), N_ARRIBA, 0.05f).nv(0.6f), plano.p(s0, 0.5f, 0.03f), plano.p(s1, 0.5f, 0.03f), 0.9f)
        }
    }

    /** Un hueco de ventana en un plano: la mocheta, el vidrio (el cielo o lo oscuro de dentro), el parteluz y el alféizar. */
    private fun DrawScope.ventana(v: MiradaNouveau, pl: PlanoNouveau, s0: Float, s1: Float, y0: Float, y1: Float, luz: Float) {
        val lejos = CamaraNouveau.lejos(pl.z(s1))
        val hueco = pl.caja(s0, s1, y0, y1)
        drawPath(hueco, lerp(v.cara(piedra(), pl.n, lejos), C.NOCHE, 0.3f))
        clipPath(hueco) {
            val d = -0.3f
            val cielo = lerp(lerp(v.l.medio, v.l.alto, 0.5f), v.l.tono(C.INTERIOR, lejos), 0.5f + 0.35f * v.noche)
            val vidrio = if (luz > 0.01f) lerp(cielo, C.LAMPARA, 0.75f * luz) else cielo
            drawPath(pl.caja(s0, s1, y0, y1, d), vidrio)
            val marco = lerp(v.cara(piedra(), pl.n, lejos), C.NOCHE, 0.2f)
            val k = CamaraNouveau.k(pl.z(s0))
            drawLine(marco, pl.p((s0 + s1) / 2f, y0, d), pl.p((s0 + s1) / 2f, y1, d), 0.07f * k)
            drawLine(marco, pl.p(s0, y0 + (y1 - y0) * 0.64f, d), pl.p(s1, y0 + (y1 - y0) * 0.64f, d), 0.05f * k)
            // La mocheta de un lado (la que se ve) y el dintel por debajo, en sombra.
            drawPath(trazo(pl.en(s1, y0, 0f), pl.en(s1, y0, d), pl.en(s1, y1, d), pl.en(s1, y1, 0f)), lerp(v.cara(piedra(), V3(-pl.u.x, 0f, -pl.u.y), lejos), C.NOCHE, 0.2f))
            drawPath(trazo(pl.en(s0, y1, 0f), pl.en(s1, y1, 0f), pl.en(s1, y1, d), pl.en(s0, y1, d)), lerp(v.cara(piedra(), pl.n, lejos), C.NOCHE, 0.45f))
        }
        drawPath(pl.caja(s0 - 0.1f, s1 + 0.1f, y0 - 0.1f, y0, 0.05f), v.cara(lerp(piedra(), Color.White, 0.2f), N_ARRIBA, lejos))
    }

    /** Las ventanas del primer y el segundo piso, las que deja ver el borde del cuadro: en el chaflán y en la fachada. De noche, alguna encendida. */
    private fun DrawScope.ventanas(v: MiradaNouveau) {
        for ((j, y) in listOf(5.1f to 7.5f, 8.4f to 10.6f).withIndex()) {
            ventana(v, Q, 0.55f, 1.45f, y.first, y.second, if (j == 1) 0.6f * v.gas else 0f)
            ventana(v, E, 0.75f, 1.65f, y.first, y.second, 0f)
            ventana(v, E, 2.45f, 3.35f, y.first, y.second, if (j == 0) 0.85f * v.gas else 0f)
        }
    }

    // ---------------------------------------------------------------- La puerta

    /**
     * La puerta remetida en el chaflán, cortada por el borde: **el hueco en sombra** (el dintel y el machón tumban la suya
     * sobre la hoja), **la hoja** verde con **su vidrio arriba** (el cielo o el ámbar de la lámpara) y su tablero abajo,
     * **el tirador** de latón, el montante con sus varillas en abanico y **el escalón** de piedra gastada con su canto de luz.
     */
    private fun DrawScope.puerta(v: MiradaNouveau) {
        val d = -0.3f
        val hueco = Q.caja(PUERTA_S0, PUERTA_S1, UMBRAL_Y, PUERTA_ALTO)
        drawPath(hueco, lerp(v.caraEnSombra(piedra(), N_CHAFLAN), C.NOCHE, 0.3f))
        val k = CamaraNouveau.k(Q.z(1.5f, d))
        clipPath(hueco) {
            // La hoja, en la penumbra del hueco; su vidrio, con su junquillo claro; el tablero de abajo, con su moldura.
            val verde = lerp(v.cara(C.HIERRO, N_CHAFLAN), v.caraEnSombra(C.HIERRO, N_CHAFLAN), 0.6f)
            val filo = lerp(verde, Color.White, 0.2f); val hondo = lerp(verde, C.NOCHE, 0.4f)
            drawPath(Q.caja(PUERTA_S0, PUERTA_S1, UMBRAL_Y, 2.72f, d), verde)
            vidrioChico(v, Q.caja(1.0f, 1.66f, 1.32f, 2.52f, d), Q.p(1.3f, 2.52f, d).y, Q.p(1.3f, 1.32f, d).y)
            drawLine(hondo, Q.p(1.0f, 2.52f, d), Q.p(1.66f, 2.52f, d), 1.2f)
            drawLine(filo.nv(0.8f), Q.p(1.66f, 1.32f, d), Q.p(1.66f, 2.52f, d), 0.9f)
            drawLine(filo.nv(0.8f), Q.p(1.0f, 1.3f, d), Q.p(1.66f, 1.3f, d), 0.9f)
            drawLine(hondo.nv(0.8f), Q.p(1.33f, 1.32f, d), Q.p(1.33f, 2.52f, d), (0.035f * k).coerceAtLeast(0.8f))
            drawPath(Q.caja(1.0f, 1.66f, 0.52f, 1.1f, d), lerp(verde, C.NOCHE, 0.12f))
            drawLine(filo.nv(0.7f), Q.p(1.0f, 1.1f, d), Q.p(1.66f, 1.1f, d), 0.9f)
            drawLine(hondo.nv(0.7f), Q.p(1.0f, 0.52f, d), Q.p(1.66f, 0.52f, d), 0.9f)
            drawLine(filo.nv(0.6f), Q.p(1.66f, 0.52f, d), Q.p(1.66f, 1.1f, d), 0.8f)
            // El tirador: la placa y el pomo de latón, del lado que abre.
            val pomo = Q.p(1.75f, 1.12f, d)
            drawLine(lerp(verde, C.ORO, 0.5f), Offset(pomo.x, pomo.y - 0.1f * k), Offset(pomo.x, pomo.y + 0.12f * k), (0.05f * k).coerceAtLeast(1f), StrokeCap.Round)
            drawCircle(v.cara(C.ORO, N_CHAFLAN, 0f, 0.5f * v.gas), (0.045f * k).coerceAtLeast(1.1f), pomo)
            drawCircle(lerp(C.ORO_CLARO, Color.White, 0.4f).nv(0.5f + 0.4f * v.dia), (0.016f * k).coerceAtLeast(0.5f), Offset(pomo.x - 0.012f * k, pomo.y - 0.015f * k))
            // El montante: el vidrio de arriba con tres varillas en abanico.
            drawPath(Q.caja(PUERTA_S0, PUERTA_S1, 2.72f, 2.82f, d), hondo)
            vidrioChico(v, Q.caja(PUERTA_S0, PUERTA_S1, 2.82f, PUERTA_ALTO, d), Q.p(1f, PUERTA_ALTO, d).y, Q.p(1f, 2.82f, d).y)
            val centro = Q.p(1.35f, 2.82f, d)
            for (a in listOf(0.35f, 0.62f, 0.85f)) drawLine(hondo.nv(0.8f), centro, Q.p(1.35f + a, PUERTA_ALTO, d), 0.8f)
            // La sombra del hueco sobre la hoja: la del dintel, arriba, y la del machón, en el canto de la derecha.
            val sombra = lerp(v.caraEnSombra(piedra(), N_CHAFLAN), C.NOCHE, 0.55f)
            drawPath(Q.caja(PUERTA_S0, PUERTA_S1, PUERTA_ALTO - 0.22f, PUERTA_ALTO, d), sombra.nv(0.55f))
            drawPath(Q.caja(PUERTA_S1 - 0.09f, PUERTA_S1, UMBRAL_Y, PUERTA_ALTO, d), sombra.nv(0.6f))
            // El dintel por debajo.
            drawPath(trazo(Q.en(PUERTA_S0, PUERTA_ALTO, 0f), Q.en(PUERTA_S1, PUERTA_ALTO, 0f), Q.en(PUERTA_S1, PUERTA_ALTO, d), Q.en(PUERTA_S0, PUERTA_ALTO, d)), lerp(v.cara(piedra(), N_CHAFLAN), C.NOCHE, 0.45f))
        }
        // El marco de piedra del hueco: un filo claro en el canto del machón, de arriba abajo.
        drawLine(lerp(v.cara(piedra(), N_CHAFLAN), Color.White, 0.18f).nv(0.8f), Q.p(PUERTA_S1, UMBRAL_Y, 0f), Q.p(PUERTA_S1, PUERTA_ALTO, 0f), 1f)
        // El escalón: la piedra gastada, que sale a la acera; su canto de cara, su huella y el filo de luz.
        val gastada = lerp(C.LOSA, Color.White, 0.14f)
        val s0 = PUERTA_S0 - 0.12f; val s1 = PUERTA_S1 + 0.12f
        drawPath(Q.canto(s1, 0f, 0.38f, ACERA, UMBRAL_Y), v.cara(gastada, E.n))
        drawPath(Q.caja(s0, s1, ACERA, UMBRAL_Y, 0.38f), lerp(v.cara(gastada, N_CHAFLAN), C.NOCHE, 0.12f))
        drawPath(Q.losa(s0, s1, -0.3f, 0.38f, UMBRAL_Y), v.cara(gastada, N_ARRIBA))
        drawLine(lerp(v.cara(gastada, N_ARRIBA), Color.White, 0.45f), Q.p(s0, UMBRAL_Y, 0.38f), Q.p(s1, UMBRAL_Y, 0.38f), 1.4f, StrokeCap.Round)
        if (v.nieve > 0.5f) drawPath(Q.losa(s0, s1, -0.1f, 0.38f, UMBRAL_Y + 0.02f), v.l.tono(C.NIEVE).nv(0.85f))
    }

    /**
     * El brazo de hierro del que cuelga la banderita, arriba a la izquierda, contra la piedra del chaflán: la placa
     * clavada, la barra con su punta enroscada y la cartela de látigo que la sostiene, con su sombra en la piedra. La
     * banderita va en x 14 a 40 e y 0 a 40 (`VistaEscena.kt`: 14 de margen a la izquierda, ninguno arriba), así que **la
     * barra (y 12,6) y sus dos anillas (x 17 y 37) cruzan su recuadro a propósito**: el pliego de la banderita
     * (`BanderitaNouveau.kt`) cuelga de esta barra con sus pinzas y tapa las anillas; la cartela asoma a su izquierda. Si
     * se mueve la barra, el pliego queda colgado del aire.
     */
    private fun DrawScope.brazo(v: MiradaNouveau) {
        val hierro = v.cara(C.HIERRO_OSC, N_CHAFLAN, 0f, 0.3f * v.gas)
        val luz = lerp(v.cara(C.HIERRO, N_ARRIBA), Color.White, 0.25f).nv(0.7f)
        val sombra = lerp(v.cara(piedra(), N_CHAFLAN), C.NOCHE, 0.45f).nv(0.45f * (0.4f + 0.6f * v.sol.fuerza))
        val y = 12.6f
        val cartela = Path().apply {
            moveTo(4.5f, 26f)
            for (i in 1..12) { val t = i / 12f; lineTo(4.5f + 25f * t, 26f - 13.4f * t + 4.5f * sin(t * 3.14f)) }
        }
        val rizo = Path().apply { for (i in 0..14) { val a = i / 14f * 5.2f; val r = 3.2f * (1f - i / 17f); val q = Offset(44f + r * kotlin.math.cos(a - 1.57f), y + 3.2f + r * sin(a - 1.57f)); if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y) } }
        // La sombra en la piedra, corrida un poco según la luz.
        val dx = if (v.sol.dir.x < 0f) 1.6f else -1.2f
        drawLine(sombra, Offset(5f + dx, y + 2.4f), Offset(42f + dx, y + 2.4f), 1.8f)
        drawPath(cartela, sombra, style = Stroke(1.4f), alpha = 1f)
        // La placa, la barra, la cartela y el rizo de la punta.
        drawPath(poligono(Offset(2f, 6f), Offset(6.5f, 6f), Offset(6.5f, 29f), Offset(2f, 29f)), hierro)
        drawLine(hierro, Offset(4f, y), Offset(44f, y), 1.9f, StrokeCap.Round)
        drawLine(luz, Offset(6f, y - 0.7f), Offset(43f, y - 0.7f), 0.6f)
        drawPath(cartela, hierro, style = Stroke(1.3f, cap = StrokeCap.Round))
        drawPath(rizo, hierro, style = Stroke(1.2f, cap = StrokeCap.Round))
        for (x in listOf(17f, 37f)) drawCircle(hierro, 1.3f, Offset(x, y + 1.1f), style = Stroke(0.7f))
    }

    /** Un vidrio pequeño: el cielo arriba, lo oscuro de dentro abajo; de noche, oscuro. */
    private fun DrawScope.vidrioChico(v: MiradaNouveau, forma: Path, yArriba: Float, yAbajo: Float) {
        val dentro = lerp(v.l.tono(C.INTERIOR), C.LAMPARA, 0.25f * HorasNouveau.lampara(v.m))
        drawPath(forma, Brush.verticalGradient(0f to lerp(dentro, v.l.medio, 0.45f * v.dia), 1f to dentro, startY = yArriba, endY = yAbajo))
    }

    // ---------------------------------------------------------------- El escaparate

    /**
     * El escaparate, de madera pintada del verde de las fundiciones, que sale [SALE] de la fachada: su costado de cerca, el
     * frente con su tablero, los pilares, el vidrio, el rótulo y la cornisa.
     */
    private fun DrawScope.escaparate(v: MiradaNouveau) {
        // El verde de la madera, un punto más vivo que el del hierro: se lee a la luz contra la piedra.
        val madera = lerp(C.HIERRO, Color(0xFF52806A), 0.5f)
        val lado = v.cara(madera, V3(-E.u.x, 0f, -E.u.y))
        val frenteCerca = v.cara(madera, N_TALLER, 0.04f); val frenteLejos = v.cara(madera, N_TALLER, CamaraNouveau.lejos(E.z(LARGO)))
        val xs = E.p(ESC_S0, 0f, SALE).x; val xe = E.p(ESC_S1, 0f, SALE).x
        fun aLoLargo(a: Color, b: Color) = Brush.horizontalGradient(0f to a, 1f to b, startX = xs, endX = xe)
        // El costado de cerca y el frente.
        drawPath(E.canto(ESC_S0, 0f, SALE, ACERA, ROTULO_Y1), lado)
        drawPath(E.caja(ESC_S0, ESC_S1, ACERA, ROTULO_Y1, SALE), aLoLargo(frenteCerca, frenteLejos))
        // El tablero de abajo, con su moldura.
        drawPath(E.caja(VID_S0, VID_S1, 0.25f, 0.55f, SALE), lerp(frenteCerca, Color.White, 0.14f).nv(0.6f), style = Stroke(0.8f))
        vidrio(v)
        // El alféizar: un listón que sale, con su filo de luz.
        drawPath(E.caja(VID_S0 - 0.08f, VID_S1 + 0.08f, ALFEIZAR_Y - 0.07f, ALFEIZAR_Y, SALE + 0.07f), lerp(frenteCerca, Color.White, 0.1f))
        drawLine(v.cara(lerp(madera, Color.White, 0.45f), N_ARRIBA).nv(0.8f), E.p(VID_S0 - 0.08f, ALFEIZAR_Y, SALE + 0.07f), E.p(VID_S1 + 0.08f, ALFEIZAR_Y, SALE + 0.07f), 1f)
        if (v.nieve > 0.5f) drawLine(v.l.tono(C.NIEVE), E.p(VID_S0, ALFEIZAR_Y + 0.04f, SALE + 0.07f), E.p(VID_S1, ALFEIZAR_Y + 0.04f, SALE + 0.07f), 1.8f, StrokeCap.Round)
        // El rótulo: una banda más oscura con su adorno de oro (sin letras).
        drawPath(E.caja(ESC_S0, ESC_S1, ROTULO_Y0, ROTULO_Y1, SALE), aLoLargo(lerp(frenteCerca, C.HIERRO_OSC, 0.55f), lerp(frenteLejos, C.HIERRO_OSC, 0.45f)))
        drawPath(E.canto(ESC_S0, 0f, SALE, ROTULO_Y0, ROTULO_Y1), lerp(lado, C.HIERRO_OSC, 0.45f))
        adorno(v)
        // La cornisa: sale un poco más; su panza, en sombra; su canto, claro.
        val sc = SALE + 0.12f
        drawPath(E.losa(ESC_S0 - 0.1f, ESC_S1 + 0.1f, 0f, sc, ROTULO_Y1), lerp(lado, C.NOCHE, 0.4f))
        drawPath(E.caja(ESC_S0 - 0.1f, ESC_S1 + 0.1f, ROTULO_Y1, CORNISA, sc), v.cara(lerp(madera, Color.White, 0.25f), N_TALLER, 0.05f))
        drawPath(E.canto(ESC_S0 - 0.1f, 0f, sc, ROTULO_Y1, CORNISA), v.cara(lerp(madera, Color.White, 0.2f), V3(-E.u.x, 0f, -E.u.y)))
        // Los pilares: dos fajas verticales con su filo; el canto del costado, de luz.
        for (s in listOf(ESC_S0 + 0.13f, ESC_S1 - 0.13f)) drawLine(lerp(frenteCerca, Color.White, 0.12f).nv(0.7f), E.p(s, ACERA + 0.1f, SALE + 0.01f), E.p(s, ROTULO_Y0 - 0.05f, SALE + 0.01f), 1f)
        drawLine(lerp(lado, Color.White, 0.2f), E.p(ESC_S0, ACERA, SALE), E.p(ESC_S0, ROTULO_Y1, SALE), 1f)
    }

    /**
     * El adorno del rótulo: **una línea de látigo** de oro (un tallo que nace enroscado a la izquierda, ondula a lo largo
     * de la banda, cada vez más tendido, y acaba en un golpe hacia arriba) con **dos o tres manchas doradas desiguales**,
     * como hojas, a destiempo: nada con ritmo de palabra.
     */
    private fun DrawScope.adorno(v: MiradaNouveau) {
        val oro = lerp(v.cara(C.ORO, N_TALLER, 0.05f, 0.4f * v.gas), C.ORO, 0.25f)
        val d = SALE + 0.02f
        val ym = (ROTULO_Y0 + ROTULO_Y1) / 2f
        val s0 = VID_S0 + 0.12f; val s1 = VID_S1 - 0.1f
        fun en(s: Float, y: Float) = E.p(s, y, d)
        // El rizo del arranque y el tallo.
        val sc = s0 + 0.16f
        val tallo = Path()
        for (i in 0..18) { val a = 3.6f * (1f - i / 18f) * 3.14f; val r = 0.16f * (0.2f + 0.8f * i / 18f); val q = en(sc - r * kotlin.math.cos(a), ym + 0.9f * r * sin(a)); if (i == 0) tallo.moveTo(q.x, q.y) else tallo.lineTo(q.x, q.y) }
        for (i in 1..36) {
            val t = i / 36f
            val s = sc + 0.16f + (s1 - sc - 0.16f) * t
            val y = ym - 0.15f * sin(t * 6.9f) * (1f - 0.55f * t) + if (t > 0.9f) 0.9f * (t - 0.9f) else 0f
            val q = en(s, y); tallo.lineTo(q.x, q.y)
        }
        drawPath(tallo, oro.nv(0.85f), style = Stroke((0.03f * CamaraNouveau.k(E.z(1.5f, d))).coerceAtLeast(0.8f), cap = StrokeCap.Round))
        // Las hojas de oro: de largo distinto, en sitios sin ritmo, cada una tendida a lo largo del tallo.
        fun hoja(t: Float, largo: Float, grueso: Float, sube: Float) {
            val sm = sc + 0.16f + (s1 - sc - 0.16f) * t
            val ymm = ym - 0.15f * sin(t * 6.9f) * (1f - 0.55f * t) + sube
            val pts = ArrayList<Offset>()
            for (i in 0..8) { val u = -1f + 2f * i / 8f; pts += en(sm + largo * u, ymm + grueso * (1f - u * u) + 0.25f * sube * u) }
            for (i in 8 downTo 0) { val u = -1f + 2f * i / 8f; pts += en(sm + largo * u, ymm - 0.35f * grueso * (1f - u * u) + 0.25f * sube * u) }
            drawPath(poligono(pts), oro.nv(0.8f))
        }
        hoja(0.17f, 0.2f, 0.1f, 0.05f)
        hoja(0.55f, 0.36f, 0.14f, -0.06f)
        hoja(0.8f, 0.12f, 0.07f, 0.08f)
        // Los filetes de la banda, finos.
        drawLine(oro.nv(0.35f), E.p(VID_S0, ROTULO_Y0 + 0.07f, d), E.p(VID_S1, ROTULO_Y0 + 0.07f, d), 0.7f)
        drawLine(oro.nv(0.35f), E.p(VID_S0, ROTULO_Y1 - 0.07f, d), E.p(VID_S1, ROTULO_Y1 - 0.07f, d), 0.7f)
    }

    /**
     * El vidrio del escaparate: el taller por dentro (oscuro y tibio; con la lámpara de trabajo de 7:30 a 19:00, ámbar; de
     * noche, a oscuras), la prensa como una mancha, **el cartel a medio secar colgado de su cuerda** y, encima, el reflejo:
     * el cielo arriba, una faja de luz en diagonal, la luz rasante de la mañana y, de noche, el farol de la valla.
     */
    private fun DrawScope.vidrio(v: MiradaNouveau) {
        val l = v.l; val lam = HorasNouveau.lampara(v.m)
        val forma = E.caja(VID_S0, VID_S1, ALFEIZAR_Y, VIDRIO_ALTO, SALE)
        val dentro = lerp(lerp(l.tono(C.INTERIOR), C.NOCHE, 0.4f * v.noche), lerp(C.INTERIOR, C.LAMPARA, 0.5f), 0.45f * lam)
        drawPath(forma, dentro)
        val yA = E.p(VID_S0, VIDRIO_ALTO, SALE).y; val yB = E.p(VID_S0, ALFEIZAR_Y, SALE).y
        clipPath(forma) {
            // La lámpara de trabajo, al fondo; la prensa y la mesa, manchas oscuras.
            if (lam > 0.02f) mancha(E.p(2.4f, 2.4f, -3f), 22f, 34f, C.LAMPARA, 0.8f * lam)
            val sombra = lerp(dentro, C.NOCHE, 0.4f)
            drawPath(E.caja(2.2f, 3.4f, 0f, 1.6f, -2.6f), sombra)
            drawPath(E.caja(0.4f, 1.9f, 0.85f, 0.95f, -2.2f), lerp(sombra, C.LAMPARA, 0.3f * lam))
            cartelQueSeSeca(v, lam)
            // El reflejo: el cielo arriba, la plaza abajo; una faja más clara en diagonal que cruza el cartel.
            val cielo = lerp(l.medio, l.bajo, 0.45f)
            drawRect(Brush.verticalGradient(0f to cielo.nv(0.5f * v.dia + 0.08f), 0.45f to cielo.nv(0.14f * v.dia), 1f to lerp(l.bajo, C.MOJADO, 0.5f).nv(0.22f), startY = yA, endY = yB), Offset(20f, yA - 40f), Size(140f, yB - yA + 80f))
            val faja = trazo(E.en(1.0f, VIDRIO_ALTO, SALE), E.en(1.75f, VIDRIO_ALTO, SALE), E.en(3.05f, ALFEIZAR_Y, SALE), E.en(2.3f, ALFEIZAR_Y, SALE))
            drawPath(faja, lerp(l.bajo, Color.White, 0.35f).nv(0.2f * v.dia))
            if (v.manana > 0.02f) drawPath(faja, lerp(l.solColor, Color.White, 0.3f).nv(0.5f * v.manana))
            // De noche: el farol de la valla, de reflejo en el vidrio (y en el cartel, si está mojado el aire).
            if (v.gas > 0.02f) {
                val q = Offset(79f, 100f)
                mancha(q, 5f, 9f, C.GAS, 0.5f * v.gas)
                drawLine(C.GAS.nv(0.7f * v.gas), Offset(q.x, q.y - 4f), Offset(q.x + 0.5f, q.y + 4f), 1.6f, StrokeCap.Round)
                drawLine(C.GAS.nv(0.3f * v.gas), Offset(q.x + 0.5f, q.y + 6f), Offset(q.x + 1.5f, q.y + 40f), 1.2f, StrokeCap.Round)
            }
        }
        // El marco del vidrio y el travesaño de arriba (el montante).
        val marco = lerp(v.cara(C.HIERRO, N_TALLER), C.NOCHE, 0.3f)
        drawPath(forma, marco, style = Stroke(1.3f))
        drawLine(marco, E.p(VID_S0, 2.6f, SALE), E.p(VID_S1, 2.6f, SALE), 1.3f)
    }

    /**
     * El cartel recién tirado, colgado de su cuerda con dos pinzas, de cara al vidrio, grande: papel crema con su tinta de
     * fondo malva, una flor de iris con su tallo y una faja de oro. Le da la luz de la ventana de día y la de la lámpara.
     * A su lado, un pliego en blanco, más chico, para que se entienda la cuerda.
     */
    private fun DrawScope.cartelQueSeSeca(v: MiradaNouveau, lam: Float) {
        val d = SALE - 0.55f
        fun tinta(c: Color): Color {
            val dia = lerp(v.caraEnSombra(c, N_TALLER), v.l.tono(c), 0.5f * v.dia)
            val tibio = lerp(dia, Color((c.red * 1.1f).coerceAtMost(1f), c.green, (c.blue * 0.8f), 1f), 0.5f * lam)
            return lerp(tibio, C.NOCHE, 0.6f * v.noche * (1f - lam))
        }
        val s0 = 1.15f; val s1 = 2.25f; val y0 = 0.95f; val y1 = 2.42f
        fun caja(fx0: Float, fx1: Float, fy0: Float, fy1: Float, c: Color) =
            drawPath(E.caja(s0 + (s1 - s0) * fx0, s0 + (s1 - s0) * fx1, y0 + (y1 - y0) * fy0, y0 + (y1 - y0) * fy1, d), tinta(c))
        // La cuerda, de lado a lado del vidrio, con su comba.
        val cuerda = Path()
        for (i in 0..12) { val t = i / 12f; val q = E.p(VID_S0 + (VID_S1 - VID_S0) * t, y1 + 0.12f - 0.1f * sin(t * Math.PI.toFloat()), d); if (i == 0) cuerda.moveTo(q.x, q.y) else cuerda.lineTo(q.x, q.y) }
        drawPath(cuerda, lerp(v.l.tono(C.PAPEL), C.NOCHE, 0.45f).nv(0.7f), style = Stroke(0.7f))
        // El pliego en blanco, a la derecha, más chico.
        drawPath(E.caja(2.55f, 3.2f, 1.45f, 2.38f, d), tinta(lerp(C.PAPEL, C.ORO_CLARO, 0.2f)))
        // El cartel: papel, la tinta de fondo, la flor y la faja.
        caja(0f, 1f, 0f, 1f, C.PAPEL)
        caja(0.07f, 0.93f, 0.05f, 0.95f, C.MALVA)
        caja(0.07f, 0.93f, 0.05f, 0.24f, C.ORO)
        caja(0.47f, 0.53f, 0.24f, 0.56f, C.SALVIA_OSC)
        val q = E.p(s0 + (s1 - s0) * 0.5f, y0 + (y1 - y0) * 0.66f, d); val k = CamaraNouveau.k(E.z(s0 + 0.5f, d))
        drawOval(tinta(C.IRIS), Offset(q.x - 0.24f * k, q.y - 0.24f * k), Size(0.48f * k, 0.44f * k))
        drawOval(tinta(lerp(C.IRIS, C.PAPEL, 0.35f)), Offset(q.x - 0.1f * k, q.y - 0.2f * k), Size(0.2f * k, 0.18f * k))
        caja(0.18f, 0.82f, 0.1f, 0.15f, C.PRUSIA)
        // Las pinzas.
        for (f in listOf(0.12f, 0.88f, 0f)) {
            val sp = if (f == 0f) 2.85f else s0 + (s1 - s0) * f
            val pz = E.p(sp, y1 + 0.13f - 0.1f * sin(((sp - VID_S0) / (VID_S1 - VID_S0)) * Math.PI.toFloat()), d)
            drawLine(tinta(C.TABLA), pz, Offset(pz.x, pz.y + 0.2f * k), 1.4f)
        }
    }

    // ---------------------------------------------------------------- El balcón

    /**
     * El balcón corrido del primer piso, que dobla la esquina, visto desde abajo: la panza de la losa (en sombra), su canto,
     * las ménsulas y la barandilla de hierro con sus tallos que se curvan, por la que se ve la fachada.
     */
    private fun DrawScope.balcon(v: MiradaNouveau) {
        val pd = piedra()
        val hierro = v.cara(C.HIERRO_OSC, N_TALLER, 0.04f)
        for (pl in listOf(Q, E)) {
            val (s0, s1) = if (pl === Q) -1f to L_CH + 0.75f else -0.75f to LARGO + 0.3f
            val panza = lerp(v.caraEnSombra(pd, pl.n), C.NOCHE, 0.3f)
            drawPath(pl.losa(s0, s1, 0f, BALCON_SALE, BALCON_Y), panza)
            // Las ménsulas que la sostienen.
            val mensulas = if (pl === Q) listOf(0.3f, 1.35f) else listOf(1.2f, 2.9f)
            for (s in mensulas) drawPath(trazo(pl.en(s, BALCON_Y, 0f), pl.en(s, BALCON_Y, BALCON_SALE - 0.12f), pl.en(s, BALCON_Y - 0.75f, 0f)), lerp(panza, C.NOCHE, 0.15f))
            drawPath(pl.caja(s0, s1, BALCON_Y, BALCON_Y + 0.18f, BALCON_SALE), v.cara(lerp(pd, Color.White, 0.1f), pl.n, 0.06f))
            // La barandilla: los barrotes, los tallos que se curvan entre ellos y el pasamanos.
            val y0 = BALCON_Y + 0.18f; val d = BALCON_SALE - 0.06f; val k = CamaraNouveau.k(pl.z(1f, d))
            var s = s0
            while (s <= s1) { drawLine(hierro.nv(0.75f), pl.p(s, y0, d), pl.p(s, BARANDA_Y, d), 0.8f); s += 0.3f }
            s = s0 + 0.2f
            while (s < s1 - 0.5f) {
                val tallo = Path()
                for (i in 0..10) {
                    val t = i / 10f
                    val q = pl.p(s + 0.45f + 0.32f * sin(t * 6.28f), y0 + 0.08f + (BARANDA_Y - y0 - 0.2f) * t, d)
                    if (i == 0) tallo.moveTo(q.x, q.y) else tallo.lineTo(q.x, q.y)
                }
                drawPath(tallo, hierro, style = Stroke((0.04f * k).coerceAtLeast(0.7f), cap = StrokeCap.Round))
                s += 1f
            }
            drawLine(hierro, pl.p(s0, BARANDA_Y, d), pl.p(s1, BARANDA_Y, d), (0.08f * k).coerceAtLeast(1.1f), StrokeCap.Round)
            drawLine(lerp(hierro, C.SALVIA, 0.35f).nv(0.7f), pl.p(s0, BARANDA_Y + 0.03f, d), pl.p(s1, BARANDA_Y + 0.03f, d), 0.8f)
            drawLine(hierro, pl.p(s0, y0 + 0.05f, d), pl.p(s1, y0 + 0.05f, d), 1f)
            if (v.nieve > 0.5f) drawLine(v.l.tono(C.NIEVE), pl.p(s0, BARANDA_Y + 0.05f, d), pl.p(s1, BARANDA_Y + 0.05f, d), 1.6f, StrokeCap.Round)
        }
    }
}
