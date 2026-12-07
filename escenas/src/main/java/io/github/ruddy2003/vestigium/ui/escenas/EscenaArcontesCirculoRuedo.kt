package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CosasCirculo.vasija
import io.github.ruddy2003.vestigium.ui.escenas.LuzCirculo.charco
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.ARRIBA
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.manchaEnPlano
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * El ruedo y la puerta: el círculo contado sin personas. Las esteras de junco y los pellejos, en elipse alrededor de la
 * lámpara, cada sitio con lo suyo (un cuenco, un manto doblado, el odre del barquero, las madejas azules de Judit, el cojín
 * de Ismael contra la pared); **las sandalias en fila junto a la puerta atrancada**, cada par distinto y puesto a su manera,
 * con las lamparillas de camino; **la lámpara**, de barro, pequeña como una mano, en su piedra, con el cuenco de taparla a
 * mano y la aceitera; y, desde `hojas_29`, la tabla con las hojas de papiro, la caña y el tintero de hollín.
 */
internal object RuedoCirculo {

    /** Lo que hay en un sitio. */
    enum class Cosa { CUENCO, MANTO, ODRE, MADEJAS, COJIN, PALO }

    /**
     * Un sitio del ruedo, en su [angulo] alrededor de la lámpara (grados: 0 hacia x+, 90 hacia z+) y a su [radio]: estera,
     * pellejo o las dos, y lo suyo, puesto en metros desde el centro del sitio (hacia la lámpara, de lado).
     */
    class Sitio(val i: Int, angulo: Float, radio: Float, val estera: Boolean, val pellejo: Color?, val largo: Float, puestas: List<Triple<Cosa, Float, Float>>) {
        private val a = Math.toRadians(angulo.toDouble())
        /** Del sitio a la lámpara (unitario, en el suelo) y de lado. */
        val hacia = V3(-cos(a).toFloat(), 0f, -sin(a).toFloat())
        val lado = V3(-hacia.z, 0f, hacia.x)
        val centro: V3 = CirculoArcontes.LAMPARA - hacia * radio
        val cosas: List<Pair<Cosa, V3>> = puestas.map { (c, f, l) -> c to (centro + hacia * f + lado * l) }
    }

    private fun s(i: Int, angulo: Float, estera: Boolean, pellejo: Color?, largo: Float, vararg cosas: Triple<Cosa, Float, Float>) =
        Sitio(i, angulo, RADIO, estera, pellejo, largo, cosas.toList())

    /** El radio del ruedo: ocho sitios pegados, a un metro de la lámpara (se sientan rodilla con rodilla). */
    const val RADIO = 0.95f

    /** El ancho de una estera (de quien se sienta hacia la lámpara). */
    const val ANCHO_ESTERA = 0.66f

    /**
     * Los ocho sitios, uno cada 45° **[Diseño propio]**: el 0, el nuestro, queda fuera, debajo del borde (ahí estamos
     * sentados); el 1 y el 7, cortados por el borde de abajo, con su manto doblado y el canto del pellejo, grandes, de primer
     * plano; el 5, el de Ismael, de espaldas a la ventana, con su cojín.
     */
    val SITIOS = listOf(
        s(0, 45f, true, null, 0.82f),
        s(1, 90f, false, ColorCirculo.PELLEJO_PARDO, 0.66f, Triple(Cosa.MANTO, 0.01f, -0.28f), Triple(Cosa.CUENCO, 0.42f, -0.3f)),
        s(2, 135f, true, ColorCirculo.PELLEJO, 0.78f, Triple(Cosa.ODRE, -0.2f, -0.32f), Triple(Cosa.CUENCO, 0.4f, 0.14f)),
        s(3, 180f, true, ColorCirculo.PELLEJO, 0.74f, Triple(Cosa.CUENCO, 0.4f, -0.05f), Triple(Cosa.MANTO, -0.2f, 0.27f)),
        s(4, 225f, false, ColorCirculo.PELLEJO_PARDO, 0.66f, Triple(Cosa.CUENCO, 0.4f, 0.12f)),
        s(5, 270f, true, ColorCirculo.PELLEJO, 0.78f, Triple(Cosa.COJIN, -0.36f, 0f), Triple(Cosa.PALO, 0.24f, -0.3f)),
        s(6, 315f, true, null, 0.75f, Triple(Cosa.MADEJAS, 0.02f, 0.3f), Triple(Cosa.CUENCO, 0.4f, -0.12f)),
        s(7, 0f, false, ColorCirculo.PELLEJO_PARDO, 0.66f, Triple(Cosa.MANTO, 0.02f, 0.22f), Triple(Cosa.CUENCO, 0.3f, 0.42f)),
    )

    /** La tabla de las hojas: delante de Ismael mientras lee él; desde `ojos_30`, delante de nuestro sitio. */
    val TABLA_ISMAEL = V3(2.32f, 0f, 1.38f)
    val TABLA_NUESTRA = V3(2.36f, 0f, 2.38f)
    /**
     * La aceitera, apartada detrás del ruedo, entre el sitio 4 y el de Ismael: lejos de la lámpara y más baja que la llama
     * por encima, su sombra no sube por la pared (queda de su tamaño, al pie).
     */
    val ACEITERA = V3(2.15f, 0f, 0.62f)
    val PERFIL_ACEITERA = listOf(0f to 0.05f, 0.02f to 0.065f, 0.045f to 0.075f, 0.075f to 0.076f, 0.1f to 0.068f, 0.125f to 0.052f, 0.15f to 0.036f,
        0.17f to 0.026f, 0.19f to 0.023f, 0.21f to 0.025f, 0.222f to 0.028f)
    val CUENCO_DE_TAPAR = V3(2.72f, 0f, 1.76f)
    /** El cuenco de cada uno: hondo y redondo, de boca ancha. */
    val PERFIL_CUENCO = listOf(0f to 0.035f, 0.02f to 0.058f, 0.042f to 0.072f, 0.056f to 0.076f)
    val PERFIL_CUENCO_DE_TAPAR = listOf(0f to 0.085f, 0.03f to 0.075f, 0.05f to 0.05f, 0.06f to 0.03f)
    val ZURRON = V3(2.68f, 0f, 2.2f)
    val CUENCO_DE_LA_ENTRADA = V3(0.5f, 0f, 1.72f)
    val SUELO_ALISADO = V3(2.0f, 0f, 1.55f)

    // ---------------------------------------------------------------- Las sombras

    fun contornos(v: VistaCirculo): List<List<V3>> = buildList {
        val l = v.luzDeLasSombras
        val vacio = CirculoArcontes.sitioVacio(v.m)
        for (s in SITIOS) {
            if (s.i == vacio) continue
            for ((c, w) in s.cosas) add(PiezasCirculo.perfil(l, w, perfilDe(c)))
            if (v.brasero && conMantoDeInvierno(s)) add(PiezasCirculo.perfil(l, mantoDeInvierno(s), perfilDe(Cosa.MANTO)))
        }
        if (v.lampara != CirculoArcontes.Lampara.TAPADA) add(PiezasCirculo.perfil(l, CUENCO_DE_TAPAR, PERFIL_CUENCO_DE_TAPAR))
        add(PiezasCirculo.perfil(l, ACEITERA, PERFIL_ACEITERA))
        add(asaDeLaAceitera(l))
        if (CirculoArcontes.zurron(v.m)) add(PiezasCirculo.perfil(l, ZURRON, listOf(0f to 0.16f, 0.08f to 0.14f)))
        if (CirculoArcontes.hojas(v.m).let { it != CirculoArcontes.Hojas.NINGUNA && it != CirculoArcontes.Hojas.EXTENDIDAS })
            add(PiezasCirculo.perfil(l, tabla(v.m), listOf(0f to 0.17f, 0.05f to 0.17f)))
    }

    private fun perfilDe(c: Cosa): List<Pair<Float, Float>> = when (c) {
        Cosa.CUENCO -> PERFIL_CUENCO
        Cosa.MANTO -> listOf(0f to 0.16f, 0.08f to 0.15f)
        Cosa.ODRE -> listOf(0f to 0.12f, 0.14f to 0.14f, 0.22f to 0.06f, 0.3f to 0.03f)
        Cosa.MADEJAS -> listOf(0f to 0.1f, 0.06f to 0.09f)
        Cosa.COJIN -> listOf(0f to 0.22f, 0.15f to 0.2f)
        Cosa.PALO -> listOf(0f to 0.01f, 0.02f to 0.01f)
    }

    private fun mantoDeInvierno(s: Sitio): V3 = s.centro - s.hacia * 0.18f + s.lado * 0.2f

    /** En invierno, el manto en el sitio de quien no trajo otro: ni el nuestro ni el 7 (los de junto al borde, cortados). */
    private fun conMantoDeInvierno(s: Sitio): Boolean = s.cosas.none { it.first == Cosa.MANTO } && s.i != 0 && s.i != 7

    /**
     * El asa de la aceitera, de lado a la luz, del cuello al hombro: un aro hecho de trozos (su sombra en la pared deja ver el
     * hueco); y el pico, del otro lado. Con el asa y el pico, la sombra grande es la de una jarra y nada más.
     */
    private fun asaDeLaAceitera(l: V3): List<V3> {
        val d = (ACEITERA - l).let { V3(it.x, 0f, it.z) }.unidad(); val lado = V3(-d.z, 0f, d.x)
        // (de lado, alto): por fuera, del cuello al hombro; por dentro, de vuelta.
        val aro = listOf(0.018f to 0.188f, 0.055f to 0.184f, 0.082f to 0.162f, 0.088f to 0.135f, 0.076f to 0.106f, 0.062f to 0.096f,
            0.06f to 0.112f, 0.07f to 0.134f, 0.066f to 0.158f, 0.048f to 0.172f, 0.018f to 0.174f)
        return aro.map { (s, h) -> ACEITERA + lado * s + V3(0f, h, 0f) }
    }

    fun tabla(m: Momento): V3 = if (CirculoArcontes.leeEleazar(m)) TABLA_NUESTRA else TABLA_ISMAEL

    // ---------------------------------------------------------------- Las sandalias

    /**
     * Las sandalias junto a la puerta: un par por cada uno de dentro, en fila al pie de la pared, cada par a su manera (uno
     * bien puesto, otro con una vuelta, otro separado); con lluvia, con barro. Y las lamparillas de camino, apagadas.
     */
    fun DrawScope.sandalias(v: VistaCirculo) {
        val n = CirculoArcontes.sandalias(v.m)
        val az = Azar(7700L)
        val barro = CirculoArcontes.mantosMojados(v.m)
        val cueros = listOf(ColorCirculo.CUERO, Color(0xFF9A7048), Color(0xFF5E4030), Color(0xFFB08A5A), ColorCirculo.CUERO, Color(0xFF6E4A2E), Color(0xFFA27A50), Color(0xFF4E3A2C))
        for (i in (0 until n).reversed()) {
            val z = 0.62f + 0.125f * i + az.entre(-0.02f, 0.02f)
            val x = 0.18f + az.entre(0f, 0.1f) + (if (i % 3 == 2) 0.08f else 0f)
            val giro = az.entre(-0.5f, 0.5f) + (if (i == 4) 1.2f else 0f)
            val cuero = if (barro) lerp(cueros[i], Color(0xFF3A2A20), 0.35f) else cueros[i]
            for (lado in listOf(-1f, 1f)) {
                val separa = if (i == 6) 0.11f else 0.055f
                val c = V3(x + az.entre(-0.02f, 0.02f), 0.004f, z + lado * separa)
                val g = giro + az.entre(-0.15f, 0.15f) + (if (i == 2 && lado > 0f) 2.6f else 0f)
                suela(v, c, g, cuero, volteada = i == 5 && lado > 0f)
            }
        }
        for (k in 0 until CirculoArcontes.lamparillasDeCamino(v.m)) {
            val w = V3(0.2f + 0.09f * (k % 2), 0f, 1.56f + 0.07f * k)
            lamparita(v, w, apagada = true)
        }
        if (CirculoArcontes.cuencoDeLaEntrada(v.m)) {
            vasija(v, CUENCO_DE_LA_ENTRADA, listOf(0f to 0.1f, 0.05f to 0.17f, 0.08f to 0.19f), lerp(ColorCirculo.BARRO_COCIDO, ColorCirculo.CAL, 0.2f), boca = lerp(Color(0xFF2E3A4E), v.colorFuera, 0.3f))
        }
    }

    /** Una suela de sandalia con su tira, tendida en el suelo (o volteada, la suela arriba). */
    private fun DrawScope.suela(v: VistaCirculo, c: V3, giro: Float, cuero: Color, volteada: Boolean) {
        val largo = 0.125f; val ancho = 0.045f
        val a = V3(cos(giro), 0f, sin(giro)); val b = V3(-sin(giro), 0f, cos(giro))
        val puntos = (0 until 10).map { i ->
            val t = i / 10f * 6.2832f
            val ensancha = if (cos(t) > 0f) 1f else 0.82f
            c + a * (largo * cos(t)) + b * (ancho * sin(t) * ensancha)
        }
        val forma = TrazoArcontes.suave(puntos.map { CamCirculo.p(it) }, cerrar = true, tension = 0.5f)
        drawPath(forma, v.c(c, if (volteada) lerp(cuero, ColorCirculo.CAL, 0.12f) else lerp(cuero, ColorCirculo.HOLLIN, 0.15f), ARRIBA))
        drawPath(forma, v.c(c, lerp(cuero, ColorCirculo.CAL, 0.3f), ARRIBA).copy(alpha = 0.6f), style = Stroke(0.5f))
        if (!volteada) {
            // La tira: del dedo a los lados del talón (en «Y», no en cruz).
            val dedo = CamCirculo.p(c + a * (largo * 0.55f)); val iz = CamCirculo.p(c + b * (ancho * 0.9f) - a * (largo * 0.1f)); val de = CamCirculo.p(c - b * (ancho * 0.9f) - a * (largo * 0.1f))
            val tira = v.c(c + V3(0f, 0.02f, 0f), lerp(cuero, ColorCirculo.CAL, 0.2f), V3(0.3f, 0.6f, 0.7f))
            drawLine(tira, dedo, iz, 0.6f, StrokeCap.Round); drawLine(tira, dedo, de, 0.6f, StrokeCap.Round)
        }
    }

    /** Una lamparita de barro (de camino, apagada; o la del nicho). */
    private fun DrawScope.lamparita(v: VistaCirculo, w: V3, apagada: Boolean) {
        val k = CamCirculo.k(w); val p = CamCirculo.p(w + V3(0f, 0.02f, 0f))
        drawOval(v.c(w + V3(0f, 0.03f, 0f), ColorCirculo.BARRO_COCIDO, V3(0.5f, 0.6f, 0.6f)), p - Offset(0.05f * k, 0.022f * k), Size(0.1f * k, 0.035f * k))
        drawLine(v.c(w, ColorCirculo.BARRO_COCIDO, ARRIBA), p + Offset(0.04f * k, -0.005f * k), p + Offset(0.07f * k, -0.012f * k), 0.035f * k, StrokeCap.Round)
        if (apagada) drawCircle(ColorCirculo.HOLLIN, 0.4f, p + Offset(0.07f * k, -0.013f * k))
    }

    // ---------------------------------------------------------------- El ruedo

    fun DrawScope.ruedo(v: VistaCirculo) {
        val vacio = CirculoArcontes.sitioVacio(v.m)
        if (CirculoArcontes.sueloAlisado(v.m)) sueloAlisado(v)
        val orden = SITIOS.sortedByDescending { CamCirculo.hondo(it.centro) }
        val hondoLampara = CamCirculo.hondo(v.base)
        var lamparaPintada = false
        for (s in orden) {
            if (!lamparaPintada && CamCirculo.hondo(s.centro) < hondoLampara) { lamparaYLoSuyo(v); lamparaPintada = true }
            sitio(v, s, vacio == s.i)
        }
        if (!lamparaPintada) lamparaYLoSuyo(v)
    }

    private fun DrawScope.sitio(v: VistaCirculo, s: Sitio, vacio: Boolean) {
        if (s.estera) estera(v, s.centro, s.hacia, s.largo, ANCHO_ESTERA, s.i)
        if (s.pellejo != null) pellejo(v, s.centro - s.hacia * (if (s.estera) 0.1f else 0f), s.pellejo, s.i)
        if (vacio) return
        for ((c, w) in s.cosas.sortedByDescending { CamCirculo.hondo(it.second) }) cosa(v, c, w, s.i)
        if (v.brasero && conMantoDeInvierno(s)) cosa(v, Cosa.MANTO, mantoDeInvierno(s), s.i + 10)
        if (s.i == 0) nuestroSitio(v)
    }

    /**
     * Una estera de junco, de lado a la lámpara (los sitios se tocan y cierran el ruedo): haces a lo largo, unas cuerdas de
     * través que los atan, el canto que da a quien mira y los cabos deshilachados de las puntas.
     */
    private fun DrawScope.estera(v: VistaCirculo, c: V3, hacia: V3, largo: Float, ancho: Float, semilla: Int) {
        val a = V3(-hacia.z, 0f, hacia.x); val b = hacia
        val az = Azar(9000L + semilla)
        val g = az.entre(-0.1f, 0.1f)
        val aa = a * cos(g) + b * sin(g); val bb = b * cos(g) - a * sin(g)
        val e = V3(0f, 0.006f, 0f)
        val esquinas = listOf(c + e - aa * (largo / 2f) - bb * (ancho / 2f), c + e + aa * (largo / 2f) - bb * (ancho / 2f), c + e + aa * (largo / 2f) + bb * (ancho / 2f), c + e - aa * (largo / 2f) + bb * (ancho / 2f))
        val forma = CamCirculo.forma(esquinas)
        val dentro = c + bb * (ancho / 2f); val fuera = c - bb * (ancho / 2f)
        val propio = lerp(ColorCirculo.JUNCO, ColorCirculo.JUNCO_OSCURO, az.entre(0f, 0.3f))
        drawPath(forma, Brush.linearGradient(0f to v.c(fuera, propio, ARRIBA), 1f to v.c(dentro, lerp(propio, Color(0xFFE8C878), 0.15f), ARRIBA), start = CamCirculo.p(fuera), end = CamCirculo.p(dentro)))
        clipPath(forma) {
            charco(v, propio, 0.75f)
            // Lo gastado donde se sientan: más oscuro y liso, hacia fuera.
            manchaEnPlano(c - bb * (ancho * 0.12f) + e, aa * (largo * 0.3f), bb * (ancho * 0.28f), lerp(propio, ColorCirculo.HOLLIN, 0.45f), 0.3f, 0.6f, suma = false)
            with(VentanaCirculo) { franjaSobreLoTendido(v) }
            trama(v, c + e, aa, bb, largo, ancho, propio)
        }
        // El canto que se ve (el largo más cerca de quien mira), con su grueso, y los cabos sueltos de las dos puntas.
        val kc = CamCirculo.k(c)
        val (c0, c1, n) = if (CamCirculo.hondo(dentro) < CamCirculo.hondo(fuera)) Triple(esquinas[2], esquinas[3], bb) else Triple(esquinas[0], esquinas[1], bb * -1f)
        drawLine(v.c((c0 + c1) * 0.5f, ColorCirculo.JUNCO_OSCURO, n), CamCirculo.p(c0), CamCirculo.p(c1), 0.014f * kc)
        drawLine(v.c((c0 + c1) * 0.5f, lerp(propio, Color.White, 0.15f), ARRIBA).copy(alpha = 0.7f), CamCirculo.p(c0 + V3(0f, 0.004f, 0f)), CamCirculo.p(c1 + V3(0f, 0.004f, 0f)), 0.005f * kc)
        repeat(14) { i ->
            val punta = if (i % 2 == 0) 1f else -1f
            val t = az.entre(-0.5f, 0.5f); val q = c + e + aa * (punta * largo / 2f) + bb * (ancho * t)
            drawLine(v.c(q, lerp(propio, Color.White, az.entre(0f, 0.2f)), ARRIBA), CamCirculo.p(q), CamCirculo.p(q + aa * (punta * az.entre(0.02f, 0.06f)) + bb * az.entre(-0.02f, 0.02f)), 0.005f * kc, StrokeCap.Round)
        }
    }

    /**
     * El tejido de la estera: los haces de junco a lo largo, uno claro (el lomo que ve la lámpara) y uno oscuro (el surco),
     * y las cuerdas de través que los atan, a puntadas (se ven y se esconden entre los haces).
     */
    private fun DrawScope.trama(v: VistaCirculo, c: V3, aa: V3, bb: V3, largo: Float, ancho: Float, propio: Color) {
        val kc = CamCirculo.k(c)
        val surco = v.c(c, lerp(propio, ColorCirculo.HOLLIN, 0.5f), ARRIBA).copy(alpha = 0.5f)
        val lomo = v.c(c, lerp(propio, Color(0xFFF4DC98), 0.45f), ARRIBA).copy(alpha = 0.55f)
        val haces = 15
        for (i in 1 until haces) {
            val t = i / haces.toFloat() - 0.5f
            val p0 = c - aa * (largo / 2f) + bb * (ancho * t); val p1 = c + aa * (largo / 2f) + bb * (ancho * t)
            drawLine(surco, CamCirculo.p(p0), CamCirculo.p(p1), 0.004f * kc)
            val q0 = p0 + bb * (ancho * 0.025f); val q1 = p1 + bb * (ancho * 0.025f)
            drawLine(lomo, CamCirculo.p(q0), CamCirculo.p(q1), 0.003f * kc)
        }
        val cuerda = v.c(c, lerp(ColorCirculo.CUERO, ColorCirculo.JUNCO_OSCURO, 0.3f), ARRIBA)
        for (s in listOf(-0.38f, -0.13f, 0.13f, 0.38f)) {
            for (i in 0 until haces step 2) {
                val t0 = i / haces.toFloat() - 0.5f; val t1 = (i + 1) / haces.toFloat() - 0.5f
                drawLine(cuerda, CamCirculo.p(c + aa * (largo * s) + bb * (ancho * t0)), CamCirculo.p(c + aa * (largo * s) + bb * (ancho * t1)), 0.007f * kc, StrokeCap.Round)
            }
        }
    }

    /** Un pellejo de oveja: la mancha de borde lanudo, clara o parda, con la lana que brilla del lado de la lámpara. */
    private fun DrawScope.pellejo(v: VistaCirculo, c: V3, propio: Color, semilla: Int) {
        val az = Azar(9500L + semilla)
        // El borde, irregular como lo deja la piel: las patas y el cuello en puntas blandas, y mechones chicos entre ellas.
        val n = 40
        val fase = az.entre(0f, 6.28f)
        val puntos = (0 until n).map { i ->
            val t = i / n.toFloat() * 6.2832f
            val r = 0.285f * (1f + 0.09f * sin(5f * t + fase)) * (if (i % 2 == 0) 1.03f else 0.95f) * az.entre(0.95f, 1.05f)
            c + V3(cos(t) * r * 1.15f, 0.012f, sin(t) * r * 0.85f)
        }
        val forma = TrazoArcontes.suave(puntos.map { CamCirculo.p(it) }, cerrar = true, tension = 0.45f)
        val lado = (v.llama - c).let { it * (1f / it.largo()) }
        val cerca = c + lado * 0.28f; val lejos = c - lado * 0.28f
        drawPath(forma, Brush.linearGradient(0f to v.c(lejos, propio, V3(0f, 1f, 0f)), 1f to v.c(cerca, lerp(propio, Color.White, 0.08f), V3(lado.x, 0.8f, lado.z)), start = CamCirculo.p(lejos), end = CamCirculo.p(cerca)))
        clipPath(forma) { charco(v, propio, 0.5f); with(VentanaCirculo) { franjaSobreLoTendido(v) } }
        // La lana gruesa del borde hace sombra en el suelo; dentro, los rizos (arcos cortos, el lado de la lámpara claro).
        val kc = CamCirculo.k(c)
        drawPath(forma, v.c(c, lerp(propio, ColorCirculo.HOLLIN, 0.45f), ARRIBA).copy(alpha = 0.4f), style = Stroke(0.012f * kc))
        clipPath(forma) {
            val claro = v.c(c, lerp(propio, Color.White, 0.25f), V3(lado.x, 0.9f, lado.z))
            val oscuro = v.c(c, lerp(propio, ColorCirculo.HOLLIN, 0.4f), V3(-lado.x, 0.6f, -lado.z))
            repeat(60) {
                val q = c + V3(az.entre(-0.34f, 0.34f), 0.015f, az.entre(-0.26f, 0.26f))
                val p = CamCirculo.p(q); val k = CamCirculo.k(q)
                val r = az.entre(0.014f, 0.026f) * k; val giro = az.entre(0f, 360f)
                val tam = Size(r * 2f, r); val esq = p - Offset(r, r * 0.5f)
                // Cada rizo: su sombra abajo y su lomo claro encima, corrido hacia la lámpara.
                drawArc(oscuro.copy(alpha = 0.35f), giro, 170f, false, esq + Offset(0f, r * 0.25f), tam, style = Stroke(0.006f * k))
                drawArc(claro.copy(alpha = 0.5f), giro + 10f, 140f, false, esq, tam, style = Stroke(0.004f * k))
            }
        }
        // El canto de la lana del lado de la lámpara, que se enciende (un filo blando, no rayas).
        clipPath(forma) {
            val canto = v.c(cerca, lerp(propio, Color.White, 0.2f), V3(lado.x, 0.7f, lado.z))
            drawPath(forma, Brush.linearGradient(0f to canto.copy(alpha = 0f), 0.6f to canto.copy(alpha = 0f), 1f to canto.copy(alpha = 0.55f), start = CamCirculo.p(lejos), end = CamCirculo.p(cerca)),
                style = Stroke(0.02f * kc))
        }
    }

    /** Lo que hay en un sitio. */
    private fun DrawScope.cosa(v: VistaCirculo, c: Cosa, w: V3, semilla: Int) {
        when (c) {
            Cosa.CUENCO -> vasija(v, w, PERFIL_CUENCO, lerp(ColorCirculo.BARRO_COCIDO, ColorCirculo.BARRO, 0.3f), boca = lerp(ColorCirculo.BARRO, ColorCirculo.HOLLIN, 0.4f))
            // Cada manto de su color (lana teñida o sin teñir); el del sitio 7, de listas.
            Cosa.MANTO -> mantoDoblado(v, w, colorDeManto(semilla), listas = if (semilla == 7) LISTAS else emptyList())
            Cosa.ODRE -> odre(v, w)
            Cosa.MADEJAS -> madejas(v, w, CirculoArcontes.madejasDeshechas(v.m))
            Cosa.COJIN -> mantoDoblado(v, w, lerp(ColorCirculo.OCRE, ColorCirculo.MANTO_PARDO, 0.25f), grande = true, listas = listOf(ColorCirculo.GRANATE))
            Cosa.PALO -> {
                val a = CamCirculo.p(w + V3(-0.25f, 0.01f, 0.1f)); val b = CamCirculo.p(w + V3(0.25f, 0.01f, -0.06f))
                drawLine(v.c(w, ColorCirculo.VIGA, ARRIBA), a, b, 1.2f, StrokeCap.Round)
            }
        }
    }

    /** El color de cada manto, por sitio (y, de 10 en adelante, los de invierno). */
    private fun colorDeManto(semilla: Int): Color = when (semilla) {
        1 -> ColorCirculo.GRANATE
        3 -> ColorCirculo.ANIL
        7 -> ColorCirculo.LANA_CRUDA
        14 -> ColorCirculo.OCRE
        15 -> ColorCirculo.LANA_CRUDA
        16 -> ColorCirculo.MANTO_ROJO
        else -> ColorCirculo.MANTO_PARDO
    }

    /** Las listas del manto listado: añil y granate sobre la lana cruda. */
    private val LISTAS = listOf(ColorCirculo.ANIL, ColorCirculo.GRANATE, ColorCirculo.ANIL)

    /**
     * Un manto doblado (o el cojín de Ismael): un bulto blando, no una caja. Las esquinas, redondas; la cara de arriba,
     * abombada (más clara en medio, donde la tela se hincha, y oscura en el filo que cae); el doblez, un surco curvo con su
     * lomo claro al lado; y las dos rayas del tejido, que siguen la curva (o, si tiene [listas], las listas de color de
     * través, que bajan también por el costado).
     */
    private fun DrawScope.mantoDoblado(v: VistaCirculo, w: V3, propio: Color, grande: Boolean = false, rayas: Boolean = true, listas: List<Color> = emptyList()) {
        val largo = if (grande) 0.46f else 0.34f; val ancho = if (grande) 0.3f else 0.24f; val alto = if (grande) 0.15f else 0.08f
        // De lado al ruedo, como queda doblado junto a quien se sienta.
        val g = kotlin.math.atan2(w.z - CirculoArcontes.LAMPARA.z, w.x - CirculoArcontes.LAMPARA.x) + 1.5708f
        val a = V3(cos(g), 0f, sin(g)); val b = V3(-sin(g), 0f, cos(g))
        val e = listOf(-1f to -1f, 1f to -1f, 1f to 1f, -1f to 1f)
        val abajo = e.map { (i, j) -> w + a * (i * largo / 2f) + b * (j * ancho / 2f) }
        val arriba = e.map { (i, j) -> w + a * (i * largo / 2f * 0.94f) + b * (j * ancho / 2f * 0.9f) + V3(0f, alto, 0f) }
        // Los costados que se ven (los que miran a quien mira), blandos: el lomo de arriba recibe algo, el pie se hunde.
        for (i in 0 until 4) {
            val j = (i + 1) % 4
            val cara = listOf(abajo[i], abajo[j], arriba[j], arriba[i])
            val centro = PiezasCirculo.centro(cara)
            val n = ((abajo[i] + abajo[j]) * 0.5f - w).let { V3(it.x, 0.5f, it.z) }.unidad()
            if ((OJO - centro).punto(n) <= 0f) continue
            val y0 = CamCirculo.p((arriba[i] + arriba[j]) * 0.5f).y; val y1 = CamCirculo.p((abajo[i] + abajo[j]) * 0.5f).y
            drawPath(TrazoArcontes.suave(cara.map { CamCirculo.p(it) }, cerrar = true, tension = 0.4f), Brush.verticalGradient(
                0f to v.c(centro + V3(0f, alto * 0.4f, 0f), propio, V3(n.x, 0.9f, n.z)), 1f to v.c(centro, lerp(propio, ColorCirculo.HOLLIN, 0.3f), n), startY = y0, endY = y1))
        }
        // La cara de arriba, abombada: la mitad que mira a la lámpara, encendida, con el canto vivo; la otra, en su penumbra.
        val tapa = TrazoArcontes.suave(arriba.map { CamCirculo.p(it) }, cerrar = true, tension = 0.45f)
        val cima = w + V3(0f, alto, 0f)
        val hacia = (v.llama - cima).let { V3(it.x, 0f, it.z) }.unidad()
        val lit = cima + hacia * (ancho * 0.5f); val sombrio = cima - hacia * (ancho * 0.5f)
        drawPath(tapa, Brush.linearGradient(0f to v.c(lit, lerp(propio, Color.White, 0.1f), V3(hacia.x * 0.6f, 1f, hacia.z * 0.6f)), 0.45f to v.c(cima, propio, ARRIBA),
            1f to v.c(sombrio, lerp(propio, ColorCirculo.HOLLIN, 0.12f), V3(-hacia.x * 0.5f, 0.8f, -hacia.z * 0.5f)), start = CamCirculo.p(lit), end = CamCirculo.p(sombrio)))
        // El doblez: un surco curvo de través y, al lado, el lomo claro de la tela que dobla.
        val surco = (-2..2).map { q -> val s = q / 2f; cima + a * (largo * 0.12f + 0.012f * (1f - s * s)) + b * (ancho * 0.4f * s) + V3(0f, -0.006f * (1f - s * s), 0f) }
        val lomo = surco.map { it + a * 0.018f + V3(0f, 0.003f, 0f) }
        val k = CamCirculo.k(cima)
        // Con listas, sin doblez (el surco de través cruzaría las listas).
        if (listas.isNotEmpty()) { listasDelManto(v, cima, a, b, largo, ancho, alto, listas, k); return }
        drawPath(TrazoArcontes.suave(surco.map { CamCirculo.p(it) }), lerp(v.c(w, propio, ARRIBA), ColorCirculo.HOLLIN, 0.45f), style = Stroke(0.01f * k, cap = StrokeCap.Round))
        drawPath(TrazoArcontes.suave(lomo.map { CamCirculo.p(it) }), v.c(cima, lerp(propio, Color.White, 0.15f), V3(hacia.x, 0.8f, hacia.z)).copy(alpha = 0.7f), style = Stroke(0.007f * k, cap = StrokeCap.Round))
        // Las dos rayas del tejido, a lo largo, siguiendo el bombeo.
        if (rayas && listas.isEmpty()) for (s in listOf(-0.3f, 0.3f)) {
            val raya = (-2..2).map { q -> val r = q / 2f; cima + b * (ancho * s * 0.8f) + a * (largo * 0.42f * r) + V3(0f, -0.008f * r * r, 0f) }
            drawPath(TrazoArcontes.suave(raya.map { CamCirculo.p(it) }), lerp(v.c(w, propio, ARRIBA), ColorCirculo.HOLLIN, 0.3f).copy(alpha = 0.6f), style = Stroke(0.006f * k))
        }
    }

    /** Las listas de color de un manto listado: bandas finas a lo largo, que siguen el bombeo de la cara de arriba. */
    @Suppress("UNUSED_PARAMETER")
    private fun DrawScope.listasDelManto(v: VistaCirculo, cima: V3, a: V3, b: V3, largo: Float, ancho: Float, alto: Float, listas: List<Color>, k: Float) {
        for ((i, color) in listas.withIndex()) {
            val s = (i + 1f) / (listas.size + 1f) - 0.5f
            val raya = (-3..3).map { q -> val r = q / 3f; cima + b * (ancho * 0.8f * s) + a * (largo * 0.44f * r) + V3(0f, -0.008f * r * r - 0.01f * s * s, 0f) }
            val col = v.c(cima + b * (ancho * 0.8f * s), color, V3(0f, 1f, 0f))
            drawPath(TrazoArcontes.suave(raya.map { CamCirculo.p(it) }), col.copy(alpha = 0.85f), style = Stroke(0.016f * k, cap = StrokeCap.Butt))
        }
    }

    /** Dónde están los ojos de quien mira (para saber qué costado de una cosa se ve). */
    private val OJO = V3(CamCirculo.CU, CamCirculo.OJO, CamCirculo.CV)

    /** El odre del barquero (él trae el vino): un pellejo hinchado, atado por el cuello. */
    private fun DrawScope.odre(v: VistaCirculo, w: V3) {
        vasija(v, w, listOf(0f to 0.12f, 0.08f to 0.15f, 0.14f to 0.13f, 0.2f to 0.07f), ColorCirculo.CUERO)
        val cuello = CamCirculo.p(w + V3(-0.12f, 0.12f, 0.06f)); val k = CamCirculo.k(w)
        drawLine(v.c(w, lerp(ColorCirculo.CUERO, ColorCirculo.HOLLIN, 0.3f), ARRIBA), CamCirculo.p(w + V3(-0.05f, 0.15f, 0.02f)), cuello, 0.04f * k, StrokeCap.Round)
        drawCircle(v.c(w, ColorCirculo.CANIZO, ARRIBA), 0.015f * k, cuello)
    }

    /** Las madejas de lino teñido de Judit (azules); la noche de las hojas, deshechas: los hilos sueltos por el suelo. */
    private fun DrawScope.madejas(v: VistaCirculo, w: V3, deshechas: Boolean) {
        for ((i, color) in listOf(ColorCirculo.MANTO_AZUL, lerp(ColorCirculo.MANTO_AZUL, ColorCirculo.LINO, 0.45f), ColorCirculo.MANTO_AZUL).withIndex()) {
            val q = w + V3(0.07f * i - 0.07f, 0f, 0.04f * i)
            vasija(v, q, listOf(0f to 0.06f, 0.04f to 0.07f, 0.06f to 0.05f), color)
        }
        if (deshechas) {
            val az = Azar(3131L)
            // Los hilos sueltos: flojos, en bucles por el suelo (no varas), finos.
            repeat(4) {
                val ini = w + V3(az.entre(-0.08f, 0.08f), 0.02f, az.entre(-0.04f, 0.04f))
                val dir = V3(az.entre(-0.9f, -0.3f), 0f, az.entre(-0.2f, 0.7f)).unidad(); val lado = V3(-dir.z, 0f, dir.x)
                val largo = az.entre(0.3f, 0.6f)
                val puntos = (0..6).map { k ->
                    val t = k / 6f
                    ini + dir * (largo * t) + lado * (0.05f * sin(t * 9f + it * 1.7f)) + V3(0f, -0.016f * t, 0f)
                }
                drawPath(TrazoArcontes.suave(puntos.map { CamCirculo.p(it) }), v.c(w, ColorCirculo.MANTO_AZUL, ARRIBA).copy(alpha = 0.8f), style = Stroke(0.4f))
            }
        }
    }

    /** Lo de nuestro sitio: el zurrón del viaje, las noches que vuelve; y la tabla con las hojas, desde que lee él. */
    private fun DrawScope.nuestroSitio(v: VistaCirculo) {
        if (CirculoArcontes.zurron(v.m)) zurron(v)
        with(ObjetosCirculo) { objetos(v) }
    }

    /**
     * El zurrón del viaje, tumbado en nuestra estera: un bulto de cuero blando (no una caja), con la solapa que cae por
     * delante, su botón de hueso y la correa suelta por el suelo.
     */
    private fun DrawScope.zurron(v: VistaCirculo) {
        val cuero = lerp(ColorCirculo.CUERO, ColorCirculo.MANTO_PARDO, 0.35f)
        mantoDoblado(v, ZURRON, cuero, rayas = false)
        val k = CamCirculo.k(ZURRON)
        // La solapa: media luna más oscura por el lado de quien mira, con su canto claro.
        val cima = ZURRON + V3(0f, 0.08f, 0f)
        val hacia = (V3(CamCirculo.CU, 0f, CamCirculo.CV) - ZURRON).let { V3(it.x, 0f, it.z) }.unidad(); val lado = V3(-hacia.z, 0f, hacia.x)
        // Ancha y de canto casi recto (una banda de cuero que cae, no una media luna).
        val solapa = (0..8).map { i -> val a = i / 8f * 3.1416f; val s = sqrt(sin(a).coerceAtLeast(0f)); cima + lado * (0.14f * cos(a)) + hacia * (0.02f + 0.05f * s) + V3(0f, -0.022f * s, 0f) }
        // Del mismo cuero, apenas más oscura (no una boca negra): lo que la separa es su sombrita debajo y el canto claro.
        val forma = TrazoArcontes.suave(solapa.map { CamCirculo.p(it) }, cerrar = true, tension = 0.4f)
        val borde = TrazoArcontes.suave(solapa.drop(1).dropLast(1).map { CamCirculo.p(it) })
        drawPath(borde, v.c(cima, lerp(cuero, ColorCirculo.HOLLIN, 0.5f), ARRIBA).copy(alpha = 0.45f), style = Stroke(0.012f * k, cap = StrokeCap.Round))
        drawPath(forma, v.c(cima, lerp(cuero, ColorCirculo.CAL, 0.06f), V3(hacia.x * 0.3f, 1f, hacia.z * 0.3f)))
        drawPath(borde, v.c(cima, lerp(cuero, ColorCirculo.CAL, 0.25f), V3(hacia.x, 0.5f, hacia.z)).copy(alpha = 0.6f), style = Stroke(0.004f * k))
        // El botón de hueso, chico y de lado, en el canto de la solapa (no en medio).
        drawCircle(v.c(cima, lerp(ColorCirculo.CAL, ColorCirculo.CUERO, 0.3f), PiezasCirculo.A_QUIEN_MIRA), 0.008f * k, CamCirculo.p(cima + hacia * 0.085f + lado * 0.05f + V3(0f, -0.03f, 0f)))
        // La correa, floja, del zurrón al suelo.
        val a = CamCirculo.p(ZURRON + lado * 0.16f + V3(0f, 0.05f, 0f)); val b = CamCirculo.p(ZURRON + lado * 0.3f + hacia * 0.22f)
        drawPath(TrazoArcontes.suave(listOf(a, Offset((a.x + b.x) / 2f, maxOf(a.y, b.y) + 0.012f * k), b)), v.c(ZURRON, lerp(ColorCirculo.CUERO, ColorCirculo.HOLLIN, 0.2f), ARRIBA), style = Stroke(0.008f * k, cap = StrokeCap.Round))
    }

    // ---------------------------------------------------------------- La lámpara

    /** La lámpara, el cuenco de taparla, la aceitera y, si las hay, las hojas. */
    private fun DrawScope.lamparaYLoSuyo(v: VistaCirculo) {
        val hojas = CirculoArcontes.hojas(v.m)
        if (hojas == CirculoArcontes.Hojas.EXTENDIDAS) hojasExtendidas(v)
        else if (hojas != CirculoArcontes.Hojas.NINGUNA) tablaConHojas(v, tabla(v.m), hojas)
        vasija(v, ACEITERA, PERFIL_ACEITERA, lerp(ColorCirculo.BARRO_COCIDO, ColorCirculo.BARRO, 0.35f), boca = ColorCirculo.HOLLIN, veta = ColorCirculo.HOLLIN)
        val ka = CamCirculo.k(ACEITERA); val asa = CamCirculo.p(ACEITERA + V3(0.06f, 0.145f, 0f))
        drawArc(v.c(ACEITERA + V3(0.08f, 0.145f, 0f), ColorCirculo.BARRO_COCIDO, V3(0.6f, 0.2f, 0.8f)), -85f, 170f, false, asa - Offset(0.03f * ka, 0.05f * ka), Size(0.06f * ka, 0.1f * ka),
            style = Stroke(0.014f * ka))
        val boca = CamCirculo.p(ACEITERA + V3(0f, 0.22f, 0f))
        drawPath(poligono(listOf(boca + Offset(-0.02f * ka, 0.004f * ka), boca + Offset(-0.038f * ka, -0.006f * ka), boca + Offset(-0.018f * ka, -0.005f * ka))),
            v.c(ACEITERA + V3(-0.04f, 0.22f, 0f), ColorCirculo.BARRO_COCIDO, V3(-0.3f, 0.5f, 0.8f)))
        // La piedra plana donde está.
        val b = v.base
        vasija(v, b + V3(0.02f, 0f, 0f), listOf(0f to 0.11f, 0.03f to 0.105f), lerp(ColorCirculo.PIEDRA, ColorCirculo.CAL, 0.1f), boca = lerp(ColorCirculo.PIEDRA, ColorCirculo.CAL, 0.15f))
        when (v.lampara) {
            CirculoArcontes.Lampara.TAPADA -> {
                // El cuenco boca abajo sobre la lámpara: un aro de luz a ras de suelo, nada más.
                vasija(v, b + V3(0.03f, 0.03f, 0f), listOf(0f to 0.09f, 0.03f to 0.085f, 0.07f to 0.06f, 0.085f to 0.02f), lerp(ColorCirculo.BARRO_COCIDO, ColorCirculo.BARRO, 0.3f))
                val k = CamCirculo.k(b); val p = CamCirculo.p(b + V3(0.03f, 0.032f, 0f))
                drawArc(ColorCirculo.LUZ.copy(alpha = 0.9f), 0f, 180f, false, p - Offset(0.092f * k, 0.022f * k), Size(0.184f * k, 0.044f * k), style = Stroke(0.9f), blendMode = BlendMode.Plus)
            }
            else -> {
                lampara(v, b + V3(0f, 0.03f, 0f))
                // El cuenco de taparla, boca abajo a mano (bajo: su sombra no cruza el cuarto).
                vasija(v, CUENCO_DE_TAPAR, PERFIL_CUENCO_DE_TAPAR, lerp(ColorCirculo.BARRO_COCIDO, ColorCirculo.BARRO, 0.3f))
            }
        }
    }

    /** La lámpara de barro, pequeña como una mano: el cuerpo redondo con su agujero, el pico con la mecha y el asa. */
    private fun DrawScope.lampara(v: VistaCirculo, pie: V3) {
        val k = CamCirculo.k(pie)
        vasija(v, pie, listOf(0f to 0.03f, 0.02f to 0.048f, 0.035f to 0.04f, 0.042f to 0.02f), ColorCirculo.BARRO_COCIDO, boca = ColorCirculo.HOLLIN)
        // El pico, hacia la derecha (la mecha), y el asa de atrás.
        val pico = poligono(listOf(CamCirculo.p(pie + V3(0.02f, 0.03f, -0.02f)), CamCirculo.p(pie + V3(0.075f, 0.04f, -0.02f)), CamCirculo.p(pie + V3(0.075f, 0.025f, -0.02f)), CamCirculo.p(pie + V3(0.02f, 0.012f, -0.02f))))
        drawPath(pico, v.c(pie + V3(0.05f, 0.03f, 0f), ColorCirculo.BARRO_COCIDO, V3(0.3f, 0.5f, 0.8f)))
        drawCircle(ColorCirculo.HOLLIN, 0.008f * k, CamCirculo.p(pie + V3(0.072f, 0.04f, -0.02f)))
        val asa = CamCirculo.p(pie + V3(-0.055f, 0.03f, 0.01f))
        drawArc(v.c(pie, ColorCirculo.BARRO_COCIDO, V3(-0.5f, 0.5f, 0.6f)), 90f, 180f, false, asa - Offset(0.014f * k, 0.012f * k), Size(0.028f * k, 0.024f * k), style = Stroke(0.012f * k))
        // El pico encendido: el barro alrededor de la llama, casi blanco.
        if (v.fuerza > 0.5f) drawCircle(Color(0xFFFFE2A0).copy(alpha = 0.7f), 0.014f * k, CamCirculo.p(pie + V3(0.07f, 0.038f, -0.02f)), blendMode = BlendMode.Plus)
    }

    /** La tabla de escribir con las hojas (pocas, varias o un fajo), la caña y el tintero de hollín. */
    private fun DrawScope.tablaConHojas(v: VistaCirculo, w: V3, h: CirculoArcontes.Hojas) {
        val giro = if (w == TABLA_NUESTRA) 0.5f else -0.35f
        val a = V3(cos(giro), 0f, sin(giro)); val b = V3(-sin(giro), 0f, cos(giro))
        // La tabla, con su grueso.
        val e = V3(0f, 0.025f, 0f)
        val esq = listOf(w + e - a * 0.2f - b * 0.15f, w + e + a * 0.2f - b * 0.15f, w + e + a * 0.2f + b * 0.15f, w + e - a * 0.2f + b * 0.15f)
        drawPath(CamCirculo.forma(esq.map { it - e }), v.c(w, lerp(ColorCirculo.TABLA, ColorCirculo.HOLLIN, 0.3f), PiezasCirculo.A_QUIEN_MIRA))
        drawPath(CamCirculo.forma(esq), v.c(w + e, ColorCirculo.TABLA, ARRIBA))
        val cuantas = CirculoArcontes.hojasSueltas(h)
        val az = Azar(4242L)
        for (i in 0 until cuantas) {
            val g = az.entre(-0.25f, 0.25f) + (if (h == CirculoArcontes.Hojas.VARIAS) (i - 2) * 0.12f else 0f)
            hoja(v, w + e + V3(0f, 0.003f * (i + 1), 0f) + a * az.entre(-0.05f, 0.05f) + b * az.entre(-0.03f, 0.03f), giro + g, 0.15f, 0.1f)
        }
        if (h == CirculoArcontes.Hojas.FAJO) {
            // El fajo: muchas hojas dobladas, con su grueso y su cuerda.
            val f = w + e + a * 0.06f - b * 0.02f
            vasija(v, f, listOf(0f to 0.085f, 0.05f to 0.085f), ColorCirculo.PAPIRO, boca = lerp(ColorCirculo.PAPIRO, Color.White, 0.2f))
            drawLine(v.c(f, ColorCirculo.CUERO, ARRIBA), CamCirculo.p(f + V3(-0.085f, 0.05f, 0f)), CamCirculo.p(f + V3(0.085f, 0.05f, 0f)), 0.8f)
        }
        // La caña y el tintero de hollín.
        val c0 = w + e + a * 0.16f + b * 0.12f
        drawLine(v.c(c0, ColorCirculo.CANIZO, ARRIBA), CamCirculo.p(c0), CamCirculo.p(c0 + a * 0.15f + b * 0.04f + V3(0f, 0.01f, 0f)), 0.9f, StrokeCap.Round)
        vasija(v, w + a * 0.27f - b * 0.08f, listOf(0f to 0.03f, 0.03f to 0.032f, 0.04f to 0.02f), ColorCirculo.BARRO, boca = Color(0xFF0E0C0C))
    }

    /** Una hoja de papiro tendida, con renglones de trazos que no son letras. */
    private fun DrawScope.hoja(v: VistaCirculo, c: V3, giro: Float, largo: Float, ancho: Float) {
        val a = V3(cos(giro), 0f, sin(giro)); val b = V3(-sin(giro), 0f, cos(giro))
        val esq = listOf(c - a * (largo / 2f) - b * (ancho / 2f), c + a * (largo / 2f) - b * (ancho / 2f), c + a * (largo / 2f) + b * (ancho / 2f), c - a * (largo / 2f) + b * (ancho / 2f))
        drawPath(CamCirculo.forma(esq), v.c(c, ColorCirculo.PAPIRO, ARRIBA))
        drawPath(CamCirculo.forma(esq), v.c(c, lerp(ColorCirculo.PAPIRO, ColorCirculo.CUERO, 0.4f), ARRIBA).copy(alpha = 0.6f), style = Stroke(0.4f))
        val az = Azar((giro * 1000f).toLong())
        val tinta = v.c(c, Color(0xFF2A2220), ARRIBA).copy(alpha = 0.55f)
        for (r in 0 until 6) {
            val t = (r + 0.8f) / 7f - 0.5f
            var s = -0.42f
            while (s < 0.4f) {
                val l = az.entre(0.03f, 0.09f)
                val p0 = c + b * (ancho * t) + a * (largo * s); val p1 = c + b * (ancho * t) + a * (largo * minOf(s + l, 0.42f))
                drawLine(tinta, CamCirculo.p(p0), CamCirculo.p(p1), 0.35f)
                s += l + az.entre(0.02f, 0.05f)
            }
        }
    }

    /** La noche de las hojas (`hojas_29`): las hojas extendidas en el suelo, delante de la lámpara, que está demasiado cerca. */
    private fun DrawScope.hojasExtendidas(v: VistaCirculo) {
        val az = Azar(2929L)
        val c = v.base + V3(-0.1f, 0.004f, -0.35f)
        for (i in 0 until CirculoArcontes.hojasSueltas(CirculoArcontes.Hojas.EXTENDIDAS)) {
            val g = az.entre(-0.6f, 0.6f)
            hoja(v, c + V3(((i % 3) - 1) * 0.2f + az.entre(-0.03f, 0.03f), 0.001f * i, (i / 3) * 0.16f + az.entre(-0.03f, 0.03f)), g, 0.17f, 0.11f)
        }
    }

    /** El suelo alisado con la palma (las noches de las esferas): la tierra más lisa y clara, apenas una raya que quedó, y el palo. */
    private fun DrawScope.sueloAlisado(v: VistaCirculo) {
        val c = SUELO_ALISADO
        manchaEnPlano(c, V3(0.55f, 0f, 0f), V3(0f, 0f, 0.45f), v.c(c, ColorCirculo.TIERRA_GASTADA, ARRIBA), 0.9f, 0.7f, suma = false)
        val az = Azar(2828L)
        // Lo que quedó del borrado: unos arrastres del pie, de dentro afuera (ni un círculo).
        repeat(5) {
            val a = az.entre(0f, 6.28f); val r0 = az.entre(0.08f, 0.2f); val r1 = r0 + az.entre(0.12f, 0.25f)
            val p0 = c + V3(cos(a) * r0, 0.003f, sin(a) * r0 * 0.85f); val p1 = c + V3(cos(a + 0.2f) * r1, 0.003f, sin(a + 0.2f) * r1 * 0.85f)
            drawLine(v.c(c, lerp(ColorCirculo.TIERRA, ColorCirculo.HOLLIN, 0.2f), ARRIBA).copy(alpha = 0.4f), CamCirculo.p(p0), CamCirculo.p(p1), 1.6f, StrokeCap.Round)
        }
        val a = CamCirculo.p(c + V3(0.5f, 0.01f, 0.2f)); val b = CamCirculo.p(c + V3(0.05f, 0.01f, 0.42f))
        drawLine(v.c(c, ColorCirculo.VIGA, ARRIBA), a, b, 1.3f, StrokeCap.Round)
    }

    /** Lo lejos que está [w] de la lámpara (para lo que se apaga con la distancia). */
    fun distancia(v: VistaCirculo, w: V3): Float { val d = w - v.llama; return sqrt(d.x * d.x + d.y * d.y + d.z * d.z) }
}

/**
 * Los objetos del día en el cuarto del círculo **(solo el contrato, tanda S20)**, como los de la orilla
 * ([ObjetosArcontes]): el cuarto deja su sitio y llama aquí; los dibuja otro dibujante después.
 *
 * - Los **chicos** van en el suelo de delante, entre nuestro sitio y la lámpara, a la derecha del zurrón: el centro de lo
 *   que apoya es [SOPORTE] (en metros del cuarto; en el lienzo, hacia x 240, y 267, cortado casi por el borde de abajo).
 *   [escala] 1 son 30 unidades por metro (ahí, unas 6,5: el objeto chico sale grande, de primer plano).
 * - Los **grandes** ([ObjetosArcontes.GRANDES]) van de pie fuera del ruedo, a la derecha, detrás del sitio 6, al pie del
 *   poyo: pisan en [PIE_GRANDE] (hacia x 334, y 185) y se arriman a [APOYO_GRANDE] (el canto del poyo). Devuelven una
 *   [io.github.ruddy2003.vestigium.ui.escenas.paisaje.Cosa]; el cuarto le tumba la sombra de la lámpara.
 * - **Lo que ya está en el cuarto** ([YA_EN_EL_CUARTO]): la lámpara y el cesto; y las hojas, desde `hojas_29`. Ese
 *   día no se pinta otro. A diferencia de la orilla, aquí no están el cuchillo, la red, las ánforas, la sal, los plomos ni la barca:
 *   esos días el objeto sí sale en el cuarto.
 */
internal object ObjetosCirculo {
    val SOPORTE = V3(2.92f, 0f, 1.98f)
    val PIE_GRANDE = V3(3.08f, 0f, 0.6f)
    val APOYO_GRANDE = V3(3.08f, 0.42f, 0.36f)

    val YA_EN_EL_CUARTO = setOf("lampara", "cesto")

    fun esGrande(m: Momento): Boolean = ObjetosArcontes.esGrande(m)

    /** Si hoy sale un objeto en el cuarto: lo hay, es de Eleazar y no está ya en el cuarto. */
    fun sale(m: Momento): Boolean {
        val id = m.ficha.objeto ?: return false
        if (id == "hojas" && CirculoArcontes.hojas(m) != CirculoArcontes.Hojas.NINGUNA) return false
        return id in ObjetosArcontes.TODOS && id !in YA_EN_EL_CUARTO
    }

    /** La x del objeto chico en el lienzo (para el ancla del gato, dentro de su suelo). */
    fun xChico(m: Momento): Float = CamCirculo.p(SOPORTE).x.coerceIn(CirculoArcontes.GATO_DESDE + 4f, CirculoArcontes.GATO_HASTA - 4f)

    /** Pinta el objeto de hoy en su sitio (todavía nada: solo el contrato). */
    fun DrawScope.objetos(v: VistaCirculo) {
        if (!sale(v.m)) return
        val p = v.pincel(SOPORTE)
        if (esGrande(v.m)) grande(v.m, p, CamCirculo.p(PIE_GRANDE), CamCirculo.p(APOYO_GRANDE), CamCirculo.k(PIE_GRANDE) / 30f)
        else sobreLaEstera(v.m, p, CamCirculo.p(SOPORTE), CamCirculo.k(SOPORTE) / 30f)
    }

    /** El objeto chico de hoy sobre nuestra estera, [sobre]. Todavía no dibuja nada. */
    @Suppress("UNUSED_PARAMETER")
    fun DrawScope.sobreLaEstera(m: Momento, p: io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel, sobre: Offset, escala: Float = 1f) {
        if (!sale(m) || esGrande(m)) return
    }

    /** El objeto grande de hoy, que pisa en [pie] y se arrima a [apoyo]; null si no hay o es de los chicos. Todavía, siempre null. */
    @Suppress("UNUSED_PARAMETER")
    fun grande(m: Momento, p: io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel, pie: Offset, apoyo: Offset, escala: Float = 1f): io.github.ruddy2003.vestigium.ui.escenas.paisaje.Cosa? {
        if (!sale(m) || !esGrande(m)) return null
        return null
    }
}
