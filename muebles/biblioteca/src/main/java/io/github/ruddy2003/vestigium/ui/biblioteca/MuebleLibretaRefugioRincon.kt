package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaRefugio as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mancha
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * El rincón de la libreta de Refugio (lo fijo, pintado una vez por tamaño y modo): el muro de bloques crema con la canaleta, el
 * altavoz del refugio y la tubería que baja con su llave; la consola de la depuradora (el remate de cromo, el tablero de mando
 * inclinado de esmalte verde agua con la pantalla de fósforo, los manómetros, las palancas y los pilotos; el canal de cromo, la
 * cubierta de formica con bumeranes, el canto y el frente con sus rejillas, el cajón y la portezuela); y en la cubierta, la
 * gradilla con los tubos de muestra, la lámpara de bala y el termo con su taza. Lo que va delante de la carpeta (el lápiz) se
 * pinta en cada dibujo.
 */
internal object RinconLibretaRefugio {
    /** El esmalte del frente de la consola, el de la formica de la cubierta y el pardo del tablero de fibra. */
    val FRENTE = Color(0xFF4E8A80)
    val FORMICA = Color(0xFFEBDDB4)
    val BUMERAN = Color(0xFFC98D5E)
    /** El termo del Ideario (esmalte salmón con la franja oliva) y el agua de las muestras, de turbia a limpia. */
    val TERMO = Color(0xFFE59A6E)
    val MUESTRAS = listOf(Color(0xFFB99A5E), Color(0xFFB8B58E), Color(0xFF9CC7B4), Color(0xFFC4EBDF))

    /** Lo de detrás de la carpeta: el muro, la consola y la gradilla. */
    fun DrawScope.rincon(s: SitioLibretaRefugio, a: AireRefugio) {
        pared(s, a)
        consola(s, a)
        gradilla(s, a)
    }

    /** Lo que va delante del tablero de la carpeta en la cubierta: el termo y la lámpara, que se inclina sobre ella. */
    fun DrawScope.cubierta(s: SitioLibretaRefugio, a: AireRefugio) {
        termo(s, a)
        lampara(s, a)
    }

    // ---------------------------------------------------------------- el muro

    private fun DrawScope.pared(s: SitioLibretaRefugio, a: AireRefugio) {
        val w = s.w; val U = s.U
        val alto = s.remate + 2f * U
        with(s) { campo(a, Rect(0f, 0f, w, alto), P.CREMA, pared = true, paso = 5f) }
        pinceladas(Rect(0f, 0f, w, alto), if (a.oscuro) a.hondo else P.CREMA_OSC, 8301, 26, density, 0.09f)
        // De día, la mancha de las luminarias arriba a la izquierda (la del Ideario); de noche, el halo de la lámpara en el muro
        // y el del fósforo alrededor de la pantalla.
        if (!a.oscuro) mancha(Offset(s.cx - 200f * U, 10f * U), 260f * U, P.LUZ_TECHO.copy(alpha = 0.5f))
        else {
            mancha(s.boca + Offset(6f * U, -8f * U), 110f * U, P.AMBAR.copy(alpha = 0.2f))
            mancha(s.boca + Offset(-4f * U, 4f * U), 46f * U, mezcla(P.AMBAR, P.LUZ_TECHO, 0.5f).copy(alpha = 0.3f))
            mancha(s.pantalla.center + Offset(0f, -30f * U), 120f * U, P.FOSFORO.copy(alpha = 0.07f))
        }
        bloques(s, a, alto)
        listOf(Triple(-118f, 98f, 7f), Triple(132f, 22f, 5f), Triple(-24f, 112f, 4.5f), Triple(164f, 98f, 6f)).forEachIndexed { j, (x, y, r) ->
            desconchon(s, a, Offset(s.cx + x * U, y * U), r * U, 8320 + 7 * j)
        }
        // El techo: lo de más arriba, en penumbra.
        drawRect(Brush.verticalGradient(listOf(a.sombra(if (a.oscuro) 0.5f else 0.28f), a.sombra(0f)), 0f, 26f * U), Offset.Zero, Size(w, 26f * U))
        altavoz(s, a)
        tuberia(s, a)
        canaleta(s, a)
    }

    /** Las juntas de los bloques, en hiladas trabadas, con su bisel claro debajo. En dos caminos. */
    private fun DrawScope.bloques(s: SitioLibretaRefugio, a: AireRefugio, hasta: Float) {
        val w = s.w; val U = s.U; val u = density
        val bh = 32f * U; val bw = 82f * U
        val juntas = Path(); val biseles = Path()
        var fila = 0
        var y = 13f * U
        var ya = 0f
        while (ya < hasta && fila < 60) {
            if (y < hasta) {
                juntas.addRect(Rect(0f, y - 0.6f * u, w, y + 0.6f * u))
                biseles.addRect(Rect(0f, y + 0.6f * u, w, y + 1.3f * u))
            }
            var x = (if (fila % 2 == 0) 0f else bw / 2) + (s.cx % bw) - bw
            val b = minOf(y, hasta)
            if (b > ya) while (x < w) {
                if (x > -2f) {
                    juntas.addRect(Rect(x - 0.6f * u, ya, x + 0.6f * u, b))
                    biseles.addRect(Rect(x + 0.6f * u, ya, x + 1.3f * u, b))
                }
                x += bw
            }
            ya = y; y += bh; fila++
        }
        val l = s.luz(a, Offset(s.cx, hasta * 0.5f), true)
        drawPath(juntas, if (a.oscuro) P.NOCHE.copy(alpha = 0.5f) else a.sombra(0.14f))
        drawPath(biseles, if (a.oscuro) P.FOSFORO_CLARO.copy(alpha = 0.05f) else l.b(0.3f))
    }

    /** Un desconchón: el hueco con su borde de arriba en sombra y el hormigón que asoma. */
    private fun DrawScope.desconchon(s: SitioLibretaRefugio, a: AireRefugio, c: Offset, r: Float, semilla: Int) {
        val u = density
        val l = s.luz(a, c, true)
        val p = escamaRefugio(c, r * 1.4f, r, semilla, 9)
        drawPath(p, l.s(0.2f))
        translate(0.8f * u, 0.8f * u) { clipPath(p) { drawPath(p, l.c(mezcla(P.CREMA_OSC, P.HORMIGON, 0.55f))) } }
        for (j in 0 until 3) drawCircle(l.s(0.25f), 0.5f * u, Offset(c.x + r * (azar(semilla + 3, j) - 0.4f), c.y + r * 0.5f * (azar(semilla + 4, j) - 0.3f)))
    }

    /** La canaleta de cables de lado a lado (la del Ideario): la bandeja de chapa, sus grapas y tres cables que cuelgan entre ellas. */
    private fun DrawScope.canaleta(s: SitioLibretaRefugio, a: AireRefugio) {
        val w = s.w; val U = s.U; val u = density
        val y = s.canaleta; val al = 7f * U
        val l = s.luz(a, Offset(s.cx - 80f * U, y))
        drawRect(l.s(0.22f), Offset(0f, y + al), Size(w, al * 0.7f))
        cromoRefugio(Rect(0f, y, w, y + al), l, brillo = 0.35f)
        drawRect(s.luz(a, Offset(s.cx, y)).c(P.ACERO).copy(alpha = 0.55f), Offset(0f, y), Size(w, al))
        drawRect(l.s(0.25f), Offset(0f, y + al - 1.2f * u), Size(w, 1.2f * u))
        val paso = 84f * U
        val x0 = (s.cx % paso) - paso
        val grapas = (0 until 12).map { x0 + it * paso }.filter { it < w + paso }
        val cables = listOf(mezcla(P.TINTA, P.OLIVA_OSC, 0.3f) to 2.4f, P.TEAL to 2f, P.OCRE to 1.6f)
        cables.forEachIndexed { j, (col, gr) ->
            val yc = y + al + (1.2f + j * 1.8f) * U
            for (k in 0 until grapas.size - 1) {
                val xa = grapas[k]; val xb = grapas[k + 1]
                val lc = s.luz(a, Offset((xa + xb) / 2, yc))
                val cuelga = (3f + 5f * azar(8340 + j, k)) * U
                val p = Path().apply { moveTo(xa, yc - 1f * U); cubicTo(xa + (xb - xa) * 0.3f, yc + cuelga, xa + (xb - xa) * 0.7f, yc + cuelga, xb, yc - 1f * U) }
                translate(3f * U, 2.5f * U) { drawPath(p, lc.s(0.12f), style = Stroke(gr * u)) }
                drawPath(p, lc.c(col), style = Stroke(gr * u, cap = StrokeCap.Round))
                drawPath(p, lc.b(0.3f), style = Stroke(gr * 0.3f * u))
            }
        }
        grapas.forEach { x ->
            val lg = s.luz(a, Offset(x, y))
            drawRect(lg.s(0.2f), Offset(x - 2.5f * U + 1.5f * u, y - 2f * U + 1.5f * u), Size(5f * U, al + 9f * U))
            drawRect(lg.c(P.ACERO_OSC), Offset(x - 2.5f * U, y - 2f * U), Size(5f * U, al + 9f * U))
            drawRect(lg.b(0.4f), Offset(x - 2.5f * U, y - 2f * U), Size(1f * u, al + 9f * U))
            drawCircle(lg.c(P.ACERO), 1.1f * u, Offset(x, y + al + 5.5f * U))
        }
    }

    /**
     * El altavoz del refugio, el que marca el día: la caja de esquinas redondas de esmalte verde azulado con su marco de cromo, la
     * rejilla de lamas sobre la tela, colgada de su escuadra, y el cable que sube a la canaleta.
     */
    private fun DrawScope.altavoz(s: SitioLibretaRefugio, a: AireRefugio) {
        val U = s.U; val u = density
        val r = s.altavoz
        if (r.right < 0f) return
        val l = s.luz(a, r.center)
        val hacia = s.hacia(a, r.center)
        // El cable, que sube a la canaleta, y la escuadra.
        val cable = Path().apply { moveTo(r.right - 9f * U, r.top + 2f * U); cubicTo(r.right - 6f * U, r.top - 10f * U, r.right + 4f * U, s.canaleta + 20f * U, r.right + 10f * U, s.canaleta + 7f * U) }
        translate(2.5f * U, 2f * U) { drawPath(cable, l.s(0.15f), style = Stroke(1.8f * u)) }
        drawPath(cable, l.c(P.TINTA), style = Stroke(1.6f * u, cap = StrokeCap.Round))
        val esc = Rect(r.center.x - 4f * U, r.top - 7f * U, r.center.x + 4f * U, r.top + 2f * U)
        drawRect(l.c(P.ACERO_OSC), esc.topLeft, esc.size)
        drawRect(l.b(0.4f), esc.topLeft, Size(esc.width, 1f * u))
        // La sombra en el muro.
        val so = if (a.oscuro) Offset(-2f * U, 4f * U) else Offset(5f * U, 4f * U)
        drawRoundRect(l.s(if (a.oscuro) 0.4f else 0.24f), r.topLeft + so, r.size, CornerRadius(9f * U))
        // La caja, el marco de cromo, la tela y las lamas.
        val caja = Path().apply { addRoundRect(RoundRect(r, CornerRadius(9f * U))) }
        planosRefugio(caja, l.c(P.TEAL), l, hacia, 0.16f, 0.2f)
        drawRoundRect(l.b(0.35f), r.topLeft + Offset(2f * U, 1.2f * U), Size(r.width - 4f * U, 1.4f * u), CornerRadius(1f * u))
        val rej = Rect(r.left + 7f * U, r.top + 6f * U, r.right - 7f * U, r.bottom - 7f * U)
        drawRoundRect(l.c(P.CROMO_OSC), rej.topLeft - Offset(1.5f * U, 1.5f * U), Size(rej.width + 3f * U, rej.height + 3f * U), CornerRadius(5f * U))
        drawRoundRect(l.c(mezcla(P.VINILO, P.OCRE, 0.35f)), rej.topLeft, rej.size, CornerRadius(4f * U))
        val lamas = Path()
        var y = rej.top + 2.5f * U
        while (y < rej.bottom - 1.5f * U) { lamas.addRoundRect(RoundRect(Rect(rej.left + 1f * U, y, rej.right - 1f * U, y + 1.8f * U), CornerRadius(0.9f * U))); y += 3.6f * U }
        translate(0f, 0.9f * U) { drawPath(lamas, l.s(0.35f)) }
        drawPath(lamas, l.c(P.CROMO))
        clipPath(lamas) { drawRect(l.b(0.5f), Offset(rej.left, rej.top), Size(rej.width * 0.4f, rej.height)) }
        // El piloto del altavoz (ámbar, encendido de noche).
        val pi = Offset(r.right - 6f * U, r.bottom - 3.6f * U)
        if (a.oscuro) mancha(pi, 7f * U, P.AMBAR.copy(alpha = 0.45f))
        drawCircle(if (a.oscuro) P.AMBAR else l.c(mezcla(P.AMBAR, P.OCRE, 0.5f)), 1.4f * U, pi)
    }

    /** La tubería verde azulada que baja por la derecha (la del Ideario) y entra en la consola, con sus abrazaderas y la llave naranja. */
    private fun DrawScope.tuberia(s: SitioLibretaRefugio, a: AireRefugio) {
        val U = s.U; val u = density
        val x = s.tuboX; val r = 4.2f * U
        if (x - r > s.w) return
        val fin = s.remate + 1f * U
        val l = s.luz(a, Offset(x, fin * 0.6f))
        val tubo = Rect(x - r, 0f, x + r, fin)
        val so = if (a.oscuro) Offset(-3f * U, 0f) else Offset(5f * U, 0f)
        drawRect(l.s(0.18f), Offset(tubo.left + so.x, 0f), Size(tubo.width, fin))
        cilindroRefugio(Path().apply { addRect(tubo) }, l.c(mezcla(P.TEAL, P.ACERO, 0.2f)), l, s.hacia(a, tubo.center), 0.5f)
        listOf(36f * U, 96f * U).forEach { y ->
            val la = s.luz(a, Offset(x, y))
            drawRect(la.s(0.2f), Offset(tubo.right, y + 1.5f * u), Size(6f * U, 4f * U))
            drawRect(la.c(P.ACERO_OSC), Offset(tubo.left - 1.5f * U, y), Size(tubo.width + 3f * U, 4f * U))
            drawRect(la.b(0.45f), Offset(tubo.left - 1.5f * U, y), Size(tubo.width + 3f * U, 1f * u))
            drawCircle(la.c(P.ACERO), 1.3f * u, Offset(tubo.right + 3f * U, y + 2f * U))
        }
        // La llave de paso, naranja.
        val lv = s.luz(a, Offset(x, 66f * U))
        val c = Offset(x + 1f * U, 66f * U)
        val rv = 7f * U
        drawCircle(lv.s(0.25f), rv, c + Offset(2f * U, 2f * U), style = Stroke(2.2f * U))
        drawCircle(lv.c(P.NARANJA), rv, c, style = Stroke(2.2f * U))
        for (k in 0 until 3) { val an = k * 2.094f + 0.5f; drawLine(lv.c(P.NARANJA), c, Offset(c.x + rv * cos(an), c.y + rv * sin(an)), 1.5f * U) }
        drawArc(lv.b(0.6f), 190f, 70f, false, Offset(c.x - rv, c.y - rv), Size(rv * 2, rv * 2), style = Stroke(0.8f * u))
        drawCircle(lv.c(P.ACERO), 1.6f * U, c)
        // La brida donde entra en el remate.
        val lb = s.luz(a, Offset(x, fin))
        drawRect(lb.c(P.ACERO_OSC), Offset(x - r - 2.5f * U, fin - 4f * U), Size(2 * r + 5f * U, 4f * U))
        drawRect(lb.b(0.5f), Offset(x - r - 2.5f * U, fin - 4f * U), Size(2 * r + 5f * U, 1f * u))
    }

    // ---------------------------------------------------------------- la consola

    private fun DrawScope.consola(s: SitioLibretaRefugio, a: AireRefugio) {
        val w = s.w; val U = s.U; val u = density
        // La sombra de la consola en el muro, encima del remate.
        drawRect(Brush.verticalGradient(listOf(a.sombra(0f), a.sombra(if (a.oscuro) 0.5f else 0.3f)), s.remate - 7f * U, s.remate), Offset(0f, s.remate - 7f * U), Size(w, 7f * U))
        // El tablero de mando inclinado, de esmalte verde agua, con su luz (más clara arriba: mira al techo).
        with(s) { campo(a, Rect(0f, s.tableroArriba, w, s.pie), P.AGUA, paso = 3f) }
        drawRect(Brush.verticalGradient(listOf(a.sombra(0f), a.sombra(if (a.oscuro) 0.25f else 0.12f)), s.tableroArriba, s.pie), Offset(0f, s.tableroArriba), Size(w, s.pie - s.tableroArriba))
        pinceladas(Rect(0f, s.tableroArriba, w, s.pie), if (a.oscuro) a.hondo else P.AGUA_OSC, 8360, 14, u, 0.07f)
        // El remate: el canto redondo de arriba, con la banda de cromo.
        with(s) { campo(a, Rect(0f, s.remate, w, s.tableroArriba), P.AGUA_LUZ, paso = 2f) }
        drawRect(s.luz(a, Offset(s.cx - 100f * U, s.remate)).b(0.55f), Offset(0f, s.remate), Size(w, 1.2f * u))
        val banda = Rect(0f, s.tableroArriba - 3f * U, w, s.tableroArriba + 1f * U)
        cromoRefugio(banda, s.luz(a, Offset(s.cx - 60f * U, banda.center.y)), brillo = 0.7f)
        drawRect(a.sombra(if (a.oscuro) 0.45f else 0.25f), Offset(0f, banda.bottom), Size(w, 1.6f * U))
        // Los tornillos del tablero.
        var tx = (s.cx % (64f * U)) - 32f * U
        while (tx < w) { tornilloRefugio(Offset(tx, s.tableroArriba + 5f * U), 1.4f * U, s.luz(a, Offset(tx, s.tableroArriba + 5f * U)), (tx / U).toInt()); tx += 64f * U }

        pantalla(s, a)
        manometro(s, a, Offset(s.pantalla.left - 26f * U, 161f * U), 14f * U, 8370)
        manometro(s, a, Offset(s.tabla.right + 22f * U, 152f * U), 12.5f * U, 8371)
        palancas(s, a)

        // El canal de cromo al pie del tablero, donde se apoya la carpeta.
        val canal = Rect(0f, s.pie, w, s.mesa)
        cromoRefugio(canal, s.luz(a, Offset(s.cx - 60f * U, canal.center.y)), brillo = 0.75f)
        drawRect(a.sombra(if (a.oscuro) 0.55f else 0.35f), Offset(0f, canal.top + canal.height * 0.45f), Size(w, 1.4f * U))
        // La cubierta de formica, con sus bumeranes, vista desde arriba.
        val cub = Rect(0f, s.mesa, w, s.canto)
        with(s) { campo(a, cub, FORMICA, paso = 3f) }
        bumeranes(s, a, cub)
        drawRect(Brush.verticalGradient(listOf(a.sombra(if (a.oscuro) 0.45f else 0.28f), a.sombra(0f)), cub.top, cub.top + 5f * U), cub.topLeft, Size(w, 5f * U))
        // El canto de cromo de la cubierta.
        val canto = Rect(0f, s.canto, w, s.frente)
        cromoRefugio(canto, s.luz(a, Offset(s.cx - 40f * U, canto.center.y)), brillo = 0.95f)
        drawRect(s.luz(a, Offset(s.cx, canto.top)).b(0.7f), Offset(0f, canto.top), Size(w, 1f * u))
        // De noche, el canto coge el charco de la lámpara a la derecha y el del fósforo a la izquierda (su reflejo en el cromo).
        if (a.oscuro) {
            fun reflejo(x0: Float, ancho: Float, col: Color, al: Float) =
                drawRect(Brush.horizontalGradient(listOf(col.copy(alpha = 0f), col.copy(alpha = al), col.copy(alpha = 0f)), x0 - ancho, x0 + ancho), Offset(x0 - ancho, canto.top), Size(2f * ancho, canto.height * 0.55f))
            reflejo(s.tabla.right + 30f * U, 78f * U, P.AMBAR, 0.8f)
            reflejo(s.pantalla.center.x, 70f * U, P.FOSFORO_CLARO, 0.35f)
        }
        frente(s, a)
    }

    /**
     * El frente de la consola, de esmalte verde azulado con su luz (de noche, lo que rebosa por el canto: el ámbar a la derecha,
     * el fósforo a la izquierda): las rejillas de ventilación, el junquillo, el cajón de los partes con su tirador y su
     * portaetiquetas en blanco, la portezuela del filtro con sus bisagras, su manija y su rejilla, los golpes del esmalte y el
     * zócalo con su filete de cromo y las rozaduras de los zapatos.
     */
    private fun DrawScope.frente(s: SitioLibretaRefugio, a: AireRefugio) {
        val w = s.w; val U = s.U; val u = density
        val fr = Rect(0f, s.frente, w, s.h)
        val zoc = Rect(0f, s.h - 7f * U, w, s.h)
        with(s) { campo(a, fr, FRENTE, paso = 3f, muestras = 31) }
        drawRect(Brush.verticalGradient(listOf(a.sombra(if (a.oscuro) 0.3f else 0.3f), a.sombra(0f)), fr.top, fr.top + 5f * U), fr.topLeft, Size(w, 5f * U))
        fun l(x: Float, y: Float) = s.luz(a, Offset(s.cx + x * U, y))
        // Las rejillas de la izquierda.
        // Las rejillas: la ranura honda y el labio de abajo, que coge la luz de su sitio.
        val rejillas = Path()
        fun rejilla(dx: Float, ancho: Float, filas: Int, y0: Float) {
            val x0 = s.cx + dx * U
            val luces = Path()
            for (k in 0 until filas) {
                val y = y0 + 5f * k * U
                rejillas.addRoundRect(RoundRect(Rect(x0, y, x0 + ancho * U, y + 2.2f * U), CornerRadius(1.1f * U)))
                luces.addRect(Rect(x0, y + 2.2f * U, x0 + ancho * U, y + 2.9f * U))
            }
            val lr = s.luz(a, Offset(x0 + ancho * U / 2, y0))
            drawPath(luces, if (a.oscuro) lr.filo(0.7f) else lr.b(0.4f))
        }
        rejilla(-150f, 40f, 4, s.frente + 10f * U); rejilla(-104f, 40f, 4, s.frente + 10f * U)
        // El cajón de los partes, bajo la carpeta, y la portezuela del filtro, a la derecha: cada uno con su ranura alrededor.
        val cajon = Rect(s.cx - 40f * U, s.frente + 6f * U, s.cx + 54f * U, zoc.top - 4.5f * U)
        val puerta = Rect(s.cx + 66f * U, s.frente + 4f * U, s.cx + 178f * U, zoc.top - 3f * U)
        val dxS = if (a.oscuro) 0f else 1.2f * U
        listOf(cajon, puerta).forEach { r ->
            val lr = s.luz(a, r.center)
            drawRect(lr.s(if (a.oscuro) 0.55f else 0.4f), Offset(r.left - 1f * U, r.top - 1f * U), Size(r.width + 2f * U, r.height + 2f * U))
            drawRect(lr.s(if (a.oscuro) 0.35f else 0.22f), Offset(r.left + dxS, r.top + 1.6f * U), r.size)
            with(s) { campo(a, r, mezcla(FRENTE, P.AGUA_LUZ, 0.1f), paso = 3f, muestras = 13) }
            drawRect(lr.b(0.55f), r.topLeft, Size(r.width, 1f * u))
            drawRect(if (a.oscuro) lr.filo(0.5f) else lr.b(0.3f), r.topLeft, Size(1f * u, r.height))
            drawRect(lr.s(0.3f), Offset(r.left, r.bottom - 1.2f * u), Size(r.width, 1.2f * u))
        }
        rejilla(78f, 34f, 3, puerta.top + 6f * U); rejilla(118f, 34f, 3, puerta.top + 6f * U)
        drawPath(rejillas, if (a.oscuro) a.hondo.copy(alpha = 0.85f) else a.sombra(0.5f))
        // El tirador de puente del cajón, de cromo, con su sombra, y el portaetiquetas sin tarjeta escrita.
        val cy = cajon.center.y
        val tir = Rect(s.cx + 14f * U, cy - 1.6f * U, s.cx + 42f * U, cy + 1.6f * U)
        val lt = s.luz(a, tir.center)
        drawRoundRect(lt.s(0.45f), tir.topLeft + Offset(dxS + 0.6f * U, 2.2f * U), tir.size, CornerRadius(1.6f * U))
        listOf(tir.left + 2f * U, tir.right - 4f * U).forEach { x -> drawRect(lt.c(P.CROMO_OSC), Offset(x, cy - 3f * U), Size(2f * U, 6f * U)) }
        cromoRefugio(tir, lt, brillo = 0.9f)
        val eti = Rect(s.cx - 30f * U, cy - 4.5f * U, s.cx + 2f * U, cy + 4.5f * U)
        val le = s.luz(a, eti.center)
        drawRect(le.s(0.35f), eti.topLeft + Offset(dxS + 0.5f * U, 1f * U), eti.size)
        cromoRefugio(eti, le, brillo = 0.6f)
        val tarjeta = Rect(eti.left + 1.6f * U, eti.top + 1.6f * U, eti.right - 1.6f * U, eti.bottom - 1.2f * U)
        drawRect(le.c(CarpetaLibretaRefugio.COPIAS[0]), tarjeta.topLeft, tarjeta.size)
        drawRect(le.s(0.25f), tarjeta.topLeft, Size(tarjeta.width, 1f * u))
        // La portezuela: dos bisagras a la izquierda y la manija de cuarto de vuelta a la derecha.
        listOf(puerta.top + 3f * U, puerta.bottom - 7f * U).forEach { y -> cromoRefugio(Rect(puerta.left - 1.2f * U, y, puerta.left + 1.8f * U, y + 4f * U), s.luz(a, Offset(puerta.left, y)), vertical = true, brillo = 0.6f) }
        val mc = Offset(puerta.right - 9f * U, puerta.center.y)
        val lm = s.luz(a, mc)
        drawCircle(lm.s(0.4f), 3.6f * U, mc + Offset(dxS + 0.4f * U, 1.4f * U))
        drawCircle(lm.c(P.CROMO_OSC), 3.6f * U, mc)
        drawCircle(lm.c(P.CROMO), 2.8f * U, mc)
        rotate(-25f, mc) { cromoRefugio(Rect(mc.x - 1.2f * U, mc.y - 5f * U, mc.x + 1.2f * U, mc.y + 5f * U), lm, vertical = true, brillo = 0.9f) }
        // El zócalo de la consola, más hondo, con su filete de cromo y las rozaduras de los zapatos.
        with(s) { campo(a, zoc, mezcla(FRENTE, P.TINTA, 0.5f), paso = 7f * U, muestras = 31) }
        cromoRefugio(Rect(0f, zoc.top - 1.6f * U, w, zoc.top), s.luz(a, Offset(s.cx - 60f * U, zoc.top)), brillo = 0.6f)
        val roces = Path()
        for (k in 0 until 7) {
            val x = s.cx + (-170f + 52f * k + 18f * azar(8385, k)) * U
            roces.addOval(Rect(x, zoc.top + (1.8f + 2.4f * azar(8386, k)) * U, x + (6f + 8f * azar(8387, k)) * U, zoc.top + (3f + 2.4f * azar(8386, k)) * U))
        }
        drawPath(roces, a.sombra(if (a.oscuro) 0.3f else 0.22f))
        // El junquillo de cromo vertical y los golpes del esmalte: la abolladura de la portezuela y los saltados.
        val jx = s.cx - 52f * U
        cromoRefugio(Rect(jx, fr.top + 3f * U, jx + 3f * U, zoc.top - 1.6f * U), l(-52f, fr.top + 20f * U), vertical = true, brillo = 0.6f)
        abolladuraRefugio(Offset(s.cx + 96f * U, puerta.bottom - 3.4f * U), 7f * U, 2.4f * U, l(96f, puerta.bottom - 3.4f * U))
        listOf(Triple(-118f, s.frente + 6f * U, 2.4f), Triple(150f, s.canto - 1f * U, 2f), Triple(-38f, cajon.top + 1.5f * U, 1.8f), Triple(170f, puerta.bottom + 0.5f * U, 2.2f), Triple(-80f, zoc.top - 3f * U, 1.6f)).forEachIndexed { k, (dx, y, r) ->
            val ls = l(dx, y)
            saltadoRefugio(Offset(s.cx + dx * U, y), r * U, 8380 + k, ls.c(P.TINTA), ls.b(0.5f))
        }
    }

    /** Los bumeranes de la formica: formas en V apagadas, sembradas sin orden, en un solo camino; y unas motas. */
    private fun DrawScope.bumeranes(s: SitioLibretaRefugio, a: AireRefugio, r: Rect) {
        val U = s.U
        val b = Path(); val motas = Path()
        val paso = 34f * U
        var x = (s.cx % paso) - paso; var k = 0
        while (x < s.w + paso && k < 60) {
            val y = r.top + r.height * (0.25f + 0.5f * azar(8390, k))
            val an = azar(8391, k) * 6.28f
            val l = 7f * U
            val c = Offset(x + paso * 0.5f * azar(8392, k), y)
            val p1 = Offset(c.x + l * cos(an), c.y + l * 0.35f * sin(an))
            val p2 = Offset(c.x + l * cos(an + 1.9f), c.y + l * 0.35f * sin(an + 1.9f))
            b.moveTo(p1.x, p1.y); b.quadraticTo(c.x, c.y - 0.6f * U, p2.x, p2.y)
            motas.addOval(Rect(c.x + 9f * U, y - 2f * U, c.x + 10.4f * U, y - 1.4f * U))
            x += paso; k++
        }
        val l = s.luz(a, r.center)
        drawPath(b, l.c(BUMERAN).copy(alpha = 0.35f), style = Stroke(1.6f * U, cap = StrokeCap.Round))
        drawPath(motas, l.c(P.TEAL).copy(alpha = 0.4f))
    }

    /**
     * La pantalla de fósforo de la depuradora, en el tablero: el bisel de cromo de esquinas redondas, el vidrio abombado, la
     * retícula y la curva del nivel del agua; de día encendida y floja, de noche la luz fría del rincón.
     */
    private fun DrawScope.pantalla(s: SitioLibretaRefugio, a: AireRefugio) {
        val U = s.U; val u = density
        val r = s.pantalla
        if (r.right < 0f) return
        val l = s.luz(a, r.center)
        if (a.oscuro) mancha(r.center, 62f * U, P.FOSFORO.copy(alpha = 0.16f))
        drawRoundRect(l.s(0.35f), r.topLeft + Offset(2.5f * U, 2.5f * U), r.size, CornerRadius(8f * U))
        drawRoundRect(l.c(P.CROMO_OSC), r.topLeft, r.size, CornerRadius(8f * U))
        cromoRefugio(Rect(r.left + 2f * U, r.top + 1f * U, r.right - 2f * U, r.top + 4f * U), l, brillo = 0.6f)
        val v = r.deflate(4f * U)
        val vidrio = if (a.oscuro) mezcla(P.PANTALLA, P.FOSFORO, 0.22f) else mezcla(P.PANTALLA, P.AGUA_OSC, 0.25f)
        drawRoundRect(vidrio, v.topLeft, v.size, CornerRadius(6f * U))
        drawRoundRect(Brush.radialGradient(listOf(P.FOSFORO.copy(alpha = if (a.oscuro) 0.35f else 0.14f), Color.Transparent), v.center, v.width * 0.6f), v.topLeft, v.size, CornerRadius(6f * U))
        // La retícula y la curva del nivel.
        val fos = if (a.oscuro) P.FOSFORO else mezcla(P.FOSFORO, P.AGUA_LUZ, 0.3f)
        val ret = Path()
        for (k in 1..3) ret.addRect(Rect(v.left + v.width * k / 4f, v.top + 2f * U, v.left + v.width * k / 4f + 0.6f * u, v.bottom - 2f * U))
        for (k in 1..2) ret.addRect(Rect(v.left + 2f * U, v.top + v.height * k / 3f, v.right - 2f * U, v.top + v.height * k / 3f + 0.6f * u))
        drawPath(ret, fos.copy(alpha = if (a.oscuro) 0.28f else 0.22f))
        val curva = Path().apply {
            moveTo(v.left + 3f * U, v.bottom - v.height * 0.3f)
            cubicTo(v.left + v.width * 0.3f, v.bottom - v.height * 0.32f, v.left + v.width * 0.4f, v.top + v.height * 0.35f, v.left + v.width * 0.62f, v.top + v.height * 0.42f)
            cubicTo(v.left + v.width * 0.8f, v.top + v.height * 0.48f, v.right - v.width * 0.12f, v.top + v.height * 0.3f, v.right - 3f * U, v.top + v.height * 0.33f)
        }
        if (a.oscuro) drawPath(curva, fos.copy(alpha = 0.3f), style = Stroke(3.4f * u, cap = StrokeCap.Round))
        drawPath(curva, fos.copy(alpha = if (a.oscuro) 0.95f else 0.75f), style = Stroke(1.3f * u, cap = StrokeCap.Round))
        // El brillo del vidrio y las líneas de barrido.
        drawRoundRect(Color.White.copy(alpha = if (a.oscuro) 0.06f else 0.16f), Offset(v.left + 3f * U, v.top + 2f * U), Size(v.width * 0.4f, v.height * 0.18f), CornerRadius(4f * U))
        val barrido = Path()
        var y = v.top + 1.5f * U
        while (y < v.bottom) { barrido.addRect(Rect(v.left, y, v.right, y + 0.6f * u)); y += 2.6f * U }
        drawPath(barrido, Color.Black.copy(alpha = 0.12f))
        // Los dos mandos de baquelita, a la derecha del bisel.
        listOf(r.top + 10f * U, r.top + 25f * U).forEach { my ->
            val c = Offset(r.right + 6.5f * U, my)
            val lm = s.luz(a, c)
            drawCircle(lm.s(0.35f), 3.6f * U, c + Offset(1f * U, 1.2f * U))
            drawCircle(lm.c(P.BAQUELITA), 3.4f * U, c)
            drawCircle(lm.b(0.45f), 1.4f * U, c - Offset(1f * U, 1f * U))
            drawLine(lm.c(P.VINILO), c, c + Offset(0f, -2.6f * U), 0.8f * u)
        }
    }

    /** Un manómetro: el bisel de cromo, la esfera crema sin cifras con sus marcas y su tramo verde, ámbar y coral, la aguja y su eje. */
    private fun DrawScope.manometro(s: SitioLibretaRefugio, a: AireRefugio, c: Offset, r: Float, semilla: Int) {
        if (c.x + r < 0f || c.x - r > s.w) return
        val u = density
        val l = s.luz(a, c)
        drawCircle(l.s(0.4f), r * 1.1f, c + Offset(2f * s.U, 2.4f * s.U))
        drawCircle(l.c(P.CROMO_OSC), r * 1.1f, c)
        drawCircle(l.c(P.CROMO), r * 1.02f, c)
        drawArc(l.b(0.7f), 190f, 80f, false, Offset(c.x - r * 0.98f, c.y - r * 0.98f), Size(r * 1.96f, r * 1.96f), style = Stroke(1.2f * u))
        drawCircle(l.c(mezcla(P.VINILO, P.MANTEQUILLA, 0.15f)), r * 0.86f, c)
        // Los tramos de color y las marcas, en un solo camino cada cosa.
        val ra = r * 0.66f
        val arco = Rect(c.x - ra, c.y - ra, c.x + ra, c.y + ra)
        drawArc(l.c(P.TEAL).copy(alpha = 0.85f), 140f, 130f, false, arco.topLeft, arco.size, style = Stroke(r * 0.12f))
        drawArc(l.c(P.OCRE).copy(alpha = 0.9f), 270f, 70f, false, arco.topLeft, arco.size, style = Stroke(r * 0.12f))
        drawArc(l.c(P.CORAL).copy(alpha = 0.9f), 340f, 60f, false, arco.topLeft, arco.size, style = Stroke(r * 0.12f))
        val marcas = Path()
        for (k in 0..10) {
            val an = Math.toRadians(140.0 + 26.0 * k).toFloat()
            val r0 = r * (if (k % 5 == 0) 0.54f else 0.6f)
            marcas.moveTo(c.x + r0 * cos(an), c.y + r0 * sin(an)); marcas.lineTo(c.x + r * 0.76f * cos(an), c.y + r * 0.76f * sin(an))
        }
        drawPath(marcas, l.c(P.TINTA).copy(alpha = 0.7f), style = Stroke(0.7f * u))
        val an = Math.toRadians(200.0 + 90.0 * azar(semilla, 1)).toFloat()
        drawLine(l.s(0.3f), c + Offset(0.8f * u, 1f * u), Offset(c.x + r * 0.7f * cos(an) + 0.8f * u, c.y + r * 0.7f * sin(an) + 1f * u), 1.1f * u, StrokeCap.Round)
        drawLine(l.c(P.TOMATE), c, Offset(c.x + r * 0.7f * cos(an), c.y + r * 0.7f * sin(an)), 1.1f * u, StrokeCap.Round)
        drawCircle(l.c(P.TINTA), r * 0.1f, c)
        // El vidrio.
        drawArc(Color.White.copy(alpha = if (a.oscuro) 0.08f else 0.3f), 200f, 60f, false, Offset(c.x - r * 0.72f, c.y - r * 0.72f), Size(r * 1.44f, r * 1.44f), style = Stroke(1.4f * u))
    }

    /** Las palancas de la depuradora, a la derecha: tres interruptores de cromo con su placa y su piloto (ámbar, verde y uno apagado). */
    private fun DrawScope.palancas(s: SitioLibretaRefugio, a: AireRefugio) {
        val U = s.U; val u = density
        val x0 = s.tabla.right + 64f * U
        if (x0 > s.w) return
        val placa = Rect(x0 - 8f * U, 160f * U, x0 + 48f * U, 186f * U)
        val l = s.luz(a, placa.center)
        drawRoundRect(l.s(0.3f), placa.topLeft + Offset(1.5f * U, 2f * U), placa.size, CornerRadius(3f * U))
        drawRoundRect(l.c(P.CROMO_OSC), placa.topLeft, placa.size, CornerRadius(3f * U))
        drawRoundRect(l.c(mezcla(P.CROMO, P.AGUA_LUZ, 0.2f)), placa.topLeft + Offset(1f * U, 1f * U), Size(placa.width - 2f * U, placa.height - 2f * U), CornerRadius(2.5f * U))
        val pilotos = listOf(P.AMBAR, P.FOSFORO, null)
        for (k in 0 until 3) {
            val x = x0 + k * 18f * U
            val base = Offset(x + 2f * U, placa.top + 17f * U)
            val lk = s.luz(a, base)
            drawCircle(lk.c(P.CROMO_OSC), 3f * U, base)
            drawCircle(lk.c(P.CROMO), 2.2f * U, base)
            val arriba = (k != 1)
            val punta = base + Offset(if (arriba) -1.5f * U else 1.5f * U, if (arriba) -7f * U else 6f * U)
            drawLine(lk.s(0.35f), base + Offset(1f * U, 1f * U), punta + Offset(1f * U, 1f * U), 1.6f * U, StrokeCap.Round)
            drawLine(lk.c(P.CROMO_LUZ), base, punta, 1.6f * U, StrokeCap.Round)
            drawCircle(lk.c(P.CROMO), 1.4f * U, punta)
            val p = Offset(x + 2f * U, placa.top + 5f * U)
            val col = pilotos[k]
            if (col != null && (a.oscuro || k == 0)) mancha(p, 6f * U, col.copy(alpha = if (a.oscuro) 0.55f else 0.25f))
            drawCircle(lk.c(P.CROMO_OSC), 2.2f * U, p)
            drawCircle(if (col == null) lk.c(mezcla(P.AMBAR, P.TINTA, 0.6f)) else if (a.oscuro) col else mezcla(col, P.VINILO, 0.25f), 1.5f * U, p)
            drawCircle(Color.White.copy(alpha = 0.6f), 0.5f * U, p - Offset(0.5f * U, 0.5f * U))
        }
    }

    // ---------------------------------------------------------------- lo que hay en la cubierta

    /** La gradilla de alambre con los cuatro tubos de muestra del agua, de turbia a limpia, con sus tapones de goma. */
    private fun DrawScope.gradilla(s: SitioLibretaRefugio, a: AireRefugio) {
        val U = s.U; val u = density
        val cx = s.tabla.left - 52f * U
        if (cx + 30f * U < 0f) return
        val pie = s.mesa + 12f * U
        val l = s.luz(a, Offset(cx, pie - 20f * U))
        val ancho = 50f * U
        // La sombra en la formica y en el tablero.
        val so = if (a.oscuro) Offset(5f * U, 0f) else Offset(7f * U, 0f)
        drawOval(l.s(if (a.oscuro) 0.5f else 0.3f), Offset(cx - ancho / 2 + so.x - 2f * U, pie - 3f * U), Size(ancho + 6f * U, 6f * U))
        // Los tubos, detrás de la barra de delante.
        for (k in 0 until 4) {
            val x = cx - ancho / 2 + 8f * U + k * 11.4f * U
            val alto = 32f * U
            val tubo = Rect(x - 3.4f * U, pie - alto, x + 3.4f * U, pie - 2f * U)
            val lt = s.luz(a, tubo.center)
            val agua = MUESTRAS[k]
            val nivel = tubo.top + alto * (0.26f + 0.08f * azar(8400, k))
            // El vidrio, el agua (que de noche se enciende con la luz que le llega) y el menisco.
            drawRoundRect(lt.c(mezcla(P.AGUA_VIDRIO, P.VINILO, 0.5f)).copy(alpha = 0.35f), tubo.topLeft, tubo.size, CornerRadius(3.4f * U))
            val aguaC = if (a.oscuro) mezcla(lt.c(agua), mezcla(agua, lt.tinte, 0.45f), (lt.k * 1.3f).coerceAtMost(0.85f)) else lt.c(agua)
            drawRoundRect(aguaC, Offset(tubo.left + 0.6f * U, nivel), Size(tubo.width - 1.2f * U, tubo.bottom - nivel - 0.4f * U), CornerRadius(3f * U))
            drawRect(lt.b(0.6f), Offset(tubo.left + 1.2f * U, nivel + 1f * U), Size(1f * U, tubo.bottom - nivel - 4f * U))
            drawRect(lt.c(mezcla(agua, P.CROMO_LUZ, 0.4f)), Offset(tubo.left + 0.6f * U, nivel), Size(tubo.width - 1.2f * U, 0.9f * U))
            drawRoundRect(lt.b(0.45f), tubo.topLeft, tubo.size, CornerRadius(3.4f * U), style = Stroke(0.7f * u))
            // El tapón de goma.
            val tap = Rect(tubo.left - 0.6f * U, tubo.top - 4f * U, tubo.right + 0.6f * U, tubo.top + 2.5f * U)
            drawRoundRect(lt.c(if (k == 2) P.TEAL else P.CORAL), tap.topLeft, tap.size, CornerRadius(1.2f * U))
            drawRect(lt.b(0.35f), tap.topLeft + Offset(1f * U, 0.6f * U), Size(1.2f * U, tap.height - 1.2f * U))
        }
        // La gradilla: las dos barras de alambre y las patas.
        val barra = Path()
        listOf(pie - 22f * U, pie - 8f * U).forEach { y -> barra.addRoundRect(RoundRect(Rect(cx - ancho / 2, y, cx + ancho / 2, y + 2.4f * U), CornerRadius(1.2f * U))) }
        listOf(cx - ancho / 2, cx + ancho / 2 - 2.2f * U).forEach { x -> barra.addRect(Rect(x, pie - 23f * U, x + 2.2f * U, pie)) }
        translate(1f * U, 1.2f * U) { drawPath(barra, l.s(0.35f)) }
        drawPath(barra, l.c(P.CROMO))
        clipPath(barra) { drawRect(l.b(0.6f), Offset(cx - ancho / 2, pie - 23f * U), Size(ancho, 0.9f * U)); drawRect(l.b(0.6f), Offset(cx - ancho / 2, pie - 9f * U), Size(ancho, 0.9f * U)) }
    }

    /** El termo del Ideario (esmalte salmón con su franja oliva, el cuello de chapa y el tapón de corcho) y su taza de chapa, humeando. */
    private fun DrawScope.termo(s: SitioLibretaRefugio, a: AireRefugio) {
        val U = s.U; val u = density
        val x = s.tabla.right + 92f * U
        if (x - 14f * U > s.w) return
        val pie = s.mesa + 10f * U
        val an = 17f * U; val al = 50f * U
        val r = Rect(x - an / 2, pie - al, x + an / 2, pie)
        val l = s.luz(a, r.center)
        val hacia = s.hacia(a, r.center)
        drawOval(l.s(if (a.oscuro) 0.5f else 0.3f), Offset(r.left + (if (a.oscuro) -6f else 4f) * U, pie - 2.5f * U), Size(an + 6f * U, 5f * U))
        // El tapón y el cuello.
        val tapon = Rect(x - 4f * U, r.top - 9f * U, x + 4f * U, r.top - 3f * U)
        val cuello = Rect(x - 5.5f * U, r.top - 4f * U, x + 5.5f * U, r.top + 2f * U)
        cilindroRefugio(Path().apply { addRect(tapon) }, l.c(mezcla(P.OCRE, P.NARANJA, 0.25f)), l, hacia, 0.4f)
        cilindroRefugio(Path().apply { addRect(cuello) }, l.c(P.ACERO), l, hacia, 0.5f)
        // El cuerpo, con su franja oliva y el esmalte saltado.
        val cuerpo = Path().apply {
            moveTo(r.left, r.top + 4f * U)
            cubicTo(r.left, r.top, r.right, r.top, r.right, r.top + 4f * U)
            lineTo(r.right, r.bottom - 2f * U)
            quadraticTo(x, r.bottom + 1.5f * U, r.left, r.bottom - 2f * U)
            close()
        }
        cilindroRefugio(cuerpo, l.c(TERMO), l, hacia, 0.5f)
        clipPath(cuerpo) {
            drawRect(l.c(P.OLIVA), Offset(r.left, r.top + al * 0.55f), Size(an, al * 0.12f))
            drawRect(l.s(0.25f), Offset(if (hacia < 0f) r.left + an * 0.6f else r.left, r.top + al * 0.55f), Size(an * 0.4f, al * 0.12f))
        }
        saltadoRefugio(Offset(r.left + an * 0.62f, r.top + al * 0.3f), 1.6f * U, 8410, l.c(P.ACERO_OSC), l.b(0.4f))
        // La taza de chapa delante, a la izquierda, con el café y el vapor.
        val tc = Offset(x - 16f * U, pie + 4f * U)
        val lt = s.luz(a, tc)
        val ta = Rect(tc.x - 7f * U, tc.y - 11f * U, tc.x + 7f * U, tc.y)
        drawOval(lt.s(if (a.oscuro) 0.5f else 0.32f), Offset(ta.left + (if (a.oscuro) -4f else 2f) * U, tc.y - 2f * U), Size(17f * U, 4f * U))
        drawArc(lt.c(P.ACERO_OSC), -70f, 140f, false, Offset(ta.right - 3f * U, ta.top + 1.5f * U), Size(7f * U, 7f * U), style = Stroke(1.6f * U))
        val tz = Path().apply {
            moveTo(ta.left, ta.top); lineTo(ta.left + 0.8f * U, ta.bottom - 1.6f * U)
            quadraticTo(tc.x, ta.bottom + 1f * U, ta.right - 0.8f * U, ta.bottom - 1.6f * U)
            lineTo(ta.right, ta.top); close()
        }
        cilindroRefugio(tz, lt.c(mezcla(P.ACERO, P.VINILO, 0.25f)), lt, s.hacia(a, tc), 0.6f)
        drawOval(lt.c(mezcla(P.CROMO_OSC, P.TINTA, 0.2f)), Offset(ta.left, ta.top - 1.8f * U), Size(ta.width, 3.6f * U))
        drawOval(lt.c(Color(0xFF4A2E1C)), Offset(ta.left + 1f * U, ta.top - 1.1f * U), Size(ta.width - 2f * U, 2.4f * U))
        drawArc(lt.b(0.6f), 170f, 120f, false, Offset(ta.left, ta.top - 1.8f * U), Size(ta.width, 3.6f * U), style = Stroke(0.8f * u))
        val vapor = Path().apply {
            moveTo(tc.x - 2f * U, ta.top - 3f * U)
            cubicTo(tc.x - 6f * U, ta.top - 10f * U, tc.x + 3f * U, ta.top - 16f * U, tc.x - 1f * U, ta.top - 26f * U)
            moveTo(tc.x + 2.5f * U, ta.top - 4f * U)
            cubicTo(tc.x + 6f * U, ta.top - 11f * U, tc.x - 1f * U, ta.top - 17f * U, tc.x + 3f * U, ta.top - 23f * U)
        }
        drawPath(vapor, (if (a.oscuro) mezcla(P.FOSFORO_CLARO, P.AMBAR, 0.6f) else Color.White).copy(alpha = if (a.oscuro) 0.16f else 0.3f), style = Stroke(2.2f * U, cap = StrokeCap.Round))
    }

    /**
     * La lámpara de bala: la pantalla de esmalte coral en forma de bala con su aro de cromo en la boca, la rótula, el vástago de
     * cromo y el pie abombado; el cable que se va por detrás. De día apagada; de noche, la boca encendida.
     */
    private fun DrawScope.lampara(s: SitioLibretaRefugio, a: AireRefugio) {
        val U = s.U; val u = density
        val pie = s.lamparaPie
        if (pie.x - 20f * U > s.w) return
        val ro = s.rotula
        val lp = s.luz(a, pie)
        // El cable, por detrás, hacia la derecha.
        val cable = Path().apply { moveTo(pie.x + 8f * U, pie.y - 2f * U); cubicTo(pie.x + 26f * U, pie.y + 1f * U, pie.x + 30f * U, s.mesa + 2f * U, pie.x + 60f * U, s.mesa + 1f * U) }
        drawPath(cable, lp.c(P.TINTA), style = Stroke(1.6f * u, cap = StrokeCap.Round))
        // La sombra del pie en la formica.
        drawOval(lp.s(if (a.oscuro) 0.55f else 0.32f), Offset(pie.x - 13f * U + (if (a.oscuro) 2f else 5f) * U, pie.y - 3f * U), Size(30f * U, 6.5f * U))
        // El vástago (de cromo): del pie a la rótula.
        val lv = s.luz(a, Offset((pie.x + ro.x) / 2, (pie.y + ro.y) / 2))
        drawLine(lv.s(0.18f), pie + Offset(5f * U, -2f * U), ro + Offset(5f * U, 3f * U), 3f * U)
        drawLine(lv.c(P.CROMO_OSC), pie + Offset(0f, -5f * U), ro, 3.2f * U)
        drawLine(lv.c(P.CROMO), pie + Offset(-0.5f * U, -5f * U), ro + Offset(-0.5f * U, 0f), 1.6f * U)
        drawLine(lv.b(0.8f), pie + Offset(-1f * U, -5f * U), ro + Offset(-1f * U, 0f), 0.7f * u)
        // El pie abombado, de esmalte coral con su collar de cromo.
        val lb = s.luz(a, pie + Offset(0f, -4f * U))
        val domo = Path().apply {
            moveTo(pie.x - 13f * U, pie.y)
            cubicTo(pie.x - 12f * U, pie.y - 7f * U, pie.x + 12f * U, pie.y - 7f * U, pie.x + 13f * U, pie.y)
            quadraticTo(pie.x, pie.y + 2.5f * U, pie.x - 13f * U, pie.y)
            close()
        }
        cilindroRefugio(domo, lb.c(P.CORAL), lb, s.hacia(a, pie), 0.4f)
        drawRect(lb.c(P.CROMO_OSC), Offset(pie.x - 2.6f * U, pie.y - 9f * U), Size(5.2f * U, 4f * U))
        drawRect(lb.b(0.7f), Offset(pie.x - 2.6f * U, pie.y - 9f * U), Size(1.2f * U, 4f * U))
        // La pantalla de bala, de la rótula a la boca: un camino en el eje de la lámpara.
        val d = Offset(s.boca.x - ro.x, s.boca.y - ro.y)
        val largo = sqrt(d.x * d.x + d.y * d.y)
        val ex = Offset(d.x / largo, d.y / largo)
        val ey = Offset(-ex.y, ex.x)
        fun p(x: Float, y: Float) = Offset(ro.x + ex.x * x + ey.x * y, ro.y + ex.y * x + ey.y * y)
        val r0 = 5.5f * U; val r1 = 11.5f * U
        val atras = -4f * U
        val bala = Path().apply {
            val a0 = p(atras + r0, -r0); moveTo(a0.x, a0.y)
            val c1 = p(atras - r0 * 0.4f, -r0); val c2 = p(atras - r0 * 0.4f, r0); val a1 = p(atras + r0, r0)
            cubicTo(c1.x, c1.y, c2.x, c2.y, a1.x, a1.y)
            val b1 = p(largo * 0.55f, r1 * 0.98f); val b2 = p(largo, r1)
            quadraticTo(b1.x, b1.y, b2.x, b2.y)
            val b3 = p(largo, -r1); lineTo(b3.x, b3.y)
            val b4 = p(largo * 0.55f, -r1 * 0.98f)
            quadraticTo(b4.x, b4.y, a0.x, a0.y)
            close()
        }
        val ls = s.luz(a, p(largo * 0.5f, 0f))
        // La sombra de la pantalla en el muro (de día, a la derecha y abajo).
        if (!a.oscuro) translate(9f * U, 7f * U) { drawPath(bala, ls.s(0.16f)) }
        // El volumen: degradado de través (de lo que mira arriba, claro, a lo de abajo, hondo).
        val arribaLado = if (ey.y < 0f) 1f else -1f
        val claro = ls.c(mezcla(P.CORAL, P.LUZ_TECHO, 0.3f))
        val medio = ls.c(P.CORAL)
        val hondo = mezcla(ls.c(P.CORAL), if (a.oscuro) a.hondo else ls.s(1f).copy(alpha = 1f), if (a.oscuro) 0.5f else 0.35f)
        val sup = p(largo * 0.5f, -r1 * arribaLado); val inf = p(largo * 0.5f, r1 * arribaLado)
        drawPath(bala, Brush.linearGradient(listOf(claro, medio, medio, hondo), sup, inf))
        // Las aletas de remate (las rayas de la época) y el brillo largo.
        val rayas = Path()
        listOf(0.28f, 0.36f).forEach { f ->
            val q0 = p(largo * f, -r1 * 0.78f); val q1 = p(largo * f + 1.4f * U, -r1 * 0.78f); val q2 = p(largo * f + 1.4f * U, r1 * 0.78f); val q3 = p(largo * f, r1 * 0.78f)
            rayas.moveTo(q0.x, q0.y); rayas.lineTo(q1.x, q1.y); rayas.lineTo(q2.x, q2.y); rayas.lineTo(q3.x, q3.y); rayas.close()
        }
        drawPath(rayas, ls.c(P.CROMO))
        val br0 = p(largo * 0.15f, -r0 * 0.6f * arribaLado); val br1 = p(largo * 0.92f, -r1 * 0.62f * arribaLado)
        drawLine(ls.b(0.55f), br0, br1, 1.4f * u, StrokeCap.Round)
        // La boca: el aro de cromo y, dentro, el esmalte blanco y la bombilla (de noche encendida).
        val ang = Math.toDegrees(atan2(ex.y, ex.x).toDouble()).toFloat()
        val bocaC = p(largo, 0f)
        rotate(ang, bocaC) {
            val ry = r1; val rx = r1 * 0.36f
            if (a.oscuro) {
                drawOval(mezcla(P.AMBAR, P.LUZ_TECHO, 0.35f), Offset(bocaC.x - rx, bocaC.y - ry), Size(2 * rx, 2 * ry))
                drawOval(mezcla(P.LUZ_TECHO, Color.White, 0.5f), Offset(bocaC.x - rx * 0.55f, bocaC.y - ry * 0.55f), Size(rx * 1.1f, ry * 1.1f))
            } else {
                drawOval(ls.c(mezcla(P.VINILO, P.CROMO, 0.3f)), Offset(bocaC.x - rx, bocaC.y - ry), Size(2 * rx, 2 * ry))
                drawOval(ls.c(mezcla(P.LUZ_TECHO, P.VINILO, 0.4f)), Offset(bocaC.x - rx * 0.5f, bocaC.y - ry * 0.45f), Size(rx * 1.0f, ry * 0.9f))
            }
            drawOval(ls.c(P.CROMO), Offset(bocaC.x - rx, bocaC.y - ry), Size(2 * rx, 2 * ry), style = Stroke(1.8f * U))
            drawArc(ls.b(0.7f), 180f, 90f, false, Offset(bocaC.x - rx, bocaC.y - ry), Size(2 * rx, 2 * ry), style = Stroke(0.8f * u))
        }
        if (a.oscuro) {
            mancha(s.bombilla, 26f * U, P.AMBAR.copy(alpha = 0.4f))
            mancha(s.bombilla, 10f * U, mezcla(P.AMBAR, Color.White, 0.5f).copy(alpha = 0.6f))
        }
        // La rótula de cromo con su tuerca de mariposa.
        drawCircle(ls.s(0.35f), 4.4f * U, ro + Offset(1f * U, 1.4f * U))
        drawCircle(ls.c(P.CROMO_OSC), 4.4f * U, ro)
        drawCircle(ls.c(P.CROMO), 3.4f * U, ro)
        drawCircle(ls.b(0.8f), 1.4f * U, ro - Offset(1.2f * U, 1.2f * U))
        drawLine(ls.c(P.CROMO_OSC), ro + Offset(3f * U, -3f * U), ro + Offset(7f * U, -6f * U), 2f * U, StrokeCap.Round)
    }

    // ---------------------------------------------------------------- delante de la carpeta (en cada dibujo)

    /** El lápiz de la carpeta, tumbado en la formica delante de ella, con su goma y su punta; y su sombra. */
    fun DrawScope.delante(s: SitioLibretaRefugio, a: AireRefugio) {
        val U = s.U; val u = density
        val p0 = Offset(s.tabla.right - 34f * U, s.canto - 3.5f * U)
        val p1 = Offset(s.tabla.right + 18f * U, s.canto - 8.5f * U)
        val l = s.luz(a, Offset((p0.x + p1.x) / 2, (p0.y + p1.y) / 2))
        val so = if (a.oscuro) Offset(-1.5f * U, 2.4f * U) else Offset(2f * U, 2.4f * U)
        drawLine(l.s(if (a.oscuro) 0.5f else 0.3f), p0 + so, p1 + so, 3.6f * U, StrokeCap.Round)
        val dx = p1.x - p0.x; val dy = p1.y - p0.y
        fun en(f: Float) = Offset(p0.x + dx * f, p0.y + dy * f)
        drawLine(l.c(mezcla(P.MANTEQUILLA, P.OCRE, 0.45f)), en(0.1f), en(0.86f), 3.4f * U)
        drawLine(l.b(0.55f), en(0.1f) + Offset(0f, -1f * U), en(0.86f) + Offset(0f, -1f * U), 0.8f * u)
        drawLine(l.s(0.2f), en(0.1f) + Offset(0f, 1.1f * U), en(0.86f) + Offset(0f, 1.1f * U), 0.8f * u)
        drawLine(l.c(P.ACERO), en(0.86f), en(0.92f), 3.6f * U)
        drawLine(l.c(P.CORAL), en(0.92f), en(1f), 3.4f * U, StrokeCap.Round)
        drawLine(l.c(mezcla(P.VINILO, P.OCRE, 0.2f)), en(0.03f), en(0.1f), 2.4f * U)
        drawLine(l.c(P.TINTA), en(0f), en(0.035f), 1f * U, StrokeCap.Round)
    }
}
