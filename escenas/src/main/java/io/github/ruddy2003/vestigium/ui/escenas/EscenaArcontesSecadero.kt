package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.EscenaArcontes.Tendido
import io.github.ruddy2003.vestigium.ui.escenas.LuzArcontes.punto
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.cerrado
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.porPuntos
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.suave
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.vidas.Azar

/**
 * El secadero: los cañizos (esteras de cañas sobre palos con horquilla, inclinadas hacia quien mira para que se vea el
 * pescado abierto en filas, y su sombra a rayas), el cobertizo de las ánforas en tres cuartos con su tejado, sus gaviotas
 * y el nicho de la lámpara, las ánforas clavadas en la arena, el camino de las caravanas con los burros cargados de 13 a
 * 17 h y la red tendida a secar entre dos palos altos, que vela el Arbel.
 */
internal object SecaderoArcontes {
    /** Un cañizo: las cuatro esquinas de la estera (delante izquierda, delante derecha, fondo derecha, fondo izquierda) y la y de los pies. */
    class Canizo(val f0: Offset, val f1: Offset, val b1: Offset, val b0: Offset, val pieFrente: Float, val pieFondo: Float, val patas: Int)

    val CERCA = Canizo(Offset(-14f, 213f), Offset(124f, 206f), Offset(110f, 174f), Offset(-14f, 179f), 252f, 224f, 3)
    val LEJOS = listOf(
        Canizo(Offset(104f, 188.5f), Offset(156f, 184.5f), Offset(151f, 174.5f), Offset(106f, 177f), 203f, 193f, 2),
        Canizo(Offset(28f, 171f), Offset(80f, 168f), Offset(79f, 161.5f), Offset(32f, 163.5f), 180f, 172f, 2),
    )

    /** El punto de la estera a [s] de largo (0 izquierda, 1 derecha) y [t] de fondo (0 delante, 1 al fondo). */
    private fun Canizo.en(s: Float, t: Float): Offset {
        val a = Offset(f0.x + (f1.x - f0.x) * s, f0.y + (f1.y - f0.y) * s); val b = Offset(b0.x + (b1.x - b0.x) * s, b0.y + (b1.y - b0.y) * s)
        return Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
    }

    /** El pie (en el suelo) que hay debajo del punto [s], [t] de la estera. */
    private fun Canizo.pie(s: Float, t: Float): Offset { val q = en(s, t); return Offset(q.x, pieFrente + (pieFondo - pieFrente) * t) }

    // ---------------------------------------------------------------- Los cañizos

    fun DrawScope.canizoCerca(v: VistaArcontes) = canizo(v, CERCA, v.azar("canizo", 0))

    fun DrawScope.canizosLejos(v: VistaArcontes) { for ((i, c) in LEJOS.withIndex()) canizo(v, c, v.azar("canizo", i + 1)) }

    private fun DrawScope.canizo(v: VistaArcontes, c: Canizo, az: Azar) {
        val p = v.pincel((c.f0.x + c.f1.x) / 2f, c.pieFrente); val lejos = v.lejos(c.pieFrente)
        val arrancado = EscenaArcontes.canizosArrancados(v.m) && c === CERCA
        patas(c, p, lejos, delante = false)
        val estera = cerrado(listOf(c.f0, c.f1, c.b1, c.b0))
        drawPath(estera, p.arriba(ColorArcontes.CANA, lejos))
        clipPath(estera) {
            for (j in 0..34) { val s = j / 34f; drawLine(p.sombra(ColorArcontes.CANA, lejos).a(0.45f), c.en(s, 0f), c.en(s, 1f), 0.5f) }
            if (EscenaArcontes.canizosTapados(v.m)) tapado(c, p, lejos) else pescado(v, c, p, lejos, az, if (arrancado) 0.3f else 1f)
        }
        drawLine(p.frente(lerp(ColorArcontes.CANA, ColorArcontes.TIERRA, 0.4f), lejos), c.f0, c.f1, 1.4f)    // el larguero de delante
        if (arrancado) roto(c, p, lejos)
        patas(c, p, lejos, delante = true)
        if (v.noche > 0.4f) drawLine(ColorArcontes.LUNA.a(0.3f * v.frio), c.f0, c.f1, 0.6f)
    }

    /** Los palos con horquilla: los de atrás asoman bajo la estera; los de delante, enteros, con su horquilla abrazando el larguero. */
    private fun DrawScope.patas(c: Canizo, p: Pincel, lejos: Float, delante: Boolean) {
        val madera = lerp(ColorArcontes.TIERRA, ColorArcontes.CEDRO, 0.3f)
        val n = c.patas
        for (i in 0 until n) {
            val s = (0.05f + 0.9f * i / (n - 1).coerceAtLeast(1)).coerceIn(0f, 1f)
            val t = if (delante) 0f else 1f
            val arriba = c.en(s, t); val abajo = c.pie(s, t)
            val ancho = if (delante) 2.2f * (1f - lejos * 0.6f) else 1.4f
            drawLine(if (delante) p.lado(madera, lejos, alReves = true) else p.sombra(madera, lejos), arriba + Offset(0f, -1.5f), abajo, ancho, StrokeCap.Round)
            if (delante) {
                drawLine(p.luz(madera, lejos), arriba + Offset(-0.6f, 0f), arriba + Offset(-2.4f, -3.4f), 1f, StrokeCap.Round)
                drawLine(p.medio(madera, lejos), arriba + Offset(0.6f, 0f), arriba + Offset(2.2f, -3.6f), 1f, StrokeCap.Round)
            }
        }
    }

    /**
     * El pescado abierto en filas sobre la estera: cada uno, un huso plateado con su espina oscura; cuántos, por el arco del
     * secadero. No son pegatinas: cada uno con su tamaño, su giro y su brillo.
     */
    private fun DrawScope.pescado(v: VistaArcontes, c: Canizo, p: Pincel, lejos: Float, az: Azar, merma: Float) {
        val lleno = EscenaArcontes.secadero(v.m) * merma
        val filas = 5
        val brillo = lerp(p.luz(ColorArcontes.PEZ, lejos), ColorArcontes.LUNA, 0.6f * v.noche * v.frio)
        for (f in 0 until filas) {
            val t = 0.12f + 0.78f * f / (filas - 1)
            val largo = (c.f1.x - c.f0.x) * (1f - 0.1f * t)
            val cuantos = (largo / 6.2f).toInt()
            for (i in 0 until cuantos) {
                if (az.real() > lleno) continue
                val s = (i + 0.5f + az.entre(-0.15f, 0.15f)) / cuantos
                val q = c.en(s, t); val w = (3.4f - 0.9f * t) * az.entre(0.85f, 1.15f) * (1f - 0.4f * lejos); val h = w * 0.36f
                val giro = az.entre(-0.25f, 0.25f)
                val pez = cerrado(listOf(q + Offset(-w, giro * w), q + Offset(0f, -h), q + Offset(w, -giro * w), q + Offset(0f, h)))
                drawPath(pez, p.medio(ColorArcontes.PEZ, lejos))
                drawPath(cerrado(listOf(q + Offset(-w, giro * w), q + Offset(0f, -h), q + Offset(w * 0.6f, -giro * w * 0.6f))), brillo.a(0.85f))
                drawLine(p.sombra(lerp(ColorArcontes.PEZ, ColorArcontes.BARRO, 0.5f), lejos).a(0.8f), q + Offset(-w * 0.8f, giro * w * 0.8f), q + Offset(w * 0.8f, -giro * w * 0.8f), 0.4f)
            }
        }
    }

    /** Con lluvia, de luto o sin él: las esteras tapando el pescado. */
    private fun DrawScope.tapado(c: Canizo, p: Pincel, lejos: Float) {
        val tapa = cerrado(listOf(c.en(0f, -0.05f), c.en(1f, -0.06f), c.en(0.98f, 1f), c.en(0f, 1f)))
        val color = lerp(ColorArcontes.CANA, ColorArcontes.TIERRA, 0.45f)
        drawPath(tapa, p.arriba(color, lejos))
        for (j in 0..9) { val t = j / 9f; drawLine(p.sombra(color, lejos).a(0.5f), c.en(0f, t), c.en(1f, t), 0.6f) }
    }

    /** El cañizo arrancado por la tormenta de 2030: un trozo de estera colgando del larguero, roto. */
    private fun DrawScope.roto(c: Canizo, p: Pincel, lejos: Float) {
        val a = c.en(0.55f, 0f); val b = c.en(0.85f, 0f)
        val colgado = cerrado(listOf(a, b, b + Offset(4f, 22f), a + Offset(-3f, 26f)))
        drawPath(colgado, p.frente(ColorArcontes.CANA, lejos))
        for (j in 0..6) { val k = j / 6f; drawLine(p.sombra(ColorArcontes.CANA, lejos).a(0.6f), Offset(a.x + (b.x - a.x) * k, a.y), Offset(a.x + (b.x - a.x) * k + (-3f + 7f * k), a.y + 24f), 0.5f) }
    }

    // ---------------------------------------------------------------- El cobertizo

    private val A = Offset(84f, 166f); private val B = Offset(142f, 161f); private val FUGA = Offset(14f, -8.5f)
    private const val ALERO = 25f; private const val CUMBRE = 31f

    fun DrawScope.cobertizo(v: VistaArcontes) {
        val p = v.pincel(110f, 164f); val lejos = v.lejos(164f)
        val d = B + FUGA
        // La pared del fondo (en sombra) y las ánforas tumbadas en filas, dentro.
        drawPath(cerrado(listOf(A + FUGA, d, d + Offset(0f, -CUMBRE), A + FUGA + Offset(0f, -CUMBRE))), p.sombra(ColorArcontes.ADOBE, lejos))
        drawPath(cerrado(listOf(A, B, B + Offset(0f, -ALERO), A + Offset(0f, -ALERO))), lerp(p.sombra(ColorArcontes.ADOBE, lejos), ColorArcontes.BREA, 0.45f).a(0.85f))
        anforas(v, p, lejos)
        // La pared del lado, la que mira al lago, con el nicho de la lámpara.
        drawPath(cerrado(listOf(B, d, d + Offset(0f, -CUMBRE), B + Offset(0f, -ALERO))), p.lado(ColorArcontes.ADOBE, lejos))
        drawRect(lerp(ColorArcontes.BREA, ColorArcontes.ADOBE, 0.2f), Offset(147.5f, 145f), Size(3f, 3.4f))
        for (x in listOf(A, Offset((A.x + B.x) / 2f, (A.y + B.y) / 2f), B)) drawLine(p.lado(ColorArcontes.CEDRO, lejos, alReves = true), x, x + Offset(0f, -ALERO), 2f)
        tejado(v, p, lejos)
        if (v.r.dia > 0.4f && v.clima != io.github.ruddy2003.vestigium.vidas.Clima.TORMENTA) gaviotas(v, p, lejos)
        clavadas(p, lejos)
        burros(v)
    }

    /** Las ánforas tumbadas en filas bajo el tejado: bocas y panzas, cada una un poco distinta. */
    private fun DrawScope.anforas(v: VistaArcontes, p: Pincel, lejos: Float) {
        val az = Azar(5150L)
        for (fila in 0 until 3) for (i in 0 until 9) {
            val x = A.x + 4f + i * 6.1f + fila * 1.2f + az.entre(-0.6f, 0.6f); val y = A.y - 2.5f - fila * 4.6f - i * 0.5f
            drawOval(p.lado(ColorArcontes.BARRO, lejos, alReves = true), Offset(x - 2.8f, y - 2.1f), Size(5.6f, 4.2f))
            drawOval(p.luz(lerp(ColorArcontes.BARRO, ColorArcontes.CALIZA, 0.4f), lejos).a(0.7f), Offset(x - 1.8f, y - 1.9f), Size(2.4f, 1.6f))
            drawCircle(lerp(ColorArcontes.BREA, ColorArcontes.BARRO, 0.3f), 0.7f, Offset(x + 2.1f, y))
        }
    }

    /** El tejado de tejas, de una sola agua; con el granizo de 2028, con huecos de tejas rotas. */
    private fun DrawScope.tejado(v: VistaArcontes, p: Pincel, lejos: Float) {
        val a = A + Offset(-3f, -ALERO); val b = B + Offset(3f, -ALERO); val c = B + FUGA + Offset(3f, -CUMBRE - 1f); val d = A + FUGA + Offset(-3f, -CUMBRE - 1f)
        drawPath(cerrado(listOf(a, b, c, d)), p.arriba(ColorArcontes.TEJA, lejos))
        for (j in 0..12) {
            val s = j / 12f
            drawLine(p.sombra(ColorArcontes.TEJA, lejos).a(0.6f), Offset(a.x + (b.x - a.x) * s, a.y + (b.y - a.y) * s), Offset(d.x + (c.x - d.x) * s, d.y + (c.y - d.y) * s), 0.6f)
        }
        drawLine(p.frente(ColorArcontes.TEJA, lejos), a, b, 1.6f, StrokeCap.Round)
        if (EscenaArcontes.tejasRotas(v.m)) for (q in listOf(0.3f, 0.36f, 0.7f, 0.55f)) {
            val c0 = Offset(a.x + (b.x - a.x) * q + 3f, a.y + (b.y - a.y) * q - 3f)
            drawPath(cerrado(listOf(c0, c0 + Offset(4f, -0.4f), c0 + Offset(5f, -3f), c0 + Offset(1f, -2.8f))), lerp(ColorArcontes.BREA, ColorArcontes.ADOBE, 0.2f))
        }
    }

    /** Las gaviotas posadas en la cumbre del tejado, de día. */
    private fun DrawScope.gaviotas(v: VistaArcontes, p: Pincel, lejos: Float) {
        val cuantas = if (EscenaArcontes.secadero(v.m) > 0.6f) 4 else 2
        for (i in 0 until cuantas) {
            val q = A + FUGA + Offset(10f + 12.5f * i, -CUMBRE - 2.6f - i * 0.4f)
            val m = if (i % 2 == 0) 1f else -1f
            drawOval(p.luz(ColorArcontes.SAL, lejos), Offset(q.x - 2.2f, q.y - 1.2f), Size(4.4f, 2.4f))
            drawCircle(p.luz(ColorArcontes.SAL, lejos), 0.9f, q + Offset(2f * m, -1.4f))
            drawLine(p.sombra(ColorArcontes.PLOMO, lejos), q + Offset(-0.5f * m, -0.7f), q + Offset(-2.8f * m, -0.2f), 0.9f)
        }
    }

    /** Las ánforas clavadas en la arena delante del cobertizo, tapadas con barro. */
    private fun DrawScope.clavadas(p: Pincel, lejos: Float) {
        for (i in 0 until 6) {
            val q = Offset(90f + i * 9f, 172.5f - i * 0.8f + (i % 2) * 1.3f)
            drawPath(cerrado(listOf(q + Offset(-2.2f, 0f), q + Offset(-1.8f, -3.2f), q + Offset(-0.8f, -4.4f), q + Offset(0.8f, -4.4f), q + Offset(1.8f, -3.2f), q + Offset(2.2f, 0f))),
                p.lado(ColorArcontes.BARRO, lejos, alReves = true))
            drawOval(p.arriba(lerp(ColorArcontes.BARRO, ColorArcontes.TIERRA, 0.5f), lejos), Offset(q.x - 1.1f, q.y - 5f), Size(2.2f, 1.2f))
        }
    }

    /** Los burros cargados de ánforas en sus serones, camino del pueblo (de 13 a 17 h). Sin nadie que los lleve. */
    private fun DrawScope.burros(v: VistaArcontes) {
        val n = EscenaArcontes.burros(v.m)
        for (i in 0 until n) {
            val pie = listOf(Offset(150f, 163f), Offset(156.5f, 153.5f), Offset(161f, 145.5f))[i]
            val p = v.pincel(pie.x, pie.y); val lejos = v.lejos(pie.y); val k = v.k(pie.y) / 10f
            val pelo = lerp(ColorArcontes.TIERRA, ColorArcontes.PLOMO, 0.35f)
            val cuerpo = Offset(pie.x, pie.y - 7f * k)
            for (dx in listOf(-3.2f, -2.2f, 2.4f, 3.2f)) drawLine(p.sombra(pelo, lejos), cuerpo + Offset(dx * k, 1f * k), Offset(pie.x + dx * k, pie.y), 0.9f * k)
            drawOval(p.lado(pelo, lejos, alReves = true), Offset(cuerpo.x - 4.6f * k, cuerpo.y - 2.4f * k), Size(9.2f * k, 4.6f * k))
            drawLine(p.medio(pelo, lejos), cuerpo + Offset(4f * k, -1f * k), cuerpo + Offset(6.2f * k, -3.6f * k), 2f * k, StrokeCap.Round)
            drawLine(p.medio(pelo, lejos), cuerpo + Offset(6f * k, -3.4f * k), cuerpo + Offset(6.4f * k, -6f * k), 0.6f * k, StrokeCap.Round)
            drawOval(p.lado(ColorArcontes.CANA, lejos), Offset(cuerpo.x - 3f * k, cuerpo.y - 0.6f * k), Size(4.4f * k, 4f * k))
            drawOval(p.luz(ColorArcontes.BARRO, lejos), Offset(cuerpo.x - 2.2f * k, cuerpo.y - 4.6f * k), Size(2.4f * k, 4.2f * k))
        }
    }

    // ---------------------------------------------------------------- La red

    /**
     * La red de lino colgada a secar entre los dos palos de la izquierda: la relinga de arriba con sus corchos, que se comba;
     * el borde de abajo en festones, con sus plomos; la malla en rombos, que deja ver la ladera del Arbel (la pared y sus
     * cuevas quedan libres); unos pliegues; un remiendo y un roto. Enmarca el cuadro por la izquierda.
     */
    fun DrawScope.red(v: VistaArcontes) {
        val p = v.pincel(40f, 230f); val lejos = 0f
        val p1 = SitioArcontes.PALO_RED_1; val p2 = SitioArcontes.PALO_RED_2
        val madera = lerp(ColorArcontes.TIERRA, ColorArcontes.CEDRO, 0.25f)
        drawLine(p.lado(madera, lejos, alReves = true), p2, SitioArcontes.PIE_RED_2, 2.6f, StrokeCap.Round)
        // Del palo alto al bajo, la relinga se comba (lo más bajo, cerca del palo bajo) y pasa bajo la banderita.
        val arriba = listOf(p2 + Offset(0f, 4f), Offset(18f, 70f), Offset(34f, 63f), Offset(50f, 51f), Offset(62f, 38.5f), p1 + Offset(0f, 4f))
        val abajo = listOf(Offset(71f, 112f), Offset(62f, 121f), Offset(52f, 118f), Offset(40f, 130f), Offset(28f, 124f), Offset(16f, 133f), Offset(4f, 126f))
        val forma = Path().apply { moveTo(arriba[0].x, arriba[0].y); porPuntos(arriba); lineTo(abajo[0].x, abajo[0].y); porPuntos(abajo); close() }
        val hilo = lerp(p.medio(ColorArcontes.LINO), ColorArcontes.LUNA, 0.4f * v.noche * v.frio)
        val roto = Path().apply { addOval(androidx.compose.ui.geometry.Rect(Offset(22f, 86f), 5f)) }
        clipPath(forma) {
            clipPath(roto, androidx.compose.ui.graphics.ClipOp.Difference) { drawPath(malla(), hilo.a(0.4f), style = Stroke(0.4f)) }
            // Los pliegues: donde la red se junta, más hilo y más oscuro; entre medias, el lino al sol.
            for (q in listOf(9f, 29f, 47f, 63f)) drawLine(lerp(hilo, p.sombra(ColorArcontes.LINO), 0.5f).a(0.34f), Offset(q, 34f), Offset(q - 2f, 136f), 4.4f)
            for (q in listOf(19f, 38f, 55f)) drawLine(p.luz(ColorArcontes.LINO).a(0.12f), Offset(q, 36f), Offset(q + 1f, 134f), 4f)
            drawCircle(hilo.a(0.4f), 3.4f, Offset(52f, 70f), style = Stroke(1.5f))     // el remiendo
        }
        drawPath(suave(arriba), p.medio(lerp(ColorArcontes.LINO, ColorArcontes.TIERRA, 0.3f)), style = Stroke(1.1f))
        drawPath(suave(abajo), p.medio(lerp(ColorArcontes.LINO, ColorArcontes.TIERRA, 0.4f)).a(0.85f), style = Stroke(0.8f))
        for (i in 1..9) { val q = puntoEn(arriba, i / 10f); drawOval(p.luz(ColorArcontes.CEDRO), Offset(q.x - 1.5f, q.y - 1f), Size(3f, 2f)) }
        for (i in 1..13) { val q = puntoEn(abajo, i / 14f); drawCircle(p.medio(ColorArcontes.PLOMO), 0.9f, q) }
        drawLine(p.lado(madera, lejos, alReves = true), p1, SitioArcontes.PIE_RED_1, 3f, StrokeCap.Round)
        drawLine(p.luz(madera, lejos).a(0.6f), p1 + Offset(-0.9f, 0f), SitioArcontes.PIE_RED_1 + Offset(-0.9f, 0f), 0.8f)
    }

    /**
     * La malla de la red en un solo trazo: dos familias de hilos en diagonal, cada uno combado hacia abajo (la red cuelga),
     * para que se lea como red tendida y no como alambrada.
     */
    private fun malla(): Path = Path().apply {
        var x = -130f
        while (x < 90f) {
            for (a in listOf(Offset(x, 20f) to Offset(x + 120f, 140f), Offset(x + 120f, 20f) to Offset(x, 140f))) {
                val (de, a2) = a; val d = a2 - de
                moveTo(de.x, de.y)
                cubicTo(de.x + d.x * 0.33f, de.y + d.y * 0.33f + 7f, de.x + d.x * 0.66f, de.y + d.y * 0.66f + 7f, a2.x, a2.y)
            }
            x += 2.8f
        }
    }

    /** El punto a [s] (de 0 a 1) a lo largo de una línea de puntos. */
    private fun puntoEn(ps: List<Offset>, s: Float): Offset {
        val f = s * (ps.size - 1); val i = f.toInt().coerceIn(0, ps.size - 2); val k = f - i
        return Offset(ps[i].x + (ps[i + 1].x - ps[i].x) * k, ps[i].y + (ps[i + 1].y - ps[i].y) * k)
    }

    // ---------------------------------------------------------------- Sombras y lumbre

    /** La sombra a rayas de los cañizos (las cañas y sus huecos), la del cobertizo y las de los palos de la red. */
    fun DrawScope.sombras(v: VistaArcontes, c: Color) {
        rayas(v, CERCA, c)
        for (k in LEJOS) rayas(v, k, c)
        val r = v.r
        for ((cima, pie) in listOf(SitioArcontes.PALO_RED_1 to SitioArcontes.PIE_RED_1, SitioArcontes.PALO_RED_2 to SitioArcontes.PIE_RED_2)) {
            val h = pie.y - cima.y; val s = 1f - v.sombra.en(pie.x, pie.y)
            if (s > 0.05f) drawLine(c.a(s), pie, pie + Offset(r.ax * h * 0.5f, r.ay * h * 0.5f), 2f, StrokeCap.Round)
        }
    }

    /** Las rayas: cada caña de la estera, tumbada en el suelo por el sol, con un hueco entre caña y caña. */
    private fun DrawScope.rayas(v: VistaArcontes, k: Canizo, c: Color) {
        val r = v.r; val n = 46
        val s0 = 1f - v.sombra.en((k.f0.x + k.f1.x) / 2f, k.pieFrente); if (s0 < 0.05f) return
        fun suelo(s: Float, t: Float): Offset { val q = k.en(s, t); val pie = k.pie(s, t); val h = pie.y - q.y; return Offset(pie.x + r.ax * h, pie.y + r.ay * h) }
        for (j in 0 until n) {
            val a = j / n.toFloat(); val b = (j + 0.62f) / n
            drawPath(cerrado(listOf(suelo(a, 0f), suelo(b, 0f), suelo(b, 1f), suelo(a, 1f))), c.a(s0))
        }
    }

    /** La lámpara de barro del secadero, en su nicho del cobertizo, con su charco de luz sobre las ánforas y la arena. */
    fun DrawScope.lumbre(v: VistaArcontes) {
        val f = EscenaArcontes.lamparaDelSecadero(v.m) * v.noche
        if (f < 0.02f) return
        val q = Offset(149f, 146.4f)
        resplandor(Offset(132f, 162f), 30f, 0.35f * f, ColorArcontes.LLAMA)
        punto(q, 0.6f, f)
    }
}
