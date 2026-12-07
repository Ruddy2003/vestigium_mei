package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CosasCirculo.vasija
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

    /** Un sitio del ruedo: dónde (el centro del asiento, en el suelo), si es estera, pellejo o las dos, su color y lo suyo. */
    class Sitio(val i: Int, val centro: V3, val estera: Boolean, val pellejo: Color?, val largo: Float, val cosas: List<Pair<Cosa, V3>>)

    private fun s(i: Int, u: Float, v: Float, estera: Boolean, pellejo: Color?, largo: Float, vararg cosas: Pair<Cosa, V3>) = Sitio(i, V3(u, 0f, v), estera, pellejo, largo, cosas.toList())

    /** Los ocho sitios (el 0, el nuestro, cortado por el borde de abajo; el 4, el de Ismael, de espaldas a la pared). */
    val SITIOS = listOf(
        s(0, 3.18f, 2.78f, true, null, 1.05f),
        s(1, 2.0f, 3.25f, false, ColorCirculo.PELLEJO_PARDO, 0.8f, Cosa.MANTO to V3(2.02f, 0f, 3.05f)),
        s(2, 1.08f, 2.62f, true, ColorCirculo.PELLEJO, 1.0f, Cosa.ODRE to V3(0.78f, 0f, 2.75f), Cosa.CUENCO to V3(1.32f, 0f, 2.38f)),
        s(3, 1.0f, 1.72f, false, ColorCirculo.PELLEJO, 0.78f, Cosa.CUENCO to V3(1.22f, 0f, 1.95f), Cosa.MANTO to V3(0.78f, 0f, 1.6f)),
        s(4, 2.05f, 0.66f, true, ColorCirculo.PELLEJO, 0.95f, Cosa.COJIN to V3(2.05f, 0f, 0.2f), Cosa.PALO to V3(1.66f, 0f, 0.92f)),
        s(5, 3.22f, 0.74f, true, null, 0.92f, Cosa.MADEJAS to V3(3.5f, 0f, 0.85f), Cosa.CUENCO to V3(2.95f, 0f, 0.98f)),
        s(6, 3.98f, 1.58f, false, ColorCirculo.PELLEJO_PARDO, 0.8f, Cosa.MANTO to V3(4.2f, 0f, 1.62f)),
        s(7, 4.02f, 2.5f, true, null, 1.0f, Cosa.CUENCO to V3(3.72f, 0f, 2.32f)),
    )

    /** La tabla de las hojas: junto a Ismael mientras lee él; desde `ojos_30`, delante de nuestro sitio. */
    val TABLA_ISMAEL = V3(2.18f, 0f, 1.16f)
    val TABLA_NUESTRA = V3(2.6f, 0f, 2.52f)
    val ACEITERA = V3(2.22f, 0f, 1.78f)
    val CUENCO_DE_TAPAR = V3(2.68f, 0f, 1.78f)
    val ZURRON = V3(2.88f, 0f, 2.64f)
    val CUENCO_DE_LA_ENTRADA = V3(0.55f, 0f, 2.1f)
    val SUELO_ALISADO = V3(2.25f, 0f, 1.22f)

    // ---------------------------------------------------------------- Las sombras

    fun contornos(v: VistaCirculo): List<List<V3>> = buildList {
        val l = v.llama
        val vacio = CirculoArcontes.sitioVacio(v.m)
        for (s in SITIOS) {
            if (s.i == vacio) continue
            for ((c, w) in s.cosas) add(PiezasCirculo.perfil(l, w, perfilDe(c)))
            if (v.brasero && s.cosas.none { it.first == Cosa.MANTO } && s.i != 0) add(PiezasCirculo.perfil(l, mantoDeInvierno(s), perfilDe(Cosa.MANTO)))
        }
        if (v.lampara != CirculoArcontes.Lampara.TAPADA) add(PiezasCirculo.perfil(l, CUENCO_DE_TAPAR, listOf(0f to 0.05f, 0.06f to 0.08f)))
        add(PiezasCirculo.perfil(l, ACEITERA, listOf(0f to 0.035f, 0.05f to 0.05f, 0.1f to 0.035f, 0.15f to 0.02f, 0.17f to 0.025f)))
        if (CirculoArcontes.zurron(v.m)) add(PiezasCirculo.perfil(l, ZURRON, listOf(0f to 0.14f, 0.12f to 0.12f, 0.16f to 0.05f)))
        if (CirculoArcontes.hojas(v.m).let { it != CirculoArcontes.Hojas.NINGUNA && it != CirculoArcontes.Hojas.EXTENDIDAS })
            add(PiezasCirculo.perfil(l, tabla(v.m), listOf(0f to 0.17f, 0.05f to 0.17f)))
    }

    private fun perfilDe(c: Cosa): List<Pair<Float, Float>> = when (c) {
        Cosa.CUENCO -> listOf(0f to 0.05f, 0.06f to 0.08f)
        Cosa.MANTO -> listOf(0f to 0.16f, 0.09f to 0.14f, 0.13f to 0.08f)
        Cosa.ODRE -> listOf(0f to 0.12f, 0.14f to 0.14f, 0.22f to 0.06f, 0.3f to 0.03f)
        Cosa.MADEJAS -> listOf(0f to 0.1f, 0.08f to 0.09f)
        Cosa.COJIN -> listOf(0f to 0.2f, 0.22f to 0.18f, 0.3f to 0.1f)
        Cosa.PALO -> listOf(0f to 0.01f, 0.02f to 0.01f)
    }

    private fun mantoDeInvierno(s: Sitio): V3 = s.centro + (s.centro - CirculoArcontes.LAMPARA) * (0.18f / (s.centro - CirculoArcontes.LAMPARA).largo())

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
            val z = 1.05f + 0.19f * i + az.entre(-0.03f, 0.03f)
            val x = 0.2f + az.entre(0f, 0.12f) + (if (i % 3 == 2) 0.1f else 0f)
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
            val w = V3(0.18f + 0.1f * (k % 2), 0f, 0.86f + 0.08f * k)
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
        val hacia = (CirculoArcontes.LAMPARA - s.centro).let { it * (1f / it.largo()) }
        if (s.estera) estera(v, s.centro, hacia, s.largo, 0.62f, s.i)
        if (s.pellejo != null) pellejo(v, s.centro + hacia * (if (s.estera) -0.12f else 0f), s.pellejo, s.i)
        if (vacio) return
        for ((c, w) in s.cosas.sortedByDescending { CamCirculo.hondo(it.second) }) cosa(v, c, w, s.i)
        if (v.brasero && s.cosas.none { it.first == Cosa.MANTO } && s.i != 0) cosa(v, Cosa.MANTO, mantoDeInvierno(s), s.i + 10)
        if (s.i == 0) nuestroSitio(v)
    }

    /** Una estera de junco: haces a lo largo, unas cuerdas de través que los atan y los cabos deshilachados. */
    private fun DrawScope.estera(v: VistaCirculo, c: V3, hacia: V3, largo: Float, ancho: Float, semilla: Int) {
        val a = hacia; val b = V3(-hacia.z, 0f, hacia.x)
        val az = Azar(9000L + semilla)
        val g = az.entre(-0.12f, 0.12f)
        val aa = a * cos(g) + b * sin(g); val bb = b * cos(g) - a * sin(g)
        val e = V3(0f, 0.006f, 0f)
        val esquinas = listOf(c + e - aa * (largo / 2f) - bb * (ancho / 2f), c + e + aa * (largo / 2f) - bb * (ancho / 2f), c + e + aa * (largo / 2f) + bb * (ancho / 2f), c + e - aa * (largo / 2f) + bb * (ancho / 2f))
        val forma = CamCirculo.forma(esquinas)
        val cerca = c + aa * (largo / 2f); val lejos = c - aa * (largo / 2f)
        val propio = lerp(ColorCirculo.JUNCO, ColorCirculo.JUNCO_OSCURO, az.entre(0f, 0.35f))
        drawPath(forma, Brush.linearGradient(0f to v.c(lejos, propio, ARRIBA), 1f to v.c(cerca, propio, ARRIBA), start = CamCirculo.p(lejos), end = CamCirculo.p(cerca)))
        // Los haces de junco, a lo largo.
        val haces = 9
        for (i in 1 until haces) {
            val t = i / haces.toFloat() - 0.5f
            val p0 = c + e - aa * (largo / 2f) + bb * (ancho * t); val p1 = c + e + aa * (largo / 2f) + bb * (ancho * t)
            drawLine(v.c(c, ColorCirculo.JUNCO_OSCURO, ARRIBA).copy(alpha = 0.45f), CamCirculo.p(p0), CamCirculo.p(p1), 0.5f)
        }
        // Las cuerdas de través (tres, separadas).
        for (t in listOf(-0.36f, 0f, 0.36f)) {
            val p0 = c + e + aa * (largo * t) - bb * (ancho / 2f); val p1 = c + e + aa * (largo * t) + bb * (ancho / 2f)
            drawLine(v.c(c, ColorCirculo.CUERO, ARRIBA).copy(alpha = 0.55f), CamCirculo.p(p0), CamCirculo.p(p1), 0.5f)
        }
        // El canto de delante, con su grueso, y los cabos sueltos.
        drawLine(v.c(cerca, ColorCirculo.JUNCO_OSCURO, V3(0.5f, 0f, 0.8f)), CamCirculo.p(esquinas[1]), CamCirculo.p(esquinas[2]), 1.1f)
        repeat(6) {
            val t = az.entre(-0.5f, 0.5f); val q = c + e + aa * (largo / 2f) + bb * (ancho * t)
            drawLine(v.c(q, propio, ARRIBA), CamCirculo.p(q), CamCirculo.p(q + aa * az.entre(0.02f, 0.05f) + bb * az.entre(-0.02f, 0.02f)), 0.5f)
        }
    }

    /** Un pellejo de oveja: la mancha de borde lanudo, clara o parda, con la lana que brilla del lado de la lámpara. */
    private fun DrawScope.pellejo(v: VistaCirculo, c: V3, propio: Color, semilla: Int) {
        val az = Azar(9500L + semilla)
        val n = 22
        val puntos = (0 until n).map { i ->
            val t = i / n.toFloat() * 6.2832f; val r = (if (i % 2 == 0) 0.3f else 0.27f) * az.entre(0.9f, 1.1f)
            c + V3(cos(t) * r * 1.15f, 0.012f, sin(t) * r * 0.85f)
        }
        val forma = TrazoArcontes.suave(puntos.map { CamCirculo.p(it) }, cerrar = true, tension = 0.6f)
        val lado = (v.llama - c).let { it * (1f / it.largo()) }
        val cerca = c + lado * 0.28f; val lejos = c - lado * 0.28f
        drawPath(forma, Brush.linearGradient(0f to v.c(lejos, propio, V3(0f, 1f, 0f)), 1f to v.c(cerca, lerp(propio, Color.White, 0.1f), V3(lado.x, 0.8f, lado.z)), start = CamCirculo.p(lejos), end = CamCirculo.p(cerca)))
        repeat(26) {
            val q = puntos[az.entero(n)]; val p = CamCirculo.p(q); val cc = CamCirculo.p(c)
            val en = cc + (p - cc) * az.entre(0.3f, 0.95f)
            drawCircle(v.c(q, lerp(propio, Color.White, 0.25f), V3(lado.x, 0.9f, lado.z)).copy(alpha = 0.55f), az.entre(0.5f, 1.1f), en)
        }
    }

    /** Lo que hay en un sitio. */
    private fun DrawScope.cosa(v: VistaCirculo, c: Cosa, w: V3, semilla: Int) {
        when (c) {
            Cosa.CUENCO -> vasija(v, w, listOf(0f to 0.05f, 0.04f to 0.075f, 0.06f to 0.08f), lerp(ColorCirculo.BARRO_COCIDO, ColorCirculo.BARRO, 0.3f), boca = lerp(ColorCirculo.BARRO, ColorCirculo.HOLLIN, 0.4f))
            Cosa.MANTO -> mantoDoblado(v, w, if (semilla % 3 == 0) ColorCirculo.MANTO_ROJO else if (semilla % 3 == 1) ColorCirculo.MANTO_PARDO else lerp(ColorCirculo.LINO, ColorCirculo.MANTO_PARDO, 0.3f))
            Cosa.ODRE -> odre(v, w)
            Cosa.MADEJAS -> madejas(v, w, CirculoArcontes.madejasDeshechas(v.m))
            Cosa.COJIN -> mantoDoblado(v, w + V3(0f, 0.05f, 0f), lerp(ColorCirculo.MANTO_ROJO, ColorCirculo.MANTO_PARDO, 0.5f), grande = true)
            Cosa.PALO -> {
                val a = CamCirculo.p(w + V3(-0.25f, 0.01f, 0.1f)); val b = CamCirculo.p(w + V3(0.25f, 0.01f, -0.06f))
                drawLine(v.c(w, ColorCirculo.VIGA, ARRIBA), a, b, 1.2f, StrokeCap.Round)
            }
        }
    }

    /** Un manto doblado (o el cojín de Ismael): un bulto blando con su pliegue. */
    private fun DrawScope.mantoDoblado(v: VistaCirculo, w: V3, propio: Color, grande: Boolean = false) {
        val r = if (grande) 0.2f else 0.15f
        vasija(v, w, listOf(0f to r, 0.05f to r * 1.02f, 0.09f to r * 0.9f, 0.12f to r * 0.55f), propio)
        val k = CamCirculo.k(w); val p = CamCirculo.p(w + V3(0f, 0.08f, 0f))
        drawLine(lerp(v.c(w, propio, ARRIBA), ColorCirculo.HOLLIN, 0.45f), p - Offset(r * k * 0.7f, 0f), p + Offset(r * k * 0.6f, 0.6f), 0.7f)
    }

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
            repeat(7) {
                val a = CamCirculo.p(w + V3(az.entre(-0.1f, 0.1f), 0.03f, az.entre(-0.05f, 0.05f)))
                val b = CamCirculo.p(w + V3(az.entre(-0.7f, -0.2f), 0.004f, az.entre(-0.1f, 0.5f)))
                val m = Offset((a.x + b.x) / 2f + az.entre(-6f, 6f), (a.y + b.y) / 2f + az.entre(-2f, 3f))
                drawPath(TrazoArcontes.suave(listOf(a, m, b)), v.c(w, ColorCirculo.MANTO_AZUL, ARRIBA), style = Stroke(0.6f))
            }
        }
    }

    /** Lo de nuestro sitio: el zurrón del viaje, las noches que vuelve; y la tabla con las hojas, desde que lee él. */
    private fun DrawScope.nuestroSitio(v: VistaCirculo) {
        if (CirculoArcontes.zurron(v.m)) {
            vasija(v, ZURRON, listOf(0f to 0.14f, 0.1f to 0.13f, 0.15f to 0.08f), lerp(ColorCirculo.CUERO, ColorCirculo.MANTO_PARDO, 0.3f))
            val a = CamCirculo.p(ZURRON + V3(-0.12f, 0.12f, 0f)); val b = CamCirculo.p(ZURRON + V3(0.3f, 0.004f, 0.25f))
            drawPath(TrazoArcontes.suave(listOf(a, Offset((a.x + b.x) / 2f, maxOf(a.y, b.y) + 3f), b)), v.c(ZURRON, ColorCirculo.CUERO, ARRIBA), style = Stroke(1f))
        }
        with(ObjetosCirculo) { objetos(v) }
    }

    // ---------------------------------------------------------------- La lámpara

    /** La lámpara, el cuenco de taparla, la aceitera y, si las hay, las hojas. */
    private fun DrawScope.lamparaYLoSuyo(v: VistaCirculo) {
        val hojas = CirculoArcontes.hojas(v.m)
        if (hojas == CirculoArcontes.Hojas.EXTENDIDAS) hojasExtendidas(v)
        else if (hojas != CirculoArcontes.Hojas.NINGUNA) tablaConHojas(v, tabla(v.m), hojas)
        vasija(v, ACEITERA, listOf(0f to 0.035f, 0.05f to 0.05f, 0.1f to 0.035f, 0.15f to 0.02f, 0.17f to 0.025f), ColorCirculo.BARRO_COCIDO, boca = ColorCirculo.HOLLIN)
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
                vasija(v, CUENCO_DE_TAPAR, listOf(0f to 0.05f, 0.04f to 0.08f, 0.06f to 0.085f), lerp(ColorCirculo.BARRO_COCIDO, ColorCirculo.BARRO, 0.3f), boca = lerp(ColorCirculo.BARRO, ColorCirculo.HOLLIN, 0.3f))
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
        val cuantas = when (h) { CirculoArcontes.Hojas.POCAS -> 2; CirculoArcontes.Hojas.VARIAS -> 5; else -> 3 }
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
        for (i in 0 until 6) {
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
 * - Los **chicos** van en nuestra estera, junto a la lámpara: el centro de lo que apoya es [SOPORTE] (en metros del cuarto;
 *   en el lienzo, hacia x 170, y 250). [escala] 1 son 30 unidades por metro (el cuarto pasa la suya, unas 4,1 ahí).
 * - Los **grandes** ([ObjetosArcontes.GRANDES]) van de pie delante del poyo, a la derecha: pisan en [PIE_GRANDE] y se
 *   arriman a [APOYO_GRANDE]. Devuelven una [io.github.ruddy2003.vestigium.ui.escenas.paisaje.Cosa]; el cuarto le tumba la
 *   sombra de la lámpara.
 * - **Lo que ya está en el cuarto** ([YA_EN_EL_CUARTO]): la lámpara, el cesto y la red; y las hojas, desde `hojas_29`. Ese
 *   día no se pinta otro. A diferencia de la orilla, aquí no están el cuchillo, las ánforas, la sal, los plomos ni la barca:
 *   esos días el objeto sí sale en el cuarto.
 */
internal object ObjetosCirculo {
    val SOPORTE = V3(2.95f, 0f, 2.4f)
    val PIE_GRANDE = V3(4.3f, 0f, 0.6f)
    val APOYO_GRANDE = V3(4.3f, CosasCirculo.POYO_ALTO, CosasCirculo.POYO_FONDO)

    val YA_EN_EL_CUARTO = setOf("lampara", "cesto", "red")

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
