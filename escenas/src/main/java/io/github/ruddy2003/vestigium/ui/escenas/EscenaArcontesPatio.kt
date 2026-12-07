package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.EscenaArcontes.Nivel
import io.github.ruddy2003.vestigium.ui.escenas.SitioArcontes.ORILLA
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.cerrado
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.suave
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Estacion

/**
 * La tierra: los campos al pie del Arbel (por la estación, con las anémonas de la primavera), el torrente, la playa de
 * arena parda con guijarros y cantos negros y las cañas verdes de la orilla, y el suelo del secadero, de tierra ocre
 * pisada y blanqueada de sal, con los charcos de salmuera que copian el cielo, las escamas, las huellas de pies descalzos
 * y una cuerda. El muelle va en [MuelleArcontes]. La crecida y la
 * sequía cambian la orilla. Lo de delante que está de pie va en [DelanteArcontes].
 */
internal object PatioArcontes {
    /** El suelo del secadero: tierra ocre clara y cálida, blanqueada de sal donde se pisa; el basalto, en las piedras. */
    private val SUELO = Color(0xFFB0905F)

    // ---------------------------------------------------------------- La tierra

    fun DrawScope.tierra(v: VistaArcontes) {
        val tierra = cerrado(listOf(Offset(-2f, 116f), Offset(150f, 117f), Offset(186f, 118.4f), Offset(238f, 120.6f)) + ORILLA.filter { it.y >= 128f }.reversed() + listOf(Offset(-2f, 288f)))
        val p = v.p
        drawPath(tierra, Brush.verticalGradient(0f to p.arriba(campo(v), 0.3f), 0.1f to p.arriba(lerp(campo(v), SUELO, 0.45f), 0.2f),
            0.2f to p.arriba(lerp(ColorArcontes.TIERRA, SUELO, 0.7f), 0.1f), 1f to p.arriba(lerp(SUELO, ColorArcontes.BREA, 0.14f)), startY = 116f, endY = ALTO))
        clipPath(tierra) {
            campos(v)
            playa(v)
        }
        if (v.noche > 0.05f) drawPath(tierra, ColorArcontes.CIELO_ANTIGUO.a(0.4f * v.noche))           // de noche la tierra se hunde; la sal y lo claro, no
        if (v.noche > 0.4f) nocheEnLaPlaya(v)
        clipPath(tierra) { suelo(v) }
        when (EscenaArcontes.nivel(v.m)) {
            Nivel.CRECIDA -> crecida(v)
            Nivel.SEQUIA -> sequia(v)
            Nivel.NORMAL -> Unit
        }
    }

    /** El color de los campos por la estación: cebada verde en invierno, amarilla en primavera, rastrojo en verano. */
    private fun campo(v: VistaArcontes): Color = when (v.m.ficha.estacion) {
        Estacion.INVIERNO -> ColorArcontes.CEBADA
        Estacion.PRIMAVERA -> lerp(ColorArcontes.CEBADA_MADURA, ColorArcontes.CEBADA, 0.45f)
        Estacion.VERANO -> ColorArcontes.RASTROJO
        else -> lerp(ColorArcontes.TIERRA, ColorArcontes.RASTROJO, 0.5f)
    }

    /** Los campos al pie del Arbel en parcelas que no son franjas, los olivos sueltos y el torrente. */
    private fun DrawScope.campos(v: VistaArcontes) {
        val az = Azar(661L); val p = v.p; val c = campo(v)
        repeat(14) {
            val x = az.entre(-20f, 175f); val y = az.entre(118f, 146f); val w = az.entre(18f, 46f) * (0.6f + (y - 116f) / 50f); val h = az.entre(2.5f, 6f)
            val tono = if (az.real() > 0.5f) lerp(c, ColorArcontes.OLIVO, 0.3f) else lerp(c, ColorArcontes.CEBADA_MADURA, if (v.m.ficha.estacion == Estacion.PRIMAVERA) 0.8f else 0.25f)
            drawPath(cerrado(listOf(Offset(x, y), Offset(x + w, y - h * 0.4f), Offset(x + w * 1.08f, y + h), Offset(x + w * 0.05f, y + h * 1.2f))), p.arriba(tono, v.lejos(y)).a(0.55f))
        }
        // En primavera, las anémonas rojas en corros por las lindes de los campos.
        if (v.m.ficha.estacion == Estacion.PRIMAVERA) repeat(8) {
            val cx = az.entre(0f, 170f); val cy = az.entre(121f, 146f); val r = 0.35f + (cy - 116f) * 0.02f
            repeat(12) { drawCircle(p.medio(ColorArcontes.ANEMONA, v.lejos(cy)).a(0.9f), r * az.entre(0.6f, 1.2f), Offset(cx + az.entre(-7f, 7f) * (cy - 110f) / 30f, cy + az.entre(-1.2f, 1.2f))) }
        }
        val torrente = listOf(Offset(92f, 119f), Offset(104f, 124f), Offset(98f, 131f), Offset(112f, 138f), Offset(108f, 147f))
        val invierno = v.m.ficha.estacion == Estacion.INVIERNO
        drawPath(suave(torrente), if (invierno) p.medio(lerp(ColorArcontes.BARRO, ColorArcontes.TIERRA, 0.5f), 0.3f) else p.luz(ColorArcontes.CALIZA, 0.3f).a(0.6f),
            style = Stroke(if (invierno) 1.8f else 0.9f, cap = StrokeCap.Round))
        for (i in 0 until 9) {
            val pie = Offset(8f + i * 19.5f + az.entre(-5f, 5f), 121f + az.entre(0f, 20f))
            val r = 1.6f + (pie.y - 116f) * 0.09f
            mancha(pie + Offset(0f, -r), r * 1.2f, r, p.medio(ColorArcontes.OLIVO, v.lejos(pie.y)), 0.95f)
            val plata = if (v.viento > 0.4f) lerp(ColorArcontes.OLIVO, ColorArcontes.SAL, 0.5f) else ColorArcontes.OLIVO
            drawCircle(p.luz(plata, v.lejos(pie.y)).a(0.65f), r * 0.55f, pie + Offset(if (p.solALaDerecha) r * 0.4f else -r * 0.4f, -r * 1.3f))
            drawLine(p.sombra(ColorArcontes.TIERRA, 0.3f), pie, pie + Offset(0f, -r * 0.6f), 0.7f)
        }
    }

    /**
     * La playa: arena parda a lo largo de la orilla, la banda mojada (más oscura, con algo de cielo), guijarros grises y
     * cantos negros de basalto (más grandes cuanto más cerca, aplastados por la distancia), y la orilla rota por las piedras.
     */
    private fun DrawScope.playa(v: VistaArcontes) {
        val p = v.p; val l = v.l
        val borde = ORILLA.filter { it.y in 128f..252f }
        val arena = lerp(ColorArcontes.ARENA, ColorArcontes.OCRE, 0.3f)
        val ancho = { y: Float -> 10f + (y - 128f) * 0.34f }
        drawPath(cerrado(borde + borde.reversed().map { Offset(it.x - ancho(it.y), it.y + 2f) }), p.arriba(arena, 0.2f))
        drawPath(cerrado(borde + borde.reversed().map { Offset(it.x - 1.6f - (it.y - 128f) * 0.045f, it.y + 0.3f) }), lerp(p.sombra(arena, 0.2f), l.medio, 0.22f))
        val az = Azar(662L)
        repeat(220) {
            val y = az.entre(129f, 250f); val k = (y - SitioArcontes.HORIZONTE) / SitioArcontes.OJO; val aplasta = (y - SitioArcontes.HORIZONTE) / SitioArcontes.FOCO
            val x = SitioArcontes.orillaEn(y) - az.entre(0.3f, ancho(y)) * az.real().let { 0.3f + 0.7f * it }
            val canto = az.real() < 0.22f
            val r = k * (if (canto) az.entre(0.06f, 0.13f) else az.entre(0.015f, 0.045f))
            val c = if (canto) ColorArcontes.BASALTO else lerp(ColorArcontes.PLOMO, ColorArcontes.BASALTO, az.entre(0f, 0.7f))
            val lejos = v.lejos(y)
            drawOval(p.medio(c, lejos), Offset(x - r, y - r * aplasta * 1.6f), Size(2f * r, 2f * r * aplasta * 1.6f))
            if (canto) drawArc(p.luz(lerp(c, ColorArcontes.CALIZA, 0.3f), lejos).a(0.7f), 200f, 120f, false, Offset(x - r * 0.9f, y - r * aplasta * 1.5f), Size(1.8f * r, 2f * r * aplasta * 1.4f), style = Stroke(0.5f))
        }
    }

    /**
     * El suelo del secadero, puesto en metros para que todo se aplaste con la distancia: lo pisado, más claro, a manchas
     * (sin raya de camino); la sal pegada en costras; los charcos de salmuera con el cielo dentro; las escamas; las huellas
     * de pies descalzos y una cuerda tirada. De noche, la luna en la sal y en los charcos.
     */
    private fun DrawScope.suelo(v: VistaArcontes) {
        val p = v.p; val az = Azar(663L); val l = v.l
        fun plano(x: Float, d: Float, w: Float, color: Color, alfa: Float) {
            val q = SitioArcontes.en(x, d); val k = SitioArcontes.porMetro(d); mancha(q, w * k, w * k * SitioArcontes.OJO / d, color, alfa)
        }
        fun dentro(x: Float, d: Float) = SitioArcontes.en(x, d).let { it.x < SitioArcontes.orillaEn(it.y) - 3f }
        // Lo pisado, blanqueado de sal: manchas anchas y claras (sin raya de camino) entre la piedra, las tinas y la orilla.
        val pisado = p.arriba(ColorArcontes.OCRE_PISADO)
        repeat(34) { val d = az.entre(2.8f, 11f); val x = -0.9f + az.entre(-1.4f, 1.2f) + (d - 3f) * 0.08f; if (dentro(x, d)) plano(x, d, az.entre(0.35f, 1.1f), pisado, 0.3f + 0.22f * az.real()) }
        val sal = lerp(p.luz(ColorArcontes.SAL), ColorArcontes.LUNA, 0.6f * v.noche * v.frio)
        repeat(110) { val d = az.entre(2.8f, 16f); val x = az.entre(-6.5f, 0.7f); if (dentro(x, d)) plano(x, d, az.entre(0.04f, 0.36f), sal, (0.24f + 0.34f * az.real()) * (1f + 0.5f * v.noche * v.frio)) }
        // A mediodía la luz blanquea la tierra; las sombras (que van encima) quedan cortas y azul violeta.
        val blanco = p.arriba(lerp(ColorArcontes.OCRE_PISADO, ColorArcontes.SAL, 0.55f))
        if (v.mediodia > 0.02f) drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.25f to blanco.a(0.5f * v.mediodia), 1f to blanco.a(0.4f * v.mediodia), startY = 132f, endY = ALTO),
            Offset(0f, 132f), Size(250f, ALTO - 132f))
        // Los charcos, de bordes rotos: lo de lejos copia el cielo bajo (claro); lo de cerca, el alto; el borde, mojado.
        val noche = v.noche > 0.4f
        val lejano = if (noche) lerp(l.alto, ColorArcontes.LUNA, 0.35f * v.frio) else l.bajo
        val cercano = if (noche) l.alto else lerp(l.medio, l.alto, 0.5f)
        val conGrande = ObjetosArcontes.sale(v.m) && ObjetosArcontes.esGrande(v.m)        // el día de un grande, el charco de su pie no está (está él)
        for ((x, d, w) in listOf(Triple(-1.1f, 3.02f, 0.12f), Triple(-2.9f, 4.9f, 0.3f), Triple(0.24f, 3.5f, 0.1f), Triple(-0.6f, 6.4f, 0.38f), Triple(-1.7f, 8.2f, 0.28f))) {
            val q = SitioArcontes.en(x, d); val k = SitioArcontes.porMetro(d); val ry = SitioArcontes.OJO / d
            val forma = suave((0 until 8).map { i -> val a = i * 0.785f + az.entre(-0.2f, 0.2f); val e = az.entre(0.68f, 1.15f); Offset(q.x + kotlin.math.cos(a) * w * k * e, q.y + kotlin.math.sin(a) * w * k * ry * e) }, cerrar = true)
            if (conGrande && d == 3.5f) continue                                         // (después de sortear su forma, para no mover el azar de lo demás)
            drawPath(forma, p.sombra(SUELO).a(0.45f), style = Stroke(w * k * ry * 0.5f))
            drawPath(forma, Brush.verticalGradient(0f to lerp(lejano, p.sombra(SUELO), 0.3f), 1f to lerp(cercano, p.sombra(SUELO), 0.5f), startY = q.y - w * k * ry, endY = q.y + w * k * ry))
            drawLine(lerp(lejano, Color.White, 0.35f).a(0.55f), Offset(q.x - w * k * 0.55f, q.y - w * k * ry * 0.5f), Offset(q.x + w * k * 0.15f, q.y - w * k * ry * 0.62f), 0.5f, StrokeCap.Round)
            plano(x + w * 1.1f, d, w * 0.22f, p.luz(ColorArcontes.SAL), 0.6f)
        }
        val escama = lerp(p.luz(ColorArcontes.PEZ), ColorArcontes.LUNA, 0.6f * v.noche * v.frio)
        repeat(90) {
            val d = az.entre(3f, 4.6f); val x = az.entre(-1.6f, 0.35f)
            if (dentro(x, d)) { val q = SitioArcontes.en(x, d); drawOval(escama.a(0.45f + 0.4f * az.real()), Offset(q.x - 0.6f, q.y - 0.25f), Size(1.2f, 0.5f)) }
        }
        // Las huellas de pies descalzos: de abajo a la piedra y de la piedra a la orilla.
        for ((de, a) in listOf(Offset(-0.15f, 3.3f) to Offset(0.35f, 4.6f))) {
            var i = 0
            while (i < 6) {
                val t = i / 5f; val x = de.x + (a.x - de.x) * t + if (i % 2 == 0) -0.07f else 0.07f; val d = de.y + (a.y - de.y) * t
                val q = SitioArcontes.en(x, d); val k = SitioArcontes.porMetro(d)
                drawOval(p.sombra(SUELO).a(0.13f), Offset(q.x - 0.03f * k, q.y - 0.07f * k * SitioArcontes.OJO / d), Size(0.06f * k, 0.14f * k * SitioArcontes.OJO / d))
                i++
            }
        }
        val cuerda = suave(listOf(SitioArcontes.en(-0.35f, 3.05f), SitioArcontes.en(-0.05f, 2.98f), SitioArcontes.en(0.2f, 3.12f), SitioArcontes.en(0.3f, 3.4f), SitioArcontes.en(0.16f, 3.72f)))
        drawPath(cuerda, p.sombra(SUELO).a(0.5f), style = Stroke(2.4f, cap = StrokeCap.Round))
        drawPath(cuerda, p.medio(lerp(ColorArcontes.CANA, ColorArcontes.TIERRA, 0.6f)), style = Stroke(1.5f, cap = StrokeCap.Round))
        drawPath(cuerda, p.luz(ColorArcontes.CANA).a(0.4f), style = Stroke(0.5f, cap = StrokeCap.Round))
        if (v.noche > 0.4f) drawRect(Brush.verticalGradient(0f to Color.Transparent, 1f to ColorArcontes.LUNA.a(0.1f * v.frio), startY = 180f, endY = ALTO), Offset(0f, 180f), Size(240f, 107f), blendMode = BlendMode.Screen)
    }

    /**
     * De noche, aunque no haya luna, la playa sigue teniendo forma: la arena (más clara que la tierra) toma la luz de las
     * estrellas, la línea mojada de la orilla copia el cielo y, cerca del pueblo, las lámparas dejan su tibieza en la arena.
     */
    private fun DrawScope.nocheEnLaPlaya(v: VistaArcontes) {
        val l = v.l; val n = v.noche; val sinLuna = 1f - 0.6f * v.luna
        val borde = ORILLA.filter { it.y in 128f..287f }
        val ancho = { y: Float -> 10f + (y - 128f) * 0.34f }
        val estrellas = lerp(l.alto, ColorArcontes.LUNA, 0.45f)
        drawPath(cerrado(borde + borde.reversed().map { Offset(it.x - ancho(it.y), it.y + 2f) }), Brush.horizontalGradient(0f to Color.Transparent, 1f to estrellas.a(0.22f * n * sinLuna), startX = 150f, endX = 245f),
            blendMode = BlendMode.Screen)
        drawPath(suave(borde.map { it + Offset(-1.2f, 0f) }), lerp(estrellas, Color.White, 0.2f).a(0.4f * n), style = Stroke(0.7f, cap = StrokeCap.Round))
        drawPath(suave(borde.map { it + Offset(-3f, 0.5f) }), estrellas.a(0.18f * n), style = Stroke(2.4f, cap = StrokeCap.Round))
        val lamparas = EscenaArcontes.lamparas(v.m) / EscenaArcontes.LAMPARAS.toFloat()
        if (lamparas > 0.05f) for ((x, y, w) in listOf(Triple(236f, 129.5f, 14f), Triple(214f, 139f, 10f), Triple(198f, 150f, 8f))) mancha(Offset(x, y), w, w * 0.22f, ColorArcontes.LLAMA, (0.1f + 0.22f * lamparas) * n)
    }

    /**
     * Las cañas verdes de la orilla, en matas (van después de las barcas): un cañaveral bajo en la playa del norte, junto al
     * pueblo, una mata entre las barcas varadas y otra en la punta de la playa, junto al canal del muelle. Cada caña, una
     * curva fina que se dobla con el viento, más clara al sol, con alguna hoja y la espiga parda; de noche, apenas el filo.
     */
    fun DrawScope.canas(v: VistaArcontes) {
        if (EscenaArcontes.nivel(v.m) == Nivel.CRECIDA) return
        val verano = v.m.ficha.estacion == Estacion.VERANO
        val verde = if (verano) lerp(ColorArcontes.CANA_VERDE, ColorArcontes.CEBADA_MADURA, 0.35f) else ColorArcontes.CANA_VERDE
        val az = Azar(668L)
        // (y del pie en la orilla, alto en metros, cuántas, ancho de la mata en unidades)
        for (m in listOf(floatArrayOf(126.5f, 1.6f, 26f, 22f), floatArrayOf(129.5f, 1.5f, 18f, 14f), floatArrayOf(199f, 0.55f, 22f, 10f), floatArrayOf(240f, 0.48f, 18f, 11f))) {
            val y0 = m[0]; val k = (y0 - SitioArcontes.HORIZONTE) / SitioArcontes.OJO; val x0 = SitioArcontes.orillaEn(y0) - 1f
            val p = v.pincel(x0, y0); val lejos = v.lejos(y0)
            repeat(m[2].toInt()) {
                val pie = Offset(x0 + az.entre(-m[3], m[3] * 0.4f), y0 + az.entre(-0.5f, 1.2f) * (k / 30f))
                val alto = m[1] * k * az.entre(0.6f, 1.05f)
                val dobla = (0.12f + 0.5f * v.viento) * alto * az.entre(0.6f, 1.2f) + az.entre(-0.08f, 0.08f) * alto
                val cima = pie + Offset(dobla, -alto)
                val cana = Path().apply { moveTo(pie.x, pie.y); cubicTo(pie.x, pie.y - alto * 0.5f, cima.x - dobla * 0.5f, cima.y + alto * 0.12f, cima.x, cima.y) }
                val claro = az.real() > 0.45f
                drawPath(cana, (if (claro) p.luz(verde, lejos) else p.medio(lerp(verde, ColorArcontes.OLIVO, 0.4f), lejos)), style = Stroke((0.5f + k * 0.012f).coerceAtMost(1.6f), cap = StrokeCap.Round))
                if (az.real() > 0.55f) {                                              // una hoja que sale y cuelga
                    val h0 = Offset(pie.x + dobla * 0.2f, pie.y - alto * 0.45f); val lado = if (az.real() > 0.5f) 1f else -1f
                    drawPath(Path().apply { moveTo(h0.x, h0.y); cubicTo(h0.x + lado * alto * 0.15f, h0.y - alto * 0.12f, h0.x + lado * alto * 0.28f, h0.y - alto * 0.05f, h0.x + lado * alto * 0.34f, h0.y + alto * 0.06f) },
                        p.medio(verde, lejos), style = Stroke((0.4f + k * 0.008f).coerceAtMost(1.2f), cap = StrokeCap.Round))
                }
                if (az.real() > 0.6f) drawLine(p.medio(lerp(ColorArcontes.TIERRA, ColorArcontes.CANA, 0.4f), lejos), cima, cima + Offset(dobla * 0.08f + 0.3f, alto * 0.1f), (0.8f + k * 0.015f).coerceAtMost(2.2f), StrokeCap.Round)
                if (v.noche > 0.4f) drawPath(cana, ColorArcontes.LUNA.a(0.18f * v.frio), style = Stroke(0.4f))
            }
        }
    }

    /** La crecida (desde 2031): «el lago se ha comido la orilla hasta los palos de los cañizos». */
    private fun DrawScope.crecida(v: VistaArcontes) {
        val borde = ORILLA.filter { it.y >= 128f }
        val nuevo = borde.map { Offset(it.x - (16f + (it.y - 128f) * 0.34f).coerceAtMost(62f), it.y) }
        val agua = cerrado(borde + nuevo.reversed())
        val l = v.l
        drawPath(agua, Brush.verticalGradient(0f to lerp(l.medio, l.tono(ColorArcontes.LAGO), 0.6f), 1f to lerp(l.alto, l.tono(ColorArcontes.LAGO_ORILLA), 0.5f), startY = 128f, endY = ALTO))
        drawPath(suave(nuevo), l.tono(Color.White).a(0.5f), style = Stroke(0.8f))
    }

    /** La sequía (cada verano desde 2031): el barro agrietado al aire junto a la orilla y el casco negro de una barca vieja. */
    private fun DrawScope.sequia(v: VistaArcontes) {
        val borde = ORILLA.filter { it.y >= 136f }
        val seco = borde.map { Offset(it.x + 14f + (it.y - 136f) * 0.3f, it.y) }
        val barro = cerrado(borde + seco.reversed())
        val p = v.p; val c = lerp(ColorArcontes.TIERRA, ColorArcontes.BARRO, 0.3f)
        drawPath(barro, p.arriba(c))
        clipPath(barro) {
            val az = Azar(664L)
            repeat(40) { val q = Offset(az.entre(186f, 290f), az.entre(140f, 287f)); drawLine(p.sombra(c).a(0.7f), q, q + Offset(az.entre(-7f, 7f), az.entre(-2f, 3f)), 0.5f) }
        }
        // El casco viejo, medio enterrado: el lomo negro y unas cuadernas.
        val c0 = Offset(250f, 237f)
        drawPath(cerrado(listOf(c0 + Offset(-18f, 0f), c0 + Offset(-10f, -5f), c0 + Offset(12f, -6f), c0 + Offset(20f, -1f), c0 + Offset(18f, 2f), c0 + Offset(-16f, 3f))), p.frente(ColorArcontes.BREA))
        for (i in 0 until 5) drawLine(p.medio(ColorArcontes.BREA), c0 + Offset(-10f + 6f * i, -4.5f), c0 + Offset(-11f + 6f * i, -10f + (i % 2)), 1f, StrokeCap.Round)
    }
}
