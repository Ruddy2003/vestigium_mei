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
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.nubes
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar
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
        nubes(l, HORIZONTE, v.clima, v.semilla)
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

    private fun DrawScope.lomas(v: VistaArcontes) {
        val forma = Path().apply { addPath(suave(SitioArcontes.LOMAS)); lineTo(322f, 124f); lineTo(150f, 124f); close() }
        drawPath(forma, Brush.verticalGradient(0f to v.p.lado(ColorArcontes.LOMA, 0.72f, alReves = true), 1f to v.p.medio(lerp(ColorArcontes.LOMA, ColorArcontes.OLIVO, 0.3f), 0.6f),
            startY = 113f, endY = 122f))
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

    /** Los montes de la otra orilla: una banda baja con barrancos; el filo encendido al alba, lo último que se apaga al atardecer. */
    private fun DrawScope.otraOrilla(v: VistaArcontes) {
        val l = v.l
        val forma = Path().apply { addPath(suave(SitioArcontes.MONTES)); lineTo(382f, 121f); lineTo(252f, 121f); close() }
        drawPath(forma, Brush.verticalGradient(0f to v.p.lado(ColorArcontes.MONTE, 0.62f, alReves = true), 1f to v.p.medio(lerp(ColorArcontes.MONTE, ColorArcontes.RASTROJO, 0.25f), 0.7f),
            startY = 100f, endY = 120f))
        val az = Azar(911L)
        clipPath(forma) {
            repeat(16) {
                val x = az.entre(258f, 380f); val y0 = 104f + az.entre(0f, 6f)
                val b = Path().apply { moveTo(x, y0); cubicTo(x - 1f, y0 + 4f, x + 1.5f, y0 + 8f, x + az.entre(-2f, 2f), 121f) }
                drawPath(b, v.p.sombra(ColorArcontes.MONTE, 0.6f).a(0.45f), style = Stroke(az.entre(0.8f, 2f), cap = StrokeCap.Round))
            }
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
        val color = ladera(v.m.ficha.estacion)
        drawPath(silueta, Brush.verticalGradient(0f to p.frente(lerp(color, ColorArcontes.CALIZA, 0.35f), lejos), 0.5f to p.frente(color, lejos), 1f to p.medio(lerp(color, ColorArcontes.OLIVO, 0.3f), 0.25f),
            startY = 40f, endY = 126f))
        clipPath(silueta) { texturaLadera(v, color) }
        pared(v)
        // A contraluz (el sol se pone detrás) y de noche, el monte es una silueta: se oscurece entero, la pared también.
        val contra = (((v.sombra.hora - 17.6f) / 1.4f).coerceIn(0f, 1f) * (1f - v.noche) * 0.4f + 0.5f * v.noche) * (1f - 0.5f * v.l.nublado)
        if (contra > 0.02f) drawPath(silueta, lerp(Color(0xFF2E2846), ColorArcontes.CIELO_ANTIGUO, v.noche).a(contra))
        // El canto: con el sol detrás, al caer la tarde, arde.
        val arde = ((v.sombra.hora - 18.2f) / 0.5f).coerceIn(0f, 1f) * ((19.6f - v.sombra.hora) / 0.5f).coerceIn(0f, 1f) * LuzArcontes.sol(v.l)
        if (arde > 0.02f) {
            drawPath(suave(SitioArcontes.ARBEL), lerp(v.l.solColor, Color.White, 0.35f).a(0.9f * arde), style = Stroke(1.3f))
            drawPath(suave(SitioArcontes.ARBEL), v.l.solColor.a(0.25f * arde), style = Stroke(5f), blendMode = BlendMode.Screen)
        }
        if (v.noche > 0.4f) {
            // De noche, la forma: el filo de luna en el cantil y en los labios de las viseras, las bocas de las cuevas apenas.
            val luna = (0.25f + 0.3f * v.luna) * v.frio
            drawPath(suave(SitioArcontes.ARBEL.takeLast(12)), ColorArcontes.LUNA.a(luna), style = Stroke(1f))
            drawPath(suave(SitioArcontes.ARBEL.take(12)), ColorArcontes.LUNA.a(luna * 0.5f), style = Stroke(0.6f))
            for (c in SitioArcontes.CUEVAS) drawLine(ColorArcontes.LUNA.a(luna * 0.6f), Offset(c[0] - c[2], c[1] + c[3] + 0.4f), Offset(c[0] + c[2], c[1] + c[3] + 0.4f), 0.5f)
        }
    }

    /** Las terrazas, las peñas y las matas de la ladera, pinceladas que siguen la pendiente (no de regla). */
    private fun DrawScope.texturaLadera(v: VistaArcontes, color: Color) {
        val az = Azar(733L); val p = v.p
        // El labio de la meseta: la caliza que asoma bajo el borde, clara, rota en trozos.
        for (i in 0 until 7) {
            val x0 = 24f + i * 13f + az.entre(-3f, 3f); val x1 = x0 + az.entre(7f, 12f)
            val pts = (0..3).map { j -> val x = x0 + (x1 - x0) * j / 3f; Offset(x, alturaArbel(x) + 2.4f + az.entre(-0.4f, 0.6f)) }
            drawPath(suave(pts), p.luz(ColorArcontes.CALIZA, 0.35f).a(0.5f), style = Stroke(az.entre(1f, 1.8f), cap = StrokeCap.Round))
        }
        // Las cornisas de roca de la ladera: pocos tramos, cortos y desiguales, que bajan un poco hacia la pared.
        for (i in 0 until 6) {
            val bajo = 11f + i * 10f + az.entre(-3f, 3f)
            val x0 = az.entre(0f, 70f); val x1 = (x0 + az.entre(18f, 48f)).coerceAtMost(104f)
            val pts = (0..4).map { j -> val x = x0 + (x1 - x0) * j / 4f; Offset(x, alturaArbel(x) + bajo + (x - x0) * az.entre(0.02f, 0.12f) + az.entre(-1f, 1f)) }
            drawPath(suave(pts), p.sombra(lerp(color, ColorArcontes.CALIZA_SOMBRA, 0.5f), 0.3f).a(0.4f), style = Stroke(az.entre(1f, 2.2f), cap = StrokeCap.Round))
            drawPath(suave(pts.map { it + Offset(0f, -1.1f) }), p.luz(ColorArcontes.CALIZA, 0.35f).a(0.3f), style = Stroke(0.6f, cap = StrokeCap.Round))
        }
        // El monte bajo: manchas oscuras de matorral, más abajo que arriba.
        repeat(46) {
            val x = az.entre(-5f, 170f); val y = alturaArbel(x) + az.entre(3f, 70f) * az.real().let { 0.4f + 0.6f * it }
            mancha(Offset(x, y), az.entre(2f, 6f), az.entre(1f, 2.2f), p.sombra(lerp(color, ColorArcontes.OLIVO, 0.7f), 0.3f), 0.55f)
        }
        repeat(40) {
            val x = az.entre(0f, 175f); val y = alturaArbel(x) + az.entre(3f, 75f)
            drawCircle(p.luz(ColorArcontes.CALIZA, 0.35f).a(0.45f), az.entre(0.4f, 1f), Offset(x, y))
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
        // El sendero de cabras, apenas: un zigzag claro que sube a la pared.
        val senda = listOf(Offset(80f, 114f), Offset(100f, 102f), Offset(88f, 90f), Offset(104f, 77f), Offset(96f, 64f), Offset(106f, 52f))
        drawPath(suave(senda, tension = 0.3f), p.luz(ColorArcontes.CALIZA, 0.35f).a(0.32f), style = Stroke(0.6f, cap = StrokeCap.Round))
    }

    /** La y de la silueta del Arbel en [x]. */
    fun alturaArbel(x: Float): Float {
        val s = SitioArcontes.ARBEL
        for (i in 0 until s.size - 1) if (x >= s[i].x && x <= s[i + 1].x) return s[i].y + (s[i + 1].y - s[i].y) * (x - s[i].x) / (s[i + 1].x - s[i].x)
        return if (x < 0f) s.first().y else 125f
    }

    /**
     * La pared de caliza: mira al este, así que es lo primero que se enciende (rosa y oro al alba) y por la tarde queda en su
     * propia sombra, violeta. Grietas verticales, el pedregal al pie y las bocas de las cuevas.
     */
    private fun DrawScope.pared(v: VistaArcontes) {
        val p = v.p; val lejos = 0.3f
        val cara = cerrado(SitioArcontes.ARBEL.filter { it.x >= 128f } + SitioArcontes.CANTO_PARED.reversed())
        val manana = v.sombra.hora < 12f
        // Hasta media tarde la caliza es clara y cálida (contra la piedra negra del pueblo); después, en su sombra, violeta.
        val tarde = ((v.sombra.hora - 14.5f) / 1.5f).coerceIn(0f, 1f)
        val base = if (manana) p.lado(ColorArcontes.CALIZA, lejos) else lerp(lerp(p.medio(ColorArcontes.CALIZA, lejos), p.luz(ColorArcontes.CALIZA, lejos), 0.45f), p.sombra(ColorArcontes.CALIZA, lejos), tarde)
        drawPath(cara, Brush.horizontalGradient(0f to p.medio(ColorArcontes.CALIZA_SOMBRA, lejos), 0.3f to base, 1f to lerp(base, p.medio(ColorArcontes.CALIZA, lejos), 0.3f), startX = 108f, endX = 168f))
        val alba = (1f - kotlin.math.abs(v.sombra.hora - 6.3f) / 1.2f).coerceIn(0f, 1f) * LuzArcontes.sol(v.l)
        val az = Azar(734L)
        clipPath(cara) {
            if (alba > 0.02f) drawRect(Brush.verticalGradient(0f to Color(0xFFFFB08A).a(0.45f * alba), 1f to Color(0xFFFFD88A).a(0.25f * alba), startY = 40f, endY = 120f),
                Offset(104f, 40f), Size(86f, 82f), blendMode = BlendMode.Screen)
            // Los estratos: bandas tendidas un poco más oscuras, que la pared corta (la caliza se pone en capas).
            for (i in 0 until 5) {
                val y = 52f + i * 12.5f + az.entre(-2f, 2f)
                drawLine(p.sombra(ColorArcontes.CALIZA_SOMBRA, lejos).a(0.28f), Offset(100f, y), Offset(175f, y + az.entre(2f, 5f)), az.entre(1.5f, 3f))
            }
            // Los desplomes: viseras de roca que vuelan sobre la pared, con su labio claro y su sombra debajo.
            for ((y, w) in listOf(57f to 2.6f, 71.5f to 3.2f, 86f to 2.4f, 99f to 2f)) {
                val labio = (0..6).map { j -> val x = 104f + 76f * j / 6f; Offset(x, y + (x - 104f) * 0.05f + az.entre(-0.6f, 0.6f)) }
                drawPath(cerrado(labio + labio.reversed().map { q -> q + Offset(0f, w * (0.4f + 0.6f * sin(q.x * 0.13f) * sin(q.x * 0.13f))) }), p.sombra(ColorArcontes.CALIZA_SOMBRA, lejos).a(0.5f))
                drawPath(suave(labio), p.luz(ColorArcontes.CALIZA, lejos).a(0.55f), style = Stroke(0.7f))
                if (v.noche > 0.4f) drawPath(suave(labio), ColorArcontes.LUNA.a((0.25f + 0.3f * v.luna) * v.frio * 0.45f), style = Stroke(0.5f))   // el labio, de luna
            }
            repeat(22) {
                val x = az.entre(112f, 165f); val y = az.entre(46f, 112f); val largo = az.entre(5f, 16f)
                drawLine(p.sombra(ColorArcontes.CALIZA_SOMBRA, lejos).a(0.5f), Offset(x, y), Offset(x + az.entre(0.5f, 2.2f), y + largo), az.entre(0.5f, 1.1f), StrokeCap.Round)
            }
            for (c in SitioArcontes.CUEVAS) {
                val ctr = Offset(c[0], c[1])
                val boca = cerrado(listOf(ctr + Offset(-c[2], c[3] * 0.8f), ctr + Offset(-c[2] * 0.8f, -c[3] * 0.3f), ctr + Offset(-c[2] * 0.2f, -c[3]),
                    ctr + Offset(c[2] * 0.6f, -c[3] * 0.7f), ctr + Offset(c[2], c[3] * 0.2f), ctr + Offset(c[2] * 0.7f, c[3])))
                drawPath(boca, lerp(ColorArcontes.BREA, ColorArcontes.CIELO_ANTIGUO, 0.4f).a(0.8f))
                drawLine(p.luz(ColorArcontes.CALIZA, lejos).a(0.5f), Offset(ctr.x - c[2], ctr.y + c[3] + 0.3f), Offset(ctr.x + c[2], ctr.y + c[3] + 0.3f), 0.5f)
            }
        }
        val pedregal = cerrado(listOf(Offset(128f, 104f), Offset(146f, 112f), Offset(166f, 116.5f), Offset(190f, 121f), Offset(178f, 125f), Offset(140f, 124f), Offset(122f, 116f)))
        drawPath(pedregal, p.medio(lerp(ColorArcontes.CALIZA_SOMBRA, ColorArcontes.TIERRA, 0.4f), lejos).a(0.75f))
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
