package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import io.github.ruddy2003.vestigium.ui.TrazosArcontes
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.muebles.LUZ_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.luzMueble
import io.github.ruddy2003.vestigium.ui.muebles.sombraMueble
import kotlin.math.sin

/**
 * El rincón de la libreta de Arcontes ([MuebleLibretaArcontes]), lo que no cambia con las hojas: la pared de caliza con la mancha
 * del sol (o, de noche, el charco de la lámpara y el violeta de la grieta), el techo de roca que avanza, el nicho tallado con la
 * lámpara herodiana, el poyo de sillares con la tablilla de cera y su punzón, el cálamo y el tintero, el suelo de tierra, el
 * borde de la cueva a la derecha y, delante de todo a la izquierda, el velo de lino recogido de la boca.
 */
internal object RinconLibretaArcontes {
    private val P = PaletaArcontes

    /** Lo de detrás de la jarra: la pared, el techo, la grieta, el nicho, el suelo y el poyo con lo de encima. */
    fun DrawScope.fondo(s: SitioLibretaArcontes, l: LuzLibretaArcontes) {
        pared(s, l)
        techo(s, l)
        grieta(s, l)
        hisopo(s, l)
        nicho(s, l)
        suelo(s, l)
        poyo(s, l)
        tablilla(s, l)
        tintero(s, l)
    }

    /** Lo de delante de la jarra: el velo de la boca a la izquierda y el borde de la cueva a la derecha. */
    fun DrawScope.delante(s: SitioLibretaArcontes, l: LuzLibretaArcontes) {
        borde(s, l)
        velo(s, l)
    }

    // ---------------------------------------------------------------- la pared y el techo

    private fun DrawScope.pared(s: SitioLibretaArcontes, l: LuzLibretaArcontes) {
        val w = s.w; val U = s.U
        val r = Rect(0f, 0f, w, s.suelo + 2f * U)
        if (!l.oscuro) {
            // La caliza con la luz de fondo, de la boca (arriba a la izquierda) a lo hondo; encima, la mancha del sol, la misma
            // piedra un paso más clara y cálida, con su penumbra corta y el borde quebrado.
            val cs = List(6) { i -> val f = i / 5f; l.t(Offset(w * f, r.bottom * f), conSol = false).c(mezclaRapida(P.CALIZA, P.CALIZA_SOMBRA, 0.12f), -0.06f) }
            drawRect(Brush.linearGradient(cs, r.topLeft, r.bottomRight), r.topLeft, r.size)
            val luz = Color(0xFFFFF0CA)
            for (j in 3 downTo 1) drawPath(l.camino(l.manchaPared, 1.8f * j), luz.copy(alpha = 0.1f))
            drawPath(l.camino(l.manchaPared), luz.copy(alpha = 0.58f))
            // El polvo dorado que flota en la luz, poco.
            clipPath(l.camino(l.manchaPared)) {
                val motas = Path(); val chicas = Path()
                for (j in 0 until 26) {
                    val p = Offset(w * (0.12f + 0.5f * azar(4401, j)), U * (20f + 190f * azar(4402, j)))
                    val t = (0.45f + 0.8f * azar(4403, j) * azar(4404, j)) * U
                    (if (j % 3 == 0) motas else chicas).addOval(Rect(p.x - t, p.y - t, p.x + t, p.y + t))
                }
                drawPath(motas, P.SOL.copy(alpha = 0.7f))
                drawPath(chicas, P.ORO.copy(alpha = 0.4f))
            }
        } else {
            // De noche: el charco de la lámpara del nicho en la pared, y lo lejano hundido en el azul violáceo.
            val c = s.llama
            fun k(d: Float) = l.t(Offset(c.x - d * w, c.y), conSol = false).c(P.CALIZA)
            drawRect(Brush.radialGradient(0f to k(0.01f), 0.06f to k(0.06f), 0.14f to k(0.14f), 0.26f to k(0.26f), 0.42f to k(0.42f),
                0.65f to k(0.65f), 1f to k(1f), center = c, radius = w), r.topLeft, r.size)
            // Del otro lado, la grieta tiñe la piedra de blanco violeta: un plano frío que baja hasta el poyo.
            val g = Offset((s.grietaA.x + s.grietaB.x) / 2, (s.grietaA.y + s.grietaB.y) / 2 + 30f * U)
            charcoArcontes(g, 150f * U, P.GRIETA_HALO, 0.85f)
            charcoArcontes(g, 70f * U, mezclaRapida(P.GRIETA_HALO, P.GRIETA, 0.3f), 0.6f)
        }
        with(RocaEstanteArcontes) { textura(r, if (l.oscuro) 0.45f else 0.7f, 23f) }
        // El tizne de tantas noches, encima del nicho.
        val n = s.nicho
        listOf(Triple(6f, 9f, 1f), Triple(16f, 13f, 0.7f), Triple(28f, 16f, 0.45f)).forEach { (dy, rr, f) ->
            val c = Offset(s.llama.x + 1f * U * f, n.top - dy * U + 8f * U)
            drawCircle(Brush.radialGradient(listOf(P.TINTA.copy(alpha = 0.22f * f), P.TINTA.copy(alpha = 0f)), c, rr * U), rr * U, c)
        }
    }

    /** El techo de la cueva: la roca de arriba que avanza, con su canto quebrado y la sombra que echa en la pared. */
    private fun DrawScope.techo(s: SitioLibretaArcontes, l: LuzLibretaArcontes) {
        val w = s.w; val U = s.U
        val n = 16
        val borde = List(n + 1) { k -> Offset(w * k / n, U * (6f + 9f * azar(4410, k) + (if (k in 3..5) 4f else 0f))) }
        val roca = Path().apply {
            moveTo(-1f, -1f); lineTo(w + 1f, -1f)
            for (k in n downTo 0) lineTo(borde[k].x, borde[k].y)
            close()
        }
        val t0 = l.t(Offset(w * 0.3f, 14f * U), conSol = false)
        // La sombra en la pared, debajo del canto: una sola, blanda, que se apaga hacia abajo (sin franjas).
        val sombra = Path().apply {
            moveTo(borde[0].x, borde[0].y)
            for (p in borde) lineTo(p.x + 2f * U, p.y + 16f * U)
            for (k in n downTo 0) lineTo(borde[k].x, borde[k].y)
            close()
        }
        drawPath(sombra, Brush.verticalGradient(listOf(t0.s(0.42f), t0.s(0.12f), t0.s(0f)), 6f * U, 36f * U))
        drawPath(roca, l.aLoAncho(0f, w, 6f * U) { it.c(mezclaRapida(P.CALIZA_SOMBRA, P.ROCA, 0.45f)) })
        clipPath(roca) { with(RocaEstanteArcontes) { textura(Rect(0f, 0f, w, 26f * U), if (l.oscuro) 0.5f else 0.9f, 37f) } }
        val canto = Path().apply { borde.forEachIndexed { i, p -> if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) } }
        drawPath(canto, t0.b(0.3f), style = Stroke(0.8f * U))
    }

    /** La grieta de la pared: la raja con su labio en sombra de un lado y en luz del otro, y la luz blanca y violeta. */
    private fun DrawScope.grieta(s: SitioLibretaArcontes, l: LuzLibretaArcontes) {
        val U = s.U
        val a = s.grietaA; val b = s.grietaB
        val t = l.t(Offset((a.x + b.x) / 2, (a.y + b.y) / 2), conSol = false)
        drawLine(t.s(0.3f), a + Offset(-1.6f * U, 0f), b + Offset(-1.6f * U, 0f), 2.2f * U, StrokeCap.Round)
        drawLine(t.b(0.3f), a + Offset(1.8f * U, 0.5f * U), b + Offset(1.8f * U, 0.5f * U), 0.9f * U, StrokeCap.Round)
        with(TrazosArcontes) { grieta(a, b, 1.05f * U, if (l.oscuro) 0.95f else 0.45f, 31) }
    }

    /**
     * El manojo de hisopo puesto a secar, colgado cabeza abajo de una estaca en la pared, entre la jarra y la grieta (el de la
     * biblioteca): el cordel, los tallos que se abren y las hojitas, con su sombra en la piedra.
     */
    private fun DrawScope.hisopo(s: SitioLibretaArcontes, l: LuzLibretaArcontes) {
        val U = s.U
        val x = minOf(s.jx + s.hw + 42f * U, s.grietaB.x - 30f * U)
        if (x < s.jx + s.hw + 14f * U) return
        val estaca = Offset(x, 34f * U)
        val atado = Offset(x + 1f * U, 44f * U)
        val t = l.t(Offset(x, 60f * U), conSol = true)
        val tallos = Path(); val hojas = Path(); val claras = Path()
        // Los tallos caen casi juntos y se abren poco; las hojitas, colgando, se amontonan hacia las puntas (el manojo engorda abajo).
        for (k in 0 until 6) {
            val f = k / 5f - 0.5f
            val fin = Offset(atado.x + f * 11f * U + (azar(4460, k) - 0.5f) * 4f * U, atado.y + (24f + 12f * azar(4461, k)) * U)
            tallos.moveTo(atado.x + f * 2f * U, atado.y); tallos.quadraticTo(atado.x + f * 3f * U, (atado.y + fin.y) / 2, fin.x, fin.y)
        }
        for (j in 0 until 34) {
            val g = Math.sqrt(azar(4462, j).toDouble()).toFloat()
            val lado = (azar(4463, j) - 0.5f) * (3f + 13f * g) * U
            val p = Offset(atado.x + lado, atado.y + (5f + 30f * g) * U)
            val r = (0.9f + 0.8f * azar(4464, j)) * U
            ((if (j % 3 == 0) claras else hojas)).addOval(Rect(p.x - r * 0.6f, p.y - r, p.x + r * 0.6f, p.y + r * 1.1f))
        }
        // La sombra en la pared (con el sol, abajo a la derecha; de noche, la lámpara la echa a la derecha).
        translate(if (l.oscuro) 6f * U else 5f * U, if (l.oscuro) -1f * U else 4f * U) {
            val sombra = t.s(if (l.oscuro) 0.12f else 0.22f)
            drawPath(tallos, sombra, style = Stroke(1f * U)); drawPath(hojas, sombra); drawPath(claras, sombra)
        }
        drawLine(t.c(P.CORDEL, -0.1f), estaca, atado, 1f * U)
        drawPath(tallos, t.c(P.HISOPO, -0.15f), style = Stroke(0.8f * U))
        drawPath(hojas, t.c(P.HISOPO))
        drawPath(claras, t.c(P.HISOPO_CLARO, 0.05f))
        drawLine(t.c(P.CORDEL), atado + Offset(-2.4f * U, 1f * U), atado + Offset(2.6f * U, 1f * U), 2.2f * U, StrokeCap.Round)
        drawCircle(t.s(0.4f), 2.4f * U, estaca + Offset(0.8f * U, 1f * U))
        drawCircle(t.c(P.OLIVO_OSC), 2.1f * U, estaca)
        drawCircle(t.b(0.4f), 0.8f * U, estaca - Offset(0.6f * U, 0.6f * U))
    }

    // ---------------------------------------------------------------- el nicho y la lámpara

    /** El nicho de arco tallado en la roca, con la lámpara herodiana en su piso (apagada de día, con el pico tiznado). */
    private fun DrawScope.nicho(s: SitioLibretaArcontes, l: LuzLibretaArcontes) {
        val U = s.U; val r = s.nicho
        val flecha = minOf(r.width / 2f, r.height * 0.5f)
        val boca = Path().apply {
            moveTo(r.left, r.bottom); lineTo(r.left, r.top + flecha)
            arcTo(Rect(r.left, r.top, r.right, r.top + 2 * flecha), 180f, 180f, false)
            lineTo(r.right, r.bottom); close()
        }
        val t = l.t(r.center, conSol = false)
        // El fondo, más hondo que la pared; de día, el sol entra de la izquierda y deja en sombra la jamba de ese lado y la bóveda.
        drawPath(boca, l.aLoAncho(r.left, r.right, r.center.y, conSol = true) { it.c(mezclaRapida(P.CALIZA, P.HUECO, 0.45f)) })
        clipPath(boca) {
            with(RocaEstanteArcontes) { textura(r, if (l.oscuro) 0.4f else 0.6f, 53f) }
            drawRect(Brush.horizontalGradient(listOf(t.s(if (l.oscuro) 0.2f else 0.36f), t.s(0f)), r.left, r.left + r.width * 0.42f), r.topLeft, Size(r.width * 0.42f, r.height))
            drawRect(Brush.verticalGradient(listOf(t.s(0.38f), t.s(0f)), r.top, r.top + flecha * 1.2f), r.topLeft, Size(r.width, flecha * 1.2f))
            if (l.oscuro) charcoArcontes(s.llama, r.width * 0.9f, P.LLAMA_HALO, 1f)
        }
        // El canto del nicho: claro en la jamba de la derecha (mira a la luz), hondo en la de la izquierda.
        drawPath(boca, t.s(0.3f), style = Stroke(0.9f * U))
        drawLine(t.b(0.55f), Offset(r.right + 0.8f * U, r.top + flecha), Offset(r.right + 0.8f * U, r.bottom), 1f * U)
        // El piso del nicho sale un poco: su cara de arriba en luz, su canto y la sombra que echa.
        val piso = Rect(r.left - 3f * U, r.bottom - 1f * U, r.right + 3f * U, r.bottom + 4f * U)
        drawRect(t.s(0.3f), Offset(piso.left + 1.5f * U, piso.bottom), Size(piso.width, 4f * U))
        drawRect(l.aLoAncho(piso.left, piso.right, piso.top) { it.c(P.CALIZA_LUZ, 0.1f) }, piso.topLeft, Size(piso.width, 2f * U))
        drawRect(l.aLoAncho(piso.left, piso.right, piso.bottom) { it.c(P.CALIZA, -0.08f) }, Offset(piso.left, piso.top + 2f * U), Size(piso.width, piso.height - 2f * U))
        // La lámpara.
        val tl = l.t(s.lampara, conSol = true)
        contactoArcontes(Offset(s.lampara.x + 2f * U, piso.top + 0.5f * U), s.lw * 0.9f, 3f * U, tl, 0.4f, -1f)
        with(TrazosArcontes) { lampara(s.lampara, s.lw, tl.c(P.BARRO_CLARO, if (l.oscuro) 0.25f else 0f), if (l.oscuro) 1f else 0f) }
        if (!l.oscuro) drawCircle(Color.Black.copy(alpha = 0.35f), s.lw * 0.05f, Offset(s.lampara.x + s.lw * 0.45f, s.lampara.y - s.lw * 0.32f))
        else {
            charcoArcontes(s.llama, 70f * U, P.LLAMA_HALO, 0.75f)
            charcoArcontes(s.llama, 18f * U, P.FUEGO, 0.9f)
        }
    }

    // ---------------------------------------------------------------- el suelo, el poyo y lo de encima

    /** El suelo de tierra apisonada: la sombra donde se junta con la pared, la mancha del sol y las piedrecitas. */
    private fun DrawScope.suelo(s: SitioLibretaArcontes, l: LuzLibretaArcontes) {
        val w = s.w; val h = s.h; val U = s.U
        val r = Rect(0f, s.suelo, w, h)
        drawRect(l.aLoAncho(0f, w, s.suelo + 16f * U) { it.c(mezclaRapida(P.TIERRA, P.CALIZA, 0.3f), 0.06f) }, r.topLeft, r.size)
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, l.t(Offset(w / 2, h), conSol = false).s(0.16f)), s.suelo, h), r.topLeft, r.size)
        if (!l.oscuro) {
            val luz = Color(0xFFFFF0CA)
            drawPath(l.camino(l.manchaSuelo, 2f, 4120), luz.copy(alpha = 0.12f))
            drawPath(l.camino(l.manchaSuelo, 0f, 4120), luz.copy(alpha = 0.36f))
        }
        with(RocaEstanteArcontes) { textura(r, if (l.oscuro) 0.3f else 0.5f, 71f) }
        val t = l.t(Offset(w / 2, s.suelo + 10f * U), conSol = false)
        drawRect(Brush.verticalGradient(listOf(t.s(0.4f), t.s(0f)), s.suelo, s.suelo + 7f * U), Offset(0f, s.suelo), Size(w, 7f * U))
        val hondos = Path(); val claros = Path()
        for (k in 0 until 22) {
            val p = Offset(w * azar(4420, k), s.suelo + (h - s.suelo) * (0.25f + 0.7f * azar(4421, k)))
            val rr = (0.7f + 1.6f * azar(4422, k)) * U
            (if (k % 3 == 0) claros else hondos).addOval(Rect(p.x - rr, p.y - rr * 0.55f, p.x + rr, p.y + rr * 0.55f))
        }
        drawPath(hondos, t.s(0.3f))
        drawPath(claros, t.c(P.CALIZA_SOMBRA, 0.1f).copy(alpha = 0.7f))
    }

    /**
     * El poyo de piedra que sale de la pared (el de la reunión del Ideario, otro tramo): la cara de arriba gastada y el frente de
     * sillares herodianos, con su orla lisa y el almohadillado picado. De día, la mancha del sol baja de la pared a su punta
     * izquierda y se quiebra en cada plano: en la cara de arriba se corre hacia delante y en el frente baja en diagonal.
     */
    private fun DrawScope.poyo(s: SitioLibretaArcontes, l: LuzLibretaArcontes) {
        val U = s.U
        val x0 = s.poyoIzq; val x1 = s.poyoDer
        val t = l.t(Offset((x0 + x1) / 2, s.poyoCanto + 10f * U), conSol = false)
        contactoArcontes(Offset((x0 + x1) / 2 + 4f * U, s.poyoPie + 1f * U), x1 - x0 + 16f * U, 7f * U, t, 0.4f, -1f)
        // El frente de sillares: la piedra con la luz de fondo y, donde le da, el sol (la textura y las juntas, encima: lo pinta).
        val frente = Rect(x0, s.poyoCanto, x1, s.poyoPie)
        drawRect(l.aLoAncho(x0, x1, s.poyoCanto + 20f * U) { it.c(mezclaRapida(P.CALIZA, P.CALIZA_SOMBRA, 0.12f), -0.06f) }, frente.topLeft, frente.size)
        alSol(l, frente, s.poyoHondo, s.poyoHondo, 0.6f)
        clipRect(frente.left, frente.top, frente.right, frente.bottom) {
            with(RocaEstanteArcontes) { textura(frente, if (l.oscuro) 0.5f else 0.95f, 83f) }
            val juntas = Path(); val orlas = Path(); val luces = Path()
            val medio = s.poyoCanto + (s.poyoPie - s.poyoCanto) * 0.5f
            for (fila in 0 until 2) {
                val y0 = if (fila == 0) s.poyoCanto else medio
                val y1 = if (fila == 0) medio else s.poyoPie
                var x = x0 - (if (fila == 0) 0f else 24f * U)
                var k = 0
                while (x < x1 && k < 20) {
                    val largo = (40f + 14f * azar(4430 + fila, k)) * U
                    val xb = x + largo
                    juntas.moveTo(xb, y0); juntas.lineTo(xb, y1)
                    val m = 3.6f * U
                    orlas.addRect(Rect(x + m, y0 + m, xb - m, y1 - m))
                    luces.moveTo(x + m, y1 - m + 0.8f * U); luces.lineTo(xb - m, y1 - m + 0.8f * U)
                    x = xb; k++
                }
                juntas.moveTo(x0, y1); juntas.lineTo(x1, y1)
            }
            drawPath(orlas, t.s(0.14f), style = Stroke(0.7f * U))
            drawPath(luces, t.b(0.25f), style = Stroke(0.6f * U))
            drawPath(juntas, t.s(0.38f), style = Stroke(1f * U))
            translate(0.8f * U, 0.8f * U) { drawPath(juntas, t.b(0.2f), style = Stroke(0.5f * U)) }
            // Bajo el canto, la sombra corta de la losa de arriba, que vuela un poco.
            drawRect(Brush.verticalGradient(listOf(t.s(0.32f), t.s(0f)), s.poyoCanto, s.poyoCanto + 5f * U), frente.topLeft, Size(frente.width, 5f * U))
        }
        // La cara de arriba, gastada: un paso más clara que el frente (mira al techo), y donde le da el sol, lo más claro del poyo;
        // la sombra donde se junta con la pared y el canto en luz.
        val arriba = Rect(x0, s.poyoAtras, x1, s.poyoCanto)
        drawRect(l.aLoAncho(x0, x1, s.poyoAtras) { it.c(P.CALIZA, 0.03f) }, arriba.topLeft, arriba.size)
        alSol(l, arriba, 0f, s.poyoHondo, 0.72f)
        drawRect(Brush.verticalGradient(listOf(t.s(0.22f), t.s(0f)), s.poyoAtras, s.poyoAtras + 3f * U), Offset(x0, s.poyoAtras), Size(x1 - x0, 3f * U))
        drawLine(t.b(0.6f), Offset(x0, s.poyoCanto - 0.5f * U), Offset(x1, s.poyoCanto - 0.5f * U), 1f * U)
        if (l.oscuro) {
            // De noche, la luz de la grieta cae en la cara de arriba: el plano frío de la derecha.
            drawRect(Brush.horizontalGradient(listOf(P.GRIETA_HALO.copy(alpha = 0f), P.GRIETA_HALO.copy(alpha = 0.3f), mezclaRapida(P.GRIETA_HALO, P.GRIETA, 0.35f).copy(alpha = 0.4f)), x0 + (x1 - x0) * 0.25f, x1),
                Offset(x0, s.poyoAtras), Size(x1 - x0, s.poyoCanto - s.poyoAtras))
        }
    }

    /** El sol en el plano [r] (px), [a0] dp delante de la pared arriba y [a1] abajo: su penumbra corta y el claro, como en la pared. */
    private fun DrawScope.alSol(l: LuzLibretaArcontes, r: Rect, a0: Float, a1: Float, fuerza: Float) {
        val luz = Color(0xFFFFF0CA)
        l.solEn(r, a0, a1, 1.8f * l.s.U)?.let { drawPath(it, luz.copy(alpha = 0.12f)) }
        l.solEn(r, a0, a1)?.let { drawPath(it, luz.copy(alpha = fuerza)) }
    }

    /**
     * La tablilla de cera recostada en la pared sobre el poyo: el marco de olivo y la cera oscura rehundida, rascada a medio
     * escribir (tres rayas del punzón, sin letra); delante, en la cara del poyo, el punzón.
     */
    private fun DrawScope.tablilla(s: SitioLibretaArcontes, l: LuzLibretaArcontes) {
        val U = s.U; val r = s.tablilla
        val t = l.t(r.center, cuerpo = true, adelante = 6f, conSol = false)
        val pie = Offset(r.center.x, r.bottom)
        // Arriba toca la pared; abajo, el pie sale un poco (para el sol).
        val a0 = 3f; val a1 = 9f
        // Las sombras: de día, la del aire, corta, y la del sol solo donde la pared está al sol; de noche, la de la lámpara.
        if (!l.oscuro) {
            translate(1.4f * U, 1.8f * U) { rotate(-3f, pie) { drawRect(t.s(0.22f), r.topLeft, r.size) } }
            clipPath(l.camino(l.manchaPared)) { translate(5f * U, 3f * U) { rotate(-3f, pie) { drawRect(t.s(0.3f), r.topLeft, r.size) } } }
        } else translate(9f * U, -2f * U) { rotate(-3f, pie) { drawRect(t.s(0.32f), r.topLeft, r.size) } }
        contactoArcontes(Offset(pie.x + 2f * U, pie.y + 0.5f * U), r.width * 1.1f, 3f * U, t, 0.4f, -1f)
        rotate(-3f, pie) {
            // El marco de olivo, con el sol encima y las vetas, que lo pintan.
            drawRect(l.aLoAncho(r.left, r.right, r.center.y, cuerpo = true) { it.c(P.OLIVO, 0.02f) }, r.topLeft, r.size)
            alSol(l, r, a0, a1, 0.45f)
            val vetas = Path()
            for (k in 0 until 4) {
                val x = r.left + r.width * (0.06f + 0.29f * k + 0.04f * azar(4440, k))
                vetas.moveTo(x, r.top + 1f * U); vetas.cubicTo(x + 2f * U, r.top + r.height * 0.3f, x - 2f * U, r.top + r.height * 0.7f, x + 1f * U, r.bottom - 1f * U)
            }
            drawPath(vetas, t.c(P.OLIVO_VETA).copy(alpha = 0.35f), style = Stroke(0.6f * U))
            drawLine(t.b(0.5f), Offset(r.left, r.top + 0.6f * U), Offset(r.right, r.top + 0.6f * U), 1.1f * U)
            drawLine(t.b(0.35f), Offset(r.left + 0.6f * U, r.top), Offset(r.left + 0.6f * U, r.bottom), 0.9f * U)
            drawLine(t.s(0.4f), Offset(r.right - 0.6f * U, r.top), Offset(r.right - 0.6f * U, r.bottom), 1.2f * U)
            // La cera, rehundida en el marco: de un pardo oscuro, un poco más clara al sol, con la sombra que le echan el borde de
            // arriba y el de la izquierda (la luz viene de ese lado) y su lustre blando.
            val ce = Rect(r.left + 4.5f * U, r.top + 5f * U, r.right - 4.5f * U, r.bottom - 5.5f * U)
            val tc = l.t(ce.center, adelante = 5f, conSol = false)
            val cera = mezclaRapida(P.CERA, P.OLIVO_OSC, 0.55f)
            drawRect(Brush.verticalGradient(listOf(tc.c(cera, 0.05f), tc.c(cera), tc.c(cera, -0.1f)), ce.top, ce.bottom), ce.topLeft, ce.size)
            clipRect(ce.left, ce.top, ce.right, ce.bottom) {
                l.solEn(ce, a0 + 1f, a1 - 1f)?.let { drawPath(it, Color(0xFFFFE2A8).copy(alpha = 0.2f)) }
                // Las rayas del punzón: tres renglones de trazo seguido que tiembla, el último a medio hacer; abajo, la cera lisa,
                // por escribir. Cada una es un surco hondo con el labio de cera que levanta el punzón, en luz, debajo.
                val surcos = Path()
                for (k in 0 until 3) {
                    val y0 = ce.top + ce.height * (0.16f + 0.14f * k) + (azar(4445, k) - 0.5f) * 1.6f * U
                    val xa = ce.left + (2.2f + 1.6f * azar(4446, k)) * U
                    val xb = ce.right - (if (k == 2) ce.width * 0.48f else (2f + 3f * azar(4447, k)) * U)
                    val pasos = ((xb - xa) / (1.2f * U)).toInt().coerceAtLeast(2)
                    surcos.moveTo(xa, y0)
                    for (j in 1..pasos) {
                        val f = j / pasos.toFloat()
                        surcos.lineTo(xa + (xb - xa) * f, y0 - 0.8f * U * f + (azar(4448 + k, j) - 0.5f) * 0.9f * U)
                    }
                }
                drawPath(surcos, tc.s(0.6f), style = Stroke(0.75f * U, cap = StrokeCap.Round))
                translate(0.3f * U, 0.45f * U) {
                    drawPath(surcos, tc.c(P.OLIVO_LUZ, if (l.oscuro) 0.3f else 0.15f).copy(alpha = 0.7f), style = Stroke(0.45f * U, cap = StrokeCap.Round))
                }
                // El lustre: de día, el reflejo de la boca de la cueva; de noche, apenas, el de la grieta (arriba a la derecha).
                val lustre = if (l.oscuro) Offset(ce.right - ce.width * 0.2f, ce.top + ce.height * 0.3f) else Offset(ce.left + ce.width * 0.35f, ce.top + ce.height * 0.66f)
                val brillo = if (l.oscuro) P.GRIETA_HALO.copy(alpha = 0.03f + 0.1f * tc.frio) else Color.White.copy(alpha = 0.12f)
                drawCircle(Brush.radialGradient(listOf(brillo, brillo.copy(alpha = 0f)), lustre, ce.width * 0.5f), ce.width * 0.5f, lustre)
                drawRect(Brush.verticalGradient(listOf(tc.s(0.5f), tc.s(0f)), ce.top, ce.top + 3f * U), ce.topLeft, Size(ce.width, 3f * U))
                drawRect(Brush.horizontalGradient(listOf(tc.s(0.4f), tc.s(0f)), ce.left, ce.left + 2.4f * U), ce.topLeft, Size(2.4f * U, ce.height))
            }
            // Los cantos de dentro del marco: hondos los de arriba y la izquierda, en luz los de abajo y la derecha.
            drawLine(t.s(0.45f), Offset(ce.left, ce.top), Offset(ce.right, ce.top), 0.9f * U)
            drawLine(t.s(0.35f), Offset(ce.left, ce.top), Offset(ce.left, ce.bottom), 0.8f * U)
            drawLine(t.b(0.55f), Offset(ce.left, ce.bottom + 0.4f * U), Offset(ce.right, ce.bottom + 0.4f * U), 0.9f * U)
            drawLine(t.b(0.4f), Offset(ce.right + 0.4f * U, ce.top), Offset(ce.right + 0.4f * U, ce.bottom), 0.8f * U)
            // De noche, el lado de la grieta: un plano frío en la mitad derecha del marco (no un velo sobre todo).
            if (l.oscuro) drawRect(Brush.horizontalGradient(listOf(P.GRIETA_HALO.copy(alpha = 0f), P.GRIETA_HALO.copy(alpha = 0.22f * t.frio)), r.center.x, r.right),
                Offset(r.center.x, r.top), Size(r.width / 2, r.height))
        }
        punzon(s, l)
    }

    /**
     * El punzón de bronce, tendido en la cara de arriba del poyo delante de la tablilla: la punta de rascar a la izquierda y la
     * paleta de alisar la cera a la derecha.
     */
    private fun DrawScope.punzon(s: SitioLibretaArcontes, l: LuzLibretaArcontes) {
        val U = s.U; val r = s.tablilla
        val a = Offset(r.left - 10f * U, s.poyoAtras + 6.8f * U); val b = Offset(r.left + 19f * U, s.poyoAtras + 5.2f * U)
        val t = l.t(Offset((a.x + b.x) / 2, (a.y + b.y) / 2), adelante = 14f)
        val largo = (b - a).getDistance()
        val d = Offset((b.x - a.x) / largo, (b.y - a.y) / largo); val n = Offset(-d.y, d.x)
        val punta = a - d * (3.5f * U)
        val e = b + d * (4f * U)
        val paleta = poligonoArcontes(b.x - n.x * 0.7f * U, b.y - n.y * 0.7f * U, e.x - n.x * 1.7f * U, e.y - n.y * 1.7f * U,
            e.x + n.x * 1.7f * U, e.y + n.y * 1.7f * U, b.x + n.x * 0.7f * U, b.y + n.y * 0.7f * U)
        val aguja = poligonoArcontes(punta.x, punta.y, a.x + n.x * 0.7f * U, a.y + n.y * 0.7f * U, a.x - n.x * 0.7f * U, a.y - n.y * 0.7f * U)
        // La sombra en la piedra (con el sol, abajo a la derecha; de noche, la de la lámpara, a la derecha).
        translate(1.4f * U, 1.3f * U) {
            val so = t.s(0.38f)
            drawLine(so, a, b, 1.5f * U); drawPath(paleta, so); drawPath(aguja, so)
        }
        val bronce = t.c(P.BRONCE, 0.05f)
        drawLine(bronce, a, b, 1.4f * U); drawPath(paleta, bronce); drawPath(aguja, bronce)
        drawLine(t.c(P.BRONCE_LUZ, 0.1f), a - n * (0.35f * U), b - n * (0.35f * U), 0.5f * U)
        destelloArcontes(e - n * (0.6f * U), 0.7f * U, t)
    }

    /** El tintero de bronce, con la tinta dentro, y el cálamo de caña metido en él. */
    private fun DrawScope.tintero(s: SitioLibretaArcontes, l: LuzLibretaArcontes) {
        val U = s.U; val c = s.tintero
        val t = l.t(c, adelante = 10f)
        // El cálamo: una caña fina que sale del tintero hacia arriba a la izquierda, con su punta cortada.
        val punta = Offset(c.x - 16f * U, c.y - 34f * U)
        drawLine(t.s(0.3f), Offset(c.x + 1.5f * U, c.y - 8f * U), punta + Offset(2.5f * U, 2f * U), 1.6f * U, StrokeCap.Round)
        drawLine(t.c(P.JUNCO, 0.05f), Offset(c.x, c.y - 9f * U), punta, 1.6f * U, StrokeCap.Round)
        drawLine(t.b(0.5f), Offset(c.x - 1f * U, c.y - 10f * U), punta + Offset(-0.4f * U, 0.6f * U), 0.5f * U)
        contactoArcontes(Offset(c.x + 2f * U, c.y), 18f * U, 4f * U, t, 0.42f, -1f)
        val cuerpo = Rect(c.x - 6f * U, c.y - 11f * U, c.x + 6f * U, c.y)
        drawRect(Brush.horizontalGradient(listOf(t.c(P.BRONCE_LUZ), t.c(P.BRONCE), t.c(P.BRONCE_OSC)), cuerpo.left, cuerpo.right), cuerpo.topLeft, cuerpo.size)
        drawOval(t.c(P.BRONCE, -0.1f), Offset(cuerpo.left, cuerpo.bottom - 2f * U), Size(cuerpo.width, 4f * U))
        drawOval(t.c(P.BRONCE_LUZ, 0.1f), Offset(cuerpo.left - 0.5f * U, cuerpo.top - 2f * U), Size(cuerpo.width + 1f * U, 4f * U))
        drawOval(t.c(P.TINTA), Offset(cuerpo.left + 2f * U, cuerpo.top - 1.2f * U), Size(cuerpo.width - 4f * U, 2.4f * U))
        drawLine(t.c(P.CARDENILLO).copy(alpha = 0.6f), Offset(cuerpo.left + 1f * U, cuerpo.top + 4f * U), Offset(cuerpo.right - 1f * U, cuerpo.top + 4f * U), 0.8f * U)
        destelloArcontes(Offset(cuerpo.left + 2.5f * U, cuerpo.top + 3f * U), 0.8f * U, t)
    }

    // ---------------------------------------------------------------- lo de delante

    /** El borde de la cueva a la derecha: la roca se tuerce hacia dentro y se hunde en la sombra. */
    private fun DrawScope.borde(s: SitioLibretaArcontes, l: LuzLibretaArcontes) {
        val w = s.w; val h = s.h; val U = s.U
        val p = Path()
        p.moveTo(w, 0f)
        var y = 0f; var k = 0
        while (y <= h && k < 80) {
            val e = (6f + 7f * azar(4450, k) + (if (y > s.suelo) -3f else 0f)) * U
            p.lineTo(w - e, minOf(y, h))
            y += 8f * U; k++
        }
        p.lineTo(w, h); p.close()
        drawPath(p, l.aLoAlto(0f, h, w - 8f * U) { it.c(mezclaRapida(P.CALIZA_SOMBRA, P.ROCA, 0.6f), -0.1f) })
        drawPath(p, l.t(Offset(w - 8f * U, h / 2)).s(0.3f), style = Stroke(0.8f * U))
    }

    /**
     * El velo de lino de la boca, a la izquierda, colgado de su cordel y recogido con otro: de día el sol lo traspasa; de noche,
     * oscuro, con el filo que le da la lámpara del nicho.
     */
    private fun DrawScope.velo(s: SitioLibretaArcontes, l: LuzLibretaArcontes) {
        val U = s.U; val h = s.h
        val y0 = 5f * U; val xa = -6f * U; val xb = s.velo + 12f * U
        val nudo = Offset(s.velo * 0.52f, 150f * U)
        val pie = h + 2f * U
        val forma = Path().apply {
            moveTo(xa, y0)
            for (k in 1..6) lineTo(xa + (xb - xa) * k / 6f, y0 + 1.4f * U * sin(k * 1.9f))
            cubicTo(xb - 2f * U, 60f * U, nudo.x + 10f * U, nudo.y - 30f * U, nudo.x + 2f * U, nudo.y)
            cubicTo(nudo.x + 6f * U, nudo.y + 30f * U, s.velo * 0.9f, pie - 50f * U, s.velo * 1.02f, pie)
            lineTo(xa, pie); close()
        }
        val tela = if (l.oscuro) Color(0xFF2B2E42) else mezclaRapida(TrazosArcontes.LINO, LUZ_MUEBLE, 0.25f)
        translate(3.5f * U, 2f * U) { drawPath(forma, sombraMueble(if (l.oscuro) 0.45f else 0.2f)) }
        drawPath(forma, tela)
        clipPath(forma) {
            // Los pliegues: de lo alto al nudo y del nudo se abren hacia el pie.
            val hondos = Path(); val claros = Path()
            for (k in 0..6) {
                val x = xa + (xb - xa) * k / 6f
                val a = Path().apply { moveTo(x, y0); quadraticTo((x + nudo.x) / 2, (y0 + nudo.y) / 2, nudo.x + (k - 3f) * 0.6f * U, nudo.y) }
                val b = Path().apply { moveTo(nudo.x + (k - 3f) * 0.6f * U, nudo.y); quadraticTo(nudo.x + (k - 2f) * 1.6f * U, (nudo.y + pie) / 2, xa + (s.velo + 2f * U - xa) * k / 6f, pie) }
                (if (k % 2 == 0) hondos else claros).addPath(a)
                (if (k % 2 == 1) hondos else claros).addPath(b)
            }
            drawPath(hondos, sombraMueble(if (l.oscuro) 0.4f else 0.15f), style = Stroke(1.8f * U))
            drawPath(claros, luzMueble(if (l.oscuro) 0.05f else 0.45f), style = Stroke(1.5f * U))
            if (!l.oscuro) charcoArcontes(Offset(0f, 40f * U), 70f * U, P.ORO, 0.7f)
            else charcoArcontes(Offset(s.velo, 125f * U), 55f * U, P.LLAMA_HALO, 0.5f)
            drawLine(sombraMueble(if (l.oscuro) 0.5f else 0.2f), Offset(xa, pie - 6f * U), Offset(s.velo + 2f * U, pie - 6f * U), 1.2f * U)
        }
        // El filo: claro de día (el sol lo traspasa); de noche, el de la lámpara del nicho.
        drawPath(forma, if (l.oscuro) P.LLAMA.copy(alpha = 0.35f) else luzMueble(0.6f), style = Stroke(1.4f * U))
        // El cordel que lo recoge, con su nudo y su cabo, y el de arriba, de donde cuelga, hasta la estaca.
        val g = 1.4f * U
        val cuerda = if (l.oscuro) mezclaRapida(P.CORDEL, P.NOCHE, 0.55f) else P.CORDEL
        val oscura = mezclaRapida(cuerda, Color.Black, 0.4f)
        val lazo = Path().apply {
            moveTo(nudo.x - 12f * U, nudo.y - 1f * U); quadraticTo(nudo.x - 4f * U, nudo.y + 2f * U, nudo.x + 3f * U, nudo.y + 0.5f * U)
            moveTo(nudo.x + 3f * U, nudo.y + 1f * U); quadraticTo(nudo.x + 6f * U, nudo.y + 6f * U, nudo.x + 5f * U, nudo.y + 10f * U)
            moveTo(xa, y0 - 1f * U); lineTo(xb + 6f * U, y0 - 1.5f * U)
        }
        drawPath(lazo, oscura, style = Stroke(g * 1.35f, cap = StrokeCap.Round))
        drawPath(lazo, cuerda, style = Stroke(g, cap = StrokeCap.Round))
        drawCircle(cuerda, 2f * U, Offset(nudo.x + 3f * U, nudo.y + 0.5f * U))
        val estaca = Offset(xb + 6f * U, y0 - 1.5f * U)
        drawCircle(sombraMueble(0.4f), 2.8f * U, estaca + Offset(0.8f * U, 1f * U))
        drawCircle(if (l.oscuro) mezclaRapida(P.OLIVO_OSC, P.NOCHE, 0.6f) else P.OLIVO_OSC, 2.4f * U, estaca)
        drawCircle(luzMueble(if (l.oscuro) 0.1f else 0.4f), 1f * U, estaca - Offset(0.7f * U, 0.7f * U))
    }
}
