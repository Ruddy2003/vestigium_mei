package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.bloque
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.brillo
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.contacto
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.luzEn
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.mas
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.nevado
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.nieveAlPie
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.ovalo
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.sombraEnElSuelo
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.torno
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.trazo
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.tubo
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.unidad
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Los objetos chicos de Ruth, en el extremo derecho del escalón: la radio, la lata, el martillo y el farol (aquí) y la
 * mazorca y la revista ([ChicosColonos2]) y la cantimplora, la garrafa y la manta ([ChicosColonos3]). Cada uno va más
 * grande que el de verdad (lo dice su llamada) para que se lea a tamaño de teléfono **[Diseño propio]**. Se pintan con la
 * cámara y la luz de su sitio
 * ([VistaObjColonos]): el origen es el punto del tablón; x, hacia fuera de la pared; z, hacia la esquina.
 */
internal object ChicosColonos {
    private val C = ColorColonos
    private val O = ColorObjColonos
    private val ARRIBA = V3(0f, 1f, 0f)

    /** El chico [id]; [encendido] (0 a 1), cuánto arde el farol. */
    fun DrawScope.chico(id: String, v: VistaObjColonos, encendido: Float) {
        when (id) {
            "radio" -> radio(v.agrandada(1.3f))
            "lata" -> lata(v.agrandada(1.9f))
            "martillo" -> martillo(v.agrandada(1.85f))
            "farol" -> farol(v.agrandada(1.9f), encendido)
            "mazorca" -> with(ChicosColonos2) { mazorca(v.agrandada(1.3f)) }
            "revista" -> with(ChicosColonos2) { revista(v.agrandada(1.4f)) }
            "cantimplora" -> with(ChicosColonos3) { cantimplora(v.agrandada(1.75f)) }
            "garrafa" -> with(ChicosColonos3) { garrafa(v.agrandada(1.05f)) }
            "manta" -> with(ChicosColonos3) { manta(v.agrandada(1.2f)) }
        }
    }

    /** Lo que asienta un chico: su sombra en el tablón, la de contacto y, si hay nieve, el reborde donde se hunde. */
    internal fun DrawScope.asiento(v: VistaObjColonos, cx: Float, cz: Float, rx: Float, rz: Float, puntos: List<V3>) {
        if (puntos.isNotEmpty()) sombraEnElSuelo(v, puntos)
        contacto(v, cx, cz, rx, rz)
        nieveAlPie(v, cx, cz, rx, rz)
    }

    /** El ángulo (en el suelo) hacia quien mira desde ([cx], [cz]). */
    internal fun haciaElOjo(v: VistaObjColonos, cx: Float, cz: Float): Float = atan2(v.ojo.z - cz, v.ojo.x - cx)

    // ---------------------------------------------------------------- La radio

    /**
     * La radio: la caja gris, con la rejilla del altavoz, cuatro perillas de colores y formas distintos (cada una de otro
     * aparato), un remiendo de lámina remachado, la manivela en el costado, la antena de tramos y el cable al generador.
     * Sin cuadrante ni números.
     */
    private fun DrawScope.radio(v: VistaObjColonos) {
        val m = Marco(V3(0f, 0f, 0f), -22f)
        val w = 0.26f; val h = 0.17f; val d = 0.11f
        val o = m.en(-w / 2f, 0f, -d / 2f)
        val ea = m.dir(w, 0f, 0f); val ey = V3(0f, h, 0f); val eb = m.dir(0f, 0f, d)
        asiento(v, 0f, 0f, 0.16f, 0.08f, listOf(o, o + ea, o + eb, o + ea + eb).flatMap { listOf(it, it + ey) })
        cable(v, m, d)
        bloque(v, o, ea, ey, eb, O.GRIS_RADIO, lerp(O.GRIS_RADIO, C.CAL, 0.12f))
        trazo(v, listOf(m.en(-w / 2f, h, -d / 2f), m.en(w / 2f, h, -d / 2f), m.en(w / 2f, h, d / 2f)), v.c(lerp(O.GRIS_RADIO, C.CAL, 0.4f), 0f, 1f, -1f), 0.004f * v.k)
        rejilla(v, m, d)
        for (k in PERILLAS.indices) perilla(v, m, d, k)
        remiendo(v, m, w, d)
        manivela(v, m, w, d)
        antena(v, m, w, h, d)
        nevado(v, m.en(0f, h + 0.003f, 0f), w * 0.42f, d * 0.4f)
    }

    private fun DrawScope.rejilla(v: VistaObjColonos, m: Marco, d: Float) {
        val f = { x: Float, y: Float -> m.en(x, y, -d / 2f - 0.002f) }
        val fr = m.frente
        drawPath(poligono(listOf(f(-0.116f, 0.022f), f(-0.012f, 0.022f), f(-0.012f, 0.148f), f(-0.116f, 0.148f)).map { v.q(it) }), v.c(lerp(O.GRIS_RADIO, C.NEGRA, 0.55f), fr.x, fr.y, fr.z))
        val claro = v.c(lerp(O.GRIS_RADIO, C.CAL, 0.1f), fr.x, 0.2f, fr.z)
        for (i in 0 until 7) { val y = 0.034f + 0.0172f * i; trazo(v, listOf(f(-0.108f, y), f(-0.02f, y)), claro, 0.007f * v.k) }
        trazo(v, listOf(f(-0.116f, 0.022f), f(-0.012f, 0.022f), f(-0.012f, 0.148f), f(-0.116f, 0.148f), f(-0.116f, 0.022f)), v.c(lerp(O.GRIS_RADIO, C.CAL, 0.3f), fr.x, 0.4f, fr.z), 0.004f * v.k)
    }

    /** Las perillas (x, alto, radio, color, si tiene pico): de cuatro aparatos muertos. */
    private val PERILLAS = listOf(
        Perilla(0.032f, 0.11f, 0.025f, C.LADRILLO, false, 0.6f),
        Perilla(0.092f, 0.118f, 0.016f, lerp(C.AZUL, C.CAL, 0.12f), false, -1.2f),
        Perilla(0.034f, 0.047f, 0.017f, lerp(C.CAL, C.ESPIGA, 0.35f), true, 2.2f),
        Perilla(0.094f, 0.05f, 0.021f, lerp(C.NEGRA, C.OXIDO, 0.25f), false, -0.3f),
    )

    private class Perilla(val x: Float, val y: Float, val r: Float, val color: Color, val pico: Boolean, val giro: Float)

    private fun DrawScope.perilla(v: VistaObjColonos, m: Marco, d: Float, k: Int) {
        val p = PERILLAS[k]; val fr = m.frente
        val base = m.en(p.x, p.y, -d / 2f - 0.002f); val cara = base.mas(fr, 0.014f)
        val u = m.a * p.r; val w = ARRIBA * p.r
        drawPath(poligono(envolvente((0 until 12).flatMap { j -> val t = (2.0 * PI * j / 12).toFloat(); listOf(v.q(base.mas(u, cos(t)).mas(w, sin(t))), v.q(cara.mas(u, cos(t)).mas(w, sin(t)))) })), v.c(lerp(p.color, C.NEGRA, 0.25f), m.a.x, 0.3f, m.a.z))
        drawPath(ovalo(v, cara, u * 0.92f, w * 0.92f), v.c(p.color, fr.x, 0.35f, fr.z))
        val dir = m.a * cos(p.giro) + ARRIBA * sin(p.giro)
        if (p.pico) drawPath(poligono(v.q(cara.mas(dir, p.r * 1.6f)), v.q(cara.mas(m.a * -sin(p.giro) + ARRIBA * cos(p.giro), p.r * 0.45f)), v.q(cara.mas(dir, -p.r * 0.5f)), v.q(cara.mas(m.a * sin(p.giro) + ARRIBA * -cos(p.giro), p.r * 0.45f))), v.c(p.color, fr.x, 0.5f, fr.z))
        trazo(v, listOf(cara, cara.mas(dir, p.r * 0.85f)), v.c(lerp(p.color, C.NEGRA, 0.6f), fr.x, 0f, fr.z), 0.004f * v.k)
        brillo(v, v.q(cara.mas(m.a, -p.r * 0.35f).mas(ARRIBA, p.r * 0.4f)), p.r * 0.25f * v.k, p.r * 0.18f * v.k, 0.5f)
    }

    /** Un remiendo de lámina oxidada, remachado en la esquina de abajo, que dobla al costado. */
    private fun DrawScope.remiendo(v: VistaObjColonos, m: Marco, w: Float, d: Float) {
        val fr = m.frente; val lam = lerp(C.LAMINA, C.OXIDO, 0.55f)
        val f = { x: Float, y: Float -> m.en(x, y, -d / 2f - 0.003f) }
        drawPath(poligono(listOf(f(0.062f, 0.004f), f(w / 2f + 0.001f, 0.004f), f(w / 2f + 0.001f, 0.027f), f(0.066f, 0.03f)).map { v.q(it) }), v.c(lam, fr.x, 0.1f, fr.z))
        drawPath(poligono(listOf(m.en(w / 2f + 0.003f, 0.004f, -d / 2f), m.en(w / 2f + 0.003f, 0.004f, -0.012f), m.en(w / 2f + 0.003f, 0.025f, -0.016f), m.en(w / 2f + 0.003f, 0.027f, -d / 2f)).map { v.q(it) }), v.c(lam, m.a.x, 0.1f, m.a.z))
        for (x in listOf(0.07f, 0.096f, 0.12f)) for (y in listOf(0.01f, 0.022f)) drawCircle(v.c(lerp(C.LAMINA, C.CAL, 0.3f), fr.x, 0.6f, fr.z), (0.0035f * v.k).coerceAtLeast(0.35f), v.q(f(x, y)))
    }

    /** La manivela del costado: el cubo, el brazo de hierro y el puño de madera. */
    private fun DrawScope.manivela(v: VistaObjColonos, m: Marco, w: Float, d: Float) {
        val cubo = m.en(w / 2f + 0.004f, 0.088f, 0.004f)
        drawPath(ovalo(v, cubo, m.b * 0.02f, ARRIBA * 0.02f), v.c(lerp(O.HIERRO, O.GRIS_RADIO, 0.3f), m.a.x, 0f, m.a.z))
        val codo = cubo.mas(ARRIBA, -0.058f).mas(m.b, -0.034f).mas(m.a, 0.01f)
        tubo(v, listOf(cubo.mas(m.a, 0.008f), codo), 0.0055f, O.HIERRO, brillo = 0.6f)
        tubo(v, listOf(codo, codo.mas(m.a, 0.042f).mas(ARRIBA, 0.004f)), 0.0095f, O.NOGAL)
        drawCircle(v.c(O.FILO, m.a.x, 0.5f, m.a.z), (0.006f * v.k).coerceAtLeast(0.4f), v.q(cubo.mas(m.a, 0.006f)))
    }

    /** La antena de tres tramos, inclinada, con su bolita. */
    private fun DrawScope.antena(v: VistaObjColonos, m: Marco, w: Float, h: Float, d: Float) {
        val pie = m.en(w / 2f - 0.03f, h, d / 2f - 0.025f)
        val dir = unidad(m.dir(-0.42f, 1f, 0.08f))
        bloque(v, pie.mas(m.a, -0.012f).mas(m.b, -0.01f), m.a * 0.024f, ARRIBA * 0.012f, m.b * 0.02f, O.HIERRO)
        var a = pie.mas(ARRIBA, 0.01f)
        for ((largo, r) in listOf(0.12f to 0.0055f, 0.11f to 0.004f, 0.1f to 0.003f)) { val b = a.mas(dir, largo); tubo(v, listOf(a, b), r, O.FILO, brillo = 0.8f); a = b }
        drawCircle(v.c(O.FILO, -0.3f, 0.6f, -0.6f), (0.007f * v.k).coerceAtLeast(0.6f), v.q(a))
    }

    /** El cable negro que sale de atrás y se enrosca en el tablón, con su clavija (va al generador cuando hay). */
    private fun DrawScope.cable(v: VistaObjColonos, m: Marco, d: Float) {
        val pts = listOf(m.en(0.09f, 0.03f, d / 2f - 0.004f), m.en(0.12f, 0.006f, d / 2f + 0.03f), m.en(0.17f, 0.005f, d / 2f + 0.02f), m.en(0.18f, 0.005f, -0.01f), m.en(0.155f, 0.005f, -0.05f))
        tubo(v, pts, 0.0045f, lerp(C.NEGRA, C.QUEMADO, 0.4f), brillo = 0.3f)
        val fin = pts.last(); val dir = unidad(fin - pts[pts.size - 2])
        bloque(v, fin.mas(m.a, -0.008f), dir * 0.022f, ARRIBA * 0.012f, m.a * 0.016f, lerp(C.NEGRA, C.LAMINA, 0.2f))
    }

    // ---------------------------------------------------------------- La lata

    /**
     * La lata sin etiqueta, abierta a cuchillo (la tapa doblada hacia atrás, el filo dentado), con costillas, una abolladura
     * y óxido: de maceta, con una mata de chile.
     */
    private fun DrawScope.lata(v: VistaObjColonos) {
        val r = 0.042f; val h = 0.11f
        val ang = haciaElOjo(v, 0f, 0f)
        asiento(v, 0f, 0f, r, r, (0 until 12).flatMap { j -> val t = (2.0 * PI * j / 12).toFloat(); listOf(V3(r * cos(t), 0f, r * sin(t)), V3(r * cos(t), h, r * sin(t))) })
        tapaDoblada(v, r, h, ang)
        torno(v, 0f, 0f, listOf(0f to r * 0.96f, 0.005f to r, h - 0.004f to r, h to r * 0.985f), O.ALUMINIO, tapa = null, n = 22)
        costillas(v, r, ang)
        oxidoDeLata(v, r, h, ang)
        abolladura(v, r, ang)
        val boca = ovalo(v, V3(0f, h, 0f), V3(r * 0.985f, 0f, 0f), V3(0f, 0f, r * 0.985f), 22)
        drawPath(boca, v.c(lerp(O.ALUMINIO, C.NEGRA, 0.45f), -0.5f, 0.2f, 0.8f))
        clipPath(boca) { drawPath(ovalo(v, V3(0f, h - 0.012f, 0f), V3(r, 0f, 0f), V3(0f, 0f, r), 22), v.c(lerp(C.NEGRA, C.TIERRA, 0.3f), 0f, 1f, 0f)) }
        drawPath(boca, v.c(lerp(O.FILO, C.CAL, 0.2f), 0f, 1f, -0.4f), style = androidx.compose.ui.graphics.drawscope.Stroke((0.004f * v.k).coerceAtLeast(0.5f)))
        mataDeChile(v, V3(0f, h - 0.012f, 0f))
    }

    /** La tapa, cortada a medias y doblada hacia atrás, con el filo dentado. */
    private fun DrawScope.tapaDoblada(v: VistaObjColonos, r: Float, h: Float, ang: Float) {
        val atras = ang + PI.toFloat()
        val bisagra = V3(r * 0.92f * cos(atras), h, r * 0.92f * sin(atras))
        val tangente = V3(-sin(atras), 0f, cos(atras)); val adentro = V3(-cos(atras), 0f, -sin(atras))
        val giro = 1.95f
        val w = adentro * cos(giro) + ARRIBA * sin(giro)
        val centro = bisagra.mas(w, r * 0.95f)
        val pts = (0 until 24).map { j -> val t = (2.0 * PI * j / 24).toFloat(); val rr = r * 0.95f * (if (j % 2 == 0) 1f else 0.93f); centro.mas(tangente, rr * cos(t)).mas(w, rr * sin(t)) }
        val n = TrazoColonosObj.cruz(tangente, w)
        drawPath(poligono(pts.map { v.q(it) }), v.c(lerp(O.ALUMINIO, C.CAL, 0.15f), -n.x, -n.y, -n.z))
        drawPath(ovalo(v, centro, tangente * (r * 0.6f), w * (r * 0.6f)), v.c(O.ALUMINIO, -n.x, -n.y, -n.z).a(0.5f), style = androidx.compose.ui.graphics.drawscope.Stroke(0.5f))
    }

    /** Las costillas de la lata: arcos del lado que se ve, con su raya clara. */
    private fun DrawScope.costillas(v: VistaObjColonos, r: Float, ang: Float) {
        for (y in listOf(0.026f, 0.044f, 0.062f, 0.08f, 0.096f)) {
            val arco = (0..10).map { j -> val t = ang - 1.35f + 2.7f * j / 10f; V3(r * 1.002f * cos(t), y, r * 1.002f * sin(t)) }
            trazo(v, arco, v.c(lerp(O.ALUMINIO, C.NEGRA, 0.35f), -0.5f, -0.5f, 0.5f).a(0.55f), 0.0028f * v.k)
            trazo(v, arco.map { it.mas(ARRIBA, 0.0035f) }, v.c(lerp(O.ALUMINIO, C.CAL, 0.3f), 0f, 0.6f, -0.5f).a(0.5f), 0.0022f * v.k)
        }
    }

    /** La abolladura: un hundido en sombra con el borde de la luz, como lo deja un golpe. */
    private fun DrawScope.abolladura(v: VistaObjColonos, r: Float, ang: Float) {
        val fi = ang + 0.42f; val yc = 0.058f
        val borde = (0 until 16).map { j -> val t = (2.0 * PI * j / 16).toFloat(); val a = fi + 0.3f * cos(t); V3(r * 1.002f * cos(a), yc + 0.02f * sin(t), r * 1.002f * sin(a)) }
        val n = V3(cos(fi), 0f, sin(fi))
        drawPath(poligono(borde.map { v.q(it) }), v.c(lerp(O.ALUMINIO, C.NEGRA, 0.3f), n.x, n.y, n.z).a(0.45f))
        val claro = if (v.luzLocal.x * sin(fi) - v.luzLocal.z * cos(fi) > 0f) borde.subList(0, 9) else borde.subList(8, 16) + borde[0]
        trazo(v, claro.subList(2, claro.size - 2), v.c(lerp(O.ALUMINIO, C.CAL, 0.35f), n.x, 0.5f, n.z).a(0.6f), 0.0035f * v.k)
    }

    /** El óxido: manchas abajo, donde se moja, y chorreones que bajan del filo. */
    private fun DrawScope.oxidoDeLata(v: VistaObjColonos, r: Float, h: Float, ang: Float) {
        val ox = lerp(C.OXIDO, C.TABLA_OSC, 0.2f)
        for ((da, alto) in listOf(-0.75f to 0.016f, -0.15f to 0.01f, 0.55f to 0.022f, 1.05f to 0.014f)) {
            val t = ang + da; val c = V3(r * 1.003f * cos(t), alto, r * 1.003f * sin(t))
            drawPath(ovalo(v, c, V3(-sin(t), 0f, cos(t)) * (0.016f + alto * 0.5f), V3(0f, alto * 0.9f, 0f), 12), v.c(ox, cos(t), 0f, sin(t)).a(0.6f))
        }
        for (da in listOf(-0.4f, 0.25f, 0.6f)) { val t = ang + da; trazo(v, listOf(V3(r * 1.004f * cos(t), h - 0.003f, r * 1.004f * sin(t)), V3(r * 1.004f * cos(t + 0.03f), h - 0.035f - 0.02f * da, r * 1.004f * sin(t + 0.03f))), v.c(ox, cos(t), 0f, sin(t)).a(0.6f), 0.004f * v.k) }
    }

    /** La mata de chile: tallo, hojas y unos chiles colgando, rojos y verdes. */
    private fun DrawScope.mataDeChile(v: VistaObjColonos, raiz: V3) {
        val m = Marco(raiz)
        val tallo = C.MAIZ
        val ramas = listOf(listOf(m.en(0f, 0f, 0f), m.en(0.004f, 0.06f, 0f), m.en(-0.01f, 0.12f, 0f)), listOf(m.en(0.003f, 0.045f, 0f), m.en(0.04f, 0.085f, -0.005f)), listOf(m.en(0.002f, 0.07f, 0f), m.en(-0.045f, 0.1f, 0.006f)), listOf(m.en(0f, 0.03f, 0f), m.en(-0.03f, 0.055f, -0.01f)))
        for (rama in ramas) tubo(v, rama, 0.0028f, lerp(tallo, C.TABLA_OSC, 0.2f))
        val hojas = listOf(-0.012f to 0.125f, 0.045f to 0.09f, -0.05f to 0.105f, -0.034f to 0.058f, 0.02f to 0.11f, 0.008f to 0.07f, -0.02f to 0.088f, 0.06f to 0.075f, -0.062f to 0.088f)
        for ((i, h) in hojas.withIndex()) {
            val c = m.en(h.first, h.second, if (i % 2 == 0) -0.006f else 0.006f)
            val ang = 0.9f * sin(i * 2.3f) + (if (h.first < 0f) 0.6f else -0.6f)
            val u = m.a * (0.022f * cos(ang)) + ARRIBA * (0.022f * sin(ang)); val w = m.a * (-0.0085f * sin(ang)) + ARRIBA * (0.0085f * cos(ang))
            val tono = lerp(O.HOJA_VERDE, if (i % 3 == 0) C.ESPIGA else C.MAIZ, 0.2f)
            drawPath(ovalo(v, c, u, w, 12), v.c(tono, m.frente.x + 0.3f * sin(i * 1.3f), 0.5f + 0.3f * cos(i * 1.7f), m.frente.z))
        }
        val rojo = lerp(C.LADRILLO, C.BOMBILLA, 0.2f)
        for ((i, f) in listOf(0.038f to 0.072f, -0.044f to 0.086f, 0.012f to 0.054f, -0.022f to 0.044f).withIndex()) {
            val c = m.en(f.first, f.second, -0.012f)
            val color = if (i == 2) lerp(C.MAIZ, O.HOJA_VERDE, 0.4f) else rojo
            val s1 = if (i % 2 == 0) 1f else -1f
            tubo(v, listOf(c, c.mas(ARRIBA, -0.016f).mas(m.a, 0.003f * s1), c.mas(ARRIBA, -0.03f).mas(m.a, 0.008f * s1)), 0.0042f, color, brillo = 0.6f)
            tubo(v, listOf(c.mas(ARRIBA, 0.004f), c), 0.002f, C.MAIZ)
        }
    }

    // ---------------------------------------------------------------- El martillo y su frasco

    /**
     * El martillo hecho de dos: la cabeza de uno y el mango de otro, más grueso, rebajado a cuchillo, con la cuña en la punta
     * y el alambre que aprieta, recostado en el frasco de los clavos torcidos (los que se enderezan en la piedra).
     */
    private fun DrawScope.martillo(v: VistaObjColonos) {
        val m = Marco(V3(0f, 0f, 0f))
        val jarro = m.en(-0.07f, 0f, 0.025f); val rj = 0.047f; val hj = 0.15f
        val pie = m.en(0.065f, 0f, -0.035f); val roce = m.en(-0.03f, hj + 0.004f, -0.01f)
        val dir = unidad(roce - pie); val ojo = pie.mas(dir, 0.31f)
        val sombra = listOf(jarro.mas(m.a, -rj), jarro.mas(m.a, rj).mas(ARRIBA, hj), jarro.mas(m.a, -rj).mas(ARRIBA, hj), pie, ojo.mas(m.a, 0.07f), ojo.mas(m.a, -0.07f))
        asiento(v, -0.01f, 0f, 0.1f, 0.06f, sombra)
        frasco(v, jarro, rj, hj)
        mango(v, m, pie, ojo, dir)
        cabeza(v, m, ojo, dir)
    }

    /** El frasco de cristal con los clavos torcidos: el fondo, los clavos, el cristal de delante con su brillo. */
    private fun DrawScope.frasco(v: VistaObjColonos, c: V3, r: Float, h: Float) {
        val perfil = listOf(0f to r * 0.95f, 0.006f to r, h - 0.018f to r, h - 0.01f to r * 0.86f, h to r * 0.86f)
        val fondo = lerp(O.CRISTAL, C.NEGRA, 0.38f)
        val silueta = torno(v, c.x, c.z, perfil, fondo, tapa = null, n = 16)
        clipPath(silueta) {
            for (i in 0 until 9) {
                val x = -0.032f + 0.008f * i; val inclina = 0.012f * sin(i * 2.1f)
                val base = V3(c.x + x * 0.85f, 0.008f + 0.05f * ((i * 7) % 3) / 3f, c.z + 0.012f * cos(i * 1.7f))
                val codo = base.mas(V3(inclina, 0.055f + 0.01f * (i % 3), 0f)); val punta = codo.mas(V3(0.022f * sin(i * 1.3f + 1f), 0.035f + 0.012f * (i % 2), 0.01f))
                trazo(v, listOf(base, codo, punta), v.c(lerp(O.HIERRO, C.OXIDO, 0.25f * (i % 3)), 0.4f, 0.5f, -0.6f), (0.0042f * v.k).coerceAtLeast(0.55f))
            }
        }
        for (i in 0 until 4) {
            val x = -0.02f + 0.014f * i
            trazo(v, listOf(V3(c.x + x, h - 0.03f, c.z - 0.01f), V3(c.x + x + 0.01f * sin(i * 2f), h + 0.03f + 0.01f * (i % 2), c.z - 0.012f), V3(c.x + x + 0.02f * sin(i * 2f), h + 0.042f, c.z)), v.c(O.HIERRO, 0.4f, 0.6f, -0.6f), (0.0042f * v.k).coerceAtLeast(0.55f))
        }
        drawPath(silueta, v.c(O.CRISTAL, 0.5f, 0.3f, -0.8f).a(0.22f))
        val ang = haciaElOjo(v, c.x, c.z) + 0.55f
        trazo(v, listOf(V3(c.x + r * cos(ang), 0.02f, c.z + r * sin(ang)), V3(c.x + r * cos(ang), h - 0.025f, c.z + r * sin(ang))), Color.White.a(0.45f * (1f - 0.5f * v.noche)), 0.007f * v.k)
        drawPath(ovalo(v, V3(c.x, h, c.z), V3(r * 0.86f, 0f, 0f), V3(0f, 0f, r * 0.86f)), v.c(lerp(O.CRISTAL, C.CAL, 0.4f), 0f, 1f, -0.5f), style = androidx.compose.ui.graphics.drawscope.Stroke((0.005f * v.k).coerceAtLeast(0.5f)))
    }

    /** El mango: de otra madera, más grueso que el ojo, rebajado arriba y apretado con alambre. */
    private fun DrawScope.mango(v: VistaObjColonos, m: Marco, pie: V3, ojo: V3, dir: V3) {
        val cuello = ojo.mas(dir, -0.05f)
        tubo(v, listOf(pie, pie.mas(dir, 0.12f), cuello), 0.0145f, O.NOGAL)
        tubo(v, listOf(cuello, ojo.mas(dir, 0.026f)), 0.0095f, lerp(O.NOGAL, C.PINO, 0.35f))
        drawPath(ovalo(v, pie.mas(dir, 0.16f).mas(m.frente, 0.012f), dir * 0.012f, m.a * 0.005f, 10), v.c(lerp(O.NOGAL, C.NEGRA, 0.4f), m.frente.x, 0f, m.frente.z))
        val lado = unidad(TrazoColonosObj.cruz(dir, m.frente))
        val alambre = lerp(C.LAMINA, C.CAL, 0.25f)
        for (i in 0 until 5) {
            val c = cuello.mas(dir, -0.004f + 0.0075f * i)
            trazo(v, listOf(c.mas(lado, -0.0125f).mas(dir, -0.002f), c.mas(m.frente, 0.01f), c.mas(lado, 0.0125f).mas(dir, 0.002f)), v.c(alambre, m.frente.x, 0.4f, m.frente.z), (0.0034f * v.k).coerceAtLeast(0.5f))
        }
    }

    /** La cabeza: la boca a un lado, la uña curva al otro, el ojo con la punta del mango y la cuña asomando. */
    private fun DrawScope.cabeza(v: VistaObjColonos, m: Marco, ojo: V3, dir: V3) {
        val lado = unidad(TrazoColonosObj.cruz(dir, m.frente)).let { if (v.q(ojo.mas(it, 0.05f)).x > v.q(ojo).x) it else it * -1f }
        val f = { p: Float, h: Float, z: Float -> ojo.mas(lado, p).mas(dir, h).mas(m.frente, z) }
        val perfil = listOf(0.06f to 0.017f, 0.044f to 0.017f, 0.04f to 0.012f, 0.016f to 0.012f, 0.014f to 0.02f, -0.016f to 0.02f, -0.022f to 0.016f, -0.045f to 0.004f, -0.064f to -0.022f, -0.06f to -0.026f, -0.042f to -0.008f, -0.02f to -0.016f, -0.016f to -0.02f, 0.014f to -0.02f, 0.016f to -0.012f, 0.04f to -0.012f, 0.044f to -0.017f, 0.06f to -0.017f)
        val grueso = 0.026f
        drawPath(poligono(perfil.map { (p, h) -> v.q(f(p, h, -grueso / 2f)) }), v.c(lerp(O.HIERRO, C.NEGRA, 0.2f), dir.x, dir.y, dir.z))
        drawPath(poligono(perfil.map { (p, h) -> v.q(f(p, h, grueso / 2f)) }), v.c(O.HIERRO, m.frente.x, 0.2f, m.frente.z))
        trazo(v, perfil.subList(0, 9).map { (p, h) -> f(p, h, grueso / 2f) }, v.c(lerp(O.HIERRO, O.FILO, 0.55f), dir.x, dir.y + 0.5f, dir.z), 0.004f * v.k)
        drawPath(poligono(listOf(f(0.06f, 0.017f, grueso / 2f), f(0.06f, -0.017f, grueso / 2f), f(0.062f, -0.016f, -grueso / 2f), f(0.062f, 0.016f, -grueso / 2f)).map { v.q(it) }), v.c(O.FILO, lado.x, lado.y, lado.z))
        for ((p, h) in listOf(-0.004f to 0.01f, 0.03f to -0.005f, -0.03f to -0.004f)) drawCircle(v.c(lerp(C.OXIDO, O.HIERRO, 0.3f), m.frente.x, 0f, m.frente.z).a(0.8f), 0.0045f * v.k, v.q(f(p, h, grueso / 2f + 0.001f)))
        val punta = ojo.mas(dir, 0.021f)
        drawPath(ovalo(v, punta, lado * 0.011f, m.frente * 0.012f, 10), v.c(lerp(C.PINO, C.CAL, 0.2f), dir.x, dir.y, dir.z))
        trazo(v, listOf(punta.mas(lado, -0.009f).mas(m.frente, 0.004f), punta.mas(lado, 0.009f).mas(m.frente, -0.004f)), v.c(O.FILO, dir.x, dir.y, dir.z), 0.0045f * v.k)
        trazo(v, listOf(punta.mas(lado, -0.004f), punta.mas(lado, -0.002f).mas(dir, 0.006f)), v.c(O.FILO, dir.x, dir.y, dir.z), 0.0035f * v.k)
    }

    // ---------------------------------------------------------------- El farol

    /**
     * El farol: un frasco de cristal con la mecha de trapo metida en la grasa, colgado de un alambre con su asa. De día,
     * apagado (el cristal tiznado arriba, la mecha negra); de noche arde: la llama, el cristal que brilla, un halo corto,
     * el charco de luz amarilla en el tablón y la puerta alumbrada a su lado; no llega lejos.
     */
    private fun DrawScope.farol(v0: VistaObjColonos, encendido: Float) {
        val v = if (encendido > 0f) v0.con(v0.p.con(maxOf(v0.p.calida, 0.75f * encendido))) else v0
        val r = 0.04f; val h = 0.125f; val c = V3(0f, 0f, 0f)
        asiento(v, 0f, 0f, r, r, (0 until 10).flatMap { j -> val t = (2.0 * PI * j / 10).toFloat(); listOf(V3(r * cos(t), 0f, r * sin(t)), V3(r * cos(t), h, r * sin(t))) })
        if (encendido > 0f) luzDelFarol(v, h, encendido)
        val perfil = listOf(0f to r * 0.94f, 0.006f to r, 0.088f to r, 0.104f to r * 0.78f, 0.11f to r * 0.72f, h to r * 0.74f)
        val silueta = torno(v, c.x, c.z, perfil, lerp(O.CRISTAL, C.NEGRA, 0.3f), tapa = null, n = 16)
        clipPath(silueta) { dentroDelFarol(v, r, h, encendido) }
        drawPath(silueta, v.c(O.CRISTAL, 0.5f, 0.3f, -0.8f).a(0.2f))
        if (encendido > 0f) drawPath(silueta, lerp(C.BOMBILLA, C.LUMBRE, 0.3f).a(0.35f * encendido), blendMode = androidx.compose.ui.graphics.BlendMode.Plus)
        val ang = haciaElOjo(v, 0f, 0f) + 0.6f
        trazo(v, listOf(V3(r * cos(ang), 0.016f, r * sin(ang)), V3(r * cos(ang), 0.084f, r * sin(ang))), Color.White.a(0.5f * (1f - 0.5f * v.noche) + 0.3f * encendido), 0.008f * v.k)
        asaDeAlambre(v, r, h)
    }

    /** Lo de dentro del frasco: la grasa, la mecha de trapo, el tizne de arriba y, encendido, la llama. */
    private fun DrawScope.dentroDelFarol(v: VistaObjColonos, r: Float, h: Float, encendido: Float) {
        torno(v, 0f, 0f, listOf(0.004f to r * 0.95f, 0.04f to r * 0.95f), O.GRASA, tapa = lerp(O.GRASA, C.CAL, 0.15f), n = 14)
        val m = Marco(V3(0f, 0.04f, 0f))
        tubo(v, listOf(m.en(0.004f, -0.004f, 0f), m.en(-0.002f, 0.022f, 0f), m.en(0.003f, 0.042f, 0f)), 0.0055f, O.TRAPO)
        tubo(v, listOf(m.en(-0.002f, 0.034f, 0f), m.en(0.003f, 0.047f, 0f)), 0.005f, lerp(C.QUEMADO, C.NEGRA, 0.3f))
        val tizne = lerp(C.QUEMADO, C.NEGRA, 0.2f)
        for (i in 0 until 3) drawPath(ovalo(v, V3(0f, h - 0.004f - 0.008f * i, 0f), V3(r * 1.1f, 0f, 0f), V3(0f, 0.012f + 0.004f * i, r * 1.1f), 14), tizne.a(0.32f - 0.08f * i))
        if (encendido > 0f) llama(v, m.en(0.003f, 0.05f, 0f), encendido)
    }

    /** La llama: una gota amarilla con el corazón claro, un poco inclinada. */
    private fun DrawScope.llama(v: VistaObjColonos, base: V3, encendido: Float) {
        val b = v.q(base); val alto = 0.042f * v.k * (0.7f + 0.3f * encendido); val ancho = 0.013f * v.k
        val gota = Path().apply {
            moveTo(b.x, b.y + ancho * 0.3f)
            cubicTo(b.x - ancho, b.y, b.x - ancho * 0.5f, b.y - alto * 0.55f, b.x + ancho * 0.15f, b.y - alto)
            cubicTo(b.x + ancho * 0.6f, b.y - alto * 0.5f, b.x + ancho, b.y, b.x, b.y + ancho * 0.3f)
            close()
        }
        drawPath(gota, C.LUMBRE.a(0.95f * encendido))
        drawOval(O.LLAMA.a(encendido), Offset(b.x - ancho * 0.32f, b.y - alto * 0.5f), androidx.compose.ui.geometry.Size(ancho * 0.64f, alto * 0.5f))
    }

    /** El alambre: una vuelta al cuello y el asa en arco, para colgarlo. */
    private fun DrawScope.asaDeAlambre(v: VistaObjColonos, r: Float, h: Float) {
        val alambre = lerp(O.HIERRO, C.LAMINA, 0.3f)
        val ang = haciaElOjo(v, 0f, 0f)
        val cuello = (0..10).map { j -> val t = ang - 1.6f + 3.2f * j / 10f; V3(r * 0.76f * cos(t), 0.107f, r * 0.76f * sin(t)) }
        trazo(v, cuello, v.c(alambre, cos(ang), 0.3f, sin(ang)), (0.004f * v.k).coerceAtLeast(0.5f))
        val m = Marco(V3(0f, 0f, 0f))
        val asa = listOf(m.en(-r * 0.78f, 0.107f, 0f), m.en(-r * 0.9f, h + 0.05f, 0f), m.en(-0.012f, h + 0.09f, 0.002f), m.en(0.012f, h + 0.09f, 0.002f), m.en(r * 0.9f, h + 0.05f, 0f), m.en(r * 0.78f, 0.107f, 0f))
        tubo(v, asa, 0.0022f, alambre, brillo = 0.5f)
    }

    /**
     * La luz del farol encendido: el charco amarillo en el tablón, la puerta alumbrada a su lado y un halo corto. Todo se
     * suma a lo que hay, y se apaga pronto: no llega lejos **[Diseño propio]**.
     */
    private fun DrawScope.luzDelFarol(v: VistaObjColonos, h: Float, encendido: Float) {
        val amarillo = lerp(C.BOMBILLA, C.LUMBRE, 0.25f)
        val pie = v.q(0f, 0.002f, 0f)
        val rx = (v.q(0.16f, 0f, 0f) - v.q(-0.16f, 0f, 0f)).getDistance() / 2f
        luzEn(pie, rx * 1.6f, rx * 0.5f, amarillo, 0.5f * encendido)
        val pared = -0.24f / v.tam
        val enLaPared = v.q(pared, 0.09f, 0.01f)
        luzEn(enLaPared, 0.09f * v.k, 0.2f * v.k, amarillo, 0.42f * encendido)
        val flama = v.q(0f, 0.1f, 0f)
        luzEn(flama, 0.16f * v.k, 0.16f * v.k, lerp(C.BOMBILLA, Color.White, 0.1f), 0.38f * encendido)
    }
}
