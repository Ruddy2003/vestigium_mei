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
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.p
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.colorSombra
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.contacto
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.mojado
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.nieveEncima
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau.sombraEnPlano
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjNouveau.a
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjNouveau.cruz
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjNouveau.norma
import io.github.ruddy2003.vestigium.ui.escenas.PiezasObjNouveau.punto
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Cosa
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * La piedra litográfica, el grande del calendario: «una losa gruesa, gris y lisa […] todas pesan como un niño». De canto
 * en la acera, al pie de la jamba del escaparate, recostada en el canto del alféizar: 60 × 53 cm y 8,5 de grueso, a su
 * tamaño **[Diseño propio]**. La cara pulida, gris claro un poco amarilla (la de Baviera), con su bisel de luz; los cantos,
 * más ásperos y tibios, con las marcas del cincel; en la cara, **un dibujo a lápiz graso apenas**: un tallo con dos hojas y
 * un capullo, sin letras. Pinta su sombra en la acera y en el tablero del escaparate, y la de contacto.
 */
internal object PiedraNouveau {
    private val K = ColorObjNouveau
    private val C = ColorNouveau
    private val E = CamaraNouveau.ESCAPARATE
    private const val S0 = 0.08f
    private const val S1 = 0.68f
    private const val ALTO = 0.53f
    private const val GRUESO = 0.085f
    private const val INCLINA = 0.17f
    private const val PIE_D = 0.42f

    private val N = CamaraNouveau.N_TALLER
    private val ARRIBA = V3(0f, 1f, 0f)
    /** La normal de la cara (hacia fuera y un poco arriba) y la dirección que sube por la cara. */
    private val CARA = norma(N * cos(INCLINA) + ARRIBA * sin(INCLINA))
    private val SUBE = norma(ARRIBA * cos(INCLINA) - N * sin(INCLINA))
    private val LADO = V3(-E.u.x, 0f, -E.u.y)

    /** Un punto de la piedra: [s] a lo largo del escaparate, [w] subiendo por ella, [t] de la espalda (0) a la cara (1). */
    private fun en(s: Float, w: Float, t: Float): V3 = E.en(s, CamaraNouveau.ACERA, PIE_D) + SUBE * w + CARA * (GRUESO * t)

    /** Un punto de la cara, de 0 a 1 a lo ancho ([fs]) y a lo alto ([fw]). */
    private fun enLaCara(fs: Float, fw: Float): Offset = p(en(S0 + (S1 - S0) * fs, ALTO * fw, 1.003f))

    fun piedra(L: LuzObjNouveau): Cosa {
        val esquinas = listOf(S0, S1).flatMap { s -> listOf(0f, ALTO).flatMap { w -> listOf(0f, 1f).map { t -> en(s, w, t) } } }
        val forma = poligono(envolvente(esquinas.map { p(it) }))
        val pie = p(E.en((S0 + S1) / 2f, CamaraNouveau.ACERA, PIE_D + 0.04f))
        return Cosa(forma, pie) { pintar(L, esquinas) }
    }

    private fun DrawScope.pintar(L: LuzObjNouveau, esquinas: List<V3>) {
        val v = L.v
        // La sombra arrojada: en la acera y, lo que alcanza, en el tablero del escaparate.
        if (L.sol > 0.03f) {
            val d = v.sol.dir
            val suelo = V3(0f, CamaraNouveau.ACERA, 0f); val tablero = E.en(0f, 0f, 0.25f)
            val caidos = esquinas.map { q ->
                val ts = if (d.y > 0.05f) (q.y - suelo.y) / d.y else 99f
                val dn = punto(d, N); val tp = if (dn > 0.04f) punto(q - tablero, N) / dn else 99f
                val t = minOf(ts, tp, 2.5f).coerceAtLeast(0f)
                p(q - d * t)
            }
            drawPath(poligono(envolvente(caidos)), colorSombra(L).a(0.6f * L.sol), blendMode = BlendMode.Multiply)
        }
        // La de contacto: en la acera, al pie; y la penumbra entre la piedra y el tablero.
        val k = CamaraNouveau.k(E.z(0.4f, PIE_D))
        contacto(L, p(E.en(0.38f, CamaraNouveau.ACERA, PIE_D + 0.05f)), 0.36f * k, 0.05f * k, 0.6f)
        mancha(p(E.en(0.4f, 0.5f, 0.27f)), 0.3f * k, 0.12f * k, lerp(C.INTERIOR, C.NOCHE, 0.4f), 0.35f)
        val agua = mojado(L)
        fun humeda(c: Color) = if (agua > 0.01f) lerp(c, lerp(c, C.MOJADO, 0.5f), 0.45f * agua) else c
        // El canto de la izquierda (el que da a quien mira) y el de arriba.
        val canto = L.c(humeda(K.CANTO_LITO), LADO)
        drawPath(poligono(listOf(en(S0, 0f, 0f), en(S0, 0f, 1f), en(S0, ALTO, 1f), en(S0, ALTO, 0f)).map { p(it) }), canto)
        val arriba = L.c(humeda(lerp(K.CANTO_LITO, K.PIEDRA_LITO, 0.4f)), SUBE)
        drawPath(poligono(listOf(en(S0, ALTO, 0f), en(S1, ALTO, 0f), en(S1, ALTO, 1f), en(S0, ALTO, 1f)).map { p(it) }), arriba)
        // Las marcas del cincel en el canto.
        val marca = lerp(canto, C.NOCHE, 0.25f).a(0.55f)
        for (w in listOf(0.12f, 0.27f, 0.41f)) drawLine(marca, p(en(S0 - 0.001f, w * ALTO / 0.5f, 0.2f)), p(en(S0 - 0.001f, w * ALTO / 0.5f + 0.02f, 0.8f)), 0.6f)
        // La cara pulida: un degradado suave (el cielo arriba), las aguas de la piedra, el reflejo del cielo y su bisel de luz.
        val cara = poligono(listOf(en(S0, 0f, 1f), en(S1, 0f, 1f), en(S1, ALTO, 1f), en(S0, ALTO, 1f)).map { p(it) })
        val base = L.c(humeda(K.PIEDRA_LITO), CARA)
        val alta = L.c(humeda(lerp(K.PIEDRA_LITO, Color.White, 0.12f)), norma(CARA + ARRIBA * 0.6f))
        drawPath(cara, Brush.verticalGradient(listOf(alta, base, lerp(base, C.TRONCO, 0.12f)), enLaCara(0.5f, 1f).y, enLaCara(0.5f, 0f).y))
        clipPath(cara) {
            for ((fs, fw, r) in listOf(Triple(0.2f, 0.3f, 0.22f), Triple(0.75f, 0.62f, 0.28f), Triple(0.55f, 0.15f, 0.18f)))
                mancha(enLaCara(fs, fw), r * (S1 - S0) * k, 0.6f * r * ALTO * k, lerp(base, C.TRONCO, 0.35f), 0.16f)
            for ((fs, fw, r) in listOf(Triple(0.42f, 0.7f, 0.2f), Triple(0.85f, 0.25f, 0.15f)))
                mancha(enLaCara(fs, fw), r * (S1 - S0) * k, 0.6f * r * ALTO * k, lerp(alta, Color.White, 0.2f), 0.14f)
            val reflejo = poligono(listOf(enLaCara(0.55f, 1f), enLaCara(0.78f, 1f), enLaCara(0.45f, 0f), enLaCara(0.22f, 0f)))
            drawPath(reflejo, v.l.tono(lerp(v.l.bajo, Color.White, 0.3f)).a(0.1f * v.dia * (1f - L.sombra * 0.4f)))
        }
        val bisel = lerp(alta, Color.White, 0.3f).a(0.75f * (0.5f + 0.5f * v.dia) + 0.5f * L.gas)
        drawLine(bisel, enLaCara(0.01f, 0.995f), enLaCara(0.99f, 0.995f), 0.9f, StrokeCap.Round)
        drawLine(bisel.a(0.5f), enLaCara(0.004f, 0.02f), enLaCara(0.004f, 0.98f), 0.7f)
        // El borde de abajo, sucio de la acera; y una esquina mellada arriba a la izquierda.
        drawLine(lerp(base, C.BARRO, 0.5f).a(0.6f), enLaCara(0.01f, 0.02f), enLaCara(0.99f, 0.02f), 1.1f)
        drawPath(poligono(listOf(enLaCara(0f, 1f), enLaCara(0.07f, 1f), enLaCara(0f, 0.9f))), lerp(canto, C.NOCHE, 0.15f))
        // Lo mojado: el brillo del agua en lo alto de la cara.
        if (agua > 0.05f) drawPath(cara, Brush.verticalGradient(listOf(L.colorBrillo.a(0.25f * agua), Color.Transparent), enLaCara(0.5f, 1f).y, enLaCara(0.5f, 0.6f).y))
        // El dibujo a lápiz graso, apenas: el tallo, dos hojas con su rayado y el capullo.
        clipPath(cara) {
            val graso = lerp(L.c(K.GRASO, CARA), base, 0.3f).a(0.8f)
            val g = (0.014f * k).coerceAtLeast(0.85f)
            fun linea(pts: List<Pair<Float, Float>>, ancho: Float = g) {
                val camino = Path().apply { pts.forEachIndexed { i, (fs, fw) -> val q = enLaCara(fs, fw); if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y) } }
                drawPath(camino, graso, style = Stroke(ancho, cap = StrokeCap.Round))
            }
            linea(listOf(0.36f to 0.1f, 0.38f to 0.3f, 0.43f to 0.5f, 0.5f to 0.68f, 0.55f to 0.8f))
            linea(listOf(0.385f to 0.32f, 0.26f to 0.46f, 0.2f to 0.62f, 0.3f to 0.5f, 0.4f to 0.36f), 0.8f * g)
            linea(listOf(0.44f to 0.5f, 0.6f to 0.58f, 0.72f to 0.6f, 0.6f to 0.53f, 0.45f to 0.52f), 0.8f * g)
            for (i in 0 until 4) linea(listOf((0.27f + 0.03f * i) to (0.45f + 0.02f * i), (0.3f + 0.03f * i) to (0.4f + 0.02f * i)), 0.6f * g)
            linea(listOf(0.55f to 0.8f, 0.52f to 0.86f, 0.56f to 0.93f, 0.6f to 0.86f, 0.55f to 0.8f), 0.9f * g)
        }
        nieveEncima(L, p(en(S0, ALTO + 0.01f, 0.5f)), p(en(S1, ALTO + 0.01f, 0.5f)), 0.025f * k)
    }
}

/**
 * El delantal, «de tela azul gruesa, con un bolsillo para el trapo; al principio era de un solo color y ahora es de todos»:
 * doblado y echado sobre la baranda de cerca del carro de mano, colgando por fuera (el día de la prensa, sobre el canto de
 * cerca del carro bajo, con un tramo tendido encima). **Nunca con forma de cuerpo:** es un paño doblado, con el rollo de la
 * doblez encima de la baranda, sus pliegues (cada uno con su luz), el dobladillo, el bolsillo con el trapo asomando, las
 * manchas de las tintas de los carteles (sin rojo: violeta, malva, oro, salvia y negro) y las cintas colgando. A su tamaño:
 * 24 cm de ancho doblado y unos 35 de caída **[Diseño propio]**.
 */
internal object DelantalNouveau {
    private val K = ColorObjNouveau
    private val C = ColorNouveau

    // Las medidas del carro de mano y del carro bajo (las de CarroNouveau y PrensaNouveau; la prueba vigila que coincidan).
    private val EJE = Offset(2.6f, 3.05f)
    private val F = Offset(0.55f, -0.835f)
    private val A = Offset(-F.y, F.x)
    private fun alto(s: Float) = 0.48f - 0.08f * s
    fun carro(s: Float, d: Float, y: Float) = V3(EJE.x + F.x * s + A.x * d, y, EJE.y + F.y * s + A.y * d)
    /** El ancla de los objetos del carro de mano, calculada con estas medidas (debe dar [SitioNouveau.APOYO_CARRO]). */
    val APOYO_CARRO: Offset get() = p(carro(-0.45f, -0.25f, alto(-0.45f) + 0.17f))

    private val COLA = Offset(-1.0f, 4.2f)
    private val U = run { val x = 2.7f; val z = 1.4f; val l = hypot(x, z); Offset(x / l, z / l) }
    private val AP = Offset(-U.y, U.x)
    private const val PISO = 0.85f
    fun prensa(s: Float, d: Float, y: Float) = V3(COLA.x + U.x * s + AP.x * d, y, COLA.y + U.y * s + AP.y * d)
    /** El ancla de los objetos del carro bajo, calculada con estas medidas (debe dar [SitioNouveau.APOYO_PRENSA]). */
    val APOYO_PRENSA: Offset get() = p(prensa(0.22f, -0.35f, PISO))

    // Dónde cuelga: en la baranda de cerca del carro de mano (entre la segunda estaca y los rollos) o en el canto del carro bajo.
    private val CARRO_A = carro(-0.68f, -0.45f, alto(-0.68f) + 0.14f)
    private val CARRO_B = carro(-0.43f, -0.45f, alto(-0.43f) + 0.14f)
    private val CARRO_FUERA = V3(-A.x, 0f, -A.y)
    private val PRENSA_A = prensa(0.06f, -0.7f, PISO)
    private val PRENSA_B = prensa(0.34f, -0.7f, PISO)
    private val PRENSA_FUERA = V3(U.y, 0f, -U.x)

    val CARRO_MUNDO: V3 = (CARRO_A + CARRO_B) * 0.5f
    val PRENSA_MUNDO: V3 = (PRENSA_A + PRENSA_B) * 0.5f
    /** Dónde está (para el ancla del gato): el medio de la doblez. */
    val EN_EL_CARRO: Offset get() = p(CARRO_MUNDO)
    val EN_LA_PRENSA: Offset get() = p(PRENSA_MUNDO)

    fun DrawScope.delantal(L: LuzObjNouveau, enLaPrensa: Boolean) {
        if (enLaPrensa) paño(L, PRENSA_A, PRENSA_B, PRENSA_FUERA, encima = 0.2f, caida = listOf(0.28f, 0.29f, 0.275f, 0.27f, 0.26f, 0.25f))
        else paño(L, CARRO_A, CARRO_B, CARRO_FUERA, encima = 0f, caida = listOf(0.3f, 0.305f, 0.29f, 0.285f, 0.27f, 0.26f))
    }

    /**
     * El paño doblado sobre el canto de [a] a [b] (lo alto del canto), colgando hacia [fuera]: [encima] metros tendidos
     * encima, hacia dentro; la caída de cada pliegue en [caida] (de [a] a [b]).
     */
    private fun DrawScope.paño(L: LuzObjNouveau, a: V3, b: V3, fuera: V3, encima: Float, caida: List<Float>) {
        val arriba = V3(0f, 1f, 0f)
        val n = caida.size - 1
        val agua = mojado(L)
        fun tela(c: Color) = if (agua > 0.01f) lerp(c, lerp(c, C.MOJADO, 0.55f), 0.5f * agua) else c
        val dril = tela(K.DRIL)
        // Los bordes de los pliegues: arriba, en el canto; abajo, la caída, con los pliegues que salen y entran.
        fun salida(j: Int) = if (j % 2 == 1) 0.011f else 0f
        val altos = List(n + 1) { j -> val t = j / n.toFloat(); a + (b - a) * t + fuera * (0.02f + 0.3f * salida(j)) + arriba * 0.004f }
        val bajos = List(n + 1) { j -> val t = j / n.toFloat(); a + (b - a) * t + fuera * (0.03f + salida(j)) - arriba * caida[j] }
        fun sobre(t: Float, f: Float): V3 {
            val x = (t * n).coerceIn(0f, n - 0.001f); val j = x.toInt(); val r = x - j
            val alto = altos[j] + (altos[j + 1] - altos[j]) * r; val bajo = bajos[j] + (bajos[j + 1] - bajos[j]) * r
            return alto + (bajo - alto) * f
        }
        // La sombra en el costado del carro (con el sol) y la de contacto bajo la doblez.
        if (L.sol > 0.03f) sombraEnPlano(altos + bajos.reversed(), a - fuera * 0.01f, fuera, L.v.sol.dir, colorSombra(L), 0.5f * L.sol, tope = 0.2f)
        val k = CamaraNouveau.k(((a + b) * 0.5f).z)
        // Lo tendido encima (el día de la prensa): un rectángulo doblado, con su canto.
        if (encima > 0f) {
            val dentro = fuera * -encima + arriba * 0.03f
            val tapa = listOf(a + arriba * 0.03f, b + arriba * 0.03f, b + dentro, a + dentro)
            contacto(L, p((a + b) * 0.5f + fuera * (-encima / 2f)), 0.16f * k, 0.06f * k, 0.5f)
            drawPath(poligono(tapa.map { p(it) }), L.c(dril, arriba))
            drawLine(lerp(L.c(dril, arriba), Color.White, 0.2f).a(0.6f), p(a + dentro), p(b + dentro), 0.9f)
        }
        // Los pliegues de la caída, cada uno con la luz de su cara.
        for (j in 0 until n) {
            val q = listOf(altos[j], altos[j + 1], bajos[j + 1], bajos[j])
            val nn = norma(cruz(bajos[j] - altos[j], altos[j + 1] - altos[j])).let { if (punto(it, fuera) < 0f) it * -1f else it }
            val forma = poligono(q.map { p(it) })
            val c = L.c(dril, nn)
            drawPath(forma, Brush.verticalGradient(listOf(lerp(c, C.NOCHE, 0.18f), c, lerp(c, Color.White, 0.04f)), p(altos[j]).y, p(bajos[j]).y))
        }
        val silueta = poligono((altos + bajos.reversed()).map { p(it) })
        clipPath(silueta) {
            // Las manchas de todos los colores, cada una de un cartel: restregones de dedos (alargados, de borde desigual, de
            // través) y salpicaduras; la tinta negra, donde se limpia las manos.
            val manchas = listOf(Triple(0.18f, 0.32f, C.IRIS), Triple(0.72f, 0.22f, C.AMARILLO), Triple(0.55f, 0.5f, C.MALVA), Triple(0.3f, 0.88f, C.SALVIA),
                Triple(0.86f, 0.64f, K.TINTA), Triple(0.12f, 0.62f, C.ORO), Triple(0.64f, 0.86f, C.IRIS), Triple(0.44f, 0.18f, K.TINTA), Triple(0.9f, 0.36f, C.TIERRA),
                Triple(0.22f, 0.14f, C.SALVIA), Triple(0.8f, 0.9f, C.MALVA), Triple(0.08f, 0.88f, K.TINTA), Triple(0.38f, 0.6f, C.AMARILLO))
            for ((i, mm) in manchas.withIndex()) {
                val (t, f, col) = mm
                val r = (0.011f + 0.005f * (i % 3)) * k
                val c = p(sobre(t, f) + fuera * 0.012f)
                val giro = 0.5f + 0.37f * i
                val borron = List(9) { h ->
                    val ang = h / 9f * 6.2832f
                    val e = 1f + 0.28f * sin(3f * ang + i) + 0.14f * sin(5f * ang + 2f * i)
                    val x = 1.7f * r * e * cos(ang); val y = 0.55f * r * e * sin(ang)
                    Offset(c.x + x * cos(giro) - y * sin(giro), c.y + x * sin(giro) + y * cos(giro))
                }
                val tono = lerp(L.c(tela(col), fuera), L.c(dril, fuera), 0.25f)
                drawPath(poligono(borron), tono.a(0.55f + 0.1f * (i % 3)))
                drawCircle(tono.a(0.7f), 0.22f * r, Offset(c.x + 1.9f * r * cos(giro + 0.6f), c.y + 1.9f * r * sin(giro + 0.6f)))
            }
            // El bolsillo: un parche de la misma tela, con su pespunte arriba; el trapo asomando.
            val bolsillo = listOf(sobre(0.3f, 0.44f), sobre(0.84f, 0.42f), sobre(0.86f, 0.78f), sobre(0.32f, 0.8f)).map { it + fuera * 0.01f }
            val cBolsillo = L.c(lerp(dril, C.NOCHE, 0.08f), fuera)
            drawPath(poligono(bolsillo.map { p(it) }), cBolsillo)
            drawLine(lerp(cBolsillo, C.NOCHE, 0.4f).a(0.7f), p(bolsillo[0]), p(bolsillo[1]), 1f)
            drawLine(lerp(cBolsillo, Color.White, 0.35f).a(0.6f), p(bolsillo[0] - arriba * 0.008f), p(bolsillo[1] - arriba * 0.008f), 0.5f)
            val trapo = tela(lerp(C.PAPEL, C.PIEDRA, 0.45f))
            val asoma = listOf(sobre(0.4f, 0.46f), sobre(0.44f, 0.3f), sobre(0.53f, 0.34f), sobre(0.6f, 0.26f), sobre(0.7f, 0.33f), sobre(0.76f, 0.44f)).map { it + fuera * 0.018f }
            drawPath(poligono(asoma.map { p(it) }), L.c(trapo, norma(fuera + arriba * 0.4f)))
            drawCircle(L.c(K.TINTA, fuera).a(0.7f), 0.012f * k, p(sobre(0.52f, 0.37f) + fuera * 0.02f))
            drawCircle(L.c(C.IRIS, fuera).a(0.6f), 0.009f * k, p(sobre(0.66f, 0.36f) + fuera * 0.02f))
        }
        // El dobladillo de abajo, más oscuro; las cintas colgando de la punta de la izquierda.
        val dobladillo = L.c(lerp(dril, C.NOCHE, 0.3f), fuera)
        drawPath(Path().apply { bajos.forEachIndexed { i, q -> val s = p(q); if (i == 0) moveTo(s.x, s.y) else lineTo(s.x, s.y) } }, dobladillo, style = Stroke((0.012f * k).coerceAtLeast(0.8f)))
        val cinta = L.c(lerp(dril, Color.White, 0.12f), fuera)
        for ((largo, sale) in listOf(0.24f to 0.01f, 0.19f to 0.03f)) {
            val c0 = a + fuera * 0.03f + (b - a) * 0.04f
            val pts = List(6) { i -> val t = i / 5f; c0 + fuera * (sale + 0.02f * t) - arriba * (largo * t) + (b - a) * (-0.12f * t * t) }
            drawPath(Path().apply { pts.forEachIndexed { i, q -> val s = p(q); if (i == 0) moveTo(s.x, s.y) else lineTo(s.x, s.y) } }, cinta, style = Stroke((0.012f * k).coerceAtLeast(0.7f), cap = StrokeCap.Round))
        }
        // El rollo de la doblez encima del canto: un tubo de tela con su luz arriba.
        val rollo = (0..12).map { i -> val t = i / 12f; a + (b - a) * (-0.02f + 1.04f * t) + fuera * 0.01f + arriba * 0.02f }
        val grueso = (0.046f * k).coerceAtLeast(1.8f)
        val cRollo = L.c(dril, norma(arriba + fuera * 0.6f))
        drawPath(Path().apply { rollo.forEachIndexed { i, q -> val s = p(q); if (i == 0) moveTo(s.x, s.y) else lineTo(s.x, s.y) } }, cRollo, style = Stroke(grueso, cap = StrokeCap.Round))
        val luz = lerp(L.c(dril, arriba), Color.White, 0.18f).a(0.8f)
        drawLine(luz, p(rollo.first() + arriba * 0.012f), p(rollo.last() + arriba * 0.012f), (0.3f * grueso).coerceAtLeast(0.6f), StrokeCap.Round)
        nieveEncima(L, p(rollo.first() + arriba * 0.02f), p(rollo.last() + arriba * 0.02f), 0.02f * k)
        if (agua > 0.3f) for (t in listOf(0.2f, 0.55f, 0.85f)) drawCircle(L.colorBrillo.a(0.5f * agua), 0.008f * k, p(sobre(t, 1f) - arriba * 0.008f))
    }
}
