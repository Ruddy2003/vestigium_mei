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
import androidx.compose.ui.graphics.drawscope.clipRect
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaRomano as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * El rincón de la libreta de Roma antigua, sin el pupitre ni el volumen: la pared al fresco del tablinum (el friso negro con su
 * tallo pintado, el paño rojo con su doble filete ocre, el zócalo negro jaspeado), el vano con un trozo del atrio y su pilastra,
 * el piso de cocciopesto con sus teselas, las sombras del pupitre y el candelabro alto con la lucerna. Se pinta una vez en la
 * imagen guardada ([MuebleLibretaRomano]).
 */
internal object RinconLibretaRomano {

    fun DrawScope.rincon(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        pano(s, l)
        marcos(s, l)
        friso(s, l)
        zocalo(s, l)
        atrio(s, l)
        impluvio(s, l)
        columna(s, l)
        pilastra(s, l)
        piso(s, l)
        teselas(s, l)
        sombrasDelPupitre(s, l)
        candelabroSombra(s, l)
        candelabroPie(s, l)
        candelabroFuste(s, l)
        lucerna(s, l)
    }

    // ---------------------------------------------------------------- la pared

    /** El paño rojo, pintado con su luz punto a punto, y las pinceladas del fresco. */
    private fun DrawScope.pano(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val r = Rect(s.costado - 1f, s.friso, s.w, s.zocalo)
        mapaLuzRomano(r, 4f * U) { p -> l.c(P.ROJO, p, pared = true) }
        val hondo = if (l.oscuro) P.NOCHE else P.ROJO_HONDO
        val claro = if (l.oscuro) l.noche(P.ROJO_LUZ, 0.3f, 0f) else P.ROJO_LUZ
        pinceladas(r, hondo, 5101, 54, U * 1.6f, if (l.oscuro) 0.05f else 0.09f)
        pinceladas(r, claro, 5102, 42, U * 1.7f, if (l.oscuro) 0.035f else 0.09f)
        // Unas aguas del revoque, verticales y tenues, que dicen que es una pared vieja.
        for (k in 0 until 9) {
            val x = r.left + r.width * azar(5103, k)
            val y0 = r.top + r.height * 0.3f * azar(5104, k)
            drawLine(hondo.copy(alpha = if (l.oscuro) 0.04f else 0.05f), Offset(x, y0), Offset(x + 2f * U * (azar(5105, k) - 0.5f), y0 + r.height * (0.3f + 0.5f * azar(5106, k))), (2f + 4f * azar(5107, k)) * U, StrokeCap.Round)
        }
    }

    /** Una raya pintada de [a] a [b] en trozos, cada uno con su luz (así el filete se enciende junto a la lucerna y se hunde lejos). */
    private fun DrawScope.raya(s: SitioLibretaRomano, l: LuzLibretaRomano, base: Color, a: Offset, b: Offset, grosor: Float, alfa: Float = 1f) {
        val n = (((b - a).getDistance()) / (14f * s.U)).toInt().coerceIn(1, 40)
        for (k in 0 until n) {
            val p0 = a + (b - a) * (k / n.toFloat()); val p1 = a + (b - a) * ((k + 1) / n.toFloat())
            drawLine(l.c(base, (p0 + p1) / 2f, pared = true).copy(alpha = alfa), p0, p1, grosor)
        }
    }

    /** Los marcos del paño: el doble filete ocre del paño del medio y las bandas negras con su tallo entre paños. */
    private fun DrawScope.marcos(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val der = minOf(s.w - 7f * U, s.candelabro + 18f * U)
        val izq = maxOf(s.costado + 12f * U, 2f * s.cx - der)
        val arriba = 28f * U; val abajo = 168f * U
        for ((d, g, base) in listOf(Triple(0f, 1.3f, P.FILETE), Triple(3.2f, 0.6f, P.CREMA))) {
            val r = Rect(izq + d * U, arriba + d * U, der - d * U, abajo - d * U)
            raya(s, l, base, r.topLeft, r.topRight, g * U); raya(s, l, base, r.bottomLeft, r.bottomRight, g * U)
            raya(s, l, base, r.topLeft, r.bottomLeft, g * U); raya(s, l, base, r.topRight, r.bottomRight, g * U)
        }
        // Las bandas negras entre paños, si caben, con un tallo fino y sus botones.
        listOf(izq - 10f * U, der + 4f * U).forEach { x ->
            if (x < s.costado + 3f * U || x + 6f * U > s.w + 1f) return@forEach
            val r = Rect(x, s.friso + 1.5f * U, x + 6f * U, s.zocalo)
            drawRect(l.c(P.NEGRO, r.center, pared = true), r.topLeft, r.size)
            raya(s, l, P.BOTON, Offset(r.center.x, r.top + 6f * U), Offset(r.center.x, r.bottom - 6f * U), 0.7f * U, 0.85f)
            var y = r.top + 12f * U
            while (y < r.bottom - 8f * U) { drawCircle(l.c(P.BOTON, Offset(r.center.x, y), pared = true), 1.2f * U, Offset(r.center.x, y)); y += 22f * U }
        }
    }

    /** El friso negro de arriba, con su tallo verde pintado (hojitas y botones ocres, sin figuras) y el filete de su pie. */
    private fun DrawScope.friso(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val r = Rect(s.costado - 1f, 0f, s.w, s.friso)
        mapaLuzRomano(r, 4f * U) { p -> l.c(P.NEGRO, p, pared = true) }
        pinceladas(r, if (l.oscuro) P.NOCHE else P.NEGRO_LUZ, 5110, 18, U * 1.4f, 0.12f)
        raya(s, l, P.FILETE, Offset(r.left, 4f * U), Offset(r.right, 4f * U), 0.6f * U, 0.7f)
        // El tallo: una onda que corre a lo largo, con un par de hojitas en cada vuelta y un botón cada dos.
        val y = 12f * U; val paso = 16f * U
        var x = r.left - (r.left % paso)
        var k = 0
        while (x < r.right) {
            val m = Offset(x + paso / 2f, y)
            val tallo = l.c(P.TALLO, m, pared = true)
            val arc = Path().apply { moveTo(x, y); quadraticTo(x + paso / 4f, y + (if (k % 2 == 0) -2.6f else 2.6f) * U, x + paso / 2f, y); quadraticTo(x + paso * 0.75f, y + (if (k % 2 == 0) 2.6f else -2.6f) * U, x + paso, y) }
            drawPath(arc, tallo, style = Stroke(0.7f * U))
            val hoja = Offset(x + paso * 0.25f, y + (if (k % 2 == 0) -3.6f else 3.6f) * U)
            drawOval(tallo, Offset(hoja.x - 1.6f * U, hoja.y - 0.7f * U), Size(3.2f * U, 1.4f * U))
            if (k % 2 == 0) {
                drawCircle(l.c(P.BOTON, m, pared = true), 1.15f * U, Offset(x + paso * 0.75f, y + 3.4f * U))
                drawCircle(l.c(P.CREMA, m, pared = true).copy(alpha = 0.7f), 0.45f * U, Offset(x + paso * 0.75f - 0.3f * U, y + 3.1f * U))
            }
            x += paso; k++
        }
        // El filete ocre del pie del friso y su raya crema.
        raya(s, l, P.FILETE, Offset(r.left, s.friso + 0.75f * U), Offset(r.right, s.friso + 0.75f * U), 1.5f * U)
        raya(s, l, P.CREMA, Offset(r.left, s.friso + 2f * U), Offset(r.right, s.friso + 2f * U), 0.5f * U, 0.6f)
    }

    /** El zócalo negro, jaspeado como mármol de imitación, con sus paños de filete y el filete ocre de arriba. */
    private fun DrawScope.zocalo(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val r = Rect(s.costado - 1f, s.zocalo, s.w, s.piso)
        mapaLuzRomano(r, 4f * U) { p -> l.c(P.NEGRO, p, pared = true) }
        // El jaspe: manchas alargadas y vetas sesgadas de los colores del mármol que imita.
        P.JASPES.forEachIndexed { i, c -> pinceladas(r, l.c(c, r.center, pared = true), 5120 + i, 7, U * 1.1f, if (l.oscuro) 0.1f else 0.13f) }
        clipRect(r.left, r.top, r.right, r.bottom) {
            for (k in 0 until 70) {
                val p = Offset(r.left + r.width * azar(5125, k), r.top + r.height * azar(5126, k))
                val c = l.c(P.JASPES[k % P.JASPES.size], p, pared = true).copy(alpha = 0.35f)
                drawLine(c, p, p + Offset((4f + 8f * azar(5127, k)) * U, (-2f - 3f * azar(5128, k)) * U), (0.4f + 0.5f * azar(5129, k)) * U, StrokeCap.Round)
            }
        }
        // Los paños del zócalo, con su filete fino, y en cada uno un rombo.
        var x = s.costado + 6f * U
        while (x < s.w - 20f * U) {
            val pr = Rect(x, s.zocalo + 6f * U, minOf(x + 62f * U, s.w - 4f * U), s.piso - 6f * U)
            raya(s, l, P.FILETE, pr.topLeft, pr.topRight, 0.6f * U, 0.55f); raya(s, l, P.FILETE, pr.bottomLeft, pr.bottomRight, 0.6f * U, 0.55f)
            raya(s, l, P.FILETE, pr.topLeft, pr.bottomLeft, 0.6f * U, 0.55f); raya(s, l, P.FILETE, pr.topRight, pr.bottomRight, 0.6f * U, 0.55f)
            if (pr.width > 30f * U) {
                val c = pr.center; val a = pr.width * 0.3f; val b = pr.height * 0.32f
                drawPath(Path().apply { moveTo(c.x - a, c.y); lineTo(c.x, c.y - b); lineTo(c.x + a, c.y); lineTo(c.x, c.y + b); close() },
                    l.c(P.ROJO, c, pared = true).copy(alpha = 0.55f), style = Stroke(0.6f * U))
            }
            x += 66f * U
        }
        raya(s, l, P.FILETE, Offset(r.left, s.zocalo + 0.75f * U), Offset(r.right, s.zocalo + 0.75f * U), 1.5f * U)
        raya(s, l, P.CREMA, Offset(r.left, s.zocalo - 0.6f * U), Offset(r.right, s.zocalo - 0.6f * U), 0.5f * U, 0.6f)
    }

    // ---------------------------------------------------------------- el vano y el atrio

    /** El color de algo del atrio: de día, al sol abajo y en la sombra del tejado arriba; de noche, la luna del compluvio. */
    private fun atrioColor(s: SitioLibretaRomano, l: LuzLibretaRomano, base: Color, p: Offset, sol: Float): Color =
        if (!l.oscuro) mezcla(mezcla(base, P.SOMBRA, 0.3f), mezcla(base, P.SOL, 0.35f), sol)
        else l.noche(base, 0f, (0.1f + 0.46f * sol).coerceIn(0f, 1f))

    /** Cuánto sol (o luna) hay en un punto del atrio: la sombra del tejado baja en diagonal hacia la derecha. */
    private fun solAtrio(s: SitioLibretaRomano, p: Offset): Float {
        val borde = 86f * s.U + p.x * 0.55f
        return suaveRomano((p.y - borde) / (5f * s.U) + 0.5f)
    }

    /** Lo que se ve por el vano: la pared del fondo del atrio con su zócalo rojo y su piso de losas. */
    private fun DrawScope.atrio(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val fondo = 150f * U
        clipRect(0f, 0f, s.vano + 1f, s.piso) {
            mapaLuzRomano(Rect(0f, 0f, s.vano + 1f, fondo), 3f * U) { p -> atrioColor(s, l, P.REVOQUE, p, solAtrio(s, p)) }
            mapaLuzRomano(Rect(0f, 128f * U, s.vano + 1f, fondo), 3f * U) { p -> atrioColor(s, l, P.ROJO, p, solAtrio(s, p)) }
            drawLine(atrioColor(s, l, P.FILETE, Offset(s.vano / 2f, 128f * U), 0.6f), Offset(0f, 128f * U), Offset(s.vano, 128f * U), 0.8f * U)
            mapaLuzRomano(Rect(0f, fondo, s.vano + 1f, s.piso), 3f * U) { p -> atrioColor(s, l, P.LOSA, p, 0.55f + 0.45f * solAtrio(s, p)) }
            // Las losas, en escorzo: las juntas a lo hondo van al punto de fuga (arriba, al medio del cuadro) y las de través se
            // aprietan hacia el fondo; alguna losa, de otro tono.
            val junta = atrioColor(s, l, mezcla(P.LOSA, P.SOMBRA, 0.5f), Offset(s.vano / 2f, 190f * U), 0.5f).copy(alpha = 0.32f)
            val fuga = Offset(s.cx, 30f * U)
            fun alFondo(x: Float, y: Float) = x + (fuga.x - x) * (s.piso - y) / (s.piso - fuga.y)
            val filas = listOf(0f, 0.2f, 0.45f, 0.72f, 1f)
            for (j in 1 until filas.size - 1) {
                val y = fondo + (s.piso - fondo) * filas[j]
                drawLine(junta, Offset(0f, y), Offset(s.vano, y + 0.3f * U), 0.5f * U)
            }
            var i = 0
            while (i < 12) {
                val x = -70f * U + i * 17f * U
                val tono = azar(5151, i)
                if (tono > 0.72f) {
                    val y0 = fondo + (s.piso - fondo) * filas[1 + (i % 3)]; val y1 = fondo + (s.piso - fondo) * filas[2 + (i % 3)]
                    drawPath(Path().apply {
                        moveTo(alFondo(x, y0), y0); lineTo(alFondo(x + 17f * U, y0), y0); lineTo(alFondo(x + 17f * U, y1), y1); lineTo(alFondo(x, y1), y1); close()
                    }, atrioColor(s, l, mezcla(P.LOSA, P.SOMBRA, 0.25f), Offset(x, y0), 0.6f).copy(alpha = 0.3f))
                }
                drawLine(junta, Offset(alFondo(x, fondo), fondo), Offset(x, s.piso), 0.5f * U)
                i++
            }
        }
        // El umbral de mármol, de lado a lado del vano, y su canto.
        val umbral = Rect(-2f, s.piso - 5f * U, s.costado, s.piso + 2f * U)
        drawRect(l.c(P.MARMOL, umbral.center), umbral.topLeft, umbral.size)
        drawLine(l.filoIzq(umbral.topLeft, 0.6f), Offset(umbral.left, umbral.top + 0.4f * U), Offset(umbral.right, umbral.top + 0.4f * U), 0.8f * U)
        drawRect(l.sombra(0.3f), Offset(umbral.left, umbral.bottom - 1.2f * U), Size(umbral.width, 1.2f * U))
    }

    /** El borde del impluvio con su agua, al pie de la pared del fondo, si el vano es ancho: el cielo (o la luna) en el agua. */
    private fun DrawScope.impluvio(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        if (s.vano < 30f * U) return
        val borde = Rect(-2f, 176f * U, s.vano * 0.72f, 192f * U)
        clipRect(0f, 0f, s.vano, s.piso) {
            drawRect(atrioColor(s, l, P.MARMOL, borde.center, 0.9f), borde.topLeft, borde.size)
            val agua = Rect(borde.left, borde.top + 2.4f * U, borde.right - 3f * U, borde.bottom - 3.4f * U)
            // El agua: el cielo arriba y lo hondo abajo; de noche, la raya de la luna.
            val cielo = if (l.oscuro) Color(0xFF2A3550) else Color(0xFFB9CBD3)
            val hondo = if (l.oscuro) Color(0xFF0E1220) else Color(0xFF4E6A6E)
            drawRect(Brush.verticalGradient(listOf(cielo, hondo), agua.top, agua.bottom), agua.topLeft, agua.size)
            val brillo = if (l.oscuro) P.LUNA.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.6f)
            drawLine(brillo, Offset(agua.left + agua.width * 0.3f, agua.top + agua.height * 0.45f), Offset(agua.left + agua.width * 0.72f, agua.top + agua.height * 0.45f), 0.7f * U, StrokeCap.Round)
            drawLine(brillo.copy(alpha = brillo.alpha * 0.5f), Offset(agua.left + agua.width * 0.4f, agua.top + agua.height * 0.7f), Offset(agua.left + agua.width * 0.6f, agua.top + agua.height * 0.7f), 0.6f * U, StrokeCap.Round)
            drawRect(l.sombra(0.35f), Offset(agua.left, agua.top), Size(agua.width, 0.9f * U))
        }
    }

    /** Una columna del atrio, estucada y con estrías, al sol por la izquierda (de noche, la luna). */
    private fun DrawScope.columna(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        if (s.vano < 26f * U) return
        val x = s.vano * 0.38f; val an = minOf(10f * U, s.vano * 0.28f)
        val base = 172f * U
        clipRect(0f, 0f, s.vano, s.piso) {
            val p = Offset(x, base * 0.6f)
            val luz = atrioColor(s, l, P.ESTUCO, p, 1f); val sombra = atrioColor(s, l, P.ESTUCO, p, 0.1f)
            val medio = atrioColor(s, l, P.ESTUCO, p, 0.55f)
            drawRect(Brush.horizontalGradient(listOf(medio, luz, medio, sombra), x - an / 2f, x + an / 2f), Offset(x - an / 2f, 0f), Size(an, base))
            var k = 1
            while (k < 5) { val fx = x - an / 2f + an * k / 5f; drawLine(sombra.copy(alpha = 0.35f), Offset(fx, 0f), Offset(fx, base - 6f * U), 0.5f * U); k++ }
            // La basa y su sombra en las losas.
            drawRect(atrioColor(s, l, P.ESTUCO, Offset(x, base), 0.8f), Offset(x - an * 0.7f, base - 3f * U), Size(an * 1.4f, 3f * U))
            drawOval(l.sombra(0.3f), Offset(x - an * 0.4f, base - 0.6f * U), Size(an * 1.8f, 2.4f * U))
        }
    }

    /** La pilastra del vano: su cara de estuco ocre con el zócalo negro abajo, el costado en sombra y su sombra en el paño. */
    private fun DrawScope.pilastra(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val cara = Rect(s.vano, 0f, s.pilastra, s.piso)
        mapaLuzRomano(Rect(cara.left, 0f, cara.right, s.zocalo), 3f * U) { p -> l.c(P.GIALLO, p, pared = true) }
        mapaLuzRomano(Rect(cara.left, s.zocalo, cara.right, s.piso), 3f * U) { p -> l.c(P.NEGRO, p, pared = true) }
        drawLine(l.c(P.FILETE, Offset(cara.center.x, s.zocalo)), Offset(cara.left, s.zocalo + 0.7f * U), Offset(cara.right, s.zocalo + 0.7f * U), 1.4f * U)
        // El filete rojo de la cara, un poco adentro, como en el fresco.
        drawRect(l.c(P.ROJO, cara.center, pared = true).copy(alpha = 0.8f), Offset(cara.left + 2.4f * U, 6f * U), Size(cara.width - 4.8f * U, s.zocalo - 10f * U), style = Stroke(0.7f * U))
        // El costado: hacia el cuarto, en sombra de día; de noche, apenas lo toca la lucerna.
        val costado = Rect(s.pilastra, 0f, s.costado, s.piso)
        val c0 = if (l.oscuro) l.noche(P.GIALLO_CANTO, s.calido(costado.center, true) * 0.6f, 0f) else l.dia(mezcla(P.GIALLO_CANTO, P.SOMBRA, 0.3f), 0.6f)
        drawRect(c0, costado.topLeft, Size(costado.width, s.zocalo))
        drawRect(if (l.oscuro) hundidoRomano(P.NEGRO) else mezcla(P.NEGRO, P.SOMBRA, 0.2f), Offset(costado.left, s.zocalo), Size(costado.width, s.piso - s.zocalo))
        // El canto que mira al vano: el sol o la luna lo dibujan de arriba abajo (la luna, decidida, con su resplandor en la cara).
        if (l.oscuro) drawLine(l.filoLuna(Offset(s.vano, 120f * U), 0.14f), Offset(s.vano + 1.8f * U, 0f), Offset(s.vano + 1.8f * U, s.piso), 2.8f * U)
        drawLine(if (l.oscuro) l.filoLuna(Offset(s.vano, 120f * U), 0.7f) else l.filoIzq(Offset(s.vano, 120f * U), 0.8f), Offset(s.vano + 0.5f * U, 0f), Offset(s.vano + 0.5f * U, s.piso), 1f * U)
        drawLine(l.sombra(0.4f), Offset(s.pilastra, 0f), Offset(s.pilastra, s.piso), 0.6f * U)
        // Su sombra en el paño, a la derecha (de día).
        if (!l.oscuro) drawRect(Brush.horizontalGradient(listOf(l.sombra(0.34f), l.sombra(0f)), s.costado, s.costado + 9f * U), Offset(s.costado, 0f), Size(9f * U, s.piso))
    }

    // ---------------------------------------------------------------- el piso

    private fun DrawScope.piso(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val r = Rect(0f, s.piso, s.w, s.h)
        mapaLuzRomano(r, 4f * U) { p -> l.piso(P.COCCIO, p) }
        pinceladas(r, if (l.oscuro) P.NOCHE else P.COCCIO_HONDO, 5130, 40, U * 1.3f, if (l.oscuro) 0.045f else 0.12f)
        pinceladas(r, if (l.oscuro) l.noche(P.COCCIO, 0.3f, 0f) else mezcla(P.COCCIO, P.SOL, 0.3f), 5131, 30, U * 1.3f, if (l.oscuro) 0.05f else 0.1f)
        // El encuentro con la pared: una raya honda.
        drawRect(Brush.verticalGradient(listOf(l.sombra(0.45f), l.sombra(0f)), s.piso, s.piso + 4f * U), Offset(s.costado, s.piso), Size(s.w - s.costado, 4f * U))
    }

    /**
     * Las teselas blancas del cocciopesto: una hilera corrida junto a la pared y, en el resto, al tresbolillo, cada vez más
     * separadas hacia delante (el escorzo). Cada una con su luz.
     */
    private fun DrawScope.teselas(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val hondo = s.h - s.piso
        // La hilera junto a la pared: teselas sueltas, de tamaño y hueco desparejos.
        var x = 0f; var i = 0
        while (x < s.w) {
            val p = Offset(x, s.piso + 3.4f * U + (azar(5139, i) - 0.5f) * 0.6f * U)
            val an = (0.9f + 0.7f * azar(5138, i)) * U
            drawRect(l.piso(P.TESELA, p).copy(alpha = 0.7f + 0.2f * azar(5137, i)), Offset(x, p.y), Size(an, 0.8f * U))
            x += an + (1.6f + 1.4f * azar(5136, i)) * U; i++
        }
        // En el resto, al tresbolillo, cada vez más separadas hacia delante; algunas faltan, otras se corren.
        for (j in 1..7) {
            val t = (j / 7.4f).pow(1.2f)
            val y = s.piso + 7f * U + (hondo - 7f * U) * t
            val esc = 0.8f + 0.2f * t
            val paso = 15f * U * esc
            var xx = s.cx - paso * 30 + (if (j % 2 == 0) paso / 2f else 0f)
            var k = 0
            while (xx < s.w + paso) {
                if (xx > -paso && azar(5141 + j, k) > 0.12f) {
                    val q = Offset(xx + (azar(5140 + j, k) - 0.5f) * 3f * U, y + (azar(5142 + j, k) - 0.5f) * 1.2f * U)
                    val an = (0.9f + 0.5f * azar(5143 + j, k)) * U * esc
                    drawRect(l.piso(P.TESELA, q).copy(alpha = 0.55f + 0.3f * azar(5144 + j, k)), Offset(q.x - an / 2f, q.y - 0.4f * U * esc), Size(an, 0.8f * U * esc))
                }
                xx += paso; k++
            }
        }
    }

    /** Una subida blanda de 0 a 1 a través de un borde: 0 a [b] por fuera, 1 a [b] por dentro ([d], cuánto se entra). */
    private fun borde(d: Float, b: Float): Float = suaveRomano(0.5f + d / (2f * b))

    /** La mitad del ancho del pupitre a la altura [y]: la bandeja, el tablero que se abre hacia delante, el listón y la faja. */
    private fun mitadPupitre(s: SitioLibretaRomano, y: Float): Float = when {
        y < s.tabAtras -> s.mitadAtras - 1f * s.U
        y < s.tabDelante -> s.mitadAtras + (s.mitadDelante - s.mitadAtras) * (y - s.tabAtras) / (s.tabDelante - s.tabAtras)
        else -> s.mitadDelante + 2f * s.U
    }

    /**
     * Cuánto cae el punto ([x], [y]) dentro de la silueta del pupitre, de 0 a 1 con un borde blando de [b]: el tablero con su
     * bandeja, su listón y su faja; debajo, las cuatro patas y la repisa.
     */
    private fun silueta(s: SitioLibretaRomano, x: Float, y: Float, b: Float): Float {
        val U = s.U
        val ax = abs(x - s.cx)
        val tablero = borde(mitadPupitre(s, y) - ax, b) * borde(y - s.bandeja, b) * borde(s.faja.bottom - y, b)
        if (y < s.faja.bottom - b) return tablero
        val patas = maxOf(borde(4.6f * U - abs(ax - s.pataDelante), b), borde(3.4f * U - abs(ax - s.pataAtras), b))
        val repisa = borde(s.pataDelante - ax, b) * borde(y - s.repisa, b) * borde(s.repisaFrente + 5f * U - y, b)
        return maxOf(tablero, patas, repisa)
    }

    /**
     * Lo que el pupitre echa en la pared y en el piso. En la pared, una sola sombra blanda con su forma, corrida hacia donde no
     * llega la luz (de día, a la derecha y abajo; de noche, a la izquierda: la lucerna), y el hondo de debajo del tablero; se pinta
     * punto a punto, sin lo que tapa el pupitre mismo.
     */
    private fun DrawScope.sombrasDelPupitre(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val dx = if (l.oscuro) -1f else 1f
        val corre = Offset((if (l.oscuro) -11f else 9f) * U, (if (l.oscuro) 2f else 5f) * U)
        val b = (if (l.oscuro) 6f else 4f) * U
        val fuerza = if (l.oscuro) 0.26f else 0.3f
        val lejos = s.mitadDelante + 2f * U + abs(corre.x) + 2f * b
        val cerca = s.pataAtras + 16f * U
        val r = Rect(maxOf(s.costado, s.cx - (if (l.oscuro) lejos else cerca)), s.bandeja + corre.y - 2f * b, s.cx + (if (l.oscuro) cerca else lejos), s.piso)
        mapaLuzRomano(r, 2.5f * U) { p ->
            val ax = abs(p.x - s.cx)
            if (p.y > s.bandeja + 3f * U && p.y < s.faja.bottom - 2f * U && ax < mitadPupitre(s, p.y) - 3f * U) Color.Transparent
            else {
                val t = ((p.y - s.faja.bottom) / (s.piso - s.faja.bottom)).coerceIn(0f, 1f)
                val hondo = borde(s.pataAtras + 8f * U - ax, 6f * U) * borde(p.y - s.faja.bottom, 3f * U) * (0.26f + 0.12f * t)
                l.sombra(maxOf(fuerza * silueta(s, p.x - corre.x, p.y - corre.y, b), hondo))
            }
        }
        // En el piso, debajo del pupitre.
        drawOval(l.sombra(0.34f), Offset(s.cx - 124f * U + dx * 6f * U, s.piso + 6f * U), Size(248f * U, 30f * U))
        drawOval(l.sombra(0.22f), Offset(s.cx - 132f * U + dx * 10f * U, s.piso + 2f * U), Size(264f * U, 40f * U))
    }

    // ---------------------------------------------------------------- el candelabro y la lucerna

    /**
     * De día, la sombra del candelabro: una sola, blanda y fina como el fuste, que va por el piso del pie a la pared y sube derecha
     * por ella a su derecha, más ancha en los nudos y, arriba, con la del platillo y la lucerna. De noche no hay: la lucerna es la luz.
     */
    private fun DrawScope.candelabroSombra(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        if (l.oscuro) return
        val U = s.U; val x = s.candelabro
        val xs = x + 9f * U; val dy = 5f * U
        val pie = Offset(x + 2f * U, 236f * U); val pared = Offset(xs, s.piso)
        mapaLuzRomano(Rect(x - 10f * U, 56f * U, x + 27f * U, 246f * U), 1.25f * U) { p ->
            val k = if (p.y < s.piso) {
                var an = 1.7f * U
                var yn = 86f * U + dy
                while (yn < 212f * U) { val t = (p.y - yn) / (1.4f * U); an = maxOf(an, 1.7f * U + 1.3f * U * exp(-t * t)); yn += 30f * U }
                val f = (p.x - xs) / an
                val fuste = exp(-f * f) * borde(p.y - 64f * U - dy, 2f * U)
                val ex = (p.x - x - 8f * U) / (13f * U); val ey = (p.y - 60f * U - dy) / (4.6f * U)
                maxOf(fuste, borde(1f - sqrt(ex * ex + ey * ey), 0.3f))
            } else {
                // En el piso, del pie al arranque de la pared: la distancia a ese tramo, con el borde blando.
                val ab = pared - pie
                val t = (((p - pie).x * ab.x + (p - pie).y * ab.y) / (ab.x * ab.x + ab.y * ab.y)).coerceIn(0f, 1f)
                borde(1.6f * U - (p - (pie + ab * t)).getDistance(), 1.6f * U)
            }
            if (k < 0.01f) Color.Transparent else l.sombra(0.22f * k)
        }
    }

    /** El pie del candelabro: tres patas de voluta que terminan en un disco, y el cubo de donde sale el fuste. */
    private fun DrawScope.candelabroPie(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U; val x = s.candelabro
        val bronce = l.c(P.BRONCE, Offset(x, 232f * U)); val hondo = l.c(P.BRONCE_OSC, Offset(x, 232f * U))
        drawOval(l.sombra(0.4f), Offset(x - 18f * U, 238f * U), Size(36f * U, 7f * U))
        for (lado in listOf(-1f, 1f)) {
            val pata = Path().apply {
                moveTo(x, 222f * U)
                cubicTo(x + lado * 4f * U, 226f * U, x + lado * 13f * U, 230f * U, x + lado * 15f * U, 238f * U)
            }
            drawPath(pata, hondo, style = Stroke(3.4f * U, cap = StrokeCap.Round))
            drawPath(pata, bronce, style = Stroke(2f * U, cap = StrokeCap.Round))
            // La voluta del pie, enrollada hacia dentro, y el disco en que apoya.
            drawCircle(bronce, 2.2f * U, Offset(x + lado * 13.5f * U, 237.5f * U), style = Stroke(1.2f * U))
            drawOval(hondo, Offset(x + lado * 15f * U - 3f * U, 240f * U), Size(6f * U, 2f * U))
        }
        drawLine(hondo, Offset(x, 222f * U), Offset(x, 242f * U), 3f * U, StrokeCap.Round)
        drawLine(bronce, Offset(x - 0.5f * U, 222f * U), Offset(x - 0.5f * U, 241f * U), 1.4f * U, StrokeCap.Round)
        // El cubo, como una campana al revés.
        val cubo = Path().apply { moveTo(x - 3f * U, 212f * U); lineTo(x + 3f * U, 212f * U); lineTo(x + 5f * U, 223f * U); lineTo(x - 5f * U, 223f * U); close() }
        drawPath(cubo, Brush.horizontalGradient(l.cilindro(P.BRONCE, Offset(x, 218f * U)), x - 5f * U, x + 5f * U))
        drawLine(l.filoIzq(Offset(x, 218f * U), 0.6f), Offset(x - 3f * U, 212.5f * U), Offset(x - 4.6f * U, 222.5f * U), 0.6f * U)
    }

    /** El color del bronce del fuste a la altura [y]: de noche lo alumbra la lucerna desde arriba, más cerca de ella. */
    private fun fusteColores(s: SitioLibretaRomano, l: LuzLibretaRomano, y: Float): List<Color> {
        val p = Offset(s.candelabro, y)
        if (!l.oscuro) { val k = s.dia(p); return listOf(l.dia(mezcla(P.BRONCE, P.BRONCE_OSC, 0.2f), k), l.dia(P.BRONCE_LUZ, k), l.dia(mezcla(P.BRONCE, P.BRONCE_OSC, 0.6f), k), l.dia(mezcla(P.BRONCE_OSC, P.SOMBRA, 0.4f), k)) }
        val kc = s.calido(p) * (if (y > 62f * s.U) 0.42f else 1f)
        return listOf(l.noche(P.BRONCE, kc, 0f), l.noche(P.BRONCE_LUZ, kc * 0.9f, 0f), l.noche(P.BRONCE, kc * 0.5f, 0f), l.noche(P.BRONCE_OSC, kc * 0.25f, 0f))
    }

    /** El fuste: una caña de bronce con sus nudos, del cubo al platillo de arriba. */
    private fun DrawScope.candelabroFuste(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U; val x = s.candelabro
        val arriba = 64f * U; val abajo = 212f * U
        val an = 3.2f * U
        // El fuste, en tres tramos con su luz (de noche, más encendido arriba).
        val tramos = 12
        for (k in 0 until tramos) {
            val y0 = arriba + (abajo - arriba) * k / tramos; val y1 = arriba + (abajo - arriba) * (k + 1) / tramos
            drawRect(Brush.horizontalGradient(fusteColores(s, l, (y0 + y1) / 2f), x - an / 2f, x + an / 2f), Offset(x - an / 2f, y0), Size(an, y1 - y0 + 0.5f))
        }
        // Los nudos de la caña.
        var y = arriba + 22f * U
        while (y < abajo - 8f * U) {
            val c = fusteColores(s, l, y)
            drawOval(Brush.horizontalGradient(c, x - 3f * U, x + 3f * U), Offset(x - 3f * U, y - 1.3f * U), Size(6f * U, 2.6f * U))
            drawLine(c[1].copy(alpha = 0.8f), Offset(x - 2.2f * U, y - 0.9f * U), Offset(x + 0.6f * U, y - 1.1f * U), 0.5f * U)
            y += 30f * U
        }
        // El capitel y el platillo de la lucerna.
        val c = fusteColores(s, l, arriba)
        drawPath(Path().apply { moveTo(x - 1.8f * U, arriba + 6f * U); lineTo(x + 1.8f * U, arriba + 6f * U); lineTo(x + 5f * U, arriba); lineTo(x - 5f * U, arriba); close() },
            Brush.horizontalGradient(c, x - 5f * U, x + 5f * U))
        drawOval(Brush.horizontalGradient(c, x - 10f * U, x + 10f * U), Offset(x - 10f * U, arriba - 2.6f * U), Size(20f * U, 4f * U))
        drawOval(c[3], Offset(x - 10f * U, arriba - 1f * U), Size(20f * U, 2.4f * U))
        drawLine(c[1], Offset(x - 9f * U, arriba - 1.4f * U), Offset(x + 6f * U, arriba - 1.6f * U), 0.6f * U)
        if (!l.oscuro) drawLine(l.filoIzq(Offset(x, 140f * U), 0.55f), Offset(x - an / 2f + 0.3f * U, arriba + 6f * U), Offset(x - an / 2f + 0.3f * U, abajo), 0.6f * U)
        else drawLine(Brush.verticalGradient(listOf(P.LLAMA.copy(alpha = 0.7f), P.LLAMA.copy(alpha = 0f)), arriba, abajo - 40f * U), Offset(x - an / 2f + 0.3f * U, arriba + 6f * U), Offset(x - an / 2f + 0.3f * U, abajo), 0.7f * U)
    }

    /** La lucerna de bronce en el platillo: el cuerpo, el disco con su agujero, el asa en anillo y el pico; de noche, la llama. */
    private fun DrawScope.lucerna(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U; val x = s.candelabro
        val y = 58f * U
        val c = fusteColores(s, l, y)
        // El pico, hacia la izquierda, con su punta redonda.
        val pico = Path().apply {
            moveTo(x - 4f * U, y - 2.6f * U); lineTo(s.llama.x + 1f * U, y - 2f * U)
            quadraticTo(s.llama.x - 2.4f * U, y - 0.6f * U, s.llama.x + 1f * U, y + 1.6f * U); lineTo(x - 4f * U, y + 2.4f * U); close()
        }
        drawPath(pico, Brush.verticalGradient(listOf(c[1], c[2], c[3]), y - 2.6f * U, y + 2.4f * U))
        // El asa: un anillo a la derecha.
        drawCircle(c[2], 2.6f * U, Offset(x + 8.6f * U, y - 1.6f * U), style = Stroke(1.2f * U))
        // El cuerpo: abajo, la panza; arriba, el disco con su orla y el agujero de llenar.
        drawOval(Brush.horizontalGradient(c, x - 7f * U, x + 7f * U), Offset(x - 7f * U, y - 3.2f * U), Size(14f * U, 6.4f * U))
        drawOval(c[1], Offset(x - 5.4f * U, y - 4.2f * U), Size(10.8f * U, 3.4f * U))
        drawOval(c[3], Offset(x - 4.2f * U, y - 3.7f * U), Size(8.4f * U, 2.4f * U), style = Stroke(0.5f * U))
        drawCircle(l.c(P.TINTA, Offset(x, y)), 0.8f * U, Offset(x + 1.2f * U, y - 2.5f * U))
        // La mecha en la punta del pico.
        drawLine(l.c(P.TINTA, s.llama), Offset(s.llama.x + 0.5f * U, y - 1.4f * U), Offset(s.llama.x + 0.2f * U, y - 3.4f * U), 0.9f * U, StrokeCap.Round)
        if (l.oscuro) llama(s)
        else drawLine(P.SOMBRA.copy(alpha = 0.4f), Offset(s.llama.x + 0.6f * U, y - 1.2f * U), Offset(s.llama.x + 4f * U, y - 0.4f * U), 1.2f * U)
    }

    /** La llama de la lucerna: el halo chico, la llama en gota y su corazón claro. */
    private fun DrawScope.llama(s: SitioLibretaRomano) {
        val U = s.U
        val base = Offset(s.llama.x + 0.3f * U, 55.4f * U)
        drawCircle(Brush.radialGradient(listOf(P.LLAMA.copy(alpha = 0.42f), P.LLAMA.copy(alpha = 0f)), base + Offset(0f, -4f * U), 13f * U), 13f * U, base + Offset(0f, -4f * U))
        val gota = Path().apply {
            moveTo(base.x, base.y)
            cubicTo(base.x - 3.4f * U, base.y - 1.5f * U, base.x - 2.2f * U, base.y - 7f * U, base.x + 0.6f * U, base.y - 11.5f * U)
            cubicTo(base.x + 2.2f * U, base.y - 7f * U, base.x + 3.2f * U, base.y - 1.5f * U, base.x, base.y)
            close()
        }
        drawPath(gota, P.LLAMA)
        val corazon = Path().apply {
            moveTo(base.x, base.y - 0.6f * U)
            cubicTo(base.x - 1.6f * U, base.y - 1.5f * U, base.x - 1f * U, base.y - 4.8f * U, base.x + 0.3f * U, base.y - 7f * U)
            cubicTo(base.x + 1.2f * U, base.y - 4.8f * U, base.x + 1.6f * U, base.y - 1.5f * U, base.x, base.y - 0.6f * U)
            close()
        }
        drawPath(corazon, P.FUEGO)
        drawCircle(Color(0xFF8FA6D8).copy(alpha = 0.6f), 0.9f * U, base + Offset(0f, -0.6f * U))
    }
}
