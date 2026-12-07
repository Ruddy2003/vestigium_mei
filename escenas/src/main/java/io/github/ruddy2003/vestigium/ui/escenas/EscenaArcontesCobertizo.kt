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
import io.github.ruddy2003.vestigium.ui.escenas.LuzArcontes.punto
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.cerrado
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.suave
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombraArrojada
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import kotlin.math.cos
import kotlin.math.sin

/**
 * El cobertizo de las ánforas, a unos 17 m, girado en tres cuartos (se ven la fachada larga y el hastial que mira al lago):
 * bajo, con el zócalo de basalto y el adobe encima, dos vanos, el tejado de teja vieja parda a dos aguas con las gaviotas
 * en el caballete; dentro y a su sombra, las ánforas de fondo en punta; el nicho de la lámpara en el hastial; un manto de
 * lana teñida de añil tendido del alero. Delante, al sol, un grupo de ánforas de barro rojizo clavadas en la arena que
 * esperan la caravana, y el camino con los burros cargados de 13 a 17 h. En metros (x, d), como lo de delante.
 */
internal object CobertizoArcontes {
    // La planta: delante a la izquierda y a la derecha, al fondo a la derecha y a la izquierda (x, d).
    private val FI = Offset(-6.9f, 18f); private val FD = Offset(-2.953f, 16.564f); private val BD = Offset(-2.064f, 19.007f); private val BI = Offset(-6.011f, 20.443f)
    private const val ALERO = 2.0f; private const val CUMBRE = 2.75f; private const val ZOCALO = 0.85f

    private val TEJA_VIEJA = lerp(ColorArcontes.TEJA, ColorArcontes.TIERRA, 0.55f)
    private val BARRO_VIEJO = lerp(ColorArcontes.BARRO, ColorArcontes.TIERRA, 0.45f)

    private fun en(q: Offset, z: Float): Offset = SitioArcontes.en(q.x, q.y, z)
    private fun entre(a: Offset, b: Offset, t: Float) = Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)

    /** Lo largo (u) y lo hondo (w) del cobertizo, de un metro. */
    private val U = (FD - FI) / 4.2f
    private val W = (BI - FI) / 2.6f

    /** Los dos vanos de la fachada: de dónde a dónde (0 a 1 a lo largo) y su alto. */
    private val VANOS = listOf(0.12f to 0.36f, 0.56f to 0.8f)
    private const val VANO = 1.65f

    fun DrawScope.cobertizo(v: VistaArcontes) {
        val pie = en(entre(FI, FD, 0.5f), 0f); val p = v.pincel(pie.x, pie.y); val lejos = v.lejos(pie.y) * 0.8f
        val az = Azar(5150L)
        fachada(v, p, lejos, az)
        hastial(v, p, lejos, az)
        tejado(v, p, lejos)
        anforasFuera(p, lejos)
        manto(v, p, lejos)
        if (v.r.dia > 0.4f && v.clima != Clima.TORMENTA) gaviotas(v, p, lejos)
        anforasAlSol(v)
        burros(v)
    }

    /** Un muro: el zócalo de basalto (piedras a hueso, con su luz arriba) y el adobe encima, con grietas y desconchones. */
    private fun DrawScope.muro(contorno: List<Offset>, abajo: (Float) -> Pair<Offset, Offset>, c: (Color) -> Color, az: Azar) {
        val forma = cerrado(contorno)
        drawPath(forma, c(ColorArcontes.ADOBE))
        clipPath(forma) {
            val (z0, z1) = abajo(0f) to abajo(ZOCALO)
            drawPath(cerrado(listOf(z0.first, z0.second, z1.second, z1.first)), c(ColorArcontes.BASALTO))
            for (fila in 0 until 3) {
                val t0 = fila / 3f; val t1 = (fila + 1) / 3f
                var s = az.entre(-0.06f, 0f)
                while (s < 1f) {
                    val w = az.entre(0.07f, 0.13f)
                    val a = abajo(ZOCALO * t1); val b = abajo(ZOCALO * t0)
                    val q0 = entre(a.first, a.second, s); val q1 = entre(a.first, a.second, s + w); val q2 = entre(b.first, b.second, s + w); val q3 = entre(b.first, b.second, s)
                    drawPath(suave(listOf(q0 + Offset(0.3f, 0.3f), q1 + Offset(-0.3f, 0.3f), q2 + Offset(-0.3f, -0.3f), q3 + Offset(0.3f, -0.3f)), cerrar = true, tension = 0.3f),
                        lerp(c(ColorArcontes.BASALTO), c(ColorArcontes.PLOMO), az.entre(0f, 0.3f)))
                    drawLine(c(lerp(ColorArcontes.BASALTO, ColorArcontes.CALIZA, 0.4f)).a(0.6f), q0 + Offset(0.3f, 0.4f), q1 + Offset(-0.3f, 0.4f), 0.4f)
                    s += w
                }
            }
            // El adobe: las grietas, la sombra del alero arriba y un desconchón con los ladrillos.
            val alto = abajo(ALERO)
            for (i in 0 until 4) { val s = az.entre(0.1f, 0.9f); val q = entre(alto.first, alto.second, s); drawLine(c(lerp(ColorArcontes.ADOBE, ColorArcontes.BREA, 0.4f)).a(0.6f), q + Offset(0f, 3f), q + Offset(az.entre(-1.5f, 1.5f), az.entre(7f, 12f)), 0.4f) }
            drawPath(cerrado(listOf(alto.first, alto.second, alto.second + Offset(0f, 3.5f), alto.first + Offset(0f, 3.5f))), ColorArcontes.BREA.a(0.35f))
        }
    }

    /** La fachada larga, de cara: con sus dos vanos oscuros y, dentro, las ánforas en filas que apenas toman luz. */
    private fun DrawScope.fachada(v: VistaArcontes, p: Pincel, lejos: Float, az: Azar) {
        muro(listOf(en(FI, 0f), en(FD, 0f), en(FD, ALERO), en(FI, ALERO)), { z -> en(FI, z) to en(FD, z) }, { p.frente(it, lejos) }, az)
        val dentro = lerp(ColorArcontes.BREA, ColorArcontes.ADOBE, 0.18f)
        for ((a, b) in VANOS) {
            val q0 = en(FI + U * (4.2f * a), 0f); val q1 = en(FI + U * (4.2f * b), 0f); val q2 = en(FI + U * (4.2f * b), VANO); val q3 = en(FI + U * (4.2f * a), VANO)
            val hueco = cerrado(listOf(q0, q1, q2, q3))
            drawPath(hueco, v.l.tono(dentro))
            clipPath(hueco) {
                // Las ánforas de dentro, de pie y apoyadas unas en otras, en dos filas.
                for (fila in 0 until 2) for (i in 0 until 4) {
                    val s = a + (b - a) * (0.14f + 0.24f * i + 0.1f * fila)
                    val base = en(FI + U * (4.2f * s) + W * (0.6f + 0.9f * fila), 0f); val alto = en(FI + U * (4.2f * s) + W * (0.6f + 0.9f * fila), 0.75f)
                    anfora(base, base.y - alto.y, if (i % 2 == 0) 0.06f else -0.05f, v.l.tono(lerp(ColorArcontes.BARRO, ColorArcontes.BREA, 0.55f + 0.2f * fila)), v.l.tono(lerp(ColorArcontes.BARRO, ColorArcontes.ADOBE, 0.3f)).a(0.35f - 0.15f * fila))
                }
            }
            drawLine(p.frente(lerp(ColorArcontes.CEDRO, ColorArcontes.BREA, 0.4f), lejos), q3 + Offset(-1.2f, -0.6f), q2 + Offset(1.2f, -0.6f), 1.6f)        // el dintel
            drawLine(p.sombra(ColorArcontes.BREA, lejos).a(0.5f), q0, q3, 0.6f)
        }
    }

    /** El hastial que mira al lago: el triángulo hasta el caballete y el nicho de la lámpara. */
    private fun DrawScope.hastial(v: VistaArcontes, p: Pincel, lejos: Float, az: Azar) {
        val medio = entre(FD, BD, 0.5f)
        muro(listOf(en(FD, 0f), en(BD, 0f), en(BD, ALERO), en(medio, CUMBRE), en(FD, ALERO)), { z -> en(FD, z) to en(BD, z) }, { p.lado(it, lejos) }, az)
        val nicho = en(medio, 1.35f)
        drawPath(suave(listOf(nicho + Offset(-1.3f, 1.4f), nicho + Offset(-1.3f, -0.6f), nicho + Offset(0f, -1.8f), nicho + Offset(1.3f, -0.6f), nicho + Offset(1.3f, 1.4f)), cerrar = true, tension = 0.3f),
            lerp(ColorArcontes.BREA, ColorArcontes.ADOBE, 0.2f))
    }

    /** El tejado a dos aguas: se ve la de delante, de teja vieja parda, con su vuelo; y el canto del hastial. */
    private fun DrawScope.tejado(v: VistaArcontes, p: Pincel, lejos: Float) {
        val vuelo = 0.3f
        val a = en(FI - U * 0.25f - W * vuelo, ALERO - 0.08f); val b = en(FD + U * 0.25f - W * vuelo, ALERO - 0.08f)
        val c = en(FD + U * 0.25f + W * 1.3f, CUMBRE + 0.06f); val d = en(FI - U * 0.25f + W * 1.3f, CUMBRE + 0.06f)
        val e = en(BD + U * 0.25f + W * vuelo, ALERO - 0.08f)
        // El canto del hastial y el agua de atrás, que solo asoma como un filo.
        drawPath(cerrado(listOf(b, c, e, e + Offset(0f, 1.2f), c + Offset(0f, 1.2f), b + Offset(0f, 1.2f))), p.sombra(TEJA_VIEJA, lejos))
        val agua = cerrado(listOf(a, b, c, d))
        drawPath(agua, Brush.verticalGradient(listOf(p.arriba(lerp(TEJA_VIEJA, ColorArcontes.CALIZA, 0.15f), lejos), p.arriba(TEJA_VIEJA, lejos)), d.y, a.y))
        clipPath(agua) {
            val az = Azar(5151L)
            for (j in 0..30) { val s = j / 30f; drawLine(p.sombra(TEJA_VIEJA, lejos).a(0.55f), entre(a, b, s), entre(d, c, s), 0.55f) }
            for (j in 1..3) { val t = j / 4f; drawLine(p.sombra(TEJA_VIEJA, lejos).a(0.3f), entre(a, d, t), entre(b, c, t), 0.4f) }
            repeat(9) { val s = az.entre(0.05f, 0.95f); val t = az.entre(0.1f, 0.8f); val q = entre(entre(a, b, s), entre(d, c, s), t); mancha(q, az.entre(2f, 5f), 1.2f, lerp(TEJA_VIEJA, if (az.entre(0f, 1f) > 0.5f) ColorArcontes.OLIVO else ColorArcontes.BREA, 0.5f), 0.45f) }
            if (EscenaArcontes.tejasRotas(v.m)) for (q in listOf(0.3f, 0.36f, 0.7f, 0.55f)) {
                val c0 = entre(entre(a, b, q), entre(d, c, q), 0.4f)
                drawPath(cerrado(listOf(c0, c0 + Offset(3.5f, 0f), c0 + Offset(4.2f, -2.6f), c0 + Offset(0.8f, -2.4f))), lerp(ColorArcontes.BREA, ColorArcontes.ADOBE, 0.2f))
            }
        }
        // Las bocas de las tejas en el alero: un festón oscuro.
        for (j in 0..28) { val q = entre(a, b, j / 28f); drawOval(p.sombra(TEJA_VIEJA, lejos), Offset(q.x - 1.1f, q.y - 0.4f), Size(2.2f, 1.6f)) }
        drawLine(p.luz(TEJA_VIEJA, lejos).a(0.5f), d, c, 0.7f)
        if (v.noche > 0.3f) drawLine(ColorArcontes.LUNA.a(0.4f * v.frio * v.noche), d, c, 0.8f)
    }

    /** Una ánfora de fondo en punta, clavada en la arena por la punta ([pie]), de alto [h] y ladeada [giro]. */
    private fun DrawScope.anfora(pie: Offset, h: Float, giro: Float, color: Color, luz: Color) {
        val b = h * 0.2f
        val cs = cos(giro); val sn = sin(giro)
        fun q(x: Float, y: Float) = pie + Offset(x * cs - y * sn, x * sn + y * cs)
        val forma = suave(listOf(q(0f, 0f), q(-0.4f * b, -0.25f * h), q(-b, -0.58f * h), q(-0.86f * b, -0.78f * h), q(-0.3f * b, -0.86f * h), q(-0.28f * b, -h),
            q(0.28f * b, -h), q(0.3f * b, -0.86f * h), q(0.86f * b, -0.78f * h), q(b, -0.58f * h), q(0.4f * b, -0.25f * h)), cerrar = true, tension = 0.4f)
        drawPath(forma, color)
        drawLine(luz, q(-0.6f * b, -0.7f * h), q(-0.55f * b, -0.35f * h), b * 0.4f, StrokeCap.Round)
        drawPath(suave(listOf(q(-0.3f * b, -0.94f * h), q(-0.85f * b, -0.92f * h), q(-0.8f * b, -0.78f * h))), color, style = Stroke(b * 0.18f))
        drawPath(suave(listOf(q(0.3f * b, -0.94f * h), q(0.85f * b, -0.92f * h), q(0.8f * b, -0.78f * h))), color, style = Stroke(b * 0.18f))
    }

    /** Las ánforas de fuera, en la sombra del cobertizo: clavadas por la punta en la arena, contra la fachada y el hastial. */
    private fun DrawScope.anforasFuera(p: Pincel, lejos: Float) {
        val sitios = listOf(0.43f to 0.14f, 0.47f to 0.18f, 0.5f to 0.14f, 0.86f to 0.2f, 0.9f to 0.16f, 0.94f to 0.2f)
        for ((i, s) in sitios.withIndex()) {
            val sitio = FI + U * (4.2f * s.first) - W * s.second
            val pie = en(sitio, 0f); val alto = pie.y - en(sitio, 0.8f).y
            anfora(pie, alto, if (i % 2 == 0) 0.08f else -0.06f, p.sombra(BARRO_VIEJO, lejos), p.luz(lerp(BARRO_VIEJO, ColorArcontes.CALIZA, 0.4f), lejos).a(0.5f))
        }
        val medio = entre(FD, BD, 0.3f) + U * 0.25f
        for (i in 0 until 3) { val sitio = medio + W * (0.5f * i); val pie = en(sitio, 0f); anfora(pie, pie.y - en(sitio, 0.8f).y, -0.1f + 0.08f * i, p.lado(BARRO_VIEJO, lejos), p.luz(BARRO_VIEJO, lejos).a(0.45f)) }
    }

    /** Las ánforas que esperan la caravana, al sol en la arena delante del cobertizo (x, d): dos filas, de atrás adelante. */
    private val AL_SOL = listOf(Offset(-3.25f, 12.6f), Offset(-3.55f, 12.4f), Offset(-2.95f, 12.35f), Offset(-2.7f, 12.05f), Offset(-3.4f, 11.9f), Offset(-3.05f, 11.8f), Offset(-2.42f, 11.7f))

    /** Las ánforas al sol de hoy: el día del ánfora, una menos (la de delante, que es la que está junto a la piedra). */
    fun alSol(m: Momento): List<Offset> = if (ObjetosArcontes.hoyEs(m, "anfora")) AL_SOL.dropLast(1) else AL_SOL

    /**
     * Las ánforas al sol: de barro rojizo, con la cara del sol encendida y la otra en sombra, el cuello y las asas, la
     * marca de la arena en el pie; ladeadas, clavadas por la punta. Una nota de color con uso: esperan la caravana.
     */
    private fun DrawScope.anforasAlSol(v: VistaArcontes) {
        if (EscenaArcontes.provisional(v.m)) return
        for ((i, q) in alSol(v.m).withIndex()) {
            val pie = SitioArcontes.en(q.x, q.y); val h = pie.y - SitioArcontes.en(q.x, q.y, 0.78f).y
            val p = v.pincel(pie.x, pie.y); val lejos = v.lejos(pie.y) * 0.7f
            val barro = lerp(ColorArcontes.BARRO_ROJO, ColorArcontes.ADOBE, 0.12f * (i % 3))
            val giro = 0.07f * sin(i * 2.3f + 0.4f)
            val b = h * 0.2f; val cs = cos(giro); val sn = sin(giro)
            fun e(x: Float, y: Float) = pie + Offset(x * cs - y * sn, x * sn + y * cs)
            val forma = suave(listOf(e(0f, 0f), e(-0.4f * b, -0.25f * h), e(-b, -0.58f * h), e(-0.86f * b, -0.78f * h), e(-0.3f * b, -0.86f * h), e(-0.28f * b, -h),
                e(0.28f * b, -h), e(0.3f * b, -0.86f * h), e(0.86f * b, -0.78f * h), e(b, -0.58f * h), e(0.4f * b, -0.25f * h)), cerrar = true, tension = 0.4f)
            val luces = if (p.solALaDerecha) listOf(p.sombra(barro, lejos), p.medio(barro, lejos), p.luz(barro, lejos)) else listOf(p.luz(barro, lejos), p.medio(barro, lejos), p.sombra(barro, lejos))
            drawPath(forma, Brush.horizontalGradient(luces, pie.x - b, pie.x + b))
            val lado = if (p.solALaDerecha) 1f else -1f
            drawLine(lerp(p.luz(barro, lejos), Color.White, 0.25f).a(0.55f * v.r.dia), e(0.55f * b * lado, -0.72f * h), e(0.5f * b * lado, -0.4f * h), b * 0.25f, StrokeCap.Round)
            drawLine(p.sombra(barro, lejos).a(0.6f), e(-0.3f * b, -0.86f * h), e(0.3f * b, -0.86f * h), 0.5f)                               // el hombro
            for (m in listOf(-1f, 1f)) drawPath(suave(listOf(e(0.3f * b * m, -0.95f * h), e(0.85f * b * m, -0.93f * h), e(0.8f * b * m, -0.78f * h))), p.medio(barro, lejos), style = Stroke(b * 0.18f))
            drawOval(p.sombra(lerp(barro, ColorArcontes.BREA, 0.4f), lejos), Offset(pie.x - b * 0.28f, pie.y - h - b * 0.08f), Size(b * 0.56f, b * 0.16f))   // la boca
            drawOval(p.arriba(ColorArcontes.OCRE_PISADO).a(0.6f), Offset(pie.x - b * 0.6f, pie.y - b * 0.12f), Size(b * 1.2f, b * 0.28f))                  // la arena
            if (v.noche > 0.4f) drawLine(ColorArcontes.LUNA.a(0.3f * v.frio), e(-0.9f * b, -0.6f * h), e(-0.5f * b, -0.25f * h), 0.5f)
        }
    }

    /**
     * El manto de lana teñida de añil, echado de través sobre el alero a secar: más ancho que alto, con el borde en
     * diagonal y la punta de la derecha más larga (sobre el vano), con pliegues sesgados, su orla de dos rayas granates y la mitad de atrás tendida sobre
     * las tejas. Con lluvia o tormenta, recogido.
     */
    private fun DrawScope.manto(v: VistaArcontes, p: Pincel, lejos: Float) {
        if (EscenaArcontes.provisional(v.m) || v.clima == Clima.LLUVIA || v.clima == Clima.TORMENTA) return
        // A lo largo de la fachada (s, de 0 a 1), a la altura z y k metros tejado arriba.
        fun f(s: Float, z: Float, k: Float = 0f) = en(FI + U * (4.2f * s) - W * 0.04f + W * k, z + (CUMBRE - ALERO) / 1.3f * k)
        val s0 = 0.29f; val s1 = 0.62f; val n = 8
        val caida = floatArrayOf(0.17f, 0.2f, 0.25f, 0.29f, 0.36f, 0.42f, 0.52f, 0.66f, 0.74f)
        val arriba = (0..n).map { i -> f(s0 + (s1 - s0) * i / n, ALERO - 0.02f) }
        val borde = (0..n).map { i -> f(s0 + (s1 - s0) * i / n, ALERO - caida[i] + 0.035f * sin(i * 2.3f + 0.4f)) }
        val forma = cerrado(arriba + borde.reversed())
        val tela = ColorArcontes.ANIL
        // Lo de atrás, tendido sobre las tejas: le da el cielo.
        val tejado = cerrado(listOf(f(s0 + 0.01f, ALERO), f(s1 - 0.01f, ALERO), f(s1 - 0.05f, ALERO, 0.34f), f(s0 + 0.04f, ALERO, 0.3f)))
        drawPath(tejado, p.arriba(lerp(tela, ColorArcontes.LINO, 0.1f), lejos))
        drawLine(p.medio(ColorArcontes.GRANATE, lejos).a(0.9f), f(s0 + 0.045f, ALERO, 0.26f), f(s1 - 0.055f, ALERO, 0.3f), 0.7f)
        drawPath(forma, Brush.verticalGradient(listOf(p.frente(lerp(tela, ColorArcontes.LINO, 0.08f), lejos), p.frente(tela, lejos), p.sombra(tela, lejos)), arriba[0].y, borde[n].y))
        clipPath(forma) {
            for (i in 1 until n) {                                                   // los pliegues, sesgados hacia la punta que cae
                val sesgo = Offset(0.25f * i, 0f)
                drawLine(p.sombra(tela, lejos).a(0.55f), arriba[i] + Offset(0.2f, 1.5f), borde[i] + sesgo + Offset(0.4f, 0f), 0.9f)
                drawLine(p.luz(tela, lejos).a(0.35f), arriba[i] + Offset(1.1f, 1.5f), borde[i] + sesgo + Offset(1.3f, 0f), 0.5f)
            }
            for (o in listOf(1.9f, 2.8f)) drawPath(suave(borde.map { it + Offset(0f, -o) }), p.medio(ColorArcontes.GRANATE, lejos).a(0.8f), style = Stroke(0.5f))     // la orla
        }
        drawLine(p.arriba(lerp(tela, ColorArcontes.LINO, 0.15f), lejos), arriba[0] + Offset(-0.3f, -0.4f), arriba[n] + Offset(0.3f, -0.4f), 1.2f, StrokeCap.Round)    // el lomo sobre el canto del alero
        if (v.noche > 0.4f) { drawPath(forma, ColorArcontes.CIELO_ANTIGUO.a(0.35f * v.noche)); drawPath(tejado, ColorArcontes.CIELO_ANTIGUO.a(0.3f * v.noche)) }
    }

    /** Las gaviotas posadas en el caballete, de día: el cuerpo blanco, el ala gris, la cabeza al viento. */
    private fun DrawScope.gaviotas(v: VistaArcontes, p: Pincel, lejos: Float) {
        val cuantas = if (EscenaArcontes.secadero(v.m) > 0.6f) 4 else 2
        val d = en(FI - U * 0.25f + W * 1.3f, CUMBRE + 0.06f); val c = en(FD + U * 0.25f + W * 1.3f, CUMBRE + 0.06f)
        for (i in 0 until cuantas) {
            val q = entre(d, c, 0.15f + 0.22f * i) + Offset(0f, -2.2f)
            val m = if (i % 2 == 0) 1f else -1f
            drawOval(p.luz(ColorArcontes.SAL, lejos), Offset(q.x - 2.4f, q.y - 1.3f), Size(4.8f, 2.6f))
            drawCircle(p.luz(ColorArcontes.SAL, lejos), 1f, q + Offset(2.1f * m, -1.6f))
            drawLine(p.medio(ColorArcontes.PLOMO, lejos), q + Offset(-0.6f * m, -0.6f), q + Offset(-3.2f * m, -0.1f), 1.1f, StrokeCap.Round)
            drawLine(ColorArcontes.LLAMA.a(0.8f), q + Offset(2.9f * m, -1.5f), q + Offset(3.6f * m, -1.3f), 0.5f)
        }
    }

    /**
     * Lo que se mueve: de día, dos gaviotas que se levantan del caballete por turnos (la del extremo, donde no hay ninguna
     * posada), suben aleteando hacia el lago, se hacen pequeñas y se pierden; luego vuelve a empezar. Sin capas.
     */
    fun DrawScope.vivo(v: VistaArcontes, reloj: Float) {
        if (v.r.dia < 0.4f || v.clima == Clima.TORMENTA) return
        val d = en(FI - U * 0.25f + W * 1.3f, CUMBRE + 0.06f); val c = en(FD + U * 0.25f + W * 1.3f, CUMBRE + 0.06f)
        val p = v.pincel(c.x, c.y); val lejos = v.lejos(c.y) * 0.8f
        for (i in 0 until 2) {
            val u = ((reloj / 13f + i * 0.5f) % 1f) / 0.75f
            if (u >= 1f) continue
            val salida = entre(d, c, if (i == 0) 0.93f else 0.04f) + Offset(0f, -2.2f)
            val q = salida + Offset((70f + 40f * i) * u + 4f * sin(u * 6f), -38f * u * (1.5f - u) - 6f * u)
            val ala = 3.4f * (1f - 0.55f * u); val bate = sin(reloj * (9f + i) + i * 2f)
            val color = p.luz(ColorArcontes.SAL, lejos).a((1f - u * u) * v.r.dia)
            val punta = Offset(ala, -ala * (0.25f + 0.45f * bate))
            drawLine(color, q, q + Offset(-ala * 0.45f, -ala * 0.2f * bate), 0.9f * (1f - 0.4f * u), StrokeCap.Round)
            drawLine(color, q + Offset(-ala * 0.45f, -ala * 0.2f * bate), q + Offset(-punta.x, punta.y), 0.7f * (1f - 0.4f * u), StrokeCap.Round)
            drawLine(color, q, q + Offset(ala * 0.45f, -ala * 0.2f * bate), 0.9f * (1f - 0.4f * u), StrokeCap.Round)
            drawLine(color, q + Offset(ala * 0.45f, -ala * 0.2f * bate), q + punta, 0.7f * (1f - 0.4f * u), StrokeCap.Round)
            drawCircle(color, 0.8f * (1f - 0.4f * u), q)
        }
    }

    /** Los burros cargados de ánforas en sus serones, camino del pueblo (de 13 a 17 h). Sin nadie que los lleve. */
    private fun DrawScope.burros(v: VistaArcontes) {
        val n = EscenaArcontes.burros(v.m)
        for (i in 0 until n) {
            val pie = listOf(Offset(151f, 160f), Offset(157f, 151.5f), Offset(163f, 144f))[i]
            val p = v.pincel(pie.x, pie.y); val lejos = v.lejos(pie.y); val k = (pie.y - SitioArcontes.HORIZONTE) / 30f
            val pelo = lerp(ColorArcontes.TIERRA, ColorArcontes.PLOMO, 0.3f); val claro = lerp(pelo, ColorArcontes.LINO, 0.45f)
            // De perfil, hacia la derecha (hacia el pueblo): el lomo largo, la cabeza gacha con sus orejas, la cola.
            val cuerpo = Offset(pie.x, pie.y - 5.2f * k)
            for ((dx, atras) in listOf(-3.4f to true, -2.6f to false, 2.6f to true, 3.4f to false)) drawLine(if (atras) p.sombra(pelo, lejos) else p.medio(pelo, lejos), cuerpo + Offset(dx * k, 1f * k), Offset(pie.x + dx * k + (if (atras) 0.3f else -0.3f) * k, pie.y), 0.75f * k, StrokeCap.Round)
            drawOval(p.lado(pelo, lejos), Offset(cuerpo.x - 4.6f * k, cuerpo.y - 2f * k), Size(9.2f * k, 3.8f * k))
            drawOval(p.luz(claro, lejos).a(0.6f), Offset(cuerpo.x - 3.6f * k, cuerpo.y + 0.6f * k), Size(7.2f * k, 1.1f * k))                      // la panza
            drawLine(p.medio(pelo, lejos), cuerpo + Offset(3.8f * k, -0.8f * k), cuerpo + Offset(5.6f * k, -2.6f * k), 2.2f * k, StrokeCap.Round)      // el cuello
            val cabeza = cuerpo + Offset(6.6f * k, -1.6f * k)
            drawLine(p.medio(pelo, lejos), cuerpo + Offset(5.4f * k, -2.7f * k), cabeza, 1.6f * k, StrokeCap.Round)
            drawCircle(p.luz(claro, lejos), 0.65f * k, cabeza)                                                                                       // el hocico
            for (o in listOf(-0.5f, 0.4f)) drawLine(p.sombra(pelo, lejos), cuerpo + Offset((5.2f + o) * k, -3f * k), cuerpo + Offset((4.7f + o) * k, -5f * k), 0.55f * k, StrokeCap.Round)
            drawLine(p.sombra(pelo, lejos), cuerpo + Offset(-4.4f * k, -0.6f * k), cuerpo + Offset(-5.4f * k, 2.2f * k), 0.4f * k, StrokeCap.Round)  // la cola
            // El serón a este lado y las ánforas tumbadas encima, de través.
            drawPath(cerrado(listOf(cuerpo + Offset(-2.6f * k, -1.6f * k), cuerpo + Offset(1.8f * k, -1.6f * k), cuerpo + Offset(1.5f * k, 1.6f * k), cuerpo + Offset(-2.3f * k, 1.6f * k))), p.lado(ColorArcontes.CANA, lejos))
            drawLine(p.sombra(ColorArcontes.CANA, lejos).a(0.6f), cuerpo + Offset(-2.5f * k, 0f), cuerpo + Offset(1.7f * k, 0f), 0.3f * k)
            drawLine(p.luz(ColorArcontes.BARRO, lejos), cuerpo + Offset(-3f * k, -2.6f * k), cuerpo + Offset(2.4f * k, -2.2f * k), 1.3f * k, StrokeCap.Round)
        }
    }

    // ---------------------------------------------------------------- Sombra y lumbre

    /** La sombra del cobertizo en la arena (la fachada y el hastial, tumbados). */
    fun DrawScope.sombra(v: VistaArcontes, c: Color) {
        val r = v.r; val pie = en(entre(FI, FD, 0.5f), 0f)
        val s = 1f - v.sombra.en(pie.x, pie.y); if (s < 0.05f) return
        val forma = cerrado(listOf(en(FI, 0f), en(FD, 0f), en(BD, 0f), en(BD, ALERO), en(entre(FD, BD, 0.5f), CUMBRE), en(FD, ALERO), en(FI, ALERO)))
        sombraArrojada(r, forma, pie, c.a(s), pie.y - 6f, pie.y - 6f)
        if (EscenaArcontes.provisional(v.m)) return
        for (q in alSol(v.m)) {
            val a = SitioArcontes.en(q.x, q.y); val h = a.y - SitioArcontes.en(q.x, q.y, 0.78f).y; val b = h * 0.2f
            val sa = 1f - v.sombra.en(a.x, a.y); if (sa < 0.05f) continue
            sombraArrojada(r, cerrado(listOf(a, a + Offset(-b, -h * 0.58f), a + Offset(-b * 0.3f, -h), a + Offset(b * 0.3f, -h), a + Offset(b, -h * 0.58f))), a, c.a(sa), a.y - 6f, a.y - 6f)
        }
    }

    /** La lámpara de barro en su nicho del hastial: su charco de luz en la pared, en las ánforas de fuera y en la arena. */
    fun DrawScope.lumbre(v: VistaArcontes) {
        val f = EscenaArcontes.lamparaDelSecadero(v.m) * v.noche
        if (f < 0.02f) return
        val nicho = en(entre(FD, BD, 0.5f), 1.35f)
        resplandor(nicho + Offset(-4f, 8f), 30f, 0.6f * f, ColorArcontes.LLAMA)
        // El charco cálido: en la arena delante del hastial y en el vientre de las ánforas de fuera.
        val suelo = en(entre(FD, BD, 0.3f) + U * 0.4f, 0f)
        mancha(suelo, 28f, 6f, ColorArcontes.LLAMA, 0.5f * f)
        mancha(suelo, 12f, 2.6f, lerp(ColorArcontes.LLAMA, Color.White, 0.3f), 0.4f * f)
        val medio = entre(FD, BD, 0.3f) + U * 0.25f
        for (i in 0 until 3) { val pie = en(medio + W * (0.5f * i), 0f); val alto = pie.y - en(medio + W * (0.5f * i), 0.8f).y; mancha(pie + Offset(-alto * 0.1f, -alto * 0.55f), alto * 0.12f, alto * 0.3f, ColorArcontes.LLAMA, 0.55f * f) }
        drawRect(Brush.verticalGradient(listOf(ColorArcontes.LLAMA.a(0.3f * f), Color.Transparent), nicho.y - 4f, nicho.y + 14f), nicho + Offset(-7f, -4f), Size(14f, 18f))
        punto(nicho + Offset(0f, 0.6f), 0.8f, f)
    }
}
