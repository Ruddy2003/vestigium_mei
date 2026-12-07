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

/**
 * Las dos herramientas largas de Ruth, recostadas en la lámina: la azada (la hoja de una pala vieja, cortada y afilada, en
 * un mango de sauce) y la escopeta de dos cañones, vieja, con su trapo. Las llama [GrandesColonos].
 */
internal object HerramientasColonos {
    private val C = ColorColonos
    private val O = ColorObjColonos

    private fun punto(a: V3, b: V3) = a.x * b.x + a.y * b.y + a.z * b.z

    // ---------------------------------------------------------------- La azada

    /** Hacia dónde sale la hoja de la azada desde la punta del mango: hacia la esquina, contra lo claro de la plaza. */
    private val HACIA = V3(0.2f, 0f, 1f)

    /** Los ejes de la azada: el mango (de la punta al pie), hacia dónde va la hoja y su ancho. */
    private class Ejes(val pie: V3, val punta: V3, val h: V3, val n: V3, val d: V3, val w: V3)

    private fun ejes(pie: V3, puntaEnPared: V3): Ejes {
        val punta = V3(puntaEnPared.x + 0.1f, puntaEnPared.y - 0.03f, puntaEnPared.z)
        val h = unidad(pie - punta)
        val n = unidad(HACIA - h * punto(HACIA, h))
        val d = unidad(h * 0.42f + n * 0.91f)
        return Ejes(pie, punta, h, n, d, unidad(cruz(h, n)))
    }

    /**
     * La azada, de pie, con la hoja arriba: el mango de sauce (torcido, con sus nudos y restos de corteza) y la hoja de una
     * pala vieja, cortada a lo ancho y afilada a piedra (el filo claro), con su cubo doblado y clavado; en la hoja, los tres
     * dueños grabados con un clavo: tres grupos de rayas que no son letras **[Diseño propio]**.
     */
    fun azada(v: VistaObjColonos, apoyo: Pair<V3, V3>): Cosa {
        val e = ejes(apoyo.first, apoyo.second)
        val hoja = hojaDeAzada(e)
        val mango = mangoDeSauce(e)
        val forma = poligono(envolvente((mango + hoja).map { v.q(it) }))
        return Cosa(forma, v.q(e.pie)) {
            sombraDePalo(v, listOf(e.pie, e.punta), 0.017f)
            sombraDeCara(v, hoja, 0.45f)
            contacto(v, e.pie.x, e.pie.z, 0.03f, 0.03f, 0.5f)
            nieveAlPie(v, e.pie.x, e.pie.z, 0.04f, 0.04f)
            pintaMango(v, e, mango)
            pintaHoja(v, e, hoja)
        }
    }

    /**
     * Las cuatro esquinas de la hoja (los hombros, junto al cubo, y las dos del filo): una cuarta más grande de lo que sería,
     * para que se lea a tamaño de teléfono **[Diseño propio]**.
     */
    private fun hojaDeAzada(e: Ejes): List<V3> {
        val b0 = cuello(e).last()
        return listOf(b0.mas(e.w, -0.1f), b0.mas(e.w, 0.1f), b0.mas(e.d, 0.24f).mas(e.w, 0.125f), b0.mas(e.d, 0.24f).mas(e.w, -0.125f))
    }

    /** El cuello de cisne de la azada: sale del cubo hacia arriba y se dobla hacia donde va la hoja. */
    private fun cuello(e: Ejes): List<V3> =
        listOf(e.punta, e.punta.mas(e.h, -0.035f).mas(e.n, 0.012f), e.punta.mas(e.h, -0.042f).mas(e.n, 0.045f), e.punta.mas(e.h, -0.02f).mas(e.n, 0.075f))

    /** El eje del mango, torcido: del pie a la punta, con su vaivén. */
    private fun mangoDeSauce(e: Ejes): List<V3> {
        val lado = unidad(cruz(e.h, e.w))
        return (0..10).map { i -> val s = i / 10f; lerp3(e.pie, e.punta, s).mas(e.w, 0.009f * sin(s * 7.5f)).mas(lado, 0.006f * sin(s * 5f + 1f)) }
    }

    private fun DrawScope.pintaMango(v: VistaObjColonos, e: Ejes, mango: List<V3>) {
        tubo(v, mango, 0.017f, O.SAUCE)
        tubo(v, mango.subList(4, 8), 0.0165f, lerp(O.SAUCE, C.CAL, 0.22f))
        for ((a, b) in listOf(1 to 2, 8 to 9)) tubo(v, mango.subList(a, b + 1), 0.0174f, O.CORTEZA, cap = StrokeCap.Butt)
        val nudos = listOf(0.18f, 0.47f, 0.71f)
        for ((i, s) in nudos.withIndex()) {
            val c = lerp3(mango[(s * 10).toInt()], mango[(s * 10).toInt() + 1], s * 10f - (s * 10).toInt())
            val fuera = unidad(v.ojo - c)
            drawPath(ovalo(v, c.mas(fuera, 0.014f), e.h * 0.012f, unidad(cruz(e.h, fuera)) * 0.008f, 10), v.c(lerp(O.CORTEZA, C.NEGRA, 0.35f), fuera.x, fuera.y, fuera.z))
            if (i == 1) tubo(v, listOf(c, c.mas(e.w, 0.03f).mas(e.h, -0.012f)), 0.006f, O.CORTEZA)
        }
        for (i in 0 until 8) {
            val c = lerp3(e.pie, e.punta, 0.08f + 0.11f * i); val fuera = unidad(v.ojo - c); val lado = unidad(cruz(e.h, fuera))
            trazo(v, listOf(c.mas(lado, -0.015f).mas(fuera, 0.012f), c.mas(lado, 0.015f).mas(fuera, 0.012f).mas(e.h, -0.03f)), v.c(lerp(O.SAUCE, C.TABLA_OSC, 0.5f), fuera.x, fuera.y, fuera.z).a(0.45f), (0.0028f * v.k).coerceAtLeast(0.35f))
        }
    }

    /** La hoja: el cubo doblado con su clavo, la chapa abombada (dos luces), el óxido, el filo claro y los tres dueños. */
    private fun DrawScope.pintaHoja(v: VistaObjColonos, e: Ejes, hoja: List<V3>) {
        tubo(v, listOf(e.punta.mas(e.h, 0.1f), e.punta.mas(e.h, 0.01f)), 0.02f, lerp(O.HIERRO, C.OXIDO, 0.3f), brillo = 0.3f)
        tubo(v, cuello(e), 0.009f, lerp(O.HIERRO, C.OXIDO, 0.2f), brillo = 0.5f)
        drawCircle(v.c(O.FILO, 0.5f, 0.5f, -0.7f), (0.006f * v.k).coerceAtLeast(0.5f), v.q(e.punta.mas(e.h, 0.06f).mas(unidad(v.ojo - e.punta), 0.02f)))
        val n = normalDe(v, hoja[0], hoja[1], hoja[2])
        val medio0 = lerp3(hoja[0], hoja[1], 0.5f).mas(n, -0.012f); val medio1 = lerp3(hoja[3], hoja[2], 0.5f).mas(n, -0.016f)
        for ((mitad, giro) in listOf(listOf(hoja[0], medio0, medio1, hoja[3]) to -0.35f, listOf(medio0, hoja[1], hoja[2], medio1) to 0.35f)) {
            val nn = unidad(n.mas(e.w, giro))
            drawPath(poligono(mitad.map { v.q(it) }), v.c(lerp(lerp(O.HIERRO, C.LAMINA, 0.4f), C.OXIDO, 0.24f), nn.x, nn.y, nn.z))
        }
        val ox = lerp(C.OXIDO, C.TABLA_OSC, 0.15f)
        for ((u, w, r) in listOf(Triple(0.15f, -0.4f, 0.03f), Triple(0.3f, 0.5f, 0.022f), Triple(0.55f, -0.75f, 0.018f))) {
            val c = lerp3(lerp3(hoja[0], hoja[3], u), lerp3(hoja[1], hoja[2], u), 0.5f + w * 0.5f).mas(n, 0.002f)
            drawPath(ovalo(v, c, e.w * r, e.d * (r * 0.7f), 10), v.c(ox, n.x, n.y, n.z).a(0.7f))
        }
        trazo(v, listOf(hoja[3], hoja[2]), v.c(O.FILO, n.x + e.d.x, n.y + e.d.y, n.z + e.d.z), (0.009f * v.k).coerceAtLeast(0.8f))
        trazo(v, listOf(hoja[3].mas(e.d, -0.012f), hoja[2].mas(e.d, -0.012f)), v.c(lerp(O.FILO, O.HIERRO, 0.4f), n.x, n.y, n.z), (0.005f * v.k).coerceAtLeast(0.5f))
        tresDuenos(v, e, hoja, n)
    }

    /**
     * Los tres dueños: tres manchas de rayitas hechas con un clavo, cada una de otra mano (cortas, sueltas, sin cruzarse);
     * ninguna es una letra **[Diseño propio]**.
     */
    private fun DrawScope.tresDuenos(v: VistaObjColonos, e: Ejes, hoja: List<V3>, n: V3) {
        val raya = v.c(lerp(O.FILO, C.CAL, 0.1f), n.x, n.y, n.z).a(0.55f)
        val ancho = (0.0022f * v.k).coerceAtLeast(0.3f)
        fun en(u: Float, w: Float) = lerp3(lerp3(hoja[0], hoja[3], u), lerp3(hoja[1], hoja[2], u), w).mas(n, 0.003f)
        for ((g, centro) in listOf(0.22f, 0.5f, 0.78f).withIndex()) for (k in 0 until 5) {
            val u = 0.38f + 0.05f * k + 0.02f * ((g + k) % 2); val w = centro - 0.07f + 0.035f * ((k * (g + 2)) % 4)
            val du = 0.03f * cos(1.3f * k + g * 0.9f); val dw = 0.05f * sin(1.3f * k + g * 0.9f)
            trazo(v, listOf(en(u, w), en(u + du, w + dw)), raya, ancho)
        }
    }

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
