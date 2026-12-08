package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.a
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.bola
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.brillo
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.contacto
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.cruz
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.nieveEncima
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.norma
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.punto
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjGalia.tubo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Cosa
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.curva
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/**
 * Los grandes de Segomaros, de pie y apoyados: **el escudo**, **la espada** y **el carnyx**, arrimados al tronco del roble
 * (o, el día del muérdago, a la pared de la cabaña), y **la lanza**, siempre contra la pared de la cabaña, a la izquierda
 * de la puerta, con la hoja sobre la paja del alero (en el roble subiría por media copa). **El caldero**, colgado en su
 * trípode, va en [CalderoGalia]. Van a su tamaño de verdad, con la escala del sitio (unos 84 puntos por metro en el roble,
 * 30 en la cabaña); solo la hoja de la lanza va más grande (×1,6), para que se lea **[Diseño propio]**.
 *
 * - **El escudo**: el largo y ovalado de La Tène final, de tablas cubiertas de cuero, con la espina de madera de arriba
 *   abajo y el umbo de hierro de aletas, clavado; pintado de colores lisos (ocre con una banda verde), **sin emblema**.
 * - **La espada**: larga, en su vaina de hierro con la boca de campana, la contera de botones y la presilla de atrás, de la
 *   que cuelga la cadena del cinto, de bronce, que se enrosca en el suelo; la empuñadura de madera oscura y el pomo de
 *   bronce. Para que se lea contra la corteza: el contorno oscuro, el filo claro del canto de la luz, el brillo del pomo y
 *   de la cadena y su sombra en el tronco **[Diseño propio]**.
 * - **El carnyx**: la trompa alta de bronce, con sus anillos, la boquilla doblada abajo y arriba la cabeza de jabalí de
 *   perfil, con las fauces abiertas, el colmillo, la oreja y la cresta; arrimado, no levantado como estandarte.
 * - **La lanza**: el asta de fresno, oscura y gruesa para que se lea contra la paja; el regatón y la hoja ancha de hierro,
 *   de hoja de laurel, con su nervio, una mitad a la luz y la otra honda; su sombra, en la pared.
 */
internal object GrandesGalia {
    private val K = ColorObjGalia
    private val C = ColorGalia
    private val PI_F = PI.toFloat()

    /** El pie del tronco del roble (su borde derecho, sobre la raíz) y el de la pared de la cabaña, a la izquierda de la puerta. */
    private val ROBLE = MarcoObjGalia(Offset(42f, 277f), 84f, 0.4f)
    private val CABANA = MarcoObjGalia(Offset(306f, 232f), 30f, 0.4f)

    /** El color del campo del escudo y el de su banda: los de la casa, lisos **[Diseño propio]**. */
    private val CAMPO = lerp(K.GUALDA, C.BARRO, 0.42f)
    private val BANDA = lerp(K.VERDE, C.ROCA, 0.12f)

    fun grande(id: String, L: LuzObjGalia, sitio: ObjetosGalia.Sitio): Cosa? {
        val enRoble = sitio == ObjetosGalia.Sitio.ROBLE
        if (id == "escudo") return escudo(L, enRoble)
        if (id == "espada") return espada(L, enRoble)
        if (id == "carnyx") return carnyx(L, enRoble)
        if (id == "lanza") return lanza(L)
        if (id == "caldero") return CalderoGalia.caldero(L)
        return null
    }

    // ---------------------------------------------------------------- El escudo

    private fun escudo(L: LuzObjGalia, enRoble: Boolean): Cosa {
        val a = if (enRoble) ApoyoGalia(ROBLE, V3(-0.19f, 0f, -0.1f), V3(-0.1f, 1f, 0.26f), V3(0.95f, 0f, 0.3f))
        else ApoyoGalia(CABANA, V3(-0.05f, 0f, -0.1f), V3(0.02f, 1f, 0.26f), V3(1f, 0f, -0.1f))
        val k = a.m.k
        val hy = 0.52f; val hx = 0.25f
        // El óvalo largo, algo cuadrado (una superelipse).
        fun borde(f: Float, n: Int = 40): List<Offset> = (0 until n).map { i ->
            val ang = 2f * PI_F * i / n; val cs = cos(ang); val sn = sin(ang)
            a.q(hy + sign(sn) * abs(sn).pow(0.78f) * hy * f, sign(cs) * abs(cs).pow(0.78f) * hx * f)
        }
        val contorno = borde(1f)
        val forma = poligono(contorno)
        return Cosa(forma, a.q(0f, 0f)) {
            arrimada(L, contorno, k)
            contacto(L, a.q(0.01f, 0f, -0.03f), hx * k * 0.95f, 0.05f * k, 0.6f)
            // El campo, combado: de lado a lado cambia la luz.
            val lados = listOf(-1f, -0.5f, 0f, 0.5f, 1f)
            drawPath(forma, Brush.linearGradient(lados.map { L.c(CAMPO, a.normal(it * 1.1f, 0.08f)) }, a.q(hy, -hx), a.q(hy, hx)))
            clipPath(forma) {
                // La banda verde del borde, pintada.
                drawPath(poligono(borde(0.9f)), Brush.linearGradient(lados.map { L.c(BANDA, a.normal(it * 1.1f, 0.08f)) }, a.q(hy, -hx), a.q(hy, hx)), style = Stroke(0.045f * k))
                // Las juntas de las tablas, bajo el cuero, y el roce del uso.
                val junta = L.c(lerp(CAMPO, C.MADERA, 0.5f), a.n).a(0.3f)
                for (u in listOf(-0.15f, -0.075f, 0.075f, 0.15f)) drawLine(junta, a.q(0.04f, u), a.q(2f * hy - 0.04f, u), 0.45f)
                val roce = L.c(lerp(CAMPO, Color.White, 0.35f), a.normal(0.3f, 0.3f)).a(0.55f)
                for ((s, u) in listOf(0.18f to 0.12f, 0.3f to -0.16f, 0.72f to 0.18f, 0.86f to -0.1f)) drawLine(roce, a.q(s, u), a.q(s + 0.035f, u + 0.025f), 0.5f, StrokeCap.Round)
                // El barro de abajo, donde pisa.
                drawPath(forma, Brush.linearGradient(listOf(L.c(C.TIERRA_OSC, a.n).a(0.55f), Color.Transparent), a.q(0f, 0f), a.q(0.16f, 0f)))
                // La espina de madera, de arriba abajo.
                tubo(L, listOf(a.q(0.05f, 0f, 0.01f), a.q(hy, 0f, 0.025f), a.q(2f * hy - 0.05f, 0f, 0.01f)), listOf(0.02f * k, 0.022f * k, 0.02f * k), hondo = 0.1f) { lerp(CAMPO, C.MADERA, 0.25f) }
            }
            // El ribete de cuero del canto.
            drawPath(forma, L.c(lerp(K.CUERO, K.NEGRO, 0.3f), a.n), style = Stroke(0.022f * k))
            drawPath(curva(borde(1f, 24).subList(2, 11)), L.c(lerp(K.CUERO, Color.White, 0.2f), a.normal(0f, 0.9f)).a(0.7f), style = Stroke(0.6f))
            // El umbo de hierro: las aletas clavadas y la cazoleta sobre la espina.
            val aletas = listOf(a.q(hy - 0.045f, -0.115f, 0.03f), a.q(hy - 0.026f, -0.04f, 0.03f), a.q(hy - 0.026f, 0.04f, 0.03f), a.q(hy - 0.045f, 0.115f, 0.03f),
                a.q(hy + 0.045f, 0.115f, 0.03f), a.q(hy + 0.026f, 0.04f, 0.03f), a.q(hy + 0.026f, -0.04f, 0.03f), a.q(hy + 0.045f, -0.115f, 0.03f))
            drawPath(poligono(aletas), Brush.linearGradient(lados.map { L.metal(K.HIERRO, a.normal(it * 0.8f, 0.1f), 0.5f) }, a.q(hy, -0.12f), a.q(hy, 0.12f)))
            drawPath(poligono(aletas), L.c(K.NEGRO, a.n).a(0.5f), style = Stroke(0.4f))
            val cazoleta = (0 until 20).map { i -> val ang = 2f * PI_F * i / 20; a.q(hy + 0.08f * sin(ang), 0.048f * cos(ang), 0.05f) }
            val p = L.principal
            val centro = a.q(hy + 0.03f * p.y, 0.025f * punto(p, a.lado), 0.05f)
            drawPath(poligono(cazoleta), Brush.radialGradient(listOf(L.metal(K.HIERRO_CLARO, p, 1.2f), L.c(K.HIERRO, a.n), L.c(K.HIERRO, a.normal(-p.x, -0.5f))), centro, 0.08f * k))
            for ((s, u) in listOf(0.032f to 0.1f, -0.032f to 0.1f, 0.032f to -0.1f, -0.032f to -0.1f)) {
                drawCircle(L.metal(K.HIERRO_CLARO, a.normal(0f, 0.4f), 1.2f), 0.009f * k, a.q(hy + s, u, 0.035f))
                drawCircle(L.c(K.NEGRO, a.n).a(0.5f), 0.006f * k, a.q(hy + s, u, 0.035f) + Offset(0.25f, 0.35f))
            }
            nieveEncima(L, a.q(2f * hy - 0.03f, 0f), hx * k * 0.7f, 0.04f * k)
        }
    }

    // ---------------------------------------------------------------- La espada

    private fun espada(L: LuzObjGalia, enRoble: Boolean): Cosa {
        val a = if (enRoble) ApoyoGalia(ROBLE, V3(0.03f, 0f, -0.1f), V3(-0.5f, 1f, 0.12f), V3(1f, 0f, 0f))
        else ApoyoGalia(CABANA, V3(-0.12f, 0f, -0.1f), V3(0.1f, 1f, 0.26f), V3(1f, 0f, -0.1f))
        val k = a.m.k
        // La vaina: el medio ancho a cada altura; arriba, la boca de campana.
        val perfil = listOf(0f to 0.006f, 0.012f to 0.016f, 0.035f to 0.022f, 0.08f to 0.024f, 0.4f to 0.026f, 0.68f to 0.028f, 0.72f to 0.031f, 0.755f to 0.035f)
        val der = perfil.map { (s, w) -> a.q(s, w) }; val izq = perfil.map { (s, w) -> a.q(s, -w) }
        val boca = listOf(a.q(0.765f, 0.035f), a.q(0.752f, 0.016f), a.q(0.748f, 0f), a.q(0.752f, -0.016f), a.q(0.765f, -0.035f))
        val vaina = der + boca + izq.reversed()
        val mango = listOf(0.775f to 0.034f, 0.79f to 0.014f, 0.84f to 0.011f, 0.885f to 0.014f, 0.9f to 0.021f, 0.922f to 0.014f, 0.93f to 0f)
        val silueta = der + mango.map { (s, w) -> a.q(s, w) } + mango.reversed().map { (s, w) -> a.q(s, -w) } + izq.reversed()
        val cadena = cadenaDelCinto(a)
        return Cosa(poligono(silueta), a.q(0f, 0f)) {
            arrimada(L, silueta, k, fuerza = 0.8f, largo = 1.35f)
            // Lo que tapa la vaina al tronco, a la sombra del roble: un halo oscuro corrido hacia el lado sin luz.
            drawPath(poligono(silueta.map { it + Offset(-L.principal.x * 1.1f, 0.7f) }), Color(0xFF2A2430).a(0.32f), style = Stroke(2f), blendMode = BlendMode.Multiply)
            arrimadaTrazo(L, cadena.map { a.m.q(it) }, 0.012f * k, k, fuerza = 0.7f)
            contacto(L, a.q(0f, -0.03f, -0.05f), 0.1f * k, 0.03f * k, 0.55f)
            // La vaina, combada, con su nervio y los ribetes de los cantos.
            val lados = listOf(-1f, -0.4f, 0f, 0.4f, 1f)
            drawPath(poligono(vaina), Brush.linearGradient(lados.map { L.metal(lerp(K.HIERRO, K.HIERRO_CLARO, 0.35f), a.normal(it * 0.8f, 0.05f), 0.6f) }, a.q(0.4f, -0.027f), a.q(0.4f, 0.027f)))
            drawLine(L.metal(lerp(K.HIERRO, K.HIERRO_CLARO, 0.6f), a.normal(-0.2f, 0.3f), 0.8f), a.q(0.1f, -0.002f), a.q(0.66f, -0.002f), 0.55f)
            drawLine(L.c(K.NEGRO, a.n).a(0.45f), a.q(0.1f, 0.006f), a.q(0.66f, 0.007f), 0.4f)
            // El contorno oscuro, que la despega de la corteza, y los cantos: el de la luz, con su filo claro; el otro, hondo.
            drawPath(poligono(vaina), K.NEGRO.a(0.6f), style = Stroke(0.75f))
            val ribete = L.c(lerp(K.HIERRO, K.NEGRO, 0.4f), a.n)
            drawPath(curva(der), ribete, style = Stroke(0.5f)); drawPath(curva(izq), ribete, style = Stroke(0.5f))
            val luz = if (punto(L.principal, a.lado) >= 0f) 1f else -1f
            drawPath(curva(perfil.drop(2).map { (s, w) -> a.q(s, luz * w * 0.72f) }), L.metal(lerp(K.HIERRO_CLARO, Color.White, 0.35f), a.normal(luz * 0.9f, 0.2f), 1.6f).a(0.95f), style = Stroke(0.7f))
            drawPath(curva(perfil.drop(2).map { (s, w) -> a.q(s, -luz * w * 0.7f) }), L.c(lerp(K.HIERRO, K.NEGRO, 0.35f), a.normal(-luz * 0.95f, 0f)).a(0.7f), style = Stroke(0.55f))
            // La contera, con sus dos botones, y la boca de la vaina.
            drawLine(ribete, a.q(0.12f, -0.025f), a.q(0.12f, 0.025f), 0.6f)
            for (u in listOf(-0.027f, 0.027f)) bola(L, a.q(0.085f, u), 0.008f * k, K.HIERRO, metal = 1f)
            drawLine(ribete, a.q(0.67f, -0.029f), a.q(0.67f, 0.029f), 0.6f)
            // La presilla de atrás, que asoma por la izquierda, y su anilla, de donde sale la cadena.
            drawPath(poligono(a.q(0.6f, -0.027f), a.q(0.6f, -0.042f), a.q(0.655f, -0.042f), a.q(0.655f, -0.027f)), L.metal(K.HIERRO, a.normal(-0.8f, 0f)))
            drawCircle(L.metal(K.HIERRO, a.normal(-0.5f, 0.3f)), 0.011f * k, a.q(0.628f, -0.05f), style = Stroke(0.6f))
            // La guarda, que sigue la boca; la empuñadura de madera oscura, con dos anillos, y el pomo de bronce.
            drawPath(poligono(a.q(0.766f, 0.035f), a.q(0.753f, 0f), a.q(0.766f, -0.035f), a.q(0.78f, -0.03f), a.q(0.78f, 0.03f)), L.metal(K.HIERRO_CLARO, a.normal(0f, 0.5f), 1.2f))
            tubo(L, listOf(a.q(0.78f, 0f), a.q(0.84f, 0f), a.q(0.89f, 0f)), listOf(0.014f * k, 0.011f * k, 0.014f * k), hondo = 0.1f) { K.CUERNO_OSCURO }
            for (s in listOf(0.8f, 0.87f)) drawLine(L.metal(K.BRONCE, a.normal(0f, 0.3f)), a.q(s, -0.013f), a.q(s, 0.013f), 0.6f)
            bola(L, a.q(0.905f, 0f), 0.023f * k, K.BRONCE, metal = 1.3f)
            drawCircle(K.NEGRO.a(0.5f), 0.023f * k, a.q(0.905f, 0f), style = Stroke(0.45f))
            brillo(L, a.q(0.905f, 0f) + Offset(L.principal.x * 0.008f * k, -0.008f * k), 0.006f * k, 0.005f * k, 1f)
            cadena(L, cadena, a.m)
            nieveEncima(L, a.q(0.93f, 0f), 0.03f * k, 0.015f * k)
        }
    }

    /** La cadena del cinto: cuelga de la anilla de la presilla y se enrosca en el suelo, delante del pie (puntos en metros). */
    private fun cadenaDelCinto(a: ApoyoGalia): List<V3> {
        val anilla = a.p(0.628f, -0.05f)
        val cuelga = listOf(0f to 0f, 0.25f to 0.012f, 0.5f to 0.018f, 0.75f to 0.014f, 0.95f to 0.004f).map { (f, x) -> V3(anilla.x + x, anilla.y * (1f - f) + 0.01f * f, anilla.z - 0.05f * f) }
        val c = V3(anilla.x + 0.04f, 0.008f, anilla.z - 0.11f)
        val rosca = (0..14).map { i -> val ang = -1.2f + 2f * PI_F * 1.4f * i / 14f; val r = 0.055f - 0.03f * i / 14f; c + V3(r * cos(ang), 0f, r * sin(ang) * 0.8f) }
        return cuelga + rosca
    }

    /** Una cadena de eslabones a lo largo de [eje] (en metros): de frente y de canto, alternados, con su brillo. */
    private fun DrawScope.cadena(L: LuzObjGalia, eje: List<V3>, m: MarcoObjGalia) {
        val pts = eje.map { m.q(it) }
        if (m.k < 50f) {
            // Lejos (en la cabaña), los eslabones no se distinguen: un hilo de hierro con su brillo a trechos.
            drawPath(curva(pts), L.c(K.BRONCE, V3(0f, 0.5f, -0.8f)), style = Stroke(0.5f, cap = StrokeCap.Round))
            for (j in pts.indices step 3) drawCircle(L.metal(lerp(K.BRONCE, K.ORO, 0.35f), V3(0f, 0.6f, -0.8f), 1f), 0.3f, pts[j])
            return
        }
        val paso = 0.03f * m.k
        var i = 0; var resto = 0f; var n = 0
        while (i < pts.size - 1) {
            val a = pts[i]; val b = pts[i + 1]; val d = b - a; val l = d.getDistance()
            if (l < 0.01f) { i++; continue }
            val u = d / l; val p = Offset(-u.y, u.x)
            var t = resto
            while (t < l) {
                val c = a + u * t
                if (n % 2 == 0) {
                    val anillo = (0 until 8).map { j -> val ang = 2f * PI_F * j / 8; c + u * (paso * 0.55f * cos(ang)) + p * (paso * 0.32f * sin(ang)) }
                    drawPath(poligono(anillo), L.metal(K.BRONCE, V3(p.x, 0.5f, -0.8f), 1.3f), style = Stroke(0.7f))
                } else {
                    drawLine(L.metal(lerp(K.BRONCE, K.ORO, 0.35f), V3(0f, 0.6f, -0.8f), 1.3f), c - u * (paso * 0.5f), c + u * (paso * 0.5f), 0.7f, StrokeCap.Round)
                    if (n % 4 == 1) brillo(L, c, 0.45f, 0.4f, 0.9f)
                }
                n++; t += paso
            }
            resto = t - l; i++
        }
    }

    // ---------------------------------------------------------------- El carnyx

    private fun carnyx(L: LuzObjGalia, enRoble: Boolean): Cosa {
        val a = if (enRoble) ApoyoGalia(ROBLE, V3(-0.05f, 0f, -0.1f), V3(-0.16f, 1f, 0.1f), V3(1f, 0f, 0f))
        else ApoyoGalia(CABANA, V3(-0.12f, 0f, -0.1f), V3(0.05f, 1f, 0.26f), V3(1f, 0f, -0.1f))
        val k = a.m.k
        // El tubo: la boquilla doblada abajo, hacia delante, y arriba el cuello que se vuelve a la cabeza (s, u, g; radio).
        val tramos = listOf(
            floatArrayOf(0.05f, -0.13f, -0.16f, 0.011f), floatArrayOf(0.03f, -0.09f, -0.13f, 0.013f), floatArrayOf(0.035f, -0.04f, -0.08f, 0.015f),
            floatArrayOf(0.065f, -0.01f, -0.03f, 0.016f), floatArrayOf(0.13f, 0f, 0f, 0.017f), floatArrayOf(0.45f, 0f, 0f, 0.019f), floatArrayOf(0.8f, 0f, 0f, 0.021f),
            floatArrayOf(1.12f, 0f, 0f, 0.023f), floatArrayOf(1.42f, 0f, 0f, 0.026f), floatArrayOf(1.5f, 0.015f, 0f, 0.028f), floatArrayOf(1.552f, 0.05f, 0f, 0.03f),
            floatArrayOf(1.575f, 0.1f, 0f, 0.032f),
        )
        val eje = tramos.map { a.q(it[0], it[1], it[2]) }
        val radios = tramos.map { it[3] * k }
        // La cabeza de jabalí, de perfil, mirando a la derecha y algo arriba: (h a lo largo, v hacia arriba). Larga y en cuña,
        // la frente recta hasta la jeta, la quijada abierta, el colmillo fuera y la cresta de cerdas en el cogote.
        val b = 0.12f
        val ha = norma(a.lado * cos(b) + a.arriba * sin(b)); val hb = norma(a.arriba * cos(b) - a.lado * sin(b))
        val n0 = a.p(1.575f, 0.1f)
        fun h(x: Float, y: Float, g: Float = 0f): Offset = a.m.q(n0 + ha * x + hb * y + a.n * g)
        val cabeza = listOf(0f to 0.04f, 0.04f to 0.056f, 0.1f to 0.05f, 0.17f to 0.037f, 0.235f to 0.027f, 0.276f to 0.025f, 0.284f to 0.011f, 0.277f to -0.005f,
            0.2f to -0.007f, 0.13f to -0.009f, 0.1f to -0.012f, 0.17f to -0.031f, 0.236f to -0.049f, 0.232f to -0.062f, 0.15f to -0.056f,
            0.07f to -0.047f, 0.02f to -0.041f, 0f to -0.036f).map { (x, y) -> h(x, y) }
        val cresta = (0..7).flatMap { i ->
            val x = -0.07f + i * 0.02f; val y = 0.036f + 0.0025f * i
            listOf(h(x, y), h(x - 0.012f, y + 0.03f - 0.0015f * i))
        } + listOf(h(0.085f, 0.05f), h(-0.07f, 0.02f))
        val forma = poligono(envolvente(eje + cabeza + cresta))
        return Cosa(forma, a.q(0f, 0f)) {
            arrimadaTrazo(L, eje, 0.045f * k, k)
            arrimada(L, cabeza, k)
            contacto(L, a.q(0.02f, -0.05f, -0.08f), 0.1f * k, 0.03f * k, 0.5f)
            tubo(L, eje, radios, metal = 1f, hondo = 0.2f) { f -> lerp(K.BRONCE, K.BRONCE_VERDE, (0.25f - abs(f - 0.45f)).coerceAtLeast(0f)) }
            // Los anillos del tubo.
            for (i in listOf(4, 5, 6, 7, 8)) {
                val d = eje[(i + 1).coerceAtMost(eje.size - 1)] - eje[i - 1]; val l = d.getDistance().coerceAtLeast(0.01f); val p = Offset(-d.y / l, d.x / l) * (radios[i] * 1.25f)
                drawLine(L.metal(lerp(K.BRONCE, K.ORO, 0.25f), a.normal(-0.2f, 0.3f), 0.5f), eje[i] - p, eje[i] + p, 0.022f * k)
                drawLine(L.c(K.NEGRO, a.n).a(0.35f), eje[i] - p + Offset(0f, 0.022f * k * 0.6f), eje[i] + p + Offset(0f, 0.022f * k * 0.6f), 0.4f)
            }
            // La boquilla.
            bola(L, eje.first(), 0.016f * k, K.BRONCE, metal = 1f)
            // La cresta de cerdas, detrás de la cabeza: dientes de sierra echados hacia atrás.
            val cima = norma(hb + a.n * 0.6f)
            drawPath(poligono(cresta.subList(0, 16) + h(0.085f, 0.045f) + h(-0.07f, 0.03f)), L.metal(lerp(K.BRONCE, K.NEGRO, 0.12f), cima, 0.6f))
            // La cabeza: el bronce, con la luz arriba y la sombra en la quijada.
            drawPath(poligono(cabeza), Brush.linearGradient(listOf(L.metal(K.BRONCE, cima, 0.7f), L.metal(K.BRONCE, a.n, 0.5f), L.c(lerp(K.BRONCE, K.NEGRO, 0.3f), norma(a.n - hb))), h(0.12f, 0.06f), h(0.12f, -0.065f)))
            drawPath(poligono(cabeza), L.c(lerp(K.BRONCE, K.NEGRO, 0.5f), a.n).a(0.5f), style = Stroke(0.4f))
            // Las fauces abiertas: lo oscuro de dentro, entre las dos quijadas.
            drawPath(poligono(listOf(h(0.1f, -0.012f), h(0.2f, -0.007f), h(0.272f, -0.006f), h(0.236f, -0.046f), h(0.17f, -0.028f))), lerp(L.c(K.BRONCE_VERDE, a.n), K.NEGRO, 0.72f))
            // El colmillo, que sale de la quijada y sube por fuera, curvo.
            drawPath(curva(listOf(h(0.19f, -0.04f), h(0.214f, -0.022f), h(0.222f, 0.0f), h(0.212f, 0.018f))), L.metal(lerp(K.BRONCE, Color.White, 0.45f), cima, 0.8f), style = Stroke(0.011f * k, cap = StrokeCap.Round))
            // La jeta: un disco al frente, con sus dos ventanas.
            val jeta = (0 until 14).map { i -> val ang = 2f * PI_F * i / 14; h(0.281f + 0.008f * cos(ang), 0.011f + 0.02f * sin(ang)) }
            drawPath(poligono(jeta), L.metal(lerp(K.BRONCE, K.ORO, 0.35f), norma(ha + a.n * 0.5f), 0.8f))
            drawPath(poligono(jeta), L.c(lerp(K.BRONCE, K.NEGRO, 0.5f), a.n).a(0.6f), style = Stroke(0.4f))
            for (y in listOf(0.003f, 0.019f)) drawCircle(L.c(K.NEGRO, a.n).a(0.75f), 0.004f * k, h(0.284f, y))
            // El ojo y la oreja, echada hacia atrás.
            drawCircle(L.metal(lerp(K.BRONCE, K.ORO, 0.4f), cima, 0.8f), 0.0095f * k, h(0.118f, 0.026f))
            drawCircle(K.NEGRO.a(0.85f), 0.0052f * k, h(0.118f, 0.026f))
            val oreja = listOf(h(0.088f, 0.046f), h(0.062f, 0.074f), h(0.012f, 0.092f), h(0.042f, 0.06f), h(0.06f, 0.047f))
            drawPath(curva(oreja + oreja.first()), L.metal(K.BRONCE, norma(a.n + a.lado * 0.3f + hb * 0.5f), 0.7f))
            drawLine(L.c(lerp(K.BRONCE, K.NEGRO, 0.5f), a.n), h(0.07f, 0.055f), h(0.03f, 0.08f), 0.5f)
            nieveEncima(L, h(0.12f, 0.05f), 0.06f * k, 0.015f * k)
        }
    }

    // ---------------------------------------------------------------- La lanza

    private fun lanza(L: LuzObjGalia): Cosa {
        val a = ApoyoGalia(CABANA, V3(0f, 0f, -0.06f), V3(-0.07f, 1f, 0.3f), V3(1f, 0f, -0.1f))
        val k = a.m.k
        val hoja = listOf(1.86f to 0.014f, 1.93f to 0.062f, 2.03f to 0.08f, 2.16f to 0.076f, 2.31f to 0.052f, 2.43f to 0.024f, 2.54f to 0f)
        val izq = hoja.map { (s, w) -> a.q(s, -w) }; val der = hoja.map { (s, w) -> a.q(s, w) }
        val nervio = hoja.map { (s, _) -> a.q(s, 0f, 0.006f) }
        val silueta = listOf(a.q(0f, -0.016f)) + izq + der.reversed() + a.q(0f, 0.016f)
        return Cosa(poligono(silueta), a.q(0f, 0f)) {
            arrimadaTrazo(L, listOf(a.q(0f, 0f), a.q(1.86f, 0f)), 0.06f * k, k, fuerza = 0.8f, largo = 1.6f)
            arrimada(L, izq + der.reversed(), k, fuerza = 0.7f, largo = 1.6f)
            contacto(L, a.q(0f, 0f), 0.05f * k, 0.02f * k, 0.5f)
            // El asta de fresno, con su lado de luz.
            val luz = if (punto(L.principal, a.lado) >= 0f) 1f else -1f
            drawLine(K.NEGRO.a(0.55f), a.q(0.06f, 0f), a.q(1.82f, 0f), maxOf(0.07f * k, 2.4f), StrokeCap.Round)
            drawLine(L.c(lerp(lerp(K.FRESNO, C.MADERA, 0.85f), K.NEGRO, 0.3f), a.normal(0f, 0f)), a.q(0.06f, 0f), a.q(1.82f, 0f), maxOf(0.055f * k, 1.8f), StrokeCap.Round)
            drawLine(L.c(lerp(K.FRESNO, C.MADERA, 0.35f), a.normal(0.7f * luz, 0.2f)).a(0.85f), a.q(0.08f, 0.012f * luz), a.q(1.8f, 0.012f * luz), 0.5f, StrokeCap.Round)
            // El regatón y el cubo de hierro.
            drawLine(L.metal(K.HIERRO, a.normal(0f, 0f)), a.q(0f, 0f), a.q(0.08f, 0f), maxOf(0.028f * k, 1f), StrokeCap.Round)
            drawLine(L.metal(K.HIERRO, a.normal(0.3f * luz, 0.1f)), a.q(1.76f, 0f), a.q(1.89f, 0f), maxOf(0.06f * k, 2f), StrokeCap.Butt)
            // La hoja ancha, con su contorno oscuro: la mitad del lado de la luz, clara; la otra, honda; y el nervio, con su filo.
            drawPath(poligono(izq + der.reversed()), K.NEGRO.a(0.6f), style = Stroke(0.8f))
            val (clara, honda) = if (luz > 0f) der to izq else izq to der
            drawPath(poligono(clara + nervio.reversed()), L.metal(lerp(K.HIERRO_CLARO, Color.White, 0.15f), a.normal(0.6f * luz, 0.15f), 1.4f))
            drawPath(poligono(honda + nervio.reversed()), L.metal(lerp(K.HIERRO, K.NEGRO, 0.2f), a.normal(-0.6f * luz, 0.05f), 0.5f))
            drawPath(curva(nervio), L.c(K.NEGRO, a.n).a(0.5f), style = Stroke(0.7f))
            drawPath(curva(nervio.map { it + Offset(0.35f * luz, 0f) }), L.metal(lerp(K.HIERRO_CLARO, Color.White, 0.4f), a.normal(0.3f * luz, 0.3f), 1.6f), style = Stroke(0.4f))
            nieveEncima(L, a.q(0.05f, 0f), 0.08f * k, 0.03f * k)
        }
    }

    // ---------------------------------------------------------------- Las sombras de lo arrimado

    /** La sombra de lo que se arrima al tronco o a la pared: su silueta, corrida al lado contrario de la luz y multiplicada. */
    private fun DrawScope.arrimada(L: LuzObjGalia, contorno: List<Offset>, k: Float, fuerza: Float = 0.55f, largo: Float = 1f) {
        val e = (k / 84f).coerceAtLeast(0.45f) * largo
        if (L.sol > 0.03f) {
            val d = L.v.sol.dir
            val corre = Offset(-d.x * 7f * e, (2.6f - 1.4f * d.y) * e)
            drawPath(poligono(contorno.map { it + corre }), L.v.r.color.a(fuerza * (L.sol / 0.72f).coerceAtMost(1f)), blendMode = BlendMode.Multiply)
        }
        if (L.lumbre > 0.05f) {
            val corre = Offset(-L.hl.x * 6f * e, 2f * e)
            drawPath(poligono(contorno.map { it + corre }), Color(0xFF2A2430).a(fuerza / 0.55f * 0.5f * L.lumbre), blendMode = BlendMode.Multiply)
        }
    }

    /** La sombra de un palo arrimado ([eje], en el lienzo) de grueso [ancho]. */
    private fun DrawScope.arrimadaTrazo(L: LuzObjGalia, eje: List<Offset>, ancho: Float, k: Float, fuerza: Float = 0.55f, largo: Float = 1f) {
        val e = (k / 84f).coerceAtLeast(0.45f) * largo
        fun trazo(corre: Offset, color: Color) {
            val p = Path().apply { moveTo(eje[0].x + corre.x, eje[0].y + corre.y); for (q in eje.drop(1)) lineTo(q.x + corre.x, q.y + corre.y) }
            drawPath(p, color, style = Stroke(ancho.coerceAtLeast(0.8f), cap = StrokeCap.Round), blendMode = BlendMode.Multiply)
        }
        if (eje.size < 2) return
        if (L.sol > 0.03f) { val d = L.v.sol.dir; trazo(Offset(-d.x * 7f * e, (2.6f - 1.4f * d.y) * e), L.v.r.color.a(fuerza * (L.sol / 0.72f).coerceAtMost(1f))) }
        if (L.lumbre > 0.05f) trazo(Offset(-L.hl.x * 6f * e, 2f * e), Color(0xFF2A2430).a(fuerza / 0.55f * 0.5f * L.lumbre))
    }
}

/**
 * Un apoyo de un grande: el marco del sitio [m], el [pie] (en metros) y hacia dónde va lo que se arrima: [arriba] (su largo,
 * inclinado hacia el tronco o la pared) y su [lado] (a la derecha); [n] es la normal de su cara, hacia quien mira.
 */
internal class ApoyoGalia(val m: MarcoObjGalia, val pie: V3, arriba: V3, casiLado: V3) {
    val arriba: V3 = norma(arriba)
    val lado: V3 = norma(casiLado - this.arriba * punto(casiLado, this.arriba))
    val n: V3 = norma(cruz(this.arriba, lado))

    /** El punto a [s] metros a lo largo, [u] de lado y [g] hacia quien mira. */
    fun p(s: Float, u: Float, g: Float = 0f): V3 = pie + arriba * s + lado * u + n * g
    fun q(s: Float, u: Float, g: Float = 0f): Offset = m.q(p(s, u, g))

    /** La normal de la cara vuelta [u] de lado (−1, a la izquierda; 1, a la derecha) y [s] hacia arriba. */
    fun normal(u: Float, s: Float = 0f): V3 = norma(n + lado * u + arriba * s)
}
