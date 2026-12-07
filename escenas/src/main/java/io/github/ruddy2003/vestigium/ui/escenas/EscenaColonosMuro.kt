package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Muro
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Senal
import io.github.ruddy2003.vestigium.ui.escenas.SitioColonos.MURO_E
import io.github.ruddy2003.vestigium.ui.escenas.SitioColonos.MURO_E_SUR
import io.github.ruddy2003.vestigium.ui.escenas.SitioColonos.MURO_N
import io.github.ruddy2003.vestigium.ui.escenas.SitioColonos.MURO_OESTE
import io.github.ruddy2003.vestigium.ui.escenas.SitioColonos.MURO_SUR
import io.github.ruddy2003.vestigium.ui.escenas.SitioColonos.QUIEBRE_N
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor

/**
 * El muro de El Remanso: el del este, que cruza el cuadro en diagonal del borde derecho (más cerca) a la esquina del
 * nordeste, y el trozo del norte que se mete detrás de las casas. Se ve su **cara de dentro**, en fuga y un poco desde
 * arriba, con el andador de madera de los guardias. Es «una colcha de todo»: cada tramo es una cosa distinta clavada
 * (tablas viejas y nuevas, láminas, puertas de coche, el letrero de una tienda de muebles, la caja de un camión, una
 * puerta azul, el costado de un armario), y cada época suya se reconoce ([EscenaColonos.muro]).
 *
 * Cada tramo tiene su sitio a lo largo del muro ([s], en metros desde la esquina del sureste: primero el tramo en
 * diagonal del este hasta el portón, luego el recto del este y luego el del norte). **La piedra empieza por el tramo quemado** [Diseño propio]: primero los tramos de lo quemado, de
 * sur a norte, luego los demás del este y al final los del norte.
 */
internal object MuroColonos {
    private val C = ColorColonos

    internal enum class Tipo { TABLAS, LAMINA, PUERTA_COCHE, LETRERO, CAJA_CAMION, PUERTA_AZUL, ARMARIO, PORTON }

    /** Un tramo del muro, de [s0] a [s1]; [quemable], si cae en el lado que arde en 2029; [enHueco], si cierra el hueco del este. */
    internal class Tramo(val s0: Float, val s1: Float, val tipo: Tipo, val alto: Float, val semilla: Int, val quemable: Boolean, val enHueco: Boolean) {
        var orden = 0
    }

    /** Lo largo del tramo en diagonal (del sureste al portón), del muro del este entero y del muro entero, en [s]. */
    private val DIAGONAL = kotlin.math.hypot(MURO_E - MURO_E_SUR, QUIEBRE_N - MURO_SUR)
    private val ESTE = DIAGONAL + (MURO_N - QUIEBRE_N)
    private val LARGO = ESTE + (MURO_E - MURO_OESTE)
    /** Hacia dónde corre el tramo en diagonal (este, norte del pueblo) y su normal hacia dentro. */
    private val DIR = Offset((MURO_E - MURO_E_SUR) / DIAGONAL, (QUIEBRE_N - MURO_SUR) / DIAGONAL)
    private val ADENTRO = Offset(-DIR.y, DIR.x)

    /** El [s] del muro del este en el norte [n]. */
    fun sDe(n: Float): Float = if (n <= QUIEBRE_N) (n - MURO_SUR) / DIR.y else DIAGONAL + (n - QUIEBRE_N)

    /** El sitio del portón y del hueco en [s]. */
    private val PORTON0 = sDe(SitioColonos.PORTON_N - SitioColonos.PORTON_ANCHO / 2f)
    private val PORTON1 = PORTON0 + SitioColonos.PORTON_ANCHO
    private val HUECO0 = sDe(SitioColonos.HUECO_DESDE)
    private val HUECO1 = sDe(SitioColonos.HUECO_HASTA)
    /** Lo que arde el 2 de agosto de 2029: el tramo en diagonal, lo más cercano y grande (de N = −1.5 a 10.5). */
    private val QUEMA0 = sDe(-1.5f)
    private val QUEMA1 = sDe(10.5f)

    /** Dónde está el punto [s] del muro, en el mundo (este, norte). */
    fun punto(s: Float): Pair<Float, Float> { val w = enElPueblo(s, 0f); return w.x to w.y }

    /** El punto [s] del muro, [adentro] metros hacia el pueblo, en el mundo. */
    private fun enElPueblo(s: Float, adentro: Float): Offset = when {
        s <= DIAGONAL -> { val q = Offset(MURO_E_SUR, MURO_SUR) + DIR * s + ADENTRO * adentro; SitioColonos.mundo(q.x, q.y) }
        s <= ESTE -> SitioColonos.mundo(MURO_E - adentro, QUIEBRE_N + (s - DIAGONAL))
        else -> SitioColonos.mundo(MURO_E - (s - ESTE), MURO_N - adentro)
    }

    /** El punto [s] del muro a [alto] metros, en el lienzo. */
    fun p(s: Float, alto: Float, adentro: Float = 0f): Offset {
        val (e, n) = punto(s); val w = enElPueblo(s, adentro)
        return SitioColonos.p(w.x, SitioColonos.suelo(e, n) + alto, w.y)
    }

    /** La normal de la cara de dentro (este, arriba, norte) en [s], en el mundo. */
    fun normal(s: Float): V3 = SitioColonos.mundo(
        when { s <= DIAGONAL -> V3(ADENTRO.x, 0f, ADENTRO.y); s <= ESTE -> V3(-1f, 0f, 0f); else -> V3(0f, 0f, -1f) }
    )

    /** Los tramos, de la esquina del sureste a la del noroeste, fijos (no cambian con el día). */
    val TRAMOS: List<Tramo> by lazy {
        val az = SitioColonos.fijo("muro", "tramos")
        val tipos = listOf(Tipo.LAMINA, Tipo.TABLAS, Tipo.PUERTA_COCHE, Tipo.TABLAS, Tipo.LETRERO, Tipo.LAMINA, Tipo.TABLAS, Tipo.CAJA_CAMION, Tipo.TABLAS,
            Tipo.PUERTA_AZUL, Tipo.LAMINA, Tipo.TABLAS, Tipo.ARMARIO, Tipo.TABLAS, Tipo.LAMINA, Tipo.PUERTA_COCHE, Tipo.TABLAS, Tipo.LAMINA, Tipo.TABLAS, Tipo.TABLAS)
        val lista = ArrayList<Tramo>(); var s = 0f; var i = 0
        fun ancho(cual: Tipo) = when (cual) { Tipo.PUERTA_COCHE -> 1.3f; Tipo.PUERTA_AZUL -> 1.0f; Tipo.ARMARIO -> 1.6f; Tipo.LETRERO -> 3.4f; Tipo.CAJA_CAMION -> 3.8f; Tipo.LAMINA -> az.entre(1.8f, 2.8f); Tipo.TABLAS -> az.entre(1.8f, 3.4f); Tipo.PORTON -> 0f }
        while (s < LARGO - 0.01f) {
            if (s >= PORTON0 - 0.01f && s < PORTON1) { lista += Tramo(PORTON0, PORTON1, Tipo.PORTON, 2.5f, 99, false, false); s = PORTON1; continue }
            // El hueco del este se cierra con tablas (y la de la flecha): un tramo propio.
            if (s >= HUECO0 - 0.01f && s < HUECO1) { lista += Tramo(HUECO0, HUECO1, Tipo.TABLAS, 2.25f, 98, true, true); s = HUECO1; continue }
            val cual = tipos[i % tipos.size]; i++
            var fin = (s + ancho(cual)).coerceAtMost(LARGO)
            if (s < HUECO0 && fin > HUECO0) fin = HUECO0
            if (s < PORTON0 && fin > PORTON0) fin = PORTON0
            if (fin - s < 0.5f) { lista.lastOrNull()?.let { lista[lista.size - 1] = Tramo(it.s0, fin, it.tipo, it.alto, it.semilla, it.quemable, it.enHueco) }; s = fin; continue }
            val alto = when (cual) { Tipo.CAJA_CAMION -> 2.5f; Tipo.PUERTA_COCHE -> 1.95f; Tipo.PUERTA_AZUL -> 2.2f; Tipo.ARMARIO -> 2.1f; else -> az.entre(2.05f, 2.45f) }
            val medio = (s + fin) / 2f
            lista += Tramo(s, fin, cual, alto, lista.size, medio in QUEMA0..QUEMA1, false)
            s = fin
        }
        // El orden de la piedra: lo quemado primero (de sur a norte), luego el resto del este, luego el norte.
        val orden = lista.filter { it.tipo != Tipo.PORTON }.sortedWith(compareBy({ if (it.quemable) 0 else if (it.s0 < ESTE) 1 else 2 }, { it.s0 }))
        orden.forEachIndexed { k, t -> t.orden = k }
        lista
    }

    private val CON_PIEDRA: Int by lazy { TRAMOS.count { it.tipo != Tipo.PORTON } }

    /** De qué está hecho hoy un tramo. */
    internal enum class Hecho { TABLAS, ARDIENDO, QUEMADO, PIEDRA, NADA }

    fun hecho(m: Momento, t: Tramo): Hecho {
        val epoca = EscenaColonos.muro(m)
        if (t.enHueco && epoca == Muro.HUECO) return Hecho.NADA
        if (t.tipo == Tipo.PORTON) return Hecho.TABLAS
        return when (epoca) {
            Muro.HUECO, Muro.TABLAS -> Hecho.TABLAS
            Muro.ARDE -> if (t.quemable) Hecho.ARDIENDO else Hecho.TABLAS
            Muro.QUEMADO -> if (t.quemable) Hecho.QUEMADO else Hecho.TABLAS
            Muro.PIEDRA -> when {
                t.orden < (EscenaColonos.piedraHecha(m) * CON_PIEDRA).toInt() -> Hecho.PIEDRA
                t.quemable -> Hecho.QUEMADO
                else -> Hecho.TABLAS
            }
            Muro.TERMINADO -> Hecho.PIEDRA
        }
    }

    /** La altura de un tramo hoy: la piedra a medias llega «al hombro»; terminada, a un hombre con los brazos arriba. */
    fun alto(m: Momento, t: Tramo): Float = when (hecho(m, t)) {
        Hecho.TABLAS, Hecho.ARDIENDO -> t.alto
        Hecho.QUEMADO -> t.alto * 0.62f
        Hecho.PIEDRA -> if (EscenaColonos.muro(m) == Muro.TERMINADO) 2.25f else 1.5f
        Hecho.NADA -> 0f
    }

    /** El perfil del muro, cada medio metro: (este, norte, alto); cero donde hay hueco (para su sombra). */
    fun perfil(m: Momento): List<Triple<Float, Float, Float>> = buildList {
        for (t in TRAMOS) {
            val alto = alto(m, t); val hecho = hecho(m, t); val pasos = ((t.s1 - t.s0) / 0.5f).toInt().coerceAtLeast(1)
            for (i in 0..pasos) {
                val s = t.s0 + (t.s1 - t.s0) * i / pasos
                val (e, n) = punto(s)
                // Lo quemado tiene huecos por donde pasa el sol (y por donde se ve el llano).
                val roto = hecho == Hecho.QUEMADO && EscenaColonos.huecosEnLoQuemado(m) && ((s * 1.7f).toInt() % 3 == 0)
                add(Triple(e, n, if (roto || hecho == Hecho.NADA) 0f else alto))
            }
        }
    }

    /** La línea de lo alto del muro en el lienzo (para el filo de sol a contraluz). */
    fun cumbre(m: Momento): List<Offset> = TRAMOS.filter { hecho(m, it) != Hecho.NADA && it.s0 < ESTE }.flatMap { listOf(p(it.s0, alto(m, it)), p(it.s1, alto(m, it))) }

    /**
     * Las rendijas por donde entra el sol de la mañana en el lienzo: (arriba, abajo, ancho). El hueco del este, los huecos
     * de lo quemado, y entre las tablas de algunos tramos; con la piedra entera, ninguna (el sol pasa por encima).
     */
    fun rendijas(m: Momento): List<Triple<Offset, Offset, Float>> = buildList {
        for (t in TRAMOS) if (t.s0 < ESTE) {
            val h = hecho(m, t); val s = (t.s0 + t.s1) / 2f
            when {
                h == Hecho.NADA -> add(Triple(p(s, 1.6f), p(s, 0f), (p(t.s1, 0f).x - p(t.s0, 0f).x).let { kotlin.math.abs(it) } * 0.6f))
                h == Hecho.QUEMADO && EscenaColonos.huecosEnLoQuemado(m) -> add(Triple(p(s, 1.1f), p(s, 0.1f), 4f))
                h == Hecho.TABLAS && t.tipo == Tipo.TABLAS && t.semilla % 2 == 0 -> add(Triple(p(s, 1.7f), p(s, 0.2f), 1.2f))
            }
        }
    }

    // ---------------------------------------------------------------- El dibujo

    /** Todo el muro, de lo lejano a lo cercano: el norte, la esquina, el este (cada tramo con su andador encima). */
    fun DrawScope.muro(v: VistaColonos) {
        val orden = TRAMOS.sortedByDescending { val (e, n) = punto((it.s0 + it.s1) / 2f); SitioColonos.hondo(e, n) }
        for (t in orden) tramo(v, t)
        andador(v)
        with(MuroCosasColonos) { cosas(v) }
    }

    /** Un tramo: su cara de dentro con su materia, su canto de arriba y, con nieve, su copete. */
    private fun DrawScope.tramo(v: VistaColonos, t: Tramo) {
        val hecho = hecho(v.m, t); if (hecho == Hecho.NADA) return
        val alto = alto(v.m, t); val n = normal(t.s0)
        val centro = p((t.s0 + t.s1) / 2f, alto / 2f)
        val (e, nn) = punto((t.s0 + t.s1) / 2f); val lejos = SitioColonos.lejos(e, nn); val k = SitioColonos.k(e, nn)
        val pinta = { c: Color -> v.cara(c, n, centro, lejos) }
        val az = SitioColonos.fijo("tramo", t.semilla)
        when (hecho) {
            Hecho.PIEDRA -> piedra(v, t, alto, pinta, az, k)
            Hecho.QUEMADO -> quemado(v, t, alto, pinta, az, k)
            Hecho.TABLAS, Hecho.ARDIENDO -> when (t.tipo) {
                Tipo.TABLAS -> tablas(v, t, alto, pinta, az, k)
                Tipo.PORTON -> with(MuroCosasColonos) { porton(v, t, pinta, k) }
                Tipo.LAMINA, Tipo.PUERTA_COCHE, Tipo.LETRERO, Tipo.CAJA_CAMION, Tipo.PUERTA_AZUL, Tipo.ARMARIO -> panel(v, t, alto, pinta, az, k)
            }
            Hecho.NADA -> Unit
        }
        if (hecho == Hecho.TABLAS || hecho == Hecho.ARDIENDO) {
            // El poste de la junta, por dentro: un tronco de sauce más alto que lo clavado, con su lado de luz.
            PiezasColonos.run { poste(p(t.s0, alto + 0.12f, 0.07f), p(t.s0, 0f, 0.07f), (0.13f * k).coerceIn(0.7f, 4f), pinta(lerp(C.TABLA, C.PINO, 0.3f)), pinta(C.TABLA_OSC)) }
        }
        if (hecho == Hecho.ARDIENDO) with(MuroCosasColonos) { fuego(v, t, alto) }
        // El canto de arriba (el muro tiene grueso) y la nieve que se queda en él.
        val grueso = if (hecho == Hecho.PIEDRA) 0.45f else 0.08f
        val canto = poligono(p(t.s0, alto), p(t.s1, alto), p(t.s1, alto, -grueso), p(t.s0, alto, -grueso))
        drawPath(canto, v.cara(if (hecho == Hecho.PIEDRA) C.PIEDRA else C.TABLA, V3(0f, 1f, 0f), centro, lejos))
        if (v.nieve > 0.15f) drawLine(v.cara(C.NIEVE, V3(0f, 1f, 0f), centro, lejos), p(t.s0, alto + 0.08f), p(t.s1, alto + 0.08f), (0.12f * k * v.nieve).coerceIn(0.5f, 2.2f))
    }

    /** Tablas verticales de pino rescatado, cada una con su gris (las nuevas, claras; las viejas, grises), con rendijas. */
    private fun DrawScope.tablas(v: VistaColonos, t: Tramo, alto: Float, pinta: (Color) -> Color, az: io.github.ruddy2003.vestigium.vidas.Azar, k: Float) {
        val ancho = if (k > 8f) 0.24f else 0.45f
        val cuantas = ((t.s1 - t.s0) / ancho).toInt().coerceAtLeast(1)
        val flecha = t.enHueco && EscenaColonos.tablaDeLaFlecha(v.m)
        val nuevas = when {
            t.enHueco && EscenaColonos.muro(v.m) == Muro.TABLAS -> 0.8f            // las que cerraron el hueco, aún claras
            Senal.TABLAS_NUEVAS in v.senales -> 0.25f
            else -> 0.08f
        }
        for (i in 0 until cuantas) {
            val a = t.s0 + (t.s1 - t.s0) * i / cuantas; val b = t.s0 + (t.s1 - t.s0) * (i + 1) / cuantas
            val tope = alto + az.entre(-0.12f, 0.1f)
            val tono = when { az.real() < nuevas -> C.PINO; az.real() < 0.3f -> lerp(C.TABLA, C.OXIDO, 0.2f); az.real() < 0.25f -> C.TABLA_OSC; else -> lerp(C.TABLA, C.PINO, az.entre(0f, 0.25f)) }
            drawPath(poligono(p(a, tope), p(b, tope + az.entre(-0.04f, 0.04f)), p(b, 0f), p(a, 0f)), pinta(tono))
            drawLine(pinta(C.NEGRA).copy(alpha = 0.55f), p(b, tope), p(b, 0f), (0.025f * k).coerceIn(0.3f, 1f))
        }
        // Los travesaños por dentro, donde se clavan las tablas.
        for (h in listOf(0.35f, alto - 0.35f)) drawLine(pinta(C.TABLA_OSC), p(t.s0, h), p(t.s1, h), (0.07f * k).coerceIn(0.4f, 1.6f))
        if (flecha) with(MuroCosasColonos) { tablaDeLaFlecha(v, t, pinta, k) }
        if (Senal.RENDIJAS_TAPADAS in v.senales) for (i in 1 until cuantas step 2) {
            val b = t.s0 + (t.s1 - t.s0) * i / cuantas
            drawLine(pinta(lerp(C.BARRO, C.ESPIGA, 0.3f)), p(b, 0.2f), p(b, alto - 0.2f), (0.06f * k).coerceIn(0.5f, 1.5f))
        }
    }

    /** Un tramo hecho de una sola cosa grande: una lámina, una puerta de coche, el letrero, la caja de un camión, la puerta azul, un armario. */
    private fun DrawScope.panel(v: VistaColonos, t: Tramo, alto: Float, pinta: (Color) -> Color, az: io.github.ruddy2003.vestigium.vidas.Azar, k: Float) {
        val q = listOf(p(t.s0, alto), p(t.s1, alto), p(t.s1, 0f), p(t.s0, 0f))
        when (t.tipo) {
            Tipo.LAMINA -> with(PiezasColonos) { lamina(q, pinta, k, az, 2, if (t.semilla % 3 == 0) lerp(C.LAMINA, C.OXIDO, 0.4f) else C.LAMINA) }
            Tipo.PUERTA_COCHE -> {
                // Dos puertas de coche oxidadas, una sobre otra, sin forma de marca: el hueco de la ventanilla tapado con tabla.
                drawPath(poligono(q), pinta(lerp(C.OXIDO, C.LAMINA, 0.3f)))
                for (j in 0..1) {
                    val y0 = alto * (0.08f + 0.47f * j); val y1 = y0 + alto * 0.4f
                    drawPath(poligono(p(t.s0 + 0.08f, y1), p(t.s1 - 0.08f, y1), p(t.s1 - 0.08f, y0), p(t.s0 + 0.08f, y0)), pinta(lerp(C.OXIDO, C.LADRILLO, 0.25f * j)))
                    drawPath(poligono(p(t.s0 + 0.2f, y1 - 0.05f), p(t.s1 - 0.25f, y1 - 0.05f), p(t.s1 - 0.25f, y1 - 0.18f), p(t.s0 + 0.2f, y1 - 0.18f)), pinta(C.TABLA))
                }
            }
            Tipo.LETRERO -> {
                // El letrero de una tienda de muebles: tablas largas pintadas, franjas gastadas de color (sin letras).
                drawPath(poligono(q), pinta(lerp(C.CAL, C.TABLA, 0.45f)))
                for ((j, c) in listOf(C.LADRILLO, C.AZUL, C.ESPIGA).withIndex()) {
                    val y = alto * (0.3f + 0.2f * j)
                    for (x in 0 until 5) { val a = t.s0 + 0.2f + x * 0.62f; if (a + 0.45f < t.s1) drawLine(pinta(lerp(c, C.CAL, 0.35f)), p(a, y), p(a + az.entre(0.25f, 0.5f), y), (0.11f * k).coerceIn(0.6f, 2f)) }
                }
            }
            Tipo.CAJA_CAMION -> {
                // La caja de un camión: costillas verticales de lámina, una bisagra, el canto abollado.
                drawPath(poligono(q), pinta(lerp(C.LAMINA, C.CAL, 0.2f)))
                val cuantas = ((t.s1 - t.s0) / 0.45f).toInt()
                for (i in 1 until cuantas) { val s = t.s0 + (t.s1 - t.s0) * i / cuantas; drawLine(pinta(C.LAMINA_OSC), p(s, alto), p(s, 0f), (0.05f * k).coerceIn(0.4f, 1.2f)) }
                drawPath(poligono(p(t.s0, alto * 0.25f), p(t.s1, alto * 0.25f), p(t.s1, 0f), p(t.s0, 0f)), pinta(C.OXIDO).copy(alpha = 0.6f))
            }
            Tipo.PUERTA_AZUL -> {
                drawPath(poligono(q), pinta(C.AZUL))
                for (j in 0..1) drawPath(poligono(p(t.s0 + 0.15f, alto * (0.55f + 0.38f * j)), p(t.s1 - 0.15f, alto * (0.55f + 0.38f * j)), p(t.s1 - 0.15f, alto * (0.12f + 0.48f * j)), p(t.s0 + 0.15f, alto * (0.12f + 0.48f * j))), pinta(lerp(C.AZUL, C.NEGRA, 0.25f)), style = Stroke((0.04f * k).coerceIn(0.4f, 1f)))
                drawCircle(pinta(C.ESPIGA), (0.05f * k).coerceIn(0.5f, 1.4f), p(t.s1 - 0.22f, alto * 0.5f))
            }
            Tipo.ARMARIO -> {
                drawPath(poligono(q), pinta(lerp(C.OXIDO, C.TABLA, 0.55f)))
                drawPath(poligono(p(t.s0 + 0.12f, alto - 0.12f), p(t.s1 - 0.12f, alto - 0.12f), p(t.s1 - 0.12f, 0.2f), p(t.s0 + 0.12f, 0.2f)), pinta(lerp(C.OXIDO, C.NEGRA, 0.35f)), style = Stroke((0.04f * k).coerceIn(0.4f, 1f)))
            }
            Tipo.TABLAS, Tipo.PORTON -> Unit
        }
        // Donde algo está flojo, el trapo rojo.
        if (t.semilla % 5 == 2) drawLine(pinta(C.LADRILLO), p(t.s0 + 0.1f, alto - 0.05f), p(t.s0 + 0.1f, alto - 0.5f), (0.12f * k).coerceIn(0.8f, 2.2f))
    }

    /** Lo quemado: tablas negras, rotas a distintas alturas, láminas torcidas por el fuego; por los huecos se ve el llano. */
    private fun DrawScope.quemado(v: VistaColonos, t: Tramo, alto: Float, pinta: (Color) -> Color, az: io.github.ruddy2003.vestigium.vidas.Azar, k: Float) {
        val huecos = EscenaColonos.huecosEnLoQuemado(v.m)
        val cuantas = ((t.s1 - t.s0) / 0.3f).toInt().coerceAtLeast(2)
        for (i in 0 until cuantas) {
            val a = t.s0 + (t.s1 - t.s0) * i / cuantas; val b = t.s0 + (t.s1 - t.s0) * (i + 1) / cuantas
            if (huecos && ((((a + b) / 2f) * 1.7f).toInt() % 3 == 0)) continue                    // el hueco, el mismo que deja pasar el sol
            val tope = alto * az.entre(0.45f, 1.15f)
            drawPath(poligono(p(a, tope * az.entre(0.85f, 1f)), p(b, tope), p(b, 0f), p(a, 0f)), pinta(lerp(C.QUEMADO, C.TABLA_OSC, az.entre(0f, 0.3f))))
            drawLine(pinta(lerp(C.OXIDO, C.NEGRA, 0.5f)).copy(alpha = 0.5f), p(a, tope * 0.9f), p(a, tope * 0.4f), 0.5f)
        }
        // Una lámina torcida por el fuego, doblada hacia dentro.
        val s = t.s0 + (t.s1 - t.s0) * 0.3f
        drawPath(poligono(p(s, alto * 0.9f), p(s + 0.9f, alto * 1.1f, 0.4f), p(s + 1f, 0.2f, 0.1f), p(s, 0.1f)), pinta(lerp(C.OXIDO, C.QUEMADO, 0.5f)))
        // De noche, los huecos se tapan con carros y alambre.
        if (huecos && v.noche > 0.5f) for (j in 0..2) drawLine(pinta(C.LAMINA_OSC).copy(alpha = 0.8f), p(t.s0, 0.5f + 0.4f * j), p(t.s1, 0.55f + 0.4f * j), 0.4f)
    }

    /** Piedra del arroyo, redonda y gris, pegada con barro y cal; en cada tramo, una mazorca seca metida en la mezcla. */
    private fun DrawScope.piedra(v: VistaColonos, t: Tramo, alto: Float, pinta: (Color) -> Color, az: io.github.ruddy2003.vestigium.vidas.Azar, k: Float) {
        val q = poligono(p(t.s0, alto), p(t.s1, alto), p(t.s1, 0f), p(t.s0, 0f))
        drawPath(q, pinta(lerp(C.CAL, C.TIERRA, 0.45f)))                      // la mezcla
        clipPath(q) {
            val filas = (alto / 0.3f).toInt().coerceAtLeast(3); val porFila = ((t.s1 - t.s0) / 0.34f).toInt().coerceAtLeast(2)
            for (f in 0 until filas) for (i in 0 until porFila) {
                val s = t.s0 + (t.s1 - t.s0) * (i + 0.5f + (if (f % 2 == 0) 0.25f else -0.25f)) / porFila
                val y = alto * (f + 0.5f) / filas
                val c = p(s, y); val r = (0.15f * k).coerceAtLeast(0.7f)
                drawOval(pinta(lerp(C.PIEDRA, if (az.real() < 0.5f) C.CAL else C.TIERRA, az.entre(0f, 0.3f))), Offset(c.x - r * az.entre(0.9f, 1.25f), c.y - r * 0.8f), androidx.compose.ui.geometry.Size(r * 2.2f, r * 1.6f))
            }
        }
        val mazorca = p(t.s0 + (t.s1 - t.s0) * 0.5f, alto * 0.62f)
        drawOval(pinta(C.ESPIGA), Offset(mazorca.x - 0.12f * k, mazorca.y - 0.05f * k), androidx.compose.ui.geometry.Size(0.24f * k, 0.1f * k))
    }

    /**
     * El andador de madera de los guardias, por dentro, a 1.3 m del suelo: un tablón con su canto sobre pies derechos, con
     * un puntal en diagonal en tramos alternos (las tablas de cada año: las viejas grises y, el día de la fundación, las
     * nuevas claras), su nieve, y dos escaleras de mano para subir.
     */
    private fun DrawScope.andador(v: VistaColonos) {
        val az = SitioColonos.fijo("andador")
        val tramos = TRAMOS.filter { it.tipo != Tipo.PORTON && hecho(v.m, it) != Hecho.NADA && hecho(v.m, it) != Hecho.QUEMADO }
        for (t in tramos.sortedByDescending { val (e, n) = punto((it.s0 + it.s1) / 2f); SitioColonos.hondo(e, n) }) {
            val (e, n) = punto((t.s0 + t.s1) / 2f); val k = SitioColonos.k(e, n); val lejos = SitioColonos.lejos(e, n)
            val y = alturaDelAndador(v.m, t)
            val centro = p((t.s0 + t.s1) / 2f, y)
            val madera = { c: Color -> v.cara(c, normal(t.s0), centro, lejos) }
            // Los pies derechos y, en tramos alternos, el puntal que sube del suelo al canto del tablón.
            for (s in listOf(t.s0 + 0.2f, t.s1 - 0.2f)) PiezasColonos.run { poste(p(s, y, 0.55f), p(s, 0f, 0.55f), (0.08f * k).coerceIn(0.5f, 2.4f), madera(C.TABLA), madera(C.TABLA_OSC)) }
            if (t.semilla % 2 == 1 || t.enHueco) {
                val s = (t.s0 + t.s1) / 2f
                PiezasColonos.run { poste(p(s - 0.5f, y - 0.05f, 0.55f), p(s + 0.4f, 0f, 1.5f), (0.07f * k).coerceIn(0.5f, 2.2f), madera(lerp(C.TABLA, C.PINO, 0.2f)), madera(C.TABLA_OSC)) }
            }
            val tablon = poligono(p(t.s0, y, 0.02f), p(t.s1, y, 0.02f), p(t.s1, y, 0.6f), p(t.s0, y, 0.6f))
            val nueva = Senal.TABLAS_NUEVAS in v.senales && az.real() < 0.5f
            drawPath(tablon, v.cara(if (nueva) C.PINO else lerp(C.TABLA, C.PINO, az.entre(0f, 0.3f)), V3(0f, 1f, 0f), centro, lejos))
            // El canto del tablón, de cinco dedos: lo que da grueso al andador visto de lejos.
            drawPath(poligono(p(t.s0, y, 0.6f), p(t.s1, y, 0.6f), p(t.s1, y - 0.1f, 0.6f), p(t.s0, y - 0.1f, 0.6f)), madera(lerp(C.TABLA, C.TABLA_OSC, 0.4f)))
            if (v.nieve > 0.25f) drawPath(tablon, v.cara(C.NIEVE, V3(0f, 1f, 0f), centro, lejos).copy(alpha = (v.nieve * 0.9f).coerceAtMost(1f)))
        }
        for (s in ESCALERAS) tramos.firstOrNull { s in it.s0..it.s1 }?.let { escalera(v, s, alturaDelAndador(v.m, it)) }
    }

    /** El andador va a 1.3 m; sobre la piedra a medias (que llega al hombro), más bajo. */
    private fun alturaDelAndador(m: Momento, t: Tramo): Float = if (hecho(m, t) == Hecho.PIEDRA && EscenaColonos.muro(m) != Muro.TERMINADO) 0.95f else 1.3f

    /** Dónde se apoyan las escaleras de mano: al norte del hueco y al norte del portón. */
    private val ESCALERAS = listOf(HUECO1 + 1.3f, PORTON1 + 2.6f)

    /** Una escalera de mano de palos de sauce, apoyada en el canto del andador, con sus peldaños. */
    private fun DrawScope.escalera(v: VistaColonos, s: Float, y: Float) {
        val (e, n) = punto(s); val k = SitioColonos.k(e, n); val lejos = SitioColonos.lejos(e, n)
        val pinta = { c: Color -> v.cara(c, normal(s), p(s, y * 0.5f, 1f), lejos) }
        val g = (0.045f * k).coerceIn(0.45f, 1.6f)
        for (d in listOf(-0.22f, 0.22f)) drawLine(pinta(lerp(C.TABLA, C.PINO, 0.35f)), p(s + d, 0f, 1.45f), p(s + d * 0.9f, y + 0.6f, 0.55f), g)
        for (i in 1..((y + 0.5f) / 0.32f).toInt()) {
            val f = i * 0.32f / (y + 0.6f)
            val a = PiezasColonos.lerpO(p(s - 0.22f, 0f, 1.45f), p(s - 0.2f, y + 0.6f, 0.55f), f)
            val b = PiezasColonos.lerpO(p(s + 0.22f, 0f, 1.45f), p(s + 0.2f, y + 0.6f, 0.55f), f)
            drawLine(pinta(C.TABLA_OSC), a, b, g * 0.8f)
        }
    }

    /** El resplandor de algo encendido en el muro (para los faroles y el fuego). */
    fun DrawScope.lumbre(q: Offset, radio: Float, fuerza: Float, c: Color) = resplandor(q, radio, fuerza, c)

    /** Para clavar cosas: un punto de la cara de dentro del muro del este a la altura [alto] en el norte [n]. */
    fun enEste(n: Float, alto: Float, adentro: Float = 0f): Offset = p(sDe(n), alto, adentro)

    /** Lo mismo, pero en la línea del tramo recto del este (para lo que va junto al portón aunque caiga más al sur). */
    fun enRecto(n: Float, alto: Float, adentro: Float = 0f): Offset {
        val w = SitioColonos.mundo(MURO_E - adentro, n); val pie = SitioColonos.mundo(MURO_E, n)
        return SitioColonos.p(w.x, SitioColonos.suelo(pie.x, pie.y) + alto, w.y)
    }

    /** Una tira de luz (la que el sol de la mañana pinta en el filo). */
    fun DrawScope.filo(a: Offset, b: Offset, c: Color, w: Float) = drawLine(c, a, b, w, blendMode = BlendMode.Plus)

    /** Las caras de los tramos que hay hoy (sin el hueco ni los huecos de lo quemado), juntas: para oscurecerlas a contraluz. */
    fun caras(m: Momento): Path = union(TRAMOS.filter { hecho(m, it) != Hecho.NADA }.map { t ->
        val alto = alto(m, t) + if (t.tipo == Tipo.PORTON) 0.3f else 0.1f
        poligono(p(t.s0 - 0.03f, alto), p(t.s1 + 0.03f, alto), p(t.s1 + 0.03f, 0f), p(t.s0 - 0.03f, 0f))
    })

    /** La forma del muro en el lienzo, del pie a lo alto (para recortar lo que va detrás). */
    fun silueta(m: Momento): Path {
        val arriba = TRAMOS.filter { hecho(m, it) != Hecho.NADA }.sortedBy { p(it.s0, 0f).x }.flatMap { listOf(p(it.s0, alto(m, it)), p(it.s1, alto(m, it))) }
        return if (arriba.size < 2) Path() else poligono(arriba + SitioColonos.PIE_DEL_MURO.sortedByDescending { it.x })
    }
}
