package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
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
import io.github.ruddy2003.vestigium.ui.escenas.EscenaArcontes.con
import io.github.ruddy2003.vestigium.ui.escenas.LuzArcontes.columna
import io.github.ruddy2003.vestigium.ui.escenas.LuzArcontes.punto
import io.github.ruddy2003.vestigium.ui.escenas.SitioArcontes.HORIZONTE
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.cerrado
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.suave
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.astros
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cielo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cirros
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.nube
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.nubes
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sol
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Estacion
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Lo lejano de la orilla: el cielo antiguo con sus estrellas, la Vía Láctea y la luna con su fase; las lomas de la orilla
 * norte y el Hermón; los montes de la otra orilla con sus barrancos («se encienden primero»); y el Arbel, la ladera larga
 * cortada a pico en una pared de caliza que mira al lago, con sus cuevas.
 */
internal object LejosArcontes {
    /** Las estrellas del cielo antiguo (x, y, brillo), las mismas cada noche; el lago las copia. */
    val ESTRELLAS: List<FloatArray> by lazy {
        val az = Azar(4711L)
        List(170) { floatArrayOf(az.entre(0f, ANCHO), az.entre(0f, HORIZONTE - 3f), az.real()) }
    }

    /** La Vía Láctea: una banda que cruza de arriba a la izquierda hacia el horizonte de la derecha. */
    fun viaLactea(x: Float): Float = 6f + 0.36f * x

    fun DrawScope.cielo(v: VistaArcontes) {
        val l = v.l
        cielo(l, HORIZONTE + 2f, v.semilla)
        if (l.noche > 0.3f) drawRect(Brush.verticalGradient(0f to ColorArcontes.CIELO_ANTIGUO.a(0.5f * l.noche), 0.7f to Color.Transparent, startY = 0f, endY = HORIZONTE),
            Offset.Zero, Size(ANCHO, HORIZONTE))
        estrellas(v)
        luna(v)
        astros(l.con(estrellas = 0f), HORIZONTE, v.semilla)                     // solo el sol: las estrellas y la luna son propias
        if (EscenaArcontes.estrellaQueCae(v.m)) estrellaQueCae(v)
        when (v.clima) {
            Clima.DESPEJADO -> cumulos(v, 0f, 1f)
            Clima.VIENTO -> { cirros(l, HORIZONTE, v.azar("cirros")); cumulos(v, 0f, 0.45f) }
            Clima.NUBES -> cumulos(v, 0.26f, 1.7f)
            Clima.LLUVIA, Clima.TORMENTA, Clima.NIEVE, Clima.NIEBLA, Clima.POLVO, Clima.SIN_CLIMA -> nubes(l, HORIZONTE, v.clima, v.semilla)
        }
    }

    /**
     * Los cúmulos, con volumen (las piezas de `paisaje/`, las del cuadro de Helénico), en tres filas que se alejan: chicos y
     * aplastados sobre los montes de enfrente, medianos en medio y uno o dos grandes arriba. Crecen con la hora: al alba,
     * pocos y chatos; a mediodía, grandes; por la tarde, torres que suben sobre la otra orilla. Cada día, otros ([cuantos]
     * los multiplica; [carga] los agrisa). Nunca tapan el sol, la luna ni la banderita.
     */
    private fun DrawScope.cumulos(v: VistaArcontes, carga: Float, cuantos: Float) {
        val l = v.l; val az = v.azar("cumulos"); val h = v.hora
        val crece = ((h - 6f) / 7f).coerceIn(0f, 1f)
        val torres = ((h - 14f) / 3f).coerceIn(0f, 1f) * (1f - ((h - 20f) / 2f).coerceIn(0f, 1f))
        val sol = l.sol(HORIZONTE); val luna = sitioLuna(v)
        fun libre(x: Float, y: Float, w: Float, alto: Float): Boolean {
            val caja = Rect(x - 7f, y - alto - 7f, x + w + 7f, y + 5f)
            if (l.noche < 0.7f && caja.contains(sol)) return false
            if (l.noche > 0.15f && caja.contains(luna)) return false
            return !caja.overlaps(Rect(10f, 8f, 46f, 60f))                          // la banderita
        }
        fun una(x: Float, y: Float, w: Float, alza: Float, lejos: Float) {
            if (libre(x, y, w, w * 0.42f * alza)) nube(l, x, y, w, az, carga * az.entre(0.7f, 1.2f), lejos, alza)
        }
        // Lejos, sobre los montes: de tarde, torres.
        val n0 = ((3 + az.entero(3)) * cuantos).toInt()
        repeat(n0) {
            val w = az.entre(16f, 26f) * (0.7f + 0.3f * crece) * (1f + 1.4f * torres)
            una(az.entre(150f, ANCHO - 20f), az.entre(101f, 107f), w, az.entre(0.7f, 1f) + 1.1f * torres, 0.8f)
        }
        // En medio.
        val n1 = ((1 + az.entero(3)) * cuantos * (0.5f + 0.5f * crece)).toInt()
        repeat(n1) { una(az.entre(130f, ANCHO - 60f), az.entre(72f, 88f), az.entre(30f, 48f) * (0.65f + 0.35f * crece), 0.75f + 0.45f * crece, 0.5f) }
        // Arriba, el grande (desde media mañana).
        if (crece > 0.35f) repeat(((1 + az.entero(2)) * minOf(cuantos, 1.4f)).toInt()) {
            una(az.entre(120f, ANCHO - 110f), az.entre(36f, 52f), az.entre(60f, 86f) * (0.6f + 0.4f * crece), 0.8f + 0.4f * crece, 0.25f)
        }
    }

    /** Las estrellas (puntos, nunca con brillos en cruz) y, sin luna, la Vía Láctea. */
    private fun DrawScope.estrellas(v: VistaArcontes) {
        val l = v.l
        val e = l.estrellas * (1f - l.nublado)
        if (e < 0.03f) return
        val apaga = 0.65f * v.luna                                                // la luna apaga las flojas
        val lactea = (e - 0.6f * v.luna).coerceIn(0f, 1f) * l.noche
        if (lactea > 0.1f) {
            val az = Azar(4712L)
            repeat(26) {
                val x = az.entre(-10f, ANCHO); val y = viaLactea(x) + az.entre(-8f, 8f)
                if (y < HORIZONTE - 4f) mancha(Offset(x, y), az.entre(14f, 30f), az.entre(5f, 10f), Color(0xFFC8C8E6), 0.07f * lactea)
            }
            repeat(220) {
                val x = az.entre(0f, ANCHO); val y = viaLactea(x) + (az.real() + az.real() - 1f) * 12f
                if (y < HORIZONTE - 3f) drawCircle(Color(0xFFE8E6F4).a(0.35f * lactea * az.real()), 0.35f, Offset(x, y))
            }
        }
        for (s in ESTRELLAS) {
            val b = s[2]; if (b < apaga) continue
            val cerca = (1f - s[1] / HORIZONTE).coerceIn(0f, 1f)
            val a = e * (0.3f + 0.7f * b) * (0.3f + 0.7f * cerca)
            drawCircle(lerp(Color(0xFFF6F2E6), Color(0xFFCFD8FF), (b * 7f) % 1f).a(a), 0.35f + 0.7f * b * b, Offset(s[0], s[1]))
        }
    }

    /** Dónde está la luna en el lienzo. */
    fun sitioLuna(v: VistaArcontes): Offset = Offset(v.l.lunaX * ANCHO, HORIZONTE * (1f - v.l.lunaAltura))

    /** La luna con su fase: creciente alumbrada a la derecha, menguante a la izquierda; la parte oscura, con la luz de la tierra. */
    private fun DrawScope.luna(v: VistaArcontes) {
        val l = v.l
        val ver = (((l.noche - 0.15f) / 0.5f).coerceIn(0f, 1f) * (1f - l.nublado * 0.9f) * (if (l.lunaAltura > -0.03f) 1f else 0f))
        if (ver < 0.03f) return
        val p = sitioLuna(v); val r = 6.5f
        val ilum = EscenaArcontes.iluminada(v.fase)
        drawCircle(Brush.radialGradient(listOf(Color(0xFFDDE6FF).a(0.32f * ver * ilum), Color.Transparent), p, r * 6f), r * 6f, p)
        val disco = Path().apply { addOval(Rect(p, r)) }
        val claro = Color(0xFFF2EEDD).a(ver); val oscuro = lerp(l.alto, Color(0xFF1C2240), 0.5f).a(0.94f * ver)
        drawCircle(claro, r, p)
        clipPath(disco) {
            val crece = v.fase < 0.5f
            val e = r * cos(2f * PI.toFloat() * v.fase)                               // > 0: menos de media luna
            val x0 = if (crece) p.x - r - 1f else p.x
            drawRect(oscuro, Offset(x0, p.y - r - 1f), Size(r + 1f, 2f * r + 2f))
            drawOval(if (e > 0f) oscuro else claro, Offset(p.x - kotlin.math.abs(e), p.y - r), Size(2f * kotlin.math.abs(e), 2f * r))
            drawCircle(Color(0xFFCFC8B4).a(0.5f * ver), 1.5f, p + Offset(2.2f, 1.2f))
            drawCircle(Color(0xFFCFC8B4).a(0.4f * ver), 1f, p + Offset(-1.8f, -2.2f))
        }
    }

    /** La estrella que cae sobre el Arbel (`cielos_30`): un trazo tendido que se apaga hacia atrás. */
    private fun DrawScope.estrellaQueCae(v: VistaArcontes) {
        val a = Offset(52f, 14f); val b = Offset(104f, 33f)
        drawLine(Brush.linearGradient(listOf(Color.Transparent, Color(0xFFF4F0FF).a(0.9f)), a, b), a, b, 1.1f, StrokeCap.Round)
        drawCircle(Color.White, 1.1f, b)
    }

    // ---------------------------------------------------------------- Los montes

    /**
     * Lo lejano en tres capas que se aclaran y azulean: delante, las lomas del norte y la otra orilla (de medio tono, con su
     * escarpe en luz y sombra); detrás, una sierra más pálida y azul, que asoma por encima; y al fondo, el Hermón, blanco y
     * nítido en los días claros.
     */
    fun DrawScope.montes(v: VistaArcontes) {
        if (EscenaArcontes.seVeElHermon(v.m)) hermon(v)
        sierra(v)
        lomas(v)
        otraOrilla(v)
    }

    /** La sierra de la segunda capa: una línea larga y baja, detrás de la otra orilla y por delante del Hermón. */
    private val SIERRA = listOf(Offset(196f, 112f), Offset(214f, 107.6f), Offset(232f, 105.2f), Offset(250f, 103f), Offset(266f, 101.6f), Offset(282f, 101f),
        Offset(298f, 100.2f), Offset(314f, 99.6f), Offset(330f, 98.2f), Offset(346f, 96.6f), Offset(362f, 95.8f), Offset(382f, 96.2f))

    /** La segunda capa: pálida y azul, casi sin forma; solo el filo de la cumbre un poco más claro y las cañadas, apenas. */
    private fun DrawScope.sierra(v: VistaArcontes) {
        val forma = Path().apply { addPath(suave(SIERRA)); lineTo(382f, 122f); lineTo(196f, 122f); close() }
        val propio = lerp(ColorArcontes.LOMA, Color(0xFFB2C0DC), 0.55f); val lejos = 0.86f
        drawPath(forma, Brush.verticalGradient(0f to v.p.medio(propio, lejos), 1f to lerp(v.p.medio(propio, lejos), v.l.bruma, 0.4f), startY = 96f, endY = 116f))
        clipPath(forma) {
            for (x in listOf(244f, 276f, 318f, 352f)) {
                val cima = yEn(SIERRA, x)
                drawPath(suave(listOf(Offset(x, cima + 1f), Offset(x + 1.4f, cima + 1.5f), Offset(x + 4f, cima + 9f), Offset(x - 5f, cima + 9f)), cerrar = true, tension = 0.3f), v.p.sombra(propio, lejos).a(0.25f))
            }
        }
        if (v.noche > 0.4f) drawPath(suave(SIERRA), ColorArcontes.LUNA.a(0.12f * v.frio), style = Stroke(0.6f))
    }

    /**
     * Las lomas de la orilla norte, detrás de la torre: de medio tono, como la otra orilla (son la misma capa), con pocos planos
     * grandes: las caras al sol y los barrancos anchos en sombra. Son el fondo contra el que la torre se lee clara.
     */
    private fun DrawScope.lomas(v: VistaArcontes) {
        val forma = Path().apply { addPath(suave(SitioArcontes.LOMAS)); lineTo(322f, 124f); lineTo(150f, 124f); close() }
        val propio = lerp(ColorArcontes.OLIVO, ColorArcontes.LOMA, 0.55f); val lejos = 0.48f
        drawPath(forma, Brush.verticalGradient(0f to v.p.medio(propio, lejos), 1f to v.p.medio(lerp(propio, ColorArcontes.OLIVO, 0.35f), lejos - 0.08f), startY = 104f, endY = 121f))
        clipPath(forma) {
            for ((x, w) in listOf(174f to 9f, 203f to 13f, 233f to 12f, 262f to 10f)) {
                val cima = yEn(SitioArcontes.LOMAS, x)
                drawPath(suave(listOf(Offset(x, cima + 0.5f), Offset(x + 2.4f, cima + 1f), Offset(x + w * 0.4f, 123f), Offset(x - w * 0.7f, 123f)), cerrar = true, tension = 0.3f), v.p.sombra(propio, lejos).a(0.6f))
                drawPath(suave(listOf(Offset(x + 2.4f, cima + 1f), Offset(x + w + 1f, cima + 2.4f), Offset(x + w * 1.5f, 123f), Offset(x + w * 0.4f, 123f)), cerrar = true, tension = 0.3f), v.p.luz(propio, lejos).a(0.32f))
            }
        }
        if (v.noche > 0.4f) drawPath(suave(SitioArcontes.LOMAS), ColorArcontes.LUNA.a(0.16f * v.frio), style = Stroke(0.6f))
    }

    /** La y de una línea de puntos (de izquierda a derecha) en [x]. */
    fun yEn(ps: List<Offset>, x: Float): Float {
        for (i in 0 until ps.size - 1) if (x >= ps[i].x && x <= ps[i + 1].x) return ps[i].y + (ps[i + 1].y - ps[i].y) * (x - ps[i].x) / (ps[i + 1].x - ps[i].x)
        return if (x < ps.first().x) ps.first().y else ps.last().y
    }

    /** La x de una línea de puntos (que baja) a la altura [y]. */
    private fun xEn(ps: List<Offset>, y: Float): Float {
        for (i in 0 until ps.size - 1) { val a = ps[i]; val b = ps[i + 1]; if ((y - a.y) * (y - b.y) <= 0f && a.y != b.y) return a.x + (b.x - a.x) * (y - a.y) / (b.y - a.y) }
        return if (y < ps.first().y) ps.first().x else ps.last().x
    }

    /**
     * El Hermón, al fondo, por encima de todo: una mole ancha y lejana, de roca azul pálida, y la nieve en manto que baja según
     * el mes (en enero y febrero, casi toda la mole blanca), blanca y de borde nítido, con su cara de sombra; de noche, un
     * fantasma claro.
     */
    private fun DrawScope.hermon(v: VistaArcontes) {
        val forma = Path().apply { addPath(suave(SitioArcontes.HERMON)); lineTo(326f, 122f); lineTo(166f, 122f); close() }
        val roca = lerp(ColorArcontes.MONTE, Color(0xFFA8B6D6), 0.6f)
        drawPath(forma, Brush.verticalGradient(0f to v.p.lado(roca, 0.88f, alReves = true), 1f to lerp(v.p.medio(roca, 0.92f), v.l.bruma, 0.45f), startY = 94f, endY = 118f))
        val az = Azar(1351L)
        clipPath(forma) {
            repeat(9) { i ->
                val x = 184f + 15f * i + az.entre(-3f, 3f); val y0 = 97f + kotlin.math.abs(x - 248f) * 0.12f
                drawLine(v.p.sombra(roca, 0.88f).a(0.28f), Offset(x, y0), Offset(x + az.entre(-2f, 2f), y0 + az.entre(6f, 11f)), az.entre(0.8f, 1.6f), StrokeCap.Round)
            }
            val n = EscenaArcontes.nieveDelHermon(v.m)
            if (n > 0.01f) {
                val hasta = 95f + 21f * n
                val nieve = lerp(lerp(v.p.luz(ColorArcontes.SAL, 0.3f), Color(0xFFF6F7FC), 0.45f * v.r.dia), Color(0xFFE6ECFF), 0.3f * v.noche)
                val borde = (0..26).map { i -> val x = 164f + 6.4f * i; Offset(x, hasta + 1.4f * kotlin.math.sin(i * 1.9f) + (if (i % 3 == 0) 2.6f * n else 0f)) }
                drawPath(cerrado(listOf(Offset(160f, 90f), Offset(332f, 90f)) + borde.reversed()), nieve)
                // La cara de sombra (al este, a la derecha del lomo) y los barrancos que cortan el manto.
                drawPath(cerrado(listOf(Offset(262f, 96f), Offset(332f, 96f), Offset(332f, 122f), Offset(290f, 122f))), v.p.sombra(lerp(ColorArcontes.SAL, Color(0xFF9AAAD0), 0.3f), 0.5f).a(0.32f))
                repeat(7) { i -> val x = 196f + 18f * i + az.entre(-3f, 3f); drawLine(v.p.sombra(roca, 0.8f).a(0.4f), Offset(x, hasta - 4f), Offset(x + 1f, hasta + 2f), 1f, StrokeCap.Round) }
            }
        }
        if (v.noche > 0.4f) drawPath(suave(SitioArcontes.HERMON), ColorArcontes.LUNA.a(0.22f * v.frio), style = Stroke(0.7f))
    }

    /**
     * La otra orilla, la capa de delante de lo lejano: el escarpe del este, de medio tono, con sus lomos al sol y sus barrancos,
     * cuñas anchas de sombra que bajan al agua (no rayas); más pálido hacia el norte. Al pie, un pueblo lejano, tres motas
     * claras. El filo encendido al alba, lo último que se apaga al atardecer.
     */
    private fun DrawScope.otraOrilla(v: VistaArcontes) {
        val l = v.l
        val forma = Path().apply { addPath(suave(SitioArcontes.MONTES)); lineTo(382f, 121f); lineTo(252f, 121f); close() }
        val propio = lerp(ColorArcontes.MONTE, ColorArcontes.OLIVO, 0.3f); val lejos = 0.5f
        drawPath(forma, Brush.verticalGradient(0f to v.p.medio(propio, lejos), 1f to v.p.medio(lerp(propio, ColorArcontes.RASTROJO, 0.2f), lejos),
            startY = 100f, endY = 120f))
        clipPath(forma) {
            for ((x, w) in listOf(266f to 6f, 287f to 9f, 309f to 7f, 331f to 10f, 352f to 8f, 371f to 9f)) {
                val cima = yEn(SitioArcontes.MONTES, x)
                drawPath(suave(listOf(Offset(x, cima + 1.5f), Offset(x + 1.6f, cima + 2f), Offset(x + w * 0.45f, 121f), Offset(x - w * 0.55f, 121f)), cerrar = true, tension = 0.3f),
                    v.p.sombra(propio, lejos).a(0.62f))
                drawPath(suave(listOf(Offset(x - 1f, cima + 1.6f), Offset(x - w * 0.55f, 121f), Offset(x - w * 1.6f, 121f), Offset(x - w * 0.9f, cima + 2.4f)), cerrar = true, tension = 0.3f),
                    v.p.lado(propio, lejos, alReves = true).a(0.38f))
            }
            // Lo del norte, más lejos: un poco más claro y más azul.
            drawRect(Brush.horizontalGradient(0f to l.bruma.a(0.3f * (1f - 0.6f * v.noche)), 1f to l.bruma.a(0f), startX = 252f, endX = 320f), Offset(250f, 98f), Size(72f, 24f))
            if (v.r.dia > 0.3f) for ((x, w) in listOf(337.5f to 1.6f, 340.4f to 1.1f, 343f to 1.4f)) drawRect(l.tono(ColorArcontes.SAL, 0.55f), Offset(x, 118.3f), Size(w, 0.9f))   // el pueblo lejano
            val h = v.sombra.hora
            val alba = (1f - kotlin.math.abs(h - 6.2f) / 0.9f).coerceIn(0f, 1f) * LuzArcontes.sol(l)
            val tarde = ((h - 18.8f) / 0.8f).coerceIn(0f, 1f) * ((20.3f - h) / 0.4f).coerceIn(0f, 1f) * v.sombra.cuanta
            if (tarde > 0.02f) drawRect(lerp(l.solColor, Color(0xFFFF9A6E), 0.5f).a(0.4f * tarde), Offset(250f, 98f), Size(132f, 23f), blendMode = BlendMode.Screen)
            if (alba > 0.02f) drawPath(suave(SitioArcontes.MONTES), lerp(l.solColor, Color.White, 0.3f).a(0.8f * alba), style = Stroke(1.2f))
        }
        if (v.noche > 0.4f) drawPath(suave(SitioArcontes.MONTES), ColorArcontes.LUNA.a(0.18f * v.frio), style = Stroke(0.8f))
    }

    // ---------------------------------------------------------------- El Arbel

    /** El color de la ladera por la estación: verde en invierno y en primavera (las lluvias), pajiza en verano, parda en otoño. */
    private fun ladera(e: Estacion): Color = when (e) {
        Estacion.INVIERNO -> lerp(lerp(ColorArcontes.CEBADA, ColorArcontes.OLIVO, 0.35f), ColorArcontes.CANA_VERDE, 0.2f)          // verde de verdad: llueve
        Estacion.PRIMAVERA -> lerp(lerp(ColorArcontes.CEBADA, ColorArcontes.CANA_VERDE, 0.35f), ColorArcontes.CEBADA_MADURA, 0.12f)
        Estacion.VERANO -> lerp(ColorArcontes.RASTROJO, ColorArcontes.TIERRA, 0.3f)
        else -> lerp(ColorArcontes.TIERRA, ColorArcontes.RASTROJO, 0.4f)           // el otoño (el templado del norte no tiene otras)
    }

    fun DrawScope.arbel(v: VistaArcontes) {
        val p = v.p; val lejos = 0.34f
        val silueta = Path().apply { addPath(suave(SitioArcontes.ARBEL)); lineTo(186f, 127f); lineTo(-2f, 127f); close() }
        val talud = cerrado(SitioArcontes.TALUD + listOf(Offset(229f, 126f), Offset(120f, 126f)))
        val color = ladera(v.m.ficha.estacion)
        drawPath(silueta, Brush.verticalGradient(0f to p.frente(lerp(color, ColorArcontes.CALIZA, 0.3f), lejos), 0.5f to p.frente(color, lejos), 1f to p.medio(lerp(color, ColorArcontes.OLIVO, 0.35f), 0.25f),
            startY = 40f, endY = 126f))
        clipPath(silueta) { relieve(v, color); texturaLadera(v, color) }
        pared(v)
        derrubios(v, talud)
        // A contraluz (el sol se pone detrás) y de noche, el monte es una silueta: se oscurece entero, la pared y el talud también.
        val contra = (((v.sombra.hora - 17.6f) / 1.4f).coerceIn(0f, 1f) * (1f - v.noche) * 0.4f + 0.5f * v.noche) * (1f - 0.5f * v.l.nublado)
        if (contra > 0.02f) { val sombra = lerp(Color(0xFF2E2846), ColorArcontes.CIELO_ANTIGUO, v.noche).a(contra); drawPath(silueta, sombra); drawPath(talud, sombra) }
        // El canto: con el sol detrás, al caer la tarde, arde.
        val arde = ((v.sombra.hora - 18.2f) / 0.5f).coerceIn(0f, 1f) * ((19.6f - v.sombra.hora) / 0.5f).coerceIn(0f, 1f) * LuzArcontes.sol(v.l)
        if (arde > 0.02f) {
            drawPath(suave(SitioArcontes.ARBEL), lerp(v.l.solColor, Color.White, 0.35f).a(0.9f * arde), style = Stroke(1.3f))
            drawPath(suave(SitioArcontes.ARBEL), v.l.solColor.a(0.25f * arde), style = Stroke(5f), blendMode = BlendMode.Screen)
        }
        if (v.noche > 0.4f) {
            // De noche, la forma: el filo de luna en el cantil y en los planos de la pared, las bocas de las cuevas apenas.
            val luna = (0.25f + 0.3f * v.luna) * v.frio
            drawPath(suave(SitioArcontes.ARBEL.takeLast(12)), ColorArcontes.LUNA.a(luna), style = Stroke(1f))
            drawPath(suave(SitioArcontes.ARBEL.take(12)), ColorArcontes.LUNA.a(luna * 0.5f), style = Stroke(0.6f))
            drawPath(suave(SitioArcontes.TALUD), ColorArcontes.LUNA.a(luna * 0.4f), style = Stroke(0.6f))
            clipPath(cerrado(SitioArcontes.ARBEL.filter { it.x >= 106f } + SitioArcontes.CANTO_PARED.reversed())) {
                drawPath(planoDeFrente(), ColorArcontes.LUNA.a(luna * 0.2f))
                drawPath(suave(QUIEBRO.indices.map { quiebro(it) }), ColorArcontes.LUNA.a(luna * 0.7f), style = Stroke(0.6f))
            }
            for (c in SitioArcontes.CUEVAS) drawLine(ColorArcontes.LUNA.a(luna * 0.6f), Offset(c[0] - c[2], c[1] + c[3] + 0.4f), Offset(c[0] + c[2], c[1] + c[3] + 0.4f), 0.5f)
        }
    }

    /**
     * El relieve de la loma, en formas grandes: dos lomos que bajan de la meseta hacia quien mira, cada uno con su cara al sol
     * (la de la derecha) y su cara en sombra (la de la izquierda, la vaguada), anchos abajo y que se afinan arriba.
     */
    private fun DrawScope.relieve(v: VistaArcontes, color: Color) {
        val p = v.p
        for ((arriba, abajo) in listOf(Offset(52f, 51.8f) to Offset(28f, 116f), Offset(96f, 46f) to Offset(78f, 114f))) {
            fun cresta(t: Float, lado: Float) = Offset(arriba.x + (abajo.x - arriba.x) * t + lado * (2f + 20f * t) + 3f * sin(t * 5f), arriba.y + (abajo.y - arriba.y) * t)
            val ts = (0..6).map { it / 6f }
            val sombra = suave(ts.map { cresta(it, 0f) } + ts.reversed().map { cresta(it, -1f) }, cerrar = true, tension = 0.4f)
            drawPath(sombra, Brush.verticalGradient(0f to p.sombra(lerp(color, ColorArcontes.OLIVO, 0.45f), 0.32f).a(0.55f), 1f to p.sombra(lerp(color, ColorArcontes.OLIVO, 0.45f), 0.32f).a(0.3f), startY = arriba.y, endY = abajo.y))
            val luz = suave(ts.map { cresta(it, 0f) } + ts.reversed().map { cresta(it, 0.9f) }, cerrar = true, tension = 0.4f)
            drawPath(luz, Brush.verticalGradient(0f to p.luz(lerp(color, ColorArcontes.CALIZA, 0.25f), 0.32f).a(0.4f), 1f to p.luz(color, 0.32f).a(0.12f), startY = arriba.y, endY = abajo.y))
        }
    }

    /** La y de un bancal de piedra seca que sigue la curva de la loma a [baja] unidades de su silueta. */
    private fun bancal(x: Float, baja: Float): Float = alturaArbel(x) + baja + 2.2f * sin(x * 0.045f + baja)

    /**
     * Lo poco que se lee a tamaño de teléfono en la ladera: el labio de caliza de la meseta, el matorral en cinco corros
     * (más en las vaguadas), dos bancales de piedra seca que siguen la curva de la loma con su franja de campo encima, y en
     * primavera las anémonas rojas al pie del bancal de abajo.
     */
    private fun DrawScope.texturaLadera(v: VistaArcontes, color: Color) {
        val az = Azar(733L); val p = v.p
        // El labio de la meseta: la caliza que asoma bajo el borde, una línea clara rota en tres.
        for ((x0, x1) in listOf(16f to 42f, 48f to 76f, 82f to 104f)) {
            val pts = (0..5).map { j -> val x = x0 + (x1 - x0) * j / 5f; Offset(x, alturaArbel(x) + 2.2f + az.entre(-0.3f, 0.4f)) }
            drawPath(suave(pts), p.luz(ColorArcontes.CALIZA, 0.35f).a(0.45f), style = Stroke(1.1f, cap = StrokeCap.Round))
        }
        // Los bancales: la franja de campo encima, el muro de piedra seca (la cara de arriba al sol, la sombra debajo), roto.
        val campo = when (v.m.ficha.estacion) {
            Estacion.INVIERNO -> lerp(ColorArcontes.CEBADA, ColorArcontes.OLIVO, 0.15f)
            Estacion.PRIMAVERA -> ColorArcontes.CEBADA_MADURA
            Estacion.VERANO -> lerp(ColorArcontes.RASTROJO, ColorArcontes.CEBADA_MADURA, 0.3f)
            else -> lerp(ColorArcontes.TIERRA, ColorArcontes.RASTROJO, 0.3f)
        }
        for ((baja, tramos) in listOf(30f to listOf(4f to 44f, 50f to 100f), 47f to listOf(-2f to 58f, 64f to 106f))) {
            for ((x0, x1) in tramos) {
                val muro = (0..10).map { j -> val x = x0 + (x1 - x0) * j / 10f; Offset(x, bancal(x, baja)) }
                drawPath(cerrado(muro + muro.reversed().map { it + Offset(0f, -5f) }), p.frente(campo, 0.3f).a(0.28f))
                drawPath(suave(muro.map { it + Offset(0f, 1f) }), p.sombra(lerp(color, ColorArcontes.OLIVO, 0.5f), 0.3f).a(0.55f), style = Stroke(1.2f, cap = StrokeCap.Round))
                drawPath(suave(muro), p.luz(lerp(ColorArcontes.CALIZA, color, 0.3f), 0.3f).a(0.6f), style = Stroke(0.7f, cap = StrokeCap.Round))
            }
        }
        // El matorral, en corros: manchas oscuras con su lado de luz arriba a la derecha.
        val mata = lerp(color, ColorArcontes.OLIVO, 0.7f)
        for (c in listOf(Offset(22f, 30f), Offset(44f, 14f), Offset(66f, 38f), Offset(90f, 20f), Offset(102f, 44f))) {
            repeat(6) {
                val x = c.x + az.entre(-8f, 8f); val y = alturaArbel(x) + c.y + az.entre(-3f, 3f)
                val rx = az.entre(1.8f, 3.6f); val ry = rx * 0.55f
                drawOval(p.sombra(mata, 0.3f).a(0.85f), Offset(x - rx, y - ry), Size(2f * rx, 2f * ry))
                drawOval(p.medio(mata, 0.3f).a(0.7f), Offset(x - rx * 0.55f, y - ry * 1.05f), Size(rx * 1.2f, ry * 1.1f))
            }
        }
        // En primavera, las anémonas rojas en corros al pie del bancal de abajo.
        if (v.m.ficha.estacion == Estacion.PRIMAVERA) for (cx in listOf(14f, 38f, 74f, 98f)) {
            val cy = bancal(cx, 47f) + 2.5f
            repeat(12) { drawCircle(p.medio(ColorArcontes.ANEMONA, 0.22f).a(0.85f), az.entre(0.35f, 0.7f), Offset(cx + az.entre(-5f, 5f), cy + az.entre(-1.2f, 1.4f))) }
        }
    }

    /** La y de la silueta del Arbel en [x]. */
    fun alturaArbel(x: Float): Float {
        val s = SitioArcontes.ARBEL
        for (i in 0 until s.size - 1) if (x >= s[i].x && x <= s[i + 1].x) return s[i].y + (s[i + 1].y - s[i].y) * (x - s[i].x) / (s[i + 1].x - s[i].x)
        return if (x < 0f) s.first().y else 125f
    }

    /** El flanco del Arbel, de la cumbre al pie (la silueta de la pared). */
    private val FLANCO by lazy { SitioArcontes.ARBEL.filter { it.x >= 126f } }

    /**
     * El quiebro de la pared, fila a fila (cada 4 unidades desde y 40): la parte del ancho, del canto de la izquierda a la
     * silueta, donde la roca dobla. Con dos saltos: la arista no es de regla.
     */
    private val QUIEBRO = floatArrayOf(0.46f, 0.45f, 0.44f, 0.43f, 0.42f, 0.41f, 0.4f, 0.4f, 0.41f, 0.45f, 0.47f, 0.46f, 0.46f,
        0.49f, 0.51f, 0.52f, 0.52f, 0.54f, 0.55f, 0.56f, 0.56f, 0.57f)

    private fun fila(j: Int): Float = 40f + 4f * j
    private fun quiebro(j: Int): Offset {
        val y = fila(j); val a = xEn(SitioArcontes.CANTO_PARED, y); val b = xEn(FLANCO, y)
        return Offset(a + (b - a) * QUIEBRO[j], y)
    }

    /** El plano de frente (mira a quien mira, al sur) y el del lago (al este), del canto a la arista y de la arista a la silueta. */
    private fun planoDeFrente(): Path = cerrado(QUIEBRO.indices.map { Offset(xEn(SitioArcontes.CANTO_PARED, fila(it)) - 3f, fila(it)) } + QUIEBRO.indices.reversed().map { quiebro(it) })
    private fun planoDelLago(): Path = cerrado(QUIEBRO.indices.map { quiebro(it) } + QUIEBRO.indices.reversed().map { Offset(xEn(FLANCO, fila(it)) + 3f, fila(it)) })

    /** Las fisuras grandes: la parte del ancho de su plano (0, el canto; 1, la arista), la fila de arriba y la de abajo, y si van en el de frente. */
    private val FISURAS = listOf(Triple(0.34f, 2 to 12, true), Triple(0.62f, 10 to 19, true), Triple(0.5f, 5 to 15, false))

    /**
     * La pared de caliza, que mira al este: una sola roca con un quiebro. El plano de frente, grande y ocre, al sol desde media
     * mañana (a mediodía, un punto más oscuro y más cálido que la cal del pueblo: el claro del plano medio es el pueblo); el
     * del lago, rosa, al sol del alba y en sombra desde media mañana; entre los dos, la arista clara. Dentro de cada plano,
     * los estratos como líneas quebradas y sueltas, dos o tres fisuras grandes con su sombra, y las cuevas en corros en el
     * plano del lago, bocas hondas con el labio de abajo alumbrado. Por la tarde, toda en su sombra, violeta.
     */
    private fun DrawScope.pared(v: VistaArcontes) {
        val p = v.p; val lejos = 0.3f; val h = v.sombra.hora
        val cara = cerrado(SitioArcontes.ARBEL.filter { it.x >= 106f } + SitioArcontes.CANTO_PARED.reversed())
        val detras = (v.mediodia * 1.6f).coerceIn(0f, 1f)
        val tarde = ((h - 14.5f) / 1.5f).coerceIn(0f, 1f)
        fun violeta(c: Color, k: Float) = lerp(lerp(p.sombra(c, lejos), Color(0xFF2E2846), 0.25f), p.medio(c, lejos), k)
        fun frente(c: Color) = lerp(lerp(lerp(p.frente(c, lejos), p.sombra(c, lejos), 0.3f), lerp(p.luz(c, lejos), p.medio(c, lejos), 0.72f), detras), violeta(c, 0.2f), tarde)
        fun lago(c: Color) = lerp(lerp(p.lado(c, lejos), lerp(p.sombra(lerp(c, ColorArcontes.CALIZA_SOMBRA, 0.35f), lejos), Color(0xFF4A4250), 0.12f), detras), violeta(c, 0f), tarde)
        val ocre = lerp(ColorArcontes.CALIZA_OCRE, Color(0xFFC2905A), 0.5f); val rosa = ColorArcontes.CALIZA_ROSA
        val deFrente = planoDeFrente(); val delLago = planoDelLago()
        val alba = (1f - kotlin.math.abs(h - 6.3f) / 1.2f).coerceIn(0f, 1f) * LuzArcontes.sol(v.l)
        clipPath(cara) {
            drawPath(deFrente, Brush.verticalGradient(0f to frente(lerp(ocre, ColorArcontes.CALIZA, 0.3f)), 0.55f to frente(lerp(ocre, rosa, 0.25f)), 1f to frente(lerp(ocre, ColorArcontes.CALIZA_SOMBRA, 0.45f)), startY = 44f, endY = 118f))
            drawPath(delLago, Brush.verticalGradient(0f to lago(lerp(rosa, ColorArcontes.CALIZA, 0.25f)), 0.55f to lago(rosa), 1f to lago(lerp(rosa, ColorArcontes.CALIZA_SOMBRA, 0.5f)), startY = 44f, endY = 118f))
            if (alba > 0.02f) clipPath(delLago) {
                drawRect(Brush.verticalGradient(0f to Color(0xFFFFB08A).a(0.45f * alba), 1f to Color(0xFFFFD88A).a(0.25f * alba), startY = 40f, endY = 120f), Offset(104f, 40f), Size(90f, 82f), blendMode = BlendMode.Screen)
            }
            val azul = Color(0xFF2E2846)
            // Los estratos: en cada plano, la capa que sale deja una línea de sombra quebrada y suelta, que salta en la arista.
            val az = Azar(737L)
            for (i in 0 until 6) {
                val y0 = 50f + i * 11.5f + az.entre(-1.5f, 1.5f)
                for (deLago in listOf(false, true)) {
                    val j = ((y0 - 40f) / 4f).toInt().coerceIn(0, QUIEBRO.size - 1)
                    val a = if (deLago) quiebro(j).x + 1.2f else xEn(SitioArcontes.CANTO_PARED, y0) + 1f
                    val b = if (deLago) xEn(FLANCO, y0) - 0.6f else quiebro(j).x - 1f
                    val linea = if (deLago) lerp(lago(ColorArcontes.CALIZA_SOMBRA), azul, 0.3f).a(0.42f) else lerp(frente(ColorArcontes.CALIZA_SOMBRA), azul, 0.2f).a(0.55f)
                    var x = a + az.entre(0f, 2.5f); val baja = if (deLago) 1.4f else 0f
                    while (x < b - 1.5f) {
                        val largo = az.entre(2.5f, 6f).coerceAtMost(b - x); val dy = az.entre(-0.5f, 0.5f)
                        val q0 = Offset(x, y0 + baja + 0.07f * (x - a) + dy); val q1 = Offset(x + largo, q0.y + 0.07f * largo + az.entre(-0.4f, 0.4f))
                        drawLine(linea, q0, q1, az.entre(0.45f, 0.8f), StrokeCap.Round)
                        if (!deLago && detras > 0.1f) drawLine(p.luz(ColorArcontes.CALIZA, lejos).a(0.35f * detras * (1f - tarde)), q0 + Offset(0f, -0.6f), q1 + Offset(0f, -0.6f), 0.4f, StrokeCap.Round)
                        x += largo + az.entre(1.5f, 4.5f)
                    }
                }
            }
            // Las fisuras grandes: una raya honda y quebrada, con su sombra al lado contrario del sol y el filo alumbrado del otro.
            for ((s, filas, enFrente) in FISURAS) {
                val pts = (filas.first..filas.second).map { j ->
                    val y = fila(j); val q = quiebro(j).x
                    val a = if (enFrente) xEn(SitioArcontes.CANTO_PARED, y) else q; val b = if (enFrente) q else xEn(FLANCO, y)
                    Offset(a + (b - a) * s + 0.7f * sin(j * 2.1f + s * 5f), y)
                }
                val tono = if (enFrente) frente(ColorArcontes.CALIZA_SOMBRA) else lago(ColorArcontes.CALIZA_SOMBRA)
                // La sombra: una cuña que se ensancha en medio y se cierra en las puntas; la raya honda, solo en el tramo de en medio.
                val n = pts.size - 1
                val cuna = pts.mapIndexed { i, q -> q + Offset(-2.6f * sin(PI.toFloat() * i / n), 0f) } + pts.reversed().map { it + Offset(0.3f, 0f) }
                drawPath(suave(cuna, cerrar = true, tension = 0.4f), lerp(tono, azul, 0.25f).a(0.5f))
                drawPath(suave(pts.subList(n / 4, n - n / 4 + 1)), lerp(tono, ColorArcontes.BREA, 0.45f).a(0.7f), style = Stroke(0.6f, cap = StrokeCap.Round))
            }
            // Las cuevas: la visera en sombra encima, la boca honda y el labio de abajo alumbrado.
            for (c in SitioArcontes.CUEVAS) {
                val ctr = Offset(c[0], c[1])
                val boca = cerrado(listOf(ctr + Offset(-c[2], c[3] * 0.85f), ctr + Offset(-c[2] * 0.85f, -c[3] * 0.3f), ctr + Offset(-c[2] * 0.25f, -c[3]),
                    ctr + Offset(c[2] * 0.55f, -c[3] * 0.8f), ctr + Offset(c[2], c[3] * 0.15f), ctr + Offset(c[2] * 0.75f, c[3])))
                drawOval(lerp(lago(ColorArcontes.CALIZA_SOMBRA), azul, 0.3f).a(0.45f), Offset(ctr.x - c[2] * 1.35f, ctr.y - c[3] * 1.6f), Size(c[2] * 2.7f, c[3] * 1.4f))
                drawPath(boca, lerp(lago(ColorArcontes.CALIZA_OCRE), ColorArcontes.BREA, 0.65f))
                drawLine(lerp(lago(ColorArcontes.CALIZA), p.luz(ColorArcontes.CALIZA, lejos), 0.55f * (1f - 0.6f * tarde)), Offset(ctr.x - c[2] * 0.95f, ctr.y + c[3] + 0.45f), Offset(ctr.x + c[2] * 0.8f, ctr.y + c[3] + 0.3f), 0.8f, StrokeCap.Round)
            }
            // La arista: el canto donde dobla la roca, que coge la luz.
            drawPath(suave(QUIEBRO.indices.map { quiebro(it) + Offset(-0.35f, 0f) }), lerp(frente(ColorArcontes.CALIZA), Color.White, 0.2f).a(0.75f), style = Stroke(0.6f))
        }
    }

    /**
     * El talud de derrubios al pie de la pared, que baja hasta la torre por detrás del pueblo: piedra suelta parda y oscura,
     * más clara arriba, con matas en corros. Es el fondo oscuro contra el que se leen las casas de arriba.
     */
    private fun DrawScope.derrubios(v: VistaArcontes, talud: Path) {
        val p = v.p; val lejos = 0.22f
        val piedra = lerp(ColorArcontes.CALIZA_SOMBRA, ColorArcontes.TIERRA, 0.55f); val mata = lerp(ColorArcontes.OLIVO, ColorArcontes.HIGUERA, 0.5f)
        drawPath(talud, Brush.verticalGradient(0f to p.medio(piedra, lejos), 0.45f to p.sombra(lerp(piedra, mata, 0.4f), lejos), 1f to p.sombra(lerp(piedra, mata, 0.6f), lejos), startY = 99f, endY = 124f))
        val az = Azar(735L)
        clipPath(talud) {
            // La luz en las caras de piedra que miran arriba, a manchas anchas.
            repeat(7) { val x = az.entre(130f, 222f); val y = SitioArcontes.TALUD.let { yEn(it, x) } + az.entre(1.5f, 6f); mancha(Offset(x, y), az.entre(5f, 10f), az.entre(1.2f, 2.2f), p.luz(piedra, lejos), 0.32f) }
            // Las matas, en corros: oscuras, con su lado de luz.
            repeat(16) {
                val x = az.entre(150f, 228f); val y = yEn(SitioArcontes.TALUD, x) + az.entre(2f, 9f); val r = az.entre(1.4f, 2.8f)
                drawOval(p.sombra(mata, lejos), Offset(x - r * 1.2f, y - r * 0.8f), Size(r * 2.4f, r * 1.6f))
                drawOval(p.medio(mata, lejos), Offset(x - r * 0.9f + (if (p.solALaDerecha) 0.4f else -0.4f), y - r * 0.85f), Size(r * 1.6f, r * 1f))
            }
        }
    }

    /** Las luces que no son del pueblo: el punto de la cueva en la pared y la luz blanca del monte del norte, con su punto en el agua. */
    fun DrawScope.lucesDelMonte(v: VistaArcontes) {
        if (EscenaArcontes.puntoDeLaCueva(v.m)) punto(SitioArcontes.PUNTO_CUEVA, 0.55f, 0.9f)
        if (EscenaArcontes.luzDelMonte(v.m)) {
            val en = Offset(287f, 117.4f)
            drawCircle(Brush.radialGradient(listOf(Color(0xFFF4F1FF).a(0.5f), Color.Transparent), en, 6f), 6f, en)
            drawLine(Color(0xFFF8F6FF), en + Offset(0f, -0.9f), en + Offset(0f, 0.9f), 0.9f, StrokeCap.Round)
            columna(Offset(287f, 125.5f), 12f, 0.55f, Color(0xFFE8E6FF))
        }
    }
}
