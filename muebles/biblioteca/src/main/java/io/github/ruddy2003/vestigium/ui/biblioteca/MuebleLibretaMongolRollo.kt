package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import io.github.ruddy2003.vestigium.ui.LetraExtra
import io.github.ruddy2003.vestigium.ui.biblioteca.TintaLibretaMongol as T
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.LUZ_MUEBLE
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas
import kotlin.math.PI
import kotlin.math.sin

/**
 * El rollo de órdenes y lo que hay en la mesa: la funda de fieltro de añil abierta, el atado de tablillas de abedul en blanco,
 * la lámpara de sebo en su trípode, la tira desenrollada (en el tablero, colgando por delante de la mesa y tendida en el suelo
 * hasta su rizo, con sus columnas de trazos sin forma de letra, el rótulo pegado con el nombre y la cuenta y el sello liso), el
 * rollo con la espiral de sus vueltas y sus perillas pintadas, y el tarro de tinta con el pincel.
 */
internal object RolloLibretaMongol {
    private val LETRA = LetraExtra.filosofo

    // ---------------------------------------------------------------- la funda

    /** La funda de fieltro de añil abierta en el tablero, con su grueso, su orla de bermellón cosida y sus dos cintas. */
    fun DrawScope.funda(s: SitioLibretaMongol, l: LuzLibretaMongol) {
        val U = s.U
        val y = s.mesaArriba
        val d0 = 5f; val d1 = 37f
        val a = s.atras(Offset(s.fundaIzq, y), d0); val b = s.atras(Offset(s.fundaDer, y), d0)
        val c = s.atras(Offset(s.fundaDer, y), d1); val d = s.atras(Offset(s.fundaIzq, y), d1)
        val forma = poligonoMongol(d.x, d.y, c.x, c.y, b.x, b.y, a.x, a.y)
        val g = 1.8f * U
        val hacia = if (l.oscuro) -1f else 1f
        drawPath(corridoMongol(forma, 2f * U * hacia, 1.6f * U), l.sombra(0.24f))
        // El grueso del fieltro: el canto de delante y el de la izquierda.
        drawPath(poligonoMongol(a.x, a.y, b.x, b.y, b.x, b.y + g, a.x, a.y + g), l.aLoAncho(a.x, b.x, a.y + g, T.FUNDA_OSC))
        drawPath(poligonoMongol(d.x, d.y, a.x, a.y, a.x, a.y + g, d.x, d.y + g), l.t(T.FUNDA_OSC, a))
        drawPath(forma, l.aLoAncho(d.x, b.x, (a.y + d.y) / 2, T.FUNDA))
        clipPath(forma) {
            if (!l.oscuro) drawRect(Brush.horizontalGradient(listOf(l.alumbrado(T.FUNDA, d).copy(alpha = 0.45f), Color.Transparent), d.x, d.x + 90f * U),
                Offset(d.x, d.y), Size(b.x - d.x, a.y - d.y))
            else drawRect(l.charco(T.FUNDA, 190f * U), Offset(d.x, d.y), Size(b.x - d.x, a.y - d.y))
            pinceladas(Rect(d.x, d.y, b.x, a.y), l.t(T.FUNDA_LUZ, a), 921, 12, U, 0.14f)
        }
        // La orla de bermellón cosida, con su pespunte crema.
        val m = 3.4f
        val oa = s.atras(Offset(s.fundaIzq + m * U, y), d0 + m); val ob = s.atras(Offset(s.fundaDer - m * U, y), d0 + m)
        val oc = s.atras(Offset(s.fundaDer - m * U, y), d1 - m); val od = s.atras(Offset(s.fundaIzq + m * U, y), d1 - m)
        val orla = poligonoMongol(od.x, od.y, oc.x, oc.y, ob.x, ob.y, oa.x, oa.y)
        drawPath(orla, l.aLoAncho(oa.x, ob.x, oa.y, T.BERMELLON), style = Stroke(3.2f * U))
        drawPath(orla, l.t(T.PESPUNTE, oa).copy(alpha = 0.8f), style = Stroke(0.6f * U, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f * U, 1.6f * U))))
        drawLine(l.helado(0.4f, d), d, a, 0.8f * U)
        cintas(s, l, d0)
    }

    /** Las dos cintas de la funda: una tendida en el tablero y otra que cuelga por el canto de la mesa, con su nudo. */
    private fun DrawScope.cintas(s: SitioLibretaMongol, l: LuzLibretaMongol, d0: Float) {
        val U = s.U
        val y = s.mesaArriba
        val c0 = s.atras(Offset(s.fundaIzq, y), 16f)
        val tendida = Path().apply { moveTo(c0.x + 2f * U, c0.y); cubicTo(c0.x - 6f * U, c0.y + 1.5f * U, c0.x - 10f * U, c0.y - 3f * U, c0.x - 17f * U, c0.y - 1.5f * U) }
        val c1 = s.atras(Offset(s.fundaIzq + 5f * U, y), d0)
        val colgada = Path().apply {
            moveTo(c1.x, c1.y - 0.5f * U); lineTo(c1.x - 1.4f * U, y - 0.2f * U)
            cubicTo(c1.x - 3.2f * U, y + 8f * U, c1.x + 1f * U, y + 13f * U, c1.x - 1f * U, y + 20f * U)
        }
        val sx = if (l.oscuro) -1.6f * U else 1.8f * U
        listOf(tendida, colgada).forEachIndexed { i, p ->
            drawPath(corridoMongol(p, sx, if (i == 0) 1f * U else 1.6f * U), l.sombra(0.22f), style = Stroke(2.2f * U, cap = StrokeCap.Round))
            drawPath(p, l.t(T.BERMELLON, if (i == 0) c0 else c1), style = Stroke(2.1f * U, cap = StrokeCap.Round))
            drawPath(p, (if (l.oscuro) l.helado(0.4f, c1) else l.helado(0.45f, c1)), style = Stroke(0.6f * U, cap = StrokeCap.Round))
        }
        // El nudo del cabo que cuelga y sus dos puntas deshilachadas.
        val n = Offset(c1.x - 1f * U, y + 20f * U)
        drawOval(l.t(T.BERMELLON_OSC, n), Offset(n.x - 1.9f * U, n.y - 1.6f * U), Size(3.8f * U, 3.4f * U))
        drawLine(l.t(T.BERMELLON, n), n, n + Offset(-1.4f * U, 4f * U), 1.1f * U, StrokeCap.Round)
        drawLine(l.t(T.BERMELLON, n), n, n + Offset(1.2f * U, 3.4f * U), 1.1f * U, StrokeCap.Round)
    }

    // ---------------------------------------------------------------- el atado de tablillas

    /** El atado de tablillas de abedul en blanco, detrás, con su tira de cuero crudo: cinco tablillas un poco desparejas. */
    fun DrawScope.atado(s: SitioLibretaMongol, l: LuzLibretaMongol) {
        val U = s.U
        val p = s.atado
        val largo = 30f * U; val hondo = 10f; val gr = 1.5f * U
        val hacia = if (l.oscuro) -1f else 1f
        val base = poligonoMongol(p.x - largo / 2, p.y, p.x + largo / 2, p.y, s.atras(Offset(p.x + largo / 2, p.y), hondo).x, p.y - 0.5f * hondo * U,
            s.atras(Offset(p.x - largo / 2, p.y), hondo).x, p.y - 0.5f * hondo * U)
        drawPath(corridoMongol(base, 4f * U * hacia, 1.2f * U), l.sombra(0.2f))
        drawPath(corridoMongol(base, 2f * U * hacia, 0.6f * U), l.sombra(0.16f))
        for (i in 0 until 5) {
            val jx = (azar(931, i) - 0.5f) * 2.4f * U
            val fl = Offset(p.x - largo / 2 + jx, p.y - i * gr); val fr = Offset(fl.x + largo, fl.y)
            val bl = s.atras(fl, hondo); val br = s.atras(fr, hondo)
            drawRect(l.aLoAncho(fl.x, fr.x, fl.y, T.ABEDUL_OSC), Offset(fl.x, fl.y), Size(largo, gr))
            drawPath(poligonoMongol(bl.x, bl.y, fl.x, fl.y, fl.x, fl.y + gr, bl.x, bl.y + gr), l.t(T.ABEDUL_OSC, fl, cuerpo = 0.3f))
            drawPath(poligonoMongol(bl.x, bl.y, br.x, br.y, fr.x, fr.y, fl.x, fl.y), l.aLoAncho(bl.x, fr.x, fl.y, T.ABEDUL))
            drawLine(l.helado(0.4f, bl), bl, br, 0.5f * U)
            if (i == 4) for (k in 0 until 7) {
                val q = Offset(bl.x + (fr.x - bl.x) * (0.08f + 0.13f * k), bl.y + (fl.y - bl.y) * (0.2f + 0.6f * azar(932, k)))
                drawLine(l.t(T.LENTICELA, q).copy(alpha = 0.6f), q, q + Offset((2f + 3f * azar(933, k)) * U, 0f), 0.6f * U)
            }
        }
        // La tira de cuero crudo que las ata, por delante y por encima.
        val t0 = Offset(p.x + 3f * U, p.y + 0.4f * U); val top = p.y - 4 * gr
        drawRect(l.t(T.CRUDO, t0, cuerpo = 0.2f), Offset(t0.x - 1.3f * U, top), Size(2.6f * U, t0.y - top))
        val ta = s.atras(Offset(t0.x - 1.3f * U, top), hondo); val tb = s.atras(Offset(t0.x + 1.3f * U, top), hondo)
        drawPath(poligonoMongol(ta.x, ta.y, tb.x, tb.y, t0.x + 1.3f * U, top, t0.x - 1.3f * U, top), l.t(T.CRUDO, ta))
        drawLine(l.helado(0.4f, t0), Offset(t0.x - 1.3f * U, top), Offset(t0.x - 1.3f * U, t0.y), 0.5f * U)
    }

    // ---------------------------------------------------------------- la lámpara

    /**
     * La lámpara de sebo en su trípode de hierro (la del Ideario), en la mesa a la derecha: tres patas finas con el pie vuelto,
     * el aro, la taza de hierro con el sebo y la mecha. De noche arde: la llama es lo más claro del cuadro y la taza tapa su luz
     * hacia abajo (una sombra blanda bajo el trípode).
     */
    fun DrawScope.lampara(s: SitioLibretaMongol, l: LuzLibretaMongol) {
        val U = s.U
        val b = s.lampara
        val aro = Offset(b.x, b.y - 30f * U)
        val pies = listOf(Offset(b.x + 2f * U, b.y - 4f * U), Offset(b.x - 10f * U, b.y + 2f * U), Offset(b.x + 9.5f * U, b.y + 3f * U))
        if (l.oscuro) {
            drawOval(l.sombra(0.3f), Offset(b.x - 13f * U, b.y - 4f * U), Size(26f * U, 9f * U))
            drawOval(l.sombra(0.25f), Offset(b.x - 8f * U, b.y - 2.5f * U), Size(16f * U, 5f * U))
        } else pies.forEach { f -> drawLine(l.sombra(0.2f), f, f + Offset(13f * U, 2.5f * U), 1.6f * U, StrokeCap.Round) }
        pies.forEachIndexed { i, f ->
            val arriba = aro + Offset((f.x - b.x) * 0.25f, 0f)
            val hierro = if (i == 0) l.t(T.HIERRO, f, cuerpo = 0.5f) else l.t(T.HIERRO, f)
            val pata = Path().apply {
                moveTo(arriba.x, arriba.y)
                quadraticTo((arriba.x + f.x) / 2 + (f.x - b.x) * 0.1f, (arriba.y + f.y) / 2, f.x, f.y - 2f * U)
                quadraticTo(f.x + (f.x - b.x) * 0.12f, f.y, f.x + (f.x - b.x) * 0.3f, f.y)
            }
            drawPath(pata, hierro, style = Stroke((if (i == 0) 1.6f else 2.2f) * U, cap = StrokeCap.Round))
            if (i != 0) drawPath(pata, if (l.oscuro) l.filo(0.4f, arriba) else l.helado(0.55f, f), style = Stroke(0.6f * U))
        }
        // El aro y la taza de hierro, con su borde que brilla; el sebo dentro y la mecha.
        drawOval(l.t(T.HIERRO, aro), Offset(aro.x - 7.5f * U, aro.y - 1.8f * U), Size(15f * U, 4.4f * U), style = Stroke(1.9f * U))
        val boca = Rect(aro.x - 10f * U, aro.y - 6.4f * U, aro.x + 10f * U, aro.y - 1.4f * U)
        val taza = Path().apply {
            moveTo(boca.left, boca.center.y)
            cubicTo(boca.left + 0.6f * U, aro.y + 4.6f * U, boca.right - 0.6f * U, aro.y + 4.6f * U, boca.right, boca.center.y)
            close()
        }
        drawPath(taza, l.aLoAncho(boca.left, boca.right, aro.y, T.HIERRO, cuerpo = 0.3f))
        drawPath(taza, Brush.horizontalGradient(listOf(if (l.oscuro) l.helado(0.4f, boca.centerLeft) else LUZ_MUEBLE.copy(alpha = 0.4f), Color.Transparent,
            if (l.oscuro) l.filo(0.3f, boca.centerRight) else Color.Transparent), boca.left, boca.right))
        drawPath(taza, if (l.oscuro) l.filo(0.25f, aro) else l.helado(0.25f, boca.centerLeft), style = Stroke(0.6f * U))
        // Una gota de sebo que escurrió por el borde y cuajó.
        drawLine(l.t(T.SEBO, boca.centerRight, propio = 0.3f), Offset(boca.right - 3f * U, boca.center.y + 0.5f * U), Offset(boca.right - 3.4f * U, boca.center.y + 3.4f * U), 1.2f * U, StrokeCap.Round)
        drawOval(l.t(T.HIERRO_LUZ, boca.center, propio = if (l.oscuro) 0.5f else 0f), boca.topLeft, boca.size)
        val sebo = boca.deflate(1.2f * U)
        drawOval(if (l.oscuro) mezcla(T.SEBO, T.LLAMA, 0.3f) else l.t(T.SEBO, boca.center), sebo.topLeft, sebo.size)
        val mecha = Offset(aro.x - 1.5f * U, boca.center.y)
        drawLine(l.t(T.CRIN, mecha, propio = 0.4f), mecha, mecha + Offset(-0.8f * U, -2.6f * U), 1f * U, StrokeCap.Round)
        if (l.oscuro) llama(s, mecha + Offset(-0.8f * U, -2.6f * U))
        else drawLine(l.helado(0.6f, boca.topLeft), Offset(boca.left + 2f * U, boca.top + 0.8f * U), Offset(boca.center.x, boca.top + 0.2f * U), 0.7f * U, StrokeCap.Round)
    }

    /** La llama del sebo, de pie sobre la mecha [p]: su aura chica, la lengua anaranjada y el corazón casi blanco. */
    private fun DrawScope.llama(s: SitioLibretaMongol, p: Offset) {
        val U = s.U
        val c = Offset(p.x, p.y - 5f * U)
        drawCircle(Brush.radialGradient(listOf(T.LLAMA.copy(alpha = 0.34f), T.LLAMA.copy(alpha = 0.1f), Color.Transparent), c, 13f * U), 13f * U, c)
        val lengua = Path().apply {
            moveTo(p.x, p.y + 0.6f * U)
            cubicTo(p.x - 3.4f * U, p.y - 1f * U, p.x - 1.6f * U, p.y - 6f * U, p.x + 0.3f * U, p.y - 11f * U)
            cubicTo(p.x + 1.6f * U, p.y - 6f * U, p.x + 3.2f * U, p.y - 1f * U, p.x, p.y + 0.6f * U)
        }
        drawPath(lengua, Color(0xFFFF9A36))
        val corazon = Path().apply {
            moveTo(p.x, p.y)
            cubicTo(p.x - 1.8f * U, p.y - 1f * U, p.x - 0.8f * U, p.y - 4.4f * U, p.x + 0.2f * U, p.y - 7f * U)
            cubicTo(p.x + 1f * U, p.y - 4.4f * U, p.x + 1.8f * U, p.y - 1f * U, p.x, p.y)
        }
        drawPath(corazon, Color(0xFFFFF3D6))
    }

    // ---------------------------------------------------------------- el tarro de tinta

    /** El tarro de tinta de barro vidriado pardo, con el pie sin vidriar, la boca negra de tinta y el pincel apoyado. */
    fun DrawScope.tarro(s: SitioLibretaMongol, l: LuzLibretaMongol) {
        val U = s.U
        val p = s.tarro
        val hacia = if (l.oscuro) -1f else 1f
        drawOval(l.sombra(0.2f), Offset(p.x - 9f * U + 7f * U * hacia, p.y - 3f * U), Size(20f * U, 5.4f * U))
        drawOval(l.sombra(0.32f), Offset(p.x - 7.5f * U, p.y - 1.8f * U), Size(15f * U, 3.6f * U))
        // El pincel, detrás del borde de la boca: el mango de caña con sus nudos, inclinado hacia arriba a la izquierda.
        val m0 = Offset(p.x + 0.5f * U, p.y - 13f * U); val m1 = Offset(p.x - 11f * U, p.y - 33f * U)
        drawLine(l.t(T.CRUDO, m1, cuerpo = 0.2f), m0, m1, 1.9f * U, StrokeCap.Round)
        drawLine(l.helado(0.5f, m1), m0 + Offset(-0.6f * U, 0f), m1 + Offset(-0.6f * U, 0f), 0.5f * U)
        listOf(0.35f, 0.7f).forEach { f -> val q = m0 + (m1 - m0) * f; drawLine(l.t(T.ALERCE, q), q + Offset(-1f * U, -0.4f * U), q + Offset(1f * U, 0.4f * U), 0.9f * U) }
        // El cuerpo: barro vidriado pardo que escurre sobre el pie claro.
        val cuerpo = Path().apply {
            moveTo(p.x - 5.5f * U, p.y)
            cubicTo(p.x - 9.5f * U, p.y - 2f * U, p.x - 9.5f * U, p.y - 9f * U, p.x - 5f * U, p.y - 11.5f * U)
            lineTo(p.x - 3.8f * U, p.y - 13.5f * U); lineTo(p.x + 3.8f * U, p.y - 13.5f * U); lineTo(p.x + 5f * U, p.y - 11.5f * U)
            cubicTo(p.x + 9.5f * U, p.y - 9f * U, p.x + 9.5f * U, p.y - 2f * U, p.x + 5.5f * U, p.y)
            close()
        }
        val barro = mezcla(T.CRUDO, T.ALERCE, 0.35f)
        drawPath(cuerpo, l.t(barro, p))
        clipPath(cuerpo) {
            val vidriado = Path().apply {
                moveTo(p.x - 10f * U, p.y - 15f * U); lineTo(p.x + 10f * U, p.y - 15f * U); lineTo(p.x + 10f * U, p.y - 3.5f * U)
                for (k in 0..6) { val x = p.x + 10f * U - k * 3.3f * U; lineTo(x, p.y - (2.2f + 1.8f * azar(961, k)) * U) }
                close()
            }
            val luzLado = if (l.oscuro) l.filo(0.5f, p + Offset(9f * U, -8f * U)) else LUZ_MUEBLE.copy(alpha = 0.4f)
            drawPath(vidriado, Brush.horizontalGradient(listOf(l.t(T.VIDRIADO, p), l.t(T.VIDRIADO, p, cuerpo = 0.9f)).let { if (l.oscuro) it.reversed() else it },
                p.x - 9f * U, p.x + 9f * U))
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, l.sombra(0.3f)), p.y - 8f * U, p.y), Offset(p.x - 10f * U, p.y - 8f * U), Size(20f * U, 8f * U))
            // El brillo del vidriado: arriba a la izquierda de día; a la derecha, de la llama, de noche.
            val bx = if (l.oscuro) p.x + 5f * U else p.x - 6f * U
            drawOval(if (l.oscuro) luzLado else l.alumbrado(T.VIDRIADO_LUZ, p).copy(alpha = 0.75f), Offset(bx, p.y - 10f * U), Size(1.8f * U, 5f * U))
            drawCircle(if (l.oscuro) T.LLAMA.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.6f), 0.7f * U, Offset(bx + 0.9f * U, p.y - 9.6f * U))
        }
        if (l.oscuro) drawPath(cuerpo, l.helado(0.5f, p - Offset(8f * U, 6f * U)), style = Stroke(0.6f * U))
        // La boca: el labio y la tinta negra dentro.
        val boca = Rect(p.x - 4.2f * U, p.y - 15f * U, p.x + 4.2f * U, p.y - 12.2f * U)
        drawOval(l.t(T.VIDRIADO_LUZ, boca.center), boca.topLeft, boca.size)
        drawOval(l.t(T.TINTA, boca.center, propio = 0.6f), boca.deflate(0.9f * U).topLeft, boca.deflate(0.9f * U).size)
        drawLine(l.t(T.CRUDO, m0), m0, m0 + (m1 - m0) * 0.06f, 1.9f * U, StrokeCap.Round)
    }

    // ---------------------------------------------------------------- la tira

    /**
     * La tira desenrollada. Con [a] = 0 (el rollo cerrado, en la imagen guardada), entera: en el tablero, doblada por el canto,
     * colgando por delante de la mesa con el rótulo y el sello, y tendida en el suelo hasta su rizo. Con [a] > 0 (al abrirse, en
     * cada cuadro), solo lo de debajo del rótulo: la tira se suelta y su rizo avanza por el suelo hasta salir por el borde.
     */
    fun DrawScope.tira(e: EstadoLibreta, s: SitioLibretaMongol, l: LuzLibretaMongol, medidor: TextMeasurer, a: Float) {
        val U = s.U
        val largoSuelo = 3f + a * ((s.h - s.sueloTira) / U * 2f + 30f)
        if (a <= 0f) {
            enMesa(s, l)
            colgada(s, l, s.mesaArriba - 1.2f * U)
            sello(s, l)
            rotulo(e, s, l, medidor)
        } else colgada(s, l, s.rotulo.bottom + 0.6f * U)
        enSuelo(s, l, largoSuelo, a)
    }

    /** El borde de la tira colgada a la altura [y]: se comba un poco hacia fuera a media caída. */
    private fun borde(s: SitioLibretaMongol, y: Float, der: Boolean): Float {
        val f = ((y - s.mesaArriba) / (s.sueloTira - s.mesaArriba)).coerceIn(0f, 1f)
        val b = sin(PI.toFloat() * f) * 1.4f * s.U
        return if (der) s.tiraDer + b else s.tiraIzq - b * 0.5f
    }

    private fun cara(s: SitioLibretaMongol, y0: Float, y1: Float): Path = Path().apply {
        val n = ((y1 - y0) / (5f * s.U)).toInt().coerceIn(1, 16)
        moveTo(borde(s, y0, false), y0)
        for (i in 0..n) { val y = y0 + (y1 - y0) * i / n; lineTo(borde(s, y, true), y) }
        for (i in n downTo 0) { val y = y0 + (y1 - y0) * i / n; lineTo(borde(s, y, false), y) }
        close()
    }

    /** El trozo del tablero: de debajo del rollo al canto de delante, con su luz y sus columnas. */
    private fun DrawScope.enMesa(s: SitioLibretaMongol, l: LuzLibretaMongol) {
        val U = s.U
        val fl = Offset(s.tiraIzq, s.mesaArriba - 0.6f * U); val fr = Offset(s.tiraDer, fl.y)
        val bl = s.atras(fl, 27f); val br = s.atras(fr, 27f)
        val forma = poligonoMongol(bl.x, bl.y, br.x, br.y, fr.x, fr.y, fl.x, fl.y)
        drawPath(corridoMongol(forma, (if (l.oscuro) -1.4f else 1.4f) * U, 0.8f * U), l.sombra(0.18f))
        drawPath(forma, l.aLoAncho(bl.x, fr.x, fl.y - 6f * U, T.PAPEL))
        clipPath(forma) {
            if (!l.oscuro) drawRect(Brush.horizontalGradient(listOf(l.alumbrado(T.PAPEL, bl).copy(alpha = 0.6f), Color.Transparent), bl.x, s.cx + 40f * U),
                Offset(bl.x, bl.y), Size(fr.x - bl.x, fl.y - bl.y))
            else drawRect(l.charco(T.PAPEL, 200f * U), Offset(bl.x, bl.y), Size(fr.x - bl.x, fl.y - bl.y))
            escrito(s, l, -27f, 0f)
        }
        drawLine(l.helado(0.55f, bl), bl, fl, 0.7f * U)
    }

    /**
     * La tira que cuelga por delante de la mesa, de [y0] al suelo: su sombra en el faldón (de día a la derecha, de noche a la
     * izquierda), el papel combado con sus ondas de luz, el doblez del canto (si empieza arriba) y sus columnas.
     */
    private fun DrawScope.colgada(s: SitioLibretaMongol, l: LuzLibretaMongol, y0: Float) {
        val U = s.U
        val y1 = s.sueloTira
        val forma = cara(s, y0, y1)
        drawPath(corridoMongol(forma, (if (l.oscuro) -2.6f else 2.8f) * U, 1.6f * U), l.sombra(0.26f))
        drawPath(corridoMongol(forma, (if (l.oscuro) -1.3f else 1.4f) * U, 0.8f * U), l.sombra(0.16f))
        val ym = (s.mesaArriba + y1) / 2
        drawPath(forma, l.aLoAncho(s.tiraIzq, s.tiraDer, ym, T.PAPEL, cuerpo = 0.12f))
        clipPath(forma) {
            val x0 = s.tiraIzq - 2f * U; val ancho = s.tiraDer - s.tiraIzq + 4f * U
            if (l.oscuro) drawRect(l.charco(T.PAPEL, 190f * U), Offset(x0, y0), Size(ancho, y1 - y0))
            // Las ondas del papel que cae: dos valles en sombra y dos lomos en luz, a lo alto.
            listOf(0.14f to true, 0.33f to false, 0.56f to true, 0.78f to false).forEach { (f, luz) ->
                val xc = s.tiraIzq + (s.tiraDer - s.tiraIzq) * f
                val c = if (luz) (if (l.oscuro) l.filo(0.22f, Offset(xc, ym)) else LUZ_MUEBLE.copy(alpha = 0.22f)) else l.sombra(0.09f)
                drawRect(Brush.horizontalGradient(listOf(Color.Transparent, c, Color.Transparent), xc - 12f * U, xc + 12f * U), Offset(xc - 12f * U, y0), Size(24f * U, y1 - y0))
            }
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, l.sombra(0.16f)), s.mesaArriba + 20f * U, y1), Offset(x0, maxOf(y0, s.mesaArriba + 20f * U)),
                Size(ancho, y1 - maxOf(y0, s.mesaArriba + 20f * U)))
            escrito(s, l, (y0 - s.mesaArriba) / U, (y1 - s.mesaArriba) / U)
        }
        if (y0 < s.mesaArriba) {
            // El doblez por el canto de la mesa: el papel se curva, con su lomo en luz.
            val top = s.mesaArriba - 1.2f * U
            val fold = Rect(s.tiraIzq, top, s.tiraDer, s.mesaArriba + 2.8f * U)
            val luz = if (l.oscuro) l.helado(0.4f, fold.centerLeft) else LUZ_MUEBLE.copy(alpha = 0.55f)
            drawRect(Brush.verticalGradient(listOf(luz, Color.Transparent), fold.top, fold.bottom), fold.topLeft, fold.size)
            if (l.oscuro) drawRect(Brush.horizontalGradient(listOf(Color.Transparent, l.filo(0.4f, fold.centerRight)), s.cx, fold.right), fold.topLeft, fold.size)
        }
        drawLine(l.helado(0.5f, Offset(s.tiraIzq, ym)), Offset(borde(s, y0, false), y0), Offset(borde(s, y1, false), y1), 0.6f * U)
        if (l.oscuro) drawLine(l.filo(0.45f, Offset(s.tiraDer, ym)), Offset(borde(s, y0, true), y0), Offset(borde(s, y1 - 6f * U, true), y1 - 6f * U), 0.7f * U)
    }

    /** La tira tendida en el suelo hacia quien mira, de [largo] dp, con su rizo al final (se le ve el revés del papel). */
    private fun DrawScope.enSuelo(s: SitioLibretaMongol, l: LuzLibretaMongol, largo: Float, a: Float) {
        val U = s.U
        val y0 = s.sueloTira
        val dx = 0.42f * largo * U; val dy = 0.5f * largo * U
        val forma = poligonoMongol(s.tiraIzq, y0, s.tiraDer, y0, s.tiraDer + dx, y0 + dy, s.tiraIzq + dx, y0 + dy)
        val hacia = if (l.oscuro) -1f else 1f
        drawPath(corridoMongol(forma, 2.6f * U * hacia, 0.6f * U), l.sombra(0.22f))
        drawPath(forma, l.aLoAncho(s.tiraIzq, s.tiraDer + dx, y0, T.PAPEL))
        clipPath(forma) {
            if (l.oscuro) drawRect(l.charco(T.PAPEL, 230f * U), Offset(s.tiraIzq, y0), Size(s.tiraDer - s.tiraIzq + dx, dy))
            escrito(s, l, (y0 - s.mesaArriba) / U, (y0 - s.mesaArriba) / U + largo)
        }
        // Donde la tira dobla al suelo: el lado de adentro del doblez, en sombra, y su lomo en luz.
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, l.sombra(0.22f)), y0 - 3f * U, y0), Offset(s.tiraIzq, y0 - 3f * U), Size(s.tiraDer - s.tiraIzq, 3f * U))
        drawLine(if (l.oscuro) l.filo(0.3f, Offset(s.tiraDer, y0)) else LUZ_MUEBLE.copy(alpha = 0.4f), Offset(s.tiraIzq, y0 + 0.4f * U), Offset(s.tiraDer, y0 + 0.4f * U), 0.6f * U)
        rizo(s, l, Offset(s.tiraIzq + dx, y0 + dy), Offset(s.tiraDer + dx, y0 + dy), (4.6f - 1.6f * a) * U)
    }

    /** El rizo del final de la tira, de [i] a [d] (donde toca el suelo), de radio [r]: el revés del papel, enrollado hacia arriba. */
    private fun DrawScope.rizo(s: SitioLibretaMongol, l: LuzLibretaMongol, i: Offset, d: Offset, r: Float) {
        val U = s.U
        if (i.y - 2f * r > s.h) return
        val hacia = if (l.oscuro) -1f else 1f
        drawOval(l.sombra(0.28f), Offset(i.x + 2f * U * hacia, i.y - 1.6f * U), Size(d.x - i.x, 3.4f * U))
        val caja = Rect(i.x, i.y - 2f * r, d.x, i.y)
        val reves = mezcla(T.PAPEL, T.PAPEL_OSC, 0.3f)
        drawRect(l.aLoAncho(caja.left, caja.right, caja.center.y, reves), caja.topLeft, caja.size)
        val luz = if (l.oscuro) l.helado(0.35f, caja.topLeft) else LUZ_MUEBLE.copy(alpha = 0.5f)
        drawRect(Brush.verticalGradient(0f to luz, 0.35f to Color.Transparent, 0.75f to l.sombra(0.2f), 1f to l.sombra(0.34f), startY = caja.top, endY = caja.bottom), caja.topLeft, caja.size)
        if (l.oscuro) drawRect(Brush.horizontalGradient(listOf(Color.Transparent, l.filo(0.35f, caja.centerRight)), caja.center.x, caja.right), caja.topLeft, caja.size)
        // El canto del final del papel, metido en la vuelta, y la espiral del rizo en su extremo de la izquierda.
        drawLine(l.sombra(0.4f), Offset(caja.left + 2f * U, caja.top + 0.9f * U), Offset(caja.right - 1f * U, caja.top + 0.7f * U), 0.6f * U)
        val e = Rect(caja.left, caja.top, caja.left + 3.4f * U, caja.bottom)
        drawOval(l.t(T.PAPEL_CANTO, e.center), e.topLeft, e.size)
        drawOval(l.sombra(0.35f), e.deflate(0.9f * U).topLeft, e.deflate(0.9f * U).size, style = Stroke(0.5f * U))
        drawOval(l.helado(0.45f, e.center), e.topLeft, e.size, style = Stroke(0.4f * U))
    }

    /** Las columnas de trazos de la tira entre las longitudes [l0] y [l1] (dp a lo largo de la tira: negativas en el tablero). */
    private fun DrawScope.escrito(s: SitioLibretaMongol, l: LuzLibretaMongol, l0: Float, l1: Float) {
        val U = s.U
        val alto = (s.sueloTira - s.mesaArriba) / U
        var x = s.tiraIzq + 5f * U
        var j = 0
        while (x < s.tiraDer - 4f * U) {
            var lam = -25f + 4f * azar(941, j)
            var k = 0
            while (lam < l1 && k < 60) {
                val largo = 4f + 11f * azar(942 + j, k)
                val a0 = lam; val a1 = lam + largo
                if (a1 > l0 && azar(943 + j, k) > 0.08f) trazo(s, l, x + (azar(944 + j, k) - 0.5f) * 0.7f * U, a0, a1, l0, l1, alto, j * 61 + k)
                // Entre palabra y palabra, un hueco corto; de vez en cuando, uno largo (donde acaba una frase).
                lam = a1 + 1.8f + 2.6f * azar(945 + j, k) + (if (azar(949 + j, k) > 0.86f) 7f else 0f)
                k++
            }
            x += (5.6f + 1.2f * azar(946, j)) * U
            j++
        }
    }

    /** Dónde cae la longitud [lam] de la tira en la columna [x]: en el tablero (hacia atrás), colgando o en el suelo. */
    private fun punto(s: SitioLibretaMongol, x: Float, lam: Float, alto: Float): Offset = when {
        lam < 0f -> s.atras(Offset(x, s.mesaArriba - 0.6f * s.U), -lam)
        lam <= alto -> Offset(x, s.mesaArriba + lam * s.U)
        else -> Offset(x + 0.42f * (lam - alto) * s.U, s.sueloTira + 0.5f * (lam - alto) * s.U)
    }

    /** Un trazo de [a0] a [a1] (cortado a [l0]..[l1]), con el pulso de la mano: más grueso al empezar y una leve vuelta. */
    private fun DrawScope.trazo(s: SitioLibretaMongol, l: LuzLibretaMongol, x: Float, a0: Float, a1: Float, l0: Float, l1: Float, alto: Float, n: Int) {
        val U = s.U
        val b0 = maxOf(a0, l0); val b1 = minOf(a1, l1)
        if (b1 <= b0) return
        val am = (a0 + a1) / 2
        val vuelta = (azar(947, n) - 0.5f) * 1.3f * U
        val ancho = (0.42f + 0.32f * azar(948, n)) * U
        val c = l.t(T.TINTA, punto(s, x, am, alto), propio = 0.5f).copy(alpha = 0.66f)
        val cortes = mutableListOf(b0)
        if (b0 < 0f && b1 > 0f) cortes.add(0f)
        if (am > b0 && am < b1) cortes.add(am)
        if (b0 < alto && b1 > alto) cortes.add(alto)
        cortes.add(b1)
        cortes.sort()
        fun p(q: Float): Offset {
            val f = 1f - kotlin.math.abs((q - am) / ((a1 - a0) / 2)).coerceAtMost(1f)
            return punto(s, x + vuelta * f, q, alto)
        }
        for (i in 0 until cortes.size - 1) drawLine(c, p(cortes[i]), p(cortes[i + 1]), ancho, StrokeCap.Round)
        if (a0 >= l0) drawLine(c, p(a0), p(minOf(a0 + minOf(1.4f, (a1 - a0) * 0.25f), b1)), ancho * 1.45f, StrokeCap.Round)
    }

    /** El sello bermellón liso (sin dibujo), estampado en el margen de la derecha, sobre el rótulo de abajo. */
    private fun DrawScope.sello(s: SitioLibretaMongol, l: LuzLibretaMongol) {
        val U = s.U
        val margen = s.tiraDer - s.rotulo.right
        val lado = minOf(9f * U, margen - 4f * U)
        if (lado < 5f * U) return
        val c = Offset((s.rotulo.right + s.tiraDer) / 2, s.rotulo.bottom - lado / 2 - 2f * U)
        val r = Rect(c.x - lado / 2, c.y - lado / 2, c.x + lado / 2, c.y + lado / 2)
        drawRect(l.t(T.SELLO, c, propio = 0.35f).copy(alpha = 0.88f), r.topLeft, r.size)
        // La tinta del sello no carga pareja: unas motas del papel y el borde gastado.
        for (k in 0 until 5) {
            val q = Offset(r.left + r.width * azar(951, k), r.top + r.height * azar(952, k))
            drawCircle(l.t(T.PAPEL, q).copy(alpha = 0.35f), (0.3f + 0.4f * azar(953, k)) * U, q)
        }
        drawRect(l.t(T.SELLO, c, propio = 0.35f), r.deflate(0.7f * U).topLeft, r.deflate(0.7f * U).size, style = Stroke(0.5f * U))
    }

    /** El rótulo de papel más blanco pegado en la cabeza de la tira, con su filete de añil: el nombre y, debajo, la cuenta. */
    private fun DrawScope.rotulo(e: EstadoLibreta, s: SitioLibretaMongol, l: LuzLibretaMongol, medidor: TextMeasurer) {
        val U = s.U
        val r = s.rotulo
        val corre = if (l.oscuro) Offset(-1.3f * U, 1.2f * U) else Offset(1.3f * U, 1.5f * U)
        val papel = poligonoMongol(r.left, r.top + 0.4f * U, r.right - 0.3f * U, r.top, r.right, r.bottom - 0.5f * U, r.left + 0.4f * U, r.bottom)
        drawPath(corridoMongol(papel, corre.x, corre.y), l.sombra(if (l.oscuro) 0.5f else 0.28f))
        val propio = if (l.oscuro) 0.72f else 0f
        drawPath(papel, Brush.horizontalGradient(listOf(l.t(T.ROTULO, r.centerLeft, propio = propio), l.t(T.ROTULO, r.centerRight, propio = propio)), r.left, r.right))
        if (!l.oscuro) drawPath(papel, Brush.horizontalGradient(listOf(LUZ_MUEBLE.copy(alpha = 0.3f), Color.Transparent), r.left, r.right))
        for (k in 0 until 4) {
            val y = r.top + r.height * (0.15f + 0.22f * k)
            drawLine(l.sombra(0.04f), Offset(r.left + 2f * U, y), Offset(r.right - 2f * U, y + (azar(954, k) - 0.5f) * U), 0.5f * U)
        }
        drawLine(if (l.oscuro) l.helado(0.45f, r.topLeft) else LUZ_MUEBLE.copy(alpha = 0.7f), r.topLeft, r.topRight, 0.6f * U)
        val filete = r.deflate(2.3f * U)
        drawRect(l.t(T.ANIL, r.center, propio = propio * 0.8f), filete.topLeft, filete.size, style = Stroke(0.7f * U))
        val tinta = if (l.oscuro) mezcla(T.TINTA, T.NOCHE, 0.2f) else T.TINTA
        fun linea(t: String, q: Rect, tam: Float, peso: FontWeight) {
            val capa = capaEn(medidor, t, q, LETRA, tinta, tam, peso = peso, minimo = tam * 0.62f) ?: return
            drawText(capa, topLeft = Offset(q.center.x - capa.size.width / 2f, q.center.y - capa.size.height / 2f))
        }
        val q = filete.deflate(1.6f * U)
        val corte = q.top + q.height * 0.47f
        linea(e.nombre, Rect(q.left, q.top, q.right, corte + 0.5f * U), 13.5f, FontWeight.Bold)
        drawLine(l.t(T.ANIL, r.center, propio = propio * 0.8f).copy(alpha = 0.5f), Offset(q.center.x - 10f * U, corte + 0.8f * U), Offset(q.center.x + 10f * U, corte + 0.8f * U), 0.5f * U)
        val abajo = Rect(q.left, corte + 1.4f * U, q.right, q.bottom)
        val i = e.cuenta.indexOf(" · ")
        if (i > 0) {
            linea(e.cuenta.substring(0, i), Rect(abajo.left, abajo.top, abajo.right, abajo.center.y + 0.4f * U), 10f, FontWeight.Bold)
            linea(e.cuenta.substring(i + 3), Rect(abajo.left, abajo.center.y - 0.4f * U, abajo.right, abajo.bottom), 9.5f, FontWeight.Normal)
        } else linea(e.cuenta, abajo, 10f, FontWeight.Bold)
    }

    // ---------------------------------------------------------------- el rollo

    /** El rollo: su sombra, la perilla de atrás, el cuerpo de papel con su luz y su sombra propia, el canto con la espiral y la perilla de delante. */
    fun DrawScope.rollo(s: SitioLibretaMongol, l: LuzLibretaMongol) {
        sombraRollo(s, l)
        perilla(s, l, false)
        cuerpo(s, l)
        canto(s, l)
        perilla(s, l, true)
    }

    private fun DrawScope.sombraRollo(s: SitioLibretaMongol, l: LuzLibretaMongol) {
        val U = s.U
        val r = s.radio
        val y = s.rolloAbajo
        if (!l.oscuro) for (i in 0 until 3) {
            // La sombra del rollo en el tablero cae a la derecha y hacia atrás: asoma pasado su extremo, sobre la funda.
            val g = i * 3f * U
            drawOval(l.sombra(0.15f), Offset(s.rolloDer - 0.5f * r + g * 0.5f, y - 0.5f * r + g * 0.25f), Size(1.5f * r + 22f * U - g, 0.66f * r + 3f * U - g * 0.5f))
        } else for (i in 0 until 3) {
            val g = i * 3f * U
            drawOval(l.sombra(0.12f), Offset(s.rolloIzq - 0.9f * r - 12f * U + g * 0.5f, y - 0.36f * r + g * 0.2f), Size(1.7f * r + 18f * U - g, 0.6f * r + 3f * U - g * 0.4f))
        }
        drawRect(Brush.verticalGradient(listOf(l.sombra(0.34f), Color.Transparent), y - 1f * U, y + 0.18f * r + 3f * U), Offset(s.rolloIzq, y - 1f * U), Size(s.rolloDer - s.rolloIzq, 0.18f * r + 4f * U))
        drawOval(l.sombra(0.5f), Offset(s.rolloIzq + 2f * U, y - 1.8f * U), Size(s.rolloDer - s.rolloIzq, 3f * U))
    }

    /** El cuerpo del rollo: papel crema ocre, con su luz arriba (el sol o la luna del toono), la lámpara a la derecha de noche y su sombra propia abajo. */
    private fun DrawScope.cuerpo(s: SitioLibretaMongol, l: LuzLibretaMongol) {
        val U = s.U
        val r = s.radio; val rx = 0.36f * r
        val caja = Rect(s.rolloIzq, s.yc - r, s.rolloDer + rx, s.yc + r)
        val forma = Path().apply { addRect(Rect(s.rolloIzq, s.yc - r, s.rolloDer, s.yc + r)); addOval(Rect(s.rolloDer - rx, s.yc - r, s.rolloDer + rx, s.yc + r)) }
        drawPath(forma, l.aLoAncho(caja.left, caja.right, s.yc - 0.3f * r, T.PAPEL))
        clipPath(forma) {
            if (l.oscuro) drawRect(l.charco(T.PAPEL, 190f * U), caja.topLeft, caja.size)
            pinceladas(caja, l.t(T.PAPEL_OSC, caja.center), 955, 8, U, 0.12f)
            // Las vueltas de afuera: unas líneas largas y finas donde una vuelta no asienta del todo sobre la otra.
            for (k in 0 until 3) {
                val yy = s.yc - r * (0.5f - 0.42f * k) + (azar(956, k) - 0.5f) * 2f * U
                drawLine(l.sombra(0.07f), Offset(caja.left + r * 0.3f, yy), Offset(caja.right - rx, yy + (azar(957, k) - 0.5f) * 1.5f * U), 0.6f * U)
            }
            // El papel de mucho uso: unas arrugas a lo alto (un lomo en luz junto a un valle en sombra) y unas manchas de los años.
            val arruga = if (l.oscuro) l.helado(0.18f, caja.topLeft) else LUZ_MUEBLE.copy(alpha = 0.22f)
            for (k in 0 until 4) {
                val x = caja.left + caja.width * (0.18f + 0.2f * k + 0.06f * azar(962, k))
                drawRect(Brush.horizontalGradient(listOf(Color.Transparent, arruga, l.sombra(0.1f), Color.Transparent), x - 3f * U, x + 3f * U),
                    Offset(x - 3f * U, caja.top), Size(6f * U, caja.height))
            }
            for (k in 0 until 3) {
                val q = Offset(caja.left + caja.width * (0.2f + 0.6f * azar(963, k)), s.yc + r * (azar(964, k) - 0.5f))
                drawOval(l.t(mezcla(T.PAPEL_OSC, T.ALERCE, 0.2f), q).copy(alpha = 0.16f), Offset(q.x - 5f * U, q.y - 3f * U), Size((7f + 6f * azar(965, k)) * U, (4f + 3f * azar(966, k)) * U))
            }
            val luz = if (l.oscuro) l.helado(0.55f, caja.topLeft) else l.alumbrado(T.PAPEL, caja.topLeft).copy(alpha = 0.92f)
            drawRect(Brush.verticalGradient(0f to luz.copy(alpha = luz.alpha * 0.45f), 0.15f to luz, 0.38f to Color.Transparent,
                0.6f to l.sombra(0.2f), 0.84f to l.sombra(0.44f), 0.95f to l.sombra(0.3f), 1f to l.sombra(0.24f), startY = caja.top, endY = caja.bottom), caja.topLeft, caja.size)
            if (!l.oscuro) drawRect(Brush.horizontalGradient(listOf(Color.Transparent, l.sombra(0.18f)), caja.left + caja.width * 0.35f, caja.right), caja.topLeft, caja.size)
            else drawRect(Brush.horizontalGradient(listOf(Color.Transparent, l.filo(0.3f, caja.centerRight)), caja.right - caja.width * 0.35f, caja.right), caja.topLeft, caja.size)
        }
        drawLine(if (l.oscuro) l.helado(0.5f, caja.topLeft) else LUZ_MUEBLE.copy(alpha = 0.6f), Offset(caja.left, caja.top + 0.4f * U), Offset(caja.left + caja.width * 0.7f, caja.top + 0.4f * U), 0.7f * U)
        if (l.oscuro) drawArc(l.filo(0.6f, caja.centerRight), -70f, 120f, false, Offset(s.rolloDer - rx, s.yc - r), Size(2 * rx, 2 * r), style = Stroke(0.9f * U))
    }

    /** El canto de la izquierda: la espiral de las vueltas del papel alrededor de la vara, que mira al toono. */
    private fun DrawScope.canto(s: SitioLibretaMongol, l: LuzLibretaMongol) {
        val U = s.U
        val r = s.radio; val rx = 0.36f * r
        val c = Offset(s.rolloIzq, s.yc)
        val caja = Rect(c.x - rx, c.y - r, c.x + rx, c.y + r)
        val cara = mezcla(l.t(T.PAPEL_CANTO, c), l.alumbrado(T.PAPEL_CANTO, c), if (l.oscuro) 0.55f else 0.4f)
        drawOval(cara, caja.topLeft, caja.size)
        drawOval(Brush.verticalGradient(listOf(Color.Transparent, l.sombra(0.22f)), caja.top, caja.bottom), caja.topLeft, caja.size)
        val vara = maxOf(3f * U, 0.2f * r)
        val n = ((r - vara) / (1.6f * U)).toInt().coerceIn(2, 14)
        for (i in 1..n) {
            val q = vara + (r - vara) * i / (n + 0.4f)
            val dx = (azar(958, i) - 0.5f) * 0.5f * U
            drawOval(l.sombra(0.16f + 0.14f * azar(959, i)), Offset(c.x - 0.36f * q + dx, c.y - q), Size(0.72f * q, 2 * q), style = Stroke(0.5f * U))
        }
        drawArc(if (l.oscuro) l.helado(0.6f, caja.topLeft) else LUZ_MUEBLE.copy(alpha = 0.7f), 150f, 110f, false, caja.topLeft, caja.size, style = Stroke(0.8f * U))
        drawOval(l.sombra(0.35f), caja.topLeft, caja.size, style = Stroke(0.5f * U))
        drawOval(l.t(T.ALERCE, c), Offset(c.x - 0.36f * vara, c.y - vara), Size(0.72f * vara, 2 * vara))
    }

    /** La perilla de alerce pintada de bermellón, con su anillo de oro y su remate, en el extremo de la vara: [delante], la de la izquierda. */
    private fun DrawScope.perilla(s: SitioLibretaMongol, l: LuzLibretaMongol, delante: Boolean) {
        val U = s.U
        val r = s.radio; val rx = 0.36f * r
        val vara = maxOf(3f * U, 0.2f * r)
        val rk = (4.4f + 2.6f * s.lleno) * U
        val kw = 8.5f * U
        val sale = if (delante) -1f else 1f
        val base = if (delante) Offset(s.rolloIzq, s.yc) else Offset(s.rolloDer, s.yc)
        val fin = Offset(base.x + sale * (rx + 3f * U), s.yc)
        val kc = Offset(fin.x + sale * kw / 2, s.yc)
        // La vara que asoma.
        drawRect(l.aLoAlto(s.yc - vara * 0.6f, s.yc + vara * 0.6f, fin.x, T.ALERCE, cuerpo = 0.2f), Offset(minOf(base.x, fin.x), s.yc - vara * 0.6f), Size(kotlin.math.abs(fin.x - base.x), vara * 1.2f))
        // La perilla: un bulbo torneado, su sombra propia abajo, la luz arriba del lado del toono (o de la llama, la de atrás de noche).
        val caja = Rect(kc.x - kw / 2, kc.y - rk, kc.x + kw / 2, kc.y + rk)
        drawOval(l.t(T.BERMELLON, kc), caja.topLeft, caja.size)
        drawOval(Brush.verticalGradient(listOf(Color.Transparent, l.sombra(0.4f)), caja.top + rk * 0.6f, caja.bottom), caja.topLeft, caja.size)
        val brillo = if (l.oscuro) (if (delante) l.helado(0.6f, kc) else l.filo(0.8f, kc)) else l.alumbrado(T.BERMELLON, kc).copy(alpha = 0.85f)
        drawOval(brillo, Offset(kc.x - kw * 0.25f, caja.top + rk * 0.3f), Size(kw * 0.4f, rk * 0.5f))
        val anillo = Offset(kc.x - sale * kw * 0.32f, kc.y)
        drawLine(l.t(T.ORO, anillo), Offset(anillo.x, kc.y - rk * 0.86f), Offset(anillo.x, kc.y + rk * 0.86f), 1.6f * U)
        val remate = Offset(caja.center.x + sale * (kw / 2 + 1.2f * U), kc.y)
        drawCircle(l.t(T.ORO, remate), 1.7f * U, remate)
        drawCircle(if (l.oscuro) l.helado(0.5f, remate) else LUZ_MUEBLE.copy(alpha = 0.7f), 0.6f * U, remate - Offset(0.5f * U, 0.6f * U))
    }
}
