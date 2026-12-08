package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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
        val delante = lerp(seco, l.tono(lerp(C_.INTERIOR, C_.ADOQUIN, 0.45f)), 0.5f)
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
        if (v.nieve > 0.5f) with(LucesNouveau) { nieveEnElSuelo(v) }
        if (v.metro == EscenaNouveau.Metro.NADA || v.metro == EscenaNouveau.Metro.OBRAS_LEJOS) charco(v)
    }

    /**
     * Los adoquines de cerca, **en abanicos**: filas de arcos que se solapan (cada abanico, seis arcos de piedras delante,
     * menos lejos), grandes delante y cada vez más finos, hasta perderse en el liso de lejos. El dibujo (las juntas) es
     * tenue; lo que manda es **el brillo**: el lomo de cada piedra recoge el cielo (mucho si está mojado, dorado a
     * contraluz, azul de luna de noche). Una sola pasada por fila: las juntas seguidas y los lomos a trozos.
     */
    private fun DrawScope.abanicos(v: MiradaNouveau) {
        val base = v.cara(C_.ADOQUIN, N_ARRIBA)
        val junta = lerp(base, C_.NOCHE, 0.45f)
        val cielo = lerp(lerp(v.l.bajo, Color.White, 0.25f), C_.LUNA, 0.4f * v.luna)
        val lomo = if (v.contraluz > 0.05f) lerp(cielo, v.dorado(lerp(v.l.solColor, Color.White, 0.4f)), v.contraluz) else cielo
        val brillo = (0.13f + 0.2f * v.mojado + 0.18f * v.contraluz) * (1f - 0.3f * v.noche)
        // El camino de las ruedas: de la boca de la calle a la esquina, el adoquín más pulido (brilla más).
        val camino = planta(listOf(Offset(-3.2f, 13f), Offset(0.6f, 13f), Offset(2.6f, 5.5f), Offset(1.6f, 2.2f), Offset(-2.6f, 2.2f), Offset(-2.2f, 6f)), 0f)
        val filas = ArrayList<Triple<Path, Float, Float>>()
        val ancho = 1.5f; val r = ancho / 2f / sin(1.0f)
        var z = 2.2f; var fila = 0
        while (z < 14f) {
            val k = CamaraNouveau.k(z)
            val fuerza = ((k - 16f) / 50f).coerceIn(0f, 1f)
            if (fuerza <= 0.02f) break
            val arcos = if (z < 5f) 6 else if (z < 8f) 4 else 3
            val juntas = Path(); val lomos = Path()
            val medio = z * 0.76f + 1.5f
            var x = -medio - (if (fila % 2 == 0) 0f else ancho / 2f)
            while (x < medio) {
                for (j in 0 until arcos) {
                    val rr = r * (1f - 0.62f * j / arcos)
                    for (i in 0..10) {
                        val a = -1.0f + 2.0f * i / 10f
                        val q = p(x + rr * sin(a), 0f, z - r * 0.5f + rr * cos(a))
                        val t = p(x + (rr - 0.045f) * sin(a), 0f, z - r * 0.5f + (rr - 0.045f) * cos(a))
                        if (i == 0) { juntas.moveTo(q.x, q.y); lomos.moveTo(t.x, t.y) } else { juntas.lineTo(q.x, q.y); lomos.lineTo(t.x, t.y) }
                    }
                }
                x += ancho
            }
            val piedra = 0.11f * k
            drawPath(juntas, junta.nv(0.26f * fuerza), style = Stroke((0.022f * k).coerceIn(0.4f, 1.4f)))
            drawPath(lomos, lomo.nv(brillo * fuerza), style = Stroke((0.04f * k).coerceIn(0.5f, 3f), cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(piedra * 0.5f, piedra * 0.5f), fila * 1.7f)))
            filas += Triple(lomos, k, fuerza)
            z += 0.62f + 0.02f * z; fila++
        }
        clipPath(camino) {
            for ((i, f) in filas.withIndex()) {
                val (lomos, k, fuerza) = f; val piedra = 0.11f * k
                drawPath(lomos, lomo.nv(1.3f * brillo * fuerza), style = Stroke((0.03f * k).coerceIn(0.5f, 2.4f), cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(piedra * 0.3f, piedra * 1.2f), i * 3.1f + piedra)))
            }
        }
    }

    /** Las aceras de losas, con su bordillo de granito (la cara que mira a la calzada y el filo de arriba) y su arroyo. */
    private fun DrawScope.aceras(v: MiradaNouveau) {
        val losa = v.cara(C_.LOSA, N_ARRIBA)
        // La del taller: en la sombra de la casa casi todo el día, oscura y cálida delante.
        val taller = planta(CASAS_TALLER + BORDILLO_TALLER, ACERA)
        val tibia = lerp(losa, v.l.tono(lerp(C_.INTERIOR, C_.PIEDRA_CALIDA, 0.35f)), 0.3f)
        drawPath(taller, Brush.verticalGradient(0f to v.cara(C_.LOSA, N_ARRIBA, 0.5f), 0.25f to tibia, 1f to lerp(tibia, v.l.tono(C_.INTERIOR), 0.35f), startY = H, endY = ALTO))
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
     * la valla y la cerca, la del farol, la de los árboles, la del carro y la de la entrada del metro.
     */
    fun DrawScope.sombras(v: MiradaNouveau) {
        val s = v.sol
        if (s.fuerza <= 0.02f || s.dir.y <= 0.03f) return
        capaSombra(v.r, 0.85f * (1f - 0.4f * v.mojado)) { c ->
            clipPath(SUELO) {
                val tope = 4f + 34f * (1f - s.dir.y).coerceIn(0f, 1f) * (1f - s.dir.y)
                // La casa del taller y las de su lado de la calle (18 m y 14 m); las de la derecha, de más allá del solar.
                muro(v, CASAS_TALLER.take(5), 18f, tope, c)
                muro(v, CASAS_TALLER.drop(4), 14f, tope, c)
                muro(v, listOf(Offset(derecha(SOLAR_Z_), SOLAR_Z_), Offset(derecha(112f), 112f)), 16f, tope, c)
                // La valla y la cerca: su canto de arriba, tumbado; recortadas a lo que queda delante de ellas.
                muro(v, listOf(Offset(14f, VALLA_Z), Offset(VALLA_X0, VALLA_Z)), CamaraNouveau.VALLA_ALTO, tope, c)
                muro(v, listOf(Offset(VALLA_X0, VALLA_Z), Offset(derecha(SOLAR_Z_), SOLAR_Z_)), 2.1f, tope, c)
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
                with(MetroNouveau) { sombraDelMetro(v, c) }
            }
        }
    }

    private const val SOLAR_Z_ = CamaraNouveau.SOLAR_Z

    /**
     * La sombra de un muro de [alto] m que sigue la línea [linea] de la planta: lo que barre su canto de arriba hasta el
     * suelo, recortado a lo que queda delante de quien mira.
     */
    fun DrawScope.muro(v: MiradaNouveau, linea: List<Offset>, alto: Float, tope: Float, c: Color) {
        val pies = linea.map { V3(it.x, 0f, it.y) }
        val puntas = linea.map { v.sol.cae(V3(it.x, alto, it.y), 0f, tope) }
        val pts = recortado(pies + puntas.reversed())
        if (pts.size >= 3) sombra(poligono(pts.map { p(it) }), c)
    }

    /** La sombra de un palo de pie en (x, z), de [alto] m y [grueso] m. */
    fun DrawScope.palo(v: MiradaNouveau, x: Float, z: Float, alto: Float, grueso: Float, c: Color) {
        val pie = V3(x, ACERA, z); val punta = v.sol.cae(V3(x, alto, z), ACERA, 14f)
        val pts = recortado(listOf(pie, punta, punta))
        if (pts.size < 2) return
        drawLine(c, p(pts[0]), p(pts[1]), (grueso * CamaraNouveau.k(z)).coerceAtLeast(0.8f), StrokeCap.Round)
    }
}
