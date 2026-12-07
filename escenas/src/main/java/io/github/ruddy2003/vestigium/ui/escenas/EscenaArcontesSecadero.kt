package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.cerrado
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.porPuntos
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.suave
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar
import kotlin.math.sin

/**
 * El secadero: los cañizos, vistos a la altura de los ojos (la estera a la altura del pecho, casi de canto: se mira por
 * debajo y entre los palos hacia la playa), con sus palos de horquilla, el pescado abierto en filas encima y, colgado
 * del larguero de delante, en sartas, pez por pez; su sombra a rayas; y la red tendida a secar entre los dos palos altos
 * del cañizo de cerca, que vela el Arbel. El cobertizo de las ánforas va en [CobertizoArcontes].
 */
internal object SecaderoArcontes {
    /**
     * Un cañizo, en metros: la estera va de [x0] a [x1] y de [d0] (delante) a [d1] (el fondo), un poco inclinada hacia
     * quien mira ([z0] delante, [z1] al fondo); los palos de delante y los de atrás, en [patas] y [patasFondo] (sus x).
     */
    class Canizo(val x0: Float, val x1: Float, val d0: Float, val d1: Float, val patas: List<Float>, val patasFondo: List<Float>, val z0: Float = 1.12f, val z1: Float = 1.32f)

    /**
     * El de cerca: su palo de delante a la derecha y el de atrás a la izquierda son los de la red (los pinta [red]); además,
     * uno delante y uno atrás, nada más (los palos se leen de uno en uno). El cañizo de lejos ya no está: el de cerca, con su
     * pescado, se lee solo.
     */
    val CERCA = Canizo(-3.9f, -1.7307f, 4.4f, 5.4f, listOf(-2.5f), listOf(-1.75f))
    val LEJOS = emptyList<Canizo>()

    /** El punto de la estera a [s] de largo (0 izquierda, 1 derecha) y [t] de fondo (0 delante, 1 al fondo). */
    private fun Canizo.sobre(s: Float, t: Float, mas: Float = 0f): Offset = SitioArcontes.en(x0 + (x1 - x0) * s, d0 + (d1 - d0) * t, z0 + (z1 - z0) * t + mas)

    /** El pie (en el suelo) que hay debajo del punto [s], [t] de la estera. */
    private fun Canizo.suelo(s: Float, t: Float): Offset = SitioArcontes.en(x0 + (x1 - x0) * s, d0 + (d1 - d0) * t)

    private fun Canizo.s(x: Float): Float = (x - x0) / (x1 - x0)

    private val MADERA = lerp(ColorArcontes.TIERRA, ColorArcontes.CEDRO, 0.3f)

    // ---------------------------------------------------------------- Los cañizos

    fun DrawScope.canizoCerca(v: VistaArcontes) = canizo(v, CERCA, v.azar("canizo", 0), cerca = true)

    fun DrawScope.canizosLejos(v: VistaArcontes) { for ((i, c) in LEJOS.withIndex()) canizo(v, c, v.azar("canizo", i + 1), cerca = false) }

    private fun DrawScope.canizo(v: VistaArcontes, c: Canizo, az: Azar, cerca: Boolean) {
        val pie = c.suelo(0.5f, 0f); val p = v.pincel(pie.x, pie.y); val lejos = if (cerca) 0f else 0.1f
        val k = SitioArcontes.porMetro(c.d0)
        val arrancado = EscenaArcontes.canizosArrancados(v.m) && cerca
        val tapado = EscenaArcontes.canizosTapados(v.m)
        // Los palos de atrás, en la sombra de la estera.
        for (x in c.patasFondo) drawLine(p.sombra(MADERA, lejos), c.sobre(c.s(x), 1f), c.suelo(c.s(x), 1f), 0.06f * SitioArcontes.porMetro(c.d1), StrokeCap.Round)
        // La estera, muy tendida: las cañas van hacia el fondo; encima, el pescado en filas (o las esteras que lo tapan).
        val estera = cerrado(listOf(c.sobre(0f, 0f), c.sobre(1f, 0f), c.sobre(1f, 1f), c.sobre(0f, 1f)))
        val cana = if (tapado) lerp(ColorArcontes.CANA, ColorArcontes.TIERRA, 0.45f) else ColorArcontes.CANA
        drawPath(estera, Brush.verticalGradient(listOf(p.arriba(cana, lejos), p.medio(cana, lejos)), c.sobre(0f, 1f).y, c.sobre(0f, 0f).y))
        clipPath(estera) {
            for (j in 0..70) { val s = j / 70f; drawLine(p.sombra(cana, lejos).a(0.3f), c.sobre(s, 0f), c.sobre(s, 1f), 0.45f) }
            if (!tapado) pescado(v, c, p, lejos, az, if (arrancado) 0.3f else 1f)
        }
        // El canto de delante: las puntas de las cañas y el larguero que las sujeta.
        val f0 = c.sobre(0f, 0f); val f1 = c.sobre(1f, 0f); val grueso = 0.05f * k
        drawPath(cerrado(listOf(f0, f1, f1 + Offset(0f, grueso), f0 + Offset(0f, grueso))), p.frente(lerp(cana, ColorArcontes.TIERRA, 0.2f), lejos))
        for (j in 0..90) { val s = j / 90f; val q = c.sobre(s, 0f); drawLine(p.sombra(cana, lejos).a(0.4f), q, q + Offset(0f, grueso), 0.4f) }
        drawLine(p.frente(MADERA, lejos), f0 + Offset(0f, grueso * 1.5f), f1 + Offset(0f, grueso * 1.5f), 0.045f * k, StrokeCap.Round)
        drawLine(p.luz(MADERA, lejos).a(0.5f), f0 + Offset(0f, grueso * 1.1f), f1 + Offset(0f, grueso * 1.1f), 0.012f * k)
        if (cerca && !tapado) colgados(v, c, p)
        // Los palos de delante, con la horquilla que abraza el larguero; y las ataduras en los palos de la red.
        for (x in c.patas) horquilla(c, c.s(x), p, lejos, k)
        if (cerca) for (q in listOf(c.sobre(1f, 0f, -0.02f), c.sobre(c.s(-3.348f), 1f, -0.02f))) {
            drawLine(p.sombra(ColorArcontes.CANA), q + Offset(-2.5f, -1f), q + Offset(2.5f, 1f), 1.2f)
            drawLine(p.medio(ColorArcontes.CANA), q + Offset(-2.5f, 1f), q + Offset(2.5f, -0.5f), 1.1f)
        }
        if (arrancado) roto(c, p, k)
        if (v.noche > 0.3f) drawLine(ColorArcontes.LUNA.a(0.35f * v.frio * v.noche), f0, f1, 0.7f)
    }

    /** Un palo de delante: del suelo al larguero, y la horquilla, dos puntas que lo abrazan y asoman por encima de la estera. */
    private fun DrawScope.horquilla(c: Canizo, s: Float, p: Pincel, lejos: Float, k: Float) {
        val abajo = c.suelo(s, 0f); val nudo = c.sobre(s, 0f, 0.02f)
        val ancho = 0.07f * k
        drawLine(p.lado(MADERA, lejos, alReves = true), abajo, nudo, ancho, StrokeCap.Round)
        drawLine(p.luz(MADERA, lejos).a(0.5f), abajo + Offset(-ancho * 0.25f, 0f), nudo + Offset(-ancho * 0.25f, 0f), ancho * 0.25f)
        val punta = 0.2f * k
        drawLine(p.lado(MADERA, lejos, alReves = true), nudo, nudo + Offset(-0.07f * k, -punta), ancho * 0.6f, StrokeCap.Round)
        drawLine(p.medio(MADERA, lejos), nudo, nudo + Offset(0.06f * k, -punta * 0.9f), ancho * 0.6f, StrokeCap.Round)
    }

    /**
     * El pescado abierto en filas sobre la estera: cada uno, un huso de plata tumbado, con su lomo azul y su brillo blanco;
     * cuántos, por el arco del secadero. Visto casi de canto: las filas de atrás, apretadas.
     */
    private fun DrawScope.pescado(v: VistaArcontes, c: Canizo, p: Pincel, lejos: Float, az: Azar, merma: Float) {
        val lleno = EscenaArcontes.secadero(v.m) * merma
        val brillo = lerp(lerp(p.luz(ColorArcontes.PEZ, lejos), Color.White, 0.45f * v.r.dia), ColorArcontes.LUNA, 0.7f * v.noche * v.frio)
        val cuerpo = p.medio(lerp(ColorArcontes.PEZ_LOMO, ColorArcontes.PEZ, 0.45f), lejos)
        for (t in listOf(0.86f, 0.64f, 0.42f, 0.2f)) {
            val d = c.d0 + (c.d1 - c.d0) * t; val k = SitioArcontes.porMetro(d)
            val cuantos = ((c.x1 - c.x0) / 0.24f).toInt()
            for (i in 0 until cuantos) {
                if (az.real() > lleno) continue
                val s = (i + 0.5f + az.entre(-0.2f, 0.2f)) / cuantos
                val q = c.sobre(s, t, 0.02f); val w = 0.1f * k * az.entre(0.85f, 1.15f); val h = 0.018f * k + 0.5f
                val giro = az.entre(-0.08f, 0.08f) * w
                val pez = cerrado(listOf(q + Offset(-w, giro), q + Offset(-w * 0.2f, -h), q + Offset(w * 0.7f, -h * 0.6f - giro * 0.7f), q + Offset(w, -giro), q + Offset(w * 0.6f, h * 0.5f), q + Offset(-w * 0.3f, h * 0.6f)))
                drawPath(pez, cuerpo)
                drawLine(brillo.a(0.75f), q + Offset(-w * 0.6f, -h * 0.55f + giro * 0.6f), q + Offset(w * 0.5f, -h * 0.6f - giro * 0.5f), h * 0.45f, StrokeCap.Round)
                drawLine(p.sombra(lerp(ColorArcontes.PEZ, ColorArcontes.BARRO, 0.4f), lejos).a(0.6f), q + Offset(-w * 0.8f, h * 0.3f), q + Offset(w * 0.8f, h * 0.2f), 0.5f)
            }
        }
    }

    /** Las sartas colgadas del larguero de delante: dónde cuelga cada pez (la cola arriba) y cuánto se tuerce. */
    private fun colgados(v: VistaArcontes, c: Canizo): List<Pair<Offset, Float>> {
        val az = v.azar("colgados"); val lleno = EscenaArcontes.secadero(v.m) * (if (EscenaArcontes.canizosArrancados(v.m)) 0.3f else 1f)
        val k = SitioArcontes.porMetro(c.d0); val lista = ArrayList<Pair<Offset, Float>>()
        var x = c.x0 + 0.1f
        while (x < c.x1 - 0.08f) {
            val q = SitioArcontes.en(x, c.d0, c.z0 - 0.08f)
            if (az.real() < lleno && q.x > -12f) lista += (q + Offset(0f, az.entre(0f, 0.04f) * k)) to az.entre(-0.12f, 0.12f)
            x += 0.15f + az.entre(-0.02f, 0.03f)
        }
        return lista
    }

    /** Los peces colgados, pez por pez: el cordel, la cola, el cuerpo de plata con el lomo azul y su brillo blanco al sol, la cabeza abajo. */
    private fun DrawScope.colgados(v: VistaArcontes, c: Canizo, p: Pincel) {
        val k = SitioArcontes.porMetro(c.d0)
        val plata = ColorArcontes.PEZ; val lomo = p.medio(ColorArcontes.PEZ_LOMO)
        val brillo = lerp(lerp(p.luz(plata), Color.White, 0.5f * v.r.dia), ColorArcontes.LUNA, 0.7f * v.noche * v.frio)
        val f0 = c.sobre(0f, 0f); val f1 = c.sobre(1f, 0f)
        drawLine(p.sombra(ColorArcontes.CANA), Offset(f0.x, f0.y + 0.07f * k), Offset(f1.x, f1.y + 0.07f * k), 0.5f)
        for ((q, giro) in colgados(v, c)) {
            val largo = 0.2f * k; val w = 0.034f * k
            val eje = Offset(giro * largo, largo)
            fun en(t: Float, lado: Float) = q + Offset(eje.x * t + lado * w, eje.y * t)
            drawLine(p.sombra(ColorArcontes.CANA), Offset(q.x, f0.y + 0.07f * k), q, 0.4f)
            drawPath(cerrado(listOf(q, q + Offset(-w * 0.9f, -w * 0.5f), en(0.12f, -0.15f), q + Offset(w * 0.9f, -w * 0.5f))), lomo.a(0.9f))
            val cuerpo = suave(listOf(en(0.12f, 0f), en(0.35f, -0.9f), en(0.7f, -1f), en(1f, -0.25f), en(1.03f, 0.1f), en(0.72f, 1f), en(0.35f, 0.85f)), cerrar = true)
            drawPath(cuerpo, Brush.horizontalGradient(if (p.solALaDerecha) listOf(lomo, p.medio(plata), brillo) else listOf(brillo, p.medio(plata), lomo), q.x - w, q.x + w))
            drawLine(lerp(lomo, ColorArcontes.BREA, 0.3f).a(0.8f), en(0.2f, if (p.solALaDerecha) -0.75f else 0.75f), en(0.95f, if (p.solALaDerecha) -0.6f else 0.6f), 0.7f)
            drawLine(Color.White.a(0.75f * (1f - 0.5f * v.noche)), en(0.3f, if (p.solALaDerecha) 0.45f else -0.45f), en(0.62f, if (p.solALaDerecha) 0.5f else -0.5f), 0.5f, StrokeCap.Round)
            drawCircle(ColorArcontes.BREA.a(0.7f), w * 0.16f, en(0.9f, 0.25f))
        }
    }

    /** El cañizo arrancado por la tormenta de 2030: un trozo de estera colgando del larguero, roto. */
    private fun DrawScope.roto(c: Canizo, p: Pincel, k: Float) {
        val a = c.sobre(0.55f, 0f); val b = c.sobre(0.85f, 0f)
        val colgado = cerrado(listOf(a, b, b + Offset(0.08f * k, 0.55f * k), a + Offset(-0.06f * k, 0.62f * k)))
        drawPath(colgado, p.frente(ColorArcontes.CANA))
        for (j in 0..8) { val t = j / 8f; drawLine(p.sombra(ColorArcontes.CANA).a(0.6f), Offset(a.x + (b.x - a.x) * t, a.y), Offset(a.x + (b.x - a.x) * t + (-0.06f + 0.14f * t) * k, a.y + 0.58f * k), 0.5f) }
    }

    // ---------------------------------------------------------------- La red

    /**
     * La red de lino curtido (parda) colgada a secar entre los dos palos de la izquierda: la relinga de arriba con sus corchos, que se comba;
     * el borde de abajo en festones, con sus plomos, que cuelga poco (deja ver la loma y el cañizo); la malla en rombos algo desiguales;
     * unos pliegues; un remiendo y un roto. Enmarca el cuadro por la esquina de arriba a la izquierda.
     */
    fun DrawScope.red(v: VistaArcontes) {
        val p = v.pincel(40f, 230f); val lejos = 0f
        val p1 = SitioArcontes.PALO_RED_1; val p2 = SitioArcontes.PALO_RED_2
        val madera = lerp(ColorArcontes.TIERRA, ColorArcontes.CEDRO, 0.25f)
        drawLine(p.lado(madera, lejos, alReves = true), p2, SitioArcontes.PIE_RED_2, 2.6f, StrokeCap.Round)
        // Del palo alto al bajo, la relinga se comba (lo más bajo, cerca del palo bajo) y pasa bajo la banderita.
        val arriba = listOf(p2 + Offset(0f, 4f), Offset(18f, 70f), Offset(34f, 63f), Offset(50f, 51f), Offset(62f, 38.5f), p1 + Offset(0f, 4f))
        val abajo = BORDE
        val forma = Path().apply { moveTo(arriba[0].x, arriba[0].y); porPuntos(arriba); lineTo(abajo[0].x, abajo[0].y); porPuntos(abajo); close() }
        val hilo = lerp(p.medio(ColorArcontes.LINO_CURTIDO), ColorArcontes.LUNA, 0.4f * v.noche * v.frio)
        val roto = Path().apply { addOval(androidx.compose.ui.geometry.Rect(Offset(30f, 73.5f), 3.6f)) }
        val remiendo = suave(listOf(Offset(47f, 64f), Offset(52f, 62.6f), Offset(57.5f, 65.5f), Offset(56f, 70f), Offset(57f, 74f), Offset(51f, 72.6f), Offset(46.5f, 73f), Offset(48f, 68.5f)), cerrar = true, tension = 0.3f)
        clipPath(forma) {
            clipPath(roto, androidx.compose.ui.graphics.ClipOp.Difference) {
                clipPath(remiendo, androidx.compose.ui.graphics.ClipOp.Difference) { drawPath(malla(0f), hilo.a(0.5f), style = Stroke(0.42f)) }
            }
            // Los pliegues: donde la red se junta, la malla se cierra (más hilo, más oscuro); entre medias, el lino al sol.
            for (q in listOf(9f, 29f, 47f, 63f)) {
                drawLine(lerp(hilo, p.sombra(ColorArcontes.LINO_CURTIDO), 0.5f).a(0.26f), Offset(q, 34f), Offset(q - 2f, 136f), 4.4f)
                for (k in -3..3) drawLine(lerp(hilo, p.sombra(ColorArcontes.LINO_CURTIDO), 0.3f).a(0.5f), Offset(q + k * 0.7f, 34f), Offset(q - 2f + k * 0.5f, 136f), 0.35f)
            }
            for (q in listOf(19f, 38f, 55f)) drawLine(p.luz(ColorArcontes.LINO_CURTIDO).a(0.14f), Offset(q, 36f), Offset(q + 1f, 134f), 4f)
            // El remiendo, de hilo nuevo y tostado, más tupido; y los cabos sueltos del roto.
            clipPath(remiendo) { drawPath(malla(1.2f, 2f), p.medio(lerp(ColorArcontes.CEDRO, ColorArcontes.LINO, 0.3f)).a(0.6f), style = Stroke(0.45f)) }
            for (k in 0 until 7) { val a = k * 0.9f; val q = Offset(30f + 3.6f * kotlin.math.cos(a), 73.5f + 3.6f * sin(a)); drawLine(hilo.a(0.5f), q, q + Offset(0.6f * kotlin.math.cos(a + 1.8f), 1.6f + 0.5f * sin(a)), 0.35f) }
        }
        drawPath(suave(arriba), p.medio(lerp(ColorArcontes.LINO_CURTIDO, ColorArcontes.BREA, 0.15f)), style = Stroke(1.1f))
        drawPath(suave(abajo), p.medio(ColorArcontes.LINO_CURTIDO).a(0.85f), style = Stroke(0.8f))
        // Los corchos, desiguales (unos más gordos, otros caídos) y los plomos, que tiran del borde en picos.
        val az = Azar(1701L)
        for (i in 1..9) { val q = puntoEn(arriba, i / 10f + az.entre(-0.025f, 0.025f)); val w = az.entre(2.2f, 3.6f); val h = az.entre(1.5f, 2.3f); drawOval(p.luz(ColorArcontes.CEDRO), Offset(q.x - w / 2f, q.y - h / 2f + az.entre(0f, 0.8f)), Size(w, h)); drawOval(p.sombra(ColorArcontes.CEDRO).a(0.5f), Offset(q.x - w / 2f, q.y), Size(w, h * 0.45f)) }
        for (i in 1..13) {
            val q = puntoEn(abajo, i / 14f); val baja = az.entre(1.2f, 2.4f)
            drawLine(p.medio(ColorArcontes.LINO_CURTIDO).a(0.75f), q + Offset(-1.6f, -0.8f), q + Offset(0f, baja), 0.4f)
            drawLine(p.medio(ColorArcontes.LINO_CURTIDO).a(0.75f), q + Offset(1.6f, -0.8f), q + Offset(0f, baja), 0.4f)
            drawOval(p.medio(ColorArcontes.PLOMO), Offset(q.x - 0.8f, q.y + baja - 0.4f), Size(1.6f, 2.1f))
            drawCircle(p.luz(ColorArcontes.PLOMO).a(0.6f), 0.35f, q + Offset(-0.3f, baja + 0.2f))
        }
        drawLine(p.lado(madera, lejos, alReves = true), p1, SitioArcontes.PIE_RED_1, 3f, StrokeCap.Round)
        drawLine(p.luz(madera, lejos).a(0.6f), p1 + Offset(-0.9f, 0f), SitioArcontes.PIE_RED_1 + Offset(-0.9f, 0f), 0.8f)
    }

    /**
     * La malla de la red en un solo trazo: dos familias de hilos en diagonal empinada (los rombos de una red que cuelga son
     * más altos que anchos), cada uno combado hacia abajo y algo torcido, con el paso desigual (los rombos no son iguales:
     * es una red de mano, no una alambrada). [desde] corre la malla y [paso] la hace más tupida (el remiendo).
     */
    private fun malla(desde: Float, paso: Float = 2.8f): Path = Path().apply {
        var x = -100f + desde; var i = 0
        while (x < 100f) {
            val comba = 7f + 2.6f * sin(i * 1.31f); val tuerce = 1.6f * sin(i * 0.77f + 0.5f)
            for (a in listOf(Offset(x, 20f) to Offset(x + 80f + tuerce, 140f), Offset(x + 80f, 20f) to Offset(x - tuerce, 140f))) {
                val (de, a2) = a; val d = a2 - de
                moveTo(de.x, de.y)
                cubicTo(de.x + d.x * 0.33f + tuerce, de.y + d.y * 0.33f + comba, de.x + d.x * 0.66f - tuerce * 0.6f, de.y + d.y * 0.66f + comba * 0.9f, a2.x, a2.y)
            }
            x += paso * (0.8f + 0.4f * (0.5f + 0.5f * sin(i * 2.17f + 0.3f))); i++
        }
    }

    /** Lo que se mueve de la red: con viento, tres plomos sueltos que cuelgan del borde de abajo y se mecen. Sin capas. */
    fun DrawScope.vivo(v: VistaArcontes, reloj: Float) {
        if (v.viento < 0.15f) return
        val p = v.pincel(40f, 230f)
        val abajo = BORDE
        for ((i, s) in listOf(0.22f, 0.5f, 0.79f).withIndex()) {
            val q = puntoEn(abajo, s); val largo = 4f + 1.5f * i
            val ang = v.viento * (0.35f + 0.25f * sin(reloj * (1.7f + 0.3f * i) + i * 2f))
            val fin = q + Offset(largo * sin(ang), largo * kotlin.math.cos(ang))
            drawLine(p.medio(ColorArcontes.LINO_CURTIDO).a(0.8f), q, fin, 0.45f)
            drawOval(p.medio(ColorArcontes.PLOMO), Offset(fin.x - 0.8f, fin.y - 0.3f), Size(1.6f, 2.1f))
        }
    }

    /** El borde de abajo de la red, en festones: cuelga unas 35 unidades del palo alto y unas 25 del bajo. */
    private val BORDE = listOf(Offset(71f, 58f), Offset(62f, 69f), Offset(52f, 67f), Offset(40f, 81f), Offset(28f, 79f), Offset(16f, 94f), Offset(4f, 92f))

    /** El punto a [s] (de 0 a 1) a lo largo de una línea de puntos. */
    private fun puntoEn(ps: List<Offset>, s: Float): Offset {
        val f = s * (ps.size - 1); val i = f.toInt().coerceIn(0, ps.size - 2); val k = f - i
        return Offset(ps[i].x + (ps[i + 1].x - ps[i].x) * k, ps[i].y + (ps[i + 1].y - ps[i].y) * k)
    }

    // ---------------------------------------------------------------- Sombras

    /** La sombra a rayas de los cañizos (las cañas, sus huecos y cada pez colgado) y las de los palos de la red. */
    fun DrawScope.sombras(v: VistaArcontes, c: Color) {
        rayas(v, CERCA, c, cerca = true)
        for (k in LEJOS) rayas(v, k, c, cerca = false)
        val r = v.r
        for ((cima, pie) in listOf(SitioArcontes.PALO_RED_1 to SitioArcontes.PIE_RED_1, SitioArcontes.PALO_RED_2 to SitioArcontes.PIE_RED_2)) {
            val h = pie.y - cima.y; val s = 1f - v.sombra.en(pie.x, pie.y)
            if (s > 0.05f) drawLine(c.a(s), pie, pie + Offset(r.ax * h, r.ay * h), 0.07f * SitioArcontes.porMetro(4.4f), StrokeCap.Round)
        }
    }

    /**
     * Las rayas, solo donde pasa el sol: la sombra entera de la estera, blanda en el borde; encima, cada caña (con un hueco
     * de luz entre una y otra) torcida por el relieve del suelo; y la sombra de cada pez colgado.
     */
    private fun DrawScope.rayas(v: VistaArcontes, k: Canizo, c: Color, cerca: Boolean) {
        val r = v.r
        val pie = k.suelo(0.5f, 0f); val s0 = 1f - v.sombra.en(pie.x, pie.y); if (s0 < 0.05f) return
        fun tumbado(q: Offset, base: Offset): Offset { val h = base.y - q.y; return Offset(base.x + r.ax * h, base.y + r.ay * h) }
        fun suelo(s: Float, t: Float): Offset = tumbado(k.sobre(s, t), k.suelo(s, t))
        val toda = cerrado(listOf(suelo(0f, 0f), suelo(1f, 0f), suelo(1f, 1f), suelo(0f, 1f)))
        drawPath(toda, c.a(0.22f * s0), style = Stroke(5f))
        drawPath(toda, c.a(0.45f * s0))
        val n = if (cerca) 56 else 34
        for (j in 0 until n) {
            val a = j / n.toFloat(); val b = (j + 0.58f) / n
            val puntos = ArrayList<Offset>()
            for (i in 0..4) { val t = i / 4f; val ola = 0.6f * sin(j * 0.9f + t * 5f) + 0.4f * sin(t * 11f + j * 0.3f); puntos += suelo(a, t) + Offset(ola, 0f) }
            for (i in 4 downTo 0) { val t = i / 4f; val ola = 0.6f * sin(j * 0.9f + t * 5f) + 0.4f * sin(t * 11f + j * 0.3f); puntos += suelo(b, t) + Offset(ola, 0f) }
            drawPath(cerrado(puntos), c.a(0.42f * s0))
        }
        if (!cerca || EscenaArcontes.canizosTapados(v.m)) return
        val kk = SitioArcontes.porMetro(k.d0)
        for ((q, giro) in colgados(v, k)) {
            val base = Offset(q.x, k.suelo(0f, 0f).y)
            val arriba = tumbado(q, base); val abajo = tumbado(q + Offset(giro * 0.2f * kk, 0.2f * kk), base)
            val lado = Offset(0.03f * kk, 0f)
            drawPath(cerrado(listOf(arriba, abajo + lado, abajo + lado * 1.4f, abajo - lado * 0.4f, abajo - lado)), c.a(0.75f * s0))
        }
    }
}
