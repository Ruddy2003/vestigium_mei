package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.ACERA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.ACERA_DER
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.ACERA_IZQ
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.ACERA_TALLER
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.B
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.C
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.CALLE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.CHAFLAN
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.ESCAPARATE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.H
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.IZQ
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.LARGO
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_ARRIBA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_DER
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_FRENTE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_TALLER
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.VALLA_BORDILLO
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.VALLA_X0
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.VALLA_Z
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.derecha
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.izquierda
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.recortado
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.capaSombra
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.luna
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombra
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.cos
import kotlin.math.sin

/**
 * El suelo de la esquina: el empedrado de la plaza y de la calle, **en abanicos** cerca (arcos que se solapan, donde el
 * brillo manda sobre el dibujo) y liso lejos; la acera del taller, que dobla el chaflán con su **bordillo curvo** y su
 * arroyo; la de la valla, que dobla la esquina del solar y sigue calle abajo con los árboles; y **el charco de la esquina**,
 * en el arroyo, que copia el cielo, la valla, el farol y, de noche, la luna (hasta el 19 jul 2029). Encima, la capa de las
 * sombras que tumba la hora.
 */
internal object CalleNouveau {
    private val C_ = ColorNouveau
    private val E = ESCAPARATE
    private val Q = CHAFLAN

    // ---------------------------------------------------------------- La planta del suelo

    /** Una curva de Bézier de segundo grado muestreada a mano (de [a] a [b] con control [c]), en la planta. */
    private fun bezier(a: Offset, c: Offset, b: Offset, n: Int = 8): List<Offset> = List(n + 1) { i ->
        val t = i / n.toFloat(); val u = 1f - t
        Offset(u * u * a.x + 2f * u * t * c.x + t * t * b.x, u * u * a.y + 2f * u * t * c.y + t * t * b.y)
    }

    private fun mas(a: Offset, u: Offset, k: Float) = Offset(a.x + u.x * k, a.y + u.y * k)
    private val UE = E.u
    private val UQ = Q.u
    private val NE = Offset(E.n.x, E.n.z)
    private val NQ = Offset(Q.n.x, Q.n.z)

    /** El bordillo de la acera del taller, de lejos (calle abajo) a cerca (el chaflán), en la planta. */
    val BORDILLO_TALLER: List<Offset> = run {
        val w = ACERA_TALLER
        // La esquina del chaflán: donde se cruzan las dos líneas del bordillo, redondeada.
        val k = Offset(B.x + w * (NE.x + NQ.x) / 1.7071f, B.y + w * (NE.y + NQ.y) / 1.7071f)
        val finE = mas(mas(C, NE, w), UE, 0.6f)
        val calle = List(12) { i -> val z = 13.2f + i * 9f; Offset(izquierda(z) + ACERA_IZQ / CALLE.y, z) }.reversed()
        calle + bezier(Offset(-3.8f, 13.2f), Offset(-0.6f, 11.6f), finE) + bezier(mas(k, UE, 1.4f), k, mas(k, UQ, -1.4f)).let { listOf(finE) + it } + listOf(mas(k, UQ, -5f))
    }

    /** La línea de las casas del lado del taller: el chaflán, la fachada del escaparate, la cara escondida y la fila de la calle. */
    val CASAS_TALLER: List<Offset> = listOf(Q.en(-3f, 0f).let { Offset(it.x, it.z) }, Offset(Q.o.x, Q.o.y), B, C, IZQ) + List(12) { i -> val z = 13.2f + i * 9f; Offset(izquierda(z), z) }

    /** El bordillo de la acera de la valla y de la de los árboles, de lejos a cerca, en la planta. */
    val BORDILLO_VALLA: List<Offset> = run {
        val esquina = Offset(derecha(VALLA_BORDILLO) - ACERA_DER / CALLE.y, VALLA_BORDILLO)
        val calle = List(12) { i -> val z = 112f - i * 9f; Offset(derecha(z) - ACERA_DER / CALLE.y, z) }
        calle + bezier(mas(esquina, CALLE, 1.3f), esquina, Offset(esquina.x + 1.3f, VALLA_BORDILLO)) + listOf(Offset(14f, VALLA_BORDILLO))
    }
    val CASAS_VALLA: List<Offset> = listOf(Offset(14f, VALLA_Z), Offset(VALLA_X0, VALLA_Z)) + List(12) { i -> val z = 12f + i * 9f; Offset(derecha(z), z) }

    fun planta(puntos: List<Offset>, y: Float): Path = poligono(recortado(puntos.map { V3(it.x, y, it.y) }).map { p(it) })

    /** Todo el suelo que se ve (la plaza y la calle hasta su final), para recortar las sombras. */
    val SUELO: Path = planta(listOf(Offset(-60f, 1.2f), Offset(60f, 1.2f), Offset(60f, VALLA_Z), Offset(VALLA_X0, VALLA_Z), Offset(derecha(112f), 112f), Offset(izquierda(112f), 112f), IZQ, C, B, Offset(-60f, 3f)), 0f)

    // ---------------------------------------------------------------- El suelo

    fun DrawScope.suelo(v: MiradaNouveau) {
        val l = v.l; val w = v.mojado
        // El empedrado: claro y frío al fondo de la calle, lo más claro en la boca de la calle, hondo y cálido delante; mojado,
        // negro y con el cielo encima.
        val seco = v.cara(C_.ADOQUIN, N_ARRIBA, 0f)
        val lejano = v.cara(C_.ADOQUIN, N_ARRIBA, 0.6f)
        val claro = lerp(seco, l.tono(C_.LOSA), 0.3f)
        val delante = lerp(seco, l.tono(lerp(C_.PIZARRA, C_.ADOQUIN, 0.45f)), 0.45f)
        fun moja(c: Color, cielo: Color, k: Float) = lerp(lerp(c, l.tono(C_.MOJADO), 0.7f * w), cielo, 0.3f * w * k)
        drawRect(Brush.verticalGradient(0f to moja(lejano, l.bajo, 1f), 0.12f to moja(lerp(lejano, claro, 0.6f), l.bajo, 0.8f), 0.32f to moja(claro, l.medio, 0.5f),
            0.6f to moja(lerp(seco, delante, 0.5f), l.medio, 0.3f), 1f to moja(delante, l.alto, 0.1f), startY = H, endY = ALTO), Offset(0f, H - 0.5f), Size(ANCHO, ALTO - H + 0.5f))
        // Manchas grandes de desgaste y de humedad, sin borde.
        val az = Azar(Semilla.de("nouveau", "desgaste"))
        repeat(6) {
            val q = p(az.entre(-2f, 4f), 0f, az.entre(4f, 10f)); val kk = CamaraNouveau.k(6f)
            val c = if (az.real() < 0.5f) lerp(seco, C_.NOCHE, 0.25f) else lerp(seco, l.tono(C_.LOSA), 0.5f)
            mancha(q, az.entre(1.5f, 3f) * kk, az.entre(0.3f, 0.6f) * kk, c, 0.3f)
        }
        abanicos(v)
        aceras(v)
        reflejos(v)
        if (v.nieve > 0.5f) with(LucesNouveau) { nieveEnElSuelo(v) }
        if (v.metro == EscenaNouveau.Metro.NADA || v.metro == EscenaNouveau.Metro.OBRAS_LEJOS) charco(v)
    }

    /**
     * Los adoquines de cerca, **en abanicos**, callados: filas de arcos que se solapan, ninguna igual a otra (cada fila con
     * su paso, su ancho de abanico y sus piedras de largo distinto), que solo se ven en la franja más cercana y se pierden
     * hacia el cruce. Las juntas, apenas un tono más oscuras; el lomo de las piedras, un tono más claro **solo donde da el
     * sol** (a contraluz, dorado; en la sombra, nada); unas pocas piedras hundidas. Con lluvia el dibujo se va y mandan los
     * reflejos ([reflejos]).
     */
    private fun DrawScope.abanicos(v: MiradaNouveau) {
        val base = v.cara(C_.ADOQUIN, N_ARRIBA)
        val junta = lerp(base, C_.NOCHE, 0.3f)
        val cielo = lerp(lerp(v.l.bajo, Color.White, 0.25f), C_.LUNA, 0.4f * v.luna)
        val claro = lerp(base, cielo, 0.45f)
        val lomo = if (v.contraluz > 0.05f) lerp(claro, v.dorado(lerp(v.l.solColor, Color.White, 0.4f)), 0.8f * v.contraluz) else claro
        val dibujo = 1f - 0.75f * v.mojado
        val brillo = (0.16f + 0.12f * v.contraluz) * dibujo * (0.3f + 0.7f * v.sol.fuerza)
        val az = Azar(Semilla.de("nouveau", "adoquin"))
        val lomos = ArrayList<Pair<Path, Stroke>>(); val fuerzas = ArrayList<Float>()
        var z = 1.7f
        while (z < 7.2f) {
            val k = CamaraNouveau.k(z)
            val f0 = ((6.6f - z) / 4.4f).coerceIn(0f, 1f); val fuerza = f0 * f0 * (3f - 2f * f0)
            if (fuerza <= 0.02f) break
            val ancho = 1.5f * az.entre(0.86f, 1.16f)
            val arcos = if (z < 3.6f) 4 + az.entero(3) else 3 + az.entero(2)
            val juntas = Path(); val filo = Path()
            val medio = z * 0.76f + 1.5f
            var x = -medio - az.entre(0f, ancho)
            while (x < medio) {
                val r = ancho / 2f / sin(1.0f) * az.entre(0.92f, 1.08f); val zf = z + az.entre(-0.07f, 0.07f)
                for (j in 0 until arcos) {
                    val rr = r * (1f - 0.62f * j / arcos)
                    for (i in 0..10) {
                        val a = -1.0f + 2.0f * i / 10f
                        val q = p(x + rr * sin(a), 0f, zf - r * 0.5f + rr * cos(a))
                        val t = p(x + (rr - 0.045f) * sin(a), 0f, zf - r * 0.5f + (rr - 0.045f) * cos(a))
                        if (i == 0) { juntas.moveTo(q.x, q.y); filo.moveTo(t.x, t.y) } else { juntas.lineTo(q.x, q.y); filo.lineTo(t.x, t.y) }
                    }
                }
                x += ancho * az.entre(0.93f, 1.07f)
            }
            drawPath(juntas, junta.nv(0.16f * fuerza * dibujo), style = Stroke((0.02f * k).coerceIn(0.4f, 1.2f)))
            // Las piedras, de largo distinto: el trazo del lomo a trozos desiguales.
            val piedra = 0.11f * k
            val trozos = FloatArray(6) { i -> piedra * (if (i % 2 == 0) az.entre(0.28f, 0.7f) else az.entre(0.25f, 0.6f)) }
            lomos += filo to Stroke((0.035f * k).coerceIn(0.5f, 2.4f), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(trozos, az.entre(0f, piedra)))
            fuerzas += fuerza
            z += (0.6f + 0.02f * z) * az.entre(0.84f, 1.2f)
        }
        // Unas pocas piedras hundidas: un hueco más oscuro con el filo de enfrente un poco más claro.
        repeat(9) {
            val zz = az.entre(1.9f, 4.6f); val k = CamaraNouveau.k(zz); val q = p(az.entre(-2.5f, 2.8f), 0f, zz)
            val f0 = ((6.6f - zz) / 4.4f).coerceIn(0f, 1f)
            mancha(q, 0.16f * k, 0.06f * k, lerp(base, C_.NOCHE, 0.4f), 0.22f * f0 * dibujo)
            drawLine(claro.nv(0.18f * f0 * dibujo), Offset(q.x - 0.1f * k, q.y + 0.035f * k), Offset(q.x + 0.1f * k, q.y + 0.035f * k), (0.02f * k).coerceAtLeast(0.5f), StrokeCap.Round)
        }
        if (brillo <= 0.01f) return
        alSol(v) { for ((i, l) in lomos.withIndex()) drawPath(l.first, lomo.nv(brillo * fuerzas[i]), style = l.second) }
    }

    /**
     * El suelo mojado: **reflejos largos y verticales** de lo que hay encima (los carteles en sus colores, el vidrio del
     * escaparate, el farol, los troncos), rotos por el adoquín y que se apagan hacia quien mira. Las luces encendidas ponen
     * los suyos con las luces de la noche.
     */
    private fun DrawScope.reflejos(v: MiradaNouveau) {
        val w = v.mojado; if (w <= 0.1f) return
        val az = Azar(Semilla.de("nouveau", "reflejos del suelo"))
        val oscuro = lerp(v.l.tono(C_.MOJADO), C_.NOCHE, 0.4f)
        // El final de la calle, claro, se copia en el empedrado: una franja de cielo que baja por el medio hacia quien mira.
        val cielo = lerp(v.l.bajo, Color.White, 0.2f)
        var y = H + 2f
        while (y < ALTO) {
            val k = (y - H) / (ALTO - H)
            val ancho = (8f + 64f * k) * az.entre(0.6f, 1.1f); val x = 161f + 26f * k + (az.real() - 0.5f) * ancho * 0.4f
            if (az.real() > 0.25f * k) drawLine(cielo.nv(0.4f * w * v.dia * (1f - 0.85f * k) * az.entre(0.5f, 1f)), Offset(x - ancho / 2f, y), Offset(x + ancho / 2f, y), 1.2f + 1.6f * k, StrokeCap.Round)
            y += 1.2f + 3f * k
        }
        with(VallaNouveau) { reflejoDeCarteles(v, w * v.dia) }
        // El vidrio del escaparate, que de día copia el cielo: claro en la acera del taller.
        val vidrio = lerp(v.l.medio, Color.White, 0.15f)
        var s = 0.5f
        while (s < LARGO - 0.3f) {
            val pie = espejo(E.en(s, 0.65f, 0.05f), ACERA)
            estela(pie, 0.45f * CamaraNouveau.k(E.z(s)), (0.8f * (espejo(E.en(s, 3.0f, 0.05f), ACERA).y - pie.y)).coerceAtMost(60f), vidrio, 0.3f * w * v.dia, az)
            s += 0.75f
        }
        // El farol de la valla y los troncos de los árboles: rayas oscuras.
        val f = VallaNouveau.FAROL
        estela(p(f.x, ACERA, f.y), 0.12f * CamaraNouveau.k(f.y), espejo(V3(f.x, VallaNouveau.FAROL_ALTO, f.y), ACERA).y - p(f.x, ACERA, f.y).y, oscuro, 0.5f * w, az)
        for (a in FondoNouveau.ARBOLES) estela(p(a.x, ACERA, a.y), 0.3f * CamaraNouveau.k(a.y), espejo(V3(a.x, 3.4f, a.y), ACERA).y - p(a.x, ACERA, a.y).y, oscuro, 0.4f * w, az)
    }

    /** Dónde se ve, en el suelo mojado a la altura [suelo], el reflejo del punto [q]. */
    fun espejo(q: V3, suelo: Float = 0f): Offset = p(q.x, 2f * suelo - q.y, q.z)

    /**
     * Un reflejo largo en el suelo mojado, de lo que no da luz (un cartel, un vidrio, un tronco): desde [pie] hacia abajo,
     * de [ancho] y [largo], hecho de trazos cortos y horizontales (el adoquín lo rompe en ondas), cada vez más sueltos y
     * más tenues.
     */
    fun DrawScope.estela(pie: Offset, ancho: Float, largo: Float, col: Color, fuerza: Float, az: Azar) {
        if (fuerza <= 0.02f || largo <= 2f) return
        var y = pie.y + 0.5f
        while (y < pie.y + largo) {
            val k = (y - pie.y) / largo
            val w = ancho * az.entre(0.55f, 1.05f) * (1f + 0.3f * k); val corre = (az.real() - 0.5f) * ancho * (0.2f + 0.5f * k)
            if (az.real() > 0.3f * k) drawLine(col.nv(fuerza * (1f - k) * az.entre(0.55f, 1f)), Offset(pie.x - w / 2f + corre, y), Offset(pie.x + w / 2f + corre, y), 1.1f + 0.6f * k, StrokeCap.Round)
            y += 1.3f + 2.2f * k
        }
    }

    /** Las aceras de losas, con su bordillo de granito (la cara que mira a la calzada y el filo de arriba) y su arroyo. */
    private fun DrawScope.aceras(v: MiradaNouveau) {
        val losa = v.cara(C_.LOSA, N_ARRIBA)
        // La del taller: en la sombra de la casa casi todo el día; gris claro, un punto más hondo delante.
        val taller = planta(CASAS_TALLER + BORDILLO_TALLER, ACERA)
        val tibia = lerp(losa, v.l.tono(C_.PIZARRA), 0.1f)
        drawPath(taller, Brush.verticalGradient(0f to v.cara(C_.LOSA, N_ARRIBA, 0.5f), 0.25f to tibia, 1f to lerp(tibia, v.l.tono(C_.PIZARRA), 0.22f), startY = H, endY = ALTO))
        // Al pie de la casa, la losa más oscura (la casa le quita cielo).
        drawPath(CamaraNouveau.trazo(Q.en(-1f, ACERA, 0f), E.en(LARGO, ACERA, 0f), E.en(LARGO, ACERA, 0.9f), E.en(0f, ACERA, 0.9f), Q.en(-1f, ACERA, 0.9f)), lerp(tibia, C_.NOCHE, 0.35f).nv(0.4f))
        // Las juntas de las losas: unas pocas, de través a la fachada del escaparate.
        clipPath(taller) {
            val junta = lerp(losa, C_.NOCHE, 0.3f).nv(0.35f)
            var s = -1.2f
            while (s < LARGO + 1f) { drawLine(junta, E.p(s, ACERA, 0f), E.p(s, ACERA, ACERA_TALLER + 0.4f), 0.7f); s += 0.95f }
            drawLine(junta, E.p(-1.2f, ACERA, 1.3f), E.p(LARGO + 0.5f, ACERA, 1.3f), 0.7f)
        }
        // La de la valla y la de los árboles.
        val valla = planta(CASAS_VALLA + BORDILLO_VALLA, ACERA)
        drawPath(valla, Brush.verticalGradient(0f to v.cara(C_.LOSA, N_ARRIBA, 0.4f), 1f to v.cara(C_.LOSA, N_ARRIBA, 0.06f), startY = H, endY = 200f))
        bordillo(v, BORDILLO_TALLER, true)
        bordillo(v, BORDILLO_VALLA, false)
    }

    /**
     * Un bordillo: la cara de granito que mira a la calzada (de 0 a [ACERA]), el filo claro de arriba y, al pie, el arroyo
     * (más oscuro; con agua si ha llovido). [taller]: hacia qué lado queda la calzada.
     */
    private fun DrawScope.bordillo(v: MiradaNouveau, linea: List<Offset>, taller: Boolean) {
        val pts = linea.filter { it.y > 1.3f }
        if (pts.size < 2) return
        val granito = lerp(C_.PIEDRA, C_.ADOQUIN, 0.3f)
        val arroyo = lerp(lerp(v.cara(C_.ADOQUIN, N_ARRIBA), C_.NOCHE, 0.3f), v.l.tono(C_.MOJADO), 0.35f + 0.45f * v.mojado)
        // La normal hacia la calzada en cada punto (la media de sus dos tramos), para que la tira no se rompa en las curvas.
        fun normal(i: Int): Offset {
            val a = pts[maxOf(i - 1, 0)]; val b = pts[minOf(i + 1, pts.size - 1)]
            val dx = b.x - a.x; val dz = b.y - a.y; val lg = kotlin.math.hypot(dx, dz).coerceAtLeast(1e-3f)
            return if (taller) Offset(dz / lg, -dx / lg) else Offset(-dz / lg, dx / lg)
        }
        // El arroyo, de una pieza; luego la cara del bordillo, de una pieza, con la luz de su tramo de cerca; y el filo de arriba.
        val g = 0.28f
        val pie = pts.map { V3(it.x, 0f, it.y) }
        val fuera = pts.indices.map { i -> val n = normal(i); V3(pts[i].x + n.x * g, 0f, pts[i].y + n.y * g) }
        val arroyoPts = recortado(pie + fuera.reversed())
        if (arroyoPts.size >= 3) drawPath(poligono(arroyoPts.map { p(it) }), arroyo.nv(0.6f))
        val nc = normal(pts.size - 1)
        drawPath(poligono(pie.map { p(it) } + pts.reversed().map { p(it.x, ACERA, it.y) }), v.cara(granito, V3(nc.x, 0f, nc.y), CamaraNouveau.lejos(pts.last().y)))
        val filo = v.cara(lerp(granito, Color.White, 0.25f), N_ARRIBA).nv(0.85f)
        for (i in 0 until pts.size - 1) {
            val a = pts[i]; val b = pts[i + 1]
            drawLine(filo, p(a.x, ACERA, a.y), p(b.x, ACERA, b.y), (0.04f * CamaraNouveau.k(b.y)).coerceIn(0.6f, 1.6f), StrokeCap.Round)
        }
    }

    // ---------------------------------------------------------------- El charco

    /** El charco, en la planta: en el arroyo de la esquina de la acera de la valla, con un lóbulo hacia quien mira. */
    private val CHARCO = listOf(Offset(-0.9f, 7.5f), Offset(-0.3f, 8.8f), Offset(0.4f, 8.6f), Offset(0.7f, 7.75f), Offset(1.8f, 7.72f), Offset(3.0f, 7.7f),
        Offset(3.5f, 6.9f), Offset(3.0f, 5.75f), Offset(2.45f, 4.95f), Offset(1.75f, 5.35f), Offset(0.9f, 5.95f), Offset(-0.3f, 6.4f))

    /** La forma del charco en el lienzo, suavizada; [escala] lo agranda alrededor de su centro (para la orilla mojada). */
    fun formaDelCharco(escala: Float = 1f): Path {
        val cx = 1.3f; val cz = 6.9f
        val pts = ArrayList<V3>()
        val n = CHARCO.size
        for (i in 0 until n) {
            val a = CHARCO[i]; val b = CHARCO[(i + 1) % n]; val c = CHARCO[(i + 2) % n]
            val m0 = Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f); val m1 = Offset((b.x + c.x) / 2f, (b.y + c.y) / 2f)
            for (q in bezier(m0, b, m1, 4)) pts += V3(cx + (q.x - cx) * escala, 0f, cz + (q.y - cz) * escala)
        }
        return poligono(pts.map { p(it) })
    }

    /**
     * El charco de la esquina, «donde siempre hay un charco»: el agua con profundidad. Copia, al revés, lo que tiene detrás:
     * por la izquierda el cielo de la ranura (claro), en medio las casas de más allá del solar con sus ventanas y los troncos
     * de los árboles, por la derecha el papel de la valla y el poste del farol; de noche, el farol encendido y **la luna**.
     * La orilla, el adoquín mojado alrededor. Helado, con nieve.
     */
    private fun DrawScope.charco(v: MiradaNouveau) {
        val l = v.l; val forma = formaDelCharco()
        val humedo = lerp(v.cara(C_.ADOQUIN, N_ARRIBA), C_.MOJADO, 0.6f)
        drawPath(formaDelCharco(1.22f), humedo.nv(0.3f))
        drawPath(formaDelCharco(1.09f), humedo.nv(0.4f))
        if (v.nieve > 0.5f) {
            drawPath(forma, lerp(l.tono(C_.NIEVE), l.medio, 0.45f).nv(0.9f))
            drawPath(forma, l.tono(C_.NIEVE).nv(0.7f), style = Stroke(1.6f))
            return
        }
        val y0 = 183f; val y1 = 222f
        val hondo = lerp(l.alto, C_.NOCHE, 0.25f + 0.25f * v.noche)
        clipPath(forma) {
            // El cielo, al revés: claro junto al borde de allá (el horizonte), hondo hacia acá.
            drawRect(Brush.verticalGradient(0f to lerp(l.bajo, Color.White, 0.1f), 0.45f to l.medio, 1f to hondo, startY = y0, endY = y1), Offset(150f, y0), Size(170f, y1 - y0))
            // Las casas de más allá del solar, al revés: la medianera tibia, la crema con sus ventanas.
            val casas = lerp(v.cara(lerp(C_.PIEDRA_CALIDA, C_.PIEDRA, 0.45f), N_FRENTE, 0.3f), l.medio, 0.25f)
            drawRect(casas.nv(0.75f), Offset(189f, y0), Size(36f, y1 - y0))
            drawRect(lerp(casas, C_.CREMA, 0.3f).nv(0.7f), Offset(225f, y0), Size(40f, y1 - y0))
            val ventanas = lerp(casas, C_.PIZARRA, 0.5f)
            for (i in 0..2) for (j in 0..1) {
                val wx = 232f + i * 11f; val wy = y0 + 7f + j * 14f
                drawRect((if (v.gas > 0.1f && (i + j) % 2 == 0) C_.LAMPARA else ventanas).nv(0.7f), Offset(wx, wy), Size(4f, 6f))
            }
            // Los troncos de los árboles y el poste del farol: rayas oscuras que bajan.
            for (a in FondoNouveau.ARBOLES) { val x = p(a.x, 0f, a.y).x; drawLine(lerp(v.cara(C_.TRONCO, N_FRENTE, 0.1f), C_.NOCHE, 0.2f).nv(0.8f), Offset(x, y0), Offset(x + 0.5f, y1), 0.26f * CamaraNouveau.k(a.y)) }
            val f = VallaNouveau.FAROL; val xf = p(f.x, 0f, f.y).x
            drawLine(lerp(C_.HIERRO_OSC, C_.NOCHE, 0.2f).nv(0.85f), Offset(xf, y0), Offset(xf, y1), 2.6f)
            // El papel de la valla, al revés y roto.
            val az = Azar(Semilla.de("nouveau", "reflejo valla"))
            val tintas = listOf(C_.ROJO, C_.ORO, C_.PRUSIA, C_.SALVIA, C_.IRIS, C_.PAPEL)
            var x = 266f
            while (x < 320f) { val wx = az.entre(5f, 10f); drawRect(v.cara(tintas[az.entero(tintas.size)], N_FRENTE, 0.1f, v.gas).nv(0.6f), Offset(x, y0 + 4f), Size(wx, (y1 - y0) * az.entre(0.4f, 0.8f))); x += wx + 1.5f }
            // De noche: la luz del farol, larga, y la luna.
            if (v.gas > 0.02f) { mancha(Offset(xf, y0 + 18f), 6f, 20f, C_.GAS, 0.55f * v.gas); drawLine(C_.GAS.nv(0.6f * v.gas), Offset(xf, y0 + 10f), Offset(xf, y1), 1.6f, StrokeCap.Round) }
            if (v.luna > 0.05f) {
                val q = l.lunaDelCharco()
                mancha(q, 12f, 6f, C_.LUNA, 0.35f * v.luna)
                drawCircle(lerp(C_.LUNA, Color.White, 0.4f).nv(0.9f * v.luna), 4.2f, q)
            }
            // El brillo del borde de allá y los lomos de los adoquines que asoman.
            drawRect(Brush.verticalGradient(0f to lerp(l.bajo, Color.White, 0.4f).nv(0.5f * v.dia), 1f to Color.Transparent, startY = y0, endY = y0 + 8f), Offset(150f, y0), Size(170f, 8f))
            val isla = Azar(Semilla.de("nouveau", "islas"))
            val piedra = lerp(v.cara(C_.ADOQUIN, N_ARRIBA), C_.MOJADO, 0.35f)
            repeat(6) {
                val q = p(isla.entre(-0.4f, 3.0f), 0f, isla.entre(5.8f, 7.6f)); val kk = CamaraNouveau.k(6.8f); val ww = isla.entre(0.12f, 0.24f) * kk
                drawOval(piedra.nv(0.75f), Offset(q.x - ww / 2f, q.y - ww * 0.12f), Size(ww, ww * 0.26f))
            }
            if (v.clima == Clima.LLUVIA || v.clima == Clima.TORMENTA) {
                val rr = Azar(v.m.semilla("anillos"))
                repeat(16) { val c = Offset(rr.entre(165f, 310f), rr.entre(y0 + 4f, y1 - 4f)); val ra = rr.entre(1.5f, 4.5f); drawOval(lerp(l.bajo, Color.White, 0.3f).nv(0.45f), Offset(c.x - ra, c.y - ra * 0.3f), Size(2f * ra, 0.6f * ra), style = Stroke(0.5f)) }
            }
        }
    }

    /** Dónde se ve la luna en el charco: su sitio en el cielo, al revés por el horizonte. */
    private fun Luces.lunaDelCharco(): Offset { val m = luna(H); return Offset(m.x, 2f * H - m.y) }

    // ---------------------------------------------------------------- Las sombras de la hora

    /**
     * Una sola capa de sombras en el suelo, recortada al suelo que se ve: la de la casa del taller y las de la calle, la de
     * la valla y la cerca, la del farol, la de los árboles, la del carro (o la de la prensa y su caballo), la de la entrada
     * del metro y las de lo que dejan los días del cuento.
     */
    fun DrawScope.sombras(v: MiradaNouveau) {
        val s = v.sol
        if (s.fuerza <= 0.02f || s.dir.y <= 0.03f) return
        capaSombra(v.r, 0.85f * (1f - 0.4f * v.mojado)) { c ->
            clipPath(SUELO) {
                // La casa del taller y las de su lado de la calle, las de la derecha de más allá del solar, la valla y la cerca.
                for (forma in muros(v, tope(s))) sombra(forma, c)
                // El farol y los árboles: un palo y una copa.
                palo(v, VallaNouveau.FAROL.x, VallaNouveau.FAROL.y, 3.9f, 0.16f, c)
                for (a in FondoNouveau.ARBOLES) {
                    palo(v, a.x, a.y, 3.1f, 0.3f, c)
                    if (v.hojas > 0.05f && !s.luna) {
                        val q0 = s.cae(V3(a.x, 4.0f, a.y), ACERA, 16f); val q1 = s.cae(V3(a.x, 6.6f, a.y), ACERA, 22f)
                        val ux = (q1.x - q0.x) / 2f; val uz = (q1.z - q0.z) / 2f; val lu = kotlin.math.hypot(ux, uz)
                        val radio = 1.5f * (0.75f + 0.25f * v.hojas)
                        val dx = if (lu > 1e-3f) ux / lu else 1f; val dz = if (lu > 1e-3f) uz / lu else 0f
                        val largo = maxOf(lu + radio * 0.4f, radio)
                        val mx = (q0.x + q1.x) / 2f; val mz = (q0.z + q1.z) / 2f
                        val copa = recortado(List(20) { j ->
                            val th = j / 20f * 6.2832f; val a1 = cos(th) * largo; val b1 = sin(th) * radio
                            V3(mx + dx * a1 - dz * b1, ACERA, mz + dz * a1 + dx * b1)
                        })
                        if (copa.size >= 3) sombra(poligono(copa.map { p(it) }), c.nv(0.4f + 0.4f * v.hojas))
                    }
                }
                with(CarroNouveau) { sombraDelCarro(v, c) }
                with(PrensaNouveau) { sombraDeLaPrensa(v, c) }
                with(MetroNouveau) { sombraDelMetro(v, c) }
                with(DiasNouveau) { sombras(v, c) }
            }
        }
    }

    private const val SOLAR_Z_ = CamaraNouveau.SOLAR_Z

    /**
     * La sombra de un muro de [alto] m que sigue la línea [linea] de la planta: lo que barre su canto de arriba hasta el
     * suelo, recortado a lo que queda delante de quien mira.
     */
    fun DrawScope.muro(v: MiradaNouveau, linea: List<Offset>, alto: Float, tope: Float, c: Color) {
        muroForma(v, linea, alto, tope)?.let { sombra(it, c) }
    }

    /** Como [muro], pero sin el filo de penumbra: para sombras de borde blando hechas de varias pasadas que se aclaran. */
    fun DrawScope.muroBlando(v: MiradaNouveau, linea: List<Offset>, alto: Float, tope: Float, c: Color) {
        muroForma(v, linea, alto, tope)?.let { drawPath(it, c) }
    }

    private fun muroForma(v: MiradaNouveau, linea: List<Offset>, alto: Float, tope: Float): Path? {
        val pies = linea.map { V3(it.x, 0f, it.y) }
        val puntas = linea.map { v.sol.cae(V3(it.x, alto, it.y), 0f, tope) }
        val pts = recortado(pies + puntas.reversed())
        return if (pts.size >= 3) poligono(pts.map { p(it) }) else null
    }

    /** Hasta dónde llega una sombra, en metros: lejos con el sol bajo. */
    private fun tope(s: CamaraNouveau.Sol): Float = 4f + 34f * (1f - s.dir.y).coerceIn(0f, 1f) * (1f - s.dir.y)

    /** Las sombras de las casas (18 m el taller, 14 m su fila, 16 m las de más allá del solar), la valla y la cerca. */
    private fun muros(v: MiradaNouveau, tope: Float): List<Path> = listOfNotNull(
        muroForma(v, CASAS_TALLER.take(5), 18f, tope),
        muroForma(v, CASAS_TALLER.drop(4), 14f, tope),
        muroForma(v, listOf(Offset(derecha(SOLAR_Z_), SOLAR_Z_), Offset(derecha(112f), 112f)), 16f, tope),
        // La valla y la cerca: su canto de arriba, tumbado; recortadas a lo que queda delante de ellas.
        muroForma(v, listOf(Offset(14f, VALLA_Z), Offset(VALLA_X0, VALLA_Z)), CamaraNouveau.VALLA_ALTO, tope),
        muroForma(v, listOf(Offset(VALLA_X0, VALLA_Z), Offset(derecha(SOLAR_Z_), SOLAR_Z_)), 2.1f, tope),
    )

    /**
     * Pinta [bloque] **solo donde da el sol** (o la luna): fuera de las sombras grandes de la hora (las casas, la valla, la
     * cerca y la caja del carro). Para los brillos del empedrado y el camino de oro.
     */
    fun DrawScope.alSol(v: MiradaNouveau, bloque: DrawScope.() -> Unit) {
        val s = v.sol
        val formas = if (s.fuerza <= 0.02f || s.dir.y <= 0.03f) emptyList() else muros(v, tope(s)) + listOfNotNull(CarroNouveau.formaDeSombra(v), PrensaNouveau.formaDeSombra(v))
        fuera(formas, 0, bloque)
    }

    private fun DrawScope.fuera(formas: List<Path>, i: Int, bloque: DrawScope.() -> Unit) {
        if (i >= formas.size) bloque() else clipPath(formas[i], ClipOp.Difference) { fuera(formas, i + 1, bloque) }
    }

    /** La sombra de un palo de pie en (x, z), de [alto] m y [grueso] m. */
    fun DrawScope.palo(v: MiradaNouveau, x: Float, z: Float, alto: Float, grueso: Float, c: Color) {
        val pie = V3(x, ACERA, z); val punta = v.sol.cae(V3(x, alto, z), ACERA, 14f)
        val pts = recortado(listOf(pie, punta, punta))
        if (pts.size < 2) return
        drawLine(c, p(pts[0]), p(pts[1]), (grueso * CamaraNouveau.k(z)).coerceAtLeast(0.8f), StrokeCap.Round)
    }
}
