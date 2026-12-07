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

    fun DrawScope.montes(v: VistaArcontes) {
        if (EscenaArcontes.seVeElHermon(v.m)) hermon(v)
        lomas(v)
        otraOrilla(v)
    }

    /**
     * Las lomas de la orilla norte, la primera capa de lo lejano: verde gris, de medio tono (más oscuras que la otra orilla y
     * que el Hermón), con pocos planos grandes: las caras al sol y los barrancos anchos en sombra.
     */
    private fun DrawScope.lomas(v: VistaArcontes) {
        val forma = Path().apply { addPath(suave(SitioArcontes.LOMAS)); lineTo(322f, 124f); lineTo(150f, 124f); close() }
        val propio = lerp(ColorArcontes.OLIVO, ColorArcontes.LOMA, 0.5f); val lejos = 0.5f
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
     * El Hermón, detrás de las lomas: una mole azulada y lejana, con sus barrancos apenas, y la nieve en manto que baja
     * según el mes (en enero y febrero, casi toda la mole blanca); de noche, un fantasma claro.
     */
    private fun DrawScope.hermon(v: VistaArcontes) {
        val forma = Path().apply { addPath(suave(SitioArcontes.HERMON)); lineTo(326f, 122f); lineTo(166f, 122f); close() }
        val roca = lerp(ColorArcontes.MONTE, Color(0xFF8C9CC0), 0.5f)
        drawPath(forma, Brush.verticalGradient(0f to v.p.lado(roca, 0.86f, alReves = true), 1f to lerp(v.p.medio(roca, 0.9f), v.l.bruma, 0.35f), startY = 94f, endY = 118f))
        val az = Azar(1351L)
        clipPath(forma) {
            repeat(9) { i ->
                val x = 184f + 15f * i + az.entre(-3f, 3f); val y0 = 97f + kotlin.math.abs(x - 248f) * 0.12f
                drawLine(v.p.sombra(roca, 0.86f).a(0.35f), Offset(x, y0), Offset(x + az.entre(-2f, 2f), y0 + az.entre(6f, 11f)), az.entre(0.8f, 1.6f), StrokeCap.Round)
            }
            val n = EscenaArcontes.nieveDelHermon(v.m)
            if (n > 0.01f) {
                val hasta = 95f + 21f * n
                val nieve = lerp(v.p.luz(lerp(ColorArcontes.SAL, Color(0xFFDDE6F6), 0.3f), 0.45f), Color(0xFFE6ECFF), 0.3f * v.noche)
                val borde = (0..26).map { i -> val x = 164f + 6.4f * i; Offset(x, hasta + 1.4f * kotlin.math.sin(i * 1.9f) + (if (i % 3 == 0) 2.6f * n else 0f)) }
                drawPath(cerrado(listOf(Offset(160f, 90f), Offset(332f, 90f)) + borde.reversed()), nieve)
                // La cara de sombra (al este, a la derecha del lomo) y los barrancos que cortan el manto.
                drawPath(cerrado(listOf(Offset(262f, 96f), Offset(332f, 96f), Offset(332f, 122f), Offset(290f, 122f))), v.p.sombra(ColorArcontes.SAL, 0.6f).a(0.28f))
                repeat(7) { i -> val x = 196f + 18f * i + az.entre(-3f, 3f); drawLine(v.p.sombra(roca, 0.8f).a(0.4f), Offset(x, hasta - 4f), Offset(x + 1f, hasta + 2f), 1f, StrokeCap.Round) }
            }
        }
        if (v.noche > 0.4f) drawPath(suave(SitioArcontes.HERMON), ColorArcontes.LUNA.a(0.22f * v.frio), style = Stroke(0.7f))
    }

    /**
     * La otra orilla, la segunda capa: el escarpe del este, más claro y más azul que las lomas, y más aún cuanto más al norte
     * (más lejos); sus barrancos, cuñas anchas de sombra que bajan al agua (no rayas); al pie, un pueblo lejano, tres motas
     * claras. El filo encendido al alba, lo último que se apaga al atardecer.
     */
    private fun DrawScope.otraOrilla(v: VistaArcontes) {
        val l = v.l
        val forma = Path().apply { addPath(suave(SitioArcontes.MONTES)); lineTo(382f, 121f); lineTo(252f, 121f); close() }
        val propio = lerp(ColorArcontes.MONTE, Color(0xFF8C9EC2), 0.55f); val lejos = 0.7f
        drawPath(forma, Brush.verticalGradient(0f to v.p.lado(propio, lejos, alReves = true), 1f to v.p.medio(lerp(propio, ColorArcontes.RASTROJO, 0.15f), lejos + 0.05f),
            startY = 100f, endY = 120f))
        clipPath(forma) {
            for ((x, w) in listOf(266f to 6f, 287f to 9f, 309f to 7f, 331f to 10f, 352f to 8f, 371f to 9f)) {
                val cima = yEn(SitioArcontes.MONTES, x)
                drawPath(suave(listOf(Offset(x, cima + 1.5f), Offset(x + 1.6f, cima + 2f), Offset(x + w * 0.45f, 121f), Offset(x - w * 0.55f, 121f)), cerrar = true, tension = 0.3f),
                    v.p.sombra(propio, lejos).a(0.5f))
            }
            // Lo del norte, más lejos: más claro y más azul.
            drawRect(Brush.horizontalGradient(0f to l.bruma.a(0.45f * (1f - 0.6f * v.noche)), 1f to l.bruma.a(0f), startX = 252f, endX = 330f), Offset(250f, 98f), Size(82f, 24f))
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
            clipPath(cerrado(SitioArcontes.ARBEL.filter { it.x >= 128f } + SitioArcontes.CANTO_PARED.reversed())) {
                for (k in listOf(0, 2)) drawPath(faceta(k), ColorArcontes.LUNA.a(luna * 0.22f))
            }
            for (c in SitioArcontes.CUEVAS) drawLine(ColorArcontes.LUNA.a(luna * 0.6f), Offset(c[0] - c[2], c[1] + c[3] + 0.4f), Offset(c[0] + c[2], c[1] + c[3] + 0.4f), 0.5f)
        }
    }

    /**
     * El relieve de la loma, en planos grandes: tres espolones que bajan de la meseta hacia la izquierda, cada uno con su cara
     * al sol, y entre ellos las vaguadas en sombra.
     */
    private fun DrawScope.relieve(v: VistaArcontes, color: Color) {
        val p = v.p
        for ((i, x) in listOf(22f, 56f, 90f, 118f).withIndex()) {
            val y0 = alturaArbel(x) + 1.5f; val baja = 118f - y0
            val vaguada = suave(listOf(Offset(x - 1.5f, y0), Offset(x + 2.5f, y0 + 1f), Offset(x - baja * 0.18f + 5f, y0 + baja * 0.55f), Offset(x - baja * 0.4f + 10f, 120f),
                Offset(x - baja * 0.4f - 8f, 120f), Offset(x - baja * 0.2f - 4f, y0 + baja * 0.5f)), cerrar = true, tension = 0.35f)
            drawPath(vaguada, p.sombra(lerp(color, ColorArcontes.OLIVO, 0.4f), 0.32f).a(0.42f - 0.05f * i))
            val espolon = suave(listOf(Offset(x + 2.5f, y0 + 1f), Offset(x + 14f, y0 + 2f), Offset(x + 6f - baja * 0.1f, y0 + baja * 0.6f), Offset(x - baja * 0.4f + 22f, 120f),
                Offset(x - baja * 0.4f + 10f, 120f), Offset(x - baja * 0.18f + 5f, y0 + baja * 0.55f)), cerrar = true, tension = 0.35f)
            drawPath(espolon, p.luz(lerp(color, ColorArcontes.CALIZA, 0.25f), 0.32f).a(0.26f))
        }
    }

    /** Las peñas y las matas de la ladera, los bancales y las anémonas: lo poco que se lee a tamaño de teléfono. */
    private fun DrawScope.texturaLadera(v: VistaArcontes, color: Color) {
        val az = Azar(733L); val p = v.p
        // El labio de la meseta: la caliza que asoma bajo el borde, clara, rota en trozos.
        for (i in 0 until 7) {
            val x0 = 24f + i * 13f + az.entre(-3f, 3f); val x1 = x0 + az.entre(7f, 12f)
            val pts = (0..3).map { j -> val x = x0 + (x1 - x0) * j / 3f; Offset(x, alturaArbel(x) + 2.4f + az.entre(-0.4f, 0.6f)) }
            drawPath(suave(pts), p.luz(ColorArcontes.CALIZA, 0.35f).a(0.5f), style = Stroke(az.entre(1f, 1.8f), cap = StrokeCap.Round))
        }
        // El monte bajo: manchas oscuras de matorral, más abajo que arriba.
        repeat(30) {
            val x = az.entre(-5f, 130f); val y = alturaArbel(x) + az.entre(3f, 70f) * az.real().let { 0.4f + 0.6f * it }
            mancha(Offset(x, y), az.entre(2.4f, 6f), az.entre(1.2f, 2.4f), p.sombra(lerp(color, ColorArcontes.OLIVO, 0.7f), 0.3f), 0.55f)
        }
        // Los bancales de la ladera baja: hierba y cebada con su color por estación, más vivo que la ladera, con su labio claro.
        val campo = when (v.m.ficha.estacion) {
            Estacion.INVIERNO -> lerp(ColorArcontes.CEBADA, ColorArcontes.OLIVO, 0.15f)
            Estacion.PRIMAVERA -> ColorArcontes.CEBADA_MADURA
            Estacion.VERANO -> lerp(ColorArcontes.RASTROJO, ColorArcontes.CEBADA_MADURA, 0.3f)
            else -> lerp(ColorArcontes.TIERRA, ColorArcontes.RASTROJO, 0.3f)
        }
        for (i in 0 until 7) {
            val x0 = 4f + i * 15f + az.entre(-3f, 3f); val y0 = alturaArbel(x0) + az.entre(32f, 56f)
            val w = az.entre(10f, 16f); val h = az.entre(3f, 5f)
            val parcela = suave(listOf(Offset(x0, y0), Offset(x0 + w, y0 + w * 0.12f), Offset(x0 + w * 0.92f, y0 + h + w * 0.12f), Offset(x0 + 0.06f * w, y0 + h)), cerrar = true, tension = 0.25f)
            drawPath(parcela, p.frente(campo, 0.3f).a(0.7f))
            drawLine(p.luz(campo, 0.3f).a(0.5f), Offset(x0, y0), Offset(x0 + w, y0 + w * 0.12f), 0.6f)
        }
        // En primavera, las anémonas rojas en corros por la ladera baja, entre los bancales.
        if (v.m.ficha.estacion == Estacion.PRIMAVERA) repeat(9) {
            val cx = az.entre(6f, 150f); val cy = alturaArbel(cx) + az.entre(34f, 72f)
            repeat(14) { drawCircle(p.medio(ColorArcontes.ANEMONA, 0.22f).a(0.85f), az.entre(0.35f, 0.75f), Offset(cx + az.entre(-6f, 6f), cy + az.entre(-1.6f, 1.6f))) }
        }
    }

    /** La y de la silueta del Arbel en [x]. */
    fun alturaArbel(x: Float): Float {
        val s = SitioArcontes.ARBEL
        for (i in 0 until s.size - 1) if (x >= s[i].x && x <= s[i + 1].x) return s[i].y + (s[i + 1].y - s[i].y) * (x - s[i].x) / (s[i + 1].x - s[i].x)
        return if (x < 0f) s.first().y else 125f
    }

    /**
     * Los cantos de los planos de la pared, de la arista (0) a la silueta (1): luz (rosa), sombra, luz (ocre, el grande),
     * sombra, media luz (la vuelta de la roca hacia el lago).
     */
    private val CANTOS = floatArrayOf(0f, 0.26f, 0.4f, 0.74f, 0.86f, 1.06f)

    /** El flanco del Arbel, de la cumbre al pie (la silueta de la pared). */
    private val FLANCO by lazy { SitioArcontes.ARBEL.filter { it.x >= 126f } }

    /**
     * Cuánto se abre cada plano de sombra en cada fila: los contrafuertes no van de arriba abajo, salen y se meten (un plano
     * de sombra se cierra del todo en un tramo y se ensancha en otro).
     */
    private val SOMBRA_1 = floatArrayOf(1f, 1.1f, 1.3f, 1.2f, 0.9f, 0.6f, 0.8f, 1.2f, 1.5f, 1.1f, 0.5f, 0.15f, 0f, 0f, 0.3f, 0.8f, 1.1f, 1.2f)
    private val SOMBRA_2 = floatArrayOf(0f, 0f, 0.3f, 0.8f, 1.3f, 1.5f, 1.1f, 0.6f, 0.9f, 1.4f, 1.6f, 1.3f, 0.8f, 0.5f, 0.9f, 1.2f, 1.1f, 1f)

    /** El canto [k] a la altura de la fila [j] (cada 5 unidades desde y 40), quebrado a saltos: las fisuras no son de regla. */
    private fun canto(k: Int, j: Int): Offset {
        val y = 40f + j * 5f; val f = j.coerceIn(0, SOMBRA_1.size - 1)
        val izq = xEn(SitioArcontes.CANTO_PARED, y); val ancho = xEn(FLANCO, y) - izq
        val roto = if (k == 0 || k == CANTOS.size - 1) 0f else (((k * 37 + j * 13) % 7) - 3) * 0.014f
        val s = if (k == 2) CANTOS[1] + (CANTOS[2] - CANTOS[1]) * SOMBRA_1[f] else if (k == 4) CANTOS[3] + (CANTOS[4] - CANTOS[3]) * SOMBRA_2[f] else CANTOS[k]
        return Offset(izq - (if (k == 0) 3f else 0f) + ancho * (s + roto), y)
    }

    /** El plano [k] de la pared, de la meseta al pie. */
    private fun faceta(k: Int): Path = cerrado((0..17).map { canto(k, it) } + (17 downTo 0).map { canto(k + 1, it) })

    /**
     * La pared de caliza, que mira al este: planos de roca ocre y rosa, los de luz anchos y los de sombra estrechos, con las
     * fisuras verticales en sus cantos y los estratos quebrados (cada plano corta la capa a su altura); las cuevas en corros,
     * bocas en sombra con el labio de abajo alumbrado. Al sol por la mañana (rosa y oro al alba); por la tarde, en su propia
     * sombra, violeta, y aun así los planos se distinguen.
     */
    private fun DrawScope.pared(v: VistaArcontes) {
        val p = v.p; val lejos = 0.3f
        val cara = cerrado(SitioArcontes.ARBEL.filter { it.x >= 128f } + SitioArcontes.CANTO_PARED.reversed())
        val tarde = ((v.sombra.hora - 14.5f) / 1.5f).coerceIn(0f, 1f)
        // De lleno al sol solo por la mañana (mira al este); a mediodía, de refilón: más clara que el monte, menos que la cal del pueblo.
        val refilon = ((v.sombra.hora - 9.5f) / 3f).coerceIn(0f, 1f) * 0.6f
        fun deLuz(c: Color) = lerp(lerp(p.luz(c, lejos), p.medio(c, lejos), refilon), lerp(p.sombra(c, lejos), p.medio(c, lejos), 0.45f), tarde)
        fun deSombra(c: Color) = lerp(lerp(p.sombra(c, lejos), Color(0xFF3E3858), 0.22f), lerp(p.sombra(c, lejos), Color(0xFF2E2846), 0.25f), tarde)
        fun media(c: Color) = lerp(deLuz(c), deSombra(c), 0.45f)
        val alba = (1f - kotlin.math.abs(v.sombra.hora - 6.3f) / 1.2f).coerceIn(0f, 1f) * LuzArcontes.sol(v.l)
        clipPath(cara) {
            for (k in 0 until CANTOS.size - 1) {
                val roca = if (k == 2) ColorArcontes.CALIZA_OCRE else ColorArcontes.CALIZA_ROSA
                val tono = { c: Color -> if (k == 0 || k == 2) deLuz(c) else if (k == 4) media(c) else deSombra(c) }
                drawPath(faceta(k), Brush.verticalGradient(0f to tono(lerp(roca, ColorArcontes.CALIZA, 0.3f)), 0.5f to tono(roca), 1f to tono(lerp(roca, ColorArcontes.CALIZA_SOMBRA, 0.5f)), startY = 44f, endY = 112f))
            }
            if (alba > 0.02f) drawRect(Brush.verticalGradient(0f to Color(0xFFFFB08A).a(0.45f * alba), 1f to Color(0xFFFFD88A).a(0.25f * alba), startY = 40f, endY = 120f),
                Offset(104f, 40f), Size(86f, 82f), blendMode = BlendMode.Screen)
            val grieta = lerp(p.sombra(ColorArcontes.CALIZA_SOMBRA, lejos), ColorArcontes.BREA, 0.25f)
            // Los estratos: en cada plano, la capa sale un poco (labio claro arriba, sombra debajo), a su altura.
            for (i in 0 until 4) for (k in 0 until CANTOS.size - 1) {
                val y = 55f + i * 13f + ((k * 7 + i * 3) % 5 - 2) * 1.1f
                val j = ((y - 40f) / 5f).toInt(); val x0 = canto(k, j).x + 0.4f; val x1 = canto(k + 1, j).x - 0.2f
                if (x1 - x0 < 1.5f) continue
                val caida = 0.06f
                drawPath(cerrado(listOf(Offset(x0, y), Offset(x1, y + (x1 - x0) * caida), Offset(x1, y + (x1 - x0) * caida + 2.2f), Offset(x0, y + 1.6f))), grieta.a(0.6f))
                drawLine(p.luz(ColorArcontes.CALIZA, lejos).a(0.65f * (1f - 0.6f * tarde)), Offset(x0, y - 0.35f), Offset(x1, y + (x1 - x0) * caida - 0.35f), 0.8f)
            }
            // Las cuevas: la boca honda, la visera de arriba en sombra y el labio de abajo alumbrado.
            for (c in SitioArcontes.CUEVAS) {
                val ctr = Offset(c[0], c[1])
                val boca = cerrado(listOf(ctr + Offset(-c[2], c[3] * 0.85f), ctr + Offset(-c[2] * 0.85f, -c[3] * 0.3f), ctr + Offset(-c[2] * 0.25f, -c[3]),
                    ctr + Offset(c[2] * 0.55f, -c[3] * 0.8f), ctr + Offset(c[2], c[3] * 0.15f), ctr + Offset(c[2] * 0.75f, c[3])))
                drawOval(grieta.a(0.4f), Offset(ctr.x - c[2] * 1.3f, ctr.y - c[3] * 1.5f), Size(c[2] * 2.6f, c[3] * 1.3f))
                drawPath(boca, lerp(deSombra(ColorArcontes.CALIZA_OCRE), ColorArcontes.BREA, 0.6f))
                drawLine(p.luz(ColorArcontes.CALIZA, lejos).a(0.75f * (1f - 0.5f * tarde)), Offset(ctr.x - c[2] * 0.9f, ctr.y + c[3] + 0.35f), Offset(ctr.x + c[2] * 0.8f, ctr.y + c[3] + 0.35f), 0.7f)
            }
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
