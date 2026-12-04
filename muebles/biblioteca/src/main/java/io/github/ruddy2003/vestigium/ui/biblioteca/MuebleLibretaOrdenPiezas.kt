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
import androidx.compose.ui.graphics.drawscope.translate
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaOrden as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla

/**
 * Las piezas fijas del rincón de la libreta de Orden: el atril de los partes sin su códice (el tablero empinado remachado, el
 * frente del pupitre, el paño carmesí con su galón y su fleco de latón, el capitel, el fuste de viga y la basa), el aplique de
 * vela atornillado al muro, la ampolleta de la guardia en su ménsula, el escabel con sus franjas de peligro y los dos
 * códices llenos de otros años, tumbados al pie.
 */
internal object PiezasLibretaOrden {
    private val ARENA = Color(0xFFD9B878)

    // ---------------------------------------------------------------- el atril

    fun DrawScope.atril(s: SitioLibretaOrden, a: AireOrden) {
        val u = density
        val U = s.U
        val t = s.tablero
        // La sombra del atril en el muro y en el suelo: de día, abajo a la derecha; de noche, a la derecha (la vela, a la izquierda).
        val d = if (a.oscuro) Offset(16f * U, 3f * U) else Offset(11f * U, 9f * U)
        drawRect(a.sombra(if (a.oscuro) 0.3f else 0.2f), Offset(t.left + d.x, t.top + d.y), Size(t.width, s.suelo - t.top - d.y))
        drawPath(poligonoOrden(t.left + d.x, s.suelo, t.right + d.x, s.suelo, t.right + d.x + 30f * U, s.basa.bottom - 4f * U, s.basa.left + 20f * U, s.basa.bottom - 4f * U), a.sombra(0.18f))
        contactoOrden(Offset(s.basa.center.x + 6f * U, s.basa.bottom - 0.5f * U), s.basa.width * 1.5f, 7f * U, a, 0.42f)
        // El tablero de chapa, empinado: un punto más angosto arriba, con su luz de arriba a la izquierda.
        val tab = poligonoOrden(t.left + 7f * U, t.top, t.right - 7f * U, t.top, t.right, t.bottom, t.left, t.bottom)
        drawPath(tab, Brush.linearGradient(
            listOf(s.en(a, P.PAVON, t.topLeft, 0.12f, 0.6f), s.en(a, P.PAVON, t.center, 0f, 0.5f), s.en(a, P.PAVON, t.bottomRight, -0.15f, 0.3f)),
            start = t.topLeft, end = t.bottomRight))
        clipPath(tab) {
            // Las placas del tablero, con su junta, y el roce del uso a la altura de las manos.
            drawRect(a.sombra(0.4f), Offset(t.left, t.top + t.height * 0.52f), Size(t.width, 1.4f * u))
            drawRect(a.destello(0.18f, s.k(a, t.center), s.fr(a, t.center)), Offset(t.left, t.top + t.height * 0.52f + 1.4f * u), Size(t.width, 0.8f * u))
            for (q in 0 until 5) {
                val x = t.left + t.width * azar(961, q); val y = t.top + t.height * (0.6f + 0.35f * azar(962, q))
                drawLine(a.destello(0.16f, s.k(a, Offset(x, y)), s.fr(a, Offset(x, y))), Offset(x, y), Offset(x + 14f * U, y + 1f * U), 1.4f * u, StrokeCap.Round)
            }
        }
        drawLine(a.destello(0.55f, s.k(a, t.topLeft), 0f), Offset(t.left + 7f * U, t.top + 0.6f * u), Offset(t.right - 7f * U, t.top + 0.6f * u), 1.3f * u)
        drawLine(a.destello(0.38f, s.k(a, t.topLeft), 0f), Offset(t.left + 7f * U, t.top), Offset(t.left, t.bottom), 1.2f * u)
        drawLine(a.sombra(0.5f), Offset(t.right - 7f * U, t.top), Offset(t.right, t.bottom), 1.6f * u)
        if (a.oscuro) {
            drawLine(a.filo(0.65f * s.kVela(Offset(t.left, s.llama.y))), Offset(t.left + 6.6f * U, t.top + 6f * U), Offset(t.left + 0.4f * U, t.bottom - 4f * U), 1.4f * u)
            drawLine(P.GUARDIA.copy(alpha = 0.5f * s.kFrio(Offset(t.right, t.top))), Offset(t.right - 7f * U, t.top + 2f * U), Offset(t.right - 0.4f * U, t.bottom - 4f * U), 1.1f * u)
        }
        // Los remaches de la orla del tablero.
        var y = t.top + 6f * U
        while (y < t.bottom - 4f * U) {
            val f = (y - t.top) / t.height
            listOf(Offset(t.left + 7f * U * (1f - f) + 5f * U, y), Offset(t.right - 7f * U * (1f - f) - 5f * U, y)).forEach { p ->
                roblonOrden(p, 1.9f * U, a, s.k(a, p), P.ACERO_MEDIO, s.fr(a, p))
            }
            y += 14f * U
        }
        var x = t.left + 22f * U
        while (x < t.right - 16f * U) {
            val p = Offset(x, t.top + 5f * U)
            roblonOrden(p, 1.9f * U, a, s.k(a, p), P.ACERO_MEDIO, s.fr(a, p))
            x += 15f * U
        }
        brazoVela(s, a)
        frente(s, a)
        pano(s, a)
        pie(s, a)
    }

    /** El frente del pupitre, bajo el listón: la chapa con su canto, sus remaches y los dos chaflanes de las puntas. */
    private fun DrawScope.frente(s: SitioLibretaOrden, a: AireOrden) {
        val u = density
        val U = s.U
        val f = s.frente
        val cara = poligonoOrden(f.left, f.top, f.right, f.top, f.right - 3f * U, f.bottom, f.left + 3f * U, f.bottom)
        translate(2f * U, 2.4f * U) { drawPath(cara, a.sombra(0.4f)) }
        drawPath(cara, s.pincel(a, P.PAVON, f, -0.04f, 0.5f))
        drawLine(a.destello(0.4f, s.k(a, f.topLeft), s.fr(a, f.topLeft)), Offset(f.left, f.top + 0.6f * u), Offset(f.right, f.top + 0.6f * u), 1f * u)
        drawLine(a.sombra(0.45f), Offset(f.left + 3f * U, f.bottom - 0.6f * u), Offset(f.right - 3f * U, f.bottom - 0.6f * u), 1.2f * u)
        var x = f.left + 9f * U
        while (x < f.right - 6f * U) {
            val p = Offset(x, f.center.y)
            roblonOrden(p, 1.6f * U, a, s.k(a, p), P.ACERO_MEDIO, s.fr(a, p))
            x += 19f * U
        }
    }

    /** El paño carmesí del atril: los pliegues (en franjas de luz y de sombra), la sombra del frente, el galón y el fleco de latón. */
    private fun DrawScope.pano(s: SitioLibretaOrden, a: AireOrden) {
        val u = density
        val U = s.U
        val r = s.pano
        val n = 7
        val borde = Path().apply {
            moveTo(r.left, r.top); lineTo(r.right, r.top); lineTo(r.right + 1.5f * U, r.bottom)
            for (i in n downTo 1) {
                val x0 = r.left - 1.5f * U + (r.width + 3f * U) * i / n
                val x1 = r.left - 1.5f * U + (r.width + 3f * U) * (i - 1) / n
                quadraticTo((x0 + x1) / 2, r.bottom + 2.6f * U, x1, r.bottom)
            }
            close()
        }
        val paradas = Array(2 * n + 1) { i ->
            val x = r.left + r.width * i / (2 * n)
            val pliegue = if (i % 2 == 1) 0.16f else -0.3f
            (i / (2f * n)) to s.en(a, P.GRANA, Offset(x, r.center.y), pliegue, 0.5f)
        }
        translate(2.5f * U, 2f * U) { drawPath(borde, a.sombra(0.35f)) }
        drawPath(borde, Brush.horizontalGradient(*paradas, startX = r.left, endX = r.right))
        clipPath(borde) {
            drawRect(Brush.verticalGradient(listOf(a.sombra(0.5f), a.sombra(0f)), r.top, r.top + 6f * U), r.topLeft, Size(r.width, 6f * U))
            // El galón de latón, con su punteado.
            val g = Rect(r.left - 2f * U, r.bottom - 7.5f * U, r.right + 2f * U, r.bottom - 4f * U)
            drawRect(s.pincel(a, P.LATON, g, 0f, 0.5f), g.topLeft, g.size)
            drawRect(a.brillo(0.45f, s.k(a, g.center)), g.topLeft, Size(g.width, 0.8f * u))
            drawRect(a.sombra(0.4f), Offset(g.left, g.bottom - 0.9f * u), Size(g.width, 0.9f * u))
            val puntos = Path()
            var x = g.left + 2f * U
            while (x < g.right) { puntos.addOval(Rect(x - 0.7f * U, g.center.y - 0.7f * U, x + 0.7f * U, g.center.y + 0.7f * U)); x += 4f * U }
            drawPath(puntos, s.en(a, P.LATON_HONDO, g.center, 0f))
        }
        // El fleco: hilos de latón que cuelgan del borde.
        val fleco = Path()
        var x = r.left + 0.6f * U
        var q = 0
        while (x < r.right) {
            val largo = (3.6f + 1.2f * azar(971, q)) * U
            fleco.moveTo(x, r.bottom - 1f * U); fleco.lineTo(x + 0.3f * U, r.bottom + largo)
            x += 2.1f * U; q++
        }
        drawPath(fleco, s.pincel(a, P.LATON_HONDO, r, 0.1f, 0.5f), style = Stroke(1.1f * u, cap = StrokeCap.Round))
        if (a.oscuro) drawLine(a.filo(0.6f * s.kVela(r.topLeft)), Offset(r.left + 0.5f * u, r.top + 2f * U), Offset(r.left + 1.8f * U, r.bottom), 1.3f * u)
    }

    /** El capitel de acero con su collar de latón, el fuste de viga de doble T remachada y la basa (los de los pilares de la biblioteca). */
    private fun DrawScope.pie(s: SitioLibretaOrden, a: AireOrden) {
        val u = density
        val U = s.U
        // El fuste: el ala de la viga, con su luz, su sombra, el alma y dos filas de remaches.
        val fu = s.fuste
        drawRect(a.sombra(0.35f), Offset(fu.right, fu.top), Size(3f * U, fu.height))
        drawRect(s.pincel(a, P.PAVON, fu, 0.03f, 0.45f), fu.topLeft, fu.size)
        drawRect(s.en(a, P.PAVON_LUZ, fu.topLeft, 0.05f, 0.6f), fu.topLeft, Size(fu.width * 0.16f, fu.height))
        drawRect(a.sombra(0.42f), Offset(fu.right - fu.width * 0.18f, fu.top), Size(fu.width * 0.18f, fu.height))
        drawRect(a.sombra(0.25f), Offset(fu.left + fu.width * 0.47f, fu.top), Size(1.2f * u, fu.height))
        listOf(0.28f, 0.7f).forEach { fx ->
            var y = fu.top + 4f * U
            while (y < fu.bottom - 2f * U) {
                val p = Offset(fu.left + fu.width * fx, y)
                roblonOrden(p, 1.4f * U, a, s.k(a, p), P.ACERO_MEDIO, s.fr(a, p))
                y += 7f * U
            }
        }
        // El capitel: el dado de acero con su panel y su remache de latón, y el collar.
        val c = s.capitel
        drawRect(a.sombra(0.4f), Offset(c.right, c.top), Size(2.4f * U, c.height))
        drawRect(s.pincel(a, P.PAVON, c, 0.04f, 0.5f), c.topLeft, c.size)
        drawRect(a.destello(0.45f, s.k(a, c.topLeft), s.fr(a, c.topLeft)), c.topLeft, Size(1.4f * u, c.height))
        drawRect(a.sombra(0.35f), Offset(c.right - c.width * 0.2f, c.top), Size(c.width * 0.2f, c.height))
        val col = Rect(c.left - 1f * U, c.bottom - 3f * U, c.right + 1f * U, c.bottom)
        drawRect(s.pincel(a, P.LATON, col, 0f, 0.5f), col.topLeft, col.size)
        drawRect(a.brillo(0.5f, s.k(a, col.center)), Offset(col.left, col.top + 0.4f * u), Size(col.width, 0.9f * u))
        drawRect(a.sombra(0.4f), Offset(col.left, col.bottom - 0.9f * u), Size(col.width, 0.9f * u))
        roblonOrden(Offset(c.center.x, c.top + 2.6f * U), 1.4f * U, a, s.k(a, c.center), P.LATON, s.fr(a, c.center))
        // La basa: el collar de latón y el zócalo de acero, con sus remaches.
        val b = s.basa
        val cl = Rect(b.center.x - 17f * U, b.top, b.center.x + 17f * U, b.top + 3f * U)
        drawRect(s.pincel(a, P.LATON, cl, 0f, 0.4f), cl.topLeft, cl.size)
        drawRect(a.brillo(0.5f, s.k(a, cl.center)), Offset(cl.left, cl.top + 0.4f * u), Size(cl.width, 0.9f * u))
        val z = Rect(b.left, cl.bottom, b.right, b.bottom)
        drawPath(poligonoOrden(z.left + 2f * U, z.top, z.right - 2f * U, z.top, z.right, z.bottom, z.left, z.bottom), s.pincel(a, P.PAVON, z, 0f, 0.4f))
        drawLine(a.destello(0.45f, s.k(a, z.topLeft), s.fr(a, z.topLeft)), Offset(z.left + 2f * U, z.top + 0.5f * u), Offset(z.right - 2f * U, z.top + 0.5f * u), 1f * u)
        drawRect(a.sombra(0.4f), Offset(z.right - z.width * 0.18f, z.top), Size(z.width * 0.18f, z.height))
        listOf(z.left + 6f * U, z.right - 6f * U).forEach { x -> roblonOrden(Offset(x, z.center.y), 1.5f * U, a, s.k(a, Offset(x, z.center.y)), P.LATON, s.fr(a, Offset(x, z.center.y))) }
    }

    // ---------------------------------------------------------------- el brazo de vela

    /**
     * El brazo de vela, atornillado al muro a la izquierda del atril: la pletina con sus tornillos, la varilla de latón con su
     * tirante, el cubo y la arandela, y la vela gruesa con sus chorreras y su llama (la del candelero de la biblioteca: de día,
     * baja; de noche, la que alumbra el rincón).
     */
    private fun DrawScope.brazoVela(s: SitioLibretaOrden, a: AireOrden) {
        val u = density
        val U = s.U
        val vx = s.velaX
        val yb = s.arandela + 7f * U
        val pl = Rect(vx - 24f * U, yb - 9f * U, vx - 16f * U, yb + 9f * U)
        val kb = s.k(a, Offset(vx, yb)); val fb = s.fr(a, Offset(vx, yb))
        // La sombra del brazo y de la vela en el muro.
        val sd = if (a.oscuro) Offset(3f * U, 2f * U) else Offset(7f * U, 7f * U)
        drawLine(a.sombra(0.28f), Offset(vx, yb) + sd, Offset(pl.right, yb) + sd, 2.6f * U)
        if (!a.oscuro) drawRect(a.sombra(0.2f), Offset(vx - 5f * U, s.llama.y + 6f * U) + sd, Size(10f * U, s.arandela - s.llama.y - 6f * U))
        // La varilla y el tirante.
        val laton = s.en(a, P.LATON, Offset(vx + 10f * U, yb), 0f, 0.5f)
        drawLine(laton, Offset(pl.right, yb), Offset(vx, yb), 2.6f * U, StrokeCap.Round)
        drawLine(a.brillo(0.6f, kb), Offset(pl.right, yb - 0.8f * U), Offset(vx, yb - 0.8f * U), 0.8f * u)
        drawLine(a.sombra(0.4f), Offset(pl.right, yb + 1f * U), Offset(vx, yb + 1f * U), 0.8f * u)
        drawLine(s.en(a, P.LATON_HONDO, Offset(vx + 12f * U, yb + 6f * U), 0.1f), Offset(pl.right, yb + 7f * U), Offset(vx - 3f * U, yb + 0.8f * U), 1.6f * U, StrokeCap.Round)
        // La pletina con sus dos tornillos.
        drawRect(a.sombra(0.4f), pl.topLeft + Offset(1.4f * u, 1.6f * u), pl.size)
        drawRect(s.pincel(a, P.LATON_HONDO, pl, 0.15f, 0.5f), pl.topLeft, pl.size)
        drawRect(a.brillo(0.45f, kb), pl.topLeft, Size(1f * u, pl.height))
        listOf(pl.top + 3f * U, pl.bottom - 3f * U).forEach { yy -> roblonOrden(Offset(pl.center.x, yy), 1.4f * U, a, kb, P.LATON, fb) }
        // El cubo y la arandela.
        drawRect(s.en(a, P.LATON_HONDO, Offset(vx, yb), 0.1f), Offset(vx - 2.5f * U, s.arandela), Size(5f * U, yb - s.arandela))
        val ar = Rect(vx - 10f * U, s.arandela - 2.5f * U, vx + 10f * U, s.arandela + 2.5f * U)
        drawOval(a.sombra(0.35f), ar.topLeft + Offset(1f * u, 1.5f * u), ar.size)
        drawOval(laton, ar.topLeft, ar.size)
        drawOval(s.en(a, P.LATON_BRILLO, ar.center, 0f), Offset(ar.left + ar.width * 0.12f, ar.top), Size(ar.width * 0.5f, ar.height * 0.45f))
        // La vela: la cera con su lado de luz, el borde derretido, las chorreras y la mecha.
        val vela = Rect(vx - 5f * U, s.llama.y + 6f * U, vx + 5f * U, s.arandela - 1f * U)
        val kc = s.k(a, vela.center)
        val cera = s.en(a, P.CERA, vela.center, 0f, 0.5f)
        drawRect(cera, vela.topLeft, vela.size)
        if (a.oscuro) drawRect(Brush.verticalGradient(listOf(P.LLAMA.copy(alpha = 0.5f * kc), Color.Transparent), vela.top, vela.bottom), vela.topLeft, vela.size)
        else drawRect(P.LUZ_FRIA.copy(alpha = 0.45f), vela.topLeft, Size(vela.width * 0.3f, vela.height))
        drawRect(a.sombra(if (a.oscuro) 0.16f else 0.24f), Offset(vela.right - vela.width * 0.32f, vela.top), Size(vela.width * 0.32f, vela.height))
        drawOval(mezcla(cera, P.SOMBRA, 0.18f), Offset(vela.left + vela.width * 0.1f, vela.top - 1f * U), Size(vela.width * 0.8f, 2.4f * U))
        listOf(0.16f to 0.5f, 0.74f to 0.82f, 0.44f to 0.28f).forEach { (fx, fl) ->
            val xx = vela.left + vela.width * fx
            drawLine(mezcla(cera, P.LUZ_FRIA, if (a.oscuro) 0.1f else 0.3f), Offset(xx, vela.top + 0.6f * u), Offset(xx + 0.3f * u, vela.top + vela.height * fl), 1.6f * U, StrokeCap.Round)
        }
        drawLine(mezcla(cera, P.LUZ_FRIA, 0.2f), Offset(ar.left + 3f * U, ar.top + 1f * u), Offset(ar.left + 2.4f * U, ar.bottom + 4f * U), 1.8f * U, StrokeCap.Round)
        drawLine(s.en(a, P.BETUN, vela.center), Offset(vx, vela.top + 0.6f * u), Offset(vx + 0.3f * U, vela.top - 2.4f * U), 1.1f * u, StrokeCap.Round)
        with(CoronaEstanteOrden) { llama(Offset(vx + 0.3f * U, vela.top - 1.6f * U), 4.8f * U, a) }
    }

    // ---------------------------------------------------------------- la ampolleta

    /** La ampolleta de la guardia en su ménsula del muro: las dos placas de latón, los postes, el vidrio y la arena que cae. */
    fun DrawScope.ampolleta(s: SitioLibretaOrden, a: AireOrden) {
        val u = density
        val U = s.U
        val p = s.ampolleta
        val k = s.k(a, p); val fr = s.fr(a, p)
        val sd = if (a.oscuro) Offset(-4f * U, 3f * U) else Offset(6f * U, 6f * U)
        // La ménsula: la repisa y el cartabón, con su sombra en el muro.
        val men = poligonoOrden(p.x - 13f * U, p.y, p.x + 13f * U, p.y, p.x + 13f * U, p.y + 3f * U, p.x + 4f * U, p.y + 3f * U, p.x - 2f * U, p.y + 17f * U, p.x - 6f * U, p.y + 17f * U, p.x - 6f * U, p.y + 3f * U, p.x - 13f * U, p.y + 3f * U)
        translate(sd.x, sd.y) { drawPath(men, a.sombra(0.3f)) }
        drawRect(a.sombra(0.22f), Offset(p.x - 9f * U, p.y - 31f * U) + sd, Size(18f * U, 31f * U))
        drawPath(men, s.pincel(a, P.PAVON, Rect(p.x - 13f * U, p.y, p.x + 13f * U, p.y + 17f * U), 0.05f, 0.5f))
        drawLine(a.destello(0.45f, k, fr), Offset(p.x - 13f * U, p.y + 0.5f * u), Offset(p.x + 13f * U, p.y + 0.5f * u), 1f * u)
        roblonOrden(Offset(p.x - 4f * U, p.y + 10f * U), 1.3f * U, a, k, P.ACERO_MEDIO, fr)
        // Las placas de latón y los postes.
        val bajo = Rect(p.x - 9f * U, p.y - 3f * U, p.x + 9f * U, p.y)
        val alto = Rect(p.x - 9f * U, p.y - 31f * U, p.x + 9f * U, p.y - 28f * U)
        listOf(p.x - 7.2f * U, p.x + 7.2f * U).forEach { x ->
            drawLine(s.en(a, P.ACERO_HONDO, Offset(x, p.y - 15f * U), 0.1f), Offset(x, alto.bottom), Offset(x, bajo.top), 1.3f * U)
            drawLine(a.destello(0.4f, k, fr), Offset(x - 0.4f * U, alto.bottom), Offset(x - 0.4f * U, bajo.top), 0.6f * u)
        }
        // El vidrio: dos bulbos y el cuello.
        val ym = p.y - 15.5f * U
        val vid = Path().apply {
            moveTo(p.x - 5.5f * U, alto.bottom)
            cubicTo(p.x - 6.5f * U, ym - 7f * U, p.x - 1f * U, ym - 2f * U, p.x - 0.8f * U, ym)
            cubicTo(p.x - 1f * U, ym + 2f * U, p.x - 6.5f * U, ym + 7f * U, p.x - 5.5f * U, bajo.top)
            lineTo(p.x + 5.5f * U, bajo.top)
            cubicTo(p.x + 6.5f * U, ym + 7f * U, p.x + 1f * U, ym + 2f * U, p.x + 0.8f * U, ym)
            cubicTo(p.x + 1f * U, ym - 2f * U, p.x + 6.5f * U, ym - 7f * U, p.x + 5.5f * U, alto.bottom)
            close()
        }
        drawPath(vid, s.en(a, P.VIDRIO, p, -0.2f).copy(alpha = if (a.oscuro) 0.5f else 0.42f))
        clipPath(vid) {
            // La arena: lo que queda arriba, el hilo y el montón de abajo; de noche, encendida por la vela.
            val arena = if (a.oscuro) mezcla(a.luz(ARENA, k), P.LLAMA, 0.3f * k) else s.en(a, ARENA, p, 0f, 0.5f)
            drawRect(arena, Offset(p.x - 6f * U, ym - 5.5f * U), Size(12f * U, 5.5f * U))
            drawLine(arena, Offset(p.x, ym), Offset(p.x, bajo.top), 0.7f * u)
            drawPath(Path().apply {
                moveTo(p.x - 6.5f * U, bajo.top); quadraticTo(p.x, bajo.top - 9f * U, p.x + 6.5f * U, bajo.top); close()
            }, arena)
            if (a.oscuro) drawCircle(P.LLAMA.copy(alpha = 0.3f * k), 4f * U, Offset(p.x - 1f * U, bajo.top - 2f * U))
        }
        drawPath(vid, s.en(a, P.ACERO_HONDO, p, 0f).copy(alpha = 0.6f), style = Stroke(0.8f * u))
        drawLine((if (a.oscuro) P.LLAMA.copy(alpha = 0.7f * k) else P.LUZ_FRIA.copy(alpha = 0.75f)), Offset(p.x - 4f * U, alto.bottom + 2f * U), Offset(p.x - 3f * U, ym - 4f * U), 1f * u, StrokeCap.Round)
        listOf(bajo, alto).forEach { r ->
            drawRect(s.pincel(a, P.LATON, r, 0f, 0.5f), r.topLeft, r.size)
            drawRect(a.brillo(0.5f, k), r.topLeft, Size(r.width, 0.8f * u))
            drawRect(a.sombra(0.4f), Offset(r.left, r.bottom - 0.8f * u), Size(r.width, 0.8f * u))
        }
    }

    // ---------------------------------------------------------------- el escabel

    /** El escabel de acero: las cuatro patas abiertas, el travesaño y la pisa con sus franjas de peligro gastadas. */
    fun DrawScope.escabel(s: SitioLibretaOrden, a: AireOrden) {
        val u = density
        val U = s.U
        val r = s.escabel
        val k = s.k(a, r.center); val fr = s.fr(a, r.center)
        contactoOrden(Offset(r.center.x + 5f * U, r.bottom), r.width * 1.25f, 6f * U, a, 0.4f)
        // Las patas de atrás, más hondas, y las de delante.
        val hondo = s.en(a, P.PAVON_HONDO, r.center, 0f, 0.3f)
        listOf(r.left + 12f * U, r.right - 8f * U).forEach { x ->
            drawLine(hondo, Offset(x, r.top + 6f * U), Offset(x + (if (x < r.center.x) -3f else 3f) * U, r.bottom - 5f * U), 3.2f * U)
        }
        val pata = s.en(a, P.PAVON, r.center, 0.05f, 0.5f)
        listOf(-1f, 1f).forEach { lado ->
            val x0 = if (lado < 0f) r.left + 8f * U else r.right - 8f * U
            val x1 = if (lado < 0f) r.left + 1f * U else r.right - 1f * U
            drawPath(poligonoOrden(x0 - 2.4f * U, r.top + 7f * U, x0 + 2.4f * U, r.top + 7f * U, x1 + 2.4f * U, r.bottom, x1 - 2.4f * U, r.bottom), pata)
            drawLine(a.destello(0.4f, k, fr), Offset(x0 - 2.4f * U, r.top + 7f * U), Offset(x1 - 2.4f * U, r.bottom), 0.9f * u)
            drawRect(s.en(a, P.ACERO_HONDO, r.center), Offset(x1 - 3f * U, r.bottom - 2f * U), Size(6f * U, 2f * U))
        }
        // El travesaño y la pisa.
        travesano(s, a, Rect(r.left + 4.5f * U, r.top + 26f * U, r.right - 4.5f * U, r.top + 31f * U), k, fr)
        val top = Rect(r.left, r.top, r.right, r.top + 4f * U)
        drawRect(s.pincel(a, P.ACERO_MEDIO, top, 0.15f, 0.6f), top.topLeft, top.size)
        drawRect(a.destello(0.4f, k, fr), top.topLeft, Size(top.width, 0.8f * u))
        travesano(s, a, Rect(r.left, top.bottom, r.right, top.bottom + 6f * U), k, fr)
        if (a.oscuro) drawLine(a.filo(0.6f * s.kVela(r.topLeft)), Offset(r.left, r.top + 0.5f * u), Offset(r.right - 10f * U, r.top + 0.5f * u), 1f * u)
    }

    /** Un frente de chapa con las franjas de peligro gastadas, en diagonal de un solo sentido. */
    private fun DrawScope.travesano(s: SitioLibretaOrden, a: AireOrden, r: Rect, k: Float, fr: Float) {
        val u = density
        val U = s.U
        drawRect(a.sombra(0.4f), r.topLeft + Offset(1.4f * u, 1.8f * u), r.size)
        drawRect(s.en(a, P.BETUN, r.center, 0f, 0.3f), r.topLeft, r.size)
        val franjas = Path()
        var x = r.left - r.height
        while (x < r.right) {
            franjas.addPath(poligonoOrden(x, r.bottom, x + 3.5f * U, r.bottom, x + 3.5f * U + r.height, r.top, x + r.height, r.top))
            x += 7f * U
        }
        clipPath(Path().apply { addRect(r) }) {
            drawPath(franjas, s.en(a, P.PELIGRO, r.center, -0.1f, 0.5f))
            for (q in 0 until 4) {
                val gx = r.left + r.width * azar(981 + r.top.toInt() % 7, q)
                drawRect(s.en(a, P.ACERO_HONDO, r.center).copy(alpha = 0.55f), Offset(gx, r.top + r.height * 0.2f), Size((3f + 5f * azar(982, q)) * U, r.height * 0.6f))
            }
        }
        drawRect(a.destello(0.3f, k, fr), r.topLeft, Size(r.width, 0.7f * u))
    }

    // ---------------------------------------------------------------- los códices viejos

    /** Los dos códices llenos de otros años, tumbados al pie del atril: el lomo de cuero con sus nervios y la tapa de chapa encima. */
    fun DrawScope.viejos(s: SitioLibretaOrden, a: AireOrden) {
        val U = s.U
        val p = s.viejos
        contactoOrden(Offset(p.x + 4f * U, p.y), 90f * U, 7f * U, a, 0.45f)
        tumbado(s, a, Rect(p.x - 38f * U, p.y - 14f * U, p.x + 36f * U, p.y), P.CUERO_PARDO, false)
        tumbado(s, a, Rect(p.x - 30f * U, p.y - 26f * U, p.x + 30f * U, p.y - 14f * U), P.GRANA_HONDA, true)
    }

    /**
     * Un códice tumbado: la tapa de arriba vista desde lo alto (chapa con sus cantoneras de latón) y, de frente, el lomo de cuero
     * con sus nervios ([lomo]) o el canto de las láminas entre las dos tapas de chapa, con alguna azul.
     */
    private fun DrawScope.tumbado(s: SitioLibretaOrden, a: AireOrden, r: Rect, cuero: Color, lomo: Boolean) {
        val u = density
        val U = s.U
        val k = s.k(a, r.center); val fr = s.fr(a, r.center)
        val d = Offset(-5.6f * U, -3.4f * U)
        val arriba = poligonoOrden(r.left, r.top, r.right, r.top, r.right + d.x, r.top + d.y, r.left + d.x, r.top + d.y)
        drawPath(arriba, s.en(a, P.PAVON, Offset(r.center.x, r.top), 0.18f, 0.6f))
        drawLine(a.destello(0.45f, k, fr), Offset(r.left + d.x, r.top + d.y), Offset(r.right + d.x, r.top + d.y), 0.9f * u)
        listOf(r.left + 1f * U, r.right - 9f * U).forEach { x ->
            drawPath(poligonoOrden(x, r.top, x + 8f * U, r.top, x + 8f * U + d.x, r.top + d.y, x + d.x, r.top + d.y), s.en(a, P.LATON, Offset(x, r.top), 0.05f, 0.5f))
        }
        // El lado de la izquierda (el grueso, en escorzo), en sombra.
        drawPath(poligonoOrden(r.left, r.top, r.left + d.x, r.top + d.y, r.left + d.x, r.bottom + d.y, r.left, r.bottom), s.en(a, if (lomo) P.PAVON else cuero, r.centerLeft, -0.25f, 0.3f))
        if (lomo) {
            // El lomo redondo: claro arriba, hondo abajo, con los nervios.
            drawRect(Brush.verticalGradient(listOf(s.en(a, cuero, r.topLeft, 0.2f, 0.5f), s.en(a, cuero, r.center, 0f, 0.4f), s.en(a, cuero, r.bottomLeft, -0.45f, 0.3f)), r.top, r.bottom), r.topLeft, r.size)
            for (i in 1..4) {
                val x = r.left + r.width * i / 5f
                drawRect(a.sombra(0.4f), Offset(x + 1.4f * U, r.top + 1f * U), Size(1f * u, r.height - 2f * U))
                drawRect(s.en(a, cuero, Offset(x, r.top), 0.3f, 0.6f), Offset(x - 1f * U, r.top + 0.6f * U), Size(2.2f * U, r.height - 1.2f * U))
            }
        } else {
            // El canto de las láminas entre las dos tapas: el papel con sus rayas y alguna azul.
            val papel = Rect(r.left + 1f * U, r.top + 2f * U, r.right - 1f * U, r.bottom - 2f * U)
            drawRect(s.en(a, P.PAPEL, papel.center, -0.05f, 0.5f), papel.topLeft, papel.size)
            val rayas = Path()
            var y = papel.top + 1.4f * U
            while (y < papel.bottom - 0.5f * U) { rayas.moveTo(papel.left, y); rayas.lineTo(papel.right, y); y += 1.6f * U }
            drawPath(rayas, s.en(a, P.LONA, papel.center, -0.15f).copy(alpha = 0.6f), style = Stroke(0.5f * u))
            listOf(0.35f, 0.62f).forEach { fy -> drawRect(s.en(a, P.AZUL_PLANO, papel.center), Offset(papel.left, papel.top + papel.height * fy), Size(papel.width, 1.2f * U)) }
            drawRect(a.sombra(0.3f), Offset(papel.left, papel.bottom - 2f * U), Size(papel.width, 2f * U))
            drawRect(s.en(a, P.PAVON, r.center, 0.05f), r.topLeft, Size(r.width, 2f * U))
            drawRect(s.en(a, P.PAVON_HONDO, r.center, 0f), Offset(r.left, r.bottom - 2f * U), Size(r.width, 2f * U))
        }
        if (a.oscuro) drawLine(P.GUARDIA.copy(alpha = 0.6f * fr), Offset(r.left + d.x, r.top + d.y), Offset(r.right + d.x, r.top + d.y), 1f * u)
    }
}
