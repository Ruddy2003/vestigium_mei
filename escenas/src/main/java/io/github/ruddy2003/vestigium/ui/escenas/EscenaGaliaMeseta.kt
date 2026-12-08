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
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.capaSombra
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.colorSembrado
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.curva
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.humo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.sin

/**
 * La meseta de Gergovia, la masa que manda: una mesa de borde casi recto, con roca oscura en lo alto, la ladera de pasto
 * con sus bancales y setos, más empinada arriba, y el flanco derecho que baja en talud hasta la llanura. Arriba, **la
 * muralla** siguiendo el borde (una banda clara de piedra con el ritmo de las testas de las vigas), **la puerta** de
 * madera y, por encima, **cuatro techos grandes de paja** con sus humos. **El camino** sube por el flanco en una sola
 * rampa larga, de abajo a la derecha hasta la puerta.
 */
internal object MesetaGalia {
    private val C = ColorGalia
    /** Lo lejos que está la meseta (unos 2 km): la calima la aclara un poco. */
    private const val LEJOS = 0.22f
    private const val MURO = 5f                                                 // lo alto de la muralla, en puntos

    /** El borde de arriba de la meseta (el pie de la muralla), de izquierda a derecha, hasta el hombro. */
    val BORDE = listOf(Offset(-6f, 66f), Offset(30f, 67f), Offset(70f, 68.5f), Offset(110f, 70f), Offset(150f, 72f), Offset(176f, 74.5f), Offset(192f, 77.5f))
    /** El flanco derecho, del hombro a la llanura. */
    val FLANCO = listOf(Offset(192f, 77.5f), Offset(201f, 83f), Offset(209f, 94f), Offset(217f, 108f), Offset(226f, 124f), Offset(236f, 140f), Offset(247f, 154f), Offset(262f, 164f))
    /** Por dónde se separa la cara de la meseta de su flanco. */
    private val ARISTA = listOf(Offset(192f, 77.5f), Offset(197f, 92f), Offset(204f, 112f), Offset(212f, 134f), Offset(222f, 154f), Offset(240f, 166f))

    /** La puerta, en la muralla. */
    val PUERTA_X = 150f

    /** Un techo grande de paja que asoma por encima de la muralla: su centro, su ancho y lo que asoma. */
    class Techo(val x: Float, val ancho: Float, val alto: Float, val humea: Boolean)
    val TECHOS = listOf(Techo(68f, 34f, 14f, true), Techo(106f, 26f, 11f, true), Techo(132f, 18f, 8f, false), Techo(180f, 30f, 12f, true))

    /** La altura del borde en [x] (en línea recta entre sus puntos). */
    fun borde(x: Float): Float {
        val i = BORDE.indexOfLast { it.x <= x }.coerceIn(0, BORDE.size - 2)
        val a = BORDE[i]; val b = BORDE[i + 1]
        return a.y + (b.y - a.y) * ((x - a.x) / (b.x - a.x)).coerceIn(0f, 1f)
    }

    // Las normales de las caras (x a la derecha, y arriba, z hacia el fondo).
    private val N_IZQ = V3(-0.45f, 0.32f, -0.83f)
    private val N_CARA = V3(0f, 0.36f, -0.93f)
    private val N_DER = V3(0.3f, 0.38f, -0.87f)
    private val N_FLANCO = V3(0.8f, 0.36f, -0.48f)
    private val N_ROCA = V3(0f, 0.08f, -1f)
    private val N_EMPINADA = V3(0f, 0.25f, -0.97f)
    private val N_LLANA = V3(0f, 0.8f, -0.6f)
    private val N_MURO = V3(0.25f, 0f, -0.97f)
    private val N_ARRIBA = V3(0f, 1f, 0f)

    fun DrawScope.meseta(v: VistaGalia) {
        val silueta = curva(BORDE + FLANCO.drop(1), 210f)
        val pasto = lerp(LejosGalia.pastoDe(v), C.ROBLE, 0.2f)
        // La ladera: de lado, la cara se vuelve hacia la izquierda y hacia la derecha; de arriba abajo, más empinada arriba.
        drawPath(silueta, Brush.horizontalGradient(0f to v.cara(pasto, N_IZQ, LEJOS), 0.45f to v.cara(pasto, N_CARA, LEJOS), 0.78f to v.cara(pasto, N_DER, LEJOS), 1f to v.cara(pasto, N_DER, LEJOS), startX = -6f, endX = 200f))
        clipPath(silueta) {
            drawRect(Brush.verticalGradient(0f to v.cara(pasto, N_EMPINADA, LEJOS).copy(alpha = 0.7f), 1f to Color.Transparent, startY = 70f, endY = 112f), Offset(-6f, 70f), Size(270f, 42f))
            drawRect(Brush.verticalGradient(0f to Color.Transparent, 1f to v.cara(lerp(pasto, C.MUERDAGO, 0.15f), N_LLANA, LEJOS).copy(alpha = 0.6f), startY = 122f, endY = 160f), Offset(-6f, 122f), Size(270f, 40f))
            // El flanco, de cara a la derecha.
            drawPath(curva(ARISTA + FLANCO.reversed(), null).apply { close() },
                Brush.horizontalGradient(0f to v.cara(pasto, N_DER, LEJOS), 0.35f to v.cara(pasto, N_FLANCO, LEJOS), 1f to v.cara(lerp(pasto, C.ROCA, 0.15f), N_FLANCO, LEJOS), startX = 192f, endX = 262f))
            bancales(v, pasto)
            if (v.nieve > 0.02f) drawRect(v.cara(C.NIEVE, N_CARA, LEJOS).copy(alpha = 0.8f * v.nieve), Offset(-6f, 80f), Size(270f, 130f))
            setos(v)
            camino(v)
            roca(v)
            // A contraluz (el sol delante y bajo), la cara se va al violeta del aire.
            val contraluz = if (v.sol.luna) 0f else (0.55f * v.sol.delante * (0.3f + v.sol.bajo) * v.sol.fuerza).coerceIn(0f, 0.6f)
            if (contraluz > 0.02f) drawRect(lerp(C.SOMBRA, v.l.bajo, 0.35f).copy(alpha = contraluz), Offset(-6f, 60f), Size(270f, 150f))
        }
        sombras(v)
        techos(v)
        muralla(v)
        puerta(v)
        canto(v)
        lumbres(v)
    }

    /** Los setos de la ladera baja: tramos que siguen la curva del monte y alguno que baja por la pendiente. */
    private val SETOS = listOf(
        listOf(Offset(-6f, 103f), Offset(28f, 104.5f), Offset(62f, 106.5f)), listOf(Offset(78f, 107.5f), Offset(124f, 109f), Offset(172f, 112f)),
        listOf(Offset(-6f, 123f), Offset(46f, 125f), Offset(96f, 127f)), listOf(Offset(110f, 128f), Offset(160f, 130f), Offset(204f, 133f)),
        listOf(Offset(-6f, 141f), Offset(36f, 142f), Offset(72f, 143.5f)), listOf(Offset(92f, 145f), Offset(150f, 147f), Offset(214f, 150f)),
        listOf(Offset(62f, 106.5f), Offset(60f, 116f), Offset(58f, 125.5f)), listOf(Offset(150f, 111f), Offset(146f, 120f), Offset(142f, 129.5f)),
        listOf(Offset(96f, 127f), Offset(93f, 136f), Offset(90f, 145f)),
    )

    /** Los campos entre los setos: dos de trigo (con el color del arco `trigo`), uno a medio verdear y pasto. */
    private fun DrawScope.bancales(v: VistaGalia, pasto: Color) {
        val trigo = colorSembrado(v.m.arco("trigo"))
        val campos = listOf(
            listOf(Offset(-6f, 103f), Offset(62f, 106.5f), Offset(58f, 125.5f), Offset(-6f, 123f)) to trigo,
            listOf(Offset(78f, 107.5f), Offset(150f, 111f), Offset(142f, 129.5f), Offset(96f, 127f), Offset(80f, 126f)) to lerp(pasto, C.MUERDAGO, 0.25f),
            listOf(Offset(150f, 111f), Offset(172f, 112f), Offset(202f, 114f), Offset(206f, 133f), Offset(142f, 129.5f)) to lerp(pasto, trigo, 0.55f),
            listOf(Offset(-6f, 123f), Offset(96f, 127f), Offset(90f, 145f), Offset(-6f, 141f)) to lerp(pasto, C.ROBLE, 0.12f),
            listOf(Offset(96f, 127f), Offset(204f, 133f), Offset(214f, 150f), Offset(90f, 145f)) to trigo,
        )
        for ((forma, c) in campos) drawPath(poligono(forma), v.cara(c, N_CARA, LEJOS).copy(alpha = 0.8f))
    }

    private fun DrawScope.setos(v: VistaGalia) {
        val c = v.cara(lerp(C.ROBLE, Color(0xFF1E2A1A), 0.2f), V3(0f, 0.3f, -1f), LEJOS)
        val az = Azar(Semilla.de("galia", "setos"))
        for (linea in SETOS) {
            drawPath(curva(linea), c, style = Stroke(1.4f, cap = StrokeCap.Round))
            val a = linea.first(); val b = linea.last()
            repeat(6) { val k = az.real(); drawCircle(c, az.entre(1f, 1.9f), Offset(a.x + (b.x - a.x) * k, a.y + (b.y - a.y) * k - 0.7f)) }
        }
    }

    /** El camino: una rampa larga, de abajo a la derecha hasta la puerta, con el corte del talud debajo. */
    private fun DrawScope.camino(v: VistaGalia) {
        val a = Offset(250f, 160f); val b = Offset(PUERTA_X + 2f, borde(PUERTA_X) + 2f)
        val suelo = v.cara(lerp(C.BARRO, C.PIEDRA, 0.45f), V3(0f, 0.9f, -0.4f), LEJOS)
        val corte = v.cara(C.BARRO, V3(0f, 0f, -1f), LEJOS)
        val franja = poligono(a + Offset(0f, -1.8f), b + Offset(0f, -0.7f), b + Offset(0f, 0.7f), a + Offset(0f, 1.8f))
        drawPath(poligono(a + Offset(0f, 1.8f), b + Offset(0f, 0.7f), b + Offset(0f, 1.4f), a + Offset(0f, 3.2f)), corte)
        drawPath(franja, suelo)
    }

    /** La roca oscura del borde: columnas de basalto, con su lado de luz, y las piedras caídas debajo. */
    private fun DrawScope.roca(v: VistaGalia) {
        val az = Azar(Semilla.de("galia", "roca"))
        val base = v.cara(C.ROCA, N_ROCA, LEJOS); val luz = v.cara(lerp(C.ROCA, C.PIEDRA, 0.3f), V3(0.3f, 0.2f, -0.9f), LEJOS)
        val sombra = v.cara(C.ROCA, V3(-0.6f, 0f, -0.8f), LEJOS)
        // El cantil: más alto a la izquierda (15 puntos) que en el hombro (9), con el pie roto.
        fun hondo(x: Float) = 15f - 6f * (x / 192f).coerceIn(0f, 1f)
        val abajo = ArrayList<Offset>(); var x = -6f
        while (x <= 194f) { abajo += Offset(x, borde(x) + hondo(x) + az.entre(-2f, 1.5f)); x += az.entre(3f, 7f) }
        val arriba = BORDE.reversed().map { it + Offset(0f, -0.5f) }
        // El pedregal de debajo: un talud gris verde con piedras sueltas.
        val pedregal = v.cara(lerp(C.ROCA, C.PASTO, 0.45f), V3(0f, 0.5f, -0.86f), LEJOS)
        drawPath(poligono(abajo.map { it + Offset(0f, 5f) } + arriba), pedregal)
        repeat(60) { val q = abajo[az.entero(abajo.size)]; drawCircle(if (az.real() < 0.5f) luz else sombra, az.entre(0.4f, 0.9f), q + Offset(az.entre(-3f, 3f), az.entre(1f, 6f))) }
        drawPath(poligono(abajo + arriba), base)
        // Las columnas: trazos de arriba abajo, unos al sol y otros no.
        x = -4f
        while (x < 192f) {
            val y0 = borde(x); val h = hondo(x) * az.entre(0.55f, 0.95f); val w = az.entre(1.4f, 3f)
            drawRect(if (az.real() < 0.5f) luz else sombra, Offset(x, y0), Size(w * 0.5f, h))
            x += w + az.entre(0.6f, 2f)
        }
        // La roca del hombro, que baja un poco por el flanco.
        drawPath(poligono(listOf(Offset(191f, 77f), Offset(201f, 82.5f), Offset(205f, 90f), Offset(198f, 89f), Offset(192f, 84f))), v.cara(C.ROCA, N_FLANCO, LEJOS))
    }

    /** Las sombras de la ladera: las de los setos, cuesta abajo, y las de las nubes que pasan. */
    private fun DrawScope.sombras(v: VistaGalia) {
        if (v.sol.luna) return
        val nubes = when (v.clima) { Clima.DESPEJADO -> 0.6f; Clima.NUBES -> 1f; Clima.VIENTO, Clima.LLUVIA, Clima.TORMENTA, Clima.NIEVE, Clima.NIEBLA, Clima.POLVO, Clima.SIN_CLIMA -> 0f }
        val az = Azar(v.m.semilla("sombras_meseta"))
        val silueta = curva(BORDE + FLANCO.drop(1), 210f)
        capaSombra(v.r) { c ->
            clipPath(silueta) {
                val largo = (1.2f + 3f * v.sol.bajo) * (if (v.sol.dir.z > 0f) 1f else 0.6f)
                for (linea in SETOS) drawPath(poligono(linea + linea.reversed().map { it + Offset(-v.sol.dir.x * 2.5f, largo) }), c)
                if (nubes > 0f) repeat(2) { mancha(Offset(az.entre(20f, 200f), az.entre(90f, 140f)), az.entre(26f, 48f), az.entre(5f, 9f), c, 0.8f * nubes) }
            }
        }
    }

    /** Los techos de paja que asoman por encima de la muralla: cada uno con su lado de luz y el de sombra. */
    private fun DrawScope.techos(v: VistaGalia) {
        val izq = v.sol.dir.x < 0f
        val luz = v.cara(C.PAJA, V3(if (izq) -0.8f else 0.8f, 0.6f, -0.3f), LEJOS)
        val sombra = v.cara(C.PAJA, V3(if (izq) 0.8f else -0.8f, 0.6f, -0.3f), LEJOS)
        val frente = v.cara(C.PAJA, V3(0f, 0.55f, -0.85f), LEJOS)
        val nevado = v.nieve > 0.02f
        for (t in TECHOS) {
            val base = borde(t.x) - MURO + 2f; val w = t.ancho; val h = t.alto
            val forma = Path().apply {
                moveTo(t.x - w / 2f, base)
                cubicTo(t.x - w * 0.42f, base - h * 0.55f, t.x - w * 0.3f, base - h, t.x - w * 0.12f, base - h)
                lineTo(t.x + w * 0.12f, base - h)
                cubicTo(t.x + w * 0.3f, base - h, t.x + w * 0.42f, base - h * 0.55f, t.x + w / 2f, base)
                close()
            }
            drawPath(forma, Brush.horizontalGradient(0f to (if (izq) luz else sombra), 0.5f to frente, 1f to (if (izq) sombra else luz), startX = t.x - w / 2f, endX = t.x + w / 2f))
            // El caballete, un poco más oscuro (la paja vieja de arriba).
            drawLine(v.cara(C.PAJA_VIEJA, N_ARRIBA, LEJOS), Offset(t.x - w * 0.12f, base - h + 0.5f), Offset(t.x + w * 0.12f, base - h + 0.5f), 1.1f, StrokeCap.Round)
            if (nevado) drawPath(forma, v.cara(C.NIEVE, V3(0f, 0.8f, -0.6f), LEJOS).copy(alpha = 0.85f * v.nieve))
        }
    }

    /** La muralla: piedra clara con el ritmo de las testas de las vigas, y la vuelta del hombro. */
    private fun DrawScope.muralla(v: VistaGalia) {
        val cara = v.cara(C.PIEDRA, N_MURO, LEJOS)
        val arriba = v.cara(C.PIEDRA, N_ARRIBA, LEJOS)
        val testa = v.cara(lerp(C.MADERA, C.ROCA, 0.3f), V3(0f, -0.2f, -1f), LEJOS)
        val xs = (0..40).map { -6f + 198f * it / 40f }
        val franja = poligono(xs.map { Offset(it, borde(it) - MURO) } + xs.reversed().map { Offset(it, borde(it) + 0.6f) })
        drawPath(franja, cara)
        // La vuelta de la muralla por el hombro, de cara a la derecha.
        drawPath(poligono(Offset(192f, 77.5f - MURO), Offset(200f, 82f - MURO + 0.5f), Offset(200f, 82.6f), Offset(192f, 78.1f)), v.cara(C.PIEDRA, V3(0.8f, 0f, -0.6f), LEJOS))
        // El remate de arriba, al cielo, y la sombra que deja el adarve.
        for (x in xs.dropLast(1)) drawLine(arriba, Offset(x, borde(x) - MURO + 0.4f), Offset(x + 5f, borde(x + 5f) - MURO + 0.4f), 0.8f)
        // Las testas de las vigas, en dos hileras al tresbolillo.
        var x = -4f; var fila = 0
        while (x < 191f) {
            val y = borde(x) - MURO
            drawCircle(testa, 0.5f, Offset(x, y + 1.8f))
            drawCircle(testa, 0.5f, Offset(x + 1.6f, y + 3.6f))
            x += 3.2f; fila++
        }
        if (v.nieve > 0.02f) for (q in xs.dropLast(1)) drawLine(v.cara(C.NIEVE, N_ARRIBA, LEJOS), Offset(q, borde(q) - MURO), Offset(q + 5f, borde(q + 5f) - MURO), 1.1f)
    }

    /** La puerta: dos torres de madera y el vano en sombra, con su jamba. */
    private fun DrawScope.puerta(v: VistaGalia) {
        val y = borde(PUERTA_X)
        val madera = v.cara(C.MADERA, N_MURO, LEJOS); val luz = v.cara(lerp(C.MADERA, C.PAJA, 0.35f), V3(if (v.sol.dir.x < 0f) -0.7f else 0.7f, 0.2f, -0.7f), LEJOS)
        drawRect(madera, Offset(PUERTA_X - 6.5f, y - MURO - 4f), Size(13f, MURO + 4.6f))
        drawRect(luz, Offset(if (v.sol.dir.x < 0f) PUERTA_X - 6.5f else PUERTA_X + 5.3f, y - MURO - 4f), Size(1.2f, MURO + 4.6f))
        // El vano, hondo pero no negro, con la luz de la lumbre de la guardia de noche.
        val hondo = v.alumbrado(lerp(madera, Color(0xFF2A2018), 0.55f), C.MADERA, 0.7f * v.lumbres)
        drawRect(hondo, Offset(PUERTA_X - 2.8f, y - MURO + 0.5f), Size(5.6f, MURO + 0.1f))
        // El tejadillo de la puerta.
        drawLine(v.cara(C.PAJA_VIEJA, N_ARRIBA, LEJOS), Offset(PUERTA_X - 7.5f, y - MURO - 4f), Offset(PUERTA_X + 7.5f, y - MURO - 4f), 1.4f, StrokeCap.Round)
    }

    /** El canto encendido con el sol bajo detrás (por la tarde) o de lado: un filo de oro en la muralla y los techos. */
    private fun DrawScope.canto(v: VistaGalia) {
        val sol = v.sol
        val k = (sol.bajo * (0.4f + 0.6f * sol.delante) * sol.fuerza).coerceIn(0f, 1f)
        if (k <= 0.05f || sol.dir.x > 0.2f) return
        val oro = lerp(v.l.solColor, Color.White, 0.3f).copy(alpha = (2.4f * k).coerceAtMost(1f))
        val xs = (0..40).map { -6f + 198f * it / 40f }
        drawPath(curva(xs.map { Offset(it, borde(it) - MURO - 0.2f) }), oro, style = Stroke(1.3f))
        for (t in TECHOS) {
            val base = borde(t.x) - MURO + 2f
            drawPath(curva(listOf(Offset(t.x - t.ancho * 0.45f, base - t.alto * 0.4f), Offset(t.x - t.ancho * 0.12f, base - t.alto - 0.2f), Offset(t.x + t.ancho * 0.12f, base - t.alto - 0.2f), Offset(t.x + t.ancho * 0.3f, base - t.alto * 0.8f))), oro, style = Stroke(1.3f))
        }
    }

    /** De noche: la hoguera de la guardia junto a la puerta (alumbra el vano y un trozo de muralla) y los huecos del humo. */
    private fun DrawScope.lumbres(v: VistaGalia) {
        val k = v.lumbres
        if (k <= 0.02f) return
        val y = borde(PUERTA_X)
        val fuego = Offset(PUERTA_X + 9f, y - 1.2f)
        // La muralla junto al fuego, alumbrada.
        drawRect(Brush.horizontalGradient(0f to Color.Transparent, 0.5f to C.LUMBRE.copy(alpha = 0.42f * k), 1f to Color.Transparent, startX = fuego.x - 26f, endX = fuego.x + 26f), Offset(fuego.x - 26f, y - MURO - 4f), Size(52f, MURO + 7f))
        resplandor(fuego, 18f, 0.9f * k, C.LUMBRE)
        drawCircle(lerp(C.LUMBRE, Color.White, 0.45f), 1.3f, fuego)
        drawCircle(C.BRASA, 0.8f, fuego + Offset(0.6f, -0.9f))
        for (t in TECHOS) if (t.humea) {
            val q = Offset(t.x, borde(t.x) - MURO + 2f - t.alto)
            resplandor(q, 6f, 0.55f * k, C.BRASA)
        }
    }

    /** Los humos de los techos, que suben rectos sin viento y se tumban con él. */
    fun DrawScope.humos(v: VistaGalia, reloj: Float) {
        if (v.clima == Clima.NIEBLA) return
        for ((i, t) in TECHOS.withIndex()) if (t.humea) {
            val q = Offset(t.x, borde(t.x) - MURO + 2f - t.alto)
            humo(v.l, q, 30f + 6f * i, 7f, reloj, v.viento, 0.15f, LEJOS, semilla = 11 + i, bocanadas = 8, fuerza = 0.85f)
        }
    }
}
