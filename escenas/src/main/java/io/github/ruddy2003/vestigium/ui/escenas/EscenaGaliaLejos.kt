package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.astros
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.capaSombra
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cielo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.colorSembrado
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.curva
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.humo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.monte
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.nube
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.nubes
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Estacion
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.abs
import kotlin.math.pow

/**
 * La lejanía de Gergovia, en tres capas detrás de la meseta: la fila de los montes redondos («como calderos puestos boca
 * abajo»), con el más alto asomando por detrás del flanco (el hito; blanco en invierno); la línea oscura del bosque; y
 * la llanura, con sus parcelas largas en perspectiva, sus setos, tres granjas con su humo y, lejos a la derecha, la cinta
 * clara del río. Encima, el cielo con sus cúmulos, que vienen del oeste.
 */
internal object LejosGalia {
    private val C = ColorGalia
    private const val H = CamaraGalia.H
    private const val F = CamaraGalia.F
    private const val CX = CamaraGalia.CX
    /** Lo alto que queda quien mira sobre la llanura, en metros (para poner las parcelas en perspectiva). */
    private const val SOBRE = 40f

    /** La zona de los astros y la de la banderita: ninguna nube las tapa. */
    private val ASTROS = Rect(262f, 40f, 338f, 114f)
    private val BANDERITA = Rect(8f, 8f, 48f, 60f)

    /** Un punto de la llanura, a [x] metros a la derecha y [z] metros por delante. */
    fun llano(x: Float, z: Float) = Offset(CX + F * x / z, H + F * SOBRE / z)

    // ---------------------------------------------------------------- El cielo

    fun DrawScope.cielo(v: VistaGalia) {
        val l = v.cielo; val semilla = v.m.semilla("cielo")
        cielo(l, H, semilla)
        // La tarde, dorada hacia la izquierda (por donde se pone el sol); la mañana, rosada hacia la derecha.
        if (v.dorada > 0.02f) {
            val izq = v.sol.dir.x < 0f
            val centro = Offset(if (izq) -40f else ANCHO + 40f, H - 20f)
            val oro = if (izq) Color(0xFFFFB85A) else Color(0xFFFFB0A0)
            drawRect(Brush.radialGradient(0f to lerp(oro, v.l.solColor, 0.3f).copy(alpha = 0.85f * v.dorada), 0.55f to oro.copy(alpha = 0.35f * v.dorada), 1f to Color.Transparent, center = centro, radius = 340f), Offset.Zero, Size(ANCHO, H + 4f))
        }
        astros(l, H, semilla)
        val az = Azar(Semilla.de(semilla, "cumulos"))
        when (v.clima) {
            Clima.DESPEJADO -> cumulos(v, l, az, 0f, false)
            Clima.NUBES -> cumulos(v, l, az, 0.3f, true)
            Clima.VIENTO, Clima.LLUVIA, Clima.TORMENTA, Clima.NIEVE, Clima.NIEBLA, Clima.POLVO, Clima.SIN_CLIMA -> nubes(l, H, v.clima, semilla)
        }
        // La tormenta del 1 de julio: al final, «el cielo se limpia de golpe, rojo y amarillo», por debajo de las nubes.
        if (EscenaGalia.cieloLimpio(v.m)) drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.45f to Color(0xFFE0603A).copy(alpha = 0.55f), 0.8f to Color(0xFFF2B040).copy(alpha = 0.7f), 1f to Color(0xFFF6CC60).copy(alpha = 0.6f), startY = 60f, endY = H + 2f),
            Offset(0f, 60f), Size(ANCHO, H - 58f))
        if (v.clima == Clima.TORMENTA) {
            // «El cielo se pone negro sobre los montes», del lado del oeste (la izquierda), donde entra la tormenta.
            drawRect(Brush.horizontalGradient(0f to Color(0xFF1E2230).copy(alpha = 0.55f), 0.6f to Color(0xFF2A3040).copy(alpha = 0.25f), 1f to Color.Transparent, startX = 0f, endX = 262f),
                Offset(0f, 0f), Size(262f, H + 4f))
        }
    }

    /**
     * Los cúmulos con volumen: una fila de chicos sobre los montes, fundidos con la calima; unos medianos a media altura;
     * uno o dos grandes arriba. Ninguno tapa los astros ni la banderita. De noche, menos.
     */
    private fun DrawScope.cumulos(v: VistaGalia, l: Luces, az: Azar, carga: Float, muchos: Boolean) {
        val pocos = v.noche > 0.5f
        fun pon(n: Int, x0: Float, x1: Float, y0: Float, y1: Float, a0: Float, a1: Float, lejos: Float, k: Float) {
            var puestas = 0; var intentos = 0
            while (puestas < n && intentos < n * 8) {
                intentos++
                val ancho = az.entre(a0, a1); val x = az.entre(x0, x1 - ancho); val y = az.entre(y0, y1)
                val caja = Rect(x - 3f, y - ancho * 0.55f, x + ancho + 3f, y + 2f)
                if (caja.overlaps(ASTROS) || caja.overlaps(BANDERITA)) continue
                nube(l, x, y, ancho, az, carga * k, lejos); puestas++
            }
        }
        pon(if (pocos) 2 else if (muchos) 6 else 4, 170f, 400f, 101f, 112f, 12f, 22f, 0.9f, 1f)
        pon(if (pocos) 1 else if (muchos) 4 else 3, -20f, 420f, 60f, 84f, 30f, 50f, 0.55f, 1f)
        pon(if (pocos) 0 else if (muchos) 3 else 1 + az.entero(2), 50f, 330f, 32f, 50f, 64f, 96f, 0.22f, 1.2f)
    }

    // ---------------------------------------------------------------- Los montes redondos

    /**
     * Un monte redondo (un puy): su centro, su ancho y su alto, en puntos; [chata], cuánto se corta la cima (la boca de un
     * cráter); [torcido], cuánto más tendido es un lado que el otro.
     */
    private class Domo(val x: Float, val ancho: Float, val alto: Float, val chata: Float = 0f, val torcido: Float = 0f)

    private fun alturaDe(d: Domo, x: Float): Float {
        val u0 = (x - d.x) / (d.ancho / 2f)
        val u = if (u0 < 0f) u0 * (1f + d.torcido) else u0 * (1f - d.torcido)
        if (abs(u) >= 1f) return 0f
        return minOf(d.alto * (1f - u * u).pow(0.55f), d.alto * (1f - d.chata))
    }

    /** La cresta de una fila de domos sobre [base]: el más alto de los que pasan por cada punto. */
    private fun cresta(domos: List<Domo>, x0: Float, x1: Float, base: Float, suelo: Float): List<Offset> {
        val puntos = ArrayList<Offset>()
        var x = x0
        while (x <= x1 + 0.01f) { puntos += Offset(x, base - maxOf(suelo, domos.maxOf { alturaDe(it, x) })); x += 2f }
        return puntos
    }

    /** El monte más alto de la fila (el hito): asoma por detrás del flanco de la meseta, con su perfil propio. */
    val HITO = Offset(222f, 88f)

    /** Las tres capas de la fila de los puys, de atrás adelante; ninguno sube por encima de y 112 bajo los astros (x 262–338). */
    private val ATRAS = listOf(Domo(176f, 96f, 19f), Domo(240f, 56f, 14f, 0.2f), Domo(298f, 70f, 8f), Domo(362f, 70f, 17f, 0.15f), Domo(404f, 60f, 13f))
    private val FILA = listOf(Domo(HITO.x, 84f, H + 2f - HITO.y, 0f, 0.12f), Domo(256f, 30f, 17f, 0.3f), Domo(290f, 34f, 7f, 0.35f), Domo(316f, 30f, 6f),
        Domo(350f, 44f, 14f, 0.3f), Domo(378f, 46f, 19f), Domo(404f, 40f, 15f, 0.2f))
    private val FRENTE = listOf(Domo(300f, 26f, 6f, 0.4f), Domo(336f, 22f, 5f), Domo(370f, 30f, 9f, 0.3f), Domo(396f, 24f, 7f))

    fun DrawScope.montes(v: VistaGalia) {
        val l = v.l
        // Tres capas que se aclaran y azulean con la distancia: la de atrás, la fila de los puys con el hito, y unos chicos delante.
        val atras = cresta(ATRAS, 120f, 400f, H + 1f, 3f)
        monte(l, atras, H + 6f, lerp(C.MONTE, Color(0xFFA6B4C4), 0.45f), 0.94f)
        nevar(v, atras, H + 6f, 0.94f, 9f)
        val fila = cresta(FILA, 150f, 400f, H + 2f, 1.5f)
        monte(l, fila, H + 6f, C.MONTE, 0.62f)
        nevar(v, fila, H + 6f, 0.62f, 13f)
        val frente = cresta(FRENTE, 280f, 400f, H, 0f)
        monte(l, frente, H + 6f, lerp(C.MONTE, C.ROBLE, 0.3f), 0.45f)
        nevar(v, frente, H + 6f, 0.45f, 5f)
        // La línea oscura del bosque, al pie de los montes: copas diminutas en fila.
        val az = Azar(Semilla.de("galia", "bosque"))
        val borde = ArrayList<Offset>(); var x = 140f
        while (x < 402f) { borde += Offset(x, H - 1.6f - az.entre(0f, 1.8f)); x += az.entre(2.5f, 4.5f) }
        drawPath(curva(borde, H + 8f), Brush.verticalGradient(listOf(l.tono(lerp(C.ROBLE, C.MONTE, 0.35f), 0.6f), l.tono(lerp(C.ROBLE, C.MONTE, 0.2f), 0.52f)), H - 4f, H + 6f))
    }

    /** La nieve de los montes en invierno: la cumbre blanca, con su lado de sombra azul. */
    private fun DrawScope.nevar(v: VistaGalia, cresta: List<Offset>, fondo: Float, lejos: Float, hondo: Float) {
        val k = v.montesBlancos
        if (k <= 0.02f) return
        val l = v.l; val forma = curva(cresta, fondo)
        val blanco = l.tono(C.NIEVE, lejos * 0.8f); val azul = l.tono(lerp(C.NIEVE, C.SOMBRA, 0.35f), lejos * 0.8f)
        val alto = cresta.minOf { it.y }
        clipPath(forma) {
            drawRect(Brush.verticalGradient(0f to blanco.copy(alpha = 0.92f * k), 0.6f to blanco.copy(alpha = 0.75f * k), 1f to Color.Transparent, startY = alto, endY = alto + hondo * (0.6f + 0.6f * k)),
                Offset(cresta.first().x, alto), Size(cresta.last().x - cresta.first().x, hondo * 1.3f))
            val sombraALaIzquierda = v.sol.dir.x > 0f
            for (i in 1 until cresta.size - 1) {
                val q = cresta[i]
                if (q.y <= cresta[i - 1].y && q.y < cresta[i + 1].y) {
                    val h = fondo - q.y; val lado = if (sombraALaIzquierda) -1f else 1f
                    drawPath(poligono(q, Offset(q.x + lado * h * 1.4f, fondo), Offset(q.x + lado * h * 0.1f, fondo)), azul.copy(alpha = 0.45f * k))
                }
            }
        }
    }

    // ---------------------------------------------------------------- La llanura

    /** El color del pasto de la llanura según la estación. */
    fun pastoDe(v: VistaGalia): Color = when (v.estacion) {
        Estacion.PRIMAVERA -> lerp(C.PASTO, C.MUERDAGO, 0.25f)
        Estacion.VERANO -> C.PASTO
        Estacion.OTONO -> lerp(C.PASTO, C.PAJA_VIEJA, 0.45f)
        Estacion.INVIERNO -> lerp(C.PASTO, C.ROCA, 0.4f)
        Estacion.SECAS, Estacion.LLUVIAS, Estacion.INUNDACION, Estacion.SIEMBRA, Estacion.COSECHA, Estacion.NINGUNA -> C.PASTO
    }

    /** Las tres granjas de la llanura: dónde están (metros a la derecha, metros por delante). */
    val GRANJAS = listOf(150f to 450f, 330f to 800f, 560f to 1100f)

    /**
     * La llanura: el suelo con su degradado hacia la calima, las parcelas largas en perspectiva (trigo con el color del
     * arco `trigo`, pasto y barbecho), los setos, el camino, la cinta del río, las granjas; las sombras de las nubes y,
     * por la tarde, la sombra de la meseta; de noche, los fuegos de las granjas.
     */
    fun DrawScope.llanura(v: VistaGalia) {
        val l = v.l
        val pasto = pastoDe(v)
        val trigo = colorSembrado(v.m.arco("trigo"))
        val barbecho = lerp(C.BARRO, C.PASTO, 0.3f)
        // El suelo de fondo.
        drawRect(Brush.verticalGradient(0f to l.tono(pasto, 0.85f), 0.25f to l.tono(pasto, 0.6f), 1f to l.tono(pasto, 0.25f), startY = H, endY = H + 60f), Offset(120f, H - 0.5f), Size(ANCHO - 120f, 90f))
        // Las parcelas, por fajas de distancia: anchas cerca, hilos lejos.
        val az = Azar(Semilla.de("galia", "parcelas"))
        val fajas = listOf(240f, 290f, 350f, 430f, 540f, 700f, 950f, 1350f, 2000f, 3200f, 6000f)
        for (i in 0 until fajas.size - 1) {
            val z0 = fajas[i]; val z1 = fajas[i + 1]
            var x = -200f + az.entre(0f, 80f)
            val hasta = (ANCHO - CX + 20f) * z1 / F
            while (x < hasta) {
                val w = az.entre(90f, 220f) * (1f + z0 / 1500f)
                val que = az.real()
                val propio = when {
                    que < 0.38f -> trigo
                    que < 0.72f -> pasto
                    que < 0.86f -> lerp(pasto, trigo, 0.5f)
                    else -> barbecho
                }
                val lejos = (0.25f + 0.75f * ((z0 - 240f) / 3000f).coerceIn(0f, 1f).pow(0.6f))
                val c = lerp(l.tono(propio, lejos), l.tono(lerp(propio, Color.White, 0.12f), lejos), az.entre(0f, 0.6f))
                drawPath(poligono(llano(x, z0), llano(x + w, z0), llano(x + w, z1), llano(x, z1)), c)
                // El seto del borde que sube hacia el fondo, en las fajas cercanas.
                if (z0 < 1400f && az.real() < 0.55f) {
                    val a = llano(x, z0); val b = llano(x, z1)
                    drawLine(l.tono(lerp(C.ROBLE, C.PASTO, 0.2f), lejos), a, b, (2.2f * 300f / z0).coerceIn(0.5f, 2.2f), StrokeCap.Round)
                }
                x += w
            }
            // El seto que cruza de lado, entre una faja y otra.
            if (z0 < 1400f && i % 2 == 0) {
                val lejos = (0.25f + 0.75f * ((z0 - 240f) / 3000f).coerceIn(0f, 1f).pow(0.6f))
                drawLine(l.tono(lerp(C.ROBLE, C.PASTO, 0.25f), lejos), llano(-200f, z0), llano(hasta, z0), (1.6f * 300f / z0).coerceIn(0.4f, 1.6f))
            }
        }
        // La nieve en la llanura: los setos apenas asoman.
        if (v.nieve > 0.02f) drawRect(l.tono(C.NIEVE, 0.4f).copy(alpha = 0.78f * v.nieve), Offset(120f, H - 0.5f), Size(ANCHO - 120f, 90f))
        // La calima del fondo: lo lejano se funde con el cielo.
        drawRect(Brush.verticalGradient(0f to l.bruma.copy(alpha = 0.55f * l.brumaFuerza), 1f to Color.Transparent, startY = H - 1f, endY = H + 14f), Offset(120f, H - 1f), Size(ANCHO - 120f, 15f))
        // El camino: una línea clara que serpentea hacia el fondo.
        val camino = listOf(llano(60f, 260f), llano(110f, 340f), llano(90f, 460f), llano(170f, 650f), llano(150f, 900f), llano(260f, 1400f))
        drawPath(curva(camino), l.tono(lerp(C.BARRO, C.PIEDRA, 0.5f), 0.45f), style = Stroke(1.1f, cap = StrokeCap.Round))
        // El río: una cinta clara que copia el cielo, lejos a la derecha.
        val rio = listOf(Offset(326f, H + 2.2f), Offset(342f, H + 3.4f), Offset(334f, H + 6f), Offset(352f, H + 9f), Offset(372f, H + 12.5f), Offset(390f, H + 17f))
        drawPath(curva(rio), lerp(l.bajo, l.medio, 0.3f), style = Stroke(1.8f, cap = StrokeCap.Round))
        drawPath(curva(rio.drop(2)), lerp(l.bajo, Color.White, 0.2f).copy(alpha = 0.7f), style = Stroke(1f, cap = StrokeCap.Round))
        // Las granjas: la casa y el granero de paja, cada uno con su lado de luz (o negras y sin techo, por `danos`).
        for ((i, g) in GRANJAS.withIndex()) with(LlanoGalia) { granja(v, llano(g.first, g.second), 300f / g.second, EscenaGalia.granja(v.m, i)) }
        // La tarde: la llanura del fondo a la derecha, todavía con la luz cálida (la sombra de la meseta la tapa después).
        if (v.dorada > 0.02f && v.sol.dir.x < 0f)
            drawRect(Brush.horizontalGradient(0f to Color.Transparent, 0.5f to Color(0xFFFFB25A).copy(alpha = 0.32f * v.dorada), 1f to Color(0xFFFFC070).copy(alpha = 0.42f * v.dorada), startX = 230f, endX = ANCHO),
                Offset(230f, H - 0.5f), Size(ANCHO - 230f, 60f))
        // Las sombras: las de las nubes y, por la tarde, la de la meseta, que apaga la llanura antes que lo alto.
        sombras(v)
        // De noche, los fuegos de las granjas, encendidos uno a uno (no en las quemadas).
        val encendidos = fuegosDeLasGranjas(v)
        for ((i, g) in GRANJAS.withIndex()) if (i < encendidos && EscenaGalia.granja(v.m, i).let { it == EscenaGalia.Granja.SANA || it == EscenaGalia.Granja.NUEVA }) {
            val q = llano(g.first, g.second); val k = 300f / g.second
            resplandor(q + Offset(1.5f * k * 6f, -0.5f), 7f, 0.9f * v.lumbres, C.LUMBRE)
            drawCircle(lerp(C.LUMBRE, Color.White, 0.4f), maxOf(0.6f, 0.9f * k * 1.5f), q + Offset(1.5f * k * 6f, -0.5f))
        }
    }

    /** Cuántas granjas tienen su fuego encendido: se encienden una a una al anochecer y se apagan pasada la medianoche. */
    fun fuegosDeLasGranjas(v: VistaGalia): Int {
        val h = v.hora
        if (h >= 1f && h < 19.6f) return 0
        val desde = if (h >= 19.6f) h - 19.6f else h + 4.4f                   // horas desde las 19:36
        return when {
            desde >= 4.8f -> 1                                                  // pasada la medianoche, solo uno
            desde >= 1.2f -> 3
            desde >= 0.7f -> 2
            desde >= 0.3f -> 1
            else -> 0
        }
    }

    /** Las sombras de la llanura: las de las nubes (con sol y cúmulos) y la de la meseta, por la tarde. */
    private fun DrawScope.sombras(v: VistaGalia) {
        val sol = v.sol
        if (sol.luna) return
        val nubes = when (v.clima) { Clima.DESPEJADO -> 0.6f; Clima.NUBES -> 1f; Clima.VIENTO, Clima.LLUVIA, Clima.TORMENTA, Clima.NIEVE, Clima.NIEBLA, Clima.POLVO, Clima.SIN_CLIMA -> 0f }
        // La sombra de la meseta: con el sol a la izquierda y bajo, se tiende hacia la derecha por el prado y la llanura.
        val tarde = (-sol.dir.x / 0.6f).coerceIn(0f, 1f) * (1f - sol.dir.y / 0.55f).coerceIn(0f, 1f)
        if (nubes <= 0f && tarde <= 0.02f) return
        val az = Azar(v.m.semilla("sombras_llano"))
        capaSombra(v.r) { c ->
            if (nubes > 0f) repeat(3) {
                val x = az.entre(220f, 380f); val y = az.entre(H + 6f, H + 34f); val w = az.entre(20f, 46f) * (0.4f + (y - H) / 40f)
                mancha(Offset(x, y), w, w * 0.18f, c, 0.85f * nubes)
            }
            if (tarde > 0.02f) {
                val largo = 70f + 120f * tarde
                drawPath(poligono(listOf(Offset(196f, H - 2f), Offset(196f + largo * 0.55f, H + 2f), Offset(200f + largo, H + 30f), Offset(210f + largo, H + 90f), Offset(150f, H + 90f))), c.copy(alpha = (0.5f + 0.5f * tarde).coerceIn(0f, 1f)))
            }
        }
    }

    // ---------------------------------------------------------------- La parte viva

    /** Los humos de las granjas, finos y lejanos (de noche, tenues). */
    fun DrawScope.humosDeLasGranjas(v: VistaGalia, reloj: Float) {
        if (v.clima == Clima.NIEBLA) return
        for ((i, g) in GRANJAS.withIndex()) {
            when (EscenaGalia.granja(v.m, i)) { EscenaGalia.Granja.QUEMADA, EscenaGalia.Granja.ARDE -> continue; EscenaGalia.Granja.SANA, EscenaGalia.Granja.NUEVA -> Unit }
            val q = llano(g.first, g.second); val k = 300f / g.second
            humo(v.l, q + Offset(0f, -6.3f * k), 16f + 4f * i, 4f, reloj, v.viento, 0.15f, 0.55f, semilla = 31 + i, bocanadas = 6, fuerza = 0.75f - 0.35f * v.noche)
        }
    }
}
