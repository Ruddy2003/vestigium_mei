package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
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
import io.github.ruddy2003.vestigium.ui.escenas.EscenaArcontes.Nivel
import io.github.ruddy2003.vestigium.ui.escenas.SitioArcontes.ORILLA
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.cerrado
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.suave
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Cosa
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombraArrojada
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Estacion

/**
 * La tierra y el primer plano: los campos al pie del Arbel (por la estación), el torrente, la playa de arena gris con
 * guijarros negros, la tierra apisonada del secadero con su costra de sal; delante, el patio: la piedra de abrir negra
 * (escamas, el cuchillo de media luna, el cesto, y encima el soporte del objeto del día), las tres tinas de salmuera
 * medio hundidas con su costra de sal y el cielo dentro, los sacos de sal gris, la piedra de moler, la estera enrollada y
 * un cesto de pescado cortado por abajo; y a la derecha, el comienzo del muelle: piedras planas negras y mojadas con su
 * noray, su argolla y la maroma, entre agua clara. La crecida y la sequía cambian la orilla.
 */
internal object PatioArcontes {
    /** Las tinas: el centro de la boca y sus radios. */
    private val TINAS = listOf(floatArrayOf(40f, 266f, 35f, 11.5f), floatArrayOf(106f, 257f, 28f, 9.4f), floatArrayOf(66f, 245f, 21f, 7.2f))

    /** La piedra de abrir: la cara de arriba (cuatro esquinas) y lo que mide su canto. */
    private val PIEDRA = listOf(Offset(116f, 229f), Offset(186f, 224f), Offset(198f, 238f), Offset(124f, 244f))
    private const val CANTO = 14f

    private val SACOS = listOf(floatArrayOf(202f, 247f, 10f, 9f), floatArrayOf(220f, 245f, 9f, 8.5f), floatArrayOf(211f, 234f, 9.5f, 8f), floatArrayOf(196f, 233f, 7f, 8f))

    // ---------------------------------------------------------------- La tierra

    fun DrawScope.tierra(v: VistaArcontes) {
        val tierra = cerrado(listOf(Offset(-2f, 116f), Offset(150f, 117f), Offset(186f, 118.4f), Offset(238f, 120.6f)) + ORILLA.filter { it.y >= 128f }.reversed() + listOf(Offset(-2f, 288f)))
        val p = v.p
        drawPath(tierra, Brush.verticalGradient(0f to p.arriba(campo(v), 0.3f), 0.18f to p.arriba(lerp(campo(v), ColorArcontes.TIERRA, 0.5f), 0.15f),
            0.4f to p.arriba(lerp(ColorArcontes.TIERRA, ColorArcontes.ARENA, 0.35f), 0.05f), 1f to p.arriba(lerp(ColorArcontes.TIERRA, ColorArcontes.BARRO, 0.15f)), startY = 116f, endY = ALTO))
        clipPath(tierra) {
            campos(v)
            playa(v)
            suelo(v)
        }
        if (v.noche > 0.05f) drawPath(tierra, ColorArcontes.CIELO_ANTIGUO.a(0.3f * v.noche))           // de noche la tierra se hunde; la sal y lo claro, no
        when (EscenaArcontes.nivel(v.m)) {
            Nivel.CRECIDA -> crecida(v)
            Nivel.SEQUIA -> sequia(v)
            Nivel.NORMAL -> Unit
        }
    }

    /** El color de los campos por la estación: cebada verde en invierno, amarilla en primavera, rastrojo en verano. */
    private fun campo(v: VistaArcontes): Color = when (v.m.ficha.estacion) {
        Estacion.INVIERNO -> ColorArcontes.CEBADA
        Estacion.PRIMAVERA -> lerp(ColorArcontes.CEBADA_MADURA, ColorArcontes.CEBADA, 0.3f)
        Estacion.VERANO -> ColorArcontes.RASTROJO
        else -> lerp(ColorArcontes.TIERRA, ColorArcontes.RASTROJO, 0.5f)
    }

    /** Los campos al pie del Arbel en parcelas que no son franjas, los olivos sueltos y el torrente. */
    private fun DrawScope.campos(v: VistaArcontes) {
        val az = Azar(661L); val p = v.p; val c = campo(v)
        repeat(14) {
            val x = az.entre(-20f, 175f); val y = az.entre(118f, 146f); val w = az.entre(18f, 46f) * (0.6f + (y - 116f) / 50f); val h = az.entre(2.5f, 6f)
            val tono = if (az.real() > 0.5f) lerp(c, ColorArcontes.OLIVO, 0.3f) else lerp(c, ColorArcontes.CEBADA_MADURA, 0.25f)
            drawPath(cerrado(listOf(Offset(x, y), Offset(x + w, y - h * 0.4f), Offset(x + w * 1.08f, y + h), Offset(x + w * 0.05f, y + h * 1.2f))), p.arriba(tono, v.lejos(y)).a(0.55f))
        }
        val torrente = listOf(Offset(92f, 119f), Offset(104f, 124f), Offset(98f, 131f), Offset(112f, 138f), Offset(108f, 147f))
        val invierno = v.m.ficha.estacion == Estacion.INVIERNO
        drawPath(suave(torrente), if (invierno) p.medio(lerp(ColorArcontes.BARRO, ColorArcontes.TIERRA, 0.5f), 0.3f) else p.luz(ColorArcontes.CALIZA, 0.3f).a(0.6f),
            style = Stroke(if (invierno) 1.8f else 0.9f, cap = StrokeCap.Round))
        for (i in 0 until 9) {
            val pie = Offset(8f + i * 19.5f + az.entre(-5f, 5f), 121f + az.entre(0f, 20f))
            val r = 1.6f + (pie.y - 116f) * 0.09f
            mancha(pie + Offset(0f, -r), r * 1.2f, r, p.medio(ColorArcontes.OLIVO, v.lejos(pie.y)), 0.95f)
            val plata = if (v.viento > 0.4f) lerp(ColorArcontes.OLIVO, ColorArcontes.SAL, 0.5f) else ColorArcontes.OLIVO
            drawCircle(p.luz(plata, v.lejos(pie.y)).a(0.65f), r * 0.55f, pie + Offset(if (p.solALaDerecha) r * 0.4f else -r * 0.4f, -r * 1.3f))
            drawLine(p.sombra(ColorArcontes.TIERRA, 0.3f), pie, pie + Offset(0f, -r * 0.6f), 0.7f)
        }
    }

    /** La playa: arena gris a lo largo de la orilla, con su borde mojado y guijarros negros. */
    private fun DrawScope.playa(v: VistaArcontes) {
        val p = v.p
        val borde = ORILLA.filter { it.y in 128f..200f }
        val playa = cerrado(borde + borde.reversed().map { Offset(it.x - 12f - (it.y - 128f) * 0.32f, it.y + 2f) })
        drawPath(playa, p.arriba(ColorArcontes.ARENA, 0.2f))
        drawPath(suave(borde), lerp(p.sombra(ColorArcontes.ARENA, 0.2f), v.l.tono(ColorArcontes.LAGO), 0.3f), style = Stroke(2.2f))
        val az = Azar(662L)
        repeat(60) {
            val y = az.entre(130f, 198f); val x = SitioArcontes.orillaEn(y) - az.entre(1f, 14f + (y - 128f) * 0.3f)
            drawCircle(p.medio(ColorArcontes.BASALTO, v.lejos(y)).a(0.7f), az.entre(0.3f, 0.9f) * (0.5f + (y - 118f) / 80f), Offset(x, y))
        }
    }

    /** La tierra apisonada del secadero y del patio: costras de sal, escamas, el camino pálido que sube al pueblo. */
    private fun DrawScope.suelo(v: VistaArcontes) {
        val p = v.p; val az = Azar(663L)
        val camino = listOf(Offset(60f, 290f), Offset(110f, 214f), Offset(146f, 176f), Offset(158f, 152f), Offset(165f, 138f), Offset(170f, 131f))
        drawPath(suave(camino), p.arriba(lerp(ColorArcontes.ARENA, ColorArcontes.SAL, 0.3f)).a(0.45f), style = Stroke(9f, cap = StrokeCap.Round))
        repeat(46) {
            val y = az.entre(170f, 286f); val x = az.entre(-10f, SitioArcontes.orillaEn(y) - 8f); val w = az.entre(4f, 18f) * (0.4f + (y - 150f) / 120f)
            mancha(Offset(x, y), w, w * 0.28f, p.luz(ColorArcontes.SAL), 0.28f + 0.2f * az.real())
        }
        val escama = lerp(p.luz(ColorArcontes.PEZ), ColorArcontes.LUNA, 0.5f * v.noche)
        repeat(70) {
            val y = az.entre(200f, 286f); val x = az.entre(0f, SitioArcontes.orillaEn(y) - 4f)
            drawCircle(escama.a(0.5f + 0.3f * az.real()), 0.35f + 0.25f * az.real(), Offset(x, y))
        }
        if (v.noche > 0.4f) drawRect(Brush.verticalGradient(0f to Color.Transparent, 1f to ColorArcontes.LUNA.a(0.08f * v.frio), startY = 200f, endY = ALTO), Offset(0f, 200f), Size(240f, 87f), blendMode = BlendMode.Screen)
    }

    /** La crecida (desde 2031): «el lago se ha comido la orilla hasta los palos de los cañizos». */
    private fun DrawScope.crecida(v: VistaArcontes) {
        val borde = ORILLA.filter { it.y >= 128f }
        val nuevo = borde.map { Offset(it.x - (16f + (it.y - 128f) * 0.34f).coerceAtMost(62f), it.y) }
        val agua = cerrado(borde + nuevo.reversed())
        val l = v.l
        drawPath(agua, Brush.verticalGradient(0f to lerp(l.medio, l.tono(ColorArcontes.LAGO), 0.6f), 1f to lerp(l.alto, l.tono(ColorArcontes.LAGO_ORILLA), 0.5f), startY = 128f, endY = ALTO))
        drawPath(suave(nuevo), l.tono(Color.White).a(0.5f), style = Stroke(0.8f))
    }

    /** La sequía (cada verano desde 2031): el barro agrietado al aire junto a la orilla y el casco negro de una barca vieja. */
    private fun DrawScope.sequia(v: VistaArcontes) {
        val borde = ORILLA.filter { it.y >= 136f }
        val seco = borde.map { Offset(it.x + 14f + (it.y - 136f) * 0.3f, it.y) }
        val barro = cerrado(borde + seco.reversed())
        val p = v.p; val c = lerp(ColorArcontes.TIERRA, ColorArcontes.BARRO, 0.3f)
        drawPath(barro, p.arriba(c))
        clipPath(barro) {
            val az = Azar(664L)
            repeat(40) { val q = Offset(az.entre(186f, 290f), az.entre(140f, 287f)); drawLine(p.sombra(c).a(0.7f), q, q + Offset(az.entre(-7f, 7f), az.entre(-2f, 3f)), 0.5f) }
        }
        // El casco viejo, medio enterrado: el lomo negro y unas cuadernas.
        val c0 = Offset(262f, 226f)
        drawPath(cerrado(listOf(c0 + Offset(-18f, 0f), c0 + Offset(-10f, -5f), c0 + Offset(12f, -6f), c0 + Offset(20f, -1f), c0 + Offset(18f, 2f), c0 + Offset(-16f, 3f))), p.frente(ColorArcontes.BREA))
        for (i in 0 until 5) drawLine(p.medio(ColorArcontes.BREA), c0 + Offset(-10f + 6f * i, -4.5f), c0 + Offset(-11f + 6f * i, -10f + (i % 2)), 1f, StrokeCap.Round)
    }

    // ---------------------------------------------------------------- El muelle

    /**
     * Las losas del muelle: bloques de basalto escuadrados a golpe, puestos en fila desde la orilla hacia el agua, cada uno
     * con su cara de arriba (la cuatro esquinas, de lejos a cerca) y lo que asoma su canto sobre el agua.
     */
    private val PIEDRAS_MUELLE = listOf(
        listOf(Offset(318f, 249f), Offset(352f, 246.5f), Offset(372f, 252f), Offset(334f, 255.5f)) to 4f,
        listOf(Offset(276f, 253f), Offset(320f, 250.5f), Offset(340f, 258f), Offset(290f, 262f)) to 5f,
        listOf(Offset(240f, 258f), Offset(282f, 254.5f), Offset(300f, 266f), Offset(250f, 271f)) to 6f,
        listOf(Offset(232f, 272f), Offset(296f, 268f), Offset(318f, 286f), Offset(236f, 290f)) to 7f,
        listOf(Offset(330f, 271f), Offset(372f, 268f), Offset(388f, 282f), Offset(338f, 288f)) to 6f,
    )
    val NORAY = Offset(271f, 262f)

    /** Las losas planas del muelle, negras y mojadas (o secas en la sequía), con su noray, su argolla y la maroma. */
    fun DrawScope.muelle(v: VistaArcontes) {
        val seca = EscenaArcontes.nivel(v.m) == Nivel.SEQUIA
        val piedra = if (seca) lerp(ColorArcontes.BASALTO, ColorArcontes.CALIZA, 0.15f) else ColorArcontes.BASALTO_MOJADO
        for ((pts, canto) in PIEDRAS_MUELLE) losa(v, pts, canto, piedra, seca)
        noray(v)
    }

    /** Una losa: la cara de arriba, que copia un poco el cielo si está mojada; el canto de frente, oscuro; la espuma al pie. */
    private fun DrawScope.losa(v: VistaArcontes, pts: List<Offset>, canto: Float, piedra: Color, seca: Boolean) {
        val (a, b, c, d) = pts
        val p = v.pincel((a.x + c.x) / 2f, d.y)
        val abajo = Offset(0f, canto)
        drawPath(cerrado(listOf(d, c, c + abajo, d + abajo)), Brush.verticalGradient(0f to p.frente(piedra), 1f to p.sombra(piedra), startY = d.y, endY = d.y + canto))
        drawPath(cerrado(listOf(c, b, b + abajo * 0.7f, c + abajo)), p.lado(piedra))
        val cara = suave(pts, cerrar = true, tension = 0.12f)
        drawPath(cara, Brush.linearGradient(listOf(p.arriba(lerp(piedra, ColorArcontes.PLOMO, 0.2f)), p.arriba(piedra)), a, c))
        if (!seca) drawPath(cara, Brush.linearGradient(listOf(v.l.medio.a(0.32f), Color.Transparent, v.l.alto.a(0.22f)), a, c))
        drawLine(p.luz(piedra).a(0.7f), d, c, 0.8f, StrokeCap.Round)                          // la arista de delante, gastada
        val az = Azar((a.x * 7f).toLong())
        repeat(4) { val q = lerpOffset(a, c, az.entre(0.2f, 0.8f)) + Offset(az.entre(-8f, 8f), 0f); drawLine(p.sombra(piedra).a(0.6f), q, q + Offset(az.entre(-3f, 3f), az.entre(1f, 3f)), 0.5f) }
        if (!seca) drawLine(v.l.tono(Color.White).a(0.45f * (1f - 0.6f * v.noche)), d + abajo + Offset(1f, 0.3f), c + abajo + Offset(-1f, 0.3f), 0.9f, StrokeCap.Round)
    }

    private fun lerpOffset(a: Offset, b: Offset, k: Float) = Offset(a.x + (b.x - a.x) * k, a.y + (b.y - a.y) * k)

    /** El noray de piedra con su argolla de hierro y la maroma que baja al agua. */
    private fun DrawScope.noray(v: VistaArcontes) {
        val p = v.pincel(NORAY.x, NORAY.y)
        drawPath(cerrado(listOf(NORAY + Offset(-4f, 0f), NORAY + Offset(-3.4f, -9f), NORAY + Offset(3.4f, -9f), NORAY + Offset(4f, 0f))), p.frente(ColorArcontes.BASALTO))
        drawOval(p.arriba(lerp(ColorArcontes.BASALTO, ColorArcontes.CALIZA, 0.3f)), Offset(NORAY.x - 3.4f, NORAY.y - 10.2f), Size(6.8f, 2.4f))
        drawOval(p.medio(ColorArcontes.PLOMO), Offset(NORAY.x + 1.5f, NORAY.y - 6.5f), Size(3.6f, 4.4f), style = Stroke(0.9f))
        val maroma = Path().apply { moveTo(NORAY.x + 4.5f, NORAY.y - 4.8f); cubicTo(NORAY.x + 30f, NORAY.y + 6f, NORAY.x + 60f, NORAY.y + 12f, NORAY.x + 92f, NORAY.y + 4f) }
        drawPath(maroma, p.medio(lerp(ColorArcontes.CANA, ColorArcontes.TIERRA, 0.5f)), style = Stroke(1.5f, cap = StrokeCap.Round))
        drawPath(maroma, p.luz(ColorArcontes.CANA).a(0.5f), style = Stroke(0.5f, cap = StrokeCap.Round))
    }

    // ---------------------------------------------------------------- Lo de delante

    /** Lo de delante, de atrás adelante: la estera enrollada, los sacos, la piedra de abrir, las tinas, la piedra de moler y el cesto cortado. */
    fun DrawScope.cosas(v: VistaArcontes) {
        estera(v)
        monton(v)
        for (s in SACOS) saco(v, s)
        piedra(v)
        for ((i, t) in TINAS.withIndex().sortedBy { it.value[1] }) tina(v, t, tapada = i == 1 && EscenaArcontes.provisional(v.m))
        moler(v)
        objetos(v)
        cestoCortado(v)
    }

    private fun DrawScope.estera(v: VistaArcontes) {
        val p = v.pincel(176f, 222f); val a = Offset(160f, 225f); val b = Offset(193f, 220.5f)
        drawLine(p.lado(ColorArcontes.CANA, alReves = true), a, b, 7f, StrokeCap.Round)
        drawLine(p.luz(ColorArcontes.CANA).a(0.7f), a + Offset(0f, -2.2f), b + Offset(0f, -2.2f), 1.4f, StrokeCap.Round)
        drawOval(p.sombra(ColorArcontes.CANA), Offset(b.x - 1.8f, b.y - 3.5f), Size(3.6f, 7f))
        drawOval(p.sombra(lerp(ColorArcontes.CANA, ColorArcontes.TIERRA, 0.4f)), Offset(b.x - 0.8f, b.y - 1.6f), Size(1.6f, 3.2f), style = Stroke(0.5f))
    }

    /** El montón de sal blanca detrás de los sacos: la sal contra la piedra negra; la cara del sol, blanca; la otra, violeta. */
    private fun DrawScope.monton(v: VistaArcontes) {
        val p = v.pincel(206f, 228f)
        val forma = suave(listOf(Offset(182f, 232f), Offset(188f, 224f), Offset(196f, 212f), Offset(203f, 206f), Offset(209f, 205.5f), Offset(216f, 210f),
            Offset(224f, 220f), Offset(230f, 230f), Offset(206f, 234.5f)), cerrar = true, tension = 0.45f)
        drawPath(forma, Brush.horizontalGradient(0f to p.lado(ColorArcontes.SAL, alReves = true), 0.42f to p.luz(ColorArcontes.SAL), 0.6f to p.medio(ColorArcontes.SAL),
            1f to p.lado(ColorArcontes.SAL), startX = 182f, endX = 230f))
        val az = Azar(667L)
        clipPath(forma) {
            repeat(30) { val q = Offset(az.entre(184f, 228f), az.entre(207f, 233f)); drawCircle(p.medio(ColorArcontes.SAL).a(0.5f), az.entre(0.35f, 0.7f), q) }
            // La huella de lo que se ha sacado hoy: un mordisco en sombra.
            mancha(Offset(219f, 224f), 5f, 3.2f, p.sombra(ColorArcontes.SAL), 0.55f)
        }
        if (v.noche > 0.4f) drawPath(forma, ColorArcontes.LUNA.a(0.2f * v.frio))
    }

    /** Un saco de sal gris, abultado y atado. */
    private fun DrawScope.saco(v: VistaArcontes, s: FloatArray) {
        val c = Offset(s[0], s[1]); val p = v.pincel(c.x, c.y + s[3])
        val gris = lerp(lerp(ColorArcontes.LINO, ColorArcontes.TIERRA, 0.3f), ColorArcontes.PLOMO, 0.15f)
        val forma = suave(listOf(c + Offset(-s[2], s[3] * 0.5f), c + Offset(-s[2] * 0.95f, -s[3] * 0.4f), c + Offset(-s[2] * 0.3f, -s[3] * 0.95f), c + Offset(s[2] * 0.4f, -s[3] * 0.9f),
            c + Offset(s[2], -s[3] * 0.3f), c + Offset(s[2] * 0.9f, s[3] * 0.55f), c + Offset(0f, s[3] * 0.7f)), cerrar = true)
        drawPath(forma, Brush.horizontalGradient(0f to p.lado(gris, alReves = true), 0.5f to p.medio(gris), 1f to p.lado(gris), startX = c.x - s[2], endX = c.x + s[2]))
        drawLine(p.sombra(gris).a(0.7f), c + Offset(-s[2] * 0.3f, -s[3] * 0.85f), c + Offset(-s[2] * 0.2f, -s[3] * 0.3f), 0.6f)
        if (v.noche > 0.4f) drawPath(forma, ColorArcontes.LUNA.a(0.12f * v.frio))
    }

    /** La piedra de abrir: una losa de basalto negro sobre su poyo, con escamas, el cuchillo de media luna y el cesto (si toca). */
    private fun DrawScope.piedra(v: VistaArcontes) {
        val p = v.pincel(152f, 245f)
        val (a, b, c, d) = PIEDRA
        val abajo = Offset(0f, CANTO)
        drawPath(cerrado(listOf(d, c, c + abajo, d + abajo)), p.frente(ColorArcontes.BASALTO))
        drawPath(cerrado(listOf(c, b, b + abajo * 0.8f, c + abajo)), p.lado(ColorArcontes.BASALTO))
        drawPath(cerrado(PIEDRA), Brush.linearGradient(listOf(p.arriba(lerp(ColorArcontes.BASALTO, ColorArcontes.PLOMO, 0.25f)), p.arriba(ColorArcontes.BASALTO)), a, c))
        drawLine(p.luz(ColorArcontes.BASALTO).a(0.8f), d, c, 0.8f)
        val az = Azar(665L)
        clipPath(cerrado(PIEDRA)) { repeat(30) { drawCircle(lerp(p.luz(ColorArcontes.PEZ), ColorArcontes.LUNA, 0.5f * v.noche).a(0.6f), 0.4f, Offset(az.entre(120f, 190f), az.entre(229f, 244f))) } }
        if (EscenaArcontes.panoDeLuto(v.m)) {
            // El paño de saco, pardo oscuro (más claro que el basalto, para que se lea), echado sobre la piedra y caído por delante.
            val pano = lerp(ColorArcontes.LINO, ColorArcontes.BREA, 0.62f)
            val forma = cerrado(listOf(Offset(130f, 231f), Offset(178f, 227.5f), Offset(186f, 239f), Offset(187f, 255f), Offset(171f, 252.5f), Offset(156f, 256f),
                Offset(140f, 253.5f), Offset(133f, 243.5f)))
            drawPath(forma, Brush.verticalGradient(0f to p.arriba(pano), 0.45f to p.arriba(pano), 0.55f to p.frente(pano), 1f to p.sombra(pano), startY = 228f, endY = 256f))
            for (x in listOf(146f, 160f, 174f)) drawLine(p.sombra(pano).a(0.8f), Offset(x, 242f), Offset(x + 1f, 254f), 0.8f, StrokeCap.Round)          // los pliegues que caen
            drawLine(p.luz(pano).a(0.5f), Offset(133f, 243.5f), Offset(186f, 239f), 0.7f)
        }
        if (EscenaArcontes.cuchilloEnLaPiedra(v.m)) { cuchillo(v, p); cesto(v, Offset(128f, 233f), 7f) }
    }

    /** El cuchillo de media luna con su mango. */
    private fun DrawScope.cuchillo(v: VistaArcontes, p: Pincel) {
        if (!ObjetosArcontes.elCuadroPinta(v.m, "cuchillo")) return
        val c = Offset(179f, 232f)
        val hoja = Path().apply { moveTo(c.x - 5f, c.y); cubicTo(c.x - 4f, c.y - 3.6f, c.x + 4f, c.y - 3.6f, c.x + 5f, c.y); cubicTo(c.x + 2f, c.y - 1.2f, c.x - 2f, c.y - 1.2f, c.x - 5f, c.y); close() }
        drawPath(hoja, p.luz(ColorArcontes.PLOMO))
        drawLine(p.medio(ColorArcontes.CEDRO), Offset(c.x, c.y - 2.6f), Offset(c.x + 1f, c.y - 6f), 1.4f, StrokeCap.Round)
    }

    /** Un cesto de junco: la boca, el tejido y, dentro, el brillo del pescado. */
    private fun DrawScope.cesto(v: VistaArcontes, c: Offset, r: Float) {
        if (!ObjetosArcontes.elCuadroPinta(v.m, "cesto")) return
        val p = v.pincel(c.x, c.y)
        drawPath(cerrado(listOf(c + Offset(-r, -r * 0.2f), c + Offset(r, -r * 0.2f), c + Offset(r * 0.8f, r * 0.9f), c + Offset(-r * 0.8f, r * 0.9f))), p.lado(ColorArcontes.CANA, alReves = true))
        drawOval(p.sombra(lerp(ColorArcontes.CANA, ColorArcontes.BREA, 0.4f)), Offset(c.x - r, c.y - r * 0.45f), Size(2f * r, r * 0.5f))
        for (i in 0..2) drawLine(p.sombra(ColorArcontes.CANA).a(0.6f), c + Offset(-r * 0.85f, r * (0.1f + 0.25f * i)), c + Offset(r * 0.85f, r * (0.1f + 0.25f * i)), 0.4f)
        drawCircle(p.luz(ColorArcontes.PEZ).a(0.8f), r * 0.16f, c + Offset(r * 0.2f, -r * 0.25f))
    }

    /** Una tina de salmuera medio hundida: el brocal de piedra con su costra de sal y, dentro, el cielo; tapada con una estera en el cuadro provisional. */
    private fun DrawScope.tina(v: VistaArcontes, t: FloatArray, tapada: Boolean) {
        val c = Offset(t[0], t[1]); val rx = t[2]; val ry = t[3]
        val p = v.pincel(c.x, c.y)
        val az = Azar(c.x.toLong() * 31L)
        // El brocal: piedras de basalto puestas en anillo, desiguales; hundido en la tierra húmeda (un cerco oscuro alrededor).
        mancha(c + Offset(0f, ry * 0.25f), rx * 1.12f, ry * 1.25f, p.sombra(lerp(ColorArcontes.TIERRA, ColorArcontes.BARRO, 0.5f)), 0.55f)
        val brocal = suave((0 until 14).map { i -> val a = i * 6.2832f / 14f; val r = az.entre(0.95f, 1.04f); Offset(c.x + kotlin.math.cos(a) * rx * r, c.y + kotlin.math.sin(a) * ry * r) }, cerrar = true, tension = 0.3f)
        drawPath(brocal, Brush.verticalGradient(0f to p.arriba(lerp(ColorArcontes.BASALTO, ColorArcontes.CALIZA, 0.2f)), 1f to p.frente(ColorArcontes.BASALTO), startY = c.y - ry, endY = c.y + ry))
        for (i in 0 until 14) {                                                         // las juntas de las piedras
            val a = i * 6.2832f / 14f + az.entre(-0.1f, 0.1f)
            drawLine(p.sombra(ColorArcontes.BASALTO).a(0.8f), Offset(c.x + kotlin.math.cos(a) * rx * 0.8f, c.y + kotlin.math.sin(a) * ry * 0.74f), Offset(c.x + kotlin.math.cos(a) * rx, c.y + kotlin.math.sin(a) * ry), 0.5f)
        }
        val boca = Path().apply { addOval(androidx.compose.ui.geometry.Rect(c.x - rx * 0.8f, c.y - ry * 0.72f, c.x + rx * 0.8f, c.y + ry * 0.72f)) }
        if (tapada) {
            drawPath(boca, p.arriba(lerp(ColorArcontes.CANA, ColorArcontes.TIERRA, 0.4f)))
            clipPath(boca) { for (i in -6..6) drawLine(p.sombra(ColorArcontes.CANA).a(0.5f), Offset(c.x + i * rx * 0.14f, c.y - ry), Offset(c.x + i * rx * 0.14f + 2f, c.y + ry), 0.5f) }
        } else {
            val l = v.l
            // La salmuera: turbia, verdosa y oscura; arriba, el borde interior en sombra; el cielo solo en una franja.
            val salmuera = lerp(ColorArcontes.LAGO_HONDO, ColorArcontes.BARRO, 0.25f)
            drawPath(boca, Brush.verticalGradient(0f to l.tono(lerp(salmuera, Color.Black, 0.35f)), 0.45f to l.tono(salmuera), 1f to lerp(l.tono(salmuera), l.medio, 0.4f), startY = c.y - ry, endY = c.y + ry))
            clipPath(boca) {
                mancha(c + Offset(rx * 0.15f, ry * 0.3f), rx * 0.55f, ry * 0.16f, lerp(l.bajo, Color.White, 0.35f), 0.38f * (1f - 0.5f * v.noche))
                // La costra de sal que flota pegada al borde.
                repeat(7) {
                    val a = az.entre(0.3f, 2.8f); val q = Offset(c.x + kotlin.math.cos(a) * rx * 0.66f, c.y + kotlin.math.sin(a) * ry * 0.55f)
                    mancha(q, rx * az.entre(0.08f, 0.18f), ry * 0.1f, p.luz(ColorArcontes.SAL), 0.6f)
                }
            }
        }
        // La sal seca en el brocal: costras que siguen la piedra, no bolitas.
        repeat(6) {
            val a = az.entre(0f, 6.28f); val largo = az.entre(0.25f, 0.6f)
            val arco = (0..4).map { j -> val b = a + largo * j / 4f; Offset(c.x + kotlin.math.cos(b) * rx * 0.88f, c.y + kotlin.math.sin(b) * ry * 0.85f) }
            drawPath(suave(arco), p.luz(ColorArcontes.SAL).a(0.7f), style = Stroke(az.entre(0.8f, 1.6f), cap = StrokeCap.Round))
        }
        if (v.noche > 0.4f) drawPath(brocal, ColorArcontes.LUNA.a(0.1f * v.frio))
    }

    /** La piedra de moler: dos discos de basalto. */
    private fun DrawScope.moler(v: VistaArcontes) {
        val c = Offset(166f, 266f); val p = v.pincel(c.x, c.y)
        drawOval(p.frente(ColorArcontes.BASALTO), Offset(c.x - 10f, c.y - 2f), Size(20f, 6f))
        drawOval(p.arriba(lerp(ColorArcontes.BASALTO, ColorArcontes.PLOMO, 0.3f)), Offset(c.x - 10f, c.y - 4.5f), Size(20f, 6f))
        drawOval(p.lado(ColorArcontes.BASALTO), Offset(c.x - 7f, c.y - 8f), Size(14f, 5f))
        drawOval(p.arriba(lerp(ColorArcontes.BASALTO, ColorArcontes.PLOMO, 0.35f)), Offset(c.x - 7f, c.y - 9.6f), Size(14f, 4.2f))
        drawCircle(p.sombra(ColorArcontes.BASALTO), 1.2f, c + Offset(0f, -7.6f))
    }

    /** El cesto de pescado cortado por el borde de abajo, a la izquierda. */
    private fun DrawScope.cestoCortado(v: VistaArcontes) {
        if (EscenaArcontes.provisional(v.m)) return
        val c = Offset(12f, 286f); val p = v.pincel(30f, 280f)
        drawOval(p.lado(ColorArcontes.CANA, alReves = true), Offset(c.x - 34f, c.y - 13f), Size(68f, 26f))
        drawOval(p.sombra(lerp(ColorArcontes.CANA, ColorArcontes.BREA, 0.5f)), Offset(c.x - 30f, c.y - 10f), Size(60f, 20f))
        val az = Azar(666L)
        repeat(9) { val q = Offset(c.x - 22f + 5.5f * it + az.entre(-1f, 1f), c.y - 6f + az.entre(-2f, 2f)); drawOval(p.luz(ColorArcontes.PEZ).a(0.9f), Offset(q.x - 3f, q.y - 1f), Size(6f, 2f)) }
    }

    /** El soporte del objeto del día (la cara de arriba de la piedra) y el sitio del grande, junto a los sacos. */
    private fun DrawScope.objetos(v: VistaArcontes) {
        if (EscenaArcontes.provisional(v.m)) return
        val s = SitioArcontes.SOPORTE
        with(ObjetosArcontes) { sobreElSoporte(v.m, v.pincel(s.x, s.y), s, escala(v, s)) }
        grande(v)?.let { it.pintar(this) }
    }

    private fun escala(v: VistaArcontes, q: Offset): Float = v.k(q.y) / 30f

    private fun grande(v: VistaArcontes): Cosa? {
        if (EscenaArcontes.provisional(v.m)) return null
        val pie = SitioArcontes.PIE_GRANDE
        return ObjetosArcontes.grande(v.m, v.pincel(pie.x, pie.y), pie, SitioArcontes.APOYO_GRANDE, escala(v, pie))
    }

    // ---------------------------------------------------------------- Sombras

    /** Las sombras de la piedra de abrir, de los sacos, de la piedra de moler y del objeto grande (las tinas están hundidas). */
    fun DrawScope.sombras(v: VistaArcontes, c: Color) {
        val r = v.r
        fun f(q: Offset) = (1f - v.sombra.en(q.x, q.y))
        val pie = Offset(158f, 252f)
        sombraArrojada(r, cerrado(listOf(Offset(124f, 258f), Offset(124f, 244f), Offset(198f, 238f), Offset(198f, 252f))), pie, c.a(f(pie)), 226f, 226f)
        for (s in SACOS) { val q = Offset(s[0], s[1] + s[3] * 0.6f); sombraArrojada(r, cerrado(listOf(q + Offset(-s[2], 0f), q + Offset(-s[2] * 0.6f, -s[3] * 1.5f), q + Offset(s[2] * 0.6f, -s[3] * 1.5f), q + Offset(s[2], 0f))), q, c.a(f(q)), 210f, 210f) }
        val m = Offset(166f, 268f)
        sombraArrojada(r, cerrado(listOf(m + Offset(-10f, 0f), m + Offset(-8f, -10f), m + Offset(8f, -10f), m + Offset(10f, 0f))), m, c.a(f(m)), 250f, 250f)
        grande(v)?.let { g -> sombraArrojada(r, g.forma, g.pie, c.a(f(g.pie)), g.pie.y - 20f, g.pie.y - 20f) }
    }
}
