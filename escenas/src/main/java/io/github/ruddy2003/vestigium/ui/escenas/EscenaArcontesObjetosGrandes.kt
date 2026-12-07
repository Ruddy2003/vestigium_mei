package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.PintaObjetoArcontes.brillo
import io.github.ruddy2003.vestigium.ui.escenas.PintaObjetoArcontes.contacto
import io.github.ruddy2003.vestigium.ui.escenas.PintaObjetoArcontes.deNoche
import io.github.ruddy2003.vestigium.ui.escenas.PintaObjetoArcontes.volumen
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.cerrado
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.suave
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Cosa
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sign
import kotlin.math.sin

/**
 * Los cinco objetos grandes de Eleazar, de pie en el suelo, con perspectiva de ojos a 1,6 m ([Suelo]). Cada uno devuelve
 * una [Cosa]: su silueta (la sombra la tumba quien lo pone) y su pintura. A su tamaño de verdad **[Aproximación]**: lo de
 * dentro (la sal, los plomos) va algo más grueso para que se lea.
 *
 * - **El ánfora**: de barro rojizo, alta y estrecha, con dos asas y el fondo en punta clavado en la arena, las estrías del
 *   torno, la boca tapada con barro (con las huellas de los dedos y un cordel) y el rastro blanco de la salmuera; ladeada
 *   hasta arrimarse a la piedra.
 * - **La sal**: un saco abierto con la boca vuelta y la sal gris y gruesa en montón (cada grano, con su cara de luz), y
 *   delante la piedra de moler de dos ruedas con su palo, empolvada de la sal fina y blanca.
 * - **La red**: la red de echar, redonda, tendida a secar sobre la punta de la piedra: la corona arriba con la cuerda de
 *   tirar enrollada, el cuerpo que cae en pliegues y el borde en el suelo con sus pesas de plomo; se ve a través de ella.
 * - **La jarra**: grande, de barro claro, panzuda y de base plana, con la boca tapada con un plato; el barro suda (la mitad
 *   de abajo, más oscura, y la arena mojada alrededor).
 * - **La barca** **[Diseño propio]**: una barca entera no cabe como objeto de primer plano: va su ancla de piedra (una laja
 *   de basalto horadada, que se ve de lado a lado, con verdina y cal de estar en el agua) con la cuerda anudada y enrollada, y su remo tendido en
 *   la arena, con la pala delante y la caña que se va detrás del ancla.
 */
internal object GrandesArcontes {
    private val C = ColorArcontes
    private val K = ColorObjetoArcontes
    private const val OJO = 1.6f
    private val PI_F = PI.toFloat()

    private val BARRO_ANFORA = lerp(C.BARRO_ROJO, C.ADOBE, 0.35f)
    private val ARPILLERA = lerp(C.CANA, C.TIERRA, 0.45f)
    private val SAL_GRIS = lerp(C.SAL, lerp(C.PLOMO, C.TIERRA, 0.55f), 0.34f)    // la sal del mar de la Sal: gris y gruesa
    private val ARENA_PIE = lerp(C.OCRE_PISADO, C.ARENA, 0.45f)
    private val RED = lerp(C.LINO, C.LINO_CURTIDO, 0.45f)
    private val PLATO = lerp(C.BARRO_ROJO, C.BARRO, 0.35f)
    private val ANCLA = lerp(lerp(C.BASALTO, C.PLOMO, 0.72f), C.TIERRA, 0.32f)
    private val VERDINA = lerp(C.CANA_VERDE, C.LAGO_HONDO, 0.45f)

    /**
     * El suelo de un grande, con perspectiva de ojos a [OJO] m: [o] es el pie, [u] las unidades por metro allí y [aplasta]
     * lo que se ve de lo hondo en el suelo (de ahí sale a qué distancia está quien mira). [giro] ladea lo de pie (radianes;
     * positivo, a la derecha) alrededor de [o].
     */
    class Suelo(val o: Offset, val u: Float, val aplasta: Float, val giro: Float = 0f) {
        private val d0 = OJO / aplasta.coerceAtLeast(0.05f)
        private val c = cos(giro); private val s = sin(giro)

        /** El punto a [x] m a la derecha del pie, [z] m hacia el fondo y [h] m de alto. */
        fun q(x: Float, z: Float, h: Float = 0f): Offset {
            val f = d0 / (d0 + z).coerceAtLeast(0.3f)
            val dx = x * u * f; val dy = -OJO * u + (OJO - h) * u * f
            return Offset(o.x + dx * c - dy * s, o.y + dx * s + dy * c)
        }

        /** Los puntos del círculo de radio [r] a la altura [h], de [a0] a [a1] (0, la derecha; π/2, delante; −π/2, detrás). */
        fun anillo(x: Float, z: Float, h: Float, r: Float, a0: Float, a1: Float, n: Int = 16): List<Offset> =
            (0..n).map { i -> val t = a0 + (a1 - a0) * i / n; q(x + r * cos(t), z - r * sin(t), h) }

        fun ladeado(g: Float) = Suelo(o, u, aplasta, g)
    }

    fun grande(id: String, lo: LuzObjetoArcontes, pie: Offset, apoyo: Offset, u: Float, aplasta: Float): Cosa? {
        val s = Suelo(pie, u, aplasta)
        if (id == "anfora") return anfora(lo, s, apoyo)
        if (id == "sal") return sal(lo, s)
        if (id == "red") return red(lo, s, apoyo)
        if (id == "jarra") return jarra(lo, s)
        if (id == "barca") return barca(lo, s, apoyo)
        return null
    }

    // ---------------------------------------------------------------- Lo que comparten

    /** La silueta de un cuerpo de revolución de [perfil] (alto y radio, de abajo arriba) en ([x], [z]). */
    private fun silueta(s: Suelo, x: Float, z: Float, perfil: List<Pair<Float, Float>>): Path {
        val (h0, r0) = perfil.first(); val (h1, r1) = perfil.last()
        val der = perfil.map { (h, r) -> s.q(x + r, z, h) }
        val izq = perfil.reversed().map { (h, r) -> s.q(x - r, z, h) }
        val boca = s.anillo(x, z, h1, r1, 0f, -PI_F, 12)
        val fondo = s.anillo(x, z, h0, r0, PI_F, 0f, 12)
        return suave(der + boca.drop(1).dropLast(1) + izq + fondo.drop(1).dropLast(1), cerrar = true, tension = 0.3f)
    }

    /** La mitad de delante del círculo de radio [r] a la altura [h]. */
    private fun aro(s: Suelo, x: Float, z: Float, h: Float, r: Float, recorte: Float = 0.08f): Path = suave(s.anillo(x, z, h, r, recorte, PI_F - recorte, 14))

    /** El círculo entero de radio [r] a la altura [h]. */
    private fun disco(s: Suelo, x: Float, z: Float, h: Float, r: Float): Path = cerrado(s.anillo(x, z, h, r, 0f, 2f * PI_F, 28).dropLast(1))

    /** El radio del [perfil] a la altura [h]. */
    private fun radio(perfil: List<Pair<Float, Float>>, h: Float): Float {
        for (i in 0 until perfil.size - 1) {
            val (h0, r0) = perfil[i]; val (h1, r1) = perfil[i + 1]
            if (h in h0..h1) return r0 + (r1 - r0) * (h - h0) / (h1 - h0).coerceAtLeast(0.0001f)
        }
        return perfil.last().second
    }

    /** Granos gruesos de sal dentro de [zona]: cada uno con su cara de luz y su canto de sombra. */
    private fun DrawScope.granos(lo: LuzObjetoArcontes, az: Azar, zona: Path, c: Offset, rx: Float, ry: Float, n: Int, g: Float) {
        val p = lo.p; val luna = lo.luna
        clipPath(zona) {
            repeat(n) {
                val q = c + Offset(az.entre(-rx, rx), az.entre(-ry, ry)); val t = g * az.entre(0.55f, 1.25f)
                val tono = lerp(SAL_GRIS, C.SAL, az.real() * 0.55f)
                val grano = cerrado(listOf(q + Offset(0f, -t), q + Offset(t * 0.95f, -t * 0.15f), q + Offset(t * 0.2f, t * 0.7f), q + Offset(-t * 0.85f, t * 0.1f)))
                drawPath(grano, lerp(p.medio(tono), C.LUNA, 0.35f * luna))
                val canto = if (lo.lado > 0f) q + Offset(t * 0.95f, -t * 0.15f) else q + Offset(-t * 0.85f, t * 0.1f)
                drawPath(cerrado(listOf(q + Offset(0f, -t), canto, q + Offset(0f, -t * 0.05f))), lerp(p.luz(lerp(tono, C.SAL, 0.5f)), C.LUNA, 0.4f * luna))
            }
        }
    }

    // ---------------------------------------------------------------- El ánfora

    private val ANFORA = listOf(0f to 0.024f, 0.03f to 0.04f, 0.08f to 0.058f, 0.2f to 0.1f, 0.34f to 0.123f, 0.46f to 0.127f, 0.55f to 0.115f,
        0.61f to 0.088f, 0.645f to 0.056f, 0.67f to 0.043f, 0.72f to 0.04f, 0.738f to 0.048f, 0.752f to 0.05f)

    /** Lo que se ladea un ánfora clavada para arrimarse a [apoyo]: hacia su lado, entre 0,05 y 0,14 radianes. */
    private fun ladeo(s: Suelo, apoyo: Offset, ancho: Float, alto: Float): Float {
        val lado = sign(apoyo.x - s.o.x).let { if (it == 0f) -1f else it }
        val falta = abs(apoyo.x - s.o.x) - ancho * s.u
        val sube = (s.o.y - apoyo.y).coerceIn(alto * 0.3f * s.u, alto * s.u)
        return lado * (falta / sube).coerceIn(0.05f, 0.14f)
    }

    private fun anfora(lo: LuzObjetoArcontes, s0: Suelo, apoyo: Offset): Cosa {
        val s = s0.ladeado(ladeo(s0, apoyo, 0.127f, 0.46f))
        val forma = silueta(s, 0f, 0f, ANFORA)
        return Cosa(forma, s0.o) {
            val p = lo.p; val u = s.u
            val x0 = s.q(-0.13f, 0f, 0.4f).x; val x1 = s.q(0.13f, 0f, 0.4f).x
            contacto(lo, s0.q(0f, 0f), 0.1f * u, 0.028f * u, 0.3f)
            // El asa de atrás no se ve: las dos van a los lados. El cuerpo, con su volumen, las estrías y lo húmedo del pie.
            volumen(lo, forma, x0, x1, BARRO_ANFORA)
            clipPath(forma) {
                var h = 0.1f
                while (h < 0.6f) {
                    val r = radio(ANFORA, h)
                    drawPath(aro(s, 0f, 0f, h, r), p.sombra(BARRO_ANFORA).a(0.13f), style = Stroke(0.005f * u))
                    drawPath(aro(s, 0f, 0f, h + 0.008f, r), p.luz(BARRO_ANFORA).a(0.1f), style = Stroke(0.004f * u))
                    h += 0.038f
                }
                drawRect(Brush.verticalGradient(listOf(Color.Transparent, p.sombra(lerp(BARRO_ANFORA, C.TIERRA, 0.4f)).a(0.55f)), s.q(0f, 0f, 0.16f).y, s.q(0f, 0f, 0f).y),
                    Offset(x0 - 10f, s.q(0f, 0f, 0.16f).y), Size(x1 - x0 + 20f, 0.2f * u))
                // El rastro de la salmuera que rebosó: una lengua blanca desde la boca, por el hombro.
                val lado = if (lo.lado > 0f) 1f else -1f
                val rastro = suave(listOf(s.q(lado * 0.03f, -0.04f, 0.72f), s.q(lado * 0.06f, -0.08f, 0.6f), s.q(lado * 0.085f, -0.1f, 0.5f), s.q(lado * 0.07f, -0.11f, 0.47f),
                    s.q(lado * 0.055f, -0.1f, 0.55f), s.q(lado * 0.02f, -0.07f, 0.64f)), cerrar = true, tension = 0.4f)
                drawPath(rastro, p.luz(C.SAL).a(0.4f))
            }
            deNoche(lo, forma, x0, x1, 0.45f)
            brillo(lo, s.q(0.05f * lo.lado, -0.11f, 0.42f), 0.012f * u, 0.05f * u, 0.22f)
            // Las dos asas: del cuello al hombro, con su hueco.
            for (lado in listOf(-1f, 1f)) {
                val asa = Path().apply {
                    val a = s.q(lado * 0.038f, 0f, 0.705f); val b = s.q(lado * 0.105f, 0f, 0.7f); val c = s.q(lado * 0.118f, 0f, 0.63f); val d = s.q(lado * 0.1f, 0f, 0.585f)
                    moveTo(a.x, a.y); cubicTo(b.x - lado * 0.01f * u, b.y, b.x, b.y + 0.01f * u, (b.x + c.x) / 2f, (b.y + c.y) / 2f); cubicTo(c.x, c.y, c.x, d.y - 0.01f * u, d.x, d.y)
                }
                val alSol = (lado > 0f) == (lo.lado > 0f)
                drawPath(asa, p.sombra(lerp(BARRO_ANFORA, C.BREA, 0.3f)), style = Stroke(0.026f * u, cap = StrokeCap.Round))
                drawPath(asa, if (alSol) p.luz(BARRO_ANFORA) else p.medio(BARRO_ANFORA), style = Stroke(0.016f * u, cap = StrokeCap.Round))
            }
            // El cordel del cuello y la boca tapada con barro: el borde que rebosa, la cúpula con las huellas de los dedos.
            for (h in listOf(0.69f, 0.703f)) drawPath(aro(s, 0f, 0f, h, 0.042f, 0f), p.medio(K.CUERDA), style = Stroke(0.007f * u))
            drawLine(p.sombra(K.CUERDA), s.q(0.04f, -0.02f, 0.695f), s.q(0.055f, -0.03f, 0.64f), 0.006f * u, StrokeCap.Round)
            val sello = K.SELLO
            drawPath(silueta(s, 0f, 0f, listOf(0.735f to 0.054f, 0.75f to 0.056f, 0.765f to 0.05f, 0.777f to 0.03f, 0.782f to 0.01f)), p.medio(sello))
            s.q(0.012f * lo.lado, 0f, 0.772f).let { c -> drawOval(p.arriba(sello), Offset(c.x - 0.03f * u, c.y - 0.008f * u), Size(0.06f * u, 0.016f * u)) }
            for ((dx, dz) in listOf(-0.015f to 0.01f, 0.014f to -0.006f)) {
                val c = s.q(dx, dz, 0.772f); drawOval(p.sombra(sello).a(0.7f), Offset(c.x - 0.009f * u, c.y - 0.004f * u), Size(0.018f * u, 0.008f * u))
            }
            for (dx in listOf(-0.04f, 0.03f)) drawLine(p.medio(sello), s.q(dx, -0.04f, 0.74f), s.q(dx * 1.05f, -0.045f, 0.715f), 0.012f * u, StrokeCap.Round)
            // La punta clavada: el montoncito de arena que la abraza.
            val monton = suave(listOf(s0.q(-0.075f, 0f), s0.q(-0.04f, -0.02f, 0.03f), s0.q(0.02f, -0.03f, 0.035f), s0.q(0.075f, 0f), s0.q(0.03f, -0.07f), s0.q(-0.04f, -0.065f)), cerrar = true, tension = 0.45f)
            drawPath(monton, lerp(p.medio(ARENA_PIE), p.arriba(ARENA_PIE), 0.5f).a(0.4f * (1f - 0.7f * lo.noche)))
            drawPath(suave(listOf(s0.q(-0.03f, 0f, 0.012f), s0.q(0f, -0.012f, 0.004f), s0.q(0.03f, 0f, 0.012f))), p.sombra(ARENA_PIE).a(0.45f), style = Stroke(0.006f * u, cap = StrokeCap.Round))
        }
    }

    // ---------------------------------------------------------------- La sal

    private fun sal(lo: LuzObjetoArcontes, s: Suelo): Cosa {
        val sx = 0.1f; val sz = 0.1f
        val qx = -0.15f; val qz = -0.1f
        // El saco vencido: más ancho abajo, el costado de la derecha más bajo, el fondo que se derrama hacia delante.
        val saco = suave(listOf(s.q(sx - 0.19f, sz - 0.02f), s.q(sx - 0.222f, sz, 0.09f), s.q(sx - 0.212f, sz, 0.19f), s.q(sx - 0.19f, sz, 0.29f)) +
            s.anillo(sx, sz, 0.29f, 0.19f, PI_F, 2f * PI_F, 10).drop(1).dropLast(1) +
            listOf(s.q(sx + 0.185f, sz, 0.27f), s.q(sx + 0.212f, sz, 0.17f), s.q(sx + 0.228f, sz, 0.07f), s.q(sx + 0.2f, sz - 0.02f)) +
            s.anillo(sx, sz - 0.03f, 0f, 0.2f, 0f, PI_F, 10).drop(1).dropLast(1), cerrar = true, tension = 0.4f)
        val muela = cerrado(listOf(s.q(qx - 0.155f, qz), s.q(qx - 0.155f, qz, 0.13f), s.q(qx + 0.155f, qz, 0.13f), s.q(qx + 0.155f, qz)))
        val forma = Path().apply { addPath(saco); addPath(muela) }
        return Cosa(forma, s.o) {
            val p = lo.p; val u = s.u; val az = Azar(5121L)
            // La sal gruesa derramada en la arena, entre el saco y la piedra.
            val derrame = suave(listOf(s.q(-0.04f, 0.04f), s.q(0.06f, -0.05f), s.q(0.16f, -0.08f), s.q(0.22f, -0.03f), s.q(0.12f, 0.03f)), cerrar = true)
            drawPath(derrame, p.arriba(SAL_GRIS).a(0.55f))
            granos(lo, az, derrame, s.q(0.09f, -0.02f), 0.14f * u, 0.04f * u, 40, 0.008f * u)
            // El saco: la arpillera con su trama, los pliegues que bajan de la boca, la sal que blanquea el culo.
            contacto(lo, s.q(sx, sz - 0.02f), 0.46f * u, 0.1f * u, 0.6f)
            val x0 = s.q(sx - 0.22f, sz).x; val x1 = s.q(sx + 0.23f, sz).x
            volumen(lo, saco, x0, x1, ARPILLERA)
            clipPath(saco) {
                var k = -0.5f
                while (k < 0.5f) {
                    drawLine(p.sombra(ARPILLERA).a(0.09f), s.q(sx + k, sz - 0.2f, 0f), s.q(sx + k + 0.3f, sz - 0.2f, 0.3f), 0.35f)
                    drawLine(p.luz(ARPILLERA).a(0.07f), s.q(sx + k, sz - 0.2f, 0.3f), s.q(sx + k + 0.3f, sz - 0.2f, 0f), 0.35f)
                    k += 0.014f
                }
                for ((a, b) in listOf(-0.16f to -0.2f, -0.07f to -0.1f, 0.02f to 0.04f, 0.12f to 0.17f)) {
                    val pl = Path().apply { val i0 = s.q(sx + a, sz - 0.2f, 0.27f); val i1 = s.q(sx + b, sz - 0.2f, 0.05f); moveTo(i0.x, i0.y); cubicTo(i0.x + 0.03f * u, i0.y + 0.08f * u, i1.x - 0.02f * u, i1.y - 0.08f * u, i1.x, i1.y) }
                    drawPath(pl, p.sombra(ARPILLERA).a(0.5f), style = Stroke(0.012f * u, cap = StrokeCap.Round))
                    drawPath(pl, p.luz(ARPILLERA).a(0.25f), style = Stroke(0.004f * u, cap = StrokeCap.Round))
                }
                drawRect(Brush.verticalGradient(listOf(Color.Transparent, p.luz(C.SAL).a(0.35f)), s.q(sx, sz, 0.09f).y, s.q(sx, sz, 0f).y), Offset(x0, s.q(sx, sz, 0.09f).y), Size(x1 - x0, 0.12f * u))
            }
            deNoche(lo, saco, x0, x1, 0.35f)
            val dentro = disco(s, sx, sz, 0.29f, 0.165f)
            drawPath(dentro, p.sombra(lerp(ARPILLERA, C.BREA, 0.5f)))
            val monton = suave(listOf(s.q(sx - 0.16f, sz + 0.01f, 0.29f), s.q(sx - 0.1f, sz + 0.03f, 0.35f), s.q(sx - 0.02f, sz + 0.04f, 0.395f), s.q(sx + 0.07f, sz + 0.03f, 0.36f),
                s.q(sx + 0.16f, sz + 0.01f, 0.29f), s.q(sx + 0.08f, sz - 0.13f, 0.29f), s.q(sx - 0.08f, sz - 0.13f, 0.29f)), cerrar = true, tension = 0.4f)
            volumen(lo, monton, s.q(sx - 0.16f, sz).x, s.q(sx + 0.16f, sz).x, SAL_GRIS, 0.8f)
            granos(lo, az, monton, s.q(sx, sz, 0.33f), 0.16f * u, 0.07f * u, 70, 0.009f * u)
            // La boca vuelta: un rollo de tela grueso y desigual, con sus arrugas.
            val rollo = suave(s.anillo(sx, sz, 0.29f, 0.195f, -0.1f, PI_F + 0.1f, 16).mapIndexed { i, q -> q + Offset(0f, 0.008f * u * sin(i * 1.9f)) })
            drawPath(rollo, p.sombra(ARPILLERA), style = Stroke(0.055f * u, cap = StrokeCap.Round))
            drawPath(rollo, p.medio(lerp(ARPILLERA, C.LINO, 0.12f)), style = Stroke(0.038f * u, cap = StrokeCap.Round))
            drawPath(suave(s.anillo(sx, sz, 0.305f, 0.195f, 0.3f, PI_F - 0.3f, 12)), p.luz(ARPILLERA).a(0.55f), style = Stroke(0.01f * u, cap = StrokeCap.Round))
            for (k in 1 until 9) { val t = PI_F * k / 9f; val c = s.q(sx + 0.195f * cos(t), sz - 0.195f * sin(t), 0.29f); drawLine(p.sombra(ARPILLERA).a(0.6f), c + Offset(-0.004f * u, -0.018f * u), c + Offset(0.006f * u, 0.016f * u), 0.006f * u, StrokeCap.Round) }
            // La piedra de moler, delante: la rueda de abajo, la de arriba con su ojo y su palo, la sal fina y blanca.
            contacto(lo, s.q(qx, qz), 0.36f * u, 0.09f * u, 0.65f)
            rueda(lo, s, qx, qz, 0f, 0.07f, 0.155f, C.BASALTO)
            drawPath(aro(s, qx, qz, 0.07f, 0.15f, 0f), p.luz(C.SAL).a(0.75f), style = Stroke(0.012f * u))
            rueda(lo, s, qx, qz, 0.07f, 0.13f, 0.132f, lerp(C.BASALTO, C.PLOMO, 0.12f))
            drawPath(disco(s, qx, qz, 0.13f, 0.12f), p.luz(C.SAL).a(0.18f))
            val ojo = disco(s, qx, qz, 0.13f, 0.03f)
            drawPath(ojo, C.BREA)
            granos(lo, az, disco(s, qx, qz, 0.131f, 0.05f), s.q(qx, qz, 0.13f), 0.05f * u, 0.02f * u, 10, 0.008f * u)
            drawPath(ojo, C.BREA.a(0.8f))
            val palo0 = s.q(qx + 0.085f, qz - 0.03f, 0.13f); val palo1 = s.q(qx + 0.1f, qz - 0.035f, 0.27f)
            drawLine(p.sombra(C.CEDRO), palo0, palo1, 0.028f * u, StrokeCap.Round)
            drawLine(p.lado(C.CEDRO, alReves = true), palo0 + Offset(lo.lado * 0.004f * u, 0f), palo1 + Offset(lo.lado * 0.004f * u, 0f), 0.014f * u, StrokeCap.Round)
            for (k in 0 until 3) drawOval(p.luz(C.SAL).a(0.5f), s.q(qx - 0.18f + 0.1f * k, qz - 0.13f).let { Offset(it.x, it.y - 0.01f * u) }, Size(0.07f * u, 0.016f * u))
        }
    }

    /** Una rueda de piedra de [h0] a [h1] de alto y radio [r]: el canto de delante, con su volumen, y la cara de arriba. */
    private fun DrawScope.rueda(lo: LuzObjetoArcontes, s: Suelo, x: Float, z: Float, h0: Float, h1: Float, r: Float, color: Color) {
        val p = lo.p
        val canto = cerrado(s.anillo(x, z, h0, r, 0f, PI_F, 16) + s.anillo(x, z, h1, r, PI_F, 0f, 16))
        volumen(lo, canto, s.q(x - r, z).x, s.q(x + r, z).x, color)
        clipPath(canto) { repeat(14) { i -> val t = 0.2f + 2.7f * i / 13f; val q = s.q(x + r * cos(t), z - r * sin(t), (h0 + h1) / 2f); drawCircle(p.sombra(C.BREA).a(0.45f), 0.006f * s.u, q) } }
        drawPath(disco(s, x, z, h1, r), p.arriba(lerp(color, C.PLOMO, 0.25f)))
        drawPath(aro(s, x, z, h1, r, 0.2f), p.luz(color).a(0.5f), style = Stroke(0.006f * s.u))
        deNoche(lo, canto, s.q(x - r, z).x, s.q(x + r, z).x, 0.4f, metal = 0.3f)
    }

    // ---------------------------------------------------------------- La red

    private fun red(lo: LuzObjetoArcontes, s: Suelo, apoyo: Offset): Cosa {
        val u = s.u
        // La corona, sobre la piedra junto a su punta; el borde, en la arena alrededor del pie.
        val lado = sign(apoyo.x - s.o.x).let { if (it == 0f) -1f else it }
        val corona = apoyo + Offset(lado * 0.07f * u, -0.09f * u)
        val hx = lado * 0.06f; val hz = 0.05f; val rr = 0.25f
        val borde = (0..18).map { i -> val t = PI_F * (1f - i / 18f); val r = rr * (1f + 0.07f * sin(i * 1.7f)); s.q(hx + r * cos(t), hz - r * sin(t), 0.012f) }
        val izq = borde.first(); val der = borde.last()
        // Del lado de la piedra cae por su punta y se mete bajo el vuelo de la laja; del otro, se abre en la arena.
        val arco = if (lado < 0f) borde else borde.reversed()
        val cerca = arco.first(); val lejos = arco.last()
        val ladoPiedra = listOf(corona + Offset(lado * 0.035f * u, 0.004f * u), Offset(apoyo.x - lado * 0.005f * u, apoyo.y + 0.05f * u),
            Offset((apoyo.x + cerca.x) / 2f, apoyo.y + (cerca.y - apoyo.y) * 0.72f))
        val ladoFuera = listOf(Offset(lejos.x + lado * 0.03f * u, (lejos.y + corona.y) / 2f + 0.06f * u), Offset((corona.x + lejos.x) / 2f - lado * 0.01f * u, corona.y + 0.1f * u),
            corona + Offset(-lado * 0.045f * u, -0.002f * u))
        val cuerpo = suave(ladoPiedra + arco + ladoFuera, cerrar = true, tension = 0.35f)
        // La sombra: la silueta con agujeros, para que salga moteada como la de una red.
        val forma = Path().apply {
            fillType = PathFillType.EvenOdd
            addPath(cuerpo)
            for (i in 2 until 7) for (j in 1 until 8) {
                val b = borde[1 + (borde.size - 3) * j / 8]; val t = i / 8f
                val c = corona + (b - corona) * t; val r = 0.014f * u
                addOval(Rect(c.x - r, c.y - r * 0.6f, c.x + r, c.y + r * 0.6f))
            }
        }
        return Cosa(forma, s.o) {
            val p = lo.p
            val hilo = lerp(p.medio(RED), C.LUNA, 0.35f * lo.luna)
            // Lo de detrás: la mitad de atrás del borde, con sus pesas, que se ve a través de la malla.
            val atras = s.anillo(hx, hz, 0.012f, rr, 0f, -PI_F, 14)
            drawPath(suave(atras), p.sombra(RED).a(0.6f), style = Stroke(0.01f * u))
            for (i in 1 until 14 step 2) plomo(lo, atras[i], atras[i + 1] - atras[i - 1], 0.012f * u, 0.6f)
            // El cuerpo: el lino casi transparente, la malla, los pliegues que bajan de la corona.
            contacto(lo, s.q(hx, hz - 0.12f), 2f * rr * u * 1.05f, 0.06f * u, 0.4f)
            drawPath(cuerpo, p.medio(RED).a(0.44f))
            clipPath(cuerpo) {
                val paso = 0.022f * u
                var k = -40
                while (k < 40) {
                    val x = s.o.x + k * paso
                    drawLine(hilo.a(0.55f), Offset(x, corona.y - 0.1f * u), Offset(x + 0.9f * u, corona.y + 0.8f * u), 0.32f)
                    drawLine(hilo.a(0.55f), Offset(x, corona.y - 0.1f * u), Offset(x - 0.9f * u, corona.y + 0.8f * u), 0.32f)
                    k++
                }
                for (j in 0..10) {
                    val b = borde[(borde.size - 1) * j / 10]
                    val sombra = j % 2 == 0
                    drawLine(if (sombra) p.sombra(RED).a(0.3f) else p.luz(RED).a(0.35f), corona, b, (if (sombra) 0.012f else 0.008f) * u, StrokeCap.Round)
                }
            }
            deNoche(lo, cuerpo, izq.x, der.x, 0.3f)
            // El borde de delante, con la cuerda y las pesas de plomo dobladas sobre ella.
            drawPath(suave(borde), p.sombra(K.CUERDA), style = Stroke(0.012f * u, cap = StrokeCap.Round))
            drawPath(suave(borde), p.medio(K.CUERDA), style = Stroke(0.006f * u, cap = StrokeCap.Round))
            for (i in 1 until borde.size - 1 step 2) plomo(lo, borde[i], borde[i + 1] - borde[i - 1], 0.014f * u, 1f)
            // La corona: la red amontonada en la piedra, con la cuerda de tirar que sale de ella y se tiende por la laja.
            val bulto = suave(listOf(corona + Offset(lado * 0.16f * u, 0.012f * u), corona + Offset(lado * 0.12f * u, -0.018f * u), corona + Offset(lado * 0.04f * u, -0.032f * u),
                corona + Offset(-lado * 0.03f * u, -0.028f * u), corona + Offset(-lado * 0.06f * u, 0.004f * u), corona + Offset(-lado * 0.02f * u, 0.03f * u),
                corona + Offset(lado * 0.08f * u, 0.026f * u)), cerrar = true, tension = 0.4f)
            drawPath(bulto, p.medio(RED).a(0.6f))
            clipPath(bulto) {
                for (k in 0 until 16) drawLine(hilo.a(0.75f), corona + Offset((-0.07f + 0.016f * k) * u * -lado, -0.04f * u), corona + Offset((-0.05f + 0.014f * k) * u * -lado, 0.04f * u), 0.32f)
                for (k in 0 until 3) drawLine(p.sombra(RED).a(0.55f), corona + Offset(lado * (0.12f - 0.06f * k) * u, -0.02f * u), corona + Offset(lado * (0.1f - 0.06f * k) * u, 0.025f * u), 0.012f * u, StrokeCap.Round)
            }
            drawPath(suave(listOf(corona + Offset(-lado * 0.04f * u, -0.025f * u), corona + Offset(lado * 0.05f * u, -0.034f * u), corona + Offset(lado * 0.13f * u, -0.018f * u))), p.luz(RED).a(0.5f), style = Stroke(0.006f * u, cap = StrokeCap.Round))
            val cuerda = Path().apply {
                val a = corona + Offset(lado * 0.02f * u, -0.01f * u); val b = corona + Offset(lado * 0.22f * u, -0.02f * u); val c = corona + Offset(lado * 0.3f * u, 0.004f * u)
                moveTo(a.x, a.y); cubicTo(a.x + lado * 0.06f * u, a.y - 0.03f * u, b.x - lado * 0.04f * u, b.y + 0.02f * u, b.x, b.y); cubicTo(b.x + lado * 0.04f * u, b.y - 0.01f * u, c.x, c.y - 0.01f * u, c.x, c.y)
            }
            drawPath(cuerda, p.sombra(K.CUERDA), style = Stroke(0.012f * u, cap = StrokeCap.Round))
            drawPath(cuerda, p.medio(K.CUERDA), style = Stroke(0.007f * u, cap = StrokeCap.Round))
        }
    }

    /** Una pesa de plomo doblada sobre la cuerda en [c], a lo largo de [dir], de radio [r]. */
    private fun DrawScope.plomo(lo: LuzObjetoArcontes, c: Offset, dir: Offset, r: Float, fuerza: Float) {
        val p = lo.p
        val e = dir / dir.getDistance().coerceAtLeast(0.001f)
        val a = c - e * (r * 1.15f); val b = c + e * (r * 1.15f)
        drawLine(p.sombra(K.PLOMO_METAL).a(fuerza), a + Offset(0f, r * 0.25f), b + Offset(0f, r * 0.25f), r * 2f, StrokeCap.Round)
        drawLine(p.medio(K.PLOMO_METAL).a(fuerza), a, b, r * 1.55f, StrokeCap.Round)
        drawLine(lerp(p.luz(K.PLOMO_METAL), C.LUNA, 0.4f * lo.luna).a(0.8f * fuerza), a + Offset(0f, -r * 0.45f), b + Offset(0f, -r * 0.45f), r * 0.5f, StrokeCap.Round)
    }

    // ---------------------------------------------------------------- La jarra

    private val JARRA = listOf(0f to 0.11f, 0.035f to 0.15f, 0.13f to 0.188f, 0.25f to 0.196f, 0.35f to 0.18f, 0.43f to 0.142f, 0.475f to 0.106f, 0.5f to 0.097f,
        0.522f to 0.11f, 0.54f to 0.112f)

    private fun jarra(lo: LuzObjetoArcontes, s: Suelo): Cosa {
        val x = -0.03f; val z = 0.02f
        val forma = silueta(s, x, z, JARRA)
        return Cosa(forma, s.o) {
            val p = lo.p; val u = s.u
            val x0 = s.q(x - 0.2f, z).x; val x1 = s.q(x + 0.2f, z).x
            // La arena mojada alrededor y la sombra de contacto.
            drawPath(disco(s, x, z, 0f, 0.25f), p.sombra(lerp(C.ARENA, C.TIERRA, 0.5f)).a(0.22f))
            contacto(lo, s.q(x, z), 0.23f * u, 0.04f * u, 0.32f)
            volumen(lo, forma, x0, x1, K.BARRO_JARRA)
            clipPath(forma) {
                // El barro que suda: la mitad de abajo más oscura, con su borde blando.
                drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.45f to p.sombra(lerp(K.BARRO_JARRA, C.BARRO, 0.45f)).a(0.45f), 1f to p.sombra(lerp(K.BARRO_JARRA, C.BARRO, 0.6f)).a(0.7f),
                    startY = s.q(x, z, 0.3f).y, endY = s.q(x, z, 0f).y), Offset(x0, s.q(x, z, 0.3f).y), Size(x1 - x0, 0.32f * u))
                // Una banda pintada de rojo en el hombro y unas estrías.
                drawPath(aro(s, x, z, 0.39f, radio(JARRA, 0.39f)), p.medio(PLATO).a(0.55f), style = Stroke(0.012f * u))
                for (h in listOf(0.18f, 0.24f, 0.3f)) drawPath(aro(s, x, z, h, radio(JARRA, h)), p.sombra(K.BARRO_JARRA).a(0.2f), style = Stroke(0.005f * u))
            }
            deNoche(lo, forma, x0, x1, 0.45f)
            brillo(lo, s.q(x + 0.09f * lo.lado, z - 0.17f, 0.3f), 0.04f * u, 0.07f * u, 0.12f)
            // Las dos asas chicas del hombro.
            for (lado in listOf(-1f, 1f)) {
                val a = s.q(x + lado * 0.165f, z, 0.43f); val b = s.q(x + lado * 0.2f, z, 0.41f); val c = s.q(x + lado * 0.19f, z, 0.35f)
                val asa = Path().apply { moveTo(a.x, a.y); cubicTo(b.x, b.y - 0.01f * u, b.x + lado * 0.006f * u, b.y + 0.02f * u, c.x, c.y) }
                drawPath(asa, p.sombra(lerp(K.BARRO_JARRA, C.BREA, 0.2f)), style = Stroke(0.022f * u, cap = StrokeCap.Round))
                drawPath(asa, if ((lado > 0f) == (lo.lado > 0f)) p.luz(K.BARRO_JARRA) else p.medio(K.BARRO_JARRA), style = Stroke(0.012f * u, cap = StrokeCap.Round))
            }
            // El borde de la boca y el plato que la tapa, algo ladeado: su canto y lo hondo, con su anillo.
            drawPath(aro(s, x, z, 0.54f, 0.112f, 0f), p.luz(K.BARRO_JARRA).a(0.7f), style = Stroke(0.012f * u))
            // El plato, más ancho que la boca y algo corrido: su sombra en el borde, el canto, lo hondo con su anillo y el pie.
            val px = x + 0.018f; val pz = z - 0.012f; val rp = 0.152f
            drawPath(aro(s, px, pz, 0.538f, rp * 0.92f, 0f), C.BREA.a(0.45f), style = Stroke(0.02f * u))
            val canto = cerrado(s.anillo(px, pz, 0.546f, rp * 0.9f, 0f, PI_F, 16) + s.anillo(px, pz, 0.57f, rp, PI_F, 0f, 16))
            volumen(lo, canto, s.q(px - rp, pz).x, s.q(px + rp, pz).x, PLATO)
            drawPath(disco(s, px, pz, 0.57f, rp), p.arriba(lerp(PLATO, K.BARRO_JARRA, 0.15f)))
            drawPath(disco(s, px, pz, 0.566f, rp * 0.72f), p.medio(lerp(PLATO, C.BARRO, 0.2f)))
            drawPath(aro(s, px, pz, 0.57f, rp, 0.12f), p.luz(PLATO).a(0.65f), style = Stroke(0.006f * u))
            drawPath(suave(s.anillo(px, pz, 0.57f, rp * 0.86f, -0.3f, -PI_F + 0.3f, 10)), p.sombra(PLATO).a(0.6f), style = Stroke(0.006f * u))
            brillo(lo, s.q(px + 0.06f * lo.lado, pz + 0.03f, 0.566f), 0.03f * u, 0.006f * u, 0.3f)
            deNoche(lo, canto, s.q(px - rp, pz).x, s.q(px + rp, pz).x, 0.4f)
        }
    }

    // ---------------------------------------------------------------- La barca

    private fun barca(lo: LuzObjetoArcontes, s0: Suelo, apoyo: Offset): Cosa {
        val g = 0.04f * sign(apoyo.x - s0.o.x).let { if (it == 0f) -1f else it }
        val s = s0.ladeado(g)
        val ax = 0.04f; val az0 = 0.03f; val grueso = 0.085f
        // La laja del ancla: una piedra horadada, de cabeza redonda y algo torcida, y su canto, que se ve desde arriba.
        // De canto vivo y con facetas (una piedra, no una pieza de torno): el hombro de la izquierda, cortado; el de la derecha, mellado.
        val perfil = listOf(-0.17f to 0f, -0.158f to 0.05f, -0.15f to 0.094f, -0.122f to 0.145f, -0.1f to 0.175f, -0.06f to 0.212f, -0.015f to 0.246f, 0.04f to 0.255f,
            0.075f to 0.24f, 0.095f to 0.221f, 0.12f to 0.183f, 0.14f to 0.136f, 0.16f to 0.06f, 0.168f to 0f)
        fun cara(z: Float) = perfil.map { (x, h) -> s.q(ax + x, z, h) }
        val delante = cara(az0 - grueso / 2f); val detras = cara(az0 + grueso / 2f)
        val frente = suave(delante + listOf(s.q(ax, az0 - grueso / 2f, -0.005f)), cerrar = true, tension = 0.12f)
        val atras = suave(detras + listOf(s.q(ax, az0 + grueso / 2f, -0.005f)), cerrar = true, tension = 0.12f)
        val arriba = suave((3..11).map { delante[it] } + (11 downTo 3).map { detras[it] }, cerrar = true, tension = 0.12f)
        val muesca = suave(listOf(s.q(ax + 0.077f, az0 - grueso / 2f, 0.238f), s.q(ax + 0.122f, az0 - grueso / 2f, 0.174f), s.q(ax + 0.092f, az0 - grueso / 2f, 0.2f)), cerrar = true)
        val faceta = cerrado(listOf(delante[3], delante[4], delante[5], s.q(ax - 0.075f, az0 - grueso / 2f, 0.17f), s.q(ax - 0.118f, az0 - grueso / 2f, 0.12f)))
        // El agujero, que la atraviesa: por él se ve lo de detrás, y abajo, la pared del taladro.
        val agujero = s.q(ax - 0.012f, az0 - grueso / 2f, 0.16f); val ra = 0.04f * s.u
        val salida = s.q(ax - 0.012f, az0 + grueso / 2f, 0.16f); val rs = ra * 0.97f
        val boca = Path().apply { addOval(Rect(agujero.x - ra, agujero.y - ra * 1.05f, agujero.x + ra, agujero.y + ra * 1.05f)) }
        val fondo = Path().apply { addOval(Rect(salida.x - rs, salida.y - rs * 1.05f, salida.x + rs, salida.y + rs * 1.05f)) }
        val forma = Path().apply { addPath(frente); addPath(atras); addPath(arriba) }
        return Cosa(forma, s0.o) {
            val p = lo.p; val u = s.u
            // El remo, tendido en la arena: la caña se va hacia el fondo, detrás del ancla; la pala, delante.
            val r0 = s0.q(-0.36f, -0.3f); val r1 = s0.q(0.0f, 1.1f, 0.03f); val e = (r1 - r0) / (r1 - r0).getDistance()
            val n = Offset(-e.y, e.x)
            val pala = (0..8).map { i -> val t = i / 8f; val w = 0.075f * u * (if (t < 0.15f) 0.85f + t else if (t < 0.7f) 1f else 1f - (t - 0.7f) * 2.4f).coerceAtLeast(0.25f); t to w }
            val largoPala = 0.5f
            fun enRemo(t: Float, w: Float): Offset { val q = s0.q(-0.36f + 0.36f * t * largoPala / 1.45f, -0.3f + 1.4f * t * largoPala / 1.45f, 0.012f); return q + n * w }
            val canaA = enRemo(1f, 0f); val canaB = r1
            drawLine(C.BREA.a(0.35f), canaA + Offset(0.004f * u, 0.012f * u), canaB + Offset(0.004f * u, 0.01f * u), 0.04f * u, StrokeCap.Round)
            drawLine(p.medio(K.REMO), canaA, canaB, 0.04f * u, StrokeCap.Round)
            drawLine(p.luz(K.REMO).a(0.6f), canaA + n * (0.008f * u), canaB + n * (0.006f * u), 0.012f * u, StrokeCap.Round)
            val palaForma = suave(pala.map { (t, w) -> enRemo(t, w) } + pala.reversed().map { (t, w) -> enRemo(t, -w) }, cerrar = true, tension = 0.35f)
            contacto(lo, enRemo(0.5f, 0f) + Offset(0f, 0.02f * u), 0.17f * u, 0.12f * u, 0.4f)
            drawPath(palaForma, p.arriba(K.REMO))
            clipPath(palaForma) {
                drawLine(p.sombra(K.REMO).a(0.55f), enRemo(0.05f, 0f), enRemo(1f, 0f), 0.012f * u)                       // la arista del medio
                drawLine(p.medio(lerp(K.REMO, C.BREA, 0.6f)).a(0.7f), enRemo(0f, -0.09f * u), enRemo(0f, 0.09f * u), 0.035f * u)   // la punta, negra de brea y de agua
            }
            drawPath(palaForma, p.sombra(C.BREA).a(0.45f), style = Stroke(0.004f * u))
            deNoche(lo, palaForma, minOf(enRemo(0f, -0.08f * u).x, enRemo(1f, -0.08f * u).x), maxOf(enRemo(0f, 0.08f * u).x, enRemo(1f, 0.08f * u).x), 0.4f)
            // La cuerda: enrollada en la arena a la izquierda del ancla.
            val rollo = s0.q(-0.19f, -0.03f)
            for (k in 0 until 3) {
                val rx = (0.085f - 0.012f * k) * u; val ry = rx * 0.42f; val c = rollo + Offset(0.004f * k * u, -0.018f * k * u)
                drawOval(p.sombra(K.CUERDA), Offset(c.x - rx, c.y - ry), Size(2f * rx, 2f * ry), style = Stroke(0.026f * u))
                drawOval(p.medio(K.CUERDA), Offset(c.x - rx, c.y - ry - 0.004f * u), Size(2f * rx, 2f * ry), style = Stroke(0.016f * u))
            }
            // El ancla: contacto, canto, cara de arriba y cara de delante, con la verdina y la cal del agua y los poros del basalto.
            contacto(lo, s0.q(ax, az0), 0.33f * u, 0.06f * u, 0.55f)
            val x0 = s.q(ax - 0.16f, 0f).x; val x1 = s.q(ax + 0.16f, 0f).x
            clipPath(boca, ClipOp.Difference) {
            drawPath(atras, p.sombra(ANCLA))
            drawPath(arriba, p.arriba(ANCLA))
            volumen(lo, frente, x0, x1, ANCLA, 0.85f)
            clipPath(frente) {
                drawRect(Brush.verticalGradient(listOf(Color.Transparent, VERDINA.a(0.25f), lerp(VERDINA, C.BREA, 0.3f).a(0.38f)), s.q(0f, 0f, 0.1f).y, s.q(0f, 0f, 0f).y), Offset(x0 - 4f, s.q(0f, 0f, 0.1f).y), Size(x1 - x0 + 8f, 0.12f * u))
                val az = Azar(3307L)
                repeat(16) { val q = s.q(ax + az.entre(-0.14f, 0.14f), az0 - grueso / 2f, az.entre(0.03f, 0.28f)); drawCircle(p.sombra(C.BREA).a(0.4f), az.entre(0.004f, 0.008f) * u, q) }
                repeat(7) { val q = s.q(ax + az.entre(-0.13f, 0.13f), az0 - grueso / 2f, az.entre(0.08f, 0.12f)); drawOval(p.luz(C.SAL).a(0.5f), Offset(q.x - 0.015f * u, q.y - 0.004f * u), Size(0.03f * u, 0.008f * u)) }
                drawPath(faceta, p.arriba(ANCLA).a(0.35f))                                                    // una cara cortada, que mira al cielo
                drawPath(muesca, p.luz(ANCLA).a(0.55f))                                                       // un desconchón, más claro
                drawPath(muesca, p.sombra(ANCLA).a(0.6f), style = Stroke(0.004f * u))
            }
            drawPath(frente, p.sombra(C.BREA).a(0.45f), style = Stroke(0.004f * u))
            deNoche(lo, frente, x0, x1, 0.45f, metal = 0.2f)
            }
            // El agujero: la pared del taladro (lo que no se ve de lado a lado), su borde gastado, y la cuerda que lo atraviesa.
            clipPath(boca) { clipPath(fondo, ClipOp.Difference) { drawRect(p.sombra(lerp(ANCLA, C.BREA, 0.35f)), Offset(agujero.x - ra, agujero.y - ra * 1.2f), Size(2f * ra, 2.4f * ra)) } }
            drawPath(boca, p.luz(ANCLA).a(0.5f), style = Stroke(0.006f * u))
            drawArc(p.sombra(C.BREA).a(0.5f), 190f, 160f, false, Offset(agujero.x - ra, agujero.y - ra * 1.05f), Size(2f * ra, 2.1f * ra), style = Stroke(0.006f * u))
            drawLine(p.sombra(K.CUERDA), agujero + Offset(-ra * 0.35f, ra * 0.35f), salida + Offset(ra * 0.35f, -ra * 0.5f), 0.024f * u, StrokeCap.Round)
            val cuerda = Path().apply {
                val a = agujero + Offset(-ra * 0.2f, ra * 0.1f); val b = s0.q(ax - 0.1f, az0 - 0.07f, 0.1f); val c = s0.q(-0.12f, -0.02f, 0.03f); val d = rollo + Offset(0.06f * u, -0.03f * u)
                moveTo(a.x, a.y); cubicTo(a.x - 0.03f * u, a.y + 0.04f * u, b.x + 0.01f * u, b.y - 0.03f * u, b.x, b.y); cubicTo(b.x - 0.01f * u, b.y + 0.04f * u, c.x, c.y - 0.03f * u, c.x, c.y)
                cubicTo(c.x - 0.02f * u, c.y + 0.01f * u, d.x + 0.02f * u, d.y + 0.01f * u, d.x, d.y)
            }
            drawPath(cuerda, p.sombra(K.CUERDA), style = Stroke(0.026f * u, cap = StrokeCap.Round))
            drawPath(cuerda, p.medio(K.CUERDA), style = Stroke(0.016f * u, cap = StrokeCap.Round))
            drawPath(cuerda, p.luz(K.CUERDA).a(0.5f), style = Stroke(0.005f * u, cap = StrokeCap.Round))
            val nudo = agujero + Offset(-ra * 0.6f, ra * 0.9f)
            drawOval(p.medio(K.CUERDA), Offset(nudo.x - 0.022f * u, nudo.y - 0.018f * u), Size(0.044f * u, 0.036f * u))
            drawArc(p.sombra(K.CUERDA), 20f, 140f, false, Offset(nudo.x - 0.022f * u, nudo.y - 0.018f * u), Size(0.044f * u, 0.036f * u), style = Stroke(0.006f * u))
            drawLine(p.medio(K.CUERDA), agujero + Offset(-ra * 0.3f, ra * 0.3f), salida + Offset(ra * 0.3f, -ra * 0.45f), 0.015f * u, StrokeCap.Round)        // por dentro del agujero

            brillo(lo, s.q(ax + 0.05f * lo.lado, az0 - grueso / 2f, 0.235f), 0.02f * u, 0.008f * u, 0.25f)
        }
    }
}
