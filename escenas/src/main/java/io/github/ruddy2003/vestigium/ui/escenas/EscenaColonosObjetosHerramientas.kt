package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.GrandesColonos.sombraDeCara
import io.github.ruddy2003.vestigium.ui.escenas.GrandesColonos.sombraDePalo
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.contacto
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.cruz
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.lerp3
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.mas
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.nieveAlPie
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.normalDe
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.ovalo
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.trazo
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.tubo
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.unidad
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Cosa
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Las dos herramientas largas de Ruth, recostadas en la lámina: la azada (la hoja de una pala vieja, cortada y afilada, en
 * un mango de sauce), con la hoja en la tierra, y la escopeta de dos cañones, vieja, con su trapo. Las llama [GrandesColonos]
 * (desde la ronda de exteriores, «la lámina» es el poste del alero y «la tierra», el tablón: ver su comentario).
 */
internal object HerramientasColonos {
    private val C = ColorColonos
    private val O = ColorObjColonos

    private fun punto(a: V3, b: V3) = a.x * b.x + a.y * b.y + a.z * b.z

    // ---------------------------------------------------------------- La azada

    /** El ángulo entre la hoja y el mango: 68°, el de una azada (menos de recto). */
    private const val ANGULO = 1.187f

    /**
     * Cuánto se ladea la hoja alrededor del mango (15°): recargada, la azada se fue un poco de lado, y la hoja enseña más su
     * cara a quien mira **[Diseño propio]**.
     */
    private const val GIRO = 0.262f

    /**
     * Cuánto más grande va la hoja (con su cuello) que la de las medidas de abajo, que ya son una cuarta más que las de una
     * azada de verdad: en total, casi el doble, para que la hoja se lea a tamaño de teléfono **[Diseño propio]**.
     */
    private const val HOJA = 1.5f

    /** Lo que mide el mango, del cubo a la punta. */
    private const val LARGO = 1.37f

    /**
     * Dónde queda el fin del mango antes de asentar la hoja: a medio metro del poste del alero, en el tablón y delante del
     * bidón, sin tocarlo (ronda de exteriores). La punta toca el poste.
     */
    private val FIN = V3(0.38f, 0.08f, -0.1f)

    /** Cuánto se hunde la hoja en la nieve pisada del hoyo, en el encierro (algo más de la tercera parte de lo que levanta). */
    private const val HUNDIDA = 0.055f

    /**
     * Los ejes de la azada: el [fin] del mango (donde entra en el cubo) y su [punta] (en la lámina); [g], a lo largo del
     * mango hacia el fin; [n], hacia donde sale el cuello; [d], hacia donde va la hoja, y [w], su ancho.
     */
    private class Ejes(val fin: V3, val punta: V3, val g: V3, val n: V3, val d: V3, val w: V3)

    private fun ejes(fin: V3, punta: V3): Ejes {
        val cuerpo = unidad(punta - fin)
        val abajo = V3(0f, -1f, 0f)
        val n0 = unidad(abajo - cuerpo * punto(abajo, cuerpo))
        val n = unidad(n0 * cos(GIRO) + cruz(cuerpo, n0) * sin(GIRO))
        val d = unidad(cuerpo * cos(ANGULO) + n * sin(ANGULO))
        return Ejes(fin, punta, cuerpo * -1f, n, d, unidad(cruz(cuerpo, n)))
    }

    /**
     * La azada asentada: el mango, de [LARGO], del [FIN] a la lámina; la hoja, bajo el mango, hacia la pared, y todo bajado
     * hasta que lo más bajo de la hoja (el filo) toca la tierra o, en el encierro, se hunde [HUNDIDA] en la nieve.
     */
    private fun asentada(encierro: Boolean): Ejes {
        val x = GrandesColonos.PARED + 0.025f; val z = 0.04f
        val dx = FIN.x - x; val dz = FIN.z - z
        val e = ejes(FIN, V3(x, FIN.y + sqrt((LARGO * LARGO - dx * dx - dz * dz).coerceAtLeast(0.1f)), z))
        val baja = V3(0f, -(hojaDeAzada(e) + cuello(e)).minOf { it.y } - (if (encierro) HUNDIDA else 0f), 0f)
        return ejes(e.fin + baja, e.punta + baja)
    }

    /**
     * La azada, con la hoja abajo, en la tierra, y el mango de sauce subiendo en diagonal hasta recostarse en la lámina: la
     * hoja de una pala vieja, cortada a lo ancho y afilada a piedra (el filo claro), en ángulo con el mango y apoyada en su
     * filo, como se deja una azada; se le ve la cara, con el óxido y los tres dueños grabados con un clavo (tres grupos de
     * rayas que no son letras) **[Diseño propio]**. Lleva su cubo doblado en cuello de cisne y clavado. En el encierro, la
     * hoja se hunde a medias en la nieve pisada del hoyo, con su reborde.
     */
    fun azada(v: VistaObjColonos, encierro: Boolean): Cosa {
        val e = asentada(encierro)
        val hoja = hojaDeAzada(e)
        val vista = sobreLaNieve(hoja)
        val mango = mangoDeSauce(e)
        val forma = poligono(envolvente((mango + vista).map { v.q(it) }))
        val centro = (hoja[0] + hoja[1] + hoja[2] + hoja[3]) * 0.25f
        return Cosa(forma, v.q(V3(centro.x, 0f, centro.z))) {
            sombraDePalo(v, listOf(e.fin, e.punta), 0.017f)
            sombraDeCara(v, vista, 0.45f)
            if (!encierro) {
                contacto(v, centro.x, centro.z, 0.2f, 0.16f, 0.4f)
                nieveAlPie(v, centro.x, centro.z, 0.18f, 0.14f)
            }
            pintaMango(v, e, mango)
            pintaHoja(v, e, hoja)
            if (encierro) reborde(v, hoja)
        }
    }

    /**
     * Las cuatro esquinas de la hoja (los hombros, junto al cuello, y las dos del filo), [HOJA] veces una hoja de 0,2 m en
     * los hombros, 0,25 m en el filo y 0,24 m de largo.
     */
    private fun hojaDeAzada(e: Ejes): List<V3> {
        val b0 = cuello(e).last()
        val l = 0.24f * HOJA; val h = 0.1f * HOJA; val f = 0.125f * HOJA
        return listOf(b0.mas(e.w, -h), b0.mas(e.w, h), b0.mas(e.d, l).mas(e.w, f), b0.mas(e.d, l).mas(e.w, -f))
    }

    /** El cuello de cisne de la azada: sale del cubo, pasado el fin del mango, y se dobla hacia donde va la hoja. */
    private fun cuello(e: Ejes): List<V3> {
        val s = HOJA
        return listOf(e.fin, e.fin.mas(e.g, 0.035f * s).mas(e.n, 0.012f * s), e.fin.mas(e.g, 0.042f * s).mas(e.n, 0.045f * s), e.fin.mas(e.g, 0.02f * s).mas(e.n, 0.075f * s))
    }

    /** El eje del mango, torcido: de la punta (en la lámina) al fin (en el cubo), con su vaivén. */
    private fun mangoDeSauce(e: Ejes): List<V3> {
        val lado = unidad(cruz(e.g, e.w))
        return (0..10).map { i -> val s = i / 10f; lerp3(e.punta, e.fin, s).mas(e.w, 0.009f * sin(s * 7.5f)).mas(lado, 0.006f * sin(s * 5f + 1f)) }
    }

    /** Lo de una cara (sus puntos, en orden) que queda por encima de la nieve o de la tierra (y ≥ 0). */
    private fun sobreLaNieve(cara: List<V3>): List<V3> {
        val r = ArrayList<V3>()
        for (i in cara.indices) {
            val a = cara[i]; val b = cara[(i + 1) % cara.size]
            if (a.y >= SUELO) r += a
            if ((a.y >= SUELO) != (b.y >= SUELO)) r += lerp3(a, b, (a.y - SUELO) / (a.y - b.y))
        }
        return r
    }

    /** Un poco por debajo de cero, para que lo que apenas toca la tierra no se corte. */
    private const val SUELO = -0.001f

    /** Lo de un tramo que queda por encima de la nieve, o null si queda todo debajo. */
    private fun tramo(a: V3, b: V3): List<V3>? {
        if (a.y < SUELO && b.y < SUELO) return null
        if (a.y >= SUELO && b.y >= SUELO) return listOf(a, b)
        val x = lerp3(a, b, (a.y - SUELO) / (a.y - b.y))
        return if (a.y >= SUELO) listOf(a, x) else listOf(x, b)
    }

    /** Una cara de la hoja, sin lo que queda bajo la nieve. */
    private fun DrawScope.caraSobre(v: VistaObjColonos, puntos: List<V3>, color: Color) {
        val vista = sobreLaNieve(puntos)
        if (vista.size >= 3) drawPath(poligono(vista.map { v.q(it) }), color)
    }

    private fun DrawScope.pintaMango(v: VistaObjColonos, e: Ejes, mango: List<V3>) {
        tubo(v, mango, 0.017f, O.SAUCE)
        tubo(v, mango.subList(4, 8), 0.0165f, lerp(O.SAUCE, C.CAL, 0.22f))
        for ((a, b) in listOf(1 to 2, 8 to 9)) tubo(v, mango.subList(a, b + 1), 0.0174f, O.CORTEZA, cap = StrokeCap.Butt)
        val nudos = listOf(0.18f, 0.47f, 0.71f)
        for ((i, s) in nudos.withIndex()) {
            val c = lerp3(mango[(s * 10).toInt()], mango[(s * 10).toInt() + 1], s * 10f - (s * 10).toInt())
            val fuera = unidad(v.ojo - c)
            drawPath(ovalo(v, c.mas(fuera, 0.014f), e.g * 0.012f, unidad(cruz(e.g, fuera)) * 0.008f, 10), v.c(lerp(O.CORTEZA, C.NEGRA, 0.35f), fuera.x, fuera.y, fuera.z))
            if (i == 1) tubo(v, listOf(c, c.mas(e.w, 0.03f).mas(e.g, 0.012f)), 0.006f, O.CORTEZA)
        }
        for (i in 0 until 8) {
            val c = lerp3(e.punta, e.fin, 0.08f + 0.11f * i); val fuera = unidad(v.ojo - c); val lado = unidad(cruz(e.g, fuera))
            trazo(v, listOf(c.mas(lado, -0.015f).mas(fuera, 0.012f), c.mas(lado, 0.015f).mas(fuera, 0.012f).mas(e.g, 0.03f)), v.c(lerp(O.SAUCE, C.TABLA_OSC, 0.5f), fuera.x, fuera.y, fuera.z).a(0.45f), (0.0028f * v.k).coerceAtLeast(0.35f))
        }
    }

    /**
     * El hierro de la hoja: oscuro y oxidado, y con la luz a medias (el hierro viejo no se aclara al sol como la tierra),
     * para que acostada, mirando al cielo, no se pierda en la tierra clara; el filo, en cambio, va claro.
     */
    private val CHAPA = lerp(O.HIERRO, C.OXIDO, 0.42f)

    /** La hoja: el cubo doblado con su clavo, la chapa abombada (dos luces), el óxido, el filo claro y los tres dueños. */
    private fun DrawScope.pintaHoja(v: VistaObjColonos, e: Ejes, hoja: List<V3>) {
        tubo(v, listOf(e.fin.mas(e.g, -0.1f), e.fin.mas(e.g, -0.01f)), 0.021f, lerp(O.HIERRO, C.OXIDO, 0.3f), brillo = 0.3f)
        tubo(v, cuello(e), 0.011f, lerp(O.HIERRO, C.OXIDO, 0.2f), brillo = 0.5f)
        drawCircle(v.c(O.FILO, 0.5f, 0.5f, -0.7f), (0.006f * v.k).coerceAtLeast(0.5f), v.q(e.fin.mas(e.g, -0.06f).mas(unidad(v.ojo - e.fin), 0.02f)))
        val n = normalDe(v, hoja[0], hoja[1], hoja[2])
        val medio0 = lerp3(hoja[0], hoja[1], 0.5f).mas(n, -0.015f); val medio1 = lerp3(hoja[3], hoja[2], 0.5f).mas(n, -0.02f)
        for ((mitad, giro) in listOf(listOf(hoja[0], medio0, medio1, hoja[3]) to -0.35f, listOf(medio0, hoja[1], hoja[2], medio1) to 0.35f)) {
            val nn = unidad(n.mas(e.w, giro))
            caraSobre(v, mitad, v.p.por(CHAPA, v.t(nn.x, nn.y, nn.z) * 0.55f))
        }
        val ox = lerp(C.OXIDO, C.TABLA_OSC, 0.15f)
        for ((u, w, r) in listOf(Triple(0.15f, -0.4f, 0.045f), Triple(0.3f, 0.5f, 0.033f), Triple(0.55f, -0.75f, 0.027f))) {
            val c = lerp3(lerp3(hoja[0], hoja[3], u), lerp3(hoja[1], hoja[2], u), 0.5f + w * 0.5f).mas(n, 0.002f)
            if (c.y > r) drawPath(ovalo(v, c, e.w * r, e.d * (r * 0.7f), 10), v.c(ox, n.x, n.y, n.z).a(0.7f))
        }
        tramo(hoja[3], hoja[2])?.let { trazo(v, it, v.c(O.FILO, n.x + e.d.x, n.y + e.d.y, n.z + e.d.z), (0.012f * v.k).coerceAtLeast(0.8f)) }
        tramo(hoja[3].mas(e.d, -0.016f), hoja[2].mas(e.d, -0.016f))?.let { trazo(v, it, v.c(lerp(O.FILO, O.HIERRO, 0.4f), n.x, n.y, n.z), (0.006f * v.k).coerceAtLeast(0.5f)) }
        tresDuenos(v, hoja, n)
    }

    /**
     * Los tres dueños: tres manchas de rayitas hechas con un clavo, cada una de otra mano (cortas, sueltas, sin cruzarse);
     * ninguna es una letra **[Diseño propio]**. Van en la mitad de la hoja que da al cuello, para que en el encierro no las
     * tape la nieve.
     */
    private fun DrawScope.tresDuenos(v: VistaObjColonos, hoja: List<V3>, n: V3) {
        val raya = v.c(lerp(O.FILO, C.CAL, 0.1f), n.x, n.y, n.z).a(0.6f)
        val ancho = (0.0026f * v.k).coerceAtLeast(0.3f)
        fun en(u: Float, w: Float) = lerp3(lerp3(hoja[0], hoja[3], u), lerp3(hoja[1], hoja[2], u), w).mas(n, 0.003f)
        for ((g, centro) in listOf(0.22f, 0.5f, 0.78f).withIndex()) for (k in 0 until 5) {
            val u = 0.17f + 0.05f * k + 0.02f * ((g + k) % 2); val w = centro - 0.07f + 0.035f * ((k * (g + 2)) % 4)
            val du = 0.03f * cos(1.3f * k + g * 0.9f); val dw = 0.05f * sin(1.3f * k + g * 0.9f)
            val a = en(u, w); val b = en(u + du, w + dw)
            if (a.y > 0.004f && b.y > 0.004f) trazo(v, listOf(a, b), raya, ancho)
        }
    }

    /**
     * El reborde de nieve donde la hoja se hunde en el encierro: la nieve pisada que se levantó a lo largo del corte, del
     * tono del piso del hoyo, con su canto claro, la sombra fría pegada a la chapa y unos terrones encima de la hoja.
     */
    private fun DrawScope.reborde(v: VistaObjColonos, hoja: List<V3>) {
        val corte = ArrayList<V3>()
        for (i in hoja.indices) {
            val a = hoja[i]; val b = hoja[(i + 1) % hoja.size]
            if ((a.y >= 0f) != (b.y >= 0f)) corte += lerp3(a, b, a.y / (a.y - b.y))
        }
        if (corte.size < 2) return
        val a = corte[0]; val b = corte[1]
        val c = lerp3(a, b, 0.5f)
        val largo = unidad(b - a) * (sqrt((b.x - a.x) * (b.x - a.x) + (b.z - a.z) * (b.z - a.z)) * 0.5f + 0.04f)
        var hacia = unidad(cruz(V3(0f, 1f, 0f), b - a))
        if (punto(hacia, v.ojo - c) < 0f) hacia = hacia * -1f
        val piso = v.c(lerp(C.NIEVE_SOMBRA, C.NIEVE, 0.7f), 0f, 1f, 0f)
        val frente = 0.05f
        trazo(v, listOf(a.mas(hacia, frente).mas(V3(0f, 0.01f, 0f)), b.mas(hacia, frente).mas(V3(0f, 0.01f, 0f))), v.c(lerp(C.NIEVE_SOMBRA, C.NEGRA, 0.15f), 0f, 0.3f, 0f).a(0.55f), (0.02f * v.k).coerceAtLeast(0.8f))
        val lomo = (0 until 16).map { j -> val t = 2f * PI_F * j / 16f; v.q(c.mas(largo, cos(t)).mas(hacia, frente * sin(t)).mas(V3(0f, 0.02f * maxOf(0f, sin(t + 0.6f)), 0f))) }
        drawPath(poligono(lomo), piso)
        val canto = (1..9).map { j -> val t = PI_F * j / 10f; c.mas(largo, -cos(t) * 0.9f).mas(hacia, frente * 0.6f * sin(t)).mas(V3(0f, 0.02f, 0f)) }
        trazo(v, canto, lerp(piso, Color.White, 0.45f).a(0.85f), (0.01f * v.k).coerceAtLeast(0.6f))
        for ((s, r) in listOf(0.2f to 0.02f, 0.55f to 0.015f, 0.8f to 0.018f)) {
            val t = lerp3(a, b, s).mas(hacia, frente + r).mas(V3(0f, 0.01f + r * 0.6f, 0f))
            drawPath(ovalo(v, t, unidad(b - a) * r, V3(0f, r * 0.7f, 0f), 8), lerp(piso, Color.White, 0.25f))
        }
    }

    private const val PI_F = 3.14159265f

    // ---------------------------------------------------------------- La escopeta

    /** Los ejes de la escopeta: a lo largo (de la culata a la boca), su arriba (el de los martillos) y su costado. */
    private class Arma(val base: V3, val g: V3, val up: V3, val n: V3) {
        fun p(u: Float, h: Float, s: Float = 0f) = base.mas(g, u).mas(up, h).mas(n, s)
    }

    private fun arma(v: VistaObjColonos, pie: V3, punta: V3): Arma {
        val g = unidad(punta - pie)
        val fr = Marco(V3(0f, 0f, 0f)).frente
        val n0 = unidad(fr - g * punto(fr, g))
        var up0 = unidad(cruz(g, n0)); if (up0.x < 0f) up0 = up0 * -1f
        val fi = 0.45f
        val up = unidad(up0 * cos(fi) + n0 * sin(fi)); val n = unidad(n0 * cos(fi) - up0 * sin(fi))
        val nn = if (v.seVe(pie.x, 0.5f, pie.z, n.x, n.y, n.z)) n else n * -1f
        return Arma(pie.mas(up, 0.1f).mas(g, -0.01f), g, up, nn)
    }

    /** La culata vista de lado (a lo largo, alto): con su caída, la garganta delgada y el talón. */
    private val CULATA = listOf(0f to -0.045f, 0.2f to -0.03f, 0.29f to -0.016f, 0.335f to -0.004f, 0.335f to -0.04f, 0.27f to -0.052f, 0.12f to -0.118f, 0.005f to -0.165f)
    private val CAJON = listOf(0.33f to 0.006f, 0.43f to 0.006f, 0.43f to -0.028f, 0.405f to -0.04f, 0.33f to -0.042f)
    private val GUARDAMANO = listOf(0.43f to -0.008f, 0.6f to -0.008f, 0.625f to -0.018f, 0.6f to -0.033f, 0.43f to -0.035f)

    /**
     * La escopeta de dos cañones, de pie con la boca arriba, recostada en la lámina, vista un poco desde su lomo para que se
     * vean los dos cañones: la culata gastada y amarrada con alambre, los dos martillos, el guardamonte, el trapo amarrado a
     * los cañones con la punta colgando, el óxido. Una herramienta vieja, no un arma en posición **[Diseño propio]**.
     */
    fun escopeta(v: VistaObjColonos, apoyo: Pair<V3, V3>): Cosa {
        val a = arma(v, apoyo.first, apoyo.second)
        val silueta = (CULATA + CAJON).map { (u, h) -> a.p(u, h) } + listOf(a.p(1.1f, 0.012f), a.p(1.1f, -0.012f))
        val forma = poligono(envolvente(silueta.map { v.q(it) }))
        return Cosa(forma, v.q(apoyo.first)) {
            sombraDePalo(v, listOf(a.p(0.3f, -0.03f), a.p(1.1f, 0f)), 0.022f)
            sombraDeCara(v, CULATA.map { (u, h) -> a.p(u, h) })
            contacto(v, apoyo.first.x, apoyo.first.z, 0.05f, 0.03f, 0.5f)
            nieveAlPie(v, apoyo.first.x, apoyo.first.z, 0.05f, 0.04f)
            canon(v, a, -0.0105f)
            perfil(v, a, CULATA, O.NOGAL, 0.021f)
            perfil(v, a, CAJON, O.HIERRO, 0.023f)
            perfil(v, a, GUARDAMANO, O.NOGAL, 0.024f)
            canon(v, a, 0.0105f)
            herrajes(v, a)
            gastado(v, a)
            trapoDeEscopeta(v, a)
        }
    }

    /** Una pieza plana de la escopeta ([puntos], a lo largo y de alto), con su grueso: la cara de atrás asoma como canto. */
    private fun DrawScope.perfil(v: VistaObjColonos, a: Arma, puntos: List<Pair<Float, Float>>, color: Color, grueso: Float) {
        val canto = unidad(a.up.mas(a.n, -0.6f))
        drawPath(poligono(puntos.map { (u, h) -> v.q(a.p(u, h, -grueso)) }), v.c(lerp(color, C.NEGRA, 0.15f), canto.x, canto.y, canto.z))
        drawPath(poligono(puntos.map { (u, h) -> v.q(a.p(u, h, grueso)) }), v.c(color, a.n.x, a.n.y, a.n.z))
    }

    /** Un cañón: el tubo de hierro gastado, un poco más angosto en la boca, con su boca oscura. */
    private fun DrawScope.canon(v: VistaObjColonos, a: Arma, s: Float) {
        tubo(v, listOf(a.p(0.42f, 0f, s), a.p(0.8f, 0f, s), a.p(1.1f, 0f, s)), 0.011f, lerp(O.HIERRO, C.AZUL, 0.12f), brillo = 0.75f, cap = StrokeCap.Butt)
        drawPath(ovalo(v, a.p(1.1f, 0f, s), a.up * 0.0085f, a.n * 0.0085f, 10), lerp(C.NEGRA, C.QUEMADO, 0.5f))
        if (s > 0f) for (u in listOf(0.62f, 0.93f, 1.02f)) drawCircle(v.c(C.OXIDO, a.n.x, a.n.y, a.n.z).a(0.7f), (0.0065f * v.k).coerceAtLeast(0.45f), v.q(a.p(u, 0.004f, s + 0.008f)))
    }

    /** Los martillos, el guardamonte con los dos gatillos y la chapa de la culata. */
    private fun DrawScope.herrajes(v: VistaObjColonos, a: Arma) {
        for (s in listOf(-0.01f, 0.01f)) tubo(v, listOf(a.p(0.376f, 0.004f, s), a.p(0.371f, 0.024f, s), a.p(0.357f, 0.036f, s)), 0.0042f, lerp(O.HIERRO, O.FILO, 0.3f), brillo = 0.7f)
        tubo(v, listOf(a.p(0.31f, -0.043f), a.p(0.32f, -0.064f), a.p(0.356f, -0.07f), a.p(0.39f, -0.043f)), 0.0026f, lerp(O.HIERRO, O.FILO, 0.2f), brillo = 0.5f)
        tubo(v, listOf(a.p(0.346f, -0.042f), a.p(0.34f, -0.062f)), 0.0028f, O.FILO)
        tubo(v, listOf(a.p(0.364f, -0.042f), a.p(0.36f, -0.06f)), 0.0028f, O.FILO)
        tubo(v, listOf(a.p(0.004f, -0.047f, 0.012f), a.p(0.006f, -0.163f, 0.012f)), 0.006f, lerp(O.HIERRO, C.NEGRA, 0.3f), cap = StrokeCap.Butt)
        trazo(v, listOf(a.p(0.43f, 0.0105f, 0f), a.p(1.08f, 0.0105f, 0f)), v.c(O.FILO, a.up.x, a.up.y, a.up.z).a(0.7f), (0.003f * v.k).coerceAtLeast(0.4f))
    }

    /** Lo gastado: la madera clara en la garganta y el talón, la grieta y el alambre que la amarra. */
    private fun DrawScope.gastado(v: VistaObjColonos, a: Arma) {
        val clara = lerp(O.NOGAL, C.PINO, 0.45f)
        drawPath(poligono(listOf(a.p(0.22f, -0.03f, 0.022f), a.p(0.31f, -0.012f, 0.022f), a.p(0.3f, -0.03f, 0.022f), a.p(0.24f, -0.05f, 0.022f)).map { v.q(it) }), v.c(clara, a.n.x, a.n.y, a.n.z).a(0.55f))
        drawPath(poligono(listOf(a.p(0.01f, -0.06f, 0.022f), a.p(0.08f, -0.05f, 0.022f), a.p(0.06f, -0.09f, 0.022f), a.p(0.01f, -0.1f, 0.022f)).map { v.q(it) }), v.c(clara, a.n.x, a.n.y, a.n.z).a(0.4f))
        trazo(v, listOf(a.p(0.17f, -0.07f, 0.022f), a.p(0.22f, -0.058f, 0.022f), a.p(0.25f, -0.04f, 0.022f)), v.c(lerp(O.NOGAL, C.NEGRA, 0.6f), a.n.x, a.n.y, a.n.z), (0.003f * v.k).coerceAtLeast(0.4f))
        val alambre = lerp(C.LAMINA, C.CAL, 0.25f)
        for (i in 0 until 5) {
            val u = 0.252f + 0.0075f * i
            val arriba = -0.03f + 0.15f * (u - 0.2f); val abajo = -0.118f + 0.75f * (u - 0.12f)
            trazo(v, listOf(a.p(u, arriba + 0.003f, 0.023f), a.p(u + 0.004f, abajo - 0.003f, 0.023f)), v.c(alambre, a.n.x, a.n.y + 0.3f, a.n.z), (0.0034f * v.k).coerceAtLeast(0.45f))
        }
    }

    /** El trapo amarrado a los cañones, con la punta que cuelga. */
    private fun DrawScope.trapoDeEscopeta(v: VistaObjColonos, a: Arma) {
        val tela = O.TRAPO
        tubo(v, listOf(a.p(0.7f, -0.003f, 0.002f), a.p(0.77f, -0.003f, 0.002f)), 0.026f, tela, cap = StrokeCap.Butt)
        for (u in listOf(0.715f, 0.745f)) trazo(v, listOf(a.p(u, 0.022f, 0.02f), a.p(u + 0.01f, -0.026f, 0.02f)), v.c(lerp(tela, C.NEGRA, 0.35f), a.n.x, a.n.y, a.n.z).a(0.6f), (0.003f * v.k).coerceAtLeast(0.4f))
        val nudo = a.p(0.74f, -0.022f, 0.02f)
        val cuelga = listOf(nudo, nudo.mas(V3(0f, -0.06f, 0f)).mas(a.n, 0.012f), nudo.mas(V3(0f, -0.13f, 0f)).mas(a.n, 0.004f).mas(a.g, -0.012f))
        val q = cuelga.map { v.q(it) }
        val ancho = 0.02f * v.k
        drawPath(poligono(listOf(q[0].copy(x = q[0].x - ancho * 0.5f), q[0].copy(x = q[0].x + ancho * 0.5f), q[1].copy(x = q[1].x + ancho * 0.55f), q[2].copy(x = q[2].x + ancho * 0.6f), q[2].copy(x = q[2].x - ancho * 0.5f), q[1].copy(x = q[1].x - ancho * 0.45f))),
            Brush.horizontalGradient(listOf(v.c(tela, -a.up.x, 0f, -a.up.z), v.c(tela, a.n.x, 0.2f, a.n.z)), q[1].x - ancho * 0.5f, q[1].x + ancho * 0.5f))
        for (i in 0 until 4) { val p = q[2].copy(x = q[2].x - ancho * 0.45f + ancho * 0.3f * i); drawLine(v.c(tela, a.n.x, 0f, a.n.z), p, p.copy(y = p.y + ancho * (0.35f + 0.2f * (i % 2))), (0.003f * v.k).coerceAtLeast(0.4f)) }
    }
}
