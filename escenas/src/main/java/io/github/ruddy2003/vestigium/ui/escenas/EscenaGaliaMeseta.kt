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
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Estacion
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * La meseta de Gergovia, la masa que manda: una mesa de borde casi recto. **Arriba, bajo la muralla, la roca**: un cantil
 * gris cálido con sus planos de luz y de sombra y el pedregal al pie; debajo, **tres bancales grandes** con su talud en
 * sombra (pasto pajizo en verano, uno con el trigo del arco), y el flanco derecho que baja en talud hasta la llanura. Por
 * encima del borde, **la muralla** (una banda clara de piedra con el ritmo de las testas de las vigas), **la puerta** de
 * madera (dos postes gruesos, el dintel con su pasarela y el vano en sombra) y **tres casas grandes** de techo de paja que
 * baja casi hasta el suelo, cada una con su silueta y su orientación, con sus humos. **El camino** sube por el flanco en
 * una sola rampa larga, de abajo a la derecha hasta la puerta. La muralla y lo que cambia con los arcos están en
 * [MurallaGalia].
 */
internal object MesetaGalia {
    private val C = ColorGalia
    /** Lo lejos que está la meseta (unos 2 km): la calima la aclara un poco. */
    const val LEJOS = 0.12f
    const val MURO = 5f                                                         // lo alto de la muralla, en puntos

    /** El borde de arriba de la meseta (el pie de la muralla), de izquierda a derecha, hasta el hombro. */
    val BORDE = listOf(Offset(-6f, 66f), Offset(30f, 67f), Offset(70f, 68.5f), Offset(110f, 70f), Offset(150f, 72f), Offset(176f, 74.5f), Offset(192f, 77.5f))
    /** El flanco derecho, del hombro a la llanura. */
    val FLANCO = listOf(Offset(192f, 77.5f), Offset(201f, 83f), Offset(209f, 94f), Offset(217f, 108f), Offset(226f, 124f), Offset(236f, 140f), Offset(247f, 154f), Offset(262f, 164f))
    /** Por dónde se separa la cara de la meseta de su flanco. */
    private val ARISTA = listOf(Offset(192f, 77.5f), Offset(197f, 92f), Offset(204f, 112f), Offset(212f, 134f), Offset(222f, 154f), Offset(240f, 166f))

    /** La puerta, en la muralla. */
    const val PUERTA_X = 150f

    /** La forma de una casa vista desde abajo: de costado a cuatro aguas, de tres cuartos a dos aguas o a cuatro. */
    enum class Forma { COSTADO, TRES_CUARTOS_DOS, TRES_CUARTOS_CUATRO }
    /** Una casa grande cuyo techo asoma por encima de la muralla: su centro, su ancho, lo que asoma, su forma y su humo. */
    class Casa(val x: Float, val ancho: Float, val alto: Float, val forma: Forma, val humea: Boolean, val vieja: Float)
    val CASAS = listOf(Casa(80f, 40f, 17f, Forma.COSTADO, false, 0.4f), Casa(117f, 28f, 15f, Forma.TRES_CUARTOS_DOS, true, 0.6f), Casa(186f, 30f, 15f, Forma.TRES_CUARTOS_CUATRO, true, 0.3f))
    /** De dónde salen los humos: dos casas y una que no se ve, entre ellas (sobre la puerta, detrás). */
    val HUMOS = listOf(Offset(122f, 50f), Offset(163f, 62f), Offset(190f, 54f))

    /** Los bancales: el canto de cada uno (de izquierda a derecha); debajo de cada canto, su talud. */
    private val CANTOS = listOf(
        listOf(Offset(-6f, 108f), Offset(60f, 110f), Offset(120f, 112.5f), Offset(180f, 116f), Offset(206f, 118f)),
        listOf(Offset(-6f, 128f), Offset(70f, 130.5f), Offset(140f, 133f), Offset(214f, 138f)),
        listOf(Offset(-6f, 147f), Offset(80f, 149f), Offset(160f, 151.5f), Offset(228f, 157f)),
    )
    private const val TALUD = 4.5f

    /** La altura del borde en [x] (en línea recta entre sus puntos). */
    fun borde(x: Float): Float = enLinea(BORDE, x)

    private fun enLinea(p: List<Offset>, x: Float): Float {
        val i = p.indexOfLast { it.x <= x }.coerceIn(0, p.size - 2)
        val a = p[i]; val b = p[i + 1]
        return a.y + (b.y - a.y) * ((x - a.x) / (b.x - a.x)).coerceIn(0f, 1f)
    }

    /** Lo hondo del cantil bajo la muralla: más alto a la izquierda (16 puntos) que en el hombro (10). */
    private fun hondo(x: Float) = 16f - 6f * (x / 192f).coerceIn(0f, 1f)

    // Las normales de las caras (x a la derecha, y arriba, z hacia el fondo).
    private val N_IZQ = V3(-0.45f, 0.32f, -0.83f)
    private val N_CARA = V3(0f, 0.36f, -0.93f)
    private val N_DER = V3(0.3f, 0.38f, -0.87f)
    private val N_FLANCO = V3(0.8f, 0.36f, -0.48f)
    private val N_LLANA = V3(0f, 0.85f, -0.5f)
    private val N_TALUD = V3(0f, -0.15f, -1f)
    val N_MURO = V3(0.25f, 0f, -0.97f)
    val N_ARRIBA = V3(0f, 1f, 0f)

    /** El pasto de la meseta: pajizo en verano. */
    private fun pastoDe(v: VistaGalia): Color = lerp(lerp(LejosGalia.pastoDe(v), C.ROBLE, 0.12f), C.PAJA, if (v.estacion == Estacion.VERANO) 0.38f else 0.12f)

    fun DrawScope.meseta(v: VistaGalia) {
        val silueta = curva(BORDE + FLANCO.drop(1), 210f)
        val pasto = pastoDe(v)
        // La ladera: de lado, la cara se vuelve hacia la izquierda y hacia la derecha.
        drawPath(silueta, Brush.horizontalGradient(0f to v.cara(pasto, N_IZQ, LEJOS), 0.45f to v.cara(pasto, N_CARA, LEJOS), 0.78f to v.cara(pasto, N_DER, LEJOS), 1f to v.cara(pasto, N_DER, LEJOS), startX = -6f, endX = 200f))
        clipPath(silueta) {
            // El flanco, de cara a la derecha.
            drawPath(curva(ARISTA + FLANCO.reversed(), null).apply { close() },
                Brush.horizontalGradient(0f to v.cara(pasto, N_DER, LEJOS), 0.35f to v.cara(pasto, N_FLANCO, LEJOS), 1f to v.cara(lerp(pasto, C.ROCA, 0.15f), N_FLANCO, LEJOS), startX = 192f, endX = 262f))
            bancales(v, pasto)
            if (v.nieve > 0.02f) drawRect(v.cara(C.NIEVE, N_CARA, LEJOS).copy(alpha = 0.82f * v.nieve), Offset(-6f, 80f), Size(270f, 130f))
            taludes(v, pasto)
            relieve(v, pasto)
            camino(v)
            roca(v)
            // A contraluz (el sol por delante), la cara queda en sombra suave: un verde más frío y oscuro; y solo con el cielo
            // de ocaso (el sol a pocos grados) se va al violeta del aire. El paso es continuo con la altura del sol.
            val suave = (0.34f * v.contraluz * (1f - v.ocaso)).coerceIn(0f, 0.34f)
            if (suave > 0.01f) drawRect(Brush.verticalGradient(0f to Color(0xFF2A3E46).copy(alpha = suave), 1f to Color(0xFF223640).copy(alpha = suave * 0.85f), startY = 60f, endY = 210f), Offset(-6f, 60f), Size(270f, 150f))
            val violeta = (0.55f * v.contraluz * v.ocaso).coerceIn(0f, 0.55f)
            if (violeta > 0.01f) drawRect(Brush.verticalGradient(0f to Color(0xFF6E5A9A).copy(alpha = violeta), 1f to Color(0xFF5A5288).copy(alpha = violeta * 0.85f), startY = 60f, endY = 210f), Offset(-6f, 60f), Size(270f, 150f))
        }
        sombras(v)
        casas(v)
        with(MurallaGalia) { muralla(v); puerta(v) }
        canto(v)
        with(MurallaGalia) { lumbres(v) }
    }

    /** Los bancales: lo de arriba (la cuesta empinada bajo la roca) y tres campos casi llanos, uno con el trigo. */
    private fun DrawScope.bancales(v: VistaGalia, pasto: Color) {
        val trigo = colorSembrado(v.m.arco("trigo"))
        val xs = (0..22).map { -6f + 236f * it / 22f }
        fun franja(arriba: List<Offset>?, abajo: List<Offset>, color: Color, n: V3) {
            val alto = if (arriba == null) xs.map { Offset(it, borde(it) + hondo(it)) } else xs.map { Offset(it, enLinea(arriba, it) + TALUD) }
            drawPath(poligono(alto + xs.reversed().map { Offset(it, enLinea(abajo, it)) }), v.cara(color, n, LEJOS))
        }
        franja(null, CANTOS[0], lerp(pasto, C.ROCA, 0.12f), N_CARA)
        franja(CANTOS[0], CANTOS[1], lerp(pasto, C.MUERDAGO, 0.12f), N_LLANA)
        franja(CANTOS[1], CANTOS[2], pasto, N_LLANA)
        // El trigo del arco, en las dos terceras partes de la izquierda del bancal de arriba (el que se ve entero por encima
        // del robledal), con su linde.
        val medio = xs.filter { it <= 150f }
        val campo = poligono(medio.map { Offset(it, enLinea(CANTOS[0], it) + TALUD + 1.2f) } + medio.reversed().map { Offset(it, enLinea(CANTOS[1], it) - 1f) })
        drawPath(campo, v.cara(trigo, N_LLANA, LEJOS))
        drawPath(campo, v.cara(lerp(trigo, C.TIERRA_OSC, 0.25f), N_LLANA, LEJOS), style = Stroke(0.6f))
        drawPath(poligono(xs.map { Offset(it, enLinea(CANTOS[2], it) + TALUD) } + listOf(Offset(240f, 200f), Offset(-6f, 200f))), v.cara(lerp(pasto, C.ROBLE, 0.15f), N_LLANA, LEJOS))
    }

    /** Los taludes de los bancales, en sombra, con su seto de matas en el canto. */
    private fun DrawScope.taludes(v: VistaGalia, pasto: Color) {
        val talud = lerp(lerp(v.cara(lerp(pasto, C.ROBLE, 0.35f), N_TALUD, LEJOS), C.SOMBRA, 0.12f), v.cara(lerp(C.NIEVE, C.ROCA, 0.45f), N_TALUD, LEJOS), 0.65f * v.nieve)
        val seto = v.cara(lerp(C.ROBLE, Color(0xFF1E2A1A), 0.2f), V3(0f, 0.3f, -1f), LEJOS)
        val az = Azar(Semilla.de("galia", "setos"))
        for (canto in CANTOS) {
            val xs = (0..22).map { -6f + (canto.last().x + 6f) * it / 22f }
            drawPath(poligono(xs.map { Offset(it, enLinea(canto, it)) } + xs.reversed().map { Offset(it, enLinea(canto, it) + TALUD) }), talud)
            drawPath(curva(canto), lerp(seto, talud, 0.3f), style = Stroke(1f))
            repeat(9) { val x = az.entre(-4f, canto.last().x - 4f); drawCircle(seto, az.entre(1f, 1.8f), Offset(x, enLinea(canto, x) - 0.6f)) }
        }
    }

    /**
     * El relieve de la cara, sin llenarla de cosas: las lomas y vaguadas blandas de la cuesta con su sombra al pie del
     * pedregal, tres cárcavas que bajan del pedregal (estrechas arriba, el fondo en sombra que se apaga al bajar y un filo
     * de luz del lado del sol), dos resaltes de roca con su cara de arriba clara y su lado en sombra, y tres matas oscuras
     * de seto en los cantos de los bancales.
     */
    private fun DrawScope.relieve(v: VistaGalia, pasto: Color) {
        val izq = v.sol.dir.x < 0f
        val cauce = lerp(v.caraEnSombra(lerp(pasto, C.ROBLE, 0.45f), V3(0f, 0.1f, -1f), LEJOS), C.SOMBRA, 0.15f)
        val filo = v.cara(lerp(pasto, C.PAJA, 0.35f), V3(if (izq) -0.8f else 0.8f, 0.5f, -0.4f), LEJOS)
        // Las lomas y las vaguadas de la cuesta: un modelado ancho y blando, más hondo donde bajan las cárcavas.
        val xs = (0..24).map { -6f + 212f * it / 24f }
        val cuesta = poligono(xs.map { Offset(it, borde(it) + hondo(it)) } + xs.reversed().map { Offset(it, enLinea(CANTOS[0], it)) })
        val paradas = listOf(-6f to 0f, 14f to 0.6f, 34f to -1f, 58f to 0.7f, 92f to -1f, 124f to 0.6f, 160f to -1f, 184f to 0.5f, 206f to 0f)
        drawPath(cuesta, Brush.horizontalGradient(*paradas.map { (x, k) -> ((x + 6f) / 212f) to (if (k < 0f) cauce.copy(alpha = -0.46f * k) else filo.copy(alpha = 0.36f * k)) }.toTypedArray(), startX = -6f, endX = 206f))
        // Al pie del pedregal, la cuesta se hunde en un poco de sombra (el pedregal la tapa por arriba).
        clipPath(cuesta) {
            drawPath(poligono(xs.map { Offset(it, borde(it) + hondo(it)) } + xs.reversed().map { Offset(it, borde(it) + hondo(it) + 14f) }),
                Brush.verticalGradient(0f to cauce.copy(alpha = 0.5f), 0.5f to cauce.copy(alpha = 0.3f), 1f to cauce.copy(alpha = 0f), startY = 80f, endY = 98f))
        }
        // Las cárcavas: estrechas arriba, donde nacen bajo el pedregal, y abiertas abajo; el fondo en sombra, que se apaga al
        // bajar; el filo de luz del lado del sol y el hilo más hondo del fondo.
        val lado = if (izq) -1f else 1f
        for ((x, ancho, corre) in listOf(Triple(34f, 6.5f, 3f), Triple(92f, 5.5f, -2.5f), Triple(160f, 6f, 4f))) {
            val arriba = borde(x) + hondo(x) + 3.5f
            val abajo = enLinea(CANTOS[0], x + corre) - 0.8f
            val medio = arriba + (abajo - arriba) * 0.45f
            val surco = curva(listOf(Offset(x - 0.7f, arriba), Offset(x - ancho * 0.3f + corre * 0.4f, medio), Offset(x - ancho * 0.5f + corre, abajo),
                Offset(x + ancho * 0.5f + corre, abajo), Offset(x + ancho * 0.3f + corre * 0.45f, medio), Offset(x + 0.7f, arriba)))
            drawPath(surco, Brush.verticalGradient(0f to cauce.copy(alpha = 0.95f), 0.6f to cauce.copy(alpha = 0.6f), 1f to cauce.copy(alpha = 0.15f), startY = arriba, endY = abajo))
            drawPath(curva(listOf(Offset(x + lado * 0.7f, arriba), Offset(x + lado * ancho * 0.3f + corre * 0.42f, medio), Offset(x + lado * ancho * 0.5f + corre, abajo))), filo.copy(alpha = 0.7f), style = Stroke(0.5f))
            drawPath(curva(listOf(Offset(x, arriba + 0.5f), Offset(x + corre * 0.45f, medio), Offset(x + corre, abajo - 1.5f))), lerp(cauce, Color(0xFF1E2A1A), 0.3f).copy(alpha = 0.55f), style = Stroke(0.5f))
        }
        val roca = lerp(lerp(C.ROCA, C.PIEDRA, 0.25f), C.BARRO, 0.1f)
        for ((x, y, w) in listOf(Triple(64f, 100f, 10f), Triple(130f, 104f, 8f))) {
            val base = listOf(Offset(x - w / 2f, y + w * 0.22f), Offset(x - w * 0.32f, y - w * 0.18f), Offset(x - w * 0.05f, y - w * 0.34f), Offset(x + w * 0.3f, y - w * 0.26f), Offset(x + w / 2f, y + w * 0.22f))
            drawPath(poligono(listOf(Offset(x - w * 0.55f, y + w * 0.24f), Offset(x + w * 0.62f, y + w * 0.24f), Offset(x + w * 0.4f, y + w * 0.4f), Offset(x - w * 0.4f, y + w * 0.38f))), cauce.copy(alpha = 0.7f))
            drawPath(poligono(base), v.cara(roca, V3(0f, 0.25f, -0.97f), LEJOS))
            drawPath(poligono(Offset(x - w * 0.32f, y - w * 0.18f), Offset(x - w * 0.05f, y - w * 0.34f), Offset(x + w * 0.3f, y - w * 0.26f), Offset(x + w * 0.05f, y - w * 0.06f)), v.cara(roca, V3(0f, 1f, -0.2f), LEJOS))
            val sombra = if (izq) poligono(Offset(x + w * 0.05f, y - w * 0.06f), Offset(x + w * 0.3f, y - w * 0.26f), Offset(x + w / 2f, y + w * 0.22f), Offset(x + w * 0.1f, y + w * 0.22f))
                else poligono(Offset(x - w * 0.32f, y - w * 0.18f), Offset(x + w * 0.05f, y - w * 0.06f), Offset(x - w * 0.1f, y + w * 0.22f), Offset(x - w / 2f, y + w * 0.22f))
            drawPath(sombra, v.caraEnSombra(roca, V3(if (izq) 0.8f else -0.8f, 0f, -0.6f), LEJOS))
        }
        val seto = v.cara(lerp(C.ROBLE, Color(0xFF1E2A1A), 0.3f), V3(0f, 0.2f, -1f), LEJOS)
        val hoja = v.cara(C.ROBLE, V3(v.sol.dir.x * 0.6f, 0.8f, -0.4f), LEJOS)
        for ((x, y, r) in listOf(Triple(46f, enLinea(CANTOS[0], 46f) - 1.2f, 3.4f), Triple(152f, enLinea(CANTOS[0], 152f) - 1f, 2.8f), Triple(198f, enLinea(CANTOS[1], 198f) - 1f, 3f))) {
            for ((dx, dy, k) in listOf(Triple(0f, 0f, 1f), Triple(0.95f, 0.45f, 0.8f), Triple(-0.85f, 0.5f, 0.7f))) drawCircle(seto, r * k, Offset(x + dx * r, y + dy * r))
            drawCircle(lerp(seto, hoja, 0.6f), r * 0.45f, Offset(x + v.sol.dir.x * r * 0.4f, y - r * 0.4f))
        }
    }

    /**
     * El camino: una rampa larga que sube en curva por la cara, de abajo a la derecha hasta la puerta, más ancha abajo
     * (más cerca), del color de la tierra pisada apenas más claro que el pasto, con el corte del talud debajo.
     */
    private fun DrawScope.camino(v: VistaGalia) {
        val a = Offset(252f, 161f); val c1 = Offset(222f, 152f); val c2 = Offset(174f, 104f); val b = Offset(PUERTA_X + 2f, borde(PUERTA_X) + 2f)
        val n = 16
        val eje = (0..n).map { i ->
            val t = i / n.toFloat(); val u = 1f - t
            a * (u * u * u) + c1 * (3f * u * u * t) + c2 * (3f * u * t * t) + b * (t * t * t)
        }
        val ancho = (0..n).map { i -> 4.4f - 2.8f * i / n }
        val suelo = v.cara(lerp(lerp(C.BARRO, C.PIEDRA, 0.4f), pastoDe(v), 0.3f), V3(0f, 0.9f, -0.4f), LEJOS)
        val corte = v.cara(lerp(C.BARRO, C.TIERRA_OSC, 0.3f), V3(0f, 0f, -1f), LEJOS)
        drawPath(poligono(eje.mapIndexed { i, p -> p + Offset(0f, ancho[i] * 0.4f) } + eje.reversed().mapIndexed { j, p -> p + Offset(0f, ancho[n - j] * 0.85f) }), corte)
        drawPath(poligono(eje.mapIndexed { i, p -> p + Offset(0f, -ancho[i] * 0.5f) } + eje.reversed().mapIndexed { j, p -> p + Offset(0f, ancho[n - j] * 0.4f) }), suelo)
        // Las rodadas, apenas: dos líneas más oscuras en la mitad de abajo.
        val rodada = lerp(suelo, corte, 0.35f)
        drawPath(curva(eje.take(9).map { it + Offset(0f, -0.6f) }), rodada, style = Stroke(0.4f))
    }

    /**
     * La roca bajo la muralla: un cantil gris cálido hecho de planos de anchos y altos distintos, alguno inclinado (unos de
     * cara a la izquierda, otros a la derecha, otros de frente), con juntas sueltas que no forman rejilla, el remate claro
     * arriba y el pedregal al pie. A contraluz los planos se acercan al tono del fondo: la roca en sombra es casi una sola.
     */
    private fun DrawScope.roca(v: VistaGalia) {
        val az = Azar(Semilla.de("galia", "roca"))
        val roca = lerp(lerp(C.ROCA, C.BARRO, 0.22f), C.PIEDRA, 0.2f)
        val normales = listOf(V3(-0.6f, 0.15f, -0.78f), V3(0f, 0.2f, -1f), V3(0.55f, 0.15f, -0.82f))
        // El pedregal: un talud claro con piedras sueltas.
        val pedregal = v.cara(lerp(roca, C.PAJA, 0.25f), V3(0f, 0.6f, -0.8f), LEJOS)
        val xs = (0..40).map { -6f + 200f * it / 40f }
        drawPath(poligono(xs.map { Offset(it, borde(it) + hondo(it) - 1f) } + xs.reversed().map { Offset(it, borde(it) + hondo(it) + 5.5f + 1.5f * kotlin.math.sin(it / 7f)) }), pedregal)
        repeat(46) { val x = az.entre(-4f, 192f); drawCircle(v.cara(roca, normales[az.entero(3)], LEJOS), az.entre(0.5f, 1.1f), Offset(x, borde(x) + hondo(x) + az.entre(1f, 5f))) }
        // El fondo de la roca, continuo; encima, los planos.
        val fondo = v.cara(roca, V3(0f, 0.2f, -1f), LEJOS)
        drawPath(poligono(xs.map { Offset(it, borde(it)) } + xs.reversed().map { Offset(it, borde(it) + hondo(it) * 0.97f) }),
            Brush.verticalGradient(0f to fondo, 1f to lerp(fondo, C.SOMBRA, 0.18f), startY = 66f, endY = 88f))
        val junta = lerp(v.cara(roca, V3(-0.8f, -0.2f, -0.5f), LEJOS), fondo, 0.5f * v.contraluz)
        // Cada plano, más claro arriba y más frío y oscuro abajo, donde la roca se mete bajo el saliente.
        fun plano(x: Float, x1: Float, a0: Float, a1: Float, p0: Float, p1: Float, tuerce: Float, n: V3) {
            val cc = lerp(v.cara(roca, n, LEJOS), fondo, 0.65f * v.contraluz)
            drawPath(poligono(Offset(x, a0), Offset(x1, a1), Offset(x1 + tuerce, p1), Offset(x + tuerce * 0.5f, p0)),
                Brush.verticalGradient(0f to lerp(cc, Color.White, 0.05f), 1f to lerp(cc, C.SOMBRA, 0.28f), startY = minOf(a0, a1), endY = maxOf(p0, p1)))
            // El filo de abajo, donde el plano sobresale y echa su sombrita.
            drawLine(junta.copy(alpha = 0.55f), Offset(x + tuerce * 0.5f, p0), Offset(x1 + tuerce, p1), 0.6f)
        }
        var x = -6f
        while (x < 194f) {
            val w = az.entre(4f, 14f); val x1 = minOf(x + w, 194f)
            val n = normales[az.entero(3)]
            val a0 = borde(x) + hondo(x) * az.entre(0f, 0.25f); val a1 = borde(x1) + hondo(x1) * az.entre(0f, 0.25f)
            val p0 = borde(x) + hondo(x) * az.entre(0.55f, 1.02f); val p1 = borde(x1) + hondo(x1) * az.entre(0.55f, 1.02f)
            val tuerce = az.entre(-3f, 3f)
            plano(x, x1, a0, a1, p0, p1, tuerce, n)
            // Una junta, no siempre, torcida y sin llegar de punta a punta.
            if (az.entre(0f, 1f) < 0.6f) drawLine(junta, Offset(x1, a1 + 0.8f), Offset(x1 + tuerce * 0.8f, a1 + (p1 - a1) * az.entre(0.45f, 0.9f)), 0.5f)
            x = if (x1 >= 194f) 194f else x1 - az.entre(0f, 1.8f)
        }
        // Unos planos chicos y torcidos abajo, que rompen la hilera.
        repeat(9) {
            val px = az.entre(-4f, 186f); val w = az.entre(3f, 7f)
            val a = borde(px) + hondo(px) * az.entre(0.45f, 0.7f)
            val p = borde(px) + hondo(px) * az.entre(0.85f, 1.02f)
            plano(px, px + w, a + az.entre(-1.5f, 1.5f), a + az.entre(-1.5f, 1.5f), p, p + az.entre(-1f, 1f), az.entre(-2f, 2f), normales[az.entero(3)])
        }
        drawPath(curva(xs.map { Offset(it, borde(it) + 1f) }), v.cara(lerp(roca, C.PIEDRA, 0.4f), V3(0f, 1f, -0.3f), LEJOS), style = Stroke(1f))
        // La roca del hombro, que baja un poco por el flanco.
        drawPath(poligono(listOf(Offset(191f, 77f), Offset(201f, 82.5f), Offset(206f, 92f), Offset(198f, 90f), Offset(192f, 85f))), v.cara(roca, N_FLANCO, LEJOS))
        if (v.nieve > 0.02f) drawPath(curva(xs.map { Offset(it, borde(it) + 1.5f) }), v.cara(C.NIEVE, N_ARRIBA, LEJOS).copy(alpha = v.nieve), style = Stroke(1.6f))
    }

    /** Las sombras de la ladera: las de las nubes que pasan y la de cada seto, cuesta abajo. */
    private fun DrawScope.sombras(v: VistaGalia) {
        if (v.sol.luna) return
        val nubes = when (v.clima) { Clima.DESPEJADO -> 0.6f; Clima.NUBES -> 1f; Clima.VIENTO, Clima.LLUVIA, Clima.TORMENTA, Clima.NIEVE, Clima.NIEBLA, Clima.POLVO, Clima.SIN_CLIMA -> 0f }
        val az = Azar(v.m.semilla("sombras_meseta"))
        val silueta = curva(BORDE + FLANCO.drop(1), 210f)
        capaSombra(v.r) { c ->
            clipPath(silueta) {
                val largo = (1.5f + 3f * v.sol.bajo) * (if (v.sol.dir.z > 0f) 1f else 0.6f)
                for (canto in CANTOS) drawPath(poligono(canto.map { it + Offset(0f, TALUD) } + canto.reversed().map { it + Offset(-v.sol.dir.x * 2.5f, TALUD + largo) }), c)
                if (nubes > 0f) repeat(2) { mancha(Offset(az.entre(20f, 200f), az.entre(90f, 140f)), az.entre(26f, 48f), az.entre(5f, 9f), c, 0.8f * nubes) }
            }
        }
    }

    // ---------------------------------------------------------------- Las casas

    /** Los techos de paja de las casas grandes, por encima de la muralla: cada una con su forma, su lado de luz y su sombra. */
    private fun DrawScope.casas(v: VistaGalia) {
        val izq = v.sol.dir.x < 0f
        val nevado = v.nieve > 0.02f
        val az = Azar(Semilla.de("galia", "casas"))
        for (casa in CASAS) {
            val paja = if (nevado) lerp(C.PAJA, C.NIEVE, 0.9f * v.nieve) else lerp(C.PAJA, C.PAJA_VIEJA, casa.vieja)
            val y0 = borde(casa.x) - MURO + 2.5f; val w = casa.ancho; val h = casa.alto; val x = casa.x
            fun cara(forma: Path, n: V3) = drawPath(forma, v.cara(paja, n, LEJOS))
            val caras = when (casa.forma) {
                Forma.COSTADO -> listOf(
                    poligono(Offset(x - w / 2f, y0), Offset(x + w / 2f, y0), Offset(x + w * 0.26f, y0 - h), Offset(x - w * 0.26f, y0 - h)) to V3(0f, 0.6f, -0.8f),
                    poligono(Offset(x + w / 2f, y0), Offset(x + w / 2f + 3f, y0 - 1.5f), Offset(x + w * 0.26f, y0 - h)) to V3(0.85f, 0.5f, 0.1f),
                    poligono(Offset(x - w / 2f, y0), Offset(x - w / 2f - 2f, y0 - 1.5f), Offset(x - w * 0.26f, y0 - h)) to V3(-0.85f, 0.5f, 0.1f),
                )
                Forma.TRES_CUARTOS_DOS -> listOf(
                    // El hastial de zarzo hacia la izquierda, y el faldón largo que se va hacia la derecha y atrás.
                    poligono(Offset(x - w * 0.12f, y0), Offset(x + w / 2f, y0 - 2f), Offset(x + w * 0.42f, y0 - h - 2.5f), Offset(x - w * 0.24f, y0 - h)) to V3(0.35f, 0.6f, -0.7f),
                )
                Forma.TRES_CUARTOS_CUATRO -> listOf(
                    poligono(Offset(x - w / 2f, y0 - 1f), Offset(x - w * 0.16f, y0 + 0.5f), Offset(x - w * 0.12f, y0 - h)) to V3(-0.75f, 0.55f, -0.4f),
                    poligono(Offset(x - w * 0.16f, y0 + 0.5f), Offset(x + w / 2f, y0 - 1.5f), Offset(x + w * 0.3f, y0 - h - 1.2f), Offset(x - w * 0.12f, y0 - h)) to V3(0.2f, 0.6f, -0.78f),
                )
            }
            for ((forma, n) in caras) cara(forma, n)
            // El alero: la sombra que la paja echa sobre la pared, justo encima de la muralla.
            drawLine(lerp(v.caraEnSombra(paja, V3(0f, -0.6f, -0.8f), LEJOS), C.SOMBRA, 0.35f), Offset(x - w * 0.5f, y0 - 0.2f), Offset(x + w * 0.5f, y0 - 1f), 1.6f)
            if (casa.forma == Forma.TRES_CUARTOS_DOS) {
                // El hastial: el triángulo de zarzo con el canto de la paja encima.
                val hastial = poligono(Offset(x - w / 2f, y0 + 0.5f), Offset(x - w * 0.12f, y0), Offset(x - w * 0.24f, y0 - h))
                drawPath(hastial, v.cara(if (nevado) lerp(C.ZARZO, C.NIEVE, 0.3f) else C.ZARZO, V3(-0.8f, 0.1f, -0.6f), LEJOS))
                drawLine(v.cara(C.PAJA_VIEJA, V3(-0.6f, 0.6f, -0.5f), LEJOS), Offset(x - w / 2f - 1f, y0 + 1f), Offset(x - w * 0.24f, y0 - h - 0.6f), 1.6f, StrokeCap.Round)
                drawLine(v.cara(C.PAJA_VIEJA, N_ARRIBA, LEJOS), Offset(x - w * 0.24f, y0 - h), Offset(x + w * 0.42f, y0 - h - 2.5f), 1.2f, StrokeCap.Round)
            } else {
                val cumbre = if (casa.forma == Forma.COSTADO) listOf(Offset(x - w * 0.26f, y0 - h), Offset(x + w * 0.26f, y0 - h)) else listOf(Offset(x - w * 0.12f, y0 - h), Offset(x + w * 0.3f, y0 - h - 1.2f))
                drawLine(v.cara(C.PAJA_VIEJA, N_ARRIBA, LEJOS), cumbre[0], cumbre[1], 1.3f, StrokeCap.Round)
            }
            // Las pasadas de la paja, de arriba abajo, sobre la cara grande.
            val pasada = v.cara(C.PAJA_VIEJA, V3(0f, 0.2f, -1f), LEJOS).copy(alpha = 0.45f)
            clipPath(caras.last().first) { repeat(7) { val px = x + az.entre(-w * 0.45f, w * 0.45f); drawLine(pasada, Offset(px, y0 - h), Offset(px + (px - x) * 0.25f, y0), 0.5f) } }
            // El humero: una raja oscura bajo la cumbrera, por donde sale el humo.
            if (casa.humea) drawLine(v.alumbrado(lerp(paja, Color(0xFF2E2620), 0.6f), C.PAJA, 0.8f * v.lumbres), Offset(x - 1.2f, y0 - h + 1.3f), Offset(x + 1.6f, y0 - h + 1.1f), 0.9f, StrokeCap.Round)
        }
    }

    /** El canto encendido con el sol bajo detrás o de lado: un filo de oro en la muralla, los techos y la roca de arriba. */
    private fun DrawScope.canto(v: VistaGalia) {
        val sol = v.sol
        val k = (sol.bajo * (0.45f + 0.55f * sol.delante) * sol.fuerza * 1.4f).coerceIn(0f, 1f)
        if (k <= 0.05f) return
        // Tibio con el sol aún alto; encendido de oro solo con el ocaso.
        val tibio = lerp(lerp(v.l.solColor, Color(0xFFF2DCA8), 0.5f), Color.White, 0.2f)
        val encendido = lerp(lerp(v.l.solColor, Color(0xFFFFC870), 0.5f), Color.White, 0.25f)
        val oro = lerp(tibio, encendido, v.ocaso).copy(alpha = ((1.2f + 1.2f * v.ocaso) * k).coerceAtMost(1f) * (0.55f + 0.45f * v.ocaso))
        val derecha = sol.dir.x > 0.2f
        if (derecha) {
            // Por la mañana: el flanco y la vuelta de la muralla, encendidos.
            drawPath(curva(FLANCO.take(5)), oro, style = Stroke(1.4f))
            return
        }
        val xs = (0..40).map { -6f + 198f * it / 40f }
        drawPath(curva(xs.map { Offset(it, borde(it) - MURO - 0.2f) }), oro, style = Stroke(1.3f))
        for (casa in CASAS) {
            val y0 = borde(casa.x) - MURO + 2.5f
            drawPath(curva(listOf(Offset(casa.x - casa.ancho * 0.5f, y0 - 0.5f), Offset(casa.x - casa.ancho * 0.24f, y0 - casa.alto - 0.3f), Offset(casa.x + casa.ancho * 0.26f, y0 - casa.alto - 0.6f))), oro, style = Stroke(1.2f))
        }
        // Los humos, encendidos por detrás: un velo de oro donde empiezan a subir.
        for (q in HUMOS) resplandor(q + Offset(0f, -8f), 10f, 0.45f * k * (0.3f + 0.7f * v.ocaso), Color(0xFFFFC070))
    }

    /** Los humos de las casas, que suben rectos sin viento y se tumban con él; cortos, para no meterse en la copa del roble. */
    fun DrawScope.humos(v: VistaGalia, reloj: Float) {
        if (v.clima == Clima.NIEBLA) return
        for ((i, q) in HUMOS.withIndex()) humo(v.l, q, 20f + 4f * i, 6f, reloj, v.viento, 0.15f, LEJOS, semilla = 11 + i, bocanadas = 7, fuerza = 0.85f)
    }
}
