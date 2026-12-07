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
import io.github.ruddy2003.vestigium.ui.escenas.PintaObjetoArcontes.brillo
import io.github.ruddy2003.vestigium.ui.escenas.PintaObjetoArcontes.contacto
import io.github.ruddy2003.vestigium.ui.escenas.PintaObjetoArcontes.deNoche
import io.github.ruddy2003.vestigium.ui.escenas.PintaObjetoArcontes.luzEn
import io.github.ruddy2003.vestigium.ui.escenas.PintaObjetoArcontes.sombrita
import io.github.ruddy2003.vestigium.ui.escenas.PintaObjetoArcontes.volumen
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.cerrado
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.suave
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Los siete objetos chicos de Eleazar, sobre lo que los sostiene ([Plano]: el centro de su cara de arriba, en metros). Van
 * más grandes que los de verdad para que se lean a tamaño de teléfono **[Aproximación]**, y caben entre −0,17 y +0,11 m
 * del centro (lo de delante) para no pisar lo que la piedra de abrir ya tiene; lo plano (el cuchillo, las hojas) se ve algo
 * más desde arriba de lo que daría la perspectiva, como en un cuadro.
 *
 * - **La lámpara** (×2): de barro cocido, redonda, con el disco de arriba y su agujero para el aceite, y el pico con la
 *   mecha de lino, tiznado. De noche, encendida: la llama, su halo y el charco de luz en la piedra.
 * - **El cuchillo** (×1,8): de hierro, corto y curvo, la hoja gastada en media luna, el mango de olivo envuelto en cuerda,
 *   con la hoja subida en la piedra de afilar (así se le ve la cara).
 * - **Las pesas** (×3): de plomo, dobladas sobre la cuerda del borde de una red (con un trozo de malla), y dos sueltas.
 * - **La aguja** (×3): de hueso, larga como un dedo, con su ojo grande y la punta roma, enhebrada, junto al ovillo de lino
 *   y sobre el trozo de red que se remienda.
 * - **El cesto** (×1,2): de juncos, con el pescado revuelto (plata con el lomo azul) que asoma por la boca.
 * - **Las hojas** (×1,2): dos hojas de papiro sobre una tablilla (la piedra está mojada), con renglones de trazos que no son
 *   letras, la caña con la punta negra, el tintero de hollín y una piedrecita encima por el viento.
 * - **El amuleto** (×4): una piedra verde ovalada y pulida, con su anilla de bronce y el cordón de cuero, sobre su bolsita
 *   de lino; el grabado apenas se insinúa, sin figura.
 */
internal object ChicosArcontes {
    private val C = ColorArcontes
    private val K = ColorObjetoArcontes
    private val PI_F = PI.toFloat()

    /** La cara de arriba de lo que sostiene a un chico, vista desde quien mira: [x] a la derecha, [z] hacia el fondo y [h] hacia arriba, en metros. */
    class Plano(val o: Offset, val u: Float, val aplasta: Float) {
        fun q(x: Float, z: Float, h: Float = 0f) = Offset(o.x + x * u, o.y - (z * aplasta + h) * u)

        /** Los puntos del círculo de radio [r] a la altura [h], de [a0] a [a1] (0, la derecha; π/2, delante; −π/2, detrás). */
        fun anillo(x: Float, z: Float, h: Float, r: Float, a0: Float, a1: Float, n: Int = 16): List<Offset> =
            (0..n).map { i -> val t = a0 + (a1 - a0) * i / n; q(x + r * cos(t), z - r * sin(t), h) }

        /** El mismo plano, visto más desde arriba (para lo plano). */
        fun conAplasta(a: Float) = Plano(o, u, maxOf(aplasta, a))
    }

    fun DrawScope.chico(id: String, lo: LuzObjetoArcontes, sobre: Offset, u: Float, aplasta: Float, encendida: Float) {
        val pl = Plano(sobre, u, aplasta)
        if (id == "lampara") lampara(lo, pl, encendida)
        if (id == "cuchillo") cuchillo(lo, pl)
        if (id == "pesa") pesas(lo, pl)
        if (id == "aguja") aguja(lo, pl)
        if (id == "cesto") cesto(lo, pl)
        if (id == "hojas") hojas(lo, pl.conAplasta(0.6f))
        if (id == "amuleto") amuleto(lo, pl)
    }

    /** La silueta de un cuerpo de revolución de [perfil] (alto y radio, de abajo arriba) en ([x], [z]). */
    private fun cuerpo(pl: Plano, x: Float, z: Float, perfil: List<Pair<Float, Float>>): Path {
        val (h0, r0) = perfil.first(); val (h1, r1) = perfil.last()
        val der = perfil.map { (h, r) -> pl.q(x + r, z, h) }
        val izq = perfil.reversed().map { (h, r) -> pl.q(x - r, z, h) }
        return suave(der + pl.anillo(x, z, h1, r1, 0f, -PI_F, 12).drop(1).dropLast(1) + izq + pl.anillo(x, z, h0, r0, PI_F, 0f, 12).drop(1).dropLast(1), cerrar = true, tension = 0.3f)
    }

    private fun disco(pl: Plano, x: Float, z: Float, h: Float, r: Float): Path = cerrado(pl.anillo(x, z, h, r, 0f, 2f * PI_F, 24).dropLast(1))

    /** Un tizne: una mancha oscura de borde blando. */
    private fun DrawScope.tizne(c: Offset, rx: Float, ry: Float, color: Color, alfa: Float) =
        drawOval(Brush.radialGradient(listOf(color.a(alfa), color.a(alfa * 0.5f), color.a(0f)), c, maxOf(rx, ry)), Offset(c.x - rx, c.y - ry), Size(2f * rx, 2f * ry))

    // ---------------------------------------------------------------- La lámpara

    private const val LX = -0.06f
    private val LAMPARA = listOf(0f to 0.038f, 0.012f to 0.058f, 0.026f to 0.066f, 0.04f to 0.062f, 0.05f to 0.05f, 0.056f to 0.043f)
    private const val LH = 0.056f                                                 // lo alto del disco
    private const val PH = 0.042f                                                 // lo alto del pico
    private const val PICO = 0.068f                                               // el centro de la punta redonda del pico

    /** Dónde arde la llama de la lámpara: en la punta de la mecha. */
    fun llama(sobre: Offset, u: Float, aplasta: Float): Offset = Plano(sobre, u, aplasta).q(PICO + 0.006f, 0f, PH + 0.016f)

    /**
     * La lámpara de barro: el cuerpo redondo con el disco de arriba, su anillo y el agujero del aceite; el pico con la mecha
     * de lino y el tizne. Con [encendida], la llama, su halo, el charco de luz en lo que la sostiene, el barro encendido del
     * lado del pico y la sombra del cuerpo hacia el otro lado.
     */
    private fun DrawScope.lampara(lo: LuzObjetoArcontes, pl: Plano, encendida: Float) {
        val p = lo.p; val u = pl.u; val barro = K.BARRO_LAMPARA
        val enc = encendida.coerceIn(0f, 1f)
        val f = llama(pl.o, u, pl.aplasta)
        if (enc > 0.02f) {
            // El charco de luz en la piedra y, hacia el otro lado, la sombra del cuerpo.
            luzEn(pl.q(0.04f, 0f, 0f), 0.5f * u, 0.5f * u * pl.aplasta, C.LLAMA, 0.55f * enc)
            luzEn(pl.q(0.08f, 0f, 0f), 0.16f * u, 0.16f * u * pl.aplasta, C.HALO, 0.5f * enc)
            val s0 = pl.q(LX - 0.02f, 0.01f)
            drawOval(Brush.horizontalGradient(listOf(C.BREA.a(0f), C.BREA.a(0.6f * enc)), s0.x - 0.22f * u, s0.x), Offset(s0.x - 0.22f * u, s0.y - 0.03f * u * pl.aplasta - 0.6f), Size(0.24f * u, 0.06f * u * pl.aplasta + 1.2f))
        }
        sombrita(lo, pl.q(LX + 0.03f, 0f), 0.2f * u, 0.05f * u)
        contacto(lo, pl.q(LX, 0f), 0.11f * u, 0.04f * u * pl.aplasta + 0.8f, 0.6f)
        // El pico: una lengua chata que sale del cuerpo y acaba redonda, con su cara de delante y la de arriba.
        fun bordePico(h: Float, delante: Boolean): List<Offset> {
            val s = if (delante) -1f else 1f
            val ida = listOf(pl.q(LX + 0.04f, s * 0.026f, h), pl.q(PICO - 0.012f, s * 0.019f, h))
            val curva = (0..6).map { i -> val t = s * (PI_F / 2f) * (1f - i / 6f); pl.q(PICO + 0.02f * cos(t), 0.02f * sin(t), h) }
            return ida + curva
        }
        val caraPico = cerrado(bordePico(PH, true) + bordePico(0.012f, true).reversed())
        volumen(lo, caraPico, pl.q(LX, 0f).x, pl.q(PICO + 0.02f, 0f).x, barro)
        // El cuerpo y el disco de arriba, hundido, con su anillo y el agujero del aceite.
        val cuerpo = cuerpo(pl, LX, 0f, LAMPARA)
        val x0 = pl.q(LX - 0.068f, 0f).x; val x1 = pl.q(LX + 0.068f, 0f).x
        volumen(lo, cuerpo, x0, x1, barro)
        drawPath(disco(pl, LX, 0f, LH, 0.043f), p.arriba(barro))
        drawPath(disco(pl, LX, 0f, LH - 0.003f, 0.031f), p.medio(lerp(barro, C.TIERRA, 0.2f)))
        drawPath(suave(pl.anillo(LX, 0f, LH, 0.037f, 0f, 2f * PI_F, 20)), p.luz(barro).a(0.55f), style = Stroke(0.004f * u))
        val agujero = disco(pl, LX - 0.004f, 0.004f, LH - 0.003f, 0.011f)
        drawPath(agujero, C.BREA)
        clipPath(agujero) { drawCircle(lerp(C.CEBADA_MADURA, C.BREA, 0.55f).a(0.8f), 0.006f * u, pl.q(LX - 0.002f, -0.004f, LH - 0.003f)) }   // el aceite
        val arriba = cerrado(bordePico(PH, true) + bordePico(PH, false).reversed())
        drawPath(arriba, p.arriba(barro))
        drawPath(suave(pl.anillo(LX, 0f, 0.04f, 0.062f, 0.2f, PI_F - 0.2f, 12)), p.luz(barro).a(0.45f), style = Stroke(0.004f * u))
        // El tizne del pico, la boca de la mecha y la mecha.
        clipPath(arriba) { tizne(pl.q(PICO, 0f, PH), 0.04f * u, 0.04f * u * pl.aplasta + 0.6f, K.HOLLIN, 0.9f) }
        clipPath(caraPico) { tizne(pl.q(PICO + 0.01f, -0.015f, PH - 0.004f), 0.03f * u, 0.012f * u, K.HOLLIN, 0.6f) }
        drawPath(disco(pl, PICO, 0f, PH + 0.001f, 0.008f), C.BREA)
        drawLine(p.medio(C.LINO), pl.q(PICO, 0f, PH + 0.001f), pl.q(PICO + 0.005f, 0f, PH + 0.012f), 0.009f * u, StrokeCap.Round)
        drawLine(K.HOLLIN, pl.q(PICO + 0.004f, 0f, PH + 0.009f), pl.q(PICO + 0.006f, 0f, PH + 0.014f), 0.009f * u, StrokeCap.Round)
        if (enc <= 0.02f) {
            deNoche(lo, cuerpo, x0, x1, 0.5f)
            return
        }
        // Encendida: el barro se enciende del lado del pico; la llama, su halo.
        clipPath(cuerpo) { luzEn(pl.q(LX + 0.09f, 0f, 0.05f), 0.11f * u, 0.08f * u, C.LLAMA, 0.95f * enc) }
        clipPath(disco(pl, LX, 0f, LH, 0.043f)) { luzEn(pl.q(LX + 0.06f, 0f, LH), 0.08f * u, 0.05f * u, C.HALO, 0.7f * enc) }
        clipPath(arriba) { luzEn(f + Offset(-0.01f * u, 0.015f * u), 0.07f * u, 0.03f * u, C.HALO, 0.85f * enc) }
        clipPath(caraPico) { luzEn(f + Offset(0f, 0.02f * u), 0.06f * u, 0.03f * u, C.LLAMA, 0.6f * enc) }
        luzEn(f + Offset(0f, -0.02f * u), 0.22f * u, 0.22f * u, C.LLAMA, 0.35f * enc)
        luzEn(f + Offset(0f, -0.015f * u), 0.07f * u, 0.07f * u, C.HALO, 0.55f * enc)
        val alto = 0.075f * u; val ancho = 0.026f * u
        fun gota(k: Float): Path = suave(listOf(f + Offset(-ancho * 0.5f * k, 0f), f + Offset(-ancho * 0.45f * k, -alto * 0.35f * k), f + Offset(ancho * 0.08f, -alto * k),
            f + Offset(ancho * 0.45f * k, -alto * 0.38f * k), f + Offset(ancho * 0.48f * k, 0f), f + Offset(0f, ancho * 0.22f * k)), cerrar = true, tension = 0.45f)
        drawPath(gota(1f), lerp(C.LLAMA, C.ANEMONA, 0.18f).a(0.9f * enc))
        drawPath(gota(0.72f), C.HALO.a(0.95f * enc))
        drawPath(gota(0.4f), Color.White.a(0.9f * enc))
        drawOval(lerp(C.ANIL, C.SOMBRA_VIOLETA, 0.5f).a(0.45f * enc), Offset(f.x - ancho * 0.22f, f.y - ancho * 0.12f), Size(ancho * 0.44f, ancho * 0.3f))   // el azul del pie de la llama
    }

    // ---------------------------------------------------------------- El cuchillo

    /**
     * El cuchillo de media luna: el mango de olivo envuelto en cuerda en la piedra y la hoja subida en la piedra de afilar
     * (así se le ve la cara): el lomo curvo, el filo comido hacia dentro con su banda clara, el óxido y la virola.
     */
    private fun DrawScope.cuchillo(lo: LuzObjetoArcontes, pl: Plano) {
        val p = lo.p; val u = pl.u
        // La piedra de afilar: una barrita de arenisca gris, gastada en medio.
        val piedra = lerp(C.PLOMO, C.ARENA, 0.45f)
        val a0 = pl.q(0.03f, -0.01f); val a1 = pl.q(0.17f, 0.02f); val hp = 0.032f * u; val fondo = 0.05f * pl.aplasta * u
        sombrita(lo, pl.q(0f, 0f), 0.36f * u, 0.04f * u)
        contacto(lo, (a0 + a1) / 2f, (a1.x - a0.x) * 1.1f, fondo + 1.5f, 0.55f)
        drawPath(cerrado(listOf(a0 + Offset(0f, -hp), a1 + Offset(0f, -hp), a1, a0)), p.frente(piedra))
        drawPath(cerrado(listOf(a0 + Offset(0f, -hp), a0 + Offset(fondo * 0.4f, -hp - fondo), a1 + Offset(fondo * 0.4f, -hp - fondo), a1 + Offset(0f, -hp))), p.arriba(piedra))
        drawLine(p.luz(piedra).a(0.6f), a0 + Offset(0.5f, -hp), a1 + Offset(-0.5f, -hp), 0.4f)
        // El cuchillo: un eje del cabo del mango a la punta y su normal hacia el lomo.
        val cabo = pl.q(-0.19f, -0.05f, 0.01f); val punta = pl.q(0.18f, 0.03f, 0.06f)
        val eje = punta - cabo; val largo = eje.getDistance(); val e = eje / largo; val n = Offset(e.y, -e.x)
        val talon = 0.46f
        fun q(s: Float, w: Float) = cabo + e * (largo * s) + n * w
        val ancho = 0.05f * u
        fun hojaS(t: Float) = talon + (1f - talon) * t
        // La sombra del cuchillo en la piedra.
        drawLine(C.BREA.a(0.3f), q(0.02f, -ancho * 0.5f), q(0.6f, -ancho * 0.8f), ancho * 0.4f, StrokeCap.Round)
        // La hoja: el lomo combado y el filo comido en media luna, la punta que sube.
        val lomo = listOf(0f to 0.62f, 0.18f to 0.98f, 0.42f to 1.18f, 0.66f to 1.16f, 0.85f to 0.95f, 0.97f to 0.62f, 1.02f to 0.42f).map { (t, w) -> q(hojaS(t), w * ancho * 0.6f) }
        val filo = listOf(0.98f to 0.3f, 0.86f to 0.42f, 0.66f to 0.6f, 0.45f to 0.62f, 0.26f to 0.42f, 0.1f to 0.02f, 0f to -0.42f).map { (t, w) -> q(hojaS(t), w * ancho * 0.6f) }
        val hoja = suave(lomo + filo, cerrar = true, tension = 0.4f)
        drawPath(hoja, Brush.linearGradient(listOf(p.luz(K.HIERRO), p.medio(K.HIERRO), p.sombra(K.HIERRO)), q(0.7f, ancho * 0.7f), q(0.7f, 0f)))
        clipPath(hoja) {
            drawPath(suave(filo.drop(1).dropLast(1).map { it + n * (ancho * 0.1f) }), p.luz(K.FILO).a(0.95f), style = Stroke(ancho * 0.2f, cap = StrokeCap.Round))
            for ((t, w) in listOf(0.25f to 0.85f, 0.5f to 1.0f, 0.36f to 0.7f)) drawCircle(p.medio(K.OXIDO).a(0.7f), ancho * 0.08f, q(hojaS(t), w * ancho * 0.6f))
        }
        drawPath(hoja, p.sombra(C.BREA).a(0.6f), style = Stroke(0.3f))
        brillo(lo, q(hojaS(0.45f), ancho * 0.55f), ancho * 0.8f, ancho * 0.1f, 0.6f)
        deNoche(lo, hoja, q(talon, 0f).x, punta.x, 0.55f, metal = 1f)
        // La virola de hierro y el mango de olivo, envuelto en cuerda.
        drawLine(p.medio(K.HIERRO), q(talon - 0.025f, 0f), q(talon + 0.01f, 0f), ancho * 0.8f, StrokeCap.Butt)
        val mango = suave(listOf(q(0f, ancho * 0.3f), q(talon - 0.025f, ancho * 0.34f), q(talon - 0.025f, -ancho * 0.34f), q(0f, -ancho * 0.3f), q(-0.025f, 0f)), cerrar = true, tension = 0.3f)
        drawPath(mango, Brush.linearGradient(listOf(p.luz(K.OLIVO_MADERA), p.medio(K.OLIVO_MADERA), p.sombra(K.OLIVO_MADERA)), q(0.2f, ancho * 0.34f), q(0.2f, -ancho * 0.34f)))
        clipPath(mango) {
            var s = 0.1f
            while (s < talon - 0.1f) {
                drawLine(p.sombra(K.CUERDA), q(s, -ancho * 0.4f), q(s + 0.04f, ancho * 0.4f), ancho * 0.24f)
                drawLine(p.luz(K.CUERDA), q(s - 0.004f, -ancho * 0.4f), q(s + 0.036f, ancho * 0.4f), ancho * 0.12f)
                s += 0.05f
            }
        }
        drawPath(mango, p.sombra(C.BREA).a(0.5f), style = Stroke(0.3f))
        deNoche(lo, mango, cabo.x, q(talon, 0f).x, 0.4f)
    }

    // ---------------------------------------------------------------- Las pesas

    /**
     * Las pesas de plomo dobladas sobre la cuerda del borde de una red: tres rollitos en la cuerda, con la costura del doblez
     * y el blanco que le sale al plomo; detrás, un trozo de la malla; delante, dos sueltas (una abierta, sin doblar del todo).
     */
    private fun DrawScope.pesas(lo: LuzObjetoArcontes, pl: Plano) {
        val p = lo.p; val u = pl.u
        fun cuerdaEn(x: Float) = pl.q(x, 0.025f * sin(x * 16f + 0.8f), 0.012f)
        val xs = (0..18).map { -0.17f + 0.28f * it / 18f }
        // La malla de detrás, en rombos, que sale de la cuerda.
        val banda = cerrado(xs.map { cuerdaEn(it) } + xs.reversed().map { pl.q(it, 0.13f + 0.02f * sin(it * 9f), 0.004f) })
        sombrita(lo, pl.q(-0.03f, 0.01f), 0.32f * u, 0.03f * u)
        clipPath(banda) {
            var x = -0.4f
            while (x < 0.3f) {
                drawLine(p.medio(C.LINO_CURTIDO).a(0.85f), pl.q(x, 0f, 0.005f), pl.q(x + 0.16f, 0.16f, 0.005f), 0.006f * u)
                drawLine(p.medio(C.LINO_CURTIDO).a(0.85f), pl.q(x + 0.16f, 0f, 0.005f), pl.q(x, 0.16f, 0.005f), 0.006f * u)
                x += 0.04f
            }
        }
        // La cuerda del borde.
        val cuerda = suave(xs.map { cuerdaEn(it) })
        drawPath(cuerda, C.BREA.a(0.4f), style = Stroke(0.02f * u, cap = StrokeCap.Round))
        drawPath(cuerda, p.medio(K.CUERDA), style = Stroke(0.013f * u, cap = StrokeCap.Round))
        drawPath(cuerda, p.luz(K.CUERDA).a(0.6f), style = Stroke(0.004f * u, cap = StrokeCap.Round))
        // Las pesas dobladas sobre la cuerda.
        for ((i, x) in listOf(-0.11f, -0.03f, 0.05f).withIndex()) rollito(lo, cuerdaEn(x - 0.027f), cuerdaEn(x + 0.027f), 0.018f * u, i, cuerda = true)
        // Delante, sueltas: una doblada y otra abierta, de canto.
        rollito(lo, pl.q(-0.14f, -0.1f, 0.016f), pl.q(-0.08f, -0.12f, 0.016f), 0.017f * u, 3, cuerda = false)
        rollito(lo, pl.q(-0.01f, -0.12f, 0.014f), pl.q(0.05f, -0.1f, 0.014f), 0.015f * u, 4, cuerda = false)
    }

    /** Un rollito de plomo de [a] a [b], de radio [r]: tumbado, con la luz arriba, la costura y el albayalde; con [cuerda], la cuerda sale por sus bocas. */
    private fun DrawScope.rollito(lo: LuzObjetoArcontes, a: Offset, b: Offset, r: Float, i: Int, cuerda: Boolean) {
        val p = lo.p
        val d = b - a; val e = d / d.getDistance(); val n = Offset(e.y, -e.x).let { if (it.y > 0f) -it else it }
        val metal = lerp(K.PLOMO_METAL, C.LUNA, 0.3f * lo.luna)
        contacto(lo, (a + b) / 2f + Offset(0f, r * 0.9f), d.getDistance() + r * 2.4f, r * 0.9f, 0.6f)
        drawLine(p.sombra(metal), a, b, r * 2f, StrokeCap.Round)
        drawLine(p.medio(metal), a + n * (r * 0.25f), b + n * (r * 0.25f), r * 1.4f, StrokeCap.Round)
        drawLine(lerp(p.luz(metal), Color.White, 0.15f), a + n * (r * 0.55f), b + n * (r * 0.55f), r * 0.5f, StrokeCap.Round)
        drawLine(p.sombra(C.BREA).a(0.55f), a + n * (r * 0.15f) + e * (r * 0.2f), b + n * (r * 0.15f) - e * (r * 0.2f), maxOf(0.3f, r * 0.12f))    // la costura del doblez
        drawCircle(p.luz(K.ALBAYALDE).a(0.5f + 0.15f * (i % 2)), r * 0.35f, a + d * (0.3f + 0.15f * (i % 3)) + n * (r * 0.2f))
        if (!cuerda) drawOval(p.sombra(C.BREA), Offset(b.x - r * 0.25f, b.y - r * 0.55f), Size(r * 0.5f, r * 1.1f))                                     // la boca, vacía
        deNoche(lo, Path().apply { addOval(androidx.compose.ui.geometry.Rect(minOf(a.x, b.x) - r, minOf(a.y, b.y) - r, maxOf(a.x, b.x) + r, maxOf(a.y, b.y) + r)) },
            minOf(a.x, b.x) - r, maxOf(a.x, b.x) + r, 0.5f, metal = 0.8f)
    }

    // ---------------------------------------------------------------- La aguja

    /**
     * La aguja de hueso, larga como un dedo, con su ojo grande y la punta roma, enhebrada con el hilo del ovillo de lino;
     * debajo, el trozo de red que se remienda, con el roto y sus cabos sueltos.
     */
    private fun DrawScope.aguja(lo: LuzObjetoArcontes, pl: Plano) {
        val p = lo.p; val u = pl.u
        // La red que se remienda: un trozo de malla con un roto.
        val red = suave(listOf(pl.q(-0.17f, -0.07f, 0.003f), pl.q(-0.02f, -0.1f, 0.003f), pl.q(0.1f, -0.06f, 0.003f), pl.q(0.12f, 0.12f, 0.003f), pl.q(-0.15f, 0.13f, 0.003f)), cerrar = true, tension = 0.35f)
        sombrita(lo, pl.q(-0.02f, 0f), 0.3f * u, 0.02f * u)
        clipPath(red) {
            var x = -0.5f
            while (x < 0.4f) {
                drawLine(p.medio(C.LINO_CURTIDO).a(0.9f), pl.q(x, -0.12f, 0.004f), pl.q(x + 0.26f, 0.15f, 0.004f), 0.006f * u)
                drawLine(p.medio(C.LINO_CURTIDO).a(0.9f), pl.q(x + 0.26f, -0.12f, 0.004f), pl.q(x, 0.15f, 0.004f), 0.006f * u)
                x += 0.042f
            }
        }
        val roto = suave(listOf(pl.q(-0.1f, 0.02f), pl.q(-0.03f, -0.02f), pl.q(0.02f, 0.03f), pl.q(-0.05f, 0.07f)), cerrar = true)
        drawPath(roto, p.arriba(C.BASALTO_MOJADO).a(0.75f))
        for (k in 0 until 4) { val c = pl.q(-0.08f + 0.03f * k, 0.03f + 0.02f * sin(k * 2.1f)); drawLine(p.luz(C.LINO_CURTIDO).a(0.8f), c, c + Offset(0.008f * u, -0.016f * u), 0.005f * u, StrokeCap.Round) }
        // El ovillo de lino, con sus vueltas.
        val ov = pl.q(0.07f, 0.07f, 0.04f); val ro = 0.042f * u
        contacto(lo, pl.q(0.07f, 0.07f), ro * 2.1f, ro * 0.6f, 0.55f)
        val bola = Path().apply { addOval(androidx.compose.ui.geometry.Rect(ov, ro)) }
        drawPath(bola, Brush.radialGradient(listOf(p.luz(C.LINO), p.medio(C.LINO), p.sombra(C.LINO)), ov + Offset(lo.lado * ro * 0.35f, -ro * 0.35f), ro * 1.6f))
        clipPath(bola) {
            for (k in 0 until 9) {
                val ang = k * 0.7f; val c = ov + Offset(cos(ang) * ro * 0.3f, sin(ang) * ro * 0.3f)
                drawOval(p.sombra(C.LINO).a(0.45f), Offset(c.x - ro * 1.1f, c.y - ro * (0.35f + 0.08f * (k % 3))), Size(ro * 2.2f, ro * (0.7f + 0.16f * (k % 3))), style = Stroke(0.25f))
            }
        }
        deNoche(lo, bola, ov.x - ro, ov.x + ro, 0.4f)
        // La aguja: del ojo (gordo, subido en el ovillo) a la punta roma.
        val ojoFin = pl.q(0.035f, 0.045f, 0.03f); val pta = pl.q(-0.15f, -0.04f, 0.006f)
        val largo = (pta - ojoFin).getDistance(); val e = (pta - ojoFin) / largo; val n = Offset(e.y, -e.x)
        fun q(s: Float, w: Float) = ojoFin + e * (largo * s) + n * w
        val g = 0.026f * u
        val cuerpo = suave(listOf(q(-0.03f, 0f), q(0f, g * 0.5f), q(0.3f, g * 0.48f), q(0.75f, g * 0.36f), q(0.95f, g * 0.3f), q(1.01f, 0f), q(0.95f, -g * 0.3f), q(0.75f, -g * 0.36f),
            q(0.3f, -g * 0.48f), q(0f, -g * 0.5f)), cerrar = true, tension = 0.4f)
        drawLine(C.BREA.a(0.35f), q(0.08f, -g * 0.8f) + Offset(0f, 0.015f * u), q(0.97f, -g * 0.3f) + Offset(0f, 0.006f * u), g * 0.6f, StrokeCap.Round)
        drawPath(cuerpo, Brush.linearGradient(listOf(p.luz(K.HUESO), p.medio(K.HUESO), p.sombra(K.HUESO)), q(0.4f, g * 0.5f), q(0.4f, -g * 0.5f)))
        val ojo = suave(listOf(q(0.06f, 0f), q(0.12f, g * 0.2f), q(0.22f, 0f), q(0.12f, -g * 0.2f)), cerrar = true)
        drawPath(ojo, p.sombra(C.BREA))
        drawPath(cuerpo, p.sombra(C.BREA).a(0.5f), style = Stroke(0.3f))
        brillo(lo, q(0.5f, g * 0.2f), g * 2.2f, g * 0.13f, 0.5f)
        deNoche(lo, cuerpo, minOf(pta.x, ojoFin.x), maxOf(pta.x, ojoFin.x), 0.4f)
        // El hilo: del ovillo, por el ojo, y la cola que cae a la red.
        val hilo = Path().apply {
            val a = ov + Offset(-ro * 0.5f, ro * 0.6f); val b = q(0.14f, 0f)
            moveTo(a.x, a.y); cubicTo(a.x - 0.03f * u, a.y + 0.02f * u, b.x + 0.02f * u, b.y + 0.03f * u, b.x, b.y)
            val c = q(0.35f, -g * 1.6f) + Offset(0f, 0.02f * u)
            cubicTo(b.x - 0.01f * u, b.y + 0.01f * u, c.x + 0.02f * u, c.y - 0.02f * u, c.x, c.y)
        }
        drawPath(hilo, p.luz(C.LINO).a(0.9f), style = Stroke(0.006f * u, cap = StrokeCap.Round))
    }

    // ---------------------------------------------------------------- El cesto

    private const val CX = -0.08f; private const val CT = 0.17f; private const val CB = 0.135f; private const val CH = 0.18f

    /** El cesto de juncos con su borde trenzado y el pescado revuelto que asoma: plata con el lomo azul, cabezas y colas. */
    private fun DrawScope.cesto(lo: LuzObjetoArcontes, pl: Plano) {
        val p = lo.p; val u = pl.u
        sombrita(lo, pl.q(CX, 0f), 0.36f * u, 0.08f * u)
        contacto(lo, pl.q(CX, 0f), 2f * CB * u * 1.05f, 1.6f * CB * pl.aplasta * u + 1f, 0.45f)
        val cuerpo = cuerpo(pl, CX, 0f, listOf(0f to CB, CH * 0.5f to (CB + CT) / 2f + 0.006f, CH to CT))
        val x0 = pl.q(CX - CT, 0f).x; val x1 = pl.q(CX + CT, 0f).x
        // La boca: el fondo oscuro de dentro y el pescado.
        val boca = disco(pl, CX, 0f, CH, CT * 0.94f)
        drawPath(boca, p.sombra(lerp(K.CUERDA, C.BREA, 0.5f)))
        val az = Azar(4401L)
        val peces = (0 until 8).map { i -> floatArrayOf(az.entre(-0.11f, 0.11f), az.entre(-0.06f, 0.1f), az.entre(-0.9f, 0.9f) + if (i % 2 == 0) PI_F else 0f, az.entre(0.12f, 0.21f), az.entre(0.015f, 0.06f)) }
            .sortedByDescending { it[1] - it[4] }
        for (f in peces) pez(lo, pl.q(CX + f[0], f[1], CH + f[4]), f[3] * u, f[2])
        // El cuerpo, tejido: las vueltas del junco y los palos.
        volumen(lo, cuerpo, x0, x1, C.JUNCO)
        clipPath(cuerpo) {
            for (i in 1..7) {
                val h = CH * i / 8f; val r = CB + (CT - CB) * i / 8f
                drawPath(suave(pl.anillo(CX, 0f, h, r, 0.05f, PI_F - 0.05f, 12)), p.sombra(C.JUNCO).a(0.55f), style = Stroke(0.007f * u))
                drawPath(suave(pl.anillo(CX, 0f, h + 0.009f, r, 0.1f, PI_F - 0.1f, 12)), p.luz(C.JUNCO).a(0.35f), style = Stroke(0.004f * u))
            }
            for (j in 1 until 11) {
                val t = PI_F * j / 11f
                drawLine(p.sombra(C.JUNCO).a(0.4f), pl.q(CX + CB * cos(t), -CB * sin(t)), pl.q(CX + CT * cos(t), -CT * sin(t), CH), 0.004f * u)
            }
        }
        deNoche(lo, cuerpo, x0, x1, 0.4f)
        // El borde trenzado.
        val borde = suave(pl.anillo(CX, 0f, CH, CT, 0f, 2f * PI_F, 24), cerrar = true)
        drawPath(borde, p.medio(lerp(C.JUNCO, K.CUERDA, 0.3f)), style = Stroke(0.028f * u))
        drawPath(suave(pl.anillo(CX, 0f, CH + 0.008f, CT, 0.2f, PI_F - 0.2f, 12)), p.luz(C.JUNCO).a(0.7f), style = Stroke(0.009f * u))
        for (k in 0 until 16) {
            val t = 2f * PI_F * k / 16f; val c = pl.q(CX + CT * cos(t), -CT * sin(t), CH)
            drawLine(p.sombra(C.JUNCO).a(0.6f), c + Offset(-0.008f * u, -0.008f * u), c + Offset(0.008f * u, 0.008f * u), 0.004f * u)
        }
        // Lo que cuelga por delante: un pez echado sobre el borde y una cola.
        pez(lo, pl.q(CX + 0.08f, -CT * 0.9f, CH + 0.01f), 0.18f * u, 0.45f)
        pez(lo, pl.q(CX - 0.09f, -CT * 0.7f, CH + 0.015f), 0.15f * u, PI_F + 0.25f)
    }

    /**
     * Un pez de perfil, de [largo] unidades, girado [giro] radianes alrededor de [c]: el lomo azul, el costado de plata con su
     * raya clara, el vientre blanco, el ojo, la cola y un brillo.
     */
    private fun DrawScope.pez(lo: LuzObjetoArcontes, c: Offset, largo: Float, giro: Float) {
        val p = lo.p
        val e = Offset(cos(giro), sin(giro) * 0.55f).let { it / it.getDistance() }; val n = Offset(e.y, -e.x).let { if (it.y > 0f) -it else it }
        val alto = largo * 0.24f
        fun q(s: Float, t: Float) = c + e * (s * largo * 0.5f) + n * (t * alto * 0.5f)
        val luna = 0.6f * lo.luna
        val plata = lerp(p.luz(C.PEZ), C.LUNA, luna)
        val lomo = lerp(p.medio(C.PEZ_LOMO), C.LUNA, luna * 0.3f)
        val vientre = lerp(p.medio(lerp(C.PEZ, C.SAL, 0.4f)), C.LUNA, luna * 0.5f)
        val cola = cerrado(listOf(q(0.8f, 0f), q(1.22f, 0.9f), q(1.1f, 0f), q(1.22f, -0.85f)))
        val cuerpo = suave(listOf(q(-1f, 0.05f), q(-0.7f, 0.9f), q(0f, 1.05f), q(0.6f, 0.6f), q(0.84f, 0f), q(0.6f, -0.45f), q(0f, -0.62f), q(-0.7f, -0.45f)), cerrar = true, tension = 0.4f)
        drawPath(cola, lomo)
        drawPath(cuerpo, Brush.linearGradient(0f to lomo, 0.35f to lerp(lomo, plata, 0.55f), 0.55f to plata, 0.72f to lerp(plata, Color.White, 0.35f), 1f to vientre, start = q(0f, 1.05f), end = q(0f, -0.62f)))
        drawLine(p.sombra(C.PEZ_LOMO).a(0.6f), q(-0.55f, 0.75f), q(-0.5f, -0.4f), maxOf(0.3f, largo * 0.012f))
        drawCircle(C.BREA, maxOf(0.35f, alto * 0.12f), q(-0.75f, 0.2f))
        drawLine(lerp(plata, Color.White, 0.7f).a(0.85f), q(-0.35f, 0.25f), q(0.5f, 0.2f), maxOf(0.35f, largo * 0.02f), StrokeCap.Round)
        drawCircle(Color.White.a(0.9f * (1f - 0.5f * lo.noche)), maxOf(0.35f, alto * 0.1f), q(-0.1f, 0.5f))
    }

    // ---------------------------------------------------------------- Las hojas

    /**
     * Las hojas de papiro en su tablilla: la de abajo con la punta enrollada, la de arriba con los renglones de trazos (que no
     * son letras: rayas cortas y largas, alguna curva) y una esquina rota; la caña con la punta negra, el tintero y la piedrecita.
     */
    private fun DrawScope.hojas(lo: LuzObjetoArcontes, pl: Plano) {
        val p = lo.p; val u = pl.u
        // La tablilla, con su canto.
        val t = listOf(pl.q(-0.17f, -0.1f, 0.012f), pl.q(0.08f, -0.1f, 0.012f), pl.q(0.08f, 0.1f, 0.012f), pl.q(-0.17f, 0.1f, 0.012f))
        sombrita(lo, pl.q(-0.04f, -0.02f), 0.3f * u, 0.02f * u)
        contacto(lo, pl.q(-0.045f, -0.1f), 0.27f * u, 0.022f * u, 0.5f)
        drawPath(cerrado(listOf(t[0], t[1], t[1] + Offset(0f, 0.012f * u), t[0] + Offset(0f, 0.012f * u))), p.frente(K.TABLA))
        val tabla = cerrado(t)
        drawPath(tabla, p.arriba(K.TABLA))
        clipPath(tabla) { for (k in 0 until 5) drawLine(p.sombra(K.TABLA).a(0.35f), pl.q(-0.18f, -0.09f + 0.045f * k, 0.012f), pl.q(0.09f, -0.085f + 0.045f * k, 0.012f), 0.3f) }
        // Las dos hojas: la de abajo (con la punta enrollada) y la de arriba.
        fun hoja(x0: Float, z0: Float, x1: Float, z1: Float, giro: Float): List<Offset> {
            val cx = (x0 + x1) / 2f; val cz = (z0 + z1) / 2f; val c = cos(giro); val s = sin(giro)
            return listOf(x0 to z0, x1 to z0, x1 to z1, x0 to z1).map { (x, z) -> val dx = x - cx; val dz = z - cz; pl.q(cx + dx * c - dz * s, cz + dx * s + dz * c, 0.014f) }
        }
        val papiro = p.arriba(K.PAPIRO)
        val baja = hoja(-0.15f, -0.07f, 0.06f, 0.09f, 0.08f)
        drawPath(cerrado(baja), lerp(papiro, p.sombra(K.PAPIRO), 0.25f))
        drawLine(p.luz(K.PAPIRO), baja[1], baja[2], 0.018f * u, StrokeCap.Round)                                               // lo enrollado
        drawLine(p.sombra(K.PAPIRO).a(0.6f), baja[1] + Offset(0.007f * u, 0f), baja[2] + Offset(0.007f * u, 0f), 0.005f * u)
        val alta = hoja(-0.13f, -0.09f, 0.07f, 0.07f, -0.05f)
        // La esquina de delante a la izquierda, rota.
        val rota = listOf(alta[0] + (alta[1] - alta[0]) * 0.16f, alta[0] + (alta[1] - alta[0]) * 0.09f + Offset(0f, -0.01f * u), alta[0] + (alta[3] - alta[0]) * 0.1f + Offset(0.008f * u, 0f),
            alta[0] + (alta[3] - alta[0]) * 0.2f)
        val hojaAlta = cerrado(rota + listOf(alta[3], alta[2], alta[1]))
        drawPath(hojaAlta, papiro)
        clipPath(hojaAlta) {
            // Las fibras: las de un sentido y las del otro, apenas.
            for (k in 0 until 12) { val s = k / 11f; drawLine(p.sombra(K.PAPIRO).a(0.12f), alta[0] + (alta[3] - alta[0]) * s, alta[1] + (alta[2] - alta[1]) * s, 0.25f) }
            for (k in 0 until 14) { val s = k / 13f; drawLine(p.luz(K.PAPIRO).a(0.15f), alta[0] + (alta[1] - alta[0]) * s, alta[3] + (alta[2] - alta[3]) * s, 0.25f) }
            // Los renglones: trazos de tinta de hollín, cortos y largos, alguno curvo; no son letras.
            val az = Azar(7719L); val tinta = lerp(K.HOLLIN, p.sombra(K.PAPIRO), 0.3f).a(0.6f)
            for (r in 0 until 5) {
                val zr = 0.8f - r * 0.15f
                var s = 0.12f + az.entre(0f, 0.05f)
                val fin = if (r == 4) 0.5f else 0.88f
                while (s < fin) {
                    val l = az.entre(0.03f, 0.1f)
                    val a = alta[0] + (alta[1] - alta[0]) * s + (alta[3] - alta[0]) * zr
                    val b = alta[0] + (alta[1] - alta[0]) * (s + l) + (alta[3] - alta[0]) * (zr + az.entre(-0.02f, 0.02f))
                    if (az.real() < 0.3f) drawPath(Path().apply { moveTo(a.x, a.y); cubicTo(a.x, a.y - 0.008f * u, b.x, b.y - 0.008f * u, b.x, b.y) }, tinta, style = Stroke(0.003f * u, cap = StrokeCap.Round))
                    else drawLine(tinta, a, b, 0.003f * u, StrokeCap.Round)
                    s += l + az.entre(0.02f, 0.05f)
                }
            }
        }
        drawPath(hojaAlta, p.sombra(K.PAPIRO).a(0.5f), style = Stroke(0.3f))
        deNoche(lo, hojaAlta, alta[0].x, alta[2].x, 0.35f)
        // La piedrecita encima, por el viento.
        val pd = pl.q(-0.1f, 0.05f, 0.026f)
        contacto(lo, pl.q(-0.1f, 0.045f, 0.014f), 0.05f * u, 0.014f * u, 0.5f)
        val guija = lerp(C.CALIZA, C.PLOMO, 0.3f)
        drawOval(Brush.radialGradient(listOf(p.luz(guija), p.medio(guija), p.sombra(guija)), pd + Offset(lo.lado * 0.008f * u, -0.01f * u), 0.03f * u), Offset(pd.x - 0.025f * u, pd.y - 0.014f * u), Size(0.05f * u, 0.028f * u))
        // El tintero de barro con la tinta negra, detrás a la derecha, y la caña con la punta mojada.
        val tx = 0.11f; val tz = 0.05f
        contacto(lo, pl.q(tx, tz), 0.07f * u, 0.02f * u, 0.55f)
        val tintero = lerp(C.BARRO, C.BREA, 0.3f)
        val tin = cuerpo(pl, tx, tz, listOf(0f to 0.024f, 0.016f to 0.028f, 0.032f to 0.025f))
        volumen(lo, tin, pl.q(tx - 0.028f, tz).x, pl.q(tx + 0.028f, tz).x, tintero)
        drawPath(disco(pl, tx, tz, 0.032f, 0.025f), p.arriba(tintero))
        val tinta = disco(pl, tx, tz, 0.031f, 0.018f)
        drawPath(tinta, C.BREA)
        brillo(lo, pl.q(tx + 0.006f * lo.lado, tz + 0.005f, 0.031f), 0.005f * u, 0.0025f * u, 0.6f)
        val c0 = pl.q(-0.05f, -0.12f, 0.018f); val c1 = pl.q(0.1f, 0.0f, 0.03f)
        drawLine(C.BREA.a(0.35f), c0 + Offset(0f, 0.008f * u), c1 + Offset(0f, 0.008f * u), 0.01f * u, StrokeCap.Round)
        drawLine(p.medio(C.CANA), c0, c1, 0.01f * u, StrokeCap.Round)
        drawLine(p.luz(C.CANA).a(0.7f), c0 + Offset(0f, -0.003f * u), c1 + Offset(0f, -0.003f * u), 0.0035f * u, StrokeCap.Round)
        for (s in listOf(0.35f, 0.7f)) { val q = c0 + (c1 - c0) * s; drawLine(p.sombra(C.CANA), q + Offset(-0.003f * u, -0.005f * u), q + Offset(0.003f * u, 0.005f * u), 0.004f * u) }
        drawLine(K.HOLLIN, c1, c1 + (c0 - c1) * 0.08f, 0.008f * u, StrokeCap.Round)                                            // la punta, mojada de tinta
    }

    // ---------------------------------------------------------------- El amuleto

    /**
     * El amuleto: una piedra verde ovalada y pulida (jaspe), con su anilla de bronce y el cordón de cuero en un lazo flojo,
     * recostada en la bolsita de lino de donde sale. El grabado, apenas: tres rayas finas que no hacen figura.
     */
    private fun DrawScope.amuleto(lo: LuzObjetoArcontes, pl: Plano) {
        val p = lo.p; val u = pl.u
        val bronce = lerp(C.COBRE, C.CEBADA_MADURA, 0.4f)
        // La bolsita de lino, aplastada, detrás a la izquierda, con la boca fruncida.
        val b = pl.q(-0.1f, 0.06f)
        sombrita(lo, pl.q(-0.05f, 0.02f), 0.26f * u, 0.04f * u)
        contacto(lo, b + Offset(0f, 0.008f * u), 0.15f * u, 0.03f * u, 0.5f)
        val bolsa = suave(listOf(b + Offset(-0.07f * u, 0f), b + Offset(-0.068f * u, -0.028f * u), b + Offset(-0.035f * u, -0.045f * u), b + Offset(0.01f * u, -0.04f * u),
            b + Offset(0.045f * u, -0.05f * u), b + Offset(0.065f * u, -0.024f * u), b + Offset(0.068f * u, 0.003f * u), b + Offset(0f, 0.008f * u)), cerrar = true, tension = 0.4f)
        volumen(lo, bolsa, b.x - 0.07f * u, b.x + 0.07f * u, C.LINO, 0.8f)
        clipPath(bolsa) { for (k in 0 until 4) drawLine(p.sombra(C.LINO).a(0.45f), b + Offset((-0.05f + 0.03f * k) * u, -0.04f * u), b + Offset((-0.045f + 0.034f * k) * u, 0f), 0.005f * u, StrokeCap.Round) }
        drawLine(p.sombra(C.LINO), b + Offset(0.035f * u, -0.046f * u), b + Offset(0.064f * u, -0.024f * u), 0.008f * u, StrokeCap.Round)
        deNoche(lo, bolsa, b.x - 0.07f * u, b.x + 0.07f * u, 0.35f)
        // La piedra, tumbada delante de la bolsa: ovalada a lo ancho.
        val g = pl.q(0.0f, -0.03f, 0.02f); val rx = 0.06f * u; val ry = 0.034f * u
        val anilla = Offset(g.x - rx - 0.01f * u, g.y - 0.002f * u)
        // El cordón de cuero: sale de la bolsa, pasa por la anilla y da una vuelta floja por delante.
        val cuero = lerp(C.LINO_CURTIDO, C.BREA, 0.35f)
        val cordon = Path().apply {
            val a0 = b + Offset(0.05f * u, -0.035f * u)
            moveTo(a0.x, a0.y)
            cubicTo(a0.x - 0.03f * u, a0.y + 0.04f * u, anilla.x - 0.03f * u, anilla.y - 0.02f * u, anilla.x, anilla.y)
            val f0 = pl.q(-0.15f, -0.1f); val f1 = pl.q(0.06f, -0.13f); val f2 = pl.q(0.1f, -0.04f)
            cubicTo(anilla.x - 0.05f * u, anilla.y + 0.02f * u, f0.x - 0.01f * u, f0.y - 0.02f * u, f0.x, f0.y)
            cubicTo(f0.x + 0.05f * u, f0.y + 0.02f * u, f1.x - 0.05f * u, f1.y + 0.01f * u, f1.x, f1.y)
            cubicTo(f1.x + 0.03f * u, f1.y - 0.01f * u, f2.x, f2.y + 0.01f * u, f2.x, f2.y)
        }
        drawPath(cordon, C.BREA.a(0.3f), style = Stroke(0.015f * u, cap = StrokeCap.Round))
        drawPath(cordon, p.medio(cuero), style = Stroke(0.009f * u, cap = StrokeCap.Round))
        drawPath(cordon, p.luz(cuero).a(0.45f), style = Stroke(0.003f * u, cap = StrokeCap.Round))
        // La anilla de bronce, de lado; la piedra, su sombra y su luz.
        drawOval(p.sombra(bronce), Offset(anilla.x - 0.012f * u, anilla.y - 0.01f * u), Size(0.024f * u, 0.02f * u), style = Stroke(0.007f * u))
        drawOval(p.luz(bronce), Offset(anilla.x - 0.012f * u, anilla.y - 0.011f * u), Size(0.024f * u, 0.02f * u), style = Stroke(0.003f * u))
        contacto(lo, g + Offset(0.005f * u, ry * 0.8f), rx * 2.2f, ry * 0.8f, 0.6f)
        val oval = Path().apply { addOval(androidx.compose.ui.geometry.Rect(Offset(g.x - rx, g.y - ry), Size(2f * rx, 2f * ry))) }
        val luz = g + Offset(lo.lado * rx * 0.35f, -ry * 0.4f)
        drawPath(oval, Brush.radialGradient(listOf(p.luz(K.GEMA_LUZ), p.medio(K.GEMA), p.sombra(K.GEMA), lerp(p.sombra(K.GEMA), C.BREA, 0.45f)), luz, rx * 1.5f))
        clipPath(oval) {
            // La luz que pasa por la piedra y sale por el otro lado, abajo.
            drawOval(p.luz(K.GEMA_LUZ).a(0.5f), Offset(g.x - lo.lado * rx * 0.55f - rx * 0.35f, g.y + ry * 0.15f), Size(rx * 0.7f, ry * 0.6f))
            // El grabado, apenas: tres rayas finas, sueltas.
            val raya = p.sombra(K.GEMA).a(0.2f); val filo = p.luz(K.GEMA_LUZ).a(0.15f)
            for ((a0, a1) in listOf(Offset(-0.4f, -0.2f) to Offset(0.0f, -0.35f), Offset(-0.15f, 0.08f) to Offset(0.3f, 0.15f), Offset(0.12f, 0.45f) to Offset(0.36f, 0.28f))) {
                val s0 = g + Offset(a0.x * rx, a0.y * ry); val s1 = g + Offset(a1.x * rx, a1.y * ry)
                drawLine(raya, s0, s1, 0.0035f * u, StrokeCap.Round); drawLine(filo, s0 + Offset(0f, 0.003f * u), s1 + Offset(0f, 0.003f * u), 0.002f * u, StrokeCap.Round)
            }
        }
        drawPath(oval, lerp(p.sombra(K.GEMA), C.BREA, 0.5f).a(0.6f), style = Stroke(0.004f * u))
        brillo(lo, luz + Offset(-lo.lado * rx * 0.05f, -ry * 0.05f), rx * 0.26f, ry * 0.15f, 0.95f)
        deNoche(lo, oval, g.x - rx, g.x + rx, 0.55f, metal = 1f)
    }
}
