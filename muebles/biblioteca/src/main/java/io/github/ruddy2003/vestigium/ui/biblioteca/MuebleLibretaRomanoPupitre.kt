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
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaRomano as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.ideario.vetas
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas

/**
 * El pupitre de nogal de la libreta de Roma antigua: el tablero inclinado con la bandeja de arriba (el tintero doble de bronce y
 * dos cálamos) y el listón de delante, la faja con su filete de boj y sus cantoneras de bronce, las cuatro patas torneadas con
 * anillos de bronce (como las de los lechos de Pompeya) y la repisa de abajo con la capsa de cuero y dos rollos tumbados. Se pinta
 * una vez en la imagen guardada ([MuebleLibretaRomano]).
 */
internal object PupitreLibretaRomano {

    fun DrawScope.pupitre(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        pata(s, l, s.cx - s.pataAtras, s.faja.bottom, s.pieAtras, 8.6f * U, atras = true)
        pata(s, l, s.cx + s.pataAtras, s.faja.bottom, s.pieAtras, 8.6f * U, atras = true)
        repisa(s, l)
        rollosTumbados(s, l)
        capsa(s, l)
        for (lado in listOf(-1f, 1f)) {
            val x = s.cx + lado * s.pataDelante
            drawOval(l.sombra(0.42f), Offset(x - 10f * U + (if (l.oscuro) -4f else 3f) * U, s.pie - 2.4f * U), Size(20f * U, 5.6f * U))
            pata(s, l, x, s.faja.bottom, s.pie, 12.5f * U, atras = false)
        }
        faja(s, l)
        tablero(s, l)
        bandeja(s, l)
        calamosDeLaBandeja(s, l)
        tintero(s, l)
        liston(s, l)
        if (l.oscuro) cantoDeLuna(s, l)
    }

    /**
     * De noche, el canto izquierdo del pupitre (la bandeja, el tablero, el listón y la faja), que mira al vano: la luna del atrio lo
     * dibuja con un filo frío decidido y un resplandor por dentro.
     */
    private fun DrawScope.cantoDeLuna(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val canto = Path().apply {
            moveTo(s.cx - s.mitadAtras + 2f * U, s.bandeja); lineTo(s.cx - s.mitadAtras, s.tabAtras); lineTo(s.cx - s.mitadDelante, s.tabDelante)
            lineTo(s.cx - s.mitadDelante - 1f * U, s.liston); lineTo(s.cx - s.mitadDelante - 1f * U, s.faja.top)
            lineTo(s.faja.left, s.faja.top); lineTo(s.faja.left, s.faja.bottom)
        }
        val p = Offset(s.cx - s.mitadDelante, 100f * U)
        drawPath(Path().apply { addPath(canto, Offset(1.5f * U, 0f)) }, l.filoLuna(p, 0.1f), style = Stroke(2.6f * U))
        drawPath(canto, l.filoLuna(p, 0.6f), style = Stroke(0.9f * U))
    }

    // ---------------------------------------------------------------- las patas y la repisa

    /** El ancho de una pata torneada a lo largo de su alto ([t] de 0 arriba a 1 abajo), en fracción de su ancho mayor. */
    private fun perfil(t: Float): Float = when {
        t < 0.09f -> 1f
        t < 0.12f -> 0.6f
        t < 0.155f -> 0.86f
        t < 0.3f -> 0.5f + 0.32f * ((t - 0.155f) / 0.145f)
        t < 0.34f -> 0.92f
        t < 0.6f -> 0.44f + 0.06f * kotlin.math.sin(((t - 0.34f) / 0.26f) * 3.1416f)
        t < 0.64f -> 0.82f
        t < 0.8f -> 0.56f + 0.3f * kotlin.math.sin(((t - 0.64f) / 0.16f) * 3.1416f)
        t < 0.835f -> 0.76f
        t < 0.97f -> 0.6f - 0.26f * ((t - 0.835f) / 0.135f)
        else -> 0.52f
    }

    /** Los tramos de la pata que llevan un anillo de bronce (el de debajo de la campana y el de encima del jarrón). */
    private val anillos = listOf(0.3f to 0.34f, 0.6f to 0.64f)

    /**
     * Una pata torneada de nogal, de pie en [x], de [arriba] a [abajo]: el dado de arriba, el cuello, la campana, un anillo de
     * bronce, el huso largo, otro anillo, el jarrón y el pie cónico. Su luz, la del cilindro; las de atrás, más hondas.
     */
    private fun DrawScope.pata(s: SitioLibretaRomano, l: LuzLibretaRomano, x: Float, arriba: Float, abajo: Float, ancho: Float, atras: Boolean) {
        val U = s.U
        val alto = abajo - arriba
        val n = 48
        val forma = Path()
        for (k in 0..n) { val t = k / n.toFloat(); val px = x - ancho / 2f * perfil(t); if (k == 0) forma.moveTo(px, arriba) else forma.lineTo(px, arriba + alto * t) }
        for (k in n downTo 0) { val t = k / n.toFloat(); forma.lineTo(x + ancho / 2f * perfil(t), arriba + alto * t) }
        forma.close()
        val p = Offset(x, arriba + alto * 0.5f)
        val base = if (atras) mezcla(P.NOGAL, P.NOGAL_OSC, 0.4f) else P.NOGAL
        drawPath(forma, l.brochaCilindro(base, p, x - ancho / 2f, x + ancho / 2f))
        if (atras) drawPath(forma, l.sombra(0.3f))
        // Los anillos de bronce y los filos de cada moldura.
        for ((t0, t1) in anillos) {
            val y0 = arriba + alto * t0; val y1 = arriba + alto * t1
            val an = ancho * perfil((t0 + t1) / 2f)
            drawRect(l.brochaCilindro(if (atras) P.BRONCE_OSC else P.BRONCE, Offset(x, y0), x - an / 2f, x + an / 2f), Offset(x - an / 2f, y0), Size(an, y1 - y0))
            drawLine(l.filoIzq(Offset(x, y0), if (atras) 0.25f else 0.6f), Offset(x - an / 2f, y0 + 0.3f * U), Offset(x + an * 0.2f, y0 + 0.3f * U), 0.5f * U)
            drawLine(l.filoDer(Offset(x, y0), if (atras) 0.3f else 0.8f), Offset(x + an * 0.05f, y0 + 0.3f * U), Offset(x + an / 2f, y0 + 0.3f * U), 0.5f * U)
        }
        listOf(0.09f, 0.155f, 0.835f).forEach { t ->
            val y = arriba + alto * t; val an = ancho * perfil(t)
            drawLine(l.sombra(0.4f), Offset(x - an / 2f, y), Offset(x + an / 2f, y), 0.5f * U)
        }
        // El filo de la luz a lo largo del huso: de día a la izquierda; de noche, el de la lucerna a la derecha y la luna a la izquierda.
        val y0 = arriba + alto * 0.36f; val y1 = arriba + alto * 0.58f
        drawLine(l.filoIzq(p, if (atras) 0.2f else 0.5f), Offset(x - ancho * 0.18f, y0), Offset(x - ancho * 0.18f, y1), 0.6f * U)
        drawLine(l.filoDer(p, if (atras) 0.3f else 0.7f), Offset(x + ancho * 0.18f, y0), Offset(x + ancho * 0.18f, y1), 0.6f * U)
    }

    /** La repisa de abajo, entre las patas: su cara de arriba (que se ve, escorzada) y su canto. */
    private fun DrawScope.repisa(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val cara = Path().apply {
            moveTo(s.cx - s.pataAtras, s.repisa); lineTo(s.cx + s.pataAtras, s.repisa)
            lineTo(s.cx + s.pataDelante, s.repisaFrente); lineTo(s.cx - s.pataDelante, s.repisaFrente); close()
        }
        val p = Offset(s.cx, s.repisa)
        drawPath(cara, Brush.horizontalGradient(listOf(debajo(s, l, P.NOGAL_LUZ, p.copy(x = s.cx - 90f * U)), debajo(s, l, P.NOGAL_LUZ, p), debajo(s, l, P.NOGAL_LUZ, p.copy(x = s.cx + 90f * U))), s.cx - s.pataDelante, s.cx + s.pataDelante))
        val canto = Rect(s.cx - s.pataDelante, s.repisaFrente, s.cx + s.pataDelante, s.repisaFrente + 5f * U)
        drawRect(Brush.horizontalGradient(listOf(debajo(s, l, P.NOGAL, canto.centerLeft), debajo(s, l, P.NOGAL, canto.center), debajo(s, l, P.NOGAL, canto.centerRight)), canto.left, canto.right), canto.topLeft, canto.size)
        drawLine(l.sombra(0.3f), canto.topLeft, canto.topRight, 0.5f * U)
    }

    /** El color de algo debajo del tablero: como el de su sitio, pero más hondo (ni el sol ni la lucerna llegan de lleno). */
    private fun debajo(s: SitioLibretaRomano, l: LuzLibretaRomano, base: Color, p: Offset): Color =
        if (!l.oscuro) mezcla(l.c(base, p), P.SOMBRA, 0.26f) else l.noche(base, s.calido(p) * 0.55f, s.frio(p) * 0.5f)

    /** Dos rollos tumbados en la repisa, a la izquierda de la capsa, con sus cabos a la vista. */
    private fun DrawScope.rollosTumbados(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        listOf(Triple(s.cx - 28f * U, 6.4f * U, 0), Triple(s.cx - 2f * U, 5.6f * U, 1), Triple(s.cx - 15f * U, 5.2f * U, 2)).forEach { (x, r, k) ->
            val y = s.repisaFrente - r - (if (k == 2) 2f * r - 1.4f * U else 0f)
            val largo = (30f - 4f * k) * U
            val p = Offset(x, y)
            // Su sombra en la repisa, y el cuerpo: luz arriba (de día, el sol; de noche, niveles fijos de papiro apagado, sin
            // depender de su sitio), hondo abajo.
            drawOval(l.sombra(0.4f), Offset(x - largo - 1f * U + (if (l.oscuro) -2f else 2f) * U, y + r - 1.6f * U), Size(largo + 4f * U, 3f * U))
            val cuerpo = Rect(x - largo, y - r, x, y + r)
            // De noche, papiro apagado en su color (no gris): lo de debajo del tablero queda a la sombra de la lucerna.
            val noche = l.oscuro
            val luz = if (noche) l.papiroNoche(P.PAPIRO, 0.4f) else debajo(s, l, mezcla(P.PAPIRO, P.SOL, 0.25f), p)
            val medio = if (noche) l.papiroNoche(P.PAPIRO, 0.3f) else debajo(s, l, P.PAPIRO, p)
            val hondo = if (noche) l.papiroNoche(P.PAPIRO_SOMBRA, 0.12f) else debajo(s, l, mezcla(P.PAPIRO_SOMBRA, P.SOMBRA, 0.35f), p)
            drawRect(Brush.verticalGradient(listOf(medio, luz, medio, hondo), cuerpo.top, cuerpo.bottom), cuerpo.topLeft, cuerpo.size)
            drawLine(debajo(s, l, P.FIBRA, p).copy(alpha = 0.35f), Offset(cuerpo.left + 4f * U, y + r * 0.2f), Offset(cuerpo.right - 2f * U, y + r * 0.25f), 0.4f * U)
            // El cabo, con sus vueltas y la perilla del umbilicus.
            drawOval(if (noche) l.papiroNoche(P.PAPIRO_CANTO, 0.32f) else debajo(s, l, P.PAPIRO_CANTO, p), Offset(x - r * 0.45f, y - r), Size(r * 0.9f, 2f * r))
            for (v in 1..2) { val f = v / 3f; drawOval(debajo(s, l, P.NOGAL, p).copy(alpha = 0.5f), Offset(x - r * 0.45f * f, y - r * f), Size(r * 0.9f * f, 2f * r * f), style = Stroke(0.4f * U)) }
            drawLine(debajo(s, l, if (k == 1) P.EBANO else P.HUESO, p), Offset(x, y), Offset(x + 2.2f * U, y), 1.2f * U)
            drawCircle(debajo(s, l, if (k == 1) P.EBANO else P.HUESO, p), 1.5f * U, Offset(x + 2.6f * U, y))
            drawLine(l.filoDer(Offset(x, y), 0.5f), Offset(x + 0.3f * U, y - r * 0.8f), Offset(x + 0.3f * U, y + r * 0.6f), 0.5f * U)
        }
    }

    /** La capsa: la caja redonda de cuero con sus rollos de pie (los cabos, con un sillybos rojo), la correa y su hebilla. */
    private fun DrawScope.capsa(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val x0 = s.cx + 28f * U; val x1 = s.cx + 58f * U
        val arriba = s.repisaFrente - 26f * U; val abajo = s.repisaFrente - 1.5f * U
        val p = Offset((x0 + x1) / 2f, (arriba + abajo) / 2f)
        val e = 6.4f * U
        drawOval(l.sombra(0.45f), Offset(x0 - 1f * U + (if (l.oscuro) -3f else 3f) * U, abajo - 2.2f * U), Size(x1 - x0 + 4f * U, 4.4f * U))
        // La boca por dentro (lo hondo de la caja), y los rollos de pie que asoman, de distinto alto.
        drawOval(debajo(s, l, mezcla(P.CUERO_OSC, P.NOCHE, 0.5f), p), Offset(x0, arriba - e / 2f), Size(x1 - x0, e))
        listOf(Triple(0.27f, 9f, 4.6f), Triple(0.73f, 6f, 4.4f), Triple(0.5f, 13f, 4.8f)).forEachIndexed { k, (f, alza, rr) ->
            val rx = x0 + (x1 - x0) * f
            val r = rr * U
            val top = arriba - alza * U
            val c = if (l.oscuro) l.papiro(P.PAPIRO, p, 0.4f) else l.cilindro(P.PAPIRO, p).map { mezcla(it, debajo(s, l, P.PAPIRO, p), 0.4f) }
            drawRect(Brush.horizontalGradient(c, rx - r, rx + r), Offset(rx - r, top), Size(2f * r, arriba - top + 1f * U))
            drawOval(if (l.oscuro) l.papiroNoche(P.PAPIRO_CANTO, 0.34f) else debajo(s, l, P.PAPIRO_CANTO, p), Offset(rx - r, top - r * 0.34f), Size(2f * r, r * 0.68f))
            drawOval(debajo(s, l, mezcla(P.PAPIRO_CANTO, P.NOGAL, 0.5f), p), Offset(rx - r * 0.55f, top - r * 0.19f), Size(r * 1.1f, r * 0.38f), style = Stroke(0.4f * U))
            drawCircle(debajo(s, l, if (k == 1) P.EBANO else P.HUESO, p), 1.1f * U, Offset(rx, top - 0.6f * U))
            if (k == 2) {
                drawLine(debajo(s, l, P.HUESO, p), Offset(rx + r * 0.6f, top + 1f * U), Offset(rx + r + 1.6f * U, top + 3f * U), 0.4f * U)
                drawRect(debajo(s, l, P.MINIO, p), Offset(rx + r + 0.6f * U, top + 3f * U), Size(4.4f * U, 6.4f * U))
            }
        }
        // El cuerpo de cuero, con su luz de cilindro, y el labio de la boca.
        val cuero = l.cilindro(P.CUERO, p).map { mezcla(it, debajo(s, l, P.CUERO, p), 0.35f) }
        val cuerpo = Path().apply {
            moveTo(x0, arriba); lineTo(x0, abajo); arcTo(Rect(x0, abajo - e / 2f, x1, abajo + e / 2f), 180f, -180f, false); lineTo(x1, arriba)
            arcTo(Rect(x0, arriba - e / 2f, x1, arriba + e / 2f), 0f, 180f, false); close()
        }
        drawPath(cuerpo, Brush.horizontalGradient(cuero, x0, x1))
        drawOval(Brush.horizontalGradient(cuero.map { mezcla(it, P.SOL, if (l.oscuro) 0f else 0.15f) }, x0, x1), Offset(x0, arriba - e / 2f), Size(x1 - x0, e), style = Stroke(1.4f * U))
        // Las costuras de arriba y de abajo (puntadas) y la correa ceñida, con su hebilla de bronce y el asa que sube.
        val costura = debajo(s, l, mezcla(P.CUERO, P.HUESO, 0.4f), p).copy(alpha = 0.7f)
        for (y in listOf(arriba + 3f * U, abajo - 3f * U)) {
            var x = x0 + 1.6f * U
            while (x < x1 - 1.6f * U) { drawLine(costura, Offset(x, y + e * 0.42f), Offset(x + 1.1f * U, y + e * 0.44f), 0.45f * U); x += 2.4f * U }
        }
        val yc = arriba + 11f * U
        drawRect(Brush.horizontalGradient(l.cilindro(P.CUERO_OSC, p).map { mezcla(it, debajo(s, l, P.CUERO_OSC, p), 0.3f) }, x0, x1), Offset(x0, yc), Size(x1 - x0, 3.2f * U))
        val br = l.cilindro(P.BRONCE, p).map { mezcla(it, debajo(s, l, P.BRONCE, p), 0.3f) }
        drawRect(br[1], Offset(p.x - 2.2f * U, yc - 0.8f * U), Size(4.4f * U, 4.8f * U), style = Stroke(0.9f * U))
        drawLine(br[3], Offset(p.x, yc - 0.4f * U), Offset(p.x, yc + 3.6f * U), 0.5f * U)
        val asa = Path().apply { moveTo(x0 + 1.5f * U, yc + 1f * U); quadraticTo(x0 - 2f * U, arriba - 14f * U, p.x, arriba - 15f * U); quadraticTo(x1 + 2f * U, arriba - 14f * U, x1 - 1.5f * U, yc + 1f * U) }
        drawPath(asa, debajo(s, l, P.CUERO_OSC, p), style = Stroke(1.5f * U))
        drawLine(l.filoDer(Offset(x1, p.y), 0.6f), Offset(x1 - 0.5f * U, arriba + 1f * U), Offset(x1 - 0.5f * U, abajo), 0.7f * U)
        drawLine(l.filoIzq(Offset(x0, p.y), 0.4f), Offset(x0 + 0.5f * U, arriba + 1f * U), Offset(x0 + 0.5f * U, abajo), 0.6f * U)
    }

    // ---------------------------------------------------------------- la faja, el tablero y la bandeja

    /** Los tres tonos de algo largo de lado a lado del pupitre a la altura [y]: izquierda, medio y derecha, con su luz. */
    private fun aLoAncho(s: SitioLibretaRomano, l: LuzLibretaRomano, base: Color, y: Float, x0: Float, x1: Float): List<Color> =
        listOf(l.c(base, Offset(x0, y)), l.c(base, Offset((x0 + x1) / 2f, y)), l.c(base, Offset(x1, y)))

    /** La faja del pupitre: el frente de nogal, el filete de boj, las cantoneras de bronce y sus clavos. */
    private fun DrawScope.faja(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val f = s.faja
        drawRect(Brush.horizontalGradient(aLoAncho(s, l, P.NOGAL, f.center.y, f.left, f.right), f.left, f.right), f.topLeft, f.size)
        vetas(f, l.c(P.NOGAL_OSC, f.center).copy(alpha = 0.5f), 5160, densidad = 0.9f, ondulacion = 0.5f)
        val boj = f.deflate(2.6f * U)
        drawRect(Brush.horizontalGradient(aLoAncho(s, l, P.BOJ, f.center.y, f.left, f.right), f.left, f.right), boj.topLeft, boj.size, style = Stroke(0.6f * U))
        drawLine(l.sombra(0.5f), f.bottomLeft, f.bottomRight, 0.8f * U)
        drawLine(l.filoIzq(f.topLeft, 0.25f), Offset(f.left, f.top + 0.4f * U), Offset(f.center.x, f.top + 0.4f * U), 0.6f * U)
        // Las cantoneras: placas de bronce sobre cada pata, con dos clavos.
        for (lado in listOf(-1f, 1f)) {
            val x = s.cx + lado * s.pataDelante
            val pl = Rect(x - 6f * U, f.top + 1f * U, x + 6f * U, f.bottom - 1f * U)
            val c = l.cilindro(P.BRONCE, pl.center)
            drawRect(Brush.horizontalGradient(c, pl.left, pl.right), pl.topLeft, pl.size)
            drawRect(c[3], pl.topLeft, pl.size, style = Stroke(0.5f * U))
            listOf(pl.top + 2.6f * U, pl.bottom - 2.6f * U).forEach { y ->
                drawCircle(c[3], 1f * U, Offset(x, y)); drawCircle(c[1], 0.45f * U, Offset(x - 0.3f * U, y - 0.3f * U))
            }
        }
        // El borde de la izquierda lo toca la luna de noche (el filo que mira al vano).
        drawLine(l.filoIzq(f.centerLeft, 0.7f), f.topLeft, f.bottomLeft, 0.8f * U)
        drawLine(l.filoDer(f.centerRight, 0.8f), f.topRight, f.bottomRight, 0.8f * U)
    }

    /** El tablero inclinado: el nogal, de vetas a lo ancho, con su luz punto a punto. */
    private fun DrawScope.tablero(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val forma = Path().apply {
            moveTo(s.cx - s.mitadAtras, s.tabAtras); lineTo(s.cx + s.mitadAtras, s.tabAtras)
            lineTo(s.cx + s.mitadDelante, s.tabDelante); lineTo(s.cx - s.mitadDelante, s.tabDelante); close()
        }
        val r = Rect(s.cx - s.mitadDelante, s.tabAtras, s.cx + s.mitadDelante, s.tabDelante)
        clipPath(forma) {
            mapaLuzRomano(r, 4f * U) { p -> l.c(P.NOGAL_LUZ, p) }
            vetas(r, l.c(P.NOGAL_OSC, r.center).copy(alpha = 0.45f), 5170, densidad = 0.8f, ondulacion = 0.8f)
            pinceladas(r, l.c(P.NOGAL_OSC, r.center), 5171, 20, U * 1.2f, 0.12f)
            // Las tablas: dos juntas a lo ancho.
            listOf(0.36f, 0.7f).forEach { f -> val y = s.tabAtras + (s.tabDelante - s.tabAtras) * f; drawLine(l.sombra(0.3f), Offset(r.left, y), Offset(r.right, y), 0.6f * U) }
        }
        // Los cantos de los lados: el de la izquierda mira al vano.
        drawLine(l.filoIzq(Offset(s.cx - s.mitadAtras, 90f * U), 0.8f), Offset(s.cx - s.mitadAtras, s.tabAtras), Offset(s.cx - s.mitadDelante, s.tabDelante), 1f * U)
        drawLine(l.filoDer(Offset(s.cx + s.mitadAtras, 90f * U), 0.9f), Offset(s.cx + s.mitadAtras, s.tabAtras), Offset(s.cx + s.mitadDelante, s.tabDelante), 1f * U)
        drawLine(l.sombra(0.35f), Offset(s.cx + s.mitadAtras + 0.8f * U, s.tabAtras), Offset(s.cx + s.mitadDelante + 0.8f * U, s.tabDelante), 0.6f * U)
    }

    /** La bandeja de arriba del tablero: plana, con su reborde de delante (el escalón al tablero). */
    private fun DrawScope.bandeja(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val cara = Path().apply {
            moveTo(s.cx - s.mitadAtras + 2f * U, s.bandeja); lineTo(s.cx + s.mitadAtras - 2f * U, s.bandeja)
            lineTo(s.cx + s.mitadAtras, s.tabAtras - 2.4f * U); lineTo(s.cx - s.mitadAtras, s.tabAtras - 2.4f * U); close()
        }
        val x0 = s.cx - s.mitadAtras; val x1 = s.cx + s.mitadAtras
        drawPath(cara, Brush.horizontalGradient(aLoAncho(s, l, mezcla(P.NOGAL_LUZ, P.SOL, 0.06f), s.bandeja, x0, x1), x0, x1))
        // El reborde: su cara de arriba con luz y su frente, que cae al tablero.
        drawRect(Brush.horizontalGradient(aLoAncho(s, l, P.NOGAL, s.tabAtras, x0, x1), x0, x1), Offset(x0, s.tabAtras - 2.4f * U), Size(x1 - x0, 2.4f * U))
        drawLine(l.filoIzq(Offset(x0, s.tabAtras), 0.6f), Offset(x0, s.tabAtras - 2.2f * U), Offset(s.cx, s.tabAtras - 2.2f * U), 0.6f * U)
        drawLine(l.filoDer(Offset(x1, s.tabAtras), 0.8f), Offset(s.cx, s.tabAtras - 2.2f * U), Offset(x1, s.tabAtras - 2.2f * U), 0.6f * U)
        drawRect(Brush.verticalGradient(listOf(l.sombra(0.4f), l.sombra(0f)), s.tabAtras, s.tabAtras + 3.5f * U), Offset(x0, s.tabAtras), Size(x1 - x0, 3.5f * U))
        drawLine(l.c(P.NOGAL_OSC, Offset(s.cx, s.bandeja)), Offset(x0 + 2f * U, s.bandeja), Offset(x1 - 2f * U, s.bandeja), 0.8f * U)
    }

    /** Dos cálamos de repuesto tumbados en la bandeja, a la izquierda del tintero. */
    private fun DrawScope.calamosDeLaBandeja(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        listOf(Triple(s.cx - 62f * U, s.cx + 10f * U, 43.6f), Triple(s.cx - 40f * U, s.cx + 30f * U, 45.4f)).forEachIndexed { k, (a, b, yy) ->
            val y = yy * U
            val p = Offset((a + b) / 2f, y)
            drawLine(l.sombra(0.35f), Offset(a + (if (l.oscuro) -1f else 1.2f) * U, y + 1f * U), Offset(b + (if (l.oscuro) -1f else 1.2f) * U, y + 0.6f * U), 1.6f * U, StrokeCap.Round)
            drawLine(l.c(P.CANA, p), Offset(a, y), Offset(b, y - 0.4f * U), 1.5f * U, StrokeCap.Round)
            drawLine(l.filoIzq(p, 0.5f), Offset(a + 2f * U, y - 0.5f * U), Offset(b - 2f * U, y - 0.9f * U), 0.4f * U)
            // La punta tallada, manchada de tinta, y un nudo de la caña.
            drawLine(l.c(P.TINTA, p), Offset(a, y), Offset(a + 3f * U, y - 0.1f * U), 1.1f * U, StrokeCap.Round)
            val n = a + (b - a) * (0.55f + 0.1f * k)
            drawLine(l.c(mezcla(P.CANA, P.NOGAL, 0.4f), p), Offset(n, y - 0.9f * U), Offset(n, y + 0.6f * U), 0.6f * U)
        }
    }

    /** El tintero doble de bronce en la bandeja: dos vasos unidos, uno con su tapa y el otro abierto con un cálamo dentro. */
    private fun DrawScope.tintero(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val abajo = s.tabAtras - 3.2f * U
        val alto = 10f * U; val r = 5f * U
        val xs = listOf(s.cx + 62f * U, s.cx + 73f * U)
        // Su sombra en la bandeja y en el paño de detrás.
        val dx = if (l.oscuro) -1f else 1f
        drawOval(l.sombra(0.4f), Offset(xs[0] - r + dx * 3f * U, abajo - 2f * U), Size(xs[1] - xs[0] + 2f * r + 2f * U, 4f * U))
        // El cálamo metido en el vaso abierto (el de la derecha), inclinado: va detrás del borde.
        val boca = Offset(xs[1], abajo - alto)
        drawLine(l.c(P.CANA, boca), boca + Offset(-0.5f * U, 2f * U), boca + Offset(-11f * U, -22f * U), 1.5f * U, StrokeCap.Round)
        drawLine(l.filoDer(boca, 0.6f), boca + Offset(0.2f * U, 1f * U), boca + Offset(-10.2f * U, -22f * U), 0.4f * U)
        for (x in xs) {
            val p = Offset(x, abajo - alto / 2f)
            val c = l.cilindro(P.BRONCE, p)
            drawRect(Brush.horizontalGradient(c, x - r, x + r), Offset(x - r, abajo - alto), Size(2f * r, alto))
            drawOval(Brush.horizontalGradient(c, x - r, x + r), Offset(x - r, abajo - 1.6f * U), Size(2f * r, 3.2f * U))
            drawLine(c[3], Offset(x - r, abajo - alto + 3f * U), Offset(x + r, abajo - alto + 3f * U), 0.5f * U)
        }
        // El puente que los une, la tapa del de la izquierda y la boca del otro, con su tinta.
        val pc = l.cilindro(P.BRONCE, Offset((xs[0] + xs[1]) / 2f, abajo - alto))
        drawRect(pc[2], Offset(xs[0], abajo - alto + 1f * U), Size(xs[1] - xs[0], 2f * U))
        drawOval(Brush.horizontalGradient(pc, xs[0] - r, xs[0] + r), Offset(xs[0] - r - 0.4f * U, abajo - alto - 2.2f * U), Size(2f * r + 0.8f * U, 3.4f * U))
        drawCircle(pc[1], 1.1f * U, Offset(xs[0], abajo - alto - 2.4f * U))
        drawOval(pc[1], Offset(xs[1] - r, abajo - alto - 1.4f * U), Size(2f * r, 2.8f * U))
        drawOval(l.c(P.TINTA, boca), Offset(xs[1] - r + 1f * U, abajo - alto - 0.8f * U), Size(2f * r - 2f * U, 1.8f * U))
        drawLine(l.c(P.CANA, boca), boca + Offset(-0.5f * U, 0f), boca + Offset(-2.4f * U, -3.6f * U), 1.5f * U, StrokeCap.Round)
        drawLine(l.filoIzq(Offset(xs[0], abajo - alto), 0.7f), Offset(xs[0] - r + 0.6f * U, abajo - alto + 1f * U), Offset(xs[0] - r + 0.6f * U, abajo - 1f * U), 0.6f * U)
    }

    /** El listón de delante del tablero: su cara de arriba con luz y su frente, que hace sombra en la faja. */
    private fun DrawScope.liston(s: SitioLibretaRomano, l: LuzLibretaRomano) {
        val U = s.U
        val x0 = s.cx - s.mitadDelante - 1f * U; val x1 = s.cx + s.mitadDelante + 1f * U
        drawRect(Brush.horizontalGradient(aLoAncho(s, l, mezcla(P.NOGAL_LUZ, P.SOL, 0.1f), s.liston, x0, x1), x0, x1), Offset(x0, s.liston), Size(x1 - x0, s.listonFrente - s.liston))
        drawRect(Brush.horizontalGradient(aLoAncho(s, l, P.NOGAL, s.listonFrente, x0, x1), x0, x1), Offset(x0, s.listonFrente), Size(x1 - x0, s.faja.top - s.listonFrente))
        drawLine(l.filoIzq(Offset(x0, s.liston), 0.7f), Offset(x0, s.liston + 0.4f * U), Offset(s.cx, s.liston + 0.4f * U), 0.7f * U)
        drawLine(l.filoDer(Offset(x1, s.liston), 0.9f), Offset(s.cx, s.liston + 0.4f * U), Offset(x1, s.liston + 0.4f * U), 0.7f * U)
        drawLine(l.c(P.NOGAL_OSC, Offset(s.cx, s.listonFrente)), Offset(x0, s.listonFrente), Offset(x1, s.listonFrente), 0.6f * U)
        drawRect(Brush.verticalGradient(listOf(l.sombra(0.45f), l.sombra(0f)), s.faja.top, s.faja.top + 3f * U), Offset(s.faja.left, s.faja.top), Size(s.faja.width, 3f * U))
        // Unas marcas de uso en el canto: el roce del brazo.
        for (k in 0 until 6) {
            val x = s.cx - 60f * U + 120f * U * azar(5180, k)
            drawLine(l.c(P.NOGAL_LUZ, Offset(x, s.liston)).copy(alpha = 0.35f), Offset(x, s.liston + 1.4f * U), Offset(x + 6f * U, s.liston + 1.6f * U), 0.4f * U)
        }
    }
}
