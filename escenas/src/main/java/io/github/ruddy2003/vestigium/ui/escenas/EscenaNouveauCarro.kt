package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_ARRIBA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.trazo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombra
import kotlin.math.cos
import kotlin.math.sin

/**
 * El carro de mano del taller **[Diseño propio]**, parado en el adoquín abajo a la derecha, cortado por los bordes: dos
 * ruedas de radios, la caja de tablas con su baranda baja, las varas apoyadas en el suelo (por eso la caja se
 * inclina hacia delante) y la carga del día: resmas de papel envueltas en papel de estraza y atadas, y dos o tres rollos de
 * carteles con la tinta asomando por la punta. Es la masa oscura y cálida que equilibra la casa del taller, y donde se
 * pueden apoyar los objetos grandes.
 */
internal object CarroNouveau {
    private val C = ColorNouveau

    /** El eje, en la planta (x, z); hacia dónde miran las varas ([F]) y hacia dónde va el eje ([A], de la rueda de cerca a la de lejos). */
    private val EJE = Offset(2.6f, 3.05f)
    private val F = Offset(0.55f, -0.835f)
    private val A = Offset(-F.y, F.x)
    private const val RADIO = 0.38f
    private const val RUEDA = 0.55f
    private const val CAJA = 0.45f
    private const val ATRAS = -0.95f
    private const val DELANTE = 1.0f
    /** El alto de la baranda: baja, para que nada del carro suba por encima del pie de la valla (y ≈ 188 en el lienzo). */
    private const val BARANDA = 0.14f

    private val MADERA = lerp(C.TABLA, C.INTERIOR, 0.68f)
    private val ESTRAZA = lerp(C.PIEDRA_CALIDA, C.TABLA, 0.7f)

    /** La altura de la caja a [s] del eje (de las varas, positivo): baja hacia delante. */
    private fun alto(s: Float) = 0.48f - 0.08f * s

    /** Un punto del carro: [s] hacia las varas, [d] hacia la rueda de lejos, [y] de alto. */
    private fun w(s: Float, d: Float, y: Float) = V3(EJE.x + F.x * s + A.x * d, y, EJE.y + F.y * s + A.y * d)

    private val N_LADO = V3(-A.x, 0f, -A.y)
    private val N_DELANTE = V3(F.x, 0f, F.y)

    /** Dónde pisan las dos ruedas, en la planta (x, z): la de cerca y la de lejos. */
    val RUEDAS: List<Offset> get() = listOf(-RUEDA, RUEDA).map { d -> w(0f, d, 0f).let { Offset(it.x, it.z) } }

    /** Dónde se apoya un objeto grande: encima de la resma de abajo, en lo que se ve del carro (hacia (353, 209)). */
    val APOYO: Offset get() = p(w(-0.45f, -0.25f, alto(-0.45f) + 0.17f))

    fun DrawScope.carro(v: MiradaNouveau) {
        // La sombra de contacto: el suelo oscuro debajo de la caja y al pie de las ruedas.
        val bajo = lerp(v.cara(C.ADOQUIN, N_ARRIBA), C.NOCHE, 0.55f)
        val centro = p(w(-0.1f, 0f, 0f)); val kc = CamaraNouveau.k(EJE.y)
        mancha(centro, 1.1f * kc, 0.32f * kc, bajo, 0.55f)
        rueda(v, RUEDA)
        caja(v)
        carga(v)
        rueda(v, -RUEDA)
        varas(v)
    }

    /** Una rueda de radios en [d]: la llanta de hierro, las pinas de madera, doce radios y el cubo. */
    private fun DrawScope.rueda(v: MiradaNouveau, d: Float) {
        val k = CamaraNouveau.k(w(0f, d, 0f).z)
        val madera = v.cara(lerp(MADERA, C.TABLA, 0.3f), N_LADO); val luz = v.cara(lerp(MADERA, C.PIEDRA_CALIDA, 0.5f), N_LADO)
        val hierro = v.cara(lerp(C.HIERRO_OSC, MADERA, 0.35f), N_LADO)
        fun en(r: Float, t: Float) = p(w(r * cos(t), d, RADIO + r * sin(t)))
        fun aro(r: Float) = poligono(List(40) { i -> en(r, i / 40f * 6.2832f) })
        val cubo = en(0f, 0f)
        // Los radios, de atrás adelante.
        for (i in 0 until 12) {
            val t = i / 12f * 6.2832f + 0.13f
            drawLine(madera, cubo, en(RADIO - 0.05f, t), (0.045f * k).coerceAtLeast(0.8f), StrokeCap.Round)
        }
        drawPath(aro(RADIO - 0.035f), madera, style = Stroke(0.075f * k))
        drawPath(aro(RADIO), hierro, style = Stroke(0.03f * k))
        // El filo de luz arriba de la llanta, del lado del sol.
        val lado = if (v.sol.dir.x < 0f) 1f else 0f
        val arco = Path().apply { for (i in 0..10) { val q = en(RADIO - 0.03f, 1.1f + 0.9f * i / 10f + lado * 0.6f); if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y) } }
        drawPath(arco, luz.nv(0.7f), style = Stroke(0.02f * k, cap = StrokeCap.Round))
        drawCircle(hierro, 0.09f * k, cubo)
        drawCircle(madera, 0.06f * k, cubo)
    }

    /** La caja: el piso de tablas inclinado, su canto de cerca y la baranda baja con sus estacas. */
    private fun DrawScope.caja(v: MiradaNouveau) {
        val piso = v.cara(lerp(MADERA, C.TABLA, 0.2f), N_ARRIBA)
        val canto = v.cara(MADERA, N_LADO)
        drawPath(trazo(w(ATRAS, -CAJA, alto(ATRAS)), w(DELANTE, -CAJA, alto(DELANTE)), w(DELANTE, CAJA, alto(DELANTE)), w(ATRAS, CAJA, alto(ATRAS))), piso)
        // Las juntas de las tablas del piso, a lo largo.
        for (j in 1..3) { val d = -CAJA + 2f * CAJA * j / 4f; drawLine(lerp(piso, C.NOCHE, 0.3f).nv(0.5f), p(w(ATRAS, d, alto(ATRAS))), p(w(DELANTE, d, alto(DELANTE))), 0.7f) }
        // El larguero de cerca (el canto de la caja) y, por debajo, el eje.
        drawLine(lerp(v.cara(C.HIERRO_OSC, N_LADO), C.NOCHE, 0.3f), p(w(0f, -RUEDA, RADIO)), p(w(0f, RUEDA, RADIO)), 0.06f * CamaraNouveau.k(EJE.y))
        drawPath(trazo(w(ATRAS, -CAJA, alto(ATRAS) - 0.12f), w(DELANTE, -CAJA, alto(DELANTE) - 0.12f), w(DELANTE, -CAJA, alto(DELANTE)), w(ATRAS, -CAJA, alto(ATRAS))), canto)
        // La baranda: dos tablas bajas con sus estacas, de cerca y de atrás.
        val baranda = v.cara(lerp(MADERA, C.TABLA, 0.2f), N_LADO)
        for (s in listOf(ATRAS + 0.05f, -0.35f, 0.3f)) drawLine(baranda, p(w(s, -CAJA, alto(s))), p(w(s, -CAJA, alto(s) + BARANDA)), 0.05f * CamaraNouveau.k(w(s, -CAJA, 0f).z), StrokeCap.Round)
        drawPath(trazo(w(ATRAS, -CAJA, alto(ATRAS) + BARANDA - 0.07f), w(0.4f, -CAJA, alto(0.4f) + BARANDA - 0.07f), w(0.4f, -CAJA, alto(0.4f) + BARANDA), w(ATRAS, -CAJA, alto(ATRAS) + BARANDA)), baranda)
        drawLine(v.cara(lerp(MADERA, C.PIEDRA_CALIDA, 0.5f), N_ARRIBA).nv(0.8f), p(w(ATRAS, -CAJA, alto(ATRAS) + BARANDA)), p(w(0.4f, -CAJA, alto(0.4f) + BARANDA)), 0.9f)
        drawPath(trazo(w(ATRAS, -CAJA, alto(ATRAS)), w(ATRAS, CAJA, alto(ATRAS)), w(ATRAS, CAJA, alto(ATRAS) + BARANDA), w(ATRAS, -CAJA, alto(ATRAS) + BARANDA)), v.cara(MADERA, V3(-F.x, 0f, -F.y)).nv(0.9f))
    }

    /** Un bloque sobre la caja: de [s0] a [s1], de [d0] a [d1], de [y0] a [y1] sobre el piso; las tres caras que se ven. */
    private fun DrawScope.bloque(v: MiradaNouveau, s0: Float, s1: Float, d0: Float, d1: Float, y0: Float, y1: Float, col: Color) {
        val b0 = alto(s0); val b1 = alto(s1)
        drawPath(trazo(w(s0, d0, b0 + y1), w(s1, d0, b1 + y1), w(s1, d1, b1 + y1), w(s0, d1, b0 + y1)), v.cara(lerp(col, Color.White, 0.08f), N_ARRIBA))
        drawPath(trazo(w(s0, d0, b0 + y0), w(s1, d0, b1 + y0), w(s1, d0, b1 + y1), w(s0, d0, b0 + y1)), v.cara(col, N_LADO))
        drawPath(trazo(w(s1, d0, b1 + y0), w(s1, d1, b1 + y0), w(s1, d1, b1 + y1), w(s1, d0, b1 + y1)), v.cara(col, N_DELANTE))
        // El cordel: una cruz en lo alto y una vuelta por el costado.
        val cordel = lerp(v.cara(C.PAPEL, N_ARRIBA), C.TABLA, 0.3f).nv(0.8f)
        val sm = (s0 + s1) / 2f; val dm = (d0 + d1) / 2f; val bm = alto(sm)
        drawLine(cordel, p(w(s0, dm, b0 + y1)), p(w(s1, dm, b1 + y1)), 0.7f)
        drawLine(cordel, p(w(sm, d0, bm + y1)), p(w(sm, d1, bm + y1)), 0.7f)
        drawLine(cordel, p(w(sm, d0, bm + y0)), p(w(sm, d0, bm + y1)), 0.7f)
        if (v.nieve > 0.5f) drawPath(trazo(w(s0, d0, b0 + y1 + 0.03f), w(s1, d0, b1 + y1 + 0.03f), w(s1, d1, b1 + y1 + 0.03f), w(s0, d1, b0 + y1 + 0.03f)), v.l.tono(C.NIEVE).nv(0.85f))
    }

    /** La carga: tres resmas envueltas junto al eje y, detrás, los rollos de carteles atravesados, con la tinta en la punta. */
    private fun DrawScope.carga(v: MiradaNouveau) {
        // Los rollos, de atrás adelante: el de arriba, el último.
        val tintas = listOf(C.ROJO, C.IRIS, C.PRUSIA)
        val rollos = listOf(Triple(-0.84f, 0.07f, 0), Triple(-0.69f, 0.07f, 1))
        for ((s, y, i) in rollos) {
            val r = 0.07f; val k = CamaraNouveau.k(w(s, -0.42f, 0f).z)
            val a = p(w(s, 0.42f, alto(s) + y)); val b = p(w(s, -0.42f, alto(s) + y))
            drawLine(v.cara(lerp(C.PAPEL, C.TABLA, 0.2f), N_LADO), a, b, 2f * r * k, StrokeCap.Butt)
            drawLine(v.cara(C.PAPEL, N_ARRIBA).nv(0.8f), Offset(a.x, a.y - 0.5f * r * k), Offset(b.x, b.y - 0.5f * r * k), 0.5f * r * k)
            // La punta: el papel enrollado, con la tinta del cartel asomando.
            drawCircle(v.cara(C.PAPEL, N_LADO), r * k, b)
            drawCircle(v.cara(tintas[i], N_LADO), 0.62f * r * k, b, style = Stroke(0.3f * r * k))
            drawCircle(lerp(v.cara(C.PAPEL, N_LADO), C.NOCHE, 0.4f), 0.2f * r * k, b)
        }
        bloque(v, -0.55f, 0.1f, 0.05f, 0.41f, 0f, 0.16f, lerp(ESTRAZA, C.PAPEL, 0.25f))
        bloque(v, -0.45f, 0.3f, -0.41f, 0.0f, 0f, 0.17f, ESTRAZA)
        bloque(v, -0.3f, 0.2f, -0.37f, -0.04f, 0.17f, 0.32f, lerp(ESTRAZA, C.PIEDRA_CALIDA, 0.3f))
    }

    /** Las varas: del frente de la caja al suelo, fuera del cuadro por la derecha. */
    private fun DrawScope.varas(v: MiradaNouveau) {
        val madera = v.cara(MADERA, N_LADO)
        for (d in listOf(CAJA, -CAJA)) {
            val a = w(DELANTE - 0.2f, d, alto(DELANTE - 0.2f) - 0.06f); val b = w(2.4f, d, 0.06f)
            drawLine(madera, p(a), p(b), 0.08f * CamaraNouveau.k(a.z), StrokeCap.Round)
        }
    }

    /** La sombra de la caja como forma en el lienzo, para que el empedrado no brille debajo. */
    fun formaDeSombra(v: MiradaNouveau): Path? {
        if (v.prensa) return null
        val r = CamaraNouveau.recortado(listOf(w(ATRAS, -CAJA, alto(ATRAS) + 0.2f), w(DELANTE, -CAJA, alto(DELANTE)), w(DELANTE, CAJA, alto(DELANTE)), w(ATRAS, CAJA, alto(ATRAS) + 0.2f)).map { v.sol.cae(it, 0f, 6f) })
        return if (r.size >= 3) poligono(r.map { p(it) }) else null
    }

    /** La sombra del carro en el suelo (dentro de la capa de sombras de la calle): la caja con su carga y las ruedas. */
    fun DrawScope.sombraDelCarro(v: MiradaNouveau, c: Color) {
        if (v.prensa) return
        val s = v.sol
        fun cae(q: V3) = s.cae(q, 0f, 6f)
        fun tendida(puntos: List<V3>) { val r = CamaraNouveau.recortado(puntos.map { cae(it) }); if (r.size >= 3) sombra(poligono(r.map { p(it) }), c) }
        tendida(listOf(w(ATRAS, -CAJA, alto(ATRAS)), w(DELANTE, -CAJA, alto(DELANTE)), w(DELANTE, CAJA, alto(DELANTE)), w(ATRAS, CAJA, alto(ATRAS))))
        tendida(listOf(w(-0.55f, -0.41f, alto(-0.55f) + 0.32f), w(0.3f, -0.41f, alto(0.3f) + 0.32f), w(0.3f, 0.41f, alto(0.3f) + 0.16f), w(-0.55f, 0.41f, alto(-0.55f) + 0.16f)))
        for (d in listOf(-RUEDA, RUEDA)) {
            val aro = CamaraNouveau.recortado(List(28) { i -> val t = i / 28f * 6.2832f; cae(w(RADIO * cos(t), d, RADIO + RADIO * sin(t))) })
            if (aro.size >= 3) drawPath(poligono(aro.map { p(it) }), c, style = Stroke(0.07f * CamaraNouveau.k(EJE.y)))
        }
    }
}
