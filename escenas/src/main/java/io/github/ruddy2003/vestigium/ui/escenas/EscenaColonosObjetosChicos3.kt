package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.ChicosColonos.asiento
import io.github.ruddy2003.vestigium.ui.escenas.ChicosColonos2.tablas
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.mas
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.nevado
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.ovalo
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.torno
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.trazo
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.tubo
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.unidad
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** Tres chicos más de Ruth: la cantimplora, la garrafa y la manta. Los llama [ChicosColonos]. */
internal object ChicosColonos3 {
    private val C = ColorColonos
    private val O = ColorObjColonos
    private val ARRIBA = V3(0f, 1f, 0f)

    // ---------------------------------------------------------------- La cantimplora

    /**
     * La cantimplora de aluminio de un ejército que ya no existe: chata, con su funda de fieltro verde comida por las
     * polillas (por los agujeros brilla el aluminio), los broches, la costura, el tapón con su cadenita y la correa caída
     * en el tablón. Sin insignias ni marcas.
     */
    fun DrawScope.cantimplora(v: VistaObjColonos) {
        val m = Marco(V3(0f, 0f, 0f), 8f)
        val r = 0.072f; val ex = m.a; val ez = m.b * 0.42f
        val perfil = listOf(0f to r * 0.78f, 0.006f to r * 0.9f, 0.016f to r * 0.97f, 0.035f to r, 0.115f to r, 0.135f to r * 0.95f, 0.145f to r * 0.9f)
        val sombra = (0 until 8).flatMap { j -> val t = (2.0 * PI * j / 8).toFloat(); listOf(m.en(r * cos(t), 0f, 0.42f * r * sin(t)), m.en(r * cos(t), 0.16f, 0.42f * r * sin(t))) }
        asiento(v, 0f, 0f, r, r * 0.5f, sombra + m.en(0f, 0.2f, 0f))
        correa(v, m, r)
        torno(v, 0f, 0f, listOf(0.143f to r * 0.92f, 0.153f to r * 0.8f, 0.162f to r * 0.58f, 0.169f to r * 0.32f, 0.172f to 0.016f), O.ALUMINIO, tapa = null, ex = ex, ez = ez, n = 30)
        torno(v, 0f, 0f, perfil, O.FIELTRO, tapa = null, ex = ex, ez = ez, n = 30)
        drawPath(ovalo(v, V3(0f, 0.145f, 0f), ex * (r * 0.9f), ez * (r * 0.9f), 24), v.c(lerp(O.FIELTRO, C.NEGRA, 0.4f), 0f, 0.3f, -1f), style = Stroke((0.006f * v.k).coerceAtLeast(0.5f)))
        polillas(v, m, r)
        costura(v, m, r)
        tapon(v, m)
        nevado(v, m.en(0f, 0.155f, 0f), r * 0.5f, r * 0.2f)
    }

    /** Los agujeros de las polillas: por ellos se ve el aluminio, con el borde del fieltro deshilachado. */
    private fun DrawScope.polillas(v: VistaObjColonos, m: Marco, r: Float) {
        val sitios = listOf(-0.03f to 0.1f, 0.026f to 0.118f, 0.008f to 0.058f, -0.046f to 0.042f, 0.05f to 0.078f, 0.032f to 0.026f)
        for ((i, s) in sitios.withIndex()) {
            val (x, y) = s
            val hondo = 0.42f * sqrt((r * r - x * x).coerceAtLeast(0f)) + 0.001f
            val c = m.en(x, y, -hondo)
            val tam = 0.0045f + 0.0025f * ((i * 5) % 3)
            val borde = (0 until 7).map { j -> val t = (2.0 * PI * j / 7).toFloat() + i; c.mas(m.a, tam * cos(t) * (0.75f + 0.25f * sin(j * 2.7f + i))).mas(ARRIBA, tam * sin(t) * (0.8f + 0.2f * cos(j * 1.9f))) }
            drawPath(poligono(borde.map { v.q(it) }), v.c(lerp(O.ALUMINIO, C.LAMINA, 0.3f), m.frente.x + x * 6f, 0.25f, m.frente.z))
            trazo(v, borde + borde[0], v.c(lerp(O.FIELTRO, C.NEGRA, 0.4f), m.frente.x, 0f, m.frente.z), (0.003f * v.k).coerceAtLeast(0.4f))
        }
        drawPath(ovalo(v, m.en(-0.008f, 0.07f, -0.032f), m.a * 0.032f, ARRIBA * 0.04f, 14), v.c(lerp(O.FIELTRO, C.CAL, 0.25f), m.frente.x, 0.2f, m.frente.z).a(0.3f))
    }

    /** La costura del canto y los dos broches. */
    private fun DrawScope.costura(v: VistaObjColonos, m: Marco, r: Float) {
        val hilo = v.c(lerp(O.FIELTRO, C.GACETA, 0.5f), m.a.x, 0f, m.a.z)
        for (i in 0 until 7) { val y = 0.015f + 0.018f * i; trazo(v, listOf(m.en(r * 0.985f, y, -0.012f), m.en(r * 0.98f, y + 0.009f, -0.012f)), hilo, (0.003f * v.k).coerceAtLeast(0.35f)) }
        for (y in listOf(0.125f, 0.05f)) {
            val b = m.en(r * 0.93f, y, -0.022f)
            drawCircle(v.c(O.FILO, m.a.x + 0.4f, 0.4f, m.a.z - 0.6f), (0.0065f * v.k).coerceAtLeast(0.5f), v.q(b))
            drawCircle(v.c(lerp(O.ALUMINIO, C.NEGRA, 0.4f), 0f, 0f, -1f), (0.0025f * v.k).coerceAtLeast(0.3f), v.q(b))
        }
    }

    /** El cuello, el tapón de rosca y la cadenita del tapón al cuello. */
    private fun DrawScope.tapon(v: VistaObjColonos, m: Marco) {
        torno(v, 0f, 0f, listOf(0.17f to 0.0145f, 0.184f to 0.0145f), O.ALUMINIO, n = 14)
        torno(v, 0f, 0f, listOf(0.182f to 0.019f, 0.2f to 0.019f, 0.203f to 0.016f), lerp(O.ALUMINIO, C.NEGRA, 0.28f), lerp(O.ALUMINIO, C.CAL, 0.1f), n = 16)
        for (i in 0 until 4) trazo(v, listOf(m.en(-0.016f + 0.0105f * i, 0.184f, -0.012f), m.en(-0.016f + 0.0105f * i, 0.198f, -0.012f)), v.c(lerp(O.ALUMINIO, C.NEGRA, 0.5f), m.frente.x, 0f, m.frente.z), (0.0022f * v.k).coerceAtLeast(0.3f))
        val cadena = (0..7).map { j -> val s = j / 7f; m.en(0.019f + 0.03f * s, 0.192f - 0.045f * s - 0.018f * sin(s * PI.toFloat()), -0.008f) }
        for (p in cadena) drawCircle(v.c(O.FILO, 0.3f, 0.5f, -0.6f), (0.0034f * v.k).coerceAtLeast(0.4f), v.q(p), style = Stroke((0.0018f * v.k).coerceAtLeast(0.3f)))
    }

    /** La correa de cincha: sale del ojal izquierdo de la funda y cae en el tablón, con su hebilla en la punta. */
    private fun DrawScope.correa(v: VistaObjColonos, m: Marco, r: Float) {
        val cincha = lerp(O.FIELTRO, C.TABLA_OSC, 0.45f)
        val pts = listOf(m.en(-r * 0.86f, 0.14f, 0.0f), m.en(-r * 1.22f, 0.1f, 0.0f), m.en(-r * 1.38f, 0.02f, -0.02f), m.en(-r * 1.3f, 0.004f, -0.07f), m.en(-0.04f, 0.004f, -0.1f), m.en(0.01f, 0.004f, -0.085f))
        cinta(v, pts, 0.016f, lerp(cincha, C.GACETA, 0.25f))
        val fin = pts.last(); val dir = unidad(fin - pts[pts.size - 2])
        drawPath(poligono(listOf(fin, fin.mas(dir, 0.02f), fin.mas(dir, 0.02f).mas(m.b, 0.016f), fin.mas(m.b, 0.016f)).map { v.q(it.mas(m.b, -0.008f)) }), v.c(O.FILO, 0f, 1f, -0.3f), style = Stroke((0.003f * v.k).coerceAtLeast(0.4f)))
    }

    /** Una cinta plana de [ancho] metros por los [puntos] (la correa): de cara a quien mira, con su canto oscuro. */
    private fun DrawScope.cinta(v: VistaObjColonos, puntos: List<V3>, ancho: Float, color: Color) {
        val q = puntos.map { v.q(it) }
        val w = ancho * v.k / 2f
        val izq = ArrayList<androidx.compose.ui.geometry.Offset>(); val der = ArrayList<androidx.compose.ui.geometry.Offset>()
        for (i in q.indices) {
            val a = q[(i - 1).coerceAtLeast(0)]; val b = q[(i + 1).coerceAtMost(q.size - 1)]
            val d = b - a; val l = d.getDistance().coerceAtLeast(1e-3f); val p = androidx.compose.ui.geometry.Offset(-d.y / l * w, d.x / l * w)
            izq += q[i] + p; der += q[i] - p
        }
        val forma = poligono(izq + der.reversed())
        drawPath(forma, v.c(color, 0.3f, 0.8f, -0.5f))
        drawPath(forma, v.c(lerp(color, C.NEGRA, 0.5f), 0f, 0f, -1f), style = Stroke((0.0025f * v.k).coerceAtLeast(0.35f)))
    }

    // ---------------------------------------------------------------- La garrafa

    /** El ángulo de la sección de la garrafa que mira a quien mira (el contrario de su fondo). */
    private val CARA = (1.5 * PI).toFloat()

    /**
     * La garrafa: plástico de antes, lechoso y amarillento, con su agua (que se ve por el plástico), el asa, el tapón y la
     * marca de la casa pintada: una raya inclinada con su chorreón y dos puntos que la siguen; no es una letra ni un signo
     * conocido, ni una cara **[Diseño propio]**.
     */
    fun DrawScope.garrafa(v: VistaObjColonos) {
        val m = Marco(V3(0f, 0f, 0f), -10f)
        val r = 0.1f; val agua = 0.19f
        val ex = m.a; val ez = m.b * 0.82f
        val plastico = lerp(O.PLASTICO, C.ESPIGA, 0.12f)
        val sombra = (0 until 10).flatMap { j -> val t = (2.0 * PI * j / 10).toFloat(); listOf(m.en(r * cos(t), 0f, 0.82f * r * sin(t)), m.en(r * cos(t), 0.3f, 0.82f * r * sin(t))) }
        asiento(v, 0f, 0f, r, r * 0.82f, sombra + m.en(0f, 0.37f, 0f))
        torno(v, 0f, 0f, listOf(0f to r * 0.9f, 0.012f to r, agua to r), lerp(plastico, O.AGUA_DENTRO, 0.55f), tapa = null, ex = ex, ez = ez, n = 22)
        torno(v, 0f, 0f, listOf(agua to r, 0.27f to r, 0.31f to r * 0.74f, 0.335f to 0.032f, 0.345f to 0.027f), plastico, tapa = null, ex = ex, ez = ez, n = 22)
        fun borde(t: Float, y: Float, k: Float = 1.004f) = V3(r * k * (ex.x * cos(t) + ez.x * sin(t)), y, r * k * (ex.z * cos(t) + ez.z * sin(t)))
        trazo(v, (0..10).map { j -> borde(CARA - 1.45f + 2.9f * j / 10f, agua) }, v.c(lerp(O.AGUA_DENTRO, C.NEGRA, 0.2f), 0f, 1f, -0.4f).a(0.7f), (0.006f * v.k).coerceAtLeast(0.6f))
        trazo(v, (0..10).map { j -> borde(CARA - 1.45f + 2.9f * j / 10f, agua + 0.006f) }, v.c(lerp(O.AGUA_DENTRO, C.CAL, 0.5f), 0f, 1f, -0.4f).a(0.7f), (0.004f * v.k).coerceAtLeast(0.4f))
        tubo(v, listOf(m.en(r * 0.5f, 0.318f, 0.004f), m.en(r * 1.0f, 0.336f, 0f), m.en(r * 1.32f, 0.282f, 0f), m.en(r * 1.04f, 0.215f, 0f)), 0.0095f, plastico)
        torno(v, 0f, 0f, listOf(0.342f to 0.028f, 0.368f to 0.028f, 0.372f to 0.025f), lerp(C.AZUL, C.CAL, 0.22f), lerp(C.AZUL, C.CAL, 0.32f), n = 12)
        for (i in 0 until 4) trazo(v, listOf(m.en(-0.018f + 0.012f * i, 0.345f, -0.026f), m.en(-0.018f + 0.012f * i, 0.366f, -0.026f)), v.c(lerp(C.AZUL, C.NEGRA, 0.3f), m.frente.x, 0f, m.frente.z), (0.0022f * v.k).coerceAtLeast(0.3f))
        marcaDeLaCasa(v, m, r)
        trazo(v, listOf(borde(CARA + 0.6f, 0.03f), borde(CARA + 0.6f, 0.26f)), Color.White.a(0.45f * (1f - 0.55f * v.noche)), 0.012f * v.k)
        nevado(v, m.en(0f, 0.3f, 0f), r * 0.5f, r * 0.4f)
    }

    /** La marca de la casa, pintada de prisa con un palito: la raya, su chorreón y los dos puntos que la siguen en línea. */
    private fun DrawScope.marcaDeLaCasa(v: VistaObjColonos, m: Marco, r: Float) {
        fun sobre(x: Float, y: Float) = m.en(x, y, -0.82f * sqrt((r * r - x * x).coerceAtLeast(0f)) - 0.002f)
        val pintura = v.c(lerp(C.NEGRA, C.LADRILLO, 0.35f), m.frente.x, 0.1f, m.frente.z)
        trazo(v, listOf(sobre(-0.05f, 0.09f), sobre(-0.02f, 0.115f), sobre(0.012f, 0.142f)), pintura, (0.013f * v.k).coerceAtLeast(1f))
        trazo(v, listOf(sobre(-0.047f, 0.088f), sobre(-0.046f, 0.068f), sobre(-0.045f, 0.06f)), pintura, (0.0045f * v.k).coerceAtLeast(0.5f))
        for ((x, y, k) in listOf(Triple(0.034f, 0.161f, 0.008f), Triple(0.052f, 0.177f, 0.0062f))) drawCircle(pintura, (k * v.k).coerceAtLeast(0.6f), v.q(sobre(x, y)))
    }

    // ---------------------------------------------------------------- La manta

    /** Los colores de los abrigos viejos de los que se teje la manta (de medio tono, gastados). */
    private val ABRIGOS = listOf(lerp(C.AZUL, C.NEGRA, 0.25f), C.LADRILLO, lerp(C.MAIZ, C.TABLA_OSC, 0.35f), lerp(C.ESPIGA, C.OXIDO, 0.35f), lerp(C.TABLA, C.CAL, 0.15f), lerp(C.OXIDO, C.LADRILLO, 0.5f), lerp(C.LAMINA, C.AZUL, 0.3f), lerp(C.TABLA_OSC, C.NEGRA, 0.1f))

    /**
     * La manta tejida con los abrigos viejos, de todos los colores, doblada sobre el tablón con una punta colgando por su
     * canto y sus flecos (sacada de su caja para el otoño). En el encierro, sin escalón, va sobre su caja de tablas. Doblada,
     * nunca con forma de cuerpo **[Diseño propio]**.
     */
    fun DrawScope.manta(v: VistaObjColonos) {
        val (base, x1) = tablas(v)
        val x0 = -0.13f; val z0 = -0.15f; val z1 = 0.14f; val alto = base + 0.06f
        val bulto = listOf(V3(x0, 0f, z0), V3(x1, 0f, z0), V3(x1, 0f, z1), V3(x0, 0f, z1)).flatMap { listOf(it.mas(ARRIBA, base), it.mas(ARRIBA, alto)) }
        if (base == 0f) asiento(v, (x0 + x1) / 2f, (z0 + z1) / 2f, (x1 - x0) / 2f, (z1 - z0) / 2f, bulto)
        val caida = base - 0.16f
        tejido(v, { u, w -> V3(x1 + 0.016f + 0.006f * w, alto - 0.02f - (alto - 0.02f - caida + 0.025f * u) * w, z0 + 0.03f + (z1 - 0.06f - z0) * u) }, V3(1f, 0f, 0f), 7, 3, 0.1f)
        flecos(v, x1 + 0.024f, caida, z0 + 0.03f, z1 - 0.03f)
        tejido(v, { u, w -> V3(x0 + (x1 - x0 - 0.02f) * u, alto, z1 - (z1 - z0) * w) }, V3(0f, 1f, 0f), 9, 7, 0.13f)
        for (i in 0 until 6) { val za = z0 + 0.004f + (z1 - z0 - 0.008f) * i / 6f; val zb = z0 + 0.004f + (z1 - z0 - 0.008f) * (i + 1) / 6f; tubo(v, listOf(V3(x1 - 0.004f, alto - 0.018f, za), V3(x1 - 0.004f, alto - 0.018f, zb)), 0.019f, ABRIGOS[(i * 3 + 2) % ABRIGOS.size], cap = androidx.compose.ui.graphics.StrokeCap.Butt) }
        doblez(v, x0, x1, z0, base, alto)
        nevado(v, V3((x0 + x1) / 2f, alto + 0.002f, (z0 + z1) / 2f), (x1 - x0) * 0.4f, (z1 - z0) * 0.4f)
    }

    /**
     * Un trozo de tejido en la superficie [en] (u a lo ancho, w a lo largo, de 0 a 1), con la normal [n]: [filas] hileras de
     * tramos de colores (cada uno de otro abrigo) con sus puntos de tejido, y la costura entre hileras.
     */
    private fun DrawScope.tejido(v: VistaObjColonos, en: (Float, Float) -> V3, n: V3, filas: Int, semilla: Int, largo: Float) {
        val punto = v.c(lerp(C.NEGRA, C.TABLA_OSC, 0.3f), n.x, n.y, n.z).a(0.28f)
        val ancho = (0.0028f * v.k).coerceAtLeast(0.35f)
        for (i in 0 until filas) {
            val w0 = i / filas.toFloat(); val w1 = (i + 1) / filas.toFloat()
            var u = 0f; var j = 0
            while (u < 1f) {
                val h = (semilla * 17 + i * 31 + j * 7) % 13
                val u1 = (u + largo * (0.6f + 0.15f * (h % 5))).coerceAtMost(1f).let { if (it > 0.93f) 1f else it }
                drawPath(poligono(listOf(en(u, w0), en(u1, w0), en(u1, w1), en(u, w1)).map { v.q(it) }), v.c(ABRIGOS[(h + i) % ABRIGOS.size], n.x, n.y, n.z))
                u = u1; j++
            }
            for (k in 0 until 14) { val uu = (k + 0.5f * (i % 2)) / 14f; trazo(v, listOf(en(uu, w0 + 0.15f / filas), en(uu + 0.025f, w1 - 0.15f / filas)), punto, ancho) }
        }
    }

    /**
     * El canto doblado de la manta, de frente: las capas con sus vueltas redondas, cada una tejida de tramos de otros
     * abrigos (de un solo color parecían lomos de libros).
     */
    private fun DrawScope.doblez(v: VistaObjColonos, x0: Float, x1: Float, z0: Float, base: Float, alto: Float) {
        val capas = 3; val grueso = (alto - base) / capas
        for (i in 0 until capas) {
            val y0 = base + grueso * i; val y1 = y0 + grueso
            val color = ABRIGOS[(i * 3 + 1) % ABRIGOS.size]
            val ym = (y0 + y1) / 2f
            drawPath(poligono(listOf(V3(x0, y0, z0 - 0.004f), V3(x1, y0, z0 - 0.004f), V3(x1 + 0.014f, ym, z0 - 0.008f), V3(x1, y1, z0 - 0.004f), V3(x0, y1, z0 - 0.004f), V3(x0 - 0.014f, ym, z0 - 0.008f)).map { v.q(it) }), v.c(color, 0f, 0.15f, -1f))
            var x = x0 + 0.01f; var j = 0
            while (x < x1 - 0.012f) {
                val x2 = minOf(x1 - 0.004f, x + 0.03f + 0.018f * ((i * 5 + j * 3) % 4))
                drawPath(poligono(listOf(V3(x, y0 + 0.002f, z0 - 0.005f), V3(x2, y0 + 0.002f, z0 - 0.005f), V3(x2, y1 - 0.002f, z0 - 0.005f), V3(x, y1 - 0.002f, z0 - 0.005f)).map { v.q(it) }), v.c(ABRIGOS[(i * 3 + j * 5 + 2) % ABRIGOS.size], 0f, 0.15f, -1f))
                x = x2 + 0.004f; j++
            }
            trazo(v, listOf(V3(x0, ym, z0 - 0.01f), V3(x1, ym, z0 - 0.01f)), v.c(lerp(color, C.CAL, 0.25f), 0f, 0.5f, -1f).a(0.5f), (0.003f * v.k).coerceAtLeast(0.35f))
            trazo(v, listOf(V3(x0, y1, z0 - 0.006f), V3(x1, y1, z0 - 0.006f)), v.c(lerp(C.NEGRA, C.TABLA_OSC, 0.3f), 0f, 0f, -1f).a(0.55f), (0.004f * v.k).coerceAtLeast(0.45f))
        }
    }

    /** Los flecos de la punta que cuelga: hilos de colores. */
    private fun DrawScope.flecos(v: VistaObjColonos, x: Float, y: Float, z0: Float, z1: Float) {
        for (i in 0 until 14) {
            val z = z0 + (z1 - z0) * i / 13f; val yy = y + 0.025f * (i / 13f)
            trazo(v, listOf(V3(x, yy, z), V3(x + 0.004f, yy - 0.03f - 0.01f * (i % 3), z + 0.004f)), v.c(ABRIGOS[(i * 5) % ABRIGOS.size], 1f, 0f, 0f), (0.0045f * v.k).coerceAtLeast(0.5f))
        }
    }
}
