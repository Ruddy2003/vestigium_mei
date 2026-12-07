package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.plaza
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Torre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.humo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombra
import kotlin.math.sqrt

/**
 * Los edificios de la plaza (S21): **cuatro, no más**, cada uno con su silueta y su color: a la izquierda **la casa común**
 * (la grande, de tablas grises con techo de lámina a dos aguas y su bombilla), en un tercio **la torre del agua** (el
 * tanque encalado sobre cuatro postes, el vertical que cruza la raya), a la derecha **la casa de la radio** (la de la
 * única ventana de cristal, con su antena fina a un lado) y, en la esquina de la milpa, **las trojes** (dos cuartos de
 * adobe sobre patas de piedra). Cada uno es un volumen: cara de luz, cara de sombra y sombra arrojada en la plaza.
 */
internal object EdificiosColonos {
    private val C = ColorColonos

    internal enum class Techo { DOS_AGUAS, UN_AGUA }

    /**
     * Un volumen de [x0] a [x1] y de [z0] a [z1], con paredes de [alto] metros sobre [patas] y su techo: a dos aguas con la
     * cumbrera hacia el fondo, o de un agua que cae hacia delante, [cumbre] metros más.
     */
    internal class Volumen(val x0: Float, val x1: Float, val z0: Float, val z1: Float, val alto: Float, val cumbre: Float, val techo: Techo, val pared: Color, val tejado: Color, val patas: Float = 0f) {
        val pie: Float get() = plaza((z0 + z1) / 2f)
        val base: Float get() = pie + patas
        val arriba: Float get() = base + alto
        val xm: Float get() = (x0 + x1) / 2f
        val zm: Float get() = (z0 + z1) / 2f
    }

    val CASA_COMUN = Volumen(-8.0f, -3.6f, 10.8f, 15.2f, 2.6f, 1.45f, Techo.DOS_AGUAS, lerp(C.TABLA, C.PINO, 0.15f), lerp(lerp(C.LAMINA, C.OXIDO, 0.7f), C.NEGRA, 0.2f))
    val RADIO = Volumen(6.0f, 9.0f, 14.0f, 15.8f, 2.5f, 0.45f, Techo.UN_AGUA, lerp(C.LAMINA, C.CAL, 0.3f), lerp(C.LAMINA, C.OXIDO, 0.25f))
    val TROJES = Volumen(6.9f, 9.5f, 10.2f, 11.8f, 2.1f, 0.55f, Techo.DOS_AGUAS, C.ADOBE, lerp(C.LAMINA, C.TABLA, 0.4f), patas = 0.6f)

    /** La torre del agua: el centro de sus cuatro postes (x, z), lo alto de los postes y el radio del tanque. */
    val TORRE = Offset(-3.6f, 16.4f)
    const val POSTES = 5.8f
    const val TANQUE = 1.0f
    const val TANQUE_ALTO = 2.1f

    /** La antena de la casa de la radio: su pie en el techo (x, z) y lo alto. */
    val ANTENA = Offset(8.7f, 15.5f)
    const val ANTENA_ALTO = 6.5f

    private fun lejos(z: Float) = CamaraColonos.lejos(z)

    // ---------------------------------------------------------------- Los volúmenes

    /** Los puntos de arriba de un volumen (las esquinas del alero y la cumbrera), para su sombra. */
    private fun cima(b: Volumen): List<V3> = when (b.techo) {
        Techo.DOS_AGUAS -> listOf(V3(b.x0, b.arriba, b.z0), V3(b.x1, b.arriba, b.z0), V3(b.x0, b.arriba, b.z1), V3(b.x1, b.arriba, b.z1), V3(b.xm, b.arriba + b.cumbre, b.z0), V3(b.xm, b.arriba + b.cumbre, b.z1))
        Techo.UN_AGUA -> listOf(V3(b.x0, b.arriba, b.z0), V3(b.x1, b.arriba, b.z0), V3(b.x0, b.arriba + b.cumbre, b.z1), V3(b.x1, b.arriba + b.cumbre, b.z1))
    }

    private fun DrawScope.sombraDe(v: MiradaColonos, b: Volumen, c: Color) {
        val pie = b.pie + v.nieveAlta
        val base = listOf(V3(b.x0, pie, b.z0), V3(b.x1, pie, b.z0), V3(b.x1, pie, b.z1), V3(b.x0, pie, b.z1))
        val puntos = base.map { p(it) } + cima(b).map { val q = v.sol.cae(it, pie); p(q.x, v.piso(q.z), q.z) }
        sombra(poligono(envolvente(puntos)), c)
    }

    /** Las sombras de los edificios y de la torre en la plaza (van en la capa de [ClaroColonos.sombras]). */
    fun DrawScope.sombras(v: MiradaColonos, c: Color) {
        for (b in hoy(v)) sombraDe(v, b, c)
        if (v.torre != Torre.NADA) {
            val g = v.piso(TORRE.y); val alto = if (v.torre == Torre.TERMINADA) POSTES + TANQUE_ALTO else POSTES * (0.4f + 0.6f * EscenaColonos.obraDeLaTorre(v.m))
            for (dx in listOf(-0.75f, 0.75f)) for (dz in listOf(-0.75f, 0.75f)) {
                val a = V3(TORRE.x + dx, g, TORRE.y + dz); val q = v.sol.cae(V3(a.x, g - v.nieveAlta + POSTES, a.z), g)
                drawLine(c, p(a), p(q.x, v.piso(q.z), q.z), 2f)
            }
            if (v.torre == Torre.TERMINADA) {
                val n = 10
                val puntos = (0 until n).flatMap { i -> val t = i * 6.283f / n; listOf(POSTES, POSTES + TANQUE_ALTO).map { h -> val q = v.sol.cae(V3(TORRE.x + TANQUE * kotlin.math.cos(t), g - v.nieveAlta + h, TORRE.y + TANQUE * kotlin.math.sin(t)), g); p(q.x, v.piso(q.z), q.z) } }
                sombra(poligono(envolvente(puntos)), c)
            }
        }
    }

    /** Los edificios de hoy (en el encierro, enterrados hasta media pared: lomas blancas). */
    private fun hoy(v: MiradaColonos): List<Volumen> = listOf(CASA_COMUN, RADIO, TROJES)

    /** Los edificios y la torre, de lo lejano a lo cercano. */
    fun DrawScope.edificios(v: MiradaColonos) {
        torre(v); ventisquero(v, TORRE.x - 1.1f, TORRE.x + 1.1f, TORRE.y - 1.1f, TORRE.y + 1.1f)
        volumen(v, RADIO); radio(v); ventisquero(v, RADIO)
        volumen(v, CASA_COMUN); casaComun(v); ventisquero(v, CASA_COMUN)
        volumen(v, TROJES); trojes(v); ventisquero(v, TROJES)
    }

    /** En el encierro, lo que se mueve: el hilo de humo de la casa común y el de la radio, lo único vivo del pueblo. */
    fun DrawScope.humos(v: MiradaColonos, reloj: Float) {
        if (!v.encierro) return
        for ((b, semilla) in listOf(CASA_COMUN to 11, RADIO to 12)) {
            val z = b.zm + 0.6f; val alto = if (b.techo == Techo.DOS_AGUAS) b.arriba + b.cumbre * 0.8f else b.arriba + b.cumbre * 0.7f
            val pie = p(b.xm + 0.5f, alto + 0.5f, z); val k = CamaraColonos.k(z)
            humo(v.l, pie, 3.2f * k, 0.3f * k, reloj, viento = 0.5f, oscuro = 0.08f, lejos = lejos(z), semilla = semilla, bocanadas = 6, fuerza = 0.45f)
        }
    }

    private fun DrawScope.ventisquero(v: MiradaColonos, b: Volumen) = ventisquero(v, b.x0 - 0.25f, b.x1 + 0.25f, b.z0 - 0.25f, b.z1 + 0.25f)

    /**
     * En el encierro, la nieve amontonada contra un edificio: tapa hasta un poco más que el piso de nieve (los ventisqueros
     * suben contra las paredes) por las caras que se ven, con su lomo al sol y su falda del color de la plaza.
     */
    private fun DrawScope.ventisquero(v: MiradaColonos, x0: Float, x1: Float, z0: Float, z1: Float) {
        if (!v.encierro) return
        val nieve = v.cara(C.NIEVE, V3(0f, 1f, 0f), lejos(z0)); val falda = v.cara(C.NIEVE, V3(0f, 0.5f, -0.8f), lejos(z0))
        // Las aristas que se ven: la de delante y la del lado que da a quien mira.
        val xLado = if (x1 < 0f) x1 else if (x0 > 0f) x0 else null
        val borde = ArrayList<V3>()
        if (xLado != null && xLado == x0) { var z = z1; while (z > z0) { borde += V3(x0, 0f, z); z -= 0.5f } }
        var x = x0; while (x <= x1 + 0.01f) { borde += V3(x, 0f, z0); x += 0.5f }
        if (xLado != null && xLado == x1) { var z = z0 + 0.5f; while (z <= z1 + 0.01f) { borde += V3(x1, 0f, z); z += 0.5f } }
        val arriba = borde.mapIndexed { i, q -> p(q.x, v.piso(q.z) + 0.3f + 0.16f * kotlin.math.sin(i * 1.7f), q.z) }
        val abajo = borde.reversed().map { q -> p(q.x, v.piso(q.z - 0.5f) - 0.05f, q.z - 0.5f) }
        drawPath(poligono(arriba + abajo), Brush.verticalGradient(listOf(lerp(nieve, Color.White, 0.06f), falda), arriba.minOf { it.y }, abajo.maxOf { it.y }))
    }

    /** Si el punto (x, y, z) está en la sombra de la casa de Ruth. */
    private fun enSombra(v: MiradaColonos, x: Float, y: Float, z: Float): Boolean = v.tarde && y < CamaraColonos.sombraDeLaCasa(x, z, v.sol)

    /** Una cara plana: si mira a quien mira, se pinta con su luz, y la parte que tapa la sombra de la casa, en sombra. */
    private fun DrawScope.cara(v: MiradaColonos, puntos: List<V3>, n: V3, propio: Color, lumbre: Float, oscura: Boolean = false) {
        if (!seVeColonos(puntos[0], n)) return
        val zm = puntos.map { it.z }.average().toFloat()
        val color = v.cara(propio, n, lejos(zm), lumbre)
        val forma = trazoColonos(puntos)
        val ys = puntos.map { p(it).y }
        val arriba = ys.min(); val abajo = ys.max()
        drawPath(forma, if (oscura) Brush.verticalGradient(listOf(color, color), arriba, abajo) else Brush.verticalGradient(0f to lerp(color, Color.White, 0.03f), 0.75f to color, 1f to lerp(color, C.NEGRA, 0.16f), startY = arriba, endY = abajo))
        if (!v.tarde) return
        // La parte en la sombra de la casa: de cada esquina, lo que queda por debajo de su línea.
        val sombra = v.caraEnSombra(propio, n, lejos(zm), lumbre)
        val tapadas = puntos.count { enSombra(v, it.x, it.y, it.z) }
        if (tapadas == puntos.size) drawPath(forma, sombra)
        else if (tapadas > 0 && n.y == 0f) {
            // Una pared: el corte va por la línea de la sombra en cada columna.
            val pies = puntos.filter { q -> puntos.any { it.x == q.x && it.z == q.z && it.y > q.y } }
            if (pies.size >= 2) {
                val a = pies.first(); val b = pies.last()
                val ha = CamaraColonos.sombraDeLaCasa(a.x, a.z, v.sol).coerceIn(a.y, a.y + 9f); val hb = CamaraColonos.sombraDeLaCasa(b.x, b.z, v.sol).coerceIn(b.y, b.y + 9f)
                clipPath(forma) { drawPath(poligono(p(a), p(b), p(b.x, hb, b.z), p(a.x, ha, a.z)), sombra) }
            }
        }
    }

    /** Un volumen entero: sus paredes, su hastial y su techo, con lo que mira a quien mira. */
    private fun DrawScope.volumen(v: MiradaColonos, b: Volumen) {
        val lumbre = v.lumbreEn(b.xm, b.z0) * 0.8f
        // En el encierro las paredes salen de la nieve, no de la tierra: lo de abajo queda enterrado.
        val g = maxOf(b.base, b.pie + v.nieveAlta); val t = b.arriba
        if (b.patas > v.nieveAlta) patas(v, b)
        // Las paredes: la de delante (con el hastial si es a dos aguas) y la del lado que se ve.
        val frente = when (b.techo) {
            Techo.DOS_AGUAS -> listOf(V3(b.x0, g, b.z0), V3(b.x1, g, b.z0), V3(b.x1, t, b.z0), V3(b.xm, t + b.cumbre, b.z0), V3(b.x0, t, b.z0))
            Techo.UN_AGUA -> listOf(V3(b.x0, g, b.z0), V3(b.x1, g, b.z0), V3(b.x1, t, b.z0), V3(b.x0, t, b.z0))
        }
        val alto1 = if (b.techo == Techo.UN_AGUA) t + b.cumbre else t
        cara(v, frente, V3(0f, 0f, -1f), b.pared, lumbre)
        cara(v, listOf(V3(b.x0, g, b.z1), V3(b.x0, g, b.z0), V3(b.x0, t, b.z0), V3(b.x0, alto1, b.z1)), V3(-1f, 0f, 0f), b.pared, lumbre * 0.6f)
        cara(v, listOf(V3(b.x1, g, b.z0), V3(b.x1, g, b.z1), V3(b.x1, alto1, b.z1), V3(b.x1, t, b.z0)), V3(1f, 0f, 0f), b.pared, lumbre * 0.6f)
        // El techo, con su vuelo.
        val a = 0.3f
        when (b.techo) {
            Techo.DOS_AGUAS -> {
                val media = (b.x1 - b.x0) / 2f + a; val caida = b.cumbre + a * b.cumbre / ((b.x1 - b.x0) / 2f)
                val largo = sqrt(media * media + caida * caida)
                val izq = listOf(V3(b.x0 - a, t + b.cumbre - caida, b.z1 + a), V3(b.x0 - a, t + b.cumbre - caida, b.z0 - a), V3(b.xm, t + b.cumbre, b.z0 - a), V3(b.xm, t + b.cumbre, b.z1 + a))
                val der = listOf(V3(b.xm, t + b.cumbre, b.z1 + a), V3(b.xm, t + b.cumbre, b.z0 - a), V3(b.x1 + a, t + b.cumbre - caida, b.z0 - a), V3(b.x1 + a, t + b.cumbre - caida, b.z1 + a))
                val nIzq = V3(-caida / largo, media / largo, 0f); val nDer = V3(caida / largo, media / largo, 0f)
                val lejosPrimero = if (b.xm < 0f) listOf(izq to nIzq, der to nDer) else listOf(der to nDer, izq to nIzq)
                for ((q, n) in lejosPrimero) cara(v, q, n, b.tejado, lumbre * 0.3f)
                // El canto del alero de delante, con luz.
                drawLine(v.cara(b.tejado, V3(0f, 0.3f, -1f), lejos(b.z0)), p(b.x0 - a, t + b.cumbre - caida, b.z0 - a), p(b.xm, t + b.cumbre, b.z0 - a), 1f)
                drawLine(v.cara(b.tejado, V3(0f, 0.3f, -1f), lejos(b.z0)), p(b.xm, t + b.cumbre, b.z0 - a), p(b.x1 + a, t + b.cumbre - caida, b.z0 - a), 1f)
            }
            Techo.UN_AGUA -> {
                val dz = b.z1 - b.z0 + 2f * a; val dy = b.cumbre * dz / (b.z1 - b.z0); val largo = sqrt(dz * dz + dy * dy)
                val q = listOf(V3(b.x0 - a, t - b.cumbre * a / (b.z1 - b.z0), b.z0 - a), V3(b.x1 + a, t - b.cumbre * a / (b.z1 - b.z0), b.z0 - a), V3(b.x1 + a, t + b.cumbre + b.cumbre * a / (b.z1 - b.z0), b.z1 + a), V3(b.x0 - a, t + b.cumbre + b.cumbre * a / (b.z1 - b.z0), b.z1 + a))
                cara(v, q, V3(0f, dz / largo, -dy / largo), b.tejado, lumbre * 0.3f)
                drawLine(v.cara(b.tejado, V3(0f, 0.2f, -1f), lejos(b.z0)), p(q[0]), p(q[1]), 1f)
            }
        }
        if (v.nieve > 0.25f) nieveEnElTecho(v, b)
    }

    /** Las patas de piedra de las trojes y, entre ellas, el hueco en sombra. */
    private fun DrawScope.patas(v: MiradaColonos, b: Volumen) {
        val g = b.pie
        drawPath(trazoColonos(listOf(V3(b.x0, g, b.z0), V3(b.x1, g, b.z0), V3(b.x1, b.base, b.z0), V3(b.x0, b.base, b.z0))), lerp(v.cara(C.NEGRA, V3(0f, 0f, -1f), lejos(b.z0)), Color.Black, 0.2f))
        val piedra = v.cara(C.PIEDRA, V3(0f, 0f, -1f), lejos(b.z0))
        for (x in listOf(b.x0, b.xm - 0.15f, b.x1 - 0.3f)) drawPath(trazoColonos(listOf(V3(x, g, b.z0), V3(x + 0.3f, g, b.z0), V3(x + 0.3f, b.base, b.z0), V3(x, b.base, b.z0))), piedra)
    }

    private fun DrawScope.nieveEnElTecho(v: MiradaColonos, b: Volumen) {
        val blanca = v.cara(C.NIEVE, V3(0f, 1f, 0f), lejos(b.z0)).copy(alpha = (v.nieve * 1.1f).coerceIn(0f, 1f))
        val t = b.arriba
        when (b.techo) {
            Techo.DOS_AGUAS -> drawPath(trazoColonos(listOf(V3(b.x0 - 0.3f, t - 0.1f, b.z0 - 0.3f), V3(b.xm, t + b.cumbre + 0.08f, b.z0 - 0.3f), V3(b.x1 + 0.3f, t - 0.1f, b.z0 - 0.3f), V3(b.x1 + 0.3f, t - 0.1f, b.z1), V3(b.xm, t + b.cumbre + 0.08f, b.z1), V3(b.x0 - 0.3f, t - 0.1f, b.z1))), blanca)
            Techo.UN_AGUA -> drawPath(trazoColonos(listOf(V3(b.x0 - 0.3f, t + 0.05f, b.z0 - 0.3f), V3(b.x1 + 0.3f, t + 0.05f, b.z0 - 0.3f), V3(b.x1 + 0.3f, t + b.cumbre + 0.1f, b.z1), V3(b.x0 - 0.3f, t + b.cumbre + 0.1f, b.z1))), blanca)
        }
    }

    // ---------------------------------------------------------------- Lo de cada uno

    /** Un hueco (puerta o ventana) en la pared de delante: oscuro por dentro, con su jamba con luz del lado del sol. */
    private fun DrawScope.hueco(v: MiradaColonos, b: Volumen, x0: Float, x1: Float, y0: Float, y1: Float, dentro: Color, lado: Boolean = false) {
        val g = b.base
        // Lo que la nieve del encierro deja ver del hueco (si deja algo).
        val ya = maxOf(g + y0, b.pie + v.nieveAlta); val yb = g + y1
        if (yb < ya + 0.15f) return
        val q = if (!lado) listOf(V3(x0, ya, b.z0), V3(x1, ya, b.z0), V3(x1, yb, b.z0), V3(x0, yb, b.z0))
        else listOf(V3(b.x1, ya, x0), V3(b.x1, ya, x1), V3(b.x1, yb, x1), V3(b.x1, yb, x0))
        drawPath(trazoColonos(q), dentro)
        val jamba = v.cara(b.pared, if (lado) V3(0f, 0f, -1f) else V3(1f, 0f, 0f), lejos(b.z0))
        drawLine(lerp(jamba, Color.White, 0.1f), p(q[0]), p(q[3]), 1f)
        drawLine(lerp(jamba, C.NEGRA, 0.35f), p(q[3]), p(q[2]), 1.1f)
    }

    private fun adentro(v: MiradaColonos, b: Volumen): Color = lerp(v.cara(b.pared, V3(0f, 0f, -1f), lejos(b.z0)), Color(0xFF1A1416), 0.62f)

    /** La casa común: la puerta grande en su costado de la plaza, una ventana con postigo y la bombilla de la plaza en su esquina. */
    private fun DrawScope.casaComun(v: MiradaColonos) {
        val b = CASA_COMUN
        hueco(v, b, 11.8f, 12.9f, 0f, 2.0f, adentro(v, b), lado = true)
        hueco(v, b, 13.7f, 14.5f, 1.0f, 1.75f, adentro(v, b), lado = true)
        hueco(v, b, -6.6f, -5.6f, 1.1f, 1.8f, adentro(v, b))
        if (HorasColonos.Bombilla.PLAZA in v.bombillas || HorasColonos.Bombilla.COMUN in v.bombillas) {
            val foco = p(b.x1 + 0.15f, b.arriba - 0.2f, b.z0 + 0.15f); val k = CamaraColonos.k(b.z0)
            resplandor(foco + Offset(0f, 0.6f * k), 3f * k, 0.9f * v.noche, C.BOMBILLA)
            drawCircle(C.BOMBILLA, 0.1f * k, foco)
        }
    }

    /** La casa de la radio: la única ventana de cristal (encendida de noche), su puerta, su bombilla y su antena fina. */
    private fun DrawScope.radio(v: MiradaColonos) {
        val b = RADIO; val k = CamaraColonos.k(b.z0)
        hueco(v, b, 6.35f, 7.15f, 0f, 1.95f, adentro(v, b))
        val encendida = HorasColonos.Bombilla.RADIO in v.bombillas && !v.asedio
        val cristal = if (encendida) lerp(C.BOMBILLA, Color.White, 0.2f) else lerp(v.cara(lerp(C.AZUL, C.LUNA, 0.5f), V3(0f, 0f, -1f), lejos(b.z0)), v.l.alto, 0.25f)
        hueco(v, b, 7.6f, 8.6f, 1.0f, 1.8f, cristal)
        if (encendida) {
            resplandor(p(8.1f, b.base + 1.4f, b.z0), 2.2f * k, 0.8f * v.noche, C.BOMBILLA)
            val foco = p(6.2f, b.base + 2.25f, b.z0 - 0.1f)
            resplandor(foco + Offset(0f, 0.5f * k), 2.5f * k, 0.85f * v.noche, C.BOMBILLA)
            drawCircle(C.BOMBILLA, 0.1f * k, foco)
        }
        antena(v)
    }

    /** La antena: un mástil fino con dos travesaños, que se queda con la última luz del día. */
    private fun DrawScope.antena(v: MiradaColonos) {
        val b = RADIO; val pie = V3(ANTENA.x, b.arriba + b.cumbre * ((ANTENA.y - b.z0) / (b.z1 - b.z0)), ANTENA.y)
        val cima = pie + V3(0f, ANTENA_ALTO, 0f)
        val lit = !enSombra(v, cima.x, cima.y, cima.z)
        val palo = v.cara(lerp(C.LAMINA, C.NEGRA, 0.3f), V3(-1f, 0f, -0.3f), lejos(ANTENA.y))
        drawLine(palo, p(pie), p(cima), 1.1f)
        for (h in listOf(0.78f, 0.92f)) { val c = p(pie + V3(0f, ANTENA_ALTO * h, 0f)); drawLine(palo, c + Offset(-4f * (1.1f - h), 0f), c + Offset(4f * (1.1f - h), 0f), 0.8f) }
        if (v.tarde && lit) drawLine(lerp(v.l.solColor, Color.White, 0.3f).copy(alpha = 0.8f * v.sol.fuerza), p(pie + V3(0f, ANTENA_ALTO * 0.75f, 0f)), p(cima), 1.1f)
    }

    /** Las trojes: dos cuartos de adobe, con la raya que los separa y la puerta alta de cada uno. */
    private fun DrawScope.trojes(v: MiradaColonos) {
        val b = TROJES
        drawLine(lerp(v.cara(b.pared, V3(0f, 0f, -1f), lejos(b.z0)), C.NEGRA, 0.3f), p(b.xm, maxOf(b.base, b.pie + v.nieveAlta), b.z0), p(b.xm, b.arriba, b.z0), 1f)
        hueco(v, b, b.x0 + 0.35f, b.x0 + 0.95f, 0.15f, 1.75f, adentro(v, b))
        hueco(v, b, b.xm + 0.35f, b.xm + 0.95f, 0.15f, 1.75f, adentro(v, b))
    }

    // ---------------------------------------------------------------- La torre del agua

    /**
     * La torre del agua, desde el 1 ago 2028: los cuatro postes con sus cruces y, terminada (25 oct 2028), el tanque viejo
     * pintado con cal, redondo, con su luz y su sombra; a medias, el tanque sin encalar a la altura a la que va la obra.
     */
    private fun DrawScope.torre(v: MiradaColonos) {
        if (v.torre == Torre.NADA) return
        val g = plaza(TORRE.y); val obra = if (v.torre == Torre.TERMINADA) 1f else EscenaColonos.obraDeLaTorre(v.m)
        val alto = POSTES * (0.45f + 0.55f * obra)
        val madera = lerp(C.TABLA, C.NEGRA, 0.3f)
        val lejos = lejos(TORRE.y)
        val luz = v.cara(madera, V3(0.7f, 0f, -0.7f), lejos); val sombra = v.cara(madera, V3(-0.7f, 0f, -0.7f), lejos)
        val esquinas = listOf(V3(-0.75f, 0f, 0.75f), V3(0.75f, 0f, 0.75f), V3(-0.75f, 0f, -0.75f), V3(0.75f, 0f, -0.75f))
        for ((i, e) in esquinas.withIndex()) {
            val a = V3(TORRE.x + e.x, g + v.nieveAlta, TORRE.y + e.z); val b = V3(TORRE.x + e.x * 0.8f, g + alto, TORRE.y + e.z * 0.8f)
            val c = if (enSombra(v, b.x, b.y, b.z)) v.caraEnSombra(madera, V3(0f, 0f, -1f), lejos) else if (e.x > 0f) luz else sombra
            drawLine(if (i < 2) lerp(c, C.NEGRA, 0.2f) else c, p(a), p(b), 2.4f)
        }
        // Las cruces de delante.
        for (h in listOf(0.3f, 0.62f)) {
            val y0 = g + alto * h; val y1 = g + alto * (h + 0.3f)
            drawLine(sombra, p(TORRE.x - 0.7f, y0, TORRE.y - 0.7f), p(TORRE.x + 0.7f, y1, TORRE.y - 0.7f), 1f)
            drawLine(sombra, p(TORRE.x + 0.7f, y0, TORRE.y - 0.7f), p(TORRE.x - 0.7f, y1, TORRE.y - 0.7f), 1f)
        }
        // La plataforma y el tanque.
        drawPath(trazoColonos(listOf(V3(TORRE.x - 1.1f, g + alto, TORRE.y - 1.1f), V3(TORRE.x + 1.1f, g + alto, TORRE.y - 1.1f), V3(TORRE.x + 1.1f, g + alto + 0.15f, TORRE.y - 1.1f), V3(TORRE.x - 1.1f, g + alto + 0.15f, TORRE.y - 1.1f))), luz)
        if (obra < 0.55f) return
        val cal = if (v.torre == Torre.TERMINADA) C.CAL else lerp(C.LAMINA, C.OXIDO, 0.4f)
        val y0 = g + alto + 0.15f; val y1 = y0 + TANQUE_ALTO * (if (v.torre == Torre.TERMINADA) 1f else ((obra - 0.55f) / 0.45f).coerceIn(0.3f, 1f))
        val izq = p(TORRE.x - TANQUE, y0, TORRE.y); val der = p(TORRE.x + TANQUE, y0, TORRE.y)
        val izqA = p(TORRE.x - TANQUE, y1, TORRE.y); val derA = p(TORRE.x + TANQUE, y1, TORRE.y)
        val tapa = p(TORRE.x, y1 + 0.45f, TORRE.y)
        val cuerpo = poligono(izqA, derA, der, izq)
        val enS = enSombra(v, TORRE.x, y0 + 0.3f, TORRE.y)
        val claro = if (enS) v.caraEnSombra(cal, V3(0f, 0f, -1f), lejos) else v.cara(cal, V3(0.8f, 0f, -0.6f), lejos)
        val medio = if (enS) claro else v.cara(cal, V3(0f, 0f, -1f), lejos)
        val oscuro = v.cara(cal, V3(-0.9f, 0f, -0.4f), lejos)
        val luzALaDerecha = v.sol.dir.x >= 0f
        drawPath(cuerpo, Brush.horizontalGradient(0f to (if (luzALaDerecha) oscuro else claro), 0.5f to medio, 1f to (if (luzALaDerecha) claro else oscuro), startX = izq.x, endX = der.x))
        // El borde de abajo, redondo, y la tapa cónica.
        val k = CamaraColonos.k(TORRE.y)
        drawOval(lerp(medio, C.NEGRA, 0.2f), Offset(izq.x, izq.y - 0.12f * k), androidx.compose.ui.geometry.Size(der.x - izq.x, 0.24f * k))
        drawPath(poligono(izqA, derA, tapa), v.cara(lerp(cal, C.LAMINA, 0.4f), V3(0f, 1f, -0.4f), lejos))
        if (v.nieve > 0.3f) drawPath(poligono(izqA, derA, tapa), v.cara(C.NIEVE, V3(0f, 1f, 0f), lejos).copy(alpha = v.nieve))
    }
}
