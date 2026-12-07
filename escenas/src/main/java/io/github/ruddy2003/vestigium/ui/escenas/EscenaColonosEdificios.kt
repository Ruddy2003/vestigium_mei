package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.plaza
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Torre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.humo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombra
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla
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

    /** La casa común: tablas grises, techo de lámina a dos aguas con óxido. */
    val CASA_COMUN = Volumen(-6.6f, -3.7f, 8.0f, 10.2f, 2.3f, 1.1f, Techo.DOS_AGUAS, lerp(lerp(C.TABLA, C.LAMINA, 0.4f), C.CAL, 0.12f), lerp(lerp(C.LAMINA, C.OXIDO, 0.7f), C.NEGRA, 0.2f))
    /** La casa de la radio: madera rojiza y cálida, más oscura que el adobe de las trojes, techo de un agua de lámina gris. */
    val RADIO = Volumen(2.15f, 3.95f, 9.35f, 10.25f, 2.3f, 0.35f, Techo.UN_AGUA, lerp(lerp(C.TABLA, C.OXIDO, 0.45f), C.NEGRA, 0.12f), lerp(C.LAMINA, C.AZUL, 0.15f))
    /**
     * Las trojes: **dos cuartos de adobe** (barro con paja, de aristas romas y techo plano de barro sobre vigas), cada uno
     * sobre sus patas de piedra, sin ventanas: una puertecilla alta con su tranca y una escalera de mano para subir a ella.
     */
    private val ADOBE_TROJES = lerp(C.ADOBE, C.TIERRA, 0.2f)
    private val TECHO_TROJES = lerp(C.ADOBE, C.NEGRA, 0.18f)
    val TROJE_A = Volumen(4.45f, 5.4f, 8.95f, 9.85f, 1.5f, 0f, Techo.UN_AGUA, ADOBE_TROJES, TECHO_TROJES, patas = 0.75f)
    val TROJE_B = Volumen(5.6f, 6.55f, 9.05f, 9.95f, 1.5f, 0f, Techo.UN_AGUA, ADOBE_TROJES, TECHO_TROJES, patas = 0.75f)
    private val TROJES = listOf(TROJE_A, TROJE_B)

    /**
     * La torre del agua: el centro de sus cuatro postes (x, z), lo que se abren de él, lo alto de los postes y el radio del
     * tanque. En el tercio de la izquierda, entre la casa común y las puertas de coche del muro, sin taparlas.
     */
    val TORRE = Offset(-2.75f, 10.0f)
    const val PATA = 0.55f
    const val POSTES = 4.2f
    const val TANQUE = 0.75f
    const val TANQUE_ALTO = 1.5f

    /**
     * El poste de la campana (la bombona): su pie (x, z) y lo alto. Es el de la esquina de delante a la izquierda de la
     * torre: la torre se levantó alrededor de él, y desde entonces la bombona cuelga de su brazo, en la torre.
     */
    val POSTE = Offset(TORRE.x - PATA, TORRE.y - PATA)
    const val POSTE_ALTO = 4.3f

    /** La antena de la casa de la radio: su pie en el techo (x, z) y lo alto. */
    val ANTENA = Offset(3.75f, 10.1f)
    const val ANTENA_ALTO = 5.5f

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
        val puntos = base.map { p(it) } + cima(b).map { val q = v.sol.caeCorta(it, pie); p(q.x, v.piso(q.z), q.z) }
        sombra(poligono(envolvente(puntos)), c)
    }

    /** Las sombras de los edificios y de la torre en la plaza (van en la capa de [ClaroColonos.sombras]). */
    fun DrawScope.sombras(v: MiradaColonos, c: Color) {
        for (b in listOf(CASA_COMUN, RADIO)) sombraDe(v, b, c)
        for (b in TROJES) sombraDeTroje(v, b, c)
        if (v.torre == Torre.NADA) {
            val g = v.piso(POSTE.y); val q = v.sol.caeCorta(V3(POSTE.x, g - v.nieveAlta + POSTE_ALTO, POSTE.y), g)
            drawLine(c, p(POSTE.x, g, POSTE.y), p(q.x, v.piso(q.z), q.z), 2.4f)
        }
        if (v.torre != Torre.NADA) {
            val g = v.piso(TORRE.y); val alto = if (v.torre == Torre.TERMINADA) POSTES + TANQUE_ALTO else POSTES * (0.4f + 0.6f * EscenaColonos.obraDeLaTorre(v.m))
            for (dx in listOf(-PATA, PATA)) for (dz in listOf(-PATA, PATA)) {
                val a = V3(TORRE.x + dx, g, TORRE.y + dz); val q = v.sol.caeCorta(V3(a.x, g - v.nieveAlta + POSTES, a.z), g)
                drawLine(c, p(a), p(q.x, v.piso(q.z), q.z), 2f)
            }
            if (v.torre == Torre.TERMINADA) {
                val n = 10
                val puntos = (0 until n).flatMap { i -> val t = i * 6.283f / n; listOf(POSTES, POSTES + TANQUE_ALTO).map { h -> val q = v.sol.caeCorta(V3(TORRE.x + TANQUE * kotlin.math.cos(t), g - v.nieveAlta + h, TORRE.y + TANQUE * kotlin.math.sin(t)), g); p(q.x, v.piso(q.z), q.z) } }
                sombra(poligono(envolvente(puntos)), c)
            }
        }
    }

    /**
     * La sombra de una troje: la del cuarto, levantado sobre sus patas (entre el suelo y la sombra del cuarto pasa la luz
     * cuando el sol está bajo), y la de cada pata.
     */
    private fun DrawScope.sombraDeTroje(v: MiradaColonos, b: Volumen, c: Color) {
        val g = b.pie + v.nieveAlta
        val cuerpo = listOf(b.x0, b.x1).flatMap { x -> listOf(b.z0, b.z1).flatMap { z -> listOf(b.base, b.arriba + 0.12f).map { y -> v.sol.caeCorta(V3(x, y, z), g, 1.5f) } } }
        sombra(poligono(envolvente(cuerpo.map { p(it.x, v.piso(it.z), it.z) })), c)
        for (q in patasDe(b)) {
            val a = v.sol.caeCorta(V3(q.x, b.base, q.y), g, 1.5f)
            drawLine(c, p(q.x, g, q.y), p(a.x, v.piso(a.z), a.z), 0.22f * CamaraColonos.k(q.y))
        }
    }

    /** Dónde pisan las patas de una troje (x, z): una en cada esquina, las dos de delante primero. */
    private fun patasDe(b: Volumen): List<Offset> = listOf(Offset(b.x0 + 0.15f, b.z0 + 0.13f), Offset(b.x1 - 0.15f, b.z0 + 0.13f), Offset(b.x0 + 0.15f, b.z1 - 0.13f), Offset(b.x1 - 0.15f, b.z1 - 0.13f))

    /** Los edificios y la torre, de lo lejano a lo cercano. */
    fun DrawScope.edificios(v: MiradaColonos) {
        torre(v); ventisquero(v, TORRE.x - 1.1f, TORRE.x + 1.1f, TORRE.y - 1.1f, TORRE.y + 1.1f)
        poste(v)
        volumen(v, RADIO); radio(v); ventisquero(v, RADIO)
        volumen(v, CASA_COMUN); casaComun(v); ventisquero(v, CASA_COMUN)
        for (b in listOf(TROJE_B, TROJE_A)) { troje(v, b); ventisquero(v, b) }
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
     * En el encierro, la nieve que el viento amontona contra un edificio, **lisa y con volumen**: sube medio metro contra la
     * pared de delante (la que se ve) y baja en rampa hasta el piso de nieve, un metro más acá, donde se funde con la plaza.
     * La rampa toma la luz de su cara (al sol o en sombra azul) y, contra la pared, la nieve queda en la sombra del rincón.
     */
    private fun DrawScope.ventisquero(v: MiradaColonos, x0: Float, x1: Float, z0: Float, z1: Float) {
        if (!v.encierro) return
        val suelo = ClaroColonos.luzDelSuelo(v)
        val rampa = lerp(suelo, v.cara(C.NIEVE, V3(0f, 0.55f, -0.85f), lejos(z0)), 0.3f)
        val rincon = lerp(rampa, lerp(C.NIEVE_SOMBRA, CamaraColonos.SOMBRA, 0.3f), 0.5f)
        val n = ((x1 - x0) / 0.25f).toInt().coerceAtLeast(2)
        val arriba = (0..n).map { i -> val x = x0 + (x1 - x0) * i / n; val f = i / n.toFloat(); p(x, v.piso(z0) + 0.22f + 0.12f * kotlin.math.sin(f * 3.1416f) + 0.04f * kotlin.math.sin(x * 1.1f), z0) }
        val abajo = (n downTo 0).map { i -> val x = x0 - 0.25f + (x1 - x0 + 0.5f) * i / n; p(x, v.piso(z0 - 0.75f), z0 - 0.75f) }
        val forma = Path().apply {
            moveTo(abajo.last().x, abajo.last().y)
            for (q in arriba) lineTo(q.x, q.y)
            for (q in abajo) lineTo(q.x, q.y)
            close()
        }
        val y0 = arriba.minOf { it.y }; val y1 = abajo.maxOf { it.y }
        drawPath(forma, Brush.verticalGradient(0f to rincon, 0.16f to lerp(rampa, Color.White, 0.05f), 0.55f to rampa, 1f to suelo.copy(alpha = 0f), startY = y0, endY = y1))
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
        val lumbre = lumbreEnCara(v, b.xm, b.z0, V3(0f, 0f, -1f))
        // En el encierro las paredes salen de la nieve, no de la tierra: lo de abajo queda enterrado.
        val g = maxOf(b.base, b.pie + v.nieveAlta); val t = b.arriba
        // Las paredes: la de delante (con el hastial si es a dos aguas) y la del lado que se ve.
        val frente = when (b.techo) {
            Techo.DOS_AGUAS -> listOf(V3(b.x0, g, b.z0), V3(b.x1, g, b.z0), V3(b.x1, t, b.z0), V3(b.xm, t + b.cumbre, b.z0), V3(b.x0, t, b.z0))
            Techo.UN_AGUA -> listOf(V3(b.x0, g, b.z0), V3(b.x1, g, b.z0), V3(b.x1, t, b.z0), V3(b.x0, t, b.z0))
        }
        val alto1 = if (b.techo == Techo.UN_AGUA) t + b.cumbre else t
        cara(v, frente, V3(0f, 0f, -1f), b.pared, lumbre)
        cara(v, listOf(V3(b.x0, g, b.z1), V3(b.x0, g, b.z0), V3(b.x0, t, b.z0), V3(b.x0, alto1, b.z1)), V3(-1f, 0f, 0f), b.pared, lumbreEnCara(v, b.x0, b.zm, V3(-1f, 0f, 0f)))
        cara(v, listOf(V3(b.x1, g, b.z0), V3(b.x1, g, b.z1), V3(b.x1, alto1, b.z1), V3(b.x1, t, b.z0)), V3(1f, 0f, 0f), b.pared, lumbreEnCara(v, b.x1, b.zm, V3(1f, 0f, 0f)))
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
    private fun DrawScope.hueco(v: MiradaColonos, b: Volumen, x0: Float, x1: Float, y0: Float, y1: Float, dentro: Color, lado: Boolean = false, ventana: Boolean = false) {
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
        // En el asedio, las ventanas cegadas con tablas.
        if (ventana && v.asedio) with(SenalesColonos) { tapiada(v, q, if (lado) V3(1f, 0f, 0f) else V3(0f, 0f, -1f)) }
    }

    private fun adentro(v: MiradaColonos, b: Volumen): Color = lerp(v.cara(b.pared, V3(0f, 0f, -1f), lejos(b.z0)), Color(0xFF1A1416), 0.62f)

    /** La casa común: la puerta grande en su costado de la plaza, una ventana con postigo y la bombilla de la plaza en su esquina. */
    private fun DrawScope.casaComun(v: MiradaColonos) {
        val b = CASA_COMUN
        hueco(v, b, 8.5f, 9.3f, 0f, 1.95f, adentro(v, b), lado = true)
        hueco(v, b, 9.6f, 10.0f, 1.0f, 1.7f, adentro(v, b), lado = true, ventana = true)
        hueco(v, b, -4.7f, -3.95f, 1.05f, 1.75f, adentro(v, b), ventana = true)
        if (HorasColonos.Bombilla.PLAZA in v.bombillas || HorasColonos.Bombilla.COMUN in v.bombillas) {
            val foco = p(b.x1 + 0.15f, b.arriba - 0.2f, b.z0 + 0.15f); val k = CamaraColonos.k(b.z0)
            resplandor(foco + Offset(0f, 0.6f * k), 3f * k, 0.9f * v.noche, C.BOMBILLA)
            drawCircle(C.BOMBILLA, 0.1f * k, foco)
        }
    }

    /** La casa de la radio: la única ventana de cristal (encendida de noche), su puerta, su bombilla y su antena fina. */
    private fun DrawScope.radio(v: MiradaColonos) {
        val b = RADIO; val k = CamaraColonos.k(b.z0)
        hueco(v, b, b.x0 + 0.2f, b.x0 + 0.75f, 0f, 1.9f, adentro(v, b))
        val encendida = HorasColonos.Bombilla.RADIO in v.bombillas && !v.asedio
        val cristal = if (encendida) lerp(C.BOMBILLA, Color.White, 0.2f) else lerp(v.cara(lerp(C.AZUL, C.LUNA, 0.5f), V3(0f, 0f, -1f), lejos(b.z0)), v.l.alto, 0.25f)
        hueco(v, b, b.x0 + 0.95f, b.x0 + 1.55f, 1.0f, 1.75f, cristal, ventana = true)
        if (encendida) {
            resplandor(p(b.x0 + 1.25f, b.base + 1.4f, b.z0), 2.2f * k, 0.8f * v.noche, C.BOMBILLA)
            val foco = p(b.x0 - 0.1f, b.base + 2.15f, b.z0 - 0.1f)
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

    /**
     * Una troje: un cuarto de adobe levantado sobre **patas de piedra** (en cada esquina, dos cantos del arroyo encimados,
     * con su lado de luz y su lado de sombra), por debajo de las cuales pasa la luz; encima, la laja del piso y el cuarto:
     * barro con paja de **aristas romas** y techo plano de barro, **sin ventanas**; arriba, la puertecilla de
     * tablas con su tranca y, en la de delante, la escalera de mano para subir a ella. El día de `trojes` (y en la cosecha)
     * la puerta, abierta, deja ver el montón de mazorcas.
     */
    private fun DrawScope.troje(v: MiradaColonos, b: Volumen) {
        val k = CamaraColonos.k(b.z0); val lejos = lejos(b.z0)
        val g = b.pie; val y0 = maxOf(b.base, g + v.nieveAlta); val y1 = b.arriba
        val az = Azar(Semilla.de("colonos", "troje", (b.x0 * 10f).toInt()))
        // Las patas: primero las de atrás, más oscuras, y luego las de delante.
        if (v.nieveAlta < b.patas) for ((i, q) in patasDe(b).withIndex().sortedByDescending { it.value.y }) {
            val atras = i >= 2; val kk = CamaraColonos.k(q.y)
            val lumbre = lumbreEnCara(v, q.x, q.y, V3(0f, 0f, -1f))
            val piedra = lerp(C.PIEDRA, C.TIERRA, 0.3f)
            val luz = lerp(v.cara(piedra, V3(0.35f * v.sol.dir.x.coerceIn(-1f, 1f), 0.6f, -0.7f), lejos, lumbre), C.NEGRA, if (atras) 0.4f else 0.05f)
            val sombra = lerp(v.caraEnSombra(piedra, V3(0f, 0f, -1f), lejos), C.NEGRA, if (atras) 0.45f else 0.2f)
            if (!atras) drawOval(lerp(sombra, C.NEGRA, 0.3f).copy(alpha = 0.55f), p(q.x, g, q.y) + Offset(-0.22f * kk, -0.05f * kk), Size(0.44f * kk, 0.1f * kk))
            val h = b.patas / 3f + 0.03f
            for ((j, w) in listOf(0.38f, 0.32f, 0.3f).withIndex()) canto(p(q.x + az.entre(-0.03f, 0.03f), g + h * j + h / 2f - 0.03f * j, q.y), w * kk, h * kk, luz, sombra, az)
        }
        // La laja del piso, que sobresale un poco, con su canto de luz.
        if (v.nieveAlta < b.patas + 0.1f) {
            val laja = v.cara(lerp(C.PIEDRA, C.TABLA, 0.35f), V3(0f, 0.4f, -1f), lejos)
            drawPath(trazoColonos(listOf(V3(b.x0 - 0.07f, b.base - 0.09f, b.z0 - 0.07f), V3(b.x1 + 0.07f, b.base - 0.09f, b.z0 - 0.07f), V3(b.x1 + 0.07f, b.base, b.z0 - 0.07f), V3(b.x0 - 0.07f, b.base, b.z0 - 0.07f))), laja)
            drawPath(trazoColonos(listOf(V3(b.x0 - 0.07f, b.base, b.z0 - 0.07f), V3(b.x0 - 0.07f, b.base, b.z1 + 0.07f), V3(b.x0 - 0.07f, b.base - 0.09f, b.z1 + 0.07f), V3(b.x0 - 0.07f, b.base - 0.09f, b.z0 - 0.07f))), lerp(laja, C.NEGRA, 0.25f))
        }
        // El cuarto: el costado que se ve (el de la izquierda, hacia la plaza) y el frente, con las aristas romas.
        val r = 0.22f
        val lumbreFrente = lumbreEnCara(v, b.xm, b.z0, V3(0f, 0f, -1f)); val lumbreLado = lumbreEnCara(v, b.x0, b.zm, V3(-1f, 0f, 0f))
        val frente = v.cara(b.pared, V3(0f, 0f, -1f), lejos, lumbreFrente); val lado = v.cara(b.pared, V3(-1f, 0f, 0f), lejos, lumbreLado)
        val techo = v.cara(lerp(b.pared, C.TIERRA, 0.3f), V3(0f, 1f, 0f), lejos)
        val arriba = p(b.x0, y1, b.z0).y; val abajo = p(b.x0, y0, b.z0).y
        if (seVeColonos(V3(b.x0, y0, b.z0), V3(-1f, 0f, 0f))) {
            val costado = Path().apply {
                val a0 = p(b.x0, y0, b.z1); val a1 = p(b.x0, y0, b.z0 + r); val a2 = p(b.x0, y1 - r, b.z0 + r); val a3 = p(b.x0, y1, b.z0 + r * 2f); val a4 = p(b.x0, y1, b.z1)
                moveTo(a0.x, a0.y); lineTo(a1.x, a1.y); lineTo(a2.x, a2.y); curva(a2, p(b.x0, y1, b.z0 + r), a3); lineTo(a4.x, a4.y); close()
            }
            drawPath(costado, Brush.verticalGradient(0f to lerp(lado, Color.White, 0.04f), 0.8f to lado, 1f to lerp(lado, C.NEGRA, 0.18f), startY = arriba, endY = abajo))
        }
        // La arista roma de la esquina: una franja del tono de en medio entre el costado y el frente.
        drawPath(trazoColonos(listOf(V3(b.x0, y0, b.z0 + r), V3(b.x0 + r, y0, b.z0), V3(b.x0 + r, y1 - r, b.z0), V3(b.x0, y1 - r, b.z0 + r))), lerp(frente, lado, 0.5f))
        val cara = Path().apply {
            val a0 = p(b.x0 + r, y0, b.z0); val a1 = p(b.x1, y0, b.z0); val a2 = p(b.x1, y1 - r, b.z0); val a3 = p(b.x1 - r, y1, b.z0); val a4 = p(b.x0 + r * 2f, y1, b.z0); val a5 = p(b.x0 + r, y1 - r, b.z0)
            moveTo(a0.x, a0.y); lineTo(a1.x, a1.y); lineTo(a2.x, a2.y); curva(a2, p(b.x1, y1, b.z0), a3); lineTo(a4.x, a4.y); curva(a4, p(b.x0 + r, y1, b.z0), a5); close()
        }
        drawPath(cara, Brush.verticalGradient(0f to lerp(frente, Color.White, 0.05f), 0.7f to frente, 1f to lerp(frente, C.NEGRA, 0.2f), startY = arriba, endY = abajo))
        // El techo plano de barro, redondeado como las aristas, que se ve desde arriba, con unas briznas de zacate.
        val tapa = Path().apply {
            val a0 = p(b.x0 + r, y1, b.z0); val a1 = p(b.x1 - r, y1, b.z0); val a2 = p(b.x1, y1, b.z0 + r); val a3 = p(b.x1, y1, b.z1 - 0.05f); val a4 = p(b.x0 + 0.05f, y1, b.z1 - 0.05f); val a5 = p(b.x0, y1, b.z0 + r * 2f)
            moveTo(a0.x, a0.y); lineTo(a1.x, a1.y); curva(a1, p(b.x1, y1, b.z0), a2); lineTo(a3.x, a3.y); lineTo(a4.x, a4.y); lineTo(a5.x, a5.y); curva(a5, p(b.x0, y1, b.z0), a0); close()
        }
        drawPath(tapa, techo)
        repeat(6) {
            val q = p(az.entre(b.x0 + 0.12f, b.x1 - 0.12f), y1, b.z0 + az.entre(0.05f, 0.3f))
            drawLine(lerp(techo, C.ESPIGA, 0.5f), q, q + Offset(az.entre(-1.2f, 1.2f), -az.entre(0.8f, 1.8f)), 0.6f)
        }
        // El barro con paja: briznas claras sueltas, un remiendo más oscuro, el borde de arriba gastado por la lluvia y el pie salpicado.
        clipPath(cara) {
            repeat(18) {
                val q = p(az.entre(b.x0 + 0.08f, b.x1 - 0.06f), az.entre(y0 + 0.1f, y1 - 0.1f), b.z0)
                drawLine(lerp(frente, C.ESPIGA, 0.45f).copy(alpha = 0.7f), q, q + Offset(az.entre(-1.6f, 1.6f), az.entre(-0.5f, 0.5f)), 0.5f)
            }
            drawPath(trazoColonos(listOf(V3(b.x0 + 0.5f, y0 + 0.2f, b.z0), V3(b.x1 - 0.05f, y0 + 0.16f, b.z0), V3(b.x1 - 0.05f, y0 + 0.5f, b.z0), V3(b.x0 + 0.55f, y0 + 0.55f, b.z0))), lerp(frente, C.NEGRA, 0.08f).copy(alpha = 0.6f))
            val ceja = p(b.x0, y1, b.z0).y
            drawRect(Brush.verticalGradient(listOf(lerp(frente, Color.White, 0.12f), Color.Transparent), ceja, ceja + 0.12f * k), Offset(p(b.x0, y0, b.z0).x, ceja), Size(p(b.x1, y0, b.z0).x - p(b.x0, y0, b.z0).x, 0.12f * k))
            val pie = p(b.x0, y0 + 0.25f, b.z0).y
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, lerp(frente, C.NEGRA, 0.35f).copy(alpha = 0.5f)), pie, abajo), Offset(p(b.x0, y0, b.z0).x, pie), Size(p(b.x1, y0, b.z0).x - p(b.x0, y0, b.z0).x, abajo - pie))
        }
        // La puertecilla alta, de tablas grises, en su hueco de sombra, con la tranca; abierta el día de las trojes y en la cosecha.
        val px0 = b.x0 + (if (b === TROJE_A) 0.3f else 0.42f); val px1 = px0 + 0.32f; val pa = y0 + 0.62f; val pb = y1 - 0.18f
        if (pb > pa + 0.2f) {
            drawPath(trazoColonos(listOf(V3(px0 - 0.03f, pa - 0.03f, b.z0), V3(px1 + 0.03f, pa - 0.03f, b.z0), V3(px1 + 0.03f, pb + 0.03f, b.z0), V3(px0 - 0.03f, pb + 0.03f, b.z0))), lerp(frente, C.NEGRA, 0.3f))
            val abierta = EscenaColonos.Senal.TROJES_ABIERTAS in v.senales || EscenaColonos.Senal.COSTALES_DE_MAIZ in v.senales
            if (abierta) {
                // Adentro, oscuro, y el montón de mazorcas hasta media puerta; la hoja, abierta hacia la izquierda.
                drawPath(trazoColonos(listOf(V3(px0, pa, b.z0), V3(px1, pa, b.z0), V3(px1, pb, b.z0), V3(px0, pb, b.z0))), lerp(frente, Color(0xFF1A1416), 0.72f))
                val oro = v.cara(C.ESPIGA, V3(0f, 0.5f, -1f), lejos, lumbreFrente)
                drawPath(trazoColonos(listOf(V3(px0, pa, b.z0), V3(px1, pa, b.z0), V3(px1, pa + 0.32f, b.z0), V3(px0 + 0.2f, pa + 0.44f, b.z0), V3(px0, pa + 0.36f, b.z0))), lerp(oro, C.TIERRA, 0.25f))
                repeat(7) {
                    val q = p(az.entre(px0 + 0.04f, px1 - 0.04f), pa + az.entre(0.04f, 0.3f), b.z0 - 0.02f)
                    drawOval(lerp(oro, if (it % 2 == 0) Color.White else C.TIERRA, 0.2f), Offset(q.x - 0.07f * k, q.y - 0.03f * k), Size(0.14f * k, 0.06f * k))
                }
                drawPath(trazoColonos(listOf(V3(px0, pa, b.z0), V3(px0 - 0.04f, pa, b.z0 - 0.3f), V3(px0 - 0.04f, pb, b.z0 - 0.3f), V3(px0, pb, b.z0))), v.cara(lerp(C.TABLA, C.LAMINA, 0.35f), V3(1f, 0f, -0.3f), lejos, lumbreFrente))
            } else {
                val tabla = v.cara(lerp(C.TABLA_OSC, C.TABLA, 0.3f), V3(0f, 0f, -1f), lejos, lumbreFrente)
                drawPath(trazoColonos(listOf(V3(px0, pa, b.z0), V3(px1, pa, b.z0), V3(px1, pb, b.z0), V3(px0, pb, b.z0))), tabla)
                for (f in listOf(0.34f, 0.67f)) drawLine(lerp(tabla, C.NEGRA, 0.2f).copy(alpha = 0.6f), p(px0 + (px1 - px0) * f, pa, b.z0), p(px0 + (px1 - px0) * f, pb, b.z0), 0.5f)
                // Los travesaños de la hoja, arriba y abajo, con la diagonal que la sostiene.
                val travesano = lerp(tabla, C.NEGRA, 0.25f)
                for (y in listOf(pa + 0.1f, pb - 0.1f)) drawLine(travesano, p(px0, y, b.z0 - 0.01f), p(px1, y, b.z0 - 0.01f), 0.045f * k)
                drawLine(travesano, p(px0 + 0.03f, pa + 0.12f, b.z0 - 0.01f), p(px1 - 0.03f, pb - 0.12f, b.z0 - 0.01f), 0.04f * k)
                // La tranca: un palo atravesado en sus dos ganchos, con su sombra.
                val yt = pa + (pb - pa) * 0.5f; val tranca = v.cara(lerp(C.TABLA, C.PINO, 0.5f), V3(0f, 0.5f, -1f), lejos, lumbreFrente)
                drawLine(lerp(frente, C.NEGRA, 0.5f).copy(alpha = 0.7f), p(px0 - 0.1f, yt - 0.04f, b.z0 - 0.02f), p(px1 + 0.1f, yt - 0.04f, b.z0 - 0.02f), 0.05f * k)
                drawLine(tranca, p(px0 - 0.1f, yt, b.z0 - 0.04f), p(px1 + 0.1f, yt, b.z0 - 0.04f), 0.06f * k)
                for (x in listOf(px0 - 0.07f, px1 + 0.07f)) drawCircle(lerp(tranca, C.NEGRA, 0.45f), 0.03f * k, p(x, yt - 0.04f, b.z0 - 0.05f))
            }
        }
        // La escalera de mano, en la de delante: dos largueros que suben del suelo al umbral, y sus peldaños.
        if (b === TROJE_A && v.nieveAlta < 0.4f) {
            val pie0 = V3(px0 - 0.02f, g, b.z0 - 0.5f); val pie1 = V3(px1 + 0.02f, g, b.z0 - 0.5f)
            val top0 = V3(px0 - 0.02f, pa + 0.12f, b.z0 - 0.06f); val top1 = V3(px1 + 0.02f, pa + 0.12f, b.z0 - 0.06f)
            val palo = v.cara(lerp(C.TABLA, C.PINO, 0.5f), V3(-0.3f, 0.3f, -1f), lejos, lumbreFrente); val w = 0.05f * k
            val sombra = lerp(palo, C.NEGRA, 0.45f)
            for (i in 1..4) { val f = i / 5f; drawLine(sombra, lerp(p(pie0), p(top0), f), lerp(p(pie1), p(top1), f), w * 0.8f) }
            drawLine(palo, p(pie0), p(top0), w); drawLine(palo, p(pie1), p(top1), w)
            for (i in 1..4) { val f = i / 5f; drawLine(palo, lerp(p(pie0), p(top0), f) + Offset(0f, -0.4f), lerp(p(pie1), p(top1), f) + Offset(0f, -0.4f), w * 0.7f) }
        }
    }

    /** Un canto del arroyo con su centro en [c], ancho [w] y alto [h] (en px): de forma suelta, con la luz arriba. */
    private fun DrawScope.canto(c: Offset, w: Float, h: Float, luz: Color, sombra: Color, az: Azar) {
        val puntos = (0 until 8).map { i ->
            val a = i / 8f * 2f * Math.PI.toFloat(); val r = az.entre(0.82f, 1.1f)
            Offset(c.x + kotlin.math.cos(a) * w / 2f * r, c.y + (kotlin.math.sin(a) * h / 2f * r * 1.25f).coerceIn(-h * 0.5f, h * 0.45f))
        }
        drawPath(poligono(puntos), Brush.verticalGradient(0f to luz, 0.45f to lerp(luz, sombra, 0.35f), 1f to sombra, startY = c.y - h / 2f, endY = c.y + h / 2f))
        drawLine(lerp(luz, Color.White, 0.15f), Offset(c.x - w * 0.25f, c.y - h * 0.38f), Offset(c.x + w * 0.18f, c.y - h * 0.42f), 0.7f)
    }

    /** Una esquina redondeada de [a] a [b] con la esquina viva en [c] (con curva cúbica). */
    private fun Path.curva(a: Offset, c: Offset, b: Offset) = cubicTo(a.x + (c.x - a.x) * 0.66f, a.y + (c.y - a.y) * 0.66f, b.x + (c.x - b.x) * 0.66f, b.y + (c.y - b.y) * 0.66f, b.x, b.y)

    /**
     * La lumbre de la fogata en una cara con la normal [n] en (x, z): la que le llega por lo lejos, más en la cara que mira
     * al fuego y algo en las demás (el rebote de la plaza encendida).
     */
    fun lumbreEnCara(v: MiradaColonos, x: Float, z: Float, n: V3): Float {
        val l = v.lumbreEn(x, z); if (l <= 0.01f) return 0f
        val f = v.fuenteDeLumbre(x, z)
        val dx = f.x - x; val dz = f.y - z; val d = sqrt(dx * dx + dz * dz).coerceAtLeast(0.1f)
        return (l * (0.45f + 0.85f * ((n.x * dx + n.z * dz) / d).coerceAtLeast(0f))).coerceAtMost(1f)
    }

    // ---------------------------------------------------------------- El poste de la campana

    /**
     * El poste de la campana: un tronco rescatado, con su lado de luz, su brazo hacia la izquierda y la bombona roja colgada.
     * Sin la torre (antes del 1 ago 2028) es el vertical que enmarca el tercio de la izquierda; con ella, el tronco es la
     * pata de delante de la torre y solo se pintan el brazo y la bombona.
     */
    private fun DrawScope.poste(v: MiradaColonos) {
        val g = plaza(POSTE.y); val k = CamaraColonos.k(POSTE.y); val lejos = lejos(POSTE.y)
        val lumbre = v.lumbreEn(POSTE.x, POSTE.y)
        val lado = if (v.sol.dir.x >= 0f) 1f else -1f
        val luz = v.cara(C.TABLA_OSC, V3(lado, 0f, -0.4f), lejos, lumbre); val sombra = v.cara(C.TABLA_OSC, V3(-lado, 0f, -0.4f), lejos, lumbre)
        val arriba = g + POSTE_ALTO
        if (v.torre == Torre.NADA) {
            val pie = p(POSTE.x, g + v.nieveAlta, POSTE.y); val cima = p(POSTE.x, arriba, POSTE.y); val w = 0.22f * k
            drawPath(poligono(pie + Offset(-w / 2f, 0f), pie + Offset(w / 2f, 0f), cima + Offset(w * 0.4f, 0f), cima + Offset(-w * 0.4f, 0f)), sombra)
            drawPath(poligono(pie, pie + Offset(lado * w / 2f, 0f), cima + Offset(lado * w * 0.4f, 0f), cima), luz)
            // Su pie de piedras.
            if (v.nieveAlta <= 0f) drawOval(v.cara(C.PIEDRA, V3(0f, 1f, -0.5f), lejos), Offset(pie.x - 0.35f * k, pie.y - 0.1f * k), Size(0.7f * k, 0.2f * k))
        }
        // El brazo con su tornapunta, y la bombona colgada de un alambre.
        val brazo = p(POSTE.x - 0.95f, arriba - 0.3f, POSTE.y)
        drawLine(sombra, p(POSTE.x, arriba - 0.3f, POSTE.y), brazo, 0.12f * k)
        drawLine(sombra, p(POSTE.x, arriba - 0.95f, POSTE.y), p(POSTE.x - 0.55f, arriba - 0.32f, POSTE.y), 0.08f * k)
        val boca = brazo + Offset(0f, 0.25f * k)
        drawLine(lerp(sombra, C.NEGRA, 0.3f), brazo, boca, 0.6f)
        val bw = 0.34f * k; val bh = 0.62f * k
        val tonos = listOf(-1f, 0f, 1f).map { x -> v.cara(lerp(C.LADRILLO, C.OXIDO, 0.15f), V3(x, 0f, -0.6f), lejos, lumbre) }
        drawRoundRect(Brush.horizontalGradient(tonos, boca.x - bw / 2f, boca.x + bw / 2f), Offset(boca.x - bw / 2f, boca.y), Size(bw, bh), CornerRadius(bw * 0.45f, bw * 0.45f))
        drawLine(lerp(tonos[1], C.NEGRA, 0.4f), Offset(boca.x - bw / 2f, boca.y + bh * 0.9f), Offset(boca.x + bw / 2f, boca.y + bh * 0.9f), 0.06f * k)
    }

    // ---------------------------------------------------------------- La torre del agua

    /**
     * La torre del agua, desde el 1 ago 2028: los cuatro postes con sus cruces y, terminada (25 oct 2028), el tanque viejo
     * pintado con cal, redondo, con su luz y su sombra; a medias, el tanque sin encalar a la altura a la que va la obra. La
     * cal está vieja y desconchada (asoma la lámina gris y el óxido) y su lado de luz queda **un punto por debajo de la plaza
     * al sol**, para que el claro siga siendo la plaza. De noche, la fogata le alumbra la panza desde abajo.
     */
    private fun DrawScope.torre(v: MiradaColonos) {
        if (v.torre == Torre.NADA) return
        val g = plaza(TORRE.y); val obra = if (v.torre == Torre.TERMINADA) 1f else EscenaColonos.obraDeLaTorre(v.m)
        val alto = POSTES * (0.45f + 0.55f * obra)
        val madera = lerp(C.TABLA, C.NEGRA, 0.3f)
        val lejos = lejos(TORRE.y)
        // La lumbre le llega de abajo: a la panza, toda (el tanque está casi encima de la fogata).
        val lumbre = (v.lumbreEn(TORRE.x, TORRE.y) * 0.9f).coerceAtMost(1f)
        val luz = v.cara(madera, V3(0.7f, 0f, -0.7f), lejos, lumbre); val sombra = v.cara(madera, V3(-0.7f, 0f, -0.7f), lejos, lumbre)
        val esquinas = listOf(V3(-PATA, 0f, PATA), V3(PATA, 0f, PATA), V3(-PATA, 0f, -PATA), V3(PATA, 0f, -PATA))
        for ((i, e) in esquinas.withIndex()) {
            val a = V3(TORRE.x + e.x, g + v.nieveAlta, TORRE.y + e.z); val b = V3(TORRE.x + e.x * 0.8f, g + alto, TORRE.y + e.z * 0.8f)
            val c = if (enSombra(v, b.x, b.y, b.z)) v.caraEnSombra(madera, V3(0f, 0f, -1f), lejos) else if (e.x > 0f) luz else sombra
            drawLine(if (i < 2) lerp(c, C.NEGRA, 0.2f) else c, p(a), p(b), if (i < 2) 2f else 2.6f)
        }
        // Las cruces de delante.
        val d = PATA - 0.05f
        for (h in listOf(0.3f, 0.62f)) {
            val y0 = g + alto * h; val y1 = g + alto * (h + 0.3f)
            drawLine(sombra, p(TORRE.x - d, y0, TORRE.y - d), p(TORRE.x + d, y1, TORRE.y - d), 1f)
            drawLine(sombra, p(TORRE.x + d, y0, TORRE.y - d), p(TORRE.x - d, y1, TORRE.y - d), 1f)
        }
        // La plataforma y el tanque.
        val ancho = TANQUE + 0.2f
        drawPath(trazoColonos(listOf(V3(TORRE.x - ancho, g + alto, TORRE.y - ancho), V3(TORRE.x + ancho, g + alto, TORRE.y - ancho), V3(TORRE.x + ancho, g + alto + 0.15f, TORRE.y - ancho), V3(TORRE.x - ancho, g + alto + 0.15f, TORRE.y - ancho))), luz)
        if (obra < 0.55f) return
        val cal = if (v.torre == Torre.TERMINADA) lerp(lerp(lerp(C.CAL, C.LAMINA, 0.55f), C.TIERRA, 0.22f), C.NEGRA, 0.12f) else lerp(C.LAMINA, C.OXIDO, 0.4f)
        val y0 = g + alto + 0.15f; val y1 = y0 + TANQUE_ALTO * (if (v.torre == Torre.TERMINADA) 1f else ((obra - 0.55f) / 0.45f).coerceIn(0.3f, 1f))
        val izq = p(TORRE.x - TANQUE, y0, TORRE.y); val der = p(TORRE.x + TANQUE, y0, TORRE.y)
        val izqA = p(TORRE.x - TANQUE, y1, TORRE.y); val derA = p(TORRE.x + TANQUE, y1, TORRE.y)
        val tapa = p(TORRE.x, y1 + 0.42f, TORRE.y)
        val cuerpo = poligono(izqA, derA, der, izq)
        val enS = enSombra(v, TORRE.x, y0 + 0.3f, TORRE.y)
        // El lado de luz, un punto por debajo de la plaza: la cal vieja nunca llega al blanco.
        // De noche el tanque es una masa oscura contra el cielo (no se funde con él): la luz se la da la fogata, de abajo.
        val noche = (0.5f * v.noche).coerceIn(0f, 1f); val masa = Color(0xFF2A2840)
        val claro = lerp(if (enS) v.caraEnSombra(cal, V3(0f, 0f, -1f), lejos) else lerp(v.cara(cal, V3(0.8f, 0f, -0.6f), lejos), v.cara(cal, V3(0f, 0f, -1f), lejos), 0.35f), masa, noche)
        val medio = if (enS) claro else lerp(v.cara(cal, V3(0f, 0f, -1f), lejos), masa, noche)
        val oscuro = lerp(lerp(v.cara(cal, V3(-0.9f, 0f, -0.4f), lejos), C.NEGRA, 0.2f), masa, noche)
        val luzALaDerecha = v.sol.dir.x >= 0f
        drawPath(cuerpo, Brush.horizontalGradient(0f to (if (luzALaDerecha) oscuro else claro), 0.5f to medio, 1f to (if (luzALaDerecha) claro else oscuro), startX = izq.x, endX = der.x))
        val k = CamaraColonos.k(TORRE.y)
        clipPath(cuerpo) {
            // La cal desconchada: placas donde asoma la lámina gris, con su chorro de óxido, y los aros del tanque.
            if (v.torre == Torre.TERMINADA) {
                val az = Azar(Semilla.de("colonos", "cal"))
                val lamina = lerp(lerp(medio, v.cara(lerp(C.LAMINA, C.OXIDO, 0.25f), V3(0f, 0f, -1f), lejos), 0.6f), oscuro, 0.15f).copy(alpha = 0.8f)
                repeat(9) {
                    val c = Offset(az.entre(izq.x + 1f, der.x - 1f), az.entre(izqA.y + 1f, izq.y - 1f)); val w = az.entre(0.1f, 0.34f) * k; val h = w * az.entre(0.4f, 0.8f)
                    drawPath(poligono(listOf(c + Offset(-w / 2f, az.entre(-0.2f, 0.2f) * h), c + Offset(-w * 0.1f, -h / 2f), c + Offset(w / 2f, -h * 0.2f), c + Offset(w * 0.2f, h / 2f), c + Offset(-w * 0.35f, h * 0.35f))), lamina)
                }
            }
            for (f in listOf(0.32f, 0.7f)) { val yy = izq.y + (izqA.y - izq.y) * f; drawLine(lerp(medio, C.NEGRA, 0.25f).copy(alpha = 0.55f), Offset(izq.x, yy), Offset(der.x, yy + 0.6f), 0.8f) }
            // La panza encendida por la fogata, de abajo hacia arriba.
            if (lumbre > 0.02f) drawRect(Brush.verticalGradient(listOf(Color.Transparent, C.LUMBRE.copy(alpha = (0.5f * lumbre).coerceIn(0f, 1f)), C.LUMBRE.copy(alpha = (1.1f * lumbre).coerceIn(0f, 1f))), izqA.y + (izq.y - izqA.y) * 0.15f, izq.y), Offset(izq.x, izqA.y), Size(der.x - izq.x, izq.y - izqA.y), blendMode = androidx.compose.ui.graphics.BlendMode.Plus)
        }
        // El borde de abajo, redondo, y la tapa cónica.
        drawOval(lerp(medio, C.NEGRA, 0.2f), Offset(izq.x, izq.y - 0.1f * k), Size(der.x - izq.x, 0.2f * k))
        if (lumbre > 0.02f) drawOval(C.LUMBRE.copy(alpha = (0.9f * lumbre).coerceIn(0f, 1f)), Offset(izq.x + 1f, izq.y - 0.06f * k), Size(der.x - izq.x - 2f, 0.14f * k), blendMode = androidx.compose.ui.graphics.BlendMode.Plus)
        drawPath(poligono(izqA, derA, tapa), lerp(v.cara(lerp(cal, C.LAMINA, 0.45f), V3(0f, 1f, -0.4f), lejos), masa, noche))
        if (EscenaColonos.Senal.TRAPO_EN_EL_TANQUE in v.senales) {
            // El trapo atado a la baranda el día que se terminó: un paño rojo que cuelga y ondea.
            val a = p(TORRE.x + ancho, g + alto + 0.15f, TORRE.y - ancho)
            drawPath(poligono(a, a + Offset(0.35f * k, 0.05f * k), a + Offset(0.3f * k, 0.32f * k), a + Offset(0.04f * k, 0.38f * k)), v.cara(C.LADRILLO, V3(0f, 0f, -1f), lejos))
        }
        if (v.nieve > 0.3f) drawPath(poligono(izqA, derA, tapa), v.cara(C.NIEVE, V3(0f, 1f, 0f), lejos).copy(alpha = v.nieve))
    }
}
