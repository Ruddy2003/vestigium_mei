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
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.cilindro
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.colorSombra
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.contacto
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.mojado
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.nieveEncima
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.sombraEnPlano
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjNouveau.a
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjNouveau.cruz
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjNouveau.norma
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjNouveau.punto
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Clima
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * El cajón del taller, en la acera junto a la puerta del chaflán (abajo a la izquierda del cuadro): uno de los cajones de
 * madera en que llegan las resmas, tumbado, con **un pliego de papel de estraza encima** y la parte de atrás del pliego
 * enrollada (es lo que deja el oficio a la puerta, como el carro) **[Diseño propio]**. Está todos los días, también el de la
 * prensa, y es el soporte de los chicos: van encima, de pie contra el rollo de estraza o tendidos en el pliego.
 *
 * Mide 64 × 50 cm y 30 de alto; está a un paso de la fachada (de 1,86 a 2,36 m), lo más cerca que deja el bordillo, y a lo
 * largo del chaflán entre la puerta y la esquina del escaparate: en el lienzo, de x ≈ 4 a 57, fuera del suelo del gato. La
 * madera es clara y tibia (pino de embalar) para que lo de encima contraste; los listones del frente con sus juntas, los
 * listones de las esquinas, las cantoneras de hierro y el asa de cuerda en el costado. Su sombra en la acera, con el sol o
 * la luna; mojado con lluvia y con su nieve en los cantos.
 *
 * Con lluvia o nieve, lo de papel (y el lazo en su papel de seda) no se queda a la intemperie: **el paraguas del taller,
 * abierto encima**, lo tapa: el puño, en la acera, arrimado a la esquina de atrás del cajón, y el bastón recostado en el
 * canto de atrás de la tapa; su borde de delante no pasa del pie del objeto, así que no lo esconde ([paraguas]).
 */
internal object CajonNouveau {
    private val K = ColorObjNouveau
    private val C = ColorNouveau
    private val Q = CamaraNouveau.CHAFLAN

    // En el chaflán: [S0]..[S1] a lo largo (desde el canto de la casa vecina), [D0]..[D1] hacia fuera.
    private const val S0 = 1.92f
    private const val S1 = 2.56f
    private const val D0 = 1.86f
    private const val D1 = 2.36f
    /** El alto del cajón sobre la acera, con la tapa. */
    const val ALTO = 0.3f
    /** La mitad de lo ancho (a lo largo del chaflán) y de lo hondo. */
    const val MX = (S1 - S0) / 2f
    const val MZ = (D1 - D0) / 2f
    /** Lo que alza el pliego de estraza sobre la tapa: lo de encima se apoya ahí. */
    const val PLIEGO = 0.004f
    /** El rollo de estraza, atrás: su z (hacia la pared), su radio y de dónde a dónde va. */
    const val ROLLO_Z = 0.17f
    const val ROLLO_R = 0.045f
    private const val ROLLO_X0 = -0.27f
    private const val ROLLO_X1 = 0.25f

    /** Hacia dónde mira el chaflán, en la planta. */
    val RUMBO: Float = atan2(Q.u.y, Q.u.x)

    /** El marco del cajón: el origen en el medio de la tapa; x a lo largo del chaflán, y arriba, z hacia la pared (el frente mira a quien mira). */
    val MARCO = MarcoObjNouveau(Q.en((S0 + S1) / 2f, CamaraNouveau.ACERA + ALTO, (D0 + D1) / 2f), RUMBO, 1f)

    /** Dónde está el cajón en el lienzo (el medio de la tapa). */
    val ENCIMA: Offset get() = MARCO.q(0f, 0f, 0f)

    /** Las esquinas de abajo y de arriba del cajón, en el lienzo (para las pruebas): de izquierda a derecha, de atrás adelante. */
    val ESQUINAS: List<Offset> get() = listOf(-MX, MX).flatMap { x -> listOf(-MZ, MZ).flatMap { z -> listOf(-ALTO, 0f).map { y -> MARCO.q(x, y, z) } } }

    /** Dónde va un chico encima: [x] a lo largo y [z] hacia atrás (desde el medio de la tapa), girado [giro] hacia su derecha, agrandado [tam] y recostado [vuelco] (negativo: la cabeza hacia atrás). */
    class Encima(val x: Float, val z: Float, val giro: Float, val tam: Float, val vuelco: Float = 0f)

    /** El marco de un chico encima del cajón: su pie en el pliego. */
    fun marco(e: Encima): MarcoObjNouveau = MarcoObjNouveau(MARCO.en(e.x, PLIEGO, e.z), RUMBO - e.giro, e.tam, e.vuelco)

    /** Si hoy llueve o nieva (lo de papel va bajo el paraguas). */
    fun llueve(v: MiradaNouveau): Boolean = v.clima == Clima.LLUVIA || v.clima == Clima.TORMENTA || v.clima == Clima.NIEVE

    // ---------------------------------------------------------------- La luz

    private val FAROL = V3(VallaNouveau.FAROL.x, VallaNouveau.FAROL_ALTO - 0.3f, VallaNouveau.FAROL.y)
    private val VENTANA = CamaraNouveau.ESCAPARATE.en(CamaraNouveau.LARGO / 2f, 1.3f, 0.3f)

    /**
     * La luz del cajón y de lo de encima: la del cuadro, con la sombra de la casa cuando el sol (o la luna) pasa detrás de
     * ella ([sombraDeLaCasa]); de noche, el gas del farol de la valla (a unos 7 m: llega poco), la lámpara del taller por el
     * vidrio del escaparate mientras está encendida y el azul de la luna por el otro lado **[Aproximación]**. Debajo del
     * paraguas ([bajoElParaguas]), sin sol ni cielo directo.
     */
    fun luz(v: MiradaNouveau, bajoElParaguas: Boolean = false): LuzObjNouveau {
        val centro = MARCO.en(0f, 0.12f, 0f)
        val azul = v.noche * (0.45f + 0.35f * v.luna)
        val lam = HorasNouveau.lampara(v.m) * (0.15f + 0.85f * v.noche)
        val lejosGas = hypot(FAROL.x - centro.x, FAROL.z - centro.z)
        val gas = 0.8f * v.gas * ((11f - lejosGas) / 7f).coerceIn(0f, 1f)
        val sombra = if (bajoElParaguas) maxOf(0.8f, sombraDeLaCasa(v)) else sombraDeLaCasa(v)
        return LuzObjNouveau(v, sombra, gas, FAROL - centro, 0.6f * lam, VENTANA - centro, azul, centro, cubierto = bajoElParaguas)
    }

    /**
     * Cuánto del cajón queda en la sombra de la casa del taller (de 0 a 1): desde cinco puntos de la tapa, hacia el sol (o la
     * luna), si la línea topa con la fachada (el chaflán o la del escaparate) antes de pasar por encima de sus 18 m.
     */
    fun sombraDeLaCasa(v: MiradaNouveau): Float {
        val d = v.sol.dir
        if (d.y <= 0.02f) return 1f
        val h = hypot(d.x, d.z); if (h < 1e-3f) return 0f
        val rx = d.x / h; val rz = d.z / h; val sube = d.y / h
        val muro = CalleNouveau.CASAS_TALLER.take(5)
        var n = 0
        val puntos = listOf(0f to 0f, -MX to -MZ, MX to -MZ, -MX to MZ, MX to MZ)
        for ((x, z) in puntos) {
            val p = MARCO.en(x, 0f, z)
            var tapa = false
            for (i in 0 until muro.size - 1) {
                val a = muro[i]; val ex = muro[i + 1].x - a.x; val ez = muro[i + 1].y - a.y
                val den = rx * ez - rz * ex
                if (abs(den) < 1e-6f) continue
                val wx = a.x - p.x; val wz = a.y - p.z
                val t = (wx * ez - wz * ex) / den; val s = (wx * rz - wz * rx) / den
                if (t > 0f && s in 0f..1f && p.y + t * sube < 18f) { tapa = true; break }
            }
            if (tapa) n++
        }
        return n / puntos.size.toFloat()
    }

    // ---------------------------------------------------------------- Los colores

    /** El pino de embalar: claro y tibio. */
    private val PINO = lerp(lerp(C.TABLA, C.PAPEL, 0.52f), C.PIEDRA_CALIDA, 0.25f)
    private val PINO_VETA = lerp(PINO, C.TRONCO, 0.35f)
    /** El papel de estraza: pardo, más oscuro que la madera. */
    val ESTRAZA = lerp(lerp(C.TIERRA, C.TABLA, 0.5f), C.INTERIOR, 0.26f)
    private val HIERRO = lerp(C.PIZARRA, C.NOCHE, 0.45f)
    private val CUERDA = lerp(C.TIERRA, C.PIEDRA, 0.5f)

    // ---------------------------------------------------------------- El cajón

    /** El cajón con su pliego y su rollo; con [paraguas], el paraguas abierto encima (se pinta antes de lo de encima). */
    fun DrawScope.cajon(L: LuzObjNouveau, paraguas: Boolean) {
        val m = MARCO
        val agua = mojado(L)
        fun madera(c: Color) = if (agua > 0.01f) lerp(c, lerp(c, C.MOJADO, 0.5f), 0.55f * agua) else c
        val pino = madera(PINO); val veta = madera(PINO_VETA)
        val k = CamaraNouveau.k(m.o.z)
        // La sombra en la acera, con el sol o la luna (no la hay si la casa la tapa), y la de contacto.
        if (L.sol > 0.03f) {
            val pts = listOf(-MX, MX).flatMap { x -> listOf(-MZ, MZ).flatMap { z -> listOf(-ALTO, 0.02f).map { y -> m.en(x, y, z) } } }
            sombraEnPlano(pts, m.en(0f, -ALTO, 0f), V3(0f, 1f, 0f), L.v.sol.dir, colorSombra(L), 0.62f * L.sol, tope = 1.6f)
        }
        val pie = poligono(listOf(m.q(-MX - 0.04f, -ALTO, -MZ - 0.05f), m.q(MX + 0.05f, -ALTO, -MZ - 0.05f), m.q(MX + 0.06f, -ALTO, MZ + 0.03f), m.q(-MX - 0.03f, -ALTO, MZ + 0.03f)))
        drawPath(pie, lerp(L.c(C.INTERIOR, V3(0f, 1f, 0f)), C.NOCHE, 0.3f).a(0.42f), blendMode = BlendMode.Multiply)
        if (paraguas) paraguas(L)
        // El costado de la derecha (el que se ve, de canto) y el frente.
        val nFrente = V3(0f, 0f, -1f); val nLado = V3(1f, 0f, 0f)
        val lado = listOf(V3(MX, -ALTO, -MZ), V3(MX, -ALTO, MZ), V3(MX, -0.025f, MZ), V3(MX, -0.025f, -MZ))
        drawPath(poligono(lado.map { m.q(it) }), L.c(lerp(pino, C.INTERIOR, 0.06f), m.n(nLado)))
        val frente = listOf(V3(-MX, -ALTO, -MZ), V3(MX, -ALTO, -MZ), V3(MX, -0.025f, -MZ), V3(-MX, -0.025f, -MZ))
        val cFrente = L.c(pino, m.n(nFrente))
        drawPath(poligono(frente.map { m.q(it) }), cFrente)
        // Los tres listones del frente: cada uno de su tono, con sus vetas y la junta oscura entre ellos.
        val juntas = listOf(-ALTO, -0.205f, -0.112f, -0.025f)
        val junta = lerp(cFrente, C.INTERIOR, 0.55f)
        for (i in 0 until 3) {
            val y0 = juntas[i]; val y1 = juntas[i + 1]
            val tono = lerp(cFrente, L.c(veta, m.n(nFrente)), 0.1f + 0.12f * ((i * 2) % 3))
            drawPath(poligono(listOf(m.q(-MX, y0, -MZ), m.q(MX, y0, -MZ), m.q(MX, y1, -MZ), m.q(-MX, y1, -MZ))), tono)
            val v0 = L.c(veta, m.n(nFrente)).a(0.5f)
            for (j in 0 until 3) {
                val y = y0 + (y1 - y0) * (0.25f + 0.25f * j) + 0.006f * sin(3f * i + j)
                val x0 = -MX + 0.05f + 0.13f * ((i + j) % 3); val x1 = x0 + 0.18f + 0.05f * j
                drawLine(v0, m.q(x0, y, -MZ - 0.001f), m.q(x1, y + 0.004f, -MZ - 0.001f), (0.004f * k).coerceAtLeast(0.5f))
            }
            if (i > 0) drawLine(junta, m.q(-MX, y0, -MZ - 0.001f), m.q(MX, y0, -MZ - 0.001f), (0.008f * k).coerceAtLeast(0.6f))
        }
        // Las juntas del costado.
        for (y in juntas.drop(1).dropLast(1)) drawLine(lerp(L.c(pino, m.n(nLado)), C.INTERIOR, 0.5f), m.q(MX + 0.001f, y, -MZ), m.q(MX + 0.001f, y, MZ), (0.006f * k).coerceAtLeast(0.5f))
        // Los listones de las esquinas del frente: un poco salidos, con su canto de luz.
        for (sg in listOf(-1f, 1f)) {
            val x0 = if (sg < 0f) -MX else MX - 0.045f; val x1 = x0 + 0.045f
            val c = L.c(lerp(pino, PINO_VETA, 0.15f), m.n(nFrente))
            drawPath(poligono(listOf(m.q(x0, -ALTO, -MZ - 0.014f), m.q(x1, -ALTO, -MZ - 0.014f), m.q(x1, -0.025f, -MZ - 0.014f), m.q(x0, -0.025f, -MZ - 0.014f))), c)
            if (sg > 0f) drawPath(poligono(listOf(m.q(x1, -ALTO, -MZ - 0.014f), m.q(x1, -ALTO, -MZ), m.q(x1, -0.025f, -MZ), m.q(x1, -0.025f, -MZ - 0.014f))), L.c(pino, m.n(nLado)))
            else drawLine(lerp(c, Color.White, 0.25f).a(0.6f), m.q(x1, -ALTO, -MZ - 0.014f), m.q(x1, -0.025f, -MZ - 0.014f), 0.6f)
            // Los clavos.
            for (y in listOf(-0.255f, -0.16f, -0.07f)) drawCircle(lerp(c, HIERRO, 0.7f), (0.006f * k).coerceAtLeast(0.45f), m.q((x0 + x1) / 2f, y, -MZ - 0.015f))
        }
        // El asa de cuerda del costado: los dos agujeros y la cuerda que cuelga.
        val nudoA = V3(MX + 0.004f, -0.1f, -0.09f); val nudoB = V3(MX + 0.004f, -0.1f, 0.07f)
        val cuerda = Path().apply {
            for (i in 0..8) { val t = i / 8f; val q = m.q(nudoA + (nudoB - nudoA) * t + V3(0.012f * sin(t * 3.14f), -0.06f * sin(t * 3.14f), 0f)); if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y) }
        }
        drawPath(cuerda, L.c(madera(CUERDA), V3(0.5f, 0.3f, -0.8f)), style = Stroke((0.016f * k).coerceAtLeast(0.7f), cap = StrokeCap.Round))
        for (q in listOf(nudoA, nudoB)) drawCircle(lerp(L.c(madera(CUERDA), V3(0.5f, 0.6f, -0.6f)), C.INTERIOR, 0.2f), (0.012f * k).coerceAtLeast(0.6f), m.q(q))
        // La tapa: su canto de delante y del costado; encima, el pliego.
        val tapaFrente = listOf(V3(-MX - 0.005f, -0.025f, -MZ - 0.006f), V3(MX + 0.005f, -0.025f, -MZ - 0.006f), V3(MX + 0.005f, 0f, -MZ - 0.006f), V3(-MX - 0.005f, 0f, -MZ - 0.006f))
        drawPath(poligono(tapaFrente.map { m.q(it) }), lerp(L.c(pino, m.n(nFrente)), Color.White, 0.06f))
        drawPath(poligono(listOf(V3(MX + 0.005f, -0.025f, -MZ - 0.006f), V3(MX + 0.005f, -0.025f, MZ), V3(MX + 0.005f, 0f, MZ), V3(MX + 0.005f, 0f, -MZ - 0.006f)).map { m.q(it) }), L.c(pino, m.n(nLado)))
        val cTapa = L.c(pino, V3(0f, 1f, 0f))
        drawPath(poligono(listOf(m.q(-MX - 0.005f, 0f, -MZ - 0.006f), m.q(MX + 0.005f, 0f, -MZ - 0.006f), m.q(MX + 0.005f, 0f, MZ), m.q(-MX - 0.005f, 0f, MZ))), cTapa)
        // Las cantoneras de hierro de las esquinas de arriba, con sus clavos.
        for (sg in listOf(-1f, 1f)) {
            val x = sg * (MX + 0.005f); val xi = x - sg * 0.06f
            val hierro = L.liso(HIERRO, m.n(nFrente), 0.6f, 12f)
            drawPath(poligono(listOf(m.q(x, 0.001f, -MZ - 0.008f), m.q(xi, 0.001f, -MZ - 0.008f), m.q(x, -0.06f, -MZ - 0.008f))), hierro)
            drawCircle(lerp(hierro, Color.White, 0.25f), (0.005f * k).coerceAtLeast(0.4f), m.q(x - sg * 0.016f, -0.014f, -MZ - 0.009f))
        }
        pliego(L, if (paraguas) 0.3f * agua else agua) // bajo el paraguas, el pliego casi seco
        if (paraguas) sombraDelParaguas(L)
        nieveEncima(L, m.q(-MX, 0.006f, -MZ - 0.006f), m.q(MX, 0.006f, -MZ - 0.006f), 0.02f * k)
        nieveEncima(L, m.q(MX + 0.005f, 0.006f, -MZ), m.q(MX + 0.005f, 0.006f, MZ), 0.016f * k)
        // Con lluvia: las gotas en el canto de la tapa.
        if (agua > 0.3f) for (x in listOf(-0.22f, -0.07f, 0.11f, 0.24f)) drawCircle(L.colorBrillo.a(0.55f * agua), (0.006f * k).coerceAtLeast(0.5f), m.q(x, -0.028f, -MZ - 0.007f))
    }

    /**
     * El pliego de estraza tendido en la tapa, un poco torcido, con su faldón colgando por delante y la parte de atrás
     * enrollada; sus arrugas. Mojado, más oscuro y con su brillo.
     */
    private fun DrawScope.pliego(L: LuzObjNouveau, agua: Float) {
        val m = MARCO; val k = CamaraNouveau.k(m.o.z)
        val estraza = if (agua > 0.01f) lerp(ESTRAZA, lerp(ESTRAZA, C.INTERIOR, 0.4f), 0.6f * agua) else ESTRAZA
        val arriba = V3(0f, 1f, 0f)
        val cPliego = L.c(estraza, arriba)
        val tendido = listOf(V3(-MX + 0.02f, PLIEGO, -MZ - 0.012f), V3(MX - 0.005f, PLIEGO, -MZ - 0.012f), V3(MX - 0.012f, PLIEGO, ROLLO_Z), V3(-MX + 0.03f, PLIEGO, ROLLO_Z))
        drawPath(poligono(tendido.map { m.q(it) }), cPliego)
        // El faldón de delante, con el borde ondulado.
        val borde = List(9) { i -> val t = i / 8f; V3(-MX + 0.02f + (2f * MX - 0.025f) * t, -0.035f - 0.01f * sin(t * 9f + 1f), -MZ - 0.014f) }
        val faldon = listOf(V3(-MX + 0.02f, PLIEGO, -MZ - 0.012f), V3(MX - 0.005f, PLIEGO, -MZ - 0.012f)) + borde.reversed()
        drawPath(poligono(faldon.map { m.q(it) }), L.c(estraza, V3(0f, 0.15f, -1f)))
        drawLine(lerp(cPliego, Color.White, 0.18f).a(0.7f), m.q(-MX + 0.02f, PLIEGO, -MZ - 0.012f), m.q(MX - 0.005f, PLIEGO, -MZ - 0.012f), (0.006f * k).coerceAtLeast(0.6f))
        // Las arrugas: una raya de luz y su lado de sombra.
        val luz = lerp(cPliego, Color.White, 0.16f).a(0.6f); val hondo = lerp(cPliego, C.INTERIOR, 0.35f).a(0.45f)
        for ((x0, z0, x1, z1) in listOf(listOf(-0.2f, -0.2f, -0.06f, 0.1f), listOf(0.12f, -0.22f, 0.22f, 0.05f), listOf(-0.27f, 0.02f, -0.12f, 0.14f))) {
            drawLine(luz, m.q(x0, PLIEGO, z0), m.q(x1, PLIEGO, z1), (0.006f * k).coerceAtLeast(0.5f))
            drawLine(hondo, m.q(x0 + 0.012f, PLIEGO, z0), m.q(x1 + 0.012f, PLIEGO, z1), (0.006f * k).coerceAtLeast(0.5f))
        }
        if (agua > 0.05f) {
            drawPath(poligono(tendido.map { m.q(it) }), Brush.verticalGradient(listOf(Color.Transparent, L.colorBrillo.a(0.22f * agua)), m.q(0f, PLIEGO, ROLLO_Z).y, m.q(0f, PLIEGO, -MZ).y))
            for ((x, z) in listOf(-0.15f to -0.12f, 0.2f to -0.04f, -0.02f to 0.08f)) drawCircle(lerp(cPliego, C.INTERIOR, 0.3f).a(0.5f), 0.03f * k, m.q(x, PLIEGO, z))
        }
        // El rollo, con la espiral en la punta que se ve.
        cilindro(L, m, V3(ROLLO_X0, PLIEGO + ROLLO_R, ROLLO_Z), V3(ROLLO_X1, PLIEGO + ROLLO_R, ROLLO_Z), ROLLO_R, estraza, tapa = lerp(estraza, C.PAPEL, 0.2f))
        val punta = V3(ROLLO_X1 + 0.001f, PLIEGO + ROLLO_R, ROLLO_Z)
        val espiral = Path().apply { for (i in 0..20) { val t = i / 20f; val r = ROLLO_R * (0.15f + 0.8f * t); val an = t * 12f; val q = m.q(punta + V3(0f, r * sin(an), r * cos(an))); if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y) } }
        drawPath(espiral, lerp(L.c(estraza, V3(1f, 0f, 0f)), C.INTERIOR, 0.35f).a(0.7f), style = Stroke(0.5f))
        nieveEncima(L, m.q(ROLLO_X0 + 0.02f, PLIEGO + 2f * ROLLO_R, ROLLO_Z), m.q(ROLLO_X1 - 0.02f, PLIEGO + 2f * ROLLO_R, ROLLO_Z), 0.018f * k)
        if (L.v.nieve > 0.5f) for ((x, z) in listOf(-0.24f to -0.18f, 0.24f to -0.2f, -0.25f to 0.1f, 0.22f to 0.12f)) drawCircle(L.c(C.NIEVE, arriba).a(0.85f), 0.025f * k, m.q(x, PLIEGO, z))
    }

    /** La sombra en el pliego de lo que tiene los puntos [pts] (del mundo), con el sol; solo encima del cajón. */
    fun DrawScope.sombraEnElPliego(L: LuzObjNouveau, pts: List<V3>, fuerza: Float = 0.55f) {
        if (L.sol < 0.05f) return
        val m = MARCO
        val tapa = poligono(listOf(m.q(-MX, PLIEGO, -MZ - 0.012f), m.q(MX, PLIEGO, -MZ - 0.012f), m.q(MX, PLIEGO, MZ), m.q(-MX, PLIEGO, MZ)))
        clipPath(tapa) { sombraEnPlano(pts, m.en(0f, PLIEGO, 0f), V3(0f, 1f, 0f), L.v.sol.dir, colorSombra(L), fuerza * L.sol, tope = 0.5f) }
    }

    // ---------------------------------------------------------------- El paraguas

    /** El paraguas: el centro de la copa (detrás y encima del cajón), hacia dónde sube su eje y su radio. */
    private val COPA = V3(-0.02f, 0.7f, 0.34f)
    /**
     * El eje de la copa: ladeado hacia la izquierda como el bastón, que sube desde el puño ([PUNO]) recostado en el canto de
     * atrás de la tapa; hacia quien mira, lo mismo que antes, para que se vea la copa por fuera (S22, cierre).
     */
    private val EJE = norma(V3(-0.4f, 1f, -0.32f))
    private const val RADIO = 0.37f
    private const val HONDO = 0.12f
    /** El puño del bastón: su curva toca la acera junto a la esquina de atrás y a la derecha del cajón, fuera del suelo del gato. */
    private const val CURVA = 0.045f
    private val PUNO = V3(0.38f, -ALTO + CURVA, 0.25f)

    /**
     * El bastón con su puño: del pie de la copa baja, recostado en el canto de atrás de la tapa (el cajón tapa lo de detrás),
     * hasta el puño de madera, que hace su curva en la acera junto a la esquina del cajón; con su sombra de contacto. Va
     * antes que la copa y que el cajón: los dos lo tapan donde están delante.
     */
    private fun DrawScope.baston(L: LuzObjNouveau) {
        val m = MARCO; val k = CamaraNouveau.k(m.en(PUNO).z)
        val madera = K.MADERA_OSC
        // La sombra de contacto del puño en la acera.
        contacto(L, m.q(PUNO.x + CURVA, -ALTO, PUNO.z), 0.07f * k, 0.02f * k, 0.55f)
        val g = (0.024f * k).coerceAtLeast(0.9f)
        val arriba = m.q(COPA - EJE * 0.04f); val abajo = m.q(PUNO)
        drawLine(L.c(madera, m.n(V3(0.3f, 0f, -1f))), arriba, abajo, g, StrokeCap.Round)
        // El canto de luz del bastón, del lado de la luz que manda.
        val luz = lerp(L.c(madera, L.principal), Color.White, 0.18f).a(0.7f)
        val lado = if (CamaraNouveau.p(m.en(PUNO) + L.principal).x >= abajo.x) 0.3f * g else -0.3f * g
        drawLine(luz, Offset(arriba.x + lado, arriba.y), Offset(abajo.x + lado, abajo.y), (0.35f * g).coerceAtLeast(0.4f), StrokeCap.Round)
        // El puño: una curva de madera torneada que baja a la acera y vuelve a subir, hacia la derecha.
        val curva = Path().apply {
            for (i in 0..10) {
                val t = i / 10f * 3.1416f
                val q = m.q(PUNO + V3(CURVA * (1f - cos(t)), -CURVA * sin(t), 0f))
                if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y)
            }
        }
        drawPath(curva, L.c(madera, m.n(V3(0.2f, 0.4f, -1f))), style = Stroke(g * 1.15f, cap = StrokeCap.Round))
        drawPath(curva, luz.a(0.45f), style = Stroke((0.35f * g).coerceAtLeast(0.4f), cap = StrokeCap.Round))
        // El regatón de latón, en la punta de la curva.
        drawCircle(L.liso(K.LATON, m.n(V3(0f, 1f, -1f)), 1f), (0.6f * g).coerceAtLeast(0.5f), m.q(PUNO + V3(2f * CURVA, 0f, 0f)))
    }

    /**
     * La sombra del paraguas en lo que tapa: con el cielo cubierto no hay sombra arrojada, pero la copa le quita el cielo al
     * pliego, al rollo y a lo de encima, que quedan más oscuros justo debajo, con el borde blando (S22, cierre).
     */
    private fun DrawScope.sombraDelParaguas(L: LuzObjNouveau) {
        val m = MARCO
        val centro = m.q(COPA.x - 0.02f, PLIEGO + ROLLO_R, (COPA.z - 0.12f).coerceAtMost(MZ))
        val radio = RADIO * m.k * 1.05f
        val zona = poligono(listOf(m.q(-MX, PLIEGO, -MZ - 0.012f), m.q(MX, PLIEGO, -MZ - 0.012f), m.q(MX, PLIEGO, MZ),
            m.q(MX, PLIEGO + 2f * ROLLO_R + 0.01f, MZ), m.q(-MX, PLIEGO + 2f * ROLLO_R + 0.01f, MZ), m.q(-MX, PLIEGO, MZ)))
        val col = lerp(colorSombra(L), C.NOCHE, 0.2f)
        clipPath(zona) {
            drawOval(Brush.radialGradient(listOf(col.a(0.42f), col.a(0.22f), col.a(0f)), centro, radio), Offset(centro.x - radio, centro.y - 0.55f * radio), Size(2f * radio, 1.1f * radio), blendMode = BlendMode.Multiply)
        }
    }

    /**
     * El paraguas negro del taller, abierto encima de lo de papel los días de lluvia o nieve, dejado ahí: ocho gajos de tela
     * con su varilla, el borde en festón, la contera arriba y el bastón con su puño ([baston]), que baja detrás del cajón,
     * recostado en el canto de la tapa, hasta la acera. Su borde de delante queda sobre el pie del objeto: lo tapa de la
     * lluvia sin taparlo a la vista; debajo, su sombra ([sombraDelParaguas]). Mojado, con su brillo y las gotas que caen
     * de las puntas; con nieve, su capa encima. Va antes que el cajón y que el objeto: está detrás de los dos.
     */
    private fun DrawScope.paraguas(L: LuzObjNouveau) {
        val m = MARCO; val k = CamaraNouveau.k(m.en(COPA).z)
        val ref = if (abs(EJE.y) < 0.9f) V3(0f, 1f, 0f) else V3(1f, 0f, 0f)
        val e1 = norma(cruz(EJE, ref)); val e2 = cruz(EJE, e1)
        val centroBorde = COPA - EJE * HONDO
        val puntas = List(8) { i -> val t = (i + 0.5f) / 8f * 6.2832f; centroBorde + e1 * (RADIO * cos(t)) + e2 * (RADIO * sin(t)) }
        val tela = lerp(C.NOCHE, C.PIZARRA, 0.25f)
        val agua = mojado(L)
        // El bastón y el puño: suben de la acera, junto a la esquina de atrás del cajón, a la copa.
        baston(L)
        // Los gajos, de atrás adelante: la cara de fuera (la que se ve desde arriba), cada uno con su luz.
        val gajos = (0 until 8).map { i ->
            val a = puntas[i]; val b = puntas[(i + 1) % 8]
            val medio = (a + b) * 0.5f; val festo = medio + (COPA - medio) * 0.1f
            val n = norma(cruz(a - COPA, b - COPA)).let { if (punto(it, EJE) < 0f) it * -1f else it }
            Triple(listOf(COPA, a, festo, b), n, m.en(medio).z)
        }.sortedByDescending { it.third }
        for ((i, g) in gajos.withIndex()) {
            val (pts, n, _) = g
            val c = L.liso(lerp(tela, Color.White, 0.04f * (i % 2)), m.n(n), 0.6f + 0.8f * agua, 10f)
            drawPath(poligono(pts.map { m.q(it) }), c)
        }
        // Las costuras de las varillas y el festón del borde.
        val costura = lerp(L.c(tela, m.n(EJE)), Color.White, 0.14f).a(0.6f)
        for (p in puntas) drawLine(costura, m.q(COPA), m.q(p), 0.5f)
        drawPath(poligono(puntas.map { m.q(it) }), lerp(L.c(tela, m.n(EJE)), C.NOCHE, 0.3f).a(0.5f), style = Stroke(0.6f))
        // La contera.
        drawLine(L.liso(K.LATON, m.n(EJE), 1f), m.q(COPA), m.q(COPA + EJE * 0.05f), (0.01f * k).coerceAtLeast(0.6f), StrokeCap.Round)
        if (agua > 0.2f) {
            for (p in puntas) if (m.q(p).y > m.q(COPA).y) {
                val q = m.q(p); drawLine(L.colorBrillo.a(0.5f * agua), q, Offset(q.x, q.y + 0.03f * k), 0.5f)
            }
            drawPath(poligono(puntas.map { m.q(it) }), Brush.radialGradient(listOf(L.colorBrillo.a(0.18f * agua), Color.Transparent), m.q(COPA), RADIO * k))
        }
        if (L.v.nieve > 0.5f) {
            // La capa sobre toda la copa, de borde irregular, sin llegar al festón (la tela asoma alrededor).
            val capa = List(24) { i ->
                val t = i / 24f * 6.2832f; val f = 0.7f + 0.08f * sin(3f * t + 1f) + 0.05f * sin(7f * t)
                COPA + (centroBorde + e1 * (RADIO * cos(t)) + e2 * (RADIO * sin(t)) - COPA) * f + EJE * 0.008f
            }
            drawPath(poligono(capa.map { m.q(it) }), L.c(C.NIEVE, V3(0f, 1f, 0f)).a(0.92f))
        }
    }
}
