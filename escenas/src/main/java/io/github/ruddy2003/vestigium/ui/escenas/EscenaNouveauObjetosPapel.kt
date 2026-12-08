package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.Hoja
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.cara
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.colorSombra
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.contacto
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.nieveEncima
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.sombraEnPlano
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjNouveau.a
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjNouveau.cruz
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjNouveau.norma
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.cos
import kotlin.math.sin

/**
 * Lo de papel del alféizar, de pie contra el vidrio, a cubierto bajo la cornisa del escaparate: el cuaderno abierto por su
 * dibujo, la postal, el libro de las flores, el abanico y el periódico. **Sin letras ni números:** lo impreso son trazos
 * que no se leen y figuras sin rasgos; el rojo, solo dentro de un impreso (las amapolas de la postal y la faja del
 * chocolate en el abanico). Van a la derecha del cartel que se seca, debajo del pliego en blanco.
 */
internal object PapelesNouveau {
    private val K = ColorObjNouveau
    private val C = ColorNouveau

    fun DrawScope.papel(id: String, L: LuzObjNouveau) {
        val a = ObjetosNouveau.ALFEIZAR_DE[id] ?: return
        val m = ObjetosNouveau.marcoDelAlfeizar(a)
        when (id) {
            "cuaderno" -> cuaderno(L, m)
            "postal" -> postal(L, m)
            "libro_flores" -> libro(L, m)
            "abanico" -> abanico(L, m)
            "periodico" -> periodico(L, m)
        }
    }

    /** La sombra de una hoja de [ancho] × [alto] (de la [h]) en el listón, con el sol de la mañana en la fachada. */
    private fun DrawScope.sombraDeHoja(L: LuzObjNouveau, m: MarcoObjNouveau, h: Hoja, u0: Float, u1: Float, alto: Float) {
        if (L.sol < 0.05f) return
        val pts = listOf(h.en(u0, 0f), h.en(u1, 0f), h.en(u1, alto), h.en(u0, alto)).map { m.en(it) }
        sombraEnPlano(pts, m.o, V3(0f, 1f, 0f), L.v.sol.dir, colorSombra(L), 0.55f * L.sol, tope = 0.35f)
        sombraEnPlano(pts, CamaraNouveau.ESCAPARATE.en(0f, 0f, 0.25f), CamaraNouveau.N_TALLER, L.v.sol.dir, colorSombra(L), 0.25f * L.sol, tope = 0.3f)
    }

    private fun o(u: Float, w: Float) = Offset(u, w)

    // ---------------------------------------------------------------- El cuaderno

    /**
     * El cuaderno de dibujo, «de papel barato, cosido a mano», abierto y de pie contra el vidrio: las tapas de cartón gris,
     * las hojas amarillentas (más oscuras hacia el lomo), la costura en el pliegue y, en la página de la derecha, **una flor
     * dibujada a lápiz** (el tallo, dos hojas de espada y la flor de iris); en la de la izquierda, un apunte de hoja con su
     * sombreado. Agrandado 2,3 veces.
     */
    private fun DrawScope.cuaderno(L: LuzObjNouveau, m: MarcoObjNouveau) {
        val lean = 0.2f; val abre = 0.42f
        val g = V3(0f, cos(lean), sin(lean))
        val ancho = 0.152f; val alto = 0.212f
        contacto(L, m.q(0f, 0f, -0.02f), 0.17f * m.k, 0.01f * m.k, 0.5f)
        // Cada media hoja gira alrededor del pliegue: hacia fuera ([lado]) y un poco hacia quien mira.
        fun eje(lado: Float) = V3(lado * cos(abre), 0f, -sin(abre))
        fun pt(lado: Float, u: Float, w: Float, d: Float = 0f): V3 {
            val r = eje(lado); val n = normal(lado)
            return r * u + g * w + n * d
        }
        fun pagina(lado: Float): List<V3> = listOf(pt(lado, 0f, 0f), pt(lado, ancho, 0f), pt(lado, ancho, alto), pt(lado, 0f, alto))
        if (L.sol > 0.05f) {
            val pts = (pagina(-1f) + pagina(1f)).map { m.en(it) }
            sombraEnPlano(pts, m.o, V3(0f, 1f, 0f), L.v.sol.dir, colorSombra(L), 0.55f * L.sol, tope = 0.35f)
        }
        for (lado in listOf(-1f, 1f)) {
            val n = normal(lado)
            // La tapa de cartón, un poco más grande, por detrás; el canto de las hojas; la hoja.
            val tapa = listOf(pt(lado, -0.002f, -0.004f, -0.006f), pt(lado, ancho + 0.006f, -0.004f, -0.006f), pt(lado, ancho + 0.006f, alto + 0.005f, -0.006f), pt(lado, -0.002f, alto + 0.005f, -0.006f))
            cara(L, m, tapa, n, K.CARTON, siempre = true)
            cara(L, m, listOf(pt(lado, ancho, 0f, -0.005f), pt(lado, ancho + 0.003f, 0f, -0.002f), pt(lado, ancho + 0.003f, alto, -0.002f), pt(lado, ancho, alto, -0.005f)), V3(lado, 0f, -0.3f), lerp(K.PAPEL_BARATO, C.TABLA, 0.35f), siempre = true)
            val hoja = poligono(pagina(lado).map { m.q(it) })
            val claro = L.c(K.PAPEL_BARATO, m.n(n)); val lomo = lerp(claro, lerp(claro, C.TRONCO, 0.5f), 0.45f)
            drawPath(hoja, Brush.linearGradient(listOf(lomo, claro, claro), m.q(pt(lado, 0f, alto / 2f)), m.q(pt(lado, ancho, alto / 2f))))
        }
        // La costura: tres puntadas de hilo en el pliegue.
        val hilo = lerp(L.c(K.PAPEL_BARATO, m.n(0f, 0.3f, -1f)), C.TRONCO, 0.45f)
        for (w in listOf(0.035f, 0.106f, 0.177f)) drawLine(hilo, m.q(pt(1f, 0f, w - 0.012f, 0.001f)), m.q(pt(1f, 0f, w + 0.012f, 0.001f)), (0.0022f * m.k).coerceAtLeast(0.6f))
        // El dibujo a lápiz de la derecha: el tallo, las hojas y la flor de iris; a la izquierda, un apunte de hoja.
        val lapiz = lerp(L.c(K.GRAFITO, m.n(normal(1f))), K.PAPEL_BARATO, 0.15f).a(0.85f)
        fun raya(lado: Float, pts: List<Offset>, g: Float = 0.0016f) {
            for (i in 0 until pts.size - 1) drawLine(lapiz, m.q(pt(lado, pts[i].x, pts[i].y, 0.0006f)), m.q(pt(lado, pts[i + 1].x, pts[i + 1].y, 0.0006f)), (g * m.k).coerceAtLeast(0.45f))
        }
        raya(1f, listOf(o(0.074f, 0.02f), o(0.078f, 0.06f), o(0.08f, 0.1f), o(0.078f, 0.14f), o(0.08f, 0.16f)))
        raya(1f, listOf(o(0.072f, 0.03f), o(0.052f, 0.08f), o(0.04f, 0.13f)))
        raya(1f, listOf(o(0.08f, 0.028f), o(0.1f, 0.07f), o(0.118f, 0.11f)))
        raya(1f, listOf(o(0.08f, 0.16f), o(0.07f, 0.178f), o(0.08f, 0.196f), o(0.09f, 0.178f), o(0.08f, 0.16f)))
        raya(1f, listOf(o(0.078f, 0.163f), o(0.056f, 0.162f), o(0.05f, 0.145f), o(0.064f, 0.148f), o(0.078f, 0.163f)))
        raya(1f, listOf(o(0.082f, 0.163f), o(0.104f, 0.16f), o(0.11f, 0.144f), o(0.096f, 0.148f), o(0.082f, 0.163f)))
        raya(-1f, listOf(o(0.03f, 0.06f), o(0.06f, 0.12f), o(0.1f, 0.15f)), 0.0013f)
        raya(-1f, listOf(o(0.03f, 0.06f), o(0.09f, 0.1f), o(0.1f, 0.15f)), 0.0013f)
        for (i in 0 until 5) raya(-1f, listOf(o(0.05f + 0.01f * i, 0.085f + 0.006f * i), o(0.06f + 0.01f * i, 0.07f + 0.006f * i)), 0.001f)
        nieveEncima(L, m.q(pt(-1f, ancho * 0.8f, alto + 0.004f)), m.q(pt(1f, ancho * 0.8f, alto + 0.004f)), 0.003f * m.k)
    }

    /** La normal (del marco) de la media hoja del cuaderno del [lado]: hacia quien mira. */
    private fun normal(lado: Float): V3 {
        val lean = 0.2f; val abre = 0.42f
        val g = V3(0f, cos(lean), sin(lean)); val r = V3(lado * cos(abre), 0f, -sin(abre))
        val n = norma(cruz(r, g))
        return if (n.z > 0f) n * -1f else n
    }

    // ---------------------------------------------------------------- La postal

    /**
     * La tarjeta postal «con dibujos»: de las que ella guarda, las de flores. Un marco de oro pálido y, dentro, tallos
     * en látigo, dos amapolas rojas, un iris y, entre los tallos, **una muchacha de perfil, de dibujo propio y sin rasgos**:
     * la cabeza, el moño y el hombro, de un solo malva, sin halo **[Diseño propio]**. Apoyada en el vidrio. Agrandada 4,3
     * veces.
     */
    private fun DrawScope.postal(L: LuzObjNouveau, m: MarcoObjNouveau) {
        val h = Hoja(m, -0.012f, 0.18f)
        contacto(L, m.q(0f, 0f, -0.012f), 0.05f * m.k, 0.006f * m.k, 0.5f)
        sombraDeHoja(L, m, h, -0.045f, 0.045f, 0.14f)
        fun c(col: Color) = L.c(col, m.n(h.n))
        val carton = h.forma(listOf(o(-0.045f, 0f), o(0.045f, 0f), o(0.045f, 0.14f), o(-0.045f, 0.14f)))
        drawPath(h.forma(listOf(o(-0.045f, 0f), o(0.045f, 0f), o(0.045f, 0.14f), o(-0.045f, 0.14f)), 0.0015f), lerp(c(C.PAPEL), C.TRONCO, 0.35f))
        drawPath(carton, c(C.PAPEL))
        val dentro = h.forma(listOf(o(-0.039f, 0.007f), o(0.039f, 0.007f), o(0.039f, 0.133f), o(-0.039f, 0.133f)))
        drawPath(dentro, Brush.verticalGradient(listOf(c(lerp(C.PAPEL, C.ORO_CLARO, 0.5f)), c(lerp(C.PAPEL, C.SALVIA, 0.35f))), h.q(0f, 0.133f).y, h.q(0f, 0.007f).y))
        clipPath(dentro) {
            with(h) {
                // Los tallos en látigo.
                val tallo = c(C.SALVIA_OSC)
                trazo(listOf(o(-0.03f, 0.007f), o(-0.026f, 0.03f), o(-0.032f, 0.05f), o(-0.024f, 0.07f)), tallo, 0.0022f)
                trazo(listOf(o(0.018f, 0.007f), o(0.024f, 0.03f), o(0.02f, 0.06f), o(0.026f, 0.09f)), tallo, 0.0022f)
                trazo(listOf(o(0.034f, 0.007f), o(0.03f, 0.02f), o(0.034f, 0.026f)), tallo, 0.0018f)
                trazo(listOf(o(-0.004f, 0.007f), o(0.004f, 0.03f), o(-0.002f, 0.05f)), tallo, 0.0016f)
                // La muchacha de perfil, mirando a la derecha: el hombro, el cuello, la cabeza y el moño (sin rasgos, sin halo).
                val malva = c(lerp(C.MALVA, C.PAPEL, 0.25f)); val pelo = c(lerp(C.MALVA, C.TRONCO, 0.55f))
                drawPath(forma(listOf(o(-0.039f, 0.058f), o(-0.026f, 0.07f), o(-0.012f, 0.075f), o(-0.006f, 0.068f), o(0.004f, 0.058f), o(0.004f, 0.045f), o(-0.039f, 0.045f))), malva)
                drawPath(forma(listOf(o(-0.013f, 0.072f), o(-0.006f, 0.072f), o(-0.004f, 0.088f), o(-0.012f, 0.088f))), malva)
                val cabeza = List(16) { i -> val t = i / 16f * 6.2832f; o(-0.006f + 0.0095f * cos(t) + 0.002f * cos(t) * sin(t), 0.096f + 0.012f * sin(t)) }
                drawPath(forma(cabeza), malva)
                drawPath(forma(List(14) { i -> val t = 0.9f + i / 13f * 3.6f; o(-0.0085f + 0.011f * cos(t), 0.099f + 0.011f * sin(t)) }), pelo)
                drawPath(forma(List(12) { i -> val t = i / 12f * 6.2832f; o(-0.019f + 0.0065f * cos(t), 0.103f + 0.006f * sin(t)) }), pelo)
                // Las amapolas (el rojo, dentro del impreso), con su centro oscuro; el iris; los capullos.
                for ((cx, cy, r) in listOf(Triple(0.024f, 0.094f, 0.0105f), Triple(0.03f, 0.03f, 0.008f))) {
                    drawPath(forma(List(16) { i -> val t = i / 16f * 6.2832f; val f = if (i % 4 == 0) 0.75f else 1f; o(cx + r * f * cos(t), cy + r * f * 0.92f * sin(t)) }), c(C.ROJO))
                    drawCircle(c(lerp(C.ROJO, C.NOCHE, 0.6f)), 0.28f * r * m.k, q(cx, cy))
                }
                val iris = c(C.IRIS)
                drawPath(forma(listOf(o(-0.03f, 0.07f), o(-0.024f, 0.084f), o(-0.019f, 0.071f))), iris)
                drawPath(forma(listOf(o(-0.032f, 0.072f), o(-0.038f, 0.064f), o(-0.026f, 0.068f))), iris)
                drawPath(forma(listOf(o(-0.018f, 0.072f), o(-0.012f, 0.064f), o(-0.024f, 0.068f))), iris)
                for ((cx, cy) in listOf(0.026f to 0.118f, -0.032f to 0.112f)) drawCircle(c(C.MALVA), 0.0032f * m.k, q(cx, cy))
            }
        }
        with(h) { trazo(listOf(o(-0.039f, 0.007f), o(0.039f, 0.007f), o(0.039f, 0.133f), o(-0.039f, 0.133f), o(-0.039f, 0.007f)), c(C.ORO), 0.0014f) }
        nieveEncima(L, h.q(-0.04f, 0.141f), h.q(0.04f, 0.141f), 0.003f * m.k)
    }

    // ---------------------------------------------------------------- El libro de las flores

    /**
     * *Le Langage des fleurs*, «el libro viejo de la abuela», de pie contra el vidrio en tres cuartos: la tela malva parda
     * desvaída, gastada en las esquinas y los cantos (asoma el cartón), **una flor estampada** en oro viejo dentro de un
     * filete hundido, el lomo con sus nervios **sin título**, el canto de las hojas amarillentas y, asomando por arriba, una
     * violeta prensada. Agrandado 3,2 veces.
     */
    private fun DrawScope.libro(L: LuzObjNouveau, m: MarcoObjNouveau) {
        val x0 = -0.057f; val x1 = 0.057f; val alto = 0.175f; val z0 = -0.03f; val z1 = 0f
        val lean = 0.12f
        val h = Hoja(m, z0, lean)
        fun en(x: Float, w: Float, z: Float) = V3(x, w * cos(lean), z + w * sin(lean))
        contacto(L, m.q(0f, 0f, -0.015f), 0.07f * m.k, 0.008f * m.k, 0.55f)
        sombraDeHoja(L, m, h, x0, x1, alto)
        val tela = K.TELA_LIBRO
        val nFrente = h.n; val nLomo = V3(-1f, 0f, 0f); val nArriba = V3(0f, cos(lean), -sin(lean))
        // El lomo (a la izquierda), el canto de arriba y la tapa.
        cara(L, m, listOf(en(x0, 0f, z0), en(x0, 0f, z1), en(x0, alto, z1), en(x0, alto, z0)), nLomo, lerp(tela, C.INTERIOR, 0.12f))
        cara(L, m, listOf(en(x0 + 0.003f, alto, z0 + 0.002f), en(x1 - 0.002f, alto, z0 + 0.002f), en(x1 - 0.002f, alto, z1 - 0.002f), en(x0 + 0.003f, alto, z1 - 0.002f)), nArriba, lerp(K.PAPEL_BARATO, C.TABLA, 0.3f))
        cara(L, m, listOf(en(x1, 0f, z0), en(x1, 0f, z1), en(x1, alto, z1), en(x1, alto, z0)), V3(1f, 0f, 0f), lerp(K.PAPEL_BARATO, C.TABLA, 0.3f))
        val tapa = h.forma(listOf(o(x0, 0f), o(x1, 0f), o(x1, alto), o(x0, alto)))
        val cTela = L.c(tela, m.n(nFrente))
        drawPath(tapa, Brush.linearGradient(listOf(lerp(cTela, Color.White, 0.06f), cTela, lerp(cTela, C.NOCHE, 0.12f)), h.q(x0, alto), h.q(x1, 0f)))
        clipPath(tapa) {
            // Lo gastado: los cantos rozados y las esquinas, donde asoma el cartón.
            val gastado = L.c(lerp(tela, K.CARTON, 0.55f), m.n(nFrente))
            with(h) {
                trazo(listOf(o(x1, 0.004f), o(x1, alto - 0.004f)), gastado.a(0.7f), 0.004f)
                trazo(listOf(o(x0 + 0.01f, alto), o(x1, alto)), gastado.a(0.55f), 0.003f)
                trazo(listOf(o(x0 + 0.01f, 0f), o(x1, 0f)), gastado.a(0.5f), 0.003f)
            }
            for ((cx, cy) in listOf(x1 to alto, x1 to 0f)) drawCircle(L.c(lerp(K.CARTON, C.PIEDRA_CALIDA, 0.3f), m.n(nFrente)), 0.011f * m.k, h.q(cx, cy))
            // El filete hundido y la flor estampada, en oro viejo.
            val hundido = lerp(cTela, C.NOCHE, 0.2f).a(0.8f)
            val oro = L.liso(lerp(C.ORO, tela, 0.42f), m.n(nFrente), 0.7f, 12f)
            with(h) {
                trazo(listOf(o(x0 + 0.014f, 0.014f), o(x1 - 0.01f, 0.014f), o(x1 - 0.01f, alto - 0.014f), o(x0 + 0.014f, alto - 0.014f), o(x0 + 0.014f, 0.014f)), hundido, 0.0016f)
                trazo(listOf(o(0.004f, 0.045f), o(0.002f, 0.075f), o(0.004f, 0.105f)), oro, 0.0024f)
                trazo(listOf(o(0.003f, 0.06f), o(-0.016f, 0.08f)), oro, 0.002f)
                trazo(listOf(o(0.003f, 0.07f), o(0.02f, 0.086f)), oro, 0.002f)
                drawPath(forma(listOf(o(0.004f, 0.103f), o(-0.012f, 0.118f), o(-0.008f, 0.132f), o(0.004f, 0.122f), o(0.016f, 0.132f), o(0.02f, 0.118f))), oro)
                drawPath(forma(listOf(o(0.0f, 0.12f), o(0.004f, 0.142f), o(0.008f, 0.12f))), oro)
            }
        }
        // Los nervios del lomo: cuatro relieves, sin título.
        val nervio = lerp(L.c(tela, m.n(nLomo)), Color.White, 0.18f).a(0.8f)
        for (w in listOf(0.035f, 0.07f, 0.105f, 0.14f)) drawLine(nervio, m.q(en(x0 - 0.001f, w, z0 + 0.002f)), m.q(en(x0 - 0.001f, w, z1 - 0.002f)), (0.004f * m.k).coerceAtLeast(0.6f))
        // La violeta prensada que asoma por arriba.
        val tallo = L.c(lerp(C.SALVIA, C.PIEDRA, 0.35f), m.n(nFrente))
        drawLine(tallo, m.q(en(0.025f, alto - 0.01f, -0.014f)), m.q(en(0.034f, alto + 0.028f, -0.016f)), (0.0018f * m.k).coerceAtLeast(0.5f))
        for ((dx, dy) in listOf(-0.005f to 0.004f, 0.005f to 0.004f, 0f to -0.002f)) drawCircle(L.c(lerp(C.MALVA, C.PIEDRA, 0.3f), m.n(nFrente)), 0.0042f * m.k, m.q(en(0.034f + dx, alto + 0.03f + dy, -0.016f)))
        nieveEncima(L, m.q(en(x0, alto + 0.002f, -0.015f)), m.q(en(x1, alto + 0.002f, -0.015f)), 0.004f * m.k)
    }

    // ---------------------------------------------------------------- El abanico

    /**
     * El abanico de papel plegado, «impreso en el taller, con el anuncio de un chocolate de un lado y un ramo de lirios
     * del otro»: abierto, de pie contra el vidrio, de cara el ramo de lirios (violetas, con sus hojas de espada y una faja de
     * oro); los dos últimos pliegues, doblados hacia delante, enseñan el revés: el pardo del chocolate con su taza y una faja
     * roja (el rojo, dentro del impreso), sin marca ni letras. Las varillas de madera, el clavillo de latón y el zigzag de
     * los pliegues, cada uno con su luz. Agrandado 2,1 veces.
     */
    private fun DrawScope.abanico(L: LuzObjNouveau, m: MarcoObjNouveau) {
        val h = Hoja(m, -0.01f, 0.24f)
        val piv = o(0f, 0.012f); val r0 = 0.085f; val r1 = 0.215f
        val pliegues = 12; val a0 = -1.047f; val paso = 2.094f / pliegues
        val doblados = 2
        fun en(r: Float, a: Float) = o(piv.x + r * sin(a), piv.y + r * cos(a))
        contacto(L, m.q(0f, 0f, -0.01f), 0.05f * m.k, 0.006f * m.k, 0.5f)
        sombraDeHoja(L, m, h, -0.19f, 0.19f, 0.2f)
        // Las varillas (debajo del país): de madera, en abanico desde el clavillo.
        val madera = L.c(K.MADERA, m.n(h.n))
        with(h) { for (i in 0..pliegues - doblados) trazo(listOf(piv, en(r0 + 0.005f, a0 + i * paso)), lerp(madera, C.TRONCO, 0.25f), 0.0035f) }
        // El país: cada pliegue, una faceta con su normal (monte y valle alternados).
        val papel = lerp(C.PAPEL, C.ORO_CLARO, 0.25f)
        val facetas = ArrayList<Pair<List<Offset>, V3>>()
        for (i in 0 until pliegues - doblados) {
            val aa = a0 + i * paso; val ab = aa + paso; val am = aa + paso / 2f
            val t = V3(cos(am), -sin(am), 0f)
            val n = norma(h.n + t * (if (i % 2 == 0) 0.42f else -0.42f))
            facetas += listOf(en(r0, aa), en(r1, aa), en(r1, ab), en(r0, ab)) to n
        }
        for ((pts, n) in facetas) drawPath(h.forma(pts), L.c(papel, m.n(n)))
        val pais = h.forma(List(pliegues - doblados + 1) { i -> en(r1, a0 + i * paso) } + List(pliegues - doblados + 1) { i -> en(r0, a0 + (pliegues - doblados - i) * paso) })
        clipPath(pais) {
            with(h) {
                fun c(col: Color) = L.c(col, m.n(h.n))
                // El ramo de lirios: los tallos y las hojas de espada, de abajo; las flores, arriba.
                val hoja = c(C.SALVIA); val hojaOsc = c(C.SALVIA_OSC)
                for ((a, r) in listOf(-0.62f to 0.19f, -0.25f to 0.2f, 0.12f to 0.19f, 0.4f to 0.17f)) trazo(listOf(en(r0, a * 0.4f), en(r * 0.9f, a)), hojaOsc, 0.003f)
                for ((a, d) in listOf(-0.42f to 0.13f, -0.05f to -0.15f, 0.28f to 0.12f, -0.8f to 0.1f)) drawPath(forma(listOf(en(r0, a * 0.5f - 0.04f), en(r0 + 0.07f, a + d), en(0.18f, a + 1.3f * d), en(r0 + 0.07f, a + d + 0.05f), en(r0, a * 0.5f + 0.04f))), hoja)
                for ((a, r) in listOf(-0.62f to 0.175f, -0.25f to 0.188f, 0.12f to 0.176f, 0.42f to 0.158f)) {
                    val cc = en(r, a); val s = 0.021f
                    drawPath(forma(listOf(o(cc.x - 0.4f * s, cc.y), o(cc.x, cc.y + 1.2f * s), o(cc.x + 0.4f * s, cc.y))), c(lerp(C.IRIS, C.MALVA, 0.25f)))
                    drawPath(forma(listOf(o(cc.x - 0.2f * s, cc.y + 0.1f * s), o(cc.x - 1.1f * s, cc.y - 0.5f * s), o(cc.x - 0.3f * s, cc.y - 0.6f * s))), c(C.IRIS))
                    drawPath(forma(listOf(o(cc.x + 0.2f * s, cc.y + 0.1f * s), o(cc.x + 1.1f * s, cc.y - 0.5f * s), o(cc.x + 0.3f * s, cc.y - 0.6f * s))), c(C.IRIS))
                    drawCircle(c(C.AMARILLO), 0.15f * s * m.k, q(cc.x, cc.y - 0.1f * s))
                }
                // Las fajas de oro de arriba y de abajo.
                trazo(List(11) { i -> en(r1 - 0.006f, a0 + (pliegues - doblados) * paso * i / 10f) }, c(C.ORO), 0.004f)
                trazo(List(11) { i -> en(r0 + 0.004f, a0 + (pliegues - doblados) * paso * i / 10f) }, c(C.ORO), 0.0025f)
            }
        }
        // El zigzag sobre lo impreso: los pliegues de sombra, más oscuros; las crestas, con su filo de luz.
        for ((i, f) in facetas.withIndex()) if (i % 2 == 1) drawPath(h.forma(f.first), lerp(L.c(papel, m.n(f.second)), C.NOCHE, 0.2f).a(0.32f), blendMode = BlendMode.Multiply)
        val cresta = lerp(L.c(papel, m.n(h.n)), Color.White, 0.35f).a(0.5f * (1f - 0.6f * L.noche) + L.gas)
        with(h) { for (i in 1 until pliegues - doblados step 2) trazo(listOf(en(r0, a0 + i * paso), en(r1, a0 + i * paso)), cresta, 0.0012f, -0.001f) }
        // Los pliegues doblados hacia delante: el revés del chocolate, con su taza y la faja roja.
        val ab = a0 + (pliegues - doblados) * paso
        val reves = List(doblados + 1) { i -> ab - i * paso }
        val pardo = L.c(K.CHOCOLATE, m.n(norma(h.n + V3(0.3f, 0.1f, 0f))))
        val doblez = h.forma(reves.map { en(r1 - 0.004f, it) } + reves.reversed().map { en(r0 + 0.003f, it) }, -0.004f)
        drawPath(doblez, pardo)
        clipPath(doblez) {
            with(h) {
                trazo(reves.map { en(r1 - 0.012f, it) }, L.c(C.ROJO, m.n(h.n)), 0.008f, -0.005f)
                val cc = en(0.15f, ab - 0.11f); val s = 0.012f; val loza = L.c(C.PAPEL, m.n(h.n))
                drawPath(forma(listOf(o(cc.x - s, cc.y + 0.7f * s), o(cc.x + s, cc.y + 0.7f * s), o(cc.x + 0.7f * s, cc.y - 0.6f * s), o(cc.x - 0.7f * s, cc.y - 0.6f * s)), -0.005f), loza)
                trazo(listOf(o(cc.x + s, cc.y + 0.4f * s), o(cc.x + 1.5f * s, cc.y + 0.2f * s), o(cc.x + 0.8f * s, cc.y - 0.3f * s)), loza, 0.0022f, -0.005f)
                trazo(listOf(o(cc.x - 1.4f * s, cc.y - 0.75f * s), o(cc.x + 1.4f * s, cc.y - 0.75f * s)), loza, 0.0025f, -0.005f)
            }
        }
        // Las guardas: la de la izquierda y la doblada, más gruesas; el clavillo.
        val guarda = L.c(K.MADERA_OSC, m.n(h.n))
        with(h) {
            trazo(listOf(piv, en(r1 + 0.006f, a0)), guarda, 0.006f, -0.002f)
            trazo(listOf(piv, en(r1 + 0.004f, ab - doblados * paso)), guarda, 0.006f, -0.006f)
        }
        drawCircle(L.liso(K.LATON, m.n(h.n), 1f), 0.006f * m.k, h.q(piv.x, piv.y, -0.007f))
        nieveEncima(L, h.q(-0.12f, 0.19f), h.q(0.05f, 0.215f), 0.004f * m.k)
    }

    // ---------------------------------------------------------------- El periódico

    /**
     * El periódico del padre, doblado por la mitad y con la mitad de abajo hacia fuera (la del folletín, «lo que lee primero
     * toda la casa»), de pie contra el vidrio: cinco columnas de renglones que no se leen, un grabado en una, la doble raya
     * y, abajo, el folletín con su título de trazos gruesos. El papel gris amarillento, el lomo del doblez y los cantos de
     * los pliegos. Agrandado 2,3 veces.
     */
    private fun DrawScope.periodico(L: LuzObjNouveau, m: MarcoObjNouveau) {
        val h = Hoja(m, -0.016f, 0.2f)
        val u0 = -0.145f; val u1 = 0.145f; val alto = 0.205f
        contacto(L, m.q(0f, 0f, -0.016f), 0.15f * m.k, 0.008f * m.k, 0.5f)
        sombraDeHoja(L, m, h, u0, u1, alto)
        val papel = L.c(K.DIARIO, m.n(h.n))
        // Los cantos de los pliegos por detrás (un poco corridos) y la hoja de delante.
        for (i in 2 downTo 1) drawPath(h.forma(listOf(o(u0 + 0.002f * i, 0f), o(u1 + 0.004f * i, 0f), o(u1 + 0.004f * i, alto - 0.003f * i), o(u0 + 0.002f * i, alto - 0.003f * i)), 0.003f * i), lerp(papel, C.TRONCO, 0.12f + 0.08f * i))
        val hoja = h.forma(listOf(o(u0, 0f), o(u1, 0f), o(u1, alto), o(u0, alto)))
        drawPath(hoja, Brush.verticalGradient(listOf(lerp(papel, Color.White, 0.08f), papel, lerp(papel, C.TRONCO, 0.1f)), h.q(0f, alto).y, h.q(0f, 0f).y))
        // El lomo del doblez, arriba: más claro.
        with(h) { trazo(listOf(o(u0 + 0.002f, alto - 0.002f), o(u1 - 0.002f, alto - 0.002f)), lerp(papel, Color.White, 0.3f).a(0.8f), 0.004f) }
        // Lo impreso: renglones de trazos, columnas, un grabado, la doble raya y el folletín.
        val tinta = lerp(L.c(K.GRAFITO, m.n(h.n)), papel, 0.35f).a(0.75f)
        val fuerte = lerp(L.c(K.TINTA, m.n(h.n)), papel, 0.2f).a(0.85f)
        val margen = 0.012f; val col = (u1 - u0 - 2f * margen - 4f * 0.006f) / 5f
        clipPath(hoja) {
            with(h) {
                for (c in 0 until 5) {
                    val x0 = u0 + margen + c * (col + 0.006f); val x1 = x0 + col
                    // Arriba, la columna corrida; en la tercera, un grabado; en la quinta, un título de dos trazos.
                    var w = alto - 0.016f
                    if (c == 4) { trazo(listOf(o(x0 + 0.004f, w), o(x1 - 0.006f, w)), fuerte, 0.004f); w -= 0.012f }
                    if (c == 2) {
                        drawPath(forma(listOf(o(x0, w), o(x1, w), o(x1, w - 0.05f), o(x0, w - 0.05f))), lerp(papel, K.GRAFITO, 0.3f))
                        drawPath(forma(listOf(o(x0 + 0.006f, w - 0.05f), o(x0 + 0.02f, w - 0.022f), o(x1 - 0.012f, w - 0.034f), o(x1, w - 0.05f))), lerp(papel, K.GRAFITO, 0.5f))
                        w -= 0.058f
                    }
                    var fila = 0
                    while (w > 0.092f) {
                        val corto = if ((fila * 7 + c * 3) % 5 == 0) 0.35f * col else 0f
                        trazo(listOf(o(x0, w), o(x1 - corto, w)), tinta, 0.0028f)
                        w -= 0.0095f; fila++
                    }
                    // El folletín: debajo de la doble raya, renglones más apretados; en la primera columna, su título.
                    var f = 0.07f
                    if (c == 0) { trazo(listOf(o(x0 + 0.006f, f), o(x1 - 0.004f, f)), fuerte, 0.0045f); f -= 0.013f }
                    while (f > 0.012f) { trazo(listOf(o(x0, f), o(x1 - (if ((f * 1000).toInt() % 3 == 0) 0.3f * col else 0f), f)), tinta, 0.0024f); f -= 0.0085f }
                    if (c < 4) trazo(listOf(o(x1 + 0.003f, 0.01f), o(x1 + 0.003f, alto - 0.012f)), tinta.a(0.3f), 0.0008f)
                }
                trazo(listOf(o(u0 + margen, 0.084f), o(u1 - margen, 0.084f)), fuerte, 0.0018f)
                trazo(listOf(o(u0 + margen, 0.079f), o(u1 - margen, 0.079f)), fuerte, 0.0012f)
            }
        }
        nieveEncima(L, h.q(u0 + 0.01f, alto + 0.003f), h.q(u1 - 0.01f, alto + 0.003f), 0.004f * m.k)
    }
}
