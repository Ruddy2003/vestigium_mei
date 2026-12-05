package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.CornerRadius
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
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaPirata as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.contornoIrregular
import io.github.ruddy2003.vestigium.ui.ideario.mancha
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.ideario.vetas
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas

/**
 * Lo que hay en el rincón de la libreta de Pirata además de la bodega: el cofre de marino (el del Ideario, aquí grande y de
 * soporte: pintado de azul gastado, con sus desconchones, sus cantoneras de latón, la gaza de cabo del costado y la cerradura de
 * hierro), el tintero de cuerno con su pluma y el farol de asta de pie en su tapa, y en el plan el carretel de la corredera con
 * su barquilla y un cabo adujado.
 */
internal object PiezasLibretaPirata {

    /** Un punto del costado izquierdo del cofre: [fd] hacia el forro (0, el canto de delante) y [fh] de arriba (0) abajo (1). */
    private fun SitioLibretaPirata.costadoEn(fd: Float, fh: Float): Offset {
        val a = Offset(cofreIzq, tapaCanto); val b = Offset(cofreIzq - cofreEnsancha, cofreAbajo)
        return a + (b - a) * fh + dir * (fondo * fd)
    }

    /**
     * El cuerpo del cofre: su sombra en el plan, el costado izquierdo con la gaza de cabo entre dos tojinos, y el frente pintado
     * con su filete, los desconchones, los rasguños, el zócalo, las cantoneras y la cerradura. De noche el farol, que está
     * encima, no alcanza el frente: queda en lo hondo, con el costado tocado por la luna.
     */
    fun DrawScope.cofre(s: SitioLibretaPirata, a: AireLibretaPirata) {
        val U = s.U
        val L = s.cofreIzq; val R = s.cofreDer; val e = s.cofreEnsancha
        val tl = Offset(L, s.tapaCanto); val tr = Offset(R, s.tapaCanto)
        val br = Offset(R + e, s.cofreAbajo); val bl = Offset(L - e, s.cofreAbajo)
        val d = s.dir * s.fondo
        // La sombra en el plan: de día, a la derecha (la luz baja de arriba a la izquierda); de noche la deja el propio farol.
        if (!a.oscuro) {
            val l = 30f * U
            drawPath(poligonoLibretaPirata(br, br + Offset(l, -1f * U), br + Offset(l, -1f * U) + d, br + d),
                Brush.horizontalGradient(listOf(a.sombra(0.34f), a.sombra(0.12f), Color.Transparent), br.x + d.x * 0.5f, br.x + l))
        }
        drawRect(Brush.verticalGradient(listOf(a.sombra(0.5f), Color.Transparent), s.cofreAbajo - 1f * U, s.cofreAbajo + 4f * U),
            Offset(bl.x - 2f * U, s.cofreAbajo - 1f * U), Size(br.x - bl.x + 4f * U, 5f * U))
        // El costado: de cara a la escotilla de día; de noche, a la luna.
        val costado = poligonoLibretaPirata(tl, tl + d, bl + d, bl)
        val pc = s.costadoEn(0.5f, 0.4f)
        drawPath(costado, Brush.verticalGradient(listOf(s.en2(a, P.AZUL, pc, 0.4f, -0.05f, 0.15f, 1.4f), s.en2(a, P.AZUL, s.costadoEn(0.5f, 1f), 0.15f, -0.3f, 0.1f, 1.1f)), tl.y + d.y, bl.y))
        clipPath(costado) { pinceladas(Rect(bl.x + d.x, tl.y + d.y, tl.x, bl.y), P.AZUL_LUZ, 7101, 8, U, if (a.oscuro) 0.04f else 0.1f) }
        // La gaza de cabo entre dos tojinos de madera.
        val t0 = s.costadoEn(0.22f, 0.3f); val t1 = s.costadoEn(0.76f, 0.3f)
        val gaza = Path().apply { moveTo(t0.x, t0.y); quadraticTo((t0.x + t1.x) / 2f, (t0.y + t1.y) / 2f + 17f * U, t1.x, t1.y) }
        cabo(s, a, gaza, pc, 2.6f, Offset(-0.6f, 1.4f) * U)
        listOf(t0, t1).forEach { t ->
            drawRoundRect(s.en2(a, P.ROBLE, t, 0.3f, 0f, 0.1f, 1.2f), t - Offset(3f * U, 2.2f * U), Size(6f * U, 4.4f * U), CornerRadius(1.2f * U))
            drawRoundRect(a.sombra(0.4f), t - Offset(3f * U, 2.2f * U), Size(6f * U, 4.4f * U), CornerRadius(1.2f * U), style = Stroke(0.5f * U))
        }
        drawLine(a.brillo(if (a.oscuro) 0.3f else 0.35f, 0f, s.kLuna(tl)), tl + Offset(-0.4f * U, 0f), bl + Offset(-0.4f * U, 0f), 0.8f * U)
        frente(s, a, tl, tr, br, bl)
    }

    /** El frente del cofre: la pintura con su luz, el filete, el desgaste, el zócalo, las cantoneras y la cerradura. */
    private fun DrawScope.frente(s: SitioLibretaPirata, a: AireLibretaPirata, tl: Offset, tr: Offset, br: Offset, bl: Offset) {
        val U = s.U
        val cara = poligonoLibretaPirata(tl, tr, br, bl)
        val r = Rect(bl.x, tl.y, br.x, br.y)
        drawPath(cara, s.pincel(a, P.AZUL, r, 0f, 9))
        clipPath(cara) {
            // De día, la luz de arriba a la izquierda modela el frente; lo de abajo, más cerca del plan, queda más hondo.
            if (!a.oscuro) drawRect(Brush.linearGradient(listOf(P.SOL.copy(alpha = 0.14f), Color.Transparent, a.sombra(0.16f)), r.topLeft, r.bottomRight), r.topLeft, r.size)
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, a.sombra(if (a.oscuro) 0.3f else 0.2f)), r.top + r.height * 0.35f, r.bottom), r.topLeft, r.size)
            // De noche el frente no queda liso: la luna de la reja lo roza por la izquierda, fría y blanda, y el plan que alumbra
            // el farol lo entibia abajo a la derecha (la tapa le quita la luz directa).
            if (a.oscuro) {
                mancha(Offset(r.left + r.width * 0.1f, r.top + r.height * 0.3f), r.width * 0.45f, P.LUNA.copy(alpha = 0.14f))
                mancha(Offset(r.right - r.width * 0.04f, r.bottom + 4f * U), r.width * 0.32f, P.LLAMA.copy(alpha = 0.1f))
            }
            // La junta de las dos tablas del frente.
            val jy = r.top + r.height * 0.47f
            drawLine(a.sombra(0.5f), Offset(r.left, jy), Offset(r.right, jy + 0.6f * U), 0.9f * U)
            drawLine(a.brillo(if (a.oscuro) 0.12f else 0.3f, 0f, 0f), Offset(r.left, jy + 1f * U), Offset(r.right, jy + 1.6f * U), 0.6f * U)
            pinceladas(r, P.AZUL_LUZ, 7102, 22, U, if (a.oscuro) 0.04f else 0.12f)
            pinceladas(r, P.ALQUITRAN, 7103, 10, U, if (a.oscuro) 0.06f else 0.08f)
            // Los desconchones: la pintura saltada, con la madera debajo y el canto de la pintura.
            vetas(r, P.ALQUITRAN.copy(alpha = if (a.oscuro) 0.06f else 0.08f), 7117, densidad = 0.5f, grosor = 0.5f)
            for (k in 0 until 8) {
                val bordeIzq = azar(7104, k) < 0.5f
                val fx = if (k < 4) (if (bordeIzq) 0.02f + 0.06f * azar(7105, k) else 0.9f + 0.07f * azar(7105, k)) else 0.08f + 0.84f * azar(7106, k)
                val fy = if (k < 4) 0.2f + 0.7f * azar(7107, k) else (if (azar(7108, k) < 0.6f) 0.85f + 0.12f * azar(7109, k) else 0.08f + 0.5f * azar(7109, k))
                val c = Offset(r.left + r.width * fx, r.top + r.height * fy)
                val aw = (2f + 4f * azar(7110, k)) * U; val ah = (1.2f + 2.2f * azar(7111, k)) * U
                val ch = contornoIrregular(Rect(c.x - aw, c.y - ah, c.x + aw, c.y + ah), 7112 + k, 14, 0.2f)
                translate(0f, -0.5f * U) { drawPath(ch, a.brillo(if (a.oscuro) 0.15f else 0.4f, 0f, 0f)) }
                drawPath(ch, s.en(a, mezcla(P.ROBLE, P.ALQUITRAN, 0.25f), c, -0.1f))
            }
            // Los rasguños, claros.
            for (k in 0 until 6) {
                val x = r.left + r.width * (0.1f + 0.8f * azar(7113, k)); val y = r.top + r.height * (0.15f + 0.7f * azar(7114, k))
                drawLine(s.en(a, P.AZUL_LUZ, Offset(x, y), 0.4f).copy(alpha = 0.55f), Offset(x, y), Offset(x + (5f + 8f * azar(7115, k)) * U, y + (azar(7116, k) - 0.5f) * 3f * U), 0.5f * U)
            }
        }
        // El filete pintado, ocre y gastado, a 7 dp de los bordes.
        val m = 7f * U
        val fil = poligonoLibretaPirata(tl + Offset(m, m), tr + Offset(-m, m), br + Offset(-m - 0.6f * U, -m - 6f * U), bl + Offset(m + 0.6f * U, -m - 6f * U))
        drawPath(fil, s.en(a, mezcla(P.BRONCE, P.LONA_OSC, 0.45f), r.center, 0f).copy(alpha = 0.5f), style = Stroke(0.9f * U, pathEffect = PathEffect.dashPathEffect(floatArrayOf(38f * U, 2.4f * U, 21f * U, 3.2f * U))))
        // El zócalo: la tabla de abajo, de roble sin pintar.
        val z = poligonoLibretaPirata(Offset(bl.x - 1f * U, bl.y - 6f * U), Offset(br.x + 1f * U, br.y - 6f * U), br + Offset(1f * U, 0f), bl - Offset(1f * U, 0f))
        drawPath(z, s.pincel(a, P.ROBLE_OSC, r, 0.1f, 7))
        drawLine(a.brillo(if (a.oscuro) 0.25f else 0.35f, 0f, 0f), Offset(bl.x, bl.y - 6f * U), Offset(br.x, br.y - 6f * U), 0.7f * U)
        drawPath(cara, a.sombra(0.4f), style = Stroke(0.6f * U))
        // Las filas de clavos que sujetan las tablas del frente a los cantos.
        var x = tl.x + 16f * U
        while (x < tr.x - 14f * U) {
            drawCircle(s.en(a, P.HIERRO, Offset(x, tl.y + 3.4f * U), -0.1f), 0.9f * U, Offset(x, tl.y + 3.4f * U))
            drawCircle(s.en(a, P.HIERRO, Offset(x, br.y - 9f * U), -0.1f), 0.9f * U, Offset(x + (br.x - tr.x) * 0.9f * (x - s.cx) / (tr.x - s.cx), br.y - 9f * U))
            x += 16f * U
        }
        // Las cantoneras de latón en las cuatro esquinas, con sus clavos.
        val cs = listOf(tl to Offset(1f, 1f), tr to Offset(-1f, 1f), Offset(br.x, br.y - 6f * U) to Offset(-1f, -1f), Offset(bl.x, bl.y - 6f * U) to Offset(1f, -1f))
        cs.forEach { (o, sg) ->
            val q = poligonoLibretaPirata(o, o + Offset(sg.x * 11f * U, 0f), o + Offset(sg.x * 11f * U, sg.y * 2.6f * U), o + Offset(sg.x * 2.6f * U, sg.y * 2.6f * U),
                o + Offset(sg.x * 2.6f * U, sg.y * 11f * U), o + Offset(0f, sg.y * 11f * U))
            drawPath(q, s.en(a, P.BRONCE, o, if (sg.y > 0f) 0.3f else -0.1f))
            drawPath(q, a.sombra(0.45f), style = Stroke(0.5f * U))
            drawCircle(a.sombra(0.6f), 0.7f * U, o + Offset(sg.x * 7f * U, sg.y * 1.3f * U))
            drawCircle(a.sombra(0.6f), 0.7f * U, o + Offset(sg.x * 1.3f * U, sg.y * 7f * U))
        }
        // La cerradura: el escudo de hierro con su bocallave y la aldabilla que baja de la tapa.
        val c = Offset(s.cx, s.tapaCanto + 13f * U)
        val esc = Rect(c.x - 7f * U, c.y - 7.5f * U, c.x + 7f * U, c.y + 8.5f * U)
        drawRoundRect(a.sombra(0.4f), esc.topLeft + Offset(0.8f * U, 1f * U), esc.size, CornerRadius(2.5f * U))
        drawRoundRect(s.en(a, P.HIERRO, c, 0.1f), esc.topLeft, esc.size, CornerRadius(2.5f * U))
        drawRoundRect(s.en(a, P.OXIDO, c, 0f).copy(alpha = 0.35f), esc.topLeft, esc.size, CornerRadius(2.5f * U), style = Stroke(1.2f * U))
        drawCircle(a.sombra(0.9f), 1.5f * U, c + Offset(0f, 2.5f * U))
        drawPath(poligonoLibretaPirata(c + Offset(-0.9f * U, 3f * U), c + Offset(0.9f * U, 3f * U), c + Offset(1.4f * U, 6.5f * U), c + Offset(-1.4f * U, 6.5f * U)), a.sombra(0.9f))
        listOf(Offset(-5f, -5.5f), Offset(5f, -5.5f), Offset(-5f, 6.5f), Offset(5f, 6.5f)).forEach { drawCircle(a.brillo(0.35f, 0f, 0f), 0.6f * U, c + it * U) }
        val ald = Rect(c.x - 2.6f * U, s.tapaFrente + 6f * U, c.x + 2.6f * U, c.y - 2f * U)
        drawRect(a.sombra(0.4f), ald.topLeft + Offset(0.7f * U, 0.8f * U), ald.size)
        drawRect(s.en(a, P.HIERRO, c, 0.25f), ald.topLeft, ald.size)
        drawCircle(s.en(a, P.HIERRO, c, -0.2f), 2f * U, Offset(c.x, ald.bottom), style = Stroke(1f * U))
    }

    /**
     * La tapa del cofre: su cara de arriba (lo que más luz recibe de día, y de noche el charco del farol que está en ella), con el
     * roce de lo que se pone encima, el cerco de un jarro y la junta con el forro; su canto de delante con la moldura y su canto
     * de la izquierda.
     */
    fun DrawScope.tapaCofre(s: SitioLibretaPirata, a: AireLibretaPirata) {
        val U = s.U
        val f0 = Offset(s.cofreIzq - s.vuelo, s.tapaFrente); val f1 = Offset(s.cofreDer + s.vuelo, s.tapaFrente)
        val c0 = Offset(f0.x, s.tapaCanto); val c1 = Offset(f1.x, s.tapaCanto)
        val d = s.dir * s.fondo
        // La sombra de la tapa en el cuerpo, debajo del canto.
        drawRect(Brush.verticalGradient(listOf(a.sombra(0.45f), Color.Transparent), s.tapaCanto, s.tapaCanto + 5f * U), Offset(s.cofreIzq, s.tapaCanto), Size(s.cofreDer - s.cofreIzq, 5f * U))
        // El canto de la izquierda.
        val ci = poligonoLibretaPirata(f0, f0 + d, c0 + d, c0)
        drawPath(ci, s.en2(a, P.AZUL, f0 + d * 0.5f, 0.45f, -0.1f, 0.1f, 1.4f))
        // La cara de arriba: la luz pintada a lo ancho (cinco paradas) y a lo hondo.
        val arriba = poligonoLibretaPirata(f0, f1, f1 + d, f0 + d)
        val ini = f0 + d * 0.5f; val fin = f1 + d * 0.5f
        drawPath(arriba, Brush.horizontalGradient(*Array(7) { i ->
            val t = i / 6f
            t to s.en(a, P.AZUL, ini + (fin - ini) * t, 0.55f)
        }, startX = ini.x, endX = fin.x))
        clipPath(arriba) {
            drawRect(Brush.verticalGradient(listOf(a.sombra(if (a.oscuro) 0.25f else 0.18f), Color.Transparent), f0.y + d.y, f0.y + d.y + 9f * U), Offset(f0.x + d.x, f0.y + d.y), Size(f1.x - f0.x, 9f * U))
            pinceladas(Rect(f0.x + d.x, f0.y + d.y, f1.x, f0.y), P.AZUL_LUZ, 7120, 14, U, if (a.oscuro) 0.05f else 0.14f)
            // Lo rozado: la pintura gastada hasta la madera junto al canto, y el cerco de un jarro.
            for (k in 0 until 5) {
                val c = f0 + (f1 - f0) * (0.1f + 0.8f * azar(7121, k)) + d * (0.05f + 0.1f * azar(7122, k))
                val ch = contornoIrregular(Rect(c.x - (3f + 7f * azar(7123, k)) * U, c.y - 1.2f * U, c.x + (3f + 7f * azar(7124, k)) * U, c.y + 1.2f * U), 7125 + k, 12, 0.2f)
                drawPath(ch, s.en(a, mezcla(P.ROBLE, P.LONA_OSC, 0.3f), c, 0.5f).copy(alpha = 0.8f))
            }
            val jarro = f0 + (f1 - f0) * 0.33f + d * 0.55f
            drawOval(s.en(a, P.ALQUITRAN, jarro, 0f).copy(alpha = 0.25f), jarro - Offset(8f * U, 3.2f * U), Size(16f * U, 6.4f * U), style = Stroke(0.8f * U))
        }
        drawLine(a.sombra(0.55f), f0 + d, f1 + d, 1.4f * U)
        // El canto de delante: la moldura con su filo de luz y su sombra abajo.
        val canto = poligonoLibretaPirata(f0, f1, c1, c0)
        drawPath(canto, s.pincel(a, P.AZUL, Rect(f0.x, f0.y, f1.x, c0.y), -0.05f, 9))
        drawRect(s.pincel(a, P.AZUL_LUZ, Rect(f0.x, f0.y, f1.x, c0.y), 0.6f, 9), f0, Size(f1.x - f0.x, 1f * U))
        drawLine(a.sombra(0.45f), Offset(f0.x, f0.y + 3.4f * U), Offset(f1.x, f0.y + 3.4f * U), 0.6f * U)
        drawLine(a.sombra(0.6f), Offset(c0.x, c0.y - 0.4f * U), Offset(c1.x, c1.y - 0.4f * U), 0.8f * U)
    }

    /** Un cabo de cáñamo por [camino]: su sombra, el cuerpo, las vueltas de la colcha y el filo de luz. */
    fun DrawScope.cabo(s: SitioLibretaPirata, a: AireLibretaPirata, camino: Path, p: Offset, grueso: Float, sombra: Offset, ff: Float = 1f) {
        val U = s.U
        translate(sombra.x, sombra.y) { drawPath(camino, a.sombra(0.35f), style = Stroke(grueso * U, cap = StrokeCap.Round)) }
        drawPath(camino, s.en2(a, P.CABO_OSC, p, 0f, -0.1f, ff, 1f), style = Stroke((grueso + 0.6f) * U, cap = StrokeCap.Round))
        drawPath(camino, s.en2(a, P.CABO, p, 0.2f, 0.2f, ff, 1f), style = Stroke((grueso - 0.4f) * U, cap = StrokeCap.Round))
        drawPath(camino, s.en2(a, P.CABO_OSC, p, -0.2f, -0.2f, ff, 1f).copy(alpha = 0.8f),
            style = Stroke((grueso - 0.4f) * U, pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.7f * U, 1.6f * U))))
    }

    /** El tintero de cuerno, de pie en la tapa a la izquierda, con la tinta y la pluma de ave que se recuesta hacia el forro. */
    fun DrawScope.tintero(s: SitioLibretaPirata, a: AireLibretaPirata) {
        val U = s.U
        val o = s.tintero
        if (a.oscuro) mancha(o + Offset(-11f * U, -1f * U), 13f * U, a.sombra(0.55f))
        else for (k in 3 downTo 1) drawOval(a.sombra(0.1f), o + Offset(-2f * U, -1.2f * U - 0.6f * U * k), Size((8f + 4f * k) * U, (2f + 1.2f * k) * U))
        val alto = 13f * U
        val cuerpo = Path().apply {
            moveTo(o.x - 5.6f * U, o.y - 0.8f * U); lineTo(o.x - 4.4f * U, o.y - alto); lineTo(o.x + 4.4f * U, o.y - alto); lineTo(o.x + 5.6f * U, o.y - 0.8f * U)
            quadraticTo(o.x, o.y + 1.6f * U, o.x - 5.6f * U, o.y - 0.8f * U); close()
        }
        drawPath(cuerpo, Brush.horizontalGradient(listOf(s.en2(a, P.CUERNO, o, 0.6f, -0.3f, 0.6f, 1.2f), s.en2(a, P.CUERNO, o, 0.1f, 0f, 0.8f, 0.6f), s.en2(a, P.CUERNO_OSC, o, -0.3f, 0.3f, 1f, 0f)), o.x - 5.6f * U, o.x + 5.6f * U))
        clipPath(cuerpo) {
            for (k in 0 until 4) {
                val y = o.y - alto * (0.2f + 0.2f * k)
                drawLine(s.en(a, P.CUERNO_OSC, o, 0f).copy(alpha = 0.35f), Offset(o.x - 6f * U, y), Offset(o.x + 6f * U, y + 0.8f * U), 0.6f * U)
            }
        }
        drawOval(s.en(a, P.CUERNO_OSC, o, 0.2f), Offset(o.x - 4.4f * U, o.y - alto - 1.4f * U), Size(8.8f * U, 2.8f * U))
        drawOval(P.TINTA, Offset(o.x - 3.4f * U, o.y - alto - 0.9f * U), Size(6.8f * U, 1.8f * U))
        // La pluma: el cañón y las barbas, recostada hacia la izquierda.
        val raiz = o + Offset(0.6f * U, -alto - 0.2f * U)
        val punta = o + Offset(-17f * U, -alto - 40f * U)
        val eje = punta - raiz
        val nrm = Offset(-eje.y, eje.x) / eje.getDistance()
        val barbas = Path().apply {
            val b0 = raiz + eje * 0.3f
            moveTo(b0.x, b0.y)
            val q1 = raiz + eje * 0.62f + nrm * (5.5f * U); val q2 = raiz + eje * 0.9f + nrm * (3f * U)
            cubicTo(q1.x, q1.y, q2.x, q2.y, punta.x, punta.y)
            val r1 = raiz + eje * 0.8f - nrm * (2.2f * U); val r2 = raiz + eje * 0.5f - nrm * (2.4f * U)
            cubicTo(r1.x, r1.y, r2.x, r2.y, b0.x, b0.y); close()
        }
        val pm = raiz + eje * 0.6f
        if (!a.oscuro) translate(7f * U, 3.5f * U) { drawPath(barbas, a.sombra(0.12f)) }
        drawPath(barbas, Brush.linearGradient(listOf(s.en2(a, mezcla(P.LONA, P.PELTRE, 0.25f), pm, 0.5f, -0.1f, 0.6f, 1.3f), s.en2(a, mezcla(P.LONA, P.PELTRE, 0.6f), punta, 0f, -0.2f, 0.5f, 1f)), raiz, punta))
        clipPath(barbas) {
            for (k in 0 until 7) {
                val q = raiz + eje * (0.35f + 0.09f * k)
                drawLine(a.sombra(0.22f), q, q + nrm * (6f * U) + eje * 0.06f, 0.4f * U)
            }
        }
        drawLine(s.en(a, P.LONA, pm, 0.3f), raiz, punta, 0.8f * U, StrokeCap.Round)
        if (a.oscuro) {
            // Del lado de la luna, un filo frío para que se lean en lo hondo.
            val frio = P.LUNA.copy(alpha = 0.55f)
            drawLine(frio, Offset(o.x - 5.4f * U, o.y - 1.5f * U), Offset(o.x - 4.3f * U, o.y - alto + 0.5f * U), 0.7f * U)
            drawPath(barbas, P.LUNA.copy(alpha = 0.3f), style = Stroke(0.5f * U))
        }
    }

    /**
     * El farol de asta de pie en la tapa del cofre, a la derecha: el pie de peltre, los cristales de asta entre sus montantes, la
     * vela adentro, el sombrerete con sus respiraderos y la argolla. De noche arde: la asta se enciende de ámbar alrededor de la
     * llama y los respiraderos dejan salir puntos de luz.
     */
    fun DrawScope.farol(s: SitioLibretaPirata, a: AireLibretaPirata) {
        val U = s.U
        val x = s.farolX; val pie = s.farolPie
        val ll = s.llama
        val p = Offset(x, pie - 20f * U)
        if (!a.oscuro) {
            // De día deja su sombra en el forro, a la derecha, y en la tapa.
            val silueta = Path().apply {
                moveTo(x - 13f * U, pie); lineTo(x - 13f * U, pie - 46f * U); lineTo(x - 5f * U, pie - 60f * U); lineTo(x + 5f * U, pie - 60f * U)
                lineTo(x + 13f * U, pie - 46f * U); lineTo(x + 13f * U, pie); close()
            }
            for (k in 5 downTo 1) translate(1.8f * U * k, 0.9f * U * k) { drawPath(silueta, a.sombra(0.05f)) }
            for (k in 3 downTo 1) drawOval(a.sombra(0.1f), Offset(x - 8f * U, pie - 2f * U - 0.5f * U * k), Size((22f + 4f * k) * U, (3f + 1f * k) * U))
        } else {
            drawCircle(Brush.radialGradient(listOf(P.LLAMA.copy(alpha = 0.3f), P.LLAMA.copy(alpha = 0.1f), Color.Transparent), ll, 40f * U), 40f * U, ll)
        }
        // El pie: un tambor de peltre con su cara de arriba.
        val base = Rect(x - 13f * U, pie - 8f * U, x + 13f * U, pie)
        drawRect(Brush.horizontalGradient(listOf(s.en2(a, P.PELTRE, p, 0.5f, 0.6f, 1.3f, 0f), s.en2(a, P.PELTRE, p, 0f, 0.3f, 1.2f, 0f), s.en2(a, P.PELTRE, p, -0.5f, 0.1f, 1f, 0f)), base.left, base.right), base.topLeft, base.size)
        drawOval(s.en2(a, P.PELTRE, p, -0.4f, 0f, 0.9f, 0f), Offset(base.left, pie - 2.4f * U), Size(base.width, 4.8f * U))
        drawRect(Brush.horizontalGradient(listOf(s.en2(a, P.PELTRE, p, 0.5f, 0.6f, 1.3f, 0f), s.en2(a, P.PELTRE, p, -0.5f, 0.1f, 1f, 0f)), base.left, base.right), Offset(base.left, pie - 2.4f * U), Size(base.width, 2.4f * U))
        drawOval(s.en2(a, P.PELTRE, p, 0.7f, 0.9f, 1.4f, 0f), Offset(base.left, base.top - 2.4f * U), Size(base.width, 4.8f * U))
        // Los cristales de asta: el de delante y los dos de los lados, más angostos.
        val y0 = pie - 44f * U; val y1 = base.top - 1f * U
        val xs = floatArrayOf(x - 12f * U, x - 7f * U, x + 7f * U, x + 12f * U)
        for (i in 0 until 3) {
            val r = Rect(xs[i], y0, xs[i + 1], y1)
            val asta = if (a.oscuro) Brush.radialGradient(listOf(P.FUEGO, P.LLAMA, mezcla(P.AMBAR, P.CUERNO_OSC, 0.35f + 0.25f * (if (i == 1) 0f else 1f))), ll + Offset(0f, 2f * U), 22f * U)
            else Brush.verticalGradient(listOf(s.en(a, mezcla(P.CUERNO, P.LONA, 0.35f), r.center, if (i == 0) 0.4f else if (i == 1) 0.15f else -0.25f),
                s.en(a, mezcla(P.CUERNO, P.CUERNO_OSC, 0.3f), r.center, if (i == 0) 0.2f else if (i == 1) 0f else -0.4f)), y0, y1)
            drawRect(asta, r.topLeft, r.size)
        }
        val vidrio = Rect(xs[0], y0, xs[3], y1)
        clipRect(vidrio.left, vidrio.top, vidrio.right, vidrio.bottom) {
            // Las vetas de la asta, y la vela adentro (de día se adivina; de noche, la llama la vuelve un resplandor).
            for (k in 0 until 6) drawLine((if (a.oscuro) P.AMBAR else P.CUERNO_OSC).copy(alpha = if (a.oscuro) 0.25f else 0.22f), Offset(vidrio.left + vidrio.width * (0.1f + 0.16f * k), y0), Offset(vidrio.left + vidrio.width * (0.14f + 0.15f * k), y1), (0.6f + 0.8f * azar(7130, k)) * U)
            if (a.oscuro) {
                drawOval(P.FUEGO.copy(alpha = 0.95f), Offset(ll.x - 2.4f * U, ll.y - 5.5f * U), Size(4.8f * U, 9f * U))
                drawRect(P.FUEGO.copy(alpha = 0.5f), Offset(x - 2.6f * U, ll.y + 3.5f * U), Size(5.2f * U, y1 - ll.y - 3.5f * U))
            } else {
                drawRect(P.LONA.copy(alpha = 0.35f), Offset(x - 2.6f * U, ll.y + 1f * U), Size(5.2f * U, y1 - ll.y - 1f * U))
                drawLine(P.TINTA.copy(alpha = 0.4f), Offset(x, ll.y + 1f * U), Offset(x, ll.y - 1.4f * U), 0.6f * U)
            }
        }
        // Los montantes y los aros de peltre.
        val metal = s.en2(a, P.PELTRE, p, 0.1f, -0.35f, 0.3f, 0f)
        xs.forEachIndexed { i, mx -> drawLine(metal, Offset(mx, y0 - 1f * U), Offset(mx, y1 + 1f * U), (if (i == 0 || i == 3) 2f else 1.5f) * U) }
        drawRect(metal, Offset(xs[0] - 1f * U, y0 - 2.6f * U), Size(xs[3] - xs[0] + 2f * U, 3f * U))
        drawRect(metal, Offset(xs[0] - 1f * U, (y0 + y1) / 2f + 7f * U), Size(xs[3] - xs[0] + 2f * U, 1.2f * U))
        drawRect(metal, Offset(xs[0] - 1f * U, y1 - 1f * U), Size(xs[3] - xs[0] + 2f * U, 2f * U))
        // El sombrerete: un cono de peltre con sus respiraderos, la chimenea y la argolla.
        val sb = y0 - 2.6f * U
        val cono = poligonoLibretaPirata(Offset(x - 14f * U, sb), Offset(x + 14f * U, sb), Offset(x + 5f * U, sb - 13f * U), Offset(x - 5f * U, sb - 13f * U))
        drawPath(cono, Brush.horizontalGradient(listOf(s.en2(a, P.PELTRE, p, 0.6f, -0.2f, 0.4f, 0.4f), s.en2(a, P.PELTRE, p, 0f, -0.45f, 0.3f, 0f), s.en2(a, P.PELTRE, p, -0.5f, -0.5f, 0.3f, 0f)), x - 14f * U, x + 14f * U))
        for (k in 0 until 5) {
            val q = Offset(x + (k - 2) * 3.6f * U, sb - 5.5f * U)
            drawCircle(if (a.oscuro) P.FUEGO.copy(alpha = 0.9f) else a.sombra(0.7f), 0.75f * U, q)
        }
        drawRect(s.en2(a, P.PELTRE, p, 0f, -0.4f, 0.3f, 0f), Offset(x - 3f * U, sb - 17f * U), Size(6f * U, 4f * U))
        drawCircle(s.en2(a, P.PELTRE, p, 0.2f, -0.3f, 0.3f, 0f), 4f * U, Offset(x, sb - 21f * U), style = Stroke(1.3f * U))
        drawPath(cono, a.sombra(0.4f), style = Stroke(0.5f * U))
    }

    /**
     * El carretel de la corredera, de pie en el plan a la derecha del cofre: el eje con sus dos puños, el carrete con la línea
     * enrollada y sus marcas de nudos, y la barquilla de madera con su plomo, tirada en el plan con la línea que va a ella.
     */
    fun DrawScope.carretel(s: SitioLibretaPirata, a: AireLibretaPirata) {
        val U = s.U
        val o = s.carretel
        if (o.x - 30f * U > s.w) return
        val p = o + Offset(0f, -30f * U)
        // Su sombra en el plan: de día, a la derecha; de noche el farol, arriba a la izquierda, la tira a la derecha y más larga.
        val sd = if (a.oscuro) Offset(14f * U, 1.4f * U) else Offset(9f * U, 1f * U)
        for (k in 3 downTo 1) drawOval(a.sombra(if (a.oscuro) 0.16f else 0.11f), Offset(o.x - 10f * U - 2f * U * k + sd.x, o.y - 2f * U - 1f * U * k + sd.y), Size((20f + 4f * k + sd.x / U) * U, (4f + 2f * k) * U))
        // La barquilla: un cuarto de círculo de madera, tendido, con su plomo en el arco y sus tres patas de gallo.
        val b = Offset(o.x - 22f * U, o.y + 11f * U)
        val barq = Path().apply {
            moveTo(b.x, b.y); lineTo(b.x + 15f * U, b.y + 1f * U)
            quadraticTo(b.x + 13f * U, b.y - 6f * U, b.x + 2f * U, b.y - 7.5f * U); close()
        }
        translate(1.5f * U, 1f * U) { drawPath(barq, a.sombra(0.4f)) }
        drawPath(barq, s.en(a, P.ROBLE_LUZ, b, 0.5f))
        val plomo = Path().apply { moveTo(b.x + 15f * U, b.y + 1f * U); quadraticTo(b.x + 13f * U, b.y - 6f * U, b.x + 2f * U, b.y - 7.5f * U) }
        drawPath(plomo, s.en(a, P.HIERRO, b, 0.2f), style = Stroke(1.6f * U))
        drawPath(barq, a.sombra(0.4f), style = Stroke(0.5f * U))
        val nudo = b + Offset(7f * U, -14f * U)
        val patas = Path().apply {
            moveTo(b.x, b.y); lineTo(nudo.x, nudo.y); moveTo(b.x + 15f * U, b.y + 1f * U); lineTo(nudo.x, nudo.y)
            moveTo(b.x + 2f * U, b.y - 7.5f * U); lineTo(nudo.x, nudo.y)
        }
        drawPath(patas, s.en(a, P.CABO_OSC, b, 0f), style = Stroke(0.6f * U))
        val linea = Path().apply { moveTo(nudo.x, nudo.y); quadraticTo(nudo.x + 6f * U, nudo.y - 2f * U, o.x - 11f * U, o.y - 22f * U) }
        drawPath(linea, s.en(a, P.CABO, b, 0.2f), style = Stroke(0.9f * U))
        // El eje con los puños de abajo y de arriba.
        val eje = s.en2(a, P.ROBLE_LUZ, p, 0.2f, 0.4f)
        drawRoundRect(Brush.horizontalGradient(listOf(s.en2(a, P.ROBLE_LUZ, p, 0.5f, 0.8f), eje, s.en2(a, P.ROBLE, p, -0.4f, -0.2f)), o.x - 2.8f * U, o.x + 2.8f * U),
            Offset(o.x - 2.8f * U, o.y - 16f * U), Size(5.6f * U, 16f * U), CornerRadius(2f * U))
        drawRoundRect(Brush.horizontalGradient(listOf(s.en2(a, P.ROBLE_LUZ, p, 0.5f, 0.8f), eje, s.en2(a, P.ROBLE, p, -0.4f, -0.2f)), o.x - 2.8f * U, o.x + 2.8f * U),
            Offset(o.x - 2.8f * U, o.y - 70f * U), Size(5.6f * U, 18f * U), CornerRadius(2.4f * U))
        drawRect(eje, Offset(o.x - 1.6f * U, o.y - 54f * U), Size(3.2f * U, 40f * U))
        // El carrete: la línea enrollada entre las dos alas, con las marcas de los nudos.
        val ya = o.y - 46f * U; val yb = o.y - 18f * U
        val ancho = 15f * U
        drawOval(s.en2(a, P.ROBLE, p, -0.2f, 0f), Offset(o.x - 17f * U, yb - 3f * U), Size(34f * U, 7f * U))
        val rollo = Rect(o.x - ancho, ya, o.x + ancho, yb)
        drawRect(Brush.horizontalGradient(listOf(s.en2(a, P.CABO, p, 0.5f, 0.7f), s.en2(a, P.CABO, p, 0.1f, 0.2f), s.en2(a, P.CABO_OSC, p, -0.3f, -0.3f)), rollo.left, rollo.right), rollo.topLeft, rollo.size)
        var y = ya + 1.4f * U
        while (y < yb) { drawLine(s.en(a, P.CABO_OSC, p, -0.2f).copy(alpha = 0.55f), Offset(rollo.left, y), Offset(rollo.right, y + 0.6f * U), 0.5f * U); y += 1.9f * U }
        listOf(0.25f to P.LACRE, 0.55f to P.LONA, 0.8f to P.LACRE).forEach { (f, c) ->
            val q = Offset(o.x - ancho * 0.4f + ancho * 0.6f * f, ya + (yb - ya) * f)
            drawRect(s.en(a, c, q, 0.2f), Offset(q.x - 0.8f * U, q.y - 1f * U), Size(1.6f * U, 3.4f * U))
        }
        drawOval(Brush.horizontalGradient(listOf(s.en2(a, P.ROBLE_LUZ, p, 0.7f, 0.8f), s.en2(a, P.ROBLE, p, 0.2f, 0.4f)), o.x - 17f * U, o.x + 17f * U), Offset(o.x - 17f * U, ya - 3.5f * U), Size(34f * U, 7f * U))
        drawOval(a.sombra(0.4f), Offset(o.x - 17f * U, ya - 3.5f * U), Size(34f * U, 7f * U), style = Stroke(0.5f * U))
        drawCircle(eje, 2.6f * U, Offset(o.x, ya))
    }

    /** Un cabo adujado en el plan, a la izquierda: las vueltas planas, una sobre otra, y el chicote que se va hacia la escala. */
    fun DrawScope.adujada(s: SitioLibretaPirata, a: AireLibretaPirata) {
        val U = s.U
        val o = s.adujada
        if (o.x + 30f * U < 0f) return
        val sd = if (a.oscuro) Offset(-3f * U, 1.5f * U) else Offset(4f * U, 2f * U)
        for (k in 3 downTo 1) drawOval(a.sombra(0.12f), Offset(o.x - 22f * U - 1.2f * U * k + sd.x, o.y - 8.6f * U - 0.6f * U * k + sd.y), Size((44f + 2.4f * k) * U, (17.2f + 1.2f * k) * U))
        val chicote = Path().apply { moveTo(o.x - 22f * U, o.y + 3f * U); cubicTo(o.x - 40f * U, o.y + 12f * U, o.x - 56f * U, o.y + 2f * U, o.x - 84f * U, o.y + 9f * U) }
        cabo(s, a, chicote, o, 2.8f, sd * 0.4f)
        var r = 23f
        while (r > 4f) {
            val anillo = Path().apply { addOval(Rect(o.x - r * U, o.y - r * 0.4f * U, o.x + r * U, o.y + r * 0.4f * U)) }
            cabo(s, a, anillo, o + Offset(0f, -r * 0.4f * U), 2.8f, Offset(0.3f, 0.9f) * U)
            r -= 4.4f
        }
        drawOval(a.sombra(0.5f), Offset(o.x - 2.6f * U, o.y - 1.2f * U), Size(5.2f * U, 2.4f * U))
    }
}
